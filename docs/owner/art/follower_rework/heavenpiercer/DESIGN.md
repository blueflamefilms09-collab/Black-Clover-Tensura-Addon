# Heavenpiercer (SUR archer): look, bow and signature move, proposal

**Preview only. Nothing here is in the mod.** All pictures are offline renders made with `_tool/preview.py`, not pictures from the game.
Pictures: `look_before_after.png`, `look_details.png`, `face_variants.png`, `weapon.png`, `fx_breach_of_heaven.png`, `fx_breach_of_heaven.gif`. Skills: `KIT.md`.

## Round 2: what changed (the look before it is kept in `round1/`)
- **Feathers:** two rows on each shoulder and two down the back, all pointing out and down, wide and nearly plain. No feather stands up beside the face any more.
- **Chest:** free. One leather strap instead of two; the crack is a glowing jagged star in the exact middle.
- **Face:** narrow glowing gold eyes, a dark outer corner, dark red brows. Four faces were compared (`face_variants.png`), C was chosen. The fringe ends above the brows.
- **Ponytail:** four tapering locks and one loose curl, blown to their left, away from the bow, so the feathers on the back show.
- **Crystals:** each is a small diamond with a splinter under it, beside the shoulders and off the head.
- **Taken out, to calm the picture:** the gold weight at the belt, the gold plates on the bracers, the gold veins on the white cloth, the second strap.
- **Breach of Heaven:** see below.

## What comes from the card
Tanned bare chest with a strap and a glowing gold crack; long wild red ponytail, high on the head and blown to one side, with a braid at the left; sharp gold eyes under dark red brows; an ordered mantle of gold feathers over both shoulders and the back; white coat edges with red braid, red and white coat tails with gold hems; gold belt with a crystal; dark bracers with gold; floating crystals; the bow with golden wings for limbs, two eagle heads and an arrow of white light.
The broken sky of the signature move is my own idea, from their line "My arrow has pierced heaven."

**Not on the model:** the thin ring of light in the sky. It is scenery on the card, not something they wear.

## Colours
Reds 8e1a2f to c8323e, golds 8a5520 to ffdf86, tan skin, near-black leather, warm white cloth, pale ice-blue crystals that glow. The night blue and violet are only in the signature move.

## Numbers and tools

| Part | Size | Made with |
|---|---|---|
| Skin 64 x 64, the guide's "folgen" head, face and hair repainted by hand | base skin | script (`skin_kit.py`) |
| Hair, feather mantle, crystals, eye light | 63 cubes | script |
| Coat, belt, strap, crack, bracers | 25 cubes; **88 together** | script |
| Glow | 118 pixels, 2.2 % (eyes, chest crack, forehead star, cut crystals) | script |
| Bow "First Feather" with three draw stages | 1,250 quads at rest, 1,424 drawn (limit 2,000) | **geometry made in Blender 5.3 through its Python module**, colours painted by script |
| Breach of Heaven | at most 294 quads (limit 300), checked on every tick from 32 sides; 46 ticks | script |

**Why 88 cubes and not 80:** 95 were allowed for this look if needed. The extra ones are the many small locks of the ponytail (18) and the four feather rows (22 and two pads under them). With fewer the hair became heavy planks again and the rows had gaps.

"Script" is the rule 15 fallback: a Python script wrote the files. **Nothing was made in Blockbench, and nobody modelled by hand in the Blender window.** `skin_check.py` passes for the skin and both sets of pieces.

## The bow in the hand
The fist closes round the red grip at rest and drawn. At rest the string runs past the outside of the fist and touches neither bracer nor arm. Drawn, the arrow lies on top of the fist and beside the riser, as on a real bow, so it does not go through hand or forearm; the other hand holds the string at the height of the arrow. 1.65 blocks long in the hand. The drawn pose (side on, arm straight) is **designed here**. The game's own bow pose holds both fists together, so this pose needs new code.

## What moves (proposed; the preview pictures stand still)

| Group | Motion | Period in ticks |
|---|---|---|
| `sway_tail_root`, `sway_tail_mid` | ponytail swings 4 degrees, its outer half 7 degrees and 8 ticks later | 64 |
| `sway_curls`, `sway_braid`, `sway_earrings` | swing 6, 5 and 8 degrees | 46, 52, 30 |
| `sway_mantle_low`, `sway_mantle_top` | back feathers lift 5 and 3 degrees, the top row 10 ticks earlier | 90 |
| `sway_wing_r`, `sway_wing_l` | both shoulder rows 6 degrees, the left 12 ticks later; they rise with the drawn bow | 90 |
| `float_shard_0`, `_1`, `_2` | crystals bob 1 pixel and turn 2 degrees a tick | 60, 69, 78 |
| `sway_lapel`, `sway_front`, `sway_coat`, `sway_coat_end`, `sway_chain` | cloth 3, 4, 4 and 8 degrees, chain 9 degrees | 70, 58 to 66, 76, 76, 40 |

## Breach of Heaven, step by step
- **Ticks 0 to 13, warning:** ten feathers of light fly into the arrow while two thick panes of night sky in jagged shards of different depth close across the lane, so foes see where it will go.
- **Tick 14, shot:** the arrow becomes an eagle with folded wings, goes through both panes and opens its wings behind them, level with the foe. The shards fly straight outwards and are gone soon after the strike.
- **Tick 25, strike:** at the end of the lane the crack from their own chest opens as a star of light with six long white arms and four short gold ones, a star from every side. The eagle stays whole, grows, pulls up over the star and lifts its wings.
- **Ticks 34 to 46, end:** the wings open into one even wreath: twelve long and eight short feathers, all pointing outwards, fly apart together behind one ring of light.

## Weak points, honestly
- Only seen in offline renders. Glow, light and motion in the game can differ.
- With the bow low at rest, the bow's gold wing lies in front of the gold shoulder on that side: gold on gold, so from the front the right shoulder reads less clearly than the left. The rows are clearest from the back and the side.
- From the front the undersides of the ponytail are dark; its light side is seen from behind.
- The eyes are one pixel high. They are sharp up close; from far away they are a bright gold-white line.
- Leg swings of 45 degrees: the knee comes through between and over the front cloths, because the cloth is stiff in the preview (it was so before). In the game the front cloths must follow the leg. Arm swings of 45 degrees forward, back and sideways show no arm or feather cutting through chest or head; the lower shoulder feathers lie over the bracer.
- In the drawn pose the string hand covers the upper half of the chest crack.
- The front skirt still has many small gold corners.
- 88 cubes is over the usual 80, and the effect with 294 of 300 quads has no room for more.
- At rest the bow is turned so that the string clears the arm, so from exactly the right side it is only a line.
- The panes hide part of the view down the lane for about half a second before the shot. In the first ticks of the strike the eagle's head hides the star.
- The strike star stands at the end of the lane, not on each foe that was hit on the way.
- Only the signature move has a finished effect; the other attacks have one line each.
