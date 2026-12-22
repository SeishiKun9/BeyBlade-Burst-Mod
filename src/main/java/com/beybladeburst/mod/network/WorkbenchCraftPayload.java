package com.beybladeburst.mod.network;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.item.BeybladePartItem;
import com.beybladeburst.mod.menu.BeybladeWorkbenchMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client-to-server packet for crafting Beyblade Head / Body / Driver parts
 * and assembling complete Beyblades inside the 1x2 Beyblade Workbench GUI.
 */
public record WorkbenchCraftPayload(byte action, int beyIndex) implements CustomPacketPayload {
    public static final byte ACTION_CRAFT_HEAD = 1;
    public static final byte ACTION_CRAFT_BODY = 2;
    public static final byte ACTION_CRAFT_DRIVER = 3;
    public static final byte ACTION_ASSEMBLE = 4;

    public static final CustomPacketPayload.Type<WorkbenchCraftPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(BeybladeBurstMod.MOD_ID, "workbench_craft"));

    public static final StreamCodec<ByteBuf, WorkbenchCraftPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BYTE,
                    WorkbenchCraftPayload::action,
                    ByteBufCodecs.VAR_INT,
                    WorkbenchCraftPayload::beyIndex,
                    WorkbenchCraftPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(WorkbenchCraftPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!(player.containerMenu instanceof BeybladeWorkbenchMenu menu)) {
                return;
            }
            switch (payload.action()) {
                case ACTION_CRAFT_HEAD -> menu.craftPart(player, BeybladePartItem.PartKind.HEAD, payload.beyIndex());
                case ACTION_CRAFT_BODY -> menu.craftPart(player, BeybladePartItem.PartKind.BODY, payload.beyIndex());
                case ACTION_CRAFT_DRIVER -> menu.craftPart(player, BeybladePartItem.PartKind.DRIVER, payload.beyIndex());
                case ACTION_ASSEMBLE -> menu.assembleBeyblade(player);
                default -> {}
            }
        });
    }
}
