# Frostweaver (SSR mage): look and snowflake loom, proposal

**Preview only. Nothing here is in the mod.** All pictures are offline renders made with `_tool/preview.py`, not pictures from the game.
Pictures: `look_before_after.png`, `look_details.png`, `weapon.png`.

## What comes from the card
A crown of seven ice needles on a band of ice; very long pale blue hair parted in the middle and a braid on their left; calm violet eyes; a big mantle of white fur; a high violet collar with a gold edge and a brooch; wide sleeves with violet lining; a gold belt clasp with a crystal; one hand above and one hand beside a huge snowflake, both to be seen from the front, with threads of ice from the fingers.

**From the roster, not the card:** the robe is white with ice violet (on the card it is dark plum; dark violet and gold already belong to Hollow Star and Void Fletcher). The hair ends in icicles and the cape is woven of frost threads. The dark plum stays as the middle of the robe and as lining, the gold only as thin edges.

**Left out:** the loose strand on the forehead (it hung between the eyes), the hanging chains with crystals (tried; they looked like loose squares over the skirt), hair flying out sideways (tried twice; it read as a second pair of arms), the eight points of the brooch (now one gold diamond).

## Colours
White fur and coat `dedaf0` to `fcfbff`, ice violet `7d6cc4` to `d0c7f8`, deep violet `2c1c50` to `7354b8`, frozen blue hair `547499` to `eef9fd`, a little pale gold.

## Numbers and tools
| Part | Size | Made with |
|---|---|---|
| Skin 64 x 64, the guide's "folgen" head, face repainted by hand | base skin | script (`skin_kit.py`) |
| Crown 15, hair 19, earring 1, fur mantle 10, thread cape 5 | 50 cubes | script |
| Collar, brooch, belt, clasp, robe, sleeves | 15 cubes; **65 together** (limit 65) | script |
| Glow (light facets of crown, icicles, cape ends, crystals) | 5.0 % of the painted pixels of the cubes | script |
| Snowflake loom | **1290 quads** (limit 1500), 1.04 blocks high | **geometry made in Blender 5.3 through its Python module** (`weapon/make_loom.py`, `.blend` kept), colours painted by script |

"Script" is the rule 15 fallback. Nothing was made in Blockbench, and nobody modelled by hand in the Blender window. `skin_check.py` with `--geo`: 0 FAIL.

## The loom in the hands
It is meant to float: the flake stands upright about two pixels in front of the finger tips, tied to each hand by four threads that start at the fingers. Six rays with spear crystals, two pairs of side needles on each ray, a violet inner star, two rounds of woven thread, a bright heart, and two small stars that turn slowly against each other. No other follower has a flat star shape in the hands. `source/hold.py` holds the pose and computes `after.json`; change the pose there, then run `make_loom.py` and `hold.py` again so the threads meet the fingers.

## What moves
See `source/groups.txt`: eleven groups (hair in two lengths, two side lengths, braid, earring, cape, three front cloths, coat back) plus the two turning stars. The line was tried with the mod's own `bake_looks.py` into a temporary folder and it bakes without special code.

## Weak points, honestly
- Only seen in offline renders. Light, glow and motion in the game can differ.
- **The loom belongs to the right arm.** The left threads only stay on the left hand while both arms move as one; attack poses need that rule too.
- The crown band and needles add about half a block of height.
- From the front the loom hides the belt and part of the chest, as on the card. The robe is best seen in the tile without it.
- The raised right hand points at the viewer, so from the front it is a plain block inside the sleeve. Single fingers cannot be shown on this body.
- From the side the fur is broad and rather flat; the tufts show mostly at the lower edge.
- The back of the coat is almost hidden behind hair and cape.
- At 45 degree strides the legs come out between the front cloths, because the cloth is stiff in the preview; in the game the front cloths follow the legs (see the groups).
- 65 cubes leaves no room for more.
