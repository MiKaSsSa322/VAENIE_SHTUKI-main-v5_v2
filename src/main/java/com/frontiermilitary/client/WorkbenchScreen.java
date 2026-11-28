package com.frontiermilitary.client;

import com.frontiermilitary.menu.WorkbenchMenu;
import com.frontiermilitary.recipe.WorkbenchRecipe;
import com.frontiermilitary.registry.ModRecipes;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

/** Экран верстака: ванильная сетка 3x3 + справа справочник рецептов (стрелки листают, показываются ингредиенты). */
public class WorkbenchScreen extends AbstractContainerScreen<WorkbenchMenu> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/gui/container/crafting_table.png");
    private List<WorkbenchRecipe> recipes = new ArrayList<>();
    private int page = 0;

    public WorkbenchScreen(WorkbenchMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = 29;
        if (Minecraft.getInstance().level != null) {
            recipes = Minecraft.getInstance().level.getRecipeManager().getAllRecipesFor(ModRecipes.WORKBENCH_TYPE.get());
        }
        int bx = this.leftPos + this.imageWidth + 8;
        this.addRenderableWidget(Button.builder(Component.literal("<"), b -> page = (page + recipes.size() - 1) % Math.max(1, recipes.size()))
                .bounds(bx, this.topPos + 2, 20, 16).build());
        this.addRenderableWidget(Button.builder(Component.literal(">"), b -> page = (page + 1) % Math.max(1, recipes.size()))
                .bounds(bx + 62, this.topPos + 2, 20, 16).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        this.renderBackground(g);
        super.render(g, mouseX, mouseY, partial);
        renderRecipePanel(g, mouseX, mouseY);
        this.renderTooltip(g, mouseX, mouseY);
    }

    private void renderRecipePanel(GuiGraphics g, int mouseX, int mouseY) {
        if (recipes.isEmpty()) {
            return;
        }
        int bx = this.leftPos + this.imageWidth + 8;
        int by = this.topPos + 2;
        if (page >= recipes.size()) {
            page = 0;
        }
        WorkbenchRecipe r = recipes.get(page);
        g.drawCenteredString(this.font, Component.literal((page + 1) + "/" + recipes.size()), bx + 41, by + 4, 0xFFFFFF);
        ItemStack result = r.getResultItem(Minecraft.getInstance().level.registryAccess());
        g.fill(bx, by + 22, bx + 82, by + 150, 0xAA000000);
        g.renderItem(result, bx + 4, by + 26);
        g.renderItemDecorations(this.font, result, bx + 4, by + 26);
        g.drawString(this.font, Component.literal("\u2190"), bx + 26, by + 30, 0xAAAAAA, false);
        int i = 0;
        ItemStack hovered = ItemStack.EMPTY;
        for (Ingredient ing : r.getIngredients()) {
            ItemStack[] items = ing.getItems();
            if (items.length == 0) {
                continue;
            }
            int x = bx + 4 + (i % 4) * 19;
            int y = by + 50 + (i / 4) * 19;
            ItemStack shown = items[(int) ((System.currentTimeMillis() / 1000L) % items.length)];
            g.renderItem(shown, x, y);
            if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) {
                hovered = shown;
            }
            i++;
        }
        if (mouseX >= bx + 4 && mouseX < bx + 20 && mouseY >= by + 26 && mouseY < by + 42) {
            hovered = result;
        }
        if (!hovered.isEmpty()) {
            g.renderTooltip(this.font, hovered, mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        g.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
    }
}
