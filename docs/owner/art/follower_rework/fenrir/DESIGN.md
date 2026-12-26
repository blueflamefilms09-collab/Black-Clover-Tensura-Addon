# Fenrir (SUR, beast): look and effects, proposal

**Preview only. Nothing here is in the mod; the owner decides.** Every picture is an offline render, not a picture from the game.

| Sheet | Shows |
|---|---|
| `renders/look_before_after.png` | today above, proposal below, same scale |
| `renders/look_close.png` | face, left side, mane, chain and tail |
| `renders/look_swing_test.png` | arms and legs at 45 degrees, from the front, both sides and behind |
| `renders/look_hand.png` | the right hand with the Brokenbond, before and after, at the same angles |
| `renders/effect_ragnarok_hunt.png`, `effect_hunt_leap.png`, `effect_spectral_lunge.png` | four or five moments each, dusk and daylight; Hunt Leap also from above |

## 1. Today, against the standard

| Point | Today | Verdict |
|---|---|---|
| Outline | box head, two square ears; the card's great mane, open jaws, broken collar and torn chains are missing | fails |
| Face | calm, a small white snout | falls short of a snarling wolf |
| Tail | big, it wags, but climbs in steps | idea good, shape rebuilt |
| Colours, blue legs, cold marks, gold claws | good | kept |
| Armour | same on both sides, flat blocks | falls short |
| Glow | only on the weapon | fails |

## 2. The new look

- **Head:** jaws wide open under the eye line, dark mouth, white fangs, tongue; heavy brows, burning eyes in a dark mask; broad ears in three steps with pink inside and a dark back.
- **Mane:** a wheel of locks round the face, three rows behind that lie over each other, violet at the root and white at the end. It stops above the shoulder blades, so the gold back piece and the fur of the back show before the tail starts.
- **Gleipnir:** the crescent collar is snapped in two with a splinter in the gap. A ring on the left shoulder plate carries five links that really pass through each other and hang straight down; the last one is torn open with one hot end. This is the one-sided part.
- **Arms and legs:** one gold plate on each shoulder, black irons with a staple and two torn links on the wrists, gold claws, paws with toe claws.
- **Gold:** bright only on the broken collar and the claws. Plates in the middle steps; rims, cuffs, belt and chains in the two darkest.
- **Tail:** one plume of nine pieces that reach into each other, thin at the root, full in the middle, pointed at the end.
- **Weapon:** the Brokenbond from the weapon rework (`../weapons/veilbow_brokenbond`), unchanged. The sheets place old and new with the mod's own item numbers and grip rule, not by hand: the grip is in the fist in both.

| Number | Value | Limit |
|---|---|---|
| Cubes on the skin | 79 (47 parts, 32 armour) | 80 (SUR) |
| Colours in the skin | 36 | 25 to 60 |
| `skin_check.py --geo` | 0 FAIL | 0 FAIL |
| Glow mask, share of the pieces' texels | 0.4 % | 5 % |
| Brokenbond | 1977 quads | 2000 in the hands |
| `source/check.py`: loose pixels from 8 sides | none | none |
| `source/check.py`: moving pieces cutting into each other | 0.25 px at most (shoulder plate and one mane lock, arm at 45 degrees) | 0.3 px |

### What the shipped version has, and where it is now

| Shipped | Now |
|---|---|
| White fur on the upper arms, gold ring, cold marks on the right arm | kept and visible |
| Gold shoulder plates with white fur above | kept, now turned plates |
| Gold claws on both hands | kept, now three on each and longer; on the right hand the middle one starts below the haft, so nothing cuts through it |
| Black belt, cyan buckle, gold strip on the left hip | kept; the buckle is the same 2 x 2 px, turned to a diamond; the strip is now two chain links on a staple |
| Blue legs, black shin irons with a cyan stone, fur band, gold cuffs | kept |
| Two small links on the right ankle | kept as one larger link through the cuff |
| White ruff on the neck, dark mark on the forehead, pink ears | kept; the mark is doubled |
| Cold marks on the chest (6 px) | kept, 6 px, visible on both sides of the jaw; moved 1 px outwards |
| Cold marks on the collarbone, at the edge of the shoulders | on the skin, but mostly under collar, ruff and shoulder plates |

**Left out or changed (say so if you want any of it back):**
- **Cold marks on the collarbone:** still in the skin file, but the collar and the shoulder plates cover most of them. The marks on the chest are free again. If you want the collarbone marks too, the collar has to get narrower.
- The calm face is now a snarl, as on the card.
- Smooth navy hands and boots are now paws.
- Brokenbond: the chain no longer runs between hand and blade, and the crescent has one point instead of two. That is a decision of the weapon rework, see its `DESIGN.md`.

**Movement for the port** (written down only, no clip exists):

| Group | Turns about | Swing |
|---|---|---|
| tail (all of `x_body`) | 0, 12, 3.5 | exists today: `GachaTailSway` |
| shoulder chain (hangs on the left arm, so it can never cut through it) | 9.7, 20.4, 4.4 | 5 degrees, 2.2 s; it should also turn against the arm, so that it keeps hanging down when the arm is raised |
| back mane, three rows | 0, 30, 4 | 4 degrees, 2.8 s |
| wrist links | the wrist | 8 degrees, 1.4 s |
| jaw | 0, 23.4, -4.2 | opens 10 degrees more on howls |

## 3. The three main effects

His family is **the broken chain and the storm wolf**: oval gold links, each lying in the hole of the next, one always snapped with a hot end, and a wolf built of fur blocks (`effects/fn.py`: `link`, `chain`, `head`, `wolf`, `bolt`, `fang`).

| | Ragnarok Hunt (strongest active of the unique, the domain) | Hunt Leap (movement) | Spectral Fenrir Lunge (ultimate) |
|---|---|---|---|
| Main shape | one chain round the field with a clear gap where it broke, and the head of the storm wolf coming out of clouds that are his mane | the broken chain that flies after him and whips down; three furrows of torn earth with gold light in them | the whole storm wolf, running |
| Gather | 0 to 16: links rise one after the other on the real edge (12) | 0 to 8: he crouches in the shackle; a gold collar with teeth marks the prey | 0 to 15: the wolf stands at his right side and strains at two chains tied to stakes; gold bars show the real lane (24 long, 4 to each side) |
| Act | 16 to 57: the head turns after the prey and opens its jaws, one bolt per foe in turn, ice at its feet; the locks of cloud sway, the inner ones turn; solid snowflakes, never nearer than 6 blocks | 8 to 28: the leap; three gold claws come down and draw the cuts, the chain strikes along the middle one and slides off | 15 to 31: chains snap at the stakes, it gallops, lowers its head and bites shut at 29, with a crown of fangs round the prey |
| Break | 57 to 80: the head bursts, clouds tear in two and tumble, links spring off | 28 to 40: lips of earth slip apart and sink, light goes out, the chain vanishes | 31 to 48: the wolf bursts into its blocks, the chains drop |
| Peak quads | **297** | **223** | **296** |
| Quads at the pictures | 211 / 284 / 295 / 246 | 50 / 120 / 130 / 223 / 183 | 286 / 296 / 266 / 250 |
| Halos (2 quads each, in the peak) | 2 | 1 | 1 |

Limit: 300 (signature). Hunt Leap is over the 160 of a normal ability, so it needs the signature budget too. The numbers come from `sheet.py budget`, every tick from 12 sides; the sheets print the same peak. Four of him in the domain at once: about 1,190 quads, 4,750 vertices. No entities. Snow and sparks are few solid blocks inside the budget: fewer than before, not none.

**Against Winterfang's Hoarfrost Leap:** that one is claw marks of ice in the air and a giant ice paw. Fenrir's is the gold chain and brown, torn earth; no ice in it.

## 4. Every other move

Not built or rendered yet; quads are targets. No two moves share a main shape.

| Move | Effect family and main shape | Quads |
|---|---|---|
| Chain Lash (line, 8) | seven links run out in one wave from the Brokenbond; the crack at the end throws gold splinters | 110 |
| Rending Pounce (dash, 10) | four claw cuts, cold and curved, hang in the air one after the other and split lengthwise | 100 |
| Frost Howl (nova, 10) | a wall of ice needles races outward, all leaning away from him; it breaks from the front | 150 |
| Storm Fang (3 foes) | one pair of jaws of light snaps on the first foe, a bolt carries the next bite on | 130 |
| Gleipnir Snap (nova, 8) | his collar's two halves fly out as big gold crescents that spin against each other | 120 |
| Lightning Maw (line, 14) | a wolf's muzzle opens before him; a square, twisting core of light in a cage of bolts | 160 |
| Glacial Claw Swipe (cone, 7) | a giant ice paw sweeps across, three times, and leaves ice where it passed | 150 |
| Aurora Howl (buff, 12) | three folded curtains of cold colours made of thin bars; a small wolf mark over each ally helped | 150 |
| Fang Storm (nova, 4) | a tight funnel of tumbling teeth in three layers, each at its own speed | 160 |
| Gjallar Howl (nova, 12) | a great horn of ice and gold over him, two wide square-edged hoops leave it | 150 |
| Iron-Fang Bite (one foe) | black iron jaws with gold rivets shut like a trap; red-pink splinters fly back to him | 120 |
| Skoll's Chase (dash, 20) | a small sun-gold ball runs ahead, a wolf's shadow of ice blocks chases it along the path | 150 |
| Ice Spear Rain (6 foes) | six faceted spears rise behind his back like a fan, turn and leave one by one | 140 |
| Chain Web (3 foes) | gold stakes round each foe, chains cross over it and pull tight | 160 |
| Chain Snap Nova (nova, 12; ultimate) | one giant link closes round the field, cracks at four places and its bars fly outward | 260 |
| Fenrir Unleashed (buff, 8; ultimate) | opened shackles fall off him and every ally helped; two wind blades at the heels while the speed lasts | 60 each, 4 at most |
| Storm and Blizzard (12; second ultimate) | a leaning tower of cloud slabs; hail blocks fall inside it, the edge is a snow drift that grows | 280 |
| Ragnarok Bolts (8 foes; second ultimate) | a broken crown of cloud over each foe; one thick forked bolt each, one after the other | 30 each |
| World-Ending Howl (nova, 12; second ultimate) | the ground itself lifts in three waves of slabs away from his mouth; cracks glow cold | 280 |

| Passive | What is seen |
|---|---|
| Frost Mane, Hide of the Ancient, Giant's Hide, Unchained Hide, Twilight Pelt | only when hit: three to five fur-shaped ice plates flash on the struck side (24) |
| Shackle Fury | the wrist links glow stronger the more he is hurt (0 extra) |
| Storm Fur, Storm Heart | one short spark over the mane every 2 to 3 seconds (6) |
| Primal Senses | the vanilla glow outline stays (0 extra) |
| Unleashed Gait, Beast Instinct | while running: one paw print block per second step, gone in 10 ticks (12) |
| Broken Links | on a jump one loose link drops and vanishes (12) |
| Pack Authority | a small gold link turns over each ally healed (12 each) |
| Hungry Maw | two small jaws close at his chest on a heal, at most once in 2 seconds (16) |
| Winter's Hunter, Fang of Fimbul | the Brokenbond's own glow grows (0 extra) |
| Roar Aura | eight low teeth at ankle height on the real edge, 8 (40) |

## 5. Port, after the owner's yes

1. **Loader first.** `GachaBodyParts.build` turns cubes with the opposite sign round x and z compared with the preview tool. I read the code but did not test it in the game; the Gale Lancer and Winterfang designs report the same. If it is right, mane, tail and collar bend the wrong way until it is corrected for the new files, for example with a marker in the geo file.
2. **Look.** Copy skin, `_parts` and `_armour` from `model/` under new names; the old files stay behind a client setting (rules 2 and 25). The id is already in `GachaNpcLook.IDS`. Raise the limit of 24 cubes in `GachaBodyPartsFilesTest` (parts: 47). All bones are ones the loader reads, and `x_body` holds only the tail, so today's sway fits.
3. **To write in Java:** a glow pass for skin, parts and armour; bones of their own for the groups in section 2; levels of detail through `PlayerLod`.
4. **Armour as an item.** `gacha_armour/fenrir` is also the wearable Fenrir Bindings set. A new file changes the worn set too, unless the follower gets its own copy. Gold claws and belt stay in the armour file, as shipped. Someone else is working on those files, so compare first.
5. **Brokenbond.** Follow the port steps in `../weapons/veilbow_brokenbond/DESIGN.md`. Item, engravings and Better Combat file exist already.
6. **Effect shapes.** Append `face` with the unlit switch to `OrderMesh`; `fang`, `link`, `ear`, `bolt` and `wolf` are built from it and from `box` and `bar`. Append one shape at the end of `VfxShape` with the ability in the seed; one layer with `vertexBudget` 1200.
7. **Timing.** For the gather to be a real warning, hits must wait: 18 ticks (counted from the cast) for the landing, 29 for the bite. That changes the fight, so it is the owner's decision. Without it, cut the gather to 2 or 3 ticks.
8. **Length and place.** `KitEngine` sends line and dash effects for 14 ticks; these run 80, 40 and 48, so their packets need those lengths. Ragnarok Hunt gives 300 ticks of speed and slow: loop ticks 20 to 60 while it lasts. The leap needs an upward throw, and the furrows must follow the real landing place.
9. **Marks.** Ragnarok Hunt and Hunt Leap need the foes' positions: send at most 6 entity ids in the same packet.
10. **Also:** old effects behind a setting, a quad-count test, file tests, a self-test, an admin way to trigger each effect, a picture from the CI game client.

## 6. Checklist, honestly

- **Look, met:** outline, mane at many angles, one-sided chain, one emblem, glow, weapon in the fist.
- **Look, open:** movement is only described. From the side the end faces of tail and mane still show as fine steps: they are boxes. The follower loader has one group per limb, so the shoulder chain is stiff on the arm until it gets a bone of its own; with the arm raised in a blow it would stick out with it.
- **Swing test:** at 45 degrees nothing cuts deeper than 0.25 px; the left side is now in the sheet. With the arm back and the tail swung fully to the same side, 0.4 px are left between chain and tail.
- **Effects, met:** solids only, at least four layers and three speeds, readable in daylight, all at or under 300 quads.
- **Effects, open:** two of the three are close to the limit (297 and 296 of 300), so nothing can be added to them. The great wolf covers foes for a few ticks as it runs through. The storm's head hangs on the side he looks to, so players behind him see its back. At the landing the chain of Hunt Leap crosses the foe for a few ticks. The mod's effect buffer writes no depth, so where big blocks touch, one may be drawn over the other.
- **Not seen in a game**, not tested with shaders, fog, first person or several players.

## 7. What made it (rules 14 and 15)

- Skin, mane, jaws, tail, armour: **script-made (fallback)** with `skin_kit.py` (`source/build_look.py`). Not Blender, not Blockbench, no `.bbmodel`.
- Brokenbond: from the weapon rework; a script built it through Blender's Python module.
- Effects: Python shapes for the preview, to be rewritten as Java shapes.
- Rebuild everything: `sh source/run.sh` (about 2 to 3 minutes; `run.sh look` for the look alone).

**New:** mane, jaws, broken collar, torn chain, paws, glow mask, three effects. **Replaced if approved:** skin, parts, armour piece and three stock effects (old ones stay behind a setting). **Kept:** colours, marks, claws, belt, irons, tail idea, weapon item, kit numbers.

## 8. Third version (2026-12-26): face free, big weapon

- **Fur:** cheek fur starts behind the eye line; the mane is a collar behind the ears and shingles down the back. Every lock is solid blocks that narrow to a one-pixel tip (`mane_kit.tuft(..., solid=True)`), no cut-out blades. 168 cubes, about 900 quads without the weapon.
- **Weapon:** `weapon/brokenbond_greatfang` (538 quads, made in Blender's Python module by `weapon/make_greatfang.py`): a fang-sabre 2.05 blocks long. It replaces the relic's Brokenbond in his hand only; `../weapons` and the players' relic are untouched. Numbers in sections 2, 6 and 7 above about cubes and the Brokenbond are those of the first version.
- **Hold:** the "weapons" list of `source/after.json`; `source/sheet.py` moves it 1 px outward into the middle of the fist. The arm carries less of the walk swing (0.3), and his three moves turn the sabre so that it never cuts the ground.
