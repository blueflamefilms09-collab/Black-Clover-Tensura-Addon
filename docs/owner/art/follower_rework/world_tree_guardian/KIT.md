# World-Tree Guardian (`world_tree_guardian`, SUR, tank): skill plan

**A plan, nothing is in the mod.** Same shape as the other SUR kits in `KitRowsSur.java`: 4 Extra, 2 Unique (8 passives + 7 attacks, 5 passives + 5 attacks), 2 Ultimate (2 passives + 3 attacks each). No damage, cost, cooldown or reach is given: the owner decides the balance later.
Ids start with `wtree_`. No id or name below is in `KitRows*.java` or `en_us.json` today (searched).

Theme: roots hold, year rings protect, the river heals. Colour of the kit: ring gold `#F0C75C`. Gear line for the row: `"year-ring shield, a slice of the World-Tree"`, element word `"nature"`.

## Extra (4)

| Id | Name | Sentence | Arch | Its own 3D effect |
|---|---|---|---|---|
| `wtree_elderroot_fist` | Elderroot Fist | The open root hand shoots forward on a long arm and shoves everyone in front of it. | CONE | Five jointed root fingers stretch out as separate bars, close on the spot, then snap back one finger after the other |
| `wtree_rootbound_hold` | Rootbound Hold | Roots climb the legs of the foes at one spot and hold them still. | CONTROL | A cage for each foe: four bent roots that lean in and knot at the hip, with one moss clump on the knot |
| `wtree_moss_mantle` | Moss Mantle | A thick coat of moss and bark takes the next blows and pushes close foes away. | GUARD | Six bark shingles slide up over the body like roof tiles, green side out; each lost shingle drops off by itself |
| `wtree_saplings_gift` | Sapling's Gift | A sapling pops up between friends and its fruit closes their wounds. | HEAL | A knee-high tree grows in three steps, three lit fruits swell, fall and roll to the friends |

## Unique 1: Thousandfold Rings (`wtree_thousandfold_rings`)
"Every year they stood is a ring, and every ring is a wall." One toggle wakes eight passives, seven attacks wait on the wheel.

| Passive id | Name | Sentence | Kind |
|---|---|---|---|
| `wtree_heartwood_plate` | Heartwood Plate | Old heartwood turns blows aside. | PLATING |
| `wtree_deep_roots` | Deep Roots | Roots hold them where they stand, so every hit lands softer. | RESISTANCE |
| `wtree_slow_sap` | Slow Sap | Sap closes their cracks, slowly and always. | REGENERATE |
| `wtree_forest_on_the_shoulder` | Forest on the Shoulder | Friends who stay close to the little forest recover. | AURA_ALLY_REGEN |
| `wtree_bramble_ground` | Bramble Ground | Brambles catch the feet of foes who come near. | AURA_SLOW |
| `wtree_ringed_strength` | Ringed Strength | A thousand years of growth stand behind every strike. | MIGHT |
| `wtree_drinks_the_rain` | Drinks the Rain | They breathe under water as a root does. | GILLS |
| `wtree_wet_bark` | Wet Bark | The waterfalls keep the bark too wet to burn. | FIREPROOF |

| Attack id | Name | Sentence | Arch | Its own 3D effect |
|---|---|---|---|---|
| `wtree_year_ring_wall` | Year-Ring Wall | A tall slice of the World-Tree stands up in front of them and takes the blows. | GUARD | Rings arrive one inside the other, from the bark in to the heart, each turning a little before it locks; a hit makes the outer ring jump off |
| `wtree_river_cleave` | River Cleave | The river leaves the shield and cuts a straight line through the foes. | LINE | A crystal wave with a sharp crest runs forward block by block and leaves standing splinters that tip over |
| `wtree_skipping_slice` | Skipping Slice | They skim thin slices of wood over the ground and hit several foes. | VOLLEY | Small spinning ring discs that hop like stones on water, with a ring of bark chips at every hop |
| `wtree_felling_blow` | Felling Blow | They bring the shield down like a falling trunk and knock back everyone around. | NOVA | A log section drops round them, splits along the grain into eight wedges and the wedges fall outward |
| `wtree_root_drag` | Root Drag | Roots grab the foes at one spot and pull them together. | PULL | Six roots rise in a wide circle, arch over and are reeled into one hole, the soil heaped up behind them |
| `wtree_canopy_rest` | Canopy Rest | Under their branches friends become harder to hurt. | BUFF | Their own boughs grow out into a low roof of leaf clumps with four hanging leaf chains that swing |
| `wtree_grove_without_axes` | Grove Without Axes | The domain: a ring of old trunks closes round the field, foes inside are slowed and worn down. | CONTROL | Eight different trunks of uneven height rise at the edge, roots link each to the next, each trunk opens one lit knothole in turn |

## Unique 2: Keeper of the Canopy (`wtree_keeper_of_the_canopy`)
"The crown sees far and drops what it no longer needs." One toggle wakes five passives, five attacks wait on the wheel.

| Passive id | Name | Sentence | Kind |
|---|---|---|---|
| `wtree_leaf_sense` | Leaf Sense | The leaves feel every step, so near foes show through walls. | AURA_GLOW |
| `wtree_walking_grove` | Walking Grove | Their root feet stride faster than anyone expects. | SWIFTNESS |
| `wtree_sunlit_crown` | Sunlit Crown | Light in the crown makes their hands quick. | QUICKHANDS |
| `wtree_owl_hours` | Owl Hours | The owls in the boughs lend them their eyes at night. | NIGHT_SIGHT |
| `wtree_pollen_haze` | Pollen Haze | Heavy pollen tires foes who stand close. | AURA_WEAK |

| Attack id | Name | Sentence | Arch | Its own 3D effect |
|---|---|---|---|---|
| `wtree_antler_charge` | Antler Charge | Head down, they run through the ranks with the crown of boughs in front. | DASH | A second, bigger crown of branches grows ahead of them, ploughs a furrow of soil blocks and shatters twig by twig at the end |
| `wtree_falling_bough` | Falling Bough | A heavy branch breaks off above the spot they look at and crashes down. | BURST | One long forked bough with its leaves, first a creak and a tilt, then the fall; it breaks in three where it lands |
| `wtree_thornwood_volley` | Thornwood Volley | Long thorns leave the shield's bark and seek several foes. | VOLLEY | The shield's rim opens like a cone; four-sided thorns with a gold tip fly in slow curves and stay stuck for a moment |
| `wtree_shoulder_falls` | Shoulder Falls | The waterfalls on their shoulder swell and wash the wounds of friends near them. | HEAL | Water in three stone-like steps pours off the shoulder and splits into one small stream for each friend |
| `wtree_grudge_seed` | Grudge Seed | They plant a seed at a spot; whoever stands on it grows weak and slow. | CONTROL | A fist-sized seed drills itself in, a pitcher plant of five thick petals opens, bites shut and wilts |

## Ultimate 1: Oath of the World-Tree (`wtree_oath_of_the_world_tree`)
"Roots run deep. So does the oath." Two passives, three attacks.

| Passive id | Name | Sentence | Kind |
|---|---|---|---|
| `wtree_oath_of_roots` | Oath of Roots | While the oath holds, little can hurt them. | RESISTANCE |
| `wtree_everstanding` | Everstanding | What is cut today has grown back tomorrow. | REGENERATE |

| Attack id | Name | Sentence | Arch | Its own 3D effect |
|---|---|---|---|---|
| `wtree_the_tree_still_stands` | **The Tree Still Stands** (signature) | The ground becomes a slice of the World-Tree and the tree grows over every friend inside, who can hardly be hurt. | BUFF | **Built:** `effects/the_tree_still_stands.py`, `fx_the_tree_still_stands.png` and `.gif` |
| `wtree_taproot_eruption` | Taproot Eruption | One giant root drives up from below and throws everyone around them into the air. | NOVA | A single thick root corkscrews up behind them, sheds rings of soil, and side roots burst from it like spokes |
| `wtree_crownfall` | Crownfall | The whole crown of a giant tree falls on a wide area. | BURST | A dome of leaf clumps and boughs, seen first as falling leaves, then it lands, flattens and rolls off as single clumps |

## Ultimate 2: The River Through All Years (`wtree_the_river_through_all_years`)
"The rings count the years. The river remembers them." Two passives, three attacks.

| Passive id | Name | Sentence | Kind |
|---|---|---|---|
| `wtree_nine_springs` | Nine Springs | Nine springs feed everyone who stands near them. | AURA_ALLY_REGEN |
| `wtree_water_remembers` | Water Remembers | The water carries them down softly from any height. | FEATHER |

| Attack id | Name | Sentence | Arch | Its own 3D effect |
|---|---|---|---|---|
| `wtree_flood_of_ages` | Flood of Ages | The river breaks out in a wide wave and sweeps the field before them. | LINE | A stepped wall of crystal water with whole tree trunks tumbling in it, each at its own speed |
| `wtree_first_rain` | First Rain | The first rain of the world falls again and heals everyone under it. | HEAL | Long crystal drops fall on their own beats; each one that lands grows a short sprout with two leaves |
| `wtree_ring_of_winter` | Ring of Winter | They wake the narrow ring of the hardest winter: foes around them freeze to the spot. | CONTROL | One pale ring runs outward and stops; bare icy twigs grow inward from it and crack off when it ends |

## Notes for the port
- The framework has no "stand in front of a friend" passive. Forest on the Shoulder and Bramble Ground carry that idea with the nearest kinds.
- Perk today: Resistance and "wraps you in a root-and-leaf ward". It fits and stays.
- Effects other than the signature are ideas, not built and not counted in quads.
