# Eyeball Magic: class EyeballSpells, 15 spells. Rows in rows.txt.

## Figures and pictures (made in Blender with models.py)
eyeball_big, eyeball_mid, eyeball_tiny, eyeball_lidded, eyeball_book, eyeball_stone (assets/anime_multiverse/paint_figures/), tex/magic_kit_draft.png

## Needs code
- roving_eyes, eyeball_volley: one figure per bolt that follows its own bolt and target (with "!" only the first bolt's line is drawn).
- petrifying_gaze, catoblepas_s_evil_eye: the stone and the vein cage stay where hit; a following effect on the target would keep them on a moving boss.
- scouting_eyes, jamming_gaze_field: the drawing marks the spot only; eyes that turn toward seen foes would need their positions.

## Sources
- .github/wiki/eyeball_magic.txt (Eyeball Magic, free-floating eyes that move and share sight)
- Black Clover wiki "Catoblepas's Evil Eye" (search summary only: many floating eyes spread over a wide area; the page itself gave HTTP 402)
- the rest: the mod's descriptions and code; eyeball_volley, optic_beam, eyeball_storm are marked original in docs/magic/pages15_batch2.md

## Not happy with
- the lidded great eye still looks helmeted from behind and above (jamming field, evil eye)
- from 10 blocks behind, the burst of petrify, roving, swarm, guardian and the jam cross reads small
- swarm and storm are busy in the third-person view near the caster
