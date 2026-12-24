# Cinder Sage (SSR mage): look and ability effects, proposal

**Preview only. Nothing here is in the mod.** All pictures are offline renders from `_tool/preview.py`, not pictures from the game.
Sheets: `look_before_after.png`, `look_after_details.png`, `effect_pyre_of_the_last_library.png`, `effect_smoulder_ward.png`, `effect_burning_pages.png`.

## 1. The look

**Today, judged against STANDARD.md:** the face, the grey brow and the amber eyes are good and `skin_check` passes. It falls short on: flat box hair (no hair cubes), orange bars spread over the whole body so nothing stands out, none of the card's crimson cloth, tail, book or lantern, empty hands (mages get no weapon from `FollowerGear`), no light, 16 cubes.

| Piece | Kept or new | What it is | Made with |
|---|---|---|---|
| Head pixels | **kept** | the 64 x 16 head strip of today's skin, unchanged | existing file |
| Body, arms, legs of the skin | new | charcoal robe, plum under-robe, crimson sash, prayer cord, bound wrists. 43 colours | script (`skin_kit.py`), fallback |
| Hair and beard (15 cubes with the cord) | new | swept fringe, two uneven side locks, crimson-tied high tail in three lengths and a loose lock, three-step beard | script, fallback |
| Robe (21 cubes with boots, belt, book and censer) | new | mantle with the hood lying back, long crimson half-cloak on the **left** only, bell sleeves, two skirts that walk with the legs, a train of three lengths. Every hem is eaten away and glows | script, fallback |
| Props | new | the last book on his left thigh, a brass censer with a lit coal on his right hip, three burning pages that float round him | script, fallback |
| Weapon: the Hearthwood Crook | new | a grown black staff whose hook curls over a broken coal. Bright heart, six crust plates, six circling sparks, claws in front and behind | **Blender 5.3.1 Python module (bpy), scripted, no window**; pixels painted by the script, not baked. `.blend` and `.glb` kept |

No piece was made in Blockbench (not installed here). The card shows the staff in his left hand; the proposal holds it in the right, the game's main hand, and casts with the left.

**Numbers.** 39 cubes (limit for SSR: 45). Staff 423 quads in the file, 501 drawn, because the two turning groups are drawn twice (limit 2000). Together with the skin about 800 quads. Glow mask 108 of 3477 painted texels, 3 %. Textures: 64 x 64, two of 128 x 128 and their two glow masks (one mask more than the budget table asks for; parts and robe can share one sheet at the port).

**What moves while he stands still** (cube numbers in `model/moving_groups.json`). These are proposals, not animated in the preview:

| Group | Motion | Angle | Period |
|---|---|---|---|
| tail | sways back and to the side, each length later than the one before | 5 degrees | 64 ticks |
| train, three lengths | breathes outward, each at its own phase | 3 to 6 degrees | 80, 70, 90 ticks |
| half-cloak | as the train, wider when the arm lifts | 5 degrees | 76 ticks |
| pages | circle him slowly, bob | 360 degrees, 1 pixel | 400 ticks, 50 ticks |
| censer | swings from its chain | 8 degrees | 44 ticks |
| beard | follows the head late | 3 degrees | 60 ticks |
| ember in the crook | `orbit` lines of the mesh file | 1.5 and -3 degrees a tick | always |

## 2. The three designed effects

The kit has no separate ultimate. Pyre of the Last Library is the strongest active of the unique and has the longest cooldown, so it takes that place. Colours: ember ramp, oak, charcoal, parchment, one near-white. Three different main shapes: **bookcase, stone ring, open book.**

| Move | Gather | Act | Break | Peak quads |
|---|---|---|---|---|
| **Pyre of the Last Library** (reach 12, radius 7) | ticks 0 to 19: five bookcases with thick books rise out of the ground one after the other; a kerb of embers closes on the real radius of 7 | 19 to 38: they topple inward and lean on each other, the great fire stands up in the middle, two rings of tongues turn against each other, pages rise | 38 to 64: the cases burst into charred boards that fly out, fire sinks, pages climb | 300 of 300 |
| **Smoulder Ward** (radius 3.5, round him) | 0 to 14: twelve hearthstones are drawn round him in order, embers are pulled in | 14 to 40: six charred plates circle the other way at breast height (the cushion), a golden heart stands over him, low flames in the gaps | 40 to 56: the stones tumble outward and show the shove, plates split in two | 245 of 300 |
| **Burning Pages** (up to four foes) | 0 to 9: the last book opens over his left hand | 9 to 28: four pages fold into birds of fire, each on its own arc to its own foe | each page wraps its mark, a flame stands up, the strips fly off as ash; the book shuts at 34 | 156 of 160 |

Peaks: `source/quads.py`, every tick, 16 camera positions; it fails over the limit. Server cost: 1 packet for each; Burning Pages needs the four targets in it.
Worst case, 12 at once (the frame limit): 12 x 300 = 3600 quads, 14,400 vertices. No entities are spawned.

**To fit at the port:**
- The kit rows hit in one moment. If damage lands at tick 0, it comes before the bookcases fall. The hit should be delayed to about tick 24 (Pyre) and to each bird's arrival (Pages: ticks 22, 24, 26, 28), or the effect must be shortened. This is a rule change for the server side and the owner's choice.
- Smoulder Ward shoves at the cast today; in the effect the shove is the break at tick 40. Same choice.
- The heart must be drawn over **every** ally who gets hearts, about 15 quads each; only the sage's own is counted above. Cap it at 3 more allies and the peak is about 290.
- On a slope the kerb and stones float or sink: read the ground height once at the start, per case or stone, not per tick.
- At close range the Pyre encloses its victims. The gap between two cases stays about 3 blocks wide.

## 3. Every other move and its effect family

| Move | Effect family (one main shape each) | Budget |
|---|---|---|
| Ember Bolt (line 16) | **The coal itself**: the ember leaves the crook, its six crust plates open like a flower in flight, a row of short burning cracks stays on the ground. The crook is empty until it returns | 120 |
| Falling Sparks (circle 4) | **The great censer**: a brass censer the size of a man swings in overhead on three chain links, tips, and pours lit coals that bounce once and burst | 160 |
| Ash Storm (circle 6, blinds) | **Grey ribbons**: three thick ash ribbons wind round the spot at different heights and speeds, with charred flakes between. No flame and nearly no light, so it is never taken for a fire move | 160 |
| Rekindle (allies, radius 6) | **Hearth bowls**: a small brass bowl unfolds at each ally's feet, a warm golden tongue climbs to the chest, thin strands lead back to his staff | 160, at most 5 bowls |
| Hearth Keeper (passive) | three slow embers rise round each healed ally every 80 ticks | 9 |
| Everburning Hearth | the coal in the censer beats | 0, glow mask |
| Cloak of Cinders | the hems brighten while he burns or stands in fire | 0, glow mask |
| Scorching Presence | single sparks fall off the hem inside 4 blocks | 12 |
| Ember Sight | his eyes and the ember brighten in the dark | 0, glow mask |
| Withering Ash | charred flakes drift off the sleeves toward a weakened foe | 24 |

These are written designs only. They have no effect file and no render yet.

## 4. Steps to port after the owner's yes

1. **Setting first:** a client setting that brings the old skin, armour and effects back. Keep the old files; the new ones get their own names. `gacha_armour/cinder_sage.geo.json` is being edited by someone else at the moment: agree with them before touching it.
2. **Skin:** `model/cinder_sage.png` to `textures/entity/gacha/`. Normal arms, so no `SLIM` entry.
3. **Pieces:** parts to `gacha_parts/` + `cinder_sage_parts.png`, robe to `gacha_armour/` + `cinder_sage_armour.png`. Both use only bones and features `GachaBodyParts` reads (the tool gives no warning).
4. **Java, new:** a glow pass for the two `_glow.png`; sway for the groups in `moving_groups.json` (split those cubes into their own `ModelPart`; the file format has no place for it); `PlayerLod` so hair and props stop at 24 blocks and glow at 64. The skirts are leg cubes, so the armour slot switch hides them with the leggings.
5. **Staff:** `hearthwood_crook.txt`, `.png`, `_glow.png` to `weapon_meshes/` and `textures/entity/weapon/`; a new item appended at the end, an icon, the grip table, `WeaponEngravings` (suggested: magic_interference, barrier_piercing), a Better Combat staff file, and `cinder_sage` in `holdsOwnWeapon` / `holdGachaWeapon`. The `place` and `gripxyz` numbers are computed, not seen in a hand.
6. **Effects:** append `gem`, `face` and the unlit switch to `OrderMesh`; one new `VfxShape` at the end, the move in the seed; a layer that declares its true peak (300, 245, 156); then change the `.shape(...)` of the rows. Beyond 48 blocks draw only the kerb ring.
7. **Tests and admin:** `GachaNpcSkinFilesTest`, `GachaBodyPartsFilesTest`, `WeaponAttributesTest`, a quad-count test with the numbers above, a self-test, a command that plays each effect.
8. **A picture from the CI game client** before anyone calls it finished.

## 5. Checklist, honestly

Met: outline, skin check with 0 FAIL, face kept and free, hair at more than three angles, one-sided pieces, accent only on hems and props, glow mask, staff in his materials, quad budgets, daylight.
Open or weak:
- **Motion** is specified, not shown.
- **Walk check at 45 degrees:** skirts, book and censer walk with the legs and stay clear. The staff cuts through the right skirt when the staff arm swings back; the tool holds the staff stiff in the hand, so this must be looked at in the game.
- From his right front at 35 degrees the staff covers part of the face. The hand angle in the preview is set by hand; the game's own grip decides.
- "Different from every other follower" was compared with the Ember Archmage, Miren and the avatar sorcerers, not with the other followers' reworks, which are not finished.
- The dark charcoal pieces are close in tone at night; the glowing hems carry the outline there.

## 6. Rebuild

`python3 -B source/build_look.py` (skin, pieces, glow masks), `<python with bpy> -B source/build_staff.py`, `python3 -B source/closeups.py`, `python3 -B source/quads.py`, and `_tool/preview.py look|effect` with `source/before.json`, `source/after.json` and `effects/*.py`.
