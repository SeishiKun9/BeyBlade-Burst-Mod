package com.beybladeburst.mod.client;

import com.beybladeburst.mod.item.LauncherItem;
import com.beybladeburst.mod.menu.LauncherWorkbenchMenu;
import com.beybladeburst.mod.network.LauncherWorkbenchPayload;
import com.beybladeburst.mod.registry.ModItems;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive Bey Launcher Workbench GUI:
 *   - Top launcher type selector: [BeyLogger Grip] | [Sword Launcher]
 *   - Left 4x4 grid of ALL 16 Minecraft Dye Colors with live swatches & ownership dots
 *   - Right live 3D dyed Launcher preview, ingredient have/need counts & [CRAFT LAUNCHER] button!
 */
public class LauncherWorkbenchScreen extends AbstractContainerScreen<LauncherWorkbenchMenu> {
    private record SwatchRect(DyeColor color, int x, int y) {}
    private record IngredientRect(ItemStack stack, int x, int y) {}

    private boolean swordStyle = false;
    private DyeColor selectedColor = DyeColor.BLUE;
    private final List<SwatchRect> swatches = new ArrayList<>();
    private final List<IngredientRect> ingredients = new ArrayList<>();
    private Button craftLauncherButton;

    public LauncherWorkbenchScreen(LauncherWorkbenchMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
        this.imageWidth = 236;
        this.imageHeight = 206;
    }

    @Override
    protected void init() {
        super.init();
        // Auto-select the first dye color already in the player's inventory for instant crafting!
        if (this.minecraft != null && this.minecraft.player != null) {
            Inventory inv = this.minecraft.player.getInventory();
            for (DyeColor c : DyeColor.values()) {
                if (LauncherWorkbenchMenu.countItem(inv, DyeItem.byColor(c)) > 0) {
                    this.selectedColor = c;
                    break;
                }
            }
        }

        int x = this.leftPos;
        int y = this.topPos;

        this.addRenderableWidget(Button.builder(Component.literal("BeyLogger Grip"), b -> this.swordStyle = false)
                .bounds(x + 8, y + 18, 108, 16).build());
        this.addRenderableWidget(Button.builder(Component.literal("Sword Launcher"), b -> this.swordStyle = true)
                .bounds(x + 120, y + 18, 108, 16).build());

        this.craftLauncherButton = this.addRenderableWidget(Button.builder(Component.literal("Craft Launcher"), b ->
                PacketDistributor.sendToServer(new LauncherWorkbenchPayload(swordStyle, (byte) selectedColor.ordinal())))
                .bounds(x + 100, y + 92, 126, 18).build());
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (SwatchRect sw : swatches) {
                if (mouseX >= sw.x() && mouseX < sw.x() + 18 && mouseY >= sw.y() && mouseY < sw.y() + 18) {
                    this.selectedColor = sw.color();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderBg(GuiGraphics gg, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        swatches.clear();
        ingredients.clear();

        // Authentic Vanilla Minecraft beveled container window (#C6C6C6 Crafting/Smithing Table style)
        McUiHelper.drawVanillaPanel(gg, x, y, imageWidth, imageHeight);

        // Active launcher style underline
        int tabX = swordStyle ? x + 120 : x + 8;
        gg.fill(tabX, y + 34, tabX + 108, y + 36, 0xFF3F76E4);

        // Left 4x4 Vanilla Slot Grid rendering REAL Minecraft Dye Items!
        int gridX = x + 8;
        int gridY = y + 38;
        McUiHelper.drawRecessedBox(gg, gridX, gridY, 80, 74, 0xFF7A7A7A);

        boolean creative = this.minecraft != null && this.minecraft.player != null && this.minecraft.player.getAbilities().instabuild;
        Inventory inv = this.minecraft != null && this.minecraft.player != null ? this.minecraft.player.getInventory() : null;
        if (this.craftLauncherButton != null && this.minecraft != null && this.minecraft.player != null) {
            this.craftLauncherButton.active = LauncherWorkbenchMenu.canCraft(this.minecraft.player, swordStyle, selectedColor);
        }

        DyeColor[] allColors = DyeColor.values();
        for (int i = 0; i < allColors.length; i++) {
            DyeColor c = allColors[i];
            int col = i % 4;
            int row = i / 4;
            int sx = gridX + 4 + col * 18;
            int sy = gridY + 1 + row * 18;
            boolean sel = c == selectedColor;
            boolean hasDye = creative || (inv != null && LauncherWorkbenchMenu.countItem(inv, DyeItem.byColor(c)) > 0);

            int slotFill = sel ? 0xFFB8CCE0 : (hasDye ? McUiHelper.SLOT_BG : 0xFF6B6B6B);
            McUiHelper.drawRecessedBox(gg, sx, sy, 18, 18, slotFill);
            gg.renderItem(new ItemStack(DyeItem.byColor(c)), sx + 1, sy + 1);
            if (sel) {
                gg.renderOutline(sx, sy, 18, 18, 0xFFFFFF55);
            }
            swatches.add(new SwatchRect(c, sx, sy));
        }

        // Right Vanilla recessed 3D Dyed Launcher Preview & Recipe Card
        int cardX = x + 94;
        int cardY = y + 38;
        int cardW = 134;
        McUiHelper.drawRecessedBox(gg, cardX, cardY, cardW, 74, 0xFFB0B0B0);

        ItemStack preview = swordStyle
                ? ModItems.SWORD_LAUNCHER.get().getDefaultInstance()
                : ModItems.CUSTOM_LOGGER_LAUNCHER.get().getDefaultInstance();
        LauncherItem.applyDyeColor(preview, selectedColor);
        McUiHelper.drawVanillaSlot(gg, cardX + 3, cardY + 3);
        gg.renderItem(preview, cardX + 4, cardY + 4);

        String titleLine = trimToWidth(preview.getHoverName().getString(), 104);
        gg.drawString(this.font, titleLine, cardX + 24, cardY + 4, 0xFF1F1F1F, false);
        gg.drawString(this.font, "16 Minecraft Dyes", cardX + 24, cardY + 14, 0xFF285C88, false);

        List<ItemStack> recipe = LauncherWorkbenchMenu.getRecipe(swordStyle, selectedColor);
        int rx = cardX + 4;
        int ry = cardY + 25;
        int step = recipe.size() >= 5 ? 25 : 30;
        for (ItemStack req : recipe) {
            int have = inv != null ? LauncherWorkbenchMenu.countItem(inv, req.getItem()) : 0;
            McUiHelper.drawVanillaSlot(gg, rx - 1, ry - 1);
            gg.renderItem(req, rx, ry);
            int col = (creative || have >= req.getCount()) ? 0xFF166820 : 0xFFAA1818;
            gg.drawString(this.font, (creative ? req.getCount() : have) + "/" + req.getCount(), rx, ry + 18, col, false);
            ingredients.add(new IngredientRect(req, rx, ry));
            rx += step;
        }

        String hint = "Select any Dye to customize your Launcher color";
        gg.drawString(this.font, trimToWidth(hint, imageWidth - 16), x + 8, y + 114, McUiHelper.TEXT_DARK, false);

        // Centered Authentic Vanilla Player Inventory slots
        int invX = x + 36;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                McUiHelper.drawVanillaSlot(gg, invX + col * 18, y + 123 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            McUiHelper.drawVanillaSlot(gg, invX + col * 18, y + 181);
        }
    }

    private String trimToWidth(String text, int maxW) {
        String s = text;
        while (this.font.width(s) > maxW && s.length() > 4) {
            s = s.substring(0, s.length() - 2) + ".";
        }
        return s;
    }

    @Override
    protected void renderLabels(GuiGraphics gg, int mouseX, int mouseY) {
        gg.drawString(this.font, this.title, 8, 6, McUiHelper.TEXT_DARK, false);
    }

    @Override
    public void render(GuiGraphics gg, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(gg, mouseX, mouseY, partialTick);
        super.render(gg, mouseX, mouseY, partialTick);
        this.renderTooltip(gg, mouseX, mouseY);

        for (SwatchRect sw : swatches) {
            if (mouseX >= sw.x() && mouseX < sw.x() + 18 && mouseY >= sw.y() && mouseY < sw.y() + 18) {
                gg.renderTooltip(this.font, new ItemStack(DyeItem.byColor(sw.color())), mouseX, mouseY);
                return;
            }
        }
        for (IngredientRect ing : ingredients) {
            if (mouseX >= ing.x() && mouseX < ing.x() + 16 && mouseY >= ing.y() && mouseY < ing.y() + 16) {
                gg.renderTooltip(this.font, ing.stack(), mouseX, mouseY);
                return;
            }
        }
    }
}
