# Primordial Dragon (`primordial_dragon`, SUR, warrior): kit proposal

Preview only, nothing is in the mod. Same shape as the SUR kits in `KitRowsSur.java`: 4 Extra (one active each), 2 Unique (one toggle for the passives, 8 + 7 and 5 + 5 with the actives on the wheel), 2 Ultimate (2 + 3 each).
The word in capitals is the `KitSpec.Arch` (for passives the `PKind`). **Look** is the one-line idea for that move's own 3D effect; every one is a solid of its own, none is a recoloured shared shape. No damage, cost or cooldown is proposed here.
All ids start with `primordial_`. Theme: black hide, the first fire, the broken gold moon, the bite.

## 4 Extra
| id | Name | Arch | What it does | Look |
| --- | --- | --- | --- | --- |
| `primordial_hoard_cleave` | Hoard Cleave | CONE | A wide cut with Firstfang that hits everything in front of them. | Three stacked black blades swing at different speeds, each with a gold edge, and gold bars drop out of the cut. |
| `primordial_wingclap` | Wingclap | NOVA | Both wings slam shut and throw close foes back. | Two huge ribbed wings of dark plates close like doors; the clap throws out a crown of short pearl slabs. |
| `primordial_low_flight` | Low Flight | DASH | They shoot forward just above the ground and burn what they brush. | A long arrowhead of black scales opens round the body, sheds them one by one, and leaves two rails of low gold flame. |
| `primordial_shed_hide` | Shed Hide | GUARD | An old layer of hide takes the next blows for them. | Bent scale plates close from the feet up into a standing egg, then split down the front and fall away in halves. |

## Unique 1: `primordial_elder_hide`, Elder Hide
The body that was here before armour had a name. One toggle wakes eight passives, seven actives wait on the wheel.

| Passive id | Name | PKind | What it does |
| --- | --- | --- | --- |
| `primordial_black_scale` | Black Scale | PLATING | Blows lose force on the scales. |
| `primordial_furnace_blood` | Furnace Blood | FIREPROOF | Fire and lava cannot burn them. |
| `primordial_pearl_wings` | Pearl Wings | FEATHER | The wings catch every fall. |
| `primordial_slit_pupils` | Slit Pupils | NIGHT_SIGHT | They see in the dark. |
| `primordial_slow_heart` | Slow Heart | REGENERATE | Wounds close by themselves. |
| `primordial_tail_balance` | Tail Balance | SWIFTNESS | The tail steadies every step, so they move faster. |
| `primordial_hot_breath` | Hot Breath | AURA_BURN | Foes very close to them catch fire. |
| `primordial_scent_of_gold` | Scent of Gold | AURA_GLOW | Foes nearby are outlined; nothing hides from their nose. |

| Active id | Name | Arch | What it does | Look |
| --- | --- | --- | --- | --- |
| `primordial_tail_reaper` | Tail Reaper | BURST | The tail comes down on one spot and cracks the ground. | A tail of nine black blocks with gold spines whips over the head; where it lands, ground plates tip up and fall back. |
| `primordial_crossed_claws` | Crossed Claws | CONE | Both clawed hands rake across and leave six burning cuts. | Six thick curved claws, gold with black knuckles, three from each side, rake past in turn and leave glowing grooves that close behind them. |
| `primordial_coal_spit` | Coal Spit | VOLLEY | Three lumps of fire seek the nearest foes. | Rough black coals with a white heart, their crust turning the other way; each hit cracks one open like a nut. |
| `primordial_jaw_snare` | Jaw Snare | PULL | Jaws of light drag one foe to them. | An upper and a lower row of teeth close round the foe and are reeled in on a chain of vertebrae. |
| `primordial_king_silencer` | King Silencer | CONTROL | A roar that stops foes in their tracks. | Square ripples of thick horn plates roll outwards, each one lower than the last, and freeze upright round every foe. |
| `primordial_hoard_warmth` | Hoard Warmth | HEAL | A resting fire heals them and their friends. | A small nest of gold bars and coins with one ember in it; the bars melt from the top while pearl drops climb. |
| `primordial_nest_of_dusk` | Nest of Dusk | CONTROL | The domain: a dragon's nest closes in, foes inside are slowed and scorched. | Twelve great ribs rise and bend together overhead, black scales fill the gaps, and the gold moon hangs in the opening. |

## Unique 2: `primordial_moonbreaker`, Moonbreaker
They bit the gold moon once, and it still follows them. One toggle wakes five passives, five actives wait on the wheel.

| Passive id | Name | PKind | What it does |
| --- | --- | --- | --- |
| `primordial_moon_debt` | Moon Debt | MIGHT | The moon owes them strength. |
| `primordial_shard_orbit` | Shard Orbit | RESISTANCE | Moon shards turn aside part of every hit. |
| `primordial_quick_talons` | Quick Talons | QUICKHANDS | Claws and sword strike faster. |
| `primordial_moon_leap` | Moon Leap | LEAPING | They jump higher. |
| `primordial_old_fear` | Old Fear | AURA_WEAK | Foes nearby lose their nerve and hit softer. |

| Active id | Name | Arch | What it does | Look |
| --- | --- | --- | --- | --- |
| `primordial_moonfall_bite` | Moonfall Bite | BURST | A bitten piece of the moon falls where they look. | One stepped quarter of gold moon with tooth marks turns slowly as it drops, buries itself and breaks along its rows. |
| `primordial_shard_flock` | Shard Flock | VOLLEY | Moon shards fly out like birds. | Each shard is two gold wedges that beat like wings round a pearl core; they turn in one after the other. |
| `primordial_tidal_grip` | Tidal Grip | PULL | The moon's pull drags foes into one place. | A gold weight sinks into the ground and tilted black slabs slide in towards it from all sides, like a tide going out. |
| `primordial_crescent_guard` | Crescent Guard | GUARD | Two crescents circle them and catch blows. | Two thick stepped crescents turn at different heights and against each other; each block that is hit chips off. |
| `primordial_pearl_fang` | Pearl Fang | LINE | A thrust of Firstfang reaches far past its tip. | A long tooth grows out of the sword in four sleeves, pearl inside gold inside black, and snaps back length by length. |

## 2 Ultimate
**`primordial_first_fire`, The First Fire.** The fire that burned before any other. "The first fire... dies last."

| id | Name | Kind | What it does | Look |
| --- | --- | --- | --- | --- |
| `primordial_undying_spark` | Undying Spark | passive REGENERATE | A spark in the throat keeps healing them. | none |
| `primordial_ash_memory` | Ash Memory | passive MIGHT | All that ever burned lends them strength. | none |
| `primordial_first_fire_breath` | Breath Before Dawn | LINE | **The signature move:** the light of the broken moon goes through the throat and out in one long burning line. | Built: `effects/the_first_fire.py`, `fx_the_first_fire.png`, `fx_the_first_fire.gif`. |
| `primordial_kindle_the_age` | Kindle the Age | BUFF | They light a flame over every friend nearby: stronger and safe from fire. | A square lantern of four horns lands over each friend; a small two-part flame turns inside and the horns open. |
| `primordial_last_ember` | Last Ember | NOVA | All their fire bursts out at once. | The scales on the ground lift like a lid, a stepped dome of fire pushes through, then goes black from the outside in and crumbles. |

**`primordial_before_all_crowns`, Before All Crowns.** For a moment, they are as large as they used to be. "Before kings, before gods, I was."

| id | Name | Kind | What it does | Look |
| --- | --- | --- | --- | --- |
| `primordial_unbent_neck` | Unbent Neck | passive RESISTANCE | They bow to nobody and take less harm. | none |
| `primordial_elder_stride` | Elder Stride | passive SWIFTNESS | Each step covers more ground. | none |
| `primordial_true_shape` | True Shape | BUFF | They take their old shape for a while and grow stronger and tougher. | Version B's bones rise as gold bars, black plates lock on from tail to head, and the body steps out of it. |
| `primordial_dead_crowns` | Rain of Dead Crowns | BURST | The crowns of dead kings rain on the aimed place. | Seven different square crowns, rusted dark gold, fall in turn, bounce once on their points and are crushed flat. |
| `primordial_age_coil` | Coil of Ages | CONTROL | A giant tail coils round the foes and holds them. | A scaled body as thick as a tree runs one full turn round the area and tightens; gold spines rise along its back. |

## Notes for building it
- Domains are CONTROL auras of at most 12 blocks in this framework, like the other SUR kits.
- True Shape is a plain BUFF in the framework. Really swapping version A for version B needs new code and is a decision for the owner.
- The owner decides all numbers; the perk (Strength II, flame) stays as it is.
