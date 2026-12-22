package com.beybladeburst.mod.menu;

import com.beybladeburst.mod.block.BeybladeWorkbenchBlock;
import com.beybladeburst.mod.item.BeybladePartItem;
import com.beybladeburst.mod.registry.BeybladeCatalog;
import com.beybladeburst.mod.registry.ModItems;
import com.beybladeburst.mod.registry.ModMenus;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * Container menu for the 1x2 Beyblade Workbench:
 * - Crafts modular HEAD (Energy Layer), BODY (Forge Disc), and DRIVER (Performance Tip) parts for all 31 Beyblades.
 * - Holds 3 permanent Assembly Slots (Head + Body + Driver) to forge complete playable 3D Beyblades.
 */
public class BeybladeWorkbenchMenu extends AbstractContainerMenu {
    public static final int SLOT_HEAD = 0;
    public static final int SLOT_BODY = 1;
    public static final int SLOT_DRIVER = 2;

    private final ContainerLevelAccess access;
    private final SimpleContainer assemblySlots = new SimpleContainer(3);

    public BeybladeWorkbenchMenu(int containerId, Inventory playerInv, RegistryFriendlyByteBuf buf) {
        this(containerId, playerInv, buf.readBlockPos());
    }

    public BeybladeWorkbenchMenu(int containerId, Inventory playerInv, BlockPos benchPos) {
        super(ModMenus.BEYBLADE_WORKBENCH.get(), containerId);
        this.access = ContainerLevelAccess.create(playerInv.player.level(), benchPos);

        // 3 Assembly Slots on the bottom-right station (Head, Body, Driver)
        this.addSlot(new PartSlot(assemblySlots, SLOT_HEAD, 180, 124, BeybladePartItem.PartKind.HEAD));
        this.addSlot(new PartSlot(assemblySlots, SLOT_BODY, 180, 144, BeybladePartItem.PartKind.BODY));
        this.addSlot(new PartSlot(assemblySlots, SLOT_DRIVER, 180, 164, BeybladePartItem.PartKind.DRIVER));

        // Player Inventory (3x9) on bottom-left
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 124 + row * 18));
            }
        }
        // Player Hotbar (1x9)
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, 182));
        }
    }

    public ItemStack getAssemblyPart(int slotIndex) {
        return assemblySlots.getItem(slotIndex);
    }

    /**
     * Authoritative Survival material recipe for crafting a Head, Body, or Driver part.
     */
    public static List<ItemStack> getPartRecipe(BeybladePartItem.PartKind kind, BeybladeCatalog.BeybladeSpec spec) {
        boolean isGod = spec.systemLabel().equals("God Layer");
        boolean isChoZ = spec.systemLabel().equals("Cho-Z Layer");

        return switch (kind) {
            case HEAD -> {
                if (isChoZ) {
                    yield List.of(new ItemStack(Items.IRON_INGOT, 3), new ItemStack(Items.DIAMOND, 1));
                } else if (isGod) {
                    yield List.of(new ItemStack(Items.IRON_INGOT, 3), new ItemStack(Items.GOLD_INGOT, 1), new ItemStack(Items.REDSTONE, 1));
                } else {
                    yield List.of(new ItemStack(Items.IRON_INGOT, 2), new ItemStack(Items.GOLD_INGOT, 1));
                }
            }
            case BODY -> {
                if (isGod || isChoZ) {
                    yield List.of(new ItemStack(Items.IRON_INGOT, 2), new ItemStack(Items.GOLD_INGOT, 1));
                } else {
                    yield List.of(new ItemStack(Items.IRON_INGOT, 2));
                }
            }
            case DRIVER -> {
                if (isGod || isChoZ) {
                    yield List.of(new ItemStack(Items.IRON_INGOT, 1), new ItemStack(Items.REDSTONE, 1), new ItemStack(Items.GOLD_INGOT, 1));
                } else {
                    yield List.of(new ItemStack(Items.IRON_INGOT, 1), new ItemStack(Items.REDSTONE, 1));
                }
            }
        };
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

    private static boolean hasAllIngredients(Player player, List<ItemStack> recipe) {
        if (player.getAbilities().instabuild) {
            return true;
        }
        for (ItemStack req : recipe) {
            if (countItem(player.getInventory(), req.getItem()) < req.getCount()) {
                return false;
            }
        }
        return true;
    }

    private static void consumeIngredients(Player player, List<ItemStack> recipe) {
        if (player.getAbilities().instabuild) {
            return;
        }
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

    /**
     * Server-side handler: craft a Head, Body, or Driver part for the chosen Beyblade.
     */
    public void craftPart(ServerPlayer player, BeybladePartItem.PartKind kind, int beyIndex) {
        if (beyIndex < 0 || beyIndex >= BeybladeCatalog.ALL.size()) {
            return;
        }
        BeybladeCatalog.BeybladeSpec spec = BeybladeCatalog.ALL.get(beyIndex);
        List<ItemStack> recipe = getPartRecipe(kind, spec);
        if (!hasAllIngredients(player, recipe)) {
            player.displayClientMessage(Component.literal("Missing materials to craft " + kind.shortLabel() + "!").withStyle(ChatFormatting.RED), true);
            return;
        }
        consumeIngredients(player, recipe);
        ItemStack crafted = BeybladePartItem.createPart(kind, spec);

        // Place directly into matching empty Assembly Slot if open; otherwise add to player inventory!
        int targetSlot = switch (kind) {
            case HEAD -> SLOT_HEAD;
            case BODY -> SLOT_BODY;
            case DRIVER -> SLOT_DRIVER;
        };
        if (assemblySlots.getItem(targetSlot).isEmpty()) {
            assemblySlots.setItem(targetSlot, crafted);
        } else if (!player.addItem(crafted)) {
            player.drop(crafted, false);
        }

        player.level().playSound(null, player.blockPosition(), SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 0.8f, 1.25f);
        broadcastChanges();
    }

    /**
     * Server-side handler: assemble Head + Body + Driver into a complete playable 3D Beyblade!
     */
    public void assembleBeyblade(ServerPlayer player) {
        ItemStack head = assemblySlots.getItem(SLOT_HEAD);
        ItemStack body = assemblySlots.getItem(SLOT_BODY);
        ItemStack driver = assemblySlots.getItem(SLOT_DRIVER);

        if (head.isEmpty() || body.isEmpty() || driver.isEmpty()) {
            player.displayClientMessage(
                    Component.literal("Place a Head, Body, and Driver in the 3 Assembly Slots first!").withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }
        String beyId = BeybladePartItem.getPartBeyId(head);
        if (beyId == null) {
            beyId = BeybladeCatalog.ALL.getFirst().id();
        }
        var beyHolder = ModItems.BEYBLADES.get(beyId);
        if (beyHolder == null) {
            return;
        }

        head.shrink(1);
        body.shrink(1);
        driver.shrink(1);

        ItemStack result = beyHolder.get().getDefaultInstance();
        if (!player.addItem(result)) {
            player.drop(result, false);
        }

        player.level().playSound(null, player.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.75f, 1.45f);
        player.displayClientMessage(
                Component.literal("Assembled " + BeybladeCatalog.getOrDefault(beyId).displayName() + "!")
                        .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
                true
        );
        broadcastChanges();
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.access.execute((level, pos) -> this.clearContainer(player, this.assemblySlots));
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
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        if (index < 3) {
            if (!this.moveItemStackTo(stack, 3, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (stack.getItem() instanceof BeybladePartItem partItem) {
                int target = switch (partItem.getKind()) {
                    case HEAD -> SLOT_HEAD;
                    case BODY -> SLOT_BODY;
                    case DRIVER -> SLOT_DRIVER;
                };
                if (!this.moveItemStackTo(stack, target, target + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    private static final class PartSlot extends Slot {
        private final BeybladePartItem.PartKind accepted;

        PartSlot(SimpleContainer container, int index, int x, int y, BeybladePartItem.PartKind accepted) {
            super(container, index, x, y);
            this.accepted = accepted;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.getItem() instanceof BeybladePartItem part && part.getKind() == accepted;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }
}
