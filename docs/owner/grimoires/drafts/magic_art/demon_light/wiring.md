# Demon Light: wiring

Class `DemonLightSpells` (15 pages). Effects per page: `rows.txt`.

## Figures and pictures
Blender (`models.py`, spell_lib): `demon_light_eye, shard, arrow, mirror, wing, hand` -> `assets/anime_multiverse/paint_figures/`, sheet `tex/magic_kit_draft.png`.

## Needs code
- demon_light_strike: pierced foes get no hit effect (only where the bolt ends).
- light_sword_of_judgment: the cast is sent to from + 26 blocks, so the drawing runs past the target (send the target and ticks = distance / 1.7).
- demon_arrows_of_judgment: the drawing shows all five arrows at once (`!`), so only the first target gets the flight; other targets get the hit only.
- black_light_ray: no effect on the foes it hits.
- blinding_flash (also Eye book) and bright_judgment_whip (also Light book) share a page id: the look must be chosen per book.
- shaft: gather / column / aftershock are told apart by power (1.2 / 1.6 / 1.1), veil / reflect ping by duration (160 / 10). Keep those numbers.

## Sources
Repo wiki copies `.github/wiki/demon_light_magic.txt`, `spell_light_sword_of_judgment.txt`, `spell_light_shaft_of_divine_punishment.txt`, `light_magic.txt`; web search summaries of the English Black Clover wiki (Light Magic, Arrows of Judgment) and a Chinese summary for Bright Judgment Whip (the pages themselves were blocked).
Nothing found for Heaven-Splitting Flash; it and the mod's own spells are drawn from name and code.

## Not happy with
- Shots seen from straight behind (needle, shard, whip) are still smaller than the zones: what shows there is the launch mark and what hangs beside the path.
- From first person the ray and prism frames ring a large part of the view (centre open).
- The eye is a cube model and reads a bit blocky up close; the dawn wings look more like plates than feathers from behind.

## Later repairs
- Light Sword of Judgment: each shard is now a big faceted blade with four long lines through it, shards rise beside him, and the hit is a great sword driven down with an eight-ray star.
- Black needle has a thick faceted head and wider fins; Prism Breaker's end is a glass triangle breaking into a fan of hard rays.
