package com.beybladeburst.mod.item;

import com.beybladeburst.mod.registry.BeybladeCatalog;
import com.beybladeburst.mod.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Show-accurate 3D Beyblade Burst Launcher with instant physical loading:
 *   1. Hold Launcher in Main Hand + put a Beyblade in Offhand -> Beyblade instantly snaps onto the Launcher prongs (3D model visible!).
 *   2. Shift + Right-Click with loaded Launcher -> LAUNCH ("3... 2... 1... Let It Rip!").
 *   3. Normal Right-Click with empty Offhand -> Unload Beyblade back to inventory (or Right-Click with another Beyblade in Offhand to swap).
 */
public class LauncherItem extends Item {
    private static final String TAG_LOADED_BEY = "LoadedBeyblade";

    private final float powerMultiplier;
    private final int cooldownTicks;
    private final boolean dualSpin;
    private final String seriesLabel;
    private final boolean swordClang;

    public LauncherItem(
            float powerMultiplier,
            int cooldownTicks,
            boolean dualSpin,
            String seriesLabel,
            boolean swordClang,
            Properties properties
    ) {
        super(properties);
        this.powerMultiplier = powerMultiplier;
        this.cooldownTicks = cooldownTicks;
        this.dualSpin = dualSpin;
        this.seriesLabel = seriesLabel;
        this.swordClang = swordClang;
    }

    public boolean isSwordStyle() {
        return swordClang;
    }

    public static String getLoadedBeybladeId(ItemStack launcherStack) {
        CustomData data = launcherStack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return null;
        }
        CompoundTag tag = data.copyTag();
        if (!tag.contains(TAG_LOADED_BEY)) {
            return null;
        }
        String id = tag.getString(TAG_LOADED_BEY);
        return id.isEmpty() ? null : id;
    }

    public static void setLoadedBeybladeId(ItemStack launcherStack, String beyId) {
        CustomData.update(DataComponents.CUSTOM_DATA, launcherStack, tag -> {
            if (beyId == null || beyId.isEmpty()) {
                tag.remove(TAG_LOADED_BEY);
            } else {
                tag.putString(TAG_LOADED_BEY, beyId);
            }
        });
    }

    @Override
    public Component getName(ItemStack stack) {
        String loadedId = getLoadedBeybladeId(stack);
        if (loadedId != null) {
            BeybladeCatalog.BeybladeSpec spec = BeybladeCatalog.getOrDefault(loadedId);
            return super.getName(stack).copy().append(
                    Component.literal(" [" + spec.displayName() + "]").withStyle(ChatFormatting.GOLD)
            );
        }
        return super.getName(stack);
    }

    /**
     * Instantly snaps a compatible Beyblade from the player's Offhand onto the Main Hand Launcher prongs.
     */
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide || !isSelected || !(entity instanceof Player player)) {
            return;
        }
        if (player.getMainHandItem() != stack || getLoadedBeybladeId(stack) != null) {
            return;
        }
        ItemStack offhand = player.getOffhandItem();
        if (!(offhand.getItem() instanceof BeybladeItem beyItem)) {
            return;
        }
        BeybladeCatalog.BeybladeSpec spec = beyItem.getSpec();
        if (spec.leftSpin() && !dualSpin) {
            return;
        }
        snapBeybladeOntoLauncher(level, player, stack, offhand, spec);
    }

    private void snapBeybladeOntoLauncher(
            Level level,
            Player player,
            ItemStack launcher,
            ItemStack offhand,
            BeybladeCatalog.BeybladeSpec spec
    ) {
        setLoadedBeybladeId(launcher, spec.id());
        offhand.shrink(1);
        level.playSound(null, player.blockPosition(), SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 0.65f, 1.65f);
        player.displayClientMessage(
                Component.literal("Loaded " + spec.displayName() + " onto Launcher! Shift + Right-Click to launch!")
                        .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
                true
        );
    }

    private void returnBeybladeToInventory(Player player, String beyId) {
        var beyHolder = ModItems.BEYBLADES.get(beyId);
        if (beyHolder == null) {
            return;
        }
        ItemStack returned = beyHolder.get().getDefaultInstance();
        if (player.getAbilities().instabuild && player.getInventory().contains(returned)) {
            return;
        }
        if (!player.addItem(returned)) {
            player.drop(returned, false);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack launcher = player.getItemInHand(hand);
        String loadedId = getLoadedBeybladeId(launcher);

        // SHIFT + RIGHT-CLICK: Launch the currently loaded Beyblade!
        if (player.isShiftKeyDown()) {
            if (loadedId == null) {
                if (!level.isClientSide) {
                    player.displayClientMessage(
                            Component.literal("No Beyblade loaded! Put a Beyblade in your offhand to snap it onto the Launcher.")
                                    .withStyle(ChatFormatting.RED),
                            true
                    );
                }
                return InteractionResultHolder.fail(launcher);
            }

            if (player.getCooldowns().isOnCooldown(this)) {
                return InteractionResultHolder.fail(launcher);
            }

            var beyHolder = ModItems.BEYBLADES.get(loadedId);
            if (beyHolder == null) {
                setLoadedBeybladeId(launcher, null);
                return InteractionResultHolder.fail(launcher);
            }

            boolean launched = beyHolder.get().launchFromLoadedLauncher(level, player, powerMultiplier);
            if (launched) {
                if (!level.isClientSide) {
                    setLoadedBeybladeId(launcher, null);
                    if (swordClang) {
                        level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.55f, 1.85f);
                    }
                }
                player.getCooldowns().addCooldown(this, cooldownTicks);
                return InteractionResultHolder.sidedSuccess(launcher, level.isClientSide);
            }
            return InteractionResultHolder.fail(launcher);
        }

        // NORMAL RIGHT-CLICK (Main Hand): Load/swap from Offhand or unload when Offhand is empty
        if (hand == InteractionHand.MAIN_HAND) {
            ItemStack offhand = player.getOffhandItem();
            if (offhand.getItem() instanceof BeybladeItem beyItem) {
                BeybladeCatalog.BeybladeSpec spec = beyItem.getSpec();
                if (spec.leftSpin() && !dualSpin) {
                    if (!level.isClientSide) {
                        player.displayClientMessage(
                                Component.literal("Use a Dual-Spin LR Launcher or Xcalibur Sword Launcher for Left-Spin Beyblades!")
                                        .withStyle(ChatFormatting.LIGHT_PURPLE),
                                true
                        );
                    }
                    return InteractionResultHolder.fail(launcher);
                }

                if (!level.isClientSide) {
                    if (loadedId != null) {
                        returnBeybladeToInventory(player, loadedId);
                    }
                    snapBeybladeOntoLauncher(level, player, launcher, offhand, spec);
                }
                return InteractionResultHolder.sidedSuccess(launcher, level.isClientSide);
            }

            // Normal right-click with empty offhand while loaded: unload Beyblade back to main inventory
            if (loadedId != null && offhand.isEmpty()) {
                if (!level.isClientSide) {
                    setLoadedBeybladeId(launcher, null);
                    returnBeybladeToInventory(player, loadedId);
                    level.playSound(null, player.blockPosition(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.PLAYERS, 0.55f, 1.4f);
                    player.displayClientMessage(Component.literal("Unloaded Beyblade from Launcher.").withStyle(ChatFormatting.GRAY), true);
                }
                return InteractionResultHolder.sidedSuccess(launcher, level.isClientSide);
            }
        }

        if (!level.isClientSide) {
            String msg = loadedId != null
                    ? "Shift + Right-Click to launch your loaded Beyblade!"
                    : "Put a Beyblade in your Offhand to snap it onto the Launcher!";
            player.displayClientMessage(Component.literal(msg).withStyle(ChatFormatting.YELLOW), true);
        }
        return InteractionResultHolder.pass(launcher);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String loadedId = getLoadedBeybladeId(stack);
        if (loadedId != null) {
            BeybladeCatalog.BeybladeSpec spec = BeybladeCatalog.getOrDefault(loadedId);
            tooltip.add(Component.literal("Loaded: " + spec.displayName() + " (Shift + Right-Click to Launch!)")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        } else {
            tooltip.add(Component.literal("Loaded: Empty (Put Beyblade in Offhand)").withStyle(ChatFormatting.DARK_GRAY));
        }
        tooltip.add(Component.literal(seriesLabel).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal(
                String.format("Launch Power: %.2fx | Spin: %s", powerMultiplier, dualSpin ? "Left & Right (LR)" : "Right-Spin")
        ).withStyle(dualSpin ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.beybladeburst.launcher").withStyle(ChatFormatting.GRAY));
    }
}
