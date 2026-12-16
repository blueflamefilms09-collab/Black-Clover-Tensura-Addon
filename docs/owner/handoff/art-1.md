# LANE ART-1 handoff (branch claude/lane-art-1) - NPC redesigns v3, art/docs only, nothing wired into the mod

All 8 characters redone as "v3" next to the old files (rule 2: nothing deleted). Per character: `tools/blockbench/gacha_new/<id>_v3.py` -> `tools/blockbench/gacha/<id>_v3.bbmodel`; weapon in Blender `tools/blender/gacha_<id>_art1.py` (+ `.glb` in tools/blender/out); previews `docs/owner/art/npc_designs/<id>/art1_{front,three,back}_{armour,nude}.png`, `art1_overview.png`, `prop_blender.png`; weapon name + 3 abilities + VFX description appended to that folder's `design.md`.

## NEW (shared tools)
- `tools/blockbench/gacha_art1.py`: posing helpers (rot_group, aim, bone_chain, point_down), human kit (skin64 with player-style face, player_parts), A_/B_/W_ naming (A_ armour, B_ body, W_ weapon).
- `tools/blockbench/gacha_shot2.js`: renders armour and nude (A_ hidden) front/three/back.
- `tools/blender/gacha_art1_lib.py`: Blender scene/props helpers.

## Per character (NEW / REPLACED / KEPT)
| id | result |
|---|---|
| stonehide | REPLACED model by v3 (human body + stone armour, guard stance, shield and maul separated); NEW Blender maul + shield |
| cinder_sage | REPLACED by v3 (player skin, Iron's-style coat, open-palm pose); NEW Blender staff |
| gale_lancer | REPLACED hair (6-seg curved ponytail + streamers), boots (layered 3D), pose (leap); NEW Blender spear |
| aurora_maid | KEPT v2 dress/pose; REPLACED face (plain player face); NEW Blender lamp + potion bottle + tray |
| void_fletcher | REPLACED by v3 (lunge draw, elf); arrow = magic effect (star + rune rings); NEW Blender recurve bow |
| war_doll | KEPT wings + halo (same builders); REPLACED armour + weapon; NEW Blender glaive |
| clockwork | KEPT body; REPLACED fingers -> plain blocky fists; NEW Blender clock shield (recommended over the cube clock) |
| dawnbreaker | REPLACED model, armour, weapon; NEW Blender Sunbrand |

## COST / TESTS / CAVEATS
- COST: none in game (art/docs only; nothing registered, nothing wired). If wired later, cube counts: stonehide 83, cinder 68, gale 125, aurora 266 (old), void 124, war_doll 163, clockwork 121, dawnbreaker 146 - check against the NPC perf budgets (rule 11) before wiring.
- TESTS: none run (no Java touched). Previews rendered with the real Blockbench web app (headless) and Blender (bpy 5.3.1, Cycles).
- CAVEATS (rule 15 honesty): every .bbmodel is WRITTEN BY A SCRIPT (fallback), only previewed in real Blockbench, not hand-modelled in the app. Weapons were modelled in Blender via bpy scripts but NOT baked/unwrapped through the hero-weapon pipeline (bl_lib.finish), only rendered + GLB exported. The in-model weapons are cube versions. Arms are single cubes (no elbow) except war_doll/gale/void legs and the void drawing arm. Some 3/4 renders crop long weapons. Not seen in a game; engravings (rule 6) and Better Combat files (rule 13) are not part of this lane.
- DECISIONS for the owner: pick which v3 to wire; for clockwork choose Blender clock vs cube clock; engravings for each weapon.
