# Character kit: how the characters are made, step by step

Everything needed to make Minecraft-style characters like the ones in the mod: the avatar creator (races, hair, outfits, armours, wings), the big Gacha characters, the Tower mages, Miren, Asta, Noelle and Charlotte. No skills and no ability effects are in here.

## Two zips

The kit comes in two parts, because some chats take no file over 30 MB. Unzip both into the **same folder**: they join into one `character_kit` folder.
- **Part 1** works on its own: this guide, all 114 finished 3D characters, the character creator, and the scripts for races, hair, outfits, armours and wings.
- **Part 2** adds only `docs/owner/art/follower_rework/`: how the sixteen big Gacha characters were made. Only step 10 and `make_character.py --all` need it.

## What is in the kit

| Folder | What |
|---|---|
| `characters_3d/` | **Ready to film.** Every character as a `.glb` file (3D, with joints and moving clips), most also as a skin (`_skin.png`) and a picture |
| `pictures/` | Overview sheets of all of them |
| `tools/character_kit/make_character.py` | **The character creator.** One command makes a new character |
| `docs/previews/avatar_looks/bodies/` | Races and Tower mages: the scripts that paint them, and the results |
| `docs/previews/avatar_looks/styles/` | Hair, outfits, armours, wings, swaying hair: scripts and results |
| `npc_skin_guide/` | The painting tools (`tools/`), three finished examples, blank templates, `01_SKINS.md`, `02_ARMOUR.md` |
| `docs/owner/art/follower_rework/<name>/` | The sixteen big Gacha characters: `DESIGN.md` (the plan), the scripts, the model files, pictures |
| `docs/owner/summoner_pack/creature_designer/` | The tool that made Miren, and her design file |
| `tools/npc_skin_kit/` | More worked examples (Jean du Vix, Elder Spearer, Legendary Skeleton) |
| `tools/blender/` | The Blender scripts of their weapons |
| `docs/LOOK_CHECKLIST.md` | Why the good ones look good, and the checklist for a new one |

Some of the older notes speak about "the mod", "the owner" or tests in the game. You can skip those lines.

## The first message to your other Claude

Give it both zips and copy this:

```
Unzip character_kit_part1.zip and character_kit_part2.zip into the same folder. Read 00_START_HERE.md completely, then docs/LOOK_CHECKLIST.md, npc_skin_guide/01_SKINS.md and 02_ARMOUR.md. Look at the pictures in pictures/.
Run: pip install "pillow>=10.1" numpy, then python3 tools/character_kit/make_character.py --list
These characters are for my video series. Use the .glb files in characters_3d/ and make new ones with make_character.py.
Every character must stay in this style and at this quality. Show me a picture of each new character before you use it.
My first scene: <write your scene here>
```

## Quick start: make a character with one command

Needs Python 3.9 or newer and `pip install "pillow>=10.1" numpy`.

```
python3 tools/character_kit/make_character.py --list
python3 tools/character_kit/make_character.py --name Aria --race elf --hair "Hime cut" --hair-colour "#3a2f58" --eyes "#2c5fa8" --outfit Paladin
python3 tools/character_kit/make_character.py --name Vex --race daemon --hair Undercut --outfit "Hex sorcerer" --main "#2b2233" --wings daemon
```

You can pick from 15 races, 22 hairstyles, 30 outfits, 18 armours and 2 kinds of wings. `--main --second --trim --trousers --boots` change the colours of an outfit, `--no-hat` leaves the hat off. You get three files in `my_characters/`: the `.glb`, the skin and a picture.

## Use them in a video

- **Blender:** File, Import, glTF 2.0 (`.glb`). Set the picture sampling of the textures to *Closest* if the pixels look blurred.
- **Three.js / Remotion / a web page:** `GLTFLoader`. Unity and Unreal can also import `.glb`.
- **Minecraft itself:** the `_skin.png` files are normal 64 x 64 skins. They show the painted part only. Hats, capes and long hair are 3D pieces and need the `.glb` or a mod.
- **Joints:** `body`, `head`, `arm_r`, `arm_l`, `leg_r`, `leg_l`, and for moving pieces `hair_0_0`, `outfit_cape_0` and so on. Turn a joint to pose the character. Arms and legs are one piece, as in Minecraft. Only Miren has elbows and knees.
- **Clips:** `Idle` (12 seconds, loops), `Walk` (1 second, loops), `Fly` (one wing beat, only with wings). Miren has `Idle` only; pose her joints for the rest.
- **Wings** are one mesh with shape keys: `folded`, and `beat_0` to `beat_11`. All at 0 means the wings are open.
- 1 block is 1 metre. A character is 2 metres tall and looks along +z.

## How a character is made, step by step

**The one law: one skin pixel = one model unit = one texture pixel.** Hair, armour, cape and props all have the same pixel size as the skin. No blur, no noise, no scaling up. This is what makes them look like one piece.

### Step 1: Decide the look in words
Write one line for each: who they are, the outline (what do you recognise as a black shape?), 3 to 5 materials, one main colour, a second colour and one small bright accent (about 60 / 30 / 10), and one thing of their own (floating cards, a big key, antlers). One detail is on one side only. Example of such a plan: `docs/owner/art/follower_rework/dawnbreaker/DESIGN.md`.

### Step 2: Colours
Every material gets 5 shades. `ramp("#7a1f33")` in `npc_skin_guide/tools/skin_kit.py` makes them: dark shades turn cooler, light shades turn warmer. Never make shades by only adding black or white.

### Step 3: Paint the skin
A skin is a 64 x 64 picture with two layers: the base, and an overlay that sits a little outside. You write rows of letters, one letter for one pixel, one letter for each material; the tool adds the light and the folds.

```python
s = Skin({"s": skin, "h": ramp("#6a4630"), "m": ramp("#3f6a8a")})      # s skin, h hair, m cloth
s.strip("body", ["mmmm|mmmssmmm|mmmm|mmmmmmmm"] * 12)                  # right side | front | left side | back
```

Light comes from above. The outer pixels of each side are darker, and there is a dark row under hair, collar and belt. Use the overlay only for what really stands off: fringe, collar, belt, cuffs, boot tops. The finished examples are in `npc_skin_guide/examples/make_examples.py`, the map is `npc_skin_guide/templates/uv_map.png`.

### Step 4: The face
Never draw a face by hand. `npc_skin_guide/tools/heads.py` has six fixed heads (`asta`, `noelle`, `charlotte`, `hinata`, `shizu`, `folgen`). The shapes stay, only the colours change. Each eye is 2 pixels wide: a dark lash on top, then the dark iris, then white and the light iris. No nose, and usually no mouth.

### Step 5: Race
`docs/previews/avatar_looks/bodies/make_bodies.py`, `make_bodies2.py` and `make_bodies3.py`. A race is a skin colour, a face and a few small cubes on the head: elf ears are 3 cubes that go outwards in steps, daemon horns 4 cubes, a dwarf beard 3 blocks that get narrower. For a new race, copy one line of the `LOOKS` table.

### Step 6: Hair
1. Paint the hair flat on the head first, on both layers. New head drawings: `HEADS["fluffy"] = ...` in `styles/make_hair2.py`.
2. Then add strands as cubes with `lock(...)`. Use several sizes, and at least 3 different angles for fringe, side locks and back. Never one big shell.
3. Curls, locs and braids are many small cubes in a chain (`styles/make_hair3.py`).
4. No cube may cover an eye.
5. **Movement** (`styles/make_hair_sway.py`): cut a long strand into pieces, hinge each piece where the one above ends, and let each lower piece move a moment later. The top piece turns the most.

### Step 7: Outfit
`styles/make_styles.py` (kimono, knight, coat, robe ...), `make_classes.py` to `make_classes4.py`, `make_sorcerers.py`. Every outfit is one function that does three things:
1. paints the cloth on the base layer (`torso`, `arms`, `legs`),
2. paints what stands off on the overlay,
3. adds cubes: shoulders, skirt, cape, hat, and things that float round the body.

A skirt is in two halves, one on each leg, so it opens when the character walks. A cape is a cloth 1 thick with the pattern on both sides.

### Step 8: Armour
`styles/make_armours.py` and `make_armours2.py`, and the rules in `npc_skin_guide/02_ARMOUR.md`. The short version: two shells of nearly the same size, the outer one with holes, which gives depth. Big shoulders, narrow waist, something that hangs. Turned plates (hips 20 to 25 degrees, shoulders 5 to 15). A light line on the upper edge of metal, a dark one under it. 30 to 60 cubes for a set. Leave a gap of 0.1 between shells or the picture flickers.

### Step 9: Wings
- **Daemon** (`styles/make_wings.py`): arm, forearm, thumb claw and four fingers, with skin stretched between them.
- **Harpy** (`styles/make_harpy_wings.py`): the same arm, with three rows of feathers: long ones on the hand, middle ones on the forearm, short ones near the body, and small covering feathers over the roots.
- Every pose is only five numbers: raise, sweep, elbow, wrist, spread. `FOLD`, `OPEN`, `GLIDE` and `UP` are ready.
- One beat (`flap`): 40 % of the time a hard pull down, 60 % a slower lift with the elbow first and the fingers half closed. Wrist and fingers follow later than the shoulder. That delay makes it look alive.

### Step 10: A big character (Gacha quality)
Same steps, with more depth: skin, overlay and 45 to 80 cubes, a glow picture for what gives light (less than about 5 % of the surface), at least two groups that move while standing still, and a weapon in the same colours. Look at `build_look.py` or `make_look.py` in the folder of a character. The weapons were made in Blender (`tools/blender/`).

Miren was made with another tool: `docs/owner/summoner_pack/creature_designer/creature_designer.py` with `designs/miren.json`. It has 70 cubes in 36 joints; hair and cape are chains of joints.

### Step 11: Check it
```
python3 npc_skin_guide/tools/skin_check.py my_skin.png
python3 npc_skin_guide/tools/skin_check.py my_skin.png --geo my_armour.geo.json my_armour.png
python3 npc_skin_guide/tools/skin_render.py my_skin.png look.png
```
Fix every FAIL. Then **look** at the picture from the front, side and back, and compare it with `pictures/`. Good ones have 25 to 60 colours. Swing arms and legs to 45 degrees and see that nothing cuts through.

### Step 12: Make it a 3D file
`make_character.py` does it for everything in the lists. A new outfit or hairstyle that you add to the tables (`OUTFITS`, `HAIRS`, `GROUP...`) shows up in `--list` by itself. For a skin and a model file made another way, use `painted(name, skin, geo, out)` in that script.

## Good to know

- The avatar parts, the armours and the Gacha characters are original designs. **Asta, Noelle and Charlotte belong to Black Clover**, and the six heads are drawn in the manner of anime characters. For a series that earns money, build your main cast from the original ones.
- The skins, hair, outfits, armours and wings were drawn by scripts, not in Blockbench. The `.geo.json` files open in Blockbench if you want to change them by hand.
- The `.glb` files were opened and looked at in a web 3D engine (three.js). They were not tried in Blender, Unity or Unreal.
