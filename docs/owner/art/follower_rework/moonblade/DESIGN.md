# Moonblade Dancer (`moonblade`, SR, warrior): look and effects

**Preview only. Nothing here is in the mod.** All pictures are offline renders of the shared tool, never a picture from the game.

| Picture | Shows |
|---|---|
| `look_before_after.png` | today's look above (with his **earlier** swords, from `classic_follower/`; the mod already has the new pair), the proposal below, same pose and cameras; front, three-quarter, both sides, back, and close-ups of face, both hands, belt, left hip and back strap |
| `motion.png` | three idle moments from the front and one from behind, then the largest walking swing (limbs at 45 degrees) from four sides |
| `fx_lunar_eclipse.png`, `fx_eclipse_step.png`, `fx_moonlit_waltz.png` | three moments each, at dusk and in daylight |

## 1. The look

**Judged today:** 0 cubes on top of the skin, so the outline is a plain player with a box head. `skin_check.py` fails (377 colours, 33 % invisible steps). Wide mouth and pink cheeks, headband broken up by the fringe. Little of the card is there: no tied-up hair, no headband ends, no coat, no moon.

**Kept from today, all of it on purpose:** dark violet hair, red headband, fair skin, blue eyes, pink cheeks and mouth (smaller), the blue jacket with its collar and white lapel at the neck, the grey breastplate with its upright red tab, even grey plates on both shoulders, white and grey bands on the arms, the silver strap over the back with the red stud, both brown belts and the gold buckle, the thin pale line at the shin (now the hem of the trousers), dark shoes. Right hand Waxing, left hand Waning.

**New (skin and pieces):**
- **Outline:** a tail in two strands that part and thin out to 1 pixel, a little to his right; two uneven red headband ends on the other side; wide cuffs; a split coat, long behind.
- **Head:** fixed head `asta` (headband), his blue eyes. The band is 2 pixels high and the fringe strands fall over it. Hair cap, fringe and side locks are cubes.
- **Breastplate:** two halves that meet in a ridge and tuck in towards the waist. A raised crescent of three pieces stands beside the red tab, with bare steel between them.
- **Only on one side:** on his right shoulder a crescent of two more plates over the corner of the grey plate, with a lit moon on the outer one; on his left hip the moon charm (raised crescent, dark half set back, red cord and tassel); on his right hip the cord's knot with two loops and two uneven ends.
- **Coat:** every panel starts under the belt. The two long back panels have two pieces each and bend; one short panel per side; the front strip lies on his right thigh and goes with the leg.
- **Arms and shins:** dark bracer with one red wrap; plain dark shin with one thin red cord, one gold pixel as shoe clasp.
- **Colours:** blue and indigo first, pale silver and grey second, crimson with a little gold as accent. Skin 58 colours, 0 FAIL.
- **Glow mask:** the crescents only, 7.0 % of the armour's painted surface, 2.0 % of the whole painted surface. `moonblade_parts_glow.png` is empty on purpose and need not be shipped.
- **Budget:** 15 + 30 = 45 cubes (SR limit 45), one 128 x 128 texture each for parts and armour.

**Moving groups while idle** (numbers used in `render.py`; sine swing):

| Bone | Hangs on | Forward / sideways | One swing | Extra when walking |
|---|---|---|---|---|
| `sway_hair` | head, pivot 0, 32.5, 3.5 | 5 / 4 degrees | 70 ticks | 14 back |
| `sway_ribbon` | head, 2.8, 29.8, 4.4 | 9 / 8 | 44 | 20 |
| `sway_coat` | body, 0, 13.5, 0 | 4 / 2.5 | 60 | 22 |
| `sway_charm` | body, 5.2, 13.6, -3.2 | 3 / 9 | 36 | 4 |

**Weapons:** none made here, none changed. The proposal shows the **approved** pair `../weapons/moonblades_v2` ("Moonblades approved"), which is already in the mod. `weapon_snapshot/` holds the same meshes and pictures (838 and 834 quads, the earlier pair 2376).
**Hold:** both old and new swords are drawn at the hand point and turn that I worked out from `models/item/w*_moonblade.json` and vanilla's hand layer, not set by eye: gripped at the same place, the same turn for both hands. In-hand length 1.25 (Waxing) and 1.11 (Waning) blocks, the earlier ones 1.10 for both. First person was not checked here.

### Left out or changed, for the owner to decide
- **Trousers:** today dark blue, now indigo like the card. The blue is on jacket and sleeves.
- **Eyes:** today one flat blue; now the guide's two-step blue with a dark lash.
- **Shoulders:** both grey plates are back and equal. The right one carries the moon crescent on top, so the two sides are still not the same.
- **Arm bands:** white and grey are kept but narrower, because the dark bracer with the red wrap sits between them.
- **Shin line:** the pale line is one pixel higher than today and thicker, because it is now the hem of the wide trousers. Today's blue shin plate is a plain dark shin.
- **Belt:** the pale band under the belt is still on the skin, but the new red cord and the coat hide most of it.
- **Taken out of my own first draft** (never in the mod): separate belly plate, crown tufts, third tail strand, the tail as one thick chain.
- **Stock effect shapes** (`LIGHT_FLARE`, `FX_SPIRIT_OVERDRIVE`, `WIND_RING` ...) are replaced for him only; they stay in the mod.

## 2. The three signature effects

He has **no Ultimate** (SR kit: one extra, one unique with six actives). So: the strongest active, his movement move, and the dance that gives him his name.

| Effect | Main shape | Gather / act / break (ticks) | Moves on its own | Peak quads |
|---|---|---|---|---|
| **Lunar Eclipse** (burst, reach 12, radius 5) | a sun swallowed by a moon over the spot | 0-21 moon slides over the sun / 21-29 black moon with corona / 29-52 the crust flies out from the centre as curved slivers, held-back light falls as shards and each landing throws a crescent of light over the ground | sun beat, moon, corona flares against the ring, eight rim moons, shards | **295** |
| **Eclipse Step** (dash 9, half-width 1.5) | gate of a sun crescent and a moon crescent, then crossed cuts on the path | 0-8 gate closes / 8-14 he goes through, 4 crossed pairs, 3 after-images of him in the pose of the dash, with tail and crescent blade (night, violet, silver) / 14-30 blades come apart into a few large curved slivers | gate, eight small turning points, cuts one after the other, petals slower than he is | **296** |
| **Moonlit Waltz** (nova, radius 4) | a moon lotus that opens to the edge of the hit area | 0-8 bud, no higher than his belt / 8-24 open, two blades circle; each petal has a raised rib and ends in two moon horns / 24-40 petals part into solid wedges and are pushed out | outer and inner petals against each other, gold blade against violet blade, loose petals, small full moon | **262** |

Peaks are the highest of 24 viewpoints at half-tick steps (`check_budget.py`, which fails above 300 quads or 4 halos) and of the tool's own 4 sides. Vertices: 1180, 1184, 1048.

**What tells you it is him:** crescents with a sharp bright edge, moons whose lit half always looks at the light, gold and violet always as a pair, petals. The eight moons on the rim of Lunar Eclipse stand exactly on the 5-block circle. They go dark together eight ticks before the burst: that is the warning.

**Honest limits:** the corona ring and the eight rim moons are built towards the eye, like the game's own ball shape: they look round from everywhere but are not full solids. The faces are sorted, not depth-tested, so where moon and sun cut into each other (tick 16-22) the edge can look a little stepped. The three effects are only looked at in still pictures, not in motion.

## 3. Every other move

Not built yet. Each has its own main shape, made from the same three helpers (`crescent`, `moon`, `petal` in `moon_shapes.py`; `phase` and `shell` belong to Lunar Eclipse). Limits are targets, not measured.

| Move | Today | New effect family | Main shape and moments | Target |
|---|---|---|---|---|
| Crescent Rend (line 11) | `WIND_SLASH` | crescent, thrown | One upright violet crescent leaves the Waning blade and **wanes as it flies**: thick at the hand, a sliver at 11 blocks. Night-coloured splinters fall behind it. Breaks into three slivers | 110 |
| Waxing Flourish (cone 5) | `SLASH_WAVE` | crescent, swept | One flat gold fan that **waxes during the sweep**: sliver, half, full disc at the end, with short sun teeth from the guard. The teeth fold back into him as the heal | 140 |
| Waning Flurry (volley, 4 foes) | `LIGHT_BLADE` | petal, as darts | Per foe one folded petal pair that spins about its own length, alternately silver and violet. It opens on the hit and drops | 4 x 36 |
| Full Moon Reverie (buff, allies 5) | `SPIRIT_AURA` | moon, rising | A full moon plate rises **behind his back**, tilted, and stops over him; one bar of light comes down on each helped ally and leaves a small moon on the shoulder for 20 ticks | 160, plus 9 per ally (at most 4) |
| Lunar Poise, Silver Petal Step, Moonlit Sight | none | none | No effect: always-on passives would cost on every tick and say nothing | 0 |
| Waning Edge (weakens foes within 4) | none | crescent, tiny | One thin violet crescent over a weakened foe's head for 10 ticks when it starts, not while it lasts | 20 |
| Waxing Glow (regeneration) | none | none | The charm's glow mask gets brighter while it heals | 0 |
| Greeting, sword dance spin | cherry petals | petal | The Waltz's loose petals only, no flower | 60 |

## 4. Into the mod, after the owner's yes

**Look**
1. `moonblade.png`, `moonblade_parts.png`, `moonblade_armour.png` and `moonblade_armour_glow.png` to `textures/entity/gacha/`; the geo files to `gacha_parts/moonblade.geo.json` and `gacha_armour/moonblade.geo.json`. `moonblade_dancer.png` stays.
2. Add `moonblade` to `GachaNpcLook.IDS`, not to `SLIM`. The renderer then leaves the old branch by itself; `visual.gachaNpcSkins = false` brings the old look back.
3. `GachaBodyParts` **drops the four `sway_*` bones without a word today.** Teach it: a `sway_*` bone becomes a child part of its parent's group, at its pivot. That also needs a small table with the numbers of section 1, next to `GachaTailSway`. The name follows `AvatarWardrobe`. Until then he would have no tail, coat or charm.
4. Glow pass for `<id>_armour_glow.png` (full light, cut-out), none beyond 64 blocks. No pieces beyond 24 blocks (`PlayerLod`).
5. `FollowerGear` gives him vanilla chainmail items because he has no set. The follower renderer does not draw them, so nothing covers the look.
6. Weapons: nothing to do, the approved pair is already in the mod.

**Effects**
1. `OrderMesh`: append `gem`, `face` and the unlit switch. `crescent`, `moon`, `petal`, `phase`, `shell` become methods of one class `MoonDancerLayer`, with scratch vectors, no new ones per quad.
2. One new `VfxShape` at the **end** of the list; the ability number goes in the seed. True caps: 1200 / 1200 / 1060 vertices.
3. The rows' `.shape(...)` name it. Old shapes stay, a client setting switches back.
4. **Timing needs a decision.** `KitEngine.cast` hurts in the same tick it sends the effect, and sends 14 to 30 ticks. The effects here need 52, 30 and 40 ticks, and a gather of 8 ticks or more. Two ways:
   - the server waits (hit at tick 29, 8 and 10) with a bounded queue cleared on death, logout and dimension change. Fairer, but it changes fights;
   - the hit stays at once and the client starts the effect at the act moment, without the gather. Nothing changes in balance, but the warning is lost.
5. **Lunar Eclipse:** the point is `from`; the height 4.7 needs open sky, so lower it under a roof (client ray, once at the start). `power` carries the radius: scale the rim with it, mastery makes it larger.
6. **Eclipse Step:** draw from `from` to `to`, not on a moving entity. His lean of 38 degrees is a client pose only. The dash is a push of 1.6 (2.0 with mastery), so a wall or a slope stops him earlier than the 9 blocks shown. The pose and the exact arrival in the picture are set by hand.
7. **Moonlit Waltz:** follows him (`sendFollowing`), body spin of two turns is a client pose only.
8. One packet per cast, as today. Worst case 60 followers: 12 full effects x 296 quads = 14,208 vertices a frame, the rest one ring. No entities, no block changes.

**Also needed:** `GachaNpcSkinFilesTest`, `GachaBodyPartsFilesTest`, a quad-count test with the peaks above, a self-test, an admin trigger for each effect, and a picture from the CI game client. The tests that count cubes per follower may have a lower limit than 45: check first.

## 5. What was made with what

| Thing | Made with |
|---|---|
| Skin, hair, armour, coat, charm, glow mask | **Script-made (fallback)**: `make_look.py` with the guide's `skin_kit.py`. Not Blender, not Blockbench. No `.bbmodel` exists |
| The two approved swords | **Blender**, by another job, `../weapons/moonblades_v2` |
| Effects | Script in the tool's `Fx`, to be rewritten as **Java shapes** |
| Pictures | `../_tool/preview.py` through `render.py`, which adds a dash, a lean and a spin to the pose, and the game's hand point |

Run again: `python3 -B make_look.py && python3 -B render.py && python3 -B check_budget.py` (about 8 minutes).
