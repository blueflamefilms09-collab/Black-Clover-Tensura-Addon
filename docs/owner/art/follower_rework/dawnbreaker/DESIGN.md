# Dawnbreaker Knight (UR, warrior): look and effects, proposal

**Preview only. Nothing here is in the mod; the owner decides.** Every picture is an offline render, not a picture from the game.

| Sheet | Shows |
|---|---|
| `look_before_after.png`, `after.png` | today above, proposal below, same scale |
| `look_details.png` | the hold before and after from the side and the front; head and visor; strap square; hip; wing roots at rest and at both ends of the swing; boots |
| `motion.png`, `swing_check.png` | wings, halo, cape and sash at three idle moments; arms and legs at 45 degrees |
| `fx_eternal_daybreak.png`, `fx_aegis_of_morning.png`, `fx_judgement_beam.png` | three moments each, dusk and daylight |
| `alternative_dawnlight.png` | the other sword, see "Two swords" |

**Your decisions:** (1) this look, yes or no; (2) which sword, the remade Sunbrand (shown) or Dawnlight.

## 1. Today, against the standard

| Point | Today | Verdict |
|---|---|---|
| Outline | a gold box with a small crown. The card's helm, wings, halo and flying cape are missing | fails |
| Colours | gold on gold; the card is white plate with gold edges | fails 60 / 30 / 10 |
| Hair | painted on, no cubes | fails |
| Face | dark skin, amber eyes, black hair | good, **kept** |
| Weapon | `FollowerGear` hands him a vanilla **netherite sword**. His card weapon Sunbrand is in the mod, but `holdGachaWeapon` never puts it in his hand | fails |
| Sunbrand itself | good idea (sun guard, horns, lit gems), but 0.9 blocks long, and its sun hub is an open black hole on one side | remade by the weapon lane |
| Moving parts, light | none | fails |

## 2. The new look

- **Head:** open white helm with a gold brow band. The visor is pushed up, three pixels high, and ends in a gold hinge disc on each temple. Brow gem, his five-ray gold crown and the curls stay in sight.
- **Behind him:** a solid gold halo with eight rays, hung high enough that the helm stands clear in its ring. Two real wings: a bent gold arm, five long feathers of different length and three short ones over them, swept 30 degrees back.
- **Body:** white cuirass with a lit sun on an orange diamond, white tabard with one rising sun. **Gold plate as today** on shoulders, forearms, hips, knees and feet.
- **Cape:** the orange cape in overlapping panels, gold hem, cream lining, a quiet half sun low on the back. An orange sash with a half sun hangs on his left hip only.
- **Sword:** the Sunbrand as remade by the weapon lane (`../weapons/gear_lower_ranks/`), not changed here.

| Number | Value | Limit |
|---|---|---|
| Cubes on the skin | 80 (hair 7, halo 16, wings 20, cape 6, sash 1, plate 30), today 29 | 80 (UR), so none is left |
| Sword | 1806 quads (today 856) | 2000 |
| Whole follower | 72 + 480 + 1806 = 2358 quads | |
| `skin_check.py --geo`, both pieces | 0 FAIL | 0 FAIL |
| Glow mask | 1.3 % of the parts, 1.9 % of the plate | 5 % |
| Smallest gap between a feather and the cape, running included | 0.52 pixels (`check_clear.py`) | 0.5 |

**Gold and white.** Gold is the limbs, crown and halo; white is helm, chest, tabard and wings. In the pictures gold still leads: roughly half of him, white about a quarter, orange the rest.

**Hold.** Same point and same angle as today: the middle of the fist is 0.17 blocks below the guard, the blade at 100 degrees to the arm. `look_details.png` shows both. The weapon lane's file has the line `gripxyz 0 -10.00 0`, which is 0.045 blocks (under one pixel) nearer the guard; for today's exact point it should read `gripxyz 0 -12.4 0`. I did not change their file.

**Two swords exist, you choose one.**

| | Sunbrand, remade (shown on every sheet) | Dawnlight (alternative) |
|---|---|---|
| From | the weapon lane | this folder |
| Guard | today's sun and two horns with lit gems | sun, two horns with lit gems, gold claws |
| Blade | silver with a groove of light and a flame glow round it | cool silver with a groove of light, no flame glow |
| Quads, length | 1806, 1.73 blocks | 536, 1.8 blocks |

`dawnlight_plain.*` is the corrected Dawnlight: no feathers in the guard, today's cool silver back. The first version with feathers and a warm white blade is still here as `dawnlight.*`. I would take the Sunbrand: it is his card's weapon and closest to today's.

**Movement for the port** (numbers used in `motion.png`; no clip exists). Cube numbers are the file order in `x_body` of the parts file.

| Group | Cubes | Turns about | Swing |
|---|---|---|---|
| halo | 0 to 15 | 0, 37.5, 7 | turns steadily, 45 degrees in 8 s |
| wing, right / left | 16 to 25 / 26 to 35 | 3.2 to each side, 22.4, 4.4 | 9 degrees fore and aft, 3 up and down, 3 s |
| cape | 36 to 41 | 0, 23.8, 4 | 4 degrees, 3.6 s; 8 more when he runs. More than 8 and it touches the wings |
| sash | 42 | 4.6, 12.6, 0.2 | 6 degrees, 2.4 s; about 14 more when he runs |

### Kept, changed, left out (compared with what is in the mod today)

| Today | In the proposal |
|---|---|
| **Gold plate** | kept on shoulders, forearms, hips, knees and feet. Chest, helm and tabard are **changed** to white, as on his card |
| Five-ray crown, brow gem | kept, on the helm |
| Gold strap squares with brown and orange on the shoulders | kept, painted on the top shoulder plate |
| Leather squares on belt, shins and the backs of the boots; leather belt | kept |
| White specks on gloves and boots | kept: on the wrist edge of the forearm plate and at the toes |
| Orange cape with gold hem | kept, wider |
| Orange chest mark, shoulder line, forearm mark | kept |
| Tabard with orange and white, hip plates, knee and foot plates | kept, redrawn |
| Sunbrand's sun, horns, gems, pommel, glowing groove, cool silver | kept, in the weapon lane's remake |

**Left out:** nothing that is in the mod today. From my own first draft the three temple feathers are gone, because the head was too busy.

## 3. The three main effects

One family, **light made solid from his own things**: his feather, his halo, his sword, and the sunray that stands on all of them (`dawn_shapes.py`). Each effect has its own main shape. Ramp: near-white, cream, sun yellow, gold, orange, a little red.

Eternal Daybreak is the unique's strongest active by price and reach: 12 blocks, 400 magicules, 90 s cooldown. Radiant Smite hits harder in one blow. Aegis is the defensive move. Judgement Beam is the ultimate's strongest.

| | Eternal Daybreak | Aegis of Morning | Judgement Beam |
|---|---|---|---|
| Main shape | a sun with eight straight beams | twelve feathers, closed to a shell of four shields | the Sunbrand made of sun, 24 blocks long |
| Gather | 0 to 14: a red sun climbs behind him, eight half-sun stones rise on the real edge (12) | 0 to 10: feathers leave the wings and swing round him | 0 to 13: the blade grows out of his raised sword |
| Act | 15 to 42: beams run down and end on the stones; a pulse of light slides down each at 18 and 32 | 10 to 31: they close at chest height, one shield in front, his face free; short gold sunrays run out to the real 5 blocks | 13 to 30: it falls and lands at 20. Sunrays stand up along both edges of the real lane (3.5 each side), larger and more orange towards the tip |
| Break | 42 to 60: beams snap, the sun falls apart in shards | 31 to 44: every feather flies off alone | 30 to 56: ten thick shards with a bright core, smaller towards the tip |
| Peak quads, 24 places | **299** | **219** | **123** |
| At the three pictures | 213 / 279 / 252 | 132 / 202 / 116 | 106 / 123 / 119 |
| Halos (in the peak) | 2 | 2 | 4 |

All fit the **signature** budget (300, my proposal in STANDARD.md); Eternal Daybreak has no room left. One packet each. Vertices = quads x 4. Particles are few but not gone: motes and sparks are inside the counts above; no vanilla particles.

**Honest limits:** faces are sorted, not depth-tested, so where a beam passes a stone, or two feathers cross, the wrong one can lie on top for a moment. The falling blade narrows at its point, so in the last quarter of the lane the hit area is wider than the blade; the rays on both sides show the true width. Only still pictures were looked at, not motion.

## 4. Every other move

Not built. Targets, not measured. No two share a main shape.

| Move | Today | Effect family | Main shape and moments | Target |
|---|---|---|---|---|
| Daybreak Cleave (line 10) | `LIGHT_BLADE` | sword | A thick crescent of light leaves the sword edge, orange outside, white inside. Short sun rays stand on its back. It breaks into five pieces | 120 |
| Wingbeat Charge (dash 9) | `WING_FX1` | feather | Two wings of light, three times his own, beat once and fold back along him; loose feathers mark the path and settle | 160 |
| Sunlance Volley (3 foes) | `HERO_SPEAR` | halo | Three rays unhook from his halo and fly; the halo shows the gaps until they grow back | 3 x 40 |
| Radiant Smite (burst 3.5) | `DIVINE_PILLAR` | sun column | A hexagonal shaft of light in four stacked drums that turn against each other comes down; rim stones tip outwards | 160 |
| Solar Flare (nova 10) | `LIGHT_FLARE` | halo | The halo snaps forward over him, its rays grow to ten blocks and break off. One bright moment, no strobing | 150 |
| Rally of Dawn (allies 12) | `DIVINE_SIGIL` | cloth | A solid standard with a cream banner and half a sun, planted beside him; a small sun rises on each helped ally | 120, plus 9 per ally (at most 4) |
| Lightbringer's Verdict (line 20) | `DIVINE_RAY` | sword | One straight sword of light, thrown point first. It stays over the foe as a small upright blade while the mark lasts, 20 ticks at most | 90 |
| Morning Star Dive (dash 14) | `FX_SPIRIT_NOVA` | star | He falls inside a five-point star shell with a tail of three gold bars; the shell bursts on the ground | 170 |
| Sunrise Reckoning (nova 11, ultimate) | `FX_SPIRIT_CATACLYSM` | horizon | Half a sun pushes up out of the ground under him, and its ring of thick plates is thrown outwards like petals | 260 |
| Solar Crown (allies 12, ultimate) | `DIVINE_HALO` | crown | His five-ray crown, large, comes down over him; a small copy settles on each ally and sinks in | 120, plus 25 per ally (at most 4) |
| Banner of Dawn, Dawn Sense, Holy Edge, Feathered Fall and the six other passives | none | none | No effect: they are always on and would cost on every tick. The glow masks may get brighter while Dawnlight Armour is on | 0 |

## 5. Into the mod, after the owner's yes

**Look**
1. `dawnbreaker.png`, `dawnbreaker_parts*`, `dawnbreaker_armour*` to `textures/entity/gacha/`; the geo files to `gacha_parts/` and `gacha_armour/`. He is already in `GachaNpcLook.IDS`. Old files stay under a new name behind a client setting.
2. **Loader fault, must be fixed first:** `GachaBodyParts.build` negates the x and z rotation of cubes the wrong way round (found in the Gale Lancer preview, read again here). His wings, visor and cape are made of turned cubes and would fold inwards. Correcting it changes every other follower with turned cubes, so check them all.
3. The loader draws groups as one block. Give it the four moving groups above, or the wings stand still. A glow pass for both `_glow.png` files does not exist yet either.
4. `PlayerLod`: no pieces beyond 24 blocks, no glow beyond 64.
5. Tests that count cubes (the loader's own note says 18 and 19 at most) have to allow 50 and 30.

**Sword**
1. If Sunbrand: follow the port steps in `../weapons/gear_lower_ranks/DESIGN.md`, with the grip line above. If Dawnlight: `dawnlight_plain.*` becomes the mesh of the item `sunbrand` and needs `grip 0.163`, `orient manual`, a scale for 1.8 blocks and vertex normals; the file has none of them. Either way the id stays, so engravings and Better Combat file stay, and the old mesh stays behind the setting.
2. Add `dawnbreaker` to `holdsOwnWeapon` and give `SUNBRAND` in `holdGachaWeapon`.
3. Refresh the grip table and golden, and the first-person size: both swords are about twice as long as today.

**Icons:** those in `../icons/dawnbreaker/` were drawn from the first look (white plate, Dawnlight). They must be checked again against the look and sword you choose.

**Effects**
1. `OrderMesh`: append `gem`, `face` and the unlit switch. `feather`, `sunray`, `halo` and `halfsun` become methods of one `DawnbreakerLayer`, scratch vectors only.
2. One new `VfxShape` at the **end** of the list, the ability number in the seed, true vertex caps, a client setting back to the old shapes.
3. **Timing needs a decision.** `KitEngine.cast` hurts in the same tick it sends the effect. Here the blow comes at tick 18, 10 and 20. Either the server waits (bounded queue, cleared on death, logout and dimension change), or the client starts at the act moment and the warning is lost. The row also sends 14 to 40 ticks, and these need 60, 44 and 56.
4. The domain's status effects last 15 s, but it hits once, not in pulses as its text says. The two light pulses are for the eye only.
5. Eternal Daybreak needs about 10 blocks of open sky: lower the sun under a roof (one client ray at the start). Aegis follows him (`sendFollowing`, as today).
6. Worst case 60 followers: 12 full effects x 300 quads = 14,400 vertices a frame, the rest one ring. No entities, no block changes.

**Also needed:** `GachaNpcSkinFilesTest`, `GachaBodyPartsFilesTest`, a quad-count test, a self-test, an admin trigger per effect, and a picture from the CI game client.

## 6. What was made with what

| Thing | Made with |
|---|---|
| Sunbrand | the weapon lane, by script in Blender's Python module; see its own DESIGN.md |
| Dawnlight, both versions | **Blender's Python module** (no window, no hand modelling), by script `make_sword.py` and `make_sword_v1_feathers.py`; `.blend` files kept. Colours painted by the script, not baked |
| Skin, hair, wings, halo, cape, plate, glow masks | **Script-made (fallback)**: `make_look.py` with the guide's `skin_kit.py`. Not Blender, not Blockbench; no `.bbmodel` |
| Effects | Script in the tool's `Fx`, to be rewritten as **Java shapes** |
| Pictures | `../_tool/preview.py` through `render.py`, which moves the ground haze farther away, puts the sword in the middle of the fist and draws the sword's glow shell from one side only |

Rule 19 asks for armours rebuilt in Blender. This one is not; say if you want that before the port.

Run again: `python3 -B make_look.py && python3 -B check_clear.py && python3 -B render.py && python3 -B check_budget.py` (several minutes). `make_sword.py` needs a venv with bpy.
