// created by Caine Rietbroek on 2026-12-06 at 14:09
// 905263
package nl.cainerietbroek.terraform;

import it.unimi.dsi.fastutil.Hash;

import nl.cainerietbroek.terraform.Helpers.GenerationWorlds;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.ChunkSnapshot;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.TileState;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.logging.Level;

// Creative-only prototype moves player outside cylinder
public final class TerrainRegenerator implements AutoCloseable {
    public record RegenerationResult(
            int changedBlocks, int preservedBlocks, int changedBiomeCells) {}

    public record Load(World world, TerrainSelection.ChunkPosition position) {}

    public record BiomeCell(int x, int y, int z, Biome before) {}

    public record CellKey(int x, int y, int z) {}

    private final JavaPlugin plugin;
    private final GenerationWorlds worlds;
    private Job active;
    private boolean closed;

    public TerrainRegenerator(JavaPlugin plugin, GenerationWorlds worlds) {
        this.plugin = plugin;
        this.worlds = worlds;
    }

    public CompletableFuture<RegenerationResult> regenerate(Player player, Biome target) {
        requireMainThread();

        if (closed || active != null) {
            throw new IllegalStateException(
                    "A terrain job is already running, or the service is stopped");
        }
        if (player.getGameMode() != GameMode.CREATIVE) {
            throw new IllegalStateException("Use creative mode in an empty test world");
        }

        Location centre = player.getLocation().clone();
        World destination = centre.getWorld();
        TerrainSelection selection = new TerrainSelection(centre.getX(), centre.getZ());

        for (Player other : destination.getPlayers()) {
            if (!other.getUniqueId().equals(player.getUniqueId())
                    && selection.near(other.getX(), other.getZ())) {
                throw new IllegalStateException("Other players must leave the selected area first");
            }
        }

        for (TerrainSelection.Column column : selection.columns()) {
            if (!destination
                    .getWorldBorder()
                    .isInside(
                            new Location(
                                    destination,
                                    column.x() + 0.5,
                                    centre.getY(),
                                    column.z() + 0.5))) {
                throw new IllegalStateException("The selection crosses the world border");
            }
        }

        World template;
        World baseline;

        try {
            template = worlds.target(destination, target);
            baseline = worlds.baseline(destination);
        } catch (java.io.IOException exception) {
            throw new IllegalStateException("Could not read/write template metadata", exception);
        }

        Location safe = centre.clone().add(TerrainSelection.RADIUS + 6, 0, 0);
        int surface = destination.getHighestBlockYAt(safe.getBlockX(), safe.getBlockZ());
        safe.setY(Math.min(destination.getMaxHeight() - 2, Math.max(centre.getY(), surface + 2.0)));
        if (!destination.getWorldBorder().isInside(safe)
                || !destination.getBlockAt(safe).isPassable()
                || !destination.getBlockAt(safe.clone().add(0, 1, 0)).isPassable()) {
            throw new IllegalStateException("No clear staging postion east of the selection.");
        }

        player.setFlying(true);
        if (!player.teleport(safe) || selection.near(player.getX(), player.getZ())) {
            throw new IllegalStateException("Could not move you outside the selection.");
        }

        Job job = new Job(destination, baseline, template, selection, target);
        active = job;

        try {
            job.task = Bukkit.getScheduler().runTaskTimer(plugin, job::tick, 1L, 1L);
        } catch (RuntimeException exception) {
            active = null;
            throw exception;
        }

        return job.result;
    }

    public boolean isReserved(Location location) {
        return active != null
                && location != null
                && active.destination.equals(location.getWorld())
                && active.selection.near(location.getX(), location.getZ());
    }

    @Override
    public void close() {
        requireMainThread();

        closed = true;
        if (active != null) {
            active.fail(new IllegalStateException("Plugin stopped, rolling back the active job."));
        }
    }

    private static void requireMainThread() {
        if (!Bukkit.isPrimaryThread()) {
            throw new IllegalStateException("Terrain jobs require the server thread.");
        }
    }

    private final class Job {
        private static final int MAX_POSITION_PER_TICK = 1024;
        private static final long NANOS_PER_TICK = 2_000_000L;

        private final World destination;
        private final World template;
        private final World baseline;

        private final TerrainReferences history;
        private final TerrainSelection selection;

        private final Biome target;
        private final List<TerrainSelection.Column> columns;
        private final ArrayDeque<Load> loads = new ArrayDeque<>();
        private final List<Load> tickets = new ArrayList<>();

        private final Map<TerrainSelection.ChunkPosition, ChunkSnapshot> generated =
                new HashMap<>();
        private final Map<TerrainSelection.ChunkPosition, ChunkSnapshot> originals =
                new HashMap<>();
        private final Map<TerrainSelection.ChunkPosition, ChunkSnapshot> baselineSnapshots =
                new HashMap<>();
        private final Map<TerrainSelection.ChunkPosition, TerrainReferences.Entry> references =
                new HashMap<>();

        private final Set<TerrainSelection.Column> protectedColumns = new HashSet<>();
        private final BitSet attemptedWrites = new BitSet();
        private final List<BiomeCell> cells = new ArrayList<>();
        private final CompletableFuture<RegenerationResult> result = new CompletableFuture<>();
        private final BlockData[] replacements;

        private final int minY;
        private final int height;
        private final int totalPositions;

        private CompletableFuture<Chunk> pending;
        private Load pendingLoad;
        private BukkitTask task;

        private boolean captured;
        private boolean referencesTouched;

        private int planCursor;
        private int preservedBlocks;
        private int changedBlocks;
        private int changedBiomes;
        private int blockCursor;
        private int biomeCursor;

        private long loadingStarted;

        private Job(
                World destination,
                World baseline,
                World template,
                TerrainSelection selection,
                Biome target) {
            this.destination = destination;
            this.template = template;
            this.baseline = baseline;
            this.selection = selection;
            this.target = target;

            history = new TerrainReferences(plugin, destination);
            columns = selection.columns();
            minY = destination.getMinHeight();
            height = destination.getMaxHeight() - minY;
            totalPositions = columns.size() * height;
            replacements = new BlockData[totalPositions];

            for (TerrainSelection.ChunkPosition position : selection.chunksWithHalo()) {
                loads.add(new Load(baseline, position));
                loads.add(new Load(template, position));
            }
            for (TerrainSelection.ChunkPosition position : selection.chunks()) {
                loads.add(new Load(destination, position));
            }
        }

        private void tick() {
            if (active != this) {
                return;
            }

            try {
                for (Player player : destination.getPlayers()) {
                    if (selection.near(player.getX(), player.getZ())) {
                        throw new IllegalStateException(
                                "A player entered the selection, job can celled");
                    }
                }
                if (loadNextChunk()) {
                    return;
                }
                if (!captured) {
                    capture();
                    captured = true;
                    return;
                }
                if (planCursor < totalPositions) {
                    plan();
                    return; // Finish whole merge plan before first block write
                }

                long deadline = System.nanoTime() + NANOS_PER_TICK;
                int processed = 0;

                while (blockCursor < totalPositions
                        && processed++ < MAX_POSITION_PER_TICK
                        && System.nanoTime() < deadline) {
                    int index = blockCursor;
                    int y = minY + index % height;
                    TerrainSelection.Column column = columns.get(index / height);

                    BlockData next = replacements[index];
                    blockCursor++;

                    if (next == null) {
                        continue; // Preserved positions must never be rewritten, even rollbacks
                    }

                    Block block = destination.getBlockAt(column.x(), y, column.z());
                    if (block.getState(false) instanceof TileState
                            || !block.getBlockData().equals(dataAt(originals, column, y))) {
                        throw new IllegalStateException(
                                "The world changed after comparison, can celling");
                    }
                    attemptedWrites.set(index); // Include (parially) failing write in rollback

                    block.setBlockData(next, false);
                    changedBlocks++;
                }

                if (blockCursor < totalPositions) {
                    return;
                }

                while (biomeCursor < cells.size()
                        && processed++ < MAX_POSITION_PER_TICK
                        && System.nanoTime() < deadline) {
                    BiomeCell cell = cells.get(biomeCursor++);
                    if (!destination.getBiome(cell.x(), cell.y(), cell.z()).equals(target)) {
                        destination.setBiome(cell.x(), cell.y(), cell.z(), target);
                        changedBiomes++;
                    }
                }

                if (biomeCursor == cells.size()) {
                    refresh();
                    List<TerrainReferences.Update> updates = history.prepare(references.values());
                    referencesTouched = true;
                    history.apply(updates);
                    finish(null);
                }
            } catch (Exception exception) {
                fail(exception);
            }
        }

        private boolean loadNextChunk() {
            if (pending != null) {
                if (!pending.isDone()) {
                    if (System.nanoTime() - loadingStarted > 120_000_000_000L) {
                        throw new IllegalStateException("Timed out waiting for chunk generation");
                    }
                    return true;
                }

                Chunk chunk = pending.join(); // isDone was checked above, may propagate failure
                if (chunk.addPluginChunkTicket(plugin)) {
                    tickets.add(pendingLoad);
                }

                pending = null;
                pendingLoad = null;
            }

            Load next = loads.poll();
            if (next == null) {
                return false;
            }

            pendingLoad = next;
            loadingStarted = System.nanoTime();
            pending = next.world().getChunkAtAsync(next.position().x(), next.position().z(), true);
            return true;
        }

        private void capture() throws java.io.IOException {
            for (TerrainSelection.ChunkPosition position : selection.chunks()) {
                Chunk source = template.getChunkAt(position.x(), position.z());
                Chunk before = destination.getChunkAt(position.x(), position.z());
                Chunk original = baseline.getChunkAt(position.x(), position.z());

                protectBlockEntityColumns(source);
                protectBlockEntityColumns(before);
                protectBlockEntityColumns(original);

                generated.put(position, source.getChunkSnapshot(false, false, false));
                baselineSnapshots.put(position, original.getChunkSnapshot(false, false, false));
                originals.put(position, before.getChunkSnapshot(false, true, false));

                references.put(position, history.load(before));
            }

            Set<CellKey> seen = new HashSet<>();
            for (TerrainSelection.Column column : columns) {
                int x = Math.floorDiv(column.x(), 4) * 4;
                int z = Math.floorDiv(column.z(), 4) * 4;
                int firstY = Math.floorDiv(minY, 4) * 4;

                for (int y = firstY; y < destination.getMaxHeight(); y += 4) {
                    int sampleY = Math.max(y, minY);

                    if (seen.add(new CellKey(x, sampleY, z))) {
                        cells.add(
                                new BiomeCell(x, sampleY, z, destination.getBiome(x, sampleY, z)));
                    }
                }
            }
        }

        private void protectBlockEntityColumns(Chunk chunk) {
            for (BlockState state : chunk.getTileEntities()) {
                if (selection.containsColumn(state.getX(), state.getZ())) {
                    protectedColumns.add(new TerrainSelection.Column(state.getX(), state.getZ()));
                }
            }
        }

        private void plan() {
            long deadline = System.nanoTime() + NANOS_PER_TICK;
            int processed = 0;

            while (planCursor < totalPositions
                    && processed++ < MAX_POSITION_PER_TICK
                    && System.nanoTime() < deadline) {
                int index = planCursor++;

                TerrainSelection.Column column = columns.get(index / height);
                int y = minY + index % height;

                BlockData original = dataAt(baselineSnapshots, column, y);
                BlockData current = dataAt(originals, column, y);
                BlockData targetData = dataAt(generated, column, y);

                TerrainReferences.Entry entry =
                        references.get(TerrainSelection.chunkOf(column.x(), column.z()));
                int referenceIndex = history.index(column.x(), y, column.z());
                String originalState = original.getAsString();

                TerrainMerge.Decision decision =
                        TerrainMerge.decide(
                                originalState,
                                entry.expected().get(referenceIndex),
                                current.getAsString(),
                                targetData.getAsString(),
                                protectedColumns.contains(column));

                if (decision.preserved()) {
                    preservedBlocks++;
                } else if (!current.equals(targetData)) {
                    replacements[index] = targetData;
                }

                // Store only deviations from original
                // Retain expectations of protected/edited positions
                if (decision.expected().equals(originalState)) {
                    entry.expected().remove(referenceIndex);
                } else {
                    entry.expected().put(referenceIndex, decision.expected());
                }
            }
        }

        private BlockData dataAt(
                Map<TerrainSelection.ChunkPosition, ChunkSnapshot> snapshots,
                TerrainSelection.Column column,
                int y) {
            ChunkSnapshot snapshot =
                    snapshots.get(TerrainSelection.chunkOf(column.x(), column.z()));
            return snapshot.getBlockData(
                    Math.floorMod(column.x(), 16), y, Math.floorMod(column.z(), 16));
        }

        private void rollback() {
            for (int index = attemptedWrites.length() - 1;
                    index >= 0;
                    index = attemptedWrites.previousSetBit(index - 1)) {
                TerrainSelection.Column column = columns.get(index / height);
                int y = minY + index % height;
                destination
                        .getBlockAt(column.x(), y, column.z())
                        .setBlockData(dataAt(originals, column, y), false);
            }
            for (int index = biomeCursor - 1; index >= 0; index--) {
                BiomeCell cell = cells.get(index);
                destination.setBiome(cell.x(), cell.y(), cell.z(), cell.before());
            }

            if (referencesTouched) {
                history.restore(references.values());
            }
            if (!attemptedWrites.isEmpty() || biomeCursor > 0) {
                refresh();
            }
        }

        private void refresh() {
            for (TerrainSelection.ChunkPosition position : selection.chunks()) {
                destination.refreshChunk(position.x(), position.z());
            }
        }

        private void fail(Throwable error) {
            try {
                rollback();
            } catch (Exception rollbackError) {
                error.addSuppressed(rollbackError);
                plugin.getLogger()
                        .log(
                                Level.SEVERE,
                                "Rollback failed. Restore the test-world backup.",
                                rollbackError);
            }
            finish(error);
        }

        private void finish(Throwable error) {
            if (task != null) {
                task.cancel();
            }

            pending = null;
            loads.clear();
            for (Load ticket : tickets) {
                try {
                    ticket.world()
                            .removePluginChunkTicket(
                                    ticket.position().x(), ticket.position().z(), plugin);
                } catch (Exception cleanupError) {
                    plugin.getLogger()
                            .log(Level.WARNING, "Chunk-ticket cleanup failed", cleanupError);
                }
            }

            tickets.clear();
            active = null;
            if (error == null) {
                result.complete(
                        new RegenerationResult(changedBlocks, preservedBlocks, changedBiomes));
            } else {
                Throwable cause =
                        error instanceof CompletionException && error.getCause() != null
                                ? error.getCause()
                                : error;
                plugin.getLogger().log(Level.WARNING, "Terrain job failed", error);
                result.completeExceptionally(cause);
            }
        }
    }
}
