package com.beybladeburst.mod.client;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.entity.BeybladeEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;

public class BeybladeGeoModel extends GeoModel<BeybladeEntity> {
    private static final ResourceLocation SHARED_ANIMATIONS =
            ResourceLocation.fromNamespaceAndPath(BeybladeBurstMod.MOD_ID, "animations/beyblade_attack.animation.json");

    @Override
    public ResourceLocation getModelResource(BeybladeEntity animatable, GeoRenderer<BeybladeEntity> renderer) {
        return ResourceLocation.fromNamespaceAndPath(
                BeybladeBurstMod.MOD_ID, "geo/" + animatable.getBeybladeId() + ".geo.json"
        );
    }

    @Override
    public ResourceLocation getTextureResource(BeybladeEntity animatable, GeoRenderer<BeybladeEntity> renderer) {
        return ResourceLocation.fromNamespaceAndPath(
                BeybladeBurstMod.MOD_ID, "textures/entity/" + animatable.getBeybladeId() + ".png"
        );
    }

    @Override
    @SuppressWarnings("removal")
    public ResourceLocation getModelResource(BeybladeEntity animatable) {
        return getModelResource(animatable, null);
    }

    @Override
    @SuppressWarnings("removal")
    public ResourceLocation getTextureResource(BeybladeEntity animatable) {
        return getTextureResource(animatable, null);
    }

    @Override
    public ResourceLocation getAnimationResource(BeybladeEntity animatable) {
        return SHARED_ANIMATIONS;
    }
}
