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
                player.getBoundingBox().inflate(22.0),
                bey -> bey.isOwnedBy(player.getUUID()) && bey.isActiveInStadium()
        );
        return list.isEmpty() ? null : list.getFirst();
    }

    private static List<BeybladeEntity> findActiveOpponents(Minecraft mc, BeybladeEntity ownBey) {
        if (mc.level == null || ownBey == null) {
            return List.of();
        }
        BlockPos pos = BeystadiumBlock.findStadiumCenter(mc.level, ownBey.position());
        if (pos == null) {
            return List.of();
        }
        return mc.level.getEntitiesOfClass(
                BeybladeEntity.class,
                BeystadiumBlock.getArenaBox(mc.level, pos),
                b -> b != ownBey && b.isAlive()
                        && b.getSpinState() != BeybladeEntity.STATE_STOP
                        && b.getSpinState() != BeybladeEntity.STATE_BURST
        );
    }

    private static BeybladeEntity findActiveOpponentBey(Minecraft mc, BeybladeEntity ownBey) {
        List<BeybladeEntity> foes = findActiveOpponents(mc, ownBey);
        BeybladeEntity nearest = null;
        double bestDistSq = Double.MAX_VALUE;
        for (BeybladeEntity f : foes) {
            double dSq = ownBey.distanceToSqr(f);
            if (dSq < bestDistSq) {
                bestDistSq = dSq;
                nearest = f;
            }
        }
        return nearest;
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
            // Sync current held state so closing Chat/Pause never triggers a phantom Evade or Stop!
            prevJumpDown = mc.options.keyJump.isDown();
            prevShiftDown = mc.options.keyShift.isDown();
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
        if (shiftDown && !prevShiftDown && getModeForBey(mc, bey) == BeystadiumBlock.StadiumMode.TRAINING) {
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
            // Right-click always cancels sub-menu & triggers immediate real-time Just-Parry Guard (independent reaction CD!)
            activeMenu = MENU_ROOT;
            PacketDistributor.sendToServer(new BeybladeCommandPayload(BeybladeCommandPayload.CMD_DEFEND, (byte) -1));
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
                || name.equals(VanillaGuiLayers.SELECTED_ITEM_NAME)
                || name.equals(VanillaGuiLayers.OVERLAY_MESSAGE)) {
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
            // Keep showing the dramatic top-center BURST / RING-OUT Finish banner while the post-finish animation plays!
            LocalPlayer player = mc.player;
            if (player != null && mc.level != null) {
                List<BeybladeEntity> finished = mc.level.getEntitiesOfClass(
                        BeybladeEntity.class,
                        player.getBoundingBox().inflate(18.0),
                        b -> b.isAlive() && !b.getCalloutText().isEmpty()
                                && (b.getSpinState() == BeybladeEntity.STATE_BURST || b.getSpinState() == BeybladeEntity.STATE_STOP)
                );
                if (!finished.isEmpty()) {
                    BeybladeEntity fin = finished.getFirst();
                    GuiGraphics ggFin = event.getGuiGraphics();
                    Font fnt = mc.font;
                    int swFin = mc.getWindow().getGuiScaledWidth();
                    String finText = fin.getSpec().displayName() + " — " + fin.getCalloutText();
                    int finColor = fin.getCalloutColor();
                    int cw = fnt.width(finText) + 18;
                    int cx = (swFin - cw) / 2;
                    McUiHelper.drawHudFrame(ggFin, cx, 14, cw, 18, finColor);
                    ggFin.drawString(fnt, finText, cx + 9, 19, finColor, true);
                }
            }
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
        int maxCd = Math.max(20, bey.getCommandMaxCooldown());
        int reactCd = bey.getReactCooldown();
        int reactMaxCd = Math.max(12, bey.getReactMaxCooldown());

        // Live Health, Defense Shield, and Stamina values synced from server!
        float maxHp = bey.getBeyMaxHealth();
        float curHp = Math.max(0.0f, bey.getBeyHealth());
        float hpRatio = Math.max(0.0f, Math.min(1.0f, curHp / maxHp));
        int hpPct = Math.round(hpRatio * 100.0f);

        float defShield = Math.max(0.0f, Math.min(100.0f, bey.getDefenseShield()));
        float defRatio = defShield / 100.0f;
        int defPct = Math.round(defShield);
        boolean guarding = activeCmd == BeybladeCommandPayload.CMD_DEFEND;

        float maxSta = Math.max(1.0f, bey.getMaxStamina());
        float staRatio = Math.max(0.0f, Math.min(1.0f, bey.getStamina() / maxSta));
        int staPct = Math.round(staRatio * 100.0f);

        int maxLocks = Math.max(3, spec.burstResistanceClicks());
        int locksLeft = Math.max(0, maxLocks - bey.getBurstClicks());

        int auraPrimary = 0xFF000000 | spec.primaryTrailRgb();
        int auraSecondary = 0xFF000000 | spec.secondaryTrailRgb();

        // Top-Center Minecraft BossBar for PvP Opponent Beyblade + Real-Time Skill Telegraph (shows N/6 LEFT in Brawl!)
        List<BeybladeEntity> allFoes = findActiveOpponents(mc, bey);
        BeybladeEntity foe = findActiveOpponentBey(mc, bey);
        int topCursorY = 8;
        if (foe != null) {
            BeybladeCatalog.BeybladeSpec foeSpec = foe.getSpec();
            float foeHpRatio = Math.max(0.0f, Math.min(1.0f, foe.getBeyHealth() / foe.getBeyMaxHealth()));
            float foeStaRatio = Math.max(0.0f, Math.min(1.0f, foe.getStamina() / Math.max(1.0f, foe.getMaxStamina())));
            int foeCmd = foe.getActiveCommand();
            int foeSkillIdx = foe.getActiveSkillIndex();
            int foeTiming = foe.getTimingState();
            String telegraph = null;
            int teleColor = 0xFFFFD866;
            int borderColor = 0xFFAA3030;
            if (foeTiming == BeybladeEntity.TIMING_STAGGER) {
                telegraph = "🎯 PUNISH WINDOW!! STRIKE NOW [1]!";
                teleColor = 0xFF78FF88;
                borderColor = 0xFF44DD66;
            } else if (foeTiming == BeybladeEntity.TIMING_WINDUP) {
                BeybladeCatalog.BeybladeSkill fsk = foeSkillIdx >= 0 ? foeSpec.getAttackSkill(foeSkillIdx) : null;
                telegraph = "⚡ WIND-UP: " + (fsk != null ? fsk.name().toUpperCase() : "STRIKE") + "!! [RMB=JUST PARRY | SPACE=EVADE]";
                teleColor = 0xFFFFE044;
                borderColor = 0xFFFFCC22;
            } else if (foeCmd == BeybladeCommandPayload.CMD_ATTACK) {
                BeybladeCatalog.BeybladeSkill fsk = foeSkillIdx >= 0 ? foeSpec.getAttackSkill(foeSkillIdx) : null;
                telegraph = "⚠ STRIKING: " + (fsk != null ? fsk.name().toUpperCase() : "ATTACK") + "!! [RMB=PARRY | SPACE=EVADE]";
                teleColor = 0xFFFF5555;
                borderColor = 0xFFFF4444;
            } else if (foeCmd == BeybladeCommandPayload.CMD_DEFEND) {
                BeybladeCatalog.BeybladeSkill fsk = foeSkillIdx >= 0 ? foeSpec.getDefendSkill(foeSkillIdx) : null;
                telegraph = "🛡 GUARDING: " + (fsk != null ? fsk.name().toUpperCase() : "COUNTER GUARD");
                teleColor = 0xFF66EEFF;
            } else if (foeCmd == BeybladeCommandPayload.CMD_EVADE) {
                telegraph = "💨 EVADING!";
                teleColor = 0xFF78FF88;
            }

            String brawlTag = allFoes.size() > 1 ? (" [" + (allFoes.size() + 1) + " LEFT]") : "";
            String kingTag = foe.isCenterKing() ? " 👑" : "";
            String foeTitle = "VS " + (foe.isAiBot() ? "[BOT] " : "") + foeSpec.displayName() + kingTag + "  HP " + Math.round(foeHpRatio * 100.0f) + "%" + brawlTag;
            int bossW = Math.max(204, Math.max(font.width(foeTitle) + 8, telegraph != null ? font.width(telegraph) + 8 : 0));
            int bx = (sw - bossW) / 2;
            int by = 8;
            int boxH = telegraph != null ? 39 : 28;
            McUiHelper.drawHudFrame(gg, bx - 4, by - 3, bossW + 8, boxH, borderColor);
            gg.drawString(font, foeTitle, (sw - font.width(foeTitle)) / 2, by, 0xFFFF8080, true);
            McUiHelper.drawMinecraftBar(gg, bx, by + 10, bossW, 6, foeHpRatio, 0xFFD42828, 0xFFFF7A7A, foeSpec.burstResistanceClicks());
            McUiHelper.drawMinecraftBar(gg, bx, by + 17, bossW, 4, foeStaRatio, 0xFF56C838, 0xFFA6FF78, 1);
            if (telegraph != null) {
                gg.drawString(font, telegraph, (sw - font.width(telegraph)) / 2, by + 24, teleColor, true);
            }
            topCursorY = by + boxH + 4;
        }

        // Sleek Top-Center Move & Combat Callout Banner (NEVER touches chat or covers bottom stats!)
        String callout = bey.getCalloutText();
        int calloutColor = bey.getCalloutColor();
        if (callout.isEmpty() && foe != null && !foe.getCalloutText().isEmpty()) {
            callout = foe.getSpec().displayName() + ": " + foe.getCalloutText();
            calloutColor = foe.getCalloutColor();
        }
        if (!callout.isEmpty()) {
            int cw = font.width(callout) + 14;
            int cx = (sw - cw) / 2;
            McUiHelper.drawHudFrame(gg, cx, topCursorY, cw, 15, calloutColor);
            gg.drawString(font, callout, cx + 7, topCursorY + 4, calloutColor, true);
            topCursorY += 18;
        }

        // Real-Time Ring-Out Danger alert: press [SPACE] at the last second for TORNADO RIDGE RECOVERY!
        if (bey.getTimingState() == BeybladeEntity.TIMING_RIDGE_DANGER && reactCd == 0) {
            String warn = "🌀 RING-OUT DANGER! PRESS [SPACE] FOR RIDGE RECOVERY!";
            int ww = font.width(warn) + 14;
            int wx = (sw - ww) / 2;
            McUiHelper.drawHudFrame(gg, wx, topCursorY, ww, 15, 0xFF44EEFF);
            gg.drawString(font, warn, wx + 7, topCursorY + 4, 0xFF88FFFF, true);
        }

        // Bottom Minecraft Hotbar-Styled Battle Dock + Dedicated HEALTH / DEFENSE / STAMINA / RESONANCE Status Panel!
        float res = Math.max(0.0f, Math.min(100.0f, bey.getResonance()));
        float resRatio = res / 100.0f;
        boolean awakenedReady = res >= 100.0f;

        int cardW = 94;
        int cardH = 30;
        int gap = 5;
        int totalW = cardW * 3 + gap * 2;
        int startX = (sw - totalW) / 2;
        int cardY = sh - cardH - 13;
        int statusH = 44;
        int statusY = cardY - statusH - 3;

        // Outer sleek tournament HUD frame (glows gold at 100% Resonance, otherwise uses Beyblade's signature anime aura!)
        McUiHelper.drawHudFrame(gg, startX - 6, statusY - 5, totalW + 12, statusH + cardH + 22, awakenedReady ? 0xFFFFD838 : auraPrimary);

        // Header strip: Spin Chip [L/R] + Mode/Center Chip + Beyblade Name!
        int spinAccent = bey.isLeftSpin() ? 0xFFAA44FF : 0xFFFFB830;
        int chipW = McUiHelper.drawBadge(gg, font, startX, statusY - 1, bey.isLeftSpin() ? "L" : "R", spinAccent, 0xFFFFFFFF);
        String modeLabel;
        int modeColor;
        String typeBadge = spec.type() == BeybladeCatalog.BeybladeType.BALANCE
                ? ("BAL:" + bey.getBalanceMode().shortTag())
                : spec.type().label().toUpperCase();
        if (mode == BeystadiumBlock.StadiumMode.TRAINING) {
            modeLabel = String.format("TRAINING %.1fs • %s", bey.tickCount / 20.0, typeBadge);
            modeColor = 0xFF66EE66;
        } else if (bey.isCenterKing()) {
            modeLabel = "👑 CENTER KING";
            modeColor = 0xFFFFD844;
        } else if (bey.isCenterContender()) {
            modeLabel = "⚔ STEAL CENTER [1]";
            modeColor = 0xFFFF9844;
        } else {
            modeLabel = (allFoes.size() > 1 ? "BRAWL" : "PVP") + " • " + typeBadge;
            modeColor = spec.type() == BeybladeCatalog.BeybladeType.BALANCE ? 0xFFE288FF : 0xFFFF7A7A;
        }
        McUiHelper.drawBadge(gg, font, startX + chipW + 3, statusY - 1, modeLabel, modeColor, modeColor);

        String beyTitle = spec.displayName();
        while (font.width(beyTitle) > totalW - chipW - font.width(modeLabel) - 18 && beyTitle.length() > 6) {
            beyTitle = beyTitle.substring(0, beyTitle.length() - 2) + ".";
        }
        gg.drawString(font, beyTitle, startX + totalW - font.width(beyTitle), statusY, 0xFFFFFFA8, true);

        // 3 Dedicated Minecraft-Style Beyblade Status Bars: HEALTH | DEFENSE | STAMINA!
        int colW = (totalW - 10) / 3;
        int rowLblY = statusY + 10;
        int rowBarY = statusY + 19;

        // 1) HEALTH (Heart Icon + HP % + Lock pips)
        int hX = startX;
        McUiHelper.drawHeartIcon(gg, hX, rowLblY, hpRatio <= 0.30f);
        gg.drawString(font, "HP " + hpPct + "% (" + locksLeft + "/" + maxLocks + ")", hX + 9, rowLblY, hpRatio <= 0.30f ? 0xFFFF6666 : 0xFFFFD8D8, true);
        McUiHelper.drawMinecraftBar(gg, hX, rowBarY, colW, 7, hpRatio,
                hpRatio <= 0.30f ? 0xFFE62020 : 0xFFD02828, 0xFFFF8888, maxLocks);

        // 2) DEFENSE (Shield Icon + Guard Shield % / ACTIVE!)
        int dX = startX + colW + 5;
        McUiHelper.drawShieldIcon(gg, dX, rowLblY, guarding);
        String defText = guarding ? "GUARD! " + defPct + "%" : "DEF " + defPct + "%";
        gg.drawString(font, defText, dX + 9, rowLblY, guarding ? 0xFF66EEFF : 0xFFD8E4F4, true);
        McUiHelper.drawMinecraftBar(gg, dX, rowBarY, colW, 7, guarding ? 1.0f : defRatio,
                guarding ? 0xFF28B8E8 : 0xFF7B94B4, guarding ? 0xFFA8F8FF : 0xFFD8E6F8, 5);

        // 3) STAMINA (Bolt Icon + Spin RPM %)
        int sX = startX + (colW + 5) * 2;
        McUiHelper.drawStaminaIcon(gg, sX, rowLblY, staRatio <= 0.28f);
        gg.drawString(font, "STA " + staPct + "%", sX + 9, rowLblY, staRatio <= 0.28f ? 0xFFFFCC44 : 0xFFCCFFAA, true);
        McUiHelper.drawMinecraftBar(gg, sX, rowBarY, colW, 7, staRatio,
                staRatio > 0.45f ? 0xFF4CC832 : (staRatio > 0.22f ? 0xFFE4A820 : 0xFFD83030),
                staRatio > 0.45f ? 0xFFA8FF78 : 0xFFFFE488, 5);

        // 4) RESONANCE / AWAKENING GAUGE (full-width slim XP/Boss strip below HP/DEF/STA!)
        int resY = statusY + 29;
        String resLbl = awakenedReady ? "✦ RESONANCE 100% — NEXT SKILL AWAKENED!" : ("✦ RESONANCE " + Math.round(res) + "%");
        gg.drawString(font, resLbl, startX, resY, awakenedReady ? 0xFFFFE044 : 0xFFD8B8FF, true);
        McUiHelper.drawMinecraftBar(gg, startX, resY + 9, totalW, 5, resRatio,
                awakenedReady ? 0xFFF2B820 : 0xFF8C42D8, awakenedReady ? 0xFFFFFFAA : 0xFFD8A0FF, 4);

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
            String footer = "Skill [1/2/3] | [RMB] Defend | [SPACE] Evade | [4] Back";
            gg.drawString(font, footer, (sw - font.width(footer)) / 2, cardY + cardH + 3, 0xFFFFE888, true);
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
            String footer = "Defense Skill [1/2/3] | [SPACE] Evade | [4] Back";
            gg.drawString(font, footer, (sw - font.width(footer)) / 2, cardY + cardH + 3, 0xFF98EEFF, true);
        } else {
            String atkHint = spec.type().hasAttackSkills() ? "[1] Skills >" : "[1]";
            String defHint = spec.type().hasDefendSkills() ? "[2] Skills / RMB" : "[2 / RMB] Parry";
            int defCdShown = spec.type().hasDefendSkills() ? cooldown : reactCd;
            int defMaxShown = spec.type().hasDefendSkills() ? maxCd : reactMaxCd;
            drawCommandCard(gg, font, startX, cardY, cardW, cardH, "ATTACK", atkHint,
                    spec.type().hasAttackSkills() ? auraPrimary : 0xFFB84444,
                    spec.type().hasAttackSkills() ? auraSecondary : 0xFFFF9878,
                    activeCmd == BeybladeCommandPayload.CMD_ATTACK, cooldown, maxCd);
            drawCommandCard(gg, font, startX + cardW + gap, cardY, cardW, cardH, "DEFEND", defHint,
                    spec.type().hasDefendSkills() ? auraPrimary : 0xFF3E84CC,
                    spec.type().hasDefendSkills() ? auraSecondary : 0xFF88E0FF,
                    activeCmd == BeybladeCommandPayload.CMD_DEFEND, defCdShown, defMaxShown);
            drawCommandCard(gg, font, startX + (cardW + gap) * 2, cardY, cardW, cardH, "EVADE", "[3 / SPACE]",
                    0xFF3EA84E, 0xFF88FF98, activeCmd == BeybladeCommandPayload.CMD_EVADE, reactCd, reactMaxCd);

            String skillsPrompt;
            if (spec.type() == BeybladeCatalog.BeybladeType.BALANCE) {
                skillsPrompt = "1=Balance Attack | 2=Balance Defend | RMB=Parry | 3=Evade";
            } else if (spec.type().hasAttackSkills() && spec.type().hasDefendSkills()) {
                skillsPrompt = "1=Steal Attack | 2=Steal Defend | 3=Evade";
            } else if (spec.type().hasDefendSkills()) {
                skillsPrompt = "1=Bump | 2=Defense Skills | 3=Evade";
            } else {
                skillsPrompt = "1=Attack Skills | 2=Defend | 3=Evade";
            }
            String footer = mode == BeystadiumBlock.StadiumMode.TRAINING
                    ? skillsPrompt + " | [SHIFT] Stop"
                    : skillsPrompt;
            gg.drawString(font, footer, (sw - font.width(footer)) / 2, cardY + cardH + 3, 0xFFD4D4D4, true);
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
        // Authentic Minecraft Hotbar-slot style command button with beveled stone borders
        int bg = active ? ((baseColor & 0x00FFFFFF) | 0xD4000000) : 0xD83A3A3A;
        gg.fill(x, y, x + w, y + h, bg);
        gg.fill(x, y, x + w, y + 1, active ? 0xFFFFFFFF : 0xFF6E6E6E);
        gg.fill(x, y, x + 1, y + h, active ? 0xFFFFFFFF : 0xFF6E6E6E);
        gg.fill(x, y + h - 1, x + w, y + h, 0xFF141414);
        gg.fill(x + w - 1, y, x + w, y + h, 0xFF141414);
        if (active) {
            gg.renderOutline(x - 1, y - 1, w + 2, h + 2, 0xFFFFE055);
            gg.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, glowColor);
        } else if (cooldownTicks == 0) {
            gg.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, baseColor);
            // Crisp green ready-pip in top-right corner so player sees instant availability at a glance!
            gg.fill(x + w - 4, y + 2, x + w - 2, y + 4, 0xFF66FF78);
        }

        if (cooldownTicks > 0 && !active) {
            float cdFrac = Math.min(1.0f, cooldownTicks / (float) Math.max(1, maxCd));
            int cdH = Math.round((h - 2) * cdFrac);
            gg.fill(x + 1, y + h - 1 - cdH, x + w - 1, y + h - 1, 0x99101010);
        }

        String displayTitle = title;
        while (font.width(displayTitle) > w - 6 && displayTitle.length() > 4) {
            displayTitle = displayTitle.substring(0, displayTitle.length() - 2) + ".";
        }
        int titleColor = active ? 0xFFFFFFFF : (cooldownTicks > 0 ? 0xFF909090 : glowColor);
        gg.drawString(font, displayTitle, x + (w - font.width(displayTitle)) / 2, y + 5, titleColor, true);

        String sub = active ? "ACTIVE!" : (cooldownTicks > 0 ? String.format("%.1fs", cooldownTicks / 20.0f) : keyHint);
        gg.drawString(font, sub, x + (w - font.width(sub)) / 2, y + 17, active ? 0xFFFFFF88 : 0xFFD0D0D0, true);
    }

    private BladerBattleController() {}
}
