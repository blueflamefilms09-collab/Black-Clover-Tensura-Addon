# Switching Magic wiring

Table of effects: rows.txt. Class: SwitchingSpells (15 pages; ultimate_switching is drawn by the ultimate system, not here).
Look: gold is one side, blue the other, and each drawing shows the two changing ends.

## Figures and pictures used
- Paint figures (models.py, built in Blender by build.sh): switching_card, switching_tile, switching_cube, switching_duo, switching_ghost_gold, switching_ghost_blue, switching_block, switching_anger.
  Copy assets/anime_multiverse/paint_figures/switching_* and merge the kit sheet tex/magic_kit_draft.png as for the other magics.
- Kit textures MOON and SOFT. The arrows and the chasing rings are faces built in the class.

## One shape, several drawings
- WIKI_MAGIC_CAST: under 2 blocks long it is castCircle and draws a ground switch ring; longer it is the attack. A player with eyes over 2 blocks up would get the attack drawn upward instead.
- switching_place_swap: burst size below 1.5 = the old spot (+frontburst@0.1), else the caster (+frontburst*2). Keep those numbers.

## Needs code
- place_swap / foe_swap: nothing links the two ends; a shot from one spot to the other needs a from->to effect from the server.
- aggro_switch: the arrows cannot point at the next creature (the server sends only each creature's own spot).
- shuffling_barrage: the drag cards stay where the hit was and do not follow the dragged foe.

## Server code faults seen
- likely bug (server, not run in a game): vanilla knockback ignores a strength of 0 or less, so Pages15Kit.knock(-0.9 / -0.4) never pulls. Inversion Pulse, Tangle Field and Shuffling Barrage do not drag foes; the drawings show the drag the pages describe.
- bug (server): WikiBooks.displace is used for PULL as well as PUSH and pushes away, so the generic Switching attribute pages push instead of pulling.

## Sources
- blackclover.fandom.com/wiki/Ronne (page blocked, search summaries only), TV Tropes character page (search summary)
- docs/design/floating_castle_arc/CANON_LOOKS_AND_MAGIC.md, docs/magic/pages15_batch8.md (all pages are the mod's own, no canon spell names), pages15/Batch8.java

## Not happy with
- place_swap: each end is a separate drawing, so the trade is told by colour and leaving ghosts, not by one visible crossing.
- blink_switch: from the caster's own view most of it is behind them; they see mainly the ring underfoot.
- bolt and barrage: the flying part is small once far off; the start ring and the trails carry it.
- foe_swap (each spot) and the barrage hit read small from 9 blocks behind.

## Later repair
- Also uses the STREAK, SPARK, SIGIL_VOID and RUNES_SEAL pictures; models.py and the painted figures were rebuilt (copy the assets and tex again).
