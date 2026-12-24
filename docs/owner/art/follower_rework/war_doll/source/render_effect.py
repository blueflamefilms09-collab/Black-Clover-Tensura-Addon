"""Like `preview.py effect`, but each moment has its own camera (VIEWS) and there is a third row from behind (BACK). Drawing, budget check and labels come from the shared tool.
python3 -B render_effect.py ../effects/<move>.py ../renders/<move>.png"""
import os, sys
H = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(H, "..", "..", "_tool")); import preview as p
from math import sin, cos
e, f, tiles = p.load(sys.argv[1]), p.Follower(os.path.join(H, "look_after.json")), []
f.pose = {}                                                   # the moves pose her themselves
S = 4 if len(sys.argv) > 3 else 1                              # a third argument: quick look, coarse count
# every tick, from 12 places at two heights round the middle of the effect
c = p.V(e.VIEWS[1][3]); peak, when = max((p.build(e, t, c + 9 * p.unit((sin(a), h, cos(a)))).count(), t) for t in range(0, e.DURATION + 1, S) for a in [k * p.math.tau / (12 // S) for k in range(12 // S)] for h in (.1, .7))
for row, scene in (("dusk", p.DUSK), ("daylight", p.DAY), ("from behind, dusk", p.DUSK)):
    for t, cam in zip(e.MOMENTS, e.VIEWS):
        yaw, pitch, size, mid = e.BACK if "behind" in row else cam; v = p.View(620, 460, yaw, pitch, size, mid, scene); f.draw(v, e.pose(t)); p.build(e, t, v.eye).draw(v); tiles.append((f"tick {t} of {e.DURATION}, {row}  ({size:g} blocks wide)", v.image()))
p.sheet(tiles, 3, e.__doc__.strip(), f"Peak {peak} quads (tick {when}) of {p.MAX_QUADS}. She stands still in the picture; the camera differs per moment.").save(sys.argv[2]); print(sys.argv[2], peak, when)
