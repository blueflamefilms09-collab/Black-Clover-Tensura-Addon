# Lightning: three flagships, the other pages of Luck and Gaja: wiring

Class `HqLightning`. Figures `lightning_{drum,drum_black,bird,bow,clod}.txt` and `tex/magic_kit_draft.png` (Blender, `models.py`), own picture `tex/magic_own_draft.png` (`own.py`). Film with body movement: `LightFilm.java`, `film.sh`.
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

## For the owner (nothing of this was changed)
- Black Lightning Battle Fiend wears the same white and blue gear; only bolts and drums are black. Should the gear get a black version?
- Thunder Fiend has no attack in the mod today; the film shows a rush in three hops and a punch at tick 48. Give the cast that rush and punch, or drop them from the drawing?
- Thunderbird Cavalry hits with eight slow bolts today; the drawing shows one arrow and one thunder. Make it a single hit?
- Gaja's Irial Astrauza and Nadarasu do Astrauza have no page. Add them?
- Judgment Bolt is not a known spell of Gaja; it is drawn as his (sky ring, bolts walking down a lane) as a proposal.
- Pulsaranta: in the manga the current goes into the head; here it is three flying balls (as the page works today) whose ring closes round the head on the hit.
- Raijin reading ("Rajas / Rajins"): this is an interpretation, not a found spell name. It is used for the ring of drums of Thunder Fiend and for the drums page.

## Cost
Most faces of one drawing: fiend and black fiend 840 beside the gear (gear and drawing together at most 2271 in the film), astrauza 1230-1300, cavalry 1800, keraunos 1500, judgment 1330, drums 1175 (stands 100 ticks), rage 1160, all others under 950. Sent several times: surge 500 a jump (up to 2072 when all four jumps and hits overlap) plus its hit, pulsaranta 500 a ball, raging and drum strikes under 500.
Gear of the mod: at most 1519 faces for all four pieces.
