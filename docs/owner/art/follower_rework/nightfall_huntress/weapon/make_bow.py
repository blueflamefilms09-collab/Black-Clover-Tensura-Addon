"""Umbral Crescent, the Nightfall Huntress' bow (PREVIEW, nothing goes into src/). Modelled in Blender as a Python module (bpy), not by hand in the Blender window.
  <python with bpy, numpy, pillow> -B make_bow.py        writes everything next to this file
The mesh helpers, pixel skins, string, arrow and export are those of ../../_archers/make_bows.py (read, not changed); the bow itself is new.
Mesh space: y along the bow, +x = AWAY from the archer. The middle of the fist, of the grip and of the arrow is 0 0 0.
The bow is one crescent moon from tip to tip: its outer rim runs in front of the knuckles, its inner rim is the grip, open star lattice between them, the string ends in the two horns of the moon."""
import importlib.util, math, os, shutil, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__))
spec = importlib.util.spec_from_file_location("bows", os.path.join(HERE, "..", "..", "_archers", "make_bows.py")); m = importlib.util.module_from_spec(spec); spec.loader.exec_module(m)
from mathutils import Vector
K, bl, np, V = m.K, m.bl, m.np, Vector; ID = "umbral_crescent"
K["AURA"]["moon"] = (255, 226, 150); m.NOCK, m.EYE = 34.0, 14.0
INNER = [(1.4, 7.6), (2.8, 13), (2.2, 19), (-.6, 25.4), (-4.4, 31), (-8.6, 35.6)]; OUTER = [(13.9, 3.6), (13.0, 10), (10.6, 17.6), (6.0, 25.6), (-.6, 32.2), (-9.4, 37.4)]

def rib(a, b, w, z, mat, s, name="lattice"):
    a, b = V((*a, 0)), V((*b, 0)); d = b - a; return m.lay(m.box(name, (0, 0, 0), (w, d.length, z), mat), s, math.degrees(math.atan2(d.x, d.y)), (a + b) / 2)
def star(c, h, w, r, mat, s):
    """a four-pointed star, flat in the plane of the bow"""
    for l, ax in ((h, (0, 1, 0)), (w, (1, 0, 0))): m.up(m.stone("star", (*c, 0), r, l, mat, axis=ax), s)

def bow():
    gilt = m.temper("gilt", ("8a5216", "d99632", "e6a63e", "fff4c4", "ffcc60", "fffbe8"), .55, line=.62, wave=0.); night = m.temper("night", ("0f0b18", "221a38", "2b2244", "c08c38", "e8bc60", "fbe2a0"), 0., line=.80, wave=0.)
    gold = m.metal("gold", ("7a4a18", "b4782a", "e4a83e", "ffcf68", "fff0b4")); lit = m.material("lit", ("ffe49a", "fff0c0", "fffae4", "ffffff", "ffffff"), lambda P, n, d, s: .8 * (d > .9), glow=.8, edge=0)
    wrap = m.material("wrap", ("120e1a", "1e1829", "2d2440", "453960", "e0ac4c"), lambda P, n, d, s: np.where((np.floor(P[..., 1] + P[..., 2] + 20) % 5) < 1, 1.6, -.3), edge=0, grain=.5)
    tail = m.material("tail", ("1a1428", "2b2244", "57487c", "f8d684"), chart=m.ramp_chart((.3, .6, .85)))
    inner, outer = (bl.smooth_path([(x, y, 0) for x, y in p], 2) for p in (INNER, OUTER)); swell = lambda t: 6.6 + 1.8 * math.sin(math.pi * min(1, t * 1.25)) - 5.9 * max(0, t - .45) / .55
    for s in (1, -1):
        m.mirrored(m.edge("moon", outer, gilt, swell, lambda t: 4.2 - 2.9 * t), outer, s)                                   # the outer body of the moon, sharp and lit towards the foe
        m.mirrored(m.edge("inner", inner, night, lambda t: 4.4 - 2.9 * t, lambda t: 5.0 - 3.4 * t, flip=True), inner, s)      # the dark inner rim with a gold line on the archer's side
        for a, b, w in (((3.4, 10.4), (10.6, 7.6), 1.2), ((3.8, 18.0), (8.2, 19.6), 1.1), ((1.8, 23.6), (5.0, 24.2), 1.0)): rib(a, b, w, 2.2, gold, s)       # the arches of the lattice
        star((6.7, 13.6), 4.2, 3.6, 1.0, gold, s); star((4.6, 21.4), 2.2, 2.0, .7, gold, s)
        for y, x, L in ((8.0, 16.2, 4.6), (13.4, 15.6, 3.4)): m.up(m.tag(bl.plate("thorn", [(x - 2.4, y - 1.6), (x + .4 * L, y + L), (x - 2.8, y + 1.8)], -.8, .8, gold, part="thorn"), (0, 1, 0)), s)      # barbs, as on the card
        m.up(m.box("nock", (m.STRING - .2, m.NOCK + .4, 0), (3.0, 1.8, 2.8), gold), s)
        m.box("horn", (1.1, m.HORN * s, 0), (6.6, 2.0, 5.0), gold); m.box("cap", (1.2, (m.HORN - 1.5) * s, 0), (4.9, .9, 4.8), wrap)
        rim = [V((p.x + 2.6 * (1 - i / 10), p.y * s, 0)) for i, p in enumerate(outer)]; m.aura_path("rim_aura", rim[::2], .3, 4.6, "moon", .42, sides=("-",) if s > 0 else ("+",), role="limb"); m.orbit(3 if s > 0 else 4, s, (-7.0, 35.5), lit, r=4.6, n=2, size=.7)
    m.grip(wrap, gold); m.eye(gold, 3.5, 1.5, 2.6, n=8); m.eye(lit, 2.6, .5, 1.2, n=8)                                      # the eclipse: a ring round the arrow in the middle of the outer rim
    for z in (1, -1): m.stone("bead", (14.2, 0, 4.7 * z), 1.1, 1.9, lit, axis=(0, 1, 0))
    for i in range(4): m.box("chain", (-1.5, -10.6 - 1.9 * i, 0), (1.3, 1.9, .5) if i % 2 else (.5, 1.9, 1.3), gold)            # the small moon on a chain under the hand
    moon = [(1.1, 2.6), (-.9, 1.9), (-1.9, 0), (-.9, -1.9), (1.1, -2.6), (.1, -1.1), (-.2, 0), (.1, 1.1)]
    m.tag(bl.plate("charm", [(x - 1.6, y - 20.0) for x, y in moon], -.6, .6, gold, part="charm"))
    m.halo("eclipse_halo", (14, 0, 0), 7.5, "moon", .4, planes="x"); m.string_and_arrow(lit, lit, tail, "moon")
    pull = lambda f: m.pull(f, 5.6, 34.0); return m.done("FFFFFF 0.05 0.45 0.80", 0) | dict(stages={"_nock": pull(0.), "_full": pull(1.), "_pull1": pull(.4), "_pull2": pull(.75), "_pull3": pull(1.)})

if __name__ == "__main__":
    K["DESIGNS"][ID] = bow; K["build"](ID)
    for d in ("mesh", "model"):
        for f in os.listdir(os.path.join(m.TMP, d)):
            shutil.copy(os.path.join(m.TMP, d, f), HERE); p = os.path.join(HERE, f)
            if f.endswith(".txt"): t = open(p).read(); open(p, "w").write(t.replace("_archers/make_bows.py", "nightfall_huntress/weapon/make_bow.py"))
    shutil.rmtree(m.TMP)
