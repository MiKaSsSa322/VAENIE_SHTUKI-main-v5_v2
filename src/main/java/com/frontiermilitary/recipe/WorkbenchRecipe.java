package com.frontiermilitary.recipe;

import com.frontiermilitary.registry.ModRecipes;
import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.ItemStack;

/**
 * Бесформенный рецепт, доступный ТОЛЬКО за верстаком оружейника (свой тип рецепта frontiermilitary:workbench).
 * Формат JSON тот же, что у crafting_shapeless.
 */
public class WorkbenchRecipe extends ShapelessRecipe {
    public WorkbenchRecipe(ResourceLocation id, String group, CraftingBookCategory category, ItemStack result,
                           NonNullList<Ingredient> ingredients) {
        super(id, group, category, result, ingredients);
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.WORKBENCH_TYPE.get();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.WORKBENCH_SERIALIZER.get();
    }

    public static class Serializer implements RecipeSerializer<WorkbenchRecipe> {
        private static WorkbenchRecipe wrap(ShapelessRecipe base) {
            return new WorkbenchRecipe(base.getId(), base.getGroup(), base.category(),
                    base.getResultItem(RegistryAccess.EMPTY), base.getIngredients());
        }

        @Override
        public WorkbenchRecipe fromJson(ResourceLocation id, JsonObject json) {
            return wrap(RecipeSerializer.SHAPELESS_RECIPE.fromJson(id, json));
        }

        @Override
        public WorkbenchRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            return wrap(RecipeSerializer.SHAPELESS_RECIPE.fromNetwork(id, buf));
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, WorkbenchRecipe recipe) {
            RecipeSerializer.SHAPELESS_RECIPE.toNetwork(buf, recipe);
        }
    }
}
