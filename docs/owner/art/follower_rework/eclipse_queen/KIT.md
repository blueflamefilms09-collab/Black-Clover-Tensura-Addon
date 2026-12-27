# Eclipse Queen: skill plan (PREVIEW, nothing of this is in the mod)

Same shape as the other SUR kits in `skill/kit/KitRowsSur.java` (compared with the Sovereign of Hollow Stars): 4 Extra, 2 Unique, 2 Ultimate, together 22 actives and 17 passives. Ids start with `totality_`. The names and ids below were searched in the Java sources, `en_us.json` and the other finished KIT.md files, with no hit. No damage, cost or cooldown numbers here on purpose.

Theme: a royal eclipse. Moon phases, a burning corona and heavy gold, no violet and no black hole. Only Path of Totality has a finished effect; every other effect line is an idea.

The perk stays as it is on the card (night vision, the light round you dims), and so do the lines "When the sun hides, I reign." and "Light... returns."

## 1. Extra: Falling Phase

`totality_falling_phase` - A small moon drops where they aim and bursts.

| Active | Archetype | What it does | Its own 3D effect |
|---|---|---|---|
| Falling Phase | BURST | A small moon drops where they aim and bursts on the foes there. | A blocky quarter moon falls turning, cracks along its dark side and throws pale and black chips outward. |

## 2. Extra: Shadow Dial

`totality_shadow_dial` - The shadow of a sundial sweeps the ground and pins the feet it crosses.

| Active | Archetype | What it does | Its own 3D effect |
|---|---|---|---|
| Shadow Dial | CONTROL | The shadow of a sundial sweeps a circle and holds the foes it crosses. | A gold gnomon rises out of the ground and a thick black shadow wedge sweeps round it like a clock hand. |

## 3. Extra: Sliver Shield

`totality_sliver_shield` - A thin gold moon curves round them and takes the blows.

| Active | Archetype | What it does | Its own 3D effect |
|---|---|---|---|
| Sliver Shield | GUARD | A thin gold moon curves round them: absorption hearts, and close foes are pushed off. | Five bent gold segments close into a sickle on the side the blow comes from and chip off one by one. |

## 4. Extra: Between Two Lights

`totality_between_two_lights` - They step out of the light and back in somewhere else.

| Active | Archetype | What it does | Its own 3D effect |
|---|---|---|---|
| Between Two Lights | DASH | A blink ahead that slows the foes at the exit. | A black disc slides over them like a lid, shrinks to a gold thread and opens again at the exit. |

## 5. Unique: Court of the Black Sun

`totality_court_of_the_black_sun` - Their court gathers under the black sun: eight passives with one toggle, seven spells on the wheel.

| Passive | Kind | What it does |
|---|---|---|
| Umbral Poise | PLATING | The shadow takes the edge off every blow: Damage Resistance. |
| Eyes Without Noon | NIGHT_SIGHT | They see without the sun: night vision. |
| Dimmed Daylight | AURA_BLIND | The light round them dims and close foes lose sight of them. |
| Patient Orbit | SWIFTNESS | They move as smoothly as a moon: Speed. |
| Moon-Pulled Step | LEAPING | The moon pulls at their steps: higher jumps. |
| Cold Corona | FIREPROOF | The corona round them burns cold: fire cannot hurt them. |
| Halo Reading | AURA_GLOW | The rays of the crown point at foes close by. |
| Royal Tempo | QUICKHANDS | Spells follow each other in court time: Haste. |

| Wheel attack | Archetype | What it does | Its own 3D effect |
|---|---|---|---|
| Corona Lash | CONE | A fan of fire tongues licks out from the sceptre. | Seven bent corona tongues, white at the root and orange at the tip, uncurl in a fan and snap back. |
| Black Noon | NOVA | The sun goes black over them and a ring of dark rolls outward. | A stepped black dome swells from the feet with a burning rim running along the ground at its edge. |
| Shard Rosary | VOLLEY | The hanging crystals fly out and find several foes. | Clear crystals on a gold cord swing round once, slip off the cord and each leaves a short bright split of cyan and rose. |
| Tide Tug | PULL | An ebb tide drags the foes where they aim together. | Three low black wave crests, blocky and glassy, roll inward and meet under a small full moon. |
| Bracelet of Dusk | CONTROL | A heavy gold bracelet closes round the foes and holds them. | A bracelet of eight gold blocks drops from above, tightens and locks with a black stone. |
| Sunspot Bloom | BURST | Dark spots open on the ground and burst into flame. | Black blocky blisters swell in a cluster, split across and let stubby flames out of the cracks. |
| Noon Without Sun | CONTROL | The domain: noon turns to dusk, foes inside are slowed and struck by the falling light. | Eleven tall gold rays stand up as a round court, a black sun sinks between them as its roof and dusk hangs from ray to ray. |

## 6. Unique: Keeper of the Phases

`totality_keeper_of_the_phases` - They keep the five faces of the moon and lend them out: five passives with one toggle, five spells on the wheel.

| Passive | Kind | What it does |
|---|---|---|
| New Moon Hush | AURA_WEAK | Foes close by grow weak in the hush. |
| Half-Light Balance | RESISTANCE | Half light and half dark: Resistance. |
| Gibbous Patience | FEATHER | They come down slowly, like a setting moon: slow falling. |
| Full Crownlight | MIGHT | The crown shines fully: Strength. |
| Tidal Breath | GILLS | The tides are theirs: water breathing. |

| Wheel attack | Archetype | What it does | Its own 3D effect |
|---|---|---|---|
| Halfway Mirror | GUARD | Half a moon stands before them and shoves close foes away. | A standing half disc of pale blocks with a black mirror side turns its dark face to the blow and rings. |
| Moonrise Steps | BUFF | Allies close by get Speed and lighter feet. | Small pale stairs of crescent slabs rise under each ally's feet and sink again behind them. |
| Pale Tide Mending | HEAL | Pale light rises and closes the wounds of everyone near. | A shallow bowl of pale blocks fills from the ground up, then tips drops of light over each ally. |
| Gilded Orrery | VOLLEY | A small model of the sky turns and flings its moons at foes. | Two crossed gold hoops with four little moons spin up in the left hand, and the moons leave one after another. |
| The Moon Comes Down | BURST | The small moon from their hand grows and comes down on the spot they aim at. | The hand moon swells into a cratered block moon, sinks slowly, flattens the ground ring and breaks into slabs. |

## 7. Ultimate: Hidden Sun Reign

`totality_hidden_sun_reign` - The sun hides and they reign. The black sun behind them wakes in full size.

| Passive | Kind | What it does |
|---|---|---|
| Eleven-Ray Crown | REGENERATE | Eleven rays feed them: strong Regeneration. |
| Reigning Dark | AURA_WITHER | Foes close by fade in their dark. |

| Wheel attack | Archetype | What it does | Its own 3D effect |
|---|---|---|---|
| Path of Totality | LINE | Five moons line up and the last light of the sun shoots through all of them down a long lane. | MADE as the preview: a black sun rises, its crown of five phase moons flies into one line, and a white beam with two ropes of fire goes through them and breaks each in two. |
| Crownlight Sentence | NOVA | The eleven rays of the crown strike the ground round them, one after another. | Eleven huge gold blades fall like clock strokes in a circle, and the last one splits the ring with white light. |
| Coronal Throne | GUARD | A throne of the burning corona rises round them and shelters them. | A high black seat with uneven fire tongues as its back grows behind them, and gold steps fold out below. |

## 8. Ultimate: The Light Returns

`totality_the_light_returns` - The dark ends with a single bead of light, and the day is given back to their friends.

| Passive | Kind | What it does |
|---|---|---|
| First Bead | MIGHT | The first bead of light lends them its strength: Strength. |
| Shared Daybreak | AURA_ALLY_REGEN | Allies close by heal in the returning light. |

| Wheel attack | Archetype | What it does | Its own 3D effect |
|---|---|---|---|
| Diamond Ring | BURST | A ring with one blinding stone closes over the spot they aim at and bursts. | A thin gold ring lies down on the ground, a clear cut stone rises at one point and flashes in long square spikes. |
| Day Given Back | HEAL | The dark opens and daylight heals everyone round them. | A black dome cracks from the top, its plates fold outward like petals and warm light blocks climb out. |
| Two Skies Collide | PULL | Day and night slam together and drag every foe between them. | Two giant half skies, one gold with rays and one black with a moon, slide in from both sides and grind shut. |
