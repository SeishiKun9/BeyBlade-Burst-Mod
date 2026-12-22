package com.beybladeburst.mod.client;

import com.beybladeburst.mod.item.BeybladePartItem;
import com.beybladeburst.mod.menu.BeybladeWorkbenchMenu;
import com.beybladeburst.mod.network.WorkbenchCraftPayload;
import com.beybladeburst.mod.recipe.BeybladePartRecipes;
import com.beybladeburst.mod.registry.BeybladeCatalog;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive 1x2 Beyblade Workbench GUI Screen for crafting & upgrading Head / Body / Driver parts:
 *   - Top tabs: [HEAD], [BODY], [DRIVER]
 *   - Left scrollable list of all 31 Beyblades (Burst -> Evolution -> Turbo)
 *   - Right recipe card displaying previous-series Upgrade Part(s) + raw materials with live have/need counts & hover tooltips
 *   - Once crafted, place Head + Body + Driver in ANY slots of a normal Crafting Table to assemble!
 */
public class BeybladeWorkbenchScreen extends AbstractContainerScreen<BeybladeWorkbenchMenu> {
    private static final int VISIBLE_ROWS = 5;

    private record DisplayIngredient(ItemStack stack, int have, int need, int x, int y) {}

    private BeybladePartItem.PartKind activeTab = BeybladePartItem.PartKind.HEAD;
    private int selectedIndex = 0;
    private int scrollOffset = 0;
    private final List<DisplayIngredient> renderedIngredients = new ArrayList<>();

    private Button craftPartButton;

    public BeybladeWorkbenchScreen(BeybladeWorkbenchMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
        this.imageWidth = 236;
        this.imageHeight = 206;
    }

    @Override
    protected void init() {
        super.init();
        int x = this.leftPos;
        int y = this.topPos;

        // 3 Part Mode Tabs across the top
        this.addRenderableWidget(Button.builder(Component.literal("HEAD"), b -> selectTab(BeybladePartItem.PartKind.HEAD))
                .bounds(x + 8, y + 18, 70, 16).build());
        this.addRenderableWidget(Button.builder(Component.literal("BODY"), b -> selectTab(BeybladePartItem.PartKind.BODY))
                .bounds(x + 83, y + 18, 70, 16).build());
        this.addRenderableWidget(Button.builder(Component.literal("DRIVER"), b -> selectTab(BeybladePartItem.PartKind.DRIVER))
                .bounds(x + 158, y + 18, 70, 16).build());

        // Scroll Up / Down buttons for the 31-Beyblade list
        this.addRenderableWidget(Button.builder(Component.literal("▲"), b -> scrollBy(-3))
                .bounds(x + 94, y + 38, 14, 16).build());
        this.addRenderableWidget(Button.builder(Component.literal("▼"), b -> scrollBy(3))
                .bounds(x + 94, y + 94, 14, 16).build());

        // Craft / Upgrade button
        this.craftPartButton = this.addRenderableWidget(Button.builder(Component.literal("Craft Head"), b -> sendCraftPart())
                .bounds(x + 114, y + 92, 112, 18).build());

        updateCraftButtonLabel();
    }

    private void selectTab(BeybladePartItem.PartKind kind) {
        this.activeTab = kind;
        updateCraftButtonLabel();
    }

    private void updateCraftButtonLabel() {
        if (this.craftPartButton == null) {
            return;
        }
        BeybladeCatalog.BeybladeSpec spec = BeybladeCatalog.ALL.get(selectedIndex);
        boolean upgrade = !BeybladePartRecipes.getRecipe(activeTab, spec).requiredPrevBeyIds().isEmpty();
        this.craftPartButton.setMessage(Component.literal((upgrade ? "Upgrade " : "Craft ") + activeTab.shortLabel()));
    }

    private void scrollBy(int delta) {
        int maxScroll = Math.max(0, BeybladeCatalog.ALL.size() - VISIBLE_ROWS);
        this.scrollOffset = Math.max(0, Math.min(maxScroll, this.scrollOffset + delta));
    }

    private void sendCraftPart() {
        byte action = switch (activeTab) {
            case HEAD -> WorkbenchCraftPayload.ACTION_CRAFT_HEAD;
            case BODY -> WorkbenchCraftPayload.ACTION_CRAFT_BODY;
            case DRIVER -> WorkbenchCraftPayload.ACTION_CRAFT_DRIVER;
        };
        PacketDistributor.sendToServer(new WorkbenchCraftPayload(action, selectedIndex));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int listX = this.leftPos + 8;
            int listY = this.topPos + 38;
            if (mouseX >= listX && mouseX < listX + 84 && mouseY >= listY && mouseY < listY + VISIBLE_ROWS * 14) {
                int row = (int) ((mouseY - listY) / 14);
                int idx = scrollOffset + row;
                if (idx >= 0 && idx < BeybladeCatalog.ALL.size()) {
                    this.selectedIndex = idx;
                    updateCraftButtonLabel();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY != 0.0) {
            scrollBy(scrollY > 0 ? -1 : 1);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    protected void renderBg(GuiGraphics gg, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        renderedIngredients.clear();

        // Sleek dark-steel WBBA Workshop panel
        gg.fill(x, y, x + imageWidth, y + imageHeight, 0xF0181C26);
        gg.renderOutline(x, y, imageWidth, imageHeight, 0xFF42C8F0);
        gg.fill(x + 1, y + 1, x + imageWidth - 1, y + 15, 0xFF232A3A);

        // Active tab highlight underline
        int tabX = switch (activeTab) {
            case HEAD -> x + 8;
            case BODY -> x + 83;
            case DRIVER -> x + 158;
        };
        gg.fill(tabX, y + 34, tabX + 70, y + 36, 0xFFFFCC33);

        // Left Beyblade selector box
        int listX = x + 8;
        int listY = y + 38;
        gg.fill(listX, listY, listX + 84, listY + 72, 0xFF10131C);
        gg.renderOutline(listX, listY, 84, 72, 0xFF3A4458);

        for (int row = 0; row < VISIBLE_ROWS; row++) {
            int idx = scrollOffset + row;
            if (idx >= BeybladeCatalog.ALL.size()) {
                break;
            }
            BeybladeCatalog.BeybladeSpec spec = BeybladeCatalog.ALL.get(idx);
            int ry = listY + 1 + row * 14;
            boolean sel = idx == selectedIndex;
            if (sel) {
                gg.fill(listX + 1, ry, listX + 83, ry + 13, 0xFF2A4268);
                gg.renderOutline(listX + 1, ry, 82, 13, 0xFF42DCFF);
            }
            String label = trimToWidth(spec.displayName(), 76);
            gg.drawString(this.font, label, listX + 4, ry + 3, sel ? 0xFFFFE466 : 0xFFC8D2E4, false);
        }

        // Right Part Forging / Upgrade Card
        int cardX = x + 112;
        int cardY = y + 38;
        int cardW = 116;
        gg.fill(cardX, cardY, cardX + cardW, cardY + 74, 0xFF131722);
        gg.renderOutline(cardX, cardY, cardW, 74, 0xFF3A4458);

        BeybladeCatalog.BeybladeSpec selSpec = BeybladeCatalog.ALL.get(selectedIndex);
        ItemStack previewPart = BeybladePartItem.createPart(activeTab, selSpec);
        gg.renderItem(previewPart, cardX + 4, cardY + 3);

        String partName = trimToWidth(BeybladePartItem.extractPartDisplayName(activeTab, selSpec), 90);
        gg.drawString(this.font, partName, cardX + 23, cardY + 4, 0xFF56E0FF, false);

        BeybladePartRecipes.PartRecipe recipe = BeybladePartRecipes.getRecipe(activeTab, selSpec);
        boolean isUpgrade = !recipe.requiredPrevBeyIds().isEmpty();
        String tierTag = isUpgrade ? "UPGRADE (" + selSpec.systemLabel() + ")" : "RAW MATS (" + selSpec.systemLabel() + ")";
        gg.drawString(this.font, trimToWidth(tierTag, 90), cardX + 23, cardY + 14, isUpgrade ? 0xFFFFCC33 : 0xFF98E8A8, false);

        // Build ingredient icons: Previous Upgrade Part(s) first, then Raw Materials!
        boolean creative = this.minecraft != null && this.minecraft.player != null && this.minecraft.player.getAbilities().instabuild;
        Inventory inv = this.minecraft != null && this.minecraft.player != null ? this.minecraft.player.getInventory() : null;

        int rx = cardX + 4;
        int ry = cardY + 26;
        int step = (recipe.requiredPrevBeyIds().size() + recipe.rawMaterials().size()) >= 4 ? 27 : 34;

        for (String prevId : recipe.requiredPrevBeyIds()) {
            BeybladeCatalog.BeybladeSpec prevSpec = BeybladeCatalog.getOrDefault(prevId);
            ItemStack prevPart = BeybladePartItem.createPart(activeTab, prevSpec);
            int have = inv != null ? BeybladeWorkbenchMenu.countPart(inv, activeTab, prevId) : 0;
            gg.fill(rx - 1, ry - 1, rx + 17, ry + 17, 0xFF282012);
            gg.renderOutline(rx - 1, ry - 1, 18, 18, 0xFFFFC832);
            gg.renderItem(prevPart, rx, ry);
            int col = (creative || have >= 1) ? 0xFF66FF88 : 0xFFFF5555;
            gg.drawString(this.font, (creative ? "1" : have) + "/1", rx, ry + 18, col, false);
            renderedIngredients.add(new DisplayIngredient(prevPart, have, 1, rx, ry));
            rx += step;
        }
        for (ItemStack req : recipe.rawMaterials()) {
            int have = inv != null ? BeybladeWorkbenchMenu.countRawItem(inv, req.getItem()) : 0;
            gg.renderItem(req, rx, ry);
            int col = (creative || have >= req.getCount()) ? 0xFF66FF88 : 0xFFFF5555;
            gg.drawString(this.font, (creative ? req.getCount() : have) + "/" + req.getCount(), rx, ry + 18, col, false);
            renderedIngredients.add(new DisplayIngredient(req, have, req.getCount(), rx, ry));
            rx += step;
        }

        // Crafting Table assembly hint bar above player inventory
        String hint = "Assemble Head + Body + Driver in ANY Crafting Table!";
        gg.drawString(this.font, hint, x + (imageWidth - this.font.width(hint)) / 2, y + 114, 0xFFFFDC70, false);

        // Centered Player Inventory slot frames
        int invX = x + 36;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(gg, invX + col * 18, y + 123 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(gg, invX + col * 18, y + 181);
        }
    }

    private void drawSlotBox(GuiGraphics gg, int sx, int sy) {
        gg.fill(sx, sy, sx + 18, sy + 18, 0xFF202534);
        gg.renderOutline(sx, sy, 18, 18, 0xFF424C64);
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
        gg.drawString(this.font, this.title, 8, 4, 0xFF56E0FF, true);
        String page = (selectedIndex + 1) + "/" + BeybladeCatalog.ALL.size();
        gg.drawString(this.font, page, imageWidth - this.font.width(page) - 8, 4, 0xFFFFCC33, false);
    }

    @Override
    public void render(GuiGraphics gg, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(gg, mouseX, mouseY, partialTick);
        super.render(gg, mouseX, mouseY, partialTick);
        this.renderTooltip(gg, mouseX, mouseY);

        // Hover tooltip for required previous part(s) and raw material ingredients!
        for (DisplayIngredient ing : renderedIngredients) {
            if (mouseX >= ing.x() && mouseX < ing.x() + 16 && mouseY >= ing.y() && mouseY < ing.y() + 16) {
                gg.renderTooltip(this.font, ing.stack(), mouseX, mouseY);
                break;
            }
        }
    }
}
