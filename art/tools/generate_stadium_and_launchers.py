"""Generate the show-accurate Concave Octagonal WBBA Standard Beystadium + 4 3D Show-Accurate Launchers.

Outputs:
  - WBBA Standard Beystadium (concave 4-tier sunken octagonal bowl, circular Tornado Ridge,
    3 recessed 120° Ring-Out Pockets, arched translucent clear-blue protective Burst dome):
      art/blockbench/wbba_beystadium/wbba_beystadium.bbmodel
      art/textures/wbba_beystadium.png
      src/main/resources/assets/beybladeburst/models/block/wbba_beystadium.json
      src/main/resources/assets/beybladeburst/blockstates/wbba_beystadium.json
      src/main/resources/assets/beybladeburst/textures/block/wbba_beystadium.png
      src/main/resources/assets/beybladeburst/textures/item/wbba_beystadium.png
      src/main/resources/assets/beybladeburst/models/item/wbba_beystadium.json

  - 4 Iconic 3D Launchers (Blockbench .bbmodel + 3D in-hand Minecraft models/item/*.json + textures):
      1. proto_launcher     — Classic Burst Ripcord Light Launcher (Blue + Yellow Ripcord)
      2. string_launcher    — Valt's BeyLauncher String Launcher (Cobalt Blue + Crimson + White Cord)
      3. lr_string_launcher — Dual-Spin LR String Launcher (Pearl White + Crimson + Cyan Switch)
      4. sword_launcher     — Xander's Xcalibur Digital Sword Launcher (Crimson + Gold + Steel Blade)
"""

from __future__ import annotations

import base64
import json
import math
import sys
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "art" / "tools"))
from generate_s1_attack_models import (  # noqa: E402
    ART_BB,
    ART_TEX,
    MOD_ASSETS,
    MOD_ID,
    STAGING,
    TEX_SIZE,
    det_uuid,
    encode_png,
    fill_mc_tile,
    hex_rgba,
    hue_shift_shade,
)

STADIUM_ATLAS = {
    "bowl_white": (0, 0, 16, 16),
    "bowl_inner": (16, 0, 16, 16),
    "center_mark": (32, 0, 16, 16),
    "outer_blue": (48, 0, 16, 16),
    "pocket_dark": (0, 16, 16, 16),
    "shroud_glass": (16, 16, 16, 16),
    "accent_red": (32, 16, 16, 16),
    "pillar_navy": (48, 16, 16, 16),
    "ridge_cyan": (0, 32, 16, 16),
}

LAUNCHER_ATLAS = {
    "primary": (0, 0, 16, 16),      # Lower string launcher body + twin-arc pull handle
    "secondary": (16, 0, 16, 16),   # BeyLogger LCD screen color (or Sword secondary)
    "accent": (32, 0, 16, 16),      # 3 pale-blue vent ribs / LED / Sword gold guard
    "metal": (48, 0, 16, 16),       # Launcher prongs / Sword blade steel
    "grip_dark": (0, 16, 16, 16),   # Black ergonomic rubberized Launcher Grip spine
    "cord": (16, 16, 16, 16),       # White BeyLogger shell & white grip side panels
    "led_blue": (32, 16, 16, 16),   # Small blue indicator LED on top of BeyLogger
}


def atlas_rect(atlas: dict[str, tuple[int, int, int, int]], key: str, w: float, h: float, full: bool = False) -> list[int]:
    u0, v0, tw, th = atlas[key]
    if full:
        return [u0, v0, u0 + tw, v0 + th]
    pw = max(2, min(tw, int(round(w * 1.5))))
    ph = max(2, min(th, int(round(h * 1.5))))
    du = (tw - pw) // 2
    dv = (th - ph) // 2
    return [u0 + du, v0 + dv, u0 + du + pw, v0 + dv + ph]


# ==============================================================================
# 1. SHOW-ACCURATE CONCAVE OCTAGONAL WBBA STANDARD BEYSTADIUM
# ==============================================================================

def build_stadium_texture() -> bytes:
    grid = [[(0, 0, 0, 0) for _ in range(TEX_SIZE)] for _ in range(TEX_SIZE)]
    fill_mc_tile(grid, 0, 0, hex_rgba("#EAEFF7"), 901, style="shell")                               # bowl_white
    fill_mc_tile(grid, 16, 0, hex_rgba("#D8E2F0"), 902, style="shell")                              # bowl_inner (shaded lower dish)
    fill_mc_tile(grid, 48, 0, hex_rgba("#1A4DC4"), 903, style="shell", accent=hex_rgba("#46C2FF"))  # outer_blue
    fill_mc_tile(grid, 0, 16, hex_rgba("#171C28"), 904, style="rubber")                             # pocket_dark
    fill_mc_tile(grid, 16, 16, hex_rgba("#90DCFF", 130), 905, style="edge")                         # shroud_glass (translucent!)
    fill_mc_tile(grid, 32, 16, hex_rgba("#DC2A3A"), 906, style="edge")                              # accent_red
    fill_mc_tile(grid, 48, 16, hex_rgba("#122862"), 907, style="shell")                             # pillar_navy
    fill_mc_tile(grid, 0, 32, hex_rgba("#C2D8F2"), 908, style="edge", accent=hex_rgba("#2B6CE0"))   # ridge_cyan (Tornado Ridge!)

    # Bold iconic WBBA Burst Center Target Crosshair + Red/Blue concentric rings at (32, 0)
    bg = hex_rgba("#E4ECF6")
    ring_b = hex_rgba("#1B5AD8")
    ring_r = hex_rgba("#E02838")
    hi = hex_rgba("#FFFFFF")
    for y in range(16):
        for x in range(16):
            r = math.hypot(x - 7.5, y - 7.5)
            if abs(r - 6.3) < 0.95:
                c = ring_b
            elif abs(r - 3.6) < 0.85:
                c = ring_r
            elif (x in (7, 8) or y in (7, 8)) and 1.6 < r < 6.4:
                c = ring_b
            elif r <= 1.6:
                c = hi
            else:
                c = bg if (x + y) % 2 == 0 else hue_shift_shade(bg, 0.96)
            grid[y][32 + x] = c

    return encode_png(TEX_SIZE, TEX_SIZE, grid)


def build_stadium_item_icon() -> bytes:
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


def build_concave_stadium_elements() -> list[dict[str, Any]]:
    """Build a true concave octagonal 3x3 block WBBA Standard Beystadium (-16..32 in X/Z, 0..16 in Y).

    Vertical concave bowl depth profile (centered on (8, 0, 8)):
      - Center Battle Pit (r <= 6):           y = 0.8  (deepest sunken point!)
      - Inner Concave Slope Ring (r=6..11):   y = 1.6  (stepped bowl ring!)
      - Mid Bowl Slope Ring (r=11..15.5):     y = 2.6  (sloped white track!)
      - Outer Tornado Ridge (r=15.5..18.5):   y = 3.8  (iconic raised Tornado Ridge banking rail!)
      - Outer Blue Stadium Wall & Red Trim:   y = 0..7.2 (8-sided octagonal shell with 3 open 120° Ring-Out Pockets!)
      - Arched Translucent Clear-Blue Dome:   y = 7.2..14.8 (curved inward-leaning Burst Shroud over the rim!)
    """
    els: list[dict[str, Any]] = []
    CX, CZ = 8.0, 8.0

    def clamp_box(
        name: str,
        fr: tuple[float, float, float],
        to: tuple[float, float, float],
        tile: str,
        top_tile: str | None = None,
        rot: dict[str, Any] | None = None,
    ) -> None:
        cfr = [max(-16.0, min(32.0, round(v, 3))) for v in fr]
        cto = [max(-16.0, min(32.0, round(v, 3))) for v in to]
        if any(cto[i] <= cfr[i] for i in range(3)):
            return
        els.append({
            "name": name,
            "from": cfr,
            "to": cto,
            "tile": tile,
            "top_tile": top_tile or tile,
            "rot": rot,
        })

    def add_oct_ring_segment(
        prefix: str,
        seg_idx: int,
        r_in: float,
        r_out: float,
        y0: float,
        y1: float,
        tile: str,
        top_tile: str | None = None,
        chord_scale: float = 1.04,
    ) -> None:
        """Add one segment of an 8-sided octagonal ring using only Minecraft-legal 0° / ±45° Y rotations!"""
        ang = seg_idx * 45.0
        # Minecraft Java block models only allow rotation angles in {-45, -22.5, 0, 22.5, 45}.
        # Map 8 octagon sides cleanly onto cardinal (0°) and diagonal (±45°) orientations!
        rad = math.radians(ang)
        r_mid = 0.5 * (r_in + r_out)
        thick = r_out - r_in
        half_len = r_out * math.tan(math.pi / 8.0) * chord_scale
        px = CX + r_mid * math.sin(rad)
        pz = CZ - r_mid * math.cos(rad)

        if seg_idx in (0, 4):  # North / South (horizontal X bar)
            clamp_box(f"{prefix}_{seg_idx}", (px - half_len, y0, pz - thick / 2), (px + half_len, y1, pz + thick / 2), tile, top_tile)
        elif seg_idx in (2, 6):  # East / West (vertical Z bar)
            clamp_box(f"{prefix}_{seg_idx}", (px - thick / 2, y0, pz - half_len), (px + thick / 2, y1, pz + half_len), tile, top_tile)
        else:
            # Diagonal sides (NE=1, SE=3, SW=5, NW=7): rotate a horizontal X bar by ±45° around (px, y_mid, pz)!
            mc_ang = -45.0 if seg_idx in (1, 5) else 45.0
            clamp_box(
                f"{prefix}_{seg_idx}",
                (px - half_len, y0, pz - thick / 2),
                (px + half_len, y1, pz + thick / 2),
                tile,
                top_tile,
                rot={"origin": [round(px, 3), round(0.5 * (y0 + y1), 3), round(pz, 3)], "axis": "y", "angle": mc_ang},
            )

    # 1. Under-chassis royal blue octagonal base skirt (grounds the whole sunken bowl cleanly on y=0)
    clamp_box("chassis_center_floor", (0.0, 0.0, 0.0), (16.0, 0.9, 16.0), "outer_blue")
    # Center sunken battle pit with bold WBBA target emblem (y = 0.9..1.25 -> visibly SUNKEN!)
    clamp_box("pit_center_target", (2.5, 0.85, 2.5), (13.5, 1.25, 13.5), "bowl_inner", top_tile="center_mark")

    # 2. Concave 3-Tier Sunken Octagonal Bowl Rings (real step-down depth from y=3.9 down to y=1.25!)
    for i in range(8):
        # Tier 1: Inner bowl slope (r = 5.2..10.4, y = 0.4..1.85)
        add_oct_ring_segment("bowl_tier1", i, 5.2, 10.4, 0.4, 1.85, "bowl_inner", "bowl_inner", chord_scale=1.10)
        # Tier 2: Mid bowl slope (r = 10.0..14.8, y = 0.4..2.75)
        add_oct_ring_segment("bowl_tier2", i, 10.0, 14.8, 0.4, 2.75, "bowl_white", "bowl_white", chord_scale=1.08)
        # Tier 3: Raised outer Tornado Ridge banking rail! (r = 14.4..17.8, y = 0.4..3.85)
        add_oct_ring_segment("tornado_ridge", i, 14.4, 17.8, 0.4, 3.85, "ridge_cyan", "ridge_cyan", chord_scale=1.06)

    # 3. Outer Royal-Blue Octagonal Stadium Wall + Red Rim Trim + Arched Translucent Burst Shroud!
    # 3 Iconic Ring-Out Pockets open on octagon sides: 1 (NE), 4 (South), 7 (NW)!
    # Solid walled + shrouded sides: 0 (North), 2 (East), 3 (SE), 5 (SW), 6 (West)!
    pocket_sides = {1, 4, 7}
    for i in range(8):
        if i in pocket_sides:
            # Deep dark recessed Knock-Out Pocket tray extending outward beyond the Tornado Ridge!
            add_oct_ring_segment("pocket_floor", i, 17.5, 22.8, 0.2, 1.65, "pocket_dark", "pocket_dark", chord_scale=0.92)
            # Outer navy pocket backstop wall catching knocked-out Beyblades!
            add_oct_ring_segment("pocket_back", i, 21.8, 23.6, 0.2, 6.2, "pillar_navy", "accent_red", chord_scale=0.98)
            # Low blue under-base connecting pocket cleanly
            add_oct_ring_segment("pocket_lip", i, 17.2, 18.2, 0.2, 2.8, "outer_blue", "outer_blue", chord_scale=0.92)
        else:
            # Tall curved royal-blue outer stadium wall
            add_oct_ring_segment("outer_wall", i, 17.5, 21.2, 0.0, 6.8, "outer_blue", "outer_blue", chord_scale=1.06)
            # Iconic crimson top stadium trim strip
            add_oct_ring_segment("rim_red", i, 17.5, 21.2, 6.8, 7.6, "accent_red", "accent_red", chord_scale=1.06)
            # Translucent clear-blue protective Burst Shroud (lower vertical pane)
            add_oct_ring_segment("shroud_lower", i, 18.4, 20.0, 7.6, 12.2, "shroud_glass", "shroud_glass", chord_scale=1.02)
            # Arched inward-leaning upper Burst Dome lip! (gives unmistakable anime hooded stadium silhouette!)
            add_oct_ring_segment("shroud_arch", i, 15.2, 19.4, 12.2, 13.8, "shroud_glass", "shroud_glass", chord_scale=0.98)
            # Top navy frame rail edging the launch dome opening
            add_oct_ring_segment("shroud_frame", i, 14.6, 16.0, 13.6, 14.6, "pillar_navy", "pillar_navy", chord_scale=0.98)

    # 4. Sturdy Navy Support Pillars framing every pocket opening (between pocket & walled sides)
    for ang_deg in (22.5, 67.5, 157.5, 202.5, 292.5, 337.5):
        rad = math.radians(ang_deg)
        px = CX + 19.6 * math.sin(rad)
        pz = CZ - 19.6 * math.cos(rad)
        clamp_box(f"pillar_{int(ang_deg)}", (px - 1.25, 0.0, pz - 1.25), (px + 1.25, 14.4, pz + 1.25), "pillar_navy")

    return els


def export_wbba_stadium() -> None:
    st_png = build_stadium_texture()
    st_icon = build_stadium_item_icon()
    els = build_concave_stadium_elements()

    (ART_TEX / "wbba_beystadium.png").write_bytes(st_png)
    (STAGING / "textures" / "block").mkdir(parents=True, exist_ok=True)
    (STAGING / "textures" / "block" / "wbba_beystadium.png").write_bytes(st_png)
    (MOD_ASSETS / "textures" / "block").mkdir(parents=True, exist_ok=True)
    (MOD_ASSETS / "textures" / "block" / "wbba_beystadium.png").write_bytes(st_png)
    (MOD_ASSETS / "textures" / "item").mkdir(parents=True, exist_ok=True)
    (MOD_ASSETS / "textures" / "item" / "wbba_beystadium.png").write_bytes(st_icon)

    mc_elements: list[dict[str, Any]] = []
    bb_elements: list[dict[str, Any]] = []
    bb_uuids: list[str] = []

    for idx, e in enumerate(els):
        fr, to = e["from"], e["to"]
        dx, dy, dz = to[0] - fr[0], to[1] - fr[1], to[2] - fr[2]
        is_center = e["top_tile"] == "center_mark"
        f_rects = {
            "north": atlas_rect(STADIUM_ATLAS, e["tile"], min(10, dx * 0.6), min(10, dy * 0.6)),
            "south": atlas_rect(STADIUM_ATLAS, e["tile"], min(10, dx * 0.6), min(10, dy * 0.6)),
            "east":  atlas_rect(STADIUM_ATLAS, e["tile"], min(10, dz * 0.6), min(10, dy * 0.6)),
            "west":  atlas_rect(STADIUM_ATLAS, e["tile"], min(10, dz * 0.6), min(10, dy * 0.6)),
            "up":    atlas_rect(STADIUM_ATLAS, e["top_tile"], min(10, dx * 0.6), min(10, dz * 0.6), full=is_center),
            "down":  atlas_rect(STADIUM_ATLAS, e["tile"], min(10, dx * 0.6), min(10, dz * 0.6)),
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
            mc_el["rotation"] = e["rot"]
        mc_elements.append(mc_el)

        cid = det_uuid(f"wbba_beystadium_v2:{e['name']}:{idx}")
        bb_uuids.append(cid)
        b_fr = [round(fr[0] - 8.0, 3), fr[1], round(fr[2] - 8.0, 3)]
        b_to = [round(to[0] - 8.0, 3), to[1], round(to[2] - 8.0, 3)]
        if e["rot"] is not None:
            ro = e["rot"]["origin"]
            b_orig = [round(ro[0] - 8.0, 3), ro[1], round(ro[2] - 8.0, 3)]
            b_rot = [0.0, float(e["rot"]["angle"]), 0.0]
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
        "credit": "Concave Octagonal WBBA Standard Beystadium — Beyblade Burst Mod",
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
            "uuid": det_uuid("wbba_beystadium_v2:group:stadium_bowl"),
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
            "uuid": det_uuid("wbba_beystadium_v2:tex:0"),
            "relative_path": "../../textures/wbba_beystadium.png",
            "source": f"data:image/png;base64,{b64}",
        }],
    }
    st_dir = ART_BB / "wbba_beystadium"
    st_dir.mkdir(parents=True, exist_ok=True)
    (st_dir / "wbba_beystadium.bbmodel").write_text(json.dumps(bb_stadium, indent=2), encoding="utf-8")


# ==============================================================================
# 2. FIVE SHOW-ACCURATE 3D LAUNCHERS (4 BeyLogger + Grip String Launchers + Xcalibur Sword)
# ==============================================================================

LAUNCHERS: list[dict[str, Any]] = [
    {
        "id": "dark_logger_launcher",
        "display_name": "Dark BeyLogger String Launcher",
        "series": "Beyblade Burst / Evolution",
        "power": 1.65,
        "style": "beylogger_grip",
        "palette": {
            "primary": "#383A42",    # Charcoal String Launcher & curved pull handle
            "secondary": "#2E2A6E",  # Dark indigo BeyLogger LCD screen
            "accent": "#9CC8DE",     # Pale ice-blue BeyLogger rear vent ribs
            "metal": "#C8D0DC",      # Underside launcher prongs
            "grip_dark": "#1E2028",  # Black ergonomic grip spine
            "cord": "#EDF2F8",       # Pearl-white BeyLogger housing & grip panels
            "led_blue": "#2A68E8",   # Blue LED indicator dot
        },
    },
    {
        "id": "gold_logger_launcher",
        "display_name": "Gold BeyLogger String Launcher",
        "series": "Beyblade Burst / Evolution",
        "power": 1.65,
        "style": "beylogger_grip",
        "palette": {
            "primary": "#F29812",    # Vibrant orange/amber String Launcher & curved pull handle
            "secondary": "#F5BE18",  # Golden-yellow BeyLogger LCD screen
            "accent": "#9CC8DE",     # Pale ice-blue BeyLogger rear vent ribs
            "metal": "#C8D0DC",
            "grip_dark": "#1E2028",
            "cord": "#EDF2F8",
            "led_blue": "#2A68E8",
        },
    },
    {
        "id": "blue_logger_launcher",
        "display_name": "Blue BeyLogger String Launcher",
        "series": "Beyblade Burst / Evolution",
        "power": 1.70,
        "style": "beylogger_grip",
        "palette": {
            "primary": "#1652C8",    # Royal blue String Launcher & curved pull handle
            "secondary": "#1A48B8",  # Cobalt blue BeyLogger LCD screen
            "accent": "#9CC8DE",     # Pale ice-blue BeyLogger rear vent ribs
            "metal": "#C8D0DC",
            "grip_dark": "#1E2028",
            "cord": "#EDF2F8",
            "led_blue": "#2A68E8",
        },
    },
    {
        "id": "purple_logger_launcher",
        "display_name": "Purple BeyLogger String Launcher",
        "series": "Beyblade Burst / Evolution",
        "power": 1.70,
        "style": "beylogger_grip",
        "palette": {
            "primary": "#3A2664",    # Deep violet/purple String Launcher & curved pull handle
            "secondary": "#322068",  # Dark purple BeyLogger LCD screen
            "accent": "#9CC8DE",     # Pale ice-blue BeyLogger rear vent ribs
            "metal": "#C8D0DC",
            "grip_dark": "#1E2028",
            "cord": "#EDF2F8",
            "led_blue": "#2A68E8",
        },
    },
    {
        "id": "sword_launcher",
        "display_name": "Xcalibur Sword Launcher",
        "series": "Beyblade Burst / Evolution / Turbo",
        "power": 1.85,
        "style": "sword",
        "palette": {
            "primary": "#C81E2E",
            "secondary": "#1E4FC4",
            "accent": "#F6C832",
            "metal": "#DCE4F0",
            "grip_dark": "#2A1822",
            "cord": "#F6C832",
            "led_blue": "#F6C832",
        },
    },
]


def build_launcher_texture(spec: dict[str, Any]) -> bytes:
    pal = spec["palette"]
    seed = sum(ord(c) for c in spec["id"])
    grid = [[(0, 0, 0, 0) for _ in range(TEX_SIZE)] for _ in range(TEX_SIZE)]
    fill_mc_tile(grid, 0, 0, hex_rgba(pal["primary"]), seed + 1, style="shell")
    fill_mc_tile(grid, 16, 0, hex_rgba(pal["secondary"]), seed + 2, style="edge")
    fill_mc_tile(grid, 32, 0, hex_rgba(pal["accent"]), seed + 3, style="edge")
    fill_mc_tile(grid, 48, 0, hex_rgba(pal["metal"]), seed + 4, style="metal")
    fill_mc_tile(grid, 0, 16, hex_rgba(pal["grip_dark"]), seed + 5, style="rubber")
    fill_mc_tile(grid, 16, 16, hex_rgba(pal["cord"]), seed + 6, style="shell")
    fill_mc_tile(grid, 32, 16, hex_rgba(pal.get("led_blue", "#2A68E8")), seed + 7, style="gem")
    return encode_png(TEX_SIZE, TEX_SIZE, grid)


def build_launcher_elements(spec: dict[str, Any]) -> list[dict[str, Any]]:
    """Build crisp 3D voxel Launcher geometry matching the BeyLogger + Grip String Launcher & Xcalibur Sword."""
    style = spec["style"]
    els: list[dict[str, Any]] = []

    def lbox(name: str, fr: tuple[float, float, float], to: tuple[float, float, float], tile: str, rot: dict[str, Any] | None = None) -> None:
        els.append({"name": name, "from": [round(v, 3) for v in fr], "to": [round(v, 3) for v in to], "tile": tile, "rot": rot})

    if style == "beylogger_grip":
        # 1. Lower Color-Matched String Launcher Housing (sits cleanly beneath the white BeyLogger)
        lbox("launcher_body_main", (5.2, 4.0, 2.2), (10.8, 6.7, 11.8), "primary")
        lbox("launcher_side_fin_l", (4.6, 4.3, 4.2), (5.4, 6.2, 10.6), "primary")
        lbox("launcher_side_fin_r", (10.6, 4.3, 4.2), (11.4, 6.2, 10.6), "primary")
        lbox("launcher_front_bevel", (5.8, 4.3, 0.8), (10.2, 6.5, 2.4), "primary")
        # Underside spin drum & dual metallic Beyblade prongs
        lbox("spin_drum", (6.0, 3.0, 5.2), (10.0, 4.2, 9.2), "grip_dark")
        lbox("prong_l", (6.3, 1.9, 6.7), (7.2, 3.2, 7.7), "metal")
        lbox("prong_r", (8.8, 1.9, 6.7), (9.7, 3.2, 7.7), "metal")

        # 2. Iconic Pearl-White BeyLogger Plus Module Mounted Along Top!
        # Front beveled white BeyLogger chassis
        lbox("logger_front_shell", (5.3, 6.6, -0.6), (10.7, 9.3, 6.8), "cord")
        lbox("logger_nose_tip", (5.9, 6.9, -1.6), (10.1, 9.0, -0.4), "cord")
        # Colored Rectangular LCD Screen Panel on top front of BeyLogger!
        lbox("logger_lcd_screen", (6.1, 9.15, 0.2), (9.9, 9.7, 5.4), "secondary")
        # Mid-section blue indicator LED + dark sensor slot
        lbox("logger_mid_bridge", (5.5, 6.6, 6.6), (10.5, 9.2, 9.0), "cord")
        lbox("logger_led_blue", (7.4, 9.1, 6.9), (8.6, 9.75, 7.9), "led_blue")
        lbox("logger_sensor_dot", (7.55, 9.1, 8.15), (8.45, 9.6, 8.85), "grip_dark")
        # Rear rounded/stepped white dome shell + 3 pale-blue parallel vent ribs!
        lbox("logger_rear_dome", (5.5, 6.6, 8.8), (10.5, 9.1, 12.6), "cord")
        lbox("logger_rear_cap", (6.0, 6.9, 12.4), (10.0, 8.7, 13.4), "cord")
        for idx_r, rz in enumerate((9.2, 10.4, 11.6)):
            lbox(f"logger_rib_{idx_r}", (5.35, 7.4, rz), (10.65, 9.35, rz + 0.6), "accent")

        # 3. Iconic Twin-Arc Curved String Pull Handle extending out the rear (+Z)!
        lbox("pull_string_shaft", (7.65, 5.05, 11.7), (8.35, 5.75, 16.5), "primary")
        # Inner curved finger guard bar
        lbox("handle_inner_mid", (5.6, 4.85, 14.3), (10.4, 5.95, 15.1), "primary")
        lbox("handle_inner_l", (4.5, 4.85, 13.7), (5.8, 5.95, 14.7), "primary", rot={"origin": [5.6, 5.4, 14.6], "axis": "y", "angle": 22.5})
        lbox("handle_inner_r", (10.2, 4.85, 13.7), (11.5, 5.95, 14.7), "primary", rot={"origin": [10.4, 5.4, 14.6], "axis": "y", "angle": -22.5})
        # Outer wider twin-arc pull bar!
        lbox("handle_outer_mid", (4.8, 4.85, 16.3), (11.2, 5.95, 17.2), "primary")
        lbox("handle_outer_l", (3.3, 4.85, 15.6), (5.0, 5.95, 16.7), "primary", rot={"origin": [4.8, 5.4, 16.7], "axis": "y", "angle": 22.5})
        lbox("handle_outer_r", (11.0, 4.85, 15.6), (12.7, 5.95, 16.7), "primary", rot={"origin": [11.2, 5.4, 16.7], "axis": "y", "angle": -22.5})

        # 4. Perpendicular Ergonomic Black & White Launcher Grip extending along -X!
        # Attachment collar + iconic white side thumb-tab lock right next to the launcher!
        lbox("grip_collar_black", (2.6, 4.6, 7.6), (5.4, 7.4, 10.8), "grip_dark")
        lbox("grip_thumb_tab", (2.8, 4.3, 10.6), (4.6, 6.2, 12.2), "cord")
        # Swept black ergonomic handle spine (extends cleanly along -X to x = -10.8)
        lbox("grip_spine_main", (-9.8, 5.0, 8.0), (2.8, 7.2, 10.4), "grip_dark")
        lbox("grip_knuckle_arch", (-5.5, 4.6, 7.9), (1.8, 5.4, 10.5), "grip_dark")
        # Sculpted white side inlay grip plates matching the exact two-tone reference!
        lbox("grip_white_side_f", (-9.0, 5.25, 7.65), (1.8, 6.85, 8.2), "cord")
        lbox("grip_white_side_b", (-9.0, 5.25, 10.2), (1.8, 6.85, 10.75), "cord")
        lbox("grip_white_bot", (-8.8, 4.75, 8.2), (1.2, 5.25, 10.2), "cord")
        # Tapered black end cap + small white pommel nub at far end (-X)
        lbox("grip_end_cap", (-11.2, 5.2, 8.3), (-9.6, 7.0, 10.1), "grip_dark")
        lbox("grip_pommel_nub", (-12.2, 5.6, 8.7), (-11.0, 6.6, 9.7), "cord")

    elif style == "sword":
        # Iconic Xcalibur Greatsword Launcher! Long crimson/gold scabbard + steel sword blade + prongs!
        # Scabbard / launcher body running along Z!
        lbox("scabbard_body", (5.0, 5.6, -4.0), (11.0, 10.0, 13.5), "primary")
        lbox("scabbard_spine", (6.2, 9.8, -3.5), (9.8, 10.8, 12.5), "secondary")
        lbox("scabbard_gold_l", (4.5, 6.4, -2.5), (5.3, 9.2, 11.5), "accent")
        lbox("scabbard_gold_r", (10.7, 6.4, -2.5), (11.5, 9.2, 11.5), "accent")
        # Tapered gleaming steel sword tip emerging from the front (-Z)!
        lbox("blade_front", (5.8, 6.2, -10.5), (10.2, 9.4, -3.8), "metal")
        lbox("blade_point", (6.8, 6.8, -14.2), (9.2, 8.8, -10.3), "metal")
        # Ornate golden crossguard flanking the launcher head
        lbox("crossguard_l", (1.2, 6.2, 4.5), (5.2, 9.6, 9.5), "accent")
        lbox("crossguard_r", (10.8, 6.2, 4.5), (14.8, 9.6, 9.5), "accent")
        # Launcher gear & prongs underneath the crossguard
        lbox("spin_drum", (5.8, 4.4, 4.8), (10.2, 5.7, 9.2), "grip_dark")
        lbox("prong_l", (6.2, 3.0, 6.4), (7.2, 4.6, 7.6), "metal")
        lbox("prong_r", (8.8, 3.0, 6.4), (9.8, 4.6, 7.6), "metal")
        # Sword-hilt ripcord pull handle at the back (+Z)!
        lbox("hilt_grip", (6.2, 6.4, 13.4), (9.8, 9.2, 20.5), "grip_dark")
        lbox("hilt_pommel", (5.6, 5.8, 20.2), (10.4, 9.8, 22.8), "accent")
        lbox("hilt_ring", (6.6, 6.8, 22.5), (9.4, 8.8, 24.2), "primary")

    return els


def export_launchers() -> None:
    (MOD_ASSETS / "textures" / "item").mkdir(parents=True, exist_ok=True)
    (MOD_ASSETS / "models" / "item").mkdir(parents=True, exist_ok=True)

    for spec in LAUNCHERS:
        lid = spec["id"]
        png = build_launcher_texture(spec)
        els = build_launcher_elements(spec)

        (ART_TEX / f"{lid}.png").write_bytes(png)
        (MOD_ASSETS / "textures" / "item" / f"{lid}.png").write_bytes(png)

        mc_elements: list[dict[str, Any]] = []
        bb_elements: list[dict[str, Any]] = []
        bb_uuids: list[str] = []

        for idx, e in enumerate(els):
            fr, to = e["from"], e["to"]
            dx, dy, dz = to[0] - fr[0], to[1] - fr[1], to[2] - fr[2]
            f_rects = {
                "north": atlas_rect(LAUNCHER_ATLAS, e["tile"], dx, dy),
                "south": atlas_rect(LAUNCHER_ATLAS, e["tile"], dx, dy),
                "east":  atlas_rect(LAUNCHER_ATLAS, e["tile"], dz, dy),
                "west":  atlas_rect(LAUNCHER_ATLAS, e["tile"], dz, dy),
                "up":    atlas_rect(LAUNCHER_ATLAS, e["tile"], dx, dz),
                "down":  atlas_rect(LAUNCHER_ATLAS, e["tile"], dx, dz),
            }
            mc_el: dict[str, Any] = {
                "name": e["name"],
                "from": fr,
                "to": to,
                "faces": {
                    fn: {"uv": [r[0] * 0.25, r[1] * 0.25, r[2] * 0.25, r[3] * 0.25], "texture": "#launcher"}
                    for fn, r in f_rects.items()
                },
            }
            if e["rot"] is not None:
                mc_el["rotation"] = e["rot"]
            mc_elements.append(mc_el)

            cid = det_uuid(f"launcher:{lid}:{e['name']}:{idx}")
            bb_uuids.append(cid)
            b_fr = [round(fr[0] - 8.0, 3), fr[1], round(fr[2] - 8.0, 3)]
            b_to = [round(to[0] - 8.0, 3), to[1], round(to[2] - 8.0, 3)]
            if e["rot"] is not None:
                ro = e["rot"]["origin"]
                b_orig = [round(ro[0] - 8.0, 3), ro[1], round(ro[2] - 8.0, 3)]
                b_rot = [0.0, float(e["rot"]["angle"]), 0.0]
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

        # 3D Minecraft in-hand Item Model with clean first/third-person & GUI display transforms!
        scale_gui = 0.52 if spec["style"] in ("sword", "beylogger_grip") else 0.78
        mc_item_model = {
            "credit": f"{spec['display_name']} — Beyblade Burst Mod",
            "textures": {"launcher": f"{MOD_ID}:item/{lid}", "particle": f"{MOD_ID}:item/{lid}"},
            "elements": mc_elements,
            "display": {
                "thirdperson_righthand": {"rotation": [12, -15, 0], "translation": [0, 1.5, 1.0], "scale": [0.65, 0.65, 0.65]},
                "thirdperson_lefthand": {"rotation": [12, 165, 0], "translation": [0, 1.5, 1.0], "scale": [0.65, 0.65, 0.65]},
                "firstperson_righthand": {"rotation": [8, -25, 0], "translation": [1.5, 2.5, 0.5], "scale": [0.62, 0.62, 0.62]},
                "firstperson_lefthand": {"rotation": [8, 155, 0], "translation": [1.5, 2.5, 0.5], "scale": [0.62, 0.62, 0.62]},
                "gui": {"rotation": [30, 225, 0], "translation": [0, 0, 0], "scale": [scale_gui, scale_gui, scale_gui]},
                "ground": {"translation": [0, 2.5, 0], "scale": [0.48, 0.48, 0.48]},
            },
        }
        (MOD_ASSETS / "models" / "item" / f"{lid}.json").write_text(json.dumps(mc_item_model, indent=2), encoding="utf-8")

        b64 = base64.b64encode(png).decode("ascii")
        bb_model = {
            "meta": {"format_version": "4.10", "model_format": "java_block", "box_uv": False},
            "name": lid,
            "model_identifier": lid,
            "resolution": {"width": TEX_SIZE, "height": TEX_SIZE},
            "elements": bb_elements,
            "outliner": [{
                "name": "launcher_body",
                "origin": [0, 0, 0],
                "color": 0,
                "uuid": det_uuid(f"launcher:{lid}:group"),
                "export": True,
                "mirror_uv": False,
                "isOpen": True,
                "locked": False,
                "visibility": True,
                "autouv": 0,
                "children": bb_uuids,
            }],
            "textures": [{
                "path": f"../../textures/{lid}.png",
                "name": f"{lid}.png",
                "folder": "item",
                "namespace": MOD_ID,
                "id": "0",
                "visible": True,
                "mode": "bitmap",
                "saved": True,
                "uuid": det_uuid(f"launcher:{lid}:tex:0"),
                "relative_path": f"../../textures/{lid}.png",
                "source": f"data:image/png;base64,{b64}",
            }],
        }
        ldir = ART_BB / lid
        ldir.mkdir(parents=True, exist_ok=True)
        (ldir / f"{lid}.bbmodel").write_text(json.dumps(bb_model, indent=2), encoding="utf-8")


def main() -> None:
    export_wbba_stadium()
    export_launchers()
    # Self-check all outputs
    st_model = json.loads((MOD_ASSETS / "models" / "block" / "wbba_beystadium.json").read_text(encoding="utf-8"))
    for el in st_model["elements"]:
        for v in el["from"] + el["to"]:
            assert -16.0 <= v <= 32.0, f"Stadium out of bounds: {el['name']}={v}"
    for spec in LAUNCHERS:
        lid = spec["id"]
        assert (ART_BB / lid / f"{lid}.bbmodel").is_file()
        assert (MOD_ASSETS / "models" / "item" / f"{lid}.json").is_file()
        assert (MOD_ASSETS / "textures" / "item" / f"{lid}.png").is_file()
        m = json.loads((MOD_ASSETS / "models" / "item" / f"{lid}.json").read_text(encoding="utf-8"))
        for el in m["elements"]:
            for v in el["from"] + el["to"]:
                assert -16.0 <= v <= 32.0, f"Launcher {lid} out of bounds: {el['name']}={v}"
    print(f"Generated concave octagonal WBBA Beystadium ({len(st_model['elements'])} elements) + {len(LAUNCHERS)} 3D Launchers!")


if __name__ == "__main__":
    main()
