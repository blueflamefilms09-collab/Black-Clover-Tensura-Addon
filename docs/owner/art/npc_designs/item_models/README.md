# Gacha weapon item models (ART-1) - STAGED, not registered

Made by `tools/blender/gacha_item_models.py`: each Blender weapon of `gacha_art1_scene.py` is unwrapped and baked in Blender (Cycles) with the
repo's pipeline (`tools/blender/bl_lib.py` `finish()`), then written in the mod's weapon-mesh format by `tools/relics/mesh_lib.py`.
Nothing under `src/` was changed; the items are not registered. 10 items (Aurora and Stonehide each have two):

| Item id | NPC | Quads (cap 2800) |
|---|---|---|
| cairnbreaker_maul / monolith_shield | stonehide | 157 / 272 |
| cantors_cinderstaff | cinder_sage | 1057 |
| zephyrs_sigh | gale_lancer | 517 |
| aurora_tonic_tray / aurora_lantern | aurora_maid | 659 / 552 |
| nightfalls_reach | void_fletcher | 375 |
| seraph_wing_halberd | war_doll | 933 |
| timekeepers_bulwark | clockwork | 1110 |
| sunbrand | dawnbreaker | 856 |

Per item: `weapon_meshes/<id>.txt`, `textures/entity/weapon/<id>.png` + `_glow.png` (512 px), `icons/<id>.png` (16x16 inventory icon, drawn from
the model because these weapons had no old sprite), `models/item/<id>.json` (same display block as every mesh weapon), `previews/<id>.png`.

Cost in game (per rule 11): at most 1110 quads per weapon, one mesh per held weapon, drawn by the existing WeaponRenderer; no new entities, packets or ticks.

To ship (main lane): copy the folders into `src/main/resources/assets/anime_multiverse/`, register the 10 items, add `WeaponEngravings`
(rule 6), Better Combat files via `tools/bettercombat/gen_attributes.py` (rule 13), then `grip_table.py --write`, `scan_textures.py --fix`, `weapon_sizes.py`.

Honest caveats: made in Blender (bpy) yes; not seen in a game; grip placement and in-hand size use the generic place-on-icon rule and may need
a `weapon_sizes.py` pass; the staff thorns were fixed (an old rotation bug), the other designs are unchanged; no animation frames yet for the clock
shield item (hands are fixed at one time in the mesh).
