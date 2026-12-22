package com.beybladeburst.mod.client;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.block.BeystadiumBlock;
import com.beybladeburst.mod.entity.BeybladeEntity;
import com.beybladeburst.mod.network.BeybladeCommandPayload;
import com.beybladeburst.mod.registry.BeybladeCatalog;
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
 * Replaces ordinary Minecraft controls with real-time Blader Battle Controls:
 *   1 = ATTACK  (for Attack / Stamina types, instantly opens that Beyblade's 3 unique anime skills -> press 1/2/3!)
 *   2 = DEFEND  (instant Counter-Guard; for future Stamina / Defense types, opens their Defend skills!)
 *   3 = EVADE   (instant Perfect Evade sidestep!)
 * Right-Click and Space always fire instant Defend/Evade even if a skill bar is open so real-time prediction never stalls.
 */
@EventBusSubscriber(modid = BeybladeBurstMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class BladerBattleController {
    private static final int MENU_ROOT = 0;
    private static final int MENU_ATTACK_SKILLS = 1;
    private static final int MENU_DEFEND_SKILLS = 2;

    private static int activeMenu = MENU_ROOT;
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

    private static void triggerSlotInput(BeybladeEntity bey, int slotIndex) {
        BeybladeCatalog.BeybladeSpec spec = bey.getSpec();
        if (activeMenu == MENU_ATTACK_SKILLS) {
            List<BeybladeCatalog.BeybladeSkill> skills = spec.attackSkills();
            if (slotIndex >= 0 && slotIndex < skills.size()) {
                PacketDistributor.sendToServer(new BeybladeCommandPayload(BeybladeCommandPayload.CMD_ATTACK, (byte) slotIndex));
                activeMenu = MENU_ROOT;
            }
            return;
        }
        if (activeMenu == MENU_DEFEND_SKILLS) {
            List<BeybladeCatalog.BeybladeSkill> skills = spec.defendSkills();
            if (slotIndex >= 0 && slotIndex < skills.size()) {
                PacketDistributor.sendToServer(new BeybladeCommandPayload(BeybladeCommandPayload.CMD_DEFEND, (byte) slotIndex));
                activeMenu = MENU_ROOT;
            }
            return;
        }

        // Root battle controls: 1 = Attack, 2 = Defend, 3 = Evade
        if (slotIndex == 0) {
            if (spec.type().hasAttackSkills() && !spec.attackSkills().isEmpty()) {
                activeMenu = MENU_ATTACK_SKILLS;
            } else {
                PacketDistributor.sendToServer(new BeybladeCommandPayload(BeybladeCommandPayload.CMD_ATTACK, (byte) 0));
            }
        } else if (slotIndex == 1) {
            if (spec.type().hasDefendSkills() && !spec.defendSkills().isEmpty()) {
                activeMenu = MENU_DEFEND_SKILLS;
            } else {
                PacketDistributor.sendToServer(new BeybladeCommandPayload(BeybladeCommandPayload.CMD_DEFEND, (byte) 0));
            }
        } else if (slotIndex == 2) {
            PacketDistributor.sendToServer(new BeybladeCommandPayload(BeybladeCommandPayload.CMD_EVADE, (byte) 0));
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
            activeMenu = MENU_ROOT;
            prevJumpDown = false;
            prevShiftDown = false;
            return;
        }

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
            activeMenu = MENU_ROOT;
            PacketDistributor.sendToServer(new BeybladeCommandPayload(BeybladeCommandPayload.CMD_EVADE, (byte) 0));
        }
        prevJumpDown = jumpDown;

        boolean shiftDown = mc.options.keyShift.isDown();
        if (shiftDown && !prevShiftDown) {
            activeMenu = MENU_ROOT;
            PacketDistributor.sendToServer(new BeybladeCommandPayload(BeybladeCommandPayload.CMD_STOP_TRAINING, (byte) 0));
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

        event.setCanceled(true);
        event.setSwingHand(false);

        if (event.isAttack()) {
            triggerSlotInput(bey, 0);
        } else if (event.isUseItem()) {
            // Right-click always cancels sub-menu & triggers immediate real-time Defend
            activeMenu = MENU_ROOT;
            PacketDistributor.sendToServer(new BeybladeCommandPayload(BeybladeCommandPayload.CMD_DEFEND, (byte) 0));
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
            activeMenu = MENU_ROOT;
            return;
        }

        drainKey(mc.options.keyInventory);
        drainKey(mc.options.keyDrop);
        drainKey(mc.options.keySwapOffhand);
        drainKey(mc.options.keySprint);

        for (int i = 0; i < mc.options.keyHotbarSlots.length; i++) {
            boolean pressed = false;
            while (mc.options.keyHotbarSlots[i].consumeClick()) {
                pressed = true;
            }
            if (pressed && i <= 2) {
                triggerSlotInput(bey, i);
            } else if (pressed && i == 3 && activeMenu != MENU_ROOT) {
                activeMenu = MENU_ROOT;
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

        BeybladeCatalog.BeybladeSpec spec = bey.getSpec();
        BeystadiumBlock.StadiumMode mode = getModeForBey(mc, bey);
        int activeCmd = bey.getActiveCommand();
        int cooldown = bey.getCommandCooldown();
        int maxCd = Math.max(22, bey.getCommandMaxCooldown());
        float maxSta = Math.max(1.0f, bey.getMaxStamina());
        float staRatio = Math.max(0.0f, Math.min(1.0f, bey.getStamina() / maxSta));
        int staPct = Math.round(staRatio * 100.0f);

        int auraPrimary = 0xFF000000 | spec.primaryTrailRgb();
        int auraSecondary = 0xFF000000 | spec.secondaryTrailRgb();

        int cardW = 96;
        int cardH = 32;
        int gap = 6;
        int totalW = cardW * 3 + gap * 2;
        int startX = (sw - totalW) / 2;
        int cardY = sh - cardH - 14;
        int barY = cardY - 19;

        gg.fill(startX - 5, barY - 4, startX + totalW + 5, cardY + cardH + 11, 0xB4101218);
        gg.renderOutline(startX - 5, barY - 4, totalW + 10, cardH + 34, auraPrimary);

        String modeLabel = (mode == BeystadiumBlock.StadiumMode.PVP ? "PVP" : "TRAINING")
                + " • " + spec.type().label().toUpperCase();
        int modeColor = mode == BeystadiumBlock.StadiumMode.PVP ? 0xFFFF5A5A : 0xFF5AFF78;
        gg.drawString(font, modeLabel, startX, barY, modeColor, true);

        String beyTitle = spec.displayName() + "  " + staPct + "%";
        int titleW = font.width(beyTitle);
        gg.drawString(font, beyTitle, startX + totalW - titleW, barY, auraSecondary, true);

        // Live Stamina Bar + Burst Lock Integrity pips!
        int staBarY = barY + 10;
        int maxClicks = Math.max(3, spec.burstResistanceClicks());
        int curClicks = Math.max(0, Math.min(maxClicks, bey.getBurstClicks()));
        int lockRemain = maxClicks - curClicks;
        int lockW = Math.min(86, maxClicks * 7 + 4);
        int staW = totalW - lockW - 6;

        int staFill = Math.round(staW * staRatio);
        int staColor = staRatio > 0.45f ? auraPrimary : (staRatio > 0.22f ? 0xFFFFC832 : 0xFFFF4040);
        gg.fill(startX, staBarY, startX + staW, staBarY + 5, 0xFF222634);
        if (staFill > 0) {
            gg.fill(startX, staBarY, startX + staFill, staBarY + 5, staColor);
        }

        int pipStartX = startX + staW + 6;
        int pipStep = Math.max(4, Math.min(7, lockW / maxClicks));
        for (int i = 0; i < maxClicks; i++) {
            int px = pipStartX + i * pipStep;
            int pipColor = i < lockRemain
                    ? (lockRemain <= 1 ? 0xFFFF3848 : (lockRemain <= 2 ? 0xFFFFC832 : 0xFF42F0A8))
                    : 0xFF2A2E3A;
            gg.fill(px, staBarY, px + pipStep - 2, staBarY + 5, pipColor);
        }

        if (activeMenu == MENU_ATTACK_SKILLS && !spec.attackSkills().isEmpty()) {
            List<BeybladeCatalog.BeybladeSkill> skills = spec.attackSkills();
            for (int i = 0; i < Math.min(3, skills.size()); i++) {
                BeybladeCatalog.BeybladeSkill sk = skills.get(i);
                int tierColor = i == 2 ? auraSecondary : auraPrimary;
                drawCommandCard(gg, font, startX + (cardW + gap) * i, cardY, cardW, cardH,
                        sk.name(), "[" + (i + 1) + "] " + skillStyleTag(sk.style()),
                        auraPrimary, tierColor,
                        activeCmd == BeybladeCommandPayload.CMD_ATTACK && bey.getActiveSkillIndex() == i,
                        cooldown, maxCd);
            }
            String footer = "Choose Skill [1 / 2 / 3]  |  [RMB] Instant Defend  |  [SPACE] Instant Evade";
            gg.drawString(font, footer, (sw - font.width(footer)) / 2, cardY + cardH + 2, auraSecondary, false);
        } else if (activeMenu == MENU_DEFEND_SKILLS && !spec.defendSkills().isEmpty()) {
            List<BeybladeCatalog.BeybladeSkill> skills = spec.defendSkills();
            for (int i = 0; i < Math.min(3, skills.size()); i++) {
                BeybladeCatalog.BeybladeSkill sk = skills.get(i);
                int tierColor = i == 2 ? auraSecondary : auraPrimary;
                drawCommandCard(gg, font, startX + (cardW + gap) * i, cardY, cardW, cardH,
                        sk.name(), "[" + (i + 1) + "] " + skillStyleTag(sk.style()),
                        auraPrimary, tierColor,
                        activeCmd == BeybladeCommandPayload.CMD_DEFEND && bey.getActiveSkillIndex() == i,
                        cooldown, maxCd);
            }
            String footer = "Choose Defense Skill [1 / 2 / 3]  |  [SPACE] Instant Evade  |  [4] Back";
            gg.drawString(font, footer, (sw - font.width(footer)) / 2, cardY + cardH + 2, auraSecondary, false);
        } else {
            String atkHint = spec.type().hasAttackSkills() ? "[1] Skills >" : "[1]";
            String defHint = spec.type().hasDefendSkills() ? "[2] Skills >" : "[2 / RMB]";
            drawCommandCard(gg, font, startX, cardY, cardW, cardH, "ATTACK", atkHint,
                    spec.type().hasAttackSkills() ? auraPrimary : 0xFFCC4444,
                    spec.type().hasAttackSkills() ? auraSecondary : 0xFFFF8866,
                    activeCmd == BeybladeCommandPayload.CMD_ATTACK, cooldown, maxCd);
            drawCommandCard(gg, font, startX + cardW + gap, cardY, cardW, cardH, "DEFEND", defHint,
                    spec.type().hasDefendSkills() ? auraPrimary : 0xFF2688E8,
                    spec.type().hasDefendSkills() ? auraSecondary : 0xFF56D8FF,
                    activeCmd == BeybladeCommandPayload.CMD_DEFEND, cooldown, maxCd);
            drawCommandCard(gg, font, startX + (cardW + gap) * 2, cardY, cardW, cardH, "EVADE", "[3 / SPACE]",
                    0xFF28B85C, 0xFF66FF88, activeCmd == BeybladeCommandPayload.CMD_EVADE, cooldown, maxCd);

            String skillsPrompt = spec.type().hasDefendSkills() && !spec.type().hasAttackSkills()
                    ? "1=Bump | 2=Defend Skills | 3=Evade"
                    : "1=Attack Skills | 2=Defend | 3=Evade";
            String footer = mode == BeystadiumBlock.StadiumMode.TRAINING
                    ? skillsPrompt + " | [SHIFT] Stop Training"
                    : "Real-Time Prediction: " + skillsPrompt;
            gg.drawString(font, footer, (sw - font.width(footer)) / 2, cardY + cardH + 2, 0xFFB8C2D8, false);
        }
    }

    private static String skillStyleTag(BeybladeCatalog.SkillStyle style) {
        return switch (style) {
            case RUSH_LAUNCH -> "Zig-Zag";
            case FLASH_WHIP -> "Rim Whip";
            case SABER_CHARGE -> "Saber";
            case DRAGON_SPIRAL -> "Vortex";
            case SCYTHE_REAP -> "Crescent";
            case QUAKE_HOP -> "Quake";
            case SPRING_BOUND -> "Spring";
            case REBOOT_SURGE -> "Awaken+";
            case METEOR_ORBIT -> "Meteor";
            case SPIN_STEAL -> "Steal";
            case FORTRESS -> "Guard";
            case CHAIN_FORTRESS -> "Chain";
            case ROLLER_PARRY -> "Roller";
            case CYCLONE_WALL -> "Cyclone";
            case BAHAMUT_LOCK -> "Lock";
            case ARMOR_BURST -> "Armor";
            case SUCTION_ANCHOR -> "Anchor";
        };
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
            int cooldownTicks,
            int maxCd
    ) {
        int bg = active ? (baseColor & 0x00FFFFFF) | 0xD8000000 : 0xCC181C26;
        int border = active ? glowColor : (cooldownTicks > 0 ? 0xFF4A5060 : baseColor);
        gg.fill(x, y, x + w, y + h, bg);
        gg.renderOutline(x, y, w, h, border);

        if (cooldownTicks > 0 && !active) {
            float cdFrac = Math.min(1.0f, cooldownTicks / (float) Math.max(1, maxCd));
            int cdH = Math.round((h - 2) * cdFrac);
            gg.fill(x + 1, y + h - 1 - cdH, x + w - 1, y + h - 1, 0x88080A10);
        }

        // Trim title cleanly if a long anime skill name exceeds card width
        String displayTitle = title;
        while (font.width(displayTitle) > w - 6 && displayTitle.length() > 4) {
            displayTitle = displayTitle.substring(0, displayTitle.length() - 2) + ".";
        }
        int titleColor = active ? 0xFFFFFFFF : (cooldownTicks > 0 ? 0xFF8890A0 : glowColor);
        gg.drawString(font, displayTitle, x + (w - font.width(displayTitle)) / 2, y + 6, titleColor, true);

        String sub = active ? "ACTIVE!" : (cooldownTicks > 0 ? String.format("%.1fs", cooldownTicks / 20.0f) : keyHint);
        gg.drawString(font, sub, x + (w - font.width(sub)) / 2, y + 19, active ? 0xFFFFEE88 : 0xFFAEB8CC, false);
    }

    private BladerBattleController() {}
}
