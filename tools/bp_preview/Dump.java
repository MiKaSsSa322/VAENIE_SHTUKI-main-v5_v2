import com.frontiermilitary.worldgen.bp.*;
import java.io.*;
import java.util.*;

/** Запускает планировку в воксельный «синк» и пишет список блоков для превью. Использование: Dump kind seed R out.txt */
public class Dump {
    public static void main(String[] a) throws Exception {
        int kind = Integer.parseInt(a[0]);
        long seed = Long.parseLong(a[1]);
        int R = Integer.parseInt(a[2]);
        Map<Long, String> vox = new HashMap<>();
        int groundY = 64;
        List<Spec> specs = Layouts.create(kind, seed, 0, groundY, 0, R);
        int sync = 0;
        int hx = Integer.getInteger("hx", 0);
        for (Spec s0 : specs) {
            Spec s = new Spec(s0.type, s0.x, s0.y, s0.z, s0.rot, s0.w, s0.d, s0.h + hx, s0.below + hx, s0.p);
            final int[] box = s.box();
            // имитация «по чанкам»: прогоняем 16x16 клипами, чтобы проверить швы
            for (int cx = Math.floorDiv(box[0], 16); cx <= Math.floorDiv(box[3], 16); cx++) {
                for (int cz = Math.floorDiv(box[2], 16); cz <= Math.floorDiv(box[5], 16); cz++) {
                    int[] clip = Boolean.getBoolean("whole") ? box : new int[]{Math.max(box[0], cx * 16), box[1], Math.max(box[2], cz * 16), Math.min(box[3], cx * 16 + 15), box[4], Math.min(box[5], cz * 16 + 15)};
                    Gen g = new Gen(new Gen.Sink() {
                        public void put(int x, int y, int z, String b) {
                            if (x < clip[0] || x > clip[3] || z < clip[2] || z > clip[5] || y < clip[1] || y > clip[4]) {
                                throw new RuntimeException("write outside clip " + x + "," + y + "," + z + " " + b);
                            }
                            vox.put(key(x, y, z), b);
                        }
                        public void foundation(int x, int z, int topY, int maxDepth, String block) {
                            for (int y = topY; y > topY - 3; y--) vox.putIfAbsent(key(x, y, z), block);
                        }
                        public void loot(int x, int y, int z, String t) {}
                    }, seed * 31 + s.x * 7 + s.z, s.x, s.y, s.z, s.rot, clip);
                    Blueprints.build(s, g);
                }
            }
        }
        try (PrintWriter w = new PrintWriter(a[3])) {
            for (Map.Entry<Long, String> e : vox.entrySet()) {
                long k = e.getKey();
                int y = (int) (k & 0xFFF); if (y > 2047) y -= 4096;
                int z = (int) ((k >> 12) & 0x3FFFFFF); if (z > 0x1FFFFFF) z -= 0x4000000;
                int x = (int) ((k >> 38) & 0x3FFFFFF); if (x > 0x1FFFFFF) x -= 0x4000000;
                if (!e.getValue().equals("minecraft:air")) w.println(x + " " + y + " " + z + " " + e.getValue());
            }
        }
        System.out.println("specs=" + specs.size() + " blocks=" + vox.size());
    }
    static long key(int x, int y, int z) { return ((long) (x & 0x3FFFFFF) << 38) | ((long) (z & 0x3FFFFFF) << 12) | (y & 0xFFF); }
}
