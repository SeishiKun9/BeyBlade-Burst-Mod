"""Generate the Anime-Accurate WBBA Tournament Beystadium + 5 3D Launchers (organized art/ layout).

Stadium design (matching the iconic Beyblade Burst anime tournament arena):
  - Low-profile sleek matte charcoal-black circular/octagonal arena (no bulky tall glass hood!)
  - Sunken 3-tier dark concave bowl with painted 32x32 glowing arena floor map:
      * Neon pink/red outer Tornado Ridge ring
      * Neon pink/red inner center circle
      * Electric-blue intersecting (+) crosshair lines
  - Glowing golden-amber inner rim light channels along the side walls
  - Heavy matte dark-gunmetal outer rim with 8 protruding armored bumper lugs
  - 2 vivid neon-green indicator light strips inset on the front-left & front-right rim
  - 3 open recessed Ring-Out Pocket bays tucked cleanly along the perimeter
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
    det_uuid,
    encode_png,
    fill_mc_tile,
    hex_rgba,
    hue_shift_shade,
    pixel_hash,
)

# Launchers and Workbenches use a crisp 64x64 16x16-tile atlas (uv * 0.25).
# Never import TEX_SIZE from generate_s1_attack_models (which is 128x128 for Beyblades)!
TEX_SIZE = 64

# 128x128 High-Detail Stadium Atlas (crisp at 7.5-block giant anime tournament scale!):
#   (0, 0)..(64, 64)    = Full 64x64 Anime Neon Bowl Floor Map (dark charcoal + razor-sharp neon red rings + blue crosshairs!)
#   (64, 0)..(96, 32)   = outer_gunmetal (matte dark charcoal outer rim)
#   (96, 0)..(128, 32)  = bumper_dark (armored outer base lugs & pocket pits)
#   (64, 32)..(96, 64)  = glow_amber (glowing golden-yellow inner wall light channels)
#   (96, 32)..(128, 64) = glow_green (vivid neon-green front rim indicator strips)
#   (0, 64)..(32, 96)   = bowl_charcoal (dark matte charcoal sloped bowl walls)
#   (32, 64)..(64, 96)  = rim_highlight (brushed dark titanium top lip)
STADIUM_TEX_SIZE = 128
STADIUM_ATLAS = {
    "arena_floor": (0, 0, 64, 64),
    "outer_gunmetal": (64, 0, 32, 32),
    "bumper_dark": (96, 0, 32, 32),
    "glow_amber": (64, 32, 32, 32),
    "glow_green": (96, 32, 32, 32),
    "bowl_charcoal": (0, 64, 32, 32),
    "rim_highlight": (32, 64, 32, 32),
}

LAUNCHER_ATLAS = {
    "primary": (0, 0, 16, 16),
    "secondary": (16, 0, 16, 16),
    "accent": (32, 0, 16, 16),
    "metal": (48, 0, 16, 16),
    "grip_dark": (0, 16, 16, 16),
    "cord": (16, 16, 16, 16),
    "led_blue": (32, 16, 16, 16),
}

WORKBENCH_ATLAS = {
    "steel_dark": (0, 0, 16, 16),
    "bench_top": (16, 0, 16, 16),
    "holo_pad": (32, 0, 16, 16),
    "gold_trim": (48, 0, 16, 16),
    "cyan_led": (0, 16, 16, 16),
    "metal_silver": (16, 16, 16, 16),
    "drawer_front": (32, 16, 16, 16),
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
# 1. ANIME-ACCURATE BLACK & NEON WBBA TOURNAMENT BEYSTADIUM
# ==============================================================================

def build_stadium_texture() -> bytes:
    """Paint a crisp 128x128 anime tournament stadium texture with a 64x64 neon bowl floor map."""
    grid = [[(0, 0, 0, 0) for _ in range(STADIUM_TEX_SIZE)] for _ in range(STADIUM_TEX_SIZE)]

    # Paint full 64x64 dark charcoal bowl floor with neon-red/pink rings & electric-blue crosshair at (0, 0)
    bg_dark = hex_rgba("#22252E")
    bg_alt = hex_rgba("#1C1F27")
    neon_red = hex_rgba("#FF4868")
    neon_red_glow = hex_rgba("#9E2A42")
    neon_blue = hex_rgba("#468CFF")
    neon_blue_glow = hex_rgba("#244288")
    white_spark = hex_rgba("#EAF4FF")

    for y in range(64):
        for x in range(64):
            dx = x - 31.5
            dy = y - 31.5
            r = math.hypot(dx, dy)
            h = pixel_hash(x, y, 777)

            # Base subtle matte charcoal grain
            c = bg_dark if (h % 3 != 0) else bg_alt

            # Soft blue crosshair glow + crisp electric-blue vertical & horizontal lines
            if (abs(dx) <= 2.1 or abs(dy) <= 2.1) and r <= 28.5:
                c = neon_blue_glow
            if (abs(dx) <= 1.05 or abs(dy) <= 1.05) and r <= 28.0:
                c = neon_blue

            # Soft outer red/pink glow + crisp outer Tornado Ridge neon circle (r ≈ 27.2)
            if abs(r - 27.2) < 2.2:
                c = neon_red_glow
            if abs(r - 27.2) < 1.15:
                c = neon_red

            # Crisp inner center neon red/pink battle circle (r ≈ 10.4)
            if abs(r - 10.4) < 1.8:
                c = neon_red_glow if abs(dx) > 1.15 else neon_blue
            if abs(r - 10.4) < 1.0:
                c = neon_red

            # Bright center intersection point
            if r < 1.8:
                c = white_spark

            grid[y][x] = c

    # Paint 32x32 material tiles (2x2 blocks of crisp 16x16 Minecraft-style pixel art)
    def fill_tile_32(ox: int, oy: int, rgba: tuple[int, int, int, int], seed: int, style: str) -> None:
        for ty in (0, 16):
            for tx in (0, 16):
                fill_mc_tile(grid, ox + tx, oy + ty, rgba, seed + tx + ty, style=style)

    fill_tile_32(64, 0, hex_rgba("#323640"), 901, "shell")    # outer_gunmetal
    fill_tile_32(96, 0, hex_rgba("#1E2129"), 902, "rubber")   # bumper_dark
    fill_tile_32(64, 32, hex_rgba("#FFB824"), 903, "gem")     # glow_amber
    fill_tile_32(96, 32, hex_rgba("#5CF038"), 904, "gem")     # glow_green
    fill_tile_32(0, 64, hex_rgba("#242832"), 905, "shell")    # bowl_charcoal
    fill_tile_32(32, 64, hex_rgba("#444956"), 906, "metal")   # rim_highlight

    return encode_png(STADIUM_TEX_SIZE, STADIUM_TEX_SIZE, grid)


def build_stadium_item_icon() -> bytes:
    """Crisp 16x16 Minecraft hotbar icon matching the anime charcoal + amber + neon-green/red/blue stadium."""
    rim = hex_rgba("#2B2F3A")
    dark = hex_rgba("#1A1D24")
    amber = hex_rgba("#FFB824")
    green = hex_rgba("#5CF038")
    red = hex_rgba("#FF4868")
    blue = hex_rgba("#468CFF")
    grid = [[(0, 0, 0, 0) for _ in range(16)] for _ in range(16)]

    for y in range(2, 15):
        for x in range(1, 15):
            dx = (x - 7.5) / 6.5
            dy = (y - 8.2) / 5.4
            d = math.hypot(dx, dy)
            if d > 1.05:
                continue
            if d > 0.84:
                # Front-left & front-right neon green bars on dark rim
                if dy > 0.25 and 0.35 < abs(dx) < 0.78:
                    grid[y][x] = green
                else:
                    grid[y][x] = rim
            elif d > 0.68:
                # Golden-amber glowing inner rim channels on left/right/top
                if abs(dx) > 0.32 or dy < -0.35:
                    grid[y][x] = amber
                else:
                    grid[y][x] = rim
            elif d > 0.56:
                grid[y][x] = red
            else:
                if abs(x - 7.5) <= 0.6 or abs(y - 8.2) <= 0.6:
                    grid[y][x] = blue
                elif abs(d - 0.25) < 0.08:
                    grid[y][x] = red
                else:
                    grid[y][x] = dark
    return encode_png(16, 16, grid)


def build_anime_stadium_elements() -> list[dict[str, Any]]:
    """Build the sleek, low-profile anime WBBA Tournament Beystadium (-16..32 in X/Z, 0..6.5 in Y).

    Faithful to the Beyblade Burst Season 1 anime tournament arena:
      - Sleek low-profile height (no tall glass walls obscuring battles!)
      - Deep matte charcoal concave 3-tier sunken dish with continuous neon red/blue floor markings
      - Glowing golden-amber inner wall light channels along the curved rim
      - Matte gunmetal octagonal outer bezel with 8 heavy armored bumper lugs around the perimeter
      - Twin vivid neon-green indicator strips on the front-left & front-right outer rim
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
        uv_override: dict[str, list[float]] | None = None,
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
            "uv_override": uv_override,
        })

    def add_oct_ring(
        prefix: str,
        seg_idx: int,
        r_in: float,
        r_out: float,
        y0: float,
        y1: float,
        tile: str,
        top_tile: str | None = None,
        chord_scale: float = 1.06,
    ) -> None:
        rad = math.radians(seg_idx * 45.0)
        r_mid = 0.5 * (r_in + r_out)
        thick = r_out - r_in
        half_len = r_out * math.tan(math.pi / 8.0) * chord_scale
        px = CX + r_mid * math.sin(rad)
        pz = CZ - r_mid * math.cos(rad)

        if seg_idx in (0, 4):
            clamp_box(f"{prefix}_{seg_idx}", (px - half_len, y0, pz - thick / 2), (px + half_len, y1, pz + thick / 2), tile, top_tile)
        elif seg_idx in (2, 6):
            clamp_box(f"{prefix}_{seg_idx}", (px - thick / 2, y0, pz - half_len), (px + thick / 2, y1, pz + half_len), tile, top_tile)
        else:
            mc_ang = -45.0 if seg_idx in (1, 5) else 45.0
            clamp_box(
                f"{prefix}_{seg_idx}",
                (px - half_len, y0, pz - thick / 2),
                (px + half_len, y1, pz + thick / 2),
                tile,
                top_tile,
                rot={"origin": [round(px, 3), round(0.5 * (y0 + y1), 3), round(pz, 3)], "axis": "y", "angle": mc_ang},
            )

    # 1. Under-chassis dark foundation grounding the concave bowl cleanly on y=0
    clamp_box("base_foundation", (-7.5, 0.0, -7.5), (23.5, 0.85, 23.5), "bumper_dark")

    # 2. Stepped 3-Tier Sunken Concave Charcoal Bowl with Continuous Neon Floor Map!
    # Map the 32x32 neon floor map (pixel UV 0..32) across the full inner arena (-9..25, span 34 units):
    #   - Center sunken pit (-1..17, y=0.85..1.15): displays inner red circle & electric-blue crosshair!
    #   - Mid concave dish rings (y=1.15..2.05) + outer neon-red ring shelf (y=2.05..3.05)!
    def arena_uv_for_box(x0: float, z0: float, x1: float, z1: float) -> dict[str, list[float]]:
        # Arena bounds: -9..25 (span 34) -> UV 0..64 px on 128x128 atlas
        def to_uv(val: float) -> float:
            return max(0.0, min(64.0, ((val + 9.0) / 34.0) * 64.0))
        u0, u1 = to_uv(x0), to_uv(x1)
        v0, v1 = to_uv(z0), to_uv(z1)
        return {"up": [u0, v0, u1, v1]}

    # Deepest sunken center dish (y=0.85..1.15)
    clamp_box("dish_center_pit", (-0.5, 0.85, -0.5), (16.5, 1.15, 16.5), "bowl_charcoal", top_tile="arena_floor", uv_override=arena_uv_for_box(-0.5, -0.5, 16.5, 16.5))

    # Tier 1 concave slope bands framing the center pit (y=0.85..1.95) — seamless neon blue crosshairs!
    for name, x0, z0, x1, z1 in (
        ("dish_t1_n", -5.0, -5.0, 21.0, -0.5),
        ("dish_t1_s", -5.0, 16.5, 21.0, 21.0),
        ("dish_t1_w", -5.0, -0.5, -0.5, 16.5),
        ("dish_t1_e", 16.5, -0.5, 21.0, 16.5),
    ):
        clamp_box(name, (x0, 0.85, z0), (x1, 1.95, z1), "bowl_charcoal", top_tile="arena_floor", uv_override=arena_uv_for_box(x0, z0, x1, z1))

    # Tier 2 outer Tornado Ridge dish with the glowing NEON RED/PINK outer ring (y=0.85..2.90)!
    for name, x0, z0, x1, z1 in (
        ("dish_t2_n", -9.0, -9.0, 25.0, -5.0),
        ("dish_t2_s", -9.0, 21.0, 25.0, 25.0),
        ("dish_t2_w", -9.0, -5.0, -5.0, 21.0),
        ("dish_t2_e", 21.0, -5.0, 25.0, 21.0),
    ):
        clamp_box(name, (x0, 0.85, z0), (x1, 2.90, z1), "bowl_charcoal", top_tile="arena_floor", uv_override=arena_uv_for_box(x0, z0, x1, z1))

    # 3. Sleek Low-Profile Octagonal Dark Gunmetal Outer Stadium Frame + Glowing Amber Rim Light Channels!
    # Matches the anime screenshot: glowing amber inner wall channels along sides 0, 1, 2, 6, 7, 3, 5;
    # sleek dark front bridge on side 4; neon-green front-left (5) & front-right (3) indicator bars!
    amber_sides = {0, 1, 2, 6, 7}
    green_indicator_sides = {3, 5}
    for i in range(8):
        # Main low-profile dark gunmetal octagonal chassis wall (r = 17.0..21.2, y = 0.0..4.8)
        add_oct_ring("outer_rim_wall", i, 17.0, 21.2, 0.0, 4.8, "outer_gunmetal", "rim_highlight", chord_scale=1.08)
        # Beveled upper gunmetal deck lip (r = 17.6..20.8, y = 4.8..5.5)
        add_oct_ring("outer_rim_top", i, 17.6, 20.8, 4.8, 5.5, "rim_highlight", "rim_highlight", chord_scale=1.06)

        if i in amber_sides:
            # Glowing golden-amber recessed inner wall light channel (iconic anime arena glow!)
            add_oct_ring("inner_amber_glow", i, 15.8, 17.4, 2.5, 4.85, "glow_amber", "glow_amber", chord_scale=0.92)
        else:
            # Sleek dark charcoal inner wall / front bevel
            add_oct_ring("inner_dark_wall", i, 15.8, 17.4, 2.5, 4.65, "bumper_dark", "outer_gunmetal", chord_scale=0.96)

        if i in green_indicator_sides:
            # Vivid glowing neon-green indicator light bars on the front-left & front-right outer rim!
            add_oct_ring("front_green_led", i, 18.4, 20.6, 5.2, 5.9, "glow_green", "glow_green", chord_scale=0.68)

    # 4. 8 Heavy Protruding Armored Outer Bumper Lugs / Buttresses (signature silhouette from screenshot!)
    for i in range(8):
        ang_deg = i * 45.0 + 22.5
        rad = math.radians(ang_deg)
        r_lug = 21.6
        px = CX + r_lug * math.sin(rad)
        pz = CZ - r_lug * math.cos(rad)
        # Keep lugs strictly inside [-16, 32] with crisp blocky chamfered armor ribs
        clamp_box(f"armor_lug_{i}", (px - 2.1, 0.0, pz - 2.1), (px + 2.1, 3.6, pz + 2.1), "bumper_dark", "outer_gunmetal")

    return els


def export_wbba_stadium() -> None:
    st_png = build_stadium_texture()
    st_icon = build_stadium_item_icon()
    els = build_anime_stadium_elements()

    (ART_TEX / "stadium").mkdir(parents=True, exist_ok=True)
    (ART_TEX / "stadium" / "wbba_beystadium.png").write_bytes(st_png)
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
        f_rects: dict[str, list[float]] = {
            "north": atlas_rect(STADIUM_ATLAS, e["tile"], min(10, dx * 0.6), min(10, dy * 0.6)),
            "south": atlas_rect(STADIUM_ATLAS, e["tile"], min(10, dx * 0.6), min(10, dy * 0.6)),
            "east":  atlas_rect(STADIUM_ATLAS, e["tile"], min(10, dz * 0.6), min(10, dy * 0.6)),
            "west":  atlas_rect(STADIUM_ATLAS, e["tile"], min(10, dz * 0.6), min(10, dy * 0.6)),
            "up":    atlas_rect(STADIUM_ATLAS, e["top_tile"], min(10, dx * 0.6), min(10, dz * 0.6)),
            "down":  atlas_rect(STADIUM_ATLAS, e["tile"], min(10, dx * 0.6), min(10, dz * 0.6)),
        }
        if e.get("uv_override"):
            f_rects.update(e["uv_override"])

        uv_scale = 16.0 / STADIUM_TEX_SIZE
        mc_el: dict[str, Any] = {
            "name": e["name"],
            "from": fr,
            "to": to,
            "faces": {
                fn: {"uv": [round(r[0] * uv_scale, 3), round(r[1] * uv_scale, 3), round(r[2] * uv_scale, 3), round(r[3] * uv_scale, 3)], "texture": "#stadium"}
                for fn, r in f_rects.items()
            },
        }
        if e["rot"] is not None:
            mc_el["rotation"] = e["rot"]
        mc_elements.append(mc_el)

        cid = det_uuid(f"wbba_anime_stadium:{e['name']}:{idx}")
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
        "credit": "Anime WBBA Tournament Beystadium — Beyblade Burst Mod",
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
        json.dumps(
            {
                "variants": {
                    "mode=none": {"model": f"{MOD_ID}:block/wbba_beystadium"},
                    "mode=training": {"model": f"{MOD_ID}:block/wbba_beystadium"},
                    "mode=pvp": {"model": f"{MOD_ID}:block/wbba_beystadium"},
                }
            },
            indent=2,
        ),
        encoding="utf-8",
    )
    (MOD_ASSETS / "models" / "block" / "wbba_beystadium_part.json").write_text(
        json.dumps({"textures": {"particle": f"{MOD_ID}:block/wbba_beystadium"}}, indent=2),
        encoding="utf-8",
    )
    (MOD_ASSETS / "blockstates" / "wbba_beystadium_part.json").write_text(
        json.dumps({"variants": {"": {"model": f"{MOD_ID}:block/wbba_beystadium_part"}}}, indent=2),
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
        "resolution": {"width": STADIUM_TEX_SIZE, "height": STADIUM_TEX_SIZE},
        "elements": bb_elements,
        "outliner": [{
            "name": "stadium_bowl",
            "origin": [0, 0, 0],
            "color": 0,
            "uuid": det_uuid("wbba_anime_stadium:group:stadium_bowl"),
            "export": True,
            "mirror_uv": False,
            "isOpen": True,
            "locked": False,
            "visibility": True,
            "autouv": 0,
            "children": bb_uuids,
        }],
        "textures": [{
            "path": "../../../textures/stadium/wbba_beystadium.png",
            "name": "wbba_beystadium.png",
            "folder": "block",
            "namespace": MOD_ID,
            "id": "0",
            "visible": True,
            "mode": "bitmap",
            "saved": True,
            "uuid": det_uuid("wbba_anime_stadium:tex:0"),
            "relative_path": "../../../textures/stadium/wbba_beystadium.png",
            "source": f"data:image/png;base64,{b64}",
        }],
    }
    st_dir = ART_BB / "stadium" / "wbba_beystadium"
    st_dir.mkdir(parents=True, exist_ok=True)
    (st_dir / "wbba_beystadium.bbmodel").write_text(json.dumps(bb_stadium, indent=2), encoding="utf-8")


def build_brawl_stadium_texture() -> bytes:
    """Paint a crisp 128x128 6-Player Brawl Coliseum texture:
    6 radial electric-cyan lanes, glowing GOLD Center Stage crown ring, crimson outer Tornado Ridge!
    """
    grid = [[(0, 0, 0, 0) for _ in range(STADIUM_TEX_SIZE)] for _ in range(STADIUM_TEX_SIZE)]

    bg_dark = hex_rgba("#1A1D26")
    bg_alt = hex_rgba("#141720")
    crimson = hex_rgba("#FF3448")
    crimson_glow = hex_rgba("#8C1E2E")
    cyan = hex_rgba("#2CE8FF")
    cyan_glow = hex_rgba("#165878")
    gold = hex_rgba("#FFD438")
    gold_glow = hex_rgba("#9C6C14")
    white_spark = hex_rgba("#FFF7CC")

    for y in range(64):
        for x in range(64):
            dx = x - 31.5
            dy = y - 31.5
            r = math.hypot(dx, dy)
            h = pixel_hash(x, y, 888)
            c = bg_dark if (h % 3 != 0) else bg_alt

            # 6 evenly-spaced radial launch lanes (every 60 deg) for 6-Player Brawl!
            if 5.5 < r <= 28.5:
                ang = (math.degrees(math.atan2(dy, dx)) + 360.0) % 60.0
                ang_dist = min(ang, 60.0 - ang)
                arc_px = r * math.radians(ang_dist)
                if arc_px <= 1.85:
                    c = cyan_glow
                if arc_px <= 0.90:
                    c = cyan

            # Outer crimson-red Brawl Tornado Ridge circle (r ≈ 27.2)
            if abs(r - 27.2) < 2.4:
                c = crimson_glow
            if abs(r - 27.2) < 1.25:
                c = crimson

            # Mid Contender Ring subtle cyan dashed track (r ≈ 17.5)
            if abs(r - 17.5) < 0.95 and (int(math.degrees(math.atan2(dy, dx)) + 360) % 24) < 12:
                c = cyan_glow

            # Glowing GOLD King-of-Center Stage ring (r ≈ 9.2)
            if abs(r - 9.2) < 2.0:
                c = gold_glow
            if abs(r - 9.2) < 1.05:
                c = gold

            # Center crown core
            if r < 2.2:
                c = white_spark

            grid[y][x] = c

    def fill_tile_32(ox: int, oy: int, rgba: tuple[int, int, int, int], seed: int, style: str) -> None:
        for ty in (0, 16):
            for tx in (0, 16):
                fill_mc_tile(grid, ox + tx, oy + ty, rgba, seed + tx + ty, style=style)

    fill_tile_32(64, 0, hex_rgba("#2B2F3C"), 911, "shell")    # outer_gunmetal
    fill_tile_32(96, 0, hex_rgba("#161820"), 912, "rubber")   # bumper_dark
    fill_tile_32(64, 32, hex_rgba("#FF3A44"), 913, "gem")     # glow_amber -> crimson brawl rim light!
    fill_tile_32(96, 32, hex_rgba("#2CE8FF"), 914, "gem")     # glow_green -> electric cyan corner LEDs!
    fill_tile_32(0, 64, hex_rgba("#1C202B"), 915, "shell")    # bowl_charcoal
    fill_tile_32(32, 64, hex_rgba("#E0AA28"), 916, "metal")   # rim_highlight -> gold coliseum trim!

    return encode_png(STADIUM_TEX_SIZE, STADIUM_TEX_SIZE, grid)


def build_brawl_stadium_item_icon() -> bytes:
    """Crisp 16x16 Minecraft hotbar icon for the WBBA 6-Player Brawl Coliseum (crimson/gold/cyan)."""
    rim = hex_rgba("#262A36")
    dark = hex_rgba("#141720")
    gold = hex_rgba("#FFD438")
    crimson = hex_rgba("#FF3448")
    cyan = hex_rgba("#2CE8FF")
    grid = [[(0, 0, 0, 0) for _ in range(16)] for _ in range(16)]

    for y in range(1, 15):
        for x in range(1, 15):
            dx = (x - 7.5) / 6.8
            dy = (y - 7.8) / 6.0
            d = math.hypot(dx, dy)
            if d > 1.04:
                continue
            if d > 0.86:
                ang = (math.degrees(math.atan2(dy, dx)) + 360.0) % 60.0
                grid[y][x] = cyan if (ang < 10.0 or ang > 50.0) else rim
            elif d > 0.70:
                grid[y][x] = crimson
            elif d > 0.56:
                grid[y][x] = gold if ((x + y) % 2 == 0) else crimson
            elif abs(d - 0.28) < 0.10:
                grid[y][x] = gold
            else:
                ang = (math.degrees(math.atan2(dy, dx)) + 360.0) % 60.0
                grid[y][x] = cyan if (d > 0.25 and (ang < 8.0 or ang > 52.0)) else dark
    return encode_png(16, 16, grid)


def export_brawl_stadium() -> None:
    st_png = build_brawl_stadium_texture()
    st_icon = build_brawl_stadium_item_icon()
    els = build_anime_stadium_elements()

    (ART_TEX / "stadium").mkdir(parents=True, exist_ok=True)
    (ART_TEX / "stadium" / "wbba_brawl_stadium.png").write_bytes(st_png)
    (MOD_ASSETS / "textures" / "block").mkdir(parents=True, exist_ok=True)
    (MOD_ASSETS / "textures" / "block" / "wbba_brawl_stadium.png").write_bytes(st_png)
    (MOD_ASSETS / "textures" / "item").mkdir(parents=True, exist_ok=True)
    (MOD_ASSETS / "textures" / "item" / "wbba_brawl_stadium.png").write_bytes(st_icon)

    mc_elements: list[dict[str, Any]] = []
    bb_elements: list[dict[str, Any]] = []
    bb_uuids: list[str] = []

    for idx, e in enumerate(els):
        fr, to = e["from"], e["to"]
        dx, dy, dz = to[0] - fr[0], to[1] - fr[1], to[2] - fr[2]
        f_rects: dict[str, list[float]] = {
            "north": atlas_rect(STADIUM_ATLAS, e["tile"], min(10, dx * 0.6), min(10, dy * 0.6)),
            "south": atlas_rect(STADIUM_ATLAS, e["tile"], min(10, dx * 0.6), min(10, dy * 0.6)),
            "east":  atlas_rect(STADIUM_ATLAS, e["tile"], min(10, dz * 0.6), min(10, dy * 0.6)),
            "west":  atlas_rect(STADIUM_ATLAS, e["tile"], min(10, dz * 0.6), min(10, dy * 0.6)),
            "up":    atlas_rect(STADIUM_ATLAS, e["top_tile"], min(10, dx * 0.6), min(10, dz * 0.6)),
            "down":  atlas_rect(STADIUM_ATLAS, e["tile"], min(10, dx * 0.6), min(10, dz * 0.6)),
        }
        if e.get("uv_override"):
            f_rects.update(e["uv_override"])

        uv_scale = 16.0 / STADIUM_TEX_SIZE
        mc_el: dict[str, Any] = {
            "name": e["name"],
            "from": fr,
            "to": to,
            "faces": {
                fn: {"uv": [round(r[0] * uv_scale, 3), round(r[1] * uv_scale, 3), round(r[2] * uv_scale, 3), round(r[3] * uv_scale, 3)], "texture": "#stadium"}
                for fn, r in f_rects.items()
            },
        }
        if e["rot"] is not None:
            mc_el["rotation"] = e["rot"]
        mc_elements.append(mc_el)

        cid = det_uuid(f"wbba_brawl_stadium:{e['name']}:{idx}")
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
        "credit": "Anime WBBA 6-Player Brawl Coliseum — Beyblade Burst Mod",
        "ambientocclusion": True,
        "textures": {
            "stadium": f"{MOD_ID}:block/wbba_brawl_stadium",
            "particle": f"{MOD_ID}:block/wbba_brawl_stadium",
        },
        "elements": mc_elements,
    }
    (MOD_ASSETS / "models" / "block" / "wbba_brawl_stadium.json").write_text(json.dumps(mc_block_model, indent=2), encoding="utf-8")
    (MOD_ASSETS / "blockstates" / "wbba_brawl_stadium.json").write_text(
        json.dumps(
            {
                "variants": {
                    "mode=none": {"model": f"{MOD_ID}:block/wbba_brawl_stadium"},
                    "mode=training": {"model": f"{MOD_ID}:block/wbba_brawl_stadium"},
                    "mode=pvp": {"model": f"{MOD_ID}:block/wbba_brawl_stadium"},
                }
            },
            indent=2,
        ),
        encoding="utf-8",
    )
    (MOD_ASSETS / "models" / "block" / "wbba_brawl_stadium_part.json").write_text(
        json.dumps({"textures": {"particle": f"{MOD_ID}:block/wbba_brawl_stadium"}}, indent=2),
        encoding="utf-8",
    )
    (MOD_ASSETS / "blockstates" / "wbba_brawl_stadium_part.json").write_text(
        json.dumps({"variants": {"": {"model": f"{MOD_ID}:block/wbba_brawl_stadium_part"}}}, indent=2),
        encoding="utf-8",
    )
    (MOD_ASSETS / "models" / "item" / "wbba_brawl_stadium.json").write_text(
        json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD_ID}:item/wbba_brawl_stadium"}}, indent=2),
        encoding="utf-8",
    )

    b64 = base64.b64encode(st_png).decode("ascii")
    bb_stadium = {
        "meta": {"format_version": "4.10", "model_format": "java_block", "box_uv": False},
        "name": "wbba_brawl_stadium",
        "model_identifier": "wbba_brawl_stadium",
        "resolution": {"width": STADIUM_TEX_SIZE, "height": STADIUM_TEX_SIZE},
        "elements": bb_elements,
        "outliner": [{
            "name": "brawl_stadium_bowl",
            "origin": [0, 0, 0],
            "color": 0,
            "uuid": det_uuid("wbba_brawl_stadium:group:stadium_bowl"),
            "export": True,
            "mirror_uv": False,
            "isOpen": True,
            "locked": False,
            "visibility": True,
            "autouv": 0,
            "children": bb_uuids,
        }],
        "textures": [{
            "path": "../../../textures/stadium/wbba_brawl_stadium.png",
            "name": "wbba_brawl_stadium.png",
            "folder": "block",
            "namespace": MOD_ID,
            "id": "0",
            "visible": True,
            "mode": "bitmap",
            "saved": True,
            "uuid": det_uuid("wbba_brawl_stadium:tex:0"),
            "relative_path": "../../../textures/stadium/wbba_brawl_stadium.png",
            "source": f"data:image/png;base64,{b64}",
        }],
    }
    brawl_dir = ART_BB / "stadium" / "wbba_brawl_stadium"
    brawl_dir.mkdir(parents=True, exist_ok=True)
    (brawl_dir / "wbba_brawl_stadium.bbmodel").write_text(json.dumps(bb_stadium, indent=2), encoding="utf-8")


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
        "palette": {"primary": "#383A42", "secondary": "#2E2A6E", "accent": "#9CC8DE", "metal": "#C8D0DC", "grip_dark": "#1E2028", "cord": "#EDF2F8", "led_blue": "#2A68E8"},
    },
    {
        "id": "gold_logger_launcher",
        "display_name": "Gold BeyLogger String Launcher",
        "series": "Beyblade Burst / Evolution",
        "power": 1.65,
        "style": "beylogger_grip",
        "palette": {"primary": "#F29812", "secondary": "#F5BE18", "accent": "#9CC8DE", "metal": "#C8D0DC", "grip_dark": "#1E2028", "cord": "#EDF2F8", "led_blue": "#2A68E8"},
    },
    {
        "id": "blue_logger_launcher",
        "display_name": "Blue BeyLogger String Launcher",
        "series": "Beyblade Burst / Evolution",
        "power": 1.70,
        "style": "beylogger_grip",
        "palette": {"primary": "#1652C8", "secondary": "#1A48B8", "accent": "#9CC8DE", "metal": "#C8D0DC", "grip_dark": "#1E2028", "cord": "#EDF2F8", "led_blue": "#2A68E8"},
    },
    {
        "id": "purple_logger_launcher",
        "display_name": "Purple BeyLogger String Launcher",
        "series": "Beyblade Burst / Evolution",
        "power": 1.70,
        "style": "beylogger_grip",
        "palette": {"primary": "#3A2664", "secondary": "#322068", "accent": "#9CC8DE", "metal": "#C8D0DC", "grip_dark": "#1E2028", "cord": "#EDF2F8", "led_blue": "#2A68E8"},
    },
    {
        "id": "custom_logger_launcher",
        "display_name": "BeyLogger String Launcher",
        "series": "Beyblade Burst / Evolution",
        "power": 1.70,
        "style": "beylogger_grip",
        "dyeable_tiles": ("primary", "secondary"),
        "palette": {"primary": "#F2F4F8", "secondary": "#E8ECF4", "accent": "#9CC8DE", "metal": "#C8D0DC", "grip_dark": "#1E2028", "cord": "#EDF2F8", "led_blue": "#2A68E8"},
    },
    {
        "id": "sword_launcher",
        "display_name": "Xcalibur Sword Launcher",
        "series": "Beyblade Burst / Evolution / Turbo",
        "power": 1.85,
        "style": "sword",
        "dyeable_tiles": ("primary",),
        "palette": {"primary": "#F2F4F8", "secondary": "#1E4FC4", "accent": "#F6C832", "metal": "#DCE4F0", "grip_dark": "#2A1822", "cord": "#F6C832", "led_blue": "#F6C832"},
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
    style = spec["style"]
    els: list[dict[str, Any]] = []

    def lbox(name: str, fr: tuple[float, float, float], to: tuple[float, float, float], tile: str, rot: dict[str, Any] | None = None) -> None:
        els.append({"name": name, "from": [round(v, 3) for v in fr], "to": [round(v, 3) for v in to], "tile": tile, "rot": rot})

    if style == "beylogger_grip":
        lbox("launcher_body_main", (5.2, 4.0, 2.2), (10.8, 6.7, 11.8), "primary")
        lbox("launcher_side_fin_l", (4.6, 4.3, 4.2), (5.4, 6.2, 10.6), "primary")
        lbox("launcher_side_fin_r", (10.6, 4.3, 4.2), (11.4, 6.2, 10.6), "primary")
        lbox("launcher_front_bevel", (5.8, 4.3, 0.8), (10.2, 6.5, 2.4), "primary")
        lbox("spin_drum", (6.0, 3.0, 5.2), (10.0, 4.2, 9.2), "grip_dark")
        lbox("prong_l", (6.3, 1.9, 6.7), (7.2, 3.2, 7.7), "metal")
        lbox("prong_r", (8.8, 1.9, 6.7), (9.7, 3.2, 7.7), "metal")

        lbox("logger_front_shell", (5.3, 6.6, -0.6), (10.7, 9.3, 6.8), "cord")
        lbox("logger_nose_tip", (5.9, 6.9, -1.6), (10.1, 9.0, -0.4), "cord")
        lbox("logger_lcd_screen", (6.1, 9.15, 0.2), (9.9, 9.7, 5.4), "secondary")
        lbox("logger_mid_bridge", (5.5, 6.6, 6.6), (10.5, 9.2, 9.0), "cord")
        lbox("logger_led_blue", (7.4, 9.1, 6.9), (8.6, 9.75, 7.9), "led_blue")
        lbox("logger_sensor_dot", (7.55, 9.1, 8.15), (8.45, 9.6, 8.85), "grip_dark")
        lbox("logger_rear_dome", (5.5, 6.6, 8.8), (10.5, 9.1, 12.6), "cord")
        lbox("logger_rear_cap", (6.0, 6.9, 12.4), (10.0, 8.7, 13.4), "cord")
        for idx_r, rz in enumerate((9.2, 10.4, 11.6)):
            lbox(f"logger_rib_{idx_r}", (5.35, 7.4, rz), (10.65, 9.35, rz + 0.6), "accent")

        lbox("pull_string_shaft", (7.65, 5.05, 11.7), (8.35, 5.75, 16.5), "primary")
        lbox("handle_inner_mid", (5.6, 4.85, 14.3), (10.4, 5.95, 15.1), "primary")
        lbox("handle_inner_l", (4.5, 4.85, 13.7), (5.8, 5.95, 14.7), "primary", rot={"origin": [5.6, 5.4, 14.6], "axis": "y", "angle": 22.5})
        lbox("handle_inner_r", (10.2, 4.85, 13.7), (11.5, 5.95, 14.7), "primary", rot={"origin": [10.4, 5.4, 14.6], "axis": "y", "angle": -22.5})
        lbox("handle_outer_mid", (4.8, 4.85, 16.3), (11.2, 5.95, 17.2), "primary")
        lbox("handle_outer_l", (3.3, 4.85, 15.6), (5.0, 5.95, 16.7), "primary", rot={"origin": [4.8, 5.4, 16.7], "axis": "y", "angle": 22.5})
        lbox("handle_outer_r", (11.0, 4.85, 15.6), (12.7, 5.95, 16.7), "primary", rot={"origin": [11.2, 5.4, 16.7], "axis": "y", "angle": -22.5})

        # Ergonomic black-and-white grip on the RIGHT / OUTSIDE (+X) so the white BeyLogger points straight FRONT (-Z)
        # and the handle sits outside in the Blader's hand just like the Beyblade Burst anime!
        lbox("grip_collar_black", (10.6, 4.6, 7.6), (13.4, 7.4, 10.8), "grip_dark")
        lbox("grip_thumb_tab", (11.4, 4.3, 10.6), (13.2, 6.2, 12.2), "cord")
        lbox("grip_spine_main", (13.2, 5.0, 8.0), (25.8, 7.2, 10.4), "grip_dark")
        lbox("grip_knuckle_arch", (14.2, 4.6, 7.9), (21.5, 5.4, 10.5), "grip_dark")
        lbox("grip_white_side_f", (14.2, 5.25, 7.65), (25.0, 6.85, 8.2), "cord")
        lbox("grip_white_side_b", (14.2, 5.25, 10.2), (25.0, 6.85, 10.75), "cord")
        lbox("grip_white_bot", (14.8, 4.75, 8.2), (24.8, 5.25, 10.2), "cord")
        lbox("grip_end_cap", (25.6, 5.2, 8.3), (27.2, 7.0, 10.1), "grip_dark")
        lbox("grip_pommel_nub", (27.0, 5.6, 8.7), (28.2, 6.6, 9.7), "cord")

    elif style == "sword":
        # Anime-sculpted Xcalibur Sword Launcher (36 elements): tapered broadsword blade, sweeping winged gold crossguard,
        # royal crest medallion, contoured vented dyeable scabbard, ribbed knight grip, winged pommel & ripcord handle!
        # Primary scabbard housing (dye-tintable via primary tile)
        lbox("scabbard_body", (5.2, 5.7, -3.6), (10.8, 9.7, 13.0), "primary")
        lbox("scabbard_bevel_l", (4.6, 6.2, -2.8), (5.4, 9.1, 12.2), "primary")
        lbox("scabbard_bevel_r", (10.6, 6.2, -2.8), (11.4, 9.1, 12.2), "primary")
        lbox("scabbard_front_collar", (4.8, 5.9, -4.4), (11.2, 9.6, -3.2), "accent")
        lbox("scabbard_spine", (6.5, 9.55, -3.4), (9.5, 10.55, 12.4), "secondary")
        lbox("scabbard_spine_ridge", (7.3, 10.4, -2.8), (8.7, 10.95, 11.6), "accent")
        lbox("scabbard_gold_l", (4.35, 6.75, -2.4), (4.95, 8.65, 11.4), "accent")
        lbox("scabbard_gold_r", (11.05, 6.75, -2.4), (11.65, 8.65, 11.4), "accent")
        for idx_v, vz in enumerate((-1.2, 0.8, 2.8)):
            lbox(f"scabbard_vent_{idx_v}", (5.8, 9.45, vz), (10.2, 10.1, vz + 0.9), "grip_dark")

        # Stepped diamond-beveled Xcalibur broadsword blade pointing forward (-Z)
        lbox("blade_base", (5.6, 6.45, -8.4), (10.4, 8.95, -4.2), "metal")
        lbox("blade_fuller_base", (6.7, 6.9, -8.8), (9.3, 9.4, -4.2), "secondary")
        lbox("blade_mid", (6.1, 6.7, -11.8), (9.9, 8.7, -8.2), "metal")
        lbox("blade_fuller_mid", (7.15, 7.1, -12.0), (8.85, 9.1, -8.2), "secondary")
        lbox("blade_taper", (6.7, 6.95, -14.1), (9.3, 8.45, -11.6), "metal")
        lbox("blade_tip", (7.35, 7.25, -15.8), (8.65, 8.15, -13.9), "metal")
        lbox("blade_edge_l", (5.45, 7.35, -11.2), (6.15, 8.05, -4.4), "cord")
        lbox("blade_edge_r", (9.85, 7.35, -11.2), (10.55, 8.05, -4.4), "cord")

        # Sweeping golden winged crossguard + centerpiece royal Xcalibur crest emblem
        lbox("crossguard_hub", (4.8, 6.0, 4.6), (11.2, 10.1, 9.6), "accent")
        lbox("crest_medallion", (6.4, 9.95, 5.4), (9.6, 10.85, 8.8), "secondary")
        lbox("crest_gem", (7.1, 10.65, 6.1), (8.9, 11.25, 8.1), "led_blue")
        lbox("crossguard_wing_l", (1.6, 6.4, 5.2), (5.2, 9.3, 8.8), "accent", rot={"origin": [5.0, 7.8, 7.0], "axis": "y", "angle": -22.5})
        lbox("crossguard_wing_r", (10.8, 6.4, 5.2), (14.4, 9.3, 8.8), "accent", rot={"origin": [11.0, 7.8, 7.0], "axis": "y", "angle": 22.5})
        lbox("crossguard_tip_l", (-0.5, 6.8, 4.4), (2.2, 8.8, 7.4), "secondary", rot={"origin": [1.8, 7.8, 6.2], "axis": "y", "angle": -45.0})
        lbox("crossguard_tip_r", (13.8, 6.8, 4.4), (16.5, 8.8, 7.4), "secondary", rot={"origin": [14.2, 7.8, 6.2], "axis": "y", "angle": 45.0})

        # Underside spin drum & dual lock prongs (exact alignment for loaded 3D Beyblade!)
        lbox("spin_drum", (5.8, 4.4, 4.8), (10.2, 5.7, 9.2), "grip_dark")
        lbox("prong_l", (6.2, 3.0, 6.4), (7.2, 4.6, 7.6), "metal")
        lbox("prong_r", (8.8, 3.0, 6.4), (9.8, 4.6, 7.6), "metal")

        # Contoured ribbed knight hilt, winged golden pommel & ripcord winder T-handle
        lbox("hilt_collar", (5.6, 6.0, 12.8), (10.4, 9.5, 14.0), "accent")
        lbox("hilt_grip", (6.3, 6.45, 13.8), (9.7, 9.15, 20.4), "grip_dark")
        for idx_g, gz in enumerate((14.8, 16.6, 18.4)):
            lbox(f"hilt_rib_{idx_g}", (6.05, 6.25, gz), (9.95, 9.35, gz + 0.7), "primary")
        lbox("hilt_pommel", (5.5, 5.85, 20.2), (10.5, 9.75, 22.6), "accent")
        lbox("hilt_pommel_gem", (6.7, 6.8, 22.4), (9.3, 8.8, 23.6), "secondary")
        lbox("ripcord_handle_stem", (10.8, 7.2, 10.6), (13.8, 8.3, 11.8), "metal")
        lbox("ripcord_handle_bar", (13.4, 6.8, 8.8), (14.6, 8.7, 13.6), "accent")

    return els


def export_launchers() -> None:
    (ART_TEX / "launchers").mkdir(parents=True, exist_ok=True)
    (MOD_ASSETS / "textures" / "item").mkdir(parents=True, exist_ok=True)
    (MOD_ASSETS / "models" / "item").mkdir(parents=True, exist_ok=True)

    for spec in LAUNCHERS:
        lid = spec["id"]
        png = build_launcher_texture(spec)
        els = build_launcher_elements(spec)

        (ART_TEX / "launchers" / f"{lid}.png").write_bytes(png)
        (MOD_ASSETS / "textures" / "item" / f"{lid}.png").write_bytes(png)

        mc_elements: list[dict[str, Any]] = []
        bb_elements: list[dict[str, Any]] = []
        bb_uuids: list[str] = []

        dyeable_tiles = set(spec.get("dyeable_tiles", ()))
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
            tinted = e["tile"] in dyeable_tiles
            mc_el: dict[str, Any] = {
                "name": e["name"],
                "from": fr,
                "to": to,
                "faces": {
                    fn: (
                        {"uv": [r[0] * 0.25, r[1] * 0.25, r[2] * 0.25, r[3] * 0.25], "texture": "#launcher", "tintindex": 0}
                        if tinted else
                        {"uv": [r[0] * 0.25, r[1] * 0.25, r[2] * 0.25, r[3] * 0.25], "texture": "#launcher"}
                    )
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

        if spec["style"] == "sword":
            # Sword Launcher: R_x(90) maps blade (-Z) -> forward (+Y_hand), top (+Y) -> up (+Z_hand), prongs (-Y) -> down (-Z_hand).
            # Hilt center (8, 7.8, 17) lands squarely inside the player's fist.
            display = {
                "thirdperson_righthand": {"rotation": [90, 0, 0], "translation": [0.0, 5.6, 0.6], "scale": [0.62, 0.62, 0.62]},
                "thirdperson_lefthand": {"rotation": [90, 0, 0], "translation": [0.0, 5.6, 0.6], "scale": [0.62, 0.62, 0.62]},
                "firstperson_righthand": {"rotation": [6, -12, 0], "translation": [1.5, 2.5, -4.5], "scale": [0.58, 0.58, 0.58]},
                "firstperson_lefthand": {"rotation": [6, -12, 0], "translation": [1.5, 2.5, -4.5], "scale": [0.58, 0.58, 0.58]},
                "gui": {"rotation": [30, 225, 0], "translation": [0, 0, 0], "scale": [0.50, 0.50, 0.50]},
                "ground": {"translation": [0, 2.5, 0], "scale": [0.45, 0.45, 0.45]},
            }
        else:
            # BeyLogger + Grip: White BeyLogger nose (-Z) points STRAIGHT FRONT, grip (+X) sits OUTSIDE in the player's hand,
            # prongs + loaded 3D Beyblade hang straight DOWN underneath, pull T-handle (+Z) faces back toward pulling hand!
            display = {
                "thirdperson_righthand": {"rotation": [90, 0, 0], "translation": [-7.4, 0.8, 1.7], "scale": [0.62, 0.62, 0.62]},
                "thirdperson_lefthand": {"rotation": [90, 0, 0], "translation": [7.4, 0.8, 1.7], "scale": [0.62, 0.62, 0.62]},
                "firstperson_righthand": {"rotation": [8, -10, 0], "translation": [-4.6, 3.2, -1.2], "scale": [0.58, 0.58, 0.58]},
                "firstperson_lefthand": {"rotation": [8, 10, 0], "translation": [4.6, 3.2, -1.2], "scale": [0.58, 0.58, 0.58]},
                "gui": {"rotation": [30, 225, 0], "translation": [-2.2, 0.5, 0], "scale": [0.46, 0.46, 0.46]},
                "ground": {"translation": [-1.5, 2.5, 0], "scale": [0.45, 0.45, 0.45]},
            }

        mc_item_model = {
            "credit": f"{spec['display_name']} — Beyblade Burst Mod",
            "textures": {"launcher": f"{MOD_ID}:item/{lid}", "particle": f"{MOD_ID}:item/{lid}"},
            "elements": mc_elements,
            "display": display,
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
                "path": f"../../../textures/launchers/{lid}.png",
                "name": f"{lid}.png",
                "folder": "item",
                "namespace": MOD_ID,
                "id": "0",
                "visible": True,
                "mode": "bitmap",
                "saved": True,
                "uuid": det_uuid(f"launcher:{lid}:tex:0"),
                "relative_path": f"../../../textures/launchers/{lid}.png",
                "source": f"data:image/png;base64,{b64}",
            }],
        }
        ldir = ART_BB / "launchers" / lid
        ldir.mkdir(parents=True, exist_ok=True)
        (ldir / f"{lid}.bbmodel").write_text(json.dumps(bb_model, indent=2), encoding="utf-8")


# ==============================================================================
# 3. 1x2 BEYBLADE WORKBENCH (LEFT + RIGHT HALVES) & MODULAR PART ICONS (HEAD/BODY/DRIVER)
# ==============================================================================

def build_workbench_texture() -> bytes:
    """Paint a crisp 64x64 Minecraft-native WBBA Beyblade Workshop texture atlas."""
    grid = [[(0, 0, 0, 0) for _ in range(TEX_SIZE)] for _ in range(TEX_SIZE)]
    fill_mc_tile(grid, 0, 0, hex_rgba("#242834"), 1101, style="rubber")    # steel_dark
    fill_mc_tile(grid, 16, 0, hex_rgba("#384256"), 1102, style="shell")    # bench_top
    fill_mc_tile(grid, 48, 0, hex_rgba("#F2B828"), 1103, style="metal")    # gold_trim
    fill_mc_tile(grid, 0, 16, hex_rgba("#38D8FF"), 1104, style="gem")      # cyan_led
    fill_mc_tile(grid, 16, 16, hex_rgba("#C4CEDC"), 1105, style="metal")   # metal_silver
    fill_mc_tile(grid, 32, 16, hex_rgba("#2E3546"), 1106, style="shell")   # drawer_front

    # Paint crisp 16x16 holographic Beyblade Assembly Pad at (32, 0)
    bg = hex_rgba("#1A2232")
    cyan = hex_rgba("#38DCFF")
    gold = hex_rgba("#FFD038")
    for y in range(16):
        for x in range(16):
            dx = x - 7.5
            dy = y - 7.5
            r = math.hypot(dx, dy)
            c = bg
            if abs(r - 6.2) < 0.85:
                c = cyan
            elif abs(r - 3.0) < 0.75:
                c = gold
            elif (abs(dx) < 0.65 or abs(dy) < 0.65) and r < 6.4:
                c = hex_rgba("#246894")
            if r < 1.2:
                c = hex_rgba("#EAF8FF")
            grid[y][32 + x] = c

    return encode_png(TEX_SIZE, TEX_SIZE, grid)


def paint_pixel_icon(rows: list[str], colors: dict[str, tuple[int, int, int, int]]) -> bytes:
    grid = [[(0, 0, 0, 0) for _ in range(16)] for _ in range(16)]
    for y, row in enumerate(rows[:16]):
        for x, ch in enumerate(row[:16]):
            if ch in colors:
                grid[y][x] = colors[ch]
    return encode_png(16, 16, grid)


def export_workbench_and_parts() -> None:
    wb_png = build_workbench_texture()
    (ART_TEX / "workbench").mkdir(parents=True, exist_ok=True)
    (ART_TEX / "workbench" / "beyblade_workbench.png").write_bytes(wb_png)
    (MOD_ASSETS / "textures" / "block" / "beyblade_workbench.png").write_bytes(wb_png)

    def make_half(side: str) -> list[dict[str, Any]]:
        els: list[dict[str, Any]] = []

        def wbox(name: str, fr: tuple[float, float, float], to: tuple[float, float, float], tile: str, top_tile: str | None = None, full_top: bool = False) -> None:
            els.append({"name": name, "from": [round(v, 3) for v in fr], "to": [round(v, 3) for v in to], "tile": tile, "top_tile": top_tile or tile, "full_top": full_top})

        if side == "left":
            # Left legs, cabinet drawer, tabletop, glowing Assembly Pad & blueprint backboard
            wbox("leg_fl", (0.5, 0.0, 13.0), (2.8, 11.0, 15.5), "steel_dark")
            wbox("leg_bl", (0.5, 0.0, 0.5), (2.8, 11.0, 3.0), "steel_dark")
            wbox("shelf_l", (1.2, 2.2, 1.5), (16.0, 3.6, 14.5), "steel_dark")
            wbox("cabinet_l", (2.0, 4.0, 2.0), (14.5, 11.0, 14.2), "drawer_front")
            wbox("drawer_handle_l", (5.5, 7.2, 14.2), (11.0, 8.4, 14.9), "gold_trim")
            wbox("top_l", (0.0, 11.0, 0.0), (16.0, 13.5, 16.0), "steel_dark", top_tile="bench_top")
            wbox("front_trim_l", (0.0, 11.6, 15.8), (16.0, 12.8, 16.2), "gold_trim")
            # Glowing holographic Beyblade Assembly Pad + vice clamps
            wbox("holo_pad", (3.0, 13.5, 4.0), (13.0, 13.9, 14.0), "cyan_led", top_tile="holo_pad", full_top=True)
            wbox("clamp_l", (1.5, 13.5, 7.5), (3.0, 14.8, 10.5), "metal_silver")
            wbox("clamp_r", (13.0, 13.5, 7.5), (14.5, 14.8, 10.5), "metal_silver")
            # Upright Workshop Blueprint Console backboard
            wbox("back_panel_l", (0.2, 13.5, 0.4), (16.0, 20.5, 2.0), "steel_dark")
            wbox("blueprint_screen", (2.0, 14.5, 1.9), (14.5, 19.3, 2.3), "cyan_led", top_tile="holo_pad")
            wbox("back_cap_l", (0.0, 20.5, 0.2), (16.0, 21.4, 2.4), "gold_trim")
        else:
            # Right legs, dual drawers, Forge Disc anvil press, Driver precision tray & tool rack
            wbox("leg_fr", (13.2, 0.0, 13.0), (15.5, 11.0, 15.5), "steel_dark")
            wbox("leg_br", (13.2, 0.0, 0.5), (15.5, 11.0, 3.0), "steel_dark")
            wbox("shelf_r", (0.0, 2.2, 1.5), (14.8, 3.6, 14.5), "steel_dark")
            wbox("cabinet_r", (1.5, 4.0, 2.0), (14.0, 11.0, 14.2), "drawer_front")
            wbox("drawer_handle_r1", (4.5, 8.4, 14.2), (10.5, 9.4, 14.9), "gold_trim")
            wbox("drawer_handle_r2", (4.5, 5.4, 14.2), (10.5, 6.4, 14.9), "gold_trim")
            wbox("top_r", (0.0, 11.0, 0.0), (16.0, 13.5, 16.0), "steel_dark", top_tile="bench_top")
            wbox("front_trim_r", (0.0, 11.6, 15.8), (16.0, 12.8, 16.2), "gold_trim")
            # Forge Disc metal die press + Driver spindle tray
            wbox("anvil_base", (1.8, 13.5, 4.8), (7.5, 14.8, 11.2), "steel_dark")
            wbox("anvil_plate", (2.4, 14.8, 5.4), (6.9, 15.9, 10.6), "metal_silver")
            wbox("driver_tray", (8.8, 13.5, 5.2), (14.4, 14.3, 12.5), "steel_dark")
            wbox("spindle_1", (9.8, 14.3, 6.4), (11.2, 15.6, 7.8), "cyan_led")
            wbox("spindle_2", (12.0, 14.3, 6.4), (13.4, 15.6, 7.8), "gold_trim")
            wbox("spindle_3", (10.9, 14.3, 9.6), (12.3, 15.6, 11.0), "metal_silver")
            # Upright Tool Rack & LED strip
            wbox("back_panel_r", (0.0, 13.5, 0.4), (15.8, 20.5, 2.0), "steel_dark")
            wbox("led_bar_r", (1.2, 18.4, 1.9), (14.4, 19.4, 2.4), "cyan_led")
            wbox("tool_wrench", (3.2, 14.6, 1.9), (4.6, 17.8, 2.5), "metal_silver")
            wbox("tool_driver", (7.2, 14.6, 1.9), (8.4, 17.6, 2.5), "gold_trim")
            wbox("tool_gauge", (11.0, 14.8, 1.9), (13.6, 17.6, 2.5), "metal_silver")
            wbox("back_cap_r", (0.0, 20.5, 0.2), (16.0, 21.4, 2.4), "gold_trim")
        return els

    bb_elements: list[dict[str, Any]] = []
    bb_uuids: list[str] = []
    for side_idx, side in enumerate(("left", "right")):
        els = make_half(side)
        mc_els: list[dict[str, Any]] = []
        for idx, e in enumerate(els):
            fr, to = e["from"], e["to"]
            dx, dy, dz = to[0] - fr[0], to[1] - fr[1], to[2] - fr[2]
            f_rects = {
                "north": atlas_rect(WORKBENCH_ATLAS, e["tile"], dx, dy),
                "south": atlas_rect(WORKBENCH_ATLAS, e["tile"], dx, dy),
                "east":  atlas_rect(WORKBENCH_ATLAS, e["tile"], dz, dy),
                "west":  atlas_rect(WORKBENCH_ATLAS, e["tile"], dz, dy),
                "up":    atlas_rect(WORKBENCH_ATLAS, e["top_tile"], dx, dz, full=e["full_top"]),
                "down":  atlas_rect(WORKBENCH_ATLAS, e["tile"], dx, dz),
            }
            mc_els.append({
                "name": e["name"],
                "from": fr,
                "to": to,
                "faces": {fn: {"uv": [round(r[0] * 0.25, 3), round(r[1] * 0.25, 3), round(r[2] * 0.25, 3), round(r[3] * 0.25, 3)], "texture": "#bench"} for fn, r in f_rects.items()},
            })
            cid = det_uuid(f"beyblade_workbench:{side}:{e['name']}:{idx}")
            bb_uuids.append(cid)
            x_shift = -16.0 if side == "left" else 0.0
            b_fr = [round(fr[0] + x_shift, 3), fr[1], round(fr[2] - 8.0, 3)]
            b_to = [round(to[0] + x_shift, 3), to[1], round(to[2] - 8.0, 3)]
            bb_elements.append({
                "name": e["name"], "box_uv": False, "rescale": False, "locked": False,
                "from": b_fr, "to": b_to, "autouv": 0, "color": side_idx,
                "origin": [round((b_fr[0] + b_to[0]) / 2, 3), round((b_fr[1] + b_to[1]) / 2, 3), round((b_fr[2] + b_to[2]) / 2, 3)],
                "rotation": [0.0, 0.0, 0.0],
                "faces": {fn: {"uv": r, "texture": 0} for fn, r in f_rects.items()},
                "type": "cube", "uuid": cid,
            })

        mc_model = {
            "credit": f"Beyblade Workbench ({side}) — Beyblade Burst Mod",
            "ambientocclusion": True,
            "textures": {"bench": f"{MOD_ID}:block/beyblade_workbench", "particle": f"{MOD_ID}:block/beyblade_workbench"},
            "elements": mc_els,
        }
        (MOD_ASSETS / "models" / "block" / f"beyblade_workbench_{side}.json").write_text(json.dumps(mc_model, indent=2), encoding="utf-8")

    # 8-state blockstate (facing N/E/S/W x part left/right)
    variants: dict[str, dict[str, Any]] = {}
    for facing, y_rot in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for part in ("left", "right"):
            v: dict[str, Any] = {"model": f"{MOD_ID}:block/beyblade_workbench_{part}"}
            if y_rot:
                v["y"] = y_rot
            variants[f"facing={facing},part={part}"] = v
    (MOD_ASSETS / "blockstates" / "beyblade_workbench.json").write_text(json.dumps({"variants": variants}, indent=2), encoding="utf-8")

    # Crisp 16x16 item icons for Workbench + Modular Head / Body / Driver parts
    wb_icon = paint_pixel_icon([
        "................",
        ".GGGGGGGGGGGGGG.",
        ".SDDDDDDDDDDDDS.",
        ".SDCCCCDDSSCCDS.",
        ".SDCCCCDDSSGGDS.",
        ".SDDDDDDDDDDDDS.",
        ".BBBBBBBBBBBBBB.",
        ".BCCCBBBBSSSSBB.",
        ".GGGGGGGGGGGGGG.",
        ".S..DDDDDDDD..S.",
        ".S..DDGGGGDD..S.",
        ".S..DDDDDDDD..S.",
        ".S..SSSSSSSS..S.",
        ".S............S.",
        ".S............S.",
        "................",
    ], {
        "S": hex_rgba("#222634"), "D": hex_rgba("#2F3648"), "B": hex_rgba("#445068"),
        "C": hex_rgba("#38DCFF"), "G": hex_rgba("#F4C028"),
    })
    head_icon = paint_pixel_icon([
        "......GGGG......",
        "....GGCCCCGG....",
        "...GCCBBBBCCG...",
        "..GCBBGGGGGBCG..",
        ".GCBBGWWWWGBBCG.",
        ".GCBGGWBBWGGCBG.",
        "GCBBGWBBBBWGBBCG",
        "GCBBGWBBBBWGBBCG",
        ".GCBGGWBBWGGCBG.",
        ".GCBBGWWWWGBBCG.",
        "..GCBBGGGGGBCG..",
        "...GCCBBBBCCG...",
        "....GGCCCCGG....",
        "......GGGG......",
        "................",
        "................",
    ], {
        "G": hex_rgba("#F6C430"), "C": hex_rgba("#40D8FF"), "B": hex_rgba("#1C58D6"), "W": hex_rgba("#FFF6D0"),
    })
    body_icon = paint_pixel_icon([
        "................",
        ".....SSSSSS.....",
        "...SSLLLLLLSS...",
        "..SLWWLLLLWWLS..",
        ".SLWLLDDDDLLWLS.",
        ".SLLLD....DLLLS.",
        ".SLLD..GG..DLLS.",
        ".SLLD..GG..DLLS.",
        ".SLLLD....DLLLS.",
        ".SLWLLDDDDLLWLS.",
        "..SLWWLLLLWWLS..",
        "...SSLLLLLLSS...",
        ".....SSSSSS.....",
        "................",
        "................",
        "................",
    ], {
        "S": hex_rgba("#6E788A"), "L": hex_rgba("#BAC4D4"), "W": hex_rgba("#EBF2FC"),
        "D": hex_rgba("#3E4656"), "G": hex_rgba("#F2BC2C"),
    })
    driver_icon = paint_pixel_icon([
        "................",
        "....GGGGGGGG....",
        "...GBBBBBBBBG...",
        "...GBCCCCCCBG...",
        "....GBBBBBBG....",
        ".....GBBBBG.....",
        ".....GBBBBG.....",
        "....GGRRRRGG....",
        "....GRRRRRRG....",
        ".....GRRRRG.....",
        ".....GRRRRG.....",
        "......GRRG......",
        "......GRRG......",
        ".......GG.......",
        "................",
        "................",
    ], {
        "G": hex_rgba("#F2C030"), "B": hex_rgba("#1D56CE"), "C": hex_rgba("#46D6FF"), "R": hex_rgba("#E02C3C"),
    })

    for item_id, png_bytes in (
        ("beyblade_workbench", wb_icon),
        ("beyblade_head", head_icon),
        ("beyblade_body", body_icon),
        ("beyblade_driver", driver_icon),
    ):
        (MOD_ASSETS / "textures" / "item" / f"{item_id}.png").write_bytes(png_bytes)
        if item_id == "beyblade_workbench":
            (MOD_ASSETS / "models" / "item" / f"{item_id}.json").write_text(
                json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD_ID}:item/{item_id}"}}, indent=2),
                encoding="utf-8",
            )
        else:
            gui_rot = [24, 38, 0] if item_id == "beyblade_driver" else [54, 35, 0]
            gui_scale = [1.40, 1.40, 1.40] if item_id != "beyblade_body" else [1.45, 1.45, 1.45]
            part_model = {
                "parent": "minecraft:builtin/entity",
                "gui_light": "side",
                "textures": {"particle": f"{MOD_ID}:item/{item_id}"},
                "display": {
                    "gui": {"rotation": gui_rot, "translation": [0, 0.5, 0], "scale": gui_scale},
                    "firstperson_righthand": {"rotation": [36, 20, -10], "translation": [0.5, 3.0, 0.5], "scale": [1.05, 1.05, 1.05]},
                    "firstperson_lefthand": {"rotation": [36, -20, 10], "translation": [0.5, 3.0, 0.5], "scale": [1.05, 1.05, 1.05]},
                    "thirdperson_righthand": {"rotation": [75, 0, 0], "translation": [0.0, 2.5, 1.2], "scale": [0.85, 0.85, 0.85]},
                    "thirdperson_lefthand": {"rotation": [75, 0, 0], "translation": [0.0, 2.5, 1.2], "scale": [0.85, 0.85, 0.85]},
                    "ground": {"rotation": [0, 0, 0], "translation": [0, 2.0, 0], "scale": [0.95, 0.95, 0.95]},
                    "fixed": {"rotation": [90 if item_id != "beyblade_driver" else 15, 0, 0], "translation": [0, 0, -1.5], "scale": [1.35, 1.35, 1.35]},
                },
            }
            (MOD_ASSETS / "models" / "item" / f"{item_id}.json").write_text(json.dumps(part_model, indent=2), encoding="utf-8")

    b64 = base64.b64encode(wb_png).decode("ascii")
    bb_wb = {
        "meta": {"format_version": "4.10", "model_format": "java_block", "box_uv": False},
        "name": "beyblade_workbench",
        "model_identifier": "beyblade_workbench",
        "resolution": {"width": TEX_SIZE, "height": TEX_SIZE},
        "elements": bb_elements,
        "outliner": [{
            "name": "beyblade_workbench_1x2", "origin": [0, 0, 0], "color": 0,
            "uuid": det_uuid("beyblade_workbench:group"), "export": True, "mirror_uv": False,
            "isOpen": True, "locked": False, "visibility": True, "autouv": 0, "children": bb_uuids,
        }],
        "textures": [{
            "path": "../../../textures/workbench/beyblade_workbench.png",
            "name": "beyblade_workbench.png", "folder": "block", "namespace": MOD_ID,
            "id": "0", "visible": True, "mode": "bitmap", "saved": True,
            "uuid": det_uuid("beyblade_workbench:tex:0"),
            "relative_path": "../../../textures/workbench/beyblade_workbench.png",
            "source": f"data:image/png;base64,{b64}",
        }],
    }
    wb_dir = ART_BB / "workbench"
    wb_dir.mkdir(parents=True, exist_ok=True)
    (wb_dir / "beyblade_workbench.bbmodel").write_text(json.dumps(bb_wb, indent=2), encoding="utf-8")

    # === 1x1 BEY LAUNCHER WORKBENCH (for crafting 16-color dyeable Launchers!) ===
    lwb_els: list[dict[str, Any]] = []

    def lwbox(name: str, fr: tuple[float, float, float], to: tuple[float, float, float], tile: str, top_tile: str | None = None) -> None:
        lwb_els.append({"name": name, "from": [round(v, 3) for v in fr], "to": [round(v, 3) for v in to], "tile": tile, "top_tile": top_tile or tile})

    lwbox("leg_fl", (0.6, 0.0, 12.8), (2.8, 11.0, 15.2), "steel_dark")
    lwbox("leg_fr", (13.2, 0.0, 12.8), (15.4, 11.0, 15.2), "steel_dark")
    lwbox("leg_bl", (0.6, 0.0, 0.8), (2.8, 11.0, 3.2), "steel_dark")
    lwbox("leg_br", (13.2, 0.0, 0.8), (15.4, 11.0, 3.2), "steel_dark")
    lwbox("lower_shelf", (1.2, 2.2, 1.5), (14.8, 3.5, 14.5), "steel_dark")
    lwbox("drawer_body", (2.0, 4.2, 2.0), (14.0, 11.0, 14.0), "drawer_front")
    lwbox("drawer_pull", (5.2, 7.2, 14.0), (10.8, 8.4, 14.7), "gold_trim")
    lwbox("tabletop", (0.0, 11.0, 0.0), (16.0, 13.5, 16.0), "steel_dark", top_tile="bench_top")
    lwbox("front_gold_trim", (0.0, 11.6, 15.8), (16.0, 12.8, 16.2), "gold_trim")
    # Center Launcher Cradle Stand + Calibration Ring
    lwbox("cradle_base", (4.8, 13.5, 5.2), (11.2, 14.5, 12.2), "metal_silver")
    lwbox("cradle_post_l", (5.0, 14.5, 7.5), (6.2, 16.8, 9.8), "steel_dark")
    lwbox("cradle_post_r", (9.8, 14.5, 7.5), (11.0, 16.8, 9.8), "steel_dark")
    lwbox("cradle_bar", (5.0, 16.2, 7.8), (11.0, 17.2, 9.5), "gold_trim")
    # Left Dye-Mixer Tray + Right String Spool Reel
    lwbox("dye_tray", (1.0, 13.5, 5.5), (4.0, 14.4, 12.5), "steel_dark")
    lwbox("dye_pot_1", (1.5, 14.4, 6.2), (3.5, 15.4, 8.2), "cyan_led")
    lwbox("dye_pot_2", (1.5, 14.4, 9.6), (3.5, 15.4, 11.6), "gold_trim")
    lwbox("string_spool_base", (12.0, 13.5, 6.0), (15.0, 14.6, 11.5), "steel_dark")
    lwbox("string_spool_drum", (12.6, 14.6, 7.2), (14.4, 16.6, 10.2), "metal_silver")
    # Back console bar
    lwbox("back_console", (0.4, 13.5, 0.5), (15.6, 19.2, 2.2), "steel_dark")
    lwbox("back_led", (2.0, 16.8, 2.0), (14.0, 17.9, 2.5), "cyan_led")
    lwbox("back_cap", (0.2, 19.2, 0.3), (15.8, 20.0, 2.5), "gold_trim")

    lwb_mc_els: list[dict[str, Any]] = []
    for e in lwb_els:
        fr, to = e["from"], e["to"]
        dx, dy, dz = to[0] - fr[0], to[1] - fr[1], to[2] - fr[2]
        f_rects = {
            "north": atlas_rect(WORKBENCH_ATLAS, e["tile"], dx, dy),
            "south": atlas_rect(WORKBENCH_ATLAS, e["tile"], dx, dy),
            "east":  atlas_rect(WORKBENCH_ATLAS, e["tile"], dz, dy),
            "west":  atlas_rect(WORKBENCH_ATLAS, e["tile"], dz, dy),
            "up":    atlas_rect(WORKBENCH_ATLAS, e["top_tile"], dx, dz),
            "down":  atlas_rect(WORKBENCH_ATLAS, e["tile"], dx, dz),
        }
        lwb_mc_els.append({
            "name": e["name"], "from": fr, "to": to,
            "faces": {fn: {"uv": [round(r[0] * 0.25, 3), round(r[1] * 0.25, 3), round(r[2] * 0.25, 3), round(r[3] * 0.25, 3)], "texture": "#bench"} for fn, r in f_rects.items()},
        })

    (MOD_ASSETS / "models" / "block" / "bey_launcher_workbench.json").write_text(
        json.dumps({
            "credit": "Bey Launcher Workbench — Beyblade Burst Mod",
            "ambientocclusion": True,
            "textures": {"bench": f"{MOD_ID}:block/beyblade_workbench", "particle": f"{MOD_ID}:block/beyblade_workbench"},
            "elements": lwb_mc_els,
        }, indent=2),
        encoding="utf-8",
    )
    lwb_variants: dict[str, dict[str, Any]] = {}
    for facing, y_rot in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        v: dict[str, Any] = {"model": f"{MOD_ID}:block/bey_launcher_workbench"}
        if y_rot:
            v["y"] = y_rot
        lwb_variants[f"facing={facing}"] = v
    (MOD_ASSETS / "blockstates" / "bey_launcher_workbench.json").write_text(json.dumps({"variants": lwb_variants}, indent=2), encoding="utf-8")

    lwb_icon = paint_pixel_icon([
        "................",
        "..GGGGGGGGGGGG..",
        "..SDCCCCCCCCDS..",
        "..SDDDDDDDDDDS..",
        "..SS..GGGG..SS..",
        "..CC..SMMS..MM..",
        ".BBBBBBBBBBBBBB.",
        ".BCCCBBBBSSMMBB.",
        ".GGGGGGGGGGGGGG.",
        "..S.DDDDDDDD.S..",
        "..S.DDGGGGDD.S..",
        "..S.DDDDDDDD.S..",
        "..S.SSSSSSSS.S..",
        "..S..........S..",
        "..S..........S..",
        "................",
    ], {
        "S": hex_rgba("#222634"), "D": hex_rgba("#2F3648"), "B": hex_rgba("#445068"),
        "C": hex_rgba("#38DCFF"), "G": hex_rgba("#F4C028"), "M": hex_rgba("#D0D8E4"),
    })
    (MOD_ASSETS / "textures" / "item" / "bey_launcher_workbench.png").write_bytes(lwb_icon)
    (MOD_ASSETS / "models" / "item" / "bey_launcher_workbench.json").write_text(
        json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD_ID}:item/bey_launcher_workbench"}}, indent=2),
        encoding="utf-8",
    )


def build_blader_npc_skin(
    hair_hex: str,
    band_hex: str,
    jacket_hex: str,
    trim_hex: str,
    shirt_hex: str,
    pants_hex: str,
    skin_hex: str,
    eye_hex: str,
) -> bytes:
    """Paint a crisp 64x64 Minecraft PlayerModel skin for an Arena Blader NPC."""
    grid = [[(0, 0, 0, 0) for _ in range(64)] for _ in range(64)]
    hair = hex_rgba(hair_hex)
    hair_dk = tuple(max(0, int(c * 0.78)) if i < 3 else 255 for i, c in enumerate(hair))
    band = hex_rgba(band_hex)
    jacket = hex_rgba(jacket_hex)
    jacket_dk = tuple(max(0, int(c * 0.80)) if i < 3 else 255 for i, c in enumerate(jacket))
    trim = hex_rgba(trim_hex)
    shirt = hex_rgba(shirt_hex)
    pants = hex_rgba(pants_hex)
    pants_dk = tuple(max(0, int(c * 0.80)) if i < 3 else 255 for i, c in enumerate(pants))
    skin = hex_rgba(skin_hex)
    skin_sh = tuple(max(0, int(c * 0.88)) if i < 3 else 255 for i, c in enumerate(skin))
    eye = hex_rgba(eye_hex)
    white = hex_rgba("#F4F6FA")
    glove = hex_rgba("#232732")
    shoe = hex_rgba("#EAEFF5")

    def rect(x0: int, y0: int, w: int, h: int, rgba: tuple[int, int, int, int]) -> None:
        for yy in range(y0, y0 + h):
            for xx in range(x0, x0 + w):
                if 0 <= xx < 64 and 0 <= yy < 64:
                    grid[yy][xx] = rgba

    # HEAD (0..31, 0..15)
    rect(8, 0, 8, 8, hair)       # top
    rect(16, 0, 8, 8, skin_sh)   # bottom
    rect(0, 8, 8, 8, hair)       # right side
    rect(16, 8, 8, 8, hair)      # left side
    rect(24, 8, 8, 8, hair_dk)   # back
    rect(8, 8, 8, 8, skin)       # front face
    # Hair bangs & headband across face/sides/back
    rect(8, 8, 8, 2, hair)
    rect(8, 10, 1, 1, hair)
    rect(15, 10, 1, 1, hair)
    rect(0, 10, 32, 1, band)
    rect(11, 10, 2, 1, trim)     # headband emblem
    # Anime Minecraft eyes (2x1 white+iris) + slight smile
    grid[12][9] = white; grid[12][10] = eye
    grid[12][13] = eye; grid[12][14] = white
    grid[14][11] = skin_sh; grid[14][12] = skin_sh
    # Side skin ears/cheek below hair
    rect(0, 12, 4, 4, skin)
    rect(20, 12, 4, 4, skin)

    # TORSO (16..39, 16..31) — open anime Blader jacket over athletic inner shirt + WBBA crest
    rect(20, 16, 8, 4, jacket_dk)   # top
    rect(28, 16, 8, 4, pants)       # bottom
    rect(16, 20, 4, 12, jacket_dk)  # right side
    rect(28, 20, 4, 12, jacket_dk)  # left side
    rect(32, 20, 8, 12, jacket)     # back
    rect(34, 23, 4, 4, trim)        # back WBBA crest
    rect(20, 20, 8, 12, jacket)     # front jacket
    rect(22, 20, 4, 10, shirt)      # inner tee
    rect(21, 20, 1, 10, trim)       # left lapel trim
    rect(26, 20, 1, 10, trim)       # right lapel trim
    rect(20, 30, 8, 2, glove)       # belt
    rect(23, 30, 2, 2, trim)        # belt buckle

    # RIGHT LEG (0..15, 16..31) & LEFT LEG (16..31, 48..63)
    for lx, ly in ((0, 16), (16, 48)):
        rect(lx + 4, ly, 4, 4, pants_dk)
        rect(lx + 8, ly, 4, 4, glove)
        rect(lx, ly + 4, 16, 9, pants)
        rect(lx, ly + 13, 16, 3, shoe)
        rect(lx, ly + 13, 16, 1, jacket)

    # RIGHT ARM (40..55, 16..31) & LEFT ARM (32..47, 48..63)
    for ax, ay in ((40, 16), (32, 48)):
        rect(ax + 4, ay, 4, 4, jacket)
        rect(ax + 8, ay, 4, 4, skin_sh)
        rect(ax, ay + 4, 16, 6, jacket)
        rect(ax, ay + 9, 16, 1, trim)      # cuff stripe
        rect(ax, ay + 10, 16, 3, skin)     # forearm
        rect(ax, ay + 13, 16, 3, glove)    # Blader fingerless grip glove

    return encode_png(64, 64, grid)


def export_blader_npc_skins() -> None:
    skins = [
        ("#192B68", "#FFD438", "#1E5CE6", "#FFD438", "#F2F5FA", "#232A3E", "#F0C39C", "#246BFF"),
        ("#1E242E", "#2CE8FF", "#167A68", "#D8E4F0", "#1E2630", "#262C38", "#EBB88E", "#18D0A8"),
        ("#B88838", "#34D058", "#E6A820", "#FFFFFF", "#2B2F3A", "#2C3546", "#F2C6A0", "#D69010"),
        ("#1A1822", "#FF3448", "#C82032", "#FFD438", "#1C1F28", "#20222C", "#E8B48A", "#FF3848"),
    ]
    out_dir = MOD_ASSETS / "textures" / "entity"
    out_dir.mkdir(parents=True, exist_ok=True)
    for idx, params in enumerate(skins):
        png = build_blader_npc_skin(*params)
        (out_dir / f"blader_npc_{idx}.png").write_bytes(png)


def export_referee_npc_skin() -> None:
    """Paint a crisp 64x64 WBBA Arena Referee skin (classic black-and-white vertical stripes + gold whistle)."""
    grid = [[(0, 0, 0, 0) for _ in range(64)] for _ in range(64)]
    white = hex_rgba("#F4F6FA")
    black = hex_rgba("#1B1E26")
    slacks = hex_rgba("#222632")
    skin = hex_rgba("#ECC09A")
    skin_sh = hex_rgba("#CFA27E")
    hair = hex_rgba("#2A2624")
    gold = hex_rgba("#FFD438")
    red = hex_rgba("#E02838")
    blue = hex_rgba("#246CE8")

    def rect(x0: int, y0: int, w: int, h: int, rgba: tuple[int, int, int, int]) -> None:
        for yy in range(y0, y0 + h):
            for xx in range(x0, x0 + w):
                if 0 <= xx < 64 and 0 <= yy < 64:
                    grid[yy][xx] = rgba

    # HEAD
    rect(8, 0, 8, 8, hair)
    rect(16, 0, 8, 8, skin_sh)
    rect(0, 8, 8, 8, hair)
    rect(16, 8, 8, 8, hair)
    rect(24, 8, 8, 8, hair)
    rect(8, 8, 8, 8, skin)
    rect(8, 8, 8, 2, hair)
    rect(0, 12, 4, 4, skin)
    rect(20, 12, 4, 4, skin)
    grid[12][9] = white; grid[12][10] = black
    grid[12][13] = black; grid[12][14] = white
    grid[14][11] = skin_sh; grid[14][12] = skin_sh

    # TORSO — classic black-and-white vertical referee stripes + gold whistle lanyard!
    rect(20, 16, 8, 4, black)
    rect(28, 16, 8, 4, slacks)
    for xx in range(16, 40):
        stripe = white if (xx % 2 == 0) else black
        rect(xx, 20, 1, 11, stripe)
    rect(20, 20, 8, 1, black)       # collar
    rect(23, 21, 2, 3, gold)        # whistle lanyard + gold whistle!
    rect(20, 30, 8, 2, black)       # belt
    rect(23, 30, 2, 2, gold)        # buckle

    # LEGS — formal referee dark slacks + polished black shoes
    for lx, ly in ((0, 16), (16, 48)):
        rect(lx + 4, ly, 4, 4, slacks)
        rect(lx + 8, ly, 4, 4, black)
        rect(lx, ly + 4, 16, 9, slacks)
        rect(lx, ly + 13, 16, 3, black)

    # ARMS — striped short sleeves + WBBA red/blue armband + forearms
    for ax, ay, band_col in ((40, 16, red), (32, 48, blue)):
        rect(ax + 4, ay, 4, 4, black)
        rect(ax + 8, ay, 4, 4, skin_sh)
        for xx in range(ax, ax + 16):
            rect(xx, ay + 4, 1, 5, white if (xx % 2 == 0) else black)
        rect(ax, ay + 8, 16, 2, band_col)
        rect(ax, ay + 10, 16, 6, skin)

    out_dir = MOD_ASSETS / "textures" / "entity"
    out_dir.mkdir(parents=True, exist_ok=True)
    (out_dir / "referee_npc.png").write_bytes(encode_png(64, 64, grid))

    # Also export crisp 16x16 WBBA Battle Arena Instant Builder item icon!
    arena_icon = paint_pixel_icon([
        "................",
        "....GGGGGGGG....",
        "..GGCCCCCCCCGG..",
        ".GCCCWWWWWWCCCG.",
        ".GDDDDDDDDDDDDG.",
        "GDDQRRRRRRRRQDDG",
        "GDDQBBBBBBBBQDDG",
        "GDDQQQQQQQQQQDDG",
        "GDDQCCQGGQCCQDDG",
        "GDDQCCQGGQCCQDDG",
        "GDDQQQQQQQQQQDDG",
        ".GDDDDQGGQDDDDG.",
        ".GGDDDQGGQDDDGG.",
        "..GGGGQGGQGGGG..",
        "................",
        "................",
    ], {
        "G": hex_rgba("#FFD438"), "C": hex_rgba("#38DCFF"), "W": hex_rgba("#F2F6FC"),
        "D": hex_rgba("#2B303E"), "Q": hex_rgba("#DCE2EE"), "R": hex_rgba("#E62838"),
        "B": hex_rgba("#2468E8"),
    })
    (MOD_ASSETS / "textures" / "item" / "wbba_arena_builder.png").write_bytes(arena_icon)


def main() -> None:
    export_wbba_stadium()
    export_brawl_stadium()
    export_launchers()
    export_workbench_and_parts()
    export_blader_npc_skins()
    export_referee_npc_skin()
    for st_name in ("wbba_beystadium", "wbba_brawl_stadium"):
        st_model = json.loads((MOD_ASSETS / "models" / "block" / f"{st_name}.json").read_text(encoding="utf-8"))
        for el in st_model["elements"]:
            for v in el["from"] + el["to"]:
                assert -16.0 <= v <= 32.0, f"{st_name} out of bounds: {el['name']}={v}"
        st_hdr = (MOD_ASSETS / "textures" / "block" / f"{st_name}.png").read_bytes()
        assert int.from_bytes(st_hdr[16:20], "big") == 128 and int.from_bytes(st_hdr[20:24], "big") == 128, f"{st_name} PNG not 128x128!"
    for spec in LAUNCHERS:
        lid = spec["id"]
        assert (ART_BB / "launchers" / lid / f"{lid}.bbmodel").is_file()
        l_model = json.loads((MOD_ASSETS / "models" / "item" / f"{lid}.json").read_text(encoding="utf-8"))
        for el in l_model["elements"]:
            for v in el["from"] + el["to"]:
                assert -16.0 <= v <= 32.0, f"Launcher {lid} element out of bounds: {el['name']}={v}"
        # Verify PNG is strictly 64x64 (matches uv * 0.25!)
        png_hdr = (MOD_ASSETS / "textures" / "item" / f"{lid}.png").read_bytes()
        assert int.from_bytes(png_hdr[16:20], "big") == 64 and int.from_bytes(png_hdr[20:24], "big") == 64, f"Launcher {lid} PNG not 64x64!"
    wb_hdr = (MOD_ASSETS / "textures" / "block" / "beyblade_workbench.png").read_bytes()
    assert int.from_bytes(wb_hdr[16:20], "big") == 64 and int.from_bytes(wb_hdr[20:24], "big") == 64, "Workbench PNG not 64x64!"
    for part in ("left", "right"):
        assert (MOD_ASSETS / "models" / "block" / f"beyblade_workbench_{part}.json").is_file()
    print(f"Generated Anime Black/Neon WBBA Tournament Stadium ({len(st_model['elements'])} elements) + {len(LAUNCHERS)} Launchers + 1x2 Beyblade Workbench!")


if __name__ == "__main__":
    main()
