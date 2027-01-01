# Bastion Aegis - weapon of last_bulwark (design, Blender model, NOT wired)

Model: `weapon.png`, `weapon_side.png`, `weapon.glb`. Blender (bpy 5.3), Minecraft style: low-poly flat-shaded facets, 16x16 nearest-neighbour pixel textures, emissive glow parts (script `tools/blender/gacha_weapons_v4.py`). Original design.
Kind: tower shield (vanilla shield path, blocks like a shield). Tensura engravings (rule 6, to list in `item/WeaponEngravings.java` when wired): magic_interference, severance.

## Three abilities
1. **Stone Stance** - Planting the shield (hold block) removes knockback and cuts incoming damage by 60% while slowing him; the glowing seams brighten with each blocked hit.
2. **Ruin Slam** - Shield bash that sends a line of rising stone slabs forward, damaging and launching enemies.
3. **Last Stand** - Below 25% HP, raises a dome of stone and light over nearby allies for 5 s; the seams flare and the dome cracks away as it ends.

## AAA (Souls-like, Elden-Ring-grade) VFX description - no VFX code yet
Blocked hits spark with cyan light that runs along the stone seams like veins. Stone Stance plants with a dull thud, dust rings and a faint low hum. Ruin Slam sends slabs erupting one after another with falling rock chips and a screen shake. Last Stand raises a translucent hexagonal dome etched with the seam pattern, each blow rippling light outward and cracking a hairline that spreads until the dome bursts into glittering gravel.

## Custom particles (like the Shinso sword; to be built through the Fx facade and the perf budgets)
seam_spark (light running along seams), stone_chip, dust_ring, dome_ripple

## Better Combat
Shield compatibility through the vanilla shield path (blocking only; no swing attributes).

## Cost and caveats
- New asset size if wired: one low-poly mesh (tens of KB) plus a 16x16 texture, under 0.3 MB; it must be baked to the mod's item-model format before use.
- Worst-case runtime cost when implemented: particle emitters capped per player (a few per tick), far players skipped, no per-tick world scans; abilities use cooldowns and server-side damage and status effects.
- Honest limits: previews are Blender renders; the glow is emissive colour (no true bloom); nothing was seen in a game; no armour in this step (the owner is making the armour prompt).
