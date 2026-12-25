package com.beybladeburst.mod.client;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * True World-Space 3D Anime VFX Engine (NEVER glued to moving Beyblades, ZERO vanilla particles!):
 *   - SparkBolt: real 3D ballistic velocity-stretched metallic spark needles with gravity & stadium-bowl bounces
 *   - ImpactBurst: world-anchored crisp cel-shaded anime clash starbursts + easeOutQuint kinetic shock-rings
 *   - SlashArc: world-space curved 3D cel-shaded anime crescent slash blades for Attack Skills
 */
@EventBusSubscriber(modid = BeybladeBurstMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class BeyWorldVfxManager {
    private static final int MAX_SPARKS = 260;
    private static final int MAX_BURSTS = 28;
    private static final int MAX_SLASHES = 24;

    private static final RandomSource RNG = RandomSource.create();
    private static final List<SparkBolt> SPARKS = new ArrayList<>();
    private static final List<ImpactBurst> BURSTS = new ArrayList<>();
    private static final List<SlashArc> SLASHES = new ArrayList<>();
    private static final Map<Integer, Integer> LAST_EMBER_TICK = new HashMap<>();
    private static int lastLevelHash = 0;

    private static final class SparkBolt {
        double x, y, z, xo, yo, zo;
        double vx, vy, vz;
        final double floorY;
        final float width, lengthScale;
        final int rgb;
        int age = 0;
        final int maxAge;

        SparkBolt(double x, double y, double z, double vx, double vy, double vz, double floorY, float width, float lengthScale, int rgb, int maxAge) {
            this.x = this.xo = x;
            this.y = this.yo = y;
            this.z = this.zo = z;
            this.vx = vx;
            this.vy = vy;
            this.vz = vz;
            this.floorY = floorY;
            this.width = width;
            this.lengthScale = lengthScale;
            this.rgb = rgb;
            this.maxAge = maxAge;
        }
    }

    private static final class ImpactBurst {
        final double x, y, z;
        final float maxRingRadius;
        final float maxStarSize;
        final float tiltDeg;
        final float tiltYaw;
        final int primaryRgb;
        final int secondaryRgb;
        final boolean doubleRing;
        int age = 0;
        final int maxAge;

        ImpactBurst(double x, double y, double z, float maxRingRadius, float maxStarSize, float tiltDeg, float tiltYaw,
                    int primaryRgb, int secondaryRgb, boolean doubleRing, int maxAge) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.maxRingRadius = maxRingRadius;
            this.maxStarSize = maxStarSize;
            this.tiltDeg = tiltDeg;
            this.tiltYaw = tiltYaw;
            this.primaryRgb = primaryRgb;
            this.secondaryRgb = secondaryRgb;
            this.doubleRing = doubleRing;
            this.maxAge = maxAge;
        }
    }

    private static final class SlashArc {
        final double x, y, z;
        final float startAngle;
        final float arcSpan;
        final float radius;
        final float thickness;
        final float tiltDeg;
        final int primaryRgb;
        final int secondaryRgb;
        int age = 0;
        final int maxAge;

        SlashArc(double x, double y, double z, float startAngle, float arcSpan, float radius, float thickness,
                 float tiltDeg, int primaryRgb, int secondaryRgb, int maxAge) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.startAngle = startAngle;
            this.arcSpan = arcSpan;
            this.radius = radius;
            this.thickness = thickness;
            this.tiltDeg = tiltDeg;
            this.primaryRgb = primaryRgb;
            this.secondaryRgb = secondaryRgb;
            this.maxAge = maxAge;
        }
    }

    public static void spawnClash(double x, double y, double z, int primaryRgb, int secondaryRgb, boolean mega) {
        addBurst(new ImpactBurst(
                x, y, z,
                mega ? 1.55f : 0.92f,
                mega ? 1.05f : 0.62f,
                mega ? 22.0f : 8.0f,
                RNG.nextFloat() * 6.28f,
                mega ? primaryRgb : 0xFFB830,
                mega ? 0xFFF4B0 : secondaryRgb,
                mega,
                mega ? 11 : 8
        ));
        int count = mega ? 22 : 12;
        for (int i = 0; i < count; i++) {
            double ang = (Math.PI * 2.0 * i) / count + (RNG.nextDouble() - 0.5) * 0.35;
            double spd = (mega ? 0.22 : 0.14) + RNG.nextDouble() * (mega ? 0.22 : 0.14);
            double vy = (mega ? 0.12 : 0.08) + RNG.nextDouble() * (mega ? 0.18 : 0.12);
            int col = (i % 3 == 0) ? 0xFFF2A0 : ((i % 3 == 1) ? 0xFF9828 : primaryRgb);
            addSpark(new SparkBolt(x, y, z, Math.cos(ang) * spd, vy, Math.sin(ang) * spd,
                    y - 0.18, mega ? 0.024f : 0.018f, mega ? 1.65f : 1.35f, col, 6 + RNG.nextInt(5)));
        }
    }

    public static void spawnRimRebound(double x, double y, double z, double rx, double rz, int primaryRgb) {
        float wallYaw = (float) Math.atan2(rz, rx);
        addBurst(new ImpactBurst(x, y, z, 1.15f, 0.78f, 68.0f, wallYaw, 0xFF8820, 0xFFE870, false, 10));
        // Spray sparks tangentially along the stadium rim wall!
        double tx = -rz;
        double tz = rx;
        for (int i = 0; i < 16; i++) {
            double side = (i % 2 == 0 ? 1.0 : -1.0) * (0.12 + RNG.nextDouble() * 0.20);
            double inward = -(0.06 + RNG.nextDouble() * 0.16);
            double vy = 0.09 + RNG.nextDouble() * 0.16;
            int col = (i & 1) == 0 ? 0xFFAA28 : primaryRgb;
            addSpark(new SparkBolt(x, y, z, tx * side + rx * inward, vy, tz * side + rz * inward,
                    y - 0.18, 0.020f, 1.45f, col, 6 + RNG.nextInt(5)));
        }
    }

    public static void spawnBurstExplosion(double x, double y, double z, int primaryRgb, int secondaryRgb) {
        addBurst(new ImpactBurst(x, y + 0.08, z, 2.25f, 1.65f, 26.0f, RNG.nextFloat() * 6.28f, 0xFF5020, 0xFFE868, true, 16));
        addBurst(new ImpactBurst(x, y + 0.12, z, 1.75f, 1.15f, -34.0f, RNG.nextFloat() * 6.28f, primaryRgb, secondaryRgb, false, 14));
        for (int i = 0; i < 34; i++) {
            double ang = (Math.PI * 2.0 * i) / 34.0 + (RNG.nextDouble() - 0.5) * 0.2;
            double spd = 0.18 + RNG.nextDouble() * 0.30;
            double vy = 0.14 + RNG.nextDouble() * 0.28;
            int col = (i % 3 == 0) ? 0xFFF088 : ((i % 3 == 1) ? 0xFF5A20 : primaryRgb);
            addSpark(new SparkBolt(x, y + 0.05, z, Math.cos(ang) * spd, vy, Math.sin(ang) * spd,
                    y - 0.20, 0.028f, 1.85f, col, 8 + RNG.nextInt(7)));
        }
    }

    public static void spawnLaunchBlast(double x, double y, double z, double fx, double fz, int primaryRgb, int secondaryRgb, boolean perfect) {
        addBurst(new ImpactBurst(
                x, y, z,
                perfect ? 1.15f : 0.72f,
                perfect ? 0.88f : 0.52f,
                12.0f,
                (float) Math.atan2(fz, fx),
                perfect ? 0xFFD830 : primaryRgb,
                perfect ? 0xFFFFFF : secondaryRgb,
                perfect,
                perfect ? 10 : 7
        ));
        int count = perfect ? 20 : 12;
        for (int i = 0; i < count; i++) {
            double ang = (Math.PI * 2.0 * i) / count + (RNG.nextDouble() - 0.5) * 0.3;
            double radSpd = (perfect ? 0.16 : 0.10) + RNG.nextDouble() * 0.14;
            double vx = Math.cos(ang) * radSpd + fx * 0.12;
            double vz = Math.sin(ang) * radSpd + fz * 0.12;
            double vy = -0.08 - RNG.nextDouble() * 0.12;
            int col = (perfect && (i & 1) == 0) ? 0xFFE448 : primaryRgb;
            addSpark(new SparkBolt(x, y, z, vx, vy, vz, y - 0.95, 0.022f, 1.55f, col, 6 + RNG.nextInt(5)));
        }
    }

    public static void spawnSkillSlash(double x, double y, double z, float startAngle, float spinDir, float radius, int primaryRgb, int secondaryRgb) {
        addSlash(new SlashArc(
                x, y, z,
                startAngle,
                spinDir * 2.35f,
                radius,
                0.24f,
                (RNG.nextFloat() - 0.5f) * 24.0f,
                primaryRgb,
                secondaryRgb,
                7
        ));
    }

    public static void spawnSpinStealSparks(double x, double y, double z, int primaryRgb) {
        addBurst(new ImpactBurst(x, y, z, 0.88f, 0.52f, 6.0f, 0.0f, 0x38EE88, primaryRgb, false, 8));
        for (int i = 0; i < 10; i++) {
            double ang = (Math.PI * 2.0 * i) / 10.0;
            double spd = 0.08 + RNG.nextDouble() * 0.08;
            addSpark(new SparkBolt(x + Math.cos(ang) * 0.55, y + 0.06, z + Math.sin(ang) * 0.55,
                    -Math.cos(ang) * spd, 0.05 + RNG.nextDouble() * 0.06, -Math.sin(ang) * spd,
                    y - 0.18, 0.018f, 1.3f, (i & 1) == 0 ? 0x48FF98 : primaryRgb, 6 + RNG.nextInt(3)));
        }
    }

    public static void spawnResonanceEmber(int entityId, int tickCount, double x, double y, double z, int primaryRgb) {
        if (tickCount % 3 != 0) return;
        Integer prev = LAST_EMBER_TICK.get(entityId);
        if (prev != null && prev == tickCount) return;
        LAST_EMBER_TICK.put(entityId, tickCount);
        double ang = RNG.nextDouble() * Math.PI * 2.0;
        double r = 0.22 + RNG.nextDouble() * 0.24;
        addSpark(new SparkBolt(
                x + Math.cos(ang) * r, y + 0.08, z + Math.sin(ang) * r,
                (RNG.nextDouble() - 0.5) * 0.03, 0.12 + RNG.nextDouble() * 0.08, (RNG.nextDouble() - 0.5) * 0.03,
                y - 0.2, 0.016f, 1.35f, RNG.nextBoolean() ? 0xFFE048 : primaryRgb, 7 + RNG.nextInt(4)
        ));
    }

    private static void addSpark(SparkBolt s) {
        if (SPARKS.size() >= MAX_SPARKS) {
            SPARKS.removeFirst();
        }
        SPARKS.add(s);
    }

    private static void addBurst(ImpactBurst b) {
        if (BURSTS.size() >= MAX_BURSTS) {
            BURSTS.removeFirst();
        }
        BURSTS.add(b);
    }

    private static void addSlash(SlashArc sl) {
        if (SLASHES.size() >= MAX_SLASHES) {
            SLASHES.removeFirst();
        }
        SLASHES.add(sl);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            SPARKS.clear();
            BURSTS.clear();
            SLASHES.clear();
            LAST_EMBER_TICK.clear();
            lastLevelHash = 0;
            return;
        }
        int hash = System.identityHashCode(mc.level);
        if (hash != lastLevelHash) {
            SPARKS.clear();
            BURSTS.clear();
            SLASHES.clear();
            LAST_EMBER_TICK.clear();
            lastLevelHash = hash;
        }
        if (mc.isPaused()) {
            return;
        }

        Iterator<SparkBolt> si = SPARKS.iterator();
        while (si.hasNext()) {
            SparkBolt s = si.next();
            s.xo = s.x;
            s.yo = s.y;
            s.zo = s.z;
            s.vy -= 0.036;
            s.vx *= 0.92;
            s.vz *= 0.92;
            s.x += s.vx;
            s.y += s.vy;
            s.z += s.vz;
            if (s.y < s.floorY) {
                s.y = s.floorY;
                if (s.vy < -0.05) {
                    s.vy = -s.vy * 0.42;
                    s.vx *= 0.80;
                    s.vz *= 0.80;
                } else {
                    s.vy = 0.0;
                }
            }
            s.age++;
            if (s.age >= s.maxAge) {
                si.remove();
            }
        }

        Iterator<ImpactBurst> bi = BURSTS.iterator();
        while (bi.hasNext()) {
            ImpactBurst b = bi.next();
            b.age++;
            if (b.age >= b.maxAge) {
                bi.remove();
            }
        }

        Iterator<SlashArc> sli = SLASHES.iterator();
        while (sli.hasNext()) {
            SlashArc sl = sli.next();
            sl.age++;
            if (sl.age >= sl.maxAge) {
                sli.remove();
            }
        }
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        if (SPARKS.isEmpty() && BURSTS.isEmpty() && SLASHES.isEmpty()) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 camPos = event.getCamera().getPosition();
        Quaternionf camRot = event.getCamera().rotation();
        PoseStack ps = event.getPoseStack();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();

        ps.pushPose();
        ps.translate(-camPos.x, -camPos.y, -camPos.z);

        // Pass 1: Crisp Cel-Shaded Expanding Kinetic Shock-Rings
        if (!BURSTS.isEmpty()) {
            VertexConsumer ringVc = buf.getBuffer(BeyVfxRenderTypes.RING_CEL);
            Matrix4f mat = ps.last().pose();
            for (ImpactBurst b : BURSTS) {
                float t = Mth.clamp((b.age + pt) / b.maxAge, 0.0f, 1.0f);
                float inv = 1.0f - t;
                float ease = 1.0f - inv * inv * inv * inv * inv; // Punchy easeOutQuint!
                float alpha = Mth.clamp((1.0f - t) * 1.15f, 0.0f, 0.95f);
                float r1 = ((b.primaryRgb >> 16) & 0xFF) / 255.0f;
                float g1 = ((b.primaryRgb >> 8) & 0xFF) / 255.0f;
                float b1 = (b.primaryRgb & 0xFF) / 255.0f;
                float rad = 0.16f + ease * b.maxRingRadius;
                emitWorldTiltedDisc(mat, ringVc, b.x, b.y, b.z, rad, b.tiltDeg, b.tiltYaw + t * 0.45f, r1, g1, b1, alpha);
                if (b.doubleRing) {
                    float r2 = ((b.secondaryRgb >> 16) & 0xFF) / 255.0f;
                    float g2 = ((b.secondaryRgb >> 8) & 0xFF) / 255.0f;
                    float b2 = (b.secondaryRgb & 0xFF) / 255.0f;
                    emitWorldTiltedDisc(mat, ringVc, b.x, b.y + 0.04, b.z, rad * 0.72f, -b.tiltDeg * 0.8f, -b.tiltYaw, r2, g2, b2, alpha * 0.85f);
                }
            }
            buf.endBatch(BeyVfxRenderTypes.RING_CEL);
        }

        // Pass 2: World-Space Curved Cel-Shaded Anime Crescent Slash Arcs
        if (!SLASHES.isEmpty()) {
            VertexConsumer slashVc = buf.getBuffer(BeyVfxRenderTypes.RIBBON_CEL);
            Matrix4f mat = ps.last().pose();
            for (SlashArc sl : SLASHES) {
                float t = Mth.clamp((sl.age + pt) / sl.maxAge, 0.0f, 1.0f);
                float inv = 1.0f - t;
                float sweep = 1.0f - inv * inv * inv;
                float alpha = Mth.clamp((1.0f - t) * 1.25f, 0.0f, 0.95f);
                float r1 = ((sl.primaryRgb >> 16) & 0xFF) / 255.0f;
                float g1 = ((sl.primaryRgb >> 8) & 0xFF) / 255.0f;
                float b1 = (sl.primaryRgb & 0xFF) / 255.0f;
                float tiltRad = sl.tiltDeg * ((float) Math.PI / 180.0f);
                float sinT = Mth.sin(tiltRad);
                float cosT = Mth.cos(tiltRad);
                int segs = 10;
                float curSpan = sl.arcSpan * (0.35f + 0.65f * sweep);
                float headShift = sl.startAngle + sl.arcSpan * 0.35f * sweep;
                for (int i = 0; i < segs; i++) {
                    float f0 = (float) i / segs;
                    float f1 = (float) (i + 1) / segs;
                    float a0 = headShift + f0 * curSpan;
                    float a1 = headShift + f1 * curSpan;
                    float w0 = sl.thickness * Mth.sin(f0 * (float) Math.PI);
                    float w1 = sl.thickness * Mth.sin(f1 * (float) Math.PI);
                    float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
                    float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
                    float rIn0 = sl.radius - w0 * 0.45f, rOut0 = sl.radius + w0 * 0.55f;
                    float rIn1 = sl.radius - w1 * 0.45f, rOut1 = sl.radius + w1 * 0.55f;
                    emitTexQuad(mat, slashVc,
                            (float) sl.x + c0 * rIn0, (float) sl.y + s0 * rIn0 * sinT, (float) sl.z + s0 * rIn0 * cosT, f0, 0.0f, r1, g1, b1, alpha,
                            (float) sl.x + c0 * rOut0, (float) sl.y + s0 * rOut0 * sinT, (float) sl.z + s0 * rOut0 * cosT, f0, 1.0f, r1, g1, b1, alpha,
                            (float) sl.x + c1 * rOut1, (float) sl.y + s1 * rOut1 * sinT, (float) sl.z + s1 * rOut1 * cosT, f1, 1.0f, r1, g1, b1, alpha,
                            (float) sl.x + c1 * rIn1, (float) sl.y + s1 * rIn1 * sinT, (float) sl.z + s1 * rIn1 * cosT, f1, 0.0f, r1, g1, b1, alpha);
                }
            }
            buf.endBatch(BeyVfxRenderTypes.RIBBON_CEL);
        }

        // Pass 3: Punchy 4-6 Frame Anime Jagged Impact Starbursts (Cel-Shaded Outer + Razor White-Hot Core!)
        if (!BURSTS.isEmpty()) {
            VertexConsumer starCelVc = buf.getBuffer(BeyVfxRenderTypes.STARFLASH_CEL);
            for (ImpactBurst b : BURSTS) {
                float starT = (b.age + pt) / Math.min(6.0f, b.maxAge * 0.55f);
                if (starT >= 1.0f) continue;
                float pop = starT < 0.22f ? (starT / 0.22f) : (1.0f - (starT - 0.22f) / 0.78f);
                float sz = b.maxStarSize * (0.45f + 0.65f * pop);
                float r1 = ((b.primaryRgb >> 16) & 0xFF) / 255.0f;
                float g1 = ((b.primaryRgb >> 8) & 0xFF) / 255.0f;
                float b1 = (b.primaryRgb & 0xFF) / 255.0f;
                emitWorldBillboard(ps, starCelVc, camRot, b.x, b.y, b.z, sz, b.tiltYaw + starT * 0.3f, r1, g1, b1, Mth.clamp(pop * 1.15f, 0.0f, 1.0f));
            }
            buf.endBatch(BeyVfxRenderTypes.STARFLASH_CEL);

            VertexConsumer starAddVc = buf.getBuffer(BeyVfxRenderTypes.STARFLASH_ADD);
            for (ImpactBurst b : BURSTS) {
                float starT = (b.age + pt) / Math.min(4.5f, b.maxAge * 0.45f);
                if (starT >= 1.0f) continue;
                float pop = starT < 0.20f ? (starT / 0.20f) : (1.0f - (starT - 0.20f) / 0.80f);
                float sz = b.maxStarSize * 0.60f * (0.50f + 0.55f * pop);
                emitWorldBillboard(ps, starAddVc, camRot, b.x, b.y, b.z, sz, -b.tiltYaw, 1.0f, 1.0f, 0.94f, pop);
            }
            buf.endBatch(BeyVfxRenderTypes.STARFLASH_ADD);
        }

        // Pass 4: Real 3D Ballistic Velocity-Stretched Metal Sparks (oriented cleanly around velocity x viewDir!)
        if (!SPARKS.isEmpty()) {
            VertexConsumer sparkVc = buf.getBuffer(BeyVfxRenderTypes.SPARK_ADD);
            Matrix4f mat = ps.last().pose();
            for (SparkBolt s : SPARKS) {
                float t = Mth.clamp((s.age + pt) / s.maxAge, 0.0f, 1.0f);
                float alpha = (1.0f - t) * (1.0f - t * 0.4f);
                double sx = Mth.lerp(pt, s.xo, s.x);
                double sy = Mth.lerp(pt, s.yo, s.y);
                double sz = Mth.lerp(pt, s.zo, s.z);

                double vLen = Math.sqrt(s.vx * s.vx + s.vy * s.vy + s.vz * s.vz);
                if (vLen < 0.008) continue;
                double dx = s.vx / vLen;
                double dy = s.vy / vLen;
                double dz = s.vz / vLen;

                // Cross(velDir, toCam) -> razor-sharp camera-aligned needle width!
                double cx = camPos.x - sx;
                double cy = camPos.y - sy;
                double cz = camPos.z - sz;
                double px = dy * cz - dz * cy;
                double py = dz * cx - dx * cz;
                double pz = dx * cy - dy * cx;
                double pLen = Math.sqrt(px * px + py * py + pz * pz);
                if (pLen < 1e-4) continue;
                float hw = s.width * (1.0f - t * 0.45f);
                float wx = (float) (px / pLen * hw);
                float wy = (float) (py / pLen * hw);
                float wz = (float) (pz / pLen * hw);

                double tailLen = Math.min(0.45, Math.max(0.08, vLen * s.lengthScale * 1.45));
                float hx = (float) sx, hy = (float) sy, hz = (float) sz;
                float tx = (float) (sx - dx * tailLen);
                float ty = (float) (sy - dy * tailLen);
                float tz = (float) (sz - dz * tailLen);

                float r = ((s.rgb >> 16) & 0xFF) / 255.0f;
                float g = ((s.rgb >> 8) & 0xFF) / 255.0f;
                float b = (s.rgb & 0xFF) / 255.0f;

                emitTexQuad(mat, sparkVc,
                        hx - wx, hy - wy, hz - wz, 0.05f, 0.36f, 1.0f, 0.98f, 0.85f, alpha,
                        hx + wx, hy + wy, hz + wz, 0.05f, 0.64f, 1.0f, 0.98f, 0.85f, alpha,
                        tx + wx * 0.2f, ty + wy * 0.2f, tz + wz * 0.2f, 0.60f, 0.64f, r, g, b, alpha * 0.25f,
                        tx - wx * 0.2f, ty - wy * 0.2f, tz - wz * 0.2f, 0.60f, 0.36f, r, g, b, alpha * 0.25f);
            }
            buf.endBatch(BeyVfxRenderTypes.SPARK_ADD);
        }

        ps.popPose();
    }

    private static void emitWorldBillboard(
            PoseStack ps, VertexConsumer vc, Quaternionf camRot,
            double x, double y, double z, float halfSize, float rollRad,
            float r, float g, float b, float alpha
    ) {
        ps.pushPose();
        ps.translate(x, y, z);
        ps.mulPose(camRot);
        ps.mulPose(Axis.ZP.rotation(rollRad));
        Matrix4f bm = ps.last().pose();
        emitTexQuad(bm, vc,
                -halfSize, -halfSize, 0.0f, 0.0f, 0.0f, r, g, b, alpha,
                halfSize, -halfSize, 0.0f, 1.0f, 0.0f, r, g, b, alpha,
                halfSize, halfSize, 0.0f, 1.0f, 1.0f, r, g, b, alpha,
                -halfSize, halfSize, 0.0f, 0.0f, 1.0f, r, g, b, alpha);
        ps.popPose();
    }

    private static void emitWorldTiltedDisc(
            Matrix4f mat, VertexConsumer vc,
            double x, double y, double z, float radius, float tiltDeg, float rotRad,
            float r, float g, float b, float alpha
    ) {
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
                (float) x + x0, (float) y + z0 * sinT, (float) z + z0 * cosT, 0.0f, 0.0f, r, g, b, alpha,
                (float) x + x1, (float) y + z1 * sinT, (float) z + z1 * cosT, 1.0f, 0.0f, r, g, b, alpha,
                (float) x + x2, (float) y + z2 * sinT, (float) z + z2 * cosT, 1.0f, 1.0f, r, g, b, alpha,
                (float) x + x3, (float) y + z3 * sinT, (float) z + z3 * cosT, 0.0f, 1.0f, r, g, b, alpha);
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

    private BeyWorldVfxManager() {}
}
