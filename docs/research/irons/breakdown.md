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

## Addon research (Modrinth, 1.21.1): what was scanned (2026-12)
Scanned for geo/armour/staff models: Cataclysm: Spellbooks (Cursium Mage, Abyssal Warlock, Ignis, Pharaoh, Nameless, Bloom Stone, Engineer, Excelsius), Somake Spells (Aquamancer = the water mage, Abyssium), Hazen 'n Stuff (198 geo / 120 armour textures: Nautilus Knight, Elder Guardian, Abyssal Jellyfish, Mithril/Pyrium/Fireblossom Battlemage, Frostbite Knight, Permafrost Prince, ...), Monsters & Spellbooks (92 geo), Apprentice's Codex (72 geo), Discerning the Eldritch, Magic From The East, Acolyte, Wizard Samurai, Spellbooks of Twilight, Alshanex's Familiars, Authorities, Wind's Spellbooks, Aeromancy, Galosphere, Alex's Caves, Farmer's Spell, Stars Aligned, Asterism Arcanum. No armour models in: Create Wizardry, Eldritch Expansions, Legendary Mage, Paladin Spells, Reliquified, Unstable Magic, Jeff's ISS, Arcane Armor Trims, Tensura Compat (Tensura Compat: Iron's Spells is a bridge and is worth reading when the Tensura jar is available).
Not found as a separate mod: a "water battle mage" set; closest are Nautilus Knight (Hazen) and Cursium Mage (Cataclysm).

## Real construction (Cursium Mage, dissected cube by cube, 96x96 sheet)
These are armour MODELS, not skin layers. Pieces stand off the body:
- head: 9x2x9 crown band (inflate 0.25) + three 45-degree-rotated gem cubes on the front + two horns each made of 4 cubes (7x3x3, 3x6x3 and two 0-thick fin planes) rotated about 22 degrees
- chest: only an 8x6x4 plate (inflate 0.76) + an 8x12x4 cloth layer (inflate 0.5) + a 5x7x1 tabard hanging in front of the legs
- shoulder (per arm): a 6x3x5 flared plate rotated 10 degrees (inflate 0.75) + a 4x5x4 block (0.75) + a 5x1x5 collar (0.5)
- hips: 3x6x4 flare plates rotated 22.5 degrees outward (inflate 0.51)
- boots: 4x4x4 (0.5) + 4x6x4 (0.75), two layers
Rule for this mod: every set gets stand-off plates and rotated pieces like this, not only tight shells.

## Aquamancer (Somake Spells), dissected: 12 cubes, 27 colours, 128x128 sheet
- hat: 16x1x16 brim tilted 5 degrees; 9x5x9 crown; 5x8x5 top cone tilted -17.5 degrees (a bent, floppy tip)
- coat: 8x15x4 (inflate 0.45) reaching well below the waist + an 8x12x4 inner layer (0.15)
- arms: 4x12x4 sleeve (0.4), a 4x3x4 shoulder cap (0.8) tilted 12.5 degrees, and a 5x12x0 ribbon flap beside each arm rotated 27.5 degrees (a thin wavy flag of cloth)
- legs: plain 0.35 layer + a 0.6 boot layer
- painting: flat blue panels, a 1px lighter rim around every panel, a dark disc on the hat top, a few clean light/dark horizontal stripes on the chest. No noise at all.
Lessons: restraint, a huge readable hat, long coat, tilted caps and thin ribbon flaps; every surface is a flat colour framed by a bright 1px rim.

## House rules for every armour made for this mod (owner, 2026-12)
1. SHADING, NOT MIX-AND-MATCH: each material is ONE colour ramp (3-4 close tones of the same hue). Light comes from one direction (left), faces are lit front > back > sides, and every surface darkens softly toward the bottom. Never scatter unrelated colours; accents (gold trim, a teal ribbon) are separate materials with their own ramps. Implemented for hand-drawn grids in `hand_overlay` (`tools/blockbench/gacha_characters.py`).
2. Build real armour construction (stand-off plates, double shoulders, open split skirts with a gap and a centre ribbon, wide chest block, long hanging panel), not tight shells.
3. Hand-drawn pixel grids per face; no random speckle.
4. Study copies (recoloured reference sets) stay in the scratch folder, never in the repo; only original redraws ship.
