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

## The six new pages
Facts from the server (nothing changed): demon_slayer_slash bolt 1.6 blocks a tick, 12 ticks; black_meteorite puts him before the foe at tick 0 (12 to 20 blocks); bull_thrust the same, 14 blocks; causality_break lifts the harmful effects from HIM and takes one good effect from up to 6 foes at tick 0; infinite_slash_equinox 48 long, 2.5 wide, spares allies; black_form 600 ticks, spells within 2.5 blocks go out every 10 ticks.

8. **demon_slayer_slash**: `HqAntiMagic.drunk` = colour of the spell that was cut at tick 0 (0 = none, then nothing is drunk). The bolt starts at tick 0, the picture leaves the blade at 5.3 and has caught up at about 11: a foe nearer than 10 blocks is hit up to 5 ticks before the picture reaches them.
9. **black_meteorite, bull_thrust**: the server moves him at once. The run (1.4 to 5.2 and 1.4 to 5.8) is a picture only: for these ticks the client draws his body, and his own camera, at `went(page, t, length)` from the start. Without it he stands at the end at once and the train is drawn behind him. In between the camera must not be pushed into blocks (the server has only checked the end).
10. **bull_thrust**: a second sword in the left hand: drawn, if the player carries none. The page asks for no sword today.
11. **causality_break**: `marks` = up to three places (the caster, the foes); one `burst` of 18 ticks per effect that was really lifted, 5 ticks after the cast, `drunk` = colour of the effect; at most 3. The server takes the effect at tick 0. What sits on the body before (the crust) is a film prop drawn with the same function `crust`; the game shows its own effects.
12. **infinite_slash_equinox**: `spared` = how far along the cut allies stand (at most 4, nearest first), sent with the cast; 999 = nobody. Infinite Slash and Equinox both show the katana over the head BEFORE the cut; Infinite Slash needs 4 ticks before the cast for it, or it is only seen for 1.4 ticks.
13. **black_form**: three pictures and one model in `form/` (made by `form.py`, a script, not Blockbench): `black_form.png` lies over the player's own skin (alpha = order, shown where alpha > 1 - 0.6 * `runs(t)`), `black_form_lip.png` the same a little ahead in red, `black_form_parts.geo.json` + `.png` 21 cubes and cut-out sheets (texture 256), bones horn (on the head), wing1, wing2, wing3 (on the body, hinged); the skin layer is 128 x 128. A layer beside `ModeArmorLayer` for `Mode.DEMON`; it would REPLACE the armour drawn there now, so behind a setting. At the end of the form the same times run backwards.
14. A spell that wears away near Black Asta: the `burst` of `cutSpells` (point 3).

15. **The world answers** (every great cut): the picture loses its colour where the blade has passed (`wipe`), one dark or red moment, and for two pages the picture is split. All of it is a picture effect of the client: ONE setting, on or off, and off with the setting for screen effects. When the picture itself is graded, `dusk` in the drawing is 0. The mod has DarkSlashShaderPass, DarkSlashLayer and NUShaders already: look there first before anything new is written.
16. **Split** (`SpaceCut.ANTI`): black_divider power .6 at tick 4.4, infinite_slash_equinox power 1 at tick 7. No other page.
17. Point 7 is replaced by 15: the Hurricane also takes the colour out, without a split.

## Cost
Server: nothing new. Network: one message per cast; one small burst per spell that goes out (at most 4 per 5 ticks), one per lifted effect (at most 3). Drawing, both the cast and the going out together:
| Page | most faces at once (with the spells that go out) |
|---|---|
| black_divider | 860 |
| black_hurricane | 584 |
| infinite_slash | 931 |
| demon_slayer_slash | 770 |
| black_meteorite | 992 |
| bull_thrust | 725 |
| causality_break | 852 |
| infinite_slash_equinox | 1435 |
| black_form | 402 |
