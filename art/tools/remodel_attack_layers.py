"""Ultra-accurate anime 3D sculpted Energy Layers for all 35 Attack-Type Beyblades.

Uses swept curved knife-edged blades, tapered triangular sword/spear tips, chamfered inner rings,
and 3-axis beveled contact surfaces from anime_shapes.py — ZERO blocky rectangles!
"""

from __future__ import annotations

import math
from typing import Any, Callable

from anime_shapes import (
    beveled_core_and_emblem,
    curved_arc,
    pointed_spike,
    smooth_ring,
    swept_blade,
)


def _sculpt_valkyrie_wing(
    layer: list[dict[str, Any]],
    cube: Callable[..., dict[str, Any]],
    prefix: str,
    ang: float,
    y0: float,
    y1: float,
    main_tile: str,
    accent_tile: str,
    edge_tile: str,
    reach: float = 6.55,
    extra_v_ridge: bool = True,
) -> None:
    """Signature anime Valkyrie 3-wing swept V-blade with curved tapered trailing edge + stepped V-crest."""
    s = reach / 6.55
    # Swept curved blue/cobalt primary wing tapering to a razor slash tip
    swept_blade(
        layer, cube, f"{prefix}_w{int(ang)}", ang,
        [
            (2.05, 0.0, 1.35, 0.96),
            (3.45 * s, -9.0, 1.48, 1.00),
            (4.95 * s, -19.0, 1.15, 0.90),
            (6.25 * s, -29.0, 0.58, 0.72),
            (reach, -36.0, 0.24, 0.50),
        ],
        y0, y1, main_tile, edge_tile=edge_tile, pitch_start=-5.0, pitch_end=-15.0, roll_deg=18.0, spin_dir=1,
    )
    # Raised cyan/crimson feathered inner V-edge running along the leading curve
    swept_blade(
        layer, cube, f"{prefix}_a{int(ang)}", ang,
        [
            (2.35, 10.0, 0.65, 0.85),
            (3.85 * s, 2.0, 0.72, 0.92),
            (5.35 * s, -8.0, 0.45, 0.78),
        ],
        y0 + 0.16, y1 + 0.18, accent_tile, edge_tile=edge_tile, pitch_start=-6.0, pitch_end=-13.0, roll_deg=22.0, spin_dir=1,
    )
    if extra_v_ridge:
        # Sharp tapered golden V-crest spine pointing forward
        pointed_spike(layer, cube, f"{prefix}_v{int(ang)}", ang - 4.0, 2.15, 5.15 * s, 0.48, y1 - 0.12, y1 + 0.34, edge_tile, pitch=-8.0, tiers=3)


def _sculpt_xcalibur_sword(
    layer: list[dict[str, Any]],
    cube: Callable[..., dict[str, Any]],
    prefix: str,
    y0: float,
    y1: float,
    blade_tile: str,
    guard_tile: str,
    gem_tile: str,
    reach: float = 8.45,
    width: float = 2.05,
) -> None:
    """Signature Xcalibur broadsword: tapered diamond-beveled central blade, curved shield flanks, angled crossguard & pommel."""
    # Curved beveled crimson/blue circular-shield flanks wrapping both sides of the sword!
    curved_arc(layer, cube, f"{prefix}_flL", 90.0, 118.0, 2.45, 4.95, y0 - 0.08, y1 - 0.10, "layer_primary", segs=5, tilt_x=-5.0, taper_ends=True)
    curved_arc(layer, cube, f"{prefix}_flR", 270.0, 118.0, 2.45, 4.95, y0 - 0.08, y1 - 0.10, "layer_primary", segs=5, tilt_x=-5.0, taper_ends=True)
    # Angled golden crossguard wings sweeping slightly backward from the hilt
    swept_blade(layer, cube, f"{prefix}_cgL", 0.0, [(2.0, 48.0, 0.62, 1.0), (3.8, 66.0, 0.56, 0.90), (5.3, 76.0, 0.24, 0.65)], y0 + 0.06, y1 + 0.18, guard_tile, pitch_start=-4.0, pitch_end=-10.0, roll_deg=14.0, spin_dir=1)
    swept_blade(layer, cube, f"{prefix}_cgR", 0.0, [(2.0, 48.0, 0.62, 1.0), (3.8, 66.0, 0.56, 0.90), (5.3, 76.0, 0.24, 0.65)], y0 + 0.06, y1 + 0.18, guard_tile, pitch_start=-4.0, pitch_end=-10.0, roll_deg=14.0, spin_dir=-1)
    # Multi-tier tapered diamond-pointed steel broadsword blade jutting straight forward at 0 deg!
    pointed_spike(layer, cube, f"{prefix}_bld", 0.0, 1.95, reach, width * 0.68, y0 + 0.04, y1 + 0.14, blade_tile, tip_tile="layer_metal", pitch=-4.0, tiers=5)
    # Raised golden sword fuller ridge + jewel centerpiece
    pointed_spike(layer, cube, f"{prefix}_flr", 0.0, 2.15, reach - 0.95, width * 0.24, y1 - 0.02, y1 + 0.34, guard_tile, tip_tile=gem_tile, pitch=-6.0, tiers=3)
    # Tapered ornate hilt & diamond pommel jewel at 180 deg!
    pointed_spike(layer, cube, f"{prefix}_hlt", 180.0, 2.05, 5.55, 0.85, y0 + 0.06, y1 + 0.10, guard_tile, tip_tile=gem_tile, pitch=-4.0, tiers=3)


def _sculpt_longinus_dragon(
    layer: list[dict[str, Any]],
    cube: Callable[..., dict[str, Any]],
    prefix: str,
    ang: float,
    y0: float,
    y1: float,
    head_tile: str,
    crest_tile: str,
    eye_tile: str,
    bloody_fangs: bool = False,
) -> None:
    """Signature LEFT-SPIN S-curved metallic chrome Longinus dragon head + upward-sweeping uppercut jaw!"""
    # S-curved left-spin metal dragon neck & aggressive upper-attack jaw
    swept_blade(
        layer, cube, f"{prefix}_dr{int(ang)}", ang,
        [
            (2.05, 0.0, 1.15, 0.96),
            (3.45, 11.0, 1.25, 1.04),
            (4.95, 22.0, 0.95, 0.94),
            (6.48, 33.0, 0.44, 0.72),
        ],
        y0, y1 + 0.08, head_tile, edge_tile="layer_metal", pitch_start=-7.0, pitch_end=-18.0, roll_deg=20.0, spin_dir=-1,
    )
    # Swept icy-cyan / crimson dragon horn crest rising backward over the brow
    swept_blade(
        layer, cube, f"{prefix}_cr{int(ang)}", ang,
        [
            (2.45, -6.0, 0.52, 0.85),
            (4.15, 6.0, 0.42, 0.80),
            (5.55, 16.0, 0.22, 0.62),
        ],
        y1 - 0.10, y1 + 0.34, crest_tile, edge_tile=eye_tile, pitch_start=-4.0, pitch_end=-14.0, roll_deg=18.0, spin_dir=-1,
    )
    if bloody_fangs:
        pointed_spike(layer, cube, f"{prefix}_bf{int(ang)}", ang + 42.0, 4.25, 6.65, 0.56, y0 - 0.08, y1 - 0.02, "layer_accent", tip_tile="layer_metal", pitch=-14.0, tiers=2)


def _sculpt_scythe(
    layer: list[dict[str, Any]],
    cube: Callable[..., dict[str, Any]],
    prefix: str,
    ang: float,
    y0: float,
    y1: float,
    spine_tile: str,
    blade_tile: str,
    edge_tile: str,
) -> None:
    """Signature Deathscyther sweeping hooked crescent moon reaper scythe curving around open hollow space!"""
    # Deeply curved sweeping Grim Reaper scythe arc tapering to a needle-sharp hook!
    swept_blade(
        layer, cube, f"{prefix}_sc{int(ang)}", ang,
        [
            (2.05, 0.0, 1.15, 0.96),
            (3.45, -14.0, 1.24, 1.00),
            (4.75, -34.0, 1.12, 0.96),
            (5.55, -56.0, 0.80, 0.86),
            (5.25, -76.0, 0.34, 0.64),
        ],
        y0, y1, blade_tile, edge_tile=edge_tile, pitch_start=-4.0, pitch_end=-10.0, roll_deg=0.0, spin_dir=1,
    )
    # Dark obsidian scythe spine backing connecting cleanly to the inner ring
    curved_arc(layer, cube, f"{prefix}_bk{int(ang)}", ang - 32.0, 56.0, 2.85, 4.45, y0 - 0.06, y1 - 0.08, spine_tile, segs=4, tilt_x=-5.0, taper_ends=True)


def build_anime_attack_layer_cubes(spec: dict[str, Any], cube: Callable[..., dict[str, Any]]) -> tuple[list[dict[str, Any]], list[dict[str, Any]]]:
    """Build ultra-accurate non-box sculpted Energy Layers for all 35 Attack-Type Beyblades."""
    key = spec["id"]
    layer, emblem, y_bot, y_mid, y_top = beveled_core_and_emblem(spec, cube)

    # === 1. VALKYRIE LINE (6 iconic 3-wing swept V-blade evolutions!) ===
    if key == "valkyrie_wing_accel":
        for ang in (0, 120, 240):
            _sculpt_valkyrie_wing(layer, cube, "vw", ang, 3.22, 4.52, "layer_primary", "layer_accent", "layer_edge", reach=6.35)
    elif key == "victory_valkyrie_boost_variable":
        for ang in (0, 120, 240):
            curved_arc(layer, cube, f"vv_lo{ang}", ang - 18.0, 56.0, 2.35, 4.95, y_bot, y_mid, "layer_primary", segs=3, tilt_x=-4.0)
            _sculpt_valkyrie_wing(layer, cube, "vv", ang, 3.92, 4.90, "layer_primary", "layer_accent", "layer_edge", reach=6.62)
    elif key == "god_valkyrie_6vortex_reboot":
        smooth_ring(layer, cube, "gv_in", 12, 2.15, 3.45, y_bot, y_mid, "layer_primary", chamfer=False)
        for ang in (0, 120, 240):
            _sculpt_valkyrie_wing(layer, cube, "gv", ang, 3.92, 4.90, "layer_primary", "layer_accent", "layer_edge", reach=6.72)
            # Iconic curved spring-bound outer blue-white rubber blades!
            curved_arc(layer, cube, f"gv_bd{ang}", ang + 34.0, 38.0, 4.35, 5.75, 3.55, 4.65, "sticker_stripe", segs=3, tilt_x=-8.0)
    elif key == "strike_god_valkyrie_6vortex_ultimate_reboot":
        smooth_ring(layer, cube, "sg_in", 12, 2.15, 3.55, y_bot, y_mid, "layer_primary", chamfer=False)
        for ang in (0, 120, 240):
            _sculpt_valkyrie_wing(layer, cube, "sg", ang, 3.92, 4.92, "layer_primary", "layer_accent", "layer_edge", reach=6.88)
            pointed_spike(layer, cube, f"sg_st{ang}", ang - 44.0, 3.95, 6.55, 0.62, 3.62, 4.82, "layer_accent", tip_tile="layer_edge", pitch=-10.0, tiers=2)
    elif key == "winning_valkyrie_12_volcanic":
        for ang in (0, 120, 240):
            curved_arc(layer, cube, f"wv_lo{ang}", ang - 18.0, 62.0, 2.35, 5.15, y_bot, y_mid, "layer_primary", segs=3, tilt_x=-5.0)
            _sculpt_valkyrie_wing(layer, cube, "wv", ang, 3.94, 4.92, "layer_metal", "layer_accent", "layer_edge", reach=6.92)
    elif key == "cho_z_valkyrie_zenith_evolution":
        smooth_ring(layer, cube, "cz_in", 12, 2.15, 3.65, y_bot, y_mid, "layer_primary", chamfer=False)
        for ang in (0, 120, 240):
            _sculpt_valkyrie_wing(layer, cube, "cz", ang, 3.94, 4.94, "layer_primary", "layer_metal", "layer_edge", reach=7.05)
            # Iconic pop-out scarlet Cho-Z Awakening stopper wings nestled cleanly into the wing roots!
            curved_arc(layer, cube, f"cz_aw{ang}", ang + 34.0, 44.0, 3.65, 5.75, 3.68, 4.76, "layer_accent", segs=4, tilt_x=-6.0)

    # === 2. XCALIBUR LINE (4 unmistakable tapered steel broadsword evolutions!) ===
    elif key == "xcalibur_force_xtreme":
        _sculpt_xcalibur_sword(layer, cube, "xc", 3.24, 4.54, "layer_metal", "layer_accent", "eye_gem", reach=8.05, width=1.95)
    elif key == "xeno_xcalibur_magnum_impact":
        smooth_ring(layer, cube, "xx_in", 12, 2.25, 3.85, y_bot, y_mid, "layer_primary", chamfer=False)
        for ang in (90, 270):
            curved_arc(layer, cube, f"xx_sh{ang}", ang - 28.0, 56.0, 3.55, 5.55, 3.40, 4.66, "layer_primary", segs=4, tilt_x=-7.0)
            curved_arc(layer, cube, f"xx_tr{ang}", ang - 20.0, 40.0, 4.45, 5.95, 4.10, 4.92, "layer_accent", segs=3, tilt_x=-5.0)
        _sculpt_xcalibur_sword(layer, cube, "xx", 3.45, 4.88, "layer_metal", "layer_accent", "eye_gem", reach=8.55, width=2.20)
    elif key == "sieg_xcalibur_1_iron":
        _sculpt_xcalibur_sword(layer, cube, "sx", 3.45, 4.96, "layer_metal", "layer_edge", "eye_gem", reach=8.75, width=2.35)
    elif key == "buster_xcalibur_1dash_sword":
        _sculpt_xcalibur_sword(layer, cube, "bx", 3.45, 5.04, "layer_metal", "layer_edge", "eye_gem", reach=9.35, width=2.55)

    # === 3. LONGINUS LINE (3 iconic LEFT-SPIN chrome metal dragon evolutions!) ===
    elif key == "lost_longinus_nine_spiral":
        smooth_ring(layer, cube, "ll_in", 12, 2.15, 3.65, y_bot, y_mid, "layer_primary", chamfer=False)
        for ang in (0, 180):
            curved_arc(layer, cube, f"ll_lo{ang}", ang + 22.0, 74.0, 2.35, 5.15, y_bot, y_mid, "layer_primary", segs=4, tilt_x=-5.0)
            curved_arc(layer, cube, f"ll_cr{ang}", ang - 48.0, 52.0, 3.85, 5.85, 3.82, 4.86, "layer_edge", segs=4, tilt_x=6.0)
            _sculpt_longinus_dragon(layer, cube, "ll", ang, 3.92, 4.90, "layer_metal", "layer_accent", "eye_gem")
    elif key == "nightmare_longinus_destroy":
        smooth_ring(layer, cube, "nl_r", 12, 2.15, 3.65, y_bot, y_mid, "layer_primary", chamfer=False)
        for i, ang in enumerate((0, 90, 180, 270)):
            _sculpt_longinus_dragon(layer, cube, f"nl{i}", ang, 3.92, 4.92, "layer_metal" if i % 2 == 0 else "layer_edge", "layer_accent", "eye_gem")
    elif key == "bloody_longinus_13_jolt":
        smooth_ring(layer, cube, "bl_r", 12, 2.15, 3.75, y_bot, y_mid, "layer_primary", chamfer=False)
        for i, ang in enumerate((0, 90, 180, 270)):
            _sculpt_longinus_dragon(layer, cube, f"bl{i}", ang, 3.94, 4.92, "layer_metal", "layer_edge" if i % 2 == 1 else "layer_accent", "eye_gem", bloody_fangs=True)

    # === 4. DEATHSCYTHER LINE (3 sweeping crescent moon Grim Reaper scythes!) ===
    elif key == "deathscyther_oval_accel":
        smooth_ring(layer, cube, "ds_in", 12, 2.20, 3.75, y_bot, y_mid, "layer_primary", chamfer=False)
        for ang in (0, 180):
            curved_arc(layer, cube, f"ds_rib{ang}", ang + 56.0, 48.0, 3.60, 5.20, 3.35, 4.35, "layer_accent", segs=3, tilt_x=-7.0)
            _sculpt_scythe(layer, cube, "ds", ang, 3.22, 4.50, "layer_primary", "layer_accent", "layer_edge")
    elif key == "dark_deathscyther_force_jaggy":
        smooth_ring(layer, cube, "dd_r", 12, 2.25, 3.85, y_bot, y_mid, "layer_primary", chamfer=False)
        for ang in (0, 180):
            _sculpt_scythe(layer, cube, "dd", ang, 3.92, 4.90, "layer_primary", "layer_accent", "layer_edge")
            curved_arc(layer, cube, f"dd_cl{ang}", ang + 62.0, 48.0, 3.75, 5.25, 3.55, 4.58, "sticker_stripe", segs=3, tilt_x=-8.0)
    elif key == "killer_deathscyther_2vortex_hunter":
        smooth_ring(layer, cube, "kd_r", 12, 2.25, 3.95, y_bot, y_mid, "layer_primary", chamfer=False)
        for ang in (0, 180):
            _sculpt_scythe(layer, cube, "kd", ang, 3.92, 4.92, "layer_primary", "layer_accent", "layer_edge")
            # Hinged double-strike metallic scythe sub-blade!
            swept_blade(layer, cube, f"kd_h{ang}", ang + 50.0, [(3.2, 0.0, 0.72, 0.85), (4.8, -18.0, 0.62, 0.82), (6.0, -34.0, 0.28, 0.62)], 3.65, 4.78, "layer_metal", edge_tile="layer_edge", pitch_start=-6.0, pitch_end=-14.0, roll_deg=20.0)

    # === 5. ODIN LINE (Twin Tapered Gungnir Spears + Swept Norse Winged Helm!) ===
    elif key in ("odin_central_blow", "obelisk_odin_triple_xtreme"):
        is_ob = key == "obelisk_odin_triple_xtreme"
        y0_w = 3.92 if is_ob else 3.22
        y1_w = 4.88 if is_ob else 4.50
        smooth_ring(layer, cube, "od_r", 12, 2.25, 4.25, y_bot, y_mid, "layer_primary", chamfer=is_ob)
        for i, ang in enumerate((0, 180)):
            pointed_spike(layer, cube, f"od_sp{i}", ang, 2.15, 6.75 if is_ob else 6.35, 1.28, y0_w, y1_w, "layer_accent" if is_ob else "layer_primary", tip_tile="layer_edge", pitch=-7.0, tiers=4)
            # Swept winged Norse helmet plumes on both flanks
            curved_arc(layer, cube, f"od_wg{i}", ang + 90.0, 74.0, 3.55, 5.45 if is_ob else 5.05, y0_w + 0.06, y1_w + 0.12, "sticker_stripe", segs=4, tilt_x=-9.0)

    # === 6. MINOBOROS LINE (Sweeping Curved Twin Minotaur Bull Horns + Serrated Jaw!) ===
    elif key in ("minoboros_oval_quake", "mad_minoboros_quarter_quake"):
        is_mad = key == "mad_minoboros_quarter_quake"
        y0_w = 3.92 if is_mad else 3.22
        y1_w = 4.88 if is_mad else 4.50
        smooth_ring(layer, cube, "mb_r", 12, 2.35, 4.35, y_bot, y_mid, "layer_primary", chamfer=is_mad)
        for i, ang in enumerate((0, 180)):
            curved_arc(layer, cube, f"mb_jw{i}", ang, 52.0, 3.45, 5.15, y0_w, y1_w, "layer_accent" if is_mad else "layer_primary", segs=3, tilt_x=-8.0)
            # Pair of true sweeping curved Minotaur bull horns arcing outward & forward!
            for sgn in (-1, 1):
                swept_blade(
                    layer, cube, f"mb_hn{i}_{sgn}", ang,
                    [(2.65, 22.0, 0.72, 0.90), (4.35, 34.0, 0.62, 0.86), (5.85, 24.0, 0.36, 0.72), (6.58, 12.0, 0.16, 0.48)],
                    y0_w + 0.08, y1_w + 0.18, "layer_edge", pitch_start=-6.0, pitch_end=-16.0, roll_deg=18.0, spin_dir=sgn,
                )

    # === 7. BEAST BEHEMOTH (Circular Monster Jaws + 4 Curved Ivory Fangs!) ===
    elif key == "beast_behemoth_heavy_hold":
        smooth_ring(layer, cube, "bb_r", 16, 2.45, 4.85, y_bot, y_mid, "layer_primary", chamfer=True)
        for i, ang in enumerate((0, 180)):
            curved_arc(layer, cube, f"bb_jw{i}", ang, 78.0, 3.65, 5.55, 3.88, 4.92, "layer_accent", segs=4, tilt_x=-10.0)
            pointed_spike(layer, cube, f"bb_fg{i}", ang, 2.75, 6.65, 1.15, 3.92, 5.02, "layer_edge", pitch=-14.0, tiers=3)
        for i, ang in enumerate((52, 128, 232, 308)):
            pointed_spike(layer, cube, f"bb_cl{i}", ang, 3.45, 6.08, 0.68, 3.62, 4.80, "sticker_stripe", tip_tile="layer_edge", pitch=-10.0, tiers=2)

    # === 8. FANG FENRIR (4 Swept Snapping Silver-Crimson Wolf Jaws!) ===
    elif key == "fang_fenrir_boost_jaggy":
        smooth_ring(layer, cube, "ff_r", 12, 2.25, 4.15, y_bot, y_mid, "layer_primary", chamfer=False)
        for i, ang in enumerate((0, 90, 180, 270)):
            swept_blade(
                layer, cube, f"ff_jw{i}", ang,
                [(2.25, 0.0, 0.92, 0.92), (3.85, -12.0, 0.98, 0.96), (5.35, -24.0, 0.64, 0.82), (6.52, -32.0, 0.24, 0.54)],
                3.88, 4.92, "layer_accent", edge_tile="layer_edge", pitch_start=-7.0, pitch_end=-16.0, roll_deg=18.0,
            )
            pointed_spike(layer, cube, f"ff_er{i}", ang + 20.0, 2.45, 4.45, 0.44, 4.45, 5.12, "layer_metal", pitch=-8.0, tiers=2)

    # === 9. TWIN NEMESIS (Symmetrical Dual-Mode Heavy Hammer-Wings!) ===
    elif key == "twin_nemesis_3hit_ultimate_reboot":
        smooth_ring(layer, cube, "tn_r", 12, 2.25, 4.25, y_bot, y_mid, "layer_primary", chamfer=False)
        for i, ang in enumerate((0, 180)):
            curved_arc(layer, cube, f"tn_hm{i}", ang, 86.0, 3.45, 5.75, 3.88, 4.94, "sticker_stripe", segs=5, tilt_x=-9.0, swell_mid=0.45)
            for sgn in (-1, 1):
                pointed_spike(layer, cube, f"tn_ed{i}_{sgn}", ang + sgn * 48.0, 3.65, 6.38, 0.78, 3.62, 4.92, "layer_edge", pitch=-12.0, tiers=3)

    # === 10. BEAT KUKULCAN (Teardrop/Triangular Mayan Feathered Serpent + Curved Trigger Blades!) ===
    elif key == "beat_kukulcan_7under_hunter":
        smooth_ring(layer, cube, "bk_r", 12, 2.25, 4.15, y_bot, y_mid, "layer_primary", chamfer=False)
        for i, ang in enumerate((0, 180)):
            # Swept crimson trigger strike blades
            swept_blade(
                layer, cube, f"bk_tr{i}", ang,
                [(2.35, -8.0, 1.05, 0.94), (4.15, -22.0, 1.12, 0.98), (5.85, -36.0, 0.62, 0.80), (6.52, -44.0, 0.24, 0.56)],
                3.78, 4.92, "layer_accent", edge_tile="layer_edge", pitch_start=-7.0, pitch_end=-15.0, roll_deg=18.0,
            )
            # Swept golden Mayan feathered wing arches
            curved_arc(layer, cube, f"bk_pl{i}", ang + 48.0, 64.0, 3.45, 5.55, 3.92, 4.98, "layer_edge", segs=4, tilt_x=-10.0)

    # === 11. VISE LEOPARD (Round Clamping Metal Leopard Jaws + Serrated Rubber Fangs!) ===
    elif key == "vise_leopard_12lift_destroy":
        smooth_ring(layer, cube, "vl_r", 16, 2.45, 4.75, y_bot, y_mid, "layer_primary", chamfer=True)
        for i, ang in enumerate((0, 180)):
            curved_arc(layer, cube, f"vl_jw{i}", ang, 74.0, 3.55, 5.65, 3.92, 4.98, "layer_accent", segs=4, tilt_x=-10.0, swell_mid=0.35)
            # Twin metal snapping leopard fangs flanking each mouth!
            for sgn in (-1, 1):
                pointed_spike(layer, cube, f"vl_fg{i}_{sgn}", ang + sgn * 18.0, 3.85, 6.45, 0.62, 3.74, 4.96, "layer_metal", tip_tile="layer_edge", pitch=-12.0, tiers=2)
        for i, ang in enumerate((90, 270)):
            curved_arc(layer, cube, f"vl_cl{i}", ang, 46.0, 4.15, 5.65, 3.62, 4.78, "sticker_stripe", segs=3, tilt_x=-6.0)

    # === 12. AMATERIOS LINE (4-Blade Celestial Sunburst Pinwheel!) ===
    elif key in ("amaterios_aero_assault", "shining_amaterios_3_destroy", "shadow_amaterios_0_xtreme"):
        is_shadow = key == "shadow_amaterios_0_xtreme"
        is_single = key == "amaterios_aero_assault"
        y0_w = 3.22 if is_single else 3.92
        y1_w = 4.52 if is_single else 4.92
        outer_t = "layer_metal" if is_shadow else "layer_edge"
        smooth_ring(layer, cube, "am_r", 12, 2.25, 4.05, y_bot, y_mid, "layer_primary", chamfer=not is_single)
        for i, ang in enumerate((0, 90, 180, 270)):
            swept_blade(
                layer, cube, f"am_ry{i}", ang,
                [(2.15, 0.0, 0.92, 0.94), (3.75, -10.0, 1.02, 0.98), (5.35, -20.0, 0.64, 0.84), (6.68, -28.0, 0.22, 0.52)],
                y0_w, y1_w, "layer_primary" if is_single else "layer_accent", edge_tile=outer_t, pitch_start=-7.0, pitch_end=-15.0, roll_deg=18.0,
            )
            pointed_spike(layer, cube, f"am_cr{i}", ang - 4.0, 2.25, 5.25, 0.36, y1_w - 0.08, y1_w + 0.34, "eye_gem" if is_shadow else "layer_edge", pitch=-8.0, tiers=2)

    # === 13. APOLLOS / ARTEMIS / DUO ECLIPSE (Sweeping Solar & Lunar Interlocking Crescents!) ===
    elif key == "left_apollos_12meteor_sword":
        smooth_ring(layer, cube, "la_r", 12, 2.25, 4.15, y_bot, y_mid, "layer_primary", chamfer=False)
        for i, ang in enumerate((0, 120, 240)):
            swept_blade(
                layer, cube, f"la_sl{i}", ang,
                [(2.25, 0.0, 1.05, 0.94), (3.85, 16.0, 1.15, 0.98), (5.45, 32.0, 0.72, 0.84), (6.58, 44.0, 0.24, 0.54)],
                3.90, 4.94, "layer_edge", edge_tile="layer_accent", pitch_start=-7.0, pitch_end=-14.0, roll_deg=20.0, spin_dir=-1,
            )
    elif key == "right_artemis_12meteor_sword":
        smooth_ring(layer, cube, "ra_r", 12, 2.25, 4.15, y_bot, y_mid, "layer_primary", chamfer=False)
        for i, ang in enumerate((0, 120, 240)):
            swept_blade(
                layer, cube, f"ra_ln{i}", ang,
                [(2.25, 0.0, 1.05, 0.94), (3.85, -16.0, 1.15, 0.98), (5.45, -32.0, 0.72, 0.84), (6.58, -44.0, 0.24, 0.54)],
                3.90, 4.94, "layer_metal", edge_tile="layer_accent", pitch_start=-7.0, pitch_end=-14.0, roll_deg=20.0, spin_dir=1,
            )
    elif key == "duo_eclipse_12meteor_sword":
        curved_arc(layer, cube, "de_sun", 60.0, 174.0, 2.55, 4.85, y_bot, y_mid, "layer_accent", segs=6, tilt_x=-5.0, taper_ends=False)
        curved_arc(layer, cube, "de_moon", 240.0, 174.0, 2.55, 4.85, y_bot, y_mid, "layer_primary", segs=6, tilt_x=-5.0, taper_ends=False)
        for i, ang in enumerate((15, 75, 135)):
            swept_blade(layer, cube, f"de_sf{i}", ang, [(2.45, 0.0, 0.85, 0.92), (4.45, 14.0, 0.82, 0.92), (6.35, 26.0, 0.28, 0.62)], 3.92, 4.96, "layer_edge", edge_tile="layer_accent", pitch_start=-7.0, pitch_end=-14.0, roll_deg=18.0, spin_dir=-1)
        for i, ang in enumerate((195, 255, 315)):
            swept_blade(layer, cube, f"de_mc{i}", ang, [(2.45, 0.0, 0.85, 0.92), (4.45, -14.0, 0.82, 0.92), (6.35, -26.0, 0.28, 0.62)], 3.92, 4.96, "layer_metal", edge_tile="layer_edge", pitch_start=-7.0, pitch_end=-14.0, roll_deg=18.0, spin_dir=1)

    # === 14. DRAGOON STORM & DRAGOON FANTOM (4 Classic Sweeping LEFT-SPIN Dragon Wing Blades!) ===
    elif key in ("dragoon_storm_wing_xtreme", "dragoon_fantom_gravity_variable"):
        is_fantom = key == "dragoon_fantom_gravity_variable"
        smooth_ring(layer, cube, "dg_r", 12, 2.25, 4.05, y_bot, y_mid, "layer_primary", chamfer=False)
        for i, ang in enumerate((0, 90, 180, 270)):
            swept_blade(
                layer, cube, f"dg_wg{i}", ang,
                [(2.15, 0.0, 0.96, 0.94), (3.75, 14.0, 1.08, 0.98), (5.35, 28.0, 0.68, 0.84), (6.65 if is_fantom else 6.38, 38.0, 0.24, 0.54)],
                3.88, 4.94, "layer_accent", edge_tile="layer_edge", pitch_start=-7.0, pitch_end=-16.0, roll_deg=20.0, spin_dir=-1,
            )

    # === 15. OGRE (3 Heavy Curved Oni War-Club Horns + Jagged Spikes!) ===
    elif key == "ogre_1_jaggy":
        smooth_ring(layer, cube, "og_r", 12, 2.35, 4.35, y_bot, y_mid, "layer_primary", chamfer=True)
        for i, ang in enumerate((0, 120, 240)):
            curved_arc(layer, cube, f"og_cb{i}", ang, 64.0, 3.45, 5.45, 3.90, 4.96, "layer_accent", segs=4, tilt_x=-8.0, swell_mid=0.35)
            pointed_spike(layer, cube, f"og_hn{i}", ang - 22.0, 3.65, 6.62, 0.85, 3.82, 5.06, "layer_edge", tip_tile="layer_metal", pitch=-12.0, tiers=3)

    # === 16. TYROS (Twin Curved T-Rex Maw Blades + 4 Serrated Reptile Fangs!) ===
    elif key == "tyros_2_press":
        smooth_ring(layer, cube, "ty_r", 12, 2.35, 4.45, y_bot, y_mid, "layer_primary", chamfer=True)
        for i, ang in enumerate((0, 180)):
            curved_arc(layer, cube, f"ty_jw{i}", ang, 82.0, 3.55, 5.65, 3.92, 4.98, "layer_accent", segs=4, tilt_x=-10.0)
            for sgn in (-1, 1):
                pointed_spike(layer, cube, f"ty_fg{i}_{sgn}", ang + sgn * 16.0, 3.75, 6.52, 0.62, 3.84, 5.02, "layer_metal", tip_tile="layer_edge", pitch=-13.0, tiers=2)
        for i, ang in enumerate((90, 270)):
            pointed_spike(layer, cube, f"ty_sp{i}", ang, 3.35, 5.88, 0.72, 3.72, 4.88, "layer_edge", pitch=-8.0, tiers=2)
    else:
        raise ValueError(f"Unknown attack model key: {key}")

    return layer, emblem
