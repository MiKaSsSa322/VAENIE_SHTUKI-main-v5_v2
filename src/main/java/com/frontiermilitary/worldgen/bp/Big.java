package com.frontiermilitary.worldgen.bp;

import static com.frontiermilitary.worldgen.bp.P.*;
import static com.frontiermilitary.worldgen.bp.Bld.*;

/** Крупные постройки: казармы, штаб, ангар, столовая, склад боеприпасов, техника. */
public final class Big {
    private Big() {}

    // ------------------------------------------------------------------ жилые/служебные дома
    public static void barracks(Gen g, int w, int d) {
        house(g, w, d, 5, CAMO, TILE, CORR, w / 2, true);
        g.fill(w / 2, 1, 0, w / 2, 3, 0, Gen.AIR);
        door(g, w / 2, 1, 0, "north", false);
        String[] f = {"east", "west"};
        for (int x = 2; x < w - 2; x += 3) {
            cot(g, x, 1, 1, "south");
            cot(g, x, 1, d - 2, "north");
            if (x + 1 < w - 2) {
                locker(g, x + 1, 1, 1, "south");
                locker(g, x + 1, 1, d - 2, "north");
            }
        }
        for (int x = 4; x < w - 4; x += 6) {
            lampCeil(g, x, 4, d / 2);
        }
        for (int z = 0; z < 1; z++) {
            table(g, w / 2 - 1, 1, d / 2);
            table(g, w / 2, 1, d / 2);
            chair(g, w / 2 - 1, 1, d / 2 - 1, "south");
            chair(g, w / 2, 1, d / 2 + 1, "north");
        }
        g.chest(1, 1, d / 2, "east", LOOT_BARRACKS);
        g.chest(w - 2, 1, d / 2, "west", LOOT_BARRACKS);
        sign(g, 2, 2, d, "south");
    }

    public static void command(Gen g, int w, int d) {
        house(g, w, d, 5, CONC, TILE, HULL, w / 2, true);
        for (int x = 2; x < w - 2; x += 3) {
            mapTable(g, x, 1, 2, "south");
        }
        radio(g, 1, 1, d - 2, "east");
        radio(g, w - 2, 1, d - 2, "west");
        bench(g, w - 2, 1, 1, "west");
        locker(g, 1, 1, 1, "south");
        locker(g, 2, 1, d - 2, "north");
        for (int x = 3; x < w - 3; x += 2) {
            chair(g, x, 1, 4, "north");
        }
        table(g, w / 2, 1, 5);
        g.chest(w - 2, 1, d - 3, "west", LOOT_ARMORY);
        lampCeil(g, w / 4, 4, d / 2);
        lampCeil(g, 3 * w / 4, 4, d / 2);
        g.fill(0, 5, 0, w - 1, 5, 0, SAND);
        g.fill(0, 5, d - 1, w - 1, 5, d - 1, SAND);
        g.fill(0, 5, 0, 0, 5, d - 1, SAND);
        g.fill(w - 1, 5, 0, w - 1, 5, d - 1, SAND);
        g.fill(w - 2, 6, 1, w - 2, 12, 1, "minecraft:lightning_rod[facing=up]");
        g.set(w - 2, 6, 1, FENCE);
    }

    public static void guard(Gen g, int w, int d) {
        house(g, w, d, 4, CONC, TILE, CORR, w / 2, true);
        chair(g, 1, 1, 1, "south");
        table(g, 2, 1, 1);
        locker(g, w - 2, 1, 1, "south");
        radio(g, 1, 1, d - 2, "east");
        g.set(w / 2, 3, 1, LAMP_DOWN);
        g.fill(0, 2, d - 1, 0, 2, d - 1, AGLASS);
    }

    public static void medical(Gen g, int w, int d) {
        house(g, w, d, 5, CONC, TILE, CORR, w / 2, true);
        for (int x = 2; x < w - 2; x += 3) {
            cot(g, x, 1, 1, "south");
        }
        for (int x = 2; x < w - 2; x += 3) {
            g.set(x, 2, 1, "minecraft:white_carpet");
        }
        g.chest(1, 1, d - 2, "east", LOOT_MEDICAL);
        g.chest(w - 2, 1, d - 2, "west", LOOT_MEDICAL);
        locker(g, w - 2, 1, 1, "south");
        crates(g, 1, 1, 3, 2, 31);
        table(g, w / 2, 1, d / 2);
        chair(g, w / 2, 1, d / 2 + 1, "north");
        lampCeil(g, w / 2, 4, d / 2);
        lampCeil(g, w / 2, 4, 2);
        // красный крест на фасаде
        g.fill(w / 2 - 1, 5, d - 1, w / 2 + 1, 5, d - 1, WHITE);
        g.set(w / 2, 4, d - 1, RED);
        g.fill(w / 2 - 1, 4, d - 1, w / 2 + 1, 4, d - 1, WHITE);
        g.set(w / 2, 4, d - 1, RED);
        g.set(w / 2, 5, d - 1, RED);
        g.set(w / 2, 3, d - 1, RED);
        g.set(w / 2 - 1, 4, d - 1, RED);
        g.set(w / 2 + 1, 4, d - 1, RED);
    }

    public static void mess(Gen g, int w, int d) {
        house(g, w, d, 5, CAMO, TILE, CORR, w / 2, true);
        // зал: два ряда столов со стульями
        for (int x = 3; x < w - 3; x += 4) {
            for (int z : new int[]{3, 6}) {
                table(g, x, 1, z);
                table(g, x + 1, 1, z);
                chair(g, x, 1, z - 1, "south");
                chair(g, x + 1, 1, z + 1, "north");
            }
        }
        // кухня у задней стены
        g.fill(1, 1, d - 3, w - 2, 1, d - 3, "minecraft:smooth_stone_slab[type=bottom]");
        for (int x = 2; x < w - 2; x += 3) {
            g.set(x, 1, d - 2, "minecraft:smoker[facing=north,lit=false]");
            g.set(x + 1, 1, d - 2, "minecraft:barrel[facing=up]");
        }
        g.set(1, 1, d - 2, "minecraft:cauldron");
        g.chest(w - 2, 1, d - 2, "north", LOOT_SUPPLY);
        for (int x = 4; x < w - 4; x += 5) {
            lampCeil(g, x, 4, 4);
            lampCeil(g, x, 4, d - 4);
        }
    }

    // ------------------------------------------------------------------ штаб (2 этажа)
    public static void hq(Gen g, int w, int d) {
        int H = 10;
        g.foundation(0, 0, w - 1, d - 1, -1, 12, "minecraft:dirt");
        g.fill(0, 0, 0, w - 1, 0, d - 1, TILE);
        g.fill(0, 1, 0, w - 1, H + 3, d - 1, Gen.AIR);
        g.walls(0, 1, 0, w - 1, H, d - 1, CONC);
        g.fill(0, 5, 0, w - 1, 5, d - 1, HULL); // межэтажное перекрытие
        g.fill(0, H + 1, 0, w - 1, H + 1, d - 1, HULL);
        g.fill(1, H, 1, w - 2, H, d - 2, Gen.AIR);
        // пилястры и пояс
        for (int x = 0; x < w; x += 4) {
            g.fill(x, 1, 0, x, H, 0, HULL);
            g.fill(x, 1, d - 1, x, H, d - 1, HULL);
        }
        for (int z = 0; z < d; z += 4) {
            g.fill(0, 1, z, 0, H, z, HULL);
            g.fill(w - 1, 1, z, w - 1, H, z, HULL);
        }
        // окна обоих этажей
        for (int x = 2; x < w - 2; x += 4) {
            g.fill(x, 2, 0, x + 1, 3, 0, AGLASS);
            g.fill(x, 2, d - 1, x + 1, 3, d - 1, AGLASS);
            g.fill(x, 7, 0, x + 1, 8, 0, AGLASS);
            g.fill(x, 7, d - 1, x + 1, 8, d - 1, AGLASS);
        }
        for (int z = 2; z < d - 2; z += 4) {
            g.fill(0, 2, z, 0, 3, z + 1, AGLASS);
            g.fill(w - 1, 2, z, w - 1, 3, z + 1, AGLASS);
            g.fill(0, 7, z, 0, 8, z + 1, AGLASS);
            g.fill(w - 1, 7, z, w - 1, 8, z + 1, AGLASS);
        }
        // главный вход
        int cx = w / 2;
        g.fill(cx - 1, 1, d - 1, cx + 1, 3, d - 1, Gen.AIR);
        door(g, cx - 1, 1, d - 1, "south", true);
        g.set(cx, 1, d - 1, Gen.AIR);
        g.set(cx, 2, d - 1, Gen.AIR);
        g.set(cx, 3, d - 1, Gen.AIR);
        door(g, cx + 1, 1, d - 1, "south", true);
        g.fill(cx - 2, 4, d - 1, cx + 2, 4, d - 1, HAZ);
        sign(g, cx - 3, 2, d, "south");
        // лестница на 2-й этаж
        for (int i = 0; i < 5; i++) {
            g.set(2, 1 + i, 2 + i, stairs("minecraft:stone_brick_stairs", "north"));
        }
        g.fill(1, 5, 2, 3, 5, 5, Gen.AIR);
        g.set(2, 5, 6, stairs("minecraft:stone_brick_stairs", "north"));
        g.fill(1, 6, 2, 1, 6, 5, "minecraft:iron_bars");
        g.fill(3, 6, 2, 3, 6, 5, "minecraft:iron_bars");
        // 1 этаж: оперативный зал
        for (int x = 7; x < w - 6; x += 4) {
            mapTable(g, x, 1, 3, "south");
            mapTable(g, x + 1, 1, 3, "south");
            chair(g, x, 1, 5, "north");
            chair(g, x + 1, 1, 5, "north");
        }
        radio(g, w - 2, 1, 2, "west");
        radio(g, w - 2, 1, 3, "west");
        for (int z = 8; z < d - 3; z += 3) {
            locker(g, w - 2, 1, z, "west");
            g.chest(1, 1, z, "east", z % 2 == 0 ? LOOT_ARMORY : LOOT_SUPPLY);
        }
        g.fill(5, 1, 7, w - 6, 4, 7, "minecraft:iron_bars"); // перегородка
        g.fill(cx - 1, 1, 7, cx + 1, 3, 7, Gen.AIR);
        g.fill(5, 1, 7, 5, 4, 7, CONC);
        g.fill(w - 6, 1, 7, w - 6, 4, 7, CONC);
        for (int x = 8; x < w - 7; x += 3) {
            table(g, x, 1, 10);
            chair(g, x, 1, 11, "north");
        }
        for (int x = 4; x < w - 3; x += 6) {
            lampCeil(g, x, 4, 4);
            lampCeil(g, x, 4, d - 4);
        }
        // 2 этаж: штаб
        for (int x = 7; x < w - 6; x += 3) {
            mapTable(g, x, 6, 2, "south");
        }
        bench(g, w - 2, 6, d - 2, "west");
        bench(g, w - 3, 6, 1, "south");
        for (int x = 8; x < w - 8; x += 2) {
            table(g, x, 6, 7);
            chair(g, x, 6, 6, "south");
            chair(g, x, 6, 8, "north");
        }
        radio(g, 1, 6, d - 2, "east");
        radio(g, 1, 6, d - 3, "east");
        g.chest(w - 2, 6, 8, "west", LOOT_ARMORY);
        g.chest(w - 2, 6, 9, "west", LOOT_ARMORY);
        locker(g, w - 2, 6, 11, "west");
        for (int x = 4; x < w - 3; x += 6) {
            lampCeil(g, x, 9, 4);
            lampCeil(g, x, 9, d - 4);
        }
        // крыша: мешки, мачта
        g.walls(0, H + 2, 0, w - 1, H + 2, d - 1, SAND);
        g.fill(2, H + 2, d / 2, 2, H + 11, d / 2, HULL);
        g.fill(w - 3, H + 2, d / 2, w - 3, H + 8, d / 2, HULL);
        g.set(2, H + 12, d / 2, "minecraft:lightning_rod[facing=up]");
        g.set(w - 3, H + 9, d / 2, "minecraft:lightning_rod[facing=up]");
        g.fill(cx - 2, H + 2, d - 3, cx + 2, H + 2, d - 3, Gen.AIR);
        g.set(cx, H + 2, d - 3, LAMP_UP);
        // люк на крышу: лестница с торца
        g.fill(w - 1, 6, d - 3, w - 1, H + 2, d - 3, Gen.AIR);
        g.fill(w, 1, d - 3, w, H + 1, d - 3, "minecraft:ladder[facing=west]");
        g.fill(w - 1, H, d - 3, w - 1, H + 1, d - 3, Gen.AIR);
        g.set(w, 1, d - 3, "minecraft:ladder[facing=west]");
        g.fill(w, H + 2, d - 3, w, H + 2, d - 3, Gen.AIR);
        g.fill(w - 1, 1, d - 3, w - 1, 3, d - 3, CONC);
        g.fill(w - 1, 2, d - 3, w - 1, 3, d - 3, Gen.AIR);
        g.fill(w - 1, 2, d - 4, w - 1, 3, d - 4, CONC);
    }

    // ------------------------------------------------------------------ ангар
    private static int roofY(int x, int w, int wallH, int rise) {
        double c = (w - 1) / 2.0;
        double t = (x - c) / c;
        return wallH + (int) Math.round(rise * (1 - t * t));
    }

    public static void hangar(Gen g, int w, int d, int variant) {
        int wallH = 6, rise = 6;
        int top = wallH + rise + 2;
        g.foundation(0, 0, w - 1, d - 1, -1, 12, "minecraft:dirt");
        g.fill(0, 0, 0, w - 1, 0, d - 1, GRAY);
        g.fill(1, 0, 1, w - 2, 0, d - 2, "minecraft:light_gray_concrete");
        g.fill(0, 1, 0, w - 1, top, d - 1, Gen.AIR);
        // оболочка: торцы + арочная крыша
        for (int x = 0; x < w; x++) {
            int y = roofY(x, w, wallH, rise);
            int yPrev = roofY(Math.max(0, x - 1), w, wallH, rise);
            int yNext = roofY(Math.min(w - 1, x + 1), w, wallH, rise);
            int lo = Math.min(y, Math.min(yPrev, yNext));
            g.fill(x, Math.max(lo, y - 1) , 0, x, y, d - 1, CORR);
            if (y > lo) {
                g.fill(x, lo, 0, x, y, d - 1, CORR);
            }
            // торцевые стены под аркой
            g.fill(x, 1, 0, x, y, 0, CORR);
        }
        // боковые стены
        g.fill(0, 1, 0, 0, wallH + 1, d - 1, CORR);
        g.fill(w - 1, 1, 0, w - 1, wallH + 1, d - 1, CORR);
        // арки-рёбра через 6 блоков
        for (int z = 0; z < d; z += 6) {
            for (int x = 0; x < w; x++) {
                int y = roofY(x, w, wallH, rise);
                g.set(x, y - 1, z, HULL);
                g.set(x, y, z, HULL);
            }
            g.fill(0, 1, z, 0, wallH, z, HULL);
            g.fill(w - 1, 1, z, w - 1, wallH, z, HULL);
        }
        // верхние окна-фонари вдоль скатов
        for (int z = 3; z < d - 3; z += 6) {
            for (int x = 3; x < w - 3; x += 1) {
                int y = roofY(x, w, wallH, rise);
                if (x % 5 == 0) {
                    g.set(x, y, z, AGLASS);
                    g.set(x, y, z + 1, AGLASS);
                }
            }
        }
        // боковые окна
        for (int z = 3; z < d - 3; z += 6) {
            g.fill(0, 4, z, 0, 5, z + 2, AGLASS);
            g.fill(w - 1, 4, z, w - 1, 5, z + 2, AGLASS);
        }
        // ворота: широкий проём на юг (z = d-1), верхняя балка
        int gw = Math.min(w - 8, 24);
        int gx1 = (w - gw) / 2, gx2 = gx1 + gw - 1;
        g.fill(gx1, 1, d - 1, gx2, 9, d - 1, Gen.AIR);
        g.fill(gx1, 10, d - 1, gx2, 10, d - 1, HULL);
        g.fill(gx1 - 1, 1, d - 1, gx1 - 1, 10, d - 1, HULL);
        g.fill(gx2 + 1, 1, d - 1, gx2 + 1, 10, d - 1, HULL);
        for (int x = gx1; x <= gx2; x += 2) {
            g.set(x, 10, d - 1, HAZ);
            g.set(x + 1 > gx2 ? x : x + 1, 10, d - 1, HULL);
        }
        // заднее служебное помещение: ящики и верстаки
        g.fill(1, 1, 1, w - 2, 1, 1, Gen.AIR);
        // разметка пола
        g.fill(gx1, 0, d - 3, gx2, 0, d - 2, YELLOW);
        g.fill(gx1, 0, d - 4, gx2, 0, d - 4, BLACK);
        // антресоль с ограждением вдоль задней стены
        g.fill(1, 6, 1, w - 2, 6, 5, GRAT);
        g.fill(1, 7, 5, w - 2, 7, 5, BARS);
        for (int x = 2; x < w - 3; x += 1) {
            g.set(x, 5, 6, Gen.AIR);
        }
        g.fill(2, 1, 2, 2, 5, 2, "minecraft:ladder[facing=east]");
        g.set(2, 6, 2, Gen.AIR);
        g.fill(2, 7, 1, w - 3, 7, 1, Gen.AIR);
        for (int x = 4; x < w - 4; x += 4) {
            crates(g, x, 7, 2, 2, 41);
        }
        // верстаки и ящики по бокам
        for (int z = 8; z < d - 6; z += 4) {
            bench(g, 1, 1, z, "east");
            locker(g, 1, 1, z + 1, "east");
            crates(g, w - 2, 1, z, 2, 42);
            g.set(w - 2, 1, z + 1, DRUM);
        }
        // техника по центру
        if (variant % 2 == 0) {
            tank(g, w / 2 - 3, 1, 8 + (d - 12) / 3, 0);
            tank(g, w / 2 - 3, 1, 8 + 2 * (d - 12) / 3 + 1, 0);
        } else {
            helicopter(g, w / 2 - 4, 1, 9);
            tank(g, w / 2 - 3, 1, 8 + 2 * (d - 12) / 3 + 1, 0);
        }
        // освещение
        for (int z = 4; z < d - 3; z += 8) {
            for (int x = 6; x < w - 5; x += 8) {
                int y = roofY(x, w, wallH, rise);
                g.set(x, y - 2, z, LAMP_DOWN);
                g.set(x, y - 1, z, HULL);
            }
        }
        sign(g, gx1 - 2, 3, d - 1, "south");
        sign(g, gx2 + 3, 3, d - 1, "south");
        // служебная дверь сзади
        g.fill(w / 2, 1, 0, w / 2, 3, 0, Gen.AIR);
        door(g, w / 2, 1, 0, "north", true);
    }

    // ------------------------------------------------------------------ техника
    /** Блочный танк: гусеницы, корпус, башня, ствол вдоль +x. Занимает 7×5(+ствол). */
    public static void tank(Gen g, int x, int y, int z, int salt) {
        g.fill(x, y, z, x + 6, y + 1, z, BLACK);
        g.fill(x, y, z + 4, x + 6, y + 1, z + 4, BLACK);
        g.fill(x, y + 1, z + 1, x + 6, y + 2, z + 3, OLIVE);
        g.fill(x, y + 2, z, x + 6, y + 2, z, "minecraft:gray_concrete");
        g.fill(x, y + 2, z + 4, x + 6, y + 2, z + 4, "minecraft:gray_concrete");
        g.set(x, y, z, "minecraft:gray_concrete");
        g.set(x + 6, y, z, "minecraft:gray_concrete");
        g.set(x, y, z + 4, "minecraft:gray_concrete");
        g.set(x + 6, y, z + 4, "minecraft:gray_concrete");
        g.fill(x + 1, y + 3, z + 1, x + 4, y + 3, z + 3, CAMO);
        g.fill(x + 2, y + 4, z + 1, x + 3, y + 4, z + 3, HULL);
        g.fill(x + 5, y + 3, z + 2, x + 9, y + 3, z + 2, "minecraft:iron_bars");
        g.set(x + 3, y + 5, z + 2, "minecraft:iron_trapdoor[facing=north,half=bottom,open=false]");
        g.set(x + 1, y + 4, z + 3, "minecraft:iron_bars");
    }

    public static void helicopter(Gen g, int x, int y, int z) {
        // фюзеляж 3 шир. × 7 дл. (вдоль z), хвост
        g.fill(x + 1, y + 1, z, x + 3, y + 3, z + 6, OLIVE);
        g.fill(x + 2, y + 1, z - 1, x + 2, y + 2, z - 1, AGLASS);
        g.fill(x + 1, y + 2, z, x + 3, y + 3, z, AGLASS);
        g.fill(x + 2, y + 2, z + 7, x + 2, y + 3, z + 12, OLIVE);
        g.fill(x + 2, y + 4, z + 12, x + 2, y + 5, z + 12, OLIVE);
        g.fill(x + 3, y + 4, z + 12, x + 3, y + 4, z + 12, "minecraft:iron_bars");
        // лыжи
        g.fill(x, y, z, x, y, z + 6, BLACK);
        g.fill(x + 4, y, z, x + 4, y, z + 6, BLACK);
        // винт
        g.set(x + 2, y + 4, z + 3, HULL);
        g.fill(x - 3, y + 5, z + 3, x + 7, y + 5, z + 3, "minecraft:iron_bars");
        g.fill(x + 2, y + 5, z - 2, x + 2, y + 5, z + 8, "minecraft:iron_bars");
    }

    public static void vehicleShed(Gen g, int w, int d, int variant) {
        g.foundation(0, 0, w - 1, d - 1, -1, 8, "minecraft:dirt");
        g.fill(0, 0, 0, w - 1, 0, d - 1, GRAY);
        g.fill(0, 1, 0, w - 1, 8, d - 1, Gen.AIR);
        for (int x : new int[]{0, w - 1}) {
            for (int z = 0; z < d; z += 4) {
                g.fill(x, 1, z, x, 6, z, HULL);
            }
        }
        g.fill(0, 6, 0, w - 1, 6, d - 1, NET);
        g.fill(0, 7, 0, w - 1, 7, d - 1, Gen.AIR);
        g.fill(0, 5, 0, w - 1, 5, 0, CORR);
        g.fill(1, 1, 0, w - 2, 5, 0, CORR);
        g.fill(0, 1, 0, 0, 5, d - 1, Gen.AIR);
        for (int z = 0; z < d; z++) {
            g.fill(0, 1, z, 0, 3, z, z % 4 == 0 ? HULL : Gen.AIR);
            g.fill(w - 1, 1, z, w - 1, 3, z, z % 4 == 0 ? HULL : CORR);
        }
        g.fill(w - 1, 4, 0, w - 1, 5, d - 1, CORR);
        g.fill(0, 5, 0, 0, 5, d - 1, CORR);
        // стоянка техники
        tank(g, 3, 1, 2, variant);
        g.fill(3, 0, d - 3, w - 4, 0, d - 3, HAZ);
        crates(g, 1, 1, d - 3, 2, 51);
        g.set(w - 3, 1, d - 4, DRUM);
        g.set(w - 3, 1, d - 3, DRUM);
        bench(g, 1, 1, 4, "east");
        g.set(w / 2, 5, d / 2, LAMP_DOWN);
        g.set(w / 2, 6, d / 2, HULL);
    }

    // ------------------------------------------------------------------ склад боеприпасов
    public static void ammoDepot(Gen g, int w, int d) {
        g.foundation(0, 0, w - 1, d - 1, -1, 10, "minecraft:dirt");
        g.fill(0, 0, 0, w - 1, 0, d - 1, GRAVEL);
        g.fill(0, 1, 0, w - 1, 8, d - 1, Gen.AIR);
        // обваловка из габионов
        g.fill(0, 1, 0, w - 1, 2, 1, HESCO);
        g.fill(0, 1, 0, 1, 2, d - 1, HESCO);
        g.fill(w - 2, 1, 0, w - 1, 2, d - 1, HESCO);
        g.fill(0, 1, d - 2, 4, 2, d - 1, HESCO);
        g.fill(w - 5, 1, d - 2, w - 1, 2, d - 1, HESCO);
        // бункер
        int bx1 = 3, bx2 = w - 4, bz1 = 3, bz2 = d - 4;
        g.fill(bx1, 0, bz1, bx2, 0, bz2, TILE);
        g.shell(bx1, 0, bz1, bx2, 5, bz2, CONC);
        g.fill(bx1, 0, bz1, bx2, 0, bz2, TILE);
        g.fill(bx1 - 1, 1, bz1 - 1, bx2 + 1, 4, bz1 - 1, SAND);
        g.fill(bx1 - 1, 1, bz2 + 1, bx2 + 1, 2, bz2 + 1, Gen.AIR);
        g.fill(bx1, 6, bz1, bx2, 6, bz2, SAND);
        g.fill(bx1 + 1, 7, bz1 + 1, bx2 - 1, 7, bz2 - 1, "minecraft:moss_block");
        // двойная дверь
        int dx = (bx1 + bx2) / 2;
        g.fill(dx, 1, bz2, dx + 1, 3, bz2, Gen.AIR);
        door(g, dx, 1, bz2, "south", true);
        g.door(dx + 1, 1, bz2, "minecraft:iron_door", "south", "right");
        g.fill(dx - 1, 4, bz2, dx + 2, 4, bz2, HAZ);
        sign(g, dx - 2, 2, bz2 + 1, "south");
        // стеллажи
        for (int x = bx1 + 2; x < bx2 - 1; x += 3) {
            for (int z = bz1 + 1; z < bz2 - 2; z += 3) {
                crates(g, x, 1, z, 3, 61 + z);
                crates(g, x + 1, 1, z, 2, 62 + z);
            }
        }
        g.chest(bx1 + 1, 1, bz2 - 1, "east", LOOT_ARMORY);
        g.chest(bx2 - 1, 1, bz2 - 1, "west", LOOT_ARMORY);
        for (int x = bx1 + 3; x < bx2 - 1; x += 5) {
            lampCeil(g, x, 4, (bz1 + bz2) / 2);
        }
        g.set(bx1 + 1, 1, bz1 + 1, "minecraft:tnt");
    }

    // ------------------------------------------------------------------ вертолётная площадка
    public static void helipad(Gen g, int s) {
        g.foundation(0, 0, s - 1, s - 1, -1, 8, "minecraft:dirt");
        g.fill(0, 0, 0, s - 1, 0, s - 1, GRAY);
        g.fill(0, 1, 0, s - 1, 8, s - 1, Gen.AIR);
        double c = (s - 1) / 2.0;
        for (int x = 0; x < s; x++) {
            for (int z = 0; z < s; z++) {
                double r = Math.hypot(x - c, z - c);
                if (r > c - 1.2 && r <= c + 0.3) {
                    g.set(x, 0, z, YELLOW);
                } else if (r > c - 2.2 && r <= c - 1.2) {
                    g.set(x, 0, z, BLACK);
                }
            }
        }
        int m = s / 2;
        g.fill(m - 3, 0, m - 3, m - 3, 0, m + 3, WHITE);
        g.fill(m + 3, 0, m - 3, m + 3, 0, m + 3, WHITE);
        g.fill(m - 3, 0, m, m + 3, 0, m, WHITE);
        g.set(0, 1, 0, LAMP_UP);
        g.set(s - 1, 1, 0, LAMP_UP);
        g.set(0, 1, s - 1, LAMP_UP);
        g.set(s - 1, 1, s - 1, LAMP_UP);
    }

    // ------------------------------------------------------------------ радиоузел
    public static void radioNode(Gen g, int w, int d) {
        g.foundation(0, 0, w - 1, d - 1, -1, 8, "minecraft:dirt");
        g.fill(0, 0, 0, w - 1, 0, d - 1, CONC);
        g.fill(0, 1, 0, w - 1, 30, d - 1, Gen.AIR);
        // мачта
        g.fill(2, 1, 2, 2, 24, 2, HULL);
        g.fill(6, 1, 2, 6, 24, 2, HULL);
        g.fill(2, 1, 6, 2, 24, 6, HULL);
        g.fill(6, 1, 6, 6, 24, 6, HULL);
        for (int y = 3; y < 24; y += 4) {
            g.fill(2, y, 2, 6, y, 2, BARS);
            g.fill(2, y, 6, 6, y, 6, BARS);
            g.fill(2, y, 2, 2, y, 6, BARS);
            g.fill(6, y, 2, 6, y, 6, BARS);
            g.fill(3, y + 1, 4, 5, y + 1, 4, BARS);
        }
        g.fill(4, 1, 4, 4, 28, 4, HULL);
        g.fill(4, 29, 4, 4, 32, 4, "minecraft:lightning_rod[facing=up]");
        g.set(4, 25, 4, LAMP_UP);
        g.set(2, 25, 2, LAMP_UP);
        g.set(6, 25, 6, LAMP_UP);
        g.fill(3, 1, 3, 5, 3, 5, Gen.AIR);
        // будка с рациями
        g.shell(9, 0, 1, 14, 4, 7, CONC);
        g.fill(9, 0, 1, 14, 0, 7, TILE);
        g.fill(9, 5, 1, 14, 5, 7, HULL);
        g.fill(11, 1, 7, 11, 3, 7, Gen.AIR);
        door(g, 11, 1, 7, "south", true);
        g.fill(10, 2, 1, 13, 3, 1, AGLASS);
        radio(g, 10, 1, 2, "south");
        radio(g, 12, 1, 2, "south");
        radio(g, 13, 1, 4, "west");
        chair(g, 11, 1, 3, "north");
        table(g, 11, 1, 2);
        lampCeil(g, 12, 4, 5);
        // оттяжки-ограда
        g.connFill(0, 1, 0, 15, 1, 0, "fence", FENCE);
        g.connFill(0, 1, d - 1, 15, 1, d - 1, "fence", FENCE);
        g.connFill(0, 1, 0, 0, 1, d - 1, "fence", FENCE);
        g.connFill(15, 1, 0, 15, 1, d - 1, "fence", FENCE);
    }

    // ------------------------------------------------------------------ складские контейнеры
    public static void containerYard(Gen g, int w, int d, int variant) {
        g.foundation(0, 0, w - 1, d - 1, -1, 8, "minecraft:dirt");
        g.fill(0, 0, 0, w - 1, 0, d - 1, GRAVEL);
        g.fill(0, 1, 0, w - 1, 8, d - 1, Gen.AIR);
        for (int x = 1; x + 5 <= w; x += 7) {
            for (int z = 1; z + 2 <= d; z += 4) {
                int lvl = 1 + (int) ((x * 31 + z * 17 + variant) % 2);
                String c = ((x + z + variant) % 3 == 0) ? CONTAINER_R : CONTAINER_G;
                for (int y = 1; y <= lvl; y++) {
                    g.fill(x, y, z, x + 5, y, z + 1, c);
                }
                g.fill(x, 0, z, x + 5, 0, z + 1, HAZ);
            }
        }
    }

    // ------------------------------------------------------------------ КПП
    public static void gatehouse(Gen g, int w, int d) {
        house(g, w, d, 4, CONC, TILE, HULL, w / 2, true);
        chair(g, 1, 1, 1, "south");
        table(g, 2, 1, 1);
        radio(g, 1, 1, 2, "east");
        g.set(w / 2, 3, 1, LAMP_DOWN);
        g.fill(0, 5, 0, w - 1, 5, d - 1, SAND);
        g.fill(1, 5, 1, w - 2, 5, d - 2, Gen.AIR);
    }
}
