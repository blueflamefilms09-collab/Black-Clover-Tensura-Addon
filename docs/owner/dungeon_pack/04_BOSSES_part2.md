# 04 - Bosses, part 2: the other 37 sheets

Made by `_tools/gen_pack.py` from `_tools/bosses_data.py`; edit the data, not this file. How to read a sheet: see `04_BOSSES_part1.md` (G = Guardian health on that floor, H = Guardian hit, tell in ticks, the hit cap always applies). All numbers are proposals.

Counts with part 1: 20 floor bosses, 12 mini bosses, 6 hidden bosses, 5 Overstay Bosses. Checked by the generator: every boss has 6+ moves, every tell is 8+ ticks, no two share a move set, every boss has an answer to runners and flyers.

## Index

| # | Boss | Series | Kind | Where |
|---|---|---|---|---|
| 7 | Natsu Dragneel, Fire Dragon Slayer | Fairy Tail | Floor boss | Holy 30 |
| 8 | Lucy Heartfilia, Celestial Spirit Mage | Fairy Tail | Floor boss | Holy 40 |
| 9 | The Gleam Eyes | Sword Art Online | Floor boss | Holy 50 |
| 10 | Laxus Dreyar, Lightning Dragon Slayer | Fairy Tail | Floor boss | Holy 60 |
| 11 | Ozen the Immovable | Made in Abyss | Floor boss | Holy 70 |
| 12 | Heathcliff, the Paladin | Sword Art Online | Floor boss | Holy 80 |
| 13 | Jellal Fernandes, Heavenly Body Mage | Fairy Tail | Floor boss | Holy 90 |
| 14 | Sung Jinwoo, the Shadow Monarch | Solo Leveling | Floor boss | Holy 100 |
| 15 | The Goblin Champion | Goblin Slayer | Floor boss | Abyssal 10 |
| 16 | Gozul and Mezul, the Twin Guardians | Tensura | Floor boss | Abyssal 20 |
| 17 | The Ogre General | Goblin Slayer | Floor boss | Abyssal 30 |
| 18 | Apito, Queen of the Wasps | Tensura | Floor boss | Abyssal 40 |
| 19 | Shalltear Bloodfallen | Overlord | Floor boss | Abyssal 50 |
| 20 | Bondrewd the Novel | Made in Abyss | Floor boss | Abyssal 60 |
| 21 | Zegion, the Labyrinth Guardian | Tensura | Floor boss | Abyssal 70 |
| 22 | Cocytus, Lord of Frost | Overlord | Floor boss | Abyssal 80 |
| 23 | Albedo, Overseer of the Guardians | Overlord | Floor boss | Abyssal 90 |
| 24 | Ainz Ooal Gown, the Sorcerer King | Overlord | Floor boss | Abyssal 100 |
| 25 | Gajeel Redfox, Iron Dragon Slayer | Fairy Tail | Mini boss | puzzle door, 11-60 |
| 26 | Juvia Lockser, Rain Woman | Fairy Tail | Mini boss | puzzle door, 11-60 |
| 27 | Mirajane Strauss, Satan Soul | Fairy Tail | Mini boss | puzzle door, 31-100 |
| 28 | Tusk, the High Orc Shaman | Solo Leveling | Mini boss | puzzle door, 21-80 |
| 29 | Baruka, the Ice Elf Chief | Solo Leveling | Mini boss | puzzle door, 21-80 |
| 30 | Beru, the Ant King | Solo Leveling | Mini boss | puzzle door, 51-150 |
| 31 | Judar, the Black Magi | Magi | Mini boss | puzzle door, 31-150 |
| 32 | Adalman, the Lich Priest | Tensura | Mini boss | puzzle door, 41-150 |
| 33 | The Goblin Paladin | Goblin Slayer | Mini boss | puzzle door, 11-60 |
| 34 | The Skull Reaper | Sword Art Online | Mini boss | puzzle door, 61-200 |
| 35 | The Mimic Sovereign | Original (D&D-inspired) | Mini boss | puzzle door, any |
| 36 | Kamish, the Dragon of Ruin | Solo Leveling | Hidden boss | Hidden world 'The Dragon's Nest' |
| 37 | Zeref, the Black Wizard | Fairy Tail | Hidden boss | Hidden world 'The Island of the Cursed' |
| 38 | The Bell-Wraith of Silence | Original | Hidden boss | Hidden world 'The Silent Belfry' |
| 39 | The Mirror Court | Original | Hidden boss | Hidden world 'The Hall of Reflections' |
| 40 | Beretta, the Labyrinth's Doll | Tensura | Overstay Boss | floors 101-200 |
| 41 | The Crimson Splitjaw | Made in Abyss | Overstay Boss | floors 201-400 |
| 42 | The Patient Eye | Original (beholder-inspired) | Overstay Boss | floors 401-700 |
| 43 | The Second Party | Original | Overstay Boss | floors 701-1000 |

## 7. Natsu Dragneel, Fire Dragon Slayer - Floor boss, Holy 30

**Series.** Fairy Tail. **Why here.** Echo. *"I'm all fired up! Come on!"*
**Sources (links, not opened in this session).** [Natsu Dragneel](https://fairytail.fandom.com/wiki/Natsu_Dragneel)
**Look.** Spiky salmon hair (3-tone pink), white scale scarf (a cloth layer), open black vest. Fire on fists and feet is a glow-mask texture plus Fx, never real fire blocks.
**Arena.** A ruined guild hall on fire, 33x33; burning pillars are effects; lava cracks in the floor are marked damage tiles (no real lava).
**Numbers.** Health 2.4 G, hit 1.0 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-60 % | Fire Dragon's fists and roar |
| 2 | 60-25 % | Lightning Flame Dragon Mode: faster, lightning on every 3rd hit |
| 3 | 25-0 % | Dragon Force: scales on his skin, he flies short hops, bigger moves |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Iron Fist | 1-3 | 8 t | fist bursts into flame | fast flaming punch, 0.9 H | block or step aside | 3 s | - |
| Wing Attack | 1-3 | 10 t | arms swing back, two fire trails | two fire arcs at his sides, 0.8 H | stand in front-centre or back off | 6 s | PARTY |
| Roar | 1-3 | 18 t | cheeks swell, fire gathers at the mouth | fire cone 10 blocks, 1.2 H | get behind a pillar | 10 s | ANTI_RUN |
| Sword Horn | 2-3 | 12 t | head down, flames around his body | rocket charge 14 blocks, 1.1 H | side step late | 8 s | GAP_CLOSE |
| Lightning Flame Roar | 2-3 | 22 t | fire and gold sparks swirl | beam that leaves burning ground for 4 s | leave the line, avoid the burning trail | 14 s | ROLL_CATCH |
| Brilliant Flame | 3 | 24 t | a fire ball grows above his hands | huge fire ball, 5-block blast, 1.4 H | run out of the red circle | 16 s | PARTY |
| Crimson Lotus | 3, below 15 % | 30 t | he stops, flames go white, his name shows | a spinning flame slash all around, then 3 s worn out | hide behind cover, then punish | 99 s | PUNISH |
| Dragon Leap | 3 | 10 t | he crouches, fire under his feet | jumps at a player in the air, 1.0 H | stay low | 6 s | ANTI_FLY |

**AI.** Charges the nearest player; never retreats. Party: Wing Attack and Brilliant Flame punish clumps. Runner: Roar and Sword Horn. Flyer: Dragon Leap.
**Drops.** Crucible; 25 % Salamander Scarf (Fairy Tail cosmetic, +fire resistance only); first clear title 'All Fired Up'.
**Worst case.** 1 boss; fire is Fx only (no blocks); at most 30 particles a move.

## 8. Lucy Heartfilia, Celestial Spirit Mage - Floor boss, Holy 40

**Series.** Fairy Tail. **Why here.** Echo. *"Open, Gate of the... no, I'll do this my way!"*
**Sources (links, not opened in this session).** [Lucy Heartfilia](https://fairytail.fandom.com/wiki/Lucy_Heartfilia)
**Look.** Blonde side pony tail, blue and white outfit, a key ring on her hip with 6 glowing keys; Star Dress phase recolours her outfit per spirit.
**Arena.** A star-chart hall 35x35, 6 gate circles on the floor (one per spirit).
**Numbers.** Health 2.0 G, hit 0.8 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-60 % | Whip and key calls; 1 spirit at a time |
| 2 | 60-30 % | Star Dress (Taurus, then Scorpio): her own moves change |
| 3 | 30-0 % | Urano Metria charge; 2 spirits at once |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Fleuve d'Etoiles | 1-3 | 8 t | whip of light uncoils | whip line 7 blocks, pulls you 2 blocks | side step | 4 s | GAP_CLOSE |
| Open: Taurus | 1-3 | 20 t | a gold gate opens on a circle | Taurus (0.25 G) appears for 20 s and swings an axe | kill him or keep away | 25 s | - |
| Open: Aquarius | 1-3 | 20 t | a blue gate opens, water swirls | a wave across the hall, pushes everyone 6 blocks | jump onto a raised circle | 25 s | PARTY |
| Open: Virgo | 1-3 | 16 t | the floor under you cracks | Virgo digs up under the target, 1.0 H | move when the cracks show | 18 s | ROLL_CATCH |
| Star Dress: Scorpio | 2 | 14 t | sand swirls round her | sand tornado follows the furthest player | close in on her | 12 s | ANTI_RUN |
| Lucy Kick | 1-3 | 8 t | she hops | a flying kick, 0.9 H, knocks back | block | 5 s | PUNISH |
| Urano Metria | 3 | 40 t | the hall goes dark, 88 stars light up, her name shows | stars fall on all players for 4 s | stand on a gate circle that is not lit, or break her chant with heavy hits (poise) | 40 s | PARTY |
| Open: Sagittarius | 1-3 | 16 t | a green gate, a bow drawn | arrows at any player in the air or far away | cover | 14 s | ANTI_FLY |

**AI.** Keeps 8-12 blocks away; calls spirits when cornered. Party: the spirits split the party. Runner: Scorpio and Sagittarius. Flyer: Sagittarius. She never heals (rule from 03_COMBAT_AI.md).
**Drops.** Crucible; 20 % Celestial Key (Fairy Tail item family: calls a spirit helper for 30 s, once a day); title 'Stars Answered'.
**Worst case.** 1 boss + at most 2 spirits = 3 entities; star rain is Fx with server-side hit circles.

## 9. The Gleam Eyes - Floor boss, Holy 50

**Series.** Sword Art Online. **Why here.** Memory. *"(no words; a goat's roar)"*
**Sources (links, not opened in this session).** [The Gleam Eyes](https://swordartonline.fandom.com/wiki/The_Gleam_Eyes)
**Look.** A huge blue goat-headed demon 4 blocks tall, blue skin in a 4-tone ramp, glowing blue eyes, a giant curved sword, a snake tail.
**Arena.** A long blue-lit hall 25x45 with fire bowls; the far end is a throne.
**Numbers.** Health 2.8 G, hit 1.2 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-50 % | sword |
| 2 | 50-0 % | breathes blue fire; the tail strikes |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Demon Cleave | 1-2 | 14 t | sword raised over its head | huge vertical cut, 1.3 H | side step | 5 s | - |
| Horizontal Reap | 1-2 | 12 t | sword pulled back low | wide sweep, 1.0 H, 180 degrees | jump or get behind | 7 s | PARTY |
| Goat Charge | 1-2 | 16 t | head lowered, hooves scrape | charges 20 blocks down the hall | step out of the line | 9 s | GAP_CLOSE |
| Blue Breath | 2 | 20 t | blue light in the throat | a cone of blue fire, 1.1 H, burns 3 s | get behind it | 12 s | ANTI_RUN |
| Tail Snap | 2 | 8 t | the snake tail rises | fast bite behind it, poison 4 s | do not stand behind for long | 6 s | ROLL_CATCH |
| Ground Stab | 1-2 | 18 t | sword turned down | stabs, rocks burst out in a ring | move out of the ring | 10 s | GUARD_BREAK |
| Skyward Swipe | 1-2 | 10 t | it looks up | upward cut that hits players 4 blocks up | stay low | 6 s | ANTI_FLY |

**AI.** A brute: targets whoever is in front, turns slowly (a big punish window behind it). Party: Horizontal Reap. Runner: Goat Charge, Blue Breath. Flyer: Skyward Swipe.
**Drops.** Crucible; 15 % Gleaming Horn (crafting part for a dual-blade relic upgrade); title 'Two Swords'.
**Worst case.** 1 big entity; no helpers.

## 10. Laxus Dreyar, Lightning Dragon Slayer - Floor boss, Holy 60

**Series.** Fairy Tail. **Why here.** Trial. *"Fairy Tail's strongest? Prove it."*
**Sources (links, not opened in this session).** [Laxus Dreyar](https://fairytail.fandom.com/wiki/Laxus_Dreyar)
**Look.** Tall, blond spiky hair, a lightning-shaped scar over one eye, a fur-trimmed coat worn on the shoulders (a cape layer), headphones; lightning is glow mask and Fx.
**Arena.** A cathedral 31x41 with 8 lightning rods (non-moving); during Fairy Law the rods matter.
**Numbers.** Health 2.6 G, hit 1.1 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-60 % | fists and bolts |
| 2 | 60-25 % | Lightning Body: he turns into lightning to move |
| 3 | 25-0 % | Fairy Law threat |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Lightning Fist | 1-3 | 8 t | sparks on his fist | punch, 0.9 H, chains to one player within 4 blocks | spread out | 3 s | PARTY |
| Breakdown Fist | 1-3 | 14 t | two fists crackle | slam that stuns for 1 s | dodge back | 8 s | GUARD_BREAK |
| Lightning Body | 2-3 | 10 t | he flickers | he blinks to a lightning rod near a player | watch the rods | 6 s | GAP_CLOSE |
| Roar | 1-3 | 18 t | lightning gathers in his mouth | lightning beam, 1.2 H | leave the line | 10 s | ANTI_RUN |
| Heavenward Halberd | 2-3 | 16 t | a spear of lightning forms | thrown spear at the farthest player | cover | 9 s | ANTI_RUN |
| Rod Storm | 2-3 | 20 t | rods glow one by one | bolts strike the rods in order, arcs between them | do not stand between two glowing rods | 15 s | ROLL_CATCH |
| Sky Bolt | 1-3 | 10 t | a cloud over a player | bolt on anyone over 2 blocks up | stay low | 5 s | ANTI_FLY |
| Fairy Law | 3, once | 60 t | he raises his hands, the hall goes white, a 3 s count | deals 60 % max health to anyone he sees as an enemy, unless they stand in the shadow of a rod | hide in a rod's shadow (marked) | 99 s | - |

**AI.** Duellist: picks the player with the highest damage. Party: Lightning Fist chains. Runner: Halberd. Flyer: Sky Bolt.
**Drops.** Crucible; 15 % Thunder Headphones (cosmetic); title 'Thunder God's Equal'.
**Worst case.** 1 boss; rods are blocks of the arena, never placed or broken.

## 11. Ozen the Immovable - Floor boss, Holy 70

**Series.** Made in Abyss. **Why here.** Trial. *"So you want to go down? Show me you won't die on the way."*
**Sources (links, not opened in this session).** [Ozen](https://madeinabyss.fandom.com/wiki/Ozen)
**Look.** Very tall (2.4 blocks), black long coat, short white hair, round glasses, a White Whistle on her chest; arms like iron. Blocky but tall frame.
**Arena.** The Seeker Camp: a cliff ledge 35x35 with a drop on one side (a fall = back to the ledge, 20 % damage).
**Numbers.** Health 3.0 G, hit 1.3 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-50 % | testing: she only uses grabs and throws |
| 2 | 50-0 % | serious: Thousand-Man Pinion strength, she punches through walls (effect) |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Iron Grip | 1-2 | 12 t | one hand reaches out, fingers spread | grabs and throws you 8 blocks | roll through her hand | 6 s | GUARD_BREAK |
| Immovable Stance | 1-2 | 8 t | she plants her feet, dust rises | 4 s: no knockback, hits on her do 50 % | attack her back or wait | 14 s | DEFENSIVE |
| Ledge Toss | 1-2 | 16 t | she looks at the cliff | throws the target toward the drop | stand away from the edge | 12 s | - |
| Pinion Punch | 2 | 14 t | her arm swells, the ground cracks | punch with a 6-block shock line, 1.4 H | side step | 8 s | ANTI_RUN |
| Whistle Call | 2 | 20 t | she blows the whistle | 2 Seeker Camp apprentices (0.1 G) come | kill them | 30 s | PARTY |
| Rope Snare | 1-2 | 10 t | a rope flies up | ropes pull a flying player to the ground, 0.8 H | stay low | 7 s | ANTI_FLY |
| Test of Will | 2, below 10 % | 30 t | she stops and stares | if you keep attacking she smiles and yields; if you back off she lands a 1.5 H punch | keep pressing | 99 s | PUNISH |

**AI.** Slow, deliberate, does not chase; she waits and punishes. Party: Whistle Call. Runner: Pinion Punch. Flyer: Rope Snare.
**Drops.** Crucible; 10 % White Whistle (cosmetic, 'you may descend'); title 'Not Yet Dead'.
**Worst case.** 1 boss + 2 helpers.

## 12. Heathcliff, the Paladin - Floor boss, Holy 80

**Series.** Sword Art Online. **Why here.** Memory. *"Show me whether your swords can reach the top."*
**Sources (links, not opened in this session).** [Heathcliff](https://swordartonline.fandom.com/wiki/Heathcliff)
**Look.** Silver-grey hair, red and white knight armour of the Knights of the Blood, a big cross-shaped shield and a long sword that fits into it.
**Arena.** A round 'Floor 75 boss room' style hall, 31 across, clean white stone.
**Numbers.** Health 3.0 G, hit 1.0 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-60 % | Holy Sword: perfect guard |
| 2 | 60-20 % | Shield attacks |
| 3 | 20-0 % | 'Immortal Object' sign shows above him for 5 s; then the guard drops for good |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Holy Guard | 1-3 | 8 t | shield raised, a white line | blocks all hits from the front for 3 s | flank him | 9 s | DEFENSIVE |
| Shield Bash | 1-3 | 10 t | shield pulled in | bash, stuns 1 s | step aside | 6 s | GUARD_BREAK |
| Counter Thrust | 1-3 | 8 t | blade glows behind the shield | after a blocked hit: instant thrust, 1.0 H | do not hit his shield twice in a row | 4 s | PUNISH |
| Sword Skill: Vorpal Strike | 2-3 | 14 t | the blade glows red | long thrust 8 blocks | side step | 8 s | GAP_CLOSE |
| Cross Sweep | 2-3 | 12 t | he turns sideways | shield and sword sweep 360 degrees | jump back | 9 s | PARTY |
| Paladin's Rush | 2-3 | 16 t | he lowers the shield like a ram | charge at the farthest player | step aside | 10 s | ANTI_RUN |
| Upward Parry | 1-3 | 10 t | shield tilted up | knocks a player in the air back down, 0.8 H | stay low | 6 s | ANTI_FLY |

**AI.** The hardest guard in the set: punishes button mashing. Party: he faces the strongest hitter; others must flank. Runner: Paladin's Rush. Flyer: Upward Parry.
**Drops.** Crucible; 15 % Cross Shield (shield relic, Rare, no EP lift); title 'The Shield Fell'.
**Worst case.** 1 boss.

## 13. Jellal Fernandes, Heavenly Body Mage - Floor boss, Holy 90

**Series.** Fairy Tail. **Why here.** Echo. *"The stars will judge you."*
**Sources (links, not opened in this session).** [Jellal Fernandes](https://fairytail.fandom.com/wiki/Jellal_Fernandes)
**Look.** Blue hair, a red tattoo over his right eye, a dark cloak with a hood (cape layer); star magic is gold-white Fx.
**Arena.** An open star dome 37 across; the sky shows constellations.
**Numbers.** Health 3.2 G, hit 1.1 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-60 % | Meteor speed |
| 2 | 60-25 % | Heavenly Body magic |
| 3 | 25-0 % | Grand Chariot and Sema |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Meteor | 1-3 | 8 t | gold light wraps him | he flies to a player and strikes, 0.9 H | side step | 5 s | GAP_CLOSE |
| Heavenly Arrows | 1-3 | 12 t | gold arrows form behind him | 8 arrows at the farthest player | cover | 8 s | ANTI_RUN |
| Altairis | 2-3 | 20 t | a black sphere grows between his hands | a black orb that pulls players in, then bursts, 1.2 H | run out of the pull | 14 s | PARTY |
| Grand Chariot | 3 | 26 t | 7 star circles light over the hall | 7 beams fall on the circles in order | stand off the lit circles | 16 s | ROLL_CATCH |
| Sema | 3, once | 50 t | a huge meteor in the sky, his name shows | a meteor hits the whole hall: 70 % max health except inside the safe ring that forms (marked) | stand in the ring | 99 s | - |
| Star Step | 1-3 | 10 t | he blinks | teleports behind a player who flies | stay low | 6 s | ANTI_FLY |
| Seven Star Sword | 2-3 | 14 t | a sword of light | 3-hit sword string | block | 7 s | GUARD_BREAK |

**AI.** Fast, mobile caster. Party: Altairis. Runner: Heavenly Arrows. Flyer: Star Step.
**Drops.** Crucible; 15 % Star Tattoo (cosmetic face layer); title 'Under the Stars'.
**Worst case.** 1 boss; beams are server lines.

## 14. Sung Jinwoo, the Shadow Monarch - Floor boss, Holy 100

**Series.** Solo Leveling. **Why here.** Echo. *"Arise."*
**Sources (links, not opened in this session).** [Sung Jinwoo](https://solo-leveling.fandom.com/wiki/Sung_Jinwoo)
**Look.** Black hair, a long black coat, purple glowing eyes, two daggers (Kamish's Wrath); shadow soldiers are dark purple silhouettes.
**Arena.** A dark round hall 41 across, purple mist on the floor (Fx), 4 shadow pools.
**Numbers.** Health 3.5 G, hit 1.2 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-70 % | daggers alone |
| 2 | 70-35 % | Arise: shadow soldiers |
| 3 | 35-0 % | Monarch's Domain: his shadows hit harder; Ruler's Authority |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Dagger Rush | 1-3 | 8 t | daggers flash | 4 fast cuts, 0.5 H each | block, then punish | 3 s | - |
| Shadow Step | 1-3 | 10 t | he sinks into his shadow | appears behind the target | turn and guard | 7 s | GAP_CLOSE |
| Arise | 2-3 | 24 t | purple light from the shadow pools | 3 shadow knights (0.1 G) rise | kill them; they come back only from the pools | 30 s | PARTY |
| Ruler's Authority | 2-3 | 16 t | his hand reaches out, an invisible grip | lifts and slams a player, 1.1 H | break line of sight | 12 s | ANTI_FLY |
| Dagger Throw | 1-3 | 12 t | he flips a dagger | throws at the farthest player, then pulls it back | cover | 8 s | ANTI_RUN |
| Monarch's Domain | 3 | 20 t | purple mist covers the floor | his shadows deal +30 % for 15 s | stand on the 4 bright tiles (marked) to weaken it | 30 s | DEFENSIVE |
| Stealth | 1-3 | 10 t | he fades | invisible 2 s, next hit 1.4 H | listen for steps, keep moving | 14 s | ROLL_CATCH |

**AI.** Assassin: picks the lowest health player. Party: Arise and Domain. Runner: Dagger Throw. Flyer: Ruler's Authority.
**Drops.** Crucible; 10 % Shadow Monarch's Coat (cosmetic); 2 Shadow Cores; title 'Arise'.
**Worst case.** 1 boss + at most 3 shadows.

## 15. The Goblin Champion - Floor boss, Abyssal 10

**Series.** Goblin Slayer. **Why here.** Memory. *"(a goblin war cry)"*
**Sources (links, not opened in this session).** [Goblin Champion](https://goblin-slayer.fandom.com/wiki/Goblin_Champion)
**Look.** A goblin 3 blocks tall, scarred green skin, a crude crown, a huge iron club; goblins around it are small (0.6 scale).
**Arena.** A goblin cave 31x31 with rubble heaps and 3 tunnels for the goblins.
**Numbers.** Health 1.6 G, hit 1.0 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-50 % | club and goblin swarm |
| 2 | 50-0 % | it tears off its armour, faster |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Club Smash | 1-2 | 14 t | club lifted high | smash, 1.2 H, 3-block crater | side step | 5 s | GUARD_BREAK |
| Swarm Call | 1-2 | 20 t | it beats its chest | 5 goblins (0.03 G) run from the tunnels | kill them | 25 s | PARTY |
| Shove | 1-2 | 8 t | it leans in | shove, 3 blocks | roll | 5 s | - |
| Rock Throw | 1-2 | 14 t | it picks up a rock | throws at the farthest player | cover | 8 s | ANTI_RUN |
| Goblin Shield | 1-2 | 10 t | it grabs a goblin | holds a goblin as a shield for 3 s | hit from the side | 14 s | DEFENSIVE |
| Leap Crush | 2 | 16 t | it crouches | jumps onto a player, 1.1 H | move out of the shadow | 9 s | ANTI_FLY |

**AI.** Brute with a mob: stays in the middle and lets goblins flank. Party: Swarm Call. Runner: Rock Throw. Flyer: Leap Crush.
**Drops.** Crucible; 20 % Goblin Crown (cosmetic); title 'Goblin Slayer'.
**Worst case.** 1 boss + at most 10 goblins alive, 25 per fight.

## 16. Gozul and Mezul, the Twin Guardians - Floor boss, Abyssal 20

**Series.** Tensura. **Why here.** Echo. *"Gozul: 'This floor is mine!' Mezul: 'Ours, fool.'"*
**Sources (links, not opened in this session).** [Dungeon](https://breezewiki.discard.no/tensura/wiki/Dungeon)
**Look.** Gozul: a bull-headed giant with a great axe. Mezul: a horse-headed giant with a halberd. Both 3 blocks tall, red and blue armour.
**Arena.** A 39x31 arena with two halves; each brother guards one.
**Numbers.** Health 1.1 G, hit 0.9 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | both alive | they take turns |
| 2 | one falls | the other enrages; the fallen one rises again after 20 s unless both die within 20 s |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Bull Cleave (Gozul) | 1-2 | 12 t | axe behind his back | big cleave, 1.1 H | side step | 5 s | - |
| Halberd Sweep (Mezul) | 1-2 | 12 t | halberd held level | long sweep, 1.0 H, reach 6 | jump | 6 s | PARTY |
| Twin Charge | 1-2 | 18 t | both lower their heads | they charge in a cross; the crossing point is marked | leave the cross lines | 14 s | ANTI_RUN |
| Brother's Shield | 1-2 | 10 t | one steps in front of the other | the front one blocks for 3 s | hit the back one from the side | 12 s | DEFENSIVE |
| Horn Toss (Gozul) | 1-2 | 10 t | head lowered | tosses a player up, then Mezul spears in the air | roll before the toss | 9 s | ROLL_CATCH |
| Halberd Throw (Mezul) | 1-2 | 14 t | he looks up | throws the halberd at a flying player | stay low | 8 s | ANTI_FLY |

**AI.** Twin-linked (the research doc's affix): both must die within 20 s. Party: split them. Runner: Twin Charge. Flyer: Halberd Throw.
**Drops.** Crucible; title 'Both at Once'.
**Worst case.** 2 bosses.

## 17. The Ogre General - Floor boss, Abyssal 30

**Series.** Goblin Slayer. **Why here.** Memory. *"Do you not know who I am?!"*
**Sources (links, not opened in this session).** [Ogre](https://goblin-slayer.fandom.com/wiki/Ogre)
**Look.** A blue-skinned ogre 3.5 blocks tall, a horned helmet, a huge war hammer; casts fire balls.
**Arena.** A ruined fort 33x33 with stone walls (cover) and goblin archers on a ledge.
**Numbers.** Health 2.0 G, hit 1.1 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-50 % | hammer and fire |
| 2 | 50-0 % | it regenerates unless hit by fire or a holy hit every 10 s (the canon weakness, kept gentle) |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Hammer Fall | 1-2 | 14 t | hammer high | slam, 1.3 H | side step | 6 s | GUARD_BREAK |
| Fire Ball | 1-2 | 18 t | fire grows in its palm | a fire ball, 4-block blast | cover | 9 s | ANTI_RUN |
| Boast | 1-2 | 20 t | it shouts its name | archers on the ledge fire a volley | hide behind the walls | 20 s | PARTY |
| Sweep | 1-2 | 10 t | hammer to the side | wide sweep, 1.0 H | jump back | 7 s | - |
| Regrow | 2 | 8 t | its wounds bubble | heals 2 % a second until hit by fire/holy | use fire or a holy hit | 10 s | DEFENSIVE |
| Hurl | 1-2 | 12 t | it grabs a rock from the wall | throws at a player in the air | stay low | 7 s | ANTI_FLY |

**AI.** Proud: always targets whoever hit it last. Party: archers. Runner: Fire Ball. Flyer: Hurl. Note: 'bosses never heal' (03_COMBAT_AI) is broken here on purpose; Regrow is its weakness puzzle, and fire stops it.
**Drops.** Crucible; title 'Who Are You Again?'.
**Worst case.** 1 boss + 4 archers.

## 18. Apito, Queen of the Wasps - Floor boss, Abyssal 40

**Series.** Tensura. **Why here.** Echo. *"My children will sting you to sleep."*
**Sources (links, not opened in this session).** [Dungeon](https://breezewiki.discard.no/tensura/wiki/Dungeon)
**Look.** A slim insect woman with wasp wings (a 4-frame wing animation), yellow and black armour plates, a stinger lance; army wasps are 0.5-scale.
**Arena.** A hive 35x35 with honeycomb walls and 4 hive holes.
**Numbers.** Health 2.2 G, hit 1.0 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-60 % | lance |
| 2 | 60-25 % | flies; wasps |
| 3 | 25-0 % | Queen's Poison: a stacking poison |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Sting Lance | 1-3 | 10 t | lance drawn back, it glows green | thrust, poison 4 s | block | 4 s | PUNISH |
| Wing Dash | 2-3 | 12 t | wings blur | flies through the target, 0.9 H | side step | 7 s | GAP_CLOSE |
| Army Wasps | 2-3 | 20 t | the hive holes buzz | 6 wasps (0.02 G) swarm a player | area attacks | 25 s | PARTY |
| Honey Trap | 1-3 | 14 t | she spits amber | sticky floor, slow 60 % for 4 s | jump over | 10 s | ROLL_CATCH |
| Dive Sting | 2-3 | 16 t | she flies high, her shadow marks a player | dives, 1.2 H | move out of the shadow | 9 s | ANTI_RUN |
| Air Duel | 2-3 | 8 t | she turns to a flyer | fast hits on a player in the air | come down | 5 s | ANTI_FLY |
| Queen's Poison | 3 | 18 t | green mist | poison stacks on every hit for 10 s | drink milk / a cure skill, or keep away | 20 s | - |

**AI.** Hit and run, flies in and out. Party: Army Wasps. Runner: Dive Sting. Flyer: Air Duel.
**Drops.** Crucible; 15 % Queen's Stinger (lance part); title 'Hive Breaker'.
**Worst case.** 1 boss + at most 6 wasps alive, 24 per fight.

## 19. Shalltear Bloodfallen - Floor boss, Abyssal 50

**Series.** Overlord. **Why here.** Echo (the dungeon copied a floor guardian of a great tomb). *"How unpleasant. You may die now."*
**Sources (links, not opened in this session).** [Shalltear Bloodfallen](https://overlordmaruyama.fandom.com/wiki/Shalltear_Bloodfallen)
**Look.** A small pale vampire girl with silver hair, a black ball gown, a huge lance (Spuit Lance); her true form (phase 3) has a lamprey mouth hidden by a mask texture.
**Arena.** A crypt ballroom 35x35, coffins on the sides.
**Numbers.** Health 2.6 G, hit 1.1 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-60 % | lance and grace |
| 2 | 60-30 % | Blood Frenzy |
| 3 | 30-0 % | Einherjar: a copy of herself fights too |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Spuit Lance | 1-3 | 10 t | the lance pulls back | thrust; she heals 2 % of the damage | block | 4 s | - |
| Pierce Charge | 1-3 | 14 t | she crouches, red trail | charge 14 blocks | side step | 8 s | GAP_CLOSE |
| Vermilion Nova | 2-3 | 18 t | a red ring forms at a player's feet | a pillar of red light, 1.2 H | leave the ring | 10 s | ROLL_CATCH |
| Bat Swarm | 1-3 | 16 t | she bursts into bats | bats chase the farthest player | cover or kill bats | 12 s | ANTI_RUN |
| Blood Frenzy | 2 | 12 t | her eyes turn red | attacks get faster for 8 s | keep distance | 20 s | - |
| Einherjar | 3 | 24 t | a white copy steps out of her | a copy (0.4 G) with her moves for 30 s | kill the copy or keep away from it | 40 s | PARTY |
| Wing Stab | 1-3 | 10 t | she looks up | jumps at a player in the air | stay low | 6 s | ANTI_FLY |

**AI.** She toys with the strongest player first. Party: Einherjar. Runner: Bat Swarm. Flyer: Wing Stab. Spuit Lance's heal is a small leech, not a heal spell.
**Drops.** Crucible; Shalltear's relic from Wave 37 if the mod has one (check `Wave37.java`); title 'True Vampire'.
**Worst case.** 1 boss + 1 copy; bats are Fx.

## 20. Bondrewd the Novel - Floor boss, Abyssal 60

**Series.** Made in Abyss. **Why here.** Echo. *"Wonderful. Simply wonderful."*
**Sources (links, not opened in this session).** [Bondrewd](https://madeinabyss.fandom.com/wiki/Bondrewd)
**Look.** A tall figure in a black armoured suit with a smooth helmet with one purple light line, a long coat, cartridge cases on the belt.
**Arena.** A lab 33x33 (Idofront style), glass tubes along the walls (non-moving models).
**Numbers.** Health 2.8 G, hit 1.1 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-60 % | Sparacia (light beams) |
| 2 | 60-25 % | Gyabure (flying) |
| 3 | 25-0 % | he 'returns' once: at 1 health he drops a body and comes back at 20 % |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Sparacia | 1-3 | 14 t | purple lines glow on his arms | beams from both arms, 1.0 H | side step | 6 s | ANTI_RUN |
| Mono Sparacia | 1-3 | 20 t | one arm raised, a long charge sound | one long beam that follows slowly | outrun its turn | 12 s | ROLL_CATCH |
| Gyabure | 2-3 | 12 t | his back plates open | he flies and dives | move out of the marked line | 9 s | GAP_CLOSE |
| Prushka Hum | 1-3 | 18 t | a soft hum | a sound ring stuns players near him for 1 s | keep 5 blocks away | 14 s | PARTY |
| Umbra Hands | 2-3 | 16 t | dark hands reach from the floor | grab a player for 2 s | keep moving | 12 s | - |
| Air Lance | 2-3 | 10 t | he turns his helmet up | a beam at a player in the air | stay low | 6 s | ANTI_FLY |
| Second Body | 3, once | 30 t | his body falls, a new one steps out of a tube | comes back at 20 % health | be ready for the second round | 99 s | - |

**AI.** Calm, keeps distance, studies you (the Souls brain learns faster for him: profile LEGEND). Party: Prushka Hum. Runner: Sparacia. Flyer: Air Lance.
**Drops.** Crucible; 15 % Cartridge Necklace (cosmetic only); title 'Dawn Breaker'.
**Worst case.** 1 boss; the second body replaces the first.

## 21. Zegion, the Labyrinth Guardian - Floor boss, Abyssal 70

**Series.** Tensura. **Why here.** Echo. *"Master's labyrinth will not fall."*
**Sources (links, not opened in this session).** [WN:Zegion](https://breezewiki.discard.no/tensura/wiki/WN:Zegion)
**Look.** A slim insect warrior in shining green-black armour, a calm face, no weapon (he fights with his hands); 2.2 blocks tall.
**Arena.** A bare white square 33x33, the 80th floor's 'nothing but a fight' room.
**Numbers.** Health 3.0 G, hit 1.2 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-50 % | pure martial art |
| 2 | 50-0 % | Dimensional Prison: parts of the arena close |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Palm Strike | 1-2 | 8 t | a short step | palm hit, 1.0 H, pushes 4 blocks | block | 3 s | - |
| Counter Stance | 1-2 | 10 t | he stands still, arms open | any hit on him in 2 s is answered by a throw | do not hit; wait it out | 10 s | PUNISH |
| Shatter Kick | 1-2 | 12 t | a leg raised high | axe kick, breaks guard | side step | 7 s | GUARD_BREAK |
| Dimension Step | 1-2 | 10 t | the air bends | steps behind the farthest player | watch the bend | 8 s | ANTI_RUN |
| Dimensional Prison | 2 | 20 t | lines cut the floor into squares | 4 squares close (blocked for 10 s); anyone inside takes 1.0 H | leave the lined squares | 18 s | ROLL_CATCH |
| Insect Swarm | 2 | 18 t | a buzz | a swarm of small insects (Fx) blinds and slows players near him | back off | 15 s | PARTY |
| Sky Grab | 1-2 | 10 t | he looks up | grabs a flying player and slams | stay low | 6 s | ANTI_FLY |

**AI.** The best martial artist of the set; reads guard and rolls (profile LEGEND). Party: Insect Swarm. Runner: Dimension Step. Flyer: Sky Grab.
**Drops.** Crucible; title 'Through the Labyrinth'.
**Worst case.** 1 boss; the prison squares are a server-side zone (no blocks).

## 22. Cocytus, Lord of Frost - Floor boss, Abyssal 80

**Series.** Overlord. **Why here.** Echo. *"Warrior. Show me your strength."*
**Sources (links, not opened in this session).** [Cocytus](https://overlordmaruyama.fandom.com/wiki/Cocytus)
**Look.** A huge pale-blue insect warrior, 2.5 blocks, four arms each with a different weapon (sword, halberd, mace, katana), ice breath.
**Arena.** A frozen hall 35x35, ice pillars.
**Numbers.** Health 3.3 G, hit 1.2 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-60 % | two arms |
| 2 | 60-25 % | four arms |
| 3 | 25-0 % | Frost Aura: the hall freezes |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Twin Cut | 1-3 | 8 t | two arms swing | two cuts | block | 3 s | - |
| Halberd Reach | 1-3 | 12 t | halberd level | long thrust 7 blocks | side step | 6 s | ANTI_RUN |
| Four-Arm Flurry | 2-3 | 14 t | all four arms lift | 4 hits from 4 weapons, 0.5 H each | back off | 9 s | PARTY |
| Mace Crush | 2-3 | 16 t | the mace rises | crush, breaks guard | side step | 9 s | GUARD_BREAK |
| Frost Breath | 1-3 | 18 t | white breath | cone, slow 4 s | get behind | 12 s | - |
| Iai Katana | 2-3 | 10 t | katana hand on hilt | fast draw at a player who rolls early | roll late | 8 s | ROLL_CATCH |
| Ice Pillar | 1-3 | 10 t | the ice under a flyer glows | an ice spike at anyone 2+ blocks up | stay low | 6 s | ANTI_FLY |
| Frost Aura | 3 | 20 t | ice spreads from him | everyone within 10 blocks slowed 30 % for 15 s | fight from range | 30 s | DEFENSIVE |

**AI.** An honourable warrior: fights the strongest melee player face to face. Party: Four-Arm Flurry. Runner: Halberd Reach. Flyer: Ice Pillar.
**Drops.** Crucible; Cocytus's relic from Wave 37 if it exists; title 'A Worthy Warrior'.
**Worst case.** 1 boss.

## 23. Albedo, Overseer of the Guardians - Floor boss, Abyssal 90

**Series.** Overlord. **Why here.** Echo. *"Lower beings, you stand before the overseer."*
**Sources (links, not opened in this session).** [Albedo](https://overlordmaruyama.fandom.com/wiki/Albedo)
**Look.** Long black hair, white horns, black feathered wings, a white dress over black full armour in phase 2, a halberd (Ginnungagap).
**Arena.** A throne approach 31x45 with red banners.
**Numbers.** Health 3.5 G, hit 1.2 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-50 % | dress, halberd, grace |
| 2 | 50-0 % | Hermes Trismegistus armour: heavy, shield of absorption |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Ginnungagap Sweep | 1-2 | 12 t | halberd behind her | huge sweep, 1.1 H | jump | 6 s | PARTY |
| Wing Rush | 1-2 | 12 t | black wings spread | flies in, 1.0 H | side step | 8 s | GAP_CLOSE |
| Overseer's Command | 1-2 | 20 t | she points | 2 death knights (0.15 G) appear | kill them | 30 s | - |
| Absorb Shield | 2 | 10 t | armour glows black | the next 3 hits heal her shield instead | wait 3 s | 12 s | DEFENSIVE |
| Void Thrust | 2 | 16 t | halberd tip goes black | piercing line 10 blocks | leave the line | 9 s | ANTI_RUN |
| Guard Breaker | 1-2 | 14 t | she spins the halberd | breaks shields | do not block | 9 s | GUARD_BREAK |
| Feather Rain | 1-2 | 12 t | she rises | black feathers fall on flyers | stay low | 7 s | ANTI_FLY |

**AI.** A wall: the tank boss of the set. Party: Command and Sweep. Runner: Void Thrust. Flyer: Feather Rain.
**Drops.** Crucible; Albedo's relic from Wave 37 if it exists; title 'Overseen'.
**Worst case.** 1 boss + 2 knights.

## 24. Ainz Ooal Gown, the Sorcerer King - Floor boss, Abyssal 100

**Series.** Overlord. **Why here.** Echo (the throne room of a tomb the dungeon dreamed). *"Welcome to the Great Tomb. Your stay will be brief."*
**Sources (links, not opened in this session).** [Ainz Ooal Gown](https://overlordmaruyama.fandom.com/wiki/Ainz_Ooal_Gown)
**Look.** A skeleton lich in a dark robe with gold trim, a red orb in his ribs, a staff with 7 snakes holding 7 gems; red eye lights.
**Arena.** A throne room 41x51 with 41 banners; a red carpet; the throne at the back.
**Numbers.** Health 4.0 G, hit 1.3 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-70 % | tier-magic duel |
| 2 | 70-35 % | summons |
| 3 | 35-0 % | The Goal of All Life is Death: a 12-second clock |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Grasp Heart | 1-3 | 20 t | his hand closes slowly, a heart icon over a player | 1.4 H to that player (hit cap applies) | break line of sight before the hand closes | 14 s | - |
| Reality Slash | 1-3 | 14 t | a line appears in the air | a cut along the line, 1.2 H | leave the line | 9 s | ANTI_RUN |
| Negative Burst | 1-3 | 12 t | black light at his feet | pushes everyone away, 0.8 H | stay back | 10 s | PARTY |
| Create Undead | 2-3 | 20 t | the floor cracks | 2 death knights (0.15 G) | kill them | 30 s | - |
| Fly | 1-3 | 10 t | he rises | he hovers 4 blocks up for 6 s; only ranged/jump hits reach | use ranged or wait | 18 s | DEFENSIVE |
| Triplet Maximize Lightning | 2-3 | 16 t | three lightning circles | 3 bolts on 3 players, one always on the highest player | move; stay low | 10 s | ROLL_CATCH, ANTI_FLY |
| Shooting Star (once) | 3 | 30 t | a star ring, his staff glows | his next spell hits 3 times | interrupt with a heavy hit (poise) | 99 s | - |
| The Goal of All Life is Death | 3, once | 240 t | a clock with 12 marks appears over him | when it ends, everyone not inside a lit circle (4 circles appear) takes 90 % max health | stand in a lit circle; or kill him first | 99 s | - |

**AI.** A careful caster who uses the right spell for the player (profile LEGEND). Party: Negative Burst, Lightning. Runner: Reality Slash. Flyer: his own Fly plus Lightning.
**Drops.** Crucible; Ainz's relic from Wave 37 if it exists; 2 Shadow Cores; title 'Supreme One'.
**Worst case.** 1 boss + 2 knights.

## 25. Gajeel Redfox, Iron Dragon Slayer - Mini boss, puzzle door, 11-60

**Series.** Fairy Tail. **Why here.** Echo. *"Gihi. You've got guts."*
**Sources (links, not opened in this session).** [Gajeel Redfox](https://fairytail.fandom.com/wiki/Gajeel_Redfox)
**Look.** Long black wild hair, iron studs on his face, a tunic, arm turns into an iron sword or club.
**Arena.** A smithy 21x21.
**Numbers.** Health 0.8 G, hit 0.8 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-50 % | iron club |
| 2 | 50-0 % | Iron Dragon scales: 30 % less damage taken until hit by lightning or a heavy hit |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Iron Club | 1-2 | 10 t | arm turns into a club | long punch 6 blocks | side step | 4 s | ANTI_RUN |
| Iron Sword | 1-2 | 12 t | arm turns into a saw sword | sweep | jump | 6 s | PARTY |
| Iron Shadow | 1-2 | 10 t | he melts into shadow | appears behind | turn | 8 s | GAP_CLOSE |
| Karma Demon | 2 | 18 t | iron spears behind him | spears rain on a zone | leave the zone | 12 s | ROLL_CATCH |
| Scale Up | 2 | 8 t | grey scales | takes less damage | use lightning or heavy hits | 15 s | DEFENSIVE |
| Iron Pillar | 1-2 | 10 t | he looks up | iron club at a flyer | stay low | 6 s | ANTI_FLY |

**AI.** A brawler. Party: Iron Sword. Runner: Iron Club. Flyer: Iron Pillar.
**Drops.** Fairy Tail family drop or chest; 35 % Djinn Seal only if he is the floor's hidden mini boss.
**Worst case.** 1 entity.

## 26. Juvia Lockser, Rain Woman - Mini boss, puzzle door, 11-60

**Series.** Fairy Tail. **Why here.** Echo. *"Drip, drip, drop."*
**Sources (links, not opened in this session).** [Juvia Lockser](https://fairytail.fandom.com/wiki/Juvia_Lockser)
**Look.** Wavy blue hair, a long blue coat, a fur hat, a little umbrella; her body turns to water (a see-through layer).
**Arena.** A flooded chapel 21x21 (water is Fx on the floor, not real water).
**Numbers.** Health 0.7 G, hit 0.7 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-50 % | Water Body: plain hits pass through her 30 % of the time |
| 2 | 50-0 % | Rain: the room rains; her moves are stronger |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Water Slicer | 1-2 | 10 t | a water blade arcs | 3 water blades | side step | 5 s | ANTI_RUN |
| Water Lock | 1-2 | 16 t | a water sphere forms on a player | traps them 3 s, they take damage over time | a friend hits the sphere, or wait | 14 s | - |
| Water Body | 1-2 | 8 t | she ripples | hits pass through 30 % for 4 s | use lightning or heat | 12 s | DEFENSIVE |
| Water Nebula | 2 | 18 t | two water spouts | two spirals cross the room | leave the crossing | 12 s | PARTY |
| Raging Torrent | 2 | 14 t | a wave rises | pushes everyone to a wall | jump | 12 s | ROLL_CATCH |
| Geyser | 1-2 | 10 t | bubbles under a flyer | a water spout knocks flyers down | stay low | 6 s | ANTI_FLY |

**AI.** Keeps away and traps. Party: Water Nebula. Runner: Slicer. Flyer: Geyser.
**Drops.** Fairy Tail family drop or chest.
**Worst case.** 1 entity.

## 27. Mirajane Strauss, Satan Soul - Mini boss, puzzle door, 31-100

**Series.** Fairy Tail. **Why here.** Echo. *"Oh my. Let's play."*
**Sources (links, not opened in this session).** [Mirajane Strauss](https://fairytail.fandom.com/wiki/Mirajane_Strauss)
**Look.** Long white hair; Satan Soul form: dark wings, a tail, purple scales on arms and legs, a dark leotard. (The mod has `UltSatanCoreLayer` VFX: reuse it.)
**Arena.** A ruined cathedral 23x23.
**Numbers.** Health 0.9 G, hit 0.9 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-50 % | smile and Satan Soul |
| 2 | 50-0 % | Sitri form: faster and fiery |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Evil Explosion | 1-2 | 16 t | a dark ball in her hands | a dark blast, 4 blocks | leave the circle | 9 s | PARTY |
| Demon Blast | 1-2 | 12 t | she aims a palm | a beam at the farthest player | cover | 8 s | ANTI_RUN |
| Soul Extinction | 2 | 26 t | a huge dark orb grows | a huge orb, 1.3 H, 6-block blast | out of the ring or interrupt (poise) | 18 s | - |
| Wing Strike | 1-2 | 10 t | wings snap | flying slash | side step | 6 s | GAP_CLOSE |
| Tail Whip | 1-2 | 8 t | the tail rises | hits behind her | do not stand behind long | 5 s | ROLL_CATCH |
| Sky Chase | 1-2 | 10 t | she looks up | flies at a flyer | stay low | 6 s | ANTI_FLY |

**AI.** A teasing caster who turns brutal under 50 %. Party: Evil Explosion. Runner: Demon Blast. Flyer: Sky Chase.
**Drops.** Fairy Tail family drop or chest; 35 % Djinn Seal if hidden.
**Worst case.** 1 entity.

## 28. Tusk, the High Orc Shaman - Mini boss, puzzle door, 21-80

**Series.** Solo Leveling. **Why here.** Echo. *"(orc words) Burn."*
**Sources (links, not opened in this session).** [Tusk](https://solo-leveling.fandom.com/wiki/Tusk)
**Look.** A huge green-grey orc with tusks, a bone staff, ritual paint; floating fire orbs.
**Arena.** An orc shrine 21x21 with 3 fire braziers.
**Numbers.** Health 0.8 G, hit 0.8 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-50 % | fire and buffs |
| 2 | 50-0 % | Gravity: he can slow and press players down |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Fire Orb | 1-2 | 12 t | orbs circle him | 3 fire orbs at one player | cover | 6 s | ANTI_RUN |
| Flame Ring | 1-2 | 16 t | fire runs around a player | a ring of fire closes | jump out early | 12 s | ROLL_CATCH |
| Orc Rally | 1-2 | 20 t | he slams the staff | 2 orcs (0.08 G) come | kill them | 25 s | PARTY |
| Gravity Press | 2 | 14 t | the air goes heavy, purple | slows and presses a player 3 s | move out of the purple ring | 12 s | ANTI_FLY |
| Staff Swing | 1-2 | 8 t | staff back | melee swing | block | 4 s | - |
| Brazier Burst | 1-2 | 18 t | a brazier flares | fire bursts from all braziers | stay away from braziers | 14 s | - |

**AI.** A caster who hides behind orcs. Party: Orc Rally. Runner: Fire Orb. Flyer: Gravity Press.
**Drops.** Shadow Core 25 %; chest.
**Worst case.** 1 + 2 orcs.

## 29. Baruka, the Ice Elf Chief - Mini boss, puzzle door, 21-80

**Series.** Solo Leveling. **Why here.** Echo. *"You'll never leave this snow alive."*
**Sources (links, not opened in this session).** [Baruka](https://solo-leveling.fandom.com/wiki/Baruka)
**Look.** A lean ice elf with pale blue skin, white fur armour, twin ice daggers.
**Arena.** A snow forest room 23x23 (white fog).
**Numbers.** Health 0.7 G, hit 0.9 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-50 % | daggers |
| 2 | 50-0 % | Blizzard: fog, he hides |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Dagger Flurry | 1-2 | 8 t | daggers glint | fast cuts | block | 3 s | - |
| Ice Spear | 1-2 | 12 t | a spear of ice forms | thrown spear | side step | 6 s | ANTI_RUN |
| Vanish | 2 | 10 t | snow swirls | invisible 3 s | watch footprints in the snow | 12 s | ROLL_CATCH |
| Frost Bite | 1-2 | 10 t | a blue flash | a cut that slows 3 s | keep moving | 7 s | PUNISH |
| Blizzard | 2 | 20 t | the fog thickens | fog for 10 s; only footprints show | stay together | 25 s | PARTY |
| Leap Slash | 1-2 | 10 t | he crouches | jumps at a flyer | stay low | 6 s | ANTI_FLY |

**AI.** Assassin; picks the weakest. Party: Blizzard. Runner: Ice Spear. Flyer: Leap Slash.
**Drops.** Shadow Core 25 %; chest.
**Worst case.** 1 entity.

## 30. Beru, the Ant King - Mini boss, puzzle door, 51-150

**Series.** Solo Leveling. **Why here.** Echo. *"(a shriek)"*
**Sources (links, not opened in this session).** [Beru](https://solo-leveling.fandom.com/wiki/Beru)
**Look.** A black-purple ant humanoid with a long tail, sharp claws, wings that fold. (The mod uses Beru as a Beast Will core look: reuse that art direction, not the core item.)
**Arena.** An ant tunnel room 23x23 with 3 holes.
**Numbers.** Health 0.9 G, hit 1.0 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-50 % | claws |
| 2 | 50-0 % | he eats a fallen ant to heal once, then is faster |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Claw Rend | 1-2 | 8 t | claws spread | fast slashes | block | 3 s | - |
| Lunge | 1-2 | 10 t | he coils | fast lunge 10 blocks | side step | 6 s | GAP_CLOSE |
| Shriek | 1-2 | 16 t | head thrown back | stuns players within 5 blocks for 1 s | keep distance | 14 s | PARTY |
| Acid Spray | 1-2 | 12 t | jaws open, green | acid cone; armour weakened 4 s | get behind | 9 s | ANTI_RUN |
| Burrow | 1-2 | 14 t | he digs | comes up under a player | move when the ground shakes | 12 s | ROLL_CATCH |
| Wing Burst | 2 | 10 t | wings open | flies at a flyer | stay low | 6 s | ANTI_FLY |

**AI.** Very fast and relentless. Party: Shriek. Runner: Acid Spray. Flyer: Wing Burst.
**Drops.** 35 % Djinn Seal if hidden; chest. Never a Beast Will core (Beast Will keeps its own sources).
**Worst case.** 1 entity.

## 31. Judar, the Black Magi - Mini boss, puzzle door, 31-150

**Series.** Magi. **Why here.** Trial (a Magi who hunts Djinn). *"You want a Djinn? Beat me first, idiot."*
**Sources (links, not opened in this session).** [Judar](https://magi.fandom.com/wiki/Judar)
**Look.** Long black braided hair, red eyes, a white top and baggy pants, a wand; black Rukh (black butterflies, Fx).
**Arena.** A desert ruin 23x23.
**Numbers.** Health 0.9 G, hit 0.9 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-50 % | ice and gravity |
| 2 | 50-0 % | Black Rukh: his spells leave black pools |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Thalg al-Salos | 1-2 | 12 t | ice spears gather | ice spears at a player | cover | 6 s | ANTI_RUN |
| Gravity Press | 1-2 | 14 t | a purple ring | slows and pulls down a player | leave the ring | 10 s | ANTI_FLY |
| Borg | 1-2 | 8 t | a shimmering ball around him | his shield blocks the next 3 hits | break it with 3 fast hits | 12 s | DEFENSIVE |
| Ice Hammer | 1-2 | 18 t | a huge ice block above | drops on a zone | leave the shadow | 12 s | ROLL_CATCH |
| Black Rukh Swarm | 2 | 16 t | black butterflies | swarm that drains magicules | keep away | 14 s | PARTY |
| Flight Taunt | 1-2 | 10 t | he floats up | hovers 3 s and fires | ranged | 10 s | - |

**AI.** A bratty caster. Party: Black Rukh Swarm. Runner: Thalg al-Salos. Flyer: Gravity Press.
**Drops.** The canon pick for the hidden Djinn mini boss: 35 % Djinn Seal when hidden.
**Worst case.** 1 entity.

## 32. Adalman, the Lich Priest - Mini boss, puzzle door, 41-150

**Series.** Tensura. **Why here.** Echo. *"By the light of my faith, rest."*
**Sources (links, not opened in this session).** [Dungeon](https://breezewiki.discard.no/tensura/wiki/Dungeon)
**Look.** A skeleton priest in white and gold robes, a holy staff, a dragon zombie pet (stays in the background as a statue).
**Arena.** A bone chapel 23x23.
**Numbers.** Health 0.8 G, hit 0.8 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-50 % | holy magic |
| 2 | 50-0 % | Holy Field: undead helpers |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Holy Lance | 1-2 | 12 t | a lance of light forms | light lance at a player | side step | 6 s | ANTI_RUN |
| Disintegration | 1-2 | 22 t | a white circle at a player's feet | a pillar of light, 1.2 H | leave the circle | 14 s | ROLL_CATCH |
| Raise Dead | 1-2 | 18 t | bones rattle | 3 skeletons (0.04 G) | kill them | 25 s | PARTY |
| Holy Field | 2 | 16 t | gold light on the floor | players in it are slowed, skeletons heal | leave the field | 20 s | DEFENSIVE |
| Staff Strike | 1-2 | 8 t | staff swung | melee | block | 4 s | - |
| Light Wing | 1-2 | 10 t | light gathers above | light at a flyer | stay low | 6 s | ANTI_FLY |

**AI.** Support caster. Party: Raise Dead. Runner: Holy Lance. Flyer: Light Wing.
**Drops.** Chest; 35 % Djinn Seal if hidden.
**Worst case.** 1 + 3 skeletons.

## 33. The Goblin Paladin - Mini boss, puzzle door, 11-60

**Series.** Goblin Slayer. **Why here.** Memory. *"(a goblin preaching)"*
**Sources (links, not opened in this session).** [Goblin Paladin](https://goblin-slayer.fandom.com/wiki/Goblin_Paladin)
**Look.** A goblin in stolen holy armour (too big), a crooked sword and a church shield.
**Arena.** A defiled chapel 21x21.
**Numbers.** Health 0.6 G, hit 0.7 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-50 % | shield and sword |
| 2 | 50-0 % | it throws the shield and fights dirty |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Shield Wall | 1 | 8 t | shield up | blocks front 3 s | flank | 8 s | DEFENSIVE |
| Dirty Cut | 1-2 | 8 t | a sneer | cut, bleed 3 s | block | 4 s | - |
| Shield Throw | 2 | 14 t | it spins the shield | throws it at the farthest player | cover | 8 s | ANTI_RUN |
| Sand Throw | 1-2 | 10 t | it grabs dirt | blinds 2 s | turn away | 12 s | PUNISH |
| Call the Flock | 1-2 | 20 t | it raises the sword | 4 goblins | kill them | 25 s | PARTY |
| Jump Stab | 1-2 | 10 t | it crouches | jumps at a flyer | stay low | 6 s | ANTI_FLY |

**AI.** Cowardly: retreats behind goblins under 30 %. Party: Call the Flock. Runner: Shield Throw. Flyer: Jump Stab.
**Drops.** Chest.
**Worst case.** 1 + 4 goblins.

## 34. The Skull Reaper - Mini boss, puzzle door, 61-200

**Series.** Sword Art Online. **Why here.** Memory. *"(bone rattling)"*
**Sources (links, not opened in this session).** [The Skull Reaper](https://swordartonline.fandom.com/wiki/The_Skull_Reaper)
**Look.** A huge bone centipede with a skull head and two scythe arms, 6 blocks long (segments).
**Arena.** A round bone room 25 across.
**Numbers.** Health 1.0 G, hit 1.2 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-50 % | scythes |
| 2 | 50-0 % | it climbs the walls |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Scythe Reap | 1-2 | 12 t | a scythe lifts | a huge cut, 1.3 H | block with two players, or dodge | 5 s | GUARD_BREAK |
| Double Reap | 1-2 | 16 t | both scythes lift | cross cut | back off | 8 s | PARTY |
| Coil | 1-2 | 14 t | its body curls | its body sweeps the room's edge | stand in the middle | 10 s | ANTI_RUN |
| Wall Crawl | 2 | 12 t | it climbs | drops on a player | move out of the shadow | 10 s | ROLL_CATCH |
| Bone Spit | 1-2 | 10 t | skull jaw opens | bone shards at a flyer | stay low | 6 s | ANTI_FLY |
| Tail Lash | 1-2 | 8 t | the tail end lifts | hits behind | do not stand at its tail | 5 s | - |

**AI.** A party check: the scythes are meant to be blocked by two people. Party: Double Reap. Runner: Coil. Flyer: Bone Spit.
**Drops.** Chest; 35 % Djinn Seal if hidden.
**Worst case.** 1 entity (segments are model parts, not entities).

## 35. The Mimic Sovereign - Mini boss, puzzle door, any

**Series.** Original (D&D-inspired). **Why here.** Trial. *"(a chest laughs)"*
**Sources (links, not opened in this session).** [Mimic](https://forgottenrealms.fandom.com/wiki/Mimic)
**Look.** A big treasure chest 2 blocks wide with a long tongue and teeth; 5 smaller chests around it, some fake.
**Arena.** A treasure room 21x21 with 6 chests.
**Numbers.** Health 0.7 G, hit 0.8 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-50 % | chests shuffle |
| 2 | 50-0 % | it opens and bites |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Shuffle | 1 | 20 t | the chests rattle and slide | the chests swap places; the real one hides | watch which one has a scratch mark | 15 s | - |
| Tongue Grab | 1-2 | 12 t | a tongue flicks | pulls a player in | side step | 8 s | GAP_CLOSE |
| Bite | 1-2 | 8 t | lid opens | bite, 1.0 H | block | 4 s | PUNISH |
| Coin Spray | 1-2 | 12 t | it coughs gold | coins fly at the farthest player | cover | 8 s | ANTI_RUN |
| Glue | 1-2 | 14 t | it drools | sticky floor | jump | 10 s | ROLL_CATCH |
| Lid Snap | 1-2 | 10 t | it jumps | snaps at a flyer | stay low | 6 s | ANTI_FLY |

**AI.** A trick fight. Party: fake chests bite those who open them. Runner: Coin Spray. Flyer: Lid Snap.
**Drops.** A treasure chest (it was a chest after all).
**Worst case.** 1 + 5 chest props.

## 36. Kamish, the Dragon of Ruin - Hidden boss, Hidden world 'The Dragon's Nest'

**Series.** Solo Leveling. **Why here.** Trial. *"(a voice in your head) Kneel, insects."*
**Sources (links, not opened in this session).** [Kamish](https://solo-leveling.fandom.com/wiki/Kamish)
**Look.** A dragon 12 blocks long with dark red scales, horns, glowing yellow eyes. Huge but low-poly-blocky.
**Arena.** A volcanic nest 61x61 in a pocket cell; 4 stone shelters.
**Rules of the world.** Rule 1: 'Do not look at the dragon when it sleeps' (facing it while its eyes are closed = 40 % damage). Rule 2: 'Hide when it breathes' (outside a shelter during Dragon Fear = 95 %). Rule 3: 'Take nothing from the nest' (picking up gold before it dies = it wakes in rage).
**Numbers.** Health 4.0 G, hit 1.4 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-60 % | it sleeps and wakes |
| 2 | 60-25 % | flies around the nest |
| 3 | 25-0 % | Dragon Fear every 30 s |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Claw | 1-3 | 12 t | a claw raised | 1.3 H | side step | 5 s | - |
| Tail Sweep | 1-3 | 14 t | tail lifts | sweeps the back half | jump | 8 s | PARTY |
| Breath | 1-3 | 24 t | throat glows red | a fire cone across the nest | get behind a shelter | 14 s | ANTI_RUN |
| Wing Gust | 2-3 | 16 t | wings lift | pushes everyone 8 blocks | hold behind a shelter | 12 s | - |
| Dragon Fear | 3 | 40 t | a roar, the screen shakes, a 3 s count | 95 % max health to anyone outside a shelter | hide (rule 2) | 30 s | - |
| Sky Catch | 2-3 | 12 t | it turns its head up | bites a flyer | stay low | 6 s | ANTI_FLY |
| Stomp | 1-3 | 14 t | a foot lifted | stomp, a 6-block ring | move | 9 s | ROLL_CATCH |

**AI.** A giant: big punish windows. Party: Tail Sweep. Runner: Breath. Flyer: Sky Catch.
**Drops.** Kamish's Wrath dagger relic (Legend, check if the mod has it), 35 % Djinn Seal, 5 Shadow Cores; title 'Dragon Slayer'.
**Worst case.** 1 entity in a pocket cell; built in slices like the pocket tombs.

## 37. Zeref, the Black Wizard - Hidden boss, Hidden world 'The Island of the Cursed'

**Series.** Fairy Tail. **Why here.** Trial. *"Please... do not value your life here."*
**Sources (links, not opened in this session).** [Zeref Dragneel](https://fairytail.fandom.com/wiki/Zeref_Dragneel)
**Look.** Black hair, a black and gold robe with a white sash, a calm sad face; black death waves (Fx).
**Arena.** A quiet island glade 51x51 in a pocket cell; dead trees.
**Rules of the world.** The Ankhseram curse: the more you care for life, the more he kills. Rule 1: 'Do not heal near him' (healing within 12 blocks of him = a death wave at you). Rule 2: 'Do not stand together' (3+ players within 4 blocks = a death wave on all). Rule 3: 'Do not run' (sprinting = slowness 6 s).
**Numbers.** Health 3.5 G, hit 1.2 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-50 % | the curse |
| 2 | 50-0 % | Black magic: he attacks back |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Death Wave | 1-2 | 16 t | a black ring grows round him | a ring of death, 1.2 H | jump over or be far | 10 s | PARTY |
| Curse Pulse | 1-2 | 12 t | black lines on the ground to a player | punishes a broken rule, 95 % max health | keep the rules | 4 s | - |
| Black Arrows | 2 | 14 t | black arrows form | arrows at the farthest player | cover | 8 s | ANTI_RUN |
| Time Arc | 2 | 18 t | a clock symbol | slows a player 50 % for 4 s | keep moving | 12 s | ROLL_CATCH |
| Shadow Grip | 2 | 12 t | shadows reach up | grabs a flyer | stay low | 6 s | ANTI_FLY |
| Sorrow | 1-2 | 20 t | he stops and looks away | he cannot be hurt for 3 s | use it to reposition | 20 s | DEFENSIVE |

**AI.** He does not want to fight; he is the curse. Party: punished for clumping. Runner: Black Arrows. Flyer: Shadow Grip.
**Drops.** Book of Zeref page (a lore item), 35 % Djinn Seal; title 'Uncursed'.
**Worst case.** 1 entity in a pocket cell.

## 38. The Bell-Wraith of Silence - Hidden boss, Hidden world 'The Silent Belfry'

**Series.** Original. **Why here.** Trial. *"(a bell, once)"*
**Sources.** Original design: no source.
**Look.** A tall veiled wraith in grey robes with a bronze bell for a head; 8 bells hang from the ceiling.
**Arena.** A tall belfry 31x31x40 in a pocket cell, spiral stairs.
**Rules of the world.** Rule 1: 'Make no sound' (sprinting, hitting a bell, breaking a pot or attacking within 6 blocks of a hanging bell rings it; each ring = 30 % damage to all). Rule 2: 'Ring the last bell yourself' (the fight ends only when a player rings the top bell with the Wraith under 10 %).
**Numbers.** Health 3.0 G, hit 1.1 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-50 % | hunts by sound |
| 2 | 50-0 % | bells start to swing by themselves; quiet zones shrink |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Toll | 1-2 | 16 t | its head-bell swings | a sound wave ring, 1.0 H | jump or be far | 9 s | PARTY |
| Hunt by Sound | 1-2 | 10 t | it turns to the last noise | dashes to the noisiest player | stay quiet | 6 s | GAP_CLOSE |
| Veil Grab | 1-2 | 12 t | its sleeves reach | pulls a player in | side step | 8 s | - |
| Echo | 1-2 | 14 t | a bell echoes | repeats the last ring's damage | do not ring twice | 12 s | ROLL_CATCH |
| Rope Lash | 1-2 | 10 t | bell ropes snap | ropes hit flyers | stay on the stairs | 6 s | ANTI_FLY |
| Shriek of Bronze | 2 | 18 t | it rises, a high hum | silence: no spells 3 s | melee it | 15 s | ANTI_RUN |

**AI.** Deaf to quiet players, deadly to loud ones. Party: Toll. Runner: Shriek. Flyer: Rope Lash.
**Drops.** Silent Bell (a Unique charm: muffles your footsteps), 35 % Djinn Seal; title 'Silence'.
**Worst case.** 1 entity; bells are blocks with a state, rung by the server.

## 39. The Mirror Court - Hidden boss, Hidden world 'The Hall of Reflections'

**Series.** Original. **Why here.** Trial. *"Which of you is real?"*
**Sources.** Original design: no source.
**Look.** A hall of tall mirrors; the boss is a mirror knight made of glass shards (the model reflects colours of the player, a tint).
**Arena.** A 41x41 hall of 12 mirrors in a pocket cell.
**Rules of the world.** Rule 1: 'Never strike your own reflection' (hitting a mirror copy of yourself = that hit comes back at you). Rule 2: 'Break the mirror that does not move with you' (one mirror is wrong each phase; breaking it hurts the boss 25 %).
**Numbers.** Health 2.8 G, hit 1.0 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-75 % | 1 wrong mirror |
| 2 | 75-50 % | 2 |
| 3 | 50-25 % | 3 |
| 4 | 25-0 % | the knight fights alone |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Shard Slash | 1-4 | 10 t | glass sword glints | slash | block | 4 s | - |
| Reflection | 1-3 | 16 t | a mirror shimmers | a copy of a player steps out and fights (0.1 G) | fight the copy, never yourself | 20 s | PARTY |
| Mirror Step | 1-4 | 10 t | it walks into a mirror | comes out of another one behind a player | watch the mirrors | 8 s | GAP_CLOSE |
| Shatter Burst | 4 | 18 t | cracks spread over it | shards fly all around | back off | 12 s | ANTI_RUN |
| Glare | 1-4 | 12 t | a mirror flashes | a light beam at a flyer | stay low | 6 s | ANTI_FLY |
| Swap | 1-3 | 14 t | two players glow | two players swap places | be ready | 16 s | ROLL_CATCH |

**AI.** A thinking fight. Party: Reflection. Runner: Shatter Burst. Flyer: Glare.
**Drops.** Mirror Shard (Unique), 35 % Djinn Seal; title 'The Real One'.
**Worst case.** 1 boss + at most 4 copies in a pocket cell.

## 40. Beretta, the Labyrinth's Doll - Overstay Boss, floors 101-200

**Series.** Tensura. **Why here.** The dungeon itself (Ramiris's guardian doll). *"Lady Ramiris says you have stayed long enough."*
**Sources (links, not opened in this session).** [Dungeon](https://breezewiki.discard.no/tensura/wiki/Dungeon)
**Look.** A tall doll knight of black and silver metal, ball joints, a mask face with a slit; 2.5 blocks.
**Arena.** Any floor (it hunts).
**Numbers.** Health 3.0 G, hit 1.3 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-50 % | puppet strikes |
| 2 | 50-0 % | it splits into 3 small dolls (each 0.4 G) for 20 s, then rejoins |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Doll Punch | 1-2 | 8 t | joints click | fast punches | block | 3 s | - |
| String Pull | 1-2 | 12 t | silver strings shine | pulls a far player to it | break line of sight | 9 s | ANTI_RUN |
| Joint Spin | 1-2 | 12 t | its torso turns | a 360 spin | back off | 8 s | PARTY |
| Wall Run | 1-2 | 10 t | it jumps to a wall | drops behind | turn | 10 s | ROLL_CATCH |
| Split | 2 | 20 t | its body cracks into 3 | 3 dolls | kill one to weaken the others | 30 s | - |
| String Snare | 1-2 | 10 t | strings rise | pulls a flyer down | stay low | 6 s | ANTI_FLY |

**AI.** Hunts the player who stayed longest. Escape: stairs or skip gate.
**Drops.** Doll Core (crafting); the floor's overstay timer stops for the party.
**Worst case.** At most 6 alive server-wide (overstayMaxAlive); split = 3 for 20 s.

## 41. The Crimson Splitjaw - Overstay Boss, floors 201-400

**Series.** Made in Abyss. **Why here.** The dungeon itself (a predator of the deep). *"(a hiss)"*
**Sources (links, not opened in this session).** [Crimson Splitjaw](https://madeinabyss.fandom.com/wiki/Crimson_Splitjaw)
**Look.** A red long-necked predator with a split jaw, 4 legs, blades on its tail; low and fast.
**Arena.** Any floor.
**Numbers.** Health 3.0 G, hit 1.3 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-50 % | stalks |
| 2 | 50-0 % | it hides and strikes |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Split Bite | 1-2 | 10 t | the jaw opens in four | bite, bleed 4 s | block | 4 s | PUNISH |
| Pounce | 1-2 | 12 t | it crouches | pounces 12 blocks | side step | 7 s | GAP_CLOSE |
| Tail Blade | 1-2 | 12 t | tail lifts | sweep | jump | 8 s | PARTY |
| Neck Lash | 1-2 | 8 t | its neck pulls back | long bite 6 blocks | back off further | 5 s | ANTI_RUN |
| Ambush | 2 | 16 t | it vanishes into shadow | next bite 1.5 H | stay in light | 14 s | ROLL_CATCH |
| Leap Snap | 1-2 | 10 t | it looks up | jumps at a flyer | stay low | 6 s | ANTI_FLY |

**AI.** A predator: picks the slowest. Escape: stairs or skip gate.
**Drops.** Splitjaw Fang; the overstay timer stops.
**Worst case.** At most 6 alive server-wide.

## 42. The Patient Eye - Overstay Boss, floors 401-700

**Series.** Original (beholder-inspired). **Why here.** The dungeon itself (it watches; then it acts). *"(silence, then a blink)"*
**Sources (links, not opened in this session).** [Beholder](https://forgottenrealms.fandom.com/wiki/Beholder)
**Look.** A floating eye 3 blocks wide with 6 small eye stalks, grey-purple; its stare is a cone Fx.
**Arena.** Any floor.
**Numbers.** Health 3.0 G, hit 1.2 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | 100-50 % | stares |
| 2 | 50-0 % | it closes its main eye: anti-magic cone |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Stare Beam | 1-2 | 14 t | a stalk turns to you | beam, 1.0 H | leave the line | 5 s | ANTI_RUN |
| Slow Ray | 1-2 | 10 t | a blue stalk | slow 4 s | cover | 8 s | ROLL_CATCH |
| Anti-Magic Cone | 2 | 16 t | the big eye opens wide | no spells in its cone for 4 s | get behind it | 14 s | - |
| Eye Slam | 1-2 | 12 t | it drops | slams the ground | move | 9 s | PARTY |
| Levitate Ray | 1-2 | 10 t | a green stalk | lifts a player and drops them | break line of sight | 10 s | - |
| Up-Gaze | 1-2 | 8 t | a stalk turns up | beam at a flyer | stay low | 5 s | ANTI_FLY |

**AI.** It hovers and keeps distance. Escape: stairs or skip gate.
**Drops.** Eye Lens; the overstay timer stops.
**Worst case.** At most 6 alive server-wide.

## 43. The Second Party - Overstay Boss, floors 701-1000

**Series.** Original. **Why here.** The dungeon itself (it copies those who stay too long). *"(your own voice) We could stay here forever."*
**Sources.** Original design: no source.
**Look.** Dark copies of each party member, in their skin but black and see-through, with their held weapon's shape.
**Arena.** Any floor.
**Numbers.** Health 3.0 G, hit 1.2 H.

| Phase | Health | What changes |
|---|---|---|
| 1 | all | one copy per player (health split: 3.0 G total) |

| Move | Phase | Tell | You see | It does | Counter | CD | Tags |
|---|---|---|---|---|---|---|---|
| Your Strike | all | 10 t | the copy mirrors your stance | a copy of the player's basic weapon hit | block | 3 s | - |
| Your Skill | all | 16 t | the copy glows your skill colour | a weaker copy of the player's last used skill (shape only, fixed damage 1.0 H) | dodge it like your own | 12 s | PUNISH |
| Shadow Swap | all | 12 t | two copies flicker | two copies swap targets | watch | 14 s | - |
| Ring Up | all | 14 t | copies gather | they surround the lowest-health player | regroup | 18 s | PARTY |
| Chase | all | 8 t | the copy runs | fast chase | head for the stairs | 6 s | ANTI_RUN |
| Pull Down | all | 10 t | the copy looks up | pulls a flyer down | stay low | 6 s | ANTI_FLY |

**AI.** Each copy hunts its own player; kill yours, then help. Escape: stairs or skip gate.
**Drops.** Echo Shard; the overstay timer stops.
**Worst case.** 1 copy per player, at most 8 per party, at most 6 parties hunted at once = 48 copies.

## The other floor bosses (floors 110-1000)

The first set covers floors 10-100 on both roads. The other 180 boss floors keep today's Decennial bosses until replaced, in groups of 10 per release (one band at a time, deepest last), each group led by one series:

| Group | Floors | Holy | Abyssal |
|---|---|---|---|
| 2 | 110-200 | SAO (the Twin-headed giant, Kirito's echo as a trial), DanMachi heroes (Ais Wallenstein, Ottar) | DanMachi monsters (reuse the arc's Udaeus, Amphisbaena, Asterius entities with NEW dungeon move sets; check `arc/danmachi`) |
| 3 | 210-400 | Magi kings (Djinn-equip echoes: Baal, Agares... their Djinn rooms tie in) | D&D fiends of today's roster, re-sheeted |
| 4 | 410-700 | Tensura heroes as trials (Hinata Sakaguchi, the Saints) | Tensura labyrinth deep floors (Kumara on 90 as in canon, the Eight Legions) |
| 5 | 710-1000 | Original 'gods of the floor' | Today's Qliphoth / D&D genesis bosses (the six Black Clover devils stay: rule 17) |

Every group follows the same sheet format, the same checks and gets its own `boss_tags.json` rows.
