# Skins: how Minecraft wraps them, and how to paint good ones

Pictures: `templates/uv_map.png` (map of every face), `images/hinata_layers.png`, `images/tensura_npcs.png`, `images/faces.png`, `images/before_after.png`, `images/colour_wheel.png`.

## 1. How a skin gets onto the player

A skin is one 64 x 64 PNG. Every body part is a box, and the PNG is the box unfolded. One pixel of the picture is one pixel on the body. There are two layers: the **base** and the **overlay**, a second, slightly larger box round each part.

| Part | Box w x h x d | Base at | Overlay at | Overlay is bigger by |
|---|---|---|---|---|
| Head / hat | 8 x 8 x 8 | 0,0 | 32,0 | 0.5 |
| Body / jacket | 8 x 12 x 4 | 16,16 | 16,32 | 0.25 |
| Right arm / sleeve | 4 x 12 x 4 | 40,16 | 40,32 | 0.25 |
| Left arm / sleeve | 4 x 12 x 4 | 32,48 | 48,48 | 0.25 |
| Right leg / trouser | 4 x 12 x 4 | 0,16 | 0,32 | 0.25 |
| Left leg / trouser | 4 x 12 x 4 | 16,48 | 0,48 | 0.25 |

For a box at (u,v) with size w,h,d: top is at (u+d, v), bottom at (u+d+w, v), then in the row at v+d from left to right: **right side, front, left side, back**. Right and left are the character's own.

- **Slim** arms are 3 wide. Use them for most women and for slender characters. The model must be told (`slim`), or the arms show a black stripe.
- The base layer must be completely filled. The overlay may have holes, but no half-transparent pixels.
- The body is drawn at 0.9375 of its size. Armour sits at +1.0 (boots, chest, helmet) and +0.5 (leggings), so it always covers the overlay.
- A cape is its own picture, 64 x 32, box 10 x 16 x 1.

## 2. How Tensura makes Shizu, Hinata and Folgen

There is no special model. `OtherworlderRenderer` uses the ordinary player model, one 64 x 64 picture, and real items as armour and weapon. They look good because of the painting:

- **Few colours.** 24 to 45, each material with 4 or 5 shades.
- **The overlay is used with thought.** About a third of the hat layer (fringe, side locks), a sixth of the jacket (collar, coat edge, belt). Most of it is empty, so what is there stands out.
- **Faces are tiny and clear.** No nose, usually no mouth.
- **Shadows turn cool, lights turn warm.** The steps are visible. Nothing is blurred.

Hinata's five hair shades: `2f272d 352d33 383036 453e43 544f53`. Skin: `e5c0b4 f1d8c5 fbebd7`. Coat: `bac4d3 cbd1db dcdee4 e9e7ea`.

## 3. Why the mod's NPCs look worse

Measured over all skins of both mods:

| | Tensura (10 NPCs) | Your mod (64 px skins) |
|---|---|---|
| Colours in one skin | about 34 | about 477 |
| Hat layer filled | 32% | 0% |
| Jacket filled | 16% | 95% |
| Trousers overlay filled | 27% | 97% |
| Neighbours with an invisible colour step | 0% | 38% |

In words: smooth gradients that turn to mud in the game; hair that is a helmet shell; clothes on the overlay everywhere, so nothing stands out; small realistic eyes; and parts with much finer or much coarser pixels than the skin next to them. 653 of the 658 skins checked fail `skin_check.py`. (The "NOW" side of `before_after.png` shows snapshot 6.23.2.)

**The one law: one pixel size on the whole character.** Skin, hair, armour, cape, weapon in the hand.

## 4. Paint one, step by step

1. **Choose** 3 to 5 materials (hair, skin, cloth, trim, metal). One main colour, one second colour, one small bright accent. Roughly 60 / 30 / 10.
2. **Ramps.** 5 shades for each. `ramp()` in `tools/skin_kit.py` does the colour shift.
3. **Base.** Skin, then cloth, then trousers and boots. The hair must also be on the base layer.
4. **Shade by rule:** light from above; the outer columns of each face darker; a dark row under the hair, the collar, the belt and the coat; folds are vertical runs of 3 to 5 pixels.
5. **Overlay** only for what really stands off: fringe, side locks, collar, coat edge, cuffs, belt, boot tops. One shade lighter or darker than what is under it.
6. **Face** from a template (section 5). Never by free hand.
7. **Asymmetry.** One thing that is only on one side: a lock, a strap, a pouch, a scar.
8. **Check:** `python tools/skin_check.py my.png`, then `python tools/skin_render.py my.png look.png`, and LOOK at the picture from all sides. Then in the game from 3, 10 and 25 blocks.

`examples/make_examples.py` shows Asta, Noelle and Charlotte completely in code. Start from the one that is closest.

Hair that is more than a box (Asta's spikes, Noelle's tails): paint the hat layer first, then add a few 3D wedges. Asta's hair **spreads out** like in the anime: 14 wedges all round the head, thick at the root, pointed at the tip. The owner approved Noelle and Charlotte, and asked for Asta to be spread out; this is the new version.

## 5. Faces and the colour wheel

**The shapes are fixed, the colours are free.** Every NPC uses one of six heads: `hinata`, `shizu`, `folgen`, `asta`, `noelle`, `charlotte`. They are new drawings in the style of those characters, in `tools/heads.py`.

How an eye is built (rows counted from the top of the 8 x 8 face): dark lash on the first row, dark iris under it, white and light iris under that; each eye 2 wide, at columns 1-2 and 5-6. The lash is a dark tone of the hair colour.

```
python tools/colour_wheel.py --style shizu --hair 210,60,75 --eyes 45,85,95 --out face.png
python tools/colour_wheel.py --style noelle --hair "#c03040" --eyes green --on npc.png --out npc_red.png
python tools/colour_wheel.py --chart --out wheel.png
```

A colour is `hue,saturation,brightness` (hue 0-360 round the wheel, the others 0-100), a `#hex`, or a name. The tool turns hair into 5 shades and eyes into 2, and keeps brightness where shading is still visible (20 to 92%). `--skin` takes pale, fair, tan or dark.

In the game: if players should choose colours, store hue, saturation and brightness on the server, and build the picture on the client with the same maths (`hair_ramp` and `eye_colours` are 2 lines each) into a `DynamicTexture`. Cache by colour, at most 64 pictures, and release the old ones.

## 6. Put it into the mod

- The player model kit reads `assets/anime_multiverse/playermodel/looks*.json`: `skin`, `slim`, `scale`, `extras` (3D parts with their own picture), `cape`, `hold_r`, `hold_l`, `glow`.
- New looks **leave `hair` out**. Hair is on the hat layer plus 3D extras.
- Extras need these root bones: `x_head` (0,24,0), `x_body` (0,24,0), `x_arm_r` (-5,22,0), `x_arm_l` (5,22,0), `x_leg_r` (-1.9,12,0), `x_leg_l` (1.9,12,0). `examples/pmx_*.geo.json` show it.
- **Important:** the overlay is only drawn up close (24 blocks, `PlayerLod.outerLayer`). Let at least the hat layer be drawn at the middle distance too, or the fringe pops in and out.
- Keep the old looks. A new look gets a new id or a setting.

## 7. Look at good skins

Only to learn from. No licence was given, so nothing may be copied into the mod: [305094](https://skinsmc.org/skin/305094), [167688](https://skinsmc.org/skin/167688), [791413](https://skinsmc.org/skin/791413), [788137](https://skinsmc.org/skin/788137), [927986](https://skinsmc.org/skin/927986), [310476](https://skinsmc.org/skin/310476), [547514](https://skinsmc.org/skin/547514).
Format: [Minecraft Wiki, Skin](https://minecraft.wiki/w/Skin), [skin anatomy](https://mcskintoroblox.pages.dev/guides/minecraft-skin-anatomy.html).
`refs/` holds skins from Tensura and TR Nightmare to study and measure. **Never put them into your jar.**
