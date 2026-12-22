"""Generate all 26 Beyblade Burst Attack-type models across Burst S1, Evolution (God), and Turbo (Cho-Z).

Produces Minecraft-native voxel Blockbench .bbmodel sources, 64x64 Jappa-style entity textures,
16x16 hotbar item icon textures, GeckoLib 4 .geo.json geometry, shared animations, and catalog JSON.
"""

from __future__ import annotations

import base64
import colorsys
import json
import math
import struct
import uuid
import zlib
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parents[2]
ART_BB = ROOT / "art" / "blockbench"
ART_TEX = ROOT / "art" / "textures"
STAGING = ROOT / "art" / "staging"
MOD_ASSETS = ROOT / "src" / "main" / "resources" / "assets" / "beybladeburst"
MOD_ID = "beybladeburst"
TEX_SIZE = 64

# 64x64 atlas tile layout (8 x 16x16 tiles in top 32px; frame color in bottom-left 16x16)
ATLAS = {
    "layer_primary": (0, 0, 16, 16),
    "layer_accent": (16, 0, 16, 16),
    "layer_edge": (32, 0, 16, 16),
    "emblem": (48, 0, 16, 16),
    "disc_metal": (0, 16, 16, 16),
    "driver_body": (16, 16, 16, 16),
    "driver_tip": (32, 16, 16, 16),
    "inner_core": (48, 16, 16, 16),
    "disc_frame": (0, 32, 16, 16),
    "layer_metal": (16, 32, 16, 16),
}


def det_uuid(key: str) -> str:
    return str(uuid.uuid5(uuid.NAMESPACE_URL, f"beybladeburst:{key}"))


def hex_rgba(h: str, a: int = 255) -> tuple[int, int, int, int]:
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


def hue_shift_shade(
    rgba: tuple[int, int, int, int], val_mult: float, hue_delta: float = 0.0, sat_mult: float = 1.0
) -> tuple[int, int, int, int]:
    r, g, b, a = rgba
    h, s, v = colorsys.rgb_to_hsv(r / 255.0, g / 255.0, b / 255.0)
    h = (h + hue_delta) % 1.0
    s = max(0.0, min(1.0, s * sat_mult))
    v = max(0.0, min(1.0, v * val_mult))
    nr, ng, nb = colorsys.hsv_to_rgb(h, s, v)
    return (int(round(nr * 255)), int(round(ng * 255)), int(round(nb * 255)), a)


def pixel_hash(x: int, y: int, seed: int) -> int:
    n = (x * 374761393 + y * 668265263 + seed * 1442695041) & 0xFFFFFFFF
    n = ((n ^ (n >> 13)) * 1274126177) & 0xFFFFFFFF
    return (n ^ (n >> 16)) & 0xFF


def encode_png(width: int, height: int, pixels: list[list[tuple[int, int, int, int]]]) -> bytes:
    raw = bytearray()
    for row in pixels:
        raw.append(0)
        for r, g, b, a in row:
            raw.extend((r, g, b, a))

    def chunk(tag: bytes, data: bytes) -> bytes:
        crc = zlib.crc32(tag + data) & 0xFFFFFFFF
        return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", crc)

    ihdr = struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)
    return (
        b"\x89PNG\r\n\x1a\n"
        + chunk(b"IHDR", ihdr)
        + chunk(b"IDAT", zlib.compress(bytes(raw), 9))
        + chunk(b"IEND", b"")
    )


def fill_mc_tile(
    grid: list[list[tuple[int, int, int, int]]],
    ox: int,
    oy: int,
    base: tuple[int, int, int, int],
    seed: int,
    style: str = "shell",
    accent: tuple[int, int, int, int] | None = None,
) -> None:
    hi = hue_shift_shade(base, 1.24, hue_delta=0.024, sat_mult=0.84)
    mid_hi = hue_shift_shade(base, 1.10, hue_delta=0.012, sat_mult=0.92)
    mid_lo = hue_shift_shade(base, 0.86, hue_delta=-0.018, sat_mult=1.08)
    dark = hue_shift_shade(base, 0.65, hue_delta=-0.030, sat_mult=1.15)
    rim = hue_shift_shade(base, 0.50, hue_delta=-0.04, sat_mult=1.18)

    for y in range(16):
        for x in range(16):
            h = pixel_hash(x, y, seed)
            if x == 0 or y == 0:
                c = hi if (x + y) % 3 != 0 else mid_hi
            elif x == 15 or y == 15:
                c = rim if (x + y) % 2 == 0 else dark
            elif x == 1 or y == 1:
                c = mid_hi if h > 95 else base
            elif x == 14 or y == 14:
                c = dark if h > 115 else mid_lo
            elif style == "metal":
                diag = (x + y) % 8
                if x in (2, 13) and y in (2, 13):
                    c = dark
                elif diag in (0, 1) and h > 55:
                    c = hi
                elif diag == 2:
                    c = mid_hi
                elif diag in (5, 6) and h > 70:
                    c = mid_lo
                elif h < 34:
                    c = dark
                else:
                    c = base
            elif style == "rubber":
                if x % 2 == 0 and y % 2 == 0:
                    c = dark
                elif (x + y) % 2 == 1:
                    c = mid_hi if h > 135 else base
                else:
                    c = mid_lo
            elif style == "edge":
                if (x - y) in (-1, 0, 1) and h > 65:
                    c = hi
                elif h < 55:
                    c = mid_lo
                elif h > 195:
                    c = mid_hi
                else:
                    c = base
            else:
                if accent and (x in (5, 10) and 3 <= y <= 12) and h > 95:
                    c = hue_shift_shade(accent, 0.96)
                elif h < 45:
                    c = mid_lo
                elif h < 70:
                    c = dark if (x + y) % 3 == 0 else mid_lo
                elif h > 210:
                    c = hi
                elif h > 165:
                    c = mid_hi
                else:
                    c = base
            grid[oy + y][ox + x] = c


# Crisp 16x16 anime-inspired pixel-art avatar emblems
EMBLEM_GLYPHS: dict[str, list[str]] = {
    "valkyrie": [
        "................",
        ".AA..........AA.",
        ".AAA..EEEE..AAA.",
        "..AAA.EHHHE.AAA.",
        "..AAA.EPPPE.AAA.",
        "...AA.EHHHE.AA..",
        "...AA..EEE..AA..",
        "....AA.PPP.AA...",
        "....AA.PHP.AA...",
        ".....A.PPP.A....",
        ".....A..P..A....",
        "......A.H.A.....",
        "......AA.AA.....",
        ".......AAA......",
        "........A.......",
        "................",
    ],
    "deathscyther": [
        "................",
        "....EEEEEEEE....",
        "..EEHHHHHHHHHE..",
        ".EEHH......HHEE.",
        ".EHH..PPPP..HHE.",
        ".....PAAAAP.....",
        "....PAHPPHAP....",
        "....PAAHHAAP....",
        ".....PP..PP.....",
        "....EEPPPP.EE...",
        "...EEH....HHE...",
        "..EEH......HHE..",
        "..EE........EE..",
        "...E........E...",
        "................",
        "................",
    ],
    "odin": [
        "................",
        ".EE..........EE.",
        ".EHE...HH...EHE.",
        "..EHE..HH..EHE..",
        "..EHE.AAAA.EHE..",
        "...EHEAAAAEHE...",
        "....EEPPPPEE....",
        "....EPPHHPPE....",
        "....EPPHHPPE....",
        ".....EPPPPE.....",
        ".....EPAAPE.....",
        "......EAAE......",
        "......EHHEE.....",
        ".......EE.......",
        ".......HH.......",
        "................",
    ],
    "minoboros": [
        "................",
        ".EE..........EE.",
        ".EHE........EHE.",
        ".EHEE......EEHE.",
        "..EHEE....EEHE..",
        "...EEEAAAAEEE...",
        "....AAPPPPAA....",
        "...APPHPPPHPA...",
        "...APPAPPPAPA...",
        "....APPPPPPA....",
        ".....AEEEEA.....",
        ".....AEHHEA.....",
        "......AEEA......",
        "......AAAA......",
        ".......AA.......",
        "................",
    ],
    "xcalibur": [
        ".......HH.......",
        "......EHHE......",
        "......EHHE......",
        "......EHHE......",
        "......EHHE......",
        "......EHHE......",
        "......EHHE......",
        "......EHHE......",
        "...AAAEHHEAAA...",
        "..AAAAEHHEAAAA..",
        ".....AAHHAA.....",
        "......APPA......",
        "......APPA......",
        "......AAAA......",
        ".......HH.......",
        "................",
    ],
    "behemoth": [
        "................",
        "..EE........EE..",
        "..EHE..AA..EHE..",
        "...EHEAAAAEHE...",
        "..AAEEPPPPEEAA..",
        ".AAPPHPPPPPHPA..",
        ".AAPPAPPPPAPPAA.",
        "..AAPPPPPPPPAA..",
        "...AAEEEEEEAA...",
        "...AEH.EE.HEA...",
        "....AE.HH.EA....",
        "....AAEEEEAA....",
        ".....AAPPPAA....",
        "......AAAA......",
        ".......AA.......",
        "................",
    ],
    "longinus": [
        "................",
        "....EEEEEE......",
        "..EEHHHHHHEE....",
        ".EHH..AA..HHE...",
        ".EH..AHHA..HE...",
        "..E..AAAA..EE...",
        "...EEPPPP..HHE..",
        "..EHHPPPP..HHE..",
        "..EH..PPPP..HE..",
        "...E..AAAA..E...",
        "...EE.AHHA.EE...",
        "....EE.AA.EE....",
        ".....EHHHHE.....",
        "......EEEE......",
        "................",
        "................",
    ],
    "nemesis": [
        "................",
        "..EEE......EEE..",
        ".EHHHE....EHHHE.",
        ".EHH..AAAA..HHE.",
        "..EE.APPPPA.EE..",
        "....APHPPHPA....",
        "...APPPPPPPA....",
        "...APPAEEPPA....",
        "....APP..PPA....",
        "...EEPPPPPP.EE..",
        "..EHH..AA..HHE..",
        "..EH..AHHA..HE..",
        "...E...AA...E...",
        "................",
        "................",
        "................",
    ],
    "kukulcan": [
        "................",
        "..AA..EEEE..AA..",
        ".AAAAEHHHHEAAAA.",
        "..AAEEPPPPPEAA..",
        "...EEPPAAAPEE...",
        "..AAPPHPPPHPAA..",
        ".AAAPPPPPPPPAAA.",
        "..AAEEAAAAEEAA..",
        "...A.EHHHHE.A...",
        "....A.EEEE.A....",
        "....AA.PP.AA....",
        ".....A.HH.A.....",
        "......AAAA......",
        ".......AA.......",
        "................",
        "................",
    ],
    "leopard": [
        "................",
        "..AA........AA..",
        ".AEEA......AEEA.",
        ".AEHAAAAAAAAHEA.",
        "..AAPPPPPPPPAA..",
        "..APPHPPPPPHPA..",
        "..APPPPPPPPPPA..",
        "...APPAEEAPPA...",
        "...AAPEEEEPAA...",
        "....AEH..HEA....",
        "....AE.HH.EA....",
        ".....AEEEEA.....",
        "......AAAA......",
        ".......AA.......",
        "................",
        "................",
    ],
    "apollos": [
        ".......HH.......",
        "..A....EE....A..",
        "...AA.EHH.AA....",
        "....AEAAAAEA....",
        "..EEAAHHHAAEE...",
        ".EHHAAHHHAAHHE..",
        "..EEAAHHHAAEE...",
        "....AEAAAAEA....",
        "...AA.EHH.AA....",
        "..A....EE....A..",
        ".......HH.......",
        "....AA.EE.AA....",
        ".....AAHHAA.....",
        ".......HH.......",
        "................",
        "................",
    ],
    "artemis": [
        "................",
        ".....EEEEEE.....",
        "...EEHHHHHHEE...",
        "..EHHHA..AAHHE..",
        ".EHHAA....AAHHE.",
        ".EHHA......AA...",
        ".EHHA...HH......",
        ".EHHA..HHHH.....",
        ".EHHA...HH......",
        ".EHHAA....AA....",
        "..EHHHA..AAHE...",
        "...EEHHHHHHE....",
        ".....EEEEEE.....",
        "................",
        "................",
        "................",
    ],
}


def build_texture(spec: dict[str, Any]) -> bytes:
    pal = spec["palette"]
    p_col = hex_rgba(pal["primary"])
    a_col = hex_rgba(pal["accent"])
    e_col = hex_rgba(pal["edge"])
    m_col = hex_rgba(pal["metal"])
    db_col = hex_rgba(pal["driver_body"])
    dt_col = hex_rgba(pal["driver_tip"])
    ic_col = hex_rgba(pal["core"])
    hi_col = hex_rgba(pal["highlight"])
    fr_col = hex_rgba(pal.get("frame", pal["accent"]))
    lm_col = hex_rgba(pal.get("layer_metal", "#CFD8E4"))
    seed_base = sum(ord(ch) for ch in spec["id"])

    grid = [[(0, 0, 0, 0) for _ in range(TEX_SIZE)] for _ in range(TEX_SIZE)]
    rubber_drivers = {"accel", "xtreme", "variable", "impact", "hunter", "ultimate_reboot", "jolt", "evolution"}

    fill_mc_tile(grid, 0, 0, p_col, seed_base + 1, style="shell", accent=a_col)
    fill_mc_tile(grid, 16, 0, a_col, seed_base + 2, style="shell", accent=hi_col)
    fill_mc_tile(grid, 32, 0, e_col, seed_base + 3, style="metal" if spec.get("metal_edge") else "edge")
    fill_mc_tile(grid, 0, 16, m_col, seed_base + 4, style="metal")
    fill_mc_tile(grid, 16, 16, db_col, seed_base + 5, style="shell")
    fill_mc_tile(grid, 32, 16, dt_col, seed_base + 6, style="rubber" if spec["driver"] in rubber_drivers else "shell")
    fill_mc_tile(grid, 48, 16, ic_col, seed_base + 7, style="shell", accent=e_col)
    fill_mc_tile(grid, 0, 32, fr_col, seed_base + 8, style="edge", accent=hi_col)
    fill_mc_tile(grid, 16, 32, lm_col, seed_base + 9, style="metal")

    bg = hue_shift_shade(ic_col, 0.78, -0.02, 1.05)
    bg_alt = hue_shift_shade(ic_col, 0.68, -0.03, 1.1)
    border_hi = hue_shift_shade(e_col, 1.22, 0.02, 0.9)
    border_lo = hue_shift_shade(e_col, 0.65, -0.03, 1.1)
    glyph = EMBLEM_GLYPHS[spec["emblem"]]
    cmap = {"P": p_col, "A": a_col, "E": e_col, "H": hi_col}
    for y in range(16):
        row = glyph[y]
        for x in range(16):
            if x == 0 or y == 0:
                grid[y][48 + x] = border_hi
            elif x == 15 or y == 15:
                grid[y][48 + x] = border_lo
            elif row[x] == ".":
                grid[y][48 + x] = bg if (x + y) % 2 == 0 else bg_alt
            else:
                grid[y][48 + x] = cmap.get(row[x], bg)

    return encode_png(TEX_SIZE, TEX_SIZE, grid)


def build_item_icon(spec: dict[str, Any]) -> bytes:
    """Generate a crisp 16x16 Minecraft hotbar item icon matching each Beyblade's silhouette & palette."""
    pal = spec["palette"]
    p = hex_rgba(pal["primary"])
    a = hex_rgba(pal["accent"])
    e = hex_rgba(pal["edge"])
    lm = hex_rgba(pal.get("layer_metal", pal["metal"]))
    c = hex_rgba(pal["core"])
    hi = hex_rgba(pal["highlight"])
    rim = hue_shift_shade(c, 0.45, -0.04, 1.2)
    grid = [[(0, 0, 0, 0) for _ in range(16)] for _ in range(16)]

    # Draw distinctive top-down 16x16 spinning-top icon
    is_sword = "xcalibur" in spec["id"]
    is_three = spec["emblem"] == "valkyrie"
    is_dragon = spec["emblem"] == "longinus"

    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            r = math.hypot(dx, dy)
            ang = math.degrees(math.atan2(dy, dx)) % 360.0

            # Outer silhouette radius modulation for recognizable hotbar silhouettes
            max_r = 6.4
            if is_sword:
                max_r = 7.6 if (abs(dx) <= 1.8 and dy < 0) else 6.0
            elif is_three:
                max_r = 5.6 + 1.5 * max(0.0, math.cos(math.radians((ang - 30) * 3)))
            elif is_dragon:
                max_r = 5.8 + 1.4 * abs(math.cos(math.radians((ang + 25) * 2)))
            else:
                max_r = 5.8 + 1.1 * abs(math.cos(math.radians(ang * 2)))

            if r > max_r + 0.6:
                continue
            if r > max_r - 0.55:
                grid[y][x] = rim
            elif r <= 2.3:
                grid[y][x] = hi if (x + y) % 3 == 0 else (e if r > 1.4 else c)
            elif r <= 3.1:
                grid[y][x] = e
            else:
                if is_sword and abs(dx) <= 1.3:
                    grid[y][x] = hi if dx < 0 else lm
                elif is_dragon and (ang < 70 or (180 <= ang < 250)):
                    grid[y][x] = lm if r > 4.2 else hi
                elif spec["system"] == "cho_z" and ((x + y) % 4 == 0):
                    grid[y][x] = lm
                elif (int(ang // 45) % 2 == 0):
                    grid[y][x] = p if r < 5.3 else a
                else:
                    grid[y][x] = a if r > 4.4 else p

    return encode_png(16, 16, grid)


def build_launcher_icon() -> bytes:
    """Generate a crisp 16x16 Minecraft pixel-art Burst Launcher item icon."""
    body = hex_rgba("#2B6CE0")
    hi = hex_rgba("#62A8FF")
    dark = hex_rgba("#16357A")
    rip = hex_rgba("#F2B828")
    grip = hex_rgba("#2C303A")
    rim = hex_rgba("#111622")
    grid = [[(0, 0, 0, 0) for _ in range(16)] for _ in range(16)]
    # Launcher housing (top-center) + prong head (bottom-left) + ripcord (right)
    for y in range(4, 11):
        for x in range(3, 12):
            if x in (3, 11) or y in (4, 10):
                grid[y][x] = rim
            elif y == 5:
                grid[y][x] = hi
            elif y == 9:
                grid[y][x] = dark
            else:
                grid[y][x] = body
    # Ripcord teeth sticking right
    for x in range(11, 15):
        grid[7][x] = rip
        grid[6][x] = rim
        grid[8][x] = rim
    # Ripcord ring handle
    for y in (5, 9):
        for x in (13, 14, 15):
            if x < 16:
                grid[y][x] = rip
    # Handle grip downwards
    for y in range(10, 15):
        for x in range(4, 8):
            grid[y][x] = rim if x in (4, 7) or y == 14 else grip
    # Launcher prongs
    for x in (5, 8):
        grid[11][x] = hi
    return encode_png(16, 16, grid)


def cube(
    name: str,
    fr: tuple[float, float, float],
    to: tuple[float, float, float],
    tile: str,
    rot: tuple[float, float, float] = (0.0, 0.0, 0.0),
    origin: tuple[float, float, float] | None = None,
    top_tile: str | None = None,
) -> dict[str, Any]:
    if origin is None:
        origin = ((fr[0] + to[0]) / 2.0, (fr[1] + to[1]) / 2.0, (fr[2] + to[2]) / 2.0)
    return {
        "name": name,
        "from": [round(v, 3) for v in fr],
        "to": [round(v, 3) for v in to],
        "origin": [round(v, 3) for v in origin],
        "rotation": [round(v, 3) for v in rot],
        "tile": tile,
        "top_tile": top_tile or tile,
    }


def face_uv_rect(tile_key: str, face_w: float, face_h: float, full_tile: bool = False) -> list[int]:
    u0, v0, tw, th = ATLAS[tile_key]
    if full_tile:
        return [u0, v0, u0 + tw, v0 + th]
    pw = max(2, min(tw, int(round(face_w * 2.0))))
    ph = max(2, min(th, int(round(face_h * 2.0))))
    du = (tw - pw) // 2
    dv = (th - ph) // 2
    return [u0 + du, v0 + dv, u0 + du + pw, v0 + dv + ph]


def build_driver_cubes(driver: str) -> list[dict[str, Any]]:
    cubes: list[dict[str, Any]] = [
        cube("driver_collar", (-1.7, 1.3, -1.7), (1.7, 2.2, 1.7), "driver_body", origin=(0, 1.0, 0)),
        cube("driver_collar_diag", (-1.7, 1.34, -1.7), (1.7, 2.16, 1.7), "driver_body", rot=(0, 45, 0), origin=(0, 1.0, 0)),
        cube("driver_shaft", (-1.0, 0.7, -1.0), (1.0, 1.4, 1.0), "driver_body", origin=(0, 1.0, 0)),
    ]
    if driver == "accel":
        cubes.append(cube("tip_accel_a", (-0.95, 0.0, -0.95), (0.95, 0.75, 0.95), "driver_tip", origin=(0, 0.4, 0)))
        cubes.append(cube("tip_accel_b", (-0.95, 0.04, -0.95), (0.95, 0.71, 0.95), "driver_tip", rot=(0, 45, 0), origin=(0, 0.4, 0)))
    elif driver == "blow":
        cubes.append(cube("tip_blow_core", (-0.85, 0.0, -0.85), (0.85, 0.75, 0.85), "driver_tip", origin=(0, 0.4, 0)))
        for ang in (0, 60, 120):
            cubes.append(cube(f"tip_blow_fin_{ang}", (-1.45, 0.2, -0.35), (1.45, 0.9, 0.35), "driver_body", rot=(0, ang, 0), origin=(0, 0.5, 0)))
    elif driver == "quake":
        cubes.append(cube("tip_quake_offset", (-0.35, 0.0, 0.15), (1.15, 0.85, 1.5), "driver_tip", rot=(0, 15, 0), origin=(0.4, 0.4, 0.8)))
        cubes.append(cube("tip_quake_guard", (-1.4, 0.55, -1.4), (1.4, 1.05, 1.4), "driver_body", rot=(0, 45, 0), origin=(0, 0.8, 0)))
    elif driver in ("xtreme", "jolt"):
        cubes.append(cube("tip_rubber_base", (-1.3, 0.0, -1.3), (1.3, 0.75, 1.3), "driver_tip", origin=(0, 0.4, 0)))
        cubes.append(cube("tip_rubber_star", (-1.35, 0.02, -1.35), (1.35, 0.7, 1.35), "driver_tip", rot=(0, 45, 0), origin=(0, 0.4, 0)))
        cubes.append(cube("tip_rubber_skirt", (-1.65, 0.7, -1.65), (1.65, 1.15, 1.65), "driver_body", origin=(0, 0.9, 0)))
    elif driver in ("variable", "evolution"):
        cubes.append(cube("tip_var_base", (-1.3, 0.2, -1.3), (1.3, 0.85, 1.3), "driver_tip", origin=(0, 0.5, 0)))
        for i, (sx, sz) in enumerate(((-0.85, -0.85), (0.85, -0.85), (-0.85, 0.85), (0.85, 0.85))):
            cubes.append(cube(f"tip_var_spike_{i}", (sx - 0.3, 0.0, sz - 0.3), (sx + 0.3, 0.4, sz + 0.3), "driver_tip", origin=(0, 0.2, 0)))
    elif driver == "jaggy":
        cubes.append(cube("tip_jaggy_core", (-0.9, 0.0, -0.9), (0.9, 0.75, 0.9), "driver_tip", origin=(0, 0.4, 0)))
        for ang in (0, 45, 90, 135):
            cubes.append(cube(f"tip_jaggy_tooth_{ang}", (-1.35, 0.05, -0.28), (1.35, 0.65, 0.28), "driver_tip", rot=(0, ang, 0), origin=(0, 0.35, 0)))
    elif driver in ("impact", "iron"):
        mat_tip = "disc_metal" if driver == "iron" else "driver_tip"
        cubes.append(cube("tip_imp_outer", (-1.4, 0.08, -1.4), (1.4, 0.8, 1.4), "driver_body", rot=(0, 45, 0), origin=(0, 0.4, 0)))
        cubes.append(cube("tip_imp_core", (-1.05, 0.0, -1.05), (1.05, 0.72, 1.05), mat_tip, origin=(0, 0.35, 0)))
    elif driver in ("hold", "volcanic"):
        cubes.append(cube("tip_wide_core", (-0.9, 0.0, -0.9), (0.9, 0.75, 0.9), "driver_tip", origin=(0, 0.4, 0)))
        cubes.append(cube("tip_wide_ring_a", (-1.9, 0.08, -1.9), (1.9, 0.65, 1.9), "driver_body", origin=(0, 0.4, 0)))
        cubes.append(cube("tip_wide_ring_b", (-1.9, 0.10, -1.9), (1.9, 0.63, 1.9), "driver_body", rot=(0, 45, 0), origin=(0, 0.4, 0)))
    elif driver == "spiral":
        cubes.append(cube("tip_spiral_core", (-1.0, 0.0, -1.0), (1.0, 0.75, 1.0), "driver_tip", origin=(0, 0.4, 0)))
        for ang in (0, 60, 120):
            cubes.append(cube(f"tip_spiral_blade_{ang}", (-1.4, 0.02, -0.32), (1.4, 0.62, 0.32), "driver_tip", rot=(0, ang, 0), origin=(0, 0.3, 0)))
    elif driver in ("reboot", "ultimate_reboot"):
        # Iconic Reboot cylindrical spring-actuated shroud + retracting center tip
        cubes.append(cube("tip_reboot_shroud_a", (-1.65, 0.35, -1.65), (1.65, 1.35, 1.65), "driver_body", origin=(0, 0.85, 0)))
        cubes.append(cube("tip_reboot_shroud_b", (-1.65, 0.38, -1.65), (1.65, 1.32, 1.65), "driver_body", rot=(0, 45, 0), origin=(0, 0.85, 0)))
        cubes.append(cube("tip_reboot_core", (-0.95, 0.0, -0.95), (0.95, 0.55, 0.95), "driver_tip", origin=(0, 0.3, 0)))
    elif driver == "hunter":
        # Thin aggressive rubber flat tip
        cubes.append(cube("tip_hunter_thin", (-0.7, 0.0, -0.7), (0.7, 0.78, 0.7), "driver_tip", origin=(0, 0.4, 0)))
        cubes.append(cube("tip_hunter_ring", (-1.3, 0.6, -1.3), (1.3, 1.1, 1.3), "driver_body", rot=(0, 45, 0), origin=(0, 0.85, 0)))
    elif driver == "destroy":
        # Jagged flat tip encircled by wide free-spinning guard plate
        cubes.append(cube("tip_destroy_core", (-0.95, 0.0, -0.95), (0.95, 0.75, 0.95), "driver_tip", origin=(0, 0.4, 0)))
        cubes.append(cube("tip_destroy_guard_a", (-2.0, 0.25, -2.0), (2.0, 0.65, 2.0), "driver_body", origin=(0, 0.45, 0)))
        cubes.append(cube("tip_destroy_guard_b", (-2.0, 0.27, -2.0), (2.0, 0.63, 2.0), "driver_body", rot=(0, 45, 0), origin=(0, 0.45, 0)))
    elif driver == "sword":
        # Sharp tilted wide flat Sword driver
        cubes.append(cube("tip_sword_base", (-1.2, 0.0, -1.2), (1.2, 0.72, 1.2), "driver_tip", origin=(0, 0.35, 0)))
        for ang in (0, 90):
            cubes.append(cube(f"tip_sword_fin_{ang}", (-1.6, 0.25, -0.35), (1.6, 0.95, 0.35), "driver_body", rot=(0, ang + 45, 0), origin=(0, 0.6, 0)))
    else:
        raise ValueError(f"Unknown driver: {driver}")
    return cubes


def build_disc_cubes(disc: str, frame: str | None = None) -> list[dict[str, Any]]:
    cubes: list[dict[str, Any]] = [
        cube("disc_hub_a", (-2.55, 2.05, -2.55), (2.55, 3.12, 2.55), "disc_metal", origin=(0, 2.6, 0)),
        cube("disc_hub_b", (-2.55, 2.08, -2.55), (2.55, 3.09, 2.55), "disc_metal", rot=(0, 45, 0), origin=(0, 2.6, 0)),
    ]

    if disc == "integrated":
        # Nightmare Longinus: integrated thick metallic lower dragon ring
        for ang in (0, 90, 180, 270):
            cubes.append(cube(f"disc_int_dragon_{ang}", (-1.6, 1.95, 1.8), (1.9, 3.25, 4.55), "layer_metal", rot=(0, ang + 20, 0), origin=(0, 2.6, 0)))
    elif disc == "wing":
        for ang in (0, 180):
            cubes.append(cube(f"disc_wing_{ang}", (-1.7, 2.1, 2.0), (1.9, 3.08, 4.25), "disc_metal", rot=(0, ang, 0), origin=(0, 2.6, 0)))
    elif disc in ("oval", "2"):
        cubes.append(cube("disc_two_bar", (-2.0, 2.05, -4.3), (2.0, 3.12, 4.3), "disc_metal", origin=(0, 2.6, 0)))
    elif disc == "central":
        cubes.append(cube("disc_central_a", (-3.5, 2.1, -3.5), (3.5, 3.08, 3.5), "disc_metal", origin=(0, 2.6, 0)))
        cubes.append(cube("disc_central_b", (-3.5, 2.12, -3.5), (3.5, 3.06, 3.5), "disc_metal", rot=(0, 45, 0), origin=(0, 2.6, 0)))
    elif disc == "force":
        for ang in (0, 90, 180, 270):
            cubes.append(cube(f"disc_force_{ang}", (-1.15, 2.1, 2.05), (1.6, 3.08, 4.25), "disc_metal", rot=(0, ang + 15, 0), origin=(0, 2.6, 0)))
    elif disc in ("boost", "3"):
        for ang in (0, 120, 240):
            cubes.append(cube(f"disc_three_{ang}", (-1.35, 2.1, 1.85), (1.65, 3.1, 4.3), "disc_metal", rot=(0, ang, 0), origin=(0, 2.6, 0)))
    elif disc == "triple":
        for ang in (0, 120, 240):
            cubes.append(cube(f"disc_triple_{ang}", (-1.75, 2.05, 1.8), (1.75, 3.12, 4.2), "disc_metal", rot=(0, ang, 0), origin=(0, 2.6, 0)))
    elif disc in ("magnum", "1", "1dash"):
        # Eccentric single-point weight aligned along +Z under Xcalibur's greatsword
        cubes.append(cube("disc_one_head", (-2.25, 1.96, 1.75), (2.25, 3.18, 4.85), "disc_metal", origin=(0, 2.6, 0)))
        cubes.append(cube("disc_one_tail", (-1.7, 2.15, -3.55), (1.7, 3.02, -1.8), "disc_metal", origin=(0, 2.6, 0)))
    elif disc == "quarter":
        cubes.append(cube("disc_quarter_arc", (-3.1, 2.0, 1.6), (3.1, 3.18, 4.4), "disc_metal", rot=(0, 20, 0), origin=(0, 2.6, 0)))
        cubes.append(cube("disc_quarter_tail", (-1.45, 2.2, -3.55), (1.45, 2.98, -2.0), "disc_metal", origin=(0, 2.6, 0)))
    elif disc == "heavy":
        cubes.append(cube("disc_heavy_a", (-3.75, 1.95, -3.75), (3.75, 3.22, 3.75), "disc_metal", origin=(0, 2.6, 0)))
        cubes.append(cube("disc_heavy_b", (-3.75, 1.98, -3.75), (3.75, 3.19, 3.75), "disc_metal", rot=(0, 45, 0), origin=(0, 2.6, 0)))
    elif disc in ("nine", "6", "7"):
        n_blades = {"nine": 9, "6": 6, "7": 7}[disc]
        for i in range(n_blades):
            cubes.append(cube(f"disc_rad_{i}", (-0.75, 2.05, 2.2), (0.75, 3.12, 4.35), "disc_metal", rot=(0, i * (360.0 / n_blades), 0), origin=(0, 2.6, 0)))
    elif disc in ("12", "13"):
        # Sharp winged Cho-Z light attack disc
        for ang in (0, 180):
            cubes.append(cube(f"disc_razor_{ang}", (-2.1, 2.12, 1.85), (2.1, 3.04, 4.55), "disc_metal", rot=(0, ang + (12 if disc == "13" else 0), 0), origin=(0, 2.6, 0)))
    elif disc == "zenith":
        # Heavy 5-star rubber-inlaid Zenith disc (Cho-Z Valkyrie!)
        for i in range(5):
            cubes.append(cube(f"disc_zenith_arm_{i}", (-1.05, 2.02, 1.95), (1.05, 3.15, 4.45), "disc_metal", rot=(0, i * 72, 0), origin=(0, 2.6, 0)))
            cubes.append(cube(f"disc_zenith_rub_{i}", (-0.65, 2.12, 3.45), (0.65, 3.05, 4.65), "disc_frame", rot=(0, i * 72, 0), origin=(0, 2.6, 0)))
    else:
        raise ValueError(f"Unknown disc: {disc}")

    # Optional Evolution / Turbo plastic Disc Frame snapped around the core disc!
    if frame == "vortex":
        for ang in (0, 120, 240):
            cubes.append(cube(f"frame_vortex_{ang}", (-1.4, 2.18, 3.15), (2.1, 2.98, 4.85), "disc_frame", rot=(0, ang - 18, 0), origin=(0, 2.6, 0)))
    elif frame in ("hit", "under", "lift"):
        for ang in (0, 90, 180, 270):
            cubes.append(cube(f"frame_quad_{ang}", (-1.5, 2.16, 3.25), (1.5, 2.98, 4.75), "disc_frame", rot=(0, ang + 20, 0), origin=(0, 2.6, 0)))
    elif frame == "meteor":
        for ang in (0, 72, 144, 216, 288):
            cubes.append(cube(f"frame_meteor_{ang}", (-1.1, 2.18, 3.3), (1.35, 2.98, 4.85), "disc_frame", rot=(0, ang + 15, 0), origin=(0, 2.6, 0)))

    return cubes


def build_layer_cubes(spec: dict[str, Any]) -> tuple[list[dict[str, Any]], list[dict[str, Any]]]:
    """Build anime-faithful Minecraft voxel Energy Layer + flush raised Center Emblem."""
    key = spec["id"]
    sys_kind = spec["system"]
    thick = sys_kind in ("dual_layer", "god_layer", "cho_z")
    y_bot = 3.2
    y_mid = 4.2 if thick else 4.68
    y_top = 5.12 if thick else 4.82

    # Sleeker octagonal inner core
    layer: list[dict[str, Any]] = [
        cube("layer_core_a", (-2.95, y_bot, -2.95), (2.95, y_mid, 2.95), "inner_core", origin=(0, 4.0, 0)),
        cube("layer_core_b", (-2.95, y_bot + 0.04, -2.95), (2.95, y_mid - 0.04, 2.95), "inner_core", rot=(0, 45, 0), origin=(0, 4.0, 0)),
    ]

    # Clean raised octagonal bezel + 16x16 pixel-art avatar emblem plate
    y_emb = y_top + (0.20 if "xcalibur" in key else 0.06)
    bezel_tile = "layer_metal" if sys_kind == "cho_z" else "layer_edge"
    emblem: list[dict[str, Any]] = [
        cube("emblem_bezel_a", (-2.1, y_emb - 0.42, -2.1), (2.1, y_emb + 0.12, 2.1), bezel_tile, origin=(0, 5.0, 0)),
        cube("emblem_bezel_b", (-2.1, y_emb - 0.39, -2.1), (2.1, y_emb + 0.09, 2.1), bezel_tile, rot=(0, 45, 0), origin=(0, 5.0, 0)),
        cube("emblem_plate", (-1.8, y_emb - 0.12, -1.8), (1.8, y_emb + 0.24, 1.8), "inner_core", origin=(0, 5.0, 0), top_tile="emblem"),
    ]

    # === SEASON 1 SINGLE LAYER (5) ===
    if key == "valkyrie_wing_accel":
        for i, ang in enumerate((0, 120, 240)):
            layer.append(cube(f"wing_main_{i}", (-1.65, 3.35, 2.1), (2.05, 4.58, 5.15), "layer_primary", rot=(0, ang, 0), origin=(0, 4.0, 0)))
            layer.append(cube(f"wing_tip_{i}", (0.7, 3.55, 3.85), (2.6, 4.52, 5.85), "layer_accent", rot=(0, ang - 22, 0), origin=(0, 4.0, 0)))
            layer.append(cube(f"wing_gold_{i}", (-0.55, 4.42, 2.15), (0.55, 4.86, 4.85), "layer_edge", rot=(0, ang + 6, 0), origin=(0, 4.0, 0)))

    elif key == "deathscyther_oval_accel":
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"scythe_body_{i}", (-2.8, 3.35, 2.0), (2.2, 4.58, 4.95), "layer_primary", rot=(0, ang, 0), origin=(0, 4.0, 0)))
            layer.append(cube(f"scythe_curve_{i}", (0.95, 3.45, 2.6), (3.5, 4.55, 5.55), "layer_accent", rot=(0, ang - 24, 0), origin=(0, 4.0, 0)))
            layer.append(cube(f"scythe_razor_{i}", (2.15, 3.65, 3.6), (4.15, 4.48, 5.4), "layer_edge", rot=(0, ang - 36, 0), origin=(0, 4.0, 0)))

    elif key == "odin_central_blow":
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"lance_body_{i}", (-1.95, 3.35, 2.15), (1.95, 4.62, 5.25), "layer_primary", rot=(0, ang, 0), origin=(0, 4.0, 0)))
            layer.append(cube(f"lance_tip_{i}", (-0.95, 3.5, 4.35), (0.95, 4.55, 6.05), "layer_edge", rot=(0, ang, 0), origin=(0, 4.0, 0)))
            layer.append(cube(f"helm_wing_{i}", (-2.65, 3.58, -1.35), (-1.45, 4.72, 1.35), "layer_accent", rot=(0, ang + 22, 0), origin=(0, 4.0, 0)))

    elif key == "minoboros_oval_quake":
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"bull_head_{i}", (-3.2, 3.32, 1.9), (3.2, 4.62, 4.55), "layer_primary", rot=(0, ang, 0), origin=(0, 4.0, 0)))
            layer.append(cube(f"bull_horn_l_{i}", (-4.0, 3.52, 2.95), (-2.1, 4.74, 5.75), "layer_edge", rot=(0, ang + 22, 0), origin=(0, 4.0, 0)))
            layer.append(cube(f"bull_horn_r_{i}", (2.1, 3.52, 2.95), (4.0, 4.74, 5.75), "layer_accent", rot=(0, ang - 22, 0), origin=(0, 4.0, 0)))

    elif key == "xcalibur_force_xtreme":
        layer.append(cube("shield_a", (-4.3, 3.3, -4.3), (4.3, 4.48, 4.3), "layer_primary", origin=(0, 4.0, 0)))
        layer.append(cube("shield_b", (-4.3, 3.34, -4.3), (4.3, 4.44, 4.3), "layer_primary", rot=(0, 45, 0), origin=(0, 4.0, 0)))
        layer.append(cube("sword_blade", (-1.05, 3.5, 2.05), (1.05, 4.86, 6.25), "layer_edge", origin=(0, 4.2, 0)))
        layer.append(cube("sword_tip", (-0.65, 3.65, 5.65), (0.65, 4.76, 7.05), "layer_edge", origin=(0, 4.2, 0)))
        layer.append(cube("sword_pommel", (-1.0, 3.55, -4.65), (1.0, 4.80, -2.05), "layer_edge", origin=(0, 4.2, 0)))
        layer.append(cube("sword_guard_l", (-4.25, 3.7, -0.85), (-2.05, 4.84, 0.85), "layer_accent", origin=(0, 4.2, 0)))
        layer.append(cube("sword_guard_r", (2.05, 3.7, -0.85), (4.25, 4.84, 0.85), "layer_accent", origin=(0, 4.2, 0)))

    # === SEASON 1 DUAL LAYER (7) ===
    elif key == "victory_valkyrie_boost_variable":
        for i, ang in enumerate((0, 120, 240)):
            layer.append(cube(f"vv_lower_{i}", (-1.95, 3.25, 2.0), (2.15, 4.15, 5.25), "layer_primary", rot=(0, ang, 0), origin=(0, 4.0, 0)))
            layer.append(cube(f"vv_over_{i}", (-1.6, 4.08, 2.2), (2.3, 4.98, 5.6), "layer_accent", rot=(0, ang - 10, 0), origin=(0, 4.5, 0)))
            layer.append(cube(f"vv_tip_{i}", (1.1, 3.62, 4.2), (2.9, 4.96, 6.25), "layer_edge", rot=(0, ang - 24, 0), origin=(0, 4.5, 0)))
            layer.append(cube(f"vv_fin_{i}", (-0.55, 4.72, 2.2), (0.55, 5.14, 4.75), "layer_primary", rot=(0, ang + 10, 0), origin=(0, 4.8, 0)))

    elif key == "dark_deathscyther_force_jaggy":
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"dd_lower_{i}", (-3.2, 3.25, 2.0), (2.6, 4.15, 5.15), "layer_primary", rot=(0, ang, 0), origin=(0, 4.0, 0)))
            layer.append(cube(f"dd_over_{i}", (-2.0, 4.08, 2.3), (3.4, 5.02, 5.6), "layer_accent", rot=(0, ang - 14, 0), origin=(0, 4.5, 0)))
            layer.append(cube(f"dd_hook_{i}", (2.05, 3.55, 3.3), (4.25, 4.95, 5.9), "layer_edge", rot=(0, ang - 32, 0), origin=(0, 4.5, 0)))
            layer.append(cube(f"dd_fang_{i}", (-4.1, 3.7, 1.1), (-2.35, 4.82, 3.4), "layer_edge", rot=(0, ang + 20, 0), origin=(0, 4.3, 0)))

    elif key == "obelisk_odin_triple_xtreme":
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"oo_lower_{i}", (-2.35, 3.25, 2.1), (2.35, 4.15, 5.35), "layer_primary", rot=(0, ang, 0), origin=(0, 4.0, 0)))
            layer.append(cube(f"oo_over_{i}", (-2.0, 4.08, 2.4), (2.0, 5.02, 5.7), "layer_accent", rot=(0, ang, 0), origin=(0, 4.5, 0)))
            layer.append(cube(f"oo_tip_{i}", (-0.95, 3.6, 4.55), (0.95, 4.92, 6.35), "layer_edge", rot=(0, ang, 0), origin=(0, 4.5, 0)))
            layer.append(cube(f"oo_side_{i}", (-4.35, 3.6, -1.5), (-2.55, 4.86, 1.5), "layer_primary", rot=(0, ang, 0), origin=(0, 4.3, 0)))

    elif key == "xeno_xcalibur_magnum_impact":
        layer.append(cube("xx_shield_a", (-4.4, 3.25, -4.4), (4.4, 4.15, 4.4), "layer_primary", origin=(0, 4.0, 0)))
        layer.append(cube("xx_shield_b", (-4.4, 3.28, -4.4), (4.4, 4.12, 4.4), "layer_primary", rot=(0, 45, 0), origin=(0, 4.0, 0)))
        layer.append(cube("xx_wing_l", (-4.75, 4.08, -2.7), (-2.1, 4.98, 3.1), "layer_accent", rot=(0, 10, 0), origin=(0, 4.5, 0)))
        layer.append(cube("xx_wing_r", (2.1, 4.08, -2.7), (4.75, 4.98, 3.1), "layer_accent", rot=(0, -10, 0), origin=(0, 4.5, 0)))
        layer.append(cube("xx_sword_front", (-1.25, 3.55, 2.1), (1.25, 5.18, 6.9), "layer_edge", origin=(0, 4.4, 0)))
        layer.append(cube("xx_sword_tip", (-0.8, 3.7, 6.2), (0.8, 5.06, 7.75), "layer_edge", origin=(0, 4.4, 0)))
        layer.append(cube("xx_sword_pommel", (-1.15, 3.6, -4.95), (1.15, 5.08, -2.1), "layer_edge", origin=(0, 4.4, 0)))

    elif key == "mad_minoboros_quarter_quake":
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"mm_lower_{i}", (-3.4, 3.25, 1.8), (3.4, 4.15, 4.75), "layer_primary", rot=(0, ang, 0), origin=(0, 4.0, 0)))
            layer.append(cube(f"mm_over_{i}", (-2.9, 4.08, 2.0), (2.9, 5.02, 4.95), "layer_accent", rot=(0, ang, 0), origin=(0, 4.5, 0)))
            layer.append(cube(f"mm_horn_l_{i}", (-4.4, 3.5, 2.75), (-2.3, 5.04, 6.05), "layer_edge", rot=(0, ang + 24, 0), origin=(0, 4.4, 0)))
            layer.append(cube(f"mm_horn_r_{i}", (2.3, 3.5, 2.75), (4.4, 5.04, 6.05), "layer_edge", rot=(0, ang - 24, 0), origin=(0, 4.4, 0)))

    elif key == "beast_behemoth_heavy_hold":
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"bb_jaw_{i}", (-3.35, 3.25, 1.9), (3.35, 4.15, 5.05), "layer_primary", rot=(0, ang, 0), origin=(0, 4.0, 0)))
            layer.append(cube(f"bb_fang_{i}", (-1.75, 4.0, 2.75), (1.75, 5.12, 6.0), "layer_edge", rot=(-12, ang, 0), origin=(0, 4.5, 0)))
        for i, ang in enumerate((45, 135, 225, 315)):
            layer.append(cube(f"bb_claw_{i}", (-1.1, 3.6, 3.45), (1.1, 4.92, 5.8), "layer_accent", rot=(0, ang, 0), origin=(0, 4.3, 0)))

    elif key == "lost_longinus_nine_spiral":
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"ll_lower_{i}", (-3.1, 3.25, 2.0), (2.5, 4.15, 5.25), "layer_primary", rot=(0, ang, 0), origin=(0, 4.0, 0)))
            layer.append(cube(f"ll_dragon_{i}", (-3.5, 4.02, 2.35), (1.25, 5.12, 5.85), "layer_metal", rot=(0, ang + 20, 0), origin=(0, 4.5, 0)))
            layer.append(cube(f"ll_snout_{i}", (-4.15, 3.68, 3.65), (-1.4, 5.02, 6.25), "layer_metal", rot=(0, ang + 34, 0), origin=(0, 4.5, 0)))
            layer.append(cube(f"ll_ice_{i}", (1.35, 3.6, 2.85), (3.65, 4.86, 5.45), "layer_accent", rot=(0, ang - 18, 0), origin=(0, 4.3, 0)))

    # === SEASON 2 EVOLUTION / GOD LAYER SYSTEM (7) ===
    elif key == "god_valkyrie_6vortex_reboot":
        # 3 spring-loaded recoil wings (cobalt + translucent sky-blue + crimson/gold spring wingtips)
        for i, ang in enumerate((0, 120, 240)):
            layer.append(cube(f"gv_wing_base_{i}", (-1.9, 3.28, 2.0), (2.2, 4.22, 5.4), "layer_primary", rot=(0, ang, 0), origin=(0, 4.0, 0)))
            layer.append(cube(f"gv_spring_wing_{i}", (-1.4, 4.12, 2.3), (2.6, 5.02, 5.85), "layer_accent", rot=(0, ang - 14, 0), origin=(0, 4.5, 0)))
            layer.append(cube(f"gv_crimson_tip_{i}", (1.35, 3.7, 4.3), (3.1, 5.05, 6.35), "layer_edge", rot=(0, ang - 26, 0), origin=(0, 4.5, 0)))
            layer.append(cube(f"gv_gold_crest_{i}", (-0.55, 4.78, 2.15), (0.65, 5.18, 4.85), "layer_edge", rot=(0, ang + 8, 0), origin=(0, 4.8, 0)))

    elif key == "strike_god_valkyrie_6vortex_ultimate_reboot":
        # Awakened Strike God Chip locking the 3 massive blue/crimson wings + iconic gold Strike horn!
        for i, ang in enumerate((0, 120, 240)):
            layer.append(cube(f"sgv_wing_{i}", (-2.05, 3.25, 2.0), (2.35, 4.25, 5.65), "layer_primary", rot=(0, ang, 0), origin=(0, 4.0, 0)))
            layer.append(cube(f"sgv_strike_blade_{i}", (-1.5, 4.15, 2.35), (2.75, 5.10, 6.15), "layer_accent", rot=(0, ang - 14, 0), origin=(0, 4.5, 0)))
            layer.append(cube(f"sgv_gold_lock_{i}", (1.2, 3.72, 4.35), (3.2, 5.14, 6.55), "layer_edge", rot=(0, ang - 24, 0), origin=(0, 4.5, 0)))
        # Golden Strike Chip locking horn protruding along +Z
        layer.append(cube("sgv_strike_horn", (-0.85, 4.65, 2.05), (0.85, 5.32, 5.65), "layer_edge", origin=(0, 4.9, 0)))

    elif key == "killer_deathscyther_2vortex_hunter":
        # Double-strike moving twin scythes: smoky black shell + violet blades + blazing neon-green outer edges
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"kd_shell_{i}", (-3.3, 3.25, 2.0), (2.5, 4.2, 5.25), "layer_primary", rot=(0, ang, 0), origin=(0, 4.0, 0)))
            layer.append(cube(f"kd_double_scythe_{i}", (-1.9, 4.1, 2.3), (3.6, 5.06, 5.75), "layer_accent", rot=(0, ang - 14, 0), origin=(0, 4.5, 0)))
            layer.append(cube(f"kd_neon_blade_{i}", (2.0, 3.65, 3.3), (4.45, 5.05, 6.15), "layer_edge", rot=(0, ang - 34, 0), origin=(0, 4.5, 0)))
            layer.append(cube(f"kd_rear_hook_{i}", (-4.25, 3.72, 1.35), (-2.35, 4.88, 3.75), "layer_edge", rot=(0, ang + 22, 0), origin=(0, 4.3, 0)))

    elif key == "sieg_xcalibur_1_iron":
        # Full-length die-cast METAL greatsword inlaid across crimson/gold/blue God Layer
        layer.append(cube("sx_shield_a", (-4.45, 3.25, -4.45), (4.45, 4.2, 4.45), "layer_primary", origin=(0, 4.0, 0)))
        layer.append(cube("sx_shield_b", (-4.45, 3.28, -4.45), (4.45, 4.17, 4.45), "layer_primary", rot=(0, 45, 0), origin=(0, 4.0, 0)))
        layer.append(cube("sx_gold_wing_l", (-4.9, 4.08, -2.6), (-2.1, 5.02, 3.2), "layer_edge", rot=(0, 12, 0), origin=(0, 4.5, 0)))
        layer.append(cube("sx_gold_wing_r", (2.1, 4.08, -2.6), (4.9, 5.02, 3.2), "layer_edge", rot=(0, -12, 0), origin=(0, 4.5, 0)))
        layer.append(cube("sx_blue_guard", (-4.4, 4.18, -1.0), (4.4, 5.06, 1.0), "layer_accent", origin=(0, 4.6, 0)))
        # Heavy silver die-cast metal sword protruding dramatically past +Z
        layer.append(cube("sx_metal_sword", (-1.3, 3.55, 2.08), (1.3, 5.22, 7.15), "layer_metal", origin=(0, 4.4, 0)))
        layer.append(cube("sx_metal_point", (-0.8, 3.72, 6.4), (0.8, 5.10, 8.0), "layer_metal", origin=(0, 4.4, 0)))
        layer.append(cube("sx_metal_pommel", (-1.2, 3.6, -5.05), (1.2, 5.12, -2.08), "layer_metal", origin=(0, 4.4, 0)))

    elif key == "nightmare_longinus_destroy":
        # LEFT-SPIN! 4 aggressive metallic silver + golden dragon heads on disc-integrated heavy layer
        for i, ang in enumerate((0, 90, 180, 270)):
            tile_head = "layer_metal" if i % 2 == 0 else "layer_edge"
            layer.append(cube(f"nl_dragon_head_{i}", (-2.8, 4.02, 2.1), (1.35, 5.18, 6.05), tile_head, rot=(0, ang + 24, 0), origin=(0, 4.5, 0)))
            layer.append(cube(f"nl_ice_wing_{i}", (1.1, 3.55, 2.6), (3.4, 4.88, 5.55), "layer_accent", rot=(0, ang - 18, 0), origin=(0, 4.3, 0)))
        layer.append(cube("nl_white_base_a", (-3.8, 3.25, -3.8), (3.8, 4.15, 3.8), "layer_primary", origin=(0, 4.0, 0)))
        layer.append(cube("nl_white_base_b", (-3.8, 3.28, -3.8), (3.8, 4.12, 3.8), "layer_primary", rot=(0, 45, 0), origin=(0, 4.0, 0)))

    elif key == "twin_nemesis_3hit_ultimate_reboot":
        # Menacing twin purple/black/crimson upper-smash dual scythe hammers
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"tn_hammer_lower_{i}", (-3.5, 3.25, 1.9), (3.5, 4.18, 5.15), "layer_primary", rot=(0, ang, 0), origin=(0, 4.0, 0)))
            layer.append(cube(f"tn_crimson_wing_{i}", (-2.9, 4.08, 2.2), (2.9, 5.06, 5.85), "layer_accent", rot=(0, ang - 8, 0), origin=(0, 4.5, 0)))
            layer.append(cube(f"tn_gold_edge_l_{i}", (-4.25, 3.65, 2.5), (-2.35, 5.02, 5.65), "layer_edge", rot=(0, ang + 24, 0), origin=(0, 4.4, 0)))
            layer.append(cube(f"tn_gold_edge_r_{i}", (2.35, 3.65, 2.5), (4.25, 5.02, 5.65), "layer_edge", rot=(0, ang - 24, 0), origin=(0, 4.4, 0)))

    elif key == "beat_kukulcan_7under_hunter":
        # Emerald, gold & crimson feathered serpent with 2 protruding trigger smash blades
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"bk_plume_base_{i}", (-3.25, 3.25, 1.9), (3.25, 4.18, 5.1), "layer_primary", rot=(0, ang, 0), origin=(0, 4.0, 0)))
            layer.append(cube(f"bk_trigger_blade_{i}", (1.1, 3.65, 3.1), (4.1, 5.05, 6.1), "layer_accent", rot=(0, ang - 24, 0), origin=(0, 4.4, 0)))
            layer.append(cube(f"bk_gold_crest_{i}", (-2.85, 4.1, 2.2), (1.6, 5.08, 5.4), "layer_edge", rot=(0, ang + 14, 0), origin=(0, 4.5, 0)))

    # === SEASON 3 TURBO / CHO-Z LAYER SYSTEM (7) ===
    elif key == "winning_valkyrie_12_volcanic":
        # 3 heavy silver DIE-CAST METAL WINGS inlaid over cobalt blue/gold/crimson Cho-Z shell!
        for i, ang in enumerate((0, 120, 240)):
            layer.append(cube(f"wv_blue_shell_{i}", (-2.1, 3.25, 1.95), (2.25, 4.22, 5.45), "layer_primary", rot=(0, ang, 0), origin=(0, 4.0, 0)))
            # Prominent silver Cho-Z metal wing blades!
            layer.append(cube(f"wv_metal_wing_{i}", (-1.45, 4.12, 2.25), (2.65, 5.14, 6.25), "layer_metal", rot=(0, ang - 16, 0), origin=(0, 4.5, 0)))
            layer.append(cube(f"wv_crimson_accent_{i}", (-0.75, 4.72, 2.15), (0.75, 5.20, 4.95), "layer_accent", rot=(0, ang + 8, 0), origin=(0, 4.8, 0)))
            layer.append(cube(f"wv_gold_barb_{i}", (1.65, 3.65, 4.45), (3.15, 5.0, 6.35), "layer_edge", rot=(0, ang - 28, 0), origin=(0, 4.5, 0)))

    elif key == "bloody_longinus_13_jolt":
        # LEFT-SPIN! 4 gleaming silver Cho-Z metallic dragon heads + pearl white/icy-blue/crimson veins
        for i, ang in enumerate((0, 90, 180, 270)):
            layer.append(cube(f"bl_metal_dragon_{i}", (-2.75, 4.05, 2.1), (1.3, 5.18, 6.15), "layer_metal", rot=(0, ang + 22, 0), origin=(0, 4.5, 0)))
            layer.append(cube(f"bl_white_wing_{i}", (-2.2, 3.25, 2.0), (2.1, 4.18, 5.35), "layer_primary", rot=(0, ang, 0), origin=(0, 4.0, 0)))
        for i, ang in enumerate((45, 225)):
            layer.append(cube(f"bl_crimson_fin_{i}", (-1.2, 3.65, 3.2), (1.8, 4.92, 5.85), "layer_accent", rot=(0, ang + 15, 0), origin=(0, 4.3, 0)))

    elif key == "vise_leopard_12lift_destroy":
        # Golden-amber, black & crimson biting leopard-jaw Cho-Z metal layer
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"vl_jaw_lower_{i}", (-3.4, 3.25, 1.9), (3.4, 4.18, 5.2), "layer_primary", rot=(0, ang, 0), origin=(0, 4.0, 0)))
            # Raised biting upper leopard jaw with silver metal fang bar
            layer.append(cube(f"vl_biting_plate_{i}", (-2.6, 4.12, 2.2), (2.6, 5.14, 5.75), "layer_accent", rot=(-8, ang, 0), origin=(0, 4.6, 0)))
            layer.append(cube(f"vl_metal_fangs_{i}", (-1.9, 3.85, 4.5), (1.9, 5.05, 6.15), "layer_metal", rot=(0, ang, 0), origin=(0, 4.5, 0)))
        for i, ang in enumerate((90, 270)):
            layer.append(cube(f"vl_crimson_claw_{i}", (-1.8, 3.6, 2.8), (1.8, 4.92, 5.55), "layer_edge", rot=(0, ang, 0), origin=(0, 4.3, 0)))

    elif key == "buster_xcalibur_1dash_sword":
        # Sliding EXTENDED colossal die-cast silver & gold Buster Sword!
        layer.append(cube("bx_shield_a", (-4.35, 3.25, -4.35), (4.35, 4.18, 4.35), "layer_primary", origin=(0, 4.0, 0)))
        layer.append(cube("bx_shield_b", (-4.35, 3.28, -4.35), (4.35, 4.15, 4.35), "layer_primary", rot=(0, 45, 0), origin=(0, 4.0, 0)))
        layer.append(cube("bx_blue_wing_l", (-4.9, 4.08, -2.5), (-2.1, 5.02, 3.4), "layer_accent", rot=(0, 12, 0), origin=(0, 4.5, 0)))
        layer.append(cube("bx_blue_wing_r", (2.1, 4.08, -2.5), (4.9, 5.02, 3.4), "layer_accent", rot=(0, -12, 0), origin=(0, 4.5, 0)))
        layer.append(cube("bx_gold_guard", (-4.55, 4.2, -1.05), (4.55, 5.1, 1.05), "layer_edge", origin=(0, 4.6, 0)))
        # Extreme extended Buster Sword tip protruding +8.4 units!
        layer.append(cube("bx_metal_blade", (-1.4, 3.55, 2.1), (1.4, 5.24, 7.4), "layer_metal", origin=(0, 4.4, 0)))
        layer.append(cube("bx_metal_super_tip", (-0.85, 3.72, 6.7), (0.85, 5.12, 8.4), "layer_metal", origin=(0, 4.4, 0)))
        layer.append(cube("bx_pommel", (-1.15, 3.6, -4.7), (1.15, 5.06, -2.1), "layer_metal", origin=(0, 4.4, 0)))

    elif key == "cho_z_valkyrie_zenith_evolution":
        # Valt's ultimate Cho-Z Awakening Bey: 3 heavy metal/blue/crimson wings + 3 DEPLOYED GOLD BURST-STOPPER WINGS!
        for i, ang in enumerate((0, 120, 240)):
            layer.append(cube(f"czv_blue_wing_{i}", (-2.1, 3.25, 1.95), (2.3, 4.22, 5.55), "layer_primary", rot=(0, ang, 0), origin=(0, 4.0, 0)))
            layer.append(cube(f"czv_metal_blade_{i}", (-1.55, 4.12, 2.2), (2.45, 5.12, 6.05), "layer_metal", rot=(0, ang - 12, 0), origin=(0, 4.5, 0)))
            # Deployed golden Cho-Z Awakening burst-stopper wings flaring outward!
            layer.append(cube(f"czv_awakening_wing_{i}", (1.5, 3.75, 4.1), (3.45, 5.14, 6.55), "layer_edge", rot=(0, ang - 28, 0), origin=(0, 4.5, 0)))
            layer.append(cube(f"czv_crimson_rib_{i}", (-0.65, 4.78, 2.15), (0.65, 5.22, 5.0), "layer_accent", rot=(0, ang + 8, 0), origin=(0, 4.8, 0)))

    elif key == "left_apollos_12meteor_sword":
        # LEFT-SPIN! Radiant golden-white solar flare metal blades sweeping counter-clockwise
        for i, ang in enumerate((0, 120, 240)):
            layer.append(cube(f"la_white_base_{i}", (-2.2, 3.25, 2.0), (2.1, 4.2, 5.35), "layer_primary", rot=(0, ang, 0), origin=(0, 4.0, 0)))
            layer.append(cube(f"la_solar_metal_{i}", (-2.75, 4.08, 2.2), (1.55, 5.14, 6.05), "layer_edge", rot=(0, ang + 20, 0), origin=(0, 4.5, 0)))
            layer.append(cube(f"la_flame_tip_{i}", (-3.45, 3.7, 3.8), (-1.2, 5.02, 6.35), "layer_accent", rot=(0, ang + 34, 0), origin=(0, 4.5, 0)))

    elif key == "right_artemis_12meteor_sword":
        # RIGHT-SPIN! Sleek silver/indigo/cyan lunar crescent metal blades sweeping clockwise
        for i, ang in enumerate((0, 120, 240)):
            layer.append(cube(f"ra_indigo_base_{i}", (-2.1, 3.25, 2.0), (2.2, 4.2, 5.35), "layer_primary", rot=(0, ang, 0), origin=(0, 4.0, 0)))
            layer.append(cube(f"ra_lunar_metal_{i}", (-1.55, 4.08, 2.2), (2.75, 5.14, 6.05), "layer_metal", rot=(0, ang - 20, 0), origin=(0, 4.5, 0)))
            layer.append(cube(f"ra_cyan_crescent_{i}", (1.2, 3.7, 3.8), (3.45, 5.02, 6.35), "layer_accent", rot=(0, ang - 34, 0), origin=(0, 4.5, 0)))
    else:
        raise ValueError(f"Unknown model key: {key}")

    return layer, emblem


def compute_cube_faces(c: dict[str, Any]) -> dict[str, list[int]]:
    dx = c["to"][0] - c["from"][0]
    dy = c["to"][1] - c["from"][1]
    dz = c["to"][2] - c["from"][2]
    is_emblem = c["top_tile"] == "emblem"
    return {
        "north": face_uv_rect(c["tile"], dx, dy),
        "south": face_uv_rect(c["tile"], dx, dy),
        "east": face_uv_rect(c["tile"], dz, dy),
        "west": face_uv_rect(c["tile"], dz, dy),
        "up": face_uv_rect(c["top_tile"], dx, dz, full_tile=is_emblem),
        "down": face_uv_rect(c["tile"], dx, dz),
    }


def make_bbmodel(spec: dict[str, Any], png_bytes: bytes, bones: dict[str, list[dict[str, Any]]]) -> dict[str, Any]:
    model_id = spec["id"]
    elements: list[dict[str, Any]] = []
    bone_uuids: dict[str, list[str]] = {}

    for bname, clist in bones.items():
        ids: list[str] = []
        for idx, c in enumerate(clist):
            cid = det_uuid(f"{model_id}:{bname}:{c['name']}:{idx}")
            ids.append(cid)
            f_uvs = compute_cube_faces(c)
            faces = {fname: {"uv": rect, "texture": 0} for fname, rect in f_uvs.items()}
            elements.append(
                {
                    "name": c["name"],
                    "box_uv": False,
                    "rescale": False,
                    "locked": False,
                    "from": c["from"],
                    "to": c["to"],
                    "autouv": 0,
                    "color": 0,
                    "origin": c["origin"],
                    "rotation": c["rotation"],
                    "faces": faces,
                    "type": "cube",
                    "uuid": cid,
                }
            )
        bone_uuids[bname] = ids

    def group(name: str, origin: list[float], children: list[Any]) -> dict[str, Any]:
        return {
            "name": name,
            "origin": origin,
            "color": 0,
            "uuid": det_uuid(f"{model_id}:group:{name}"),
            "export": True,
            "mirror_uv": False,
            "isOpen": True,
            "locked": False,
            "visibility": True,
            "autouv": 0,
            "children": children,
        }

    emblem_group = group("center_emblem", [0, 5.0, 0], bone_uuids["center_emblem"])
    top_group = group("top_layer", [0, 4.0, 0], bone_uuids["top_layer"] + [emblem_group])
    disc_group = group("weight_disc", [0, 2.5, 0], bone_uuids["weight_disc"])
    tip_group = group("performance_tip", [0, 1.0, 0], bone_uuids["performance_tip"])
    fx_group = group("effects", [0, 3.5, 0], [])
    root_group = group("root", [0, 0, 0], [tip_group, disc_group, top_group, fx_group])

    b64 = base64.b64encode(png_bytes).decode("ascii")
    return {
        "meta": {"format_version": "4.10", "model_format": "geckolib_model", "box_uv": False},
        "name": model_id,
        "model_identifier": f"geometry.{model_id}",
        "visible_box": [2, 1.5, 0],
        "variable_placeholders": "",
        "variable_placeholder_buttons": [],
        "timeline_setups": [],
        "unhandled_root_fields": {},
        "resolution": {"width": TEX_SIZE, "height": TEX_SIZE},
        "elements": elements,
        "outliner": [root_group],
        "textures": [
            {
                "path": f"../../textures/{model_id}.png",
                "name": f"{model_id}.png",
                "folder": "entity",
                "namespace": MOD_ID,
                "id": "0",
                "particle": False,
                "render_mode": "default",
                "render_sides": "auto",
                "frame_time": 1,
                "frame_order_type": "loop",
                "frame_order": "",
                "frame_interpolate": False,
                "visible": True,
                "mode": "bitmap",
                "saved": True,
                "uuid": det_uuid(f"{model_id}:tex:0"),
                "relative_path": f"../../textures/{model_id}.png",
                "source": f"data:image/png;base64,{b64}",
            }
        ],
    }


def make_geo_json(spec: dict[str, Any], bones: dict[str, list[dict[str, Any]]]) -> dict[str, Any]:
    def convert_cubes(clist: list[dict[str, Any]]) -> list[dict[str, Any]]:
        out: list[dict[str, Any]] = []
        for c in clist:
            fx, fy, fz = c["from"]
            tx, ty, tz = c["to"]
            px, py, pz = c["origin"]
            rx, ry, rz = c["rotation"]
            sx, sy, sz = round(tx - fx, 3), round(ty - fy, 3), round(tz - fz, 3)
            f_uvs = compute_cube_faces(c)
            uv_map = {
                fname: {"uv": [r[0], r[1]], "uv_size": [r[2] - r[0], r[3] - r[1]]}
                for fname, r in f_uvs.items()
            }
            geo_cube: dict[str, Any] = {
                "origin": [round(-tx, 3), round(fy, 3), round(fz, 3)],
                "size": [sx, sy, sz],
                "uv": uv_map,
            }
            if any(abs(a) > 1e-6 for a in (rx, ry, rz)):
                geo_cube["pivot"] = [round(-px, 3), round(py, 3), round(pz, 3)]
                geo_cube["rotation"] = [round(-rx, 3), round(-ry, 3), round(rz, 3)]
            out.append(geo_cube)
        return out

    geo_bones = [
        {"name": "root", "pivot": [0, 0, 0]},
        {"name": "performance_tip", "parent": "root", "pivot": [0, 1.0, 0], "cubes": convert_cubes(bones["performance_tip"])},
        {"name": "weight_disc", "parent": "root", "pivot": [0, 2.5, 0], "cubes": convert_cubes(bones["weight_disc"])},
        {"name": "top_layer", "parent": "root", "pivot": [0, 4.0, 0], "cubes": convert_cubes(bones["top_layer"])},
        {"name": "center_emblem", "parent": "top_layer", "pivot": [0, 5.0, 0], "cubes": convert_cubes(bones["center_emblem"])},
        {"name": "effects", "parent": "root", "pivot": [0, 3.5, 0]},
    ]
    return {
        "format_version": "1.12.0",
        "minecraft:geometry": [
            {
                "description": {
                    "identifier": f"geometry.{spec['id']}",
                    "texture_width": TEX_SIZE,
                    "texture_height": TEX_SIZE,
                    "visible_bounds_width": 2,
                    "visible_bounds_height": 1.5,
                    "visible_bounds_offset": [0, 0.5, 0],
                },
                "bones": geo_bones,
            }
        ],
    }


def make_shared_animations() -> dict[str, Any]:
    return {
        "format_version": "1.8.0",
        "animations": {
            "animation.beyblade.idle": {
                "loop": True,
                "animation_length": 1.0,
                "bones": {"root": {"rotation": [0, 0, 0], "position": [0, 0, 0]}},
            },
            "animation.beyblade.launch": {
                "loop": False,
                "animation_length": 0.35,
                "bones": {
                    "root": {
                        "position": {"0.0": [0, 6, 0], "0.2": [0, 0, 0], "0.28": [0, 0.6, 0], "0.35": [0, 0, 0]},
                        "rotation": {"0.0": [8, 0, 0], "0.35": [0, -360, 0]},
                    }
                },
            },
            "animation.beyblade.spin_right": {
                "loop": True,
                "animation_length": 0.25,
                "bones": {"root": {"rotation": {"0.0": [0, 0, 0], "0.25": [0, -360, 0]}}},
            },
            "animation.beyblade.spin_left": {
                "loop": True,
                "animation_length": 0.25,
                "bones": {"root": {"rotation": {"0.0": [0, 0, 0], "0.25": [0, 360, 0]}}},
            },
            "animation.beyblade.wobble": {
                "loop": True,
                "animation_length": 0.6,
                "bones": {
                    "root": {
                        "rotation": {
                            "0.0": [12, 0, 0],
                            "0.15": [0, -180, 12],
                            "0.3": [-12, -360, 0],
                            "0.45": [0, -540, -12],
                            "0.6": [12, -720, 0],
                        }
                    }
                },
            },
            "animation.beyblade.hit_recoil": {
                "loop": False,
                "animation_length": 0.25,
                "bones": {
                    "root": {
                        "rotation": {"0.0": [0, 0, 0], "0.08": [-16, -90, 10], "0.25": [0, -270, 0]},
                        "position": {"0.0": [0, 0, 0], "0.08": [0, 1.2, 0], "0.25": [0, 0, 0]},
                    },
                    "top_layer": {"rotation": {"0.0": [0, 0, 0], "0.08": [0, 18, 0], "0.25": [0, 0, 0]}},
                },
            },
            "animation.beyblade.burst_split": {
                "loop": "hold_on_last_frame",
                "animation_length": 0.5,
                "bones": {
                    "top_layer": {
                        "position": {"0.0": [0, 0, 0], "0.2": [3.5, 5.0, -2.0], "0.5": [6.5, -2.5, -3.5]},
                        "rotation": {"0.0": [0, 0, 0], "0.5": [72, 220, -48]},
                    },
                    "weight_disc": {
                        "position": {"0.0": [0, 0, 0], "0.2": [-3.0, 2.5, 2.5], "0.5": [-5.5, -1.8, 4.0]},
                        "rotation": {"0.0": [0, 0, 0], "0.5": [-55, -180, 40]},
                    },
                    "performance_tip": {
                        "position": {"0.0": [0, 0, 0], "0.25": [1.0, 1.0, 2.5], "0.5": [2.0, -0.3, 4.5]},
                        "rotation": {"0.0": [0, 0, 0], "0.5": [85, 90, 20]},
                    },
                },
            },
            "animation.beyblade.stop": {
                "loop": "hold_on_last_frame",
                "animation_length": 0.4,
                "bones": {
                    "root": {
                        "rotation": {"0.0": [14, 0, 0], "0.4": [68, 25, 0]},
                        "position": {"0.0": [0, 0, 0], "0.4": [0, 0.8, 0]},
                    }
                },
            },
        },
    }


ALL_ATTACK_ROSTER: list[dict[str, Any]] = [
    # === SEASON 1 SINGLE LAYER (5) ===
    {
        "id": "valkyrie_wing_accel",
        "display_name": "Valkyrie Wing Accel",
        "hasbro_name": "Valtryek Wing Accel",
        "blader": "Valt Aoi",
        "series": "Beyblade Burst",
        "system": "single_layer",
        "spin": "right",
        "layer": "Valkyrie",
        "disc": "wing",
        "frame": None,
        "driver": "accel",
        "emblem": "valkyrie",
        "stats": {"attack": 8, "burst": 7, "defense": 2, "weight": 4, "agility": 9, "stamina": 3},
        "palette": {"primary": "#2662D6", "accent": "#4FD4FF", "edge": "#F4C430", "metal": "#B8C0CC", "driver_body": "#2064E0", "driver_tip": "#D93838", "core": "#162E6B", "highlight": "#FFF2A6"},
    },
    {
        "id": "deathscyther_oval_accel",
        "display_name": "Deathscyther Oval Accel",
        "hasbro_name": "Doomscizor Oval Accel",
        "blader": "Daigo Kurogami",
        "series": "Beyblade Burst",
        "system": "single_layer",
        "spin": "right",
        "layer": "Deathscyther",
        "disc": "oval",
        "frame": None,
        "driver": "accel",
        "emblem": "deathscyther",
        "stats": {"attack": 7, "burst": 6, "defense": 3, "weight": 4, "agility": 8, "stamina": 5},
        "palette": {"primary": "#2C253A", "accent": "#7C42C8", "edge": "#9AE842", "metal": "#AEB6C2", "driver_body": "#241E30", "driver_tip": "#743AC0", "core": "#171320", "highlight": "#D7FF9E"},
    },
    {
        "id": "odin_central_blow",
        "display_name": "Odin Central Blow",
        "hasbro_name": "Odax Central Blow",
        "blader": "Orochi Ginba",
        "series": "Beyblade Burst",
        "system": "single_layer",
        "spin": "right",
        "layer": "Odin",
        "disc": "central",
        "frame": None,
        "driver": "blow",
        "emblem": "odin",
        "stats": {"attack": 7, "burst": 7, "defense": 3, "weight": 5, "agility": 8, "stamina": 4},
        "palette": {"primary": "#224285", "accent": "#3CB8DA", "edge": "#E8D46B", "metal": "#BEC6D0", "driver_body": "#244A94", "driver_tip": "#34ACC8", "core": "#16274C", "highlight": "#F4F9FF"},
    },
    {
        "id": "minoboros_oval_quake",
        "display_name": "Minoboros Oval Quake",
        "hasbro_name": "Minoboros Oval Quake",
        "blader": "Season 1 Single Layer",
        "series": "Beyblade Burst",
        "system": "single_layer",
        "spin": "right",
        "layer": "Minoboros",
        "disc": "oval",
        "frame": None,
        "driver": "quake",
        "emblem": "minoboros",
        "stats": {"attack": 8, "burst": 7, "defense": 2, "weight": 4, "agility": 9, "stamina": 2},
        "palette": {"primary": "#BC2F2F", "accent": "#EE7F2D", "edge": "#DDB64E", "metal": "#A8B0BC", "driver_body": "#9E2828", "driver_tip": "#E86E28", "core": "#3E1C1E", "highlight": "#FFE08A"},
    },
    {
        "id": "xcalibur_force_xtreme",
        "display_name": "Xcalibur Force Xtreme",
        "hasbro_name": "Xcalius Force Xtreme",
        "blader": "Xander Shakadera",
        "series": "Beyblade Burst",
        "system": "single_layer",
        "spin": "right",
        "layer": "Xcalibur",
        "disc": "force",
        "frame": None,
        "driver": "xtreme",
        "emblem": "xcalibur",
        "metal_edge": True,
        "stats": {"attack": 9, "burst": 9, "defense": 2, "weight": 6, "agility": 8, "stamina": 2},
        "palette": {"primary": "#C92634", "accent": "#F0BE32", "edge": "#D4DCE6", "metal": "#B6BFC9", "driver_body": "#B8222E", "driver_tip": "#D93232", "core": "#4E1824", "highlight": "#FFFFFF"},
    },
    # === SEASON 1 DUAL LAYER (7) ===
    {
        "id": "victory_valkyrie_boost_variable",
        "display_name": "Victory Valkyrie Boost Variable",
        "hasbro_name": "Victory Valtryek V2 Boost Variable",
        "blader": "Valt Aoi",
        "series": "Beyblade Burst",
        "system": "dual_layer",
        "spin": "right",
        "layer": "Victory Valkyrie",
        "disc": "boost",
        "frame": None,
        "driver": "variable",
        "emblem": "valkyrie",
        "stats": {"attack": 9, "burst": 8, "defense": 2, "weight": 6, "agility": 10, "stamina": 3},
        "palette": {"primary": "#1E54CC", "accent": "#46D6FC", "edge": "#F5C834", "metal": "#BFC7D4", "driver_body": "#1C56D6", "driver_tip": "#E23838", "core": "#142A66", "highlight": "#FFF4B0"},
    },
    {
        "id": "dark_deathscyther_force_jaggy",
        "display_name": "Dark Deathscyther Force Jaggy",
        "hasbro_name": "Dark Doomscizor D2 Force Jaggy",
        "blader": "Daigo Kurogami",
        "series": "Beyblade Burst",
        "system": "dual_layer",
        "spin": "right",
        "layer": "Dark Deathscyther",
        "disc": "force",
        "frame": None,
        "driver": "jaggy",
        "emblem": "deathscyther",
        "stats": {"attack": 8, "burst": 7, "defense": 5, "weight": 6, "agility": 8, "stamina": 6},
        "palette": {"primary": "#231F2E", "accent": "#8438CA", "edge": "#D9386C", "metal": "#A8B0BE", "driver_body": "#2A2438", "driver_tip": "#9040DA", "core": "#16121F", "highlight": "#F5A8FF"},
    },
    {
        "id": "obelisk_odin_triple_xtreme",
        "display_name": "Obelisk Odin Triple Xtreme",
        "hasbro_name": "Obelisk Odax O2 Triple Xtreme",
        "blader": "Orochi Ginba",
        "series": "Beyblade Burst",
        "system": "dual_layer",
        "spin": "right",
        "layer": "Obelisk Odin",
        "disc": "triple",
        "frame": None,
        "driver": "xtreme",
        "emblem": "odin",
        "stats": {"attack": 9, "burst": 8, "defense": 3, "weight": 6, "agility": 9, "stamina": 3},
        "palette": {"primary": "#224694", "accent": "#32C6C6", "edge": "#EED05E", "metal": "#C0C8D4", "driver_body": "#2250A2", "driver_tip": "#2BB6B6", "core": "#152B58", "highlight": "#F2FFFF"},
    },
    {
        "id": "xeno_xcalibur_magnum_impact",
        "display_name": "Xeno Xcalibur Magnum Impact",
        "hasbro_name": "Xeno Xcalius X2 Magnum Impact",
        "blader": "Xander Shakadera",
        "series": "Beyblade Burst",
        "system": "dual_layer",
        "spin": "right",
        "layer": "Xeno Xcalibur",
        "disc": "magnum",
        "frame": None,
        "driver": "impact",
        "emblem": "xcalibur",
        "metal_edge": True,
        "stats": {"attack": 10, "burst": 10, "defense": 2, "weight": 8, "agility": 8, "stamina": 2},
        "palette": {"primary": "#BE2230", "accent": "#F2C034", "edge": "#DCE4EE", "metal": "#B0B9C6", "driver_body": "#A81E2A", "driver_tip": "#DC3434", "core": "#44151E", "highlight": "#FFFFFF"},
    },
    {
        "id": "mad_minoboros_quarter_quake",
        "display_name": "Mad Minoboros Quarter Quake",
        "hasbro_name": "Mad Minoboros M2 Quarter Quake",
        "blader": "Season 1 Dual Layer",
        "series": "Beyblade Burst",
        "system": "dual_layer",
        "spin": "right",
        "layer": "Mad Minoboros",
        "disc": "quarter",
        "frame": None,
        "driver": "quake",
        "emblem": "minoboros",
        "stats": {"attack": 9, "burst": 8, "defense": 2, "weight": 6, "agility": 9, "stamina": 2},
        "palette": {"primary": "#C42A2A", "accent": "#EE8C2B", "edge": "#E4BE50", "metal": "#A5AEBA", "driver_body": "#922424", "driver_tip": "#EA7E24", "core": "#361A1E", "highlight": "#FFE89E"},
    },
    {
        "id": "beast_behemoth_heavy_hold",
        "display_name": "Beast Behemoth Heavy Hold",
        "hasbro_name": "Beast Betromoth B2 Heavy Hold",
        "blader": "Ben Azuki",
        "series": "Beyblade Burst",
        "system": "dual_layer",
        "spin": "right",
        "layer": "Beast Behemoth",
        "disc": "heavy",
        "frame": None,
        "driver": "hold",
        "emblem": "behemoth",
        "stats": {"attack": 8, "burst": 8, "defense": 4, "weight": 8, "agility": 7, "stamina": 4},
        "palette": {"primary": "#822238", "accent": "#E66A2A", "edge": "#EEB83E", "metal": "#9FA7B5", "driver_body": "#521E2E", "driver_tip": "#D85C26", "core": "#2C1622", "highlight": "#FFE38E"},
    },
    {
        "id": "lost_longinus_nine_spiral",
        "display_name": "Lost Longinus Nine Spiral",
        "hasbro_name": "Lost Luinor L2 Nine Spiral",
        "blader": "Lui Shirosagi",
        "series": "Beyblade Burst",
        "system": "dual_layer",
        "spin": "left",
        "layer": "Lost Longinus",
        "disc": "nine",
        "frame": None,
        "driver": "spiral",
        "emblem": "longinus",
        "metal_edge": True,
        "stats": {"attack": 10, "burst": 9, "defense": 3, "weight": 9, "agility": 9, "stamina": 3},
        "palette": {"primary": "#E4ECF5", "accent": "#4AD0F2", "edge": "#D42C48", "layer_metal": "#C8D2DE", "metal": "#B8C2D0", "driver_body": "#36B8DE", "driver_tip": "#E4F0FC", "core": "#D42C48", "highlight": "#FFFFFF"},
    },
    # === SEASON 2 EVOLUTION / GOD LAYER SYSTEM (7) ===
    {
        "id": "god_valkyrie_6vortex_reboot",
        "display_name": "God Valkyrie 6Vortex Reboot",
        "hasbro_name": "Genesis Valtryek V3 6Vortex Reboot",
        "blader": "Valt Aoi",
        "series": "Beyblade Burst Evolution",
        "system": "god_layer",
        "spin": "right",
        "layer": "God Valkyrie",
        "disc": "6",
        "frame": "vortex",
        "driver": "reboot",
        "emblem": "valkyrie",
        "stats": {"attack": 10, "burst": 9, "defense": 3, "weight": 7, "agility": 9, "stamina": 4},
        "palette": {"primary": "#1A52CE", "accent": "#44D8FF", "edge": "#F2C430", "frame": "#F06424", "metal": "#BCC4D0", "driver_body": "#E8EEF5", "driver_tip": "#E23434", "core": "#12265E", "highlight": "#FFF4A8"},
    },
    {
        "id": "strike_god_valkyrie_6vortex_ultimate_reboot",
        "display_name": "Strike God Valkyrie 6Vortex Ultimate Reboot",
        "hasbro_name": "Strike Valtryek V3 6Vortex Ultimate Reboot",
        "blader": "Valt Aoi",
        "series": "Beyblade Burst Evolution",
        "system": "god_layer",
        "spin": "right",
        "layer": "Strike God Valkyrie",
        "disc": "6",
        "frame": "vortex",
        "driver": "ultimate_reboot",
        "emblem": "valkyrie",
        "stats": {"attack": 11, "burst": 10, "defense": 3, "weight": 8, "agility": 10, "stamina": 4},
        "palette": {"primary": "#1748BE", "accent": "#DE2E3C", "edge": "#F7CA36", "frame": "#F06424", "metal": "#C0C8D4", "driver_body": "#1B56D8", "driver_tip": "#E62E34", "core": "#112258", "highlight": "#FFF6B8"},
    },
    {
        "id": "killer_deathscyther_2vortex_hunter",
        "display_name": "Killer Deathscyther 2Vortex Hunter",
        "hasbro_name": "Krusher Doomscizor D3 2Vortex Hunter",
        "blader": "Daigo Kurogami",
        "series": "Beyblade Burst Evolution",
        "system": "god_layer",
        "spin": "right",
        "layer": "Killer Deathscyther",
        "disc": "2",
        "frame": "vortex",
        "driver": "hunter",
        "emblem": "deathscyther",
        "stats": {"attack": 9, "burst": 8, "defense": 4, "weight": 7, "agility": 9, "stamina": 5},
        "palette": {"primary": "#211D2C", "accent": "#8236CC", "edge": "#A6F038", "frame": "#7E32C4", "metal": "#AEB6C2", "driver_body": "#1C1826", "driver_tip": "#8C38D8", "core": "#13101B", "highlight": "#E0FFA8"},
    },
    {
        "id": "sieg_xcalibur_1_iron",
        "display_name": "Sieg Xcalibur 1 Iron",
        "hasbro_name": "Surge Xcalius X3 1 Iron",
        "blader": "Xander Shakadera",
        "series": "Beyblade Burst Evolution",
        "system": "god_layer",
        "spin": "right",
        "layer": "Sieg Xcalibur",
        "disc": "1",
        "frame": None,
        "driver": "iron",
        "emblem": "xcalibur",
        "metal_edge": True,
        "stats": {"attack": 11, "burst": 11, "defense": 3, "weight": 9, "agility": 8, "stamina": 3},
        "palette": {"primary": "#C82032", "accent": "#1E58C8", "edge": "#F4C230", "layer_metal": "#DCE4EE", "metal": "#B8C2D0", "driver_body": "#B81E2E", "driver_tip": "#C4CCD8", "core": "#481420", "highlight": "#FFFFFF"},
    },
    {
        "id": "nightmare_longinus_destroy",
        "display_name": "Nightmare Longinus Destroy",
        "hasbro_name": "Nightmare Luinor L3 Destroy",
        "blader": "Lui Shirosagi",
        "series": "Beyblade Burst Evolution",
        "system": "god_layer",
        "spin": "left",
        "layer": "Nightmare Longinus",
        "disc": "integrated",
        "frame": None,
        "driver": "destroy",
        "emblem": "longinus",
        "metal_edge": True,
        "stats": {"attack": 11, "burst": 10, "defense": 4, "weight": 11, "agility": 9, "stamina": 4},
        "palette": {"primary": "#E6EEF8", "accent": "#38C8F2", "edge": "#E8B93A", "layer_metal": "#CCD6E4", "metal": "#BCC6D4", "driver_body": "#1D56B8", "driver_tip": "#42CCF5", "core": "#D82442", "highlight": "#FFFFFF"},
    },
    {
        "id": "twin_nemesis_3hit_ultimate_reboot",
        "display_name": "Twin Nemesis 3Hit Ultimate Reboot",
        "hasbro_name": "Twin Noctemis N3 3Hit Ultimate Reboot",
        "blader": "Norman Tarver",
        "series": "Beyblade Burst Evolution",
        "system": "god_layer",
        "spin": "right",
        "layer": "Twin Nemesis",
        "disc": "3",
        "frame": "hit",
        "driver": "ultimate_reboot",
        "emblem": "nemesis",
        "stats": {"attack": 10, "burst": 9, "defense": 4, "weight": 8, "agility": 8, "stamina": 4},
        "palette": {"primary": "#2C1E42", "accent": "#C82444", "edge": "#E8B838", "frame": "#B8203E", "metal": "#A8B0BE", "driver_body": "#241838", "driver_tip": "#D42A48", "core": "#181026", "highlight": "#FFE294"},
    },
    {
        "id": "beat_kukulcan_7under_hunter",
        "display_name": "Beat Kukulcan 7Under Hunter",
        "hasbro_name": "Beat Kukulcan K3 7Under Hunter",
        "blader": "Kurt Baratier",
        "series": "Beyblade Burst Evolution",
        "system": "god_layer",
        "spin": "right",
        "layer": "Beat Kukulcan",
        "disc": "7",
        "frame": "under",
        "driver": "hunter",
        "emblem": "kukulcan",
        "stats": {"attack": 10, "burst": 9, "defense": 4, "weight": 8, "agility": 9, "stamina": 4},
        "palette": {"primary": "#1C7A52", "accent": "#D62B3C", "edge": "#F0C234", "frame": "#189462", "metal": "#B4BCC8", "driver_body": "#165C3E", "driver_tip": "#D42E3E", "core": "#103B28", "highlight": "#FFF0A6"},
    },
    # === SEASON 3 TURBO / CHO-Z LAYER SYSTEM (7) ===
    {
        "id": "winning_valkyrie_12_volcanic",
        "display_name": "Winning Valkyrie 12 Volcanic",
        "hasbro_name": "Wonder Valtryek V4 12 Volcanic",
        "blader": "Valt Aoi",
        "series": "Beyblade Burst Turbo",
        "system": "cho_z",
        "spin": "right",
        "layer": "Winning Valkyrie",
        "disc": "12",
        "frame": None,
        "driver": "volcanic",
        "emblem": "valkyrie",
        "metal_edge": True,
        "stats": {"attack": 11, "burst": 10, "defense": 3, "weight": 10, "agility": 10, "stamina": 3},
        "palette": {"primary": "#1C56D6", "accent": "#DF2C3C", "edge": "#F6C832", "layer_metal": "#D6E0EC", "metal": "#B8C2CE", "driver_body": "#E23438", "driver_tip": "#F07038", "core": "#122966", "highlight": "#FFF6B8"},
    },
    {
        "id": "bloody_longinus_13_jolt",
        "display_name": "Bloody Longinus 13 Jolt",
        "hasbro_name": "Brutal Luinor L4 13 Jolt",
        "blader": "Lui Shirosagi",
        "series": "Beyblade Burst Turbo",
        "system": "cho_z",
        "spin": "left",
        "layer": "Bloody Longinus",
        "disc": "13",
        "frame": None,
        "driver": "jolt",
        "emblem": "longinus",
        "metal_edge": True,
        "stats": {"attack": 12, "burst": 11, "defense": 4, "weight": 11, "agility": 10, "stamina": 3},
        "palette": {"primary": "#EBF2FA", "accent": "#D82442", "edge": "#40CCF4", "layer_metal": "#D2DCE8", "metal": "#BAC4D2", "driver_body": "#2466CC", "driver_tip": "#DF2844", "core": "#C81E3C", "highlight": "#FFFFFF"},
    },
    {
        "id": "vise_leopard_12lift_destroy",
        "display_name": "Vise Leopard 12Lift Destroy",
        "hasbro_name": "Vise Leopard L4 12Lift Destroy",
        "blader": "Laban Vanot",
        "series": "Beyblade Burst Turbo",
        "system": "cho_z",
        "spin": "right",
        "layer": "Vise Leopard",
        "disc": "12",
        "frame": "lift",
        "driver": "destroy",
        "emblem": "leopard",
        "stats": {"attack": 10, "burst": 10, "defense": 5, "weight": 10, "agility": 8, "stamina": 5},
        "palette": {"primary": "#26232C", "accent": "#F0A824", "edge": "#D62E3E", "frame": "#E8981E", "layer_metal": "#CCD4E0", "metal": "#AEB6C4", "driver_body": "#24202A", "driver_tip": "#EEA622", "core": "#1A161E", "highlight": "#FFF0A0"},
    },
    {
        "id": "buster_xcalibur_1dash_sword",
        "display_name": "Buster Xcalibur 1' Sword",
        "hasbro_name": "Breaker Xcalius X4 1' Sword",
        "blader": "Xander Shakadera",
        "series": "Beyblade Burst Turbo",
        "system": "cho_z",
        "spin": "right",
        "layer": "Buster Xcalibur",
        "disc": "1dash",
        "frame": None,
        "driver": "sword",
        "emblem": "xcalibur",
        "metal_edge": True,
        "stats": {"attack": 12, "burst": 12, "defense": 2, "weight": 11, "agility": 9, "stamina": 2},
        "palette": {"primary": "#C81C2E", "accent": "#1E52C4", "edge": "#F5C430", "layer_metal": "#DCE4F0", "metal": "#B8C2D0", "driver_body": "#C81E2E", "driver_tip": "#F0B828", "core": "#46121C", "highlight": "#FFFFFF"},
    },
    {
        "id": "cho_z_valkyrie_zenith_evolution",
        "display_name": "Cho-Z Valkyrie Zenith Evolution",
        "hasbro_name": "Turbo Valtryek V5 Zenith Evolution",
        "blader": "Valt Aoi",
        "series": "Beyblade Burst Turbo",
        "system": "cho_z",
        "spin": "right",
        "layer": "Cho-Z Valkyrie",
        "disc": "zenith",
        "frame": None,
        "driver": "evolution",
        "emblem": "valkyrie",
        "metal_edge": True,
        "stats": {"attack": 12, "burst": 11, "defense": 5, "weight": 12, "agility": 10, "stamina": 5},
        "palette": {"primary": "#164CC8", "accent": "#E02C3C", "edge": "#F8CA34", "frame": "#DE2C3C", "layer_metal": "#D6E0EC", "metal": "#BAC4D2", "driver_body": "#1C56D6", "driver_tip": "#E43038", "core": "#10245C", "highlight": "#FFF8C0"},
    },
    {
        "id": "left_apollos_12meteor_sword",
        "display_name": "Left Apollos 12Meteor Sword",
        "hasbro_name": "Left Astro A4 12Meteor Sword",
        "blader": "Evel / Eclipse Duo",
        "series": "Beyblade Burst Turbo",
        "system": "cho_z",
        "spin": "left",
        "layer": "Left Apollos",
        "disc": "12",
        "frame": "meteor",
        "driver": "sword",
        "emblem": "apollos",
        "stats": {"attack": 10, "burst": 9, "defense": 4, "weight": 10, "agility": 9, "stamina": 4},
        "palette": {"primary": "#F2F4F8", "accent": "#F06E22", "edge": "#F4C22C", "frame": "#EE8A24", "layer_metal": "#DCE4EE", "metal": "#BEC6D2", "driver_body": "#E88222", "driver_tip": "#F4C430", "core": "#7A3414", "highlight": "#FFFFFF"},
    },
    {
        "id": "right_artemis_12meteor_sword",
        "display_name": "Right Artemis 12Meteor Sword",
        "hasbro_name": "Right Artemis A4 12Meteor Sword",
        "blader": "Evel / Eclipse Duo",
        "series": "Beyblade Burst Turbo",
        "system": "cho_z",
        "spin": "right",
        "layer": "Right Artemis",
        "disc": "12",
        "frame": "meteor",
        "driver": "sword",
        "emblem": "artemis",
        "metal_edge": True,
        "stats": {"attack": 10, "burst": 9, "defense": 4, "weight": 10, "agility": 9, "stamina": 4},
        "palette": {"primary": "#1E2B68", "accent": "#3CCCF0", "edge": "#C8D6E8", "frame": "#32BCE4", "layer_metal": "#D2DCE8", "metal": "#B8C2D0", "driver_body": "#24347A", "driver_tip": "#42D0F4", "core": "#121A42", "highlight": "#F4FFFF"},
    },
]

# Backward-compatible alias for scripts importing S1_ATTACK_ROSTER
S1_ATTACK_ROSTER = ALL_ATTACK_ROSTER


def validate_outputs(catalog: list[dict[str, Any]], anim_data: dict[str, Any]) -> None:
    expected_bones = {"root", "performance_tip", "weight_disc", "top_layer", "center_emblem", "effects"}
    anim_bones: set[str] = set()
    for clip in anim_data["animations"].values():
        anim_bones.update(clip.get("bones", {}).keys())
    assert anim_bones.issubset(expected_bones)
    assert len(catalog) == 26, f"Expected 26 Attack Beyblades, got {len(catalog)}"

    for gname, rows in EMBLEM_GLYPHS.items():
        assert len(rows) == 16 and all(len(r) == 16 for r in rows), f"Bad glyph grid: {gname}"

    for entry in catalog:
        mid = entry["id"]
        for p in (
            ART_BB / mid / f"{mid}.bbmodel",
            ART_TEX / f"{mid}.png",
            STAGING / "geo" / f"{mid}.geo.json",
            STAGING / "textures" / "entity" / f"{mid}.png",
            MOD_ASSETS / "geo" / f"{mid}.geo.json",
            MOD_ASSETS / "textures" / "entity" / f"{mid}.png",
            MOD_ASSETS / "textures" / "item" / f"{mid}.png",
            MOD_ASSETS / "models" / "item" / f"{mid}.json",
        ):
            assert p.is_file() and p.stat().st_size > 0, f"Missing: {p}"

        geo = json.loads((MOD_ASSETS / "geo" / f"{mid}.geo.json").read_text(encoding="utf-8"))
        assert geo["format_version"] == "1.12.0"
        g_bones = geo["minecraft:geometry"][0]["bones"]
        assert {b["name"] for b in g_bones} == expected_bones
        for b in g_bones:
            assert b["pivot"][0] == 0 and b["pivot"][2] == 0
            for c in b.get("cubes", []):
                assert all(s > 0 for s in c["size"])


def main() -> None:
    for d in (
        ART_TEX,
        STAGING / "geo",
        STAGING / "animations",
        STAGING / "textures" / "entity",
        MOD_ASSETS / "geo",
        MOD_ASSETS / "animations",
        MOD_ASSETS / "textures" / "entity",
        MOD_ASSETS / "textures" / "item",
        MOD_ASSETS / "models" / "item",
        MOD_ASSETS / "lang",
    ):
        d.mkdir(parents=True, exist_ok=True)

    catalog: list[dict[str, Any]] = []
    lang: dict[str, str] = {
        "itemGroup.beybladeburst.attack_types": "Beyblade Burst — Attack Types",
        "entity.beybladeburst.beyblade": "Beyblade",
        "item.beybladeburst.burst_launcher": "Burst Launcher",
        "tooltip.beybladeburst.launcher": "Hold with a Beyblade in your offhand for a Power Launch!",
    }

    for spec in ALL_ATTACK_ROSTER:
        mid = spec["id"]
        png_bytes = build_texture(spec)
        icon_bytes = build_item_icon(spec)
        layer_cubes, emblem_cubes = build_layer_cubes(spec)
        bones = {
            "performance_tip": build_driver_cubes(spec["driver"]),
            "weight_disc": build_disc_cubes(spec["disc"], spec.get("frame")),
            "top_layer": layer_cubes,
            "center_emblem": emblem_cubes,
        }

        bb_dir = ART_BB / mid
        bb_dir.mkdir(parents=True, exist_ok=True)
        bb_json = json.dumps(make_bbmodel(spec, png_bytes, bones), indent=2)
        geo_json = json.dumps(make_geo_json(spec, bones), indent=2)
        item_model = json.dumps(
            {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD_ID}:item/{mid}"}},
            indent=2,
        )

        (bb_dir / f"{mid}.bbmodel").write_text(bb_json, encoding="utf-8")
        (ART_TEX / f"{mid}.png").write_bytes(png_bytes)
        (STAGING / "textures" / "entity" / f"{mid}.png").write_bytes(png_bytes)
        (STAGING / "geo" / f"{mid}.geo.json").write_text(geo_json, encoding="utf-8")

        # Sync directly into NeoForge 1.21.1 mod runtime resources
        (MOD_ASSETS / "textures" / "entity" / f"{mid}.png").write_bytes(png_bytes)
        (MOD_ASSETS / "textures" / "item" / f"{mid}.png").write_bytes(icon_bytes)
        (MOD_ASSETS / "geo" / f"{mid}.geo.json").write_text(geo_json, encoding="utf-8")
        (MOD_ASSETS / "models" / "item" / f"{mid}.json").write_text(item_model, encoding="utf-8")

        lang[f"item.{MOD_ID}.{mid}"] = spec["display_name"]
        catalog.append(
            {
                "id": mid,
                "display_name": spec["display_name"],
                "hasbro_name": spec["hasbro_name"],
                "blader": spec["blader"],
                "series": spec["series"],
                "system": spec["system"],
                "type": "attack",
                "spin": spec["spin"],
                "parts": {
                    "layer": spec["layer"],
                    "disc": spec["disc"],
                    "frame": spec.get("frame"),
                    "driver": spec["driver"],
                },
                "stats": spec["stats"],
                "cube_count": sum(len(v) for v in bones.values()),
            }
        )

    # Burst Launcher item icon & model
    (MOD_ASSETS / "textures" / "item" / "burst_launcher.png").write_bytes(build_launcher_icon())
    (MOD_ASSETS / "models" / "item" / "burst_launcher.json").write_text(
        json.dumps({"parent": "minecraft:item/handheld", "textures": {"layer0": f"{MOD_ID}:item/burst_launcher"}}, indent=2),
        encoding="utf-8",
    )

    anim_data = make_shared_animations()
    anim_json = json.dumps(anim_data, indent=2)
    (STAGING / "animations" / "beyblade_attack.animation.json").write_text(anim_json, encoding="utf-8")
    (MOD_ASSETS / "animations" / "beyblade_attack.animation.json").write_text(anim_json, encoding="utf-8")
    (MOD_ASSETS / "lang" / "en_us.json").write_text(json.dumps(lang, indent=2), encoding="utf-8")

    cat_json = json.dumps({"mod_id": MOD_ID, "count": len(catalog), "beyblades": catalog}, indent=2)
    (STAGING / "attack_catalog.json").write_text(cat_json, encoding="utf-8")

    validate_outputs(catalog, anim_data)
    print(f"Generated and validated all {len(catalog)} Attack-type Beyblades (Burst + Evolution + Turbo) + mod assets!")


if __name__ == "__main__":
    main()
