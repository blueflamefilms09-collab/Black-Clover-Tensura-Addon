# 04 - Bosses, part 1: the first 6 sheets

Part 1 of the boss file. It holds 6 sheets, one of each boss kind, so the owner can judge the style before the other 37 are written.

| # | Boss | Kind | Where | Why it is in the dungeon |
|---|---|---|---|---|
| 1 | Illfang, the Kobold Lord (SAO) | Floor boss | Holy floor 10 | Memory: the dungeon replays the first floor boss of Aincrad |
| 2 | Erza Scarlet (Fairy Tail) | Floor boss | Holy floor 20 | Trial: an echo of Titania tests whether you are fit to go higher |
| 3 | Gray Fullbuster (Fairy Tail) | Mini boss | Behind a puzzle door, floors 11-60 | Echo: the dungeon copied an ice mage who once came through |
| 4 | The Juggernaut (DanMachi) | Overstay Boss, floors 1-100 | Any floor, when a party stays too long | The dungeon's own immune system |
| 5 | The Statue of God (Solo Leveling) | Hidden boss | Hidden world "The Temple of Commandments" | Trial: a temple with rules that kills those who break them |
| 6 | Igris, the Blood-Red Commander (Solo Leveling) | Hidden boss | Hidden world "The Knight's Hall" | Trial: a test of a would-be king of shadows |

## How to read a sheet

- **Numbers are proposals.** Health is given as a multiple of **G**, the Labyrinth Guardian's health on that floor (`GuardianScaling.rawHealth`). Damage is a multiple of **H**, the Guardian's hit (`attackDamage`). On floor 10 at default settings, G = 1,660 health and H = 29.1 (from `BalanceExpect`, 7.23.0). This way every boss grows with Threat Match and the mode ladder for free. The hit cap (30 %, bosses 50 %) still runs last, so **no single hit takes more than half your health bar**.
- **Tell** = the warning before a move lands, in ticks (20 ticks = 1 second). Never under 8 ticks (the rule in `npc_skin_guide/03_COMBAT_AI.md`). **CD** = cooldown.
- **Tags** are the Souls-brain tags from `boss_tags.json`: PUNISH, GAP_CLOSE, GUARD_BREAK, ROLL_CATCH, DEFENSIVE, plus the new tags this pack asks for: ANTI_RUN (hits players who stay far away), ANTI_FLY (hits a player who leaves the ground) and PARTY (hits several players).
- **AI** runs on `ZogratisBoss` with `SoulsBossMind`, unless the sheet says otherwise. Each boss gets one row in `boss_tags.json`. `mind().enrage()` is called once at each phase change.
- **Looks** follow the Minecraft player-model design: blocky, pixel textures, made in Blockbench (rule 15), checked with `skin_check` (rule 25). **Miren, the Cardless is the bar.** The study pictures are links only. Never copy a skin or texture.
- **Fairness, always:** a phase change gives 2 s without damage. Nobody may be hit by more than 2 melee and 1 ranged attacker at once (`AttackTokens`). Every boss can be beaten by a solo player at the floor's expected power.

---

## 1. Illfang, the Kobold Lord - Holy floor 10

**Who.** The first floor boss of Aincrad in *Sword Art Online*: a huge red kobold king with an axe and a buckler, and a hidden blade he draws when he is nearly dead. Source: [SAO wiki, Boss](https://swordartonline.fandom.com/wiki/Boss), [TV Tropes, SAO bosses](https://tvtropes.org/pmwiki/pmwiki.php/Characters/SwordArtOnlineBosses), [SAO wiki, Progressive vol. 1](https://swordartonline.fandom.com/wiki/Sword_Art_Online_Progressive_Volume_01).
**Why here.** **Memory.** Floor 10 is the dungeon's "first real wall", like Aincrad's first floor. The dungeon replays that fight. A line on the door: *"The first gate was paid for in blood. Pay it again."*
**Replaces.** Today's level-1 Holy Decennial boss on floor 10. The old one stays behind the setting `bossRosterV2 = false`.

**Look.** Twice player height (2.2 blocks, scale 1.7). Red-brown fur in a 4-tone pixel ramp, yellow eyes with an emissive glow mask, a bone crown, leather straps. Left: a round wooden buckler. Right: a bone axe. On the back: a sheathed curved blade, drawn in phase 3. Study pictures: the two SAO links above (study only).
**Arena.** A round hall 31 blocks across with 4 pillars and a raised throne at the back. Two side gates let in the **Ruin Kobold Sentinels**. A **Sealed** gate behind the party closes on the first hit and opens again on a wipe after 12 s (today's rule).

**Numbers.** Health 1.6 G (on floor 10: about 2,650). Hit 1.0 H. Sentinels: 0.12 G each, at most 3 alive, at most 9 in the whole fight.

**Phases.**
| Phase | Health | What changes |
|---|---|---|
| 1 "King's Guard" | 100-60 % | Axe and buckler. 3 Sentinels come in. |
| 2 "Howl" | 60-25 % | Throws the buckler away, gets faster, and calls 3 more Sentinels. |
| 3 "The Hidden Blade" | 25-0 % | Draws the curved blade. His moves change completely. This is the SAO lesson: the guide was wrong. |

**Moves** (10).
| Move | Phase | Tell | What it does | Counter | CD | Tags |
|---|---|---|---|---|---|---|
| Axe Chop | 1-2 | 10 t, axe raised high | One heavy overhead blow, 1.0 H | Side step | 3 s | - |
| Buckler Bash | 1 | 8 t, shield pulled back | A short shove that knocks you back 3 blocks | Roll through it | 6 s | GUARD_BREAK |
| King's Roar | 1-2 | 16 t, chest swells, red ring | Sentinels within 12 blocks deal +20 % for 8 s | Kill the Sentinels first, or stop it with a heavy hit (poise) | 25 s | DEFENSIVE |
| Leap Cleave | 2 | 14 t, crouches, shadow on the ground | Jumps 8 blocks onto the marked spot, 1.2 H in a 3-block circle | Get out of the shadow | 9 s | GAP_CLOSE, ANTI_RUN |
| Whirl | 2 | 12 t, spins the axe at his side | Spins, 0.8 H all around him (4 blocks) | Back off or jump over it | 8 s | PARTY |
| Throne Kick | 2 | 10 t, turns to a pillar | Kicks a pillar and rubble falls on 3 marked tiles | Leave the marked tiles | 12 s | ROLL_CATCH |
| Iai Draw | 3 | 12 t, hand on the hilt, flash | A fast draw-slash in a line, 1.3 H | Block it, or roll late | 5 s | PUNISH |
| Crescent Rise | 3 | 8 t, blade low | An upward slash that launches you | Roll | 6 s | ROLL_CATCH |
| Floor Sweep | 3 | 14 t, red line drawn on the floor | A 6-block sweep along the line, 1.1 H | Jump | 7 s | ANTI_FLY (also hits a player 3 blocks up) |
| Last Bite | 3, below 10 % | 20 t, roars, body glows | Three slashes in a row, then he is stunned for 3 s | Survive the three, then punish | once | PUNISH |

**AI.** Phase 1: he guards and lets the Sentinels work. Phase 2: he chases the player who hit him most. Phase 3: he punishes healing and drinking with Iai Draw. **Party:** Whirl and Floor Sweep catch players who bunch up. **Runner** (more than 16 blocks away for 4 s): Leap Cleave. **Flyer:** Floor Sweep reaches 3 blocks up; no-flying (`09`) handles the rest.
**Drops.** The floor's Crucible of Choice (unchanged), plus a 100 % **Kobold Lord's Crown** (a Rare cosmetic head relic, no EP lift), plus a first-clear title "Gatebreaker".
**Worst case (20 parties at once).** 20 bosses + 60 Sentinels alive = 80 entities. About 6 move effects a second per fight, sent through the perf budgets = about 120 small packets/s across the whole server. No blocks changed (the rubble is an effect, not real blocks). Particles: at most 24 per move.

---

## 2. Erza Scarlet, Titania - Holy floor 20

**Who.** Fairy Tail's S-class knight. Her magic is **Requip**: she swaps armour and weapons in a flash. Main armours: Heaven's Wheel (200 flying swords), Purgatory (black spikes, a huge mace) and Adamantine (a big shield). Source: [Fairy Tail wiki, Purgatory Armor](https://fairytail.fandom.com/wiki/Purgatory_Armor), [TV Tropes, Erza](https://www.tvtropes.org/pmwiki/pmwiki.php/Characters/FairyTailErzaScarlet), [CBR, her strongest armours](https://www.cbr.com/erza-scarlet-strongest-armors-fairy-tail/).
**Why here.** **Trial.** An echo of Titania guards the way to the higher floors: *"Only those who can stand beside a guild may climb. Show me your resolve."* She is not evil. When you win, she smiles and steps aside.
**Replaces.** The level-2 Holy Decennial boss on floor 20 (kept behind `bossRosterV2 = false`).

**Look.** Player model, red hair in a high pony tail (pixel strands, 3-tone red), and her armour changes each phase as a separate armour layer: silver knight's plate, then Heaven's Wheel (silver wings, a 2x2 pixel feather pattern), then Purgatory (black, spiked), then Adamantine (a huge round shield). Every armour is its own Blockbench model. She hangs in the air and steps down at the start. Study pictures: the Fairy Tail links above (study only).
**Arena.** A guild hall 35x25 blocks: long tables (cover), a bar at the back, guild banners. The tables can be broken by her moves; they come back when the arena resets.

**Numbers.** Health 2.2 G. Hit 1.0 H. No helpers: she fights alone, but her swords count as her "helpers" for the budget.

**Phases.** Each phase is a new armour. A Requip takes 2 s: a flash, a magic circle, then the new armour. She takes no damage during it, but she also does nothing, so it is a breather.
| Phase | Health | Armour |
|---|---|---|
| 1 | 100-75 % | Knight's armour, one long sword |
| 2 | 75-50 % | Heaven's Wheel: flying swords |
| 3 | 50-25 % | Purgatory: slow, very hard hits |
| 4 | 25-0 % | Adamantine shield, then everything at once |

**Moves** (11).
| Move | Phase | Tell | What it does | Counter | CD | Tags |
|---|---|---|---|---|---|---|
| Knight's Cut | 1 | 8 t, sword pulled back | 2-hit combo, 0.7 H each | Block or step back | 3 s | - |
| Requip Lunge | 1 | 10 t, the sword glows, she leans forward | She dashes 10 blocks, 1.0 H | Step to the side | 7 s | GAP_CLOSE, ANTI_RUN |
| Blumenblatt | 2 | 20 t, a ring of swords forms above her | 24 swords fly in waves of 6 at the marked tiles | Keep moving; a shield blocks one wave | 14 s | PARTY, ANTI_FLY |
| Circle Sword | 2 | 14 t, swords spin around her | A spinning ring of swords, 4-block reach, 0.6 H a hit | Back off | 9 s | DEFENSIVE |
| Trinity Sword | 2 | 12 t, she flies up, 3 lights | Three diving cuts on the target's path | Roll at the third light | 10 s | ROLL_CATCH |
| Purgatory Mace | 3 | 22 t, mace lifted, ground cracks | One huge slam, 1.6 H (hit cap still applies) in a 4-block circle | Get out, then punish 2 s | 10 s | GUARD_BREAK |
| Spike Rain | 3 | 16 t, black spikes rise from her armour | Spikes fall on every player's spot | Move after the red mark | 12 s | PARTY |
| Adamantine Wall | 4 | 10 t, shield planted | Blocks all hits from the front for 4 s | Walk behind her | 16 s | DEFENSIVE |
| Reflect | 4 | shown by the shield | Arrows and spells hit during the Wall go back at the shooter | Stop shooting, go melee | with Wall | ANTI_RUN |
| Requip Flurry | 4 | 14 t, she flashes through 3 armours | A string: Knight's Cut, Trinity Sword, Purgatory Mace in a row, then a 3 s rest | Learn the order, punish the rest | 20 s | PUNISH |
| Titania's Resolve | 4, below 10 % | 30 t, her hair turns into fire-red light, the name is shown | One great cut along the whole hall, 1.4 H | Hide behind a table or block | once | - |

**AI.** She reads your guard: a player who blocks often meets Purgatory Mace, and one who rolls early meets Trinity Sword (the Souls brain does this). **Party:** she marks the player with the most damage dealt and switches target after each Requip. **Runner:** Requip Lunge, and Reflect punishes kiting with arrows. **Flyer:** Blumenblatt and Trinity Sword fly too.
**Drops.** The Crucible, plus a 25 % **Requip Ring** (Fairy Tail item family: swap two hotbar weapons in 0.25 s, with a flash), plus a first-clear title "Fit for Fairy Tail".
**Worst case.** 20 fights at once: 20 bosses + at most 24 sword projectiles each (they are effects, not entities; the hits are calculated on the server as lines) = 20 entities. Blumenblatt is the heaviest move: 4 packets per wave per nearby player. Tables broken: at most 40 blocks per fight, put back on reset (a list kept in memory, never saved).

---

## 3. Gray Fullbuster, Ice-Make Mage - mini boss (floors 11-60)

**Who.** Fairy Tail's ice mage. **Ice-Make** shapes ice into weapons and walls: Lance, Shield, Floor, Cannon, and the Ice Impact hammer. Source: [Fairy Tail wiki, Gray Fullbuster](https://fairytail.fandom.com/wiki/Gray_Fullbuster) (to open in part 2; see the README).
**Why here.** **Echo.** An ice copy the dungeon made of a mage who once came through. It talks in short lines: *"You're slow. Keep up."*
**Where.** Behind a solved puzzle door (the 25 % mini boss result), on floors 11-60. One per party per floor.
**New.** Nothing like it exists.

**Look.** Player model, dark spiky hair, his guild mark on the chest, a white cross necklace. The ice weapons are blocky pale-blue models with an emissive glow. Study only: the wiki link.
**Arena.** A room 21x21 blocks. The floor freezes during the fight. The ice is an effect plus a slow on the player; no blocks change.

**Numbers.** Health 0.7 G. Hit 0.7 H.

**Phases.** 1: 100-50 %. 2: 50-0 % ("Ice Devil Slayer": dark marks on his skin, and every move adds a freeze stack).

**Moves** (8).
| Move | Phase | Tell | What it does | Counter | CD | Tags |
|---|---|---|---|---|---|---|
| Ice-Make: Lance | 1-2 | 10 t, fist on palm, blue light | 3 ice lances in a line | Side step | 4 s | ANTI_RUN |
| Ice-Make: Floor | 1-2 | 12 t, hand on the ground | The floor in a 6-block circle freezes: you slide and slow 40 % for 4 s | Jump, or stand outside | 12 s | - |
| Ice-Make: Shield | 1-2 | 8 t | A flower shield in front of him for 3 s | Walk around it | 10 s | DEFENSIVE |
| Ice-Make: Hammer | 1 | 14 t, a hammer's shadow above you | A hammer falls on your spot, 1.0 H | Roll out of the shadow | 8 s | GUARD_BREAK |
| Ice-Make: Cannon | 1-2 | 18 t, a cannon forms on his shoulder | A big ice shot, 1.2 H | Hide behind a pillar or a shield | 10 s | ANTI_RUN |
| Ice Geyser | 2 | 12 t, cracks spread from him | Spikes burst up under every player | Move | 9 s | PARTY, ROLL_CATCH |
| Ice Impact | 2 | 20 t, he jumps high, a giant hammer forms | A huge hammer with a 5-block circle, 1.3 H | Get out | 14 s | ANTI_FLY |
| Unison Bait | 2, below 20 % | 10 t, he grins | Steps back and makes a clone that copies his last move 1 s later | Kill the clone (0.05 G) or dodge twice | 20 s | PUNISH |

**AI.** He keeps 6-8 blocks away (a caster) and walls himself off. **Party:** Ice Geyser. **Runner:** Lance and Cannon. **Flyer:** Ice Impact.
**Drops.** 35 % **Djinn Seal** if the floor's "hidden mini boss" rule picked him (see `08`), otherwise a Fairy Tail item family drop (the frost weapons in `06`) or a chest.
**Worst case.** 1 boss + 1 clone per room, at most 20 rooms at once = 40 entities. Freezing is a status, so no blocks change.

---

## 4. The Juggernaut - Overstay Boss, floors 1-100

**Who.** In *DanMachi* the Dungeon is alive. When it is badly hurt, it sends the Juggernaut, a monster built to kill the adventurers who hurt it, as an immune response. Bell and Ryu meet it on the 37th floor. Sources: [Game Rant, DanMachi IV ep. 10](https://gamerant.com/danmachi-iv-episode-10-review), [TV Tropes, DanMachi](https://tvtropes.org/pmwiki/pmwiki.php/Literature/ISItWrongToTryToPickUpGirlsInADungeon). The mod already has a Juggernaut VFX layer from the old Living Dungeon (1.35.0, `vfx/client/layer/JuggernautBossLayer.java`, "the immune system's champion"). **Reuse it.**
**Why here.** **The dungeon itself.** A party that stays too long on one floor is a wound. The dungeon heals it by sending the Juggernaut. Its job is to drive you on, not to farm you.
**Kind.** **Replacement** for nothing in today's mega dungeon. The old Living Dungeon's Juggernaut has no entity left, so this one reuses its VFX.

**The overstay timer.**
| Time on the floor | What happens |
|---|---|
| 0-10 min | Normal |
| 10 min | Warning 1: the floor shakes softly, chat line *"The walls are listening."* |
| 13 min | Warning 2: ash falls from the ceiling, a heartbeat sound plays, the boss bar shows "Something is coming" |
| 15 min | Warning 3: *"The Dungeon has noticed you."* It hatches 40 blocks away from the party, out of a wall crack (the existing ASH_PULSE). |

- The time counts per party per floor. It pauses in safe rooms for at most 2 minutes per visit, and the time **resets when you take the stairs**.
- The 15 minutes are a proposal (owner's pick: about 10 minutes per floor, see the research doc). Admins can change it: `animeMultiverseOverstayMinutes`.
- **Not before the earned stairs exist:** without them a party could not finish the floor, and the timer would be unfair.

**Look.** A tall lean monster, 3 blocks high, with a bone-white shell (4-tone grey) and red joint cracks with a glow mask. Its arms end in long blade-claws, and it has no face, only a ridge. It moves fast and low.
**Numbers.** Health 3.0 G of the floor (it is meant to be stronger than the floor). Hit 1.3 H. It does not heal and it never leaves until it dies, or the party leaves the floor, or 6 minutes pass.

**Moves** (8).
| Move | Tell | What it does | Counter | CD | Tags |
|---|---|---|---|---|---|
| Rend | 8 t, claws spread | 3 fast claw hits, 0.6 H each | Block, step back | 3 s | - |
| Antibody Mark | 12 t, white-red rings close on you (the existing ANTIBODY_RING) | Marks a player; its hits on them do +30 % for 10 s | Break line of sight | 15 s | - |
| Charge | 14 t, it lowers itself, the ground cracks in a line | Runs 16 blocks in a line, 1.2 H | Side step at the last moment | 6 s | GAP_CLOSE, ANTI_RUN |
| Ash Stomp | 12 t, a leg lifted, ash rises | A 5-block ash ring, 0.8 H and slow | Jump | 8 s | PARTY |
| Wall Crawl | 10 t, it jumps to a wall | Runs on the walls and drops behind the target | Turn around and guard | 10 s | ROLL_CATCH |
| Spine Shot | 16 t, its back opens | 5 bone spikes at the farthest player | Hide behind cover | 9 s | ANTI_RUN, ANTI_FLY |
| Rebirth Shell | at 50 %, 20 t | A 2 s hard shell, then it is faster (+20 %) | Use the 2 s to drink and regroup | once | - |
| Immune Frenzy | below 20 %, 16 t, red glow | Rend + Charge + Ash Stomp in a row, then it rests 3 s | Survive, then punish | 20 s | PUNISH |

**AI.** It hunts the player who has been on the floor longest, then the one with the lowest health. **Runner:** it is faster than a sprinting player (speed 0.38), so running only works toward the stairs. **Flyer:** Spine Shot. **Escape:** take the stairs (if the floor goal is done), or leave through a skip gate. It **cannot** follow you through the stairs.
**Drops (kill).** A **Juggernaut Heart** (the item already exists: `juggernaut_heart`), and the floor's overstay timer turns off for that party. First kill: the title "Wound of the Dungeon". No Djinn Seal.
**Worst case.** At most 1 Juggernaut per party, and at most 6 alive on the whole server (setting `overstayMaxAlive`). Any extra waits in a queue. 6 entities, no blocks changed. The timer is one int per party, checked once a second.

---

## 5. The Statue of God - hidden boss, "The Temple of Commandments"

**Who.** In *Solo Leveling*, the Double Dungeon (the Cartenon Temple) holds a giant smiling statue, smaller statues of musicians and soldiers, and written **commandments**. When the hunters break a rule, the statue smiles and kills them. Jinwoo works the rules out at his own risk. The first rule is "Worship the God". Sources: [Fiction Horizon, the commandments](https://fictionhorizon.com/solo-leveling-what-are-the-cartenon-temple-commandments-what-do-they-mean/), [Fiction Horizon, the Double Dungeon](https://fictionhorizon.com/solo-leveling-what-is-the-cartenon-temple-double-dungeon-what-happened-there/), [Sportskeeda, ep. 2](https://www.sportskeeda.com/anime/solo-leveling-episode-2-jin-woo-faces-statue-god-system-reveals). **Could not confirm:** the exact number and wording of the commandments (the sources disagree; the Japanese search found nothing). So the rules below are **my own**, in the same spirit, not a copy.
**Why here.** **Trial.** The dungeon has a room that tests whether you can **think** under fear, not just hit.
**New.** Nothing like it exists.

**The rules** (carved on a stone tablet at the door, in the "old tongue": a plain-English line shows only after a player has stood in front of it for 5 s).
1. *"Kneel before the God."* (Crouch facing the statue for 3 s when the doors close.)
2. *"Praise the God."* (Stand on the music plates in order when the musicians play.)
3. *"Prove your faith."* (Walk the bridge with no light in your hand.)

Breaking a rule: the statue smiles (a texture swap), and its eyes fire a beam at the one who broke it. The beam deals **95 % of max health** (this boss may break the hit cap, but **never kills from full**: you keep at least 1 heart). A second break in the same phase **kills**. This is the "deadly price" the owner asked for. Death in a hidden world follows the safety rules in `09`: you wake at the floor's entry with your items.

**Look.** A seated statue 12 blocks high, in grey stone with cracks, with a face that switches between calm and smiling (2 textures). Its eyes glow when it fires. Around it stand 8 musician statues and 4 soldier statues (non-moving models until phase 2).
**Arena.** A round temple 41 blocks across, with columns, the statue at the far end, a carved floor with 6 music plates in a ring, and a long bridge over a dark pit (a fall drops you back to the entry, with 20 % damage).

**Phases.**
| Phase | What you must do | What the statue does |
|---|---|---|
| 1 "Worship" | Kneel (rule 1) within 10 s of the doors closing | The eye beam, as a check: anyone not kneeling is hit |
| 2 "Praise" | The 8 musicians play a tune of 4 notes; step on the matching plates in order (rule 2). Three tunes in a row | The soldier statues wake and walk slowly toward the players (0.1 G each, at most 4); a wrong plate counts as a break |
| 3 "Faith" | Cross the bridge with no torch or light-giving item in hand (rule 3), then hit the statue's heart stone (0.8 G health) | Eye beams sweep the bridge (telegraphed by a red line), and the statue's hand slams down |

**Moves** (7).
| Move | Phase | Tell | What it does | Counter | CD | Tags |
|---|---|---|---|---|---|---|
| Judgement Eyes | all | 20 t, the face smiles, the eyes glow | A beam at the rule-breaker, 95 % of max health | Do not break the rules | on a break | - |
| Gaze Sweep | 3 | 16 t, a red line across the bridge | A beam sweeps the bridge from side to side | Crouch under it (the line is at head height) | 8 s | ROLL_CATCH |
| Hand of God | 2-3 | 20 t, the hand's shadow | The hand slams a 5x5 area, 1.2 H | Get out of the shadow | 12 s | GUARD_BREAK |
| Soldier March | 2 | 30 t, the stone soldiers turn their heads | The soldiers wake and walk; their hammers hit for 0.8 H | Kite them; they are slow | once | PARTY |
| Silent Tune | 2 | the musicians stop | 3 s of silence before the next tune; nobody may move off their plate | Stand still | per tune | - |
| Door Watcher | all | the door statue turns | Anyone who runs to the door before the end is hit by the door statue's axe, 95 % of max health | Do not run | always | ANTI_RUN |
| Rising Gaze | 3 | 10 t | A beam at any player more than 2 blocks above the floor | Stay on the ground | 4 s | ANTI_FLY |

**Escape when it goes wrong.** After 20 minutes, or if every player is dead, the temple opens and all are put back at the floor entry. A broken puzzle (a plate that does not answer): after 60 s of nothing working, the phase counts as solved and the admin log gets a line.
**Drops.** The **Commandment Tablet** (a Unique relic: once a day, see the rule of a puzzle room in plain words), plus 35 % **Djinn Seal**, plus Shadow Cores x3. First clear: the title "The One Who Read the Rules", with a server message (floor only, no coordinates).
**Worst case.** It lives in a pocket cell. At most 4 open hidden worlds on the server (`hiddenWorldsMax`, shared with the pocket tombs' cap). Each holds 1 statue entity + 4 soldiers = at most 20 entities. Blocks: built once in slices (about 30,000 blocks, 2,500 a tick, the same method as the pocket tombs), cleared after the run. Nothing is saved after the cell is freed.

---

## 6. Igris, the Blood-Red Commander - hidden boss, "The Knight's Hall"

**Who.** In *Solo Leveling*, Jinwoo's job-change quest sends him into an instant dungeon full of knights, mages and archers, led by Igris, the Blood-Red Commander. Igris nearly beats him, and Jinwoo wins by aiming again and again at his neck. Later Igris becomes his first named shadow. Sources: [Solo Leveling wiki, Episode 11](https://solo-leveling.fandom.com/wiki/Episode_11), [Epicstream, who is Igris](https://epicstream.com/article/solo-leveling-job-change-who-is-red-knight-igris), [Sportskeeda, ep. 11](https://sportskeeda.com/anime/solo-leveling-episode-11-jinwoo-defeats-igris-jeju-island-raid-set-motion). There is already a relic, `igriss_vigilant_helm`, in the mod. `ExistingBosses.java` says the old "Blood-Red Commander" boss lost its entity when the old dungeon went away (1.58.0), so this is **new** and brings that name back. It does not replace anything that is alive.
**Why here.** **Trial.** The dungeon tests whether you can lead and endure, the way the job-change quest did. A line at the gate: *"Survive. Then kneel, or rule."*
**Note.** Igris is a Solo Leveling character, not Black Clover, so he is allowed.

**Look.** A tall knight in crimson plate armour with a long red plume and glowing violet eyes in the helm slit, a long sword, and a torn red cape (a cape layer). The pixel armour is in the mod's style. The old helm relic's texture may be used as the colour guide (it is the mod's own art), but the new model is built in Blockbench.
**Arena.** A throne hall 45x29 blocks: a red carpet, rows of empty armour stands (the knights come out of them), a throne at the back.

**Run.**
1. **Waves** (5 minutes): 3 waves of knights, mages and archers come out of the stands (at most 8 alive). This mirrors the job-change quest.
2. **Igris** stands up from the throne.
3. **The neck rule:** Igris takes only 25 % damage, except from hits on his neck (a hitbox at head height from behind or the side, about 0.5 blocks), which do 200 %. This is how Jinwoo won. A hint line appears after 60 s of fighting: *"Even a knight's armour has a seam."*

**Numbers.** Health 2.5 G of floor 30 (a hidden world has no floor of its own: it takes the floor where its door was found). Hit 1.1 H.

**Phases.** 1: 100-50 % (sword alone). 2: 50-0 % ("Command"): he calls 2 knights back at a time, and his cape burns red.

**Moves** (9).
| Move | Phase | Tell | What it does | Counter | CD | Tags |
|---|---|---|---|---|---|---|
| Knight's Thrust | 1-2 | 10 t, sword drawn back to the shoulder | A long thrust, 1.0 H, reach 5 | Side step, then go for the neck | 4 s | PUNISH |
| Twin Cut | 1-2 | 8 t | Two quick cuts | Block | 3 s | - |
| Pommel Break | 1-2 | 12 t, he turns the sword over | Breaks a raised shield (3 s with no block) | Do not block it; roll | 9 s | GUARD_BREAK |
| Red Step | 1-2 | 8 t, red flash at his feet | He steps behind you | Turn around; good for a neck hit if you read it | 7 s | GAP_CLOSE |
| Cape Sweep | 1-2 | 10 t, the cape flares | A 360-degree cut, 0.8 H | Jump or back off | 8 s | PARTY |
| Charging Lance | 2 | 16 t, he lowers the sword like a lance, the carpet glows | A charge down the hall, 1.3 H | Step off the carpet line | 10 s | ANTI_RUN |
| Rally | 2 | 20 t, sword raised | 2 knights stand up from the stands | Kill them, or ignore and keep to his neck | 25 s | - |
| Sky Cleave | 1-2 | 12 t, he looks up | A jumping cut at a player in the air | Stay low | 5 s | ANTI_FLY |
| Commander's Honour | 2, below 10 % | 30 t, he kneels and plants the sword | He waits 5 s. If nobody hits him, he stands and fights at +50 % damage. If you hit his neck once in those 5 s, he falls | Hit the neck | once | - |

**AI.** A duellist: he keeps the player in front and turns to guard his neck, so it is hard but fair (it turns only at the normal turn speed; in the last 4 ticks of a move it does not turn). **Party:** he faces the player who hit his neck last. A party wins by having one player hold his front while another goes for the neck. **Runner:** Charging Lance. **Flyer:** Sky Cleave.
**Drops.** **Igris's Crimson Plume** (a cape cosmetic), plus 35 % **Djinn Seal**, plus Shadow Cores x5. A Summoner player (the Summoner lane) may instead choose to "raise" him: an echo shadow follower for one day. That needs the Summoner lane's yes, so it is an **open question**, not part of this sheet.
**Worst case.** One pocket cell. 1 boss + at most 8 wave monsters = 9 entities, 4 open hidden worlds max = 36. Built in slices, cleared after the run.

---

## How the other floor bosses follow (preview)

Groups of 4-5 per release, one series per group, in this order: SAO floors (Holy 10-50), Fairy Tail (Holy 20-80), DanMachi (Abyssal 10-60), Tensura's own labyrinth (Abyssal: Gozul and Mezul on 50, Apito on 79, Zegion on 80, as in Ramiris's labyrinth: [Tensura wiki, Dungeon](https://breezewiki.discard.no/tensura/wiki/Dungeon)), Magi (Djinn trials), Overlord, Goblin Slayer, Made in Abyss, D&D and original ones. The full list of 43 sheets with at least 25 extra names comes in part 2.
