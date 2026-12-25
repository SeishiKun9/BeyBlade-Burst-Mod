package com.beybladeburst.mod.network;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.client.ClientScreenOpener;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Server-to-client packet that triggers the anime Player Launch whip animation
 * and 3D glowing launch sparks on the launching Blader for all nearby players.
 */
public record PlayerLaunchFxPayload(int entityId, int primaryRgb, int secondaryRgb, byte gradeOrdinal)
        implements CustomPacketPayload {
    public static final Type<PlayerLaunchFxPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(BeybladeBurstMod.MOD_ID, "player_launch_fx"));

    public static final StreamCodec<ByteBuf, PlayerLaunchFxPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PlayerLaunchFxPayload::entityId,
            ByteBufCodecs.INT, PlayerLaunchFxPayload::primaryRgb,
            ByteBufCodecs.INT, PlayerLaunchFxPayload::secondaryRgb,
            ByteBufCodecs.BYTE, PlayerLaunchFxPayload::gradeOrdinal,
            PlayerLaunchFxPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnClient(PlayerLaunchFxPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist == Dist.CLIENT) {
                ClientScreenOpener.onPlayerLaunchFx(
                        payload.entityId(),
                        payload.primaryRgb(),
                        payload.secondaryRgb(),
                        payload.gradeOrdinal()
                );
            }
        });
    }
}
