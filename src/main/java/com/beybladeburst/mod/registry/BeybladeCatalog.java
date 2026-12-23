package com.beybladeburst.mod.registry;

import net.minecraft.ChatFormatting;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Authoritative catalog of all 109 Beyblades (35 Attack + 32 Defense + 24 Stamina + 18 Balance)
 * across Burst S1, Evolution (God), and Turbo (Cho-Z).
 *
 * Balanced 5-Stat Archetype Matrix (equal total budget per era):
 * - ATTACK : High Attack Power & Speed | Average Health | Average-to-Low Defense & Stamina
 * - DEFENSE: High Health & Defense | Average Stamina | Average-to-Low Attack Power & Speed
 * - STAMINA: High Health & Stamina | Average Speed | Average-to-Low Attack Power & Defense
 * - BALANCE: Well-rounded across all 5 stats + Shift+Right-Click Mode Change (Attack / Defense / Stamina)!
 */
public final class BeybladeCatalog {
        public enum BeybladeType {
                ATTACK("Attack", true, false),
                STAMINA("Stamina", true, true),
                DEFENSE("Defense", false, true),
                BALANCE("Balance", true, true);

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
         * Mode-Change state for Balance-type Beyblades toggled via Shift + Right-Click on the Beyblade item.
         */
        public enum BalanceMode {
                ATTACK(0, "Attack Mode", "ATK", ChatFormatting.RED),
                DEFENSE(1, "Defense Mode", "DEF", ChatFormatting.AQUA),
                STAMINA(2, "Stamina Mode", "STA", ChatFormatting.GREEN);

                private final int id;
                private final String label;
                private final String shortTag;
                private final ChatFormatting color;

                BalanceMode(int id, String label, String shortTag, ChatFormatting color) {
                        this.id = id;
                        this.label = label;
                        this.shortTag = shortTag;
                        this.color = color;
                }

                public int id() {
                        return id;
                }

                public String label() {
                        return label;
                }

                public String shortTag() {
                        return shortTag;
                }

                public ChatFormatting color() {
                        return color;
                }

                public BalanceMode next() {
                        return switch (this) {
                                case ATTACK -> DEFENSE;
                                case DEFENSE -> STAMINA;
                                case STAMINA -> ATTACK;
                        };
                }

                public BeybladeType asEffectiveType() {
                        return switch (this) {
                                case ATTACK -> BeybladeType.ATTACK;
                                case DEFENSE -> BeybladeType.DEFENSE;
                                case STAMINA -> BeybladeType.STAMINA;
                        };
                }

                public static BalanceMode byId(int id) {
                        return switch (Math.floorMod(id, 3)) {
                                case 1 -> DEFENSE;
                                case 2 -> STAMINA;
                                default -> ATTACK;
                        };
                }
        }

        /** Dual-spin Balance Beyblades (Legend / Requiem / Cho-Z Spriggan) switch to Left-Spin in Stamina Mode! */
        public static boolean isDualSpinBalance(String id) {
                return id.equals("legend_spriggan_7_merge")
                        || id.equals("spriggan_requiem_0_zeta")
                        || id.equals("cho_z_spriggan_0wall_zeta_dash");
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

                public static BeybladeSkill spinStealGuard(String name, float knock, float steal, int cd) {
                        return new BeybladeSkill(name, SkillStyle.SPIN_STEAL, 0.14f, knock, 0, 5.0f, 4.0f, 18, cd,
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
                /** Max structural HP driven directly by the balanced Health stat (tuned for thrilling multi-clash anime duels). */
                public float maxHealthPoints() {
                        return 240.0f + health * 38.0f;
                }

                /**
                 * Max spin duration in ticks driven directly by the balanced Stamina stat (tuned for long-lasting battles).
                 */
                public float maxStaminaTicks() {
                        return 480.0f + stamina * 115.0f + weight * 22.0f;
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
        private static BeybladeSpec sta(
                        String id, String name, String series, String sys, boolean left,
                        int hp, int atk, int def, int sta, int spd, int bst, int wgt,
                        int c1, int c2,
                        BeybladeSkill a1, BeybladeSkill a2, BeybladeSkill a3,
                        BeybladeSkill d1, BeybladeSkill d2, BeybladeSkill d3) {
                return validated(new BeybladeSpec(
                                id, name, series, sys, BeybladeType.STAMINA, left,
                                hp, atk, def, sta, spd, bst, wgt,
                                c1, c2,
                                List.of(a1, a2, a3),
                                List.of(d1, d2, d3)));
        }

        /**
         * Balance Type builder:
         * Well-rounded across all 5 stats (within 2 pts spread) + Mode Change via Shift+Right-Click!
         */
        private static BeybladeSpec bal(
                        String id, String name, String series, String sys, boolean left,
                        int hp, int atk, int def, int sta, int spd, int bst, int wgt,
                        int c1, int c2,
                        BeybladeSkill a1, BeybladeSkill a2, BeybladeSkill a3,
                        BeybladeSkill d1, BeybladeSkill d2, BeybladeSkill d3) {
                return validated(new BeybladeSpec(
                                id, name, series, sys, BeybladeType.BALANCE, left,
                                hp, atk, def, sta, spd, bst, wgt,
                                c1, c2,
                                List.of(a1, a2, a3),
                                List.of(d1, d2, d3)));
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
                        case BALANCE -> {
                                int max = Math.max(s.health(), Math.max(Math.max(s.attack(), s.defense()), Math.max(s.stamina(), s.speed())));
                                int min = Math.min(s.health(), Math.min(Math.min(s.attack(), s.defense()), Math.min(s.stamina(), s.speed())));
                                if (max - min > 2) {
                                        throw new IllegalStateException(
                                                        "Unbalanced BALANCE stats on " + s.id() + ": " + s);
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

                        atk("dragoon_storm_wing_xtreme", "Dragoon Storm Wing Xtreme", "Beyblade Burst", "Dual Layer",
                                        true,
                                        6, 10, 4, 3, 10, 9, 7, 0x2498FF, 0xE8F4FF,
                                        BeybladeSkill.rush("Storm Launch", 0.36f, 1.55f, 7f),
                                        BeybladeSkill.dragonSpiral("Blue Dragon Tornado", 0.42f, 1.92f, 1, 12f, 28),
                                        BeybladeSkill.flashWhip("Phantom Hurricane", 0.47f, 2.25f, 2, 18f, 35)),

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

                        atk("dragoon_fantom_gravity_variable", "Dragoon Fantom Gravity Variable", "Beyblade Burst Evolution",
                                        "God Layer", true,
                                        7, 11, 4, 4, 10, 10, 9, 0x1888FF, 0xF0FAFF,
                                        BeybladeSkill.dragonSpiral("Fantom Storm", 0.38f, 1.68f, 1, 8f, 25),
                                        BeybladeSkill.rush("Grip Attack", 0.43f, 1.95f, 13f),
                                        BeybladeSkill.dragonSpiral("Fantom Hurricane", 0.48f, 2.35f, 2, 19f, 36)),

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

                        atk("ogre_1_jaggy", "Ogre 1 Jaggy", "Beyblade Burst Turbo",
                                        "Cho-Z Layer", false,
                                        7, 11, 5, 4, 10, 10, 10, 0xE6341C, 0xFFD238,
                                        BeybladeSkill.quake("Ogre Smash", 0.38f, 1.70f, 1, 8f, 25),
                                        BeybladeSkill.saber("Jaggy Rend", 0.43f, 2.02f, 1, 13f, 29),
                                        BeybladeSkill.quake("Oni Crusher", 0.48f, 2.38f, 2, 19f, 36)),

                        atk("tyros_2_press", "Tyros 2 Press", "Beyblade Burst Turbo",
                                        "Cho-Z Layer", false,
                                        8, 11, 5, 4, 10, 10, 11, 0xC82838, 0x48E840,
                                        BeybladeSkill.springBound("T-Rex Chomp", 0.38f, 1.70f, 1, 8f, 25),
                                        BeybladeSkill.saber("Jurassic Charge", 0.43f, 2.05f, 1, 13f, 29),
                                        BeybladeSkill.quake("Apex Rampage", 0.48f, 2.38f, 2, 19f, 36)),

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

                        def("orpheus_armed_defense", "Orpheus Armed Defense", "Beyblade Burst", "Dual Layer", false,
                                        9, 4, 9, 6, 4, 3, 7, 0xF0C234, 0x38A8FF,
                                        BeybladeSkill.chainFortress("Lyre Guard", 1.94f, 7f, 22),
                                        BeybladeSkill.rollerParry("Harmonic Deflect", 2.16f, 18f, 10f, 26),
                                        BeybladeSkill.cycloneWall("Resonant Bastion", 2.38f, 1, 14f, 31)),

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
                                        BeybladeSkill.cycloneWall("Shadow Wing Counter", 2.56f, 2, 15f, 32)),

                        def("typhon_4_defense", "Typhon 4 Defense", "Beyblade Burst Turbo", "Cho-Z Layer",
                                        false,
                                        11, 4, 11, 7, 4, 4, 11, 0x2868D8, 0xFF9824,
                                        BeybladeSkill.chainFortress("Storm Titan Guard", 2.10f, 7f, 22),
                                        BeybladeSkill.suctionAnchor("Typhon Anchor", 2.32f, 11f, 27),
                                        BeybladeSkill.cycloneWall("Tempest Fortress", 2.58f, 2, 15f, 32)),

                        // =====================================================================
                        // STAMINA: Burst Season 1 — Single Layer (5) [HP 7-9 | ATK 3-4 | DEF 3-4 | STA 8-9 | SPD 5-6]
                        // =====================================================================
                        sta("ragnaruk_heavy_survive", "Ragnaruk Heavy Survive", "Beyblade Burst", "Single Layer", false,
                                        8, 4, 3, 9, 5, 3, 5, 0xFF7A18, 0xFFE038,
                                        BeybladeSkill.spinSteal("Ragnaruk Draft", 0.30f, 1.12f, 11f, 22),
                                        BeybladeSkill.spinSteal("Cyclone Siphon", 0.33f, 1.22f, 15f, 26),
                                        BeybladeSkill.spinSteal("Ragnaruk Zone", 0.36f, 1.32f, 19f, 30),
                                        BeybladeSkill.spinStealGuard("Survive Glide", 1.45f, 12f, 22),
                                        BeybladeSkill.spinStealGuard("Stamina Slip", 1.58f, 16f, 26),
                                        BeybladeSkill.spinStealGuard("Headwind Absorb", 1.72f, 20f, 30)),

                        sta("trident_heavy_claw", "Trident Heavy Claw", "Beyblade Burst", "Single Layer", false,
                                        8, 3, 4, 8, 6, 3, 5, 0x18B8CC, 0xF6D23C,
                                        BeybladeSkill.spinSteal("Tide Graze", 0.30f, 1.10f, 10f, 22),
                                        BeybladeSkill.spinSteal("Claw Catch", 0.33f, 1.20f, 14f, 26),
                                        BeybladeSkill.spinSteal("Trident Undertow", 0.35f, 1.30f, 18f, 30),
                                        BeybladeSkill.spinStealGuard("Claw Anchor", 1.45f, 12f, 22),
                                        BeybladeSkill.spinStealGuard("Sea Current", 1.58f, 16f, 26),
                                        BeybladeSkill.spinStealGuard("Tidal Drain", 1.70f, 20f, 30)),

                        sta("horusood_spread_edge", "Horusood Spread Edge", "Beyblade Burst", "Single Layer", false,
                                        8, 4, 3, 8, 6, 3, 4, 0x24C8B4, 0xFFD83C,
                                        BeybladeSkill.spinSteal("Falcon Skim", 0.31f, 1.12f, 10f, 22),
                                        BeybladeSkill.spinSteal("Sand Draft", 0.34f, 1.20f, 14f, 26),
                                        BeybladeSkill.spinSteal("Horus Gale", 0.36f, 1.28f, 18f, 30),
                                        BeybladeSkill.spinStealGuard("Edge Balance", 1.44f, 12f, 22),
                                        BeybladeSkill.spinStealGuard("Solar Updraft", 1.56f, 16f, 26),
                                        BeybladeSkill.spinStealGuard("Wing Siphon", 1.68f, 20f, 30)),

                        sta("yggdrasil_ring_gyro", "Yggdrasil Ring Gyro", "Beyblade Burst", "Single Layer", false,
                                        8, 3, 4, 8, 5, 3, 5, 0x24A848, 0xF4D442,
                                        BeybladeSkill.spinSteal("Root Brush", 0.30f, 1.10f, 11f, 22),
                                        BeybladeSkill.spinSteal("Gyro Slip", 0.33f, 1.18f, 15f, 26),
                                        BeybladeSkill.spinSteal("World Tree Drift", 0.35f, 1.28f, 19f, 30),
                                        BeybladeSkill.spinStealGuard("Gyro Free-Spin", 1.46f, 13f, 22),
                                        BeybladeSkill.spinStealGuard("Canopy Flow", 1.58f, 17f, 26),
                                        BeybladeSkill.spinStealGuard("Sap Siphon", 1.70f, 21f, 30)),

                        sta("chaos_oval_gyro", "Chaos Oval Gyro", "Beyblade Burst", "Single Layer", false,
                                        8, 3, 4, 9, 5, 3, 4, 0xF0C228, 0xD42442,
                                        BeybladeSkill.spinSteal("Chaos Pulse", 0.30f, 1.12f, 11f, 22),
                                        BeybladeSkill.spinSteal("Gyro Drift", 0.33f, 1.20f, 15f, 26),
                                        BeybladeSkill.spinSteal("Entropy Drain", 0.36f, 1.30f, 19f, 30),
                                        BeybladeSkill.spinStealGuard("Chaos Cushion", 1.45f, 13f, 22),
                                        BeybladeSkill.spinStealGuard("Vortex Buffer", 1.58f, 17f, 26),
                                        BeybladeSkill.spinStealGuard("Gyro Siphon", 1.72f, 21f, 30)),

                        // =====================================================================
                        // STAMINA: Burst Season 1 — Dual Layer (6) [HP 8-10 | ATK 3-5 | DEF 3-5 | STA 9-10 | SPD 6-7]
                        // =====================================================================
                        sta("rising_ragnaruk_gravity_revolve", "Rising Ragnaruk Gravity Revolve", "Beyblade Burst", "Dual Layer", false,
                                        9, 4, 4, 10, 6, 3, 7, 0xFF6814, 0xFFE63C,
                                        BeybladeSkill.spinSteal("Rising Draft", 0.31f, 1.15f, 12f, 22),
                                        BeybladeSkill.spinSteal("Ragnaruk Zone", 0.34f, 1.24f, 16f, 26),
                                        BeybladeSkill.spinSteal("Rising Cyclone", 0.37f, 1.34f, 21f, 30),
                                        BeybladeSkill.spinStealGuard("Revolve Saucer", 1.50f, 14f, 22),
                                        BeybladeSkill.spinStealGuard("Stamina Cyclone", 1.64f, 18f, 26),
                                        BeybladeSkill.spinStealGuard("Blazing Updraft", 1.78f, 23f, 30)),

                        sta("holy_horusood_upper_claw", "Holy Horusood Upper Claw", "Beyblade Burst", "Dual Layer", false,
                                        9, 4, 4, 9, 6, 3, 6, 0x1ED0BE, 0xFFE240,
                                        BeybladeSkill.spinSteal("Holy Draft", 0.32f, 1.14f, 12f, 22),
                                        BeybladeSkill.spinSteal("Upper Wing", 0.35f, 1.24f, 16f, 26),
                                        BeybladeSkill.spinSteal("Sun Falcon Dive", 0.38f, 1.32f, 20f, 30),
                                        BeybladeSkill.spinStealGuard("Claw Parry", 1.48f, 13f, 22),
                                        BeybladeSkill.spinStealGuard("Sacred Gale", 1.62f, 17f, 26),
                                        BeybladeSkill.spinStealGuard("Mirage Siphon", 1.75f, 22f, 30)),

                        sta("yaeger_yggdrasil_gravity_yielding", "Yaeger Yggdrasil Gravity Yielding", "Beyblade Burst", "Dual Layer", false,
                                        9, 4, 4, 9, 6, 3, 7, 0x1CA842, 0xF8D844,
                                        BeybladeSkill.spinSteal("Timber Skim", 0.31f, 1.14f, 12f, 22),
                                        BeybladeSkill.spinSteal("Yielding Glide", 0.34f, 1.22f, 16f, 26),
                                        BeybladeSkill.spinSteal("Samurai Draft", 0.37f, 1.32f, 20f, 30),
                                        BeybladeSkill.spinStealGuard("Yielding Flow", 1.50f, 14f, 22),
                                        BeybladeSkill.spinStealGuard("Forest Calm", 1.62f, 18f, 26),
                                        BeybladeSkill.spinStealGuard("Yggdrasil Drain", 1.76f, 22f, 30)),

                        sta("zillion_zeus_infinity_weight", "Zillion Zeus Infinity Weight", "Beyblade Burst", "Dual Layer", false,
                                        10, 4, 4, 10, 6, 4, 8, 0x8C38F8, 0xFFE244,
                                        BeybladeSkill.spinSteal("Sunshine Spark", 0.32f, 1.18f, 13f, 22),
                                        BeybladeSkill.spinSteal("Centrifugal Surge", 0.35f, 1.26f, 17f, 26),
                                        BeybladeSkill.spinSteal("Infinite Orbit", 0.38f, 1.35f, 22f, 30),
                                        BeybladeSkill.spinStealGuard("Metal Ball Shift", 1.52f, 15f, 22),
                                        BeybladeSkill.spinStealGuard("Weight Guard", 1.66f, 19f, 26),
                                        BeybladeSkill.spinStealGuard("Zillion Halo", 1.80f, 24f, 30)),

                        sta("jail_jormungandr_infinity_cycle", "Jail Jormungandr Infinity Cycle", "Beyblade Burst", "Dual Layer", false,
                                        9, 4, 4, 9, 6, 3, 7, 0x52E634, 0x7A2CE0,
                                        BeybladeSkill.spinSteal("Venom Brush", 0.31f, 1.14f, 12f, 22),
                                        BeybladeSkill.spinSteal("Cycle Coil", 0.34f, 1.22f, 16f, 26),
                                        BeybladeSkill.spinSteal("Serpent Bind", 0.37f, 1.32f, 21f, 30),
                                        BeybladeSkill.spinStealGuard("Cycle Wheel", 1.48f, 14f, 22),
                                        BeybladeSkill.spinStealGuard("Shadow Coil", 1.62f, 18f, 26),
                                        BeybladeSkill.spinStealGuard("Abyssal Siphon", 1.76f, 22f, 30)),

                        sta("psychic_phantom_polish_defense", "Psychic Phantom Polish Defense", "Beyblade Burst", "Dual Layer", false,
                                        9, 4, 5, 9, 6, 3, 6, 0x9E3CF8, 0x38E2FF,
                                        BeybladeSkill.spinSteal("Phantom Touch", 0.31f, 1.12f, 12f, 22),
                                        BeybladeSkill.spinSteal("Spectral Drift", 0.34f, 1.22f, 16f, 26),
                                        BeybladeSkill.spinSteal("Poltergeist Drain", 0.37f, 1.30f, 20f, 30),
                                        BeybladeSkill.spinStealGuard("Polish Deflect", 1.50f, 14f, 22),
                                        BeybladeSkill.spinStealGuard("Astral Slip", 1.64f, 18f, 26),
                                        BeybladeSkill.spinStealGuard("Phantom Absorb", 1.76f, 22f, 30)),

                        // =====================================================================
                        // STAMINA: Beyblade Burst Evolution — God Layer (6) [HP 9-11 | ATK 4-5 | DEF 4-5 | STA 10-11 | SPD 6-7]
                        // =====================================================================
                        sta("blaze_ragnaruk_4cross_flugel", "Blaze Ragnaruk 4Cross Flugel", "Beyblade Burst Evolution", "God Layer", false,
                                        10, 4, 4, 11, 7, 4, 8, 0xFF6010, 0xFFEA38,
                                        BeybladeSkill.spinSteal("Flugel Draft", 0.33f, 1.18f, 14f, 22),
                                        BeybladeSkill.spinSteal("Blaze Cyclone", 0.36f, 1.28f, 18f, 26),
                                        BeybladeSkill.spinSteal("Tornado Ragnaruk", 0.39f, 1.36f, 23f, 30),
                                        BeybladeSkill.spinStealGuard("Stamina Wing Open", 1.54f, 16f, 22),
                                        BeybladeSkill.spinStealGuard("Flugel Updraft", 1.68f, 20f, 26),
                                        BeybladeSkill.spinStealGuard("Solar Cyclone", 1.82f, 25f, 30)),

                        sta("drain_fafnir_8_nothing", "Drain Fafnir 8 Nothing", "Beyblade Burst Evolution", "God Layer", true,
                                        11, 4, 5, 11, 7, 4, 9, 0x1E68FF, 0xFFE228,
                                        BeybladeSkill.spinSteal("Drain Spin", 0.33f, 1.15f, 17f, 21),
                                        BeybladeSkill.spinSteal("Nothing Break", 0.36f, 1.26f, 22f, 25),
                                        BeybladeSkill.spinSteal("Drain Spiral", 0.39f, 1.36f, 28f, 29),
                                        BeybladeSkill.spinStealGuard("Rubber Absorb", 1.56f, 19f, 21),
                                        BeybladeSkill.spinStealGuard("Nothing Bounce", 1.72f, 24f, 25),
                                        BeybladeSkill.spinStealGuard("Ultimate Drain", 1.86f, 30f, 29)),

                        sta("maximum_garuda_8flow_flugel", "Maximum Garuda 8Flow Flugel", "Beyblade Burst Evolution", "God Layer", false,
                                        11, 4, 5, 11, 6, 3, 9, 0xE62834, 0xFFD838,
                                        BeybladeSkill.spinSteal("Garuda Wing", 0.32f, 1.16f, 15f, 22),
                                        BeybladeSkill.spinSteal("Maximum Draft", 0.35f, 1.25f, 19f, 26),
                                        BeybladeSkill.spinSteal("Sky Emperor Drain", 0.38f, 1.34f, 24f, 30),
                                        BeybladeSkill.spinStealGuard("Giant Disc Wall", 1.56f, 17f, 22),
                                        BeybladeSkill.spinStealGuard("Flow Glide", 1.70f, 21f, 26),
                                        BeybladeSkill.spinStealGuard("Maximum Orbit", 1.84f, 26f, 30)),

                        sta("galaxy_zeus_4meteor_planet", "Galaxy Zeus 4Meteor Planet", "Beyblade Burst Evolution", "God Layer", false,
                                        10, 5, 4, 11, 7, 4, 9, 0x7A2CF8, 0xFFD838,
                                        BeybladeSkill.spinSteal("Meteor Skim", 0.33f, 1.18f, 14f, 22),
                                        BeybladeSkill.spinSteal("Galaxy Orbit", 0.36f, 1.28f, 19f, 26),
                                        BeybladeSkill.spinSteal("Supernova Drain", 0.39f, 1.36f, 24f, 30),
                                        BeybladeSkill.spinStealGuard("Planet Rollers", 1.54f, 16f, 22),
                                        BeybladeSkill.spinStealGuard("Quad Ball Shift", 1.68f, 21f, 26),
                                        BeybladeSkill.spinStealGuard("Cosmic Equalize", 1.82f, 26f, 30)),

                        sta("deep_chaos_4flow_bearing", "Deep Chaos 4Flow Bearing", "Beyblade Burst Evolution", "God Layer", false,
                                        10, 4, 5, 11, 7, 3, 8, 0x8E2CE0, 0xFFD438,
                                        BeybladeSkill.spinSteal("Deep Siphon", 0.32f, 1.15f, 15f, 22),
                                        BeybladeSkill.spinSteal("Bearing Glide", 0.35f, 1.24f, 19f, 26),
                                        BeybladeSkill.spinSteal("Chaos Eclipse", 0.38f, 1.34f, 25f, 30),
                                        BeybladeSkill.spinStealGuard("Spring Cushion", 1.55f, 17f, 22),
                                        BeybladeSkill.spinStealGuard("Bearing Free-Spin", 1.70f, 22f, 26),
                                        BeybladeSkill.spinStealGuard("Deep Zero Drain", 1.84f, 27f, 30)),

                        sta("screw_trident_8bump_wedge", "Screw Trident 8Bump Wedge", "Beyblade Burst Evolution", "God Layer", false,
                                        10, 4, 5, 10, 7, 4, 8, 0x16B8E0, 0xFFE038,
                                        BeybladeSkill.spinSteal("Screw Spiral", 0.33f, 1.18f, 14f, 22),
                                        BeybladeSkill.spinSteal("Bound Siphon", 0.36f, 1.26f, 18f, 26),
                                        BeybladeSkill.spinSteal("Poseidon Draft", 0.39f, 1.35f, 23f, 30),
                                        BeybladeSkill.spinStealGuard("Rubber Bound", 1.54f, 16f, 22),
                                        BeybladeSkill.spinStealGuard("Wedge Pivot", 1.68f, 20f, 26),
                                        BeybladeSkill.spinStealGuard("Abyssal Whirl", 1.82f, 25f, 30)),

                        // =====================================================================
                        // STAMINA: Beyblade Burst Turbo — Cho-Z Layer (7) [HP 10-12 | ATK 4-5 | DEF 4-5 | STA 11-12 | SPD 7-8]
                        // =====================================================================
                        sta("crash_ragnaruk_11reach_wedge", "Crash Ragnaruk 11Reach Wedge", "Beyblade Burst Turbo", "Cho-Z Layer", false,
                                        11, 5, 4, 11, 7, 4, 10, 0xFF5A14, 0xFFE838,
                                        BeybladeSkill.spinSteal("Crash Draft", 0.34f, 1.20f, 16f, 22),
                                        BeybladeSkill.spinSteal("Wing Cyclone", 0.37f, 1.28f, 21f, 26),
                                        BeybladeSkill.spinSteal("Crash Tornado", 0.40f, 1.38f, 26f, 30),
                                        BeybladeSkill.spinStealGuard("Metal Wing Glide", 1.58f, 18f, 22),
                                        BeybladeSkill.spinStealGuard("Reach Stabilize", 1.72f, 23f, 26),
                                        BeybladeSkill.spinStealGuard("Ragnaruk Tempest", 1.86f, 28f, 30)),

                        sta("archer_hercules_13_eternal", "Archer Hercules 13 Eternal", "Beyblade Burst Turbo", "Cho-Z Layer", false,
                                        12, 4, 5, 12, 7, 4, 11, 0x2084F8, 0xFFD832,
                                        BeybladeSkill.spinSteal("Archer Draw", 0.34f, 1.18f, 16f, 22),
                                        BeybladeSkill.spinSteal("Bow Wing Sweep", 0.37f, 1.28f, 21f, 26),
                                        BeybladeSkill.spinSteal("Hercules Shot", 0.40f, 1.38f, 27f, 30),
                                        BeybladeSkill.spinStealGuard("Eternal Glide", 1.60f, 19f, 22),
                                        BeybladeSkill.spinStealGuard("Expanding Wings", 1.74f, 24f, 26),
                                        BeybladeSkill.spinStealGuard("Olympian Endurance", 1.90f, 29f, 30)),

                        sta("geist_fafnir_8dash_absorb", "Geist Fafnir 8' Absorb", "Beyblade Burst Turbo", "Cho-Z Layer", true,
                                        12, 5, 5, 12, 8, 5, 12, 0x1874FF, 0xFFE828,
                                        BeybladeSkill.spinSteal("Geist Claw", 0.35f, 1.18f, 19f, 21),
                                        BeybladeSkill.spinSteal("Absorb Break", 0.38f, 1.28f, 25f, 25),
                                        BeybladeSkill.spinSteal("Geist Drain", 0.41f, 1.38f, 32f, 29),
                                        BeybladeSkill.spinStealGuard("Absorb Siphon", 1.62f, 22f, 21),
                                        BeybladeSkill.spinStealGuard("Rubber Fang Guard", 1.76f, 27f, 25),
                                        BeybladeSkill.spinStealGuard("Ultimate Geist Drain", 1.92f, 34f, 29)),

                        sta("air_knight_12expand_eternal", "Air Knight 12Expand Eternal", "Beyblade Burst Turbo", "Cho-Z Layer", false,
                                        11, 4, 5, 12, 8, 4, 11, 0x24D87C, 0xF0FAFF,
                                        BeybladeSkill.spinSteal("Wind Slash", 0.35f, 1.18f, 16f, 22),
                                        BeybladeSkill.spinSteal("Sky Glider", 0.38f, 1.26f, 21f, 26),
                                        BeybladeSkill.spinSteal("Air Cyclone", 0.41f, 1.36f, 27f, 30),
                                        BeybladeSkill.spinStealGuard("Air Frame Cushion", 1.60f, 19f, 22),
                                        BeybladeSkill.spinStealGuard("Expand Balance", 1.74f, 24f, 26),
                                        BeybladeSkill.spinStealGuard("Infinite Tailwind", 1.88f, 29f, 30)),

                        sta("wolborg_8_bearing", "Wolborg 8 Bearing", "Beyblade Burst Turbo", "Cho-Z Layer", false,
                                        11, 4, 5, 12, 7, 4, 10, 0x5CC8FF, 0xE8F6FF,
                                        BeybladeSkill.spinSteal("Frost Fang", 0.34f, 1.18f, 16f, 22),
                                        BeybladeSkill.spinSteal("Novae Rog", 0.37f, 1.26f, 21f, 26),
                                        BeybladeSkill.spinSteal("Blizzard Bearing", 0.40f, 1.36f, 27f, 30),
                                        BeybladeSkill.spinStealGuard("Zero Friction", 1.58f, 19f, 22),
                                        BeybladeSkill.spinStealGuard("Arctic Drift", 1.74f, 24f, 26),
                                        BeybladeSkill.spinStealGuard("Eternal Winter", 1.88f, 29f, 30)),

                        sta("cyclops_5_flugel", "Cyclops 5 Flugel", "Beyblade Burst Turbo", "Cho-Z Layer", false,
                                        11, 5, 4, 11, 7, 4, 10, 0xCC3428, 0xF0A838,
                                        BeybladeSkill.spinSteal("Titan Draft", 0.34f, 1.18f, 15f, 22),
                                        BeybladeSkill.spinSteal("Gaze Siphon", 0.37f, 1.28f, 20f, 26),
                                        BeybladeSkill.spinSteal("Cyclops Vortex", 0.40f, 1.36f, 25f, 30),
                                        BeybladeSkill.spinStealGuard("Flugel Glide", 1.56f, 18f, 22),
                                        BeybladeSkill.spinStealGuard("Bronze Orbit", 1.70f, 22f, 26),
                                        BeybladeSkill.spinStealGuard("Monolith Spin", 1.84f, 27f, 30)),

                        sta("hyrus_6_survive", "Hyrus 6 Survive", "Beyblade Burst Turbo", "Cho-Z Layer", false,
                                        11, 4, 5, 11, 7, 4, 10, 0x38E264, 0x9C34E8,
                                        BeybladeSkill.spinSteal("Hydra Brush", 0.34f, 1.18f, 15f, 22),
                                        BeybladeSkill.spinSteal("Venom Draft", 0.37f, 1.26f, 20f, 26),
                                        BeybladeSkill.spinSteal("Multi-Head Siphon", 0.40f, 1.36f, 25f, 30),
                                        BeybladeSkill.spinStealGuard("Survive Coil", 1.56f, 18f, 22),
                                        BeybladeSkill.spinStealGuard("Regenerate Spin", 1.70f, 22f, 26),
                                        BeybladeSkill.spinStealGuard("Hydra Endurance", 1.84f, 27f, 30)),

                        // =====================================================================
                        // BALANCE: Burst Season 1 — Single Layer (3) [All 5 stats balanced 5-7]
                        // =====================================================================
                        bal("spriggan_spread_fusion", "Spriggan Spread Fusion", "Beyblade Burst", "Single Layer", false,
                                        6, 6, 6, 6, 6, 5, 5, 0xE62838, 0xFFD438,
                                        BeybladeSkill.rush("Counter Launch", 0.33f, 1.45f, 7f),
                                        BeybladeSkill.flashWhip("Upper Launch", 0.37f, 1.70f, 1, 10f, 26),
                                        BeybladeSkill.saber("Counter Break", 0.41f, 1.95f, 1, 14f, 31),
                                        BeybladeSkill.chainFortress("Fusion Guard", 1.55f, 7f, 22),
                                        BeybladeSkill.rollerParry("Spread Deflect", 1.68f, 10f, 10f, 26),
                                        BeybladeSkill.spinStealGuard("Balanced Counter", 1.80f, 12f, 30)),

                        bal("neptune_armed_zephyr", "Neptune Armed Zephyr", "Beyblade Burst", "Single Layer", false,
                                        6, 6, 6, 6, 6, 5, 5, 0x18A4E8, 0xFFE048,
                                        BeybladeSkill.rush("Tidal Rush", 0.33f, 1.42f, 7f),
                                        BeybladeSkill.scythe("Wave Slash", 0.36f, 1.66f, 1, 10f, 26),
                                        BeybladeSkill.flashWhip("Oceanic Surge", 0.40f, 1.90f, 1, 14f, 31),
                                        BeybladeSkill.cycloneWall("Armed Tide", 1.56f, 0, 7f, 22),
                                        BeybladeSkill.rollerParry("Zephyr Drift", 1.68f, 10f, 10f, 26),
                                        BeybladeSkill.suctionAnchor("Sea Anchor", 1.80f, 12f, 30)),

                        bal("dranzer_spiral_spread_trans", "Dranzer Spiral Spread Trans", "Beyblade Burst", "Single Layer", false,
                                        6, 7, 5, 6, 6, 5, 5, 0xD82430, 0x2868F0,
                                        BeybladeSkill.rush("Flame Rush", 0.34f, 1.46f, 7f),
                                        BeybladeSkill.flashWhip("Spiral Fire", 0.38f, 1.72f, 1, 10f, 26),
                                        BeybladeSkill.meteor("Flame Saber", 0.42f, 1.96f, 1, 14f, 31),
                                        BeybladeSkill.rollerParry("Trans Shift", 1.55f, 10f, 7f, 22),
                                        BeybladeSkill.cycloneWall("Phoenix Wing", 1.68f, 0, 10f, 26),
                                        BeybladeSkill.spinStealGuard("Blazing Balance", 1.82f, 12f, 30)),

                        // =====================================================================
                        // BALANCE: Burst Season 1 — Dual Layer (5) [All 5 stats balanced 6-8]
                        // =====================================================================
                        bal("storm_spriggan_knuckle_unite", "Storm Spriggan Knuckle Unite", "Beyblade Burst", "Dual Layer", false,
                                        7, 7, 6, 6, 7, 6, 7, 0xEE2234, 0xFFD840,
                                        BeybladeSkill.rush("Upper Launch", 0.35f, 1.52f, 7f),
                                        BeybladeSkill.flashWhip("Counter Break", 0.39f, 1.78f, 1, 11f, 26),
                                        BeybladeSkill.saber("True Counter Break", 0.43f, 2.04f, 1, 15f, 32),
                                        BeybladeSkill.chainFortress("Unite Guard", 1.62f, 8f, 22),
                                        BeybladeSkill.rollerParry("Knuckle Deflect", 1.76f, 12f, 11f, 26),
                                        BeybladeSkill.suctionAnchor("Crimson Counter", 1.90f, 14f, 30)),

                        bal("nova_neptune_vertical_trans", "Nova Neptune Vertical Trans", "Beyblade Burst", "Dual Layer", false,
                                        7, 6, 7, 7, 6, 5, 7, 0x16B4F0, 0xFFE44C,
                                        BeybladeSkill.rush("Nova Current", 0.34f, 1.48f, 7f),
                                        BeybladeSkill.scythe("Riptide Cut", 0.38f, 1.74f, 1, 10f, 26),
                                        BeybladeSkill.meteor("Tsunami Strike", 0.41f, 1.98f, 1, 15f, 31),
                                        BeybladeSkill.cycloneWall("Vertical Wave", 1.62f, 0, 8f, 22),
                                        BeybladeSkill.rollerParry("Trans Orbit", 1.75f, 12f, 11f, 26),
                                        BeybladeSkill.spinStealGuard("Abyssal Balance", 1.88f, 14f, 30)),

                        bal("gigant_gaia_quarter_fusion", "Gigant Gaia Quarter Fusion", "Beyblade Burst", "Dual Layer", false,
                                        7, 7, 7, 6, 6, 5, 7, 0x28B848, 0xF4C830,
                                        BeybladeSkill.quake("Terra Smash", 0.34f, 1.52f, 0, 7f, 23),
                                        BeybladeSkill.saber("Gaia Cleave", 0.38f, 1.78f, 1, 11f, 27),
                                        BeybladeSkill.quake("Titan Tectonic", 0.42f, 2.02f, 1, 15f, 32),
                                        BeybladeSkill.chainFortress("Quarter Weight", 1.64f, 8f, 22),
                                        BeybladeSkill.suctionAnchor("Earth Anchor", 1.78f, 11f, 26),
                                        BeybladeSkill.bahamutLock("Gigant Bastion", 1.90f, 1, 14f, 31)),

                        bal("inferno_ifrit_magnum_liner", "Inferno Ifrit Magnum Liner", "Beyblade Burst", "Dual Layer", false,
                                        7, 7, 6, 6, 7, 6, 7, 0xF45814, 0xFFE034,
                                        BeybladeSkill.rush("Ember Liner", 0.35f, 1.50f, 7f),
                                        BeybladeSkill.flashWhip("Inferno Flare", 0.39f, 1.76f, 1, 11f, 26),
                                        BeybladeSkill.meteor("Magnum Blaze", 0.43f, 2.02f, 1, 15f, 32),
                                        BeybladeSkill.cycloneWall("Heat Shield", 1.60f, 0, 8f, 22),
                                        BeybladeSkill.rollerParry("Liner Glide", 1.74f, 12f, 11f, 26),
                                        BeybladeSkill.spinStealGuard("Volcanic Cycle", 1.88f, 14f, 30)),

                        bal("driger_slash_heavy_fusion", "Driger Slash Heavy Fusion", "Beyblade Burst", "Dual Layer", false,
                                        7, 7, 6, 6, 7, 6, 7, 0xE8EEF8, 0x3298FF,
                                        BeybladeSkill.scythe("Tiger Claw", 0.35f, 1.50f, 0, 7f, 23),
                                        BeybladeSkill.flashWhip("Vulcan Claw", 0.39f, 1.76f, 1, 11f, 26),
                                        BeybladeSkill.saber("White Tiger Slash", 0.43f, 2.02f, 1, 15f, 32),
                                        BeybladeSkill.rollerParry("Fusion Agility", 1.60f, 12f, 8f, 22),
                                        BeybladeSkill.chainFortress("Heavy Stance", 1.74f, 11f, 26),
                                        BeybladeSkill.suctionAnchor("Predator Lock", 1.88f, 14f, 30)),

                        // =====================================================================
                        // BALANCE: Beyblade Burst Evolution — God Layer (4) [Balanced 7-9]
                        // =====================================================================
                        bal("alter_chronos_6meteor_trans", "Alter Chronos 6Meteor Trans", "Beyblade Burst Evolution", "God Layer", false,
                                        7, 8, 7, 7, 8, 6, 8, 0xD82850, 0xF8D034,
                                        BeybladeSkill.rush("Acrobat Strike", 0.36f, 1.56f, 7f),
                                        BeybladeSkill.meteor("Chronos Shift", 0.40f, 1.84f, 1, 11f, 26),
                                        BeybladeSkill.flashWhip("Tightrope Dive", 0.44f, 2.10f, 1, 16f, 32),
                                        BeybladeSkill.rollerParry("Time Shift", 1.66f, 14f, 8f, 22),
                                        BeybladeSkill.spinStealGuard("Stamina Balance", 1.80f, 18f, 26),
                                        BeybladeSkill.suctionAnchor("Chrono Lock", 1.94f, 14f, 30)),

                        bal("legend_spriggan_7_merge", "Legend Spriggan 7 Merge", "Beyblade Burst Evolution", "God Layer", false,
                                        8, 8, 7, 7, 7, 7, 9, 0xE61C2C, 0xFFD430,
                                        BeybladeSkill.saber("Axe Launch", 0.37f, 1.60f, 1, 8f, 23),
                                        BeybladeSkill.flashWhip("Upper Counter", 0.41f, 1.88f, 1, 12f, 27),
                                        BeybladeSkill.saber("Legend Counter Break", 0.45f, 2.16f, 2, 16f, 33),
                                        BeybladeSkill.chainFortress("Merge Grip", 1.70f, 8f, 22),
                                        BeybladeSkill.spinStealGuard("Dual-Spin Siphon", 1.84f, 20f, 26),
                                        BeybladeSkill.bahamutLock("Red Eye Guard", 1.98f, 1, 14f, 31)),

                        bal("spriggan_requiem_0_zeta", "Spriggan Requiem 0 Zeta", "Beyblade Burst Evolution", "God Layer", false,
                                        8, 8, 8, 7, 7, 7, 10, 0xCC1828, 0xFFE038,
                                        BeybladeSkill.flashWhip("Requiem Whip", 0.38f, 1.65f, 1, 8f, 23),
                                        BeybladeSkill.saber("Requiem Slash", 0.42f, 1.95f, 1, 12f, 27),
                                        BeybladeSkill.dragonSpiral("Requiem Spin", 0.46f, 2.24f, 2, 17f, 33),
                                        BeybladeSkill.spinStealGuard("Rubber Spin Steal", 1.76f, 22f, 22),
                                        BeybladeSkill.rollerParry("Zeta Tri-Guard", 1.90f, 16f, 11f, 26),
                                        BeybladeSkill.bahamutLock("Absolute Requiem", 2.06f, 1, 15f, 31)),

                        bal("dranzer_flame_yell_zeta", "Dranzer Flame Yell Zeta", "Beyblade Burst Evolution", "God Layer", false,
                                        8, 8, 7, 7, 7, 6, 8, 0xE02028, 0x3894FF,
                                        BeybladeSkill.flashWhip("Spiral Flame", 0.37f, 1.58f, 1, 8f, 23),
                                        BeybladeSkill.meteor("Blazing Gig", 0.41f, 1.86f, 1, 12f, 27),
                                        BeybladeSkill.saber("Volcano Emission", 0.45f, 2.14f, 2, 16f, 32),
                                        BeybladeSkill.cycloneWall("Flame Wing", 1.68f, 0, 8f, 22),
                                        BeybladeSkill.rollerParry("Zeta Adaptation", 1.82f, 15f, 11f, 26),
                                        BeybladeSkill.spinStealGuard("Phoenix Renewal", 1.96f, 18f, 30)),

                        // =====================================================================
                        // BALANCE: Beyblade Burst Turbo — Cho-Z Layer (6) [Balanced 7-9]
                        // =====================================================================
                        bal("z_achilles_11_xtend", "Z Achilles 11 Xtend", "Beyblade Burst Turbo", "Cho-Z Layer", false,
                                        8, 9, 8, 7, 8, 7, 10, 0xE81C2E, 0x2674F4,
                                        BeybladeSkill.saber("Z Dive", 0.38f, 1.64f, 1, 8f, 23),
                                        BeybladeSkill.flashWhip("Z Slash", 0.42f, 1.94f, 1, 12f, 27),
                                        BeybladeSkill.saber("Z Breaker", 0.46f, 2.24f, 2, 17f, 33),
                                        BeybladeSkill.chainFortress("Achilles Shield", 1.74f, 8f, 22),
                                        BeybladeSkill.cycloneWall("Xtend Guard", 1.88f, 1, 11f, 26),
                                        BeybladeSkill.bahamutLock("Heroic Counter", 2.04f, 1, 15f, 31)),

                        bal("hell_salamander_12_operate", "Hell Salamander 12 Operate", "Beyblade Burst Turbo", "Cho-Z Layer", true,
                                        8, 8, 9, 8, 7, 7, 11, 0x8E1858, 0xFF3850,
                                        BeybladeSkill.scythe("Crimson Slash", 0.37f, 1.62f, 1, 8f, 23),
                                        BeybladeSkill.dragonSpiral("Hell Fire", 0.41f, 1.90f, 1, 12f, 27),
                                        BeybladeSkill.scythe("Suoh Barrage", 0.45f, 2.20f, 2, 16f, 33),
                                        BeybladeSkill.cycloneWall("Ten-Blade Wall", 1.78f, 1, 8f, 22),
                                        BeybladeSkill.rollerParry("Operate Shift", 1.92f, 16f, 11f, 26),
                                        BeybladeSkill.armorBurst("Cruel Guard", 2.08f, 1, 15f, 31)),

                        bal("dead_hades_11turn_zephyr_dash", "Dead Hades 11Turn Zephyr'", "Beyblade Burst Turbo", "Cho-Z Layer", false,
                                        9, 9, 8, 7, 8, 7, 12, 0x2A2238, 0xD82478,
                                        BeybladeSkill.quake("Dead Stinger", 0.38f, 1.66f, 1, 8f, 23),
                                        BeybladeSkill.saber("Underworld Slash", 0.42f, 1.96f, 1, 12f, 27),
                                        BeybladeSkill.meteor("Dead Gravity", 0.46f, 2.26f, 2, 17f, 33),
                                        BeybladeSkill.chainFortress("Six-Blade Hex", 1.76f, 8f, 22),
                                        BeybladeSkill.suctionAnchor("Gravity Well", 1.90f, 11f, 26),
                                        BeybladeSkill.armorBurst("Hades Shockwave", 2.08f, 1, 15f, 31)),

                        bal("cho_z_spriggan_0wall_zeta_dash", "Cho-Z Spriggan 0Wall Zeta'", "Beyblade Burst Turbo", "Cho-Z Layer", false,
                                        9, 8, 8, 8, 8, 8, 12, 0xEE1828, 0xFFE438,
                                        BeybladeSkill.flashWhip("Cho-Z Whip", 0.39f, 1.68f, 1, 8f, 22),
                                        BeybladeSkill.saber("Cho-Z Counter Break", 0.43f, 2.00f, 1, 12f, 26),
                                        BeybladeSkill.reboot("Turbo Spriggan Slash", 0.47f, 2.30f, 18f, 32),
                                        BeybladeSkill.spinStealGuard("Wall Spin Steal", 1.80f, 24f, 22),
                                        BeybladeSkill.rollerParry("Zeta' Tri-Parry", 1.96f, 18f, 11f, 26),
                                        BeybladeSkill.bahamutLock("Cho-Z Burst Stopper", 2.14f, 1, 15f, 31)),

                        bal("cho_z_achilles_00_dimension", "Cho-Z Achilles 00 Dimension", "Beyblade Burst Turbo", "Cho-Z Layer", false,
                                        9, 9, 8, 7, 8, 8, 12, 0xF01C30, 0x2478FF,
                                        BeybladeSkill.saber("Cho-Z Sword", 0.39f, 1.68f, 1, 8f, 22),
                                        BeybladeSkill.flashWhip("Cho-Z Shield Breaker", 0.43f, 2.00f, 1, 12f, 26),
                                        BeybladeSkill.reboot("Cho-Z Breaker", 0.47f, 2.32f, 18f, 32),
                                        BeybladeSkill.chainFortress("Cho-Z Shield", 1.80f, 8f, 22),
                                        BeybladeSkill.rollerParry("Dimension Shift", 1.94f, 16f, 11f, 26),
                                        BeybladeSkill.bahamutLock("Resonance Awakening", 2.14f, 1, 15f, 31)),

                        bal("driger_fang_0_xtend", "Driger Fang 0 Xtend", "Beyblade Burst Turbo", "Cho-Z Layer", false,
                                        8, 8, 8, 8, 8, 7, 10, 0xEEF4FC, 0x24A8FF,
                                        BeybladeSkill.scythe("Fang Slash", 0.38f, 1.62f, 1, 8f, 23),
                                        BeybladeSkill.flashWhip("Metal Tiger Claw", 0.42f, 1.92f, 1, 12f, 27),
                                        BeybladeSkill.saber("Ultimate Vulcan Fang", 0.46f, 2.22f, 2, 16f, 32),
                                        BeybladeSkill.rollerParry("Xtend Guard", 1.74f, 16f, 8f, 22),
                                        BeybladeSkill.cycloneWall("White Tiger Wall", 1.88f, 1, 11f, 26),
                                        BeybladeSkill.spinStealGuard("Balanced Predator", 2.02f, 20f, 30)));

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
