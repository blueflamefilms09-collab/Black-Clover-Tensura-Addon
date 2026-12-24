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


# ================================================================ Bastion Aegis
def aegis():
    K.reset()
    BX = 0.014
    bend = lambda c: (c.x, c.y, c.z - BX * c.x * c.x)
    half = [(0, 0), (6.2, 2.4), (10.6, 5.6), (12.6, 10), (12.6, 22), (12.6, 41)]                    # a tower shield, as shipped, with a shallow point
    outline = half + [(-x, y) for x, y in reversed(half[1:])]                              # counter-clockwise
    B = []
    # ---- back: planks, and the wall core whose light shows between the stones
    core = inset(outline, 1.0)
    for a in range(-12, 12, 4):
        s = clip(clip(core, (a, 100), (a, -100)), (a + 4, -100), (a + 4, 100))
        if len(s) > 2:
            B.append(prism("plank%d" % a, [(x, y) for x, y in s], -1.3, -0.2, "wood", back=True))
            B.append(prism("mortar%d" % a, s, -0.2, 0.35, "mortar", back=False))
    for y in (9.5, 35):
        for a in (-9, -3, 3):
            B.append(box("brace", (a, y, -2.0), (a + 6, y + 2.2, -1.2), "iron", open_faces=("+z",)))
    # the two brown straps and the dark handle of the shipped shield, at the same height and depth
    for y in (17.4, 28.8):
        B.append(box("strap", (-6.4, y, -2.7), (6.4, y + 2.6, -1.2), "leather", bevel=0.0, open_faces=("+z",)))
        B.append(box("post", (-1.3, y + .4, -5.0), (1.3, y + 2.2, -2.6), "gold"))
    B.append(box("handle", (-1.1, 16.6, -6.6), (1.1, 32.2, -4.8), "handle", bevel=0.4, bevel_if=lambda m, e: abs(m.x) > 1 and m.z < -6.5))
    # ---- the wall: cut stones, each its own chamfered block, uneven heights and depths
    field = inset(outline, 2.1)
    rows = [(1, 8, (-5.4, 5.4)), (8, 14.5, (-8, 0, 7.4)), (14.5, 21.2, (-6.6, 0.8, 6.0)), (21.2, 27.6, (-9, 9)), (27.6, 33.2, (-7.4, 1.2, 6.8)), (33.2, 38, (-4.2, 4.4)), (38, 41, (-7.0, -0.6, 5.6))]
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
    prof = [(-2.0, -1.7), (0.0, -1.7), (0.35, 1.5), (-0.35, 2.5), (-1.25, 2.5), (-1.7, 1.8), (-2.3, 1.6), (-2.3, 0.2)]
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
        tb("tower", 10.0, 14.2, 10.4, 43.5, -0.6, 3.6, "stone", 0.4, ())
        tb("tower_base", 9.6, 14.7, 8.8, 11.2, -0.9, 4.2, "gold", 0.4, ())
        B.append(prism("tower_foot", [(X(10.2, 14.1)[0], 8.9), (s * 11.6, 5.6), (X(10.2, 14.1)[1], 8.9)], 1.0, 3.7, "gold", bevel=0.35))
        for y in (20.4, 31.0): tb("tower_band", 9.8, 14.4, y, y + 1.2, -0.8, 3.95, "gold", 0.0, ())
        tb("tower_cap", 9.4, 14.9, 42.6, 44.4, -1.1, 4.4, "gold", 0.4, ())
        for a, b in ((9.4, 10.9), (11.4, 12.9), (13.4, 14.9)):
            tb("merlon", a, b, 44.4, 46.6, 2.4, 4.4, "stone", 0.0, ("-y",))
        for a, b in ((9.4, 11.4), (12.9, 14.9)):
            tb("merlon", a, b, 44.4, 46.5, -1.1, 0.9, "stone", 0.0, ("-y",))
        for y0, y1 in ((13.2, 18.6), (23.6, 29.0), (34.2, 40)):
            tb("slit_frame", 11.0, 13.2, y0 - .6, y1 + .6, 3.5, 3.95, "iron")
            tb("slit", 11.6, 12.6, y0, y1, 3.6, 4.1, "glow")
    # ---- the gate arch between them: lintel, keystone crown
    for a, b in ((-9.6, -4), (-4, 4), (4, 9.6)):
        B.append(box("lintel", (a, 39.4, -0.8), (b, 42.0, 3.2), "gold", bevel=0.0))
    for a, b in ((-8.8, -6.4), (6.4, 8.8), (-5.2, -3.4), (3.4, 5.2)):
        B.append(box("battlement", (a, 42.0, -1.5), (b, 44.2, 2.8), "stone", bevel=0.35, open_faces=("-y",)))
    B.append(prism("crown", [(-2.7, 38.4), (2.7, 38.4), (3.1, 43.6), (0, 48.4), (-3.1, 43.6)], -1.5, 4.0, "gold", bevel=0.55))
    B.append(prism("crown_in", [(-1.5, 40.2), (1.5, 40.2), (1.8, 43.4), (0, 46.2), (-1.8, 43.4)], 3.9, 4.35, "iron", back=False))
    B.append(prism("crown_gem", [(0, 40.9), (1.0, 43.2), (0, 45.2), (-1.0, 43.2)], 4.3, 5.1, "crystal", bevel=0.45, back=False))
    # ---- the sword-like brace that runs from the crown through the boss to the point
    B.append(prism("spine_top", [(-1.1, 30.5), (1.1, 30.5), (1.5, 38.8), (-1.5, 38.8)], 1.0, 3.2, "gold", bevel=0.5, back=False))
    B.append(prism("spine_low", [(0, -2.6), (2.5, 3.0), (1.1, 7), (1.2, 18), (-1.2, 18), (-1.1, 7), (-2.5, 3.0)], 1.0, 3.6, "gold", bevel=0.55, back=False))
    B.append(prism("spine_back", [(0, -2.6), (2.5, 3.0), (-2.5, 3.0)], -1.8, 1.0, "gold"))
    B.append(prism("spine_glow", [(0, 4.2), (0.45, 6), (0.45, 16), (-0.45, 16), (-0.45, 6)], 3.55, 3.9, "glow", back=False))
    for s in (-1, 1):                                                                     # arms that tie the boss to the towers
        P = [(6.5, 23.1), (9.8, 22.6), (9.8, 26.2), (6.5, 25.7)]
        P = P if s > 0 else [(-x, y) for x, y in reversed(P)]
        B.append(prism("arm", P, 1.0, 3.0, "gold", bevel=0.4, back=False))
        B.append(box("crack", (min(s * 7.2, s * 9.4), 24.0, 2.9), (max(s * 7.2, s * 9.4), 24.8, 3.3), "glow", open_faces=("-z",)))
    # the stepped seams of the shipped shield: raised channels of light that climb away from the boss
    for a, b, c, d in ((-6.2, 31.0, -6.2, 33.6), (-6.2, 33.6, -2.8, 33.6), (-2.8, 33.6, -2.8, 38.2), (5.2, 31.0, 5.2, 37.0), (6.0, 31.8, 9.2, 31.8), (5.6, 17.8, 5.6, 14.4), (5.6, 14.4, 2.8, 14.4), (2.8, 14.4, 2.8, 8.4)):
        B.append(box("crack", (min(a, c) - .4, min(b, d) - .4, 1.2), (max(a, c) + .4, max(b, d) + .4, 2.35), "glow", open_faces=("-z",)))
    for x, y, w, d in ((-9.4, 36.6, 3.6, 2.8), (-6.4, 37.6, 2.8, 1.8), (5.8, 36.8, 3.6, 2.6)):                 # the three moss clumps of the shipped shield, hanging under the lintel
        B.append(box("moss", (x, y, 0.8), (x + w, y + d, 2.7), "moss", open_faces=("-z",)))
    B.append(prism("boss_stone", [(-6.9, 17.5), (6.9, 17.5), (6.9, 31.3), (-6.9, 31.3)], 0.6, 2.7, "stone", bevel=0.6, back=False))
    # ---- the boss: ring, dark socket, claws, the heart crystal
    C = (0, 24.4, 0)
    ring = [(6.7, 1.0), (6.7, 3.4), (6.1, 4.3), (5.1, 4.3), (4.5, 3.0)]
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
    r = [[(x * g, C[1] + y * g * 1.08, z) for x, y in ((1, 0), (0, 1), (-1, 0), (0, -1))] for g, z in ((4.3, 2.4), (4.3, 4.3), (2.5, 6.0))]     # the shipped diamond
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
            band = 0.17 if name.startswith("stone") and 21 < p.y < 28 else 0                          # the dark course across the middle, as shipped
            v = shaded(STONE, 0.52 + 0.17 * t - band, p, n, e, i, occ, 0.09, 0.2)
            if n.z > 0.8:
                ck = math.sin(p.x * 1.1 + 9 * t) * 1.6 + p.y                                        # one hairline crack a stone
                if e > 1.2 and abs((ck * 0.9 + 31 * t) % 9 - 4.5) < 0.30: v -= 0.22
            drip = 1 + 5 * h(q[0] // 2, 11)                                                          # moss sits on the ledges and hangs down a few pixels
            top = name.startswith(("tower", "merlon", "battle")) and n.y > .5 or n.z > .5 and name.startswith("stone") and p.y > 34 and (40.6 - p.y) * D < drip + 3
            if top and h(q[0] // 5, q[2] // 5, 8) > 0.45:
                return tuple(min(255, x / .52) for x in pick(MOSS, 0.55 + 0.4 * n.y + 0.5 * (h(*q) - .5))), (0, 0, 0)
            return pick(STONE, v), None
        if mat == "moss":                                                                          # keeps its green next to the seams: no light is thrown on it
            c = pick(MOSS, 0.5 + 0.2 * n.y + 0.9 * (h(q[0], q[1], 4) - .5))
            return tuple(min(255, x / .52) for x in c), (0, 0, 0)
        if mat == "mortar":
            k = max(0.0, 1 - seam(p) / 21)
            k = k ** 0.8 * (0.75 + 0.35 * math.sin(p.y * .8 + p.x * .5)) + 0.18
            c = pick(CYAN, min(0.55, 0.05 + 0.75 * k))                                             # the joints glow deep, so the pale stepped seams stay the brightest
            return c, tuple(x * min(1, 0.25 + 0.9 * k) for x in c)
        if mat == "glow":
            k = 0.95 if e >= 0.9 else 0.7
            c = pick(CYAN, k)
            return c, c
        if mat == "crystal":
            f = 0.34 + 0.3 * n.y - 0.28 * n.x + 0.2 * n.z                                           # facets read by direction
            f += (p.y - 24.4) / 22 + 0.28 * max(0, n.z) if name == "heart" else 0
            if e < 0.9: f = 0.85
            c = pick(CYAN, f)
            return c, c
        if mat == "leather": return pick(LEATHER, shaded(LEATHER, 0.55, p, n, e, i, occ, 0.14, 0.2)), None
        if mat == "handle": return pick(GRIP, (0.75 if q[1] % 4 < 2 else 0.4) + 0.2 * (h(*q) - .5)), None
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
    N, R0, R1 = 128, 17.6, 22.6
    wheel = np.zeros((N, N, 4), np.float32)                                                 # the ward: a wheel of runes between two rings, read past the sides of the shield
    for b in range(N):
        for a in range(N):
            x, y = (a - N / 2 + .5) / N * 47, (N / 2 - .5 - b) / N * 47
            r0, t = math.hypot(x, y), math.degrees(math.atan2(y, x)) % 360
            j, u = int(t // 15), (t % 15 - 7.5) / 180 * math.pi * (R0 + R1) / 2                  # 24 cells, a rune in each
            on = abs(r0 - R0) < 0.3 or abs(r0 - R1) < 0.3 or (abs(r0 - R1 - .6) < .32 and t % 45 < 9)
            c, d = int((u + 1.65) // 1.1), int((r0 - R0 - .75) // 0.72)
            if 0 <= c < 3 and 0 <= d < 5 and GL[j * 5 % 8].split()[4 - d][c] == "1": on = True
            if on: wheel[b, a] = [84, 208, 246, 120]
    cards.append((4, [[(-23.5, C[1] - 23.5, -.9), (23.5, C[1] - 23.5, -.9), (23.5, C[1] + 23.5, -.9), (-23.5, C[1] + 23.5, -.9)]], wheel))
    quads, skin, glow = K.bake(paint, {"mortar": (0.05, 0.30, 0.42), "glow": (0.2, 0.7, 0.8), "crystal": (0.12, 0.5, 0.6)}, cards)
    return K.write(OUT, "bastion_aegis", quads, skin, glow, "0.15000 0.13000 90.000 0.019500 -2.600",
                   ["grip 0.500", "orient manual", "glow FFFFFF 0.09 0.62 1.0", "orbit 3 0 24.4 0 0 0 1 0 0 1", "orbit 4 0 24.4 0 0 0 1 0.6 0 1"])


# ================================================================ Sanguine Regalia
STEEL = [(52, 56, 72), (78, 84, 104), (108, 116, 138), (138, 146, 166), (170, 178, 196), (206, 212, 224), (234, 238, 245), (250, 252, 255)]
BLOOD = [(38, 6, 18), (70, 8, 24), (108, 12, 30), (148, 18, 36), (188, 30, 44), (222, 60, 62)]
RUBY = [(82, 2, 20), (130, 4, 28), (186, 10, 36), (230, 28, 44), (255, 86, 74), (255, 190, 160)]


def regalia():
    K.reset()
    # ---- blade: straight, single-edged (edge toward -x, the mod's forward), spine flat, a real fuller cut into both faces
    #      y, edge x, spine x, half thickness, fuller depth share
    st = [(31, -3.2, 2.4, 1.1, 0), (37, -3.2, 2.4, 1.1, 0), (39, -3.15, 2.4, 1.05, 1), (54, -3.05, 2.35, 1.0, 1), (70, -2.95, 2.3, 0.94, 1), (84, -2.8, 2.25, 0.87, 1), (87.5, -2.75, 2.2, 0.85, 0),
          (92, -2.6, 2.2, 0.78, 0), (96.5, -1.9, 2.15, 0.64, 0), (101, -0.5, 2.0, 0.44, 0), (105.5, 1.3, 1.5, 0.08, 0)]
    def section(y, xe, xs, t, f):
        w = xs - xe
        k = w / 7.0
        X = [xs, xs - .7 * k, xs - 1.9 * k, xs - 2.15 * k, xs - 3.35 * k, xs - 3.6 * k, xs - 4.5 * k, xe]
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

    def edge_x(y):
        for a, b in zip(st, st[1:]):
            if a[0] <= y <= b[0]: return a[1] + (b[1] - a[1]) * (y - a[0]) / (b[0] - a[0])
        return 0

    def paint(mat, p, n, e, i, occ, name):
        q = [math.floor(c * D) for c in p]
        if mat == "gold": return pick(GOLD, shaded(GOLD, 0.60, p, n, e, i, occ * .45, 0.03, 0.13) + 0.08 * abs(n.z)), None
        if mat == "spine": return pick(STEEL, shaded(STEEL, 0.34, p, n, 9, 9, occ, 0.06) + (0.16 if p.x > 1.7 and abs(n.z) > .5 else 0)), None
        if mat == "crim": return pick(BLOOD, shaded(BLOOD, 0.55, p, n, e, i, occ * .6, 0.1)), None
        if mat == "fuller_wall": return pick(BLOOD, 0.22 - occ * .2 + .1 * h(*q)), None
        if mat == "fuller":
            if p.y < 38.6 or p.y > 87: return pick(BLOOD, 0.35), None
            k = 0.60 + 0.16 * math.sin(p.y * 0.42) * math.sin(p.y * 0.17 + 1) - (0.2 if i < 1.0 else 0)       # hot core, darker banks
            c = pick(RUBY, k)
            return c, c
        if mat == "flat":
            d = p.x - edge_x(p.y)
            if 39 < p.y < 86 and h(q[1] // 2, 9) > 0.78 and h(q[0], q[1] // 2, 2) > .3:           # capillaries that leave the vein
                c = pick(RUBY, 0.42)
                return c, tuple(x * .55 for x in c)
            return pick(STEEL, shaded(STEEL, 0.58, p, n, 9, 9, occ, 0.07)), None
        if mat == "honed":
            d = (p.x - edge_x(p.y)) * (1.0 if p.y < 92 else 1.35)                                    # polished edge, then a broken temper line, then blood steel
            wave = 1.35 + 0.45 * abs((p.y * 0.22) % 2 - 1) * 2                                      # long even teeth
            if d < 0.75: return pick(STEEL, 0.99), (150, 120, 124)                                       # the cutting edge catches the light by itself
            if d < wave: return pick(STEEL, 0.86), None
            if d < wave + 0.5: return pick(STEEL, 0.42), None                                         # the temper line
            return pick(STEEL, 0.66), None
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
            return c, c
        c = pick(RUBY, f + .1)
        return c, c

    ramp = lambda k: tuple(np.array((150, 0, 34)) * (1 - k) + np.array((255, 48, 44)) * k)
    x0, x1, y0, y1 = -18, 17, 20, 113
    front = K.halo(lambda x, y, s=K.silhouette(): y > 26 and s(x, y), x0, y0, x1, y1, 5.0, ramp, d=2.0, flame=0.26, peak=140)
    sil = K.silhouette("x")
    side = K.halo(lambda a, y: 31 < y and sil(-a, y), -8, 28, 8, 114, 4.6, ramp, d=2.0, flame=0.26, peak=120)
    cards = [(3, [[(x0, y0, 0), (x1, y0, 0), (x1, y1, 0), (x0, y1, 0)]], front), (3, [[(-0.3, 28, 8), (-0.3, 28, -8), (-0.3, 114, -8), (-0.3, 114, 8)]], side)]
    quads, skin, glow = K.bake(paint, {"fuller": (0.4, 0.05, 0.05), "ruby": (0.9, 0.1, 0.14)}, cards)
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
