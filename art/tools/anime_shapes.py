"""Reusable curved, tapered, chamfered, and geodesic 3D shape primitives for anime-accurate GeckoLib Beyblade models.

Instead of chunky single rectangles, every blade, wing, scythe, horn, bow, shield ring, and orb is built from
multi-segment Bezier/polar sweeps with progressive width/height tapering, 3-axis contact bevels (pitch/yaw/roll),
chamfered circular rings, and 3-axis faceted geodesic spheres — 100% valid GeckoLib 4 .geo.json & Blockbench .bbmodel.
"""

from __future__ import annotations

import math
from typing import Any, Callable


def _polar(r: float, ang_deg: float) -> tuple[float, float]:
    rad = math.radians(ang_deg)
    return r * math.sin(rad), r * math.cos(rad)


def smooth_ring(
    out: list[dict[str, Any]],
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
    chamfer: bool = True,
    bevel_tile: str | None = None,
    w_scale: float = 1.06,
) -> None:
    """Smooth multi-segment circular/polygonal ring with optional chiseled top bevel chamfer."""
    step = 360.0 / n
    r_mid = 0.5 * (r_in + r_out)
    sw = max(0.28, r_mid * math.tan(math.radians(step / 2.0)) * w_scale)
    yc = 0.5 * (y0 + y1)
    for i in range(n):
        ang = i * step + rot_off
        out.append(cube(f"{prefix}_{i}", (-sw, y0, r_in), (sw, y1, r_out), tile, rot=(tilt_x, ang, 0.0), origin=(0.0, yc, 0.0)))
    if chamfer and (r_out - r_in) >= 0.45:
        bt = bevel_tile or tile
        r_bi = r_in + (r_out - r_in) * 0.16
        r_bo = r_out - (r_out - r_in) * 0.18
        sw_b = max(0.24, 0.5 * (r_bi + r_bo) * math.tan(math.radians(step / 2.0)) * w_scale)
        step_n = max(8, n // 2) if n >= 16 else n
        step_b = 360.0 / step_n
        sw_b = max(0.24, 0.5 * (r_bi + r_bo) * math.tan(math.radians(step_b / 2.0)) * w_scale)
        for i in range(step_n):
            ang = i * step_b + rot_off
            out.append(cube(f"{prefix}_bv_{i}", (-sw_b, y1 - 0.04, r_bi), (sw_b, y1 + 0.18, r_bo), bt, rot=(tilt_x, ang, 0.0), origin=(0.0, y1 + 0.07, 0.0)))


def curved_arc(
    out: list[dict[str, Any]],
    cube: Callable[..., dict[str, Any]],
    prefix: str,
    center_ang: float,
    span_deg: float,
    r_in: float,
    r_out: float,
    y0: float,
    y1: float,
    tile: str,
    segs: int = 5,
    tilt_x: float = -6.0,
    taper_ends: bool = True,
    swell_mid: float = 0.0,
) -> None:
    """Smooth curved crescent arc (for curved shields, rubber F-blades, Archer bows, feathered wings)."""
    step = span_deg / segs
    start = center_ang - 0.5 * span_deg + 0.5 * step
    for i in range(segs):
        t = (i + 0.5) / segs  # 0..1 across arc
        edge_factor = math.sin(t * math.pi) if taper_ends else 1.0
        scale_r = 0.52 + 0.48 * edge_factor if taper_ends else 1.0
        thick = (r_out - r_in) * scale_r
        r0 = r_in + (r_out - r_in - thick) * 0.35
        r1 = r0 + thick + swell_mid * edge_factor
        r_mid = 0.5 * (r0 + r1)
        sw = max(0.24, r_mid * math.tan(math.radians(step / 2.0)) * 1.12)
        h_mid = 0.5 * (y0 + y1)
        hh = 0.5 * (y1 - y0) * (0.68 + 0.32 * edge_factor if taper_ends else 1.0)
        ang = start + i * step
        out.append(
            cube(
                f"{prefix}_a{i}",
                (-sw, h_mid - hh, r0),
                (sw, h_mid + hh, r1),
                tile,
                rot=(tilt_x, ang, 0.0),
                origin=(0.0, h_mid, 0.0),
            )
        )


def swept_blade(
    out: list[dict[str, Any]],
    cube: Callable[..., dict[str, Any]],
    prefix: str,
    base_ang: float,
    pts: list[tuple[float, float, float, float]],
    y0: float,
    y1: float,
    tile: str,
    edge_tile: str | None = None,
    pitch_start: float = -4.0,
    pitch_end: float = -10.0,
    roll_deg: float = 0.0,
    spin_dir: int = 1,
) -> None:
    """Sweep a continuously curving, tapering, seamless anime blade through polar control points.

    Uses strict (pitch, yaw, 0) Euler order (Rx then Ry) around each segment's exact midpoint so
    segments stay 100% locked to the horizontal curve plane with zero world-Z twisting, plus a
    stepped upper bevel ridge for a sharp 3D knife-edge cross-section.
    """
    n = len(pts) - 1
    base_h = y1 - y0
    for i in range(n):
        r_a, a_a, w_a, h_a = pts[i]
        r_b, a_b, w_b, h_b = pts[i + 1]
        ax, az = _polar(r_a, base_ang + a_a * spin_dir)
        bx, bz = _polar(r_b, base_ang + a_b * spin_dir)
        mx, mz = 0.5 * (ax + bx), 0.5 * (az + bz)
        seg_len = max(0.38, math.hypot(bx - ax, bz - az) * 1.34)
        yaw = math.degrees(math.atan2(bx - ax, bz - az))
        t = (i + 0.5) / n
        hw = max(0.16, 0.5 * (w_a + w_b))
        hh = max(0.14, 0.5 * base_h * 0.5 * (h_a + h_b))
        yc = 0.5 * (y0 + y1) + t * 0.08
        pitch = pitch_start + (pitch_end - pitch_start) * t
        seg_tile = edge_tile if (edge_tile is not None and i >= n - 1) else tile
        out.append(
            cube(
                f"{prefix}_s{i}",
                (mx - hw, yc - hh, mz - 0.5 * seg_len),
                (mx + hw, yc + hh, mz + 0.5 * seg_len),
                seg_tile,
                rot=(pitch, yaw, 0.0),
                origin=(mx, yc, mz),
            )
        )
        # Stepped upper knife-edge bevel ridge (gives crisp tapered 3D blade bevel without world-Z distortion!)
        if hw >= 0.48 and i < n - 1:
            bw = hw * 0.46
            out.append(
                cube(
                    f"{prefix}_b{i}",
                    (mx - bw, yc + hh - 0.04, mz - 0.46 * seg_len),
                    (mx + bw, yc + hh + 0.16, mz + 0.46 * seg_len),
                    edge_tile or tile,
                    rot=(pitch, yaw, 0.0),
                    origin=(mx, yc, mz),
                )
            )


def pointed_spike(
    out: list[dict[str, Any]],
    cube: Callable[..., dict[str, Any]],
    prefix: str,
    angle: float,
    r_start: float,
    r_tip: float,
    base_half_w: float,
    y0: float,
    y1: float,
    tile: str,
    tip_tile: str | None = None,
    pitch: float = -6.0,
    tiers: int = 4,
) -> None:
    """True multi-tier tapered triangular/diamond blade, sword tip, horn, or fang (local polar origin, zero drift!)."""
    span = r_tip - r_start
    yc = 0.5 * (y0 + y1)
    bh = y1 - y0
    n_tiers = max(3, tiers)
    for i in range(n_tiers):
        t0 = i / n_tiers
        t1 = (i + 1) / n_tiers
        tm = 0.5 * (t0 + t1)
        # Smooth triangular taper down to a sharp pointed tip (100% -> ~16% width!)
        w_scale = max(0.16, 1.0 - 0.86 * tm)
        h_scale = max(0.42, 1.0 - 0.52 * tm)
        hw = max(0.14, base_half_w * w_scale)
        hh = max(0.12, 0.5 * bh * h_scale)
        r_mid = r_start + span * tm
        seg_len = max(0.36, (span / n_tiers) * 1.28)
        mx, mz = _polar(r_mid, angle)
        use_tile = tip_tile if (tip_tile is not None and i == n_tiers - 1) else tile
        out.append(
            cube(
                f"{prefix}_p{i}",
                (mx - hw, yc - hh, mz - 0.5 * seg_len),
                (mx + hw, yc + hh, mz + 0.5 * seg_len),
                use_tile,
                rot=(pitch, angle, 0.0),
                origin=(mx, yc, mz),
            )
        )


def geodesic_orb(
    out: list[dict[str, Any]],
    cube: Callable[..., dict[str, Any]],
    prefix: str,
    cx: float,
    cy: float,
    cz: float,
    radius: float,
    tile: str,
) -> None:
    """3-axis intersecting faceted sphere — reads as a smooth round metal ball / roller / orb from all angles!"""
    r = radius * 0.86
    out.append(cube(f"{prefix}_o0", (cx - r, cy - r, cz - r), (cx + r, cy + r, cz + r), tile, rot=(0.0, 0.0, 0.0), origin=(cx, cy, cz)))
    out.append(cube(f"{prefix}_o1", (cx - r, cy - r, cz - r), (cx + r, cy + r, cz + r), tile, rot=(0.0, 45.0, 45.0), origin=(cx, cy, cz)))
    out.append(cube(f"{prefix}_o2", (cx - r, cy - r, cz - r), (cx + r, cy + r, cz + r), tile, rot=(45.0, 0.0, 45.0), origin=(cx, cy, cz)))


def roller_wheel(
    out: list[dict[str, Any]],
    cube: Callable[..., dict[str, Any]],
    prefix: str,
    cx: float,
    cy: float,
    cz: float,
    radius: float,
    height: float,
    tile: str,
    hub_tile: str = "layer_metal",
    base_yaw: float = 0.0,
) -> None:
    """True circular multi-faceted 3D perimeter roller wheel with beveled rim and metallic axle cap."""
    hh = 0.5 * height
    r = radius * 0.92
    for i, ang in enumerate((0.0, 30.0, 60.0)):
        out.append(
            cube(
                f"{prefix}_w{i}",
                (cx - r, cy - hh + i * 0.015, cz - r),
                (cx + r, cy + hh - i * 0.015, cz + r),
                tile,
                rot=(0.0, base_yaw + ang, 0.0),
                origin=(cx, cy, cz),
            )
        )
    hr = radius * 0.42
    out.append(
        cube(
            f"{prefix}_hub",
            (cx - hr, cy - hh - 0.14, cz - hr),
            (cx + hr, cy + hh + 0.18, cz + hr),
            hub_tile,
            rot=(0.0, base_yaw + 45.0, 0.0),
            origin=(cx, cy, cz),
        )
    )


def beveled_core_and_emblem(
    spec: dict[str, Any],
    cube: Callable[..., dict[str, Any]],
) -> tuple[list[dict[str, Any]], list[dict[str, Any]], float, float, float]:
    """Circular 12-sided beveled core + recessed anime Burst/God/Cho-Z circular emblem medallion (NO square core!)."""
    sys_kind = spec["system"]
    thick = sys_kind in ("dual_layer", "god_layer", "cho_z")
    y_bot = 3.16
    y_mid = 4.00 if thick else 4.44
    y_top = 4.92 if thick else 4.60

    layer: list[dict[str, Any]] = []
    # Smooth 3-rotated hexagonal-to-12-sided circular core body
    for i, ang in enumerate((0.0, 30.0, 60.0)):
        layer.append(cube(f"core_c{i}", (-1.92, y_bot + i * 0.02, -1.92), (1.92, y_mid - i * 0.02, 1.92), "inner_core", rot=(0.0, ang, 0.0), origin=(0.0, 3.8, 0.0)))

    # Recessed circular God Chip / Cho-Z Metal Ring surrounding the emblem
    if sys_kind in ("god_layer", "cho_z"):
        chip_tile = "layer_metal" if sys_kind == "cho_z" else "layer_edge"
        smooth_ring(layer, cube, "chip_r", 12, 1.82, 2.34, y_mid - 0.12, y_top + 0.10, chip_tile, chamfer=False)

    y_emb = y_top + 0.14
    bezel = "layer_metal" if sys_kind == "cho_z" else "layer_edge"
    emblem: list[dict[str, Any]] = []
    # Circular 12-sided beveled medallion bezel instead of a boxy square!
    for i, ang in enumerate((0.0, 30.0, 60.0)):
        emblem.append(cube(f"emb_bz{i}", (-1.86, y_emb - 0.30 + i * 0.015, -1.86), (1.86, y_emb + 0.12 - i * 0.015, 1.86), bezel, rot=(0.0, ang, 0.0), origin=(0.0, y_emb, 0.0)))
    # Crisp octagonal-framed top emblem medallion plate
    emblem.append(cube("emb_plate", (-1.58, y_emb - 0.04, -1.58), (1.58, y_emb + 0.28, 1.58), "inner_core", origin=(0.0, y_emb, 0.0), top_tile="emblem"))
    # Tapered side lock-pins (angled diamond crests)
    for sgn in (-1, 1):
        px = sgn * 1.92
        emblem.append(cube(f"emb_pin_{sgn}", (px - 0.24, y_emb - 0.10, -0.34), (px + 0.24, y_emb + 0.20, 0.34), "eye_gem", rot=(0.0, 45.0, 0.0), origin=(px, y_emb, 0.0)))

    return layer, emblem, y_bot, y_mid, y_top
