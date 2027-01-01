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
