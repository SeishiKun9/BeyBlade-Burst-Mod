package com.beybladeburst.mod.client;

import com.beybladeburst.mod.network.RefereeChoicePayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Interactive 2-step WBBA Arena Referee confirmation screen:
 *   Step 1: Choose [PvNPC — Battle Arena NPCs] or [PVP — Player vs. Player]
 *   Step 2: Explicit confirmation ([✓ CONFIRM] / [← BACK]) before locking the court!
 */
public class RefereeMatchScreen extends Screen {
    private final BlockPos stadiumPos;
    private final boolean brawlArena;
    private final boolean currentPurePvp;

    private Boolean pendingPurePvp = null; // null = Step 1 (Choose), non-null = Step 2 (Confirm)

    public RefereeMatchScreen(BlockPos stadiumPos, boolean brawlArena, boolean currentPurePvp) {
        super(Component.literal("WBBA Arena Referee"));
        this.stadiumPos = stadiumPos;
        this.brawlArena = brawlArena;
        this.currentPurePvp = currentPurePvp;
    }

    @Override
    protected void init() {
        this.clearWidgets();
        int panelW = 248;
        int panelH = 148;
        int px = (this.width - panelW) / 2;
        int py = (this.height - panelH) / 2;

        if (pendingPurePvp == null) {
            this.addRenderableWidget(Button.builder(Component.literal("⚔ PvNPC — Battle Arena NPCs"), b -> {
                this.pendingPurePvp = false;
                this.init();
            }).bounds(px + 18, py + 58, panelW - 36, 22).build());

            this.addRenderableWidget(Button.builder(Component.literal("🏆 PVP — Player vs. Player"), b -> {
                this.pendingPurePvp = true;
                this.init();
            }).bounds(px + 18, py + 86, panelW - 36, 22).build());

            this.addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> this.onClose())
                    .bounds(px + (panelW - 84) / 2, py + 116, 84, 20).build());
        } else {
            this.addRenderableWidget(Button.builder(Component.literal("✓ CONFIRM MATCH"), b -> {
                PacketDistributor.sendToServer(new RefereeChoicePayload(this.stadiumPos, this.pendingPurePvp));
                this.onClose();
            }).bounds(px + 18, py + 106, 116, 22).build());

            this.addRenderableWidget(Button.builder(Component.literal("← Back"), b -> {
                this.pendingPurePvp = null;
                this.init();
            }).bounds(px + 142, py + 106, 88, 22).build());
        }
    }

    @Override
    public void render(GuiGraphics gg, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(gg, mouseX, mouseY, partialTick);
        int panelW = 248;
        int panelH = 148;
        int px = (this.width - panelW) / 2;
        int py = (this.height - panelH) / 2;

        // Sleek Minecraft Stone + Tournament Gold Accent Panel
        McUiHelper.drawVanillaPanel(gg, px, py, panelW, panelH);
        McUiHelper.drawHudFrame(gg, px + 8, py + 8, panelW - 16, 24, brawlArena ? 0xFFFF4444 : 0xFF3FA8FF);

        String header = brawlArena ? "WBBA REFEREE • 6-PLAYER BRAWL" : "WBBA REFEREE • 1v1 STADIUM";
        gg.drawString(this.font, header, px + (panelW - this.font.width(header)) / 2, py + 13, 0xFFFFE066, true);
        String curLine = "Current Mode: " + (currentPurePvp ? "PURE PVP (Players Only)" : "PvNPC (Arena Bladers Active)");
        gg.drawString(this.font, curLine, px + (panelW - this.font.width(curLine)) / 2, py + 23, currentPurePvp ? 0xFF66EEFF : 0xFF98FF88, true);

        if (pendingPurePvp == null) {
            String q = "Choose your battle format for this court:";
            gg.drawString(this.font, q, px + (panelW - this.font.width(q)) / 2, py + 41, McUiHelper.TEXT_DARK, false);
        } else {
            McUiHelper.drawRecessedBox(gg, px + 14, py + 40, panelW - 28, 56, 0xFF282B34);
            String title = pendingPurePvp ? "CONFIRM: PURE PVP MATCH" : "CONFIRM: PvNPC BATTLE";
            int col = pendingPurePvp ? 0xFF66EEFF : 0xFFFFD844;
            gg.drawString(this.font, title, px + (panelW - this.font.width(title)) / 2, py + 48, col, true);

            String line1 = pendingPurePvp
                    ? "All Arena NPCs on this stadium will step back"
                    : "Arena Blader NPCs will activate on this court";
            String line2 = pendingPurePvp
                    ? "so real players can duel uninterrupted!"
                    : "so you can battle NPCs anytime!";
            gg.drawString(this.font, line1, px + (panelW - this.font.width(line1)) / 2, py + 64, 0xFFE8ECF4, true);
            gg.drawString(this.font, line2, px + (panelW - this.font.width(line2)) / 2, py + 76, 0xFFC4CCD8, true);
        }

        super.render(gg, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
