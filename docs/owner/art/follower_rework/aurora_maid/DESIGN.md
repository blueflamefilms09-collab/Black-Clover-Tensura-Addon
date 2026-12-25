# Aurora Maid (SSR, healer): look and effects, proposal

**Preview only. Nothing here is in the mod; the owner decides.** Every picture is an offline render from `_tool/preview.py`, not a picture from the game.

| Sheet | Shows |
|---|---|
| `before_after.png` | today above, proposal below |
| `look_details.png` | the proposal, front and back, enlarged |
| `walk_check.png` | arms at 45, legs at 22 degrees |
| `fx_borealis_blessing.png`, `fx_aurora_curtain.png`, `fx_ribbon_lash.png` | three moments each, dusk and daylight |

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

- **Head:** blue hair that turns pink at the tips, in streams that blow to both sides; fringe and side locks; pleated white maid's cap; white lily with two teal tails on her right.
- **Body:** teal dress with puff sleeves, a glowing gem on the chest bow, a bell skirt in tiers with lace, a white apron with a gold lily, a big white bow and two teal tails behind.
- **Her own thing:** the aurora ribbon floats behind her shoulders, aqua to violet, with a lit thread.
- **Hands:** lantern in the right, tray with the healing draught on the raised left, as on the card.

| Number | Value | Limit |
|---|---|---|
| Cubes on the skin | 45 (hair and ribbon 21, dress 24) | 45 (SSR) |
| Lantern + tray | 552 + 458 = 1010 quads (the sheet's footer counts only the lantern) | 2000 |
| Whole follower | 72 + 270 + 1010 = 1352 quads | |
| Skin colours | 35 | 25 to 60 |
| `skin_check.py`, skin and both pieces | 0 FAIL | 0 FAIL |
| Glow mask | 4.2 % of the hair and ribbon piece, 0.3 % of the dress | 5 % |

### Carried over from today's version
Slim arms, blue hair, violet eyes, blush, teal sleeves, white shoulders with the pale aqua edge, gold bow on her left side, white chest with gold buttons and teal tabs, gold waist belt, gold cuffs, white gloves, white-and-gold lace bands on the skirt, white front panel with gold, teal tails with gold behind, gold on the shoes.

### Left out or changed: please say yes or no

| Today | In the proposal | Why |
|---|---|---|
| Big gold boots with teal fronts | dark shoes with a teal bow and one gold band | the skirt covers the legs, and the card has dark shoes |
| Gold side panels on the chest | teal sides; gold stays on belt, buttons and cuffs | gold was as strong as the main colours |
| White back of the dress | teal, mostly behind the hair | card |
| Teal waist bow with a gold middle | white bow, gold middle, teal tails | card |
| Small pink edge on the skirt | pink is in the hair and the ribbon instead | no free row of pixels |

### The tray
The mod's Aurora Tonic Tray has 2046 quads, so with the lantern it is over the limit. The light tray keeps its round flask, white-and-gold band, gold collar, cork, gold on the tray and its floating sparks (three white, one pink). New are the bow and the teacup. The green shine on the plate is left out. The item players can own stays as it is.

### Movement for the port (written down only, no clip exists)

| Group | Cubes, in file order | Swing |
|---|---|---|
| hair, middle | parts `armorHead` 1 to 3 | 4 degrees, 2.6 s |
| hair, right streams | parts `armorHead` 4 to 6 and 10 to 11 | 7 degrees, 2.1 s |
| hair, left stream | parts `armorHead` 7 to 9 | 6 degrees, 2.3 s, half a beat later |
| aurora ribbon, two halves | parts `armorBody` 1 to 3 and 4 to 6 | 10 degrees in opposite directions, 3.4 s |

## 3. The three main effects

The family is **cloth with thickness**: her ribbon and the aurora are folded sheets whose pieces share their corners (`aurora_fx.py`, `sheet`). With it come her lily, her lantern and gold hoops. Colours: teal, aqua, violet, pink, gold, one near-white.

The kit marks no separate ultimate. Aurora Borealis Blessing is the unique's strongest active and stands in for it.

| | Aurora Borealis Blessing (heal, 10) | Aurora Curtain (guard, 4) | Ribbon Lash (line, 12) |
|---|---|---|---|
| Main shape | her lantern, large in the sky, with three folded aurora curtains round it | two ribbons winding against each other into a bell, a lily on top | one twisting ribbon with a gold thread and a lily bud at the tip |
| Gather | 0 to 12: the lantern leaves her hand and grows overhead | 0 to 14: the ribbons wind down round her | 0 to 8: the ribbon rolls up beside her |
| Act | 12 to 38: curtains open above head height; small crystals mark the ten blocks; drops of the draught fall | 14 to 28: lace hem lands; a gold hoop runs out to the four blocks, where foes are pushed | 8 to 23: cracks out, three loops close on the foe |
| Break | 38 to 52: curtains tear fold by fold, lantern comes apart | 28 to 40: ribbons burst into scraps | 23 to 34: scraps scatter, the loops spring open |
| Quads at the three pictures | 225 / 278 / 207 | 209 / 244 / 250 | 32 / 203 / 215 |
| Peak quads | **280** | **252** | **216** |
| Halos (in the peak) | 2 | 2 | 2 |

All three fit the **signature** budget (300). Floating debris is small and counted: 5 drops, 6 sparks. No particles from the particle engine are used. Four of her casting the largest one at once: about 1,120 quads, 4,480 vertices.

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
4. **Hands.** Add `aurora_maid` to `holdsOwnWeapon`; give `AURORA_LANTERN` in the right hand and the tray in the left in `holdGachaWeapon`. The light tray needs its own display-only item or a mesh switch for followers. **Both need their own grip:** the items' present setting (turned -90 and 55 degrees, like a sword) would lay the lantern on its side. The lantern must hang by its ring from the fist; the tray must lie flat on the palm, with the left arm raised in the pose. Here the grip was set by hand.
5. **Effect shapes.** Append `face` with the unlit switch, `gem` and `sheet` to `OrderMesh`; one shape at the end of `VfxShape`, ability in the seed; one layer with `vertexBudget` 1200.
6. **Length and timing.** `KitEngine` sends LINE effects for 14 ticks, GUARD for 40 and HEAL for 30; these run 34, 40 and 52. The heal, the shield and the hit also happen in the same tick the effect starts. For the heal and the shield that is fine. For Ribbon Lash the hit should wait 14 ticks, or the gather must be cut to 2 or 3 ticks. That changes the fight, so it is the owner's decision.
7. **Place.** Guard and heal already follow her. The marks of the ten blocks must come from the ability's real radius, not a fixed number. The aurora hangs about 5 blocks up, so indoors it needs a lower version. Hide the held lantern while it is in the sky.
8. **Also:** old effects behind a setting, quad-count test, file tests, self-test, an admin way to trigger each effect, a picture from the CI game client.

## 6. Checklist, honestly

- **Look, met:** outline, face, hair in cubes at several angles, colours, glow, both hands filled, walk swing by eye.
- **Look, open:** movement is only described. The lantern tilts with the arm, it does not swing. There are ornaments on both sides of the head, because today's gold bow is kept next to the card's lily.
- **Effects, met:** solids with thickness, four layers and three speeds, readable in daylight, all under 300 quads.
- **Effects, open:** Ribbon Lash has a small gather, easy to miss from far away. The gold hoop of Aurora Curtain is thin in tall grass, and its ribbons cross in front of her chest for about 20 ticks.
- **Not seen in a game**, not tested with shaders, fog, first person or several players.

## 7. What made it (rules 14 and 15)

- Skin, hair, ribbon, dress: **script-made (fallback)** with `skin_kit.py` (`make_look.py`). Not Blender, not Blockbench, no `.bbmodel`.
- Light tray: geometry **scripted in Blender's Python module** (bpy 5.3.1, `make_tray.py`), `.blend` kept; its texture is painted by script, not baked.
- Lantern: the mod's own Blender-made mesh, not changed.
- Effects: Python shapes for the preview, to be rewritten as Java shapes.
- Rebuild: `python3 -B make_look.py`, then `python3 -B ../_tool/preview.py look after.json <out.png>`; effects with `preview.py effect fx_<name>.py <out.png> after.json` (`after_no_lantern.json` for the Blessing).

**New:** hair, ribbon, lily, dress, light tray, three effects, something in her hands. **Replaced if approved:** skin and armour piece (old ones stay behind a setting), three stock effects. **Kept:** everything in the list in section 2, the lantern, the owned tray item, the kit's numbers.
