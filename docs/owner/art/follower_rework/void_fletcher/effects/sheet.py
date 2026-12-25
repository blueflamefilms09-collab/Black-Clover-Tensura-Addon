"""python3 -B sheet.py effect.py out.png [draft]   The shared tool's effect sheet (_tool/preview.py, imported, not changed) plus two things it lacks: grey target dummies (FOES in the effect file) and a follower
who may move or vanish (place(t) = blocks along +z, or None). Dummies are not part of the effect and not in the quad count."""
import math, os, sys
HERE = os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."); sys.path.insert(0, HERE); from figure import P, Fletcher, drawn
import numpy as np
def dummy(v, at):
    for (w, h, d), y in (((.25, .75, .25), .375), ((.5, .75, .25), 1.125), ((.5, .5, .5), 1.75)):
        c = P.V(at) + (0, y, 0); H = P.V(w, h, d) / 2
        for i in range(3):
            for s in (1, -1):
                n = np.zeros(3); n[i] = s; a, b = np.zeros(3), np.zeros(3); a[(i + 1) % 3] = H[(i + 1) % 3]; b[(i + 2) % 3] = H[(i + 2) % 3]; o = c + n * H
                v.quad(P.V([o - a - b, o + a - b, o + a + b, o - a + b]), None, None, .55 + .45 * max(0, n @ P.SUN), colors=np.tile(P.V(128, 132, 142, 255) * (v.light, v.light, v.light, 1), (4, 1)))
def main(path, out, draft=""):
    e, rest, aim = P.load(path), Fletcher(os.path.join(HERE, "after.json")), drawn(); peaks = [(max(P.build(e, t, r * P.unit((math.sin(a), h, math.cos(a))) + (0, 0, P.V(getattr(e, "CENTER", (0, 1, 0)))[2])).count() for r in (6, 20) for h in (.15, .9) for a in (0, 1.6, 3.1, 4.7)), t) for t in (e.MOMENTS if draft else range(e.DURATION + 1))]
    tiles = []
    for name, scene in (("dusk", P.DUSK), ("daylight", P.DAY))[-1 if draft else 0:]:
        for t in e.MOMENTS:
            v = P.View(620, 500, e.YAW, 12, e.SIZE, e.CENTER, scene); at = e.place(t) if hasattr(e, "place") else 0.; shot = hasattr(e, "drawn") and e.drawn(t)
            if at is not None: draw_at(aim if shot else rest, v, e.pose(t), P.V(0, 0, at), aim.yaw if shot else 0.)
            for q in getattr(e, "FOES", ()): dummy(v, q)
            P.build(e, t, v.eye).draw(v); tiles.append((f"tick {t} of {e.DURATION}, {name}", v.image()))
    n, t = max(peaks); assert n <= 300, f"{n} quads at tick {t}, over our own limit of 300"
    P.sheet(tiles, len(e.MOMENTS), e.__doc__.strip().split("\n")[0], f"Peak {n} quads (tick {t}), our limit 300, the engine's {P.MAX_QUADS}." + (" Grey figures: target dummies." if hasattr(e, "FOES") else "")).save(out); print(out, "peak", n, "at tick", t)
def draw_at(f, v, pose, shift, yaw):
    """the same follower, `shift` further on and turned by `yaw`: the camera is moved the other way"""
    keep = v.eye, v.right, v.up, v.f; R = P.V([[math.cos(yaw), 0, math.sin(yaw)], [0, 1, 0], [-math.sin(yaw), 0, math.cos(yaw)]]); v.eye, v.right, v.up, v.f = R @ (v.eye - shift), R @ v.right, R @ v.up, R @ v.f; f.draw(v, pose); v.eye, v.right, v.up, v.f = keep
if __name__ == "__main__": main(*sys.argv[1:])
