# Tree Magic wiring (book_tree; class TreeSpells)

Rows: `rows.txt`. Sheet lines used to film: `tree.sheet`.

## Figures and pictures
- `assets/anime_multiverse/paint_figures/tree_{shaft,splinter,chip,acorn,cap,seed,lance,sprout,plate,fist,branch}.txt` (built in Blender by `models.py`; `splinter` is built but not drawn).
- `tex/magic_kit_draft.png`: their atlas, plus flat swatches in the bottom 64 rows (bark, pale wood, leaves, sap, growth rings, one leaf) for the blocks drawn in Java. Keep the swatches when renaming the picture.

## Needs code
- Root Lance: each lance prop sends its own TREE_FX3 burst from its tick, outside the cast, so it keeps the old look.
- Heartwood Guardian: the treant model, its slam and its end burst are other systems (props) and keep the old look.
- Sap Trap: the sap stays where the target stood; following the target needs the effect to carry its entity.
- Bark Armor: the drawing ends by time, not when the empower is used up.

## Sources
- `.github/wiki/world_tree_magic.txt` (only mentions a similar "Tree Magic" used by an Eye of the Midnight Sun member), `docs/magic/pages15_batch7.md` (the five new pages are marked original), `docs/attributes/tree_rebuild.md`, `book/TreeArts.java`, `book/pages15/Batch7.java`, the page descriptions in en_us.json.
- The English fandom Tree_Magic page answered 402; no English or Japanese spell list was found by search. All 15 looks are designed from the name and what the server does.

## Not happy with
- Shots seen from straight behind read mostly by their wake (splinters, leaves, acorn caps); the projectile itself is hidden by the body until it has flown a little.
- The heartwood fist looks most like a fist from the side; from behind it is mainly forearm and knuckles.
- The small hits (acorn, seed) are thin from 10 blocks next to the big ones.
- Seen only in the film tool, not in game: eye-level clearance in first person, the turn of Timber Wall with the look, the real logs standing inside its crown and roots, and the ground height under casts.
