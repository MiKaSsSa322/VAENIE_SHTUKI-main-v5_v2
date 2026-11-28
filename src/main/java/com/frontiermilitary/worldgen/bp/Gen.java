package com.frontiermilitary.worldgen.bp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Мини-DSL для описания построек строками-блоками («namespace:id[prop=value]»). Не зависит от Minecraft —
 * поэтому генераторы можно запускать и проверять отдельно (tools/bp_preview).
 * Координаты постройки — локальные (x вправо, z вперёд-на-юг, y вверх), поворот rot*90° по часовой применяется при записи.
 * ВАЖНО: любые решения (rnd) принимаются в коде постройки одинаково при каждом запуске; запись за пределы клип-бокса
 * просто отбрасывается, поэтому результат не зависит от того, в каком порядке генерируются чанки.
 */
public class Gen {
    public interface Sink {
        void put(int x, int y, int z, String block);

        /** Достроить колонку вниз от topY до твёрдого грунта (не глубже maxDepth). */
        void foundation(int x, int z, int topY, int maxDepth, String block);

        void loot(int x, int y, int z, String table);
    }

    public static final String AIR = "minecraft:air";
    private static final String[] DIRS = {"north", "east", "south", "west"};

    private final Sink sink;
    public final Random rnd;
    public final int ox, oy, oz, rot;
    private final long seed;
    private final int cx1, cy1, cz1, cx2, cy2, cz2;
    private int lx1, lx2, lz1, lz2;
    private final Map<String, String> rotCache = new HashMap<>();

    private static final class Conn {
        final String kind;
        final String id;

        Conn(String kind, String id) {
            this.kind = kind;
            this.id = id;
        }
    }

    private final Map<Long, Conn> conns = new HashMap<>();
    private final Map<Long, int[]> connPos = new HashMap<>();

    /** clip = {x1,y1,z1,x2,y2,z2} в мировых координатах (включительно). */
    public Gen(Sink sink, long seed, int ox, int oy, int oz, int rot, int[] clip) {
        this.sink = sink;
        this.seed = seed;
        this.rnd = new Random(seed);
        this.ox = ox;
        this.oy = oy;
        this.oz = oz;
        this.rot = ((rot % 4) + 4) % 4;
        cx1 = clip[0];
        cy1 = clip[1];
        cz1 = clip[2];
        cx2 = clip[3];
        cy2 = clip[4];
        cz2 = clip[5];
        int[] a = toLocal(cx1, cz1);
        int[] b = toLocal(cx2, cz2);
        lx1 = Math.min(a[0], b[0]);
        lx2 = Math.max(a[0], b[0]);
        lz1 = Math.min(a[1], b[1]);
        lz2 = Math.max(a[1], b[1]);
    }

    // ------------------------------------------------------------------ геометрия
    public int wx(int lx, int lz) {
        switch (rot) {
            case 0: return ox + lx;
            case 1: return ox - lz;
            case 2: return ox - lx;
            default: return ox + lz;
        }
    }

    public int wz(int lx, int lz) {
        switch (rot) {
            case 0: return oz + lz;
            case 1: return oz + lx;
            case 2: return oz - lz;
            default: return oz - lx;
        }
    }

    private int[] toLocal(int x, int z) {
        int dx = x - ox, dz = z - oz;
        switch (rot) {
            case 0: return new int[]{dx, dz};
            case 1: return new int[]{dz, -dx};
            case 2: return new int[]{-dx, -dz};
            default: return new int[]{-dz, dx};
        }
    }

    /** Мировой бокс постройки {x1,y1,z1,x2,y2,z2} с локальным размером w (x) × d (z) × h (y), начало в (ox,oy,oz). */
    public static int[] bounds(int ox, int oy, int oz, int rot, int w, int d, int h, int below) {
        int x1, x2, z1, z2;
        switch (((rot % 4) + 4) % 4) {
            case 0: x1 = ox; x2 = ox + w - 1; z1 = oz; z2 = oz + d - 1; break;
            case 1: x1 = ox - (d - 1); x2 = ox; z1 = oz; z2 = oz + w - 1; break;
            case 2: x1 = ox - (w - 1); x2 = ox; z1 = oz - (d - 1); z2 = oz; break;
            default: x1 = ox; x2 = ox + d - 1; z1 = oz - (w - 1); z2 = oz; break;
        }
        return new int[]{x1, oy - below, z1, x2, oy + h, z2};
    }

    /** Детерминированный «случайный» 0..1 по мировой позиции. */
    public double hash(int x, int y, int z, int salt) {
        long h = seed * 0x9E3779B97F4A7C15L + x * 0x632BE59BD9B4E019L + y * 0x85157AF5L + z * 0xC2B2AE3D27D4EB4FL + salt * 0x165667B19E3779F9L;
        h ^= h >>> 33;
        h *= 0xFF51AFD7ED558CCDL;
        h ^= h >>> 33;
        h *= 0xC4CEB9FE1A85EC53L;
        h ^= h >>> 33;
        return (h >>> 11) / (double) (1L << 53);
    }

    /** Позиционный шанс по локальным координатам. */
    public boolean chance(int lx, int ly, int lz, double p, int salt) {
        return hash(wx(lx, lz), oy + ly, wz(lx, lz), salt) < p;
    }

    // ------------------------------------------------------------------ вращение строк-блоков
    private String rotBlock(String b) {
        if (rot == 0 || b.indexOf('[') < 0) {
            return b;
        }
        String cached = rotCache.get(b);
        if (cached != null) {
            return cached;
        }
        String r = b;
        int i = r.indexOf("facing=");
        if (i >= 0) {
            int s = i + 7;
            int e = s;
            while (e < r.length() && Character.isLetter(r.charAt(e))) {
                e++;
            }
            String d = r.substring(s, e);
            for (int k = 0; k < 4; k++) {
                if (DIRS[k].equals(d)) {
                    r = r.substring(0, s) + DIRS[(k + rot) % 4] + r.substring(e);
                    break;
                }
            }
        }
        if (rot % 2 == 1) {
            if (r.contains("axis=x")) {
                r = r.replace("axis=x", "axis=z");
            } else if (r.contains("axis=z")) {
                r = r.replace("axis=z", "axis=x");
            }
        }
        rotCache.put(b, r);
        return r;
    }

    // ------------------------------------------------------------------ запись
    public void set(int x, int y, int z, String b) {
        if (x < lx1 || x > lx2 || z < lz1 || z > lz2) {
            return;
        }
        int wy = oy + y;
        if (wy < cy1 || wy > cy2) {
            return;
        }
        sink.put(wx(x, z), wy, wz(x, z), rotBlock(b));
    }

    public void fill(int x1, int y1, int z1, int x2, int y2, int z2, String b) {
        int ax = Math.max(Math.min(x1, x2), lx1), bx = Math.min(Math.max(x1, x2), lx2);
        int az = Math.max(Math.min(z1, z2), lz1), bz = Math.min(Math.max(z1, z2), lz2);
        int ay = Math.max(Math.min(y1, y2), cy1 - oy), by = Math.min(Math.max(y1, y2), cy2 - oy);
        String rb = rotBlock(b);
        for (int x = ax; x <= bx; x++) {
            for (int z = az; z <= bz; z++) {
                int wxx = wx(x, z), wzz = wz(x, z);
                for (int y = ay; y <= by; y++) {
                    sink.put(wxx, oy + y, wzz, rb);
                }
            }
        }
    }

    /** Заливка со случайным (позиционным) выбором из набора; weights — относительные веса. */
    public void fillMix(int x1, int y1, int z1, int x2, int y2, int z2, String[] blocks, int[] weights, int salt) {
        int total = 0;
        for (int w : weights) {
            total += w;
        }
        int ax = Math.max(Math.min(x1, x2), lx1), bx = Math.min(Math.max(x1, x2), lx2);
        int az = Math.max(Math.min(z1, z2), lz1), bz = Math.min(Math.max(z1, z2), lz2);
        int ay = Math.max(Math.min(y1, y2), cy1 - oy), by = Math.min(Math.max(y1, y2), cy2 - oy);
        for (int x = ax; x <= bx; x++) {
            for (int z = az; z <= bz; z++) {
                int wxx = wx(x, z), wzz = wz(x, z);
                for (int y = ay; y <= by; y++) {
                    double h = hash(wxx, oy + y, wzz, salt) * total;
                    int k = 0;
                    while (k < weights.length - 1 && h >= weights[k]) {
                        h -= weights[k];
                        k++;
                    }
                    sink.put(wxx, oy + y, wzz, rotBlock(blocks[k]));
                }
            }
        }
    }

    /** Четыре вертикальные стены (без пола и потолка). */
    public void walls(int x1, int y1, int z1, int x2, int y2, int z2, String b) {
        fill(x1, y1, z1, x2, y2, z1, b);
        fill(x1, y1, z2, x2, y2, z2, b);
        fill(x1, y1, z1, x1, y2, z2, b);
        fill(x2, y1, z1, x2, y2, z2, b);
    }

    /** Коробка: стены, пол и потолок материалом b, внутри воздух. */
    public void shell(int x1, int y1, int z1, int x2, int y2, int z2, String b) {
        fill(x1, y1, z1, x2, y2, z2, b);
        fill(x1 + 1, y1 + 1, z1 + 1, x2 - 1, y2 - 1, z2 - 1, AIR);
    }

    public void foundation(int x1, int z1, int x2, int z2, int y, int maxDepth, String b) {
        int ax = Math.max(Math.min(x1, x2), lx1), bx = Math.min(Math.max(x1, x2), lx2);
        int az = Math.max(Math.min(z1, z2), lz1), bz = Math.min(Math.max(z1, z2), lz2);
        for (int x = ax; x <= bx; x++) {
            for (int z = az; z <= bz; z++) {
                sink.foundation(wx(x, z), wz(x, z), oy + y, maxDepth, b);
            }
        }
    }

    // ------------------------------------------------------------------ вспомогательные блоки
    public void door(int x, int y, int z, String id, String facing, String hinge) {
        set(x, y, z, id + "[facing=" + facing + ",half=lower,hinge=" + hinge + ",open=false]");
        set(x, y + 1, z, id + "[facing=" + facing + ",half=upper,hinge=" + hinge + ",open=false]");
    }

    public void chest(int x, int y, int z, String facing, String lootTable) {
        set(x, y, z, "minecraft:chest[facing=" + facing + "]");
        if (x >= lx1 && x <= lx2 && z >= lz1 && z <= lz2 && oy + y >= cy1 && oy + y <= cy2) {
            sink.loot(wx(x, z), oy + y, wz(x, z), lootTable);
        }
    }

    // ------------------------------------------------------------------ соединяемые блоки
    private static long key(int x, int y, int z) {
        return ((long) (x & 0x3FFFFFF) << 38) | ((long) (z & 0x3FFFFFF) << 12) | (y & 0xFFF);
    }

    /** kind: fence | wall | bars | cable | node. */
    public void conn(int x, int y, int z, String kind, String id) {
        int wxx = wx(x, z), wzz = wz(x, z), wyy = oy + y;
        long k = key(wxx, wyy, wzz);
        conns.put(k, new Conn(kind, id));
        connPos.put(k, new int[]{wxx, wyy, wzz});
    }

    public void connFill(int x1, int y1, int z1, int x2, int y2, int z2, String kind, String id) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
            for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) {
                for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
                    conn(x, y, z, kind, id);
                }
            }
        }
    }

    /** Блок, к которому подключается кабель (генератор, прожектор): ставится обычным set + регистрируется здесь. */
    public void node(int x, int y, int z) {
        conn(x, y, z, "node", null);
    }

    private Conn at(int x, int y, int z) {
        return conns.get(key(x, y, z));
    }

    private static boolean linkable(Conn c, String kind) {
        if (c == null) {
            return false;
        }
        if (kind.equals("cable")) {
            return c.kind.equals("cable") || c.kind.equals("node");
        }
        return c.kind.equals("fence") || c.kind.equals("wall") || c.kind.equals("bars");
    }

    /** Разрешает все соединяемые блоки (заборы, стены, решётки, кабели) и записывает их. Вызывать в конце постройки. */
    public void finish() {
        for (Map.Entry<Long, Conn> e : conns.entrySet()) {
            Conn c = e.getValue();
            if (c.kind.equals("node")) {
                continue;
            }
            int[] p = connPos.get(e.getKey());
            int x = p[0], y = p[1], z = p[2];
            if (x < cx1 || x > cx2 || y < cy1 || y > cy2 || z < cz1 || z > cz2) {
                continue;
            }
            boolean n = linkable(at(x, y, z - 1), c.kind);
            boolean ea = linkable(at(x + 1, y, z), c.kind);
            boolean s = linkable(at(x, y, z + 1), c.kind);
            boolean w = linkable(at(x - 1, y, z), c.kind);
            String state;
            switch (c.kind) {
                case "cable": {
                    boolean u = linkable(at(x, y + 1, z), "cable");
                    boolean d = linkable(at(x, y - 1, z), "cable");
                    state = c.id + "[north=" + n + ",east=" + ea + ",south=" + s + ",west=" + w + ",up=" + u + ",down=" + d + ",powered=false]";
                    break;
                }
                case "wall": {
                    boolean above = at(x, y + 1, z) != null && at(x, y + 1, z).kind.equals("wall");
                    String sn = n ? (above ? "tall" : "low") : "none";
                    String se = ea ? (above ? "tall" : "low") : "none";
                    String ss = s ? (above ? "tall" : "low") : "none";
                    String sw = w ? (above ? "tall" : "low") : "none";
                    boolean straight = (n && s && !ea && !w) || (ea && w && !n && !s);
                    boolean up = above || !straight;
                    state = c.id + "[north=" + sn + ",east=" + se + ",south=" + ss + ",west=" + sw + ",up=" + up + "]";
                    break;
                }
                default:
                    state = c.id + "[north=" + n + ",east=" + ea + ",south=" + s + ",west=" + w + "]";
                    break;
            }
            sink.put(x, y, z, state);
        }
    }
}
