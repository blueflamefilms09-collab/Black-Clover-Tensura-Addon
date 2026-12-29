# Layered flipbook VFX: rollout plan (5.15.0 on)

Method (from the PhotoCraft video): four white layers (glow, rim, mid, core), a 4x4 sheet of 16 frames at 1024 px, nothing within 4 px of a cell edge, tinted in game, drawn as stacked flipbook quads, with a flash and a short camera shake on the hit.
Source: `tools/vfx_flipbook/gen_lightning.py` (Python imaging libraries; PhotoCraft's `photocraft-cli` is built and available for grading/compositing steps).

Rules for every batch: one effect family per release, old drawing kept behind a client setting (`vfx.layeredFlipbooks`), Time Magic VFX never touched, worst-case quads stated, CI green before the release.

| Batch | Family (VfxShape groups) | State |
|---|---|---|
| 1 | Lightning: LIGHTNING_SPEAR hit (done 5.15.0; Raikiri and Lightning Cutter use it), LIGHTNING_GOD pillar (done 5.16.0); next FX_LIGHTNING_ARC, LIGHTNING_FIEND, GREED_LIGHTNING | in progress |
| 2 | Fire: FIRE_BURST (done 5.17.0, 2048 px hero tier); next FIRE_PILLAR, FLAME_EXPLOSION, FIRE_SPIRAL, FIRE_WILD, FX_FIRE_ERUPTION, FIRE_LION, FIRE_SPEAR | in progress |
| 3 | Water: WATER_SPLASH, WATER_BURST, WATER_CRASH, WATER_NEST | planned |
| 4 | Wind: WIND_SLASH, WIND_GALE, FX_WIND_GUST, WIND_EMPEROR | planned |
| 5 | Earth: EARTH_SPIKES, STONE_SPIKES, EARTH_RISE, EARTH_FISSURE | planned |
| 6 | Ki: KI_BLAST, KI_BEAM, KI_SHOCKWAVE impacts | planned |
| 7 | Circles and seals: MAGIC_CIRCLE_EXPLOSION, DEVIL_CIRCLE, SEAL_*, ALCHEMY_CIRCLE | planned |
| 8 | Dark/space/other: ANTI_MAGIC_SLASH, SPACE_PORTAL, POISON_*, BLOOD/BONE/BLACK OIL layers | planned |
| - | Time Magic (TIME_*) | never touched (CLAUDE.md rule 3) |

Scale: about 100 shapes, 200 layer classes and 1,941 particle textures exist; "all" is many releases, not one.

## 5.15.0 (batch 1, first effect)
NEW: four sheets `textures/particle/lfb_lightning_{glow,rim,mid,core}.png`; `RobloxStyle.layeredStrike`; setting `vfx.layeredFlipbooks` (default on).
REPLACED (only while the setting is on): the lightning spear's hit (core + one flip-burst) is now the 4-layer strike plus a 6-tick camera shake on the first tick. KEPT: the old drawing, selectable by the setting; bolt ribbons, fork.
Worst case: 4 quads for the strike instead of 3 (core shell 2 + flip-burst 1), one spark instead of two, so the lightning spear stays at 18 quads; no allocation; shake is client-only and falls off with distance; nothing new is sent over the network.
NOT included: hitstop (it must be decided on the server, not built), a white flash beyond the core layer's bright first frames.

## Quality tiers (from 5.17.0)
- Standard: 1024 px sheets (256 px cells, 4 px margin), about 16 MB of texture data per effect (4 layers; about 22 MB with mipmaps). Small and frequent effects.
- Hero: 2048 px sheets (512 px cells, 8 px margin), about 64 MB per effect (about 85 MB with mipmaps). Big impacts only, a few at a time.
