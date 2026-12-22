package com.beybladeburst.mod.registry;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.item.BeybladeItem;
import com.beybladeburst.mod.item.LauncherItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(BeybladeBurstMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BeybladeBurstMod.MOD_ID);

    public static final DeferredItem<BlockItem> WBBA_BEYSTADIUM =
            ITEMS.registerSimpleBlockItem("wbba_beystadium", ModBlocks.WBBA_BEYSTADIUM);

    // 4 BeyLogger + Ergonomic Grip String Launchers + Xcalibur Sword Launcher
    public static final DeferredItem<LauncherItem> DARK_LOGGER_LAUNCHER = ITEMS.register(
            "dark_logger_launcher",
            () -> new LauncherItem(1.65f, 9, true, "Beyblade Burst / Evolution • BeyLogger Grip String", false, new Item.Properties().stacksTo(1))
    );
    public static final DeferredItem<LauncherItem> GOLD_LOGGER_LAUNCHER = ITEMS.register(
            "gold_logger_launcher",
            () -> new LauncherItem(1.65f, 9, true, "Beyblade Burst / Evolution • BeyLogger Grip String", false, new Item.Properties().stacksTo(1))
    );
    public static final DeferredItem<LauncherItem> BLUE_LOGGER_LAUNCHER = ITEMS.register(
            "blue_logger_launcher",
            () -> new LauncherItem(1.70f, 9, true, "Beyblade Burst / Evolution • BeyLogger Grip String", false, new Item.Properties().stacksTo(1))
    );
    public static final DeferredItem<LauncherItem> PURPLE_LOGGER_LAUNCHER = ITEMS.register(
            "purple_logger_launcher",
            () -> new LauncherItem(1.70f, 9, true, "Beyblade Burst / Evolution • BeyLogger Grip String", false, new Item.Properties().stacksTo(1))
    );
    public static final DeferredItem<LauncherItem> SWORD_LAUNCHER = ITEMS.register(
            "sword_launcher",
            () -> new LauncherItem(1.85f, 12, true, "Burst / Evolution / Turbo • Xcalibur Sword Launcher", true, new Item.Properties().stacksTo(1))
    );

    public static final Map<String, DeferredItem<BeybladeItem>> BEYBLADES = registerAllBeyblades();

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ATTACK_TAB =
            CREATIVE_TABS.register("attack_types", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.beybladeburst.attack_types"))
                    .icon(() -> BEYBLADES.get("cho_z_valkyrie_zenith_evolution").get().getDefaultInstance())
                    .displayItems((params, output) -> {
                        output.accept(WBBA_BEYSTADIUM.get());
                        output.accept(DARK_LOGGER_LAUNCHER.get());
                        output.accept(GOLD_LOGGER_LAUNCHER.get());
                        output.accept(BLUE_LOGGER_LAUNCHER.get());
                        output.accept(PURPLE_LOGGER_LAUNCHER.get());
                        output.accept(SWORD_LAUNCHER.get());
                        for (DeferredItem<BeybladeItem> item : BEYBLADES.values()) {
                            output.accept(item.get());
                        }
                    })
                    .build());

    private static Map<String, DeferredItem<BeybladeItem>> registerAllBeyblades() {
        Map<String, DeferredItem<BeybladeItem>> map = new LinkedHashMap<>();
        for (BeybladeCatalog.BeybladeSpec spec : BeybladeCatalog.ALL) {
            map.put(spec.id(), ITEMS.register(spec.id(), () -> new BeybladeItem(spec, new Item.Properties().stacksTo(1))));
        }
        return Map.copyOf(map);
    }

    private ModItems() {}
}
