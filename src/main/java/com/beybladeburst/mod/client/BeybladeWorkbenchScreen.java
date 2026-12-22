package com.beybladeburst.mod.client;

import com.beybladeburst.mod.item.BeybladePartItem;
import com.beybladeburst.mod.menu.BeybladeWorkbenchMenu;
import com.beybladeburst.mod.network.WorkbenchCraftPayload;
import com.beybladeburst.mod.registry.BeybladeCatalog;
import com.beybladeburst.mod.registry.ModItems;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * Interactive 1x2 Beyblade Workbench GUI Screen:
 *   - Top tabs: [HEAD], [BODY], [DRIVER]
 *   - Left scrollable list of all 31 Beyblades
 *   - Right craft preview with live Survival material counts + [CRAFT] button
 *   - Bottom-right permanent Assembly Station (Head + Body + Driver -> live 3D Beyblade + [FORGE] button)
 */
public class BeybladeWorkbenchScreen extends AbstractContainerScreen<BeybladeWorkbenchMenu> {
    private static final int VISIBLE_ROWS = 5;

    private BeybladePartItem.PartKind activeTab = BeybladePartItem.PartKind.HEAD;
    private int selectedIndex = 0;
    private int scrollOffset = 0;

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
                .bounds(x + 106, y + 38, 14, 16).build());
        this.addRenderableWidget(Button.builder(Component.literal("▼"), b -> scrollBy(3))
                .bounds(x + 106, y + 96, 14, 16).build());

        // Craft selected Head / Body / Driver button
        this.craftPartButton = this.addRenderableWidget(Button.builder(Component.literal("Craft Head"), b -> sendCraftPart())
                .bounds(x + 128, y + 92, 96, 18).build());

        // Assemble Head + Body + Driver -> complete playable 3D Beyblade button
        this.addRenderableWidget(Button.builder(Component.literal("FORGE"), b ->
                PacketDistributor.sendToServer(new WorkbenchCraftPayload(WorkbenchCraftPayload.ACTION_ASSEMBLE, selectedIndex)))
                .bounds(x + 176, y + 183, 52, 16).build());

        updateCraftButtonLabel();
    }

    private void selectTab(BeybladePartItem.PartKind kind) {
        this.activeTab = kind;
        updateCraftButtonLabel();
    }

    private void updateCraftButtonLabel() {
        if (this.craftPartButton != null) {
            this.craftPartButton.setMessage(Component.literal("Craft " + activeTab.shortLabel()));
        }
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
            if (mouseX >= listX && mouseX < listX + 96 && mouseY >= listY && mouseY < listY + VISIBLE_ROWS * 14) {
                int row = (int) ((mouseY - listY) / 14);
                int idx = scrollOffset + row;
                if (idx >= 0 && idx < BeybladeCatalog.ALL.size()) {
                    this.selectedIndex = idx;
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
        gg.fill(listX, listY, listX + 96, listY + 74, 0xFF10131C);
        gg.renderOutline(listX, listY, 96, 74, 0xFF3A4458);

        for (int row = 0; row < VISIBLE_ROWS; row++) {
            int idx = scrollOffset + row;
            if (idx >= BeybladeCatalog.ALL.size()) {
                break;
            }
            BeybladeCatalog.BeybladeSpec spec = BeybladeCatalog.ALL.get(idx);
            int ry = listY + 2 + row * 14;
            boolean sel = idx == selectedIndex;
            if (sel) {
                gg.fill(listX + 1, ry, listX + 95, ry + 13, 0xFF2A4268);
                gg.renderOutline(listX + 1, ry, 94, 13, 0xFF42DCFF);
            }
            String label = trimToWidth(spec.displayName(), 88);
            gg.drawString(this.font, label, listX + 4, ry + 3, sel ? 0xFFFFE466 : 0xFFC8D2E4, false);
        }

        // Right Part Crafting Card
        int cardX = x + 124;
        int cardY = y + 38;
        gg.fill(cardX, cardY, x + 228, cardY + 74, 0xFF131722);
        gg.renderOutline(cardX, cardY, 104, 74, 0xFF3A4458);

        BeybladeCatalog.BeybladeSpec selSpec = BeybladeCatalog.ALL.get(selectedIndex);
        ItemStack previewPart = BeybladePartItem.createPart(activeTab, selSpec);
        gg.renderItem(previewPart, cardX + 4, cardY + 4);

        String partName = trimToWidth(BeybladePartItem.extractPartDisplayName(activeTab, selSpec), 78);
        gg.drawString(this.font, partName, cardX + 24, cardY + 5, 0xFF56E0FF, false);
        gg.drawString(this.font, selSpec.systemLabel(), cardX + 24, cardY + 15, 0xFFAEB8CC, false);

        // Recipe ingredients preview
        List<ItemStack> recipe = BeybladeWorkbenchMenu.getPartRecipe(activeTab, selSpec);
        boolean creative = this.minecraft != null && this.minecraft.player != null && this.minecraft.player.getAbilities().instabuild;
        if (creative) {
            gg.drawString(this.font, "Creative: Free Craft", cardX + 6, cardY + 32, 0xFF66FF88, false);
        } else {
            int rx = cardX + 5;
            int ry = cardY + 28;
            for (ItemStack req : recipe) {
                gg.renderItem(req, rx, ry);
                int have = this.minecraft != null && this.minecraft.player != null
                        ? BeybladeWorkbenchMenu.countItem(this.minecraft.player.getInventory(), req.getItem())
                        : 0;
                int color = have >= req.getCount() ? 0xFF66FF88 : 0xFFFF5555;
                gg.drawString(this.font, have + "/" + req.getCount(), rx + 1, ry + 16, color, false);
                rx += 32;
            }
        }

        // Bottom-left Player Inventory slot frames
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(gg, x + 7 + col * 18, y + 123 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(gg, x + 7 + col * 18, y + 181);
        }

        // Bottom-right Assembly Station (Head + Body + Driver -> Live 3D Beyblade Preview!)
        gg.fill(x + 174, y + 116, x + 230, y + 201, 0xFF121622);
        gg.renderOutline(x + 174, y + 116, 56, 85, 0xFFF2B828);
        gg.drawString(this.font, "ASSEMBLE", x + 179, y + 117, 0xFFFFCC33, false);

        drawSlotBox(gg, x + 179, y + 123);
        drawSlotBox(gg, x + 179, y + 143);
        drawSlotBox(gg, x + 179, y + 163);
        gg.drawString(this.font, "H", x + 199, y + 128, 0xFF56E0FF, false);
        gg.drawString(this.font, "B", x + 199, y + 148, 0xFFD0D8E4, false);
        gg.drawString(this.font, "D", x + 199, y + 168, 0xFFFF6666, false);

        // Live 3D Beyblade assembly preview when a Head part is in the Head slot!
        ItemStack headStack = this.menu.getAssemblyPart(BeybladeWorkbenchMenu.SLOT_HEAD);
        String headBeyId = BeybladePartItem.getPartBeyId(headStack);
        if (headBeyId != null) {
            var holder = ModItems.BEYBLADES.get(headBeyId);
            if (holder != null) {
                gg.renderItem(holder.get().getDefaultInstance(), x + 209, y + 144);
            }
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
    }
}
