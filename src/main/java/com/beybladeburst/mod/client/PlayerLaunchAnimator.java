package com.beybladeburst.mod.client;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.item.LauncherItem;
import com.beybladeburst.mod.registry.BeybladeCatalog;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Anime Player Launching Animation & Textured Additive 3D Launch Sparks!
 *   - While charging (Hold Shift + Right-Click): progressive forward Blader crouch + torso wind-up twist
 *     + feathered spinning 3D charge halo, crackling plasma sparks & PERFECT white-gold billboard flare.
 *   - On Release ("LET IT RIP!!"): 14-tick explosive forward whip follow-through pose + camera-facing lens starflash
 *     + scrolling plasma ripcord slash + 8..16 feathered 3D spark streaks + easeOutQuart shockwave ring!
 */
@EventBusSubscriber(modid = BeybladeBurstMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class PlayerLaunchAnimator {
    public static final int RELEASE_DURATION_TICKS = 14;

    public static final class LaunchAnimState {
        public int age = 0;
        public final int primaryRgb;
        public final int secondaryRgb;
        public final int gradeOrdinal;

        LaunchAnimState(int primaryRgb, int secondaryRgb, int gradeOrdinal) {
            this.primaryRgb = primaryRgb;
            this.secondaryRgb = secondaryRgb;
            this.gradeOrdinal = gradeOrdinal;
        }
    }

    private static final Map<Integer, LaunchAnimState> ACTIVE_LAUNCHES = new HashMap<>();
    private static boolean pushedLaunchPose = false;

    public static void triggerLaunch(int entityId, int primaryRgb, int secondaryRgb, byte gradeOrdinal) {
        ACTIVE_LAUNCHES.put(entityId, new LaunchAnimState(primaryRgb, secondaryRgb, gradeOrdinal));
    }

    public static LaunchAnimState getLaunchState(LivingEntity entity) {
        return entity != null ? ACTIVE_LAUNCHES.get(entity.getId()) : null;
    }

    public static boolean isInReleaseWhip(LivingEntity entity) {
        LaunchAnimState st = getLaunchState(entity);
        return st != null && st.age < 10;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        if (ACTIVE_LAUNCHES.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<Integer, LaunchAnimState>> it = ACTIVE_LAUNCHES.entrySet().iterator();
        while (it.hasNext()) {
            LaunchAnimState st = it.next().getValue();
            st.age++;
            if (st.age >= RELEASE_DURATION_TICKS) {
                it.remove();
            }
        }
    }

    @SubscribeEvent
    public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        pushedLaunchPose = false;
        Player player = event.getEntity();
        float pt = event.getPartialTick();

        ItemStack main = player.getMainHandItem();
        boolean holdingLauncher = main.getItem() instanceof LauncherItem;
        int chargeTicks = holdingLauncher ? LauncherItem.getActiveChargeTicks(player, main) : 0;
        LaunchAnimState release = getLaunchState(player);

        if (chargeTicks <= 0 && release == null) {
            return;
        }

        float bodyYaw = Mth.lerp(pt, player.yBodyRotO, player.yBodyRot);
        PoseStack ps = event.getPoseStack();
        ps.pushPose();
        pushedLaunchPose = true;

        ps.mulPose(Axis.YP.rotationDegrees(-bodyYaw));
        if (chargeTicks > 0) {
            float pull = Math.min(1.0f, (chargeTicks + pt) / 36.0f);
            float tremor = (chargeTicks >= 33 && chargeTicks <= 41)
                    ? Mth.sin((player.tickCount + pt) * 3.2f) * 1.4f
                    : 0.0f;
            ps.translate(0.0, -0.07 * pull, 0.08 * pull);
            ps.mulPose(Axis.XP.rotationDegrees(15.0f * pull + tremor));
            ps.mulPose(Axis.YP.rotationDegrees(-14.0f * pull));
        } else if (release != null) {
            float t = Mth.clamp((release.age + pt) / (float) RELEASE_DURATION_TICKS, 0.0f, 1.0f);
            float snap = t < 0.25f ? (t / 0.25f) : (1.0f - (t - 0.25f) / 0.75f);
            float ease = snap * snap;
            float gradeBoost = release.gradeOrdinal == LauncherItem.LaunchGrade.PERFECT.ordinal() ? 1.35f : 1.0f;
            ps.translate(0.0, -0.09 * ease, 0.14 * ease * gradeBoost);
            ps.mulPose(Axis.XP.rotationDegrees(22.0f * ease * gradeBoost));
            ps.mulPose(Axis.YP.rotationDegrees(18.0f * ease * gradeBoost));
        }
        ps.mulPose(Axis.YP.rotationDegrees(bodyYaw));
    }

    @SubscribeEvent
    public static void onRenderPlayerPost(RenderPlayerEvent.Post event) {
        PoseStack ps = event.getPoseStack();
        if (pushedLaunchPose) {
            ps.popPose();
            pushedLaunchPose = false;
        }

        Player player = event.getEntity();
        float pt = event.getPartialTick();
        ItemStack main = player.getMainHandItem();
        boolean holdingLauncher = main.getItem() instanceof LauncherItem;
        int chargeTicks = holdingLauncher ? LauncherItem.getActiveChargeTicks(player, main) : 0;
        LaunchAnimState release = getLaunchState(player);

        if (chargeTicks <= 0 && release == null) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (player == mc.player && mc.options.getCameraType().isFirstPerson()) {
            return;
        }

        float bodyYaw = Mth.lerp(pt, player.yBodyRotO, player.yBodyRot);
        float radYaw = (bodyYaw + 90.0f) * ((float) Math.PI / 180.0f);
        float fx = Mth.cos(radYaw);
        float fz = Mth.sin(radYaw);
        float rx = -fz;
        float rz = fx;

        float handX = fx * 0.78f + rx * 0.24f;
        float handY = player.isCrouching() ? 1.02f : 1.18f;
        float handZ = fz * 0.78f + rz * 0.24f;

        MultiBufferSource buf = event.getMultiBufferSource();
        Quaternionf camRot = mc.getEntityRenderDispatcher().cameraOrientation();
        float time = player.tickCount + pt;

        ps.pushPose();
        ps.translate(handX, handY, handZ);

        if (chargeTicks > 0) {
            String loadedId = LauncherItem.getLoadedBeybladeId(main);
            BeybladeCatalog.BeybladeSpec spec = loadedId != null ? BeybladeCatalog.getOrDefault(loadedId) : BeybladeCatalog.ALL.getFirst();
            boolean perfect = chargeTicks >= 33 && chargeTicks <= 41;
            boolean strong = chargeTicks >= 25;
            int rgb1 = perfect ? 0xFFE844 : spec.primaryTrailRgb();
            int rgb2 = perfect ? 0xFFFFFF : spec.secondaryTrailRgb();
            float pull = Mth.clamp((chargeTicks + pt) / 36.0f, 0.1f, 1.0f);
            renderProngChargeEffects(ps, buf, camRot, time, pull, strong, perfect, rgb1, rgb2);
        } else if (release != null) {
            float t = Mth.clamp((release.age + pt) / (float) RELEASE_DURATION_TICKS, 0.0f, 1.0f);
            boolean perfect = release.gradeOrdinal == LauncherItem.LaunchGrade.PERFECT.ordinal();
            boolean strong = perfect || release.gradeOrdinal == LauncherItem.LaunchGrade.STRONG.ordinal();
            renderReleaseSparks3D(ps, buf, camRot, t, time, fx, fz, rx, rz, perfect, strong, release.primaryRgb, release.secondaryRgb);
        }

        ps.popPose();
    }

    /**
     * Shared textured additive 3D charge halo + crackling sparks + PERFECT billboard lens starflash!
     */
    public static void renderProngChargeEffects(
            PoseStack ps,
            MultiBufferSource buf,
            Quaternionf camRot,
            float time,
            float pull,
            boolean strong,
            boolean perfect,
            int primaryRgb,
            int secondaryRgb
    ) {
        Matrix4f mat = ps.last().pose();
        float r1 = ((primaryRgb >> 16) & 0xFF) / 255.0f;
        float g1 = ((primaryRgb >> 8) & 0xFF) / 255.0f;
        float b1 = (primaryRgb & 0xFF) / 255.0f;
        float r2 = ((secondaryRgb >> 16) & 0xFF) / 255.0f;
        float g2 = ((secondaryRgb >> 8) & 0xFF) / 255.0f;
        float b2 = (secondaryRgb & 0xFF) / 255.0f;

        float ringRad = (0.58f - 0.22f * pull) + (perfect ? 0.06f * Mth.sin(time * 2.2f) : 0.0f);
        float alpha = 0.42f + 0.50f * pull;
        emitShockwaveDisc(mat, buf.getBuffer(BeyVfxRenderTypes.SHOCKWAVE_RING), 0.0f, ringRad, time * 0.8f, r1, g1, b1, alpha);

        if (camRot != null && (strong || perfect)) {
            float flashSize = perfect ? (0.52f + 0.14f * Mth.sin(time * 2.6f)) : 0.28f;
            emitBillboardFlash(ps, buf.getBuffer(BeyVfxRenderTypes.IMPACT_STARFLASH), camRot,
                    flashSize, time * 0.4f, r1, g1, b1, perfect ? 0.92f : 0.55f);
            if (perfect) {
                emitBillboardFlash(ps, buf.getBuffer(BeyVfxRenderTypes.IMPACT_STARFLASH), camRot,
                        flashSize * 0.65f, -time * 0.55f, 1.0f, 1.0f, 1.0f, 0.95f);
            }
        }

        VertexConsumer ribVc = buf.getBuffer(BeyVfxRenderTypes.ENERGY_RIBBON);
        int sparks = perfect ? 10 : (strong ? 6 : 3);
        int seed = (int) (time * 1.2f);
        for (int i = 0; i < sparks; i++) {
            float ang = seed * 1.91f + i * ((float) Math.PI * 2.0f / sparks);
            float elev = Mth.sin(seed * 2.3f + i * 1.4f) * 0.25f;
            float len = (perfect ? 0.48f : 0.30f) * (0.65f + 0.35f * Mth.sin(time * 1.7f + i));
            float cx = Mth.cos(ang);
            float cz = Mth.sin(ang);
            float px = -cz * 0.045f;
            float pz = cx * 0.045f;
            float rIn = 0.08f;
            emitTexQuad(mat, ribVc,
                    cx * rIn - px, elev * 0.3f, cz * rIn - pz, 0.0f, 0.0f, r2, g2, b2, alpha,
                    cx * rIn + px, elev * 0.3f, cz * rIn + pz, 0.0f, 1.0f, r2, g2, b2, alpha,
                    cx * (rIn + len) + px * 0.2f, elev, cz * (rIn + len) + pz * 0.2f, 1.0f, 1.0f, r1, g1, b1, 0.0f,
                    cx * (rIn + len) - px * 0.2f, elev, cz * (rIn + len) - pz * 0.2f, 1.0f, 0.0f, r1, g1, b1, 0.0f);
        }
    }

    /**
     * Shared textured explosive release sparks, easeOutQuart shockwave rings, ripcord plasma slash & starflash!
     */
    public static void renderReleaseSparks3D(
            PoseStack ps,
            MultiBufferSource buf,
            Quaternionf camRot,
            float t,
            float time,
            float fx, float fz,
            float rx, float rz,
            boolean perfect,
            boolean strong,
            int primaryRgb,
            int secondaryRgb
    ) {
        float fade = (1.0f - t) * (1.0f - t);
        if (fade <= 0.02f) {
            return;
        }
        float inv = 1.0f - t;
        float ease = 1.0f - inv * inv * inv * inv;

        Matrix4f mat = ps.last().pose();
        float r1 = perfect ? 1.0f : ((primaryRgb >> 16) & 0xFF) / 255.0f;
        float g1 = perfect ? 0.86f : ((primaryRgb >> 8) & 0xFF) / 255.0f;
        float b1 = perfect ? 0.24f : (primaryRgb & 0xFF) / 255.0f;
        float r2 = ((secondaryRgb >> 16) & 0xFF) / 255.0f;
        float g2 = ((secondaryRgb >> 8) & 0xFF) / 255.0f;
        float b2 = (secondaryRgb & 0xFF) / 255.0f;

        // 1. Feathered easeOutQuart 3D launch shockwave ring(s)!
        VertexConsumer ringVc = buf.getBuffer(BeyVfxRenderTypes.SHOCKWAVE_RING);
        float ringR = 0.20f + ease * (perfect ? 1.35f : 0.90f);
        emitShockwaveDisc(mat, ringVc, -0.10f * ease, ringR, time * 0.5f, r1, g1, b1, fade * 0.95f);
        if (perfect) {
            emitShockwaveDisc(mat, ringVc, -0.18f * ease, ringR * 0.74f, -time * 0.6f, 1.0f, 1.0f, 0.88f, fade * 0.90f);
        }

        // 2. Blinding anime camera-facing billboard starflash on release frame 0..6!
        if (camRot != null && t < 0.45f) {
            float ft = t / 0.45f;
            float ff = (1.0f - ft) * (1.0f - ft);
            VertexConsumer flashVc = buf.getBuffer(BeyVfxRenderTypes.IMPACT_STARFLASH);
            float sz = (perfect ? 1.25f : 0.78f) * (0.55f + 0.65f * ease);
            emitBillboardFlash(ps, flashVc, camRot, sz, time * 0.35f, r1, g1, b1, ff);
            emitBillboardFlash(ps, flashVc, camRot, sz * 0.62f, -time * 0.45f, 1.0f, 1.0f, 1.0f, ff);
        }

        // 3. Textured scrolling plasma Ripcord Energy Slash Beam!
        VertexConsumer ribVc = buf.getBuffer(BeyVfxRenderTypes.ENERGY_RIBBON);
        float slashLen = (perfect ? 1.45f : 0.96f) * ease;
        float slashW = (perfect ? 0.16f : 0.10f) * fade;
        float uOff = -time * 0.35f;
        emitTexQuad(mat, ribVc,
                -rx * slashLen, 0.04f - slashW * 0.5f, -rz * slashLen, uOff, 0.0f, r1, g1, b1, 0.0f,
                rx * slashLen * 0.35f, -0.02f - slashW * 0.5f, rz * slashLen * 0.35f, uOff + 1.5f, 0.0f, 1.0f, 1.0f, 1.0f, fade,
                rx * slashLen * 0.35f, -0.02f + slashW * 0.5f, rz * slashLen * 0.35f, uOff + 1.5f, 1.0f, r2, g2, b2, fade,
                -rx * slashLen, 0.04f + slashW * 0.5f, -rz * slashLen, uOff, 1.0f, r1, g1, b1, 0.0f);

        // 4. Flying textured tapered 3D launch spark streaks!
        int sparkCount = perfect ? 16 : (strong ? 12 : 8);
        for (int i = 0; i < sparkCount; i++) {
            float ang = i * ((float) Math.PI * 2.0f / sparkCount) + 0.35f;
            float spread = 0.55f + (i % 3) * 0.25f;
            float dx = Mth.cos(ang) * spread + fx * 0.55f;
            float dz = Mth.sin(ang) * spread + fz * 0.55f;
            float dy = -0.35f - (i % 4) * 0.14f;
            float dist0 = ease * (perfect ? 1.25f : 0.88f);
            float streak = (perfect ? 0.44f : 0.30f) * (1.0f - t * 0.45f);
            float dist1 = dist0 + streak;

            float sx = -dz * 0.042f;
            float sz = dx * 0.042f;
            float cr = (i & 1) == 0 ? 1.0f : r1;
            float cg = (i & 1) == 0 ? 0.96f : g1;
            float cb = (i & 1) == 0 ? 0.65f : b1;

            emitTexQuad(mat, ribVc,
                    dx * dist0 - sx, dy * dist0, dz * dist0 - sz, 0.0f, 0.0f, cr, cg, cb, fade,
                    dx * dist0 + sx, dy * dist0, dz * dist0 + sz, 0.0f, 1.0f, cr, cg, cb, fade,
                    dx * dist1 + sx * 0.2f, dy * dist1, dz * dist1 + sz * 0.2f, 1.0f, 1.0f, r2, g2, b2, 0.0f,
                    dx * dist1 - sx * 0.2f, dy * dist1, dz * dist1 - sz * 0.2f, 1.0f, 0.0f, r2, g2, b2, 0.0f);
        }
    }

    private static void emitBillboardFlash(
            PoseStack ps,
            VertexConsumer vc,
            Quaternionf camRot,
            float halfSize,
            float rollRad,
            float r, float g, float b, float alpha
    ) {
        ps.pushPose();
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

    private static void emitShockwaveDisc(
            Matrix4f mat,
            VertexConsumer vc,
            float y,
            float radius,
            float rotRad,
            float r, float g, float b, float alpha
    ) {
        float c = Mth.cos(rotRad) * radius;
        float s = Mth.sin(rotRad) * radius;
        emitTexQuad(mat, vc,
                -c - s, y, -s + c, 0.0f, 0.0f, r, g, b, alpha,
                c - s, y, s + c, 1.0f, 0.0f, r, g, b, alpha,
                c + s, y, s - c, 1.0f, 1.0f, r, g, b, alpha,
                -c + s, y, -s - c, 0.0f, 1.0f, r, g, b, alpha);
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

    private PlayerLaunchAnimator() {}
}
