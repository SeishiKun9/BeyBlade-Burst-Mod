# Agent Instructions — Beyblade Mod (Minecraft 1.21.1 / NeoForge)

## Mission
Help develop a polished Minecraft Java mod inspired by customizable spinning-top battles. Treat modeling, textures, animation, gameplay, and Java integration as one coordinated project.

## Non-negotiable target
- Minecraft Java Edition: **1.21.1**
- Mod loader: **NeoForge**
- Java toolchain/runtime: **Java 21**
- Build system: use the project's existing Gradle setup (do not migrate build plugins without approval).
- Do not mix Forge, Fabric, and NeoForge APIs.
- Do not copy APIs from newer Minecraft/NeoForge versions without checking the 1.21.1 documentation and the actual project dependencies.

## Before changing code
1. Inspect the repository and identify the mod id, package name, Gradle plugin, NeoForge version, mappings, and current source/resource layout.
2. Read the relevant skill in `.agents/skills/`.
3. Check the official 1.21.1 NeoForge docs and dependency-specific documentation when API details matter.
4. State the files you intend to change and why for broad changes.
5. Preserve existing code and conventions. Do not replace project files wholesale.

## Modeling and asset rules
- Use Blockbench for Minecraft-style geometry and GeckoLib-compatible animated models.
- Use Blender for high-detail source meshes, renders, and geometry that benefits from Blender. Plan an intentional export/retopology/texture workflow; do not assume a Blender project can be loaded directly by Minecraft.
- Keep editable source files (`.bbmodel`, `.blend`, texture source files) in a clearly named source-art folder, separate from exported runtime assets.
- Keep exported assets in the correct `src/main/resources/assets/<modid>/...` locations.
- Use lowercase snake_case or lowercase resource identifiers consistently.
- Keep model, texture, animation, and controller identifiers synchronized.
- Do not fabricate export formats, resource paths, or GeckoLib APIs. Inspect actual generated files and installed library version.

## Beyblade-inspired design vocabulary
Plan modular parts as data-driven concepts where practical:
- energy layer / top shell
- forge disc / weight component
- performance tip / driver
- launcher and stadium
- cosmetic variants, part stats, durability/condition, and collection data as appropriate

Do not assume a specific franchise's protected names, logos, character designs, or exact proprietary part designs are available for reuse. Prefer original names, silhouettes, textures, and visual identity.

## Gameplay architecture
- Separate authoritative gameplay state from client-only rendering.
- Server owns launch validation, movement, collision outcomes, stamina, and match results.
- Synchronize only the state the client needs to render and display.
- Use NeoForge networking/events appropriate to 1.21.1; verify exact APIs against docs and source.
- Keep tunable stats in data/configuration where reasonable.
- Make the system testable: launch, spin lifecycle, collisions, stamina depletion, ring-out, and match completion should be separate responsibilities.
- Avoid hard-coded client-only classes in common/server code.

## Quality gates
After each meaningful implementation:
- Run the project's Gradle compile/build task (usually `.\gradlew.bat build` on Windows).
- Report the exact command and result.
- Fix errors introduced by the change; do not claim success without tool output.
- Validate resource JSON and resource identifiers.
- Check client/server class boundaries and dedicated-server startup concerns.
- Keep changes small and explain assumptions.

## Agent behavior
- Ask only when a missing choice blocks safe progress.
- If uncertain about an API, inspect official docs, project sources, or dependency sources instead of guessing.
- Do not silently change Minecraft version, loader, Java version, mod id, package name, or Gradle plugin.
- Prefer small, reviewable changes over large rewrites.
