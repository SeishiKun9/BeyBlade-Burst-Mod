# Beyblade Mod — Suggested Roadmap

## Phase 0 — Project audit
- [ ] Confirm mod id, package, NeoForge version, Gradle plugin, and Java 21.
- [ ] Confirm GeckoLib 1.21.1 NeoForge dependency, if needed.
- [ ] Build the untouched project successfully.

## Phase 1 — Art pipeline
- [ ] Create one static top model in Blockbench.
- [ ] Create one high-detail source model in Blender.
- [ ] Define texture resolution, palette, pivots, and export destinations.
- [ ] Import and render one test asset in-game.

## Phase 2 — Vertical gameplay slice
- [ ] Register one top item.
- [ ] Register one launcher item.
- [ ] Create one arena/stadium.
- [ ] Implement server-authoritative launch and spin lifecycle.
- [ ] Implement match states and one win condition.
- [ ] Test client and dedicated server.

## Phase 3 — Animation and feedback
- [ ] Add GeckoLib model and animation controller if the asset needs skeletal animation.
- [ ] Add launch, spin, wobble, collision reaction, and stop visuals.
- [ ] Add sound and visual effects.
- [ ] Verify animation state follows synchronized gameplay state.

## Phase 4 — Customization
- [ ] Add modular part data.
- [ ] Add assembly UI/inventory flow.
- [ ] Add multiple original parts and balance them.
- [ ] Add localization and accessibility options.

## Definition of done
A player can assemble a top, launch it into an arena, observe a synchronized match, and receive a correct result without client/server errors.
