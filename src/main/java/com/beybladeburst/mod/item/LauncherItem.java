package com.beybladeburst.mod.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Burst Launcher: hold in mainhand with any Beyblade in offhand for a 1.5x Power Launch!
 */
public class LauncherItem extends Item {
    public LauncherItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack launcher = player.getItemInHand(hand);
        InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack beyStack = player.getItemInHand(otherHand);

        if (beyStack.getItem() instanceof BeybladeItem beyItem) {
            beyItem.launch(level, player, beyStack, 1.5f);
            player.getCooldowns().addCooldown(this, 12);
            return InteractionResultHolder.sidedSuccess(launcher, level.isClientSide);
        }
        return InteractionResultHolder.pass(launcher);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.beybladeburst.launcher").withStyle(ChatFormatting.GOLD));
    }
}
