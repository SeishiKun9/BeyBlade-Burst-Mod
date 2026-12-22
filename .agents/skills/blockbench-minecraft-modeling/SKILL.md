---
name: blockbench-minecraft-modeling
description: Create, organize, export, and integrate Minecraft-compatible models with Blockbench, including GeckoLib animated models. Use for Beyblade parts, launchers, stadium props, and entities.
---

# Blockbench Minecraft Modeling

## Choose the correct project format
- Static vanilla-style item/block model: use the appropriate Minecraft Java item/block model format.
- Animated entity or animated item/block: use a GeckoLib model project and the GeckoLib Blockbench plugin compatible with the installed GeckoLib release.
- Do not use Bedrock entity format just because it is a 3D model; choose the format expected by the runtime renderer.

## Modeling workflow
1. Create a `.bbmodel` source in `art/blockbench/<asset-name>/`.
2. Set project name, texture size, and mod id deliberately.
3. Establish a sensible origin/pivot before adding geometry.
4. Use named groups/bones that describe function, not temporary names.
5. Keep separate modular Beyblade components as separate groups/models when they need independent customization.
6. Use a consistent scale and document the intended in-game dimensions.
7. UV unwrap and check texture seams at actual Minecraft display size.
8. Export to a staging folder, inspect the generated files, then copy to the exact resource path required by the chosen renderer.
9. Keep `.bbmodel` source files; never make exported files the only copy.

## Beyblade model conventions
Suggested logical components:
- `top_layer`: outer contact ring and decorative upper surface
- `center_emblem`: center cap or insignia
- `weight_disc`: central weight component
- `performance_tip`: bottom contact component
- `launcher_body`: launcher shell
- `stadium_bowl`: arena geometry

For animated models, use clear bones such as `root`, `top`, `disc`, `driver`, and `effects`. Keep pivots aligned with the intended rotation axis. A spinning top should rotate around its central vertical axis, not around an arbitrary cube origin.

## Export validation
- Confirm model format, texture path, animation path, and namespace.
- Check for missing textures, incorrect pivots, inverted faces, accidental hidden geometry, and inconsistent bone names.
- Never guess the export folder. Read the mod's resource structure and renderer expectations.
- Do not promise a model is in-game until it has been loaded and tested.
