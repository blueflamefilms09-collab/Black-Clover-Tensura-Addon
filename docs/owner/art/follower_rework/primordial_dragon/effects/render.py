"""Sheet and gif of The First Fire with the dragon's own movement.  python3 -B render.py [budget | sheet | gif | strip t t t out.png]"""
import math, os, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path[:0] = [os.path.join(HERE, "..", "source"), HERE]
import sheet as S, the_first_fire as E
import numpy as np
from PIL import Image, ImageDraw
P = S.P; A = S.Dragon(os.path.join(HERE, "..", "source", "a.json")); OUT = os.path.join(HERE, "..")
def count(t): return max(P.build(E, t, 14 * P.unit((math.sin(a), h, math.cos(a)))).count() for a in [math.tau * k / 6 + .3 for k in range(6)] for h in (.1, .6))
def foe(v, z):
    for y0, y1, w in ((0, .75, .24), (.75, 1.5, .38), (1.5, 2, .25)):
        m = P.Fx(v.eye); m.box((0, (y0 + y1) / 2, z), (w, 0, 0), (0, (y1 - y0) / 2, 0), (0, 0, .2), 0xFF6A707C)
        for _, p, c in m.quads: v.quad(p, None, None, v.light, colors=c)
def frame(t, size, yaw, pitch, across, c, scene): v = P.View(*size, yaw, pitch, across, c, scene); foe(v, 14.8); A.draw(v, E.pose(t), E.turns(t)); P.build(E, t, v.eye).draw(v); return v.image()
CAM = lambda t: (E.YAW, 11, E.SIZE, E.CENTER)
if __name__ == "__main__":
    what = sys.argv[1]
    if what == "budget": q = [count(t) for t in range(E.DURATION + 1)]; print("peak", max(q), "at", q.index(max(q)), q)
    if what == "strip": ims = [frame(float(t), (640, 400), *CAM(0), P.DUSK) for t in sys.argv[2:-1]]; o = Image.new("RGB", (1280, 400 * -(-len(ims) // 2))); [o.paste(i, (k % 2 * 640, k // 2 * 400)) for k, i in enumerate(ims)]; o.save(sys.argv[-1])
    if what == "sheet":
        q = [count(t) for t in range(E.DURATION + 1)]; assert max(q) <= 300, max(q); tiles = []
        for name, sc in (("dusk", P.DUSK), ("daylight", P.DAY)):
            for t, y, p, a, c in ((20, -28, 8, 10, (0, 3.2, -1)), (47, 56, 12, 19, (0, 2.7, 6.2)), (64, 56, 12, 19, (0, 2.7, 6.2))): tiles.append((f"tick {t} of {E.DURATION}, {name}", frame(t, (620, 470), y, p, a, c, sc)))
        P.sheet(tiles, 3, E.__doc__, f"Peak {max(q)} quads at tick {q.index(max(q))} (limit 300), counted on every tick from 12 sides. The grey figure is a stand-in foe.").save(os.path.join(OUT, "fx_the_first_fire.png"))
    if what == "gif":
        fr = []
        for t in range(0, E.DURATION + 1, 2):
            k = E.smooth((t - 16) / 14); lerp = lambda a, b: a + (b - a) * k; i = frame(t, (640, 400), lerp(-20, 56), lerp(8, 12), lerp(10.5, 19), (0, lerp(3.2, 2.7), lerp(-.5, 6.2)), P.DUSK); d = ImageDraw.Draw(i); d.text((9, 381), "OFFLINE RENDER, not a picture from the game", (225, 225, 235), P.font(12)); fr.append(i.quantize(128, dither=0))
        fr[0].save(os.path.join(OUT, "fx_the_first_fire.gif"), save_all=True, append_images=fr[1:], duration=100, loop=0); print(len(fr), "frames", os.path.getsize(os.path.join(OUT, "fx_the_first_fire.gif")) // 1024, "KB")
