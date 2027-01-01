# Fungus Magic drawings

Class `FungusSpells` (15 pages; `ultimate_fungus` is drawn elsewhere). Rows: `rows.txt`.

## Figures and pictures
- `models.py` (Blender) builds `fungus_red, brown, tan, glow, death, heavy, talk, runner, giant, puff, flap, pod, shelf, skull` into `assets/anime_multiverse/paint_figures/`.
- The paint sheet is `tex/magic_kit_draft.png` (79 of 512 rows used). No own glow picture. `build.sh` rebuilds both.

## Needs code
- heavy_mr_mushroom: the pin drawing is sent once at the target's feet; it should follow the target (`sendFollowing`), a pinned foe can still creep out from under it.
- puffball_barrage: one drawing shows all five puffballs closing on the first bolt's end; with several targets each bolt needs its own flight drawing.
- mycelium_roots: the row follows `10*s` but the zone power is a constant 1.6; send `10*s` as FUNGUS_FX2 power and use `front` without the factor.
- talking_mr_mushroom: listens up to `22*k`, drawings stop at radius 14.
- talking_mr_mushroom / towering_mr_mushroom: marks over the heard foes, and fists that turn to a real foe, need the targets sent.

## Sources
- Repo `.github/wiki/fungus_magic.txt`; `docs/magic/pages15_batch7.md` (cap bounce, puffball, deathcap are the mod's own).
- English wiki pages (search summaries): Towering Mr. Mushroom, Running Mr. Mushroom, Talking Mr. Mushroom. Heavy Mr. Mushroom: only a mention that it pins Dmitri from above; its look is own design. Spore Burst, roots, armour, wall, mending, cloud, bloom: from the mod's code.

## Not happy with
- From straight behind, the hits of fungus_strike, the heavy spores and the puffballs are modest; the body hides their middle.
- mushroom_wall: the real mushroom blocks stand in the same place and swallow the lower caps.
- mycelium_roots: from behind the arches overlap and can read as a cage.
- Mycelium threads of mending and bloom look smooth and road-like close to the eye.
- Nothing seen in a game: motion, first person and the renderer's fading are untested.
