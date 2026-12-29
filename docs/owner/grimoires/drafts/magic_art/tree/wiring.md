# Tree Magic drawings, wiring

Class: `HqTree.java` (package vfx.client.flow, all 16 pages of book_tree, the Ultimate included). Rows: `rows.txt`.
It replaces the earlier 15-page `TreeSpells.java` hand-over.

Figures (made in Blender from `models.py`): `assets/anime_multiverse/paint_figures/`. Picture: `tex/magic_kit_draft.png`
(figure atlas plus bark, wood, leaf, amber and growth-ring swatches used by the blocks drawn in Java).

Needs code (nothing done, looks only):
- attribute_cut: each lance prop sends its own untagged TREE_FX3 burst, so it keeps the shared look.
- heartwood_guardian: the treant, its slam and its end burst are other systems.
- sap_trap: the hold stays where the target stood.
- attribute_guard: the bark ends by time, not when the empower is used up.

Sources: `.github/wiki/world_tree_magic.txt` (only mentions a "Tree Magic" used by an Eye of the Midnight Sun member),
`docs/magic/pages15_batch7.md`, `docs/attributes/tree_rebuild.md`, `book/TreeArts.java`, `book/pages15/Batch7.java`.
The fandom Tree_Magic page answered 402 and search found no spell list, so the looks follow the names and what the server does.

Not happy with: the small hits (acorn, seedling) are thin from 10 blocks; Heartwood Fist from behind is mostly arm and
knuckles; Leaf Storm reads light and even from far off. Movement, sound, feel and multiplayer were not checked (stills only).
