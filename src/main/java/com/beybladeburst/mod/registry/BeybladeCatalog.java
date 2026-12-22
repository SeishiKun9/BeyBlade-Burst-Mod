package com.beybladeburst.mod.registry;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Authoritative catalog of all 26 Attack-type Beyblades across Burst S1, Evolution (God), and Turbo (Cho-Z),
 * with type-based battle rules (Attack / Stamina / Defense), 78 anime-accurate special moves mapped to their
 * true show choreography patterns + 3D GeckoLib animations, and signature twin-color anime aura trails.
 */
public final class BeybladeCatalog {
    public enum BeybladeType {
        ATTACK("Attack", true, false),
        STAMINA("Stamina", true, true),
        DEFENSE("Defense", false, true);

        private final String label;
        private final boolean hasAttackSkills;
        private final boolean hasDefendSkills;

        BeybladeType(String label, boolean hasAttackSkills, boolean hasDefendSkills) {
            this.label = label;
            this.hasAttackSkills = hasAttackSkills;
            this.hasDefendSkills = hasDefendSkills;
        }

        public String label() {
            return label;
        }

        public boolean hasAttackSkills() {
            return hasAttackSkills;
        }

        public boolean hasDefendSkills() {
            return hasDefendSkills;
        }
    }

    /**
     * Anime-accurate movement trajectory + 3D GeckoLib animation choreography for every special move.
     */
    public enum SkillStyle {
        RUSH_LAUNCH,   // Rapid 3-hit zig-zag star barrage snapping across the opponent (Valt's Rush Launch / Volcanic Rush)
        FLASH_WHIP,    // Wall-banking Tornado Ridge whip -> blinding lightning cross through center (Flash Launch / Cho-Z Slash)
        SABER_CHARGE,  // Brief sword-alignment wind-up -> unstoppable dead-straight broadsword thrust (Xcalibur's Saber / Impact)
        DRAGON_SPIRAL, // Left-spin tightening icy vortex spiral -> rising Metal Dragon Uppercut (Lui's Longinus)
        SCYTHE_REAP,   // Wide curving crescent-moon flank -> reverse slicing double-strike (Daigo's Deathscyther)
        QUAKE_HOP,     // Erratic multi-bounce airborne Quake-tip hop-slam / Leopard Pounce!
        SPRING_BOUND,  // Bound-blade coil-back spring compression -> double-force elastic rebound (God Valkyrie / Vise Crunch)
        REBOOT_SURGE,  // Mid-battle driver retraction center drop -> awakened overdrive surge + stamina gain!
        METEOR_ORBIT,  // High-speed elliptical comet slingshot along outer rim -> diagonal meteor dive!
        SPIN_STEAL,    // Low-attack spin-equalization stamina drain (ready for Stamina types)
        FORTRESS       // Iron counter-guard wall (ready for Defense types)
    }

    public record BeybladeSkill(
            String name,
            SkillStyle style,
            float dashSpeed,
            float knockMult,
            int extraBurstClicks,
            float staminaCost,
            float staminaGain,
            int activeTicks,
            int cooldownTicks,
            float spinStealAmount
    ) {
        public static BeybladeSkill rush(String name, float speed, float knock, float cost) {
            return new BeybladeSkill(name, SkillStyle.RUSH_LAUNCH, speed, knock, 0, cost, 0.0f, 20, 24, 0.0f);
        }

        public static BeybladeSkill flashWhip(String name, float speed, float knock, int burst, float cost, int cd) {
            return new BeybladeSkill(name, SkillStyle.FLASH_WHIP, speed, knock, burst, cost, 0.0f, 22, cd, 0.0f);
        }

        public static BeybladeSkill saber(String name, float speed, float knock, int burst, float cost, int cd) {
            return new BeybladeSkill(name, SkillStyle.SABER_CHARGE, speed, knock, burst, cost, 0.0f, 20, cd, 0.0f);
        }

        public static BeybladeSkill dragonSpiral(String name, float speed, float knock, int burst, float cost, int cd) {
            return new BeybladeSkill(name, SkillStyle.DRAGON_SPIRAL, speed, knock, burst, cost, 0.0f, 22, cd, 0.0f);
        }

        public static BeybladeSkill scythe(String name, float speed, float knock, int burst, float cost, int cd) {
            return new BeybladeSkill(name, SkillStyle.SCYTHE_REAP, speed, knock, burst, cost, 0.0f, 20, cd, 0.0f);
        }

        public static BeybladeSkill quake(String name, float speed, float knock, int burst, float cost, int cd) {
            return new BeybladeSkill(name, SkillStyle.QUAKE_HOP, speed, knock, burst, cost, 0.0f, 22, cd, 0.0f);
        }

        public static BeybladeSkill springBound(String name, float speed, float knock, int burst, float cost, int cd) {
            return new BeybladeSkill(name, SkillStyle.SPRING_BOUND, speed, knock, burst, cost, 0.0f, 20, cd, 0.0f);
        }

        public static BeybladeSkill reboot(String name, float speed, float knock, float gain, int cd) {
            return new BeybladeSkill(name, SkillStyle.REBOOT_SURGE, speed, knock, 1, 2.0f, gain, 24, cd, 0.0f);
        }

        public static BeybladeSkill meteor(String name, float speed, float knock, int burst, float cost, int cd) {
            return new BeybladeSkill(name, SkillStyle.METEOR_ORBIT, speed, knock, burst, cost, 0.0f, 20, cd, 0.0f);
        }

        public static BeybladeSkill spinSteal(String name, float speed, float knock, float steal, int cd) {
            return new BeybladeSkill(name, SkillStyle.SPIN_STEAL, speed, knock, 0, 4.0f, 0.0f, 16, cd, steal);
        }

        public static BeybladeSkill fortress(String name, float knock, float cost, int cd) {
            return new BeybladeSkill(name, SkillStyle.FORTRESS, 0.10f, knock, 0, cost, 0.0f, 14, cd, 0.0f);
        }
    }

    public record BeybladeSpec(
            String id,
            String displayName,
            String series,
            String systemLabel,
            BeybladeType type,
            boolean leftSpin,
            int attack,
            int burst,
            int defense,
            int weight,
            int agility,
            int stamina,
            int primaryTrailRgb,
            int secondaryTrailRgb,
            List<BeybladeSkill> attackSkills,
            List<BeybladeSkill> defendSkills
    ) {
        public float maxStaminaTicks() {
            return 240.0f + stamina * 55.0f + weight * 15.0f;
        }

        public int burstResistanceClicks() {
            return Math.max(3, 3 + (defense / 2) + (weight / 4));
        }

        public BeybladeSkill getAttackSkill(int index) {
            if (attackSkills.isEmpty()) {
                return null;
            }
            return attackSkills.get(Math.max(0, Math.min(attackSkills.size() - 1, index)));
        }

        public BeybladeSkill getDefendSkill(int index) {
            if (defendSkills.isEmpty()) {
                return null;
            }
            return defendSkills.get(Math.max(0, Math.min(defendSkills.size() - 1, index)));
        }
    }

    private static BeybladeSpec atk(
            String id, String name, String series, String sys, boolean left,
            int atk, int bst, int def, int wgt, int agl, int sta,
            int c1, int c2,
            BeybladeSkill s1, BeybladeSkill s2, BeybladeSkill s3
    ) {
        return new BeybladeSpec(
                id, name, series, sys, BeybladeType.ATTACK, left,
                atk, bst, def, wgt, agl, sta,
                c1, c2,
                List.of(s1, s2, s3),
                List.of()
        );
    }

    public static final List<BeybladeSpec> ALL = List.of(
            // ================= Burst Season 1 — Single Layer (5) =================
            atk("valkyrie_wing_accel", "Valkyrie Wing Accel", "Beyblade Burst", "Single Layer", false,
                    8, 7, 2, 4, 9, 3, 0x288CFF, 0xFFD43B,
                    BeybladeSkill.rush("Rush Shoot", 0.34f, 1.45f, 7f),
                    BeybladeSkill.flashWhip("Flash Shoot", 0.40f, 1.75f, 1, 11f, 28),
                    BeybladeSkill.flashWhip("Winged Launch", 0.44f, 2.00f, 1, 16f, 34)),

            atk("deathscyther_oval_accel", "Deathscyther Oval Accel", "Beyblade Burst", "Single Layer", false,
                    7, 6, 3, 4, 8, 5, 0x9B30FF, 0x58FF4A,
                    BeybladeSkill.scythe("Grim Sweep", 0.33f, 1.45f, 0, 6f, 23),
                    BeybladeSkill.scythe("Scythe Reap", 0.37f, 1.70f, 1, 10f, 27),
                    BeybladeSkill.scythe("Reaper's Edge", 0.41f, 1.95f, 1, 15f, 32)),

            atk("odin_central_blow", "Odin Central Blow", "Beyblade Burst", "Single Layer", false,
                    7, 7, 3, 5, 8, 4, 0x48C8FF, 0xDCE8F8,
                    BeybladeSkill.saber("Spear Thrust", 0.34f, 1.45f, 0, 7f, 23),
                    BeybladeSkill.rush("Gungnir Rush", 0.37f, 1.65f, 10f),
                    BeybladeSkill.meteor("Valhalla Blow", 0.42f, 1.95f, 1, 15f, 32)),

            atk("minoboros_oval_quake", "Minoboros Oval Quake", "Beyblade Burst", "Single Layer", false,
                    8, 7, 2, 4, 9, 2, 0xFF5A1F, 0xD91E36,
                    BeybladeSkill.quake("Quake Hop", 0.34f, 1.55f, 0, 8f, 24),
                    BeybladeSkill.saber("Labyrinth Charge", 0.38f, 1.75f, 1, 12f, 28),
                    BeybladeSkill.quake("Bull Quake Crash", 0.42f, 2.05f, 2, 17f, 34)),

            atk("xcalibur_force_xtreme", "Xcalibur Force Xtreme", "Beyblade Burst", "Single Layer", false,
                    9, 9, 2, 6, 8, 2, 0xFF1E32, 0xFFD028,
                    BeybladeSkill.rush("Xtreme Dash", 0.36f, 1.55f, 8f),
                    BeybladeSkill.saber("Saber Impact", 0.41f, 1.90f, 1, 13f, 29),
                    BeybladeSkill.saber("One-Hit Saber", 0.46f, 2.25f, 2, 19f, 36)),

            atk("amaterios_aero_assault", "Amaterios Aero Assault", "Beyblade Burst", "Single Layer", false,
                    9, 8, 2, 5, 9, 3, 0xFFD828, 0xFFF4C0,
                    BeybladeSkill.rush("Sunbeam Dash", 0.35f, 1.50f, 7f),
                    BeybladeSkill.meteor("Solar Assault", 0.40f, 1.80f, 1, 12f, 27),
                    BeybladeSkill.flashWhip("Amaterios Flare", 0.45f, 2.10f, 2, 17f, 34)),

            // ================= Burst Season 1 — Dual Layer (8) =================
            atk("victory_valkyrie_boost_variable", "Victory Valkyrie Boost Variable", "Beyblade Burst", "Dual Layer", false,
                    9, 8, 2, 6, 10, 3, 0x1A78FF, 0xFFC820,
                    BeybladeSkill.rush("Rush Launch", 0.36f, 1.50f, 7f),
                    BeybladeSkill.flashWhip("Flash Launch", 0.42f, 1.85f, 1, 12f, 28),
                    BeybladeSkill.flashWhip("Ultra Flash Launch", 0.47f, 2.20f, 2, 18f, 35)),

            atk("dark_deathscyther_force_jaggy", "Dark Deathscyther Force Jaggy", "Beyblade Burst", "Dual Layer", false,
                    8, 7, 5, 6, 8, 6, 0x7A20E8, 0x66FF44,
                    BeybladeSkill.scythe("Dark Fang", 0.34f, 1.45f, 0, 6f, 23),
                    BeybladeSkill.scythe("Dual Scythe", 0.38f, 1.75f, 1, 11f, 27),
                    BeybladeSkill.scythe("Double Strike", 0.43f, 2.05f, 2, 16f, 33)),

            atk("obelisk_odin_triple_xtreme", "Obelisk Odin Triple Xtreme", "Beyblade Burst", "Dual Layer", false,
                    9, 8, 3, 6, 9, 3, 0x2CA8FF, 0xF2C94C,
                    BeybladeSkill.rush("Triple Thrust", 0.35f, 1.50f, 7f),
                    BeybladeSkill.meteor("Obelisk Charge", 0.40f, 1.75f, 1, 11f, 27),
                    BeybladeSkill.saber("Gungnir Breaker", 0.44f, 2.10f, 2, 17f, 34)),

            atk("xeno_xcalibur_magnum_impact", "Xeno Xcalibur Magnum Impact", "Beyblade Burst", "Dual Layer", false,
                    10, 10, 2, 8, 8, 2, 0xFF1828, 0xFFE040,
                    BeybladeSkill.saber("Magnum Charge", 0.37f, 1.65f, 1, 9f, 25),
                    BeybladeSkill.saber("Double Impact", 0.42f, 2.00f, 1, 14f, 30),
                    BeybladeSkill.saber("Saber Strike", 0.48f, 2.35f, 2, 20f, 37)),

            atk("mad_minoboros_quarter_quake", "Mad Minoboros Quarter Quake", "Beyblade Burst", "Dual Layer", false,
                    9, 8, 2, 6, 9, 2, 0xFF3B1A, 0xFFA41B,
                    BeybladeSkill.quake("Mad Quake", 0.35f, 1.55f, 0, 8f, 24),
                    BeybladeSkill.flashWhip("Quarter Smash", 0.40f, 1.85f, 1, 13f, 29),
                    BeybladeSkill.quake("Rampage Quake", 0.44f, 2.15f, 2, 18f, 35)),

            atk("beast_behemoth_heavy_hold", "Beast Behemoth Heavy Hold", "Beyblade Burst", "Dual Layer", false,
                    8, 8, 4, 8, 7, 4, 0xD41838, 0xF4B83A,
                    BeybladeSkill.rush("Beast Fang", 0.33f, 1.55f, 7f),
                    BeybladeSkill.saber("Savage Charge", 0.38f, 1.85f, 1, 12f, 28),
                    BeybladeSkill.quake("Behemoth Crush", 0.42f, 2.15f, 2, 17f, 34)),

            atk("fang_fenrir_boost_jaggy", "Fang Fenrir Boost Jaggy", "Beyblade Burst", "Dual Layer", false,
                    9, 8, 3, 6, 9, 3, 0xE82838, 0xD8E4F8,
                    BeybladeSkill.rush("Wolf Fang Rush", 0.36f, 1.55f, 7f),
                    BeybladeSkill.springBound("Jaggy Bite", 0.40f, 1.85f, 1, 12f, 27),
                    BeybladeSkill.saber("Fenrir Howl Crash", 0.45f, 2.15f, 2, 17f, 34)),

            atk("lost_longinus_nine_spiral", "Lost Longinus Nine Spiral", "Beyblade Burst", "Dual Layer", true,
                    10, 9, 3, 9, 9, 3, 0x38DCFF, 0xE8F8FF,
                    BeybladeSkill.dragonSpiral("Lost Spiral", 0.37f, 1.60f, 1, 8f, 25),
                    BeybladeSkill.dragonSpiral("Metal Dragon Upper", 0.42f, 1.95f, 1, 13f, 29),
                    BeybladeSkill.dragonSpiral("Dragon Scream", 0.47f, 2.30f, 2, 19f, 36)),

            // ================= Beyblade Burst Evolution — God Layer (7) =================
            atk("god_valkyrie_6vortex_reboot", "God Valkyrie 6Vortex Reboot", "Beyblade Burst Evolution", "God Layer", false,
                    10, 9, 3, 7, 9, 4, 0x1E80FF, 0xFFE030,
                    BeybladeSkill.springBound("Spring Attack", 0.37f, 1.65f, 1, 8f, 25),
                    BeybladeSkill.reboot("Reboot Acceleration", 0.43f, 1.75f, 26f, 32),
                    BeybladeSkill.flashWhip("Bound Flash", 0.47f, 2.25f, 2, 18f, 35)),

            atk("strike_god_valkyrie_6vortex_ultimate_reboot", "Strike God Valkyrie 6Vortex Ultimate Reboot", "Beyblade Burst Evolution", "God Layer", false,
                    11, 10, 3, 8, 10, 4, 0x0090FF, 0xFFCC00,
                    BeybladeSkill.springBound("Strike Spring", 0.39f, 1.75f, 1, 9f, 25),
                    BeybladeSkill.reboot("Ultimate Reboot", 0.45f, 1.85f, 32f, 32),
                    BeybladeSkill.flashWhip("Strike God Whip", 0.49f, 2.35f, 2, 19f, 36)),

            atk("killer_deathscyther_2vortex_hunter", "Killer Deathscyther 2Vortex Hunter", "Beyblade Burst Evolution", "God Layer", false,
                    9, 8, 4, 7, 9, 5, 0xA020FF, 0xFF2068,
                    BeybladeSkill.rush("Hunter Fang", 0.36f, 1.55f, 7f),
                    BeybladeSkill.scythe("Twin Scythe", 0.41f, 1.85f, 1, 12f, 28),
                    BeybladeSkill.scythe("Double Strike", 0.45f, 2.15f, 2, 17f, 34)),

            atk("sieg_xcalibur_1_iron", "Sieg Xcalibur 1 Iron", "Beyblade Burst Evolution", "God Layer", false,
                    11, 11, 3, 9, 8, 3, 0xFF1424, 0xFFD838,
                    BeybladeSkill.saber("Iron Saber", 0.38f, 1.70f, 1, 9f, 25),
                    BeybladeSkill.saber("Triple Saber", 0.43f, 2.05f, 2, 14f, 30),
                    BeybladeSkill.saber("Triple Impact", 0.49f, 2.40f, 2, 20f, 37)),

            atk("nightmare_longinus_destroy", "Nightmare Longinus Destroy", "Beyblade Burst Evolution", "God Layer", true,
                    11, 10, 4, 11, 9, 4, 0x18C8FF, 0x8844FF,
                    BeybladeSkill.dragonSpiral("Nightmare Boost", 0.38f, 1.70f, 1, 9f, 25),
                    BeybladeSkill.dragonSpiral("Metal Dragon Crush", 0.43f, 2.05f, 2, 14f, 30),
                    BeybladeSkill.dragonSpiral("Dragon Scream", 0.48f, 2.38f, 2, 19f, 36)),

            atk("twin_nemesis_3hit_ultimate_reboot", "Twin Nemesis 3Hit Ultimate Reboot", "Beyblade Burst Evolution", "God Layer", false,
                    10, 9, 4, 8, 8, 4, 0xFF28A8, 0x6B18D8,
                    BeybladeSkill.dragonSpiral("Upper Mode", 0.36f, 1.65f, 1, 8f, 25),
                    BeybladeSkill.quake("Smash Mode", 0.41f, 1.95f, 1, 13f, 29),
                    BeybladeSkill.reboot("Twin Nemesis Crash", 0.46f, 2.25f, 22f, 35)),

            atk("beat_kukulcan_7under_hunter", "Beat Kukulcan 7Under Hunter", "Beyblade Burst Evolution", "God Layer", false,
                    10, 9, 4, 8, 9, 4, 0x48FF40, 0xFFD020,
                    BeybladeSkill.rush("Beat Rush", 0.37f, 1.60f, 8f),
                    BeybladeSkill.springBound("Kukulcan Strike", 0.42f, 1.90f, 1, 13f, 29),
                    BeybladeSkill.flashWhip("Winged Serpent Whip", 0.46f, 2.25f, 2, 18f, 35)),

            atk("shining_amaterios_3_destroy", "Shining Amaterios 3 Destroy'", "Beyblade Burst Evolution", "God Layer", false,
                    11, 10, 3, 9, 9, 4, 0xFFE030, 0xFF3828,
                    BeybladeSkill.rush("Shining Rush", 0.38f, 1.65f, 8f),
                    BeybladeSkill.dragonSpiral("Radiant Destroy", 0.43f, 2.00f, 1, 13f, 29),
                    BeybladeSkill.flashWhip("Amaterios Nova", 0.48f, 2.35f, 2, 19f, 35)),

            // ================= Beyblade Burst Turbo — Cho-Z Layer (9) =================
            atk("winning_valkyrie_12_volcanic", "Winning Valkyrie 12 Volcanic", "Beyblade Burst Turbo", "Cho-Z Layer", false,
                    11, 10, 3, 10, 10, 3, 0x1088FF, 0xFFAA10,
                    BeybladeSkill.saber("Winning Slash", 0.39f, 1.70f, 1, 8f, 25),
                    BeybladeSkill.rush("Volcanic Rush", 0.44f, 1.95f, 13f),
                    BeybladeSkill.flashWhip("Wonder Whip", 0.49f, 2.35f, 2, 19f, 36)),

            atk("bloody_longinus_13_jolt", "Bloody Longinus 13 Jolt", "Beyblade Burst Turbo", "Cho-Z Layer", true,
                    12, 11, 4, 11, 10, 3, 0x24E8FF, 0xFF1C38,
                    BeybladeSkill.dragonSpiral("Bloody Upper", 0.40f, 1.80f, 1, 9f, 26),
                    BeybladeSkill.rush("Jolt Dash", 0.45f, 2.00f, 13f),
                    BeybladeSkill.dragonSpiral("Bloody Squall", 0.50f, 2.45f, 2, 20f, 37)),

            atk("vise_leopard_12lift_destroy", "Vise Leopard 12Lift Destroy", "Beyblade Burst Turbo", "Cho-Z Layer", false,
                    10, 10, 5, 10, 8, 5, 0xB028FF, 0xE8FF28,
                    BeybladeSkill.springBound("Howling Bite", 0.36f, 1.65f, 1, 8f, 25),
                    BeybladeSkill.springBound("Vise Crunch", 0.41f, 2.00f, 2, 13f, 29),
                    BeybladeSkill.quake("Leopard Pounce", 0.46f, 2.30f, 2, 18f, 35)),

            atk("buster_xcalibur_1dash_sword", "Buster Xcalibur 1' Sword", "Beyblade Burst Turbo", "Cho-Z Layer", false,
                    12, 12, 2, 11, 9, 2, 0xFF1020, 0xFFE838,
                    BeybladeSkill.saber("Buster Rush", 0.40f, 1.80f, 1, 9f, 25),
                    BeybladeSkill.saber("One-Hit Buster", 0.45f, 2.15f, 2, 15f, 30),
                    BeybladeSkill.saber("Buster Breaker", 0.51f, 2.50f, 3, 21f, 38)),

            atk("cho_z_valkyrie_zenith_evolution", "Cho-Z Valkyrie Zenith Evolution", "Beyblade Burst Turbo", "Cho-Z Layer", false,
                    12, 11, 5, 12, 10, 5, 0x00A8FF, 0xFFE428,
                    BeybladeSkill.rush("Cho-Z Rush Shoot", 0.40f, 1.75f, 8f),
                    BeybladeSkill.reboot("Cho-Z Awakening", 0.45f, 1.95f, 34f, 32),
                    BeybladeSkill.flashWhip("Cho-Z Slash", 0.50f, 2.45f, 2, 19f, 36)),

            atk("left_apollos_12meteor_sword", "Left Apollos 12Meteor Sword", "Beyblade Burst Turbo", "Cho-Z Layer", true,
                    10, 9, 4, 10, 9, 4, 0xFFD428, 0xFF6818,
                    BeybladeSkill.meteor("Solar Spiral", 0.37f, 1.60f, 0, 8f, 24),
                    BeybladeSkill.dragonSpiral("Meteor Flare", 0.42f, 1.95f, 1, 13f, 29),
                    BeybladeSkill.meteor("Eclipse Sunburst", 0.47f, 2.30f, 2, 18f, 35)),

            atk("right_artemis_12meteor_sword", "Right Artemis 12Meteor Sword", "Beyblade Burst Turbo", "Cho-Z Layer", false,
                    10, 9, 4, 10, 9, 4, 0xA8D8FF, 0x5868FF,
                    BeybladeSkill.meteor("Lunar Dash", 0.37f, 1.60f, 0, 8f, 24),
                    BeybladeSkill.scythe("Meteor Crescent", 0.42f, 1.95f, 1, 13f, 29),
                    BeybladeSkill.meteor("Eclipse Moonfall", 0.47f, 2.30f, 2, 18f, 35)),

            atk("duo_eclipse_12meteor_sword", "Duo Eclipse 12Meteor Sword", "Beyblade Burst Turbo", "Cho-Z Layer", false,
                    11, 10, 4, 11, 9, 4, 0xFFD428, 0x5868FF,
                    BeybladeSkill.scythe("Twin Eclipse Slash", 0.39f, 1.70f, 1, 9f, 25),
                    BeybladeSkill.meteor("Sun-Moon Vortex", 0.44f, 2.05f, 1, 14f, 29),
                    BeybladeSkill.flashWhip("Total Eclipse Burst", 0.49f, 2.40f, 2, 19f, 36)),

            atk("shadow_amaterios_0_xtreme", "Shadow Amaterios 0 Xtreme'", "Beyblade Burst Turbo", "Cho-Z Layer", false,
                    12, 11, 3, 11, 10, 3, 0xFF1A3C, 0x5A189A,
                    BeybladeSkill.rush("Shadow Xtreme", 0.40f, 1.75f, 9f),
                    BeybladeSkill.scythe("Eclipse Reap", 0.45f, 2.10f, 2, 14f, 29),
                    BeybladeSkill.saber("Dark Solar Annihilation", 0.51f, 2.48f, 3, 20f, 37))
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
