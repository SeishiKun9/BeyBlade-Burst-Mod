package com.beybladeburst.mod.recipe;

import com.beybladeburst.mod.item.BeybladePartItem;
import com.beybladeburst.mod.registry.ModItems;
import com.beybladeburst.mod.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * Shapeless normal Crafting Table (or 2x2 inventory grid) assembly recipe:
 * put 1 crafted Head + 1 crafted Body + 1 crafted Driver into ANY 3 slots to assemble the complete 3D Beyblade!
 */
public class BeybladeAssemblyRecipe extends CustomRecipe {
    public BeybladeAssemblyRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        ItemStack head = ItemStack.EMPTY;
        ItemStack body = ItemStack.EMPTY;
        ItemStack driver = ItemStack.EMPTY;

        for (int i = 0; i < input.size(); i++) {
            ItemStack st = input.getItem(i);
            if (st.isEmpty()) {
                continue;
            }
            if (!(st.getItem() instanceof BeybladePartItem part)) {
                return false;
            }
            if (BeybladePartItem.getPartBeyId(st) == null) {
                return false;
            }
            switch (part.getKind()) {
                case HEAD -> {
                    if (!head.isEmpty()) return false;
                    head = st;
                }
                case BODY -> {
                    if (!body.isEmpty()) return false;
                    body = st;
                }
                case DRIVER -> {
                    if (!driver.isEmpty()) return false;
                    driver = st;
                }
            }
        }
        if (head.isEmpty() || body.isEmpty() || driver.isEmpty()) {
            return false;
        }
        String headId = BeybladePartItem.getPartBeyId(head);
        String bodyId = BeybladePartItem.getPartBeyId(body);
        String driverId = BeybladePartItem.getPartBeyId(driver);
        return headId != null && headId.equals(bodyId) && headId.equals(driverId);
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        for (int i = 0; i < input.size(); i++) {
            ItemStack st = input.getItem(i);
            if (st.getItem() instanceof BeybladePartItem part && part.getKind() == BeybladePartItem.PartKind.HEAD) {
                String beyId = BeybladePartItem.getPartBeyId(st);
                if (beyId != null) {
                    var holder = ModItems.BEYBLADES.get(beyId);
                    if (holder != null) {
                        return holder.get().getDefaultInstance();
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 3;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.BEYBLADE_ASSEMBLY.get();
    }
}
