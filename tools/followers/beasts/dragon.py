"""The Primordial Dragon as a dragon: head, neck and claws from Veldanava (tools/veldanava_ui/hall/dragon.py, the owner's standard for dragons) in its own black scales, worn gold and pearl skin, with its own horns, body, legs, wings and tail."""
from kit import *
import importlib.util
ROOT = os.path.abspath(os.path.join(HERE, "../../..")); sp = importlib.util.spec_from_file_location("hall_dragon", ROOT + "/tools/veldanava_ui/hall/dragon.py"); HALL = importlib.util.module_from_spec(sp); sp.loader.exec_module(HALL)
SCALE = hx("0c0819 181130 261b45 382a63 523f8a 7a64b8"); DARK = hx("06040d 0d0918 151024 1f1733 2b2147 3a2e5e"); GOLD = hx("4c260a 8a4f14 c5811f efb337 fcd86c fff5bd"); BELLY = hx("5c3712 93601f c48c32 e2b254 f2d385 fdeec0"); FIRE = hx("b01c08 e8500f ff8f1e ffc244 fff0a4 fffce6"); IVORY = hx("6b5136 a48a62 cfba90 ebdcb8 faf3dc ffffff")
PEARL = hx("170e2c 2a1850 45277a 7a3f9e b866b4 e59bd2 9fd3e6 8af0ee"); PINK, CYAN = V(229, 150, 214), V(130, 226, 236)
def scales(r, big=2.6, lift=0.):
    def f(L, h, side, rng):
        a, b = plane(L, side); row = np.floor(b / big); q = (a + (row % 2) * big / 2) / big; u, v = q - np.floor(q) - .5, b / big - row; n = noise(np.stack([np.floor(q), row, 0 * row], -1), rng, 1, 3); edge = v < .22 + 1.1 * u * u                    # each scale: a dark seam at its root, a light tip
        i = 1.7 + lift + 1.1 * n + 1.0 * (v - .5) - 1.35 * edge + (.55 if side == "top" else -.35 if side == "bottom" else 0) - .5 * (rim(L, h, side) < .5); im = ramp(r, i); p = (n > .955) & ~edge
        im[..., :3] = np.where(p[..., None], im[..., :3] * .45 + (PINK if h[0] * 7 % 2 < 1 else CYAN) * .5, im[..., :3]); return im
    return f
def metal(r, band=0., base=2.6):
    def f(L, h, side, rng):
        a, b = plane(L, side); e = rim(L, h, side); i = base + .8 * noise(L, rng, 1.5, 7) - .4 + np.where(e < .5, .9 if side in ("top", "front") else -.8, 0)
        if band: i = i - 1.3 * ((b + h[2]) % band < .5)
        return ramp(r, i)
    return f
def horn(r, base=2.):
    def f(L, h, side, rng): f_ = (L[..., 2] + h[2]) / (2 * h[2] + 1e-6); a, b = plane(L, side); return ramp(r, base + 1.1 * f_ + .5 * noise(L * (1, 1, .4), rng, 1., 5) - .9 * ((b + h[2]) % 2.5 < .5) + (.5 if side == "top" else 0))
    return f
def fin(L, h, side, rng):
    f_ = (L[..., 2] + h[2]) / (2 * h[2] + 1e-6); a, b = plane(L, side); return ramp(PEARL, .8 + 3.8 * f_ ** 1.5 + .7 * noise(L * (1, 1, .3), rng, 1., 2) - .8 * (np.floor(a * 2) % 3 == 0))
def flat(r, i): return lambda L, h, side, rng: ramp(r, np.full(L.shape[:2], float(i)) + .7 * noise(L, rng, 1., 1) - .35)
def eye(L, h, side, rng):
    a = np.dstack([ramp(FIRE, 3.2 + 1.2 * L[..., 1] / h[1])[..., :3], np.full(L.shape[:2], 255.)]); slit = np.abs(L[..., 2]) < .3; a[slit, :3] = (40, 10, 4); return a
def flame(L, h, side, rng): f_ = (L[..., 2] + h[2]) / (2 * h[2]); return ramp(FIRE, 4.8 - 2.6 * f_ + 1.4 * noise(L, rng, 1., 9) - .7)
def wing(U, P, side, rng):
    """a: 0..1 across from one finger to the next, b: 0 at the wrist .. 1 at the tips; torn and pearl towards the rim"""
    a, b = U[..., 0], U[..., 1]; n, m = noise(P, rng, 1., 4), noise(P, rng, 3., 8); rag = 1 - .16 * np.sin(a * math.pi) - .07 * noise(np.stack([np.floor(a * 9), 0 * a, 0 * a], -1), rng, 1, 6); vein = (np.abs(((a - .5) * (1.6 + 2 * b) * 3) % 1 - .5) < .06) & (b > .2)
    i = 1. + 4.6 * np.clip(b - .28 + .16 * (m - .5), 0, 1) ** 1.35 * 2.0 + .7 * (n - .5) - 1.0 * vein; hole = (noise(P, rng, 2., 21) > .985) & (b > .62); return ramp(PEARL, np.minimum(i, 6.9), np.where((b > rag) | hole, 0., 255.))
PAINT = dict(scale=scales(SCALE, 2.6, .35), small=scales(SCALE, 1.7, .45), dark=scales(DARK, 2.2, .3), belly=metal(BELLY, 2.5), gold=metal(GOLD), plain=metal(GOLD, 0, 2.2), horn=horn(GOLD), claw=horn(IVORY, 2.2), ivory=flat(IVORY, 3.4), fin=fin, mouth=flat(hx("1a0306 3a0810 641018 8c2020 a83028 c04838"), 1.6), eye=eye, gem=flat(FIRE, 4.2), flame=flame, ember=flat(FIRE, 3.6), coal=flat(FIRE, .8), wing=wing, night=flat(DARK, .8))
FANG = .33
def make():
    B = Beast("primordial_dragon", PAINT); box, seg, tube, G = B.box, B.seg, B.tube, B.group; walk = lambda s, x, cap: dict(walk=(s, (x, 0, 0), cap))
    G("beast", (0, 24, 0), hang=2); G("rear", (0, 21, -17), "beast", sway=(-.7, 0, 0), T=84)
    # ---- trunk
    box("rear", "scale", (0, 20.6, 0), (12.6, 13.4, 14.5)); box("rear", "scale", (0, 26.6, 1), (8.6, 3.4, 12.5)); box("rear", "scale", (0, 21, -10.5), (11, 11, 9)); box("rear", "small", (0, 25.8, -10), (7.2, 3.2, 10))
    box("rear", "belly", (0, 13.7, .4), (7.6, 1.6, 15), skip="top"); box("rear", "belly", (0, 15.3, -10.4), (6.6, 1.4, 8.6), skip="top")
    for k in range(4): box("rear", "belly", (0, 15.9 + 2.9 * k, 7.1 + .45 * k), (7.8 - .35 * k, 2.7, 1.7), rot(-8))
    box("rear", "gold", (0, 20.8, 8.9), (3.2, 3.2, 1.2), rot(0, 0, 45)); box("rear", "gem", (0, 20.8, 9.4), (1.7, 1.7, 1.), rot(0, 0, 45), lit=True)
    box("beast", "scale", (0, 21, -18.4), (10.4, 10.4, 9.4)); box("beast", "small", (0, 25.6, -18.6), (6.4, 2.6, 8.6)); box("beast", "belly", (0, 15.7, -18), (6, 1.2, 8), skip="top")
    def ridge(grp, p, high, k=1.): p = V(*p); box(grp, "fin", p + (0, high * .42, -high * .28), (1, 2.6 * k, high), frame((0, 1, -.75), (0, .75, 1)), taper=.8, tz=.35); box(grp, "plain", p + (0, .1, .4), (1.8, 1.2, 2.6 * k))
    for z, h in ((5, 5), (0, 5.6), (-5, 5.4), (-10, 5)): ridge("rear", (0, 28 if z > -7 else 27.2, z), h)
    for z, h in ((-17.5, 5),): ridge("beast", (0, 26.7, z), h)
    # ---- neck: six lengths, each a little turn of its own
    N = spline([(0, 23.5, 5.5), (0, 28.5, 10.8), (0, 34, 12.6), (0, 38.6, 13)], 6); up = "rear"; W = (8.6, 7.8, 7.1, 6.5, 6, 5.6)
    for i in range(6):
        g = G(f"neck_{i + 1}", N[i], up, sway=(1.0, .9, 0), T=96, late=7 * i, walk=(6, (0, .13, 0), 80)); up = g; a, b = N[i], N[i + 1]; w = W[i]; R = frame(b - a, (0, 0, -1)); m = (a + b) / 2; L = np.linalg.norm(b - a); at = lambda x, y, z: m + R @ V(x, y, z)
        box(g, "scale", m, (w, w * .95, L * 1.32), R, taper=.96); box(g, "belly", at(0, -w * .47, 0), (w * .66, 1.4, L * 1.2), R); box(g, "small", at(0, w * .47, 0), (w * .5, 1.3, L * 1.2), R)
        box(g, "fin", at(0, w * .5 + 1.5, -.2), (.9, 4.4 - .25 * i, 2.8), R @ rot(26), taper=.9, tz=.6); box(g, "plain", at(0, w * .5 + .4, 0), (1.5, 1.1, 2.4), R)
        for s in (-1, 1): box(g, "fin", at(s * (w * .5 + .9), .9, .4), (.8, 2.2, 3.4), R @ rot(0, s * -38), taper=.7, tz=.6)
    # ---- the head of the hall's dragon, without its horns
    S = 3.15; C = V(0, 40.4, 16.6); HR = rot(9); hd = G("head", (0, 38.8, 13.4), up, sway=(1.2, 0, 0), T=96, late=44, walk=(7, (.8, 0, 0), 40)); jw = G("jaw", C + HR @ (V(0, -.5, .55) * HALL.K * S * (0, 1, 1)), hd, sway=(3, 0, 0), T=48, out=1); OPEN = rot(9); JP = C + HR @ (V(0, -.5, .55) * HALL.K * S * (0, 1, 1))
    M = np.array([[1, 0, 0], [0, 0, 1], [0, -1, 0]], float); USE = dict(scale="small", blue="gold", gold="plain", fin="fin", belly="ivory", dark="night", eye="eye", gem="gem")
    for k, c in enumerate(HALL.head()):
        if c.part == "lid" or 35 <= k <= 47 or k >= 65: continue          # the lids, and its great horns: this one has its own
        p = C + HR @ (M @ np.array(c.c) * S); R = HR @ M @ np.array(c.R) @ M.T; size = V(c.s[0], c.s[2], c.s[1]) * S; mat = "small" if k in (27, 57) else USE[c.mat]
        if c.part == "jaw": p, R = JP + OPEN @ (p - JP), OPEN @ R
        if c.mat == "dark" and c.s[0] > 1: mat = "mouth"
        if min(size) < .45 and mat not in ("night", "eye"): size = np.maximum(size, .6)
        box(jw if c.part == "jaw" else hd, mat, p, size, R, c.taper, c.tz, lit=mat in ("eye", "gem"))
    h = lambda x, y, z: C + HR @ V(x, y, z); j = lambda x, y, z: JP + OPEN @ (h(x, y, z) - JP); JR = OPEN @ HR; F = HALL.K * S
    for s in (-1, 1):
        for q, l in ((2.75, 2.3), (2.2, 1.3), (1.7, 1.6)): box(hd, "ivory", h(s * (.4 - .02 * q) * F * .95, -.4 * F - l * .35, q * F), (.8, .8, l), HR @ rot(90), taper=.45)
        for q, l in ((2.5, 1.7), (1.9, 1.2)): box(jw, "ivory", j(s * (.36 - .03 * q) * F, -.44 * F + l * .3, q * F), (.7, .7, l), JR @ rot(-90), taper=.45)
        for q in (2.86,): box(hd, "coal", h(s * .2 * F, -.05 * F, 3.14 * F), (.8, .5, .5), HR, lit=True)
    box(jw, "mouth", j(0, -.41 * F, 1.5 * F), (2.6, .5, 8.6), JR); box(jw, "flame", j(0, -.25 * F, .95 * F), (3.4, 2.3, 5), JR @ rot(-6), taper=.6, tz=.4, lit=True); box(jw, "flame", j(0, -.33 * F, 1.9 * F), (1.6, .8, 3.6), JR @ rot(-4), taper=.4, tz=.5, lit=True)
    # ---- its own horns: a crown swept back, the left great horn broken off and glowing
    for s in (-1, 1):
        q = [h(s * 1.9, 3.4, -.4), h(s * 3.6, 6.0, -4.4), h(s * 5.4, 7.6, -9.4), h(s * 5.8, 10.8, -14.0), h(s * 4.9, 15.0, -16.8)]
        if s > 0:
            p = tube(hd, "horn", q[:3], 4, 3.0, 2.2, up=(0, 0, 1)); d = unit(p[-1] - p[-2]); box(hd, "ember", p[-1] + d * .5, (1.7, 1.7, 1.1), frame(d), lit=True); box(hd, "horn", p[-1] + d * .5 + (.7, .5, 0), (1, 1, 2.4), frame(d + (.1, .1, 0)), taper=.4); box(hd, "horn", p[-1] + d * .3 + (-.8, -.4, 0), (.9, 1.1, 1.8), frame(d), taper=.4)
        else: tube(hd, "horn", q, 8, 3.0, .8, up=(0, 0, 1)); seg(hd, "horn", q[2] + (0, .5, 0), q[2] + (s * 2.2, 4.4, -1.4), 1.5, 1.5, taper=.4)
        seg(hd, "horn", h(s * 2.6, 4.2, -2.4), h(s * 5.8, 7.0, -3.6), 1.6, 1.6, taper=.4); tube(hd, "horn", [h(s * 3.4, 1.0, -2.6), h(s * 5.6, .6, -5.4), h(s * 6.6, 1.6, -8.6)], 3, 1.7, .8)
        seg(hd, "horn", h(s * 1.2, 4.6, .6), h(s * 1.9, 8.6, -2.2), 1.3, 1.3, taper=.35)
    tube(hd, "horn", [h(0, 4.6, 0), h(0, 7.6, -1.8), h(0, 10.6, -4.8)], 3, 1.8, .8, up=(0, 0, 1))
    # ---- wings: arm and inner skin, then the hand with its fingers
    for s, n in ((-1, "r"), (1, "l")):
        BIG = 1.24; P = lambda x, y, z: V(s * (4.6 + (x - 4.6) * BIG), 26.4 + (y - 26.4) * BIG, -2.5 + (z + 2.5) * BIG); D = lambda x, y, z: V(s * x, y, z); sh, el, wr = P(4.6, 26.4, -2.5), P(11, 33, -8.5), P(17, 43.5, -5.5); w = G(f"wing_{n}", sh, "rear", sway=(0, -4 * s, 3 * s), T=80); ha = G(f"hand_{n}", wr, w, sway=(0, -5 * s, 2 * s), T=80, late=10)
        tube(w, "scale", [sh, (sh + el) / 2 + (0, .8, 0), el], 2, 4.6, 3.6, 1.2); tube(w, "small", [el, (el + wr) / 2 + (0, 0, -.6), wr], 3, 3.3, 2.4, 1.15); box(w, "gold", el, (4.2, 4.2, 4.2), rot(0, 20 * s, 0)); box(w, "gold", wr, (3.2, 3.0, 3.2)); seg(w, "claw", wr + (0, .6, .6), wr + D(1.6, 6.8, 3), 1.7, 1.7, taper=.4)
        T = [P(35, 42, -13), P(35, 29, -19), P(28.5, 18.5, -22.5), P(18.5, 13.5, -21)]; ctl = [P(27, 46, -7.5), P(27, 37, -11), P(23.5, 29.5, -13.5), P(18, 27.5, -13)]; fing = [spline([wr, c, t], 6) for c, t in zip(ctl, T)]
        for k, (c, t) in enumerate(zip(ctl, T)): g = w if k == 3 else ha; tube(g, "small", [wr, c, t], 4, 1.7, .9, 1.1); d = unit(t - c); seg(g, "claw", t - d * .4, t + d * 2.6, 1., 1., taper=.4)
        inner = spline([wr, el, sh, D(5.4, 22.5, -9), D(6, 19.5, -16)], 6); edge = fing + [inner]
        for k in range(4):
            a, b = edge[k], edge[k + 1]; m = 4; mid = (a[-1] + b[-1]) / 2; pull = (wr - mid) * .2; A = []; U = []
            for i in range(7):
                f_ = i / 6; row = [a[i] * (1 - v) + b[i] * v + pull * math.sin(v * math.pi) * f_ ** 2 + V(0, 0, -1.6) * math.sin(v * math.pi) * f_ * (1 - .5 * f_) for v in np.linspace(0, 1, m + 1)]; A.append(row); U.append([(v, f_) for v in np.linspace(0, 1, m + 1)])
            B.sheet(w if k == 3 else ha, "wing", np.array(A)[:, ::2], np.array(U)[:, ::2])
    # ---- legs
    def paw(g, x, z, s, w=6.4): 
        box(g, "small", (x, 1.7, z), (w, 3.4, 6)); box(g, "plain", (x, 3.5, z - .2), (w + .7, .8, 5.2))
        for k in (-1, 0, 1): t = V(x + k * 2.15, 1.4, z + 2.6); seg(g, "small", t, t + (k * .5, -.1, 2.6), 1.9, 2.3); seg(g, "claw", t + (k * .5, 0, 2.2), t + (k * .8, -.75, 5.2), 1.3, 1.3, taper=.45)
        seg(g, "claw", (x, 2.2, z - 2.6), (x, .8, z - 5), 1.2, 1.2, taper=.45)
    def plates(g, s, x, y, z, w, back=.1):
        """the armour of a shoulder: three big scales over each other, each with a worn golden lip"""
        for k in range(3): R = rot(0, 0, s * (30 - 9 * k)); c = V(s * (x + .55 - .45 * k + (.9 if k == 1 else .8 * (k > 0))), y - 3.4 * k, z + back * 4 * k); u = w - 1.5 * k; box(g, "scale", c, (1.9, 4.6, u), R); box(g, "gold", c - R[:, 1] * 2.35, (2.15, .65, u + .4), R)
    for s, n in ((-1, "r"), (1, "l")):
        x = s * 8.3; k = -.34 if s < 0 else .34; g = G(f"leg_f{n}", (s * 6.6, 21, 2), "rear", **walk(5, k, 34)); lo = G(f"leg_f{n}_low", (x, 12.6, -1.4), g, **walk(2 if s < 0 else 1, .5, 40))
        seg(g, "scale", (s * 7, 23, 2.4), (x, 11.8, -1.6), 5.8, 7.2, (0, 0, 1), over=1.02); plates(g, s, 8.9, 26.2, 2.6, 8.4)
        seg(lo, "small", (x, 13, -1.6), (x, 2.8, 2.2), 4.6, 5, (0, 0, 1)); seg(lo, "plain", (x, 13.4, -3.2), (x, 15.6, -7), 1.6, 2.2, taper=.4); box(lo, "gold", (x, 6.8, 1.2), (5.4, 2, 5.8), rot(-20)); fo = G(f"leg_f{n}_foot", (x, 3.6, 2), lo, **walk(5, -k * .75, 26)); paw(fo, x, 3.4, s)
        x = s * 7.6; g = G(f"leg_b{n}", (s * 5.6, 21, -18), "beast", **walk(5, -k, 34)); lo = G(f"leg_b{n}_low", (x, 11.4, -13.6), g, **walk(1 if s < 0 else 2, .55, 40)); ft = G(f"leg_b{n}_foot", (x, 6.6, -21), lo, **walk(1 if s < 0 else 2, -.35, 30))
        seg(g, "scale", (s * 6.4, 23, -19.4), (x, 11.4, -13.6), 5.8, 9.4, (0, 0, 1), taper=.92, tz=.74); plates(g, s, 8.4, 24.2, -18.6, 8, -.12)
        seg(lo, "small", (x, 13, -13), (x, 6.2, -21.4), 4.5, 5.2, taper=.86); seg(lo, "plain", (x, 13.4, -11.6), (x, 14.2, -8.4), 1.6, 2, taper=.4); seg(ft, "small", (x, 8, -21.6), (x, 1.8, -18.4), 3.9, 4.2, (0, 0, 1)); box(ft, "gold", (x, 6.3, -20.9), (4.8, 1.8, 5.2), rot(-24)); paw(ft, x, -16.6, s, 6)
    # ---- tail: eight lengths down to the ground and up again
    Q = spline([(0, 21.5, -22), (0, 17.6, -30), (.6, 10.5, -37.5), (2.6, 6.2, -45), (6.5, 6.4, -51.5), (11, 10, -55.5)], 16); up = "beast"
    for i in range(8):
        g = G(f"tail_{i + 1}", Q[2 * i], up, sway=(1.2, 2.4 + .35 * i, 0), T=110, late=9 * i); up = g
        for k in range(2):
            a, b = Q[2 * i + k], Q[2 * i + k + 1]; r = 8.2 - 6.2 * ((2 * i + k + .5) / 16) ** .85; R = frame(b - a); m = (a + b) / 2; L = np.linalg.norm(b - a); box(g, "scale" if r > 4 else "small", m, (r, r * .95, L * 1.24), R, taper=.94); box(g, "belly", m - R[:, 1] * r * .47, (r * .64, 1, L * 1.14), R)
            if k == 0: H = 4.4 - .28 * i; box(g, "fin", m + R[:, 1] * (r * .5 + H * .36) - R[:, 2] * -.6, (.9, 2.4, H), R @ rot(-52), taper=.8, tz=.4); box(g, "plain", m + R[:, 1] * r * .49, (1.5, 1, 2.2), R)
    d = unit(Q[16] - Q[15]); R = frame(d); e = Q[16]
    box(up, "gold", e + d * .4, (2.6, 2.6, 2.4), R); [box(up, "horn", e + d * 3 + R[:, 0] * s * 1.9, (1.1, 1.1, 5.6), R @ rot(0, 24 * s), taper=.35) for s in (-1, 1)]
    # ---- Firstfang, the first tooth it lost, set in the end of the tail like a sting; hidden while the follower holds something else
    G("tail_fang", e, up, held=1); art = ROOT + "/docs/owner/art/follower_rework/primordial_dragon/weapon/firstfang"; O = e + d * 2.2
    B.weapon("tail_fang", art, lambda p: O + (np.stack([p[:, 2], p[:, 0], p[:, 1] - 30], 1) * FANG) @ R.T)
    return B
if __name__ == "__main__":
    B = make(); art = ROOT + "/docs/owner/art/follower_rework/beasts"; B.build(art + "/primordial_dragon.blend"); B.write()
