# Dawnbreaker Knight (UR, warrior): look and effects, proposal

**Preview only. Nothing here is in the mod; the owner decides.** Every picture is an offline render, not a picture from the game.

| Sheet | Shows |
|---|---|
| `look_before_after.png` | today above, proposal below, same scale |
| `motion.png` | wings, halo, cape and sash at three idle moments, and limbs at 45 degrees |
| `fx_eternal_daybreak.png`, `fx_aegis_of_morning.png`, `fx_judgement_beam.png` | three moments each, dusk and daylight |

## 1. Today, against the standard

| Point | Today | Verdict |
|---|---|---|
| Outline | a gold box with a small crown. The card's helm, wings, halo and flying cape are missing | fails |
| Colours | gold on gold; the card is white plate with gold edges | fails 60 / 30 / 10 |
| Hair | painted on, no cubes | fails |
| Face | dark skin, amber eyes, black hair | good, **kept** |
| Weapon | `FollowerGear` hands him a vanilla **netherite sword**. His card weapon Sunbrand is in the mod, but `holdGachaWeapon` never puts it in his hand | fails |
| Sunbrand itself | good idea (sun guard, horns, lit gems), but 0.9 blocks long, and its sun hub is an open black hole from behind | remade |
| Moving parts, light | none | fails |

## 2. The new look

- **Head:** open white helm with the visor pushed up, brow gem, **his five-ray gold crown behind the visor**, curls falling out more on his left, a sun rosette with three feathers on his right temple only.
- **Behind him:** a solid gold halo with eight rays that hangs on the body, and two wings of seven feather plates each.
- **Body:** white cuirass with gold rays, a lit sun on an orange diamond, leather belt, white tabard with a rising sun, three-lame shoulders with an orange line.
- **Cape:** the orange cape in three panels, gold hem, cream lining, a gold sun on the back. A cream sash with half a sun hangs on his left hip only.
- **Sword, Dawnlight:** white blade, warm edge, a groove of light on both faces, a sun in the guard (closed on both sides now), gold horns with lit gems, a feather pair above each horn, gold claws, leather grip, sun pommel.

| Number | Value | Limit |
|---|---|---|
| Cubes on the skin | 79 (hair 8, halo 16, wings 16, cape 4, sash 1, plate 34) | 80 (UR) |
| Sword | 568 quads (Sunbrand today 856) | 2000 |
| Whole follower | 72 + 474 + 568 = 1114 quads | |
| `skin_check.py --geo`, both pieces | 0 FAIL | 0 FAIL |
| Glow mask | 3.3 % of the parts, 1.7 % of the plate | 5 % |

**Hold.** The grip point is the same fist as today, and the sheet uses the angle the game's display values give Sunbrand (100 degrees to the arm). The fist closes on the middle of the leather grip; on Sunbrand it sits lower, next to the pommel. Length 1.8 blocks: the top of the mod's own longsword range (1.4 to 1.8), so its weapon class need not change.

**Movement for the port** (numbers used in `motion.png`; no clip exists). Cube numbers are the file order in `x_body` of the parts file.

| Group | Cubes | Turns about | Swing |
|---|---|---|---|
| halo | 0 to 15 | 0, 30.5, 7.7 | turns steadily, 45 degrees in 8 s |
| wing, right / left | 16 to 23 / 24 to 31 | 2.4 to each side, 20, 4 | 9 degrees fore and aft, 3 up and down, 3 s |
| cape | 32 to 35 | 0, 23.8, 2.9 | 4 degrees, 3.6 s; about 16 more when he runs |
| sash | 36 | 4.4, 12.6, 0.6 | 6 degrees, 2.4 s; about 14 more when he runs |

### Kept, changed, left out (compared with what is in the mod today)

| Today | In the proposal |
|---|---|
| Five-ray crown, brow gem | kept, on the helm |
| Orange cape with gold hem | kept, wider |
| Orange chest mark, orange shoulder line | kept |
| Leather belt, tabard with orange and white, hip plates, knee and foot plates | kept, redrawn |
| Sunbrand's sun with rays, horns, gems, claws, pommel gem, glowing groove | kept, redrawn |
| Sunbrand's cool silver blade | **changed** to warm white, to match the plate |
| **Gold as the main plate colour** | **changed**: gold is now the edges and emblems, white the plate, as on his card and in the kit's own text |

**Left out:**
- the small gold strap plates on top of the shoulders, because the new top lame covers them;
- the leather squares on the belt, boots and shin plates; the belt itself stays leather;
- the white specks on the old gold gloves and boots.

If you want the golden plate back, it is a recolour of one table in `make_look.py`, not a new model.

## 3. The three main effects

One family, **light made solid from his own things**: his feather, his sun halo, his sword (`dawn_shapes.py`: `feather`, `halo`). Ramp: near-white, cream, sun yellow, gold, orange, a little red.

Eternal Daybreak is the unique's strongest active by price and reach: 12 blocks, 400 magicules, 90 s cooldown. Radiant Smite hits harder in one blow. Aegis is the defensive move. Judgement Beam is the ultimate's strongest.

| | Eternal Daybreak | Aegis of Morning | Judgement Beam |
|---|---|---|---|
| Main shape | a sun that climbs the rim behind him, with a ray to each of eight great feathers | four shields of three feathers | a 24-block Dawnlight of sun |
| Gather | 0 to 14: red sun on the horizon, feathers stand up one after the other on the real edge (12) | 0 to 10: feathers leave the wings and swing round him | 0 to 13: the blade grows out of his raised sword, light is drawn in |
| Act | 15 to 42: rays run down and hold; a wave rolls out from him at 18 and 32 | 10 to 31: they close; a wave runs out to the real 5 blocks; shields and waist halo turn against each other | 13 to 30: it falls and lands at 20. Its orange edges are the real lane (3.5 each side); rays jump up along both edges, a halo runs down it |
| Break | 42 to 60: rays snap, the sun falls apart in shards, feathers fly off | 31 to 44: every feather flies off alone | 30 to 56: the blade breaks from the tip back, loose feathers rise |
| Peak quads, 24 places | **297** | **262** | **243** |
| At the three pictures | 196 / 291 / 176 | 196 / 244 / 150 | 130 / 243 / 142 |
| Halos (in the peak) | 2 | 2 | 4 |

All need the **signature** budget (300, my proposal in STANDARD.md). One packet each. Vertices = quads x 4. Particles: 5 motes, 12 sparks and 8 sparks, all inside the counts above; no vanilla particles.

**Honest limits:** faces are sorted, not depth-tested, so where a ray passes a feather the wrong one can lie on top for a moment. The falling blade narrows at its point, so in the last quarter of the lane the hit area is wider than the blade; the rays on both sides show the true width. Only still pictures were looked at, not motion.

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
5. Tests that count cubes (the loader's own note says 18 and 19 at most) have to allow 45 and 34.

**Sword**
1. `dawnlight.txt` and its PNGs become the new mesh of the item `sunbrand` (same id, so its engravings and Better Combat file stay), old mesh kept behind the setting. The mesh needs the directives `grip 0.16` and `orient manual`, a scale for 1.8 blocks, and vertex normals (`qn` lines); this preview file has none of them.
2. Add `dawnbreaker` to `holdsOwnWeapon` and give `SUNBRAND` in `holdGachaWeapon`.
3. Refresh the grip table and golden, and the first-person size: the sword is twice as long as today.

**Effects**
1. `OrderMesh`: append `gem`, `face` and the unlit switch. `feather` and `halo` become methods of one `DawnbreakerLayer`, scratch vectors only.
2. One new `VfxShape` at the **end** of the list, the ability number in the seed, true vertex caps, a client setting back to the old shapes.
3. **Timing needs a decision.** `KitEngine.cast` hurts in the same tick it sends the effect. Here the blow comes at tick 18, 10 and 20. Either the server waits (bounded queue, cleared on death, logout and dimension change), or the client starts at the act moment and the warning is lost. The row also sends 14 to 40 ticks, and these need 60, 44 and 56.
4. The domain's status effects last 15 s, but it hits once, not in pulses as its text says. The two waves are for the eye only.
5. Eternal Daybreak needs about 10 blocks of open sky: lower the sun under a roof (one client ray at the start). Aegis follows him (`sendFollowing`, as today).
6. Worst case 60 followers: 12 full effects x 300 quads = 14,400 vertices a frame, the rest one ring. No entities, no block changes.

**Also needed:** `GachaNpcSkinFilesTest`, `GachaBodyPartsFilesTest`, a quad-count test, a self-test, an admin trigger per effect, and a picture from the CI game client.

## 6. What was made with what

| Thing | Made with |
|---|---|
| Sword | **Blender's Python module** (5.3.1, no window), by script `make_sword.py`; `dawnlight.blend` kept. Colours painted by the script, not baked |
| Skin, hair, wings, halo, cape, plate, glow masks | **Script-made (fallback)**: `make_look.py` with the guide's `skin_kit.py`. Not Blender, not Blockbench; no `.bbmodel` |
| Effects | Script in the tool's `Fx`, to be rewritten as **Java shapes** |
| Pictures | `../_tool/preview.py` through `render.py`, which only moves the ground haze farther away |

Rule 19 asks for armours rebuilt in Blender. This one is not; say if you want that before the port.

Run again: `python3 -B make_look.py && python3 -B render.py && python3 -B check_budget.py`. `make_sword.py` needs a venv with bpy.
