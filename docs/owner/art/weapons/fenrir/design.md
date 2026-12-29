# Brokenbond - weapon of fenrir (design, Blender model, NOT wired)

Model: `weapon.png`, `weapon_side.png`, `weapon.glb`. Blender (bpy 5.3), Minecraft style: low-poly flat-shaded facets, 16x16 nearest-neighbour pixel textures, emissive glow parts (script `tools/blender/gacha_weapons_v4.py`). Original design.
Kind: chain weapon: grip with a broken shackle cuff, a swinging gold-and-iron chain and a frost crescent fang on the end (chain scythe style). Tensura engravings (rule 6, to list in `item/WeaponEngravings.java` when wired): severance, barrier_piercing.

## Three abilities
1. **Snap the Bond** - Whips the chain out to hook an enemy and yank them in; hitting a bound target breaks one chain link and releases a burst of frost.
2. **Wolf's Leap** - He lunges forward with the fang swinging in a wide crescent arc; every enemy hit is frosted and knocked back.
3. **Gleipnir Howl** - Slams the fang into the ground; the chain unravels outward as a ring of frozen golden links that roots nearby enemies, with a pack of ice wolves bursting from the ground.

## AAA (Souls-like, Elden-Ring-grade) VFX description - no VFX code yet
The crescent fang trails a pale-blue frost arc as it swings; the chain rattles with a deep metallic hum and throws golden sparks. Snap the Bond: a gold line streaks to the target with a loud snap, a ring of frost cracks across the ground and one link flies off, glowing. Wolf's Leap: a long crescent shockwave in the air, white fur-like mist in the wake, a low growl. Gleipnir Howl: the chain explodes outward in a spiralling ring of golden links frozen in ice, each one flaring cyan before shattering into snowflakes, and ghostly ice-wolf silhouettes rush outward with a howl and a rising choir.

## Custom particles (like the Shinso sword; to be built through the Fx facade and the perf budgets)
frost_arc (blade trail), chain_spark (gold sparks), link_shard (flying link pieces), howl_ring (ground ring)

## Better Combat
Chain scythe style: two-handed, reach 3.0 with the chain; use Better Combat's own scythe/long swing animations.

## Cost and caveats
- New asset size if wired: one low-poly mesh (tens of KB) plus a 16x16 texture, under 0.3 MB; it must be baked to the mod's item-model format before use.
- Worst-case runtime cost when implemented: particle emitters capped per player (a few per tick), far players skipped, no per-tick world scans; abilities use cooldowns and server-side damage and status effects.
- Honest limits: previews are Blender renders; the glow is emissive colour (no true bloom); nothing was seen in a game; no armour in this step (the owner is making the armour prompt).
