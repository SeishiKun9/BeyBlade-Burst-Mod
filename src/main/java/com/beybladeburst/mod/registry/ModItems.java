package com.beybladeburst.mod.registry;

import com.beybladeburst.mod.BeybladeBurstMod;
import com.beybladeburst.mod.item.ArenaBuilderItem;
import com.beybladeburst.mod.item.BeybladeItem;
import com.beybladeburst.mod.item.BeybladePartItem;
import com.beybladeburst.mod.item.LauncherItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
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

    public static final DeferredItem<BlockItem> WBBA_BRAWL_STADIUM =
            ITEMS.registerSimpleBlockItem("wbba_brawl_stadium", ModBlocks.WBBA_BRAWL_STADIUM);

    public static final DeferredItem<DeferredSpawnEggItem> BLADER_NPC_SPAWN_EGG = ITEMS.register(
            "blader_npc_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.BLADER_NPC, 0x1D5CE0, 0xFFD438, new Item.Properties())
    );

    public static final DeferredItem<DeferredSpawnEggItem> REFEREE_NPC_SPAWN_EGG = ITEMS.register(
            "referee_npc_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.REFEREE_NPC, 0x1B1D24, 0xF4F6FA, new Item.Properties())
    );

    public static final DeferredItem<ArenaBuilderItem> WBBA_ARENA_BUILDER = ITEMS.register(
            "wbba_arena_builder",
            () -> new ArenaBuilderItem(new Item.Properties().stacksTo(1))
    );

    public static final DeferredItem<BlockItem> BEYBLADE_WORKBENCH =
            ITEMS.registerSimpleBlockItem("beyblade_workbench", ModBlocks.BEYBLADE_WORKBENCH);

    public static final DeferredItem<BlockItem> BEY_LAUNCHER_WORKBENCH =
            ITEMS.registerSimpleBlockItem("bey_launcher_workbench", ModBlocks.BEY_LAUNCHER_WORKBENCH);

    public static final DeferredItem<BeybladePartItem> BEYBLADE_HEAD = ITEMS.register(
            "beyblade_head",
            () -> new BeybladePartItem(BeybladePartItem.PartKind.HEAD, new Item.Properties().stacksTo(16))
    );
    public static final DeferredItem<BeybladePartItem> BEYBLADE_BODY = ITEMS.register(
            "beyblade_body",
            () -> new BeybladePartItem(BeybladePartItem.PartKind.BODY, new Item.Properties().stacksTo(16))
    );
    public static final DeferredItem<BeybladePartItem> BEYBLADE_DRIVER = ITEMS.register(
            "beyblade_driver",
            () -> new BeybladePartItem(BeybladePartItem.PartKind.DRIVER, new Item.Properties().stacksTo(16))
    );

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
    public static final DeferredItem<LauncherItem> CUSTOM_LOGGER_LAUNCHER = ITEMS.register(
            "custom_logger_launcher",
            () -> new LauncherItem(1.70f, 9, true, "Beyblade Burst / Evolution • Dyeable BeyLogger Grip (16 Colors)", false, new Item.Properties().stacksTo(1))
    );
    public static final DeferredItem<LauncherItem> SWORD_LAUNCHER = ITEMS.register(
            "sword_launcher",
            () -> new LauncherItem(1.85f, 12, true, "Burst / Evolution / Turbo • Xcalibur Sword Launcher (16 Colors)", true, new Item.Properties().stacksTo(1))
    );

    public static final Map<String, DeferredItem<BeybladeItem>> BEYBLADES = registerAllBeyblades();

    // ================= CATEGORIZED CREATIVE MODE TABS =================

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> LAUNCHERS_TAB =
            CREATIVE_TABS.register("launchers", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.beybladeburst.launchers"))
                    .icon(() -> DARK_LOGGER_LAUNCHER.get().getDefaultInstance())
                    .displayItems((params, output) -> {
                        output.accept(CUSTOM_LOGGER_LAUNCHER.get());
                        output.accept(DARK_LOGGER_LAUNCHER.get());
                        output.accept(GOLD_LOGGER_LAUNCHER.get());
                        output.accept(BLUE_LOGGER_LAUNCHER.get());
                        output.accept(PURPLE_LOGGER_LAUNCHER.get());
                        output.accept(SWORD_LAUNCHER.get());
                    })
                    .build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> STADIUMS_TAB =
            CREATIVE_TABS.register("stadiums", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.beybladeburst.stadiums"))
                    .icon(() -> WBBA_BEYSTADIUM.get().getDefaultInstance())
                    .displayItems((params, output) -> {
                        output.accept(WBBA_BEYSTADIUM.get());
                        output.accept(WBBA_BRAWL_STADIUM.get());
                        output.accept(WBBA_ARENA_BUILDER.get());
                        output.accept(BLADER_NPC_SPAWN_EGG.get());
                        output.accept(REFEREE_NPC_SPAWN_EGG.get());
                    })
                    .build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> WORKBENCH_TAB =
            CREATIVE_TABS.register("workbench", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.beybladeburst.workbench"))
                    .icon(() -> BEYBLADE_WORKBENCH.get().getDefaultInstance())
                    .displayItems((params, output) -> {
                        output.accept(BEYBLADE_WORKBENCH.get());
                        output.accept(BEY_LAUNCHER_WORKBENCH.get());
                        output.accept(BEYBLADE_HEAD.get());
                        output.accept(BEYBLADE_BODY.get());
                        output.accept(BEYBLADE_DRIVER.get());
                    })
                    .build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BURST_TAB =
            CREATIVE_TABS.register("burst", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.beybladeburst.burst"))
                    .icon(() -> BEYBLADES.get("victory_valkyrie_boost_variable").get().getDefaultInstance())
                    .displayItems((params, output) -> acceptSeries(output, "Beyblade Burst"))
                    .build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> EVOLUTION_TAB =
            CREATIVE_TABS.register("evolution", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.beybladeburst.evolution"))
                    .icon(() -> BEYBLADES.get("strike_god_valkyrie_6vortex_ultimate_reboot").get().getDefaultInstance())
                    .displayItems((params, output) -> acceptSeries(output, "Beyblade Burst Evolution"))
                    .build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TURBO_TAB =
            CREATIVE_TABS.register("turbo", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.beybladeburst.turbo"))
                    .icon(() -> BEYBLADES.get("cho_z_valkyrie_zenith_evolution").get().getDefaultInstance())
                    .displayItems((params, output) -> acceptSeries(output, "Beyblade Burst Turbo"))
                    .build());

    private static void acceptSeries(CreativeModeTab.Output output, String seriesName) {
        for (BeybladeCatalog.BeybladeSpec spec : BeybladeCatalog.ALL) {
            if (spec.series().equals(seriesName)) {
                DeferredItem<BeybladeItem> item = BEYBLADES.get(spec.id());
                if (item != null) {
                    output.accept(item.get());
                }
            }
        }
    }

    private static Map<String, DeferredItem<BeybladeItem>> registerAllBeyblades() {
        Map<String, DeferredItem<BeybladeItem>> map = new LinkedHashMap<>();
        for (BeybladeCatalog.BeybladeSpec spec : BeybladeCatalog.ALL) {
            map.put(spec.id(), ITEMS.register(spec.id(), () -> new BeybladeItem(spec, new Item.Properties().stacksTo(1))));
        }
        return Map.copyOf(map);
    }

    private ModItems() {}
}
