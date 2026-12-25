# Aurora Maid (SSR, healer): look and effects, proposal

**Preview only. Nothing here is in the mod; the owner decides.** Every picture is an offline render (`sheet.py`, built on `_tool/preview.py`), not a picture from the game.

| Sheet | Shows |
|---|---|
| `before_after.png` | today above, proposal below, same scale |
| `look_details.png` | the proposal enlarged from five sides, and the back of the dress without the hair in front |
| `hands_check.png` | close-ups of both hands |
| `walk_check.png` | arms at 45, legs at 22 degrees: with lantern and tray in the hands, and with empty hands |
| `fx_borealis_blessing.png`, `fx_aurora_curtain.png`, `fx_ribbon_lash.png` | three moments each, dusk and daylight. The plain figures are stand-ins for foes and allies |

## 1. Today, against the standard

| Point | Today | Verdict |
|---|---|---|
| Outline | box head, box body; the card's long hair, wide skirt, lily and ribbon are missing | fails |
| Hair | flat hat layer, blue only; the card runs from blue to pink | fails |
| Colours | gold is as strong as teal and white | fails 60 / 30 / 10 |
| Hands | **empty**. The mod already has her Aurora Lantern and Aurora Tonic Tray, but the game never gives them to her | fails |
| Moving parts, glow | none | fails |
| Skin check | 0 FAIL, 35 colours, slim arms, violet eyes, blush | kept |

## 2. The new look

- **Head:** blue hair that turns pink, one centre fall and two wide streams, the longer one on her right; a fringe in two locks that ends above the lashes; both violet eyes free, with dark lash and white. A low ruffled headband that goes down to the ears, with a thin gold thread. A white lily with a gold heart, seated in the hair on her right, two teal tails under it that hang behind the shoulder.
- **Body:** teal dress with puff sleeves, a glowing gem in the chest bow, a skirt in three ruffled tiers, each turned a little, with side panels that kick out at the hem. The white apron is painted on the top tier and lies as one panel on each lower tier. Off-centre at the waist: her small lily on a teal bow with a glowing drop.
- **Her own thing:** one aurora ribbon of eight pieces in a loose, uneven loop. One end floats in front under the tray, the other low behind the lantern. It turns over as it goes and carries one unbroken lit thread.
- **Hands:** lantern in the right, tray with the healing draught on the raised left, as on the card. The lantern hangs upright from a gold carrying loop that goes through the fist; the tray lies level on the hand.

| Number | Value | Limit |
|---|---|---|
| Cubes on the skin | 45 (hair and ribbon 21, dress 24) | 45 (SSR) |
| In the hands | lantern 600 (the mod's 552 + 48 for the carrying loop) + tray 458 = **1058 quads** | 2000 |
| Whole follower | 72 skin + 270 cubes + 1058 = **1400 quads** | |
| Skin colours | 36 | 25 to 60 |
| `skin_check.py`, skin and both pieces | 0 FAIL | 0 FAIL |
| Glow mask | 1.8 % of all painted pixels (5.5 % of the hair and ribbon piece, 0.2 % of the dress) | about 5 % |

The footers of the sheets print the same numbers.

**Gaps, measured in pixels, item to the nearest cube** (standing / arm 45 forward / arm 45 back): lantern to dress 1.0 / 0.6 / 0.0, lantern to ribbon 1.5 / 3.1 / 1.4, tray to hair and head bows 0.8 / 0.7 / 0.6. The lantern just touches the skirt at the end of the back swing. For this the lantern arm must be held 30 degrees out from the body while walking, and the tray arm must stay up.

### Carried over from today's version
Slim arms, blue hair, violet eyes, blush, teal sleeves, white shoulders with the pale aqua edge, gold bow on her left side, white chest with gold buttons and teal tabs, **gold side panels on the chest** (1 pixel each side), gold waist belt, gold cuffs, white gloves, white-and-gold bands on the skirt, white front panel, **white panel on the back**, **teal waist bow with a gold middle** (now with white inner loops), teal tails with gold, **pink edge on the skirt** (in the lace at the hem), **gold boots with teal fronts**.

### Left out or changed: please say yes or no

Nothing is left out for reasons of taste. Three things look different:

| Today | In the proposal | Why |
|---|---|---|
| Boots stand 5 to 6 pixels high and are fully seen | same gold and teal, only the lower 3 to 4 pixels are seen | the long skirt covers the rest |
| Gold frame round the long white front panel, which hangs to the feet | the white panel ends at the hem; the gold is one fine line above its lace | on a skirt in tiers the panel is in pieces, and a gold frame round each piece looks like three boxes |
| Back panel and waist bow are open to view | both are there, partly behind the long hair (see the last picture of `look_details.png`) | the hair falls over them |

### The tray
The mod's Aurora Tonic Tray has 2046 quads, so alone it is over the limit for both hands. The light tray keeps its round flask, white-and-gold band, gold collar, cork, gold on the tray and its floating sparks (three white, one pink). New are the bow and the teacup. The green shine on the plate is left out. The item players can own stays as it is.

### Movement for the port (written down only, no clip exists)

| Group | Cubes, in file order | Swing |
|---|---|---|
| hair, middle | parts `x_head` 1 and 2 | 4 degrees, 2.6 s |
| hair, right stream | parts `x_head` 3 to 5 | 7 degrees, 2.1 s |
| hair, left stream | parts `x_head` 6 to 8 | 6 degrees, 2.3 s, half a beat later |
| aurora ribbon | parts `x_body` 1 to 8 | the whole loop drifts 4 degrees and 1 pixel up and down, 3.4 s; both ends swing 8 degrees against each other |
| lantern | the item | swings 6 degrees from the fist, a little behind the arm |

## 3. The three main effects

The family is **cloth with thickness**: her ribbon and the aurora are folded sheets whose pieces share their corners (`aurora_fx.py`, `sheet`). With it come her lily, her lantern and gold hoops. Colours: teal, aqua, violet, pink, gold, one near-white.

The kit marks no separate ultimate. Aurora Borealis Blessing is the unique's strongest active and stands in for it.

| | Aurora Borealis Blessing (heal, 10) | Aurora Curtain (guard, 4) | Ribbon Lash (line, 12) |
|---|---|---|---|
| Main shape | her own lantern, large in the sky (glass, six posts, dome, white hoops, hanging ring), with three folded aurora curtains round it | two ribbons that fall like a drawn curtain, a lily with a gold heart on top | one twisting ribbon with a gold thread and a lily bud at the tip |
| Gather | 0 to 12: the lantern leaves her hand and grows overhead | 0 to 14: the ribbons swing down at her sides and cross only behind her | 0 to 8: a spool about two blocks wide turns in front of the raised hand, gold thread round it, bud already lit |
| Act | 12 to 38: the curtains open, folds differ in depth and height, colours run into each other; a thread of light goes down to each ally and ends in an open lily at its feet; five lilies stand at the ten blocks | 14 to 28: a closed lace ruffle under a gold band; a standing band of lace with a gold rim and five lilies runs out to the four blocks, where foes are pushed | 8 to 23: cracks out, the bud opens on the foe's chest, three bands close round knees, waist and chest |
| Break | 38 to 52: the curtains tear, every piece goes its own way, the lantern comes apart | 28 to 40: ribbons burst into scraps | 23 to 34: scraps scatter, the bands spring open |
| Quads at the three pictures | 186 / 294 / 267 | 202 / 290 / 246 | 105 / 197 / 208 |
| Peak quads | **295** | **290** | **216** |
| Halos (in the peak) | 2 | 2 | 2 |

**How it is counted:** the highest number of any tick, seen from 16 camera places round her. The sheet and this table use the same count. (Before, the sheet looked from four places and this table from others, so the numbers differed by one or two.)

All three fit the **signature** budget (300), but the first two are close to it. The Blessing is counted with three allies; each further ally costs about 20 quads, so the port must show threads for the nearest three only. Floating debris is small and counted: 5 sparks, 2 falling drops of the draught (there were 5; the threads to the allies took the rest of the budget). No particles from the particle engine are used. Four of her casting the largest one at once: about 1,180 quads, 4,720 vertices.

## 4. Every other move

Not built or rendered yet; quads are targets. No move repeats another one's main shape.

| Move | Effect family and main shape | Quads |
|---|---|---|
| Silver Tray Draught (big heal, 6) | the silver tray, large and flat in front of her; the flask on it tips and pours one bright thread that splits to each ally | 150 |
| Healing Draught (heal, 6) | one flask thrown up; it bursts into six glass shards and a crown of drops | 100 |
| Lantern Flash (blind, 7) | the lantern's six gold shutters snap open, six light wedges sweep once round | 140 |
| Cleansing Tea (buff, 8) | a teacup pours itself; three curls of steam rise as thin ribbons | 90 |
| Lantern's Glow (passive) | the lantern in her hand brightens; foes keep the vanilla glow outline | 0 extra |
| Pastel Grace (passive) | the lit thread of her ribbon runs from pink to aqua | 0 extra |
| Silken Ribbon Ward (passive) | when the hearts come back, one ribbon loop closes on her waist for 10 ticks | 36 |
| Manor Hospitality (passive) | one lily bud opens at the feet of an ally when it is healed, 4 at most | 24 each |
| Nightlight Calm (passive) | two small gold fireflies near the lantern, only at night | 12 |
| Lullaby Drift (passive) | three pale notes made of small cubes drift outwards at knee height | 30 |

## 5. Port, after the owner's yes

1. **Loader first.** The Gale Lancer sheet found that `GachaBodyParts.build` turns cubes the wrong way about x and z. Hair, ribbon and bows here depend on it. Correct it for new files only, so the other followers do not change.
2. **Look.** Skin, `gacha_parts/` (geo, texture, glow mask) and `gacha_armour/` under new names; old files stay behind a client setting. The bones used are ones the loader reads, and the id is already in `IDS` and `SLIM`. Both pieces are under the cube limits of `GachaBodyPartsFilesTest`.
3. **To write in Java:** glow pass, sway for the groups in section 2 (they need bones of their own), levels of detail through `PlayerLod`.
4. **Hands.** Add `aurora_maid` to `holdsOwnWeapon`; give `AURORA_LANTERN` in the right hand and the tray in the left in `holdGachaWeapon`. The light tray needs its own display-only item or a mesh switch for followers. **Both need their own grip:** the items' present setting (turned -90 and 55 degrees, like a sword) would lay the lantern on its side. The lantern must hang by its loop from the middle of the fist and stay upright when the arm moves; the tray must stay level on the hand, with the left arm raised in the pose. The item renderer does not do this today. Here `sheet.py` does it, with the grip set by hand. The carrying loop (48 quads) is drawn by `sheet.py` for this preview; it is not in the mod's lantern.
5. **Effect shapes.** Append `face` with the unlit switch, `sheet`, and a `face` with one colour per corner (for the soft aurora bands; `ball` already does this inside) to `OrderMesh`; one shape at the end of `VfxShape`, ability in the seed; one layer with `vertexBudget` 1200.
6. **Length and timing.** `KitEngine` sends LINE effects for 14 ticks, GUARD for 40 and HEAL for 30; these run 34, 40 and 52. The heal, the shield and the hit also happen in the same tick the effect starts. For the heal and the shield that is fine. For Ribbon Lash the hit should wait 14 ticks, or the gather must be cut to 2 or 3 ticks. That changes the fight, so it is the owner's decision.
7. **Place.** Guard and heal already follow her. The marks of the ten blocks must come from the ability's real radius, not a fixed number. The aurora hangs 3 to 5 blocks up, so indoors it needs a lower version. Hide the held lantern while it is in the sky.
8. **Also:** old effects behind a setting, quad-count test, file tests, self-test, an admin way to trigger each effect, a picture from the CI game client.

## 6. Checklist, honestly

- **Look, met:** outline, both eyes free, hair in cubes at several angles, colours, glow, both hands filled and shown close up, walk swing with the items in the hands.
- **Look, open:** movement is only described. The skirt is still built from three boxes; the turned tiers and side panels soften the steps, they do not hide them. The ribbon bends in eight straight pieces, so at its two sharpest bends the corners show. There are ornaments on both sides of the head, because today's gold bow is kept next to the card's lily.
- **Effects, met:** solids with thickness, four layers and three speeds, readable in daylight, all under 300 quads, the gather of Ribbon Lash can be seen from the foe's side.
- **Effects, open:** the aurora bands are single see-through sheets, thinner than the other shapes. The lily above her in Aurora Curtain faces forward; from behind one sees its back.
- **Not seen in a game**, not tested with shaders, fog, first person or several players.

## 7. What made it (rules 14 and 15)

- Skin, hair, ribbon, dress: **script-made (fallback)** with `skin_kit.py` (`make_look.py`). Not Blender, not Blockbench, no `.bbmodel`.
- Light tray: geometry **scripted in Blender's Python module** (bpy 5.3.1, `make_tray.py`), `.blend` kept; its texture is painted by script, not baked.
- Lantern: the mod's own Blender-made mesh, not changed, drawn at 0.58 blocks. The carrying loop is script-made in `sheet.py`.
- Effects: Python shapes for the preview, to be rewritten as Java shapes.
- Rebuild: `python3 -B make_look.py`, then `python3 -B sheet.py look | before | details | hands | walk | before_after | blessing | curtain | lash`. The json files hold `held` for the hands, which only `sheet.py` reads.

**New:** hair, ribbon, lily, dress, light tray, three effects, something in her hands. **Replaced if approved:** skin and armour piece (old ones stay behind a setting), three stock effects. **Kept:** everything in the list in section 2, the lantern, the owned tray item, the kit's numbers.
