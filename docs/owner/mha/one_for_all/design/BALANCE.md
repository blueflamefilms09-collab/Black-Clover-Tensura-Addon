# One For All: numbers. Nothing was measured in a game.

**Decided by the owner (2026-12-24):** keep the strength curve (the table "Damage at the safe power"). The single numbers of each part are proposals that must stay inside that curve. Hit scale and "normal hit" are the same example players New Order's BALANCE.md uses, so the two can be compared.

## Power
| | formula | 5% | 20% | 45% | 100% |
|---|---|---|---|---|---|
| Smash, raw | 3 + 0.15 x power | 3.75 | 6 | 9.75 | 18 |
| Full Cowl melee | 5 + 0.55 x power | +8% | +16% | +30% | +60% |
| Full Cowl speed | 0.6 x power | +3% | +12% | +27% | +60% |

Smash rests 3 s.

## Damage at the safe power, Smash + Full Cowl, compared with no skill
| Stage | Safe % | One For All | New Order (its table, 120 s) |
|---|---|---|---|
| Early (10% mastery) | 8 | x1.18 | x1.31 |
| Middle (50%) | 20 | x1.45 | x1.55 |
| Late (100%) | 45 | x1.97 | x1.76 |
| Evolved, full | 100 | x2.84 | Themis x1.90 |

Reads: starts a little under New Order, ends clearly over it. Fa Jin, Transmission and Overdrive come on top for short times; Overdrive about x4 for 12 s, then you are stunned. Worked out by script from the formulas, not in a game.

**Never weaker:** each evolved hit is worked out by the Unique law and the God law, the larger counts (as Themis does). At my late example both give the same scale (x37.24); far above it the God law stops at x36 before mastery, the Unique at x72.

## Each part
Cost = flat magicule, growing with your pool like other skills. "Up" = while it is on, % of max magicule per second.

| Part | Raw | Cost | Lasts | Rests | Most targets |
|---|---|---|---|---|---|
| Smash | 3.75 to 18 | 100 to 600 | at once | 3 s | 6 (Manchester 8) |
| Air Force | 40% of a Smash for each bullet | 150 | at once | 3 s | 1 for each bullet, 4 |
| Blackwhip pull | 2 | 200 | at once | 4 s | 1 / 3 / 6 |
| Blackwhip hold | 1 | 400 | 3 s player, 1 s boss | 15 s | 1 |
| Blackwhip swing | none | 40 a hook | while held | none | self |
| Blackwhip save | none | 200 | at once | 4 s | 1 friend |
| Hold Together | -20% damage taken, no slows, never heals | 600 | 12 s | 90 s | self, under 30% health |
| Float | none | up 0.08% | until off | 2 s | self |
| Danger Sense | none | none | always | dodge 12 / 8 / 6 s | self |
| Smokescreen | none | 400 / 1,200 | 8 / 12 s | 20 / 40 s | 24 |
| Fa Jin | +19 / 38 / 56 / 75% at 25 / 50 / 75 / 100%; evolved 200%: +150%, once, then Sore Arm. PvP cap of 40% still holds | none | 20 s (200%: 5 s) | none | self |
| Gearshift, own gears | none; +20 / 45 / 80 / 120% speed, +10 / 20 / 35 / 50% hits | up 0.20% (TOP: 0.40%) | 60 / 120 s | 30 s | self + 1 |
| Transmission (Gearshift's uppercut) | one Smash +50%, split over the gears | 1,500 and 15 s of the clock | holds a player 1 s at most, a boss half as long | 60 s | 1 |
| Catch | the shot's own damage back, + the gear's speed bonus, 25% more at most | 300 | 2 s | 6 s | 8 shots |
| Lend a gear | none | 400 | 6 s | 12 s | 1 friend |
| Feint | none | 200 | 0.6 s | 8 s | self |
| Low Gear | none | 500 | 2 s | 15 s | 1 |
| Overdrive | Flurry 6 x 2; Quintuple 5 x 6; Reel In 20; Pinball 9 a foe; Feint +30%; Sky Break 20 | 4,000 | 12 s | 5 min | 5 (Pinball), else 1 |
| Deku Overlay | 3 a whip | 2,000 | 15 s | 3 min | 3 |
| Last Embers | 75% of the safe power you had, falling to 0 | as Smash | 200 uses | 3 s | 6 |

## Last Embers, worked out from the formulas above
| Fire left | power (was evolved, 100%) | Smash raw | power (was 45%) | Smash raw |
|---|---|---|---|---|
| 100 | 75% | 14.25 | 34% | 8.1 |
| 50 | 37.5% | 8.6 | 17% | 5.5 |
| 10 | 7.5% | 4.1 | 3.4% | 3.5 |
| 0 | the skill is gone | - | - | - |

To watch: a former holder at 75% still hits harder than a new holder at 5%. That is wanted (the teacher is stronger at first), but it means two strong players for a while.

## Cost for the server and for the screen, worst case (planned, not measured)
| Part | Server | Moving things | Drawn quads, near | Lighter version |
|---|---|---|---|---|
| Full Cowl | nothing each tick; attributes set when the power changes | 0 | 120 | lightning off, lines stay: 40 |
| Smash | 1 search on the press | 0 | 150 for 0.5 s | 1 ring: 30 |
| Air Force | 4 quick ray checks, no shot entities | 0 | 80 | 40 |
| Blackwhip | 1 ray check; 1 small check a tick while pulling | 0 | 360 (6 whips x 60) | 2 whips: 120 |
| Danger Sense | 1 search every 10 ticks, 16 foes | 0 | 20 | same |
| Smokescreen | 1 search a second, 24 foes | 0 | 400 | 120, fog on the foe's screen does the rest |
| Fa Jin | 1 number | 0 | 40 | same |
| Catch | 1 search on the press, 8 shots | 0 new | 40 | same |
| Pinball | 1 search on the press, 5 foes, way checked for blocks | 0 | 150 | 40 |
| Gearshift | 1 number a tick | 0 | 150 | 40 |
| Deku Overlay | 1 search every 20 ticks, 3 foes | 0 | 400 | 160 |

- With one holder all this happens once on the whole server. In everyone-mode: at most 20 smoke clouds on the server, 12 full effects drawn in a frame, the rest light.
- No blocks are broken (unless the server turns shatter on), no chunks loaded, no entities spawned.
- Packets: one for each use to players near, one small one to yourself when the power, charges or gear change (at most 5 a second).
