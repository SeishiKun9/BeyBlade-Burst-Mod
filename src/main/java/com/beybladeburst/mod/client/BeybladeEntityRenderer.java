package com.beybladeburst.mod.client;

import com.beybladeburst.mod.entity.BeybladeEntity;
import com.beybladeburst.mod.network.BeybladeCommandPayload;
import com.beybladeburst.mod.registry.BeybladeCatalog;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * Custom 3D Anime Effects & Procedural Animation Renderer for BeybladeEntity (ZERO Minecraft particles!):
 *   - Procedural velocity banking tilt & clash impact squash-and-stretch
 *   - Continuous twin-layer 3D glowing motion ribbon trails through world space
 *   - High-RPM 3D translucent aura disc & sweeping energy blades
 *   - Custom 3D skill geometry: Dragon Twin-Helix, Crescent Slash, Lightning Arcs, Faceted Shield Dome, Spin-Steal Rings
 *   - 3D Resonance 100% Avatar Spirit Pillar, Wind-Up Charge Halo, Center King Gold Crown, Burst-Danger Crackles
 *   - 3D Expanding Clash Shockwave Rings, Starburst Rays & Explosive Burst Sphere Dome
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
        if (st != BeybladeEntity.STATE_BURST && st != BeybladeEntity.STATE_STOP && st != BeybladeEntity.STATE_IDLE) {
            // Smooth procedural velocity banking lean into curves
            float leanX = entity.getClientLeanX();
            float leanZ = entity.getClientLeanZ();
            if (Math.abs(leanX) > 0.1f || Math.abs(leanZ) > 0.1f) {
                poseStack.mulPose(Axis.XP.rotationDegrees(leanX));
                poseStack.mulPose(Axis.ZP.rotationDegrees(leanZ));
            }
        }

        // Snappy anime impact squash-and-stretch pulse on Clash / Mega Clash / Rim Rebound!
        int vfxType = entity.getVfxEventType();
        int vfxAge = entity.getClientVfxAge();
        if (vfxAge < 5 && (vfxType == BeybladeEntity.VFX_CLASH
                || vfxType == BeybladeEntity.VFX_MEGA_CLASH
                || vfxType == BeybladeEntity.VFX_RIM_REBOUND)) {
            float t = 1.0f - (vfxAge + partialTick) / 5.0f;
            float amp = vfxType == BeybladeEntity.VFX_MEGA_CLASH ? 0.18f : 0.11f;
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

        VertexConsumer vc = bufferSource.getBuffer(RenderType.lightning());

        poseStack.pushPose();
        Matrix4f mat = poseStack.last().pose();

        // 1. Continuous 3D Glowing Motion Ribbon Trail in world space (smooth interpolated head!)
        double curX = Mth.lerp(partialTick, entity.xo, entity.getX());
        double curY = Mth.lerp(partialTick, entity.yo, entity.getY());
        double curZ = Mth.lerp(partialTick, entity.zo, entity.getZ());
        if (entity.getClientTrailCount() >= 2 && state != BeybladeEntity.STATE_BURST && state != BeybladeEntity.STATE_STOP) {
            boolean boostRibbon = activeCmd == BeybladeCommandPayload.CMD_ATTACK || awakened;
            boolean evadeRibbon = activeCmd == BeybladeCommandPayload.CMD_EVADE;
            float baseWidth = boostRibbon ? 0.24f : (evadeRibbon ? 0.18f : 0.11f + 0.07f * spinRatio);
            float alphaScale = boostRibbon ? 0.78f : (evadeRibbon ? 0.65f : 0.42f * spinRatio);
            float rr1 = evadeRibbon ? 0.35f : (awakened ? 1.0f : r1);
            float gg1 = evadeRibbon ? 1.0f : (awakened ? 0.85f : g1);
            float bb1 = evadeRibbon ? 0.58f : (awakened ? 0.25f : b1);
            renderMotionRibbon(mat, vc, entity, curX, curY, curZ, rr1, gg1, bb1, r2, g2, b2, baseWidth, alphaScale);
        }

        // 2. Spinning 3D Velocity Aura Disc & Sweeping Anime Energy Blades
        if (state == BeybladeEntity.STATE_SPIN || state == BeybladeEntity.STATE_LAUNCH || state == BeybladeEntity.STATE_RECOIL || activeCmd != 0) {
            float discAlpha = activeCmd != 0 ? 0.55f : 0.22f + 0.24f * spinRatio;
            if (discAlpha > 0.06f) {
                renderSpinAuraDisc(mat, vc, time * spinDir, spinRatio, activeCmd != 0, awakened, r1, g1, b1, r2, g2, b2, discAlpha);
            }
        }

        // 3. Custom 3D Skill Geometry Overlays (Attack Slash/Vortex/Lightning, Defense Energy Dome, Evade Wake)
        if (state != BeybladeEntity.STATE_BURST && state != BeybladeEntity.STATE_STOP) {
            if (activeCmd == BeybladeCommandPayload.CMD_ATTACK) {
                BeybladeCatalog.BeybladeSkill sk = spec.getAttackSkill(Math.max(0, entity.getActiveSkillIndex()));
                BeybladeCatalog.SkillStyle style = sk != null ? sk.style() : BeybladeCatalog.SkillStyle.RUSH_LAUNCH;
                renderAttackSkill3D(mat, vc, time, spinDir, style, awakened, r1, g1, b1, r2, g2, b2);
            } else if (activeCmd == BeybladeCommandPayload.CMD_DEFEND) {
                boolean justGuard = timing == BeybladeEntity.TIMING_JUST_GUARD;
                renderDefenseDome3D(mat, vc, time, spinDir, justGuard, r1, g1, b1, r2, g2, b2);
            } else if (activeCmd == BeybladeCommandPayload.CMD_EVADE) {
                renderHorizontalRing(mat, vc, 0.18f, 0.42f, 0.62f, 0.35f, 1.0f, 0.62f, 0.52f, 16, time * 0.4f);
            }

            // 4. Real-Time Timing & Status 3D Geometry
            if (timing == BeybladeEntity.TIMING_WINDUP) {
                float pulse = 0.5f + 0.5f * Mth.sin(time * 1.4f);
                float rad = 0.78f - pulse * 0.34f;
                renderHorizontalRing(mat, vc, 0.20f, rad, rad + 0.09f, 1.0f, 0.88f, 0.22f, 0.78f, 18, time * 0.6f);
                renderStarburstRays(mat, vc, 0.22f, 4, rad + 0.14f, 0.06f, time * 0.8f, 1.0f, 0.94f, 0.45f, 0.65f);
            } else if (timing == BeybladeEntity.TIMING_STAGGER) {
                float ang = time * 0.35f;
                renderTiltedRing(mat, vc, 0.46f, 0.34f, 0.42f, 18.0f, ang, 1.0f, 0.65f, 0.18f, 0.62f, 14);
            }

            if (entity.isCenterKing()) {
                renderHorizontalRing(mat, vc, 0.06f, 0.46f, 0.54f, 1.0f, 0.84f, 0.18f, 0.62f, 20, time * 0.15f);
                renderHorizontalRing(mat, vc, 0.08f, 0.56f, 0.60f, 1.0f, 0.96f, 0.62f, 0.38f, 20, -time * 0.2f);
            }

            if (entity.getResonance() >= 100.0f || awakened) {
                renderResonancePillar3D(mat, vc, time, spinDir, awakened, r1, g1, b1, r2, g2, b2);
            }

            float hpRatio = entity.getBeyHealth() / Math.max(1.0f, entity.getBeyMaxHealth());
            if (hpRatio <= 0.32f) {
                float blink = 0.45f + 0.55f * Mth.sin(time * 0.9f);
                renderLightningArcs(mat, vc, time, 3, 0.40f, 0.20f, 1.0f, 0.18f, 0.12f, 0.72f * blink);
            }
        }

        // 5. 3D Expanding Impact Shockwaves, Starbursts & Burst Finish Explosion Dome!
        renderImpactEvent3D(mat, vc, entity, partialTick, time, r1, g1, b1, r2, g2, b2);

        poseStack.popPose();
    }

    private void renderMotionRibbon(
            Matrix4f mat,
            VertexConsumer vc,
            BeybladeEntity entity,
            double curX,
            double curY,
            double curZ,
            float r1, float g1, float b1,
            float r2, float g2, float b2,
            float baseWidth,
            float maxAlpha
    ) {
        int count = entity.getClientTrailCount();
        float[] px = new float[count];
        float[] py = new float[count];
        float[] pz = new float[count];

        px[0] = 0.0f;
        py[0] = 0.16f;
        pz[0] = 0.0f;
        for (int i = 1; i < count; i++) {
            Vec3 pt = entity.getClientTrailPoint(i);
            px[i] = (float) (pt.x - curX);
            py[i] = (float) (pt.y - curY);
            pz[i] = (float) (pt.z - curZ);
        }

        // Outer horizontal & vertical crossed ribbons (signature primary glow) + bright core ribbon (secondary color)
        for (int i = 0; i < count - 1; i++) {
            float f0 = 1.0f - (float) i / (count - 1);
            float f1 = 1.0f - (float) (i + 1) / (count - 1);

            float dx = px[i] - px[i + 1];
            float dz = pz[i] - pz[i + 1];
            float len = Mth.sqrt(dx * dx + dz * dz);
            if (len < 0.004f) {
                continue;
            }
            float sx = -dz / len;
            float sz = dx / len;

            float w0 = baseWidth * f0;
            float w1 = baseWidth * f1;
            float a0 = maxAlpha * f0 * f0;
            float a1 = maxAlpha * f1 * f1;

            // Horizontal flat energy ribbon
            emitQuad(mat, vc,
                    px[i] - sx * w0, py[i], pz[i] - sz * w0, r1, g1, b1, a0,
                    px[i] + sx * w0, py[i], pz[i] + sz * w0, r1, g1, b1, a0,
                    px[i + 1] + sx * w1, py[i + 1], pz[i + 1] + sz * w1, r1, g1, b1, a1,
                    px[i + 1] - sx * w1, py[i + 1], pz[i + 1] - sz * w1, r1, g1, b1, a1);

            // Vertical crossed energy ribbon (makes trail vivid from low side-on camera angles!)
            float h0 = w0 * 0.72f;
            float h1 = w1 * 0.72f;
            emitQuad(mat, vc,
                    px[i], py[i] - h0 * 0.4f, pz[i], r1, g1, b1, a0 * 0.75f,
                    px[i], py[i] + h0, pz[i], r2, g2, b2, a0 * 0.85f,
                    px[i + 1], py[i + 1] + h1, pz[i + 1], r2, g2, b2, a1 * 0.85f,
                    px[i + 1], py[i + 1] - h1 * 0.4f, pz[i + 1], r1, g1, b1, a1 * 0.75f);

            // Inner white-hot core streak
            float cw0 = w0 * 0.36f;
            float cw1 = w1 * 0.36f;
            emitQuad(mat, vc,
                    px[i] - sx * cw0, py[i] + 0.01f, pz[i] - sz * cw0, r2, g2, b2, a0 * 0.95f,
                    px[i] + sx * cw0, py[i] + 0.01f, pz[i] + sz * cw0, r2, g2, b2, a0 * 0.95f,
                    px[i + 1] + sx * cw1, py[i + 1] + 0.01f, pz[i + 1] + sz * cw1, r2, g2, b2, a1 * 0.95f,
                    px[i + 1] - sx * cw1, py[i + 1] + 0.01f, pz[i + 1] - sz * cw1, r2, g2, b2, a1 * 0.95f);
        }
    }

    private void renderSpinAuraDisc(
            Matrix4f mat,
            VertexConsumer vc,
            float spinPhase,
            float spinRatio,
            boolean skillActive,
            boolean awakened,
            float r1, float g1, float b1,
            float r2, float g2, float b2,
            float alpha
    ) {
        float outerR = skillActive ? 0.56f : 0.42f + 0.07f * spinRatio;
        float innerR = 0.24f;
        renderHorizontalRing(mat, vc, 0.19f, innerR, outerR,
                awakened ? 1.0f : r1, awakened ? 0.86f : g1, awakened ? 0.25f : b1,
                alpha * 0.55f, 18, spinPhase * 0.55f);

        // 3 sweeping anime speed-arc blades orbiting the Layer
        int blades = 3;
        float arcSpan = 0.85f;
        int segs = 5;
        for (int b = 0; b < blades; b++) {
            float baseAng = spinPhase * 0.72f + b * ((float) Math.PI * 2.0f / blades);
            for (int s = 0; s < segs; s++) {
                float f0 = (float) s / segs;
                float f1 = (float) (s + 1) / segs;
                float a0 = baseAng + f0 * arcSpan;
                float a1 = baseAng + f1 * arcSpan;
                float radIn = outerR - 0.04f;
                float radOut0 = outerR + 0.13f * (1.0f - f0 * 0.65f);
                float radOut1 = outerR + 0.13f * (1.0f - f1 * 0.65f);
                float al0 = alpha * (1.0f - f0) * 0.9f;
                float al1 = alpha * (1.0f - f1) * 0.9f;
                emitQuad(mat, vc,
                        Mth.cos(a0) * radIn, 0.20f, Mth.sin(a0) * radIn, r2, g2, b2, al0,
                        Mth.cos(a0) * radOut0, 0.23f, Mth.sin(a0) * radOut0, r1, g1, b1, al0 * 0.4f,
                        Mth.cos(a1) * radOut1, 0.23f, Mth.sin(a1) * radOut1, r1, g1, b1, al1 * 0.4f,
                        Mth.cos(a1) * radIn, 0.20f, Mth.sin(a1) * radIn, r2, g2, b2, al1);
            }
        }
    }

    private void renderAttackSkill3D(
            Matrix4f mat,
            VertexConsumer vc,
            float time,
            float spinDir,
            BeybladeCatalog.SkillStyle style,
            boolean awakened,
            float r1, float g1, float b1,
            float r2, float g2, float b2
    ) {
        if (style == BeybladeCatalog.SkillStyle.DRAGON_SPIRAL) {
            // Twin 3D rising corkscrew dragon vortex ribbons!
            renderHelixRibbons(mat, vc, time * 0.55f * spinDir, 0.44f, 1.35f, 0.11f, r1, g1, b1, r2, g2, b2, 0.72f);
        } else if (style == BeybladeCatalog.SkillStyle.SABER_CHARGE || style == BeybladeCatalog.SkillStyle.SCYTHE_REAP) {
            // Razor-wide tilted 3D crescent slash aura!
            renderTiltedRing(mat, vc, 0.24f, 0.36f, 0.88f, 14.0f, time * 0.65f * spinDir, r1, g1, b1, 0.68f, 16);
            renderStarburstRays(mat, vc, 0.24f, 4, 0.95f, 0.10f, time * 0.8f * spinDir, r2, g2, b2, 0.75f);
        } else if (style == BeybladeCatalog.SkillStyle.FLASH_WHIP || style == BeybladeCatalog.SkillStyle.METEOR_ORBIT) {
            renderLightningArcs(mat, vc, time * 1.4f, 5, 0.64f, 0.24f, r2, g2, b2, 0.85f);
            renderTiltedRing(mat, vc, 0.22f, 0.48f, 0.64f, -12.0f, time * 0.8f * spinDir, r1, g1, b1, 0.55f, 16);
        } else if (style == BeybladeCatalog.SkillStyle.SPIN_STEAL) {
            float cycle = (time * 0.14f) % 1.0f;
            float rOuter = 1.05f - cycle * 0.72f;
            renderHorizontalRing(mat, vc, 0.20f, rOuter - 0.10f, rOuter, 0.38f, 1.0f, 0.68f, (1.0f - cycle) * 0.72f, 18, time * 0.4f * spinDir);
            renderHelixRibbons(mat, vc, -time * 0.45f * spinDir, 0.52f, 0.85f, 0.08f, 0.35f, 1.0f, 0.65f, r2, g2, b2, 0.55f);
        } else {
            // Blazing tilted turbo cone & sweeping energy ring
            renderTiltedRing(mat, vc, 0.22f, 0.42f, 0.74f, 16.0f, time * 0.7f * spinDir,
                    awakened ? 1.0f : r1, awakened ? 0.85f : g1, awakened ? 0.22f : b1, 0.65f, 16);
            renderHorizontalRing(mat, vc, 0.14f, 0.34f, 0.64f, r2, g2, b2, 0.48f, 16, -time * 0.5f);
        }
    }

    private void renderDefenseDome3D(
            Matrix4f mat,
            VertexConsumer vc,
            float time,
            float spinDir,
            boolean justGuard,
            float r1, float g1, float b1,
            float r2, float g2, float b2
    ) {
        float dr = justGuard ? 0.55f : r1 * 0.5f + 0.15f;
        float dg = justGuard ? 1.0f : g1 * 0.5f + 0.42f;
        float db = justGuard ? 1.0f : b1 * 0.5f + 0.50f;
        float radius = justGuard ? 0.74f : 0.62f;
        float alpha = justGuard ? 0.58f : 0.34f;

        // Faceted 3D hexagonal translucent energy dome (3 elevation bands x 10 sides)
        int sides = 10;
        int bands = 3;
        float rot = time * 0.18f * spinDir;
        for (int b = 0; b < bands; b++) {
            float phi0 = (float) (b * (Math.PI * 0.5) / bands);
            float phi1 = (float) ((b + 1) * (Math.PI * 0.5) / bands);
            float y0 = 0.06f + Mth.sin(phi0) * radius;
            float y1 = 0.06f + Mth.sin(phi1) * radius;
            float rad0 = Mth.cos(phi0) * radius;
            float rad1 = Mth.cos(phi1) * radius;
            float a0 = alpha * (1.0f - b * 0.22f);
            float a1 = alpha * (1.0f - (b + 1) * 0.22f);
            for (int s = 0; s < sides; s++) {
                float th0 = rot + s * ((float) Math.PI * 2.0f / sides);
                float th1 = rot + (s + 1) * ((float) Math.PI * 2.0f / sides);
                emitQuad(mat, vc,
                        Mth.cos(th0) * rad0, y0, Mth.sin(th0) * rad0, dr, dg, db, a0,
                        Mth.cos(th1) * rad0, y0, Mth.sin(th1) * rad0, dr, dg, db, a0,
                        Mth.cos(th1) * rad1, y1, Mth.sin(th1) * rad1, r2, g2, b2, a1,
                        Mth.cos(th0) * rad1, y1, Mth.sin(th0) * rad1, r2, g2, b2, a1);
            }
        }
        // Rotating equatorial shield ring + Just-Parry flash starburst!
        renderHorizontalRing(mat, vc, 0.16f, radius - 0.04f, radius + 0.07f, dr, dg, db, justGuard ? 0.85f : 0.55f, 18, -rot * 2.0f);
        if (justGuard) {
            renderStarburstRays(mat, vc, 0.28f, 6, 0.96f, 0.09f, time * 0.5f, 0.72f, 1.0f, 1.0f, 0.82f);
        }
    }

    private void renderResonancePillar3D(
            Matrix4f mat,
            VertexConsumer vc,
            float time,
            float spinDir,
            boolean awakened,
            float r1, float g1, float b1,
            float r2, float g2, float b2
    ) {
        float height = awakened ? 2.45f : 1.75f;
        float coreRad = awakened ? 0.16f : 0.11f;
        float pulse = 0.75f + 0.25f * Mth.sin(time * 0.55f);
        float alpha = (awakened ? 0.52f : 0.34f) * pulse;

        // Vertical glowing 6-sided Avatar Spirit Beam column
        int sides = 6;
        float rot = time * 0.24f * spinDir;
        for (int s = 0; s < sides; s++) {
            float a0 = rot + s * ((float) Math.PI * 2.0f / sides);
            float a1 = rot + (s + 1) * ((float) Math.PI * 2.0f / sides);
            emitQuad(mat, vc,
                    Mth.cos(a0) * coreRad, 0.16f, Mth.sin(a0) * coreRad, 1.0f, 0.88f, 0.30f, alpha,
                    Mth.cos(a1) * coreRad, 0.16f, Mth.sin(a1) * coreRad, 1.0f, 0.88f, 0.30f, alpha,
                    Mth.cos(a1) * (coreRad * 1.45f), 0.16f + height, Mth.sin(a1) * (coreRad * 1.45f), r1, g1, b1, 0.0f,
                    Mth.cos(a0) * (coreRad * 1.45f), 0.16f + height, Mth.sin(a0) * (coreRad * 1.45f), r1, g1, b1, 0.0f);
        }

        // Twin rising signature-color helix ribbons spiraling up the Resonance pillar!
        renderHelixRibbons(mat, vc, time * 0.38f * spinDir, 0.38f, height * 0.92f, 0.09f, r1, g1, b1, 1.0f, 0.90f, 0.35f, alpha * 1.45f);
    }

    private void renderImpactEvent3D(
            Matrix4f mat,
            VertexConsumer vc,
            BeybladeEntity entity,
            float partialTick,
            float time,
            float r1, float g1, float b1,
            float r2, float g2, float b2
    ) {
        int vfxType = entity.getVfxEventType();
        float age = entity.getClientVfxAge() + partialTick;

        if (entity.getSpinState() == BeybladeEntity.STATE_BURST || vfxType == BeybladeEntity.VFX_BURST) {
            float bAge = entity.getClientBurstAge() + partialTick;
            if (bAge < 22.0f) {
                float t = Mth.clamp(bAge / 22.0f, 0.0f, 1.0f);
                float fade = (1.0f - t) * (1.0f - t);
                // Expanding 3D Burst Explosion Shockwave Rings + Radiating Anime Light Rays!
                float rWave = 0.25f + t * 2.15f;
                renderHorizontalRing(mat, vc, 0.22f, rWave - 0.18f, rWave, 1.0f, 0.72f, 0.18f, fade * 0.92f, 24, time * 0.2f);
                renderTiltedRing(mat, vc, 0.28f, rWave * 0.78f - 0.12f, rWave * 0.78f, 34.0f, time * 0.35f, r1, g1, b1, fade * 0.85f, 20);
                renderTiltedRing(mat, vc, 0.28f, rWave * 0.72f - 0.12f, rWave * 0.72f, -34.0f, -time * 0.35f, 1.0f, 0.35f, 0.18f, fade * 0.80f, 20);
                if (bAge < 12.0f) {
                    float rayFade = 1.0f - (bAge / 12.0f);
                    renderStarburstRays(mat, vc, 0.30f, 8, 0.6f + bAge * 0.16f, 0.14f, bAge * 0.15f, 1.0f, 0.92f, 0.55f, rayFade * 0.95f);
                }
            }
            return;
        }

        if (vfxType == BeybladeEntity.VFX_NONE || age > 16.0f) {
            return;
        }

        if (vfxType == BeybladeEntity.VFX_LAUNCH && age < 12.0f) {
            float t = age / 12.0f;
            float fade = 1.0f - t;
            float rad = 0.28f + t * 1.10f;
            renderHorizontalRing(mat, vc, 0.12f, rad - 0.12f, rad, r1, g1, b1, fade * 0.78f, 20, time * 0.3f);
            renderHorizontalRing(mat, vc, 0.16f, rad * 0.72f - 0.08f, rad * 0.72f, r2, g2, b2, fade * 0.65f, 18, -time * 0.3f);
        } else if (vfxType == BeybladeEntity.VFX_CLASH && age < 10.0f) {
            float t = age / 10.0f;
            float fade = 1.0f - t;
            float rad = 0.22f + t * 1.05f;
            renderHorizontalRing(mat, vc, 0.22f, rad - 0.10f, rad, 1.0f, 0.92f, 0.55f, fade * 0.80f, 18, time * 0.4f);
            if (age < 5.0f) {
                renderStarburstRays(mat, vc, 0.24f, 5, 0.55f + age * 0.10f, 0.07f, age * 0.3f, 1.0f, 0.95f, 0.72f, (1.0f - age / 5.0f) * 0.85f);
            }
        } else if (vfxType == BeybladeEntity.VFX_MEGA_CLASH && age < 14.0f) {
            float t = age / 14.0f;
            float fade = 1.0f - t;
            float rad = 0.26f + t * 1.65f;
            renderHorizontalRing(mat, vc, 0.24f, rad - 0.16f, rad, r1, g1, b1, fade * 0.92f, 22, time * 0.3f);
            renderTiltedRing(mat, vc, 0.26f, rad * 0.82f - 0.12f, rad * 0.82f, 26.0f, time * 0.4f, 1.0f, 0.90f, 0.35f, fade * 0.84f, 18);
            if (age < 7.0f) {
                renderStarburstRays(mat, vc, 0.26f, 8, 0.65f + age * 0.16f, 0.11f, age * 0.25f, 1.0f, 0.96f, 0.65f, (1.0f - age / 7.0f) * 0.95f);
            }
        } else if (vfxType == BeybladeEntity.VFX_RIM_REBOUND && age < 12.0f) {
            float t = age / 12.0f;
            float fade = 1.0f - t;
            float rad = 0.25f + t * 1.35f;
            renderTiltedRing(mat, vc, 0.24f, rad - 0.14f, rad, 42.0f, time * 0.5f, 1.0f, 0.62f, 0.15f, fade * 0.90f, 18);
            renderStarburstRays(mat, vc, 0.24f, 6, 0.55f + t * 0.7f, 0.08f, time * 0.4f, 1.0f, 0.85f, 0.30f, fade * 0.85f);
        } else if (vfxType == BeybladeEntity.VFX_SPIN_STEAL && age < 12.0f) {
            float t = age / 12.0f;
            float fade = 1.0f - t;
            float rad = 1.20f - t * 0.92f;
            renderHorizontalRing(mat, vc, 0.22f, rad - 0.10f, rad, 0.35f, 1.0f, 0.65f, fade * 0.85f, 18, time * 0.5f);
        } else if (vfxType == BeybladeEntity.VFX_TIE && age < 16.0f) {
            float t = age / 16.0f;
            float fade = 1.0f - t;
            float rad = 0.30f + t * 1.95f;
            renderHorizontalRing(mat, vc, 0.26f, rad - 0.18f, rad, 1.0f, 0.92f, 0.35f, fade * 0.95f, 24, time * 0.25f);
            renderTiltedRing(mat, vc, 0.30f, rad * 0.80f - 0.14f, rad * 0.80f, 38.0f, time * 0.3f, 1.0f, 1.0f, 0.85f, fade * 0.85f, 20);
        }
    }

    private void renderHelixRibbons(
            Matrix4f mat,
            VertexConsumer vc,
            float phase,
            float radius,
            float height,
            float width,
            float r1, float g1, float b1,
            float r2, float g2, float b2,
            float alpha
    ) {
        int segs = 14;
        for (int strand = 0; strand < 2; strand++) {
            float offset = strand * (float) Math.PI;
            float rr = strand == 0 ? r1 : r2;
            float gg = strand == 0 ? g1 : g2;
            float bb = strand == 0 ? b1 : b2;
            for (int i = 0; i < segs; i++) {
                float f0 = (float) i / segs;
                float f1 = (float) (i + 1) / segs;
                float a0 = phase + offset + f0 * 5.2f;
                float a1 = phase + offset + f1 * 5.2f;
                float rad0 = radius * (1.0f - f0 * 0.25f);
                float rad1 = radius * (1.0f - f1 * 0.25f);
                float y0 = 0.14f + f0 * height;
                float y1 = 0.14f + f1 * height;
                float al0 = alpha * Mth.sin(f0 * (float) Math.PI);
                float al1 = alpha * Mth.sin(f1 * (float) Math.PI);
                emitQuad(mat, vc,
                        Mth.cos(a0) * rad0, y0, Mth.sin(a0) * rad0, rr, gg, bb, al0,
                        Mth.cos(a0) * rad0, y0 + width, Mth.sin(a0) * rad0, rr, gg, bb, al0 * 0.5f,
                        Mth.cos(a1) * rad1, y1 + width, Mth.sin(a1) * rad1, rr, gg, bb, al1 * 0.5f,
                        Mth.cos(a1) * rad1, y1, Mth.sin(a1) * rad1, rr, gg, bb, al1);
            }
        }
    }

    private void renderLightningArcs(
            Matrix4f mat,
            VertexConsumer vc,
            float time,
            int bolts,
            float radius,
            float baseY,
            float r, float g, float b, float alpha
    ) {
        int tickSeed = (int) (time * 0.8f);
        for (int i = 0; i < bolts; i++) {
            float a0 = (i * 2.1f + tickSeed * 1.37f);
            float a1 = a0 + 0.65f;
            float a2 = a1 + 0.65f;
            float rMid = radius * (1.18f + 0.18f * Mth.sin(tickSeed * 3.1f + i * 2.0f));
            float yMid = baseY + 0.14f * Mth.cos(tickSeed * 2.7f + i * 1.7f);
            float w = 0.045f;
            // Segment 1
            emitQuad(mat, vc,
                    Mth.cos(a0) * radius, baseY, Mth.sin(a0) * radius, r, g, b, alpha,
                    Mth.cos(a0) * radius, baseY + w, Mth.sin(a0) * radius, 1.0f, 1.0f, 1.0f, alpha,
                    Mth.cos(a1) * rMid, yMid + w, Mth.sin(a1) * rMid, 1.0f, 1.0f, 1.0f, alpha,
                    Mth.cos(a1) * rMid, yMid, Mth.sin(a1) * rMid, r, g, b, alpha);
            // Segment 2
            emitQuad(mat, vc,
                    Mth.cos(a1) * rMid, yMid, Mth.sin(a1) * rMid, r, g, b, alpha,
                    Mth.cos(a1) * rMid, yMid + w, Mth.sin(a1) * rMid, 1.0f, 1.0f, 1.0f, alpha,
                    Mth.cos(a2) * radius, baseY + w, Mth.sin(a2) * radius, 1.0f, 1.0f, 1.0f, alpha * 0.4f,
                    Mth.cos(a2) * radius, baseY, Mth.sin(a2) * radius, r, g, b, alpha * 0.4f);
        }
    }

    private void renderStarburstRays(
            Matrix4f mat,
            VertexConsumer vc,
            float y,
            int rays,
            float length,
            float halfWidth,
            float rotPhase,
            float r, float g, float b, float alpha
    ) {
        for (int i = 0; i < rays; i++) {
            float ang = rotPhase + i * ((float) Math.PI * 2.0f / rays);
            float cx = Mth.cos(ang);
            float cz = Mth.sin(ang);
            float px = -cz * halfWidth;
            float pz = cx * halfWidth;
            float tipY = y + ((i & 1) == 0 ? 0.14f : -0.04f);
            emitQuad(mat, vc,
                    -px, y, -pz, 1.0f, 1.0f, 1.0f, alpha,
                    px, y, pz, 1.0f, 1.0f, 1.0f, alpha,
                    cx * length + px * 0.1f, tipY, cz * length + pz * 0.1f, r, g, b, 0.0f,
                    cx * length - px * 0.1f, tipY, cz * length - pz * 0.1f, r, g, b, 0.0f);
        }
    }

    private void renderHorizontalRing(
            Matrix4f mat,
            VertexConsumer vc,
            float y,
            float innerR,
            float outerR,
            float r, float g, float b, float alpha,
            int segs,
            float rotOffset
    ) {
        float inR = Math.max(0.02f, innerR);
        for (int i = 0; i < segs; i++) {
            float a0 = rotOffset + i * ((float) Math.PI * 2.0f / segs);
            float a1 = rotOffset + (i + 1) * ((float) Math.PI * 2.0f / segs);
            emitQuad(mat, vc,
                    Mth.cos(a0) * inR, y, Mth.sin(a0) * inR, r, g, b, alpha,
                    Mth.cos(a0) * outerR, y, Mth.sin(a0) * outerR, r, g, b, alpha * 0.25f,
                    Mth.cos(a1) * outerR, y, Mth.sin(a1) * outerR, r, g, b, alpha * 0.25f,
                    Mth.cos(a1) * inR, y, Mth.sin(a1) * inR, r, g, b, alpha);
        }
    }

    private void renderTiltedRing(
            Matrix4f mat,
            VertexConsumer vc,
            float y,
            float innerR,
            float outerR,
            float tiltDeg,
            float rotOffset,
            float r, float g, float b, float alpha,
            int segs
    ) {
        float inR = Math.max(0.02f, innerR);
        float tiltRad = tiltDeg * ((float) Math.PI / 180.0f);
        float sinT = Mth.sin(tiltRad);
        float cosT = Mth.cos(tiltRad);
        for (int i = 0; i < segs; i++) {
            float a0 = rotOffset + i * ((float) Math.PI * 2.0f / segs);
            float a1 = rotOffset + (i + 1) * ((float) Math.PI * 2.0f / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            emitQuad(mat, vc,
                    c0 * inR, y + s0 * inR * sinT, s0 * inR * cosT, r, g, b, alpha,
                    c0 * outerR, y + s0 * outerR * sinT, s0 * outerR * cosT, r, g, b, alpha * 0.25f,
                    c1 * outerR, y + s1 * outerR * sinT, s1 * outerR * cosT, r, g, b, alpha * 0.25f,
                    c1 * inR, y + s1 * inR * sinT, s1 * inR * cosT, r, g, b, alpha);
        }
    }

    private static void emitQuad(
            Matrix4f mat,
            VertexConsumer vc,
            float x0, float y0, float z0, float r0, float g0, float b0, float a0,
            float x1, float y1, float z1, float r1, float g1, float b1, float a1,
            float x2, float y2, float z2, float r2, float g2, float b2, float a2,
            float x3, float y3, float z3, float r3, float g3, float b3, float a3
    ) {
        vc.addVertex(mat, x0, y0, z0).setColor(r0, g0, b0, a0);
        vc.addVertex(mat, x1, y1, z1).setColor(r1, g1, b1, a1);
        vc.addVertex(mat, x2, y2, z2).setColor(r2, g2, b2, a2);
        vc.addVertex(mat, x3, y3, z3).setColor(r3, g3, b3, a3);
    }
}
