# Rune alphabets for the staffs (preview only, nothing in the mod)

15 elements, 10 runes each, 150 original drawings of 16 x 16 pixels. `rune_sheet.png` shows all of them (offline render, not the game).
Runes are optional: a staff can also have none. The layouts on the sheet are samples; no two staffs should share a layout, so change the
numbers or combine helpers for each staff, and give every staff its own centrepiece (the block rune on the sheet is only a stand-in).

## Files
| file | what |
|---|---|
| `alphabets.py` | the drawings, meanings and palettes (highlight, light, mid, deep, ink, glow) |
| `art.py` | draws `textures/`: `<el>_glyphs` 120 x 72 (5 x 3 cells of 24 px: runes 0-9, thread 10, mote 11), `<el>_band` 240 x 32 (ribbon with the element's own border), `<el>_plate` 96 x 96 (ice and light only), each with a `_glow` map |
| `runes.py` | the layout helpers and `to_mesh`; run it for the self-check |
| `sheet.py` | draws the sheet; `sheet.py fire ice` draws only those, to the temp folder |

`python art.py && python runes.py && python sheet.py` (Python 3, numpy, Pillow; a few seconds). Edit `alphabets.py`, never the PNGs.

## Layouts
Units are weapon mesh units, +y up the pole, +z to the viewer. Both faces are counted, because the body pass hides back faces.

| helper | shape | quads | sample |
|---|---|---|---|
| `hoop` | ribbon ring, any tilt; `sweep` < 360 for a piece | 2 x segs | fire 40, mind 60 (two crossed) |
| `ring` | loose runes on a circle, `wave` lets them roll | 2 x n, double with `motes` | water 40 |
| `broken_orbit` | torn ribbon pieces, each on its own tilt | 2 per rune | storm 28 |
| `coil` | the ribbon wound round the pole, can open like a funnel | 2 x segs | wind 60 |
| `spiral` | loose runes climbing the pole, `stem` joins them with a thread | 2 x (n + stem) | nature 58, soul 56 (two flights) |
| `arc` | short upright arc, `line` adds an inner thread | 2 x n, +16 with `line` | dark 32, moon 14 |
| `column` | vertical line, `sway` bends it into an S | 2 x n, +2 x (n - 1) with `line` | blood 28 (two), venom 34 |
| `engraved` | flush in the pole, no motion | 1 x n x faces | earth 20 |
| `dial` | flat disc with a plate, upright or as a halo | 2 x n + 2 | ice 14, light 18 |
| `chart` | constellation on free points | 4 x n - 2 | star 26 |

Limit: 60 quads for all magic parts together (`BUDGET`). wind, mind, nature and soul already use nearly all of it: shorten them if the
centrepiece also has magic quads. On a ribbon use `runes=ribbon_runes(r, width, sweep)`, rounded so that 10 runes end on a segment, or the
runes come out stretched.

```python
import runes as R
parts = R.hoop("fire", 6.2, 2.7, c=(0, 118, 0), tilt=20, runes=20, speed=.8) + R.engraved("fire", 1.0, 40, 60, 4, 1.5)
assert R.count(parts) <= R.BUDGET
place = {"fire_band": (0, 0, 240, 32, 512), "fire_glyphs": (0, 32, 120, 72, 512)}   # x, y, w, h in the skin, skin size
lines = R.to_mesh(parts, place)                                                      # append to the weapon's mesh .txt
```

## Which element for which staff (suggestion)
| element | staffs in models/item |
|---|---|
| fire | Emberwake, Ember Visions, Cantor's Cinderstaff, Explosion Wizard's |
| water | Wavecaller (look approved, leave it), Wand of Bubbles, Leviathan's Crown and Otherworld tridents |
| ice | none yet |
| storm / wind | Stormcaller / Windwheel |
| earth / nature | none yet / Hedge Wizard's Oak, Apprentice Birch, Apprentice |
| light / dark | Lightworker's / Dark Master, Black Sword Greed |
| blood | Blood Magic |
| moon | Moonlight, Double Moon, Superlunary, Catstaff (owl, hare, crescent: night animals) |
| star | Magi, Oriel's Starfall, Vassal |
| soul | Lich Wand, Wisp Staff, Wand-o-Wisp, Hollow Sovereign's Sceptre |
| mind | Millennium Rod, Loki's Scepter, Dreamcore Woven, Wisdom King |
| venom | Serpant Head, Spider Summoning |

## Porting: what the game already has
Read from `client/WeaponRenderer.java` and `client/WeaponUpgrade.java`; not tried in a game.

- **Turning parts exist.** `orbit <layer> <pivot> <axis> <degrees per tick> <phase> <glow 0|1>` in the mesh file turns all quads of layer 3 and up.
  It works on plain meshes too; `emberwake_staff.txt` and `starless_orrery.txt` ship with it. So these layouts need **no new Java**.
- `to_mesh` writes one orbit layer per part, a still part with speed 0. Grip, length and size are measured from layers 0-2 only, so the magic does not move the hold.
- Cost per part: a body pass and an additive glow pass. No particles, no packets, no per-frame allocation. 60 quads = 120 drawn. On low effect quality the glow pass is skipped.
- **Skin:** a mesh has one skin and one glow map, so paste the rune pictures into both at the same place. A 128 x 128 skin (Emberwake) is too small
  for a band; use 256 or more. UVs are 0-128 whatever the skin size.
- **Only constant turning exists.** Bobbing, scrolling runes or runes lighting up one after another would need a small addition to `WeaponUpgrade.Orbit`.
- **Orbit layers do not follow load-time corrections.** If the game turns, mirrors or rescales a mesh (an `orient` line, or the log line "normalised"),
  the runes stay behind. Build the staff the right way round so neither happens.
- **No distance cut-off on plain meshes:** the runes are drawn at any distance. Upgraded meshes (`weapon_meshes/up/`) drop them with their `_lod` mesh.

## The runes and their meanings
| element | runes |
|---|---|
| fire | ember (what is left waits); hearth (the fire kept at home); flame tongue (the fire that speaks); sun (the first fire); ash (the end of burning); torch (fire that is carried); spark (the beginning); kindling (what is given to the fire); smoke (the sign seen from afar); wildfire (fire without a master) |
| water | wave (the force that returns); drop (the smallest sea); spring (water that rises); tide (the breath of the sea); whirlpool (the pull below); shell (the sea remembered); fish (life in the deep); rain (the gift from above); trident (the hand that rules the tide); pearl (patience) |
| ice | snowflake (no two are the same); icicle (the slow blade); frost fern (cold that grows); glacier (the patient giant); crystal (the perfect form); shard (the broken edge); hoarfrost (the white morning); frozen lake (still above, deep below); snowdrift (the road is gone); avalanche (the mountain lets go) |
| storm | bolt (the sky's answer); fork (one strike, many ends); thunderhead (the storm gathers); rod (come here); charge (plus and minus); static (the hair stands up); storm eye (calm inside); drum (thunder is beaten); lash (rain with a will); crown bolt (king of the high air) |
| wind | gust (the push); funnel (the sky's finger); feather (weight given up); wing (the wind owned); weathervane (it always knows); kite (held by one thread); breath (the living wind); seed (carried far from home); curl (it comes round again); banner (the wind made visible) |
| earth | mountain (what does not move); boulder (the weight); root (hold on); fault (the ground decides); cave (shelter); pillar (hold it up); ore (the gift inside the stone); wall (stand together); anvil (shape it); terrace (step by step) |
| light | dawn (the dark ends here); halo (the mark of grace); guiding star (follow); lantern (light for others); ascent (the straight path up); seraph (the wings above); grail (mercy); mirror (the truth, sent back); crown (light that serves); blessing (open hands) |
| dark | eclipse (the light is covered); void (nothing is here); veil (do not look); raven (the messenger); fang (the hunger); closed eye (it sees anyway); chain (bound); scythe (the last harvest); thorn (touch and bleed); abyss (it goes on down) |
| blood | heart (the price); drop (the coin); vein (the road inside); chalice (what is poured is owed); wound (the door); pact (two, bound); rose (beauty with thorns); pulse (still alive); bat (the thirst at night); lineage (blood remembers) |
| moon | new moon (hidden, not gone); crescent (it grows); half moon (two sides of one face); full moon (nothing is hidden); gibbous (almost); tide pull (the far hand); twin moons (day and night share a sky); owl (awake while you sleep); moon gate (walk through at midnight); moon hare (luck from the moon) |
| star | polaris (the fixed point); dipper (pour out the night); falling star (make the wish); orbit (all things circle); corona (the crown of the north); triangle (three make a spell); serpent (wisdom that winds); gate (the door between worlds); hunter (he walks in winter); archive (the sky is a book) |
| soul | wisp (one that stayed); skull (what stays); candle (remember me); grave (rest); ferry (the crossing); bell (the call); hourglass (the time that was given); bones (the frame); echo (the voice after); return (not yet) |
| nature | leaf (the green hand); seed (everything, small); sprout (it begins); vine (it finds the way); oak (the old friend); blossom (the short joy); acorn (the forest folded); mushroom (the quiet helper); antler (the forest's king); tree ring (every year is kept) |
| mind | open eye (I see); third eye (I see behind it); dream (the other room); labyrinth (lost in thought); key (the thought that opens); puppet (another's hand); mirror self (who looks back); riddle (ask again); tablet (written, not forgotten); order (everything in its place) |
| venom | serpent (it was here first); fang (the promise); drip (wait for it); web (every thread tells); spider (the weaver); slit eye (it does not blink); scales (the second skin); coil (it tightens); widow mark (red under black); twin snakes (poison and cure) |

Left out: nothing from the shipped staffs is replaced here; this folder only adds runes to choose from.
