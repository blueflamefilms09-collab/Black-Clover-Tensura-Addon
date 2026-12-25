# Sovereign of Hollow Stars (`hollow_star`, SUR, mage): look and effects

**Preview only. Nothing here is in the mod.** All pictures are offline renders of the shared tool, never a picture from the game.

| Picture | Shows |
|---|---|
| `look_before_after.png` | today's look above, the proposal below, same pose, same staff, same grip |
| `look_details.png` | face, hat from above, front, back, side, arms and legs at 45 degrees, arms lifted (front and back), the hollow in her chest |
| `look_grip.png` | the right fist on the staff from the front, the side and below; the lower row hides the hanging sleeve so the shaft can be followed |
| `look_eyes_option.png` | **a choice for the owner:** A the shipped eyes (used everywhere here), B clearer eyes |
| `fx_hollow_firmament.png`, `fx_orbit_ring_ward.png`, `fx_hollow_sun_pull.png`, `fx_galaxy_rain.png` | three moments each, at dusk and in daylight |
| `fx_closer.png` | three of the effects from closer to her, to judge the size |

## 1. The look

**Judged today.** Good and kept: the starry witch hat, the indigo and gold robe, the skin (passes `skin_check.py`), the staff. Too little for her rank: 18 cubes, a cone built like a stair, no hair outside the head, a flat slab as cloak, and nothing of the card's own ideas (halo of dead stars, hollow chest, floating cloth, moon charm).

| | |
|---|---|
| **Unchanged** | The skin, pixel for pixel. The Starless Orrery, its size and its place in the hand (0.12 of its length from the foot, 100 degrees to the arm, measured by `../weapons/hold_audit`) |
| **Kept, redrawn** | Wide brim with gold edge, gold band, violet hat end with the white tip, star specks, short star mantle, robe with gold borders, gold sash and sash tail, two open flaps with violet lining, dark star cloak with gold hem, gold bordered sleeves, violet cuffs with teeth, dark gold-striped boots, the two gold hair pins |
| **New: hat** | One bent line instead of a stair, a star clasp, a gold star hanging from the tip. Round it her **broken halo**: one leaning circle of ten even gold links with one gap (behind her right shoulder, where the lifted staff passes) and five dead stars 65 degrees apart in two sizes, the one at the front left still lit inside. The ring is her sign in every effect |
| **New: hair** | 14 cubes: fringe, two uneven side locks (gold band on the longer one), a long fall. No cube covers an eye |
| **New: body** | The hollow in her chest (an open box: thin gold rim with one break, dark walls, violet swirl on the far wall), pale cloth under the mantle, two pale veils of three overlapping lengths (4, 3, 2 wide) between hair and cloak, cloak in three falls, open hanging sleeves with violet lining, crescent moon with a small star on her left hip |

- **Outline:** bent hat, ring with stars, long hair, wide cloak.
- **Cubes:** 14 + 58 = **72** (limit 80). One 128 x 128 texture each for hair and armour.
- **Glow mask:** chest, lit star, clasps, moon: 37 of 6186 painted texels, 0.6 %. `hollow_star_parts_glow.png` is empty and need not be shipped.
- `skin_check.py --geo` passes for both pieces.

**Moved, not removed**
- The dark opening with gold clasps sat on the chest, where the hollow is now. It runs on below the sash, with the clasps showing on both sides of the tail.
- The sash tail is back in the centre, between the flaps, 2 px wide (shipped: 1 px, a little to her left). The flaps stand half a pixel further apart for it.
- The star mantle has its gold line at the neck and the unbroken gold hem again. It is 16 wide instead of 12, so it lies over both shoulders.
- The sleeves end under the mantle and are two pixels shorter; the cuffs sit higher, so the fist with the staff is seen (today the cuff hides it).

**Left out of the shipped look:** no part and no colour. What does change shape: the stepped cone of the hat is one bent line, the back slab is three falls, the cuff no longer covers the hand.
**Not taken** from the older card design in `../../npc_designs/hollow_star`: the dark veil over her mouth (it would cover the face) and the black hole in her palm (that hand holds the staff; the hole is the ultimate).

**Moving groups while idle.** Cube numbers are in `model/moving_groups.json`. Proposed numbers; only still poses were rendered.

| Group | Motion |
|---|---|
| ring, dead stars | ring 0.5 degrees a tick round its leaning axis; each star turns 1 to 2 on its own |
| hat end, hanging star | nods 3 degrees, period 66; the star swings 10, period 44, and must hang on the hat end |
| hair fall | 4 degrees, period 70, the lower lengths 8 ticks later |
| cloak falls, veils | 3 to 5 degrees, periods 74 to 90; 6 degrees, periods 100 and 103 |
| flaps, sash tail, moon | 3, 6 and 9 degrees, periods 62, 50, 46 |
| sleeve bells | follow the arm 6 ticks late |

**Eyes.** The new hair leaves both eyes free, but the shipped ones are pale grey and lilac and still fade at a distance. Option B (`model/option_eyes.png`) changes 12 eye pixels (dark lash, white, violet iris) and clears 2 fringe pixels of the hat layer that lay on the lashes. It passes `skin_check.py`. **The owner decides; without a yes the skin stays as it is.**

**Weapon.** I made none and changed none. The shaft goes through the fist and about one pixel of the foot comes out below it, because the grip is that near to the foot. The hanging sleeve hides that bit from most sides. A remade Orrery exists as its own preview (`../weapons/rimefang_orrery`, made in Blender). Its fist sits on the same spot as the shipped one (0.228 above the foot in both), so it can be swapped in here without touching the pose. It is **not** shown on her because the owner has not said yes to it, and it changes parts of the shipped staff (four equal claws become a crescent, the bell and pendant at the foot become a spike). That choice belongs to that preview.

## 2. The signature effects

All are built from what she wears: burnt-out grey stars, broken open on one side with violet and white light inside (17 quads near, 9 for small ones), gold links with a gap, night plates.

| Move | Main shape | Gather / act / break (ticks) | Moves on its own | Peak quads |
|---|---|---|---|---|
| **Hollow Firmament** (domain, strongest active of Hollow Cosmos by cost and cooldown; radius 12 round her) | four constellations (crooked W, hook, ladle, swan) under a hollow star, on a broken gold ring, one side left open like her halo | 0-28 the ring closes on the ground, stars climb, links grow, four thick night plates close / 24-57 three dead stars drop and break / 58-80 links reel in, each plate breaks into three thick pieces | sky one way, crown star, joints, drops, plate pieces | 297 |
| **Orbit Ring Ward** (guard, 4 blocks) | six bent night plates, chest high, with a gold edge and a constellation in relief | 0-12 the ring of the hat sinks to her hips, the plates rise / 12-34 plates stand, four dead stars in the gaps, a second broken ring outside / 34-48 all of it is flung out to 4 blocks | two rings against each other, stars, plates | 227 |
| **Hollow Sun Pull** (Ultimate I, reach 24, radius 12) | black sun with a slab disc and her halo behind it | 0-26 opens, the halo is drawn link by link / 20-62 four curved streams of stone and light run from the 12-block edge into the disc / 62-72 falls in / 72-96 the halo snaps into its links, bent shell plates lit inside fly out, a raised broken ring runs to the edge | three belts at three speeds, halo the other way, streams, stones | 290 |
| **Galaxy Rain** (Ultimate II, reach 22, radius 12) | spiral galaxy that cracks in two overhead | 0-18 opens, a broken gold ring marks the 12 blocks / 20-26 cracks along a jagged gold edge / 23-86 nine stars fall, three or four in the air at once / 62-92 the halves drift apart, each still half a spiral | spiral, rim stars against it, halves, rain | 299 |

Peaks are the highest of 24 viewpoints at half-tick steps (`effects/check_budget.py`, limit 300; my own limit for the ward is 240, raised from 200 for the taller plates). The footers of the sheets look from four sides only, so they can print a few less. At most two soft halos each, the Firmament has none. No particles are needed; the falling pieces are part of the quads.

**Honest limits**
- Faces are sorted, not depth-tested. Where the sun's disc cuts the ball, or two glass slabs overlap, an edge can look stepped.
- The night plates of the dome are nearly solid (88 %). There are only four and the fields between them are open, but a player who stands right behind one sees little. Check this in the game first.
- The sheet shows the constellations best from the open side; seen edge-on their lines cross.
- From some sides a dead star shows only its closed crust; the light is in the broken side.
- The two Ultimates are shown 15 blocks in front of her, not at full reach. `effects/render.py` thins the tool's ground haze, because these areas are so wide.
- Only still pictures were looked at, no motion.
- The Firmament picture lasts 80 ticks, but its slow lasts 300. The dome would be gone long before the slow ends. Either show it again or hold the middle; the owner should choose.

## 3. Every other move

Not built yet. Each has its own main shape from `effects/star_shapes.py`. Quad numbers are targets, not measured.

| Move | Today | New effect family | Main shape | Target |
|---|---|---|---|---|
| Dead Star Bolt | `STAR_MAGIC` | dead star, thrown | One dead star per foe that spins faster as it nears; its shell opens on the hit and shows the light | 2 x 50 |
| Constellation Snare | `STAR_LINK` | gold links, flat | Five gold stars on posts, linked into a pentagram at knee height; it tightens | 130 |
| Void Step | `SPACE_TEAR` | night plates, door | Two tall slabs slide apart at the start, the same two close at the exit; chips are pulled back to the first | 140 |
| Black Hole | `DARK_BLACK_HOLE` | hollow, small | A **flat well**: four stepped rings sinking into the ground round a black ball, so it is not a small copy of the Ultimate | 200 |
| Meteor Swarm | `DEMON_METEOR` | dead stars, falling | Seven dead stars on slanted paths, each leaves a cracked shell standing in the ground | 240 |
| Singularity Lance | `STAR_LANCE` | light, thin | A white rod inside three violet collars that run along it one after the other | 110 |
| Star Tether | `STAR_WHIP` | gold links, chain | Real chain links, every fifth one a small star, that shorten towards her hand | 120 |
| Eclipse | `DARK_BLACK_MOON` | hollow, disc | A thick black coin slides over a pale one, high above; its rim stays lit | 150 |
| Nova Collapse | `STAR_DOME` | gold star, bursting | One large gold star folds its four points in, then they shoot out as a cross | 160 |
| Starfall Beam | `STAR_CONJ` | light, pillars | Three four-sided pillars, each with a dead star riding down it | 150 |
| Rift Gate | `SPACE_RINGGATE` | gold ring, standing | Two standing broken rings, night glass in them, the gaps turned to each other | 180 |
| Lens Ring | `MIRROR_PANE` | glass, curved | A belt of bent lilac panes at chest height that bow outward when they are hit | 150 |
| Gravity Well Mine | `GRAVITY_WELL` | dead star, buried | Half a dead star in the ground, its seam beating; it jumps up before the burst | 110 |
| Constellation Seal | `STAR_PANE` | crown stars | The five stars leave her hat, stand as a crown, and fall outward together | 170 |
| Sun Nova | `DARK_BLACK_HOLE` | hollow, wave | She stands in the sun: black petals open flat to 12 blocks with a lit edge | 260 |
| Dark Corona | `DARK_BLACK_MOON` | black fire | Tongues of black gems with violet cores in a slow ring that creeps out | 240 |
| Galactic Mending | `STAR_NODE` | galaxy, small | One small spiral over each helped ally (four at most) that lowers and unwinds round them | 4 x 45 |
| Crack of Stars | `STAR_WHIP` | the crack | The gold zigzag of Galaxy Rain runs along the ground; slabs of earth tip up on both sides | 230 |
| Aura and self passives | none | none | No effect: always-on shapes cost every tick. Black Sun Heart and Galaxy Heart brighten the chest's glow mask | 0 |

## 4. Into the mod, after the owner's yes

**Look**
1. The skin stays. `model/hollow_star_parts.geo.json` to `gacha_parts/hollow_star.geo.json`; her armour geo and `hollow_star_armour.png` get the new files. Old copies stay, a client setting switches back.
2. **The armour file is also the wearable set Starweaver Vestments**, so players would wear the new hat, ring and robe. Hair is in the parts file and stays hers alone. If the owner wants the set unchanged, load the new geo for the follower only.
3. Bone names, box UV and cube rotations are all ones `GachaBodyParts` reads: nothing is dropped. The groups are cube ranges, not bones, so nothing sways until they are split into `sway_*` child bones and the loader learns those.
4. Glow pass for `hollow_star_armour_glow.png`. No pieces beyond 24 blocks, no glow beyond 64 (`PlayerLod`).
5. The hat is 0.21 block taller than today's and the ring reaches past the brim. Look at name tags, doorways and first person when a player wears it.

**Effects**
1. `OrderMesh`: append `gem`, `face` and the unlit switch. Alpha faces already work. The relief of the ward and the stars on the night plates ask where the camera is, which a layer knows.
2. One new `VfxShape` at the **end** of the list, the ability number in the seed, one layer class with a shared mesh. Declare the true peaks times four as vertices. Skip shapes under 0.02 blocks: in the preview, pieces that have shrunk away still count.
3. The kit rows' `.shape(...)` name it. Old shapes stay behind the same client setting.
4. **Timing needs a decision.** `KitEngine` hurts in the tick it casts; these effects act after 10 to 72 ticks. Either the server waits (a bounded queue, cleared on death, logout and dimension change), or the client starts at the act moment and the warning is lost.
5. Sun and galaxy stand 6 and 11 blocks up: one client check for a roof at the start, then lower them.
6. Worst case: one packet a cast, no entities, no particles, at most 300 quads for each effect; beyond 48 blocks one ring.

**Also:** quad-count test, `GachaBodyPartsFilesTest`, `GachaNpcSkinFilesTest`, a self-test, an admin command that plays each effect, a CI client picture.

## 5. How it was made (rules 14, 15)

| Piece | Label |
|---|---|
| Skin | the shipped file, copied. Option B for the eyes: 14 pixels changed by `source/build_look.py` |
| Hair, hat, robe, glow masks | **Script-made (fallback)**: `source/build_look.py` with `npc_skin_guide/tools/skin_kit.py`. Not Blender, not Blockbench |
| Staff | the shipped model, made in Blender by an earlier session |
| Effects | Python shapes with the names of `OrderMesh`; in the mod they become **Java shapes** |

Rebuild: `python3 -B source/build_look.py`, `sh source/render.sh`, `python3 -B source/details.py`, `python3 -B effects/render.py`, `python3 -B effects/check_budget.py`.
