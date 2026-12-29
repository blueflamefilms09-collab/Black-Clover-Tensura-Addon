# signature: wiring

The signature spells: `SignatureSpells.java` draws the six forms for every magic of `MixParts` (105 magics, 630 pages), with the 32 bodies and 17 surface pictures of this folder.
`rows.txt` is empty on purpose: these spells are not book pages, they are the look of the `MIX_*` effects. `signature.sheet` films every magic once and six magics in all forms.

## How to call it
One instance, drawn into a `MagicMesh` after `m.begin(...)`, like the other `*Spells` classes (`MagicArt`).
`spell = magic * 6 + form`: `magic` = index in the `MixParts` table, `form` = `Signature.Shape` ordinal (LANCE, NOVA, WAVE, ORB, RAIN, SPIRAL). `pages()` = `<magic>_<form>` in that order.
Before EVERY draw: `SignatureSpells.second(name)` for a mix, `second(null)` for one magic (it is a static, so it stays set). Either magic of the pair may be in `spell`: the class picks the leader itself, as `MixParts.firstLeads` does (body, motion, matter and
colour from the leader; surface, second body and accent from the other).

| Server sends | Call | Arguments the film used | Space |
|---|---|---|---|
| MIX_BEAM, 12 ticks (LANCE) | `cast` | dur 12, len 20 | hand at 0,0,0, flying +x, ground y -1.5 |
| MIX_NOVA, 24 ticks, power 6 (NOVA) | `zone` | dur 24, r 6 | ground at y 0, centre at the caster's feet |
| MIX_WAVE, 16 ticks (WAVE) | `cast` | dur 16, len 10 | as LANCE |
| MIX_BEAM, 30 ticks, flag 8 (ORB) | `cast` | dur 30, len 21 | as LANCE |
| MIX_NOVA, 20 ticks, power 4 (orb bursts) | `burst` | dur 20, p 1.6 (= radius 4) | burst point at 0,0,0, ground y -1 |
| MIX_RAIN, 14 ticks, power 1.8 (RAIN) | `zone` | dur 14, r 1.8 | the strike point, ground y 0 |
| MIX_BEAM, 22 ticks, flag 16 (SPIRAL, sent 3 times) | `cast` | dur 22, len 19 | as LANCE |

The draw call takes no colour: the colour comes from the magic (and the second one).

## Cost
Faces for one drawing, worst over all 105 magics, alone and with every other magic as second: lance 2250, nova 2287, burst 2287, wave 2256, orb 2263, rain 1101, spiral 1041 (limits 2300 / 1200).
One cast on screen: rain up to 7 drops = 7700 faces, spiral 3 bolts = 3123, orb flight + burst 4533. Nothing is allocated while drawing.

## Needs code
- Slots and names in `MagicMesh.NAMES` for `magic_kit_draft` (KIT) and `magic_own_draft` (OWN), and the figures under `paint_figures`.
- Route the `MIX_*` shapes (`BornMagicLayer`) to this class in place of `BornMagicSolid`, behind a setting that keeps the old look; raise `hardVertexCap` / `vertexBudget` / `planCost` to 4 x 2300.
- Read `MixParts.of(seed, 0/1)` instead of the `TABLE` copy in the class (the copy is only there for the film kit), and use its index order.
- RAIN: the drop falls to y 0 of the point sent; on slopes the server should send the real ground height.
- Test command: the existing admin mix preview (`SignatureSpell.show`) plays the six forms; nothing new is needed.

## Not happy with
- ORB and SPIRAL are still small past about 14 blocks from behind (perspective); many spirals are rings round the caster for the first third, told apart by colour, body and matter.
- Plant magics: only plant, vine, tree, world tree and fungus have a growth of their own (nova, wave, rain); briar, poison plant and cherry blossom keep the stem and leaf look. Their ground ring is still the same stem.
- Growths shrink near the camera, so none stands within about 1.2 blocks of the eye.
- Pale magics have deeper colours than `MixParts` (a table in `colour()`); decide whether the server's colour or this one is wanted.
- RAIN hits are still modest from more than 10 blocks behind; metal and stone strikes share their spikes and differ by the body that stands up.
- Some surface pictures still read as flat icons on the ground (sparks, veins, glint). The song lance is thin from far.
- Damage lands on the tick the picture is sent (LANCE, NOVA, RAIN), before the picture arrives.
- Seen only in the film tool, not in the game.

## Two-magic film
`bash tmp/mix.sh out.jpg flame+water_lance ...` (after `draw.sh signature`); faces over all pairs: `bash tmp/check.sh <all magic names>`.

---

# The bodies and surface pictures
## Figures
`signature_<body>` for every `MixParts.Body` (lower case), plus `signature_<body>_lit` for tongue, droplet, beast, skull, eye, bubble.
Built by `models.py` through `tools/blender/spell_lib.py` (scripted in Blender's Python module, light baked there, pixel pictures painted in the script). No Blockbench.
`bash build.sh` rebuilds figures and sheet; `bash look/look.sh out.png body:rrggbb ...` shows one large from four sides (after `draw.sh signature`).

Axes: +x front (tip, face, flight), +y up, z across; centred; 16 units = 1 block; `PaintFigure.draw(m, x,y,z, size/16f, 0, 0, -99, 99, .1f, tint)` with yaw 0, turned through joint 0.
Flat ones (star, flake, blossom, ring, clock, gear, note, wall) lie in y-z and face +x.

Faces (+ lit): tongue 100+36, orb 94, rock 104, droplet 134+40, shard 40, puff 72, blade 70, crescent 68, star 54, flake 152, leaf 64, blossom 156, bolt 44, ribbon 96, ring 136,
clock 132, crystal 86, fist 168, beast 134+44, skull 74+62, spike 72, gear 158, thread 107, vine 104, dice 52, eye 107+60, wall 102, key 166, chain 120, bubble 104+68, note 114, feather 58.
Worst case twelve of one body: 12 x 178 = 2136 faces (beast), under 2300. For something sent several times (limit 1200) draw at most 6, or drop the lit layer.

Joints (0 = whole body): tongue 1-3 licks, orb 1 track, droplet 1 beads, ring 1 inner ring, clock 1 long hand, 2 short hand, beast and skull 1 jaw, eye 1 upper lid, 2 lower lid. The moves are in `SignatureSpells.stir`.

## How a body is drawn: `SignatureSpells.figure()` with `aim`, `stir`, `tone`
- `aim(yaw, pitch, roll)` is needed: a plain `bend` loses the pitch for any heading but +x. yaw = atan2(-dz, dx).
- `tone(rgb)` lifts very dark magic colours so the pixels stay.
- Lit layer: same place and bend, drawn after the body, tint blended to white (.72; eye .80) or, for the flame, .42 to FFE070. Bubble: its lit layer is aimed at the eye (`m.eye`), not along the body.
- `figure()` also swings the flat ones (+-0.6 yaw) so they are not seen edge on, spins gear and flake, and rolls leaf .9, feather .6, crescent .4 so their face shows.

## Pictures
- KIT (`NAMES.length-1`) = `tex/magic_kit_draft.png`, 512 x 512, used to row 270: all figures.
- OWN (`NAMES.length-2`) = `tex/magic_own_draft.png` (`own.py`), 256 x 256, 32 px cells, 8 a row; only alpha counts (height), colour from the vertex.
  Cell k = `MixParts.Surface` ordinal: u = (k%8)/8, v = (k/8)/8, size 1/8, top of the picture at the smaller v.
  Row 0: PLAIN THORNS FROST CRACKS VEINS INK SCALES SPARKS. Row 1: RUST GLINT SMOKE DRIPS RUNES PETALS BRISTLE STITCH. Row 2: MOSS.

## Not happy with (bodies)
- Fist: reads as a fist from front and side; from behind it is a blocky plate with a wrist.
- Flat bodies still get thin for a moment in their swing.
- Bubble: the film is a dither of holes and can shimmer far off.

## Sources
All our own designs from the body names and `MixParts`; no web search, no copied pictures, no sounds.
