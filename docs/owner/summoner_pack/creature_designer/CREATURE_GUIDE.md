# Creature designer: models for bugs, birds, dragons and everything that is not a person

`creature_designer.py` turns one small JSON file into a finished set for GeckoLib: model, texture, glow texture, 4 animations (`idle`, `walk`, `attack`, `ability`) and a preview picture. The file names and animation names are the ones the mod already uses (`summon_<id>`), so a finished creature replaces the old files.

```
pip install -r requirements.txt
python creature_designer.py designs/hatch.json --out out
python creature_designer.py designs/*.json --out out --sheet all.png
```

It stops on real mistakes (overlapping texture, unknown bone, a loop that jumps) and warns about models that are too heavy or sink into the ground. Python stays on the computer. Nothing here goes into the jar except the files in `assets/`.

## A design

```json
{ "id": "my_bug", "plan": "insect", "material": "chitin", "scale": 1,
  "colors": { "main": "#7a2f22", "accent": "#3c1712", "belly": "#a5523a", "dark": "#2a100d", "eye": "#ffd34d" },
  "options": { "height": 10, "abdomen": 8, "wings": false },
  "extras": [ { "kind": "horns", "bone": "head", "at": [2, 14, -9], "shape": "curved", "size": 2, "length": 8 } ] }
```

Units: 16 = one block. x is left and right, y is up, **front is -z**.

| Plan | For | Most useful options |
|---|---|---|
| `insect` | bugs, spiders, moths | height, abdomen, length, head, span, reach, wings, stinger, feathery, ruff |
| `bird` | all birds | height, girth, length, neck, head, beak, span, feathers, feather_length, raise, tail, tail_feathers, fork, tail_lift, tail_color "mixed", crest, eyes (4 = four eyes) |
| `beast` | wolves, bears, dragons, griffins | height, length, girth, shoulder, leg, head, heads, neck, neck_up, muzzle, muzzle_width, beak, nose, ears, horns, teeth, mane, cheeks, socks, tail, tail_girth, tail_up, tail_drop, tails, bushy, tail_blade, wings "bat" or "feather", span, wing_depth, marks |
| `serpent` | snakes, lizards, many-headed dragons | height, girth, segments, step, turns, heads, head, horns, legs, marks |
| `fish` | fish, sharks, whales | height, length, width, tall, blunt, fluke, fin, dorsal, whale |
| `turtle` | turtles, shells | height, width, head, flipper |
| `plant` | vegetables, mushrooms | height, width, tall, profile (width from bottom to top), face, leaves, leaf, cap |
| `golem` | stone and metal giants | hip, width, tall, head, arm, leg, shield, sword, helm |
| `jelly` | jellyfish, octopus, floating spirits | height, bell, arms |

- **material**: `fur`, `feather`, `scale`, `chitin`, `stone`, `metal`, `cloth`, `bark`, `leaf`, `plain`. `"patterns": {"belly": "cloth"}` changes one colour only.
- **colors**: main, accent, belly, dark, horn, eye, glow, membrane, shell, leaf, or any new name you use in an extra. `glow` and `eye` shine in the dark.
- **marks**: `stripes`, `spots`, `bands`, `rim` (drawn in the accent colour).
- **extras**: `horns`, `spikes` (from `at` to `to`), `halo`, `crystals`, `orbs`, `box`, `limb` (a box `from` one point `to` another, for claws, whiskers, extra legs).

## Rules for a good creature

1. Look up the real look first (`../2_ALL_SUMMONS.md`, and `../../hell_mode_allen/refs/` if you have that pack). Write three things that make it recognisable and build those first.
2. **The outline comes first.** Fill the preview with one colour in your head: can you still tell what it is?
3. Big, middle, small: one large body, a few middle parts, few small details. No detail where nobody looks.
4. No flat plates as wings. Wings have an arm, long feathers or skin between fingers, and 3 bones.
5. Colours: 1 main, 1 accent, 1 belly. Shadows go a little towards violet, lights a little towards yellow. No random noise.
6. Tails and necks are chains of bones that follow each other.
7. At most 260 boxes for Rank A and S, about 80 for creatures that come in swarms.
8. Always open the preview picture. Change numbers and run it again until it looks right. Then **show it to the owner and wait for his yes**.

## Bringing one into the mod

1. Keep the old files: copy them to `textures/entity/legacy/`, `geo/entity/legacy/` and `animations/entity/legacy/`, and add the setting `summoner.models = new | old`.
2. Copy the four new files over.
3. Check the size of the hit box (`EntityType` size and the size per species): some new models are larger (Macris, Magra, Astrel) or lower (Genbu).
4. Check that the code does not name an old bone. Bones here: `body`, `head`, `jaw`, `neck1..`, `tail1..`, `wing_r/_mid/_tip`, `wingb_r`, `leg_r`, `legb_r`, `leg1_r..`, `arm_r`, `arm_r_low`, `fin_r`, `fluke`, `abdomen`, `antenna_r`, `leaf1..`, and `_l` for the left side. With several heads: `head1`, `jaw1`, `neck1_1`.
5. General = 1.5 times the size, King = 2 times, with a crown (extra `halo`) for the King. Scale in the renderer, not with new models.
6. Beyond 32 blocks, skip the glow layer; beyond 64 blocks, update animations every second tick only.

The pictures come from a simple drawing tool, not from the game. Check each creature once in Minecraft: light, size, and how it walks.
