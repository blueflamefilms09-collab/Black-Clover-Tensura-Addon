# Sparkwright Apprentice (SR mage): look and Spark Gauntlets, proposal

**Preview only. Nothing here is in the mod.** All pictures are offline renders (`_tool/preview.py`), not pictures from the game: `look_before_after.png`, `look_details.png`, `weapon.png`.

## What comes from the card
- Wild copper-orange mane that stands up and back from the head, a small tail over their left shoulder tied with a dark blue band.
- Goggles pushed up on the forehead, one cup higher than the other, blue glass. Sly amber eyes, the wide grin with dark corners, soot on their left cheek.
- Royal blue coat with copper piping, tall open collar (two wings), short shoulder capes, three clasps on their left side, long tails. White rolled sleeves.
- Canvas apron with burn marks, leather straps, belt with buckle, pocket with steel dividers and a brass tube.
- The strong idea: two big copper and brass gauntlets with a wool roll at the arm, a round vent and jointed fingers, the right one above and the left one below a crackling orange-white ball.
- **The coil towers:** on the card a coil tower with a wide ring stands behind them as scenery. The roster makes coils on the back their own mark, so they now wear two slim little Tesla coils: a post 2 pixels thick wound with copper, one pixel per winding, and a small stepped steel ball (3 pixels) on top, both rooted in a riveted copper pack. An earlier version was 4 pixels thick with a 7 pixel ring and looked like cannon tubes. They lean out past the mane and are seen from the front, side and back.
- The card's own coil with the bent pipe still hangs on the right hip.

## Colours
Coat 161d4c to 6d8cdc, copper 6a3018 to ffd29e, hair 6e2416 to ffb066, canvas and leather browns, white shirt and wool. The ball (f07c22 to fffbe6) and the blue goggle glass are the bright spots. The skin has 51 colours.

## Numbers and tools

| Part | Size | Made with |
|---|---|---|
| Skin 64 x 64, the guide's "folgen" head, face repainted | base skin | script (`skin_kit.py`) |
| Hair, goggles, tied tail | 28 cubes | script |
| Coat, collar, apron, tools, hip coil, pack with two towers | 27 cubes, **55 together** (limit 55) | script |
| Gauntlets and spark | **1,426 quads** (limit 1,500) | **geometry made in Blender 5.3 through its Python module**, `.blend` kept; pixels painted by script |

"Script" is the rule 15 fallback. Nothing was made in Blockbench and nobody modelled by hand in the Blender window. `skin_check.py` with `--geo`: 0 FAIL. Glow on the pieces: 4 pixels (goggle glint). The rest of the light is the spark.

## How they are worn and how it moves
Each glove is modelled on the arm itself, so it closes round the fist. The palms are turned to the ball by calculation from the pose. The ball belongs to the right gauntlet: the ball and its cage of lightning turn in opposite directions. Ten moving groups of hair and cloth and the idle stance are in `source/groups.txt`. A trial run of `tools/followers/bake_looks.py` into a temporary folder read everything without special code (20 groups, 71 KB); its result was not looked at in the game.

## Weak points, honestly
- Only seen in offline renders. Glow and motion in the game can differ.
- Ball and sparks fit this pose. With hanging arms the sparks of the left hand end in the air, and an attack that parts the hands leaves the ball at the right one. Such moves should keep both hands together. The arms do not swing while walking (`L` line in `groups.txt`).
- From their right side the raised right hand hides half of the ball. The front and their left show it best, so the three-quarter picture is taken from their left.
- The hands cover most of the apron and the clasps in the normal pose; see `look_details.png`.
- To make room for the towers the mane lost some locks at the sides and behind: it is wild at the top, calmer beside the ears. The loop of the ribbon and the back of the collar are gone too.
- The towers are stiff and part of the body. If an arm swings 45 degrees back, the glove can touch the foot of the tower. The caps are plain steel and give no light.
- The dividers are only three pixels wide and read as a tool, not clearly as dividers. The belt coil can look like a lantern from far away.
- At a 45 degree step the knee comes through the apron, because the cloth is stiff in the preview; the apron group follows the stride in the game.
- 55 cubes and 1,426 quads leave almost no room for more.

Rebuild: `python3 -B source/build_look.py`, `<python with bpy> -B weapon/make_gauntlets.py` (also writes `source/after.json`), `python3 -B source/sheets.py`.
