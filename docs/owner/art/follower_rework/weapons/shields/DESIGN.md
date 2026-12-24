# Shields: audit of all of them, and the worst three remade (PREVIEW, nothing is in the mod)

Look at `overview_before_after.png` first, then `<id>_before_after.png` (front, three quarter, side, back, raised, lowered, first person, close-up, glow off, day sky).
The current shields are on `audit_current_shields.png`, the Legendary Shield's other forms on `audit_current_legendary_forms.png`.
All pictures are **offline renders**, not game screenshots. They draw the mod's mesh and skin files with the game's light formula, shield frame and hand values. The figure is the mod's Last Bulwark skin.

## Audit

Marks 0 to 2 are my judgement from the sheets: outline, 3D detail, skin, light. Quads are counted. Worst first.

| shield | quads | outline | detail | skin | light | sum | note |
|---|---|---|---|---|---|---|---|
| **aegis_of_the_abyss** | 1726 | 0 | 0 | 0 | 1 | **1** | meant as a snarling demon, reads as a startled cartoon face; ball cheeks; **remade** |
| **thunder_shield** | 2500 | 1 | 0 | 0 | 1 | **2** | the boss is buried in the plate, so only a small propeller shape shows; the runes are buried too; **remade** |
| **heros_shield** | 2078 | 1 | 0 | 0 | 1 | **2** | bars laid on a flat plate, some hang over the rim; tiny gem; **remade** |
| shishou_shield | 2389 | 1 | 0 | 0 | 1 | 2 | next in line: an empty grey plate with a small emblem |
| celestial_support | 1992 | 1 | 1 | 1 | 0 | 3 | the wings are flat yellow slabs |
| hylian_hero_shield | 934 | 1 | 1 | 1 | 0 | 3 | clean, flat |
| calamity_wave_aegis (upgraded mesh) | 1000 | 1 | 1 | 1 | 1 | 4 | clean, flat waves for a God grade item |
| bastion_aegis | 192 | 1 | 1 | 1 | 1 | 4 | already remade in `../aegis_regalia` |
| monolith_shield | 272 | 1 | 1 | 1 | 1 | 4 | blocky, fits its theme; the light burns to white |
| timekeepers_bulwark | 1110 | 1 | 2 | 1 | 1 | 5 | very thick rim |
| magebane_shield | 1177 | 2 | 1 | 1 | 1 | 5 | the phoenix is a blurred picture |
| black_sword_greed_shield | 1380 | 2 | 1 | 1 | 1 | 5 | |
| legendary_shield | 2294 | 2 | 2 | 1 | 1 | 6 | good |
| its forms: curse, light metal, soul eater, leaf, slime, zombie, egg, needle, balloon, chimera viper | 2646 to 4958 | 2 | 2 | 1 or 2 | 1 or 2 | 6 to 8 | good; leave them |

Shishou ties with two of the three. I left it because it is clean and only empty; the other two have parts that are visibly broken.
Not shields in the hand, so not marked: the Eisen and Heathcliff straps (worn on the back) and the Vassal Mirror.

## The three remakes

| | Aegis of the Abyss | Hero's Shield | Thunder Shield |
|---|---|---|---|
| kept from the shipped one | violet-black plate, silver rim, brows, pale eyes with dark pupils, nose, cheeks, lips, fangs, violet galaxy with stars, the violet sheen on the back, all four strap parts | pale ice plate, silver rim, three nested loops round the gem each broken once, corner tangle with all its bends, short bar left of the middle, side bar, curls and bars at the foot, blue gem in a silver setting, straps | round steel-blue plate, five swirling arms with a forked branch each, inner ring ridge, five double-bar runes, eight rim studs, boss with a face, straps |
| made better | a real snarl: slanted lit eyes under heavy brows; the face falls away to both sides, so the depth is in the middle | walls you can look down into, joined into a maze; the gem's light runs through the corridors and out of each opening | the arms are raised strips level with the plates, so all five read from hub to rim at an angle; the face is carved and readable |
| new parts | short horns, crest stone, three small spikes a side, point cap | crown and foot stones, corner caps, short ice crystals, blue line in the rim | five small clamps where the arms end, a small bolt on the face's brow |
| glow, brightest first | eyes, crest, brow seam, galaxy core one step down, fangs faintly | gem and inner corridors, wall tops, rim line, pale ice | arms, eyes and mouth; brow bolt; runes a mid blue; clamp marks and forks lowest |
| moving light | the galaxy turns slowly, five motes on the lip | four ice-blue shards, each turning on its own spot beside the rim, clear of the corner caps | five short thin arcs run round the rim |
| aura | blue-violet, faint tongues | ice blue, still | blue, faint tongues, still |

### Aura
One still flat card a shield (2 quads, both sides), at the rim's mid depth. It runs about 2 units under the body, so no gap or second outline opens at an angle or in first person.
- Next to the outline: a band about 0.8 units wide drawn as **solid pixels**. The game already draws the skin of these cards cut-out, so the band keeps its own colour. Added light alone turns orange on gold armour, whatever its colour.
- Outside it: a faint added light, peak 85 of 255, about 4 units wide. A slight warm tint from it is still there on gold if you zoom in.
- The arcs on Thunder's rim are solid pixels for the same reason. There are no particles.

### Left out, or changed in shape
- Aegis: the round eyeballs became slanted eyes (pale, with a dark pupil), and the ball cheeks became plates. The old shapes are what made it comic.
- Hero's Shield: the loops are eight-sided instead of round. The curls, side bar and corner bars lie inside the rim; on the shipped shield some hang over it.
- Pale vertical streaks in the old skins (Hero's, Thunder) are not repeated; they look like texture seams.

### Held where the original was held
The game fits every shield to the same frame, so the hand point does not move. In blocks:

| | Aegis before | after | Hero's before | after | Thunder before | after |
|---|---|---|---|---|---|---|
| wide x high | 0.80 x 1.00 | 0.82 x 1.00 | 0.69 x 1.00 | 0.74 x 1.00 | 1.00 x 1.00 | 1.00 x 1.00 |
| total depth, face to grip | 0.167 | 0.166 | 0.133 | 0.133 | 0.194 | 0.193 |
| back plane (the grip bar) | 0.098 | 0.099 | 0.132 | 0.132 | 0.071 | 0.072 |
| **rim thickness** | 0.039 | **0.053** | 0.032 | **0.053** | 0.054 | **0.063** |

- Rim before: measured on the side renders. After: from the model, back edge to front edge. The earlier preview had 0.08 to 0.10 on the first two and 0.11 to 0.13 on Thunder.
- The rim's outer wall is only 0.012 to 0.018 of that; the rest slopes to front and back. It is still a little thicker than shipped.
- Caps and clamps are laid on the front with sloped facets; behind the rim they show only a small claw.
- The horns and the crown count toward the height, so the plate itself is a little lower than before.
- Lowered, the figure's shoulder reaches into the shield, on the shipped ones too. Thunder's face stands in front of it, so no armour shows through. Other armours are not tested.

## Quad budget

Rule: at most 1200 body quads and 2000 in all (`build.py` stops if a shield goes over).

| | before | after, all | body | glow | aura and moving parts |
|---|---|---|---|---|---|
| Aegis | 1726 | 989 | 683 | 262 | 44 |
| Hero's | 2078 | 900 | 727 | 139 | 34 |
| Thunder | 2500 | 1791 | 1190 | 597 | 4 |

- Moving and aura quads are drawn twice (skin and glow), so add the last column once more to the drawn number.
- Glow and aura cards are see-through: up to four screen layers over the shield. No entities, no packets, no server work.
- Skins are 512 x 512, body and glow.
- Not made yet: the low-detail meshes. Until they exist the full mesh is drawn at every distance, as with the shipped shields today.

## Port steps (only after the owner's yes)

1. The `orbit` lines (aura, galaxy, shards, arcs) are drawn by `client/WeaponUpgrade`. Append the three ids to `UpgradeItems.IDS_OTHER`, not to `GOD_MELEE_A`: its test wants 1024 skins and the shipped `place` line. Hero's Shield uses layers 5 to 8, one a shard.
2. Copy `model/<id>.txt` to `weapon_meshes/up/`, the two skins to `textures/entity/weapon/up/`. Keep the shipped mesh, skins and icon where they are; `visual.upgrade` off then shows the old shield.
3. Add `visual_upgrade/<id>.json` (start from `calamity_wave_aegis.json`) and a `_veins.png`. Set the veins and the halo shell to nothing: these models bring their own aura, two would be too much. `IDS_OTHER` also feeds the ambient and act effects, so check that no particles come with it. The spec must allow `orbit_parts`, or the moving parts stand still.
4. Make `<id>_lod.txt` with its 256 skins, at most 15% of the quads and no orbit layers.
5. The mod already adds arm straps (`ShieldStraps`). Look in game whether they and the straps on the mesh overlap; the shipped meshes have both too.
6. Leave `ShieldSet`, item models, engravings, stats and Better Combat as they are. Run `ShieldFrameTest`, `ShieldModelsTest`, `ShieldStrapsTest`, `WeaponUpgradeBufferScanTest`, `PerfSourceScanTest` and the texture tests.
7. In game, check: raised and lowered in both hands, first person, item frame, dropped item, at night (the aura's solid band follows the world light, its added light does not), and with a shader pack.

## How it was made

- **Blender, by script.** Blender's Python module (bpy 5.3.1, no window) builds the meshes with its bevel, loft and mesh tools and saves `model/<id>.blend`. Nobody modelled by hand in the Blender window. The `.blend` holds the solid parts, not the flat glow cards.
- **Skins are scripted**, not painted by hand: each pixel is coloured from its place on the model (which way its face looks, creases, spilled gem light) and snapped to a short colour ramp. Bands and bevels get one even tone each; the metal has no grain, only a few nicks.
- Blockbench was not used.
- Rebuild, from `source/`, with a Python that has `bpy numpy pillow`: `python -B build.py [id]`, `python -B render_shields.py view <id> front side hold_block +detail ...`, `python -B render_shields.py sheets`, `python -B render_shields.py audit`. The renderer borrows camera and figure from `../aegis_regalia/source/render.py`.
