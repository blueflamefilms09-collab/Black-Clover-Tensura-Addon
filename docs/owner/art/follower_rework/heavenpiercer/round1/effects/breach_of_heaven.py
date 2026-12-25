"""Breach of Heaven (ultimate): the arrow becomes an eagle of light and breaks two panes of the night sky"""
import numpy as np
from math import sin, cos, pi, tau
DURATION, MOMENTS, SIZE, CENTER, YAW, PITCH = 44, (12, 23, 33), 18., (0, 1.6, 7.4), -58, 20
LOOSE = 14                                             # the shot; everything before it is the warning
WHITE, CREAM, SUN, GOLD, AMBER, BRONZE = 0xFFFFFFFF, 0xFFFFF3D0, 0xFFFFDF86, 0xFFF3B93C, 0xFFD98A1E, 0xFF8A5520
NIGHT = (0xFF20265E, 0xFF2B3478, 0xFF1A1E4C, 0xFF35408C); DUSKY = (0xFF5A4A9C, 0xFF6C58AE); RED, WINE = 0xFFC8323E, 0xFF8E1A2F; STAR = 0xFFCFE8F6; GLASS = 0xFF7FA0E8
PANES = ((5.0, 2.0), (9.0, 2.1))                       # z, height of the middle
TH = .15; X, Y, Z = np.eye(3)
V = lambda *a: np.array(a, float)
unit = lambda v: v / (np.linalg.norm(v) or 1)
clamp = lambda x: min(1., max(0., x))
out = lambda x: 1 - (1 - clamp(x)) ** 3
smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x))
rnd = lambda k, j=0: (sin(k * 12.9898 + j * 78.233) * 43758.5453) % 1
def spun(v, axis, a): return v * cos(a) + np.cross(axis, v) * sin(a) + axis * (axis @ v) * (1 - cos(a))

def solid(m, pts, mid, col, lit=True):
    """one face of a closed piece whose middle is `mid`"""
    n = np.cross(pts[2] - pts[0], pts[1] - pts[0]); n = n if np.linalg.norm(n) > 1e-7 else np.cross(pts[3] - pts[0], pts[1] - pts[0]); m.face(pts, col, n if n @ (sum(pts) / 4 - mid) > 0 else -n, lit)
def plume(m, root, d, side, L, W, th, body, tip, edge, quill=None):
    """their feather as a thick plate: narrow root, straight vane, a point cut to one side. 4 to 6 quads seen"""
    if L < .06: return
    d = unit(d); s = unit(side - d * (side @ d)); n = np.cross(d, s) * th / 2; P = lambda z, x, k: root + d * L * z + s * W * x / 2 + n * k; mid = P(.5, 0, 0)
    for k in (1, -1):
        solid(m, [P(0, -.55, k), P(0, .55, k), P(.72, 1, k), P(.72, -1, k)], mid, body); solid(m, [P(.72, -1, k), P(.72, 1, k), P(1, .7, k), P(.80, -1, k)], mid, tip, False)
        if quill: m.face([P(0, -.12, 1.25 * k), P(0, .12, 1.25 * k), P(.7, .08, 1.25 * k), P(.7, -.08, 1.25 * k)], quill, n * k)
    for x in (1, -1): solid(m, [P(0, .55 * x, -1), P(0, .55 * x, 1), P(.72, x, 1), P(.72, x, -1)], mid, edge)
    solid(m, [P(.72, 1, -1), P(.72, 1, 1), P(1, .7, 1), P(1, .7, -1)], mid, edge)
def taper(m, a, b, ra, rb, col, lit=False):
    x, y = m.across(b - a); C = [x * cos(q) + y * sin(q) for q in (pi / 4 + pi / 2 * k for k in range(5))]
    for p, q in zip(C, C[1:]): m.face([a + p * ra, a + q * ra, b + q * rb, b + p * rb], col, p + q, lit)

def path(f): return 1.8 + 11.0 * (1 - (1 - clamp(f / 15)) ** 1.8)
def bird(t): f = t - LOOSE; return V(0, 1.45 + .35 * smooth((f - 1) / 3), path(f))
STRIKE = 25                                            # the beak reaches the end of the lane
HIT = [next(LOOSE + q / 20 for q in range(400) if path(q / 20) + 1.6 >= z) for z, _ in PANES]                     # the moment the beak goes through
def eagle(m, t):
    """arrow for a heart, two wings of two depths, a hooked beak, a fan of a tail, two red ribbons. It pierces the panes with folded wings, opens behind them, and comes apart into feathers"""
    f = t - LOOSE; b_ = min(t, LOOSE + 14); B = bird(b_); go = unit(bird(b_ + .4) - bird(b_ - .4)); up = unit(Y - go * (go @ Y)); o = .16 * out(f / 1.5) + .84 * smooth((f - 2.6) / 4); lift = .30 * sin(f * .55 - .6) * o + .30; gone = clamp((t - 26.5) / 20); S = 1.45; gs, us, xs = go * S, up * S, X * S
    if gone < .4:
        k = 1 - gone * 2.5; taper(m, B - gs * 1.7 * k, B + gs * .45, .10 * S * k, .22 * S * k, WHITE); taper(m, B + gs * .45, B + gs * .95, .24 * S * k, .27 * S * k, CREAM, True)
        H = B + gs * 1.2 + us * .10; m.box(H, xs * .25 * k, us * .22 * k, gs * .30 * k, SUN); m.box(H + us * .22 * k - gs * .06, xs * .30 * k, us * .06, gs * .38 * k, GOLD); taper(m, H + gs * .28 * k, H + gs * .70 * k - us * .06, .18 * S * k, .13 * S * k, AMBER, True); taper(m, H + gs * .70 * k - us * .06, H + gs * .84 * k - us * .40 * k, .13 * S * k, .03, BRONZE, True)
        for s in (1, -1): m.box(H + xs * s * .26 * k + gs * .08 + us * .04, xs * .02, us * .05, gs * .07, RED, False)
    for s in (1, -1):
        W = spun(X * s, go, -s * lift); N = np.cross(go, W) * s; N = N if N @ up > 0 else -N; sh = B + xs * s * .16 + gs * .40
        for i in range(10):
            if i < 6: x, a, L, wd, y, cols = 1.10 - .20 * i, .06 + .23 * i, 2.15 - .17 * i, .50, .0, (SUN if i % 2 else GOLD, WHITE, AMBER)
            else: j = i - 6; x, a, L, wd, y, cols = .90 - .26 * j, .28 + .26 * j, 1.00 - .06 * j, .46, .12, (CREAM, WHITE, GOLD)
            root = sh + (W * x * o * 1.1 - go * (.06 * i if i < 6 else .03 * (i - 6)) + N * y) * S; a = a + (1 - o) * 1.25; d = W * cos(a) - go * sin(a); h = i + 20 * (s > 0); b = clamp(gone * 1.55 - .07 * (i % 6))
            if b >= 1: continue
            if b > 0: root = root + (d * 1.7 + go * 5.0 * (rnd(h) - .6) + X * 2.4 * (rnd(h, 4) - .5)) * out(b) + Y * ((.9 + .9 * rnd(h, 5)) * sin(pi * min(1, b)) - 2.4 * b * b) + X * .35 * sin(6 * b + h); d = spun(spun(d, go, (rnd(h, 1) - .5) * 5 * b), X, (rnd(h, 2) - .5) * 3 * b)
            plume(m, root, d, go, L * S * (.45 + .55 * o) * (1 - .6 * b * b), wd * S * (.45 + .55 * o) * (1 - .4 * b * b), .10, *cols, BRONZE if i < 6 and b == 0 else None)
    for i in range(3):
        if gone < .6: a = (i - 1) * (.10 + .30 * o); plume(m, B - gs * 1.25, -go * cos(a) + X * sin(a), X, 1.3 * S * (1 - gone), .42 * S * (1 - gone), .09, GOLD if i != 1 else SUN, WHITE, AMBER)
    for s in (1, -1):                                          # the red of the hair and coat runs behind it
        for i in range(4):
            if f > 1 and gone < .4: P = lambda q: B - go * (2.2 + .95 * q) + X * s * (.30 + .12 * q) + (up * cos(s * q * 1.1 + t * .8) + X * sin(s * q * 1.1 + t * .8)) * .20 * q; a, b = P(i), P(i + 1); e = up * (.19 - .035 * i) * (1 - 2 * gone); m.face([a - e, a + e, b + e * .8, b - e * .8], (RED, WINE)[i % 2], None)

CUT = [[tau * (i + .55 * rnd(i % 8, k + 9)) / 8 + (tau if i == 8 else 0) for i in range(9)] for k in range(2)]
def rim(k, i): a, (x, y), R = CUT[k][i % 8], ((-.85, .45), (.75, -.55))[k], 2.35; p = x * cos(a) + y * sin(a); return p + (R * R - x * x - y * y + p * p) ** .5 + (.30, -.35, .15, -.20, .35, -.30, .05, -.25)[(i + 3 * k) % 8]       # the crack starts off the middle of the pane
def pane(m, t, k):
    """a jagged pane of night sky in eight thick shards, light in the cracks. Closed until the beak goes through, then the shards fly"""
    z, h = PANES[k]; hit = HIT[k]; C = V(0, h, z); q = (t - hit) / 21
    if q >= 1: return
    for i in range(8):
        a0, a1 = CUT[k][i], CUT[k][i + 1]; am = (a0 + a1) / 2; r0, r1 = rim(k, i), rim(k, i + 1); O = X * cos(am) + Y * sin(am); g = out((t - 1.5 * k - .55 * ((i * 3) % 8)) / 7)
        if g <= 0: continue
        c = O * ((1 - g) * 2.6 + .035); turn, ax, sc = (1 - g) * 1.6, O, g
        if q > 0:
            b = out(q * 1.1); c = O * (.30 + (1.0 + .9 * rnd(i, k)) * b) + Z * (.6 + 1.2 * rnd(i, k + 3)) * b - Y * 2.4 * q * q; turn = (rnd(i, k + 5) - .5) * 4.5 * b; ax = unit(V(rnd(i, 1) - .5, rnd(i, 2) - .5, .4)); sc = 1 - .12 * b - .6 * q ** 3
        mid = O * 1.3; T = lambda a, r, y: C + c + Z * .14 * (i * 3 % 5 - 2) + spun((X * cos(a) + Y * sin(a)) * r + Z * y - mid, ax, turn) * sc + mid
        M = T(am, 1.3, 0); col = (NIGHT + DUSKY)[(i * 5 + k * 3) % 6]
        for y in (TH, -TH): solid(m, [T(a0, .06, y), T(a1, .06, y), T(a1, r1, y), T(a0, r0, y)], M, col)
        solid(m, [T(a0, r0, -TH), T(a0, r0, TH), T(a1, r1, TH), T(a1, r1, -TH)], M, GLASS)
        for a, r in ((a0, r0), (a1, r1)):                      # the torn sides: white hot after the hit
            solid(m, [T(a, .06, -TH), T(a, .06, TH), T(a, r, TH), T(a, r, -TH)], M, (WHITE if a == a0 else SUN) if q > 0 else GLASS, q <= 0)
        s = 1 if (m.eye - M) @ (T(am, 1, 1) - T(am, 1, 0)) > 0 else -1; L = lambda a, r: T(a, r, TH * 1.1 * s)
        e = .05; m.face([L(a0 + e * 2, .5), L(a0 + e, r0 * .97), L(a0, r0), L(a0, .06)], SUN, None)                 # the seam of light
        if i % 2: ar = r0 + (r1 - r0) * .5; m.face([L(a0 + .02, r0 * .55), L(am, ar * .70), L(am + .06, ar * .66), L(a0 + .02, r0 * .48)], SUN, None)          # it branches
        elif q <= .5 and g > .95: m.gem(L(am + .1, 1.0 + .6 * rnd(i, k)), T(am, 2, 0) - T(am, 1, 0), .07, .36, STAR, 0, lit=False)
    x = q / .36
    if 0 < x < 1: m.ring(C + Z * 1.2 * x, Z, .5 + 2.0 * out(x), .15 * (1 - x) + .01, SUN, 10, lit=False)

def effect(m, t):
    for k in range(2): pane(m, t, k)
    if t < LOOSE:                                              # gather: ten small feathers of light are drawn into the nocked arrow
        tip = V(0, 1.42, 1.15)
        for i in range(10):
            x = clamp((t - .8 * i) / 6.5)
            if 0 < x < 1: a = i * 2.4 + 3.2 * x; r = 2.0 * (1 - x) ** 1.3; plume(m, tip + V(cos(a) * r, sin(a) * r * .8 + .2 * (1 - x), -.6 + .5 * x), V(-sin(a), cos(a), .6), V(cos(a), sin(a), 0), .55 * (1 - .5 * x), .20, .05, SUN, WHITE, AMBER)
        m.glow(tip, .55 * out(t / 12), 0xFFFFE2A0, .8)
    else:
        eagle(m, t)
        if t < 26: m.glow(bird(t) - Z * .9, 1.3, 0xFFFFDC90, .55 * clamp((26 - t) / 4))
        for i in range(5):                                     # sparks that stay in the lane where it passed
            x = clamp((t - LOOSE - 1.5 * i) / 13)
            if 0 < x < 1: p = V(.5 * sin(i * 2.1), 1.5 + .5 * cos(i * 1.7) - .9 * x * x, 2.2 + 2.3 * i + 1.2 * x); m.gem(p, V(sin(i + t * .2), 1, cos(i)), .09 * (1 - x) + .02, .5 * (1 - x) + .06, (WHITE, SUN)[i & 1], 0, lit=False)
        x = (t - STRIKE) / 17
        if 0 < x < 1:                                          # where it strikes, the crack from their own chest opens: a tall four-armed star of light that splits outwards
            C = bird(STRIKE) + Z * 1.5; g = out(x * 2.2); k = 1 - smooth((x - .45) / .55)
            for i, L in enumerate((3.9, 2.5, 2.5, 1.9)): d = (Y, X, -X, -Y)[i]; m.gem(C + d * L * (.5 * g + .12 * out(x)), d, .42 * k, L * g * (.35 + .65 * k), (WHITE, SUN, SUN, CREAM)[i], .4, lit=False)
            for i in range(6): a = tau * i / 6 + .4; d = X * cos(a) + Y * sin(a) + Z * (rnd(i, 7) - .3); m.box(C + d * (.6 + 2.3 * out(x)) - Y * 1.6 * x * x, spun(X, d / np.linalg.norm(d), 4 * x + i) * .24 * k, Y * .13 * k, Z * .30 * k, (GOLD, AMBER)[i & 1])
