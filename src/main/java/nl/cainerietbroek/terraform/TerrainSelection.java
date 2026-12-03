// created by Caine Rietbroek on 2026-12-03 at 00:47
// 905263
package nl.cainerietbroek.terraform;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class TerrainSelection {
    public static final int RADIUS = 10; // !TODO Make this a global constant

    public record Column(int x, int z) {}

    public record ChunkPosition(int x, int z) {}

    private final double centreX;
    private final double centreZ;
    private final List<Column> columns = new ArrayList<>();
    private final Set<ChunkPosition> chunks = new LinkedHashSet<>();

    public TerrainSelection(double centreX, double centreZ) {
        this.centreX = centreX;
        this.centreZ = centreZ;

        for (int x = (int) Math.floor(centreX - RADIUS);
                x <= (int) Math.floor(centreX + RADIUS);
                x++) {
            for (int z = (int) Math.floor(centreZ - RADIUS);
                    z <= (int) Math.floor(centreZ + RADIUS);
                    z++) {
                if (containsColumn(x, z)) {
                    columns.add(new Column(x, z));
                    chunks.add(chunkOf(x, z));
                }
            }
        }
    }

    public boolean containsColumn(int x, int z) {
        double dx = x + 0.5 - centreX;
        double dz = z + 0.5 - centreZ;

        return dx * dx + dz * dz <= RADIUS * RADIUS;
    }

    public boolean near(double x, double z) {
        double dx = x - centreX;
        double dz = z - centreZ;
        return dx * dx + dz * dz <= (RADIUS + 2.0) * (RADIUS + 2.0);
    }

    public List<Column> columns() {
        return List.copyOf(columns);
    }

    public Set<ChunkPosition> chunks() {
        return Set.copyOf(chunks);
    }

    public List<ChunkPosition> chunksWithHalo() {
        Set<ChunkPosition> result = new LinkedHashSet<>();

        for (ChunkPosition chunk : chunks) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    result.add(new ChunkPosition(chunk.x() + dx, chunk.z() + dz));
                }
            }
        }

        return List.copyOf(result);
    }

    public static ChunkPosition chunkOf(int x, int z) {
        return new ChunkPosition(Math.floorDiv(x, 16), Math.floorDiv(z, 16));
    }
}
