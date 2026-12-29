# Status effects per magic: what exists, what fits, what could be added

A table only: nothing in the mod was changed for it. Every number below is a proposal for the owner.

## The spatial damage that stops healing: it is called Severance

Read from the Tensura jar the mod compiles against (class names in brackets).

- **It is not a potion effect.** It is a number stored on the creature, shown as a cut-off part of the health bar. While it is there, healing stops at *maximum health minus the severed amount*. If the creature is above that line, it takes `tensura:severance` damage down to it.
- **Where it lives:** `TensuraStorages.getEffectFrom(entity)` gives an `IEffect` with `getSeveranceAmount`, `increaseSeveranceAmount(float)` and `setSeveranceRemoveTime(int)` (seconds), then `markDirty()`.
- **What causes it in Tensura** (`TensuraDamageHelper.isSeveranceDamage`): damage whose *element* is set to Space, a physical hit under the `severance_blade` effect, a physical hit with the Space elemental transformation, and the severance enchantment. Severed amount = damage x 0.5 (`severanceMultiplier`).
- **How it ends:** by itself after 300 seconds (`severanceRemoveSec`; a new cut restarts the time), or through Tensura's Law Manipulation skill or its admin command. Milk does not help.
- **Who is immune:** everything in the tag `tensura:no_severance` (non-living things, winged cat, Akash) and holders of a mastered Suppressor skill. The `severance_protection` enchantment cuts it to a tenth.
- **It ignores** armour, enchantments, invulnerability and resistance, and it can kill when the amount reaches the maximum health. Any use by a spell needs a cap (proposal: never more than 30% of maximum health from spells).
- **The mod does not cause it today.** Spatial and Compass Magic deal `tensura:space_elemental`, but the damage *type* alone is not enough: the *element* on the hit is never set by our code. To switch it on: set the element Space on the damage source (`tensura$setElement(Element.SPACE)`), or raise the amount directly with our own cap. The second way is safer.

## What else exists

- **Harmful effects** (all `tensura:`): anti_magic, anti_shock, anti_skill, black_burn, burden, chill, confusion, corrosion, curse, disintegrating, drowsiness, energy_blockade, fatal_poison, fear, flashed_blindness, fragility, frost, holy_damage, hypnosis, infection, infinite_imprisonment, insanity, lust_embracement, magic_interference, magicule_poison, mind_control, movement_interference, oppression, paralysis, petrification, rampage, silence, sleep, soul_drain, spatial_blockade, true_blindness, webbed.
- **Damage types that fit magics:** the `_elemental` ones (darkness, earth, fire, gravity, ice, light, lightning, space, water, wind), black_flame, black_lightning, blood_drain, blood_ray, corrosion, curse, dimension_ray, disintegration, fatal_poison, gravity_press, heat_wave, holy_damage, infection, insanity, magicule_poison, mind_crush, petrification, severance, soul_consumed, soul_scatter, sound_blast, steel_thread, tornado, water_blade.
- **The mod's own effects** that can be reused: Severed (cuts off Djinn and spirits), Time Decay (no passive healing), Soul Corruption, Bound in Thread, Shattered Armour, Gravity Crush, Movement Interference, Black Flame, Suffocation, Flattened Air.

## How to read the table

- *Applies today* was collected by a script from the files of each magic, so it names what appears in the code of its pages, not what every single page does. Character pages in shared files may add more.
- *Custom effect idea*: how long, how it is cured, what bosses do. "Bosses: half" means half as long and never a full stop of movement or casting. Repeated hits refresh the time and do not stack unless it says so.
- *Story*: **yes** = the series shows the magic doing this; **partly** = it fits what is shown but the lasting effect is our addition; **idea** = our own. Answers come from general knowledge of the series and the saved wiki files, not from a page-by-page check.
- Recommended first batch, because the story carries them and the Tensura side exists: Spatial (severance), Poison, Curse, Lightning, Ice, Gravity, Sound, Soul, Sealing, Slash.


| Magic | Applies today (damage type; effects found in its files) | Tensura effect or type that fits | Custom effect idea | Story |
|---|---|---|---|---|
| **Flame Magic** | `fire_elemental`; fire | `black_burn` is too strong; vanilla fire, `heat_wave` | Scorched: 6 s, healing halved while burning; cured by water; bosses: half | partly |
| **Explosion Magic** | `fire_elemental`; fire, push | `flashed_blindness` | Shell-shock: 3 s, no sprinting and dulled hearing; ends by itself; bosses immune | idea |
| **Magma Magic** | `fire_elemental`; fire, push | `corrosion` | Melting Armour: 8 s, armour worth 15% less; cured by water; bosses: half | partly |
| **Water Magic** | `water_elemental`; Slowness | `movement_interference` | Drenched: 8 s, slower, fire goes out, lightning hits 10% harder; cured by fire or time; bosses: half | partly |
| **Ice Magic** | `ice_elemental`; Slowness, freezing, push | `chill`, then `frost` | Deep Freeze: three hits within 6 s hold the target 1.5 s; cured by fire; bosses only slowed | yes |
| **Mercury Magic** | generic magic; Slowness | `corrosion`, `magicule_poison` | Quicksilver Weight: 6 s, slower and dodges cost more; ends by itself; bosses: half | partly |
| **Mist Magic** | `water_elemental`; Blindness | `true_blindness`, `confusion` | Lost in Mist: 5 s, no target lock and sight of 6 blocks; ends on leaving the mist; bosses miss 15% | yes |
| **Wind Magic** | `wind_elemental`; none found in its own files | `movement_interference` | Off Balance: 3 s, more knockback taken; ends on landing; bosses immune | partly |
| **Star Magic** | `light_elemental`; Glowing, Blindness, push | `flashed_blindness` | Star Mark: 10 s, the next star spell cannot miss and hits 15% harder; used up by it; bosses: works | idea |
| **Storm Magic** | `lightning_elemental`; push | `paralysis` (short) | Static Storm: 6 s, every third step stings lightly; cured by water spells of an ally; bosses: half | partly |
| **Earth Magic** | `earth_elemental`; Slowness, `silence`, Blindness, Weakness, Glowing, mana drain, push | `burden`, `petrification` for one page at most | Buried Feet: 3 s, no jumping; cured by one hit on the ground block; bosses immune | partly |
| **Plant Magic** | generic magic; Slowness | `drowsiness`, `sleep` | Pollen: 6 s, mana comes back 30% slower; cured by fire damage; bosses: half | yes |
| **Sand Magic** | `earth_elemental`; Blindness, Slowness, push | `true_blindness` | Sand in the Eyes: 4 s, sight of 4 blocks; cured by water; bosses immune | partly |
| **Light Magic** | `light_elemental`; Glowing | `flashed_blindness`, `holy_damage` | Lightpierced: 5 s, invisible targets are shown and shields are 20% weaker; ends by itself; bosses: works | yes |
| **Lightning Magic** | `lightning_elemental`; `paralysis` | `paralysis`, `lightning_elemental` | Numb: 2 s after three hits, attacks 25% slower; ends by itself; bosses: slower only | yes |
| **Sword Magic** | generic magic; none found in its own files | `fragility` | Opened Guard: 5 s, the next blade hit ignores 20% armour; used up by it; bosses: 10% | partly |
| **Dark Magic** | `darkness_elemental`; Slowness, Weakness, Blindness, mana drain | `energy_blockade`, `darkness_elemental` | Devoured Mana: 6 s, spells cost 20% more; cured by leaving the dark; bosses: half | yes |
| **Shadow Magic** | `darkness_elemental`; Slowness, Darkness, Glowing | `movement_interference`, `fear` | Pinned Shadow: 2 s, no dashes or teleports; cured by standing in bright light; bosses: 1 s | yes |
| **Poison Magic** | generic magic; Poison, Wither | `fatal_poison`, `magicule_poison` | Cursed Venom: 12 s, damage over time that eats mana first; cured by milk or a healing spell; bosses: half damage | yes |
| **Spatial Magic** | `space_elemental`; Slowness | **Severance** (see above), `space_elemental`, `spatial_blockade` | Severed Space: up to 30% of maximum health cannot be healed for 60 s; cured by a healer's top page or time; bosses: 10% at most | yes |
| **Mirror Magic** | generic magic; Blindness | `flashed_blindness` | Reflected: 6 s, 10% of the damage the target deals comes back to it; ends by itself; bosses: 5% | partly |
| **Gravity Magic** | `gravity_elemental`; Slowness | `burden`, `oppression`, `gravity_press` | Crushing Weight: 5 s, no jumping, falls twice as fast (own Gravity Crush exists); ends by itself; bosses: slower only | yes |
| **Time Magic** | generic magic; Slowness, Weakness | `movement_interference`; own Time Decay | Stolen Time: 5 s, cooldowns run 50% slower; ends by itself; bosses: 25% | yes |
| **Sealing Magic** | generic magic; Weakness | `silence`, `anti_skill`, `energy_blockade` | Sealed Page: the last spell the target cast is locked 8 s; cured by an ally's seal magic; bosses: 3 s | yes |
| **Reinforcement Magic** | generic magic; pushes back (generic attribute pages) | `fragility` (on hit), `strengthen` (self) | Cracked Bones: 5 s, 10% less melee damage dealt; cured by healing; bosses: half | idea |
| **Beast Magic** | generic magic; Weakness, push | `infection`, `fear` | Prey: 8 s, the target is seen through walls by the caster; ends by itself; bosses: works | partly |
| **Bone Magic** | generic magic; none found in its own files | `corrosion`, own bleeding | Bone Splinters: 6 s, moving hurts a little; cured by standing still 2 s; bosses: half | yes |
| **Blood Magic** | `blood_ray`; Weakness, heals the caster | `blood_drain`, `infection` | Bloodloss: 8 s, 1% of maximum health every 2 s, half of it heals the caster; cured by any healing spell; bosses: a quarter | yes |
| **Creation Magic** | generic magic; none found in its own files | none fits well | none proposed: created things do the damage, not a condition | no |
| **Copy Magic** | generic magic; none found in its own files | none fits well | Echoed: the target's last spell can be copied for 10 s; used up by it; bosses: works on copyable spells only | yes |
| **Illusion Magic** | generic magic; Blindness, Nausea, Slowness, Darkness, Weakness | `hypnosis`, `confusion` | False Sight: 6 s, sees three false casters; cured by taking damage; bosses immune | yes |
| **Dream Magic** | generic magic; Slowness, Weakness, Blindness | `drowsiness`, `sleep` | Drowsy: 5 s, then 2 s of sleep; cured by any hit; bosses: slower only | yes |
| **Anti-Magic** | generic magic; Weakness | `anti_magic`, `anti_skill`, `magic_interference` | Mana Cut: the longest buff of the target goes and mana does not come back for 4 s; ends by itself; bosses: no mana for 2 s | yes |
| **Steel Magic** | generic magic; Weakness | `corrosion`, `fragility` | Pierced Plate: 6 s, 15% less armour (own Shattered Armour exists); ends by itself; bosses: half | partly |
| **Thread Magic** | generic magic; Slowness, own bound | `webbed`, `steel_thread`; own Bound in Thread | keep Bound in Thread; idea: struggling (sneaking) shortens it; bosses: 1 s | yes |
| **Transmutation Magic** | generic magic; Weakness, Slowness | none fits well | Changed Shape: 5 s, melee damage 20% lower; cured by an ally's touch; bosses immune | partly |
| **Ash Magic** | generic magic; Wither, Blindness, Glowing | `true_blindness`, `corrosion` | Choking Ash: 5 s, no sprinting; cured by leaving the cloud or water; bosses: half | partly |
| **Cotton Magic** | generic magic; Slowness, Mining Fatigue, Blindness | `drowsiness` | Wrapped in Wool: 3 s, slow but 20% less damage taken; cured by fire; bosses immune | partly |
| **Recombination Magic** | generic magic; Slowness | `energy_blockade` | Drawn Mana: 6 s, mana flows slowly to the caster; ends beyond 12 blocks; bosses: a quarter | yes |
| **Painting Magic** | generic magic; Slowness, Weakness, fire, freezing | one per colour: `chill`, `drowsiness` | Painted Over: 5 s, takes the element of the colour (fire, ice); cured by water; bosses: half | yes |
| **World Tree Magic** | `earth_elemental`; Slowness, mana drain | `energy_blockade`, `soul_drain` | Rooted: 3 s hold while mana flows to the tree; cured by three hits on the roots; bosses: drain only | yes |
| **Dice Magic** | generic magic; Slowness, `fragility`, `silence`, fire, mana drain | depends on the roll | Bad Luck: 10 s, the target's next spell rolls a random cost of 50 to 150%; used up by it; bosses: 80 to 120% | yes |
| **Slash Magic** | generic magic; `fragility` | own bleeding, `severance` for the top page only | Deep Cut: 6 s, healing 40% weaker; cured by a healing spell; bosses: 20% | partly |
| **Compass Magic** | `space_elemental`; Glowing | `spatial_blockade` | Lost Bearing: 6 s, no teleports or gates; ends by itself; bosses: 3 s | yes |
| **Kotodama Magic** | `darkness_elemental`; `fear`, `silence`, `paralysis`, `burden`, Levitation, Glowing, Weakness | `silence`, `mind_control`, `fear` | Word of Command: one ordered action for 1.5 s (stop, kneel, drop back); cured by being hit; bosses: 0.5 s | yes |
| **Game Magic** | generic magic; Slowness, `silence`, Weakness, Mining Fatigue, Blindness, Glowing | `silence`, `infinite_imprisonment` | Rule Broken: breaking the caster's rule costs 5% of health, for 15 s; ends with the game; bosses: 2% | yes |
| **Demon Beast Magic** | generic magic; Slowness, Poison, Weakness, `fragility`, `fear`, Glowing, Wither | `fear`, `infection` | Marked by the Beast: 8 s, summons hunt this target first; ends by itself; bosses: works | partly |
| **Body Magic** | generic magic; Slowness, Weakness, Mining Fatigue, Nausea, bleeding | `paralysis`, `fragility` | Disjointed: 4 s, hands 25% slower; cured by healing; bosses: half | partly |
| **Eye Magic** | generic magic; `silence`, Blindness, Weakness, Slowness, `fragility`, `paralysis`, Glowing | `paralysis`, `silence`, `oppression` | Under the Eye: 5 s, no invisibility and no dodge; ends when sight is broken; bosses: works, 2 s | yes |
| **Eyeball Magic** | generic magic; Slowness, `paralysis`, `silence`, Glowing, Mining Fatigue, Blindness, Weakness | `presence_sense` (self), `flashed_blindness` | Watched: 20 s, the caster sees where the target is; cured by striking the eye; bosses: works | partly |
| **Curse Magic** | `curse`; Weakness, Slowness, Poison, Wither, Blindness, Nausea, mana drain | `curse`, `infection` | Growing Curse: 30 s, 1% weaker every 3 s; cured by curse-warding magic or a grimoire healer; bosses: 5% at most | yes |
| **Curse-Warding Magic** | generic magic; Slowness, Glowing, `silence`, Weakness, `fragility`, `fear`, Wither | `silence`, `energy_blockade` | Warded: 6 s, cannot apply curses or poison; ends by itself; bosses: half | yes |
| **Demon Fire Magic** | generic magic; `fragility`, Poison, Wither, fire, bleeding, push | `black_burn`, `black_flame` | Hellburn: 5 s, not put out by water; cured by healing magic or Anti-Magic; bosses: half damage | partly |
| **Demon Ice Magic** | `ice_elemental`; `frost`, `fragility`, Slowness, freezing | `frost`, `chill` | Devil's Cold: 6 s, slower and mana returns slower; cured by fire; bosses: half | partly |
| **Demon Light Magic** | generic magic; Blindness, Weakness, Glowing, Slowness, `silence`, Poison, Wither | `flashed_blindness`, `curse` | Unlight: 4 s, healing hurts for a tenth of its worth; ends by itself; bosses immune | idea |
| **Demon Water Magic** | generic magic; Slowness, push, Weakness, Poison | `corrosion` | Black Tide: 6 s, slower and armour wears faster; cured by leaving the water; bosses: half | idea |
| **Barrier Magic** | generic magic; Weakness, `silence`, Slowness, push, `fragility`, Poison, bleeding | `magic_interference`, `spatial_blockade` | Walled In: 4 s, cannot cross the barrier line; ends when it breaks; bosses break it in two hits | yes |
| **Key Magic** | generic magic; `silence`, Slowness, Weakness, fire, freezing, mana drain | `silence`, `spatial_blockade` | Locked: one hotbar slot shut for 5 s; ends by itself; bosses: one skill for 2 s | partly |
| **Chain Magic** | generic magic; Slowness, Poison, `burden`, `silence`, Weakness, mana drain, bleeding | `burden`, `webbed`, `magic_interference` | Chained: 3 s within 5 blocks of the anchor; cured by hitting the chain; bosses: 1 s | yes |
| **Butoh Magic** | generic magic; `silence`, Slowness, Weakness, bleeding, push | `hypnosis`, `confusion` | Pulled into the Dance: 3 s, feet move to the rhythm; cured by a hit; bosses immune | partly |
| **Briar Magic** | generic magic; Slowness, `silence`, Weakness, mana drain, Poison, Blindness, Nausea | own bleeding, `webbed` | Thorns: 6 s, struggling hurts; cured by standing still or fire; bosses: half | yes |
| **Cherry Blossom Magic** | generic magic; Slowness, Blindness, Weakness, bleeding | own bleeding, `flashed_blindness` | Petal Cuts: 5 s of many tiny cuts that break stealth; ends by itself; bosses: half | yes |
| **Fungus Magic** | generic magic; Poison, Slowness, `magicule_poison`, `fragility`, Weakness, Mining Fatigue, Glowing | `infection`, `magicule_poison` | Spores: 10 s, spreads once to a neighbour within 3 blocks; cured by fire or milk; bosses do not spread it | yes |
| **Food Magic** | generic magic; Weakness, Poison, Nausea, Slowness, heals the caster, Hunger, Mining Fatigue | none fits well | Overfull: 5 s, slower, no eating; ends by itself; bosses: half | idea |
| **Crystal Magic** | generic magic; Blindness, Slowness, Weakness, Glowing, bleeding, `silence` | `fragility` | Crystal Shards: 6 s, the next heavy hit breaks them for 10% more; used up by it; bosses: 5% | partly |
| **Corundum Magic** | generic magic; Slowness, Weakness, fire, push, `fragility`, bleeding | `fragility` | Blunted: 6 s, weapon damage 15% lower; ends by itself; bosses: half | partly |
| **Bronze Magic** | generic magic; Slowness, Poison, Weakness, `corrosion`, `fatal_poison`, fire, bleeding | `corrosion` | Verdigris: 8 s, armour wears faster; cured by water; bosses: no item damage | idea |
| **Copper Magic** | generic magic; Poison, `silence`, `corrosion`, `fragility`, `paralysis`, Slowness, Weakness | `paralysis` (short) | Conductor: 8 s, lightning hits 15% harder; used up by three hits; bosses: works | idea |
| **Iron Magic** | generic magic; `burden`, Slowness, Weakness, `fragility`, bleeding, push | `burden` | Iron Weight: 5 s, slower and lower jumps; ends by itself; bosses: half | partly |
| **Black Oil Magic** | generic magic; Weakness, `fragility`, Slowness, fire, bleeding | `movement_interference` | Oiled: 10 s, slippery, and fire burns twice as long; cured by water; bosses: works | partly |
| **Gel Magic** | generic magic; Slowness, `webbed`, Poison, Wither, Weakness, Blindness | `webbed` | Stuck: 3 s, very slow; cured by cold or fire; bosses: 1 s | partly |
| **Glass Magic** | generic magic; `fragility`, Slowness, Glowing, bleeding | own bleeding, `fragility` | Glass in the Wound: 6 s, sprinting hurts; cured by healing; bosses: half | partly |
| **Bubble Magic** | generic magic; Levitation, Slowness, Blindness, Poison, Wither, Weakness, Nausea | own Suffocation | Bubbled: 2 s afloat with no air; cured by one hit; bosses immune | partly |
| **Ice Wedge Magic** | `ice_elemental`; `frost`, Slowness, bleeding, freezing | `frost`, `chill` | Wedged: 2 s nailed to the spot; cured by fire or two hits; bosses: slower only | yes |
| **Legion Magic** | generic magic; `fragility`, Slowness, Weakness | `fear`, `oppression` | Outnumbered: 6 s, 3% less damage dealt per soldier near, 15% at most; ends with the soldiers; bosses: 5% | partly |
| **Air Magic** | `wind_elemental`; `silence`, Slowness, Weakness, push | own Suffocation, `silence` | Thin Air: 4 s, sprinting costs breath; ends on leaving the area; bosses: half | partly |
| **Hair Magic** | generic magic; Slowness II (generic attribute pages) | `webbed` | Entangled: 3 s, slower hands; cured by fire or a blade; bosses: half | partly |
| **Memory Magic** | generic magic; Blindness, Slowness, Weakness | `confusion`, `insanity` | Forgotten: 6 s, spell names are hidden and cooldowns not shown; ends by itself; bosses drop their target once | yes |
| **Mineral Magic** | generic magic; nothing (generic attribute pages) | `corrosion`, `fragility` | Ore Growth: 6 s, slower but harder skin; cured by a hard hit; bosses immune | partly |
| **Modification Magic** | generic magic; Weakness, Slowness, mana drain | `fragility` | Altered: 6 s, one attribute 15% lower; ends by itself; bosses: 5% | partly |
| **Mucus Magic** | generic magic; Slowness, `silence`, Blindness, mana drain | `webbed` | Slimed: 5 s, slippery hands, slower swaps; cured by water; bosses: half | partly |
| **Mud Magic** | generic magic; Slowness, Weakness, push | `burden` | Mired: 4 s, no sprinting or jumping; cured by water; bosses: slower only | partly |
| **Nail Magic** | generic magic; Slowness | own bleeding, `curse` | Nailed: 4 s, dashes cancelled; cured by healing; bosses: half | partly |
| **Permeation Magic** | generic magic; Slowness | `severance` is too much; own bleeding | Passed Through: 5 s, armour counts 25% less; ends by itself; bosses: 10% | partly |
| **Poison Plant Magic** | generic magic; Weakness, Blindness, Nausea, Poison, Wither, Slowness, Hunger | `fatal_poison`, `drowsiness` | Nettle Fever: 10 s, poison and trembling aim; cured by milk; bosses: half damage | yes |
| **Red Ochre Magic** | generic magic; Weakness (generic attribute pages) | `fragility` | Ochre Mark: 8 s, seen through walls; cured by water; bosses: works | idea |
| **Rock Magic** | generic magic; pushes back (generic attribute pages) | `burden` | Stunned: 1 s after a heavy hit, once every 10 s; ends by itself; bosses immune | partly |
| **Sandstone Magic** | generic magic; pushes back (generic attribute pages) | `true_blindness` (short) | Crumbling Ground: 3 s, slower on the hit spot; ends on leaving it; bosses: half | idea |
| **Scale Magic** | generic magic; Weakness | own bleeding | Scraped: 4 s, 10% less armour; ends by itself; bosses: half | idea |
| **Shakudo Magic** | generic magic; Slowness | `fragility` | Dull Gold: 5 s, buffs run out twice as fast; ends by itself; bosses: half | idea |
| **Skin Magic** | generic magic; Weakness (generic attribute pages) | `fragility`, `infection` | Thin Skin: 6 s, takes 8% more; cured by healing; bosses: 4% | partly |
| **Smoke Magic** | `darkness_elemental`; Blindness, Slowness, push | `true_blindness`; own Suffocation | Smoke in the Lungs: 5 s, no sprinting; ends in fresh air; bosses: half | partly |
| **Snow Magic** | `ice_elemental`; Slowness, Blindness, freezing | `chill` | Snowed In: 5 s, slower each second; cured by fire; bosses: half | yes |
| **Song Magic** | generic magic; Slowness, Weakness | `drowsiness`, `confusion`, `sound_blast` | Lullaby: 4 s slower, then 1.5 s of sleep; cured by a hit; bosses: slower only | yes |
| **Soul Corpse Magic** | generic magic; Slowness, Weakness, Wither | `mind_control`, `fear` | Corpse Chill: 8 s, healing halved; cured by light or healing magic; bosses: a quarter | yes |
| **Soul Magic** | generic magic; Weakness, Slowness, Glowing, mana drain | `soul_drain`, `soul_consumed`; own Soul Corruption | keep Soul Corruption (maximum health lower); idea: 60 s, cured by a healer or a respawn; bosses: 5% at most | yes |
| **Sound Magic** | `wind_elemental`; `silence`, Slowness | `silence`, `sound_blast`, `confusion` | Ringing Ears: 3 s of silence for spells that need a call; ends by itself; bosses: 1 s | yes |
| **Spike Magic** | generic magic; none found in its own files | own bleeding | Impaled: 2 s held on the spike; cured by one hit on it; bosses: slower only | partly |
| **Switching Magic** | generic magic; pushes back (generic attribute pages) | `confusion`, `spatial_blockade` | Turned Around: 2 s, view turned once by 180 degrees; ends at once; bosses lose their target once | partly |
| **Tongue Magic** | generic magic; pushes back (generic attribute pages) | `webbed`, `corrosion` | Licked: 5 s, slippery grip; cured by water; bosses immune | idea |
| **Tree Magic** | generic magic; Slowness, push, Poison, mana drain, bleeding | `webbed` | Wooden Limbs: 5 s, slower hands; cured by fire; bosses: half | partly |
| **Stone Magic** | generic magic; Slowness II (generic attribute pages) | `petrification` (short, one page) | Stone Skin Creep: slower for 4 s, then held 1 s; cured by a hit; bosses: slower only | partly |
| **Vine Magic** | generic magic; Weakness, mana drain, bleeding | `webbed`, `energy_blockade` | Strangled: 3 s hold, no speaking spells; cured by fire or three hits; bosses: 1 s | partly |
| **Vortex Magic** | `wind_elemental`; Slowness, push | `movement_interference` | Caught in the Pull: 3 s dragged to the centre; ends when the vortex dies; bosses: weak pull | yes |
| **Wing Magic** | `wind_elemental`; Levitation, push | none fits well | Clipped: 4 s, no flight or gliding; ends by itself; bosses: half | idea |
