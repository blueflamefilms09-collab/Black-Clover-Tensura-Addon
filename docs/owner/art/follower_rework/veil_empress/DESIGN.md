# Veil-Dancer Empress (`veil_empress`, SUR archer): look and effects, PREVIEW

Waiting for the owner's yes. Nothing under `src/` was changed. Every picture is an **offline render from a script, not a picture from the game**.

| Look at | What it shows |
|---|---|
| `renders/look_before_after.png` | today above, proposal below, same scale, same pose |
| `renders/look_close.png` | face, crown and fan, skirt, bow in the hand, back, from above |
| `renders/look_drawn.png` | the bow at full draw |
| `renders/look_swing_test.png` | arms and legs swung 45 degrees |
| `renders/effect_*.png` | four moves, 3 moments each, at dusk and in daylight |

## 1. Judgement of the current look

`skin_check.py` passes and the ideas are right: black buns with rose bands, five-spike crown, fan, rose robe, gold obi, layered skirt, train. It falls short of the standard in five places:
the outline is a box with a square board behind the head; the hair is a flat plate, though the card has long black hair; there is **no veil** on a Veil-Dancer; the skirt is one straight tube; the lips sit directly under the
eyes and the gold turns olive in shadow. Nothing moves, nothing glows, and the shipped bow is a thin grey stick held with the string to the enemy.

## 2. The new look

- **Outline:** open fan, tall crown, two long lace veils falling wide of the hair, flared skirt.
- **Head:** parted fringe, two long locks, a four-strand black fall to the waist with pearls. The crown keeps its five spikes, now slim with pearl tips, on a thin band. The fan is seven gold and rose petals round the jewel. The
  buns, rose bands and pearl strands stay. New from the card: a rose on her right bun (the one thing on one side) and the crown veil.
- **Body:** the crossed rose robe now opens on the pearl bodice that was hidden in the skin. Collar, obi with pearl clasp and obi bow are kept. New from the card: hip rose and hanging jewel strings.
- **Skirt:** rose silk with a gold hem, a shorter layer of white lace over it, open over the right leg. The panels ride on the legs. The train keeps its pale rose, gold edge and framed jewel, now in three falls.
- **Arms:** sleeves with gold border and silver band, two-tier shoulders, a lace fall. The cuff sits at the wrist, so the hand is free and really holds the bow.
- **Skin:** the shipped one, copied. Changed: lips one row lower and smaller, eyes with more contrast, no shadow line down the face, a lighter blush, trousers in the set's own silver instead of denim blue.
- **Bow:** the proposed Veilbow from `../weapons/veilbow_brokenbond/`, not redesigned here. It is placed through the mod's own item display values and grip rule, so it sits in the same hand and spot as the shipped one.
  It has its own approval; if it is refused, the shipped bow fits this look too.

| | Today | Proposal | Limit |
|---|---|---|---|
| Cubes on top of the skin | 33 | 78 (24 parts, 54 armour) | 80 |
| Skin colours | 33 | 39 | 25 to 60 |
| Textures | skin, 2 x 128 | skin, 2 x 128, 1 glow mask | same |
| Glow | none | 23 of 5367 painted pixels: crown jewel, fan jewel, train jewel, strand and belt drops | 5 % |
| Bow | 294 quads | 2354 as drawn at rest (mesh file 2282) | 2000: **over**, see section 7 |

**Moving groups** (`model/moving_groups.json` has cubes, angle and speed): front locks, hair fall, pearl strands, fan, crown veil, obi bow, belt pearls, both skirt sides, train, both arm veils. The previews are still pictures; none of this motion was animated.

### Left out or changed (please say if you want any of it back)
- The square board behind the head is now an open fan. Colours and jewel are the same.
- The full gold helmet ring under the spikes is now a thin band.
- Olive gold is now warm gold. Blue-grey trousers are now silver.
- The three stacked front panels were rose, pink and white. The front is now rose and white, with pink only in the hems and blossoms; the pink cloth is in the train and the bow tails.
- The pearl strands are single beads with a rose drop instead of a solid white bar.
- Bow: see "Left out or changed" in the Veilbow's own `DESIGN.md`.

## 3. The four designed effects

Her material is **sheer silk with a bright hem**, plus petals, pearls and light. Silk bands have a front, a back and two edges, so they hold from every side; only petals and small flower leaves are thin plates.

| Move | Gather, act, break | Shows | Peak quads |
|---|---|---|---|
| **Palace Garden of Veils** (strongest active of her uniques, domain) `palace_garden.py` | columns rise one after another; veils swing between them, the moon stands over the court, roses open; columns crack in two, veils let go on one side and fly up | the columns stand 11.6 blocks out, just inside the reach of 12 | 300 of 300 |
| **Veil Step** (movement) `veil_step.py` | veils wind up round her; she is gone and the empty veil keeps standing, two ribbons draw her way; the veil folds to the ground, ribbon loops close round the foes' feet | way, exit, who is slowed | 137 of 160 |
| **Petal Arrow Rain** (ultimate: Ten Thousand Petal Arrows) `petal_arrow_rain.py` | petals of light run to the nock while buds mark the circle; one arrow opens the moon like a flower and petal arrows rain, a blossom opens where each lands; the moon's petals come off and drift down | the ring of buds stands before the first arrow falls | 276 of 300 |
| **Veil of Light** (ultimate defence: Veil of the Moonlit Empress) `veil_of_light.py` | veils rise and close like a bud; they open and stand round her as a flower, a ribbon carries the same to an ally; they tear off length by length | who is protected: each ally has a small flower | 242 of 300 with **one** ally |

- Peaks come from `effects/check_budget.py`: 24 viewpoints, every half tick. No effect uses more than 3 halos.
- Shown lengths are 100, 40, 84 and 70 ticks. In the game the middle part of the Garden is held 300 ticks and of the Veil of Light 120.
- The bud covers her for about 10 ticks, but it is see-through.
- Every extra ally of the Veil of Light costs about 50 quads. Draw at most 2 ally flowers in full, further allies get one thin ring.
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
- Rebuild: `sh source/run.sh` (add `look` to leave the effects out), then `python3 -B effects/check_budget.py`.

## 6. Port steps (only after the owner's yes)

1. **Keep the old look:** store today's five files under classic names and add a client setting that brings them back. The same for the old effect shapes (rules 2, 25).
2. Copy `model/veil_empress.png`, `_parts` and `_armour` files to the paths in `STANDARD.md` section 8. `model/*_parts.geo.json` only uses the bone `x_head` and the armour file only `armor*` bones, all read by `GachaBodyParts`.
3. **Armour item check:** the robe set is also worn piece by piece (`GachaBodyParts.armourPiece`). The skirt was part of the chest piece and moves to the leggings; train and obi stay on the chest. Redo the item icons.
4. Java additions: a glow pass for the armour texture, sway for the groups in `moving_groups.json` and levels of detail (`PlayerLod`: beyond 24 blocks no lace or hair cubes, beyond 64 no glow). Lace is cut-out pixels, so the render type stays.
5. `GachaBodyPartsFilesTest` allows 24 part cubes and 40 armour cubes. The parts fit (24); the armour has 54, so that limit and the comment in `GachaBodyParts` must be raised. Read, not run.
6. Veilbow: follow its own port list, after its own yes.
7. Effects: append `face`, `gem` and the unlit switch to `OrderMesh`, add `silk` from `effects/silk_shapes.py`, one new `VfxShape` at the end with the move in the seed, one layer class with the true peaks as its budget. Then the rows of
   `KitRowsSur.veilEmpress()` name the new shape: `veil_palace_garden`, `veil_veil_step`, `veil_petal_arrow_rain`, `veil_veil_of_light`.
8. Hold the middle part for as long as the server effect lasts. One packet at the start is enough, two for the Garden and the ultimates.
9. Tests: `GachaNpcSkinFilesTest`, `GachaBodyPartsFilesTest`, a quad-count test, `skill.admin` self-test; an admin way to fire each effect; version, changelog and a client picture from CI.

**Worst case:** 72 skin + 468 cube + about 2350 bow quads = about 2,900 quads for one Empress close up, 300 for her effect. No particles, entities, sounds or ticks were added; her loose petals are part of these numbers (at most 14 at once).

## 7. Honest limits

- Never seen in the game. Fan, veils and train were not tested with a cape, another helmet, sitting or sleeping.
- At the far end of a 45 degree stride the back foot comes through the train, as `look_swing_test.png` shows. Port step 4 should let the train swing with the legs.
- The new bow is over the 2000 quad limit for weapons and has no low-detail mesh. Either cut it at the port or allow this one.
- In first person and while drawing, both sleeves meet in front of her face; that is the game's own bow pose.
- The large areas (24 blocks) make her small on two sheets. They show the true size.
- Veils and moon in the Garden are solid shapes in painter's order: where a veil passes a column, the wrong one can be on top for a moment.
