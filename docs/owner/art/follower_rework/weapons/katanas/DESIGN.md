# Katanas: audit of all 22, and three remade as true katanas (PREVIEW, nothing is in the mod)

Look at `renders/overview.png` first, then `renders/<name>_before_after.png` (side, edge, hilt, blade, point, guard, in hand from front / side / back) and `renders/audit_all_katanas.png` (every current katana).
All pictures are **offline renders** by `tools/view.py`, not in-game screenshots. They use the mod's real mesh and skin files, vanilla's item lights and hand transform, and the glow at the top of its pulse.

## What is wrong today

**20 of the 22 katanas are bent the wrong way.** The cutting edge is on the inside of the curve, like a sickle. On a real katana the edge is the outside of the curve and the point leans back toward the spine.
It is not a slip of one model: the builders and `WeaponOrientation` ("a katana's tip toward its edge") carry the mistake as a rule, which is why two earlier katana reworks kept it.
The other two: `vassal_katana` has the right curve but is held back to front (edge toward the holder), and `shishou_form_katana` bends the right way.

Bow = how far the blade leaves a straight line, share of its length; minus = wrong way. Marks are my judgement from the sheet, 0 to 2: curve, tsuba, wrapped tsuka, kissaki (point), hamon (temper line).

| katana | bow | curve | tsuba | tsuka | point | hamon | sum | note |
|---|---|---|---|---|---|---|---|---|
| **siderite (vassal)** | -3.8% | 0 | 1 | 0 | 0 | 0 | **1** | kinked plank with loose rocks, no hamon: remade |
| **white tiger (vassal)** | -2.2% | 0 | 0 | 0 | 1 | 0 | **1** | animal head instead of a guard, wavy machete blade: remade |
| **void origin** (Genesis) | -1.7% | 0 | 1 | 1 | 0 | 1 | **3** | spear point, tyre guard, loose cord; a thin line in the hand: remade |
| shishou (katana form) | +3.4% | 2 | 0 | 1 | 1 | 0 | 4 | a bird guard and three flat stripes; keeps Shishou's own hilt, so left for you to decide |
| kusanagi | -2.4% | 0 | 1 | 1 | 1 | 1 | 4 | next in line |
| selection hopeful's bokken | -1.0% | 0 | 1 | 1 | 2 | n/a | 4 | wooden, so no hamon is right |
| demon slasher, Yami's, bloodbound, hakurou, carnage, crimson shogun, shadowsteel, corpse eater, ilmare gin, dragon tooth, wavebreaker | -1.7 to -2.8% | 0 | 1 | 1 | 2 | 1 | 5 | one shared builder; wrap is a smear, guard is a stack of discs |
| soul eater, sakura stone, wind king | -2.2 to -2.4% | 0 | 1 | 1 | 2 | 1 | 5 | same faults |
| hellblaze | -2.0% | 0 | 1 | 1 | 2 | 2 | 6 | |
| vassal katana | +1.6% | 1 | 2 | 2 | 1 | 2 | 8 | best of the set; needs turning round |

`void_origin_katana` was drawn without its turning rings and other moving parts (only its still body and glow), so the game shows more around it than the BEFORE picture does. Numbers: `renders/audit.json`.

## The three remakes

Shared shape, 200 skin pixels long: blade 73% and hilt 27% of the length; blade 1/29 as wide as the sword is long; sori 2.2% the right way; a real shinogi ridge and spine; kissaki with a yokote line and the edge sweeping up to the spine; gold / silver / cyan habaki; seppa; a 17 pixel tsuba with real holes; fuchi and kashira; ray skin under raised cords that cross over and under in diamonds; a menuki on each side. One skin pixel is the same size everywhere.

| | White Tiger | Siderite | Void Origin |
|---|---|---|---|
| blade | bright steel, black tiger stripes from the spine | dark meteoric iron, crossing crystal lines, star flecks | near black, stars in the steel, groove with a line of light |
| hamon | rolling waves | square steps | slow uneven wave, cyan |
| tsuba | gold rim, three claw marks each side | four lobes, a star cut into each | ring held by four thin spokes |
| menuki | gold tiger | silver star | ring |
| wrap | black on white | navy on silver | black on teal |
| glow / aura | ice white / blue, claw-like teeth | star white / deep blue, long spikes | cyan / violet, slow flame |
| length in hand | 1.80 blocks (was 1.98 with its tail) | 1.80 (was 1.88) | 1.72 (was 1.63) |

Gone from the outline: the tiger head, claws and tail; the rocks and loose cord; the white pommel. Their ideas moved into the blade, guard and menuki.

## Glow and aura

All of it is in the mesh file's existing glow layer (layer 2, additive, full bright, pulsing), so the renderer needs **no new Java**.

1. **Hamon light:** a copy of the blade face 0.05 pixel above it; its glow skin lights the temper line, the edge and the lore marks.
2. **Aura:** four fins of light along the blade (edge, spine, both flats), 5 to 6.5 pixels deep, fading in whole-pixel steps with teeth that lean to the point. Four directions, so it shows from every side, also edge-on.
3. **Motes:** eight or nine crossed sparks beside the blade. They are still; they only pulse.
4. **Guard and menuki:** a faint light round the cut-outs.

Brightness: aura alpha is at most 138 of 255 at the blade. Every transparent glow pixel is black, as the safe-additive rule wants.

## Budget

| | body quads | glow quads | total | before | skin + glow |
|---|---|---|---|---|---|
| White Tiger | 574 | 196 | 770 | 2574 | 5 KB (was 99) |
| Siderite | 542 | 196 | 738 | 2091 | 5 KB (was 131) |
| Void Origin | 550 | 234 | 784 | 3614 still quads | 5 KB |

Proposed cap for a katana: 1500 (the builder stops above it). Worst case: 784 quads a frame per visible holder, no packets, no ticks, no entities. The aura covers more screen than the old glow (about 3 times the blade's width), all additive.

## How it was made (rules 14 and 15)

Scripted through Blender's Python module (bpy 5.3.1, no window). The script places the quads; Blender holds the mesh, UVs and smoothing, saves `models/*.blend`, and the game file is exported from that mesh. The skins are painted pixel by pixel by the same script. Nothing was modelled by hand in Blender, nothing was baked, and Blockbench was not used.

Rebuild: a venv with `bpy pillow numpy numba`, then in `tools/`: `python -B build_katanas.py`, `python -B compare.py`, `python -B audit.py`.

Checked on the files: every quad faces outward (the body layer hides back faces), normals are unit length, UVs are inside the skin, edge side and bow measured with the audit's own code. **Not checked:** the game itself, first person, the left hand, an item frame, any Java test.

## Port steps (only after your yes)

1. Copy the current three meshes and skins to a new `classic_*` folder and add a client setting that draws them (rule 2). `classic_vassal` / `classic_thin` hold older looks, so they do not cover this.
2. White Tiger, Siderite: `models/<id>.txt` to `weapon_meshes/`, the two PNGs to `textures/entity/weapon/`. Origin, angle, scale and glow pulse are the old ones; only the last `place` number (the butt) and the grip lines changed.
3. Void Origin draws from `weapon_meshes_vu/` by default. Replace only its still group (`g -`) there, keep its moving groups, lower the ring heights to the new blade, make a new `_lod` mesh and `_veins` skin; put the plain file in `weapon_meshes/` for the setting that turns upgrades off.
4. Fix the rule: `katana` from `curve_edge` to `curve_spine` in `WeaponOrientation.java` and `tools/relics/weapon_orientation.py`, their comment and `docs/weapon_scale_orientation.md`. It only flags, it does not turn meshes, but the other katanas will be flagged until they are fixed.
5. `HeroKatanasTest`: the lore parts change (`tassel`, `kashira_gem`, `orbit` go); the outline check must read the body only and allow 1/11 (the guard is 1/11.8; today's cap is 1/13 and it counts the glow).
6. Regenerate `weapon_grips.json` and the grip golden, run `scan_textures.py`, `MeshCapTest`, the self-tests, then `[clientshot]` for first and third person. Icons, ids, Better Combat files and engravings stay.
7. The other 19: turn the sori round in `katanas.py`, `hero_katanas.py` and Hellblaze's builder and re-bake (small fix), mirror `vassal_katana`, or rebuild each with this builder (one spec of about 40 lines each).

## For you to decide

- Yes / no / changes for each of the three.
- The other katanas: only straighten the curve, or rebuild them all in this style?
- Shishou's katana form: a real katana hilt, or keep Shishou's own?
