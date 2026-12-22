package com.beybladeburst.mod.client;

import com.beybladeburst.mod.entity.BeybladeEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class BeybladeEntityRenderer extends GeoEntityRenderer<BeybladeEntity> {
    public BeybladeEntityRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new BeybladeGeoModel());
        this.shadowRadius = 0.34f;
    }
}
