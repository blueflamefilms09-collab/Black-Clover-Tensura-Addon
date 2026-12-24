# Crimson Sovereign (SUR warrior): look and ability effects, proposal

**Preview only. Nothing here is in the mod.** All pictures are offline renders from the shared `_tool/preview.py`, not pictures from the game.
Sheets: `look_before_after.png`, `look_details.png`, `effect_court_of_blades.png`, `effect_gravewalk.png`, `effect_falling_decree.png`, `effect_sword_rain.png`.

## 1. The look

**Today, judged against STANDARD.md.** Good and kept: black, gold and crimson, the tall gold crown with its ruby, the white fur collar, the tabard, the red eyes. It falls short on: hair that is a box with a row of blocks on top, a cape that is one flat board, gold bars on every edge so he reads as gold and not as black plate, one eye painted over by its scar, bare hands, nothing that floats, moves or gives light. The throne of swords on his card, his whole theme, was missing.

| Piece | Kept or new | What it is |
|---|---|---|
| All 32 armour and hair cubes of today | **kept**, same place and size (the build script checks this) | crown, plate, fur, tabard, cape, shoulders, bracers, greaves, boots, hair tufts |
| Crown | kept, prongs turned | same band, ruby and five prongs; the prongs now fan out and lean back |
| Crown blades | new | four thin steel and crimson blades, two on each side: the ones his move "Blade Crown" throws |
| Throne of swords | new | five swords hang point down behind him, the middle one highest. This is his outline |
| Hair | new | four long strands to the waist, blown to his left, two side locks, a short fringe |
| Cape | kept, plus new | gold scroll added on the back, a wide double panel blown to his right, a shorter one on the left |
| Right shoulder | new | a fur mantle, as on the card |
| Left shoulder | new | the gold star with its ruby and three gold thorns |
| Chest and hips | new | a gold chain swag, the long red ribbon, a split black coat lined in red |
| Skin | kept, few pixels | the left eye is whole again; the scar now runs above and below it; black gauntlet hands on the overlay |
| Sword | from `weapons/aegis_regalia/` | the new Sanguine Regalia, **not made here**. That folder was still being edited while this was made |

**The hand:** right hand, the item file's own grip point (12 % up) and angle, 1.27 blocks long, exactly like the sword he holds today.

**Numbers.** 79 cubes (limit for SUR: 80) = 474 quads. Sword 870 quads at the time of rendering (limit 2000). `skin_check.py`: 0 FAIL on the skin and both pieces. Glow mask: 170 of 4,729 painted pixels, 3.6 %. Textures: skin 64 x 64, pieces 128 x 128, one glow mask.

**What should move while he stands still** (written down, not animated in the preview; cube numbers in `model/moving_groups.json`):

| Group | Motion | Angle or distance | Period |
|---|---|---|---|
| `throne_sword_1..5` | rise and sink, one after the other from the middle outwards | 0.7 pixel | 80 ticks |
| `cape_right`, `cape_left` | billow outward | 5 and 3 degrees | 70 and 84 ticks |
| `hair_back` | sways with the cape, a little later | 4 degrees | 70 ticks |
| `side_locks`, `ribbon` | small swing | 3 degrees | 60 ticks |
| `coat_left`, `coat_right` | follow the legs when he walks | up to 20 degrees | walk cycle |
| `crown_blades` | still; hidden while "Blade Crown" has them in the air | | |

### Changed or left out, please say if any of it should come back
- **Upright gold bars** on bracers, greaves and the sides of the chest plate are now black plate. The gold rims at top and bottom, the cross, belt and tabard frame stay, and the knees get a gold chevron.
- **The scar** covered his left eye with red. It no longer crosses the eye itself.
- **Skin of the hands** is hidden by the gauntlets.
- **From the older design sheet** (`npc_designs/crimson_sovereign`, never in the mod): loose ember cubes, the open left hand with fingers, the sword on the shoulder. The sword stays in the hand as you asked.
- **The sword's white lights** at guard and pommel are rubies in the new Regalia. That choice belongs to the weapon folder.

## 2. The four designed effects

He has two ultimates, so both got one. All share one object, his throne sword (`effects/regalia.py`), and each has its own main shape: **forest, stair, one giant blade, crown.**

| Move | Gather | Act | Break | Peak quads |
|---|---|---|---|---|
| **Court of Blades** (strongest active of the first unique, radius 12) | 0 to 13: a blood line runs out to the real reach, twelve gold pommels push up like grave marks | 13 to 64: the swords shoot up in two rings, five more land behind him as the throne; every 20 ticks a hoop runs out with the pulse | 64 to 84: swords break into steel, gold and blood | @COURT@ of 300 |
| **Gravewalk** (movement, 16 blocks) | 0 to 8: seven swords rise into a stair, each out of a drop of blood | 8 to 28: he climbs it, two ticks a step, two red bands of cape behind him; each step tips over after him; then the drop | 28 to 46: a crown of thorns opens as wide as the hit, the last steps fall apart | @GRAVE@ of 240 |
| **Falling Decree** (ultimate, lane of 22 x 5) | 0 to 24: red thorns name both edges of the lane; a 20 block sword closes out of five lengths in front of him | 24 to 48: it falls along the lane, lands at tick 33; broken steel runs from hilt to tip | 48 to 74: the five lengths come apart and sink | @DECREE@ of 300 |
| **Sword Rain** (ultimate, reach 20, radius 12) | 0 to 28: his crown opens in the sky with ten blades; eight thorns walk the edge of the field | 28 to 60: blades turn over and fall in three beats, a red thorn shows each spot first | 60 to 90: swords shatter, the gold band breaks into eight arcs | @RAIN@ of 300 |

Checked at every tick from 16 sides; nothing is left at the last tick. "Fewer particles" is kept as fewer, not none: 5 to 8 cubes of blood per effect, part of the count, no particle engine. Halos: 1 or 2 per effect, only round the ruby, the vein or the throne.
Worst case, 12 at once: 12 x 300 = 3,600 quads, 14,400 vertices a frame. Server: 1 packet per cast (2 for Court of Blades: open and close), no entities.

**Your choice at the port:** the kit deals its damage in one moment, right at the cast. In the pictures Falling Decree lands at tick 33, the first blades of Sword Rain at 34, Gravewalk at 28. Either the server delays the hit to those ticks, or the gather is shortened. Court of Blades lasts 300 ticks in the game: ticks 44 to 64 repeat until it ends.

## 3. Every other move and its effect family

Written designs only: no effect file and no render yet. All use the same steel, crimson vein, gold and drops.

| Move | Effect family (one main shape each) | Quads |
|---|---|---|
| Crimson Edge (3 slashes, reach 6) | **The three arcs**: thick crescents with a pale edge, each at its own angle, 5 ticks apart; they snap into splinters | 90 |
| Blade Crown (4 foes, 22) | **The four crown blades**: leave his real crown, circle once, fly one per foe, come home. A few drops behind each | 60 |
| Bloody Decree (mark, 160 ticks) | **The seal**: a slab of dark wax with his crown cut in it stamps down over the foe and hangs there, cracked, until the mark ends | 45 |
| Sanguine Stride (dash 10) | **The torn cape**: three cape-shaped afterimages stand on the path and rip from top to bottom | 110 |
| Sword Stair (line 12) | **The rising row**: six blades, point up, each taller than the last, one per 2 ticks towards the foe | 90 |
| Crimson Sky Cleave (leap, 3.5) | **The half wheel**: one thick arc of steel follows the sword from behind him over his head to the ground | 100 |
| Throne Rift (radius 6 at 20) | **The gate**: a tall crack framed by two gold door posts opens in the air, eight hilts look out, then shoot down | 220 |
| Execution Verdict (one foe) | **The block**: a black gold-rimmed frame closes round the foe, one straight blade drops through it. For one tick the edge is white | 120 |
| Veil of Crimson Mist (radius 6, 100 ticks) | **The low mist**: twelve flat rounded slabs of dark red drift at knee height against each other; allies carry a small drop that rises. Never above the waist, so nobody is hidden | 150 |
| Blood Tithe (radius 8, heals) | **The chalice**: drops are pulled from the foes along arcs into a gold cup over his hand; it tips and the drops go to the allies | 140 |
| Thousand Cut (one foe) | **The cage of cuts**: twelve thin straight cuts at fixed angles, one per 2 ticks, stand round the foe and shut together | 100 |
| Blood Banner (radius 8, 160 ticks) | **The standard**: a sword planted hilt up with a crimson cloth of six moving slats and a gold crown on it | 90 |
| Red Moon Slash (lane 18 x 6) | **The moon**: one huge solid crescent, dark back, pale edge, rolls down the lane and breaks into three | 130 |
| Subjugation Order (radius 12) | **The bowed blades**: a small sword appears over each foe and bows point down towards him | 13 per foe, 8 foes |
| Crown Storm (ultimate, radius 12) | **The spinning crown**: his crown grows to a ring of ten blades lying flat at waist height, two halves turning against each other | 240 |
| Blade Throne (ultimate, radius 12) | **The seat**: a real throne of swords, back, arms and three steps, black and gold, blood running down the steps. He stands before it | 280 |
| Throne Impact (ultimate, radius 8 at 18) | **The throne from below**: only the high back bursts up through broken paving, eight slabs thrown aside | 260 |
| Last Command (ultimate, radius 12) | **The falling crowns**: a gold crown drops over each foe and presses it down, then splits | 20 per foe, 8 foes |

| Passive | Sign | Quads |
|---|---|---|
| Sovereign Presence, Commanding Voice | the throne swords turn slightly to the nearest foe or friend | 0, bone turn |
| Bloodlust Edge, Sword Recall | the vein of the held sword brightens | 0, glow |
| Crimson Mist, Blood Armor | three drops circle him while he heals or while the shield holds | 9 |
| Blade Mastery, Bleed Mastery, Rain Sovereign | two short splinters of red on a hit | 8 |
| Black Plate, Crown of Ten Thousand, Decree's Weight | one throne sword swings in front of a blow and back | 0, bone move |
| Crown of Thorns | one gold thorn flicks out of the crown when he is hit | 4 |
| Red-Eyed Sight | his eyes light up; foes keep the game's own outline | 0, glow |
| Oath-Bound | a drop rises from each healed ally | 3 per ally |
| Sovereign's Will, Executioner's Calm | the throne swords stand perfectly still for a second | 0 |

## 4. Steps to port after the owner's yes

1. **Setting first:** a client setting that brings back today's skin, pieces and effects. Keep the old files, give the new ones their own names. `gacha_armour/crimson_sovereign.geo.json` was being edited by someone else: this work starts from a copy taken on 2026-12-24 (`source/shipped/`). Compare first; if it changed, copy it again and run `source/build_look.py`.
2. **Skin:** `model/crimson_sovereign.png` to `textures/entity/gacha/`. He is already in `IDS`, with normal arms.
3. **Pieces:** both geo files use only bones and box UV that today's `GachaBodyParts` loader reads, so they work without new Java, but stiff. To move, the groups of `moving_groups.json` need their own bones and the loader must learn them.
4. **Java, new:** glow pass, sway table above, `PlayerLod` (beyond 24 blocks no hair, ribbon, coat or side swords; beyond 64 no glow).
5. **Sword:** port it from `weapons/aegis_regalia`. Item, engravings (severance, barrier piercing), display values and Better Combat file already exist and stay.
6. **Effects:** append `gem`, `face` and the unlit switch to `OrderMesh`; `prism`, `inlay` and `sword` from `regalia.py` become three small helpers on top. One new `VfxShape` at the end with the move in the seed, one layer that declares the true peaks. Then change `.shape(...)` of the rows. The old shapes stay registered. Beyond 48 blocks draw one ring.
7. **Gravewalk** needs his real path in the packet, because the steps are placed along it. The server decides the path; no step is a real block.
8. **Tests and admin:** `GachaNpcSkinFilesTest`, `GachaBodyPartsFilesTest`, a quad-count test, a self-test, an admin command that plays each effect.
9. **A picture from the CI game client** before anyone calls it finished.

## 5. Checklist, honestly

Met: outline, skin check, fixed head (folgen), hair at more than three angles, one-sided shoulders, glow mask under 5 %, cube and quad budgets, everything of today kept except the list above, daylight, three moments per effect, no two effects with one main shape.

Open or weak:
- **Motion** is written down, not shown. The effects were checked by count at every tick, but looked at only in the three moments of each sheet.
- **Height:** the middle sword ends about 2.65 blocks up. It can poke through a low ceiling. It has no hit box. If it is too much, the two outer swords can go without losing the idea.
- **He is dressed richly.** 79 of 80 cubes leaves no room. If you find him too heavy, take off the chain and the fur mantle first.
- **The hand** was set in the tool from the item's values; how the game places it must be seen in the game.
- **At 45 degrees** the front leg swings out past the tabard, as today: tabard and coat do not follow the legs until step 4.
- **Drawing order:** like the game's own effect code, the tool sorts whole faces. On the giant sword a face can flip in front of its vein for a moment from steep angles.
- Not yet put next to the other SUR followers' reworks.

## 6. What made what (rules 14 and 15)

- Skin and all 3D pieces: **script-made (fallback)** with `npc_skin_guide/tools/skin_kit.py`. Not Blender, not Blockbench.
- Sword: script in the **Blender Python module**, by `weapons/aegis_regalia`.
- Effects: Python with the tool's copy of `OrderMesh`. No Java written.
- Effect sheets: `source/render_effects.py` uses the shared tool, moves him for Gravewalk, and tints the ground back in, because the tool's fog swallows it in pictures this wide.

Rebuild: `python3 -B source/build_look.py`, `source/render_look.py`, `source/closeups.py`, `source/render_effects.py [name]`.
