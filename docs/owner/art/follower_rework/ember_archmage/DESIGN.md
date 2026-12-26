# Ember Archmage (Archmage of Embers, UR mage): look and ability effects, proposal

**Preview only. Nothing here is in the mod.** Every picture is an offline render from `_tool/preview.py`, not a picture from the game.
Sheets: `look_before_after.png`, `look_after_details.png`, `look_motion.png`, `look_compare.png`, `effect_caldera_throne.png`, `effect_cinder_ward.png`, `effect_great_phoenix_dive.png`.
The pictures and scripts of the round before this one are in `source/previous_round/`.

## 1. The look

**Today, judged against STANDARD.md.** Good and kept: the face, the gold eyes, the crimson, gold and black robe, the circlet, the shoulder flames, the tabard with ember diamonds. `skin_check` passes. It falls short here: the hair is a box with a knot on top, the card's crown of floating flame and the phoenix are missing, the back is one flat board, nothing gives light and nothing moves.

**The rule used: today's look is the base, and all of it stays.** The skin is the shipped file, byte for byte. All 34 shipped cubes and every shipped pixel of parts and armour are in the new files; `build_look.py` stops with an error if one is missing. 46 cubes are added, every one a closed box: there are no cut-out pixels, so nothing can hang loose. In order of importance:

| Added | Cubes | What it is |
|---|---|---|
| Burning hair | 17 | the shipped knot catches fire in three tongues, each 3, 2, then 1 pixel wide, three different heights, all bent the same way as by one wind; two side locks; three back streams, two units deep at the root, each with its own length and bend, and a shorter layer over them. Deep red and orange, the colour breaks at a different height in every column |
| Crown of floating flame | 8 | five small solid points in pale gold over the shipped circlet. They touch nothing; the gap to the hair is at least 2.4 pixels, also while both move |
| Small phoenix | 10 | the bird of her perk ("lets a small phoenix circle you"): crest, beak, bent wings, two tail streamers. A third smaller than before, 17 pixels from her |
| Plume train | 6 | four plumes: the inner two are two layers each (a dark wine feather with a gold quill over a longer one), the outer two are plain crimson and tucked in. Dark ember hems, no elbows |
| Sleeve tails | 2 | short, nearly black, one gold line. They turn back against a raised arm and keep hanging |
| Caldera gem, gold chain | 3 | the gem lies flat on the belt; the chain is two links with a gap and an ember drop, straight down against the skirt, only on her left |

**Left out of the shipped look: nothing.** Every cube and pixel is there. New pieces lie over some of it, as they did before: the back streams over part of the shipped back hair, the gem over the plain gold belt square, the plumes over the lower cape.
**Changed against my own round before:** cream tips are gone from hems, sleeve tails and hair; the plume embroidery is now only the quill; the side locks are one box each; the outer plumes one box each. The embroidery on the sleeve tails is one line.
Ideas from the card that I did not use: the bare leg and open neckline (the owner's rule is a covered outfit), the high black collar (the shipped shoulders hide it completely).

**The staff:** the sheets use `weapons/emberwake_staff_v2`, which has its own review and was still being worked on. `source/staff_snapshot/` is a copy from 24 December, 20:35 UTC, so the sheets stay stable; its fire is a stand-in picture, not Minecraft's. The new version of that staff puts the grip where the shipped staff has it, so the long shaft below the hand is gone. Nothing here depends on it.

**What was made with what**

| Piece | Tool |
|---|---|
| Skin | the existing file, unchanged |
| All new cubes and pixels, glow masks | **script-made (fallback)**: Python with `skin_kit.py`. Not Blockbench (not installed here), not Blender |
| Staff in the pictures | made in Blender by the weapon job, not by this one |
| Effects | Python version of the Java shapes; no model files |

**Numbers.** 80 cubes (UR limit 80) = 480 quads, skin 72, staff 734: about 1,290 quads. Light: 117 of 4,331 painted texels of the pieces, 2.7 % (limit about 5 %). Textures: 64 x 64, two of 128 x 128, two glow masks.

**What moves while she stands** (cube numbers in `model/moving_groups.json`, the moves as formulas in `source/posed.py`, `idle(t)`; drawn in `look_motion.png`, not a clip from the game):

| Group | Motion | Angle | Period |
|---|---|---|---|
| hair_top, hair_licks | sway like a flame, each at its own beat | 6 degrees | 34 and 26 ticks |
| hair_back, side_locks | swing late | 3 and 2 degrees | 60 ticks |
| crown_flames | hover up and down | half a pixel | 40 ticks |
| fledgling | circles her, nose forward, leaning in; climbs 6 pixels where it passes in front, so it stays above her eyes and the staff; wings beat | 360 and 20 degrees | 240 and 14 ticks |
| plume_1 to plume_4 | spread and close like a tail, one after the other | 0 to 5 degrees | 70 to 90 ticks |
| chains | swing sideways | 4 degrees | 50 ticks |
| sleeve_tails | hang straight down whatever the arm does | follows the arm | |

## 2. The three designed effects

One family for her: **her quill** (`effects/plumage.py`): a gold shaft that bends, four vanes folded back like a roof, a step in the edge as the notch. The main shape is different each time: **bird, crown, crater with a throne.**

| Move | Gather | Act | Break | Peak quads |
|---|---|---|---|---|
| **Great Phoenix Dive** (ultimate, lane 24, width 4) | 0 to 18: light climbs out of staff and hair, the great phoenix opens its wings above her: tapered neck, hooked beak, brow and lit eye, crest, gold coverts over the wing arm, tail streamers with an eye feather at each end | 18 to 34: it swoops down the lane with swept wings; every 3 blocks a broad feather of fire stands up exactly on both edges, its flat side to the lane | 34 to 60: a white heart in three different storeys: seven wide low petals fall outward, nine slim quills stand, and on top two wings open. A ring of broken rock marks the reach, a few plumes rain down | 292 of 300 |
| **Caldera Throne** (strongest active of the unique, the domain, radius 12) | 0 to 18: fourteen jagged basalt feathers with a glowing shaft and a broken side shard rise on the real edge, from behind her round to the front, leaning outward; the throne unfolds a back like a bird's tail, the red gem seated in its middle quill | 18 to 80: seven connected, uneven lava cracks, sunk between dark broken lips; every 20 ticks a molten orange drop runs outward, one for each damage pulse; three vents spit on their own beat | 80 to 100: the cracks go dark from the rim inward, the rim leans out and sinks, the throne falls open | 299 of 300 |
| **Cinder Ward** (defence, radius 3) | 0 to 9: her crown grows round her head, at its real height; 9 to 18: it comes down to her knees and widens | 18 to 38: she stands in the crown: a flat gold band with stepped points and the tall middle one with the gem in front, eight quills, six short tongues going the other way | 38 to 52: band and quills are thrown out to the reach, all points outward. This is the shove | 149 of 160 |

Peaks are counted by `source/render_effects.py`: every tick, 16 sides; it stops over the budget. Each moment has its own camera, the two big effects have a closer picture as well, and all sheets are drawn with less haze than the tool's default. In the ward her five worn crown flames are hidden, because they are the crown that grows.
**Worst case, 12 at once:** 12 x 299 = 3,588 quads, 14,352 vertices a frame. No entities. One packet each (at most two for the ultimate). Few loose sparks: 5 to 8 small pieces at a time, fewer than before but not none; they are cubes or feathers, not particles.

**To settle at the port:**
- Damage lands at once today. The dive needs it at tick 34 for the dome and from 18 to 34 along the lane; the ward's shove belongs to tick 38. That changes the server rule, so it is the owner's choice. The other way is a shorter gather.
- The domain lasts longer than the 100 ticks drawn here. Ticks 40 to 80 repeat until it ends, then 80 to 100 play once.
- The five flames of her worn crown must be hidden while the ward lasts, as in the sheet.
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
3. **Test limits:** `GachaBodyPartsFilesTest` allows 24 cubes for parts and 40 for armour. These files have 31 and 49, so the limits must be raised on purpose.
4. **Players wear this armour too:** the crown flames, train and sleeve tails would appear on them. If that is not wanted, the additions go into a file of their own for the follower.
5. **Java, new:** a glow pass for the two `_glow.png`; motion for the groups above (they need their own `ModelPart`; the file format has no place for it); the phoenix turns about her, not about its own cubes; the sleeve tails turn back against the arm; the formulas are in `posed.idle()`; `PlayerLod`: hair, train and bird stop at 24 blocks, glow at 64.
6. **Effects:** append `gem`, `face` and the unlit switch to `OrderMesh`, then `quill`, `feather`, `rock` and `taper` (`plumage.py`, `great_phoenix_dive.py`); one new `VfxShape` at the end with the move in the seed; a layer that declares its true peak; then change the `.shape(...)` of the rows. Beyond 48 blocks draw one ring.
7. **Staff:** only through its own review.
8. **Tests and admin:** the two file tests, a quad-count test with the peaks above, a self-test, a command that plays each effect and one that toggles the look.
9. **A picture from the CI game client** before anyone calls it finished.

## 5. Checks, honestly

**Clipping** (`source/check_clipping.py`, measured in the model, not judged by eye):
- Staff against all her new cloth and hair, standing, both 45 degree walks and casting: no contact. Her right plumes were moved inward so that the hand side stays free.
- In the walk with her right arm back, the staff grazes the **shipped** cape edge, leg guard and tabard by up to half a pixel. Today's staff grazes the cape edge and leg guard the same way (0.4 pixel). Not changed, because those cubes and the grip stay.
- Sleeve tails: clear of the train in every pose, with 0.4 pixel to the staff while casting.
- Phoenix on its whole circle with beating wings: 3.6 pixels or more to crown, head and hair; 3.1 to the staff, also in the walks. **Not** covered: a staff held over her head. While she casts, the bird should wait at her left, as in the casting picture.

**Beside the others** (`look_compare.png`: Miren, Crimson Sovereign, Cinder Sage, Hollow Star, Moonblade; the four are proposals as they were on 24 December):
- **Outline:** hers is the only one with upright burning hair and a living bird on one side. Miren and Hollow Star have a bent hat, the Cinder Sage a flat head with burning books, the Moonblade a small head with two curved swords.
- **Crimson Sovereign, looked at closely,** because he also has a crown, a throne domain, crimson and gold, and a split train. *Crown:* his is a tall gold metal fan fixed on his brow with a big ruby; hers is a low circlet with five flames that float free. *Back:* he carries five swords and a two-part cape blown to one side; she has narrow dark feathers with a gold quill and loose hair over them. *Domain:* his is a forest of steel swords inside a blood ring; hers is lava, basalt feathers leaning outward and a stone seat. No shape is shared.
- What **is** close: crimson and gold together, in both shipped looks. And two of his moves that exist only as text, Crown Storm (his crown grows to a ring at waist height) and Blade Throne (a real throne with steps), are near her Cinder Ward and Caldera Throne as an idea. Whoever draws them should keep them flat, steel and spinning.
- **Cinder Sage:** his Smoulder Ward is ten small brick hearths with coals; her rim is now tall leaning feathers with one thin glowing shaft, without flat orange lids.

**Met:** `skin_check` 0 FAIL on skin and both pieces; face free; hair at more than three angles; things only on her left (bird, chain); shipped parts complete (checked by the build); cube, quad, light and texture budgets; effects with thickness, at least three speeds, three moments, readable in daylight.

**Open or weak:**
- The cube limit is used up: 80 of 80. Anything more needs something else to go.
- Two effects are close to their limit (299 and 292 of 300).
- **Gold is strong,** more than the 60 / 30 / 10 rule wants. It comes from the shipped armour, which stays.
- **The shipped upper arm** shows a little skin and shirt between shoulder and sleeve. Not touched, because the armour file is someone else's at the moment.
- The idle check covers the bird, the crown and the hair. Plumes against the shipped cape while they spread were only looked at.
- The bird will cut into blocks next to walls and in narrow halls, like every floating piece.
- Flight feathers and vanes of the effects are thin plates, given depth by fold, shaft and overlap; exactly edge-on they are a line.
- Nothing here has been seen in the game.

## 6. Rebuild

From `source/`: `python3 -B build_look.py`, `python3 -B render_look.py`, `python3 -B closeups.py`, `python3 -B motion.py`, `python3 -B compare.py`, `python3 -B render_effects.py`, `python3 -B check_clipping.py`. To take a newer staff first: `python3 -B staff_snapshot/snapshot.py`, then put the printed length and grip into `after.json`.
With `STEP=4` `render_effects.py` counts roughly and faster.
`source/first_try/` holds the design from before the pause (other skin, bare leg, new armour). It is not proposed, because it dropped most of the shipped armour.

## The hold, second round
The weapon stands upright in the fist: values in `source/after.json` (length, grip, tilt, twist, pose), the same angles in HOLD of `tools/followers/bake_fx.py`. Her right hand now comes out of the sleeve (`source/build_hand.py`, script cubes); `at` = the middle of that fist. The sleeve is unchanged.
