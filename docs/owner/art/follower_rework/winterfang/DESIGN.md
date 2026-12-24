# Winterfang (UR, warrior): look and effects, proposal

**Preview only. Nothing here is in the mod; the owner decides.** Every picture is an offline render, not a picture from the game.

| Sheet | Shows |
|---|---|
| `renders/look_before_after.png` | today above, proposal A below, same scale |
| `renders/look_after_wolf.png` | proposal B, same outfit with the card's wolf face |
| `renders/look_close.png`, `look_close_wolf.png` | face, left side, mane and tail |
| `renders/look_swing_test.png` | arms and legs at 45 degrees |
| `renders/effect_white_hunt.png`, `effect_hoarfrost_leap.png`, `effect_maw_bite.png` | four moments each, dusk and daylight |

**Question for the owner: face A or face B?** A keeps the human face you approved. B follows the card (snout, tongue, white chest fur) and costs 2 cubes more.

## 1. Today, against the standard

| Point | Today | Verdict |
|---|---|---|
| Outline | box head with two ears; the card's great mane, braid and one-sided pelt are missing | fails |
| Hair | flat hat layer and one strip | fails |
| Tail | big, and it wags | good: kept, now nine blocks along a smooth curve, plus two tufts |
| Armour | same shape on both sides, plain blocks | falls short |
| Face, colours, rime marks | good | kept |
| Weapon | two Rimefang Daggers, already in the hands | kept, shown in the version of the weapon rework |
| Glow | only on the daggers | fails |
| Skin check | 0 FAIL | kept |

## 2. The new look

- **Head:** a mane in rows of locks from the brow to the shoulder blades, each at its own angle; tall ears; a braid with an ice bead on the right side.
- **Left shoulder:** the great pelt in three layers. **Right shoulder:** a stepped steel plate over a fur roll.
- **Body:** crossed straps with a steel ring, belt with an ice star, runes on the front cloth, a torn blue streamer on the back.
- **Arms and legs:** bracers with fur, leather and one steel plate; shin plates, fur boots with claws.
- **Daggers:** a copy of `../weapons/rimefang_orrery` for the renders. Port from that folder, not from here.

**Hold:** the hand is on the wrapped grip and the blade points forward, square to the arm. That is the angle of the mod's third-person item values (45 + 55 degrees), the same in both sheets. The preview tool sets it by hand, so the real grip must be checked in the game.

| Number | A | B | Limit |
|---|---|---|---|
| Cubes on the skin | 74 | 76 | 80 (UR) |
| Colours in the skin | 30 | 27 | 25 to 60 |
| `skin_check.py --geo` | 0 FAIL | 0 FAIL | 0 FAIL |
| Glow mask, share of the pieces' texels | 2.1 % | about the same | 5 % |
| Daggers, quads in the file | 2 x 462 | 2 x 462 | 2000 in the hands |

### What the shipped version has, and where it is now

| Shipped | Now |
|---|---|
| Fur with blue-grey flecks on both shoulders | on both; the right one lies under the steel plate and is smaller |
| Two ice crystals on the left shoulder | still there; three more on the right plate |
| Pink inside the ears, pink tie on the long hair tail | both kept |
| Brown leather, crossed straps, mid-blue cloth, tan skin | kept |
| Wide front cloth in the middle with cyan runes, ice buckle | kept; the buckle is now a star |
| Fur strip down the back | kept, moved from the right to the left, under the great pelt |
| Rime marks on right arm and right leg | kept; the leg marks are on the trousers |

**Left out:** the light border round the front cloth (the new cloth has a torn hem), and the bare thighs, which the shipped armour mostly hides. The box-shaped fur on the right shoulder is only a roll now. Say so if you want any of them back.

**Movement for the port** (written down only, no clip exists):

| Group | Turns about | Swing |
|---|---|---|
| tail (`x_body`, all of it) | 0, 12, 3.5 | exists today: `GachaTailSway` |
| back mane, three long locks | 0, 30, 5 | 4 degrees up and down, 2.6 s |
| braid | -5, 29, -4 | 6 degrees, 1.9 s |
| streamer | -3, 22, 3 | 7 degrees, 1.6 s, up to 25 when running |
| front cloth | 0, 11.6, -3 | 3 degrees; swings forward with the leading leg |

## 3. The three main effects

His family is **the fang**: one solid, curved, four-sided tooth, white at the tip and deep blue at the root (`effects/wf.py`, `fang`). Each effect builds a different part of the wolf out of it.

| | White Hunt (strongest active of the unique, the domain) | Hoarfrost Leap (movement) | Maw Bite (ultimate) |
|---|---|---|---|
| Main shape | the ring of jaws: 16 fangs curving inwards on the real edge (12) | a giant ice paw with four claws | the great wolf's head on its neck |
| Gather | 0 to 12: fangs come up one after the other, the snow crystal opens over him | 0 to 8: he crouches; the real landing ring (4) already shows on the far ground | 0 to 18: the ring on the real edge (8) stands, ears first, then the head rises with open jaws |
| Act | 12 to 64: three ice wolves run the ring, the crystal turns the other way, blocks of snow blow at three speeds, two small fangs mark every foe | 8 to 26: three claw marks hang in the air behind him, the paw stamps at 18, spikes jump up | 18 to 29: the head falls on the foe, the jaws shut at 23, a crown of fangs closes |
| Break | 64 to 80: wolves burst into blocks, fang tips fly inwards | 27 to 38: pads split one by one | 29 to 46: skull, snout, jaw and teeth fly apart |
| Peak quads | **296** | **198** | **279** |
| Quads at the four pictures | 140 / 275 / 274 / 278 | 85 / 149 / 171 / 130 | 191 / 233 / 270 / 278 |
| Halos (in the peak) | 2 | 2 | 2 |

Limit: 300 (signature). Hoarfrost Leap is over the 160 of a normal ability, so it needs the signature budget too. `source/budget.py` counts every tick from 12 sides and fails above 300 (the sheets print a slightly lower peak, because the tool looks from 4 sides). Four of him casting White Hunt at once: about 1,200 quads, 4,800 vertices. No particles, no entities: the snow is a few solid blocks inside the budget.

## 4. Every other move

Not built or rendered yet; quads are targets. No two moves share a main shape.

| Move | Effect family and main shape | Quads |
|---|---|---|
| Fang Rend (cone, 8) | two crescents as long as he is tall, with a jagged tooth edge, cross in an X, stop for 2 ticks and crack at the crossing | 120 |
| Howl of the White (cone, 9) | five open rings of ice blocks run out of his mouth, each wider and thinner, small shards tumble between them | 150 |
| Glacier Fang Slash (dash, 10) | a low ridge of ice, like a spine, breaks out of the ground along his path; the plates fall over to both sides | 150 |
| Frost Barrage (volley, 6 shards) | six long crystals stand up along his mane like hackles and leave one by one; each breaks in three on the hit | 130 |
| Blizzard Circle (control, 7) | three wide belts of snow blocks turn against each other at knee, chest and head height; the middle stays open so foes can be seen | 160 |
| Pounce Rend (one foe, three hits) | three sets of claws strike from three sides, one after the other; each leaves a four-line scar of ice in the air | 130 |
| Ice Prison (one foe) | six tall crystal plates close like a flower bud, cracks grow, the plates fall outwards | 140 |
| Pack Call (buff, 8) | he and every ally helped get a pair of ice wolf ears and a tail for 20 ticks, with one paw print block per step. The kit doc's two real wolves are not in the code today | 40 each, 4 at most |
| Eternal Frost (nova, 12; second ultimate) | the ground breaks into three rings of tilted ice floes that lift in a wave from the middle out | 260 |
| Winter's Judgement (line, 24; third ultimate) | a glacier wall in seven blocks slides forward, each block higher than the last, and breaks from the back | 280 |
| Frost Pelt, Fimbul Pelt (passive) | only when hit: three to five fur-shaped ice plates flash over the shoulder | 20 |
| Hunter's Nose (passive) | the vanilla glow outline stays | 0 extra |
| Snow Stride (passive) | while running: a paw print block under every second step, gone in 10 ticks | 12 |
| Pack Bond (passive) | one small tooth on a turning thread over each healed ally | 12 each |
| Frostbite Fangs, Bloodscent (passive) | the glow of the daggers grows stronger | 0 extra |
| Whiteout Veil (passive) | none; the breath is part of the idle look | 0 extra |
| Rime Counter (passive) | eight low fangs circle at ankle height at the real edge (5) | 40 |
| Maw's Hunger (passive) | two small jaws close at his chest on each heal, at most once in 2 seconds | 16 |

## 5. Port, after the owner's yes

1. **Loader first.** `GachaBodyParts.build` turns cubes with the opposite sign round x and z compared with the preview tool. The Gale Lancer design reports the same and checked it with matrices; I read the code but did not test it in the game. If it is right, mane, tail and pelt bend the wrong way until it is corrected for the new files (for example with a marker in the geo file).
2. **Look.** Copy skin, `_parts` and `_armour` from `model/` under new names, old files stay behind a client setting (rules 2 and 25). The id is already in `GachaNpcLook.IDS`. Raise the limit of 24 cubes in `GachaBodyPartsFilesTest` (parts: 36 or 38). The bones are the ones the loader reads, and `x_body` holds only the tail, so today's sway moves the tail and nothing else.
3. **To write in Java:** the glow pass for parts and armour, bones of their own for the groups in section 2, levels of detail through `PlayerLod`.
4. **Armour as an item.** `gacha_armour/winterfang` is also the Frost Hunter set. A new file changes the worn armour too, unless the follower gets its own copy. The owner decides. Those files are being worked on elsewhere, so compare first.
5. **Daggers.** Follow the port steps in `../weapons/rimefang_orrery/DESIGN.md`. Item, engravings and Better Combat file exist already.
6. **Effect shapes.** Append `face` with the unlit switch, `gem` and `fang` to `OrderMesh`; append one shape at the end of `VfxShape` with the ability in the seed; one layer with `vertexBudget` 1200. Leave out pieces that have shrunk below 0.05.
7. **Timing.** `KitEngine` deals the damage in the tick it sends the effect. For the gather to be a real warning, hits must wait: 23 ticks for Maw Bite, 18 for the landing. That changes the fight, so it is the owner's decision. Without it, cut the gather to 2 or 3 ticks.
8. **Length and place.** The engine sends DASH effects for 14 ticks and BURST and CONTROL for 30; these run 38, 46 and 80. White Hunt gives 300 ticks of speed and slow: loop ticks 20 to 60 while it lasts. Today's dash is a push along the ground, not an arc. The leap needs a small upward throw, and the paw must follow the real landing place.
9. **Marks.** White Hunt needs the marked foes' positions: send at most 8 entity ids in the same packet.
10. **Also:** old effects behind a setting, a quad-count test, file tests, a self-test, an admin way to trigger each effect, a picture from the CI game client.

## 6. Checklist, honestly

- **Look, met:** outline, mane in cubes at many angles, one-sided shoulders, colours, glow, face free, prop (braid bead, star), nothing of the shipped idea lost except the list above.
- **Look, open:** movement is only described. At the far end of a 45 degree swing the leading leg pushes through the front cloth. The cloth hangs from the body as in the shipped version; letting it swing with the leg solves it.
- **Effects, met:** solids only, at least four layers and three speeds, readable in daylight, all at or under 300 quads.
- **Effects, open:** the wolf's head covers the foe for about 8 ticks while it bites. White Hunt's wolves pass in front of the players inside the ring.
- **Not seen in a game**, not tested with shaders, fog, first person or several players.

## 7. What made it (rules 14 and 15)

- Skin, mane, tail, armour: **script-made (fallback)** with `skin_kit.py` (`source/build_look.py`). Not Blender, not Blockbench, no `.bbmodel`.
- Daggers: from the weapon rework; a script built them through Blender's Python module and painted the skin. I did not change them.
- Effects: Python shapes for the preview, to be rewritten as Java shapes.
- Rebuild everything: `sh source/run.sh`. Count quads: `python3 -B source/budget.py`.

**New:** mane, braid, steel shoulder, streamer, glow mask, wolf face (option B), three effects. **Replaced if approved:** skin, parts and armour piece (old ones stay behind a setting), three stock effects. **Kept:** face A's design, tail, colours, both daggers, kit numbers.
