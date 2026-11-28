package com.frontiermilitary.block;

import com.frontiermilitary.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Хранит игровое время, когда догорит текущая заправка (чтобы выключение/включение не ломало таймер). */
public class GeneratorBlockEntity extends BlockEntity {
    private long burnEnd = 0L;

    public GeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GENERATOR.get(), pos, state);
    }

    public long getBurnEnd() {
        return burnEnd;
    }

    public void setBurnEnd(long burnEnd) {
        this.burnEnd = burnEnd;
        this.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("BurnEnd", burnEnd);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        burnEnd = tag.getLong("BurnEnd");
    }
}
