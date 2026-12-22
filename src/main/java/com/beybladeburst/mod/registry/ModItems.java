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

    public static final DeferredItem<LauncherItem> BURST_LAUNCHER =
            ITEMS.register("burst_launcher", () -> new LauncherItem(new Item.Properties().stacksTo(1)));

    public static final Map<String, DeferredItem<BeybladeItem>> BEYBLADES = registerAllBeyblades();

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ATTACK_TAB =
            CREATIVE_TABS.register("attack_types", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.beybladeburst.attack_types"))
                    .icon(() -> BEYBLADES.get("cho_z_valkyrie_zenith_evolution").get().getDefaultInstance())
                    .displayItems((params, output) -> {
                        output.accept(WBBA_BEYSTADIUM.get());
                        output.accept(BURST_LAUNCHER.get());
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
