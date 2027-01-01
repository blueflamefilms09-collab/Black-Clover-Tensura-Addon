# Cherry Blossom wiring

## Figures and pictures
- Blender figures (models.py, run by build.sh): cherry_blossom_clone (the three clones), cherry_blossom_fan (Dance), cherry_blossom_tree (Grove).
  Files: assets/anime_multiverse/paint_figures/cherry_blossom_*.txt.
- Their sheet tex/magic_kit_draft.png -> textures/particle/magic_kit_cherry_blossom.png; append "magic_kit_cherry_blossom" to MagicMesh.NAMES
  and set KIT = picture("magic_kit_cherry_blossom") (it is NAMES.length - 1 in the draft).
- No picture of my own.

## Needs code
- magic_cherry_blossom_blizzard and everlasting_sakura_grove: the class tells storm from gust (dur < 40) and grove from wave (dur < 60) by length; keep the server's lengths.
- dance_of_100_million_cherry_blossoms: the fan (front) keeps the way the caster looked at the cast; turning it with him needs the client to read his yaw.
- clones_of_the_beautiful_me: the drawn clones start their orbit at the cast; lining them up with the server's throw points needs the zone's age and world axes to match the server's (angle age*0.12 + k*120 degrees, radius 2.6).
- blossom_snare: the closed bud stays where the foe stood (the server does not move it either).
- falling_petal_rain: MAGIC_CIRCLE=hide drops the field's ground circle; if the wiring cannot tell it from the cast circle, the cast circle goes too.
- everlasting_sakura_grove: the server also places real cherry log and leaf blocks at 0.8 of the radius; the drawn tree stands in the middle, not on them.

## Sources
- .github/wiki/cherry_blossom_magic.txt, spell_clones_of_the_beautiful_me.txt, spell_dance_of_100_million_cherry_blossoms.txt.
- English fandom search summaries only (pages not opened): Magic_Cherry_Blossom_Blizzard, Cherry_Blossom_Magic.
- Strike, Stream, Fan, Snare, Veil, Step, Bloom, Blessing, Grove and the six starter/mid/zone pages: the mod's description and code (no wiki entry found; several are marked original in docs/magic).

## Server, seen while reading
- razor_petal_stream's description says 3.2 blocks per tick; the code flies 1.5 (3.2 is the damage).

## Not happy with
- From straight behind at 10 blocks the hit bursts (strike, stream, snare bite, gust) sit largely behind the caster's own body.
- blossom_blessing is now two large blossoms wheeling low at the sides for the whole 20 s; if it is too much over 20 s of fighting, lower the radius 0.58 in blessing().
- beautifying_bloom's great petals read flat and pale close up.
- petal_cyclone, scent_of_spring and petal_burst pass close to the eye; petals fade near it, to be judged in a game.
- Nothing has been seen in the game: movement, feel and real first person are unchecked.
