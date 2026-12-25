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
| kept from the shipped one | violet-black plate, silver rim, brows, pale eyes with dark pupils, nose, cheeks, lips, fangs, violet galaxy with stars | pale ice plate, silver rim, three nested loops round the gem each broken once, corner tangle, side bar, curls and bars at the foot, blue gem in a silver setting | round steel-blue plate, five swirling arms with a forked branch each, inner ring ridge, five double-bar runes, eight rim studs, boss with a face |
| made better | a real snarl: slanted lit eyes under heavy brows, fangs that stand in front of a recessed galaxy | walls you can look down into, joined into a maze with openings and dead ends; a cut gem that lights the inner corridor | the lightning lies in the gaps between five plates; the face is carved and readable |
| new parts | short horns, crest stone, three small spikes a side, point cap | crown and foot stones, corner caps, short ice crystals, blue line in the rim | five small clamps where the arms end, a small bolt on the face's brow |
| glow | pupils' sparks, eyes, brow seam, crest, galaxy | gems and rim line | arms, forks, runes, eyes, mouth, clamp marks |
| moving light | the galaxy turns slowly, five motes on the lip | four ice shards circle it | five short arcs run round the rim |
| aura | violet, faint tongues | ice blue, still | blue, still |

The aura is one flat picture behind the outline. It is empty under the body, so it costs no light there and does not tint the back. There are no particles.
On bright armour an added violet light looks orange at the edge (see "raised"); I turned it down from 120 to 100 of 255 for that reason.

### Left out, or changed in shape
- Aegis: the round eyeballs became slanted eyes (pale, with a dark pupil), and the ball cheeks became plates. The old shapes are what made it comic.
- Hero's Shield: the short bar at the top, left of the centre, is gone because the crown stone sits there. The top-left tangle has one bend less. The loops are eight-sided instead of round.
- Thunder Shield: each rune got an upright stave through its two bars; the old slanted link read as a letter Z.
- All three: the small cross-bar in the middle of the back strap. The upright band and the two end bars are there.
- Pale vertical streaks in the old skins (Hero's, Thunder) are not repeated; they look like texture seams.

### Held where the original was held
The game fits every shield to the same frame, so the hand point does not move. Measured size in blocks (wide, high, deep) and where the back plane sits:

| | before | after |
|---|---|---|
| Aegis | 0.80 x 1.00 x 0.17, back at 0.098 | 0.82 x 1.00 x 0.17, back at 0.091 |
| Hero's | 0.69 x 1.00 x 0.13, back at 0.132 | 0.75 x 1.00 x 0.17, back at 0.098 |
| Thunder | 1.00 x 1.00 x 0.19, back at 0.071 | 1.00 x 1.00 x 0.21, back at 0.056 |

Hero's Shield is 0.03 blocks thicker toward the arm. The horns and the crown count toward the height, so the plate itself is a little lower than before.

## Quad budget

Rule: at most 1200 body quads and 2000 in all (`build.py` stops if a shield goes over).

| | before | after, all | body | glow | aura and moving parts |
|---|---|---|---|---|---|
| Aegis | 1726 | 986 | 610 | 332 | 44 |
| Hero's | 2078 | 809 | 617 | 158 | 34 |
| Thunder | 2500 | 1864 | 1104 | 756 | 4 |

- Moving and aura quads are drawn twice (skin and glow), so add 44, 34 and 4 to the drawn number.
- Glow and aura cards are see-through: up to four screen layers over the shield. No entities, no packets, no server work.
- Skins are 512 x 512, body and glow, 44 to 96 KB a pair.
- Not made yet: the low-detail meshes. Until they exist the full mesh is drawn at every distance, as with the shipped shields today.

## Port steps (only after the owner's yes)

1. The `orbit` lines (aura, galaxy, shards, arcs) are only drawn through `client/WeaponUpgrade`. Append the three ids to `UpgradeItems.IDS_OTHER`, not to `GOD_MELEE_A`: its test wants 1024 skins and the shipped `place` line.
2. Copy `model/<id>.txt` to `weapon_meshes/up/`, the two skins to `textures/entity/weapon/up/`. Keep the shipped mesh, skins and icon where they are; `visual.upgrade` off then shows the old shield.
3. Add `visual_upgrade/<id>.json` (start from `calamity_wave_aegis.json`) and a `_veins.png`. Set the veins and the halo shell to nothing: these models bring their own aura, two would be too much. `IDS_OTHER` also feeds the ambient and act effects, so check that no particles come with it.
4. Make `<id>_lod.txt` with its 256 skins, at most 15% of the quads and no orbit layers.
5. The mod already adds arm straps (`ShieldStraps`). Look in game whether they and the straps on the mesh overlap; the shipped meshes have both too.
6. Leave `ShieldSet`, item models, engravings, stats and Better Combat as they are. Run `ShieldFrameTest`, `ShieldModelsTest`, `ShieldStrapsTest`, `WeaponUpgradeBufferScanTest`, `PerfSourceScanTest` and the texture tests.
7. In game, check: raised and lowered in both hands, first person, item frame, dropped item, and with a shader pack.

## How it was made

- **Blender, by script.** Blender's Python module (bpy 5.3.1, no window) builds the meshes with its bevel, loft and mesh tools and saves `model/<id>.blend`. Nobody modelled by hand in the Blender window. The `.blend` holds the solid parts, not the flat glow cards.
- **Skins are scripted**, not painted by hand: each pixel is coloured from its place on the model (light, creases, spilled gem light) and snapped to a short colour ramp.
- Blockbench was not used.
- Rebuild, from `source/`, with a Python that has `bpy numpy pillow`: `python -B build.py [id]`, `python -B render_shields.py view <id> front side hold_block +detail ...`, `python -B render_shields.py sheets`, `python -B render_shields.py audit`. The renderer borrows camera and figure from `../aegis_regalia/source/render.py`.
