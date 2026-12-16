# Making the models: Blender, Blockbench, or both

Status: a guide. No model has been made yet. The tool facts come from the 5.49.1 source (`tools/blender/`, `docs/heroweapon/blender_pipeline.md`, `CLAUDE.md` rules 14 and 15). Check them against the current source first.

## 1. Which tool for what

| Model | Tool | Why |
|---|---|---|
| The Lich (skull, crown, hair, robe, hands, chains) | **Blender** | Smooth skull, hair and torn cloth. The mod already has a boss pipeline for this |
| Last Grudge skull (crowned skull alone) | **Blender**, second file | Reuses the head; only in phase 4 |
| Grudge scythe, crown as items | **Blender** | Same as the mod's other hero weapons |
| Skeleton knight and horse | **Blender** | Boss quality |
| Spear woman, Ogre Zombie | **Blender** | Boss quality |
| Summoned undead (3 kinds), hounds, bone birds | **Blockbench** (GeckoLib) | Simple boxes, many on screen, real keyframe animation |
| Elites of floors 3 to 7 | **Blockbench** | Cheap to make, easy to animate |
| Furnace, skull lantern, chains, cannon, traps, circuit block, lump block | **Blockbench** | Minecraft blocks and props |
| Circles, shockwaves, fire, sludge | **Neither** | Use the mod's effect layers. They cost no entity |

Never make one creature in both tools. Two exporters means two scales and two pivots.

## 2. Traps that will cost you hours

| Trap | Rule |
|---|---|
| Blender boss files face **+z**; Blockbench/GeckoLib files face **-z** | Check the facing in a front render before going on |
| 16 units = 1 block in both, y is up, feet at y 0 | the Lich is 3.2 blocks = about 51 units |
| Blender itself is z-up | The mod's `bl_lib`/`bl_entity` scripts use y-up coordinates directly. Follow `boss_kakashi.py`; do not rotate by hand |
| At most 2800 quads per boss file, counting the glow copies (the game refuses over 3000) | Plan the budget below before modelling |
| Body parts turn as stiff pieces; nothing bends | Hide every joint under cloth or bone overlap of at least 1 unit |
| Animation of Blender bosses is **code** (`MeshPose`), not keyframes | Blender poses are only for checking |
| `MeshPose` knows 11 part names | New parts (robe, jaw, hair, chains) need new roles **added at the end**. Existing numbers must not change |
| Child parts must come after their parent in the file | List the torso first |
| GeckoLib animation names must match the code exactly | Keep one name list |

## 3. The Lich in Blender

Put the script at `tools/blender/boss_lich.py`, started from `boss_kakashi.py`. The full look is in `1_LICH_BOSS.md`, part 2.

### Parts and pivots (first suggestion, in units)

| Part | Parent | Pivot | Contains |
|---|---|---|---|
| `torso` | none | 0, 22, 0 | chest, collar, short cape with the diamond marks |
| `head` | torso | 0, 37, 0 | skull, hood, crown |
| `jaw` | head | 0, 39, 1 | lower jaw |
| `hair_l`, `hair_r` | head | ±3.5, 40, 1 | one thick bunch of hair each |
| `arm_l`, `arm_r` | torso | ±8, 34, 0 | upper arm, wide torn sleeve |
| `forearm_l`, `forearm_r` | arm | ±9, 26, 0 | bone arm, wrist spike, big clawed hand |
| `robe_f`, `robe_b` | torso | 0, 21, ±3 | front and back robe panels |
| `robe_l`, `robe_r` | torso | ±5, 21, 0 | side robe panels |
| `chain` | torso | 0, 33, 4 | the two chains crossing in front |

There are no leg parts. He floats. The long loose chains between wrist and body cannot bend, so model only the crossed front part and draw the swinging ends as an effect.

### Budget

| Piece | Quads |
|---|---|
| Skull and jaw | 420 |
| Crown and hood | 330 |
| Hair | 260 |
| Chest and cape | 260 |
| Arms, spikes, hands | 520 |
| Robe panels and sleeves with torn edges | 480 |
| Chain (flat links, 4 quads each, 60 links) | 240 |
| Glow copies (eyes, chain, sleeve edges) | 200 |
| **Total** | **2710** |

### Steps. Stop and look after each one
1. **Blockout.** Plain shapes only, right height and pivots. Render front, side, back.
2. **Outline test.** Fill the render black. He must read as: spiked crown, two hair points, huge hands, wide ragged triangle robe.
3. **Skull.** Angry brow ridges, black cheek gaps, long clenched teeth. Compare to `refs/char_5f.webp` and `refs/ep4_1.webp`.
4. **Crown and hood.** The crown sits over the hood. About 8 thin spikes, the front one tallest, a point down the forehead.
5. **Hair.** Thick, leaf-shaped bunches with sharp ends, not single strands.
6. **Robe.** Cut the torn strips into the mesh in long uneven points (`refs/char_5c.webp`), not only in the texture. Panels overlap.
7. **Hands.** Four fingers and a thumb, long claws, about one and a half times too big for the body. Blue-grey spike through each wrist.
8. **Materials.** Cloth rough 0.95, bone 0.7, crown dull metal 0.5. Glow only in the eyes, the chains and the sleeve edges.
9. **Bake** with `finish_entity` (skin 1024, bake 2048, far copy 0.3). Bake a second glow skin for the red chains of phase 3, on the same mesh.
10. **Pose test.** Render the poses in section 5 and look for holes at shoulders, elbows and waist.
11. **Small test.** Shrink a render to 64 px high. Crown, hair and red eyes must still be clear.

### Running Blender
The owner's PC has Blender 5.2.3 at `D:\blender.exe`. Two ways:

- **Without a window** (preferred, repeatable). Use the Python module way from `docs/heroweapon/blender_pipeline.md`. The same script also starts from the app:

```powershell
& "D:\blender.exe" --background --python tools/blender/boss_lich.py -- --trial out_lich
```

  Checked: this Blender's own Python has numpy but **not Pillow**, and the bake step needs Pillow. So this command is not enough on its own. Use the module way (a 430 MB download), or add Pillow to Blender. Ask the owner before either.
- **With the Blender connection** (the `Blender` tools, if this session has them and Blender is open). Good for looking and small tests. Whatever works there must be written back into the script, or it is lost.

Use `--trial` until the owner approves the look. Only then write into the mod's assets.

## 4. Blockbench models

Blockbench was not found on the owner's PC in a quick look. Order of choices:
1. The app, if installed.
2. [web.blockbench.net](https://web.blockbench.net) in a browser.
3. A script that writes the `.bbmodel` file. This is allowed only as a fallback, and the hand-over must say so (repo rule 15).

Ask the owner before installing anything.

Steps:
1. New **GeckoLib Animated Model** (entity) or **Java Block/Item** (props). Entity texture 128x128; props 32x32 or 64x64.
2. Bone tree with clear names: `root > body > head, arm_l, arm_r, leg_l, leg_r`, and a `weapon` bone in the hand.
3. Pivot every bone at its joint **before** adding boxes.
4. Keep each soldier under 60 boxes.
5. Paint with 4 shades per material, light from the top left. Put glowing pixels in a second `_glowmask` texture.
6. Animate: `idle`, `walk`, `attack`, `rise` (kneeling out of the rune circle), `rampage`, `crumble`.
7. Save the source in `tools/blockbench/<name>.bbmodel`, then export geo, animation and texture.

| Model | Look |
|---|---|
| Skeleton soldier | Pale bones, rounded blue-grey shoulder plates, horned or crested helmet, sword |
| Shield skeleton | The same, tall coffin-shaped shield |
| Zombie brute | Blue-grey skin, torn trousers, slumped, big arms |
| Skull lantern | Skull on a chain, warm white light |
| Grudge furnace | 5 x 7 x 5 blocks, black drum, pressed faces, 3 core doors that open |
| Chain | One link, 3 blocks long, repeats |
| Circuit block | 16 px dark stone, one 1 px red line; straight, corner, T and end shapes |

These three follow the summoning still `refs/ep4_5.webp`. Make your own versions, not copies.

## 5. Animations

Values for `MeshPose`: degrees about the part's own pivot. Negative x swings an arm forward. The hit always lands at 80% of the clip.

| Clip | Key poses | Feel |
|---|---|---|
| `idle` | Bob 1.5 units over 3 s; robe, hair and chain lag by 10 degrees; jaw opens 4 | Weightless, bored |
| `cross` | Both arms crossed in front of the chest, fingers spread (`refs/ep4_1.webp`) | His entrance pose |
| `glide` | Torso 18 forward, robe panels 35 back, arms trail | Slow and sure |
| `laugh` | Head back 20, jaw opens 30 three times, shoulders shake | Mocking |
| `fist` | Wind-up: torso -15, arm_r +60. Hit: torso 30, arm_r -95 | Slow, then instant |
| `chain_lash` | Both arms out 80, then across the body | Wide |
| `cast` | arm_r -100, palm up, fingers open | One hand only. He is not trying |
| `summon` | Both arms up and out 130, then palms down | A king giving an order |
| `terror` | Head forward 15, arms out to the sides 70, jaw 30 | Eyes fill the screen |
| `curse_word` | One finger points, jaw moves once | Very still |
| `scythe` | Torso turns 45, arms sweep 160, chain whips | Heavy |
| `inhale` | Torso back 12, jaw 35, robe pulled forward 20 | Warns about the Grudge Pool |
| `lock_break` | Hands to the chest, torso 25 to one side, sinks 4 | Shock. Tells players "now" |
| `berserk` | Curls forward 40, then arms burst outward, hair up 60 | Phase 3. 50 ticks, cannot be hurt |
| `sphere` | Both arms -170 and held, shaking | Huge effort |
| `steal` | Chest pulled forward 20, arms back 30, word leaves the chest | He looks robbed |
| `fall_apart` | Arms drop, robe sinks flat, the skull stays in the air | Quiet, 60 ticks |

## 6. Effects

Made with the mod's existing effect layers. Colours are in `1_LICH_BOSS.md`.

| Effect | Recipe |
|---|---|
| Grudge fire | 3 layers: white-pink core, violet body, dark edge that **darkens** the background. Tongues curl inward at the tips |
| Bone Fist hit | Ring with white front edge and violet fringe, 6 ticks. Slabs of floor jump half a block (display only) |
| Scythe | Magenta flame blade on a chain, dark edge, trail 5 ticks |
| Summon circles | Flat white rune circles with a soft pillar of light, in rows (`refs/ep4_5.webp`) |
| Grudge wisp | Small violet flame with two black eyes and a thin tail pointing at him |
| Circuit pulse | Brightness moves along the red wall lines toward the centre |
| Skill steal | Black shadow hand, violet word pulled out, 8 sparks into the blade, a cyan flash on the blade |
| Untouchable | Attack passes through; a violet outline slides half a block sideways and back, with thin cracks in the air |
| Lock breaks | Grey chain ring around him shatters, red wall lines go dark for 10 ticks |
| Red chains | The grey chains heat from the wrists outward to glowing red |
| Great Grudge Sphere | Red rings turning around a dark ball, purple lightning, shadow hands holding it |
| Last Grudge | Near-dark, three calm blue lights, sphere grows, white 3 ticks, violet smoke |

Limits: at most 300 particles per move, 48-block draw range, a "low" setting with half, and no full-white flash longer than 3 ticks (safe for eyes).

## 7. Done means

- [ ] Front, side, back and three-quarter renders shown to the owner and approved
- [ ] 2800 quads or fewer, far copy made, no holes in any pose
- [ ] Faces the right way and stands 3.2 blocks tall next to a player model
- [ ] Recognisable at 64 px
- [ ] Clearly the season 2 Lich: crown over the hood, cream hair, red eyes, crossed chains, wrist spikes
- [ ] Sources saved: the `.py` script and every `.bbmodel`
- [ ] Hand-over says which tool made each model, and what was not tested in the game
