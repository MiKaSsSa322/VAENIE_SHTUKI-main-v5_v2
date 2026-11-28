package com.frontiermilitary.worldgen.bp;

/** Палитра: идентификаторы блоков. */
public final class P {
    private P() {}

    public static final String AIR = "minecraft:air";
    // --- блоки мода
    public static final String CONC = "frontiermilitary:bunker_concrete";
    public static final String CAMO = "frontiermilitary:camo_concrete";
    public static final String HULL = "frontiermilitary:steel_hull_plate";
    public static final String CORR = "frontiermilitary:corrugated_metal";
    public static final String HAZ = "frontiermilitary:hazard_stripes";
    public static final String TILE = "frontiermilitary:military_tiles";
    public static final String AGLASS = "frontiermilitary:armored_glass";
    public static final String GRAT = "frontiermilitary:steel_grating";
    public static final String SAND = "frontiermilitary:sandbag_block";
    public static final String SANDWALL = "frontiermilitary:sandbag_wall";
    public static final String HESCO = "frontiermilitary:hesco_barrier";
    public static final String NET = "frontiermilitary:camo_net";
    public static final String AMMO = "frontiermilitary:ammo_crate";
    public static final String SUPPLY = "frontiermilitary:supply_crate";
    public static final String DRUM = "frontiermilitary:fuel_drum[fuel=4]";
    public static final String LAMP_UP = "frontiermilitary:watch_post_lamp[hanging=false]";
    public static final String LAMP_DOWN = "frontiermilitary:watch_post_lamp[hanging=true]";
    public static final String TRAP = "frontiermilitary:tank_trap";
    public static final String FENCE = "frontiermilitary:metal_fence";
    public static final String BARS = "frontiermilitary:security_bars";
    public static final String BARRIER = "frontiermilitary:concrete_barrier";
    public static final String CABLE = "frontiermilitary:power_cable";
    public static final String CONTAINER_G = "frontiermilitary:cargo_container";
    public static final String CONTAINER_R = "frontiermilitary:cargo_container_red";
    // --- ванильные
    public static final String GRAVEL = "minecraft:gravel";
    public static final String GRAY = "minecraft:gray_concrete";
    public static final String LGRAY = "minecraft:light_gray_concrete";
    public static final String BLACK = "minecraft:black_concrete";
    public static final String WHITE = "minecraft:white_concrete";
    public static final String YELLOW = "minecraft:yellow_concrete";
    public static final String RED = "minecraft:red_concrete";
    public static final String OLIVE = "minecraft:green_concrete";
    public static final String PLANKS = "minecraft:spruce_planks";
    public static final String DARKPLANKS = "minecraft:dark_oak_planks";
    public static final String LOG = "minecraft:spruce_log[axis=y]";
    public static final String STONEBRICK = "minecraft:stone_bricks";
    public static final String ANDESITE = "minecraft:polished_andesite";

    public static String razor(String axis) {
        return "frontiermilitary:razor_wire[axis=" + axis + "]";
    }

    public static String facing(String id, String dir) {
        return id + "[facing=" + dir + "]";
    }

    public static String stairs(String id, String dir) {
        return id + "[facing=" + dir + ",half=bottom,shape=straight]";
    }

    public static String slab(String id, String type) {
        return id + "[type=" + type + "]";
    }
}
