# Poison Magic drawings, wiring

Class: `HqPoison.java` (package vfx.client.flow, all 19 pages of book_poison, the Ultimate included). Rows: `rows.txt`.
It replaces the earlier `PoisonSpells.java` hand-over.

Figures (Blender, the same as before, baked smaller to leave room for the new swatches): badger, basilisk, toad, sting,
claw, house, doll, hand, mask, bottle, cauldron, bomb, needle. Picture: `tex/magic_kit_draft.png`
(figures, four venom clouds, a liquid band with bubbles, a drop, a pool).

Needs code (nothing done, looks only):
- venom_bolt homes on a target; the badgers run straight to the length the server sends.
- acid_ball: Tensura's own AcidBallProjectile keeps drawing beside the new ball.
- paralytic_sting, curse_workers_neighbor: the drawing does not follow the struck or cleansed creatures.
- venom_needle_volley: the server sends one cast per needle; each draws a fan of four.

Sources: as before (English Black Clover wiki, search extracts only; the official colour was not found, violet follows
the German spell name). Canon: Aufwachen Dachs, Violett Schirm, Verbotenes Obst, Poison Cloud's Abode,
Curse-Worker's Neighbor. The rest, Basilisk's Breath included, are the mod's own.

Not happy with: hits of blight_spit and venom_needle_volley are small at 12 blocks; inside the Miasma Mantle the
caster sees only its edge; the Ultimate's middle column is a round cloud tree. Stills only: movement, sound, feel and
multiplayer were not checked.
