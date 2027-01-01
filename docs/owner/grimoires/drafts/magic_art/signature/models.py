"""The 32 bodies of the signature spells (MixParts.Body), blocky and pixel textured, in light neutral tones so that a magic's colour can be laid over them.
Run: /tmp/claude-0/s/965077976365/scratchpad/bv/bin/python -W ignore models.py out
16 units = 1 block, the middle of a body is 0 0 0, its front (tip) is +x, up +y. Joint 0 is the root at 0 0 0."""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
import spell_lib as L
from spell_lib import V, Euler, np, B, F
K = L.K          # texture pixels for a unit
X, Y, Z = V((1, 0, 0)), V((0, 1, 0)), V((0, 0, 1))

# ================================================================ geometry
ROOT = [0]
def part(name, x=0, y=0, z=0): return L.bone(name, ROOT[0], x, y, z)
def lit(name):
    '''the small light layer of a body (highlights, foam, eyes, teeth): drawn over it in a whitened colour'''
    L.model('signature_' + name + '_lit'); ROOT[0] = L.bone('body', -1, 0, 0, 0); return ROOT[0]
def body(name): L.model('signature_' + name); ROOT[0] = L.bone('body', -1, 0, 0, 0); return ROOT[0]

def q4(b, p, art, inside=None, out=None):
    """one face of four corners (two may be the same: a triangle); turned so that it looks away from `inside`, or towards `out`"""
    p = [V(q) for q in p]
    n = (p[1] - p[0]).cross(p[3] - p[0]) + (p[3] - p[2]).cross(p[1] - p[2])
    ref = V(out) if out is not None else sum(p, V((0, 0, 0))) / 4 - V(inside) if inside is not None else None
    if ref is not None and n.dot(ref) < 0: p = [p[1], p[0], p[3], p[2]]; n = -n
    size = (max(1, round(max((p[1] - p[0]).length, (p[2] - p[3]).length) * K)), max(1, round(max((p[3] - p[0]).length, (p[2] - p[1]).length) * K)))
    F.append(dict(model=L.MODEL, bone=b, side='front', mat=None, art=art, size=size, n=n.normalized(), rot=(0, 0, 0), p=p, box=None, y0=0, x0=0, id=len(F)))

def hexa(b, c, art, skip=()):
    """eight corners, c[i] with bits x=1 y=2 z=4"""
    mid = sum((V(q) for q in c), V((0, 0, 0))) / 8
    for k, ids in enumerate(((0, 4, 6, 2), (1, 5, 7, 3), (0, 1, 5, 4), (2, 3, 7, 6), (0, 1, 3, 2), (4, 5, 7, 6))):      # -x +x -y +y -z +z
        if k not in skip: q4(b, [c[i] for i in ids], art[k] if isinstance(art, list) else art, inside=mid)

def turn(rot): return Euler([math.radians(a) for a in rot]).to_matrix()
def box(b, c, size, art, rot=(0, 0, 0), skip=()):
    c = V(c); m = turn(rot); h = V(size) / 2
    hexa(b, [c + m @ V((h.x if i & 1 else -h.x, h.y if i & 2 else -h.y, h.z if i & 4 else -h.z)) for i in range(8)], art, skip)

def cham(b, c, size, k, art, rot=(0, 0, 0), jit=0.0, seed=1, edge=None, corner=None):
    """a block with cut edges and corners, 26 faces; jit makes it uneven, like a stone"""
    c = V(c); m = turn(rot); h = V(size) / 2; edge = edge or art; corner = corner or edge
    def pt(sx, sy, sz, ax):
        """the corner of the cut that lies on the face of axis ax"""
        q = [sx * (h.x - (k if ax != 0 else 0)), sy * (h.y - (k if ax != 1 else 0)), sz * (h.z - (k if ax != 2 else 0))]
        g = L.seed(seed, sx, sy, sz); j = 1 + (g.random() - .5) * jit * 2
        return c + m @ V((q[0] * j, q[1] * j, q[2] * j))
    for ax in range(3):
        u, w = [(1, 2), (2, 0), (0, 1)][ax]
        for s in (-1, 1):
            sg = lambda a, b_: tuple(s if i == ax else (a if i == u else b_) for i in range(3))
            q4(b, [pt(*sg(-1, -1), ax), pt(*sg(1, -1), ax), pt(*sg(1, 1), ax), pt(*sg(-1, 1), ax)], art, inside=c)
    for ax in range(3):          # the twelve edges run along ax
        u, w = [(1, 2), (2, 0), (0, 1)][ax]
        for s in (-1, 1):
            for t in (-1, 1):
                sg = lambda a: tuple(a if i == ax else (s if i == u else t) for i in range(3))
                q4(b, [pt(*sg(-1), u), pt(*sg(1), u), pt(*sg(1), w), pt(*sg(-1), w)], edge, inside=c)
    for sx in (-1, 1):
        for sy in (-1, 1):
            for sz in (-1, 1): p = [pt(sx, sy, sz, 0), pt(sx, sy, sz, 1), pt(sx, sy, sz, 2)]; q4(b, p + [p[2]], corner, inside=c)

def basis(d, up=None):
    d = V(d).normalized(); up = V(up) if up is not None else (Y if abs(d.y) < .9 else Z)
    s = d.cross(up).normalized(); return d, s, s.cross(d).normalized()

def beam(b, p0, p1, w0, w1, art, t0=None, t1=None, up=None, skip=()):
    """a square rod from p0 to p1, w wide (sideways) and t thick (towards up); skip 0 = the end at p0, 1 = at p1"""
    p0, p1 = V(p0), V(p1); d, s, u = basis(p1 - p0, up); t0 = w0 if t0 is None else t0; t1 = w1 if t1 is None else t1
    c = [(p1 if i & 1 else p0) + u * ((t1 if i & 1 else t0) / 2) * (1 if i & 2 else -1) + s * ((w1 if i & 1 else w0) / 2) * (1 if i & 4 else -1) for i in range(8)]
    hexa(b, c, art, skip)

def rod(b, pts, ws, art, ts=None, up=None, caps=True):
    """rods end to end along a path: the corners of neighbours meet, so there is no gap"""
    pts = [V(p) for p in pts]; ts = ts or ws; rows = []; prev = None
    for i, p in enumerate(pts):
        d = (pts[min(i + 1, len(pts) - 1)] - pts[max(i - 1, 0)]).normalized()
        if prev is None: _, s, u = basis(d, up)
        else: s = (prev - d * prev.dot(d)).normalized(); u = s.cross(d).normalized()
        prev = s; rows.append([p - u * ts[i] / 2 - s * ws[i] / 2, p + u * ts[i] / 2 - s * ws[i] / 2, p + u * ts[i] / 2 + s * ws[i] / 2, p - u * ts[i] / 2 + s * ws[i] / 2])
    for i in range(len(pts) - 1):
        a, c = rows[i], rows[i + 1]; mid = (pts[i] + pts[i + 1]) / 2
        for k in range(4): q4(b, [a[k], c[k], c[(k + 1) % 4], a[(k + 1) % 4]], art, inside=mid)
    if caps:
        for i, j in ((0, 1), (-1, -2)): q4(b, rows[i], art, inside=pts[j])

def lathe(b, rings, n, art, phase=0.0, caps=True, axis=X, alt=None):
    """rings of (along, radius[, up, side]) round an axis"""
    a, s, u = basis(axis, Y if abs(V(axis).y) < .9 else X)
    rows, mids = [], []
    for r in rings:
        along, rad = r[0], r[1]; cu = r[2] if len(r) > 2 else 0; cs = r[3] if len(r) > 3 else 0
        c = a * along + u * cu + s * cs; mids.append(c)
        rows.append([c + (u * math.cos(phase + 2 * math.pi * k / n) + s * math.sin(phase + 2 * math.pi * k / n)) * rad for k in range(n)])
    for i in range(len(rows) - 1):
        for k in range(n):
            j = (k + 1) % n; q4(b, [rows[i][k], rows[i][j], rows[i + 1][j], rows[i + 1][k]], alt if alt and k % 2 else art, inside=(mids[i] + mids[i + 1]) / 2)
    if caps:
        for i, o in ((0, -a), (-1, a)):
            if rings[i][1] > .05: cap(b, rows[i], art, o)

def cap(b, pts, art, out):
    """close a ring of points, two sectors to a face"""
    i = 1
    while i < len(pts) - 1: q4(b, [pts[0], pts[i], pts[i + 1], pts[min(i + 2, len(pts) - 1)]], art, out=out); i += 2

def fan(b, c, pts, art, out):
    """a flat round face: a middle and a rim, two sectors to a face"""
    n = len(pts)
    for k in range(0, n, 2): q4(b, [c, pts[k], pts[(k + 1) % n], pts[(k + 2) % n]], art, out=out)

def torus(b, c, R, n, w, t, art, axis=X, phase=0.0, sq=(1, 1), outer=None):
    """a ring of n straight pieces round `axis`: w = wide across the ring, t = thick along the axis"""
    a, s, u = basis(axis, Y if abs(V(axis).y) < .9 else X); c = V(c)
    def p(k, rad, h): g = phase + 2 * math.pi * k / n; return c + (u * math.cos(g) * sq[0] + s * math.sin(g) * sq[1]) * rad + a * h
    for k in range(n):
        j = k + 1; ri, ro, h = R - w / 2, R + w / 2, t / 2; mid = (p(k, R, 0) + p(j, R, 0)) / 2
        q4(b, [p(k, ro, -h), p(j, ro, -h), p(j, ro, h), p(k, ro, h)], outer or art, inside=mid); q4(b, [p(k, ri, -h), p(j, ri, -h), p(j, ri, h), p(k, ri, h)], art, inside=mid)
        for side in (-h, h): q4(b, [p(k, ri, side), p(j, ri, side), p(j, ro, side), p(k, ro, side)], art, inside=mid)

def pyr(b, base, tip, r, art, n=4, phase=math.pi / 4):
    base, tip = V(base), V(tip); d, s, u = basis(tip - base)
    ring = [base + (u * math.cos(phase + 2 * math.pi * k / n) + s * math.sin(phase + 2 * math.pi * k / n)) * r for k in range(n)]
    for k in range(n): q4(b, [ring[k], ring[(k + 1) % n], tip, tip], art, inside=base + (tip - base) * .2)

def octa(b, c, rx, ry, rz, art):
    c = V(c)
    for sx in (-1, 1):
        for sy in (-1, 1):
            for sz in (-1, 1): q4(b, [c + V((sx * rx, 0, 0)), c + V((0, sy * ry, 0)), c + V((0, 0, sz * rz)), c + V((0, 0, sz * rz))], art, inside=c)

# ================================================================ pictures: a value 0..1 for every pixel, from where it lies on the body
def hsh(i, j, k, s): return np.modf(np.abs(np.sin(i * 127.1 + j * 311.7 + k * 74.7 + s * 53.3) * 43758.5453))[0]
def n3(P, s, seed=0):
    """value noise in space, so that it runs over the seams of the faces; s = one number or three"""
    q = P / np.asarray(s, float) + 31.7; i = np.floor(q); f = q - i; f = f * f * (3 - 2 * f); out = 0
    for a in (0, 1):
        for c in (0, 1):
            for d in (0, 1):
                out = out + hsh(i[..., 0] + a, i[..., 1] + c, i[..., 2] + d, seed) * (f[..., 0] if a else 1 - f[..., 0]) * (f[..., 1] if c else 1 - f[..., 1]) * (f[..., 2] if d else 1 - f[..., 2])
    return out
def cells(P, s, seed=0):
    """voronoi: how far to the next seam, and a number for the cell"""
    q = P / s + 17.3; i = np.floor(q); d1 = np.full(q.shape[:-1], 9.0); d2 = d1.copy(); who = d1 * 0
    for a in (-1, 0, 1):
        for c in (-1, 0, 1):
            for d in (-1, 0, 1):
                ci = i + np.array((a, c, d)); pt = ci + np.stack([hsh(ci[..., 0], ci[..., 1], ci[..., 2], seed + t) for t in (1, 2, 3)], -1)
                e = np.sqrt(((q - pt) ** 2).sum(-1)); new = e < d1; d2 = np.where(new, d1, np.minimum(d2, e)); who = np.where(new, hsh(ci[..., 0], ci[..., 1], ci[..., 2], seed + 9), who); d1 = np.minimum(d1, e)
    return (d2 - d1) * s, who

ARTS = {}
def art(name, edge=1.0, push=.85):
    def deco(fn): ARTS[name] = (fn, edge, push); return fn
    return deco
# the fields a picture is given: P (where), x, y (pixel), w, h, n (the way the face looks)
@art('plain')
def _(P, x, y, w, h, n): return .68 + (n3(P, 2.5) - .5) * .18
@art('flame', edge=.3, push=.3)
def _(P, x, y, w, h, n):
    r = np.hypot(P[..., 1], P[..., 2]); along = np.clip((P[..., 0] + 4) / 12, 0, 1); st = n3(P, (5.0, 1.3, 1.3), 3)
    v = 1.04 - .62 * along - .055 * np.clip(r - 2.6, 0, 4) + (st - .5) * .95
    v = np.where(np.abs(st - .47) < .05, v - .22, v); return np.where((n3(P, 1.3, 5) > .70) & (along < .5) & (r < 4.6), 1.15, v)
@art('ember', edge=.6, push=.3)
def _(P, x, y, w, h, n): return .95 - .25 * ((x < 1) | (y > h - 2))
@art('core', edge=1.0)
def _(P, x, y, w, h, n):
    r = np.maximum(np.abs(x - (w - 1) / 2) / max(w, 1), np.abs(y - (h - 1) / 2) / max(h, 1)) * 2; v = .92 - .55 * r + (n3(P, 2.0, 2) - .5) * .35
    return np.where(np.abs(n3(P, 3.0, 4) - .5) < .04, 1.05, v)
@art('rune', edge=1.0)
def _(P, x, y, w, h, n):
    v = np.full(x.shape, .86); cx, cy = (x - (w - 1) / 2), (y - (h - 1) / 2); dia = np.abs(cx) + np.abs(cy); m = min(w, h) / 2
    v = np.where((dia > m * .55) & (dia < m * .85), .22, v); return np.where(dia < m * .28, 1.08, v)
@art('coreEdge', edge=.5)
def _(P, x, y, w, h, n): return .34 + (n3(P, 2.0, 2) - .5) * .2
@art('rock', edge=1.0, push=1.05)
def _(P, x, y, w, h, n):
    d, who = cells(P, 3.6, 7); v = .46 + (who - .5) * .42 + (n3(P, 1.1, 1) - .5) * .28; v = np.where(d < .42, .12, v); v = np.where((d >= .42) & (d < .95), v + .18, v)
    return np.where(n3(P, .8, 11) > .83, v + .22, v)
@art('rockEdge', edge=.4, push=1.05)
def _(P, x, y, w, h, n): return .66 + (n3(P, 1.1, 1) - .5) * .4
@art('wet', edge=.12, push=.55)
def _(P, x, y, w, h, n):
    r = P[..., 1:].copy(); q = np.sqrt((r ** 2).sum(-1)) + 1e-6; ry, rz = r[..., 0] / q, r[..., 1] / q; ax = P[..., 0]
    v = .42 + .18 * ry + (n3(P, (5.0, 2.2, 2.2), 2) - .5) * .36
    v = np.where(np.abs(n3(P, (6.0, 2.0, 2.0), 4) - .5) < .045, v + .24, v)                                # ripples
    v = np.where((ry < -.72), v + .26, v)                                                                  # light caught in the belly
    spec = ((ry * .80 + np.abs(rz) * .60) > .93) & (ax > -1) & (ax < 5.6) & (q > 1.5); v = np.where(spec, 1.2, v)
    v = np.where(((ry * .2 + np.abs(rz) * .98) > .975) & (ax > 3.4) & (ax < 5.0), 1.15, v)
    return np.where((n3(P, .75, 8) > .80) & (ax > 4.4), 1.2, v)                                           # foam at the head
@art('bead', edge=.3, push=.5)
def _(P, x, y, w, h, n): return np.where((x < w * .5) & (y < h * .5), 1.15, .55 + .2 * (y > h * .6))
@art('ice', edge=1.25, push=.7)
def _(P, x, y, w, h, n):
    a = P[..., 0] * .55 + P[..., 1] * .8 + P[..., 2] * .35; v = .62 + .12 * np.sin(a * .9) + (n3(P, 3.0, 6) - .5) * .25
    v = np.where(np.modf(a / 4.6 + 9)[0] < .16, v + .32, v); return np.where(n3(P, .7, 13) > .85, 1.1, v)
@art('cloud', edge=.35, push=.5)
def _(P, x, y, w, h, n):
    v = .66 + .040 * P[..., 1] + (n3(P, 2.4, 4) - .5) * .42; v = np.where(n3(P, 2.4, 4) > .63, v + .10, v)
    return np.where((y < 2) & (n[1] > -.5), v + .14, v)
@art('steel', edge=.7, push=.7)
def _(P, x, y, w, h, n):
    ax, ay = P[..., 0], P[..., 1]; v = .58 + .26 * np.clip(np.abs(ay) - .5, 0, 2) / 2 + (n3(P, (6.0, .6, 1), 3) - .5) * .22
    v = np.where(np.abs(ay) > 1.75, 1.12, v); v = np.where(np.abs(ay) < .42, .24, v); v = np.where((np.abs(ay) >= .42) & (np.abs(ay) < .85), .82, v)
    return np.where(np.modf((ax + ay * 1.4) / 7.5 + 5)[0] < .09, v + .3, v)
@art('forge', edge=1.2)
def _(P, x, y, w, h, n): return .50 + (n3(P, 1.3, 9) - .5) * .3 + np.where((x % 5 == 2) & (y % 5 == 2), .34, 0)
@art('wrap', edge=.6)
def _(P, x, y, w, h, n): a = np.modf((P[..., 0] + P[..., 1] + P[..., 2]) / 2.1 + 20)[0]; return np.where(a < .22, .10, .34 + .3 * (a > .7))
@art('crescent', edge=.3, push=.45)
def _(P, x, y, w, h, n):
    r = np.sqrt((P[..., 0] + 4.0) ** 2 + ((P[..., 2] * .883 - P[..., 1] * .469) / .85) ** 2); v = .30 + .72 * np.clip((r - 6.2) / 4.2, 0, 1) + (n3(P, (2.0, 2.0, 2.0), 5) - .5) * .12
    v = np.where(np.abs(r - 8.3) < .38, .22, v); return np.where(r > 10.3, 1.15, v)
@art('starA', edge=.8, push=.6)
def _(P, x, y, w, h, n): r = np.hypot(P[..., 1], P[..., 2]); return .98 - .030 * r + (n3(P, 1.5, 3) - .5) * .14
@art('starB', edge=.8, push=.6)
def _(P, x, y, w, h, n): r = np.hypot(P[..., 1], P[..., 2]); return .66 - .026 * r + (n3(P, 1.5, 3) - .5) * .14
@art('starRim', edge=.5, push=.4)
def _(P, x, y, w, h, n): return np.full(x.shape, .36)
@art('glint', edge=.3, push=.3)
def _(P, x, y, w, h, n): return np.full(x.shape, 1.05) - .2 * (y > h * .7)
@art('leaf', edge=.25, push=.65)
def _(P, x, y, w, h, n):
    ax, az = P[..., 0], np.abs(P[..., 2]); v = .56 + (n3(P, 1.6, 5) - .5) * .28
    vein = np.modf((ax - az * .95) / 3.1 + 20)[0]; v = np.where(vein < .17, .25, v); v = np.where((vein >= .17) & (vein < .34), v + .2, v)
    v = np.where(az < .55, 1.05, v); v = np.where((az >= .55) & (az < 1.15), .34, v)
    return v
@art('leafRim', edge=.2, push=.4)
def _(P, x, y, w, h, n): return np.full(x.shape, .98)
@art('stem', edge=.9)
def _(P, x, y, w, h, n): return .48 + (n3(P, (3.0, .7, .7), 5) - .5) * .4
@art('petal', edge=.2, push=.45)
def _(P, x, y, w, h, n):
    r = np.hypot(P[..., 1], P[..., 2]); a = np.arctan2(P[..., 2], P[..., 1]); q = a * 5 / (2 * math.pi); off = np.abs(q - np.round(q)) * 2 * math.pi / 5 * r
    v = .42 + .60 * np.clip((r - 1.2) / 5.2, 0, 1) + (n3(P, 1.3, 2) - .5) * .14; v = np.where((off < .34) & (r < 5.6), v - .22, v); return np.where((np.abs(off - 1.35) < .3) & (r > 2.4) & (r < 5.0), v - .13, v)
@art('petalRim', edge=.1, push=.4)
def _(P, x, y, w, h, n): return np.full(x.shape, 1.02)
STROKE = [(-9.5, 1.4), (1.4, -5.8), (1.4, -1.2), (10.4, -3.0), (-1.6, 6.2), (-1.6, 1.4), (-9.5, 6.2)]
def strokeArt(a, b, scale, off):
    def fn(P, x, y, w, h, n):
        d = near(P - np.array(off), a, b, [(px * scale, py * scale) for px, py in STROKE]); return np.where(d > 1.25 * scale + .15, 1.2, np.where(d > .55, .80, .30))
    return fn
ARTS['boltA'] = (strokeArt(0, 1, 1.0, (0, 0, 0)), 0, .18); ARTS['boltB'] = (strokeArt(0, 2, .62, (-1.6, -.4, 0)), 0, .18)
@art('boltRim', edge=0, push=.4)
def _(P, x, y, w, h, n): return np.full(x.shape, .52)
@art('satin', edge=0, push=.6)
def _(P, x, y, w, h, n):
    e = np.minimum(x, w - 1 - x); a = P[..., 0] * 1.0 + P[..., 1] * .4                 # x runs across the band
    v = .66 + .12 * np.sin(a * .55) + np.where((x + y) % 4 < 1, -.06, 0); v = np.where(e < 1, 1.1, v); v = np.where((e >= 1) & (e < 2), .34, v); return np.where(np.abs(x - (w - 1) / 2) < .6, v + .22, v)
@art('gilt', edge=1.25, push=.8)
def _(P, x, y, w, h, n):
    a = (P[..., 0] - P[..., 1] + P[..., 2]); v = .66 + (n3(P, 2.0, 7) - .5) * .24; return np.where(np.modf(a / 6.5 + 9)[0] < .11, v + .34, v)
@art('runeband', edge=1.0, push=.7)
def _(P, x, y, w, h, n):
    v = np.full(x.shape, .72) + (n3(P, 1.8, 3) - .5) * .2
    if w > 5 and h > 3:
        cx, cy = w // 2, h // 2; dx, dy = x - cx, y - cy; g = int(hsh(P[0, 0, 0], P[0, 0, 1], P[0, 0, 2], 3) * 3)
        mark = ((np.abs(dx) < 1) & (np.abs(dy) <= 2)) | ((np.abs(dx) <= 2) & (dy == (-2 if g == 0 else 0 if g == 1 else 2))) | ((np.abs(dx) == 3) & (np.abs(dy) == (0 if g == 2 else 2)))
        v = np.where(mark, .12, v)
    return v
@art('gem', edge=.3, push=.4)
def _(P, x, y, w, h, n): return np.where((x < w * .55) & (y < h * .55), 1.15, .55)
@art('dial', edge=0, push=.3)
def _(P, x, y, w, h, n):
    r = np.hypot(P[..., 1], P[..., 2]); a = np.arctan2(P[..., 2], P[..., 1]); q = a * 12 / (2 * math.pi); off = np.abs(q - np.round(q)) * 2 * math.pi / 12 * r; big = np.round(q).astype(int) % 3 == 0
    v = np.full(x.shape, .98) + (n3(P, 2.0, 3) - .5) * .08; v = np.where((r > np.where(big, 3.4, 4.2)) & (r < 5.5) & (off < np.where(big, .62, .36)), .16, v)
    v = np.where(np.abs(r - 5.9) < .3, .40, v); return np.where(np.abs(r - 2.3) < .24, .72, v)
@art('brass', edge=1.3, push=.85)
def _(P, x, y, w, h, n): r = np.hypot(P[..., 1], P[..., 2]); return .60 + (n3(P, 1.4, 5) - .5) * .22 + np.where(np.modf(r / 2.3)[0] < .16, -.16, 0)
@art('dark', edge=.5, push=.3)
def _(P, x, y, w, h, n): return np.full(x.shape, .13)
@art('pin', edge=.7, push=.5)
def _(P, x, y, w, h, n): return np.where((x < w / 2) & (y < h / 2), 1.1, .7)
@art('crystalA', edge=1.35, push=.75)
def _(P, x, y, w, h, n):
    a = P[..., 0] * .62 + P[..., 1] + P[..., 2] * .7; v = .72 + (n3(P, 3.5, 2) - .5) * .25 - .014 * (6 - P[..., 0]); v = np.where(np.modf(a / 5.3 + 9)[0] < .13, v + .26, v)
    return np.where(np.abs(np.modf(a / 3.1 + 7)[0] - .5) < .05, v - .2, v)
@art('crystalB', edge=1.35, push=.75)
def _(P, x, y, w, h, n):
    a = P[..., 0] * .62 - P[..., 1] + P[..., 2] * .5; v = .46 + (n3(P, 3.5, 4) - .5) * .25 - .010 * (6 - P[..., 0]); return np.where(np.modf(a / 4.4 + 9)[0] < .12, v + .28, v)
@art('skin', edge=1.15, push=.85)
def _(P, x, y, w, h, n): return .66 + (n3(P, 2.0, 12) - .5) * .20 + (n3(P, .7, 4) - .5) * .10
@art('skinDeep', edge=1.1, push=.85)
def _(P, x, y, w, h, n): return .48 + (n3(P, 2.0, 12) - .5) * .20
@art('knuckle', edge=1.1, push=.85)
def _(P, x, y, w, h, n): v = .74 + (n3(P, 1.4, 12) - .5) * .18; return np.where((y > h * .28) & (y < h * .28 + 1.5) & (np.abs(x - (w - 1) / 2) < w * .28), 1.08, v)
@art('bracer', edge=1.3, push=.85)
def _(P, x, y, w, h, n):
    v = .44 + (n3(P, 1.6, 6) - .5) * .22; a = np.modf(P[..., 0] / 1.9 + 20)[0]; v = np.where(a < .2, .14, v); return np.where((x % 6 == 3) & (y % 6 == 3), 1.05, v)
@art('fur', edge=.45, push=.85)
def _(P, x, y, w, h, n):
    a = n3(P, (3.4, .75, .75), 1); c = n3(P, (2.0, 1.6, 1.6), 2); v = .58 + (a - .5) * .72 + (c - .5) * .22; return np.where(np.abs(a - .44) < .04, v - .2, v)
@art('mane', edge=.5, push=.85)
def _(P, x, y, w, h, n): a = n3(P, (4.0, .65, .65), 8); return .42 + .34 * np.clip((P[..., 0] + 8) / 7, 0, 1) + (a - .5) * .7
@art('eyeglow', edge=0, push=.15)
def _(P, x, y, w, h, n):
    v = np.full(x.shape, 1.15)
    if min(w, h) >= 3: v = np.where((np.abs(x - (w - 1) / 2) < .6) & (y > 0) & (y < h - 1), .08, v)
    return v
@art('tooth', edge=.35, push=.45)
def _(P, x, y, w, h, n): return .98 + (n3(P, 1.0, 2) - .5) * .12 - .25 * (y > h - 2)
@art('maw', edge=.3, push=.4)
def _(P, x, y, w, h, n): return .20 + (n3(P, 1.0, 2) - .5) * .14
@art('bone', edge=.75, push=.8)
def _(P, x, y, w, h, n):
    v = .80 + (n3(P, 2.2, 3) - .5) * .20 + (n3(P, .65, 5) - .5) * .12; cr = n3(P, 3.0, 9); return np.where((np.abs(cr - .5) < .022) & (n3(P, 5.0, 2) > .46), .30, v)
@art('boneFace', edge=.6, push=.6)
def _(P, x, y, w, h, n):
    v = .82 + (n3(P, 2.2, 3) - .5) * .18; ay, az = P[..., 1], np.abs(P[..., 2])
    if n[0] > .7:
        eye = ((az - 2.25) / 1.75) ** 2 + ((ay - .15 - (az - 2.25) * .22) / 1.55) ** 2
        v = np.where(eye < 1.45, .46, v); v = np.where(eye < 1, .07, v)
        v = np.where((ay < -1.3) & (ay > -2.9) & (az < (-1.3 - ay) * .48), .10, v)
    return v
@art('hornLight', edge=.8, push=.6)
def _(P, x, y, w, h, n): return .50 + .62 * np.clip((np.hypot(P[..., 1], P[..., 2]) - 3.0) / 6.0, 0, 1) + (n3(P, 1.0, 6) - .5) * .2
@art('horn', edge=1.0, push=.95)
def _(P, x, y, w, h, n):
    a = P[..., 0] + (n3(P, 1.6, 4) - .5) * 1.6; band = np.modf(a / 2.7 + 20)[0]; v = .50 + .030 * P[..., 0] + (n3(P, (5.0, .8, .8), 6) - .5) * .25
    v = np.where(band < .16, v - .26, v); return np.where((band >= .16) & (band < .36), v + .20, v)
@art('thread', edge=.35, push=.85)
def _(P, x, y, w, h, n):
    a = np.modf((P[..., 1] + P[..., 0] * .12 + P[..., 2] * .10) / 1.35 + 30)[0]; v = .62 + (n3(P, (3.0, 1.0, 3.0), 3) - .5) * .25
    return np.where(a < .30, .24, np.where(a > .68, v + .28, v))
@art('wood', edge=1.2, push=.85)
def _(P, x, y, w, h, n):
    r = np.hypot(P[..., 0], P[..., 2]); v = .50 + (n3(P, (.8, 3.0, .8), 2) - .5) * .3
    if abs(n[1]) > .8: v = np.where(np.modf(r / 1.6)[0] < .3, v - .2, v + .08); v = np.where(r < 1.3, .12, v)
    return v
@art('cord', edge=.3, push=.6)
def _(P, x, y, w, h, n): return .80 + .24 * np.sin((P[..., 0] + P[..., 1] + P[..., 2]) * 2.4)
@art('bark', edge=1.0, push=.9)
def _(P, x, y, w, h, n):
    a = n3(P, (3.2, .8, .8), 4); v = .46 + (a - .5) * .55 + (n3(P, 1.0, 7) - .5) * .18; return np.where(np.abs(a - .5) < .05, .16, v)
@art('bark2', edge=1.0, push=.9)
def _(P, x, y, w, h, n):
    a = n3(P, (3.2, .8, .8), 14); v = .66 + (a - .5) * .50; return np.where(np.abs(a - .5) < .05, .28, v)
@art('thorn', edge=.35, push=.5)
def _(P, x, y, w, h, n): return .62 + .55 * np.clip(1 - (y + .5) / max(h, 1), 0, 1)
@art('tendril', edge=.6, push=.6)
def _(P, x, y, w, h, n): return .88 + (n3(P, 1.0, 3) - .5) * .3
@art('vleaf', edge=.5, push=.5)
def _(P, x, y, w, h, n): return np.where((x < 1.2) | (y > h - 2), 1.05, .76 + (n3(P, 1.2, 3) - .5) * .2)
def pips(spots):
    def fn(P, x, y, w, h, n):
        v = .90 + (n3(P, 2.4, 3) - .5) * .10; r = max(1.15, w * .105)
        for i, j in spots:
            d = np.hypot(x - (w - 1) * (.5 + i * .29), y - (h - 1) * (.5 + j * .29)); v = np.where(d < r + .55, .50, v); v = np.where(d < r, .07, v)
        return v
    return fn
for _n, _s in enumerate((((0, 0),), ((-1, -1), (1, 1)), ((-1, -1), (0, 0), (1, 1)), ((-1, -1), (1, -1), (-1, 1), (1, 1)), ((-1, -1), (1, -1), (0, 0), (-1, 1), (1, 1)), ((-1, -1), (1, -1), (-1, 0), (1, 0), (-1, 1), (1, 1))), 1):
    ARTS['pip%d' % _n] = (pips(_s), 1.0, .75)
@art('dieEdge', edge=.3, push=.8)
def _(P, x, y, w, h, n): return .66 + (n3(P, 2.0, 3) - .5) * .12
@art('sclera', edge=.2, push=.5)
def _(P, x, y, w, h, n):
    v = .94 + (n3(P, 2.0, 3) - .5) * .08; a = np.arctan2(P[..., 2], P[..., 1]) + .28 * np.sin(P[..., 0] * 1.4); back = np.clip((1.0 - P[..., 0]) / 5, 0, 1); return np.where(np.abs(np.sin(a * 3.5)) < .24 * back, .50, v)     # veins running in from the nerve
@art('iris', edge=0, push=.25)
def _(P, x, y, w, h, n):
    r = np.hypot(P[..., 1], P[..., 2]); a = np.arctan2(P[..., 2], P[..., 1]); v = .72 + .28 * np.sin(a * 13) * np.sin(a * 5 + 1) + .16 * (1 - r / 3.8)
    v = np.where(r > 3.25, .14, v); return np.where(np.abs(r - 1.8) < .32, 1.12, v)
@art('lid', edge=.8, push=.9)
def _(P, x, y, w, h, n): return .48 + (n3(P, 1.5, 3) - .5) * .25 + np.where(np.abs(np.abs(P[..., 1]) - 5.0) < .4, -.2, 0)
@art('nerve', edge=.8, push=.8)
def _(P, x, y, w, h, n): return .42 + (n3(P, (3.0, .6, .6), 2) - .5) * .6
@art('brick', edge=1.5, push=.95)
def _(P, x, y, w, h, n):
    v = .58 + (n3(P, 1.7, 3) - .5) * .30 + (n3(P, .6, 8) - .5) * .20; cr = n3(P, 2.6, 21); return np.where((np.abs(cr - .5) < .025) & (n3(P, 6.0, 5) > .55), .16, v)
@art('iron', edge=1.3, push=.9)
def _(P, x, y, w, h, n):
    v = .52 + (n3(P, 1.2, 4) - .5) * .30; return np.where(np.modf((P[..., 0] + P[..., 1] * .7 + P[..., 2] * .9) / 5.6 + 9)[0] < .10, v + .42, v)
def holes(v, a): return v, a
@art('soap', edge=0, push=.25)
def _(P, x, y, w, h, n):
    v = np.full(x.shape, .74); a = ((x % 7 == 3) & (y % 7 == 3))                      # a thin film: only single pixels of it
    g = int(hsh(P[0, 0, 0], P[0, 0, 1], P[0, 0, 2], 5) * 3)
    if g == 0 and min(w, h) > 6: e = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y)); st = ((x + y == min(w, h) // 2 + 1) | (x + y == min(w, h) // 2 + 4)) & (e > 0); v = np.where(st, 1.1, v); a = a | st
    return holes(v, a)
@art('soapRim', edge=0, push=.25)
def _(P, x, y, w, h, n): return np.full(x.shape, 1.0)
@art('lacquer', edge=1.0, push=.95)
def _(P, x, y, w, h, n): v = .56 + (n3(P, 2.4, 3) - .5) * .16; return np.where((y >= 1) & (y < max(2, h * .28)) & (x >= 1) & (x < w * .62), 1.14, v)
@art('barb', edge=.15, push=.6)
def _(P, x, y, w, h, n):
    ax, az = P[..., 0], np.abs(P[..., 2]); a = np.modf((ax - az * 1.15) / 2.6 + 40)[0]; v = .90 - .06 * az
    v = np.where(a < .24, v - .22, v); v = np.where(ax > 4.6 - az * .6, v - .24, v); return np.where(az < .8, .50, v)
@art('quill', edge=.4, push=.6)
def _(P, x, y, w, h, n): return np.full(x.shape, 1.02) - .2 * (y > h * .6)

RAMP = np.array([[int(c[i:i + 2], 16) for i in (0, 2, 4)] for c in '24242C 4A4A55 71717C 9898A0 BDBDC2 DCDCDF F2F2F2 FFFFFF'.split()], float)
HOLES = {}
def paint(f, light):
    h, w = light.shape; y, x = np.mgrid[0:h, 0:w]; s = (x + .5) / w; t = 1 - (y + .5) / h; p = [np.array(q) for q in f['p']]
    P = ((1 - s) * (1 - t))[..., None] * p[0] + (s * (1 - t))[..., None] * p[1] + (s * t)[..., None] * p[2] + ((1 - s) * t)[..., None] * p[3]
    fn, edge, push = ARTS[f['art']]; n = f['n']; v = fn(P, x, y, w, h, n)
    if isinstance(v, tuple): v, HOLES[f['id']] = v
    if edge and w > 2 and h > 2:          # a lit lip along the top and the left, a dark seam along the bottom and the right
        v = v + edge * (.24 * (y == 0) + .12 * (x == 0) - .30 * (y == h - 1) - .18 * (x == w - 1))
    v = v + (light - .62) * push + (L.seed(f['id'], 5).random((h, w)) - .5) * .045
    k = np.clip(v, 0, 1) * (len(RAMP) - 1); i = np.minimum(k.astype(int), len(RAMP) - 2); fr = k - i
    fr = np.round(fr * 2) / 2                                                                  # few steps, hard pixels
    return RAMP[i] * (1 - fr)[..., None] + RAMP[i + 1] * fr[..., None]
L.paint = paint

@art('lit', edge=.25, push=.2)
def _(P, x, y, w, h, n): return .99 + (n3(P, 1.2, 4) - .5) * .12
@art('flameHot', edge=0, push=.12)
def _(P, x, y, w, h, n): return 1.12 - .45 * np.clip((P[..., 0] + 1) / 8, 0, 1) + (n3(P, (4.0, 1.0, 1.0), 6) - .5) * .4
def near(P, a, b, poly):
    '''how far inside the outline of a flat shape a point lies: the two axes a, b of it'''
    q = np.stack([P[..., a], P[..., b]], -1); d = np.full(q.shape[:-1], 1e9)
    for i in range(len(poly)):
        u, w_ = np.array(poly[i], float), np.array(poly[(i + 1) % len(poly)], float); e = w_ - u; t = np.clip(((q - u) @ e) / (e @ e), 0, 1); d = np.minimum(d, np.sqrt((((q - u) - t[..., None] * e) ** 2).sum(-1)))
    return d
STROKE = [(-9.5, 1.4), (1.4, -5.8), (1.4, -1.2), (10.4, -3.0), (-1.6, 6.2), (-1.6, 1.4), (-9.5, 6.2)]          # the outline of the great stroke, x and y

# ================================================================ the 32 bodies (long axis x: foot -8, tip +8)
# tongue: a flame: a round hot heart behind, one long curling tongue and three side licks that leave clear gaps (joints 1 to 3)
b = body('tongue'); licks = [part('lick%d' % (i + 1), -3, 0, 0) for i in range(3)]
cham(b, (-4.6, -.2, 0), (6.8, 7.0, 7.0), 2.4, 'flame', rot=(45, 0, 0))
rod(b, [(-2.6, -.2, 0), (.6, .1, .2), (3.6, 1.2, .1), (6.2, 2.9, -.4), (8.6, 4.2, -.9), (10.2, 3.6, -1.1)], [5.8, 4.6, 3.1, 1.9, .9, .1], 'flame', caps=False)
for i, j in enumerate(licks):
    a = 2.094 * i + 1.05; o = lambda x, rad, da=0: V((x, rad * math.cos(a + da), rad * math.sin(a + da)))
    rod(j, [o(-4.6, 2.4), o(-2.8, 4.8, .1), o(.2, 5.2 + i * .4, .3), o(3.0 + i * .8, 6.6 + i * .5, .5)], [3.4, 2.7, 1.6, .1], 'flame', caps=False)
for c, q in (((5.6, -3.0, 2.0), 1.4), ((8.4, -.6, -2.6), 1.0), ((2.0, 6.2, -1.6), 1.1)): box(b, c, (q, q, q), 'ember', rot=(45, 0, 45))

lit('tongue')
for i in range(3):
    a = 2.094 * i + 2.1; o = lambda x, rad, da=0: V((x, rad * math.cos(a + da), rad * math.sin(a + da)))
    rod(ROOT[0], [o(-7.0, 2.8), o(-4.4, 4.0), o(-1.4, 3.6, .25), o(2.6, 3.0 + i * .3, .5)], [.5, 1.25, .8, .05], 'flameHot', caps=False)

# orb: a cut core with six raised rune plates, four chips on a track (joint 1 turns round x)
b = body('orb'); j = part('track')
cham(b, (0, 0, 0), (10.4, 10.4, 10.4), 2.8, 'core', edge='coreEdge', corner='core')
for ax in range(3):
    for s in (-1, 1):
        c = [0, 0, 0]; c[ax] = s * 5.55; size = [4.4, 4.4, 4.4]; size[ax] = .9; box(b, c, size, 'rune')
for i in range(4):
    a = i * math.pi / 2 + .7; octa(j, ((-2.2 if i % 2 else 2.2), 8.0 * math.cos(a), 8.0 * math.sin(a)), 1.9, 1.9, 1.9, 'glint' if i % 2 else 'core')

# rock: one great uneven stone and three lumps broken into it
b = body('rock')
cham(b, (0, -.3, 0), (11.0, 9.6, 10.4), 2.7, 'rock', rot=(12, 8, -10), jit=.20, seed=3, edge='rockEdge')
cham(b, (4.6, 2.6, 2.6), (6.0, 5.6, 5.6), 1.6, 'rock', rot=(30, 40, 20), jit=.24, seed=4, edge='rockEdge')
cham(b, (-4.0, 3.4, -2.8), (5.4, 4.8, 5.2), 1.4, 'rock', rot=(-20, 15, 35), jit=.24, seed=5, edge='rockEdge')
cham(b, (-2.6, -3.6, 3.4), (4.6, 4.2, 4.6), 1.2, 'rock', rot=(40, -25, 10), jit=.24, seed=6, edge='rockEdge')

# droplet: a heavy round head in front (+x), drawn out to a tail, three beads torn off behind (joint 1)
b = body('droplet'); j = part('beads')
lathe(b, ((-8.6, .10, 1.6), (-6.2, .95, .9), (-3.2, 2.4, .2), (-.2, 4.3), (2.6, 5.4), (5.2, 4.8), (6.9, 3.3), (7.9, .10)), 8, 'wet', phase=math.pi / 8, caps=False)
for c, r in (((-7.6, -2.6, 1.8), 1.7), ((-6.0, 3.6, -1.6), 1.25), ((-9.6, -.6, -2.4), 1.0)): cham(j, c, (r * 2, r * 2, r * 2), r * .55, 'bead')

lit('droplet'); b = ROOT[0]
def skin(x, r, a, h): d = r * math.cos(math.pi / 8) + h; return V((x, d * math.cos(a), d * math.sin(a)))
def wrap_(x, r, a, half, h):          # a strip lying on one facet of the drop
    d = r * math.cos(math.pi / 8) + h; c = V((x, d * math.cos(a), d * math.sin(a))); side = V((0, -math.sin(a), math.cos(a))); return c - side * half, c + side * half
for a in (math.pi / 4, -math.pi / 4):
    for (x0, r0, w0), (x1, r1, w1) in (((-.2, 4.3, .15), (2.6, 5.4, .95)), ((2.6, 5.4, .95), (4.8, 4.95, .65))):
        u0, u1 = wrap_(x0, r0, a, w0, .28); v0, v1 = wrap_(x1, r1, a, w1, .28); q4(b, [u0, u1, v1, v0], 'lit', inside=(x0, 0, 0))
    for x, r, q in ((6.0, 4.1, .9),): box(b, skin(x, r, a, .25), (q, .6, q), 'lit', rot=(math.degrees(a), 0, 0))
for c, q in (((8.2, 1.0, 1.1), 1.3), ((7.7, -.8, -2.0), 1.0), ((-6.9, -1.4, 2.6), .9), ((-10.6, .9, -.9), .7)): box(b, c, (q, q, q), 'lit', rot=(30, 45, 20))

# shard: five broken splinters, one long, four flying beside it
b = body('shard')
def splinter(c, L_, wy, wz, rot, roll):
    c = V(c); m = turn(rot); r = turn((roll, 0, 0))
    def q(x, y, z): return c + m @ (r @ V((x, y, z)))
    tail, tip = q(-L_ * .48, 0, 0), q(L_ * .52, wy * .15, 0)
    mid = [q(-L_ * .10, wy, 0), q(L_ * .06, 0, wz), q(-L_ * .22, -wy * .72, 0), q(L_ * .16, 0, -wz * .8)]
    for k in range(4):
        q4(b, [mid[k], mid[(k + 1) % 4], tip, tip], 'ice', inside=c); q4(b, [mid[(k + 1) % 4], mid[k], tail, tail], 'ice', inside=c)
splinter((1.0, 0, 0), 18.5, 4.0, 2.7, (0, 0, 0), 20)
splinter((-1.8, 4.6, 2.8), 11, 2.7, 1.8, (0, -8, 12), -35)
splinter((-2.6, -4.2, 3.2), 9, 2.4, 1.7, (0, -12, -14), 60)
splinter((-3.6, -1.8, -4.6), 10, 2.5, 1.7, (0, 14, -6), -10)
splinter((-4.4, 3.8, -3.4), 7.5, 2.0, 1.4, (0, 12, 16), 40)

# puff: a billow of blocks, as the clouds of this world
b = body('puff')
for c, q in (((0, 0, 0), (8.4, 7.4, 8.0)), ((4.2, .4, 1.4), (5.6, 5.4, 5.4)), ((-4.0, -.2, -1.2), (6.0, 5.8, 6.0)), ((.8, 3.8, -1.0), (5.4, 4.0, 5.2)), ((-1.6, 2.0, 3.6), (4.6, 4.6, 4.0)), ((1.8, -1.0, -4.2), (4.8, 4.4, 3.8)),
             ((-.6, -3.2, 1.0), (6.0, 2.8, 5.6)), ((5.8, -1.8, -1.8), (3.0, 3.0, 3.0)), ((-6.6, 1.8, 1.6), (2.8, 2.8, 2.8)), ((-2.4, 4.6, 1.6), (2.6, 2.4, 2.6)), ((7.4, 2.0, -.4), (1.8, 1.8, 1.8)), ((-7.8, -2.2, -2.0), (1.8, 1.8, 1.8))):
    box(b, c, q, 'cloud')

# blade: a broad sword, point at +x, the flat of it upright
b = body('blade')
def bladering(x, hy, hz): return [V((x, hy, 0)), V((x, 0, hz)), V((x, -hy, 0)), V((x, 0, -hz))]
r0, r1, r2 = bladering(-3.4, 2.4, 1.1), bladering(4.6, 2.3, .95), bladering(9.6, 0, 0)
for k in range(4):
    j_ = (k + 1) % 4; q4(b, [r0[k], r0[j_], r1[j_], r1[k]], 'steel', inside=(0, 0, 0)); q4(b, [r1[k], r1[j_], r2[0], r2[0]], 'steel', inside=(3, 0, 0))
box(b, (-4.3, 0, 0), (1.7, 8.4, 3.0), 'forge'); box(b, (-3.6, 5.0, 0), (1.9, 1.9, 2.6), 'forge', rot=(0, 0, -25)); box(b, (-3.6, -5.0, 0), (1.9, 1.9, 2.6), 'forge', rot=(0, 0, 25))
box(b, (-4.3, 0, 0), (2.2, 2.6, 3.6), 'gem')
box(b, (-4.3, 0, 0), (1.5, 2.2, 7.4), 'forge')
box(b, (-6.9, 0, 0), (3.6, 1.8, 1.8), 'wrap'); cham(b, (-9.3, 0, 0), (2.4, 3.0, 3.0), .8, 'forge')

# crescent: a thick curved edge, its horns swept back, and a thinner one in its wake
b = body('crescent')
def moon(cx, R, deep, thick, a1, n, y=0.0):
    rows = []
    for i in range(n + 1):
        a = -a1 + 2 * a1 * i / n; k = max(0.0, math.cos(a * math.pi / 2 / a1)) ** .7
        def p(rad, h): return turn((28, 0, 0)) @ V((cx + math.cos(a) * rad, h + y, math.sin(a) * rad * .85))
        rows.append([p(R + .06, 0), p(R - deep * k * .42, thick * k / 2), p(R - deep * k, 0), p(R - deep * k * .42, -thick * k / 2)])
    for i in range(n):
        u, w_ = rows[i], rows[i + 1]; mid = sum(u + w_, V((0, 0, 0))) / 8
        for k in range(4): q4(b, [u[k], u[(k + 1) % 4], w_[(k + 1) % 4], w_[k]], 'crescent', inside=mid)
moon(-4.0, 11.0, 6.8, 6.0, 1.42, 10)
moon(-6.6, 8.6, 3.2, 3.0, 1.15, 7, -1.6)

# star: five points, facing the way it flies (+x), swelling to a point in front and behind
b = body('star')
def pt(i, r, x=0): a = i * math.pi / 5; return V((x, math.cos(a) * r, math.sin(a) * r))
for s in (1, -1):
    apex = V((3.4 * s, 0, 0))
    for i in range(10):
        outer = i if i % 2 == 0 else i + 1; inner = i + 1 if i % 2 == 0 else i
        q4(b, [apex, pt(inner, 3.9, .8 * s), pt(outer, 9.0, .5 * s), pt(outer, 9.0, .5 * s)], 'starA' if (i % 2 == 0) == (s > 0) else 'starB', out=(s, 0, 0))
for i in range(10):
    ra, rb = (9.0, 3.9) if i % 2 == 0 else (3.9, 9.0); xa, xb = (.5, .8) if i % 2 == 0 else (.8, .5)
    q4(b, [pt(i, ra, -xa), pt(i + 1, rb, -xb), pt(i + 1, rb, xb), pt(i, ra, xa)], 'starRim', inside=(0, 0, 0))
for c, r in (((-1.5, 6.6, 5.6), 1.5), ((1.5, -7.6, 2.2), 1.2), ((0, 3.4, -8.2), 1.0)): octa(b, c, r * .7, r * 1.5, r, 'glint')

# flake: a six armed crystal of snow, facing +x
b = body('flake')
cham(b, (0, 0, 0), (2.8, 5.0, 5.0), 1.3, 'ice')
for i in range(6):
    a = i * math.pi / 3; d = V((0, math.cos(a), math.sin(a))); q = V((0, -math.sin(a), math.cos(a)))
    beam(b, d * 1.8, d * 9.2, 1.7, .9, 'ice', 1.6, .9, up=X, skip=(0,))
    for s in (1, -1): beam(b, d * 4.6, d * 7.4 + q * 2.7 * s, 1.25, .5, 'ice', 1.2, .6, up=X, skip=(0,))
    box(b, d * 9.6, (1.2, 1.3, 1.3), 'glint', rot=(math.degrees(a) + 45, 0, 0))

# leaf: one broad leaf folded along its rib, stem behind
b = body('leaf')
xs = (-5.6, -3.8, -1.6, .8, 3.2, 5.4, 7.2, 9.2); ws = (.4, 4.4, 6.2, 6.4, 5.4, 3.8, 2.2, 0)
def lp(i, s, under=0.0):
    x = xs[i]; w_ = ws[i] * (1.0 if i % 2 else .90); return V((x, -.6 + w_ * .42 - (x / 9.2) ** 2 * 1.4 - under, w_ * s))
def rib(i, under=0.0): return V((xs[i], -.6 - (xs[i] / 9.2) ** 2 * 1.4 - under, 0))
for i in range(len(xs) - 1):
    for s in (1, -1):
        q4(b, [rib(i), rib(i + 1), lp(i + 1, s), lp(i, s)], 'leaf', out=(0, 1, 0)); q4(b, [rib(i, .7), rib(i + 1, .7), lp(i + 1, s, .5), lp(i, s, .5)], 'leaf', out=(0, -1, 0))
        q4(b, [lp(i, s), lp(i + 1, s), lp(i + 1, s, .5), lp(i, s, .5)], 'leafRim', out=(0, 0, s))
rod(b, [(-9.6, -3.4, .8), (-7.6, -2.2, .2), (-5.4, -1.2, 0)], [1.1, 1.2, 1.3], 'stem')
rod(b, [rib(0) + V((0, .25, 0)), rib(2) + V((0, .4, 0)), rib(4) + V((0, .4, 0)), rib(6) + V((0, .25, 0))], [1.2, 1.0, .8, .3], 'stem', caps=False)

# blossom: five notched petals opening towards +x, stamens in the middle
b = body('blossom')
for i in range(5):
    a = i * 2 * math.pi / 5; d = V((0, math.cos(a), math.sin(a))); q = V((0, -math.sin(a), math.cos(a)))
    def p(r, side, lift): return d * r + q * side + X * lift
    base, notch = p(.9, 0, -.6), p(7.3, 0, 1.6)
    for s in (1, -1):
        low_, mid_, tip_ = p(3.6, 1.7 * s, .5), p(6.6, 3.1 * s, 1.4), p(9.0, 1.7 * s, 2.5)
        for back, way in ((0.0, 1), (.7, -1)):
            o = X * -back
            q4(b, [base + o, low_ + o, mid_ + o, notch + o], 'petal', out=(way, 0, 0)); q4(b, [notch + o, mid_ + o, tip_ + o, tip_ + o], 'petal', out=(way, 0, 0))
        for u, w_ in ((base, low_), (low_, mid_), (mid_, tip_), (tip_, notch)): q4(b, [u, w_, w_ - X * .7, u - X * .7], 'petalRim', inside=d * 5 + X * .8)
cham(b, (.2, 0, 0), (2.6, 3.4, 3.4), 1.0, 'pin')
for i in range(5):
    a = i * 2 * math.pi / 5 + .63; d = V((0, math.cos(a), math.sin(a)))
    end = V((4.2, 0, 0)) + d * 2.8; beam(b, d * .8 + X * 1.0, end, .5, .5, 'quill', skip=(0, 1)); box(b, end, (1.2, 1.2, 1.2), 'glint', rot=(45, 0, 45))

# bolt: the thick broken stroke of lightning (upright), a smaller one crossing it flat, so that it has its shape from every side
b = body('bolt')
def stroke(poly_art, scale, m, off, thick):
    pts = [m @ V((px * scale, py * scale, 0)) + V(off) for px, py in STROKE]; up = m @ V((0, 0, thick / 2))
    A, B_, C, D, E, F_, G = pts; mid = (B_ + C + E + F_) / 4
    for way in (1, -1):
        for quad_ in ((A, B_, F_, G), (B_, C, E, F_), (C, D, E, E)): q4(b, [v + up * way for v in quad_], poly_art, out=up * way)
    for i in range(7):
        u, w_ = pts[i], pts[(i + 1) % 7]; d = w_ - u; out = d.cross(up).normalized()
        q4(b, [u - up, w_ - up, w_ + up, u + up], 'boltRim', out=out if out.dot((u + w_) / 2 - (mid if i not in (0, 6) else (A + G + F_) / 3)) > 0 else -out)
stroke('boltA', 1.0, turn((0, 0, 0)), (0, 0, 0), 2.6)
stroke('boltB', .62, turn((90, 0, 0)), (-1.6, -.4, 0), 1.8)
for c, q in (((5.4, 4.2, 2.4), 1.2), ((-6.0, -4.4, -2.6), 1.4), ((8.0, .8, -2.4), .9)): box(b, c, (q, q, q), 'glint', rot=(45, 0, 45))

# ribbon: a broad band that twists as it goes, forked at the tail, a thin one wound with it
b = body('ribbon')
def band(n, x0, x1, amp, phase, half, twist, thick, fork):
    rows = []
    for i in range(n + 1):
        u = i / n; x = x0 + (x1 - x0) * u; a = u * 6.6 + phase; c = V((x, amp * math.sin(a), amp * .45 * math.cos(a))); r = twist * u + phase
        side = V((0, math.cos(r), math.sin(r))); up = V((0, -math.sin(r), math.cos(r))); w_ = half * (.45 + .55 * math.sin(math.pi * min(1, u * .8 + .2)) ) if i < n else .25
        rows.append((c, side * w_, up * thick / 2))
    for i in range(n):
        (c0, s0, u0), (c1, s1, u1) = rows[i], rows[i + 1]; mid = (c0 + c1) / 2
        if i == 0 and fork:
            for s in (1, -1):
                t = c0 - X * 2.0 + s0 * s * 1.5
                for off, way in ((u0, 1), (-u0, -1)): q4(b, [t + off, c0 + s0 * s + off, c0 + s0 * s * .05 + off, c0 + s0 * s * .05 + off], 'satin', out=u0 * way)
        for off0, off1, way in ((u0, u1, 1), (-u0, -u1, -1)): q4(b, [c0 - s0 + off0, c0 + s0 + off0, c1 + s1 + off1, c1 - s1 + off1], 'satin', out=u0 * way)
        for s in (1, -1): q4(b, [c0 + s0 * s - u0, c1 + s1 * s - u1, c1 + s1 * s + u1, c0 + s0 * s + u0], 'gilt', out=s0 * s)
band(13, -7.8, 9.6, 3.1, 0.4, 3.2, 1.7, .9, True)
band(10, -9.4, 5.4, 4.6, 3.6, 1.0, 2.2, .7, False)

# ring: a heavy graven ring facing +x, four stones in it, a thinner ring tumbling inside (joint 1)
b = body('ring'); j = part('inner')
torus(b, (0, 0, 0), 7.4, 12, 2.8, 2.8, 'runeband', phase=math.pi / 12, outer='runeband')
for i in range(4):
    a = i * math.pi / 2; c = V((0, math.cos(a) * 8.9, math.sin(a) * 8.9)); box(b, c, (3.6, 2.6, 2.6), 'brass', rot=(math.degrees(a), 0, 0)); box(b, c + c.normalized() * 1.5, (1.8, 1.4, 1.4), 'gem', rot=(math.degrees(a), 0, 45))
torus(j, (0, 0, 0), 4.3, 10, 1.3, 1.3, 'gilt', axis=V((.55, .85, 0)))

# clock: a pocket watch, a dial before and behind, hands on joints 1 (long) and 2 (short)
b = body('clock'); long_ = part('long'); short_ = part('short')
def disc(r, x): return [V((x, math.cos(i * math.pi / 6) * r, math.sin(i * math.pi / 6) * r)) for i in range(12)]
for s in (1, -1): fan(b, V((1.2 * s, 0, 0)), disc(6.4, 1.2 * s), 'dial', (s, 0, 0))
torus(b, (0, 0, 0), 7.2, 12, 1.8, 3.6, 'brass')
box(b, (0, 8.6, 0), (2.2, 1.6, 2.0), 'brass'); torus(b, (0, 10.0, 0), 1.6, 6, .9, 1.0, 'gilt')
box(b, (0, 6.2, 6.2), (1.8, 2.0, 2.0), 'brass', rot=(45, 0, 0))
for s in (1, -1):
    box(long_, (1.7 * s, 2.0, 0), (.6, 5.8, 1.0), 'dark'); box(short_, (1.45 * s, 0, 1.5), (.5, 1.3, 4.2), 'dark')
    box(b, (1.9 * s, 0, 0), (1.0, 1.6, 1.6), 'pin')

# crystal: a cluster of six sided points on a lump of stone
b = body('crystal')
def point(base, d, r, long, tip, roll=0.0):
    base = V(base); d, s, u = basis(d)
    def rg(t, rad): return [base + d * t + (u * math.cos(roll + k * math.pi / 3) + s * math.sin(roll + k * math.pi / 3)) * rad for k in range(6)]
    a, c = rg(0, r * .8), rg(long, r); apex = base + d * (long + tip)
    for k in range(6):
        j_ = (k + 1) % 6; mid = base + d * long * .5; q4(b, [a[k], a[j_], c[j_], c[k]], 'crystalA' if k % 2 else 'crystalB', inside=mid); q4(b, [c[k], c[j_], apex, apex], 'crystalB' if k % 2 else 'crystalA', inside=mid)
point((-5.8, 0, 0), (1, .04, 0), 3.2, 10.0, 4.8, .2)
point((-5.4, 1.2, .8), (.72, .62, .30), 2.0, 7.2, 3.0, .5)
point((-5.4, -1.0, 1.4), (.76, -.45, .50), 1.8, 6.0, 2.6, .1)
point((-5.4, -.6, -1.4), (.70, -.30, -.66), 2.1, 6.6, 2.8, .9)
point((-5.6, 1.0, -1.0), (.45, .70, -.55), 1.4, 4.6, 2.2, .4)
cham(b, (-7.0, 0, 0), (3.8, 6.4, 6.4), 1.6, 'rock', rot=(20, 0, 0), jit=.25, seed=9, edge='rockEdge')

# fist: knuckles to +x, four fingers with deep gaps between them, the thumb laid across, a narrow wrist with a banded cuff
b = body('fist')
box(b, (-1.0, .4, 0), (4.6, 7.4, 10.4), 'skin')
for i, z in enumerate((-3.75, -1.25, 1.25, 3.75)):
    e = (.2, .9, .6, -.5)[i]
    box(b, (2.6 + e, 2.6, z), (3.6, 4.0, 2.1), 'knuckle'); box(b, (4.7 + e, 2.5, z), (.9, 2.8, 1.7), 'knuckle')                       # the first joint, out in front
    box(b, (3.4 + e, -1.0, z), (2.8, 2.8, 1.95), 'skin'); box(b, (1.6 + e, -3.3, z), (3.6, 1.7, 1.95), 'skinDeep')      # curled down and back
    box(b, (.6, 5.0, z), (2.8, 1.8, 1.6), 'knuckle')
box(b, (2.6, -1.0, 0), (1.0, 5.0, 9.6), 'maw')
box(b, (.2, -2.2, -6.5), (4.4, 3.6, 2.8), 'skin', rot=(0, 0, -12)); box(b, (3.9, -3.4, -4.4), (2.8, 2.7, 5.0), 'knuckle', rot=(0, 34, 0))
box(b, (-4.6, -.2, 0), (2.8, 4.2, 4.8), 'skin'); box(b, (-6.6, -.2, 0), (2.2, 4.8, 5.6), 'bracer'); box(b, (-5.4, -.2, 0), (.8, 5.6, 6.4), 'forge'); box(b, (-7.9, -.2, 0), (.8, 5.6, 6.4), 'forge')

# beast: the head of a hunting beast, jaws open (joint 1), a mane swept back
b = body('beast'); j = part('jaw', -.5, -2.2, 0)
box(b, (-1.4, .9, 0), (6.8, 7.0, 8.8), 'fur')
box(b, (4.6, -.1, 0), (5.4, 3.6, 5.0), 'fur'); box(b, (7.3, 1.2, 0), (1.6, 1.7, 2.8), 'dark'); box(b, (4.4, 2.0, 0), (4.8, 1.0, 2.4), 'fur')
box(b, (2.6, -2.3, 0), (6.0, .8, 4.4), 'maw')
for s in (1, -1):
    box(b, (2.5, 3.4, 2.7 * s), (2.0, 1.4, 4.2), 'mane', rot=(-20 * s, 0, 0))                                   # brow
    box(b, (2.1, 1.7, 2.9 * s), (.5, 2.4, 3.2), 'maw', rot=(-14 * s, 0, 0))                                     # the dark round the eye
    box(b, (-.6, -.8, 4.9 * s), (4.2, 4.0, 1.8), 'mane', rot=(0, -12 * s, 0))                                   # cheek
    pyr(b, (-1.2, 3.8, 3.2 * s), (-2.4, 10.0, 5.2 * s), 2.5, 'fur'); pyr(b, (-.4, 4.6, 3.4 * s), (-1.3, 8.4, 4.6 * s), 1.2, 'maw')
for i in range(9):
    a = -2.2 + i * 4.4 / 8; base = V((-3.8, .7 + math.cos(a) * 2.6, math.sin(a) * 3.4)); tip = V((-9.6 + (i % 2) * 1.6, .7 + math.cos(a) * 4.6, math.sin(a) * 5.8))
    pyr(b, base, tip, 2.3, 'mane')
pyr(b, (-1.0, -2.4, 0), (-3.6, -6.4, 0), 2.0, 'mane')
box(j, (2.9, -3.9, 0), (7.0, 1.7, 4.4), 'fur'); box(j, (2.9, -2.95, 0), (6.4, .3, 3.6), 'maw')
lit('beast'); b = ROOT[0]; j = part('jaw', -.5, -2.2, 0)
for s in (1, -1):
    box(b, (2.6, 1.8, 2.9 * s), (.6, 1.3, 2.2), 'eyeglow', rot=(-18 * s, 0, 0))
    pyr(b, (6.4, -1.7, 1.8 * s), (6.8, -4.9, 1.8 * s), 1.0, 'lit'); pyr(b, (4.2, -1.8, 2.3 * s), (4.2, -3.3, 2.3 * s), .6, 'lit')
    pyr(j, (5.6, -3.0, 1.6 * s), (5.8, -.6, 1.6 * s), .9, 'lit'); pyr(j, (3.6, -3.0, 1.9 * s), (3.6, -1.7, 1.9 * s), .55, 'lit')

# skull: facing +x, deep sockets with a spark in each, the jaw on joint 1
b = body('skull'); j = part('jaw', -1.0, -2.6, 0)
cham(b, (-1.0, 1.8, 0), (11.0, 9.4, 10.4), 3.0, 'bone')
box(b, (3.9, -.3, 0), (1.6, 6.0, 8.0), 'boneFace')
box(b, (4.4, 2.9, 0), (1.8, 1.6, 9.0), 'bone')
for s in (1, -1):
    box(b, (3.8, -2.6, 3.9 * s), (2.6, 2.0, 2.2), 'bone', rot=(20 * s, 0, 0))
box(b, (2.0, -3.6, 0), (3.0, 1.2, 6.4), 'maw')
box(j, (1.9, -6.6, 0), (5.6, 1.7, 6.0), 'bone')
for s in (1, -1): box(j, (-.6, -4.8, 3.4 * s), (2.2, 3.6, 1.1), 'bone', rot=(0, 0, 18))
lit('skull'); b = ROOT[0]; j = part('jaw', -1.0, -2.6, 0)
for s in (1, -1): box(b, (4.95, .1, 2.25 * s), (.5, 1.2, 1.2), 'lit', rot=(45, 0, 0))
for i in range(5): box(b, (4.0, -4.0, -2.4 + i * 1.2), (1.1, 1.8, .85), 'lit', skip=(3,)); box(j, (4.1, -5.3, -2.4 + i * 1.2), (1.0, 1.3, .8), 'lit', skip=(2,))

# spike: a long horn point on a knotted collar, a short one behind, four thorns that stand out round it
b = body('spike')
lathe(b, ((-5.6, 3.6), (-1.0, 2.9), (4.0, 1.5), (10.0, 0)), 6, 'horn', caps=False)
torus(b, (-5.6, 0, 0), 3.4, 8, 2.2, 2.4, 'horn')
pyr(b, (-5.8, 0, 0), (-10.4, 0, 0), 3.0, 'horn', n=6, phase=0)
for i in range(4):
    a = i * math.pi / 2 + .6; d = V((0, math.cos(a), math.sin(a)))
    pyr(b, V((-5.4, 0, 0)) + d * 2.6, V((-1.6 if i % 2 else 1.6, 0, 0)) + d * (8.6 if i % 2 else 9.6), 2.0, 'hornLight')

# gear: a cog facing +x, eight teeth, open spokes
b = body('gear')
torus(b, (0, 0, 0), 5.8, 16, 2.6, 3.0, 'brass', phase=math.pi / 16)
for i in range(8):
    a = i * math.pi / 4; d = V((0, math.cos(a), math.sin(a))); beam(b, d * 6.9, d * 9.4, 3.2, 2.1, 'brass', 2.8, 2.4, up=X, skip=(0,))
for i in range(4):
    a = i * math.pi / 2 + math.pi / 4; d = V((0, math.cos(a), math.sin(a))); beam(b, d * 1.6, d * 4.8, 1.6, 1.6, 'brass', 1.8, 1.8, up=X, skip=(0, 1))
torus(b, (0, 0, 0), 2.1, 8, 1.5, 4.2, 'gilt', phase=math.pi / 8); box(b, (0, 0, 0), (5.0, 1.3, 1.3), 'dark', rot=(45, 0, 0))

# thread: a full spool standing, its end trailing back, a needle through it
b = body('thread')
def octring(y, r, x=0): return [V((x + math.cos(i * math.pi / 4 + math.pi / 8) * r, y, math.sin(i * math.pi / 4 + math.pi / 8) * r)) for i in range(8)]
def can(y0, y1, r0, r1, side, ends=None):
    a, c = octring(y0, r0, 1), octring(y1, r1, 1); mid = V((1, (y0 + y1) / 2, 0))
    for k in range(8): j_ = (k + 1) % 8; q4(b, [a[k], a[j_], c[j_], c[k]], side, inside=mid)
    if ends: cap(b, a, ends, V((0, -1, 0))); cap(b, c, ends, V((0, 1, 0)))
for s in (1, -1): can(s * 4.6, s * 6.4, 6.2, 5.6, 'wood', 'wood')
can(-4.6, -1.6, 4.4, 4.9, 'thread'); can(-1.6, 1.8, 4.9, 5.1, 'thread'); can(1.8, 4.6, 5.1, 4.3, 'thread')
rod(b, [(1.0, -2.6, 5.0), (-3.0, -3.2, 4.6), (-5.8, -1.4, 2.0), (-7.6, 1.6, -.6), (-9.0, 1.2, -3.0), (-11.0, -1.4, -2.2)], [1.0, 1.0, 1.0, .9, .9, .7], 'cord')
beam(b, (-4.2, -7.4, -4.6), (7.8, 6.6, 4.6), .9, .9, 'iron', skip=(1,)); pyr(b, (7.8, 6.6, 4.6), (10.0, 9.2, 6.3), .65, 'iron')
torus(b, (-4.7, -8.0, -5.0), .9, 6, .6, .6, 'iron', axis=V((.55, -.2, -.8)))

# vine: a stout cane in a long wave with a curled tip, a pale tendril wound round it, long thorns and two broad leaves
b = body('vine')
def cane(x): return V((x, 2.4 * math.sin(x * .36), 2.4 * math.cos(x * .36)))
pts = [cane(x) for x in (-9.6, -7.0, -4.4, -1.8, .8, 3.4, 6.0)]
curl = pts[-1]; pts += [curl + V((2.2, 1.0, -.6)), curl + V((2.6, 3.2, -1.2)), curl + V((.8, 4.4, -1.6)), curl + V((-.6, 3.0, -1.6))]
rod(b, pts, [3.0, 2.9, 2.7, 2.5, 2.3, 2.0, 1.7, 1.3, 1.0, .8, .4], 'bark')
rod(b, [cane(x) + V((0, math.cos(x * 1.05) * 2.5, math.sin(x * 1.05) * 2.5)) for x in (-8.4, -6.6, -4.8, -3.0, -1.2, .6, 2.4, 4.2)], [1.0, 1.0, 1.0, .9, .9, .8, .7, .4], 'tendril')
for i, x in enumerate((-8.0, -5.6, -3.0, -.4, 2.4, 5.2)):
    a = i * 2.3 + .4; d = V((0, math.cos(a), math.sin(a))); c = cane(x)
    pyr(b, c + d * 1.0, c + d * 4.6 + X * 1.6, 1.15, 'thorn')
for x, a in ((-4.0, 2.2), (2.0, 5.2)):
    d = V((0, math.cos(a), math.sin(a))); q = V((0, -math.sin(a), math.cos(a))); c = cane(x)
    base, end = c + d * 1.2, c + d * 6.6 + X * 3.8
    for s in (1, -1):
        mid = (base + end) / 2 + q * 3.0 * s - X * .6 + d * .6
        q4(b, [base, mid, end, end], 'vleaf', out=d); q4(b, [base - d * .4, mid - d * .4, end - d * .4, end - d * .4], 'vleaf', out=-d)

# dice: two dice tumbling, the great one and a small one ahead of it
b = body('dice')
def die(c, size, rot, faces):
    c = V(c); m = turn(rot); h = size / 2; k = size * .11; a = h - k
    for (ax, s), n in zip(((0, 1), (0, -1), (1, 1), (1, -1), (2, 1), (2, -1)), faces):
        u, w_ = [(1, 2), (2, 0), (0, 1)][ax]
        def p(i, j): q = [0, 0, 0]; q[ax] = s * h; q[u] = i * a; q[w_] = j * a; return c + m @ V(q)
        q4(b, [p(-1, -1), p(1, -1), p(1, 1), p(-1, 1)], 'pip%d' % n, inside=c)
    for ax in range(3):
        u, w_ = [(1, 2), (2, 0), (0, 1)][ax]
        for s in (1, -1):
            for t in (1, -1):
                def p(i, on): q = [0, 0, 0]; q[ax] = i * a; q[u] = s * (h if on == u else a); q[w_] = t * (h if on == w_ else a); return c + m @ V(q)
                q4(b, [p(-1, u), p(1, u), p(1, w_), p(-1, w_)], 'dieEdge', inside=c)
    for sx in (1, -1):
        for sy in (1, -1):
            for sz in (1, -1):
                def p(on): q = [sx * (h if on == 0 else a), sy * (h if on == 1 else a), sz * (h if on == 2 else a)]; return c + m @ V(q)
                q4(b, [p(0), p(1), p(2), p(2)], 'dieEdge', inside=c)
die((-1.4, -.6, -1.4), 9.6, (24, 32, 16), (5, 2, 6, 1, 3, 4))
die((5.4, 3.8, 4.4), 5.6, (-30, -20, 38), (2, 5, 3, 4, 6, 1))

# eye: a great eye looking to +x, lids on joints 1 and 2 (bend z), a trailing nerve behind
b = body('eye'); up_ = part('lidUp'); low = part('lidLow')
lathe(b, ((5.0, 3.9), (6.1, 3.3), (6.7, 1.9)), 10, 'iris', phase=math.pi / 10, caps=False)
fan(b, V((6.9, 0, 0)), [V((6.7, math.cos(i * math.pi / 5 + math.pi / 10) * 1.9, math.sin(i * math.pi / 5 + math.pi / 10) * 1.9)) for i in range(10)], 'iris', (1, 0, 0))
box(b, (7.05, 0, 0), (.4, 3.4, 1.4), 'dark')
def lid(j_, s):
    rows = []
    for el in (38, 58, 80):
        row = []
        for az in (-105, -63, -21, 21, 63, 105):
            e, a = math.radians(el), math.radians(az); r = 7.0
            row.append(V((r * math.cos(e) * math.cos(a), s * r * math.sin(e) * (1 if el > 38 else 1), r * math.cos(e) * math.sin(a))))
        rows.append(row)
    for i in range(2):
        for k in range(5): q4(j_, [rows[i][k], rows[i][k + 1], rows[i + 1][k + 1], rows[i + 1][k]], 'lid', inside=(0, 0, 0))
    top = V((-.4, s * 7.2, 0))
    for k in range(5): q4(j_, [rows[2][k], rows[2][k + 1], top, top], 'lid', inside=(0, 0, 0))
    for k in range(1, 5):
        p = (rows[0][k] + rows[0][k - 1]) / 2
        if p.x > 0: pyr(j_, p, p * 1.16 + V((2.4, s * 1.4, 0)), .65, 'dark')
lid(up_, 1); lid(low, -1)
rod(b, [(-5.4, 0, 0), (-7.6, -.8, .8), (-9.4, .2, -.4), (-11.2, -.6, -1.6)], [2.4, 1.6, 1.2, .5], 'nerve')

lit('eye'); b = ROOT[0]
lathe(b, ((-5.6, 2.6), (-3.4, 5.0), (0, 6.1), (3.4, 5.0), (5.2, 3.3)), 10, 'sclera', phase=math.pi / 10)
box(b, (7.3, 1.0, .9), (.3, 1.2, 1.2), 'lit'); box(b, (7.3, -.8, -.9), (.3, .55, .55), 'lit')

# wall: a piece of battlement facing +x, stone on stone, merlons on top
b = body('wall')
for row, (y, cuts) in enumerate(((-5.4, (-8.6, -3.8, 1.8, 8.6)), (-1.8, (-8.6, -6.0, -.8, 4.6, 8.6)), (1.8, (-8.6, -3.0, 2.8, 8.6)))):
    for i in range(len(cuts) - 1):
        d = ((row * 3 + i * 5) % 4) * .28; box(b, (d / 2, y, (cuts[i] + cuts[i + 1]) / 2), (3.6 + d, 3.45, cuts[i + 1] - cuts[i] - .18), 'brick')
box(b, (.1, 4.1, 0), (4.8, 1.2, 18.0), 'brick')
for z, h in ((-7.0, 4.0), (0, 4.4), (7.0, 3.8)): box(b, (.1, 4.7 + h / 2, z), (3.8, h, 4.0), 'brick'); box(b, (.1, 5.1 + h, z), (4.4, .9, 4.6), 'forge')

# key: an old ornate key, its bit to +x
b = body('key')
torus(b, (-5.6, 0, 0), 3.5, 8, 2.0, 2.4, 'gilt', axis=Z, phase=math.pi / 8)
for a in (90, 180, 270): d = V((math.cos(math.radians(a)), math.sin(math.radians(a)), 0)); cham(b, V((-5.6, 0, 0)) + d * 5.2, (2.0, 2.0, 2.0), .6, 'brass')
octa(b, (-5.6, 0, 0), 1.8, 2.3, 1.8, 'gem')
beam(b, (-2.4, 0, 0), (9.0, 0, 0), 2.0, 2.0, 'gilt')
box(b, (-1.6, 0, 0), (1.2, 3.4, 3.4), 'brass'); box(b, (-1.6, 0, 0), (.9, 1.3, 7.2), 'gilt'); box(b, (.4, 0, 0), (.8, 2.8, 2.8), 'brass'); box(b, (9.6, 0, 0), (1.4, 2.6, 2.6), 'brass', rot=(45, 0, 0))
box(b, (7.7, -2.8, 0), (1.9, 4.0, 1.5), 'gilt'); box(b, (5.0, -2.3, 0), (1.6, 3.0, 1.5), 'gilt'); box(b, (6.35, -3.2, 0), (1.2, 1.3, 1.5), 'gilt')

# chain: three heavy links along x, turned against each other
b = body('chain')
def link(j_, cx, turned):
    u = V((0, 1, 0)) if not turned else V((0, 0, 1)); w = V((0, 0, 1)) if not turned else V((0, -1, 0))
    pts = [(-1.8, 3.1), (1.8, 3.1), (3.6, 1.6), (3.6, -1.6), (1.8, -3.1), (-1.8, -3.1), (-3.6, -1.6), (-3.6, 1.6)]
    for h_, k in ((0, 1),):
        o = [V((cx, 0, 0)) + X * px * 1.16 + u * py * 1.20 for px, py in pts]; i_ = [V((cx, 0, 0)) + X * px * .64 + u * py * .46 for px, py in pts]
        for a in range(8):
            c = (a + 1) % 8; mid = (o[a] + o[c] + i_[a] + i_[c]) / 4
            q4(j_, [o[a], o[c], o[c] + w * .95, o[a] + w * .95], 'iron', inside=mid); q4(j_, [o[a] - w * .95, o[c] - w * .95, o[c], o[a]], 'iron', inside=mid)
            q4(j_, [i_[a] - w * .95, i_[c] - w * .95, i_[c] + w * .95, i_[a] + w * .95], 'iron', out=V((cx, 0, 0)) - mid)
            for s in (1, -1): q4(j_, [i_[a] + w * .95 * s, i_[c] + w * .95 * s, o[c] + w * .95 * s, o[a] + w * .95 * s], 'iron', inside=mid)
for i, cx in enumerate((-5.8, 0, 5.8)): link(b, cx, i % 2 == 1)

# bubble: a great soap bubble, a film with bright windows, two small ones beside it
b = body('bubble')
cham(b, (0, 0, 0), (15.0, 15.0, 15.0), 4.6, 'soap')
for c, r in (((-6.6, 6.0, 4.6), 2.4), ((5.4, -6.2, -4.8), 1.8), ((-8.0, -4.0, -3.4), 1.2)):
    cham(b, c, (r * 2, r * 2, r * 2), r * .6, 'soap')

lit('bubble'); b = ROOT[0]                  # drawn turned to the eye: its +x looks at you
torus(b, (0, 0, 0), 8.0, 16, .85, .5, 'lit')
def pane(dirn, half, tall, rad):
    d = V(dirn).normalized(); side = d.cross(Y).normalized(); up = side.cross(d).normalized(); c = d * rad
    q4(b, [c - side * half - up * tall, c + side * half - up * tall * .6, c + side * half * .5 + up * tall, c - side * half * .9 + up * tall * .7], 'lit', out=d)
pane((.62, .55, .55), 1.0, 2.2, 7.9); pane((.55, .78, .22), .9, .8, 7.9); pane((.62, -.52, -.58), 1.8, .65, 7.9); pane((.70, .24, .66), .6, .6, 7.9)

# note: two notes under one beam, facing the way they fly, and a single one beside them
b = body('note')
def head(c, size): cham(b, c, size, min(size) * .28, 'lacquer', rot=(28, 0, 0))
head((0, -5.6, -4.6), (3.2, 4.0, 5.2)); head((0, -4.0, 3.0), (3.2, 4.0, 5.2))
box(b, (0, .2, -2.55), (1.5, 11.4, 1.3), 'lacquer'); box(b, (0, 1.8, 5.05), (1.5, 11.4, 1.3), 'lacquer')
beam(b, (0, 5.2, -3.2), (0, 6.8, 5.7), 1.8, 1.8, 'lacquer', 2.4, 2.4, up=Y); beam(b, (0, 2.0, -2.6), (0, 3.6, 5.1), 1.4, 1.4, 'lacquer', 1.5, 1.5, up=Y)
head((-4.6, 2.4, -7.0), (2.0, 2.4, 3.0)); box(b, (-4.6, 5.6, -5.8), (1.0, 6.6, .8), 'lacquer'); beam(b, (-4.6, 8.8, -5.8), (-4.6, 6.0, -3.2), .9, .9, 'lacquer', 1.8, .7, up=Y)

# feather: a long quill, bare at its foot, two narrow vanes with a deep slit on each side, rolled a little, the tip at +x
b = body('feather')
ROLL = turn((32, 0, 0))
xs = (-5.4, -3.6, -1.0, -.4, 2.0, 2.6, 5.0, 7.6, 9.6); wsa = (.8, 3.3, 3.9, 1.6, 4.0, 3.7, 3.3, 2.4, .9); wsb = (.6, 3.0, 3.9, 4.0, 3.8, 1.5, 3.2, 2.2, .8)
def spine(x): return V((x, 1.3 * math.sin((x + 10) / 20 * math.pi) - .5, 0))
for s, ws in ((1, wsa), (-1, wsb)):
    for i in range(len(xs) - 1):
        a, c = spine(xs[i]), spine(xs[i + 1]); e0 = a + V((-1.2, ws[i] * .30, ws[i] * s)); e1 = c + V((-1.2, ws[i + 1] * .30, ws[i + 1] * s))
        for drop, way in ((0.0, 1), (.4, -1)): q4(b, [ROLL @ (v - Y * drop) for v in (a, c, e1, e0)], 'barb', out=ROLL @ (Y * way))
    tip = V((10.8, spine(9.6).y, 0)); e = spine(9.6) + V((-1.2, ws[-1] * .30, ws[-1] * s))
    for drop, way in ((0.0, 1), (.4, -1)): q4(b, [ROLL @ (v - Y * drop) for v in (spine(9.6), tip, tip, e)], 'barb', out=ROLL @ (Y * way))
rod(b, [ROLL @ (spine(x) + Y * .15) for x in (-10.8, -7.4, -3.0, 2.0, 6.0, 9.6)], [1.1, 1.3, 1.1, .9, .6, .15], 'quill')

# ================================================================ bake, then cut the holes of the see-through faces
import spell_lib
spell_lib.finish(sys.argv[1], 'magic_kit_draft', 512)
from PIL import Image
im = np.array(Image.open(sys.argv[1] + '/magic_kit_draft.png'))
for f in F:
    if f['id'] in HOLES and 'uv' in f:
        (a, c), (w, h) = f['uv'], f['size']; im[c:c + h, a:a + w, 3] = np.where(HOLES[f['id']], im[c:c + h, a:a + w, 3], 0)
Image.fromarray(im).save(sys.argv[1] + '/magic_kit_draft.png', optimize=True)
ys = np.nonzero(im[..., 3].any(1))[0]; print('sheet used down to', ys.max() + 1)
