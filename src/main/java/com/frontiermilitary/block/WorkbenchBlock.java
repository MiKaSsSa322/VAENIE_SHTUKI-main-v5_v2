package com.frontiermilitary.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import com.frontiermilitary.menu.WorkbenchMenu;

/** Верстак оружейника: открывает сетку 3x3 со специальными рецептами (патроны, аптечки, фляги...). */
public class WorkbenchBlock extends FacingBlock {
    private static final double[][] BOXES = {
            {0, 13, 0, 16, 16, 16},
            {1, 0, 1, 4, 13, 4}, {12, 0, 1, 15, 13, 4}, {1, 0, 12, 4, 13, 15}, {12, 0, 12, 15, 13, 15},
            {4, 5, 2, 12, 7, 3.5}, {4, 5, 12.5, 12, 7, 14}
    };

    public WorkbenchBlock(Properties properties) {
        super(properties, BOXES);
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide) {
            player.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new WorkbenchMenu(id, inv, ContainerLevelAccess.create(level, pos)),
                    Component.translatable("container.frontiermilitary.workbench")));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
