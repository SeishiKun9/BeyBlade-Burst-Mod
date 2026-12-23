"""Generate all 26 anime-accurate Beyblade Burst Attack-type models + WBBA Standard Beystadium.

Produces Minecraft-native voxel Blockbench .bbmodel sources, 64x64 Jappa-style textures,
16x16 hotbar item icons, GeckoLib 4 .geo.json entity models, Minecraft 1.21.1 block/item models
for the 3x3 WBBA Beystadium, shared animations, and catalog JSON.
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

from defense_roster import (
    ALL_DEFENSE_ROSTER,
    DEFENSE_EMBLEM_GLYPHS,
)
from stamina_roster import (
    ALL_STAMINA_ROSTER,
    STAMINA_EMBLEM_GLYPHS,
)
from balance_roster import (
    ALL_BALANCE_ROSTER,
    BALANCE_EMBLEM_GLYPHS,
)
from remodel_attack_layers import build_anime_attack_layer_cubes
from remodel_defense_layers import build_anime_defense_layer_cubes
from remodel_stamina_layers import build_anime_stamina_layer_cubes
from remodel_balance_layers import build_anime_balance_layer_cubes
from remodel_parts import build_anime_disc_cubes, build_anime_driver_cubes

ROOT = Path(__file__).resolve().parents[2]
ART_BB = ROOT / "art" / "blockbench"
ART_TEX = ROOT / "art" / "textures"
STAGING = ROOT / "art" / "staging"
MOD_ASSETS = ROOT / "src" / "main" / "resources" / "assets" / "beybladeburst"
MOD_ID = "beybladeburst"
TEX_SIZE = 128

ATLAS = {
    "layer_primary": (0, 0, 32, 32),
    "layer_accent": (32, 0, 32, 32),
    "layer_edge": (64, 0, 32, 32),
    "emblem": (96, 0, 32, 32),
    "disc_metal": (0, 32, 32, 32),
    "driver_body": (32, 32, 32, 32),
    "driver_tip": (64, 32, 32, 32),
    "inner_core": (96, 32, 32, 32),
    "disc_frame": (0, 64, 32, 32),
    "layer_metal": (32, 64, 32, 32),
    "eye_gem": (64, 64, 32, 32),
    "sticker_stripe": (96, 64, 32, 32),
    "chain_metal": (0, 96, 32, 32),
    "roller_neon": (32, 96, 32, 32),
}

# Stadium 64x64 texture atlas tiles
STADIUM_ATLAS = {
    "bowl_white": (0, 0, 16, 16),
    "ridge_stripe": (16, 0, 16, 16),
    "center_mark": (32, 0, 16, 16),
    "outer_blue": (48, 0, 16, 16),
    "pocket_dark": (0, 16, 16, 16),
    "shroud_glass": (16, 16, 16, 16),
    "accent_red": (32, 16, 16, 16),
    "pillar_navy": (48, 16, 16, 16),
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
    tile_sz: int = 16,
) -> None:
    hi = hue_shift_shade(base, 1.28, hue_delta=0.020, sat_mult=0.80)
    mid_hi = hue_shift_shade(base, 1.12, hue_delta=0.010, sat_mult=0.92)
    mid_lo = hue_shift_shade(base, 0.84, hue_delta=-0.016, sat_mult=1.08)
    dark = hue_shift_shade(base, 0.62, hue_delta=-0.028, sat_mult=1.16)
    rim = hue_shift_shade(base, 0.44, hue_delta=-0.036, sat_mult=1.20)
    ac_hi = hue_shift_shade(accent, 1.18, 0.015, 0.88) if accent else hi
    ac_lo = hue_shift_shade(accent, 0.78, -0.02, 1.1) if accent else mid_lo

    for y in range(tile_sz):
        for x in range(tile_sz):
            h = pixel_hash(x, y, seed)
            if x == 0 or y == 0:
                c = hi if (x + y) % 3 != 0 else mid_hi
            elif x == tile_sz - 1 or y == tile_sz - 1:
                c = rim if (x + y) % 2 == 0 else dark
            elif x == 1 or y == 1:
                c = mid_hi if h > 70 else base
            elif x == tile_sz - 2 or y == tile_sz - 2:
                c = dark if h > 90 else mid_lo
            elif style == "metal":
                # Crisp anime brushed forged-steel sheen with diagonal specular bands + rivet corners
                diag = (x + y) % 12
                if x in (3, tile_sz - 4) and y in (3, tile_sz - 4):
                    c = rim
                elif diag in (0, 1, 2):
                    c = hi if h > 40 else mid_hi
                elif diag in (3, 4):
                    c = mid_hi
                elif diag in (8, 9):
                    c = mid_lo
                elif diag == 10 and h < 120:
                    c = dark
                else:
                    c = base
            elif style == "rubber":
                # High-grip micro-tread rubber pattern
                if (x % 3 == 0 and y % 3 == 0) or (x % 3 == 1 and y % 3 == 2):
                    c = dark
                elif (x + y) % 3 == 0:
                    c = mid_hi if h > 110 else base
                else:
                    c = mid_lo
            elif style == "edge":
                # Razor-sharp anime blade edge highlight with center ridge glint
                if abs(x - y) <= 2:
                    c = hi if h > 50 else mid_hi
                elif abs(x - y) in (3, 4):
                    c = mid_hi
                elif h < 45:
                    c = mid_lo
                else:
                    c = base
            elif style == "gem":
                cx = (tile_sz - 1) / 2.0
                d = math.hypot(x - cx, y - cx)
                if d < tile_sz * 0.16:
                    c = (255, 255, 255, 255)
                elif d < tile_sz * 0.30:
                    c = hi
                elif d < tile_sz * 0.44:
                    c = base
                else:
                    c = dark
            elif style == "stripe":
                # Bold Takara Tomy diagonal racing/flame sticker decal!
                band = (x + y) % 10
                if band in (0, 1, 2):
                    c = ac_hi if band == 1 else (accent or hi)
                elif band in (3, 9):
                    c = rim
                elif band in (5, 6):
                    c = mid_hi
                else:
                    c = base
            elif style == "chain":
                # Interlocking engraved chain-link / armor-scale metallic relief!
                lx, ly = x % 8, y % 8
                if (lx in (0, 7) or ly in (0, 7)) and (lx + ly) % 2 == 0:
                    c = rim
                elif lx in (2, 3) and ly in (2, 3):
                    c = ac_hi if accent else hi
                elif lx in (5, 6) and ly in (5, 6):
                    c = dark
                else:
                    c = mid_hi if (x + y) % 4 == 0 else base
            elif style == "roller":
                # Luminous glowing neon roller wheel / crystal vortex rib texture!
                if x % 4 == 0:
                    c = hi
                elif x % 4 == 3:
                    c = dark
                elif y in (4, tile_sz - 5):
                    c = ac_hi if accent else hi
                else:
                    c = mid_hi if (y % 6 < 3) else base
            else:
                # Molded translucent anime polycarbonate with crisp inner panel bevels & light glint!
                panel_line = (x in (6, tile_sz - 7) and 4 <= y <= tile_sz - 5) or (y in (6, tile_sz - 7) and 4 <= x <= tile_sz - 5)
                if panel_line:
                    c = ac_lo if accent else dark
                elif accent and (x in (7, tile_sz - 8) and 5 <= y <= tile_sz - 6):
                    c = ac_hi
                elif (x + y) in (10, 11, 20) and h > 80:
                    c = mid_hi
                elif h < 34:
                    c = mid_lo
                elif h > 224:
                    c = hi
                else:
                    c = base
            grid[oy + y][ox + x] = c


# 16x16 anime-accurate avatar emblem glyphs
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
    "amaterios": [
        ".......HH.......",
        "..E....EE....E..",
        "...EE.EHH.EE....",
        "....EAPPPPAE....",
        "..EEAPHHHHPAEE..",
        ".EHHAPHAAHPAHHE.",
        ".EHHAPHHHHPAHHE.",
        "..EEAPHHHHPAEE..",
        "....EAPPPPAE....",
        "...EE.EHH.EE....",
        "..E....EE....E..",
        ".....AAHHAA.....",
        "....AA.EE.AA....",
        ".......HH.......",
        "................",
        "................",
    ],
    "fenrir": [
        "................",
        "..EE........EE..",
        ".EHHHE....EHHHE.",
        ".EHHPPAAAAHPPHE.",
        "..EPPPPPPPPPPE..",
        "..EPPHPPPPHPPE..",
        "..EPPPPPPPPPPE..",
        "...EPPAHHAPPE...",
        "...E.PAHHAP.E...",
        "....E.AAAA.E....",
        "....EH.EE.HE....",
        ".....EHHHHH.....",
        "......EEEE......",
        "................",
        "................",
        "................",
    ],
    "eclipse": [
        ".......HH.......",
        "..E..EEHHHEE....",
        "...EEHHAAHHEE...",
        "....EHH..AAHHE..",
        "..EEAHH...AAHHE.",
        ".EHHAHH....AAH..",
        ".EHHAHH..HH.AA..",
        "..EEAHH..HH.AA..",
        "....EHH...AAHE..",
        "...EEHHAAHHEE...",
        "..E..EEHHHEE....",
        ".......HH.......",
        "................",
        "................",
        "................",
        "................",
    ],
    "dragoon": [
        "................",
        ".EE..........EE.",
        ".EHH..EEEE..HHE.",
        "..EHHHEHHHEHHHE.",
        "...EAPPPPPPAE...",
        "..AAPPHPPPHPAA..",
        "..APPPPPPPPPPA..",
        "...APPAHHAPPA...",
        "....APAAAAAPA...",
        "...EE.EHHE.EE...",
        "..EHH..EE..HHE..",
        ".......HH.......",
        "................",
        "................",
        "................",
        "................",
    ],
    "ogre": [
        "................",
        "..EE........EE..",
        ".EHH........HHE.",
        ".EHH..AAAA..HHE.",
        "..EEAPPPPPPAEE..",
        "..AAPPHPPPHPAA..",
        "..APPPPPPPPPPA..",
        "..APPAHHHHAPPA..",
        "...APAAAAAAAPA..",
        "...E.EHHHHE.E...",
        ".....EEEEEE.....",
        "......AAAA......",
        "................",
        "................",
        "................",
        "................",
    ],
    "tyros": [
        "................",
        "....EEEEEEEE....",
        "..EEHHHHHHHHHE..",
        ".EHHAPPPPPPAHHE.",
        ".EHAPPHPPPHPAHE.",
        "..EAPPPPPPPPAE..",
        "..EAPPAHHAPPAE..",
        "...EAPAAAAAPE...",
        "...EEHHEEHHEE...",
        "....EHH..HHE....",
        ".....EE..EE.....",
        "................",
        "................",
        "................",
        "................",
        "................",
    ],
}
EMBLEM_GLYPHS.update(DEFENSE_EMBLEM_GLYPHS)
EMBLEM_GLYPHS.update(STAMINA_EMBLEM_GLYPHS)
EMBLEM_GLYPHS.update(BALANCE_EMBLEM_GLYPHS)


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
    lm_col = hex_rgba(pal.get("layer_metal", "#D6E0EC"))
    eye_col = hex_rgba(pal.get("eye", "#E6283C"))
    seed_base = sum(ord(ch) for ch in spec["id"])

    grid = [[(0, 0, 0, 0) for _ in range(TEX_SIZE)] for _ in range(TEX_SIZE)]
    rubber_drivers = {"accel", "xtreme", "variable", "impact", "hunter", "ultimate_reboot", "jolt", "evolution", "friction", "quest"}

    fill_mc_tile(grid, 0, 0, p_col, seed_base + 1, style="shell", accent=a_col, tile_sz=32)
    fill_mc_tile(grid, 32, 0, a_col, seed_base + 2, style="shell", accent=hi_col, tile_sz=32)
    fill_mc_tile(grid, 64, 0, e_col, seed_base + 3, style="metal" if spec.get("metal_edge") else "edge", tile_sz=32)
    fill_mc_tile(grid, 0, 32, m_col, seed_base + 4, style="metal", tile_sz=32)
    fill_mc_tile(grid, 32, 32, db_col, seed_base + 5, style="shell", accent=e_col, tile_sz=32)
    fill_mc_tile(grid, 64, 32, dt_col, seed_base + 6, style="rubber" if spec["driver"] in rubber_drivers else "shell", tile_sz=32)
    fill_mc_tile(grid, 96, 32, ic_col, seed_base + 7, style="shell", accent=e_col, tile_sz=32)
    fill_mc_tile(grid, 0, 64, fr_col, seed_base + 8, style="edge", accent=hi_col, tile_sz=32)
    fill_mc_tile(grid, 32, 64, lm_col, seed_base + 9, style="metal", tile_sz=32)
    fill_mc_tile(grid, 64, 64, eye_col, seed_base + 10, style="gem", tile_sz=32)
    fill_mc_tile(grid, 96, 64, a_col, seed_base + 11, style="stripe", accent=e_col, tile_sz=32)
    fill_mc_tile(grid, 0, 96, e_col, seed_base + 12, style="chain", accent=hi_col, tile_sz=32)
    fill_mc_tile(grid, 32, 96, a_col, seed_base + 13, style="roller", accent=hi_col, tile_sz=32)

    # Ultra-crisp 32x32 shaded anime Avatar Center Emblem with octagonal God-Chip / Cho-Z bezel!
    bg = hue_shift_shade(ic_col, 0.72, -0.02, 1.08)
    bg_alt = hue_shift_shade(ic_col, 0.56, -0.03, 1.14)
    border_hi = hue_shift_shade(lm_col if spec["system"] == "cho_z" else e_col, 1.24, 0.01, 0.88)
    border_lo = hue_shift_shade(e_col, 0.58, -0.03, 1.12)
    glyph = EMBLEM_GLYPHS[spec["emblem"]]
    cmap = {
        "P": p_col,
        "A": a_col,
        "E": e_col,
        "H": hi_col,
    }
    cmap_hi = {k: hue_shift_shade(v, 1.18, 0.015, 0.90) for k, v in cmap.items()}
    cmap_lo = {k: hue_shift_shade(v, 0.78, -0.02, 1.10) for k, v in cmap.items()}

    for y in range(32):
        gy = y // 2
        row = glyph[gy]
        for x in range(32):
            gx = x // 2
            d = math.hypot(x - 15.5, y - 15.5)
            if x <= 1 or y <= 1:
                grid[y][96 + x] = border_hi
            elif x >= 30 or y >= 30:
                grid[y][96 + x] = border_lo
            elif 13.8 <= d <= 15.2:
                grid[y][96 + x] = border_hi if (x + y) < 31 else border_lo
            else:
                ch = row[gx]
                if ch == ".":
                    # Radial anime emblem backdrop glow
                    grid[y][96 + x] = hue_shift_shade(bg, 1.12) if d < 9.5 else (bg if (x + y) % 2 == 0 else bg_alt)
                else:
                    # 2x2 sub-pixel bevel shading for crisp anime crest depth!
                    sub = (x & 1) + (y & 1)
                    grid[y][96 + x] = cmap_hi[ch] if sub == 0 else (cmap_lo[ch] if sub == 2 else cmap[ch])

    return encode_png(TEX_SIZE, TEX_SIZE, grid)


def build_item_icon(spec: dict[str, Any]) -> bytes:
    pal = spec["palette"]
    p = hex_rgba(pal["primary"])
    a = hex_rgba(pal["accent"])
    e = hex_rgba(pal["edge"])
    lm = hex_rgba(pal.get("layer_metal", pal["metal"]))
    c = hex_rgba(pal["core"])
    hi = hex_rgba(pal["highlight"])
    rim = hue_shift_shade(c, 0.45, -0.04, 1.2)
    grid = [[(0, 0, 0, 0) for _ in range(16)] for _ in range(16)]

    is_sword = "xcalibur" in spec["id"]
    is_three = spec["emblem"] == "valkyrie"
    is_dragon = spec["emblem"] == "longinus"

    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            r = math.hypot(dx, dy)
            ang = math.degrees(math.atan2(dy, dx)) % 360.0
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
                elif int(ang // 45) % 2 == 0:
                    grid[y][x] = p if r < 5.3 else a
                else:
                    grid[y][x] = a if r > 4.4 else p
    return encode_png(16, 16, grid)


def build_launcher_icon() -> bytes:
    body = hex_rgba("#2B6CE0")
    hi = hex_rgba("#62A8FF")
    dark = hex_rgba("#16357A")
    rip = hex_rgba("#F2B828")
    grip = hex_rgba("#2C303A")
    rim = hex_rgba("#111622")
    grid = [[(0, 0, 0, 0) for _ in range(16)] for _ in range(16)]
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
    for x in range(11, 15):
        grid[7][x] = rip
        grid[6][x] = rim
        grid[8][x] = rim
    for y in (5, 9):
        for x in (13, 14, 15):
            grid[y][x] = rip
    for y in range(10, 15):
        for x in range(4, 8):
            grid[y][x] = rim if x in (4, 7) or y == 14 else grip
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


def face_uv_rect(tile_key: str, face_w: float, face_h: float, full_tile: bool = False, atlas: dict[str, tuple[int, int, int, int]] = ATLAS) -> list[int]:
    u0, v0, tw, th = atlas[tile_key]
    if full_tile:
        return [u0, v0, u0 + tw, v0 + th]
    scale = 4.0 if tw >= 32 else 2.0
    pw = max(4 if tw >= 32 else 2, min(tw, int(round(face_w * scale))))
    ph = max(4 if th >= 32 else 2, min(th, int(round(face_h * scale))))
    du = (tw - pw) // 2
    dv = (th - ph) // 2
    return [u0 + du, v0 + dv, u0 + du + pw, v0 + dv + ph]


def build_driver_cubes(driver: str) -> list[dict[str, Any]]:
    cubes: list[dict[str, Any]] = [
        cube("driver_collar", (-1.65, 1.28, -1.65), (1.65, 2.15, 1.65), "driver_body", origin=(0, 1.0, 0)),
        cube("driver_collar_diag", (-1.65, 1.32, -1.65), (1.65, 2.11, 1.65), "driver_body", rot=(0, 45, 0), origin=(0, 1.0, 0)),
        cube("driver_shaft", (-0.95, 0.68, -0.95), (0.95, 1.38, 0.95), "driver_body", origin=(0, 1.0, 0)),
    ]
    if driver == "accel":
        cubes.append(cube("tip_accel_a", (-0.9, 0.0, -0.9), (0.9, 0.72, 0.9), "driver_tip", origin=(0, 0.4, 0)))
        cubes.append(cube("tip_accel_b", (-0.9, 0.04, -0.9), (0.9, 0.68, 0.9), "driver_tip", rot=(0, 45, 0), origin=(0, 0.4, 0)))
    elif driver == "blow":
        cubes.append(cube("tip_blow_core", (-0.8, 0.0, -0.8), (0.8, 0.72, 0.8), "driver_tip", origin=(0, 0.4, 0)))
        for ang in (0, 60, 120):
            cubes.append(cube(f"tip_blow_fin_{ang}", (-1.4, 0.18, -0.32), (1.4, 0.85, 0.32), "driver_body", rot=(0, ang, 0), origin=(0, 0.5, 0)))
    elif driver == "quake":
        cubes.append(cube("tip_quake_offset", (-0.3, 0.0, 0.18), (1.1, 0.82, 1.48), "driver_tip", rot=(0, 15, 0), origin=(0.4, 0.4, 0.8)))
        cubes.append(cube("tip_quake_guard", (-1.35, 0.55, -1.35), (1.35, 1.02, 1.35), "driver_body", rot=(0, 45, 0), origin=(0, 0.8, 0)))
    elif driver in ("xtreme", "jolt"):
        cubes.append(cube("tip_rubber_base", (-1.25, 0.0, -1.25), (1.25, 0.72, 1.25), "driver_tip", origin=(0, 0.4, 0)))
        cubes.append(cube("tip_rubber_star", (-1.3, 0.02, -1.3), (1.3, 0.68, 1.3), "driver_tip", rot=(0, 45, 0), origin=(0, 0.4, 0)))
        cubes.append(cube("tip_rubber_skirt", (-1.6, 0.68, -1.6), (1.6, 1.12, 1.6), "driver_body", origin=(0, 0.9, 0)))
    elif driver in ("variable", "evolution"):
        cubes.append(cube("tip_var_base", (-1.25, 0.18, -1.25), (1.25, 0.82, 1.25), "driver_tip", origin=(0, 0.5, 0)))
        for i, (sx, sz) in enumerate(((-0.82, -0.82), (0.82, -0.82), (-0.82, 0.82), (0.82, 0.82))):
            cubes.append(cube(f"tip_var_spike_{i}", (sx - 0.28, 0.0, sz - 0.28), (sx + 0.28, 0.36, sz + 0.28), "driver_tip", origin=(0, 0.2, 0)))
    elif driver == "jaggy":
        cubes.append(cube("tip_jaggy_core", (-0.88, 0.0, -0.88), (0.88, 0.72, 0.88), "driver_tip", origin=(0, 0.4, 0)))
        for ang in (0, 45, 90, 135):
            cubes.append(cube(f"tip_jaggy_tooth_{ang}", (-1.3, 0.05, -0.26), (1.3, 0.62, 0.26), "driver_tip", rot=(0, ang, 0), origin=(0, 0.35, 0)))
    elif driver in ("impact", "iron"):
        mat_tip = "disc_metal" if driver == "iron" else "driver_tip"
        cubes.append(cube("tip_imp_outer", (-1.35, 0.08, -1.35), (1.35, 0.78, 1.35), "driver_body", rot=(0, 45, 0), origin=(0, 0.4, 0)))
        cubes.append(cube("tip_imp_core", (-1.0, 0.0, -1.0), (1.0, 0.7, 1.0), mat_tip, origin=(0, 0.35, 0)))
    elif driver in ("hold", "volcanic"):
        cubes.append(cube("tip_wide_core", (-0.88, 0.0, -0.88), (0.88, 0.72, 0.88), "driver_tip", origin=(0, 0.4, 0)))
        cubes.append(cube("tip_wide_ring_a", (-1.85, 0.08, -1.85), (1.85, 0.62, 1.85), "driver_body", origin=(0, 0.4, 0)))
        cubes.append(cube("tip_wide_ring_b", (-1.85, 0.10, -1.85), (1.85, 0.60, 1.85), "driver_body", rot=(0, 45, 0), origin=(0, 0.4, 0)))
    elif driver == "spiral":
        cubes.append(cube("tip_spiral_core", (-0.95, 0.0, -0.95), (0.95, 0.72, 0.95), "driver_tip", origin=(0, 0.4, 0)))
        for ang in (0, 60, 120):
            cubes.append(cube(f"tip_spiral_blade_{ang}", (-1.35, 0.02, -0.3), (1.35, 0.6, 0.3), "driver_tip", rot=(0, ang, 0), origin=(0, 0.3, 0)))
    elif driver in ("reboot", "ultimate_reboot"):
        cubes.append(cube("tip_reboot_shroud_a", (-1.6, 0.32, -1.6), (1.6, 1.3, 1.6), "driver_body", origin=(0, 0.85, 0)))
        cubes.append(cube("tip_reboot_shroud_b", (-1.6, 0.35, -1.6), (1.6, 1.27, 1.6), "driver_body", rot=(0, 45, 0), origin=(0, 0.85, 0)))
        cubes.append(cube("tip_reboot_core", (-0.9, 0.0, -0.9), (0.9, 0.52, 0.9), "driver_tip", origin=(0, 0.3, 0)))
    elif driver == "hunter":
        cubes.append(cube("tip_hunter_thin", (-0.68, 0.0, -0.68), (0.68, 0.75, 0.68), "driver_tip", origin=(0, 0.4, 0)))
        cubes.append(cube("tip_hunter_ring", (-1.25, 0.58, -1.25), (1.25, 1.08, 1.25), "driver_body", rot=(0, 45, 0), origin=(0, 0.85, 0)))
    elif driver == "destroy":
        cubes.append(cube("tip_destroy_core", (-0.92, 0.0, -0.92), (0.92, 0.72, 0.92), "driver_tip", origin=(0, 0.4, 0)))
        cubes.append(cube("tip_destroy_guard_a", (-1.95, 0.24, -1.95), (1.95, 0.62, 1.95), "driver_body", origin=(0, 0.45, 0)))
        cubes.append(cube("tip_destroy_guard_b", (-1.95, 0.26, -1.95), (1.95, 0.60, 1.95), "driver_body", rot=(0, 45, 0), origin=(0, 0.45, 0)))
    elif driver == "sword":
        cubes.append(cube("tip_sword_base", (-1.15, 0.0, -1.15), (1.15, 0.7, 1.15), "driver_tip", origin=(0, 0.35, 0)))
        for ang in (0, 90):
            cubes.append(cube(f"tip_sword_fin_{ang}", (-1.55, 0.24, -0.32), (1.55, 0.92, 0.32), "driver_body", rot=(0, ang + 45, 0), origin=(0, 0.6, 0)))
    elif driver == "assault":
        cubes.append(cube("tip_assault_base", (-1.12, 0.0, -1.12), (1.12, 0.72, 1.12), "driver_tip", origin=(0, 0.35, 0)))
        cubes.append(cube("tip_assault_ring", (-1.45, 0.42, -1.45), (1.45, 0.88, 1.45), "driver_body", rot=(0, 45, 0), origin=(0, 0.65, 0)))
    else:
        return build_defense_driver_cubes(driver, cube)
    return cubes


def build_disc_cubes(disc: str, frame: str | None = None) -> list[dict[str, Any]]:
    cubes: list[dict[str, Any]] = [
        cube("disc_hub_a", (-2.45, 2.05, -2.45), (2.45, 3.05, 2.45), "disc_metal", origin=(0, 2.55, 0)),
        cube("disc_hub_b", (-2.45, 2.08, -2.45), (2.45, 3.02, 2.45), "disc_metal", rot=(0, 45, 0), origin=(0, 2.55, 0)),
    ]

    if disc == "integrated":
        for ang in (0, 90, 180, 270):
            cubes.append(cube(f"disc_int_dragon_{ang}", (-1.45, 1.96, 1.85), (1.75, 3.16, 4.5), "layer_metal", rot=(0, ang + 20, 0), origin=(0, 2.55, 0)))
    elif disc == "wing":
        for ang in (0, 180):
            cubes.append(cube(f"disc_wing_{ang}", (-1.6, 2.1, 2.0), (1.85, 3.02, 4.2), "disc_metal", rot=(0, ang, 0), origin=(0, 2.55, 0)))
    elif disc in ("oval", "2"):
        cubes.append(cube("disc_two_bar", (-1.95, 2.06, -4.25), (1.95, 3.05, 4.25), "disc_metal", origin=(0, 2.55, 0)))
    elif disc == "central":
        cubes.append(cube("disc_central_a", (-3.45, 2.1, -3.45), (3.45, 3.02, 3.45), "disc_metal", origin=(0, 2.55, 0)))
        cubes.append(cube("disc_central_b", (-3.45, 2.12, -3.45), (3.45, 3.0, 3.45), "disc_metal", rot=(0, 45, 0), origin=(0, 2.55, 0)))
    elif disc == "force":
        for ang in (0, 90, 180, 270):
            cubes.append(cube(f"disc_force_{ang}", (-1.1, 2.1, 2.05), (1.55, 3.02, 4.2), "disc_metal", rot=(0, ang + 15, 0), origin=(0, 2.55, 0)))
    elif disc in ("boost", "3"):
        for ang in (0, 120, 240):
            cubes.append(cube(f"disc_three_{ang}", (-1.25, 2.1, 1.85), (1.6, 3.04, 4.25), "disc_metal", rot=(0, ang, 0), origin=(0, 2.55, 0)))
    elif disc == "triple":
        for ang in (0, 120, 240):
            cubes.append(cube(f"disc_triple_{ang}", (-1.65, 2.06, 1.8), (1.65, 3.06, 4.15), "disc_metal", rot=(0, ang, 0), origin=(0, 2.55, 0)))
    elif disc in ("magnum", "1", "1dash"):
        cubes.append(cube("disc_one_head", (-2.15, 1.98, 1.75), (2.15, 3.12, 4.85), "disc_metal", origin=(0, 2.55, 0)))
        cubes.append(cube("disc_one_tail", (-1.65, 2.15, -3.5), (1.65, 2.98, -1.8), "disc_metal", origin=(0, 2.55, 0)))
    elif disc == "quarter":
        cubes.append(cube("disc_quarter_arc", (-3.0, 2.02, 1.6), (3.0, 3.12, 4.35), "disc_metal", rot=(0, 20, 0), origin=(0, 2.55, 0)))
        cubes.append(cube("disc_quarter_tail", (-1.4, 2.2, -3.5), (1.4, 2.95, -2.0), "disc_metal", origin=(0, 2.55, 0)))
    elif disc == "heavy":
        cubes.append(cube("disc_heavy_a", (-3.7, 1.96, -3.7), (3.7, 3.15, 3.7), "disc_metal", origin=(0, 2.55, 0)))
        cubes.append(cube("disc_heavy_b", (-3.7, 1.99, -3.7), (3.7, 3.12, 3.7), "disc_metal", rot=(0, 45, 0), origin=(0, 2.55, 0)))
    elif disc == "0":
        cubes.append(cube("disc_zero_a", (-3.95, 1.94, -3.95), (3.95, 3.18, 3.95), "disc_metal", origin=(0, 2.55, 0)))
        cubes.append(cube("disc_zero_b", (-3.95, 1.97, -3.95), (3.95, 3.15, 3.95), "disc_metal", rot=(0, 45, 0), origin=(0, 2.55, 0)))
        for ang in (0, 180):
            cubes.append(cube(f"disc_zero_lobe_{ang}", (-1.85, 1.96, 2.25), (1.85, 3.18, 4.55), "disc_metal", rot=(0, ang, 0), origin=(0, 2.55, 0)))
    elif disc == "aero":
        for ang in (0, 180):
            cubes.append(cube(f"disc_aero_{ang}", (-1.85, 2.08, 1.75), (2.05, 3.04, 4.35), "disc_metal", rot=(0, ang + 14, 0), origin=(0, 2.55, 0)))
    elif disc in ("nine", "6", "7"):
        n_blades = {"nine": 9, "6": 6, "7": 7}[disc]
        for i in range(n_blades):
            cubes.append(cube(f"disc_rad_{i}", (-0.7, 2.06, 2.2), (0.7, 3.06, 4.3), "disc_metal", rot=(0, i * (360.0 / n_blades), 0), origin=(0, 2.55, 0)))
    elif disc in ("12", "13"):
        for ang in (0, 180):
            cubes.append(cube(f"disc_razor_{ang}", (-2.0, 2.12, 1.85), (2.0, 2.98, 4.5), "disc_metal", rot=(0, ang + (12 if disc == "13" else 0), 0), origin=(0, 2.55, 0)))
    elif disc == "zenith":
        for i in range(5):
            cubes.append(cube(f"disc_zenith_arm_{i}", (-0.98, 2.04, 1.95), (0.98, 3.08, 4.4), "disc_metal", rot=(0, i * 72, 0), origin=(0, 2.55, 0)))
            cubes.append(cube(f"disc_zenith_rub_{i}", (-0.6, 2.12, 3.45), (0.6, 3.0, 4.65), "disc_frame", rot=(0, i * 72, 0), origin=(0, 2.55, 0)))
    else:
        return build_defense_disc_cubes(disc, frame, cube)

    if frame == "vortex":
        for ang in (0, 120, 240):
            cubes.append(cube(f"frame_vortex_{ang}", (-1.35, 2.16, 3.15), (2.05, 2.92, 4.85), "disc_frame", rot=(0, ang - 18, 0), origin=(0, 2.55, 0)))
    elif frame in ("hit", "under", "lift"):
        for ang in (0, 90, 180, 270):
            cubes.append(cube(f"frame_quad_{ang}", (-1.45, 2.14, 3.25), (1.45, 2.92, 4.75), "disc_frame", rot=(0, ang + 20, 0), origin=(0, 2.55, 0)))
    elif frame == "meteor":
        for ang in (0, 72, 144, 216, 288):
            cubes.append(cube(f"frame_meteor_{ang}", (-1.05, 2.16, 3.3), (1.3, 2.92, 4.85), "disc_frame", rot=(0, ang + 15, 0), origin=(0, 2.55, 0)))
    elif frame == "glaive":
        for ang in (0, 180):
            cubes.append(cube(f"frame_glv_{ang}", (-2.2, 2.16, 3.15), (2.2, 2.94, 4.85), "disc_frame", rot=(0, ang, 0), origin=(0, 2.55, 0)))
    elif frame == "bump":
        for i in range(6):
            cubes.append(cube(f"frame_bmp_{i}", (-1.15, 2.12, 3.25), (1.15, 2.98, 4.82), "disc_frame", rot=(0, i * 60, 0), origin=(0, 2.55, 0)))
    elif frame == "star":
        for i in range(5):
            cubes.append(cube(f"frame_str_{i}", (-1.05, 2.14, 3.15), (1.05, 2.96, 4.88), "disc_frame", rot=(0, i * 72 + 12, 0), origin=(0, 2.55, 0)))

    return cubes


def add_stepped_valkyrie_wing(
    layer: list[dict[str, Any]],
    prefix: str,
    ang: float,
    y0: float,
    y1: float,
    main_tile: str,
    tip_tile: str,
    stripe_tile: str,
    outer_reach: float = 6.0,
    awakening_tile: str | None = None,
) -> None:
    """Sculpt a true 3D pitched anime Valkyrie wing with sloped upper-attack ramp, negative space & razor tip."""
    # Inner wing root bridge connecting cleanly to compact core (leaves open air gap between the 3 wings!)
    layer.append(cube(f"{prefix}_root_{ang}", (-1.05, y0, 1.85), (1.15, y1 - 0.12, 3.65), main_tile, rot=(0, ang, 0), origin=(0, 4.0, 0)))
    # Upward-sloped 3D aerodynamic main wing blade (pitched -12 deg for authentic upper-attack depth!)
    layer.append(cube(f"{prefix}_blade_{ang}", (-0.35, y0 + 0.05, 3.05), (1.85, y1 + 0.06, outer_reach - 0.75), main_tile, rot=(-12, ang - 16, 4), origin=(0, 4.1, 0)))
    # Sharp outer swept smash tip jutting cleanly past the rim
    layer.append(cube(f"{prefix}_tip_{ang}", (0.95, y0 + 0.18, outer_reach - 1.55), (2.35, y1 + 0.12, outer_reach + 0.15), tip_tile, rot=(-8, ang - 28, 6), origin=(0, 4.2, 0)))
    # Raised 3D leading V-crest rib catching top light!
    layer.append(cube(f"{prefix}_rib_{ang}", (-0.36, y1 - 0.10, 2.05), (0.42, y1 + 0.32, outer_reach - 1.45), stripe_tile, rot=(-10, ang - 8, 0), origin=(0, 4.3, 0)))
    # Optional Cho-Z Awakening deployed golden burst-stopper wing flaring out with 3D lift!
    if awakening_tile:
        layer.append(cube(f"{prefix}_awake_{ang}", (1.65, y0 + 0.24, 4.05), (3.35, y1 + 0.20, outer_reach + 0.75), awakening_tile, rot=(-14, ang - 36, 8), origin=(0, 4.3, 0)))


def add_stepped_sword(
    layer: list[dict[str, Any]],
    prefix: str,
    y0: float,
    y1: float,
    blade_tile: str,
    guard_tile: str,
    fuller_tile: str,
    reach: float,
    width: float,
) -> None:
    """Sculpt a true 3D beveled diamond-cross-section anime Xcalibur greatsword with fuller & winged guard."""
    hw = width / 2.0
    ym = 0.5 * (y0 + y1)
    # Lower wide beveled blade edges (thinner outer edge for real diamond sword cross-section!)
    layer.append(cube(f"{prefix}_edge_base", (-hw, y0 + 0.18, 2.05), (hw, y1 - 0.18, reach - 1.55), blade_tile, origin=(0, 4.2, 0)))
    # Raised central forged spine ridge (gives unmistakable 3D sword depth!)
    layer.append(cube(f"{prefix}_spine", (-hw * 0.55, y0, 2.05), (hw * 0.55, y1 + 0.18, reach - 1.75), blade_tile, origin=(0, 4.2, 0)))
    # Stepped bevel mid-point
    layer.append(cube(f"{prefix}_step", (-hw * 0.68, y0 + 0.14, reach - 1.75), (hw * 0.68, y1 - 0.04, reach - 0.7), blade_tile, origin=(0, 4.2, 0)))
    # Sharp needle greatsword tip!
    layer.append(cube(f"{prefix}_point", (-hw * 0.34, ym - 0.28, reach - 0.85), (hw * 0.34, ym + 0.32, reach), blade_tile, origin=(0, 4.2, 0)))
    # Recessed crimson/gold center fuller stripe along the top spine
    layer.append(cube(f"{prefix}_fuller", (-0.28, y1 + 0.06, 2.15), (0.28, y1 + 0.28, reach - 2.0), fuller_tile, origin=(0, 4.2, 0)))
    # Heavy rear pommel counterweight
    layer.append(cube(f"{prefix}_pommel", (-hw * 0.78, y0 + 0.08, -4.85), (hw * 0.78, y1 + 0.06, -2.05), blade_tile, origin=(0, 4.2, 0)))
    # Angled 3D winged ornate crossguard!
    layer.append(cube(f"{prefix}_guard_l", (-4.75, y0 + 0.14, -0.78), (-2.0, y1 + 0.18, 0.82), guard_tile, rot=(0, 10, -8), origin=(-2.0, 4.2, 0)))
    layer.append(cube(f"{prefix}_guard_r", (2.0, y0 + 0.14, -0.78), (4.75, y1 + 0.18, 0.82), guard_tile, rot=(0, -10, 8), origin=(2.0, 4.2, 0)))


def add_stepped_dragon_head(
    layer: list[dict[str, Any]],
    prefix: str,
    ang: float,
    y0: float,
    y1: float,
    head_tile: str,
    mane_tile: str,
    eye_tile: str = "eye_gem",
) -> None:
    """Sculpt a true 3D counter-clockwise Longinus metal dragon head with angled jaw, swept horns & crimson eye."""
    # Armored dragon neck + lower jaw sweeping counter-clockwise (+angle offset for LEFT-SPIN!)
    layer.append(cube(f"{prefix}_jaw_{ang}", (-1.95, y0, 2.05), (0.85, y1 - 0.18, 4.55), head_tile, rot=(0, ang + 14, 0), origin=(0, 4.3, 0)))
    # Raised, upward-pitched 3D dragon snout & brow!
    layer.append(cube(f"{prefix}_snout_{ang}", (-3.15, y0 + 0.16, 3.45), (-0.75, y1 + 0.16, 5.95), head_tile, rot=(-12, ang + 28, -5), origin=(0, 4.3, 0)))
    # Sharp upturned dragon upper fang tip!
    layer.append(cube(f"{prefix}_fang_{ang}", (-3.75, y0 + 0.24, 4.85), (-2.05, y1 + 0.04, 6.55), head_tile, rot=(-16, ang + 38, -6), origin=(0, 4.3, 0)))
    # Twin swept 3D metallic dragon horns arching backward over the head!
    layer.append(cube(f"{prefix}_horn_{ang}", (-1.45, y1 - 0.04, 2.35), (-0.45, y1 + 0.36, 4.25), head_tile, rot=(14, ang + 10, 0), origin=(0, 4.5, 0)))
    # Glowing crimson dragon eye jewel inlaid on top of the brow!
    layer.append(cube(f"{prefix}_eye_{ang}", (-2.15, y1 + 0.04, 3.65), (-1.25, y1 + 0.30, 4.55), eye_tile, rot=(-10, ang + 24, 0), origin=(0, 4.4, 0)))
    # Swept translucent icy-cyan / blood-crimson dragon mane wing trailing behind
    layer.append(cube(f"{prefix}_mane_{ang}", (0.75, y0 - 0.05, 2.55), (2.75, y1 - 0.06, 5.35), mane_tile, rot=(-8, ang - 18, 5), origin=(0, 4.3, 0)))


def add_stepped_scythe(
    layer: list[dict[str, Any]],
    prefix: str,
    ang: float,
    y0: float,
    y1: float,
    body_tile: str,
    curve_tile: str,
    razor_tile: str,
) -> None:
    """Sculpt a hollow-crescent 3D anime Deathscyther reaper blade with pitched razor hook."""
    # Narrow inner stalk leaving open crescent cutout space!
    layer.append(cube(f"{prefix}_stalk_{ang}", (-1.95, y0, 1.95), (1.35, y1 - 0.10, 4.25), body_tile, rot=(0, ang, 0), origin=(0, 4.2, 0)))
    # Pitched curved outer scythe blade arc
    layer.append(cube(f"{prefix}_arc_{ang}", (0.65, y0 + 0.08, 2.95), (2.95, y1 + 0.06, 5.55), curve_tile, rot=(-10, ang - 22, 4), origin=(0, 4.2, 0)))
    # Razor neon outer scythe cutting edge
    layer.append(cube(f"{prefix}_hook_{ang}", (2.15, y0 + 0.16, 4.15), (3.95, y1 + 0.12, 6.25), razor_tile, rot=(-12, ang - 36, 6), origin=(0, 4.2, 0)))
    layer.append(cube(f"{prefix}_point_{ang}", (3.15, y0 + 0.22, 5.05), (4.35, y1 + 0.02, 6.15), razor_tile, rot=(-8, ang - 48, 4), origin=(0, 4.2, 0)))


def build_layer_cubes(spec: dict[str, Any]) -> tuple[list[dict[str, Any]], list[dict[str, Any]]]:
    """Build sleeker, deeply sculpted 3D anime-accurate Energy Layers + flush Avatar Center Emblems."""
    key = spec["id"]
    sys_kind = spec["system"]
    thick = sys_kind in ("dual_layer", "god_layer", "cho_z")
    y_bot = 3.22
    y_mid = 4.05 if thick else 4.48
    y_top = 4.92 if thick else 4.62

    # Compact recessed inner core (r=2.25) so outer 3D wings & negative-space cutouts pop dramatically!
    layer: list[dict[str, Any]] = [
        cube("layer_core_a", (-2.25, y_bot, -2.25), (2.25, y_mid, 2.25), "inner_core", origin=(0, 3.8, 0)),
        cube("layer_core_b", (-2.25, y_bot + 0.04, -2.25), (2.25, y_mid - 0.04, 2.25), "inner_core", rot=(0, 45, 0), origin=(0, 3.8, 0)),
    ]

    # Raised 3D octagonal Avatar Crest bezel + crisp 16x16 pixel-art emblem plate
    y_emb = y_top + (0.24 if "xcalibur" in key else 0.10)
    bezel_tile = "layer_metal" if sys_kind == "cho_z" else "layer_edge"
    emblem: list[dict[str, Any]] = [
        cube("emblem_bezel_a", (-1.95, y_emb - 0.34, -1.95), (1.95, y_emb + 0.12, 1.95), bezel_tile, origin=(0, 4.9, 0)),
        cube("emblem_bezel_b", (-1.95, y_emb - 0.31, -1.95), (1.95, y_emb + 0.09, 1.95), bezel_tile, rot=(0, 45, 0), origin=(0, 4.9, 0)),
        cube("emblem_plate", (-1.68, y_emb - 0.08, -1.68), (1.68, y_emb + 0.24, 1.68), "inner_core", origin=(0, 4.9, 0), top_tile="emblem"),
    ]

    # === SEASON 1 SINGLE LAYER (5) ===
    if key == "valkyrie_wing_accel":
        for ang in (0, 120, 240):
            add_stepped_valkyrie_wing(layer, "vk", ang, 3.22, 4.45, "layer_primary", "layer_accent", "layer_edge", outer_reach=5.75)

    elif key == "deathscyther_oval_accel":
        for ang in (0, 180):
            add_stepped_scythe(layer, "ds", ang, 3.22, 4.45, "layer_primary", "layer_accent", "layer_edge")

    elif key == "odin_central_blow":
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"od_body_{i}", (-1.85, 3.22, 2.05), (1.85, 4.45, 4.65), "layer_primary", rot=(0, ang, 0), origin=(0, 3.9, 0)))
            layer.append(cube(f"od_step_{i}", (-1.2, 3.30, 4.25), (1.2, 4.38, 5.45), "layer_accent", rot=(0, ang, 0), origin=(0, 3.9, 0)))
            layer.append(cube(f"od_spear_{i}", (-0.58, 3.38, 5.15), (0.58, 4.32, 6.2), "layer_edge", rot=(0, ang, 0), origin=(0, 3.9, 0)))
            layer.append(cube(f"od_horn_{i}", (-2.55, 3.45, -1.15), (-1.45, 4.55, 1.15), "layer_edge", rot=(0, ang + 20, 0), origin=(0, 3.9, 0)))

    elif key == "minoboros_oval_quake":
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"mb_head_{i}", (-2.9, 3.22, 1.9), (2.9, 4.45, 4.25), "layer_primary", rot=(0, ang, 0), origin=(0, 3.9, 0)))
            layer.append(cube(f"mb_horn_l1_{i}", (-3.55, 3.32, 2.65), (-1.85, 4.52, 4.95), "layer_accent", rot=(0, ang + 18, 0), origin=(0, 3.9, 0)))
            layer.append(cube(f"mb_horn_l2_{i}", (-4.15, 3.42, 4.25), (-2.55, 4.48, 5.85), "layer_edge", rot=(0, ang + 30, 0), origin=(0, 3.9, 0)))
            layer.append(cube(f"mb_horn_r1_{i}", (1.85, 3.32, 2.65), (3.55, 4.52, 4.95), "layer_accent", rot=(0, ang - 18, 0), origin=(0, 3.9, 0)))
            layer.append(cube(f"mb_horn_r2_{i}", (2.55, 3.42, 4.25), (4.15, 4.48, 5.85), "layer_edge", rot=(0, ang - 30, 0), origin=(0, 3.9, 0)))

    elif key == "xcalibur_force_xtreme":
        layer.append(cube("xc_shield_a", (-4.05, 3.22, -4.05), (4.05, 4.32, 4.05), "layer_primary", origin=(0, 3.8, 0)))
        layer.append(cube("xc_shield_b", (-4.05, 3.26, -4.05), (4.05, 4.28, 4.05), "layer_primary", rot=(0, 45, 0), origin=(0, 3.8, 0)))
        add_stepped_sword(layer, "xc", 3.35, 4.62, "layer_edge", "layer_accent", "eye_gem", reach=7.1, width=2.05)

    # === SEASON 1 DUAL LAYER (7) ===
    elif key == "victory_valkyrie_boost_variable":
        for ang in (0, 120, 240):
            layer.append(cube(f"vv_low_{ang}", (-1.85, 3.16, 1.95), (1.95, 3.96, 5.15), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            add_stepped_valkyrie_wing(layer, "vv", ang - 8, 3.92, 4.82, "layer_accent", "layer_edge", "eye_gem", outer_reach=6.25)

    elif key == "dark_deathscyther_force_jaggy":
        for ang in (0, 180):
            layer.append(cube(f"dd_low_{ang}", (-2.95, 3.16, 1.95), (2.25, 3.96, 4.95), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            add_stepped_scythe(layer, "dd", ang - 8, 3.92, 4.84, "layer_primary", "layer_accent", "layer_edge")

    elif key == "obelisk_odin_triple_xtreme":
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"oo_low_{i}", (-2.2, 3.16, 2.0), (2.2, 3.96, 5.15), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"oo_up_{i}", (-1.8, 3.92, 2.25), (1.8, 4.82, 5.45), "layer_accent", rot=(0, ang, 0), origin=(0, 4.3, 0)))
            layer.append(cube(f"oo_point_{i}", (-0.78, 3.55, 4.85), (0.78, 4.74, 6.45), "layer_edge", rot=(0, ang, 0), origin=(0, 4.3, 0)))
            layer.append(cube(f"oo_side_{i}", (-4.15, 3.52, -1.35), (-2.45, 4.65, 1.35), "layer_primary", rot=(0, ang, 0), origin=(0, 4.1, 0)))

    elif key == "xeno_xcalibur_magnum_impact":
        layer.append(cube("xx_shield_a", (-4.15, 3.16, -4.15), (4.15, 3.98, 4.15), "layer_primary", origin=(0, 3.8, 0)))
        layer.append(cube("xx_shield_b", (-4.15, 3.20, -4.15), (4.15, 3.94, 4.15), "layer_primary", rot=(0, 45, 0), origin=(0, 3.8, 0)))
        layer.append(cube("xx_wing_l", (-4.6, 3.92, -2.5), (-2.1, 4.78, 3.0), "layer_accent", rot=(0, 10, 0), origin=(0, 4.3, 0)))
        layer.append(cube("xx_wing_r", (2.1, 3.92, -2.5), (4.6, 4.78, 3.0), "layer_accent", rot=(0, -10, 0), origin=(0, 4.3, 0)))
        add_stepped_sword(layer, "xx", 3.42, 4.92, "layer_edge", "layer_accent", "eye_gem", reach=7.85, width=2.3)

    elif key == "mad_minoboros_quarter_quake":
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"mm_low_{i}", (-3.2, 3.16, 1.85), (3.2, 3.96, 4.55), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"mm_brow_{i}", (-2.65, 3.92, 2.0), (2.65, 4.82, 4.75), "layer_accent", rot=(0, ang, 0), origin=(0, 4.3, 0)))
            layer.append(cube(f"mm_hl1_{i}", (-3.9, 3.45, 2.75), (-2.15, 4.85, 5.25), "layer_edge", rot=(0, ang + 20, 0), origin=(0, 4.2, 0)))
            layer.append(cube(f"mm_hl2_{i}", (-4.45, 3.55, 4.55), (-2.95, 4.78, 6.2), "layer_edge", rot=(0, ang + 34, 0), origin=(0, 4.2, 0)))
            layer.append(cube(f"mm_hr1_{i}", (2.15, 3.45, 2.75), (3.9, 4.85, 5.25), "layer_edge", rot=(0, ang - 20, 0), origin=(0, 4.2, 0)))
            layer.append(cube(f"mm_hr2_{i}", (2.95, 3.55, 4.55), (4.45, 4.78, 6.2), "layer_edge", rot=(0, ang - 34, 0), origin=(0, 4.2, 0)))

    elif key == "beast_behemoth_heavy_hold":
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"bb_jaw_{i}", (-3.15, 3.16, 1.9), (3.15, 3.96, 4.85), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"bb_fang_{i}", (-1.55, 3.88, 2.75), (1.55, 4.88, 5.55), "layer_edge", rot=(-12, ang, 0), origin=(0, 4.3, 0)))
            layer.append(cube(f"bb_fang_tip_{i}", (-0.85, 4.02, 4.85), (0.85, 4.84, 6.35), "layer_edge", rot=(-16, ang, 0), origin=(0, 4.3, 0)))
        for i, ang in enumerate((45, 135, 225, 315)):
            layer.append(cube(f"bb_claw_{i}", (-0.95, 3.52, 3.35), (0.95, 4.72, 5.75), "layer_accent", rot=(0, ang, 0), origin=(0, 4.1, 0)))

    elif key == "lost_longinus_nine_spiral":
        for ang in (0, 180):
            layer.append(cube(f"ll_base_{ang}", (-2.85, 3.16, 1.95), (2.25, 3.96, 5.05), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            add_stepped_dragon_head(layer, "ll", ang, 3.92, 4.86, "layer_metal", "layer_accent", "eye_gem")

    # === SEASON 2 EVOLUTION / GOD LAYER (7) ===
    elif key == "god_valkyrie_6vortex_reboot":
        for ang in (0, 120, 240):
            layer.append(cube(f"gv_low_{ang}", (-1.85, 3.16, 1.95), (2.05, 3.98, 5.2), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            add_stepped_valkyrie_wing(layer, "gv", ang - 10, 3.94, 4.84, "layer_accent", "layer_edge", "eye_gem", outer_reach=6.35)

    elif key == "strike_god_valkyrie_6vortex_ultimate_reboot":
        for ang in (0, 120, 240):
            layer.append(cube(f"sgv_low_{ang}", (-1.95, 3.16, 1.95), (2.15, 3.98, 5.35), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            add_stepped_valkyrie_wing(layer, "sgv", ang - 10, 3.94, 4.86, "layer_accent", "layer_edge", "layer_edge", outer_reach=6.5)
        # Iconic golden Strike God locking horn jutting cleanly along +Z!
        layer.append(cube("sgv_strike_horn_base", (-0.82, 4.55, 2.0), (0.82, 5.08, 4.95), "layer_edge", origin=(0, 4.7, 0)))
        layer.append(cube("sgv_strike_horn_tip", (-0.45, 4.62, 4.65), (0.45, 5.02, 6.25), "layer_edge", origin=(0, 4.7, 0)))

    elif key == "killer_deathscyther_2vortex_hunter":
        for ang in (0, 180):
            layer.append(cube(f"kd_low_{ang}", (-3.05, 3.16, 1.95), (2.35, 3.96, 5.05), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            add_stepped_scythe(layer, "kd", ang - 8, 3.92, 4.86, "layer_primary", "layer_accent", "layer_edge")
            layer.append(cube(f"kd_rear_{ang}", (-3.95, 3.55, 1.55), (-2.35, 4.68, 3.85), "layer_edge", rot=(0, ang + 22, 0), origin=(0, 4.1, 0)))

    elif key == "sieg_xcalibur_1_iron":
        layer.append(cube("sx_shield_a", (-4.2, 3.16, -4.2), (4.2, 3.98, 4.2), "layer_primary", origin=(0, 3.8, 0)))
        layer.append(cube("sx_shield_b", (-4.2, 3.20, -4.2), (4.2, 3.94, 4.2), "layer_primary", rot=(0, 45, 0), origin=(0, 3.8, 0)))
        layer.append(cube("sx_gold_l", (-4.75, 3.92, -2.4), (-2.1, 4.80, 3.1), "layer_edge", rot=(0, 12, 0), origin=(0, 4.3, 0)))
        layer.append(cube("sx_gold_r", (2.1, 3.92, -2.4), (4.75, 4.80, 3.1), "layer_edge", rot=(0, -12, 0), origin=(0, 4.3, 0)))
        add_stepped_sword(layer, "sx", 3.42, 4.96, "layer_metal", "layer_accent", "layer_edge", reach=8.1, width=2.4)

    elif key == "nightmare_longinus_destroy":
        layer.append(cube("nl_base_a", (-3.55, 3.16, -3.55), (3.55, 3.96, 3.55), "layer_primary", origin=(0, 3.8, 0)))
        layer.append(cube("nl_base_b", (-3.55, 3.20, -3.55), (3.55, 3.92, 3.55), "layer_primary", rot=(0, 45, 0), origin=(0, 3.8, 0)))
        for i, ang in enumerate((0, 90, 180, 270)):
            head_t = "layer_metal" if i % 2 == 0 else "layer_edge"
            add_stepped_dragon_head(layer, f"nl_{i}", ang, 3.92, 4.88, head_t, "layer_accent", "eye_gem")

    elif key == "twin_nemesis_3hit_ultimate_reboot":
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"tn_low_{i}", (-3.25, 3.16, 1.9), (3.25, 3.98, 4.95), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"tn_wing_{i}", (-2.65, 3.92, 2.2), (2.65, 4.84, 5.55), "layer_accent", rot=(0, ang - 6, 0), origin=(0, 4.3, 0)))
            layer.append(cube(f"tn_edge_l_{i}", (-4.15, 3.55, 2.65), (-2.35, 4.82, 5.75), "layer_edge", rot=(0, ang + 24, 0), origin=(0, 4.2, 0)))
            layer.append(cube(f"tn_edge_r_{i}", (2.35, 3.55, 2.65), (4.15, 4.82, 5.75), "layer_edge", rot=(0, ang - 24, 0), origin=(0, 4.2, 0)))

    elif key == "beat_kukulcan_7under_hunter":
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"bk_low_{i}", (-3.05, 3.16, 1.9), (3.05, 3.98, 4.9), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"bk_trig_{i}", (1.1, 3.55, 3.2), (3.75, 4.82, 6.05), "layer_accent", rot=(0, ang - 24, 0), origin=(0, 4.2, 0)))
            layer.append(cube(f"bk_plume_{i}", (-2.65, 3.92, 2.2), (1.45, 4.86, 5.35), "layer_edge", rot=(0, ang + 14, 0), origin=(0, 4.3, 0)))

    # === SEASON 3 TURBO / CHO-Z LAYER (7) ===
    elif key == "winning_valkyrie_12_volcanic":
        for ang in (0, 120, 240):
            layer.append(cube(f"wv_low_{ang}", (-1.95, 3.16, 1.95), (2.05, 3.98, 5.25), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            # Prominent silver Cho-Z metal wings + crimson fangs + golden tips
            add_stepped_valkyrie_wing(layer, "wv", ang - 10, 3.94, 4.88, "layer_metal", "layer_edge", "layer_accent", outer_reach=6.45)

    elif key == "bloody_longinus_13_jolt":
        for i, ang in enumerate((0, 90, 180, 270)):
            layer.append(cube(f"bl_low_{i}", (-2.1, 3.16, 1.95), (1.9, 3.98, 5.05), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            add_stepped_dragon_head(layer, f"bl_{i}", ang, 3.94, 4.88, "layer_metal", "layer_accent" if i % 2 == 0 else "layer_edge", "eye_gem")

    elif key == "vise_leopard_12lift_destroy":
        for i, ang in enumerate((0, 180)):
            layer.append(cube(f"vl_low_{i}", (-3.15, 3.16, 1.9), (3.15, 3.98, 5.0), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"vl_jaw_{i}", (-2.35, 3.94, 2.2), (2.35, 4.88, 5.45), "layer_accent", rot=(-8, ang, 0), origin=(0, 4.4, 0)))
            layer.append(cube(f"vl_fang_{i}", (-1.65, 3.72, 4.55), (1.65, 4.82, 6.2), "layer_metal", rot=(0, ang, 0), origin=(0, 4.3, 0)))
        for i, ang in enumerate((90, 270)):
            layer.append(cube(f"vl_claw_{i}", (-1.6, 3.52, 2.8), (1.6, 4.72, 5.55), "layer_edge", rot=(0, ang, 0), origin=(0, 4.1, 0)))

    elif key == "buster_xcalibur_1dash_sword":
        layer.append(cube("bx_shield_a", (-3.95, 3.22, -3.95), (3.95, 4.02, 3.95), "layer_primary", origin=(0, 3.8, 0)))
        layer.append(cube("bx_shield_b", (-3.95, 3.26, -3.95), (3.95, 3.98, 3.95), "layer_primary", rot=(0, 45, 0), origin=(0, 3.8, 0)))
        layer.append(cube("bx_blue_l", (-4.75, 3.96, -2.35), (-2.1, 4.84, 3.3), "layer_accent", rot=(-8, 12, 0), origin=(0, 4.3, 0)))
        layer.append(cube("bx_blue_r", (2.1, 3.96, -2.35), (4.75, 4.84, 3.3), "layer_accent", rot=(-8, -12, 0), origin=(0, 4.3, 0)))
        add_stepped_sword(layer, "bx", 3.45, 5.05, "layer_metal", "layer_edge", "eye_gem", reach=9.15, width=2.6)

    elif key == "cho_z_valkyrie_zenith_evolution":
        for ang in (0, 120, 240):
            layer.append(cube(f"czv_low_{ang}", (-1.95, 3.16, 1.95), (2.15, 3.98, 5.35), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            add_stepped_valkyrie_wing(
                layer, "czv", ang - 10, 3.94, 4.88, "layer_metal", "layer_accent", "eye_gem", outer_reach=6.35, awakening_tile="layer_edge"
            )

    elif key == "left_apollos_12meteor_sword":
        for i, ang in enumerate((0, 120, 240)):
            layer.append(cube(f"la_low_{i}", (-2.05, 3.16, 1.95), (1.95, 3.98, 5.15), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"la_solar_{i}", (-2.55, 3.92, 2.2), (1.35, 4.86, 5.75), "layer_edge", rot=(0, ang + 20, 0), origin=(0, 4.3, 0)))
            layer.append(cube(f"la_flare_{i}", (-3.35, 3.62, 3.9), (-1.25, 4.78, 6.45), "layer_accent", rot=(0, ang + 34, 0), origin=(0, 4.3, 0)))

    elif key == "right_artemis_12meteor_sword":
        for i, ang in enumerate((0, 120, 240)):
            layer.append(cube(f"ra_low_{i}", (-1.95, 3.16, 1.95), (2.05, 3.98, 5.15), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"ra_lunar_{i}", (-1.35, 3.92, 2.2), (2.55, 4.86, 5.75), "layer_metal", rot=(0, ang - 20, 0), origin=(0, 4.3, 0)))
            layer.append(cube(f"ra_cres_{i}", (1.25, 3.62, 3.9), (3.35, 4.78, 6.45), "layer_accent", rot=(0, ang - 34, 0), origin=(0, 4.3, 0)))

    elif key in ("amaterios_aero_assault", "shining_amaterios_3_destroy", "shadow_amaterios_0_xtreme"):
        # Iconic 4-wing celestial Amaterios sunburst silhouette (Single / God / Cho-Z Shadow metal-edged variants)
        is_shadow = key == "shadow_amaterios_0_xtreme"
        is_single = key == "amaterios_aero_assault"
        outer_tile = "layer_metal" if is_shadow else "layer_edge"
        for i, ang in enumerate((0, 90, 180, 270)):
            if not is_single:
                layer.append(cube(f"am_low_{i}", (-1.9, 3.16, 1.95), (1.9, 3.98, 5.2), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            y0_w = 3.22 if is_single else 3.92
            y1_w = 4.46 if is_single else 4.88
            layer.append(cube(f"am_wing_{i}", (-1.55, y0_w, 2.0), (1.85, y1_w, 5.65), "layer_primary" if is_single else "layer_accent", rot=(-8, ang - 12, 0), origin=(0, 4.2, 0)))
            layer.append(cube(f"am_ray_{i}", (0.65, y0_w + 0.14, 4.15), (2.45, y1_w + 0.08, 6.45), outer_tile, rot=(-10, ang - 26, 0), origin=(0, 4.2, 0)))
            layer.append(cube(f"am_crest_{i}", (-0.42, y1_w - 0.12, 2.15), (0.42, y1_w + 0.28, 5.25), "eye_gem" if is_shadow else "layer_edge", rot=(-6, ang, 0), origin=(0, 4.4, 0)))

    elif key == "fang_fenrir_boost_jaggy":
        # Iconic 4 jagged Wolf-Fang attack blades with raised silver-crimson canine crests
        for i, ang in enumerate((0, 90, 180, 270)):
            layer.append(cube(f"ff_low_{i}", (-2.1, 3.16, 1.9), (2.1, 3.96, 5.05), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"ff_fang_{i}", (-1.2, 3.92, 2.15), (1.75, 4.84, 5.55), "layer_accent", rot=(-10, ang - 14, 0), origin=(0, 4.3, 0)))
            layer.append(cube(f"ff_tooth_{i}", (0.55, 3.72, 4.35), (2.15, 4.86, 6.35), "layer_edge", rot=(-14, ang - 26, 0), origin=(0, 4.3, 0)))

    elif key == "duo_eclipse_12meteor_sword":
        # Iconic fused Sun (Apollos Gold/Orange) + Moon (Artemis Indigo/Silver) split Attack Layer!
        for i, ang in enumerate((0, 60, 120)):
            layer.append(cube(f"de_sun_low_{i}", (-1.85, 3.16, 1.95), (1.85, 3.98, 5.15), "layer_accent", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"de_sun_flare_{i}", (-2.25, 3.92, 2.2), (1.45, 4.88, 6.25), "layer_edge", rot=(-8, ang + 18, 0), origin=(0, 4.3, 0)))
        for i, ang in enumerate((180, 240, 300)):
            layer.append(cube(f"de_moon_low_{i}", (-1.85, 3.16, 1.95), (1.85, 3.98, 5.15), "layer_primary", rot=(0, ang, 0), origin=(0, 3.8, 0)))
            layer.append(cube(f"de_moon_cres_{i}", (-1.45, 3.92, 2.2), (2.25, 4.88, 6.25), "layer_metal", rot=(-8, ang - 18, 0), origin=(0, 4.3, 0)))
    else:
        return build_defense_layer_cubes(spec, cube)

    return layer, emblem


# ==============================================================================
# WBBA STANDARD BEYSTADIUM (Show-Accurate 3x3 Block Voxel Stadium!)
# ==============================================================================

def build_stadium_texture() -> bytes:
    """Paint a crisp 64x64 Minecraft-style WBBA Standard Beystadium texture atlas."""
    grid = [[(0, 0, 0, 0) for _ in range(TEX_SIZE)] for _ in range(TEX_SIZE)]

    fill_mc_tile(grid, 0, 0, hex_rgba("#E4EBF4"), 901, style="shell")                      # bowl_white
    fill_mc_tile(grid, 16, 0, hex_rgba("#D6E4F5"), 902, style="edge", accent=hex_rgba("#2B6CE0"))  # ridge_stripe
    fill_mc_tile(grid, 48, 0, hex_rgba("#1E4EC4"), 903, style="shell", accent=hex_rgba("#48C4FF")) # outer_blue
    fill_mc_tile(grid, 0, 16, hex_rgba("#181C28"), 904, style="rubber")                    # pocket_dark
    fill_mc_tile(grid, 16, 16, hex_rgba("#8CD8FF", 155), 905, style="edge")                # shroud_glass (translucent!)
    fill_mc_tile(grid, 32, 16, hex_rgba("#D82C3C"), 906, style="edge")                     # accent_red
    fill_mc_tile(grid, 48, 16, hex_rgba("#132A66"), 907, style="shell")                    # pillar_navy

    # Paint iconic WBBA Center Arena Target / Crosshair ring at (32, 0)
    bg = hex_rgba("#E4EBF4")
    ring_b = hex_rgba("#2060DA")
    ring_r = hex_rgba("#DE303E")
    hi = hex_rgba("#FFFFFF")
    for y in range(16):
        for x in range(16):
            r = math.hypot(x - 7.5, y - 7.5)
            if abs(r - 6.2) < 0.85:
                c = ring_b
            elif abs(r - 3.3) < 0.75:
                c = ring_r
            elif (x in (7, 8) or y in (7, 8)) and r < 6.0 and r > 1.8:
                c = ring_b
            elif r <= 1.6:
                c = hi
            else:
                c = bg if (x + y) % 2 == 0 else hue_shift_shade(bg, 0.96)
            grid[y][32 + x] = c

    return encode_png(TEX_SIZE, TEX_SIZE, grid)


def build_stadium_item_icon() -> bytes:
    """Crisp 16x16 Minecraft inventory icon for the WBBA Standard Beystadium."""
    blue = hex_rgba("#1E54CE")
    dark = hex_rgba("#132A66")
    white = hex_rgba("#E8EFF8")
    red = hex_rgba("#DC2E3E")
    cyan = hex_rgba("#5AD2FF")
    grid = [[(0, 0, 0, 0) for _ in range(16)] for _ in range(16)]
    for y in range(2, 15):
        for x in range(1, 15):
            dx, dy = (x - 7.5) / 6.5, (y - 8.5) / 5.2
            d = math.hypot(dx, dy)
            if d > 1.05:
                continue
            if d > 0.86:
                grid[y][x] = dark
            elif d > 0.68:
                # 3 red pocket notches around rim
                ang = math.degrees(math.atan2(dy, dx)) % 360
                is_pocket = any(abs(((ang - p + 180) % 360) - 180) < 18 for p in (30, 150, 270))
                grid[y][x] = red if is_pocket else blue
            elif d > 0.52:
                grid[y][x] = cyan if (x + y) % 2 == 0 else white
            elif d > 0.22:
                grid[y][x] = white
            else:
                grid[y][x] = red if d > 0.10 else blue
    return encode_png(16, 16, grid)


def build_stadium_elements() -> list[dict[str, Any]]:
    """Build the 3x3 block (-16..32 in X/Z, 0..16 in Y) WBBA Standard Beystadium elements.

    Minecraft Java block models permit element coordinates strictly in [-16, 32] (exact 3x3 blocks!),
    centered on block center (8, 0, 8), with 3 iconic Ring-Out Pockets at 0°, 120°, 240°.
    """
    els: list[dict[str, Any]] = []

    def sbox(name: str, fr: tuple[float, float, float], to: tuple[float, float, float], tile: str, top_tile: str | None = None, rot: tuple[float, float, float] | None = None) -> None:
        # Clamp strictly to Minecraft block model limit [-16, 32]
        cfr = [max(-16.0, min(32.0, round(v, 3))) for v in fr]
        cto = [max(-16.0, min(32.0, round(v, 3))) for v in to]
        els.append({
            "name": name,
            "from": cfr,
            "to": cto,
            "tile": tile,
            "top_tile": top_tile or tile,
            "rot": rot,
        })

    # 1. Outer royal-blue stadium chassis base (3x3 footprint: -15..31, y=0..2.5)
    sbox("base_outer_main", (-14.0, 0.0, -14.0), (30.0, 2.2, 30.0), "outer_blue")
    sbox("base_inner_floor", (-10.0, 1.8, -10.0), (26.0, 2.6, 26.0), "bowl_white")
    # Center WBBA arena target pad (y=2.55..2.75, centered at 8,8)
    sbox("center_arena_dish", (2.0, 2.52, 2.0), (14.0, 2.72, 14.0), "bowl_white", top_tile="center_mark")

    # 2. Stepped Concave Bowl + Tornado Ridge (classic stepped ring walls!)
    # Outer Tornado Ridge ring (4 sides framing -11..27 around center 8,8, y=2.6..4.0)
    sbox("ridge_north", (-8.0, 2.6, -11.5), (24.0, 3.8, -8.0), "ridge_stripe")
    sbox("ridge_south", (-8.0, 2.6, 24.0), (24.0, 3.8, 27.5), "ridge_stripe")
    sbox("ridge_west", (-11.5, 2.6, -8.0), (-8.0, 3.8, 24.0), "ridge_stripe")
    sbox("ridge_east", (24.0, 2.6, -8.0), (27.5, 3.8, 24.0), "ridge_stripe")
    # Angled Tornado Ridge corners (45° voxel chamfers!)
    for cname, cx, cz, ang in (
        ("ridge_nw", -8.5, -8.5, 45),
        ("ridge_ne", 24.5, -8.5, -45),
        ("ridge_sw", -8.5, 24.5, -45),
        ("ridge_se", 24.5, 24.5, 45),
    ):
        sbox(cname, (cx - 4.5, 2.6, cz - 2.0), (cx + 4.5, 3.85, cz + 2.0), "ridge_stripe", rot=(cx, 3.2, cz, ang))

    # 3. Outer Rim Walls with 3 Iconic WBBA Knock-Out / Ring-Out Pockets!
    # Pocket 1: North-East corner, Pocket 2: North-West corner, Pocket 3: South center-gap
    # North wall (leaves NW and NE corner pockets open!)
    sbox("wall_north_mid", (-3.0, 2.2, -14.8), (19.0, 6.4, -11.8), "outer_blue")
    sbox("wall_north_trim", (-3.0, 6.4, -14.8), (19.0, 7.2, -11.8), "accent_red")
    # West wall (solid mid section, open toward NW pocket)
    sbox("wall_west_mid", (-14.8, 2.2, -3.5), (-11.8, 6.4, 21.5), "outer_blue")
    sbox("wall_west_trim", (-14.8, 6.4, -3.5), (-11.8, 7.2, 21.5), "accent_red")
    # East wall (solid mid section, open toward NE pocket)
    sbox("wall_east_mid", (27.8, 2.2, -3.5), (30.8, 6.4, 21.5), "outer_blue")
    sbox("wall_east_trim", (27.8, 6.4, -3.5), (30.8, 7.2, 21.5), "accent_red")
    # South walls flanking the South Ring-Out Pocket (gap from x=3..13!)
    sbox("wall_south_l", (-12.5, 2.2, 27.8), (2.5, 6.4, 30.8), "outer_blue")
    sbox("wall_south_l_trim", (-12.5, 6.4, 27.8), (2.5, 7.2, 30.8), "accent_red")
    sbox("wall_south_r", (13.5, 2.2, 27.8), (28.5, 6.4, 30.8), "outer_blue")
    sbox("wall_south_r_trim", (13.5, 6.4, 27.8), (28.5, 7.2, 30.8), "accent_red")

    # 3 Dark Recessed Ring-Out Pocket Traps!
    sbox("pocket_nw_floor", (-15.0, 1.4, -15.0), (-8.5, 2.4, -8.5), "pocket_dark")
    sbox("pocket_nw_back", (-15.6, 2.0, -15.6), (-8.5, 6.6, -14.0), "pillar_navy")
    sbox("pocket_nw_side", (-15.6, 2.0, -14.0), (-14.0, 6.6, -8.5), "pillar_navy")

    sbox("pocket_ne_floor", (24.5, 1.4, -15.0), (31.0, 2.4, -8.5), "pocket_dark")
    sbox("pocket_ne_back", (24.5, 2.0, -15.6), (31.6, 6.6, -14.0), "pillar_navy")
    sbox("pocket_ne_side", (30.0, 2.0, -14.0), (31.6, 6.6, -8.5), "pillar_navy")

    sbox("pocket_south_floor", (2.5, 1.4, 26.8), (13.5, 2.4, 31.4), "pocket_dark")
    sbox("pocket_south_back", (2.0, 2.0, 30.4), (14.0, 6.6, 31.8), "pillar_navy")

    # 4. Translucent Clear-Blue Protective Burst Shroud Walls (iconic anime stadium top shield!)
    sbox("shroud_north", (-3.0, 7.2, -14.2), (19.0, 13.5, -12.6), "shroud_glass")
    sbox("shroud_west", (-14.2, 7.2, -3.5), (-12.6, 13.5, 21.5), "shroud_glass")
    sbox("shroud_east", (28.6, 7.2, -3.5), (30.2, 13.5, 21.5), "shroud_glass")
    sbox("shroud_south_l", (-11.5, 7.2, 28.6), (2.5, 13.5, 30.2), "shroud_glass")
    sbox("shroud_south_r", (13.5, 7.2, 28.6), (27.5, 13.5, 30.2), "shroud_glass")

    # Sturdy navy corner support pillars holding the protective shroud
    for pname, px, pz in (
        ("pillar_nw_1", -4.5, -14.8),
        ("pillar_ne_1", 19.0, -14.8),
        ("pillar_sw", -14.8, 21.5),
        ("pillar_se", 28.5, 21.5),
        ("pillar_sl", 1.5, 28.2),
        ("pillar_sr", 12.5, 28.2),
    ):
        sbox(pname, (px, 2.2, pz), (px + 2.2, 14.2, pz + 2.2), "pillar_navy")

    return els


def export_wbba_stadium() -> None:
    """Export WBBA Standard Beystadium as Blockbench .bbmodel, MC 1.21.1 block model, textures & icon."""
    st_png = build_stadium_texture()
    st_icon = build_stadium_item_icon()
    els = build_stadium_elements()

    # Save source + staged + mod textures
    (ART_TEX / "wbba_beystadium.png").write_bytes(st_png)
    (STAGING / "textures" / "block").mkdir(parents=True, exist_ok=True)
    (STAGING / "textures" / "block" / "wbba_beystadium.png").write_bytes(st_png)
    (MOD_ASSETS / "textures" / "block").mkdir(parents=True, exist_ok=True)
    (MOD_ASSETS / "textures" / "block" / "wbba_beystadium.png").write_bytes(st_png)
    (MOD_ASSETS / "textures" / "item" / "wbba_beystadium.png").write_bytes(st_icon)

    # 1. Minecraft Java 1.21.1 Block Model (models/block/wbba_beystadium.json)
    # Note: Minecraft block models use 0..16 UV space (scale 64x64 pixel coords by 16/64 = 0.25!)
    mc_elements: list[dict[str, Any]] = []
    bb_elements: list[dict[str, Any]] = []
    bb_uuids: list[str] = []

    for idx, e in enumerate(els):
        fr, to = e["from"], e["to"]
        dx, dy, dz = to[0] - fr[0], to[1] - fr[1], to[2] - fr[2]
        is_center = e["top_tile"] == "center_mark"

        # 64x64 pixel rects
        f_rects = {
            "north": face_uv_rect(e["tile"], min(8, dx * 0.5), min(8, dy * 0.5), atlas=STADIUM_ATLAS),
            "south": face_uv_rect(e["tile"], min(8, dx * 0.5), min(8, dy * 0.5), atlas=STADIUM_ATLAS),
            "east":  face_uv_rect(e["tile"], min(8, dz * 0.5), min(8, dy * 0.5), atlas=STADIUM_ATLAS),
            "west":  face_uv_rect(e["tile"], min(8, dz * 0.5), min(8, dy * 0.5), atlas=STADIUM_ATLAS),
            "up":    face_uv_rect(e["top_tile"], min(8, dx * 0.5), min(8, dz * 0.5), full_tile=is_center, atlas=STADIUM_ATLAS),
            "down":  face_uv_rect(e["tile"], min(8, dx * 0.5), min(8, dz * 0.5), atlas=STADIUM_ATLAS),
        }

        mc_el: dict[str, Any] = {
            "name": e["name"],
            "from": fr,
            "to": to,
            "faces": {
                fn: {"uv": [r[0] * 0.25, r[1] * 0.25, r[2] * 0.25, r[3] * 0.25], "texture": "#stadium"}
                for fn, r in f_rects.items()
            },
        }
        if e["rot"] is not None:
            rx, ry, rz, ang = e["rot"]
            mc_el["rotation"] = {"origin": [rx, ry, rz], "axis": "y", "angle": ang}
        mc_elements.append(mc_el)

        # Shift Blockbench coords by (-8, 0, -8) so stadium is centered cleanly at (0, 0, 0) in Blockbench & Blender
        cid = det_uuid(f"wbba_beystadium:{e['name']}:{idx}")
        bb_uuids.append(cid)
        b_fr = [round(fr[0] - 8.0, 3), fr[1], round(fr[2] - 8.0, 3)]
        b_to = [round(to[0] - 8.0, 3), to[1], round(to[2] - 8.0, 3)]
        if e["rot"] is not None:
            rx, ry, rz, ang = e["rot"]
            b_orig = [round(rx - 8.0, 3), ry, round(rz - 8.0, 3)]
            b_rot = [0.0, float(ang), 0.0]
        else:
            b_orig = [round((b_fr[0] + b_to[0]) / 2.0, 3), round((b_fr[1] + b_to[1]) / 2.0, 3), round((b_fr[2] + b_to[2]) / 2.0, 3)]
            b_rot = [0.0, 0.0, 0.0]

        bb_elements.append({
            "name": e["name"],
            "box_uv": False,
            "rescale": False,
            "locked": False,
            "from": b_fr,
            "to": b_to,
            "autouv": 0,
            "color": 0,
            "origin": b_orig,
            "rotation": b_rot,
            "faces": {fn: {"uv": r, "texture": 0} for fn, r in f_rects.items()},
            "type": "cube",
            "uuid": cid,
        })

    mc_block_model = {
        "credit": "WBBA Standard Beystadium — Beyblade Burst Mod",
        "render_type": "minecraft:translucent",
        "ambientocclusion": True,
        "textures": {
            "stadium": f"{MOD_ID}:block/wbba_beystadium",
            "particle": f"{MOD_ID}:block/wbba_beystadium",
        },
        "elements": mc_elements,
    }
    (MOD_ASSETS / "models" / "block").mkdir(parents=True, exist_ok=True)
    (MOD_ASSETS / "blockstates").mkdir(parents=True, exist_ok=True)
    (MOD_ASSETS / "models" / "block" / "wbba_beystadium.json").write_text(json.dumps(mc_block_model, indent=2), encoding="utf-8")
    (MOD_ASSETS / "blockstates" / "wbba_beystadium.json").write_text(
        json.dumps({"variants": {"": {"model": f"{MOD_ID}:block/wbba_beystadium"}}}, indent=2),
        encoding="utf-8",
    )
    (MOD_ASSETS / "models" / "item" / "wbba_beystadium.json").write_text(
        json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD_ID}:item/wbba_beystadium"}}, indent=2),
        encoding="utf-8",
    )

    # Save Blockbench .bbmodel source
    b64 = base64.b64encode(st_png).decode("ascii")
    bb_stadium = {
        "meta": {"format_version": "4.10", "model_format": "java_block", "box_uv": False},
        "name": "wbba_beystadium",
        "model_identifier": "wbba_beystadium",
        "resolution": {"width": TEX_SIZE, "height": TEX_SIZE},
        "elements": bb_elements,
        "outliner": [{
            "name": "stadium_bowl",
            "origin": [0, 0, 0],
            "color": 0,
            "uuid": det_uuid("wbba_beystadium:group:stadium_bowl"),
            "export": True,
            "mirror_uv": False,
            "isOpen": True,
            "locked": False,
            "visibility": True,
            "autouv": 0,
            "children": bb_uuids,
        }],
        "textures": [{
            "path": "../../textures/wbba_beystadium.png",
            "name": "wbba_beystadium.png",
            "folder": "block",
            "namespace": MOD_ID,
            "id": "0",
            "visible": True,
            "mode": "bitmap",
            "saved": True,
            "uuid": det_uuid("wbba_beystadium:tex:0"),
            "relative_path": "../../textures/wbba_beystadium.png",
            "source": f"data:image/png;base64,{b64}",
        }],
    }
    st_dir = ART_BB / "wbba_beystadium"
    st_dir.mkdir(parents=True, exist_ok=True)
    (st_dir / "wbba_beystadium.bbmodel").write_text(json.dumps(bb_stadium, indent=2), encoding="utf-8")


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
            elements.append({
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
                "faces": {fn: {"uv": rect, "texture": 0} for fn, rect in f_uvs.items()},
                "type": "cube",
                "uuid": cid,
            })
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

    emblem_group = group("center_emblem", [0, 4.8, 0], bone_uuids["center_emblem"])
    top_group = group("top_layer", [0, 3.8, 0], bone_uuids["top_layer"] + [emblem_group])
    disc_group = group("weight_disc", [0, 2.55, 0], bone_uuids["weight_disc"])
    tip_group = group("performance_tip", [0, 1.0, 0], bone_uuids["performance_tip"])
    fx_group = group("effects", [0, 3.4, 0], [])
    root_group = group("root", [0, 0, 0], [tip_group, disc_group, top_group, fx_group])

    b64 = base64.b64encode(png_bytes).decode("ascii")
    return {
        "meta": {"format_version": "4.10", "model_format": "geckolib_model", "box_uv": False},
        "name": model_id,
        "model_identifier": f"geometry.{model_id}",
        "visible_box": [2, 1.5, 0],
        "resolution": {"width": TEX_SIZE, "height": TEX_SIZE},
        "elements": elements,
        "outliner": [root_group],
        "textures": [{
            "path": f"../../textures/{model_id}.png",
            "name": f"{model_id}.png",
            "folder": "entity",
            "namespace": MOD_ID,
            "id": "0",
            "visible": True,
            "mode": "bitmap",
            "saved": True,
            "uuid": det_uuid(f"{model_id}:tex:0"),
            "relative_path": f"../../textures/{model_id}.png",
            "source": f"data:image/png;base64,{b64}",
        }],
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
            geo_cube: dict[str, Any] = {
                "origin": [round(-tx, 3), round(fy, 3), round(fz, 3)],
                "size": [sx, sy, sz],
                "uv": {fn: {"uv": [r[0], r[1]], "uv_size": [r[2] - r[0], r[3] - r[1]]} for fn, r in f_uvs.items()},
            }
            if any(abs(a) > 1e-6 for a in (rx, ry, rz)):
                geo_cube["pivot"] = [round(-px, 3), round(py, 3), round(pz, 3)]
                geo_cube["rotation"] = [round(-rx, 3), round(-ry, 3), round(rz, 3)]
            out.append(geo_cube)
        return out

    geo_bones = [
        {"name": "root", "pivot": [0, 0, 0]},
        {"name": "performance_tip", "parent": "root", "pivot": [0, 1.0, 0], "cubes": convert_cubes(bones["performance_tip"])},
        {"name": "weight_disc", "parent": "root", "pivot": [0, 2.55, 0], "cubes": convert_cubes(bones["weight_disc"])},
        {"name": "top_layer", "parent": "root", "pivot": [0, 3.8, 0], "cubes": convert_cubes(bones["top_layer"])},
        {"name": "center_emblem", "parent": "top_layer", "pivot": [0, 4.8, 0], "cubes": convert_cubes(bones["center_emblem"])},
        {"name": "effects", "parent": "root", "pivot": [0, 3.4, 0]},
    ]
    return {
        "format_version": "1.12.0",
        "minecraft:geometry": [{
            "description": {
                "identifier": f"geometry.{spec['id']}",
                "texture_width": TEX_SIZE,
                "texture_height": TEX_SIZE,
                "visible_bounds_width": 2,
                "visible_bounds_height": 1.5,
                "visible_bounds_offset": [0, 0.5, 0],
            },
            "bones": geo_bones,
        }],
    }


def make_shared_animations() -> dict[str, Any]:
    return {
        "format_version": "1.8.0",
        "animations": {
            "animation.beyblade.idle": {"loop": True, "animation_length": 1.0, "bones": {"root": {"rotation": [0, 0, 0], "position": [0, 0, 0]}}},
            "animation.beyblade.launch": {
                "loop": False,
                "animation_length": 0.35,
                "bones": {"root": {"position": {"0.0": [0, 6, 0], "0.2": [0, 0, 0], "0.28": [0, 0.6, 0], "0.35": [0, 0, 0]}, "rotation": {"0.0": [8, 0, 0], "0.35": [0, -360, 0]}}},
            },
            "animation.beyblade.spin_right": {"loop": True, "animation_length": 0.25, "bones": {"root": {"rotation": {"0.0": [0, 0, 0], "0.25": [0, -360, 0]}}}},
            "animation.beyblade.spin_left": {"loop": True, "animation_length": 0.25, "bones": {"root": {"rotation": {"0.0": [0, 0, 0], "0.25": [0, 360, 0]}}}},
            "animation.beyblade.wobble": {
                "loop": True,
                "animation_length": 0.6,
                "bones": {"root": {"rotation": {"0.0": [12, 0, 0], "0.15": [0, -180, 12], "0.3": [-12, -360, 0], "0.45": [0, -540, -12], "0.6": [12, -720, 0]}}},
            },
            "animation.beyblade.hit_recoil": {
                "loop": False,
                "animation_length": 0.25,
                "bones": {
                    "root": {"rotation": {"0.0": [0, 0, 0], "0.08": [-16, -90, 10], "0.25": [0, -270, 0]}, "position": {"0.0": [0, 0, 0], "0.08": [0, 1.2, 0], "0.25": [0, 0, 0]}},
                    "top_layer": {"rotation": {"0.0": [0, 0, 0], "0.08": [0, 18, 0], "0.25": [0, 0, 0]}},
                },
            },
            "animation.beyblade.burst_split": {
                "loop": "hold_on_last_frame",
                "animation_length": 0.5,
                "bones": {
                    "top_layer": {"position": {"0.0": [0, 0, 0], "0.2": [3.5, 5.0, -2.0], "0.5": [6.5, -2.5, -3.5]}, "rotation": {"0.0": [0, 0, 0], "0.5": [72, 220, -48]}},
                    "weight_disc": {"position": {"0.0": [0, 0, 0], "0.2": [-3.0, 2.5, 2.5], "0.5": [-5.5, -1.8, 4.0]}, "rotation": {"0.0": [0, 0, 0], "0.5": [-55, -180, 40]}},
                    "performance_tip": {"position": {"0.0": [0, 0, 0], "0.25": [1.0, 1.0, 2.5], "0.5": [2.0, -0.3, 4.5]}, "rotation": {"0.0": [0, 0, 0], "0.5": [85, 90, 20]}},
                },
            },
            "animation.beyblade.stop": {
                "loop": "hold_on_last_frame",
                "animation_length": 0.4,
                "bones": {"root": {"rotation": {"0.0": [14, 0, 0], "0.4": [68, 25, 0]}, "position": {"0.0": [0, 0, 0], "0.4": [0, 0.8, 0]}}},
            },
            # === AUTHENTIC ANIME SPECIAL MOVE 3D ANIMATIONS ===
            "animation.beyblade.skill_rush": {
                "loop": True,
                "animation_length": 0.25,
                "bones": {
                    "root": {
                        "rotation": {"0.0": [18, 0, 0], "0.12": [14, -360, 10], "0.25": [18, -720, 0]},
                        "position": {"0.0": [0, 0.2, 0], "0.12": [0, 0.6, 0], "0.25": [0, 0.2, 0]},
                    },
                    "top_layer": {"rotation": {"0.0": [0, 0, 0], "0.12": [0, -25, 0], "0.25": [0, 0, 0]}},
                },
            },
            "animation.beyblade.skill_flash": {
                "loop": True,
                "animation_length": 0.3,
                "bones": {
                    "root": {
                        "rotation": {"0.0": [6, 0, 26], "0.15": [4, -540, 18], "0.3": [2, -1080, 0]},
                        "position": {"0.0": [0, 0.4, 0], "0.15": [0, 0.8, 0], "0.3": [0, 0.2, 0]},
                    },
                    "top_layer": {"position": {"0.0": [0, 0.4, 0], "0.3": [0, 0.2, 0]}},
                },
            },
            "animation.beyblade.skill_saber": {
                "loop": True,
                "animation_length": 0.3,
                "bones": {
                    "root": {
                        "rotation": {"0.0": [0, 0, 0], "0.08": [-6, -240, 6], "0.18": [8, -600, -4], "0.3": [0, -900, 0]},
                        "position": {"0.0": [0, 0, 0], "0.08": [0, 0.5, 0], "0.3": [0, 0.1, 0]},
                    },
                    "top_layer": {"position": {"0.0": [0, 0, 0], "0.15": [0, 0.6, 0], "0.3": [0, 0.2, 0]}},
                },
            },
            "animation.beyblade.skill_dragon_upper": {
                "loop": True,
                "animation_length": 0.35,
                "bones": {
                    "root": {
                        "rotation": {"0.0": [16, 0, -12], "0.18": [-22, 450, 10], "0.35": [-14, 900, 0]},
                        "position": {"0.0": [0, -0.2, 0], "0.18": [0, 2.2, 0], "0.35": [0, 0.4, 0]},
                    },
                    "top_layer": {"position": {"0.0": [0, 0, 0], "0.18": [0, 0.7, 0], "0.35": [0, 0.2, 0]}},
                },
            },
            "animation.beyblade.skill_scythe": {
                "loop": True,
                "animation_length": 0.28,
                "bones": {
                    "root": {
                        "rotation": {"0.0": [8, 0, -24], "0.14": [-6, -450, -22], "0.28": [8, -900, -24]},
                        "position": {"0.0": [0, 0.1, 0], "0.14": [0, 0.4, 0], "0.28": [0, 0.1, 0]},
                    },
                },
            },
            "animation.beyblade.skill_quake": {
                "loop": True,
                "animation_length": 0.35,
                "bones": {
                    "root": {
                        "rotation": {"0.0": [24, 0, 18], "0.16": [-24, -360, -18], "0.35": [24, -720, 18]},
                        "position": {"0.0": [0, 0, 0], "0.16": [0, 3.6, 0], "0.35": [0, 0, 0]},
                    },
                },
            },
            "animation.beyblade.skill_spring": {
                "loop": True,
                "animation_length": 0.35,
                "bones": {
                    "root": {
                        "rotation": {"0.0": [0, 0, 0], "0.12": [-10, -180, 0], "0.24": [14, -600, 0], "0.35": [0, -900, 0]},
                        "position": {"0.0": [0, 0, 0], "0.12": [0, -0.5, 0], "0.24": [0, 1.0, 0], "0.35": [0, 0.1, 0]},
                    },
                    "top_layer": {
                        "rotation": {"0.0": [0, 0, 0], "0.12": [0, 48, 0], "0.24": [0, -110, 0], "0.35": [0, 0, 0]},
                    },
                },
            },
            "animation.beyblade.skill_reboot": {
                "loop": True,
                "animation_length": 0.4,
                "bones": {
                    "root": {
                        "rotation": {"0.0": [0, 0, 0], "0.14": [0, -240, 0], "0.4": [4, -1320, 0]},
                        "position": {"0.0": [0, 0, 0], "0.14": [0, -0.6, 0], "0.26": [0, 1.4, 0], "0.4": [0, 0.3, 0]},
                    },
                    "performance_tip": {"position": {"0.0": [0, 0, 0], "0.14": [0, 0.75, 0], "0.4": [0, 0.55, 0]}},
                    "top_layer": {"position": {"0.0": [0, 0, 0], "0.26": [0, 0.7, 0], "0.4": [0, 0.4, 0]}},
                },
            },
            "animation.beyblade.skill_defend": {
                "loop": True,
                "animation_length": 0.25,
                "bones": {
                    "root": {
                        "rotation": {"0.0": [0, 0, 0], "0.25": [0, -540, 0]},
                        "position": {"0.0": [0, -0.35, 0], "0.25": [0, -0.35, 0]},
                    },
                },
            },
            # === AUTHENTIC ANIME DEFENSE SPECIAL MOVE 3D ANIMATIONS ===
            "animation.beyblade.skill_defend_chain": {
                "loop": True,
                "animation_length": 0.30,
                "bones": {
                    "root": {
                        "rotation": {"0.0": [0, 0, 0], "0.15": [0, -360, 0], "0.30": [0, -720, 0]},
                        "position": {"0.0": [0, -0.55, 0], "0.15": [0, -0.30, 0], "0.30": [0, -0.55, 0]},
                    },
                    "top_layer": {"position": {"0.0": [0, 0.15, 0], "0.15": [0, 0.45, 0], "0.30": [0, 0.15, 0]}},
                },
            },
            "animation.beyblade.skill_defend_roller": {
                "loop": True,
                "animation_length": 0.25,
                "bones": {
                    "root": {
                        "rotation": {"0.0": [0, 0, 0], "0.25": [0, -720, 0]},
                        "position": {"0.0": [0, -0.20, 0], "0.25": [0, -0.20, 0]},
                    },
                    "top_layer": {"rotation": {"0.0": [0, 0, 0], "0.25": [0, 360, 0]}},
                },
            },
            "animation.beyblade.skill_defend_cyclone": {
                "loop": True,
                "animation_length": 0.32,
                "bones": {
                    "root": {
                        "rotation": {"0.0": [0, 0, 0], "0.16": [6, -420, -6], "0.32": [0, -840, 0]},
                        "position": {"0.0": [0, 0.0, 0], "0.16": [0, 0.85, 0], "0.32": [0, 0.25, 0]},
                    },
                    "top_layer": {"position": {"0.0": [0, 0.4, 0], "0.16": [0, 1.35, 0], "0.32": [0, 0.65, 0]}},
                },
            },
            "animation.beyblade.skill_defend_lock": {
                "loop": True,
                "animation_length": 0.28,
                "bones": {
                    "root": {
                        "rotation": {"0.0": [0, 0, 0], "0.28": [0, 600, 0]},
                        "position": {"0.0": [0, -0.65, 0], "0.28": [0, -0.65, 0]},
                    },
                    "top_layer": {"position": {"0.0": [0, -0.25, 0], "0.28": [0, -0.25, 0]}},
                },
            },
            "animation.beyblade.skill_defend_armor": {
                "loop": True,
                "animation_length": 0.35,
                "bones": {
                    "root": {
                        "rotation": {"0.0": [0, 0, 0], "0.14": [4, -360, 0], "0.35": [0, -960, 0]},
                        "position": {"0.0": [0, -0.2, 0], "0.14": [0, 0.9, 0], "0.35": [0, 0.1, 0]},
                    },
                    "top_layer": {
                        "position": {"0.0": [0, 0.0, 0], "0.14": [0, 1.65, 0], "0.35": [0, 0.35, 0]},
                        "rotation": {"0.0": [0, 0, 0], "0.14": [0, -90, 0], "0.35": [0, 0, 0]},
                    },
                },
            },
            "animation.beyblade.skill_defend_anchor": {
                "loop": True,
                "animation_length": 0.25,
                "bones": {
                    "root": {
                        "rotation": {"0.0": [0, 0, 0], "0.25": [0, -480, 0]},
                        "position": {"0.0": [0, -0.75, 0], "0.25": [0, -0.75, 0]},
                    },
                    "performance_tip": {"position": {"0.0": [0, -0.25, 0], "0.25": [0, -0.25, 0]}},
                },
            },
            "animation.beyblade.skill_evade": {
                "loop": True,
                "animation_length": 0.25,
                "bones": {
                    "root": {
                        "rotation": {"0.0": [0, 0, 28], "0.25": [0, -720, 28]},
                        "position": {"0.0": [0, 0.5, 0], "0.25": [0, 0.5, 0]},
                    },
                },
            },
            # === REAL-TIME TIMING, STAMINA SPIN-STEAL & BALANCE MODE-SHIFT ANIME ANIMATIONS ===
            "animation.beyblade.windup_coil": {
                "loop": True,
                "animation_length": 0.20,
                "bones": {
                    "root": {
                        "rotation": {"0.0": [-10, 0, 0], "0.10": [-14, -180, 0], "0.20": [-10, -360, 0]},
                        "position": {"0.0": [0, -0.45, 0], "0.10": [0, -0.65, 0], "0.20": [0, -0.45, 0]},
                    },
                    "top_layer": {
                        "position": {"0.0": [0, 0.35, 0], "0.10": [0, 0.75, 0], "0.20": [0, 0.35, 0]},
                    },
                },
            },
            "animation.beyblade.just_parry": {
                "loop": False,
                "animation_length": 0.25,
                "bones": {
                    "root": {
                        "rotation": {"0.0": [0, 0, 0], "0.10": [0, -480, 0], "0.25": [0, -1080, 0]},
                        "position": {"0.0": [0, -0.4, 0], "0.10": [0, 0.9, 0], "0.25": [0, 0.0, 0]},
                    },
                    "top_layer": {"position": {"0.0": [0, 0.1, 0], "0.10": [0, 0.85, 0], "0.25": [0, 0.2, 0]}},
                },
            },
            "animation.beyblade.stagger_tilt": {
                "loop": True,
                "animation_length": 0.36,
                "bones": {
                    "root": {
                        "rotation": {"0.0": [22, 0, 16], "0.12": [-18, -120, 22], "0.24": [-22, -240, -18], "0.36": [22, -360, 16]},
                        "position": {"0.0": [0, 0.2, 0], "0.18": [0, 0.6, 0], "0.36": [0, 0.2, 0]},
                    },
                },
            },
            "animation.beyblade.skill_spin_steal": {
                "loop": True,
                "animation_length": 0.26,
                "bones": {
                    "root": {
                        "rotation": {"0.0": [4, 0, -10], "0.13": [-4, 480, 10], "0.26": [4, 960, -10]},
                        "position": {"0.0": [0, 0.15, 0], "0.13": [0, 0.45, 0], "0.26": [0, 0.15, 0]},
                    },
                    "top_layer": {"position": {"0.0": [0, 0.2, 0], "0.13": [0, 0.5, 0], "0.26": [0, 0.2, 0]}},
                },
            },
            "animation.beyblade.skill_balance_shift": {
                "loop": True,
                "animation_length": 0.32,
                "bones": {
                    "root": {
                        "rotation": {"0.0": [10, 0, -12], "0.16": [-10, -540, 12], "0.32": [10, -1080, -12]},
                        "position": {"0.0": [0, 0.0, 0], "0.16": [0, 1.1, 0], "0.32": [0, 0.2, 0]},
                    },
                    "top_layer": {"position": {"0.0": [0, 0.2, 0], "0.16": [0, 0.75, 0], "0.32": [0, 0.2, 0]}},
                    "weight_disc": {"position": {"0.0": [0, 0.0, 0], "0.16": [0, 0.35, 0], "0.32": [0, 0.0, 0]}},
                },
            },
        },
    }


ALL_ATTACK_ROSTER: list[dict[str, Any]] = [
    # === SEASON 1 SINGLE LAYER (5) ===
    {"id": "valkyrie_wing_accel", "display_name": "Valkyrie Wing Accel", "hasbro_name": "Valtryek Wing Accel", "blader": "Valt Aoi", "series": "Beyblade Burst", "system": "single_layer", "spin": "right", "layer": "Valkyrie", "disc": "wing", "frame": None, "driver": "accel", "emblem": "valkyrie", "stats": {"attack": 8, "burst": 7, "defense": 2, "weight": 4, "agility": 9, "stamina": 3}, "palette": {"primary": "#1E58D4", "accent": "#4FD6FF", "edge": "#F4C430", "eye": "#E02E38", "metal": "#B8C0CC", "driver_body": "#1C62E0", "driver_tip": "#D93838", "core": "#132B66", "highlight": "#FFF2A6"}},
    {"id": "deathscyther_oval_accel", "display_name": "Deathscyther Oval Accel", "hasbro_name": "Doomscizor Oval Accel", "blader": "Daigo Kurogami", "series": "Beyblade Burst", "system": "single_layer", "spin": "right", "layer": "Deathscyther", "disc": "oval", "frame": None, "driver": "accel", "emblem": "deathscyther", "stats": {"attack": 7, "burst": 6, "defense": 3, "weight": 4, "agility": 8, "stamina": 5}, "palette": {"primary": "#262034", "accent": "#7C42C8", "edge": "#9AF042", "metal": "#AEB6C2", "driver_body": "#241E30", "driver_tip": "#743AC0", "core": "#15111E", "highlight": "#D7FF9E"}},
    {"id": "odin_central_blow", "display_name": "Odin Central Blow", "hasbro_name": "Odax Central Blow", "blader": "Orochi Ginba", "series": "Beyblade Burst", "system": "single_layer", "spin": "right", "layer": "Odin", "disc": "central", "frame": None, "driver": "blow", "emblem": "odin", "stats": {"attack": 7, "burst": 7, "defense": 3, "weight": 5, "agility": 8, "stamina": 4}, "palette": {"primary": "#204084", "accent": "#3CB8DA", "edge": "#E8D46B", "metal": "#BEC6D0", "driver_body": "#244A94", "driver_tip": "#34ACC8", "core": "#14254A", "highlight": "#F4F9FF"}},
    {"id": "minoboros_oval_quake", "display_name": "Minoboros Oval Quake", "hasbro_name": "Minoboros Oval Quake", "blader": "Season 1 Single Layer", "series": "Beyblade Burst", "system": "single_layer", "spin": "right", "layer": "Minoboros", "disc": "oval", "frame": None, "driver": "quake", "emblem": "minoboros", "stats": {"attack": 8, "burst": 7, "defense": 2, "weight": 4, "agility": 9, "stamina": 2}, "palette": {"primary": "#BC2B2B", "accent": "#EE7F2D", "edge": "#E2B84A", "metal": "#A8B0BC", "driver_body": "#9E2828", "driver_tip": "#E86E28", "core": "#3E1A1C", "highlight": "#FFE08A"}},
    {"id": "xcalibur_force_xtreme", "display_name": "Xcalibur Force Xtreme", "hasbro_name": "Xcalius Force Xtreme", "blader": "Xander Shakadera", "series": "Beyblade Burst", "system": "single_layer", "spin": "right", "layer": "Xcalibur", "disc": "force", "frame": None, "driver": "xtreme", "emblem": "xcalibur", "metal_edge": True, "stats": {"attack": 9, "burst": 9, "defense": 2, "weight": 6, "agility": 8, "stamina": 2}, "palette": {"primary": "#C92432", "accent": "#F0BE32", "edge": "#D8E0EA", "eye": "#E62C3C", "metal": "#B6BFC9", "driver_body": "#B8222E", "driver_tip": "#D93232", "core": "#4E1824", "highlight": "#FFFFFF"}},
    {"id": "amaterios_aero_assault", "display_name": "Amaterios Aero Assault", "hasbro_name": "Amaterios Aero Assault", "blader": "Rare Single Layer", "series": "Beyblade Burst", "system": "single_layer", "spin": "right", "layer": "Amaterios", "disc": "aero", "frame": None, "driver": "assault", "emblem": "amaterios", "stats": {"attack": 9, "burst": 8, "defense": 2, "weight": 5, "agility": 9, "stamina": 3}, "palette": {"primary": "#F2F5FA", "accent": "#F4C22C", "edge": "#FF981A", "eye": "#E82C3C", "metal": "#C4CCD8", "driver_body": "#E8EEF5", "driver_tip": "#F4B824", "core": "#5A2814", "highlight": "#FFFFFF"}},
    # === SEASON 1 DUAL LAYER (8) ===
    {"id": "victory_valkyrie_boost_variable", "display_name": "Victory Valkyrie Boost Variable", "hasbro_name": "Victory Valtryek V2 Boost Variable", "blader": "Valt Aoi", "series": "Beyblade Burst", "system": "dual_layer", "spin": "right", "layer": "Victory Valkyrie", "disc": "boost", "frame": None, "driver": "variable", "emblem": "valkyrie", "stats": {"attack": 9, "burst": 8, "defense": 2, "weight": 6, "agility": 10, "stamina": 3}, "palette": {"primary": "#1A50CA", "accent": "#46D6FC", "edge": "#F5C834", "eye": "#E22D3A", "metal": "#BFC7D4", "driver_body": "#1C56D6", "driver_tip": "#E23838", "core": "#122662", "highlight": "#FFF4B0"}},
    {"id": "dark_deathscyther_force_jaggy", "display_name": "Dark Deathscyther Force Jaggy", "hasbro_name": "Dark Doomscizor D2 Force Jaggy", "blader": "Daigo Kurogami", "series": "Beyblade Burst", "system": "dual_layer", "spin": "right", "layer": "Dark Deathscyther", "disc": "force", "frame": None, "driver": "jaggy", "emblem": "deathscyther", "stats": {"attack": 8, "burst": 7, "defense": 5, "weight": 6, "agility": 8, "stamina": 6}, "palette": {"primary": "#201C2A", "accent": "#8438CA", "edge": "#E0386E", "metal": "#A8B0BE", "driver_body": "#2A2438", "driver_tip": "#9040DA", "core": "#14101D", "highlight": "#F5A8FF"}},
    {"id": "obelisk_odin_triple_xtreme", "display_name": "Obelisk Odin Triple Xtreme", "hasbro_name": "Obelisk Odax O2 Triple Xtreme", "blader": "Orochi Ginba", "series": "Beyblade Burst", "system": "dual_layer", "spin": "right", "layer": "Obelisk Odin", "disc": "triple", "frame": None, "driver": "xtreme", "emblem": "odin", "stats": {"attack": 9, "burst": 8, "defense": 3, "weight": 6, "agility": 9, "stamina": 3}, "palette": {"primary": "#1E4292", "accent": "#32C6C6", "edge": "#EED05E", "metal": "#C0C8D4", "driver_body": "#2250A2", "driver_tip": "#2BB6B6", "core": "#132854", "highlight": "#F2FFFF"}},
    {"id": "xeno_xcalibur_magnum_impact", "display_name": "Xeno Xcalibur Magnum Impact", "hasbro_name": "Xeno Xcalius X2 Magnum Impact", "blader": "Xander Shakadera", "series": "Beyblade Burst", "system": "dual_layer", "spin": "right", "layer": "Xeno Xcalibur", "disc": "magnum", "frame": None, "driver": "impact", "emblem": "xcalibur", "metal_edge": True, "stats": {"attack": 10, "burst": 10, "defense": 2, "weight": 8, "agility": 8, "stamina": 2}, "palette": {"primary": "#BE202E", "accent": "#F2C034", "edge": "#DCE4EE", "eye": "#E42838", "metal": "#B0B9C6", "driver_body": "#A81E2A", "driver_tip": "#DC3434", "core": "#44151E", "highlight": "#FFFFFF"}},
    {"id": "mad_minoboros_quarter_quake", "display_name": "Mad Minoboros Quarter Quake", "hasbro_name": "Mad Minoboros M2 Quarter Quake", "blader": "Season 1 Dual Layer", "series": "Beyblade Burst", "system": "dual_layer", "spin": "right", "layer": "Mad Minoboros", "disc": "quarter", "frame": None, "driver": "quake", "emblem": "minoboros", "stats": {"attack": 9, "burst": 8, "defense": 2, "weight": 6, "agility": 9, "stamina": 2}, "palette": {"primary": "#C42828", "accent": "#EE8C2B", "edge": "#E6BE4C", "metal": "#A5AEBA", "driver_body": "#922424", "driver_tip": "#EA7E24", "core": "#361A1E", "highlight": "#FFE89E"}},
    {"id": "beast_behemoth_heavy_hold", "display_name": "Beast Behemoth Heavy Hold", "hasbro_name": "Beast Betromoth B2 Heavy Hold", "blader": "Ben Azuki", "series": "Beyblade Burst", "system": "dual_layer", "spin": "right", "layer": "Beast Behemoth", "disc": "heavy", "frame": None, "driver": "hold", "emblem": "behemoth", "stats": {"attack": 8, "burst": 8, "defense": 4, "weight": 8, "agility": 7, "stamina": 4}, "palette": {"primary": "#802036", "accent": "#E66A2A", "edge": "#EEB83E", "metal": "#9FA7B5", "driver_body": "#521E2E", "driver_tip": "#D85C26", "core": "#2C1622", "highlight": "#FFE38E"}},
    {"id": "fang_fenrir_boost_jaggy", "display_name": "Fang Fenrir Boost Jaggy", "hasbro_name": "Fengriff F2 Boost Jaggy", "blader": "Season 1 Dual Layer", "series": "Beyblade Burst", "system": "dual_layer", "spin": "right", "layer": "Fang Fenrir", "disc": "boost", "frame": None, "driver": "jaggy", "emblem": "fenrir", "stats": {"attack": 9, "burst": 8, "defense": 3, "weight": 6, "agility": 9, "stamina": 3}, "palette": {"primary": "#262834", "accent": "#D8263C", "edge": "#DCE4F0", "eye": "#F4C230", "metal": "#B6C0CC", "driver_body": "#242632", "driver_tip": "#D8283E", "core": "#18141E", "highlight": "#FFFFFF"}},
    {"id": "lost_longinus_nine_spiral", "display_name": "Lost Longinus Nine Spiral", "hasbro_name": "Lost Luinor L2 Nine Spiral", "blader": "Lui Shirosagi", "series": "Beyblade Burst", "system": "dual_layer", "spin": "left", "layer": "Lost Longinus", "disc": "nine", "frame": None, "driver": "spiral", "emblem": "longinus", "metal_edge": True, "stats": {"attack": 10, "burst": 9, "defense": 3, "weight": 9, "agility": 9, "stamina": 3}, "palette": {"primary": "#E4ECF5", "accent": "#4AD0F2", "edge": "#D42C48", "eye": "#E6223C", "layer_metal": "#C8D2DE", "metal": "#B8C2D0", "driver_body": "#36B8DE", "driver_tip": "#E4F0FC", "core": "#D42C48", "highlight": "#FFFFFF"}},
    {"id": "dragoon_storm_wing_xtreme", "display_name": "Dragoon Storm Wing Xtreme", "hasbro_name": "Dragoon Storm Wing Xtreme", "blader": "Tyson Granger (Burst Remake)", "series": "Beyblade Burst", "system": "dual_layer", "spin": "left", "layer": "Dragoon Storm", "disc": "wing", "frame": None, "driver": "xtreme", "emblem": "dragoon", "stats": {"health": 6, "attack": 10, "defense": 4, "stamina": 3, "speed": 10, "burst": 9, "weight": 7}, "palette": {"primary": "#EEF4FA", "accent": "#1868E0", "edge": "#E62238", "eye": "#FFE234", "metal": "#C2CAD8", "driver_body": "#1A5EC8", "driver_tip": "#E62238", "core": "#123478", "highlight": "#FFFFFF"}},
    # === SEASON 2 EVOLUTION / GOD LAYER (8) ===
    {"id": "god_valkyrie_6vortex_reboot", "display_name": "God Valkyrie 6Vortex Reboot", "hasbro_name": "Genesis Valtryek V3 6Vortex Reboot", "blader": "Valt Aoi", "series": "Beyblade Burst Evolution", "system": "god_layer", "spin": "right", "layer": "God Valkyrie", "disc": "6", "frame": "vortex", "driver": "reboot", "emblem": "valkyrie", "stats": {"attack": 10, "burst": 9, "defense": 3, "weight": 7, "agility": 9, "stamina": 4}, "palette": {"primary": "#1A52CE", "accent": "#44D8FF", "edge": "#F2C430", "eye": "#E22E3C", "frame": "#F06424", "metal": "#BCC4D0", "driver_body": "#E8EEF5", "driver_tip": "#E23434", "core": "#12265E", "highlight": "#FFF4A8"}},
    {"id": "strike_god_valkyrie_6vortex_ultimate_reboot", "display_name": "Strike God Valkyrie 6Vortex Ultimate Reboot", "hasbro_name": "Strike Valtryek V3 6Vortex Ultimate Reboot", "blader": "Valt Aoi", "series": "Beyblade Burst Evolution", "system": "god_layer", "spin": "right", "layer": "Strike God Valkyrie", "disc": "6", "frame": "vortex", "driver": "ultimate_reboot", "emblem": "valkyrie", "stats": {"attack": 11, "burst": 10, "defense": 3, "weight": 8, "agility": 10, "stamina": 4}, "palette": {"primary": "#1748BE", "accent": "#DE2E3C", "edge": "#F7CA36", "eye": "#FFF08A", "frame": "#F06424", "metal": "#C0C8D4", "driver_body": "#1B56D8", "driver_tip": "#E62E34", "core": "#112258", "highlight": "#FFF6B8"}},
    {"id": "killer_deathscyther_2vortex_hunter", "display_name": "Killer Deathscyther 2Vortex Hunter", "hasbro_name": "Krusher Doomscizor D3 2Vortex Hunter", "blader": "Daigo Kurogami", "series": "Beyblade Burst Evolution", "system": "god_layer", "spin": "right", "layer": "Killer Deathscyther", "disc": "2", "frame": "vortex", "driver": "hunter", "emblem": "deathscyther", "stats": {"attack": 9, "burst": 8, "defense": 4, "weight": 7, "agility": 9, "stamina": 5}, "palette": {"primary": "#211D2C", "accent": "#8236CC", "edge": "#A6F038", "frame": "#7E32C4", "metal": "#AEB6C2", "driver_body": "#1C1826", "driver_tip": "#8C38D8", "core": "#13101B", "highlight": "#E0FFA8"}},
    {"id": "sieg_xcalibur_1_iron", "display_name": "Sieg Xcalibur 1 Iron", "hasbro_name": "Surge Xcalius X3 1 Iron", "blader": "Xander Shakadera", "series": "Beyblade Burst Evolution", "system": "god_layer", "spin": "right", "layer": "Sieg Xcalibur", "disc": "1", "frame": None, "driver": "iron", "emblem": "xcalibur", "metal_edge": True, "stats": {"attack": 11, "burst": 11, "defense": 3, "weight": 9, "agility": 8, "stamina": 3}, "palette": {"primary": "#C82032", "accent": "#1E58C8", "edge": "#F4C230", "eye": "#F4C230", "layer_metal": "#DCE4EE", "metal": "#B8C2D0", "driver_body": "#B81E2E", "driver_tip": "#C4CCD8", "core": "#481420", "highlight": "#FFFFFF"}},
    {"id": "nightmare_longinus_destroy", "display_name": "Nightmare Longinus Destroy", "hasbro_name": "Nightmare Luinor L3 Destroy", "blader": "Lui Shirosagi", "series": "Beyblade Burst Evolution", "system": "god_layer", "spin": "left", "layer": "Nightmare Longinus", "disc": "integrated", "frame": None, "driver": "destroy", "emblem": "longinus", "metal_edge": True, "stats": {"attack": 11, "burst": 10, "defense": 4, "weight": 11, "agility": 9, "stamina": 4}, "palette": {"primary": "#E6EEF8", "accent": "#38C8F2", "edge": "#E8B93A", "eye": "#E6223C", "layer_metal": "#CCD6E4", "metal": "#BCC6D4", "driver_body": "#1D56B8", "driver_tip": "#42CCF5", "core": "#D82442", "highlight": "#FFFFFF"}},
    {"id": "twin_nemesis_3hit_ultimate_reboot", "display_name": "Twin Nemesis 3Hit Ultimate Reboot", "hasbro_name": "Twin Noctemis N3 3Hit Ultimate Reboot", "blader": "Norman Tarver", "series": "Beyblade Burst Evolution", "system": "god_layer", "spin": "right", "layer": "Twin Nemesis", "disc": "3", "frame": "hit", "driver": "ultimate_reboot", "emblem": "nemesis", "stats": {"attack": 10, "burst": 9, "defense": 4, "weight": 8, "agility": 8, "stamina": 4}, "palette": {"primary": "#2C1E42", "accent": "#C82444", "edge": "#E8B838", "frame": "#B8203E", "metal": "#A8B0BE", "driver_body": "#241838", "driver_tip": "#D42A48", "core": "#181026", "highlight": "#FFE294"}},
    {"id": "beat_kukulcan_7under_hunter", "display_name": "Beat Kukulcan 7Under Hunter", "hasbro_name": "Beat Kukulcan K3 7Under Hunter", "blader": "Kurt Baratier", "series": "Beyblade Burst Evolution", "system": "god_layer", "spin": "right", "layer": "Beat Kukulcan", "disc": "7", "frame": "under", "driver": "hunter", "emblem": "kukulcan", "stats": {"attack": 10, "burst": 9, "defense": 4, "weight": 8, "agility": 9, "stamina": 4}, "palette": {"primary": "#1C7A52", "accent": "#D62B3C", "edge": "#F0C234", "frame": "#189462", "metal": "#B4BCC8", "driver_body": "#165C3E", "driver_tip": "#D42E3E", "core": "#103B28", "highlight": "#FFF0A6"}},
    {"id": "shining_amaterios_3_destroy", "display_name": "Shining Amaterios 3 Destroy'", "hasbro_name": "Shining Amaterios A3 3 Destroy'", "blader": "Rare God Layer", "series": "Beyblade Burst Evolution", "system": "god_layer", "spin": "right", "layer": "Shining Amaterios", "disc": "3", "frame": None, "driver": "destroy", "emblem": "amaterios", "stats": {"attack": 11, "burst": 10, "defense": 3, "weight": 9, "agility": 9, "stamina": 4}, "palette": {"primary": "#F6F8FC", "accent": "#F8C828", "edge": "#E82C3C", "eye": "#FF4824", "metal": "#C8D0DC", "driver_body": "#F4C428", "driver_tip": "#E82A38", "core": "#5A1818", "highlight": "#FFFFFF"}},
    {"id": "dragoon_fantom_gravity_variable", "display_name": "Dragoon Fantom Gravity Variable", "hasbro_name": "Dragoon Fantom Gravity Variable", "blader": "Tyson Granger (Burst Remake)", "series": "Beyblade Burst Evolution", "system": "god_layer", "spin": "left", "layer": "Dragoon Fantom", "disc": "gravity", "frame": None, "driver": "variable", "emblem": "dragoon", "stats": {"health": 7, "attack": 11, "defense": 4, "stamina": 4, "speed": 10, "burst": 10, "weight": 9}, "palette": {"primary": "#F2F6FC", "accent": "#1874EC", "edge": "#F4C830", "eye": "#E62038", "metal": "#C4CCD8", "driver_body": "#1662CC", "driver_tip": "#E82838", "core": "#103274", "highlight": "#FFFFFF"}},
    # === SEASON 3 TURBO / CHO-Z LAYER (9) ===
    {"id": "winning_valkyrie_12_volcanic", "display_name": "Winning Valkyrie 12 Volcanic", "hasbro_name": "Wonder Valtryek V4 12 Volcanic", "blader": "Valt Aoi", "series": "Beyblade Burst Turbo", "system": "cho_z", "spin": "right", "layer": "Winning Valkyrie", "disc": "12", "frame": None, "driver": "volcanic", "emblem": "valkyrie", "metal_edge": True, "stats": {"attack": 11, "burst": 10, "defense": 3, "weight": 10, "agility": 10, "stamina": 3}, "palette": {"primary": "#1C56D6", "accent": "#DF2C3C", "edge": "#F6C832", "eye": "#DF2C3C", "layer_metal": "#D6E0EC", "metal": "#B8C2CE", "driver_body": "#E23438", "driver_tip": "#F07038", "core": "#122966", "highlight": "#FFF6B8"}},
    {"id": "bloody_longinus_13_jolt", "display_name": "Bloody Longinus 13 Jolt", "hasbro_name": "Brutal Luinor L4 13 Jolt", "blader": "Lui Shirosagi", "series": "Beyblade Burst Turbo", "system": "cho_z", "spin": "left", "layer": "Bloody Longinus", "disc": "13", "frame": None, "driver": "jolt", "emblem": "longinus", "metal_edge": True, "stats": {"attack": 12, "burst": 11, "defense": 4, "weight": 11, "agility": 10, "stamina": 3}, "palette": {"primary": "#EBF2FA", "accent": "#D82442", "edge": "#40CCF4", "eye": "#E61E3C", "layer_metal": "#D2DCE8", "metal": "#BAC4D2", "driver_body": "#2466CC", "driver_tip": "#DF2844", "core": "#C81E3C", "highlight": "#FFFFFF"}},
    {"id": "vise_leopard_12lift_destroy", "display_name": "Vise Leopard 12Lift Destroy", "hasbro_name": "Vise Leopard L4 12Lift Destroy", "blader": "Laban Vanot", "series": "Beyblade Burst Turbo", "system": "cho_z", "spin": "right", "layer": "Vise Leopard", "disc": "12", "frame": "lift", "driver": "destroy", "emblem": "leopard", "stats": {"attack": 10, "burst": 10, "defense": 5, "weight": 10, "agility": 8, "stamina": 5}, "palette": {"primary": "#26232C", "accent": "#F0A824", "edge": "#D62E3E", "frame": "#E8981E", "layer_metal": "#CCD4E0", "metal": "#AEB6C4", "driver_body": "#24202A", "driver_tip": "#EEA622", "core": "#1A161E", "highlight": "#FFF0A0"}},
    {"id": "buster_xcalibur_1dash_sword", "display_name": "Buster Xcalibur 1' Sword", "hasbro_name": "Breaker Xcalius X4 1' Sword", "blader": "Xander Shakadera", "series": "Beyblade Burst Turbo", "system": "cho_z", "spin": "right", "layer": "Buster Xcalibur", "disc": "1dash", "frame": None, "driver": "sword", "emblem": "xcalibur", "metal_edge": True, "stats": {"attack": 12, "burst": 12, "defense": 2, "weight": 11, "agility": 9, "stamina": 2}, "palette": {"primary": "#C81C2E", "accent": "#1E52C4", "edge": "#F5C430", "eye": "#E62838", "layer_metal": "#DCE4F0", "metal": "#B8C2D0", "driver_body": "#C81E2E", "driver_tip": "#F0B828", "core": "#46121C", "highlight": "#FFFFFF"}},
    {"id": "cho_z_valkyrie_zenith_evolution", "display_name": "Cho-Z Valkyrie Zenith Evolution", "hasbro_name": "Turbo Valtryek V5 Zenith Evolution", "blader": "Valt Aoi", "series": "Beyblade Burst Turbo", "system": "cho_z", "spin": "right", "layer": "Cho-Z Valkyrie", "disc": "zenith", "frame": None, "driver": "evolution", "emblem": "valkyrie", "metal_edge": True, "stats": {"attack": 12, "burst": 11, "defense": 5, "weight": 12, "agility": 10, "stamina": 5}, "palette": {"primary": "#164CC8", "accent": "#E02C3C", "edge": "#F8CA34", "eye": "#F8CA34", "frame": "#DE2C3C", "layer_metal": "#D6E0EC", "metal": "#BAC4D2", "driver_body": "#1C56D6", "driver_tip": "#E43038", "core": "#10245C", "highlight": "#FFF8C0"}},
    {"id": "left_apollos_12meteor_sword", "display_name": "Left Apollos 12Meteor Sword", "hasbro_name": "Left Astro A4 12Meteor Sword", "blader": "Evel / Eclipse Duo", "series": "Beyblade Burst Turbo", "system": "cho_z", "spin": "left", "layer": "Left Apollos", "disc": "12", "frame": "meteor", "driver": "sword", "emblem": "apollos", "stats": {"attack": 10, "burst": 9, "defense": 4, "weight": 10, "agility": 9, "stamina": 4}, "palette": {"primary": "#F2F4F8", "accent": "#F06E22", "edge": "#F4C22C", "frame": "#EE8A24", "layer_metal": "#DCE4EE", "metal": "#BEC6D2", "driver_body": "#E88222", "driver_tip": "#F4C430", "core": "#7A3414", "highlight": "#FFFFFF"}},
    {"id": "right_artemis_12meteor_sword", "display_name": "Right Artemis 12Meteor Sword", "hasbro_name": "Right Artemis A4 12Meteor Sword", "blader": "Evel / Eclipse Duo", "series": "Beyblade Burst Turbo", "system": "cho_z", "spin": "right", "layer": "Right Artemis", "disc": "12", "frame": "meteor", "driver": "sword", "emblem": "artemis", "metal_edge": True, "stats": {"attack": 10, "burst": 9, "defense": 4, "weight": 10, "agility": 9, "stamina": 4}, "palette": {"primary": "#1E2B68", "accent": "#3CCCF0", "edge": "#C8D6E8", "frame": "#32BCE4", "layer_metal": "#D2DCE8", "metal": "#B8C2D0", "driver_body": "#24347A", "driver_tip": "#42D0F4", "core": "#121A42", "highlight": "#F4FFFF"}},
    {"id": "duo_eclipse_12meteor_sword", "display_name": "Duo Eclipse 12Meteor Sword", "hasbro_name": "Duo Eclipse E4 12Meteor Sword", "blader": "Eclipse Twins", "series": "Beyblade Burst Turbo", "system": "cho_z", "spin": "right", "layer": "Duo Eclipse", "disc": "12", "frame": "meteor", "driver": "sword", "emblem": "eclipse", "metal_edge": True, "stats": {"attack": 11, "burst": 10, "defense": 4, "weight": 11, "agility": 9, "stamina": 4}, "palette": {"primary": "#1E2B68", "accent": "#F06E22", "edge": "#F6C832", "frame": "#42C8F0", "layer_metal": "#D8E4F2", "metal": "#BCC6D4", "driver_body": "#28367A", "driver_tip": "#F4C22C", "core": "#181E42", "highlight": "#FFFFFF"}},
    {"id": "shadow_amaterios_0_xtreme", "display_name": "Shadow Amaterios 0 Xtreme'", "hasbro_name": "Shadow Amaterios A4 0 Xtreme'", "blader": "Rare Cho-Z Layer", "series": "Beyblade Burst Turbo", "system": "cho_z", "spin": "right", "layer": "Shadow Amaterios", "disc": "0", "frame": None, "driver": "xtreme", "emblem": "amaterios", "metal_edge": True, "stats": {"attack": 12, "burst": 11, "defense": 3, "weight": 11, "agility": 10, "stamina": 3}, "palette": {"primary": "#181620", "accent": "#D81834", "edge": "#F4C22C", "eye": "#FF1E3C", "layer_metal": "#C8D0DC", "metal": "#AEB6C4", "driver_body": "#1C1824", "driver_tip": "#E61E38", "core": "#100E16", "highlight": "#FFE88A"}},
    {"id": "ogre_1_jaggy", "display_name": "Ogre 1 Jaggy", "hasbro_name": "Ogre O4 1 Jaggy-S", "blader": "Turbo Attack", "series": "Beyblade Burst Turbo", "system": "cho_z", "spin": "right", "layer": "Ogre", "disc": "1", "frame": None, "driver": "jaggy", "emblem": "ogre", "metal_edge": True, "stats": {"health": 7, "attack": 11, "defense": 5, "stamina": 4, "speed": 10, "burst": 10, "weight": 10}, "palette": {"primary": "#C42218", "accent": "#28222C", "edge": "#F6C42C", "eye": "#FFEA38", "layer_metal": "#C8D0DC", "metal": "#B4BCC8", "driver_body": "#A61C14", "driver_tip": "#F4C028", "core": "#58100C", "highlight": "#FFF2A8"}},
    {"id": "tyros_2_press", "display_name": "Tyros 2 Press", "hasbro_name": "Tyros T4 2 Press-S", "blader": "Turbo Attack", "series": "Beyblade Burst Turbo", "system": "cho_z", "spin": "right", "layer": "Tyros", "disc": "2", "frame": None, "driver": "press", "emblem": "tyros", "metal_edge": True, "stats": {"health": 8, "attack": 11, "defense": 5, "stamina": 4, "speed": 10, "burst": 10, "weight": 11}, "palette": {"primary": "#B81E30", "accent": "#38D438", "edge": "#F6D438", "eye": "#FFE638", "layer_metal": "#CCD4E0", "metal": "#B8C0CE", "driver_body": "#981828", "driver_tip": "#42DE40", "core": "#52101A", "highlight": "#FFFFFF"}},
]

ALL_ROSTER = ALL_ATTACK_ROSTER + ALL_DEFENSE_ROSTER + ALL_STAMINA_ROSTER + ALL_BALANCE_ROSTER
S1_ATTACK_ROSTER = ALL_ROSTER


SYS_DIR = {
    "single_layer": "burst_single_layer",
    "dual_layer": "burst_dual_layer",
    "god_layer": "evolution_god",
    "cho_z": "turbo_cho_z",
}


def validate_outputs(catalog: list[dict[str, Any]], anim_data: dict[str, Any]) -> None:
    expected_bones = {"root", "performance_tip", "weight_disc", "top_layer", "center_emblem", "effects"}
    assert len(catalog) == len(ALL_ROSTER), f"Expected {len(ALL_ROSTER)}, got {len(catalog)}"
    for entry in catalog:
        mid = entry["id"]
        era = SYS_DIR[entry["system"]]
        for p in (
            ART_BB / "beyblades" / era / mid / f"{mid}.bbmodel",
            MOD_ASSETS / "geo" / f"{mid}.geo.json",
            MOD_ASSETS / "textures" / "entity" / f"{mid}.png",
            MOD_ASSETS / "textures" / "item" / f"{mid}.png",
            MOD_ASSETS / "models" / "item" / f"{mid}.json",
        ):
            assert p.is_file() and p.stat().st_size > 0, f"Missing: {p}"
        geo = json.loads((MOD_ASSETS / "geo" / f"{mid}.geo.json").read_text(encoding="utf-8"))
        assert {b["name"] for b in geo["minecraft:geometry"][0]["bones"]} == expected_bones

    # Validate WBBA Beystadium block model stays strictly inside [-16, 32]
    st_model = json.loads((MOD_ASSETS / "models" / "block" / "wbba_beystadium.json").read_text(encoding="utf-8"))
    for el in st_model["elements"]:
        for v in el["from"] + el["to"]:
            assert -16.0 <= v <= 32.0, f"Stadium element out of MC bounds: {el['name']} -> {v}"
    assert (ART_BB / "stadium" / "wbba_beystadium" / "wbba_beystadium.bbmodel").is_file()
    assert (MOD_ASSETS / "blockstates" / "wbba_beystadium.json").is_file()


def main() -> None:
    for d in (
        ART_TEX,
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
        "itemGroup.beybladeburst.launchers": "Beyblade: Launchers",
        "itemGroup.beybladeburst.stadiums": "Beyblade: Stadiums",
        "itemGroup.beybladeburst.workbench": "Beyblade: Workbench & Parts",
        "itemGroup.beybladeburst.burst": "Beyblade Burst",
        "itemGroup.beybladeburst.evolution": "Beyblade Burst Evolution",
        "itemGroup.beybladeburst.turbo": "Beyblade Burst Turbo",
        "entity.beybladeburst.beyblade": "Beyblade",
        "entity.beybladeburst.blader_npc": "Arena Blader NPC",
        "item.beybladeburst.blader_npc_spawn_egg": "Arena Blader NPC Spawn Egg",
        "entity.beybladeburst.referee_npc": "WBBA Arena Referee",
        "item.beybladeburst.referee_npc_spawn_egg": "WBBA Arena Referee Spawn Egg",
        "item.beybladeburst.wbba_arena_builder": "WBBA Battle Arena (Structure Builder)",
        "block.beybladeburst.wbba_beystadium": "WBBA Standard Beystadium",
        "item.beybladeburst.wbba_beystadium": "WBBA Standard Beystadium",
        "block.beybladeburst.wbba_brawl_stadium": "WBBA 6-Player Brawl Stadium",
        "item.beybladeburst.wbba_brawl_stadium": "WBBA 6-Player Brawl Stadium",
        "block.beybladeburst.beyblade_workbench": "Beyblade Workbench",
        "item.beybladeburst.beyblade_workbench": "Beyblade Workbench",
        "block.beybladeburst.bey_launcher_workbench": "Bey Launcher Workbench",
        "item.beybladeburst.bey_launcher_workbench": "Bey Launcher Workbench",
        "item.beybladeburst.custom_logger_launcher": "BeyLogger String Launcher",
        "item.beybladeburst.beyblade_head": "Beyblade Head (Energy Layer)",
        "item.beybladeburst.beyblade_body": "Beyblade Body (Forge Disc)",
        "item.beybladeburst.beyblade_driver": "Beyblade Driver (Performance Tip)",
        "container.beybladeburst.workbench": "Beyblade Workbench",
        "container.beybladeburst.launcher_workbench": "Bey Launcher Workbench",
        "item.beybladeburst.dark_logger_launcher": "Dark BeyLogger String Launcher",
        "item.beybladeburst.gold_logger_launcher": "Gold BeyLogger String Launcher",
        "item.beybladeburst.blue_logger_launcher": "Blue BeyLogger String Launcher",
        "item.beybladeburst.purple_logger_launcher": "Purple BeyLogger String Launcher",
        "item.beybladeburst.sword_launcher": "Xcalibur Sword Launcher",
        "tooltip.beybladeburst.launcher": "Put Beyblade in Offhand to snap on; Hold Shift+Right-Click & release on LET IT RIP!",
        "tooltip.beybladeburst.requires_launcher": "Place in Offhand while holding a Launcher in Main Hand to snap it on.",
        "tooltip.beybladeburst.stadium": "Anime WBBA Tournament Arena (Choose Training or PvP Mode).",
        "tooltip.beybladeburst.stadium_modes": "Right-click stadium to choose Training / PvP (or stop a Training test).",
        "tooltip.beybladeburst.brawl_stadium": "Giant 11x11 6-Player Battle Royale Coliseum (6 Ring-Out Pockets, King of Center Stage!).",
        "tooltip.beybladeburst.brawl_stadium_modes": "Right-click to pick Training / 6-Player Brawl; Shift+Empty-Hand adds up to 5 WBBA Bots!",
    }

    for spec in ALL_ROSTER:
        mid = spec["id"]
        png_bytes = build_texture(spec)
        icon_bytes = build_item_icon(spec)
        if spec.get("type") == "defense":
            layer_cubes, emblem_cubes = build_anime_defense_layer_cubes(spec, cube)
        elif spec.get("type") == "stamina":
            layer_cubes, emblem_cubes = build_anime_stamina_layer_cubes(spec, cube)
        elif spec.get("type") == "balance":
            layer_cubes, emblem_cubes = build_anime_balance_layer_cubes(spec, cube)
        else:
            layer_cubes, emblem_cubes = build_anime_attack_layer_cubes(spec, cube)
        bones = {
            "performance_tip": build_anime_driver_cubes(spec["driver"], cube),
            "weight_disc": build_anime_disc_cubes(spec["disc"], spec.get("frame"), cube),
            "top_layer": layer_cubes,
            "center_emblem": emblem_cubes,
        }

        era = SYS_DIR[spec["system"]]
        bb_dir = ART_BB / "beyblades" / era / mid
        bb_dir.mkdir(parents=True, exist_ok=True)
        (ART_TEX / "beyblades").mkdir(parents=True, exist_ok=True)
        bb_json = json.dumps(make_bbmodel(spec, png_bytes, bones), indent=2)
        geo_json = json.dumps(make_geo_json(spec, bones), indent=2)
        item_model = json.dumps(
            {
                "parent": "minecraft:builtin/entity",
                "gui_light": "side",
                "textures": {"particle": f"{MOD_ID}:item/{mid}"},
                "display": {
                    "gui": {"rotation": [52, 35, 0], "translation": [0, 0.5, 0], "scale": [1.35, 1.35, 1.35]},
                    "firstperson_righthand": {"rotation": [42, 20, -12], "translation": [0.5, 3.0, 0.5], "scale": [1.05, 1.05, 1.05]},
                    "firstperson_lefthand": {"rotation": [42, -20, 12], "translation": [0.5, 3.0, 0.5], "scale": [1.05, 1.05, 1.05]},
                    "thirdperson_righthand": {"rotation": [90, 0, 0], "translation": [0.0, 2.5, 1.2], "scale": [0.85, 0.85, 0.85]},
                    "thirdperson_lefthand": {"rotation": [90, 0, 0], "translation": [0.0, 2.5, 1.2], "scale": [0.85, 0.85, 0.85]},
                    "ground": {"rotation": [0, 0, 0], "translation": [0, 2.0, 0], "scale": [0.90, 0.90, 0.90]},
                    "fixed": {"rotation": [90, 0, 0], "translation": [0, 0, -1.5], "scale": [1.35, 1.35, 1.35]},
                },
            },
            indent=2,
        )

        (bb_dir / f"{mid}.bbmodel").write_text(bb_json, encoding="utf-8")
        (ART_TEX / "beyblades" / f"{mid}.png").write_bytes(png_bytes)

        (MOD_ASSETS / "textures" / "entity" / f"{mid}.png").write_bytes(png_bytes)
        (MOD_ASSETS / "textures" / "item" / f"{mid}.png").write_bytes(icon_bytes)
        (MOD_ASSETS / "geo" / f"{mid}.geo.json").write_text(geo_json, encoding="utf-8")
        (MOD_ASSETS / "models" / "item" / f"{mid}.json").write_text(item_model, encoding="utf-8")

        lang[f"item.{MOD_ID}.{mid}"] = spec["display_name"]
        catalog.append({
            "id": mid,
            "display_name": spec["display_name"],
            "hasbro_name": spec["hasbro_name"],
            "blader": spec["blader"],
            "series": spec["series"],
            "system": spec["system"],
            "type": spec.get("type", "attack"),
            "spin": spec["spin"],
            "parts": {"layer": spec["layer"], "disc": spec["disc"], "frame": spec.get("frame"), "driver": spec["driver"]},
            "stats": spec["stats"],
            "cube_count": sum(len(v) for v in bones.values()),
        })

    # Export Concave Octagonal WBBA Standard Beystadium + 4 3D Launchers
    import generate_stadium_and_launchers as sl_gen
    sl_gen.export_wbba_stadium()
    sl_gen.export_brawl_stadium()
    sl_gen.export_launchers()
    sl_gen.export_workbench_and_parts()
    sl_gen.export_blader_npc_skins()
    sl_gen.export_referee_npc_skin()

    anim_data = make_shared_animations()
    anim_json = json.dumps(anim_data, indent=2)
    (MOD_ASSETS / "animations" / "beyblade_attack.animation.json").write_text(anim_json, encoding="utf-8")
    (MOD_ASSETS / "lang" / "en_us.json").write_text(json.dumps(lang, indent=2), encoding="utf-8")

    validate_outputs(catalog, anim_data)
    print(f"Generated all {len(catalog)} Beyblades + 2 Stadiums + 6 Launchers + Workbenches + Arena NPCs!")


if __name__ == "__main__":
    main()
