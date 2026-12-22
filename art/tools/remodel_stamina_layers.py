"""Ultra-accurate anime 3D sculpted Energy Layers for all 24 Stamina-Type Beyblades (ZERO flat pancakes!)."""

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


def build_anime_stamina_layer_cubes(spec: dict[str, Any], cube: Callable[..., dict[str, Any]]) -> tuple[list[dict[str, Any]], list[dict[str, Any]]]:
    """Sculpt all 24 Stamina-Type Energy Layers with unmistakable anime silhouettes (wings, rubber jaws, chrome balls, giant discs)."""
    key = spec["id"]
    layer, emblem, y_bot, y_mid, y_top = _core_and_crest(spec, cube)

    # === 1. RAGNARUK LINE: Iconic Glowing Orange Stamina Wings (2 -> 4 -> Metallic Flip-Out Cho-Z Wings!) ===
    if key in ("ragnaruk_heavy_survive", "rising_ragnaruk_gravity_revolve", "blaze_ragnaruk_4cross_flugel", "crash_ragnaruk_11reach_wedge"):
        is_single = key == "ragnaruk_heavy_survive"
        is_blaze = key == "blaze_ragnaruk_4cross_flugel"
        is_crash = key == "crash_ragnaruk_11reach_wedge"
        y0 = 3.24 if is_single else 3.88
        y1 = 4.54 if is_single else 4.90
        _ring(layer, cube, "rg_r", 12, 3.35, 4.82, y_bot, y_mid + 0.10, "layer_primary")
        n_wings = 4 if (is_blaze or is_crash) else 2
        for i in range(n_wings):
            ang = i * (360.0 / n_wings)
            layer.append(cube(f"rg_sp_{i}", (-0.88, y_bot + 0.08, 1.85), (0.88, y_mid, 3.55), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            wing_t = "layer_metal" if is_crash else "layer_accent"
            layer.append(cube(f"rg_wg_{i}", (-2.15, y0, 3.15), (2.15, y1 + 0.06, 5.95), wing_t, rot=(-6, ang + 14, 0), origin=(0, 4.35, 0)))
            layer.append(cube(f"rg_fl_{i}", (-1.35, y0 + 0.22, 4.65), (1.35, y1 + 0.16, 6.45 if is_crash else 6.18), "layer_edge", rot=(-10, ang + 20, 0), origin=(0, 4.5, 0)))

    # === 2. TRIDENT & SCREW TRIDENT: 3-Pronged Sea-King Trident Ring (+ Cyan Bound Rubber on Screw Trident!) ===
    elif key in ("trident_heavy_claw", "screw_trident_8bump_wedge"):
        is_screw = key == "screw_trident_8bump_wedge"
        y0 = 3.88 if is_screw else 3.24
        y1 = 4.90 if is_screw else 4.54
        _ring(layer, cube, "tr_r", 9, 3.25, 4.72, y_bot, y_mid + 0.10, "layer_primary")
        for i in range(3):
            ang = i * 120
            layer.append(cube(f"tr_sp_{i}", (-0.95, y_bot + 0.08, 1.85), (0.95, y_mid, 3.55), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"tr_pr_{i}", (-1.85, y0, 2.85), (1.85, y1, 5.85), "layer_accent", rot=(-6, ang, 0), origin=(0, 4.35, 0)))
            layer.append(cube(f"tr_tp_{i}", (-0.78, y0 + 0.16, 4.85), (0.78, y1 + 0.14, 6.48), "layer_edge", rot=(-8, ang, 0), origin=(0, 4.5, 0)))
            if is_screw:
                layer.append(cube(f"tr_rb_{i}", (-1.45, y0 + 0.04, 4.55), (1.45, y1 + 0.08, 5.95), "roller_neon", rot=(0, ang + 60, 0), origin=(0, 4.35, 0)))

    # === 3. HORUSOOD & HOLY HORUSOOD: Swept Turquoise & Gold Egyptian Falcon Wings! ===
    elif key in ("horusood_spread_edge", "holy_horusood_upper_claw"):
        is_holy = key == "holy_horusood_upper_claw"
        y0 = 3.88 if is_holy else 3.24
        y1 = 4.90 if is_holy else 4.54
        _ring(layer, cube, "hr_r", 10, 3.25, 4.68, y_bot, y_mid + 0.08, "layer_primary")
        for i in range(4):
            ang = i * 90
            layer.append(cube(f"hr_sp_{i}", (-0.82, y_bot + 0.08, 1.85), (0.82, y_mid, 3.45), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"hr_wg_{i}", (-2.05, y0, 2.65), (2.05, y1 + 0.08, 5.85), "layer_accent", rot=(-10 if is_holy else -6, ang + 16, 0), origin=(0, 4.4, 0)))
            layer.append(cube(f"hr_bk_{i}", (-1.15, y0 + 0.24, 4.35), (1.15, y1 + 0.18, 6.22), "layer_edge", rot=(-12, ang + 16, 0), origin=(0, 4.6, 0)))

    # === 4. YGGDRASIL & YAEGER YGGDRASIL: Emerald World-Tree Canopy Ring + Golden Root Spokes! ===
    elif key in ("yggdrasil_ring_gyro", "yaeger_yggdrasil_gravity_yielding"):
        is_yaeger = key == "yaeger_yggdrasil_gravity_yielding"
        y0 = 3.88 if is_yaeger else 3.24
        y1 = 4.88 if is_yaeger else 4.52
        _ring(layer, cube, "yg_r", 12, 3.45, 4.95, y_bot, y_mid + 0.12, "layer_primary")
        for i in range(6):
            ang = i * 60
            layer.append(cube(f"yg_rt_{i}", (-0.68, y_bot + 0.08, 1.85), (0.68, y_mid + 0.06, 3.65), "layer_edge" if i % 2 == 0 else "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"yg_lf_{i}", (-1.75, y0, 3.45), (1.75, y1, 5.75), "layer_accent" if i % 2 == 0 else "layer_edge", rot=(-4, ang + 15, 0), origin=(0, 4.35, 0)))

    # === 5. CHAOS & DEEP CHAOS: Swirling Golden/Violet Chaos Blades + Floating Spring Collar on Deep Chaos! ===
    elif key in ("chaos_oval_gyro", "deep_chaos_4flow_bearing"):
        is_deep = key == "deep_chaos_4flow_bearing"
        y0 = 3.88 if is_deep else 3.24
        y1 = 4.92 if is_deep else 4.52
        _ring(layer, cube, "ch_r", 9, 3.15, 4.65, y_bot, y_mid + 0.10, "layer_primary")
        for i in range(3):
            ang = i * 120
            layer.append(cube(f"ch_sp_{i}", (-1.05, y_bot + 0.08, 1.85), (1.05, y_mid, 3.45), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"ch_bl_{i}", (-2.35, y0, 2.85), (2.35, y1, 5.75), "layer_accent", rot=(-6, ang + 20, 0), origin=(0, 4.35, 0)))
            layer.append(cube(f"ch_ed_{i}", (-1.45, y0 + 0.22, 4.25), (1.45, y1 + 0.16, 6.22), "layer_edge", rot=(-8, ang + 25, 0), origin=(0, 4.5, 0)))
        if is_deep:
            # Floating spring-suspended outer collar ring around Deep Chaos!
            _ring(layer, cube, "dc_col", 12, 4.95, 5.72, 3.45, 4.45, "layer_edge")

    # === 6. ZILLION ZEUS & GALAXY ZEUS: 2 / 4 PROMINENT CHROME METAL ROLLING BALLS INSIDE PURPLE-GOLD RING! ===
    elif key in ("zillion_zeus_infinity_weight", "galaxy_zeus_4meteor_planet"):
        is_galaxy = key == "galaxy_zeus_4meteor_planet"
        _ring(layer, cube, "zs_r", 12, 3.45, 5.05, y_bot, y_mid + 0.12, "layer_primary")
        for i in range(4):
            ang = i * 90
            layer.append(cube(f"zs_sp_{i}", (-0.82, y_bot + 0.08, 1.85), (0.82, y_mid, 3.65), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"zs_gd_{i}", (-1.95, 3.92, 3.35), (1.95, 4.94, 5.75), "layer_accent", rot=(-4, ang, 0), origin=(0, 4.4, 0)))
        # Iconic internal chrome-steel rolling centrifugal balls (2 on Zillion, 4 on Galaxy!)
        ball_angles = (45, 135, 225, 315) if is_galaxy else (45, 225)
        for i, bang in enumerate(ball_angles):
            brad = math.radians(bang)
            bx_c, bz_c = 4.65 * math.sin(brad), 4.65 * math.cos(brad)
            layer.append(cube(f"zs_bl_a_{i}", (-0.82, 3.58, 3.85), (0.82, 5.04, 5.48), "layer_metal", rot=(0, bang, 0), origin=(0, 4.3, 0)))
            layer.append(cube(f"zs_bl_b_{i}", (bx_c - 0.80, 3.62, bz_c - 0.80), (bx_c + 0.80, 5.00, bz_c + 0.80), "layer_metal", rot=(0, bang + 45, 0), origin=(bx_c, 4.3, bz_c)))

    # === 7. JAIL JORMUNGANDR: Coiled Neon-Lime & Obsidian World Serpent Ring! ===
    elif key == "jail_jormungandr_infinity_cycle":
        _ring(layer, cube, "jm_r", 12, 3.35, 4.92, y_bot, y_mid + 0.12, "layer_primary")
        for i in range(6):
            ang = i * 60
            layer.append(cube(f"jm_cl_{i}", (-2.05, 3.88, 3.15), (2.05, 4.92, 5.82), "roller_neon" if i % 2 == 0 else "layer_edge", rot=(-4, ang + 15, 0), origin=(0, 4.4, 0)))
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"jm_hd_{i}", (-1.65, 4.18, 2.25), (1.65, 5.14, 5.45), "layer_accent", rot=(-6, ang, 0), origin=(0, 4.6, 0)))

    # === 8. PSYCHIC PHANTOM: Twin-Slope Spectral Violet/Cyan Ghost Ring! ===
    elif key == "psychic_phantom_polish_defense":
        _ring(layer, cube, "pp_r", 10, 3.35, 4.82, y_bot, y_mid + 0.10, "layer_primary")
        for i in range(4):
            ang = i * 90
            layer.append(cube(f"pp_sp_{i}", (-0.78, y_bot + 0.08, 1.85), (0.78, y_mid, 3.55), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"pp_sl_{i}", (-2.15, 3.88, 2.75), (2.15, 4.96, 5.85), "layer_accent" if i % 2 == 0 else "layer_edge", rot=(-10 if i % 2 == 0 else 8, ang + 15, 0), origin=(0, 4.4, 0)))

    # === 9. DRAIN FAFNIR & GEIST FAFNIR: LEFT-SPIN ROYAL BLUE DRAGON + BRIGHT YELLOW RUBBER SPIN-STEAL JAWS! ===
    elif key in ("drain_fafnir_8_nothing", "geist_fafnir_8dash_absorb"):
        is_geist = key == "geist_fafnir_8dash_absorb"
        _ring(layer, cube, "ff_r", 12, 3.25, 4.78, y_bot, y_mid + 0.12, "layer_primary")
        n_heads = 3 if is_geist else 2
        for i in range(n_heads):
            ang = i * (360.0 / n_heads)
            # Royal blue sculpted Fafnir Dragon Head facing LEFT-SPIN!
            layer.append(cube(f"ff_sp_{i}", (-0.95, y_bot + 0.08, 1.85), (0.95, y_mid, 3.55), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"ff_hd_{i}", (-1.85, 3.92, 2.45), (1.85, 5.04, 5.45), "layer_primary", rot=(-6, ang - 12, 0), origin=(0, 4.45, 0)))
            layer.append(cube(f"ff_cr_{i}", (-0.72, 4.55, 2.85), (0.72, 5.24, 5.15), "layer_edge", rot=(-6, ang - 10, 0), origin=(0, 4.85, 0)))
            # ICONIC THICK BRIGHT YELLOW RUBBER SPIN-STEAL WINGS / CLAWS protruding along outer perimeter!
            rb_ang = ang + (60 if is_geist else 90)
            layer.append(cube(f"ff_rb1_{i}", (-2.45, 3.68, 3.85), (2.45, 4.98, 6.28 if is_geist else 6.08), "layer_accent", rot=(-4, rb_ang, 0), origin=(0, 4.35, 0)))
            if is_geist:
                layer.append(cube(f"ff_mt_{i}", (-1.35, 4.25, 4.45), (1.35, 5.18, 6.52), "layer_metal", rot=(-8, ang, 0), origin=(0, 4.65, 0)))

    # === 10. MAXIMUM GARUDA: MASSIVE OVERSIZED ULTRA-CIRCULAR CRIMSON & GOLD STAMINA WHEEL! ===
    elif key == "maximum_garuda_8flow_flugel":
        # Famous huge smooth circular perimeter (r=5.95!) built for unbeatable stamina!
        _ring(layer, cube, "mg_in", 12, 2.85, 4.45, y_bot, y_mid + 0.08, "layer_primary")
        _ring(layer, cube, "mg_out", 16, 4.45, 6.05, 3.56, 4.88, "layer_primary")
        _ring(layer, cube, "mg_trim", 16, 5.45, 6.22, 3.88, 4.98, "layer_accent")
        for i in range(4):
            ang = i * 90
            layer.append(cube(f"mg_wg_{i}", (-1.95, 4.22, 2.25), (1.95, 5.08, 5.55), "layer_edge", rot=(-4, ang, 0), origin=(0, 4.6, 0)))

    # === 11. ARCHER HERCULES: EXPANDING CHROME-GOLD CHO-Z METALLIC BOW WINGS! ===
    elif key == "archer_hercules_13_eternal":
        _ring(layer, cube, "ah_r", 12, 3.25, 4.78, y_bot, y_mid + 0.12, "layer_primary")
        for i in range(4):
            layer.append(cube(f"ah_s_{i}", (-0.85, y_bot + 0.08, 1.85), (0.85, y_mid, 3.55), "layer_primary", rot=(0, i * 90, 0), origin=(0, 3.8, 0)))
        # Iconic twin sliding metallic Gold-and-Silver Archer Bow Wings expanding outward on opposing sides!
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"ah_bw1_{i}", (-3.25, 3.72, 4.15), (3.25, 4.96, 5.95), "layer_metal", rot=(0, ang, 0), origin=(0, 4.35, 0)))
            layer.append(cube(f"ah_bw2_{i}", (-2.45, 4.02, 4.95), (2.45, 5.12, 6.45), "layer_accent", rot=(-6, ang, 0), origin=(0, 4.55, 0)))
            layer.append(cube(f"ah_ar_{i}", (-0.75, 4.32, 2.15), (0.75, 5.22, 5.65), "layer_edge", rot=(-6, ang + 90, 0), origin=(0, 4.7, 0)))

    # === 12. AIR KNIGHT: MASSIVE AERODYNAMIC EMERALD & WHITE WIND-GLIDER RING! ===
    elif key == "air_knight_12expand_eternal":
        _ring(layer, cube, "ak_in", 12, 3.15, 4.65, y_bot, y_mid + 0.10, "layer_primary")
        # Wide ultra-smooth white & cyan aerodynamic wind-gliding outer frame (r=6.15!)
        _ring(layer, cube, "ak_gl", 16, 4.65, 6.12, 3.62, 4.88, "layer_accent")
        for i in range(6):
            ang = i * 60
            layer.append(cube(f"ak_vn_{i}", (-1.45, 4.18, 3.25), (1.45, 5.06, 5.85), "layer_edge" if i % 2 == 0 else "layer_metal", rot=(-6, ang + 15, 0), origin=(0, 4.6, 0)))

    # === 13. WOLBORG: Classic Icy Silver-Blue 4-Fang Arctic Wolf Stamina Ring! ===
    elif key == "wolborg_8_bearing":
        _ring(layer, cube, "wb_r", 12, 3.35, 4.95, y_bot, y_mid + 0.12, "layer_primary")
        for i in range(4):
            ang = i * 90
            layer.append(cube(f"wb_s_{i}", (-0.85, y_bot + 0.08, 1.85), (0.85, y_mid, 3.55), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"wb_fg_{i}", (-1.85, 3.88, 3.25), (1.85, 4.96, 6.08), "layer_metal" if i % 2 == 0 else "layer_accent", rot=(-8, ang + 15, 0), origin=(0, 4.4, 0)))
            layer.append(cube(f"wb_cl_{i}", (-0.95, 4.32, 4.35), (0.95, 5.14, 6.28), "layer_edge", rot=(-10, ang + 15, 0), origin=(0, 4.7, 0)))

    # === 14. CYCLOPS: Crimson & Bronze Armored Single-Eye Titan Wheel! ===
    elif key == "cyclops_5_flugel":
        _ring(layer, cube, "cy_r", 10, 3.35, 5.02, y_bot, y_mid + 0.12, "layer_primary")
        for i in range(5):
            ang = i * 72
            layer.append(cube(f"cy_pl_{i}", (-1.95, 3.88, 2.95), (1.95, 4.94, 5.88), "layer_accent" if i % 2 == 0 else "layer_metal", rot=(-5, ang, 0), origin=(0, 4.4, 0)))
            layer.append(cube(f"cy_rd_{i}", (-0.85, 4.35, 4.25), (0.85, 5.12, 6.18), "layer_edge", rot=(-6, ang, 0), origin=(0, 4.7, 0)))

    # === 15. HYRUS: Multi-Headed Emerald & Violet Hydra Serpent Stamina Ring! ===
    elif key == "hyrus_6_survive":
        _ring(layer, cube, "hy_r", 12, 3.25, 4.85, y_bot, y_mid + 0.12, "layer_primary")
        for i in range(6):
            ang = i * 60
            layer.append(cube(f"hy_hd_{i}", (-1.45, 3.88, 3.15), (1.45, 4.96, 6.02), "layer_accent" if i % 2 == 0 else "layer_metal", rot=(-6, ang + 12, 0), origin=(0, 4.4, 0)))
            layer.append(cube(f"hy_fg_{i}", (-0.65, 4.38, 4.55), (0.65, 5.14, 6.25), "roller_neon", rot=(-8, ang + 12, 0), origin=(0, 4.7, 0)))
    else:
        raise ValueError(f"Unknown stamina model key: {key}")

    return layer, emblem
