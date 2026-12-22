"""Ultra-accurate anime 3D sculpted Energy Layers for all 24 Stamina-Type Beyblades.

Reference-verified silhouettes:
  - Drain Fafnir & Geist Fafnir: TRUE 3-head Left-Spin triangular perimeter + 3 curved bright-yellow rubber F-blades!
  - Maximum Garuda & Air Knight: Ultra-smooth 24-segment circular beveled stamina wheels!
  - Archer Hercules: Smooth 16-segment core + 2 gracefully curved expandable chrome-gold composite bow arches!
  - Zillion Zeus & Galaxy Zeus: 2 / 4 true 3-axis faceted geodesic steel rolling balls inside purple-gold ring!
  - Ragnaruk Line: Smooth 16-segment circular wheel + swept tapered orange stamina wings!
  - Screw Trident: Triangular 3-pronged Trishula with tapered spear tips + curved bound rubber arcs!
"""

from __future__ import annotations

import math
from typing import Any, Callable

from anime_shapes import (
    beveled_core_and_emblem,
    curved_arc,
    geodesic_orb,
    pointed_spike,
    smooth_ring,
    swept_blade,
)


def _polar(r: float, ang_deg: float) -> tuple[float, float]:
    rad = math.radians(ang_deg)
    return r * math.sin(rad), r * math.cos(rad)


def build_anime_stamina_layer_cubes(spec: dict[str, Any], cube: Callable[..., dict[str, Any]]) -> tuple[list[dict[str, Any]], list[dict[str, Any]]]:
    """Sculpt all 24 Stamina-Type Energy Layers with smooth circles, curved bows, rubber F-wings, geodesic balls & swept fans."""
    key = spec["id"]
    layer, emblem, y_bot, y_mid, y_top = beveled_core_and_emblem(spec, cube)

    # === 1. RAGNARUK LINE: Smooth 16-Segment Circular Stamina Wheel + Swept Tapered Demon Wings! ===
    if key in ("ragnaruk_heavy_survive", "rising_ragnaruk_gravity_revolve", "blaze_ragnaruk_4cross_flugel", "crash_ragnaruk_11reach_wedge"):
        is_single = key == "ragnaruk_heavy_survive"
        is_blaze = key == "blaze_ragnaruk_4cross_flugel"
        is_crash = key == "crash_ragnaruk_11reach_wedge"
        y0 = 3.24 if is_single else 3.88
        y1 = 4.54 if is_single else 4.90
        smooth_ring(layer, cube, "rg_r", 16, 3.25, 4.92, y_bot, y_mid + 0.12, "layer_primary", chamfer=True)
        n_wings = 4 if (is_blaze or is_crash) else 2
        for i in range(n_wings):
            ang = i * (360.0 / n_wings)
            wing_t = "layer_metal" if is_crash else "layer_accent"
            # Curved sweeping outer stamina wing wrapping smoothly along the elliptical perimeter!
            swept_blade(
                layer, cube, f"rg_wg{i}", ang,
                [(3.15, 0.0, 1.05, 0.92), (4.65, -18.0, 1.08, 0.96), (5.88, -36.0, 0.68, 0.84), (6.38 if is_crash else 6.12, -50.0, 0.28, 0.60)],
                y0, y1 + 0.06, wing_t, edge_tile="layer_edge", pitch_start=-6.0, pitch_end=-12.0, roll_deg=18.0,
            )

    # === 2. TRIDENT & SCREW TRIDENT: Triangular 3-Pronged Trishula + 3 Curved Bound Rubber Blades! ===
    elif key in ("trident_heavy_claw", "screw_trident_8bump_wedge"):
        is_screw = key == "screw_trident_8bump_wedge"
        y0 = 3.88 if is_screw else 3.24
        y1 = 4.90 if is_screw else 4.54
        smooth_ring(layer, cube, "tr_r", 12, 3.15, 4.72, y_bot, y_mid + 0.10, "layer_primary", chamfer=True)
        for i in range(3):
            ang = i * 120.0
            pointed_spike(layer, cube, f"tr_pr{i}", ang, 2.45, 6.45, 1.15, y0, y1, "layer_accent", tip_tile="layer_edge", pitch=-7.0, tiers=3)
            # Twin side-prongs forming a true Trishula silhouette!
            for sgn in (-1, 1):
                pointed_spike(layer, cube, f"tr_sd{i}_{sgn}", ang + sgn * 22.0, 3.35, 5.55, 0.44, y0 + 0.08, y1 + 0.06, "layer_edge", pitch=-8.0, tiers=2)
            if is_screw:
                curved_arc(layer, cube, f"tr_rb{i}", ang + 60.0, 56.0, 4.35, 5.82, y0 + 0.04, y1 + 0.08, "roller_neon", segs=4, tilt_x=-5.0)

    # === 3. HORUSOOD & HOLY HORUSOOD: Smooth Turquoise Ring + 4 Swept Golden Falcon Wing Blades! ===
    elif key in ("horusood_spread_edge", "holy_horusood_upper_claw"):
        is_holy = key == "holy_horusood_upper_claw"
        y0 = 3.88 if is_holy else 3.24
        y1 = 4.90 if is_holy else 4.54
        smooth_ring(layer, cube, "hr_r", 16, 3.15, 4.75, y_bot, y_mid + 0.08, "layer_primary", chamfer=True)
        for i in range(4):
            ang = i * 90.0
            swept_blade(
                layer, cube, f"hr_wg{i}", ang,
                [(2.65, 0.0, 0.96, 0.92), (4.35, -16.0, 0.92, 0.96), (5.98, -32.0, 0.36, 0.70)],
                y0, y1 + 0.08, "layer_accent", edge_tile="layer_edge", pitch_start=-7.0, pitch_end=-14.0 if is_holy else -10.0, roll_deg=18.0,
            )

    # === 4. YGGDRASIL & YAEGER YGGDRASIL: Ultra-Smooth 16-Seg World Tree Canopy Ring + Curved Leaf Arcs! ===
    elif key in ("yggdrasil_ring_gyro", "yaeger_yggdrasil_gravity_yielding"):
        is_yaeger = key == "yaeger_yggdrasil_gravity_yielding"
        y0 = 3.88 if is_yaeger else 3.24
        y1 = 4.88 if is_yaeger else 4.52
        smooth_ring(layer, cube, "yg_r", 16, 3.35, 5.05, y_bot, y_mid + 0.12, "layer_primary", chamfer=True, bevel_tile="layer_edge")
        for i in range(6):
            ang = i * 60.0
            curved_arc(layer, cube, f"yg_lf{i}", ang, 46.0, 4.05, 5.72, y0, y1, "layer_accent" if i % 2 == 0 else "layer_edge", segs=3, tilt_x=-5.0)

    # === 5. CHAOS & DEEP CHAOS: Smooth Swirling Circular Chaos Ring + Floating Beveled Bouncy Sub-Ring! ===
    elif key in ("chaos_oval_gyro", "deep_chaos_4flow_bearing"):
        is_deep = key == "deep_chaos_4flow_bearing"
        y0 = 3.88 if is_deep else 3.24
        y1 = 4.92 if is_deep else 4.52
        smooth_ring(layer, cube, "ch_r", 16, 3.05, 4.72, y_bot, y_mid + 0.10, "layer_primary", chamfer=True)
        for i in range(3):
            ang = i * 120.0
            swept_blade(layer, cube, f"ch_bl{i}", ang, [(2.55, 0.0, 1.05, 0.92), (4.25, -20.0, 1.02, 0.95), (5.88, -40.0, 0.48, 0.76)], y0, y1, "layer_accent", edge_tile="layer_edge", pitch_start=-6.0, pitch_end=-12.0, roll_deg=18.0)
        if is_deep:
            smooth_ring(layer, cube, "dc_col", 16, 4.92, 5.75, 3.45, 4.48, "layer_edge", chamfer=True)

    # === 6. ZILLION ZEUS & GALAXY ZEUS: Smooth Purple-Gold Ring + 2 / 4 TRUE 3-AXIS FACETED CHROME BALLS! ===
    elif key in ("zillion_zeus_infinity_weight", "galaxy_zeus_4meteor_planet"):
        is_galaxy = key == "galaxy_zeus_4meteor_planet"
        smooth_ring(layer, cube, "zs_r", 16, 3.35, 5.15, y_bot, y_mid + 0.12, "layer_primary", chamfer=True, bevel_tile="layer_accent")
        for i in range(4):
            curved_arc(layer, cube, f"zs_gd{i}", i * 90.0, 54.0, 4.15, 5.78, 3.92, 4.94, "layer_accent", segs=4, tilt_x=-5.0)
        ball_angles = (45.0, 135.0, 225.0, 315.0) if is_galaxy else (45.0, 225.0)
        for i, bang in enumerate(ball_angles):
            bx, bz = _polar(4.72, bang)
            geodesic_orb(layer, cube, f"zs_bl{i}", bx, 4.34, bz, 0.84, "layer_metal")

    # === 7. JAIL JORMUNGANDR: Smooth Coiled Lime-Obsidian World Serpent Ring + Twin Fanged Heads! ===
    elif key == "jail_jormungandr_infinity_cycle":
        smooth_ring(layer, cube, "jm_r", 16, 3.25, 4.98, y_bot, y_mid + 0.12, "layer_primary", chamfer=True)
        for i in range(6):
            curved_arc(layer, cube, f"jm_cl{i}", i * 60.0, 46.0, 4.15, 5.78, 3.88, 4.92, "roller_neon" if i % 2 == 0 else "layer_edge", segs=3, tilt_x=-5.0)
        for i, ang in enumerate((0, 180)):
            pointed_spike(layer, cube, f"jm_hd{i}", ang, 2.65, 5.65, 1.15, 4.15, 5.12, "layer_accent", tip_tile="eye_gem", pitch=-6.0, tiers=3)

    # === 8. PSYCHIC PHANTOM: Smooth Spectral Double-Slope Ghost Ring! ===
    elif key == "psychic_phantom_polish_defense":
        smooth_ring(layer, cube, "pp_r", 16, 3.25, 4.88, y_bot, y_mid + 0.10, "layer_primary", chamfer=True)
        for i in range(4):
            ang = i * 90.0
            curved_arc(layer, cube, f"pp_sl{i}", ang, 68.0, 3.85, 5.75, 3.88, 4.96, "layer_accent" if i % 2 == 0 else "layer_edge", segs=4, tilt_x=-11.0 if i % 2 == 0 else 8.0)

    # === 9. DRAIN FAFNIR & GEIST FAFNIR: REFERENCE-EXACT 3-HEAD LEFT-SPIN TRIANGULAR DRAGON + 3 CURVED YELLOW RUBBER "F" BLADES! ===
    elif key in ("drain_fafnir_8_nothing", "geist_fafnir_8dash_absorb"):
        is_geist = key == "geist_fafnir_8dash_absorb"
        smooth_ring(layer, cube, "ff_r", 15, 3.05, 4.78, y_bot, y_mid + 0.12, "layer_primary", chamfer=True)
        # Official anime Drain & Geist Fafnir BOTH have 3 Left-Spin dragon heads + 3 thick yellow rubber spin-steal F-blades!
        for i in range(3):
            ang = i * 120.0
            # Swept LEFT-SPIN royal-blue dragon head + crimson horn crest
            swept_blade(
                layer, cube, f"ff_hd{i}", ang,
                [(2.25, 0.0, 0.96, 0.94), (3.85, 14.0, 1.02, 0.98), (5.35, 26.0, 0.56, 0.78)],
                3.90, 5.04, "layer_primary", edge_tile="layer_edge", pitch_start=-6.0, pitch_end=-13.0, roll_deg=18.0, spin_dir=-1,
            )
            # ICONIC THICK CURVED BRIGHT-YELLOW RUBBER SPIN-STEAL "F" CONTACT ARC between each dragon head!
            curved_arc(layer, cube, f"ff_rb{i}", ang + 60.0, 68.0, 4.15, 6.22 if is_geist else 5.98, 3.68, 4.98, "layer_accent", segs=5, tilt_x=-5.0, swell_mid=0.25)
            if is_geist:
                # Cho-Z protruding metallic dragon claws on Geist Fafnir!
                pointed_spike(layer, cube, f"ff_cl{i}", ang + 14.0, 3.85, 6.52, 0.68, 4.18, 5.18, "layer_metal", tip_tile="layer_edge", pitch=-10.0, tiers=2)

    # === 10. MAXIMUM GARUDA: LEGENDARY ULTRA-SMOOTH 24-SEGMENT CONTINUOUS CIRCULAR STAMINA DISC! ===
    elif key == "maximum_garuda_8flow_flugel":
        smooth_ring(layer, cube, "mg_in", 16, 2.55, 4.35, y_bot, y_mid + 0.08, "layer_primary", chamfer=False)
        # Massive 24-segment true-circle smooth perimeter (r=6.18!) with zero sharp recoil edges!
        smooth_ring(layer, cube, "mg_out", 24, 4.35, 6.18, 3.56, 4.90, "layer_primary", chamfer=True, bevel_tile="layer_accent")
        for i in range(4):
            curved_arc(layer, cube, f"mg_wg{i}", i * 90.0, 56.0, 2.75, 5.15, 4.22, 5.08, "layer_edge", segs=4, tilt_x=-4.0)

    # === 11. ARCHER HERCULES: Smooth 16-Seg Core + 2 GRACEFULLY CURVED EXPANDABLE CHROME-GOLD BOW ARCHES! ===
    elif key == "archer_hercules_13_eternal":
        smooth_ring(layer, cube, "ah_r", 16, 3.15, 4.78, y_bot, y_mid + 0.12, "layer_primary", chamfer=True)
        # Iconic twin opposing gracefully curved metal-lined Heracles composite bows!
        for i, ang in enumerate((0, 180)):
            curved_arc(layer, cube, f"ah_bm{i}", ang, 118.0, 4.55, 5.88, 3.72, 4.96, "layer_metal", segs=6, tilt_x=-5.0, taper_ends=True, swell_mid=0.42)
            curved_arc(layer, cube, f"ah_bg{i}", ang, 94.0, 5.05, 6.28, 4.02, 5.14, "layer_accent", segs=5, tilt_x=-6.0, taper_ends=True, swell_mid=0.35)
            pointed_spike(layer, cube, f"ah_ar{i}", ang + 90.0, 2.25, 5.65, 0.56, 4.28, 5.20, "layer_edge", pitch=-6.0, tiers=3)

    # === 12. AIR KNIGHT: MASSIVE 24-SEG AERODYNAMIC WIND-GLIDER RING + SLOPED AIRFOIL VENTS! ===
    elif key == "air_knight_12expand_eternal":
        smooth_ring(layer, cube, "ak_in", 16, 2.95, 4.45, y_bot, y_mid + 0.10, "layer_primary", chamfer=False)
        # Massive ultra-round aerodynamic white/cyan glider rim (r=6.18!)
        smooth_ring(layer, cube, "ak_gl", 24, 4.75, 6.18, 3.62, 4.88, "layer_accent", chamfer=True, bevel_tile="layer_edge")
        for i in range(6):
            ang = i * 60.0
            swept_blade(layer, cube, f"ak_vn{i}", ang, [(3.15, 0.0, 0.72, 0.88), (4.65, -14.0, 0.65, 0.86), (5.85, -26.0, 0.34, 0.70)], 4.18, 5.08, "layer_edge" if i % 2 == 0 else "layer_metal", pitch_start=-8.0, pitch_end=-14.0, roll_deg=18.0)

    # === 13. WOLBORG: Smooth Icy Silver-Blue Ring + 4 Swept Arctic Wolf Fang Blades! ===
    elif key == "wolborg_8_bearing":
        smooth_ring(layer, cube, "wb_r", 16, 3.25, 4.95, y_bot, y_mid + 0.12, "layer_primary", chamfer=True, bevel_tile="layer_accent")
        for i in range(4):
            ang = i * 90.0
            swept_blade(layer, cube, f"wb_fg{i}", ang, [(2.85, 0.0, 0.96, 0.92), (4.55, -16.0, 0.88, 0.94), (6.15, -30.0, 0.34, 0.68)], 3.88, 5.02, "layer_metal" if i % 2 == 0 else "layer_accent", edge_tile="layer_edge", pitch_start=-7.0, pitch_end=-14.0, roll_deg=18.0)

    # === 14. CYCLOPS: Smooth Crimson-Bronze Titan Wheel + 5 Curved Armored Arcs! ===
    elif key == "cyclops_5_flugel":
        smooth_ring(layer, cube, "cy_r", 15, 3.25, 5.05, y_bot, y_mid + 0.12, "layer_primary", chamfer=True)
        for i in range(5):
            curved_arc(layer, cube, f"cy_pl{i}", i * 72.0, 54.0, 3.95, 5.95, 3.88, 4.98, "layer_accent" if i % 2 == 0 else "layer_metal", segs=4, tilt_x=-6.0, swell_mid=0.22)

    # === 15. HYRUS: Smooth Emerald-Violet Ring + 6 Swept Coiling Hydra Serpent Heads! ===
    elif key == "hyrus_6_survive":
        smooth_ring(layer, cube, "hy_r", 16, 3.15, 4.88, y_bot, y_mid + 0.12, "layer_primary", chamfer=True)
        for i in range(6):
            ang = i * 60.0
            swept_blade(layer, cube, f"hy_hd{i}", ang, [(2.85, 0.0, 0.86, 0.90), (4.45, -14.0, 0.78, 0.92), (6.12, -26.0, 0.30, 0.66)], 3.88, 5.02, "layer_accent" if i % 2 == 0 else "layer_metal", edge_tile="roller_neon", pitch_start=-7.0, pitch_end=-14.0, roll_deg=18.0)
    else:
        raise ValueError(f"Unknown stamina model key: {key}")

    return layer, emblem
