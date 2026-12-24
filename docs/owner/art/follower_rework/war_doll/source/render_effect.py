"""Like `preview.py effect`, but each moment has its own camera (VIEWS) and there is a third row from behind (BACK). Drawing, budget check and labels come from the shared tool.
python3 -B render_effect.py ../effects/<move>.py ../renders/<move>.png"""
import os, sys
sys.dont_write_bytecode = True; from doll import p, H, follower
from math import sin, cos
e, f, tiles = p.load(sys.argv[1]), {}, []
hide = getattr(e, "HIDE", lambda t: ())                       # worn parts the move has taken off her: they are not drawn a second time
for t in e.MOMENTS: f.setdefault(hide(t), follower(0, hide(t))[0]).pose = {}                                                   # the moves pose her themselves
S = 3 if len(sys.argv) > 3 else 1                              # a third argument: quick look, coarse count
# every tick, from 12 places at two heights round the middle of the effect
c = p.V(e.VIEWS[1][3]); peak, when = max((p.build(e, t, c + 9 * p.unit((sin(a), h, cos(a)))).count(), t) for t in range(0, e.DURATION + 1, S) for a in [k * p.math.tau / (12 // S) for k in range(12 // S)] for h in (.1, .7))
for row, scene in (("dusk", p.DUSK), ("daylight", p.DAY), ("from behind, dusk", p.DUSK))[::2 if S > 1 else 1]:
    for t, cam in zip(e.MOMENTS, e.VIEWS):
        yaw, pitch, size, mid = e.BACK if "behind" in row else cam; v = p.View(620, 460, yaw, pitch, size, mid, scene); f[hide(t)].draw(v, e.pose(t)); p.build(e, t, v.eye).draw(v); tiles.append((f"tick {t} of {e.DURATION}, {row}  ({size:g} blocks wide)", v.image()))
p.sheet(tiles, 3, e.__doc__.strip(), f"Peak {peak} quads (tick {when}) of {p.MAX_QUADS}. She stands still in the picture; the camera differs per moment. Parts the move takes off her are not drawn on her.").save(sys.argv[2]); print(sys.argv[2], peak, when)
