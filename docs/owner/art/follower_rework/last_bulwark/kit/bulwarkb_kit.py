"""Models the solid things of nine newer attacks of the Last Bulwark in Blender: spiked pillar and chain link, the kneeling stone knight with his arm, paving slabs with earth and roots, the war horn on its stand, gate tower, gate wall, portcullis and armour of light, the wall with the bearded face
(brows, lids and jaw apart), shadow hand, drowned helmet and border stone, the stones of the bastion, the beacon tower with its fire basket and the rags of shadow.
Writes BulwarkBModels.java (drawn by Props.thing) and saves bulwarkb_kit.blend beside this file.   <python with bpy> bulwarkb_kit.py <BulwarkBModels.java to write> <magic_kit_bulwarkb.png>
The helpers (hull, loft, box, turned) and the baking are the ones of clockwork/kit/make_kit_clock.py, read from there, not changed. Blocks, y up, the front looks along +z."""
import os, re, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
SRC = open(os.path.join(HERE, "../../clockwork/kit/make_kit_clock.py"), encoding="utf8").read(); HEAD, TAIL = SRC.split("# ================================================================== PISTON")[0], SRC[SRC.index("# ------------------------------------------------------------------ into Blender"):]
HEAD = HEAD.replace("from paint_kit_clock import AT", "from bulwarkb_paint import AT"); assert "bulwarkb_paint" in HEAD; exec(HEAD)
def bond(p, cell="stone", course=.55, col=W, kind=MATTE, shift=None, tint=.05):
    """hewn stone on an upright face (low left, low right, high right, high left): whole courses, never cut through; tall faces in lifts of four courses"""
    p = [V(x) for x in p]; high = (np.linalg.norm(p[3] - p[0]) + np.linalg.norm(p[2] - p[1])) / 2; n = max(1, round(high / course)); x, y, w, h = AT[cell]; k = 16 / (high / n); lifts = -(-n // 4); c = V(col) * (1 + (R.rand() - .5) * 2 * tint)
    for i in range(lifts):
        a, b = 4 * i, min(n, 4 * i + 4); f, g = a / n, b / n; q = [mix(p[0], p[3], f), mix(p[1], p[2], f), mix(p[1], p[2], g), mix(p[0], p[3], g)]; wide = min(w - .4, k * max(np.linalg.norm(q[1] - q[0]), np.linalg.norm(q[2] - q[3]))); u = (R.rand() if shift is None else shift) * (w - .4 - wide); v = 16 * (4 - (b - a)) * (R.randint(2)) if (b - a) % 2 == 0 else 0
        quad(q, [(x + .2 + u, y + v + 16 * (b - a) - .2), (x + .2 + u + wide, y + v + 16 * (b - a) - .2), (x + .2 + u + wide, y + v + .2), (x + .2 + u, y + v + .2)], c, kind)
def block(x0, x1, y0, y1, z0, z1, cell="stone", top="rock", faces="xXzZY", course=.55, col=W, **q):
    F = {"Z": ((x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)), "z": ((x1, y0, z0), (x0, y0, z0), (x0, y1, z0), (x1, y1, z0)), "X": ((x1, y0, z1), (x1, y0, z0), (x1, y1, z0), (x1, y1, z1)), "x": ((x0, y0, z0), (x0, y0, z1), (x0, y1, z1), (x0, y1, z0))}
    for f in faces:
        if f in F: bond(F[f], cell, course, col, **q)
        else: box(x0, x1, y0, y1, z0, z1, top, V(col) * 1.08, f, MATTE, 14.)
def drum(rows, sides, cells, course=.55, col=W, turn=.5, cap=None, r_=1.):
    """a round tower of so many sides through rows of (radius, height); a cell in rivet or goldband runs round it as a band"""
    q = lambda g, r, y: V(math.cos(g) * r, y, -math.sin(g) * r)
    for i, ((r0, y0), (r1, y1)) in enumerate(zip(rows, rows[1:])):
        c = cells if isinstance(cells, str) else cells[i]
        for j in range(sides):
            a, b = T * (j + turn) / sides, T * (j + 1 + turn) / sides; f = [q(a, r0, y0), q(b, r0, y0), q(b, r1, y1), q(a, r1, y1)]
            if c in ("stone", "moss"): bond(f, c, course, col, shift=(j * .37 + i * .2) % 1)
            elif c in ("rivet", "goldband"): x, y, w, h = AT[c]; m = min(4, max(1, round(np.linalg.norm(f[1] - f[0]) / .5))); quad(f, [(x + .1, y + h - .2), (x + 16 * m - .1, y + h - .2), (x + 16 * m - .1, y + .2), (x + .1, y + .2)], W, METAL)
            else: face(f, c, col, METAL if c in ("iron", "gold") else MATTE, 14)
    if cap: disc([q(T * (j + turn) / sides, rows[-1][0], rows[-1][1]) for j in range(sides)], cap, V(col), MATTE)
def spike(c, d, r, cell="iron", col=W, sides=4, kind=METAL):
    """a point: from a ring round c along d"""
    c, d = V(c), V(d); u = unit(np.cross(d, V(.2, .3, .9))); w = unit(np.cross(d, u)); g = [c + (u * math.cos(T * j / sides) + w * math.sin(T * j / sides)) * r for j in range(sides)]
    for j in range(sides): a, b = g[j], g[(j + 1) % sides]; p = [a, b, c + d, c + d]; p = p if np.cross(b - a, d) @ ((a + b) / 2 - c) > 0 else [b, a, c + d, c + d]; quad(p, fit(cell, [(0, 0), (6, 0), (3, 14), (3, 14)], (R.rand(), R.rand())), V(col) * (1 + .12 * math.cos(T * j / sides)), kind)
def band(p, cell, m, col=W, kind=METAL): x, y, w, h = AT[cell]; quad(p, [(x + .1, y + h - .2), (x + 16 * m - .1, y + h - .2), (x + 16 * m - .1, y + .2), (x + .1, y + .2)], col, kind)
def strip(p, cell, m, col=W): band(p, cell, m, col)
def whole(p, cell, col=W, kind=MATTE): x, y, w, h = AT[cell]; quad(p, [(x + .1, y + h - .1), (x + w - .1, y + h - .1), (x + w - .1, y + .1), (x + .1, y + .1)], col, kind)
def limb(rows, cell="statue", col=W, sides=6, kind=MATTE, k=16.): loft(path([(V(p), r) for p, r in rows], sides), cell, col, kind, k)
def flip(pts, s): return [V(p[0] * s, p[1], p[2]) for p in pts]
def slit(x, y, z, w, h, s=1, lit=True):
    """an arrow slit in a wall that looks along z (s = 1) or against it: a dark niche, a hair of light in it"""
    f = [V(x - w * s, y, z), V(x + w * s, y, z), V(x + w * s, y + h, z), V(x - w * s, y + h, z)]; quad(f, fit("dark", [(0, 0), (4, 0), (4, 12), (0, 12)], (.5, .5)), W, MATTE)
    if lit: d = V(0, 0, .015 * s); g = [V(x - w * .45 * s, y + h * .06, z), V(x + w * .45 * s, y + h * .06, z), V(x + w * .45 * s, y + h * .94, z), V(x - w * .45 * s, y + h * .94, z)]; quad([a + d for a in g], fit("glow", [(0, 0), (3, 0), (3, 12), (0, 12)], (.5, .5)), W, GEM)

# ================================================================== BARRICADE LINE: one pillar, 3.9 high; the row runs along x. A link lies along y
drum([(.80, -.3), (.78, .22), (.62, .38)], 4, ["moss", "rock"], .5); drum([(.60, .38), (.50, 2.45)], 4, "stone", .52); drum([(.62, 1.30), (.60, 1.66)], 4, "rivet"); drum([(.52, 2.45), (.66, 2.58), (.66, 2.80)], 4, ["rock", "goldband"])
drum([(.63, 2.80), (.24, 3.72)], 4, "rock", col=W * 1.1); drum([(.30, 3.52), (.26, 3.70)], 4, "iron"); spike((0, 3.62, 0), (0, .95, 0), .22)
for s in (1, -1):
    for y, l in ((2.12, .72), (.92, .62)): spike((0, y, .36 * s), (0, .16, l * s), .13)
    for x in (.27, -.27): spike((x, 1.48, .42 * s), (x * .5, .05, .60 * s), .10)
    for y in (2.05, 1.05): hull([V((.36 if y > 2 else .40) * s + dx * s, y + dy, dz) for dx in (0, .17) for dy in (-.09, .09) for dz in (-.07, .07)], "iron", W * 1.4, METAL)
done("pillar", .4, .55)
def ringlink(l, w, r, d):
    out = [(-w, -l), (w, -l), (w, l), (-w, l)]; inn = [(-(w - r), -(l - r)), (w - r, -(l - r)), (w - r, l - r), (-(w - r), l - r)]
    for i in range(4):
        j = (i + 1) % 4; a, b, e, f = out[i], out[j], inn[j], inn[i]
        for s in (1, -1): q = [V(*a, d * s), V(*b, d * s), V(*e, d * .7 * s), V(*f, d * .7 * s)]; face(q if s > 0 else q[::-1], "link", W * 1.3, METAL, 40)
        face([V(*b, d), V(*a, d), V(*a, -d), V(*b, -d)], "link", W * .95, METAL, 40); face([V(*f, d * .7), V(*e, d * .7), V(*e, -d * .7), V(*f, -d * .7)], "iron", W * .7, METAL, 30)
ringlink(.21, .125, .06, .045); done("link", .1, .8)
for n in range(3):
    g = np.random.RandomState(20 + n); hull([V(x, y, z) * g.uniform(.55, 1.15, 3) for x in (-.36, .36) for y in (-.26, .26) for z in (-.30, .30)] + [V(.45, .05, 0), V(-.1, .36, .1)], "earth" if n == 2 else "rock", W * (1.05 if n < 2 else 1.2), MATTE, 26)
    done(f"stone{n}", .2, .75)

# ================================================================== GUARDIAN'S VOW: a stone knight on one knee, 3.3 high on a mossy plinth, looking along +z; the right arm is apart (its shoulder at -.72 2.28 .05)
block(-1.05, 1.05, -.3, .34, -1.15, 1.15, "moss", "statue", course=.32); [strip([V(x * a + b * z_, y, z * a2 + 0) for x, y in ((-1, .04), (1, .04), (1, .20), (-1, .20))], "goldband", 4) for a, b, z_, z, a2 in ((1.0, 0, 0, 1, 1.165),)]
S1, S2 = W * 1.0, W * .86
limb([((-.36, 1.30, -.08), .30), ((-.42, .95, .02), .27), ((-.46, .56, .10), .25)], col=S1); limb([((-.46, .56, .16), .24), ((-.46, .53, -.40), .21), ((-.46, .50, -.86), .16)], col=S2); hull([V(-.46 + x, .34 + y, -.92 + z) for x in (-.17, .17) for y, z in ((0, .1), (.32, .12), (0, -.22), (.42, -.16))], "statue", S2, MATTE)
limb([((.36, 1.28, .0), .30), ((.42, 1.36, .45), .28), ((.44, 1.34, .82), .25)], col=S1); limb([((.44, 1.40, .78), .25), ((.44, .90, .74), .22), ((.44, .40, .70), .18)], col=S2); hull([V(.44 + x, .34 + y, z) for x in (-.18, .18) for y, z in ((0, .45), (.26, .5), (0, 1.12), (.12, 1.12), (.22, .85))], "statue", S2, MATTE)
for x, y, z in ((-.46, .58, .36), (.44, 1.42, 1.02)): hull([V(x + a, y + b, z + c) for a, b, c in ((-.2, 0, -.1), (.2, 0, -.1), (0, .2, -.1), (0, -.2, -.1), (0, 0, .12))], "statue", W * 1.1, MATTE)
loft([[V(x * w, y, z * d + o) for x, z in ((-1, -.55), (-.55, -1), (.55, -1), (1, -.55), (1, .55), (.55, 1), (-.55, 1), (-1, .55))] for w, d, y, o in ((.50, .36, 1.05, 0), (.44, .31, 1.38, .02), (.60, .40, 2.02, .06), (.56, .36, 2.36, .04), (.22, .20, 2.48, .05))], "statue", S1, MATTE)
loft([[V(x * w, y, z * d + .02) for x, z in ((-1, -1), (1, -1), (1, 1), (-1, 1))] for w, d, y in ((.52, .37, 1.26), (.52, .37, 1.44))], "goldband", W, METAL, caps=(False, False)) if False else hull([V(x, y, z) for x in (-.50, .50) for y in (1.27, 1.42) for z in (-.35, .37)], "gold", W * .85, METAL)
hull([V(x, y, z) for x, y, z in ((-.20, 1.3, .38), (.20, 1.3, .38), (-.17, .62, .36), (.15, .62, .38), (-.20, 1.3, .30), (.20, 1.3, .30), (-.17, .62, .28), (.15, .62, .30), (0, .50, .33))], "statue", W * 1.05, MATTE)      # the tabard
hull([V(x, y, z) for x, y, z in ((-.52, 2.32, -.30), (.52, 2.32, -.30), (-.80, .36, -.86), (.74, .36, -.92), (0, .36, -1.06), (-.50, 2.32, -.42), (.50, 2.32, -.42), (-.74, .36, -.98), (.70, .36, -1.04))], "statue", S2, MATTE)      # the cloak
for s in (1, -1): hull([V(.70 * s, 2.30, .05) + V(math.cos(a) * r, y, math.sin(a) * r) for r, y in ((.34, -.20), (.30, .02), (.14, .20)) for a in np.linspace(0, T, 7)[:-1]], "statue", W * 1.08, MATTE)
with at(0, 2.44, .08, rot("x", 14)):                              # a great helm, bowed; a cross of gold on it, a dark slit
    loft([[V(x * w, y, z * d) for x, z in ((-1, -.5), (-.5, -1), (.5, -1), (1, -.5), (1, .45), (.42, 1.12), (-.42, 1.12), (-1, .45))] for w, d, y in ((.25, .25, 0), (.30, .29, .30), (.29, .28, .58), (.18, .18, .76))], "statue", W * 1.05, MATTE)
    for s in (1, -1): f = [V(.04 * s, .34, .335), V(.27 * s, .34, .19), V(.27 * s, .43, .19), V(.04 * s, .43, .335)]; quad(f if s > 0 else [f[i] for i in (1, 0, 3, 2)], fit("dark", [(0, 0), (6, 0), (6, 3), (0, 3)], (.5, .5)), W, MATTE)
    hull([V(x, y, z) for x in (-.035, .035) for y, z in ((.02, .34), (.66, .34), (.66, .28), (.02, .27))], "gold", W, METAL); hull([V(x, y, z) for x in (-.035, .035) for y, z in ((.72, .20), (.98, .06), (.94, -.26), (.60, -.44), (.70, -.20))], "statue", S2, MATTE)
limb([((.74, 2.24, .05), .20), ((.92, 1.84, .10), .18)], col=S1); limb([((.92, 1.86, .08), .17), ((.98, 1.52, .55), .13)], col=S2)
with at(1.12, .36, .62, rot("y", 24)):                            # the shield, on its point
    out = [(0, 0), (.38, .55), (.52, 1.15), (.50, 1.66), (0, 1.76), (-.50, 1.66), (-.52, 1.15), (-.38, .55)]
    hull([V(x, y, .02 + (.10 if abs(x) < .1 else 0)) for x, y in out] + [V(x, y, -.10) for x, y in out], "statue", W * 1.1, MATTE); ink = [(x * .86, (y - .95) * .86 + .95) for x, y in out]
    for i in range(8): a, b, c, d = out[i], out[(i + 1) % 8], ink[(i + 1) % 8], ink[i]; z = lambda p: .035 + (.10 if abs(p[0]) < .1 else 0); face([V(*a, z(a)), V(*b, z(b)), V(*c, z(c) + .02), V(*d, z(d) + .02)], "gold", W * .95, METAL, 20)
with at(-1.0, .30, .78):                                         # the sword stands in the plinth
    hull([V(x, 0, z) for x, z in ((-.10, 0), (.10, 0), (0, .04), (0, -.04))] + [V(x, 1.55, z) for x, z in ((-.12, 0), (.12, 0), (0, .05), (0, -.05))], "statue", W * 1.12, MATTE); hull([V(x, y, z) for x in (-.36, .36) for y in (1.55, 1.68) for z in (-.06, .06)], "gold", W, METAL); hull([V(x, y, z) for x in (-.05, .05) for y in (1.68, 2.02) for z in (-.05, .05)], "statue", S2, MATTE); hull([V(0, 2.12, 0) + V(*d) * .11 for d in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1))], "gold", W, METAL)
for p, u in (([V(-.46, 1.45, .40), V(.46, 1.45, .40), V(.56, 2.32, .49), V(-.56, 2.32, .49)], (0, 1)), ([V(.62, .60, -1.02), V(-.66, .60, -1.0), V(-.52, 2.2, -.47), V(.52, 2.2, -.47)], (0, 1)), ([V(.72, 1.1, .95), V(.72, 1.1, .1), V(.72, 1.75, .1), V(.72, 1.75, .95)], (0, .5)), ([V(-1.05, -.05, 1.17), V(1.05, -.05, 1.17), V(1.05, .34, 1.17), V(-1.05, .34, 1.17)], (.3, .6)), ([V(-.72, .45, .7), V(-.72, .45, -.7), V(-.72, 1.1, -.7), V(-.72, 1.1, .7)][::-1], (.2, .8))): x, y, w, h = AT["crack"]; quad(p, [(x + .7, y + h * u[1] - .7), (x + w - .7, y + h * u[1] - .7), (x + w - .7, y + h * u[0] + .7), (x + .7, y + h * u[0] + .7)], V(1, .72, .22), GLOW)
done("knight", .5, .5)
limb([((0, 0, 0), .20), ((0, .45, 0), .21), ((0, .92, 0), .16)], col=S1); done("upper", .2, .8)                     # both point along y; the hand's palm looks along -z
limb([((0, -.02, 0), .17), ((0, .30, 0), .20), ((0, .62, 0), .13)], col=S1); hull([V(x, y, z) for x, z in ((-.19, .15), (.19, .15), (.19, -.15), (-.19, -.15)) for y in (.40, .56)], "gold", W * .9, METAL); hull([V(x, y, z) for x in (-.15, .15) for y, z in ((.62, .08), (.62, -.08), (.88, .07), (.88, -.08))], "statue", W * 1.08, MATTE)
for i in range(4): x = -.115 + .077 * i; limb([((x, .86, 0), .045), ((x * 1.15, 1.02, -.03), .043), ((x * 1.2, 1.10, -.16), .036)], col=W * 1.05, sides=4)
limb([((.14, .70, -.02), .05), ((.24, .84, -.09), .04)], col=W * 1.05, sides=4); done("fore", .2, .75)

# ================================================================== SHATTER GROUND: one leaf of the row. Its hinge is at x 0 (y 0 = the turf), it reaches to x 1.5, broken there; z -.62 .. .62; earth and roots hang below
for n in range(3):
    g = np.random.RandomState(40 + n); N = 5; Z = np.linspace(-.62, .62, N); e = 1.42 + g.uniform(-.16, .14, N); th = .20; X, Y, w, h = AT["paving"]
    for i in range(N - 1):
        a, b = Z[i], Z[i + 1]; uv = lambda x, z: (X + .3 + (w - .6) * min(1, x / 1.56), Y + .3 + (h - .6) * (z + .62) / 1.24); f = [(0, b), (e[i + 1], b), (e[i], a), (0, a)]; quad([V(x, th * .5, z) for x, z in f], [uv(x, z) for x, z in f], W * 1.05, MATTE)
        face([V(e[i + 1], -th, b), V(e[i], -th, a), V(e[i], th * .5, a), V(e[i + 1], th * .5, b)][::1], "rock", W * .95, MATTE, 20)
    for z, s, j in ((.62, 1, -1), (-.62, -1, 0)): f = [V(0, -th, z), V(e[j], -th, z), V(e[j], th * .5, z), V(0, th * .5, z)]; face(f if s > 0 else [f[i] for i in (1, 0, 3, 2)], "rock", W * .9, MATTE, 18)
    hull([V(x, -th, z) for x in (.05, 1.28) for z in (-.54, .54)] + [V(.35, -.52, -.3), V(.95, -.62 - .1 * n, .12), V(.55, -.50, .38), V(1.12, -.44, -.34)], "earth", W * 1.15, MATTE, k=26, out=(0, 1, 0))
    for i in range(3): x, z = g.uniform(.4, 1.25), g.uniform(-.45, .45); d = V(g.uniform(-.1, .4), -1, g.uniform(-.5, .5)); limb([((x, -.40, z), .055), (V(x, -.40, z) + d * .32, .04), (V(x, -.40, z) + d * .6 + V(.12, 0, .1), .012)], "root", W * 1.2, 3)
    done(f"slab{n}", .3, .6)

# ================================================================== SIEGE HORN: 4 long, its mouth looks along +z; on a trestle of oak
H = [((0, 1.36, -2.15), .085), ((0, 1.18, -1.70), .15), ((0, 1.02, -1.10), .235), ((0, 1.00, -.45), .325), ((0, 1.12, .20), .42), ((0, 1.36, .78), .52), ((0, 1.66, 1.24), .64), ((0, 1.92, 1.58), .84), ((0, 2.04, 1.76), 1.00)]
def horn(rows, sides=10):
    g = path([(V(p), r) for p, r in rows], sides); x, y, w, h = AT["horn"]
    for i in range(len(g) - 1):
        for j in range(sides): k = (j + 1) % sides; u0, u1 = (i * 16) % 48, (i * 16) % 48 + 16; v0, v1 = y + .3 + (j * 4.7) % 47, y + .3 + (j * 4.7) % 47 + 4.7; v1 = min(v1, y + 47.7); quad([g[i][j], g[i][k], g[i + 1][k], g[i + 1][j]], [(x + u0 + .1, v0), (x + u0 + .1, v1), (x + u1 - .1, v1), (x + u1 - .1, v0)], W * 1.25, METAL)
    return g
g = horn(H); n = 10; rim = g[-1]; d = unit(V(H[-1][0]) - V(H[-2][0])); lip = [p + d * .10 for p in rim]; m = sum(rim) / n; inn = [m + d * .10 + (p - m) * .88 for p in rim]; deep = [m - d * .55 + (p - m) * .52 for p in rim]; far = m - d * 1.0
for j in range(n):
    k = (j + 1) % n; out = lambda p, s: m + (p - m) * s; face([out(rim[j], 1.03) - d * .16, out(rim[k], 1.03) - d * .16, out(lip[k], 1.05), out(lip[j], 1.05)], "gold", W * 1.05, METAL, 16); face([out(lip[j], 1.05), out(lip[k], 1.05), inn[k], inn[j]], "gold", W * 1.15, METAL, 16); face([inn[j], inn[k], deep[k], deep[j]], "horn", [W * .75, W * .75, V(.9, .5, .2) * .5, V(.9, .5, .2) * .5], MATTE, 14)
    face([deep[j], deep[k], far, far], "glow", [V(.9, .5, .15) * .55] * 2 + [W] * 2, GEM, 10)
def cuff(i, f, wide, cell, more=1.13, sides=10):
    a, b = V(H[i][0]), V(H[i + 1][0]); c = mix(a, b, f); r = mix(H[i][1], H[i + 1][1], f); d = unit(b - a); q = path([(c - d * wide, r * more), (c + d * wide, r * more * 1.03)], sides)
    for j in range(sides): k = (j + 1) % sides; strip([q[0][j], q[0][k], q[1][k], q[1][j]], cell, 1); [face([q[e][k if s > 0 else j], q[e][j if s > 0 else k], c + (q[e][j if s > 0 else k] - c) * .86, c + (q[e][k if s > 0 else j] - c) * .86][::-1], "iron", W * .8, METAL) for e, s in ((0, 1), (1, -1)) if cell == "rivet"]
cuff(1, .4, .09, "goldband"); cuff(2, .7, .13, "rivet"); cuff(4, .2, .13, "rivet"); cuff(5, .5, .11, "goldband"); limb([((0, 1.38, -2.20), .13), ((0, 1.47, -2.42), .10), ((0, 1.50, -2.50), .15)], "gold", W, 6, METAL)
for z, hy, hw in ((-1.0, .80, .42), (.62, .92, .62)):
    for s in (1, -1): loft([[V(s * (x0 + a * .10), y, z + b * .10) for a, b in ((-1, -1), (1, -1), (1, 1), (-1, 1))] for x0, y in ((hw + .34, -.1), (hw * .62, hy + .42))], "wood", W, MATTE)
    hull([V(x, y, z + c) for c in (-.12, .12) for x, y in ((-hw - .1, hy - .22), (hw + .1, hy - .22), (-hw - .1, hy - .02), (hw + .1, hy - .02))], "wood", W * 1.05, MATTE); [strip([V(s * (hw + .02) - .09, hy - .24, z + .125), V(s * (hw + .02) + .09, hy - .24, z + .125), V(s * (hw + .02) + .09, hy, z + .125), V(s * (hw + .02) - .09, hy, z + .125)], "rivet", 1) for s in (1, -1)]
for s in (1, -1): hull([V(s * .62 + x, .30 + y, z) for x in (-.07, .07) for y in (-.09, .09) for z in (-1.25, .95)], "wood", W * .9, MATTE)
whole([V(.42, .05, -.75), V(.42, .05, .15), V(.45, .98, .15), V(.45, .98, -.75)][::-1] if False else [V(.52, .0, .12), V(.52, .0, -.72), V(.42, 1.02, -.72), V(.42, 1.02, .12)], "cloth", W * 1.1, LEAF); whole([V(-.52, .0, -.72), V(-.52, .0, .12), V(-.42, 1.02, .12), V(-.42, 1.02, -.72)], "cloth", W * 1.1, LEAF)
done("horn", .5, .55)

# ================================================================== GATE SIGIL: a round gate tower 9.8 high; the wall with a pointed arch between two of them (its middle at 0); the portcullis (y 0 = its points); plate armour for one ally
drum([(2.05, -.6), (1.98, .5), (1.62, 1.7)], 8, ["moss", "stone"], .62); drum([(1.62, 1.7), (1.50, 5.6)], 8, "stone", .98); drum([(1.62, 1.7), (1.62, 1.98)], 8, "goldband"); drum([(1.50, 5.6), (1.92, 6.15), (1.92, 6.95)], 8, ["rock", "stone"], .8, cap="rock"); drum([(1.97, 6.08), (1.97, 6.34)], 8, "rivet")
for j in range(8): a = T * j / 8; hull([V(math.cos(a + s * w) * r, y, -math.sin(a + s * w) * r) for s in (1, -1) for w, r in ((.21, 1.96), (.21, 1.58)) for y in (6.95, 7.50)], "stone", W * 1.05, MATTE, 12)
drum([(1.52, 6.95), (1.44, 7.5), (1.85, 7.45), (.0, 10.0)], 8, ["stone", "slate", "slate"]); limb([((0, 9.75, 0), .10), ((0, 10.45, 0), .05)], "gold", W, 4, METAL); hull([V(0, 10.5, 0) + V(*d) * .17 for d in ((1, 0, 0), (-1, 0, 0), (0, 1.6, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1))], "gold", W * 1.1, METAL)
for a in (90, 270, 0, 180):
    with at(m=rot("y", a)): slit(0, 3.6, 1.475 if True else 0, .13, 1.15)
done("tower", .8, .55)
A = [(-1.75, 0), (-1.75, 2.5), (-1.56, 3.35), (-1.05, 4.15), (0, 4.95), (1.05, 4.15), (1.56, 3.35), (1.75, 2.5), (1.75, 0)]; top, half = 6.05, 2.75; wz = .72
for s in (1, -1):
    F = lambda p: p if s > 0 else [p[i] for i in (1, 0, 3, 2)]
    for x0, x1 in ((-half, -1.75), (1.75, half)): bond(F([V(x0, -.5, wz * s), V(x1, -.5, wz * s), V(x1, 2.5, wz * s), V(x0, 2.5, wz * s)]), "moss", .75, W)
    for x0, x1, a, b in ((-half, -1.75, A[1], A[1]), (1.75, half, A[7], A[7]), *[(A[i][0], A[i + 1][0], A[i], A[i + 1]) for i in range(1, 7)]): bond(F([V(x0, a[1], wz * s), V(x1, b[1], wz * s), V(x1, top, wz * s), V(x0, top, wz * s)]), "stone", .75, W)
    for i in range(1, 7):                                          # the voussoirs of the arch stand out in gold and pale stone
        a, b = V(*A[i], 0), V(*A[i + 1], 0); c = V(0, 2.0, 0); oa, ob = a + unit(a - c) * .36, b + unit(b - c) * .36; z = V(0, 0, (wz + .10) * s); face(F([a + z, b + z, ob + z, oa + z]) if False else ([oa + z, ob + z, b + z, a + z][::-1] if s > 0 else [oa + z, ob + z, b + z, a + z]), "rock", W * 1.22, MATTE, 16); e = V(0, 0, wz * s); f = [oa + e, ob + e, ob + z, oa + z]; face(f if s < 0 else f[::-1], "rock", W * .9)
    block(-half, half, top - .05, top + .34, *sorted((wz * s, (wz + .34) * s)), "rivet" if False else "stone", faces=("Z" if s > 0 else "z") + "Y", course=.39)
    for k in range(6): x = -2.3 + .92 * k; hull([V(x + dx, y, z * s) for dx in (-.13, .13) for y, z in ((top - .05, wz), (top - .05, wz + .30), (top - .55, wz))], "rock", W, MATTE)      # corbels
    for k in range(4): x = -2.05 + 1.367 * k; block(x - .40, x + .40, top + .34, top + 1.02, *sorted(((wz - .06) * s, (wz + .34) * s)), "stone", course=.68, col=W * 1.05)
    for x in (-2.27, 2.27): whole(F([V(x - .40, 2.35, (wz + .42) * s), V(x + .40, 2.35, (wz + .42) * s), V(x + .40, 5.35, (wz + .30) * s), V(x - .40, 5.35, (wz + .30) * s)]), "cloth", W * 1.12, LEAF + 16)
for i in range(8): a, b = A[i], A[i + 1]; bond([V(a[0], a[1], -wz), V(b[0], b[1], -wz), V(b[0], b[1], wz), V(a[0], a[1], wz)][::1], "rock" if 0 < i < 7 else "stone", .75, W * .72) if 0 < i < 7 else bond([V(a[0], min(a[1], b[1]) - .5 * (min(a[1], b[1]) == 0), wz * (1 if i else -1) * 1), V(a[0], min(a[1], b[1]) - .5, -wz * (1 if i else -1)), V(a[0], 2.5, -wz * (1 if i else -1)), V(a[0], 2.5, wz * (1 if i else -1))][::-1 if False else 1], "stone", .75, W * .72)
box(-half, half, top, top + .34, -wz, wz, "rock", W, "Y", MATTE, 14); done("gatewall", .6, .55)
for k in range(5):
    x = -1.36 + .68 * k; box(x - .10, x + .10, .45, 5.3, -.09, .09, "iron", W * 1.45, "xXzZ", METAL, 10)
    for y in (.45,): spike((x, y, 0), (0, -.62, 0), .16, "iron", W * 1.8)
for j in range(5): y = .85 + .95 * j; box(-1.72, 1.72, y - .11, y + .11, -.13, .13, "iron", W * 1.3, "yYzZ", METAL, 12); [quad([V(-1.36 + .68 * k, y, .15 * s) + V(a * s, b, 0) * .09 for a, b in ((0, -1), (1, 0), (0, 1), (-1, 0))], fit("gold", [(0, 0), (3, 0), (3, 3), (0, 3)], (.4, .5)), W * 1.1, METAL) for k in range(5) for s in (1, -1)]
done("portcullis", .3, .75)
def shellplate(rows, a0, a1, n, th=.03, cell="plate"):
    """a bent plate through (radius x, radius z, height) rows from angle a0 to a1: outside, its edges"""
    g = [[V(rx * math.sin(a), y, rz * math.cos(a)) for a in np.linspace(a0, a1, n + 1)] for rx, rz, y in rows]
    for i in range(len(g) - 1):
        for j in range(n): f = [g[i][j], g[i][j + 1], g[i + 1][j + 1], g[i + 1][j]]; x, y, w, h = AT[cell]; u = lambda q: x + .1 + (w - .2) * q / n; v = lambda q: y + h - .1 - (h - .2) * q / (len(g) - 1); quad(f, [(u(j), v(i)), (u(j + 1), v(i)), (u(j + 1), v(i + 1)), (u(j), v(i + 1))], W * 1.05, LEAF)
for a in (0, math.pi): shellplate([(.32, .24, .78), (.35, .27, 1.05), (.36, .31, 1.28), (.27, .22, 1.50)], a - 1.15, a + 1.15, 4)
shellplate([(.36, .28, .52), (.34, .25, .80)], -2.9, -.25, 3); shellplate([(.36, .28, .52), (.34, .25, .80)], .25, 2.9, 3); shellplate([(.25, .24, 1.46), (.27, .26, 1.62)], -2.6, 2.6, 5)
for s in (1, -1):
    for k, (r, y, d) in enumerate(((.20, 1.50, .10), (.23, 1.38, .12), (.25, 1.26, .14))): hull([V(s * .40, y, 0) + V(s * math.cos(a) * r, q, math.sin(a) * r * 1.05) for a in np.linspace(-1.9, 1.9, 6) for q in (0, -.05)] + [V(s * (.40 - .02), y + d * .8, 0)], "plate", W * (1.12 - .06 * k), METAL, 40)
done("armour", .2, .8)

# ================================================================== WALL'S CHALLENGE: a wall 9.6 wide with buttresses and a crown of merlons; its face looks along +z. Apart: brows, lids, jaw with the beard
block(-4.3, 4.3, -.8, 6.2, -.75, .35, "stone", "rock", "xXzY", .95); [bond([V(x0, -.8, .35), V(x1, -.8, .35), V(x1, 6.2, .35), V(x0, 6.2, .35)], c, .95) for x0, x1, c in ((-4.3, -2.2, "moss"), (2.2, 4.3, "moss"))]; [bond([V(-2.2, a, .33), V(2.2, a, .33), V(2.2, b, .33), V(-2.2, b, .33)], "stone", .95, W * .7) for a, b in ((-.8, 3.4), (3.4, 5.0))]; bond([V(-2.2, 5.0, .35), V(2.2, 5.0, .35), V(2.2, 6.2, .35), V(-2.2, 6.2, .35)], "stone", .95)
for s in (1, -1): hull(flip([V(x, y, z) for x in (3.35, 4.75) for y, z in ((-.8, -1.15), (-.8, 1.25), (3.4, .75), (5.6, .30), (5.6, -.8))], s), "stone", W * .95, MATTE, 11); strip([V(3.30 if s > 0 else -4.80, 3.5, .80), V(4.80 if s > 0 else -3.30, 3.5, .80), V(4.80 if s > 0 else -3.30, 3.9, .72), V(3.30 if s > 0 else -4.80, 3.9, .72)], "goldband", 3)
block(-4.5, 4.5, 6.2, 6.6, -.95, .60, "stone", "rock", course=.4)
for k in range(6): x = -3.75 + 1.5 * k; hy = 7.55 + .55 * (k in (2, 3)) + .25 * (k in (1, 4)); block(x - .50, x + .50, 6.6, hy, -.80, .45, "stone", "rock", course=.5, col=W * 1.08)
def both(pts, cell="face", col=W, k=14., kind=MATTE): [hull(flip([V(p) for p in pts], s), cell, col, kind, k) for s in (1, -1)]
hull([V(x, y, z) for x, y, z in ((-2.1, 4.5, .3), (2.1, 4.5, .3), (-2.3, 5.8, .3), (2.3, 5.8, .3), (-1.7, 4.5, .85), (1.7, 4.5, .85), (-1.6, 5.7, .95), (1.6, 5.7, .95), (0, 4.6, 1.05), (0, 5.8, 1.05))], "face", W * 1.05, MATTE, 14)      # the forehead
strip([V(-2.0, 5.55, 1.0), V(2.0, 5.55, 1.0), V(2.05, 6.15, .95), V(-2.05, 6.15, .95)], "goldband", 4); hull([V(0, 5.85, 1.05) + V(*d) for d in ((.34, 0, 0), (-.34, 0, 0), (0, .5, 0), (0, -.5, 0), (0, 0, .25), (0, 0, -.2))], "glow", W, GEM)
hull([V(x, y, z) for x, y, z in ((-.26, 4.6, .3), (.26, 4.6, .3), (-.24, 4.6, 1.12), (.24, 4.6, 1.12), (-.60, 2.85, .4), (.60, 2.85, .4), (-.58, 2.95, 1.15), (.58, 2.95, 1.15), (-.24, 2.90, 1.85), (.24, 2.90, 1.85), (-.20, 3.25, 1.88), (.20, 3.25, 1.88))], "face", W * 1.14, MATTE, 14)      # the nose
both(((.55, 2.5, .3), (.62, 2.6, .85), (.70, 3.35, .85), (2.15, 3.55, .55), (2.35, 2.9, .3), (2.2, 2.0, .3), (1.55, 2.95, 1.18), (1.35, 2.35, 1.05), (2.3, 3.75, .3), (.62, 3.45, .3)), col=W * 1.06)      # cheeks
both(((2.05, 1.2, .3), (2.75, 1.4, .3), (2.0, 4.9, .3), (2.75, 4.9, .3), (2.1, 1.4, .85), (2.6, 1.6, .75), (2.1, 4.9, .72), (2.6, 4.9, .65)), "beard", W * .92, 14)      # the hair at the temples
for s in (1, -1):                                                 # sockets and burning eyes
    quad([V(.34 * s - .0, 3.40, .42), V(1.98 * s, 3.40, .42), V(1.98 * s, 4.55, .42), V(.34 * s, 4.55, .42)] if s > 0 else [V(1.98 * s, 3.40, .42), V(.34 * s, 3.40, .42), V(.34 * s, 4.55, .42), V(1.98 * s, 4.55, .42)], fit("dark", [(0, 0), (12, 0), (12, 8), (0, 8)], (.5, .5)), W, MATTE); hull([V(1.16 * s, 3.95, .42) + V(math.cos(a) * .66, math.sin(a) * .36, 0) for a in np.linspace(0, T, 9)[:-1]] + [V(1.16 * s, 3.95, .42) + V(math.cos(a) * .40, math.sin(a) * .25, .30) for a in np.linspace(0, T, 7)[:-1]], "glow", V(1, .80, .32), GEM, 14); f = [V(1.10 * s, 3.95, .735) + V(x * s, y, 0) for x, y in ((0, -.22), (.13, 0), (0, .22), (-.13, 0))]; quad(f if s > 0 else f[::-1], fit("coal", [(0, 0), (4, 0), (4, 4), (0, 4)], (.5, .5)), V(.9, .4, .2), GEM)
quad([V(-1.35, 1.1, .40), V(1.35, 1.1, .40), V(1.35, 2.75, .40), V(-1.35, 2.75, .40)], fit("dark", [(0, 0), (12, 0), (12, 20), (0, 20)], (.5, .5)), W, MATTE); hull([V(math.cos(a) * r, 1.9 + math.sin(a) * r * .55, z) for a in np.linspace(0, T, 9)[:-1] for r, z in ((.95, .41), (.5, .52))], "glow", W * .95, GEM, 10)      # his throat
both(((.02, 2.95, .8), (.02, 2.90, 1.62), (.02, 2.42, 1.50), (.02, 2.4, .8), (1.0, 2.70, 1.45), (.95, 2.15, 1.35), (1.75, 2.15, 1.15), (1.6, 1.65, 1.0), (1.3, 2.3, .6), (2.45, 1.05, .8), (2.2, .95, .6)), "beard", W * 1.18, 14)      # the moustache
for s in (1, -1): x, y, w, h = AT["crack"]; quad([V(a * s, b, .37) for a, b in ((4.2, .2), (2.8, .2), (2.8, 5.6), (4.2, 5.6))][::1 if s < 0 else 1] if s < 0 else [V(a, b, .37) for a, b in ((2.8, .2), (4.2, .2), (4.2, 5.6), (2.8, 5.6))], [(x + .7, y + h - .7), (x + w * .5, y + h - .7), (x + w * .5, y + .7), (x + .7, y + .7)], V(1, .70, .22), GLOW)
done("face", .8, .5)
both(((.12, 4.18, .7), (.12, 4.62, .7), (.12, 4.18, 1.42), (.14, 4.60, 1.45), (1.35, 4.62, 1.40), (1.35, 5.05, 1.28), (2.35, 4.60, .75), (2.40, 4.95, .70), (2.2, 4.7, .3), (.12, 4.4, .3)), "beard", W * 1.25, 14); done("brows", .3, .8)
both(((.36, 3.50, .50), (.36, 4.42, .50), (1.96, 3.50, .46), (1.96, 4.42, .46), (.80, 3.52, .80), (1.55, 3.52, .80), (.80, 4.40, .84), (1.55, 4.40, .84)), "face", W * .96, 14); done("lids", .3, .8)
hull([V(x, y, z) for x, y, z in ((-.95, 2.42, .6), (.95, 2.42, .6), (-.70, 2.45, 1.28), (.70, 2.45, 1.28), (-.85, 2.08, 1.32), (.85, 2.08, 1.32), (-1.1, 2.05, .6), (1.1, 2.05, .6))], "face", W * 1.18, MATTE, 14)
for k, (x, w, y0, y1, z) in enumerate(((-1.75, .42, 1.9, .35, .62), (1.75, .42, 1.9, .35, .62), (-1.15, .46, 2.1, -.10, .90), (1.15, .46, 2.1, -.10, .90), (-.50, .44, 2.12, -.50, 1.18), (.50, .44, 2.12, -.50, 1.18), (0, .36, 2.0, -.95, 1.34))):
    hull([V(x + a * w, y0, z + b) for a, b in ((-1, -.35), (1, -.35), (.7, .12), (-.7, .12))] + [V(x * 1.02 + a * w * 1.05, mix(y0, y1, .45), z + b) for a, b in ((-1, -.35), (1, -.35), (.65, .26), (-.65, .26))] + [V(x * .80, y1, z + .05), V(x * .80 + .08, y1 + .1, z - .3)], "beard", W * (1.02 + .06 * (k % 3)), MATTE, 14)
done("jaw", .5, .6)

# ================================================================== TIDE PUSHBACK: a hand of shadow (the wrist at 0, it reaches along +y, its palm looks along +z), a drowned helmet, a border stone (2 long, gold let in)
limb([((0, -1.0, .05), .30), ((0, -.35, 0), .22), ((0, .05, 0), .19)], "shadow", W * 1.5, 6, METAL)
hull([V(x, y, z) for x, y, z in ((-.24, 0, .10), (.24, 0, .10), (-.24, 0, -.12), (.24, 0, -.12), (-.38, .52, .10), (.36, .55, .10), (-.36, .52, -.12), (.34, .55, -.12))], "shadow", W * 1.7, METAL, 20)
for i in range(4): x = -.30 + .20 * i; l = (.86, 1.0, .96, .78)[i]; f = (i - 1.5) * .16; limb([((x, .48, 0), .105), ((x + f * .8, .48 + .45 * l, -.05), .09), ((x + f * 1.4, .48 + .85 * l, .10), .07), ((x + f * 1.6, .48 + 1.12 * l, .38), .012)], "shadow", W * 1.9, 4, METAL)
limb([((.26, .14, .02), .11), ((.58, .44, .10), .09), ((.70, .74, .28), .012)], "shadow", W * 1.9, 4, METAL); done("hand", .3, .6)
loft([[V(x * w, y, z * d) for x, z in ((-1, -.5), (-.5, -1), (.5, -1), (1, -.5), (1, .45), (.40, 1.15), (-.40, 1.15), (-1, .45))] for w, d, y in ((.33, .34, -.35), (.36, .37, .05), (.35, .36, .32), (.20, .21, .56))], "iron", W * 1.9, METAL, 20); hull([V(x, y, z) for x in (-.045, .045) for y, z in ((.30, .42), (.62, .22), (.80, -.06), (.62, -.42), (.50, -.2))], "iron", W * 1.5, METAL)
for s in (1, -1): f = [V(.05 * s, .06, .432), V(.33 * s, .06, .24), V(.33 * s, .17, .24), V(.05 * s, .17, .432)]; quad(f if s > 0 else [f[i] for i in (1, 0, 3, 2)], fit("statue", [(0, 0), (6, 0), (6, 3), (0, 3)], (.4, .4)), V(.86, .62, 1.0) * 1.2, GEM)
strip([V(-.35, -.32, .37), V(.35, -.32, .37), V(.37, -.18, .40), V(-.37, -.18, .40)], "rivet", 2, W * 1.3); [spike((.34 * s, .30, 0), (.42 * s, .42, 0), .10, "horn", W * 1.8) for s in (1, -1)]; done("helm", .2, .8)
block(-.98, .98, -.4, .62, -.34, .34, "moss", "rock", course=.5); [strip([V(-.98 * s, .30, .355 * s), V(.98 * s, .30, .355 * s), V(.98 * s, .56, .355 * s), V(-.98 * s, .56, .355 * s)], "goldband", 4, W * 1.1) for s in (1, -1)]; hull([V(x, y, z) for x in (-.24, .24) for y, z in ((.55, -.30), (.55, .30), (1.12, -.16), (1.12, .16))], "stone", W * 1.1, MATTE, 14); hull([V(0, 1.28, 0) + V(*d) * .20 for d in ((1, 0, 0), (-1, 0, 0), (0, 1.3, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1))], "glow", W, GEM); done("border", .3, .7)

# ================================================================== KNEEL AND HOLD: the bastion, stone by stone. A pointed front (its edge at z 2.9), flanks beside him; every stone stands where it belongs, B0 upward. Then buttresses and merlons
PL = [(-2.75, -.7), (-2.45, 1.15), (0, 2.9), (2.45, 1.15), (2.75, -.7)]; HB = (-.3, .95, 1.95, 2.85); bat = lambda y: 1 - .11 * max(0, y); count = 0
def wallpt(i, f, y, deep): a, b = V(PL[i][0], 0, PL[i][1]), V(PL[i + 1][0], 0, PL[i + 1][1]); p = mix(a, b, f); c = V(0, 0, -.2); q = c + (p - c) * bat(y); inn = c + (p - c) * (.70 - .02 * y); return (inn if deep else q) + V(0, y, 0)
for lay in range(3):
    for i in range(4):
        cuts = (0, .5, 1) if (lay + i) % 2 == 0 else (0, .36, .72, 1); cuts = cuts if i in (1, 2) else (0, .55, 1) if lay != 1 else (0, 1)
        for f0, f1 in zip(cuts, cuts[1:]):
            e = .012; y0, y1 = HB[lay] + (e if lay else 0), HB[lay + 1] - e; a, b = f0 + e / 2, f1 - e / 2; p = lambda f, y, d: wallpt(i, f, y, d); cell = "moss" if (lay == 0 or R.rand() < .3) else "stone"; col = W * R.uniform(.92, 1.1)
            bond([p(a, y0, 0), p(b, y0, 0), p(b, y1, 0), p(a, y1, 0)], cell, .55, col); bond([p(b, y0, 1), p(a, y0, 1), p(a, y1, 1), p(b, y1, 1)], "stone", .55, col * .9); face([p(a, y0, 1), p(a, y0, 0), p(a, y1, 0), p(a, y1, 1)], "rock", col * .85, MATTE); face([p(b, y0, 0), p(b, y0, 1), p(b, y1, 1), p(b, y1, 0)], "rock", col * .85, MATTE); face([p(a, y1, 0), p(b, y1, 0), p(b, y1, 1), p(a, y1, 1)], "rock", col * 1.1, MATTE, 14)
            if lay == 1 and i in (1, 2):
                m = (a + b) / 2; w = .13 / np.linalg.norm(p(1, y0, 0) - p(0, y0, 0)); n = unit(np.cross(p(b, y0, 0) - p(a, y0, 0), p(a, y1, 0) - p(a, y0, 0))); q = lambda f, y, o: p(f, y, 0) + n * o; quad([q(m - w, y0 + .16, .012), q(m + w, y0 + .16, .012), q(m + w, y1 - .14, .012), q(m - w, y1 - .14, .012)], fit("dark", [(0, 0), (4, 0), (4, 12), (0, 12)], (.5, .5)), W, MATTE); w *= .42; quad([q(m - w, y0 + .20, .02), q(m + w, y0 + .20, .02), q(m + w, y1 - .18, .02), q(m - w, y1 - .18, .02)], fit("glow", [(0, 0), (3, 0), (3, 12), (0, 12)], (.5, .5)), W, GEM)
            done(f"b{count}", .3, .8); count += 1
print("stones of the bastion:", count)
for i, f in ((0, .5), (1, .0), (2, .0), (2, 1.), (3, .5)):          # buttresses, the middle one as the prow with an iron edge
    o = V(*wallpt(i, f, 0, 0)); o[1] = 0; n = unit(o * V(1, 0, 1) - V(0, 0, -.2)); t = V(-n[2], 0, n[0]) * -1; big = f == 0. and i == 2; w = .42 if big else .34
    pt = lambda s, r, y: o * bat(y) * V(1, 0, 1) + V(0, 0, -.2) * (1 - bat(y)) + n * r + t * s * w * (1 - .12 * y) + V(0, y, 0); hull([pt(s, r, y) for s in (1, -1) for r, y in ((-.2, -.3), (.85, -.3), (.62, .9), (.12, 2.35), (-.2, 2.35))], "stone", W * 1.06, MATTE, 13)
    if big: hull([pt(s * .3, r, y) for s in (1, -1) for r, y in ((.80, -.3), (.98, -.3), (.74, .9), (.22, 2.35), (.10, 2.35), (.55, .9))], "iron", W * 1.6, METAL, 14); spike(pt(0, .1, 2.35), (0, .55, .35), .16, "iron", W * 1.7)
    done(f"b{count}", .3, .7); count += 1
for i, f in ((0, .28), (0, .82), (1, .25), (1, .72), (2, .28), (2, .75), (3, .18), (3, .72)):
    ln = np.linalg.norm(wallpt(i, 1, 2.85, 0) - wallpt(i, 0, 2.85, 0)); w = .30 / ln; p = lambda f_, y, d: mix(wallpt(i, f_, 2.85, 0), wallpt(i, f_, 2.85, 1), 1.06 if d else -.10) + V(0, y, 0); hull([p(f + s * w, y, d) for s in (1, -1) for y in (0, .62) for d in (0, 1)], "stone", W * 1.1, MATTE, 14); strip([p(f - w, .10, 0) * V(1.004, 1, 1.004), p(f + w, .10, 0) * V(1.004, 1, 1.004), p(f + w, .32, 0) * V(1.004, 1, 1.004), p(f - w, .32, 0) * V(1.004, 1, 1.004)], "goldband", 1); done(f"b{count}", .3, .8); count += 1
BCOUNT = count

# ================================================================== SHADOW BREAKER: the beacon, 7.2 high to its rail; the fire basket over it (y 0 = its foot); three rags of shadow
drum([(2.10, -.6), (1.95, .55), (1.50, 1.6)], 8, ["moss", "stone"], .6); drum([(1.50, 1.6), (1.02, 5.7)], 8, "stone", .82); drum([(1.54, 1.55), (1.52, 1.83)], 8, "goldband"); drum([(1.24, 3.95), (1.22, 4.20)], 8, "rivet"); drum([(1.02, 5.7), (1.52, 6.25), (1.52, 6.75)], 8, ["rock", "stone"], .5, cap="rock"); drum([(1.57, 6.22), (1.57, 6.44)], 8, "goldband")
for j in range(8): a = T * j / 8; hull([V(math.cos(a + s * w) * r, y, -math.sin(a + s * w) * r) for s in (1, -1) for w, r in ((.23, 1.55), (.23, 1.22)) for y in (6.75, 7.22)], "stone", W * 1.05, MATTE, 12)
for a, y, r in ((90, 2.5, 1.30), (270, 2.5, 1.30), (0, 4.5, 1.08), (180, 4.5, 1.08)):
    with at(m=rot("y", a)): slit(0, y, r, .12, .95)
for j in range(6): g = np.random.RandomState(60 + j); a = T * (j + .3) / 6; c = V(math.cos(a) * 2.35, .05, math.sin(a) * 2.35); hull([c + V(x, y, z) * g.uniform(.6, 1.2, 3) for x in (-.5, .5) for y in (-.4, .55) for z in (-.5, .5)], "rock", W * .9, MATTE, 14)
done("beacon", .7, .55)
limb([((0, -.55, 0), .22), ((0, .10, 0), .16)], "iron", W * 1.4, 6, METAL)
for j in range(8): a = T * j / 8; c, s = math.cos(a), math.sin(a); limb([((c * .10, .06, s * .10), .07), ((c * .78, .22, s * .78), .075), ((c * 1.08, .95, s * 1.08), .07), ((c * 1.20, 1.55, s * 1.20), .06), ((c * 1.42, 1.95, s * 1.42), .015)], "iron", W * 1.7, 4, METAL)
drum([(1.07, .62), (1.12, .84)], 8, "rivet", turn=0); drum([(1.20, 1.36), (1.24, 1.60)], 8, "rivet", turn=0); [face([V(math.cos(T * (j + k) / 8) * r * .96, y, math.sin(T * (j + k) / 8) * r * .96) for k, y in ((1, y0), (0, y0), (0, y1), (1, y1))][::-1], "iron", W * .9, METAL) for r, y0, y1 in ((1.09, .62, .84), (1.21, 1.36, 1.60)) for j in range(8)]
hull([V(math.cos(a) * r, y, math.sin(a) * r) for a in np.linspace(0, T, 9)[:-1] for r, y in ((.60, .28), (.90, .75), (.55, 1.12))] + [V(.1, 1.3, 0)], "coal", W * 1.1, GEM, 14); done("basket", .3, .8)
for n in range(3):
    g = np.random.RandomState(70 + n); X, Y, w, h = AT["rag"]; N = 4; hw, hh = (.75, 1.25) if n < 2 else (.55, 1.55); c = [V(0, hh * (1 - 2 * i / N), .34 * math.sin(i * 1.5 + n * 2)) for i in range(N + 1)]
    for i in range(N): a, b = c[i + 1], c[i]; ka, kb = (V(hw, 0, .22 * math.sin(i + 1 + n)), V(hw, 0, .22 * math.sin(i + n))); v0, v1 = Y + h * (i + 1) / N, Y + h * i / N; quad([a - ka, a + ka, b + kb, b - kb], [(X + .6, v0 - .6 * (i == N - 1)), (X + w - .6, v0 - .6 * (i == N - 1)), (X + w - .6, v1 + .6 * (i == 0)), (X + .6, v1 + .6 * (i == 0))], W * 1.6, LEAF)
    done(f"rag{n}", .1, 1)

exec(TAIL.replace("kit_clock.blend", "bulwarkb_kit.blend").replace("ClockAModels", "BulwarkBModels").replace("The Clockwork Golem's solid things for its newer attacks, modelled in Blender: docs/owner/art/follower_rework/clockwork/kit/make_kit_clock.py writes this file.", "The solid things of nine newer attacks of the Last Bulwark, modelled in Blender: docs/owner/art/follower_rework/last_bulwark/kit/bulwarkb_kit.py writes this file."))
s = open(sys.argv[1], encoding="utf8").read(); i = s.rindex("}"); open(sys.argv[1], "w", encoding="utf8").write(s[:i] + "\n    /** The stones of the bastion from the ground up: walls, then five buttresses, then eight merlons. */\n    static final Props.Model[] BASTION = {" + ", ".join(f"B{k}" for k in range(BCOUNT)) + "};\n}\n")
