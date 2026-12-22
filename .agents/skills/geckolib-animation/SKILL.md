---
name: geckolib-animation
description: Build animated Minecraft models using GeckoLib for the project's exact Minecraft 1.21.1 NeoForge dependency. Use for spinning tops, launchers, visual effects, and animated props.
---

# GeckoLib Animation

## Version discipline
- Use a GeckoLib artifact explicitly built for Minecraft 1.21.1 and NeoForge.
- Do not use a Fabric/Forge artifact or a GeckoLib release for another Minecraft version.
- Check the exact installed GeckoLib version before writing imports or method calls.
- GeckoLib docs and examples can change between major versions. Prefer docs/source matching the dependency in this project.

## Blockbench
- Install the GeckoLib Blockbench plugin through Blockbench's Plugins browser.
- Create the project type supported by the installed plugin and GeckoLib runtime.
- Keep model bones, animation names, controller names, texture names, and resource paths synchronized.
- Export model geometry, texture, and animation JSON to staging; inspect all generated paths.

## Animation design
Suggested animation states for a spinning-top entity:
- idle / placed
- launch / startup
- spin / sustained rotation
- wobble / low-stamina motion
- collision reaction
- finish / stop

Use animation controllers and state transitions appropriate to the installed GeckoLib version. Avoid creating one giant animation for all gameplay logic.

## Authority and synchronization
- Gameplay spin speed, stamina, collision, and match outcome are server-owned.
- Client animations visualize synchronized state; they must not determine gameplay results.
- Smooth visual rotation using render-time interpolation where supported.
- Avoid sending per-frame network packets. Synchronize meaningful state changes and values at a reasonable cadence.

## Validation
- Verify animation JSON parses.
- Confirm every animation references existing bones.
- Confirm model/texture/animation resource locations match the renderer.
- Test on a dedicated server as well as an integrated client/server.
