# Weapons of the other followers: audit and remakes (PREVIEW, nothing is in the mod)

Start with `renders/overview_before_after.png`. Each weapon also has `renders/<id>_sheet.png` (before, front, side, 3/4, close) and
`renders/<id>_hand.png` (today in game, shipped model, remake, remake from the side with tip and butt in frame; on the follower's own skin, no
armour). The bow is shown at rest and at full draw, the shields also from 3/4 front, and the Golem keeps his sword in every picture.
`renders/glow_check_1.png` and `_2.png` show every glow at the top and the bottom of its pulse on dark and on sky; `renders/distance_64px.png` shows all nine 64 pixels tall.
All pictures are offline Blender renders, not the game.

## Audit: what they hold today (`gacha/FollowerGear.java`, `GachaFollowerEntity.holdGachaWeapon`)

FollowerGear gives only vanilla items: warriors and tanks a vanilla sword, archers a vanilla bow, **mages and healers nothing at all**.
Weapons already made for these followers are registered in the mod, but no follower is ever handed one.

| Follower | Holds today | Own weapon in the mod, unused | Problem with that model | Here |
|---|---|---|---|---|
| Cinder Sage (SSR mage) | nothing | Cantor's Cinderstaff | thick, short, dark, no aura | remade |
| Aurora Maid (SSR healer) | nothing | Aurora Lantern, Aurora Tonic Tray | hand props, no staff | new Aurora Crook, both props stay |
| Gale Lancer (SSR warrior) | iron sword | Zephyr's Sigh | club-thick shaft, 0.98 block long | remade |
| War-Doll Seraph (SSSR warrior) | diamond sword | Seraph Wing Halberd | thick shaft, 0.98 block long | remade |
| Dawnbreaker Knight (UR warrior) | netherite sword | Sunbrand | dagger proportions | remade |
| Void Fletcher (SSSR archer) | bow | Nightfall's Reach | plain arc; lies sideways in the hand; no draw stages | remade, with 3 draw stages |
| Stonehide Brute (SR tank) | iron sword | Cairnbreaker Maul, Monolith Shield | plain boxes | both remade |
| Clockwork Golem (SSSR tank) | diamond sword | Timekeeper's Bulwark | noisy face, hard to read as a clock | remade, held in the left hand, sword stays |

Followers with their own weapon already (Moonblade Dancer, Wavecaller Adept, Archmage, Winterfang, Hollow Star, Last Bulwark, Crimson
Sovereign, Veil Empress, Fenrir) belong to the other folders.

**Still without any weapon of their own: the 30 newer cards** (Hearthguard Squire to Grace of the First Dawn). By the same rules their
warriors, tanks and archers hold vanilla items and their 7 mages and 5 healers hold nothing. Not designed here.

## The remakes: kept, added

| Weapon | Kept from the shipped model | Added |
|---|---|---|
| Cinderstaff | thorned hoop, teardrop flame, three hymn pages, garland of fires, embers, two knots, red grip with gold bands | slim crooked branch, a few lit cracks, gold collar and foot, tassel; one lit note on each page. The flame is the brightest point |
| Aurora Crook | the whole lantern: gold roof, posts and base, pastel glass, three light hoops | silver crook, gold leaves, small lily and bow, two aurora ribbons; the lantern hangs from the hook |
| Zephyr's Sigh | jade leaf blade with two lit lines, gold wings, green shaft, all gold rings (the one mid grip too), white grip, vine with three white buds, ribbon with feather | slim shaft, small white and gold fins, wind gem, two wind ribbons |
| Seraph Halberd | two wings (five white over five lavender feathers each), lit quills, gold spines, steel spear, halo over the tip, porcelain shaft with two gold balls, navy grip with its inner gold rings, sash, bell foot | steel crescent edge on the forward wing; the rear wing is narrow and pointed; feathers fan out of the plane so the side has depth; blue gem |
| Sunbrand | sun disc with rays, two curved quillons with lit tips, blazing core, dark brown leather grip, gold pommel with a stone on each face | longsword blade with a ground bevel and a sunk fuller that holds the core, ring of twelve lit rays |
| Nightfall's Reach | dark violet limbs, gold tips, gold riser with a stone, lit string with its bead | recurve shape, gold spine, star on the riser, one fin and crystal a side, a small four-star line on each limb, 3 draw stages |
| Cairnbreaker Maul | cross-shaped stone head with the tall top stone, dark band, lit seams, raised panel, two gold neck rings, leather grip with five raised ridges, gold foot | bevelled blocks, iron striking plates with studs |
| Monolith Shield | stone slab, solid lit diamond, dark side frame (now the recessed channel round the slab), two leather straps with gold studs, gold head and foot rails | hewn border blocks, crown points, three patches of moss, a rune cut into the diamond, a grip on the back |
| Timekeeper's Bulwark | gold ring with dark ticks, copper corners, iron planks on the front, hour marks, one dark and one gold hand, lit hub | pale ring with twelve straight marks (4 long, 8 short), cog rim, corners became small gears, planks and grip on the back; the hands turn |

## Left out (your call)

No part is missing any more. What changed on purpose and cannot stay as it was:

- Slimmer proportions: shafts, the Sunbrand's blade and grip, and the Maul's head (about 17% narrower and shallower than the last preview, so it hides less of the body).
- Halberd: the two wings are no longer mirror images, because one of them is now the axe.
- Bulwark: the planks show inside the hour ring instead of over the whole face, so the clock can be read.

## Hold

Display values are the shipped ones, unchanged (rotation 0, -90, 55; translation 0, 4, 0.5; scale 0.85 in third person). `gripxyz` is the same as in the last preview and puts the
wrapped grip in the fist, like the original. Two weapons were turned to match the mod's "-x is forward" rule: the crook, so its lantern hangs under the
shaft, and the bow, whose shipped string pointed out sideways and now faces the archer. Shields use the game's `ShieldFrame` fit.

## Glow and aura

- **Glow skin** (`<id>_glow.png`): additive and full bright, only on flames, cracks, runes, quills, gems, core and string.
- **Aura:** a clean stepped halo that hugs the outline. Each step is a copy of the part, pushed out a little and turned inside out, in the glow layer of
  the same mesh. The glow is drawn with back faces hidden, so only the rim beyond the outline shows, never a film over the weapon. Two to four steps, each weaker.
  Read from the render code, this needs no new Java; it has not been seen in a game. No particle entities, no network traffic.
- **Colours:** Sunbrand gold to orange (widest and strongest, it is the UR), halberd ice blue on the edges and pale gold on the halo, Maul amber at the seams only,
  Cinderstaff ember orange, Crook ice blue, Zephyr jade, bow violet and faded out before the tips. The two shields have no aura shell, only lit parts and a painted light around them.
- **On a bright sky** an additive glow always turns paler: the gold and orange halos go near white there. They still read, but the colour shows best at dusk, indoors or against terrain.
- **Moving parts:** existing `orbit` lines, a few drifting motes (none on the Maul and Monolith), the aurora and wind ribbons, the halo and the clock hands.
- **Pulse:** the `glow` line breathes between 0.60 to 0.72 (by weapon) and 1.0. The sheets show the peak; `glow_check` shows both ends.
- **Hanging parts** (tassel, wind ribbon and feather, lantern, bow tails, sash) are built toward the ground at the angle the weapon is held, so they look bent sideways on the upright sheets.
- Each staff has its own idea: a burning hymn in a thorn hoop, and a lantern on a crook. Neither repeats the Wavecaller or Emberwake orb.

## Quad budget (mod limit 2800 per mesh)

| Weapon | Shipped quads | Remake quads | Drawn per frame, moving parts counted twice | Length, blocks |
|---|---|---|---|---|
| Cinderstaff | 1504 | 1550 | 1590 | 2.44 |
| Aurora Crook | 552 (lantern) | 1928 | 2000 | 2.21 |
| Zephyr's Sigh | 517 | 926 | 1006 | 3.10 |
| Seraph Halberd | 2492 | 2244 | 2564 | 3.38 |
| Sunbrand | 856 | 1806 | 1846 | 1.73 |
| Nightfall's Reach | 375 | 1456 (each draw stage too) | 1488 | 1.58 |
| Cairnbreaker Maul | 157 | 948 | 948 | 1.74 |
| Monolith Shield | 272 | 1107 | 1107 | fitted by the game |
| Timekeeper's Bulwark | 1110 | 2528 | 2613 | fitted by the game |

Skins are 256 x 256. Worst case is the Bulwark; 20 Golems in view is about 52,000 quads a frame. The aura shells cost quads (most on the Sunbrand and halberd) but no extra draw calls. These meshes have no low-detail version, so
add one for the Bulwark, or skip orbit and glow beyond 24 blocks, before shipping. Server cost: none beyond one or two item stacks per summon.

## Port steps (after approval)

1. Copy the approved `meshes/*.txt` to `weapon_meshes/`, and the `.png` and `_glow.png` files to `textures/entity/weapon/`. Keep the old set under a client
   setting, as `visual.upgrade` does. `orient manual` is already in the files.
2. Aurora Crook only: register the item (`NUItems`, model json + icon, lang, `weapon_classes.json` = staff, `WeaponGrades`, `WeaponEngravings`, Better Combat file).
3. Hand them out: extend `holdGachaWeapon` and `holdsOwnWeapon` for the eight cards (Stonehide: maul + shield; Golem: keep the sword, shield in the off hand),
   through `FollowerGear.engraved`, drop chance 0. Put it behind a server setting that restores today's vanilla items.
4. Check that the Void Fletcher's AI still shoots with a `MagicToolBow`-type item, that the draw stages switch on a mob, and that the Bulwark's grip does not
   clash with the straps the game draws itself (`ShieldStrapRenderer`).
5. Render new inventory icons only if wanted; the old ones stay by default.
6. Run `tools/weapon_grip/grip_table.py --write`, `tools/safe_additive/scan_textures.py`, `tools/relics/bow_size.py --table`, then the full test sweep.
7. Add a self-test that each of the eight cards holds its weapon, and an admin way to re-equip a follower.
8. Look at it in a game first of all for the aura shells (rim only, no film over the weapon), then: both hands, first person, Better Combat swings, blocking, item frame, a shader pack.

## How it was made

- **Scripted, not hand-modelled.** `source/weapons.py` and `source/kit.py` build the geometry with Blender 5.3's Python module (no window) and paint the
  pixel skins with numpy. No `.blend` file was saved and Blockbench was not used.
- `source/render.py` uses Blender Cycles only to draw the finished mesh files with the game's item light formula.
- Run with a Python 3.13 that has `bpy`, `numpy` and `pillow`: `weapons.py [id]`, `render.py sheet|hand|aura|distance|overview [id]` (run `overview` after `sheet`).
- The vanilla sword and bow in "today in game" are stand-ins drawn for the picture.

## Not checked

- Nothing here was seen in a game: first person, blocking pose, swings, armour on the figure, item frames, real bloom or shader packs.
- Thin bright lines inside some auras on the close-ups come from the offline renderer drawing shared shell edges twice. They should not appear in the game, but that is not proven.
