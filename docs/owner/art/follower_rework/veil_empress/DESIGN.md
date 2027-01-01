# Veil-Dancer Empress (`veil_empress`, SUR archer): look and effects, PREVIEW

Waiting for the owner's yes. Nothing under `src/` was changed. Every picture is an **offline render from a script, not a picture from the game**.

| Look at | What it shows |
|---|---|
| `renders/look_before_after.png` | today above, proposal below, same scale, same pose |
| `renders/look_close.png` | face, crown and fan, skirt, bow in the hand, back, from above |
| `renders/look_drawn.png` | the bow at full draw |
| `renders/look_swing_test.png` | arms and legs swung 45 degrees |
| `renders/effect_*.png` | four moves, 3 moments each, at dusk and in daylight; the Garden and the Arrow Rain also have a close inset of her |

## 1. Judgement of the current look

`skin_check.py` passes and the ideas are right: black buns with rose bands, five-spike crown, fan, rose robe, gold obi, layered skirt, train. It falls short of the standard in five places:
the outline is a box with a square board behind the head; the hair is a flat plate, though the card has long black hair; there is **no veil** on a Veil-Dancer; the skirt is one straight tube; the lips sit directly under the
eyes and the gold turns olive in shadow. Nothing moves, nothing glows, and the shipped bow is a thin grey stick held with the string to the enemy.

## 2. The new look

- **Outline:** tall gold crown before a dark rose fan, two bent lace veils, a closed skirt in layers.
- **Crown:** the shipped two-pixel gold ring is back, with its five spikes and the jewel. It is the only solid gold in front.
- **Fan:** seven dark rose petals with gold only at the tips. Every second one leans 17 degrees back, the others 9 forward, so it has real depth from the side.
- **Hair and face:** a short parted fringe that leaves the lashes free, two locks that turn in over the chest, a black fall down the back with pearls. Buns, rose bands and beads stay. The pearl strands are solid again, pearl touching pearl, with a rose drop.
- **Veils:** each fall is three lengths at three angles (out over the bun, down, curling in at the hem), 4, 5 and 5 wide, with open work, a rose edge and a gold hem. They now end at the waist, not at the knee, so they stay clear of the train and mostly clear of the arms.
- **Robe:** one calm rose field and one gold lapel from shoulder to hip over the pearl bodice. Gold collar, obi with pearl clasp and a wine-purple cord that echoes the bow. The skirt is lined in the same purple.
- **Sleeves:** plain rose, one silver band, one gold border. One flared shoulder plate, as shipped. The lace fall lies close behind the arm.
- **Skirt:** the shipped three front layers are back (rose, pink, white), open over the right leg. The lace holes sit only in a repeating border at the hem. The hip rose with its pearl strings rides on the left leg's cloth.
- **Train:** pale rose with gold edge, now two halves that ride on the legs. The framed jewel hangs from the obi bow on its own short fall, above the lifted leg.
- **Skin:** the shipped one, copied. Changed: lips smaller, kept on the shipped row with a row of chin under them; iris dark wine over light wine-purple, near-black lash; a parting of skin between the eyes (four hair pixels of the fringe and two of the hat layer); lighter blush; trousers in the set's own silver.
- **Bow:** the proposed Veilbow from `../weapons/veilbow_brokenbond/`, not redesigned here. It is placed through the mod's own item display values and grip rule, so it sits in the same hand and spot as the shipped one. It has its own approval; if it is refused, the shipped bow fits this look too.

| | Today | Proposal | Limit |
|---|---|---|---|
| Cubes on top of the skin | 33 | 77 (24 parts, 53 armour) | 80 |
| Skin colours | 33 | 38 | 25 to 60 |
| Textures | skin, 2 x 128 | skin, 2 x 128, 1 glow mask | same |
| Glow | none | 26 of about 5500 painted pixels: crown, fan and train jewel, strand and string drops | 5 % |
| Bow | 294 quads | 2354 as drawn at rest (mesh file 2282) | 2000: **over**, see section 7 |

**Moving groups** (`model/moving_groups.json` has cubes, angle and speed): front locks, hair fall, pearl strands, fan, crown veil, obi bow, jewel fall, pearl strings, both skirt sides, both train halves, both arm veils. The previews are still pictures; none of this motion was animated.

### Left out or changed against the shipped version (please say if you want any of it back)
- **Left out:** the gold borders down the long sides of the sleeves. They made the arms a checker; one gold border at the wrist stays.
- **Left out:** the pink and dark steps beside the gold lapel, for the same reason. The colours are still in the skirt and the fan.
- The square board behind the head is now the fan. Colours and jewel are the same.
- The framed jewel is a little smaller and hangs higher than in the shipped train, because a foot must pass under it.
- Olive gold is now warm gold. Blue-grey trousers are now silver.
- Bow: see "Left out or changed" in the Veilbow's own `DESIGN.md`.

## 3. The four designed effects

Her material is **sheer silk with a thin lace or gold thread**, plus thick folded petals, pearls and light. Only the small loose petals are thin plates.

| Move | Gather, act, break | Shows | Peak quads |
|---|---|---|---|
| **Palace Garden of Veils** (strongest active of her uniques, domain) `palace_garden.py` | six silk-wrapped columns with a pearl collar and her crown as capital rise; curtains swing between them under a thick crescent moon with grey seas, three great roses open; the columns break and tip outwards faster and faster, then go up in petals; only the cloth flies | the columns stand 11.6 blocks out, just inside the reach of 12 | 298 of 300 |
| **Veil Step** (movement) `veil_step.py` | her veil rises round her; she is gone and it keeps standing with crown, rose hem and two tails, two ribbons draw her way; it sinks to a heap of silk with the crown on top, ribbon loops close round the foes' feet | way, exit, who is slowed | 160 of 160 |
| **Petal Arrow Rain** (ultimate: Ten Thousand Petal Arrows) `petal_arrow_rain.py` | petals of light run to the nock while six large buds mark the circle; one arrow opens the full moon like a flower; three dense volleys of thick petal arrows with gold heads fall, cupped blossoms with a pearl heart open where they land; the moon's folded petals peel off one after another | the ring of buds stands before the first arrow falls; each volley covers one part of the field | 295 of 300 |
| **Veil of Light** (ultimate defence: Veil of the Moonlit Empress) `veil_of_light.py` | folded veils rise out of a rose calyx and close to a bud; they open round her as a flower; a ribbon runs to the ally and closes round the rim of the ally's own six-petal flower; every veil parts into two long curling ribbons | who is protected | 298 of 300 with **one** ally |

- Peaks come from `effects/check_budget.py`: 24 viewpoints, every half tick. No effect uses more than 3 halos.
- Shown lengths are 100, 40, 84 and 70 ticks. In the game the middle part of the Garden is held 300 ticks and of the Veil of Light 120.
- The full moon belongs to the Arrow Rain only; the Garden has the crescent.
- Against the first draft the Garden has six columns instead of eight and fewer loose petals. That paid for the crowns, wraps and larger roses.
- The three volleys fall on three parts of the circle, not on all of it at once. If the server hits the whole circle at every beat, say so and the volleys are spread wider.
- The bud covers her for about 10 ticks, but it is see-through.
- The Veil of Light is full with one ally. Every further ally gets one thin ring (about 12 quads), and then the end needs fewer ribbon lengths.
- Grey figures are stand-ins: foes, and in the Veil of Light an ally.

## 4. Every other move and its family

Five families, so nothing is a recolour of a stock shape. Each move has its own main shape. These are plans, **not modelled or rendered yet**.

| Move | Family | Main shape | Quads |
|---|---|---|---|
| Petal Shot (extra) | petal arrows | five needles in a fan, each sheds two petals | 60 |
| Pearl Mirror (extra) | pearl and glass | thick round mirror with a pearl frame that tips to the blow; breaks in five shards | 120 |
| Rosebloom Heal (extra) | roses | one big rose opens under each healed ally and sends up its petals | 120 |
| Light-Woven Volley | petal arrows | a loom of crossed light threads over the target; its threads fall as arrows | 160 |
| Rose Thorn Snare | roses | arrow strikes, thorn vines of short bars climb and lock at knee height | 130 |
| Silver Veil Dance | silk | one long silver ribbon drawn in a circle by her path, its edge cuts | 120 |
| Moonbeam Arrow | moonlight | a crescent that flies point first with a straight beam behind it | 110 |
| Pearl Rain | pearl and glass | six pearls on short curved tails, each home on a foe and burst in droplets | 130 |
| Mirror Lake | pearl and glass | flat low plates of water that tilt like ripples, two rings run out | 160 |
| Veil Cage | silk | four ribbons cross into a lantern round the foe and tighten | 140 |
| Rain of Blossoms | roses | whole blossoms spin down like tops and cut where they land | 160 |
| Dancing Arrow | petal arrows | one arrow whose ribbon ties foe to foe in a zigzag | 100 |
| Silver Gale | silk | three rolling waves of cloth, one behind the other, in the cone | 150 |
| Crown Mirage | pearl and glass | three hollow crowns with a short veil under each run beside her | 150 |
| Full Moon Draw | moonlight | the bow's own full circle flies as a moon ring down the 5-block lane | 260 |
| Petal Storm | roses | a tall two-way spiral of petals that opens from her outwards | 280 |
| Moonlit Mending | moonlight | a crescent cradle rocks over each ally and pours thin threads of light | 220 |
| Empress Stun | silk | her crown, large, drops as a ring of five spikes and rings like a bell | 240 |

Passives keep no large effect. Petal Trail: at most 6 petals while she walks. Hundred-Veil: one short lace band where a blow is turned. All others: nothing drawn.

## 5. How it was made (rules 14 and 15)

- **Skin, hair, crown, robe, skirt: script-made (fallback)**, `source/build_look.py` with `npc_skin_guide/tools/skin_kit.py`. Not Blockbench, not Blender, not painted by hand. The skin is the shipped file with scripted pixel changes.
- **Veilbow:** the preview mesh of the weapon lane, scripted in headless Blender there. Nothing was modelled in Blender for this folder.
- **Effects:** Python drafts of future Java shapes (`OrderMesh` names).
- **Bow in hand:** `source/sheet.py` runs the shared tool unchanged and adds the bow placement, close-ups and stand-ins. It also thins the ground haze in memory.
- Rebuild: `sh source/run.sh` (add `look` to leave the effects out), then `python3 -B effects/check_budget.py` and `python3 -B source/clip_check.py` (which cube of one limb goes through a cube of another, at rest and at both 45 degree swings).

## 6. Port steps (only after the owner's yes)

1. **Keep the old look:** store today's five files under classic names and add a client setting that brings them back. The same for the old effect shapes (rules 2, 25).
2. Copy `model/veil_empress.png`, `_parts` and `_armour` files to the paths in `STANDARD.md` section 8. `model/*_parts.geo.json` only uses the bone `x_head` and the armour file only `armor*` bones, all read by `GachaBodyParts`.
3. **Armour item check:** the robe set is also worn piece by piece (`GachaBodyParts.armourPiece`). The skirt was part of the chest piece and moves to the leggings; the train halves go with it, obi, bow and framed jewel stay on the chest. Redo the item icons.
4. Java additions: a glow pass for the armour texture, sway for the groups in `moving_groups.json` and levels of detail (`PlayerLod`: beyond 24 blocks no lace or hair cubes, beyond 64 no glow). Lace is cut-out pixels, so the render type stays.
5. `GachaBodyPartsFilesTest` allows 24 part cubes and 40 armour cubes. The parts fit (24); the armour has 53, so that limit and the comment in `GachaBodyParts` must be raised. Read, not run.
6. Veilbow: follow its own port list, after its own yes.
7. Effects: append `face`, `gem` and the unlit switch to `OrderMesh`, add `leaf`, `bloom`, `panel` and `rim` from `effects/silk_shapes.py`, one new `VfxShape` at the end with the move in the seed, one layer class with the true peaks as its budget. Then the rows of
   `KitRowsSur.veilEmpress()` name the new shape: `veil_palace_garden`, `veil_veil_step`, `veil_petal_arrow_rain`, `veil_veil_of_light`.
8. Hold the middle part for as long as the server effect lasts. One packet at the start is enough, two for the Garden and the ultimates.
9. Tests: `GachaNpcSkinFilesTest`, `GachaBodyPartsFilesTest`, a quad-count test, `skill.admin` self-test; an admin way to fire each effect; version, changelog and a client picture from CI.

**Worst case:** 72 skin + 462 cube + about 2350 bow quads = about 2,900 quads for one Empress close up, 300 for her effect. No particles, entities, sounds or ticks were added; her loose petals are part of these numbers (at most 8 at once).

## 7. Honest limits

- Never seen in the game. Fan, veils and train were not tested with a cape, another helmet, sitting or sleeping.
- At both 45 degree strides no foot or trouser goes through train, jewel or skirt any more. `clip_check.py` still finds small overlaps: the lower edge of the bow loops touches the top of the train (6 % of a loop); an arm swung back brushes a bow loop (12 %), the hem of a crown veil (7 %) and one hair strand (13 %); at rest the arm lace touches the side of the skirt with one corner (12 %).
- The gold sliver in the right front lock was the far wall of the lock seen through its cut-out tip; it is fixed on all sides. The dark lines at the left strand came from the strand and the lock standing in each other; they are now apart.
- **For the weapon lane:** on her the Veilbow's hot pink glow is the loudest thing on the sheet. Please make the glow calmer and bring the mesh under 2000 quads (2354 as drawn). Grip, hand and shape are right and should stay.
- The new bow has no low-detail mesh.
- In first person and while drawing, both sleeves meet in front of her face; that is the game's own bow pose.
- The large areas (24 blocks) make her small on two sheets, so each has a close inset of the same moment.
- Veils and moon in the Garden are solid shapes in painter's order: where a veil passes a column, the wrong one can be on top for a moment.
