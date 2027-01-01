# Worn relics that fit the body: gloves, hats, crowns

Picture: `examples/preview_worn.png`. Code: `examples/make_worn.py` (copy the closest piece and change it). Models: `examples/worn/`. Check: `tools/worn_check.py`.

The owner's words: gloves are not shaped around the hands, hats clip the head instead of going around it, and some magic crowns should float over the head.

## The body in numbers (1 unit = 1 pixel, y from the feet, z- = front)

| Part | Skin | With its second layer (hair, sleeve) | A piece must be |
|---|---|---|---|
| Head | x -4..4, y 24..32, z -4..4 | 9 x 9 x 9 | **wider than 9.1 inside** |
| Right hand | x -8..-4 (slim -7..-4), y 12..16, z -2..2 | +0.25 | +0.34 or more on all sides |

## Rules

1. **Glove:** a closed box round the hand, open only at the wrist. On it: a wider cuff (+0.6), four finger plates on the outer side (the back of the hand, x-), a thumb at the front, closed at the bottom. Never a plate beside the hand. Make a slim version (3 wide).
2. **Hat:** the part that holds the head is +0.68 (9.36 wide), starts at the hairline (y 29 to 30) and covers the top. The brim is a separate, slightly tilted plate. The tip is 3 to 4 smaller boxes, each turned a little more.
3. **Sitting crown:** a band round the hair (+0.9) from y 29.6, with a darker inner shell (+0.66) so it looks thick. The points are cut out of the picture. Posts hide the corners.
4. **Floating crown:** for magic crowns. Lowest point y 33.5 or higher. Movement, client only, from the game time: up and down 0.35 px every 4 s, turning 12 degrees per second, free shards the other way. Standing still when "motion" is off.
5. No face exactly on the skin or second layer (4.0, 4.5, 2.0, 2.25): it flickers. Keep 0.05 away.
6. One pixel of the picture = one unit.
7. With a helmet on: hide the hat, move a floating crown up by 1.

## Check every piece

```
python examples/make_worn.py
python tools/worn_check.py piece.geo.json piece.png --kind glove
python tools/worn_check.py piece.geo.json piece.png --kind glove --slim
```

Kinds: glove, hat, crown, floating, armour. It paints the body pink and looks from all sides. Pink specks in the piece are places where the body pokes through. Then LOOK at the picture, and in the game: arm swinging, sneaking, holding an item, first person, both arm widths.

## What is wrong today, and the fix

All worn relics were measured: `relic_check/RELIC_FIXES.md`, list per relic in `relic_check/relics.json`, pictures in `relic_check/`. About half need a fix.

1. **The main reason is one place in the code.** `WornPlacer.fit` shrinks pieces to 85 % (gauntlets and bracers to 80 % and moves them inwards), so good gloves sit INSIDE the arm. Set limbs to 0.94 round the middle of the limb and the body to 1.0, and use `relic_fit/.../WornFit.java` instead of the push in `WornMesh.clearOf` (only closed shells, never masks, chains, ribbons, wings). Test: `java -ea WornFitCheck`.
2. Then the relics with a wrong shape.
3. A mesh line `exact` (written by `tools/geo_to_worn.py`) means: built to size, do not shrink or push.

## The owner has looked at the hand relics

Most proposals in `relic_check/fix_preview_hands.png` are good (Thermo Gloves look better). These still need fine work by hand:

| Relic | Do |
|---|---|
| **Millennium Ring** | It is a **necklace**, not a wrist piece. See below |
| Aerie Courier Gloves | close the gap between cuff and glove, smooth the crumpled fingers, wings start at the cuff |
| Bloodbound Gauntlets | close the skin strip at the wrist, clean finger plates, spikes attached, beads hang from the rim |
| Bracers of Phasing | straight bands of equal width, corners square, sit close to the arm |
| Zoaholic Ring | a ring at the fingers, not a belt round the fist; the wings small, on the back of the hand |
| Hand of Providence, Sin of Patience Ring | no skin holes in the knuckles; the ring is a thin band at the fingers. (He said "gauntlets of patience": ask which one if unsure) |
| Infinity Gauntlet | one closed glove from knuckles to forearm, five stones on the knuckles and one on the back, left hand only |
| Hand of Vecna | only on ONE arm, new model: `13_VECNA.md` |

**Millennium Ring:** in the anime it hangs on a cord round the neck. `Wave101`: `RelicSlot.HANDS` to `NECK`; move it from `data/curios/tags/item/hands.json` to `necklace.json`; `visual_upgrade/overrides_genesis_new.txt`: `@larm~` to `@body`, style `hang` like the Puzzle. Look: brown cord over both shoulders, gold ring 6 to 7 px wide on the chest (y 15 to 21, 0.3 px in front of the clothes), the pyramid with the eye inside, five needles at the bottom that swing a little and point to the target during Dowsing Needles. Two things to solve: there is only **one** necklace slot, and the Puzzle uses it too, but the whole Millennium set must be wearable at once (give one more necklace slot, or let Millennium Items share it). And a Ring that is already in a player's hand slot must go to the necklace slot or the inventory, never be lost.

## Copy this prompt

```
Read 00_START_HERE.md, 08_WORN_RELICS.md and relic_check/RELIC_FIXES.md. Look at examples/preview_worn.png and the pictures in relic_check/.
Fix how all worn relics sit on the player. First the shared code (WornPlacer.fit, WornMesh.clearOf with WornFit), then build and look again.
Then make the Millennium Ring a necklace, and fine-tune the hand relics in the table. Then remake the relics with a wrong shape in groups of 6, highest grade first. Gloves go round the hand, hats go round the head, magic crowns may float.
No clipping with the player model: check both arm widths, hair, sleeves, sneaking, walking, swinging, first person, and a helmet at the same time. Keep ids, effects and names, old models behind a setting, no new dependencies. Show me before and after pictures and wait for my yes.
```
