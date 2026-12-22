"""All 24 canonical Defense-Type Beyblades across Beyblade Burst (Single + Dual), Evolution (God), and Turbo (Cho-Z)."""

from __future__ import annotations

from typing import Any, Callable

DEFENSE_EMBLEM_GLYPHS: dict[str, list[str]] = {
    "kerbeus": [
        "................",
        ".AA...EEEE...AA.",
        ".AEEA.EHHHE.AEEA",
        ".AEPAEEPPPEEAEP.",
        "..APPPPHHHPPPPA.",
        "..APPHPPPPPHPPA.",
        "...APPPPPPPPPA..",
        "...APPAHHAPPPA..",
        "....APAAAAAPA...",
        "....AEH..HEA....",
        "....AEE..EEA....",
        ".....AEEEEA.....",
        "......AAAA......",
        ".......AA.......",
        "................",
        "................",
    ],
    "wyvern": [
        "................",
        ".EE..........EE.",
        ".EHH........HHE.",
        "..EHH..AA..HHE..",
        "..EHHAAPPPAAHE..",
        "...EEAPHHPAEE...",
        "....AAPPPPAA....",
        "....APPHHPPA....",
        "...AAPPPPPPA....",
        "..AA.APPPPA.AA..",
        "..A...AEEA...A..",
        "......AHHA......",
        ".......EE.......",
        ".......HH.......",
        "................",
        "................",
    ],
    "unicorn": [
        ".......HH.......",
        "......EHHE......",
        "......EHHE......",
        ".....EEHHEE.....",
        "....EEAAAAEE....",
        "...EAPPPPPPAE...",
        "...APPHPPPHPA...",
        "...APPPPPPPPA...",
        "....APAAAAAPA...",
        "....EAPPPPAE....",
        ".....EEHHEE.....",
        "......EEEE......",
        "......AAAA......",
        ".......AA.......",
        "................",
        "................",
    ],
    "evil_eye": [
        "................",
        "....EEEEEEEE....",
        "..EEHHHHHHHHHE..",
        ".EHH..AAAA..HHE.",
        ".EH..APPPPA..HE.",
        ".E..APHHHHPA..E.",
        ".E..APHAAHPA..E.",
        ".E..APHAAHPA..E.",
        ".E..APHHHHPA..E.",
        ".EH..APPPPA..HE.",
        ".EHH..AAAA..HHE.",
        "..EEHHHHHHHHHE..",
        "....EEEEEEEE....",
        "................",
        "................",
        "................",
    ],
    "quetzalcoatl": [
        "................",
        "..EE..AAAA..EE..",
        ".EHHHAEEEEAHHHE.",
        "..EHHAPPPPAHHE..",
        "...EAPPHHPPAE...",
        "..AAAPPPPPPPAA..",
        ".AAAPPAEEAPPAAA.",
        "..AAAPPPPPPPAA..",
        "...EE.AAAA.EE...",
        "....E.EHHHE.E...",
        "......EEEE......",
        ".....AAHHAA.....",
        "......AAAA......",
        "................",
        "................",
        "................",
    ],
    "anubis": [
        "................",
        "..EE........EE..",
        "..EHE......EHE..",
        "..EHE......EHE..",
        "...EHEAAAAEHE...",
        "...EAPPPPPPAE...",
        "...APPHPPPHPA...",
        "....APPPPPPA....",
        "....APAAAAAPA...",
        ".....APPPPA.....",
        ".....AEHHEA.....",
        "......AEEA......",
        "......AAAA......",
        ".......HH.......",
        "................",
        "................",
    ],
    "baldur": [
        ".......HH.......",
        ".....EEEEEE.....",
        "...EEHHHHHHEE...",
        "..EHHAEEEEAHHE..",
        ".EHHAPPPPPPAHHE.",
        ".EHAPPHHHHPPAHE.",
        ".EHAPHAAAAHPAHE.",
        ".EHAPPHHHHPPAHE.",
        ".EHHAPPPPPPAHHE.",
        "..EHHAEEEEAHHE..",
        "...EEHHHHHHEE...",
        ".....EEEEEE.....",
        ".......HH.......",
        "................",
        "................",
        "................",
    ],
    "satan": [
        "................",
        ".EE..........EE.",
        ".EHE........EHE.",
        "..EHE.AAAA.EHE..",
        "...EEAPPPPAEE...",
        "..AAPPHPPPHPAA..",
        "..APPPPPPPPPPA..",
        "...APPAHHAPPA...",
        "...AA.AAAA.AA...",
        "..EE.EHHHHE.EE..",
        ".EHH..EEEE..HHE.",
        "..EE..AAAA..EE..",
        ".......HH.......",
        "................",
        "................",
        "................",
    ],
    "jinnius": [
        "................",
        "....EEEEEEEE....",
        "..EEHHAAAAHHEE..",
        ".EHH..PPPP..HHE.",
        "..E..PPHHPP..E..",
        "...AAPPPPPPA....",
        "..AAPPAEEAPPA...",
        "...AAPPPPPPA....",
        "....EEAAAAEE....",
        "...EHH....HHE...",
        "..EEHH....HHEE..",
        "....EEHHHHHE....",
        "......EEEE......",
        "................",
        "................",
        "................",
    ],
    "bahamut": [
        "................",
        "...EEEEEEEEEE...",
        "..EHHHHHHHHHHE..",
        ".EHH..AAAA..HHE.",
        ".EH..APPPPA..HE.",
        "..E.APHPPHPA.E..",
        "..E.APPPPPPA.E..",
        ".EH..APAAAPA..E.",
        ".EHH..EHHHE..HE.",
        "..EEHH.EEE.HHE..",
        "...EEHHHHHHHE...",
        ".....EEEEEE.....",
        "......AAAA......",
        "................",
        "................",
        "................",
    ],
    "regulus": [
        "................",
        "..E..EE..EE..E..",
        ".EHEEHH..HHEEHE.",
        ".EHHAAAAAAAAHHE.",
        "..AAPPPPPPPPAA..",
        ".EAPPHPPPPPHPAE.",
        ".EAPPPPPPPPPPPAE",
        "..EAPPAHHAPPAE..",
        "...EAPAAAAAPE...",
        "...EE.EEEE.EE...",
        "....E.EHHHE.E...",
        ".....EEEEEE.....",
        "......AAAA......",
        "................",
        "................",
        "................",
    ],
    "orichalcum": [
        "................",
        ".....EEEEEE.....",
        "....EHHHHHHE....",
        "...EHAPPPPAHE...",
        "..EHAPHHHHPAHE..",
        ".EHAPPHAAHPPAHE.",
        ".EHAPPHAAHPPAHE.",
        "..EHAPHHHHPAHE..",
        "...EHAPPPPAHE...",
        "....EHHHHHHE....",
        ".....EEEEEE.....",
        "......AAAA......",
        ".......HH.......",
        "................",
        "................",
        "................",
    ],
    "forneus": [
        ".......HH.......",
        "......EHHE......",
        ".....EEHHEE.....",
        "...EEAAPPPAAE...",
        "..EHHAPPPPPAHHE.",
        ".EHHAPPHHPPAHHE.",
        ".EHHAPPPPPPAHHE.",
        "..EE.APPPPA.EE..",
        "...E.APAAAP.E...",
        "....E.EHHHE.E...",
        ".....EEEEEE.....",
        "......AAAA......",
        ".......HH.......",
        "................",
        "................",
        "................",
    ],
    "phoenix": [
        "................",
        ".EE....HH....EE.",
        ".EHH..EHHE..HHE.",
        ".EHHHEAAAAEHHHE.",
        "..EHHAPPPPAHHE..",
        "...EAPPHHPPAE...",
        "..EEAPPPPPPAEE..",
        ".EHHAPAAAAAPHHE.",
        "..EE.APPPPA.EE..",
        ".....AEEEEA.....",
        "....AAEHHEAA....",
        "...AA..HH..AA...",
        ".......HH.......",
        "................",
        "................",
        "................",
    ],
    "egis": [
        "................",
        "....EEEEEEEE....",
        "..EEHHAHHAAHEE..",
        ".EHHAPPPPPPAHHE.",
        ".EHAPPHHHHPPAHE.",
        ".E.APHAAAAHPA.E.",
        ".E.APHAHHAAHA.E.",
        ".E.APHAAAAHPA.E.",
        ".EHAPPHHHHPPAHE.",
        ".EHHAPPPPPPAHHE.",
        "..EEHHAAAAHHEE..",
        "....EEEEEEEE....",
        "......AAAA......",
        "................",
        "................",
        "................",
    ],
    "draciel": [
        "................",
        ".....EEEEEE.....",
        "...EEHHHHHHEE...",
        "..EHAPPPPPPAHE..",
        ".EHAPPHHHHPPAHE.",
        ".EHAPHPAAHPPAHE.",
        ".EHAPHPAAHPPAHE.",
        ".EHAPPHHHHPPAHE.",
        "..EHAPPPPPPAHE..",
        "...EEHHHHHHEE...",
        "....AAEEEEAA....",
        "...AA.AAAA.AA...",
        "......EEEE......",
        "................",
        "................",
        "................",
    ],
    "gargoyle": [
        "................",
        ".EE..........EE.",
        ".EHH..AAAA..HHE.",
        "..EHHAPPPPAHHE..",
        "..EEAPPHHPPAEE..",
        ".AAAAPPPPPPPAAA.",
        ".AAAPPAHHAPPAAA.",
        "..AAAPPPPPPPAA..",
        "...EE.AAAA.EE...",
        "....E.EHHHE.E...",
        ".....AEEEEA.....",
        "......AAAA......",
        ".......HH.......",
        "................",
        "................",
        "................",
    ],
    "kraken": [
        "................",
        "....EEEEEEEE....",
        "..EEHHHHHHHHHE..",
        ".EHHAPPPPPPAHHE.",
        ".EHAPPHPPPHPAHE.",
        "..EAPPPPPPPPAE..",
        "...EAPAAAAAPE...",
        "..EE.APPPPA.EE..",
        ".EHH.E.EE.E.HHE.",
        ".EH.E..EE..E.HE.",
        "..EE..E..E..EE..",
        ".....EE..EE.....",
        "................",
        "................",
        "................",
        "................",
    ],
    "sphinx": [
        ".......HH.......",
        ".....EEEEEE.....",
        "....EHHHHHHE....",
        "...EHAPPPPAHE...",
        "..EEAPPHHPPAEE..",
        ".EHHAPPPPPPAHHE.",
        ".EHHAPAAAAAPHHE.",
        ".EE.APPPPPPA.EE.",
        ".E..AEEHHEEA..E.",
        "....AEEEEEEAA...",
        ".....AAAAAA.....",
        "......EEEE......",
        "................",
        "................",
        "................",
        "................",
    ],
    "morrigna": [
        "................",
        ".EE....HH....EE.",
        ".EHH..EHHE..HHE.",
        "..EHHAPPPPAHHE..",
        "..EEAPPHHPPAEE..",
        ".EHHAPPPPPPAHHE.",
        "..EHHAPAAAPHHE..",
        "...EE.APPA.EE...",
        "....E.EHHE.E....",
        ".....AEEEEA.....",
        "......AHHA......",
        ".......EE.......",
        "................",
        "................",
        "................",
        "................",
    ],
    "orpheus": [
        "................",
        "..EE..HHHH..EE..",
        ".EHH..EHHE..HHE.",
        ".EHE.APPPPA.EHE.",
        ".EHE.APHHPA.EHE.",
        "..EH.APPPPA.HE..",
        "..EE.APHHPA.EE..",
        "...E.APPPPA.E...",
        "....AAEEEEAA....",
        ".....AEEEEA.....",
        "......AHHA......",
        ".......EE.......",
        "................",
        "................",
        "................",
        "................",
    ],
    "typhon": [
        "................",
        "...EEEEEEEEEE...",
        "..EHHHHHHHHHHE..",
        ".EHH.AAAAAA.HHE.",
        ".EH.APPPPPPA.HE.",
        ".E..APPHHPPA..E.",
        ".E..APPPPPPA..E.",
        ".EH..APAAAPA.HE.",
        "..EE..EHHHE.EE..",
        "...EHH.EEE.HHE..",
        "....EEHHHHHE....",
        "......EEEE......",
        "................",
        "................",
        "................",
        "................",
    ],
}


def build_defense_driver_cubes(driver: str, cube: Callable[..., dict[str, Any]]) -> list[dict[str, Any]]:
    cubes: list[dict[str, Any]] = [
        cube("driver_collar", (-1.65, 1.28, -1.65), (1.65, 2.15, 1.65), "driver_body", origin=(0, 1.0, 0)),
        cube("driver_collar_diag", (-1.65, 1.32, -1.65), (1.65, 2.11, 1.65), "driver_body", rot=(0, 45, 0), origin=(0, 1.0, 0)),
        cube("driver_shaft", (-0.98, 0.68, -0.98), (0.98, 1.38, 0.98), "driver_body", origin=(0, 1.0, 0)),
    ]
    if driver == "defense":
        cubes.append(cube("tip_def_ball", (-0.82, 0.0, -0.82), (0.82, 0.72, 0.82), "driver_tip", origin=(0, 0.35, 0)))
        cubes.append(cube("tip_def_skirt_a", (-1.68, 0.36, -1.68), (1.68, 0.86, 1.68), "driver_body", origin=(0, 0.6, 0)))
        cubes.append(cube("tip_def_skirt_b", (-1.68, 0.38, -1.68), (1.68, 0.84, 1.68), "driver_body", rot=(0, 45, 0), origin=(0, 0.6, 0)))
    elif driver == "massive":
        cubes.append(cube("tip_mass_dome_a", (-1.28, 0.0, -1.28), (1.28, 0.78, 1.28), "driver_tip", origin=(0, 0.4, 0)))
        cubes.append(cube("tip_mass_dome_b", (-1.28, 0.04, -1.28), (1.28, 0.74, 1.28), "driver_tip", rot=(0, 45, 0), origin=(0, 0.4, 0)))
    elif driver == "needle":
        cubes.append(cube("tip_ndl_cone", (-0.92, 0.32, -0.92), (0.92, 0.82, 0.92), "driver_tip", rot=(0, 45, 0), origin=(0, 0.55, 0)))
        cubes.append(cube("tip_ndl_point", (-0.42, 0.0, -0.42), (0.42, 0.42, 0.42), "driver_tip", origin=(0, 0.2, 0)))
    elif driver == "press":
        cubes.append(cube("tip_prs_core", (-0.95, 0.0, -0.95), (0.95, 0.72, 0.95), "driver_tip", origin=(0, 0.35, 0)))
        for ang in (0, 60, 120):
            cubes.append(cube(f"tip_prs_rib_{ang}", (-1.62, 0.24, -0.34), (1.62, 0.82, 0.34), "driver_body", rot=(0, ang, 0), origin=(0, 0.5, 0)))
    elif driver == "orbit":
        cubes.append(cube("tip_orb_ball_a", (-0.88, 0.0, -0.88), (0.88, 0.82, 0.88), "driver_tip", origin=(0, 0.4, 0)))
        cubes.append(cube("tip_orb_ball_b", (-0.88, 0.04, -0.88), (0.88, 0.78, 0.88), "driver_tip", rot=(0, 45, 0), origin=(0, 0.4, 0)))
        cubes.append(cube("tip_orb_cup", (-1.45, 0.52, -1.45), (1.45, 1.05, 1.45), "driver_body", rot=(0, 45, 0), origin=(0, 0.78, 0)))
    elif driver == "bite":
        cubes.append(cube("tip_bite_core", (-0.92, 0.0, -0.92), (0.92, 0.72, 0.92), "driver_tip", origin=(0, 0.35, 0)))
        for ang in (0, 45, 90, 135):
            cubes.append(cube(f"tip_bite_gear_{ang}", (-1.42, 0.14, -0.28), (1.42, 0.68, 0.28), "driver_tip", rot=(0, ang, 0), origin=(0, 0.4, 0)))
    elif driver == "loop":
        cubes.append(cube("tip_loop_ball", (-0.84, 0.0, -0.84), (0.84, 0.75, 0.84), "driver_tip", origin=(0, 0.38, 0)))
        # Iconic twin free-spinning side roller wheels on Loop!
        cubes.append(cube("tip_loop_wheel_l", (-1.85, 0.22, -0.52), (-1.15, 0.96, 0.52), "layer_accent", origin=(0, 0.6, 0)))
        cubes.append(cube("tip_loop_wheel_r", (1.15, 0.22, -0.52), (1.85, 0.96, 0.52), "layer_accent", origin=(0, 0.6, 0)))
    elif driver == "atomic":
        cubes.append(cube("tip_atm_ball_a", (-0.94, 0.0, -0.94), (0.94, 0.84, 0.94), "driver_tip", origin=(0, 0.42, 0)))
        cubes.append(cube("tip_atm_ball_b", (-0.94, 0.05, -0.94), (0.94, 0.79, 0.94), "driver_tip", rot=(0, 45, 0), origin=(0, 0.42, 0)))
        cubes.append(cube("tip_atm_ring_a", (-1.92, 0.32, -1.92), (1.92, 0.76, 1.92), "driver_body", origin=(0, 0.55, 0)))
        cubes.append(cube("tip_atm_ring_b", (-1.92, 0.34, -1.92), (1.92, 0.74, 1.92), "driver_body", rot=(0, 45, 0), origin=(0, 0.55, 0)))
    elif driver == "revolve":
        cubes.append(cube("tip_rev_point", (-0.48, 0.0, -0.48), (0.48, 0.65, 0.48), "driver_tip", origin=(0, 0.3, 0)))
        cubes.append(cube("tip_rev_saucer_a", (-2.05, 0.24, -2.05), (2.05, 0.62, 2.05), "driver_body", origin=(0, 0.45, 0)))
        cubes.append(cube("tip_rev_saucer_b", (-2.05, 0.26, -2.05), (2.05, 0.60, 2.05), "driver_body", rot=(0, 45, 0), origin=(0, 0.45, 0)))
    elif driver == "guard":
        cubes.append(cube("tip_grd_base", (-1.05, 0.0, -1.05), (1.05, 0.72, 1.05), "driver_tip", origin=(0, 0.36, 0)))
        cubes.append(cube("tip_grd_bell_a", (-1.85, 0.28, -1.85), (1.85, 0.88, 1.85), "driver_body", origin=(0, 0.58, 0)))
        cubes.append(cube("tip_grd_bell_b", (-1.85, 0.30, -1.85), (1.85, 0.86, 1.85), "driver_body", rot=(0, 45, 0), origin=(0, 0.58, 0)))
    elif driver == "tower":
        cubes.append(cube("tip_twr_pillar", (-1.15, 0.28, -1.15), (1.15, 1.38, 1.15), "driver_body", rot=(0, 45, 0), origin=(0, 0.8, 0)))
        cubes.append(cube("tip_twr_spike", (-0.52, 0.0, -0.52), (0.52, 0.48, 0.52), "driver_tip", origin=(0, 0.24, 0)))
        cubes.append(cube("tip_twr_ring", (-1.75, 0.75, -1.75), (1.75, 1.12, 1.75), "layer_edge", origin=(0, 0.92, 0)))
    elif driver == "octa":
        # Heavy metal octagonal fortress driver!
        cubes.append(cube("tip_oct_base_a", (-1.72, 0.08, -1.72), (1.72, 0.92, 1.72), "disc_metal", origin=(0, 0.5, 0)))
        cubes.append(cube("tip_oct_base_b", (-1.72, 0.10, -1.72), (1.72, 0.90, 1.72), "disc_metal", rot=(0, 45, 0), origin=(0, 0.5, 0)))
        cubes.append(cube("tip_oct_point", (-0.75, 0.0, -0.75), (0.75, 0.35, 0.75), "driver_tip", origin=(0, 0.2, 0)))
    elif driver == "yard":
        cubes.append(cube("tip_yrd_ball", (-0.88, 0.0, -0.88), (0.88, 0.76, 0.88), "driver_tip", origin=(0, 0.38, 0)))
        cubes.append(cube("tip_yrd_ring_a", (-1.88, 0.22, -1.88), (1.88, 0.64, 1.88), "driver_body", origin=(0, 0.44, 0)))
        cubes.append(cube("tip_yrd_ring_b", (-1.88, 0.24, -1.88), (1.88, 0.62, 1.88), "driver_body", rot=(0, 45, 0), origin=(0, 0.44, 0)))
    elif driver == "friction":
        cubes.append(cube("tip_frc_pom", (-0.98, 0.0, -0.98), (0.98, 0.72, 0.98), "driver_tip", origin=(0, 0.36, 0)))
        cubes.append(cube("tip_frc_rub_a", (-1.78, 0.14, -1.78), (1.78, 0.62, 1.78), "layer_accent", origin=(0, 0.38, 0)))
        cubes.append(cube("tip_frc_rub_b", (-1.78, 0.16, -1.78), (1.78, 0.60, 1.78), "layer_accent", rot=(0, 45, 0), origin=(0, 0.38, 0)))
    elif driver == "quest":
        # Iconic wide rubber suction-cup anchor tip on Orb Egis!
        cubes.append(cube("tip_qst_cup_a", (-1.95, 0.0, -1.95), (1.95, 0.56, 1.95), "driver_tip", origin=(0, 0.28, 0)))
        cubes.append(cube("tip_qst_cup_b", (-1.95, 0.03, -1.95), (1.95, 0.53, 1.95), "driver_tip", rot=(0, 45, 0), origin=(0, 0.28, 0)))
        cubes.append(cube("tip_qst_neck", (-1.15, 0.48, -1.15), (1.15, 1.05, 1.15), "driver_body", origin=(0, 0.75, 0)))
    else:
        raise ValueError(f"Unknown defense driver: {driver}")
    return cubes


def build_defense_disc_cubes(disc: str, frame: str | None, cube: Callable[..., dict[str, Any]]) -> list[dict[str, Any]]:
    cubes: list[dict[str, Any]] = [
        cube("disc_hub_a", (-2.45, 2.05, -2.45), (2.45, 3.05, 2.45), "disc_metal", origin=(0, 2.55, 0)),
        cube("disc_hub_b", (-2.45, 2.08, -2.45), (2.45, 3.02, 2.45), "disc_metal", rot=(0, 45, 0), origin=(0, 2.55, 0)),
    ]
    if disc in ("armed", "ring", "limited", "outer"):
        rad = 4.35 if disc == "outer" else 3.85
        cubes.append(cube("disc_rnd_a", (-rad, 2.02, -rad), (rad, 3.08, rad), "disc_metal", origin=(0, 2.55, 0)))
        cubes.append(cube("disc_rnd_b", (-rad, 2.05, -rad), (rad, 3.05, rad), "disc_metal", rot=(0, 45, 0), origin=(0, 2.55, 0)))
    elif disc in ("vertical", "down"):
        for ang in (0, 180):
            cubes.append(cube(f"disc_v_{ang}", (-2.15, 1.98, 1.75), (2.15, 3.12, 4.35), "disc_metal", rot=(0, ang, 0), origin=(0, 2.55, 0)))
    elif disc in ("gravity", "4", "bumper"):
        for ang in (0, 90, 180, 270):
            cubes.append(cube(f"disc_quad_{ang}", (-1.45, 2.02, 1.95), (1.45, 3.10, 4.35), "disc_metal", rot=(0, ang, 0), origin=(0, 2.55, 0)))
    elif disc in ("jerk", "yell"):
        for ang in (0, 72, 144, 216, 288):
            cubes.append(cube(f"disc_pent_{ang}", (-1.15, 2.04, 1.95), (1.35, 3.08, 4.25), "disc_metal", rot=(0, ang + 15, 0), origin=(0, 2.55, 0)))
    elif disc == "5":
        for i in range(5):
            cubes.append(cube(f"disc_five_{i}", (-1.05, 2.04, 2.0), (1.05, 3.08, 4.35), "disc_metal", rot=(0, i * 72, 0), origin=(0, 2.55, 0)))
    elif disc == "10":
        for i in range(5):
            cubes.append(cube(f"disc_ten_{i}", (-1.25, 2.00, 1.95), (1.25, 3.12, 4.45), "disc_metal", rot=(0, i * 72, 0), origin=(0, 2.55, 0)))
    else:
        raise ValueError(f"Unknown defense disc: {disc}")

    if frame == "glaive":
        for ang in (0, 180):
            cubes.append(cube(f"frame_glv_{ang}", (-2.2, 2.16, 3.15), (2.2, 2.94, 4.85), "disc_frame", rot=(0, ang, 0), origin=(0, 2.55, 0)))
    elif frame == "bump":
        for i in range(6):
            cubes.append(cube(f"frame_bmp_{i}", (-1.15, 2.12, 3.25), (1.15, 2.98, 4.82), "disc_frame", rot=(0, i * 60, 0), origin=(0, 2.55, 0)))
    elif frame == "star":
        for i in range(5):
            cubes.append(cube(f"frame_str_{i}", (-1.05, 2.14, 3.15), (1.05, 2.96, 4.88), "disc_frame", rot=(0, i * 72 + 12, 0), origin=(0, 2.55, 0)))
    return cubes


def build_defense_layer_cubes(spec: dict[str, Any], cube: Callable[..., dict[str, Any]]) -> tuple[list[dict[str, Any]], list[dict[str, Any]]]:
    """Build 24 distinctive anime-accurate 3D Defense Energy Layers (walls, chains, rollers, armor rings, orbs)."""
    key = spec["id"]
    sys_kind = spec["system"]
    thick = sys_kind in ("dual_layer", "god_layer", "cho_z")
    y_bot = 3.22
    y_mid = 4.05 if thick else 4.48
    y_top = 4.92 if thick else 4.62

    layer: list[dict[str, Any]] = [
        cube("layer_core_a", (-2.35, y_bot, -2.35), (2.35, y_mid, 2.35), "inner_core", origin=(0, 3.8, 0)),
        cube("layer_core_b", (-2.35, y_bot + 0.04, -2.35), (2.35, y_mid - 0.04, 2.35), "inner_core", rot=(0, 45, 0), origin=(0, 3.8, 0)),
    ]
    y_emb = y_top + 0.12
    bezel_tile = "layer_metal" if sys_kind == "cho_z" else "layer_edge"
    emblem: list[dict[str, Any]] = [
        cube("emblem_bezel_a", (-1.95, y_emb - 0.34, -1.95), (1.95, y_emb + 0.12, 1.95), bezel_tile, origin=(0, 4.9, 0)),
        cube("emblem_bezel_b", (-1.95, y_emb - 0.31, -1.95), (1.95, y_emb + 0.09, 1.95), bezel_tile, rot=(0, 45, 0), origin=(0, 4.9, 0)),
        cube("emblem_plate", (-1.68, y_emb - 0.08, -1.68), (1.68, y_emb + 0.24, 1.68), "inner_core", origin=(0, 4.9, 0), top_tile="emblem"),
    ]

    # === KERBEUS LINE (3-Headed Chained Cerberus Shield Walls) ===
    if key in ("kerbeus_central_defense", "kaiser_kerbeus_limited_press", "guardian_kerbeus_heavy_revolve", "hazard_kerbeus_7_atomic"):
        is_single = key == "kerbeus_central_defense"
        is_hazard = key == "hazard_kerbeus_7_atomic"
        is_guard = key == "guardian_kerbeus_heavy_revolve"
        # Round outer shield ring base
        layer.append(cube("kb_ring_a", (-4.45, y_bot, -4.45), (4.45, y_mid, 4.45), "layer_primary", origin=(0, 3.8, 0)))
        layer.append(cube("kb_ring_b", (-4.45, y_bot + 0.04, -4.45), (4.45, y_mid - 0.04, 4.45), "layer_primary", rot=(0, 45, 0), origin=(0, 3.8, 0)))
        # 3 armored Cerberus dog-head crests + chained defensive links!
        for i, ang in enumerate((0, 120, 240)):
            y0_w = 3.28 if is_single else 3.92
            y1_w = 4.52 if is_single else 4.88
            layer.append(cube(f"kb_head_{i}", (-2.15, y0_w, 2.35), (2.15, y1_w, 5.45), "layer_accent", rot=(0, ang, 0), origin=(0, 4.3, 0)))
            layer.append(cube(f"kb_chain_{i}", (-1.95, y0_w + 0.12, 3.65), (1.95, y1_w + 0.08, 5.75), "layer_edge", rot=(0, ang + 60, 0), origin=(0, 4.3, 0)))
            if is_guard or is_hazard:
                bumper_t = "layer_metal" if is_hazard else "eye_gem"
                layer.append(cube(f"kb_bumper_{i}", (-1.35, 3.65, 4.85), (1.35, 4.78, 6.25), bumper_t, rot=(0, ang + 60, 0), origin=(0, 4.2, 0)))

    # === WYVERN LINE (Smooth Purple Circular Deflector & Tornado Free-Spin Ring) ===
    elif key in ("wyvern_armed_massive", "wild_wyvern_vertical_orbit", "tornado_wyvern_4glaive_atomic"):
        is_tornado = key == "tornado_wyvern_4glaive_atomic"
        layer.append(cube("wy_disc_a", (-4.55, y_bot, -4.55), (4.55, y_mid, 4.55), "layer_primary", origin=(0, 3.8, 0)))
        layer.append(cube("wy_disc_b", (-4.55, y_bot + 0.04, -4.55), (4.55, y_mid - 0.04, 4.55), "layer_primary", rot=(0, 45, 0), origin=(0, 3.8, 0)))
        n_wings = 6 if is_tornado else 4
        for i in range(n_wings):
            ang = i * (360.0 / n_wings)
            y0_w = 3.32 if not thick else 3.92
            y1_w = 4.50 if not thick else 4.86
            layer.append(cube(f"wy_wing_{i}", (-1.85, y0_w, 2.25), (2.25, y1_w, 5.55), "layer_accent", rot=(-6, ang, 0), origin=(0, 4.2, 0)))
            layer.append(cube(f"wy_rim_{i}", (-1.45, y0_w + 0.14, 4.35), (1.85, y1_w + 0.06, 6.05 if is_tornado else 5.65), "layer_edge", rot=(-4, ang + 20, 0), origin=(0, 4.2, 0)))

    # === UNICORN LINE (Circular Shield + Twin Armored Silver Horns) ===
    elif key in ("unicorn_ring_defense", "unlock_unicorn_down_needle"):
        layer.append(cube("un_shield_a", (-4.35, y_bot, -4.35), (4.35, y_mid, 4.35), "layer_primary", origin=(0, 3.8, 0)))
        layer.append(cube("un_shield_b", (-4.35, y_bot + 0.04, -4.35), (4.35, y_mid - 0.04, 4.35), "layer_primary", rot=(0, 45, 0), origin=(0, 3.8, 0)))
        for i, ang in enumerate((0, 180)):
            y0_w = 3.32 if not thick else 3.92
            y1_w = 4.52 if not thick else 4.86
            layer.append(cube(f"un_crest_{i}", (-2.15, y0_w, 2.05), (2.15, y1_w, 5.25), "layer_accent", rot=(0, ang, 0), origin=(0, 4.2, 0)))
            layer.append(cube(f"un_horn_{i}", (-0.75, y0_w + 0.18, 4.45), (0.75, y1_w + 0.16, 6.35), "layer_edge", rot=(-8, ang, 0), origin=(0, 4.3, 0)))

    # === EVIL-EYE LINE (Ouroboros Coiled Serpent Shield Ring) ===
    elif key in ("evil_eye_wing_needle", "exceed_evil_eye_gravity_atomic"):
        layer.append(cube("ee_base_a", (-4.45, y_bot, -4.45), (4.45, y_mid, 4.45), "layer_primary", origin=(0, 3.8, 0)))
        layer.append(cube("ee_base_b", (-4.45, y_bot + 0.04, -4.45), (4.45, y_mid - 0.04, 4.45), "layer_primary", rot=(0, 45, 0), origin=(0, 3.8, 0)))
        for i in range(4):
            ang = i * 90
            y0_w = 3.32 if not thick else 3.92
            y1_w = 4.50 if not thick else 4.86
            layer.append(cube(f"ee_coil_{i}", (-2.25, y0_w, 2.55), (2.25, y1_w, 5.45), "layer_accent", rot=(0, ang + 22, 0), origin=(0, 4.2, 0)))
            layer.append(cube(f"ee_gem_{i}", (-0.75, y1_w - 0.12, 3.65), (0.75, y1_w + 0.22, 4.95), "eye_gem", rot=(0, ang, 0), origin=(0, 4.4, 0)))

    # === QUAD QUETZALCOATL (4 Feathered Jade Serpent Shield Blades) ===
    elif key == "quad_quetzalcoatl_jerk_press":
        layer.append(cube("qq_base_a", (-4.25, y_bot, -4.25), (4.25, y_mid, 4.25), "layer_primary", origin=(0, 3.8, 0)))
        layer.append(cube("qq_base_b", (-4.25, y_bot + 0.04, -4.25), (4.25, y_mid - 0.04, 4.25), "layer_primary", rot=(0, 45, 0), origin=(0, 3.8, 0)))
        for i in range(4):
            ang = i * 90
            layer.append(cube(f"qq_plume_{i}", (-2.05, 3.92, 2.15), (2.05, 4.84, 5.65), "layer_accent", rot=(-6, ang + 15, 0), origin=(0, 4.3, 0)))
            layer.append(cube(f"qq_gold_{i}", (-1.15, 4.15, 4.25), (1.15, 4.92, 6.05), "layer_edge", rot=(-10, ang, 0), origin=(0, 4.4, 0)))

    # === ACID ANUBIS (Smooth Cobalt & Gold Jackal Shield Wall) ===
    elif key == "acid_anubis_yell_orbit":
        layer.append(cube("aa_wall_a", (-4.55, y_bot, -4.55), (4.55, y_mid, 4.55), "layer_primary", origin=(0, 3.8, 0)))
        layer.append(cube("aa_wall_b", (-4.55, y_bot + 0.04, -4.55), (4.55, y_mid - 0.04, 4.55), "layer_primary", rot=(0, 45, 0), origin=(0, 3.8, 0)))
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"aa_mask_{i}", (-2.55, 3.92, 2.05), (2.55, 4.84, 5.45), "layer_accent", rot=(0, ang, 0), origin=(0, 4.3, 0)))
            layer.append(cube(f"aa_ear_l_{i}", (-2.25, 4.15, 3.25), (-1.05, 4.96, 5.75), "layer_edge", rot=(0, ang + 12, 0), origin=(0, 4.4, 0)))
            layer.append(cube(f"aa_ear_r_{i}", (1.05, 4.15, 3.25), (2.25, 4.96, 5.75), "layer_edge", rot=(0, ang - 12, 0), origin=(0, 4.4, 0)))

    # === BALDUR (Heavy Pure-Gold 8-Bumper Sacred Octagon Shield) ===
    elif key == "baldur_bumper_bite":
        layer.append(cube("bd_oct_a", (-4.65, y_bot, -4.65), (4.65, y_mid, 4.65), "layer_primary", origin=(0, 3.8, 0)))
        layer.append(cube("bd_oct_b", (-4.65, y_bot + 0.04, -4.65), (4.65, y_mid - 0.04, 4.65), "layer_primary", rot=(0, 45, 0), origin=(0, 3.8, 0)))
        for i in range(8):
            ang = i * 45
            layer.append(cube(f"bd_bump_{i}", (-1.35, 3.92, 3.45), (1.35, 4.88, 5.75), "layer_edge" if i % 2 == 0 else "layer_accent", rot=(0, ang, 0), origin=(0, 4.3, 0)))

    # === KREIS SATAN (5 Prominent Neon-Green Free-Spinning Perimeter Roller Wheels!) ===
    elif key == "kreis_satan_2glaive_loop":
        layer.append(cube("ks_base_a", (-4.35, y_bot, -4.35), (4.35, y_mid, 4.35), "layer_primary", origin=(0, 3.8, 0)))
        layer.append(cube("ks_base_b", (-4.35, y_bot + 0.04, -4.35), (4.35, y_mid - 0.04, 4.35), "layer_primary", rot=(0, 45, 0), origin=(0, 3.8, 0)))
        for i in range(5):
            ang = i * 72
            layer.append(cube(f"ks_arm_{i}", (-1.75, 3.92, 2.05), (1.75, 4.80, 5.15), "layer_primary", rot=(0, ang, 0), origin=(0, 4.3, 0)))
            # Prominent bright neon-green free-spinning Roller Wheel jutting out on each of the 5 points!
            layer.append(cube(f"ks_roller_a_{i}", (-1.05, 3.55, 4.65), (1.05, 4.88, 6.35), "layer_accent", rot=(0, ang, 0), origin=(0, 4.2, 0)))
            layer.append(cube(f"ks_roller_pin_{i}", (-0.42, 4.65, 5.05), (0.42, 5.08, 5.95), "layer_edge", rot=(0, ang, 0), origin=(0, 4.8, 0)))

    # === BLAST JINNIUS (Elevated Turquoise/Gold Cyclone Upper-Shield Blades!) ===
    elif key == "blast_jinnius_5glaive_guard":
        layer.append(cube("bj_base_a", (-4.45, y_bot, -4.45), (4.45, y_mid, 4.45), "layer_primary", origin=(0, 3.8, 0)))
        layer.append(cube("bj_base_b", (-4.45, y_bot + 0.04, -4.45), (4.45, y_mid - 0.04, 4.45), "layer_primary", rot=(0, 45, 0), origin=(0, 3.8, 0)))
        for i in range(4):
            ang = i * 90
            # Upward-slanted Cyclone Wall outer shield vanes!
            layer.append(cube(f"bj_vane_{i}", (-2.15, 3.96, 2.25), (2.15, 4.98, 5.85), "layer_accent", rot=(-14, ang + 18, 0), origin=(0, 4.4, 0)))
            layer.append(cube(f"bj_trim_{i}", (-1.45, 4.25, 4.35), (1.45, 5.12, 6.15), "layer_edge", rot=(-16, ang + 18, 0), origin=(0, 4.5, 0)))

    # === ARC BAHAMUT (Left-Spin Ultra-Smooth Circular Obsidian-Crimson Dragon Wall!) ===
    elif key == "arc_bahamut_2bump_atomic":
        layer.append(cube("ab_wall_a", (-4.75, y_bot, -4.75), (4.75, y_mid + 0.08, 4.75), "layer_primary", origin=(0, 3.8, 0)))
        layer.append(cube("ab_wall_b", (-4.75, y_bot + 0.04, -4.75), (4.75, y_mid + 0.04, 4.75), "layer_primary", rot=(0, 45, 0), origin=(0, 3.8, 0)))
        for i in range(6):
            ang = i * 60
            layer.append(cube(f"ab_scale_{i}", (-2.15, 3.94, 2.45), (2.15, 4.90, 5.65), "layer_accent" if i % 2 == 0 else "layer_edge", rot=(0, ang + 15, 0), origin=(0, 4.3, 0)))
            layer.append(cube(f"ab_gem_{i}", (-0.55, 4.65, 3.85), (0.55, 5.05, 4.85), "eye_gem", rot=(0, ang, 0), origin=(0, 4.8, 0)))

    # === SHELTER REGULUS (Gold & Crimson 4-Claw Retractable Lion Shield) ===
    elif key == "shelter_regulus_5star_tower":
        layer.append(cube("sr_base_a", (-4.45, y_bot, -4.45), (4.45, y_mid, 4.45), "layer_primary", origin=(0, 3.8, 0)))
        layer.append(cube("sr_base_b", (-4.45, y_bot + 0.04, -4.45), (4.45, y_mid - 0.04, 4.45), "layer_primary", rot=(0, 45, 0), origin=(0, 3.8, 0)))
        for i in range(4):
            ang = i * 90
            layer.append(cube(f"sr_mane_{i}", (-2.35, 3.92, 2.15), (2.35, 4.88, 5.55), "layer_edge", rot=(-6, ang, 0), origin=(0, 4.3, 0)))
            layer.append(cube(f"sr_claw_{i}", (-1.25, 3.72, 4.55), (1.25, 4.86, 6.25), "layer_accent", rot=(0, ang + 45, 0), origin=(0, 4.2, 0)))

    # === ORICHALCUM & SHADOW ORICHALCUM (Hexagonal Metal-Locked Armor Rings!) ===
    elif key in ("orichalcum_outer_octa", "shadow_orichalcum_aero_bite"):
        layer.append(cube("or_base_a", (-4.55, y_bot, -4.55), (4.55, y_mid, 4.55), "layer_primary", origin=(0, 3.8, 0)))
        layer.append(cube("or_base_b", (-4.55, y_bot + 0.04, -4.55), (4.55, y_mid - 0.04, 4.55), "layer_primary", rot=(0, 45, 0), origin=(0, 3.8, 0)))
        for i in range(6):
            ang = i * 60
            layer.append(cube(f"or_hex_{i}", (-2.25, 3.92, 2.55), (2.25, 4.90, 5.75), "layer_metal" if i % 2 == 0 else "layer_accent", rot=(0, ang, 0), origin=(0, 4.3, 0)))
            layer.append(cube(f"or_lock_{i}", (-0.85, 4.25, 4.35), (0.85, 5.04, 6.05), "layer_edge", rot=(0, ang, 0), origin=(0, 4.5, 0)))

    # === EMPEROR FORNEUS (12-Blade Heavy Metal Shark Fortress!) ===
    elif key == "emperor_forneus_0_yard":
        layer.append(cube("ef_core_a", (-4.65, y_bot, -4.65), (4.65, y_mid + 0.06, 4.65), "layer_primary", origin=(0, 3.8, 0)))
        layer.append(cube("ef_core_b", (-4.65, y_bot + 0.04, -4.65), (4.65, y_mid + 0.02, 4.65), "layer_primary", rot=(0, 45, 0), origin=(0, 3.8, 0)))
        # 12 steel perimeter shark-fin fortress ridges + raised metal jaws!
        for i in range(12):
            ang = i * 30
            tile_f = "layer_metal" if i % 2 == 0 else "layer_accent"
            layer.append(cube(f"ef_fin_{i}", (-0.95, 3.85, 3.55), (0.95, 4.92, 5.95), tile_f, rot=(-5, ang, 0), origin=(0, 4.3, 0)))
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"ef_jaw_{i}", (-2.05, 4.25, 2.05), (2.05, 5.06, 5.35), "layer_edge", rot=(0, ang, 0), origin=(0, 4.6, 0)))

    # === REVIVE PHOENIX & DEAD PHOENIX (Iconic Detachable Outer Armor Ring around Glowing Core!) ===
    elif key in ("revive_phoenix_10_friction", "dead_phoenix_0_atomic"):
        is_dead = key == "dead_phoenix_0_atomic"
        # Inner Phoenix Core
        layer.append(cube("px_core_a", (-3.55, y_bot, -3.55), (3.55, y_top, 3.55), "layer_primary", origin=(0, 4.0, 0)))
        layer.append(cube("px_core_b", (-3.55, y_bot + 0.04, -3.55), (3.55, y_top - 0.04, 3.55), "layer_primary", rot=(0, 45, 0), origin=(0, 4.0, 0)))
        # Detachable Heavy Outer Revive / Dead Armor Ring!
        armor_tile = "layer_metal" if is_dead else "layer_accent"
        trim_tile = "layer_accent" if is_dead else "layer_edge"
        for i in range(8):
            ang = i * 45
            layer.append(cube(f"px_armor_{i}", (-2.15, 3.62, 4.05), (2.15, 4.94, 6.25), armor_tile, rot=(0, ang, 0), origin=(0, 4.2, 0)))
            if i % 2 == 0:
                layer.append(cube(f"px_wing_{i}", (-1.45, 4.08, 4.35), (1.45, 5.12, 6.55), trim_tile, rot=(-8, ang, 0), origin=(0, 4.5, 0)))

    # === ORB EGIS (Medusa Shield Ring Studded with Silver Steel Defense Orbs!) ===
    elif key == "orb_egis_outer_quest":
        layer.append(cube("oe_base_a", (-4.55, y_bot, -4.55), (4.55, y_mid, 4.55), "layer_primary", origin=(0, 3.8, 0)))
        layer.append(cube("oe_base_b", (-4.55, y_bot + 0.04, -4.55), (4.55, y_mid - 0.04, 4.55), "layer_primary", rot=(0, 45, 0), origin=(0, 3.8, 0)))
        for i in range(6):
            ang = i * 60
            layer.append(cube(f"oe_frame_{i}", (-1.95, 3.92, 2.45), (1.95, 4.86, 5.55), "layer_accent", rot=(0, ang, 0), origin=(0, 4.3, 0)))
            # Prominent steel rolling Medusa orbs embedded around the shield perimeter!
            layer.append(cube(f"oe_orb_{i}", (-0.85, 3.72, 4.75), (0.85, 4.94, 6.25), "layer_metal", rot=(0, ang + 30, 0), origin=(0, 4.3, 0)))
            layer.append(cube(f"oe_crest_{i}", (-0.65, 4.35, 3.25), (0.65, 5.06, 4.65), "layer_edge", rot=(0, ang, 0), origin=(0, 4.6, 0)))
    else:
        raise ValueError(f"Unknown defense model key: {key}")

    return layer, emblem


ALL_DEFENSE_ROSTER: list[dict[str, Any]] = [
    # === SEASON 1 SINGLE LAYER (4) ===
    {"id": "kerbeus_central_defense", "display_name": "Kerbeus Central Defense", "hasbro_name": "Kerbeus Central Defense", "blader": "Ken Midori", "series": "Beyblade Burst", "system": "single_layer", "type": "defense", "spin": "right", "layer": "Kerbeus", "disc": "central", "frame": None, "driver": "defense", "emblem": "kerbeus", "stats": {"attack": 2, "burst": 2, "defense": 8, "weight": 5, "agility": 2, "stamina": 5}, "palette": {"primary": "#1F8A3B", "accent": "#2E2E36", "edge": "#F0C42E", "metal": "#AEB6C2", "driver_body": "#1C6E32", "driver_tip": "#E8BA2A", "core": "#134220", "highlight": "#FFF2A6"}},
    {"id": "wyvern_armed_massive", "display_name": "Wyvern Armed Massive", "hasbro_name": "Wyvron Armed Massive", "blader": "Wakiya Murasaki", "series": "Beyblade Burst", "system": "single_layer", "type": "defense", "spin": "right", "layer": "Wyvern", "disc": "armed", "frame": None, "driver": "massive", "emblem": "wyvern", "stats": {"attack": 2, "burst": 2, "defense": 8, "weight": 5, "agility": 3, "stamina": 6}, "palette": {"primary": "#6E28B8", "accent": "#9A42E8", "edge": "#F4CC34", "metal": "#B4BCC8", "driver_body": "#5C209A", "driver_tip": "#F2C428", "core": "#36125C", "highlight": "#FFF4B0"}},
    {"id": "unicorn_ring_defense", "display_name": "Unicorn Ring Defense", "hasbro_name": "Unicrest Ring Defense", "blader": "Ukyo Ibuki", "series": "Beyblade Burst", "system": "single_layer", "type": "defense", "spin": "right", "layer": "Unicorn", "disc": "ring", "frame": None, "driver": "defense", "emblem": "unicorn", "stats": {"attack": 3, "burst": 2, "defense": 7, "weight": 5, "agility": 3, "stamina": 5}, "palette": {"primary": "#1C8EA8", "accent": "#32C4D8", "edge": "#DCE6F2", "metal": "#B8C2D0", "driver_body": "#18748C", "driver_tip": "#D8E4F0", "core": "#104A5A", "highlight": "#FFFFFF"}},
    {"id": "evil_eye_wing_needle", "display_name": "Evil-eye Wing Needle", "hasbro_name": "Evipero Wing Needle", "blader": "Season 1 Single Layer", "series": "Beyblade Burst", "system": "single_layer", "type": "defense", "spin": "right", "layer": "Evil-eye", "disc": "wing", "frame": None, "driver": "needle", "emblem": "evil_eye", "stats": {"attack": 2, "burst": 2, "defense": 8, "weight": 4, "agility": 2, "stamina": 6}, "palette": {"primary": "#9E1B2E", "accent": "#2E2634", "edge": "#F2C030", "eye": "#FF2440", "metal": "#AEB6C4", "driver_body": "#7E1626", "driver_tip": "#F0BE2C", "core": "#420C14", "highlight": "#FFF0A8"}},

    # === SEASON 1 DUAL LAYER (7) ===
    {"id": "kaiser_kerbeus_limited_press", "display_name": "Kaiser Kerbeus Limited Press", "hasbro_name": "King Kerbeus K2 Limited Press", "blader": "Ken Midori", "series": "Beyblade Burst", "system": "dual_layer", "type": "defense", "spin": "right", "layer": "Kaiser Kerbeus", "disc": "limited", "frame": None, "driver": "press", "emblem": "kerbeus", "stats": {"attack": 3, "burst": 2, "defense": 9, "weight": 7, "agility": 2, "stamina": 6}, "palette": {"primary": "#1A9642", "accent": "#22242C", "edge": "#F6C832", "metal": "#B4BCC8", "driver_body": "#187E36", "driver_tip": "#F2C22C", "core": "#104E24", "highlight": "#FFF4B2"}},
    {"id": "wild_wyvern_vertical_orbit", "display_name": "Wild Wyvern Vertical Orbit", "hasbro_name": "Wild Wyvron W2 Vertical Orbit", "blader": "Wakiya Murasaki", "series": "Beyblade Burst", "system": "dual_layer", "type": "defense", "spin": "right", "layer": "Wild Wyvern", "disc": "vertical", "frame": None, "driver": "orbit", "emblem": "wyvern", "stats": {"attack": 3, "burst": 3, "defense": 9, "weight": 7, "agility": 3, "stamina": 7}, "palette": {"primary": "#7426C8", "accent": "#B458F6", "edge": "#F8D038", "metal": "#B8C0CE", "driver_body": "#6020A6", "driver_tip": "#F0F4FA", "core": "#3A1266", "highlight": "#FFF8C0"}},
    {"id": "unlock_unicorn_down_needle", "display_name": "Unlock Unicorn Down Needle", "hasbro_name": "Uber Unicrest U2 Down Needle", "blader": "Ukyo Ibuki", "series": "Beyblade Burst", "system": "dual_layer", "type": "defense", "spin": "right", "layer": "Unlock Unicorn", "disc": "down", "frame": None, "driver": "needle", "emblem": "unicorn", "stats": {"attack": 3, "burst": 3, "defense": 9, "weight": 6, "agility": 3, "stamina": 6}, "palette": {"primary": "#187EA8", "accent": "#38D2EA", "edge": "#E4EEF8", "metal": "#BCC6D4", "driver_body": "#16668A", "driver_tip": "#42D4EE", "core": "#103E58", "highlight": "#FFFFFF"}},
    {"id": "exceed_evil_eye_gravity_atomic", "display_name": "Exceed Evil-eye Gravity Atomic", "hasbro_name": "Epic Evipero E2 Gravity Atomic", "blader": "Season 1 Dual Layer", "series": "Beyblade Burst", "system": "dual_layer", "type": "defense", "spin": "right", "layer": "Exceed Evil-eye", "disc": "gravity", "frame": None, "driver": "atomic", "emblem": "evil_eye", "stats": {"attack": 3, "burst": 3, "defense": 9, "weight": 7, "agility": 2, "stamina": 7}, "palette": {"primary": "#B81C36", "accent": "#282230", "edge": "#F4C432", "eye": "#FF2E48", "metal": "#B4BCC8", "driver_body": "#96182E", "driver_tip": "#F6C836", "core": "#4A0E1A", "highlight": "#FFF2AA"}},
    {"id": "quad_quetzalcoatl_jerk_press", "display_name": "Quad Quetzalcoatl Jerk Press", "hasbro_name": "Quill Quetziko Q2 Jerk Press", "blader": "Quon Limon", "series": "Beyblade Burst", "system": "dual_layer", "type": "defense", "spin": "right", "layer": "Quad Quetzalcoatl", "disc": "jerk", "frame": None, "driver": "press", "emblem": "quetzalcoatl", "stats": {"attack": 4, "burst": 3, "defense": 8, "weight": 7, "agility": 4, "stamina": 6}, "palette": {"primary": "#1A8E62", "accent": "#30C87C", "edge": "#F4C22E", "metal": "#B4BCC8", "driver_body": "#16724E", "driver_tip": "#F2BC28", "core": "#104A34", "highlight": "#FFF4AE"}},
    {"id": "acid_anubis_yell_orbit", "display_name": "Acid Anubis Yell Orbit", "hasbro_name": "Atlas Anubion A2 Yell Orbit", "blader": "Akira Yamatoga", "series": "Beyblade Burst", "system": "dual_layer", "type": "defense", "spin": "right", "layer": "Acid Anubis", "disc": "yell", "frame": None, "driver": "orbit", "emblem": "anubis", "stats": {"attack": 3, "burst": 2, "defense": 9, "weight": 7, "agility": 3, "stamina": 6}, "palette": {"primary": "#2442B8", "accent": "#D82442", "edge": "#F6CC38", "metal": "#B8C0CE", "driver_body": "#1E3698", "driver_tip": "#F6CC38", "core": "#14225E", "highlight": "#FFF4B8"}},
    {"id": "baldur_bumper_bite", "display_name": "Baldur Bumper Bite", "hasbro_name": "Balderov B2 Bumper Bite", "blader": "Rare Dual Layer", "series": "Beyblade Burst", "system": "dual_layer", "type": "defense", "spin": "right", "layer": "Baldur", "disc": "bumper", "frame": None, "driver": "bite", "emblem": "baldur", "stats": {"health": 10, "attack": 4, "defense": 10, "stamina": 6, "speed": 3, "burst": 3, "weight": 8}, "palette": {"primary": "#E8B828", "accent": "#F6F8FC", "edge": "#2878E8", "metal": "#C6CEDB", "driver_body": "#D8A620", "driver_tip": "#3082F0", "core": "#7A5A10", "highlight": "#FFFFFF"}},
    {"id": "draciel_shield_central_press", "display_name": "Draciel Shield Central Press", "hasbro_name": "Draciel Shield Central Press", "blader": "Max Tate (Burst Remake)", "series": "Beyblade Burst", "system": "dual_layer", "type": "defense", "spin": "right", "layer": "Draciel Shield", "disc": "central", "frame": None, "driver": "press", "emblem": "draciel", "stats": {"health": 9, "attack": 4, "defense": 10, "stamina": 6, "speed": 3, "burst": 3, "weight": 8}, "palette": {"primary": "#168E58", "accent": "#28C884", "edge": "#DCE8F4", "eye": "#F6C832", "metal": "#BCC6D4", "driver_body": "#147246", "driver_tip": "#E4EEF8", "core": "#0E4A30", "highlight": "#FFFFFF"}},
    {"id": "orpheus_armed_defense", "display_name": "Orpheus Armed Defense", "hasbro_name": "Orpheus O2 Armed Defense", "blader": "Dual Layer Defense", "series": "Beyblade Burst", "system": "dual_layer", "type": "defense", "spin": "right", "layer": "Orpheus", "disc": "armed", "frame": None, "driver": "defense", "emblem": "orpheus", "stats": {"health": 9, "attack": 4, "defense": 9, "stamina": 6, "speed": 4, "burst": 3, "weight": 7}, "palette": {"primary": "#D8A622", "accent": "#2884E0", "edge": "#F8E050", "eye": "#38DCFF", "metal": "#C2CAD8", "driver_body": "#B88A1C", "driver_tip": "#3090F0", "core": "#6A4C10", "highlight": "#FFFFFF"}},

    # === SEASON 2 EVOLUTION / GOD LAYER (8) ===
    {"id": "kreis_satan_2glaive_loop", "display_name": "Kreis Satan 2Glaive Loop", "hasbro_name": "Kinetic Satomb S3 2Glaive Loop", "blader": "Silas Karlisle", "series": "Beyblade Burst Evolution", "system": "god_layer", "type": "defense", "spin": "right", "layer": "Kreis Satan", "disc": "2", "frame": "glaive", "driver": "loop", "emblem": "satan", "stats": {"attack": 3, "burst": 3, "defense": 10, "weight": 8, "agility": 3, "stamina": 7}, "palette": {"primary": "#1E1C28", "accent": "#4CF030", "edge": "#9838F0", "frame": "#48E42E", "metal": "#B4BCC8", "driver_body": "#242230", "driver_tip": "#52F438", "core": "#12101A", "highlight": "#D8FFA8"}},
    {"id": "tornado_wyvern_4glaive_atomic", "display_name": "Tornado Wyvern 4Glaive Atomic", "hasbro_name": "Tempest Wyvron W3 4Glaive Atomic", "blader": "Wakiya Murasaki", "series": "Beyblade Burst Evolution", "system": "god_layer", "type": "defense", "spin": "right", "layer": "Tornado Wyvern", "disc": "4", "frame": "glaive", "driver": "atomic", "emblem": "wyvern", "stats": {"attack": 3, "burst": 3, "defense": 11, "weight": 8, "agility": 3, "stamina": 8}, "palette": {"primary": "#6822BC", "accent": "#A64CF2", "edge": "#F8D23A", "frame": "#8E38E2", "metal": "#BAC2D0", "driver_body": "#581CA0", "driver_tip": "#34D8F8", "core": "#32105E", "highlight": "#FFF6B8"}},
    {"id": "guardian_kerbeus_heavy_revolve", "display_name": "Guardian Kerbeus Heavy Revolve", "hasbro_name": "Guardian Kerbeus K3 Heavy Revolve", "blader": "Ken Midori", "series": "Beyblade Burst Evolution", "system": "god_layer", "type": "defense", "spin": "right", "layer": "Guardian Kerbeus", "disc": "heavy", "frame": None, "driver": "revolve", "emblem": "kerbeus", "stats": {"attack": 3, "burst": 3, "defense": 10, "weight": 9, "agility": 2, "stamina": 8}, "palette": {"primary": "#1A8C3C", "accent": "#22242C", "edge": "#F6C832", "eye": "#FF7A1C", "metal": "#B8C0CE", "driver_body": "#167030", "driver_tip": "#FF8822", "core": "#0E4620", "highlight": "#FFF2A8"}},
    {"id": "blast_jinnius_5glaive_guard", "display_name": "Blast Jinnius 5Glaive Guard", "hasbro_name": "Blast Jinnius J3 5Glaive Guard", "blader": "Joshua Burns", "series": "Beyblade Burst Evolution", "system": "god_layer", "type": "defense", "spin": "right", "layer": "Blast Jinnius", "disc": "5", "frame": "glaive", "driver": "guard", "emblem": "jinnius", "stats": {"attack": 4, "burst": 3, "defense": 10, "weight": 8, "agility": 3, "stamina": 7}, "palette": {"primary": "#1AA6A8", "accent": "#34E0D4", "edge": "#F6C832", "frame": "#28C8C4", "metal": "#BCC6D4", "driver_body": "#168688", "driver_tip": "#F6C832", "core": "#0E5256", "highlight": "#E8FFFF"}},
    {"id": "arc_bahamut_2bump_atomic", "display_name": "Arc Bahamut 2Bump Atomic", "hasbro_name": "Arc Balkesh B3 2Bump Atomic", "blader": "Boa Alcazaba", "series": "Beyblade Burst Evolution", "system": "god_layer", "type": "defense", "spin": "left", "layer": "Arc Bahamut", "disc": "2", "frame": "bump", "driver": "atomic", "emblem": "bahamut", "stats": {"attack": 4, "burst": 3, "defense": 11, "weight": 9, "agility": 3, "stamina": 8}, "palette": {"primary": "#1C1824", "accent": "#C81C38", "edge": "#F0B828", "eye": "#FF2442", "frame": "#D2203E", "metal": "#B8C0CE", "driver_body": "#241E2E", "driver_tip": "#E42440", "core": "#100E16", "highlight": "#FFE898"}},
    {"id": "shelter_regulus_5star_tower", "display_name": "Shelter Regulus 5Star Tower", "hasbro_name": "Shelter Regulus R3 5Star Tower", "blader": "Ruwei Sun", "series": "Beyblade Burst Evolution", "system": "god_layer", "type": "defense", "spin": "right", "layer": "Shelter Regulus", "disc": "5", "frame": "star", "driver": "tower", "emblem": "regulus", "stats": {"attack": 4, "burst": 3, "defense": 10, "weight": 8, "agility": 3, "stamina": 7}, "palette": {"primary": "#D89818", "accent": "#D62834", "edge": "#F8D642", "frame": "#E6A822", "metal": "#C0C8D6", "driver_body": "#C28414", "driver_tip": "#E2303C", "core": "#6C440C", "highlight": "#FFF6B8"}},
    {"id": "orichalcum_outer_octa", "display_name": "Orichalcum Outer Octa", "hasbro_name": "Orichalcum O3 Outer Octa", "blader": "Rare God Layer", "series": "Beyblade Burst Evolution", "system": "god_layer", "type": "defense", "spin": "right", "layer": "Orichalcum", "disc": "outer", "frame": None, "driver": "octa", "emblem": "orichalcum", "stats": {"attack": 3, "burst": 3, "defense": 11, "weight": 10, "agility": 2, "stamina": 8}, "palette": {"primary": "#1E66C8", "accent": "#3CD8F4", "edge": "#F6CC38", "layer_metal": "#D6E0EC", "metal": "#C4CCD8", "driver_body": "#1A56AC", "driver_tip": "#44DCF8", "core": "#123872", "highlight": "#FFFFFF"}},
    {"id": "shadow_orichalcum_aero_bite", "display_name": "Shadow Orichalcum Aero Bite", "hasbro_name": "Shadow Orichalcum O3 Aero Bite", "blader": "Rare God Layer", "series": "Beyblade Burst Evolution", "system": "god_layer", "type": "defense", "spin": "right", "layer": "Shadow Orichalcum", "disc": "aero", "frame": None, "driver": "bite", "emblem": "orichalcum", "stats": {"attack": 4, "burst": 4, "defense": 11, "weight": 10, "agility": 3, "stamina": 7}, "palette": {"primary": "#1A1822", "accent": "#CC1C36", "edge": "#F2C02E", "layer_metal": "#AEB8C6", "metal": "#9EA8B6", "driver_body": "#1E1A28", "driver_tip": "#DC203C", "core": "#100E16", "highlight": "#FFE898"}},

    # === SEASON 3 TURBO / CHO-Z LAYER (5) ===
    {"id": "emperor_forneus_0_yard", "display_name": "Emperor Forneus 0 Yard", "hasbro_name": "Forneus F4 0 Yard", "blader": "Fubuki Sumiye", "series": "Beyblade Burst Turbo", "system": "cho_z", "type": "defense", "spin": "right", "layer": "Emperor Forneus", "disc": "0", "frame": None, "driver": "yard", "emblem": "forneus", "metal_edge": True, "stats": {"attack": 5, "burst": 4, "defense": 11, "weight": 11, "agility": 4, "stamina": 8}, "palette": {"primary": "#1654C4", "accent": "#34C4F4", "edge": "#F6C832", "layer_metal": "#D6E0EC", "metal": "#BCC6D4", "driver_body": "#1446A4", "driver_tip": "#40CCF8", "core": "#0E2E70", "highlight": "#FFFFFF"}},
    {"id": "revive_phoenix_10_friction", "display_name": "Revive Phoenix 10 Friction", "hasbro_name": "Phoenix P4 10 Friction", "blader": "Phi", "series": "Beyblade Burst Turbo", "system": "cho_z", "type": "defense", "spin": "right", "layer": "Revive Phoenix", "disc": "10", "frame": None, "driver": "friction", "emblem": "phoenix", "metal_edge": True, "stats": {"attack": 6, "burst": 5, "defense": 12, "weight": 12, "agility": 4, "stamina": 9}, "palette": {"primary": "#F2F4F8", "accent": "#E02430", "edge": "#F6C42C", "layer_metal": "#DCE4F0", "metal": "#C0C8D4", "driver_body": "#D6202C", "driver_tip": "#F4F6FA", "core": "#6A141A", "highlight": "#FFFFFF"}},
    {"id": "hazard_kerbeus_7_atomic", "display_name": "Hazard Kerbeus 7 Atomic", "hasbro_name": "Hazard Kerbeus K4 7 Atomic", "blader": "Kyle Hakim", "series": "Beyblade Burst Turbo", "system": "cho_z", "type": "defense", "spin": "right", "layer": "Hazard Kerbeus", "disc": "7", "frame": None, "driver": "atomic", "emblem": "kerbeus", "metal_edge": True, "stats": {"attack": 4, "burst": 3, "defense": 12, "weight": 11, "agility": 3, "stamina": 8}, "palette": {"primary": "#1C983E", "accent": "#1E2028", "edge": "#F4E028", "layer_metal": "#CCD4E0", "metal": "#B8C0CE", "driver_body": "#187E34", "driver_tip": "#F6E230", "core": "#10461E", "highlight": "#FFFFB8"}},
    {"id": "orb_egis_outer_quest", "display_name": "Orb Egis Outer Quest", "hasbro_name": "Orb Engaard E4 Outer Quest", "blader": "Evel Oxford", "series": "Beyblade Burst Turbo", "system": "cho_z", "type": "defense", "spin": "right", "layer": "Orb Egis", "disc": "outer", "frame": None, "driver": "quest", "emblem": "egis", "metal_edge": True, "stats": {"attack": 3, "burst": 3, "defense": 12, "weight": 11, "agility": 2, "stamina": 8}, "palette": {"primary": "#1A42B0", "accent": "#8C38E6", "edge": "#F6C832", "layer_metal": "#DCE4F0", "metal": "#C0C8D6", "driver_body": "#183892", "driver_tip": "#E8B828", "core": "#102460", "highlight": "#FFF8C8"}},
    {"id": "dead_phoenix_0_atomic", "display_name": "Dead Phoenix 0 Atomic", "hasbro_name": "Dread Phoenix P4 0 Atomic", "blader": "Phi", "series": "Beyblade Burst Turbo", "system": "cho_z", "type": "defense", "spin": "right", "layer": "Dead Phoenix", "disc": "0", "frame": None, "driver": "atomic", "emblem": "phoenix", "metal_edge": True, "stats": {"health": 12, "attack": 5, "defense": 12, "stamina": 8, "speed": 4, "burst": 6, "weight": 13}, "palette": {"primary": "#1A1622", "accent": "#CC1828", "edge": "#F6C228", "layer_metal": "#C8D0DC", "metal": "#B4BCC8", "driver_body": "#1C1826", "driver_tip": "#DC1E2E", "core": "#3E0C14", "highlight": "#FFE898"}},
    {"id": "perfect_phoenix_0_atomic", "display_name": "Perfect Phoenix 0 Atomic", "hasbro_name": "Perfect Phoenix P4 0 Atomic", "blader": "Phi (Fused Ultimate)", "series": "Beyblade Burst Turbo", "system": "cho_z", "type": "defense", "spin": "right", "layer": "Perfect Phoenix", "disc": "0", "frame": None, "driver": "atomic", "emblem": "phoenix", "metal_edge": True, "stats": {"health": 12, "attack": 5, "defense": 12, "stamina": 8, "speed": 4, "burst": 6, "weight": 13}, "palette": {"primary": "#F4F6FA", "accent": "#D41A2C", "edge": "#F8CA32", "eye": "#FF3C28", "layer_metal": "#242030", "metal": "#C4CCD8", "driver_body": "#D81E2E", "driver_tip": "#F8CA32", "core": "#6C121C", "highlight": "#FFFFFF"}},
    {"id": "gargoyle_8_massive", "display_name": "Gargoyle 8 Massive", "hasbro_name": "Gargoyle G4 8 Massive-S", "blader": "Turbo Defense", "series": "Beyblade Burst Turbo", "system": "cho_z", "type": "defense", "spin": "right", "layer": "Gargoyle", "disc": "8", "frame": None, "driver": "massive", "emblem": "gargoyle", "metal_edge": True, "stats": {"health": 10, "attack": 5, "defense": 11, "stamina": 7, "speed": 4, "burst": 4, "weight": 11}, "palette": {"primary": "#4A5264", "accent": "#2E3442", "edge": "#F2A828", "eye": "#FF8C1C", "layer_metal": "#A6B2C4", "metal": "#9CA8BA", "driver_body": "#3C4252", "driver_tip": "#F2A828", "core": "#222632", "highlight": "#FFE8B0"}},
    {"id": "kraken_11_prevail", "display_name": "Kraken 11 Prevail", "hasbro_name": "Kraken K4 11 Prevail-S", "blader": "Turbo Defense", "series": "Beyblade Burst Turbo", "system": "cho_z", "type": "defense", "spin": "right", "layer": "Kraken", "disc": "11", "frame": None, "driver": "prevail", "emblem": "kraken", "metal_edge": True, "stats": {"health": 11, "attack": 4, "defense": 11, "stamina": 7, "speed": 4, "burst": 4, "weight": 11}, "palette": {"primary": "#146C8C", "accent": "#20B8CC", "edge": "#E8F4FF", "eye": "#FFE248", "layer_metal": "#B8CCE0", "metal": "#B0C2D6", "driver_body": "#125672", "driver_tip": "#30CCE0", "core": "#0C364C", "highlight": "#FFFFFF"}},
    {"id": "sphinx_4_keep", "display_name": "Sphinx 4 Keep", "hasbro_name": "Sphinx S4 4 Keep-S", "blader": "Turbo Defense", "series": "Beyblade Burst Turbo", "system": "cho_z", "type": "defense", "spin": "right", "layer": "Sphinx", "disc": "4", "frame": None, "driver": "keep", "emblem": "sphinx", "metal_edge": True, "stats": {"health": 11, "attack": 4, "defense": 11, "stamina": 7, "speed": 4, "burst": 4, "weight": 11}, "palette": {"primary": "#D8A424", "accent": "#1E52B8", "edge": "#F8D84A", "eye": "#38D4FF", "layer_metal": "#DCD4B4", "metal": "#C6C0A8", "driver_body": "#B8881C", "driver_tip": "#2460CC", "core": "#6A4A0E", "highlight": "#FFF8C8"}},
    {"id": "morrigna_7_defense", "display_name": "Morrigna 7 Defense", "hasbro_name": "Morrigna M4 7 Defense-S", "blader": "Turbo Defense", "series": "Beyblade Burst Turbo", "system": "cho_z", "type": "defense", "spin": "right", "layer": "Morrigna", "disc": "7", "frame": None, "driver": "defense", "emblem": "morrigna", "metal_edge": True, "stats": {"health": 10, "attack": 5, "defense": 11, "stamina": 7, "speed": 5, "burst": 4, "weight": 11}, "palette": {"primary": "#261838", "accent": "#8A24C8", "edge": "#E62248", "eye": "#FF3858", "layer_metal": "#B4A8C8", "metal": "#A89EBC", "driver_body": "#361C4C", "driver_tip": "#E62248", "core": "#160E22", "highlight": "#FFD0E0"}},
    {"id": "typhon_4_defense", "display_name": "Typhon 4 Defense", "hasbro_name": "Typhon T4 4 Defense-S", "blader": "Turbo Defense", "series": "Beyblade Burst Turbo", "system": "cho_z", "type": "defense", "spin": "right", "layer": "Typhon", "disc": "4", "frame": None, "driver": "defense", "emblem": "typhon", "metal_edge": True, "stats": {"health": 11, "attack": 4, "defense": 11, "stamina": 7, "speed": 4, "burst": 4, "weight": 11}, "palette": {"primary": "#1C48A8", "accent": "#EE8A1E", "edge": "#F8D844", "eye": "#FF3C28", "layer_metal": "#C8D4E4", "metal": "#B4C0D0", "driver_body": "#183C8C", "driver_tip": "#F49A24", "core": "#102860", "highlight": "#FFF8C8"}},
]

