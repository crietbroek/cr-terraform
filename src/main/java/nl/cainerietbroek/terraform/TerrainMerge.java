// created by Caine Rietbroek on 2026-12-03 at 01:02
// 905263
package nl.cainerietbroek.terraform;

import java.util.Objects;

public final class TerrainMerge {
    public record Decision(String block, String expected, boolean preserved) {}

    private TerrainMerge() {}

    public static Decision decide(
            String original,
            String previousExpected,
            String current,
            String target,
            boolean protectedColumn) {
        Objects.requireNonNull(original);
        Objects.requireNonNull(current);
        Objects.requireNonNull(target);

        String expected = previousExpected == null ? original : previousExpected;
        if (protectedColumn || !current.equals(expected)) {
            // Retain old expectation, not player's changed block
            return new Decision(current, expected, true);
        }

        return new Decision(target, target, false);
    }
}
