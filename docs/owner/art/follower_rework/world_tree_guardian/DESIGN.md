# World-Tree Guardian (`world_tree_guardian`, SUR, tank): look, shield, signature effect

**Preview only, nothing here is in the mod.** Every picture is an offline render, never a picture from the game.

| File | Shows |
|---|---|
| `look_before_after.png` | today's shared skin above, the proposal below, same scale, shield in hand |
| `look_details.png` | face, shoulder forest, crown, back, both hands, clasp and feet, arms and legs at 45 degrees |
| `motion.png` | the idle movement at three moments |
| `weapon.png` | the Year-Ring Shield from three sides and in the hand |
| `fx_the_tree_still_stands.png`, `.gif` | the signature move |
| `KIT.md` | the skill plan |

## From the card
Crown of forked boughs with leaves, wooden face with frown and lit green eyes in dark sockets, moustache and long beard with a gold ring, crystal seed on the brow, moss with two trees, crystals and two waterfalls on the right shoulder, the big open root hand, white and green cloth with gold sprigs, leaf-gold clasp with a crystal, hanging leaf chain, root legs, and the shield: gold year rings, one blue river, bark and moss round it.

**A tree, not a person in armour:** no plates and no boots. Six roots grip the ground, the bark hair makes the back one trunk, every bough end shows its rings, and the bark grain runs along each root.
**Changed from the card:** beard shorter so the clasp stays visible; the shield is oval, not as high as the body; a small sapling grows on it.

**Colours:** bark and light wood about 60 %, leaf and moss green with the green and white cloth about 30 %, gold and crystal blue about 10 %. On the body only the blue water and crystals and the green eyes glow.

## Numbers

| | Value | Limit |
|---|---|---|
| Cubes on the skin | 80 (parts 45, clothes and limbs 35) | 80 |
| Shield | 1732 quads | 2000 |
| Signature effect | 298 quads at its peak, 24 cameras, every half tick (the sheet prints 283, from its 4 cameras) | 300 |
| `skin_check.py`, skin and both pieces | 0 FAIL | 0 FAIL |
| Glow | 1.5 % of the texels | 5 % |

## Moving groups (a sine each; the loop is 6 seconds)

| Group | Turn | Beats a loop |
|---|---|---|
| crown leaves | 3 degrees sideways | 1 |
| big tree / small tree on the shoulder | 2 / 3 degrees sideways | 2 / 2, out of step |
| beard, moustache | 2 degrees forward, 1.5 sideways | 1 |
| bark hair | 1.5 degrees | 1, late |
| skirt cloths | 3 degrees forward | 1, late |
| gold leaf chain | 5 degrees sideways | 2 |
| waterfalls | slide 1 pixel down and up | 2 |

The beard, hair and crown hang on the head; the skirt cloths hang on the legs; the forest hangs on the body, so its trees stay upright when the arm lifts.

## The signature: The Tree Still Stands (4 seconds)
Raise the shield and drive it down (ticks 0 to 7). Year rings open outward one after another, the last is a bark rim at 12 blocks, which is the real edge of the area. The shield's river runs through the gap in all rings. Six roots braid into a trunk behind the Guardian, open as boughs, and eleven leaf clumps close the roof (ticks 11 to 38). The roof is about 7 blocks wide to each side; the rings, not the leaves, show the full 12 blocks. At tick 62 the rings slide apart, the trunk breaks into its pieces and the crown falls in clumps.
All solids; two soft halos only.

## Made with
- **Shield: made in Blender by script** (the `bpy` module 5.3.1, no hand modelling in the window). `source/build_shield.py`, `model/year_ring_shield.blend`. Its pixels are painted by the weapon lane's kit, by script.
- **Skin, hair, crown, forest, clothes, limbs: script-made (fallback)** with `npc_skin_guide/tools/skin_kit.py`, fixed head `folgen`. Not Blockbench, not Blender.
- **Effect:** Python for the shared preview tool, only shapes of `OrderMesh` plus the tool's `gem`, `face` and unlit switch. It must be rewritten in Java.

Rebuild: `python3 -B source/build_look.py`, `<python with bpy> source/build_shield.py`, then `python3 -B source/sheet.py pair | details | weapon | motion | fx <name> | gif <name>`; `check` measures the shield, `budget <name>` counts the effect.

## Honest weak points
1. **Shield contact** (measured, in pixels, arms 10 degrees out, swings to 45): against the vest 0.95, the sapling against bough or bark hair 1.0 when the arm swings back, the arm's own root plates 1.4. In the resting pose 1.0 against the vest and 0.1 against the head. The root hand and the cloths were judged by eye only.
2. **The resting pose is part of the look:** the shield arm is turned 30 degrees round itself, so the year rings face forward, and the root hand 30 degrees outward. The game's plain player pose has no such turn; without a small idle pose the shield is seen edge on from the front, as in the 45 degree pictures.
3. **A crowded outline from the right:** big tree, small tree and crown leaves come close to each other.
4. **The crown is 38 pixels wide (2.4 blocks)** and reaches 13 pixels over the head. In low rooms and doorways it goes through the blocks.
5. **The trunk of the effect stands 3 blocks behind the Guardian,** so a wall there will cut through it. Rings lie flat and do not follow slopes.
6. **Port:** `GachaBodyPartsFilesTest` allows 24 parts today, this has 45. Glow and movement need the Java work named in `STANDARD.md` section 8. The eyes glow through the mask of the parts. Waterfalls, moss, cloth hems and hair tips use see-through pixels, so the parts must be drawn cut out and from both sides.
7. **Nothing was tested in the game.**

## Second round (art direction)
Changed after comparing with the card and Miren: lit eyes in dark sockets (they were pale); shield turned to the front and its heart made gold (it was a blank white spot); moss as a mound that hangs over the edge; waterfalls that bend over the moss (they were bars in the air); bark hair in three fanned, pointed locks with moss (it was one flat board); skirt hems that run to a point, without the gold side bars; fingers spread; leaf clumps of the effect turned against each other.
