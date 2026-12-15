# Iron's Spells 'n Spellbooks 3.16.4: how its armour, staffs and books are built

Source: the official jar (Modrinth), every geo/model opened in REAL Blockbench (web) with `tools/blockbench/geo_batch.js`, `geo_shot.js`, `item_batch.js`.
Technique study only: no model, texture or name is copied into this mod. Entries that are not useful here (dev staff, patchouli book, test layers) were skipped.

## Armour sets (cubes on a 96x96 sheet)
archevoker 19, battlemage 22, cryomancer 19, cultist 16, electromancer 16, infernal sorcerer 11, netherite 30, paladin chest 12, plagued 23, priest 17, pumpkin 28, pyromancer 19, shadowwalker 25, tarnished 15, wandering magician 12, wizard 23.

## The rules every set follows
1. **One loud silhouette feature per set**: a huge brimmed hat (archevoker, electromancer, pyromancer, pumpkin, netherite), a bone-white hood (cryomancer, priest + halo), a plague beak (plagued), huge square pauldrons (archevoker, shadowwalker), a gold winged mantle (infernal). You can name the set from its shadow.
2. **Layered shells, few cubes**: head shell (8x8x8 inflated ~0.3), long coat shell (body inflated ~1.0), chest/leggings-torso shell (~0.4-0.75), two arm shells (~0.9 and ~0.5), two leg shells, boot shell. Brims are 0-thick crossed planes.
3. **Tiny palette**: about 38 colours per sheet. 2-3 materials and ONE accent metal (gold, copper, red). Surfaces are flat, in 3-4 value steps. No grain, no noise, no gradients.
4. **Detail = bold accents, not texture noise**: a belt buckle, a clasp ring, a trim line along the coat edge, 1-3 glowing pixels, a skull or crest. Each is 2-6 pixels and high contrast.
5. **Ragged hems**: coat and sleeve bottoms are cut with alpha so the edge breaks up; boots show only the lower rows.
6. **Value contrast**: dark body + bright accent (pyromancer, archevoker) or bright body + dark face/inner (cryomancer, priest).

## Staffs and books (item models)
- Staffs: 7-13 cubes. A long thin shaft (2x2 or 2x1 cubes, 1-2 colour steps) plus ONE ornamented head: gnarled wood fork with a dark collar (graybeard), a crown of ice shards (ice), a hooked top (nines). Pyrium staff uses a GeckoLib model with orb/head/haft textures.
- Spell books: held-model of 4-5 cubes: cover shell, page block, spine, corner plates, clasp. Cover colour = tier (copper, iron, gold, diamond, netherite); the bold metal clasp/corners carry the look; the inventory icon is a flat sprite.
- Weapons (claymore, rapier, dagger, summoned blades) are handheld sprites in inventory with GeckoLib models for the summoned versions.

## What this means for this mod (applies to every armour redo, follower and staff)
- Build each set from 15-30 cubes with the shell recipe above, ONE silhouette feature, 2-3 materials + one accent, flat 3-step shading, ragged hems, 2-6 pixel bold details.
- Staffs: shaft + one ornamented head (7-13 cubes). Books: 4-5 cubes with a metal accent.
- NOT taken: their spell/casting code, GeckoLib dependency, names, textures, particles.
