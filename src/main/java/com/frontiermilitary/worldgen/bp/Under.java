package com.frontiermilitary.worldgen.bp;

import static com.frontiermilitary.worldgen.bp.P.*;
import static com.frontiermilitary.worldgen.bp.Bld.*;

/** Малый бункер: наземный блокгауз, лестница вниз, коридор, казарма, штаб, склад и аварийный люк. Пол подземелья y=-8. */
public final class Under {
    private Under() {}

    public static final int W = 21, D = 25;

    private static void room(Gen g, int x1, int z1, int x2, int z2, boolean solid) {
        if (solid) {
            g.fill(x1 - 1, -8, z1 - 1, x2 + 1, -3, z2 + 1, CONC);
        } else {
            g.fill(x1, -7, z1, x2, -4, z2, Gen.AIR);
            g.fill(x1, -8, z1, x2, -8, z2, TILE);
        }
    }

    public static void bunker(Gen g) {
        // ---------- подземные помещения
        int[][] rooms = {
                {9, 5, 11, 14},   // коридор
                {1, 6, 7, 13},    // казарма
                {13, 6, 19, 13},  // штаб
                {5, 1, 15, 3}     // склад
        };
        // шахта лестницы
        for (int i = 0; i < 7; i++) {
            int z = 21 - i, y = -1 - i;
            g.fill(8, y - 1, z, 12, y + 3, z, CONC);
        }
        for (int[] r : rooms) {
            room(g, r[0], r[1], r[2], r[3], true);
        }
        for (int i = 0; i < 7; i++) {
            int z = 21 - i, y = -1 - i;
            g.fill(9, y + 1, z, 11, y + 2, z, Gen.AIR);
            g.fill(9, y, z, 11, y, z, stairs("minecraft:stone_brick_stairs", "north"));
            g.fill(9, y - 1, z, 11, y - 1, z, CONC);
        }
        for (int[] r : rooms) {
            room(g, r[0], r[1], r[2], r[3], false);
        }
        // проёмы
        g.fill(8, -7, 9, 8, -5, 10, Gen.AIR);     // в казарму
        g.fill(12, -7, 9, 12, -5, 10, Gen.AIR);   // в штаб
        g.fill(9, -7, 4, 11, -5, 4, Gen.AIR);     // в склад
        g.fill(9, -7, 14, 11, -4, 14, Gen.AIR);
        g.door(8, -7, 9, "minecraft:iron_door", "east", "left");
        g.set(8, -7, 10, Gen.AIR);
        g.set(8, -6, 10, Gen.AIR);
        g.fill(8, -7, 10, 8, -5, 10, Gen.AIR);
        // аварийный выход: шахта с лестницей и люком
        g.fill(15, -3, 1, 15, -1, 1, Gen.AIR);
        g.fill(15, -7, 1, 15, -1, 1, "minecraft:ladder[facing=south]");
        g.fill(14, -3, 0, 16, -1, 0, CONC);
        g.fill(14, -3, 1, 14, -1, 1, CONC);
        g.fill(16, -3, 1, 16, -1, 1, CONC);
        g.fill(14, -3, 2, 14, -1, 2, CONC);
        g.fill(16, -3, 2, 16, -1, 2, CONC);
        g.fill(15, -3, 2, 15, -1, 2, CONC);
        g.set(15, 0, 1, "minecraft:iron_trapdoor[facing=south,half=bottom,open=false]");
        g.set(14, 1, 1, SAND);
        g.set(16, 1, 1, SAND);
        g.set(15, 1, 0, SAND);
        g.set(14, 1, 0, SAND);
        g.set(16, 1, 0, SAND);

        // ---------- освещение и обстановка
        for (int z = 6; z <= 13; z += 4) {
            lampCeil(g, 10, -4, z);
        }
        // казарма
        for (int z = 6; z <= 12; z += 2) {
            cot(g, 1, -7, z, "east");
            if (z % 4 == 0) {
                locker(g, 2, -7, z, "east");
            }
        }
        table(g, 5, -7, 8);
        chair(g, 4, -7, 8, "east");
        chair(g, 6, -7, 8, "west");
        g.chest(7, -7, 12, "west", LOOT_BARRACKS);
        lampCeil(g, 4, -4, 9);
        // штаб
        mapTable(g, 15, -7, 6, "south");
        mapTable(g, 16, -7, 6, "south");
        radio(g, 19, -7, 7, "west");
        radio(g, 19, -7, 8, "west");
        chair(g, 15, -7, 8, "north");
        chair(g, 16, -7, 8, "north");
        bench(g, 19, -7, 12, "west");
        locker(g, 13, -7, 12, "east");
        g.chest(18, -7, 12, "west", LOOT_ARMORY);
        lampCeil(g, 16, -4, 9);
        // склад
        for (int x = 5; x <= 8; x += 1) {
            crates(g, x, -7, 1, 3, 71);
        }
        crates(g, 12, -7, 1, 2, 72);
        crates(g, 13, -7, 1, 3, 73);
        g.set(14, -7, 3, DRUM);
        g.set(13, -7, 3, DRUM);
        g.chest(6, -7, 3, "south", LOOT_SUPPLY);
        g.chest(7, -7, 3, "south", LOOT_ARMORY);
        g.set(10, -7, 1, "frontiermilitary:field_generator[fuel=2,stage=0,facing=south]");
        g.node(10, -7, 1);
        g.set(11, -7, 1, "frontiermilitary:floodlight[facing=south,lit=false]");
        g.node(11, -7, 1);
        lampCeil(g, 7, -4, 2);
        lampCeil(g, 13, -4, 2);
        sign(g, 8, -6, 5, "east");

        // ---------- наземный блокгауз 7x7 (x 7..13, z 18..24)
        int x1 = 7, z1 = 18, x2 = 13, z2 = 24;
        g.foundation(x1, z1, x2, z2, -1, 10, "minecraft:dirt");
        g.fill(x1, 0, z1, x2, 0, z2, TILE);
        g.fill(x1, 1, z1, x2, 6, z2, Gen.AIR);
        g.walls(x1, 1, z1, x2, 4, z2, CONC);
        g.fill(x1, 5, z1, x2, 5, z2, HULL);
        g.fill(x1 + 1, 6, z1 + 1, x2 - 1, 6, z2 - 1, SAND);
        g.fill(x1 + 2, 6, z1 + 2, x2 - 2, 6, z2 - 2, Gen.AIR);
        // отверстие под лестницу в полу
        g.fill(9, 0, 20, 11, 0, 21, Gen.AIR);
        for (int i = 0; i < 2; i++) {
            g.fill(9, -1 - i, 21 - i, 11, -1 - i, 21 - i, stairs("minecraft:stone_brick_stairs", "north"));
        }
        // дверь с кнопками
        g.fill(10, 1, z2, 10, 3, z2, Gen.AIR);
        door(g, 10, 1, z2, "south", true);
        g.set(9, 2, z2 + 1, "minecraft:stone_button[face=wall,facing=south]");
        g.set(11, 2, z2 + 1, "minecraft:stone_button[face=wall,facing=south]");
        g.set(9, 2, z2 - 1, "minecraft:stone_button[face=wall,facing=north]");
        g.set(9, 2, z2 - 1, "minecraft:stone_button[face=wall,facing=north]");
        g.fill(x1 + 1, 2, z1, x1 + 2, 3, z1, AGLASS);
        g.fill(x2 - 2, 2, z1, x2 - 1, 3, z1, AGLASS);
        g.fill(x1, 2, 21, x1, 3, 22, AGLASS);
        g.fill(x2, 2, 21, x2, 3, 22, AGLASS);
        g.fill(x1 + 1, 5, z1 + 1, x1 + 1, 5, z1 + 1, Gen.AIR);
        lampCeil(g, 10, 4, 22);
        locker(g, 8, 1, 19, "south");
        chair(g, 12, 1, 22, "west");
        table(g, 12, 1, 21);
        sign(g, 8, 2, z2 + 1, "south");
        // мешки и колючка вокруг входа
        g.fill(5, 1, 26, 6, 1, 26, SAND);
        g.fill(14, 1, 26, 15, 1, 26, SAND);
    }
}
