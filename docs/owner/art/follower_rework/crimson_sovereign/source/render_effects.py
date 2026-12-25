"""Sheets of the effects, drawn with the shared tool, plus the quad check from 16 sides at every tick. Run: python3 -B render_effects.py [name ...]
The only thing added to the tool: an effect may say where the follower stands (body(t)), because Gravewalk moves him."""
import math, os, sys
import numpy as np
HERE = os.path.dirname(os.path.abspath(__file__)); FX = os.path.join(HERE, "..", "effects"); sys.dont_write_bytecode = True; sys.path[:0] = [os.path.join(HERE, "..", "..", "_tool"), FX]; import preview as P
f = P.Follower(os.path.join(HERE, "after.json")); home = f.parts      # the ground is tinted back in: in these wide pictures the tool's fog would swallow it
for n in sys.argv[1:] or ("court_of_blades", "gravewalk", "falling_decree", "sword_rain"):
    e = P.load(os.path.join(FX, n + ".py")); far = e.SIZE * 1.4
    peak, at = max((P.build(e, t, P.V(e.CENTER) + far * P.unit((math.sin(k * math.tau / 8), h, math.cos(k * math.tau / 8)))).count(), t) for t in range(e.DURATION + 1) for k in range(8) for h in (.15, .8))
    print(n, "peak", peak, "at tick", at, "last tick", P.build(e, e.DURATION, P.V(0, 3, far)).count()); tiles = []
    for name, scene in (("dusk", P.DUSK), ("daylight", P.DAY)):
        for t in e.MOMENTS:
            v = P.View(620, 480, e.YAW, 12, e.SIZE, e.CENTER, scene); g = np.isfinite(v.z); v.rgb[g] = v.rgb[g] * .45 + P.V(scene["ground"]) * .55; off = e.body(t) if hasattr(e, "body") else P.V(getattr(e, "STAND", (0, 0, 0))); pose = {**f.pose, **e.pose(t)}
            moved = []
            for limb, pts, uv, tex, mode in home:                # turn the limb first, then move the whole man
                r = list(pose.get(limb, (0, 0, 0)))
                if any(r):
                    if limb.endswith("_l"): r[1], r[2] = -r[1], -r[2]
                    pv = P.V(P.PIVOT[limb]) * (1, 1, -1) / 16; pts = (pts - pv) @ P.turn(r).T + pv
                moved.append((limb, pts + off, uv, tex, mode))
            f.parts = moved; f.draw(v, {k: (0, 0, 0) for k in P.PIVOT}); P.build(e, t, v.eye).draw(v); tiles.append((f"tick {t} of {e.DURATION}, {name}", v.image()))
    f.parts = home; P.sheet(tiles, 3, e.__doc__.strip().split("\n")[0], f"Peak {peak} quads of {e.LIMIT} (our limit), checked at every tick from 16 sides.").save(os.path.join(HERE, "..", f"effect_{n}.png")); assert peak <= e.LIMIT, (n, peak)
