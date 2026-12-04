// created by Caine Rietbroek on 2026-12-03 at 01:08
// 905263
package nl.cainerietbroek.terraform;

import nl.cainerietbroek.terraform.Helpers.GenerationWorlds;

import org.bukkit.Chunk;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public final class TerrainReferences {
    public record Entry(Chunk chunk, byte[] before, Map<Integer, String> expected) {}

    public record Update(Entry entry, byte[] after) {}

    private final NamespacedKey key;
    private final String signature;
    private final int minY;
    private final int positionsPerChunk;

    public TerrainReferences(JavaPlugin plugin, World world) {
        key = new NamespacedKey(plugin, "terrain_reference_v1");
        signature = GenerationWorlds.signature(world);
        minY = world.getMinHeight();
        positionsPerChunk = (world.getMaxHeight() - minY) * 256;
    }

    public int index(int x, int y, int z) {
        return (y - minY) * 256 + Math.floorMod(z, 16) * 16 + Math.floorMod(x, 16);
    }

    public Entry load(Chunk chunk) throws IOException {
        byte[] bytes = chunk.getPersistentDataContainer().get(key, PersistentDataType.BYTE_ARRAY);

        Map<Integer, String> expected = new HashMap<>();
        if (bytes != null) {
            try (var input =
                    new DataInputStream(new GZIPInputStream(new ByteArrayInputStream(bytes)))) {
                if (!signature.equals(input.readUTF())) {
                    throw new IOException(
                            "Terrain reference generation settings changed. "
                                    + "Restore matching server/world settings before continuing");
                }

                int size = input.readInt();
                if (size < 0 || size > positionsPerChunk) {
                    throw new IOException("Invalid terrain reference size");
                }

                for (int i = 0; i < size; i++) {
                    int index = input.readInt();
                    String block = input.readUTF();
                    if (index < 0
                            || index >= positionsPerChunk
                            || expected.put(index, block) != null) {
                        throw new IOException("Invalid or duplicate terrain reference index");
                    }
                }

                if (input.read() != -1) {
                    throw new IOException("Unexpected trailing terrain reference data");
                }
            }
        }

        return new Entry(chunk, bytes == null ? null : bytes.clone(), expected);
    }

    public List<Update> prepare(Collection<Entry> entries) throws IOException {
        List<Update> result = new ArrayList<>();

        for (Entry entry : entries) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();

            try (var output = new DataOutputStream(new GZIPOutputStream(bytes))) {
                output.writeUTF(signature);
                output.writeInt(entry.expected().size());

                for (var block : entry.expected().entrySet()) {
                    output.writeInt(block.getKey());
                    output.writeUTF(block.getValue());
                }
            }
            result.add(new Update(entry, bytes.toByteArray()));
        }
        return result;
    }

    public void apply(List<Update> updates) {
        for (Update update : updates) {
            write(update.entry().chunk(), update.after());
        }
    }

    public void restore(Collection<Entry> entries) {
        for (Entry entry : entries) {
            write(entry.chunk(), entry.before());
        }
    }

    private void write(Chunk chunk, byte[] bytes) {
        if (bytes == null) {
            chunk.getPersistentDataContainer().remove(key);
        } else {
            chunk.getPersistentDataContainer().set(key, PersistentDataType.BYTE_ARRAY, bytes);
        }
    }
}
