---
name: minecraft-textures-uv
description: Design UV maps, pixel textures, palettes, texture atlases, and resource layouts for Minecraft 1.21.1 NeoForge models and GeckoLib assets.
---

# Minecraft Textures and UV

## Texture workflow
- Choose resolution based on in-game size and visual style; do not default to huge textures.
- Use a limited palette and consistent material language across parts.
- Keep editable texture sources in `art/textures/` and runtime copies under `src/main/resources/assets/<modid>/`.
- Use transparent pixels only where required; check alpha edges in-game.
- Keep texture names lowercase and consistent with model references.

## Two supported styles
1. Minecraft-readable: pixel clusters, clear value separation, controlled highlights, crisp silhouettes.
2. Detailed 3D: baked or hand-authored surface detail with restrained roughness/metallic cues that remain legible at game scale.

## UV checks
- Minimize visible seams on the top-facing surfaces.
- Avoid stretched UV islands and inconsistent texel density.
- Test textures at the actual in-game display scale.
- Check mirrored islands before adding directional symbols or text.
- Verify transparency, mipmap behavior, and texture dimensions in-game.

## Resource checks
- Confirm the model points to the correct texture resource.
- Confirm namespace and path case match exactly.
- Do not rely on operating-system case-insensitivity; resource paths should be consistent and lowercase.
