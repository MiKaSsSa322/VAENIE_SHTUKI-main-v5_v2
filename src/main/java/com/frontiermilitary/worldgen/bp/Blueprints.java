package com.frontiermilitary.worldgen.bp;

import static com.frontiermilitary.worldgen.bp.P.*;

/** Диспетчер: по Spec.type строит соответствующую постройку. */
public final class Blueprints {
    private Blueprints() {}

    public static void build(Spec s, Gen g) {
        switch (s.type) {
            case "ground": Camp.ground(g, s.w, s.d, s.p); break;
            case "perimeter": Camp.perimeter(g, s.w, s.d, s.p % 4, 1, s.p / 4); break;
            case "road":
                if (s.w >= s.d) {
                    Camp.roadX(g, 0, s.w - 1, 0, s.d - 1);
                } else {
                    Camp.roadZ(g, 0, s.w - 1, 0, s.d - 1);
                }
                break;
            case "parade": parade(g, s.w, s.d); break;
            case "tower": Bld.tower(g, s.p); break;
            case "command": Big.command(g, s.w, s.d); break;
            case "barracks": Big.barracks(g, s.w, s.d); break;
            case "mess": Big.mess(g, s.w, s.d); break;
            case "medical": Big.medical(g, s.w, s.d); break;
            case "guard": Big.guard(g, s.w, s.d); break;
            case "guardhouse": Big.gatehouse(g, s.w, s.d); break;
            case "hq": Big.hq(g, s.w, s.d); break;
            case "hangar": Big.hangar(g, s.w, s.d, s.p); break;
            case "vehicleshed": Big.vehicleShed(g, s.w, s.d, s.p); break;
            case "ammodepot": Big.ammoDepot(g, s.w, s.d); break;
            case "helipad": Big.helipad(g, Math.min(s.w, s.d)); break;
            case "radionode": Big.radioNode(g, s.w, s.d); break;
            case "containers": Big.containerYard(g, s.w, s.d, s.p); break;
            case "campfire": Bld.campfire(g); break;
            case "canopy": Bld.canopy(g, s.w, s.d, s.p); break;
            case "genyard": Bld.genYard(g); break;
            case "nest": Bld.nest(g); break;
            case "bunker": Under.bunker(g); break;
            default: break;
        }
        g.finish();
    }

    private static void parade(Gen g, int w, int d) {
        g.fill(0, 0, 0, w - 1, 0, d - 1, ANDESITE);
        g.walls(0, 0, 0, w - 1, 0, d - 1, WHITE);
        g.walls(2, 0, 2, w - 3, 0, d - 3, "minecraft:white_concrete");
        g.fill(w / 2, 0, 3, w / 2, 0, d - 4, YELLOW);
        // три флагштока
        for (int i = 0; i < 3; i++) {
            int x = w / 2 - 8 + i * 8;
            g.conn(x, 1, 1, "fence", FENCE);
            g.fill(x, 1, 1, x, 8, 1, "minecraft:spruce_fence");
            g.fill(x + 1, 7, 1, x + 3, 8, 1, i == 1 ? "minecraft:red_wool" : "minecraft:green_wool");
        }
    }
}
