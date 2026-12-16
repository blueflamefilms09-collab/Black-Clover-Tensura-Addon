# Sanguine Regalia - weapon of crimson_sovereign (design, Blender model, NOT wired)

Model: `weapon.png`, `weapon_side.png`, `weapon.glb`. Blender (bpy 5.3), Minecraft style: low-poly flat-shaded facets, 16x16 nearest-neighbour pixel textures, emissive glow parts (script `tools/blender/gacha_weapons_v4.py`). Original design.
Kind: long blade (two-handed); blade now exactly centred on the hilt axis and closed at the tip. Tensura engravings (rule 6, to list in `item/WeaponEngravings.java` when wired): severance, barrier_piercing.

## Three abilities
1. **Blood Tithe** - Hits charge the crimson vein in the blade; at full charge the next slash is empowered and heals him for a fraction of the damage dealt.
2. **Sovereign Decree** - Drives the blade into the ground and draws a crimson sigil ring that roots enemies inside for 2 s.
3. **Crimson Eclipse** - Leaping overhead slash that detonates a red crescent shockwave on landing and briefly turns the area dark red.

## AAA (Souls-like, Elden-Ring-grade) VFX description - no VFX code yet
The vein glows brighter with every hit and pulses like a heartbeat. The empowered slash leaves a thick crimson ribbon trail and a razor-thin white edge flash. Sovereign Decree burns a spinning rune circle into the ground with rising red motes and a deep bell toll. Crimson Eclipse darkens the screen edges, a red moon-shaped shockwave rolls outward with embers, a 4-frame hit-stop and a low brass chord.

## Custom particles (like the Shinso sword; to be built through the Fx facade and the perf budgets)
blood_mote, crimson_ribbon (blade trail), rune_ring, ember_red

## Better Combat
Two-handed long blade, reach 3.2, slow heavy slash animations from Better Combat's own list. Shape: an original long, slender, straight single-edged blade with a clean pointed tip (owner asked for a Shinso-like but lesser blade; no Shinso sword exists in the repo, so this is original, not a copy).

## Cost and caveats
- New asset size if wired: one low-poly mesh (tens of KB) plus a 16x16 texture, under 0.3 MB; it must be baked to the mod's item-model format before use.
- Worst-case runtime cost when implemented: particle emitters capped per player (a few per tick), far players skipped, no per-tick world scans; abilities use cooldowns and server-side damage and status effects.
- Honest limits: previews are Blender renders; the glow is emissive colour (no true bloom); nothing was seen in a game; no armour in this step (the owner is making the armour prompt).
