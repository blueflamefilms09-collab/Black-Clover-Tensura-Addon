# 05 - Monsters: rosters, squads, elites

**Build on what exists.** The Mob Foundry already has 400 designs in 10 types (brute, skirmisher, archer, caster, assassin, tank, support, summoner, flier, charger) and 5 tiers of 200 floors. Squads already have tanks, damage, flankers, healers, a captain and morale (`labyrinth/squad`). Monster minds already improve at floors 6, 16, 40, 100, 250 and 500. **This file adds no new monster engine.** It decides **which** Foundry designs appear where, how they are grouped, and which elite traits they get from floor 1.

## 1. Rosters per band

Each band picks Foundry designs whose look fits its theme (Holy / Abyssal). The rosters below are by role, and the code session picks the Foundry ids that match each look (the Foundry has 80 designs per tier, so there is room).

| Band | Holy roster (heroes' road: trials, constructs, beasts) | Abyssal roster (monsters' road) |
|---|---|---|
| Training 1-10 | Kobold guards (brute), kobold slingers (archer), stone dogs (charger) | Goblins (skirmisher), goblin archers, goblin shamans (caster), wolves (charger) |
| Low 11-50 | Guild-ruin golems (tank), wind sprites (flier), rogue mages (caster), lizardmen (skirmisher) | Army wasps (flier), giant ants (brute), spiders (assassin), orc grunts (tank) |
| Mid 51-100 | Abyss hammerbeaks (flier), corpse-weepers (assassin), cliff crawlers (charger), White-Whistle echoes (support) | Death knights (tank), skeleton mages (caster), vampire brides (assassin), ghouls (brute) |
| Deep 101-200 | Sky knights (tank), griffons (flier), cloud mages (caster) | Fire imps (skirmisher), forge golems (tank), hellhounds (charger) |
| Abyss 201-400 | Crystal golems (tank), prism archers, light wisps (support) | Drowned priests (caster), deep ones (brute), sea serpents (charger) |
| Legend 401-700 | Angel soldiers (tank), seraph casters, holy beasts | Devils (all roles), demon generals (captain) |
| Genesis 701-1000 | Light constructs, star beasts, "echo heroes" (copies of past bosses' minions) | Qliphoth spawn, void horrors, star-eaters |

## 2. Squads that work together

The squad code already has roles. Each band has **squad templates** (examples below). A guaranteed room picks one template, and the band's roster fills the roles.

| Template | Roles | How it plays | Counter |
|---|---|---|---|
| Shield line | 2 tanks in front, 2 archers behind, 1 captain | The tanks hold a line and the archers shoot over it | Flank the line, or break a tank's poise |
| Hunting pack | 4 chargers + 1 captain (howls to rally) | They circle, then all charge at once on the captain's howl | Kill the captain first |
| Caster cell | 1 tank, 2 casters, 1 healer | The casters chain spells and the healer keeps the tank up | Rush the healer |
| Ambush | 3 assassins hidden + 1 bait | The bait runs, and the assassins drop on whoever chases it | Do not chase alone |
| Swarm | 8 small fliers or skirmishers + 1 summoner | Waves; the summoner refills them | Area damage, then the summoner |
| Siege | 1 brute with a battering charge + 3 support | The support buff the brute | Kill the support, then dodge the brute |

**Band sizes:** training 3-4 per squad, up to 6-8 in Legend and Genesis (see `floors.json`). In the training band no squad has more than 1 ranged member. That is gentle for new players.

## 3. Elites from floor 1

An elite = a Foundry monster with **poise, super armour, the desperate phase under 30 % health** (the existing elite kit) plus **affix traits**. Today elites start at floor 401. The new rule:

| Floors | Elites per floor | Traits each | Trait pool |
|---|---|---|---|
| 1-10 | 1 | 1 | Gentle only |
| 11-100 | 2 | 1 | Gentle + medium (anti-flight traits from 51) |
| 101-400 | 3 | 2 | All but the rare ones |
| 401-1000 | 4 | 3 | All |

The traits are the 25 affixes of the research doc (`dungeon_difficulty_research.md`, section 5). Gentle ones: Shielding, Bursting, Bolstering, Sanguine, Commander, Summoner, Frost trail. Medium: Twin-linked, Spiteful, Unmoving fury, Element-wary, Stalwart, Mana leech, Blinker, Volcanic, Splitter, Darkbringer. Against-a-style: Grappler (vs flight), Anti-blink field, Spreader, Summon-hunter. Hard: Silencer, Healer-bond, Frenzy. Rare: Nemesis.

**Every trait is warned:** a coloured name, an icon over the head, and a sound when it triggers. Every trait has a counter. Left out on purpose: reflect damage, "cannot heal", and anything without a warning.

**Elite health and damage:** x2.5 health and x1.3 damage of the base Foundry monster, then the floor curve (`02`). Elites drop a guaranteed graded item and count for the "Marked hunt" stairs goal.

## 4. Traps

| Trap | From floor | Warning | Hit |
|---|---|---|---|
| Pressure spikes | 1 | a slightly raised plate | the trap hit (`02`), 6-22 % of max health |
| Arrow wall | 1 | small holes in a wall, a click | the trap hit, in a line |
| Fire jets | 11 | soot marks | burning 3 s |
| Falling ceiling | 51 | cracks and dust | the trap hit plus a 1 s stun |
| Mana drain rune | 51 | a faint purple rune | drains 10 % magicules |
| Gravity well | 101 | a dark swirl on the floor | pulls in, slows |
| Collapse floor | 201 | a sound when you step on it | a drop to the room below (never into the void, cushioned) |

Traps never kill from full health (the hit cap still applies). Each trap fires at most once per 3 s per player, as in the pocket tombs.

## 5. Worst case (20 parties)
Squads only wake when a player enters their room: 20 parties x up to 2 awake rooms x 8 = 320 monsters, plus wanderers (max 4 per party = 80). Elites are part of those numbers, not extra. Traps are block states with a per-player cooldown; they are checked only when a player steps on one (a block event, not a scan). Packets: monster moves and trait warnings go through the existing perf budgets.
