# Starless Orrery - weapon of hollow_star (design, Blender model, NOT wired)

Model: `weapon.png`, `weapon_side.png`, `weapon.glb`. Blender (bpy 5.3), Minecraft style: low-poly flat-shaded facets, 16x16 nearest-neighbour pixel textures, emissive glow parts (script `tools/blender/gacha_weapons_v4.py`). Original design.
Kind: staff (two-handed caster staff); built like Emberwake (same gold wing prongs rooted in the collar) with its own head: thick faceted violet ring, dark void sphere, five 3D gold stars that SPIN around it (spin.gif, keyframed in weapon.glb). Tensura engravings (rule 6, to list in `item/WeaponEngravings.java` when wired): magic_interference, barrier_piercing.

## Three abilities
1. **Void Eclipse** - Opens the hollow ring in front of her for 3 s; it swallows projectiles and spells that enter and fires them back at the caster at double speed.
2. **Constellation Chain** - The five orbiting stars lock onto up to five enemies and link them with threads of light; damage dealt to one is shared with the linked others.
3. **Starfall Requiem** - Channelled rain of star shards in a wide circle that leaves lingering star-dust pools which slow enemies.

## AAA (Souls-like, Elden-Ring-grade) VFX description - no VFX code yet
The ring is a perfect black disc with a thin violet corona. When Void Eclipse opens, the sky around her dims and a slow lens distortion pulls nearby dust into it; projectiles stretch into streaks as they are swallowed and the return shot leaves a golden thread behind. Constellation Chain draws shining lines between targets that pulse in a heartbeat rhythm with a star chime. Starfall Requiem drops shards with long white tails, each impact blooming a small gold star that fades into drifting dust.

## Custom particles (like the Shinso sword; to be built through the Fx facade and the perf budgets)
star_mote, void_ring_shimmer, thread_light (line particles between linked targets), star_dust

## Better Combat
Not melee (caster staff).

## Cost and caveats
- New asset size if wired: one low-poly mesh (tens of KB) plus a 16x16 texture, under 0.3 MB; it must be baked to the mod's item-model format before use.
- Worst-case runtime cost when implemented: particle emitters capped per player (a few per tick), far players skipped, no per-tick world scans; abilities use cooldowns and server-side damage and status effects.
- Honest limits: previews are Blender renders; the glow is emissive colour (no true bloom); nothing was seen in a game; no armour in this step (the owner is making the armour prompt).
