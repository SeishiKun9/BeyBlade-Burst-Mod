package com.beybladeburst.mod.registry;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.recipe.BeybladeAssemblyRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, BeybladeBurstMod.MOD_ID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BeybladeAssemblyRecipe>> BEYBLADE_ASSEMBLY =
            RECIPE_SERIALIZERS.register("beyblade_assembly", () -> new SimpleCraftingRecipeSerializer<>(BeybladeAssemblyRecipe::new));

    private ModRecipes() {}
}
