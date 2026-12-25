# Crimson Sovereign (SUR warrior): look and ability effects, proposal

**Preview only. Nothing here is in the mod.** All pictures are offline renders from the shared `_tool/preview.py`, not pictures from the game.
Sheets: `look_before_after.png`, `look_details.png`, `effect_court_of_blades.png`, `effect_gravewalk.png`, `effect_falling_decree.png`, `effect_sword_rain.png`.

## 1. The look

**Today, judged against STANDARD.md.** Good and kept: black, gold and crimson, the tall gold crown with its ruby, the white fur collar, the tabard, the red eyes. It falls short on: hair that is a box with a row of blocks on top, a cape that is one flat board, one eye painted over by its scar, bare hands, nothing that floats, moves or gives light. The throne of swords on his card, his whole theme, was missing.

| Piece | Kept or new | What it is |
|---|---|---|
| All 32 armour and hair cubes of today | **kept**, same place and size (the build script checks this) | crown, plate, fur, tabard, cape, shoulders, bracers, greaves, boots, hair tufts |
| Gold on bracers, greaves, chest | **kept** | every gold bar, rim, cross and frame, pixel for pixel |
| Crown | kept, prongs turned | same band, ruby and five prongs; the prongs now fan out and lean back |
| Crown blades | new | four short steel points lying flat along the band, two on each side: the ones his move "Blade Crown" throws |
| Throne of swords | new | three swords in a fan behind him, tips together, hilts apart. The two outer hilts stand clear of the crown; the middle sword is lower than the crown and shows from the side and back. This is his outline |
| Hair | new | three long strands to the waist, blown to his right like the cape, two side locks behind the face, one lock between the brows |
| Cape | the shipped board plain and unchanged, plus new | a wider panel on his right, a narrower one on his left, three lengths each (6 / 12 / 18 and 6 / 11 / 16 degrees); gold only on their hem |
| Right shoulder | new | a fur mantle in three close off-whites of the collar, only its lower edge is ragged |
| Left shoulder | new | the gold star as a brooch: two crossed plates seated on the pauldron, a ruby that stands out, about 4 pixels wide |
| Hip | new | the long red ribbon |
| Skin | kept, few pixels | both eyes are the fixed head's full eye: dark lash, white, iris on the same rows. The scar goes on below his left eye, darker than the iris. Black gauntlet hands on the overlay |
| Sword | from `weapons/aegis_regalia/` | the new Sanguine Regalia, **not made here**. |

**The hand:** right hand, the item file's own grip point (12 % up) and angle, 1.27 blocks long, exactly like the sword he holds today.

**Numbers.** 65 cubes (32 of today, 33 new; limit for SUR: 80) = 390 quads. Sword: 788 quads in the file today (that folder is still being worked on; limit 2000). `skin_check.py`: 0 FAIL on the skin and both pieces. Glow mask: 28 of 4,127 painted pixels, 0.7 %: only the rubies. Textures: skin 64 x 64, pieces 128 x 128, one glow mask.
**Free space:** 1.9 pixels between the hair at its full sway (4 degrees) and the throne swords. The build script checks this and the 65 cubes.

**What should move while he stands still** (written down, not animated in the preview; cube numbers in `model/moving_groups.json`):

| Group | Motion | Angle or distance | Period |
|---|---|---|---|
| `throne_sword_1..3` | rise and sink, one after the other from the middle outwards | 0.7 pixel | 80 ticks |
| `cape_right`, `cape_left` | billow outward | 5 and 3 degrees | 70 and 84 ticks |
| `hair_back` | sways with the cape, a little later | 4 degrees | 70 ticks |
| `side_locks`, `ribbon` | small swing | 3 degrees | 60 ticks |
| `crown_blades` | still; hidden while "Blade Crown" has them in the air | | |

### Left out
All of today's cubes and gold are in. Only these small things differ. Please say if any should come back:
- **Two scar pixels** of today lay on his left lash and iris. The eye is whole again; the scar now has two pixels on the cheek instead. The brow above is under the crown band, so nothing of it could be seen there.
- **One crimson hair pixel** lay on his right lash. The crimson streak now runs down the outer side of the right side lock and one long strand.
- **Skin of the hands** is under the black gauntlets, as on the card.
- **Crown prongs** no longer stand straight up like a fence. Same five prongs, turned outwards.
- **Covered in part, still there:** the gold rim on top of the right pauldron (fur), a piece of the left one (brooch), the sides of the cape (new panels), the back of the head and band (hair).
- **On the sword** (choices of the weapon folder, listed there): the tile pattern of the steel, the centred tip, and the pink-white gems, now ruby red.

Taken off again from my first draft, because he was too heavy: the chest chain, three gold shoulder thorns, two of the five swords, one hair strand, two temple locks, the split coat, the gold scroll on the cape. None of these is in the mod today.

Not a loss from the mod, but seen on the older design sheet (`npc_designs/crimson_sovereign`, never shipped): loose ember cubes, an open left hand with fingers, the sword on the shoulder. The sword stays in the hand as you asked.

## 2. The four designed effects

He has two ultimates, so both got one. Each has its own main shape: **forest and throne, stair, one giant blade, crown.** Full swords standing in the ground belong to Court of Blades only. There is no plain red hoop in any of them.

| Move | Gather | Act | Break | Peak quads |
|---|---|---|---|---|
| **Court of Blades** (strongest active of the first unique, radius 12) | 0 to 13: a blood channel is cut at the real reach, with a gold crown point at each joint; twelve gold pommels push up like grave marks | 13 to 64: the swords shoot up; behind him rises a throne with seat, arms and a back of five swords, more than three times his height. The swords on his back are away while it stands. Every 20 ticks a ring of blood thorns runs out | 64 to 84: each sword breaks into its own parts: the lower blade stays stuck, the upper blade falls one way, guard and grip the other. The throne sinks last | 298 of 300 |
| **Gravewalk** (movement, 16 blocks) | 0 to 8: seven swords rise into a stair, each out of a drop of blood | 8 to 28: he climbs with his sole on the flat of the blades, two ticks a step, two short bands of cape behind him that tear in the drop; each step tips over after him | 28 to 46: a gold crown of thorns with steel points opens as wide as the hit and sinks, the last steps fall apart into point, blade and hilt | 148 of 240 |
| **Falling Decree** (ultimate, lane of 22 x 5) | 0 to 24: red thorns name both edges of the lane; a 20 block sword closes out of five lengths in front of him | 24 to 48: it falls edge first, lands at tick 33 and stands about two blocks high in the lane; broken steel runs from hilt to tip | 48 to 74: the five lengths come apart from tip to hilt at full thickness, with visible cut ends; then the horns and the grip; all sink | 147 of 300 |
| **Sword Rain** (ultimate, reach 20, radius 12) | 0 to 27: his own crown opens in the sky: high gold band, dark red lining, five gold prongs with the tall one in the middle, the ruby in front, seven steel blades behind; eight thorns walk the edge of the field | 27 to 60: the prongs lift out, turn over and fall in three beats, no hilts, and go in almost to the base; a red thorn shows each spot first | 60 to 90: the band itself comes down on the field, breaks into its twelve plates, the ruby jumps out, the stumps split | 221 of 300 |

Checked at every tick from 16 sides; nothing is left at the last tick. "Fewer particles" is kept as fewer, not none: 4 to 8 cubes of blood per effect, part of the count, no particle engine. Halos: one per effect, always on a solid: the ruby of the crown (Sword Rain, Gravewalk), the middle guard of the throne (Court of Blades), the ruby and vein of the giant sword (Falling Decree).
Worst case, 12 at once: 12 x 300 = 3,600 quads, 14,400 vertices a frame. Server: 1 packet per cast (2 for Court of Blades: open and close), no entities.

**Your choice at the port:** the kit deals its damage in one moment, right at the cast. In the pictures Falling Decree lands at tick 33, the first prongs of Sword Rain at 36 and its band at 68, Gravewalk at 28. Either the server delays the hit to those ticks, or the gather is shortened. Court of Blades lasts 300 ticks in the game: ticks 44 to 64 repeat until it ends.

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
4. **Java, new:** glow pass, sway table above, `PlayerLod` (beyond 24 blocks no hair, ribbon or side swords; beyond 64 no glow).
5. **Sword:** port it from `weapons/aegis_regalia`. Item, engravings (severance, barrier piercing), display values and Better Combat file already exist and stay.
6. **Effects:** append `gem`, `face` and the unlit switch to `OrderMesh`; `prism`, `inlay`, `sword`, `broken` and `band` from `regalia.py` become small helpers on top. One new `VfxShape` at the end with the move in the seed, one layer that declares the true peaks. Then change `.shape(...)` of the rows. The old shapes stay registered. Beyond 48 blocks draw one ring. Court of Blades must hide the bones `throne_sword_1..3` from tick 14 to 80.
7. **Gravewalk** needs his real path in the packet, because the steps are placed along it. The server decides the path; no step is a real block.
8. **Tests and admin:** `GachaNpcSkinFilesTest`, `GachaBodyPartsFilesTest`, a quad-count test, a self-test, an admin command that plays each effect.
9. **A picture from the CI game client** before anyone calls it finished.

## 5. Checklist, honestly

Met: outline, skin check, fixed head (folgen), hair at more than three angles, one-sided shoulders, glow mask under 5 %, cube and quad budgets, everything of today kept except the short list "Left out", daylight, three moments per effect, no two effects with one main shape.

Open or weak:
- **Motion** is written down, not shown. The effects were checked by count at every tick, but looked at only in the three moments of each sheet.
- **Height:** the crown is still his highest point, as today (about 2.35 blocks). The outer hilts stick out to about 0.83 blocks at each side and can poke through a wall. They have no hit box.
- **Gold** is still more than the 10 percent of the standard, because all of today's gold bars stay. The new pieces add little: brooch, hilts, two hems.
- **From the front** you see two of the three throne swords; the middle one is behind his head on purpose, so the crown stays clean.
- **The hand** was set in the tool from the item's values; how the game places it must be seen in the game.
- **At 45 degrees** the front leg swings out past the tabard, as today: the tabard does not follow the legs until step 4.
- **Drawing order:** like the game's own effect code, the tool sorts whole faces. On the giant sword a face can flip in front of its vein for a moment from steep angles.
- Not yet put next to the other SUR followers' reworks.

## 6. What made what (rules 14 and 15)

- Skin and all 3D pieces: **script-made (fallback)** with `npc_skin_guide/tools/skin_kit.py`. Not Blender, not Blockbench.
- Sword: script in the **Blender Python module**, by `weapons/aegis_regalia`.
- Effects: Python with the tool's copy of `OrderMesh`. No Java written.
- Effect sheets: `source/render_effects.py` uses the shared tool, moves him for Gravewalk, hides his worn swords for Court of Blades, adds one closer frame, and draws the tool's ground grid without its fog, in all four sheets.

Rebuild: `python3 -B source/build_look.py`, `source/render_look.py`, `source/closeups.py`, `source/render_effects.py [name]`.
