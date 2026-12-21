// created by Caine Rietbroek on 2026-12-22 at 00:19
// 905263
package nl.cainerietbroek.terraform;

import java.io.*;
import java.util.Arrays;
import java.util.Random;
import java.util.logging.Logger;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public final class HistoryCodec {
    private static volatile boolean enabled;
    private static Logger log;

    private static native byte[] gzip(byte[] raw);

    private HistoryCodec() {}

    static void init(Logger logger) {
        log = logger;

        String file = System.getProperty("terraform.native");
        if (file == null || file.isBlank()) return;

        try {
            System.load(java.nio.file.Path.of(file).toAbsolutePath().toString());
            byte[] sample = new byte[32768];
            check(sample, gzip(sample));
            enabled = true;
            log.info("Native histroy compression ready");
        } catch (IOException | RuntimeException | LinkageError e) {
            enabled = false;
            log.warning("Using Java compression: " + e);
        }
    }

    private static void check(byte[] raw, byte[] packed) throws IOException {
        if (packed == null) throw new IOException("Null gzip result");
        try (var in = new GZIPInputStream(new ByteArrayInputStream(packed))) {
            if (!Arrays.equals(raw, in.readAllBytes())) throw new IOException("Round trip failed");
        }
    }

    private static void main(String[] args) throws IOException {
        init(Logger.getLogger("terraform"));
        if (!enabled) throw new IllegalStateException("Set -Dterraform.native to the library path");

        for (int count : new int[] {0, 256, 1024, 8192, 32768}) {
            var bytes = new ByteArrayOutputStream();

            try (var data = new DataOutputStream(bytes)) {
                String[] palette = {
                    "minecraft:sand",
                    "minecraft:stone",
                    "minecraft:air",
                    "minecraft:grass_block[snowy=false]",
                    "minecraft:water[level=0]"
                };

                data.writeUTF("terraform-three-way-v1"); // haha
                data.writeInt(count);

                var rng = new Random(42);
                for (int i = 0; i < count; i++) {
                    data.writeInt(i * 2);
                    data.writeUTF(palette[rng.nextInt(palette.length)]);
                }
            }

            byte[] raw = bytes.toByteArray();
            byte[] a = javaGzip(raw), b = gzip(raw);

            check(raw, a);
            check(raw, b);

            long[][] times = new long[2][51];
            long sum = 0;

            for (int i = -15; i < 15; i++) {
                for int j = 0; j < 2; j++) {
                    int k = (i + j) & 1;
                    long start = System.nanoTime();
                    byte[] out = k == 0 ? javaGzip(raw) : gzip(raw);
                    long elapsed = System.nanoTime() - start;
                    sum += out.length;
                    if (i >= 0) times[k][i] = elapsed;
                }
            }
            
            for (long[] t : times) Arrays.sort(t);
            System.out.printf("raw=%d bytes | Java=%d us/%d B | JNI=%d us/%d B | sum=%d%n", raw.length, times[0][25]/1000, a.length, times[1][25]/1000, b.length, sum);
        }
    }
}
