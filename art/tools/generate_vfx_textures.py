"""
Generates seamless, alpha-feathered, white-hot-core anime VFX textures for the
custom additive-textured 3D VFX renderer (BeyVfxRenderTypes / BeybladeEntityRenderer / PlayerLaunchAnimator).

Zero external dependencies (pure Python + zlib/struct PNG encoder).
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
        raw.append(0)  # filter type None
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


def make_energy_ribbon(w: int = 128, h: int = 64) -> bytes:
    """Horizontally seamless scrolling plasma/speed-streak ribbon with white-hot core & feathered edges."""
    px: list[tuple[int, int, int, int]] = []
    tau = math.tau
    for y in range(h):
        v = (y + 0.5) / h
        dy = abs(v - 0.5) * 2.0  # 0 at center, 1 at edges
        # Soft Gaussian outer bloom + razor-bright core
        outer = math.exp(-dy * dy * 4.2) * clamp(1.0 - dy * dy)
        core = math.exp(-dy * dy * 28.0)
        for x in range(w):
            u = x / w
            # Multi-harmonic horizontally seamless anime energy streaks
            w1 = 0.5 + 0.5 * math.sin(u * tau * 2.0 + math.sin(v * tau * 2.0) * 0.7)
            w2 = 0.5 + 0.5 * math.sin(u * tau * 5.0 - dy * 3.2)
            w3 = 0.5 + 0.5 * math.sin(u * tau * 9.0 + dy * 5.5)
            streak = 0.42 + 0.34 * w1 + 0.16 * w2 + 0.08 * w3
            # Fine speed-line filaments
            filament = math.exp(-((dy - 0.34 - 0.07 * math.sin(u * tau * 3.0)) ** 2) * 90.0) * (0.45 + 0.55 * w2)

            intensity = clamp(core * 1.15 + outer * streak * 0.85 + filament * 0.65)
            alpha = clamp(core * 1.0 + outer * streak * 0.92 + filament * 0.75)
            val = int(round(intensity * 255))
            a = int(round(alpha * 255))
            px.append((val, val, val, a))
    return encode_rgba_png(w, h, px)


def make_shockwave_ring(size: int = 128) -> bytes:
    """Radial expanding anime shockwave ring with crisp leading edge & feathered trailing plasma."""
    px: list[tuple[int, int, int, int]] = []
    for y in range(size):
        ny = ((y + 0.5) / size) * 2.0 - 1.0
        for x in range(size):
            nx = ((x + 0.5) / size) * 2.0 - 1.0
            r = math.hypot(nx, ny)
            ang = math.atan2(ny, nx)
            # Subtle 12-lobe anime kinetic wave ripple along the shock rim
            ripple = 0.025 * math.sin(ang * 12.0) + 0.015 * math.cos(ang * 20.0)
            rr = r + ripple
            # Sharp bright leading edge near r=0.80, soft trailing fade inward
            lead = math.exp(-((rr - 0.80) ** 2) * 145.0)
            trail = math.exp(-((rr - 0.62) ** 2) * 18.0) * (1.0 if rr < 0.84 else 0.0) * 0.58
            outer_halo = math.exp(-((rr - 0.84) ** 2) * 55.0) * 0.35
            radial_streaks = 0.78 + 0.22 * math.sin(ang * 24.0 + rr * 14.0)
            edge_clip = clamp((1.0 - r) * 8.0)

            intensity = clamp((lead * 1.15 + trail * radial_streaks + outer_halo) * edge_clip)
            alpha = clamp((lead + trail * radial_streaks + outer_halo) * edge_clip)
            val = int(round(intensity * 255))
            px.append((val, val, val, int(round(alpha * 255))))
    return encode_rgba_png(size, size, px)


def make_impact_starflash(size: int = 128) -> bytes:
    """Camera-facing billboard anime impact flash: white-hot core + bloom halo + 8-point lens star."""
    px: list[tuple[int, int, int, int]] = []
    for y in range(size):
        ny = ((y + 0.5) / size) * 2.0 - 1.0
        for x in range(size):
            nx = ((x + 0.5) / size) * 2.0 - 1.0
            r = math.hypot(nx, ny)
            edge_clip = clamp((1.0 - r) * 5.0)

            # White-hot center + smooth radial bloom halo
            core = math.exp(-r * r * 24.0)
            halo = math.exp(-r * r * 4.5) * 0.58

            # Razor-sharp primary 4-point anime cross flare
            ax = abs(nx)
            ay = abs(ny)
            cross_h = math.exp(-ay * ay * 420.0) * math.exp(-ax * 2.4)
            cross_v = math.exp(-ax * ax * 420.0) * math.exp(-ay * 2.4)

            # Secondary 45-degree diagonal star spikes
            d1 = abs(nx + ny) * 0.70710678
            d2 = abs(nx - ny) * 0.70710678
            diag1 = math.exp(-d1 * d1 * 560.0) * math.exp(-d2 * 3.6) * 0.72
            diag2 = math.exp(-d2 * d2 * 560.0) * math.exp(-d1 * 3.6) * 0.72

            val_f = clamp((core * 1.2 + halo + cross_h + cross_v + diag1 + diag2) * edge_clip)
            val = int(round(val_f * 255))
            px.append((val, val, val, val))
    return encode_rgba_png(size, size, px)


def make_hex_barrier(size: int = 128) -> bytes:
    """Seamlessly tileable glowing hexagonal anime Defense Forcefield grid."""
    px: list[tuple[int, int, int, int]] = []
    # Tileable hex grid scale: 4 hexes across X, 4*sqrt(3)/2 ≈ 4 across Y (exact seamless periodicity!)
    cols = 4.0
    rows = 4.0
    for y in range(size):
        v = y / size
        for x in range(size):
            u = x / size
            # Compute distance to nearest hex border using 3-axis periodic cosine honeycomb!
            # Exact seamless hex pattern on [0, 1]^2:
            gx = u * cols * math.tau
            gy = v * rows * math.tau
            h1 = math.cos(gx)
            h2 = math.cos(0.5 * gx + gy)
            h3 = math.cos(-0.5 * gx + gy)
            # Hex cell interior peaks where all 3 are high; cell edges sit along the sharp valleys
            hex_val = (h1 + h2 + h3) / 3.0  # [-0.5 .. 1.0]
            # Sharp glowing hexagonal grid lines around hex_val ≈ -0.18..0.05
            edge_dist = abs(hex_val + 0.08)
            grid_line = math.exp(-(edge_dist ** 2) * 160.0)
            node_glow = clamp((-hex_val - 0.15) * 2.4) ** 2
            scanline = 0.08 + 0.07 * math.sin(v * math.tau * 8.0)

            alpha = clamp(grid_line * 0.92 + node_glow * 0.45 + scanline)
            bright = clamp(0.45 + grid_line * 0.55 + node_glow * 0.45)
            val = int(round(bright * 255))
            px.append((val, val, val, int(round(alpha * 255))))
    return encode_rgba_png(size, size, px)


def make_aura_pillar(size: int = 128) -> bytes:
    """Seamlessly tileable rising anime Spirit Aura flames & vertical energy streams."""
    px: list[tuple[int, int, int, int]] = []
    tau = math.tau
    for y in range(size):
        v = y / size
        for x in range(size):
            u = x / size
            # Smooth wavy flame/energy columns seamless in both U and V with zero aliasing
            wobble = 0.05 * math.sin(v * tau * 2.0 + u * tau * 2.0) + 0.025 * math.cos(v * tau * 3.0 - u * tau * 2.0)
            uu = u + wobble
            s1 = (0.5 + 0.5 * math.sin(uu * tau * 2.0)) ** 1.8
            s2 = (0.5 + 0.5 * math.sin(uu * tau * 4.0 + v * tau * 2.0)) ** 2.2
            s3 = (0.5 + 0.5 * math.cos(uu * tau * 6.0 - v * tau * 2.0)) ** 2.6
            pulse = 0.74 + 0.26 * math.sin(v * tau * 2.0 + uu * tau * 2.0)

            val_f = clamp((s1 * 0.62 + s2 * 0.50 + s3 * 0.38) * pulse + 0.14)
            alpha = clamp((s1 * 0.60 + s2 * 0.48 + s3 * 0.36) * pulse)
            val = int(round(val_f * 255))
            px.append((val, val, val, int(round(alpha * 255))))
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
    print(f"Generated {len(files)} seamless anime VFX textures in {OUT_DIR}")


if __name__ == "__main__":
    main()
