package com.frontiermilitary.worldgen.bp;

import static com.frontiermilitary.worldgen.bp.P.*;

/** Общие элементы и малые постройки. Локальные координаты: пол здания y=0, ходьба по y=1, «фасад» — сторона z=d-1 (юг). */
public final class Bld {
    private Bld() {}

    public static final String LOOT_ARMORY = "frontiermilitary:chests/armory";
    public static final String LOOT_SUPPLY = "frontiermilitary:chests/supply";
    public static final String LOOT_MEDICAL = "frontiermilitary:chests/medical";
    public static final String LOOT_BARRACKS = "frontiermilitary:chests/barracks";

    // ------------------------------------------------------------------ мебель
    public static void chair(Gen g, int x, int y, int z, String f) {
        g.set(x, y, z, "frontiermilitary:wooden_chair[facing=" + f + "]");
    }

    public static void cot(Gen g, int x, int y, int z, String f) {
        g.set(x, y, z, "frontiermilitary:field_cot[facing=" + f + "]");
    }

    public static void locker(Gen g, int x, int y, int z, String f) {
        g.set(x, y, z, "frontiermilitary:metal_locker[facing=" + f + "]");
    }

    public static void table(Gen g, int x, int y, int z) {
        g.set(x, y, z, "minecraft:spruce_slab[type=top]");
    }

    public static void mapTable(Gen g, int x, int y, int z, String f) {
        g.set(x, y, z, "frontiermilitary:map_table[facing=" + f + "]");
    }

    public static void radio(Gen g, int x, int y, int z, String f) {
        g.set(x, y, z, "frontiermilitary:radio_station[facing=" + f + "]");
    }

    public static void bench(Gen g, int x, int y, int z, String f) {
        g.set(x, y, z, "frontiermilitary:armory_workbench[facing=" + f + "]");
    }

    public static void lampCeil(Gen g, int x, int y, int z) {
        g.set(x, y, z, LAMP_DOWN);
    }

    public static void sign(Gen g, int x, int y, int z, String f) {
        g.set(x, y, z, "frontiermilitary:warning_sign[facing=" + f + "]");
    }

    /** Стопка ящиков высотой до h со случайным типом. */
    public static void crates(Gen g, int x, int y, int z, int h, int salt) {
        for (int i = 0; i < h; i++) {
            boolean ammo = g.chance(x, y + i, z, 0.5, salt);
            g.set(x, y + i, z, ammo ? AMMO : SUPPLY);
        }
    }

    public static void door(Gen g, int x, int y, int z, String f, boolean iron) {
        g.door(x, y, z, iron ? "minecraft:iron_door" : "minecraft:dark_oak_door", f, "left");
    }

    // ------------------------------------------------------------------ каркас здания
    /** Коробка с полом, крышей, дверью по центру южной стены и окнами. */
    public static void house(Gen g, int w, int d, int h, String wall, String floor, String roof, int doorX, boolean windows) {
        g.foundation(0, 0, w - 1, d - 1, -1, 12, "minecraft:dirt");
        g.fill(0, 0, 0, w - 1, 0, d - 1, floor);
        g.fill(0, 1, 0, w - 1, h + 1, d - 1, Gen.AIR);
        g.walls(0, 1, 0, w - 1, h - 1, d - 1, wall);
        g.fill(0, h, 0, w - 1, h, d - 1, roof);
        if (windows) {
            for (int x = 3; x < w - 3; x += 4) {
                g.fill(x, 2, 0, x + 1, 3, 0, AGLASS);
                g.fill(x, 2, d - 1, x + 1, 3, d - 1, AGLASS);
            }
            for (int z = 3; z < d - 3; z += 4) {
                g.fill(0, 2, z, 0, 3, z + 1, AGLASS);
                g.fill(w - 1, 2, z, w - 1, 3, z + 1, AGLASS);
            }
        }
        g.fill(doorX, 1, d - 1, doorX, 3, d - 1, Gen.AIR);
        door(g, doorX, 1, d - 1, "south", false);
        // козырёк и опоры по углам
        g.fill(0, 1, 0, 0, h - 1, 0, HULL);
        g.fill(w - 1, 1, 0, w - 1, h - 1, 0, HULL);
        g.fill(0, 1, d - 1, 0, h - 1, d - 1, HULL);
        g.fill(w - 1, 1, d - 1, w - 1, h - 1, d - 1, HULL);
    }

    // ------------------------------------------------------------------ вышка
    public static void tower(Gen g, int h) {
        g.foundation(0, 0, 4, 4, -1, 12, "minecraft:dirt");
        g.fill(0, 0, 0, 4, 0, 4, CONC);
        g.fill(1, 1, 1, 3, h - 5, 3, Gen.AIR);
        g.walls(0, 1, 0, 4, h - 5, 4, CAMO);
        for (int[] c : new int[][]{{0, 0}, {4, 0}, {0, 4}, {4, 4}}) {
            g.fill(c[0], 1, c[1], c[0], h, c[1], HULL);
        }
        g.fill(2, 1, 4, 2, 2, 4, Gen.AIR);
        door(g, 2, 1, 4, "south", true);
        g.fill(2, 1, 1, 2, h - 4, 1, "minecraft:ladder[facing=south]");
        g.fill(0, h - 4, 0, 4, h - 4, 4, PLANKS);
        g.set(2, h - 4, 1, Gen.AIR);
        g.fill(1, h - 3, 1, 3, h, 3, Gen.AIR);
        // парапет из мешков и решётки
        g.walls(0, h - 3, 0, 4, h - 3, 4, SAND);
        g.walls(0, h - 2, 0, 4, h - 2, 4, BARS);
        g.walls(0, h - 1, 0, 4, h - 1, 4, BARS);
        g.set(2, h - 2, 4, Gen.AIR);
        g.set(2, h - 1, 4, Gen.AIR);
        g.fill(0, h, 0, 4, h, 4, CORR);
        g.fill(-1, h, -1, 5, h, -1, CORR);
        g.fill(-1, h, 5, 5, h, 5, CORR);
        g.set(2, h - 1, 2, LAMP_DOWN);
        g.set(2, h + 1, 2, LAMP_UP);
        for (int[] c : new int[][]{{-1, -1}, {5, -1}, {-1, 5}, {5, 5}}) {
            g.fill(c[0], 1, c[1], c[0], h - 1, c[1], Gen.AIR);
        }
        g.set(2, h - 3, 2, "frontiermilitary:ammo_crate");
        g.set(1, h - 3, 1, "frontiermilitary:supply_crate");
    }

    // ------------------------------------------------------------------ укрытия и мелочи
    /** Пулемётное гнездо из мешков: П-образная стена 2 блока высотой, открыта на юг. */
    public static void nest(Gen g) {
        g.foundation(0, 0, 4, 3, -1, 8, "minecraft:dirt");
        g.fill(0, 0, 0, 4, 0, 3, GRAVEL);
        g.fill(0, 1, 0, 4, 2, 3, Gen.AIR);
        g.fill(0, 1, 0, 4, 2, 0, SAND);
        g.fill(0, 1, 0, 0, 2, 3, SAND);
        g.fill(4, 1, 0, 4, 2, 3, SAND);
        g.set(1, 1, 3, SAND);
        g.set(3, 1, 3, SAND);
        g.set(2, 1, 1, AMMO);
        chair(g, 2, 1, 2, "north");
    }

    public static void campfire(Gen g) {
        g.foundation(0, 0, 6, 6, -1, 8, "minecraft:dirt");
        g.fill(0, 0, 0, 6, 0, 6, GRAVEL);
        g.fill(0, 1, 0, 6, 3, 6, Gen.AIR);
        g.set(3, 0, 3, "minecraft:cobblestone");
        g.set(3, 1, 3, "minecraft:campfire[lit=true,facing=north]");
        for (int[] c : new int[][]{{2, 3}, {4, 3}, {3, 2}, {3, 4}, {2, 2}, {4, 4}}) {
            g.set(c[0], 0, c[1], "minecraft:cobblestone");
        }
        chair(g, 3, 1, 1, "south");
        chair(g, 3, 1, 5, "north");
        chair(g, 1, 1, 3, "east");
        chair(g, 5, 1, 3, "west");
        g.set(1, 1, 1, "minecraft:spruce_log[axis=x]");
        g.set(5, 1, 5, "minecraft:spruce_log[axis=z]");
    }

    /** Навес из маскировочной сети над ящиками. */
    public static void canopy(Gen g, int w, int d, int variant) {
        g.foundation(0, 0, w - 1, d - 1, -1, 8, "minecraft:dirt");
        g.fill(0, 0, 0, w - 1, 0, d - 1, GRAVEL);
        g.fill(0, 1, 0, w - 1, 6, d - 1, Gen.AIR);
        for (int x = 0; x < w; x += w - 1) {
            for (int z = 0; z < d; z += d - 1) {
                g.fill(x, 1, z, x, 4, z, LOG);
            }
        }
        g.fill(w / 2, 1, 0, w / 2, 4, 0, LOG);
        g.fill(w / 2, 1, d - 1, w / 2, 4, d - 1, LOG);
        g.fill(0, 5, 0, w - 1, 5, d - 1, NET);
        g.fill(0, 4, 0, w - 1, 4, 0, "minecraft:spruce_slab[type=top]");
        g.fill(0, 4, d - 1, w - 1, 4, d - 1, "minecraft:spruce_slab[type=top]");
        // стеллажи с ящиками
        for (int x = 2; x < w - 2; x += 2) {
            crates(g, x, 1, 2, 1 + (x * 7 + variant) % 3, 11);
            if (d > 6) {
                crates(g, x, 1, d - 3, 1 + (x * 5 + variant) % 2, 12);
            }
        }
        g.set(1, 1, d / 2, "minecraft:barrel[facing=up]");
        g.set(w - 2, 1, d / 2, "minecraft:barrel[facing=up]");
        g.chest(w / 2, 1, d / 2, "south", LOOT_SUPPLY);
        g.set(w / 2, 4, d / 2, LAMP_DOWN);
        g.set(w / 2, 5, d / 2, NET); // под лампой
    }

    /** Электростанция: два генератора, кабели, прожекторы на опоре, бочки. */
    public static void genYard(Gen g) {
        int w = 10, d = 9;
        g.foundation(0, 0, w - 1, d - 1, -1, 8, "minecraft:dirt");
        g.fill(0, 0, 0, w - 1, 0, d - 1, CONC);
        g.fill(0, 1, 0, w - 1, 7, d - 1, Gen.AIR);
        g.connFill(0, 1, 0, w - 1, 1, 0, "fence", FENCE);
        g.connFill(0, 1, 0, 0, 1, d - 1, "fence", FENCE);
        g.connFill(w - 1, 1, 0, w - 1, 1, d - 1, "fence", FENCE);
        g.connFill(0, 1, d - 1, 3, 1, d - 1, "fence", FENCE);
        g.connFill(6, 1, d - 1, w - 1, 1, d - 1, "fence", FENCE);
        // генераторы (топливо 2 бака, выключены)
        String gen = "frontiermilitary:field_generator[fuel=2,stage=0,facing=south]";
        g.set(2, 1, 2, gen);
        g.node(2, 1, 2);
        g.set(7, 1, 2, gen);
        g.node(7, 1, 2);
        g.connFill(2, 1, 3, 7, 1, 3, "cable", CABLE);
        g.connFill(4, 2, 3, 4, 5, 3, "cable", CABLE);
        // прожекторы на опоре
        String fl = "frontiermilitary:floodlight[facing=south,lit=false]";
        g.set(3, 5, 3, fl);
        g.node(3, 5, 3);
        g.set(5, 5, 3, fl);
        g.node(5, 5, 3);
        g.set(4, 2, 4, fl);
        g.node(4, 2, 4);
        // топливо
        g.set(1, 1, 6, DRUM);
        g.set(2, 1, 6, DRUM);
        g.set(1, 2, 6, DRUM);
        g.set(8, 1, 6, DRUM);
        g.set(7, 1, 6, DRUM);
        g.set(8, 1, 5, "minecraft:barrel[facing=up]");
        sign(g, 5, 1, 1, "south");
        g.set(0, 2, 0, LAMP_UP);
    }

    /** Противотанковые ежи в шахматном порядке. */
    public static void trapField(Gen g, int w, int d) {
        for (int x = 0; x < w; x += 3) {
            for (int z = (x / 3) % 2 == 0 ? 0 : 1; z < d; z += 3) {
                g.set(x, 1, z, TRAP);
            }
        }
    }

    public static void hescoLine(Gen g, int x1, int z1, int x2, int z2) {
        g.fill(x1, 1, z1, x2, 2, z2, HESCO);
    }

    /** Мачта с лампой и растяжками (решётчатая). */
    public static void mast(Gen g, int h) {
        g.fill(0, 0, 0, 4, 0, 4, CONC);
        for (int[] c : new int[][]{{0, 0}, {4, 0}, {0, 4}, {4, 4}}) {
            g.fill(c[0], 1, c[1], c[0], h - 4, c[1], HULL);
        }
        for (int y = 3; y < h - 4; y += 4) {
            g.walls(0, y, 0, 4, y, 4, BARS);
            g.fill(0, y + 1, 0, 4, y + 1, 0, BARS);
        }
        g.fill(2, 1, 2, 2, h, 2, HULL);
        g.fill(2, h + 1, 2, 2, h + 4, 2, "minecraft:lightning_rod[facing=up]");
        g.set(2, h, 2, LAMP_UP);
        g.fill(1, 1, 1, 3, 1, 3, Gen.AIR);
        g.set(2, 1, 2, HULL);
    }
}
