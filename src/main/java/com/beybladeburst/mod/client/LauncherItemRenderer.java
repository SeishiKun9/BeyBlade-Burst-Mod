package com.beybladeburst.mod.client;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.item.BeybladeItem;
import com.beybladeburst.mod.item.BeybladePartItem;
import com.beybladeburst.mod.item.LauncherItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.util.RenderUtil;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Custom 3D item renderer for all 109 Beyblades, modular 3D parts (Head/Body/Driver), and all 6 Launchers:
 * - Standalone Beyblade items render in full 3D in hand, hotbar, ground, and item frames.
 * - Loaded Launchers render both the 3D Launcher AND the exact loaded 3D Beyblade locked onto the prongs underneath,
 *   leveling the launcher horizontally when the Blader locks into the two-handed third-person launching stance.
 */
public final class LauncherItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static final Map<Item, BakedModel> UNWRAPPED_LAUNCHER_MODELS = new IdentityHashMap<>();
    private static LauncherItemRenderer instance;

    private final Vector4f scratchPos = new Vector4f();
    private final Vector3f scratchNormal = new Vector3f();

    private LauncherItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public static LauncherItemRenderer getInstance() {
        if (instance == null) {
            instance = new LauncherItemRenderer();
        }
        return instance;
    }

    public static void registerUnwrappedModel(Item item, BakedModel model) {
        UNWRAPPED_LAUNCHER_MODELS.put(item, model);
    }

    @Override
    public void renderByItem(
            ItemStack stack,
            ItemDisplayContext displayContext,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay
    ) {
        // Standalone 3D Beyblade item (hand, hotbar GUI, ground, and item frames!)
        if (stack.getItem() instanceof BeybladeItem beyItem) {
            poseStack.pushPose();
            poseStack.translate(0.5f, 0.34f, 0.5f);
            renderGeoBeyblade(beyItem.getSpec().id(), poseStack, buffer, packedLight, packedOverlay, null);
            poseStack.popPose();
            return;
        }

        // Standalone 3D Beyblade Part item (Head = Energy Layer, Body = Forge Disc, Driver = Performance Tip)
        if (stack.getItem() instanceof BeybladePartItem partItem) {
            String beyId = BeybladePartItem.getPartBeyId(stack);
            if (beyId == null) {
                beyId = "victory_valkyrie_boost_variable";
            }
            String boneName = switch (partItem.getKind()) {
                case HEAD -> "top_layer";
                case BODY -> "weight_disc";
                case DRIVER -> "performance_tip";
            };
            float scale = switch (partItem.getKind()) {
                case HEAD -> 1.12f;
                case BODY -> 1.25f;
                case DRIVER -> 1.85f;
            };
            float centerY = switch (partItem.getKind()) {
                case HEAD -> 0.255f;
                case BODY -> 0.160f;
                case DRIVER -> 0.075f;
            };
            poseStack.pushPose();
            poseStack.translate(0.5f, 0.5f, 0.5f);
            poseStack.scale(scale, scale, scale);
            poseStack.translate(0.0f, -centerY, 0.0f);
            renderGeoBeyblade(beyId, poseStack, buffer, packedLight, packedOverlay, boneName);
            poseStack.popPose();
            return;
        }

        String loadedId = LauncherItem.getLoadedBeybladeId(stack);
        boolean sword = stack.getItem() instanceof LauncherItem launcher && launcher.isSwordStyle();
        boolean firstPerson = displayContext == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
                || displayContext == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
        boolean thirdPersonStance = loadedId != null
                && (displayContext == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                || displayContext == ItemDisplayContext.THIRD_PERSON_LEFT_HAND);

        Player localPlayer = Minecraft.getInstance().player;
        int chargeTicks = (firstPerson || thirdPersonStance) ? LauncherItem.getActiveChargeTicks(localPlayer, stack) : 0;

        poseStack.pushPose();
        if (thirdPersonStance) {
            // In CROSSBOW_HOLD / BOW_AND_ARROW launching stance, the arm pitches up -90 deg straight forward.
            // Rotate -90 deg around the actual grip/hilt pivot so the Blader's fist stays locked on the handle
            // while the white BeyLogger nose / Xcalibur blade points straight forward and the 3D Bey hangs straight down!
            float pivX = sword ? 0.50f : 0.906f;
            float pivY = sword ? 0.487f : 0.362f;
            float pivZ = sword ? 1.062f : 0.575f;
            poseStack.translate(pivX, pivY, pivZ);
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0f));
            poseStack.translate(-pivX, -pivY, -pivZ);
        }

        if (firstPerson && chargeTicks > 0) {
            // Smooth anime ripcord/string pull-back recoil + golden PERFECT sweet-spot power tremor!
            float pull = Math.min(1.0f, chargeTicks / 36.0f);
            float jitter = (chargeTicks >= 33 && chargeTicks <= 41)
                    ? (float) Math.sin(chargeTicks * 2.8) * 0.012f
                    : 0.0f;
            poseStack.translate(jitter, -0.02f * pull, 0.14f * pull);
            poseStack.mulPose(Axis.XP.rotationDegrees(-5.0f * pull));
        }

        BakedModel launcherModel = UNWRAPPED_LAUNCHER_MODELS.get(stack.getItem());
        if (launcherModel != null) {
            VertexConsumer vc = ItemRenderer.getFoilBufferDirect(
                    buffer,
                    Sheets.cutoutBlockSheet(),
                    true,
                    false
            );
            Minecraft.getInstance().getItemRenderer().renderModelLists(
                    launcherModel, stack, packedLight, packedOverlay, poseStack, vc
            );
        }

        if (loadedId != null) {
            float prongX = 8.0f / 16.0f;
            float prongY = (sword ? -1.4f : -2.5f) / 16.0f;
            float prongZ = (sword ? 7.0f : 7.2f) / 16.0f;

            poseStack.pushPose();
            poseStack.translate(prongX, prongY, prongZ);
            if (chargeTicks > 0) {
                // Subtle rev-up rotation on the prongs as the Blader pulls the string!
                poseStack.mulPose(Axis.YP.rotationDegrees(chargeTicks * 18.0f));
            }
            poseStack.scale(0.86f, 0.86f, 0.86f);
            renderGeoBeyblade(loadedId, poseStack, buffer, packedLight, packedOverlay, null);
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private void renderGeoBeyblade(
            String beyId,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay,
            String onlyBoneName
    ) {
        ResourceLocation geoLoc = ResourceLocation.fromNamespaceAndPath(
                BeybladeBurstMod.MOD_ID, "geo/" + beyId + ".geo.json"
        );
        BakedGeoModel geoModel = GeckoLibCache.getBakedModels().get(geoLoc);
        if (geoModel == null) {
            return;
        }

        ResourceLocation texLoc = ResourceLocation.fromNamespaceAndPath(
                BeybladeBurstMod.MOD_ID, "textures/entity/" + beyId + ".png"
        );
        VertexConsumer beyConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(texLoc));
        if (onlyBoneName != null) {
            geoModel.getBone(onlyBoneName).ifPresent(
                    bone -> renderStaticGeoBone(poseStack, bone, beyConsumer, packedLight, packedOverlay)
            );
            return;
        }
        for (GeoBone bone : geoModel.topLevelBones()) {
            renderStaticGeoBone(poseStack, bone, beyConsumer, packedLight, packedOverlay);
        }
    }

    private void renderStaticGeoBone(
            PoseStack poseStack,
            GeoBone bone,
            VertexConsumer consumer,
            int packedLight,
            int packedOverlay
    ) {
        // Render directly from static cube geometry so world entity spin/burst animations never distort the item.
        for (GeoCube cube : bone.getCubes()) {
            poseStack.pushPose();
            RenderUtil.translateToPivotPoint(poseStack, cube);
            RenderUtil.rotateMatrixAroundCube(poseStack, cube);
            RenderUtil.translateAwayFromPivotPoint(poseStack, cube);

            PoseStack.Pose last = poseStack.last();
            Matrix4f poseMat = last.pose();
            Matrix3f normalMat = last.normal();

            for (GeoQuad quad : cube.quads()) {
                if (quad == null) {
                    continue;
                }
                scratchNormal.set(quad.normal());
                normalMat.transform(scratchNormal);
                RenderUtil.fixInvertedFlatCube(cube, scratchNormal);

                for (GeoVertex vertex : quad.vertices()) {
                    Vector3f vp = vertex.position();
                    scratchPos.set(vp.x(), vp.y(), vp.z(), 1.0f);
                    poseMat.transform(scratchPos);
                    consumer.addVertex(
                            scratchPos.x(), scratchPos.y(), scratchPos.z(),
                            0xFFFFFFFF,
                            vertex.texU(), vertex.texV(),
                            packedOverlay,
                            packedLight,
                            scratchNormal.x(), scratchNormal.y(), scratchNormal.z()
                    );
                }
            }
            poseStack.popPose();
        }

        for (GeoBone child : bone.getChildBones()) {
            renderStaticGeoBone(poseStack, child, consumer, packedLight, packedOverlay);
        }
    }
}
