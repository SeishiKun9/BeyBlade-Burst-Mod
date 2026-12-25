package com.beybladeburst.mod.client;

import com.beybladeburst.mod.entity.BeybladeEntity;
import com.beybladeburst.mod.network.BeybladeCommandPayload;
import com.beybladeburst.mod.registry.BeybladeCatalog;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * AAA Anime 3D VFX & Procedural Animation Renderer for BeybladeEntity (Zero Minecraft Particles!):
 *   - Custom additive-blended, bilinearly-filtered textured shaders (BeyVfxRenderTypes)
 *   - Catmull-Rom 2x spline-subdivided scrolling-UV energy ribbons with white-hot core + outer bloom
 *   - Camera-facing billboard lens-flare starflashes on Clashes, Parries, Rim Rebounds, Ties & Bursts
 *   - Non-linear easeOutQuart expanding feathered shockwave rings & multi-axis burst waves
 *   - Scrolling hexagonal 3D anime Energy Barrier Dome for Defense Skills & Just Parries
 *   - Scrolling upward Avatar Spirit Pillar & twin helix streams for 100% Resonance Awakening
 *   - Procedural velocity banking tilt & impact squash-and-stretch recoil
 */
public class BeybladeEntityRenderer extends GeoEntityRenderer<BeybladeEntity> {
    public BeybladeEntityRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new BeybladeGeoModel());
        this.shadowRadius = 0.34f;
    }

    @Override
    public void preRender(
            PoseStack poseStack,
            BeybladeEntity entity,
            BakedGeoModel model,
            MultiBufferSource bufferSource,
            VertexConsumer buffer,
            boolean isReRender,
            float partialTick,
            int packedLight,
            int packedOverlay,
            int colour
    ) {
        super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);

        int st = entity.getSpinState();
        if (!entity.isFinishedState() && st != BeybladeEntity.STATE_IDLE) {
            float leanX = entity.getClientLeanX();
            float leanZ = entity.getClientLeanZ();
            if (Math.abs(leanX) > 0.1f || Math.abs(leanZ) > 0.1f) {
                poseStack.mulPose(Axis.XP.rotationDegrees(leanX));
                poseStack.mulPose(Axis.ZP.rotationDegrees(leanZ));
            }
            // Progressive low-stamina gyroscopic tipping wobble as spin drains below 32%!
            if (st == BeybladeEntity.STATE_WOBBLE) {
                float rpm = Mth.clamp(entity.getStamina() / Math.max(1.0f, entity.getMaxStamina()), 0.0f, 0.32f);
                float tip = (1.0f - rpm / 0.32f) * 26.0f;
                float phase = (entity.tickCount + partialTick) * (0.28f + 0.40f * (rpm / 0.32f)) * (entity.isLeftSpin() ? -1.0f : 1.0f);
                poseStack.mulPose(Axis.XP.rotationDegrees(Mth.cos(phase) * tip));
                poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.sin(phase) * tip));
            }
        }

        int vfxType = entity.getVfxEventType();
        int vfxAge = entity.getClientVfxAge();
        if (vfxAge < 5 && (vfxType == BeybladeEntity.VFX_CLASH
                || vfxType == BeybladeEntity.VFX_MEGA_CLASH
                || vfxType == BeybladeEntity.VFX_RIM_REBOUND)) {
            float t = 1.0f - (vfxAge + partialTick) / 5.0f;
            float amp = vfxType == BeybladeEntity.VFX_MEGA_CLASH ? 0.19f : 0.12f;
            float s = Math.max(0.0f, t) * amp;
            poseStack.scale(1.0f + s, 1.0f - s * 0.7f, 1.0f + s);
        }
    }

    @Override
    public void render(
            BeybladeEntity entity,
            float entityYaw,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight
    ) {
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);

        BeybladeCatalog.BeybladeSpec spec = entity.getSpec();
        int primaryRgb = spec.primaryTrailRgb();
        int secondaryRgb = spec.secondaryTrailRgb();
        if (spec.type() == BeybladeCatalog.BeybladeType.BALANCE) {
            secondaryRgb = switch (entity.getBalanceMode()) {
                case ATTACK -> 0xFF4D38;
                case DEFENSE -> 0x3CD2FF;
                case STAMINA -> 0x58FF94;
            };
        }

        float r1 = ((primaryRgb >> 16) & 0xFF) / 255.0f;
        float g1 = ((primaryRgb >> 8) & 0xFF) / 255.0f;
        float b1 = (primaryRgb & 0xFF) / 255.0f;
        float r2 = ((secondaryRgb >> 16) & 0xFF) / 255.0f;
        float g2 = ((secondaryRgb >> 8) & 0xFF) / 255.0f;
        float b2 = (secondaryRgb & 0xFF) / 255.0f;

        float time = entity.tickCount + partialTick;
        float spinDir = entity.isLeftSpin() ? -1.0f : 1.0f;
        int state = entity.getSpinState();
        float maxSta = Math.max(1.0f, entity.getMaxStamina());
        float spinRatio = Mth.clamp(entity.getStamina() / maxSta, 0.0f, 1.0f);
        int activeCmd = entity.getActiveCommand();
        int timing = entity.getTimingState();
        boolean awakened = entity.isAwakenedActive();

        poseStack.pushPose();
        Matrix4f mat = poseStack.last().pose();
        Quaternionf camRot = this.entityRenderDispatcher.cameraOrientation();

        // 1. Catmull-Rom Spline-Subdivided Scrolling-UV 3D Energy Ribbon Trail (fades out as low stamina loses spin; streaks during Ring-Out flight!)
        double curX = Mth.lerp(partialTick, entity.xo, entity.getX());
        double curY = Mth.lerp(partialTick, entity.yo, entity.getY());
        double curZ = Mth.lerp(partialTick, entity.zo, entity.getZ());
        boolean ringOutAir = state == BeybladeEntity.STATE_RINGOUT && !entity.onGround();
        if (entity.getClientTrailCount() >= 2 && (ringOutAir || (!entity.isFinishedState() && (spinRatio > 0.12f || activeCmd != 0)))) {
            boolean boostRibbon = activeCmd == BeybladeCommandPayload.CMD_ATTACK || awakened || ringOutAir;
            boolean evadeRibbon = activeCmd == BeybladeCommandPayload.CMD_EVADE;
            float lowFade = ringOutAir ? 1.0f : Mth.clamp(spinRatio / 0.32f, 0.15f, 1.0f);
            float baseWidth = (boostRibbon ? 0.30f : (evadeRibbon ? 0.22f : 0.14f + 0.09f * spinRatio)) * (activeCmd != 0 || ringOutAir ? 1.0f : lowFade);
            float alphaScale = (boostRibbon ? 0.92f : (evadeRibbon ? 0.78f : 0.56f * spinRatio)) * (activeCmd != 0 || ringOutAir ? 1.0f : lowFade);
            float rr1 = ringOutAir ? 1.0f : (evadeRibbon ? 0.35f : (awakened ? 1.0f : r1));
            float gg1 = ringOutAir ? 0.36f : (evadeRibbon ? 1.0f : (awakened ? 0.86f : g1));
            float bb1 = ringOutAir ? 0.22f : (evadeRibbon ? 0.60f : (awakened ? 0.28f : b1));
            renderScrollingSplineRibbon(mat, bufferSource.getBuffer(BeyVfxRenderTypes.ENERGY_RIBBON),
                    entity, curX, curY, curZ, time, rr1, gg1, bb1, r2, g2, b2, baseWidth, alphaScale);
        }

        // 2. Feathered Spinning 3D Velocity Aura Disc & Scrolling Anime Energy Blades (fades naturally as spin dies!)
        if ((state == BeybladeEntity.STATE_SPIN || state == BeybladeEntity.STATE_LAUNCH || state == BeybladeEntity.STATE_RECOIL || activeCmd != 0) && !entity.isFinishedState()) {
            float discAlpha = activeCmd != 0 ? 0.68f : (0.12f + 0.44f * spinRatio * spinRatio);
            if (discAlpha > 0.06f) {
                renderSpinAuraDisc(mat, bufferSource, time, spinDir, spinRatio, activeCmd != 0, awakened, r1, g1, b1, r2, g2, b2, discAlpha);
            }
        }

        // 3. Textured 3D Skill Geometry Overlays (Attack Slash/Dragon Vortex/Lightning, Hexagonal Shield Dome, Evade Wake)
        if (!entity.isFinishedState()) {
            if (activeCmd == BeybladeCommandPayload.CMD_ATTACK) {
                BeybladeCatalog.BeybladeSkill sk = spec.getAttackSkill(Math.max(0, entity.getActiveSkillIndex()));
                BeybladeCatalog.SkillStyle style = sk != null ? sk.style() : BeybladeCatalog.SkillStyle.RUSH_LAUNCH;
                renderAttackSkill3D(mat, bufferSource, time, spinDir, style, awakened, r1, g1, b1, r2, g2, b2);
            } else if (activeCmd == BeybladeCommandPayload.CMD_DEFEND) {
                boolean justGuard = timing == BeybladeEntity.TIMING_JUST_GUARD;
                renderHexDefenseDome3D(poseStack, bufferSource, camRot, time, spinDir, justGuard, r1, g1, b1, r2, g2, b2);
            } else if (activeCmd == BeybladeCommandPayload.CMD_EVADE) {
                renderShockwaveDisc(mat, bufferSource.getBuffer(BeyVfxRenderTypes.SHOCKWAVE_RING),
                        0.18f, 0.72f, time * 0.35f, 0.38f, 1.0f, 0.68f, 0.65f);
            }

            // 4. Real-Time Timing & Status 3D Effects
            if (timing == BeybladeEntity.TIMING_WINDUP) {
                float pulse = 0.5f + 0.5f * Mth.sin(time * 1.4f);
                float rad = 0.92f - pulse * 0.40f;
                renderShockwaveDisc(mat, bufferSource.getBuffer(BeyVfxRenderTypes.SHOCKWAVE_RING),
                        0.20f, rad, time * 0.5f, 1.0f, 0.90f, 0.28f, 0.85f);
                renderBillboardFlash(poseStack, bufferSource.getBuffer(BeyVfxRenderTypes.IMPACT_STARFLASH),
                        camRot, 0.24f, 0.52f + pulse * 0.22f, time * 0.45f, 1.0f, 0.92f, 0.35f, 0.75f);
            } else if (timing == BeybladeEntity.TIMING_STAGGER) {
                renderTiltedShockwaveDisc(mat, bufferSource.getBuffer(BeyVfxRenderTypes.SHOCKWAVE_RING),
                        0.46f, 0.48f, 18.0f, time * 0.35f, 1.0f, 0.62f, 0.18f, 0.72f);
            }

            if (entity.isCenterKing()) {
                VertexConsumer ringVc = bufferSource.getBuffer(BeyVfxRenderTypes.SHOCKWAVE_RING);
                renderShockwaveDisc(mat, ringVc, 0.05f, 0.64f, time * 0.12f, 1.0f, 0.84f, 0.20f, 0.72f);
                renderShockwaveDisc(mat, ringVc, 0.06f, 0.50f, -time * 0.18f, 1.0f, 0.96f, 0.68f, 0.42f);
            }

            if (entity.getResonance() >= 100.0f || awakened) {
                renderResonancePillar3D(mat, bufferSource, time, spinDir, awakened, r1, g1, b1, r2, g2, b2);
            }

            float hpRatio = entity.getBeyHealth() / Math.max(1.0f, entity.getBeyMaxHealth());
            if (hpRatio <= 0.32f) {
                float blink = 0.45f + 0.55f * Mth.sin(time * 0.9f);
                renderTexturedLightningArcs(mat, bufferSource.getBuffer(BeyVfxRenderTypes.ENERGY_RIBBON),
                        time, 3, 0.42f, 0.20f, 1.0f, 0.22f, 0.14f, 0.85f * blink);
            }
        }

        // 5. Non-Linear easeOutQuart Textured Shockwaves + Camera-Facing Billboard Hit-Flashes + Burst Dome!
        renderImpactEvent3D(poseStack, bufferSource, camRot, entity, partialTick, time, r1, g1, b1, r2, g2, b2);

        poseStack.popPose();
    }

    private static float easeOutQuart(float t) {
        float inv = 1.0f - Mth.clamp(t, 0.0f, 1.0f);
        return 1.0f - inv * inv * inv * inv;
    }

    /**
     * Smooth 2x Catmull-Rom subdivided scrolling-UV 3D energy ribbon with outer glow + white-hot inner core.
     */
    private void renderScrollingSplineRibbon(
            Matrix4f mat,
            VertexConsumer vc,
            BeybladeEntity entity,
            double curX,
            double curY,
            double curZ,
            float time,
            float r1, float g1, float b1,
            float r2, float g2, float b2,
            float baseWidth,
            float maxAlpha
    ) {
        int rawCount = entity.getClientTrailCount();
        float[] rx = new float[rawCount];
        float[] ry = new float[rawCount];
        float[] rz = new float[rawCount];
        rx[0] = 0.0f;
        ry[0] = 0.17f;
        rz[0] = 0.0f;
        for (int i = 1; i < rawCount; i++) {
            Vec3 pt = entity.getClientTrailPoint(i);
            rx[i] = (float) (pt.x - curX);
            ry[i] = (float) (pt.y - curY);
            rz[i] = (float) (pt.z - curZ);
        }

        // 2x Catmull-Rom spline subdivision for silky anime curves even during sharp zig-zag dashes!
        int count = rawCount * 2 - 1;
        float[] px = new float[count];
        float[] py = new float[count];
        float[] pz = new float[count];
        for (int i = 0; i < rawCount; i++) {
            px[i * 2] = rx[i];
            py[i * 2] = ry[i];
            pz[i * 2] = rz[i];
            if (i < rawCount - 1) {
                int i0 = Math.max(0, i - 1);
                int i3 = Math.min(rawCount - 1, i + 2);
                px[i * 2 + 1] = catmullMid(rx[i0], rx[i], rx[i + 1], rx[i3]);
                py[i * 2 + 1] = catmullMid(ry[i0], ry[i], ry[i + 1], ry[i3]);
                pz[i * 2 + 1] = catmullMid(rz[i0], rz[i], rz[i + 1], rz[i3]);
            }
        }

        float scrollU = -time * 0.24f;
        float uAcc = 0.0f;
        // White-hot core tint: push secondary color 60% toward pure white for anime HDR bloom contrast!
        float cr = Mth.lerp(0.60f, r2, 1.0f);
        float cg = Mth.lerp(0.60f, g2, 1.0f);
        float cb = Mth.lerp(0.60f, b2, 1.0f);

        for (int i = 0; i < count - 1; i++) {
            float f0 = 1.0f - (float) i / (count - 1);
            float f1 = 1.0f - (float) (i + 1) / (count - 1);

            float dx = px[i] - px[i + 1];
            float dz = pz[i] - pz[i + 1];
            float len = Mth.sqrt(dx * dx + dz * dz);
            if (len < 0.002f) {
                continue;
            }
            float sx = -dz / len;
            float sz = dx / len;

            float u0 = scrollU + uAcc * 1.35f;
            uAcc += len;
            float u1 = scrollU + uAcc * 1.35f;

            float w0 = baseWidth * (0.25f + 0.75f * f0);
            float w1 = baseWidth * (0.25f + 0.75f * f1);
            float a0 = maxAlpha * f0 * f0;
            float a1 = maxAlpha * f1 * f1;

            // Pass 1: Wide outer glowing horizontal plasma ribbon (scrolling energy_ribbon.png!)
            emitTexQuad(mat, vc,
                    px[i] - sx * w0, py[i], pz[i] - sz * w0, u0, 0.0f, r1, g1, b1, a0,
                    px[i] + sx * w0, py[i], pz[i] + sz * w0, u0, 1.0f, r1, g1, b1, a0,
                    px[i + 1] + sx * w1, py[i + 1], pz[i + 1] + sz * w1, u1, 1.0f, r1, g1, b1, a1,
                    px[i + 1] - sx * w1, py[i + 1], pz[i + 1] - sz * w1, u1, 0.0f, r1, g1, b1, a1);

            // Pass 2: Volumetric vertical crossed plasma ribbon (vivid from side/low angles!)
            float h0 = w0 * 0.85f;
            float h1 = w1 * 0.85f;
            emitTexQuad(mat, vc,
                    px[i], py[i] - h0 * 0.35f, pz[i], u0, 0.0f, r1, g1, b1, a0 * 0.80f,
                    px[i], py[i] + h0, pz[i], u0, 1.0f, r2, g2, b2, a0 * 0.85f,
                    px[i + 1], py[i + 1] + h1, pz[i + 1], u1, 1.0f, r2, g2, b2, a1 * 0.85f,
                    px[i + 1], py[i + 1] - h1 * 0.35f, pz[i + 1], u1, 0.0f, r1, g1, b1, a1 * 0.80f);

            // Pass 3: Razor-bright white-hot additive inner core!
            float cw0 = w0 * 0.42f;
            float cw1 = w1 * 0.42f;
            emitTexQuad(mat, vc,
                    px[i] - sx * cw0, py[i] + 0.01f, pz[i] - sz * cw0, u0 * 1.4f, 0.0f, cr, cg, cb, a0 * 0.95f,
                    px[i] + sx * cw0, py[i] + 0.01f, pz[i] + sz * cw0, u0 * 1.4f, 1.0f, cr, cg, cb, a0 * 0.95f,
                    px[i + 1] + sx * cw1, py[i + 1] + 0.01f, pz[i + 1] + sz * cw1, u1 * 1.4f, 1.0f, cr, cg, cb, a1 * 0.95f,
                    px[i + 1] - sx * cw1, py[i + 1] + 0.01f, pz[i + 1] - sz * cw1, u1 * 1.4f, 0.0f, cr, cg, cb, a1 * 0.95f);
        }
    }

    private static float catmullMid(float p0, float p1, float p2, float p3) {
        return 0.5625f * (p1 + p2) - 0.0625f * (p0 + p3);
    }

    private void renderSpinAuraDisc(
            Matrix4f mat,
            MultiBufferSource bufferSource,
            float time,
            float spinDir,
            float spinRatio,
            boolean skillActive,
            boolean awakened,
            float r1, float g1, float b1,
            float r2, float g2, float b2,
            float alpha
    ) {
        float outerR = skillActive ? 0.70f : 0.50f + 0.10f * spinRatio;
        float spinPhase = time * spinDir;
        VertexConsumer ringVc = bufferSource.getBuffer(BeyVfxRenderTypes.SHOCKWAVE_RING);
        renderShockwaveDisc(mat, ringVc, 0.19f, outerR, spinPhase * 0.55f,
                awakened ? 1.0f : r1, awakened ? 0.86f : g1, awakened ? 0.25f : b1, alpha * 0.72f);

        // 3 sweeping textured anime slash arcs orbiting the Energy Layer!
        VertexConsumer ribVc = bufferSource.getBuffer(BeyVfxRenderTypes.ENERGY_RIBBON);
        int blades = 3;
        float arcSpan = 1.05f;
        int segs = 6;
        float uScroll = -time * 0.30f;
        for (int b = 0; b < blades; b++) {
            float baseAng = spinPhase * 0.75f + b * ((float) Math.PI * 2.0f / blades);
            for (int s = 0; s < segs; s++) {
                float f0 = (float) s / segs;
                float f1 = (float) (s + 1) / segs;
                float a0 = baseAng + f0 * arcSpan;
                float a1 = baseAng + f1 * arcSpan;
                float radIn = outerR * 0.68f;
                float radOut0 = outerR * (0.95f + 0.24f * Mth.sin(f0 * (float) Math.PI));
                float radOut1 = outerR * (0.95f + 0.24f * Mth.sin(f1 * (float) Math.PI));
                float al0 = alpha * Mth.sin(f0 * (float) Math.PI);
                float al1 = alpha * Mth.sin(f1 * (float) Math.PI);
                emitTexQuad(mat, ribVc,
                        Mth.cos(a0) * radIn, 0.20f, Mth.sin(a0) * radIn, uScroll + f0, 0.0f, r2, g2, b2, al0,
                        Mth.cos(a0) * radOut0, 0.23f, Mth.sin(a0) * radOut0, uScroll + f0, 1.0f, r1, g1, b1, al0 * 0.85f,
                        Mth.cos(a1) * radOut1, 0.23f, Mth.sin(a1) * radOut1, uScroll + f1, 1.0f, r1, g1, b1, al1 * 0.85f,
                        Mth.cos(a1) * radIn, 0.20f, Mth.sin(a1) * radIn, uScroll + f1, 0.0f, r2, g2, b2, al1);
            }
        }
    }

    private void renderAttackSkill3D(
            Matrix4f mat,
            MultiBufferSource bufferSource,
            float time,
            float spinDir,
            BeybladeCatalog.SkillStyle style,
            boolean awakened,
            float r1, float g1, float b1,
            float r2, float g2, float b2
    ) {
        if (style == BeybladeCatalog.SkillStyle.DRAGON_SPIRAL) {
            renderTexturedHelixRibbons(mat, bufferSource.getBuffer(BeyVfxRenderTypes.ENERGY_RIBBON),
                    time, spinDir, 0.48f, 1.48f, 0.16f, r1, g1, b1, r2, g2, b2, 0.88f);
            renderScrollingPillarCylinder(mat, bufferSource.getBuffer(BeyVfxRenderTypes.AURA_PILLAR),
                    time, spinDir, 0.30f, 0.56f, 1.35f, r1, g1, b1, 0.52f);
        } else if (style == BeybladeCatalog.SkillStyle.SABER_CHARGE || style == BeybladeCatalog.SkillStyle.SCYTHE_REAP) {
            VertexConsumer ringVc = bufferSource.getBuffer(BeyVfxRenderTypes.SHOCKWAVE_RING);
            renderTiltedShockwaveDisc(mat, ringVc, 0.24f, 1.05f, 15.0f, time * 0.65f * spinDir, r1, g1, b1, 0.85f);
            renderTiltedShockwaveDisc(mat, ringVc, 0.26f, 0.82f, -15.0f, -time * 0.75f * spinDir, 1.0f, 0.95f, 0.85f, 0.68f);
        } else if (style == BeybladeCatalog.SkillStyle.FLASH_WHIP || style == BeybladeCatalog.SkillStyle.METEOR_ORBIT) {
            renderTexturedLightningArcs(mat, bufferSource.getBuffer(BeyVfxRenderTypes.ENERGY_RIBBON),
                    time * 1.4f, 5, 0.68f, 0.24f, r2, g2, b2, 0.92f);
            renderTiltedShockwaveDisc(mat, bufferSource.getBuffer(BeyVfxRenderTypes.SHOCKWAVE_RING),
                    0.22f, 0.82f, -12.0f, time * 0.8f * spinDir, r1, g1, b1, 0.72f);
        } else if (style == BeybladeCatalog.SkillStyle.SPIN_STEAL) {
            float cycle = (time * 0.13f) % 1.0f;
            float rOuter = 1.18f - easeOutQuart(cycle) * 0.82f;
            renderShockwaveDisc(mat, bufferSource.getBuffer(BeyVfxRenderTypes.SHOCKWAVE_RING),
                    0.20f, rOuter, time * 0.4f * spinDir, 0.38f, 1.0f, 0.68f, (1.0f - cycle) * 0.88f);
            renderTexturedHelixRibbons(mat, bufferSource.getBuffer(BeyVfxRenderTypes.ENERGY_RIBBON),
                    -time, spinDir, 0.54f, 0.92f, 0.12f, 0.35f, 1.0f, 0.65f, r2, g2, b2, 0.68f);
        } else {
            VertexConsumer ringVc = bufferSource.getBuffer(BeyVfxRenderTypes.SHOCKWAVE_RING);
            renderTiltedShockwaveDisc(mat, ringVc, 0.22f, 0.92f, 16.0f, time * 0.7f * spinDir,
                    awakened ? 1.0f : r1, awakened ? 0.88f : g1, awakened ? 0.24f : b1, 0.82f);
            renderShockwaveDisc(mat, ringVc, 0.14f, 0.76f, -time * 0.55f, r2, g2, b2, 0.62f);
        }
    }

    /**
     * Glowing 3D Hexagonal Forcefield Dome with scrolling UV hex grid + Just-Parry billboard starflash!
     */
    private void renderHexDefenseDome3D(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Quaternionf camRot,
            float time,
            float spinDir,
            boolean justGuard,
            float r1, float g1, float b1,
            float r2, float g2, float b2
    ) {
        Matrix4f mat = poseStack.last().pose();
        VertexConsumer hexVc = bufferSource.getBuffer(BeyVfxRenderTypes.HEX_BARRIER);
        float dr = justGuard ? 0.62f : r1 * 0.45f + 0.18f;
        float dg = justGuard ? 1.0f : g1 * 0.45f + 0.45f;
        float db = justGuard ? 1.0f : b1 * 0.45f + 0.52f;
        float radius = justGuard ? 0.78f : 0.66f;
        float alpha = justGuard ? 0.82f : 0.56f;

        int sides = 12;
        int bands = 4;
        float rot = time * 0.14f * spinDir;
        float vScroll = -time * 0.045f;
        for (int b = 0; b < bands; b++) {
            float phi0 = (float) (b * (Math.PI * 0.5) / bands);
            float phi1 = (float) ((b + 1) * (Math.PI * 0.5) / bands);
            float y0 = 0.05f + Mth.sin(phi0) * radius;
            float y1 = 0.05f + Mth.sin(phi1) * radius;
            float rad0 = Mth.cos(phi0) * radius;
            float rad1 = Mth.cos(phi1) * radius;
            float a0 = alpha * (1.0f - b * 0.16f);
            float a1 = alpha * (1.0f - (b + 1) * 0.16f);
            float v0 = vScroll + (float) b / bands;
            float v1 = vScroll + (float) (b + 1) / bands;
            for (int s = 0; s < sides; s++) {
                float th0 = rot + s * ((float) Math.PI * 2.0f / sides);
                float th1 = rot + (s + 1) * ((float) Math.PI * 2.0f / sides);
                float u0 = (float) s * 2.0f / sides;
                float u1 = (float) (s + 1) * 2.0f / sides;
                emitTexQuad(mat, hexVc,
                        Mth.cos(th0) * rad0, y0, Mth.sin(th0) * rad0, u0, v0, dr, dg, db, a0,
                        Mth.cos(th1) * rad0, y0, Mth.sin(th1) * rad0, u1, v0, dr, dg, db, a0,
                        Mth.cos(th1) * rad1, y1, Mth.sin(th1) * rad1, u1, v1, r2, g2, b2, a1,
                        Mth.cos(th0) * rad1, y1, Mth.sin(th0) * rad1, u0, v1, r2, g2, b2, a1);
            }
        }
        renderShockwaveDisc(mat, bufferSource.getBuffer(BeyVfxRenderTypes.SHOCKWAVE_RING),
                0.15f, radius * 1.15f, -rot * 2.0f, dr, dg, db, justGuard ? 0.92f : 0.65f);
        if (justGuard) {
            renderBillboardFlash(poseStack, bufferSource.getBuffer(BeyVfxRenderTypes.IMPACT_STARFLASH),
                    camRot, 0.30f, 1.35f, time * 0.4f, 0.68f, 1.0f, 1.0f, 0.92f);
        }
    }

    /**
     * Scrolling upward 3D Avatar Spirit Beam + twin textured plasma helixes for 100% Resonance Awakening!
     */
    private void renderResonancePillar3D(
            Matrix4f mat,
            MultiBufferSource bufferSource,
            float time,
            float spinDir,
            boolean awakened,
            float r1, float g1, float b1,
            float r2, float g2, float b2
    ) {
        float height = awakened ? 2.65f : 1.90f;
        float pulse = 0.78f + 0.22f * Mth.sin(time * 0.55f);
        float alpha = (awakened ? 0.72f : 0.48f) * pulse;

        VertexConsumer pilVc = bufferSource.getBuffer(BeyVfxRenderTypes.AURA_PILLAR);
        // Inner blazing golden-white core column + outer signature-color spirit aura veil!
        renderScrollingPillarCylinder(mat, pilVc, time * 1.35f, spinDir, 0.14f, 0.24f, height, 1.0f, 0.92f, 0.45f, alpha);
        renderScrollingPillarCylinder(mat, pilVc, time * 0.95f, -spinDir, 0.30f, 0.52f, height * 0.92f, r1, g1, b1, alpha * 0.72f);

        renderTexturedHelixRibbons(mat, bufferSource.getBuffer(BeyVfxRenderTypes.ENERGY_RIBBON),
                time, spinDir, 0.44f, height * 0.90f, 0.14f, r1, g1, b1, 1.0f, 0.92f, 0.40f, alpha * 1.25f);
    }

    private void renderScrollingPillarCylinder(
            Matrix4f mat,
            VertexConsumer vc,
            float time,
            float spinDir,
            float botRad,
            float topRad,
            float height,
            float r, float g, float b,
            float alpha
    ) {
        int sides = 10;
        float rot = time * 0.16f * spinDir;
        float vScroll = time * 0.14f;
        for (int s = 0; s < sides; s++) {
            float a0 = rot + s * ((float) Math.PI * 2.0f / sides);
            float a1 = rot + (s + 1) * ((float) Math.PI * 2.0f / sides);
            float u0 = (float) s * 2.0f / sides;
            float u1 = (float) (s + 1) * 2.0f / sides;
            emitTexQuad(mat, vc,
                    Mth.cos(a0) * botRad, 0.14f, Mth.sin(a0) * botRad, u0, vScroll, r, g, b, alpha,
                    Mth.cos(a1) * botRad, 0.14f, Mth.sin(a1) * botRad, u1, vScroll, r, g, b, alpha,
                    Mth.cos(a1) * topRad, 0.14f + height, Mth.sin(a1) * topRad, u1, vScroll + 1.5f, r, g, b, 0.0f,
                    Mth.cos(a0) * topRad, 0.14f + height, Mth.sin(a0) * topRad, u0, vScroll + 1.5f, r, g, b, 0.0f);
        }
    }

    /**
     * Non-linear easeOutQuart expanding shockwave rings + Camera-Facing Billboard Impact Star-Flashes!
     */
    private void renderImpactEvent3D(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Quaternionf camRot,
            BeybladeEntity entity,
            float partialTick,
            float time,
            float r1, float g1, float b1,
            float r2, float g2, float b2
    ) {
        Matrix4f mat = poseStack.last().pose();
        int vfxType = entity.getVfxEventType();
        float age = entity.getClientVfxAge() + partialTick;

        if (entity.getSpinState() == BeybladeEntity.STATE_BURST || vfxType == BeybladeEntity.VFX_BURST) {
            float bAge = entity.getClientBurstAge() + partialTick;
            if (bAge < 24.0f) {
                float t = Mth.clamp(bAge / 24.0f, 0.0f, 1.0f);
                float ease = easeOutQuart(t);
                float fade = (1.0f - t) * (1.0f - t);
                VertexConsumer ringVc = bufferSource.getBuffer(BeyVfxRenderTypes.SHOCKWAVE_RING);
                float rWave = 0.35f + ease * 2.35f;
                renderShockwaveDisc(mat, ringVc, 0.22f, rWave, time * 0.25f, 1.0f, 0.78f, 0.24f, fade * 0.95f);
                renderTiltedShockwaveDisc(mat, ringVc, 0.28f, rWave * 0.82f, 34.0f, time * 0.35f, r1, g1, b1, fade * 0.90f);
                renderTiltedShockwaveDisc(mat, ringVc, 0.28f, rWave * 0.76f, -34.0f, -time * 0.35f, 1.0f, 0.38f, 0.18f, fade * 0.85f);
                renderScrollingPillarCylinder(mat, bufferSource.getBuffer(BeyVfxRenderTypes.AURA_PILLAR),
                        time * 1.8f, 1.0f, 0.22f + ease * 0.35f, 0.45f + ease * 0.75f, 1.4f + ease * 1.5f,
                        1.0f, 0.82f, 0.30f, fade * 0.75f);
                if (bAge < 12.0f) {
                    float ft = bAge / 12.0f;
                    float fFade = (1.0f - ft) * (1.0f - ft);
                    VertexConsumer flashVc = bufferSource.getBuffer(BeyVfxRenderTypes.IMPACT_STARFLASH);
                    renderBillboardFlash(poseStack, flashVc, camRot, 0.34f, 1.15f + easeOutQuart(ft) * 1.85f, bAge * 0.18f, 1.0f, 0.82f, 0.28f, fFade);
                    renderBillboardFlash(poseStack, flashVc, camRot, 0.34f, 0.75f + easeOutQuart(ft) * 1.10f, -bAge * 0.24f, 1.0f, 1.0f, 1.0f, fFade);
                }
            }
            return;
        }

        if (vfxType == BeybladeEntity.VFX_NONE || age > 16.0f) {
            return;
        }

        if (vfxType == BeybladeEntity.VFX_LAUNCH && age < 13.0f) {
            float t = age / 13.0f;
            float ease = easeOutQuart(t);
            float fade = 1.0f - t;
            VertexConsumer ringVc = bufferSource.getBuffer(BeyVfxRenderTypes.SHOCKWAVE_RING);
            renderShockwaveDisc(mat, ringVc, 0.12f, 0.30f + ease * 1.25f, time * 0.3f, r1, g1, b1, fade * 0.88f);
            renderShockwaveDisc(mat, ringVc, 0.16f, 0.22f + ease * 0.90f, -time * 0.3f, 1.0f, 0.98f, 0.88f, fade * 0.72f);
            if (age < 6.0f) {
                renderBillboardFlash(poseStack, bufferSource.getBuffer(BeyVfxRenderTypes.IMPACT_STARFLASH),
                        camRot, 0.22f, 0.95f * (1.0f - age / 6.0f), age * 0.2f, r2, g2, b2, 1.0f - age / 6.0f);
            }
        } else if (vfxType == BeybladeEntity.VFX_CLASH && age < 10.0f) {
            float t = age / 10.0f;
            float ease = easeOutQuart(t);
            float fade = 1.0f - t;
            renderShockwaveDisc(mat, bufferSource.getBuffer(BeyVfxRenderTypes.SHOCKWAVE_RING),
                    0.22f, 0.24f + ease * 1.12f, time * 0.4f, 1.0f, 0.92f, 0.55f, fade * 0.88f);
            if (age < 5.0f) {
                float ft = age / 5.0f;
                renderBillboardFlash(poseStack, bufferSource.getBuffer(BeyVfxRenderTypes.IMPACT_STARFLASH),
                        camRot, 0.26f, 0.65f + easeOutQuart(ft) * 0.75f, age * 0.3f, 1.0f, 0.96f, 0.72f, (1.0f - ft) * 0.95f);
            }
        } else if (vfxType == BeybladeEntity.VFX_MEGA_CLASH && age < 14.0f) {
            float t = age / 14.0f;
            float ease = easeOutQuart(t);
            float fade = 1.0f - t;
            VertexConsumer ringVc = bufferSource.getBuffer(BeyVfxRenderTypes.SHOCKWAVE_RING);
            renderShockwaveDisc(mat, ringVc, 0.24f, 0.28f + ease * 1.85f, time * 0.3f, r1, g1, b1, fade * 0.96f);
            renderTiltedShockwaveDisc(mat, ringVc, 0.26f, 0.24f + ease * 1.48f, 28.0f, time * 0.4f, 1.0f, 0.92f, 0.38f, fade * 0.90f);
            if (age < 7.0f) {
                float ft = age / 7.0f;
                float ff = (1.0f - ft) * (1.0f - ft);
                VertexConsumer flashVc = bufferSource.getBuffer(BeyVfxRenderTypes.IMPACT_STARFLASH);
                renderBillboardFlash(poseStack, flashVc, camRot, 0.28f, 0.95f + easeOutQuart(ft) * 1.35f, age * 0.25f, r1, g1, b1, ff);
                renderBillboardFlash(poseStack, flashVc, camRot, 0.28f, 0.65f + easeOutQuart(ft) * 0.85f, -age * 0.35f, 1.0f, 1.0f, 1.0f, ff);
            }
        } else if (vfxType == BeybladeEntity.VFX_RIM_REBOUND && age < 12.0f) {
            float t = age / 12.0f;
            float ease = easeOutQuart(t);
            float fade = 1.0f - t;
            renderTiltedShockwaveDisc(mat, bufferSource.getBuffer(BeyVfxRenderTypes.SHOCKWAVE_RING),
                    0.24f, 0.26f + ease * 1.45f, 42.0f, time * 0.5f, 1.0f, 0.62f, 0.16f, fade * 0.92f);
            if (age < 6.0f) {
                float ft = age / 6.0f;
                renderBillboardFlash(poseStack, bufferSource.getBuffer(BeyVfxRenderTypes.IMPACT_STARFLASH),
                        camRot, 0.26f, 0.80f + easeOutQuart(ft) * 0.90f, age * 0.35f, 1.0f, 0.85f, 0.30f, 1.0f - ft);
            }
        } else if (vfxType == BeybladeEntity.VFX_SPIN_STEAL && age < 12.0f) {
            float t = age / 12.0f;
            float rad = 1.25f - easeOutQuart(t) * 0.95f;
            renderShockwaveDisc(mat, bufferSource.getBuffer(BeyVfxRenderTypes.SHOCKWAVE_RING),
                    0.22f, rad, time * 0.5f, 0.35f, 1.0f, 0.68f, (1.0f - t) * 0.92f);
        } else if (vfxType == BeybladeEntity.VFX_TIE && age < 16.0f) {
            float t = age / 16.0f;
            float ease = easeOutQuart(t);
            float fade = 1.0f - t;
            VertexConsumer ringVc = bufferSource.getBuffer(BeyVfxRenderTypes.SHOCKWAVE_RING);
            renderShockwaveDisc(mat, ringVc, 0.26f, 0.32f + ease * 2.15f, time * 0.25f, 1.0f, 0.92f, 0.35f, fade * 0.96f);
            renderTiltedShockwaveDisc(mat, ringVc, 0.30f, 0.28f + ease * 1.75f, 38.0f, time * 0.3f, 1.0f, 1.0f, 0.88f, fade * 0.88f);
            if (age < 8.0f) {
                float ft = age / 8.0f;
                renderBillboardFlash(poseStack, bufferSource.getBuffer(BeyVfxRenderTypes.IMPACT_STARFLASH),
                        camRot, 0.32f, 1.10f + easeOutQuart(ft) * 1.45f, age * 0.2f, 1.0f, 0.95f, 0.55f, 1.0f - ft);
            }
        }
    }

    private void renderTexturedHelixRibbons(
            Matrix4f mat,
            VertexConsumer vc,
            float time,
            float spinDir,
            float radius,
            float height,
            float width,
            float r1, float g1, float b1,
            float r2, float g2, float b2,
            float alpha
    ) {
        int segs = 16;
        float phase = time * 0.45f * spinDir;
        float uScroll = -time * 0.22f;
        for (int strand = 0; strand < 2; strand++) {
            float offset = strand * (float) Math.PI;
            float rr = strand == 0 ? r1 : r2;
            float gg = strand == 0 ? g1 : g2;
            float bb = strand == 0 ? b1 : b2;
            for (int i = 0; i < segs; i++) {
                float f0 = (float) i / segs;
                float f1 = (float) (i + 1) / segs;
                float a0 = phase + offset + f0 * 5.6f;
                float a1 = phase + offset + f1 * 5.6f;
                float rad0 = radius * (1.0f - f0 * 0.22f);
                float rad1 = radius * (1.0f - f1 * 0.22f);
                float y0 = 0.14f + f0 * height;
                float y1 = 0.14f + f1 * height;
                float al0 = Math.min(1.0f, alpha * Mth.sin(f0 * (float) Math.PI));
                float al1 = Math.min(1.0f, alpha * Mth.sin(f1 * (float) Math.PI));
                emitTexQuad(mat, vc,
                        Mth.cos(a0) * rad0, y0, Mth.sin(a0) * rad0, uScroll + f0 * 2.0f, 0.0f, rr, gg, bb, al0,
                        Mth.cos(a0) * rad0, y0 + width, Mth.sin(a0) * rad0, uScroll + f0 * 2.0f, 1.0f, 1.0f, 1.0f, 1.0f, al0 * 0.85f,
                        Mth.cos(a1) * rad1, y1 + width, Mth.sin(a1) * rad1, uScroll + f1 * 2.0f, 1.0f, 1.0f, 1.0f, 1.0f, al1 * 0.85f,
                        Mth.cos(a1) * rad1, y1, Mth.sin(a1) * rad1, uScroll + f1 * 2.0f, 0.0f, rr, gg, bb, al1);
            }
        }
    }

    private void renderTexturedLightningArcs(
            Matrix4f mat,
            VertexConsumer vc,
            float time,
            int bolts,
            float radius,
            float baseY,
            float r, float g, float b, float alpha
    ) {
        int tickSeed = (int) (time * 0.85f);
        for (int i = 0; i < bolts; i++) {
            float a0 = (i * 2.1f + tickSeed * 1.37f);
            float a1 = a0 + 0.68f;
            float a2 = a1 + 0.68f;
            float rMid = radius * (1.20f + 0.18f * Mth.sin(tickSeed * 3.1f + i * 2.0f));
            float yMid = baseY + 0.16f * Mth.cos(tickSeed * 2.7f + i * 1.7f);
            float w = 0.085f;
            emitTexQuad(mat, vc,
                    Mth.cos(a0) * radius, baseY - w * 0.5f, Mth.sin(a0) * radius, 0.0f, 0.0f, r, g, b, alpha,
                    Mth.cos(a0) * radius, baseY + w * 0.5f, Mth.sin(a0) * radius, 0.0f, 1.0f, 1.0f, 1.0f, 1.0f, alpha,
                    Mth.cos(a1) * rMid, yMid + w * 0.5f, Mth.sin(a1) * rMid, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, alpha,
                    Mth.cos(a1) * rMid, yMid - w * 0.5f, Mth.sin(a1) * rMid, 1.0f, 0.0f, r, g, b, alpha);
            emitTexQuad(mat, vc,
                    Mth.cos(a1) * rMid, yMid - w * 0.5f, Mth.sin(a1) * rMid, 0.0f, 0.0f, r, g, b, alpha,
                    Mth.cos(a1) * rMid, yMid + w * 0.5f, Mth.sin(a1) * rMid, 0.0f, 1.0f, 1.0f, 1.0f, 1.0f, alpha,
                    Mth.cos(a2) * radius, baseY + w * 0.5f, Mth.sin(a2) * radius, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, alpha * 0.5f,
                    Mth.cos(a2) * radius, baseY - w * 0.5f, Mth.sin(a2) * radius, 1.0f, 0.0f, r, g, b, alpha * 0.5f);
        }
    }

    /**
     * Renders a true Camera-Facing Billboard quad for anime impact lens-flashes (always faces player's eye!).
     */
    private static void renderBillboardFlash(
            PoseStack poseStack,
            VertexConsumer vc,
            Quaternionf camRot,
            float yOffset,
            float halfSize,
            float rollRad,
            float r, float g, float b, float alpha
    ) {
        if (alpha <= 0.02f || halfSize <= 0.01f) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.0f, yOffset, 0.0f);
        poseStack.mulPose(camRot);
        poseStack.mulPose(Axis.ZP.rotation(rollRad));
        Matrix4f bm = poseStack.last().pose();
        emitTexQuad(bm, vc,
                -halfSize, -halfSize, 0.0f, 0.0f, 0.0f, r, g, b, alpha,
                halfSize, -halfSize, 0.0f, 1.0f, 0.0f, r, g, b, alpha,
                halfSize, halfSize, 0.0f, 1.0f, 1.0f, r, g, b, alpha,
                -halfSize, halfSize, 0.0f, 0.0f, 1.0f, r, g, b, alpha);
        poseStack.popPose();
    }

    /**
     * Renders shockwave_ring.png on a rotating horizontal feathered quad (zero polygonal edges!).
     */
    private static void renderShockwaveDisc(
            Matrix4f mat,
            VertexConsumer vc,
            float y,
            float radius,
            float rotRad,
            float r, float g, float b, float alpha
    ) {
        if (alpha <= 0.02f || radius <= 0.02f) {
            return;
        }
        float c = Mth.cos(rotRad) * radius;
        float s = Mth.sin(rotRad) * radius;
        emitTexQuad(mat, vc,
                -c - s, y, -s + c, 0.0f, 0.0f, r, g, b, alpha,
                c - s, y, s + c, 1.0f, 0.0f, r, g, b, alpha,
                c + s, y, s - c, 1.0f, 1.0f, r, g, b, alpha,
                -c + s, y, -s - c, 0.0f, 1.0f, r, g, b, alpha);
    }

    private static void renderTiltedShockwaveDisc(
            Matrix4f mat,
            VertexConsumer vc,
            float y,
            float radius,
            float tiltDeg,
            float rotRad,
            float r, float g, float b, float alpha
    ) {
        if (alpha <= 0.02f || radius <= 0.02f) {
            return;
        }
        float tilt = tiltDeg * ((float) Math.PI / 180.0f);
        float cosT = Mth.cos(tilt);
        float sinT = Mth.sin(tilt);
        float c = Mth.cos(rotRad) * radius;
        float s = Mth.sin(rotRad) * radius;

        float x0 = -c - s, z0 = -s + c;
        float x1 = c - s, z1 = s + c;
        float x2 = c + s, z2 = s - c;
        float x3 = -c + s, z3 = -s - c;
        emitTexQuad(mat, vc,
                x0, y + z0 * sinT, z0 * cosT, 0.0f, 0.0f, r, g, b, alpha,
                x1, y + z1 * sinT, z1 * cosT, 1.0f, 0.0f, r, g, b, alpha,
                x2, y + z2 * sinT, z2 * cosT, 1.0f, 1.0f, r, g, b, alpha,
                x3, y + z3 * sinT, z3 * cosT, 0.0f, 1.0f, r, g, b, alpha);
    }

    private static void emitTexQuad(
            Matrix4f mat,
            VertexConsumer vc,
            float x0, float y0, float z0, float u0, float v0, float r0, float g0, float b0, float a0,
            float x1, float y1, float z1, float u1, float v1, float r1, float g1, float b1, float a1,
            float x2, float y2, float z2, float u2, float v2, float r2, float g2, float b2, float a2,
            float x3, float y3, float z3, float u3, float v3, float r3, float g3, float b3, float a3
    ) {
        vc.addVertex(mat, x0, y0, z0).setUv(u0, v0).setColor(r0, g0, b0, Mth.clamp(a0, 0.0f, 1.0f));
        vc.addVertex(mat, x1, y1, z1).setUv(u1, v1).setColor(r1, g1, b1, Mth.clamp(a1, 0.0f, 1.0f));
        vc.addVertex(mat, x2, y2, z2).setUv(u2, v2).setColor(r2, g2, b2, Mth.clamp(a2, 0.0f, 1.0f));
        vc.addVertex(mat, x3, y3, z3).setUv(u3, v3).setColor(r3, g3, b3, Mth.clamp(a3, 0.0f, 1.0f));
    }
}
