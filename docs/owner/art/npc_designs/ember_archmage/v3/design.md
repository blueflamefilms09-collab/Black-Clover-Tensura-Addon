# Archmage of Embers v3 - redo after the owner's v2 verdict (proposal, NOT wired)

v2 (`../v2/`) and the original (`../design.md`) are KEPT. v3 replaces them only if approved (rule 5: REPLACEMENT of the NPC look + staff look).
Original design: Minecraft player-model human (style level taken from the Tensura human NPCs, no characters or armours copied). Stances: **card** (arms up), **idle** (relaxed, staff held low), **combat** (lunge, casting hand forward). Each with **bare** (no armour) and **armour**; files `bare_<stance>_{front,three,back}.png`, `armour_<stance>_*.png`, `*_all.png` strips.

## Fixes for the verdict
- **Floating fire**: the old floating cubes and spike halo are gone. Fire is now real fire: pixel flame sprites (teardrop shape, wide at the base, white-yellow core, orange body, red ragged tips, transparent flicker holes) on crossed planes, like Minecraft's own fire. Used only where fire belongs: tongues rising from the crowned hair, a flame over each open palm (card), a large flame in the casting hand (combat), a flame over the orb of the held staff (idle). No loose embers.
- **Armour "Cinder Regalia"**: black undersuit; crimson cuirass with gold border and a ruby diamond emblem; back plate; high gold-edged collar; black belt with gold buckle, ruby and chains; tabard with a gold flame-motif spine over a split skirt with gold ragged hems; full-length back cape (crimson, black lining); three-plate crimson pauldrons each with one gold horn; gold-black bracers on both forearms that follow the arm pose; boots with crimson cuffs and gold toes; gold circlet with three points and a ruby. Tiny palette: crimson, black, ONE accent metal gold, ruby. Armour pieces attach to their body part and rotate with it in every stance.
- **Idle / combat stances** added (arms and legs rotate about the shoulder/hip pivots; armour follows).

## Weapon: Emberwake v3 (Blender, Minecraft-style) - `staff_blender.png`, `staff_side.png`, `staff_close.png`, `emberwake_v3.glb`
Low-poly: 8-sided shaft, faceted flat-shaded parts, 16x16 nearest-neighbour pixel textures (box projected). Every part attaches: shaft -> gold collar -> four gold prongs that curve in and hold the orb -> orb (kept: orange shell + white core) with the gold orbit ring (kept, floats on purpose with its aura). Crimson grip wrap with gold bands and tassels, gold butt spike.
Name/abilities/engravings unchanged from v2: **Rebirth Pyre** (phoenix revive burst), **Phoenix Dive** (flame phoenix line), **Cinder Cataclysm** (meteor ring); engravings magic_interference and severance.
**Enchanted-item glow + custom particles (like the Shinso sword; descriptions only, no VFX code, to be built through the Fx facade and perf budgets):**
1. `ember_mote` - tiny glowing orange-gold squares rising from the orb in slow spirals (2-4 per tick near the owner, none beyond 32 blocks), fade to red then soot.
2. `ember_glint` - Minecraft-enchant-style diagonal shimmer sweeping over the staff head texture every 2 s (orange-violet band), always on while held.
3. `heat_veil` - faint rising distortion ring above the orb when charged.
4. `phoenix_feather` - golden feather-shaped sprite that peels off the prongs on cast and drifts down, glowing (Rebirth Pyre, Phoenix Dive).
5. `cinder_lick` - small flame sprite licks around the orb ring while channelling (Cinder Cataclysm).
AAA VFX (Elden-Ring-grade) text from v2 still applies. Worst-case cost when implemented: capped motes per player (4/tick), far players skipped, one shimmer per held staff; no entities.

## Honest limits and scores
- .bbmodel files script-written (rule-15 fallback), previews rendered in real web Blockbench. Not seen in a game.
- Staff: the pixel textures are barely visible at this render distance, the shaft reads dark grey, the glow is a faint halo not a true bloom (Blender's compositor glow was not used); it is clean and low-poly but not yet great. Staff in the stance previews is a cube placeholder (idle only).
- Combat stance: legs lunge but the long skirt hides most of it. Flames are flat crossed planes (read well front-on, thin from some angles).
- Self-score: bare 6/10, armour 6.5/10 (was 5.5), fire 6.5/10 (was ~3), staff 5.5/10.
- Jar cost if approved: one 256x256 sheet per state/stance variant (can share one; tens of KB) + staff glb/texture; under 1 MB.
