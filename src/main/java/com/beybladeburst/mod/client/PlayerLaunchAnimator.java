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
import net.minecraft.world.entity.Entity;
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
 * Anime Player Launching Posture & World-Space Ballistic Launch Sparks!
 *   - While charging (Hold Shift + Right-Click): progressive forward Blader crouch + torso wind-up twist
 *     + crisp cel-shaded contracting charge ring & sharp PERFECT starflash on the launcher prongs.
 *   - On Release ("LET IT RIP!!"): 14-tick explosive forward whip follow-through pose + real world-space
 *     ballistic metallic sparks & jagged anime launch flash spawned via BeyWorldVfxManager!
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
        // Spawn real world-space ballistic 3D launch sparks right at the player's launcher prongs!
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            Entity ent = mc.level.getEntity(entityId);
            if (ent instanceof Player player) {
                float radYaw = (player.yBodyRot + 90.0f) * ((float) Math.PI / 180.0f);
                double fx = Math.cos(radYaw);
                double fz = Math.sin(radYaw);
                double rx = -fz;
                double rz = fx;
                double hx = player.getX() + fx * 0.78 + rx * 0.24;
                double hy = player.getY() + (player.isCrouching() ? 1.02 : 1.18);
                double hz = player.getZ() + fz * 0.78 + rz * 0.24;
                boolean perfect = gradeOrdinal == LauncherItem.LaunchGrade.PERFECT.ordinal();
                BeyWorldVfxManager.spawnLaunchBlast(hx, hy, hz, fx, fz, primaryRgb, secondaryRgb, perfect);
            }
        }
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
        if (chargeTicks <= 0) {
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

        String loadedId = LauncherItem.getLoadedBeybladeId(main);
        BeybladeCatalog.BeybladeSpec spec = loadedId != null ? BeybladeCatalog.getOrDefault(loadedId) : BeybladeCatalog.ALL.getFirst();
        boolean perfect = chargeTicks >= 33 && chargeTicks <= 41;
        boolean strong = chargeTicks >= 25;
        int rgb1 = perfect ? 0xFFE030 : spec.primaryTrailRgb();
        int rgb2 = perfect ? 0xFFFFFF : spec.secondaryTrailRgb();
        float pull = Mth.clamp((chargeTicks + pt) / 36.0f, 0.1f, 1.0f);

        ps.pushPose();
        ps.translate(handX, handY, handZ);
        renderProngChargeEffects(ps, event.getMultiBufferSource(), mc.getEntityRenderDispatcher().cameraOrientation(),
                player.tickCount + pt, pull, strong, perfect, rgb1, rgb2);
        ps.popPose();
    }

    /**
     * Crisp cel-shaded contracting charge ring + sharp PERFECT starflash (used in both 1st & 3rd person!).
     */
    public static void renderProngChargeEffects(
            PoseStack ps, MultiBufferSource buf, Quaternionf camRot,
            float time, float pull, boolean strong, boolean perfect,
            int primaryRgb, int secondaryRgb
    ) {
        Matrix4f mat = ps.last().pose();
        float r1 = ((primaryRgb >> 16) & 0xFF) / 255.0f;
        float g1 = ((primaryRgb >> 8) & 0xFF) / 255.0f;
        float b1 = (primaryRgb & 0xFF) / 255.0f;

        float ringRad = (0.50f - 0.18f * pull) + (perfect ? 0.05f * Mth.sin(time * 2.4f) : 0.0f);
        emitCelRing(mat, buf.getBuffer(BeyVfxRenderTypes.RING_CEL), 0.0f, ringRad, time * 0.65f, r1, g1, b1, 0.55f + 0.35f * pull);

        if (camRot != null && (strong || perfect)) {
            float sz = perfect ? (0.42f + 0.10f * Mth.sin(time * 2.6f)) : 0.24f;
            emitBillboard(ps, buf.getBuffer(BeyVfxRenderTypes.STARFLASH_CEL), camRot, sz, time * 0.35f, r1, g1, b1, perfect ? 0.95f : 0.65f);
            if (perfect) {
                emitBillboard(ps, buf.getBuffer(BeyVfxRenderTypes.STARFLASH_ADD), camRot, sz * 0.60f, -time * 0.5f, 1.0f, 1.0f, 0.92f, 0.95f);
            }
        }
    }

    /**
     * Crisp 1st-person release flash right off the prongs (world-space ballistic sparks handle the flying streaks!).
     */
    public static void renderReleaseSparks3D(
            PoseStack ps, MultiBufferSource buf, Quaternionf camRot,
            float t, float time, float fx, float fz, float rx, float rz,
            boolean perfect, boolean strong, int primaryRgb, int secondaryRgb
    ) {
        if (t >= 0.65f) {
            return;
        }
        float nt = t / 0.65f;
        float inv = 1.0f - nt;
        float ease = 1.0f - inv * inv * inv * inv;
        float alpha = 1.0f - nt;

        float r1 = perfect ? 1.0f : ((primaryRgb >> 16) & 0xFF) / 255.0f;
        float g1 = perfect ? 0.84f : ((primaryRgb >> 8) & 0xFF) / 255.0f;
        float b1 = perfect ? 0.20f : (primaryRgb & 0xFF) / 255.0f;

        emitCelRing(ps.last().pose(), buf.getBuffer(BeyVfxRenderTypes.RING_CEL),
                -0.06f * ease, 0.18f + ease * (perfect ? 0.85f : 0.58f), time * 0.45f, r1, g1, b1, alpha * 0.92f);

        if (camRot != null && nt < 0.55f) {
            float ft = nt / 0.55f;
            float sz = (perfect ? 0.85f : 0.55f) * (0.55f + 0.50f * (1.0f - ft));
            emitBillboard(ps, buf.getBuffer(BeyVfxRenderTypes.STARFLASH_CEL), camRot, sz, time * 0.35f, r1, g1, b1, 1.0f - ft);
            emitBillboard(ps, buf.getBuffer(BeyVfxRenderTypes.STARFLASH_ADD), camRot, sz * 0.55f, -time * 0.45f, 1.0f, 1.0f, 0.95f, 1.0f - ft);
        }
    }

    private static void emitBillboard(
            PoseStack ps, VertexConsumer vc, Quaternionf camRot,
            float halfSize, float rollRad, float r, float g, float b, float alpha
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

    private static void emitCelRing(
            Matrix4f mat, VertexConsumer vc,
            float y, float radius, float rotRad,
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

    private PlayerLaunchAnimator() {}
}
