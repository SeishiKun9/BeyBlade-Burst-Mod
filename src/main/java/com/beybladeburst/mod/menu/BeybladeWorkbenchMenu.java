package com.beybladeburst.mod.menu;

import com.beybladeburst.mod.block.BeybladeWorkbenchBlock;
import com.beybladeburst.mod.item.BeybladePartItem;
import com.beybladeburst.mod.recipe.BeybladePartRecipes;
import com.beybladeburst.mod.registry.BeybladeCatalog;
import com.beybladeburst.mod.registry.ModMenus;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Container menu for the 1x2 Beyblade Workbench:
 * Crafts & upgrades modular HEAD (Energy Layer), BODY (Forge Disc), and DRIVER (Performance Tip) parts
 * across the Burst (raw mats) -> Evolution (previous Burst part + mats) -> Turbo (previous Evo part + mats) progression.
 * Assembling Head + Body + Driver into a complete Beyblade happens shapelessly in ANY slots of a Crafting Table!
 */
public class BeybladeWorkbenchMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;

    public BeybladeWorkbenchMenu(int containerId, Inventory playerInv, RegistryFriendlyByteBuf buf) {
        this(containerId, playerInv, buf.readBlockPos());
    }

    public BeybladeWorkbenchMenu(int containerId, Inventory playerInv, BlockPos benchPos) {
        super(ModMenus.BEYBLADE_WORKBENCH.get(), containerId);
        this.access = ContainerLevelAccess.create(playerInv.player.level(), benchPos);

        // Centered standard Player Inventory (3x9) + Hotbar (1x9)
        int invX = 37;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, invX + col * 18, 135 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, invX + col * 18, 193));
        }
    }

    public static int countRawItem(Inventory inv, Item item) {
        int total = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            if (st.is(item)) {
                total += st.getCount();
            }
        }
        return total;
    }

    public static int countPart(Inventory inv, BeybladePartItem.PartKind kind, String beyId) {
        int total = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            if (st.getItem() instanceof BeybladePartItem part
                    && part.getKind() == kind
                    && beyId.equals(BeybladePartItem.getPartBeyId(st))) {
                total += st.getCount();
            }
        }
        return total;
    }

    public static boolean canCraft(Player player, BeybladePartItem.PartKind kind, BeybladeCatalog.BeybladeSpec spec) {
        if (player.getAbilities().instabuild) {
            return true;
        }
        BeybladePartRecipes.PartRecipe recipe = BeybladePartRecipes.getRecipe(kind, spec);
        Inventory inv = player.getInventory();
        for (String prevId : recipe.requiredPrevBeyIds()) {
            if (countPart(inv, kind, prevId) < 1) {
                return false;
            }
        }
        for (ItemStack req : recipe.rawMaterials()) {
            if (countRawItem(inv, req.getItem()) < req.getCount()) {
                return false;
            }
        }
        return true;
    }

    private static void consumeRecipe(Player player, BeybladePartItem.PartKind kind, BeybladePartRecipes.PartRecipe recipe) {
        if (player.getAbilities().instabuild) {
            return;
        }
        Inventory inv = player.getInventory();
        for (String prevId : recipe.requiredPrevBeyIds()) {
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack st = inv.getItem(i);
                if (st.getItem() instanceof BeybladePartItem part
                        && part.getKind() == kind
                        && prevId.equals(BeybladePartItem.getPartBeyId(st))) {
                    st.shrink(1);
                    break;
                }
            }
        }
        for (ItemStack req : recipe.rawMaterials()) {
            int remaining = req.getCount();
            for (int i = 0; i < inv.getContainerSize() && remaining > 0; i++) {
                ItemStack st = inv.getItem(i);
                if (st.is(req.getItem())) {
                    int take = Math.min(remaining, st.getCount());
                    st.shrink(take);
                    remaining -= take;
                }
            }
        }
    }

    /**
     * Server-side handler: crafts or upgrades the selected Head, Body, or Driver part!
     */
    public void craftPart(ServerPlayer player, BeybladePartItem.PartKind kind, int beyIndex) {
        if (beyIndex < 0 || beyIndex >= BeybladeCatalog.ALL.size()) {
            return;
        }
        BeybladeCatalog.BeybladeSpec spec = BeybladeCatalog.ALL.get(beyIndex);
        BeybladePartRecipes.PartRecipe recipe = BeybladePartRecipes.getRecipe(kind, spec);

        if (!canCraft(player, kind, spec)) {
            player.displayClientMessage(
                    Component.literal("Missing required part or materials to craft " + kind.shortLabel() + "!")
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }

        consumeRecipe(player, kind, recipe);
        ItemStack crafted = BeybladePartItem.createPart(kind, spec);
        if (!player.addItem(crafted)) {
            player.drop(crafted, false);
        }

        boolean isUpgrade = !recipe.requiredPrevBeyIds().isEmpty();
        player.level().playSound(null, player.blockPosition(),
                isUpgrade ? SoundEvents.ANVIL_USE : SoundEvents.SMITHING_TABLE_USE,
                SoundSource.BLOCKS, 0.8f, isUpgrade ? 1.4f : 1.2f);
        player.displayClientMessage(
                Component.literal((isUpgrade ? "Upgraded -> " : "Crafted ")
                        + BeybladePartItem.extractPartDisplayName(kind, spec)
                        + " (Assemble in Crafting Table!)").withStyle(ChatFormatting.GOLD),
                true
        );
        broadcastChanges();
    }

    @Override
    public boolean stillValid(Player player) {
        return access.evaluate(
                (level, pos) -> level.getBlockState(pos).getBlock() instanceof BeybladeWorkbenchBlock
                        && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0,
                true
        );
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
