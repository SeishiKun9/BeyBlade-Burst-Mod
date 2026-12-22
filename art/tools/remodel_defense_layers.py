"""Ultra-accurate anime 3D sculpted Energy Layers for all 24 Defense-Type Beyblades (ZERO flat pancakes!)."""

from __future__ import annotations

import math
from typing import Any, Callable


def _ring(
    layer: list[dict[str, Any]],
    cube: Callable[..., dict[str, Any]],
    prefix: str,
    n: int,
    r_in: float,
    r_out: float,
    y0: float,
    y1: float,
    tile: str,
    rot_off: float = 0.0,
    tilt_x: float = 0.0,
    w_scale: float = 1.0,
) -> None:
    step = 360.0 / n
    r_mid = 0.5 * (r_in + r_out)
    sw = max(0.35, r_mid * math.tan(math.radians(step / 2.0)) * w_scale)
    for i in range(n):
        ang = i * step + rot_off
        layer.append(cube(f"{prefix}_{i}", (-sw, y0, r_in), (sw, y1, r_out), tile, rot=(tilt_x, ang, 0.0), origin=(0.0, 0.5 * (y0 + y1), 0.0)))


def _core_and_crest(spec: dict[str, Any], cube: Callable[..., dict[str, Any]]) -> tuple[list[dict[str, Any]], list[dict[str, Any]], float, float, float]:
    sys_kind = spec["system"]
    thick = sys_kind in ("dual_layer", "god_layer", "cho_z")
    y_bot = 3.16
    y_mid = 4.02 if thick else 4.46
    y_top = 4.94 if thick else 4.62

    layer: list[dict[str, Any]] = [
        cube("core_a", (-2.05, y_bot, -2.05), (2.05, y_mid, 2.05), "inner_core", origin=(0, 3.8, 0)),
        cube("core_b", (-2.05, y_bot + 0.04, -2.05), (2.05, y_mid - 0.04, 2.05), "inner_core", rot=(0, 45, 0), origin=(0, 3.8, 0)),
    ]
    if sys_kind in ("god_layer", "cho_z"):
        chip_tile = "layer_metal" if sys_kind == "cho_z" else "layer_edge"
        _ring(layer, cube, "chip_ring", 8, 1.88, 2.38, y_mid - 0.14, y_top + 0.08, chip_tile)

    y_emb = y_top + 0.14
    bezel = "layer_metal" if sys_kind == "cho_z" else "layer_edge"
    emblem: list[dict[str, Any]] = [
        cube("emb_bez_a", (-1.92, y_emb - 0.34, -1.92), (1.92, y_emb + 0.12, 1.92), bezel, origin=(0, 4.9, 0)),
        cube("emb_bez_b", (-1.92, y_emb - 0.31, -1.92), (1.92, y_emb + 0.09, 1.92), bezel, rot=(0, 45, 0), origin=(0, 4.9, 0)),
        cube("emb_plate", (-1.66, y_emb - 0.06, -1.66), (1.66, y_emb + 0.28, 1.66), "inner_core", origin=(0, 4.9, 0), top_tile="emblem"),
    ]
    for sgn in (-1, 1):
        emblem.append(cube(f"emb_pin_{sgn}", (sgn * 1.72 if sgn > 0 else -2.18, y_emb - 0.12, -0.45), (2.18 if sgn > 0 else -1.72, y_emb + 0.18, 0.45), "eye_gem", origin=(0, 4.9, 0)))

    return layer, emblem, y_bot, y_mid, y_top


def build_anime_defense_layer_cubes(spec: dict[str, Any], cube: Callable[..., dict[str, Any]]) -> tuple[list[dict[str, Any]], list[dict[str, Any]]]:
    """Sculpt all 24 Defense-Type Energy Layers with hollow rings, sculpted heads, rollers, chains & detachable armor."""
    key = spec["id"]
    layer, emblem, y_bot, y_mid, y_top = _core_and_crest(spec, cube)

    # === 1. KERBEUS LINE: 3 Sculpted Cerberus Dog Heads Linked by Curved Iron Chains + Open Cutouts! ===
    if key in ("kerbeus_central_defense", "kaiser_kerbeus_limited_press", "guardian_kerbeus_heavy_revolve", "hazard_kerbeus_7_atomic"):
        is_single = key == "kerbeus_central_defense"
        is_guard = key == "guardian_kerbeus_heavy_revolve"
        is_hazard = key == "hazard_kerbeus_7_atomic"
        y0 = 3.24 if is_single else 3.88
        y1 = 4.54 if is_single else 4.90

        # Hollow emerald shield ring connecting the 3 dog heads (visible air cutouts around core!)
        _ring(layer, cube, "kb_rim", 12, 3.65, 4.78, y_bot, y_mid + 0.10, "layer_primary")
        for i in range(3):
            ang = i * 120
            # Spoke bridge from core to each Cerberus head
            layer.append(cube(f"kb_spk_{i}", (-1.35, y_bot + 0.06, 1.85), (1.35, y_mid + 0.06, 3.85), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            # Sculpted 3D Cerberus Dog Snout + Armored Brow + Twin Pointed Ears + Glowing Eyes!
            head_t = "layer_metal" if is_hazard else "layer_accent"
            layer.append(cube(f"kb_snout_{i}", (-1.55, y0, 3.15), (1.55, y1, 5.75), head_t, rot=(-6, ang, 0), origin=(0, 4.3, 0)))
            layer.append(cube(f"kb_jaw_{i}", (-1.15, y0 - 0.14, 4.85), (1.15, y1 - 0.22, 6.18), "layer_edge", rot=(0, ang, 0), origin=(0, 4.2, 0)))
            for sgn in (-1, 1):
                layer.append(cube(f"kb_ear_{i}_{sgn}", (sgn * 0.95 if sgn > 0 else -1.85, y1 - 0.08, 2.95), (1.85 if sgn > 0 else -0.95, y1 + 0.42, 4.45), "layer_primary", rot=(14, ang - sgn * 8, 0), origin=(0, 4.6, 0)))
                layer.append(cube(f"kb_eye_{i}_{sgn}", (sgn * 0.45 if sgn > 0 else -1.05, y1 - 0.02, 4.15), (1.05 if sgn > 0 else -0.45, y1 + 0.22, 4.78), "eye_gem", rot=(0, ang, 0), origin=(0, 4.6, 0)))
            # Curved golden IRON CHAIN segments linking the 3 Cerberus heads at +60 deg!
            layer.append(cube(f"kb_ch1_{i}", (-2.15, y0 + 0.10, 4.15), (2.15, y1 + 0.06, 5.42), "chain_metal", rot=(0, ang + 60, 0), origin=(0, 4.3, 0)))
            if is_guard or is_hazard:
                # Iconic Guardian orange rubber shock bumpers / Hazard bright yellow-green spring chains!
                bump_t = "roller_neon" if is_hazard else "eye_gem"
                layer.append(cube(f"kb_bmp_{i}", (-1.55, y0 + 0.04, 5.05), (1.55, y1 + 0.12, 6.42), bump_t, rot=(0, ang + 60, 0), origin=(0, 4.3, 0)))

    # === 2. WYVERN LINE: Hollow Aerodynamic Dragon Shield + Tornado Wyvern's FLOATING Free-Spin Outer Ring! ===
    elif key in ("wyvern_armed_massive", "wild_wyvern_vertical_orbit", "tornado_wyvern_4glaive_atomic"):
        is_tornado = key == "tornado_wyvern_4glaive_atomic"
        is_single = key == "wyvern_armed_massive"
        y0 = 3.24 if is_single else 3.88
        y1 = 4.52 if is_single else 4.88
        # Inner spoked dragon ring
        _ring(layer, cube, "wy_in", 8, 2.85, 4.25, y_bot, y_mid + 0.08, "layer_primary")
        for i in range(4):
            layer.append(cube(f"wy_sp_{i}", (-0.75, y_bot + 0.08, 1.85), (0.75, y_mid, 3.25), "layer_primary", rot=(0, i * 90, 0), origin=(0, 3.8, 0)))
        # Twin sculpted purple Wyvern dragon heads facing opposite directions!
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"wy_hd_{i}", (-1.75, y0, 2.15), (1.75, y1 + 0.08, 4.75), "layer_accent", rot=(-6, ang, 0), origin=(0, 4.3, 0)))
            layer.append(cube(f"wy_cr_{i}", (-0.65, y1 - 0.04, 2.45), (0.65, y1 + 0.36, 4.95), "layer_edge", rot=(-8, ang, 0), origin=(0, 4.5, 0)))
        if is_tornado:
            # ICONIC SEPARATE FLOATING 6-FIN FREE-SPINNING OUTER TORNADO RING (clear air gap at r=4.3..4.75!)
            _ring(layer, cube, "tw_free", 12, 4.82, 5.75, 3.52, 4.66, "layer_accent")
            for i in range(6):
                layer.append(cube(f"tw_fin_{i}", (-1.35, 3.68, 5.25), (1.65, 4.78, 6.45), "layer_edge", rot=(-10, i * 60 + 18, 0), origin=(0, 4.2, 0)))
        else:
            # Smooth swept circular deflector wings with golden trim
            n_w = 8 if key == "wild_wyvern_vertical_orbit" else 4
            for i in range(n_w):
                layer.append(cube(f"wy_df_{i}", (-1.45, y0 + 0.06, 3.85), (1.65, y1, 5.65), "layer_edge" if i % 2 == 0 else "sticker_stripe", rot=(-6, i * (360.0 / n_w) + 18, 0), origin=(0, 4.2, 0)))

    # === 3. UNICORN LINE: Circular Shield + Twin Armored Spiraled Unicorn Horns! ===
    elif key in ("unicorn_ring_defense", "unlock_unicorn_down_needle"):
        is_single = key == "unicorn_ring_defense"
        y0 = 3.24 if is_single else 3.88
        y1 = 4.52 if is_single else 4.88
        _ring(layer, cube, "un_r", 10, 3.35, 4.72, y_bot, y_mid + 0.08, "layer_primary")
        for i in range(4):
            layer.append(cube(f"un_s_{i}", (-0.72, y_bot + 0.08, 1.85), (0.72, y_mid, 3.55), "layer_primary", rot=(0, i * 90, 0), origin=(0, 3.8, 0)))
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"un_cr_{i}", (-1.85, y0, 2.05), (1.85, y1, 4.95), "layer_accent", rot=(0, ang, 0), origin=(0, 4.3, 0)))
            layer.append(cube(f"un_h1_{i}", (-0.82, y0 + 0.14, 4.25), (0.82, y1 + 0.18, 5.75), "layer_edge", rot=(-8, ang, 0), origin=(0, 4.4, 0)))
            layer.append(cube(f"un_h2_{i}", (-0.42, y0 + 0.24, 5.45), (0.42, y1 + 0.14, 6.65), "layer_metal", rot=(-10, ang, 0), origin=(0, 4.4, 0)))

    # === 4. EVIL-EYE LINE: Coiled Twin Ouroboros Serpents + 4 Glowing Crimson Eyes! ===
    elif key in ("evil_eye_wing_needle", "exceed_evil_eye_gravity_atomic"):
        is_single = key == "evil_eye_wing_needle"
        y0 = 3.24 if is_single else 3.88
        y1 = 4.52 if is_single else 4.88
        _ring(layer, cube, "ee_coil", 12, 3.45, 4.88, y_bot, y_mid + 0.10, "layer_primary")
        for i in range(4):
            ang = i * 90
            layer.append(cube(f"ee_sp_{i}", (-0.85, y_bot + 0.08, 1.85), (0.85, y_mid, 3.65), "layer_accent", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"ee_sc_{i}", (-2.15, y0, 3.65), (2.15, y1, 5.55), "chain_metal", rot=(-4, ang + 22, 0), origin=(0, 4.3, 0)))
            layer.append(cube(f"ee_ey_{i}", (-0.72, y1 - 0.06, 3.75), (0.72, y1 + 0.30, 4.95), "eye_gem", rot=(0, ang, 0), origin=(0, 4.5, 0)))

    # === 5. QUAD QUETZALCOATL: 4 Tiered Jade & Gold Mayan Feathered Serpent Shields! ===
    elif key == "quad_quetzalcoatl_jerk_press":
        _ring(layer, cube, "qq_r", 8, 3.25, 4.55, y_bot, y_mid + 0.06, "layer_primary")
        for i in range(4):
            ang = i * 90
            layer.append(cube(f"qq_s_{i}", (-0.95, y_bot + 0.06, 1.85), (0.95, y_mid, 3.45), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"qq_pl_{i}", (-2.05, 3.88, 2.25), (2.05, 4.88, 5.65), "layer_accent", rot=(-8, ang + 14, 0), origin=(0, 4.35, 0)))
            layer.append(cube(f"qq_gd_{i}", (-1.15, 4.22, 3.85), (1.15, 5.04, 6.18), "layer_edge", rot=(-12, ang, 0), origin=(0, 4.5, 0)))

    # === 6. ACID ANUBIS: Sleek Egyptian Jackal Mask + Tall Golden Ears + Smooth Wall! ===
    elif key == "acid_anubis_yell_orbit":
        _ring(layer, cube, "aa_w", 12, 3.55, 4.95, y_bot, y_mid + 0.12, "layer_primary")
        for i in range(4):
            layer.append(cube(f"aa_s_{i}", (-0.82, y_bot + 0.08, 1.85), (0.82, y_mid, 3.75), "layer_primary", rot=(0, i * 90, 0), origin=(0, 3.8, 0)))
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"aa_mk_{i}", (-2.35, 3.90, 2.05), (2.35, 4.88, 5.45), "layer_accent", rot=(0, ang, 0), origin=(0, 4.35, 0)))
            for sgn in (-1, 1):
                layer.append(cube(f"aa_er_{i}_{sgn}", (sgn * 1.05 if sgn > 0 else -2.15, 4.18, 3.15), (2.15 if sgn > 0 else -1.05, 5.12, 5.95), "layer_edge", rot=(8, ang - sgn * 12, 0), origin=(0, 4.6, 0)))

    # === 7. BALDUR: Heavy Pure-Gold 8-Bumper Sacred Octagonal Fortress! ===
    elif key == "baldur_bumper_bite":
        _ring(layer, cube, "bd_r", 8, 3.35, 4.85, y_bot, y_mid + 0.12, "layer_primary")
        for i in range(4):
            layer.append(cube(f"bd_s_{i}", (-0.85, y_bot + 0.08, 1.85), (0.85, y_mid, 3.55), "layer_primary", rot=(0, i * 90, 0), origin=(0, 3.8, 0)))
        for i in range(8):
            ang = i * 45
            layer.append(cube(f"bd_bm_{i}", (-1.28, 3.88, 3.55), (1.28, 4.92, 5.88), "chain_metal" if i % 2 == 0 else "layer_accent", rot=(0, ang, 0), origin=(0, 4.35, 0)))
            layer.append(cube(f"bd_gm_{i}", (-0.52, 4.55, 4.25), (0.52, 5.06, 5.15), "layer_edge", rot=(0, ang, 0), origin=(0, 4.8, 0)))

    # === 8. KREIS SATAN: 5 PROTRUDING BRIGHT NEON-GREEN 3D ROLLER WHEELS IN BLACK DEMON SOCKETS! ===
    elif key == "kreis_satan_2glaive_loop":
        _ring(layer, cube, "ks_r", 10, 3.15, 4.45, y_bot, y_mid + 0.08, "layer_primary")
        for i in range(5):
            ang = i * 72
            # Matte-black sculpted demon-horn socket arm
            layer.append(cube(f"ks_arm_{i}", (-1.45, y_bot + 0.08, 1.85), (1.45, 4.78, 4.85), "layer_primary", rot=(0, ang, 0), origin=(0, 4.0, 0)))
            layer.append(cube(f"ks_hrn_{i}", (-1.85, 4.18, 3.45), (1.85, 4.94, 4.75), "layer_edge", rot=(0, ang, 0), origin=(0, 4.5, 0)))
            # PROMINENT 3D OCTAGONAL NEON-GREEN ROLLER WHEEL protruding cleanly outside the socket!
            layer.append(cube(f"ks_rl_a_{i}", (-0.96, 3.42, 4.72), (0.96, 4.96, 6.42), "roller_neon", rot=(0, ang, 0), origin=(0, 4.2, 0)))
            rad = math.radians(ang)
            rx_c, rz_c = 5.57 * math.sin(rad), 5.57 * math.cos(rad)
            layer.append(cube(f"ks_rl_b_{i}", (rx_c - 0.94, 3.46, rz_c - 0.84), (rx_c + 0.94, 4.92, rz_c + 0.84), "roller_neon", rot=(0, ang + 45, 0), origin=(rx_c, 4.2, rz_c)))
            layer.append(cube(f"ks_pin_{i}", (-0.36, 4.75, 5.22), (0.36, 5.18, 5.92), "layer_metal", rot=(0, ang, 0), origin=(0, 4.9, 0)))

    # === 9. BLAST JINNIUS: 4 Steeply Upward-Angled Turquoise/Gold Cyclone Wall Vanes! ===
    elif key == "blast_jinnius_5glaive_guard":
        _ring(layer, cube, "bj_r", 8, 3.25, 4.65, y_bot, y_mid + 0.08, "layer_primary")
        for i in range(4):
            ang = i * 90
            layer.append(cube(f"bj_s_{i}", (-0.95, y_bot + 0.08, 1.85), (0.95, y_mid, 3.45), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            # Elevated slanted Cyclone Wall outer shield vanes lifting upward like a whirlwind!
            layer.append(cube(f"bj_vn_{i}", (-2.25, 4.02, 2.35), (2.25, 5.14, 5.88), "roller_neon", rot=(-18, ang + 18, 0), origin=(0, 4.55, 0)))
            layer.append(cube(f"bj_tr_{i}", (-1.45, 4.42, 4.35), (1.45, 5.34, 6.28), "layer_edge", rot=(-20, ang + 18, 0), origin=(0, 4.8, 0)))

    # === 10. ARC BAHAMUT: LEFT-SPIN Ultra-Sleek Obsidian-Crimson Coiled Dragon Wall! ===
    elif key == "arc_bahamut_2bump_atomic":
        # Continuous sleek circular obsidian wall formed by twin curving dragon bodies!
        _ring(layer, cube, "ab_w", 12, 3.65, 5.25, y_bot, y_mid + 0.14, "layer_primary")
        for i in range(6):
            ang = i * 60
            layer.append(cube(f"ab_sc_{i}", (-2.05, 3.94, 3.25), (2.05, 4.96, 5.82), "layer_accent" if i % 2 == 0 else "chain_metal", rot=(-4, ang + 15, 0), origin=(0, 4.4, 0)))
            layer.append(cube(f"ab_gm_{i}", (-0.52, 4.72, 3.95), (0.52, 5.14, 4.95), "eye_gem", rot=(0, ang, 0), origin=(0, 4.9, 0)))
        # Twin sculpted LEFT-SPIN crimson-horned dragon heads curving smoothly into the rim!
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"ab_hd_{i}", (-2.15, 4.08, 2.05), (1.55, 5.06, 4.85), "layer_accent", rot=(-6, ang + 18, 0), origin=(0, 4.5, 0)))
            layer.append(cube(f"ab_hn_{i}", (-1.85, 4.65, 2.35), (-0.85, 5.22, 4.35), "layer_edge", rot=(12, ang + 12, 0), origin=(0, 4.9, 0)))

    # === 11. SHELTER REGULUS: Radiant Golden Lion Mane Ring + 4 Crimson Retractable Claws! ===
    elif key == "shelter_regulus_5star_tower":
        _ring(layer, cube, "sr_r", 8, 3.25, 4.65, y_bot, y_mid + 0.08, "layer_primary")
        for i in range(8):
            ang = i * 45
            layer.append(cube(f"sr_mn_{i}", (-1.45, 3.92, 2.35), (1.45, 4.92, 5.55), "layer_edge" if i % 2 == 0 else "sticker_stripe", rot=(-8, ang, 0), origin=(0, 4.4, 0)))
        for i in range(4):
            ang = i * 90 + 45
            layer.append(cube(f"sr_cl_{i}", (-1.15, 3.74, 4.55), (1.15, 4.94, 6.38), "layer_accent", rot=(-6, ang, 0), origin=(0, 4.35, 0)))

    # === 12. ORICHALCUM & SHADOW ORICHALCUM: 6-Sided Heavy Chrome/Obsidian Hexagonal Lock Frame! ===
    elif key in ("orichalcum_outer_octa", "shadow_orichalcum_aero_bite"):
        _ring(layer, cube, "or_hex", 6, 3.35, 4.95, y_bot, y_mid + 0.14, "layer_metal")
        for i in range(6):
            ang = i * 60
            layer.append(cube(f"or_sp_{i}", (-0.75, y_bot + 0.08, 1.85), (0.75, y_mid + 0.06, 3.65), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"or_pl_{i}", (-2.05, 3.94, 2.65), (2.05, 4.94, 5.65), "layer_accent" if i % 2 == 0 else "layer_primary", rot=(0, ang, 0), origin=(0, 4.4, 0)))
            # Prominent diamond-cut metal burst-lock latches at all 6 hex corners!
            layer.append(cube(f"or_lk_{i}", (-0.82, 4.22, 4.45), (0.82, 5.14, 6.28), "layer_edge", rot=(-6, ang, 0), origin=(0, 4.6, 0)))

    # === 13. EMPEROR FORNEUS: 12 Sharp Chrome Steel Shark-Fin Blades + Twin Armored Shark Heads! ===
    elif key == "emperor_forneus_0_yard":
        _ring(layer, cube, "ef_r", 12, 3.45, 4.95, y_bot, y_mid + 0.12, "layer_primary")
        for i in range(4):
            layer.append(cube(f"ef_s_{i}", (-0.85, y_bot + 0.08, 1.85), (0.85, y_mid, 3.65), "layer_primary", rot=(0, i * 90, 0), origin=(0, 3.8, 0)))
        # 12 unmistakable forged-steel perimeter shark-fin fortress blades!
        for i in range(12):
            ang = i * 30
            layer.append(cube(f"ef_fn_{i}", (-0.82, 3.78, 3.75), (0.82, 4.96, 6.18), "layer_metal" if i % 2 == 0 else "layer_accent", rot=(-8, ang, 0), origin=(0, 4.35, 0)))
        # Twin sculpted gold-rimmed armored Shark Heads facing opposite directions!
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"ef_sh_{i}", (-1.95, 4.22, 2.05), (1.95, 5.14, 5.45), "layer_metal", rot=(-6, ang, 0), origin=(0, 4.65, 0)))
            layer.append(cube(f"ef_cr_{i}", (-0.65, 4.65, 2.25), (0.65, 5.32, 5.15), "layer_edge", rot=(-6, ang, 0), origin=(0, 4.9, 0)))

    # === 14. REVIVE PHOENIX, DEAD PHOENIX & PERFECT PHOENIX: TRUE 2-PIECE GLOWING CORE + FLOATING DETACHABLE OUTER ARMOR RING! ===
    elif key in ("revive_phoenix_10_friction", "dead_phoenix_0_atomic", "perfect_phoenix_0_atomic"):
        is_dead = key == "dead_phoenix_0_atomic"
        is_perfect = key == "perfect_phoenix_0_atomic"
        # Compact sculpted inner Phoenix Bird Core (white/gold on Revive & Perfect, obsidian on Dead!)
        _ring(layer, cube, "px_in", 8, 1.95, 3.65, y_bot, y_top, "layer_primary")
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"px_bd_{i}", (-1.55, 4.18, 1.95), (1.55, 5.12, 3.95), "layer_edge", rot=(-6, ang, 0), origin=(0, 4.6, 0)))
        # VISIBLE SEPARATION AIR GAP (r=3.65..4.35) -> FLOATING DETACHABLE OUTER REVIVE / DEAD ARMOR RING!!
        armor_t = "layer_metal" if (is_dead or is_perfect) else "layer_accent"
        trim_t = "layer_accent" if (is_dead or is_perfect) else "layer_edge"
        _ring(layer, cube, "px_arm", 12, 4.42, 5.75, 3.56, 4.92, armor_t)
        for i in range(8 if (is_dead or is_perfect) else 4):
            ang = i * (45 if (is_dead or is_perfect) else 90)
            layer.append(cube(f"px_wg_{i}", (-1.35, 3.92, 4.65), (1.35, 5.18, 6.68), trim_t if (i % 2 == 0 or not is_perfect) else "layer_edge", rot=(-10, ang, 0), origin=(0, 4.5, 0)))
        # 4 subtle armor locking clips bridging core -> armor ring
        for i in range(4):
            layer.append(cube(f"px_cl_{i}", (-0.42, 3.65, 3.45), (0.42, 4.35, 4.55), "layer_edge", rot=(0, i * 90 + 45, 0), origin=(0, 4.0, 0)))

    # === 15. ORB EGIS: Royal-Blue/Gold Medusa Shield Ring Studded with 6 CHROME STEEL ROLLING ORBS! ===
    elif key == "orb_egis_outer_quest":
        _ring(layer, cube, "oe_r", 12, 3.25, 4.65, y_bot, y_mid + 0.08, "layer_primary")
        for i in range(6):
            ang = i * 60
            layer.append(cube(f"oe_sp_{i}", (-0.95, y_bot + 0.08, 1.85), (0.95, y_mid, 3.45), "layer_accent", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"oe_cr_{i}", (-1.35, 4.18, 2.65), (1.35, 5.08, 4.85), "layer_edge", rot=(-5, ang, 0), origin=(0, 4.6, 0)))
            # 6 PROMINENT 3D CHROME-STEEL MEDUSA ORBS protruding cleanly around the outer perimeter!
            orb_ang = ang + 30
            layer.append(cube(f"oe_orb_a_{i}", (-0.82, 3.55, 4.68), (0.82, 5.02, 6.32), "layer_metal", rot=(0, orb_ang, 0), origin=(0, 4.3, 0)))
            orad = math.radians(orb_ang)
            ox_c, oz_c = 5.50 * math.sin(orad), 5.50 * math.cos(orad)
            layer.append(cube(f"oe_orb_b_{i}", (ox_c - 0.80, 3.59, oz_c - 0.80), (ox_c + 0.80, 4.98, oz_c + 0.80), "layer_metal", rot=(0, orb_ang + 45, 0), origin=(ox_c, 4.3, oz_c)))

    # === 16. DRACIEL SHIELD: Classic 4-Sided Square-Diamond Black Tortoise Fortress + 4 Corner Steel Ball Bumpers! ===
    elif key == "draciel_shield_central_press":
        _ring(layer, cube, "dr_sq", 4, 3.35, 5.15, y_bot, y_mid + 0.14, "layer_primary", w_scale=1.08)
        for i in range(4):
            ang = i * 90
            layer.append(cube(f"dr_sp_{i}", (-0.95, y_bot + 0.08, 1.85), (0.95, y_mid, 3.55), "layer_accent", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"dr_sh_{i}", (-2.15, 3.92, 3.25), (2.15, 4.92, 5.65), "layer_accent", rot=(0, ang, 0), origin=(0, 4.4, 0)))
            # 4 iconic silver steel-ball tortoise corner bumpers!
            c_ang = ang + 45
            layer.append(cube(f"dr_bl_{i}", (-0.92, 3.65, 4.75), (0.92, 4.98, 6.28), "layer_metal", rot=(0, c_ang, 0), origin=(0, 4.3, 0)))
            layer.append(cube(f"dr_tr_{i}", (-0.55, 4.58, 3.85), (0.55, 5.12, 4.95), "layer_edge", rot=(0, ang, 0), origin=(0, 4.8, 0)))

    # === 17. GARGOYLE: Dark Granite Octagonal Stone Fortress + 4 Raised Folded Gargoyle Wings! ===
    elif key == "gargoyle_8_massive":
        _ring(layer, cube, "gg_r", 8, 3.35, 4.95, y_bot, y_mid + 0.14, "layer_primary")
        for i in range(4):
            ang = i * 90
            layer.append(cube(f"gg_sp_{i}", (-0.88, y_bot + 0.08, 1.85), (0.88, y_mid, 3.55), "layer_accent", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"gg_wg_{i}", (-2.25, 3.88, 2.55), (2.25, 5.06, 5.95), "layer_metal" if i % 2 == 0 else "layer_accent", rot=(-12, ang + 15, 0), origin=(0, 4.45, 0)))
            layer.append(cube(f"gg_cl_{i}", (-0.95, 4.25, 4.45), (0.95, 5.20, 6.32), "layer_edge", rot=(-10, ang + 45, 0), origin=(0, 4.7, 0)))

    # === 18. KRAKEN: Deep-Sea Armored Ring Wrapped in 6 Coiling Kraken Tentacles & Pearl Studs! ===
    elif key == "kraken_11_prevail":
        _ring(layer, cube, "kr_r", 12, 3.25, 4.75, y_bot, y_mid + 0.10, "layer_primary")
        for i in range(6):
            ang = i * 60
            layer.append(cube(f"kr_sp_{i}", (-0.75, y_bot + 0.08, 1.85), (0.75, y_mid, 3.45), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"kr_tn_{i}", (-1.85, 3.86, 3.15), (1.85, 4.94, 5.98), "layer_accent", rot=(-6, ang + 20, 0), origin=(0, 4.4, 0)))
            layer.append(cube(f"kr_sk_{i}", (-0.65, 4.42, 4.55), (0.65, 5.12, 5.85), "layer_edge", rot=(0, ang + 25, 0), origin=(0, 4.75, 0)))

    # === 19. SPHINX: Golden Stepped Egyptian Pyramid Shield + Twin Lapis Nemes Crowns! ===
    elif key == "sphinx_4_keep":
        _ring(layer, cube, "sp_r", 8, 3.35, 4.92, y_bot, y_mid + 0.12, "layer_primary")
        for i in range(4):
            ang = i * 90
            layer.append(cube(f"sp_s_{i}", (-0.85, y_bot + 0.08, 1.85), (0.85, y_mid, 3.55), "layer_accent", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"sp_st_{i}", (-2.15, 3.90, 2.75), (2.15, 4.94, 5.75), "layer_edge" if i % 2 == 0 else "layer_accent", rot=(-6, ang, 0), origin=(0, 4.4, 0)))
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"sp_cr_{i}", (-1.65, 4.28, 2.25), (1.65, 5.18, 5.45), "layer_metal", rot=(-4, ang, 0), origin=(0, 4.7, 0)))

    # === 20. MORRIGNA: Obsidian-Violet Circular Shield Wrapped in 6 Layered Raven Deflection Wings! ===
    elif key == "morrigna_7_defense":
        _ring(layer, cube, "mr_r", 12, 3.35, 4.82, y_bot, y_mid + 0.12, "layer_primary")
        for i in range(6):
            ang = i * 60
            layer.append(cube(f"mr_sp_{i}", (-0.78, y_bot + 0.08, 1.85), (0.78, y_mid, 3.55), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"mr_ft_{i}", (-1.95, 3.88, 2.85), (1.95, 4.96, 5.95), "layer_accent" if i % 2 == 0 else "layer_metal", rot=(-8, ang + 16, 0), origin=(0, 4.4, 0)))
            layer.append(cube(f"mr_ed_{i}", (-1.15, 4.32, 4.35), (1.15, 5.12, 6.28), "layer_edge", rot=(-10, ang + 16, 0), origin=(0, 4.7, 0)))

    # === 21. ORPHEUS: Golden Lyre-Arch Harmonic Shield Ring + Sapphire Sound Resonators! ===
    elif key == "orpheus_armed_defense":
        _ring(layer, cube, "op_r", 10, 3.25, 4.78, y_bot, y_mid + 0.10, "layer_primary")
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"op_ly_{i}", (-2.35, 3.90, 2.25), (2.35, 4.94, 5.65), "layer_edge", rot=(-6, ang, 0), origin=(0, 4.4, 0)))
            layer.append(cube(f"op_gm_{i}", (-1.15, 4.35, 3.85), (1.15, 5.12, 5.95), "layer_accent", rot=(-4, ang, 0), origin=(0, 4.7, 0)))
        for i, ang in enumerate((90, 270)):
            layer.append(cube(f"op_st_{i}", (-1.75, 3.88, 3.35), (1.75, 4.88, 5.55), "chain_metal", rot=(0, ang, 0), origin=(0, 4.35, 0)))

    # === 22. TYPHON: Heavy Cobalt & Amber Storm-Titan Shield Ring + 4 Raised Tempest Pillars! ===
    elif key == "typhon_4_defense":
        _ring(layer, cube, "tp_r", 12, 3.35, 4.95, y_bot, y_mid + 0.14, "layer_primary")
        for i in range(4):
            ang = i * 90
            layer.append(cube(f"tp_sp_{i}", (-0.85, y_bot + 0.08, 1.85), (0.85, y_mid, 3.65), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"tp_pl_{i}", (-2.15, 3.88, 2.75), (2.15, 5.02, 5.95), "layer_accent" if i % 2 == 0 else "layer_metal", rot=(-8, ang + 15, 0), origin=(0, 4.45, 0)))
            layer.append(cube(f"tp_cr_{i}", (-1.15, 4.35, 4.35), (1.15, 5.18, 6.28), "layer_edge", rot=(-10, ang + 15, 0), origin=(0, 4.75, 0)))
    else:
        raise ValueError(f"Unknown defense model key: {key}")

    return layer, emblem
