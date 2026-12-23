"""Ultra-accurate anime 3D sculpted Energy Layers for all 18 Balance-Type Beyblades (Burst, Evolution, Turbo).

Reference-verified silhouettes using curved/tapered/beveled anime_shapes primitives:
  - Spriggan Line (Spriggan, Storm, Legend, Requiem, Cho-Z): Twin sweeping crimson-gold battle axes + black rubber S-arcs + Cho-Z metal burst-stoppers!
  - Achilles Line (Z Achilles, Cho-Z Achilles): Twin crimson-gold broadswords + twin royal-blue beveled kite shields + Cho-Z metal wings!
  - Hell Salamander: 5-blade crimson-purple sweeping flame talons alternating with 5 curved defensive crescent crests!
  - Dead Hades: Heavy 6-sided hexagonal obsidian-magenta armor chassis + 6 forged iron-clad reaper blades!
  - Alter Chronos: Asymmetric hourglass ring with eccentric gold counterbalance arc & twin scythe-hand blades!
  - Neptune / Gaia / Ifrit / Dranzer / Driger: Iconic swept waves, titan cleave shield, flame horns, 4 phoenix wings, white tiger fangs!
"""

from __future__ import annotations

from typing import Any, Callable

from anime_shapes import (
    beveled_core_and_emblem,
    curved_arc,
    pointed_spike,
    smooth_ring,
    swept_blade,
)


def build_anime_balance_layer_cubes(spec: dict[str, Any], cube: Callable[..., dict[str, Any]]) -> tuple[list[dict[str, Any]], list[dict[str, Any]]]:
    """Sculpt all 18 Balance-Type Energy Layers with curved, tapered, and beveled anime silhouettes."""
    key = spec["id"]
    layer, emblem, y_bot, y_mid, y_top = beveled_core_and_emblem(spec, cube)

    # === 1. SPRIGGAN LINE (5): Twin Crimson-Gold Sweeping Battle Axes + Rubber S-Arcs & Cho-Z Burst-Stoppers! ===
    if key in (
        "spriggan_spread_fusion",
        "storm_spriggan_knuckle_unite",
        "legend_spriggan_7_merge",
        "spriggan_requiem_0_zeta",
        "cho_z_spriggan_0wall_zeta_dash",
    ):
        is_single = key == "spriggan_spread_fusion"
        is_dual = key == "storm_spriggan_knuckle_unite"
        is_legend = key == "legend_spriggan_7_merge"
        is_req = key == "spriggan_requiem_0_zeta"
        is_choz = key == "cho_z_spriggan_0wall_zeta_dash"
        y0 = 3.24 if is_single else 3.88
        y1 = 4.54 if is_single else 4.94

        smooth_ring(layer, cube, "sp_r", 12, 3.05, 4.72, y_bot, y_mid + 0.12, "layer_primary", chamfer=True)
        for i in range(2):
            ang = i * 180.0
            # Heavy iconic Spriggan battle-axe sweeping crest!
            swept_blade(
                layer, cube, f"sp_ax{i}", ang,
                [(2.75, 0.0, 1.18, 0.94), (4.45, -14.0, 1.32, 1.00), (5.92, -30.0, 0.90, 0.88), (6.48 if (is_req or is_choz) else 6.18, -44.0, 0.36, 0.64)],
                y0, y1 + 0.06, "layer_metal" if is_choz else "layer_primary", edge_tile="layer_accent", pitch_start=-6.0, pitch_end=-12.0, roll_deg=18.0,
            )
            # Counter-sweep gold S-blade horn
            pointed_spike(layer, cube, f"sp_hn{i}", ang + 90.0, 3.15, 6.08 if not is_single else 5.75, 1.08, y0 + 0.06, y1 + 0.08, "layer_accent", tip_tile="layer_edge", pitch=-8.0, tiers=3)
            if is_req or is_choz:
                # Iconic dark rubber spin-stealing S-contact arcs along the perimeter!
                curved_arc(layer, cube, f"sp_rb{i}", ang + 52.0, 44.0, 4.45, 5.78, y0 + 0.04, y1 + 0.08, "roller_neon", segs=3, tilt_x=-4.0)
            if is_choz or is_legend:
                # Cho-Z metal burst-stopper wing / Legend metal axe inlays!
                pointed_spike(layer, cube, f"sp_mt{i}", ang + 145.0, 3.45, 5.88, 0.72, y0 + 0.10, y1 + 0.12, "layer_metal", tip_tile="layer_edge", pitch=-6.0, tiers=2)
            elif is_dual:
                curved_arc(layer, cube, f"sp_st{i}", ang + 48.0, 38.0, 4.25, 5.35, y0 + 0.08, y1 + 0.04, "layer_edge", segs=2, tilt_x=-5.0)

    # === 2. ACHILLES LINE (2): Twin Crimson-Gold Broadswords + Twin Royal-Blue Beveled Shields! ===
    elif key in ("z_achilles_11_xtend", "cho_z_achilles_00_dimension"):
        is_choz = key == "cho_z_achilles_00_dimension"
        y0, y1 = 3.88, 4.96
        smooth_ring(layer, cube, "ac_r", 12, 3.10, 4.78, y_bot, y_mid + 0.14, "layer_primary", chamfer=True)
        for i in range(2):
            ang = i * 180.0
            # Iconic double-edged crimson & silver Achilles Broadsword tips!
            pointed_spike(layer, cube, f"ac_sw{i}", ang, 2.55, 6.72 if is_choz else 6.45, 1.35, y0, y1 + 0.08, "layer_metal", tip_tile="layer_edge", pitch=-7.0, tiers=3)
            # Swept crimson sword-guard shoulders
            for sgn in (-1, 1):
                swept_blade(
                    layer, cube, f"ac_gd{i}_{sgn}", ang + sgn * 22.0,
                    [(3.25, 0.0, 0.78, 0.90), (4.85, sgn * 14.0, 0.62, 0.78)],
                    y0 + 0.06, y1 + 0.06, "layer_primary", edge_tile="layer_edge", pitch_start=-5.0, pitch_end=-9.0, roll_deg=14.0,
                )
            # Royal-blue beveled Achilles Kite Shields on the flanks (90° & 270°)!
            curved_arc(layer, cube, f"ac_sh{i}", ang + 90.0, 62.0, 4.15, 5.92 if is_choz else 5.65, y0, y1 + 0.06, "layer_accent", segs=4, tilt_x=-6.0)
            if is_choz:
                # Cho-Z Awakening gold-rimmed metal Burst-Stopper wings!
                curved_arc(layer, cube, f"ac_cz{i}", ang + 90.0, 38.0, 5.05, 6.18, y0 + 0.18, y1 + 0.12, "layer_edge", segs=3, tilt_x=-8.0)

    # === 3. HELL SALAMANDER: 5 Sweeping Flame Blades + 5 Alternating Defensive Crescent Crests! ===
    elif key == "hell_salamander_12_operate":
        y0, y1 = 3.88, 4.94
        smooth_ring(layer, cube, "hs_r", 15, 3.15, 4.82, y_bot, y_mid + 0.12, "layer_primary", chamfer=True)
        for i in range(5):
            ang = i * 72.0
            # Left-spin sweeping crimson-metal Salamander attack blade
            swept_blade(
                layer, cube, f"hs_bl{i}", ang,
                [(3.15, 0.0, 0.96, 0.92), (4.85, 16.0, 0.88, 0.94), (6.35, 32.0, 0.34, 0.68)],
                y0, y1 + 0.06, "layer_accent", edge_tile="layer_metal", pitch_start=-6.0, pitch_end=-12.0, roll_deg=16.0,
            )
            # Alternating 5-blade defensive crescent crest (forms 10-blade Barrage silhouette!)
            curved_arc(layer, cube, f"hs_df{i}", ang + 36.0, 28.0, 4.35, 5.62, y0 + 0.08, y1 + 0.04, "layer_edge", segs=2, tilt_x=-5.0)

    # === 4. DEAD HADES: Heavy 6-Sided Hexagonal Obsidian-Magenta Frame + 6 Forged Reaper Blades! ===
    elif key == "dead_hades_11turn_zephyr_dash":
        y0, y1 = 3.88, 4.98
        smooth_ring(layer, cube, "dh_hex", 6, 3.25, 5.15, y_bot, y_mid + 0.18, "layer_primary", chamfer=True, bevel_tile="layer_accent")
        for i in range(6):
            ang = i * 60.0
            pointed_spike(layer, cube, f"dh_bl{i}", ang, 3.25, 6.38, 1.15, y0, y1 + 0.08, "layer_metal", tip_tile="layer_edge", pitch=-6.0, tiers=3)
            curved_arc(layer, cube, f"dh_ac{i}", ang + 30.0, 34.0, 4.45, 5.65, y0 + 0.10, y1 + 0.08, "layer_accent", segs=2, tilt_x=-5.0)

    # === 5. ALTER CHRONOS: Asymmetric Hourglass Ring + Eccentric Gold Balance Arc & Scythe Hands! ===
    elif key == "alter_chronos_6meteor_trans":
        y0, y1 = 3.88, 4.92
        smooth_ring(layer, cube, "acn_r", 14, 3.10, 4.78, y_bot, y_mid + 0.12, "layer_primary", chamfer=True)
        # Heavy eccentric gold stamina-side half arc (iconic dual-face Chronos asymmetry!)
        curved_arc(layer, cube, "acn_st", 0.0, 140.0, 4.25, 5.88, y0, y1 + 0.06, "layer_accent", segs=6, tilt_x=-4.0)
        # Opposite aggressive crimson-purple twin clock-hand attack blades!
        for i, ang in enumerate((155.0, 205.0)):
            swept_blade(
                layer, cube, f"acn_hd{i}", ang,
                [(2.85, 0.0, 1.04, 0.92), (4.65, -16.0, 0.96, 0.96), (6.32, -32.0, 0.34, 0.66)],
                y0, y1 + 0.08, "layer_edge", edge_tile="layer_accent", pitch_start=-7.0, pitch_end=-13.0, roll_deg=18.0,
            )

    # === 6. NEPTUNE & NOVA NEPTUNE: Sleek Oval Tidal Shell + Twin Swept Wave Crest Fins! ===
    elif key in ("neptune_armed_zephyr", "nova_neptune_vertical_trans"):
        is_nova = key == "nova_neptune_vertical_trans"
        y0 = 3.88 if is_nova else 3.24
        y1 = 4.90 if is_nova else 4.54
        smooth_ring(layer, cube, "np_r", 14, 3.15, 4.78, y_bot, y_mid + 0.10, "layer_primary", chamfer=True)
        for i in range(2):
            ang = i * 180.0
            swept_blade(
                layer, cube, f"np_wv{i}", ang,
                [(2.85, 0.0, 1.15, 0.92), (4.55, -20.0, 1.18, 0.96), (6.05 if is_nova else 5.75, -42.0, 0.44, 0.72)],
                y0, y1 + 0.06, "layer_accent", edge_tile="layer_edge", pitch_start=-6.0, pitch_end=-11.0, roll_deg=18.0,
            )
            curved_arc(layer, cube, f"np_sh{i}", ang + 90.0, 56.0, 4.15, 5.45, y0 + 0.04, y1 + 0.02, "layer_primary", segs=3, tilt_x=-4.0)

    # === 7. GIGANT GAIA: Heavy Asymmetric Emerald-Gold Titan Cleave Blade + Mountain Shield! ===
    elif key == "gigant_gaia_quarter_fusion":
        y0, y1 = 3.88, 4.92
        smooth_ring(layer, cube, "gg_r", 12, 3.15, 4.85, y_bot, y_mid + 0.14, "layer_primary", chamfer=True)
        # Massive eccentric titan axe-cleave on one side + heavy armored shield arc opposite!
        swept_blade(
            layer, cube, "gg_clv", 0.0,
            [(2.75, 0.0, 1.45, 0.96), (4.65, -14.0, 1.55, 1.00), (6.38, -28.0, 0.78, 0.84)],
            y0, y1 + 0.10, "layer_accent", edge_tile="layer_edge", pitch_start=-6.0, pitch_end=-11.0, roll_deg=18.0,
        )
        curved_arc(layer, cube, "gg_sh", 180.0, 125.0, 4.25, 5.72, y0, y1 + 0.06, "layer_primary", segs=5, tilt_x=-5.0)
        for ang in (95.0, 265.0):
            pointed_spike(layer, cube, f"gg_sp_{int(ang)}", ang, 3.45, 5.68, 0.88, y0 + 0.06, y1 + 0.04, "layer_edge", pitch=-7.0, tiers=2)

    # === 8. INFERNO IFRIT: Blazing Twin Volcanic Flame Horns + Curved Magma Shoulders! ===
    elif key == "inferno_ifrit_magnum_liner":
        y0, y1 = 3.88, 4.92
        smooth_ring(layer, cube, "if_r", 12, 3.10, 4.72, y_bot, y_mid + 0.12, "layer_primary", chamfer=True)
        for i in range(2):
            ang = i * 180.0
            swept_blade(
                layer, cube, f"if_fl{i}", ang,
                [(2.75, 0.0, 1.15, 0.92), (4.55, -18.0, 1.12, 0.98), (6.22, -38.0, 0.40, 0.70)],
                y0, y1 + 0.08, "layer_accent", edge_tile="layer_edge", pitch_start=-7.0, pitch_end=-14.0, roll_deg=20.0,
            )
            pointed_spike(layer, cube, f"if_hn{i}", ang + 90.0, 3.25, 5.88, 0.95, y0 + 0.04, y1 + 0.06, "layer_primary", tip_tile="layer_edge", pitch=-8.0, tiers=2)

    # === 9. DRANZER SPIRAL & DRANZER FLAME: Iconic 4-Wing Crimson-Cobalt Phoenix Flame Blades! ===
    elif key in ("dranzer_spiral_spread_trans", "dranzer_flame_yell_zeta"):
        is_flame = key == "dranzer_flame_yell_zeta"
        y0 = 3.88 if is_flame else 3.24
        y1 = 4.92 if is_flame else 4.54
        smooth_ring(layer, cube, "dz_r", 12, 3.05, 4.65, y_bot, y_mid + 0.12, "layer_accent", chamfer=True)
        for i in range(4):
            ang = i * 90.0
            swept_blade(
                layer, cube, f"dz_wg{i}", ang,
                [(2.65, 0.0, 1.05, 0.92), (4.45, -16.0, 1.02, 0.98), (6.18 if is_flame else 5.82, -34.0, 0.36, 0.68)],
                y0, y1 + 0.08, "layer_primary", edge_tile="layer_edge", pitch_start=-7.0, pitch_end=-13.0, roll_deg=18.0,
            )

    # === 10. DRIGER SLASH & DRIGER FANG: Silver-White Twin Tiger Claws + Blue Armored Mane! ===
    else:
        is_fang = key == "driger_fang_0_xtend"
        y0, y1 = 3.88, 4.94
        smooth_ring(layer, cube, "dg_r", 14, 3.12, 4.76, y_bot, y_mid + 0.12, "layer_primary", chamfer=True)
        for i in range(2):
            ang = i * 180.0
            # Iconic curved white-tiger uppercut fang claws!
            swept_blade(
                layer, cube, f"dg_cl{i}", ang,
                [(2.75, 0.0, 1.18, 0.94), (4.55, -16.0, 1.15, 0.98), (6.32 if is_fang else 6.02, -34.0, 0.42, 0.72)],
                y0, y1 + 0.08, "layer_metal" if is_fang else "layer_primary", edge_tile="layer_edge", pitch_start=-7.0, pitch_end=-13.0, roll_deg=18.0,
            )
            curved_arc(layer, cube, f"dg_mn{i}", ang + 90.0, 62.0, 4.18, 5.58, y0 + 0.04, y1 + 0.04, "layer_accent", segs=3, tilt_x=-5.0)

    return layer, emblem
