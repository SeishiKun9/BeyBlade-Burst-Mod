package com.beybladeburst.mod;

import com.beybladeburst.mod.entity.BladerNpcEntity;
import com.beybladeburst.mod.entity.RefereeNpcEntity;
import com.beybladeburst.mod.network.BeybladeCommandPayload;
import com.beybladeburst.mod.network.LauncherWorkbenchPayload;
import com.beybladeburst.mod.network.PlayerLaunchFxPayload;
import com.beybladeburst.mod.network.RefereeChoicePayload;
import com.beybladeburst.mod.network.WorkbenchCraftPayload;
import com.beybladeburst.mod.registry.ModBlockEntities;
import com.beybladeburst.mod.registry.ModBlocks;
import com.beybladeburst.mod.registry.ModEntities;
import com.beybladeburst.mod.registry.ModItems;
import com.beybladeburst.mod.registry.ModMenus;
import com.beybladeburst.mod.registry.ModRecipes;
import com.beybladeburst.mod.registry.ModStructures;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(BeybladeBurstMod.MOD_ID)
public final class BeybladeBurstMod {
    public static final String MOD_ID = "beybladeburst";

    public BeybladeBurstMod(IEventBus modEventBus) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModItems.CREATIVE_TABS.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        ModRecipes.RECIPE_SERIALIZERS.register(modEventBus);
        ModStructures.STRUCTURE_TYPES.register(modEventBus);
        ModStructures.STRUCTURE_PIECE_TYPES.register(modEventBus);
        modEventBus.addListener(this::onRegisterPayloads);
        modEventBus.addListener(this::onEntityAttributes);
    }

    private void onEntityAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.BLADER_NPC.get(), BladerNpcEntity.createAttributes().build());
        event.put(ModEntities.REFEREE_NPC.get(), RefereeNpcEntity.createAttributes().build());
    }

    private void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(
                BeybladeCommandPayload.TYPE,
                BeybladeCommandPayload.STREAM_CODEC,
                BeybladeCommandPayload::handleOnServer
        );
        registrar.playToServer(
                WorkbenchCraftPayload.TYPE,
                WorkbenchCraftPayload.STREAM_CODEC,
                WorkbenchCraftPayload::handleOnServer
        );
        registrar.playToServer(
                LauncherWorkbenchPayload.TYPE,
                LauncherWorkbenchPayload.STREAM_CODEC,
                LauncherWorkbenchPayload::handleOnServer
        );
        registrar.playToServer(
                RefereeChoicePayload.TYPE,
                RefereeChoicePayload.STREAM_CODEC,
                RefereeChoicePayload::handleOnServer
        );
        registrar.playToClient(
                PlayerLaunchFxPayload.TYPE,
                PlayerLaunchFxPayload.STREAM_CODEC,
                PlayerLaunchFxPayload::handleOnClient
        );
    }
}
