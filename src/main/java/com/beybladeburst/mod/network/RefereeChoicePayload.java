package com.beybladeburst.mod.network;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.block.BeystadiumBlock;
import com.beybladeburst.mod.block.BeystadiumBlockEntity;
import com.beybladeburst.mod.entity.BeybladeEntity;
import com.beybladeburst.mod.entity.BladerNpcEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

/**
 * Client-to-server packet sent when a player confirms PvNPC or Pure PVP mode with a WBBA Arena Referee.
 */
public record RefereeChoicePayload(BlockPos stadiumPos, boolean purePvp) implements CustomPacketPayload {
    public static final Type<RefereeChoicePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(BeybladeBurstMod.MOD_ID, "referee_choice"));

    public static final StreamCodec<ByteBuf, RefereeChoicePayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, RefereeChoicePayload::stadiumPos,
            ByteBufCodecs.BOOL, RefereeChoicePayload::purePvp,
            RefereeChoicePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(RefereeChoicePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player == null) {
                return;
            }
            Level level = player.level();
            BlockPos pos = payload.stadiumPos();
            if (player.position().distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 20.0 * 20.0) {
                return;
            }
            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof BeystadiumBlock stadium)) {
                return;
            }

            // Ensure stadium is active in PVP match mode
            if (state.getValue(BeystadiumBlock.MODE) != BeystadiumBlock.StadiumMode.PVP) {
                level.setBlock(pos, state.setValue(BeystadiumBlock.MODE, BeystadiumBlock.StadiumMode.PVP), Block.UPDATE_ALL);
            }

            if (level.getBlockEntity(pos) instanceof BeystadiumBlockEntity stBe) {
                stBe.setPurePvpMode(payload.purePvp());
                stBe.resetMatchScore();
            }

            // Synchronize stationed Arena Blader NPCs & clear NPC Beyblades when switching to Pure PVP!
            AABB search = BeystadiumBlock.getArenaBox(level, pos).inflate(4.0);
            List<BladerNpcEntity> npcs = level.getEntitiesOfClass(
                    BladerNpcEntity.class, search, n -> pos.equals(n.getHomeStadiumPos())
            );
            List<BeybladeEntity> activeBeys = level.getEntitiesOfClass(
                    BeybladeEntity.class,
                    BeystadiumBlock.getArenaBox(level, pos),
                    BeybladeEntity::isAlive
            );

            if (payload.purePvp()) {
                for (BeybladeEntity b : activeBeys) {
                    if (b.isAiBot()) {
                        b.discard();
                    }
                }
                for (BladerNpcEntity npc : npcs) {
                    npc.pauseForPlayerChallenge(20 * 60 * 5);
                }
            } else {
                for (BladerNpcEntity npc : npcs) {
                    npc.resumeArenaBattles(15);
                }
            }

            level.playSound(null, pos, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.NEUTRAL, 0.9f, payload.purePvp() ? 1.45f : 1.15f);
            String arenaLabel = stadium.isBrawlArena() ? "6-Player Brawl Stadium" : "1v1 Stadium";
            Component msg = payload.purePvp()
                    ? Component.literal("📣 WBBA REFEREE: Confirmed PURE PVP on this " + arenaLabel + "! NPCs stepped back — 3... 2... 1... LET IT RIP!").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD)
                    : Component.literal("📣 WBBA REFEREE: Confirmed PvNPC on this " + arenaLabel + "! Arena Bladers are ready — launch when ready!").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
            for (Player near : level.getEntitiesOfClass(Player.class, search.inflate(8.0))) {
                near.displayClientMessage(msg, false);
            }
        });
    }
}
