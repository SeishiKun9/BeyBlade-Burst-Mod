package com.beybladeburst.mod.client;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.entity.BeybladeEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class BeybladeGeoModel extends GeoModel<BeybladeEntity> {
    private static final ResourceLocation SHARED_ANIMATIONS =
            ResourceLocation.fromNamespaceAndPath(BeybladeBurstMod.MOD_ID, "animations/beyblade_attack.animation.json");

    @Override
    public ResourceLocation getModelResource(BeybladeEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(
                BeybladeBurstMod.MOD_ID, "geo/" + animatable.getBeybladeId() + ".geo.json"
        );
    }

    @Override
    public ResourceLocation getTextureResource(BeybladeEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(
                BeybladeBurstMod.MOD_ID, "textures/entity/" + animatable.getBeybladeId() + ".png"
        );
    }

    @Override
    public ResourceLocation getAnimationResource(BeybladeEntity animatable) {
        return SHARED_ANIMATIONS;
    }
}
