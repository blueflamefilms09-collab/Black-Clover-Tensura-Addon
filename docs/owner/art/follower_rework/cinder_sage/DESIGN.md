# Cinder Sage (SSR mage): look and ability effects, proposal

**Preview only. Nothing here is in the mod.** All pictures are offline renders made with `_tool/preview.py`, not pictures from the game.
Sheets: `look_before_after.png`, `look_after_details.png`, `effect_pyre_of_the_last_library.png`, `effect_smoulder_ward.png`, `effect_burning_pages.png`.

## 1. The look

**Rule used: the look that is in the mod today is the base, and new things are added on top.** Kept as they are: face, grey brow, amber eyes, black robe with four gold clasps, high black collar, orange-framed yoke, two orange-edged stoles, gold tag on his left, gold belt, black and ember striped sleeves with orange cuffs, back panel with the ember marks down the spine, boots. 14 of the 16 shipped cubes are in the new file with their own pixels (`build_look.py` stops if one is missing); the other two are under "Left out".

What was missing today: hair as cubes, something of his own (book, censer, pages), the card's crimson cloth, a staff.

| Added | Cubes | What it is | Made with |
|---|---|---|---|
| Hair | 10 | crown cap, three fringe strands set into it, two uneven side locks from the temple, crimson and gold tie, three lengths that fall close to the back. Dark roots, light tips | script (`skin_kit.py`), fallback |
| Beard | 3 | side whiskers, middle, point: three depths, stepped, ends above the first visible clasp | script, fallback |
| What is left of his library | 0 cubes, 277 quads | the last grimoire, open and burning at one corner, over his left shoulder, with a leaf that turns to and fro; four burning pages round him (one of them black with gold signs) | Blender (`make_library.py`, `model/last_library.blend`) |
| Crimson half-cloak | 3 | left side only: shoulder, side, long back length | script, fallback |
| Bell sleeve, right and left | 2 | cut open in front, so that the striped sleeve and the cuff stay visible | script, fallback |
| Skirts | 2 | walk with the legs, carry the red and gold band of today | script, fallback |
| Train | 2 | one plum length at each side of the shipped back panel | script, fallback |
| The last book | 2 | flat on his left hip: spine to the front, cover with brass corners outward, page block, strap | script, fallback |
| Censer | 1 | hangs from the middle of the front belt, away from the staff | script, fallback |
| Weapon: the Hearthwood Crook | mesh | grown black staff, a hook round a broken coal, six crust plates, six circling sparks | **Blender 5.3.1 Python module (bpy), scripted, no window**; pixels painted by the script, not baked. `.blend` and `.glb` kept |

No piece was made in Blockbench (not installed here).

**Burning hems** have one order everywhere: cloth, charred row, thin dull ember line, a few missing pixels. They are only on skirts, train, cloak and bell sleeves. The strong orange belongs to the shipped trim.

**The staff.** The hook is 22 % smaller than in the first try, two twigs and one thorn instead of seven, no yellow tips; bright yellow is only in the coal and its sparks. He holds it like the Ember Archmage holds hers: level, pointing forward, with the arm in the game's item pose. The shaft goes through the middle of the fist, the hand is bare and the crimson grip shows on both sides of it. His card shows the staff in the left hand; the game's main hand is the right.

**Numbers.** 45 cubes (SSR limit 45). Staff 312 quads in the file, 390 drawn (limit 2000). With the skin about 730 quads. Light: 36 of 4,543 painted texels of the pieces, under 1 %. Textures: 64 x 64, two of 128 x 128, two glow masks (one more than the budget table asks for).

**What moves while he stands** (cube numbers in `model/moving_groups.json`; proposals, not animated in the preview):

| Group | Motion | Angle | Period |
|---|---|---|---|
| tail | sways back and to the side, each length later than the one before | 5 degrees | 64 ticks |
| train_right, train_left | breathe outward, each at its own phase | 3 to 6 degrees | 70 and 90 ticks |
| half_cloak | as the train, wider when the arm lifts | 5 degrees | 76 ticks |
| grimoire | hovers, turns a little; its leaf goes from side to side. Taken away while Burning Pages opens the book over his hand | 9 and 40 degrees, 1.1 pixels | 150, 90 and 110 ticks |
| pages | circle him on a round that is low in front and high behind, clear of staff, book and cloak; each flutters and bobs. Taken away during the moves, where his lifted cloak would cut through them | 360 degrees | 400 ticks |
| censer | swings from its chains | 6 degrees | 44 ticks |
| beard | follows the head late | 3 degrees | 60 ticks |
| coal and sparks in the crook | `orbit` lines of the mesh file | 1.5 and -3 degrees a tick | always |

### Left out, moved or covered (the owner decides)

**Left out of today's look:** the two shin plates (cubes 4 x 5 x 4). The new skirts lie exactly there. Their red and gold band is painted on the skirts at the same height.

**Moved, same pixels:**
- Sleeves up by 4.2 and cuffs up by 5 pixels, and the painted sleeve hem of the skin by 2 to 3. Today the cuffs hang below the hands and hide them; no hand could be seen on a staff.
- The two stoles and the gold tag now move with the legs instead of the body, so no knee comes through them.

**Still there, partly covered:** the upper half of the boots under the skirts, the top ember mark on the back behind the hair, the left striped sleeve under the crimson cloak when seen from his left, the middle of the yoke behind the beard.

**Dropped from my own first try, never in the mod:** the hood on his back (the shipped high collar is back in its place), the layered cape on his right shoulder, the painted crimson sash and prayer cord.

### What keeps him apart from the Ember Archmage

Both are fire mages with a staff that has a glowing centre, burning hems and a ward ring. These differences are deliberate and must stay:

| | Cinder Sage | Ember Archmage |
|---|---|---|
| Idea | a fire that is going out: ash, coal, burnt paper | a fire at its height: phoenix, crown, feathers |
| Outline | low, bent toward the ground: beard, tied tail, cloak on one side, book and censer at the belt | tall: flame hair, floating crown, bird on her shoulder, plume train |
| Colours | black and grey, orange only as an edge, crimson on one side | crimson and gold over the whole figure |
| Light | under 1 %: small coals | flames in hair, crown and hems |
| Staff | crooked black wood, open hook, small coal in a dark crust | gold, blazing orb with a halo and feathers |
| Ward | low broken brick hearths on the ground, book covers at hip height, a heart of coal | one gold ring, tall feathers, red gems |
| Effect shapes | bookcase, brick hearth, book and paper birds | bird, crown, crater with a throne |

## 2. The three designed effects

The kit has no separate ultimate. Pyre of the Last Library is the strongest active of the unique and has the longest cooldown, so it takes that place. Three different main shapes: **bookcase, brick hearth, open book.** They share one stepped flame (`effects/hearth.py`).

| Move | Gather | Act | Break | Peak quads |
|---|---|---|---|---|
| **Pyre of the Last Library** (reach 12, radius 7) | ticks 0 to 19: five bookcases rise one after the other; a kerb of broken charred stones, each with a live coal, closes on the real radius of 7 | 19 to 38: they topple inward, books and boards catch fire one by one, the great fire stands up in stepped tongues, dark ones outside, gold ones inside, turning against each other | 38 to 64: the cases burst into charred boards, the fire sinks, pages climb | 297 of 300 |
| **Smoulder Ward** (radius 3.5, round him) | 0 to 14: ten little hearths of broken brick light up in order, each with a coal in its hollow | 14 to 40: six charred book covers with spine and brass corners circle at hip height (the cushion); a heart of coal with a small flame hangs over him; low flames in every second hearth | 40 to 56: the hearths tumble outward and show the shove, the covers split at the spine | 295 of 300 |
| **Burning Pages** (up to four foes) | 0 to 9: the last book opens over his left hand, beside the face | 9 to 28: four pages fold into birds with head, beak, forked tail and jointed wings, each on its own arc to its own foe | each page tears into bent burning strips round its mark, three stepped tongues stand up round it; the book shuts at 34 | 158 of 160 |

The wooden dummies on the Burning Pages sheet stand for foes and are not part of the effect. At tick 9 they are left out, because they stand between the camera and him.
Peaks are counted by `source/render.py`: every tick, 32 camera places; it stops over the budget. Two of the three are close to the limit, so nothing can be added without taking something away.
Server cost: 1 packet each; Burning Pages needs the four targets in it. Worst case, 12 at once (the frame limit): 12 x 297 = 3,564 quads, 14,256 vertices. No entities are spawned. Loose embers: at most 8 at a time.

**To fit at the port:**
- The kit rows hit in one moment. If damage lands at tick 0, it comes before the bookcases fall. The hit should be delayed to about tick 24 (Pyre) and to each bird's arrival (Pages: ticks 22, 24, 26, 28), or the effect must be shortened. This is a rule change for the server side and the owner's choice.
- Smoulder Ward shoves at the cast today; in the effect the shove is the break at tick 40. Same choice.
- The heart must be drawn over **every** ally who gets hearts, about 25 quads each; only the sage's own is counted above. With 295 of 300 used, each further heart needs its own small effect or a higher limit.
- The Pyre is drawn 11 blocks away from him. Cast at his own feet, the nearest case would stand on top of him: keep a smallest distance of about 8 blocks, or leave out the cases that would touch the caster.
- On a slope the kerb and the hearths float or sink: read the ground height once at the start, per piece, not per tick.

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

1. **Setting first:** a client setting that brings the old skin, armour and effects back. Keep the old files; the new ones get their own names. `gacha_armour/cinder_sage.geo.json` is being edited by someone else: refresh `source/shipped/` from their version and run `build_look.py` again.
2. **Skin:** `model/cinder_sage.png` to `textures/entity/gacha/`. Normal arms, so no `SLIM` entry.
3. **Pieces:** parts to `gacha_parts/` + `cinder_sage_parts.png`, robe to `gacha_armour/` + `cinder_sage_armour.png`. Both use only bones and features `GachaBodyParts` reads (the tool gives no warning). If players can wear this armour too, the additions go into a file of their own for the follower.
4. **Java, new:** a glow pass for the two `_glow.png`; sway for the groups in `moving_groups.json` (split those cubes into their own `ModelPart`; the file format has no place for it); `PlayerLod` so hair and props stop at 24 blocks and glow at 64.
5. **Staff:** `hearthwood_crook.txt`, `.png`, `_glow.png` to `weapon_meshes/` and `textures/entity/weapon/`; a new item appended at the end, an icon, the grip table, `WeaponEngravings` (suggested: magic_interference, barrier_piercing), a Better Combat staff file, and `cinder_sage` in `holdsOwnWeapon` / `holdGachaWeapon`. In the hand: level (103 degrees from the arm's upward line), 3 degrees outward, grip point at 38 % of the length. The `place` line in the mesh file is computed for the icon, so the item file needs these hand values.
6. **Effects:** append `gem`, `face` and the unlit switch to `OrderMesh`, then `slab` and `flame` from `effects/hearth.py`; one new `VfxShape` at the end, the move in the seed; a layer that declares its true peak (297, 295, 158); then change the `.shape(...)` of the rows. Beyond 48 blocks draw only the kerb ring.
7. **Tests and admin:** `GachaNpcSkinFilesTest`, `GachaBodyPartsFilesTest`, `WeaponAttributesTest`, a quad-count test with the numbers above, a self-test, a command that plays each effect.
8. **A picture from the CI game client** before anyone calls it finished.

## 5. Checklist, honestly

Met: shipped look kept (see the list above); `skin_check` 0 FAIL on skin and both pieces; face free in all five views of the look sheet; hair at more than three angles; one-sided cloak, book and staff; the hand closes round the shaft; cube, quad and texture budgets; readable in daylight.
**Staff clearance, measured:** `render.py clear` tests the staff against every body, leg and head cube at eleven steps of the walk from -45 to 45 degrees and while he stands: no contact. The loose sparks are not counted. It needs the arm 6 degrees outward; with the arm straight down the hook touches the forward skirt at a swing of about 30 degrees back. The game halves the arm swing while an item is held, so 45 degrees is harder than the real walk.
Open or weak:
- **Outline:** from the front the staff points at the viewer, so the crook is foreshortened and is read best from the side. The figure itself is close to today's outline; hair, half-cloak and pages make the difference.
- **Staff side at a full swing forward:** from 40 degrees to his right the crook passes in front of the beard. That is the camera's line, not contact.
- **Motion** is specified, not shown.
- **Front of the belt is full:** clasp, gold tag, censer and book are close together. If the owner finds it too much, the censer is the first to move.
- **Budget is used up:** 45 of 45 cubes.
- **The hand in the game** is not seen. The preview puts the staff in the middle of the arm by calculation; the game's item values decide.
- **Compared only with** the Ember Archmage's finished sheet and Miren, not with every other follower's rework.

## 6. Rebuild

From `source/`: `python3 -B build_look.py` (skin, pieces, glow masks), `<python with bpy> -B build_staff.py`, then `python3 -B render.py` for all sheets and checks, or `render.py look`, `details`, `clear`, or one effect name. `STEP=4` counts quads roughly and faster.
`source/first_try/` holds the design from before the review, `source/shipped/` the files that are in the mod today.
