package com.frontiermilitary.registry;

import com.frontiermilitary.FrontierMilitary;
import com.frontiermilitary.recipe.WorkbenchRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModRecipes {
    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, FrontierMilitary.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, FrontierMilitary.MODID);

    public static final RegistryObject<RecipeType<WorkbenchRecipe>> WORKBENCH_TYPE = TYPES.register("workbench",
            () -> RecipeType.simple(new ResourceLocation(FrontierMilitary.MODID, "workbench")));
    public static final RegistryObject<RecipeSerializer<WorkbenchRecipe>> WORKBENCH_SERIALIZER =
            SERIALIZERS.register("workbench", WorkbenchRecipe.Serializer::new);

    private ModRecipes() {}
}
