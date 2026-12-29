# Saiyan hair: the approved look, and how it moves

Pictures: `images/saiyan_hair_new.png` (the target), `images/saiyan_hair_now_in_mod.png` (6.34.0), `images/saiyan_hair_flow.gif` (the motion).

**The owner picked this shape himself and said it only needs fine tuning. Do not redesign it.** No thin needles, no extra spikes, no smooth "better" model.

## What was wrong

In 6.34.0 the spikes are long thin sticks that stand far off the head. In good Saiyan mods (DragonMineZ, Tenkaichi Evolution) hair is made of a FEW WIDE wedges that overlap, cover the whole skull, and get narrower in steps. The same recipe is used here, drawn from scratch. Those mods are All Rights Reserved: they were only looked at, nothing was copied, and nothing may be.

Height above the head in pixels:

| Shape | 6.34.0 | New |
|---|---|---|
| base | 15.2 | 9.1 |
| ss | 28.0 | 13.8 |
| ss2 | 40.7 | 17.1 |
| ss3 | 45.4 | 8.0, and 15.6 out behind, hanging down the back |
| ss4 | 25.3 | 11.8 |
| god | 24.4 | 8.7 |
| ui | 42.8 | 11.0 |

17 to 20 strands and 71 to 84 boxes per head (the mod allows 34 and 150). Far model: 14 strands, 38 boxes or fewer.

## How each form should look

| Form | Hair |
|---|---|
| Base | Black, wide spikes to both sides, a few locks on the forehead |
| Kaio-ken | Same hair, still black, red aura |
| False Super Saiyan | Base hair, lifted a little, dull gold, flickering |
| Super Saiyan, Full Power | Upright, gold. Full Power paler and calmer |
| Super Saiyan 2 | More upright and stiffer, fewer locks on the forehead, small lightning |
| Super Saiyan 3 | Long, down to the waist, streams back on every movement. No eyebrows |
| Super Saiyan 4 | Wild, long, black to dark red. Red fur on the body, tail |
| God | Back to the base shape, slim, red |
| Blue | Blue. Uses the "god" shape today. In the show it stands up like Super Saiyan, so try the `ss` shape and let the owner choose |
| Ultra Instinct Sign | Black with a silver shine, lifted. **6.34.0 tints it #BCC8E0, which is nearly silver. Use a dark tint (about #23242C) and keep the silver for the glow** |
| Perfected and True Ultra Instinct | Silver to white, lifted |

How sure this is: gold, red, blue, silver and the long Super Saiyan 3 hair are backed by the sources below. The black hair of the Sign, the missing eyebrows and the exact silhouettes come from general knowledge of the show, not from a page that could be opened and checked.

## Code

| File | What it is |
|---|---|
| `saiyan_hair/src/main/java/.../saiyan/SaiyanSpikes.java` | The shapes. Pure data and maths |
| `saiyan_hair/src/main/java/.../saiyan/HairFlow.java` | The motion. Pure maths, client only |
| `saiyan_hair/src/test/java/.../saiyan/SaiyanHairCheck.java` | Plain `main`, checks limits and motion |

1. **Shapes.** First line of `StrandHair.layout(shape, far)`: `if (spikes()) return SaiyanSpikes.layout(shape, far);`. `spikes()` reads a new setting in `SaiyanLookClientConfig` (on by default; off = the old hair). `layout` is cached: clear the cache when the setting changes.
2. **Motion.** In `StrandHairModel.draw`, the two lines that set `xRot` and `zRot` become `HairFlow.x(...)` and `HairFlow.z(...)`. The exact lines are at the top of `HairFlow.java`. Multiply `HairFlow.pop(flow)` into the scale.
3. **State.** One `HairFlow.State` per drawn player, in a map by entity id on the client. `tick(...)` once per client tick, `at(partialTick)` when drawing. Remove it when the player is gone, clear the map on logout.
4. **What to feed `ki`:** 0 calm, .25 while a form is on, .6 while charging Ki or holding a beam, 1 during the transformation. `newForm` is true for the single tick in which the form changes.
5. **Who uses it:** players through `client/aura/SaiyanHairDraw`, the Goku boss through `client/playermodel/GsHairLayer`. Both call the same `draw`.
6. **Off switch:** setting `flowingHair` (on). Off, or the far model: pass `null`, and the hair moves exactly as in 6.34.0.

Abilities that should move it: transformation (up, then a pop), Ki charge and Kamehameha hold (ripples upward), flight and dash (streams back), a fall (lifts), turning the head (lags behind), Spirit Bomb (slow lift), Ultra Instinct dodge (one sideways flick).

## Check

- Run `SaiyanHairCheck` (see `00_START_HERE.md`). It also feeds broken numbers and checks that the hair comes to rest.
- In the game: every form from the front, side and back. Eyes visible. No box through the face or a helmet. Super Saiyan 3 in flight does not cut through the cape. Ten players next to each other do not cost frames.

## Sources

Looked at, All Rights Reserved: [DragonMineZ](https://modrinth.com/mod/dragonminez), [Tenkaichi Evolution](https://modrinth.com/mod/tenkaichi-evolution), [Dragon Block New Hope](https://modrinth.com/mod/dragon-block-new-hope).
Read: [hair colours explained, CBR](https://www.cbr.com/dragon-ball-saiyan-hair-color-super/), [forms in order, Twinfinite](https://twinfinite.net/anime/super-saiyan-explained-all-dragon-ball-super-saiyan-levels-in-order/), [Goku, Wikipedia](https://en.wikipedia.org/wiki/Goku).
