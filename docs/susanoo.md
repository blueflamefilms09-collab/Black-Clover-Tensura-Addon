# Susano'o (5.80.0)

Six levels after the anime, each a Blender mesh (`tools/blender/susanoo.py <1-6>`, then `tools/blender/susanoo_alpha.py` for the see-through skins), drawn by `client/sharingan/SusanooWorld` (world stage, first person too) through `BossMeshDraw`:
1 rib cage hoops, 2 skeleton, 3 complete (helmet, armour arms), 4 armoured (shoulder plates, grid breastplate, kusazuri), 5 perfect (long nose, brow gem, spiked crown, membrane wings), 6 standing samurai with legs and sword.
Stage by time since it rose (0/1.5/3.5/6/9/13 s), sizes 1.3x to 2.4x the player. Skins are baked with alpha (25-60%) and drawn translucent plus an additive glow pass: nothing is solid.
Cost: one mesh per flagged player (at most 2529 quads at level 6, a low-detail copy past 40 blocks), max 8 players within 64 blocks. The old cube models (`geo/entity/susano_*`) stay in the repo, unused.
