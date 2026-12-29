"""Models the solid things of the Moonblade Dancer's four newer attacks in Blender (bpy), saves kit.blend beside this file and writes MoonbladeModels.java.
  <python with bpy> make_kit.py <MoonbladeModels.java to write> <magic_kit_moonblade.png>"""
from kitlib import *
def cuv(cell, u, v): x, y, a, b = AT[cell]; return (x + .3 + (a - .6) * u, y + .3 + (b - .6) * v)                # v from above
def ball(c, r, cell, n=7, col=W, rows=((-.72, .62), (0, 1), (.72, .62)), **q): loft([[(c[0] + r * w * math.cos(T * (j + .5) / n), c[1] + r * h, c[2] + r * w * math.sin(T * (j + .5) / n)) for j in range(n)] for i, (h, w) in enumerate(rows)], cell, col, **q)
# ================================================================== Crescent Rend: an upright crescent, its bow and its edge towards +z, the horns up, down and back; middle at 0, 4 high, 0.5 thick
N = 16; TH = [mix(-1.62, 1.62, i / N) for i in range(N + 1)]
def sec(a):
    k = max(0., math.cos(a / 1.62 * math.pi / 2)) ** .72; ou = V(0, 2.05 * math.sin(a), 2.05 * math.cos(a) - 1.15); inn = ou - V(0, math.sin(a * .82), math.cos(a * .82)) * (1.22 * k + .02); at = lambda q, x: inn + (ou - inn) * q + V(x, 0, 0)
    return [at(0, .16 * k), at(.10, .25 * k), at(.52, .20 * k), at(1, 0)], [at(0, -.16 * k), at(.10, -.25 * k), at(.52, -.20 * k), at(1, 0)]
S = [sec(a) for a in TH]; VV = (0, .14, .50, 1)
for i in range(N):
    for s in (0, 1):
        for j in range(3):
            p = [S[i][s][j], S[i][s][j + 1], S[i + 1][s][j + 1], S[i + 1][s][j]]; u0, u1 = i / N, (i + 1) / N; u0, u1 = (1 - u0, 1 - u1) if s else (u0, u1); uv = [cuv("blade", u0, VV[j]), cuv("blade", u0, VV[j + 1]), cuv("blade", u1, VV[j + 1]), cuv("blade", u1, VV[j])]
            c = [W * (.86 + .14 * abs(math.sin(TH[q] * 2))) for q in (i, i, i + 1, i + 1)]
            if (s == 0) != (np.cross(p[1] - p[0], p[3] - p[0])[0] > 0): p, uv, c = p[::-1], uv[::-1], c[::-1]
            quad(p, uv, c, METAL)
    face([S[i][0][0], S[i + 1][0][0], S[i + 1][1][0], S[i][1][0]], "violet", W * 1.1, out=(0, 0, -1))
for s in (1, -1): hull([(s * (.18 + d), .30 * math.cos(T * j / 8) * k, .22 + .30 * math.sin(T * j / 8) * k) for d, k in ((0, 1), (.12, .74)) for j in range(8)], "gold", kind=METAL, k=20)                     # the full moon set into its middle
done("crescent", .3, .7)
# ================================================================== Waxing Flourish: two sheaves of standing rice, the foot at y 0, the ears hang towards +z; a small red bowl with light in it
for nr, (h, L) in enumerate(((1.62, ((-.26, .10, .50, .62), (.24, .02, .62, .50), (.02, -.16, .40, .70))), (1.42, ((-.20, -.06, .66, .55), (.30, .12, .44, .66), (.06, .02, .56, .44))))):
    for x, z, out, down in L:
        k = R.uniform(.92, 1.06); a = V(x * .85, h * k * .80, z + .16); tube([((x * .25, 0, z * .3), .075), ((x * .5, h * .42, z * .6 + .02), .07), (a, .055)], "stalk", n=3, k=26, caps=(False, False)); tube([(a, .055), (a + V(x * .3, .34, out * .42), .13), (a + V(x * .6, .28 - down * .3, out * .95), .20), (a + V(x * .75, .22 - down, out * 1.18), .03)], "ear", n=3, k=24, caps=(False, False))
    for x, y, z in ((-.62, .95, .16), (.58, 1.12, -.10)):
        for q in (1, -1): face([(x * .12, .20, 0), (x * .12 + .12, .26, .04 * q), (x, y, z)], "leaf", out=(0, 0, q))
    done(f"rice{nr}", .4, .7)
loft(rings([(0, .20, .20), (.08, .20, .20), (.12, .28, .28), (.30, .52, .52), (.52, .60, .60)], 9), "red", k=18, kind=METAL, caps=(True, False)); loft(rings([(.52, .60, .60), (.50, .53, .53), (.40, .50, .50)], 9), "gold", k=18, caps=(False, False), inside=True); hull([(math.cos(T * j / 9) * .52, .44, math.sin(T * j / 9) * .52) for j in range(9)] + [(0, .47, 0)], "lit", kind=GEM); done("bowl", .3, .7)
# ================================================================== Waning Flurry: a folded letter; a moon rabbit in a stretched leap along +z (body, ears, the arms with the mallet each their own); a thick petal of metal
hull([(-.16, -.46, -.03), (.16, -.46, -.03), (.16, .46, -.03), (-.16, .46, -.03), (-.14, -.44, .04), (.14, -.44, .04), (.14, .44, .04), (-.14, .44, .04)], "paper", k=32); hull([(-.34, -.14, .02), (.30, .02, .02), (.36, .22, .02), (-.28, .06, .02), (-.30, -.10, .09), (.27, .04, .09), (.32, .18, .09), (-.25, .04, .09)], "paper", W * .9, k=32); hull([(-.34, -.14, -.02), (.30, .02, -.02), (.36, .22, -.02), (-.28, .06, -.02), (-.30, -.10, -.08), (.27, .04, -.08), (.32, .18, -.08), (-.25, .04, -.08)], "paper", W * .84, k=32)
ball((.02, .05, .10), .085, "cord", 6); done("letter", .3, .7)
def ell(rows, n): return [[(mx + a * math.cos(T * (j + .5) / n), y + b * math.sin(T * (j + .5) / n), z) for j in range(n)] for z, y, a, b, mx in rows]      # rings along z
loft(ell([(-.62, .04, .12, .12, 0), (-.44, .06, .27, .28, 0), (-.08, .08, .28, .29, 0), (.26, .10, .22, .23, 0), (.46, .16, .15, .16, 0)], 6), "fur", k=24); loft(ell([(.38, .27, .13, .13, 0), (.54, .30, .22, .20, 0), (.74, .27, .19, .17, 0), (.92, .20, .09, .08, 0)], 6), "fur", W * 1.06, k=24)
ball((0, .16, -.70), .16, "belly", 5); hull([(-.035, .20, .92), (.035, .20, .92), (0, .15, .95), (0, .19, .87)], "pink")
for s in (1, -1):
    hull([(s * .188, .30, .62), (s * .208, .30, .70), (s * .150, .30, .80), (s * .200, .37, .69), (s * .205, .24, .70)], "eye", kind=GEM)
    hull([(s * x, y, z) for x, y, z in ((.18, .18, -.08), (.35, .08, -.24), (.18, -.14, -.16), (.20, .20, -.50), (.33, .0, -.52), (.18, -.10, -.54))], "fur", W * .96, k=24)                 # the strong thigh and the long foot thrown back
    tube([((s * .25, 0, -.46), .10), ((s * .27, -.10, -.86), .075), ((s * .25, -.02, -1.22), .07)], "belly", W * .95, n=3)
done("rabbit", .4, .6)
for s in (1, -1): hull([(s * .09 + s * x, y, z) for x, y, z in ((-.04, 0, .05), (.05, 0, .05), (-.07, .34, -.10), (.11, .34, -.08), (.03, .80, -.42), (0, 0, -.04), (.02, .36, -.17))], "fur", W * 1.05, k=24); face([(s * .09 - .03, .10, .02), (s * .09 + .05, .10, .02), (s * .12 + .05, .36, -.075), (s * .12 - .05, .36, -.075)], "pink", out=(0, .4, 1))
done("ears", .3, .7)
for s in (1, -1): tube([((s * .15, 0, 0), .085), ((s * .13, .14, .26), .07), ((s * .04, .12, .44), .06)], "belly", n=3)
tube([((0, -.20, .44), .05), ((0, .80, .46), .055)], "wood", W * .8, n=4, k=20); g = lambda x, q: [(x, .98 + q * math.sin(T * (j + .5) / 7), .46 + q * math.cos(T * (j + .5) / 7)) for j in range(7)]
loft([g(-.46, .27), g(-.32, .29)], "cord", k=20, caps=(True, False)); loft([g(-.32, .285), g(.32, .285)], "wood", k=20, caps=(False, False)); loft([g(.32, .29), g(.46, .27)], "cord", k=20, caps=(False, True)); done("mallet", .3, .65)
hull([(0, -.5, 0), (-.20, -.06, .02), (.20, -.06, .02), (-.17, .22, -.02), (.17, .22, -.02), (0, .52, .06), (0, 0, .13), (0, .02, -.08)], "petal", k=30, melt=.02); done("chip", .3, .8)
# ================================================================== Full Moon Reverie: the table (3 wide), dumplings on a red stand, the vase with pampas grass, two clouds; the moon itself with a radius of 1
box(-1.55, 1.55, .92, 1.10, -.62, .62, "lacquer", k=18, kind=METAL); box(-1.42, 1.42, .80, .92, -.52, .52, "red", k=18, only=("+z", "-z", "+x", "-x"))
for x in (1, -1):
    for z in (1, -1): loft([[(x * (cx + a * p), y, z * (cz + a * q)) for p, q in ((-1, -1), (1, -1), (1, 1), (-1, 1))][::(1 if x * z > 0 else -1)] for y, cx, cz, a in ((-.25, 1.46, .55, .09), (.12, 1.50, .58, .13), (.42, 1.30, .42, .10), (.84, 1.36, .46, .15))], "lacquer", W * 1.25, k=18, kind=METAL, caps=(False, False))
done("table", .6, .6)
box(-.48, .48, .28, .38, -.48, .48, "red", k=20, kind=METAL); box(-.30, .30, 0, .28, -.30, .30, "wood", W * .9, k=20, only=("+z", "-z", "+x", "-x"))
D = ((-.55, .70), (.10, 1), (.72, .66)); [ball((x * .29, .52, z * .29), .165, "dumpling", 6, W * R.uniform(.95, 1.03), rows=D, caps=(False, True)) for x in (-1, 0, 1) for z in (-1, 0, 1) if (x, z) != (0, 0)]; [ball((x * .15, .77, z * .15), .17, "dumpling", 6, rows=D, caps=(False, True)) for x in (-1, 1) for z in (-1, 1)]; ball((0, 1.03, 0), .18, "dumpling", 7, rows=D, caps=(False, True)); done("dumplings", .3, .72)
g = rings([(0, .20, .20), (.16, .34, .34), (.46, .40, .40), (.74, .24, .24), (.86, .15, .15), (.98, .21, .21)], 8)
for i in range(5):
    for j in range(8): p = [g[i][j], g[i][(j + 1) % 8], g[i + 1][(j + 1) % 8], g[i + 1][j]]; h = [q[1] / .98 for q in p]; f = (j % 4) / 4; uv = [cuv("vase", f + (.25 if k in (1, 2) else 0), 1 - h[k]) for k in range(4)]; quad(p[::-1], uv[::-1], W * (.82 + .25 * abs(math.cos(T * j / 8))), METAL)
done("vase", .3, .75)
for x, z, h, l in ((.05, .02, 1.75, .62), (-.42, .10, 1.45, .50), (.50, -.08, 1.40, .52), (-.16, -.30, 1.95, .55), (.30, .28, 1.12, .42)):
    top = V(x * 1.0, h, z); tube([((x * .12, 0, z * .1), .028), ((x * .55, h * .6, z * .6), .026), (top, .03)], "stalk", W * .8, n=3, caps=(False, False)); d = V(x * .9 + (.12 if x >= 0 else -.12), 0, z * .4); tube([(top - V(0, .10, 0), .05), (top + d * .35 + V(0, l * .45, 0), .155), (top + d * .95 + V(0, l * .72, 0), .125), (top + d * 1.7 + V(0, l * .60, 0), .015)], "pampas", n=4, k=26, caps=(False, False))
for x, y, z in ((-.80, .85, .2), (.86, .70, .1), (.2, .8, .7)): [face([(-.03, .05, 0), (.03, .05, 0), (x, y, z)], "leaf", W * .8, out=(q * .2, 0, q)) for q in (1, -1)]
done("pampas", .4, .7)
for nr, L in enumerate(([(-1.7, 0, 0, .75, .34), (-.75, .28, .05, 1.0, .52), (.45, .10, .10, 1.25, .46), (1.75, -.08, 0, .85, .30)], [(-1.3, -.05, 0, .9, .34), (-.1, .22, .06, 1.05, .48), (1.2, .04, 0, .95, .34)])):
    for x, y, z, a, b in L: loft(rings([(y - b, a * .70, a * .34, x, z), (y - b * .25, a, a * .50, x, z), (y + b * .45, a * .86, a * .44, x, z), (y + b, a * .45, a * .22, x, z)], 7, sq=.2), "cloud", k=12)
    done(f"cloud{nr}", .8, .6)
nu, nv = 16, 9; pt = lambda i, j: V(math.sin(T * i / nu) * math.cos(math.pi * (j / nv - .5)), math.sin(math.pi * (j / nv - .5)), math.cos(T * i / nu) * math.cos(math.pi * (j / nv - .5)))
for i in range(nu):
    for j in range(nv):
        p = [pt(i, j), pt(i + 1, j), pt(i + 1, j + 1), pt(i, j + 1)]; front = sum(q[2] for q in p) > 0; g = lambda q: math.acos(min(1, abs(q[2]))) / (math.pi / 2) / max(1e-6, math.hypot(q[0], q[1])); uv = [cuv("moon", .5 + .5 * q[0] * g(q) * (1 if front else -1), .5 - .5 * q[1] * g(q)) for q in p]; quad(p, uv, [W] * 4, GEM)
done("moon", .1, 1)
# ================================================================== Waxing Flourish again, over the two sheaves above: one tall stem of rice each, two leaves, and an ear of single grains in pairs that hangs in a bow towards +z (the old loop stays so that the dice for the rest fall the same)
for nr, (h, bow, pairs) in enumerate(((1.95, .95, 5), (1.75, .80, 5))):
    way = [V(0, 0, 0), V(.03, h * .55, .05), V(0, h * .92, .22), V(0, h, .22 + bow * .42), V(0, h * .84, .22 + bow * .85), V(0, h * .58, .22 + bow)]
    tube([(way[0], .055), (way[1], .045), (way[2], .035), (way[3], .02)], "leaf", W * .92, n=3, k=26, caps=(False, False))
    def bend(f): f = min(2.999, max(0, f) * 3); i = int(f); return way[2 + i] * (1 - f + i) + way[3 + i] * (f - i)
    for i in range(pairs):
        f = .02 + .84 * i / (pairs - 1); c = bend(f); d = unit(bend(f + .12) - bend(f - .05))
        for s in (1, -1):
            o = unit(d + V(s * .75, .10, .25 * s)); g = c + V(s * .04, 0, 0); m = g + o * .17; t = unit(np.cross(o, V(.2, 1, .3))); b = np.cross(o, t); hull([g, g + o * .42, *[m + (t * math.cos(T * j / 3) + b * math.sin(T * j / 3)) * .098 for j in range(3)]], "gold", W * (1.12 if s > 0 else 1.0), k=22)
    for x, y, z, u in ((-.62, h * .74, -.12, .18), (.55, h * .60, .30, .30)):
        face([(x * .02 - .05, u, 0), (x * .02 + .05, u, 0), (x * .55 + .05, y, z * .5), (x * .55 - .05, y, z * .5)], "leaf", W * 1.1, out=(0, 0, 1)); face([(x * .55 - .05, y, z * .5), (x * .55 + .05, y, z * .5), (x, y * .82, z)], "leaf", W * 1.1, out=(0, 0, 1))
    done(f"rice{nr}", .4, .7)
write(sys.argv[1], sys.argv[2], "The things of the Moonblade Dancer's four newer attacks")
