// created by Caine Rietbroek on 2026-12-02 at 01:02
// 905263
package nl.cainerietbroek.terraform;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Biome;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class TerraPainter {
    public static final int RADIUS = TerraformSettings.RADIUS;

    private record Column(int x, int z) {}

    private record ChunkPosition(int x, int z) {}

    public int paint(Location centre, Biome target) {
        if (!Bukkit.isPrimaryThread()) {
            throw new IllegalStateException("Biome changes require server thread");
        }

        World world = centre.getWorld();
        List<Column> columns = columnsAround(centre.getX(), centre.getZ());
        Set<ChunkPosition> affectedChunks = new HashSet<>();

        // Check if full chunk is loaded
        for (Column column : columns) {
            int chunkX = Math.floorDiv(column.x(), 16);
            int chunkZ = Math.floorDiv(column.z(), 16);

            if (!world.isChunkLoaded(chunkX, chunkZ)) {
                throw new IllegalStateException("Area not fully loaded, wait and try again");
            }
        }

        int changedCells = 0;
        int firstCellY = Math.floorDiv(world.getMinHeight(), 4);
        int lastCellY = Math.floorDiv(world.getMaxHeight() - 1, 4);

        for (Column column : columns) {
            for (int cellY = firstCellY; cellY <= lastCellY; cellY++) {
                int y = Math.max(world.getMinHeight(), cellY * 4);

                if (world.getBiome(column.x(), y, column.z()).equals(target)) {
                    continue;
                }

                world.setBiome(column.x(), y, column.z(), target);
                changedCells++;
                affectedChunks.add(
                        new ChunkPosition(
                                Math.floorDiv(column.x(), 16), Math.floorDiv(column.z(), 16)));
            }
        }

        for (ChunkPosition chunk : affectedChunks) {
            world.refreshChunk(chunk.x(), chunk.z());
        }

        return changedCells;
    }

    private List<Column> columnsAround(double centreX, double centreZ) {
        List<Column> columns = new ArrayList<>();
        int minCellX = Math.floorDiv((int) Math.floor(centreX - RADIUS), 4);
        int maxCellX = Math.floorDiv((int) Math.floor(centreX + RADIUS), 4);
        int minCellZ = Math.floorDiv((int) Math.floor(centreZ - RADIUS), 4);
        int maxCellZ = Math.floorDiv((int) Math.floor(centreZ + RADIUS), 4);

        for (int cellX = minCellX; cellX <= maxCellX; cellX++) {
            for (int cellZ = minCellZ; cellZ <= maxCellZ; cellZ++) {
                int x = cellX * 4;
                int z = cellZ * 4;
                double dx = x + 2.0 - centreX;
                double dz = z + 2.0 - centreZ;

                if (dx * dx + dz * dz <= RADIUS * RADIUS) {
                    columns.add(new Column(x, z));
                }
            }
        }

        return columns;
    }
}
