package com.beybladeburst.mod.client;

import com.beybladeburst.mod.block.BeystadiumBlock;
import com.beybladeburst.mod.block.BeystadiumBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * Renders the WBBA Tournament Beystadium at true anime scale (~7.5 blocks across, ~0.88 blocks rim height)
 * centered on the 7x7 multiblock arena with expanded frustum culling bounds.
 */
public class BeystadiumBlockEntityRenderer implements BlockEntityRenderer<BeystadiumBlockEntity> {
    private final BlockRenderDispatcher blockRenderer;

    public BeystadiumBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(
            BeystadiumBlockEntity be,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        BlockState state = be.getBlockState();
        BakedModel model = this.blockRenderer.getBlockModel(state);

        int light = packedLight;
        Level level = be.getLevel();
        if (level != null) {
            int aboveLight = LevelRenderer.getLightColor(level, be.getBlockPos().above());
            int blockLight = Math.max(7, LightTexture.block(aboveLight));
            int skyLight = LightTexture.sky(aboveLight);
            light = LightTexture.pack(blockLight, skyLight);
        }

        poseStack.pushPose();
        poseStack.translate(0.5, 0.0, 0.5);
        poseStack.scale(BeystadiumBlock.VISUAL_SCALE, BeystadiumBlock.VISUAL_SCALE, BeystadiumBlock.VISUAL_SCALE);
        poseStack.translate(-0.5, 0.0, -0.5);

        this.blockRenderer.getModelRenderer().renderModel(
                poseStack.last(),
                bufferSource.getBuffer(RenderType.cutout()),
                state,
                model,
                1.0f, 1.0f, 1.0f,
                light,
                packedOverlay,
                ModelData.EMPTY,
                RenderType.cutout()
        );
        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(BeystadiumBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public AABB getRenderBoundingBox(BeystadiumBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(4.5, 2.0, 4.5);
    }
}
