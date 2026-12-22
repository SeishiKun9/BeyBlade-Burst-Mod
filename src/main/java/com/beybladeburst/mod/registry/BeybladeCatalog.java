package com.beybladeburst.mod.registry;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Authoritative catalog of all 55 Beyblades (31 Attack + 24 Defense, plus
 * Stamina-type profile ready)
 * across Burst S1, Evolution (God), and Turbo (Cho-Z).
 *
 * Balanced 5-Stat Archetype Matrix (equal total budget per era):
 * - ATTACK : High Attack Power & Speed | Average Health | Average-to-Low
 * Defense & Stamina
 * - DEFENSE: High Health & Defense | Average Stamina | Average-to-Low Attack
 * Power & Speed
 * - STAMINA: High Health & Stamina | Average Speed | Average-to-Low Attack
 * Power & Defense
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
         * Anime-accurate movement trajectory + 3D GeckoLib animation choreography for
         * every special move.
         */
        public enum SkillStyle {
                RUSH_LAUNCH, // Rapid 3-hit zig-zag star barrage snapping across the opponent (Valt's Rush
                             // Launch / Volcanic Rush)
                FLASH_WHIP, // Wall-banking Tornado Ridge whip -> blinding lightning cross through center
                            // (Flash Launch / Cho-Z Slash)
                SABER_CHARGE, // Brief sword-alignment wind-up -> unstoppable dead-straight broadsword thrust
                              // (Xcalibur's Saber / Impact)
                DRAGON_SPIRAL, // Left-spin tightening icy vortex spiral -> rising Metal Dragon Uppercut (Lui's
                               // Longinus)
                SCYTHE_REAP, // Wide curving crescent-moon flank -> reverse slicing double-strike (Daigo's
                             // Deathscyther)
                QUAKE_HOP, // Erratic multi-bounce airborne Quake-tip hop-slam / Leopard Pounce!
                SPRING_BOUND, // Bound-blade coil-back spring compression -> double-force elastic rebound (God
                              // Valkyrie / Vise Crunch)
                REBOOT_SURGE, // Mid-battle driver retraction center drop -> awakened overdrive surge +
                              // stamina gain!
                METEOR_ORBIT, // High-speed elliptical comet slingshot along outer rim -> diagonal meteor
                              // dive!
                SPIN_STEAL, // Low-attack spin-equalization stamina drain (ready for Stamina types)
                FORTRESS, // Base iron counter-guard wall
                CHAIN_FORTRESS, // Kerbeus / Unicorn / Anubis / Baldur / Orichalcum iron chain center-lock +
                                // heavy counter repel
                ROLLER_PARRY, // Kreis Satan / Wyvern / Evil-eye free-spinning roller deflection + stamina
                              // heal + zero burst
                CYCLONE_WALL, // Blast Jinnius / Shelter Regulus / Quetzalcoatl elevated rising shield +
                              // attacker airborne lift
                BAHAMUT_LOCK, // Arc Bahamut / Hazard Kerbeus / Shadow Orichalcum burst-proof lock recovering
                              // burst clicks
                ARMOR_BURST, // Revive Phoenix / Dead Phoenix detachable armor shockwave counter + heavy
                             // burst impact
                SUCTION_ANCHOR // Orb Egis Quest suction / Emperor Forneus Emperor Drift immovable dead-center
                               // anchor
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
                        float spinStealAmount) {
                public static BeybladeSkill rush(String name, float speed, float knock, float cost) {
                        return new BeybladeSkill(name, SkillStyle.RUSH_LAUNCH, speed, knock, 0, cost, 0.0f, 20, 24,
                                        0.0f);
                }

                public static BeybladeSkill flashWhip(String name, float speed, float knock, int burst, float cost,
                                int cd) {
                        return new BeybladeSkill(name, SkillStyle.FLASH_WHIP, speed, knock, burst, cost, 0.0f, 22, cd,
                                        0.0f);
                }

                public static BeybladeSkill saber(String name, float speed, float knock, int burst, float cost,
                                int cd) {
                        return new BeybladeSkill(name, SkillStyle.SABER_CHARGE, speed, knock, burst, cost, 0.0f, 20, cd,
                                        0.0f);
                }

                public static BeybladeSkill dragonSpiral(String name, float speed, float knock, int burst, float cost,
                                int cd) {
                        return new BeybladeSkill(name, SkillStyle.DRAGON_SPIRAL, speed, knock, burst, cost, 0.0f, 22,
                                        cd, 0.0f);
                }

                public static BeybladeSkill scythe(String name, float speed, float knock, int burst, float cost,
                                int cd) {
                        return new BeybladeSkill(name, SkillStyle.SCYTHE_REAP, speed, knock, burst, cost, 0.0f, 20, cd,
                                        0.0f);
                }

                public static BeybladeSkill quake(String name, float speed, float knock, int burst, float cost,
                                int cd) {
                        return new BeybladeSkill(name, SkillStyle.QUAKE_HOP, speed, knock, burst, cost, 0.0f, 22, cd,
                                        0.0f);
                }

                public static BeybladeSkill springBound(String name, float speed, float knock, int burst, float cost,
                                int cd) {
                        return new BeybladeSkill(name, SkillStyle.SPRING_BOUND, speed, knock, burst, cost, 0.0f, 20, cd,
                                        0.0f);
                }

                public static BeybladeSkill reboot(String name, float speed, float knock, float gain, int cd) {
                        return new BeybladeSkill(name, SkillStyle.REBOOT_SURGE, speed, knock, 1, 2.0f, gain, 24, cd,
                                        0.0f);
                }

                public static BeybladeSkill meteor(String name, float speed, float knock, int burst, float cost,
                                int cd) {
                        return new BeybladeSkill(name, SkillStyle.METEOR_ORBIT, speed, knock, burst, cost, 0.0f, 20, cd,
                                        0.0f);
                }

                public static BeybladeSkill spinSteal(String name, float speed, float knock, float steal, int cd) {
                        return new BeybladeSkill(name, SkillStyle.SPIN_STEAL, speed, knock, 0, 4.0f, 0.0f, 16, cd,
                                        steal);
                }

                public static BeybladeSkill fortress(String name, float knock, float cost, int cd) {
                        return new BeybladeSkill(name, SkillStyle.FORTRESS, 0.10f, knock, 0, cost, 0.0f, 14, cd, 0.0f);
                }

                public static BeybladeSkill chainFortress(String name, float knock, float cost, int cd) {
                        return new BeybladeSkill(name, SkillStyle.CHAIN_FORTRESS, 0.10f, knock, 1, cost, 0.0f, 18, cd,
                                        0.0f);
                }

                public static BeybladeSkill rollerParry(String name, float knock, float heal, float cost, int cd) {
                        return new BeybladeSkill(name, SkillStyle.ROLLER_PARRY, 0.14f, knock, 0, cost, heal, 18, cd,
                                        0.0f);
                }

                public static BeybladeSkill cycloneWall(String name, float knock, int burst, float cost, int cd) {
                        return new BeybladeSkill(name, SkillStyle.CYCLONE_WALL, 0.14f, knock, burst, cost, 0.0f, 18, cd,
                                        0.0f);
                }

                public static BeybladeSkill bahamutLock(String name, float knock, int burst, float cost, int cd) {
                        return new BeybladeSkill(name, SkillStyle.BAHAMUT_LOCK, 0.12f, knock, burst, cost, 8.0f, 20, cd,
                                        0.0f);
                }

                public static BeybladeSkill armorBurst(String name, float knock, int burst, float cost, int cd) {
                        return new BeybladeSkill(name, SkillStyle.ARMOR_BURST, 0.24f, knock, burst, cost, 0.0f, 20, cd,
                                        0.0f);
                }

                public static BeybladeSkill suctionAnchor(String name, float knock, float cost, int cd) {
                        return new BeybladeSkill(name, SkillStyle.SUCTION_ANCHOR, 0.16f, knock, 1, cost, 4.0f, 20, cd,
                                        0.0f);
                }
        }

        public record BeybladeSpec(
                        String id,
                        String displayName,
                        String series,
                        String systemLabel,
                        BeybladeType type,
                        boolean leftSpin,
                        int health,
                        int attack,
                        int defense,
                        int stamina,
                        int speed,
                        int burst,
                        int weight,
                        int primaryTrailRgb,
                        int secondaryTrailRgb,
                        List<BeybladeSkill> attackSkills,
                        List<BeybladeSkill> defendSkills) {
                /** Max structural HP driven directly by the balanced Health stat. */
                public float maxHealthPoints() {
                        return 100.0f + health * 18.0f;
                }

                /**
                 * Max spin duration in ticks driven directly by the balanced Stamina stat (with
                 * modest weight carry).
                 */
                public float maxStaminaTicks() {
                        return 220.0f + stamina * 60.0f + weight * 10.0f;
                }

                /** Burst lock tooth segments driven by Health + Defense. */
                public int burstResistanceClicks() {
                        return Math.max(3, 3 + (health + defense) / 5);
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

        /**
         * Attack Type builder:
         * High Attack Power & Speed | Average Health | Average-to-Low Defense &
         * Stamina.
         */
        private static BeybladeSpec atk(
                        String id, String name, String series, String sys, boolean left,
                        int hp, int atk, int def, int sta, int spd, int bst, int wgt,
                        int c1, int c2,
                        BeybladeSkill s1, BeybladeSkill s2, BeybladeSkill s3) {
                return validated(new BeybladeSpec(
                                id, name, series, sys, BeybladeType.ATTACK, left,
                                hp, atk, def, sta, spd, bst, wgt,
                                c1, c2,
                                List.of(s1, s2, s3),
                                List.of()));
        }

        /**
         * Defense Type builder:
         * High Health & Defense | Average Stamina | Average-to-Low Attack Power &
         * Speed.
         */
        private static BeybladeSpec def(
                        String id, String name, String series, String sys, boolean left,
                        int hp, int atk, int def, int sta, int spd, int bst, int wgt,
                        int c1, int c2,
                        BeybladeSkill d1, BeybladeSkill d2, BeybladeSkill d3) {
                return validated(new BeybladeSpec(
                                id, name, series, sys, BeybladeType.DEFENSE, left,
                                hp, atk, def, sta, spd, bst, wgt,
                                c1, c2,
                                List.of(),
                                List.of(d1, d2, d3)));
        }

        /**
         * Stamina Type builder (ready for upcoming Stamina-type Beyblades):
         * High Health & Stamina | Average Speed | Average-to-Low Attack Power &
         * Defense.
         */
        @SuppressWarnings("unused")
        private static BeybladeSpec sta(
                        String id, String name, String series, String sys, boolean left,
                        int hp, int atk, int def, int sta, int spd, int bst, int wgt,
                        int c1, int c2,
                        List<BeybladeSkill> atkSkills, List<BeybladeSkill> defSkills) {
                return validated(new BeybladeSpec(
                                id, name, series, sys, BeybladeType.STAMINA, left,
                                hp, atk, def, sta, spd, bst, wgt,
                                c1, c2,
                                atkSkills,
                                defSkills));
        }

        /**
         * Enforces the strict type-balance invariant across every Beyblade in the
         * catalog so no type drifts out of spec.
         */
        private static BeybladeSpec validated(BeybladeSpec s) {
                switch (s.type()) {
                        case ATTACK -> {
                                if (s.attack() <= s.health() || s.speed() <= s.health()
                                                || s.health() <= s.defense() || s.health() <= s.stamina()) {
                                        throw new IllegalStateException(
                                                        "Unbalanced ATTACK stats on " + s.id() + ": " + s);
                                }
                        }
                        case DEFENSE -> {
                                if (s.health() <= s.stamina() || s.defense() <= s.stamina()
                                                || s.stamina() <= s.attack() || s.stamina() <= s.speed()) {
                                        throw new IllegalStateException(
                                                        "Unbalanced DEFENSE stats on " + s.id() + ": " + s);
                                }
                        }
                        case STAMINA -> {
                                if (s.health() <= s.speed() || s.stamina() <= s.speed()
                                                || s.speed() <= s.attack() || s.speed() <= s.defense()) {
                                        throw new IllegalStateException(
                                                        "Unbalanced STAMINA stats on " + s.id() + ": " + s);
                                }
                        }
                }
                return s;
        }

        public static final List<BeybladeSpec> ALL = List.of(
                        // =====================================================================
                        // ATTACK: Burst Season 1 — Single Layer (6) [HP 5-6 | ATK 7-9 | DEF 3-4 | STA
                        // 3-4 | SPD 7-9]
                        // =====================================================================
                        atk("valkyrie_wing_accel", "Valkyrie Wing Accel", "Beyblade Burst", "Single Layer", false,
                                        6, 8, 3, 4, 9, 7, 4, 0x288CFF, 0xFFD43B,
                                        BeybladeSkill.rush("Rush Shoot", 0.34f, 1.45f, 7f),
                                        BeybladeSkill.flashWhip("Flash Shoot", 0.40f, 1.75f, 1, 11f, 28),
                                        BeybladeSkill.flashWhip("Winged Launch", 0.44f, 2.00f, 1, 16f, 34)),

                        atk("deathscyther_oval_accel", "Deathscyther Oval Accel", "Beyblade Burst", "Single Layer",
                                        false,
                                        6, 7, 4, 4, 8, 6, 4, 0x9B30FF, 0x58FF4A,
                                        BeybladeSkill.scythe("Grim Sweep", 0.33f, 1.45f, 0, 6f, 23),
                                        BeybladeSkill.scythe("Scythe Reap", 0.37f, 1.70f, 1, 10f, 27),
                                        BeybladeSkill.scythe("Reaper's Edge", 0.41f, 1.95f, 1, 15f, 32)),

                        atk("odin_central_blow", "Odin Central Blow", "Beyblade Burst", "Single Layer", false,
                                        6, 8, 4, 4, 8, 7, 5, 0x48C8FF, 0xDCE8F8,
                                        BeybladeSkill.saber("Spear Thrust", 0.34f, 1.45f, 0, 7f, 23),
                                        BeybladeSkill.rush("Gungnir Rush", 0.37f, 1.65f, 10f),
                                        BeybladeSkill.meteor("Valhalla Blow", 0.42f, 1.95f, 1, 15f, 32)),

                        atk("minoboros_oval_quake", "Minoboros Oval Quake", "Beyblade Burst", "Single Layer", false,
                                        5, 8, 3, 3, 9, 7, 4, 0xFF5A1F, 0xD91E36,
                                        BeybladeSkill.quake("Quake Hop", 0.34f, 1.55f, 0, 8f, 24),
                                        BeybladeSkill.saber("Labyrinth Charge", 0.38f, 1.75f, 1, 12f, 28),
                                        BeybladeSkill.quake("Bull Quake Crash", 0.42f, 2.05f, 2, 17f, 34)),

                        atk("xcalibur_force_xtreme", "Xcalibur Force Xtreme", "Beyblade Burst", "Single Layer", false,
                                        5, 9, 3, 3, 8, 9, 6, 0xFF1E32, 0xFFD028,
                                        BeybladeSkill.rush("Xtreme Dash", 0.36f, 1.55f, 8f),
                                        BeybladeSkill.saber("Saber Impact", 0.41f, 1.90f, 1, 13f, 29),
                                        BeybladeSkill.saber("One-Hit Saber", 0.46f, 2.25f, 2, 19f, 36)),

                        atk("amaterios_aero_assault", "Amaterios Aero Assault", "Beyblade Burst", "Single Layer", false,
                                        6, 9, 3, 3, 9, 8, 5, 0xFFD828, 0xFFF4C0,
                                        BeybladeSkill.rush("Sunbeam Dash", 0.35f, 1.50f, 7f),
                                        BeybladeSkill.meteor("Solar Assault", 0.40f, 1.80f, 1, 12f, 27),
                                        BeybladeSkill.flashWhip("Amaterios Flare", 0.45f, 2.10f, 2, 17f, 34)),

                        // =====================================================================
                        // ATTACK: Burst Season 1 — Dual Layer (8) [HP 6-7 | ATK 8-10 | DEF 3-5 | STA
                        // 3-5 | SPD 8-10]
                        // =====================================================================
                        atk("victory_valkyrie_boost_variable", "Victory Valkyrie Boost Variable", "Beyblade Burst",
                                        "Dual Layer", false,
                                        6, 9, 4, 4, 10, 8, 6, 0x1A78FF, 0xFFC820,
                                        BeybladeSkill.rush("Rush Launch", 0.36f, 1.50f, 7f),
                                        BeybladeSkill.flashWhip("Flash Launch", 0.42f, 1.85f, 1, 12f, 28),
                                        BeybladeSkill.flashWhip("Ultra Flash Launch", 0.47f, 2.20f, 2, 18f, 35)),

                        atk("dark_deathscyther_force_jaggy", "Dark Deathscyther Force Jaggy", "Beyblade Burst",
                                        "Dual Layer", false,
                                        7, 8, 5, 5, 8, 7, 6, 0x7A20E8, 0x66FF44,
                                        BeybladeSkill.scythe("Dark Fang", 0.34f, 1.45f, 0, 6f, 23),
                                        BeybladeSkill.scythe("Dual Scythe", 0.38f, 1.75f, 1, 11f, 27),
                                        BeybladeSkill.scythe("Double Strike", 0.43f, 2.05f, 2, 16f, 33)),

                        atk("obelisk_odin_triple_xtreme", "Obelisk Odin Triple Xtreme", "Beyblade Burst", "Dual Layer",
                                        false,
                                        6, 9, 4, 4, 9, 8, 6, 0x2CA8FF, 0xF2C94C,
                                        BeybladeSkill.rush("Triple Thrust", 0.35f, 1.50f, 7f),
                                        BeybladeSkill.meteor("Obelisk Charge", 0.40f, 1.75f, 1, 11f, 27),
                                        BeybladeSkill.saber("Gungnir Breaker", 0.44f, 2.10f, 2, 17f, 34)),

                        atk("xeno_xcalibur_magnum_impact", "Xeno Xcalibur Magnum Impact", "Beyblade Burst",
                                        "Dual Layer", false,
                                        6, 10, 3, 3, 9, 10, 8, 0xFF1828, 0xFFE040,
                                        BeybladeSkill.saber("Magnum Charge", 0.37f, 1.65f, 1, 9f, 25),
                                        BeybladeSkill.saber("Double Impact", 0.42f, 2.00f, 1, 14f, 30),
                                        BeybladeSkill.saber("Saber Strike", 0.48f, 2.35f, 2, 20f, 37)),

                        atk("mad_minoboros_quarter_quake", "Mad Minoboros Quarter Quake", "Beyblade Burst",
                                        "Dual Layer", false,
                                        6, 9, 3, 3, 9, 8, 6, 0xFF3B1A, 0xFFA41B,
                                        BeybladeSkill.quake("Mad Quake", 0.35f, 1.55f, 0, 8f, 24),
                                        BeybladeSkill.flashWhip("Quarter Smash", 0.40f, 1.85f, 1, 13f, 29),
                                        BeybladeSkill.quake("Rampage Quake", 0.44f, 2.15f, 2, 18f, 35)),

                        atk("beast_behemoth_heavy_hold", "Beast Behemoth Heavy Hold", "Beyblade Burst", "Dual Layer",
                                        false,
                                        7, 9, 5, 4, 8, 8, 8, 0xD41838, 0xF4B83A,
                                        BeybladeSkill.rush("Beast Fang", 0.33f, 1.55f, 7f),
                                        BeybladeSkill.saber("Savage Charge", 0.38f, 1.85f, 1, 12f, 28),
                                        BeybladeSkill.quake("Behemoth Crush", 0.42f, 2.15f, 2, 17f, 34)),

                        atk("fang_fenrir_boost_jaggy", "Fang Fenrir Boost Jaggy", "Beyblade Burst", "Dual Layer", false,
                                        6, 9, 4, 4, 9, 8, 6, 0xE82838, 0xD8E4F8,
                                        BeybladeSkill.rush("Wolf Fang Rush", 0.36f, 1.55f, 7f),
                                        BeybladeSkill.springBound("Jaggy Bite", 0.40f, 1.85f, 1, 12f, 27),
                                        BeybladeSkill.saber("Fenrir Howl Crash", 0.45f, 2.15f, 2, 17f, 34)),

                        atk("lost_longinus_nine_spiral", "Lost Longinus Nine Spiral", "Beyblade Burst", "Dual Layer",
                                        true,
                                        6, 10, 4, 4, 9, 9, 9, 0x38DCFF, 0xE8F8FF,
                                        BeybladeSkill.dragonSpiral("Lost Spiral", 0.37f, 1.60f, 1, 8f, 25),
                                        BeybladeSkill.dragonSpiral("Metal Dragon Upper", 0.42f, 1.95f, 1, 13f, 29),
                                        BeybladeSkill.dragonSpiral("Dragon Scream", 0.47f, 2.30f, 2, 19f, 36)),

                        // =====================================================================
                        // ATTACK: Beyblade Burst Evolution — God Layer (8) [HP 6-7 | ATK 9-11 | DEF 4-5
                        // | STA 4-5 | SPD 9-11]
                        // =====================================================================
                        atk("god_valkyrie_6vortex_reboot", "God Valkyrie 6Vortex Reboot", "Beyblade Burst Evolution",
                                        "God Layer", false,
                                        7, 10, 4, 5, 10, 9, 7, 0x1E80FF, 0xFFE030,
                                        BeybladeSkill.springBound("Spring Attack", 0.37f, 1.65f, 1, 8f, 25),
                                        BeybladeSkill.reboot("Reboot Acceleration", 0.43f, 1.75f, 26f, 32),
                                        BeybladeSkill.flashWhip("Bound Flash", 0.47f, 2.25f, 2, 18f, 35)),

                        atk("strike_god_valkyrie_6vortex_ultimate_reboot",
                                        "Strike God Valkyrie 6Vortex Ultimate Reboot", "Beyblade Burst Evolution",
                                        "God Layer", false,
                                        7, 11, 4, 5, 11, 10, 8, 0x0090FF, 0xFFCC00,
                                        BeybladeSkill.springBound("Strike Spring", 0.39f, 1.75f, 1, 9f, 25),
                                        BeybladeSkill.reboot("Ultimate Reboot", 0.45f, 1.85f, 32f, 32),
                                        BeybladeSkill.flashWhip("Strike God Whip", 0.49f, 2.35f, 2, 19f, 36)),

                        atk("killer_deathscyther_2vortex_hunter", "Killer Deathscyther 2Vortex Hunter",
                                        "Beyblade Burst Evolution", "God Layer", false,
                                        7, 9, 5, 5, 10, 8, 7, 0xA020FF, 0xFF2068,
                                        BeybladeSkill.rush("Hunter Fang", 0.36f, 1.55f, 7f),
                                        BeybladeSkill.scythe("Twin Scythe", 0.41f, 1.85f, 1, 12f, 28),
                                        BeybladeSkill.scythe("Double Strike", 0.45f, 2.15f, 2, 17f, 34)),

                        atk("sieg_xcalibur_1_iron", "Sieg Xcalibur 1 Iron", "Beyblade Burst Evolution", "God Layer",
                                        false,
                                        6, 11, 4, 4, 10, 11, 9, 0xFF1424, 0xFFD838,
                                        BeybladeSkill.saber("Iron Saber", 0.38f, 1.70f, 1, 9f, 25),
                                        BeybladeSkill.saber("Triple Saber", 0.43f, 2.05f, 2, 14f, 30),
                                        BeybladeSkill.saber("Triple Impact", 0.49f, 2.40f, 2, 20f, 37)),

                        atk("nightmare_longinus_destroy", "Nightmare Longinus Destroy", "Beyblade Burst Evolution",
                                        "God Layer", true,
                                        7, 11, 5, 4, 10, 10, 11, 0x18C8FF, 0x8844FF,
                                        BeybladeSkill.dragonSpiral("Nightmare Boost", 0.38f, 1.70f, 1, 9f, 25),
                                        BeybladeSkill.dragonSpiral("Metal Dragon Crush", 0.43f, 2.05f, 2, 14f, 30),
                                        BeybladeSkill.dragonSpiral("Dragon Scream", 0.48f, 2.38f, 2, 19f, 36)),

                        atk("twin_nemesis_3hit_ultimate_reboot", "Twin Nemesis 3Hit Ultimate Reboot",
                                        "Beyblade Burst Evolution", "God Layer", false,
                                        7, 10, 5, 5, 9, 9, 8, 0xFF28A8, 0x6B18D8,
                                        BeybladeSkill.dragonSpiral("Upper Mode", 0.36f, 1.65f, 1, 8f, 25),
                                        BeybladeSkill.quake("Smash Mode", 0.41f, 1.95f, 1, 13f, 29),
                                        BeybladeSkill.reboot("Twin Nemesis Crash", 0.46f, 2.25f, 22f, 35)),

                        atk("beat_kukulcan_7under_hunter", "Beat Kukulcan 7Under Hunter", "Beyblade Burst Evolution",
                                        "God Layer", false,
                                        7, 10, 5, 4, 10, 9, 8, 0x48FF40, 0xFFD020,
                                        BeybladeSkill.rush("Beat Rush", 0.37f, 1.60f, 8f),
                                        BeybladeSkill.springBound("Kukulcan Strike", 0.42f, 1.90f, 1, 13f, 29),
                                        BeybladeSkill.flashWhip("Winged Serpent Whip", 0.46f, 2.25f, 2, 18f, 35)),

                        atk("shining_amaterios_3_destroy", "Shining Amaterios 3 Destroy'", "Beyblade Burst Evolution",
                                        "God Layer", false,
                                        7, 11, 4, 4, 10, 10, 9, 0xFFE030, 0xFF3828,
                                        BeybladeSkill.rush("Shining Rush", 0.38f, 1.65f, 8f),
                                        BeybladeSkill.dragonSpiral("Radiant Destroy", 0.43f, 2.00f, 1, 13f, 29),
                                        BeybladeSkill.flashWhip("Amaterios Nova", 0.48f, 2.35f, 2, 19f, 35)),

                        // =====================================================================
                        // ATTACK: Beyblade Burst Turbo — Cho-Z Layer (9) [HP 7-8 | ATK 10-12 | DEF 4-5
                        // | STA 4-5 | SPD 10-12]
                        // =====================================================================
                        atk("winning_valkyrie_12_volcanic", "Winning Valkyrie 12 Volcanic", "Beyblade Burst Turbo",
                                        "Cho-Z Layer", false,
                                        7, 11, 4, 4, 11, 10, 10, 0x1088FF, 0xFFAA10,
                                        BeybladeSkill.saber("Winning Slash", 0.39f, 1.70f, 1, 8f, 25),
                                        BeybladeSkill.rush("Volcanic Rush", 0.44f, 1.95f, 13f),
                                        BeybladeSkill.flashWhip("Wonder Whip", 0.49f, 2.35f, 2, 19f, 36)),

                        atk("bloody_longinus_13_jolt", "Bloody Longinus 13 Jolt", "Beyblade Burst Turbo", "Cho-Z Layer",
                                        true,
                                        7, 12, 5, 4, 11, 11, 11, 0x24E8FF, 0xFF1C38,
                                        BeybladeSkill.dragonSpiral("Bloody Upper", 0.40f, 1.80f, 1, 9f, 26),
                                        BeybladeSkill.rush("Jolt Dash", 0.45f, 2.00f, 13f),
                                        BeybladeSkill.dragonSpiral("Bloody Squall", 0.50f, 2.45f, 2, 20f, 37)),

                        atk("vise_leopard_12lift_destroy", "Vise Leopard 12Lift Destroy", "Beyblade Burst Turbo",
                                        "Cho-Z Layer", false,
                                        8, 10, 5, 5, 10, 10, 10, 0xB028FF, 0xE8FF28,
                                        BeybladeSkill.springBound("Howling Bite", 0.36f, 1.65f, 1, 8f, 25),
                                        BeybladeSkill.springBound("Vise Crunch", 0.41f, 2.00f, 2, 13f, 29),
                                        BeybladeSkill.quake("Leopard Pounce", 0.46f, 2.30f, 2, 18f, 35)),

                        atk("buster_xcalibur_1dash_sword", "Buster Xcalibur 1' Sword", "Beyblade Burst Turbo",
                                        "Cho-Z Layer", false,
                                        7, 12, 4, 4, 11, 12, 11, 0xFF1020, 0xFFE838,
                                        BeybladeSkill.saber("Buster Rush", 0.40f, 1.80f, 1, 9f, 25),
                                        BeybladeSkill.saber("One-Hit Buster", 0.45f, 2.15f, 2, 15f, 30),
                                        BeybladeSkill.saber("Buster Breaker", 0.51f, 2.50f, 3, 21f, 38)),

                        atk("cho_z_valkyrie_zenith_evolution", "Cho-Z Valkyrie Zenith Evolution",
                                        "Beyblade Burst Turbo", "Cho-Z Layer", false,
                                        8, 12, 5, 5, 11, 11, 12, 0x00A8FF, 0xFFE428,
                                        BeybladeSkill.rush("Cho-Z Rush Shoot", 0.40f, 1.75f, 8f),
                                        BeybladeSkill.reboot("Cho-Z Awakening", 0.45f, 1.95f, 34f, 32),
                                        BeybladeSkill.flashWhip("Cho-Z Slash", 0.50f, 2.45f, 2, 19f, 36)),

                        atk("left_apollos_12meteor_sword", "Left Apollos 12Meteor Sword", "Beyblade Burst Turbo",
                                        "Cho-Z Layer", true,
                                        7, 10, 5, 5, 10, 9, 10, 0xFFD428, 0xFF6818,
                                        BeybladeSkill.meteor("Solar Spiral", 0.37f, 1.60f, 0, 8f, 24),
                                        BeybladeSkill.dragonSpiral("Meteor Flare", 0.42f, 1.95f, 1, 13f, 29),
                                        BeybladeSkill.meteor("Eclipse Sunburst", 0.47f, 2.30f, 2, 18f, 35)),

                        atk("right_artemis_12meteor_sword", "Right Artemis 12Meteor Sword", "Beyblade Burst Turbo",
                                        "Cho-Z Layer", false,
                                        7, 10, 5, 5, 10, 9, 10, 0xA8D8FF, 0x5868FF,
                                        BeybladeSkill.meteor("Lunar Dash", 0.37f, 1.60f, 0, 8f, 24),
                                        BeybladeSkill.scythe("Meteor Crescent", 0.42f, 1.95f, 1, 13f, 29),
                                        BeybladeSkill.meteor("Eclipse Moonfall", 0.47f, 2.30f, 2, 18f, 35)),

                        atk("duo_eclipse_12meteor_sword", "Duo Eclipse 12Meteor Sword", "Beyblade Burst Turbo",
                                        "Cho-Z Layer", false,
                                        8, 11, 5, 5, 11, 10, 11, 0xFFD428, 0x5868FF,
                                        BeybladeSkill.scythe("Twin Eclipse Slash", 0.39f, 1.70f, 1, 9f, 25),
                                        BeybladeSkill.meteor("Sun-Moon Vortex", 0.44f, 2.05f, 1, 14f, 29),
                                        BeybladeSkill.flashWhip("Total Eclipse Burst", 0.49f, 2.40f, 2, 19f, 36)),

                        atk("shadow_amaterios_0_xtreme", "Shadow Amaterios 0 Xtreme'", "Beyblade Burst Turbo",
                                        "Cho-Z Layer", false,
                                        7, 12, 4, 4, 12, 11, 11, 0xFF1A3C, 0x5A189A,
                                        BeybladeSkill.rush("Shadow Xtreme", 0.40f, 1.75f, 9f),
                                        BeybladeSkill.scythe("Eclipse Reap", 0.45f, 2.10f, 2, 14f, 29),
                                        BeybladeSkill.saber("Dark Solar Annihilation", 0.51f, 2.48f, 3, 20f, 37)),

                        // =====================================================================
                        // DEFENSE: Burst Season 1 — Single Layer (4) [HP 7-9 | ATK 3-4 | DEF 7-9 | STA
                        // 5-6 | SPD 3-4]
                        // =====================================================================
                        def("kerbeus_central_defense", "Kerbeus Central Defense", "Beyblade Burst", "Single Layer",
                                        false,
                                        8, 3, 9, 5, 3, 2, 5, 0x26C452, 0xFFD238,
                                        BeybladeSkill.chainFortress("Chain Guard", 1.85f, 6f, 22),
                                        BeybladeSkill.chainFortress("Cerberus Wall", 2.05f, 9f, 26),
                                        BeybladeSkill.chainFortress("Chain Launch", 2.25f, 13f, 30)),

                        def("wyvern_armed_massive", "Wyvern Armed Massive", "Beyblade Burst", "Single Layer", false,
                                        8, 3, 8, 6, 4, 2, 5, 0x9C38F0, 0xFFE042,
                                        BeybladeSkill.rollerParry("Wing Deflect", 1.80f, 12f, 6f, 22),
                                        BeybladeSkill.rollerParry("Massive Guard", 2.00f, 18f, 9f, 26),
                                        BeybladeSkill.cycloneWall("Wyvern Shield", 2.20f, 1, 13f, 30)),

                        def("unicorn_ring_defense", "Unicorn Ring Defense", "Beyblade Burst", "Single Layer", false,
                                        8, 4, 8, 5, 4, 2, 5, 0x28D4EC, 0xE6F2FF,
                                        BeybladeSkill.chainFortress("Ring Guard", 1.80f, 6f, 22),
                                        BeybladeSkill.chainFortress("Horn Parry", 2.00f, 9f, 26),
                                        BeybladeSkill.cycloneWall("Unicorn Counter", 2.20f, 1, 13f, 30)),

                        def("evil_eye_wing_needle", "Evil-eye Wing Needle", "Beyblade Burst", "Single Layer", false,
                                        8, 3, 8, 6, 3, 2, 4, 0xD42040, 0xF8CC38,
                                        BeybladeSkill.rollerParry("Serpent Coil", 1.80f, 12f, 6f, 22),
                                        BeybladeSkill.chainFortress("Needle Anchor", 2.00f, 9f, 26),
                                        BeybladeSkill.rollerParry("Ouroboros Glare", 2.20f, 20f, 12f, 30)),

                        // =====================================================================
                        // DEFENSE: Burst Season 1 — Dual Layer (7) [HP 8-10 | ATK 3-5 | DEF 8-10 | STA
                        // 6-7 | SPD 3-5]
                        // =====================================================================
                        def("kaiser_kerbeus_limited_press", "Kaiser Kerbeus Limited Press", "Beyblade Burst",
                                        "Dual Layer", false,
                                        9, 4, 9, 6, 3, 2, 7, 0x22D658, 0xFFE038,
                                        BeybladeSkill.chainFortress("Chain Launch", 1.95f, 7f, 22),
                                        BeybladeSkill.chainFortress("Kaiser Guard", 2.15f, 10f, 26),
                                        BeybladeSkill.chainFortress("Triple Chain Wall", 2.35f, 14f, 31)),

                        def("wild_wyvern_vertical_orbit", "Wild Wyvern Vertical Orbit", "Beyblade Burst", "Dual Layer",
                                        false,
                                        9, 4, 9, 7, 4, 3, 7, 0xA844FF, 0xFFE448,
                                        BeybladeSkill.rollerParry("Orbit Glide", 1.90f, 15f, 6f, 22),
                                        BeybladeSkill.rollerParry("Shield Crash", 2.15f, 20f, 10f, 26),
                                        BeybladeSkill.cycloneWall("Tempest Deflect", 2.35f, 1, 14f, 31)),

                        def("unlock_unicorn_down_needle", "Unlock Unicorn Down Needle", "Beyblade Burst", "Dual Layer",
                                        false,
                                        9, 4, 9, 6, 4, 3, 6, 0x30DCFA, 0xEEF6FF,
                                        BeybladeSkill.chainFortress("Needle Lock", 1.90f, 7f, 22),
                                        BeybladeSkill.cycloneWall("Horn Barrier", 2.10f, 1, 10f, 26),
                                        BeybladeSkill.chainFortress("Unlock Counter", 2.30f, 14f, 30)),

                        def("exceed_evil_eye_gravity_atomic", "Exceed Evil-eye Gravity Atomic", "Beyblade Burst",
                                        "Dual Layer", false,
                                        9, 4, 9, 7, 3, 3, 7, 0xE62246, 0xFFCE38,
                                        BeybladeSkill.rollerParry("Atomic Orbit", 1.95f, 16f, 6f, 22),
                                        BeybladeSkill.bahamutLock("Gravity Lock", 2.15f, 1, 10f, 27),
                                        BeybladeSkill.rollerParry("Exceed Ouroboros", 2.35f, 24f, 13f, 31)),

                        def("quad_quetzalcoatl_jerk_press", "Quad Quetzalcoatl Jerk Press", "Beyblade Burst",
                                        "Dual Layer", false,
                                        8, 5, 9, 6, 5, 3, 7, 0x26D884, 0xFFD438,
                                        BeybladeSkill.cycloneWall("Plume Guard", 1.95f, 1, 7f, 23),
                                        BeybladeSkill.chainFortress("Press Counter", 2.15f, 10f, 26),
                                        BeybladeSkill.cycloneWall("Quetzal Cyclone", 2.38f, 1, 14f, 31)),

                        def("acid_anubis_yell_orbit", "Acid Anubis Yell Orbit", "Beyblade Burst", "Dual Layer", false,
                                        9, 4, 9, 6, 4, 2, 7, 0x2E58FF, 0xFFD840,
                                        BeybladeSkill.rollerParry("Orbit Guard", 1.90f, 15f, 6f, 22),
                                        BeybladeSkill.chainFortress("Jackal Wall", 2.12f, 10f, 26),
                                        BeybladeSkill.chainFortress("Anubis Judgment", 2.32f, 14f, 31)),

                        def("baldur_bumper_bite", "Baldur Bumper Bite", "Beyblade Burst", "Dual Layer", false,
                                        10, 4, 10, 6, 3, 3, 8, 0xFFD030, 0x3894FF,
                                        BeybladeSkill.chainFortress("Bumper Shield", 1.95f, 7f, 22),
                                        BeybladeSkill.bahamutLock("Sacred Octagon", 2.18f, 1, 10f, 27),
                                        BeybladeSkill.chainFortress("Baldur Aegis", 2.40f, 14f, 31)),

                        def("draciel_shield_central_press", "Draciel Shield Central Press", "Beyblade Burst", "Dual Layer", false,
                                        9, 4, 10, 6, 3, 3, 8, 0x20C474, 0xE8F2FF,
                                        BeybladeSkill.chainFortress("Tortoise Shell Guard", 1.98f, 7f, 22),
                                        BeybladeSkill.rollerParry("Steel Ball Counter", 2.18f, 18f, 10f, 26),
                                        BeybladeSkill.chainFortress("Fortress Gravity Wall", 2.42f, 14f, 31)),

                        // =====================================================================
                        // DEFENSE: Beyblade Burst Evolution — God Layer (8) [HP 9-11 | ATK 4-5 | DEF
                        // 10-11 | STA 6-7 | SPD 4-5]
                        // =====================================================================
                        def("kreis_satan_2glaive_loop", "Kreis Satan 2Glaive Loop", "Beyblade Burst Evolution",
                                        "God Layer", false,
                                        10, 4, 10, 7, 4, 3, 8, 0x52FF36, 0xA240FF,
                                        BeybladeSkill.rollerParry("Roller Defense", 2.00f, 18f, 6f, 22),
                                        BeybladeSkill.rollerParry("Roller Drift", 2.22f, 24f, 10f, 26),
                                        BeybladeSkill.cycloneWall("Cyclone Loop", 2.45f, 1, 14f, 31)),

                        def("tornado_wyvern_4glaive_atomic", "Tornado Wyvern 4Glaive Atomic",
                                        "Beyblade Burst Evolution", "God Layer", false,
                                        10, 4, 11, 7, 4, 3, 8, 0x9C3CFF, 0x38E2FF,
                                        BeybladeSkill.rollerParry("Tornado Wall", 2.05f, 18f, 6f, 22),
                                        BeybladeSkill.rollerParry("Atomic Deflect", 2.25f, 26f, 10f, 26),
                                        BeybladeSkill.cycloneWall("Tornado Barrier", 2.48f, 1, 14f, 31)),

                        def("guardian_kerbeus_heavy_revolve", "Guardian Kerbeus Heavy Revolve",
                                        "Beyblade Burst Evolution", "God Layer", false,
                                        10, 4, 10, 7, 4, 3, 9, 0x24D858, 0xFF8824,
                                        BeybladeSkill.chainFortress("Guardian Chain", 2.05f, 7f, 22),
                                        BeybladeSkill.rollerParry("Revolve Guard", 2.20f, 22f, 10f, 26),
                                        BeybladeSkill.bahamutLock("Kerbeus Sanctuary", 2.45f, 1, 14f, 31)),

                        def("blast_jinnius_5glaive_guard", "Blast Jinnius 5Glaive Guard", "Beyblade Burst Evolution",
                                        "God Layer", false,
                                        10, 5, 10, 7, 4, 3, 8, 0x32F0E2, 0xFFD438,
                                        BeybladeSkill.cycloneWall("Cyclone Lift", 2.05f, 1, 7f, 23),
                                        BeybladeSkill.cycloneWall("Cyclone Wall", 2.28f, 1, 11f, 27),
                                        BeybladeSkill.cycloneWall("Jinnius Hurricane", 2.52f, 2, 15f, 32)),

                        def("arc_bahamut_2bump_atomic", "Arc Bahamut 2Bump Atomic", "Beyblade Burst Evolution",
                                        "God Layer", true,
                                        11, 4, 11, 7, 4, 3, 9, 0xE62244, 0xF8C832,
                                        BeybladeSkill.bahamutLock("Arc Guard", 2.05f, 1, 7f, 23),
                                        BeybladeSkill.rollerParry("Draco Deflect", 2.25f, 24f, 10f, 27),
                                        BeybladeSkill.bahamutLock("Final Guard", 2.55f, 2, 15f, 32)),

                        def("shelter_regulus_5star_tower", "Shelter Regulus 5Star Tower", "Beyblade Burst Evolution",
                                        "God Layer", false,
                                        10, 5, 10, 7, 4, 3, 8, 0xFFA820, 0xEE2C3A,
                                        BeybladeSkill.cycloneWall("Tower Guard", 2.02f, 1, 7f, 23),
                                        BeybladeSkill.cycloneWall("Shelter Counter", 2.28f, 1, 11f, 27),
                                        BeybladeSkill.chainFortress("Lion Claw Fortress", 2.48f, 15f, 31)),

                        def("orichalcum_outer_octa", "Orichalcum Outer Octa", "Beyblade Burst Evolution", "God Layer",
                                        false,
                                        11, 4, 11, 7, 4, 3, 10, 0x38D8FF, 0xFFD838,
                                        BeybladeSkill.bahamutLock("Metal Lock", 2.05f, 1, 7f, 23),
                                        BeybladeSkill.chainFortress("Octa Bastion", 2.28f, 11f, 27),
                                        BeybladeSkill.bahamutLock("Orichalcum Seal", 2.52f, 2, 15f, 32)),

                        def("shadow_orichalcum_aero_bite", "Shadow Orichalcum Aero Bite", "Beyblade Burst Evolution",
                                        "God Layer", false,
                                        10, 5, 11, 7, 4, 4, 10, 0xE62040, 0x7A24D8,
                                        BeybladeSkill.bahamutLock("Shadow Lock", 2.08f, 1, 7f, 23),
                                        BeybladeSkill.chainFortress("Dark Bite Guard", 2.30f, 11f, 27),
                                        BeybladeSkill.bahamutLock("Obsidian Fortress", 2.55f, 2, 15f, 32)),

                        // =====================================================================
                        // DEFENSE: Beyblade Burst Turbo — Cho-Z Layer (5) [HP 10-12 | ATK 4-5 | DEF
                        // 11-12 | STA 7-8 | SPD 4-5]
                        // =====================================================================
                        def("emperor_forneus_0_yard", "Emperor Forneus 0 Yard", "Beyblade Burst Turbo", "Cho-Z Layer",
                                        false,
                                        10, 5, 11, 7, 5, 4, 11, 0x249CFF, 0xFFD638,
                                        BeybladeSkill.suctionAnchor("Emperor Guard", 2.10f, 7f, 23),
                                        BeybladeSkill.suctionAnchor("Emperor Drift", 2.35f, 11f, 27),
                                        BeybladeSkill.cycloneWall("Emperor Crash", 2.60f, 2, 15f, 32)),

                        def("revive_phoenix_10_friction", "Revive Phoenix 10 Friction", "Beyblade Burst Turbo",
                                        "Cho-Z Layer", false,
                                        11, 5, 12, 7, 5, 5, 12, 0xFF2C34, 0xFFD432,
                                        BeybladeSkill.chainFortress("Revive Guard", 2.12f, 7f, 23),
                                        BeybladeSkill.armorBurst("Revive Armor", 2.40f, 1, 12f, 28),
                                        BeybladeSkill.armorBurst("Revive Crush", 2.68f, 2, 16f, 33)),

                        def("hazard_kerbeus_7_atomic", "Hazard Kerbeus 7 Atomic", "Beyblade Burst Turbo", "Cho-Z Layer",
                                        false,
                                        11, 4, 12, 8, 4, 3, 11, 0x28E658, 0xFFF038,
                                        BeybladeSkill.chainFortress("Hazard Chain", 2.10f, 7f, 23),
                                        BeybladeSkill.rollerParry("Atomic Absorb", 2.32f, 26f, 10f, 27),
                                        BeybladeSkill.bahamutLock("Hazard Wall", 2.60f, 2, 15f, 32)),

                        def("orb_egis_outer_quest", "Orb Egis Outer Quest", "Beyblade Burst Turbo", "Cho-Z Layer",
                                        false,
                                        11, 4, 12, 7, 4, 3, 11, 0x3888FF, 0xA848FF,
                                        BeybladeSkill.suctionAnchor("Quest Suction", 2.10f, 6f, 22),
                                        BeybladeSkill.rollerParry("Medusa Orbs", 2.32f, 24f, 10f, 26),
                                        BeybladeSkill.suctionAnchor("Total Quest Lock", 2.62f, 14f, 32)),

                        def("dead_phoenix_0_atomic", "Dead Phoenix 0 Atomic", "Beyblade Burst Turbo", "Cho-Z Layer",
                                        false,
                                        12, 5, 12, 8, 4, 6, 13, 0xE6182C, 0xFFC428,
                                        BeybladeSkill.bahamutLock("Dead Fortress", 2.15f, 1, 8f, 23),
                                        BeybladeSkill.armorBurst("Dead Armor", 2.45f, 2, 12f, 28),
                                        BeybladeSkill.armorBurst("Dead Stinger", 2.75f, 2, 17f, 34)),

                        def("perfect_phoenix_0_atomic", "Perfect Phoenix 0 Atomic", "Beyblade Burst Turbo", "Cho-Z Layer",
                                        false,
                                        12, 5, 12, 8, 4, 6, 13, 0xFF3828, 0xFFF2CC,
                                        BeybladeSkill.bahamutLock("Perfect Fortress", 2.20f, 1, 8f, 23),
                                        BeybladeSkill.armorBurst("Perfect Armor Burst", 2.50f, 2, 12f, 28),
                                        BeybladeSkill.armorBurst("Ultimate Dead Stinger", 2.80f, 2, 17f, 34)),

                        def("gargoyle_8_massive", "Gargoyle 8 Massive", "Beyblade Burst Turbo", "Cho-Z Layer",
                                        false,
                                        10, 5, 11, 7, 4, 4, 11, 0x7A8498, 0xFFA824,
                                        BeybladeSkill.chainFortress("Stone Wing Guard", 2.08f, 7f, 22),
                                        BeybladeSkill.suctionAnchor("Gargoyle Perch", 2.30f, 11f, 27),
                                        BeybladeSkill.cycloneWall("Obsidian Bastion", 2.55f, 2, 15f, 32)),

                        def("kraken_11_prevail", "Kraken 11 Prevail", "Beyblade Burst Turbo", "Cho-Z Layer",
                                        false,
                                        11, 4, 11, 7, 4, 4, 11, 0x18B8CC, 0x3858E8,
                                        BeybladeSkill.chainFortress("Abyssal Coil", 2.08f, 7f, 22),
                                        BeybladeSkill.rollerParry("Tentacle Deflect", 2.30f, 24f, 10f, 26),
                                        BeybladeSkill.suctionAnchor("Maelstrom Hold", 2.58f, 14f, 32)),

                        def("sphinx_4_keep", "Sphinx 4 Keep", "Beyblade Burst Turbo", "Cho-Z Layer",
                                        false,
                                        11, 4, 11, 7, 4, 4, 11, 0xF4C430, 0x2468E8,
                                        BeybladeSkill.chainFortress("Pharaoh Wall", 2.08f, 7f, 22),
                                        BeybladeSkill.suctionAnchor("Keep Rubber Anchor", 2.32f, 10f, 26),
                                        BeybladeSkill.cycloneWall("Sandstorm Barrier", 2.56f, 2, 15f, 32)),

                        def("morrigna_7_defense", "Morrigna 7 Defense", "Beyblade Burst Turbo", "Cho-Z Layer",
                                        false,
                                        10, 5, 11, 7, 5, 4, 11, 0x9828D8, 0xE62048,
                                        BeybladeSkill.rollerParry("Raven Feathers Guard", 2.08f, 22f, 7f, 22),
                                        BeybladeSkill.chainFortress("Dark Shield Wall", 2.32f, 11f, 27),
                                        BeybladeSkill.cycloneWall("Shadow Wing Counter", 2.56f, 2, 15f, 32)));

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

        private BeybladeCatalog() {
        }
}
