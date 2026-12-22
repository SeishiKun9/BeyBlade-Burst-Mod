---
name: mod-testing-debugging
description: Validate a Minecraft 1.21.1 NeoForge mod build, resource files, client/server boundaries, model exports, animations, and gameplay behavior.
---

# Mod Testing and Debugging

## Build checks
On Windows, prefer the wrapper included in the project:
`.\gradlew.bat build`

Do not assume a wrapper exists; inspect the repository first. Report the exact command and output summary. Never claim a successful build without actually running it.

## Test layers
1. Static review: ids, paths, JSON syntax, imports, dependency versions.
2. Compile: Gradle build.
3. Client smoke test: load assets, spawn/render custom objects, inspect logs.
4. Dedicated server smoke test: confirm common code does not load client-only classes.
5. Gameplay test: launch, spin, collisions, stamina, arena boundaries, match completion.
6. Regression: ensure existing items, worlds, and resources still work.

## Common asset issues to inspect
- Wrong export format.
- Model/texture/animation path mismatch.
- Incorrect namespace or letter case.
- Missing texture references.
- Bone name mismatch.
- Incorrect pivot/origin.
- Unsupported animation interpolation or model format version.

## Debugging behavior
- Read the first meaningful exception and its cause, not just the final crash line.
- Identify whether the failure is compile-time, resource loading, renderer setup, client/server separation, or gameplay logic.
- Make the smallest fix and rerun the failing check.
- Do not suppress exceptions or remove features just to make the build pass.
