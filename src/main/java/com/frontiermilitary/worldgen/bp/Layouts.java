package com.frontiermilitary.worldgen.bp;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Планировки: малая база 50×50, бункер, большая военная база. Координаты — относительно центра (rel), поворот R·90°. */
public final class Layouts {
    private Layouts() {}

    public static final int SMALL = 0, BUNKER = 1, LARGE = 2;

    public static int padSize(int kind) {
        return kind == SMALL ? 50 : kind == BUNKER ? 36 : 112;
    }

    private static final int[] ROT_OF_FACING = {2, 3, 0, 1}; // N,E,S,W -> rot

    private static final class Ctx {
        final List<Spec> out = new ArrayList<>();
        final int cx, cy, cz, R, half;

        Ctx(int cx, int cy, int cz, int R, int pad) {
            this.cx = cx;
            this.cy = cy;
            this.cz = cz;
            this.R = R;
            this.half = pad / 2;
        }

        int rx(int x, int z) {
            int a = x, b = z;
            for (int i = 0; i < R; i++) {
                int na = -b - 1, nb = a;
                a = na;
                b = nb;
            }
            return a;
        }

        int rz(int x, int z) {
            int a = x, b = z;
            for (int i = 0; i < R; i++) {
                int na = -b - 1, nb = a;
                a = na;
                b = nb;
            }
            return b;
        }

        /** Прямоугольник rel [x0..x1]×[z0..z1], фасад f (0 N,1 E,2 S,3 W) в системе планировки. */
        void place(String type, int x0, int z0, int x1, int z1, int f, int p, int h, int below) {
            int ax = rx(x0, z0), az = rz(x0, z0), bx = rx(x1, z1), bz = rz(x1, z1);
            int X0 = cx + Math.min(ax, bx), X1 = cx + Math.max(ax, bx);
            int Z0 = cz + Math.min(az, bz), Z1 = cz + Math.max(az, bz);
            int ff = (f + R) % 4;
            int rot = ROT_OF_FACING[ff];
            int ox, oz, w, d;
            switch (rot) {
                case 0: ox = X0; oz = Z0; w = X1 - X0 + 1; d = Z1 - Z0 + 1; break;
                case 1: ox = X1; oz = Z0; d = X1 - X0 + 1; w = Z1 - Z0 + 1; break;
                case 2: ox = X1; oz = Z1; w = X1 - X0 + 1; d = Z1 - Z0 + 1; break;
                default: ox = X0; oz = Z1; d = X1 - X0 + 1; w = Z1 - Z0 + 1; break;
            }
            out.add(new Spec(type, ox, cy, oz, rot, w, d, h, below, p));
        }

        /** Плоская площадка без поворота (земля/периметр/дороги). */
        void flat(String type, int x0, int z0, int x1, int z1, int p, int h, int below) {
            int ax = rx(x0, z0), az = rz(x0, z0), bx = rx(x1, z1), bz = rz(x1, z1);
            int X0 = cx + Math.min(ax, bx), X1 = cx + Math.max(ax, bx);
            int Z0 = cz + Math.min(az, bz), Z1 = cz + Math.max(az, bz);
            out.add(new Spec(type, X0, cy, Z0, 0, X1 - X0 + 1, Z1 - Z0 + 1, h, below, p));
        }
    }

    public static List<Spec> create(int kind, long seed, int cx, int groundY, int cz, int R) {
        Random r = new Random(seed);
        int pad = padSize(kind);
        Ctx c = new Ctx(cx, groundY, cz, R, pad);
        int h = pad / 2;
        int gate = (2 + R) % 4; // ворота на «юге» планировки
        c.flat("ground", -h, -h, h - 1, h - 1, kind == LARGE ? 30 : 16, kind == LARGE ? 34 : 22, 18);
        switch (kind) {
            case SMALL: small(c, r, gate); break;
            case BUNKER: bunker(c, r, gate); break;
            default: large(c, r, gate); break;
        }
        return c.out;
    }

    // ------------------------------------------------------------------ малая база
    private static void small(Ctx c, Random r, int gate) {
        c.flat("perimeter", -25, -25, 24, 24, gate, 8, 0);
        int[][] towers = {{-23, -23}, {19, -23}, {-23, 19}, {19, 19}};
        for (int[] t : towers) {
            c.place("tower", t[0], t[1], t[0] + 4, t[1] + 4, 2, 10, 14, 0);
        }
        c.place("command", -6, -17, 6, -9, 2, 0, 12, 0);
        c.place("barracks", -20, -6, -10, 0, 2, 0, 7, 0);
        c.place("barracks", 10, -6, 20, 0, 2, 0, 7, 0);
        c.place("campfire", -3, -5, 3, 1, 2, 0, 4, 0);
        c.place("genyard", 13, 8, 22, 16, 2, 0, 8, 0);
        c.place("canopy", -21, 8, -11, 16, 2, r.nextInt(8), 7, 0);
        c.place("guard", 6, 16, 11, 20, 2, 0, 6, 0);
        c.place("nest", -9, 17, -5, 20, 2, 0, 4, 0);
        c.place("nest", 14, 19, 18, 22, 2, 0, 4, 0);
        c.place("nest", -4, -21, 0, -18, 0, 0, 4, 0);
        if (r.nextBoolean()) {
            c.place("canopy", 2, 8, 10, 14, 2, r.nextInt(8), 7, 0);
        }
    }

    // ------------------------------------------------------------------ бункер
    private static void bunker(Ctx c, Random r, int gate) {
        c.flat("perimeter", -18, -18, 17, 17, gate, 8, 0);
        c.place("bunker", -10, -12, 10, 12, 2, 0, 8, 9);
        c.place("nest", -16, -16, -12, -13, 2, 0, 4, 0);
        c.place("nest", 12, -16, 16, -13, 2, 0, 4, 0);
        c.place("nest", -16, 12, -12, 15, 2, 0, 4, 0);
        c.place("nest", 12, 12, 16, 15, 2, 0, 4, 0);
    }

    // ------------------------------------------------------------------ большая база
    private static void large(Ctx c, Random r, int gate) {
        c.flat("perimeter", -56, -56, 55, 55, gate + 4, 8, 0);
        // дороги
        c.flat("road", -3, -19, 3, 54, 0, 1, 0);
        c.flat("road", -53, -19, 52, -15, 0, 1, 0);
        c.flat("road", -53, 4, 52, 8, 0, 1, 0);
        c.flat("parade", -14, -13, 14, 2, 0, 12, 0);
        // башни
        int[][] towers = {{-53, -53}, {49, -53}, {-53, 49}, {49, 49}};
        for (int[] t : towers) {
            c.place("tower", t[0], t[1], t[0] + 4, t[1] + 4, 2, 13, 17, 0);
        }
        c.place("tower", -2, -55, 2, -51, 2, 13, 17, 0);
        // север: ангары и штаб
        c.place("hangar", -52, -47, -17, -20, 2, r.nextInt(2), 17, 0);
        c.place("hangar", 16, -47, 51, -20, 2, r.nextInt(2), 17, 0);
        c.place("hq", -14, -47, 14, -31, 2, 0, 26, 0);
        // центр
        c.place("helipad", -52, -12, -38, 2, 2, 0, 12, 0);
        c.place("vehicleshed", 15, -12, 26, 2, 2, 0, 8, 0);
        c.place("vehicleshed", 28, -12, 39, 2, 2, 1, 8, 0);
        c.place("vehicleshed", 41, -12, 52, 2, 2, 2, 8, 0);
        // юг: жильё и службы
        c.place("barracks", -52, 9, -29, 17, 2, 0, 7, 0);
        c.place("barracks", -52, 21, -29, 29, 2, 0, 7, 0);
        c.place("barracks", -52, 33, -29, 41, 2, 0, 7, 0);
        c.place("mess", -24, 9, -6, 23, 0, 0, 7, 0);
        c.place("medical", -24, 27, -8, 39, 0, 0, 7, 0);
        c.place("genyard", 0, 10, 9, 18, 2, 0, 8, 0);
        c.place("containers", 13, 9, 27, 23, 2, 0, 5, 0);
        c.place("ammodepot", 30, 9, 52, 25, 0, 0, 10, 0);
        c.place("bunker", 14, 28, 34, 52, 0, 0, 8, 9);
        c.place("radionode", 36, 30, 51, 38, 2, 0, 34, 0);
        c.place("guardhouse", -12, 44, -7, 50, 2, 0, 7, 0);
        c.place("guardhouse", 7, 44, 12, 50, 2, 0, 7, 0);
        c.place("campfire", -3, 12, 3, 18, 2, 0, 4, 0);
        c.place("nest", -4, 40, 0, 43, 2, 0, 4, 0);
        c.place("nest", 2, 40, 6, 43, 2, 0, 4, 0);
    }
}
