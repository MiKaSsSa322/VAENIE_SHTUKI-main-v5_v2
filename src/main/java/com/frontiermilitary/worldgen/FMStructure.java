package com.frontiermilitary.worldgen;

import com.frontiermilitary.worldgen.bp.Layouts;
import com.frontiermilitary.worldgen.bp.Spec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.core.BlockPos;

import java.util.List;
import java.util.Optional;

/** Структуры мода: kind 0 — малая база 50×50, 1 — бункер, 2 — большая военная база. Блоки строит bp-слой. */
public class FMStructure extends Structure {
    public static final Codec<FMStructure> CODEC = RecordCodecBuilder.<FMStructure>mapCodec(inst -> inst.group(
            settingsCodec(inst),
            Codec.INT.fieldOf("kind").forGetter(s -> s.kind)
    ).apply(inst, FMStructure::new)).codec();

    private final int kind;

    protected FMStructure(Structure.StructureSettings settings, int kind) {
        super(settings);
        this.kind = kind;
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.FM_STRUCTURE.get();
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext ctx) {
        ChunkPos cp = ctx.chunkPos();
        int cx = cp.getMinBlockX() + 8;
        int cz = cp.getMinBlockZ() + 8;
        int pad = Layouts.padSize(kind);
        ChunkGenerator gen = ctx.chunkGenerator();

        int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE, sum = 0, n = 0;
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                int x = cx - pad / 2 + 2 + i * (pad - 5) / 4;
                int z = cz - pad / 2 + 2 + j * (pad - 5) / 4;
                int surface = gen.getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, ctx.heightAccessor(), ctx.randomState());
                int floor = gen.getFirstOccupiedHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, ctx.heightAccessor(), ctx.randomState());
                if (surface != floor) {
                    return Optional.empty(); // вода
                }
                min = Math.min(min, surface);
                max = Math.max(max, surface);
                sum += surface;
                n++;
            }
        }
        int limit = kind == Layouts.LARGE ? 10 : 7;
        if (max - min > limit) {
            return Optional.empty();
        }
        int groundY = Math.round(sum / (float) n);
        if (groundY <= gen.getSeaLevel()) {
            return Optional.empty();
        }
        long seed = ctx.random().nextLong();
        int rot = ctx.random().nextInt(4);
        List<Spec> specs = Layouts.create(kind, seed, cx, groundY, cz, rot);
        return Optional.of(new GenerationStub(new BlockPos(cx, groundY, cz), builder -> {
            long s = seed;
            for (Spec spec : specs) {
                builder.addPiece(new FMPiece(spec, s));
                s = s * 6364136223846793005L + 1442695040888963407L;
            }
        }));
    }
}
