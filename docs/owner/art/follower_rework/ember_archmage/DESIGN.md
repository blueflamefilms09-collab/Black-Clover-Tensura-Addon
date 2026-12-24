# Ember Archmage (Archmage of Embers, UR mage): look and ability effects, proposal

**Preview only. Nothing here is in the mod.** Every picture is an offline render from `_tool/preview.py`, not a picture from the game.
Sheets: `look_before_after.png`, `look_after_details.png`, `effect_caldera_throne.png`, `effect_cinder_ward.png`, `effect_great_phoenix_dive.png`.

## 1. The look

**Today, judged against STANDARD.md.** Good and kept: the face, the gold eyes, the crimson, gold and black robe, the circlet, the shoulder flames, the tabard with ember diamonds. `skin_check` passes. It falls short here: the hair is a box with a knot on top, the card's crown of floating flame and the phoenix are missing, the back is one flat board, nothing gives light and nothing moves.

**The rule used: today's look is the base, and all of it stays.** The skin is the shipped file, byte for byte. All 34 shipped cubes and every shipped pixel of parts and armour are in the new files; `build_look.py` stops with an error if one is missing. 43 cubes are added:

| Added | Cubes | What it is |
|---|---|---|
| Burning hair | 16 | the shipped knot catches fire in three tongues; two side locks; three loose streams that swing out over the cape |
| Crown of floating flame | 5 | tongues that hang over the shipped circlet and touch nothing |
| Small phoenix | 10 | the bird of her perk ("lets a small phoenix circle you"), at her left shoulder: crest, beak, bent wings, two tail streamers |
| Plume train | 8 | four plumes with gold edges, embroidery and burning hems, beside and under the shipped cape |
| Sleeve tails | 2 | a long tail of cloth behind each shipped sleeve |
| Caldera gem, gold chain | 2 | from the card; the chain only on her left |

**Left out of the shipped look: nothing.** Ideas from the card that I did not use: the bare leg and open neckline (the owner's rule is a covered outfit, and today's outfit is covered), the high black collar (tried, the shipped shoulders hide it completely).
**The staff:** the sheets use the separate proposal `weapons/emberwake_staff_v2`, which has its own review. Nothing here depends on it; the shipped staff fits too. Both rows are drawn with the grip point and the angle from the item file, so it sits in the hand as today. The new staff has more shaft below the grip, and that end pokes through her right plume from behind (see section 5).

**What was made with what**

| Piece | Tool |
|---|---|
| Skin | the existing file, unchanged |
| All new cubes and pixels, glow masks | **script-made (fallback)**: Python with `skin_kit.py`. Not Blockbench (not installed here), not Blender |
| Staff in the pictures | made in Blender by the weapon job, not by this one |
| Effects | Python version of the Java shapes; no model files |

**Numbers.** 77 cubes (UR limit 80) = 462 quads, skin 72, staff 1568: about 2,100 quads. Light: 257 of 4,569 painted texels of the pieces, 5.6 %, a little over the "about 5 %" of the standard. Textures: 64 x 64, two of 128 x 128, two glow masks.

**What moves while she stands** (cube numbers in `model/moving_groups.json`; a proposal, not animated in the preview):

| Group | Motion | Angle | Period |
|---|---|---|---|
| hair_top, hair_licks | sway like a flame, each at its own beat | 6 and 9 degrees | 34 and 26 ticks |
| hair_back, side_locks | swing late after the head and the walk | 4 degrees | 60 ticks |
| crown_flames | hover up and down | half a pixel | 40 ticks |
| fledgling | circles her, nose forward; wings beat (cubes 4 to 7) | 360 and 20 degrees | 240 and 14 ticks |
| plume_1 to plume_4 | spread and close like a tail, one after the other | 5 degrees | 70 to 90 ticks |
| sleeve_tails, chains | hang behind the movement | 6 degrees | 50 ticks |

## 2. The three designed effects

One family for her: **a solid flame feather** (`effects/plumage.py`), a kite with thickness and an unlit heart. The main shape is different each time: **bird, crown, crater with a throne.**

| Move | Gather | Act | Break | Peak quads |
|---|---|---|---|---|
| **Great Phoenix Dive** (ultimate, lane 24, width 4) | 0 to 18: light climbs out of staff and hair, the great phoenix unfolds above her, wings 8 blocks | 18 to 34: it swoops down the lane with swept wings; feathers of fire stand up on both edges and show the real width | 34 to 60: a white heart, a dome of three storeys of feathers closes over the end, opens like a flower, a broken ring runs out, plumes rain down | 235 of 300 |
| **Caldera Throne** (strongest active of the unique, the domain, radius 12) | 0 to 18: twenty blocks of basalt rise on the real edge, from behind her round to the front; the throne unfolds a back like a bird's tail | 18 to 80: seven bent lava cracks; every 20 ticks a white bead runs outward, one for each damage pulse; three vents spit on their own beat | 80 to 100: the cracks go dark from the rim inward, the rim tips outward and sinks, the throne falls open | 298 of 300 |
| **Cinder Ward** (defence, radius 3) | 0 to 10: her circlet comes down over her and grows | 10 to 38: she stands in a crown: gold ring, five red gems, ten tall feathers turning one way, ten small gold ones the other way | 38 to 52: ring and feathers are thrown outward to the reach. This is the shove | 156 of 160 |

Peaks are counted by `source/render_effects.py`: every tick, 16 sides; it stops over the budget. The Phoenix sheet uses a different camera for each moment, and all three sheets are drawn with less haze than the tool's default. Nothing else is changed.
**Worst case, 12 at once:** 12 x 298 = 3,576 quads, 14,304 vertices a frame. No entities. One packet each (at most two for the ultimate). Few loose sparks: 7 to 12 small pieces at a time, and they are cubes or feathers, not particles.

**To settle at the port:**
- Damage lands at once today. The dive needs it at tick 34 for the dome and from 18 to 34 along the lane; the ward's shove belongs to tick 38. That changes the server rule, so it is the owner's choice. The other way is a shorter gather.
- The domain lasts longer than the 100 ticks drawn here. Ticks 40 to 80 repeat until it ends, then 80 to 100 play once.
- While the ward stands, the five flames of her worn crown should be hidden, so that it is really her crown that came down.
- The width 4 of the dive is drawn as 4 blocks to each side. Check it against the server's hit test.
- On a slope, read the ground height once per rock at the start, not every tick.

## 3. Every other move and its effect family

Written designs only. No effect file and no render yet.

| Move | Main shape | Budget |
|---|---|---|
| Phoenix Dart (two foes) | **A single great quill**: one long feather with a gold shaft leaves her hand, turns round its own axis, bends after the foe and splits into its barbs on the hit | 90 |
| Crown Flare (circle 6) | **A five-pointed star**: her five crown flames grow to spears that shoot out flat to the reach and leave five burning furrows | 140 |
| Pyre Lance (line 20) | **A lance of light in a sleeve**: thin white bar, three gold rings threaded on it that slide outward at different speeds, four feathers as the point | 150 |
| Meteor Rain (radius 8) | **Molten eggs**: cracked black shells with a lit yolk fall one after the other, burst into four shell pieces; a rim of small stones shows the area first | 160 |
| Phoenix Dive (dash 20, radius 4) | **A closed bud**: her small phoenix wraps itself in its wings, drills to the target as a spindle with two tail ribbons, and the bud springs open | 160 |
| Flame Wall (radius 5) | **A folding screen**: seven panels of fire with gold frames fold out of the ground in a zigzag, tongues walk along the top edge | 160 |
| Phoenix Tears (allies, radius 8) | **Golden drops**: a bowl of two cupped wings above her tips over; one solid drop falls to each ally and closes round the chest as a thin ring | 150, at most 5 drops |
| Inferno Chain (4 foes) | **A burning chain**: real links, gold and ember by turns, whip from foe to foe; each link opens and falls when it has passed | 150 |
| Phoenix Nova (ultimate, radius 12) | **A sunburst wheel**: a standing wheel of 16 long rays over her turns flat and grows to the reach, a second wheel inside turns back | 260 |
| Rebirth Flame (ultimate, heal, radius 10) | **An ash nest**: grey twigs and ash close round her, one tall gold flame grows out, small nests light up at each ally | 240, at most 5 nests |

| Passive | Sign | Budget |
|---|---|---|
| Ashen Rebirth, Great Phoenix Heart | the caldera gem beats, slow and fast | 0, glow mask |
| Flame Immunity, Fire Feeds | her hems and hair brighten while she stands in fire | 0, glow mask |
| Ember Aura, Plume of Embers | one small burning feather drops from the train now and then, inside 4 or 6 blocks | 10 |
| Molten Mind | the crown flames hover faster | 0 |
| Cinder Trail | three little flames in her last footsteps while she runs | 15 |
| Heat Haze | a flat feather flips up where a blow is turned aside, 6 ticks | 10 |
| Searing Gaze | her eyes glow | 0, glow mask |

## 4. Steps to port after the owner's yes

1. **Setting first:** a client setting that brings the old look and effects back. Keep the old files, give the new ones their own names. `gacha_armour/ember_archmage.geo.json` is being edited by someone else: refresh `source/shipped/` from their version and run `build_look.py` again, so that their changes are kept.
2. **Pieces:** parts to `gacha_parts/`, armour to `gacha_armour/`, both PNGs to `textures/entity/gacha/`. The skin does not change. Only bones and features that `GachaBodyParts` reads are used (the tool gives no warning).
3. **Test limits:** `GachaBodyPartsFilesTest` allows 24 cubes for parts and 40 for armour. These files have 30 and 47, so the limits must be raised on purpose.
4. **Players wear this armour too:** the crown flames, train and sleeve tails would appear on them. If that is not wanted, the additions go into a file of their own for the follower.
5. **Java, new:** a glow pass for the two `_glow.png`; motion for the groups above (they need their own `ModelPart`; the file format has no place for it); the phoenix turns about her, not about its own cubes; `PlayerLod`: hair, train and bird stop at 24 blocks, glow at 64.
6. **Effects:** append `gem`, `face` and the unlit switch to `OrderMesh`, then `feather` and `rock` from `plumage.py`; one new `VfxShape` at the end with the move in the seed; a layer that declares its true peak; then change the `.shape(...)` of the rows. Beyond 48 blocks draw one ring.
7. **Staff:** only through its own review.
8. **Tests and admin:** the two file tests, a quad-count test with the peaks above, a self-test, a command that plays each effect and one that toggles the look.
9. **A picture from the CI game client** before anyone calls it finished.

## 5. Checklist, honestly

Met: known by the outline; `skin_check` 0 FAIL on skin and both pieces; 32 colours on the skin; face free; hair at more than three angles; things only on her left (bird, chain); shipped parts complete; cube, quad and texture budgets; effects with thickness, at least three speeds, three moments, readable in daylight.
Open or weak:
- **Motion** is written down, not shown.
- **Staff end:** with the arm hanging it goes through her right plume, and more so in the walk. In the game the plume can swing aside, or that plume gets shorter. This must be looked at in the game.
- **Gold is strong,** more than the 60 / 30 / 10 rule wants. It comes from the shipped armour, which stays.
- **Glow** covers 5.6 % instead of about 5 %.
- **The shipped upper arm** shows a little skin and shirt between shoulder and sleeve. Not touched, because the armour file is someone else's at the moment.
- **Compared only with** Miren and the Cinder Sage, not with every other follower's rework.
- The world position of the bird next to walls and in narrow halls is not solved: it will cut into blocks, like every floating piece.

## 6. Rebuild

From `source/`: `python3 -B build_look.py`, `python3 -B render_look.py`, `python3 -B closeups.py`, `python3 -B render_effects.py`. With `STEP=4` the last one counts roughly and faster.
`source/first_try/` holds the design from before the pause (other skin, bare leg, new armour). It is not proposed, because it dropped most of the shipped armour.
