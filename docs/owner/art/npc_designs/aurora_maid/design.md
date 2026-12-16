# Aurora Maid (SSR healer) - 3D design

Source: card `aurora_maid.png`. Builder: `tools/blockbench/gacha_new/aurora_maid.py` -> `tools/blockbench/gacha/aurora_maid.bbmodel` + `aurora_maid_sheet.png` (256 sheet, 86 cubes).

Parts (rebuilt, 266 cubes, 256 sheet): the upper body is lifted 6 px so the figure is taller and long-legged under a wide bell skirt (hem half-width 11.8 vs 4 for the torso); skirt, legs, shoes are in absolute heights.
- Face: 1-2 px soft coral smile, dark lash row over a bright two-tone iris with a catch-light, soft periwinkle brows, blush; head hair gets pink blended into the lower sides/back.
- Hair: blue crown cap and short back curtain (leaves the waist free), six long strands streaming out of both sides, blue at the root fading to pink at the ends, pink-tipped side locks.
- Headdress: bright ruffled white bonnet band, five-petal lily with gold core and leaves, teal ribbon bow with two tails on the card's side.
- Chest: teal neck bow, gold chest chain with gem, three-lily cluster with leaves, frilled lace apron bib with gold vine band.
- Skirt: four teal tiers with a thin gold vine band and gold edge, scalloped white lace petticoat hem, teal side flares with petticoat, tall white apron in four steps with gold filigree and lace frills, teal apron bow.
- Back: large bright-teal waist bow with a white apron-sash bow under it and two long teal tails, plus a tilted teal train with gold hem.
- Arms: both player arms are posed (cube rotation). Lantern arm (viewer's left, as on the card) is held forward; the hand cube plus two finger cubes and a thumb close around a gold grip bar whose arch holds the gold hex-bar lantern (glass core, dithered glow halo). Tray arm is raised high; the silver tray (gold rim) sits on a palm cube, with the aqua potion, cork and a dithered aqua halo.
- Legs: white tights, black shoes with teal ankle straps and two-loop bows show under the petticoat hem.
- Aurora: five continuous curved ribbon chains (thin flat segments along a Catmull-Rom curve, tapering ends, teal to pink to violet), each anchored on a prop: wrapped around the potion, falling off the tray, spiralling down the lantern, flowing off the hair, and a swirl around the hem; ten gold and aqua sparkle crosses.

Palette: teal (34,112,110) / dark teal / light teal, white and lace, gold trim, hair blue (146,172,238) to pink (244,150,212).

Blender: `tools/blender/gacha_aurora_maid_prop.py` now READS the .bbmodel and the sheet and rebuilds the lantern, raised tray, potion and ribbon chains as meshes with the model's own box-UV layout and the baked sheet texture (155 cubes, emissive halo/potion/glass/ribbons/sparkles), exports `tools/blender/out/aurora_maid_props.glb` and `prop_blender.png`. It is therefore the same shape as the in-game cubes, not a separate approximation. Made in Blender (bpy 5.3.1, Cycles); the figure itself is Blockbench-format.

Renders: made with `gacha_shot.js aurora_maid out.png 22 100` (target y 22, distance 100) because the taller figure with the raised tray does not fit the default framing (ty 16, dist 70); the model is unchanged by this.

Honest limits: the .bbmodel is written by a script (rule-15 fallback), not hand-modelled in the Blockbench app; previews are real Blockbench renders. Blockbench shades faces, so whites read light grey and there is no true emissive: glow is bright colour plus dithered halo cubes. The hand is a cube cluster, not fingers. Not wired into the game.

---
# ART-1 pass (v3) - owner feedback: one of the good ones; lamp and potion bottle in Blender; faces must be Minecraft-player faces
Files: `tools/blockbench/gacha_new/aurora_maid_v3.py` (runs the unchanged v2 builder, then repaints the face) -> `tools/blockbench/gacha/aurora_maid_v3.bbmodel`; props `tools/blender/gacha_aurora_maid_art1.py` -> `prop_blender.png` + `tools/blender/out/gacha_aurora_maid_art1.glb`. Previews `art1_{front,three,back}_{armour,nude}.png`, `art1_overview.png`. v1/v2 untouched.
- KEPT: the whole dress, hair, bows, aurora ribbons and the signature pose (lantern forward, tray raised) - owner liked them.
- REPLACED: the face. Now a plain Minecraft-player face (Steve/Alex style): white + violet pupil eyes (2 px), one soft lash row, 2-px nose shade, 2-px mouth, blush; fringe + blue side hair framing it.
- NEW (Blender): the Aurora Lamp (hex brass lantern, glass panes, candle flame, aurora rings, ring handle) and the potion bottle (round flask, glass + aurora liquid, brass collar, cork, label) on the silver tray; real Cycles glass. The cube lantern/potion in the model stay as the in-game version.
- Armour/nude: the nude render hides the dress and accessories (regex in the hand-over: `^(jacket|right_sleeve|...|aur_skirt)`), leaving the player cubes in the skin as painted (teal underlayer).

## Weapon: AURORA LAMP & TONIC TRAY
1. **Lantern Ward** - lifts the lamp; a dome of aurora light forms, healing allies inside and dispelling weak curses.
2. **Tonic Toss** - throws the potion; it bursts in a drifting aurora cloud that heals over time (or cleanses) in an area.
3. **Ribbon Serenade** - sends aurora ribbons flowing to the three most hurt allies, a heal-over-time link that follows them.
VFX (description only): idle - ribbons of teal-to-pink light breathe around the lamp, candle flame sways, tiny sparkle crosses rise from the tray; Lantern Ward - the flame blooms white-gold, a translucent dome ripples like northern lights with slow vertical curtains and a chiming bell; Tonic Toss - the flask spins with a glass-bright flare, shatters into a rolling cloud of colour that settles into a glowing ring on the ground; Serenade - ribbons loop through the air with gold motes and leave a soft halo on each healed ally.
Honest limits: script-written .bbmodel (rule-15 fallback); the cube lantern/potion in the model were NOT re-made; face is the only changed model part.


---
# Minecraft-style weapon (ART-1, final review set)
`weapon_mc.png` (Blender, cube-built, 16x16 pixel textures, emissive glow, NO glint shell) and `weapon_inhand.png` (same scale as the skin, 12 px per unit, to check size). Weapon: **Aurora Lamp & Tonic Tray**. scale: tray 15 px wide, lamp/potion ~19 px. Abilities and AAA Souls-like VFX text: see the weapon section above (unchanged). Not baked to a mod item model yet; engravings (rule 6) and Better Combat file (rule 13) pending.
