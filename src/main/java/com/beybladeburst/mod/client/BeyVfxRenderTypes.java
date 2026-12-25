package com.beybladeburst.mod.client;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/**
 * Custom additive-blended, bilinearly-filtered, self-illuminated (fullbright) textured RenderTypes
 * for anime-grade Beyblade VFX: scrolling energy ribbons, feathered shockwaves, camera-facing starflashes,
 * hexagonal shield forcefields, and rising Resonance spirit pillars.
 */
public final class BeyVfxRenderTypes extends RenderType {
    public static final ResourceLocation TEX_ENERGY_RIBBON =
            ResourceLocation.fromNamespaceAndPath(BeybladeBurstMod.MOD_ID, "textures/vfx/energy_ribbon.png");
    public static final ResourceLocation TEX_SHOCKWAVE_RING =
            ResourceLocation.fromNamespaceAndPath(BeybladeBurstMod.MOD_ID, "textures/vfx/shockwave_ring.png");
    public static final ResourceLocation TEX_IMPACT_STARFLASH =
            ResourceLocation.fromNamespaceAndPath(BeybladeBurstMod.MOD_ID, "textures/vfx/impact_starflash.png");
    public static final ResourceLocation TEX_HEX_BARRIER =
            ResourceLocation.fromNamespaceAndPath(BeybladeBurstMod.MOD_ID, "textures/vfx/hex_barrier.png");
    public static final ResourceLocation TEX_AURA_PILLAR =
            ResourceLocation.fromNamespaceAndPath(BeybladeBurstMod.MOD_ID, "textures/vfx/aura_pillar.png");

    public static final RenderType ENERGY_RIBBON = createAdditiveVfx("bey_vfx_energy_ribbon", TEX_ENERGY_RIBBON);
    public static final RenderType SHOCKWAVE_RING = createAdditiveVfx("bey_vfx_shockwave_ring", TEX_SHOCKWAVE_RING);
    public static final RenderType IMPACT_STARFLASH = createAdditiveVfx("bey_vfx_impact_starflash", TEX_IMPACT_STARFLASH);
    public static final RenderType HEX_BARRIER = createAdditiveVfx("bey_vfx_hex_barrier", TEX_HEX_BARRIER);
    public static final RenderType AURA_PILLAR = createAdditiveVfx("bey_vfx_aura_pillar", TEX_AURA_PILLAR);

    private BeyVfxRenderTypes(
            String name,
            VertexFormat format,
            VertexFormat.Mode mode,
            int bufferSize,
            boolean affectsCrumbling,
            boolean sortOnUpload,
            Runnable setupState,
            Runnable clearState
    ) {
        super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setupState, clearState);
    }

    private static RenderType createAdditiveVfx(String name, ResourceLocation texture) {
        RenderType.CompositeState state = RenderType.CompositeState.builder()
                .setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getPositionTexColorShader))
                .setTextureState(new RenderStateShard.TextureStateShard(texture, true, false))
                .setTransparencyState(LIGHTNING_TRANSPARENCY)
                .setCullState(NO_CULL)
                .setWriteMaskState(COLOR_WRITE)
                .setOutputState(TRANSLUCENT_TARGET)
                .createCompositeState(false);
        return RenderType.create(
                name,
                DefaultVertexFormat.POSITION_TEX_COLOR,
                VertexFormat.Mode.QUADS,
                1536,
                false,
                true,
                state
        );
    }
}
