# Lightning: all 25 pages: wiring

Class `HqLightning`. Figures `lightning_{drum,drum_black,bird,bow,clod,god,lance}.txt` and `tex/magic_kit_draft.png` (Blender, `models.py`), own picture `tex/magic_own_draft.png` (`own.py`). Film with body movement: `LightFilm.java`, `film.sh`.
`LightStage.java` is only the door for the film and does not go into the mod. The rows are NOT tested in the mod.

## Needs code
- All three: the body movement in MOVES.md (client side, played with the cast).
- All three: before each draw fill `HqLightning.LIMB` (8 limbs, 9 numbers each: place, way it hangs, his right; seen from his feet, turned so that +x is the look) from the player's model, and `HqLightning.first` = the viewer is the caster in first person. The table is shared, so it must be filled (or put back to standing still) for EVERY caster just before that caster is drawn. Without it the pieces sit on a standing body.
- thunder_fiend: `PAST` = where that caster was, 24 places half a tick apart, seen from now (keep it by player UUID on the client, drop it on logout). Without it there is no trail. The zone has to follow the caster and turn with the body.
- thunder_fiend: the darting in the film (three hops from tick 41, blow at 48) is a show of the trail; the page has no attack today. Either the server gives the cast a rush, or the drawing's `blow` is only sent with a real fist hit.
- thunder_fiend, black_lightning_battle_fiend: Luck's armour is the gear the mod already has. The server sends THUNDER_BOOTS on the caster at tick 7 and THUNDER_GLOVES at tick 13 of the cast, both for as long as the form lasts (TimeArms puts them on the limbs, MagicWear draws them). The zone draws no armour, only bolts, drums and light round the gear. Today the drums and the bolts end with the zone (76 ticks), the gear stays.
- First person: the gloves are in the hand's own picture (TimeArms), our bolts and the light on them are in the world. LIMB must therefore give the place of the hand as it is seen, or the bolts sit beside the claws.
- thunder_fiend belongs to Luck's grimoire; it must stay shut for the basic lightning book.
- thunderbird_cavalry: the server's eight slow bolts (first hit about tick 11, last about 25) become one arrow (tick 10-11) and the thunder (18.2). Damage: first part at 11, the rest from 18. Do not spawn the LightningProps.bird entity. The row asks for 16 blocks, the page reaches 39: send the real distance to the target.
- Camera shake and the 1-tick ink picture (1 tick, 0.05 s: fiend 31 and 48, astrauza 12, cavalry 10 and 18.2) are made by the film; needs a client effect with a setting to turn it off (flashes).

- thunder_boots, thunder_gods_gloves: the gear itself stays the mod's THUNDER_BOOTS / THUNDER_GLOVES (not hidden, not drawn a second time); our zone adds the bolts that bring it, cracks, sparks and the kick. The worn zone needs LIMB like the fiend. The kick sickle appears by itself when a foot in LIMB is higher than 0.45, so without the body movement there is no kick. The server's next hit does not start a kick animation today: it should.
- thunder_gods_gloves: the first arc the server sends at the cast stands upright on the caster (y 1.4 to 2.4) and would be drawn as a claw jab too; it should not be drawn.
- lightning_surge: which blow is drawn (claws, fist, kick) is read out of the length of the jump, because the drawing gets no number. Send the number of the hop, so that drawing and body movement match.
- thunderclap_crumbling_orb: the server sends the full 22 blocks, so the drawn ball flies on past a foe that is nearer. Send the distance to what it will hit.
- judgment_bolt: the damage falls at tick 0, the drawn bolts walk out from 0.5 to 4.3.
- `HqLightning.first`, `LIMB`, `PAST` and the colour switch of the black form are shared fields: render thread only.
- rising_salim: the giant is drawn by the zone (40 ticks), the pillar by the cast from above, the throw by the burst; all three must reach the client.
- thunder_lance: do not spawn LightningProps.lance as well, or two lances fly. The page always sends 28 blocks: send the distance to the hit, or the drawn lance flies on through the foe. The same for spark_shot (trail 38 blocks).
- static_aegis: drawn as a zone at the feet that follows the caster for the 200 ticks of the effect. No shell any more (it had no source): arcs come out of the ground, cling to the body and now and then jump out. In first person only low bolts at the edge are drawn.
- ultimate_lightning: the server repeats its zone every 40 ticks; only the first may be drawn (120 ticks, follows the caster). The two echoes are the bursts at +10 and +20.
- End of a spell (`LightFilm.END`): the screen darkening is made by the film; in the mod it must end with the last light.

## For the owner (nothing of this was changed)
- Black Lightning Battle Fiend: there is NO black version of the gloves and boots (`flow/MagicWear.java` has one fixed blue and white look). An older, different armour in the mod does have a black style (`client/aura/LightningAura`, style 1: iron grey plate, blood red glow). Should the gloves and boots get a black version, or stay white and blue with black bolts?
- Colours chosen by us: sea green for the pages everybody can use, violet for Salim. Good?
- Thunder Fiend has no attack in the mod today; the film shows a rush in three hops and a punch at tick 48. Give the cast that rush and punch, or drop them from the drawing?
- Thunderbird Cavalry hits with eight slow bolts today; the drawing shows one arrow and one thunder. Make it a single hit?
- Gaja's Irial Astrauza and Nadarasu do Astrauza have no page. Add them?
- Judgment Bolt is not a known spell of Gaja; it is drawn as his (sky ring, bolts walking down a lane) as a proposal.
- Pulsaranta: in the manga the current goes into the head; here it is three flying balls (as the page works today) whose ring closes round the head on the hit.
- Raijin reading ("Rajas / Rajins"): this is an interpretation, not a found spell name. It is used for the ring of drums of Thunder Fiend and for the drums page.

## Cost
Most faces drawn at one moment in the film (all drawings of the spell together, gear included): see the table; the most of a single drawing in brackets.

| page | whole scene | one drawing |
|---|---|---|
| thunder_fiend, approved gear + drawing | 2271 | 840 |
| thunder_boots | 1231 | 470 |
| thunder_gods_gloves | 1542 | 561 |
| thunderclap_crumbling_orb | 1434 | 1219 |
| keraunos | 2017 | 2017 |
| lightning_surge | 2239 | 516 |
| raging_lightning | 1536 | 1536 |
| lightning_stomp | 1353 | 1353 |
| thunder_drum | 1437 | 1175 |
| black_lightning_battle_fiend | 2187 | 740 |
| apocalypra_astrauza (not touched) | 1300 | 1300 |
| thunderbird_cavalry (not touched) | 1800 | 1800 |
| tenjiolia | 941 | 593 |
| pulsaranta | 2194 | 752 |
| judgment_bolt | 1376 | 1376 |
| rising_salim | 2134 | 1427 |
| spark_shot | 1054 | 1054 |
| chain (three jumps and three held foes at once) | 2476 | 707 |
| thunder_arrow | 979 | 979 |
| thunder_lance | 1811 | 1811 |
| volt_step | 1995 | 1995 |
| volt_barrage | 1087 | 269 |
| static_aegis | 1708 | 1708 |
| thunderstorm_field | 1736 | 1736 |
| ultimate_lightning | 2212 | 2212 |

Gear of the mod: at most 1519 faces for all four pieces.

## Second round (basic pages)
- `real` in HqLightning is true for the pages anyone can learn: thin light without a dark border. Luck's, Gaja's, Ragus' and Salim's pages run through the old lines unchanged.
- The darkened world and the flash that lights ground and figures (`lamp` in LightFilm) are drawn by the film only. Needs code: a short screen grading on the client, with an off switch.
- `tex/magic_kit_draft.png`: the lance's sea-green recoloured blue-white; no new picture.
