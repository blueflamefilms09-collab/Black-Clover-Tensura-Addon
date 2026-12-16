# Archmage of Embers v2 (ember_archmage) - redesign proposal, NOT wired

Replaces nothing yet: the old design (`../design.md`, `tools/blockbench/gacha_new/ember_archmage.py`) is KEPT (rule 2). If the owner approves, v2 replaces it (rule 5: REPLACEMENT of the NPC look; the weapon is NEW).

## Owner feedback addressed
- "armour and NPC issue": the old one was a 294-cube sprawl with a giant phoenix that hid the body. v2 is a normal **Minecraft player-model human** (8x8x8 head with a player-style face: angled brows, golden eyes, lips; 8x12x4 body; 4x12x4 arms; 4x12x4 legs), 41 cubes bare / 93 with armour.
- **Signature pose** from the card: both arms thrown wide and up, palms open, flame rising from the hands, flame-hair rising.
- **WITHOUT armour** (`bare_*.png`): bronze skin, flame-red hair, small crimson bandeau + loin wrap, gold anklets, hand flames. **WITH armour** (`armour_*.png`): see below.

## Armour set "Pyre Regalia" (Iron's-Spells-style construction rules from docs/research/irons/breakdown.md; own design, nothing copied)
- One loud silhouette feature: huge black gold-edged pauldrons with three gold spikes each, plus a floating gold flame crown with a halo of nine radial flame spikes behind the head.
- Layered shells, few cubes: crimson coat shell over the body, black gold-trimmed bodice with a ruby gem, gold sash with hanging tail, high black collar plates, bell sleeves (shell + flared cuff with gold bands and a ragged flame hem) that follow the raised arms, long crimson skirt with back train and side sweeps, gold chain lattice on the left leg slit, black gold-cuffed boots.
- Tiny palette: crimson (170,26,34), black (24,16,22), ONE accent metal gold (232,184,76), flame ramp yellow/orange/red; flat 3-4 value steps, 1px rim, ragged alpha hems.

## Weapon (Blender, rule 14): **Emberwake, the Phoenix Scepter**
Model: `staff_blender.png`, `staff_side.png`, `emberwake.glb` (`tools/blender/gacha_ember_archmage_staff.py`, bpy 5.3 Cycles). Iron-wood shaft, wrapped crimson grip with gold rings and tassel, gold phoenix-wing cradle (6 blades + ember feather tips), hovering molten orb with white core, gold orbit ring and six flame petals. Looks come from this mod's staffs (gold rings + head cradle) and the Iron's-Spells idea of one ornamented head on a thin shaft.
Engravings (rule 6): `holy_weapon`-style fire theme is not a Tensura engraving, so use **magic_interference** and **severance**.
Abilities:
1. **Rebirth Pyre** - once per long cooldown, lethal damage instead consumes a phoenix charge: the wielder is revived at 30% HP in a ring of flame that damages and pushes away enemies.
2. **Phoenix Dive** - sends a flame phoenix in a line; it burns everything it passes and leaves a short fire trail that heals allies standing in it.
3. **Cinder Cataclysm** - channel for 3 s with arms raised (the card pose); molten meteors fall in a ring, each leaving a lava pool for a few seconds.
AAA (Elden-Ring-grade) VFX description, no code: casting the arms-raised pose pulls the screen colour toward ember orange with slow heat-haze distortion; sparks stream UP the shaft into the orb which swells and flares white; Rebirth Pyre bursts as a huge phoenix silhouette made of layered additive feathers, a shockwave ring that kicks ash and embers off the ground, a 4-frame hit-stop and a low choir swell; Phoenix Dive leaves a trail of drifting golden feather particles that fade into soot; meteors have long glowing tails, impact flashes, lingering lava cracks that pulse. All budgets via the perf package when implemented.

## Honest limits and scores
- .bbmodel is script-written (rule-15 fallback), previews are real web Blockbench renders; not hand-modelled in the app.
- Weapon is a Blender prop only: not held in the Blockbench model (cube model cannot carry a mesh), the card pose has both hands free.
- Cube arms/hair are blocky; the flowing cloth of the card is not matched; the phoenix is left out of the model (it is the Rebirth Pyre / Phoenix Dive spell effect).
- Self-score: bare 6/10, armour 5.5/10, staff 6/10. Not seen in a game; no jar cost yet (proposal only; if approved: one 256x256 sheet per state, ~tens of KB, plus the staff mesh, well under 1 MB, reusing nothing needing new textures beyond that).
