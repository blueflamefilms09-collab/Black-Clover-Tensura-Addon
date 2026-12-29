# The things themselves; make_kit.py runs this. Numbers are blocks.
PLACED = {}                                                    # only for the preview pictures: part -> (turn, joint)
ID = rot()
def out(p, away, mat, **k):
    """a face that looks towards `away`"""
    p = [V(x) for x in p]; n = np.cross(p[2] - p[0], p[3] - p[1]); quad(p if n @ V(away) > 0 else [p[1], p[0], p[3], p[2]], mat, k.get("kind", MATTE), k.get("col", W), k.get("plain", False), k.get("dens"), k.get("var", 0), k.get("size"))
def loft(rings, mat, sides=6, up=(0, 1, 0), turn=.5, caps=(1, 1), capmat=None, **k):
    """a round body through rings (centre, half width, half height); up = where the height of a ring looks"""
    C = [V(r[0]) for r in rings]; n = len(C); R = []
    for i, r in enumerate(rings):
        d = unit(C[min(i + 1, n - 1)] - C[max(i - 1, 0)]); x = unit(np.cross(V(up), d)); y = np.cross(d, x); R.append([C[i] + x * r[1] * math.cos(T * (j + turn) / sides) + y * r[2] * math.sin(T * (j + turn) / sides) for j in range(sides)])
    for i in range(n - 1):
        for j in range(sides):
            q = [R[i][j], R[i][(j + 1) % sides], R[i + 1][(j + 1) % sides], R[i + 1][j]]; m = mat[i] if isinstance(mat, (list, tuple)) else mat; out(q, sum(q) / 4 - (C[i] + C[i + 1]) / 2, m, var=j, **k)
    for g, c, d, on in ((R[0], C[0], C[0] - C[1], caps[0]), (R[-1], C[-1], C[-1] - C[-2], caps[1])):
        if on: [out([g[0], g[j], g[j + 1], g[min(j + 2, sides - 1)]], d, capmat or (mat[0] if isinstance(mat, (list, tuple)) else mat), **k) for j in range(1, sides - 1, 2)]
def disc(c, axis, r, mat, sides=8, r0=0., turn=.5, **k):
    """a round face, or a flat ring from r0 to r"""
    c, a = V(c), unit(axis); x = unit(np.cross(a, V(.2, .9, .3) if abs(a[1]) < .9 else V(1, 0, 0))); y = np.cross(a, x); g = [(x * math.cos(T * (i + turn) / sides) + y * math.sin(T * (i + turn) / sides)) for i in range(sides)]
    if r0: [out([c + g[j] * r0, c + g[(j + 1) % sides] * r0, c + g[(j + 1) % sides] * r, c + g[j] * r], a, mat, **k) for j in range(sides)]
    else: [out([c + g[0] * r, c + g[j] * r, c + g[j + 1] * r, c + g[min(j + 2, sides - 1)] * r], a, mat, **k) for j in range(1, sides - 1, 2)]
def lathe(prof, mat, sides=12, turn=0., ribs=None, **k):
    """turned round the y axis: prof = (radius, height); mat one or one per step; ribs(j) scales the radius of a corner"""
    f = ribs or (lambda j: 1.); P = lambda r, y, j: V(math.sin(T * (j + turn) / sides) * r * f(j % sides), y, math.cos(T * (j + turn) / sides) * r * f(j % sides))
    for i, (a, b) in enumerate(zip(prof, prof[1:])):
        m = mat[i] if isinstance(mat, (list, tuple)) else mat; s = V(b[1] - a[1], a[0] - b[0])
        for j in range(sides): c = T * (j + .5 + turn) / sides; w = V(math.sin(c) * s[0], s[1], math.cos(c) * s[0]); out([P(a[0], a[1], j), P(a[0], a[1], j + 1), P(b[0], b[1], j + 1), P(b[0], b[1], j)], w, m, var=j, **k)
def blade(a, b, w0, w1, thick, side, mat, bend=(0, 0, 0), n=2, kind=MATTE, tip=0., **k):
    """a leaf of beaten metal from a to b: ridge on both faces, width along `side`; tip = how wide it ends"""
    a, b, bend, s = V(a), V(b), V(bend), unit(side); at = lambda t: a + (b - a) * t + bend * t * t; W_ = lambda t: mix(w0, w1, min(1, t * 2)) if t < .5 else mix(w1, tip, (t - .5) * 2)
    for i in range(n):
        t, u = i / n, (i + 1) / n; p, q = at(t), at(u); d = unit(q - p); o = unit(np.cross(d, s)); ta, tb = thick * (1 - .8 * t), thick * (1 - .8 * u) if u < 1 else .004
        for g in (1, -1):
            for h in (1, -1): out([p + s * h * W_(t), p + o * g * ta, q + o * g * tb, q + s * h * W_(u)], o * g + s * h * .3, mat, kind=kind, var=h > 0, **k)

# ================================================================== a knight of the disc: beaten gold, white helm, red cape. Origin between his feet; joints: sword arm (-.40,1.42,0), shield arm (.40,1.42,0), legs (+-.17,.80,0)
DENS = 17.
part = 0
cube((0, 1.20, 0), (.64, .56, .42), "gold", taper=1., kind=METAL, skip="d"); cube((0, .82, 0), (.56, .26, .38), "white", front="coat", skip="ud"); cube((0, .56, .175), (.34, .44, .07), "coat", skip="b", plain=True)
cube((0, 1.70, .02), (.38, .42, .42), "white", front="bars", skip="d"); cube((0, 1.955, -.02), (.10, .12, .50), "gold", skip="d", plain=True, kind=METAL); blade((0, 2.0, .16), (0, 2.12, -.52), .07, .14, .05, (0, 1, .2), "red", bend=(0, -.22, -.10))
for s in (1, -1): cube((s * .43, 1.47, 0), (.34, .20, .46), "gold", rot(0, 0, s * -16), kind=METAL, plain=True, skip="d")
q = [(-.30, 1.44, -.24), (.30, 1.44, -.24), (.40, .40, -.52), (-.40, .40, -.52)]; out(q, (0, .2, -1), "red"); out(q, (0, -.2, 1), "leather")
part = 1                                                       # the sword arm hangs down, the blade goes on in its line
cube((0, -.26, 0), (.20, .56, .22), "gold", kind=METAL, skip="u"); cube((0, -.58, 0), (.24, .20, .26), "deep", plain=True); cube((0, -.74, 0), (.10, .08, .56), "deep", plain=True, skip="b"); spike((0, -.76, 0), (0, -1.55, 0), .125, .10, "ivory", GEM, sides=4, flat=1, turn=0); spike((0, -1.55, 0), (0, -1.92, 0), .10, .01, "ivory", GEM, sides=4, turn=0)
part = 2; cube((0, -.26, 0), (.20, .56, .22), "gold", kind=METAL, skip="u"); D_ = [(-.30, .30, .20), (.30, .30, .20), (.30, -.18, .20), (0, -.62, .14), (-.30, -.18, .20)]
S_ = lambda x, y, z: V(x + .08, y - .34, z); out([S_(-.31, .26, .19), S_(.31, .26, .19), S_(.31, -.20, .19), S_(-.31, -.20, .19)], (0, 0, 1), "sunface"); out([S_(-.31, -.20, .19), S_(.31, -.20, .19), S_(.03, -.62, .17), S_(-.03, -.62, .17)], (0, 0, 1), "red"); out([S_(-.31, .26, .12), S_(.31, .26, .12), S_(.31, -.20, .12), S_(-.31, -.20, .12)], (0, 0, -1), "wood", plain=True); out([S_(-.31, .26, .19), S_(-.31, .26, .12), S_(.31, .26, .12), S_(.31, .26, .19)], (0, 1, 0), "gold", plain=True); [out([S_(s * .31, .26, .19), S_(s * .31, .26, .12), S_(s * .31, -.20, .12), S_(s * .31, -.20, .19)], (s, 0, 0), "gold", plain=True) for s in (1, -1)]
part = 3; cube((0, -.20, 0), (.25, .44, .28), "gold", kind=METAL, skip="u"); cube((0, -.56, .0), (.22, .36, .26), "deep", kind=METAL, skip="ud", plain=True); cube((0, -.72, .06), (.25, .18, .42), "gold", kind=METAL, plain=True)
done("knight", .8, .6); PLACED["knight"] = {1: (rot(-165, 0, 6), V(-.42, 1.44, 0)), 2: (rot(-18), V(.42, 1.44, 0)), 3: (ID, V(.17, .80, 0))}

# ================================================================== the sun disc: one twelfth of it (its ray looks along +z) and the hub
DENS = 10.
part = 0; a = math.radians(15); P = lambda r, y, s: V(math.sin(a) * r * s, y, math.cos(a) * r)
out([P(1.9, .30, -1), P(1.9, .30, 1), P(3.5, .44, 1), P(3.5, .44, -1)], (0, 1, 0), "gold", kind=METAL); out([P(3.5, .44, -1), P(3.5, .44, 1), P(5.1, .30, 1), P(5.1, .30, -1)], (0, 1, 0), "rays", kind=METAL); out([P(5.1, .30, -1), P(5.1, .30, 1), P(5.25, -.16, 1), P(5.25, -.16, -1)], (0, .2, 1), "wreath"); out([P(5.25, -.16, -1), P(5.25, -.16, 1), P(4.7, -.55, 1), P(4.7, -.55, -1)], (0, -1, 1), "deep")
spike((0, .02, 5.0), (0, .16, 6.7), .80, .02, "fire", flat=.26, turn=0)
part = 1; lathe([(1.95, .26), (1.55, .52), (.95, .52)], ["deep", "gold"], 12, kind=METAL); quad([(-1.02, .53, 1.02), (1.02, .53, 1.02), (1.02, .53, -1.02), (-1.02, .53, -1.02)], "medal", METAL, size=(40, 40))
done("sundisc", 1., .75)

# ================================================================== a sun horse: white and gold, mane and tail of fire. It looks along +z; joints: neck (0,1.62,.60), forelegs (+-.17,1.22,.58), hind legs (+-.18,1.24,-.62), tail (0,1.66,-.86); a leg is .60 + .62 long
DENS = 13.
part = 0
loft([((0, 1.46, -.94), .16, .20), ((0, 1.46, -.72), .33, .37), ((0, 1.42, -.20), .33, .36), ((0, 1.42, .32), .33, .38), ((0, 1.50, .66), .29, .36), ((0, 1.56, .84), .14, .20)], "horse", 8, turn=.5)
loft([((0, 1.425, .10), .355, .395), ((0, 1.425, .34), .365, .41)], "gold", 8, turn=.5, caps=(0, 0), kind=METAL); loft([((0, 1.44, -.42), .36, .395), ((0, 1.425, -.02), .36, .39)], "wreath", 8, turn=.5, caps=(0, 0))
spike((0, 1.80, .22), (0, 2.02, .22), .07, .10, "gold", METAL, sides=4, cap=True)
part = 1
loft([((0, -.20, -.06), .20, .36), ((0, .22, .24), .17, .30), ((0, .58, .40), .135, .225), ((0, .76, .43), .115, .17)], "horse", 6, up=(0, .5, -1), caps=(0, 1))
loft([((0, .74, .28), .11, .13), ((0, .72, .47), .155, .205), ((0, .52, .80), .12, .15), ((0, .36, 1.04), .115, .135)], "horse", 6, up=(0, 1, .7), turn=0, capmat="ivory")
for s in (1, -1): cube((s * .135, .72, .55), (.03, .14, .17), "horse", rot(32), side="horseeye", plain=True, skip="fb"); spike((s * .08, .84, .36), (s * .12, 1.10, .36), .065, .01, "horse", FINE, sides=4)
loft([((0, .63, .63), .135, .165), ((0, .58, .72), .125, .155)], "gold", 6, up=(0, 1, .7), turn=0, caps=(0, 0), kind=METAL); cube((0, .90, .52), (.10, .12, .04), "red", rot(35), plain=True)
part = 2                                                       # the mane: tongues of gold fire that stand up along the neck and lean back
for i, (y, z, l) in enumerate(((.96, .36, .46), (.84, .20, .62), (.62, .06, .70), (.38, -.10, .66), (.14, -.26, .54))): blade((0, y - .08, z + .10), (0, y + l * .46, z - l * .62), .11, .17, .05, (0, .85, .5), "fire", bend=(0, .16, -.10), kind=GEM)
part = 3; loft([((0, .10, 0), .13, .19), ((0, -.24, .02), .105, .14), ((0, -.60, 0), .075, .085)], "horse", 5, up=(0, 0, 1), caps=(0, 0))
part = 4; loft([((0, .03, 0), .085, .095), ((0, -.40, 0), .055, .062)], "horse", 5, up=(0, 0, 1), caps=(0, 0)); loft([((0, -.34, 0), .085, .09), ((0, -.46, .02), .08, .085), ((0, -.62, .05), .105, .125)], ["gold", "deep"], 5, up=(0, 0, 1), caps=(0, 1), kind=METAL)
part = 5; loft([((0, .16, .04), .17, .28), ((0, -.22, .04), .12, .19), ((0, -.60, -.10), .075, .09)], "horse", 5, up=(0, 0, 1), caps=(0, 0))
part = 6; loft([((0, .05, -.02), .085, .11), ((0, -.40, .02), .055, .062)], "horse", 5, up=(0, 0, 1), caps=(0, 0)); loft([((0, -.34, .02), .085, .09), ((0, -.46, .04), .08, .085), ((0, -.62, .07), .105, .125)], ["gold", "deep"], 5, up=(0, 0, 1), caps=(0, 1), kind=METAL)
part = 7
for x, y, l in ((0, .02, 1.0), (.09, -.06, .82), (-.09, -.12, .74)): blade((x * .4, y, .04), (x * 1.6, y - .34 * l, -.95 * l), .06, .16, .05, (0, .9, -.4), "fire", bend=(0, .12, -.1), kind=GEM)
done("horse", .8, .62); PLACED["horse"] = {1: (rot(8), V(0, 1.62, .60)), 2: (rot(8), V(0, 1.62, .60)), 3: (rot(-40), V(.17, 1.22, .58)), 4: (rot(30), V(.17, 1.22, .58) + rot(-40) @ V(0, -.6, 0)), 5: (rot(30), V(.18, 1.24, -.62)), 6: (rot(50), V(.18, 1.24, -.62) + rot(30) @ V(0, -.6, 0)), 7: (ID, V(0, 1.66, -.86))}

# ================================================================== the chariot: a red shell with a gold sun before it; axle at (0,.62,0), the pole runs forward to the horses. Its wheel turns round the x axis
DENS = 14.
part = 0; cube((0, .66, .02), (1.02, .10, 1.10), "wood", skip="")
N = 7; ang = [math.radians(-105 + 210 * i / N) for i in range(N + 1)]; Q_ = lambda a, y, r: V(math.sin(a) * .56 * r, y, math.cos(a) * .62 * r + .02)
for i in range(N):
    a, b = ang[i], ang[i + 1]; h = lambda t: 1.62 - .42 * (abs(t) / math.radians(105)) ** 2; m = math.sin((a + b) / 2), 0, math.cos((a + b) / 2)
    out([Q_(a, .70, 1), Q_(b, .70, 1), Q_(b, h(b), 1.12), Q_(a, h(a), 1.12)], m, "red" if i != 3 else "sunface"); out([Q_(a, .70, .92), Q_(b, .70, .92), Q_(b, h(b), 1.04), Q_(a, h(a), 1.04)], -V(m), "leather"); out([Q_(a, h(a), 1.17), Q_(b, h(b), 1.17), Q_(b, h(b) + .03, 1.0), Q_(a, h(a) + .03, 1.0)], (0, 1, 0), "gold", kind=METAL, plain=True); out([Q_(a, h(a) - .10, 1.15), Q_(b, h(b) - .10, 1.15), Q_(b, h(b), 1.17), Q_(a, h(a), 1.17)], m, "gold", kind=METAL, plain=True); out([Q_(a, .62, 1.05), Q_(b, .62, 1.05), Q_(b, .76, 1.05), Q_(a, .76, 1.05)], m, "gold", kind=METAL, plain=True)
spike((0, .64, .55), (0, 1.36, 2.55), .06, .05, "gold", METAL, sides=5, bend=(0, -.16, 0), n=3); cube((0, 1.44, 2.5), (1.5, .10, .12), "gold", kind=METAL); spike((-.72, .62, 0), (.72, .62, 0), .07, .07, "deep", METAL, sides=5)
for i in range(5): a = math.radians(-60 + 30 * i); blade((math.sin(a) * .2, 1.60 + .1 * math.cos(a), .70), (math.sin(a) * .62, 1.62 + .52 * math.cos(a), .70), .07, .07, .035, (math.cos(a), -math.sin(a), 0), "fire", n=1, kind=GEM)
part = 1; N = 12
for i in range(N):
    a, b = T * i / N, T * (i + 1) / N; R_ = lambda t, r, x: V(x, math.cos(t) * r, math.sin(t) * r); m = R_((a + b) / 2, 1, 0)
    out([R_(a, .62, -.07), R_(a, .62, .07), R_(b, .62, .07), R_(b, .62, -.07)], m, "deep", kind=METAL, plain=True); out([R_(a, .48, -.07), R_(a, .48, .07), R_(b, .48, .07), R_(b, .48, -.07)], -m, "deep", plain=True); [out([R_(a, .62, x), R_(b, .62, x), R_(b, .48, x), R_(a, .48, x)], (x, 0, 0), "gold", kind=METAL, plain=True) for x in (.07, -.07)]
spike((-.12, 0, 0), (.12, 0, 0), .15, .15, "gold", METAL, sides=6, cap=True)
for i in range(8): a = T * i / 8; blade((0, math.cos(a) * .1, math.sin(a) * .1), (0, math.cos(a) * .52, math.sin(a) * .52), .09, .06, .035, (0, -math.sin(a), math.cos(a)), "fire", n=1, tip=.02)
done("chariot", .9, .6); PLACED["chariot"] = {1: (ID, V(.66, .62, 0))}

# ================================================================== the Solar Crown, one block in radius: red enamel between gold, twelve rays; and a small one of the same make
DENS = 26.
part = 0; lathe([(1.0, 0), (1.06, .10), (1.02, .16), (1.04, .42), (1.10, .48), (1.06, .56), (.98, .54)], ["gold", "gold", "wreath", "gold", "gold", "gold"], 12, turn=.5, kind=METAL); lathe([(.96, .54), (.94, .02), (1.0, 0)], ["leather", "deep"], 12, turn=.5)
for i in range(12):
    a = T * i / 12; d = V(math.sin(a), 0, math.cos(a)); s = V(math.cos(a), 0, -math.sin(a)); tall = i % 2 == 0; h = 1.18 if tall else .62
    blade(d * 1.02 + V(0, .50, 0), d * (1.20 if tall else 1.12) + V(0, .50 + h, 0), .19 if tall else .12, .13 if tall else .10, .07, s, "gold" if tall else "fire", kind=METAL if tall else GEM, n=2, plain=not tall)
    if tall: b = d * 1.06 + V(0, .86, 0); [out([b + s * g * .10, b + V(0, -.16, 0), b + d * .09, b + V(0, .20, 0)], d + s * g, "red", kind=GEM, plain=True) for g in (1, -1)]
part = 1; lathe([(1.0, 0), (1.05, .5)], "wreath", 8, turn=.5, kind=METAL); lathe([(1.0, .5), (.95, 0)], "leather", 8, turn=.5, plain=True)
for i in range(8): a = T * i / 8; d = V(math.sin(a), 0, math.cos(a)); s = V(math.cos(a), 0, -math.sin(a)); h = 1.1 if i % 2 == 0 else .6; b, u = d * 1.03 + V(0, .5, 0), d * 1.14 + V(0, .5 + h, 0); out([b - s * .24, b + s * .24, u, u], d, "fire", kind=LEAF)
done("crown", .9, .6)

# ================================================================== the crescent of the cleave: five and a half blocks high, stands on its point like a sail, the bright edge looks along +z; a wedge like an axe blade
DENS = 7.
N = 12; ph = lambda i: math.radians(-76 + 152 * i / N); wide = lambda i: 1.55 * math.cos(math.radians(-90 + 180 * i / N)) ** .75 if 0 < i < N else .02
O_ = lambda i: V(0, 2.75 + 2.85 * math.sin(ph(i)), 2.85 * math.cos(ph(i)) - 1.9); I_ = lambda i, s: O_(i) - V(0, math.sin(ph(i)) * .75, math.cos(ph(i))) * wide(i) + V(s * .20 * wide(i), 0, 0)
for i in range(N):
    quad([I_(i, -1), O_(i), O_(i + 1), I_(i + 1, -1)], "crescent", GEM, size=(24, 12)); quad([I_(i + 1, 1), O_(i + 1), O_(i), I_(i, 1)], "crescent", GEM, size=(24, 12)); quad([I_(i, 1), I_(i, -1), I_(i + 1, -1), I_(i + 1, 1)], "orange", GEM, plain=True)
done("crescent", .4, .9)

# ================================================================== the sun lion: head and breastplate of beaten gold; it looks along +z, the middle of its head is the origin. Joints: jaw (0,-.24,.20); the two rows of the mane turn round the z axis
DENS = 13.
part = 0
loft([((0, .06, -.52), .50, .52), ((0, .10, -.10), .60, .60), ((0, .08, .26), .54, .52), ((0, .02, .50), .38, .36)], "gold", 8, kind=METAL)
loft([((0, -.02, .40), .36, .25), ((0, -.03, .78), .33, .22), ((0, -.04, 1.02), .24, .15)], "gold", 6, turn=0, kind=METAL); cube((0, .12, 1.0), (.26, .15, .14), "deep", rot(20), plain=True, taper=.8)
loft([((0, .34, .42), .10, .09), ((0, .24, .72), .12, .08), ((0, .16, .96), .10, .05)], "deep", 4, kind=METAL)
for s in (1, -1):
    blade((s * .10, .30, .60), (s * .46, .50, .34), .09, .10, .07, (0, .6, .8), "deep", kind=METAL, n=1, plain=True); cube((s * .27, .24, .55), (.19, .13, .10), "eye", rot(-8, s * 30), front="eye", kind=GEM, plain=True)
    blade((s * .36, .48, -.02), (s * .58, .92, -.10), .17, .15, .06, (s * .7, -.2, .7), "gold", kind=METAL, plain=True); spike((s * .20, -.14, .86), (s * .19, -.44, .90), .065, .01, "ivory", GEM)
    for x, z in ((.08, .95), (.30, .66), (.31, .50)): spike((s * x, -.16, z), (s * x, -.28, z), .04, .012, "ivory", GEM | FINE)
loft([((0, -.45, -.30), .52, .40), ((0, -.86, -.12), .84, .56), ((0, -1.36, -.10), .78, .54), ((0, -1.86, -.22), .46, .36)], ["white", "white", "wreath"], 8, up=(0, 0, 1), kind=METAL)
quad([(-.40, -1.42, .455), (.40, -1.42, .455), (.40, -.74, .475), (-.40, -.74, .475)], "medal", METAL, size=(20, 18))
for s in (1, -1): loft([((s * .66, -.62, -.16), .30, .30), ((s * .94, -.80, -.16), .32, .34), ((s * 1.10, -1.08, -.16), .20, .24)], "wreath", 6, kind=METAL)
part = 1
loft([((0, -.02, .02), .30, .13), ((0, -.10, .40), .28, .11), ((0, -.10, .70), .20, .08)], "gold", 6, turn=0, kind=METAL); cube((0, .03, .38), (.26, .05, .56), "red", rot(4), plain=True, kind=GEM); blade((0, -.14, .56), (0, -.46, .52), .16, .13, .07, (1, 0, 0), "fire", kind=GEM)
for s in (1, -1): spike((s * .16, .0, .62), (s * .15, .26, .64), .055, .01, "ivory", GEM); spike((s * .24, .0, .40), (s * .24, .12, .40), .04, .012, "ivory", GEM | FINE)
for p, n, r0, l, z0, z1, w, m, k in ((2, 13, .46, .62, .12, -.18, .19, "gold", METAL), (3, 15, .50, 1.02, -.12, -.62, .24, "fire", GEM)):
    part = p
    for i in range(n):
        a = T * (i + (.5 if p == 3 else 0)) / n; d = V(math.sin(a), math.cos(a), 0); q = l * (1 + .16 * math.sin(i * 2.6)) * (1.18 if d[1] < -.3 else 1); c = V(0, .06, 0); blade(c + d * r0 + V(0, 0, z0), c + d * (r0 + q) + V(0, 0, z1), w * .8, w, .07, (d[1], -d[0], .25), m if i % 3 or p == 3 else "orange", bend=(d[1] * .16, -d[0] * .16, .10), kind=k)
done("lion", .7, .6); PLACED["lion"] = {1: (rot(32), V(0, -.24, .20))}

# ================================================================== a jousting lance along +z: striped shaft, sun vamplate, grip, butt; the pennant (part 1) hangs at (0,-.08,2.35) and turns round y
DENS = 12.
part = 0; loft([((0, 0, .26), .19, .19), ((0, 0, 1.2), .155, .155), ((0, 0, 2.2), .11, .11), ((0, 0, 3.05), .07, .07)], "stripes", 6, caps=(0, 0)); spike((0, 0, 3.0), (0, 0, 3.55), .12, .01, "gold", METAL, sides=6); loft([((0, 0, 2.95), .13, .13), ((0, 0, 3.07), .13, .13)], "deep", 6, kind=METAL, plain=True)
loft([((0, 0, .06), .13, .13), ((0, 0, .18), .42, .42), ((0, 0, .28), .46, .46), ((0, 0, .34), .20, .20)], ["deep", "gold", "gold"], 10, caps=(0, 0), kind=METAL)
for i in range(10): a = T * (i + .5) / 10; d = V(math.sin(a), math.cos(a), 0); blade(d * .40 + V(0, 0, .26), d * (.86 if i % 2 else .70) + V(0, 0, .34), .11, .08, .04, (d[1], -d[0], 0), "fire", kind=GEM, n=1)
loft([((0, 0, .10), .075, .075), ((0, 0, -.62), .075, .075)], "red", 6, caps=(0, 0), plain=True); loft([((0, 0, -.58), .11, .11), ((0, 0, -.80), .15, .15), ((0, 0, -1.02), .09, .09)], "gold", 6, kind=METAL, plain=True)
part = 1; w_ = lambda i: V(.11 * math.sin(i * 1.5), 0, -.42 * i)
for i, (a, b) in enumerate((((.34, .30)), (.30, .26), (.26, .22))): p, q = w_(i), w_(i + 1); quad([p + V(0, -a * 1.5, 0), q + V(0, -b * 1.5 - .06, 0), q + V(0, -.03, 0), p], "orange" if i != 1 else "sunface", LEAF)
for s in (0, 1): p, q = w_(3), w_(4); quad([p + V(0, -.20 - .19 * s + .02, 0), q + V(0, -.12 - .30 * s, 0), q + V(0, -.12 - .30 * s, 0), p + V(0, -.02 - .19 * s, 0)], "orange", LEAF)
done("lance", .5, .7); PLACED["lance"] = {1: (rot(0, 18), V(0, -.08, 2.35))}

# ================================================================== the column of the smite: 0 base, 1 lower shaft, 2 upper shaft, 3 capital of acanthus leaves with flames; seven blocks
DENS = 9.
part = 0; cube((0, .20, 0), (3.1, .40, 3.1), "gold", kind=METAL, top="deep"); lathe([(1.42, .40), (1.52, .52), (1.52, .68), (1.38, .80), (1.16, .84), (1.12, .98), (1.26, 1.06), (1.24, 1.20), (1.04, 1.30)], ["gold", "wreath", "gold", "deep", "deep", "gold", "gold", "deep"], 12, kind=METAL)
FL = lambda j: 1. if j % 2 == 0 else .90
part = 1; lathe([(1.06, 1.26), (1.02, 3.20)], "flute", 16, ribs=FL, kind=METAL, size=(8, 28))
part = 2; lathe([(1.02, 3.20), (.92, 5.10)], "flute", 16, ribs=FL, kind=METAL, size=(8, 28)); lathe([(.96, 5.06), (1.08, 5.14), (1.08, 5.24), (.94, 5.32)], "deep", 12, kind=METAL, plain=True)
part = 3; lathe([(.92, 5.30), (.94, 5.80), (1.22, 6.35), (1.52, 6.55)], ["orange", "orange", "gold"], 12, kind=METAL); lathe([(1.52, 6.55), (1.56, 6.78), (1.20, 6.80)], ["wreath", "gold"], 12, kind=METAL)
for row, n, y, l, r, w in ((0, 8, 5.32, .86, .98, .27), (1, 8, 5.62, 1.02, 1.08, .25)):
    for i in range(n): a = T * (i + .5 * row) / n; d = V(math.sin(a), 0, math.cos(a)); blade(d * r + V(0, y, 0), d * (r + .30) + V(0, y + l * 1.15, 0), w, w * 1.05, .06, (d[2], 0, -d[0]), "gold" if row else "deep", bend=d * .34 + V(0, -.42, 0), n=3, kind=METAL, tip=.06)
for i in range(9): a = T * i / 9; d = V(math.sin(a), 0, math.cos(a)); h = 1.5 if i % 2 else 1.05; blade(d * .95 + V(0, 6.72, 0), d * 1.28 + V(0, 6.72 + h, 0), .30, .30, .10, (d[2], 0, -d[0]), "fire", bend=(d[2] * .22, 0, -d[0] * .22), kind=GEM)
spike((0, 6.7, 0), (0, 8.7, 0), .60, .04, "fire", GEM, sides=6, bend=(.18, 0, .1), n=3)
done("column", 1., .6)

# ================================================================== the eye of the flare, faces +z: 0 one of its eight golden leaves (lies closed, its hinge at (0,1,0)), 1 the dark disc in its gold rim
DENS = 18.
part = 0; L_ = [(0, 1.02), (.40, .93), (.72, .72), (.40, .34), (-.03, -.06), (-.02, .42)]
for s, z in ((1, .05), (-1, -.02)): g = lambda i: V(*L_[i], z + (.05 * s if i in (2, 5) else 0)); out([g(0), g(5), g(2), g(1)], (0, 0, s), "gold" if s > 0 else "deep", kind=METAL); out([g(5), g(4), g(3), g(2)], (0, 0, s), "fire" if s > 0 else "deep", kind=METAL)
part = 1; loft([((0, 0, -.10), .96, .96), ((0, 0, -.02), .98, .98)], "deep", 16, caps=(1, 0), kind=METAL, capmat="deep", plain=True); disc((0, 0, -.01), (0, 0, 1), .985, "black", 16, plain=True); loft([((0, 0, -.12), 1.12, 1.12), ((0, 0, .10), 1.12, 1.12)], "gold", 16, caps=(0, 0), kind=METAL, plain=True); disc((0, 0, .10), (0, 0, 1), 1.12, "gold", 16, r0=.93, kind=METAL); disc((0, 0, -.12), (0, 0, -1), 1.12, "gold", 16, r0=.93, kind=METAL)
for i in range(16): a = T * i / 16; d = V(math.sin(a), math.cos(a), 0); blade(d * 1.10, d * (1.62 if i % 2 == 0 else 1.36), .13, .10, .06, (d[1], -d[0], 0), "fire" if i % 2 else "gold", n=1, kind=GEM if i % 2 else METAL)
done("iris", .5, .65); PLACED["iris"] = {}

# ================================================================== the herald rooster, feet at the origin, looks along +z. Joints: 1 neck and head (0,1.18,.30), 2 lower beak (in the head: (0,.80,.30)), 3 wing (.32,1.18,.12), 4 tail (0,1.12,-.42); 5 top of the standard with its bar, 6 one block of the pole
DENS = 15.
part = 0; loft([((0, 1.06, -.56), .16, .20), ((0, .96, -.26), .34, .38), ((0, .92, .08), .38, .44), ((0, 1.10, .36), .27, .34), ((0, 1.26, .48), .16, .20)], "feathers", 8, kind=METAL)
for s in (1, -1):
    loft([((s * .17, .74, -.02), .15, .19), ((s * .17, .42, .02), .075, .09)], "redfeathers", 5, up=(0, 0, 1), caps=(0, 0)); spike((s * .17, .46, .02), (s * .17, .05, .02), .045, .04, "gold", METAL, sides=4); spike((s * .17, .24, 0), (s * .19, .36, -.24), .035, .005, "ivory", METAL)
    for a in (-32, 0, 32): d = V(math.sin(math.radians(a)), 0, math.cos(math.radians(a))); spike(V(s * .17, .05, .02), V(s * .17, .02, .02) + d * .30, .04, .012, "gold", METAL)
part = 1; loft([((0, -.14, -.04), .28, .32), ((0, .20, .06), .23, .26), ((0, .54, .16), .155, .18), ((0, .72, .20), .14, .16)], ["redfeathers", "redfeathers", "feathers"], 8, up=(0, .3, -1), caps=(0, 0)); loft([((0, .86, .02), .10, .12), ((0, .84, .20), .16, .185), ((0, .82, .36), .10, .12)], "gold", 6, kind=METAL)
loft([((0, .84, .34), .085, .06), ((0, .83, .50), .05, .04), ((0, .78, .66), .012, .012)], "ivory", 4, kind=METAL, plain=True)
for i, (z, h) in enumerate(((.38, .20), (.26, .32), (.12, .36), (-.02, .28))): blade((0, .96, z), (0, .98 + h, z - .10), .085, .085, .045, (0, 0, 1), "red", kind=GEM, n=1, plain=True)
for s in (1, -1): cube((s * .145, .88, .25), (.03, .07, .07), "eye", rot(0, 0), side="eye", kind=GEM, plain=True); blade((s * .06, .74, .32), (s * .08, .48, .34), .06, .08, .03, (0, 0, 1), "red", kind=GEM, n=1, plain=True)
part = 2; loft([((0, 0, .0), .07, .035), ((0, -.02, .22), .015, .015)], "deep", 4, kind=METAL, plain=True)
part = 3; loft([((0, .06, .06), .10, .20), ((.42, .14, .04), .09, .22), ((.86, .08, .0), .05, .14)], "redfeathers", 5, kind=METAL)
for i in range(6): a = math.radians(4 + 15 * i); l = 1.22 - .09 * i; r = V(.86 - .15 * i, .08, -.02 - .02 * i); blade(r, r + V(math.cos(a) * l * .75, -.06, -math.sin(a) * l - .1), .12, .15, .03, (math.sin(a), 0, math.cos(a)), "fire" if i % 2 else "gold", kind=METAL, n=2, tip=.05)
part = 4
for i, (x, y, l, u, m) in enumerate(((0, .10, 1.15, 1.35, "gold"), (.12, .06, 1.10, 1.08, "fire"), (-.12, .06, 1.10, 1.08, "fire"), (.20, -.02, 1.0, .74, "deep"), (-.20, -.02, 1.0, .74, "deep"), (.10, -.12, .85, .36, "gold"), (-.10, -.12, .85, .36, "gold"))):
    last = V(x * .5, y, 0); C_ = [last + V(x * 1.2 * k, u * math.sin(k * 2.5) * .82, -l * (1 - math.cos(k * 1.9)) * .78 - .25 * k) for k in (0, .28, .55, .8, 1.)]; W_ = (.09, .15, .16, .12, .02)
    for j in range(4):
        p, q = C_[j], C_[j + 1]; d = unit(q - p); o = unit(np.cross(d, V(1, 0, 0))); [out([p + o * W_[j] * h, p + V(g * .035, 0, 0), q + V(g * .03, 0, 0), q + o * W_[j + 1] * h], V(g, 0, 0) + o * h * .3, m, kind=METAL if m != "fire" else GEM) for g in (1, -1) for h in (1, -1)]
part = 5; cube((0, -.06, 0), (.34, .12, .34), "gold", kind=METAL, plain=True); spike((-1.25, -.20, 0), (1.25, -.20, 0), .07, .07, "wood", MATTE, sides=5); spike((0, -.42, 0), (0, -.10, 0), .12, .12, "deep", METAL, sides=6)
for s in (1, -1): spike((s * 1.22, -.20, 0), (s * 1.34, -.20, 0), .11, .11, "gold", METAL, sides=6, cap=True); spike((s * 1.34, -.20, 0), (s * 1.58, -.20, 0), .08, .01, "fire", GEM)
part = 6; spike((0, 0, 0), (0, 1, 0), .075, .075, "wood", MATTE, sides=5); spike((0, .0, 0), (0, .10, 0), .10, .10, "gold", METAL, sides=5)
done("rooster", .7, .6); PLACED["rooster"] = {1: (rot(4), V(0, 1.18, .30)), 2: (rot(20), V(0, 1.18, .30) + V(0, .80, .30)), 3: (rot(0, 0, 25), V(.32, 1.18, .12)), 4: (ID, V(0, 1.12, -.42))}

# ================================================================== the verdict: 0 beam of the scales (hung at the origin), 1 a pan on three chains (hook at the origin, bowl at -1.55), 2 feather, 3 small sun (both rest in the pan), 4 gavel (handle along +z from its end, the head at z 3.1 strikes down), 5 sounding block, 6 the gauntlet that holds the scales
DENS = 13.
part = 0; loft([((-1.75, .10, 0), .07, .07), ((-1.2, -.02, 0), .10, .11), ((0, .06, 0), .15, .19), ((1.2, -.02, 0), .10, .11), ((1.75, .10, 0), .07, .07)], "gold", 6, up=(0, 1, 0), kind=METAL); lathe([(.0, -.34), (.17, -.28), (.12, -.10)], "deep", 6, kind=METAL, plain=True)
for g in (1, -1): out([V(-.30, -.24, g * .19), V(.30, -.24, g * .19), V(.30, .36, g * .19), V(-.30, .36, g * .19)], (0, 0, g), "medal", kind=METAL, size=(16, 16))
loft([((0, .06, -.18), .27, .27), ((0, .06, .18), .27, .27)], "deep", 10, kind=METAL, plain=True); spike((0, .20, 0), (0, .72, 0), .07, .06, "deep", METAL, sides=5)
for s in (1, -1): spike((s * 1.74, .10, 0), (s * 1.98, .34, 0), .07, .01, "fire", GEM); spike((s * 1.70, .10, 0), (s * 1.70, -.12, 0), .05, .05, "deep", METAL)
part = 1; lathe([(.12, -1.86), (.46, -1.78), (.70, -1.56), (.74, -1.50)], ["deep", "gold", "gold"], 12, kind=METAL); lathe([(.68, -1.50), (.42, -1.70), (.02, -1.74)], "orange", 12, plain=True); lathe([(.74, -1.50), (.68, -1.50)], "gold", 12, kind=METAL, plain=True)
for i in range(3): a = T * (i + .25) / 3; spike((0, -.08, 0), (math.sin(a) * .70, -1.50, math.cos(a) * .70), .028, .028, "gold", METAL, sides=3)
part = 2
for g in (1, -1): [out([V(x0, y0, g * .02), V(x0 + .02, y0 + .02, g * .03), V(x1 + .02, y1, g * .03), V(x1 + w * h, y1 - .06, 0)], (0, 0, g), "white", plain=True, kind=GEM) for x0, y0, x1, y1, w in ((-.30, -1.62, -.05, -1.40, .20), (-.05, -1.40, .18, -1.10, .22), (.18, -1.10, .34, -.78, .16)) for h in (1, -1)]
part = 3; hull([V(math.sin(b) * math.cos(a), math.cos(b), math.sin(b) * math.sin(a)) * .34 + V(0, -1.28, 0) for b in (0, .8, 1.57, 2.35, 3.14) for a in np.arange(8) * T / 8 + b], "fire", GEM)
for i in range(10): a = T * i / 10; d = V(math.sin(a), math.cos(a), 0); blade(d * .30 + V(0, -1.28, 0), d * (.62 if i % 2 else .52) + V(0, -1.28, 0), .09, .07, .05, (d[1], -d[0], 0), "gold", n=1, kind=METAL)
part = 4; loft([((0, 0, 0), .11, .11), ((0, 0, .5), .09, .09), ((0, 0, 2.5), .10, .10)], "wood", 6, caps=(1, 0)); [loft([((0, 0, z), .14, .14), ((0, 0, z + .14), .14, .14)], "gold", 6, kind=METAL, plain=True) for z in (.0, .9, 2.3)]
lathe([(.60, -.95), (.68, -.88), (.68, -.62), (.52, -.56), (.50, 0), (.52, .56), (.68, .62), (.68, .88), (.60, .95)], ["gold", "gold", "deep", "wood", "wood", "deep", "gold", "gold"], 10, kind=METAL); lathe([(.60, .95), (.02, 1.0)], "gold", 10, kind=METAL); lathe([(.02, -1.0), (.60, -.95)], "gold", 10, kind=METAL); lathe([(.55, -.10), (.57, .10)], "wreath", 10, kind=METAL)
g0 = [k for k in range(len(Q)) if Q[k][3] == 4]; n_ = len(g0) - 10 * 8 - 10 * 3
for k in g0[n_:]: p, *r = Q[k]; Q[k] = ([x + V(0, 0, 3.05) for x in p], *r)
part = 5; lathe([(1.45, 0), (1.45, .22), (1.30, .30), (1.30, .42), (1.18, .50)], ["wood", "gold", "wood", "gold"], 14, kind=METAL); lathe([(1.18, .50), (.70, .52), (.02, .52)], ["deep", "wood"], 14)
part = 6; loft([((0, .62, 0), .20, .24), ((0, .78, .0), .27, .32), ((0, 1.02, 0), .26, .30), ((0, 1.12, 0), .17, .19)], "white", 6, up=(0, 0, 1), kind=METAL)
for i in range(4): spike((-.20 + .13 * i, .92, .27), (-.20 + .13 * i, .66, .30), .085, .08, "gold", METAL, sides=4, cap=True)
spike((.24, .98, .06), (.10, .70, .36), .08, .065, "white", METAL, cap=True); loft([((0, 1.10, 0), .20, .22), ((0, 1.24, 0), .34, .36), ((0, 1.72, 0), .44, .46)], ["gold", "white"], 8, up=(0, 0, 1), kind=METAL); loft([((0, 1.70, 0), .47, .49), ((0, 1.84, 0), .49, .51)], "gold", 8, up=(0, 0, 1), kind=METAL); loft([((0, 1.80, 0), .40, .42), ((0, 2.9, 0), .46, .48)], "red", 8, up=(0, 0, 1), caps=(0, 0))
done("verdict", .8, .6)
PLACED["verdict"] = {1: (ID, V(1.7, 0, 0)), 3: (ID, V(1.7, 0, 0)), 2: (ID, V(1.7, 0, 0)), 4: (ID, V(0, -3.6, -1.5)), 5: (ID, V(0, -5.2, 1.5))}

# ================================================================== the morning star, one block in radius: 0 the ball with its spikes and flanges, 1 a link of its chain (along y), 2 and 3 slabs of earth with grass on top (lean outward along +z)
DENS = 14.
part = 0; hull([V(math.sin(b) * math.sin(a), math.cos(b), math.sin(b) * math.cos(a)) for b, n in ((0, 1), (.63, 6), (1.2, 9), (1.94, 9), (2.51, 6), (3.14, 1)) for a in np.arange(n) * T / n + b * .7], "hot", METAL, dens=11.)
for b, n in ((0, 1), (.95, 5), (1.9, 6), (2.75, 3)):
    for i in range(n):
        a = T * i / n + b * 1.3; d = V(math.sin(b) * math.sin(a), math.cos(b), math.sin(b) * math.cos(a)); spike(d * .90, d * 1.02, .30, .26, "deep", METAL, sides=5, cap=False); spike(d * 1.0, d * 1.62, .23, .015, "gold", METAL, sides=5)
part = 1
for i in range(8):
    f = lambda j: V(math.sin(T * j / 8) * .26, math.cos(T * j / 8) * .42, 0); a, b = f(i), f(i + 1); u, v = unit(a), unit(b); [out([a * r + V(0, 0, z), b * r + V(0, 0, z), b * r2 + V(0, 0, z2), a * r2 + V(0, 0, z2)], n * 1. + (u + v) * w_, "gold", kind=METAL, plain=True) for r, z, r2, z2, n, w_ in ((1.28, 0, 1., .09, V(0, 0, 1), .5), (1.28, 0, 1., -.09, V(0, 0, -1), .5), (.74, 0, 1., .09, V(0, 0, 1), -.5), (.74, 0, 1., -.09, V(0, 0, -1), -.5))]
rng_ = np.random.default_rng(5)
for part in (2, 3):
    w, h = (1.15, 1.7) if part == 2 else (.9, 1.25); g = lambda s: 1 + .22 * (rng_.random() - .5)
    A_ = [V(-w * .5 * g(0), -.4, .28), V(w * .5 * g(0), -.4, .28), V(w * .5 * g(0), h, .20), V(-w * .5 * g(0), h * .86, .24)]; B_ = [p * V(.92, 1, 0) + V(0, 0, -.24) for p in A_]
    quad(A_, "earth"); quad([B_[1], B_[0], B_[3], B_[2]], "grass"); quad([A_[1], B_[1], B_[2], A_[2]], "earth"); quad([B_[0], A_[0], A_[3], B_[3]], "earth"); quad([A_[3], A_[2], B_[2], B_[3]], "fire", GEM)
done("star", .7, .55); PLACED["star"] = {1: (ID, V(0, 2.2, 0)), 2: (rot(20), V(2.6, 0, 0)), 3: (rot(20), V(-2.6, 0, 0))}
