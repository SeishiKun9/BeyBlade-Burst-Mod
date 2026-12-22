package com.beybladeburst.mod.client;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.entity.BladerNpcEntity;
import com.beybladeburst.mod.item.LauncherItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renders Arena Blader NPCs as vibrant Minecraft-styled Bladers holding their 3D Launcher + loaded Beyblade.
 */
public class BladerNpcRenderer extends HumanoidMobRenderer<BladerNpcEntity, PlayerModel<BladerNpcEntity>> {
    private static final ResourceLocation[] SKINS = {
            ResourceLocation.fromNamespaceAndPath(BeybladeBurstMod.MOD_ID, "textures/entity/blader_npc_0.png"),
            ResourceLocation.fromNamespaceAndPath(BeybladeBurstMod.MOD_ID, "textures/entity/blader_npc_1.png"),
            ResourceLocation.fromNamespaceAndPath(BeybladeBurstMod.MOD_ID, "textures/entity/blader_npc_2.png"),
            ResourceLocation.fromNamespaceAndPath(BeybladeBurstMod.MOD_ID, "textures/entity/blader_npc_3.png")
    };

    public BladerNpcRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
    }

    @Override
    public void render(BladerNpcEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        boolean readyToLaunch = LauncherItem.getLoadedBeybladeId(entity.getMainHandItem()) != null;
        this.model.rightArmPose = readyToLaunch ? HumanoidModel.ArmPose.CROSSBOW_HOLD : HumanoidModel.ArmPose.ITEM;
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(BladerNpcEntity entity) {
        return SKINS[entity.getVariant()];
    }
}
