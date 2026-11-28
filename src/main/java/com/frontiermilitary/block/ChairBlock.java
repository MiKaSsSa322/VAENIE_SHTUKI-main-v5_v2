package com.frontiermilitary.block;

/** Обычный деревянный стул со спинкой (декоративный). Форма — ножки, сиденье, спинка. */
public class ChairBlock extends FacingBlock {
    // для направления «север»: сидящий смотрит на север, спинка — у южного края
    private static final double[][] BOXES = {
            {3, 0, 3, 5, 7, 5}, {11, 0, 3, 13, 7, 5}, {3, 0, 11, 5, 7, 13}, {11, 0, 11, 13, 7, 13},
            {3, 7, 3, 13, 9, 13},
            {3, 9, 11, 5, 16, 13}, {11, 9, 11, 13, 16, 13}, {5, 11, 11, 11, 15, 12.5}
    };

    public ChairBlock(Properties properties) {
        super(properties, BOXES);
    }
}
