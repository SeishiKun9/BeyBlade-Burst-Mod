package com.beybladeburst.mod.item;

import com.beybladeburst.mod.registry.BeybladeCatalog;
import com.beybladeburst.mod.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;

import java.util.List;

/**
 * Modular Beyblade part crafted at the 1x2 Beyblade Workbench:
 *   - HEAD   (Energy Layer)
 *   - BODY   (Forge Disc)
 *   - DRIVER (Performance Tip)
 */
public class BeybladePartItem extends Item {
    public enum PartKind {
        HEAD("Head", "Energy Layer", ChatFormatting.AQUA),
        BODY("Body", "Forge Disc", ChatFormatting.GRAY),
        DRIVER("Driver", "Performance Tip", ChatFormatting.RED);

        private final String shortLabel;
        private final String fullLabel;
        private final ChatFormatting color;

        PartKind(String shortLabel, String fullLabel, ChatFormatting color) {
            this.shortLabel = shortLabel;
            this.fullLabel = fullLabel;
            this.color = color;
        }

        public String shortLabel() {
            return shortLabel;
        }

        public String fullLabel() {
            return fullLabel;
        }

        public ChatFormatting color() {
            return color;
        }
    }

    private static final String TAG_BEY_ID = "PartBeyId";
    private final PartKind kind;

    public BeybladePartItem(PartKind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    public PartKind getKind() {
        return kind;
    }

    public static String getPartBeyId(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return null;
        }
        CompoundTag tag = data.copyTag();
        String id = tag.getString(TAG_BEY_ID);
        return id.isEmpty() ? null : id;
    }

    public static ItemStack createPart(PartKind kind, BeybladeCatalog.BeybladeSpec spec) {
        Item item = switch (kind) {
            case HEAD -> ModItems.BEYBLADE_HEAD.get();
            case BODY -> ModItems.BEYBLADE_BODY.get();
            case DRIVER -> ModItems.BEYBLADE_DRIVER.get();
        };
        ItemStack stack = new ItemStack(item);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(TAG_BEY_ID, spec.id()));
        return stack;
    }

    public static String extractPartDisplayName(PartKind kind, BeybladeCatalog.BeybladeSpec spec) {
        // Special integrated-disc layer (Nightmare Longinus has its Forge Disc integrated directly into the layer!)
        if (spec.id().equals("nightmare_longinus_destroy")) {
            return switch (kind) {
                case HEAD -> "Nightmare Longinus Layer";
                case BODY -> "Integrated Metal Disc";
                case DRIVER -> "Destroy Tip";
            };
        }
        String[] words = spec.displayName().split(" ");
        if (words.length < 3) {
            return spec.displayName() + " " + kind.shortLabel();
        }
        // Handle multi-word drivers like "Ultimate Reboot"
        boolean twoWordDriver = words.length >= 4 && words[words.length - 2].equalsIgnoreCase("Ultimate");
        int driverStart = twoWordDriver ? words.length - 2 : words.length - 1;
        int bodyStart = Math.max(1, driverStart - 1);

        return switch (kind) {
            case HEAD -> String.join(" ", java.util.Arrays.copyOfRange(words, 0, bodyStart)) + " Layer";
            case BODY -> words[bodyStart] + " Disc";
            case DRIVER -> String.join(" ", java.util.Arrays.copyOfRange(words, driverStart, words.length)) + " Tip";
        };
    }

    @Override
    public Component getName(ItemStack stack) {
        String beyId = getPartBeyId(stack);
        if (beyId != null) {
            BeybladeCatalog.BeybladeSpec spec = BeybladeCatalog.getOrDefault(beyId);
            return Component.literal(kind.shortLabel() + ": " + extractPartDisplayName(kind, spec))
                    .withStyle(kind.color());
        }
        return super.getName(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String beyId = getPartBeyId(stack);
        tooltip.add(Component.literal("Part Type: " + kind.fullLabel()).withStyle(kind.color()));
        if (beyId != null) {
            BeybladeCatalog.BeybladeSpec spec = BeybladeCatalog.getOrDefault(beyId);
            tooltip.add(Component.literal("From: " + spec.displayName() + " (" + spec.systemLabel() + ")").withStyle(ChatFormatting.GOLD));
            tooltip.add(Component.empty()
                    .append(Component.literal("HP " + spec.health()).withStyle(ChatFormatting.RED))
                    .append(Component.literal("  ATK " + spec.attack()).withStyle(ChatFormatting.GOLD))
                    .append(Component.literal("  DEF " + spec.defense()).withStyle(ChatFormatting.AQUA))
                    .append(Component.literal("  STA " + spec.stamina()).withStyle(ChatFormatting.GREEN))
                    .append(Component.literal("  SPD " + spec.speed()).withStyle(ChatFormatting.YELLOW)));
        } else {
            tooltip.add(Component.literal("Blank Part Template — Craft specific parts at the Beyblade Workbench!").withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.literal("Place Head + Body + Driver in ANY slots of a Crafting Table to assemble!").withStyle(ChatFormatting.DARK_GRAY));
    }
}
