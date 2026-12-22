package com.beybladeburst.mod.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Show-accurate 3D Beyblade Burst Launcher.
 * Requires a BeybladeItem in the player's other hand to launch!
 */
public class LauncherItem extends Item {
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

    public boolean tryLaunchPair(Level level, Player player, ItemStack launcherStack, BeybladeItem beyItem, ItemStack beyStack) {
        if (player.getCooldowns().isOnCooldown(this) || player.getCooldowns().isOnCooldown(beyItem)) {
            return false;
        }
        if (beyItem.getSpec().leftSpin() && !dualSpin) {
            if (!level.isClientSide) {
                player.displayClientMessage(
                        Component.literal("Use a Dual-Spin LR Launcher or Xcalibur Sword Launcher for Left-Spin Beyblades!")
                                .withStyle(ChatFormatting.LIGHT_PURPLE),
                        true
                );
            }
            return false;
        }
        boolean launched = beyItem.launchWithLauncher(level, player, beyStack, powerMultiplier);
        if (launched) {
            if (!level.isClientSide && swordClang) {
                level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.55f, 1.85f);
            }
            player.getCooldowns().addCooldown(this, cooldownTicks);
        }
        return launched;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack launcher = player.getItemInHand(hand);
        InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack beyStack = player.getItemInHand(otherHand);

        if (beyStack.getItem() instanceof BeybladeItem beyItem) {
            boolean launched = tryLaunchPair(level, player, launcher, beyItem, beyStack);
            return launched
                    ? InteractionResultHolder.sidedSuccess(launcher, level.isClientSide)
                    : InteractionResultHolder.fail(launcher);
        }

        if (!level.isClientSide) {
            player.displayClientMessage(
                    Component.literal("Hold a Beyblade in your other hand to launch!").withStyle(ChatFormatting.RED),
                    true
            );
        }
        return InteractionResultHolder.fail(launcher);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal(seriesLabel).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal(
                String.format("Launch Power: %.2fx | Spin: %s", powerMultiplier, dualSpin ? "Left & Right (LR)" : "Right-Spin")
        ).withStyle(dualSpin ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.beybladeburst.launcher").withStyle(ChatFormatting.GRAY));
    }
}
