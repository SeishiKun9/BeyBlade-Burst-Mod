"""
Generates crisp, hard-edged, cel-shaded pixel-anime VFX textures for Minecraft 1.21.1
(rendered with blur=false nearest-neighbor filtering — zero blurry airbrush blobs!).

Textures:
  - energy_ribbon.png    (64x32): hard-edged cel-shaded anime motion smear with stepped core & speed notches
  - shockwave_ring.png   (64x64): crisp jagged anime kinetic shock-ring with sharp rim & cutout streaks
  - impact_starflash.png (64x64): razor-sharp asymmetric 8-point Studio-OLM-style anime clash starburst
  - hex_barrier.png      (64x64): crisp 1-2px honeycomb forcefield grid with fully transparent cell centers
  - aura_pillar.png      (64x64): sharp cel-shaded upward anime spirit flame tongues & kinetic streaks
"""
from __future__ import annotations

import math
import pathlib
import struct
import zlib

OUT_DIR = pathlib.Path("src/main/resources/assets/beybladeburst/textures/vfx")


def clamp(v: float, lo: float = 0.0, hi: float = 1.0) -> float:
    return lo if v < lo else (hi if v > hi else v)


def encode_rgba_png(width: int, height: int, pixels: list[tuple[int, int, int, int]]) -> bytes:
    raw = bytearray()
    for y in range(height):
        raw.append(0)
        row_start = y * width
        for x in range(width):
            r, g, b, a = pixels[row_start + x]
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


def make_energy_ribbon(w: int = 64, h: int = 32) -> bytes:
    """Crisp hard-edged cel-shaded anime smear ribbon with stepped core & sharp speed-line cutouts."""
    px: list[tuple[int, int, int, int]] = []
    tau = math.tau
    for y in range(h):
        v = (y + 0.5) / h
        dy = abs(v - 0.5) * 2.0  # 0 at center, 1 at edge
        for x in range(w):
            u = x / w
            # Crisp wavy anime ribbon silhouette (hard stepped edge, NOT Gaussian blur!)
            edge_wave = 0.72 + 0.14 * math.sin(u * tau * 2.0) + 0.08 * math.cos(u * tau * 5.0)
            # Sharp diagonal anime speed-notches carved into the outer edges
            notch = ((x + int(dy * 10)) % 16) < 3 and dy > 0.48
            if dy > edge_wave or notch:
                px.append((0, 0, 0, 0))
                continue

            # Stepped 3-tone cel-shaded bands:
            #   1) Razor-sharp white-hot core stripe (with broken kinetic dashes)
            #   2) Bright mid-energy band
            #   3) Deep rich outer anime ink/body rim
            dash_core = ((x + 3) % 16) < 12
            if dy < 0.18 and dash_core:
                px.append((255, 255, 255, 255))
            elif dy < 0.44:
                px.append((235, 235, 235, 235))
            elif dy < edge_wave - 0.10:
                px.append((195, 195, 195, 210))
            else:
                # Sharp darker cel-shaded silhouette edge so it pops clearly against bright stadiums!
                px.append((135, 135, 135, 230))
    return encode_rgba_png(w, h, px)


def make_shockwave_ring(size: int = 64) -> bytes:
    """Crisp cel-shaded jagged anime kinetic shock-ring (hard edges, clear interior)."""
    px: list[tuple[int, int, int, int]] = []
    for y in range(size):
        ny = ((y + 0.5) / size) * 2.0 - 1.0
        for x in range(size):
            nx = ((x + 0.5) / size) * 2.0 - 1.0
            r = math.hypot(nx, ny)
            ang = math.atan2(ny, nx)
            # Sharp irregular anime kinetic spikes around outer rim (12 jagged bursts)
            spike = 0.065 * abs(math.sin(ang * 6.0)) + 0.035 * math.cos(ang * 14.0)
            outer_r = 0.88 + spike
            inner_r = 0.68 + spike * 0.45

            # Crisp broken inner speed-ring arc for anime kinetic punch
            inner_arc = (0.48 <= r <= 0.55) and (math.sin(ang * 4.0 + 0.5) > 0.15)
            if inner_arc:
                px.append((255, 255, 255, 210))
            elif inner_r <= r <= outer_r and r <= 0.96:
                t = (r - inner_r) / max(0.01, outer_r - inner_r)
                if t >= 0.62:
                    # Razor-bright leading edge
                    px.append((255, 255, 255, 255))
                elif t >= 0.25:
                    # Saturated main shock band
                    px.append((215, 215, 215, 225))
                else:
                    # Sharp trailing dark-accent edge
                    px.append((155, 155, 155, 185))
            else:
                px.append((0, 0, 0, 0))
    return encode_rgba_png(size, size, px)


def make_impact_starflash(size: int = 64) -> bytes:
    """Razor-sharp Studio-OLM-style anime clash starburst polygon (NO blurry radial smog!)."""
    px: list[tuple[int, int, int, int]] = []
    # 8 asymmetric anime spikes: (angle_rad, tip_length, half_width)
    spikes = [
        (0.0, 0.96, 0.13),
        (math.pi, 0.96, 0.13),
        (math.pi * 0.5, 0.90, 0.12),
        (-math.pi * 0.5, 0.90, 0.12),
        (math.pi * 0.24, 0.68, 0.095),
        (-math.pi * 0.76, 0.68, 0.095),
        (math.pi * 0.74, 0.58, 0.085),
        (-math.pi * 0.26, 0.58, 0.085),
    ]
    for y in range(size):
        ny = ((y + 0.5) / size) * 2.0 - 1.0
        for x in range(size):
            nx = ((x + 0.5) / size) * 2.0 - 1.0
            r = math.hypot(nx, ny)
            in_outer = r <= 0.24
            in_core = r <= 0.14
            for ang, length, hw in spikes:
                ca, sa = math.cos(ang), math.sin(ang)
                along = nx * ca + ny * sa
                perp = abs(-nx * sa + ny * ca)
                if 0.0 <= along <= length:
                    # Crisp tapered diamond needle width!
                    w_at = hw * (1.0 - along / length)
                    if perp <= w_at:
                        in_outer = True
                    if perp <= w_at * 0.52 and along <= length * 0.78:
                        in_core = True

            if in_core:
                px.append((255, 255, 255, 255))
            elif in_outer:
                px.append((220, 220, 220, 240))
            else:
                px.append((0, 0, 0, 0))
    return encode_rgba_png(size, size, px)


def make_hex_barrier(size: int = 64) -> bytes:
    """Crisp pixel-sharp hexagonal forcefield grid with 90% transparent open interiors."""
    px: list[tuple[int, int, int, int]] = []
    cols = 4.0
    rows = 4.0
    for y in range(size):
        v = y / size
        for x in range(size):
            u = x / size
            gx = u * cols * math.tau
            gy = v * rows * math.tau
            h1 = math.cos(gx)
            h2 = math.cos(0.5 * gx + gy)
            h3 = math.cos(-0.5 * gx + gy)
            hex_val = (h1 + h2 + h3) / 3.0
            edge_dist = abs(hex_val + 0.08)

            # Crisp 1-2px bright hex lines + glowing vertices; cell centers stay clean & transparent!
            if hex_val < -0.30:
                px.append((255, 255, 255, 255))
            elif edge_dist < 0.075:
                px.append((235, 235, 235, 235))
            elif edge_dist < 0.12:
                px.append((175, 175, 175, 110))
            else:
                px.append((0, 0, 0, 0))
    return encode_rgba_png(size, size, px)


def make_aura_pillar(size: int = 64) -> bytes:
    """Crisp stepped cel-shaded upward-licking anime spirit flames (seamlessly tileable)."""
    px: list[tuple[int, int, int, int]] = []
    tau = math.tau
    for y in range(size):
        v = y / size
        for x in range(size):
            u = x / size
            # 3 sharp sinuous flame tongues rising seamlessly along V
            wobble = 0.055 * math.sin(v * tau * 2.0 + u * tau * 2.0)
            uu = (u + wobble) % 1.0
            # Distance to nearest of 3 flame centers (0.16, 0.50, 0.83)
            flame_dist = min(abs(uu - c) for c in (0.167, 0.500, 0.833))
            width = 0.075 + 0.035 * math.sin(v * tau * 2.0 + uu * tau * 3.0)
            # Crisp flame cutout gaps along V
            gap = math.sin(v * tau * 2.0 + int(uu * 3.0) * 2.1) < -0.78

            if not gap and flame_dist < width * 0.42:
                px.append((255, 255, 255, 245))
            elif not gap and flame_dist < width:
                px.append((210, 210, 210, 210))
            elif not gap and flame_dist < width * 1.22:
                px.append((145, 145, 145, 175))
            else:
                px.append((0, 0, 0, 0))
    return encode_rgba_png(size, size, px)


def main() -> None:
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    files = {
        "energy_ribbon.png": make_energy_ribbon(),
        "shockwave_ring.png": make_shockwave_ring(),
        "impact_starflash.png": make_impact_starflash(),
        "hex_barrier.png": make_hex_barrier(),
        "aura_pillar.png": make_aura_pillar(),
    }
    for name, data in files.items():
        (OUT_DIR / name).write_bytes(data)
    print(f"Generated {len(files)} crisp cel-shaded pixel-anime VFX textures in {OUT_DIR}")


if __name__ == "__main__":
    main()
