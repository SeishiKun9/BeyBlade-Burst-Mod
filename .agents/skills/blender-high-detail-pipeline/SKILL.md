---
name: blender-high-detail-pipeline
description: Use Blender for detailed 3D source modeling, sculpting, materials, turntable renders, and preparing optimized geometry or textures for Minecraft mod assets.
---

# Blender High-Detail Pipeline

## Role of Blender
Blender is the high-detail authoring and presentation tool. Minecraft runtime assets still need a supported model format and renderer. A `.blend` file is not itself a Minecraft model.

## Workflow
1. Build a clean, named source scene in `art/blender/<asset-name>/`.
2. Apply sensible transforms and set the object origin/pivot intentionally.
3. Separate components that need independent customization or animation.
4. Keep geometry optimized for the intended in-game view and renderer.
5. Create a low-complexity game-ready version when the source mesh is too dense.
6. Bake or paint textures only when the target pipeline supports the result; preserve source materials.
7. Export through a format supported by the next stage, then inspect the result in Blockbench or the target renderer.
8. Save turntable renders and concept previews separately from runtime assets.

## Style direction
Support two parallel art directions:
- Minecraft-readable: clear silhouettes, restrained geometry, pixel-art or low-resolution textures.
- Detailed 3D: smooth bevels, layered materials, metallic/plastic finishes, controlled highlights.

Keep both directions visually coherent through a shared palette, silhouette language, and component proportions.

## Avoid
- Excessively dense geometry for a small in-game object.
- Applying destructive modifiers to the only source copy.
- Assuming Blender material nodes transfer directly into Minecraft.
- Exporting without checking scale, axis orientation, normals, pivots, and texture references.
