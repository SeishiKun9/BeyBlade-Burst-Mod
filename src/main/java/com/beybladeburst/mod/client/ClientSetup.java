package com.beybladeburst.mod.client;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.item.LauncherItem;
import com.beybladeburst.mod.registry.ModBlockEntities;
import com.beybladeburst.mod.registry.ModEntities;
import com.beybladeburst.mod.registry.ModItems;
import com.beybladeburst.mod.registry.ModMenus;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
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
                ModItems.CUSTOM_LOGGER_LAUNCHER,
                ModItems.SWORD_LAUNCHER
        );
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.BEYBLADE.get(), BeybladeEntityRenderer::new);
        event.registerEntityRenderer(ModEntities.BLADER_NPC.get(), BladerNpcRenderer::new);
        event.registerEntityRenderer(ModEntities.REFEREE_NPC.get(), RefereeNpcRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.WBBA_BEYSTADIUM.get(), BeystadiumBlockEntityRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.BEYBLADE_WORKBENCH.get(), BeybladeWorkbenchScreen::new);
        event.register(ModMenus.BEY_LAUNCHER_WORKBENCH.get(), LauncherWorkbenchScreen::new);
    }

    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        event.register(
                (stack, tintIndex) -> tintIndex == 0 ? LauncherItem.getTintColor(stack, 0x1652C8) : 0xFFFFFFFF,
                ModItems.CUSTOM_LOGGER_LAUNCHER.get()
        );
        event.register(
                (stack, tintIndex) -> tintIndex == 0 ? LauncherItem.getTintColor(stack, 0xC81E2E) : 0xFFFFFFFF,
                ModItems.SWORD_LAUNCHER.get()
        );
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

                    @Override
                    public BakedModel applyTransform(ItemDisplayContext context, PoseStack poseStack, boolean applyLeftHandTransform) {
                        super.applyTransform(context, poseStack, applyLeftHandTransform);
                        return this;
                    }
                });
            }
        }
    }

    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        IClientItemExtensions launcherExt = new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return LauncherItemRenderer.getInstance();
            }

            @Override
            public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack itemStack) {
                if (hand == InteractionHand.MAIN_HAND) {
                    if (LauncherItem.getLoadedBeybladeId(itemStack) != null) {
                        if (entity.isUsingItem() && entity.getUsedItemHand() == hand) {
                            // Actively pulling back the string/ripcord on "3... 2... 1... LET IT RIP!"
                            return HumanoidModel.ArmPose.BOW_AND_ARROW;
                        }
                        // Locked in a two-handed ready anime launching stance visible in 3rd person & to opponents!
                        return HumanoidModel.ArmPose.CROSSBOW_HOLD;
                    }
                    if (PlayerLaunchAnimator.isInReleaseWhip(entity)) {
                        // Hold the extended launching arm pose cleanly through the post-release follow-through whip!
                        return HumanoidModel.ArmPose.CROSSBOW_HOLD;
                    }
                }
                return HumanoidModel.ArmPose.ITEM;
            }
        };
        for (DeferredItem<LauncherItem> holder : allLaunchers()) {
            event.registerItem(launcherExt, holder.get());
        }

        IClientItemExtensions beybladeExt = new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return LauncherItemRenderer.getInstance();
            }
        };
        for (var beyHolder : ModItems.BEYBLADES.values()) {
            event.registerItem(beybladeExt, beyHolder.get());
        }
        event.registerItem(beybladeExt, ModItems.BEYBLADE_HEAD.get());
        event.registerItem(beybladeExt, ModItems.BEYBLADE_BODY.get());
        event.registerItem(beybladeExt, ModItems.BEYBLADE_DRIVER.get());
    }

    private ClientSetup() {}
}
