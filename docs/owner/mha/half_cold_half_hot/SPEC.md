# Half-Cold Half-Hot and Phosphor: how it should work

A plan, not built. The owner said yes to the plan and to starting with these numbers (BALANCE.md); they change after testing. "Story" means the series shows it (source in EVIDENCE.csv). "Ours" means we made it up for the game. [GUESS] marks a guess.

## 0. What the owner chose (2026-12-24)

1. **Half-Cold Half-Hot** (`half_cold_half_hot`, Unique) evolves into **Phosphor** (`phosphor`, Ultimate, Lord class). The name of the Ultimate is ours; "Phosphor" is the story's name for the move.
2. Only Minecraft's own ice is used, **no new blocks** (6b). Big moves are **effects**. Only the **Ice Wall** and the **Ice Path** place **real ice blocks**, and they melt again.
3. **Everyone** can have it.
4. Body heat punishes **lightly**: slower and weaker near the edges, a little damage only at the very edge, it never kills.
5. Endeavor's and Dabi's fire are **not** in this skill. Shoto keeps only what he used himself (Flashfire Fist basics, Hell Spider, Jet Kindling).

## 1. The idea in one line

Your right side makes ice, your left side makes fire. Each push moves your **body heat** toward cold or hot. Swing back and forth and you get stronger; stay in the middle long enough as the Ultimate and the two sides become one: **Phosphor**.

How it differs from the mod's fire and ice magic: those are spell books (pick a page, cast it). This is a power **on your body**, with two sides, a heat bar, and moves that need both sides.

## 2. Controls

Same keys as every other skill. **No new keybind** (owner: too many mods use keybinds already).

| You want to | Do |
|---|---|
| use the picked ability | **tap** the skill key |
| make it bigger (charge) | **hold** the skill key (0.5 to 2 s, the ring around the crosshair fills) |
| switch to the same move on the other side (Ice Wall <-> Wall of Flames ...) | **sneak + tap** |
| pick the next ability | **scroll** while holding the skill key, as with other skills |
| open the Split screen | pick the **first ability, Split**, and tap the skill key. Same way as `ShinsoSystemSkill`, whose first mode "System" opens its screen. Open from 0% mastery, costs nothing, no rest, moves no heat. Icon: the skill's own `half_cold_half_hot` |
| end Phosphor | sneak + hold 1 s |
| switch your toggle passives on or off | the **toggle button**, as with other skills |

The side you are on shows in the crosshair: a small blue half on the right or an orange half on the left.

## 3. Body heat

One bar from **-100 (cold)** to **+100 (hot)**. 0 is the middle.

- Ice moves push it down, fire moves push it up (each move's push is in its table).
- It drifts back to 0 by itself: 3 per second, 9 in water or rain (story: the barrel training), 1 in a hot or cold place that pulls the other way (see 9).
- It is saved with the player and sent only to that player (one small number, when it changes by 5 or more).

| Zone | Range | What it does |
|---|---|---|
| **Even** | -25 to +25 | **Even Temper**: both sides 10% stronger, rests 15% shorter. As the Ultimate, it fills Phosphor's focus |
| **Cool / Warm** | 25 to 60 | nothing bad. Frost or embers start to show on that side of the body |
| **Cold / Hot** | 60 to 85 | Slowness I (cold) or Weakness I (hot). That side's moves are 15% weaker and cost 20% more |
| **Frozen / Burning limit** | 85 to 100 | Slowness II + Mining Fatigue I (cold) or Weakness II + Slowness I (hot). That side 40% weaker. 1 damage every 3 s, **never below 1 health**. The other side's moves still work |

**The fun part: the swing-back.** A move from the other side used while in Cold/Hot or the limit is a **Rebound**: +25% power and it moves the bar twice as far back. So the best play is to lean one way, then hit back hard with the other side. (Story: he cools the air, then heats it for his strongest blast.)

Story: too much ice gives frost and shaking (ch39), too much fire overheats and makes him dizzy (ch205), the other side fixes it (ch38). The zones and numbers are ours.

**What it does to your body** (owner, 2026-12-24: the overused side must show it on the player, and the other side must heal it). Drawn as a real skin layer on the player's own skin, so everybody sees it and it works on any skin, wide or slim arms. Picture: `2_body_damage.gif`.

| Stage | Right arm, too much ice | Left arm, too much fire |
|---|---|---|
| 25 to 60 | fingertips pale, rime on the sleeve, small crystals on the shoulder | fingertips red, first embers |
| 60 to 85 | hand blue, then purple; crystals on arm and shoulder; white breath | hand raw red, then brown; sleeve singed; smoke |
| 85 to 100 | fingers and hand black with frostbite, frost on the neck and cheek, the player shivers | hand and forearm burnt to a crisp with glowing cracks, soot up to the neck |

- The stage follows the heat bar. Use the other side and it heals step by step, with steam: black, then red or blue, then normal skin.
- The fingers never fall off: that is what the player is racing to stop.
- (Story: frostbite and shaking from ice, overheating from fire, the other side fixes both. The black hand on the ice side and the crisp hand are the owner's wish. The stages are ours.)
- Never covers the eyes. In first person you see the same on your own hand.

## 3b. Passives

Owner's rule for every new skill: actives, true passives and toggle passives. All of these are ours, built on story facts. Numbers are proposals.

**True passives** (always on while you own the skill)

| Passive | From | What it gives |
|---|---|---|
| **Two Bloods** | 0% | Tensura cold resistance; heat resistance too from 50% |
| **Body Heat** | 0% | the heat bar, with Even Temper and the Rebound |
| **Spiked Boots** | 0% | you never slip on ice, and walk 15% faster on ice and snow (story: spikes under his boots) |
| **Quick Thaw** | 25% | freezing and burning on you end twice as fast |
| **Cold Fire Body** | Phosphor | normal fire and powder snow cannot hurt you at all |

**Toggle passives.** The skill's normal toggle button switches your chosen set on or off. On the Split screen you pick which ones are in the set.

| Passive | From | While on |
|---|---|---|
| **Frost Hand** | 0% | every second melee hit chills: Slowness I for 2 s, raw 1 more, heat -2 |
| **Burning Hand** | 0% | every other melee hit burns 2 s, raw 1 more, heat +2. With Frost Hand on too, the hits take turns and your heat stays in the middle |
| **Self-Regulate** | 25% | your heat goes back to the middle twice as fast. Costs 0.1% of max magicule a second. Turn it off when you want to build up a Rebound |
| **Cold Air** | 50% | foes within 4 blocks get Slowness I, heat -1 every 2 s. At most 8 foes, one search a second |
| **Cold Fire Hands** | Phosphor | every hit chills and burns at once and does not move your heat |

If you run out of magicule the set switches off by itself.

## 4. The abilities

Mastery numbers: **start / 50% / mastered (100%) / Phosphor (Ultimate)**. "Opens" is the mastery it needs. Raw damage goes through `BalanceLaw` like every skill. Heat push is per use (charged = the bigger number).

### Right side: ice

| # | Ability | Opens | Tap | Hold (charged) | Heat |
|---|---|---|---|---|---|
| I1 | **Ice Path** | 0% | a lane of ice 1 wide ahead of you, you slide fast on it | a ramp that climbs up to 6 blocks, then a long slide | -4 / -10 |
| I2 | **Ice Wall** | 0% | a wall 5 wide, 3 high, in front of you | a curved shield around you (3 block ring) or, aimed up, stairs | -8 / -15 |
| I3 | **Frost Grip** | 0% | freeze one foe's feet in place (touch or 6 blocks) | freeze the whole foe in a block of ice | -6 / -14 |
| I4 | **Heaven-Piercing Ice Wall** | 25% | a glacier of huge shards rolls 12 blocks forward | 20 blocks, wider, foes inside are encased | -20 / -35 |

**I1 Ice Path.** Story: he surfs his ice wave and skates on frozen ground (ch25, ch42).
- Real blocks: `minecraft:ice` placed only where there is air or a water source (water comes back exactly as it was). Lane of up to 16 / 24 / 32 / 40 blocks. On it you get +60% speed and no fall damage until you step off.
- Look: the ice grows block by block from your right foot ahead of you, white frost dust at the front edge.
- Lasts 15 / 20 / 25 / 30 s, then melts (see 6). Rests 4 s. A player has at most 2 paths at once.
- With fire: Flame Jet while on a path = **Jet Slide**, you shoot along the whole path in 1 s.

**I2 Ice Wall.** Story: walls to stay in the ring vs Deku (ch38), stairs (ch38), a curved ramp (ch320).
- Real blocks: `minecraft:packed_ice`, only in air. Wall 5x3 / 6x4 / 7x4 / 9x5 blocks; shield ring of 3 blocks around you, 3 high.
- Each wall block has 8 / 10 / 12 / 15 health of its own (kept in a small map, not a new block): a hit on it takes off the attacker's damage; at 0 that block shatters. Explosions and strong hits break it, as in the story (Tetsutetsu, ch203).
- Lasts 10 / 14 / 18 / 24 s. Rests 6 s. At most 2 walls per player.
- With fire: a Fire move fired *through* your own wall turns into a **Steam Burst** (blinds and pushes foes behind the wall, the wall melts at once).

**I3 Frost Grip.** Story: precise freezing of part of a foe without killing it (ch16, ch18, ch41).
- Effect, no blocks. Tap: feet frozen, the foe cannot walk or jump. Hold: a full shell, cannot move, attack or cast.
- Time (feet / full): 2 / 1 s at start, 3 / 2 s mastered, 4 / 2.5 s Phosphor. A player: at most 1.5 s full, less when gripped again soon (`BalanceLaw`). A boss: feet only, 1 s.
- The foe takes raw 4 / 8 when it breaks out or when hit (a hit shatters the shell for raw 6 more).
- Look on the foe: a real 3D block of pale blue ice around the legs (or the whole body), cut into big angled shards, cracks spread before it breaks.
- Rests 8 s. Range 6 blocks.
- With fire: hit a gripped foe with Jet Kindling = **Thermal Shock**, double the shatter damage.

**I4 Heaven-Piercing Ice Wall.** Story: a giant glacier ridge that freezes or blocks (ch34, ch81).
- **Effect only** (owner's choice): a ridge of giant ice shards (drawn, vanilla ice textures, up to 10 blocks tall at the peak) grows forward from your right foot in 0.6 s, holds 4 s, then breaks into falling chunks.
- Everyone in its path: raw 10 / 14 / 18 / 22, Slowness III and freezing for 3 s. Charged: foes are encased (as Frost Grip full, same limits).
- The ridge stops shots and walking for its 4 s (an invisible wall the server checks, not blocks).
- Rests 25 / 22 / 18 / 15 s. Cost: heavy (see BALANCE).
- Charged at full mastery: you may ride the top of the ridge (story: he stood on it).
- With fire: see Flashfreeze Heatwave.

### Left side: fire

| # | Ability | Opens | Tap | Hold (charged) | Heat |
|---|---|---|---|---|---|
| F1 | **Flame Stream** | 0% | a stream of fire 10 blocks long | **Wall of Flames**: a wide wave of fire in a 100° cone, pushes foes back | +5 / +18 |
| F2 | **Flame Jet** | 0% | a dash of 8 blocks on flame jets from your left side | a launch up to 12 blocks high; hold in the air to glide on flame | +6 / +12 |
| F3 | **Jet Kindling** | 25% | a white-hot fist: punch, fire bursts out of the arm on hit | a fire beam from the punch, 16 blocks | +10 / +20 |
| F4 | **Warmth** | 0% | thaw yourself: freezing, ice effects and Slowness from cold end | a warm ring of 6 blocks: thaws friends, puts out a frozen state, melts your own ice | +8 / +12 |
| F5 | **Hell Spider** | 75% | five thin white-hot beams from your fingers, they cut along a line | the beams sweep in a fan | +12 / +22 |

**F1 Flame Stream / Wall of Flames.** Story: streams vs Stain (ch53), Wall of Flames vs Tetsutetsu (ch204).
- Stream: raw 3 per 0.25 s for 1.5 s on what it touches, sets it on fire 4 s. Range 10 / 12 / 14 / 16.
- Wall of Flames (hold): raw 12 / 16 / 20 / 26 once, push 4 blocks, 6 s of burning. At most 10 foes.
- Look: big billowing cubes of flame (yellow core, orange edge, a few dark smoke cubes), they curl and fade; never a flat sprite.
- Rests 3 s (stream) / 12 s (wall). In rain: 30% weaker (story: rain slows Hellflame, ch316). Under water: does not fire, makes a steam puff.

**F2 Flame Jet.** Story: launches himself with flame (Endeavor Agency arc), carries Katsuki in the air.
- Dash: 8 / 10 / 12 / 14 blocks in 0.4 s, burns what you pass (raw 4). Launch + glide: glide up to 3 / 4 / 5 / 6 s, slow fall.
- Rests 5 s. No flight forever: the glide ends and rests.
- Look: two jets of flame from the left elbow and left heel, a short trail of ember cubes.

**F3 Jet Kindling.** Story: white-hot fist, explosion out of the arm (movie 3, ch290); beam version vs Dabi.
- Punch: your next hit within 2 s deals raw 14 / 20 / 26 / 34 more, sets the foe on fire 6 s, knocks it back 5. Beam (hold 1 s): raw 18 / 24 / 30 / 38 along 16 blocks, first 3 foes.
- Rests 10 / 9 / 8 / 6 s.
- Look: the left fist glows from orange to white over the hold; on hit a burst of flame cubes out of the elbow.

**F4 Warmth.** Story: he only used his fire to thaw people before the festival (ch31).
- Tap: ends your own freeze, Slowness from cold and Tensura chill, and moves your heat +8 (useful at the cold edge).
- Hold: a ring of 6 blocks for 3 s: friends there are thawed and get 4 s of Fire Resistance; your own ice blocks inside melt at once.
- Rests 6 s. Never hurts anyone.

**F5 Hell Spider.** Story: Shoto's small version in movie 3 (Endeavor's move, he learned it).
- Five thin beams, 14 blocks: raw 6 each, at most 2 beams on one foe. Sweep: raw 5 each, along a 60° fan.
- Rests 14 s. Cuts through your own and others' ice walls.

### Both sides

| # | Ability | Opens | What it does |
|---|---|---|---|
| B1 | **Flashfreeze Heatwave** | 50% | the blast when ice and fire meet |
| B2 | **Phosphor** | Ultimate | the strong state |
| B3 | **Coldflame's Pale Blade** | Ultimate, in Phosphor | a big arc of joined ice and fire |
| B4 | **Great Glacial Aegir** | Ultimate, in Phosphor | a giant dome of cold fire that freezes the land |

**B1 Flashfreeze Heatwave.** Story: chill the air, then heat it: a huge blast (ch40); later hands together, no chill needed (ch321); used to launch friends up (ch321).
- Two ways:
  1. **Combo** (from 50%): use any ice move, then within 3 s a fire move aimed at the cold spot: the cold air bursts. Raw 20 / 26 / 34, push 8 blocks, in 5 blocks around the spot. Your heat goes back toward 0 by 20.
  2. **Hands together** (from 100%, and in Phosphor): pick it and tap: the same blast in front of you, no ice needed. Hold: aim at your feet and you and friends within 3 blocks are thrown up to 14 blocks high, no fall damage.
- Look: a white flash, a ring of steam cubes that rolls out and hangs 3 s, ice shards fly out first, then flame.
- Rests 18 / 15 / 12 s. At most 12 foes. Heat push: none (it is both).

**B2 Phosphor** (the Ultimate's state). Story: the heart pumps hot and cold blood; one "cold fire" that burns and freezes; immune to heat quirks; needs focus or it falls apart (ch336, ch351-352).
- Start: sneak + hold 1.5 s while your heat is in Even (-25 to +25). You must have **focus** above 30.
- **Focus** (0 to 100) replaces the heat bar while Phosphor is on. It fills while you stay in Even outside Phosphor (5 per second) and when you land Rebounds (+10). In Phosphor it drains 4 per second; a hit that takes 15% of your health or more drains 10 more (story: losing control makes it fall apart). At 0 Phosphor ends and rests 30 s.
- While on: your heat stays at 0 (no zone effects). Fire and freezing cannot hurt you; heat damage from skills and spells is cut by 60%, cold by 40%. Both sides 30% stronger. Every fire move also chills, every ice move also burns ("cold fire": damage counts as both fire and cold, so a foe's resistance only helps if it resists both).
- Lasts as long as focus holds: about 20 s at first, up to 45 s mastered (focus drains slower: 4 -> 2 per second).
- Look on the player: a big X of light from the middle of the chest over both shoulders and across the waist, made of real 3D flame cubes: turquoise on the right half, orange on the left, a white core in the middle. The X pulses with a slow heartbeat. Hair blown back (a small cape-like layer of cubes above the head). Nothing in the mod looks like it: no other effect is an X, none mixes turquoise and orange.
- Rests 30 s after it ends.

**B3 Coldflame's Pale Blade.** Story: cold fire gathers on both fists into big joined chunks of ice and fire, smashed together, shaped into a rough blade, one big arc; the anime adds a barrage (ch352).
- Only in Phosphor. Tap: a blade of joined ice and fire, about 8 blocks long, swings in a 160° arc in front of you: raw 30 / 40, throws foes 10 blocks. Hold: then the blade breaks into a barrage of 12 shards at the nearest foes (raw 4 each).
- Costs 25 focus. Rests 15 s.
- Look: a blocky blade, half white-turquoise ice crystal, half orange flame, white glowing seam between.

**B4 Great Glacial Aegir.** Story: rush in, cold fire on the RIGHT fist, punch: a huge dome-shaped wave of cold fire that covers the land in ice and puts out the hottest flames; as an explosion it frosts over, then bursts into embers and snow (ch352, ch390).
- Only in Phosphor, needs focus 60. Hold 1 s (the right fist glows white), then you dash 6 blocks and punch.
- A dome of frost grows from the punch to 14 / 20 blocks wide in 1.5 s: raw 40 / 55 on the foe you punched, raw 20 / 28 to others inside, all frozen 3 s (players 1.5 s, bosses Slowness only). Every fire inside goes out: burning foes, fire blocks are NOT changed (no world change), but fire effects and fire skills inside end, and fire zones of other skills inside are ended.
- **No blocks**: the "ice on the land" is a layer of 3D ice shards and frost drawn on top of the ground for 8 s, then it bursts into falling embers and snow cubes. The server keeps nothing in the world.
- Ends Phosphor afterwards (story: he gives everything). Rests 120 s.
- At most 20 foes.

## 5. Growth

| Stage | What you have |
|---|---|
| Start (0%) | Ice Path, Ice Wall, Frost Grip, Flame Stream, Flame Jet, Warmth. Heat bar, Rebounds |
| 25% | + Heaven-Piercing Ice Wall, Jet Kindling, Wall of Flames (hold of Flame Stream) |
| 50% | + Flashfreeze Heatwave (combo) |
| 75% | + Hell Spider |
| 100% | + Heatwave hands together. All numbers at "mastered" |
| **Phosphor** (Ultimate) | + Phosphor state, Pale Blade, Great Glacial Aegir. Heat drifts back 50% faster |

Getting it (works today, no new boss):
- **Rebirth pool**: it is one of the Unique skills a player can roll when they reincarnate (Tensura's start skill roll), at a low weight.
- **The Old Witch's Black Market** (checked in the code of 7.24.0: there is no EP Skill Shop). She sells a **Unique skill scroll** for 2.5 to 3.5 million gold, and the skill inside is **random**. Every new skill of the mod is in that pool by itself. Proposal: this skill can only come out for a player with the **Ice** and **Flame** grimoires at full mastery, with a check in `SkillScrollItem.meets()` like `creator_of_avatars` has. **Also needed:** add `"phosphor": "half_cold_half_hot"` to `first_form` in `skill_shop/rules.json`, or the Ultimate scroll can sell Phosphor directly.
- Not sold to anyone else. Add `half_cold_half_hot` and `phosphor` to the shop's `skip` list.
- Admin: `/skilltest grant <player> half_cold_half_hot` or `phosphor`.

Evolving: full mastery + 1,000,000 EP + 60 s of having stayed in Even Temper during fights (counted, shown on the screen). Under the mod's normal evolution switch. A Phosphor hit is worked out as Unique and as Lord and the larger one counts (same rule as Themis), so evolving never makes a hit weaker.

## 6. Real ice in the world

Only I1 (Ice Path) and I2 (Ice Wall). Everything else is drawn, not placed.

- Placed only where the block is **air**, a **water source** (comes back as water), or **snow layer / short grass / fern** that `canBeReplaced` (each comes back as exactly the same state). Never in a spot that holds a block entity (chests, furnaces ...). The mod cannot know who placed what, so the rule is simple: **never replace anything solid**.
- Before placing, the mod fires the normal block place event as the player, so claim and protection mods (FTB Chunks, Open Parties and Claims ...) can say no. In spawn protection: nothing is placed.
- Each placed block is written in a **saved list** (`SavedData` per world): position, what was there, when it melts. On world load, everything past its time is put back. So a crash cannot leave ice behind (the mod's current `SpellRuntime.tempBlock` does not do this; it only restores on a clean stop).
- **Melt**: the last 3 s each block shows cracks (a crack overlay drawn by the client, no block change), then it goes back to what it was, from the outside in, 4 blocks per tick at most.
- Fire moves of this skill melt your own ice at once (a puff of steam). Other fire (lava, fire blocks, others' fire spells) melts it 3x faster. In the Nether and in deserts it lasts half as long.
- Limits: a player has at most **120** blocks alive; the whole server at most **2,000** (`maxIceBlocks`). Past that, the oldest of that player melts first.
- The blocks cannot be mined for items (they drop nothing and a pick breaks them like any packed ice, but gives nothing back).
- Logout, death, change of world: that player's blocks melt within 1 s.

## 6b. Only Minecraft's own ice (owner, by voice, 2026-12-24)

**This skill adds no new blocks, no new ice items, no block entities and no ice texture or model files.** It saves space in the mod and is lighter to run.

| Need | Use what Minecraft already has |
|---|---|
| Ice Path | `minecraft:ice` blocks |
| Ice Wall | `minecraft:packed_ice` blocks (its spikes are drawn, see below) |
| Big drawn ice (Frost Grip, Heaven-Piercing, Pale Blade, Aegir, crystals on the arm) | simple pointed shapes made in code, with the game's own `ice`, `packed_ice` and `blue_ice` textures. Not blocks, not entities |
| Ice chips and snow | the game's own block-break particles of ice, and `minecraft:snowflake` |
| Being frozen | the game's own freezing (`setTicksFrozen`: shaking, frost on the screen edge) with Slowness |
| Sounds | the game's own glass break, powder snow and ice step sounds |

- All drawn ice of one move is sent to the graphics card in one batch, and the server only sends "move started here", never single shards.
- The pictures show the shapes and movement. In the game the ice carries Minecraft's own ice textures.
- If a player uses a texture pack, the ice follows it by itself.

## 7. The Split screen

Opened by the skill's **first ability** (mode 0), never by a keybind. On it the player can: see every ability and passive, owned or locked; see what each locked one needs (mastery %, or Phosphor); switch toggle passives on and off; pick the ability to use.

Not a wheel. One wide card split down the middle. **Calm** (owner, by voice: the first version was too much). The owner may restyle it later, so keep the look (colours, pictures, positions) apart from the logic.

- **Left half, fire: black charcoal.** Only a few coals glow, slowly. Rough coal edge on top, no flames. Light letters.
- **Right half, ice: white snow.** A thin snow cap on top, a few tiny icicles below, no spikes. Dark blue letters.
- A few sparks rise on the left, a few flakes fall on the right (about 11 each).
- **Rows:** only the animated icon and the name. Fire on the left, ice mirrored on the right. Click to pick (corner marks around the icon).
- **One dark line** near the bottom: point at a move and it says what it does, its rest and its heat. With nothing pointed at, it says what your heat does now ("Your next ice move is a Rebound, +25%!").
- **The middle (owner: this is good, keep it):** the body heat bar, blue below, orange above, white in the centre, with a marker and the Even zone. Under it **your own player from behind** (fire left, ice right), with the live frostbite and burns from section 3. Under that the moves of both sides: Pale Blade, Heatwave, Aegir. Right-click Heatwave to set which fire move triggers the combo.
- **Always on:** one button, lower right, with the number of true passives you have (4, or 5 with Phosphor). Point at it to see the list. The list is not drawn in the mock-up.
- **Toggle passives:** a row at the bottom, each with a switch that puts it in or out of the set.
- Locked moves and passives are grey with a padlock and say what they need ("Opens at 75%", "Needs Phosphor"). Pointing at one shows your mastery now and what is missing ("Mastery 60% of 75%"). This line and the padlocked list of always-on passives are not drawn in the mock-up.
- **In Phosphor** the heat bar becomes the focus bar and a soft X of turquoise and orange crosses the card, beating like a heart. The line shows "also chills" / "also burns" instead of heat, because heat stays at 0.
- **Small HUD** at the lower left while the skill is picked: a thin upright heat bar (or focus bar) with the picked move's icon, fire icon on the left of it, ice icon on the right.
- Mock-ups: `8_split_screen.gif`, `8_split_phosphor.gif`, `8_hud.gif` (drawn by `tools/split_screen.py`).

## 8. Feedback (every ability says what it gave)

- A short line above the hotbar on each use: "Frost Grip: Zombie held 3 s", "Rebound! +25%", "Even Temper: +10%", "Phosphor: focus 74".
- The heat marker moves with a small tick sound (ice: crack, fire: whoosh).
- Hits show the number of foes caught for 1 s next to the crosshair ("x4").

## 9. Places and weather

| Where | Effect |
|---|---|
| In water / rain | heat drifts to 0 three times faster; fire 30% weaker in rain; Flame Stream does not fire under water (steam puff); Ice Path freezes water into ice (restored) |
| Snow, cold biomes | heat drifts toward -20 instead of 0; ice 10% stronger |
| Desert, Nether, near lava (4 blocks) | heat drifts toward +20; fire 10% stronger; ice lasts half as long |
| The End | nothing special |
| Powder snow | never replaced; the path goes around it or stops |

## 10. Meeting other powers

Full list in INTERACTIONS.csv. The main ones:
- **Tensura resistances**: `cold_resistance` halves ice damage and freeze time on that target; `heat_resistance` and `flame_attack_resistance` halve fire damage. Phosphor's cold fire only gets halved if the target resists **both**. The skill itself gives its owner `tensura:cold_resistance` at 0% and `tensura:heat_resistance` at 50% while held (story: he inherited both, ch Shoto page).
- **The mod's fire and ice magic**: Demon Fire's black flame is not fire damage, so Phosphor's immunity does not stop it (it is cut 60% like other heat skills). Ice magic freeze on a Half-Cold Half-Hot user lasts half as long. Warmth thaws freezes from any source.
- **Anti-Magic**: this is a quirk, not magic. Anti-Magic swords still cut the ice walls and the fire streams (they break constructs), but do not end Phosphor or the heat bar.
- **Shinso / Shishou sword**: cannot copy this skill by absorbing; [GUESS] check with the build chat how Shishou copies skills.
- **New Order**: Hazard (fire or freezing) blocks the matching part of this skill's damage, so cold fire is halved by either. Vacuum puts out fire: fire moves inside it are 50% weaker, ice moves are fine. Bind stops the use of this skill. New Order's Wall stops Jet Kindling's beam.
- **One For All** (planned, other session): a Smash breaks Ice Wall blocks in one hit (story: brute strength breaks his ice); Float does not stop Frost Grip; Deku and Shoto in the same party: Heatwave's launch also throws OFA users. No shared files.
- **Bosses**: freeze only the feet, 1 s, never a full shell; Aegir only slows them.
- **Other players**: freeze times by `BalanceLaw`; Ice blocks never trap a player inside (a wall is not built where a player stands).

## 11. Server cost (rule 9 and 11)

Worst case per ability, with the lighter version if it is too much. Details in BALANCE.md.

| Ability | Targets | Search | Blocks | Moving things | Lighter version |
|---|---|---|---|---|---|
| Ice Path | 0 | none | 40 | 0 | 24 blocks |
| Ice Wall | 0 | none | 45 (ring 3: 30) | 0 | 7x4 |
| Frost Grip | 1 | one ray | 0 | 0 | - |
| Heaven-Piercing Ice Wall | 12 | one box search on start, one per 0.5 s for 4 s | 0 | 0 (drawn) | 8 targets, 2 searches |
| Flame Stream / Wall | 10 | one cone search per 0.25 s, 1.5 s | 0 | 0 | per 0.5 s |
| Flame Jet | 4 | one search per tick of the dash (8 ticks) | 0 | 0 | 1 search at the end |
| Jet Kindling | 3 | one ray | 0 | 0 | - |
| Warmth | 8 | one search | 0 | 0 | - |
| Hell Spider | 5 beams, 2 per foe | 5 rays | 0 | 0 | 3 beams |
| Heatwave | 12 | one search | 0 | 0 | 8 |
| Phosphor | 0 | none | 0 | 0 | - |
| Pale Blade | 10 + 12 shards | one search + 12 rays | 0 | 0 | 6 shards |
| Aegir | 20 | one search, one per 0.5 s for 1.5 s | 0 | 0 | 12 |

- Packets: one effect packet per use to players within 64 blocks; the heat number to the owner when it moves by 5. The body damage look is one small number (stage -3 to 3) sent to players near by only when the stage changes, at most once a second; it is drawn as one extra layer on one arm, neck and cheek.
- Drawing: at most 600 quads for one effect (Aegir), 250 for others, 24 cubes for the body look; far players (over 48 blocks) get the body look off and effects at half; at most 10 full effects a frame (`perf` budgets).
- Server switch: `halfColdHalfHot` (server setting, starts **ON**, owner's yes), game rule `nusmpHalfColdHalfHot`, and `maxIceBlocks`, `iceBlocks` (false = no real blocks at all, walls and paths become drawn-only and still block movement by server check), `heatPenalty` (false = no zone effects).
- **Stealing: not for now.** Server setting `halfColdHalfHotStealable`, starts **OFF**, for this skill and Phosphor. Two ways to steal exist in 7.24.0 and both must ask it: Tensura's `SKILL_PLUNDER` event (`NewOrderEffects.onPlunder` and `GrimoireGuard` show how) and the mod's own `GreedService.stealSkill`. Turned on later, the new owner starts at heat 0.

## 12. Admin

- `/skilltest grant|revoke ... half_cold_half_hot|phosphor`, cooldowns, mastery (as every skill, rule 21).
- `/shoto heat <player> <-100..100>`, `/shoto focus <player> <0..100>`, `/shoto melt <player|all>` (melts all real ice at once), `/shoto info <player>`.
- Game rule `nusmpHalfColdHalfHot`. Self-test prefix `skill.hchh`.

## 12b. Advancements (owner: every skill has its own)

Under the My Hero Academia tab. Titles are ours, no copied lines.

| Title | How |
|---|---|
| **Two Halves** | get the skill |
| **The Other Side Too** | use an ice move and a fire move within 5 s |
| **Ice Rink** | slide 100 blocks on one or more Ice Paths |
| **Cold Feet** | hold a foe with Frost Grip |
| **Above the Rooftops** | learn Heaven-Piercing Ice Wall |
| **Five in One Glacier** | catch 5 foes in one glacier |
| **White-Hot** | learn Jet Kindling |
| **Thaw Out** | free a friend from ice with Warmth |
| **Can't Feel My Fingers** | reach the frostbite limit and come back with fire |
| **Burnt to a Crisp** | reach the burning limit and come back with ice |
| **Weather Report: Both** | learn Flashfreeze Heatwave |
| **Balanced Diet** | land 10 Rebounds without passing 85 on either side |
| **One Heartbeat** | evolve into Phosphor |
| **Put It Out** | end a fire zone with Great Glacial Aegir |

## 13. Not included

- Endeavor's and Dabi's moves (Jet Burn, Prominence Burn, Blueflame): their own skills later.
- Real ice from the big moves (owner's choice).
- Ice that stays forever, ice used for building.
- A boss version of Shoto.
