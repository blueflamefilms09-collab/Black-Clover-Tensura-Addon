# How a new look of a magic goes into the mod

Ice was the first, Wind the second. Both are built in and **switched off**: every player still sees the old look. The next magics (Light, Luck's lightning, Sea Dragon's Nest, Sealing) take the same road: a class, a picture and lines in a table. No other code.

## The switches (each player's own, `config/anime_multiverse/new-looks-2-client.toml`)
| Setting | Now | What it does |
|---|---|---|
| `newLooks.ice` | false | Ice in its new look. Works with the next spell, no restart. Every art in the table gets its own line by itself |
| `newLooks.screenEffects` | true | With a new look: the screen darkens by at most a quarter for 8 ticks before the blow and shakes a little. Never brighter, at most once a second, only within 24 blocks |
| `newLooks.colourSwitch` | true | The world in two colours for about a second and back when a great cut lands: at most 22 ticks, once in 3 seconds, within 24 blocks of the caster or the foe. The game's own "Hide Lightning Flashes" turns it off too |

`visual.flowingMagic` off still brings back the oldest looks of everything. Damage, cost, range and timing on the server are the same with either look. To make a new look the standard later: change the default in `NewLooks` (one word for each magic).

## Steps for the next magic
1. A folder with the approved class (`*.java` or `*.java.txt`, `extends MagicArt`), its picture (`magic_kit_draft.png` = solid things, `magic_own_draft.png` = drawings of light; one sheet each) and `rows.txt`.
2. `python3 -I tools/magic_art/take.py <repo> <folder> <art>=book_<book>`. It copies the class as `<Art>Spells`, the picture as `magic_kit_<art>.png`, and adds the lines to `MagicMesh.NAMES`, `MagicArts.ALL` and `spell_arts.txt`. After that the class in the mod is the one to edit; taking the folder again overwrites it.
3. In the class: nothing is made anew while drawing (no `new`, no `{...}` lists inside a drawing; keep them as fields), and `blow(spell, dur)` gives the tick of the hit, -1 = no screen effect. Only for the great cuts the owner named (slashes, Yami, Dimension Slash, Anti-Magic): `colours(spell, dur)` returns `new ScreenColours(startTick, ticks, darkTone, lightTone)` and the world turns to these two colours for about a second (`ColourSwitch`); the short dim is left out then. To look at the effect alone: `/anime_multiverse colourswitch`.
4. Run `MagicArtsTest`. It checks every line of the table by itself: the page exists, under 2300 faces, no memory taken per frame.
5. Pictures from the game: commit token `[shot-trio] [trio:new_|was_]`. Every page of the table is cast for real: `new_cast` from the eyes, `new_back` from behind, `was_back` the old look beside it.

`Dome` (the glass dome with the glowing rim) is one class for all magics.

## What a drawing may ask of its place
Methods of `MagicArt`, all off by default; without a game `SITE.foes` is -1 and the drawing uses its own examples.

| Method | What it gives |
|---|---|
| `seek(spell, part, size)` returns a radius | the foes near the end of a cast, or round a zone or burst: `SITE.foes` (at most 12), `x y z` (feet), `high`, `wide`, `turn`, live, in the drawing's own frame. One search every ten ticks for each drawing |
| `caster(spell)` returns true | the caster: feet `cx cy cz`, `body`, `head`, `nod`, walk and blow; `CasterDouble.draw(m, x, y, z, turn, tone, CasterDouble.ALL, true)` puts a second one there, in their own skin and pose |
| `turns(spell)` returns true | a worn zone or burst turns with the wearer's body (+x = where it looks) and ends if they die |
| always | `SITE.ground(x, y, z, none)` the colour of the block under a point; `SITE.shot` the number in a volley (0, 1, ...) |

## A line of the table
`<page> <EFFECT>=<part> ... +<part>...`, under `@ <art> <book>`

| Word | Meaning |
|---|---|
| `cast`, `zone`, `burst`, `hide` | flying forward, standing on the ground, at one point, not shown (its sound stays) |
| `front` | turned to where the caster looks |
| `run` | like `cast`, but level over the ground |
| `slope@18>` | a `run` that climbs or falls to the foe if the caster aims up or down; what stands in it stays upright. Level on level ground |
| `feet`, `frontfeet` | an area at the feet of the target: `SHAPE=feet` under the end of that effect, `+feet@18>` under the first body the caster looks at |
| `*1.6` / `:46` / `:+14` | size / lasts 46 ticks / 14 ticks longer than the spell sends |
| `+cast@24` | an extra drawing the spell does not send itself: up to 24 blocks, ends at a wall |
| `>` | that extra drawing also ends at the first body |
| `+zone~s` | only for an Ultimate: from the start of the wind-up, as long as it lasts |
| `+burst~b` | on every body the page's own code names with `VfxSpawn.body(target, colour, ticks)`, round its middle |
| `+mark~b` | the same, but not a drawing: cracks of light on the body itself (`SealCracks`) |
| `+cast@38>:/1.6` | a flight at 1.6 blocks a tick: it lasts as long as its way |
| `+zone~-34:80` / `~0` | only for an Ultimate: 34 ticks before the release / with it. Its size is the radius of the spell in blocks |
| `!shot` | the Tensura projectile of this page is not shown beside the drawing; it still flies and hits on the server |
| `!prop` | the model this page puts into the world (swords, whip, lamp, bird) is not shown beside the drawing, on clients that show the drawing |
| `<page>/<character>` instead of the page | the look only that character's grimoire gives this page (Luck: `lightning_surge/luck`); everybody else gets the plain line. The drawing lists the name in its `pages()` too |

## Ultimates
`UltimateManager` keeps the cast of the page and sends its pictures under it. Drawings of a closing seal follow the foe; if the wind-up breaks off, one packet ends them. At most 10 packets more for one cast, usually 1 or 2. Self-test `magic.ultimate.art`; in the game `/multiverse ultimatetest <id> <ticks>`.

A drawing of an Ultimate is sent in blocks (its radius, up to 24). A `burst` stands one block over the ground; a class whose burst rises from the ground says so with `lift(spell)` = 0 (Ultimate Wind).

## Cost
- Network: one small packet more per cast for a page with `+` (Ice: 6 of 15 pages), to nearby players. It is sent whether or not a player has the new look on. Server: for each of these one block ray, with `>` one search for bodies along it. Nothing per tick, no entity.
- Drawing: the heaviest Ice page has 2163 faces, the lightest 380. At most five of these drawings at once on a screen (9659 faces, a frame may have 10000); then the farthest one ends. Farther away they are thinned, past 256 blocks (Low: 96) not drawn.
- Limit: that total is for quality High. On Medium and Low the pieces are fewer, but five heavy ones at once are more than those levels plan for.
- Jar: about 40 KB for Ice (picture 21 KB, class 19 KB), 1 KB once for the dome.

## Known, still to do
- **Hits can come before the picture.** Lines and rings hurt at tick 0, the picture strikes at tick 2 to 10. A bolt may reach a near foe before the drawn one does. Changing that means changing the timing of the spell: a question for the owner.
- `follower_magic.fsh`, line 20 (`if (d <= 0.0) discard;`) should be `d <= 0.004`: rounding leaves thin specks of pieces that are already gone. It is the shader of all magic, so it is not changed here.
- An effect of a mixed signature spell (MIX_*) or one whose seed is the number of a body (black cat, Black Thunder) loses that mark in the tag: do not name these in a line. Everything else keeps its low 16 bits, and Sand, Mist, Magma, Explosion, Storm, Steel and Sword get their older shape back (`SpellArts.plain`).
