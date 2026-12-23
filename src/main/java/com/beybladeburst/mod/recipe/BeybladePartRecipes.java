package com.beybladeburst.mod.recipe;

import com.beybladeburst.mod.item.BeybladePartItem;
import com.beybladeburst.mod.registry.BeybladeCatalog;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Map;

/**
 * Authoritative part-crafting & evolution upgrade recipes for all 31 Attack Beyblades (Head / Body / Driver):
 *   - Beyblade Burst (S1 Single & Dual Layer): thematic raw Minecraft materials
 *   - Beyblade Burst Evolution (God Layer):    previous Burst part (if one exists) + upgrade mats; otherwise raw mats
 *   - Beyblade Burst Turbo (Cho-Z Layer):      previous Evolution part (if one exists) + Cho-Z mats; otherwise raw mats
 */
public final class BeybladePartRecipes {
    public record PartRecipe(List<String> requiredPrevBeyIds, List<ItemStack> rawMaterials) {}

    /**
     * Exact canonical Burst -> Evolution -> Turbo upgrade lineage.
     * Beyblades absent from this map have no predecessor in the previous series and craft from raw materials.
     */
    private static final Map<String, List<String>> UPGRADE_FROM = Map.ofEntries(
            // === Evolution (God) upgrading from Burst (S1) ===
            Map.entry("god_valkyrie_6vortex_reboot", List.of("victory_valkyrie_boost_variable")),
            Map.entry("strike_god_valkyrie_6vortex_ultimate_reboot", List.of("god_valkyrie_6vortex_reboot")),
            Map.entry("killer_deathscyther_2vortex_hunter", List.of("dark_deathscyther_force_jaggy")),
            Map.entry("sieg_xcalibur_1_iron", List.of("xeno_xcalibur_magnum_impact")),
            Map.entry("nightmare_longinus_destroy", List.of("lost_longinus_nine_spiral")),
            Map.entry("shining_amaterios_3_destroy", List.of("amaterios_aero_assault")),
            Map.entry("dragoon_fantom_gravity_variable", List.of("dragoon_storm_wing_xtreme")),
            Map.entry("tornado_wyvern_4glaive_atomic", List.of("wild_wyvern_vertical_orbit")),
            Map.entry("guardian_kerbeus_heavy_revolve", List.of("kaiser_kerbeus_limited_press")),
            Map.entry("shadow_orichalcum_aero_bite", List.of("orichalcum_outer_octa")),
            Map.entry("blaze_ragnaruk_4cross_flugel", List.of("rising_ragnaruk_gravity_revolve")),
            Map.entry("galaxy_zeus_4meteor_planet", List.of("zillion_zeus_infinity_weight")),
            Map.entry("deep_chaos_4flow_bearing", List.of("chaos_oval_gyro")),
            Map.entry("screw_trident_8bump_wedge", List.of("trident_heavy_claw")),
            Map.entry("legend_spriggan_7_merge", List.of("storm_spriggan_knuckle_unite")),
            Map.entry("spriggan_requiem_0_zeta", List.of("legend_spriggan_7_merge")),
            Map.entry("dranzer_flame_yell_zeta", List.of("dranzer_spiral_spread_trans")),

            // === Turbo (Cho-Z) upgrading from Evolution (God) ===
            Map.entry("winning_valkyrie_12_volcanic", List.of("strike_god_valkyrie_6vortex_ultimate_reboot")),
            Map.entry("cho_z_valkyrie_zenith_evolution", List.of("winning_valkyrie_12_volcanic")),
            Map.entry("bloody_longinus_13_jolt", List.of("nightmare_longinus_destroy")),
            Map.entry("buster_xcalibur_1dash_sword", List.of("sieg_xcalibur_1_iron")),
            Map.entry("shadow_amaterios_0_xtreme", List.of("shining_amaterios_3_destroy")),
            Map.entry("duo_eclipse_12meteor_sword", List.of("left_apollos_12meteor_sword", "right_artemis_12meteor_sword")),
            Map.entry("hazard_kerbeus_7_atomic", List.of("guardian_kerbeus_heavy_revolve")),
            Map.entry("dead_phoenix_0_atomic", List.of("revive_phoenix_10_friction")),
            Map.entry("perfect_phoenix_0_atomic", List.of("revive_phoenix_10_friction", "dead_phoenix_0_atomic")),
            Map.entry("crash_ragnaruk_11reach_wedge", List.of("blaze_ragnaruk_4cross_flugel")),
            Map.entry("geist_fafnir_8dash_absorb", List.of("drain_fafnir_8_nothing")),
            Map.entry("cho_z_spriggan_0wall_zeta_dash", List.of("spriggan_requiem_0_zeta")),
            Map.entry("cho_z_achilles_00_dimension", List.of("z_achilles_11_xtend")),
            Map.entry("driger_fang_0_xtend", List.of("driger_slash_heavy_fusion"))
    );

    /**
     * Signature motif material per Beyblade lineage (gives every Beyblade authentic themed ingredients!).
     */
    private static Item motifMaterialFor(String beyId) {
        if (beyId.contains("valkyrie")) return Items.LAPIS_LAZULI;
        if (beyId.contains("deathscyther")) return Items.AMETHYST_SHARD;
        if (beyId.contains("odin")) return Items.PRISMARINE_SHARD;
        if (beyId.contains("minoboros")) return Items.BLAZE_POWDER;
        if (beyId.contains("xcalibur")) return Items.GOLD_INGOT;
        if (beyId.contains("behemoth")) return Items.MAGMA_CREAM;
        if (beyId.contains("fenrir")) return Items.BONE;
        if (beyId.contains("longinus") || beyId.contains("dragoon")) return Items.PACKED_ICE;
        if (beyId.contains("ogre") || beyId.contains("tyros")) return Items.BLAZE_POWDER;
        if (beyId.contains("amaterios")) return beyId.contains("shadow") ? Items.OBSIDIAN : Items.GLOWSTONE_DUST;
        if (beyId.contains("nemesis")) return Items.OBSIDIAN;
        if (beyId.contains("kukulcan")) return Items.EMERALD;
        if (beyId.contains("leopard")) return Items.GOLD_INGOT;
        if (beyId.contains("apollos")) return Items.BLAZE_POWDER;
        if (beyId.contains("artemis")) return Items.QUARTZ;
        if (beyId.contains("eclipse")) return Items.QUARTZ;
        // Defense lineages
        if (beyId.contains("kerbeus") || beyId.contains("satan") || beyId.contains("quetzalcoatl") || beyId.contains("draciel")) return Items.EMERALD;
        if (beyId.contains("wyvern") || beyId.contains("egis") || beyId.contains("morrigna")) return Items.AMETHYST_SHARD;
        if (beyId.contains("unicorn") || beyId.contains("jinnius") || beyId.contains("forneus") || beyId.contains("kraken")) return Items.PRISMARINE_SHARD;
        if (beyId.contains("evil_eye") || beyId.contains("bahamut")) return Items.REDSTONE;
        if (beyId.contains("phoenix")) return Items.BLAZE_POWDER;
        if (beyId.contains("anubis") || beyId.contains("baldur") || beyId.contains("regulus") || beyId.contains("sphinx") || beyId.contains("orpheus")) return Items.GOLD_INGOT;
        if (beyId.contains("typhon")) return Items.PRISMARINE_SHARD;
        if (beyId.contains("gargoyle")) return Items.OBSIDIAN;
        if (beyId.contains("orichalcum")) return beyId.contains("shadow") ? Items.OBSIDIAN : Items.DIAMOND;
        // Stamina lineages
        if (beyId.contains("ragnaruk") || beyId.contains("garuda") || beyId.contains("cyclops")) return Items.BLAZE_POWDER;
        if (beyId.contains("fafnir") || beyId.contains("hercules")) return Items.LAPIS_LAZULI;
        if (beyId.contains("zeus") || beyId.contains("chaos") || beyId.contains("phantom")) return Items.AMETHYST_SHARD;
        if (beyId.contains("yggdrasil") || beyId.contains("jormungandr") || beyId.contains("air_knight") || beyId.contains("hyrus")) return Items.EMERALD;
        if (beyId.contains("trident") || beyId.contains("horusood")) return Items.PRISMARINE_SHARD;
        if (beyId.contains("wolborg")) return Items.PACKED_ICE;
        // Balance lineages
        if (beyId.contains("spriggan")) return Items.REDSTONE;
        if (beyId.contains("achilles")) return Items.LAPIS_LAZULI;
        if (beyId.contains("salamander") || beyId.contains("dranzer")) return Items.BLAZE_POWDER;
        if (beyId.contains("hades")) return Items.OBSIDIAN;
        if (beyId.contains("chronos")) return Items.AMETHYST_SHARD;
        if (beyId.contains("neptune")) return Items.PRISMARINE_SHARD;
        if (beyId.contains("gaia")) return Items.EMERALD;
        if (beyId.contains("ifrit")) return Items.MAGMA_CREAM;
        if (beyId.contains("driger")) return Items.QUARTZ;
        return Items.GOLD_INGOT;
    }

    public static PartRecipe getRecipe(BeybladePartItem.PartKind kind, BeybladeCatalog.BeybladeSpec spec) {
        String id = spec.id();
        List<String> prevIds = UPGRADE_FROM.getOrDefault(id, List.of());
        Item motif = motifMaterialFor(id);

        boolean isDual = spec.systemLabel().equals("Dual Layer");
        boolean isGod = spec.systemLabel().equals("God Layer");
        boolean isChoZ = spec.systemLabel().equals("Cho-Z Layer");

        // Upgrade recipes (Evolution from Burst, Turbo from Evolution) require the previous matching part + upgrade mats
        if (!prevIds.isEmpty()) {
            List<ItemStack> upgradeMats = switch (kind) {
                case HEAD -> isChoZ
                        ? List.of(new ItemStack(Items.IRON_INGOT, 3), new ItemStack(Items.DIAMOND, 1), new ItemStack(motif, 2))
                        : List.of(new ItemStack(Items.IRON_INGOT, 2), new ItemStack(Items.GOLD_INGOT, 2), new ItemStack(motif, 2));
                case BODY -> isChoZ
                        ? List.of(new ItemStack(Items.IRON_INGOT, 3), new ItemStack(Items.GOLD_INGOT, 1))
                        : List.of(new ItemStack(Items.IRON_INGOT, 2), new ItemStack(Items.REDSTONE, 2));
                case DRIVER -> isChoZ
                        ? List.of(new ItemStack(Items.REDSTONE, 3), new ItemStack(Items.DIAMOND, 1))
                        : List.of(new ItemStack(Items.REDSTONE, 2), new ItemStack(Items.GOLD_INGOT, 1));
            };
            return new PartRecipe(prevIds, upgradeMats);
        }

        // Raw-material recipes (all Burst S1, plus Evolution/Turbo originals with no predecessor)
        List<ItemStack> rawMats = switch (kind) {
            case HEAD -> {
                if (isChoZ) {
                    yield List.of(new ItemStack(Items.IRON_INGOT, 4), new ItemStack(Items.DIAMOND, 2), new ItemStack(motif, 3));
                } else if (isGod) {
                    yield List.of(new ItemStack(Items.IRON_INGOT, 3), new ItemStack(Items.GOLD_INGOT, 2), new ItemStack(motif, 3));
                } else if (isDual) {
                    yield List.of(new ItemStack(Items.IRON_INGOT, 3), new ItemStack(Items.GOLD_INGOT, 1), new ItemStack(motif, 2));
                } else {
                    yield List.of(new ItemStack(Items.IRON_INGOT, 2), new ItemStack(motif, 2));
                }
            }
            case BODY -> {
                if (isChoZ) {
                    yield List.of(new ItemStack(Items.IRON_INGOT, 4), new ItemStack(Items.GOLD_INGOT, 2), new ItemStack(Items.REDSTONE, 2));
                } else if (isGod) {
                    yield List.of(new ItemStack(Items.IRON_INGOT, 3), new ItemStack(Items.GOLD_INGOT, 1), new ItemStack(Items.REDSTONE, 2));
                } else if (isDual) {
                    yield List.of(new ItemStack(Items.IRON_INGOT, 3), new ItemStack(Items.GOLD_INGOT, 1));
                } else {
                    yield List.of(new ItemStack(Items.IRON_INGOT, 2), new ItemStack(Items.COPPER_INGOT, 1));
                }
            }
            case DRIVER -> {
                if (isChoZ) {
                    yield List.of(new ItemStack(Items.IRON_INGOT, 2), new ItemStack(Items.REDSTONE, 3), new ItemStack(Items.DIAMOND, 1));
                } else if (isGod) {
                    yield List.of(new ItemStack(Items.IRON_INGOT, 2), new ItemStack(Items.REDSTONE, 2), new ItemStack(Items.GOLD_INGOT, 1));
                } else if (isDual) {
                    yield List.of(new ItemStack(Items.IRON_INGOT, 2), new ItemStack(Items.REDSTONE, 2));
                } else {
                    yield List.of(new ItemStack(Items.IRON_INGOT, 1), new ItemStack(Items.REDSTONE, 1));
                }
            }
        };
        return new PartRecipe(List.of(), rawMats);
    }

    private BeybladePartRecipes() {}
}
