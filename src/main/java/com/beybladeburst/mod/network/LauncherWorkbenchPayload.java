package com.beybladeburst.mod.network;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.menu.LauncherWorkbenchMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client-to-server packet for crafting a 16-color dyed BeyLogger or Sword Launcher
 * at the Bey Launcher Workbench.
 */
public record LauncherWorkbenchPayload(boolean swordStyle, byte dyeOrdinal) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<LauncherWorkbenchPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(BeybladeBurstMod.MOD_ID, "launcher_workbench_craft"));

    public static final StreamCodec<ByteBuf, LauncherWorkbenchPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL,
                    LauncherWorkbenchPayload::swordStyle,
                    ByteBufCodecs.BYTE,
                    LauncherWorkbenchPayload::dyeOrdinal,
                    LauncherWorkbenchPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(LauncherWorkbenchPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (player.containerMenu instanceof LauncherWorkbenchMenu menu) {
                menu.craftLauncher(player, payload.swordStyle(), payload.dyeOrdinal());
            }
        });
    }
}
