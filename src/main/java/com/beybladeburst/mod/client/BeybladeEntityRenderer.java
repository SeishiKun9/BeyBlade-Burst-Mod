package com.beybladeburst.mod.client;

import com.beybladeburst.mod.block.BeystadiumBlock;
import com.beybladeburst.mod.entity.BeybladeEntity;
import com.beybladeburst.mod.network.BeybladeCommandPayload;
import com.beybladeburst.mod.registry.BeybladeCatalog;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import java.util.List;

/**
 * Clean, Crisp, Cel-Shaded Anime Beyblade Renderer (ZERO blurry additive soup, ZERO vanilla particles!):
 *   - Keeps the sculpted 3D Beyblade silhouette crystal-clear & unobstructed!
 *   - Sleek Catmull-Rom cel-shaded motion smear ribbon (rich saturated color, hard stepped edge, sharp tapered point)
 *   - Delegates all Clashes, Rim Rebounds, Launches, Skill Slashes & Bursts to BeyWorldVfxManager
 *     so sparks & starbursts stay anchored at the exact 3D WORLD impact point with real ballistic physics!
 *   - Restrained crisp pixel-sharp Hexagonal Defense Forcefield (90% open transparent interior)
 *   - Clean upward cel-shaded Resonance 100% flame wisps & rising sparks (no giant blurry glass tube!)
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

        // Dispatch world-space physical sparks, starbursts & slashes once per synced event (anchored at exact world point!)
        dispatchWorldSpaceEvents(entity, primaryRgb, secondaryRgb);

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

        // 1. Sleek Cel-Shaded Catmull-Rom Motion Smear Ribbon (rich anime color, crisp tapered point, NEVER washes to white!)
        double curX = Mth.lerp(partialTick, entity.xo, entity.getX());
        double curY = Mth.lerp(partialTick, entity.yo, entity.getY());
        double curZ = Mth.lerp(partialTick, entity.zo, entity.getZ());
        boolean ringOutAir = state == BeybladeEntity.STATE_RINGOUT && !entity.onGround();
        if (entity.getClientTrailCount() >= 2 && (ringOutAir || (!entity.isFinishedState() && (spinRatio > 0.14f || activeCmd != 0)))) {
            boolean boostRibbon = activeCmd == BeybladeCommandPayload.CMD_ATTACK || awakened || ringOutAir;
            boolean evadeRibbon = activeCmd == BeybladeCommandPayload.CMD_EVADE;
            float lowFade = ringOutAir ? 1.0f : Mth.clamp(spinRatio / 0.32f, 0.18f, 1.0f);
            float baseWidth = (boostRibbon ? 0.22f : (evadeRibbon ? 0.16f : 0.10f + 0.06f * spinRatio)) * (activeCmd != 0 || ringOutAir ? 1.0f : lowFade);
            float alphaScale = (boostRibbon ? 0.90f : (evadeRibbon ? 0.80f : 0.68f * spinRatio)) * (activeCmd != 0 || ringOutAir ? 1.0f : lowFade);
            float rr1 = ringOutAir ? 1.0f : (evadeRibbon ? 0.25f : (awakened ? 1.0f : r1));
            float gg1 = ringOutAir ? 0.28f : (evadeRibbon ? 0.92f : (awakened ? 0.82f : g1));
            float bb1 = ringOutAir ? 0.16f : (evadeRibbon ? 0.52f : (awakened ? 0.18f : b1));
            renderCelMotionRibbon(mat, bufferSource, entity, curX, curY, curZ, time, rr1, gg1, bb1, r2, g2, b2,
                    baseWidth, alphaScale, boostRibbon);
        }

        // 2. Subtle Crisp Kinetic Rim Wind-Streaks at High RPM (keeps the 3D Beyblade 100% crisp & unobstructed!)
        if (!entity.isFinishedState() && (spinRatio > 0.48f || activeCmd == BeybladeCommandPayload.CMD_ATTACK)) {
            float windAlpha = activeCmd == BeybladeCommandPayload.CMD_ATTACK ? 0.72f : (spinRatio - 0.48f) * 0.95f;
            renderCrispRimWindArcs(mat, bufferSource.getBuffer(BeyVfxRenderTypes.RIBBON_CEL),
                    time * spinDir, activeCmd == BeybladeCommandPayload.CMD_ATTACK ? 0.52f : 0.42f,
                    awakened ? 1.0f : r2, awakened ? 0.90f : g2, awakened ? 0.35f : b2, windAlpha);
        }

        // 3. Clean Skill & Timing Overlays (strictly readable, zero additive soup!)
        if (!entity.isFinishedState()) {
            if (activeCmd == BeybladeCommandPayload.CMD_ATTACK) {
                BeybladeCatalog.BeybladeSkill sk = spec.getAttackSkill(Math.max(0, entity.getActiveSkillIndex()));
                BeybladeCatalog.SkillStyle style = sk != null ? sk.style() : BeybladeCatalog.SkillStyle.RUSH_LAUNCH;
                if (style == BeybladeCatalog.SkillStyle.DRAGON_SPIRAL) {
                    renderCelHelixStrands(mat, bufferSource.getBuffer(BeyVfxRenderTypes.RIBBON_CEL),
                            time, spinDir, 0.46f, 1.15f, 0.11f, r1, g1, b1, r2, g2, b2, 0.85f);
                } else if (style == BeybladeCatalog.SkillStyle.FLASH_WHIP || style == BeybladeCatalog.SkillStyle.METEOR_ORBIT) {
                    renderSharpLightningBolts(mat, bufferSource.getBuffer(BeyVfxRenderTypes.SPARK_ADD),
                            time * 1.3f, 4, 0.54f, 0.22f, r2, g2, b2, 0.90f);
                } else if (style == BeybladeCatalog.SkillStyle.SPIN_STEAL) {
                    float cycle = (time * 0.14f) % 1.0f;
                    float rad = 0.95f - cycle * 0.62f;
                    renderCelRingDisc(mat, bufferSource.getBuffer(BeyVfxRenderTypes.RING_CEL),
                            0.18f, rad, time * 0.4f * spinDir, 0.25f, 0.95f, 0.58f, (1.0f - cycle) * 0.85f);
                }
            } else if (activeCmd == BeybladeCommandPayload.CMD_DEFEND) {
                boolean justGuard = timing == BeybladeEntity.TIMING_JUST_GUARD;
                renderCrispHexShield(mat, bufferSource, time, spinDir, justGuard, r1, g1, b1);
            }

            if (timing == BeybladeEntity.TIMING_WINDUP) {
                float pulse = (time * 0.18f) % 1.0f;
                float rad = 0.82f - pulse * 0.42f;
                renderCelRingDisc(mat, bufferSource.getBuffer(BeyVfxRenderTypes.RING_CEL),
                        0.18f, rad, time * 0.5f, 1.0f, 0.86f, 0.20f, 0.88f);
            } else if (timing == BeybladeEntity.TIMING_STAGGER) {
                renderTiltedCelRing(mat, bufferSource.getBuffer(BeyVfxRenderTypes.RING_CEL),
                        0.44f, 0.42f, 18.0f, time * 0.35f, 1.0f, 0.55f, 0.14f, 0.78f);
            }

            if (entity.isCenterKing()) {
                renderCelRingDisc(mat, bufferSource.getBuffer(BeyVfxRenderTypes.RING_CEL),
                        0.04f, 0.56f, time * 0.12f, 1.0f, 0.82f, 0.18f, 0.72f);
            }

            if (entity.getResonance() >= 100.0f || awakened) {
                renderCrispResonanceFlames(mat, bufferSource.getBuffer(BeyVfxRenderTypes.AURA_CEL),
                        time, spinDir, awakened, r1, g1, b1);
                BeyWorldVfxManager.spawnResonanceEmber(entity.getId(), entity.tickCount,
                        entity.getX(), entity.getY(), entity.getZ(), primaryRgb);
            }

            float hpRatio = entity.getBeyHealth() / Math.max(1.0f, entity.getBeyMaxHealth());
            if (hpRatio <= 0.32f) {
                float blink = 0.45f + 0.55f * Mth.sin(time * 0.9f);
                renderSharpLightningBolts(mat, bufferSource.getBuffer(BeyVfxRenderTypes.SPARK_ADD),
                        time, 3, 0.38f, 0.20f, 1.0f, 0.18f, 0.12f, 0.85f * blink);
            }
        }

        poseStack.popPose();
    }

    /**
     * Converts synced server VFX triggers into REAL WORLD-SPACE sparks, shockwaves, starbursts & slashes!
     */
    private void dispatchWorldSpaceEvents(BeybladeEntity entity, int primaryRgb, int secondaryRgb) {
        if (entity.consumePendingSkillSlash()) {
            float spinDir = entity.isLeftSpin() ? -1.0f : 1.0f;
            double vx = entity.getX() - entity.xo;
            double vz = entity.getZ() - entity.zo;
            float moveAng = (Math.abs(vx) + Math.abs(vz) > 0.005) ? (float) Math.atan2(vz, vx) : entity.tickCount * 0.3f;
            BeyWorldVfxManager.spawnSkillSlash(entity.getX(), entity.getY() + 0.22, entity.getZ(),
                    moveAng - spinDir * 1.1f, spinDir, entity.isAwakenedActive() ? 0.88f : 0.68f, primaryRgb, secondaryRgb);
        }

        if (!entity.consumePendingClientVfx()) {
            return;
        }
        int type = entity.getVfxEventType();
        double ex = entity.getX();
        double ey = entity.getY() + 0.20;
        double ez = entity.getZ();

        if (type == BeybladeEntity.VFX_BURST) {
            BeyWorldVfxManager.spawnBurstExplosion(ex, ey, ez, primaryRgb, secondaryRgb);
        } else if (type == BeybladeEntity.VFX_CLASH || type == BeybladeEntity.VFX_MEGA_CLASH) {
            // Find nearest rival Beyblade so the clash starburst & sparks erupt RIGHT AT THE CONTACT MIDPOINT!
            double mx = ex, my = ey, mz = ez;
            List<BeybladeEntity> near = entity.level().getEntitiesOfClass(
                    BeybladeEntity.class, entity.getBoundingBox().inflate(1.8), b -> b != entity && b.isAlive());
            if (!near.isEmpty()) {
                BeybladeEntity foe = near.getFirst();
                // Avoid double-spawning at the exact same midpoint by letting the lower entity ID emit the shared clash!
                if (entity.getId() > foe.getId() && foe.getClientVfxAge() <= 1) {
                    return;
                }
                mx = (ex + foe.getX()) * 0.5;
                my = (ey + foe.getY() + 0.20) * 0.5;
                mz = (ez + foe.getZ()) * 0.5;
            }
            BeyWorldVfxManager.spawnClash(mx, my, mz, primaryRgb, secondaryRgb, type == BeybladeEntity.VFX_MEGA_CLASH);
        } else if (type == BeybladeEntity.VFX_RIM_REBOUND) {
            BlockPos st = BeystadiumBlock.findStadiumCenter(entity.level(), entity.position());
            double rx = 1.0, rz = 0.0;
            if (st != null) {
                double dx = ex - (st.getX() + 0.5);
                double dz = ez - (st.getZ() + 0.5);
                double d = Math.max(0.1, Math.hypot(dx, dz));
                rx = dx / d;
                rz = dz / d;
            }
            BeyWorldVfxManager.spawnRimRebound(ex, ey, ez, rx, rz, primaryRgb);
        } else if (type == BeybladeEntity.VFX_LAUNCH) {
            BeyWorldVfxManager.spawnLaunchBlast(ex, ey, ez, 0.0, 0.0, primaryRgb, secondaryRgb, false);
        } else if (type == BeybladeEntity.VFX_SPIN_STEAL) {
            BeyWorldVfxManager.spawnSpinStealSparks(ex, ey, ez, primaryRgb);
        } else if (type == BeybladeEntity.VFX_TIE) {
            BeyWorldVfxManager.spawnBurstExplosion(ex, ey, ez, 0xFFE044, 0xFFFFFF);
        }
    }

    /**
     * Single crisp cel-shaded Catmull-Rom anime smear ribbon (deep saturated body + thin sharp inner highlight).
     */
    private void renderCelMotionRibbon(
            Matrix4f mat,
            MultiBufferSource bufferSource,
            BeybladeEntity entity,
            double curX, double curY, double curZ,
            float time,
            float r1, float g1, float b1,
            float r2, float g2, float b2,
            float baseWidth,
            float maxAlpha,
            boolean addVerticalWing
    ) {
        int rawCount = entity.getClientTrailCount();
        float[] rx = new float[rawCount];
        float[] ry = new float[rawCount];
        float[] rz = new float[rawCount];
        rx[0] = 0.0f;
        ry[0] = 0.16f;
        rz[0] = 0.0f;
        for (int i = 1; i < rawCount; i++) {
            Vec3 pt = entity.getClientTrailPoint(i);
            rx[i] = (float) (pt.x - curX);
            ry[i] = (float) (pt.y - curY);
            rz[i] = (float) (pt.z - curZ);
        }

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
                px[i * 2 + 1] = 0.5625f * (rx[i] + rx[i + 1]) - 0.0625f * (rx[i0] + rx[i3]);
                py[i * 2 + 1] = 0.5625f * (ry[i] + ry[i + 1]) - 0.0625f * (ry[i0] + ry[i3]);
                pz[i * 2 + 1] = 0.5625f * (rz[i] + rz[i + 1]) - 0.0625f * (rz[i0] + rz[i3]);
            }
        }

        VertexConsumer celVc = bufferSource.getBuffer(BeyVfxRenderTypes.RIBBON_CEL);
        float scrollU = -time * 0.22f;
        float uAcc = 0.0f;
        for (int i = 0; i < count - 1; i++) {
            float f0 = 1.0f - (float) i / (count - 1);
            float f1 = 1.0f - (float) (i + 1) / (count - 1);
            float dx = px[i] - px[i + 1];
            float dz = pz[i] - pz[i + 1];
            float len = Mth.sqrt(dx * dx + dz * dz);
            if (len < 0.002f) continue;

            float sx = -dz / len;
            float sz = dx / len;
            float u0 = scrollU + uAcc * 1.15f;
            uAcc += len;
            float u1 = scrollU + uAcc * 1.15f;

            // Sharp anime taper down to a needle point at the tail!
            float w0 = baseWidth * f0;
            float w1 = baseWidth * f1;
            float a0 = maxAlpha * f0;
            float a1 = maxAlpha * f1;

            emitTexQuad(mat, celVc,
                    px[i] - sx * w0, py[i], pz[i] - sz * w0, u0, 0.0f, r1, g1, b1, a0,
                    px[i] + sx * w0, py[i], pz[i] + sz * w0, u0, 1.0f, r1, g1, b1, a0,
                    px[i + 1] + sx * w1, py[i + 1], pz[i + 1] + sz * w1, u1, 1.0f, r1, g1, b1, a1,
                    px[i + 1] - sx * w1, py[i + 1], pz[i + 1] - sz * w1, u1, 0.0f, r1, g1, b1, a1);

            if (addVerticalWing) {
                float h0 = w0 * 0.70f;
                float h1 = w1 * 0.70f;
                emitTexQuad(mat, celVc,
                        px[i], py[i] - h0 * 0.25f, pz[i], u0, 0.0f, r2, g2, b2, a0 * 0.72f,
                        px[i], py[i] + h0, pz[i], u0, 1.0f, r2, g2, b2, a0 * 0.72f,
                        px[i + 1], py[i + 1] + h1, pz[i + 1], u1, 1.0f, r2, g2, b2, a1 * 0.72f,
                        px[i + 1], py[i + 1] - h1 * 0.25f, pz[i + 1], u1, 0.0f, r2, g2, b2, a1 * 0.72f);
            }
        }
    }

    /**
     * 2 razor-thin crisp anime wind speed-streaks orbiting cleanly OUTSIDE the Energy Layer (never obscuring the model!).
     */
    private void renderCrispRimWindArcs(
            Matrix4f mat, VertexConsumer vc,
            float spinPhase, float radius,
            float r, float g, float b, float alpha
    ) {
        int segs = 5;
        float arcSpan = 0.95f;
        for (int arc = 0; arc < 2; arc++) {
            float baseAng = spinPhase * 0.85f + arc * (float) Math.PI;
            float y = 0.16f + arc * 0.05f;
            for (int s = 0; s < segs; s++) {
                float f0 = (float) s / segs;
                float f1 = (float) (s + 1) / segs;
                float a0 = baseAng + f0 * arcSpan;
                float a1 = baseAng + f1 * arcSpan;
                float hw0 = 0.045f * Mth.sin(f0 * (float) Math.PI);
                float hw1 = 0.045f * Mth.sin(f1 * (float) Math.PI);
                emitTexQuad(mat, vc,
                        Mth.cos(a0) * (radius - hw0), y, Mth.sin(a0) * (radius - hw0), f0, 0.0f, r, g, b, alpha,
                        Mth.cos(a0) * (radius + hw0), y, Mth.sin(a0) * (radius + hw0), f0, 1.0f, r, g, b, alpha,
                        Mth.cos(a1) * (radius + hw1), y, Mth.sin(a1) * (radius + hw1), f1, 1.0f, r, g, b, alpha,
                        Mth.cos(a1) * (radius - hw1), y, Mth.sin(a1) * (radius - hw1), f1, 0.0f, r, g, b, alpha);
            }
        }
    }

    private void renderCrispHexShield(
            Matrix4f mat, MultiBufferSource bufferSource,
            float time, float spinDir, boolean justGuard,
            float r1, float g1, float b1
    ) {
        VertexConsumer hexVc = bufferSource.getBuffer(BeyVfxRenderTypes.HEX_CEL);
        float dr = justGuard ? 0.55f : Mth.lerp(0.55f, r1, 0.35f);
        float dg = justGuard ? 0.98f : Mth.lerp(0.55f, g1, 0.88f);
        float db = justGuard ? 1.0f : Mth.lerp(0.55f, b1, 1.0f);
        float radius = justGuard ? 0.68f : 0.58f;
        float alpha = justGuard ? 0.92f : 0.72f;
        int sides = 10;
        int bands = 3;
        float rot = time * 0.12f * spinDir;
        float vScroll = -time * 0.04f;
        for (int b = 0; b < bands; b++) {
            float phi0 = (float) (b * (Math.PI * 0.48) / bands);
            float phi1 = (float) ((b + 1) * (Math.PI * 0.48) / bands);
            float y0 = 0.06f + Mth.sin(phi0) * radius;
            float y1 = 0.06f + Mth.sin(phi1) * radius;
            float rad0 = Mth.cos(phi0) * radius;
            float rad1 = Mth.cos(phi1) * radius;
            float v0 = vScroll + (float) b / bands;
            float v1 = vScroll + (float) (b + 1) / bands;
            for (int s = 0; s < sides; s++) {
                float th0 = rot + s * ((float) Math.PI * 2.0f / sides);
                float th1 = rot + (s + 1) * ((float) Math.PI * 2.0f / sides);
                float u0 = (float) s * 2.0f / sides;
                float u1 = (float) (s + 1) * 2.0f / sides;
                emitTexQuad(mat, hexVc,
                        Mth.cos(th0) * rad0, y0, Mth.sin(th0) * rad0, u0, v0, dr, dg, db, alpha,
                        Mth.cos(th1) * rad0, y0, Mth.sin(th1) * rad0, u1, v0, dr, dg, db, alpha,
                        Mth.cos(th1) * rad1, y1, Mth.sin(th1) * rad1, u1, v1, dr, dg, db, alpha * 0.85f,
                        Mth.cos(th0) * rad1, y1, Mth.sin(th0) * rad1, u0, v1, dr, dg, db, alpha * 0.85f);
            }
        }
        renderCelRingDisc(mat, bufferSource.getBuffer(BeyVfxRenderTypes.RING_CEL),
                0.10f, radius * 1.12f, -rot * 1.8f, dr, dg, db, justGuard ? 0.95f : 0.70f);
    }

    /**
     * 4 crisp cel-shaded rising anime spirit flame tongues around the outer rim (NO blurry solid cylinder!).
     */
    private void renderCrispResonanceFlames(
            Matrix4f mat, VertexConsumer vc,
            float time, float spinDir, boolean awakened,
            float r1, float g1, float b1
    ) {
        float h = awakened ? 1.45f : 0.95f;
        float rad = 0.42f;
        float vScroll = time * 0.14f;
        int tongues = 4;
        for (int i = 0; i < tongues; i++) {
            float ang = time * 0.18f * spinDir + i * ((float) Math.PI * 2.0f / tongues);
            float cx = Mth.cos(ang) * rad;
            float cz = Mth.sin(ang) * rad;
            float tx = -Mth.sin(ang) * 0.18f;
            float tz = Mth.cos(ang) * 0.18f;
            float rr = (i & 1) == 0 ? 1.0f : r1;
            float gg = (i & 1) == 0 ? 0.84f : g1;
            float bb = (i & 1) == 0 ? 0.22f : b1;
            float u0 = i * 0.33f;
            float u1 = u0 + 0.33f;
            emitTexQuad(mat, vc,
                    cx - tx, 0.10f, cz - tz, u0, vScroll, rr, gg, bb, 0.88f,
                    cx + tx, 0.10f, cz + tz, u1, vScroll, rr, gg, bb, 0.88f,
                    cx * 1.25f + tx * 0.5f, 0.10f + h, cz * 1.25f + tz * 0.5f, u1, vScroll + 1.0f, rr, gg, bb, 0.0f,
                    cx * 1.25f - tx * 0.5f, 0.10f + h, cz * 1.25f - tz * 0.5f, u0, vScroll + 1.0f, rr, gg, bb, 0.0f);
        }
    }

    private void renderCelHelixStrands(
            Matrix4f mat, VertexConsumer vc,
            float time, float spinDir, float radius, float height, float width,
            float r1, float g1, float b1, float r2, float g2, float b2, float alpha
    ) {
        int segs = 12;
        float phase = time * 0.50f * spinDir;
        float uScroll = -time * 0.24f;
        for (int strand = 0; strand < 2; strand++) {
            float offset = strand * (float) Math.PI;
            float rr = strand == 0 ? r1 : r2;
            float gg = strand == 0 ? g1 : g2;
            float bb = strand == 0 ? b1 : b2;
            for (int i = 0; i < segs; i++) {
                float f0 = (float) i / segs;
                float f1 = (float) (i + 1) / segs;
                float a0 = phase + offset + f0 * 5.0f;
                float a1 = phase + offset + f1 * 5.0f;
                float rad0 = radius * (1.0f - f0 * 0.22f);
                float rad1 = radius * (1.0f - f1 * 0.22f);
                float y0 = 0.14f + f0 * height;
                float y1 = 0.14f + f1 * height;
                float al0 = alpha * Mth.sin(f0 * (float) Math.PI);
                float al1 = alpha * Mth.sin(f1 * (float) Math.PI);
                emitTexQuad(mat, vc,
                        Mth.cos(a0) * rad0, y0, Mth.sin(a0) * rad0, uScroll + f0 * 2.0f, 0.0f, rr, gg, bb, al0,
                        Mth.cos(a0) * rad0, y0 + width, Mth.sin(a0) * rad0, uScroll + f0 * 2.0f, 1.0f, rr, gg, bb, al0,
                        Mth.cos(a1) * rad1, y1 + width, Mth.sin(a1) * rad1, uScroll + f1 * 2.0f, 1.0f, rr, gg, bb, al1,
                        Mth.cos(a1) * rad1, y1, Mth.sin(a1) * rad1, uScroll + f1 * 2.0f, 0.0f, rr, gg, bb, al1);
            }
        }
    }

    private void renderSharpLightningBolts(
            Matrix4f mat, VertexConsumer vc,
            float time, int bolts, float radius, float baseY,
            float r, float g, float b, float alpha
    ) {
        int seed = (int) (time * 0.85f);
        for (int i = 0; i < bolts; i++) {
            float a0 = i * 2.1f + seed * 1.37f;
            float a1 = a0 + 0.65f;
            float a2 = a1 + 0.65f;
            float rMid = radius * (1.22f + 0.16f * Mth.sin(seed * 3.1f + i * 2.0f));
            float yMid = baseY + 0.15f * Mth.cos(seed * 2.7f + i * 1.7f);
            float w = 0.045f;
            emitTexQuad(mat, vc,
                    Mth.cos(a0) * radius, baseY - w * 0.5f, Mth.sin(a0) * radius, 0.0f, 0.0f, r, g, b, alpha,
                    Mth.cos(a0) * radius, baseY + w * 0.5f, Mth.sin(a0) * radius, 0.0f, 1.0f, 1.0f, 1.0f, 1.0f, alpha,
                    Mth.cos(a1) * rMid, yMid + w * 0.5f, Mth.sin(a1) * rMid, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, alpha,
                    Mth.cos(a1) * rMid, yMid - w * 0.5f, Mth.sin(a1) * rMid, 1.0f, 0.0f, r, g, b, alpha);
            emitTexQuad(mat, vc,
                    Mth.cos(a1) * rMid, yMid - w * 0.5f, Mth.sin(a1) * rMid, 0.0f, 0.0f, r, g, b, alpha,
                    Mth.cos(a1) * rMid, yMid + w * 0.5f, Mth.sin(a1) * rMid, 0.0f, 1.0f, 1.0f, 1.0f, 1.0f, alpha,
                    Mth.cos(a2) * radius, baseY + w * 0.5f, Mth.sin(a2) * radius, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, alpha * 0.4f,
                    Mth.cos(a2) * radius, baseY - w * 0.5f, Mth.sin(a2) * radius, 1.0f, 0.0f, r, g, b, alpha * 0.4f);
        }
    }

    private static void renderCelRingDisc(
            Matrix4f mat, VertexConsumer vc,
            float y, float radius, float rotRad,
            float r, float g, float b, float alpha
    ) {
        if (alpha <= 0.02f || radius <= 0.02f) return;
        float c = Mth.cos(rotRad) * radius;
        float s = Mth.sin(rotRad) * radius;
        emitTexQuad(mat, vc,
                -c - s, y, -s + c, 0.0f, 0.0f, r, g, b, alpha,
                c - s, y, s + c, 1.0f, 0.0f, r, g, b, alpha,
                c + s, y, s - c, 1.0f, 1.0f, r, g, b, alpha,
                -c + s, y, -s - c, 0.0f, 1.0f, r, g, b, alpha);
    }

    private static void renderTiltedCelRing(
            Matrix4f mat, VertexConsumer vc,
            float y, float radius, float tiltDeg, float rotRad,
            float r, float g, float b, float alpha
    ) {
        if (alpha <= 0.02f || radius <= 0.02f) return;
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
            Matrix4f mat, VertexConsumer vc,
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
