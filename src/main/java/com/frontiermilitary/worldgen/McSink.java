package com.frontiermilitary.worldgen;

import com.frontiermilitary.FrontierMilitary;
import com.frontiermilitary.worldgen.bp.Gen;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Реализация синка блюпринтов поверх WorldGenLevel. Строки блоков парсятся ванильным BlockStateParser и кэшируются. */
public class McSink implements Gen.Sink {
    private static final Map<String, BlockState> CACHE = new ConcurrentHashMap<>();

    private final WorldGenLevel level;
    private final RandomSource random;

    public McSink(WorldGenLevel level, RandomSource random) {
        this.level = level;
        this.random = random;
    }

    private static BlockState state(String s) {
        BlockState cached = CACHE.get(s);
        if (cached != null) {
            return cached;
        }
        BlockState parsed;
        try {
            parsed = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), s, false).blockState();
        } catch (CommandSyntaxException | RuntimeException e) {
            FrontierMilitary.LOGGER.error("Structure: unknown block '{}'", s);
            parsed = Blocks.AIR.defaultBlockState();
        }
        CACHE.put(s, parsed);
        return parsed;
    }

    @Override
    public void put(int x, int y, int z, String block) {
        level.setBlock(new BlockPos(x, y, z), state(block), 2);
    }

    @Override
    public void foundation(int x, int z, int topY, int maxDepth, String block) {
        BlockState st = state(block);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = topY; y > topY - maxDepth && y > level.getMinBuildHeight(); y--) {
            p.set(x, y, z);
            BlockState cur = level.getBlockState(p);
            boolean soft = cur.isAir() || cur.canBeReplaced() || !cur.getFluidState().isEmpty()
                    || cur.is(BlockTags.LEAVES) || cur.is(BlockTags.LOGS);
            if (!soft) {
                break;
            }
            level.setBlock(p, st, 2);
        }
    }

    @Override
    public void loot(int x, int y, int z, String table) {
        RandomizableContainerBlockEntity.setLootTable(level, random, new BlockPos(x, y, z), new ResourceLocation(table));
    }
}
