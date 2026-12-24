# Black Cat lane notes (branch claude/lane-blackcat)

## Slice 1: the three races

**NEW:** races `anime_multiverse:black_cat_beastkin`, `black_tiger_beastkin`, `black_celestial_tiger_beastkin` (package `blackcat/`); config `config/nusmp/black_cat_race` (stats, needs, switches);
Black Cat in Tensura's starting race menu; Beastfolk -> Black Cat evolution (mixin); tag `anime_multiverse:wicked_foes`; self-tests `blackcat.*`.
**REPLACED:** nothing. **KEPT:** everything; shared files only appended to (NUGameRules, NUSMP, GrimoireAcceptance guard, mixin list, lang, smoke list).

**Admin:** `/blackcat status|race <player> <1-3|off>|deed <player> wicked|kills|edge <n>|evolve <player>` (permission 2), game rule `nusmpBlackCatFastEvolve` (needs / 10).

**Own choices, not from the design (change in the config):** a wicked foe needs 100+ health to count (a plain zombie would be too easy); Beastfolk -> Black Cat is free; `off` makes the player Human.

**Cost:** nothing per tick; per damage/death event a type check, and a tag write only when a deed counts. No packets of its own.

**Not done:** traits, black lightning, sword bond, advancements. Not seen in a game.

## Slice 2: ears and tail (look approved by the owner)

**NEW:** `assets/anime_multiverse/black_cat/black_cat_1..3.geo.json`, `textures/entity/black_cat_parts.png`, `client/blackcat/BlackCatClient` (layer, twitch, sway, gold eyes at step 3),
`blackcat/BlackCatLook` (step sync packet, client setting `nusmp/nusmp-black-cat-client.toml` `showCatParts` AUTO/ON/OFF; AUTO hides with TR Nightmares). **REPLACED:** nothing.
**Models:** written by `tools/fran_race/gen_cat_parts.py` (script fallback: no Blender or Blockbench in the session, no .bbmodel).
**Admin:** `/blackcat race` shows each step's look within a second. **Cost:** at most 26 cubes (~160 quads) per Black Cat in view, none past 64 blocks; one race check per player per second;
a small packet only when the step changes or a player comes into view. **Not seen in a game.**
