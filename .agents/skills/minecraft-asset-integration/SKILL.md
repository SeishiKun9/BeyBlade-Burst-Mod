---
name: minecraft-asset-integration
description: Integrate Blockbench and Blender models, textures, sounds, animation files, item models, entity renderers, and localization into a NeoForge 1.21.1 mod.
---

# Minecraft Asset Integration

## Inspect before copying
- Read the existing mod id and resource layout.
- Determine whether the asset is a vanilla item model, block model, entity model, or GeckoLib model.
- Determine which renderer loads it.
- Export to a staging folder before copying into runtime resources.

## Typical resource organization
Use the paths required by the actual renderer and existing project. A common namespace root is:
`src/main/resources/assets/<modid>/`

Possible subfolders include:
- `textures/item/`
- `textures/entity/`
- `models/item/`
- `geo/`
- `animations/`
- `sounds/`
- `lang/`

These are conventions, not universal paths. Confirm the loader/renderer contract before creating them.

## Naming
- Use lowercase identifiers and stable resource names.
- Keep model, texture, animation, sound, and registry ids aligned.
- Avoid spaces and ambiguous abbreviations.
- Do not rename public resource ids casually; saves and datapacks may depend on them.

## Integration checklist
- Model file exists at the expected path.
- Texture file exists and matches case exactly.
- Animation file exists if the model requires one.
- Renderer points to the same namespace and paths.
- Item/entity registration exists.
- Localization key exists.
- No client-only renderer is loaded on a dedicated server.
- Build and launch tests pass.
