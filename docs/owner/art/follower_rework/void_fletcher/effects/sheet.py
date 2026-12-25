"""python3 -B sheet.py effect.py out.png follower.json [draft]   The shared tool's effect sheet (_tool/preview.py, imported, not changed) plus two things it lacks: grey target dummies (FOES in the effect file) and a follower
who may move or vanish (place(t) = blocks along +z, or None). Dummies are not part of the effect and not in the quad count."""
import math, os, sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "_tool")); import preview as P
import numpy as np
def dummy(v, at):
    for (w, h, d), y in (((.25, .75, .25), .375), ((.5, .75, .25), 1.125), ((.5, .5, .5), 1.75)):
        c = P.V(at) + (0, y, 0); H = P.V(w, h, d) / 2
        for i in range(3):
            for s in (1, -1):
                n = np.zeros(3); n[i] = s; a, b = np.zeros(3), np.zeros(3); a[(i + 1) % 3] = H[(i + 1) % 3]; b[(i + 2) % 3] = H[(i + 2) % 3]; o = c + n * H
                v.quad(P.V([o - a - b, o + a - b, o + a + b, o - a + b]), None, None, .55 + .45 * max(0, n @ P.SUN), colors=np.tile(P.V(128, 132, 142, 255) * (v.light, v.light, v.light, 1), (4, 1)))
def main(path, out, spec, draft=""):
    e, f = P.load(path), P.Follower(spec); home = f.parts; peaks = [(max(P.build(e, t, r * P.unit((math.sin(a), h, math.cos(a))) + (0, 0, P.V(getattr(e, "CENTER", (0, 1, 0)))[2])).count() for r in (6, 20) for h in (.15, .9) for a in (0, 1.6, 3.1, 4.7)), t) for t in (e.MOMENTS if draft else range(e.DURATION + 1))]
    tiles = []
    for name, scene in (("dusk", P.DUSK), ("daylight", P.DAY))[-1 if draft else 0:]:
        for t in e.MOMENTS:
            v = P.View(520, 440, e.YAW, 12, e.SIZE, e.CENTER, scene); at = e.place(t) if hasattr(e, "place") else 0.
            if at is not None: f.parts = [(n, p, *r) for n, p, *r in home]; eye = v.eye; shift = P.V(0, 0, at); draw_at(f, v, e.pose(t), shift)
            for q in getattr(e, "FOES", ()): dummy(v, q)
            P.build(e, t, v.eye).draw(v); tiles.append((f"tick {t} of {e.DURATION}, {name}", v.image()))
    n, t = max(peaks); P.sheet(tiles, len(e.MOMENTS), e.__doc__.strip().split("\n")[0], f"Peak {n} quads of {P.MAX_QUADS} (tick {t}). Grey figures: target dummies." if hasattr(e, "FOES") else f"Peak {n} quads of {P.MAX_QUADS} (tick {t}).").save(out); print(out, "peak", n, "at tick", t)
def draw_at(f, v, pose, shift):
    """the same follower, `shift` further on: the camera is moved the other way"""
    eye = v.eye; v.eye = eye - shift; f.draw(v, pose); v.eye = eye
if __name__ == "__main__": main(*sys.argv[1:])
