# Moonblade Dancer (`moonblade`, SR, warrior): look and effects

**Preview only. Nothing here is in the mod.** All pictures are offline renders of the shared tool, never a picture from the game.

| Picture | Shows |
|---|---|
| `look_before_after.png` | today's look above, the proposal below, same pose |
| `motion.png` | the four moving groups at three idle moments, and arms and legs at 45 degrees |
| `fx_lunar_eclipse.png`, `fx_eclipse_step.png`, `fx_moonlit_waltz.png` | three moments each, at dusk and in daylight |

## 1. The look

**Judged today:** 0 cubes on top of the skin, so the outline is a plain player with a box head. `skin_check.py` fails (377 colours, 33 % invisible steps). Wide mouth and pink cheeks, headband broken up by the fringe. Little of the card is there: no tied-up hair, no headband ends, no coat, no moon.

**Kept:** dark violet hair, red headband, grey breastplate over blue, wide arms, right hand Waxing, left hand Waning, the crossed pair as his sign.

**New (skin and pieces):**
- **Outline:** high tied tail that arcs up, back and down; two uneven red headband ends; wide sleeves; a split coat, long behind, uneven at the sides.
- **Head:** fixed head `asta` (headband), violet eyes. Fringe, crown tufts and side locks are cubes at 6+ angles, the forehead is open so the red is seen.
- **Armour:** dark under-shell, grey plate with a moonlight crescent, belly plate, the same crescent dull on the back.
- **Only on one side:** layered crescent pauldron on his right shoulder, the half-lit moon charm on a red cord on his left hip, belt bow on his right.
- **Colours:** indigo about 60, pale silver and grey 30, crimson with a little gold 10. Skin 42 colours, 0 FAIL.
- **Glow mask:** crescents and the lit half of the charm, 4.7 % of the armour's painted surface, less of the whole figure. `moonblade_parts_glow.png` is empty on purpose and need not be shipped.
- **Budget:** 24 + 21 = 45 cubes (SR limit 45), one 128 x 128 texture each for parts and armour.

**Moving groups while idle** (numbers used in `render.py`; sine swing):

| Bone | Hangs on | Forward / sideways | One swing | Extra when walking |
|---|---|---|---|---|
| `sway_hair` | head, pivot 0, 32.5, 3.5 | 5 / 4 degrees | 70 ticks | 14 back |
| `sway_ribbon` | head, 0, 29.5, 4.8 | 9 / 8 | 44 | 26 |
| `sway_coat` | body, 0, 13.5, 0 | 4 / 2.5 | 60 | 16 |
| `sway_charm` | body, 4.6, 14, -1.5 | 3 / 9 | 36 | 4 |

**Weapons:** I made no new ones. The sheet holds the separate Blender proposal `../weapons/moonblades` (799 quads each, 1598 for the pair; today's pair 2376). It fits: half-lit moon in the guard, gold against violet. A newer pair, `../weapons/moonblades_v2`, was still being worked on while this was made and is not shown here; to swap it in, change the variable `W` in `make_look.py` and run both scripts.

## 2. The three signature effects

He has **no Ultimate** (SR kit: one extra, one unique with six actives). So: the strongest active, his movement move, and the dance that gives him his name.

| Effect | Main shape | Gather / act / break (ticks) | Moves on its own | Peak quads |
|---|---|---|---|---|
| **Lunar Eclipse** (burst, reach 12, radius 5) | a sun swallowed by a moon over the spot | 0-21 moon slides over the sun / 21-29 black moon with corona / 29-52 plates fly, held-back light falls as shards | sun beat, moon, corona flares against the ring, eight rim moons, shards | **296** |
| **Eclipse Step** (dash 9, half-width 1.5) | gate of a sun crescent and a moon crescent, then crossed cuts on the path | 0-8 gate closes / 8-14 he goes through, 4 crossed pairs, 3 after-images (night, violet, silver) / 14-30 blades come apart | gate, eight small turning points, cuts one after the other, petals slower than he is | **290** |
| **Moonlit Waltz** (nova, radius 4) | a moon lotus that opens to the edge of the hit area | 0-8 bud, no higher than his belt / 8-24 open, two blades circle / 24-40 petals part and are pushed out | outer and inner petals against each other, gold blade against violet blade, loose petals, small full moon | **219** |

Peaks are the highest of 24 viewpoints at half-tick steps (`check_budget.py`, which fails above 300 quads or 4 halos). The sheet footers can be a little lower: the tool looks from 4 sides. Vertices: 1184, 1160, 876.

**What tells you it is him:** crescents with a sharp bright edge, moons whose lit half always looks at the light, gold and violet always as a pair, petals. The eight moons on the rim of Lunar Eclipse stand exactly on the 5-block circle. They go dark together eight ticks before the burst: that is the warning.

**Honest limits:** the faces are sorted, not depth-tested, so where moon and sun cut into each other (tick 16-22) the edge can look a little stepped. At tick 37 the eclipse's dark plates are hard to see at night; the shards and the heart carry that moment. The three effects are only looked at in still pictures, not in motion.

## 3. Every other move

Not built yet. Each has its own main shape, made from the same three helpers (`crescent`, `moon`, `petal` in `moon_shapes.py`). Limits are targets, not measured.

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
6. Weapons: the steps in STANDARD.md section 8; same item ids, so engravings and Better Combat files stay.

**Effects**
1. `OrderMesh`: append `gem`, `face` and the unlit switch. `crescent`, `moon`, `petal` become methods of one class `MoonDancerLayer`, with scratch vectors, no new ones per quad.
2. One new `VfxShape` at the **end** of the list; the ability number goes in the seed. True caps: 1200 / 1160 / 880 vertices.
3. The rows' `.shape(...)` name it. Old shapes stay, a client setting switches back.
4. **Timing needs a decision.** `KitEngine.cast` hurts in the same tick it sends the effect, and sends 14 to 30 ticks. The effects here need 52, 30 and 40 ticks, and a gather of 8 ticks or more. Two ways:
   - the server waits (hit at tick 29, 8 and 10) with a bounded queue cleared on death, logout and dimension change. Fairer, but it changes fights;
   - the hit stays at once and the client starts the effect at the act moment, without the gather. Nothing changes in balance, but the warning is lost.
5. **Lunar Eclipse:** the point is `from`; the height 4.7 needs open sky, so lower it under a roof (client ray, once at the start). `power` carries the radius: scale the rim with it, mastery makes it larger.
6. **Eclipse Step:** draw from `from` to `to`, not on a moving entity. The dash is a push of 1.6 (2.0 with mastery), so a wall or a slope stops him earlier than the 9 blocks shown. The pose and the exact arrival in the picture are set by hand.
7. **Moonlit Waltz:** follows him (`sendFollowing`), body spin of two turns is a client pose only.
8. One packet per cast, as today. Worst case 60 followers: 12 full effects x 296 quads = 14,208 vertices a frame, the rest one ring. No entities, no block changes.

**Also needed:** `GachaNpcSkinFilesTest`, `GachaBodyPartsFilesTest`, a quad-count test with the peaks above, a self-test, an admin trigger for each effect, and a picture from the CI game client. The tests that count cubes per follower may have a lower limit than 45: check first.

## 5. What was made with what

| Thing | Made with |
|---|---|
| Skin, hair, armour, coat, charm, glow mask | **Script-made (fallback)**: `make_look.py` with the guide's `skin_kit.py`. Not Blender, not Blockbench. No `.bbmodel` exists |
| The two swords | **Blender**, by another job, `../weapons/moonblades` |
| Effects | Script in the tool's `Fx`, to be rewritten as **Java shapes** |
| Pictures | `../_tool/preview.py` through `render.py`, which adds a dash and a spin to the pose |

Run again: `python3 -B make_look.py && python3 -B render.py && python3 -B check_budget.py` (about 5 minutes).
