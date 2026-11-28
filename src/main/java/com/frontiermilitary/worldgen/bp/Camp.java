package com.frontiermilitary.worldgen.bp;

import static com.frontiermilitary.worldgen.bp.P.*;
import static com.frontiermilitary.worldgen.bp.Bld.*;

/** Планировка площадки: выравнивание, дороги, периметр с колючей проволокой. */
public final class Camp {
    private Camp() {}

    private static final String[] GROUND = {GRAVEL, "minecraft:cobblestone", "minecraft:andesite", "minecraft:stone", "minecraft:packed_mud"};
    private static final int[] GROUND_W = {10, 3, 3, 2, 2};

    /** Выравнивание площадки w×d: фундамент, срезка рельефа, покрытие (без блоков из тега dirt — чтобы не росли деревья). */
    public static void ground(Gen g, int w, int d, int clearH) {
        g.foundation(0, 0, w - 1, d - 1, -1, 18, "minecraft:dirt");
        g.fill(0, 1, 0, w - 1, clearH, d - 1, Gen.AIR);
        g.fillMix(0, 0, 0, w - 1, 0, d - 1, GROUND, GROUND_W, 7);
        g.fill(0, -1, 0, w - 1, -1, d - 1, "minecraft:stone");
    }

    /** Полоса дороги по X (z1..z2) или по Z с пунктирной осевой. */
    public static void roadX(Gen g, int x1, int x2, int z1, int z2) {
        g.fill(x1, 0, z1, x2, 0, z2, GRAY);
        g.fill(x1, 0, z1, x2, 0, z1, LGRAY);
        g.fill(x1, 0, z2, x2, 0, z2, LGRAY);
        int zc = (z1 + z2) / 2;
        for (int x = x1; x <= x2; x++) {
            if (x % 4 < 2) {
                g.set(x, 0, zc, YELLOW);
            }
        }
    }

    public static void roadZ(Gen g, int x1, int x2, int z1, int z2) {
        g.fill(x1, 0, z1, x2, 0, z2, GRAY);
        g.fill(x1, 0, z1, x1, 0, z2, LGRAY);
        g.fill(x2, 0, z1, x2, 0, z2, LGRAY);
        int xc = (x1 + x2) / 2;
        for (int z = z1; z <= z2; z++) {
            if (z % 4 < 2) {
                g.set(xc, 0, z, YELLOW);
            }
        }
    }

    /**
     * Периметр. gate: сторона ворот 0=N 1=E 2=S 3=W; inset — отступ кольца от края площадки; style 0 — лёгкий забор
     * (малая база), 1 — бетонный барьер + забор (большая). Проволока-концертина — снаружи.
     */
    public static void perimeter(Gen g, int w, int d, int gate, int inset, int style) {
        int x1 = inset, x2 = w - 1 - inset, z1 = inset, z2 = d - 1 - inset;
        int cx = w / 2, cz = d / 2;
        int gw = 4; // полуширина проёма
        for (int x = x1; x <= x2; x++) {
            boolean gateN = gate == 0 && Math.abs(x - cx) <= gw - 1 + (x < cx ? 1 : 0);
            boolean gateS = gate == 2 && Math.abs(x - cx) <= gw - 1 + (x < cx ? 1 : 0);
            if (!gateN) {
                fenceCell(g, x, z1, style);
            }
            if (!gateS) {
                fenceCell(g, x, z2, style);
            }
        }
        for (int z = z1 + 1; z <= z2 - 1; z++) {
            boolean gateW = gate == 3 && Math.abs(z - cz) <= gw - 1 + (z < cz ? 1 : 0);
            boolean gateE = gate == 1 && Math.abs(z - cz) <= gw - 1 + (z < cz ? 1 : 0);
            if (!gateW) {
                fenceCell(g, x1, z, style);
            }
            if (!gateE) {
                fenceCell(g, x2, z, style);
            }
        }
        // колючая проволока снаружи
        int o = inset - 1;
        if (o >= 0) {
            for (int x = x1 - 1; x <= x2 + 1; x++) {
                boolean gateN = gate == 0 && Math.abs(x - cx) <= gw + (x < cx ? 1 : 0);
                boolean gateS = gate == 2 && Math.abs(x - cx) <= gw + (x < cx ? 1 : 0);
                if (!gateN) {
                    g.set(x, 1, z1 - 1, razor("x"));
                }
                if (!gateS) {
                    g.set(x, 1, z2 + 1, razor("x"));
                }
            }
            for (int z = z1; z <= z2; z++) {
                boolean gateW = gate == 3 && Math.abs(z - cz) <= gw + (z < cz ? 1 : 0);
                boolean gateE = gate == 1 && Math.abs(z - cz) <= gw + (z < cz ? 1 : 0);
                if (!gateW) {
                    g.set(x1 - 1, 1, z, razor("z"));
                }
                if (!gateE) {
                    g.set(x2 + 1, 1, z, razor("z"));
                }
            }
        }
        // столбы с лампами и КПП-колонны у ворот
        int step = style == 0 ? 10 : 14;
        for (int x = x1 + step / 2; x <= x2 - 2; x += step) {
            pole(g, x, z1 + 1);
            pole(g, x, z2 - 1);
        }
        for (int z = z1 + step / 2 + 4; z <= z2 - 2; z += step) {
            pole(g, x1 + 1, z);
            pole(g, x2 - 1, z);
        }
        // ворота: колонны, балка и ёжи
        int gx = gate == 0 || gate == 2 ? cx : (gate == 1 ? x2 : x1);
        int gz = gate == 1 || gate == 3 ? cz : (gate == 0 ? z1 : z2);
        boolean ns = gate == 0 || gate == 2;
        int sgn = (gate == 2 || gate == 1) ? 1 : -1;
        for (int k = -gw; k <= gw; k += 2 * gw - 1) {
            int px = ns ? gx + (k < 0 ? -gw : gw - 1) : gx;
            int pz = ns ? gz : gz + (k < 0 ? -gw : gw - 1);
            g.fill(px, 1, pz, px, 5, pz, HULL);
            g.set(px, 6, pz, LAMP_UP);
        }
        if (ns) {
            g.fill(gx - gw, 5, gz, gx + gw - 1, 5, gz, HAZ);
            g.set(gx - 2, 1, gz + sgn * 4, TRAP);
            g.set(gx + 1, 1, gz + sgn * 4, TRAP);
            g.set(gx - 3, 1, gz + sgn * 6, TRAP);
            g.set(gx + 2, 1, gz + sgn * 6, TRAP);
        } else {
            g.fill(gx, 5, gz - gw, gx, 5, gz + gw - 1, HAZ);
            g.set(gx + sgn * 4, 1, gz - 2, TRAP);
            g.set(gx + sgn * 4, 1, gz + 1, TRAP);
            g.set(gx + sgn * 6, 1, gz - 3, TRAP);
            g.set(gx + sgn * 6, 1, gz + 2, TRAP);
        }
    }

    private static void fenceCell(Gen g, int x, int z, int style) {
        if (style == 1) {
            g.connFill(x, 1, z, x, 2, z, "wall", BARRIER);
            g.conn(x, 3, z, "fence", FENCE);
            g.conn(x, 4, z, "fence", FENCE);
        } else {
            g.conn(x, 1, z, "fence", FENCE);
            g.conn(x, 2, z, "fence", FENCE);
        }
    }

    private static void pole(Gen g, int x, int z) {
        g.fill(x, 1, z, x, 5, z, HULL);
        g.set(x, 6, z, LAMP_UP);
    }
}
