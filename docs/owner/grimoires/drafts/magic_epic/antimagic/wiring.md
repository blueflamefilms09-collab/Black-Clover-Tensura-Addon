# Anti-Magic: what the game has to do

New class `HqAntiMagic` (MagicArt), painted sheet `tex/magic_kit_draft.png` (512). `burst` on any page = "a spell went out" (12 ticks, size .6 to .8).

## Facts from the server (nothing changed)
- black_divider: ANTI_MAGIC_SLASH, 9 long, 18 ticks, power 2.4; throws spells back and hits up to 9 blocks at tick 0.
- black_hurricane: a zone of 40 ticks, every 5 ticks: spells within 8 go out, foes within 4 take a blow, he drifts to the foe. It sends the slash every 5 ticks: hidden, one zone of 50 ticks that follows him instead.
- infinite_slash: 24 long, 20 ticks, power 1.6; hits at tick 0.

## Needs code
1. **Hand to drawing**: `HqAntiMagic.hand / dir / edge / first` are filled from the held sword before each drawing (as for the sword magic). Without it the great blade stands at a fixed place.
2. **Body moves**: the tables in MOVES.md, as player poses; `sweep(t)`, `turned(t)` and `fall(t)` are the ways of the blade that pose and drawing share.
3. **The spell that goes out**: `cutSpells` should send a burst (12 ticks) where it removed something; at most 4 per cast and 5 ticks. Today nothing is sent.
4. **Damage before the picture**: the blow falls at tick 0, the blade passes the middle at 4.3 (Divider) and 2.1 (Infinite Slash; the end of the line at 5.5). Timing was not to be changed; the owner may want to.
5. **Sword needed**: black_divider asks for a greatsword, infinite_slash for a katana; black_hurricane asks for nothing. A rule "greatsword" is missing there.
6. The full zone must follow the player (`follow`), the rows cannot say so.
7. Shake, a light tilt in the way of the cut, colour drained for 8 ticks (under a quarter darker), all off with the setting for screen effects. None for the Hurricane except a light shake on every blow.

## Cost
| Page | most faces at once (with the spells that go out) |
|---|---|
| black_divider | 238 |
| black_hurricane | 370 |
| infinite_slash | 259 |
