"""Builds the two remade weapons:  <python with bpy 5.3> build.py [bastion_aegis|sanguine_regalia]   -> ../model/"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import kit as K
from kit import *
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "model")
GOLD = [(58, 32, 20), (98, 58, 24), (146, 92, 30), (192, 134, 42), (226, 176, 66), (248, 214, 112), (255, 244, 188)]
STONE = [(30, 34, 46), (48, 54, 68), (68, 76, 90), (92, 100, 112), (118, 126, 136), (148, 156, 162), (186, 194, 196)]
IRON = [(16, 18, 26), (26, 30, 40), (38, 44, 56), (54, 62, 76), (78, 88, 102)]
MOSS = [(40, 66, 40), (62, 96, 48), (92, 130, 58)]
LEATHER = [(48, 28, 22), (74, 42, 30), (98, 58, 42), (120, 74, 52), (146, 92, 66), (170, 112, 80)]
GRIP = [(26, 20, 34), (36, 30, 46), (46, 38, 56), (72, 60, 84)]
CYAN = [(8, 62, 104), (14, 112, 168), (28, 172, 222), (92, 222, 250), (206, 250, 255)]


def shaded(ramp, base, p, n, e, i, occ, noise=0.16, hi=0.2):
    """The common pixel shading: base value, light from above, a one-pixel lit rim on convex edges, dark creases, grain."""
    v = base + 0.10 * n.y - 0.75 * occ
    if e < 1.0: v += hi
    if i < 1.0: v -= 0.12
    q = [math.floor(c * D) for c in p]
    return v + (h(*q) - 0.5) * noise + (h(q[0] // 3, q[1] // 2, q[2] // 3, 5) - 0.5) * noise


def gold(p, n, e, i, occ, name=""):
    """Clean moulded gold: lit top and left edges, dark undersides, plates of slightly different tone as on the shipped frame, a few deliberate scratches. No noise."""
    v = 0.56 + 0.20 * n.y - 0.06 * n.x - 0.55 * occ
    if abs(n.z) > .6:
        if e < 1.0: v += 0.24 if K.TO[1] > .5 or K.TO[0] < -.5 else -0.17
        if name.startswith(("rim", "bar_")): v += (-0.09, 0.05, 0.0)[int((p.y if name == "rim" else p.x + 40) // 5.2) % 3]
        k = int((p.x + 60) // 6), int((p.y + 60) // 7)
        if e > 1.2 and h(*k, 21) > .72 and abs((p.x - p.y * .6) % 6 - 3) < .27: v += 0.14
    if i < 1.0: v -= 0.16
    return pick(GOLD, v)


# ================================================================ Bastion Aegis
U = 0.2475                                                                                 # shipped mesh units (202 tall) to this model's (50 tall)


def aegis():
    K.reset()
    K.D = 2.0
    BX = 0.005
    bend = lambda c: (c.x, c.y, c.z - BX * c.x * c.x)
    CY = 101 * U                                                                          # the boss sits where the shipped one does
    outline = [(-15.3, .6), (15.3, .6), (15.3, 46.4), (-15.3, 46.4)]                       # the shipped slab: straight sides, flat bottom
    rect = lambda x0, y0, x1, y1: [(x0, y0), (x1, y0), (x1, y1), (x0, y1)]
    # ---- back: plain stone courses as on the shipped slab (the middle one dark), and the wall core whose dim light shows between the stones
    for a in range(-14, 14, 4):
        prism("mortar%d" % a, rect(a, 1.6, a + 4, 45.4), -0.2, 0.35, "mortar", back=False)
    for y0, y1, cuts in ((1.6, 11.6, (4,)), (11.6, 21.4, (-5,)), (21.4, 28.4, (0,)), (28.4, 38, (6,)), (38, 45.4, (-3,))):
        for a, b in zip((-14, *cuts), (*cuts, 14)):
            box("stoneback_%g_%g" % (a, y0), (a, y0, -1.3), (b, y1, -0.2), "stone", open_faces=("+z",))
    for y in (9.0, 37.0):
        for a in (-12, -4, 4):
            box("brace", (a, y, -2.0), (a + 8, y + 2.2, -1.2), "iron", open_faces=("+z",))
    # the two brown straps and the dark handle of the shipped shield, at the same height and depth
    for y in (71 * U, 116 * U):
        box("strap", (-6.4, y, -2.7), (6.4, y + 2.6, -1.2), "leather", open_faces=("+z",))
        box("post", (-1.3, y + .4, -5.0), (1.3, y + 2.2, -2.6), "gold")
    box("handle", (-1.1, 17.2, -6.6), (1.1, 32.6, -4.8), "handle", bevel=0.4, bevel_if=lambda m, e: abs(m.x) > 1 and m.z < -6.5)
    # ---- the wall: few, large, plain stones; the middle course is the dark one, as shipped
    rows = [(3, 12.2, (-3.6,)), (12.2, 21.4, (4.6,)), (21.4, 28.4, ()), (28.4, 36.6, (-5.0,)), (36.6, 44, (3.4,))]
    for y0, y1, cuts in rows:
        xs = [-12.3, *cuts, 12.3]
        for a, b in zip(xs, xs[1:]):
            prism("stone_%g_%g" % (a, y0), rect(a + .28, y0 + .28, b - .28, y1 - .28), 0.2, 1.2 + 0.35 * h(a, y0), "stone", bevel=0.42, back=False)
    # ---- the gold frame: a moulded section swept round the outline
    prof = [(-2.0, -1.7), (0.0, -1.7), (0.35, 1.5), (-0.35, 2.7), (-1.3, 2.7), (-1.8, 1.8), (-2.3, 1.6), (-2.3, 0.2)]
    V = [(p[0] + o * (1 if p[0] > 0 else -1), p[1] + o * (1 if p[1] > 20 else -1), z) for p in outline for o, z in prof]
    m = len(prof)
    obj("rim", V, [(i * m + j, ((i + 1) % 4) * m + j, ((i + 1) % 4) * m + j + 1, i * m + j + 1) for i in range(4) for j in range(m - 1)], "gold")
    # the broad flat bottom bar and the top bar of the shipped shield, square corners
    box("bar_low", (-16.1, 0, -2.0), (16.1, 3.0, 3.4), "gold", bevel=0.35)
    box("bar_top", (-15.0, 43.6, -1.5), (15.0, 46.6, 3.0), "gold", bevel=0.0)
    prism("bar_point", [(0, -0.8), (2.0, 1.5), (0, 4.6), (-2.0, 1.5)], 3.0, 4.2, "gold", bevel=0.45, back=False)
    # ---- a slim stone gate tower inside each side bar, slit windows and battlements
    for s in (-1, 1):
        def tb(name, xa, xb, ya, yb, za, zb, mat, bv=0.0, of=("-z",)):
            box(name, (min(s * xa, s * xb), ya, za), (max(s * xa, s * xb), yb, zb), mat, bevel=bv, open_faces=of)
        tb("tower", 11.8, 14.3, 4.0, 43.6, 0.6, 3.4, "stone", 0.35)
        for y, H in ((-0.3, 4.2), (42.9, 4.2)):                                            # square gold corners
            tb("corner", 11.9, 16.4, y, y + H, -2.2, 4.0, "gold", 0.35, ())
        for y in (16.6, 29.6): tb("tower_band", 11.6, 15.9, y, y + 1.4, 0.0, 3.8, "gold")
        for y0, y1 in ((7, 13.6), (20.0, 27.6), (33.0, 40)):
            tb("slit", 12.7, 13.5, y0, y1, 3.2, 3.55, "glow")
        for a, b in ((11.9, 13.7), (14.5, 16.3)):
            tb("merlon", a, b, 47.0, 48.8, -1.4, 3.4, "stone", 0.0, ("-y",))
    for x in (-9.6, -5.6, 3.4, 7.4):
        box("battlement", (x, 46.6, -1.2), (x + 2.2, 48.4, 2.6), "stone", open_faces=("-y",))
    prism("crown", [(-2.2, 41.0), (2.2, 41.0), (2.7, 46.2), (0, 50.0), (-2.7, 46.2)], -1.5, 3.8, "gold", bevel=0.5)
    prism("crown_in", [(-1.2, 42.4), (1.2, 42.4), (1.5, 45.6), (0, 48.0), (-1.5, 45.6)], 3.7, 4.1, "iron", back=False)
    prism("crown_gem", [(0, 42.9), (0.9, 45.0), (0, 46.9), (-0.9, 45.0)], 4.0, 4.7, "gem", bevel=0.4, back=False)
    # ---- the light of the shipped shield, step for step: same places, same width, unbroken raised channels
    P = lambda *q: [(x * U, y * U) for x, y in q]
    for i, q in enumerate((P((-23, 108), (-17, 108), (-17, 128), (3, 128), (3, 154), (-3, 154), (-3, 134), (-23, 134)),
                           P((-3, 48), (3, 48), (3, 68), (23, 68), (23, 94), (17, 94), (17, 74), (-3, 74)),
                           P((22, 118), (43, 118), (43, 124), (28, 124), (28, 144), (22, 144)),
                           P((-43, 98), (-20, 98), (-20, 104), (-43, 104)))):
        cy = sum(y for _, y in q) / len(q)
        prism("bed%d" % i, [(x + .5 * (1 if (q[j - 1][1] - q[j][1]) + (q[j][1] - q[(j + 1) % len(q)][1]) < 0 else -1), y + .5 * (1 if (q[(j + 1) % len(q)][0] - q[j][0]) + (q[j][0] - q[j - 1][0]) < 0 else -1)) for j, (x, y) in enumerate(q)], 0.6, 1.75, "bed", back=False)
        prism("seam%d" % i, q, 1.2, 2.5, "seam", back=False)
    for x, y, w, d, z in ((-40, 169, 20, 11, 3.5), (-25, 178, 20, 10, 3.9), (35, 174, 19, 11, 3.6)):     # the three moss clumps, where they were: over the top bar and down onto the stones
        box("moss", (x * U, y * U, 1.0), ((x + w) * U, (y + d) * U, z), "moss", open_faces=("-z",))
        for a, b, c in ((.0, .3, 1.6), (.42, .62, 2.6), (.78, 1, 1.1)):
            box("moss", ((x + w * a) * U, y * U - c, 1.0), ((x + w * b) * U, y * U, z - .5), "moss", open_faces=("-z", "+y"))
        box("moss", (x * U, y * U, -2.95), ((x + w) * U, (y + d) * U, -1.2), "moss", open_faces=("+z",))      # and through to the back
    # ---- the boss: square stone, a gold ring, four claws, the diamond
    C = (0, CY, 0)
    prism("boss_stone", rect(-21 * U, 80 * U, 21 * U, 122 * U), 0.6, 3.1, "boss", bevel=0.5, back=False)
    r = [[(math.cos(math.pi * (j + .5) / 4) * rad, CY + math.sin(math.pi * (j + .5) / 4) * rad, z) for j in range(8)] for rad, z in ((5.1, 2.8), (5.1, 3.7), (4.7, 4.2), (4.0, 4.2), (3.7, 3.2))]
    loft("boss_ring", r, "gold", cap0=False, cap1=False)
    prism("socket", [(math.cos(math.pi * (j + .5) / 4) * 3.8, CY + math.sin(math.pi * (j + .5) / 4) * 3.8) for j in range(8)], 1.0, 3.3, "socket", back=False)
    for j in range(4):
        t = math.pi * j / 2 + math.pi / 4
        c, s = math.cos(t), math.sin(t)
        Q = [(5.0, -.8), (5.0, .8), (3.1, 0.35), (3.1, -0.35)]
        zs = [(3.6, 4.8), (3.6, 4.8), (4.8, 5.5), (4.8, 5.5)]
        V = [(c * a - s * b, CY + s * a + c * b, z[0]) for (a, b), z in zip(Q, zs)] + [(c * a - s * b, CY + s * a + c * b, z[1]) for (a, b), z in zip(Q, zs)]
        obj("claw", V, [(4, 5, 6, 7), (0, 1, 5, 4), (1, 2, 6, 5), (2, 3, 7, 6), (3, 0, 4, 7)], "gold")
    r = [[(x * g, CY + y * g, z) for x, y in ((1, 0), (0, 1), (-1, 0), (0, -1))] for g, z in ((4.7, 3.4), (4.7, 4.6), (2.5, 6.4))]     # the shipped diamond
    loft("heart", r, "crystal", cap0=False)
    for ob, _ in K.OBJ:
        K.warp(ob, bend)

    def paint(mat, p, n, e, i, occ, name):
        q = [math.floor(c * D) for c in p]
        if mat == "gold": return gold(p, n, e, i, occ, name), None
        if mat in ("stone", "boss"):
            t = h(len(name), sum(map(ord, name)), 3)
            v = 0.64 + 0.10 * t - (0.18 if name.startswith("stone") and 21 < p.y < 28.5 else 0) + 0.10 * n.y - 0.5 * occ
            if name.startswith("stoneback"): v -= 0.07 + (0.12 if e < 1.0 else 0)
            elif e < 1.0: v += 0.16 * max(K.TO[1], -K.TO[0]) if max(K.TO[1], -K.TO[0]) > .5 else -0.12
            v += (h(q[0] // 3, q[1] // 2, 5) - .5) * (0.22 if mat == "boss" else 0.08)             # calm faces; the boss keeps its shipped speckle
            if name.startswith("stone") and n.z > .8 and e > 1.2:                                     # one hairline crack a stone
                x0 = -9 + 18 * h(name.count("-"), t, 7)
                if abs(p.x - x0 - 1.2 * math.sin(p.y * 1.7) - (p.y % 5) * .3) < .26 and h(q[1] // 9, t) > .5: v -= 0.16
            return pick(STONE, v), None
        if mat == "bed": return pick(STONE, 0.05), None                                               # a dark groove, so the light has a clean edge
        if mat == "moss":                                                                          # keeps its green next to the light: none is thrown on it
            c = pick(MOSS, 0.62 + 0.3 * n.y + 0.8 * (h(q[0], q[1], 4) - .5) + (.2 if e < 1 and K.TO[1] > .5 else 0))
            return tuple(min(255, x * 1.3 / .52) for x in c), (0, 0, 0)
        if mat == "mortar": return (12, 32, 56), (6, 30, 56)                                         # deep and dim: the joints never compete with the steps
        if mat == "glow": return (40, 112, 150), (22, 74, 104)
        if mat == "seam":
            c = (236, 254, 255) if n.z > .8 and e >= 1.0 else (176, 242, 255) if n.z > .8 else (44, 170, 214)
            return c, c
        if mat == "gem":
            c = pick(CYAN, 0.30 + 0.3 * n.y - 0.2 * n.x + 0.2 * n.z)
            return c, tuple(x * .5 for x in c)
        if mat == "crystal":                                                                       # white heart, as shipped; the facets read by direction
            f = 0.98 if n.z > .9 else 0.80 + 0.22 * n.y - 0.22 * n.x
            c = pick(CYAN, f)
            return c, c
        if mat == "leather": return pick(LEATHER, shaded(LEATHER, 0.55, p, n, e, i, occ, 0.14, 0.2)), None
        if mat == "handle": return pick(GRIP, (0.75 if q[1] % 4 < 2 else 0.4) + 0.2 * (h(*q) - .5)), None
        return pick(IRON, shaded(IRON, 0.45, p, n, e, i, occ, 0.16, 0.25)), None

    # ---- the aura: a soft halo behind the outline (still), a wheel of runes just behind the plate (turning, raised only)
    ramp = lambda k: tuple(np.array((22, 104, 170)) * (1 - k) + np.array((110, 220, 250)) * k)
    ax0, ay0, ax1, ay1 = -23, -8, 23, 58
    aura = K.halo(K.silhouette(), ax0, ay0, ax1, ay1, 5.0, ramp, d=1.5, flame=0.10, peak=85)
    cards = [(3, [[(ax0, ay0, -1), (ax1, ay0, -1), (ax1, ay1, -1), (ax0, ay1, -1)]], aura)]        # inside the plate, so it never washes over face or back
    GL = ["010 111 010 010 111", "110 010 011 110 010", "101 111 010 111 101", "111 001 111 100 111", "010 101 111 101 010", "011 010 110 010 011", "100 111 101 011 001", "111 101 010 010 111"]
    N, R0, R1, RC = 128, 18.6, 23.2, 24.2
    wheel = np.zeros((N, N, 4), np.float32)                                                 # the ward: runes between two rings, read past the sides of the shield
    for b in range(N):
        for a in range(N):
            x, y = (a - N / 2 + .5) / N * 2 * RC, (N / 2 - .5 - b) / N * 2 * RC
            r0, t = math.hypot(x, y), math.degrees(math.atan2(y, x)) % 360
            j, u = int(t // 15), (t % 15 - 7.5) / 180 * math.pi * (R0 + R1) / 2                  # 24 cells, a rune in each
            on = abs(r0 - R0) < 0.3 or abs(r0 - R1) < 0.3 or (abs(r0 - R1 - .6) < .32 and t % 45 < 9)
            c, d = int((u + 1.65) // 1.1), int((r0 - R0 - .6) // 0.7)
            if 0 <= c < 3 and 0 <= d < 5 and GL[j * 5 % 8].split()[4 - d][c] == "1": on = True
            if on: wheel[b, a] = [84, 208, 246, 120]
    cards.append((4, [[(-RC, CY - RC, -.9), (RC, CY - RC, -.9), (RC, CY + RC, -.9), (-RC, CY + RC, -.9)]], wheel))
    quads, skin, glow = K.bake(paint, {"seam": (0.10, 0.30, 0.36), "crystal": (0.05, 0.20, 0.25)}, cards)
    return K.write(OUT, "bastion_aegis", quads, skin, glow, "0.15000 0.13000 90.000 0.019700 -0.800",
                   ["grip 0.500", "orient manual", "glow FFFFFF 0.09 0.62 1.0", "orbit 3 0 %.3f 0 0 0 1 0 0 1" % CY, "orbit 4 0 %.3f 0 0 0 1 0.6 0 1" % CY])


# ================================================================ Sanguine Regalia
STEEL = [(52, 56, 72), (78, 84, 104), (108, 116, 138), (138, 146, 166), (170, 178, 196), (206, 212, 224), (234, 238, 245), (250, 252, 255)]
BLOOD = [(38, 6, 18), (70, 8, 24), (108, 12, 30), (148, 18, 36), (188, 30, 44), (222, 60, 62)]
RUBY = [(82, 2, 20), (130, 4, 28), (186, 10, 36), (230, 28, 44), (255, 86, 74), (255, 190, 160)]


def regalia():
    K.reset()
    K.D = 3.0                                                                              # a finer pixel than the shield: the vein needs 4 across
    # ---- blade: straight, single-edged (edge toward -x, the mod's forward), spine flat, a real fuller cut into both faces
    #      y, edge x, spine x, half thickness, fuller depth share
    st = [(32.7, -3.2, 2.4, 1.1, 0), (37, -3.2, 2.4, 1.1, 0), (39, -3.15, 2.4, 1.05, 1), (54, -3.05, 2.35, 1.0, 1), (70, -2.95, 2.3, 0.94, 1), (87.5, -2.75, 2.2, 0.85, 1),
          (92, -2.6, 2.2, 0.78, 1), (96.5, -1.9, 2.15, 0.64, .8), (101, -0.5, 2.0, 0.44, .5), (105.5, 1.3, 1.5, 0.08, 0)]
    def section(y, xe, xs, t, f):
        w = xs - xe
        k = w / 7.0
        X = [xs, xs - .7 * k, xs - 1.75 * k, xs - 1.95 * k, xs - 3.6 * k, xs - 3.8 * k, xs - 4.5 * k, xe]
        Z = [t * .55, t, t, t - .55 * f * t, t - .55 * f * t, t, t * .96, 0.03]
        return X, Z
    strips = ["spine", "spine", "fuller_wall", "fuller", "fuller_wall", "flat", "honed"]
    for si, m in enumerate(strips):                                                        # one strip a zone, so each zone keeps its own material
        for s in (1, -1):
            V, F = [], []
            for a in st:
                X, Z = section(*a)
                V += [(X[si], a[0], s * Z[si]), (X[si + 1], a[0], s * Z[si + 1])]
            for i in range(len(st) - 1):
                f = (2 * i, 2 * i + 2, 2 * i + 3, 2 * i + 1)
                F.append(f if s > 0 else f[::-1])
            obj("blade_%d" % si, V, F, m)
    V, F = [], []
    for a in st:
        X, Z = section(*a)
        V += [(X[0], a[0], -Z[0]), (X[0], a[0], Z[0])]
    obj("blade_back", V, [(2 * i, 2 * i + 2, 2 * i + 3, 2 * i + 1) for i in range(len(st) - 1)], "spine")
    # ---- collar: a low gold crown the blade stands in
    for s in (1, -1):
        P = [(-3.5, 32.6), (2.7, 32.6), (2.7, 35.4), (1.6, 37.0), (0.8, 35.0), (-0.4, 39.0), (-1.6, 35.0), (-2.4, 37.0), (-3.5, 35.4)]
        ob = prism("collar", P, 0.95, 1.6, "gold", bevel=0.25, back=False)
        if s < 0: K.turn(ob, 180, "y", (-0.4, 0, 0))
    box("collar_side", (-3.55, 32.6, -1.0), (-3.15, 35.6, 1.0), "gold")
    box("collar_side", (2.35, 32.6, -1.0), (2.75, 35.6, 1.0), "gold")
    # ---- guard: the shipped round disc on a crimson hub, one upswept arm a side
    def horn(name, pts, mat):
        """A tapering lozenge horn along pts [(x, y, half width, half depth)]."""
        R = []
        for i, (x, y, w, t) in enumerate(pts):
            a, b = pts[max(0, i - 1)], pts[min(len(pts) - 1, i + 1)]
            T = Vector((b[0] - a[0], b[1] - a[1], 0)).normalized()
            N = Vector((-T.y, T.x, 0))
            c = Vector((x, y, 0))
            R.append([c + N * w, c + Vector((0, 0, -t)), c - N * w, c + Vector((0, 0, t))])
        n0 = len(R)
        V = [p for r in R for p in r]
        F = [(i * 4 + j, i * 4 + (j + 1) % 4, i * 4 + 4 + (j + 1) % 4, i * 4 + 4 + j) for i in range(n0 - 1) for j in range(4)]
        ob = obj(name, V, F, mat)
        bm = bmesh.new(); bm.from_mesh(ob.data)
        bmesh.ops.holes_fill(bm, edges=bm.edges[:]); bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:])
        bm.to_mesh(ob.data); bm.free()
    for s in (-1, 1):
        g = lambda pts: [(s * x * 0.93 - 0.4, y, w, t) for x, y, w, t in pts]
        horn("arm", g([(4.0, 27.2, 0.9, 1.35), (7.2, 28.0, 0.9, 1.1), (9.8, 29.8, 0.72, 0.85), (11.4, 33.2, 0.05, 0.05)]), "gold")
    lathe("hub", [(2.0, 25.3), (2.9, 26.2), (2.9, 33.0), (2.3, 33.8)], "crim", 8, 1.0, 0.72, (-0.4, 0, 0))
    lathe("disc", [(4.5, 26.2), (5.3, 26.7), (5.3, 27.7), (4.5, 28.2)], "gold", 12, 1.0, 0.78, (-0.4, 0, 0))
    P = [(-3.1, 29.2), (-1.8, 27.9), (1.0, 27.9), (2.3, 29.2), (2.3, 32.4), (1.0, 33.7), (-1.8, 33.7), (-3.1, 32.4)]
    prism("block", P, -2.4, 2.4, "gold", bevel=0.45, front_only=False)
    for s in (1, -1):
        r = [[(-0.4 + x * w, 30.8 + y * w * 1.12, z) for x, y in ((.45, -1), (1, -.4), (1, .4), (.45, 1), (-.45, 1), (-1, .4), (-1, -.4), (-.45, -1))] for w, z in ((1.95, 2.3), (1.95, 2.8), (1.15, 3.8))]
        ob = loft("ruby", r, "ruby", cap0=False)
        if s < 0: K.turn(ob, 180, "y", (-0.4, 0, 0))
    # ---- grip: slim, waisted, brown leather, the four gold rings of the shipped sword
    lathe("grip", [(1.5, 8.2), (1.42, 12), (1.28, 17), (1.36, 22), (1.6, 26.6)], "wrap", 8, 1.0, 0.86, (-0.4, 0, 0))
    for y, r in ((8.4, 1.95), (14.2, 1.65), (20.0, 1.65), (24.7, 1.9)):
        lathe("grip_ring", [(r - .25, y - .55), (r, y - .3), (r, y + .3), (r - .25, y + .55)], "gold", 8, 1.0, 0.88, (-0.4, 0, 0))
    # ---- pommel: a small crown, points down, closed round a ruby
    lathe("pommel_cup", [(1.3, 8.0), (2.1, 6.8), (2.35, 5.4), (2.0, 4.8)], "gold", 8, 1, 1, (-0.4, 0, 0))
    lathe("pommel_gem", [(0.1, 0.6), (1.35, 2.3), (1.7, 3.9), (1.5, 5.0)], "ruby", 6, 1, 1, (-0.4, 0, 0))
    for j in range(6):
        t = math.pi * 2 * j / 6
        V = [(-.85, 5.6, 2.0), (.85, 5.6, 2.0), (.85, 5.6, 2.55), (-.85, 5.6, 2.55), (0, 2.0, 2.75)]
        ob = obj("crown_point", V, [(0, 1, 4), (1, 2, 4), (2, 3, 4), (3, 0, 4), (3, 2, 1, 0)], "gold")
        bm = bmesh.new(); bm.from_mesh(ob.data); bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:]); bm.to_mesh(ob.data); bm.free()
        K.turn(ob, math.degrees(t), "y")
        K.warp(ob, lambda c: (c.x - 0.4, c.y, c.z))
    # ---- turning pieces: five blood shards round the blade
    for j in range(5):
        y, r, L = 48 + j * 10, 5.4 - j * .4, 1.5 - .1 * j
        V = [(-.42, y, r), (.42, y, r), (0, y, r + .5), (0, y + L * 1.3, r + .2), (0, y - L * .8, r + .2)]
        ob = obj("shard", V, [(1, 0, 3), (2, 1, 3), (0, 2, 3), (0, 1, 4), (1, 2, 4), (2, 0, 4)], "shard", layer=4)
        bm = bmesh.new(); bm.from_mesh(ob.data); bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:]); bm.to_mesh(ob.data); bm.free()
        K.warp(K.turn(ob, 137.5 * j, "y"), lambda c: (c.x - 0.4, c.y, c.z))

    def across(y):
        """Edge and spine x at this height."""
        for a, b in zip(st, st[1:]):
            if a[0] <= y <= b[0]:
                t = (y - a[0]) / (b[0] - a[0])
                return a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t
        return st[-1][1:3]
    # five capillaries (height, length, steepness, branch); each leaves the vein and climbs toward the edge in one connected line, some with a side branch
    CAP = []
    for y, L, up, fork in ((43.0, 1.0, 1.25, 1), (55.5, .62, 1.9, 0), (62.0, .95, 1.6, 1), (75.0, .7, 1.2, 0), (82.5, 1.0, 1.7, 1)):
        xe, xs = across(y)
        x = xs - 3.5 * (xs - xe) / 7
        a, b, c, d = (x, y), (x - .8 * L, y + 1.3 * up * L), (x - 1.05 * L, y + 2.9 * up * L), (x - 2.1 * L, y + 4.3 * up * L)
        CAP += [(a, b), (b, c), (c, d)] + ([(b, (x - 1.75 * L, y + 1.9 * up * L))] if fork else [])

    def capillary(p):
        for (ax, ay), (bx, by) in CAP:
            t = max(0, min(1, ((p.x - ax) * (bx - ax) + (p.y - ay) * (by - ay)) / ((bx - ax) ** 2 + (by - ay) ** 2)))
            if math.hypot(p.x - ax - t * (bx - ax), p.y - ay - t * (by - ay)) < 0.215: return True
        return False

    def steel(base, p, occ):
        """Silver with a long gradient (dark at the guard, light at the tip), a few diagonal glints and a faint trace of the shipped tiles."""
        v = base - 0.10 + 0.20 * (p.y - 36) / 69 - 0.3 * occ
        if any(0 < p.y - y + 0.9 * p.x < w for y, w in ((47, 1.0), (49, .4), (66, 1.4), (83.5, .9), (85.4, .4))): return v + 0.17
        row = int(p.y // 3.4)
        if p.y % 3.4 < 0.34 or abs(p.x - (0.9 if row % 2 else 1.7)) < .17 or abs(p.x + (0.9 if row % 2 else 1.5)) < .17: v -= 0.085
        return v

    HOT = (255, 226, 232)

    def paint(mat, p, n, e, i, occ, name):
        q = [math.floor(c * K.D) for c in p]
        xe, xs = across(p.y)
        if mat == "gold":
            if name == "block":                                                                     # a dark step between ruby and gold, and under the crown points
                f = max(abs(p.x + .4) / 1.95, abs(p.y - 30.8) / 2.2, (abs(p.x + .4) / 1.95 + abs(p.y - 30.8) / 2.2) / 1.45)
                if abs(n.z) > .6 and f < 1.22: return GOLD[0], False
                return pick(GOLD, 0.34 + 0.2 * n.y - .4 * occ + (.2 if e < 1 and K.TO[1] > .5 else 0)), False
            if name == "arm": return pick(GOLD, 0.50 + 0.34 * n.y + 0.06 * abs(n.z)), False
            if name == "collar" and abs(n.z) > .6 and (e < 1.0 and K.TO[1] < .3 or p.y < 34.2): return GOLD[1 if p.y > 34.2 else 0], False
            if name == "disc" and n.y > .6: return GOLD[1], False
            return gold(p, n, e, i, occ * .6), False                                               # no red light thrown on the gold: the crown stays clean
        if mat == "crim": return pick(BLOOD, shaded(BLOOD, 0.45, p, n, e, i, occ * .6, 0.05)), None
        if mat in ("fuller", "fuller_wall"):
            if p.y < 38.2: return BLOOD[0], None
            k, w = (xs - xe) / 7, 1
            u = abs(p.x - (xs - 2.78 * k) - 0.10 * math.sin(p.y * .5) * math.sin(p.y * .19)) / max(.12, .9 * k)      # 0 on the vein's middle line, 1 at its bank
            fade = max(0.0, min(1.0, (p.y - 38) / 3))
            core = 0.42 * fade * (1 - max(0, p.y - 95) / 13)                                         # the hot core thins out to the very point
            c = HOT if u < core else (255, 128, 140) if u < core + .28 else (232, 34, 54) if u < core + .62 else (170, 10, 36)
            return c, c
        if mat in ("flat", "honed"):
            if capillary(p):
                f = max(0.45, min(1, 1.15 - (xs - 3.5 * (xs - xe) / 7 - p.x) / 3))                       # bright where it leaves the vein, dark at its end
                return (225 * f, 26 * f, 52 * f), (170 * f * f, 14 * f, 34 * f)
            d = (p.x - xe) * (1.0 if p.y < 92 else 1.35)
            if mat == "honed":
                wave = 1.12 + 0.30 * math.sin(p.y * .61) + 0.20 * math.sin(p.y * 1.37 + 1) + 0.16 * math.sin(p.y * .23 + 2)     # an uneven, unbroken temper wave
                if d < 0.36: return STEEL[7], False                                         # the bright cutting edge, one pixel
                if d < wave: return pick(STEEL, 0.66 + 0.12 * (p.y - 36) / 69), None
                if d < wave + 0.34: return STEEL[6], None                                             # its misty line
            return pick(STEEL, steel(0.50, p, occ)), None
        if mat == "spine": return pick(STEEL, steel(0.42 if p.x < xs - .1 * (xs - xe) else 0.30, p, occ)), None
        if mat == "wrap":
            a = math.atan2(p.x + .4, p.z) / (2 * math.pi)
            t = (p.y / 3.2 + a) % 1                                                                 # the seam of the wound leather
            if t < 0.14: return pick(LEATHER, 0.1), None
            return pick(LEATHER, (0.82 if t < .3 else 0.58) - occ * .4 + 0.2 * (h(*q) - .5)), None
        f = 0.36 + 0.26 * n.y - 0.22 * n.x + 0.14 * abs(n.z)
        if e < 0.9: f = 0.70
        if mat == "ruby":
            f = 0.50 + 0.26 * n.y - 0.22 * n.x + 0.14 * abs(n.z)                                    # flat facets, one tone each
            c = pick(RUBY, f)
            if name == "ruby" and abs(n.z) > .9 and p.y > 29:                                         # the shipped pale pink-white, now the hot heart of the stone
                r0 = math.hypot(p.x + .4, (p.y - 31.0) * .9)
                c = HOT if r0 < .72 else (255, 150, 164) if r0 < 1.05 else RUBY[4]
            elif name == "ruby" and n.y > .5: c = (255, 176, 184)
            elif name == "pommel_gem" and p.y < 4.2: c = HOT if e > 1.0 else (255, 150, 164) if e > .5 else RUBY[3]
            return c, c
        c = pick(RUBY, f + .1)
        return c, c

    ramp = lambda k: tuple(np.array((150, 0, 16)) * (1 - k) + np.array((255, 34, 40)) * k)
    sz, sx = K.silhouette(), K.silhouette("x")
    x0, x1, y0, y1 = -13, 12, 30, 113
    # thin at the outline, a few wisps that lean and taper toward the tip, half strength at the guard
    front = K.wisps(lambda x, y: y > 36 and sz(x, y), x0, y0, x1, y1, ramp, (40, 48), d=2.0, peak=135)
    side = K.wisps(lambda a, y: y > 36 and sx(-a, y), -7, y0, 7, y1, ramp, (40, 48), d=2.0, peak=110, seed=5)
    cards = [(3, [[(x0, y0, 0), (x1, y0, 0), (x1, y1, 0), (x0, y1, 0)]], front), (3, [[(-0.3, y0, 7), (-0.3, y0, -7), (-0.3, y1, -7), (-0.3, y1, 7)]], side)]
    quads, skin, glow = K.bake(paint, {"fuller": (0.22, 0.02, 0.03), "ruby": (0.4, 0.04, 0.06)}, cards)
    s = 1.5 / 104.9                                                                         # the shipped length
    return K.write(OUT, "sanguine_regalia", quads, skin, glow, "0.15000 0.13000 45.000 %.6f 0.600" % s,
                   ["grip 0.120", "gripxyz -0.4 13.2 0", "orient manual", "glow FFFFFF 0.12 0.6 1.0", "orbit 3 0 0 0 0 1 0 0 0 1", "orbit 4 -0.4 46 0 0 1 0 -2.0 0 1"])


def save_blend(item):
    """The editable source: the parts as separate Blender objects (z up), named, with plain colours."""
    from mathutils import Matrix
    tone = {"gold": (.75, .5, .15), "stone": (.4, .43, .47), "mortar": (.1, .7, .9), "glow": (.4, .95, 1), "crystal": (.2, .8, 1), "honed": (.9, .92, .95), "flat": (.6, .64, .7), "spine": (.4, .43, .5), "wrap": (.4, .22, .14), "crim": (.5, .04, .1), "fuller": (1, .1, .12), "ruby": (.8, .05, .12)}
    for ob, layer in K.OBJ:
        m = bpy.data.materials.get(ob["mat"]) or bpy.data.materials.new(ob["mat"])
        m.diffuse_color = (*tone.get(ob["mat"], (.12, .1, .14)), 1)
        ob.data.materials.append(m)
        ob.data.transform(Matrix.Rotation(math.pi / 2, 4, "X") @ Matrix.Scale(0.02, 4))
    bpy.context.preferences.filepaths.save_version = 0
    bpy.ops.wm.save_as_mainfile(filepath=os.path.abspath(os.path.join(OUT, item + ".blend")), compress=True)


if __name__ == "__main__":
    for name, fn, cap in (("bastion_aegis", aegis, 1200), ("sanguine_regalia", regalia, 700)):
        if len(sys.argv) > 1 and name not in sys.argv[1:]: continue
        n = fn()
        assert sum(n.values()) <= cap * 2, n                                                    # the budget of DESIGN.md: body, and body + glow + aura
        assert n[0] <= cap, n
        save_blend(name)
