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
