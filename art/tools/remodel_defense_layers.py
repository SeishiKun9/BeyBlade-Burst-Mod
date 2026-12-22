"""Ultra-accurate anime 3D sculpted Energy Layers for all 32 Defense-Type Beyblades.

Uses smooth 16-segment chamfered circular shields, 12-sided circular roller wheels, 3-axis faceted geodesic
orbs, curved armor/chain arches, floating beveled Phoenix armor rings, and tapered horns/claws — ZERO boxy slabs!
"""

from __future__ import annotations

import math
from typing import Any, Callable

from anime_shapes import (
    beveled_core_and_emblem,
    curved_arc,
    geodesic_orb,
    pointed_spike,
    roller_wheel,
    smooth_ring,
    swept_blade,
)


def _polar(r: float, ang_deg: float) -> tuple[float, float]:
    rad = math.radians(ang_deg)
    return r * math.sin(rad), r * math.cos(rad)


def build_anime_defense_layer_cubes(spec: dict[str, Any], cube: Callable[..., dict[str, Any]]) -> tuple[list[dict[str, Any]], list[dict[str, Any]]]:
    """Sculpt all 32 Defense-Type Energy Layers with smooth circular bevels, curved chains, rollers, orbs & tapered shields."""
    key = spec["id"]
    layer, emblem, y_bot, y_mid, y_top = beveled_core_and_emblem(spec, cube)

    # === 1. KERBEUS LINE: Smooth 16-Segment Emerald Shield + 3 Tapered Cerberus Wolf Heads + Curved Chain Arches! ===
    if key in ("kerbeus_central_defense", "kaiser_kerbeus_limited_press", "guardian_kerbeus_heavy_revolve", "hazard_kerbeus_7_atomic"):
        is_single = key == "kerbeus_central_defense"
        is_guard = key == "guardian_kerbeus_heavy_revolve"
        is_hazard = key == "hazard_kerbeus_7_atomic"
        y0 = 3.24 if is_single else 3.88
        y1 = 4.54 if is_single else 4.90
        smooth_ring(layer, cube, "kb_rm", 16, 3.55, 4.82, y_bot, y_mid + 0.10, "layer_primary", chamfer=True)
        for i in range(3):
            ang = i * 120
            # Tapered 3D Cerberus dog snout + twin pointed triangular ears + glowing gems
            head_t = "layer_metal" if is_hazard else "layer_accent"
            pointed_spike(layer, cube, f"kb_sn{i}", ang, 2.35, 6.22, 1.38, y0, y1, head_t, tip_tile="layer_edge", pitch=-5.0, tiers=3)
            for sgn in (-1, 1):
                pointed_spike(layer, cube, f"kb_er{i}_{sgn}", ang + sgn * 17.0, 2.65, 4.65, 0.42, y1 - 0.06, y1 + 0.40, "layer_primary", tip_tile="eye_gem", pitch=-10.0, tiers=2)
            # Smoothly curved golden iron chain links arcing between the 3 Cerberus heads!
            curved_arc(layer, cube, f"kb_ch{i}", ang + 60.0, 62.0, 4.15, 5.42, y0 + 0.08, y1 + 0.08, "chain_metal", segs=4, tilt_x=-5.0, taper_ends=True)
            if is_guard or is_hazard:
                bump_t = "roller_neon" if is_hazard else "eye_gem"
                curved_arc(layer, cube, f"kb_bp{i}", ang + 60.0, 44.0, 5.15, 6.38, y0 + 0.04, y1 + 0.12, bump_t, segs=3, tilt_x=-6.0, swell_mid=0.22)

    # === 2. WYVERN LINE: Smooth Circular Dragon Shield + Tornado Wyvern's FLOATING 16-Seg Free-Spin Outer Ring! ===
    elif key in ("wyvern_armed_massive", "wild_wyvern_vertical_orbit", "tornado_wyvern_4glaive_atomic"):
        is_tornado = key == "tornado_wyvern_4glaive_atomic"
        is_single = key == "wyvern_armed_massive"
        y0 = 3.24 if is_single else 3.88
        y1 = 4.52 if is_single else 4.88
        smooth_ring(layer, cube, "wy_in", 12, 2.65, 4.25, y_bot, y_mid + 0.08, "layer_primary", chamfer=True)
        for i, ang in enumerate((0, 180)):
            pointed_spike(layer, cube, f"wy_hd{i}", ang, 2.15, 5.05, 1.32, y0, y1 + 0.10, "layer_accent", tip_tile="layer_edge", pitch=-6.0, tiers=3)
        if is_tornado:
            # ICONIC SEPARATE FLOATING 16-SEGMENT CIRCULAR FREE-SPIN OUTER RING + 6 Swept Fins!
            smooth_ring(layer, cube, "tw_fr", 16, 4.78, 5.75, 3.52, 4.68, "layer_accent", chamfer=True, bevel_tile="layer_edge")
            for i in range(6):
                swept_blade(layer, cube, f"tw_fn{i}", i * 60.0, [(4.95, 0.0, 0.56, 0.85), (5.95, -16.0, 0.42, 0.78), (6.52, -28.0, 0.18, 0.54)], 3.68, 4.82, "layer_edge", pitch_start=-6.0, pitch_end=-12.0, roll_deg=18.0)
        else:
            n_w = 6 if key == "wild_wyvern_vertical_orbit" else 4
            for i in range(n_w):
                curved_arc(layer, cube, f"wy_df{i}", i * (360.0 / n_w), 48.0, 4.15, 5.68, y0 + 0.06, y1, "layer_edge" if i % 2 == 0 else "sticker_stripe", segs=3, tilt_x=-7.0)

    # === 3. UNICORN LINE: Smooth 16-Segment Circular Shield + Twin Tapered Spiraled Unicorn Horns! ===
    elif key in ("unicorn_ring_defense", "unlock_unicorn_down_needle"):
        is_single = key == "unicorn_ring_defense"
        y0 = 3.24 if is_single else 3.88
        y1 = 4.52 if is_single else 4.88
        smooth_ring(layer, cube, "un_r", 16, 3.25, 4.78, y_bot, y_mid + 0.08, "layer_primary", chamfer=True)
        for i, ang in enumerate((0, 180)):
            curved_arc(layer, cube, f"un_cr{i}", ang, 64.0, 3.45, 5.15, y0, y1, "layer_accent", segs=4, tilt_x=-6.0)
            pointed_spike(layer, cube, f"un_hn{i}", ang, 2.95, 6.72, 0.88, y0 + 0.12, y1 + 0.22, "layer_edge", tip_tile="layer_metal", pitch=-10.0, tiers=4)

    # === 4. EVIL-EYE LINE: Smooth Coiled Twin Ouroboros Serpent Ring + 4 Faceted Crimson Eye Gems! ===
    elif key in ("evil_eye_wing_needle", "exceed_evil_eye_gravity_atomic"):
        is_single = key == "evil_eye_wing_needle"
        y0 = 3.24 if is_single else 3.88
        y1 = 4.52 if is_single else 4.88
        smooth_ring(layer, cube, "ee_cl", 16, 3.35, 4.92, y_bot, y_mid + 0.10, "layer_primary", chamfer=True)
        for i in range(4):
            ang = i * 90.0
            curved_arc(layer, cube, f"ee_sc{i}", ang + 22.0, 62.0, 4.15, 5.65, y0, y1, "chain_metal", segs=4, tilt_x=-5.0)
            gx, gz = _polar(4.35, ang)
            geodesic_orb(layer, cube, f"ee_ey{i}", gx, y1 + 0.04, gz, 0.56, "eye_gem")

    # === 5. QUAD QUETZALCOATL: 4 Swept Feathered Jade & Gold Mayan Serpent Shields! ===
    elif key == "quad_quetzalcoatl_jerk_press":
        smooth_ring(layer, cube, "qq_r", 12, 3.15, 4.55, y_bot, y_mid + 0.08, "layer_primary", chamfer=True)
        for i in range(4):
            ang = i * 90.0
            swept_blade(layer, cube, f"qq_pl{i}", ang, [(2.45, 0.0, 1.05, 0.92), (4.15, -14.0, 1.12, 0.96), (5.65, -26.0, 0.62, 0.80)], 3.88, 4.92, "layer_accent", edge_tile="layer_edge", pitch_start=-7.0, pitch_end=-13.0, roll_deg=18.0)
            pointed_spike(layer, cube, f"qq_gd{i}", ang - 4.0, 3.45, 6.22, 0.72, 4.18, 5.06, "layer_edge", pitch=-11.0, tiers=2)

    # === 6. ACID ANUBIS: Smooth 16-Seg Cobalt Wall + Sculpted Egyptian Jackal Ears! ===
    elif key == "acid_anubis_yell_orbit":
        smooth_ring(layer, cube, "aa_w", 16, 3.45, 5.05, y_bot, y_mid + 0.12, "layer_primary", chamfer=True)
        for i, ang in enumerate((0, 180)):
            curved_arc(layer, cube, f"aa_mk{i}", ang, 78.0, 3.45, 5.45, 3.90, 4.92, "layer_accent", segs=4, tilt_x=-5.0)
            for sgn in (-1, 1):
                pointed_spike(layer, cube, f"aa_er{i}_{sgn}", ang + sgn * 24.0, 3.05, 6.08, 0.65, 4.12, 5.14, "layer_edge", pitch=-8.0, tiers=3)

    # === 7. BALDUR: Heavy Pure-Gold Chamfered Octagonal Fortress + 8 Curved Bumper Pads! ===
    elif key == "baldur_bumper_bite":
        smooth_ring(layer, cube, "bd_r", 16, 3.25, 4.92, y_bot, y_mid + 0.12, "layer_primary", chamfer=True, bevel_tile="layer_edge")
        for i in range(8):
            ang = i * 45.0
            curved_arc(layer, cube, f"bd_bm{i}", ang, 34.0, 4.25, 5.88, 3.88, 4.94, "chain_metal" if i % 2 == 0 else "layer_accent", segs=3, tilt_x=-5.0, swell_mid=0.18)

    # === 8. KREIS SATAN: 5 TRUE CIRCULAR 12-SIDED NEON-GREEN ROLLER WHEELS IN CURVED DEMON SOCKETS! ===
    elif key == "kreis_satan_2glaive_loop":
        smooth_ring(layer, cube, "ks_r", 15, 3.05, 4.55, y_bot, y_mid + 0.08, "layer_primary", chamfer=True)
        for i in range(5):
            ang = i * 72.0
            curved_arc(layer, cube, f"ks_sk{i}", ang, 46.0, 3.65, 4.95, 3.88, 4.94, "layer_edge", segs=3, tilt_x=-6.0)
            rx, rz = _polar(5.55, ang)
            roller_wheel(layer, cube, f"ks_rl{i}", rx, 4.22, rz, radius=0.92, height=1.42, tile="roller_neon", hub_tile="layer_metal", base_yaw=ang)

    # === 9. BLAST JINNIUS: 4 Sweeping Steeply-Lifted Turquoise/Gold Cyclone Wall Vanes! ===
    elif key == "blast_jinnius_5glaive_guard":
        smooth_ring(layer, cube, "bj_r", 16, 3.15, 4.72, y_bot, y_mid + 0.08, "layer_primary", chamfer=True)
        for i in range(4):
            ang = i * 90.0
            swept_blade(layer, cube, f"bj_vn{i}", ang, [(2.65, 0.0, 1.15, 0.94), (4.35, -18.0, 1.18, 1.00), (5.95, -36.0, 0.65, 0.85)], 4.02, 5.18, "roller_neon", edge_tile="layer_edge", pitch_start=-14.0, pitch_end=-22.0, roll_deg=22.0)

    # === 10. ARC BAHAMUT: LEFT-SPIN Ultra-Smooth 20-Seg Obsidian-Crimson Coiled Dragon Wall! ===
    elif key == "arc_bahamut_2bump_atomic":
        smooth_ring(layer, cube, "ab_w", 20, 3.45, 5.45, y_bot, y_mid + 0.14, "layer_primary", chamfer=True, bevel_tile="layer_accent")
        for i in range(6):
            ang = i * 60.0
            curved_arc(layer, cube, f"ab_sc{i}", ang + 15.0, 48.0, 4.35, 5.88, 3.94, 4.96, "layer_accent" if i % 2 == 0 else "chain_metal", segs=3, tilt_x=-5.0)
            gx, gz = _polar(4.45, ang)
            geodesic_orb(layer, cube, f"ab_gm{i}", gx, 4.92, gz, 0.36, "eye_gem")
        for i, ang in enumerate((0, 180)):
            swept_blade(layer, cube, f"ab_hd{i}", ang, [(2.35, 0.0, 0.92, 0.92), (3.85, 16.0, 0.88, 0.94), (5.15, 30.0, 0.44, 0.72)], 4.10, 5.10, "layer_accent", edge_tile="layer_edge", pitch_start=-5.0, pitch_end=-12.0, roll_deg=16.0, spin_dir=-1)

    # === 11. SHELTER REGULUS: Radiant Golden Curved Lion Mane + 4 Tapered Crimson Retractable Claws! ===
    elif key == "shelter_regulus_5star_tower":
        smooth_ring(layer, cube, "sr_r", 16, 3.15, 4.78, y_bot, y_mid + 0.10, "layer_primary", chamfer=True, bevel_tile="layer_edge")
        for i in range(8):
            ang = i * 45.0
            pointed_spike(layer, cube, f"sr_mn{i}", ang, 3.15, 5.65, 0.78, 3.92, 4.96, "layer_edge" if i % 2 == 0 else "sticker_stripe", pitch=-8.0, tiers=2)
        for i in range(4):
            pointed_spike(layer, cube, f"sr_cl{i}", i * 90.0 + 45.0, 4.15, 6.42, 0.75, 3.74, 4.96, "layer_accent", tip_tile="layer_edge", pitch=-8.0, tiers=3)

    # === 12. ORICHALCUM & SHADOW ORICHALCUM: Chiseled Hexagonal Chrome/Obsidian Lock Ring + 6 Diamond Latches! ===
    elif key in ("orichalcum_outer_octa", "shadow_orichalcum_aero_bite"):
        smooth_ring(layer, cube, "or_hx", 12, 3.25, 5.05, y_bot, y_mid + 0.14, "layer_metal", chamfer=True, bevel_tile="layer_primary")
        for i in range(6):
            ang = i * 60.0
            curved_arc(layer, cube, f"or_pl{i}", ang, 46.0, 3.85, 5.65, 3.94, 4.96, "layer_accent" if i % 2 == 0 else "layer_primary", segs=3, tilt_x=-5.0)
            pointed_spike(layer, cube, f"or_lk{i}", ang, 4.15, 6.32, 0.68, 4.22, 5.16, "layer_edge", tip_tile="layer_metal", pitch=-8.0, tiers=2)

    # === 13. EMPEROR FORNEUS: Smooth 16-Seg Shark Fortress Studded with 12 Tapered Steel Shark-Fin Blades! ===
    elif key == "emperor_forneus_0_yard":
        smooth_ring(layer, cube, "ef_r", 16, 3.35, 5.05, y_bot, y_mid + 0.12, "layer_primary", chamfer=True)
        for i in range(12):
            ang = i * 30.0
            pointed_spike(layer, cube, f"ef_fn{i}", ang, 3.85, 6.22, 0.56, 3.82, 4.98, "layer_metal" if i % 2 == 0 else "layer_accent", tip_tile="layer_edge", pitch=-9.0, tiers=2)
        for i, ang in enumerate((0, 180)):
            swept_blade(layer, cube, f"ef_sh{i}", ang, [(2.25, 0.0, 1.05, 0.94), (3.85, -8.0, 0.95, 0.96), (5.35, -16.0, 0.45, 0.78)], 4.22, 5.20, "layer_metal", edge_tile="layer_edge", pitch_start=-5.0, pitch_end=-12.0, roll_deg=14.0)

    # === 14. REVIVE / DEAD / PERFECT PHOENIX: Smooth 16-Seg Core + FLOATING 16-Seg Beveled Armor Ring + Swept Flame Wings! ===
    elif key in ("revive_phoenix_10_friction", "dead_phoenix_0_atomic", "perfect_phoenix_0_atomic"):
        is_dead = key == "dead_phoenix_0_atomic"
        is_perfect = key == "perfect_phoenix_0_atomic"
        smooth_ring(layer, cube, "px_in", 12, 1.95, 3.65, y_bot, y_top, "layer_primary", chamfer=True, bevel_tile="layer_edge")
        for i, ang in enumerate((0, 180)):
            pointed_spike(layer, cube, f"px_bd{i}", ang, 1.95, 4.15, 0.95, 4.22, 5.18, "layer_edge", pitch=-6.0, tiers=2)
        # Floating detachable 16-segment beveled circular outer Phoenix Armor Ring!
        armor_t = "layer_metal" if (is_dead or is_perfect) else "layer_accent"
        trim_t = "layer_accent" if (is_dead or is_perfect) else "layer_edge"
        smooth_ring(layer, cube, "px_arm", 16, 4.42, 5.75, 3.56, 4.92, armor_t, chamfer=True, bevel_tile=trim_t)
        n_wg = 8 if (is_dead or is_perfect) else 4
        for i in range(n_wg):
            ang = i * (360.0 / n_wg)
            use_t = trim_t if (i % 2 == 0 or not is_perfect) else "layer_edge"
            swept_blade(layer, cube, f"px_wg{i}", ang, [(4.55, 0.0, 0.72, 0.88), (5.75, -14.0, 0.56, 0.82), (6.72, -26.0, 0.22, 0.56)], 3.92, 5.20, use_t, edge_tile="layer_edge", pitch_start=-7.0, pitch_end=-14.0, roll_deg=18.0)

    # === 15. ORB EGIS: Smooth 16-Seg Medusa Shield Ring Studded with 6 TRUE 3-AXIS FACETED STEEL ORBS! ===
    elif key == "orb_egis_outer_quest":
        smooth_ring(layer, cube, "oe_r", 16, 3.15, 4.75, y_bot, y_mid + 0.10, "layer_primary", chamfer=True, bevel_tile="layer_accent")
        for i in range(6):
            ang = i * 60.0
            curved_arc(layer, cube, f"oe_cr{i}", ang, 38.0, 3.65, 5.15, 4.15, 5.08, "layer_edge", segs=3, tilt_x=-5.0)
            ox, oz = _polar(5.12, ang + 30.0)
            geodesic_orb(layer, cube, f"oe_ob{i}", ox, 4.30, oz, 0.84, "layer_metal")

    # === 16. DRACIEL SHIELD: Classic Chamfered 4-Sided Diamond Turtle Shield + 4 Tapered Turtle Points + 4 Steel Spheres! ===
    elif key == "draciel_shield_central_press":
        smooth_ring(layer, cube, "dr_sq", 4, 3.25, 5.15, y_bot, y_mid + 0.14, "layer_primary", chamfer=True, bevel_tile="layer_accent", w_scale=1.08)
        for i in range(4):
            ang = i * 90.0
            pointed_spike(layer, cube, f"dr_pt{i}", ang, 3.15, 6.08, 1.32, 3.90, 4.98, "layer_accent", tip_tile="layer_edge", pitch=-7.0, tiers=3)
            bx, bz = _polar(5.38, ang + 45.0)
            geodesic_orb(layer, cube, f"dr_bl{i}", bx, 4.32, bz, 0.82, "layer_metal")

    # === 17. GARGOYLE: Chiseled Granite Octagon + 4 Curved Sweeping Folded Stone Wings! ===
    elif key == "gargoyle_8_massive":
        smooth_ring(layer, cube, "gg_r", 16, 3.25, 4.98, y_bot, y_mid + 0.14, "layer_primary", chamfer=True)
        for i in range(4):
            ang = i * 90.0
            swept_blade(layer, cube, f"gg_wg{i}", ang, [(2.85, 0.0, 1.15, 0.94), (4.55, -16.0, 1.05, 0.96), (6.05, -30.0, 0.48, 0.78)], 3.88, 5.08, "layer_metal" if i % 2 == 0 else "layer_accent", edge_tile="layer_edge", pitch_start=-8.0, pitch_end=-15.0, roll_deg=18.0)
            pointed_spike(layer, cube, f"gg_cl{i}", ang + 45.0, 4.15, 6.28, 0.65, 4.22, 5.18, "layer_edge", pitch=-10.0, tiers=2)

    # === 18. KRAKEN: Deep-Sea Smooth Ring Wrapped in 6 S-Curved Coiling Tentacles + Spherical Pearl Studs! ===
    elif key == "kraken_11_prevail":
        smooth_ring(layer, cube, "kr_r", 16, 3.15, 4.82, y_bot, y_mid + 0.10, "layer_primary", chamfer=True)
        for i in range(6):
            ang = i * 60.0
            swept_blade(layer, cube, f"kr_tn{i}", ang, [(2.85, 0.0, 0.88, 0.90), (4.45, -18.0, 0.78, 0.90), (5.92, -34.0, 0.34, 0.68)], 3.88, 4.96, "layer_accent", edge_tile="layer_edge", pitch_start=-6.0, pitch_end=-12.0, roll_deg=18.0)
            px, pz = _polar(5.05, ang - 22.0)
            geodesic_orb(layer, cube, f"kr_pl{i}", px, 4.78, pz, 0.42, "layer_edge")

    # === 19. SPHINX: Golden Chamfered Stepped Pyramid Shield + Curved Lapis Nemes Arches! ===
    elif key == "sphinx_4_keep":
        smooth_ring(layer, cube, "sp_r", 16, 3.25, 4.95, y_bot, y_mid + 0.12, "layer_primary", chamfer=True, bevel_tile="layer_edge")
        for i in range(4):
            curved_arc(layer, cube, f"sp_st{i}", i * 90.0, 58.0, 3.65, 5.75, 3.90, 4.98, "layer_edge" if i % 2 == 0 else "layer_accent", segs=4, tilt_x=-6.0)
        for i, ang in enumerate((0, 180)):
            pointed_spike(layer, cube, f"sp_cr{i}", ang, 2.35, 5.65, 1.15, 4.25, 5.20, "layer_metal", tip_tile="layer_edge", pitch=-6.0, tiers=3)

    # === 20. MORRIGNA: Smooth Obsidian-Violet Ring Wrapped in 6 Layered Curved Raven Feathers! ===
    elif key == "morrigna_7_defense":
        smooth_ring(layer, cube, "mr_r", 16, 3.25, 4.88, y_bot, y_mid + 0.12, "layer_primary", chamfer=True)
        for i in range(6):
            ang = i * 60.0
            swept_blade(layer, cube, f"mr_ft{i}", ang, [(2.85, 0.0, 0.94, 0.92), (4.55, -15.0, 0.88, 0.94), (6.18, -28.0, 0.34, 0.68)], 3.88, 5.02, "layer_accent" if i % 2 == 0 else "layer_metal", edge_tile="layer_edge", pitch_start=-7.0, pitch_end=-14.0, roll_deg=18.0)

    # === 21. ORPHEUS: Golden Lyre-Arch Harmonic Shield + Sapphire Curved Acoustic Rings! ===
    elif key == "orpheus_armed_defense":
        smooth_ring(layer, cube, "op_r", 16, 3.15, 4.82, y_bot, y_mid + 0.10, "layer_primary", chamfer=True)
        for i, ang in enumerate((0, 180)):
            curved_arc(layer, cube, f"op_ly{i}", ang, 76.0, 3.55, 5.75, 3.90, 4.98, "layer_edge", segs=5, tilt_x=-6.0, swell_mid=0.22)
        for i, ang in enumerate((90, 270)):
            curved_arc(layer, cube, f"op_st{i}", ang, 54.0, 3.95, 5.45, 3.88, 4.90, "layer_accent", segs=3, tilt_x=-5.0)

    # === 22. TYPHON: Heavy Cobalt & Amber Smooth Storm-Titan Shield + 4 Swept Tempest Vanes! ===
    elif key == "typhon_4_defense":
        smooth_ring(layer, cube, "tp_r", 16, 3.25, 4.98, y_bot, y_mid + 0.14, "layer_primary", chamfer=True, bevel_tile="layer_metal")
        for i in range(4):
            ang = i * 90.0
            swept_blade(layer, cube, f"tp_vn{i}", ang, [(2.85, 0.0, 1.08, 0.94), (4.65, -16.0, 0.98, 0.96), (6.22, -30.0, 0.42, 0.74)], 3.88, 5.06, "layer_accent" if i % 2 == 0 else "layer_metal", edge_tile="layer_edge", pitch_start=-7.0, pitch_end=-14.0, roll_deg=18.0)
    else:
        raise ValueError(f"Unknown defense model key: {key}")

    return layer, emblem
