"""Models the solid things of Fenrir's nine smaller attacks in Blender: two kinds of links of Gleipnir and the snapped ones, the open shackle, forepaw, three ice waves, storm jaws, storm wolf's head, snow wolf's head, three ice claws, moon-lit crag, ghost wolf
in parts, clod and splinters. Unwraps them onto magic_kit_fenrira.png, bakes the soft shade of joints into the corners' colours, saves kit_fenrira.blend beside this file and writes FenrirAModels.java (drawn by Props.thing).
  <python with bpy> make_kit_fenrira.py <FenrirAModels.java to write> <magic_kit_fenrira.png>
The modelling helpers (quad, skin, mesh, hull, loft, path, lump ...) and the bake are read from granite_warden/kit/make_kit.py, which is not changed. Blocks, y up, the front looks along +z."""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, HERE)
import paint_kit_fenrira; sys.modules["paint_kit"] = paint_kit_fenrira
SRC = open(os.path.join(HERE, "../../granite_warden/kit/make_kit.py"), encoding="utf8").read(); CUTS = "# ================================================================== the lion, sitting", "# ------------------------------------------------------------------ into Blender"
exec(SRC[:SRC.index(CUTS[0])])
R = np.random.RandomState(11); cos, sin, pi = math.cos, math.sin, math.pi
def orient(faces, c):
    for f, *a in faces: n = np.cross(f[2] - f[0], f[3] - f[1]); yield (f if n @ (sum(f) / 4 - V(c)) > 0 else [f[i] for i in (1, 0, 3, 2)]), *a
# ------------------------------------------------------------------ hair, claws and teeth
def lock(b, d, l, w, th=.45, curl=(0, 0, 0), cell="fur", col=W, up=(0, 1, 0), kind=MATTE, segs=2):
    """a tuft: flat, three-sided ridge, two joints, its tip bent towards curl"""
    b, d, c = V(b), unit(V(d)), V(curl); s = np.cross(V(up), d); s = unit(s if np.linalg.norm(s) > .1 else np.cross(V(.9, .1, .3), d)); n = np.cross(d, s); q = []
    P = [b + d * l * f + c * l * f * f for f in np.linspace(0, 1, segs + 1)]; H = [w * h for h in ((.8, 0) if segs == 1 else (.72, 1, 0) if segs == 2 else (.7, 1, .72, 0))]
    x, y, a, h = AT[cell]; u0 = R.randint(0, a - 15); y0 = lambda f: y + .5 + (h - 1) * (1 - f)
    ring = [[p - s * r, p + n * r * th + d * 0, p + s * r, p - n * r * th * .55] for p, r in zip(P, H)]
    for i in range(segs):
        for j in range(4):
            k = (j + 1) % 4; f = [ring[i][j], ring[i][k], ring[i + 1][k], ring[i + 1][j]]; f, = [o for o, in orient([(f,)], (P[i] + P[i + 1]) / 2)]; uv = []
            for p in f: t = min(range(segs + 1), key=lambda m: np.linalg.norm(p - P[m])); uv.append((x + .5 + u0 + 7 * (((p - P[t]) @ s) / max(w, 1e-6) + 1), y0(t / segs)))
            quad(f, uv, V(col) * (1.05, 1.05, .74, .74)[j], kind)
def claw(b, d, l, w, curl, cell="claw", col=W, kind=GEM, segs=3, sides=4):
    b, d, c = V(b), unit(V(d)), V(curl); P = [b + d * l * f + c * l * f * f for f in np.linspace(0, 1, segs + 1)]; x, y, a, h = AT[cell]; rings = []
    for i, p in enumerate(P): t = unit(P[min(i + 1, segs)] - P[max(i - 1, 0)]); s = unit(np.cross(t, c if np.linalg.norm(np.cross(t, c)) > 1e-3 else V(.3, .9, .2))); n = np.cross(t, s); r = w * (1 - (i / segs) ** 1.5); rings.append([p + s * cos(T * j / sides) * r * .72 + n * sin(T * j / sides) * r for j in range(sides)])
    for i in range(segs):
        for j in range(sides):
            k = (j + 1) % sides; f = [rings[i][j], rings[i][k], rings[i + 1][k], rings[i + 1][j]]; u = (j * 5) % (a - 6); uv = [(x + u + .5, y + h - .5 - (h - 1) * i / segs), (x + u + 5.5, y + h - .5 - (h - 1) * i / segs), (x + u + 5.5, y + h - .5 - (h - 1) * (i + 1) / segs), (x + u + .5, y + h - .5 - (h - 1) * (i + 1) / segs)]
            n = np.cross(f[2] - f[0], f[3] - f[1]); m = (P[i] + P[i + 1]) / 2
            if n @ (sum(f) / 4 - m) < 0: f, uv = [f[q] for q in (1, 0, 3, 2)], [uv[q] for q in (1, 0, 3, 2)]
            quad(f, uv, col, kind)
def glow(pts, cell, uv, col):
    x, y, a, h = AT[cell]; quad(pts, [(x + a * u, y + h * v) for u, v in uv], V(col), GLOW)
SQ = ((.02, .98), (.98, .98), (.98, .02), (.02, .02))
# ------------------------------------------------------------------ Gleipnir. A link stands upright (y), its middle is the origin, one block high; it lies in the x-y plane
def link(name, outline, th, dp, cells, runes, torn=None, bar=False):
    """a closed band of gold round an outline (points x, y); four faces across: outside, front, inside, back. torn = the pieces of the outline that are missing"""
    n = len(outline); O = [V(*p, 0) for p in outline]; inn = []
    for i in range(n): a, b, c = O[i - 1], O[i], O[(i + 1) % n]; e, f = unit(b - a), unit(c - b); N1, N2 = V(-e[1], e[0], 0), V(-f[1], f[0], 0); m = unit(N1 + N2); inn.append(b + m * th / max(.5, m @ N1))
    z = V(0, 0, dp); dist = 0
    for i in range(n):
        if torn and i in torn: continue
        j = (i + 1) % n; l = np.linalg.norm(O[j] - O[i]); c = .72; oz, iz = z, z
        A, B, C, D = O[i], O[j], inn[j], inn[i]
        for f, nn, tone in (([A - z * c, B - z * c, B + z * c, A + z * c], (A + B - C - D), 1.12), ([A + z * c, B + z * c, C + z, D + z], z, 1.0), ([D + z, C + z, C - z, D - z], (C + D - A - B), .55), ([D - z, C - z, B - z * c, A - z * c], -z, .9)):
            if np.cross(f[2] - f[0], f[3] - f[1]) @ nn < 0: f = [f[q] for q in (1, 0, 3, 2)]
            quad(f, skin(f, unit(nn), cells[0], 26), W * tone, METAL)
        if torn:
            for e, end in ((A, (i - 1) % n), (B, j)):
                if (i if e is A else j) not in torn and end not in torn: continue
                if (e is A and (i - 1) % n in torn) or (e is B and j in torn):
                    q = D if e is A else C; t = unit(A - B) if e is A else unit(B - A); f = [e - z * c, q - z, q + z, e + z * c]; f = f if np.cross(f[2] - f[0], f[3] - f[1]) @ t > 0 else f[::-1]; x, y, a, b = AT["hot"]; mid = sum(f) / 4
                    for k in range(4): quad([f[k], f[(k + 1) % 4], mid + t * th * .75, mid + t * th * .75], [(x + 6, y + 14), (x + 18, y + 14), (x + 12, y + 2), (x + 12, y + 2)], W, GLOW if 0 else GEM)
        if i in runes:
            for s in (1, -1):
                g = lambda p, q, k: p + (q - p) * k + V(0, 0, s * dp * 1.06); f = [g(A, B, .08) + (D - A) * .08, g(A, B, .92) + (D - A) * .08, g(A, B, .92) + (D - A) * .92, g(A, B, .08) + (D - A) * .92]; k0 = R.randint(0, 5) / 8; k1 = k0 + 3 / 8; uv = [(k0, 1), (k1, 1), (k1, 0), (k0, 0)]
                if (np.cross(f[2] - f[0], f[3] - f[1])[2] > 0) != (s > 0): f, uv = [f[q] for q in (1, 0, 3, 2)], [uv[q] for q in (1, 0, 3, 2)]
                glow(f, "rune", uv, (1, .86, .42))
    if bar: stone(-.17, .17, -.055, .055, -.07, .07, cells[1], .02, kind=METAL)
OVAL = [(.13, .5), (-.13, .5), (-.30, .33), (-.30, 0), (-.30, -.33), (-.13, -.5), (.13, -.5), (.30, -.33), (.30, 0), (.30, .33)]
link("link", OVAL, .13, .085, ("gold", "goldd"), (2, 3, 7, 8)); done("link", .3, .6)
link("torn", OVAL, .13, .085, ("gold", "goldd"), (3, 7), torn=(8,)); done("torn", .3, .6)
BIG = [(.20, .5), (-.20, .5), (-.37, .34), (-.37, -.34), (-.20, -.5), (.20, -.5), (.37, -.34), (.37, .34)]
link("heavy", BIG, .155, .125, ("gold", "goldd"), (2, 6), bar=False); done("heavy", .3, .6)
link("burst", BIG, .155, .125, ("gold", "goldd"), (2,), torn=(6,)); done("burst", .3, .6)
# the shackle at the end of the chain: a wide cuff, torn open in front, on a stem that hangs in the last link. Its stem is at the top (y 0), the cuff under it, open along z
N = 11; rr, wd, tk = .46, .23, .10; cy = -.62; ang = lambda i: pi / 2 + .62 + (T - 1.24 + .0) * i / N + (0 if i else 0); gap = lambda i: 0
for i in range(N):
    a0, a1 = [pi / 2 + (T - 1.15) * k / N for k in (i, i + 1)]; bend = lambda k: rr + (.16 if k == N else .05 if k == N - 1 else 0); p = lambda a, r, z: V(cos(a) * r, cy + sin(a) * r, z); r0, r1 = bend(i), bend(i + 1); m = p((a0 + a1) / 2, rr, 0); c = V(0, cy, 0); j0 = .0 if i < N - 1 else 0
    w1 = wd * (.62 if i == N - 1 else 1)
    F = [([p(a0, r0, -wd), p(a1, r1, -w1), p(a1, r1, w1), p(a0, r0, wd)], m - c, 1.05), ([p(a0, r0 - tk, -wd), p(a1, r1 - tk, -w1), p(a1, r1 - tk, w1), p(a0, r0 - tk, wd)], c - m, .5)]
    for s in (1, -1): F.append(([p(a0, r0, wd * s), p(a1, r1, w1 * s), p(a1, r1 - tk, w1 * s), p(a0, r0 - tk, wd * s)], V(0, 0, s), 1.25))
    for f, nn, tone in F:
        if np.cross(f[2] - f[0], f[3] - f[1]) @ nn < 0: f = [f[q] for q in (1, 0, 3, 2)]
        quad(f, skin(f, unit(nn), "gold", 22), W * tone, METAL)
    if i in (2, 4, 6, 8):
        f = [p(a0 + .05, r0 + .012, -wd * .6), p(a1 - .05, r1 + .012, -wd * .6), p(a1 - .05, r1 + .012, wd * .6), p(a0 + .05, r0 + .012, wd * .6)]; k0 = i / 16; uv = [(k0, 1), (k0 + .25, 1), (k0 + .25, 0), (k0, 0)]
        if np.cross(f[2] - f[0], f[3] - f[1]) @ (m - c) < 0: f, uv = [f[q] for q in (1, 0, 3, 2)], [uv[q] for q in (1, 0, 3, 2)]
        glow(f, "rune", uv, (1, .84, .4))
a = pi / 2 + (T - 1.15); e = V(cos(a) * .57, cy + sin(a) * .57, 0); t = unit(V(-sin(a), cos(a), 0)); u = unit(e - V(0, cy, 0))
for z, l in ((-.10, .16), (.0, .27), (.10, .12)): claw(e + V(0, 0, z) - u * .05, t, l, .065, u * .3, "hot", W, GEM, 2)      # the torn edge
hull([(s * x, y, z * q) for s in (1, -1) for q in (1, -1) for x, y, z in ((.16, cy + rr - .06, .13), (.12, cy + rr + .10, .10), (.10, -.02, .07), (.06, .04, .05))], "goldd", W * 1.2, METAL)
done("shackle", .4, .5)
# ------------------------------------------------------------------ the forepaw: the leg comes from -z, the wrist is the origin, toes and claws reach forward and down. White fur, violet shadow, a torn golden cuff on the wrist
def paw(name, cells, claws="claw", cuff=True, tufts=True):
    top, mid, dark = cells
    loft(path([((0, .06, -1.75), .26, .28), ((0, .05, -1.2), .38, .40), ((0, .02, -.55), .33, .35), ((0, 0, -.1), .36, .34)], 7, .05), mid, W * 1.1)
    if tufts:
        for i in range(9): a = T * i / 9; o = V(cos(a), sin(a), 0); lock(o * .33 + V(0, .05, -.85), o * .30 + V(0, 0, -1), .72 + .2 * R.rand(), .24, .5, o * .12, top, W * (1.05 - .12 * (i % 2)), up=o)
        for i in range(7): a = T * (i + .5) / 7; o = V(cos(a), sin(a), 0); lock(o * .30 + V(0, .05, -.35), o * .34 + V(0, 0, -1), .60 + .18 * R.rand(), .22, .5, o * .12, top, W * 1.1, up=o)
    hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.36, .20, -.15), (.40, -.18, -.1), (.55, .10, .42), (.56, -.22, .45), (.38, .34, .30), (.42, .22, .72), (.42, -.24, .78), (.2, .40, .15))], top, W * 1.06)
    for i in range(4):
        x = (-.45, -.16, .16, .45)[i]; z = (.72, .95, .95, .72)[i]; d = unit(V(x * .55, -.10, 1)); s = V(1, 0, 0); c = V(x, .02, z)
        hull([c + V(a * .175, b, e) for a in (1, -1) for b, e in ((.20, -.22), (-.24, -.22), (.17, .20), (-.24, .22), (.02, .33))], top, W * 1.14)
        hull([c + V(a * .13, b, e) for a in (1, -1) for b, e in ((-.22, -.12), (-.30, -.06), (-.30, .16), (-.22, .2))], "pad", W * 1.2)
        claw(c + d * .22 + V(0, .03, 0), d + V(0, .12, 0), .66, .125, (0, -.55, 0), claws)
        lock(c + V(0, .17, .02), (x * .3, .10, 1), .30, .10, .5, (0, -.4, 0), dark, W * 1.3)
    hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.26, -.22, .12), (.30, -.24, .42), (.12, -.24, .60), (.20, -.33, .20), (.22, -.33, .40), (.06, -.33, .52))], "pad", W * 1.1)
    claw((-.34, -.02, .02), (-.75, -.1, .7), .34, .08, (0, -.4, 0), claws)
    if cuff:
        for i in range(9):
            a0, a1 = [.5 + (T - .9) * k / 9 for k in (i, i + 1)]; p = lambda a, r, z: V(cos(a) * r, sin(a) * r, z - .22); m = p((a0 + a1) / 2, .4, 0)
            for f, nn in (([p(a0, .45, -.10), p(a1, .45, -.10), p(a1, .45, .10), p(a0, .45, .10)], m * V(1, 1, 0)), ([p(a0, .45, .10), p(a1, .45, .10), p(a1, .33, .13), p(a0, .33, .13)], V(0, 0, 1)), ([p(a0, .45, -.10), p(a1, .45, -.10), p(a1, .33, -.13), p(a0, .33, -.13)], V(0, 0, -1))):
                if np.cross(f[2] - f[0], f[3] - f[1]) @ nn < 0: f = [f[q] for q in (1, 0, 3, 2)]
                quad(f, skin(f, unit(nn), "gold", 22), W, METAL)
    done(name, .4, .5)
paw("paw", ("fur", "furmid", "furdark"))
# ------------------------------------------------------------------ the wolf's head. Its skull's middle is the origin, it looks along +z; the jaw hangs from its own hinge
HINGE = (0, -.22, .22)
def wolf(name, c, tone=1., wild=1., ruff=True, ears="furdark", tooth="tooth", nose="ink", ek="eye", low=False):
    fur, mid, dark = c; w = W * tone
    hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.46, .56, -.55), (.60, .10, -.6), (.42, -.34, -.5), (.60, .42, -.05), (.66, .02, .05), (.46, -.32, .1), (.42, .60, .20), (.50, .28, .50), (.44, -.20, .50), (.18, .66, .10), (.2, .44, .62))], fur, w)      # skull
    hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.20, .50, .42), (.26, .26, .60), (.17, .15, 1.62), (.24, .02, 1.60), (.30, -.02, .8), (.22, .36, .72))], fur, w * 1.06)                       # bridge of the nose
    both([(.02, -.02, .5), (.42, .06, .52), (.36, -.24, .50), (.02, -.24, .5), (.27, .06, 1.52), (.29, -.22, 1.50), (.10, -.24, 1.70), (.02, .06, 1.64), (.20, .02, 1.66), (.02, -.24, 1.70)], fur, w * 1.12)                                    # upper lips
    hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.14, .20, 1.58), (.17, .10, 1.74), (.11, -.02, 1.76), (.10, .20, 1.72), (.12, 0, 1.60))], nose, W * 1.5)
    both([(.16, .40, .66), (.20, .30, .74), (.57, .51, .47), (.62, .40, .42), (.50, .60, .22), (.18, .52, .50), (.44, .46, .64), (.60, .34, .30)], dark, w * 1.25)                                     # angry brows
    if not low: both([(.24, .30, .66), (.60, .38, .40), (.62, .14, .36), (.34, .06, .66), (.50, .10, .52)], dark, w * 1.0)                                                                                          # the mask round the eye
    if not low: both([(.27, .19, .705), (.58, .32, .50), (.57, .19, .50), (.38, .10, .66), (.45, .22, .67)], ek, W * 1.1, GEM, k=30)
    for s in (1, -1): p = [V(s * .33, .145, .73), V(s * .56, .20, .57), V(s * .57, .30, .55), V(s * .33, .22, .735)]; p = p if s > 0 else [p[i] for i in (1, 0, 3, 2)]; glow(p, "light", SQ, (.35, .85, 1))
    for s in (1, -1):                                                                  # tall ears, turned a little outwards, dark behind, light fur within
        hull([(s * x, y, z) for x, y, z in ((.16, .56, .10), (.58, .46, .02), (.50, 1.42, -.22), (.22, .55, -.32), (.56, .44, -.28))], ears, w * 1.1, axis=((s * .4, .45, 0), (s * .12, 1, -.15), 1.0))
        f = [V(s * .22, .64, .115), V(s * .53, .56, .06), V(s * .49, 1.26, -.13), V(s * .49, 1.26, -.13)]; f = [q + V(0, 0, .02) for q in f]; f = f if np.cross(f[2] - f[0], f[3] - f[1])[2] > 0 else [f[i] for i in (1, 0, 3, 2)]; quad(f, skin(f, V(0, 0, 1), "tongue", 14), W * (1.2 if ears == "furdark" else .5))
    for x, z, l, r in ((.21, 1.52, .40, .075), (.25, 1.28, .17, .055), (.28, 1.08, .20, .06), (.31, .86, .17, .055))[:2 if low else 4]:
        for s in (1, -1): claw((s * x, -.18, z), (s * .05, -1, .04), l, r, (0, 0, -.22 if l > .3 else 0), tooth, W * 1.05, GEM, 2 if l > .3 else 1)
    f = [V(-.27, -.225, .5), V(.27, -.225, .5), V(.22, -.235, 1.5), V(-.22, -.235, 1.5)]; f = f if np.cross(f[2] - f[0], f[3] - f[1])[1] < 0 else [f[i] for i in (1, 0, 3, 2)]; quad(f, skin(f, V(0, -1, 0), "tongue", 14), W * .55)
    if low:
        for s in (1, -1):
            for y, z, l, dy in ((.10, .15, .60, .02), (-.24, .15, .62, -.3)): lock((s * .54, y, z), (s * .42, dy, -.95), l, .24, .5, (0, 0, 0), fur, w * 1.05, up=(s, .3, 0), segs=1)
        for i in range(7): a = T * (i + .5) / 7; o = V(cos(a), sin(a), 0); lock(o * V(.46, .42, 0) + V(0, .10, -.35), o * .26 + V(0, 0, -1), 1.15 + .4 * R.rand(), .36, .5, (0, 0, 0), mid if i % 2 else fur, w, up=o, segs=1)
    elif ruff:                                                                            # cheeks and mane: locks that sweep back
        for s in (1, -1):
            for y, z, l, dy in ((.16, .20, .75, .12), (-.10, .30, .85, -.18), (-.30, .16, .80, -.45)): lock((s * .56, y, z), (s * .75, dy, -.75), l * wild, .20, .5, (s * -.1, -.05, -.25), fur, w * 1.05, up=(s, .3, 0))
        for i in range(10):
            a = T * (i + .5) / 10; o = V(cos(a), sin(a), 0); lock(o * V(.50, .46, 0) + V(0, .10, -.35), o * .62 + V(0, 0, -1), (1.05 + .35 * R.rand()) * wild, .28, .5, o * .15 + V(0, -.1, 0), mid if i % 2 else fur, w * (1 + .1 * (i % 2)), up=o)
        for i in range(8):
            a = T * i / 8; o = V(cos(a), sin(a), 0); lock(o * V(.34, .34, 0) + V(0, .10, -.7), o * .32 + V(0, 0, -1), (1.35 + .4 * R.rand()) * wild, .30, .5, o * .1 + V(0, -.15, 0), mid, w * .9, up=o)
    done(name, .4, .55)
def jaw(name, c, tone=1., tooth="tooth", low=False):
    fur, mid, dark = c; w = W * tone
    hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.38, .02, -.15), (.36, -.02, .3), (.25, -.03, 1.20), (.12, -.03, 1.36), (.32, -.24, -.05), (.26, -.24, .5), (.15, -.20, 1.18))], fur, w * .98)
    f = [V(-.31, .012, .05), V(.31, .012, .05), V(.18, .0, 1.24), V(-.18, .0, 1.24)]; f = f if np.cross(f[2] - f[0], f[3] - f[1])[1] > 0 else [f[i] for i in (1, 0, 3, 2)]; quad(f, skin(f, V(0, 1, 0), "tongue", 14), W * .6)
    hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.17, .01, .15), (.16, .07, .5), (.13, .09, .95), (.06, .07, 1.14), (.1, .0, 1.0))], "tongue", W * 1.25)
    for x, z, l, r in ((.17, 1.20, .30, .065), (.22, .94, .14, .05), (.25, .74, .16, .05), (.28, .52, .14, .05))[:2 if low else 4]:
        for s in (1, -1): claw((s * x, -.01, z), (s * .08, 1, .05), l, r, (0, 0, -.18 if l > .25 else 0), tooth, W, GEM, 2 if l > .25 else 1)
    for x, z in () if low else ((-.17, .35), (.17, .35), (0, .15)): lock((x, -.2, z), (x * .8, -.75, -.7), .55, .16, .5, (0, .1, -.2), fur, w, up=(0, -1, .1))
    done(name, .35, .6)
S = ("storm", "stormface", "furdark"); wolf("storm_head", S, 1.12, 1.35, ears="storm", tooth="volt"); jaw("storm_jaw", S, 1.1, "volt")
S = ("frost", "furmid", "furdark"); wolf("snow_head", S, 1., low=True); jaw("snow_jaw", S, low=True)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.30, .22, -.5), (.34, -.16, -.5), (.46, .20, .30), (.48, -.2, .32), (.2, .30, .15))], "frost", W)                       # a paw of snow: broad, flat, four long claws
for x, z in ((-.36, .42), (-.13, .58), (.13, .58), (.36, .42)): hull([(x + a * .13, b, z + e) for a in (1, -1) for b, e in ((.14, -.2), (-.2, -.2), (.08, .16), (-.2, .16))], "frost", W * 1.08); claw((x, .0, z + .1), (x * .4, .10, 1), .72, .11, (0, -.6, 0), "claw", W, GEM, 2, 3)
for s in (1, -1): lock((s * .2, .1, -.35), (s * .3, .25, -1), .9, .26, .5, (0, 0, 0), "frost", W, segs=1)
done("snow_paw", .3, .6)
# ------------------------------------------------------------------ a pair of jaws out of thundercloud: heaps of cloud in the shape of a wolf's muzzle, cut open; hinge = origin, 2.2 long, they reach along +z. Upper: teeth down; lower: teeth up
def heap(c, r, tone=1., n=16): lump(c, r, "storm", n, col=W * tone)
def bite(name, u):
    y = lambda v: v * u
    loft(path([((0, y(.34), -.35), .55, .30), ((0, y(.42), .35), .72, .36), ((0, y(.36), 1.10), .56, .28), ((0, y(.30), 1.75), .42, .24), ((0, y(.27), 2.12), .27, .19)], 8, .10), "stormface", W * 1.0)
    for x, h, z, r in ((.52, .42, -.05, .42), (.60, .30, .55, .34), (.46, .34, 1.15, .28), (.36, .30, 1.66, .24)):
        for s in (1, -1): heap((s * x, y(h), z), (r, r * .72, r * 1.05), 1.0 + .2 * R.rand(), 12)
    if u > 0: heap((0, .72, .15), (.52, .34, .50), 1.15); heap((.05, .66, .85), (.36, .24, .42), 1.1, 12); hull([(s * x, a, z) for s in (1, -1) for x, a, z in ((.20, .50, 1.95), (.24, .38, 2.20), (.14, .26, 2.24), (.14, .54, 2.12), (.18, .30, 2.0))], "ink", W * 2.2)
    else: heap((0, -.60, .2), (.46, .28, .46), .8); heap((0, -.50, .95), (.32, .20, .40), .85, 12); hull([(s * x, a, z) for s in (1, -1) for x, a, z in ((.26, -.12, .1), (.22, -.06, .9), (.12, -.10, 1.5), (.2, -.2, .5))], "tongue", W * .9)
    for x, z, l, r in ((.30, 1.92, .78, .12), (.42, 1.52, .36, .09), (.50, 1.18, .46, .10), (.56, .84, .36, .09), (.60, .52, .40, .09), (.12, 2.05, .24, .06)):
        for s in (1, -1): claw((s * (x - (.12 if u < 0 else .07)), y(.23), z - (.14 if u < 0 else 0)), (s * .04, -u, .03), l + .09, r, (0, 0, -.25), "volt", W * 1.1, GEM, 3 if l > .7 else 1)
    done(name, .4, .55)
bite("maw_up", 1); bite("maw_low", -1)
# ------------------------------------------------------------------ frozen waves: water that stood up, leaned outward (+z) and froze as it broke; blue-black below, frost-fur along the crest. Foot at y 0
def tongue(foot, yaw, h, w, curl, fur, g):
    """one crest: a broad blade of ice that rises, thins and curls over outward, white fur of frost along its lip"""
    o = V(foot); fz = V(sin(yaw), 0, cos(yaw)); sx = V(cos(yaw), 0, -sin(yaw)); M = 5; P = [o + V(0, h * y, 0) + fz * h * curl * z for y, z in ((-.03, -.95), (.34, -.62), (.72, -.16), (.98, .38), (.97, .92), (.74, 1.22))]; H = [w * 1.55 * k for k in (1.18, 1.06, .92, .78, .56, .05)]; D = [w * k for k in (.95, .62, .38, .24, .14, .01)]
    for i in range(M):
        x, y, aa, bb = AT["frost" if i >= 4 else "iced" if i == 3 else "crys"]
        t0, t1 = [unit(P[min(k + 1, M)] - P[max(k - 1, 0)]) for k in (i, i + 1)]; ring = lambda p, t, a, d, k: [p - sx * a + fz * 0, p + np.cross(t, sx) * d, p + sx * a, p - np.cross(t, sx) * d]
        r0, r1 = ring(P[i], t0, H[i], D[i], i), ring(P[i + 1], t1, H[i + 1], D[i + 1], i)
        for j in range(4):
            k = (j + 1) % 4; f = [r0[j], r0[k], r1[k], r1[j]]; m = (P[i] + P[i + 1]) / 2; v = lambda q: y + bb - .5 - (bb - 1) * min(1, q / M * 1.05); u = 8 * ((j + int(w * 10)) % 5); uv = [(x + u + .5, v(i)), (x + u + 7.5, v(i)), (x + u + 7.5, v(i + 1)), (x + u + .5, v(i + 1))]
            if np.cross(f[2] - f[0], f[3] - f[1]) @ (sum(f) / 4 - m) < 0: f, uv = [f[q] for q in (1, 0, 3, 2)], [uv[q] for q in (1, 0, 3, 2)]
            quad(f, uv, W * (1.35, 1.0, 1.0, 1.35)[j] * ((1 + .22 * i) if i < 4 else .62), GEM)
    for q in range(fur):
        e = (q + .5) / fur * 2 - 1; c = P[3] * .75 + P[2] * .25 + sx * e * H[3] * .85 - np.cross(unit(P[3] - P[2]), sx) * D[3] * .3; lock(c + V(0, .02, 0), fz * 1.0 + V(0, .30, 0) + sx * e * .7, h * curl * (.46 + .3 * g.rand()), w * .36, .6, (0, -.8, 0), "frost", W * 1.1, segs=2 if q == fur // 2 else 1)
def wave(name, parts, seed):
    g = np.random.RandomState(seed); [tongue(*p, g) for p in parts]; done(name, .5, .5)
wave("wave_a", (((0, 0, 0), .10, 1.5, .52, .62, 3), ((-.72, 0, -.05), -.45, .95, .40, .70, 2), ((.68, 0, .05), .50, 1.10, .38, .60, 2)), 3)
wave("wave_b", (((.15, 0, 0), -.12, 2.3, .66, .58, 3), ((-.80, 0, .02), -.50, 1.60, .50, .66, 2), ((.98, 0, .05), .42, 1.25, .46, .72, 2)), 5)
wave("wave_c", (((-.20, 0, 0), .14, 3.1, .80, .56, 3), ((-1.22, 0, .05), -.42, 1.80, .58, .66, 2), ((.90, 0, 0), .40, 2.25, .62, .60, 3)), 8)
# ------------------------------------------------------------------ three claws of real ice that stand where they cut: each one curved forward and to a side, foot at the origin
def ice_claw(name, h, w, curl, barbs, seed, foot=6):
    g = np.random.RandomState(seed); segs = 7; c = V(curl); P = [V(0, -.12, 0) + V(0, h * f, 0) + c * h * f ** 2.1 for f in np.linspace(0, 1, segs + 1)]; rings = []
    for i, p in enumerate(P):
        t = unit(P[min(i + 1, segs)] - P[max(i - 1, 0)]); n = unit(c - t * (c @ t)); s = np.cross(t, n); f = i / segs; r = w * (1 - f ** 1.8) * (.80 + .35 * sin(pi * min(1, f * 1.5))); rings.append([p + n * r * 1.25, p + n * r * .1 + s * r * .55, p - n * r * .75 + s * r * .30, p - n * r * .75 - s * r * .30, p + n * r * .1 - s * r * .55])      # a keen inner edge, a blunt back
    x, y, a, b = AT["crys"]
    for i in range(segs):
        for j in range(5):
            k = (j + 1) % 5; f = [rings[i][j], rings[i][k], rings[i + 1][k], rings[i + 1][j]]; u = 8 * j; v = lambda q: y + b - .5 - (b - 1) * q / segs; uv = [(x + u + .5, v(i)), (x + u + 7.5, v(i)), (x + u + 7.5, v(i + 1)), (x + u + .5, v(i + 1))]
            if np.cross(f[2] - f[0], f[3] - f[1]) @ (sum(f) / 4 - (P[i] + P[i + 1]) / 2) < 0: f, uv = [f[q] for q in (1, 0, 3, 2)], [uv[q] for q in (1, 0, 3, 2)]
            quad(f, uv, W * (1.5, 1.0, .85, 1.1, 1.35)[j], GEM)
    for i, l in barbs: t = unit(P[i + 1] - P[i]); n = unit(c - t * (c @ t)); claw(P[i] - n * w * .5, -n * .8 + t * .9, l, w * .30, n * .2 + V(0, .2, 0), "crys", W * 1.25, GEM, 2)
    for i in range(foot): a_ = T * (i + g.rand() * .5) / foot; shard((cos(a_) * w * .7, -.05, sin(a_) * w * .7), (cos(a_) * .8, .9 + .4 * g.rand(), sin(a_) * .8), h * (.16 + .12 * g.rand()), w * .26, 4)
    for i in range(3): k = 2 + i; t = unit(P[k + 1] - P[k]); lock(P[k] - unit(c) * w * .6, unit(-c) * .6 - t * .2, .34, .13, .5, (0, -.4, 0), "frost", W, up=t)
    done(name, .4, .5)
ice_claw("claw_a", 3.3, .42, (.10, -.02, .62), ((2, .55), (4, .42)), 2); ice_claw("claw_b", 3.9, .50, (-.12, -.04, .55), ((2, .7), (3, .6), (4, .5), (5, .35)), 4); ice_claw("claw_c", 3.0, .46, (.0, .0, .80), ((3, .85),), 6, 7)
# ------------------------------------------------------------------ the crag: a tooth of rock with a ledge to stand on (top at y 2.0), snow on it; and a flat fang behind the ledge
both_ = lambda pts, *a, **q: hull([V(p) for p in pts], *a, **q)
both_([(-1.15, -.2, -1.0), (1.05, -.2, -1.1), (1.25, -.2, .1), (.55, -.2, .75), (-.85, -.2, .65), (-.85, 1.0, -.9), (.85, 1.1, -.85), (.85, 1.25, .35), (-.70, 1.1, .45)], "rock", W * .85)                         # the foot
both_([(-.72, .8, -.9), (.75, .85, -.8), (.80, 1.0, .2), (-.62, .95, .3), (-.60, 1.92, -.7), (.62, 1.90, -.65), (.62, 1.98, .7), (-.52, 1.98, .75), (.10, 2.16, 1.85), (-.12, 2.13, 1.78), (.05, 1.86, 1.55), (.30, 1.45, .8), (-.25, 1.45, .8)], "rock", W * 1.1)      # the ledge, it juts out forward
both_([(-.58, 1.90, -.62), (.60, 1.88, -.58), (.60, 1.97, .68), (-.50, 1.97, .72), (.08, 2.15, 1.72), (-.10, 2.13, 1.66), (-.42, 2.05, -.4), (.42, 2.04, -.38), (.40, 2.08, .6), (-.34, 2.08, .6), (0, 2.20, 1.4)], "snow")
for b, d, l, w_ in (((-.55, .2, -.95), (-.10, 1, -.10), 2.9, .50), ((.35, .2, -1.15), (.12, 1, -.18), 2.25, .46), ((1.0, -.1, -.5), (.30, 1, -.05), 1.55, .34), ((-1.05, -.1, .1), (-.28, 1, .10), 1.25, .32), ((.85, -.1, .75), (.35, 1, .30), .75, .24)): claw(b, d, l, w_, (.05, 0, .04), "rock", W * 1.12, MATTE, 3 if l > 2 else 2, 5); lump(V(b) + unit(V(d)) * l * .56 + V(0, .06, .06), (w_ * .62, .08, w_ * .60), "snow", 8)
for x, z, l in ((-.42, .95, .35), (-.24, 1.25, .5), (.0, 1.72, .3), (.30, 1.22, .42), (.48, .92, .3)): claw((x, 1.93 + .1 * (z - .9), z), (0, -1, 0), l, .055, (0, 0, .02), "claw", W, GEM, 1)
done("crag", .5, .5)
# ------------------------------------------------------------------ the ghost wolf, in one piece without its legs (it runs along +z, the ground is y 0, the back 1.0 high); legs hang from their hips along -y
G = "ghost"
loft(path([((0, .86, -.78), .15, .15), ((0, .84, -.50), .22, .25), ((0, .80, -.10), .20, .23), ((0, .80, .32), .25, .31), ((0, .92, .66), .20, .25), ((0, 1.08, .90), .15, .18)], 7, .04), G, W)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.15, 1.28, .82), (.18, 1.10, .80), (.13, 1.24, 1.10), (.14, 1.05, 1.10), (.08, 1.16, 1.12))], G, W * 1.1); hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.09, 1.17, 1.05), (.10, 1.04, 1.05), (.05, 1.12, 1.46), (.06, 1.03, 1.46))], G, W * 1.2)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.07, 1.02, 1.0), (.04, .93, 1.36), (.08, .96, .98), (.05, .90, 1.05))], G, W * .8); hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.04, 1.14, 1.44), (.03, 1.07, 1.50))], "ink", W * 2)
both([(.05, 1.26, .92), (.16, 1.24, .88), (.13, 1.54, .78), (.10, 1.24, .80)], G, W * .85)
for s in (1, -1): p = [V(s * .105, 1.17, 1.115), V(s * .15, 1.19, 1.06), V(s * .15, 1.235, 1.06), V(s * .105, 1.205, 1.115)]; p = p if s > 0 else [p[i] for i in (1, 0, 3, 2)]; quad(p, [(AT["light"][0] + 4, AT["light"][1] + 4)] * 4, W, GEM)
for i in range(6): a = T * (i + .5) / 6; o = V(cos(a), sin(a), 0); lock(o * .13 + V(0, 1.02, .80), o * .55 + V(0, 0, -1), .52, .13, .5, o * .1, G, W * 1.12, up=o)
for y, z, l in ((1.12, .45, .4), (1.05, .15, .36), (1.02, -.15, .34)): lock((0, y - .06, z), (0, .42, -1), l, .12, .6, (0, -.1, 0), G, W * 1.15)
for a in (-.25, 0, .25): lock((0, .90, -.72), (a, .18, -1), .95, .15, .6, (a * .3, .12, 0), G, W * (1.1 - abs(a)))
done("ghost", .3, .65)
loft(path([((0, .10, 0), .10, .15), ((0, -.22, .05), .075, .10), ((0, -.42, -.02), .05, .06), ((0, -.68, .05), .045, .05)], 5), G, W * 1.02); hull([(s * .07, y, z) for s in (1, -1) for y, z in ((-.80, .0), (-.80, .18), (-.70, .02), (-.70, .12))], G, W * 1.15); done("leg_fore", .2, .8)
loft(path([((0, .10, .02), .11, .20), ((0, -.22, .08), .085, .12), ((0, -.42, -.12), .05, .065), ((0, -.68, -.02), .045, .05)], 5), G, W * .98); hull([(s * .07, y, z) for s in (1, -1) for y, z in ((-.80, -.06), (-.80, .12), (-.70, -.04), (-.70, .06))], G, W * 1.15); done("leg_hind", .2, .8)
# ------------------------------------------------------------------ what breaks off: a clod with turf, a splinter of ice
lump((0, 0, 0), (.24, .17, .21), "earth", 10, k=20, top=("turf", .55, 1)); done("clod", .1, 1); claw((0, -.3, 0), (0, 1, 0), .62, .13, (.12, 0, .1), "crys", W * 1.35, GEM, 2, 4); done("splinter", .1, 1)
exec(SRC[SRC.index(CUTS[1]):].replace('"kit.blend"', '"kit_fenrira.blend"').replace("The Granite Warden's solid things", "The solid things of nine of Fenrir's attacks").replace("granite_warden/kit/make_kit.py", "fenrir/kit/make_kit_fenrira.py").replace("GraniteModels", "FenrirAModels"))
