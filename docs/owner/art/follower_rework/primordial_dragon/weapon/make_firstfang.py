"""Firstfang, second version: a one-handed sabre carved from one dragon fang. Built with the relics' weapon maker (tools/weaponkit) and written out through a real Blender mesh, saved as firstfang.blend.
WEAPONKIT=<tools/weaponkit> KATANA_TOOLS=<follower_rework/weapons/katanas/tools> <python with bpy, numpy, pillow, numba> -B make_firstfang.py"""
import math, os, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path[:0] = [os.environ["WEAPONKIT"], os.environ["KATANA_TOOLS"]]
import build_katanas as BK
from arms import *
IVORY = pal("B07C3E", "E8CC90", "FFEDC0", "FFF8E0"); GOLD_ = pal("C08428", "F0B040", "FFD66A", "FFF0AE"); SCALE = pal("17122A", "3B2A60", "6A4CA0", "8D6FD0")
EMBER, VIOLET = "FF8A22", "9A5CFF"; TOP = 150

def carve(a, g, R):
    """what is painted on the fang: black-violet scales that let go of the ivory, an ember line behind the edge, three carved runes with violet light"""
    h, n = a.shape[:2]
    lit = a[..., 3] > 0; g[lit, :3] = a[lit][:, :3]; g[lit, 3] = 105                                                                    # old ivory that holds a little light, so its flat never goes brown
    for c in range(n):
        for r in range(h):
            u, v = c / n, r / h; d = u + .10 * math.sin(v * 9) + .05 * ((c // 3 + r // 2) % 2)
            if d < .24 and v > .12: a[r, c, :3] = rgb(("3B2A60", "6A4CA0", "241A3C")[(c + (r // 3 % 2) * 2) % 4 % 3]); g[r, c] = [*rgb("4A3580"), 60]
            elif d < .27 and v > .12: a[r, c, :3] = rgb("FCC850"); g[r, c] = [*rgb("FFB040"), 90]
            if r in (0, 1) and u < .97: a[r, c, :3] = rgb(("FFF2C0", "FFB040")[r]); g[r, c] = [*rgb(EMBER), (200, 120)[r]]                 # the ember-lit edge
    for k in range(3):                                                       # carved signs, two pixels a stroke, broad enough to read from three blocks away
        c0 = int(n * (.33 + .16 * k)); m = int(h * .5)
        for dc, dr in (((0, 0), (1, -1), (2, -2), (3, -1), (4, 0), (3, 1), (2, 2), (1, 1)), ((0, -2), (1, -1), (2, 0), (3, 1), (4, 2), (3, -1), (4, -2)))[k % 2]:
            for y in (0, 1):
                for x in (0, 1): a[m + dr * 2 + y, c0 + dc * 2 + x, :3] = rgb("7A46D8"); g[m + dr * 2 + y, c0 + dc * 2 + x] = [*rgb(VIOLET), 200]

def firstfang():
    w = Weapon(715); w.mote_scale = .9; way_ = [(0, 40), (-1.6, 64), (-1.0, 90), (3.4, 116), (11, 138), (18, TOP)]
    w.blade(way_, pts((0, 9.5), (.22, 12), (.6, 9), (.86, 4.4), (1, 0)), pts((0, 8.5), (.25, 9), (.6, 6), (.86, 2.8), (1, 0)), pal=IVORY, edge="a", hamon=0, th=4.2, seg=20, glow=EMBER, aura="B03C08", lore=carve,
            motes=4, mote=ico("flame", "FF9A30"))
    for y, x, s in ((64, 7.6, 13), (82, 7.6, 11), (99, 8, 8.5)): curve(w, [(x - 2, y - 2), (x + s * .6, y + 2), (x + s, y + s)], s * .36, GOLD_, "horn", None, 2.2, 5, part="barb")            # three gold barbs down the back
    # the guard: a dragon's claw of gold that grips the root of the fang, front and back
    for z in (4.0, -4.0):
        for x0, x1, y1 in ((-6, -9, 58), (0, 0, 64), (6, 8.4, 57)): curve(w, [(x0 * .8, 37), (x1 * 1.15, (37 + y1) / 2), (x1 * .75, y1)], 2.5, GOLD_, "horn", None, 1.8, 6, z=z, part="claw")
    curve(w, [(2, 37), (10, 36), (15, 40), (16, 48)], 3.0, GOLD_, "horn", None, 3.2, 9, part="guard"); curve(w, [(-2, 37), (-10, 36), (-16, 31), (-17, 23)], 3.0, GOLD_, "horn", None, 3.2, 9, part="guard")
    w.band(34, 6, 18, M("DC9A30"), d=10); w.gem(37, 7.6, VIOLET, "F0E0FF")
    w.grip(8, 34, 8.4, ("8D6FD0", "43306E"), ("17122A", "3B2A60", "6A4CA0")); w.band(5, 4, 10.5, M("DC9A30"), d=8.5)
    ring(w, 0, -2, 6.4, GOLD_, 2.0, None, 2.8, -60, 215, seg=16); w.gem(-2, 5, EMBER, "FFF6DA")               # the broken moon is the pommel, an ember in it
    return w

def out(w, idn="firstfang", grip_y=21., px=.62):
    """the katana maker's Blender step, then our own header: grip point, light"""
    w.S = dict(id=idn, blocks=1., scale=1., place=(0, 0, 0), pulse="0.12 0.55 1.0"); BK.OUT = HERE; BK.L = 100; BK.spine = lambda y: y; w.S["blocks"] = 85 * px; w.glow[w.glow[..., 3] == 0] = 0
    BK.to_blender(w); p = os.path.join(HERE, idn + ".txt"); L = open(p).read().split("\n"); q = [l for l in L if l.startswith("qn")]; ys = [float(l.split()[k]) for l in q for k in (3, 11, 19, 27)]; lo, hi = min(ys), max(ys)
    share = (grip_y * px - lo) / (hi - lo); keep = [l for l in L if l and not l.startswith(("place", "grip", "gripxyz", "#"))]
    open(p, "w").write("\n".join(["# PREVIEW, not in the mod: make_firstfang.py (weaponkit + Blender %s)" % BK.bpy.app.version_string, "grip %.4f" % share, *keep]) + "\n"); print("quads", len(w.q), "grip share %.4f" % share, "size", hi - lo)

if __name__ == "__main__": out(firstfang())
