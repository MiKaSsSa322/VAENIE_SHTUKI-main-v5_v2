package com.frontiermilitary.item;

import com.frontiermilitary.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Пустая фляга: ПКМ по воде — наполнить (4 глотка). */
public class EmptyFlaskItem extends Item {
    public EmptyFlaskItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = hit.getBlockPos();
            if (level.mayInteract(player, pos) && level.getFluidState(pos).is(FluidTags.WATER)) {
                level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1.0F, 1.0F);
                ItemStack full = new ItemStack(ModItems.WATER_FLASK.get());
                if (player.getAbilities().instabuild) {
                    if (!player.getInventory().contains(full)) {
                        player.getInventory().add(full);
                    }
                    return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
                }
                return InteractionResultHolder.sidedSuccess(full, level.isClientSide);
            }
        }
        return InteractionResultHolder.pass(stack);
    }
}
