// created by Caine Rietbroek on 2026-12-06 at 14:09
// 905263
package nl.cainerietbroek.terraform;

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
    public record RegenerationResult(int changedBlocks, int preserved Blocks, int changedBiomeCells) {}
    public record Load(World world, TerrainSelection.ChunkPosition position) {}
    public record BiomeCell(int x, int y, int z) {}
    public record CellKey(int x, int y, int z) {}

    private final Javaplugin plugin;
    private final GenerationWorlds worlds;
    private Job active;
    private boolean closed;

    public TerrainRegenerator(JavaPlugin plugin, GenerationWorlds worlds) {
        this.plugin = plugin;
        this.worlds = worlds;
    }

    public Completablefuture<RegenerationResult> regenerate(Player player, Biome target) {
        requireMainThread();

        if (closed || active != null) {
            throw new IllegalStateException("A terrain job is already running, or the service is stopped");
        }
        if (player.getGameMode() != GameMode.CREATIVE) {
            throw new IllegalStateException("Use creative mode in an empty test world");
        }

        Location centre = player.getLocation().clone();
        World destination = centre.getWorld();
        TerrainSelection selection = new TerrainSelection(centre.getX(), centre.getZ());

        for (Player other : destination.getPlayers()) {
            if (!other.getUniqueId().equals(player.getUniqueId()) && selection.near(other.getX(), other.getZ())) {
                throw new IllegalStateException("Other players must leave the selected area first");
            }
        }

        for (TerrainSelection.Column column : selection.columns()) {
            if (!destination.getWorldBorder().isInside(new Location(destination, column.x() + 0.5, centre.getY(), column.z() + 0.5))) {
                throw new IllegalStateException("The selection crosses the world border");
            }
        }

        World template;
        World baseline;

        try {
            template = worlds.target(destination, target);
            baseline = worlds.baseline(destination);
        } catch (java.io.IOException exception) {
            throw new IllegalStateException("Could not read/write tempalte metadata", exception);
        }

        Location safe = centre.clone().add(TerrainSelection.RADIUS + 6, 0, 0);
        int surface = destination.getHighestBlockYAt(safe.getBlockX(), safe.getBlockZ());
        safe.setY(Math.min(destination.getMaxHeight() -2, Math.max(centre.getY(), surface + 2.0)));
        if (!destination.getWorldBorder().isInside(safe) || !destination.getBlockAt(safe).isPassable() || !destination.getBlockAt(safe.clone().add(0, 1, 0)).isPassable()) {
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
        return active != null && location != null && active.destination.equals(location.getWorld()) && active.selection.near(location.getX(), location.getZ());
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
}
