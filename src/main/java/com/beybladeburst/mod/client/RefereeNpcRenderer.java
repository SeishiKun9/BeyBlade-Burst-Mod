package com.beybladeburst.mod.client;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.entity.RefereeNpcEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renders the WBBA Arena Referee in classic black-and-white vertical referee stripes with gold whistle lanyard.
 */
public class RefereeNpcRenderer extends HumanoidMobRenderer<RefereeNpcEntity, PlayerModel<RefereeNpcEntity>> {
    private static final ResourceLocation SKIN =
            ResourceLocation.fromNamespaceAndPath(BeybladeBurstMod.MOD_ID, "textures/entity/referee_npc.png");

    public RefereeNpcRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
    }

    @Override
    public ResourceLocation getTextureLocation(RefereeNpcEntity entity) {
        return SKIN;
    }
}
