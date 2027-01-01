"""PREVIEW (not wired into the mod): the Waxing and Waning Moonblade of the Moonblade Dancer, second pass (the owner's fixes of 2026-12-24).

    <python with bpy, numpy, pillow> moonblades.py          (writes files/<id>.txt .png _glow.png .glb and files/moonblades.blend)

Low-poly parts are built as Blender meshes through bpy (scripted, headless; nobody modelled by hand in the Blender window). The pixel skins
are painted by the functions below, 2 texels per model unit, and the mod's weapon-mesh text is exported from the Blender meshes.
Units: y along the weapon, x across, z through it; 1 unit = SCALE blocks. Layers: 0 body, 2 additive glow, 3 two small slow splinters.
Both swords share ONE orientation: cutting edge and the solid arc of the crescent guard on -x, spine and the open side on +x."""
import math
import os
import sys

import bpy  # noqa: I001  (first: it provides bmesh)
import bmesh
import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "files")
SCALE = 0.0205          # blocks per unit
UV, PX = 128, 256       # the mod's meshes use a 128 UV space; the skin may be any multiple
K = PX // UV
C = np.array([0.0, 19.6, 0.0])      # centre of the crescent guard
R = 6.2
M = -1                  # the side of the cutting edge and of the crescent's solid arc, on both swords (WeaponOrientation: -x is forward)


def c(h): return np.array([int(h[i:i + 2], 16) for i in (0, 2, 4)], float)


LOOK = {
    "waxing_moonblade": dict(
        length=43.0, width=5.0, bend=7.5, lit=(0.36, 0.92), glow="FFFFFF", pulse=(0.09, 0.62, 1.0), name="wax",
        light=c("F6F4EA"), mid=c("CDD6EA"), dark=c("3E4B80"), deep=c("2C3664"), edge=c("FFFFFF"),
        trim=c("E9B949"), trim_hi=c("FFE9A0"), trim_lo=c("8F5F22"), wrap=c("28346B"), wrap_hi=c("4C62AC"), wrap_lo=c("7A5230"), ray=c("E8DDBB"),
        aura=c("FFD26A"), aura2=c("FFF6D8"), moon=c("FFF7DA"), moon_lo=c("7C6A54"), inlay=c("FFD878")),
    "waning_moonblade": dict(
        length=35.0, width=4.3, bend=7.0, lit=(0.40, 0.10), glow="FFFFFF", pulse=(0.07, 0.55, 1.0), name="wan",
        light=c("B9A8FF"), mid=c("8272D6"), dark=c("272A4E"), deep=c("161831"), edge=c("F1ECFF"),
        trim=c("A9A6CE"), trim_hi=c("EEEBFF"), trim_lo=c("4B4775"), wrap=c("3A2468"), wrap_hi=c("6A47B0"), wrap_lo=c("23163E"), ray=c("8C86B5"),
        aura=c("7A4DFF"), aura2=c("CDBBFF"), moon=c("DCD0FF"), moon_lo=c("2A2450"), inlay=c("A98BFF")),
}


def hsh(*k):
    h = 2166136261
    for v in k:
        h = ((h ^ (int(v) & 0xFFFF)) * 16777619) & 0xFFFFFFFF
    h ^= h >> 15
    return ((h * 2246822519 & 0xFFFFFFFF) >> 8 & 0xFFFF) / 65535


# ---------------------------------------------------------------- charts: quads with a flat (s, t) parameter in units, one painter each
class Weapon:
    def __init__(self, wid):
        self.id, self.L = wid, LOOK[wid]
        self.charts = []        # (part, layer, quads, paint, both)  quads: 4 x (x, y, z, s, t)

    def chart(self, part, quads, paint, layer=0, glow=True, both=False):
        self.charts.append(dict(part=part, quads=np.array(quads, float), paint=paint, layer=layer, glow=glow, both=both))

    def pack(self):
        """Shelf packing plus texel painting. paint(s, t, p) -> (rgb or None, glow rgb or None); glow is premultiplied (black = nothing)."""
        self.img, self.glo = np.zeros((PX, PX, 4), np.uint8), np.zeros((PX, PX, 4), np.uint8)
        x = y = row = 0
        for ch in sorted(self.charts, key=lambda ch: -np.ptp(ch["quads"][..., 4])):
            q = ch["quads"]
            lo = np.floor(q[..., 3:].reshape(-1, 2).min(0) * K) / K
            w, h = [int(v) for v in np.ceil((q[..., 3:].reshape(-1, 2).max(0) - lo) * K - 1e-6)]
            if x + w + 2 > PX:
                x, y, row = 0, y + row, 0
            assert y + h + 2 <= PX, "atlas full"
            ox, oy = x + 1, y + 1
            x, row = x + w + 2, max(row, h + 2)
            ch["uv"] = (q[..., 3:] - lo) * K + [ox, oy]
            tris = [(ch["uv"][i][list(tr)], q[i][list(tr), :3]) for i in range(len(q)) for tr in ((0, 1, 2), (0, 2, 3))]
            for j in range(-1, h + 1):
                for i in range(-1, w + 1):
                    P = np.array([ox + i + 0.5, oy + j + 0.5])
                    best = None
                    for a, xyz in tris:
                        d = (a[1] - a[0])[0] * (a[2] - a[0])[1] - (a[2] - a[0])[0] * (a[1] - a[0])[1]
                        if abs(d) < 1e-9:
                            continue
                        e, f, g = a[1] - a[0], a[2] - a[0], P - a[0]
                        b, cc = (g[0] * f[1] - f[0] * g[1]) / d, (e[0] * g[1] - g[0] * e[1]) / d
                        out = -min(b, cc, 1 - b - cc)
                        if best is None or out < best[0]:
                            best = (out, b, cc, xyz)
                    if best is None or best[0] > 1.6:          # the gutter repeats the border texel
                        continue
                    _, b, cc, xyz = best
                    s, t = lo + (P - [ox, oy]) / K
                    body, glow = ch["paint"](s, t, xyz[0] * (1 - b - cc) + xyz[1] * b + xyz[2] * cc)
                    if body is not None:
                        self.img[oy + j, ox + i] = [*np.clip(body, 0, 255), 255]
                    if glow is not None and max(glow) >= 4:
                        self.glo[oy + j, ox + i] = [*np.clip(glow, 0, 255), 255]


def loft(rings, close=False):
    """Rings of points -> strips of quads per side with (s, t) = distance round, distance along."""
    rings = np.array(rings, float)
    n = rings.shape[1]
    out = []
    along = np.concatenate([[0], np.cumsum(np.linalg.norm(np.diff(rings.mean(1), axis=0), axis=1))])
    wid = np.linalg.norm(np.roll(rings, -1, 1) - rings, axis=2).max(0)
    s0 = np.concatenate([[0], np.cumsum(wid)])
    for a in range(len(rings) - 1):
        for k in range(n if close else n - 1):
            k2 = (k + 1) % n
            out.append([[*rings[a][k], s0[k], along[a]], [*rings[a][k2], s0[k + 1], along[a]], [*rings[a + 1][k2], s0[k + 1], along[a + 1]], [*rings[a + 1][k], s0[k], along[a + 1]]])
    return out


# ---------------------------------------------------------------- the blade
def blade(W):
    L, m = W.L, -M         # both blades cut to the same side: vanilla holds the two hands' items the same way up, so a mirrored blade would be held edge up
    y0, n = 27.0, 14
    ts = [i / n for i in range(n)] + [0.955, 0.98, 1.0]

    def at(t):          # centre x, distance to the edge, distance to the spine. The spine is one clean arc and carries the point; the edge sweeps up to meet it
        w = L["width"] * (0.90 + 0.16 * math.sin(math.pi * t)) * max(0.0, 1 - t ** 3.6) ** 0.85
        return m * (L["bend"] * (t ** 2 - 0.12 * math.sin(math.pi * t)) + L["width"] * 0.40) - m * w * 0.40, w * 0.60, w * 0.40

    edge = np.array([[at(i / 40)[0] - m * at(i / 40)[1], L["length"] * i / 40] for i in range(41)])
    v = np.diff(edge, axis=0)
    assert (v[:-1, 0] * v[1:, 1] - v[:-1, 1] * v[1:, 0] < 1e-9).all(), "the cutting edge is not one convex curve"
    assert all(M * (at(i / 40)[1] + at(i / 40)[2]) <= 0 for i in range(41)) and abs(at(1)[1]) < 1e-9, "edge side or point"
    lanes = ((-1.0, 0.0), (-0.52, 0.34), (0.16, 0.80), (1.0, 0.52))          # (share of half-width, half thickness): edge, bevel line, ridge, spine
    ws = L["width"] * 1.12

    def x_of(t, u):
        cx, we, wsp = at(t)
        return cx + m * (u * we if u < 0 else u * wsp)

    def frac(u): return (u * 0.6 if u < 0 else u * 0.4) + 0.6        # 0 at the edge .. 1 at the spine

    def paint(s, t, p):
        y = p[1]
        tt = min(1, max(0, (y - y0) / L["length"]))
        f = min(1, max(0, s / ws))
        i, j = math.floor(s * K), math.floor(y * K)
        last = math.floor(ws * K) - 1
        lit = L["lit"][0] + (L["lit"][1] - L["lit"][0]) * max(0, (tt - 0.3) / 0.7) ** 1.3
        shine = f < lit
        n = hsh(i, j, 5) - 0.5
        if shine:
            col = L["light"] if f < lit * 0.62 else L["mid"]
            col = col + n * 9
            g = L["aura2"] * (0.20 if f < lit * 0.62 else 0.10)
        else:
            col, g = L["dark"] + n * 10, None
            if hsh(i // 2, j // 3, 9) > 0.80:                               # mare and craters on the night side
                col = L["deep"] + n * 6
            if f - lit < 1.0 / (ws * K):                                    # the terminator: one lit row where day meets night
                col, g = L["inlay"], L["aura"] * 0.75
        if i <= 0:
            col, g = L["edge"], L["aura2"] * 0.85                          # the cutting edge
        elif i == 1:
            col, g = L["light"] * 0.5 + L["edge"] * 0.5, L["aura"] * 0.45
        if i >= last:
            col, g = L["trim_lo"] * 0.35 + L["deep"] * 0.65, None
        if (y - y0) % 7.0 < 0.5 and i == last - 1 and tt < 0.9:
            col, g = L["trim_hi"], L["aura"] * 0.5
        if not shine and 2 <= i < last - 1 and f - lit > 1.5 / (ws * K):          # a few stars on the night side
            star = hsh(i, j, 77)
            if star > 0.965:
                col, g = L["moon"], L["aura2"] * 0.8
            elif max(hsh(i - 1, j, 77), hsh(i + 1, j, 77), hsh(i, j - 1, 77), hsh(i, j + 1, 77)) > 0.988:
                col, g = L["mid"] * 0.8, L["aura"] * 0.35
        return col, g

    for sgn in (1, -1):
        qs = []
        for a, b in zip(ts, ts[1:]):
            for (u0, z0), (u1, z1) in zip(lanes, lanes[1:]):
                qa, qb = max(0.12, 1 - a ** 3), max(0.0, 1 - b ** 3)
                P = lambda t, u, z, q: [x_of(t, u), y0 + L["length"] * t, sgn * z * q, frac(u) * ws, L["length"] * (1 - t)]
                qs.append([P(a, u0, z0, qa), P(a, u1, z1, qa), P(b, u1, z1, qb), P(b, u0, z0, qb)])
        W.chart("blade", qs, paint)
    # the spine
    qs = []
    for a, b in zip(ts, ts[1:]):
        za, zb = 0.52 * max(0.12, 1 - a ** 3), 0.52 * max(0, 1 - b ** 3)
        qs.append([[x_of(a, 1), y0 + L["length"] * a, -za, 0, -a * L["length"]], [x_of(a, 1), y0 + L["length"] * a, za, 1, -a * L["length"]],
                   [x_of(b, 1), y0 + L["length"] * b, zb, 1, -b * L["length"]], [x_of(b, 1), y0 + L["length"] * b, -zb, 0, -b * L["length"]]])
    W.chart("blade", qs, lambda s, t, p: ((L["trim"] if (p[1] - y0) % 7 < 0.6 else L["dark"]) + 8 * (hsh(s * K, t * K) - .5), None), glow=False)

    # aura: one thin, even rim of moonlight along the cutting edge only
    reach = 2.4

    def aura(s, t, p):
        tt = min(1, max(0, (p[1] - y0) / L["length"]))
        v = max(0, 1 - s / reach) ** 1.4 * min(1, tt * 8 + 0.2) * min(1, (1 - tt) * 9) * 0.55
        return None, (L["aura"] * (1 - v * 0.5) + L["aura2"] * v * 0.5) * v
    qs = []
    for a, b in zip(ts, ts[1:]):
        row = []
        for t in (a, b):
            e = 1e-3
            tan = np.array([x_of(min(1, t + e), -1) - x_of(max(0, t - e), -1), L["length"] * (min(1, t + e) - max(0, t - e))])
            q = np.array([-tan[1], tan[0]]) / np.linalg.norm(tan) * m * reach
            x, y = x_of(t, -1), y0 + L["length"] * t
            row.append(([x, y, 0, 0, -t * L["length"]], [x + q[0], y + q[1], 0, reach, -t * L["length"]]))
        qs.append([row[0][0], row[0][1], row[1][1], row[1][0]])
    W.chart("aura", qs, aura, layer=2, both=True)


# ---------------------------------------------------------------- the crescent guard, the moon pearl, hilt
def metal(W, seed=0, glow=None):
    L = W.L

    def f(s, t, p):
        n = hsh(math.floor(s * K), math.floor(t * K), seed)
        return (L["trim_hi"] if n > 0.93 else L["trim"] * (0.93 + 0.12 * n)), glow
    return f


def guard(W):
    L, m = W.L, M
    off, r = -1.5 * m, 5.0
    n = 20
    amax = math.radians(122)
    rows = []
    for i in range(n + 1):
        a = -amax + 2 * amax * i / n
        d = np.array([math.cos(a) * m, math.sin(a)])
        # distance from C to the inner circle along d
        b = d[0] * off
        inner = b + math.sqrt(max(0, b * b - off * off + r * r))
        rows.append((d, inner, R, a))
    tw = R * 2 * amax

    def paint(side):
        def f(s, t, p):
            d = math.hypot(p[0], p[1] - C[1])
            a = math.atan2(p[1] - C[1], p[0] * m)
            b = math.cos(a) * m * off
            inner = b + math.sqrt(max(0, b * b - off * off + r * r))
            f_ = (d - inner) / max(0.1, R - inner)
            n = hsh(math.floor(s * K), math.floor(t * K), 7 + side)
            col, g = (L["trim_hi"] if f_ > 0.62 else L["trim"]) * (0.92 + 0.12 * n), None
            if f_ < 0.2:
                col = L["trim_lo"]
            if R - inner > 1.9 and 0.32 < f_ < 0.62:                # a lit channel with runes in the thick of the crescent
                col = L["deep"]
                if math.floor(a * R * K + 0.5) % 5 < 3:
                    col, g = L["inlay"], L["aura"] * 0.9
            return col, g
        return f
    for sgn in (1, -1):
        qs = []
        for (d0, i0, o0, a0), (d1, i1, o1, a1) in zip(rows, rows[1:]):
            for (f0, z0), (f1, z1) in (((0, 0.45), (0.5, 1.05)), ((0.5, 1.05), (1, 0.45))):
                def P(d, i, o, a, fr, z):
                    rad = i + (o - i) * fr
                    q = min(1, (o - i) / 1.1)
                    return [d[0] * rad, C[1] + d[1] * rad, sgn * z * (0.5 + 0.5 * q), rad, a * R]
                qs.append([P(d0, i0, o0, a0, f0, z0), P(d0, i0, o0, a0, f1, z1), P(d1, i1, o1, a1, f1, z1), P(d1, i1, o1, a1, f0, z0)])
        W.chart("guard", qs, paint(sgn))
    for k, fr in ((0, 0), (1, 1)):                                   # the rims
        qs = []
        for (d0, i0, o0, a0), (d1, i1, o1, a1) in zip(rows, rows[1:]):
            def P(d, i, o, a, z, s):
                rad = i if fr == 0 else o
                q = min(1, (o - i) / 1.1)
                return [d[0] * rad, C[1] + d[1] * rad, z * (0.5 + 0.5 * q), s, a * R]
            qs.append([P(d0, i0, o0, a0, -0.45, 0), P(d0, i0, o0, a0, 0.45, 1), P(d1, i1, o1, a1, 0.45, 1), P(d1, i1, o1, a1, -0.45, 0)])
        W.chart("guard", qs, metal(W, 50 + k), glow=False)
    # outer shimmer of the guard

    def halo(s, t, p):
        v = max(0, 1 - s / 2.0) ** 1.5 * 0.45 * min(1, max(0, (amax * R - abs(t)) / 5))
        return None, L["aura"] * v
    qs = []
    for (d0, _, _, a0), (d1, _, _, a1) in zip(rows, rows[1:]):
        P = lambda d, a, e: [d[0] * (R + e), C[1] + d[1] * (R + e), 0, e, a * R]
        qs.append([P(d0, a0, 0), P(d0, a0, 2.0), P(d1, a1, 2.0), P(d1, a1, 0)])
    W.chart("aura", qs, halo, layer=2, both=True)

    # the small moon, seated on a pin between the two collars, on the line of blade and grip; it shows the sword's phase from both faces
    pc = C
    lathe(W, "pin", [(13.4, 0.62, 0.62), (25.6, 0.62, 0.62)], metal(W, 15), n=6, caps=(False, False))
    N, rad = 10, 2.55
    prof = [(math.sin(math.radians(v)) * rad, math.cos(math.radians(v)) * rad) for v in (4, 34, 62, 90, 118, 146, 176)]
    qs = []
    for a, b in zip(prof, prof[1:]):
        for k in range(N):
            P = lambda pr, kk: [pc[0] + pr[0] * math.cos(2 * math.pi * kk / N), pc[1] + pr[1], pc[2] + pr[0] * math.sin(2 * math.pi * kk / N), kk * 1.5, -pr[1] * 1.25]
            qs.append([P(a, k), P(a, k + 1), P(b, k + 1), P(b, k)])

    def moon(s, t, p):
        i, j = math.floor(s * K), math.floor(t * K)
        x = (p[0] - pc[0]) * (1 if p[2] >= 0 else -1) / rad                     # to the right for whoever looks at this face
        bow = math.sqrt(max(0, 1 - ((p[1] - pc[1]) / rad) ** 2))
        lit = x > -0.42 * bow if L["name"] == "wax" else x < -0.12 * bow         # waxing: lit from the right, past half; waning: the last of it on the left
        crater = hsh(i // 2, j // 2, 90) > 0.84
        if lit:
            return L["moon"] * (0.80 if crater else 1.0), (L["aura"] * 0.45 + L["aura2"] * 0.55) * 0.35
        return L["moon_lo"] * (0.75 if crater else 1.0), None
    W.chart("moon", qs, moon)

    # its halo: two crossed cards with a stepped radial falloff
    H = 4.6

    def disc(s, t, p):
        d = math.hypot(math.floor(s * K) + .5, math.floor(t * K) + .5) / K / H
        v = max(0, 1 - d) ** 1.6 * 0.45
        return None, (L["aura"] * (1 - v * .6) + L["aura2"] * v * .6) * v if d < 0.99 else None
    for ax, ay in (((1, 0, 0), (0, 1, 0)), ((0, 0, 1), (0, 1, 0))):
        ax, ay = np.array(ax, float), np.array(ay, float)
        W.chart("halo", [[[*(pc + ax * sx * H + ay * sy * H), sx * H, sy * H] for sx, sy in ((-1, -1), (1, -1), (1, 1), (-1, 1))]], disc, layer=2, both=True)


def ngon(y, rx, rz, n=8, cx=0.0): return [[cx + rx * math.cos(2 * math.pi * (k + .5) / n), y, rz * math.sin(2 * math.pi * (k + .5) / n)] for k in range(n)]


def lathe(W, part, prof, paint, n=8, glow=False, caps=(True, True)):
    W.chart(part, loft([ngon(y, rx, rz, n) for y, rx, rz in prof], close=True), paint, glow=glow)
    for cap, (y, rx, rz) in zip(caps, (prof[0], prof[-1])):
        if cap and rx > 0.3:
            pts = [[p[0], p[1], p[2], p[0], p[2]] for p in ngon(y, rx, rz, n)]
            W.chart(part, [[pts[0], pts[k], pts[k + 1], pts[k + 2]] for k in range(1, n - 1, 2)], paint, glow=glow)


def hilt(W):
    L = W.L
    # habaki: the collar the blade grows from, a small winged step on top of the crescent
    lathe(W, "habaki", [(24.9, 2.5, 1.5), (25.7, 2.9, 1.7), (26.4, 2.5, 1.45)], metal(W, 11))
    w = L["width"] * 0.46
    lathe(W, "habaki", [(26.4, w + 0.45, 1.15), (28.6, w + 0.5, 1.0), (29.0, w + 0.2, 0.9)], lambda s, t, p: ((L["trim_lo"] if p[1] < 26.9 else L["trim_hi"] if p[1] > 28.0 else L["trim"]) * (0.92 + .14 * hsh(s * K, t * K, 5)), None))
    # the neck between grip and crescent
    lathe(W, "fittings", [(12.4, 1.75, 1.4), (12.9, 2.25, 1.8), (13.7, 2.25, 1.8), (14.4, 1.5, 1.2)], metal(W, 12))

    # the wrapped grip: crossed cords over ray skin (diamond windows)
    per = 8 * 2 * 1.6 * math.sin(math.pi / 8)

    def wrap(s, t, p):
        a, b = math.floor(s / per * 16) % 8, math.floor(p[1] * K) % 8          # two diamonds round, whole texels, no seam
        d = abs(a - 2.5) + abs(b - 3.5)
        if d <= 2:
            return L["ray"] * (0.9 + 0.2 * hsh(a, b, 3)), None
        return L["wrap_lo"] if d <= 3 else L["wrap_hi"] if d == 4 else L["wrap"], None
    lathe(W, "grip", [(2.2, 1.45, 1.15), (5.0, 1.6, 1.25), (8.5, 1.45, 1.15), (12.6, 1.6, 1.25)], wrap, caps=(False, False))
    lathe(W, "fittings", [(6.95, 1.55, 1.25), (7.05, 1.8, 1.45), (7.75, 1.8, 1.45), (7.85, 1.55, 1.25)], metal(W, 13), caps=(False, False))     # the shipped middle ring
    # pommel: a faceted cap and a small moonstone
    lathe(W, "fittings", [(0.4, 1.3, 1.1), (1.0, 2.05, 1.65), (2.0, 2.05, 1.65), (2.7, 1.55, 1.25)], metal(W, 14))
    lathe(W, "bead", [(-1.5, 0.25, 0.25), (-0.7, 1.0, 1.0), (0.2, 1.0, 1.0), (0.6, 0.5, 0.5)], lambda s, t, p: (L["moon"], (L["aura"] + L["aura2"]) * 0.35), n=6, glow=True, caps=(True, False))


def emblem(W):
    """What the shipped guards carried, kept small: short sun rays (Waxing, on the solid arc) and two horns (Waning, on the collar)."""
    def spike(pts, r0):
        pts = [np.array([*p, 0.0]) for p in pts]
        rows = []
        for i, p in enumerate(pts):
            d = pts[min(i + 1, len(pts) - 1)] - pts[max(i - 1, 0)]
            side = np.array([-d[1], d[0], 0]) / np.linalg.norm(d)
            r = r0 * (1 - i / (len(pts) - 1)) + 0.03
            rows.append([p + side * r, p + [0, 0, r * 0.8], p - side * r, p - [0, 0, r * 0.8]])
        W.chart("guard", loft(rows, close=True), metal(W, 21), glow=False)
    if W.L["name"] == "wax":
        for deg in (-54, -27, 0, 27, 54):
            d = np.array([M * math.cos(math.radians(deg)), math.sin(math.radians(deg))])
            spike([C[:2] + d * (R - 0.3), C[:2] + d * (R + (1.8 if deg == 0 else 1.4))], 0.75)
    else:
        for sx in (-1, 1):
            spike([(sx * 2.4, 25.6), (sx * 3.9, 26.1), (sx * 4.6, 27.4), (sx * 4.4, 29.0)], 0.75)


def splinters(W):
    """Two small splinters of moonstone near the spine side of the lower blade; one slow turning group (the first draft had three, larger and faster)."""
    W.orbit = (0.4, 27.0 + W.L["length"] * 0.30, 0.0)
    for k, h in enumerate((1.25, 0.95)):
        a = math.pi * k + 0.5
        o = np.array(W.orbit) + [4.4 * math.cos(a), (k - 0.5) * 6.5, 4.4 * math.sin(a)]
        rows = [[o + [r * math.cos(b), dy, r * math.sin(b)] for b in (0, math.pi / 2, math.pi, 3 * math.pi / 2)] for dy, r in ((-h, 0.02), (h * 0.25, 0.36), (h, 0.02))]
        W.chart("splinter", loft(rows, close=True), lambda s, t, p: (W.L["inlay"] * 0.9, W.L["aura"] * 0.15), layer=3)


# ---------------------------------------------------------------- Blender objects and export
def to_blender(W, tex, glo):
    names = {}
    for ch in W.charts:
        names.setdefault((ch["layer"], ch["part"]), []).append(ch)
    col = bpy.data.collections.new(W.id)
    bpy.context.scene.collection.children.link(col)

    def material(kind, img):
        mt = bpy.data.materials.new(W.id + "_" + kind)
        mt.use_nodes = True
        nt = mt.node_tree
        im = nt.nodes.new("ShaderNodeTexImage")
        im.image, im.interpolation = img, "Closest"
        b = nt.nodes["Principled BSDF"]
        if kind == "body":
            nt.links.new(im.outputs[0], b.inputs["Base Color"])
            b.inputs["Roughness"].default_value = 0.6
        else:
            b.inputs["Base Color"].default_value = (0, 0, 0, 1)
            nt.links.new(im.outputs[0], b.inputs["Emission Color"])
            b.inputs["Emission Strength"].default_value = 1
            nt.links.new(im.outputs[1], b.inputs["Alpha"])
        return mt
    mats = {"body": material("body", tex), "glow": material("glow", glo)}
    obs = []
    for (layer, part), chs in names.items():
        me = bpy.data.meshes.new("%s_%s" % (W.id, part))
        bm = bmesh.new()
        lay = bm.loops.layers.uv.new("uv")
        gl = bm.faces.layers.int.new("glowcopy")
        for ch in chs:
            faces = []
            verts = {}
            for q, uv in zip(ch["quads"], ch["uv"]):
                vs = []
                for p in q[:, :3]:
                    key = tuple(np.round(p, 5))
                    if key not in verts:
                        verts[key] = bm.verts.new(p)
                    vs.append(verts[key])
                keep = [i for i in range(4) if vs[i] is not vs[i - 1]]
                if len(set(vs[i] for i in keep)) < 3:
                    continue
                f = bm.faces.new([vs[i] for i in keep])
                for l, i in zip(f.loops, keep):
                    l[lay].uv = (uv[i][0] / PX, 1 - uv[i][1] / PX)
                f[gl] = (1 if ch["glow"] else 0) + (2 if ch["both"] else 0)
                faces.append(f)
            ch["bf"] = faces
        if layer != 2:                          # outward normals: away from the part's own axis
            bmesh.ops.remove_doubles(bm, verts=bm.verts, dist=0.002)
            bmesh.ops.recalc_face_normals(bm, faces=bm.faces)
        bm.to_mesh(me)
        bm.free()
        me.materials.append(mats["glow" if layer == 2 else "body"])
        ob = bpy.data.objects.new(me.name, me)
        ob["layer"] = layer
        col.objects.link(ob)
        obs.append(ob)
    return obs


def export(W, obs):
    L = W.L
    lines = ["# PREVIEW, made with Blender %s through bpy (docs/owner/art/follower_rework/weapons/moonblades_v2/moonblades.py)" % bpy.app.version_string,
             "place 0.15000 0.13000 45.000 %.6f 0.000" % SCALE, "grip 0.120", "gripxyz 0 7.4 0", "orient manual", "glow %s %.3f %.2f %.2f" % (L["glow"], *L["pulse"]),
             "orbit 3 %.3f %.3f %.3f 0 1 0 0.8 0 1" % W.orbit]
    count = {}

    def emit(layer, ps, uvs, n):
        nn = " %.4f %.4f %.4f" % tuple(n)
        lines.append("q %d" % layer + "".join(" %.3f %.3f %.3f %.3f %.3f" % (*p, *uv) for p, uv in zip(ps, uvs)) + nn)
        count[layer] = count.get(layer, 0) + 1
    for ob in obs:
        me, layer = ob.data, ob["layer"]
        uvl, gl = me.uv_layers[0].data, me.attributes["glowcopy"].data
        for f in me.polygons:
            ps = [tuple(me.vertices[v].co) for v in f.vertices]
            uvs = [(uvl[l].uv[0] * UV, (1 - uvl[l].uv[1]) * UV) for l in f.loop_indices]
            if len(ps) == 3:
                ps.append(ps[2])
                uvs.append(uvs[2])
            assert len(ps) == 4 and np.isfinite(ps).all()
            emit(layer, ps, uvs, f.normal)
            if gl[f.index].value & 2:                                   # cards are drawn from both sides (the render types cull)
                emit(layer, ps[::-1], uvs[::-1], -f.normal)
            if layer == 0 and gl[f.index].value & 1:
                emit(2, ps, uvs, f.normal)
    drawn = count[0] + count[2] + 2 * count[3]
    assert sum(count.values()) <= 1100 and drawn <= 1200, count                       # the old meshes: 1180 / 1196
    open(os.path.join(OUT, W.id + ".txt"), "w").write("\n".join(lines) + "\n")
    ys = [v.co[1] for ob in obs if ob["layer"] == 0 for v in ob.data.vertices]
    print(W.id, "quad lines", count, "drawn per frame", drawn, "length %.2f blocks" % ((max(ys) - min(ys)) * SCALE))


def main():
    os.makedirs(OUT, exist_ok=True)
    bpy.ops.wm.read_factory_settings(use_empty=True)
    bpy.context.preferences.filepaths.save_version = 0
    for wid in LOOK:
        W = Weapon(wid)
        for part in (blade, guard, hilt, emblem, splinters):
            part(W)
        W.pack()
        imgs = []
        for suffix, a in (("", W.img), ("_glow", W.glo)):
            assert not a[a[..., 3] == 0].any(), "colour under alpha 0"                 # the white-square rule of tools/safe_additive
            p = os.path.join(OUT, wid + suffix + ".png")
            Image.fromarray(a).save(p, optimize=True)
            im = bpy.data.images.load(p)
            im.pack()
            imgs.append(im)
        obs = to_blender(W, *imgs)
        export(W, obs)
        bpy.ops.object.select_all(action="DESELECT")
        for ob in obs:
            ob.select_set(True)
        bpy.ops.export_scene.gltf(filepath=os.path.join(OUT, wid + ".glb"), use_selection=True, export_yup=False)
    bpy.ops.wm.save_as_mainfile(filepath=os.path.join(OUT, "moonblades.blend"))


if __name__ == "__main__":
    main()
