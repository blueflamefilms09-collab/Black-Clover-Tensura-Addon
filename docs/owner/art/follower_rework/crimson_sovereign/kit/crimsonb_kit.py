"""Models the solid things of nine attacks of the Crimson Sovereign (class CrimsonBMoves) in Blender (bpy), saves crimsonb_kit.blend beside this file and writes CrimsonBModels.java.
  <python with bpy> crimsonb_kit.py <CrimsonBModels.java to write> <magic_kit_crimsonb.png>"""
from crimsonb_lib import *
sin, cos, pi, rad = math.sin, math.cos, math.pi, math.radians
FRONT = ("-x", "+x", "+z"); AROUND = ("-x", "+x", "+z", "-z")
def turnto(i0, d, at=(0, 0, 0), up=(0, 0, 1), scale=1.): shift(i0, at, aim(d, up), scale)
def rimmed(x0, x1, y0, y1, z0, z1, cell, trim=.16, top="black", k=16):
    """a block of black steel with a band of gold and rubies along its upper edge"""
    box(x0, x1, y0, y1 - trim, z0, z1, cell, only=AROUND, k=k); e = .045; box(x0 - e, x1 + e, y1 - trim, y1, z0 - e, z1 + e, "band", only=AROUND, k=16 / trim, kind=METAL); box(x0 - e, x1 + e, y1 - trim, y1, z0 - e, z1 + e, top, only=("+y",), k=k)
def hilt(w, form=0, cell="gold", grip=.62, jewel="ruby"):
    """guard, grip and pommel of a sword whose blade starts at y 0 and goes up; w = half width of the blade; four forms"""
    if form == 0: both([(0, -.02, .10), (0, -.02, -.10), (0, -.20, .10), (0, -.20, -.10), (w * 2.6, .10, .05), (w * 2.6, .10, -.05), (w * 2.5, -.10, .05), (w * 2.5, -.10, -.05)], cell, kind=METAL)
    elif form == 1: both([(0, .02, .09), (0, .02, -.09), (0, -.22, .09), (0, -.22, -.09), (w * 1.6, -.02, .06), (w * 1.6, -.02, -.06), (w * 2.2, -.36, .04), (w * 2.2, -.36, -.04)], cell, kind=METAL)
    elif form == 2: both([(0, 0, .10), (0, 0, -.10), (0, -.18, .10), (0, -.18, -.10), (w * 2.0, .0, .08), (w * 2.0, .0, -.08), (w * 2.0, -.18, .08), (w * 2.0, -.18, -.08), (w * 2.4, -.09, 0)], cell, kind=METAL)
    else: both([(0, .0, .08), (0, .0, -.08), (0, -.24, .08), (0, -.24, -.08), (w * 1.5, .34, .05), (w * 1.5, .34, -.05), (w * 1.3, .04, .05), (w * 1.3, .04, -.05)], cell, kind=METAL)
    r = max(.05, w * .40); loft(rings([(-.18, r, r * .8), (-.18 - grip, r * .85, r * .7)], 5), "grip", caps=(False, False), k=20); p = -.18 - grip
    lathe([(p + .03, r * .9), (p - r * .9, r * 1.9), (p - r * 2.8, .01)], jewel if form % 2 else cell, 5, kind=GEM if form % 2 and jewel == "ruby" else METAL, caps=(True, False))
def sword(length, w, form, cell, thick=.075, **q):
    """a whole sword along +y, the guard at 0"""
    L = length
    if form == 0: blade([(0, w, w, thick), (L * .84, w * .86, w * .86, thick * .8), (L, 0, 0, .01)], cell)
    elif form == 1: blade([(0, w * .8, w * .8, thick), (L * .22, w * 1.15, w * .8, thick, .03), (L * .45, w * .75, w * 1.1, thick, -.03), (L * .68, w * 1.0, w * .7, thick * .9, .02), (L, 0, 0, .01)], cell)
    elif form == 2: blade([(0, w * .75, w * .75, thick), (L * .60, w * 1.12, w * 1.12, thick), (L * .82, w * .95, w * .95, thick * .8), (L, 0, 0, .01)], cell)
    else: blade([(0, w * 1.1, w * 1.1, thick * 1.1), (L * .9, w * .55, w * .55, thick * .8), (L, 0, 0, .01)], cell)
    hilt(w, form, **q)
# ================================================================== Crown Storm: the band of the crown, 1 wide (half), and three rows of blades, each another form; every blade 1 long and rooted in a gold socket at 0
hoop([(-.135, .97), (-.135, 1.02), (.135, 1.03), (.135, .97)], "band", 24, 2); hoop([(-.135, .97), (.135, .97)], "gold", 24, 3, W * .6, inside=True)
for i in range(12):
    a = T * i / 12; i0 = len(Q)
    if i % 3 == 0: hull([(x, y, z) for x, y, z in ((0, .13, .05), (.075, 0, .05), (0, -.13, .05), (-.075, 0, .05), (0, .05, .10), (0, -.05, .10))], "ruby", kind=GEM)
    else: hull([(x, y, z) for x, y, z in ((0, .06, .0), (.05, 0, .0), (0, -.06, .0), (-.05, 0, .0), (0, 0, .05))], "gold", kind=METAL)
    shift(i0, (sin(a) * 1.0, 0, cos(a) * 1.0), rot("y", math.degrees(a)))
done("crown", .3, .6)
def prong(rows, cell, sock):
    both([(0, -.035, .034), (0, -.035, -.034), (0, .075, .022), (sock, -.03, .024), (sock, -.03, -.024), (sock * 1.35, .055, 0), (0, .075, -.022)], "gold", kind=METAL, k=60); blade(rows, cell); hull([(0, .055, .026), (.020, .02, .03), (0, -.02, .034), (-.020, .02, .03), (0, .02, .048)], "ruby", kind=GEM, k=60)
prong([(.02, .052, .052, .017), (.60, .062, .062, .016), (.82, .050, .050, .012), (1.0, 0, 0, .002)], "blade1", .075); done("storm0", .2, .7)
prong([(.02, .046, .046, .018), (.24, .078, .040, .017, .008), (.46, .042, .076, .016, -.008), (.70, .062, .038, .013, .006), (1.0, 0, 0, .002, -.012)], "blade2", .070); done("storm1", .2, .7)
prong([(.02, .040, .040, .020), (.34, .105, .105, .017), (.52, .088, .088, .015), (1.0, 0, 0, .002)], "blade3", .070); done("storm2", .2, .7)
# ================================================================== Blade Throne: 8 blocks high, the king sits at z 0 on a cushion whose top is 2.0 high
rimmed(-2.35, 2.35, 0, .38, -2.0, 1.55, "engraved"); rimmed(-1.75, 1.75, .38, .76, -1.6, 1.10, "black")
for s in (1, -1):                                                                    # lion feet, front and back
    for z, f in ((.42, 1), (-.75, 0)):
        i0 = len(Q); loft(rings([(.30, .20, .22, 0, .02), (.62, .13, .14, 0, -.10), (.95, .20, .20, 0, .0)], 6), "gold", kind=METAL, caps=(False, False))
        if f: hull([(-.24, 0, -.22), (.24, 0, -.22), (-.25, 0, .26), (.25, 0, .26), (-.20, .30, -.16), (.20, .30, -.16), (-.21, .24, .16), (.21, .24, .16)], "gold", kind=METAL); [hull([(x - .075, 0, .24), (x + .075, 0, .24), (x - .07, .17, .22), (x + .07, .17, .22), (x - .05, .02, .42), (x + .05, .02, .42), (x, .15, .37)], "gold", W * 1.05, kind=METAL) for x in (-.165, 0, .165)]; [hull([(x - .03, .05, .39), (x + .03, .05, .39), (x, .11, .40), (x, .01, .50)], "black", W * .8, kind=METAL) for x in (-.165, 0, .165)]
        shift(i0, (s * 1.02, .76 if f else .66, z))
rimmed(-1.22, 1.22, 1.50, 1.78, -.98, .60, "engraved", .20); loft(rings([(1.74, .98, .56, 0, -.05), (1.80, 1.08, .64, 0, -.05), (1.93, 1.07, .63, 0, -.05), (2.02, .90, .48, 0, -.05)], 12, sq=.85), "velvet", W * 1.05, k=20, caps=(False, True))
for s in (1, -1): i0 = len(Q); lathe([(-.36, .01), (-.34, .10), (-.16, .05), (-.06, .07), (0, .02)], "gold", 5, kind=METAL); shift(i0, (s * 1.02, 1.86, .56))                  # tassels
for s in (1, -1):                                                                    # the arms: greatswords that lie on a row of small blades, the hilts to the front
    i0 = len(Q); sword(1.75, .20, 0, "blade2", .07, grip=.34); turnto(i0, (0, 0, -1), (s * 1.02, 2.46, .66), (0, 1, 0))
    for z in (.36, -.02, -.40): i0 = len(Q); blade([(0, .10, .10, .05), (.50, .12, .12, .05), (.72, 0, 0, .01)], "blade1"); turnto(i0, (0, 1, 0), (s * 1.04, 1.76, z), (s, 0, 0))
# the back: a pointed frame with quilted velvet, over it a ruby heart in gold and a crown
B = lambda y: mix(1.02, 1.30, (y - 1.7) / 3.2)
for s in (1, -1): hull([(s * (B(y) + dx), y, z) for y in (1.6, 4.75) for dx in (-.16, .10) for z in (-.98, -.60)], "engraved", k=16); hull([(s * (B(y) + dx), y, z) for y in (1.7, 4.80) for dx in (-.20, -.08) for z in (-.62, -.52)], "gold", kind=METAL); hull([(s * x, y, z) for x, y in ((1.42, 4.70), (1.12, 4.70), (0, 5.62), (0, 5.30)) for z in (-.98, -.56)], "gold", kind=METAL)
Bk = lambda u, v: V(u * B(1.7 + 3.0 * v) * .86, 1.7 + v * mix(3.55, 3.0, abs(u)), -.62 + .10 * (1 - abs(u) ** 3) * (.45 + .55 * abs(sin(v * pi * 4) * cos(u * pi * 1.5)))); carve(Bk, 6, 7, "velvet", W * 1.12, deep=2.2); face([(-1.2, 1.6, -.98), (1.2, 1.6, -.98), (1.35, 4.75, -.98), (-1.35, 4.75, -.98)], "black", out=(0, 0, -1)); face([(-1.35, 4.75, -.98), (1.35, 4.75, -.98), (0, 5.62, -.98)], "black", out=(0, 0, -1))
def heart(r, z, thick, cell, n=9, kind=GEM, at=(0, 0, 0), flatness=.45):
    """a cut heart: its outline, a smaller one raised in front, half of it each side"""
    P = lambda t, k: V(at) + V(k * r * 16 * sin(t) ** 3 / 17, k * r * (13 * cos(t) - 5 * cos(2 * t) - 2 * cos(3 * t) - cos(4 * t) + 2.5) / 17, 0); t = [pi * i / n for i in range(n + 1)]
    for s in (1, -1):
        for a, b in zip(t, t[1:]):
            m = lambda p, zz: V(p[0] * s + (at[0] - at[0] * s), p[1], p[2] + zz); o0, o1, i0, i1 = P(a, 1), P(b, 1), P(a, flatness), P(b, flatness); face([m(o0, z), m(o1, z), m(i1, z + thick), m(i0, z + thick)], cell, W * (1.0 + .22 * (o0 + o1 - 2 * V(at))[1] / r), kind, 22, out=(s * (o0 + o1 - 2 * V(at))[0], (o0 + o1 - 2 * V(at))[1], r * 1.2)); face([m(i0, z + thick), m(i1, z + thick), m(P(0, 0), z + thick)], cell, W * 1.2, kind, 22, out=(0, 0, 1))
heart(.58, -.56, .06, "gold", 8, METAL, (0, 5.06, 0), .8); heart(.42, -.50, .26, "ruby", 8, GEM, (0, 5.06, 0))
i0 = len(Q); hoop([(0, .52), (.22, .56), (.22, .48)], "band", 10, 1)
for i in range(7): j0 = len(Q); h = (.62, .44)[i % 2] if i else .85; blade([(0, .10, .10, .045), (h * .62, .13, .13, .04), (h, 0, 0, .01)], "gold"); lathe([(h - .02, .02), (h + .06, .07), (h + .13, .01)], "ruby", 4, kind=GEM, caps=(False, False)); a = T * i / 7; turnto(j0, (sin(a) * .35, 1, cos(a) * .35), (sin(a) * .53, .2, cos(a) * .53), (sin(a), 0, cos(a)))
shift(i0, (0, 5.62, -.80), rot("x", 6))
# the fan of swords: those at the sides sweep forward round the king; between them others hang with the hilt outward, sweeping back
for i in range(-6, 7):
    a = rad(13.2 * i); L = (5.4 - .055 * i * i) * (1 if i % 2 == 0 else .82) - (.35 if i else 0) + (.55 if i == 0 else 0); d = (sin(a), cos(a), .95 * abs(sin(a)) - .06); i0 = len(Q); f = (0, 1, 2)[abs(i) % 3]; w = (.27, .23, .25)[abs(i) % 3]; c = ("blade1", "blade2", "blade3")[abs(i) % 3]
    if f == 0: blade([(.6, w, w, .10), (L * .84, w * .8, w * .8, .08), (L, 0, 0, .01)], c)
    elif f == 1: blade([(.6, w, w * .8, .10), (L * .4, w * .7, w * 1.15, .10), (L * .68, w * 1.05, w * .7, .08), (L, 0, 0, .01)], c)
    else: blade([(.6, w * .7, w * .7, .10), (L * .66, w * 1.2, w * 1.2, .09), (L, 0, 0, .01)], c)
    turnto(i0, d, (0, 2.45, -1.52 - .05 * (i % 2)), (0, 0, 1))
for i in range(-6, 6):
    a = rad(13.2 * (i + .5)); L = 3.55 - .02 * i * i + (.25 if i % 2 else 0); d = V(sin(a), cos(a), -.24 - .55 * abs(sin(a))); d = unit(d); i0 = len(Q); w = .17; blade([(0, w, w, .07), (2.9, w * .8, w * .8, .07)], ("blade3", "blade1")[i % 2]); hilt(w, (1, 0, 3, 2)[i % 4], "gold", .46); turnto(i0, -d, V(0, 2.45, -1.62) + d * L, (0, 0, 1))
done("throne", .9, .42)
# thorns that grow out of the ground: a bent briar with spikes, its end a sword's point
def thorn(name, way, spikes, tip):
    tube([(p, r) for p, r in way], "thorn", n=5, caps=(False, False), k=18)
    for k, a, l in spikes: p, r = V(way[k][0]), way[k][1]; d = unit(V(cos(a), .75, sin(a))); s = unit(np.cross(d, V(0, 1, 0))); u = np.cross(s, d); hull([p + s * r * .7, p - s * r * .7, p + u * r * .8, p - u * r * .8, p + d * (r + l)], "thorn", W * 1.25, k=18)
    d = unit(V(way[-1][0]) - V(way[-2][0])); i0 = len(Q); blade([(-.10, .10, .10, .05), (.10, .19, .19, .06), (tip * .62, .13, .13, .05), (tip, 0, 0, .01)], "blade1"); both([(0, -.04, .07), (0, -.04, -.07), (.24, .10, 0), (.20, -.06, .03), (.20, -.06, -.03), (0, .10, .07), (0, .10, -.07)], "gold", kind=METAL); turnto(i0, d, way[-1][0], (1, 0, 0)); done(name, .5, .55)
thorn("thorn0", [((0, -.2, 0), .26), ((.10, .55, .05), .22), ((.42, 1.15, .02), .17), ((.50, 1.75, -.12), .11), ((.34, 2.15, -.18), .07)], [(1, 2.8, .30), (2, -.3, .28), (3, 2.2, .22)], 1.25)
thorn("thorn1", [((0, -.2, 0), .22), ((-.16, .40, .05), .19), ((-.52, .85, .16), .14), ((-.98, 1.05, .22), .08)], [(1, .3, .26), (2, 1.9, .24)], 1.0)
# ================================================================== Throne Impact: a dead king of stone on his throne of swords, 12 high; in five pieces, so that he can break
box(-3.0, 3.0, 0, .85, -2.6, 3.3, "stone", rough=.05, only=(*AROUND, "+y"), k=11); box(-2.6, 2.6, .85, 1.35, -2.3, 2.8, "carved", rough=.04, only=(*AROUND, "+y"), k=11); box(-2.05, 2.05, 1.35, 3.75, -1.7, 1.2, "stone", only=("-x", "+x", "-z"), k=11)
for s in (1, -1):
    hull([(s * x, y, z) for x in (1.70, 2.50) for y in (1.35, 4.55) for z in (-1.7, 1.75)], "carved", W * .92, k=11); loft(rings([(1.55, .50, .50, 4.40, 1.95), (2.62, .50, .50, 4.40, 1.95)], 8, axis="x"), "stone", W * 1.1, k=11) if s > 0 else loft(rings([(-2.62, .50, .50, 4.40, 1.95), (-1.55, .50, .50, 4.40, 1.95)], 8, axis="x"), "stone", W * 1.1, k=11)
    i0 = len(Q); sword(3.1, .32, 0, "blade3", .10); [Q.__setitem__(i, (Q[i][0], Q[i][1], [c * V(.60, .60, .66) for c in Q[i][2]], 0, MATTE)) for i in range(i0, len(Q))]; turnto(i0, (0, -1, 0), (s * 2.62, 4.15, .55), (1, 0, 0))
done("king_base", 1.4, .42)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((1.95, 1.3, -2.25), (1.95, 1.3, -1.45), (2.15, 8.3, -2.25), (2.15, 8.3, -1.55), (.1, 9.7, -2.2), (.1, 9.7, -1.6))], "stone", k=11); [hull([(s * x, y, z) for x, y in ((2.35, 8.55), (2.35, 8.0), (0, 10.0), (0, 9.45)) for z in (-2.35, -1.40)], "carved", W * 1.05, k=11) for s in (1, -1)]
for i in range(-4, 5): a = rad(15.5 * i); L = (6.4, 5.3)[i % 2] - .06 * i * i; i0 = len(Q); blade([(1.0, .40, .40, .16), (L * .84, .36, .36, .13), (L, 0, 0, .02)], ("blade3", "blade1")[i % 2], W * .66, kind=MATTE); turnto(i0, (sin(a), cos(a), .30 * abs(sin(a)) - .05), (0, 5.6, -2.05), (0, 0, 1))
for i in range(-3, 3): a = rad(15.5 * (i + .5) * 1.25); L = 4.75; d = unit(V(sin(a), cos(a), -.16)); i0 = len(Q); blade([(0, .24, .24, .10), (3.1, .24, .24, .10)], "blade3", W * .6, kind=MATTE); hilt(.26, (0, 2)[i % 2], "gold", .6, "gold"); [Q.__setitem__(j, (Q[j][0], Q[j][1], [c * .62 for c in Q[j][2]], 0, MATTE)) for j in range(i0, len(Q))]; turnto(i0, -d, V(0, 5.6, -2.3) + d * L, (0, 0, 1))
done("king_back", 1.4, .42)
fold = lambda u: .16 * sin(u * 16) + .07 * sin(u * 29 + 1)                              # the robe over the knees, the feet
def lap(u, v):
    x = u * mix(1.95, 1.50, v ** 2); k = 1 - min(1, abs(abs(u) - .52) / .5) ** 2; top = clamp01((v - .62) / .38); y = mix(1.30, 4.55, min(1, v / .72)) + .38 * k * clamp01(v * 1.6) + .25 * top; z = mix(2.75, 2.35, min(1, v / .62)) + .35 * k * (1 - top) + fold(u) * (1 - top * .8) - 2.9 * top ** 1.2; return V(x, y, z)
clamp01 = lambda x: max(0., min(1., x)); carve(lap, 14, 6, "robe", deep=1.0, vs=[0, .22, .45, .62, .72, .85, 1.0])
for s in (1, -1): hull([(s * x, y, z) for x, y, z in ((1.93, 1.32, 2.55), (1.93, 1.32, .8), (1.75, 4.5, 2.1), (1.60, 4.85, -.4), (1.7, 1.32, 2.4))], "robe", W * .8); hull([(s * x, y, z) for x, y, z in ((.50, 1.35, 2.6), (1.25, 1.35, 2.6), (.52, 1.35, 3.55), (1.20, 1.35, 3.55), (.62, 1.95, 2.7), (1.12, 1.95, 2.7), (.70, 1.62, 3.5), (1.05, 1.62, 3.5))], "carved", W * .9, k=11)
done("king_lap", 1.2, .42)
loft(rings([(4.0, 1.45, 1.05, 0, -.45), (4.9, 1.30, .98, 0, -.45), (6.2, 1.70, 1.05, 0, -.50), (7.1, 1.75, .95, 0, -.55), (7.75, .85, .75, 0, -.45)], 10, sq=.35), "robe", k=11, caps=(False, True)); hoop([(4.62, 1.44), (4.98, 1.40)], "band", 10, 2, W * .75, MATTE); i1 = len(Q) - 10; shift(i1, (0, 0, -.42))
for s in (1, -1):
    tube([((s * 1.55, 6.95, -.55), .72), ((s * 2.12, 5.75, -.15), .66), ((s * 2.18, 5.05, .55), .58), ((s * 2.10, 4.98, 1.35), .50)], "robe", W * .95, n=8, k=11); hull([(s * x, y, z) for x, y, z in ((1.72, 4.82, 1.15), (2.45, 4.82, 1.15), (1.70, 5.12, 1.15), (2.42, 5.12, 1.15), (1.68, 4.86, 2.05), (2.42, 4.86, 2.05), (1.72, 5.10, 1.95), (2.38, 5.10, 1.95))], "pale", k=11)
    for j in range(4): x = 1.74 + .205 * j; hull([(s * (x + dx), y, z) for dx in (-.085, .085) for y, z in ((5.08, 1.9), (4.88, 1.95), (5.0, 2.45), (4.80, 2.55), (4.30, 2.42), (4.32, 2.55))], "pale", W * (1.0 - .05 * (j % 2)), k=11)
g = [[V(sin(a) * r * 1.02, y + .10 * (j % 2) * (k == 0), cos(a) * r * .72 - .5) for j in range(16) for a in [T * j / 16]] for k, (y, r) in enumerate(((6.35, 2.25), (6.95, 2.20), (7.55, 1.55), (7.85, .95)))]; loft(g, "ermine", W * .72, k=12, caps=(False, False))
hull([(x, y, z) for x, y, z in ((0, 6.95, .92), (.24, 6.65, .98), (0, 6.3, .95), (-.24, 6.65, .98), (0, 6.65, 1.18), (0, 6.6, .7))], "ruby", kind=GEM); done("king_body", 1.2, .42)
# the head: a long old face with closed eyes, deep brows, a beard in heavy locks, the crown grown into the hair
def king(u, v):
    a = u * 1.5; w = mix(.66, .86, smooth01(v * 1.4)) - .10 * max(0, v - .75) * 4 * .3; x, z = sin(a) * w, cos(a) * (.80 + .06 * sin(v * 3)); g = lambda cu, cv, su, sv: math.exp(-((abs(u) - cu) / su) ** 2 - ((v - cv) / sv) ** 2)
    n = math.exp(-(u / .13) ** 2) * (clamp01((v - .30) / .10) * clamp01((.74 - v) / .28)); z += .46 * n + .20 * g(.30, .72, .26, .055) - .17 * g(.30, .56, .17, .10) + .13 * g(.30, .555, .12, .05) + .12 * g(.52, .40, .2, .12) - .10 * g(.0, .20, .2, .03) + .07 * g(0, .14, .2, .04) + .07 * g(0, .25, .2, .035) - .10 * g(.45, .22, .18, .1); return V(x, 7.62 + 1.72 * v, z - .28)
smooth01 = lambda x: clamp01(x) ** 2 * (3 - 2 * clamp01(x)); carve(king, 18, 14, "pale", W * 1.02, deep=2.6, us=[-1, -.8, -.62, -.48, -.38, -.28, -.18, -.10, -.04, .04, .10, .18, .28, .38, .48, .62, .8, 1], vs=[0, .10, .17, .22, .28, .36, .44, .50, .56, .62, .68, .74, .82, .92, 1.0])
loft(rings([(7.4, .86, .72, 0, -.62), (8.2, 1.02, .86, 0, -.58), (9.1, .98, .92, 0, -.52), (9.5, .70, .70, 0, -.45)], 10), "beard", W * .72, k=11)
for i, (x, y0, z, l, r) in enumerate(((0, 7.98, .48, 2.10, .34), (.34, 7.98, .40, 1.80, .30), (-.34, 7.98, .40, 1.75, .30), (.62, 8.25, .16, 1.75, .28), (-.62, 8.25, .16, 1.85, .28), (.18, 8.10, .56, .75, .20), (-.18, 8.10, .56, .72, .20))): tube([((x, y0, z), r * .75), ((x * 1.05, y0 - l * .35, z + .17), r), ((x * .9 + .05 * (-1) ** i, y0 - l * .72, z + .20), r * .72), ((x * .7 + .10 * (-1) ** i, y0 - l, z + .22), .03)], "beard", W * (1.0 if i > 4 else .88), n=5, k=14, along=(0, 1, 0))
for s in (1, -1): tube([((s * .80, 9.0, .10), .22), ((s * 1.02, 8.3, .05), .28), ((s * 1.08, 7.4, .0), .24), ((s * 1.22, 6.75, .12), .04)], "beard", W * .72, n=5, k=14, along=(0, 1, 0))
i0 = len(Q); hoop([(-.02, 1.02), (.34, 1.08), (.34, .92)], "band", 12, 2, W * .95)
for i in range(9): j0 = len(Q); h = (1.05, .72)[i % 2] + (.45 if i == 0 else 0); h = .40 if i == 5 else h; blade([(0, .17, .17, .06), (h * .55, .21, .21, .06), (h, 0 if i != 5 else .12, 0 if i != 5 else .05, .02)], "gold", W * .92); a = T * i / 9; turnto(j0, (sin(a) * .28, 1, cos(a) * .28), (sin(a) * 1.02, .30, cos(a) * 1.02), (sin(a), 0, cos(a)))
shift(i0, (0, 9.16, -.34)); done("king_head", .9, .5)
for s in (1, -1): p = [V(*king(s * (.30 + .155 * cos(t)), .555 + .050 * sin(t) + .035 * cos(t))) + V(0, 0, .075) for t in np.linspace(0, T, 9)[:-1]]; m = sum(p) / 8 + V(0, 0, .05); x, y, a, b = AT["eye"]; [fit([m, p[j], p[(j + 1) % 8], p[(j + 1) % 8]], [(x + 8, y + 8), (x + 8 + 7 * cos(T * j / 8), y + 8 - 7 * sin(T * j / 8)), (x + 8 + 7 * cos(T * (j + 1) / 8), y + 8 - 7 * sin(T * (j + 1) / 8)), (x + 8 + 7 * cos(T * (j + 1) / 8), y + 8 - 7 * sin(T * (j + 1) / 8))], (0, 0, 1), W * 1.0, GEM) for j in range(8)]
done("king_eyes", .3, 1)
# slabs of torn meadow, blocks of the broken stone
for n, sd in (("slab0", 3), ("slab1", 5), ("slab2", 8)):
    g = np.random.RandomState(sd); k = 6; r = [(cos(T * j / k + g.uniform(-.3, .3)) * g.uniform(.75, 1.1), sin(T * j / k) * g.uniform(.6, .9)) for j in range(k)]; hull([(x, .24 + g.uniform(-.03, .03), z) for x, z in r] + [(x * .82 + g.uniform(-.1, .1), -.12, z * .82) for x, z in r] + [(x * .45, -.42 - .2 * g.rand(), z * .45) for x, z in r[::2]], "earth", k=16, top=("grass", .8), melt=.06); done(n, .4, .7)
lump((0, 0, 0), (.62, .46, .54), "stone", 10, W * 1.05, k=12, wild=.2); done("rock0", .3, .8); hull([(-.8, -.25, -.3), (-.7, .3, -.28), (-.75, -.2, .3), (-.5, .32, .26), (.7, -.28, -.2), (.82, .16, -.12), (.6, .28, .2), (.75, -.15, .26)], "carved", k=12); done("rock1", .3, .8)
# ================================================================== Last Command: a guard of the king, 3.1 high without the helmet's plume; five helmets, one arm, one sword; the cloak is a cloth of the game's own
hull_ = hull; hull = lambda *x, **y: hull_(*x, **{"melt": .38, **y})                    # ten guards at once: near-flat faces are joined
def guard(name, near):
    if near: both([(.25 + a, y, z) for a in (-.15, .15) for y, z in ((0, -.10), (0, .36), (.24, .16), (.24, -.10))], "helm", kind=METAL)
    loft(rings([(.12 if near else 0, .34, .26, 0, 0), (1.62, .38, .27, 0, 0)], 5), "black", kind=METAL, caps=(False, False))
    face([(-.26, .30, .36), (.26, .30, .36), (.21, 1.70, .33), (-.21, 1.70, .33)], "cloak", out=(0, 0, 1), k=20, along=(0, 1, 0)); face([(-.27, .28, .365), (.27, .28, .365), (.26, .42, .37), (-.26, .42, .37)], "band", out=(0, 0, 1), k=60)
    hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.34, 1.66, .22), (.34, 1.66, -.24), (.48, 2.30, .28), (.48, 2.30, -.26), (0, 2.18, .44), (0, 1.80, .32), (.26, 2.56, .14))], "engraved", kind=METAL, k=22)
    both([(x, y, z) for x, y, z in ((.36, 2.62, .24), (.36, 2.62, -.26), (.80, 2.52, .20), (.80, 2.52, -.22), (.90, 2.18, .22), (.90, 2.18, -.24), (.46, 2.24, .26))], "black", kind=METAL)
    if near: [face([(s * .50, 2.17, .29), (s * .93, 2.13, .245), (s * .92, 2.25, .245), (s * .50, 2.29, .29)], "gold", out=(0, 0, 1), kind=METAL) for s in (1, -1)]; hull([(x, y, z) for x in (.36, .60) for y in (1.62, 1.86) for z in (.28, .48)], "gold", kind=METAL)
    loft(rings([(2.46, .52, .40, 0, 0), (2.80, .27, .25, 0, 0)], 7 if near else 5), "ermine", k=22, caps=(False, False)); tube([((.62, 2.36, 0), .15), ((.76, 1.98, .08), .13), ((.52, 1.72, .34), .11)], "helm", n=4 if near else 3, kind=METAL, caps=(False, True))
    Q[:] = [f for f in Q if not (unit(np.cross(f[0][1] - f[0][0], f[0][2] - f[0][0]) + np.cross(f[0][2] - f[0][0], f[0][3] - f[0][0]))[2] < -.75 and .2 < sum(f[0])[1] / 4 < 2.35 and abs(sum(f[0])[0] / 4) < .5)]; done(name, .8, .5)
    tube([((0, .02, 0), .16), ((0, -.86, .04), .115)], "helm", n=5 if near else 4, kind=METAL, caps=(False, False)); hull([(x, y, z) for x in (-.12, .12) for y in (-1.10, -.84) for z in (-.10, .16)], "gold", kind=METAL); done(name + "_arm", .5, .6)
    blade([(.20, .12, .12, .05), (2.0, .10, .10, .04), (2.35, 0, 0, .01)], "blade1"); hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.34, .32, 0), (0, .16, .07), (0, .16, -.07), (0, .30, .0))], "gold", kind=METAL)
    if near: hull([(0, .16, 0), (.08, -.21, 0), (-.08, -.21, 0), (0, -.21, .08), (0, -.21, -.08), (0, -.32, 0)], "gold", kind=METAL)
    done(name + "_sword", .4, .7)
guard("guard", True); guard("far", False)
def plume(way, w=.13): tube([(p, r * w) for p, r in way], "plume", n=3, k=18)
def helmet(rows, cell="helm", n=6, sq=.25): loft(rings(rows, n, sq=sq), cell, kind=METAL, k=20)
def slit(y, w, h, z, cell="dark"): face([(-w, y, z), (w, y, z), (w, y + h, z), (-w, y + h, z)], cell, out=(0, 0, 1))
helmet([(-.06, .27, .28), (.34, .31, .33), (.56, .27, .28), (.66, .12, .13)]); slit(.27, .22, .075, .335); hull([(x, y, z) for x, y, z in ((-.045, -.04, .33), (.045, -.04, .33), (-.045, .60, .31), (.045, .60, .31), (0, .30, .40))], "gold", kind=METAL); hull([(x, y, z) for x, y, z in ((-.28, .37, .32), (.28, .37, .32), (-.28, .43, .32), (.28, .43, .32), (0, .40, .40))], "gold", kind=METAL); plume([((0, .62, 0), .7), ((0, .95, -.04), 1.5), ((0, 1.28, -.20), 1.5), ((0, 1.36, -.48), .8), ((0, 1.22, -.70), .1)]); done("helm0", .35, .6)
helmet([(-.08, .26, .27), (.30, .30, .32), (.58, .24, .27), (.74, .05, .08)]); slit(.26, .20, .09, .325); slit(-.06, .045, .36, .325); hull([(x, y, z) for x in (-.03, .03) for y, z in ((.55, .30), (.70, .28), (.98, .08), (.98, -.18), (.60, -.36), (.50, -.20))], "gold", kind=METAL); plume([((0, .90, .22), .4), ((0, 1.12, .0), 1.1), ((0, 1.02, -.34), 1.3), ((0, .58, -.56), 1.0), ((0, .10, -.58), .1)], .15); done("helm1", .35, .6)
helmet([(-.06, .26, .27), (.34, .31, .31), (.60, .22, .24), (.80, .02, .03)]); hull([(x, y, z) for x, y, z in ((-.29, .42, .18), (.29, .42, .18), (-.27, -.02, .18), (.27, -.02, .18), (0, .22, .72), (0, .46, .34), (0, .0, .36))], "black", W * 1.3, kind=METAL); [face([(s * .06, .29, .565), (s * .25, .27, .27), (s * .25, .34, .27), (s * .06, .35, .52)], "dark", out=(s * .8, .3, .6)) for s in (1, -1)]; plume([((0, .74, 0), .5), ((-.06, 1.10, -.04), 1.2), ((.10, 1.48, -.10), 1.2), ((-.04, 1.80, -.22), .1)]); done("helm2", .35, .6)
helmet([(-.08, .27, .28), (.32, .30, .32), (.58, .24, .25), (.68, .10, .11)]); slit(.25, .21, .08, .325); [hull([(s * x, y, z) for x, y, z in ((.30, .30, .10), (.30, .52, .06), (.36, .40, -.04), (.62, .98, -.20), (.44, .72, -.10), (.66, .72, -.26), (.60, .52, -.24))], "gold", kind=METAL) for s in (1, -1)]; plume([((0, .62, .10), .6), ((0, .92, .02), 1.4), ((0, .98, -.30), 1.4), ((0, .70, -.62), .9), ((0, .36, -.80), .1)]); done("helm3", .35, .6)
helmet([(-.08, .27, .27), (.34, .31, .31), (.52, .29, .29), (.64, .16, .16)]); slit(.24, .22, .085, .315); hoop([(.40, .325), (.50, .335)], "band", 8, 1); [(lambda i0, a: (blade([(0, .045, .045, .025), (.34, 0, 0, .01)], "gold"), turnto(i0, (sin(a) * .22, 1, cos(a) * .22), (sin(a) * .32, .49, cos(a) * .32), (sin(a), 0, cos(a)))))(len(Q), T * i / 7) for i in range(7)]; plume([((0, .62, 0), .8), ((0, 1.02, 0), 1.7), ((0, 1.40, .0), 1.2), ((0, 1.62, .0), .1)], .12); done("helm4", .35, .6)
hull = hull_
# ------------------------------------------------------------------ the lion's face the shout has: 1 = half a head wide, the jaw apart (its joint at 0)
def lion(cell, mane, locks, far, k=22, eye="gold", tooth="pale", gold=False):
    KD = METAL
    loft(rings([(-.62, .50, .56, 0, .10), (-.10, .70, .74, 0, .12), (.30, .64, .62, 0, .16), (.52, .46, .42, 0, .12), (.82, .33, .27, 0, .02), (1.10, .29, .21, 0, -.02), (1.20, .20, .13, 0, .0)], 6 if gold else 10, axis="z"), cell, k=k, kind=KD, caps=(False, True))
    hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.13, .20, 1.14), (.05, .06, 1.27), (.17, .10, 1.18), (.10, .24, 1.06))], "dark" if not gold else cell, W * (.7 if gold else 1), k=k)
    both([(x, y, z) for x, y, z in ((.10, .52, .62), (.46, .60, .44), (.62, .44, .22), (.12, .34, .74), (.48, .40, .52), (.30, .66, .34), (.10, .56, .36))], cell, W * 1.12, k=k, kind=KD)
    both([(x, y, z) for x, y, z in ((.03, -.02, 1.18), (.30, .02, 1.02), (.38, -.08, .76), (.36, -.34, .82), (.20, -.36, 1.08), (.04, -.20, 1.16), (.46, .04, .52), (.46, -.28, .52))], cell, W * 1.06, k=k, kind=KD)
    if not gold: both([(.16, -.26, 1.04), (.30, -.26, 1.0), (.22, -.26, .90), (.22, -.62, 1.0)], tooth, k=k)
    [face([(s * .16, .34, .70), (s * .43, .36, .52), (s * .44, .45, .50), (s * .20, .42, .66)], eye, kind=GEM, out=(s * .4, .1, 1)) for s in (1, -1)]
    both([(.52, .62, .06), (.82, .70, -.08), (.62, .92, -.10), (.80, .92, -.14), (.52, .70, -.22), (.80, .66, -.24)], cell, W * .9, k=k, kind=KD); hoop_ = [(-.30, .30), (.34, .30)]
    face([(-.30, -.30, .10), (.30, -.30, .10), (.30, .02, .95), (-.30, .02, .95)], "hot", out=(0, -1, 0), kind=GEM)
    for row, (n, r0, z0, L, w, back, ph) in enumerate(locks):
        for i in range(n):
            a = T * (i + ph) / n; low = max(0, -cos(a)); l = L * (1 + .22 * (i % 2) + .25 * low); i0 = len(Q); blade([(0, w * .8, w * .8, w * .5, 0, 0), (l * .45, w * 1.1, w * 1.1, w * .45, .04 * (-1) ** i, .05), (l, 0, 0, .01, .16 * (-1) ** i, -.14 * l)] if L > .7 else [(0, w, w, w * .5), (l, 0, 0, .01, .06 * (-1) ** i, 0)], mane, W * (1.0 - .16 * row), kind=KD); d = (sin(a), cos(a), back); turnto(i0, d, (sin(a) * r0 * .92, .10 + cos(a) * r0, z0), (0, 0, 1))
def jaw(cell, tooth="pale", gold=False):
    hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.40, .06, -.05), (.44, -.22, -.05), (.24, .02, .86), (.20, -.20, .84), (.14, -.02, .96), (.22, -.34, .30))], cell, W * .95, k=22, kind=METAL); face([(-.32, .075, .05), (.32, .075, .05), (.20, .05, .86), (-.20, .05, .86)], "hot", out=(0, 1, 0), kind=GEM); both([(.12, .0, .86), (.24, .0, .82), (.18, .0, .74), (.18, .34, .84)], tooth, k=22)
    for x, l in ((0, .62), (.17, .46), (-.17, .46)): i0 = len(Q); blade([(0, .13, .13, .09), (l * .5, .12, .12, .07), (l, 0, 0, .01)], cell, W * .8, kind=METAL); turnto(i0, (x * .8, -1, .10), (x, -.18, .72), (0, 0, 1))
lion("gem", "deep", ((11, .62, .02, .62, .24, -.10, .5), (12, .62, -.36, 1.22, .34, -.62, 0)), .7); done("lion", .7, .42); jaw("gem"); done("lion_jaw", .5, .5)
# the decree staff he breaks: one half, the broken end at 0, a gold lion's paw of a cap at the other; a thread of seal ribbon on it
lathe([(0, .045), (.62, .045)], "black", 6, kind=METAL, caps=(False, False)); hull([(0, -.10, 0), (.04, 0, .03), (-.045, .02, 0), (.0, .02, -.045), (.02, .06, .04)], "oak"); lathe([(.60, .07), (.66, .085), (.74, .05), (.84, .09), (.92, .01)], "gold", 6, kind=METAL); lathe([(.10, .06), (.18, .06)], "gold", 6, kind=METAL); done("staff", .3, .7)
# ================================================================== Blood Tithe: the collecting chest (its lid's joint at 0), the gold cup with lions, 1 high; coins
rad_ = lambda *g: math.radians(*g)
for z in (.62, -.62): face([(-1.0, .12, z), (1.0, .12, z), (1.05, 1.02, z * 1.04), (-1.05, 1.02, z * 1.04)], "oak", out=(0, 0, z), k=24)
for x in (1.0, -1.0): face([(x, .12, -.62), (x, .12, .62), (x * 1.05, 1.02, .645), (x * 1.05, 1.02, -.645)], "oak", W * .85, out=(x, 0, 0), k=24)
box(-.94, .94, .82, .86, -.56, .56, "coin", only=("+y",), k=10); box(-1.08, 1.08, 0, .16, -.70, .70, "iron", kind=METAL, only=AROUND, k=20); box(-1.08, 1.08, .92, 1.04, -.68, .68, "iron", W * 1.1, kind=METAL, only=AROUND, k=20)
for x0, x1, z0, z1 in ((-1.08, 1.08, .54, .68), (-1.08, 1.08, -.68, -.54), (-1.08, -.94, -.54, .54), (.94, 1.08, -.54, .54)): box(x0, x1, .8, 1.04, z0, z1, "iron", W * 1.1, kind=METAL, only=("+y",), k=20)
for z in (.54, -.54): face([(-.94, .8, z), (.94, .8, z), (.94, 1.04, z), (-.94, 1.04, z)], "oak", W * .6, out=(0, 0, -z), k=24)
for x in (-.62, .62): box(x - .10, x + .10, .10, 1.0, -.69, .69, "gold", kind=METAL, only=("-x", "+x", "+z", "-z"), k=20)
hull([(x, y, z) for x, y, z in ((-.20, .95, .64), (.20, .95, .64), (-.22, .56, .64), (.22, .56, .64), (0, .42, .64), (-.14, .90, .78), (.14, .90, .78), (-.14, .60, .78), (.14, .60, .78))], "gold", kind=METAL); face([(-.035, .60, .785), (.035, .60, .785), (.05, .82, .785), (-.05, .82, .785)], "dark", out=(0, 0, 1)); done("chest", .6, .55)
A = [rad(-4 + 188 * i / 6) for i in range(7)]
for a, b in zip(A, A[1:]): P = lambda t, x, r=.66: (x, .42 * sin(t) * r / .66, .66 + r * cos(t)); face([P(a, -1.04), P(a, 1.04), P(b, 1.04), P(b, -1.04)], "oak", out=(0, sin((a + b) / 2), cos((a + b) / 2)), k=24, along=(1, 0, 0)); face([P(a, -1.0, .6), P(a, 1.0, .6), P(b, 1.0, .6), P(b, -1.0, .6)], "velvet", W * .8, out=(0, -sin((a + b) / 2), -cos((a + b) / 2)), k=16); [hull([P(t, x + d, r) for t in (a, b) for d in (-.10, .10) for r in (.64, .71)], "gold", kind=METAL, k=20) for x in (-.62, .62)]
for s in (1, -1): hull([(s * 1.05 + d, .42 * sin(t) * .97, .66 + .64 * cos(t)) for t in A for d in (-.02, .03)], "iron", kind=METAL)
box(-.26, .26, .405, .47, .56, .76, "gold", kind=METAL, only=(*AROUND, "+y"), k=20); box(-.17, .17, .47, .475, .62, .70, "dark", only=("+y",)); done("chest_lid", .6, .6)
lathe([(0, .27), (.035, .28), (.07, .20), (.11, .075), (.20, .055), (.25, .10), (.29, .055), (.34, .09)], "gold", 10, kind=METAL, caps=(True, False)); lathe([(.34, .09), (.40, .25), (.52, .345), (.70, .37), (.90, .385)], "gold", 12, W * .95, kind=METAL, caps=(False, False)); hoop([(.90, .40), (1.0, .42), (1.0, .37)], "band", 12, 2); hoop([(.72, .355), (1.0, .37)], "deep", 12, 1, inside=True); hoop([(.44, .30), (.50, .345)], "band", 12, 2)
for i in range(3):                                                                  # three lions' heads with rings of rubies in their mouths
    i0 = len(Q); lion("gold", "gold", ((8, .60, .0, .62, .31, -.10, .5),), .7, eye="ruby", tooth="gold", gold=True); a = T * i / 3; shift(i0, (sin(a) * .375, .665, cos(a) * .375), rot("y", math.degrees(a)), .150)
for i in range(6): a = T * (i + .5) / 6; i0 = len(Q); hull([(0, .06, 0), (.045, 0, 0), (0, -.06, 0), (-.045, 0, 0), (0, 0, .04)], "ruby", kind=GEM); shift(i0, (sin(a) * .39, .80, cos(a) * .39), rot("y", math.degrees(a)))
done("cup", .35, .6)
# ================================================================== Thousand Cut: a rough ruby and the twelve pieces that are cut off it, each cut a plane; what is left is the cut stone (its middle at 0, 3.3 high); the sheath, its mouth at 0, down to -y
def corners(planes):
    out = []
    for i in range(len(planes)):
        for j in range(i):
            for k in range(j):
                M = np.array([planes[i][0], planes[j][0], planes[k][0]])
                if abs(np.linalg.det(M)) < 1e-3: continue
                x = np.linalg.solve(M, [planes[i][1], planes[j][1], planes[k][1]])
                if all(n @ x <= d + 1e-6 for n, d in planes) and not any(np.linalg.norm(x - y) < 1e-4 for y in out): out.append(x)
    return out
def jewel(pts, wide=.065, seed=0):
    """a cut stone: every facet has its own depth of red, a dark bevel along its edges, and a bright line where its upper edge takes the light; the shade is all the game needs (0 = black red, 1 = white)"""
    bm = bmesh.new(); [bm.verts.new(tuple(p)) for p in pts]; r = bmesh.ops.convex_hull(bm, input=bm.verts[:]); bmesh.ops.delete(bm, geom=list({g for g in r["geom_interior"] + r["geom_unused"] if isinstance(g, bmesh.types.BMVert)}), context="VERTS")
    bmesh.ops.dissolve_limit(bm, angle_limit=.03, verts=bm.verts[:], edges=bm.edges[:]); bmesh.ops.recalc_face_normals(bm, faces=bm.faces[:]); old = set(bm.verts); info = {f: (V(*f.normal), V(*f.calc_center_median())) for f in bm.faces}; g_ = np.random.RandomState(40 + seed)
    size = max(np.linalg.norm(V(*v.co)) for v in bm.verts); rims = bmesh.ops.inset_individual(bm, faces=bm.faces[:], thickness=wide * min(1, size), use_even_offset=True)["faces"]; uv = [(AT["ruby"][0] + 4, AT["ruby"][1] + 4)] * 4; keep = {}
    for f in rims:
        n = unit(V(*f.normal)); vs = list(f.verts); p = [V(*v.co) for v in vs]; mid = sum(p) / len(p); fn, fc = min(info.values(), key=lambda q: abs(q[0] @ (mid - q[1])) + 3 * (1 - q[0] @ n)); top = unit(mid - fc)[1]; hot = top > .72 and fn[1] > .1 or fn[1] > .95 and unit(mid - fc)[0] < -.3
        c = [(.98 if hot else .06) if v in old else (.80 if hot else .20) for v in vs]; p, c = (p, c) if len(p) == 4 else ([*p, p[2]], [*c, c[2]]); quad(p, uv, [W * x for x in c], GEM)
    inner = [f for f in bm.faces if f not in set(rims)]; tone = {}
    for f in inner: n = unit(V(*f.normal)); tone[f] = (.36 + .20 * g_.rand() + .20 * max(0, n @ unit(V(-.5, .65, .55))) + .10 * n[1], V(*f.calc_center_median()), g_.uniform(-1, 1), max(.2, max(np.linalg.norm(V(*v.co) - V(*f.calc_center_median())) for v in f.verts)))
    for f, (k, c0, w, big) in tone.items():
        vs = [V(*v.co) for v in f.verts]; sh = lambda x: W * np.clip(k + .20 * ((c0 - x)[1] + w * (x - c0)[0]) / big, .22, .84); n = len(vs)
        for i in range(1, n - 1, 2): q = [vs[0], vs[i], vs[i + 1], vs[min(i + 2, n - 1)]]; quad(q, uv, [sh(x) for x in q], GEM)
    bm.free()
ring_ = [T * (i + .5) / 6 for i in range(6)]; crown_ = [(V(cos(a) * .776, .631, sin(a) * .776), 1.47) for a in ring_]; deep_ = [(V(cos(a) * .755, -.656, sin(a) * .755), 1.18) for a in ring_]; crown_, deep_ = ([(n / np.linalg.norm(n), d / np.linalg.norm(n)) for n, d in x] for x in (crown_, deep_))
g = np.random.RandomState(12); cut_ = corners([(V(0, 1, 0), 1.1), *crown_, *deep_]); far_ = lambda n: max(n @ x for x in cut_)
rough = [(V(0, 1, 0), 1.1)] + [(n, far_(n) + g.uniform(.05, .20)) for n in [unit(V(cos(a), h, sin(a))) for a, h in ((.1, .25), (1.2, -.2), (2.2, .3), (3.3, -.25), (4.3, .2), (5.3, -.15))] + [unit(V(.3, -1, .1)), unit(V(-.6, -.8, .5)), unit(V(.4, -.8, -.7)), unit(V(-.6, .9, -.5)), unit(V(.7, .8, .5))]]
jewel(corners(rough), .05); done("ruby_rough", .8, 1); cuts = [*crown_, *deep_]; order = [0, 9, 4, 7, 2, 11, 5, 8, 1, 10, 3, 6]; now = list(rough)
for n, k in enumerate(order):
    c, d = cuts[k]; i0 = len(Q); pts = corners(now + [(-c, -d)]); jewel(pts, .05, n); mid = sum(pts) / len(pts); shift(i0, -mid); print("SLICE", n, [round(float(x), 2) for x in (*mid, *c)]); done(f"slice{n}", .3, 1); now.append((c, d))
    if n == 11: now += [(m, far_(m) - .10) for a in ring_ for m in (unit(V(cos(a + T / 12) * .66, .75, sin(a + T / 12) * .66)), unit(V(cos(a + T / 12) * .80, -.60, sin(a + T / 12) * .80)))]                    # the last cut also polishes the corners: a brilliant
    jewel(corners(now), .05, 20 + n); done(f"ruby{n}", .8, 1)
loft(rings([(.02, .062, .085), (-.95, .05, .07), (-1.28, .02, .03)], 6), "black", kind=METAL, k=22); loft(rings([(.05, .075, .10), (-.16, .075, .10)], 6), "gold", kind=METAL); loft(rings([(-.52, .07, .09), (-.60, .07, .09)], 6), "gold", kind=METAL); loft(rings([(-1.08, .058, .075), (-1.34, .01, .015)], 6), "gold", kind=METAL); hull([(.07, -.05, 0), (.10, -.10, 0), (.07, -.15, 0), (.08, -.10, .04), (.08, -.10, -.04)], "ruby", kind=GEM); done("sheath", .3, 1)
# ================================================================== Blood Banner: the gonfalon frame, 8 high; a war drum (its skins along z, 1 = half its width); a stick (its grip at 0)
for s in (1, -1):
    loft(rings([(0, .17, .17, s * 2.15, 0), (6.9, .11, .11, s * 2.15, 0)], 6), "black", kind=METAL, k=12, caps=(False, True)); lathe_ = [(.0, .34), (.16, .34), (.30, .20)]; i0 = len(Q); lathe(lathe_, "gold", 6, kind=METAL, caps=(False, False)); [(lambda j0: (lathe([(h, .15), (h + .08, .23), (h + .16, .15)], "gold", 6, kind=METAL, caps=(False, False))))(0) for h in (2.2, 4.6, 6.4)]; blade([(6.9, .10, .10, .08), (7.15, .22, .22, .09), (7.9, 0, 0, .01)], "gold"); shift(i0, (s * 2.15, 0, 0)); tube([((s * 2.1, 5.2, 0), .07), ((s * 2.75, 4.9, 0), .07), ((s * 3.05, 4.45, 0), .06)], "gold", n=5, kind=METAL)
loft(rings([(-2.75, .10, .10, 6.55, .10), (2.75, .10, .10, 6.55, .10)], 6, axis="x"), "gold", kind=METAL, k=16)
for s in (1, -1): i0 = len(Q); lathe([(0, .02), (.05, .15), (.20, .20), (.42, .02)], "ruby", 6, kind=GEM, caps=(False, False)); turnto(i0, (s, 0, 0), (s * 2.72, 6.55, .10))
i0 = len(Q); hoop([(0, .50), (.20, .54), (.20, .46)], "band", 10, 2)
for i in range(8): j0 = len(Q); h = (.62, .44)[i % 2]; blade([(0, .10, .10, .04), (h * .6, .13, .13, .04), (h, 0, 0, .01)], "gold"); a = T * i / 8; turnto(j0, (sin(a) * .3, 1, cos(a) * .3), (sin(a) * .50, .18, cos(a) * .50), (sin(a), 0, cos(a)))
shift(i0, (0, 6.92, .10)); lathe([(6.55, .02), (6.62, .20), (6.74, .10), (6.86, .14), (6.94, .50)], "gold", 8, kind=METAL, caps=(False, False)); shift(len(Q) - 32, (0, 0, .10)); done("frame", .9, .55)
n = 12; g = lambda z, r: [V(cos(T * (j + .5) / n) * r, sin(T * (j + .5) / n) * r, z) for j in range(n)]; loft([g(-.62, .86), g(-.25, 1.0), g(.25, 1.0), g(.62, .86)], "engraved", k=16, kind=METAL, caps=(False, False))
for z in (.62, -.62):
    e = 1 if z > 0 else -1; loft([g(z - .10 * e, .97), g(z + .02 * e, .97), g(z + .03 * e, .84)], "gold", kind=METAL, caps=(False, False)); x, y, a, b = AT["skin"]; q = g(z, .88); [fit([V(0, 0, z), q[j], q[(j + 1) % n], q[(j + 1) % n]], [(x + a / 2, y + b / 2), *[(x + a / 2 + (a / 2 - 1) * cos(T * (l + .5) / n), y + b / 2 - (b / 2 - 1) * sin(T * (l + .5) / n)) for l in (j, j + 1, j + 1)]], (0, 0, e), W * 1.05, MATTE) for j in range(n)]
for i in range(n // 2): a = T * (i + .25) / (n // 2); b = a + T / n; hull([(cos(a) * .99, sin(a) * .99, .56), (cos(b) * 1.03, sin(b) * 1.03, -.56), (cos(a + .09) * .99, sin(a + .09) * .99, .56), (cos(b + .09) * 1.03, sin(b + .09) * 1.03, -.56), (cos(a + .04) * .93, sin(a + .04) * .93, .5), (cos(b + .04) * .93, sin(b + .04) * .93, -.5)], "gold", kind=METAL)
done("drum", .6, .7); tube([((0, 0, 0), .055), ((0, 1.0, 0), .04)], "oak", n=5); lump((0, 1.10, 0), (.15, .17, .15), "velvet", 10, wild=.03); done("stick", .3, 1)
# ================================================================== Red Moon Slash: the moon (half its width 1), and when it is cut: the rear half with its flat glowing cut, the crescent (a bowl with a razor rim)
def sphere(cell, uu, vv, col=W, skip=0):
    bump = lambda a, h: 1 + .022 * sin(a * 3 + 1.3) * cos(h * 5) + .016 * sin(a * 7 - h * 4); f = lambda u, v: V(*(V(sin(u) * cos(v), sin(v), cos(u) * cos(v)) * bump(u, v))); carve(f, *uu, *vv, cell, col, kind=MATTE, deep=1.2)
E1 = lambda c: carve(lambda u, v: V(sin(u) * cos(v), sin(v), cos(u) * cos(v)) * (1 + .020 * sin(u * 3 + 1.3) * cos(v * 5) + .015 * sin(u * 7 - v * 4)), 18, 9, "moon", c, GEM, u=(-pi, pi), v=(-pi / 2, pi / 2), deep=1.0); E1(W * 1.0); done("moon", .8, 1)
carve(lambda u, v: V(sin(u) * cos(v), sin(v), cos(u) * cos(v)), 9, 9, "moon", W, GEM, u=(pi / 2, 3 * pi / 2), v=(-pi / 2, pi / 2), deep=1.0, sub=(.5, 0, .5, 1)); q = [V(cos(T * j / 18), sin(T * j / 18), 0) for j in range(18)]; x, y, a, b = AT["seam"]
for j in range(18): p0, p1 = q[j], q[(j + 1) % 18]; c0, c1, e0, e1, m0 = p0 * .93, p1 * .93, p0 * .52 + V(0, 0, -.05), p1 * .52 + V(0, 0, -.05), V(0, 0, .04); face([p0, p1, c1, c0], "gold", W * 1.1, out=(0, 0, 1), kind=GEM); uv = lambda n, z: (AT[n][0] + AT[n][2] / 2 + z[0] * AT[n][2] * .46, AT[n][1] + AT[n][3] / 2 - z[1] * AT[n][3] * .46); fit([c0, c1, e1, e0], [uv("wine", z) for z in (c0, c1, e1, e0)], (0, 0, 1), W * 1.1, GEM); fit([e0, e1, m0, m0], [uv("hot", z * 1.8) for z in (e0, e1, m0, m0)], (0, 0, 1), W * 1.1, GEM)
done("moon_rear", .8, 1)
A_, N_ = rad(120), 18; tip_ = V(0, sin(A_), -cos(A_)); C_ = V(0, 0, .40); r_ = np.linalg.norm(tip_ - C_); B_ = math.atan2(tip_[1], C_[2] - tip_[2])                    # seen from the side a clean crescent: razor edges behind and in front, thick in the middle, both horns forward
def sickle(i): f = i / N_ * 2 - 1; o = V(0, sin(A_ * f), -cos(A_ * f)); q = C_ + V(0, sin(B_ * f), -cos(B_ * f)) * r_; return o, q, o * .45 + q * .55, .30 * max(0, cos(pi / 2 * f)) ** .8
HOT = (AT["hot"][0] + AT["hot"][2] / 2, AT["hot"][1] + AT["hot"][3] / 2)                    # one place of the picture: its colours are its own, smooth from edge to edge
for i in range(N_):
    (o0, q0, m0, h0), (o1, q1, m1, h1) = sickle(i), sickle(i + 1); k = [1.0 - .35 * abs(j / N_ * 2 - 1) for j in (i, i + 1)]
    for s in (1, -1):
        x0, x1 = m0 + V(s * h0, 0, 0), m1 + V(s * h1, 0, 0); shin = lambda P, C: (lambda n: quad(*((P, [HOT] * 4, C) if n[0] * s > 0 else (P[::-1], [HOT] * 4, C[::-1])), GEM))(np.cross(P[2] - P[0], P[3] - P[1])); lo, hi, inn = V(.42, .05, .08), V(1, .42, .36), V(.80, .16, .18); shin([o0, o1, x1, x0], [lo, lo, hi * k[1], hi * k[0]]); shin([x0, x1, q1, q0], [hi * k[0], hi * k[1], inn, inn]); face([o0 * 1.045, o1 * 1.045, o1, o0], "gold", W * 1.25, GEM, out=(s, 0, 0))
done("crescent", .9, 1)
# ================================================================== Subjugation Order: a gauntlet of black steel; its fingers point along +y, the back of the hand looks along -z, the wrist at 0; every part of a finger starts at its joint
def plate(w0, w1, y0, y1, t0, t1, cell="black", col=W, bulge=.10): hull([(s * w, y, z) for s in (1, -1) for w, y, t in ((w0, y0, t0), (w1, y1, t1)) for z in (t, -t)] + [(s * w * .55, y, -t - bulge) for s in (1, -1) for w, y, t in ((w0, y0 + .02, t0), (w1, y1 - .02, t1))], cell, col, kind=METAL, k=20)
plate(.52, .80, 0, 1.50, .26, .27, "black", W, .12); hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.40, .15, -.36), (.62, 1.05, -.36), (.0, .02, -.40), (0, 1.22, -.44), (.30, .30, -.47), (.42, .95, -.48))], "engraved", kind=METAL, k=20); hull([(0, .85, -.47), (.16, .62, -.47), (0, .34, -.47), (-.16, .62, -.47), (0, .60, -.60)], "ruby", kind=GEM)
for i in range(4): x = (i - 1.5) * .41; hull([(x + dx, y, z) for dx, y, z in ((-.18, 1.36, -.30), (.18, 1.36, -.30), (-.15, 1.62, -.22), (.15, 1.62, -.22), (0, 1.50, -.50), (0, 1.72, -.34))], "gold", kind=METAL)
hull([(x, y, z) for x, y, z in ((.44, .10, .10), (.44, .10, -.24), (.95, .62, .20), (.95, .62, -.16), (.72, .98, .24), (.72, .98, -.20))], "black", W * .9, kind=METAL, k=20)
for i, (y0, y1, a, b) in enumerate(((.06, -.42, .56, .66), (-.34, -.84, .64, .78), (-.76, -1.30, .76, .94))): loft(rings([(y1, b, b * .72), (y0, a, a * .62)], 10), ("black", "engraved")[i % 2], W, kind=METAL, k=18, caps=(False, False)); loft(rings([(y1 - .03, b + .03, b * .72 + .03), (y1 + .08, b + .02, b * .72 + .02)], 10), "gold", kind=METAL, caps=(True, False) if i == 2 else (False, False))
loft(rings([(-1.98, 1.12, .92), (-1.90, 1.34, 1.12), (-1.62, 1.40, 1.18), (-1.32, 1.24, 1.0), (-1.24, 1.0, .80)], 12), "ermine", k=11, caps=(False, False)); loft(rings([(-3.6, 1.65, 1.5), (-2.9, 1.30, 1.15), (-1.92, 1.10, .92)], 12), "velvet", W * 1.1, k=11, caps=(False, False)); done("hand", .9, .5)
def bone(l, w, tip=False, name=""):
    hull([(s * w * a, y, z) for s in (1, -1) for a, y, z in ((1, .02, .75 * w), (1, .02, -.7 * w), (.9, l * .92, .68 * w), (.9, l * .92, -.62 * w), (.55, .06, -1.05 * w), (.5, l * .88, -.95 * w))] + ([(0, l * 1.30, .15 * w), (0, l * 1.05, -.8 * w)] if tip else []), "black", kind=METAL, k=20); hull([(s * w * a, y, z) for s in (1, -1) for a, y, z in ((1.12, -.05, .3 * w), (1.12, -.05, -.4 * w), (1.05, .16, -.4 * w), (1.0, .12, .3 * w), (.6, .0, -1.2 * w), (.45, .24, -1.12 * w))], "gold", kind=METAL, k=20)
    if tip: hull([(-.6 * w, l * .75, -.8 * w), (.6 * w, l * .75, -.8 * w), (-.5 * w, l * 1.05, -.62 * w), (.5 * w, l * 1.05, -.62 * w), (0, l * 1.55, -.10 * w), (0, l * .9, -1.05 * w)], "gold", kind=METAL)
    done(name, .5, .8)
bone(.72, .175, name="bone0"); bone(.52, .160, name="bone1"); bone(.40, .145, True, name="bone2")
loft(rings([(.20, .23, .20), (.36, .24, .21)], 8), "gold", W * 1.05, kind=METAL, k=20); hull([(x, y, z) for x, y, z in ((-.24, .10, -.20), (.24, .10, -.20), (-.24, .46, -.20), (.24, .46, -.20), (-.17, .14, -.40), (.17, .14, -.40), (-.17, .42, -.40), (.17, .42, -.40))], "gold", kind=METAL); hull([(-.13, .18, -.40), (.13, .18, -.40), (-.13, .38, -.40), (.13, .38, -.40), (0, .28, -.52)], "ruby", kind=GEM); done("ring", .5, 1)
write(sys.argv[1], sys.argv[2])
