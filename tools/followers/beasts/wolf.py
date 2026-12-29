"""Fenrir as a wolf: white-blue fur in thick tufts, a dark mask with ice-blue eyes, the broken golden collar with the torn chain, black irons on the legs, and the Brokenbond carried in the jaws."""
from kit import *
ROOT = os.path.abspath(os.path.join(HERE, "../../..")); W = hx("44549c 6a7ec6 96acea b6caf8 d6e5ff f1f7ff ffffff"); N = hx("141f3c 1d2b48 2a3a58 3d5280 5a7aa8 8492c6"); GOLD = hx("4c2a0c 7e4a12 b47a1c dba332 f3c95c fff0b0"); IRON = hx("080b12 101622 1a2233 2a3650 445574 6a7ea0"); ICE = hx("1267b8 26a4ec 5ee0ff a8f4ff f2ffff ffffff"); PINK = hx("5c2236 7c3448 b45468 e48c9c ffb4ba ffd8da"); BONE = hx("a8b0c0 ccd4e0 e8ecf2 ffffff ffffff")
def fur(r, lo=2., hi=2.4, tip=1.5):
    """strands along the length: dark at the root, light at the tip, a few long shadows between them"""
    def f(L, h, side, rng):
        a, b = plane(L, side); k = (b + h[2]) / (2 * h[2] + 1e-6) if side not in ("front", "back") else np.full(L.shape[:2], 1. if side == "front" else 0.); s = noise(L * (1, 1, .22), rng, 1., 3); t = noise(L, rng, 1., 8)
        i = lo + hi * (s - .5) + .5 * (t - .5) + tip * k ** 1.4 + (.5 if side == "top" else -.9 if side == "bottom" else 0) - 1.3 * ((s < .16) & (k < .8)); return ramp(r, i)
    return f
def metal(r, base=2.4):
    def f(L, h, side, rng): e = rim(L, h, side); return ramp(r, base + .9 * noise(L, rng, 1.5, 7) - .45 + np.where(e < .5, 1.1 if side in ("top", "front") else -.8, 0))
    return f
def flat(r, i): return lambda L, h, side, rng: ramp(r, np.full(L.shape[:2], float(i)) + .6 * noise(L, rng, 1., 1) - .3)
def eye(L, h, side, rng): im = ramp(ICE, 2.2 + 1.8 * L[..., 1] / h[1] + 0 * L[..., 0]); im[np.abs(L[..., 2]) < .28, :3] = (8, 40, 92); return im
def claw(L, h, side, rng): f_ = (L[..., 2] + h[2]) / (2 * h[2] + 1e-6); return ramp(GOLD, 2 + 2.6 * f_ + .5 * noise(L, rng, 1., 1))
PAINT = dict(fur=fur(W, 3.1), white=fur(W, 4.6, 1.5, .9), tuft=fur(W, 2.1, 2.1, 3.4), dark=fur(N, 1.8, 2., 1.), mask=fur(W, .9, 1.6, .9), gold=metal(GOLD), worn=metal(GOLD, 1.5), iron=metal(IRON, 1.9), nose=flat(IRON, 1.), pink=flat(PINK, 2.2), mouth=flat(PINK, .4), bone=flat(BONE, 2.6), eye=eye, claw=claw, hot=flat(ICE, 3.4), mark=flat(ICE, 2.2))
def make():
    B = Beast("fenrir", PAINT, 9, .52); box, seg, G, rng = B.box, B.seg, B.group, np.random.default_rng(4); walk = lambda s, x, cap: dict(walk=(s, (x, 0, 0), cap))
    def tuft(g, p, d, w, l, th=2.6, up=(0, 1, 0), mat="tuft", t=.5): d = unit(d); p = V(*p); box(g, mat, p + d * l * .36, (w, th, l), frame(d, up), taper=t, tz=.45)
    def link(g, c, R, a=2.3, b=3.4, t=.75, mat="gold", torn=False):
        """one link: four bars; its long side is z"""
        c = np.asarray(c, float)
        for s in (-1, 1): box(g, mat, c + R @ V(s * (a - t) / 2, 0, -.9 * (torn and s > 0)), (t, t, b - 1.8 * (torn and s > 0)), R)
        box(g, mat, c + R @ V(0, 0, -(b - t) / 2), (a, t, t), R)
        if torn: box(g, "hot", c + R @ V((a - t) / 2, 0, b / 2 - 1.7), (t * .8, t * .8, .8), R, lit=True)
        else: box(g, mat, c + R @ V(0, 0, (b - t) / 2), (a, t, t), R)
    G("beast", (0, 24, 0), hang=2); G("rear", (0, 21, -15), "beast", sway=(-.8, 0, 0), T=58)
    # ---- trunk: a deep chest, a narrow waist
    box("rear", "fur", (0, 21.4, .6), (12.4, 14, 13)); box("rear", "fur", (0, 22.4, -9.6), (9.8, 10.8, 10)); box("beast", "fur", (0, 22, -17.6), (10.8, 11, 9.4)); box("rear", "white", (0, 14.6, 1.4), (8.4, 2.6, 11.5)); box("rear", "white", (0, 17, -8.6), (7, 1.6, 9))
    for s in (-1, 1):
        for z, y, w, l in ((-1, 25.6, 5.4, 9), (-1.6, 21.2, 5.2, 9.6), (-1.4, 16.8, 4.6, 8.6), (-8, 24.6, 4.8, 8.4), (-8.4, 20.6, 4.4, 8)): tuft("rear", (s * (6.2 if z > -5 else 4.9), y, z), (s * .2, -.24, -1), w, l, 2.2, (s, .25, 0))
        for z, y, w, l in ((-14.8, 25, 4.8, 8.4), (-15.4, 20.6, 4.6, 8)): tuft("beast", (s * 5.3, y, z), (s * .2, -.28, -1), w, l, 2.2, (s, .25, 0))
        for z in (4, -1.5): tuft("rear", (s * 2.6, 14.2, z), (s * .1, -.62, -1), 3.8, 6.4, 1.8, mat="white")
    for z, w, h in ((.5, 6.6, 8.6), (-5, 5.8, 8.4), (-10.4, 5.4, 8)): tuft("rear", (0, 28.4 if z > -4 else 27.8, z), (0, .2, -1), w, h, 2.8)
    for z in (-15.4, -19): tuft("beast", (0, 27.4, z), (0, .12, -1), 5, 7.4, 2.6)
    # ---- the golden back piece of the harness, with the ice stone
    box("rear", "iron", (0, 21.8, -5.9), (13.4, 13, 1.8)); box("rear", "worn", (0, 21.8, -5.9), (13.8, 11, .9)); [box("rear", "worn", (s * 5.6, 28.2, -5.9), (2.6, 2.2, 2.6), rot(0, 0, s * 25)) for s in (-1, 1)]
    # ---- neck and mane: rows of locks that lie back over each other and leave the face free
    n1 = G("neck_1", (0, 23.5, 5), "rear", sway=(1, .8, 0), T=90, walk=(6, (0, .3, 0), 80)); n2 = G("neck_2", (0, 27.5, 9.4), n1, sway=(1, .8, 0), T=90, late=14, walk=(6, (0, .3, 0), 80))
    seg(n1, "fur", (0, 22.6, 3), (0, 28.4, 11), 10, 10.6); seg(n2, "fur", (0, 26.6, 8), (0, 31, 13.6), 8.8, 9.2)
    A = unit(V(0, 1.05, 1)); U = unit(np.cross(A, V(1, 0, 0))); X = V(1, 0, 0)
    for g, c, r, n, l, w, off in ((n2, V(0, 30.0, 12.6), 5.0, 11, 7.6, 3.7, .5), (n2, V(0, 27.6, 9.8), 5.8, 11, 8.8, 4.2, 0), (n1, V(0, 25.0, 7.0), 6.4, 11, 9.6, 4.6, .5), (n1, V(0, 22.8, 4.4), 6.7, 9, 9, 4.8, 0)):
        for k in range(n):
            a = 2 * math.pi * (k + off) / n + rng.uniform(-.06, .06); o = X * math.sin(a) + U * -math.cos(a); d = -A * 1.05 + o * .52 + V(0, -.18, -.35); q = l * rng.uniform(.88, 1.12) * (.8 if math.cos(a) < -.5 else 1); tuft(g, c + o * r * (1, .96, .96), d, w, q, 2.5, o, "white" if math.cos(a) < -.45 else "tuft")
    # ---- the collar of Gleipnir, snapped in two, and what is left of the chain
    cc, cr = V(0, 26.0, 11.6), 6.9
    for k in range(12):
        if k in (4,): continue
        a = 2 * math.pi * k / 12; o = X * math.sin(a) + U * -math.cos(a); t = X * math.cos(a) + U * math.sin(a); R = np.stack([t, o, np.cross(t, o)], 1); dr = .8 if k in (3, 5) else 0; box(n1, "gold", cc + o * (cr + dr), (3.9, 1.7, 2.7), R @ rot(0, 0, {3: -14, 5: 14}.get(k, 0))); box(n1, "worn", cc + o * (cr + dr + .5), (2.0, 1.6, 1.5), R)
        if k in (3, 5): box(n1, "hot", cc + o * (cr + dr) + t * (1.9 if k == 3 else -1.9), (.5, 1.1, 1.6), R, lit=True)
    ch = G("chain", (6.6, 22.0, 13.2), n1, sway=(5, 0, 4), T=64); p = V(6.9, 21.0, 13.6)
    for k in range(5):
        if k == 2: ch = G("chain_low", p + (0, 1.2, 0), ch, sway=(6, 0, 5), T=64, late=8)
        link(ch, p, frame((.05, -1, .02), (0, 0, 1)) @ rot(0, 0, 90 * (k % 2) + 12), torn=k == 4); p = p + V(.06, -2.35, 0)
    # ---- head
    C = V(0, 32.6, 15.4); HR = rot(8); hd = G("head", (0, 30.6, 12.6), n2, sway=(1.1, 0, 0), T=90, late=30, walk=(7, (.8, 0, 0), 40)); h = lambda x, y, z: C + HR @ V(x, y, z); hb = lambda m, x, y, z, w, u, l, R=np.eye(3), **k: box(hd, m, h(x, y, z), (w, u, l), HR @ R, **k)
    hb("fur", 0, .4, 0, 9.4, 8.4, 7.6); hb("tuft", 0, 4.4, -.6, 6.6, 1.6, 7.4, rot(-6), taper=.8); hb("mask", 0, 2.9, 3.2, 5.0, 2.4, 3.4, rot(24)); hb("fur", 0, -.2, 6.6, 5.4, 3.7, 7.4, rot(3), taper=.86, tz=.86); hb("mask", 0, 1.5, 6.6, 3.0, 1.4, 7, rot(6), taper=.8); hb("white", 0, -1.8, 6.9, 5.7, 1.5, 6.8, taper=.84); hb("nose", 0, 1.0, 10.5, 2.9, 1.9, 1.5)
    hb("mouth", 0, -2.5, 5.9, 4.0, .5, 6.6)
    for s in (-1, 1):
        hb("mask", s * 3.2, 1.6, 3.6, 3.5, 2.9, 1.2, rot(0, s * 24)); box(hd, "eye", h(s * 3.45, 1.35, 4.15), (2.0, 1.5, 1.0), HR @ rot(0, s * 26, s * 13), lit=True); hb("dark", s * 3.25, 2.75, 4.2, 3.9, 1.2, 2.1, rot(8, s * 24, s * 17)); hb("white", s * 3.4, -.7, 3.4, 3.4, 2.6, 2, rot(0, s * 26))
        for y, l, w, u in ((2.0, 6.4, 3.6, .35), (-.8, 7.4, 3.8, -.1), (-3.0, 6.4, 3.4, -.5)): tuft(hd, h(s * 4.6, y, .6), HR @ V(s * .62, u, -1), w, l, 2.2, (s, .4, .5), "white" if y < 0 else "tuft")
        for q, l in ((9.2, 2.5), (7.6, 1.3), (6.2, 1.2), (4.9, 1.1)): hb("bone", s * (2.15 - .02 * q), -2.5 - l * .35, q, .8, .8, l, rot(90), taper=.4)
        e = G(f"ear_{'r' if s < 0 else 'l'}", h(s * 3.0, 4.2, -1.2), hd, sway=(-3, 0, s * 2), T=74, late=20 * (s > 0)); ER = HR @ rot(-6, s * 14, s * -13); q = h(s * 3.0, 4.0, -1.2); el = lambda x, y, z: q + ER @ V(x, y, z)
        ET = ER @ frame((0, 1, 0), (0, 0, 1))
        for m, y, w, l, d, z, t in (("fur", 2.6, 4.9, 6.2, 2.3, 0, .52), ("dark", 5.9, 2.7, 2.6, 1.7, -.1, .3), ("pink", 2.4, 3.0, 5.0, .8, .95, .4)): box(e, m, el(0, y, z), (w, d, l), ET, taper=t, tz=.7)
        tuft(e, el(-s * 1.1, .4, 1.3), ER @ V(0, 1, .22), 1.5, 2.8, .8, ER @ V(0, 0, 1), "white")
    JP = h(0, -2.4, 2.2); OPEN = rot(13); jw = G("jaw", JP, hd, sway=(1.5, 0, 0), T=45, out=1); j = lambda x, y, z: JP + HR @ OPEN @ V(x, y, z); JR = HR @ OPEN
    box(jw, "white", j(0, -1.2, 3.5), (4.5, 1.7, 7.0), JR, taper=.8); box(jw, "mouth", j(0, -.35, 3.4), (3.4, .4, 6.2), JR); box(jw, "pink", j(0, .1, 3.6), (2.2, .6, 5.6), JR @ rot(-4), taper=.8); tuft(jw, j(0, -1.8, 2.4), JR @ V(0, -.8, -.6), 3.6, 4.2, 1.8, JR @ V(0, 0, 1), "white")
    for s in (-1, 1):
        for q, l in ((6.4, 1.9), (5.0, 1.0), (3.8, 1.0)): box(jw, "bone", j(s * 1.7, -.4 + l * .35, q), (.7, .7, l), JR @ rot(-90), taper=.4)
    # ---- legs: black irons with golden rims, golden claws, a torn link at the right front and the left hind iron
    def paw(g, x, z, w=5.4):
        box(g, "white", (x, 1.7, z), (w, 3.4, 5.2)); 
        for k in (-1, 0, 1): t = V(x + k * 1.75, 1.35, z + 2.3); seg(g, "white", t, t + (0, -.1, 2.2), 1.6, 2.3); seg(g, "claw", t + (0, -.1, 1.8), t + (0, -.7, 3.9), .9, 1.1, taper=.4)
    def iron(g, p, w, R): box(g, "iron", p, (w, 3.4, w + .4), R); [box(g, "gold", V(*p) + R @ V(0, q, 0), (w + .7, .8, w + 1.1), R) for q in (-1.7, 1.7)]
    for s, n in ((-1, "r"), (1, "l")):
        x = s * 5.6; k = -.5 if s < 0 else .5; g = G(f"leg_f{n}", (s * 5, 20.5, 2.6), "rear", **walk(5, k, 38)); lo = G(f"leg_f{n}_low", (x, 11.6, 1.2), g, **walk(2 if s < 0 else 1, .62, 44))
        seg(g, "fur", (s * 5.4, 22, 3.4), (x, 11, 1.2), 5, 6.6, (0, 0, 1), taper=.9); tuft(g, (x, 13.6, -1.2), (0, -.75, -.7), 3.6, 5.4, 2.2)
        for y, l in ((23.8, 7.6), (20.2, 7.2)): tuft(g, (s * 7.7, y, 4.6), (s * .06, -.9, -.62), 5, l, 1.8, (s, .1, 0))
        for i in range(3): R = rot(6, 0, s * (38 - 13 * i)); c = V(s * (7.6 + .75 * i), 26.2 - 2.9 * i, 3.6 - .2 * i); u = 7.6 - 1.4 * i; box(g, "worn", c, (1.5, 4, u), R); box(g, "gold", c - R[:, 1] * 2, (1.9, .8, u + .6), R)
        box(g, "gold", (s * 8.8, 25.0, 3.6), (1.2, 2.4, 2.4), rot(6, 0, s * 30) @ rot(45)); box(g, "hot", (s * 9.2, 25.0, 3.6), (1.1, 1.4, 1.4), rot(6, 0, s * 30) @ rot(45), lit=True)
        seg(lo, "fur", (x, 12.4, 1.2), (x, 2.2, 2), 4.0, 4.6, (0, 0, 1)); iron(lo, (x, 6.6, 1.6), 4.6, rot(-4)); fo = G(f"leg_f{n}_foot", (x, 3.4, 2), lo, **walk(5, -k * .7, 26)); paw(fo, x, 2.8)
        x = s * 5.2; b = G(f"leg_b{n}", (s * 4.6, 21, -17), "beast", **walk(5, -k, 38)); lo = G(f"leg_b{n}_low", (x, 11.6, -14), b, **walk(1 if s < 0 else 2, .62, 44)); ft = G(f"leg_b{n}_foot", (x, 7.4, -20.4), lo, **walk(1 if s < 0 else 2, -.42, 30))
        seg(b, "fur", (s * 5, 23, -18.4), (x, 11.6, -13.8), 5, 8.6, (0, 0, 1), taper=.9, tz=.7); tuft(b, (s * 7.2, 21, -16.6), (s * .05, -.9, -.6), 5.4, 7.6, 1.9, (s, .1, 0)); tuft(b, (s * 6.8, 15.6, -16.4), (0, -.8, -.8), 4, 6.4, 2, (s, .1, 0))
        seg(lo, "fur", (x, 12.6, -13.6), (x, 7.4, -20.4), 3.8, 4.6, taper=.85); seg(ft, "fur", (x, 9.2, -21), (x, 2, -18.6), 3.4, 3.6, (0, 0, 1)); iron(ft, (x, 5.4, -19.8), 4.0, rot(-16)); paw(ft, x, -17.4, 5)
        lg, lp = (lo, None) if s < 0 else (ft, None)
    link("leg_fr_low", (-8.8, 5.4, 1.6), frame((0, -1, .1), (0, 0, 1)), 2, 3); link("leg_fr_low", (-8.8, 3.4, 1.7), frame((.1, -1, 0), (1, 0, 0)), 2, 2.8, torn=True)
    # ---- tail: one full plume
    Q = spline([(0, 25, -21.5), (0, 24.6, -27), (.4, 20.4, -33.4), (1.4, 17.2, -39.6), (2.6, 18.6, -45.6), (3.4, 22.2, -49.4)], 8); up = "beast"
    for i, wd in enumerate((5, 7.2, 8, 6)):
        up = G(("tail", "tail_b", "tail_c", "tail_d")[i], Q[2 * i], up, sway=(2, 4 + 1.5 * i, 0), T=58, late=8 * i); a, b = Q[2 * i], Q[2 * i + 2]; d = unit(b - a); R = frame(d); L = np.linalg.norm(b - a); box(up, "fur", (a + b) / 2, (wd * .74, wd * .74, L * 1.2), R)
        for k in range(8):
            a_ = 2 * math.pi * (k + .5 * (i % 2)) / 8; o = R @ V(math.sin(a_), math.cos(a_), 0); tuft(up, a + d * L * (.25 + .3 * (k % 2)) + o * wd * .3, d + o * .3, wd * .5, L * 1.02, 2.2, o, "white" if i == 3 or math.cos(a_) < -.5 else "tuft", t=.45)
    box(up, "white", Q[8] + d * 1.6, (3.4, 3.4, 6.6), R, taper=.3, tz=.3)
    # ---- the Brokenbond, held in the jaws by its grip; gone while the follower holds something else, and let go for the moves of the mouth
    G("jaw_blade", h(0, -2.7, 6.6), hd, held=1); d = HR @ unit(V(-1, -.06, -.36)); R = frame(d, HR @ V(0, .25, 1)); K = .265; O = h(.6, -2.9, 6.6); art = ROOT + "/docs/owner/art/follower_rework/fenrir/weapon/brokenbond_greatfang"
    HS, H0 = 1.15, V(0, 30.6, 12.6); big = lambda p: H0 + (p - H0) * HS
    for c in B.cubes:
        if c["grp"] in ("head", "jaw", "ear_r", "ear_l"): c["c"] = big(c["c"]); c["h"] = c["h"] * HS
    for g in B.groups:
        if g["name"] in ("jaw", "ear_r", "ear_l", "jaw_blade"): g["pivot"] = big(g["pivot"])
    O = big(O); B.weapon("jaw_blade", art, lambda p: O + (np.stack([p[:, 2], -p[:, 0], p[:, 1] - 10], 1) * K) @ R.T)
    return B
if __name__ == "__main__":
    B = make(); art = ROOT + "/docs/owner/art/follower_rework/beasts"; B.build(art + "/fenrir.blend"); B.write()
