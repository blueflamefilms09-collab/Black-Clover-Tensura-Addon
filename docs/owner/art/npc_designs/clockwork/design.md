# Clockwork Golem (SSSR tank) - design

Custom tall blocky machine body (not a player shape): 133 cubes, one 320x320 box-UV sheet (198 rows used), ~78 units tall (a player is 32).

Parts: brass/bronze boots, pistoned shins with knee cogs, thighs with cogs, waist and belt cog; chest with a round glowing amber core in a gold cage;
boiler and two exhaust stacks on the back with a big spoked cog halo behind (second smaller cog on top); head with an amber visor slit and a gold crown;
pauldrons with front cogs and steam vents (white puff cubes); crimson sash (front, hip, tail, back) with gold zig-zag hems and a crimson scarf.
Right arm (viewer's left, +x): upper arm hangs, forearm, palm and four fingers rotated -70 deg about the elbow so the open hand reaches forward like the card.
Left arm (viewer's right, -x): holds the shield. Shield: 36-wide round clock face (cream dial, 12 ticks, chased rim, round via transparent corners), octagon gold rim made of 8 rotated bars, hour and minute hands, hub, grip.

Palette: bronze 172/116/52, dark bronze 108/68/36, brass 214/164/74, gold 244/204/96, amber core 255/150/34 to 255/226/130, crimson 168/30/42, cream dial 236/222/184.

How it is built: tools/blockbench/gacha_new/clockwork.py writes tools/blockbench/gacha/clockwork.bbmodel and clockwork_sheet.png. It reuses element()/paint_cube() from gacha_characters.py; mirrored parts share UV blocks.
The .bbmodel is WRITTEN BY A SCRIPT (rule-15 fallback, as with the Wavecaller Adept), not hand-modelled in the Blockbench app; the renders (front/three/back) are from real web Blockbench via gacha_shot.js.
Blender: tools/blender/gacha_clockwork_prop.py (bpy 5.3, Cycles CPU) models the clock-face shield as a real mesh (hammered bronze body, torus rims, 24 gear teeth, ticks, hands, hub gem, straps, sash) -> clock_shield.glb and prop_blender.png.
That Blender mesh is a reference/preview; the in-game shield is the Blockbench cube version (not a baked Blender mesh).

Honest limits: the card is a huge painted steampunk titan; blocky cubes cannot match its curved pipes and plates. The hand is a fist-with-fingers block, not a detailed palm. Steam puffs use sheet alpha but render grey-white in Blockbench's shading.
The shield is flat to the front (compound y-turn rotations were skipped). Cube count and sheet are within budget. Not wired into the game; no animation, no skills.

Revision (reviewer 5.5/10 fixes): wider chest/shoulders and thicker legs/arms (pillar thighs, 11-14 wide); layered pauldrons with steel rim bands and chimney stacks venting dark translucent smoke (the grey-white puffs are gone);
larger gear-rimmed glowing core (ring, hot white-amber disc, bulb) plus steel chest panels; dark iron/bronze joints and steel-blue accents; pipe cubes on arms, shins, thighs and abdomen; domed helm with a glowing visor strip;
diagonal crimson chest band, long offset tails and a whip ribbon; reaching hand enlarged with three-segment fingers and thumb; tower shield scaled to 46 wide (taller than the torso), deep rim, four rim cogs, held in front of the arm, back with straps and grip;
back has twin smoke-capped exhaust stacks and four depth-layered cogs. Renders were taken with `gacha_shot.js clockwork out.png 36 215` (taller model needs the wider camera).
Still limits: no curves, shield not angled, the reaching hand reads small in front view (foreshortened). The Blender shield mesh remains a reference only.

---
# ART-1 pass (v3) - owner feedback: looks good; plain blocky arms (no realistic hands); maybe armour; run the clock through Blender; golem body stays Blockbench
Files: `tools/blockbench/gacha_new/clockwork_v3.py` (v2 builder + hand change + A_/W_/B_ naming) -> `tools/blockbench/gacha/clockwork_v3.bbmodel`; clock `tools/blender/gacha_clockwork_art1.py` -> `prop_blender.png` + `tools/blender/out/gacha_clockwork_art1.glb`. Previews `art1_{front,three,back}_{armour,nude}.png`, `art1_overview.png`. v1/v2 untouched.
- REPLACED: the segmented fingers + thumb on the reaching hand are gone; both hands are now plain blocky fists (reaching arm keeps its pose, fist is a heavy bronze block with a brass face plate).
- KEPT: the whole golem body (Blockbench cubes, 120 cubes), sash, boiler, cogs, core, pose, clock shield.
- ARMOUR / NUDE: cubes are now named `A_` (plates, pauldrons, boiler, exhausts, cogs, sash, helm dome/crown, pipes - hidden in the "nude" render, leaving the brass frame: legs, abdomen, core, neck, head, upper arms), `W_` (clock shield + hands + grip), `B_` (frame).
- Clock through Blender: the clock face was rebuilt as a real mesh: octagonal gold frame with brushed-gold material, 4 brass rim cogs with teeth, 12 raised hour blocks + minute ticks, tapered filigree hour/minute hands on a jewelled hub, domed glass cover with real reflection, back plate/grip/straps. It IS better (depth, glass, cogs that turn) and is the recommended hero version; the cube clock in the model is left as the in-game fallback.
- Armour question: decided to keep the plating as is (it reads as one machine); no extra plates added.

## Weapon: TIMEKEEPER'S BULWARK (clock shield)
1. **Stop the Hour** - raises the shield; the hands lock, nearby enemies' attacks are slowed for a moment.
2. **Chime Slam** - drives the rim into the ground; a ring of brass shockwaves with a bell toll that staggers.
3. **Overwind** - spins the minute hand; the shield stores damage then discharges as a spray of cog shrapnel.
VFX (description only): the hands tick in real time and glow amber when a skill charges; Stop the Hour - a pale-gold ring of clock numerals unfurls around him, ambient motion slows and the screen desaturates at the edges; Chime Slam - three bell-toll pulses (rings) with falling gears and steam jets from the exhaust stacks; Overwind - cogs spin up visibly on the rim with sparks, ending in a burst of brass shards and steam.
Honest limits: script-written .bbmodel (rule-15 fallback); golem body remains Blockbench cubes by design; the Blender clock is not yet baked into the model.


---
# Minecraft-style weapon (ART-1, final review set)
`weapon_mc.png` (Blender, cube-built, 16x16 pixel textures, emissive glow, NO glint shell) and `weapon_inhand.png` (same scale as the skin, 12 px per unit, to check size). Weapon: **Timekeeper's Bulwark (clock shield)**. scale: shield 15 px wide, held like a buckler on the golem arm. Abilities and AAA Souls-like VFX text: see the weapon section above (unchanged). Not baked to a mod item model yet; engravings (rule 6) and Better Combat file (rule 13) pending.
