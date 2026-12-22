package com.beybladeburst.mod.registry;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Authoritative catalog of all 26 Attack-type Beyblades across Burst S1, Evolution (God), and Turbo (Cho-Z).
 */
public final class BeybladeCatalog {
    public record BeybladeSpec(
            String id,
            String displayName,
            String series,
            String systemLabel,
            boolean leftSpin,
            int attack,
            int burst,
            int defense,
            int weight,
            int agility,
            int stamina
    ) {
        public float maxStaminaTicks() {
            return 240.0f + stamina * 55.0f + weight * 15.0f;
        }

        public int burstResistanceClicks() {
            return Math.max(3, 3 + (defense / 2) + (weight / 4));
        }
    }

    public static final List<BeybladeSpec> ALL = List.of(
            // Burst Season 1 — Single Layer (5)
            new BeybladeSpec("valkyrie_wing_accel", "Valkyrie Wing Accel", "Beyblade Burst", "Single Layer", false, 8, 7, 2, 4, 9, 3),
            new BeybladeSpec("deathscyther_oval_accel", "Deathscyther Oval Accel", "Beyblade Burst", "Single Layer", false, 7, 6, 3, 4, 8, 5),
            new BeybladeSpec("odin_central_blow", "Odin Central Blow", "Beyblade Burst", "Single Layer", false, 7, 7, 3, 5, 8, 4),
            new BeybladeSpec("minoboros_oval_quake", "Minoboros Oval Quake", "Beyblade Burst", "Single Layer", false, 8, 7, 2, 4, 9, 2),
            new BeybladeSpec("xcalibur_force_xtreme", "Xcalibur Force Xtreme", "Beyblade Burst", "Single Layer", false, 9, 9, 2, 6, 8, 2),

            // Burst Season 1 — Dual Layer (7)
            new BeybladeSpec("victory_valkyrie_boost_variable", "Victory Valkyrie Boost Variable", "Beyblade Burst", "Dual Layer", false, 9, 8, 2, 6, 10, 3),
            new BeybladeSpec("dark_deathscyther_force_jaggy", "Dark Deathscyther Force Jaggy", "Beyblade Burst", "Dual Layer", false, 8, 7, 5, 6, 8, 6),
            new BeybladeSpec("obelisk_odin_triple_xtreme", "Obelisk Odin Triple Xtreme", "Beyblade Burst", "Dual Layer", false, 9, 8, 3, 6, 9, 3),
            new BeybladeSpec("xeno_xcalibur_magnum_impact", "Xeno Xcalibur Magnum Impact", "Beyblade Burst", "Dual Layer", false, 10, 10, 2, 8, 8, 2),
            new BeybladeSpec("mad_minoboros_quarter_quake", "Mad Minoboros Quarter Quake", "Beyblade Burst", "Dual Layer", false, 9, 8, 2, 6, 9, 2),
            new BeybladeSpec("beast_behemoth_heavy_hold", "Beast Behemoth Heavy Hold", "Beyblade Burst", "Dual Layer", false, 8, 8, 4, 8, 7, 4),
            new BeybladeSpec("lost_longinus_nine_spiral", "Lost Longinus Nine Spiral", "Beyblade Burst", "Dual Layer", true, 10, 9, 3, 9, 9, 3),

            // Beyblade Burst Evolution — God Layer System (7)
            new BeybladeSpec("god_valkyrie_6vortex_reboot", "God Valkyrie 6Vortex Reboot", "Beyblade Burst Evolution", "God Layer", false, 10, 9, 3, 7, 9, 4),
            new BeybladeSpec("strike_god_valkyrie_6vortex_ultimate_reboot", "Strike God Valkyrie 6Vortex Ultimate Reboot", "Beyblade Burst Evolution", "God Layer", false, 11, 10, 3, 8, 10, 4),
            new BeybladeSpec("killer_deathscyther_2vortex_hunter", "Killer Deathscyther 2Vortex Hunter", "Beyblade Burst Evolution", "God Layer", false, 9, 8, 4, 7, 9, 5),
            new BeybladeSpec("sieg_xcalibur_1_iron", "Sieg Xcalibur 1 Iron", "Beyblade Burst Evolution", "God Layer", false, 11, 11, 3, 9, 8, 3),
            new BeybladeSpec("nightmare_longinus_destroy", "Nightmare Longinus Destroy", "Beyblade Burst Evolution", "God Layer", true, 11, 10, 4, 11, 9, 4),
            new BeybladeSpec("twin_nemesis_3hit_ultimate_reboot", "Twin Nemesis 3Hit Ultimate Reboot", "Beyblade Burst Evolution", "God Layer", false, 10, 9, 4, 8, 8, 4),
            new BeybladeSpec("beat_kukulcan_7under_hunter", "Beat Kukulcan 7Under Hunter", "Beyblade Burst Evolution", "God Layer", false, 10, 9, 4, 8, 9, 4),

            // Beyblade Burst Turbo — Cho-Z Layer System (7)
            new BeybladeSpec("winning_valkyrie_12_volcanic", "Winning Valkyrie 12 Volcanic", "Beyblade Burst Turbo", "Cho-Z Layer", false, 11, 10, 3, 10, 10, 3),
            new BeybladeSpec("bloody_longinus_13_jolt", "Bloody Longinus 13 Jolt", "Beyblade Burst Turbo", "Cho-Z Layer", true, 12, 11, 4, 11, 10, 3),
            new BeybladeSpec("vise_leopard_12lift_destroy", "Vise Leopard 12Lift Destroy", "Beyblade Burst Turbo", "Cho-Z Layer", false, 10, 10, 5, 10, 8, 5),
            new BeybladeSpec("buster_xcalibur_1dash_sword", "Buster Xcalibur 1' Sword", "Beyblade Burst Turbo", "Cho-Z Layer", false, 12, 12, 2, 11, 9, 2),
            new BeybladeSpec("cho_z_valkyrie_zenith_evolution", "Cho-Z Valkyrie Zenith Evolution", "Beyblade Burst Turbo", "Cho-Z Layer", false, 12, 11, 5, 12, 10, 5),
            new BeybladeSpec("left_apollos_12meteor_sword", "Left Apollos 12Meteor Sword", "Beyblade Burst Turbo", "Cho-Z Layer", true, 10, 9, 4, 10, 9, 4),
            new BeybladeSpec("right_artemis_12meteor_sword", "Right Artemis 12Meteor Sword", "Beyblade Burst Turbo", "Cho-Z Layer", false, 10, 9, 4, 10, 9, 4)
    );

    public static final Map<String, BeybladeSpec> BY_ID = buildMap();

    private static Map<String, BeybladeSpec> buildMap() {
        Map<String, BeybladeSpec> map = new LinkedHashMap<>();
        for (BeybladeSpec spec : ALL) {
            map.put(spec.id(), spec);
        }
        return Map.copyOf(map);
    }

    public static BeybladeSpec getOrDefault(String id) {
        return BY_ID.getOrDefault(id, ALL.getFirst());
    }

    private BeybladeCatalog() {}
}
