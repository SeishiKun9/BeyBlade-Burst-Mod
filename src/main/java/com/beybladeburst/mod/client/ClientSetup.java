package com.beybladeburst.mod.client;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.item.LauncherItem;
import com.beybladeburst.mod.registry.ModBlockEntities;
import com.beybladeburst.mod.registry.ModEntities;
import com.beybladeburst.mod.registry.ModItems;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

@EventBusSubscriber(modid = BeybladeBurstMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private static List<DeferredItem<LauncherItem>> allLaunchers() {
        return List.of(
                ModItems.DARK_LOGGER_LAUNCHER,
                ModItems.GOLD_LOGGER_LAUNCHER,
                ModItems.BLUE_LOGGER_LAUNCHER,
                ModItems.PURPLE_LOGGER_LAUNCHER,
                ModItems.SWORD_LAUNCHER
        );
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.BEYBLADE.get(), BeybladeEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.WBBA_BEYSTADIUM.get(), BeystadiumBlockEntityRenderer::new);
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        var models = event.getModels();
        for (DeferredItem<LauncherItem> holder : allLaunchers()) {
            ModelResourceLocation mrl = ModelResourceLocation.inventory(holder.getId());
            BakedModel original = models.get(mrl);
            if (original != null) {
                LauncherItemRenderer.registerUnwrappedModel(holder.get(), original);
                models.put(mrl, new BakedModelWrapper<>(original) {
                    @Override
                    public boolean isCustomRenderer() {
                        return true;
                    }
                });
            }
        }
    }

    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        IClientItemExtensions customRendererExt = new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return LauncherItemRenderer.getInstance();
            }
        };
        for (DeferredItem<LauncherItem> holder : allLaunchers()) {
            event.registerItem(customRendererExt, holder.get());
        }
        for (var beyHolder : ModItems.BEYBLADES.values()) {
            event.registerItem(customRendererExt, beyHolder.get());
        }
    }

    private ClientSetup() {}
}
