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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Show-accurate 3D Beyblade Burst Launcher with authentic two-step battle loading:
 *   1. Hold Launcher in Main Hand + Beyblade in Offhand -> Right-Click to LOAD the Beyblade onto the Launcher.
 *   2. Shift + Right-Click with loaded Launcher -> LAUNCH ("3... 2... 1... Let It Rip!").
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
    public boolean isFoil(ItemStack stack) {
        return getLoadedBeybladeId(stack) != null || super.isFoil(stack);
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

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack launcher = player.getItemInHand(hand);
        String loadedId = getLoadedBeybladeId(launcher);

        // SHIFT + RIGHT-CLICK: Launch the currently loaded Beyblade!
        if (player.isShiftKeyDown()) {
            if (loadedId == null) {
                if (!level.isClientSide) {
                    player.displayClientMessage(
                            Component.literal("No Beyblade loaded! Put a Beyblade in your offhand and Right-Click to load it.")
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

        // NORMAL RIGHT-CLICK (Launcher in Main Hand + Beyblade in Offhand): Load the Beyblade onto the Launcher!
        if (hand == InteractionHand.MAIN_HAND) {
            ItemStack offhand = player.getOffhandItem();
            if (offhand.getItem() instanceof BeybladeItem beyItem) {
                if (loadedId != null) {
                    if (!level.isClientSide) {
                        BeybladeCatalog.BeybladeSpec cur = BeybladeCatalog.getOrDefault(loadedId);
                        player.displayClientMessage(
                                Component.literal(cur.displayName() + " is already loaded! Shift + Right-Click to launch.")
                                        .withStyle(ChatFormatting.YELLOW),
                                true
                        );
                    }
                    return InteractionResultHolder.fail(launcher);
                }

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
                    setLoadedBeybladeId(launcher, spec.id());
                    if (!player.getAbilities().instabuild) {
                        offhand.shrink(1);
                    }
                    level.playSound(null, player.blockPosition(), SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 0.65f, 1.65f);
                    player.displayClientMessage(
                            Component.literal("Loaded " + spec.displayName() + "! Shift + Right-Click to launch!")
                                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
                            true
                    );
                }
                return InteractionResultHolder.sidedSuccess(launcher, level.isClientSide);
            }

            // Normal right-click with empty offhand while loaded: safely unload Beyblade back to player
            if (loadedId != null && offhand.isEmpty()) {
                if (!level.isClientSide) {
                    var beyHolder = ModItems.BEYBLADES.get(loadedId);
                    setLoadedBeybladeId(launcher, null);
                    if (beyHolder != null && !player.getAbilities().instabuild) {
                        ItemStack returned = beyHolder.get().getDefaultInstance();
                        if (!player.addItem(returned)) {
                            player.drop(returned, false);
                        }
                    }
                    level.playSound(null, player.blockPosition(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.PLAYERS, 0.55f, 1.4f);
                    player.displayClientMessage(Component.literal("Unloaded Beyblade from Launcher.").withStyle(ChatFormatting.GRAY), true);
                }
                return InteractionResultHolder.sidedSuccess(launcher, level.isClientSide);
            }
        }

        if (!level.isClientSide) {
            String msg = loadedId != null
                    ? "Shift + Right-Click to launch your loaded Beyblade!"
                    : "Hold Launcher in Main Hand + Beyblade in Offhand, then Right-Click to load!";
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
            tooltip.add(Component.literal("Loaded: Empty").withStyle(ChatFormatting.DARK_GRAY));
        }
        tooltip.add(Component.literal(seriesLabel).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal(
                String.format("Launch Power: %.2fx | Spin: %s", powerMultiplier, dualSpin ? "Left & Right (LR)" : "Right-Spin")
        ).withStyle(dualSpin ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.beybladeburst.launcher").withStyle(ChatFormatting.GRAY));
    }
}
