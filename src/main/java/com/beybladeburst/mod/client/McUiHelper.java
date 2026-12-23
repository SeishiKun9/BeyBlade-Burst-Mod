package com.beybladeburst.mod.client;

import net.minecraft.client.gui.GuiGraphics;

/**
 * Authentic Vanilla Minecraft beveled UI drawing helpers (Crafting Table / Stonecutter / Hotbar / BossBar style).
 */
public final class McUiHelper {
    public static final int PANEL_BG = 0xFFC6C6C6;
    public static final int PANEL_LIGHT = 0xFFFFFFFF;
    public static final int PANEL_SHADOW = 0xFF555555;
    public static final int BORDER_DARK = 0xFF000000;
    public static final int SLOT_BG = 0xFF8B8B8B;
    public static final int SLOT_SHADOW = 0xFF373737;
    public static final int TEXT_DARK = 0xFF404040;

    /**
     * Draws a classic Minecraft container panel (#C6C6C6 with 1px black border and 2px white/dark-gray bevels).
     */
    public static void drawVanillaPanel(GuiGraphics gg, int x, int y, int w, int h) {
        // Outer 1px black frame (rounded corners like vanilla Minecraft GUIs)
        gg.fill(x + 1, y, x + w - 1, y + h, BORDER_DARK);
        gg.fill(x, y + 1, x + w, y + h - 1, BORDER_DARK);
        // Inner gray body
        gg.fill(x + 1, y + 1, x + w - 1, y + h - 1, PANEL_BG);
        // Top & left bright bevel
        gg.fill(x + 1, y + 1, x + w - 2, y + 3, PANEL_LIGHT);
        gg.fill(x + 1, y + 1, x + 3, y + h - 2, PANEL_LIGHT);
        // Bottom & right dark shadow bevel
        gg.fill(x + 2, y + h - 3, x + w - 1, y + h - 1, PANEL_SHADOW);
        gg.fill(x + w - 3, y + 2, x + w - 1, y + h - 1, PANEL_SHADOW);
        // Corner transition pixels
        gg.fill(x + w - 3, y + 1, x + w - 1, y + 3, PANEL_BG);
        gg.fill(x + 1, y + h - 3, x + 3, y + h - 1, PANEL_BG);
    }

    /**
     * Draws an authentic 18x18 recessed Minecraft inventory slot.
     */
    public static void drawVanillaSlot(GuiGraphics gg, int x, int y) {
        drawRecessedBox(gg, x, y, 18, 18, SLOT_BG);
    }

    /**
     * Draws a recessed Minecraft inset box (dark top-left shadow, white bottom-right highlight).
     */
    public static void drawRecessedBox(GuiGraphics gg, int x, int y, int w, int h, int fillColor) {
        gg.fill(x, y, x + w - 1, y + 1, SLOT_SHADOW);
        gg.fill(x, y, x + 1, y + h - 1, SLOT_SHADOW);
        gg.fill(x + 1, y + h - 1, x + w, y + h, PANEL_LIGHT);
        gg.fill(x + w - 1, y + 1, x + w, y + h, PANEL_LIGHT);
        gg.fill(x + 1, y + 1, x + w - 1, y + h - 1, fillColor);
    }

    /**
     * Draws a Stonecutter-style beveled recipe/list button inside a recessed scroll list.
     */
    public static void drawStoneRow(GuiGraphics gg, int x, int y, int w, int h, boolean selected, boolean hovered) {
        int bg = selected ? 0xFF6B8A9E : (hovered ? 0xFFAFAFAF : 0xFF9C9C9C);
        int top = selected ? 0xFF425968 : 0xFFC8C8C8;
        int bot = selected ? 0xFF9EC2D8 : 0xFF5E5E5E;
        gg.fill(x, y, x + w, y + h, bg);
        gg.fill(x, y, x + w, y + 1, top);
        gg.fill(x, y, x + 1, y + h, top);
        gg.fill(x, y + h - 1, x + w, y + h, bot);
        gg.fill(x + w - 1, y, x + w, y + h, bot);
    }

    /**
     * Draws a sleek Minecraft-style dark obsidian HUD plate with colored top trim & subtle corner bevels.
     */
    public static void drawHudFrame(GuiGraphics gg, int x, int y, int w, int h, int borderHighlight) {
        gg.fill(x + 1, y, x + w - 1, y + h, 0xD8151820);
        gg.fill(x, y + 1, x + w, y + h - 1, 0xD8151820);
        gg.renderOutline(x, y, w, h, 0xFF0A0C10);
        gg.fill(x + 1, y + 1, x + w - 1, y + 3, borderHighlight);
        gg.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, 0xFF282D3A);
    }

    /**
     * Draws a crisp compact status pill badge (for Type, Spin L/R, Mode, or Center King tags).
     */
    public static int drawBadge(GuiGraphics gg, net.minecraft.client.gui.Font font, int x, int y, String text, int accentRgb, int textColor) {
        int w = font.width(text) + 6;
        gg.fill(x, y, x + w, y + 10, 0xEE1D222E);
        gg.fill(x, y, x + 2, y + 10, 0xFF000000 | (accentRgb & 0x00FFFFFF));
        gg.renderOutline(x, y, w, 10, 0xFF090B10);
        gg.drawString(font, text, x + 4, y + 1, textColor, true);
        return w;
    }

    /**
     * Draws a Minecraft BossBar / XP-style segmented status bar with top shine.
     */
    public static void drawMinecraftBar(
            GuiGraphics gg, int x, int y, int w, int h, float ratio,
            int fillColor, int shineColor, int segments
    ) {
        float clamped = Math.max(0.0f, Math.min(1.0f, ratio));
        gg.fill(x, y, x + w, y + h, 0xFF1A1A1A);
        gg.renderOutline(x, y, w, h, 0xFF000000);
        int innerW = Math.max(0, w - 2);
        int fillW = Math.round(innerW * clamped);
        if (fillW > 0) {
            gg.fill(x + 1, y + 1, x + 1 + fillW, y + h - 1, fillColor);
            if (h >= 4) {
                gg.fill(x + 1, y + 1, x + 1 + fillW, y + 2, shineColor);
            }
        }
        // Vanilla notch dividers like Minecraft's BossBar
        if (segments > 1 && innerW >= segments * 4) {
            for (int i = 1; i < segments; i++) {
                int nx = x + 1 + (innerW * i) / segments;
                gg.fill(nx, y + 1, nx + 1, y + h - 1, 0x66000000);
            }
        }
    }

    /**
     * Draws a crisp 7x7 Minecraft pixel-art Heart icon (Health / Burst Integrity).
     */
    public static void drawHeartIcon(GuiGraphics gg, int x, int y, boolean critical) {
        int c = critical ? 0xFFFF7070 : 0xFFE62828;
        int hi = 0xFFFFB0B0;
        gg.fill(x + 1, y, x + 3, y + 1, 0xFF000000);
        gg.fill(x + 4, y, x + 6, y + 1, 0xFF000000);
        gg.fill(x, y + 1, x + 7, y + 4, 0xFF000000);
        gg.fill(x + 1, y + 4, x + 6, y + 5, 0xFF000000);
        gg.fill(x + 2, y + 5, x + 5, y + 6, 0xFF000000);
        gg.fill(x + 3, y + 6, x + 4, y + 7, 0xFF000000);

        gg.fill(x + 1, y + 1, x + 3, y + 4, c);
        gg.fill(x + 4, y + 1, x + 6, y + 4, c);
        gg.fill(x + 2, y + 2, x + 5, y + 5, c);
        gg.fill(x + 3, y + 5, x + 4, y + 6, c);
        gg.fill(x + 1, y + 1, x + 2, y + 2, hi);
    }

    /**
     * Draws a crisp 7x7 Minecraft pixel-art Armor Shield icon (Defense / Guard Stability).
     */
    public static void drawShieldIcon(GuiGraphics gg, int x, int y, boolean activeGuard) {
        int c = activeGuard ? 0xFF56E4FF : 0xFFB8C4D4;
        int hi = activeGuard ? 0xFFD8FFFF : 0xFFFFFFFF;
        gg.fill(x, y, x + 7, y + 4, 0xFF000000);
        gg.fill(x + 1, y + 4, x + 6, y + 6, 0xFF000000);
        gg.fill(x + 2, y + 6, x + 5, y + 7, 0xFF000000);

        gg.fill(x + 1, y + 1, x + 6, y + 4, c);
        gg.fill(x + 2, y + 4, x + 5, y + 6, c);
        gg.fill(x + 1, y + 1, x + 3, y + 3, hi);
    }

    /**
     * Draws a crisp 7x7 Minecraft pixel-art Stamina / Spin Bolt icon.
     */
    public static void drawStaminaIcon(GuiGraphics gg, int x, int y, boolean low) {
        int c = low ? 0xFFFFB830 : 0xFF66E844;
        int hi = 0xFFE8FFAA;
        gg.fill(x + 3, y, x + 6, y + 2, 0xFF000000);
        gg.fill(x + 1, y + 2, x + 6, y + 5, 0xFF000000);
        gg.fill(x + 2, y + 5, x + 5, y + 7, 0xFF000000);

        gg.fill(x + 3, y + 1, x + 5, y + 3, hi);
        gg.fill(x + 2, y + 3, x + 5, y + 4, c);
        gg.fill(x + 3, y + 4, x + 4, y + 6, c);
    }

    private McUiHelper() {}
}
