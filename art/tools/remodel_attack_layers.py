"""Ultra-accurate anime 3D sculpted Energy Layers for all 31 Attack-Type Beyblades (Burst -> Evolution -> Turbo)."""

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
    key = spec["id"]
    thick = sys_kind in ("dual_layer", "god_layer", "cho_z")
    y_bot = 3.16
    y_mid = 4.02 if thick else 4.46
    y_top = 4.94 if thick else 4.62

    # Compact octagonal lock-tooth core (r=2.05) + recessed God-Chip / Cho-Z metal collar so outer cutouts stay dramatic!
    layer: list[dict[str, Any]] = [
        cube("core_a", (-2.05, y_bot, -2.05), (2.05, y_mid, 2.05), "inner_core", origin=(0, 3.8, 0)),
        cube("core_b", (-2.05, y_bot + 0.04, -2.05), (2.05, y_mid - 0.04, 2.05), "inner_core", rot=(0, 45, 0), origin=(0, 3.8, 0)),
    ]
    if sys_kind in ("god_layer", "cho_z"):
        chip_tile = "layer_metal" if sys_kind == "cho_z" else "layer_edge"
        _ring(layer, cube, "chip_collar", 8, 1.88, 2.38, y_mid - 0.15, y_top + 0.08, chip_tile)

    y_emb = y_top + (0.26 if "xcalibur" in key else 0.14)
    bezel = "layer_metal" if sys_kind == "cho_z" else "layer_edge"
    emblem: list[dict[str, Any]] = [
        cube("emb_bez_a", (-1.92, y_emb - 0.34, -1.92), (1.92, y_emb + 0.12, 1.92), bezel, origin=(0, 4.9, 0)),
        cube("emb_bez_b", (-1.92, y_emb - 0.31, -1.92), (1.92, y_emb + 0.09, 1.92), bezel, rot=(0, 45, 0), origin=(0, 4.9, 0)),
        cube("emb_plate", (-1.66, y_emb - 0.06, -1.66), (1.66, y_emb + 0.28, 1.66), "inner_core", origin=(0, 4.9, 0), top_tile="emblem"),
    ]
    # Twin side anime crest ear-wings framing the God Chip / Avatar Emblem!
    for sgn in (-1, 1):
        emblem.append(cube(f"emb_pin_{sgn}", (sgn * 1.72 if sgn > 0 else -2.18, y_emb - 0.12, -0.45), (2.18 if sgn > 0 else -1.72, y_emb + 0.18, 0.45), "eye_gem", origin=(0, 4.9, 0)))

    return layer, emblem, y_bot, y_mid, y_top


def _sculpt_valkyrie_wing(
    layer: list[dict[str, Any]],
    cube: Callable[..., dict[str, Any]],
    prefix: str,
    ang: float,
    y0: float,
    y1: float,
    main_tile: str,
    tip_tile: str,
    stripe_tile: str,
    reach: float,
    spring_hinge: bool = False,
    metal_inlay: bool = False,
    awakening_tile: str | None = None,
) -> None:
    """True anime Valkyrie 3-feather swept aerodynamic wing with negative space, V-chevron rib & optional gimmicks."""
    # Narrow sculpted wing root leaving unmistakable 3-blade triangular air cutouts!
    layer.append(cube(f"{prefix}_rt_{ang}", (-0.92, y0, 1.78), (1.02, y1 - 0.12, 3.55), main_tile, rot=(0, ang, 0), origin=(0, 4.1, 0)))
    # Stepped pitched upper-cut main wing blade (authentic 13 deg anime attack ramp!)
    layer.append(cube(f"{prefix}_mn_{ang}", (-0.32, y0 + 0.04, 2.95), (1.72, y1 + 0.08, reach - 0.85), main_tile, rot=(-13, ang - 15, 4), origin=(0, 4.1, 0)))
    # Secondary trailing feather blade creating the iconic jagged Valkyrie tri-wing silhouette!
    layer.append(cube(f"{prefix}_f2_{ang}", (-1.65, y0 - 0.04, 2.75), (-0.15, y1 - 0.08, reach - 1.55), "sticker_stripe", rot=(-8, ang + 12, -3), origin=(0, 4.1, 0)))
    # Razor swept outer tip fang!
    layer.append(cube(f"{prefix}_tp_{ang}", (0.85, y0 + 0.18, reach - 1.65), (2.28, y1 + 0.14, reach + 0.18), tip_tile, rot=(-9, ang - 28, 6), origin=(0, 4.2, 0)))
    # Raised 3D golden/crimson V-chevron dorsal rib!
    layer.append(cube(f"{prefix}_rb_{ang}", (-0.34, y1 - 0.06, 1.95), (0.38, y1 + 0.34, reach - 1.35), stripe_tile, rot=(-11, ang - 8, 0), origin=(0, 4.35, 0)))
    if spring_hinge:
        # Visible golden God Valkyrie bound-attack spring hinge pin!
        layer.append(cube(f"{prefix}_sp_{ang}", (-0.85, y0 + 0.14, 2.35), (-0.12, y1 + 0.24, 3.15), "layer_edge", rot=(0, ang + 20, 0), origin=(0, 4.3, 0)))
    if metal_inlay:
        # Raised brushed chrome Cho-Z metal sword-feather ridge inlaid inside the wing!
        layer.append(cube(f"{prefix}_mt_{ang}", (0.15, y1 - 0.04, 2.45), (1.28, y1 + 0.30, reach - 0.65), "layer_metal", rot=(-12, ang - 18, 4), origin=(0, 4.35, 0)))
    if awakening_tile:
        # Deployed Cho-Z Awakening golden burst-stopper wing flaring out dynamically!
        layer.append(cube(f"{prefix}_aw_{ang}", (1.58, y0 + 0.24, 3.95), (3.42, y1 + 0.22, reach + 0.85), awakening_tile, rot=(-14, ang - 38, 8), origin=(0, 4.35, 0)))


def _sculpt_xcalibur_sword(
    layer: list[dict[str, Any]],
    cube: Callable[..., dict[str, Any]],
    prefix: str,
    y0: float,
    y1: float,
    blade_tile: str,
    guard_tile: str,
    fuller_tile: str,
    reach: float,
    width: float,
) -> None:
    """True anime beveled diamond-cross-section Xcalibur greatsword with ornate crossguard, fuller & pommel."""
    hw = width / 2.0
    ym = 0.5 * (y0 + y1)
    # Wide beveled blade wings
    layer.append(cube(f"{prefix}_bl_w", (-hw, y0 + 0.18, 1.95), (hw, y1 - 0.16, reach - 1.65), blade_tile, origin=(0, 4.2, 0)))
    # Raised central forged diamond spine
    layer.append(cube(f"{prefix}_bl_s", (-hw * 0.54, y0, 1.95), (hw * 0.54, y1 + 0.22, reach - 1.85), blade_tile, origin=(0, 4.2, 0)))
    # Stepped bevel shoulders -> razor spearhead tip
    layer.append(cube(f"{prefix}_bl_m", (-hw * 0.68, y0 + 0.12, reach - 1.85), (hw * 0.68, y1 - 0.02, reach - 0.72), blade_tile, origin=(0, 4.2, 0)))
    layer.append(cube(f"{prefix}_bl_p", (-hw * 0.32, ym - 0.26, reach - 0.90), (hw * 0.32, ym + 0.32, reach), blade_tile, origin=(0, 4.2, 0)))
    # Glowing crimson/gold center sword fuller groove
    layer.append(cube(f"{prefix}_flr", (-0.26, y1 + 0.08, 2.05), (0.26, y1 + 0.34, reach - 1.95), fuller_tile, origin=(0, 4.2, 0)))
    # Heavy sculpted sword hilt + golden pommel jewel!
    layer.append(cube(f"{prefix}_hlt", (-hw * 0.66, y0 + 0.08, -4.75), (hw * 0.66, y1 + 0.08, -1.95), blade_tile, origin=(0, 4.2, 0)))
    layer.append(cube(f"{prefix}_pml", (-0.95, y0 + 0.04, -5.45), (0.95, y1 + 0.22, -4.45), guard_tile, rot=(0, 45, 0), origin=(0, 4.2, -4.95)))
    # Swept 3D winged ornate crossguard!
    for sgn in (-1, 1):
        layer.append(cube(f"{prefix}_gd_{sgn}", (sgn * 1.95 if sgn > 0 else -4.95, y0 + 0.12, -0.82), (4.95 if sgn > 0 else -1.95, y1 + 0.22, 0.86), guard_tile, rot=(0, -sgn * 12, sgn * 9), origin=(sgn * 2.0, 4.2, 0)))


def _sculpt_longinus_dragon(
    layer: list[dict[str, Any]],
    cube: Callable[..., dict[str, Any]],
    prefix: str,
    ang: float,
    y0: float,
    y1: float,
    head_tile: str,
    mane_tile: str,
    eye_tile: str = "eye_gem",
    bloody_fangs: bool = False,
) -> None:
    """True LEFT-SPIN counter-clockwise sculpted 3D metal Longinus dragon head with open jaw, twin horns, crimson eye & icy mane."""
    layer.append(cube(f"{prefix}_nk_{ang}", (-1.92, y0, 1.95), (0.82, y1 - 0.14, 4.45), head_tile, rot=(0, ang + 14, 0), origin=(0, 4.3, 0)))
    # Raised angled dragon brow & upper snout
    layer.append(cube(f"{prefix}_sn_{ang}", (-3.15, y0 + 0.18, 3.35), (-0.72, y1 + 0.22, 5.95), head_tile, rot=(-13, ang + 28, -5), origin=(0, 4.3, 0)))
    # Sharp upturned metal dragon upper fang!
    layer.append(cube(f"{prefix}_fg_{ang}", (-3.85, y0 + 0.24, 4.85), (-2.05, y1 + 0.08, 6.65), "layer_accent" if bloody_fangs else head_tile, rot=(-16, ang + 38, -6), origin=(0, 4.3, 0)))
    # Twin swept backward chrome horns!
    layer.append(cube(f"{prefix}_h1_{ang}", (-1.42, y1 - 0.02, 2.25), (-0.42, y1 + 0.42, 4.35), head_tile, rot=(15, ang + 10, 0), origin=(0, 4.5, 0)))
    layer.append(cube(f"{prefix}_h2_{ang}", (-2.25, y1 - 0.06, 2.65), (-1.45, y1 + 0.34, 4.15), head_tile, rot=(12, ang + 20, 0), origin=(0, 4.5, 0)))
    # Glowing faceted crimson dragon eye!
    layer.append(cube(f"{prefix}_ey_{ang}", (-2.15, y1 + 0.06, 3.55), (-1.22, y1 + 0.36, 4.48), eye_tile, rot=(-10, ang + 24, 0), origin=(0, 4.4, 0)))
    # Swept translucent icy-cyan / blood-crimson dragon mane wing!
    layer.append(cube(f"{prefix}_mn_{ang}", (0.65, y0 - 0.06, 2.45), (2.85, y1 - 0.04, 5.45), mane_tile, rot=(-9, ang - 18, 5), origin=(0, 4.3, 0)))


def _sculpt_scythe(
    layer: list[dict[str, Any]],
    cube: Callable[..., dict[str, Any]],
    prefix: str,
    ang: float,
    y0: float,
    y1: float,
    body_tile: str,
    curve_tile: str,
    razor_tile: str,
) -> None:
    """True hollow-crescent Grim-Reaper Deathscyther curved blade with glowing razor hook & skeletal ribs."""
    layer.append(cube(f"{prefix}_st_{ang}", (-1.75, y0, 1.85), (1.15, y1 - 0.08, 4.05), body_tile, rot=(0, ang, 0), origin=(0, 4.2, 0)))
    layer.append(cube(f"{prefix}_ar_{ang}", (0.55, y0 + 0.08, 2.85), (2.85, y1 + 0.08, 5.45), curve_tile, rot=(-10, ang - 22, 4), origin=(0, 4.2, 0)))
    layer.append(cube(f"{prefix}_hk_{ang}", (2.05, y0 + 0.16, 4.05), (3.95, y1 + 0.14, 6.32), razor_tile, rot=(-12, ang - 36, 6), origin=(0, 4.2, 0)))
    layer.append(cube(f"{prefix}_pt_{ang}", (3.08, y0 + 0.22, 5.05), (4.42, y1 + 0.04, 6.22), razor_tile, rot=(-8, ang - 48, 4), origin=(0, 4.2, 0)))
    # Glowing inner bone-rib decal strip!
    layer.append(cube(f"{prefix}_rb_{ang}", (-0.45, y1 - 0.04, 2.25), (1.65, y1 + 0.22, 4.55), "sticker_stripe", rot=(-8, ang - 14, 0), origin=(0, 4.4, 0)))


def build_anime_attack_layer_cubes(spec: dict[str, Any], cube: Callable[..., dict[str, Any]]) -> tuple[list[dict[str, Any]], list[dict[str, Any]]]:
    """Sculpt all 31 Attack-Type Energy Layers to ultra-accurate anime silhouettes, depth, decals & gimmicks."""
    key = spec["id"]
    layer, emblem, y_bot, y_mid, y_top = _core_and_crest(spec, cube)

    # === VALKYRIE LINE (6 distinct progressive anime evolutions!) ===
    if key == "valkyrie_wing_accel":
        for ang in (0, 120, 240):
            _sculpt_valkyrie_wing(layer, cube, "vk", ang, 3.22, 4.46, "layer_primary", "layer_accent", "layer_edge", reach=5.85)
    elif key == "victory_valkyrie_boost_variable":
        for ang in (0, 120, 240):
            layer.append(cube(f"vv_lo_{ang}", (-1.75, 3.16, 1.85), (1.85, 3.96, 5.15), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            _sculpt_valkyrie_wing(layer, cube, "vv", ang - 8, 3.92, 4.86, "layer_accent", "layer_edge", "eye_gem", reach=6.32)
    elif key == "god_valkyrie_6vortex_reboot":
        for ang in (0, 120, 240):
            layer.append(cube(f"gv_lo_{ang}", (-1.85, 3.16, 1.85), (1.95, 3.98, 5.25), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            _sculpt_valkyrie_wing(layer, cube, "gv", ang - 10, 3.94, 4.88, "layer_accent", "layer_edge", "eye_gem", reach=6.42, spring_hinge=True)
    elif key == "strike_god_valkyrie_6vortex_ultimate_reboot":
        for ang in (0, 120, 240):
            layer.append(cube(f"sgv_lo_{ang}", (-1.92, 3.16, 1.85), (2.05, 3.98, 5.38), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            _sculpt_valkyrie_wing(layer, cube, "sgv", ang - 10, 3.94, 4.90, "layer_accent", "layer_edge", "layer_edge", reach=6.58, spring_hinge=True)
        # Iconic protruding golden Strike God locking blade!
        layer.append(cube("sgv_hb", (-0.82, 4.58, 1.95), (0.82, 5.16, 5.05), "layer_edge", origin=(0, 4.8, 0)))
        layer.append(cube("sgv_ht", (-0.42, 4.66, 4.75), (0.42, 5.08, 6.45), "layer_edge", origin=(0, 4.8, 0)))
    elif key == "winning_valkyrie_12_volcanic":
        for ang in (0, 120, 240):
            layer.append(cube(f"wv_lo_{ang}", (-1.88, 3.16, 1.85), (1.98, 3.98, 5.28), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            _sculpt_valkyrie_wing(layer, cube, "wv", ang - 10, 3.94, 4.90, "layer_primary", "layer_edge", "layer_accent", reach=6.48, metal_inlay=True)
    elif key == "cho_z_valkyrie_zenith_evolution":
        for ang in (0, 120, 240):
            layer.append(cube(f"czv_lo_{ang}", (-1.92, 3.16, 1.85), (2.08, 3.98, 5.38), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            _sculpt_valkyrie_wing(layer, cube, "czv", ang - 10, 3.94, 4.92, "layer_primary", "layer_accent", "eye_gem", reach=6.42, metal_inlay=True, awakening_tile="layer_edge")

    # === XCALIBUR LINE (4 progressive anime greatswords!) ===
    elif key == "xcalibur_force_xtreme":
        _ring(layer, cube, "xc_sh", 8, 2.35, 4.15, 3.22, 4.30, "layer_primary")
        _sculpt_xcalibur_sword(layer, cube, "xc", 3.35, 4.66, "layer_edge", "layer_accent", "eye_gem", reach=7.25, width=2.12)
    elif key == "xeno_xcalibur_magnum_impact":
        _ring(layer, cube, "xx_sh", 8, 2.35, 4.25, 3.16, 3.98, "layer_primary")
        for sgn in (-1, 1):
            layer.append(cube(f"xx_w_{sgn}", (sgn * 2.15 if sgn > 0 else -4.65, 3.92, -2.45), (4.65 if sgn > 0 else -2.15, 4.82, 3.05), "sticker_stripe", rot=(-6, -sgn * 12, 0), origin=(0, 4.35, 0)))
        _sculpt_xcalibur_sword(layer, cube, "xx", 3.42, 4.96, "layer_edge", "layer_accent", "eye_gem", reach=7.95, width=2.36)
    elif key == "sieg_xcalibur_1_iron":
        _ring(layer, cube, "sx_sh", 8, 2.35, 4.32, 3.16, 3.98, "layer_primary")
        for sgn in (-1, 1):
            layer.append(cube(f"sx_w_{sgn}", (sgn * 2.10 if sgn > 0 else -4.85, 3.92, -2.45), (4.85 if sgn > 0 else -2.10, 4.86, 3.15), "layer_edge", rot=(-7, -sgn * 14, 0), origin=(0, 4.35, 0)))
        _sculpt_xcalibur_sword(layer, cube, "sx", 3.42, 5.02, "layer_metal", "layer_accent", "layer_edge", reach=8.25, width=2.45)
    elif key == "buster_xcalibur_1dash_sword":
        _ring(layer, cube, "bx_sh", 8, 2.35, 4.08, 3.20, 4.02, "layer_primary")
        for sgn in (-1, 1):
            layer.append(cube(f"bx_w_{sgn}", (sgn * 2.08 if sgn > 0 else -4.85, 3.96, -2.35), (4.85 if sgn > 0 else -2.08, 4.90, 3.35), "layer_accent", rot=(-9, -sgn * 14, 0), origin=(0, 4.4, 0)))
            layer.append(cube(f"bx_t_{sgn}", (sgn * 3.65 if sgn > 0 else -5.45, 4.18, 1.45), (5.45 if sgn > 0 else -3.65, 4.98, 3.85), "layer_edge", rot=(-10, -sgn * 20, 0), origin=(0, 4.5, 0)))
        _sculpt_xcalibur_sword(layer, cube, "bx", 3.45, 5.12, "layer_metal", "layer_edge", "eye_gem", reach=9.35, width=2.68)

    # === LONGINUS LINE (3 iconic LEFT-SPIN chrome metal dragon evolutions!) ===
    elif key == "lost_longinus_nine_spiral":
        for ang in (0, 180):
            layer.append(cube(f"ll_b_{ang}", (-2.75, 3.16, 1.85), (2.15, 3.96, 5.05), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            _sculpt_longinus_dragon(layer, cube, "ll", ang, 3.92, 4.90, "layer_metal", "layer_accent", "eye_gem")
    elif key == "nightmare_longinus_destroy":
        _ring(layer, cube, "nl_r", 8, 2.15, 3.65, 3.16, 3.96, "layer_primary")
        for i, ang in enumerate((0, 90, 180, 270)):
            _sculpt_longinus_dragon(layer, cube, f"nl_{i}", ang, 3.92, 4.92, "layer_metal" if i % 2 == 0 else "layer_edge", "layer_accent", "eye_gem")
    elif key == "bloody_longinus_13_jolt":
        for i, ang in enumerate((0, 90, 180, 270)):
            layer.append(cube(f"bl_b_{i}", (-2.05, 3.16, 1.85), (1.85, 3.98, 5.05), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            _sculpt_longinus_dragon(layer, cube, f"bl_{i}", ang, 3.94, 4.92, "layer_metal", "layer_edge" if i % 2 == 1 else "layer_accent", "eye_gem", bloody_fangs=True)

    # === DEATHSCYTHER LINE (3 hollow-crescent reaper scythes!) ===
    elif key == "deathscyther_oval_accel":
        for ang in (0, 180):
            _sculpt_scythe(layer, cube, "ds", ang, 3.22, 4.48, "layer_primary", "layer_accent", "layer_edge")
    elif key == "dark_deathscyther_force_jaggy":
        for ang in (0, 180):
            layer.append(cube(f"dd_lo_{ang}", (-2.85, 3.16, 1.85), (2.15, 3.96, 4.95), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            _sculpt_scythe(layer, cube, "dd", ang - 8, 3.92, 4.88, "layer_primary", "layer_accent", "layer_edge")
    elif key == "killer_deathscyther_2vortex_hunter":
        for ang in (0, 180):
            layer.append(cube(f"kd_lo_{ang}", (-2.95, 3.16, 1.85), (2.25, 3.96, 5.05), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            _sculpt_scythe(layer, cube, "kd", ang - 8, 3.92, 4.90, "layer_primary", "layer_accent", "layer_edge")
            layer.append(cube(f"kd_hinge_{ang}", (-3.95, 3.55, 1.55), (-2.25, 4.74, 3.95), "layer_metal", rot=(-8, ang + 24, 0), origin=(0, 4.15, 0)))

    # === ODIN LINE (Twin Gungnir Spears + Winged Norse Helm!) ===
    elif key in ("odin_central_blow", "obelisk_odin_triple_xtreme"):
        is_ob = key == "obelisk_odin_triple_xtreme"
        for i, ang in enumerate((0, 180)):
            if is_ob:
                layer.append(cube(f"od_lo_{i}", (-2.15, 3.16, 1.95), (2.15, 3.96, 5.15), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            y0_w = 3.92 if is_ob else 3.22
            y1_w = 4.86 if is_ob else 4.48
            layer.append(cube(f"od_sp_{i}", (-1.65, y0_w, 2.05), (1.65, y1_w, 5.35), "layer_accent" if is_ob else "layer_primary", rot=(-6, ang, 0), origin=(0, 4.2, 0)))
            layer.append(cube(f"od_pt_{i}", (-0.68, y0_w + 0.14, 4.85), (0.68, y1_w + 0.12, 6.55 if is_ob else 6.25), "layer_edge", rot=(-8, ang, 0), origin=(0, 4.2, 0)))
            layer.append(cube(f"od_hlm_{i}", (-4.25 if is_ob else -3.35, y0_w + 0.08, -1.25), (-2.15, y1_w + 0.16, 1.25), "sticker_stripe", rot=(0, ang + 14, -8), origin=(0, 4.2, 0)))

    # === MINOBOROS LINE (Sweeping Curved Twin Bull Horns!) ===
    elif key in ("minoboros_oval_quake", "mad_minoboros_quarter_quake"):
        is_mad = key == "mad_minoboros_quarter_quake"
        for i, ang in enumerate((0, 180)):
            if is_mad:
                layer.append(cube(f"mb_lo_{i}", (-3.05, 3.16, 1.85), (3.05, 3.96, 4.55), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            y0_w = 3.92 if is_mad else 3.22
            y1_w = 4.86 if is_mad else 4.48
            layer.append(cube(f"mb_hd_{i}", (-2.55, y0_w, 1.95), (2.55, y1_w, 4.55), "layer_accent" if is_mad else "layer_primary", rot=(0, ang, 0), origin=(0, 4.2, 0)))
            for sgn in (-1, 1):
                layer.append(cube(f"mb_h1_{i}_{sgn}", (sgn * 1.95 if sgn > 0 else -3.85, y0_w + 0.08, 2.65), (3.85 if sgn > 0 else -1.95, y1_w + 0.14, 5.25), "layer_edge", rot=(-8, ang - sgn * 22, 0), origin=(0, 4.2, 0)))
                layer.append(cube(f"mb_h2_{i}_{sgn}", (sgn * 2.85 if sgn > 0 else -4.55, y0_w + 0.18, 4.45), (4.55 if sgn > 0 else -2.85, y1_w + 0.08, 6.28), "layer_edge", rot=(-12, ang - sgn * 36, 0), origin=(0, 4.2, 0)))

    # === BEAST BEHEMOTH (Gaping Twin Monster Jaws + 4 Ivory Fangs!) ===
    elif key == "beast_behemoth_heavy_hold":
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"bb_jw_{i}", (-3.05, 3.16, 1.85), (3.05, 3.96, 4.85), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"bb_fg_{i}", (-1.45, 3.88, 2.65), (1.45, 4.92, 5.55), "layer_edge", rot=(-13, ang, 0), origin=(0, 4.35, 0)))
            layer.append(cube(f"bb_ft_{i}", (-0.78, 4.06, 4.85), (0.78, 4.88, 6.45), "layer_edge", rot=(-17, ang, 0), origin=(0, 4.35, 0)))
        for i, ang in enumerate((45, 135, 225, 315)):
            layer.append(cube(f"bb_cl_{i}", (-0.88, 3.52, 3.25), (0.88, 4.78, 5.85), "sticker_stripe", rot=(-8, ang, 0), origin=(0, 4.15, 0)))

    # === FANG FENRIR (4 Snapping Silver-Crimson Wolf Jaws!) ===
    elif key == "fang_fenrir_boost_jaggy":
        for i, ang in enumerate((0, 90, 180, 270)):
            layer.append(cube(f"ff_lo_{i}", (-1.95, 3.16, 1.85), (1.95, 3.96, 5.05), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"ff_jw_{i}", (-1.18, 3.92, 2.15), (1.72, 4.88, 5.55), "layer_accent", rot=(-10, ang - 14, 0), origin=(0, 4.35, 0)))
            layer.append(cube(f"ff_cn_{i}", (0.52, 3.74, 4.35), (2.15, 4.90, 6.45), "layer_edge", rot=(-14, ang - 28, 0), origin=(0, 4.35, 0)))
            layer.append(cube(f"ff_er_{i}", (-1.25, 4.55, 2.45), (-0.42, 5.04, 3.95), "layer_metal", rot=(10, ang + 12, 0), origin=(0, 4.7, 0)))

    # === TWIN NEMESIS (Dual-Mode Symmetrical Hammer-Blade Wings!) ===
    elif key == "twin_nemesis_3hit_ultimate_reboot":
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"tn_lo_{i}", (-3.15, 3.16, 1.85), (3.15, 3.98, 4.95), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"tn_up_{i}", (-2.55, 3.92, 2.15), (2.55, 4.88, 5.65), "sticker_stripe", rot=(-8, ang - 6, 0), origin=(0, 4.35, 0)))
            for sgn in (-1, 1):
                layer.append(cube(f"tn_ed_{i}_{sgn}", (sgn * 2.25 if sgn > 0 else -4.25, 3.55, 2.65), (4.25 if sgn > 0 else -2.25, 4.86, 5.88), "layer_edge", rot=(-10, ang - sgn * 24, 0), origin=(0, 4.25, 0)))

    # === BEAT KUKULCAN (Emerald/Crimson Feathered Mayan Serpent Trigger Blades!) ===
    elif key == "beat_kukulcan_7under_hunter":
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"bk_lo_{i}", (-2.95, 3.16, 1.85), (2.95, 3.98, 4.95), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"bk_tr_{i}", (1.05, 3.55, 3.15), (3.85, 4.86, 6.18), "layer_accent", rot=(-10, ang - 26, 0), origin=(0, 4.25, 0)))
            layer.append(cube(f"bk_pl_{i}", (-2.65, 3.92, 2.15), (1.35, 4.92, 5.45), "layer_edge", rot=(-8, ang + 14, 0), origin=(0, 4.35, 0)))
            layer.append(cube(f"bk_fe_{i}", (-3.35, 4.18, 3.65), (-1.45, 5.02, 5.85), "sticker_stripe", rot=(-12, ang + 26, 0), origin=(0, 4.5, 0)))

    # === VISE LEOPARD (Hinged Golden-Black Biting Leopard Jaws + Metal Fangs!) ===
    elif key == "vise_leopard_12lift_destroy":
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"vl_lo_{i}", (-3.05, 3.16, 1.85), (3.05, 3.98, 5.02), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"vl_jw_{i}", (-2.35, 3.94, 2.15), (2.35, 4.92, 5.55), "layer_accent", rot=(-10, ang, 0), origin=(0, 4.4, 0)))
            layer.append(cube(f"vl_fg_{i}", (-1.65, 3.72, 4.55), (1.65, 4.86, 6.32), "layer_metal", rot=(-12, ang, 0), origin=(0, 4.35, 0)))
        for i, ang in enumerate((90, 270)):
            layer.append(cube(f"vl_cl_{i}", (-1.45, 3.52, 2.85), (1.45, 4.78, 5.65), "sticker_stripe", rot=(0, ang, 0), origin=(0, 4.15, 0)))

    # === AMATERIOS LINE (4-Sword Celestial Sunburst Cross!) ===
    elif key in ("amaterios_aero_assault", "shining_amaterios_3_destroy", "shadow_amaterios_0_xtreme"):
        is_shadow = key == "shadow_amaterios_0_xtreme"
        is_single = key == "amaterios_aero_assault"
        outer_t = "layer_metal" if is_shadow else "layer_edge"
        for i, ang in enumerate((0, 90, 180, 270)):
            if not is_single:
                layer.append(cube(f"am_lo_{i}", (-1.85, 3.16, 1.85), (1.85, 3.98, 5.22), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            y0_w = 3.22 if is_single else 3.92
            y1_w = 4.48 if is_single else 4.90
            layer.append(cube(f"am_wg_{i}", (-1.45, y0_w, 1.95), (1.82, y1_w, 5.72), "layer_primary" if is_single else "layer_accent", rot=(-9, ang - 12, 0), origin=(0, 4.2, 0)))
            layer.append(cube(f"am_ry_{i}", (0.62, y0_w + 0.14, 4.15), (2.48, y1_w + 0.10, 6.55), outer_t, rot=(-11, ang - 26, 0), origin=(0, 4.2, 0)))
            layer.append(cube(f"am_cr_{i}", (-0.38, y1_w - 0.08, 2.05), (0.38, y1_w + 0.34, 5.35), "eye_gem" if is_shadow else "layer_edge", rot=(-7, ang, 0), origin=(0, 4.45, 0)))

    # === APOLLOS / ARTEMIS / DUO ECLIPSE (Interlocking Solar & Lunar Crescents!) ===
    elif key == "left_apollos_12meteor_sword":
        for i, ang in enumerate((0, 120, 240)):
            layer.append(cube(f"la_lo_{i}", (-1.95, 3.16, 1.85), (1.85, 3.98, 5.15), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"la_sl_{i}", (-2.55, 3.92, 2.15), (1.28, 4.90, 5.82), "layer_edge", rot=(-9, ang + 20, 0), origin=(0, 4.35, 0)))
            layer.append(cube(f"la_fl_{i}", (-3.42, 3.62, 3.92), (-1.22, 4.82, 6.55), "layer_accent", rot=(-11, ang + 34, 0), origin=(0, 4.35, 0)))
    elif key == "right_artemis_12meteor_sword":
        for i, ang in enumerate((0, 120, 240)):
            layer.append(cube(f"ra_lo_{i}", (-1.85, 3.16, 1.85), (1.95, 3.98, 5.15), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"ra_ln_{i}", (-1.28, 3.92, 2.15), (2.55, 4.90, 5.82), "layer_metal", rot=(-9, ang - 20, 0), origin=(0, 4.35, 0)))
            layer.append(cube(f"ra_cr_{i}", (1.22, 3.62, 3.92), (3.42, 4.82, 6.55), "layer_accent", rot=(-11, ang - 34, 0), origin=(0, 4.35, 0)))
    elif key == "duo_eclipse_12meteor_sword":
        for i, ang in enumerate((0, 60, 120)):
            layer.append(cube(f"de_sl_{i}", (-1.85, 3.16, 1.85), (1.85, 3.98, 5.15), "layer_accent", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"de_sf_{i}", (-2.25, 3.92, 2.15), (1.42, 4.92, 6.32), "layer_edge", rot=(-9, ang + 18, 0), origin=(0, 4.35, 0)))
        for i, ang in enumerate((180, 240, 300)):
            layer.append(cube(f"de_ml_{i}", (-1.85, 3.16, 1.85), (1.85, 3.98, 5.15), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"de_mc_{i}", (-1.42, 3.92, 2.15), (2.25, 4.92, 6.32), "layer_metal", rot=(-9, ang - 18, 0), origin=(0, 4.35, 0)))

    # === DRAGOON STORM & DRAGOON FANTOM (Classic Gen-1 4-Dragon Left-Spin Uppercut Blades!) ===
    elif key in ("dragoon_storm_wing_xtreme", "dragoon_fantom_gravity_variable"):
        is_fantom = key == "dragoon_fantom_gravity_variable"
        for i, ang in enumerate((0, 90, 180, 270)):
            layer.append(cube(f"dg_lo_{i}", (-1.95, 3.16, 1.85), (1.95, 3.98, 5.15), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"dg_hd_{i}", (-2.25, 3.92, 2.15), (1.35, 4.94, 5.88 if is_fantom else 5.65), "layer_accent", rot=(-10, ang + 18, 0), origin=(0, 4.4, 0)))
            layer.append(cube(f"dg_fg_{i}", (-3.05, 3.68, 3.95), (-0.95, 4.86, 6.52 if is_fantom else 6.28), "layer_edge", rot=(-12, ang + 32, 0), origin=(0, 4.35, 0)))

    # === OGRE (Heavy Demon-Club 3-Horn Oni Smash Blades!) ===
    elif key == "ogre_1_jaggy":
        for i, ang in enumerate((0, 120, 240)):
            layer.append(cube(f"og_lo_{i}", (-2.25, 3.16, 1.85), (2.25, 3.98, 5.15), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"og_cb_{i}", (-1.95, 3.92, 2.25), (1.95, 4.96, 5.85), "layer_accent", rot=(-8, ang - 10, 0), origin=(0, 4.4, 0)))
            layer.append(cube(f"og_hn_{i}", (0.55, 3.82, 4.25), (2.35, 5.06, 6.52), "layer_edge", rot=(-12, ang - 24, 0), origin=(0, 4.45, 0)))

    # === TYROS (Twin T-Rex Jaw Blades + Jagged Reptile Crests!) ===
    elif key == "tyros_2_press":
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"ty_lo_{i}", (-2.95, 3.16, 1.85), (2.95, 3.98, 5.08), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"ty_jw_{i}", (-2.35, 3.92, 2.15), (2.35, 4.96, 5.82), "layer_accent", rot=(-10, ang, 0), origin=(0, 4.4, 0)))
            layer.append(cube(f"ty_fg_{i}", (-1.35, 3.85, 4.55), (1.35, 4.94, 6.45), "layer_metal", rot=(-14, ang, 0), origin=(0, 4.4, 0)))
        for i, ang in enumerate((90, 270)):
            layer.append(cube(f"ty_sp_{i}", (-1.25, 3.65, 2.85), (1.25, 4.86, 5.75), "layer_edge", rot=(-6, ang, 0), origin=(0, 4.25, 0)))
    else:
        raise ValueError(f"Unknown attack model key: {key}")

    return layer, emblem
