"""What the six SSSR icon scripts share on top of the kit: light, cloth, clouds, lightning, corners, export and a picture of all frames.
Every <card>/make_icons.py of these six uses it, except the harpooner's own finished drawings."""
import os, sys; sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "_kit"))
from icon_kit import *


def at(x, y, a, k=1): return lambda v, u=0: (x + (sin(a) * v + cos(a) * u) * k, y + (cos(a) * v - sin(a) * u) * k)      # v along the angle (0 = down, pi/2 = right), u across
def bez(a, b, c, n=14): return [((1 - u) ** 2 * a[0] + 2 * u * (1 - u) * b[0] + u * u * c[0], (1 - u) ** 2 * a[1] + 2 * u * (1 - u) * b[1] + u * u * c[1]) for u in (i / n for i in range(n + 1))]
def band(p, pts, w0, w1, c): n = len(pts) - 1; [p.line([pts[i], pts[i + 1]], c, w0 + (w1 - w0) * i / n) for i in range(n)]      # a line that gets thinner or thicker
def glow(s, x, y, r, c, k=1): c = tuple(int(v * k) for v in c); s.e.ellipse((x - r, y - r, x + r, y + r), fill=c)
def dots(s, pts, c): d = ImageDraw.Draw(s.im); [d.point((round(x), round(y)), fill=c + (255,)) for x, y in pts if 3 < x < 28 and 3 < y < 28]
def layer(*pens): im = Image.new("RGBA", (32, 32)); [im.alpha_composite(shrink(p.im)) for p in pens]; return im
def sky(kind, rim, f, hi, lo, mid=(16, 14), R=19):       # banded light round a point
    s = Scene(kind, rim, f); q = s.im.load()
    for y in range(32):
        for x in range(32): q[x, y] = mix(hi, lo, hypot(x + .5 - mid[0], y + .5 - mid[1]) // 2 * 2 / R) + (255,)
    return s
def finish(s, metal):                                    # a small metal corner on Extra and Unique; the Ultimate has its own claws
    im = s.done()
    if s.kind != "Ultimate":
        d = ImageDraw.Draw(im)
        for sx in (0, 1):
            for sy in (0, 1): [d.point((31 - a if sx else a, 31 - b if sy else b), fill=c) for a, b, c in ((1, 1, W), (2, 1, metal), (1, 2, metal), (2, 2, lit(metal, .5)), (3, 1, dim(metal)), (1, 3, dim(metal)), (3, 2, metal), (2, 3, metal), (3, 3, K))]
    return im
def puffs(p, pts, cs):                                   # soft round volume: all balls dark, then lighter and higher, so they melt into one body
    for c, k, o in zip(cs, (1, .8, .5), (0, .16, .4)): [p.oval(x - r * o * .6, y - r * o, r * k, c) for x, y, r in pts]
def spark(p, pts, w=2.4, c=(126, 160, 255), core=W): p.line(pts, c, w); p.line(pts, core, w * .5)      # one channel of lightning
def poly(p, x, y, pts, c): p.poly([(x + a, y + b) for a, b in pts], c)
def frames_page(done, path, z=2):                        # working picture: every frame of every icon, one row each
    im = Image.new("RGB", (16 * (32 * z + 2), len(done) * (32 * z + 2)), (20, 22, 32)); [im.paste(v.resize((32 * z, 32 * z), 0), (i * (32 * z + 2), r * (32 * z + 2))) for r, d in enumerate(done) for i, v in enumerate(d[4])]; im.save(path)
def run(here, icons, title, steps=(1, 5, 8, 12)):
    """usage of every make_icons.py: python make_icons.py [out dir]  (with an out dir also frames.png, all frames)"""
    out = sys.argv[1] if len(sys.argv) > 1 else here; done = []
    for sid, name, kind, line, fn in icons: fr = save(out, sid, kind, fn); done.append((sid, name, kind, line, fr)); print(sid, kind, len(fr), f"{moves(fr):.0%} moves" if len(fr) > 1 else "")
    sheet(done, os.path.join(out, "sheet"), title + " icons (scripted pixel art, preview only)", steps=steps)
    if out != here: frames_page(done, os.path.join(out, "frames.png"))
