# Grace of the First Dawn: skill plan (proposal, nothing is in the mod)

Same shape as the other SUR kits in `KitRowsSur.java`: 4 Extra, 2 Unique, 2 Ultimate. A healer first: most actives mend, cover or carry allies, and the attacks are soft pushes of light. Id prefix `firstdawn_` (the Dawnbreaker Knight already owns `dawn_`). Every id is the prefix plus the name in small letters, for example `firstdawn_dewdrop_mending`. All 43 names were compared with every Java source file, `en_us.json` and the other new kit plans: no repeat. Numbers are left out on purpose.

The effect ideas are ideas only, except **Lotus of First Light**, which is built (`effects/lotus_of_first_light.py`).

## Extra skills (one active each)

| Name | What it does | Arch | Idea for its own 3D effect |
|---|---|---|---|
| Dewdrop Mending | A drop of light falls on the hurt and closes their wounds. | HEAL | One fat faceted drop hangs over each ally, stretches, falls and splashes into a low crown of eight thick beads. |
| Sepal Shelter | Gold sepals fold round the Grace and take the blows for them. | GUARD | Four curved gold sepals, the ones under their lotus made man-high, close like a bud and spring open when it ends. |
| Ribbon Glide | They let the wind take their ribbons and slide away from danger. | DASH | Two thick folded ribbons draw an S along the path, then roll up from the back end into two small spools that pop. |
| Glass Petal Fan | A fan of crystal petals sweeps the foes in front of them. | CONE | Seven clear petals open like a hand fan from the palms, sweep once, then each breaks into three splinters. |

## Unique skill 1: Garden Before Sunrise

The garden that waits in the dark for morning. One toggle wakes eight passives, seven actives wait on the wheel.

| Passive | What it does | Kind |
|---|---|---|
| Closing Wounds | Their wounds close by themselves before the first light. | REGENERATE |
| Downy Mantle | Layered down turns part of every blow aside. | PLATING |
| Warmth of the Wings | Allies near their wings slowly recover. | AURA_ALLY_REGEN |
| Light as Down | They come down as slowly as a feather. | FEATHER |
| Eyes Before Sunrise | They see in the dark as if morning had come. | NIGHT_SIGHT |
| Trailing Ribbons | The ribbons pull them along: they walk faster. | SWIFTNESS |
| Friend of the Small Sun | Fire knows them and does not burn. | FIREPROOF |
| Warm Updraft | A warm wind lifts every jump. | LEAPING |

| Active | What it does | Arch | Idea for its own 3D effect |
|---|---|---|---|
| Six Slow Feathers | A handful of feathers sinks onto the marked place and bursts into light. | VOLLEY | Six thick cube-built feathers rock from side to side as they fall, stand upright in the ground, then unravel barb by barb. |
| Lily Pad Path | Light pads lie down under the feet of allies, who run faster on them. | BUFF | Notched round pads with thickness and a raised rim flip up out of the ground one after the other and dip when stepped on. |
| Rosy Horizon | A line of rose light runs along the ground and through every foe on it. | LINE | A long low wedge in three stacked bands, rose, gold and white, that grows from one end like the first edge of the sun and crumbles into bricks. |
| Undertow of Roots | Lotus roots under the ground draw foes together. | PULL | Five jointed white roots break the surface in a star, bend, and wind inward to one knot. |
| Morning Bell | A flower bell rings once over a place, and its light strikes all foes under it. | BURST | A six-sided petal bell drops from above, swings twice with a gold clapper, and each ring is a thick square-edged hoop. |
| Quiet Pond | A still pond spreads out, and allies standing in it recover. | HEAL | A sunken many-sided dish with a solid rim, three slow step-shaped ripples, and one closed bud that turns in the middle. |
| The Hour Before Sunrise (domain) | The world holds its breath at the edge of night: foes inside grow slow, allies recover. | CONTROL | A ring of tall closed buds in deep violet, a stepped gold horizon wall behind them; every bud opens at the end, one after the other. |

## Unique skill 2: Hands That Carry the Morning

What they hold is never dropped. One toggle wakes five passives, five actives wait on the wheel.

| Passive | What it does | Kind |
|---|---|---|
| Second Heartbeat | The small sun beats beside their heart and mends them. | REGENERATE |
| Steady Palms | Their hands never shake: they act faster. | QUICKHANDS |
| Gentle Glare | Foes close to the light hit less hard. | AURA_WEAK |
| Gem of Calm | The gem on their brow keeps harm at a distance. | RESISTANCE |
| Nothing Left in Shadow | Foes nearby are shown by the light. | AURA_GLOW |

| Active | What it does | Arch | Idea for its own 3D effect |
|---|---|---|---|
| One Petal Each | Petals leave the lotus one at a time and mend whoever needs it. | HEAL | Five palm-sized petals fly out in turn like little boats, lie down on a shoulder and melt from the tip. |
| Crown of Cut Glass | The petals of their crown leave the ring and rain on one place. | VOLLEY | The seven crown crystals grow, line up in an arc over their head and drive in like stakes; the empty gold ring spins until they come back. |
| Wings Drawn Close | They fold their wings over the allies beside them. | GUARD | Two great wings of layered feather slabs close from both sides, feather row by feather row, and shake off loose down when they open. |
| Slow Sunrise | Light rises round them and pushes the dark back. | NOVA | A ring of eight-sided steps rises from inside to outside like a stair of light, and sinks in the same order. |
| Lantern for the Lost | A small sun follows each ally and makes them stronger. | BUFF | A gold calyx cage with three ribs and a spinning faceted ember that bobs behind the ally's shoulder. |

## Ultimate skill 1: Every Wound Before Sunrise

Nobody they care for is hurt when morning comes. Two passives, three actives.

| Passive | What it does | Kind |
|---|---|---|
| Rooted in Light | Light runs up through them like water through a stem and heals them. | REGENERATE |
| Open Flower | Allies near them recover for as long as they stand. | AURA_ALLY_REGEN |

| Active | What it does | Arch | Its 3D effect |
|---|---|---|---|
| **Lotus of First Light** (signature, built) | A giant lotus opens round them, and the small sun climbs out of it and sends a drop of dawn to every ally. | HEAL | A bud of 21 thick petals opens in three rings. The sun rises with their crown turning round it, arcs of light run to the allies, a small lotus opens at their feet and a gold band climbs round them; then the petals come loose. |
| Season of Falling Petals | Heavy petals of light come down on the foes. | VOLLEY | Broad curved petals turn like falling leaves, land on their edge and fold flat, each with its own shadow tile. |
| Stillness of the Pond | Everything round them stops, as on still water: foes can hardly move. | CONTROL | Square ripples freeze as raised steps, stems grow at the feet of foes and close in a small cage of buds. |

## Ultimate skill 2: No Night Without Morning

The night may be long, it is never the end. Two passives, three actives.

| Passive | What it does | Kind |
|---|---|---|
| Unfading Halo | While the crown shines, blows lose most of their weight. | PLATING |
| Wings of the Whole Sky | One beat of the wings carries them far: they are much faster. | SWIFTNESS |

| Active | What it does | Arch | Idea for its own 3D effect |
|---|---|---|---|
| The Dawn Waits for You | Allies near them can hardly be brought down for a while. | BUFF | A gold gate of two feathered pillars stands behind each ally, a half sun fills its arch, and it splits down the middle when the time is up. |
| Nightfall Undone | The night round them cracks and light comes through on every foe. | NOVA | A dome of dark violet plates closes, gold seams run through it, and the plates are thrown out with their lit side showing. |
| Arms of the Morning | Two arms of light gather the foes in one place. | PULL | Two great sleeves of folded light with open hands reach out in a wide circle and close, the ribbons following late. |

The kit row also asks for a weapon line and favourite gifts: weapon "Dawn Lotus", theme "first light", gifts for example pink petals, lily pad, honey bottle, glow berries.
