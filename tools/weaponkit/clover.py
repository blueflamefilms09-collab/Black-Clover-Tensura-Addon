"""The Black Clover weapons, corrected after the anime (owner, 2026-12-26: keep them close to what they were, make them look like the real ones, fix the clovers). Pictures used: blackclover.fandom.com.
Valkyrie Drill Lance and Elsdocia keep their models (Elsdocia only gets a proper clover: clover_fix.py).
python -B clover.py <model dir> <sheet.png> [ids]     now / front / angled / in the hand"""
from swords_ref import *
from swords_ref import R as SWORDS


def leaf(x, y, r, n=3, stem=1.0, up=1):
    """Is (x, y) inside a clover of size r at 0, 0? n = 3: left, right and tip leaf, wide foot toward the hilt; n = 4 / 5: a true four / five leaf."""
    y *= up
    if n == 3:
        if any((x - a) ** 2 + (y - b) ** 2 < (r * .47) ** 2 for a, b in ((-.52 * r, 0), (.52 * r, 0), (0, .62 * r))): return True
        return -r * (.45 + stem) < y < .3 * r and abs(x) < r * (.14 + .3 * max(0, -y / r - .2) * (stem <= 1.0))
    for k in range(n):                                                           # every leaf is a heart: two round lobes and a wedge to the middle, with a gap to the next leaf
        q = math.pi / 2 + (k + .5 * (n == 4)) * 2 * math.pi / n; u, v = x * math.cos(q) + y * math.sin(q), -x * math.sin(q) + y * math.cos(q); f = 1.0 if n == 4 else .8
        if any((u - .66 * r) ** 2 + (v - s * .235 * f * r) ** 2 < (.29 * f * r) ** 2 for s in (1, -1)) or 0 < u < .68 * r and abs(v) < u * .66 * f - .02 * r: return True
    return False


def rimmed(x, y, r, **k): return 2 if leaf(x, y, r, **k) else 1 if any(leaf(x + a, y + b, r, **k) for a, b in ((1.1, 0), (-1.1, 0), (0, 1.1), (0, -1.1))) else 0
def noise(x, y, s=1): return ((math.sin(x * .55 + s) + math.sin(y * .31 + s * 2) + math.sin((x + y) * .23 + s) + math.sin(x * 1.3 - y * .7)) / 4)


def hoop(w, y, r, c, t=1.6, n=16, tilt=0.0, part="hoop", glow=200, x=0):
    """A flat hoop round the weapon's length."""
    a = skin_(2, 4, c, "plain", 1); g = a.copy(); g[..., 3] = glow; at = w.alloc(a, g); uv = [(at[0] + .1, at[1] + 1.9), (at[0] + 3.9, at[1] + 1.9), (at[0] + 3.9, at[1] + .1), (at[0] + .1, at[1] + .1)]
    V = lambda k, rr, dy: np.array((x + rr * math.cos(k), y + dy + rr * math.cos(k) * tilt, rr * math.sin(k)))
    for i in range(n):
        p, q = 2 * math.pi * i / n, 2 * math.pi * (i + 1) / n; m = (p + q) / 2; o = np.array((math.cos(m), 0, math.sin(m)))
        for P_, out in (([V(p, r, 0), V(q, r, 0), V(q, r, t), V(p, r, t)], o), ([V(q, r - t, 0), V(p, r - t, 0), V(p, r - t, t), V(q, r - t, t)], -o), ([V(p, r, t), V(q, r, t), V(q, r - t, t), V(p, r - t, t)], (0, 1, 0)), ([V(p, r - t, 0), V(q, r - t, 0), V(q, r, 0), V(p, r, 0)], (0, -1, 0))):
            for l in (0, 2): w.quad(part + ("_glow" if l else ""), [np.array(v) + np.array(out, float) * .05 * (l > 0) for v in P_], uv, out, l)


def emblem_(w, x, y, r, c, rim, z, n=4, part="emblem", glow=0, back=True, up=1):
    """A clover plate, painted pixel by pixel and cut out, on the front (and the back)."""
    h = int(r * 4.4) + 4; a = np.zeros((h, h, 4)); g = np.zeros((h, h, 4))
    for i in range(h):
        for j in range(h):
            u, v = (j + .5 - h / 2) / 2, (h / 2 - i - .5) / 2; k = rimmed(u, v, r, n=n, up=up)
            if k: a[i, j] = [*(rgb(rim) if k == 1 else mix(rgb(c), WHITE, .3 * ((i + j) % 5 == 0))), 255]
            if k == 2 and glow: g[i, j] = [*rgb(c), glow]
    at = w.alloc(a, g if glow else None); H = h / 4
    for s in (1, -1) if back else (1,):
        P_ = [np.array((x - s * H, y - H, s * z)), np.array((x + s * H, y - H, s * z)), np.array((x + s * H, y + H, s * z)), np.array((x - s * H, y + H, s * z))]; uv = [(at[0] + .02, at[1] + h - .02), (at[0] + h - .02, at[1] + h - .02), (at[0] + h - .02, at[1] + .02), (at[0] + .02, at[1] + .02)]
        w.quad(part, P_, uv, (0, 0, s), 0)
        if glow: w.quad(part + "_glow", [p + (0, 0, s * .06) for p in P_], uv, (0, 0, s), 2)


def destroyer(licht=False):
    w = X(701 + licht); K, D, L, S_, E = ("D3DCE6", "A9B6C6", "F4F8FC", "FFFFFF", "FFE9A8") if licht else ("34303A", "1A171E", "57505E", "8C8494", "C2203A")
    w.hold(5, 34); w.beam("body", (0, 2), (0, 18), 9.4, 7.4, D if licht else K, "metal", -3.7, 6.8, 0, 6); w.beam("body", (0, 18), (0, 37), 6.8, 6, D if licht else K, "metal", -3, 8, 0, 6.6); w.cube(0, 1, 3, 10.4, -4.1, 4.1, L, "metal")
    for s in (1, -1): w.beam("body", (s * 4, 50), (s * 14, 50), 8.4, 6.4, D if licht else K, "metal", -3.2, 9, 0, 6.8); w.beam("body", (s * 14, 50), (s * 23, 50), 9, 6.8, D if licht else K, "metal", -3.4, 12.6, 0, 8); w.beam("body", (s * 22.4, 50), (s * 24, 50), 12.8, 8.4, L, "metal", -4.2)
    n = [(37, 3.4), (42, 4), (46, 6), (54, 6), (58, 4), (62, 4.4), (67, 9)]; slab(w, 37, 67, n, n, D if licht else K, None, 3.4, seg=10, part="body")                              # the cross has round notches
    out = [(66, 12), (150, 12.6), (162, 13.4), (172, 16), (182, 21.4), (184, 21.8), (188.6, 14.5), (191, 7), (192, 0)]; A = lambda y: float(np.interp(y, *zip(*out)))
    def paint(x, y):
        k = rimmed(x, y - 166, 8.6, stem=.15); a = A(y)
        if k == 2 or (128 < y < 166 and abs(x) < (y - 128) * .045): return "0A080C" if not licht else "23262E"                                                       # the clover and its long thin foot
        if k == 1: return (E, 150)
        d = a - abs(x)
        if y < 188 and d < 1.2 or y > 189: return (S_, 60 if licht else 0)
        if d < 2.6: return L
        if licht: return D if y < 78 and noise(x, y, 3) > .1 else (S_ if (x * .7 + y) % 46 < 5 else K)
        q = noise(x, y); return "121015" if q > .3 else "4A2430" if q < -.52 else L if q < -.36 and int(x + y) % 2 else K
    slab(w, 66, 192, out, out, K, paint, 3, seg=26, glow=E); return w, 192


def dweller(licht=False):
    w = X(705 + licht); K, D, L, S_, E, N = ("DCE8F0", "9FB9C8", "FFFFFF", "FFFFFF", "FFE9A8", "3C5468") if licht else ("35363E", "0C0C10", "50525E", "8E929E", "D0223A", "08080A")
    m = "8FA3A8" if licht else "2C2E30"; ml = "D6DEDC" if licht else "5E645E"
    w.hold(9, 38); w.orb(4.6, 5.2, E if licht else "7A1424", "FFFFFF" if licht else "FF5A6A", dk(E if licht else "7A1424", .4)); w.cube(0, 8, 10, 7, -3.4, 3.4, ml, "metal"); w.cube(0, 10, 38, 5.6, -2.8, 2.8, m, "metal")
    for k in range(6): w.beam("body", (-3.1, 11 + k * 4.4), (3.1, 14 + k * 4.4), 1.8, 6.8, ml, "metal", -3.4)                                                 # the spiral grip
    # the four-sided knotted guard: a boss with two hooked horns, front and back scrolls
    w.cube(0, 37, 41, 12, -5, 5, ml, "metal"); w.cube(0, 41, 51, 15, -6.4, 6.4, m, "metal", w1=11, d1=10); w.cube(0, 50.6, 53, 9, -4.6, 4.6, ml, "metal")
    for s in (1, -1):
        w.beam("body", (s * 6, 45), (s * 15, 42), 7, 8, m, "metal", -4, 5.4, 0, 6.4); w.beam("body", (s * 14, 42), (s * 18.4, 46.6), 5, 6, ml, "metal", -3, 3.4); w.beam("body", (s * 17.6, 46), (s * 14.4, 50), 3, 5, m, "metal", -2.5, 2)
        w.beam("body", (s * 3, 48), (s * 6.4, 43.4), 1.8, 14.2, ml, "metal", -7.1); w.gem(45, 5, E if licht else "8A1626", "FFFFFF" if licht else "FF6A78", x=0, glow=not licht) if s > 0 else None
    n = [(50, 4.6), (58, 4), (66, 5)]; slab(w, 50, 70, n, n, D if licht else K, None, 3, seg=4, part="body"); emblem_(w, 0, 58, 5.4, ml, D if licht else L, 3.2, 4)     # the round knot on the neck
    out = [(58, 13), (62, 14), (120, 15), (158, 17), (168, 16), (180, 9), (191, 0)]; A = lambda y: float(np.interp(y, *zip(*out)))
    def paint(x, y):
        a = A(y); d = a - abs(x); u = abs(x)
        ch = 4.6 if y < 150 else max(0, 4.6 * (176 - y) / 26)
        star = min(abs(y - 154) * 1.6 + max(0, u - 4) * .5, 9)                                                                                              # the long star near the tip
        if u < .8 and y < 172: return L
        if u < ch or (4 <= u < 10.4 and abs(y - 153 - (u - 4) * .9) < (10.4 - u) * .34 + .3): return D if not licht else ("A9C0CE" if u > ch - 1 else D)
        if y < 112 and u > ch + .8:                                                                                                                           # stones and four-pointed stars by the guard
            r = (y - 60) % 13; c = u - ch - (a - ch) / 2; e = abs(r - 6.5)
            if (e + .35) * (abs(c) + .35) < 1.9 and max(e, abs(c)) < 4.6: return N
            if abs(c) < .6 and e > 4.2 or (e < .6 and d > 1): return N if licht else "1C1D23"
            if int(r) in (0, 12): return L
        if d < 1.3: return S_, (70 if licht else 0)
        if d < 3: return L
        if not licht: q = noise(x, y, 5); return "24252B" if q > .34 else "5A6272" if q < -.55 else K
        return S_ if (y + x) % 58 < 6 else K
    slab(w, 58, 191, out, out, K, paint, 2.8, seg=24, glow=E); return w, 192


def vow():                                                                       # the wizard king's rapier: white blade, green and gold, a true four-leaf clover at the guard
    w = X(711); G, Gd, GR, Wh = "E0B848", "8E6A20", "3FD07E", "F4FAF6"
    w.hold(9, 34); w.orb(5, 4.8, "9FF0C0", "FFFFFF", "2C9A5C"); w.cube(0, 9, 34, 5.4, -2.7, 2.7, "2E5A44", "wood"); [w.beam("body", (-2.8, 10 + k * 5), (2.8, 13 + k * 5), 1.3, 6.2, G, "metal", -3.1) for k in range(5)]; [w.cube(0, y, y + 2, 7, -3.5, 3.5, G, "metal") for y in (7.6, 33)]
    w.beam("body", (-17, 40), (17, 40), 3.6, 5, G, "metal", -2.5); [w.orb(40, 3, G, "FFF2C0", Gd, x=s * 18) for s in (1, -1)]
    [w.beam("body", p, q, 2.2, 2.6, G, "metal", -1.3) for p, q in (((-17, 39), (-17.6, 28)), ((-17.6, 29), (-14, 15)), ((-14.4, 16), (-3, 7)))]                              # knuckle bow
    w.cube(0, 38, 50, 8, -3, 3, G, "metal", w1=5); emblem_(w, 0, 46, 12, GR, "FFF0B0", 3.6, 4, glow=110)
    out = [(48, 5), (60, 4.4), (150, 3.6), (180, 2.2), (192, 0)]
    slab(w, 48, 192, out, out, Wh, lambda x, y: ((GR, 210) if abs(x) < .8 and y < 128 else ("FFFFFF", 110) if abs(x) > 1.6 else ("DDF2EA", 60)), 2, seg=16, glow="7FFFB4"); return w, 192


FIRE = ("FFF6B0", "FFD23F", "FF9A20", "E8481C", "8E1A14")
def flame(x, y, a): return FIRE[min(4, int(max(0, abs(x) / max(a, .1) * 3.4 + noise(x, y * .7, 2) * 1.6 + .3)))]


def lion():                                                                      # crimson shaft, a gold lion with a burning mane, the spear head of fire grows out of its jaw
    w = X(713); G, Gd = "E0A83A", "8A5A1A"; haft(w, 146, "8E1C1C", G, 6, y0=5)
    [w.cube(0, y, y + 3, 8, -4, 4, G, "metal") for y in (30, 58, 104, 126)]
    for s in (1, -1):                                                             # the mane, block flames in two rows
        for k, (a, r, c) in enumerate(((-62, 21, "C22A18"), (-30, 23, "E8561C"), (2, 23, "C22A18"), (32, 21, "E8561C"), (58, 18, "FF9A20"))): q = math.radians(a); w.beam("mane", (s * 4, 153), (s * r * math.cos(q), 153 + r * math.sin(q)), 9, 7, c, "wood", -3.5, 2.4, 90, 3)
    w.beam("mane", (0, 150), (0, 130), 12, 11, "E8561C", "wood", -5.5, 3, 90, 5)
    vox(w, ["yy.....yy", "ydyyyyydy", ".yyyyyyy.", "ydddyddd y".replace(" ", "")[:9], "ykWyyyWky", "yyywywyyy", ".ywwkwwy.", ".wwkkkww.", ".wWkkkWw.", "..wwwww..", "...ddd..."], {"y": G, "d": Gd, "W": "FFFFFF", "k": "2A1208", "w": "F6D88A"}, 140, px=2.4, d=15)
    out = [(160, 4), (170, 8.6), (186, 10), (200, 7), (216, 3), (226, 0)]; A = lambda y: float(np.interp(y, *zip(*out)))
    slab(w, 160, 226, [(y, k * (1 + .13 * math.sin(y * .5))) for y, k in zip(np.linspace(160, 226, 22), map(A, np.linspace(160, 226, 22)))], [(y, k * (1 + .13 * math.sin(y * .5 + 2.4))) for y, k in zip(np.linspace(160, 226, 22), map(A, np.linspace(160, 226, 22)))], "FF9A20", lambda x, y: (flame(x, y, A(y)), 200), 3, seg=20, glow="FF9A20")
    [w.beam("mane", (s * 7, 172), (s * 12, 186), 4, 3, "FF9A20", "wood", -1.5, .8, 150) for s in (1, -1)]; return w, 226


def eagle():                                                                     # the limbs are two silver wings: every feather lies over the next; the eagle's head looks forward over the hand
    S_, L, B, GR = "C4D0DE", "F2F7FC", "7F93AE", "6FE0B0"; limb = [(1, 8), (7, 24), (4, 46), (-8, 70), (-22, 92)]
    def extra(w, T):
        w.__class__ = X                                                           # the bow kit makes a plain Weapon; the boxes need X
        P_ = np.array(limb, float); s_ = np.r_[0, np.cumsum(np.linalg.norm(np.diff(P_, axis=0), axis=1))]
        at = lambda u: np.array([np.interp(u * s_[-1], s_, P_[:, k]) for k in (0, 1)])
        for u in (1, -1):
            for row, (n, a0, ln, c, z) in enumerate(((8, 34, 25, S_, 0), (7, 24, 17, L, .9), (6, 15, 9, B, 1.7))):
                for k in range(n):
                    f = (k + .7) / n; p = at(.1 + .8 * f); q = math.radians(90 - a0 - 16 * (1 - f)); e = p + ln * (.72 + .34 * f) * np.array((math.cos(q), math.sin(q)))
                    m = p + (e - p) * .72
                    w.beam("feather", (p[0], T + u * p[1]), (m[0], T + u * m[1]), 5.6, 2.2 - row * .1 + z, c, "metal", -(2.2 + z) / 2, 6.2); w.beam("feather", (m[0], T + u * m[1]), (e[0], T + u * e[1]), 6.2, 2 + z, lt(c, .3), "metal", -(2 + z) / 2, 2.4)
        w.beam("eagle", (4, T + 13), (15, T + 15), 11, 9, L, "metal", -4.5, 9, 0, 8); w.beam("eagle", (14, T + 15), (20, T + 13), 6, 5, "E0B848", "metal", -2.5, 4.6); w.beam("eagle", (19, T + 13.6), (21, T + 8), 3.4, 3.6, "C08A28", "metal", -1.8, 1.4)
        for z in (-4.9, 4.1): w.beam("eagle", (10, T + 16), (12.4, T + 16.4), 2.4, .8, "2AA878", "plain", z, 2.4, 160)
    w = bow(715, limb, S_, 3, "BFFFE4", "DFF6FF", "3E5A54", S_, GR, extra=extra); return w


def halberd():                                                                   # black as a dead star, edged in magenta, the five-leaf clover cut into the axe
    w = X(717); K, D, L, E, P_ = "2B2434", "14101A", "4C4260", "FF3FB4", "8E2A86"; haft(w, 172, K, P_, 6, y0=5)
    [w.cube(0, y, y + 2.6, 8.2, -4.1, 4.1, E, "plain", glow=130) for y in (32, 66, 112, 140)]; w.cube(0, 150, 186, 10, -5, 5, D, "metal"); [w.cube(0, y, y + 3, 12, -6, 6, L, "metal") for y in (148, 184)]
    ax = [(126, 17), (131, 27), (138, 34), (148, 40), (160, 43.4), (168, 44), (176, 43.4), (188, 40), (198, 34), (205, 27), (210, 17)]; A = lambda y: float(np.interp(y, *zip(*ax)))
    bk = [(126, -16.6), (134, -17), (146, -13), (154, -6), (160, -3), (176, -3), (182, -6), (190, -13), (202, -17), (210, -16.6)]
    def paint(x, y):
        a = A(y); k = rimmed(x + 24, y - 168, 13, n=5)
        if k == 2: return (E, 230)
        if k == 1: return "0A060E"
        d = a + x
        return (E, 220) if d < 1.6 else ("C22A92", 120) if d < 3 else L if d < 4.4 else D if noise(x, y, 4) > .3 else K
    slab(w, 126, 210, ax, bk, K, paint, 2.6, seg=30, glow=E, part="axe")
    w.beam("spike", (5, 168), (24, 176), 10, 6, K, "metal", -3, 5, 0, 4); w.beam("spike", (23, 175.6), (31, 188), 5, 4, E, "metal", -2, 1, 120, 1)
    out = [(186, 4), (200, 6.4), (208, 7), (238, 0)]; slab(w, 186, 238, out, out, K, lambda x, y: ((E, 200) if abs(x) < .8 and y < 228 else L if abs(x) > 5 else K), 3, seg=10, glow=E); return w, 238


def bat():                                                                       # a real baseball bat: long taper, round end, taped grip, knob; scorched wood with fire licking up the barrel
    w = X(719); Wd, D, ST = "7A4622", "2A1610", "8A8F98"; w.hold(8, 44)
    w.orb(4.4, 5.6, Wd, "C98A4C", D); prof = [(8, 5.6), (44, 6.2), (76, 9), (108, 13.4), (150, 16), (166, 15), (171, 11)]
    for (y0, a), (y1, b) in zip(prof, prof[1:]):
        c = "33241E" if y1 <= 44 else Wd
        w.cube(0, y0, y1, a, -a / 2, a / 2, c, "wood", w1=b, d1=b)
        if True:
            n = len(w.q); w.cube(0, y0, y1, a * .99, -a * .495, a * .495, c, "wood", w1=b * .99, d1=b * .99)
            for q in w.q[n:]:
                for v in q[3]: x, z = v[0], v[2]; v[0], v[2] = (x - z) * .7071, (x + z) * .7071
    [w.beam("tape", (-3.6, 10 + k * 4.4), (3.6, 13.4 + k * 4.4), 1.9, 7.6, "C8402A", "wood", -3.8) for k in range(8)]
    [w.cube(0, y, y + 2.4, d, -d / 2, d / 2, ST, "metal") for y, d in ((46, 8), (98, 13.6), (160, 17.2))]
    for k in range(12): a = k * math.pi / 6; r = 8.6; w.beam("stud", (r * math.cos(a), 118 + k % 3 * 14), (r * math.cos(a) * 1.0 + .01, 121 + k % 3 * 14), 3, 3, "FFC04A", "metal", r * math.sin(a) - 1.5, None, 150)
    for k in range(8):                                                           # flames, blocky tongues that climb the barrel
        a = k * math.pi / 4 + .3; r = 8.4; x, z = r * math.cos(a), r * math.sin(a); h = 34 + 13 * (k % 3); y = 104 + 9 * (k % 2)
        for j, (f, wd) in enumerate(((0, 5), (.4, 4), (.75, 2.6))): w.beam("fire", (x * (1 + .05 * j), y + h * f), (x * (1.05 + .05 * j) + (1.4 if k % 2 else -1.4), y + h * (f + (.4, .35, .3)[j])), wd, wd * .8, FIRE[(3, 2, 1)[j]], "wood", z * (1 + .05 * j) - wd * .4, (4, 2.6, .6)[j], 190)
    for k in range(6): a = k * math.pi / 3; w.beam("fire", (5 * math.cos(a), 166), (6.6 * math.cos(a) + 1, 180 + 5 * (k % 2)), 5, 4, FIRE[1 + k % 2], "wood", 5 * math.sin(a) - 2, .8, 200, .8)
    return w, 180


def zephyr():                                                                    # the anime's long green blade: zigzag slit at the root, feathered crescent guard, hoops at the hilt, clover-cross pommel
    w = X(721); G, L, Dp, K = "7CF08A", "D6FFD0", "2E9A58", "14301F"; w.hold(12, 46)
    emblem_(w, 0, 5, 6.6, "4FD0B0", L, 1.6, 4, glow=150); w.cube(0, 2, 8, 6, -1.5, 1.5, G, "metal", glow=60); w.cube(0, 9, 12, 6, -3, 3, L, "metal"); w.cube(0, 12, 46, 4.6, -2.3, 2.3, G, "metal", glow=50); [w.cube(0, y, y + 1.6, 6, -3, 3, L, "metal") for y in (28, 45)]
    with turning(w, speed=3): hoop(w, 47, 17, "C8FFC0", tilt=.12)
    with turning(w, speed=-2.2): hoop(w, 51, 12, "9FF7A0", tilt=-.15)
    w.cube(0, 46, 60, 6, -2.6, 2.6, L, "metal", glow=60)
    for s in (1, -1):                                                             # the crescent and its feathers
        for p, q, a, b in (((3, 58), (13, 58), 6, 7), ((12, 57), (19, 63), 7, 7), ((18, 62), (17, 73), 7, 6), ((17.4, 72), (9, 82), 6, 4)): w.beam("guard", (s * p[0], p[1]), (s * q[0], q[1]), a, 5, G, "metal", -2.5, b, 70)
        for k, (dx, dy) in enumerate(((13, 3), (12, -3), (9, -9))): w.beam("guard", (s * (17 - k), 60 - k * 2), (s * (17 + dx), 60 + dy), 4.4, 3.4 + k * .3, L, "metal", -1.7, 1.8, 90, 1.6)
        w.spins = getattr(w, "spins", []); [star4(w, s * x, y, 3.6, L, L) for x, y in ((26, 76), (22, 84))]
    out = [(76, 8), (84, 8.6), (178, 8.6), (182, 8), (194, 0)]
    def paint(x, y):
        u = abs(x)
        if y < 97 and u < 2 + 1.5 * (int(y) // 4 % 2): return K                                                     # the zigzag slit
        if abs(u + abs(y - 180) * .8 - 5) < .8: return Dp                                                          # the diamond by the point
        if u < .8 and y < 174: return Dp
        return (L, 120) if u > 6.8 or y > 188 else (G, 90) if (y + u * 2) % 34 > 4 else ("A8FFAC", 110)
    slab(w, 76, 194, out, out, G, paint, 2.2, seg=20, glow="8CFF9A"); return w, 194


def boreas():                                                                    # the anime's halberd of wind (episode 172): white crescent on two curved arms, clover crest with small wings, leaf point, down tuft, a hoop round the pole
    w = X(727); G, L, Dp, H = "A9F09A", "F2FFEC", "4FB868", "7CFF8C"; w.hold(66, 118)
    w.cube(0, 6, 160, 4.6, -2.3, 2.3, G, "metal", glow=70); w.cube(0, 66, 118, 5.2, -2.6, 2.6, "C4F7B8", "metal", glow=70); [w.cube(0, y, y + 2, 7, -3.5, 3.5, L, "metal", glow=60) for y in (64, 118)]
    w.cube(0, 2, 8, 7, -3.5, 3.5, L, "metal", glow=80, w1=5, d1=5); w.beam("leaf", (0, 3), (0, -8), 5, 3.4, G, "metal", -1.7, 1, 90, 1)
    with turning(w, speed=2.4): hoop(w, 134, 11.5, L, 1.4, n=20, tilt=.12)
    for r, (y, n, ln, c) in enumerate(((146, 6, 9, G), (152, 7, 10, "C9F8BE"), (158, 8, 11, L))):                       # the tuft of down below the head
        for k in range(n):
            a = 2 * math.pi * (k + .5 * (r % 2)) / n; x, z = math.cos(a), math.sin(a); w.beam("down", (x * 2, y), (x * (4.6 + r), y + ln), 3.6, 3, c, "metal", z * (3 + r * .6) - 1.5, 1.6, 90, 1.2)
    w.cube(0, 158, 180, 5, -2.4, 2.4, G, "metal", glow=80)
    for p, k in ((((0, 190), (-6, 195), (-12, 200), (-19, 204)), 9), (((0, 179), (-7, 177.5), (-14, 174), (-22, 169)), 9)):                # the two arms that carry the blade
        for a, b in zip(p, p[1:]): w.beam("body", a, b, k, 4.4, G, "metal", -2.2, None, 80)
    trunk = [(172, 1), (175, 5), (178, 7), (191, 7), (195, 5), (198, 1)]; slab(w, 172, 198, trunk, [(y, 13 if 177 < y < 192 else 6) for y, _ in trunk], G, lambda x, y: (G if noise(x, y, 2) < .4 else "C4F7B8", 90), 3, seg=12, glow=H, part="body")
    w.beam("crest", (12, 184.5), (25, 184.5), 13, 5, G, "metal", -2.5, 1, 100, 2)
    for s in (1, -1):
        for k, (dx, dy) in enumerate(((0, 16), (3, 14), (5.6, 10.5))): w.beam("crest", (11 + k * 2, 184.5 + s * 5), (11 + dx, 184.5 + s * dy), 3.6, 4 - k * .5, L if k % 2 else "CFFAC4", "metal", -(4 - k * .5) / 2, 1.8, 110)
    emblem_(w, 10.5, 184.5, 4.4, "2F9A54", "E8FFE0", 3.6, 4, glow=120)
    reach = P((0, 0), (.12, 4), (.3, 6.4), (.5, 6.6), (.72, 7), (.86, 7), (1, 0))
    def wind(t, g, R):                                                           # white edge, faint streams of wind along the blade, green line at the back
        h, m = t.shape[:2]
        for i in range(m):
            k = reach((i + .5) / m)
            for r in range(h):
                d = (r + .5) / h * 2 * k; c, s = ("FFFFFF", 200) if d < 1.5 else (Dp, 60) if d > 2 * k - 1 else ("E4FADC", 90) if (d + 1.3 * math.sin(i * .16)) % 4.6 > .9 else ("B6EFB0", 120)
                t[r, i, :3] = rgb(c); g[r, i] = [*rgb(c), s]
    w.blade([(-22.5, 148), (-25.6, 160), (-28.8, 172), (-30, 184), (-28.4, 196), (-23.6, 208), (-16.5, 218), (-9, 226)], reach, reach, edge="", th=2.6, seg=30, pal=C(L), hamon=0, glow=H, lore=wind, z=0, part="axe")
    w.beam("neck", (0, 197), (0, 206), 7, 4.6, G, "metal", -2.3, 5, 90); [w.beam("neck", (s * 2.4, 200), (s * 6.6, 206 - 3 * (s > 0)), 3.6, 3.4, "C9F8BE", "metal", -1.7, 1.4, 100) for s in (1, -1)]
    tip = [(204, 3), (209, 5.6), (222, 6), (230, 4.4), (240, 0)]; slab(w, 204, 240, tip, tip, L, lambda x, y: (Dp, 80) if abs(x) < .8 and y < 232 or y < 208 + abs(x) * 1.6 and y > 206 + abs(x) * 1.6 else ("FFFFFF", 150) if abs(x) > 4.4 else ("E4FADC", 90), 2.8, seg=12, glow=H, part="point")
    return w, 240


def euros():                                                                    # the wind spirit's recurve: broad leaf wings split into feathers, bracts at the hand, a glowing hoop and clover in front
    G, L, Dp = "9BEFA0", "E2FFD8", "3FA868"; limb = [(1, 8), (9, 26), (8, 44), (-6, 66), (-18, 82), (-15, 97)]
    def extra(w, T):
        w.__class__ = X
        for u in (1, -1):
            for k, (path, wd, c) in enumerate(((((7, 34), (15, 56), (18, 74), (25, 96)), 8.4, G), (((8, 34), (9, 58), (10, 74), (15, 92)), 7.4, "C4F7BE"), (((8, 34), (4, 54), (2, 70), (4, 86)), 6, G))):     # the limb opens into a wing of three broad feathers
                w.blade([(x, T + u * y) for x, y in path], P((0, 1.5), (.3, .8 * wd), (.55, wd), (.85, wd * .6), (1, 0)), edge="", th=2.6 - .5 * k, seg=12, pal=pal(Dp, c, L, L), hamon=0, glow="9CFFA8", part="leaf", z=(0, .9, -.9)[k],
                        lore=lambda a_, g_, R_: [line(a_, g_, [(0, .5), (.94, .5)], L, "9CFFA8", 1)] + [line(a_, g_, [(q, .5), (q + .14, .5 + s * .36)], Dp, "3FA868", 1) for q in (.2, .35, .5, .65) for s in (1, -1)])
            for p, q in (((4, 14), (-8, 24)), ((8, 22), (-3, 34))): w.beam("leaf", (p[0], T + u * p[1]), (q[0], T + u * q[1]), 6, 4, G, "metal", -2, 1.6, 40, 2)
            for a, b in (((16, 60), (34, 78)), ((18, 80), (34, 62))): w.beam("spark", (a[0], T + u * a[1]), (b[0], T + u * b[1]), 1.6, 1.6, L, "plain", -.8, .7, 170)     # the crossed light by the wing
        n = len(w.q); hoop(w, 0, 11, "D8FF9A", 1.5)                               # turned to stand round the arrow
        for q in w.q[n:]:
            for v in q[3]: x, y = v[0], v[1]; v[0], v[1] = 13 + y, T + x
    return bow(723, limb, G, 4, "9CFFA8", "E8FFE0", "2E7A52", L, "4FE0A0", extra=extra)


def apprentice():                                                                # plain recruit's sword: honest steel, worn leather, the Clover Kingdom's stamp on the guard
    w = X(725); S_, B, Lh = "A8B0BC", "B08438", "6A4428"; w.hold(9, 38); w.cube(0, 1, 9, 9, -3.6, 3.6, B, "metal", w1=7.4); w.cube(0, 9, 38, 5.6, -2.8, 2.8, Lh, "wood"); [w.cube(0, 11 + k * 5, 13 + k * 5, 6.4, -3.2, 3.2, dk(Lh, .3), "wood") for k in range(5)]
    w.beam("body", (-20, 42), (20, 42), 6, 6, B, "metal", -3); [w.cube(s * 20, 37.6, 46.4, 5, -3.6, 3.6, lt(B, .2), "metal") for s in (1, -1)]; w.cube(0, 36, 49, 12, -4, 4, B, "metal"); emblem_(w, 0, 42.4, 6, "2E6A3C", "F0D890", 4.1, 3)
    out = [(48, 7.6), (164, 6.8), (178, 5), (188, 0)]
    def paint(x, y):
        u = abs(x); d = float(np.interp(y, *zip(*out))) - u
        if (y, x < 0) and x < 0 and any(abs(y - q) < 1.2 for q in (96, 131)) and d < 1.4: return "4E5662"        # two practice nicks
        return "7C8592" if u < 1.6 and y < 150 else "E6ECF4" if d < 1.2 else "C2CAD6" if d < 2.6 else S_
    slab(w, 48, 188, out, out, S_, paint, 2.2, seg=18); return w, 188


R = dict(demon_destroyer_sword=destroyer, demon_dweller_sword=dweller, licht_destroyer_sword=lambda: destroyer(True), licht_dweller_sword=lambda: dweller(True), wizard_kings_vow=vow, crimson_lions_flame_lance=lion, silver_eagles_galewing_bow=eagle,
         magic_emperors_black_halberd=halberd, magnas_soul_bat=bat, spirit_of_zephyr=zephyr, spirit_of_boreas=boreas, spirit_of_euros=euros, apprentices_training_sword=apprentice)

if __name__ == "__main__":
    import all_run, compare as CP
    from PIL import Image, ImageDraw, ImageFont
    out, png = sys.argv[1:3]; only = sys.argv[3].split(",") if len(sys.argv) > 3 else list(R); all_run.RS.update(R); W_, H_ = 300, 700; F_ = lambda n: ImageFont.load_default(n); cw = W_ * 3 + 420 + 40
    im = Image.new("RGB", (cw * 2, 10 + (len(only) + 1) // 2 * (H_ + 60)), (16, 18, 26)); d = ImageDraw.Draw(im); lang = __import__("json").load(open(os.path.join(V.A, "lang/en_us.json")))
    for n, i in enumerate(only):
        m, quads = all_run.build(i, out); print(i, quads, flush=True); x0, y0 = n % 2 * cw, 10 + n // 2 * (H_ + 60); k = os.path.join(out, i); now = os.path.join(V.A, "weapon_meshes", i + ".txt"), os.path.join(V.A, "textures/entity/weapon", i)
        cells = [turned(V.load(now[0]), now[1], W_, H_, 0)] + [turned(m, k, W_, H_, q) for q in (0, 50)] + [CP.hand(m, k, i, 420, H_, yaw=150, dist=3.6, target=(.45, .9, -.6), bg=(.36, .39, .46), bright=1)]
        for c, a in enumerate(cells): im.paste(a, (x0 + c * W_ + (20 if c else 0), y0))
        d.text((x0 + 10, y0 + H_ + 8), lang["item.anime_multiverse." + i], font=F_(34), fill=(255, 255, 255)); [d.text((x0 + q * W_ + 30 * (q > 0) + 8, y0 + 8), t, font=F_(26), fill=(255, 214, 110)) for q, t in enumerate(("NOW", "NEW", "", ""))]
    im.save(png)
