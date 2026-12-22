package com.beybladeburst.mod.item;

import com.beybladeburst.mod.entity.BeybladeEntity;
import com.beybladeburst.mod.registry.BeybladeCatalog;
import com.beybladeburst.mod.registry.ModEntities;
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
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class BeybladeItem extends Item {
    private final BeybladeCatalog.BeybladeSpec spec;

    public BeybladeItem(BeybladeCatalog.BeybladeSpec spec, Properties properties) {
        super(properties);
        this.spec = spec;
    }

    public BeybladeCatalog.BeybladeSpec getSpec() {
        return spec;
    }

    public boolean launch(Level level, Player player, ItemStack stack, float powerMultiplier) {
        if (level.isClientSide) {
            return true;
        }
        BeybladeEntity entity = ModEntities.BEYBLADE.get().create(level);
        if (entity == null) {
            return false;
        }
        Vec3 look = player.getLookAngle();
        Vec3 horiz = new Vec3(look.x, 0.0, look.z);
        if (horiz.lengthSqr() < 1e-4) {
            horiz = new Vec3(0.0, 0.0, 1.0);
        } else {
            horiz = horiz.normalize();
        }
        Vec3 spawnPos = player.position().add(horiz.scale(1.15)).add(0.0, 0.65, 0.0);
        entity.setPos(spawnPos.x, spawnPos.y, spawnPos.z);

        double launchSpeed = (0.18 + spec.agility() * 0.015) * powerMultiplier;
        entity.initializeLaunch(spec, horiz.scale(launchSpeed).add(0.0, -0.05, 0.0), powerMultiplier);
        level.addFreshEntity(entity);
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.7f, 1.35f);

        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        player.getCooldowns().addCooldown(this, 10);
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        launch(level, player, stack, 1.0f);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal(spec.series() + " • " + spec.systemLabel()).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("Type: Attack | Spin: " + (spec.leftSpin() ? "Left" : "Right"))
                .withStyle(spec.leftSpin() ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GOLD));
        tooltip.add(Component.literal(
                "ATK " + spec.attack() + "  BST " + spec.burst() + "  WGT " + spec.weight()
                        + "  AGL " + spec.agility() + "  STA " + spec.stamina()
        ).withStyle(ChatFormatting.GRAY));
    }
}
