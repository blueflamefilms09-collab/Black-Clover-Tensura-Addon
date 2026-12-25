# Balance and server cost

**Starting numbers, owner said yes on 2026-12-24. Change them after testing.** Nothing was measured in a game. Damage is "raw" and goes through `BalanceLaw` like every skill of the mod, so it grows with EP and mastery (a Unique hit scales up to x72, a Lord hit up to x24, per the New Order notes; a Phosphor hit takes the larger of the two). Flat magicule prices go through `NUSkill.pay`, so they grow with max magicule like other skills.

Columns: **start / 50% / mastered / Phosphor (Ultimate)**.

## Damage

| Ability | Raw damage | Area / targets | Rest (s) |
|---|---|---|---|
| Ice Path | 0 | - | 4 |
| Ice Wall | 0 (block health 8 / 10 / 12 / 15) | - | 6 |
| Frost Grip | 4 feet / 8 full, +6 shatter | 1 | 8 |
| Heaven-Piercing Ice Wall | 10 / 14 / 18 / 22 | 12 / 20 blocks long, 12 foes | 25 / 22 / 18 / 15 |
| Flame Stream | 3 per 0.25 s, 1.5 s (18 total) | 10-16 blocks | 3 |
| Wall of Flames | 12 / 16 / 20 / 26 | 100° cone, 10 foes | 12 |
| Flame Jet | 4 | 4 foes | 5 |
| Jet Kindling punch | +14 / +20 / +26 / +34 | 1 | 10 / 9 / 8 / 6 |
| Jet Kindling beam | 18 / 24 / 30 / 38 | 3 foes, 16 blocks | same |
| Warmth | 0 | 6 blocks, 8 friends | 6 |
| Hell Spider | 6 per beam (max 2 per foe) | 5 beams | 14 |
| Flashfreeze Heatwave | - / 20 / 26 / 34 | 5 blocks, 12 foes | - / 18 / 15 / 12 |
| Pale Blade | - / - / - / 30 (mastered 40) + 12x4 | 160° arc, 10 foes | 15 |
| Great Glacial Aegir | - / - / - / 40 punch, 20 others (mastered 55 / 28) | 14-20 blocks, 20 foes | 120 |

Bonuses: Even Temper +10%, Rebound +25%, Phosphor +30%. They multiply, so the best case is x1.79 (Phosphor has no Even Temper or Rebound inside it, so in practice x1.30 in Phosphor, x1.375 outside).

## Freeze times (seconds)

| | feet | full | player full max | boss |
|---|---|---|---|---|
| start | 2 | 1 | 1 | feet 1 |
| mastered | 3 | 2 | 1.5 | feet 1 |
| Phosphor | 4 | 2.5 | 1.5 | feet 1 |

Gripped again within 10 s: half time (BalanceLaw already does this for New Order's Bind).

## Magicule price (flat, per use)

| Ability | Tap | Hold |
|---|---|---|
| Ice Path, Flame Jet, Warmth | 150 | 300 |
| Ice Wall, Frost Grip, Flame Stream | 250 | 500 |
| Jet Kindling, Hell Spider | 500 | 800 |
| Heaven-Piercing Ice Wall, Heatwave | 1,500 | 2,500 |
| Phosphor start | 3,000 | - |
| Pale Blade | 25 focus + 1,000 | - |
| Aegir | 60 focus + 6,000 | - |

75% mastery: x0.8 (mod law). Cold or Hot zone: that side x1.2. No upkeep except Phosphor: 0.15% of max magicule per second (never under 5).

## Body heat pushes

| Ability | Tap | Hold |
|---|---|---|
| Ice Path | -4 | -10 |
| Ice Wall | -8 | -15 |
| Frost Grip | -6 | -14 |
| Heaven-Piercing | -20 | -35 |
| Flame Stream / Wall | +5 | +18 |
| Flame Jet | +6 | +12 |
| Jet Kindling | +10 | +20 |
| Warmth | +8 | +12 |
| Hell Spider | +12 | +22 |
| Heatwave | 20 toward 0 | - |

Drift back: 3 per second (9 in water or rain), Ultimate x1.5. A Rebound moves the bar twice as far back.

Example: three charged Heaven-Piercing walls in a row = -105, so you hit the cold limit; one charged Jet Kindling right after is a Rebound (+40) and puts you back in Cold. That is the intended rhythm: two or three big ice moves, then fire.

## Passives (proposals)

| Passive | Kind | From | Number | Cost |
|---|---|---|---|---|
| Two Bloods | always on | 0% | cold resistance; heat resistance at 50% | none |
| Body Heat | always on | 0% | Even Temper +10%, rests -15%; Rebound +25% | none |
| Spiked Boots | always on | 0% | no slipping, +15% speed on ice and snow | none |
| Quick Thaw | always on | 25% | freezing and burning on you end 2x faster | none |
| Cold Fire Body | always on | Phosphor | no damage from Minecraft fire and powder snow | none |
| Burning Hand | toggle | 0% | every other melee hit: raw +1, burns 2 s | heat +2 |
| Frost Hand | toggle | 0% | every second melee hit: raw +1, Slowness I 2 s | heat -2 |
| Self-Regulate | toggle | 25% | heat returns 2x faster | 0.1% of max magicule a second |
| Cold Air | toggle | 50% | Slowness I within 4 blocks, 8 foes, 1 search a second | heat -1 every 2 s |
| Cold Fire Hands | toggle | Phosphor | every melee hit chills and burns | none |

## Server cost (worst case, numbers are code limits, not measured)

| Thing | Worst case |
|---|---|
| A player holding the skill, no move | one map lookup a tick; heat drift every 20 ticks |
| Real ice | 120 blocks per player, 2,000 on the server (`maxIceBlocks`); melt work at most 4 blocks a tick per player, 64 a tick in all |
| Searches | one bounded box/cone search per move step, at most 20 targets (Aegir), 12 for most |
| Packets | one per use to players within 64 blocks; heat to the owner only when it moves 5+; body look rides the existing skill sync |
| Drawing | max 600 quads (Aegir), 250 for the rest, 24 cubes for the body look, 10 full effects a frame, half detail past 48 blocks |
| Saved data | one list of ice blocks per world, max 2,000 entries (about 40 KB) |

Lighter versions if a server needs them: see SPEC.md section 11 (fewer targets, fewer searches, 24-block path, 7x4 wall, `iceBlocks = false`).

## Compared with New Order (both are Uniques)

[GUESS] At the same EP and mastery, a Half-Cold Half-Hot user doing a normal rotation (Grip, Heaven-Piercing, Jet Kindling Rebound, Heatwave) should land about x1.8 to x2.2 of a no-skill fighter over 30 s, close to New Order's Body + Giant (x1.88 mid game). Phosphor with Pale Blade and Aegir should reach about x2.5 to x3 for 30 s, then a long rest. This needs a real test.
