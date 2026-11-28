package com.frontiermilitary.menu;

import com.frontiermilitary.recipe.WorkbenchRecipe;
import com.frontiermilitary.registry.ModBlocks;
import com.frontiermilitary.registry.ModMenus;
import com.frontiermilitary.registry.ModRecipes;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.level.Level;

import java.util.Optional;

/** Меню верстака оружейника: сетка 3x3, рецепты только типа frontiermilitary:workbench. Слоты: 0 результат, 1-9 сетка, 10-45 инвентарь. */
public class WorkbenchMenu extends AbstractContainerMenu {
    private final CraftingContainer craftSlots = new TransientCraftingContainer(this, 3, 3);
    private final ResultContainer resultSlots = new ResultContainer();
    private final ContainerLevelAccess access;
    private final Player player;

    public WorkbenchMenu(int id, Inventory inv) {
        this(id, inv, ContainerLevelAccess.NULL);
    }

    public WorkbenchMenu(int id, Inventory inv, ContainerLevelAccess access) {
        super(ModMenus.WORKBENCH.get(), id);
        this.access = access;
        this.player = inv.player;
        this.addSlot(new WorkbenchResultSlot(craftSlots, resultSlots, 0, 124, 35));
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                this.addSlot(new Slot(craftSlots, c + r * 3, 30 + c * 18, 17 + r * 18));
            }
        }
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                this.addSlot(new Slot(inv, c + r * 9 + 9, 8 + c * 18, 84 + r * 18));
            }
        }
        for (int c = 0; c < 9; c++) {
            this.addSlot(new Slot(inv, c, 8 + c * 18, 142));
        }
    }

    @Override
    public void slotsChanged(Container container) {
        this.access.execute((level, pos) -> updateResult(level));
    }

    private void updateResult(Level level) {
        if (level.isClientSide || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        ItemStack result = ItemStack.EMPTY;
        Optional<WorkbenchRecipe> recipe = level.getRecipeManager()
                .getRecipeFor(ModRecipes.WORKBENCH_TYPE.get(), craftSlots, level);
        if (recipe.isPresent()) {
            result = recipe.get().assemble(craftSlots, level.registryAccess());
        }
        resultSlots.setItem(0, result);
        this.setRemoteSlot(0, result);
        serverPlayer.connection.send(new ClientboundContainerSetSlotPacket(this.containerId, this.incrementStateId(), 0, result));
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.access.execute((level, pos) -> this.clearContainer(player, this.craftSlots));
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, ModBlocks.ARMORY_WORKBENCH.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();
            if (index == 0) {
                this.access.execute((level, pos) -> stack.getItem().onCraftedBy(stack, level, player));
                if (!this.moveItemStackTo(stack, 10, 46, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(stack, copy);
            } else if (index >= 10) {
                if (!this.moveItemStackTo(stack, 1, 10, false)) {
                    if (index < 37) {
                        if (!this.moveItemStackTo(stack, 37, 46, false)) {
                            return ItemStack.EMPTY;
                        }
                    } else if (!this.moveItemStackTo(stack, 10, 37, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            } else if (!this.moveItemStackTo(stack, 10, 46, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (stack.getCount() == copy.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, stack);
            if (index == 0) {
                player.drop(stack, false);
            }
        }
        return copy;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.container != this.resultSlots && super.canTakeItemForPickAll(stack, slot);
    }

    /** Слот результата: забирает по 1 предмету из каждой занятой ячейки сетки. */
    private static class WorkbenchResultSlot extends Slot {
        private final CraftingContainer grid;

        WorkbenchResultSlot(CraftingContainer grid, Container result, int index, int x, int y) {
            super(result, index, x, y);
            this.grid = grid;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public void onTake(Player player, ItemStack stack) {
            stack.onCraftedBy(player.level(), player, stack.getCount());
            for (int i = 0; i < grid.getContainerSize(); i++) {
                ItemStack in = grid.getItem(i);
                if (in.isEmpty()) {
                    continue;
                }
                ItemStack remainder = in.getItem().hasCraftingRemainingItem()
                        ? new ItemStack(in.getItem().getCraftingRemainingItem()) : ItemStack.EMPTY;
                grid.removeItem(i, 1);
                if (!remainder.isEmpty()) {
                    if (grid.getItem(i).isEmpty()) {
                        grid.setItem(i, remainder);
                    } else if (!player.getInventory().add(remainder)) {
                        player.drop(remainder, false);
                    }
                }
            }
        }
    }
}
