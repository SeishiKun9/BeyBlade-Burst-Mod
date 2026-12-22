---
name: neoforge-1211-development
description: Develop and maintain Minecraft Java 1.21.1 mods using NeoForge and Java 21. Use for project setup, registries, items, entities, events, networking, data generation, resources, and Gradle builds.
---

# NeoForge 1.21.1 Development

## Required checks
- Confirm the project is Minecraft 1.21.1 and NeoForge, not Forge or Fabric.
- Confirm Java 21 (`java -version`) and the project's Gradle toolchain.
- Read the project's `build.gradle`, `settings.gradle`, `gradle.properties`, mod metadata, and existing package layout before editing.
- Use the versioned docs: https://docs.neoforged.net/docs/1.21.1/
- Use the project's existing MDK/plugin configuration. Do not casually migrate NeoGradle/ModDevGradle.

## Implementation workflow
1. Identify the smallest feature slice.
2. Find the matching 1.21.1 docs page and inspect relevant project examples/source.
3. Implement registration and common logic first.
4. Add client-only renderers/screens in client setup paths.
5. Add data/resources and localization.
6. Build and report the actual result.

## Rules
- Use NeoForge namespaces and APIs only.
- Do not invent event names, registry helpers, networking methods, or data-generation APIs.
- Use deferred registration patterns already established by the project.
- Keep registry ids stable and lowercase.
- Keep server-authoritative state on the server; client rendering must not decide match outcomes.
- Do not access client-only classes from common code.
- Avoid static initialization that touches registries too early.
- Verify exact method signatures against 1.21.1 docs or the project's dependency sources.

## Deliverables
When implementing a feature, list files changed, registry ids added, resources added, build command/result, and any remaining manual test.
