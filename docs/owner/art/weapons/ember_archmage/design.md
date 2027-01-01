# Emberwake, the Phoenix Scepter - weapon of ember_archmage (design, Blender model, NOT wired)

Model: `weapon.png`, `weapon_side.png`, `weapon.glb`, plus `weapon_v4.png` / `weapon_v4.glb` (improved staff try, see below). Blender (bpy 5.3), Minecraft style: low-poly flat-shaded facets, 16x16 nearest-neighbour pixel textures, emissive glow parts (script `tools/blender/gacha_ember_archmage_staff_v3.py`). Original design.
Kind: staff (two-handed caster staff); back to the ORIGINAL v3 design (four gold prongs holding the orange orb, gold orbit ring with runes, ember motes) with better materials and glow; the orbit ring and the ember motes SPIN in opposite directions (spin.gif, keyframed in weapon.glb). Tensura engravings (rule 6, to list in `item/WeaponEngravings.java` when wired): magic_interference, severance.

## Three abilities
1. **Rebirth Pyre** - Once per long cooldown, lethal damage instead spends a phoenix charge: revive at 30% HP inside a ring of flame that burns and pushes enemies away.
2. **Phoenix Dive** - Sends a flame phoenix in a line; it burns everything it passes and leaves a short fire trail that heals allies standing in it.
3. **Cinder Cataclysm** - Channel 3 s with arms raised; molten meteors fall in a ring, each leaving a lava pool for a few seconds.

## AAA (Souls-like, Elden-Ring-grade) VFX description - no VFX code yet
The orb swells and flares white as sparks stream up the shaft. Rebirth Pyre bursts as a huge phoenix silhouette of layered additive feathers with a ground shockwave that kicks ash and embers, a 4-frame hit-stop and a low choir swell. Phoenix Dive leaves drifting golden feather particles that fade to soot. Meteors have long glowing tails, white impact flashes and pulsing lava cracks.

## Custom particles (like the Shinso sword; to be built through the Fx facade and the perf budgets)
ember_mote, ember_glint (enchant shimmer), heat_veil, phoenix_feather, cinder_lick (details in ../../npc_designs/ember_archmage/v3/design.md)

## Better Combat
Not melee (caster staff): no weapon_attributes file needed; if swung, two-handed staff, reach 2.5.

## Cost and caveats
- New asset size if wired: one low-poly mesh (tens of KB) plus a 16x16 texture, under 0.3 MB; it must be baked to the mod's item-model format before use.
- Worst-case runtime cost when implemented: particle emitters capped per player (a few per tick), far players skipped, no per-tick world scans; abilities use cooldowns and server-side damage and status effects.
- Honest limits: previews are Blender renders; the glow is emissive colour (no true bloom); nothing was seen in a game; no armour in this step (the owner is making the armour prompt).
