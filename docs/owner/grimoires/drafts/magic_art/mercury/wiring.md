# Mercury Magic (MercurySpells, 19 pages) - rows are in rows.txt

## Figures and pictures
- Blender (models.py): mercury_blade, mercury_spear, mercury_quill, mercury_eagle, mercury_wings, mercury_plate, mercury_cuff.
  Copy assets/anime_multiverse/paint_figures/mercury_*.txt and tex/magic_kit_draft.png (the KIT sheet, NAMES.length - 1).
- No own painted picture, no new sounds, no Blockbench models.

## Needs code
- MercuryPropPainter: with flowingMagic on, hide the older MERCURY_1 blade, MERCURY_2 eagle and MERCURY_3 cage bodies, or two of each show (the MERCURY_1 spear is already hidden).
- silver_eagle: the flight uses the look with its height times 0.3; send the drawing's cast along that same line (+cast follows the full look).
- silver_wave, liquid_metal_tide: send from eye to a point at eye height, or the ground of the wave tilts with the view.
- silver_dome: make the dome follow its caster (it is sent once at the feet).
- silver_shackles: at very close range the cuffs lean with the eye-to-target line; sending from the target's height would keep them level.

## Sources
- .github/wiki/mercury_magic.txt and spell_silver_{blade,bullet,eagle_spell,guardian,rain,shining_regal_spear,spear,star_of_execution}.txt (English wiki copies in the repo).
- Web search summaries for Mercury Magic and Silver Guardian. blackclover.fandom.com/wiki/Mercury_Magic could not be fetched (HTTP 402).
- The 11 other pages are original (docs/magic/pages15_batch4.md).

## Not happy with
- Single hits seen from 10 blocks behind the dummy are still small for silver_bullet, silver_spear, silver_shining_regal_spear and mercury_shield's shot-sink.
- Fast shots (spear, regal spear, needles, toxic drop, cage spear) are mostly hidden by the caster from straight behind after a few ticks; only the launch pieces show.
- silver_eagle's preview shows it leaving a standing caster; in game he rides it, which was not seen.
- silver_needles shows one straight volley while the server fans four bolts.
- Nothing was run in the game.
