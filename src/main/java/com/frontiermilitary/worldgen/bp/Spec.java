package com.frontiermilitary.worldgen.bp;

/** Описание одной постройки (куска структуры): тип, мировая позиция, поворот, размеры. Сохраняется в NBT части. */
public final class Spec {
    public final String type;
    public final int x, y, z, rot, w, d, h, below, p;

    public Spec(String type, int x, int y, int z, int rot, int w, int d, int h, int below, int p) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.z = z;
        this.rot = rot;
        this.w = w;
        this.d = d;
        this.h = h;
        this.below = below;
        this.p = p;
    }

    public int[] box() {
        return Gen.bounds(x, y, z, rot, w, d, h, below);
    }
}
