package com.beybladeburst.mod.client;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/**
 * Crisp, pixel-sharp (blur=false) cel-shaded anime VFX RenderTypes:
 *   - *_CEL uses TRANSLUCENT_TRANSPARENCY (SRC_ALPHA, 1-SRC_ALPHA) so Beyblade colors stay rich, deep,
 *     and razor-sharp instead of washing out into blurry white additive fog.
 *   - *_ADD uses LIGHTNING_TRANSPARENCY (SRC_ALPHA, ONE) ONLY for surgical white-hot impact star cores
 *     and ballistic metal spark needles.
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

    // Crisp cel-shaded alpha-blended types (rich saturated anime color, zero white-wash!)
    public static final RenderType RIBBON_CEL = createVfx("bey_vfx_ribbon_cel", TEX_ENERGY_RIBBON, false);
    public static final RenderType RING_CEL = createVfx("bey_vfx_ring_cel", TEX_SHOCKWAVE_RING, false);
    public static final RenderType STARFLASH_CEL = createVfx("bey_vfx_starflash_cel", TEX_IMPACT_STARFLASH, false);
    public static final RenderType HEX_CEL = createVfx("bey_vfx_hex_cel", TEX_HEX_BARRIER, false);
    public static final RenderType AURA_CEL = createVfx("bey_vfx_aura_cel", TEX_AURA_PILLAR, false);

    // Surgical additive highlight types (sharp white-hot clash flashes & metal sparks!)
    public static final RenderType STARFLASH_ADD = createVfx("bey_vfx_starflash_add", TEX_IMPACT_STARFLASH, true);
    public static final RenderType SPARK_ADD = createVfx("bey_vfx_spark_add", TEX_ENERGY_RIBBON, true);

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

    private static RenderType createVfx(String name, ResourceLocation texture, boolean additive) {
        RenderType.CompositeState state = RenderType.CompositeState.builder()
                .setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getPositionTexColorShader))
                .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                .setTransparencyState(additive ? LIGHTNING_TRANSPARENCY : TRANSLUCENT_TRANSPARENCY)
                .setCullState(NO_CULL)
                .setWriteMaskState(COLOR_WRITE)
                .setOutputState(MAIN_TARGET)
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
