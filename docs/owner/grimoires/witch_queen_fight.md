# The Witch Queen fight: plan for the owner

Only a plan. Nothing in the game was changed or built, and no number is new until you say yes.

Why: Rouge should only come after a fight that feels like a scene from the anime. Today the reward is there (beat her, then 15% for a Thread mage, 30% for whoever holds Vanessa's grimoire), but the fight around it is plain.

## 1. What the fight has today
- She waits in her hall in the Witches' Forest. You need 250,000 EP to enter the forest. She comes back an hour after she fell.
- **Her body** is a dungeon guardian with a witch's model. It brings things along that are not hers: a mind blast, poison breath, a vampire bite, a shockwave and falling meteors.
- **Her own magic** is five blood moves, one every 8 seconds, always in the same order, each with a 2 second warning: a scythe swing, a pool that binds everyone on the ground, a puppet move on one player, a crow shield, and a cocoon that heals her once.
- At half health she lets her mana burst out. This one has **no warning**.
- At 12% health she gives up in the chat ("Enough. The thread of fate has chosen..."). Then she stands still and the players still have to kill her.
- The Rouge roll happens at her death.

**What is missing or does not work well**
| Problem | Why it matters |
|---|---|
| No entry, no camera, no end scene, and Rouge never shows up in the fight | This is the part you asked for |
| The hall is only about 15 x 16 blocks and 7 high | The binding pool is 12 blocks wide to each side, so it covers the whole room. The only way out is to be in the air at the right moment |
| Her moves are checked once a second | A well timed jump can still be hit |
| The puppet move does not control anybody | The player gets dizzy and slow, and the nearest friend simply takes damage |
| Her blood is dust and rings | The new Blood Magic drawings already exist but she does not use them |
| Meteors, shockwave, poison breath | Not her magic |
| Players kill her after she gave up | In the story she lives and gives her word |

## 2. What she does in the story
1. She comes out of a flock of black birds. The birds also grab people and form her chair.
2. Her mana lies over the whole forest. When she lets it out, it blows a hole in the throne room wall, and Noelle cannot move for fear.
3. She catches everybody at once with a lake of blood (Scaffold of Fresh Blood).
4. She heals Asta and then moves Asta like a doll (Puppet Bloodflow). She orders Asta to kill Noelle, then Finral.
5. Vanessa, desperate, calls the Red Thread of Fate: a small red cat. It sits on Asta's shoulder, and every deadly swing turns out to have missed.
6. The cat touches Asta's forehead and Asta is free. The Queen makes a huge blood scythe and flies at them. The cat touches her forehead too, and all her spells fall apart.
7. She gives up, unhurt, and hands over the Magic Stone. She never dies.

Weak to: water (wet blood cannot harden) and Anti-Magic.

Source: the wiki notes in `docs/design/witches_forest/` and the picture study made for the new Blood Magic. "Lifeblood Scythe" is this mod's name; the anime gives the scythe none.

## 3. The proposal

### Entry scene (about 6 seconds)
The hall is empty. Crows fly in from all sides and pile up on the chair. The flock opens and she sits there. One line from her, her name on the screen, and the doors close behind the players.

### Phase 1: The Queen in her chair (100% to 60%)
She does not take you seriously. She stays near the chair and uses crows and the scythe.

### Scene: her mana (3 seconds, at 60%)
She stands up, the floor cracks, a wave of mana runs through the hall and a hole opens in the wall. It gets the warning it lacks today.

### Phase 2: Blood on the floor (60% to 30%)
Pools and puppets. The players have to move, use water, and free each other.

### Phase 3: The cocoon and the great scythe (30% to 12%)
She wraps herself in the cocoon once. Break it in time and she heals only a little. After that she flies and her swings come in threes.

### The end: the red cat (about 10 seconds, at 12%)
1. She lifts the great scythe over one player (a Thread mage first, if there is one).
2. Everything turns grey except one red thread.
3. The scythe comes down, and a small red cat sits on that player's shoulder. The scythe is beside them. It missed.
4. The cat walks through the air to her and puts a paw on her forehead. The scythe, the pools and the crows come apart into red threads.
5. She laughs quietly and gives up. She lives. She sits down in her chair again and the reward appears.
6. Now the roll. If a Thread mage wins, the cat turns round and jumps to that mage. If nobody wins, it looks back once and is gone.

So everybody sees Rouge every time, but only the lucky ones keep her. The chances stay 15% and 30%.

## 4. Her moves, with the warning and the way out
| Move | What it does | Warning you see | How to get out |
|---|---|---|---|
| **Crow Flock** | Crows shield her and pick at one player | The flock circles over that player | Any water hit, or three quick hits, scatters it |
| **Lifeblood Scythe** | One wide swing, three in phase 3 | A thin red line on the floor where the blade will pass; she lifts it with both hands | Step behind her or out of the line |
| **Mana Release** | Wave from her in all directions, throws you back and slows you | She pulls the air in, the light goes dark | Stand behind a pillar or 8 blocks away |
| **Scaffold of Fresh Blood** | Dark red pools with a bright rim; whoever stands in one is bound at wrists and waist | The rim is drawn first, the blood rises after | Leave the rim, or jump as it closes; water washes a pool away |
| **Puppet Bloodflow** | Red veins from her fingers to one player: the body is pulled towards a friend and strikes | Veins grow slowly towards that player and can be seen by all | Break her line of sight behind a pillar before they arrive |
| **Blood Cocoon** | Glowing red dome with veins; she heals inside | The dome closes | Enough damage, water or Anti-Magic breaks it |

### Taking over a player, done fairly
- One player at a time, 3 seconds at most, and never the same player twice in a row.
- The player keeps the camera and the menus. The body is only **pulled**; pushing against it slows it down.
- The strike has a fixed small damage. It never uses the player's own weapon or spells, so nobody is killed by a friend's best sword.
- Free at once by: Anti-Magic, water, a friend hitting the veins, or pressing jump five times.
- Playing alone: she pulls you towards a pool instead.
- A server setting turns the pull off (then it works as today).

## 5. Scenes with several players
- The server starts a scene with one tiny message; each player's own game draws it. Everybody in the hall sees the same thing at the same time.
- Nobody can be hurt during a scene, and she cannot be hurt either.
- The camera is guided, not stolen: black bars, a slow turn towards her, a little shaking. The controls come back after the scene, and at the latest when its time is up, even with a bad connection.
- Holding sneak skips it **for yourself**. You then wait safely until the others are done.
- The long entry plays once per player and day. After that it takes 2 seconds.
- Someone who comes in late does not see an old scene; they are simply in the fight.
- If the server stops or she disappears, every scene ends by itself.

## 6. What it costs a server (highest case)
These are limits to build against. They have to be measured when it is built.
| | Limit |
|---|---|
| Players she works on | 8, as today |
| Creatures | her, 2 bats, and the cat for the last scene. Pools, veins, scythe and crows are only drawn |
| Server work | one fight per forest. Today once a second; new: five times a second, and only while a move is running |
| Messages | 2 per move and player, so under 1 a second; 2 per scene |
| Drawing | nothing beyond 40 blocks; all her effects together at most about 3,000 faces per frame |
| Clean-up | at death, giving up, everybody gone, or a server stop |

## 7. What is already there and can be used again
| Need | Already in the mod |
|---|---|
| Scenes with bars, text and shaking for several players | the scene system made for Light Yagami |
| The new blood look (pool, veins, cocoon, scythe) | the new Blood Magic drawings that are being made now |
| Her model | two witch models; the one with three forms is used today. Pink hair, white pointed hat, green dress should be checked before building |
| Rouge | her creature, her model and the unlock roll |
| The moves | today's fight code: order, warnings, water, Anti-Magic, limits |
| The hall | today's hall |
| Testing | `/multiverse realm boss witches`, `/multiverse rouge open, close, roll`. New ones would be needed to start one phase or one scene |

New work: the four scenes, the real puppet pull, the pools in place of one big circle, a warning for the mana burst, and taking out the moves that are not hers.

## 8. Numbers for your yes
| | Today | Proposal |
|---|---|---|
| Her health | 1,024 shown, but hits are divided, which makes it about 12 times that | the same |
| Phases | 100 to 50 / 50 to 12 | 100 to 60 / 60 to 30 / 30 to 12 |
| Time between moves | 8 s | 8 s / 7 s / 6 s |
| Scythe | 18, reach 5, 2 s warning | 18, reach 5, 1.5 s warning; in phase 3 three swings: 18, 18, 26 |
| Mana burst | 12, 8 blocks, no warning, 3 s slow | 12, 8 blocks, **2 s warning**, 3 s slow |
| Scaffold | 6, one circle of 12 blocks, held 4 s | 6, three pools of 3 blocks, held 2 s |
| Puppet | 5 s dizzy, friend takes 8 | 3 s pulled, friend takes 8 |
| Crow shield | every 6 s | every 12 s, can be scattered |
| Cocoon | once at 30%, heals 25% (8% when wet) | the same, but it can be broken within 5 s: then 8% |
| Most one hit can take | 60% of your health | 40% |
| When you are wet | her blood does half damage | the same |
| Rouge | 15% / 30%, at her death | 15% / 30%, when she gives up |
| Return | after 1 hour | the same |

## 9. Questions for you
1. Should she **live** at the end, as in the story? Recommendation: yes. The rewards are the same, they just come when she gives up.
2. May the hall grow to about 31 x 31 blocks and 14 high? Recommendation: yes; there is hardly room to dodge now. Forests that already exist would need their hall built again.
3. May the shockwave, meteors, mind blast, bite and poison breath go from **her** fight? Other bosses keep them. Recommendation: yes.
4. Is the puppet pull all right on your server, or should it stay as it is today?
5. Are the numbers in the table all right?
