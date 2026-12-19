# Rimefang Pair - weapon of winterfang (design, Blender model, NOT wired)

Model: `weapon.png`, `weapon_side.png`, `weapon.glb`. Blender (bpy 5.3), Minecraft style: low-poly flat-shaded facets, 16x16 nearest-neighbour pixel textures, emissive glow parts (script `tools/blender/gacha_weapons_v4.py`). Original design.
Kind: dual-wield icy daggers (one per hand): two identical short faceted ice blades, simple guard, blue wrapped grip, ice pommel; two small frost crystals at the guard. Tensura engravings (rule 6, to list in `item/WeaponEngravings.java` when wired): severance, barrier_piercing.

## Three abilities
1. **Glacier Stride** - He summons short ice platforms under and ahead of his feet (about 6 over 2 s) so he can cross air gaps, water and lava; each platform melts after 3 s.
2. **Fang Flurry** - Six-hit alternating blade flurry; every hit frosts the target, the sixth shatters the frost for bonus damage.
3. **Winter Howl** - A forward cone of frost shockwave that slows, freezes the ground and knocks small enemies back.

## AAA (Souls-like, Elden-Ring-grade) VFX description - no VFX code yet
Glacier Stride: each step crystallises a hexagonal ice slab from the foot outward with a bright rim and a soft blue ground haze; slabs crack and fall as glittering shards when they expire. Fang Flurry: every slash leaves a long cyan afterimage arc and a frost glyph that blooms on the target; the sixth hit freezes time for 3 frames (hit-stop), then the frost explodes outward as spinning crystal shards with a bell-like chime. Winter Howl: a wolf-head-shaped shockwave of white mist races outward, the ground ices in a spreading star pattern, and snow motes hang in the air.

## Custom particles (like the Shinso sword; to be built through the Fx facade and the perf budgets)
rime_shard (crystal chips), frost_breath (cold mist puffs on casts), ice_mote (slow drifting glints), frost_glyph (ground sigil)

## Better Combat
Dual wield (right plus left hand), swing animations from Better Combat's own sword list, reach 2.4, one-handed each.

## Cost and caveats
- New asset size if wired: one low-poly mesh (tens of KB) plus a 16x16 texture, under 0.3 MB; it must be baked to the mod's item-model format before use.
- Worst-case runtime cost when implemented: particle emitters capped per player (a few per tick), far players skipped, no per-tick world scans; abilities use cooldowns and server-side damage and status effects.
- Honest limits: previews are Blender renders; the glow is emissive colour (no true bloom); nothing was seen in a game; no armour in this step (the owner is making the armour prompt).
