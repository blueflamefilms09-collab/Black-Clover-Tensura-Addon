# Mistwalker Ranger (SR, archer): new look, PREVIEW

Nothing here is in the mod. All pictures are offline renders, not pictures from the game.

**The idea:** a quiet traveller in the rain, known by one shape: a very wide straw hat. Nobody else has it.

**From the card:** the wide woven hat, dark hair under it, a cloth over nose and mouth with the eyes free, a cloak of torn strips heaped on their left shoulder, the silver brooch with its tassel, wrapped forearms, belt, quiver of bolts at the right hip, cord-bound shins, and the wooden crossbow with steel-faced limbs and a foot stirrup, held in both hands.
**Hold at rest:** flat, as a crossbow is held: limbs level, string on top, trigger below. The stock lies across the body at chest height, the muzzle points forward, to their left and 13 degrees down. Right hand on the wrapped wrist behind the trigger, left hand under the stock.
**Changed from the card:** the horsetail on top of the hat is gone, because it hid the hat; a short pale cord with two ends is tied there instead. The water dripping from the brim is left out, because it looked like floating white bits; the wet look is in the pale tips of the cloak.

**Colours:** grey-blue cloth `#1b2335` to `#a6bccf`, straw `#40291d` to `#cbab7c`, blue-black hair, silver only on brooch, buckle and crossbow. The only light is the small bead in the crossbow's sight.

| Part | Count | Made with |
|---|---|---|
| Skin 64 x 64 | base + overlay, head "folgen" | script: `npc_skin_guide/tools/skin_kit.py` |
| Hat, hair, mask | 21 cubes | script-made (not Blender, not Blockbench): `source/build_look.py` |
| Cloak, clothes, quiver | 29 cubes | the same script |
| Crossbow "Quiet Rain" | 585 quads, 619 with the bolt (limit 1500), 1.30 blocks | modelled in Blender 5.3 (Python module): `weapon/make_crossbow.py`, `.blend` kept; colours painted by the same script |

50 cubes of 55. `skin_check.py` with both geo pieces: 0 FAIL. String stages: `_pull1`, `_pull2`, `_pull3` (cocked, bolt on the rail), plus `_nock` and `_full`. A trial run of the mod's baker into a temporary folder with the lines of `source/groups.txt` worked (17 groups, 30 KB; repeated after the change of the hold).

**Moves while idle:** hat cord, side locks, two cloak layers, shoulder cape, tassel, four coat lengths (`source/groups.txt`, with the idle stance).

**Weak points**
- The fist is a block: the stock runs through it. The straight arm is too short for the front of the stock, so the left hand sits under its middle, just behind the steel band, and touches the back of the trigger guard. In the aiming pose the string and bolt pass close above the left hand.
- At rest the upper edge of the butt brushes through the thin loose cloth on the chest, hidden behind the right arm. It stays clear of the body, hat, hair and cloak.
- With only the right arm swung far back (45 degrees), the crossbow hangs down behind the leg. Both arms should stay on the crossbow while walking.
- In the aiming pose, seen exactly from their right, the hair hides the eyes; from the front and half front both are free.
- Seen exactly from the side the thinnest cloak tips are only hairlines.
- The aiming pose is designed here. The game needs a crossbow clip of its own; the bow clip would not fit.
