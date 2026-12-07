// created by Caine Rietbroek on 2026-12-06 at 21:32
// 905263
// !TODO Move to Tests folder
package nl.cainerietbroek.terraform;

public final class TerrainMergeTest {
    private static int checks;

    public static void main(String[] args) {
        expect(
                "untouched grass becomes sand",
                TerrainMerge.decide("grass", null, "grass", "sand", false),
                "sand",
                "sand",
                false);
        expect(
                "a build survives",
                TerrainMerge.decide("stone", null, "oak_planks", "sandstone", false),
                "oak_planks",
                "stone",
                true);
        expect(
                "a mined tunnel remains air",
                TerrainMerge.decide("stone", null, "air", "stone", false),
                "air",
                "stone",
                true);
        expect(
                "a changed block property is preserved",
                TerrainMerge.decide(
                        "stairs[facing=north]", null, "stairs[facing=south]", "sand", false),
                "stairs[facing=south]",
                "stairs[facing=north]",
                true);
        expect(
                "unmodified generated tree can be removed",
                TerrainMerge.decide("oak_log", null, "oak_log", "air", false),
                "air",
                "air",
                false);
        expect(
                "a block identical to original cannot be identified as a player edit",
                TerrainMerge.decide("stone", null, "stone", "sand", false),
                "sand",
                "sand",
                false);
        expect(
                "block-entity column remains untouched even when it matches baseline",
                TerrainMerge.decide("stone", null, "stone", "sand", true),
                "stone",
                "stone",
                true);

        var first = TerrainMerge.decide("grass", null, "grass", "sand", false);
        var second =
                TerrainMerge.decide("grass", first.expected(), first.block(), "mycelium", false);
        expect(
                "a second biome conversion updates the first conversion",
                second,
                "mycelium",
                "mycelium",
                false);
        var edited = TerrainMerge.decide("grass", second.expected(), "glass", "sand", false);
        expect("a build added after conversion survives", edited, "glass", "mycelium", true);
        expect(
                "the preserved build survives another conversion",
                TerrainMerge.decide("grass", edited.expected(), edited.block(), "dirt", false),
                "glass",
                "mycelium",
                true);
        expect(
                "a protected edit equal to one target is not adopted as natural terrain",
                TerrainMerge.decide("grass", "sand", "glass", "glass", false),
                "glass",
                "sand",
                true);

        check(
                TerrainSelection.chunkOf(-1, -17)
                        .equals(new TerrainSelection.ChunkPosition(-1, -2)),
                "negative chunk coordinates");
        TerrainSelection circle = new TerrainSelection(-0.25, 16.75);
        check(
                circle.columns().contains(new TerrainSelection.Column(-1, 16)),
                "centre column included");
        check(
                !circle.columns().contains(new TerrainSelection.Column(20, 16)),
                "distant column excluded");
        for (var column : circle.columns()) {
            double dx = column.x() + 0.5 + 0.25;
            double dz = column.z() + 0.5 - 16.75;
            check(dx * dx + dz * dz <= 100.0, "circle contains only radius-10 block centres");
        }
        System.out.println("Passed " + checks + " merge and coordinate checks.");
    }

    private static void expect(
            String name,
            TerrainMerge.Decision actual,
            String block,
            String expected,
            boolean preserved) {
        check(
                actual.block().equals(block)
                        && actual.expected().equals(expected)
                        && actual.preserved() == preserved,
                name + ": " + actual);
    }

    private static void check(boolean condition, String name) {
        checks++;
        if (!condition) {
            throw new AssertionError(name);
        }
    }
}
