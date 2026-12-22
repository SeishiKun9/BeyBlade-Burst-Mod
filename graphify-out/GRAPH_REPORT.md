# Graph Report - Beyblade Burst  (2026-12-22)

## Corpus Check
- Corpus is ~3,530 words - fits in a single context window. You may not need a graph.

## Summary
- 48 nodes · 74 edges · 8 communities (4 shown, 4 thin omitted)
- Extraction: 73% EXTRACTED · 27% INFERRED · 0% AMBIGUOUS · INFERRED: 20 edges (avg confidence: 0.9)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Gameplay Systems & Roadmap
- Agent Rules & Quality Gates
- 3D Art & Asset Pipeline
- GeckoLib Animation & Sync
- NeoForge 1.21.1 Platform Target
- Asset Identifiers & Validation

## God Nodes (most connected - your core abstractions)
1. `Antigravity Beyblade Mod Toolkit` - 12 edges
2. `Minecraft Asset Integration Skill` - 8 edges
3. `Project-Wide Agent Instructions (AGENTS.md)` - 7 edges
4. `Blockbench Minecraft Modeling Skill` - 7 edges
5. `GeckoLib Animation Skill` - 7 edges
6. `Beyblade Mod Suggested Roadmap` - 6 edges
7. `Minecraft Textures and UV Skill` - 6 edges
8. `Phase 1 — Art Pipeline` - 5 edges
9. `Beyblade Gameplay Systems Skill` - 5 edges
10. `Blender High-Detail Pipeline Skill` - 5 edges

## Surprising Connections (you probably didn't know these)
- `GeckoLib 1.21.1 NeoForge Compatibility` --semantically_similar_to--> `GeckoLib Animation Skill`  [INFERRED] [semantically similar]
  README.md → .agents/skills/geckolib-animation/SKILL.md
- `Mod Identity Convention` --semantically_similar_to--> `Asset Integration Verification Checklist`  [INFERRED] [semantically similar]
  README.md → .agents/skills/minecraft-asset-integration/SKILL.md
- `Minecraft 1.21.1 NeoForge Java 21 Target` --semantically_similar_to--> `Versioned 1.21.1 API Verification`  [INFERRED] [semantically similar]
  AGENTS.md → .agents/skills/neoforge-1211-development/SKILL.md
- `Source Art vs Runtime Asset Separation` --semantically_similar_to--> `Texture Source Separation and Case-Exact Naming`  [INFERRED] [semantically similar]
  AGENTS.md → .agents/skills/minecraft-textures-uv/SKILL.md
- `Beyblade-Inspired Modular Part Vocabulary` --semantically_similar_to--> `Data-Driven Modular Part Model`  [INFERRED] [semantically similar]
  AGENTS.md → .agents/skills/beyblade-gameplay-systems/SKILL.md

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Art Source to Runtime Resource Pipeline** — agents_skills_blender_high_detail_pipeline_skill_retopology_export_pipeline, agents_skills_blockbench_minecraft_modeling_skill_staging_export_validation, agents_skills_minecraft_textures_uv_skill_texture_resource_conventions, agents_skills_geckolib_animation_skill_identifier_sync, agents_skills_minecraft_asset_integration_skill_resource_layout [EXTRACTED 1.00]
- **Server-Authoritative Gameplay and Dedicated-Server Boundary** — agents_server_authoritative_architecture, agents_skills_neoforge_1211_development_skill_client_server_separation, agents_skills_beyblade_gameplay_systems_skill_physics_fairness, agents_skills_geckolib_animation_skill_render_authority_sync, agents_skills_mod_testing_debugging_skill_six_layer_test_pyramid [INFERRED 0.95]
- **Phased Beyblade Mod Delivery Lifecycle** — beyblade_mod_roadmap_phase_0_audit, beyblade_mod_roadmap_phase_1_art_pipeline, beyblade_mod_roadmap_phase_2_vertical_slice, beyblade_mod_roadmap_phase_3_animation_feedback, beyblade_mod_roadmap_phase_4_customization, beyblade_mod_roadmap_definition_of_done [EXTRACTED 1.00]

## Communities (8 total, 4 thin omitted)

### Community 0 - "Gameplay Systems & Roadmap"
Cohesion: 0.20
Nodes (7): Beyblade-Inspired Modular Part Vocabulary, Beyblade Gameplay Systems Skill, Explicit Match State Machine, Beyblade Blockbench Bone and Pivot Conventions, Phase 2 — Vertical Gameplay Slice, Phase 4 — Customization, Beyblade Mod Suggested Roadmap

### Community 1 - "Agent Rules & Quality Gates"
Cohesion: 0.28
Nodes (6): Project-Wide Agent Instructions (AGENTS.md), Implementation Quality Gates, Six-Layer Mod Verification Pipeline, Mod Testing and Debugging Skill, Antigravity Beyblade Mod Toolkit, Toolkit PowerShell Installer Workflow

### Community 2 - "3D Art & Asset Pipeline"
Cohesion: 0.36
Nodes (7): Blender High-Detail Pipeline Skill, Dual Art Style Direction (Minecraft-Readable vs Detailed 3D), Blockbench Minecraft Modeling Skill, Minecraft Asset Integration Skill, NeoForge Runtime Resource Layout, Minecraft Textures and UV Skill, Phase 1 — Art Pipeline

### Community 3 - "GeckoLib Animation & Sync"
Cohesion: 0.40
Nodes (3): Spinning-Top Animation State Design, GeckoLib Animation Skill, Phase 3 — Animation and Feedback

## Knowledge Gaps
- **1 isolated node(s):** `NeoForge Runtime Resource Layout`
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 7 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **4 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Antigravity Beyblade Mod Toolkit` connect `Agent Rules & Quality Gates` to `Gameplay Systems & Roadmap`, `3D Art & Asset Pipeline`, `GeckoLib Animation & Sync`, `NeoForge 1.21.1 Platform Target`, `Asset Identifiers & Validation`?**
  _High betweenness centrality (0.479) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `Minecraft Asset Integration Skill` (e.g. with `Minecraft Textures and UV Skill` and `Phase 1 — Art Pipeline`) actually correct?**
  _`Minecraft Asset Integration Skill` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `NeoForge Runtime Resource Layout` to the rest of the system?**
  _1 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Why does `Project-Wide Agent Instructions (AGENTS.md)` connect `Agent Rules & Quality Gates` to `Gameplay Systems & Roadmap`, `NeoForge 1.21.1 Platform Target`?**
  _High betweenness centrality (0.162) - this node is a cross-community bridge._
- **Why does `Beyblade Gameplay Systems Skill` connect `Gameplay Systems & Roadmap` to `Agent Rules & Quality Gates`?**
  _High betweenness centrality (0.134) - this node is a cross-community bridge._