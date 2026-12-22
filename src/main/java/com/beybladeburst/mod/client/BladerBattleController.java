package com.beybladeburst.mod.client;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.block.BeystadiumBlock;
import com.beybladeburst.mod.entity.BeybladeEntity;
import com.beybladeburst.mod.network.BeybladeCommandPayload;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * Replaces ordinary Minecraft movement, hotbar, and interaction controls with pure
 * Blader Battle Controls (ATTACK / DEFEND / EVADE) whenever the local player has an
 * active Beyblade spinning inside a TRAINING or PVP WBBA Beystadium.
 */
@EventBusSubscriber(modid = BeybladeBurstMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class BladerBattleController {
    private static boolean prevJumpDown = false;
    private static boolean prevShiftDown = false;

    private static BeybladeEntity findActiveBattleBey(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || !player.isAlive()) {
            return null;
        }
        List<BeybladeEntity> list = mc.level.getEntitiesOfClass(
                BeybladeEntity.class,
                player.getBoundingBox().inflate(16.0),
                bey -> bey.isOwnedBy(player.getUUID()) && bey.isActiveInStadium()
        );
        return list.isEmpty() ? null : list.getFirst();
    }

    private static BeystadiumBlock.StadiumMode getModeForBey(Minecraft mc, BeybladeEntity bey) {
        if (mc.level == null || bey == null) {
            return null;
        }
        BlockPos pos = BeystadiumBlock.findStadiumCenter(mc.level, bey.position());
        if (pos == null) {
            return null;
        }
        BlockState st = mc.level.getBlockState(pos);
        return st.getBlock() instanceof BeystadiumBlock ? st.getValue(BeystadiumBlock.MODE) : null;
    }

    private static void drainKey(KeyMapping key) {
        while (key.consumeClick()) {
            // Swallow ordinary Minecraft key triggers during Blader Battle Mode
        }
    }

    @SubscribeEvent
    public static void onMovementInput(MovementInputUpdateEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null) {
            prevJumpDown = false;
            prevShiftDown = false;
            return;
        }
        BeybladeEntity bey = findActiveBattleBey(mc);
        if (bey == null) {
            prevJumpDown = false;
            prevShiftDown = false;
            return;
        }

        // Lock player in Blader stance at the stadium rim (no WASD walking, jumping, or crouching)
        Input input = event.getInput();
        input.forwardImpulse = 0.0f;
        input.leftImpulse = 0.0f;
        input.up = false;
        input.down = false;
        input.left = false;
        input.right = false;
        input.jumping = false;
        input.shiftKeyDown = false;

        boolean jumpDown = mc.options.keyJump.isDown();
        if (jumpDown && !prevJumpDown) {
            PacketDistributor.sendToServer(new BeybladeCommandPayload(BeybladeCommandPayload.CMD_EVADE));
        }
        prevJumpDown = jumpDown;

        boolean shiftDown = mc.options.keyShift.isDown();
        if (shiftDown && !prevShiftDown) {
            PacketDistributor.sendToServer(new BeybladeCommandPayload(BeybladeCommandPayload.CMD_STOP_TRAINING));
        }
        prevShiftDown = shiftDown;
    }

    @SubscribeEvent
    public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null) {
            return;
        }
        BeybladeEntity bey = findActiveBattleBey(mc);
        if (bey == null) {
            return;
        }

        // Cancel all ordinary block breaking, placing, swinging, and picking
        event.setCanceled(true);
        event.setSwingHand(false);

        if (event.isAttack()) {
            PacketDistributor.sendToServer(new BeybladeCommandPayload(BeybladeCommandPayload.CMD_ATTACK));
        } else if (event.isUseItem()) {
            PacketDistributor.sendToServer(new BeybladeCommandPayload(BeybladeCommandPayload.CMD_DEFEND));
        }
    }

    @SubscribeEvent
    public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen == null && findActiveBattleBey(mc) != null) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onClientTickPre(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null) {
            return;
        }
        BeybladeEntity bey = findActiveBattleBey(mc);
        if (bey == null) {
            return;
        }

        // Swallow ordinary Minecraft inventory/drop/offhand/hotbar keys; map 1/2/3 to Attack/Defend/Evade!
        drainKey(mc.options.keyInventory);
        drainKey(mc.options.keyDrop);
        drainKey(mc.options.keySwapOffhand);
        drainKey(mc.options.keySprint);

        for (int i = 0; i < mc.options.keyHotbarSlots.length; i++) {
            boolean pressed = false;
            while (mc.options.keyHotbarSlots[i].consumeClick()) {
                pressed = true;
            }
            if (pressed) {
                if (i == 0) {
                    PacketDistributor.sendToServer(new BeybladeCommandPayload(BeybladeCommandPayload.CMD_ATTACK));
                } else if (i == 1) {
                    PacketDistributor.sendToServer(new BeybladeCommandPayload(BeybladeCommandPayload.CMD_DEFEND));
                } else if (i == 2) {
                    PacketDistributor.sendToServer(new BeybladeCommandPayload(BeybladeCommandPayload.CMD_EVADE));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRenderGuiPre(RenderGuiLayerEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (findActiveBattleBey(mc) == null) {
            return;
        }
        ResourceLocation name = event.getName();
        if (name.equals(VanillaGuiLayers.HOTBAR)
                || name.equals(VanillaGuiLayers.EXPERIENCE_BAR)
                || name.equals(VanillaGuiLayers.EXPERIENCE_LEVEL)
                || name.equals(VanillaGuiLayers.SELECTED_ITEM_NAME)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRenderGuiPost(RenderGuiLayerEvent.Post event) {
        if (!event.getName().equals(VanillaGuiLayers.CROSSHAIR)) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) {
            return;
        }
        BeybladeEntity bey = findActiveBattleBey(mc);
        if (bey == null) {
            return;
        }

        GuiGraphics gg = event.getGuiGraphics();
        Font font = mc.font;
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();

        BeystadiumBlock.StadiumMode mode = getModeForBey(mc, bey);
        int activeCmd = bey.getActiveCommand();
        int cooldown = bey.getCommandCooldown();
        float maxSta = Math.max(1.0f, bey.getMaxStamina());
        float staRatio = Math.max(0.0f, Math.min(1.0f, bey.getStamina() / maxSta));
        int staPct = Math.round(staRatio * 100.0f);

        int cardW = 78;
        int cardH = 30;
        int gap = 8;
        int totalW = cardW * 3 + gap * 2;
        int startX = (sw - totalW) / 2;
        int cardY = sh - cardH - 14;

        // Top battle info strip + live stamina bar
        int barY = cardY - 19;
        gg.fill(startX - 4, barY - 4, startX + totalW + 4, cardY + cardH + 10, 0xA8101218);
        gg.renderOutline(startX - 4, barY - 4, totalW + 8, cardH + 33, 0xCC3C4458);

        String modeLabel = mode == BeystadiumBlock.StadiumMode.PVP ? "PVP BATTLE" : "TRAINING";
        int modeColor = mode == BeystadiumBlock.StadiumMode.PVP ? 0xFFFF5555 : 0xFF55FF55;
        gg.drawString(font, modeLabel, startX, barY, modeColor, true);

        String beyTitle = bey.getSpec().displayName() + "  " + staPct + "%";
        int titleW = font.width(beyTitle);
        gg.drawString(font, beyTitle, startX + totalW - titleW, barY, 0xFFFFD866, true);

        // Stamina bar fill
        int staBarY = barY + 10;
        int staFill = Math.round(totalW * staRatio);
        int staColor = staRatio > 0.5f ? 0xFF42E66E : (staRatio > 0.22f ? 0xFFFFC832 : 0xFFFF4646);
        gg.fill(startX, staBarY, startX + totalW, staBarY + 5, 0xFF232733);
        if (staFill > 0) {
            gg.fill(startX, staBarY, startX + staFill, staBarY + 5, staColor);
        }

        // 3 Blader Battle Command Cards: ATTACK / DEFEND / EVADE
        drawCommandCard(gg, font, startX, cardY, cardW, cardH, "ATTACK", "LMB / 1",
                0xFFD93838, 0xFFFF6B4A, activeCmd == BeybladeCommandPayload.CMD_ATTACK, cooldown);
        drawCommandCard(gg, font, startX + cardW + gap, cardY, cardW, cardH, "DEFEND", "RMB / 2",
                0xFF2688E8, 0xFF56D8FF, activeCmd == BeybladeCommandPayload.CMD_DEFEND, cooldown);
        drawCommandCard(gg, font, startX + (cardW + gap) * 2, cardY, cardW, cardH, "EVADE", "SPACE / 3",
                0xFF28B85C, 0xFF66FF88, activeCmd == BeybladeCommandPayload.CMD_EVADE, cooldown);

        String footer = mode == BeystadiumBlock.StadiumMode.TRAINING
                ? "Real-Time Controls — Press [SHIFT] to Stop & Recall"
                : "Real-Time Prediction — Read & Counter Your Opponent!";
        int fw = font.width(footer);
        gg.drawString(font, footer, (sw - fw) / 2, cardY + cardH + 2, 0xFFB8C2D8, false);
    }

    private static void drawCommandCard(
            GuiGraphics gg,
            Font font,
            int x,
            int y,
            int w,
            int h,
            String title,
            String keyHint,
            int baseColor,
            int glowColor,
            boolean active,
            int cooldownTicks
    ) {
        int bg = active ? (baseColor & 0x00FFFFFF) | 0xD8000000 : 0xCC1A1E28;
        int border = active ? glowColor : (cooldownTicks > 0 ? 0xFF4A5060 : baseColor);
        gg.fill(x, y, x + w, y + h, bg);
        gg.renderOutline(x, y, w, h, border);

        if (cooldownTicks > 0 && !active) {
            float cdFrac = Math.min(1.0f, cooldownTicks / 24.0f);
            int cdH = Math.round((h - 2) * cdFrac);
            gg.fill(x + 1, y + h - 1 - cdH, x + w - 1, y + h - 1, 0x88080A10);
        }

        int titleColor = active ? 0xFFFFFFFF : (cooldownTicks > 0 ? 0xFF8890A0 : glowColor);
        int tw = font.width(title);
        gg.drawString(font, title, x + (w - tw) / 2, y + 6, titleColor, true);

        String sub = active ? "ACTIVE!" : (cooldownTicks > 0 ? String.format("%.1fs", cooldownTicks / 20.0f) : keyHint);
        int sw = font.width(sub);
        gg.drawString(font, sub, x + (w - sw) / 2, y + 18, active ? 0xFFFFEE88 : 0xFFAEB8CC, false);
    }

    private BladerBattleController() {}
}
