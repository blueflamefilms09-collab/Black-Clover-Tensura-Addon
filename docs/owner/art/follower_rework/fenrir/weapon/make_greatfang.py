"""Fenrir's big Brokenbond: a fang-sabre two blocks long. Same idea and colours as the relic (night-blue steel, ice edge, a wolf's head that holds the blade in its jaws, a snapped gold chain), only his follower holds it; the players' relic stays as it is.
PREVIEW source. Built with the relics' weapon maker (tools/weaponkit) and written out through a real Blender mesh (brokenbond_greatfang.blend).
WEAPONKIT=<tools/weaponkit> <python with bpy, numpy, pillow> -B make_greatfang.py      y runs from the pommel to the tip, -x is the cutting side, 1 = 1 pixel, 56 pixels = 1 block"""
import math, os, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "eclipse_queen", "source"))
import numpy as np
from kit_out import Weapon, glow_of, ico, mix, rgb, save, M
STEEL = ("141D3C", "223058", "33467C", "4D65A2", "7C96CE"); ICE = ("2E7FC0", "57B4E8", "93DCFF", "D6F5FF", "FFFFFF"); GOLD = ("7A4A12", "B97A22", "E2AE44", "FFD978"); FUR = ("1A2546", "33457A", "566CA6", "8DA2D0", "C6D4EE"); ROOT, TOP = 36, 113
#            y    edge   back  half thickness
LINE = np.array([(36, -6.5, 7.0, 2.7), (48, -9.5, 7.6, 2.7), (60, -13.0, 7.2, 2.7), (72, -15.6, 5.8, 2.6), (83, -16.0, 4.2, 2.4), (92, -14.0, 3.6, 2.1), (100, -9.6, 4.6, 1.7), (107, -3.4, 7.0, 1.2), (113, 6.4, 10.4, .35)], float)
def at(y):
    """edge, back, half thickness at a height: a Catmull-Rom line through LINE"""
    i = int(np.clip(np.searchsorted(LINE[:, 0], y) - 1, 0, len(LINE) - 2)); P = LINE[np.clip([i - 1, i, i + 1, i + 2], 0, len(LINE) - 1), 1:]; t = (y - LINE[i, 0]) / (LINE[i + 1, 0] - LINE[i, 0])
    return .5 * (2 * P[1] + (P[2] - P[0]) * t + (2 * P[0] - 5 * P[1] + 4 * P[2] - P[3]) * t * t + (3 * P[1] - P[0] - 3 * P[2] + P[3]) * t ** 3)
bevel = lambda y: min(7.2, (at(y)[1] - at(y)[0]) * .45)

def blade(w):
    """one flat drawing for both sides (so the pixels stand upright); the body has a ground bevel, a flat, a chamfer and a thick back"""
    X0, W, H = -18, 32, TOP - ROOT + 2; a, g = np.zeros((H, W, 4)), np.zeros((H, W, 4)); a[..., 3] = 255
    for r in range(H):
        y = min(TOP - .2, ROOT + r + .5); E, B, _ = at(y); bv = bevel(y)
        for c in range(W):
            x = X0 + c + .5; e, b = x - E, B - x; tooth = (0, 1.2, 2.2, 1.0, .2, -.6)[(r + (c // 9)) % 6] * min(1, bv / 6)            # the ice climbs into the steel in teeth
            if e < 1.3: v = ICE[4]
            elif e < bv * .5: v = ICE[3 if (r * 3 + c) % 7 == 0 else 2]
            elif e < bv: v = ICE[2 if (r + c * 2) % 5 == 0 else 1]
            elif e < bv + tooth: v = ICE[0]
            elif b < 1.2: v = STEEL[4 if r % 9 else 3]
            elif b < 2.4: v = STEEL[2]
            else: k = (e - bv) / max(1, B - E - bv); v = STEEL[0 if .42 < k < .56 and r < 58 else 3 if .56 <= k < .66 and r < 58 else 2 if k < .3 + .1 * ((r // 4) % 2) else 1]        # a groove along the middle, lit on one side
            a[r, c, :3] = rgb(v)
            if e < bv: g[r, c] = [*rgb("8FE4FF" if e < 1.3 else "4FB4F0"), 185 if e < 1.3 else 125 if e < bv * .5 else 90]                  # the edge glows, the ice behind it only holds a little light: it looks down and would go black
    o = w.alloc(a, g); uv = lambda x, y: (o[0] + min(W - .05, max(.05, x - X0)), o[1] + min(H - .05, max(.05, y - ROOT)))
    ys = [36, 43, 50, 57, 64, 71, 77, 83, 89, 94, 99, 104, 108, 111, 113]
    def ring(y): E, B, t = at(y); bv = bevel(y); q = (B - E) / 14; return (E, 0), (E + bv, t), (B - 1.8 * min(1, q), t), (B, t * .45)
    for y0, y1 in zip(ys, ys[1:]):
        P, Q = ring(y0), ring(y1)
        for s in (1, -1):
            for k in range(3):
                (xa, za), (xb, zb), (xc, zc), (xd, zd) = P[k], Q[k], Q[k + 1], P[k + 1]; p = [(xa, y0, za * s), (xb, y1, zb * s), (xc, y1, zc * s), (xd, y0, zd * s)]; t = [uv(xa + .3 * (k == 0), y0), uv(xb + .3 * (k == 0), y1), uv(xc - .4 * (k == 2), y1), uv(xd - .4 * (k == 2), y0)]
                w.quad("blade", p, t, ((-.4, 0, .4)[k], 0, s)); k or w.quad("edge_glow", [np.array(v) + (-.06, 0, .06 * s) for v in p], t, (-.4, 0, s), 2)
        (xa, za), (xb, zb) = P[3], Q[3]; w.quad("back", [(xa, y0, -za), (xb, y1, -zb), (xb, y1, zb), (xa, y0, za)], [uv(xa - 2, y0), uv(xb - 2, y1), uv(xb - .6, y1), uv(xa - .6, y0)], (1, 0, 0))

def box(w, part, c, size, paint, rot=0, turn=0, lit=None):
    """a block turned by `rot` degrees in the plane of the blade (then `turn` about its own length); paint(i, j, w, h, face) -> colour, one pixel a unit"""
    a, b = math.radians(rot), math.radians(turn); X = np.array((math.cos(a), math.sin(a), 0)); Y = np.array((-math.sin(a), math.cos(a), 0)); Z = np.array((0, 0, 1.)); X, Z = X * math.cos(b) + Z * math.sin(b), Z * math.cos(b) - X * math.sin(b); h = np.array(size, float) / 2; c = np.array(c, float)
    for f, n, u, v, dn, du, dv in (("front", Z, X, Y, 2, 0, 1), ("back", -Z, X, Y, 2, 0, 1), ("spine", X, Z, Y, 0, 2, 1), ("edge", -X, Z, Y, 0, 2, 1), ("tip", Y, X, Z, 1, 0, 2), ("butt", -Y, X, Z, 1, 0, 2)):
        W, H = max(1, round(size[du])), max(1, round(size[dv])); t = np.zeros((H, W, 4)); t[..., 3] = 255
        for j in range(H):
            for i in range(W): t[j, i, :3] = rgb(paint(i, H - 1 - j, W, H, f))
        g = glow_of(t, lambda q: q[..., 3] > 0, lit, 190) if lit else None; o = w.alloc(t, g); m = c + n * h[dn]; p = [m - u * h[du] + v * h[dv], m + u * h[du] + v * h[dv], m + u * h[du] - v * h[dv], m - u * h[du] - v * h[dv]]
        w.quad(part, p, w.rect(o, W, H), n); lit and w.quad(part + "_glow", [q + n * .05 for q in p], w.rect(o, W, H), n, 2)
def fur(base=2, tip=None):
    """strands along the length; j counts from the butt. The butt end is pale: that is where the locks point"""
    def f(i, j, w, h, face): k = base + (0, 1, 0, -1)[(i * 3 + (j > h * .5)) % 4] + (0 if tip is None else tip * (j < h * .35)) - (face == "edge") + (face == "spine"); return FUR[max(0, min(4, k))]
    return f
flat = lambda *c: lambda i, j, w, h, face: c[(i + j) % len(c)] if face in ("front", "back") else c[-1]
gold = lambda i, j, w, h, face: GOLD[3 if face in ("spine", "tip") else 1 if face in ("edge", "butt") else 1 + (i > 0)]

def wolf(w):
    box(w, "head", (.6, 30.5, 0), (14, 11, 11), fur(2)); box(w, "head", (1.8, 36.8, 0), (10, 3, 9.6), fur(3))                       # skull, brow step
    box(w, "snout", (6.4, 41, 0), (5, 9, 8), lambda i, j, a, b, f: FUR[(4 if i < 1 else 3 if i < 3 else 2) if f in ("front", "back") else 4 if f == "edge" else 1 + (j % 3 == 0)], 3); box(w, "nose", (8.0, 45.6, 0), (3, 2.4, 5), flat("0A0E1A", "141B30"), 3)
    box(w, "jaw", (-8.2, 39, 0), (3.2, 10, 7), lambda i, j, a, b, f: FUR[3 if f != "edge" else 2 + j % 2], 14)
    for s in (1, -1):
        for x, y, l in ((3.0, 44, 4), (3.4, 40.4, 2.6)): box(w, "fang", (x, y, 3.3 * s), (l, 1.6, 1.4), flat("FFFFFF", "DCE6F4"), 4)
        for x, y, l in ((-5.8, 42.6, 3.4), (-5.2, 39.2, 2.4)): box(w, "fang", (x, y, 2.9 * s), (l, 1.6, 1.4), flat("FFFFFF", "DCE6F4"), 14)
        box(w, "eye", (3.1, 35.0, 5.3 * s), (2, 3.4, 1), flat(ICE[3]), 16, lit="6FE0FF"); box(w, "brow", (5.2, 34.4, 5.0 * s), (2, 7, 2.2), fur(0), 16)
        box(w, "ear", (9.4, 30.4, 3.6 * s), (4.6, 5, 3), fur(1), -118); box(w, "ear", (12.8, 28.6, 3.8 * s), (2.8, 4, 2), fur(1), -118)                     # ears half laid back
        for x, y, r, l in ((-5.4, 24.4, -10, 7), (-.8, 23.4, 0, 8), (4.0, 24.4, 10, 7)): box(w, "ruff", (x, y, 4.3 * s), (3.8, l, 2.4), fur(2, 2), r); box(w, "ruff", (x + math.sin(math.radians(r)) * (l / 2 + .8), y - l / 2 - .6, 4.3 * s), (2, 2.4, 1.6), fur(4), r)

def link(w, c, along, turn, broken=False):
    """a real link of four bars, seen from every side; the last one is torn open and one end is still hot"""
    a = math.radians(along); d = np.array((-math.sin(a), math.cos(a), 0)); n = np.array((math.cos(a), math.sin(a), 0)); n = n * math.cos(math.radians(turn)) + np.array((0, 0, 1.)) * math.sin(math.radians(turn)); c = np.array(c, float)
    for s in (1, -1):
        if not (broken and s < 0): box(w, "chain", c + n * 3 * s, (2.4, 11.4, 2.4), gold, along, turn)
        else: box(w, "chain", c + n * 3 * s - d * 3.5, (2.4, 4.4, 2.4), gold, along, turn); box(w, "hot", c + n * 3 * s - d * .6, (2.5, 1.6, 2.5), flat(ICE[3]), along, turn, lit="6FE0FF")
        box(w, "chain", c + d * 4.5 * s, (3.6, 2.4, 2.4), gold, along, turn)

def greatfang():
    w = Weapon(913); w.mote_scale = .9; blade(w); wolf(w)
    for x, y, l, r in ((9.6, 55, 8, -52), (8.6, 67, 6.4, -50)): box(w, "barb", (x, y, 0), (4.2, l, 3.2), lambda i, j, a, b, f: STEEL[4 if f == "spine" else 1 if f == "edge" else 2 + (i > a / 2)], r); d = np.array((-math.sin(math.radians(r)), math.cos(math.radians(r)), 0)); box(w, "barb", np.array((x, y, 0)) + d * (l / 2 + 1), (2.4, 3, 2), flat(ICE[2], ICE[3]), r)       # two teeth down the back
    w.grip(1, 25, 8, ("41568E", "1A2546"), ("0F1730", "1A2546", "41568E")); w.band(24, 3, 11, M("C98A2C"), d=9.5); w.band(-2, 4, 11, M("C98A2C"), d=9.5); w.band(-5, 3, 7.5, M("41568E"), d=6.5)
    link(w, (-9.0, -.6, 0), 100, 90); link(w, (-17.0, -2.0, 0), 100, 0); link(w, (-25.0, -3.4, 0), 100, 90, True)
    im = ico("dot", "6FD8FF"); im[..., 3] *= .6; o = w.alloc(np.zeros_like(im), im)
    for x, y, z in ((-18.5, 64, 2), (-20, 90, -2), (-7.5, 109, 2)):                                                       # three sparks, not more
        for ax in ((1, 0, 0), (0, 0, 1)):
            for s in (1, -1): A = np.array(ax, float); w.quad("motes", [np.array((x, y, z)) + A * i + (0, j, 0) for i, j in ((-1, 1), (1, 1), (1, -1), (-1, -1))], w.rect(o, 3, 3), np.cross(A, (0, 1, 0)) * s, 2)
    return w

if __name__ == "__main__": save(greatfang(), "brokenbond_greatfang", HERE, 11.5, pulse="FFFFFF 0.10 0.40 0.85", most=900)
