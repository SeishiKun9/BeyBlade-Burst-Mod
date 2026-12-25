package com.beybladeburst.mod.client;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.item.LauncherItem;
import com.beybladeburst.mod.registry.BeybladeCatalog;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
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

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Anime Player Launching Animation & 3D Non-Particle Launch Sparks!
 *   - While charging (Hold Shift + Right-Click): progressive forward Blader crouch + torso wind-up twist
 *     + spinning 3D glowing charge halo & crackling sparks around the launcher prongs (golden-white at PERFECT!).
 *   - On Release ("LET IT RIP!!"): 14-tick explosive forward whip follow-through pose + 3D Ripcord Energy Slash
 *     + 8..16 flying tapered 3D spark blades + expanding launch shockwave ring visible to all players!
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

        // Rotate into the player's facing frame, apply anime crouch/lean & ripcord torso twist, then rotate back!
        ps.mulPose(Axis.YP.rotationDegrees(-bodyYaw));
        if (chargeTicks > 0) {
            float pull = Math.min(1.0f, (chargeTicks + pt) / 36.0f);
            float tremor = (chargeTicks >= 33 && chargeTicks <= 41)
                    ? Mth.sin((player.tickCount + pt) * 3.2f) * 1.4f
                    : 0.0f;
            // Forward anime Blader lean + shoulder coil-back twist while pulling the string
            ps.translate(0.0, -0.07 * pull, 0.08 * pull);
            ps.mulPose(Axis.XP.rotationDegrees(15.0f * pull + tremor));
            ps.mulPose(Axis.YP.rotationDegrees(-14.0f * pull));
        } else if (release != null) {
            float t = Mth.clamp((release.age + pt) / (float) RELEASE_DURATION_TICKS, 0.0f, 1.0f);
            // Snappy explosive whip snap forward -> smooth ease back to upright!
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

        // Skip rendering 3rd-person sparks right inside the local player's eyes in 1st person (LauncherItemRenderer renders 1st-person prong sparks!)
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

        // World-relative point right at the extended launcher prongs in front of the player
        float handX = fx * 0.78f + rx * 0.24f;
        float handY = player.isCrouching() ? 1.02f : 1.18f;
        float handZ = fz * 0.78f + rz * 0.24f;

        MultiBufferSource buf = event.getMultiBufferSource();
        VertexConsumer vc = buf.getBuffer(RenderType.lightning());
        float time = player.tickCount + pt;

        ps.pushPose();
        ps.translate(handX, handY, handZ);
        Matrix4f mat = ps.last().pose();

        if (chargeTicks > 0) {
            String loadedId = LauncherItem.getLoadedBeybladeId(main);
            BeybladeCatalog.BeybladeSpec spec = loadedId != null ? BeybladeCatalog.getOrDefault(loadedId) : BeybladeCatalog.ALL.getFirst();
            boolean perfect = chargeTicks >= 33 && chargeTicks <= 41;
            boolean strong = chargeTicks >= 25;
            int rgb1 = perfect ? 0xFFE844 : spec.primaryTrailRgb();
            int rgb2 = perfect ? 0xFFFFFF : spec.secondaryTrailRgb();
            float pull = Mth.clamp((chargeTicks + pt) / 36.0f, 0.1f, 1.0f);
            renderProngChargeEffects(mat, vc, time, pull, strong, perfect, rgb1, rgb2);
        } else if (release != null) {
            float t = Mth.clamp((release.age + pt) / (float) RELEASE_DURATION_TICKS, 0.0f, 1.0f);
            boolean perfect = release.gradeOrdinal == LauncherItem.LaunchGrade.PERFECT.ordinal();
            boolean strong = perfect || release.gradeOrdinal == LauncherItem.LaunchGrade.STRONG.ordinal();
            renderReleaseSparks3D(mat, vc, t, time, fx, fz, rx, rz, perfect, strong, release.primaryRgb, release.secondaryRgb);
        }

        ps.popPose();
    }

    /**
     * Shared 3D glowing charge halo + crackling sparks (used by BOTH 3rd-person player & 1st-person LauncherItemRenderer!).
     */
    public static void renderProngChargeEffects(
            Matrix4f mat,
            VertexConsumer vc,
            float time,
            float pull,
            boolean strong,
            boolean perfect,
            int primaryRgb,
            int secondaryRgb
    ) {
        float r1 = ((primaryRgb >> 16) & 0xFF) / 255.0f;
        float g1 = ((primaryRgb >> 8) & 0xFF) / 255.0f;
        float b1 = (primaryRgb & 0xFF) / 255.0f;
        float r2 = ((secondaryRgb >> 16) & 0xFF) / 255.0f;
        float g2 = ((secondaryRgb >> 8) & 0xFF) / 255.0f;
        float b2 = (secondaryRgb & 0xFF) / 255.0f;

        // Contracting spinning 3D charge ring around the loaded Beyblade!
        float ringRad = (0.48f - 0.18f * pull) + (perfect ? 0.05f * Mth.sin(time * 2.2f) : 0.0f);
        float alpha = 0.35f + 0.50f * pull;
        emitRing(mat, vc, 0.0f, ringRad - 0.05f, ringRad + 0.04f, r1, g1, b1, alpha, 16, time * 0.8f);

        // Crackling 3D launch sparks snapping outward as charge builds!
        int sparks = perfect ? 10 : (strong ? 6 : 3);
        int seed = (int) (time * 1.2f);
        for (int i = 0; i < sparks; i++) {
            float ang = seed * 1.91f + i * ((float) Math.PI * 2.0f / sparks);
            float elev = Mth.sin(seed * 2.3f + i * 1.4f) * 0.25f;
            float len = (perfect ? 0.44f : 0.26f) * (0.65f + 0.35f * Mth.sin(time * 1.7f + i));
            float cx = Mth.cos(ang);
            float cz = Mth.sin(ang);
            float px = -cz * 0.028f;
            float pz = cx * 0.028f;
            float rIn = 0.10f;
            emitQuad(mat, vc,
                    cx * rIn - px, elev * 0.3f, cz * rIn - pz, r2, g2, b2, alpha,
                    cx * rIn + px, elev * 0.3f, cz * rIn + pz, r2, g2, b2, alpha,
                    cx * (rIn + len) + px * 0.15f, elev, cz * (rIn + len) + pz * 0.15f, r1, g1, b1, 0.0f,
                    cx * (rIn + len) - px * 0.15f, elev, cz * (rIn + len) - pz * 0.15f, r1, g1, b1, 0.0f);
        }
    }

    /**
     * Shared 3D explosive release sparks + ripcord light-slash beam (NO Minecraft particles!).
     */
    public static void renderReleaseSparks3D(
            Matrix4f mat,
            VertexConsumer vc,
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
        float r1 = perfect ? 1.0f : ((primaryRgb >> 16) & 0xFF) / 255.0f;
        float g1 = perfect ? 0.86f : ((primaryRgb >> 8) & 0xFF) / 255.0f;
        float b1 = perfect ? 0.24f : (primaryRgb & 0xFF) / 255.0f;
        float r2 = ((secondaryRgb >> 16) & 0xFF) / 255.0f;
        float g2 = ((secondaryRgb >> 8) & 0xFF) / 255.0f;
        float b2 = (secondaryRgb & 0xFF) / 255.0f;

        // 1. Expanding 3D horizontal launch shockwave ring right under the launcher!
        float ringR = 0.16f + t * (perfect ? 1.15f : 0.78f);
        emitRing(mat, vc, -0.10f * t, ringR - 0.09f, ringR, r1, g1, b1, fade * 0.90f, 18, time * 0.5f);
        if (perfect) {
            emitRing(mat, vc, -0.18f * t, ringR * 0.72f - 0.07f, ringR * 0.72f, 1.0f, 1.0f, 0.85f, fade * 0.85f, 16, -time * 0.6f);
        }

        // 2. Ripcord Energy Slash Beam whipping sideways across the launcher!
        float slashLen = (perfect ? 1.25f : 0.85f) * Mth.sin(Math.min(1.0f, t * 2.4f) * (float) (Math.PI * 0.5));
        float slashW = (perfect ? 0.09f : 0.055f) * fade;
        emitQuad(mat, vc,
                -rx * slashLen, 0.06f, -rz * slashLen, r1, g1, b1, 0.0f,
                rx * slashLen * 0.35f, -0.02f, rz * slashLen * 0.35f, 1.0f, 1.0f, 1.0f, fade * 0.95f,
                rx * slashLen * 0.35f, -0.02f + slashW, rz * slashLen * 0.35f, r2, g2, b2, fade * 0.85f,
                -rx * slashLen, 0.06f + slashW * 0.5f, -rz * slashLen, r1, g1, b1, 0.0f);

        // 3. Flying tapered 3D launch spark streaks blasting outward & down toward the stadium!
        int sparkCount = perfect ? 16 : (strong ? 12 : 8);
        for (int i = 0; i < sparkCount; i++) {
            float ang = i * ((float) Math.PI * 2.0f / sparkCount) + 0.35f;
            float spread = 0.55f + (i % 3) * 0.25f;
            float dx = Mth.cos(ang) * spread + fx * 0.55f;
            float dz = Mth.sin(ang) * spread + fz * 0.55f;
            float dy = -0.35f - (i % 4) * 0.14f;
            float dist0 = t * (perfect ? 1.15f : 0.82f);
            float streak = (perfect ? 0.38f : 0.26f) * (1.0f - t * 0.45f);
            float dist1 = dist0 + streak;

            float sx = -dz * 0.025f;
            float sz = dx * 0.025f;
            float cr = (i & 1) == 0 ? 1.0f : r1;
            float cg = (i & 1) == 0 ? 0.96f : g1;
            float cb = (i & 1) == 0 ? 0.65f : b1;

            emitQuad(mat, vc,
                    dx * dist0 - sx, dy * dist0, dz * dist0 - sz, cr, cg, cb, fade * 0.95f,
                    dx * dist0 + sx, dy * dist0, dz * dist0 + sz, cr, cg, cb, fade * 0.95f,
                    dx * dist1 + sx * 0.15f, dy * dist1, dz * dist1 + sz * 0.15f, r2, g2, b2, 0.0f,
                    dx * dist1 - sx * 0.15f, dy * dist1, dz * dist1 - sz * 0.15f, r2, g2, b2, 0.0f);
        }
    }

    private static void emitRing(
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
                    Mth.cos(a0) * outerR, y, Mth.sin(a0) * outerR, r, g, b, alpha * 0.2f,
                    Mth.cos(a1) * outerR, y, Mth.sin(a1) * outerR, r, g, b, alpha * 0.2f,
                    Mth.cos(a1) * inR, y, Mth.sin(a1) * inR, r, g, b, alpha);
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

    private PlayerLaunchAnimator() {}
}
