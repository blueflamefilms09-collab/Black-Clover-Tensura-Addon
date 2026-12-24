"""Builds the two remade weapons:  <python with bpy 5.3> build.py [bastion_aegis|sanguine_regalia]   -> ../model/"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import kit as K
from kit import *
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "model")
GOLD = [(58, 32, 20), (98, 58, 24), (146, 92, 30), (192, 134, 42), (226, 176, 66), (248, 214, 112), (255, 244, 188)]
STONE = [(30, 34, 46), (48, 54, 68), (68, 76, 90), (92, 100, 112), (118, 126, 136), (148, 156, 162), (186, 194, 196)]
IRON = [(16, 18, 26), (26, 30, 40), (38, 44, 56), (54, 62, 76), (78, 88, 102)]
WOOD = [(26, 18, 18), (42, 28, 24), (58, 40, 30), (76, 54, 38), (96, 70, 48)]
MOSS = [(40, 66, 40), (62, 96, 48), (92, 130, 58)]
CYAN = [(8, 62, 104), (14, 112, 168), (28, 172, 222), (92, 222, 250), (206, 250, 255)]


def shaded(ramp, base, p, n, e, i, occ, noise=0.16, hi=0.2):
    """The common pixel shading: base value, light from above, a one-pixel lit rim on convex edges, dark creases, grain."""
    v = base + 0.10 * n.y - 0.75 * occ
    if e < 1.0: v += hi
    if i < 1.0: v -= 0.12
    q = [math.floor(c * D) for c in p]
    return v + (h(*q) - 0.5) * noise + (h(q[0] // 3, q[1] // 2, q[2] // 3, 5) - 0.5) * noise


# ================================================================ Bastion Aegis
def aegis():
    K.reset()
    BX = 0.014
    bend = lambda c: (c.x, c.y, c.z - BX * c.x * c.x)
    half = [(0, 0), (3.2, 2.2), (8.2, 8.4), (11.6, 15.5), (12.6, 22), (12.6, 41)]
    outline = half + [(-x, y) for x, y in reversed(half[1:])]                              # counter-clockwise
    B = []
    # ---- back: planks, and the wall core whose light shows between the stones
    core = inset(outline, 1.0)
    for a in range(-12, 12, 4):
        s = clip(clip(core, (a, 100), (a, -100)), (a + 4, -100), (a + 4, 100))
        if len(s) > 2:
            B.append(prism("plank%d" % a, [(x, y) for x, y in s], -1.3, -0.2, "wood", back=True))
            B.append(prism("mortar%d" % a, s, -0.2, 0.35, "mortar", back=False))
    for y in (12.5, 34):
        for a in (-9, -3, 3):
            B.append(box("brace", (a, y, -2.0), (a + 6, y + 2.2, -1.2), "iron", open_faces=("+z",)))
    # ---- the wall: cut stones, each its own chamfered block, uneven heights and depths
    field = inset(outline, 2.1)
    rows = [(2, 8.2, (0,)), (8.2, 13.6, (-4.4, 3.2)), (13.6, 19.4, (-6.6, 0.8, 6.0)), (19.4, 25, (-3.4, 4.6)), (25, 30.8, (-6.4, 1.2, 6.8)), (30.8, 36, (-4.2, 3.4)), (36, 41, (-7.0, -0.6, 5.6))]
    for y0, y1, cuts in rows:
        xs = [-20, *cuts, 20]
        for a, b in zip(xs, xs[1:]):
            s = clip(clip(clip(clip(field, (a, 100), (a, -100)), (b, -100), (b, 100)), (-100, y0), (100, y0)), (100, y1), (-100, y1))
            if len(s) < 3: continue
            s = inset(s, 0.34)
            if len(s) < 3 or max(p[0] for p in s) - min(p[0] for p in s) < 1.2: continue
            z = 1.15 + 0.7 * h(a, y0)
            B.append(prism("stone_%g_%g" % (a, y0), s, 0.2, z, "stone", bevel=0.42, back=False))
    # ---- the gold rim: a moulded section swept round the outline
    prof = [(0.0, -1.7), (0.35, 1.5), (-0.35, 2.5), (-1.25, 2.5), (-1.7, 1.8), (-2.3, 1.6), (-2.3, 0.2)]
    n = len(outline)
    rings = []
    for i, p in enumerate(outline):
        a, b = outline[i - 1], outline[(i + 1) % n]
        d1 = Vector((p[0] - a[0], p[1] - a[1])).normalized()
        d2 = Vector((b[0] - p[0], b[1] - p[1])).normalized()
        m = Vector((d1.y + d2.y, -(d1.x + d2.x))).normalized()
        k = 1 / max(0.6, m.dot(Vector((d1.y, -d1.x))))
        rings.append([(p[0] + m.x * o * k, p[1] + m.y * o * k, z) for o, z in prof])
    V = [q for r in rings for q in r]
    m = len(prof)
    F = [(i * m + j, ((i + 1) % n) * m + j, ((i + 1) % n) * m + j + 1, i * m + j + 1) for i in range(n) for j in range(m - 1)]
    B.append(obj("rim", V, F, "gold"))
    for i in range(1, n):                                                                 # studs along the rim, brackets on its corners
        a, b = Vector(outline[i]), Vector(outline[(i + 1) % n])
        if abs(a.y - 41) < 0.1 and abs(b.y - 41) < 0.1: continue
        L = (b - a).length
        for k in range(1, max(2, int(L // 4.2)) + (L > 12)):
            q = a.lerp(b, k / (max(2, int(L // 4.2)) + (L > 12)))
            c = q * (1 - 0.85 / max(1, q.length)) if q.y < 20 else Vector((q.x - math.copysign(0.8, q.x), q.y))
            B.append(turn(box("stud", (c.x - .45, c.y - .45, 2.4), (c.x + .45, c.y + .45, 2.95), "stud", open_faces=("-z",)), 45, "z", (c.x, c.y, 0)))
    # ---- two gate towers up the sides, with slit windows and battlements
    for s in (-1, 1):
        X = lambda a, b: (min(s * a, s * b), max(s * a, s * b))
        def tb(name, xa, xb, ya, yb, za, zb, mat, bv=0.0, of=("-z",)):
            a, b = X(xa, xb)
            B.append(box(name, (a, ya, za), (b, yb, zb), mat, bevel=bv, open_faces=of))
        tb("tower", 10.0, 14.2, 21, 43.5, -0.6, 3.6, "stone", 0.4, ())
        tb("tower_base", 9.6, 14.7, 19.2, 21.6, -0.9, 4.2, "gold", 0.4, ())
        B.append(prism("tower_foot", [(X(10.2, 14.1)[0], 19.3), (s * 12.3, 15.2), (X(10.2, 14.1)[1], 19.3)], 1.0, 3.7, "gold", bevel=0.35))
        tb("tower_band", 9.8, 14.4, 31.0, 32.2, -0.8, 3.95, "gold", 0.0, ())
        tb("tower_cap", 9.4, 14.9, 42.6, 44.4, -1.1, 4.4, "gold", 0.4, ())
        for a, b in ((9.4, 10.9), (11.4, 12.9), (13.4, 14.9)):
            tb("merlon", a, b, 44.4, 46.6, 2.4, 4.4, "stone", 0.0, ("-y",))
        for a, b in ((9.4, 11.4), (12.9, 14.9)):
            tb("merlon", a, b, 44.4, 46.5, -1.1, 0.9, "stone", 0.0, ("-y",))
        for y0, y1 in ((24, 29.4), (34.2, 40)):
            tb("slit_frame", 11.0, 13.2, y0 - .6, y1 + .6, 3.5, 3.95, "iron")
            tb("slit", 11.6, 12.6, y0, y1, 3.6, 4.1, "glow")
    # ---- the gate arch between them: lintel, keystone crown
    for a, b in ((-9.6, -4), (-4, 4), (4, 9.6)):
        B.append(box("lintel", (a, 39.4, -0.8), (b, 42.0, 3.2), "gold", bevel=0.0))
    for a, b in ((-8.8, -6.4), (6.4, 8.8), (-5.2, -3.4), (3.4, 5.2)):
        B.append(box("battlement", (a, 42.0, 0.2), (b, 44.2, 2.8), "stone", bevel=0.35, open_faces=("-y",)))
    B.append(prism("crown", [(-2.7, 38.4), (2.7, 38.4), (3.1, 43.6), (0, 48.4), (-3.1, 43.6)], -0.4, 4.0, "gold", bevel=0.55))
    B.append(prism("crown_in", [(-1.5, 40.2), (1.5, 40.2), (1.8, 43.4), (0, 46.2), (-1.8, 43.4)], 3.9, 4.35, "iron", back=False))
    B.append(prism("crown_gem", [(0, 40.9), (1.0, 43.2), (0, 45.2), (-1.0, 43.2)], 4.3, 5.1, "crystal", bevel=0.45, back=False))
    # ---- the sword-like brace that runs from the crown through the boss to the point
    B.append(prism("spine_top", [(-1.1, 30.5), (1.1, 30.5), (1.5, 38.8), (-1.5, 38.8)], 1.0, 3.2, "gold", bevel=0.5, back=False))
    B.append(prism("spine_low", [(0, -2.6), (2.5, 3.0), (1.1, 7), (1.2, 18), (-1.2, 18), (-1.1, 7), (-2.5, 3.0)], 1.0, 3.6, "gold", bevel=0.55, back=False))
    B.append(prism("spine_back", [(0, -2.6), (2.5, 3.0), (-2.5, 3.0)], -1.8, 1.0, "gold"))
    B.append(prism("spine_glow", [(0, 4.2), (0.45, 6), (0.45, 16), (-0.45, 16), (-0.45, 6)], 3.55, 3.9, "glow", back=False))
    for s in (-1, 1):                                                                     # arms that tie the boss to the towers
        P = [(5.5, 23.1), (9.8, 22.6), (9.8, 26.2), (5.5, 25.7)]
        P = P if s > 0 else [(-x, y) for x, y in reversed(P)]
        B.append(prism("arm", P, 1.0, 3.0, "gold", bevel=0.4, back=False))
    # ---- the boss: ring, dark socket, claws, the heart crystal
    C = (0, 24.4, 0)
    ring = [(7.0, 1.0), (7.0, 3.2), (6.3, 4.2), (5.2, 4.2), (4.5, 3.0)]
    r = []
    for rad, z in ring:
        r.append([(math.cos(math.pi * (j + .5) / 4) * rad, C[1] + math.sin(math.pi * (j + .5) / 4) * rad, z) for j in range(8)])
    B.append(loft("boss_ring", r, "gold", cap0=False, cap1=False))
    B.append(prism("socket", [(math.cos(math.pi * (j + .5) / 4) * 4.6, C[1] + math.sin(math.pi * (j + .5) / 4) * 4.6) for j in range(8)], 1.0, 2.5, "socket", back=False))
    for j in range(8):                                                                    # rune tiles on the ring's flat
        t = math.pi * j / 4
        x, y = math.cos(t) * 5.35, C[1] + math.sin(t) * 5.35
        B.append(turn(box("ring_rune", (x - .4, y - .7, 4.1), (x + .4, y + .7, 4.4), "glow", open_faces=("-z",)), math.degrees(t), "z", (x, y, 0)))
    for j in range(4):
        t = math.pi * j / 2 + math.pi / 4
        c, s = math.cos(t), math.sin(t)
        P = [(5.4, -1.0), (5.4, 1.0), (2.6, 0.35), (2.6, -0.35)]
        zs = [(3.6, 5.0), (3.6, 5.0), (4.8, 5.5), (4.8, 5.5)]
        V = [(c * a - s * b, C[1] + s * a + c * b, z[0]) for (a, b), z in zip(P, zs)] + [(c * a - s * b, C[1] + s * a + c * b, z[1]) for (a, b), z in zip(P, zs)]
        B.append(obj("claw", V, [(4, 5, 6, 7), (0, 1, 5, 4), (1, 2, 6, 5), (2, 3, 7, 6), (3, 0, 4, 7)], "gold"))
    hexa = ((1, -.42), (1, .42), (0, 1), (-1, .42), (-1, -.42), (0, -1))
    r = [[(x * gx, C[1] + y * gy, z) for x, y in hexa] for gx, gy, z in ((3.1, 4.6, 2.4), (3.1, 4.6, 4.4), (1.7, 2.7, 6.2))]
    B.append(loft("heart", r, "crystal", cap0=False))
    for ob in B:
        K.warp(ob, bend)

    seam = lambda p: math.hypot(p.x, (p.y - 24.4) * 0.8)

    def paint(mat, p, n, e, i, occ, name):
        q = [math.floor(c * D) for c in p]
        if mat == "gold":
            v = shaded(GOLD, 0.52, p, n, e, i, occ, 0.12, 0.22)
            if n.z > 0.8 and e > 1.6 and h(q[0] // 2, q[1] // 2, 3) > 0.93: v -= 0.2                # dents
            return pick(GOLD, v), None
        if mat == "stud": return pick(GOLD, 0.72 + 0.2 * n.y - 0.2 * n.x), None
        if mat == "stone":
            t = h(len(name), sum(map(ord, name)), 3)
            v = shaded(STONE, 0.52 + 0.17 * t, p, n, e, i, occ, 0.09, 0.2)
            if n.z > 0.8:
                ck = math.sin(p.x * 1.1 + 9 * t) * 1.6 + p.y                                        # one hairline crack a stone
                if e > 1.2 and abs((ck * 0.9 + 31 * t) % 9 - 4.5) < 0.30: v -= 0.22
            drip = 1 + 5 * h(q[0] // 2, 11)                                                          # moss sits on the ledges and hangs down a few pixels
            top = name.startswith(("tower", "merlon", "battle")) and n.y > .5 or n.z > .5 and name.startswith("stone") and p.y > 34 and (40.6 - p.y) * D < drip + 3
            if top and h(q[0] // 5, q[2] // 5, 8) > 0.45:
                return pick(MOSS, 0.55 + 0.4 * n.y + 0.5 * (h(*q) - .5)), None
            return pick(STONE, v), None
        if mat == "mortar":
            k = max(0.0, 1 - seam(p) / 21)
            k = k ** 0.8 * (0.75 + 0.35 * math.sin(p.y * .8 + p.x * .5)) + 0.18
            c = pick(CYAN, 0.05 + 0.95 * k)
            return c, tuple(x * min(1, 0.25 + 0.9 * k) for x in c)
        if mat == "glow":
            k = 0.95 if e >= 0.9 else 0.7
            c = pick(CYAN, k)
            return c, c
        if mat == "crystal":
            f = 0.34 + 0.3 * n.y - 0.28 * n.x + 0.2 * n.z                                           # facets read by direction
            f += (p.y - 24.4) / 22 if name == "heart" else 0
            if e < 0.9: f = 0.85
            c = pick(CYAN, f)
            return c, c
        if mat == "wood":
            v = 0.5 + 0.35 * (h(q[0], q[1] // 9, 2) - .5) - occ * .6 - (0.25 if e < 0.8 else 0)
            return pick(WOOD, v), None
        return pick(IRON, shaded(IRON, 0.45, p, n, e, i, occ, 0.16, 0.25)), None

    # ---- the aura: a soft halo behind the silhouette (still), a wheel of runes in front of the boss (turning)
    ramp = lambda k: tuple(np.array((28, 128, 190)) * (1 - k) + np.array((130, 236, 255)) * k)
    ax0, ay0, ax1, ay1 = -22, -10, 22, 56
    aura = K.halo(K.silhouette(), ax0, ay0, ax1, ay1, 6.5, ramp, d=1.5, flame=0.12, peak=105)
    # z = -1 / -0.9 runs inside the bent plate everywhere, so neither card ever washes over the face or the back
    cards = [(3, [[(ax0, ay0, -1), (ax1, ay0, -1), (ax1, ay1, -1), (ax0, ay1, -1)]], aura)]
    GL = ["010 111 010 010 111", "110 010 011 110 010", "101 111 010 111 101", "111 001 111 100 111", "010 101 111 101 010", "011 010 110 010 011", "100 111 101 011 001", "111 101 010 010 111"]
    N, R0, R1 = 128, 19.6, 26.0
    wheel = np.zeros((N, N, 4), np.float32)                                                 # the ward: a wheel of runes between two rings, read past the sides of the shield
    for b in range(N):
        for a in range(N):
            x, y = (a - N / 2 + .5) / N * 53, (N / 2 - .5 - b) / N * 53
            r0, t = math.hypot(x, y), math.degrees(math.atan2(y, x)) % 360
            j, u = int(t // 15), (t % 15 - 7.5) / 180 * math.pi * (R0 + R1) / 2                  # 24 cells, a rune in each
            on = abs(r0 - R0) < 0.42 or abs(r0 - R1) < 0.42 or (abs(r0 - R1 - .8) < .35 and t % 45 < 9)
            c, d = int((u + 1.8) // 1.2), int((r0 - R0 - 1.1) // 0.86)
            if 0 <= c < 3 and 0 <= d < 5 and GL[j * 5 % 8].split()[4 - d][c] == "1": on = True
            if on: wheel[b, a] = [84, 208, 246, 140]
    cards.append((4, [[(-26.5, C[1] - 26.5, -.9), (26.5, C[1] - 26.5, -.9), (26.5, C[1] + 26.5, -.9), (-26.5, C[1] + 26.5, -.9)]], wheel))
    quads, skin, glow = K.bake(paint, {"mortar": (0.10, 0.55, 0.75), "glow": (0.2, 0.7, 0.8), "crystal": (0.12, 0.5, 0.6)}, cards)
    return K.write(OUT, "bastion_aegis", quads, skin, glow, "0.15000 0.13000 90.000 0.019500 -2.600",
                   ["grip 0.500", "orient manual", "glow FFFFFF 0.09 0.62 1.0", "orbit 3 0 24.4 0 0 0 1 0 0 1", "orbit 4 0 24.4 0 0 0 1 0.6 0 1"])


# ================================================================ Sanguine Regalia
NIGHT = [(12, 10, 18), (22, 18, 30), (36, 30, 46), (54, 46, 66), (82, 72, 96), (124, 112, 138)]
BLOOD = [(38, 6, 18), (70, 8, 24), (108, 12, 30), (148, 18, 36), (188, 30, 44), (222, 60, 62)]
HONED = [(84, 52, 72), (134, 112, 132), (182, 166, 182), (224, 214, 222), (255, 250, 250)]
RUBY = [(82, 2, 20), (130, 4, 28), (186, 10, 36), (230, 28, 44), (255, 86, 74), (255, 190, 160)]


def regalia():
    K.reset()
    # ---- blade: straight, single-edged (edge toward -x, the mod's forward), spine flat, a real fuller cut into both faces
    #      y, edge x, spine x, half thickness, fuller depth share
    st = [(31, -4.1, 3.3, 1.15, 0), (37, -4.1, 3.3, 1.15, 0), (39, -4.0, 3.3, 1.12, 1), (54, -3.8, 3.2, 1.05, 1), (70, -3.6, 3.1, 0.98, 1), (84, -3.4, 3.0, 0.9, 1), (87.5, -3.3, 2.95, 0.88, 0),
          (92, -3.1, 2.9, 0.8, 0), (96.5, -2.2, 2.85, 0.66, 0), (101, -0.5, 2.6, 0.45, 0), (105.5, 1.6, 1.9, 0.08, 0)]
    def section(y, xe, xs, t, f):
        w = xs - xe
        k = w / 7.0
        X = [xs, xs - .7 * k, xs - 1.9 * k, xs - 2.15 * k, xs - 3.35 * k, xs - 3.6 * k, xs - 4.5 * k, xe]
        Z = [t * .55, t, t, t - .55 * f * t, t - .55 * f * t, t, t * .96, 0.03]
        return X, Z
    strips = ["spine", "spine", "fuller_wall", "fuller", "fuller_wall", "blood", "honed"]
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
    # three thorns on the spine and a hooked barb before the edge: the only breaks in a clean outline
    for y, L in ((41, 3.0), (45.6, 2.3), (49.6, 1.6)):
        V = [(3.0, y - 1.6, .5), (3.0, y + 1.0, .5), (3.0, y + 1.0, -.5), (3.0, y - 1.6, -.5), (3.2 + L, y + L * .95, 0)]
        obj("thorn", V, [(0, 4, 1), (1, 4, 2), (2, 4, 3), (3, 4, 0)], "gold")
    V = [(-3.9, 37.2, .5), (-3.9, 40.4, .5), (-3.9, 40.4, -.5), (-3.9, 37.2, -.5), (-6.6, 42.2, 0)]
    obj("barb", V, [(1, 4, 0), (2, 4, 1), (3, 4, 2), (0, 4, 3)], "gold")
    # ---- collar: a gold sleeve that runs up the blade in three points
    for s in (1, -1):
        P = [(-4.4, 31), (3.6, 31), (3.6, 36.2), (2.3, 38.4), (1.3, 35.6), (-0.4, 41.2), (-2.1, 35.6), (-3.2, 38.4), (-4.4, 36.2)]
        ob = prism("collar", P, 1.0, 1.75, "gold", bevel=0.28, back=False)
        if s < 0: K.turn(ob, 180, "y", (-0.4, 0, 0))
    box("collar_side", (-4.45, 31, -1.1), (-4.05, 36.4, 1.1), "gold")
    box("collar_side", (3.25, 31, -1.1), (3.65, 36.4, 1.1), "gold")
    # ---- guard: a crown laid open, three feathered points a side rising round the blade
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
        horn("wing_a", g([(2.5, 28.8, 1.5, 1.5), (7.5, 28.3, 1.45, 1.25), (12.0, 30.6, 1.15, 0.95), (14.8, 35.2, 0.75, 0.65), (15.6, 41.0, 0.05, 0.05)]), "gold")
        horn("wing_b", g([(5.0, 30.0, 1.0, 1.0), (8.4, 31.6, 0.95, 0.85), (10.4, 34.8, 0.65, 0.6), (11.0, 39.0, 0.05, 0.05)]), "night")
        horn("wing_c", g([(4.2, 30.8, 0.8, 0.9), (6.4, 33.2, 0.65, 0.7), (7.2, 36.6, 0.05, 0.05)]), "gold")
        horn("quillon", g([(7.4, 27.8, 0.95, 0.85), (9.6, 26.0, 0.65, 0.6), (10.2, 23.2, 0.05, 0.05)]), "gold")
        for sz in (1, -1):
            x, y = s * 9.1 - 0.4, 29.3
            ob = prism("wing_gem", [(x, y - .8), (x + .6, y), (x, y + .8), (x - .6, y)], 0.9, 1.6, "ruby", back=False)
            if sz < 0: K.turn(ob, 180, "y", (x, 0, 0))
    # centre block and the great ruby on both faces
    P = [(-3.3, 27.6), (-1.9, 26.2), (1.1, 26.2), (2.5, 27.6), (2.5, 31.2), (1.1, 32.8), (-1.9, 32.8), (-3.3, 31.2)]
    prism("block", P, -2.1, 2.1, "gold", bevel=0.5, front_only=False)
    for s in (1, -1):
        r = [[(-0.4 + x * w, 29.5 + y * w * 1.12, z) for x, y in ((.45, -1), (1, -.4), (1, .4), (.45, 1), (-.45, 1), (-1, .4), (-1, -.4), (-.45, -1))] for w, z in ((2.0, 2.0), (2.0, 2.4), (1.15, 3.3))]
        ob = loft("ruby", r, "ruby", cap0=False)
        if s < 0: K.turn(ob, 180, "y", (-0.4, 0, 0))
    # ---- grip: slim, waisted, a leather wrap under a blood-red cord, gold rings
    lathe("grip", [(1.5, 8.2), (1.42, 12), (1.28, 17), (1.36, 22), (1.6, 26.6)], "wrap", 8, 1.0, 0.86, (-0.4, 0, 0))
    for y, r in ((8.4, 1.95), (16.8, 1.6), (25.4, 1.95)):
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
    # ---- turning pieces: the floating crown over the guard, blood shards up the blade
    for j in range(8):
        t = 360 * j / 8
        H = 4.6 if j % 2 == 0 else 2.7
        V = [(-1.15, 46, 6.5), (1.15, 46, 6.5), (1.15, 46, 7.0), (-1.15, 46, 7.0), (0, 46 + H, 6.9), (0, 44.9, 6.8)]
        ob = obj("halo_point", V, [(3, 2, 4), (2, 1, 4), (1, 0, 4), (0, 3, 4), (2, 3, 5), (1, 2, 5), (0, 1, 5), (3, 0, 5)], "crown", layer=4)
        K.warp(K.turn(ob, t, "y"), lambda c: (c.x - 0.4, c.y, c.z))
    for j in range(7):
        y, r, L = 56 + j * 5.6, 6.6 - j * .42, 1.5 - .1 * j
        V = [(-.42, y, r), (.42, y, r), (0, y, r + .5), (0, y + L * 1.3, r + .2), (0, y - L * .8, r + .2)]
        ob = obj("shard", V, [(1, 0, 3), (2, 1, 3), (0, 2, 3), (0, 1, 4), (1, 2, 4), (2, 0, 4)], "shard", layer=5)
        bm = bmesh.new(); bm.from_mesh(ob.data); bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:]); bm.to_mesh(ob.data); bm.free()
        K.warp(K.turn(ob, 137.5 * j, "y"), lambda c: (c.x - 0.4, c.y, c.z))

    def edge_x(y):
        for a, b in zip(st, st[1:]):
            if a[0] <= y <= b[0]: return a[1] + (b[1] - a[1]) * (y - a[0]) / (b[0] - a[0])
        return 0

    def paint(mat, p, n, e, i, occ, name):
        q = [math.floor(c * D) for c in p]
        if mat == "gold": return pick(GOLD, shaded(GOLD, 0.56, p, n, e, i, occ * .45, 0.03, 0.13) + 0.08 * abs(n.z)), None
        if mat == "night": return pick(NIGHT, shaded(NIGHT, 0.42, p, n, e, i, occ, 0.1, 0.34)), None
        if mat == "spine":
            v = shaded(NIGHT, 0.36, p, n, 9, 9, occ, 0.12)
            if p.x > 2.4 and abs(n.z) > .5: v += 0.22
            if abs(n.z) > 0.9 and 40 < p.y < 88:                                             # gold thread inlaid along the spine: a slow braid
                m = q[1] % 12
                if (m, q[0] % 2) in ((0, 0), (1, 1), (2, 0), (3, 1)) : return pick(GOLD, 0.62), None
            return pick(NIGHT, v), None
        if mat == "fuller_wall": return pick(BLOOD, 0.22 - occ * .2 + .1 * h(*q)), None
        if mat == "fuller":
            if p.y < 38.6 or p.y > 87: return pick(BLOOD, 0.35), None
            k = 0.60 + 0.16 * math.sin(p.y * 0.42) * math.sin(p.y * 0.17 + 1) - (0.2 if i < 1.0 else 0)       # hot core, darker banks
            c = pick(RUBY, k)
            return c, c
        if mat == "blood":
            d = p.x - edge_x(p.y)
            if 39 < p.y < 86 and h(q[1] // 2, 9) > 0.66 and h(q[0], q[1] // 2, 2) > .3:           # capillaries that leave the vein
                c = pick(RUBY, 0.42)
                return c, tuple(x * .55 for x in c)
            return pick(BLOOD, shaded(BLOOD, 0.44, p, n, 9, 9, occ, 0.07)), None
        if mat == "honed":
            d = (p.x - edge_x(p.y)) * (1.0 if p.y < 92 else 1.35)                                    # polished edge, then a broken temper line, then blood steel
            wave = 1.35 + 0.45 * abs((p.y * 0.22) % 2 - 1) * 2                                      # long even teeth
            if d < 0.75: return pick(HONED, 0.98), (170, 128, 128)                                       # the cutting edge catches the light by itself
            if d < wave: return pick(HONED, 0.86 - 0.24 * d), None
            if d < wave + 0.5: return pick(HONED, 0.12), None
            return pick(BLOOD, 0.72 - .06 * d), None
        if mat == "wrap":
            a = math.atan2(p.x + .4, p.z) / (2 * math.pi)
            t = (p.y / 3.2 + a) % 1                                                                 # one cord wound over the leather
            if t < 0.42: return pick(BLOOD, (0.86 if t < .16 else 0.62) - occ * .4), None
            return pick(NIGHT, (0.12 if t < .58 else 0.42) - occ * .3), None
        f = 0.36 + 0.26 * n.y - 0.22 * n.x + 0.14 * abs(n.z)
        if e < 0.9: f = 0.70
        if mat == "ruby":
            if e < 0.9: f = 0.72
            c = pick(RUBY, f)
            return c, c
        if mat == "crown": c = pick(GOLD if p.y < 46.6 and p.y > 45.4 else RUBY, f); return c, tuple(x * .7 for x in c)
        c = pick(RUBY, f + .1)
        return c, c

    ramp = lambda k: tuple(np.array((150, 0, 34)) * (1 - k) + np.array((255, 48, 44)) * k)
    x0, x1, y0, y1 = -23, 22, 19, 115
    front = K.halo(lambda x, y, s=K.silhouette(): y > 25.5 and s(x, y), x0, y0, x1, y1, 5.0, ramp, d=2.0, flame=0.26, peak=165)
    sil = K.silhouette("x")
    side = K.halo(lambda a, y: 31 < y and sil(-a, y), -8, 28, 8, 114, 4.6, ramp, d=2.0, flame=0.26, peak=140)
    cards = [(3, [[(x0, y0, 0), (x1, y0, 0), (x1, y1, 0), (x0, y1, 0)]], front), (3, [[(-0.3, 28, 8), (-0.3, 28, -8), (-0.3, 114, -8), (-0.3, 114, 8)]], side)]
    quads, skin, glow = K.bake(paint, {"fuller": (1.0, 0.12, 0.12), "ruby": (0.9, 0.1, 0.14)}, cards)
    s = 1.75 / 104.9
    return K.write(OUT, "sanguine_regalia", quads, skin, glow, "0.15000 0.13000 45.000 %.6f 0.600" % s,
                   ["grip 0.200", "gripxyz -0.4 20.5 0", "orient manual", "glow FFFFFF 0.12 0.6 1.0", "orbit 3 0 0 0 0 1 0 0 0 1", "orbit 4 -0.4 46 0 0 1 0 1.6 0 1", "orbit 5 -0.4 46 0 0 1 0 -2.4 0 1"])


def save_blend(item):
    """The editable source: the parts as separate Blender objects (z up), named, with plain colours."""
    from mathutils import Matrix
    tone = {"gold": (.75, .5, .15), "stone": (.4, .43, .47), "mortar": (.1, .7, .9), "glow": (.4, .95, 1), "crystal": (.2, .8, 1), "honed": (.9, .85, .87), "blood": (.5, .04, .1), "fuller": (1, .1, .12), "ruby": (.8, .05, .12)}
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
