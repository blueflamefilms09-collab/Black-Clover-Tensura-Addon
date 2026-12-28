# Lightning, first three flagships: wiring

Class `HqLightning`. Figures `lightning_{fiend,bird,bow,clod}.txt` and `tex/magic_kit_draft.png` (Blender, `models.py`), own picture `tex/magic_own_draft.png` (`own.py`). Film with body movement: `LightFilm.java`, `film.sh`.
`LightStage.java` is only the door for the film and does not go into the mod. The rows are NOT tested in the mod.

## Needs code
- All three: the body movement in MOVES.md (client side, played with the cast).
- All three: before each draw fill `HqLightning.LIMB` (8 limbs, 9 numbers each: place, way it hangs, his right; seen from his feet, turned so that +x is the look) from the player's model, and `HqLightning.first` = the viewer is the caster in first person. The table is shared, so it must be filled (or put back to standing still) for EVERY caster just before that caster is drawn. Without it the pieces sit on a standing body.
- thunder_fiend: `PAST` = where that caster was, 24 places half a tick apart, seen from now (keep it by player UUID on the client, drop it on logout). Without it there is no trail. The zone has to follow the caster and turn with the body.
- thunder_fiend: the darting in the film (three hops from tick 41, blow at 48) is a show of the trail; the page has no attack today. Either the server gives the cast a rush, or the drawing's `blow` is only sent with a real fist hit.
- thunder_fiend: the armour that is worn afterwards is a separate look; the drawing ends at tick 76, so the armour must appear when the last piece sits (tick 24) or the pieces must be drawn as long as the buff lasts.
- thunder_fiend belongs to Luck's grimoire; it must stay shut for the basic lightning book.
- thunderbird_cavalry: the server's eight slow bolts (first hit about tick 11, last about 25) become one arrow (tick 10-11) and the thunder (18.2). Damage: first part at 11, the rest from 18. Do not spawn the LightningProps.bird entity. The row asks for 16 blocks, the page reaches 39: send the real distance to the target.
- Camera shake and the 1-tick ink picture (1 tick, 0.05 s: fiend 31 and 48, astrauza 12, cavalry 10 and 18.2) are made by the film; needs a client effect with a setting to turn it off (flashes).

## Not happy with
See the hand-back; third person from right behind, the drums cover much of the fighter.
