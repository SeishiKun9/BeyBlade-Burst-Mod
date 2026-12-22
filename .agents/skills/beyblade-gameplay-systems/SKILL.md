---
name: beyblade-gameplay-systems
description: Design modular spinning-top parts, launch interactions, arenas, stamina, collisions, match flow, and balance for a Beyblade-inspired Minecraft mod.
---

# Beyblade-Inspired Gameplay Systems

## Design principles
- Make the core loop understandable: assemble a top, enter an arena, launch, observe the match, and determine a result.
- Keep part data separate from rendering assets.
- Prefer data-driven part definitions where useful so new parts can be added without rewriting the match engine.
- Use original names, art, logos, and silhouettes rather than copying protected franchise assets.

## Modular part model
Potential component categories:
- Layer: appearance, contact profile, mass contribution, special trait.
- Disc: weight distribution and stability contribution.
- Driver/bit: movement profile, grip, stamina behavior.
- Launcher: launch input/strength parameters.
- Stadium: boundary, floor behavior, and match rules.

Treat these as design categories, not fixed API or class names. Inspect the existing project before introducing classes.

## Match state
Model the match as explicit states such as:
- waiting
- ready
- launching
- active
- resolving
- complete

Define clear transitions and invalid-action handling. Keep launch validation, movement, stamina, collision resolution, ring-out, and result calculation independently testable.

## Physics and fairness
- Keep authoritative simulation on the server.
- Use deterministic or reproducible calculations where practical.
- Separate visual spin from actual simulation state.
- Clamp input values and validate ownership/range/state before accepting actions.
- Tune values through configuration or part data rather than scattered magic numbers.

## Scope control
Build a vertical slice first: one top, one launcher, one arena, one complete match loop. Add customization and many parts only after the loop works.
