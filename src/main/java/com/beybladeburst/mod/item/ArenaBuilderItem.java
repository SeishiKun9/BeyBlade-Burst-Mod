package com.beybladeburst.mod.item;

import com.beybladeburst.mod.worldgen.WbbaBattleArenaPiece;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Creative / Instant Structure Builder item that constructs the complete 47x17x47 WBBA Battle Arena
 * (5x 1v1 stadiums, 3x 1v6 Brawl stadiums, 20 Blader NPCs, 8 WBBA Referees, and Workbench Bay).
 * Uses a 2-click safety confirmation so players never accidentally overwrite nearby builds!
 */
public class ArenaBuilderItem extends Item {
    private static final String TAG_CONFIRM_X = "ConfirmX";
    private static final String TAG_CONFIRM_Y = "ConfirmY";
    private static final String TAG_CONFIRM_Z = "ConfirmZ";
    private static final String TAG_CONFIRM_TICK = "ConfirmTick";

    public ArenaBuilderItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        // Place the Grand South Entrance (local x=23, z=46) flush with the clicked ground block (floor is local y=1)!
        BlockPos clicked = context.getClickedPos();
        int originX = clicked.getX() - (WbbaBattleArenaPiece.WIDTH / 2);
        int originY = clicked.getY() - 1;
        int originZ = clicked.getZ() - (WbbaBattleArenaPiece.DEPTH - 1) - 2;

        ItemStack stack = context.getItemInHand();
        long now = level.getGameTime();
        boolean confirmed = false;
        CustomData cd = stack.get(DataComponents.CUSTOM_DATA);
        if (cd != null) {
            var tag = cd.copyTag();
            if (tag.contains(TAG_CONFIRM_TICK)
                    && (now - tag.getLong(TAG_CONFIRM_TICK)) <= 120
                    && Math.abs(tag.getInt(TAG_CONFIRM_X) - originX) <= 3
                    && Math.abs(tag.getInt(TAG_CONFIRM_Z) - originZ) <= 3) {
                confirmed = true;
            }
        }

        if (!confirmed) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
                tag.putInt(TAG_CONFIRM_X, originX);
                tag.putInt(TAG_CONFIRM_Y, originY);
                tag.putInt(TAG_CONFIRM_Z, originZ);
                tag.putLong(TAG_CONFIRM_TICK, now);
            });
            // Show glowing gold corner beacons for the 47x47 footprint preview
            for (int cx : new int[]{originX, originX + WbbaBattleArenaPiece.WIDTH - 1}) {
                for (int cz : new int[]{originZ, originZ + WbbaBattleArenaPiece.DEPTH - 1}) {
                    serverLevel.sendParticles(ParticleTypes.END_ROD, cx + 0.5, originY + 2.5, cz + 0.5, 16, 0.2, 2.0, 0.2, 0.02);
                }
            }
            serverLevel.playSound(null, clicked, SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.BLOCKS, 0.8f, 1.35f);
            player.displayClientMessage(
                    Component.literal("Right-Click again within 6s to build the 47x17x47 WBBA Battle Arena (5x 1v1, 3x 1v6, NPCs, Referees & Workbenches)!")
                            .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
                    false
            );
            return InteractionResult.SUCCESS;
        }

        // Clear confirmation state and construct the entire arena instantly!
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(TAG_CONFIRM_TICK));
        WbbaBattleArenaPiece.buildInstantAt(serverLevel, originX, originY, originZ);

        serverLevel.playSound(null, clicked, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0f, 1.0f);
        serverLevel.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, clicked.getX() + 0.5, originY + 3.0, clicked.getZ() - 2.0, 40, 2.5, 1.5, 2.5, 0.2);
        player.displayClientMessage(
                Component.literal("★ WBBA BATTLE ARENA CONSTRUCTED! Step through the Grand South Gate ahead — talk to any Referee for PvNPC or PVP!")
                        .withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD),
                false
        );

        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Instant 47x17x47 WBBA Battle Arena Structure!").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        tooltip.add(Component.literal("Includes: 5x 1v1 Stadiums, 3x 1v6 Brawl Stadiums, 20 Blader NPCs,").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("8 WBBA Referees (PvNPC/PVP), Beyblade & Launcher Workbenches!").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("Right-Click ground twice (confirm) to construct north of you.").withStyle(ChatFormatting.GRAY));
    }
}
