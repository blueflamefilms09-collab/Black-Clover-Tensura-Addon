# Black Cat lane notes (branch claude/lane-blackcat)

## Slice 1: the three races

**NEW:** races `anime_multiverse:black_cat_beastkin`, `black_tiger_beastkin`, `black_celestial_tiger_beastkin` (package `blackcat/`); config `config/nusmp/black_cat_race` (stats, needs, switches);
Black Cat in Tensura's starting race menu; Beastfolk -> Black Cat evolution (mixin); tag `anime_multiverse:wicked_foes`; self-tests `blackcat.*`.
**REPLACED:** nothing. **KEPT:** everything; shared files only appended to (NUGameRules, NUSMP, GrimoireAcceptance guard, mixin list, lang, smoke list).

**Admin:** `/blackcat status|race <player> <1-3|off>|deed <player> wicked|kills|edge <n>|evolve <player>` (permission 2), game rule `nusmpBlackCatFastEvolve` (needs / 10).

**Own choices, not from the design (change in the config):** a wicked foe needs 100+ health to count (a plain zombie would be too easy); Beastfolk -> Black Cat is free; `off` makes the player Human.

**Cost:** nothing per tick; per damage/death event a type check, and a tag write only when a deed counts. No packets of its own.

**Not done:** ears and tail, traits, black lightning, sword bond, advancements. Not seen in a game.
