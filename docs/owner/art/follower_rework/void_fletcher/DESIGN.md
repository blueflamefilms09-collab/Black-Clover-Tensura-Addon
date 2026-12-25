# Void Fletcher (SSSR archer): look and ability effects, proposal

**Preview only. Nothing here is in the mod.** All pictures are offline renders from `_tool/preview.py`, not pictures from the game. `figure.py` adds what that tool lacks (the bow on its own grip point, glow at its real strength, a nocked arrow).
Sheets: `before_after.png`, `after_details.png`, `effects/cosmic_barrage.png`, `effects/rift_step.png`, `effects/meteor_constellation.png`.

## 1. The look

**Today, judged against STANDARD.md:** the colours (black, violet, gold, lilac), the violet eyes, the violet shoulder and the quiver are good. It falls short on: hair that is a bare box, no hood, no cloak, no star, no light, no bow of her own (the code gives her the plain vanilla bow), and flat bands round the legs. The card shows a hooded archer in a torn, star-lined cloak with silver hair streaming out and one eye covered.

| Piece | Kept or new | What it is | Made with |
|---|---|---|---|
| Quiver | **kept** | lilac and black with gold ends and its three gold arrows, now slung across the back | script |
| Left shoulder | **kept** | violet with the black inset and the gold fin, in today's size; lock, cloak and drape no longer cover it from the front | script |
| Bracers | **kept**, 2 pixels shorter | gold frame, lilac and violet inlay, on both arms; they end 3 pixels above the end of the arm, so the hand is free | script |
| Waist | **kept** | violet sash, gold and lilac buckle, violet skirt in front with one gold line. The two front panels ride on the legs, so no thigh comes through | script |
| Legs | **kept colours, new shape** | from the top: one lilac plate with its black window, one violet band, one gold frame, black sole; the toe cap is part of the boot. A solid star chain lies on the right skirt panel | script |
| Skin | new | the guide's fixed "charlotte" head with violet eyes, black corset, bare bow arm with straps, black sleeve, bare hands. Skin tone: the five colours of today's skin | script (`skin_kit.py`) |
| Hood | new | black outside, violet star lining; side cloths lean back to the jaw, the roof slopes down into the brim, the gold is only its thin front edge; a narrowing tail of three pieces falls back, off centre | script |
| Hair | new | fringe that covers her right eye completely, two locks, a stream of two stepped strands (three and two pieces) from under the hood on her right only; darker lilac towards the tips | script |
| Cloak | new | four torn panels of different length and angle, gold hem, night sky inside | script |
| Starlit quiver | new | four dark-star arrows float in a fan out of the old quiver. This is her outline | script |
| Bow: Nightfall's Reach | new version of the mod's own bow | tall black recurve, gold backs, a star in the riser, string of light, three draw stages | geometry scripted in the **Blender Python module**, colours painted by script |

"Script" means the rule 15 fallback: a Python script wrote the files. **Nothing was made in Blockbench and nothing was modelled by hand in the Blender app.**

The bow is not a design of this folder. It is copied from today's version in `weapons/gear_lower_ranks/meshes` (all its parts, the white bead on the string included). `weapon/fit_bow.py` changes three things and nothing else:
it is rolled about its own long axis at rest (42 degrees, 28 and 14 while drawing, 0 at full draw), so string and limbs pass beside the forearm; its size; and a dimmer `glow` line (speed 0.05, lowest 0.30, highest 0.50; it was
0.08, 0.62, 1.0). The highest value had to go down too, because that is what bleached the hand. `weapon/add_bead.py` is from the older bow and no longer needed.

**How she holds it:** main (right) hand, the wrapped grip in the fist, on the item's own hold direction (the bow lies across the end of the arm, star outward). The point is the shared tool's hand point, 1.3 pixels
from where I calculate the item's display values to put it, still inside the fist. The rest picture lifts the arm 34 degrees; the game's own rest pose is about 18.
**One size everywhere: 1.35 blocks.** The file is 1.2 blocks long and `BowSize` enlarges it to 1.35 in a third person hand.

**Bow drawn:** vanilla's bow pose puts both fists together in front of the face and cannot show a drawn arrow. `after_details.png` therefore shows two poses: a **designed** one (she stands side on, bow arm straight,
other hand at the string under the chin, one of her four floating arrows nocked, three left in the fan) and **today's game pose**, labelled. The designed pose needs new Java.

**Numbers.** 60 cubes (limit for SSSR: 60). Bow 1,456 quads in the file (limit 2000). With the skin about 1,890 quads. Glow masks 92 of 4,556 painted pixels, about 2 %. Textures: skin 64 x 64, two of 128 x 128, bow 256 x 256.

**What moves while she stands still** (proposed, not animated in the preview):

| Bones | Motion | Angle or distance | Period |
|---|---|---|---|
| `float_arrow_0..3` | bob along their own shaft, one after the other | 0.6 pixel | 50 ticks |
| `sway_hair_r` | sways back and out | 5 degrees | 64 ticks |
| `sway_lock_l`, `sway_lock_r` | follow the head late | 3 degrees | 60 ticks |
| `sway_cloak_0..3` | breathe outward, each at its own phase | 3 to 6 degrees | 70, 80, 90, 76 ticks |
| `sway_peak`, `sway_drape`, `sway_skirt`, `sway_chain` | small swing | 2 to 6 degrees | 60 to 90 ticks |
| the small splinters round the bow's star | the mesh's own `orbit` line | 1.5 degrees a tick | always |

### Left out or changed
- **Black sleeve on the right (bow) arm:** replaced by bare skin with black straps, as on the card. The left arm keeps its sleeve.
- **Dark hands:** today's hands are dark except the last pixel; now three pixels of bare hand on both arms.
- **Her second eye** is under the fringe, as on the card. It is still painted on the skin.
- **Black line and small gold studs of the hip band at the back:** the cloak hangs there, so I did not repeat them.
- **Gold frame of the boots:** one gold bar with two gold corners instead of a frame three pixels high.
- **From my own first version** (never in the mod): gold knee points, scattered gold hem pixels on the skirt, the violet panel on the left hip.
- **From the older design sheet** (`npc_designs/void_fletcher`, never in the mod): the ring of loose shards and specks and the pointed ears.

Say so if any of these should come back.

## 2. The three designed effects

They share one kit (`effects/starlib.py`): her dark star, her arrow. Spikes, arrowheads and tails use four tones, so their faces show by day and night. Each effect has its own main shape, its own second material and its own way to break:

| Move | Shape, material, break-up | Gather | Act | Break | Peak quads |
|---|---|---|---|---|---|
| **Cosmic Barrage** (strongest active of Starlit Quiver) | arc of arrows; pale constellation thread; **threads snap into short pieces** | 0 to 12: eight arrows build themselves on an arc of threads behind her and lean to their foes | 13 to 30: they leave one by one, two for each of up to four foes. The first hit nails a dark star in a gold ring to the chest (the wither mark), the second makes the same star grow | 36 to 46: the thread between the foes snaps, the stars close | 254 of 300 |
| **Rift Step** (movement, 8 blocks) | tear you look into; torn night cloth; **panes tip over, scraps fly** | 0 to 8: a jagged split opens behind and beside her, stars in its depth, one broken gold ring round it | 9 to 14: she is gone; an arrow runs over six panes of torn night to a second tear | 14 to 27: she steps out; short standing thorns show the 1.5 block dazzle | 289 of 300 |
| **Meteor Constellation** (ultimate, reach 22, radius 8) | bow in the sky; dark stone; **slabs fall in, stones drop** | 0 to 23: seven stars light up as a great bow over the target and draw downward; twelve equal thorns, as tall as a man, mark the real radius | 24 to 53: it looses; five of its stars fall as dark meteors, each breaks the ground into a crown of slabs and tall thorns that stays | 55 to 76: the bow drops as stones, the crowns fall in one after the other | 234 of 300 |

The tool checked every tick from 16 camera positions. 400 is the engine's wall; 300 is our own limit, and the sheet script stops above it. Worst case, 12 at once: 12 x 289 = 3,468 quads, 13,872 vertices a frame. Server: 1 packet each, no entities. Cosmic Barrage needs its targets in the packet. "Fewer particles" is kept as fewer, not none: a handful of solid pieces each, no particle engine. Meteors are now five instead of seven, bigger.

**Owner's choice at the port:** the kit deals its damage in one moment. In the pictures the first arrow lands at tick 19 and the first meteor at tick 33. Either the hit is delayed to those ticks (a rule change on the server) or the gather is shortened. Rift Step has the same question: today the dash is immediate, the picture needs 9 ticks.

## 3. Every other move and its effect family

Written designs only: no effect file and no render yet.

| Move | Effect family (one main shape each) | Quads |
|---|---|---|
| Dark Star Arrow (line 24, wither) | **The lance**: one man-long black arrow; its shell peels off in four plates as it flies and stays in the lane as splinters | 140 |
| Star Shot (line 24) | **The spark**: one small bright arrow, a row of three tiny stars that wink out behind it. The plainest move, for the shortest cooldown | 50 |
| Triple Constellation (up to 3 foes) | **The triangle**: three arrows; where they strike, thick lines join the foes to a standing triangle that snaps shut | 150 |
| Void Net (radius 6, snare) | **The net**: a round web of square void-threads with star knots falls and pegs itself down with eight gold hooks | 160 |
| Singularity Arrow (radius 5, pull) | **The folding cage**: an eight-sided cage of violet bars opens on impact and folds inward to a point | 150 |
| Event Horizon (radius 8, pull, ultimate) | **The eclipse**: a black ball, a tilted broad gold ring turning round it, blocks of dark stone falling in on spirals, then it swallows its own ring | 300 |
| Star-Eater Arrow (line 24, ultimate) | **The jaws**: a wide lance whose head is four black jaws round a captured bright star; at the end they bite shut and it bursts | 280 |
| Far-Seeing Eye, Cosmic Sight | a small star with four rays over each marked foe | 22 per foe, at most 7 foes |
| Void Cloak | the stars in the cloak lining brighten when she is hit | 0, glow mask |
| Marksman's Calm | the bow's string and star brighten while she draws | 0, glow mask |
| Starlight Steps | one small star under each step, gone in 8 ticks | 44 |
| Night's Cover | her open eye glows in the dark | 0, glow mask |
| Rift Drag | two short tears at the edge of the 6 block ring, only while a foe is slowed | 40 |
| Starlit Dominion | one of the four floating arrows lights up with each heal | 0, glow mask |

## 4. Steps to port after the owner's yes

1. **Setting first:** a client setting that brings back the old skin, armour and effects. Keep the old files; the new ones get their own names. `gacha_armour/void_fletcher.geo.json` is being edited by someone else: agree with them first.
2. **Skin:** `look/void_fletcher.png` to `textures/entity/gacha/`. She is already in `IDS` and `SLIM`.
3. **Pieces, two routes.** Today's loader reads only its own bone names. `look/*_flat.geo.json` holds the same cubes on those bones and works without new Java, but stiff. For motion use `look/*.geo.json` and teach the loader the `sway_*` and `float_*` bones.
4. **Java, new:** glow pass for the three `_glow.png`, the sway table above, `PlayerLod` (no hair, cloak or arrows beyond 24 blocks, no glow beyond 64).
5. **Bow:** the four `weapon/nightfalls_reach*.txt` and two textures. The item, its engravings, its size row and its Better Combat file already exist. Then:
   - The scale in the `place` line is already right in these files (0.017823 = 1.2 blocks, 1.35 in the hand). Run `BowSizeTest`.
   - Add `void_fletcher` to `holdsOwnWeapon` and `holdGachaWeapon`. Leave the item's display values as they are, so the hand position stays.
   - Check that a follower really shows the three draw stages.
   - **Designed draw pose** (optional): a pose for this follower while she draws (body side on, arms as in `aim.json`) and one floating arrow moved to the string. Without it she uses the vanilla pose.
6. **Effects:** append `gem`, `face` and the unlit switch to `OrderMesh`, one new `VfxShape` at the end with the move in the seed, a layer that declares the true peaks (254, 289, 234). Then change the `.shape(...)` of the rows. Beyond 48 blocks draw one ring only.
7. **Tests and admin:** `GachaNpcSkinFilesTest`, `GachaBodyPartsFilesTest`, `BowSizeTest`, a quad-count test, a self-test, a command that plays each effect.
8. **A picture from the CI game client** before anyone calls it finished.

## 5. Checklist, honestly

Met in the offline pictures: outline (hood, one-sided hair, arrow fan), hand visible and closed round the grip, both limbs of the bow clear of bracer and hair at rest, skin check 0 FAIL, fixed head, hair at more than three angles, glow mask, cube and quad budgets, daylight, three moments per effect, thigh covered in the 45 degree walk check.

Open or weak:
- **Motion** is written down, not shown.
- **The hold** follows the item's display values as I read them from the code; it was not seen in the game.
- **In today's game pose** the upper limb still crosses the face from some angles and both fists meet. Only the designed pose solves that.
- **In the designed pose** the string stops about half a pixel short of the hand.
- **Violet shoulder from behind:** still partly covered by the feathers of the floating arrows. From the front and three-quarter it is clear.
- The lower end of the quiver crosses the hair stream when she turns her head far.
- At night the black cloak is close to the background; the gold hem and the stars carry the outline.
- Not compared with the other followers' reworks, which are not finished.

## 6. Rebuild

`python3 -B weapon/fit_bow.py`, `python3 -B look/make_look.py`, `python3 -B closeups.py` (all look sheets), and for each effect `python3 -B effects/sheet.py effects/<name>.py effects/<name>.png` (add `draft` for a quick one).
