# Void Fletcher (SSSR archer): look and ability effects, proposal

**Preview only. Nothing here is in the mod.** All pictures are offline renders from `_tool/preview.py`, not pictures from the game.
Sheets: `before_after.png`, `after_details.png`, `effects/cosmic_barrage.png`, `effects/rift_step.png`, `effects/meteor_constellation.png`.

## 1. The look

**Today, judged against STANDARD.md:** the colours (black, violet, gold, lilac), the violet eyes, the violet shoulder and the quiver are good. It falls short on: hair that is a bare box, no hood, no cloak, no star, no light, no bow of her own (the code gives her the plain vanilla bow), and flat bands round the legs. The card shows a hooded archer in a torn, star-lined cloak with silver hair streaming out and one eye covered.

| Piece | Kept or new | What it is | Made with |
|---|---|---|---|
| Quiver | **kept** | lilac and black with gold ends and its three gold arrows, now slung across the back | script |
| Left shoulder | **kept** | violet with the black inset and the gold fin, gold edge added | script |
| Bracers | **kept** | gold frame, lilac and violet inlay, on both arms | script |
| Waist | **kept** | violet sash, gold and lilac buckle, violet skirt in front (now torn, gold hem) | script |
| Legs | **kept colours, new shape** | lilac plates with black windows, violet band, gold frames, black soles; now one thigh-high boot with a gold knee point and toe | script |
| Skin | new | the guide's fixed "charlotte" head with violet eyes, black corset, bare bow arm with straps, black sleeve. 32 colours | script (`skin_kit.py`) |
| Hood | new | black outside, violet star lining, gold pointed cowl, a long tip that falls back | script |
| Hair | new | fringe over her right eye, two long locks, a three-strand stream on her right only | script |
| Cloak | new | four torn panels of different length and angle, gold hem, night sky inside | script |
| Starlit quiver | new | four dark-star arrows float in a fan out of the old quiver. This is her outline | script |
| Bow: Nightfall's Reach | new version of the mod's own bow | tall black recurve, gold backs, a star in the riser, string of light, three draw stages | geometry scripted in the **Blender Python module**, colours painted by script |

"Script" means the rule 15 fallback: a Python script wrote the files. **Nothing was made in Blockbench and nothing was modelled by hand in the Blender app.**

The bow is not a design of this folder. It is copied from `weapons/gear_lower_ranks/` (see its sheet there). One change here: the white bead on the string of today's bow was missing, so `weapon/add_bead.py` puts it back in all four files. If that folder's bow changes, copy it again and run the script.

**How she holds it:** main (right) hand, on the grip, as she holds the vanilla bow today. Drawn at 1.35 blocks, the size `BowSize` gives this bow in the game.

**Numbers.** 60 cubes (limit for SSSR: 60). Bow 892 quads in the file (limit 2000). With the skin about 1,320 quads. Glow masks 92 of 4,331 painted pixels, about 2 %. Textures: skin 64 x 64, two of 128 x 128, bow 256 x 256.

**What moves while she stands still** (proposed, not animated in the preview):

| Bones | Motion | Angle or distance | Period |
|---|---|---|---|
| `float_arrow_0..3` | bob along their own shaft, one after the other | 0.6 pixel | 50 ticks |
| `sway_hair_r` | sways back and out | 5 degrees | 64 ticks |
| `sway_lock_l`, `sway_lock_r` | follow the head late | 3 degrees | 60 ticks |
| `sway_cloak_0..3` | breathe outward, each at its own phase | 3 to 6 degrees | 70, 80, 90, 76 ticks |
| `sway_peak`, `sway_drape`, `sway_skirt`, `sway_chain` | small swing | 2 to 6 degrees | 60 to 90 ticks |
| the eight splinters round the bow's star | the mesh's own `orbit` line | 1.5 degrees a tick | always |

### Left out
- **Black sleeve on the right (bow) arm:** replaced by bare skin with black straps, as on the card. The left arm keeps its sleeve.
- **Her second eye** is mostly under the fringe, as on the card. It is still painted.
- **The gold centre block of the old bow:** now two gold collars round a dark wrapped grip, so the hand closes on the grip. All its other parts are there.
- **From the older design sheet** (`npc_designs/void_fletcher`, never in the mod): the ring of loose shards and specks and the pointed ears.

Say so if any of these should come back.

## 2. The three designed effects

They share one kit (`effects/starlib.py`): her dark star, her arrow, her constellation line. Main shapes: **arc of arrows, tear in space, bow in the sky.**

| Move | Gather | Act | Break | Peak quads |
|---|---|---|---|---|
| **Cosmic Barrage** (strongest active of Starlit Quiver) | 0 to 12: eight arrows build themselves on an arc of constellation lines behind her and lean to their foes | 13 to 30: they leave one by one, two for each of up to four foes; the lines snap; each foe gets a dark star in a gold ring (the wither mark) | 35 to 46: the stars burst into splinters | 270 of 300 |
| **Rift Step** (movement, 8 blocks) | 0 to 8: a black lens opens in front of her, glass thorns lean in, a broken gold hoop turns round it | 9 to 14: she is gone; an arrow shoots along six star steps to a second tear | 14 to 27: she steps out in a burst, a ring shows the 1.5 block dazzle, the steps fall | 242 of 300 |
| **Meteor Constellation** (ultimate, reach 22, radius 8) | 0 to 23: seven stars light up as a great bow over the target and draw downward; glass thorns mark the real radius | 24 to 57: it looses, then seven dark meteors come down, each with a crown of thorns where it lands | 56 to 76: the bow breaks star by star, the thorns sink | 291 of 300 |

The tool checked every tick from 16 camera positions. "of 400" on the sheets is the engine's wall; 300 is our own limit. Worst case, 12 at once: 12 x 291 = 3,492 quads, 13,968 vertices a frame. Server: 1 packet each, no entities. Cosmic Barrage needs its targets in the packet. "Fewer particles" is kept as fewer, not none: a handful of solid splinters each, no particle engine.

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
   - **Fix the scale in the `place` line of all four files.** The new mesh is 1.87 blocks as written; `BowSize` only enlarges and never shrinks, so she would hold a 1.68 block bow, over the 1.5 limit. The scale must go from 0.027778 to about 0.0178 (1.2 blocks, like the other bows).
   - Add `void_fletcher` to `holdsOwnWeapon` and `holdGachaWeapon`. Leave the item's display values as they are, so the hand position stays.
   - Check that a follower really shows the three draw stages.
6. **Effects:** append `gem`, `face` and the unlit switch to `OrderMesh`, one new `VfxShape` at the end with the move in the seed, a layer that declares the true peaks (270, 242, 291). Then change the `.shape(...)` of the rows. Beyond 48 blocks draw one ring only.
7. **Tests and admin:** `GachaNpcSkinFilesTest`, `GachaBodyPartsFilesTest`, `BowSizeTest`, a quad-count test, a self-test, a command that plays each effect.
8. **A picture from the CI game client** before anyone calls it finished.

## 5. Checklist, honestly

Met: outline (hood, one-sided hair, arrow fan), skin check 0 FAIL, fixed head, hair at more than three angles, glow mask, cube and quad budgets, every colour and part of today's look except the list above, daylight, three moments per effect.

Open or weak:
- **Motion** is written down, not shown.
- **The hand** is set by hand in the tool. How the game places the bow, and the drawing arm, must be seen in the game.
- **Bow drawn, seen from the front:** the star in the riser glows over both hands at its brightest pulse. If that is too much, lower the first two numbers of the `glow` line.
- **Walk check at 45 degrees:** boots and skirt stay readable; the skirt does not follow the legs, so a thigh shows through its front at the widest step.
- The legs are the busiest part (lilac, violet and gold bands) because today's colours were kept there.
- At night the black cloak is close to the background; the gold hem and the stars carry the outline.
- Not compared with the other followers' reworks, which are not finished.

## 6. Rebuild

`python3 -B look/make_look.py`, `python3 -B weapon/add_bead.py`, `python3 -B ../_tool/preview.py look after.json after.png`, `python3 -B closeups.py`, and for each effect `python3 -B effects/sheet.py effects/<name>.py effects/<name>.png aim.json`.
