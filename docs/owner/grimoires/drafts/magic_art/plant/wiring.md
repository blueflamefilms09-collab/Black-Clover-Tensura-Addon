# Plant Magic: wiring

Class `PlantSpells`, 20 pages. Rows are in `rows.txt`. Seen only in the film pictures, not in a game.

## Figures and pictures
- `assets/anime_multiverse/paint_figures/plant_*.txt` (17, source `models.py`, Blender).
- `tex/magic_kit_draft.png` -> `textures/particle/magic_kit_plant.png`; append `magic_kit_plant` to `MagicMesh.NAMES` and use `picture("magic_kit_plant")` for `KIT` (the `NAMES.length - 1` is for the film only).

## Needs code
- blossom_dress: not drawn (the worn armour has its own model; its cast `PLANT_FX3` keeps the old look).
- healing_bloom / flower_sprite: the pulses the prop sends from its own tick are not tagged, so they keep the old look.
- seed_bloom / magic_flower_bullet: the cast flies the full range even after the bolt has hit.
- On cannon, cradle and robe the row hides `PLANT_FX2`, which also hides the small cast circle there.
- lullaby_blossom: a control time of exactly 22 ticks on a thin target would draw as the cast circle.
- bloom_leap: take off and landing are told apart by 14 against 16 ticks.

## Sources
English Black Clover wiki (Magic Flower Guidepost, Magic Cannon Flower, World Tree Magic, Briar Magic; search summaries, little on looks). Everything else is the page's own design.

## Not happy with
- The robe is small from behind once dressed (it hugs a body); the opening blossom is what reads.
- Healing bloom's throw and the flower bullet are still partly behind the caster in the first moments.
- Briar prison is dark and thin from far away (left as the owner saw it).
