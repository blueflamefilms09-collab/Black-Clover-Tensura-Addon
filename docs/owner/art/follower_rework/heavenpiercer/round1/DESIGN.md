# Heavenpiercer (SUR archer): look, bow and signature move, proposal

**Preview only. Nothing here is in the mod.** All pictures are offline renders made with `_tool/preview.py`, not pictures from the game.
Pictures: `look_before_after.png`, `look_details.png`, `weapon.png`, `fx_breach_of_heaven.png`, `fx_breach_of_heaven.gif`. Skills: `KIT.md`.

## What comes from the card
Tanned bare chest with straps and a glowing gold crack; long wild red ponytail, high on the head, with a braid at the left; sharp gold eyes; a mantle of single feathers over both shoulders and the back; red and white coat tails with gold hems; gold belt with a star; dark bracers with gold; three floating crystals; the bow with golden wings for limbs, two eagle heads and an arrow of white light.
The broken sky of the signature move is my own idea, from their line "My arrow has pierced heaven."

**Not on the model:** the thin ring of light in the sky. It is scenery on the card, not something they wear.

## Colours
Reds 8e1a2f to c8323e, golds 8a5520 to ffdf86, tan skin, near-black leather, warm white cloth, pale ice-blue crystals that glow. The night blue and violet are only in the signature move.

## Numbers and tools

| Part | Size | Made with |
|---|---|---|
| Skin 64 x 64, the guide's fixed "folgen" head | base skin | script (`skin_kit.py`) |
| Hair, feather mantle, crystals | 53 cubes | script |
| Coat, belt, straps, bracers | 26 cubes; **79 together, limit 80** | script |
| Glow | 187 pixels, 3.5 % (chest crack, forehead star, cut crystals) | script |
| Bow "First Feather" with three draw stages | 1,250 quads at rest, 1,424 drawn (limit 2,000) | **geometry made in Blender 5.3 through its Python module**, colours painted by script |
| Breach of Heaven | at most 286 quads (limit 300), checked on every tick from 32 sides; 44 ticks | script |

"Script" is the rule 15 fallback: a Python script wrote the files. **Nothing was made in Blockbench, and nobody modelled by hand in the Blender window.** `skin_check.py` passes for the skin and both sets of pieces.

## The bow in the hand
The fist closes round the red grip at rest and drawn. At rest the string runs past the outside of the fist and touches neither bracer nor arm. Drawn, the arrow lies on top of the fist and beside the riser, as on a real bow, so it does not go through hand or forearm; the other hand holds the string at the height of the arrow. 1.65 blocks long in the hand. The drawn pose (side on, arm straight) is **designed here**. The game's own bow pose holds both fists together, so this pose needs new code.

## What moves (proposed; the preview pictures stand still)

| Group | Motion | Period in ticks |
|---|---|---|
| `sway_tail_root`, `sway_tail_mid` | ponytail swings 4 degrees, its lower half 7 degrees and 8 ticks later | 64 |
| `sway_curls`, `sway_braid`, `sway_earrings` | swing 6, 5 and 8 degrees | 46, 52, 30 |
| `sway_ruff` | neck and shoulder feathers open 4 degrees | 90 |
| `sway_mantle_low`, `sway_mantle_top` | back feathers lift 5 and 3 degrees, the top row 10 ticks earlier | 90 |
| `sway_wing_r`, `sway_wing_l` | arm feathers 6 degrees, the left 12 ticks later; they rise with the drawn bow | 90 |
| `float_shard_0`, `_1`, `_2` | crystals bob 1 pixel and turn 2 degrees a tick | 60, 69, 78 |
| `sway_lapel`, `sway_front`, `sway_coat`, `sway_coat_end`, `sway_chain` | cloth 3, 4, 4 and 8 degrees, chain 9 degrees | 70, 58 to 66, 76, 76, 40 |

## Breach of Heaven, step by step
- **Ticks 0 to 13, warning:** ten feathers of light fly into the arrow while two thick panes of night sky in jagged shards of different depth close across the lane, so foes see where it will go.
- **Tick 14, shot:** the arrow becomes an eagle with folded wings, goes through both panes and opens its wings behind them, level with the foe. The shards fly off with white-hot edges.
- **Tick 25, strike:** at the end of the lane the crack from their own chest opens as a tall four-armed star of light, with chunks of gold flying off.
- **Ticks 27 to 44, end:** the eagle comes apart from the wing tips inwards and the feathers fall.

## Weak points, honestly
- Only seen in offline renders. Glow, light and motion in the game can differ.
- 79 of 80 cubes: hardly any room for additions.
- The ponytail covers the middle of the feather mantle from straight behind.
- At rest the bow is turned so that the string clears the arm, so from exactly the right side it is only a line. The front and three-quarter views show the wing.
- The panes hide part of the view down the lane for about half a second before the shot. At 286 quads the move has no room for more.
- The strike star stands at the end of the lane, not on each foe that was hit on the way.
- Only the signature move has a finished effect; the other attacks have one line each.
