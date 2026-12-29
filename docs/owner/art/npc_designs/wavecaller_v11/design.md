# Wavecaller Adept v11 - quality fine-tune (proposal, NOT wired)

Existing follower: `tidecaller` (card "Wavecaller Adept", SR), current model = `tidecaller10` (`tools/blockbench/gacha_characters.py`). v10 is KEPT untouched (rule 2); v11 is an upgrade of the same character (rule 5: REPLACEMENT of the look, if approved).
Previews: `before_*.png` (v10) / `after_*.png` (v11) / `before_after.png` (v10 on top, v11 below). Player-model human body, cube-built (Minecraft-like).

## What was kept
Face and skin, tall navy hat, navy robe layers, teal wave tabard, coral wing pads, black boots (same `x9_*` pieces, same hand-drawn pixels).

## What v11 adds (checked against the card)
- Long pale-blue hair: back mass, two side locks, fringe under the hat (v10 hid the hair).
- Pose: right hand reaching out (open palm, arm out), left hand holding the trident out at his side (v10 had both arms hanging).
- Cube-built coral-gold trident: coral-wrapped grip, gold rings, crossbar, barbed outer tines, cyan wave gem, gold pommel (matches `wavecaller_staff` item colours).
- Coral branches on the hat and both shoulders, pearl strings across the chest, shell clasp on a coral/gold belt, red tassels with gold knots, shell and pearl on the hat.
- Wide white trousers with teal wave cuffs (card), instead of v10's tight teal legs.
- 80 cubes (v10: 27). Sheet 256x256 (v10: 128x128).

## Cost if wired (rule 16, cap 450 MB)
One 256x256 PNG (about 10-20 KB) replacing the 128x128 one; no new mesh. Under 0.1 MB. Server/client cost: 80 cubes per follower vs 27; cap with the existing follower LOD/budget (about 3x the quads of v10 for a single follower; far followers should use the existing distance cull).

## Honest limits
- .bbmodel is script-written (`tools/blockbench/gacha_new/wavecaller_v11.py`, rule-15 fallback), previews rendered in real web Blockbench. Not hand-modelled in the app.
- Not seen in a game. The trident is part of the model here (the real item is the `wavecaller_staff` item model); when wired, either hide the cube trident or hide the item.
- Hat brim is still a flat slab, robe is still straight (cubes), tassels are small red blocks; open-palm hand is a plain player hand. Self-score: v10 5/10, v11 6.5/10.
