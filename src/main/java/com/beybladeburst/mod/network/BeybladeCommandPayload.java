package com.beybladeburst.mod.network;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.entity.BeybladeEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

/**
 * Client-to-server Blader battle command packet supporting real-time 1=Attack (with unique per-Beyblade skills),
 * 2=Defend (with future Stamina/Defense skills), 3=Evade, and Training recall.
 */
public record BeybladeCommandPayload(byte command, byte skillIndex) implements CustomPacketPayload {
    public static final byte CMD_ATTACK = 1;
    public static final byte CMD_DEFEND = 2;
    public static final byte CMD_EVADE = 3;
    public static final byte CMD_STOP_TRAINING = 4;

    public static final CustomPacketPayload.Type<BeybladeCommandPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(BeybladeBurstMod.MOD_ID, "blader_command"));

    public static final StreamCodec<ByteBuf, BeybladeCommandPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BYTE,
                    BeybladeCommandPayload::command,
                    ByteBufCodecs.BYTE,
                    BeybladeCommandPayload::skillIndex,
                    BeybladeCommandPayload::new
            );

    public BeybladeCommandPayload(byte command) {
        this(command, (byte) 0);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(BeybladeCommandPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            List<BeybladeEntity> owned = player.level().getEntitiesOfClass(
                    BeybladeEntity.class,
                    player.getBoundingBox().inflate(16.0),
                    bey -> bey.isOwnedBy(player.getUUID()) && bey.isActiveInStadium()
            );
            if (!owned.isEmpty()) {
                owned.getFirst().executeBladerCommand(player, payload.command(), payload.skillIndex());
            }
        });
    }
}
