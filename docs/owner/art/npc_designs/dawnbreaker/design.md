# Dawnbreaker Knight (UR warrior) - 3D design

Source card: `textures/gui/gacha/dawnbreaker_knight.png`. Preview: `front.png`, `three.png`, `back.png`, `compare.png` (card left, 3/4 render right), `prop_blender.png`.

## Parts (217 cubes, main 256x256 sheet + emissive 256x256 glow sheet, skin top-left 64x64)
- Dark-skinned face (base skin from `gacha_art.skin`, pale tones remapped to brown). Face is open: a gold-banded white bucket helm sits above the brow, dark curl cubes frame the face and fall below the helm, with a back hair bundle; three feather fins sweep back on each side of the helm.
- Pose: the sword arm (+x) is raised at arm's length beside the head and the sword leans outward, clear of the face; the open reaching hand (-x) is stretched out and forward with a palm, four fingers and a thumb; legs stride (right forward, left back).
- Plate: warm-shaded white (shadows go peach, not grey) with clean gold: gorget, cuirass with a large painted sunburst, chest plate, belt and buckle, sun tabard with side tails, layered 3-lame pauldrons with gems, vambraces, elbow cops, gold gauntlets, cuisses, greaves, knee cops, shin plates, sabatons with pointed toes.
- Wings: three layered tiers of white feather cubes per side (8 + 7 + 6 = 21 feathers per side), spreading behind the shoulders, gold-tipped.
- Cape: shoulder panel with cream lining plus nine fanned strips flowing out behind and to the open-hand side, orange / light orange / cream with gold hems, plus three trailing cream ribbons.
- Dawnlight greatsword (long, leaning outward): grip with gold wraps, sun pommel, winged crossguard with a sun disc, ricasso, white blade with a gold edge, tapered tip.
- Glow layer (second texture, emissive render mode): soft radiant halo disc with a gold rim and 16 sun rays behind the head, 10 long sun-ray backdrop beams, blade glow, blade core, two lightning streaks up the blade, chest and helm-gem glows.
- Palette: white (255,252,246), gold (240,190,70), orange (252,122,46), cream (255,246,222), hair (34,24,22).

## How it is built
- Blockbench-format cubes: `tools/blockbench/gacha_new/dawnbreaker.py` -> `tools/blockbench/gacha/dawnbreaker.bbmodel` + `dawnbreaker_sheet.png` + `dawnbreaker_glow.png`. The .bbmodel is written by the script (rule-15 fallback), not hand-modelled in the Blockbench app. Rendered in the real Blockbench web app (headless Chromium) with `gacha_shot.js dawnbreaker out.png 28 130` (the model is now larger, so the camera is pulled back).
- Blender: `tools/blender/gacha_dawnbreaker_prop.py` (bpy, exports `tools/blender/out/dawnbreaker_prop.glb`, renders `prop_blender.png`): thicker grip and pommel, a layered fanned wing, a solid sun disc with rays, fixed lighting (the black undersides are gone). Still a reference render, no UV bake; the in-model sword, halo and wings are cubes.

## Honest limits
- Static pose, script-written .bbmodel (not hand-modelled in the app), not seen in game.
- The halo fill and glow rely on Blockbench's emissive alpha; in the back view the halo reads as a bright disc that hides some of the wings and cape.
- Cape strips are straight cubes, so the cloth is faceted rather than smoothly flowing; the legs are still 12 high (the player skeleton), so the heroic height comes from the sabatons, cuisses and the wings and sword instead.
