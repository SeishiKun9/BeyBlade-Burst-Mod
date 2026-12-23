"""Ultra-accurate anime 3D Forge Discs (open-spoke hollow rings), Disc Frames, and detailed Drivers for all 55 Beyblades."""

from __future__ import annotations

import math
from typing import Any, Callable

from anime_shapes import geodesic_orb, roller_wheel


def _add_ring_segments(
    cubes: list[dict[str, Any]],
    cube: Callable[..., dict[str, Any]],
    prefix: str,
    n_segs: int,
    r_in: float,
    r_out: float,
    y0: float,
    y1: float,
    tile: str,
    rot_y_offset: float = 0.0,
    origin_y: float = 2.55,
    width_scale: float = 1.0,
    tilt_x: float = 0.0,
) -> None:
    """Build a true hollow circular/polygonal ring from angled segments (leaves clean central cutout!)."""
    step = 360.0 / n_segs
    r_mid = 0.5 * (r_in + r_out)
    seg_w = max(0.35, r_mid * math.tan(math.radians(step / 2.0)) * width_scale)
    for i in range(n_segs):
        ang = i * step + rot_y_offset
        cubes.append(
            cube(
                f"{prefix}_seg_{i}",
                (-seg_w, y0, r_in),
                (seg_w, y1, r_out),
                tile,
                rot=(tilt_x, ang, 0.0),
                origin=(0.0, origin_y, 0.0),
            )
        )


def build_anime_driver_cubes(driver: str, cube: Callable[..., dict[str, Any]]) -> list[dict[str, Any]]:
    """Sculpt anime-accurate Burst Drivers: locking-prong crown, spring collar, hollow free-spin rings, and signature tips."""
    cubes: list[dict[str, Any]] = [
        # Authentic Takara Tomy top locking crown (2 opposing lock tabs that snap into the Energy Layer!)
        cube("drv_lock_a", (-1.52, 1.88, -0.42), (-0.78, 2.24, 0.42), "driver_body", origin=(0, 2.0, 0)),
        cube("drv_lock_b", (0.78, 1.88, -0.42), (1.52, 2.24, 0.42), "driver_body", origin=(0, 2.0, 0)),
        # Octagonal upper lock collar
        cube("drv_collar_a", (-1.48, 1.36, -1.48), (1.48, 1.94, 1.48), "driver_body", origin=(0, 1.65, 0)),
        cube("drv_collar_b", (-1.48, 1.39, -1.48), (1.48, 1.91, 1.48), "driver_body", rot=(0, 45, 0), origin=(0, 1.65, 0)),
        # Recessed mid-spring housing with metallic inner ring accent
        cube("drv_spring_ring", (-1.12, 1.02, -1.12), (1.12, 1.40, 1.12), "disc_metal", rot=(0, 45, 0), origin=(0, 1.2, 0)),
        cube("drv_shaft", (-0.84, 0.62, -0.84), (0.84, 1.12, 0.84), "driver_body", origin=(0, 0.88, 0)),
    ]

    # === ATTACK DRIVERS ===
    if driver == "accel":
        cubes.append(cube("tip_ac_base", (-0.86, 0.0, -0.86), (0.86, 0.68, 0.86), "driver_tip", origin=(0, 0.34, 0)))
        cubes.append(cube("tip_ac_oct", (-0.86, 0.03, -0.86), (0.86, 0.65, 0.86), "driver_tip", rot=(0, 45, 0), origin=(0, 0.34, 0)))
        cubes.append(cube("tip_ac_rim", (-1.28, 0.56, -1.28), (1.28, 0.92, 1.28), "driver_body", rot=(0, 45, 0), origin=(0, 0.74, 0)))
    elif driver == "blow":
        cubes.append(cube("tip_bl_core", (-0.72, 0.0, -0.72), (0.72, 0.68, 0.72), "driver_tip", origin=(0, 0.34, 0)))
        for ang in (0, 60, 120):
            cubes.append(cube(f"tip_bl_fin_{ang}", (-1.48, 0.22, -0.24), (1.48, 0.96, 0.24), "driver_body", rot=(0, ang, 0), origin=(0, 0.58, 0)))
    elif driver == "quake":
        # Dramatically slanted off-center Quake flat tip!
        cubes.append(cube("tip_qk_off", (-0.25, 0.0, 0.22), (1.08, 0.80, 1.55), "driver_tip", rot=(8, 18, -6), origin=(0.4, 0.4, 0.8)))
        cubes.append(cube("tip_qk_guard", (-1.35, 0.56, -1.35), (1.35, 0.98, 1.35), "driver_body", rot=(0, 45, 0), origin=(0, 0.77, 0)))
    elif driver in ("xtreme", "jolt"):
        # Iconic 6-tooth wide rubber star flat!
        cubes.append(cube("tip_xj_core", (-1.05, 0.0, -1.05), (1.05, 0.68, 1.05), "driver_tip", origin=(0, 0.34, 0)))
        for i in range(6):
            ang = i * 60 + (15 if driver == "jolt" else 0)
            cubes.append(cube(f"tip_xj_tooth_{i}", (-0.42, 0.0, 0.65), (0.42, 0.62, 1.48), "driver_tip", rot=(0, ang, 0), origin=(0, 0.31, 0)))
        cubes.append(cube("tip_xj_skirt", (-1.58, 0.64, -1.58), (1.58, 1.06, 1.58), "driver_body", rot=(0, 45, 0), origin=(0, 0.85, 0)))
    elif driver in ("variable", "evolution"):
        # Iconic 6-spike star-rubber Variable / Evolution tip!
        cubes.append(cube("tip_ve_disc", (-1.22, 0.22, -1.22), (1.22, 0.78, 1.22), "driver_tip", rot=(0, 45, 0), origin=(0, 0.5, 0)))
        for i in range(6):
            ang = i * 60
            cubes.append(cube(f"tip_ve_sp_{i}", (-0.30, 0.0, 0.72), (0.30, 0.44, 1.34), "driver_tip", rot=(0, ang, 0), origin=(0, 0.22, 0)))
        cubes.append(cube("tip_ve_center", (-0.52, 0.04, -0.52), (0.52, 0.42, 0.52), "driver_tip", origin=(0, 0.23, 0)))
    elif driver == "jaggy":
        cubes.append(cube("tip_jg_core", (-0.82, 0.0, -0.82), (0.82, 0.68, 0.82), "driver_tip", origin=(0, 0.34, 0)))
        for i in range(6):
            cubes.append(cube(f"tip_jg_t_{i}", (-0.28, 0.04, 0.55), (0.28, 0.62, 1.38), "driver_tip", rot=(0, i * 60, 0), origin=(0, 0.33, 0)))
    elif driver in ("impact", "iron"):
        mat_tip = "layer_metal" if driver == "iron" else "driver_tip"
        cubes.append(cube("tip_ii_core", (-0.96, 0.0, -0.96), (0.96, 0.68, 0.96), mat_tip, origin=(0, 0.34, 0)))
        cubes.append(cube("tip_ii_oct", (-0.96, 0.03, -0.96), (0.96, 0.65, 0.96), mat_tip, rot=(0, 45, 0), origin=(0, 0.34, 0)))
        _add_ring_segments(cubes, cube, "tip_ii_ring", 8, 1.15, 1.58, 0.32, 0.84, "driver_body", origin_y=0.58)
    elif driver in ("hold", "volcanic", "destroy"):
        # Central aggressive tip + TRUE HOLLOW FREE-SPINNING OUTER GUARD RING!
        cubes.append(cube("tip_hvd_core", (-0.82, 0.0, -0.82), (0.82, 0.72, 0.82), "driver_tip", origin=(0, 0.36, 0)))
        if driver == "destroy":
            for i in range(6):
                cubes.append(cube(f"tip_ds_t_{i}", (-0.24, 0.02, 0.52), (0.24, 0.54, 1.12), "driver_tip", rot=(0, i * 60, 0), origin=(0, 0.28, 0)))
        ring_y0 = 0.22 if driver == "destroy" else 0.08
        ring_y1 = 0.64 if driver == "destroy" else 0.58
        _add_ring_segments(cubes, cube, "tip_hvd_ring", 8, 1.48, 2.02, ring_y0, ring_y1, "driver_body", origin_y=0.4)
        for ang in (0, 90):
            cubes.append(cube(f"tip_hvd_spk_{ang}", (-1.55, ring_y0 + 0.14, -0.22), (1.55, ring_y1 - 0.08, 0.22), "driver_body", rot=(0, ang, 0), origin=(0, 0.4, 0)))
    elif driver == "spiral":
        cubes.append(cube("tip_sp_core", (-0.86, 0.0, -0.86), (0.86, 0.70, 0.86), "driver_tip", origin=(0, 0.35, 0)))
        for i in range(6):
            cubes.append(cube(f"tip_sp_fin_{i}", (-0.26, 0.02, 0.52), (0.34, 0.64, 1.42), "driver_tip", rot=(0, i * 60 + 24, 14), origin=(0, 0.33, 0)))
    elif driver in ("reboot", "ultimate_reboot"):
        # Ribbed Reboot barrel + 2 iconic protruding side centrifugal actuator wings!
        cubes.append(cube("tip_rb_body_a", (-1.42, 0.34, -1.42), (1.42, 1.32, 1.42), "driver_body", origin=(0, 0.82, 0)))
        cubes.append(cube("tip_rb_body_b", (-1.42, 0.38, -1.42), (1.42, 1.28, 1.42), "driver_body", rot=(0, 45, 0), origin=(0, 0.82, 0)))
        for ang in (0, 180):
            cubes.append(cube(f"tip_rb_act_{ang}", (-0.42, 0.55, 1.22), (0.42, 1.18, 1.98), "layer_edge", rot=(0, ang, 0), origin=(0, 0.85, 0)))
        tip_t = "driver_tip"
        cubes.append(cube("tip_rb_core", (-0.88, 0.0, -0.88), (0.88, 0.48, 0.88), tip_t, rot=(0, 45, 0), origin=(0, 0.24, 0)))
    elif driver == "hunter":
        cubes.append(cube("tip_ht_core", (-0.62, 0.0, -0.62), (0.62, 0.76, 0.62), "driver_tip", rot=(0, 45, 0), origin=(0, 0.38, 0)))
        _add_ring_segments(cubes, cube, "tip_ht_ring", 6, 0.95, 1.35, 0.58, 1.05, "driver_body", origin_y=0.8)
    elif driver == "sword":
        cubes.append(cube("tip_sw_core", (-1.02, 0.0, -1.02), (1.02, 0.68, 1.02), "driver_tip", rot=(0, 45, 0), origin=(0, 0.34, 0)))
        for ang in (0, 90):
            cubes.append(cube(f"tip_sw_blade_{ang}", (-1.65, 0.22, -0.26), (1.65, 0.98, 0.26), "layer_edge", rot=(0, ang + 45, 0), origin=(0, 0.6, 0)))
    elif driver == "assault":
        cubes.append(cube("tip_as_core", (-1.04, 0.0, -1.04), (1.04, 0.70, 1.04), "driver_tip", rot=(0, 45, 0), origin=(0, 0.35, 0)))
        _add_ring_segments(cubes, cube, "tip_as_ring", 8, 1.18, 1.55, 0.42, 0.88, "driver_body", origin_y=0.65)

    # === DEFENSE DRIVERS ===
    elif driver == "defense":
        geodesic_orb(cubes, cube, "tip_df_b", 0.0, 0.42, 0.0, 0.72, "driver_tip")
        _add_ring_segments(cubes, cube, "tip_df_skirt", 12, 1.22, 1.72, 0.36, 0.86, "driver_body", origin_y=0.6)
    elif driver == "massive":
        geodesic_orb(cubes, cube, "tip_ms_b", 0.0, 0.44, 0.0, 1.15, "driver_tip")
    elif driver == "needle":
        cubes.append(cube("tip_nd_cone", (-0.88, 0.34, -0.88), (0.88, 0.84, 0.88), "driver_tip", rot=(0, 45, 0), origin=(0, 0.58, 0)))
        cubes.append(cube("tip_nd_mid", (-0.56, 0.14, -0.56), (0.56, 0.44, 0.56), "driver_tip", origin=(0, 0.29, 0)))
        cubes.append(cube("tip_nd_pt", (-0.26, 0.0, -0.26), (0.26, 0.22, 0.26), "driver_tip", rot=(0, 45, 0), origin=(0, 0.11, 0)))
    elif driver == "press":
        geodesic_orb(cubes, cube, "tip_pr_b", 0.0, 0.38, 0.0, 0.82, "driver_tip")
        for i in range(6):
            cubes.append(cube(f"tip_pr_rib_{i}", (-0.28, 0.26, 0.82), (0.28, 0.88, 1.72), "driver_body", rot=(0, i * 60, 0), origin=(0, 0.56, 0)))
    elif driver == "orbit":
        # Smooth 3-axis faceted geodesic free-spinning sphere nestled inside 12-seg cup!
        geodesic_orb(cubes, cube, "tip_ob_b", 0.0, 0.44, 0.0, 0.82, "driver_tip")
        _add_ring_segments(cubes, cube, "tip_ob_cup", 12, 1.02, 1.48, 0.52, 1.02, "driver_body", origin_y=0.77)
    elif driver == "bite":
        cubes.append(cube("tip_bt_core", (-0.86, 0.0, -0.86), (0.86, 0.70, 0.86), "driver_tip", origin=(0, 0.35, 0)))
        for i in range(8):
            cubes.append(cube(f"tip_bt_t_{i}", (-0.22, 0.12, 0.62), (0.22, 0.66, 1.44), "driver_tip", rot=(0, i * 45, 0), origin=(0, 0.38, 0)))
    elif driver == "loop":
        # Central geodesic ball + TWO TRUE VERTICAL FREE-SPINNING SIDE ROLLER WHEELS WITH AXLES!
        geodesic_orb(cubes, cube, "tip_lp_b", 0.0, 0.42, 0.0, 0.76, "driver_tip")
        cubes.append(cube("tip_lp_axle", (-2.05, 0.44, -0.22), (2.05, 0.76, 0.22), "disc_metal", origin=(0, 0.6, 0)))
        for sx, sgn in (("l", -1), ("r", 1)):
            cubes.append(cube(f"tip_lp_wh_a_{sx}", (sgn * 1.18 if sgn > 0 else -1.88, 0.16, -0.56), (1.88 if sgn > 0 else -1.18, 1.04, 0.56), "roller_neon", origin=(sgn * 1.53, 0.6, 0)))
            cubes.append(cube(f"tip_lp_wh_b_{sx}", (sgn * 1.22 if sgn > 0 else -1.84, 0.18, -0.54), (1.84 if sgn > 0 else -1.22, 1.02, 0.54), "roller_neon", rot=(30, 0, 0), origin=(sgn * 1.53, 0.6, 0)))
            cubes.append(cube(f"tip_lp_wh_c_{sx}", (sgn * 1.24 if sgn > 0 else -1.82, 0.20, -0.52), (1.82 if sgn > 0 else -1.24, 1.00, 0.52), "roller_neon", rot=(60, 0, 0), origin=(sgn * 1.53, 0.6, 0)))
    elif driver in ("atomic", "yard"):
        # True 3-axis faceted geodesic free-spinning ball + SMOOTH 12-SEG HOLLOW FREE-SPIN GUARD RING!
        geodesic_orb(cubes, cube, "tip_ay_b", 0.0, 0.44, 0.0, 0.86, "driver_tip")
        _add_ring_segments(cubes, cube, "tip_ay_ring", 12, 1.48, 2.04, 0.28, 0.72, "driver_body", origin_y=0.5)
        for ang in (0, 60, 120):
            cubes.append(cube(f"tip_ay_spk_{ang}", (-1.52, 0.44, -0.20), (1.52, 0.64, 0.20), "driver_body", rot=(0, ang, 0), origin=(0, 0.54, 0)))
    elif driver == "revolve":
        cubes.append(cube("tip_rv_pt", (-0.36, 0.0, -0.36), (0.36, 0.66, 0.36), "driver_tip", rot=(0, 45, 0), origin=(0, 0.33, 0)))
        _add_ring_segments(cubes, cube, "tip_rv_saucer", 12, 1.42, 2.18, 0.24, 0.58, "driver_body", origin_y=0.42)
        for ang in (0, 90):
            cubes.append(cube(f"tip_rv_spk_{ang}", (-1.50, 0.36, -0.22), (1.50, 0.54, 0.22), "driver_body", rot=(0, ang, 0), origin=(0, 0.45, 0)))
    elif driver == "guard":
        geodesic_orb(cubes, cube, "tip_gd_b", 0.0, 0.42, 0.0, 0.88, "driver_tip")
        _add_ring_segments(cubes, cube, "tip_gd_bell", 12, 1.38, 1.94, 0.28, 0.86, "driver_body", origin_y=0.58)
    elif driver == "tower":
        cubes.append(cube("tip_tw_col", (-0.98, 0.30, -0.98), (0.98, 1.42, 0.98), "driver_body", rot=(0, 45, 0), origin=(0, 0.86, 0)))
        cubes.append(cube("tip_tw_pt", (-0.42, 0.0, -0.42), (0.42, 0.46, 0.42), "driver_tip", rot=(0, 45, 0), origin=(0, 0.23, 0)))
        for i in range(4):
            cubes.append(cube(f"tip_tw_spk_{i}", (-0.34, 0.72, 0.85), (0.34, 1.16, 1.88), "layer_edge", rot=(0, i * 90 + 45, 0), origin=(0, 0.94, 0)))
    elif driver == "octa":
        _add_ring_segments(cubes, cube, "tip_oc_hex", 8, 0.88, 1.86, 0.14, 0.94, "layer_metal", origin_y=0.54)
        cubes.append(cube("tip_oc_pt", (-0.68, 0.0, -0.68), (0.68, 0.38, 0.68), "driver_tip", rot=(0, 45, 0), origin=(0, 0.19, 0)))
    elif driver == "friction":
        geodesic_orb(cubes, cube, "tip_fr_b", 0.0, 0.38, 0.0, 0.86, "driver_tip")
        _add_ring_segments(cubes, cube, "tip_fr_rub", 12, 1.24, 1.86, 0.12, 0.62, "layer_accent", origin_y=0.38)
    elif driver == "quest":
        cubes.append(cube("tip_qs_neck", (-0.76, 0.56, -0.76), (0.76, 1.12, 0.76), "driver_body", rot=(0, 45, 0), origin=(0, 0.84, 0)))
        cubes.append(cube("tip_qs_dome", (-1.32, 0.26, -1.32), (1.32, 0.66, 1.32), "driver_tip", rot=(0, 45, 0), origin=(0, 0.46, 0)))
        _add_ring_segments(cubes, cube, "tip_qs_lip", 12, 1.35, 2.08, 0.0, 0.38, "driver_tip", origin_y=0.2, tilt_x=18.0)
    elif driver == "prevail":
        geodesic_orb(cubes, cube, "tip_pv_b", 0.0, 0.40, 0.0, 0.88, "driver_tip")
        _add_ring_segments(cubes, cube, "tip_pv_ring", 12, 1.28, 1.88, 0.24, 0.74, "driver_body", origin_y=0.49)
    elif driver == "keep":
        geodesic_orb(cubes, cube, "tip_kp_b", 0.0, 0.44, 0.0, 0.92, "driver_tip")
        _add_ring_segments(cubes, cube, "tip_kp_cup", 12, 1.12, 1.64, 0.56, 1.02, "driver_body", origin_y=0.79)

    # === STAMINA DRIVERS ===
    elif driver in ("survive", "edge", "yielding"):
        # Clean low-friction pointed stamina cone!
        cone_h = 0.92 if driver == "edge" else 0.78
        cubes.append(cube("tip_sv_cone", (-0.96, 0.30, -0.96), (0.96, cone_h, 0.96), "driver_tip", rot=(0, 45, 0), origin=(0, 0.55, 0)))
        cubes.append(cube("tip_sv_mid", (-0.58, 0.12, -0.58), (0.58, 0.42, 0.58), "driver_tip", origin=(0, 0.27, 0)))
        pt_w = 0.42 if driver == "yielding" else 0.28
        cubes.append(cube("tip_sv_pt", (-pt_w, 0.0, -pt_w), (pt_w, 0.22, pt_w), "driver_tip", rot=(0, 45, 0), origin=(0, 0.11, 0)))
        if driver == "yielding":
            _add_ring_segments(cubes, cube, "tip_yd_r", 8, 1.15, 1.62, 0.46, 0.86, "driver_body", origin_y=0.66)
    elif driver == "claw":
        # 4-prong free-spinning stabilizer Claw ring around central sharp stamina cone!
        cubes.append(cube("tip_cl_pt", (-0.42, 0.0, -0.42), (0.42, 0.68, 0.42), "driver_tip", rot=(0, 45, 0), origin=(0, 0.34, 0)))
        for i in range(4):
            cubes.append(cube(f"tip_cl_pr_{i}", (-0.34, 0.18, 0.85), (0.34, 0.82, 1.88), "driver_body", rot=(10, i * 90, 0), origin=(0, 0.5, 0)))
    elif driver in ("gyro", "cycle"):
        # Free-spinning pointed Gyro / Cycle wheel collar!
        cubes.append(cube("tip_gc_pt", (-0.36, 0.0, -0.36), (0.36, 0.68, 0.36), "driver_tip", rot=(0, 45, 0), origin=(0, 0.34, 0)))
        r_out = 1.96 if driver == "cycle" else 1.72
        _add_ring_segments(cubes, cube, "tip_gc_ring", 8, 1.18, r_out, 0.24, 0.76, "driver_tip", origin_y=0.5)
    elif driver == "weight":
        # Heavy wide stamina dome-cone on Zillion Zeus!
        cubes.append(cube("tip_wg_bell", (-1.52, 0.28, -1.52), (1.52, 0.92, 1.52), "driver_body", rot=(0, 45, 0), origin=(0, 0.6, 0)))
        cubes.append(cube("tip_wg_pt", (-0.56, 0.0, -0.56), (0.56, 0.44, 0.56), "driver_tip", rot=(0, 45, 0), origin=(0, 0.22, 0)))
    elif driver == "flugel":
        # Iconic 4-wing turbine-fan Flugel stamina tip!
        cubes.append(cube("tip_fl_pt", (-0.44, 0.0, -0.44), (0.44, 0.68, 0.44), "driver_tip", rot=(0, 45, 0), origin=(0, 0.34, 0)))
        for i in range(4):
            cubes.append(cube(f"tip_fl_fn_{i}", (-0.38, 0.34, 0.72), (0.52, 0.84, 1.98), "driver_tip", rot=(0, i * 90 + 18, 18), origin=(0, 0.58, 0)))
    elif driver == "nothing":
        # Drain Fafnir's spring-loaded white/yellow bouncing Nothing stamina tip!
        cubes.append(cube("tip_nt_cyl", (-1.18, 0.42, -1.18), (1.18, 1.12, 1.18), "driver_body", rot=(0, 45, 0), origin=(0, 0.77, 0)))
        cubes.append(cube("tip_nt_spr", (-0.86, 0.22, -0.86), (0.86, 0.62, 0.86), "layer_accent", origin=(0, 0.42, 0)))
        cubes.append(cube("tip_nt_pt", (-0.56, 0.0, -0.56), (0.56, 0.36, 0.56), "driver_tip", rot=(0, 45, 0), origin=(0, 0.18, 0)))
    elif driver == "planet":
        # Galaxy Zeus's iconic 4-steel-ball Planet ring tip!
        cubes.append(cube("tip_pl_pt", (-0.44, 0.0, -0.44), (0.44, 0.66, 0.44), "driver_tip", rot=(0, 45, 0), origin=(0, 0.33, 0)))
        _add_ring_segments(cubes, cube, "tip_pl_ring", 12, 1.18, 1.84, 0.34, 0.82, "driver_body", origin_y=0.58)
        for i in range(4):
            ang = i * 90 + 45
            bx, bz = 1.56 * math.sin(math.radians(ang)), 1.56 * math.cos(math.radians(ang))
            geodesic_orb(cubes, cube, f"tip_pl_b{i}", bx, 0.48, bz, 0.42, "layer_metal")
    elif driver == "bearing":
        # Legendary ultra-low-friction free-spinning POM Bearing cone + steel bearing race collar!
        cubes.append(cube("tip_br_race", (-1.18, 0.58, -1.18), (1.18, 1.04, 1.18), "layer_metal", rot=(0, 45, 0), origin=(0, 0.81, 0)))
        cubes.append(cube("tip_br_cone", (-0.88, 0.22, -0.88), (0.88, 0.68, 0.88), "driver_tip", rot=(0, 45, 0), origin=(0, 0.45, 0)))
        cubes.append(cube("tip_br_pt", (-0.30, 0.0, -0.30), (0.30, 0.28, 0.30), "driver_tip", rot=(0, 45, 0), origin=(0, 0.14, 0)))
        _add_ring_segments(cubes, cube, "tip_br_sk", 8, 1.38, 1.98, 0.38, 0.76, "driver_body", origin_y=0.57)
    elif driver == "wedge":
        # Sharp forged stainless-steel Wedge metal needle cone!
        cubes.append(cube("tip_wd_col", (-1.15, 0.54, -1.15), (1.15, 1.02, 1.15), "driver_body", rot=(0, 45, 0), origin=(0, 0.78, 0)))
        cubes.append(cube("tip_wd_met", (-0.72, 0.18, -0.72), (0.72, 0.64, 0.72), "layer_metal", rot=(0, 45, 0), origin=(0, 0.41, 0)))
        cubes.append(cube("tip_wd_pt", (-0.28, 0.0, -0.28), (0.28, 0.24, 0.28), "layer_metal", rot=(0, 45, 0), origin=(0, 0.12, 0)))
    elif driver == "eternal":
        # Archer Hercules / Air Knight wide smooth free-spinning white POM saucer + needle tip!
        cubes.append(cube("tip_et_pt", (-0.38, 0.0, -0.38), (0.38, 0.62, 0.38), "driver_tip", rot=(0, 45, 0), origin=(0, 0.31, 0)))
        _add_ring_segments(cubes, cube, "tip_et_pom", 10, 1.15, 2.22, 0.18, 0.56, "driver_tip", origin_y=0.37)
        for ang in (0, 90):
            cubes.append(cube(f"tip_et_sp_{ang}", (-1.28, 0.32, -0.22), (1.28, 0.52, 0.22), "driver_body", rot=(0, ang, 0), origin=(0, 0.42, 0)))
    elif driver == "absorb":
        # Geist Fafnir's spring-loaded free-spinning yellow rubber-rimmed Absorb stamina tip!
        cubes.append(cube("tip_ab_cyl", (-1.16, 0.46, -1.16), (1.16, 1.10, 1.16), "driver_body", rot=(0, 45, 0), origin=(0, 0.78, 0)))
        cubes.append(cube("tip_ab_pt", (-0.42, 0.0, -0.42), (0.42, 0.54, 0.42), "driver_tip", rot=(0, 45, 0), origin=(0, 0.27, 0)))
        _add_ring_segments(cubes, cube, "tip_ab_rub", 8, 1.18, 1.98, 0.18, 0.62, "layer_accent", origin_y=0.40)
    elif driver in ("fusion", "unite", "merge"):
        # Spriggan iconic flat-ring + center sharp stamina pin (rubber-ringed on Unite/Merge!)
        cubes.append(cube("tip_fu_pt", (-0.36, 0.0, -0.36), (0.36, 0.64, 0.36), "driver_tip", rot=(0, 45, 0), origin=(0, 0.32, 0)))
        ring_mat = "roller_neon" if driver in ("unite", "merge") else "driver_tip"
        _add_ring_segments(cubes, cube, "tip_fu_ring", 10, 0.85, 1.68 if driver == "merge" else 1.55, 0.14, 0.62, ring_mat, origin_y=0.38)
        if driver == "merge":
            for i in range(6):
                cubes.append(cube(f"tip_mg_g_{i}", (-0.28, 0.18, 1.38), (0.28, 0.64, 1.88), "driver_body", rot=(0, i * 60, 0), origin=(0, 0.41, 0)))
    elif driver in ("zephyr", "zephyr_dash"):
        # Hollow-centered flat Zephyr / Zephyr' balance tip!
        _add_ring_segments(cubes, cube, "tip_zp_ring", 10, 0.68, 1.58, 0.0, 0.72, "driver_tip", origin_y=0.36)
        cubes.append(cube("tip_zp_col", (-1.18, 0.66, -1.18), (1.18, 1.14, 1.18), "driver_body", rot=(0, 45, 0), origin=(0, 0.90, 0)))
    elif driver == "trans":
        # Mode-changing Trans collar + tapered dual-profile shaft!
        cubes.append(cube("tip_tr_sw", (-1.38, 0.62, -1.38), (1.38, 1.12, 1.38), "layer_accent", rot=(0, 45, 0), origin=(0, 0.87, 0)))
        cubes.append(cube("tip_tr_tip", (-0.88, 0.0, -0.88), (0.88, 0.68, 0.88), "driver_tip", rot=(0, 45, 0), origin=(0, 0.34, 0)))
    elif driver == "liner":
        # Inferno Ifrit wide free-spinning flat-rimmed Liner wheel!
        cubes.append(cube("tip_ln_ax", (-0.98, 0.48, -0.98), (0.98, 1.08, 0.98), "driver_body", rot=(0, 45, 0), origin=(0, 0.78, 0)))
        _add_ring_segments(cubes, cube, "tip_ln_wh", 10, 0.82, 1.92, 0.04, 0.56, "driver_tip", origin_y=0.30)
    elif driver in ("zeta", "zeta_dash"):
        # Iconic 3-mode rotating Zeta / Zeta' tri-tip wheel (Attack/Defense/Stamina)!
        cubes.append(cube("tip_zt_hs", (-1.34, 0.56, -1.34), (1.34, 1.16, 1.34), "driver_body", rot=(0, 45, 0), origin=(0, 0.86, 0)))
        cubes.append(cube("tip_zt_pt", (-0.64, 0.0, -0.64), (0.64, 0.60, 0.64), "driver_tip", rot=(0, 45, 0), origin=(0, 0.30, 0)))
        for ang in (0, 120, 240):
            cubes.append(cube(f"tip_zt_nb_{ang}", (-0.38, 0.30, 0.92), (0.38, 0.82, 1.62), "layer_accent", rot=(0, ang, 0), origin=(0, 0.56, 0)))
    elif driver in ("xtend", "dimension"):
        # Height-adjustable Achilles Xtend / Dimension telescoping balance driver!
        cubes.append(cube("tip_xd_sh", (-1.28, 0.58, -1.28), (1.28, 1.18, 1.28), "driver_body", rot=(0, 45, 0), origin=(0, 0.88, 0)))
        _add_ring_segments(cubes, cube, "tip_xd_rg", 8, 1.08, 1.76, 0.34, 0.76, "layer_edge", origin_y=0.55)
        cubes.append(cube("tip_xd_pt", (-0.72 if driver == "dimension" else -0.58, 0.0, -0.72 if driver == "dimension" else -0.58), (0.72 if driver == "dimension" else 0.58, 0.44, 0.72 if driver == "dimension" else 0.58), "driver_tip", rot=(0, 45, 0), origin=(0, 0.22, 0)))
    elif driver == "operate":
        # Hell Salamander asymmetric shifting Operate balance driver!
        cubes.append(cube("tip_op_hs", (-1.28, 0.52, -1.28), (1.28, 1.12, 1.28), "driver_body", rot=(0, 45, 0), origin=(0, 0.82, 0)))
        cubes.append(cube("tip_op_pt", (-0.32, 0.0, -0.62), (0.98, 0.58, 0.68), "driver_tip", rot=(0, 25, 0), origin=(0.33, 0.29, 0.03)))
        cubes.append(cube("tip_op_wg", (-1.58, 0.28, -0.45), (-0.78, 0.76, 0.45), "layer_accent", origin=(-1.18, 0.52, 0)))
    else:
        raise ValueError(f"Unknown driver: {driver}")

    return cubes


def build_anime_disc_cubes(disc: str, frame: str | None, cube: Callable[..., dict[str, Any]]) -> list[dict[str, Any]]:
    """Sculpt open-spoke hollow die-cast Forge Discs with authentic silhouette cutouts + hollow outer Disc Frames."""
    # Compact central lock hub (r=1.85) so every disc has REAL negative-space cutouts around the hub!
    cubes: list[dict[str, Any]] = [
        cube("disc_core_a", (-1.85, 2.10, -1.85), (1.85, 3.00, 1.85), "disc_metal", origin=(0, 2.55, 0)),
        cube("disc_core_b", (-1.85, 2.13, -1.85), (1.85, 2.97, 1.85), "disc_metal", rot=(0, 45, 0), origin=(0, 2.55, 0)),
    ]

    if disc == "integrated":
        # Nightmare Longinus integrated 4-dragon lower metal fangs!
        for i, ang in enumerate((0, 90, 180, 270)):
            cubes.append(cube(f"disc_nl_f_{i}", (-1.35, 1.96, 1.75), (1.65, 3.16, 4.65), "layer_metal", rot=(0, ang + 22, 0), origin=(0, 2.55, 0)))
    elif disc in ("0", "00", "heavy", "central", "armed", "ring", "limited", "outer", "spread", "infinity", "polish", "knuckle"):
        # Hollow heavy circular metal weight ring connected by 2 or 4 forged spokes!
        r_in = 3.25 if disc in ("outer", "spread") else (2.65 if disc in ("0", "00", "heavy", "infinity") else 2.55)
        r_out = 4.55 if disc in ("outer", "spread") else (4.35 if disc == "00" else (4.25 if disc in ("0", "infinity") else 3.95))
        _add_ring_segments(cubes, cube, "disc_ring", 12, r_in, r_out, 2.02, 3.10, "disc_metal")
        spokes = (0, 90) if disc in ("outer", "heavy", "central", "ring", "spread", "polish", "knuckle") else (0, 180)
        for ang in spokes:
            cubes.append(cube(f"disc_spk_{ang}", (-0.68, 2.12, -r_in - 0.15), (0.68, 2.98, r_in + 0.15), "disc_metal", rot=(0, ang, 0), origin=(0, 2.55, 0)))
        if disc in ("0", "00", "infinity"):
            for ang in (0, 180):
                cubes.append(cube(f"disc_0_w_{ang}", (-1.75, 1.94, 3.25), (1.75, 3.18, 4.68 if disc == "00" else 4.62), "disc_metal", rot=(0, ang, 0), origin=(0, 2.55, 0)))
    elif disc in ("1", "1dash", "magnum"):
        # Asymmetrical heavy sword-arrow counterweight disc!
        cubes.append(cube("disc_1_head", (-2.15, 1.96, 1.65), (2.15, 3.14, 4.75), "disc_metal", origin=(0, 2.55, 0)))
        cubes.append(cube("disc_1_tip", (-1.15, 2.02, 4.35), (1.15, 3.08, 5.25), "disc_metal", origin=(0, 2.55, 0)))
        cubes.append(cube("disc_1_tail", (-1.35, 2.12, -3.55), (1.35, 2.98, -1.65), "disc_metal", origin=(0, 2.55, 0)))
        for sx in (-1, 1):
            cubes.append(cube(f"disc_1_side_{sx}", (sx * 1.65 if sx > 0 else -3.25, 2.14, -1.25), (3.25 if sx > 0 else -1.65, 2.96, 1.85), "disc_metal", origin=(0, 2.55, 0)))
    elif disc in ("2", "oval", "wing", "aero", "vertical", "down", "upper"):
        # Streamlined twin-wing / twin-bar balanced disc!
        for ang in (0, 180):
            cubes.append(cube(f"disc_2_arm_{ang}", (-1.65, 2.04, 1.65), (1.75, 3.08, 4.45), "disc_metal", rot=(0, ang + (14 if disc in ("wing", "aero") else 0), 0), origin=(0, 2.55, 0)))
            cubes.append(cube(f"disc_2_arc_{ang}", (-2.25, 2.10, 3.05), (2.25, 3.02, 4.15), "disc_metal", rot=(0, ang, 0), origin=(0, 2.55, 0)))
    elif disc in ("3", "boost", "triple"):
        for i in range(3):
            ang = i * 120
            cubes.append(cube(f"disc_3_arm_{i}", (-1.15, 2.04, 1.65), (1.45, 3.08, 4.35), "disc_metal", rot=(0, ang + 12, 0), origin=(0, 2.55, 0)))
            cubes.append(cube(f"disc_3_rim_{i}", (-1.75, 2.10, 3.15), (1.75, 3.02, 4.15), "disc_metal", rot=(0, ang, 0), origin=(0, 2.55, 0)))
    elif disc in ("4", "force", "gravity", "bumper"):
        for i in range(4):
            ang = i * 90
            cubes.append(cube(f"disc_4_arm_{i}", (-1.05, 2.04, 1.65), (1.35, 3.08, 4.35), "disc_metal", rot=(0, ang + (14 if disc == "force" else 0), 0), origin=(0, 2.55, 0)))
            cubes.append(cube(f"disc_4_pad_{i}", (-1.55, 2.08, 3.15), (1.55, 3.04, 4.25), "disc_metal", rot=(0, ang, 0), origin=(0, 2.55, 0)))
    elif disc == "quarter":
        cubes.append(cube("disc_q_arc", (-2.95, 2.00, 1.65), (2.95, 3.14, 4.45), "disc_metal", rot=(0, 18, 0), origin=(0, 2.55, 0)))
        cubes.append(cube("disc_q_tail", (-1.15, 2.18, -3.55), (1.15, 2.94, -1.75), "disc_metal", origin=(0, 2.55, 0)))
    elif disc in ("5", "jerk", "yell", "10"):
        for i in range(5):
            ang = i * 72
            cubes.append(cube(f"disc_5_arm_{i}", (-0.88, 2.04, 1.65), (1.08, 3.08, 4.42), "disc_metal", rot=(0, ang + 10, 0), origin=(0, 2.55, 0)))
            if disc == "10":
                cubes.append(cube(f"disc_10_rim_{i}", (-1.45, 2.08, 3.25), (1.45, 3.04, 4.28), "disc_metal", rot=(0, ang, 0), origin=(0, 2.55, 0)))
    elif disc in ("6", "7", "8", "8dash", "nine", "11"):
        n_b = {"6": 6, "7": 7, "8": 8, "8dash": 8, "nine": 9, "11": 11}[disc]
        for i in range(n_b):
            cubes.append(cube(f"disc_n_b_{i}", (-0.62, 2.04, 1.75), (0.68, 3.08, 4.35), "disc_metal", rot=(0, i * (360.0 / n_b), 0), origin=(0, 2.55, 0)))
    elif disc in ("12", "13"):
        # Razor-sharp slanted 2-wing Cho-Z blade disc!
        for ang in (0, 180):
            cubes.append(cube(f"disc_rz_arm_{ang}", (-1.65, 2.10, 1.65), (1.85, 2.98, 4.55), "disc_metal", rot=(-6, ang + (14 if disc == "13" else 0), 0), origin=(0, 2.55, 0)))
            cubes.append(cube(f"disc_rz_edge_{ang}", (-0.85, 2.16, 3.65), (1.95, 2.92, 4.85), "layer_metal", rot=(-8, ang + 22, 0), origin=(0, 2.55, 0)))
    elif disc == "zenith":
        for i in range(5):
            ang = i * 72
            cubes.append(cube(f"disc_zn_arm_{i}", (-0.92, 2.02, 1.75), (0.92, 3.10, 4.35), "disc_metal", rot=(0, ang, 0), origin=(0, 2.55, 0)))
            cubes.append(cube(f"disc_zn_rub_{i}", (-0.56, 2.10, 3.45), (0.56, 3.02, 4.78), "disc_frame", rot=(0, ang, 0), origin=(0, 2.55, 0)))
    else:
        raise ValueError(f"Unknown disc: {disc}")

    # === HOLLOW OUTER DISC FRAMES ===
    if frame == "vortex":
        for i in range(3):
            cubes.append(cube(f"frm_vx_{i}", (-1.35, 2.18, 3.45), (2.25, 2.92, 4.95), "disc_frame", rot=(0, i * 120 - 18, 0), origin=(0, 2.55, 0)))
    elif frame == "glaive":
        for i in range(2):
            cubes.append(cube(f"frm_gv_{i}", (-2.35, 2.18, 3.55), (2.35, 2.92, 4.95), "disc_frame", rot=(0, i * 180, 0), origin=(0, 2.55, 0)))
        _add_ring_segments(cubes, cube, "frm_gv_r", 8, 3.75, 4.45, 2.22, 2.86, "disc_frame")
    elif frame == "bump":
        for i in range(8):
            cubes.append(cube(f"frm_bp_{i}", (-0.95, 2.14, 3.65), (0.95, 2.96, 4.92), "disc_frame", rot=(0, i * 45, 0), origin=(0, 2.55, 0)))
    elif frame == "star":
        for i in range(5):
            cubes.append(cube(f"frm_st_{i}", (-0.95, 2.16, 3.35), (0.95, 2.94, 5.05), "disc_frame", rot=(0, i * 72 + 12, 0), origin=(0, 2.55, 0)))
    elif frame in ("hit", "under", "lift", "cross"):
        for i in range(4):
            cubes.append(cube(f"frm_qd_{i}", (-1.45, 2.16, 3.55), (1.45, 2.94, 4.92), "disc_frame", rot=(0, i * 90 + (0 if frame == "cross" else 20), 0), origin=(0, 2.55, 0)))
    elif frame in ("flow", "reach", "expand", "wall"):
        r_out = 5.18 if frame == "expand" else (4.82 if frame == "wall" else 4.92)
        y0_f = 1.65 if frame == "wall" else 2.18
        _add_ring_segments(cubes, cube, "frm_sta_r", 10, 3.68, r_out, y0_f, 2.92, "disc_frame")
    elif frame == "turn":
        for i in range(2):
            cubes.append(cube(f"frm_tn_{i}", (-2.15, 2.14, 3.45), (2.15, 2.96, 5.02), "disc_frame", rot=(0, i * 180 + 18, 0), origin=(0, 2.55, 0)))
    elif frame == "meteor":
        for i in range(5):
            cubes.append(cube(f"frm_mt_{i}", (-1.05, 2.16, 3.45), (1.35, 2.94, 4.98), "disc_frame", rot=(0, i * 72 + 15, 0), origin=(0, 2.55, 0)))

    return cubes
