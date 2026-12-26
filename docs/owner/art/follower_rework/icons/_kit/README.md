# Shared icon kit for the 17 follower families

Preview only: nothing here is in the mod. `icon_kit.py` draws everything; `kit_parts.png` shows every part; `samples/` has three finished icons and `samples_sheet.png` / `.gif`.
Needs Python 3, Pillow and numpy. Refresh the parts picture (also the self-check): `python icon_kit.py kit_parts.png`.

## Rules (from the owner)
- 32x32. **Only Unique and Ultimate move** (16 frames, frametime 3). Extra, Passive and everything else are still. `save()` enforces this.
- Every icon is redone. Keep a good old idea recognisable (the Hollow Star's pointed star) and make it clearly better.
- Show the follower doing the skill where it reads well: a start, a hit and an end. The body or the main object moves in big steps, not only sparks.
- One big subject. If it does not read at 32 px and still have a clear shape at 16 px, make it bigger or remove things.
- Own drawings. Never copy the My Hero Academia characters. Do not write "hand-painted" or "in-game" anywhere: this is scripted pixel art.

## Start a family
Make `icons/<family>/make_icons.py`:

```python
import os, sys; sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "_kit"))
from icon_kit import *
SAGE = Look(skin=(226, 176, 140), hair=(150, 60, 40), eye=(240, 150, 40), top=(90, 50, 60), leg=(50, 36, 44), trim=(240, 170, 70),
            front="hood", weapon=("staff", (255, 130, 40), (84, 62, 54)), worn=("robe",))

def ward(f):
    s = Scene("Extra", (255, 122, 42), f, floor=(120, 80, 70))
    body, hands = figure(SAGE, 10, 28.4, s.t, arms=(-.4, 1.6), hold=(None, 2.7)); s.paste(body)
    p = Pen(); tongue(p, 23, 26, 15, 9, .2); s.put(p)
    return s.done()

fr = save(HERE, "smoulder_ward", "Extra", ward)
sheet([("smoulder_ward", "Smoulder Ward", "Extra", "What happens, in one line.", fr)], os.path.join(HERE, "sheet"), "Cinder Sage icons")
```

Use the real skill id as the file name; the sheet then finds the BEFORE picture in the mod by itself.

## Parts
Units are icon pixels, y goes down, the usable inside is 4 to 27. **Angles: 0 = down, pi/2 = right, pi = up.**

| Part | Use |
|---|---|
| `Scene(kind, color, f, back, floor, sky)` | `color` = rim. `sky` = other background colour, needed when the clothes have the rim's colour. `back`: `plain`, `rays`, `stars` |
| `s.put(pen)` | Shrink, outline, add. One Pen per object that must read apart. Do not reuse a Pen after `put` |
| `s.paste(layer, dx, dy, alpha)` | For `figure`, `head`, `foe` |
| `s.e`, `s.bake()`, `s.done()` | `s.e` draws light. `bake()` adds it now, so what comes next stays clean. `done()` adds the frame |
| `Look(...)` | Skin, hair, eye, clothes, cape, emblem, `weapon` (right hand), `off` (left hand), `worn`. The lists of choices are above `Look` in the code |
| `figure(look, x, y, t, arms, legs, hold, front, lean, talk, eyes, shut, flip)` | 20 high, head 12 wide. `hold` = angle of the thing in the left / right hand. Returns the layer and both hand positions |
| `head(look, x, y, t, ...)` | Same face at twice the size, 24 wide: fills the icon, start at about (4, 5) |
| `foe(x, y, hurt=, rot=)`, `halves`, `tint`, `turn` | The enemy; cut a layer in two; ghost or flash; rotate |
| `Pen`: `poly rect oval line limb ball box star cut` | `ball`, `box`, `limb`, `star` are already shaded |
| Props: `tongue shard slash cut beam burst shield moon bolt zigzag ring chunks dust` | All take a Pen first |
| `small_star(im, x, y, c, 5/7/9)` | Stars under 10 px. A pen star that small turns to mush |
| `ease pop span(f, a, b)`, `lit dim mix` | Timing and shade colours |
| `save(folder, id, kind, draw)` | PNG; for moving kinds also `.png.mcmeta` and `.gif`. Stops if less than 8% of the picture moves |
| `sheet(items, out, title)` | Before / after with name, kind, one line, real sizes 32 and 16; `.gif` too if anything moves |

Frames: **Extra** thin bevelled rim. **Passive** the same rim with a notch top and bottom. **Unique** double rim, white studs, a light running round. **Ultimate** gold rim with corner claws and four gems in the follower's colour.

## What went wrong while making the samples
- A figure in the middle hides whatever is above it. Put the follower low on one side (x about 9, feet at 28, or 33 to 35 for a bust) and the power on the other.
- Light over a face washes it out: `bake()` first, then paste the follower.
- Purple hair on a purple sky disappears. Give `sky` another colour or put a pale moon behind.
- White on white becomes a blob. Give flying pieces a second colour. Keep a full flash to one or two frames.
- Look at all 16 frames enlarged, then at real size, before you call it done.
- Two followers need their own drawing on top of the kit: Fenrir if he is shown on four legs (`wolf` is a head on a human body), and the Clockwork Golem (`helm` is the nearest head).
