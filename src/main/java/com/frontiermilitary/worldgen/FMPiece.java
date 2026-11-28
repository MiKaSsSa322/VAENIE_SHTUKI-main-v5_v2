package com.frontiermilitary.worldgen;

import com.frontiermilitary.worldgen.bp.Blueprints;
import com.frontiermilitary.worldgen.bp.Gen;
import com.frontiermilitary.worldgen.bp.Spec;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/** Одна постройка структуры. Хранит Spec + seed; целиком перестраивается детерминированно для каждого чанка (с обрезкой по чанку). */
public class FMPiece extends StructurePiece {
    private final Spec spec;
    private final long seed;

    public FMPiece(Spec spec, long seed) {
        super(ModStructures.PIECE.get(), 0, makeBox(spec));
        this.spec = spec;
        this.seed = seed;
    }

    public FMPiece(CompoundTag tag) {
        super(ModStructures.PIECE.get(), tag);
        this.spec = new Spec(tag.getString("Type"), tag.getInt("X"), tag.getInt("Y"), tag.getInt("Z"), tag.getInt("Rot"),
                tag.getInt("W"), tag.getInt("D"), tag.getInt("H"), tag.getInt("Below"), tag.getInt("P"));
        this.seed = tag.getLong("Seed");
    }

    private static BoundingBox makeBox(Spec s) {
        int[] b = s.box();
        return new BoundingBox(b[0], b[1], b[2], b[3], b[4], b[5]);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putString("Type", spec.type);
        tag.putInt("X", spec.x);
        tag.putInt("Y", spec.y);
        tag.putInt("Z", spec.z);
        tag.putInt("Rot", spec.rot);
        tag.putInt("W", spec.w);
        tag.putInt("D", spec.d);
        tag.putInt("H", spec.h);
        tag.putInt("Below", spec.below);
        tag.putInt("P", spec.p);
        tag.putLong("Seed", seed);
    }

    @Override
    public void postProcess(WorldGenLevel level, net.minecraft.world.level.StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox bb = this.boundingBox;
        int x1 = Math.max(bb.minX(), chunkBox.minX());
        int x2 = Math.min(bb.maxX(), chunkBox.maxX());
        int z1 = Math.max(bb.minZ(), chunkBox.minZ());
        int z2 = Math.min(bb.maxZ(), chunkBox.maxZ());
        int y1 = Math.max(bb.minY(), level.getMinBuildHeight());
        int y2 = Math.min(bb.maxY(), level.getMaxBuildHeight() - 1);
        if (x1 > x2 || z1 > z2 || y1 > y2) {
            return;
        }
        Gen gen = new Gen(new McSink(level, random), seed, spec.x, spec.y, spec.z, spec.rot, new int[]{x1, y1, z1, x2, y2, z2});
        Blueprints.build(spec, gen);
    }
}
