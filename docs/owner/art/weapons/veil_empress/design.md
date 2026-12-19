# Veilbow - weapon of veil_empress (design, Blender model, NOT wired)

Model: `weapon.png`, `weapon_side.png`, `weapon.glb`. Blender (bpy 5.3), Minecraft style: low-poly flat-shaded facets, 16x16 nearest-neighbour pixel textures, emissive glow parts (script `tools/blender/gacha_weapons_v4.py`). Original design.
Kind: bow (draw and release). Tensura engravings (rule 6, to list in `item/WeaponEngravings.java` when wired): magic_interference, barrier_piercing.

## Three abilities
1. **Petal Volley** - Draws five homing petal arrows that curve to different targets.
2. **Veil of Mirage** - Releases a veil that leaves a decoy afterimage while she blinks 8 blocks away; enemies target the decoy for 3 s.
3. **Rose Tempest** - Charged shot that bursts on impact into a whirling storm of petals that cuts and blinds enemies inside.

## AAA (Souls-like, Elden-Ring-grade) VFX description - no VFX code yet
The string is a line of light that hums as it is drawn, petals gathering at the nock. Petal Volley arrows leave soft pink-silver trails that bend in graceful arcs. Veil of Mirage pulls a translucent silk sheet around her that dissolves into drifting petals while the decoy remains shimmering. Rose Tempest explodes into a tall spiral of petals with a rose-gold glow and a chiming chord.

## Custom particles (like the Shinso sword; to be built through the Fx facade and the perf budgets)
petal_drift, silk_ribbon, light_string_glow, rose_glint

## Better Combat
Bow draw and release through the vanilla/Better Combat bow path. The weapon is ONLY the bow: the arrows are magic (petal-light projectiles spawned by the string as VFX), so no physical arrow is modelled.

## Cost and caveats
- New asset size if wired: one low-poly mesh (tens of KB) plus a 16x16 texture, under 0.3 MB; it must be baked to the mod's item-model format before use.
- Worst-case runtime cost when implemented: particle emitters capped per player (a few per tick), far players skipped, no per-tick world scans; abilities use cooldowns and server-side damage and status effects.
- Honest limits: previews are Blender renders; the glow is emissive colour (no true bloom); nothing was seen in a game; no armour in this step (the owner is making the armour prompt).
