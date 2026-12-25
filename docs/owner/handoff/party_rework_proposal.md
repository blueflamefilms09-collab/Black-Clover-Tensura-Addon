# Party hero skills: rework proposal (waits for the owner's yes; nothing is coded yet)

Ids stay as they are, only the **display name** (lang) changes. Skill NAME colours (NUSkill palettes) are not touched. Every ability below is new for that skill or a distinct move, never a re-skin of another one. Each ability is a bounded move (cooldown >= 2 s, at most 16 foes x 6 hits, one foe query per press) through BalanceLaw/SkillDamage; every skill stays testable with `/skilltest` and keeps its master toggle and passives. A Unique contains its Extra's main move; an Ultimate contains its Unique's best moves and adds more, so an evolution never has fewer abilities. New moves sit behind the server setting `partyRework` (default true); false = today's move lists. No balance number of any existing (non-party) skill changes.

**Icons.** Today's are drawn in code and the owner finds them childish. Proposal: each hero gets a detailed hand-built 32 x 32 sprite (lit from the upper left, 3-4 tones per material, one-pixel outline, rim light, a signature glow) in the Sharingan icon's style; the Unique is a new scene (not the Extra's emblem again), the Ultimate a richer one. The old PNGs are kept under `textures/skill/classic/party_v1/<id>.png`. Owner decision: I cannot paint at the Sharingan's level from here; either (a) I hand-build the sprites (better than now, still not an artist), (b) the owner sends art, or (c) the owner authorises an image tool (spends credits).

## Krena, the Sword Saint line
| Id | Old name | New name | Icon idea | Abilities |
|---|---|---|---|---|
| limit_break | Limit Break | **Blade Frenzy** | a single blue-lit blade, motion lines | Frenzy (+25% damage/speed 10 s, then 5 s weak), Riposte (1.5 s stance: the next hit taken is returned x2), Wind Step (6-block dash, 8 damage along the line) |
| sword_saint | Sword Saint | **Heaven-Cleaver** | two crossed blades under a cut crescent | Frenzy, Crescent Wave (12 dmg, 24-block line), Phoenix Dive (dash + fire, 20), Mending Edge (hits heal 10% for 8 s), Guard Break (14 dmg, strips absorption) |
| heavenly_rider_emperor | Heavenly Rider Emperor | **Skyfall Dragon Emperor** | a sword above a coiled sky-dragon | Frenzy (no weakness), Dragon Aura (+40% 20 s), Super Charge (20-block line, 35), Dimension Cut (28, ignores half the armour), Karma Flight (hits harder the more damage was taken), Wyrm Call (a spectral dragon dives: area 30) |

## Dogora, the Axe
| limit | old | new | icon | abilities |
|---|---|---|---|---|
| full_might | Full Might | **Titan's Wrath** | a fist gripping an axe haft | Wrath Hit (next hit x3, costs 20% health, never kills), Ground Cleave (10 dmg line quake), War Roar (foes within 6 slowed 4 s) |
| berserk_axe | Berserk Axe | **Blood-Forged Reaver** | a notched axe, red glow | Wrath Hit, Quake Break (14, lifts foes), Reaver's Frenzy (5 x 6 hits), Chain Hook (pulls one foe in), Bleeding Edge (a hit leaves a 4 s bleed) |
| annihilation_emperor | Annihilation Emperor | **Cataclysm Emperor** | a molten double-axe over a crater | Exploding Flame Strike (50, ignites), Formation Breaker (removes shields), Asura Double Hit (2 x 22), Molten Hide (fire shield, fire heals him), Wrath Hit |

## Cecile, the Mage
| id | old | new | icon | abilities |
|---|---|---|---|---|
| small_meteor | Small Meteor | **Falling Star** | a comet over a rune | Star Drop (24, area 5), Star Spark (fast 8 bolt), Star Veil (3 s slow fall + dodge) |
| great_mage | Great Mage | **Archmage of the Four Rings** | four coloured rings around a staff | Star Drop, Arcane Chain (bolt jumps to 3 foes), Mana Ring (absorbs 20 damage, 8 s), Gravity Well (pulls foes, 4 s), Prism Bolt (changes element each cast: fire / ice / shock / light) |
| magic_emperor | Magic Emperor | **Astral Sovereign** | a crowned star, halo of runes | Great Meteor (60, 3 s warning), Abyss (pulls and grinds), Store Magic (next spell x3), Sharpened Mind (+30%), Arcane Chain, Mana Ring |

## Keel, the Saint
| id | old | new | icon | abilities |
|---|---|---|---|---|
| drops_of_god | Drops of God | **Tears of the Saint** | a golden tear | Tear (full heal for one ally, 5 min), Dawn Touch (25% heal), Purify (cleanse one ally) |
| saint | Saint | **Sanctuary Warden** | a shield with a light cross | Tear, Sanctuary (holy wall: 30 absorption, 10 s), Radiant Smite (18 vs undead), Blessing (team regeneration 15 s), Dawn Touch |
| holy_emperor | Holy Emperor | **Seraph of the Garden** | a winged tear above a garden | Divine Herb Garden (12-block field, regeneration), Cure-All (cleanse + heal team), Last Prayer (an ally who fell in the last 60 s returns at half health, 10 min), Sanctuary, Radiant Smite |

## Sophie, the Spirit Caller
| id | old | new | icon | abilities |
|---|---|---|---|---|
| great_spirit_manifestation | Great Spirit Manifestation | **Spirit Awakening** | a glowing spirit orb | Spirit Burst (14 area), Wisp (healing orb, 20% to the nearest ally), Gale Lift (lifts foes) |
| spirit_caller | Spirit Caller | **Elemental Conductor** | four small spirits in a ring | Flame Spirit (burn area), Tide Spirit (team heal), Wind Spirit (team speed 15 s), Earth Spirit (shield 20), Spirit Burst |
| spirit_master | Spirit Master | **Spirit Sovereign** | a crowned spirit between four elements | Four Great Spirits (area 20: lift, burn, slow), Blessing of the Spirit God (team +30%), Spring of Life (team full heal), Prayer Dance (team regeneration + resistance), Wisp |

## Formar, the Archer
| id | old | new | icon | abilities |
|---|---|---|---|---|
| arrow_of_light | Arrow of Light | **Lightfall Arrow** | a bow, a comet-arrow | Piercing Light (18, passes 5 foes), Far Sight (marks foes within 40, 8 s), Lightstep (backflip 6 blocks) |
| eagle_bow | Eagle Bow | **Hawk-Eyed Marksman** | an eagle over a drawn bow | Piercing Light, Fire Dragon Shot (16, ignites), Hard Shot (14, ignores armour), Falcon Mark (3 foes take +15% from you, 10 s), Evasive Roll |
| bow_emperor | Bow Emperor | **Celestial Archer-King** | a crowned star-bow | Gale Barrage (30 arrows x 3 hits), Clear Mirror (+25% accuracy buff), Falling Star Arrow (55), Skyline (arrows while gliding, slow fall), Piercing Light |

## Merle, the Golem Pilot
| id | old | new | icon | abilities |
|---|---|---|---|---|
| combine | Combine | **Stone Embrace** | a rock arm with a blue core | Golem Arm (pull + punch 6), Rock Shell (absorb 15), Rubble Throw (10 line) |
| golem_pilot | Golem Pilot | **Colossus Engineer** | a small pilot in a big stone fist | Golem Arm, Rocket Arm (14 line), Vibration Fist (12 area, lifts), Shell Shield (25 absorption), Repair Kit (heals the player 20%) |
| magic_rock_emperor | Magic Rock Emperor | **Mountain-King's Dominion** | a mountain-fist with a crown | Descent of the Dungeon Master (30 s: resistance + speed), Super Combine (60 absorption), Eye Beams (3 x 6), Rail Cannon (65, 40-block line), Stone Embrace |

## Luke, the Curse Spirit User
| id | old | new | icon | abilities |
|---|---|---|---|---|
| hell_of_hunger | Hell of Hunger | **Famine Curse** | a gaunt skull, swirl | Hunger Aura (foes within 8 weakened and slowed 10 s), Ravenous Bite (a hit heals 15% of the damage), Fading Light (blinds 5 s) |
| curse_spirit_user | Curse Spirit User | **Hexbinder** | a skull pierced by a seal | Hunger Aura, Acid Spit (8 + poison), Poison Cloud (5/s area), Hex Mark (three marks on a foe burst for 15), Spirit Ward (absorb 15) |
| onmyoji | Onmyoji | **Grand Seer of Yin and Yang** | a yin-yang with a talisman | Yin and Yang (foes -20%, allies +20%, 20 s), Wall of the Spirit God (40 absorption), Poison Swamp Wave (8), Killing Seal (repeats 30% of the damage after 5 s, never ends a boss), Hex Mark |

## Rosalina, the Songstress
| id | old | new | icon | abilities |
|---|---|---|---|---|
| mermaid_songstress | Mermaid Songstress | **Siren's Hush** | a note over a wave | Hush (stops foes 2 s, bosses 0.5 s), Lullaby (foes in 10 blocks slowed 6 s), Tide Chant (team +10% speed) |
| song_princess | Song Princess | **Tidesong Maiden** | a crowned note, pearls | Aria of Courage (team +10% attack), Hymn of the Tides (team regeneration), Marching Song (team speed), Dirge (foes -15% damage 10 s); one song at a time |
| song_emperor | Song Emperor | **Abyssal Choir Sovereign** | a winged note in a halo | High Song (+40% attack and magic 15 s), Dance in the Sky (30% dodge), Requiem (8/s to undead and spirits), Siren Chorus (Hush on a wide area), Hymn of the Tides |

## Igunomas, the Fish World King (Unique only)
| id | old | new | icon | abilities |
|---|---|---|---|---|
| overlords_fierce_slash | Overlord's Fierce Slash | **Sea-Lord's Slash** | a crescent of water | Fierce Slash (20 arc), Tide Step (water dash), Three-Step Thrust (3 x 7) |
| fish_world_king | Fish World King | **Leviathan Lord** | a trident with a fin crown | Fierce Slash, Whirlpool (pulls and slows, 6 blocks), Water Dragon Break (18 line), Riptide (dash 12 blocks), Leg Sweep; +30% in water |

## Shia, Beast God Fist (Ultimate only)
| id | old | new | icon | abilities |
|---|---|---|---|---|
| beast_god_fist | Beast God Fist | **Primal Beast-God Fist** | a clawed paw with a wild aura | Wind Claws (5 x 8), Panther (30 dash), Tiger (25, ignores armour), Bear (weakens), Wind God (24, lifts), Endless Exploding Fists (6 x 12), Beast God Form (30 s: +50% attack, half cooldowns) |

## Order of work after the owner says yes
1. Names (lang only) and the setting `partyRework`. 2. Moves: extend `tools/party/gen_party.py` with the new move kinds (parry stance, bleed, chain, gravity pull, mark, revive window, whirlpool) as bounded `PartyHeroSkill` ops, with `PartyTableTest` bounds. 3. Icons, old ones kept in `classic/party_v1/`. 4. Admin: `/skilltest` already covers every skill; a `/multiverse party ready` command refills their cooldowns. 5. Full CI build green before any report.

## Questions for the owner
Names OK? Icon route (a, b or c)? Last Prayer (revive) is new for Keel: keep it?
