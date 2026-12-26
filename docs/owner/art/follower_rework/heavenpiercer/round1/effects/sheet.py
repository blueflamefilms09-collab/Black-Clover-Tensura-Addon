"""python3 -B sheet.py [draft]  -> ../fx_breach_of_heaven.png and .gif. The shared tool's effect drawing (_tool/preview.py, imported, not changed) with the bow drawn by stages and the archer turned so that the shot goes along +z."""
import math, os, sys
FX = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(FX, "..", "source"))
from figure import *
e = P.load(os.path.join(FX, "breach_of_heaven.py")); STAGES = {s: drawn(s) for s in ("", "_pull1", "_pull2", "_pull3")}
def dummy(v, at):
    for (w, h, d), y in (((.25, .75, .25), .375), ((.5, .75, .25), 1.125), ((.5, .5, .5), 1.75)):
        c, H = V(at) + (0, y, 0), V(w, h, d) / 2
        for i in range(3):
            for s in (1, -1): n, a, b = np.zeros(3), np.zeros(3), np.zeros(3); n[i] = s; a[(i + 1) % 3] = H[(i + 1) % 3]; b[(i + 2) % 3] = H[(i + 2) % 3]; o = c + n * H; v.quad(V([o - a - b, o + a - b, o + a + b, o - a + b]), None, None, .55 + .45 * max(0, n @ P.SUN), colors=np.tile(V(128, 132, 142, 255) * (v.light, v.light, v.light, 1), (4, 1)))
def shot(t, w, h, scene, size=e.SIZE, c=e.CENTER, yaw=e.YAW):
    v = P.View(w, h, yaw, e.PITCH, size, c, scene); f = STAGES["_pull1" if t < 3 else "_pull2" if t < 6 else "_pull3" if t < e.LOOSE else ""]; dummy(v, (0, 0, 13.6)); g = f.yaw; keep = v.eye, v.right, v.up, v.f
    R = V([[math.cos(g), 0, math.sin(g)], [0, 1, 0], [-math.sin(g), 0, math.cos(g)]]); s = V(R.T @ f.line[0]) * (1, 0, 0); v.eye, v.right, v.up, v.f = R @ (v.eye + s), R @ v.right, R @ v.up, R @ v.f; f.draw(v); v.eye, v.right, v.up, v.f = keep; P.build(e, t, v.eye).draw(v); return v.image()
if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else os.path.join(FX, "..")
    n, at = max((P.build(e, t, V(0, 2, 8) + r * P.unit((math.sin(a), h, math.cos(a)))).count(), t) for t in range(e.DURATION + 1) for r in (9, 22) for h in (.12, .9) for a in np.arange(0, 6.2, .785)); assert n <= 300, f"{n} quads at tick {t}: over 300"
    print("peak", n, "at tick", at); w, h = 960, 470; tiles = [(f"tick {t} of {e.DURATION}, {name}", shot(t, w, h, sc)) for t in e.MOMENTS for name, sc in (("dusk", P.DUSK), ("daylight", P.DAY))]
    P.sheet(tiles, 2, e.__doc__, f"Peak {n} quads (tick {at}); our limit is 300. Every tick checked from 32 sides. Grey figure: a target dummy.").save(os.path.join(out, "fx_breach_of_heaven.png"))
    if "draft" not in sys.argv: G = [shot(t, 760, 372, P.DUSK).quantize(96, dither=Image.Dither.NONE) for t in range(0, e.DURATION + 1, 2)]; G[0].save(os.path.join(out, "fx_breach_of_heaven.gif"), save_all=True, append_images=G[1:], duration=100, loop=0)
