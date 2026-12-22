package com.beybladeburst.mod.menu;

import com.beybladeburst.mod.block.BeyLauncherWorkbenchBlock;
import com.beybladeburst.mod.item.LauncherItem;
import com.beybladeburst.mod.registry.ModItems;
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
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * Container menu for the Bey Launcher Workbench:
 * Crafts custom 16-color dyed BeyLogger String Launchers and Xcalibur Sword Launchers
 * using Iron, String, Redstone, (Gold for Sword), and ANY Minecraft Dye!
 */
public class LauncherWorkbenchMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;

    public LauncherWorkbenchMenu(int containerId, Inventory playerInv, RegistryFriendlyByteBuf buf) {
        this(containerId, playerInv, buf.readBlockPos());
    }

    public LauncherWorkbenchMenu(int containerId, Inventory playerInv, BlockPos benchPos) {
        super(ModMenus.BEY_LAUNCHER_WORKBENCH.get(), containerId);
        this.access = ContainerLevelAccess.create(playerInv.player.level(), benchPos);

        int invX = 37;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, invX + col * 18, 124 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, invX + col * 18, 182));
        }
    }

    public static List<ItemStack> getRecipe(boolean swordStyle, DyeColor color) {
        Item dyeItem = DyeItem.byColor(color);
        if (swordStyle) {
            return List.of(
                    new ItemStack(dyeItem, 1),
                    new ItemStack(Items.IRON_INGOT, 4),
                    new ItemStack(Items.GOLD_INGOT, 2),
                    new ItemStack(Items.STRING, 2),
                    new ItemStack(Items.REDSTONE, 1)
            );
        }
        return List.of(
                new ItemStack(dyeItem, 1),
                new ItemStack(Items.IRON_INGOT, 3),
                new ItemStack(Items.STRING, 2),
                new ItemStack(Items.REDSTONE, 1)
        );
    }

    public static int countItem(Inventory inv, Item item) {
        int total = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            if (st.is(item)) {
                total += st.getCount();
            }
        }
        return total;
    }

    public static boolean canCraft(Player player, boolean swordStyle, DyeColor color) {
        if (player.getAbilities().instabuild) {
            return true;
        }
        for (ItemStack req : getRecipe(swordStyle, color)) {
            if (countItem(player.getInventory(), req.getItem()) < req.getCount()) {
                return false;
            }
        }
        return true;
    }

    public void craftLauncher(ServerPlayer player, boolean swordStyle, int dyeOrdinal) {
        DyeColor[] colors = DyeColor.values();
        if (dyeOrdinal < 0 || dyeOrdinal >= colors.length) {
            return;
        }
        DyeColor color = colors[dyeOrdinal];
        List<ItemStack> recipe = getRecipe(swordStyle, color);

        if (!canCraft(player, swordStyle, color)) {
            player.displayClientMessage(
                    Component.literal("Missing " + DyeItem.byColor(color).getDescription().getString() + " or materials!")
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }

        if (!player.getAbilities().instabuild) {
            Inventory inv = player.getInventory();
            for (ItemStack req : recipe) {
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

        ItemStack launcher = swordStyle
                ? ModItems.SWORD_LAUNCHER.get().getDefaultInstance()
                : ModItems.CUSTOM_LOGGER_LAUNCHER.get().getDefaultInstance();
        LauncherItem.applyDyeColor(launcher, color);

        if (!player.addItem(launcher)) {
            player.drop(launcher, false);
        }

        player.level().playSound(null, player.blockPosition(), SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 0.85f, 1.35f);
        player.displayClientMessage(
                Component.literal("Crafted " + launcher.getHoverName().getString() + "!").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
                true
        );
        broadcastChanges();
    }

    @Override
    public boolean stillValid(Player player) {
        return access.evaluate(
                (level, pos) -> level.getBlockState(pos).getBlock() instanceof BeyLauncherWorkbenchBlock
                        && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0,
                true
        );
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
