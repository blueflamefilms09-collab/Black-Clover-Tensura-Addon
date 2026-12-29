"""Models the solid things of the Titan of Ash's ten attacks in Blender (bpy), saves kit.blend beside this file and writes TitanModels.java.
  <python with bpy> make_kit.py <TitanModels.java to write> <magic_kit_titan.png>"""
from kitlib import *
at = lambda a, r, y: V(math.sin(a) * r, y, math.cos(a) * r)
# ================================================================== The Walls Remember: a curved piece of city wall, 62 degrees of a circle of 9 blocks, 7 high, its middle towards +z, the circle's middle at 0. On both sides a ledge (1.75) with a deep band behind it for the carved people (1.75 to 5.2)
HALF, SEG, RI, RO = math.radians(31), 5, 8.55, 9.55
def strip(r, y0, y1, side, cell, k=14, col=W, r1=None, segs=SEG, half=HALF, kind=MATTE):
    for i in range(segs): a, b = mix(-half, half, i / segs), mix(-half, half, (i + 1) / segs); face([at(a, r, y0), at(b, r, y0), at(b, r1 or r, y1), at(a, r1 or r, y1)], cell, col, kind, k, out=V(math.sin((a + b) / 2) * side, 0 if r1 is None or abs(y1 - y0) > .1 else 1, math.cos((a + b) / 2) * side), tint=.04)
for s, r in ((1, RO), (-1, RI)):
    strip(r + s * .22, -.6, 1.0, s, "ashlar"); strip(r + s * .22, 1.0, 1.75, s, "meander", 16 / .75); 
    for i in range(SEG):                                                             # the ledge and the shadow under the cornice
        a, b = mix(-HALF, HALF, i / SEG), mix(-HALF, HALF, (i + 1) / SEG); face([at(a, r + s * .22, 1.75), at(b, r + s * .22, 1.75), at(b, r - s * .20, 1.75), at(a, r - s * .20, 1.75)], "pale", W * .9, out=(0, 1, 0))
    strip(r - s * .20, 1.75, 5.25, s, "voussoir", 9, W * .72); strip(r + s * .18, 5.25, 5.95, s, "meander", 16 / .7); strip(r + s * .02, 5.95, 6.45, s, "ashlar"); done("wall_out" if s > 0 else "wall_in", 1.4, .5)
for i in range(SEG): a, b = mix(-HALF, HALF, i / SEG), mix(-HALF, HALF, (i + 1) / SEG); face([at(a, RI - .02, 6.45), at(b, RI - .02, 6.45), at(b, RO + .02, 6.45), at(a, RO + .02, 6.45)], "ash", out=(0, 1, 0))
def curved(a, b, r0, r1, y0, y1, cell, dy=(0, 0), faces="ioabt", **q):
    m = (a + b) / 2; o = V(math.sin(m), 0, math.cos(m)); s = V(math.cos(m), 0, -math.sin(m)); c = lambda t, r, y: at(t, r, y + (dy[t == b] if y == y1 else 0))
    for n, f, d in (("i", (c(a, r0, y0), c(b, r0, y0), c(b, r0, y1), c(a, r0, y1)), -o), ("o", (c(a, r1, y0), c(b, r1, y0), c(b, r1, y1), c(a, r1, y1)), o), ("a", (c(a, r0, y0), c(a, r1, y0), c(a, r1, y1), c(a, r0, y1)), -s), ("b", (c(b, r0, y0), c(b, r1, y0), c(b, r1, y1), c(b, r0, y1)), s), ("t", (c(a, r0, y1), c(a, r1, y1), c(b, r1, y1), c(b, r0, y1)), V(0, 1, 0))):
        if n in faces: face(f, cell, out=d, **q)
for i, h, dy in ((0, 1.0, (0, 0)), (1, .95, (0, -.45)), (3, 1.0, (0, 0)), (5, 1.0, (0, .0))): a = mix(-HALF, HALF, (i + .22) / 6); b = mix(-HALF, HALF, (i + .78) / 6); curved(a, b, RI + .08, RO - .08, 6.45, 6.45 + h, "ashlar", dy)
for s in (1, -1): a, b = sorted((s * (HALF - .01), s * (HALF + .115))); curved(a, b, RI - .42, RO + .42, -.6, 7.35, "ashlar", faces="ioab"); curved(a - .012, b + .012, RI - .58, RO + .58, 7.35, 7.85, "meander", faces="ioabt");
done("wall_top", 1.4, .5)
# ------------------------------------------------------------------ the people in the stone, about 3 blocks high, their backs at z 0, looking along +z; heads and shield arms apart, so that they can move
P = dict(col=W, k=14, skip=(0, 0, -1), tint=.03, melt=.55)
def legs(x0, w, h, cell="fig"):
    for s in (1, -1): x = s * x0; f = [[(x - w, y, z), (x + w, y, z)] for y, z in ((0, .46), (h, .32))]; face([f[0][0], f[0][1], f[1][1], f[1][0]], cell, W, k=14, out=(0, 0, 1), tint=.03); [face([(x + d * w, 0, .46), (x + d * w, 0, 0), (x + d * w, h, 0), (x + d * w, h, .32)], cell, W * .92, k=14, out=(d, 0, 0), tint=.03) for d in (1, -1)]
legs(.22, .19, .95); hull([(x, y, z) for x, y, z in ((-.46, .78, 0), (.46, .78, 0), (-.50, .78, .34), (.50, .78, .34), (-.34, 1.42, .34), (.34, 1.42, .34), (-.36, 1.42, 0), (.36, 1.42, 0))], "strap", V(1, .95, .9), k=18, melt=.45, skip=(0, 0, -1)); hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.34, 1.38, 0), (.34, 1.38, .36), (.54, 2.22, .38), (.56, 2.22, 0))], "fig", **P); hull([(x, y, z) for x, y, z in ((-.66, 2.18, 0), (-.38, 2.42, 0), (-.40, 2.30, .42), (-.74, .7, 0), (-.46, .6, .10))], "cloth", W * .95, skip=(0, 0, -1)); hull([(x, y, z) for x, y, z in ((-.52, 2.2, .1), (-.80, 1.50, .2), (-.60, 1.35, .46), (-.40, 1.5, .44), (-.46, 2.1, .42))], "fig", **P)
tube([((-.62, .0, .44), .045), ((-.62, 3.3, .44), .04)], "bark", n=3, caps=(False, False)); hull([(-.62, 3.75, .44), (-.77, 3.30, .44), (-.47, 3.30, .44), (-.62, 3.36, .54)], "bronze", kind=METAL, skip=(0, 0, -1)); done("soldier", .5, .5)
legs(.20, .17, .7); hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.60, .55, 0), (.56, .55, .42), (.50, 1.5, .52), (.58, 1.5, 0), (.52, 2.05, .40), (.52, 2.2, 0))], "fig", **P); face([(-.40, .45, .50), (.40, .45, .50), (.34, 1.75, .58), (-.34, 1.75, .58)], "sand", out=(0, 0, 1)); hull([(x, y, z) for x, y, z in ((-.50, 2.1, .1), (-.84, 1.6, .2), (-.66, 1.45, .1), (-.40, 1.30, .62), (-.30, 1.48, .66), (-.46, 2.05, .40))], "fig", **P); done("baker", .5, .5)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.42, 0, 0), (.42, 0, .36), (.26, 1.0, .32), (.30, 1.15, 0))], "cloth", V(1.0, .98, .95), skip=(0, 0, -1)); hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.24, .9, 0), (.24, .9, .32), (.30, 1.45, .28), (.32, 1.5, 0))], "fig", **P); done("child", .5, .5)
hull([(x, y, z) for x, y, z in ((-.62, 0, 0), (-.62, 0, .5), (-.70, .55, .08), (-.62, .62, .42), (.30, 0, 0), (.30, 0, .46), (.40, 1.15, .06), (.32, 1.15, .42), (.56, .85, .25), (-.1, 1.0, .1), (-.1, .95, .42))], "fur", V(1.0, .98, .95), skip=(0, 0, -1)); [box(x, x + .17, 0, .7, z, z + .17, "fur", only=("-x", "+x", "+z")) for x, z in ((.18, .34), (.40, .24))]; tube([((-.6, .15, .3), .10), ((-1.0, .25, .34), .08), ((-1.12, .62, .30), .04)], "fur", n=4); done("dog", .4, .5)
hull([(x, y, z) for x, y, z in ((-.22, -.1, -.2), (-.22, -.1, .22), (.18, -.08, -.2), (.18, -.08, .22), (-.24, .36, -.2), (-.24, .36, .2), (.20, .36, -.18), (.20, .36, .18))], "fur", W); hull([(.15, -.08, -.12), (.15, -.08, .12), (.15, .16, -.12), (.15, .16, .12), (.62, -.04, -.08), (.62, -.04, .08), (.62, .10, -.07), (.62, .10, .07)], "fur", W * .9); [hull([(-.12, .34, s * .20), (.06, .34, s * .20), (-.05, .30, s * .28), (-.10, .02, s * .34), (.05, .0, s * .32)], "fur", W * .62) for s in (1, -1)]; face([(.60, .02, .09), (.60, .02, -.09), (.64, .13, -.07), (.64, .13, .07)], "dark", out=(1, 0, 0)); [face([(.10, .17, s * .215), (.18, .17, s * .205), (.18, .26, s * .205), (.10, .26, s * .215)], "gold", kind=GEM, out=(0, 0, s)) for s in (1, -1)]; done("dog_head", .3, .5)
def eyes(y, z, x=.11): [face([(s * x - .055, y - .04, z), (s * x + .055, y - .04, z), (s * x + .055, y + .04, z), (s * x - .055, y + .04, z)], "gold", kind=GEM, out=(0, 0, 1)) for s in (1, -1)]
def nose(z, k=1.): [face([(0, .0, z + .11 * k), (s * .06 * k, .0, z - .03), (s * .03, .22, z - .02), (0, .22, z + .02)], "fig", W * (1.0 if s > 0 else .84), out=(s, 0, .4)) for s in (1, -1)]
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.14, -.12, .17), (.23, .30, .23), (.22, .34, -.2), (.16, -.12, -.2))], "fig", W, tint=.03, melt=.45); hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.28, .22, .28), (.26, -.06, -.28), (.22, .54, .14), (.22, .54, -.18))], "bronze", kind=METAL, melt=.5); hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.05, .50, .32), (.05, 1.0, .12), (.05, .80, -.42), (.05, .10, -.44))], "cloth", W, k=22); nose(.24); eyes(.15, .245); done("head_soldier", .3, .55)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.18, -.12, .19), (.25, .32, .22), (.23, .34, -.2), (.20, -.10, -.2))], "fig", W, tint=.03, melt=.45); hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.27, .30, .25), (.27, .30, -.25), (.42, .52, .24), (.42, .52, -.26), (.26, .74, .14), (.26, .74, -.16))], "sand", W); nose(.24); eyes(.16, .25); done("head_baker", .3, .55)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.12, -.10, -.1), (.12, -.10, .16), (.23, .06, .22), (.23, .30, .20), (.21, .0, -.2))], "fig", W, tint=.03, melt=.45); hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.25, .24, .23), (.27, .06, -.05), (.26, .06, -.26), (.24, .46, .10), (.22, .46, -.2), (.08, .54, -.05))], "straw", W * .8, melt=.5); nose(.22, .8); eyes(.15, .232, .10); done("head_child", .3, .55)
def disc(r, bulge, cell, rim, n=10, kind=METAL, y=0.):
    x, yy, a, b = AT[cell]; g = [V(math.cos(T * (j + .5) / n) * r, math.sin(T * (j + .5) / n) * r + y, 0) for j in range(n)]; u = lambda p: (x + a / 2 + p[0] / r * (a / 2 - .6), yy + b / 2 - (p[1] - y) / r * (b / 2 - .6))
    for j in range(0, n, 2): p = [V(0, y, bulge), g[j], g[(j + 1) % n], g[(j + 2) % n]]; quad(p, [u(q) for q in p], W, kind)
    for j in range(n): k = (j + 1) % n; face([g[k], g[j], g[j] + V(0, 0, -rim), g[k] + V(0, 0, -rim)], "rim", W * .9, kind, out=(g[j] + g[k]) / 2 - V(0, y, 0))
disc(.88, .22, "shield", .10, 8); done("shield", .3, .7)
disc(.80, .06, "log", .12, 8, MATTE); [hull([(x + a, y + b, z) for a, b, z in ((-.25, -.14, .05), (.25, -.14, .05), (.25, .14, .05), (-.25, .14, .05), (-.14, 0, .27), (.14, 0, .27))], "bread", skip=(0, 0, -1)) for x, y in ((-.30, .18), (.28, .26), (.02, -.28))]; done("tray", .3, .6)
# ------------------------------------------------------------------ the thin coat of stone a friend gets: plates that lie round a body of 1.9 blocks, open below
def shell(rows, a0, a1, n, cell, thick=.07, **q):
    g = [[V(math.sin(mix(a0, a1, i / n)) * r, y, math.cos(mix(a0, a1, i / n)) * r * z) for i in range(n + 1)] for y, r, z in rows]
    for a, b in zip(g, g[1:]):
        for i in range(n): m = sum((a[i], a[i + 1], b[i], b[i + 1])) / 4; face([a[i], a[i + 1], b[i + 1], b[i]], cell, out=(m[0], 0, m[2]), **q)
for a in (0, math.pi): shell([(.75, .47, .8), (1.15, .50, .86), (1.52, .54, .80)], a - 1.46, a + 1.46, 4, "marble", k=20); shell([(.12, .56, .95), (.45, .54, .92), (.74, .49, .85)], a - 1.38, a + 1.38, 3, "voussoir", k=22, col=W * .95)
for s in (1, -1): hull([(s * x, y, z) for x, y, z in ((.40, 1.60, .22), (.40, 1.60, -.22), (.76, 1.46, .26), (.76, 1.46, -.26), (.80, 1.18, .22), (.80, 1.18, -.22), (.52, 1.68, 0), (.74, 1.60, 0))], "marble", W, k=20); face([(s * .82, 1.22, .10), (s * .82, 1.22, -.10), (s * .79, 1.42, -.10), (s * .79, 1.42, .10)], "gold", kind=GEM, out=(s, 0, 0))
for a in (0, math.pi): c, z = (1, .478) if a == 0 else (-1, -.478); [face([(c * x0 - .035, y0, z * k0), (c * x0 + .035, y0, z * k0), (c * x1 + .03, y1, z * k1), (c * x1 - .03, y1, z * k1)], "gold", kind=GEM, out=(0, 0, c)) for x0, y0, k0, x1, y1, k1 in ((-.10, .82, .98, .06, 1.10, 1.05), (.06, 1.10, 1.05, -.04, 1.42, 1.0))]
done("coat", .5, .6)
# ------------------------------------------------------------------ broken stones for all of them: a squared block with its corners off, a chip of a carved thing, a long splinter; about 1 block
hull([(x + R.uniform(-.07, .07), y + R.uniform(-.06, .06), z + R.uniform(-.07, .07)) for x in (-.5, .5) for y in (-.34, .34) for z in (-.4, .4) if (x, y, z) != (.5, .34, .4)] + [(.22, .36, .4), (.5, .05, .4), (.5, .34, .12)], "ashlar", W, tint=.08); done("stone0", .3, .8)
lump((0, 0, 0), (.46, .36, .42), "marble", 11, W, tint=.10, wild=.2); done("stone1", .3, .8)
hull([(-.62, -.2, -.2), (-.55, .2, -.22), (-.58, -.16, .24), (-.40, .24, .2), (.5, -.22, -.16), (.62, .12, -.1), (.42, .20, .16), (.56, -.12, .2)], "ashlar", W * .94, tint=.08); done("stone2", .3, .8)
# ================================================================== The Aqueduct Comes Down: pieces 4.6 long bays are put together from, the line runs along z; each one's middle at 0, so that it can tumble
def arch(r, spring, top, half, hw, n, ring=.30, ring_out=.07, k=11.):
    """from the crown (z 0) to the middle of the pier (z half): the stones of the ring, the wall above it, the underside"""
    a = [math.pi / 2 * i / n for i in range(n + 1)]; p = [(r * math.sin(x), spring + r * math.cos(x)) for x in a]; q = [((r + ring) * math.sin(x), spring + (r + ring) * math.cos(x)) for x in a]
    for s in (1, -1):
        x, X = s * hw, s * (hw + ring_out)
        for i in range(n):
            face([(X, p[i + 1][1], p[i + 1][0]), (X, p[i][1], p[i][0]), (X, q[i][1], q[i][0]), (X, q[i + 1][1], q[i + 1][0])], "pale", W * (1 if i % 2 else .84), out=(s, 0, 0), k=k)
            face([(x, q[i + 1][1], q[i + 1][0]), (x, q[i][1], q[i][0]), (x, top, q[i][0]), (x, top, q[i + 1][0] if i < n - 1 else half)] if i < n - 1 else [(x, spring, half), (x, q[i][1], q[i][0]), (x, top, q[i][0]), (x, top, half)], "ashlar", out=(s, 0, 0), k=k)
    for i in range(n): face([(-hw - ring_out, p[i + 1][1], p[i + 1][0]), (hw + ring_out, p[i + 1][1], p[i + 1][0]), (hw + ring_out, p[i][1], p[i][0]), (-hw - ring_out, p[i][1], p[i][0])], "voussoir", W * .62, out=(0, -1, -.3), k=k)
box(-1.12, 1.12, -.3, 3.05, -.60, .60, "ashlar", only=("-x", "+x", "-z", "+z"), k=13); box(-1.32, 1.32, -.3, .55, -.80, .80, "pale", only=("-x", "+x", "-z", "+z", "+y")); box(-1.30, 1.30, 3.05, 3.38, -.78, .78, "meander", W * .95, k=16); done("aq_pier", 1., .45)
arch(1.70, 3.38, 5.35, 2.3, 1.12, 5); box(-1.36, 1.36, 5.35, 5.78, 0, 2.3, "meander", k=16); face([(-1.1, 3.4, 2.3), (1.1, 3.4, 2.3), (1.1, 5.35, 2.3), (-1.1, 5.35, 2.3)], "crust", W * .8, out=(0, 0, 1)); face([(-1.1, 5.08, 0), (1.1, 5.08, 0), (1.1, 5.35, 0), (-1.1, 5.35, 0)], "crust", W * .8, out=(0, 0, -1)); shift(0, (0, -4.6, -1.2)); done("aq_arch", 1., .45)
i0 = len(Q); arch(.80, 7.0, 8.30, 1.15, .92, 3, .22, .06); L = len(Q); [Q.append(([V(1, 1, -1) * x for x in p[::-1]], uv[::-1], c[::-1], a, k)) for p, uv, c, a, k in Q[i0:L]]
for z0, z1 in ((-1.15, -.80), (.80, 1.15)): box(-.92, .92, 5.78, 7.0, z0, z1, "ashlar", only=("-x", "+x", "+z" if z0 < 0 else "-z"), k=13); box(-1.02, 1.02, 6.82, 7.02, z0 - (.08 if z0 > 0 else 0), z1 + (.08 if z0 < 0 else 0), "pale", W * .9, only=("-x", "+x", "+z" if z0 < 0 else "-z"))
[face([(-.9, 5.8, z), (.9, 5.8, z), (.9, 8.3, z), (-.9, 8.3, z)], "crust", W * .8, out=(0, 0, z)) for z in (-1.15, 1.15)]; shift(0, (0, -7.2, 0)); done("aq_upper", .8, .45)
for s in (1, -1): x0, x1 = sorted((s * 1.18, s * .72)); box(x0, x1, 8.30, 9.55, -1.15, 1.15, "ashlar", k=12); box(*sorted((s * 1.30, s * .62)), 9.45, 9.78, -1.15, 1.15, "meander", k=16, only=("+x" if s > 0 else "-x", "+y"))
face([(-.7, 8.6, -1.15), (.7, 8.6, -1.15), (.7, 8.6, 1.15), (-.7, 8.6, 1.15)], "crust", W * .8, out=(0, 1, 0)); face([(-1.18, 8.3, -1.15), (1.18, 8.3, -1.15), (1.18, 8.3, 1.15), (-1.18, 8.3, 1.15)], "crust", W * .6, out=(0, -1, 0))
for s, z, h in ((1, -.55, .62), (1, .6, .40), (-1, .1, .58), (-1, .85, .36), (-1, -.8, .30)):
    for d in (-.13, .13): c = V(s * .96, 9.74, z); hull([c + V(-.16, 0, d - .12), c + V(.16, 0, d - .12), c + V(.12, 0, d + .14), c + V(-.12, 0, d + .14), c + V(s * .16, h * (1 if d > 0 else .7), d * 2.4)], "grass", k=20)
for s, z, l in ((1, .1, .9), (-1, -.4, 1.1)): face([(s * 1.32, 9.6 - l, z - .10), (s * 1.32, 9.6 - l * .8, z + .22), (s * 1.31, 9.6, z + .32), (s * 1.31, 9.6, z - .30)], "moss", V(.85, 1, .7), out=(s, 0, 0), k=20)
shift(0, (0, -9.0, 0)); done("aq_channel", .7, .5)
for s in (1, -1):
    w = [(0, .0), (.5, .22), (1.0, -.10), (1.5, .16), (2.1, -.14), (2.6, .08), (3.3, -.05)]
    for (y0, a), (y1, b) in zip(w, w[1:]): face([(s * 1.16, y0, a - .10), (s * 1.16, y0, a + .10), (s * 1.16, y1, b + .09), (s * 1.16, y1, b - .09)], "gold", kind=GEM, out=(s, 0, 0))
    for y0, a, y1, b in ((1.0, -.1, 1.45, -.5), (2.1, -.14, 2.5, .42)): face([(s * 1.16, y0, a - .05), (s * 1.16, y0 + .12, a + .05), (s * 1.16, y1, b + .03), (s * 1.16, y1 - .05, b - .03)], "gold", kind=GEM, out=(s, 0, 0))
done("aq_crack", .3, 1)
# ================================================================== The Buried Head Speaks: a head 8 blocks high that looks along +z, carved as a sheet of depths: a row for every height, a column for every distance from the middle
CX = [0, .38, .75, 1.25, 1.8, 2.3, 2.64, 2.78]
UP = {6.45: (2.50, 2.48, 2.40, 2.20, 1.80, 1.15, .35, -.7), 5.75: (2.84, 2.82, 2.74, 2.48, 2.02, 1.32, .45, -.7), 5.20: (2.98, 3.04, 3.12, 2.96, 2.42, 1.52, .5, -.7), 4.88: (2.92, 2.86, 2.86, 2.72, 2.22, 1.48, .5, -.7), 4.62: (3.00, 2.62, 2.05, 1.95, 1.86, 1.42, .5, -.7), 4.20: (3.18, 2.62, 1.95, 1.90, 1.82, 1.40, .5, -.7), 3.85: (3.36, 2.72, 2.22, 2.18, 2.00, 1.45, .48, -.7), 3.35: (3.62, 2.92, 2.46, 2.52, 2.22, 1.50, .45, -.7), 2.86: (3.46, 3.22, 2.50, 2.44, 2.10, 1.40, .40, -.7), 2.62: (2.74, 2.72, 2.48, 2.32, 1.98, 1.30, .35, -.7), 2.25: (2.96, 2.90, 2.62, 2.22, 1.84, 1.20, .30, -.7), 2.02: (2.62, 2.58, 2.40, 2.12, 1.76, 1.14, .25, -.7)}
LO = {2.02: (2.60, 2.56, 2.38, 2.10, 1.74, 1.12, .25, -.7), 1.78: (2.90, 2.84, 2.52, 2.12, 1.72, 1.08, .22, -.7), 1.45: (2.50, 2.48, 2.36, 2.06, 1.64, 1.0, .18, -.7), 1.0: (2.82, 2.76, 2.48, 2.0, 1.52, .86, .1, -.75), .45: (2.62, 2.52, 2.18, 1.70, 1.2, .56, -.1, -.85), .12: (1.9, 1.85, 1.6, 1.25, .8, .2, -.4, -1.0)}
def sheet(tab, cell, sub, wide=lambda y: 1, col=W):
    ys = sorted(tab); us = [-x for x in CX[:0:-1]] + CX
    def f(u, v): y = ys[int(round(v))]; i = CX.index(abs(u)); return V(u * wide(y), y + (.10 * (1.25 - abs(u)) if abs(y - 5.20) < .01 and abs(u) < 1.3 else 0), tab[y][i])
    carve(f, 0, 0, cell, col, deep=1.15, us=us, vs=list(range(len(ys))), sub=sub)
jaw = lambda y: 1 if y > 1.6 else .97 if y > 1.2 else .90 if y > .7 else .76 if y > .3 else .6
i0 = len(Q); sheet(UP, "marble", (0, 0, 1, .72)); shade(lambda p: (.42 if abs(p[1] - 2.02) < .03 and abs(p[0]) < 1.5 else .72 if abs(p[1] - 2.62) < .03 and abs(p[0]) < .8 else 1), i0); face([(-.40, 2.80, 3.24), (.40, 2.80, 3.24), (.0, 3.36, 3.66)], "pale", W * .78, out=(0, -.4, 1), k=22)
for s in (1, -1):      # ears, one with moss in it
    hull([(s * x, y, z) for x, y, z in ((2.62, 3.1, .75), (2.62, 4.75, .65), (2.62, 3.2, -.05), (2.62, 4.6, -.2), (3.42, 4.72, -.02), (3.50, 4.25, -.12), (3.18, 3.3, .12), (3.10, 4.5, .58), (2.98, 3.35, .62))], "fig", W, melt=.4); lump((s * 3.18, 4.0, .42), (.22, .42, .26), "moss" if s > 0 else "dark", 7, W)
loft(rings([(1.9, 2.75, 2.0, 0, -1.0), (2.9, 3.22, 2.7, 0, -1.0), (4.6, 3.32, 3.0, 0, -1.0), (6.3, 3.05, 2.9, 0, -.9), (7.4, 2.2, 2.2, 0, -.65), (7.9, .9, 1.0, 0, -.5)], 8, .5), "crust", W * .92, caps=(True, True), k=9, tint=.10)
loft(rings([(-1.6, 1.9, 1.7, 0, -.8), (.5, 1.75, 1.6, 0, -.6), (2.2, 1.9, 1.7, 0, -.7)], 8, .5), "crust", W * .85, caps=(False, False), k=9)
def curl(c, d, r):
    """a snail of stone hair: a hat of seven sides with a small knob beside its middle"""
    d = unit(V(d)); a = unit(np.cross(d, V(.2, 1, .1))); b = np.cross(d, a); c = V(c); g = [c + (a * math.cos(T * i / 7) + b * math.sin(T * i / 7)) * r for i in range(7)]; h = [c + d * r * .62 + (a * math.cos(T * (i + .5) / 7) + b * math.sin(T * (i + .5) / 7)) * r * .58 for i in range(7)]
    for i in range(7): j = (i + 1) % 7; face([g[i], g[j], h[i]], "crust", W * (1.0 if i % 2 else .86), out=d); face([h[i], g[j], h[j]], "crust", W * .95, out=d)
    [face([h[0], h[i], h[i + 1], h[min(6, i + 2)]], "fig", W * (.62 if i == 3 else .8), out=d) for i in (1, 3, 5)]
for i in range(9): a = (i - 4) * .33; curl((math.sin(a) * 2.86, 6.52 - .30 * abs(i - 4) / 4 - (.55 if abs(i - 4) == 4 else 0), math.cos(a) * 2.95 - .62), (math.sin(a), .35, math.cos(a)), .52)
for s_ in (1, -1): curl((s_ * 3.0, 5.35, .38), (s_, .1, .5), .46); curl((s_ * 2.98, 2.75, .22), (s_, -.1, .5), .40)
for i in range(7): a = (i - 3) * .40; curl((math.sin(a) * 2.30, 7.25 - .1 * abs(i - 3), math.cos(a) * 2.35 - .6), (math.sin(a) * .8, .8, math.cos(a) * .8), .50)
for x, y, z, r in ((2.35, 7.0, -1.2, .7), (-1.7, 7.3, -1.3, .8), (.3, 7.75, .3, .6)): lump((x, y, z), (r, r * .45, r), "moss", 8)
hull([(-.62, 7.6, .75), (.1, 7.6, .9), (-.2, 7.62, .2), (-.3, 8.5, .55), (-.05, 8.2, .6)], "grass", k=20)
done("head", 1.1, .42)
for y0, y1 in ((2.4, 2.02),): face([(-1.8, 1.0, 1.4), (1.8, 1.0, 1.4), (1.9, 2.4, 1.5), (-1.9, 2.4, 1.5)], "dark", out=(0, 0, 1))
sheet(LO, "marble", (0, .70, 1, .30), jaw); face([(-1.6, .12, .6), (1.6, .12, .6), (1.1, .12, 1.9), (-1.1, .12, 1.9)], "crust", W * .7, out=(0, -1, 0)); [box(x, x + .34, 1.98, 2.24 - .04 * abs(x), 2.18 - .12 * abs(x), 2.40 - .12 * abs(x), "pale", W * .9, only=("+z", "+y", "-x", "+x")) for x in (-.95, -.56, -.17, .22, .61)]; shift(0, (0, -2.0, 0)); done("head_jaw", .8, .5)      # turns about y 2, z -0.6
g = [[V(x * .56, y * .34, (1 - (x * x + y * y) * .5) * .26) for x in (-1, -.36, .36, 1)] for y in (-1, 0, 1)]
for a, b in zip(g, g[1:]): [face([a[i], a[i + 1], b[i + 1], b[i]], "gold", V(1, .94, .74), GEM, out=(0, 0, 1), tint=0) for i in range(3)]
face([(-.13, -.16, .272), (.13, -.16, .272), (.13, .16, .272), (-.13, .16, .272)], "dark", V(1, .8, .6), GEM, out=(0, 0, 1)); done("head_eye", .3, 1)
r = [[V(math.sin(a) * .66, .44 * math.sin(e), .04 + .40 * math.cos(e) * math.cos(a)) for a in (-1.35, -.5, .5, 1.35)] for e in (0, .75, 1.5)]
for a, b in zip(r, r[1:]): [face([a[i], a[i + 1], b[i + 1], b[i]], "fig", W * .92, out=(0, .3, 1)) for i in range(3)]
face([(-.60, -.05, .20), (.60, -.05, .20), (.42, .02, .43), (-.42, .02, .43)], "fig", W * .6, out=(0, -.5, 1)); done("head_lid", .4, .6)
# ------------------------------------------------------------------ the word it says: four letters as high as a man, stone with gold on their faces
def letter(name, *bars):
    for x0, y0, x1, y1, w in bars:
        d = unit(V(x1 - x0, y1 - y0)); n = V(-d[1], d[0]) * w; c = [(x0 - n[0], y0 - n[1]), (x1 - n[0], y1 - n[1]), (x1 + n[0], y1 + n[1]), (x0 + n[0], y0 + n[1])]; hull([(x, y, z) for x, y in c for z in (-.17, .17)], "pale", W * .92, k=18)
        for z in (.19, -.19): m = [((x - (x0 + x1) / 2) * .86 + (x0 + x1) / 2, (y - (y0 + y1) / 2) * .86 + (y0 + y1) / 2, z) for x, y in c]; face(m, "light", V(1, .93, .72), GEM, out=(0, 0, z), k=20)
    done(name, .3, .7)
letter("letter0", (-.55, 0, -.55, 1.7, .15), (.55, 0, .55, 1.7, .15), (-.8, 1.72, .8, 1.72, .16)); letter("letter1", (-.7, 0, .0, 1.8, .15), (.7, 0, .0, 1.8, .15), (-.35, .62, .35, .62, .12))
letter("letter2", (-.6, .12, .6, .12, .14), (-.6, .15, .15, .9, .14), (.15, .9, -.6, 1.65, .14), (-.6, 1.68, .6, 1.68, .14)); letter("letter3", (0, 0, 0, .9, .15), (0, .85, -.6, 1.8, .15), (0, .85, .6, 1.8, .15))
# ================================================================== The Hand Says No: forearm stump, carved cuff and palm (looks along +z); fingers, thumb and the gold in the cracks apart. The palm's front lies at z .62
def slab_(rows, cell, *a_, **q):
    """flat-fronted rings: rows of (height, middle x, half width, back z, front z)"""
    loft([[(mx + a * w, y, z) for a, z in ((-.72, f), (.72, f), (1, mix(b, f, .62)), (1, mix(b, f, .25)), (.66, b), (-.66, b), (-1, mix(b, f, .25)), (-1, mix(b, f, .62)))] for y, mx, w, b, f in rows], cell, *a_, **q)
loft(rings([(-.6, 1.26, 1.10, 0, -.05), (.7, 1.16, 1.0, 0, -.05), (1.55, 1.06, .90, 0, -.05)], 10, .5, rough=.10), "marble", caps=(False, False), k=16)
loft(rings([(1.45, 1.42, 1.22, 0, -.05), (2.15, 1.42, 1.22, 0, -.05)], 10, .5), "meander", W, k=22); loft(rings([(1.30, 1.50, 1.30, 0, -.05), (1.47, 1.50, 1.30, 0, -.05)], 10, .5), "rim", kind=METAL, k=20); loft(rings([(2.12, 1.50, 1.30, 0, -.05), (2.30, 1.50, 1.30, 0, -.05)], 10, .5), "rim", kind=METAL, k=20)
slab_([(2.1, 0, 1.04, -.72, .56), (2.75, 0, 1.30, -.78, .62), (3.7, 0, 1.72, -.80, .62), (4.8, 0, 1.92, -.72, .62), (5.45, 0, 1.90, -.58, .52), (5.7, 0, 1.78, -.40, .34)], "marble", W, k=20)
lump((1.12, 3.1, .42), (.72, 1.05, .52), "marble", 13, W * .98); lump((-1.15, 3.25, .40), (.58, 1.15, .42), "marble", 12, W * .95)
def strips(z, cell, w, *ways, kind=MATTE):
    for way in ways:
        for (x0, y0), (x1, y1) in zip(way, way[1:]):
            n = unit(V(y1 - y0, x0 - x1)) * w; face([(x0 - n[0], y0 - n[1], z), (x0 + n[0], y0 + n[1], z), (x1 + n[0], y1 + n[1], z), (x1 - n[0], y1 - n[1], z)], cell, out=(0, 0, 1), kind=kind, tint=.02)
strips(.632, "dark", .045, [(1.25, 4.45), (.5, 4.30), (-.2, 4.62), (-1.25, 4.85)], [(1.2, 4.1), (.35, 3.85), (.1, 3.1), (.18, 2.6)], [(-1.3, 4.35), (-.4, 4.0), (.25, 3.95)]); done("hand_palm", 1.0, .45)
strips(.655, "gold", .085, [(-.35, 2.4), (-.1, 3.0), (-.45, 3.55), (-.1, 4.2), (-.3, 4.8), (.05, 5.4)], [(-.45, 3.55), (-1.0, 3.9), (-1.15, 4.6), (-1.45, 5.2)], [(-.1, 4.2), (.55, 4.45), (.75, 5.0), (1.2, 5.35)], [(-.1, 3.0), (.4, 3.3), (.95, 3.75), (1.35, 4.5)], kind=GEM); done("hand_crack", .3, 1)
def finger(name, L, w):
    h = lambda f: f * L; slab_([(-.35, 0, .43 * w, -.40, .40), (h(.12), 0, .45 * w, -.42, .40), (h(.36), 0, .41 * w, -.36, .34), (h(.42), 0, .45 * w, -.42, .30), (h(.66), 0, .39 * w, -.32, .30), (h(.72), 0, .42 * w, -.37, .26), (h(.93), 0, .35 * w, -.26, .24), (L, 0, .20 * w, -.13, .13)], "marble", W, k=18)
    strips(.41, "gold", .055, [(-.05, .15), (.10, h(.2)), (-.06, h(.32))], kind=GEM); strips(.345, "gold", .05, [(-.06, h(.36)), (.09, h(.5)), (0, h(.62))], kind=GEM); face([(-.26 * w, h(.80), -.36), (.26 * w, h(.80), -.36), (.22 * w, h(.97), -.24), (-.22 * w, h(.97), -.24)], "pale", out=(0, 0, -1)); done(name, .5, .5)
finger("hand_finger0", 2.65, .98); finger("hand_finger1", 2.15, .86)
slab_([(-.5, 0, .55, -.50, .46), (.55, 0, .52, -.46, .44), (1.15, 0, .46, -.42, .38), (1.3, 0, .50, -.46, .36), (1.95, 0, .42, -.32, .30), (2.3, 0, .22, -.14, .14)], "marble", W, k=18); strips(.45, "gold", .06, [(0, -.1), (.12, .5), (-.08, 1.0)], kind=GEM); done("hand_thumb", .5, .5)
# ================================================================== Ram for the Gate: the shed on its frame looks along +z, its middle at 0, wheels, trunk and chains apart
def gable(z, d): 
    f = [(-1.55, 2.05, z), (1.55, 2.05, z), (.78, 3.25, z), (-.78, 3.25, z)]; face(f, "oak", W * .95, out=(0, 0, d), k=20); face([(-.78, 3.25, z), (.78, 3.25, z), (.0, 4.05, z)], "oak", W * .85, out=(0, 0, d), k=20)
for s in (1, -1):
    for i in range(4):      # two rows of old hides, each lapping over the next, not quite straight
        z0, z1 = -3.0 + 1.5 * i - .08, -1.5 + 1.5 * i + .08; j = lambda a=.07: R.uniform(-a, a); up = .05 * (i % 2)
        a = [(s * (2.02 + j()), 1.62 + j(.12), z0), (s * (2.02 + j()), 1.62 + j(.12), z1), (s * (1.16 + up), 2.92 + up, z1), (s * (1.16 + up), 2.92 + up, z0)]; b = [(s * 1.26, 2.86 + j(.08) + up, z0), (s * 1.26, 2.86 + j(.08) + up, z1), (0, 4.22 + up, z1), (0, 4.22 + up, z0)]
        face(a, "hide" if (i + (s > 0)) % 3 else "plate", W * (1 if i % 2 else .86), METAL if not (i + (s > 0)) % 3 else MATTE, out=(s, 1, 0), k=20); face(b, "plate" if i in (0, 3) else "hide", W * (.92 if i % 2 else 1), METAL if i in (0, 3) else MATTE, out=(s, 1, 0), k=20)
        face([V(q) - V(s * .06, .10, 0) for q in a], "bark", W * .5, out=(-s, -1, 0)); face([V(q) - V(0, .10, 0) for q in b], "bark", W * .5, out=(-s, -1, 0))
    box(*sorted((s * 1.18, s * 1.46)), .62, .94, -3.05, 3.05, "bark", k=18)
    for z in (-2.75, 0, 2.75): box(*sorted((s * 1.22, s * 1.44)), .9, 2.5, z - .13, z + .13, "bark", W * .9, only=("-x", "+x", "-z", "+z"), k=18)
for z in (-2.2, 2.2): box(-1.7, 1.7, .60, .82, z - .12, z + .12, "bark", W * .7, only=("+y", "-y", "-z", "+z"), k=18)
gable(3.02, 1); gable(-3.02, -1); loft(rings([(-3.2, .16, .16, 0, 4.24), (3.2, .16, .16, 0, 4.24)], 6, .5, "z"), "rim", kind=METAL, k=18); hull([(0, 4.3, 3.0), (0, 4.3, 3.6), (-.2, 4.75, 3.3), (.2, 4.75, 3.3), (0, 5.05, 3.75), (0, 4.9, 3.2)], "bronze", kind=METAL); done("ram_shed", 1.2, .42)
def wheel(r, w, n=10):
    g = [(math.cos(T * (i + .5) / n) * r, math.sin(T * (i + .5) / n) * r) for i in range(n)]
    for s in (1, -1):
        x, y, a, b = AT["log"]; u = lambda q: (x + a / 2 + q[0] / r * (a / 2 - .6), y + b / 2 - q[1] / r * (b / 2 - .6)); [quad(([V(s * w, *q) for q in (g[0], g[i], g[i + 1], g[i + 2])])[::1 if s > 0 else -1], [u(q) for q in (g[0], g[i], g[i + 1], g[i + 2])][::1 if s > 0 else -1], W) for i in (1, 3, 5, 7)]
        box(*sorted((s * w, s * (w + .16))), -.17, .17, -.17, .17, "bronze", kind=METAL); box(*sorted((s * w, s * (w + .05))), -.09, .09, -r * .9, r * .9, "bark", W * .8, only=("+x" if s > 0 else "-x", "+y", "-y")); 
    for i in range(n): j = (i + 1) % n; face([(-w, *g[i]), (w, *g[i]), (w, *g[j]), (-w, *g[j])], "iron", W, METAL, out=(0, g[i][0] + g[j][0], g[i][1] + g[j][1]))
wheel(.86, .24); done("ram_wheel", .4, .6)
loft(rings([(-3.4, .44, .44), (-3.2, .50, .50), (2.9, .46, .46)], 8, .5, "z"), "bark", caps=(False, False), k=16); x, y, a, b = AT["log"]; g = [(math.cos(T * (i + .5) / 8) * .44, math.sin(T * (i + .5) / 8) * .44) for i in range(8)]; [quad([V(q[0], q[1], -3.4) for q in (g[0], g[i], g[i + 1], g[i + 2])][::-1], [(x + 16 + q[0] / .44 * 15, y + 16 - q[1] / .44 * 15) for q in (g[0], g[i], g[i + 1], g[i + 2])][::-1]) for i in (1, 3, 5)]
for z in (-2.2, 0, 2.2): loft(rings([(z - .14, .56, .56), (z + .14, .56, .56)], 8, .5, "z"), "rim", kind=METAL, k=18)
loft(rings([(2.5, .60, .60), (2.95, .56, .56), (3.1, .74, .70), (3.4, .74, .70)], 8, .5, "z"), "rim", kind=METAL, k=18)
i0 = len(Q); hull([(x, y, z) for x in (-.72, .72) for y in (-.62, .66) for z in (3.35, 4.35)] + [(x, y, 4.0) for x in (-.80, .80) for y in (-.4, .4)], "bronze", kind=METAL, melt=.05)
for i in range(4): x0 = -.80 + .40 * i; hull([(x, y, z) for x in (x0 + .02, x0 + .38) for y, z in ((.62, 3.95), (.72, 4.5), (.42, 4.92), (-.02, 4.86), (-.14, 4.45), (.05, 4.2))], "bronze", W * (.95 + .05 * (i % 2)), kind=METAL)
hull([(x, y, z) for x, y, z in ((.82, .1, 3.75), (.82, -.32, 3.75), (.95, .05, 4.3), (.95, -.35, 4.3), (.3, -.08, 4.78), (.3, -.46, 4.72), (.0, -.12, 4.62), (.0, -.42, 4.55), (.5, -.3, 4.3))], "bronze", W * .9, kind=METAL)
[hull([(x + a, y, z) for a in (-.035, .035) for y, z in ((.64, 3.95), (.75, 4.52), (.43, 4.96), (-.02, 4.90), (-.16, 4.45))], "dark", k=20) for x in (-.40, 0, .40)]; shift(i0, (0, .02, -.95), scale=1.28); done("ram_log", .8, .5)
for z in (0,):
    for i in range(6): y0, y1 = i / 6, (i + 1) / 6; w = .085; box(*((-w, w) if i % 2 else (-.03, .03)), y0 - .02, y1 + .02, *((-.03, .03) if i % 2 else (-w, w)), "iron", V(1, 1, 1), METAL, only=("-x", "+x", "-z", "+z"))
done("chain", .1, .8)
# ================================================================== One Foot of the Colossus: the sole at y 0, heel at z -2.6, toes to z 4, broken off below the knee at 8.5
loft(rings([(-2.75, .80, .62, 0, 1.15), (-2.2, 1.22, 1.05, 0, 1.40), (-1.0, 1.25, 1.55, 0, 1.75), (.3, 1.30, 1.30, 0, 1.55), (1.5, 1.52, .92, 0, 1.25), (2.5, 1.70, .60, 0, .98), (3.1, 1.66, .42, 0, .85)], 10, .5, "z"), "marble", k=13)
loft(rings([(1.9, 1.20, 1.35, 0, -1.15), (3.2, 1.06, 1.12, 0, -1.25), (4.4, 1.16, 1.25, 0, -1.35), (6.0, 1.42, 1.60, 0, -1.55), (7.5, 1.46, 1.62, 0, -1.55)], 10, .5), "marble", caps=(False, False), k=13)
top = [(math.cos(T * (i + .5) / 10) * 1.46, 7.5, -1.55 + math.sin(T * (i + .5) / 10) * 1.62) for i in range(10)]; hi = [(x * .92, 7.5 + h, -1.55 + (z + 1.55) * .92) for (x, _, z), h in zip(top, (.5, 1.2, .7, 1.6, .9, .3, .9, .4, 1.1, .6))]
for i in range(10): j = (i + 1) % 10; face([top[i], top[j], hi[j], hi[i]], "marble", out=(top[i][0], 0, top[i][2] + 1.55), k=13); face([hi[i], hi[j], (0, 7.7, -1.55)], "crust", W * .75, out=(0, 1, 0))
for s in (1, -1): lump((s * 1.12, 2.75, -1.15), (.30, .42, .42), "marble", 9)
out_ = [(-1.05, -2.9), (-1.42, -2.2), (-1.38, -.6), (-1.55, .8), (-1.95, 2.4), (-1.90, 3.6), (-1.2, 4.25), (.3, 4.55), (1.35, 4.35), (1.95, 3.6), (1.95, 2.4), (1.50, .8), (1.35, -.6), (1.42, -2.2), (1.05, -2.9)]
loft([[(x, y, z) for x, z in out_] for y in (0, .42)], "log", W * .9, k=5, tint=.12); done("foot", 1.3, .42)
for x, l, r in ((-1.18, 1.05, .58), (-.35, 1.0, .42), (.32, .88, .39), (.93, .72, .36), (1.46, .52, .32)):
    hull([(x + a * r, y, z) for a in (-.9, .9) for y, z in ((.40, 2.7), (.40, 3.15 + l * .75), (.55 + r * .9, 2.7), (.55 + r * 1.05, 2.9 + l * .3), (.45 + r * .8, 3.1 + l))] + [(x, .46 + r * 1.3, 2.9 + l * .2), (x, .45 + r * .5, 3.25 + l)], "marble", W, melt=.2, k=16)
    face([(x - r * .55, .50 + r * 1.02, 3.0 + l * .55), (x + r * .55, .50 + r * 1.02, 3.0 + l * .55), (x + r * .5, .48 + r * .72, 3.18 + l), (x - r * .5, .48 + r * .72, 3.18 + l)], "pale", V(1, .95, .85), out=(0, .5, .5), k=22)
shift(0, (0, -.45, -2.7)); done("foot_toes", .5, .45)       # they turn about y .45, z 2.7
def strap(P, w, cell="strap", kind=METAL, n=(0, 1, 0)):
    for a, b, na, nb in zip(P, P[1:], n, n[1:]): a, b = V(a), V(b); d = unit(b - a); u = unit(np.cross(unit(V(na) + V(nb)), d)) * w; face([a - u, a + u, b + u, b - u], cell, W, kind, out=V(na) + V(nb), k=20)
def over(z, hw, h0, w, lean=0.):
    q = [(-hw - .06, .42), (-hw * .98 - .06, h0 * .55), (-hw * .60, h0 * .92), (0, h0 + .06), (hw * .60, h0 * .92), (hw * .98 + .06, h0 * .55), (hw + .06, .42)]; strap([(x, y, z + lean * y) for x, y in q], w, n=[(-1, .1, 0), (-1, .4, 0), (-.5, 1, .2), (0, 1, .3), (.5, 1, .2), (1, .4, 0), (1, .1, 0)])
over(2.35, 1.80, 1.82, .30); over(1.05, 1.58, 2.56, .28, -.12)
for y, a, b, cz in ((2.55, 1.28, 1.40, -1.2), (4.25, 1.24, 1.32, -1.35), (5.75, 1.46, 1.64, -1.52)): loft(rings([(y - .17, a, b, 0, cz), (y + .17, a, b, 0, cz)], 10, .5), "rim", kind=METAL, k=16, caps=(False, False))
for s in (1, -1):
    strap([(s * .9, 2.6, -.05), (0, 3.45, .0), (-s * .92, 4.2, -.35)], .13, n=[(s, 0, 1), (0, .2, 1), (-s, 0, 1)]); strap([(s * .9, 4.25, -.3), (0, 5.0, .06), (-s * 1.05, 5.7, -.42)], .13, n=[(s, 0, 1), (0, .2, 1), (-s, 0, 1)])
hull([(-.5, 1.7, 1.5), (.5, 1.7, 1.5), (0, 3.0, .35), (-.42, 2.6, .55), (.42, 2.6, .55), (0, 1.62, 2.1)], "shield", kind=METAL, k=20)
i0 = len(Q); loft(rings([(0, .45, .45), (.50, 1.0, 1.0)], 9, .5, rough=.2), "straw", caps=(True, False)); loft(rings([(.50, 1.02, 1.02), (.48, .68, .68), (.18, .4, .4)], 9, .5, rough=.15), "straw", W * .7, caps=(False, True)); [lump((math.cos(a) * .28, .50, math.sin(a) * .28), (.21, .30, .21), "sand", 7, V(.8, .95, 1)) for a in (0, 2.1, 4.2)]; shift(i0, (-1.55, 2.85, -.95)); done("foot_sandal", .7, .5)
# a plate of the ground that stands up at the edge of the blow; hinged at its lower edge
hull([(-1.0, 0, -.18), (1.05, 0, -.20), (-.95, 0, .22), (1.0, 0, .18), (-1.15, .9, -.16), (1.2, .8, -.2), (-.6, 1.75, -.12), (.45, 1.95, -.1), (1.05, 1.4, .12), (-1.1, 1.0, .2), (-.5, 1.65, .16), (.5, 1.8, .14)], "cobble", W, k=20, melt=.3); done("ground", .5, .6)
# ================================================================== Hourglass of Ash: its middle at 0, 3.3 up and down; frame, the ash that fills one bulb (below), the heap at the bottom, the lid of a level
def hoop(r0, r1, y0, y1, cell, n, px, kind=METAL, col=W, z=(1, 1)):
    """a band whose picture runs on from side to side: px of it on every side"""
    x, y, a, b = AT[cell]; per = max(1, int(a // px))
    for i in range(n):
        p = [(math.cos(T * j / n) * r * z[0], h, -math.sin(T * j / n) * r * z[1]) for r, h, j in ((r0, y0, i), (r0, y0, i + 1), (r1, y1, i + 1), (r1, y1, i))]; u = x + (i % per) * px; quad(p, [(u + .2, y + b - .3), (u + px - .2, y + b - .3), (u + px - .2, y + .3), (u + .2, y + .3)], col, kind)
def plate_(r, y, up, cell, n, col=W, kind=METAL, k=14.): g = [(math.cos(T * j / n) * r, y, -math.sin(T * j / n) * r) for j in range(n)]; [face([g[0], g[i], g[i + 1], g[min(n - 1, i + 2)]], cell, col, kind, k, out=(0, up, 0)) for i in range(1, n - 1, 2)]
for s in (1, -1):
    y = lambda v: s * v
    lo, hi = sorted((y(2.72), y(3.18))); hoop(2.02, 2.02, lo, hi, "letters", 12, 36); lo, hi = sorted((y(3.18), y(3.32))); hoop(2.02 if s > 0 else 1.86, 1.86 if s > 0 else 2.02, lo, hi, "rim", 12, 16, col=W * .95); lo, hi = sorted((y(2.58), y(2.72))); hoop(1.80 if s > 0 else 2.02, 2.02 if s > 0 else 1.80, lo, hi, "rim", 12, 16, col=W * .75)
    plate_(1.86, y(3.32), s, "bronze", 12); plate_(1.80, y(2.58), -s, "bronze", 12, W * .7); hoop(1.02, .92, *((2.36, 2.6) if s > 0 else (-2.6, -2.36)), "rim", 10, 16, col=W * .85)
for i in range(3):
    a = T * (i + .25) / 3; c = (math.cos(a) * 1.62, math.sin(a) * 1.62); P = [(-2.6, .24), (-2.25, .24), (-2.05, .13), (-1.3, .20), (-.35, .13), (0, .27), (.35, .13), (1.3, .20), (2.05, .13), (2.25, .24), (2.6, .24)]
    loft(rings([(h, r, r, c[0], c[1]) for h, r in P], 6, .5), "bronze", W, METAL, caps=(False, False), k=20)
done("glass_frame", .8, .5)
BULB = [(-2.55, .95), (-2.25, 1.32), (-1.65, 1.42), (-1.05, 1.16), (-.55, .62), (-.12, .14)]
loft(rings([(y, r * .93, r * .93) for y, r in BULB], 10, .5), "ash", V(1, 1, 1), caps=(True, True), k=16); done("glass_ash", .5, .6)
loft(rings([(0, 1.05, 1.05), (.30, 1.24, 1.24), (.62, 1.0, 1.0), (1.05, .52, .52), (1.35, .10, .10)], 10, .5, rough=.05), "ash", W, k=16); done("glass_heap", .5, .7)
plate_(1.0, 0, 1, "ash", 10, W, MATTE, 16); done("glass_lid", .3, 1)
# ================================================================== Drawbridge Up: one tower (y 0 to 6), the wall over the gate, the bridge (hinge at 0, lies along +z), looks along +z
def tower():
    loft(rings([(-.6, 1.52, 1.52), (.35, 1.46, 1.46), (.55, 1.28, 1.28), (4.55, 1.20, 1.20)], 10, 0), "ashlar", W, caps=(False, False), k=13)
    for y in (1.35, 3.05): hoop(1.31, 1.31, y, y + .38, "strap", 10, 16, METAL)
    hoop(1.22, 1.52, 4.45, 4.85, "meander", 10, 16, MATTE); hoop(1.52, 1.52, 4.85, 5.25, "rim", 10, 16)
    for i in range(0, 10, 2): a0, a1 = T * i / 10, T * (i + 1.0) / 10; c = lambda a, r, y: (math.cos(a) * r, y, -math.sin(a) * r); q = [c(a0, 1.52, 5.25), c(a1, 1.52, 5.25), c(a1, 1.52, 5.95), c(a0, 1.52, 5.95)]; w = [c(a0, 1.18, 5.25), c(a1, 1.18, 5.25), c(a1, 1.18, 5.95), c(a0, 1.18, 5.95)]; m = c((a0 + a1) / 2, 1, 0); face(q, "ashlar", out=m); face(w, "ashlar", W * .8, out=-V(m)); face([q[3], q[2], w[2], w[3]], "pale", out=(0, 1, 0)); face([q[0], q[3], w[3], w[0]], "ashlar", W * .8, out=-V(math.sin(a0), 0, math.cos(a0))); face([q[1], q[2], w[2], w[1]], "ashlar", W * .8, out=V(math.sin(a1), 0, math.cos(a1)))
    plate_(1.5, 5.25, 1, "cobble", 10, W * .8, MATTE); lump((-.9, 4.95, -.9), (.5, .25, .5), "moss", 8)
    a = math.radians(-36); n = V(math.cos(a), 0, -math.sin(a)); t_ = V(math.sin(a), 0, math.cos(a)); f = lambda u, y, d=1.26: V(n * d + t_ * u + V(0, y, 0)); face([f(-.40, 2.12), f(.40, 2.12), f(.40, 2.62), f(-.40, 2.62)], "dark", W * .8, out=n, k=20)
    [face([f(u0, y0, 1.30), f(u1, y0, 1.30), f(u1, y1, 1.30), f(u0, y1, 1.30)], "pale", W * .9, out=n) for u0, u1, y0, y1 in ((-.52, .52, 2.62, 2.76), (-.52, .52, 1.98, 2.12), (-.52, -.40, 2.12, 2.62), (.40, .52, 2.12, 2.62))]
tower(); done("gate_tower", 1.1, .45)
box(-1.75, 1.75, 4.35, 5.35, -.55, .55, "ashlar", only=("-z", "+z", "-y"), k=13); box(-1.75, 1.75, 5.35, 5.65, -.70, .70, "meander", only=("-z", "+z", "+y"), k=16); [box(x, x + .62, 5.65, 6.25, -.62, .62, "ashlar", only=("-z", "+z", "-x", "+x", "+y")) for x in (-1.55, -.31, .93)]
for s in (1, -1): box(*sorted((s * 1.36, s * 1.75)), -.4, 4.4, -.5, .5, "ashlar", only=("-z", "+z", "-x" if s > 0 else "+x"), k=13)
hull([(x, y, z) for x, y in ((-.55, 4.5), (.55, 4.5), (-.55, 5.2), (.55, 5.2)) for z in (.55, .64)] + [(0, 4.85, .85)], "shield", kind=METAL, k=30)
hull([(0, 4.4, .62), (0, 5.35, .62), (-.5, 4.9, .62), (.5, 4.9, .62), (0, 4.9, .9)], "bronze", kind=METAL); done("gate_wall", 1.0, .5)
for i in range(6): x = -1.68 + .56 * i; box(x + .02, x + .54, -.14, .14, 0, 4.75 + R.uniform(-.06, .06), "bark", W * (1.0 if i % 2 else .84), only=("+y", "-y", "+z", "-x", "+x") if i in (0, 5) else ("+y", "-y", "+z"), k=16)
for z in (.55, 2.35, 4.15):
    for y, d in ((.145, 1), (-.145, -1)): x0, y0, a, b = AT["strap"]; [quad([(x, y, z - .19), (x + 1.14, y, z - .19), (x + 1.14, y, z + .19), (x, y, z + .19)][::-1 if d > 0 else 1], [(x0 + .3, y0 + b - .3), (x0 + a - .3, y0 + b - .3), (x0 + a - .3, y0 + .3), (x0 + .3, y0 + .3)][::-1 if d > 0 else 1], W, METAL) for x in (-1.71, -.57, .57)]
for s in (1, -1): box(*sorted((s * 1.30, s * 1.62)), .1, .36, 4.2, 4.5, "iron", kind=METAL)
done("gate_bridge", .8, .55)
# ================================================================== A Statue Falls Over: the follower themselves, four times as tall, in ash stone; legs and robe, body with shield and arms, head; the feet at 0
S_ = dict(k=13, melt=.3)
for s in (1, -1): hull([(s * x, y, z) for x, y, z in ((.38, 0, -.6), (1.30, 0, -.5), (.42, 0, .95), (1.22, 0, .95), (.45, .55, .85), (1.15, .5, .85), (.40, .7, -.6), (1.25, .7, -.5))], "marble", W, **S_); hull([(s * x, y, z) for x, y, z in ((.36, .5, -.45), (1.08, .5, -.40), (.40, .5, .45), (1.02, .5, .42), (.22, 3.6, -.55), (1.10, 3.6, -.5), (.24, 3.6, .55), (1.06, 3.6, .5))], "marble", W, **S_)
for x0, x1, z, lo in ((-1.35, -.62, .72, 1.5), (-.60, .05, .80, 1.0), (.07, .72, .80, 1.35), (.74, 1.35, .72, .9)): 
    for d in (1, -1): hull([(x, y, d * zz) for x in (x0, x1) for y, zz in ((lo, z + .14), (lo, z), (3.7, z - .1), (3.7, z - .22))], "voussoir", W * .92, k=12)
loft(rings([(3.45, 1.36, .86), (3.85, 1.40, .90)], 10, .5, sq=.5), "meander", W, k=16); done("statue_legs", 1.0, .66)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((1.05, 0, .68), (1.05, 0, -.68), (1.62, 2.0, .80), (1.62, 2.0, -.80), (1.45, 2.55, .55), (1.45, 2.55, -.55), (.5, 2.85, .4), (.5, 2.85, -.4))], "marble", W, **S_)
hull([(x, y, z) for x, y, z in ((1.35, 2.6, .6), (1.35, 2.6, -.6), (2.15, 2.35, .5), (2.15, 2.35, -.5), (2.25, 1.6, .45), (2.25, 1.6, -.45), (1.4, 1.5, .5), (1.4, 1.5, -.5))], "ashlar", W, **S_); hull([(1.45, 1.7, .4), (2.15, 1.7, .4), (1.5, 1.6, -.3), (2.1, 1.6, -.3), (1.35, .5, 1.15), (1.95, .45, 1.1), (1.4, 1.0, 1.45), (1.9, 1.0, 1.4)], "marble", W, **S_)
hull([(-x, y, z) for x, y, z in ((1.35, 2.6, .6), (1.35, 2.6, -.6), (2.15, 2.35, .5), (2.15, 2.35, -.5), (2.25, 1.6, .45), (2.25, 1.6, -.45), (1.4, 1.5, .5), (1.4, 1.5, -.5))], "ashlar", W, **S_); hull([(-1.45, 1.7, .4), (-2.15, 1.7, .4), (-1.5, 1.6, -.3), (-2.1, 1.6, -.3), (-1.45, .1, .6), (-2.1, .1, .5), (-1.5, .1, 0), (-2.05, .1, -.1)], "marble", W, **S_)
hull([(x, y, z) for x, y in ((-1.4, -.5), (-2.3, -.5), (-1.4, .2), (-2.3, .25)) for z in (.05, .5)], "marble", W, **S_); [hull([(x, y, z) for x in (x0, x0 + .2) for y, z in ((-.4, .1), (-.4, .46), (-1.15, .45), (-1.15, .2))], "marble", W * .95, **S_) for x0 in (-2.3, -2.07, -1.84, -1.61)]
done("statue_body", 1.0, .45)       # stands on y 3.7
g = [(math.radians(a), r) for a, r in ((-62, 1.55), (-32, 1.50), (0, 1.48), (32, 1.50), (62, 1.55))]      # the shield: a piece of a round tower
for (a, r), (b, q) in zip(g, g[1:]):
    c = lambda t, r, y: (math.sin(t) * r, y, math.cos(t) * r - 1.0); m = (math.sin((a + b) / 2), 0, math.cos((a + b) / 2)); face([c(a, r, -1.7), c(b, q, -1.7), c(b, q, 1.5), c(a, r, 1.5)], "ashlar", out=m, k=13); face([c(a, r - .28, -1.7), c(b, q - .28, -1.7), c(b, q - .28, 1.5), c(a, r - .28, 1.5)], "crust", W * .7, out=-V(m)); face([c(a, r + .08, -.95), c(b, q + .08, -.95), c(b, q + .08, -.55), c(a, r + .08, -.55)], "meander", out=m, k=16); face([c(a, r + .08, .75), c(b, q + .08, .75), c(b, q + .08, 1.15), c(a, r + .08, 1.15)], "meander", out=m, k=16); face([c(a, r, 1.5), c(b, q, 1.5), c(b, q - .28, 1.5), c(a, r - .28, 1.5)], "pale", out=(0, 1, 0))
for t in (-50, -17, 17, 50): t = math.radians(t); w = .16; hull([(math.sin(t + d) * r, y, math.cos(t + d) * r - 1.0) for d in (-w, w) for r in (1.22, 1.56) for y in (1.45, 1.95)], "ashlar", k=16)
hull([(x, y, .56) for x, y in ((-.42, -1.7), (.42, -1.7), (.42, -.6), (0, -.2), (-.42, -.6))] + [(x, y, .48) for x, y in ((-.5, -1.7), (.5, -1.7), (.5, -.5), (0, -.05), (-.5, -.5))], "voussoir", W * .7, k=16); done("statue_shield", .9, .5)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.62, .05, .55), (.62, .05, -.6), (.80, .7, .78), (.86, 1.5, .74), (.86, 1.5, -.75), (.80, .6, -.75), (.30, -.12, .72), (.66, 1.75, .5), (.66, 1.75, -.5))], "marble", W, **S_)
hull([(-.13, .55, .75), (.13, .55, .75), (0, .52, 1.02), (0, 1.15, .82), (-.1, 1.15, .72), (.1, 1.15, .72)], "marble", W); [face([(s * .16, .92, .80), (s * .60, 1.0, .76), (s * .60, 1.18, .76), (s * .16, 1.10, .80)], "dark", W, out=(0, 0, 1)) for s in (1, -1)]; face([(-.30, .28, .80), (.30, .28, .80), (.30, .36, .81), (-.30, .36, .81)], "dark", W, out=(0, 0, 1))
[hull([(s * x, y, z) for x, y, z in ((.1, 1.24, .74), (.74, 1.34, .72), (.12, 1.4, .95), (.70, 1.5, .90), (.12, 1.5, .74), (.72, 1.6, .7))], "marble", W * .95) for s in (1, -1)]
loft(rings([(1.55, .98, .92), (1.95, 1.02, .96)], 8, .5), "meander", W, k=16)
for i, h in enumerate((1.5, .8, 1.2, .7, 1.35, .75, 1.1, .85)): a = T * (i + .5) / 8 + T / 4; x, z = math.cos(a) * .86, math.sin(a) * .82; hull([(x + p, 1.85, z + q) for p in (-.26, .26) for q in (-.24, .24)] + [(x * 1.12 + p, 1.95 + h, z * 1.12 + q) for p, q in ((-.12, 0), (.1, .1), (.06, -.12))], "marble", W * .96, k=14)
done("statue_head", .9, .45)       # stands on y 6.5
# ================================================================== Masks of the Old Theatre: four faces of bronze about 3 blocks high that look along +z, each in two halves with a torn middle; a grid of points, moved by what the face feels
MX, MY = [0, .26, .88, 1.20, 1.42], [-1.62, -1.12, -.50, -.16, .22, .70, 1.04, 1.55]; TORN = [.02, .13, -.10, .12, -.09, .10, -.08, .06]
FACES = {"laugh": {(0, 1): (0, -.28), (1, 1): (0, -.24), (2, 1): (.12, .42), (0, 2): (0, -.12), (1, 2): (0, -.10), (2, 2): (.22, .34), (1, 4): (0, .14), (2, 4): (.03, .02), (1, 5): (0, .02), (2, 5): (.04, -.10), (1, 6): (0, .10), (2, 6): (0, .16), (3, 3): (.04, .10)},
         "weep": {(0, 1): (0, .16), (1, 1): (0, .08), (2, 1): (.10, -.26), (0, 2): (0, .20), (1, 2): (0, .14), (2, 2): (.10, -.30), (1, 4): (.04, .12), (2, 4): (.06, -.16), (1, 5): (0, .16), (2, 5): (.08, -.24), (1, 6): (0, .32), (2, 6): (.06, -.10), (0, 6): (0, .10)},
         "rage": {(0, 1): (0, -.20), (1, 1): (0, -.22), (2, 1): (.16, -.20), (0, 2): (0, .14), (1, 2): (0, .12), (2, 2): (.20, .22), (1, 4): (.05, -.04), (2, 4): (.04, .06), (1, 5): (.02, -.26), (2, 5): (.10, .18), (1, 6): (0, -.30), (2, 6): (.06, .28), (0, 6): (0, -.14)},
         "sleep": {(0, 1): (0, .12), (1, 1): (-.02, .12), (2, 1): (-.46, .20), (0, 2): (0, -.06), (1, 2): (-.02, -.06), (2, 2): (-.46, -.12), (1, 6): (0, .06), (2, 6): (0, -.06)}}
def mask(mood, more):
    F = FACES[mood]
    def pt(i, j):
        a, s = abs(i), 1 if i >= 0 else -1; dx, dy = F.get((a, j), (0, 0)); x, y = MX[a] + dx, MY[j] + dy; z = 1.05 * math.sqrt(max(.02, 1 - (x / 1.62) ** 2 * .92 - (y / 2.0) ** 2 * .55)); x *= (.66, .90, 1, 1, 1, 1, .97, .80)[j]; y += (.30, .06, 0, 0, 0, 0, -.04, -.30)[j] * (a / 4) ** 2
        z += {(0, 3): .42, (1, 3): .10, (0, 4): .24, (0, 5): .10, (0, 6): .14, (1, 6): .20, (2, 6): .14, (1, 4): -.05, (2, 3): .12, (0, 0): .12, (0, 2): .06, (1, 2): .10, (2, 2): .08, (0, 1): .10, (1, 1): .10}.get((a, j), 0) + (.16 if mood == "laugh" and (a, j) in ((2, 3), (3, 3)) else .16 if mood == "rage" and j == 6 and a < 3 else 0)
        return V(TORN[j] if a == 0 else s * x, y, z)
    hole = lambda a, j: (a == 1 and j == 4 and mood != "sleep") or (a < 2 and j == 1)
    for side, n in ((1, "a"), (-1, "b")):
        i0 = len(Q); us = [0, 1, 2, 3, 4] if side > 0 else [-4, -3, -2, -1, 0]; ok = lambda u, v: not hole(int(abs(u)), int(v)); carve(lambda u, v: pt(int(round(u)), int(round(v))), 0, 0, "bronze", BRZ, METAL, deep=.75, us=us, vs=list(range(8)), sub=(.5 if side > 0 else 0, 0, .5, 1), keep=ok)
        for p, uv, c, a, k in Q[i0:]: Q.append(([x * V(.93, .95, 1) - V(0, 0, .16) for x in p[::-1]], [(233 + (u % 22), 49 + (v % 22)) for u, v in uv[::-1]], [V(.9, .7, .5)] * 4, 0, MATTE))
        edge = [pt(side * 4, j) for j in range(8)]; top = [pt(side * i, 7) for i in range(5)]; low_ = [pt(side * i, 0) for i in range(5)]
        for line, o in ((edge, (side, 0, 0)), (top, (0, 1, 0)), (low_, (0, -1, 0))): [face([a, b, b * V(.97, .97, 1) - V(0, 0, .24), a * V(.97, .97, 1) - V(0, 0, .24)], "rim", BRZ * .9, METAL, out=o, k=16) for a, b in zip(line, line[1:])]
        rim = lambda ij, w, cell="rim", col=BRZ: [strip_(pt(side * a[0], a[1]), pt(side * b[0], b[1]), w, cell, col) for a, b in zip(ij, ij[1:])]
        rim([(0, 2), (1, 2), (2, 2), (2, 1), (1, 1), (0, 1)], .075); 
        if mood != "sleep": rim([(1, 4), (2, 4), (2, 5), (1, 5), (1, 4)], .055)
        else: lid = [pt(side * 1, 4) + V(0, .02, .06), pt(side * 2, 4) + V(0, .02, .06)]; m = (lid[0] + lid[1]) / 2 + V(0, -.16, .08); [strip_(a, b, .055, "dark", W) for a, b in ((lid[0], m), (m, lid[1]))]; [strip_(m + V(d, .05, 0), m + V(d * 1.5, -.16, .02), .03, "dark", W) for d in (-.18, 0, .18)]
        more(side, pt); done(f"mask_{mood}_{n}", .7, .5)
def strip_(a, b, w, cell, col): d = unit(b - a); u = unit(np.cross(d, V(0, 0, 1))) * w; o = V(0, 0, .035); face([a - u + o, a + u + o, b + u + o, b - u + o], cell, col, METAL if cell != "dark" else MATTE, out=(0, 0, 1), k=16)
def leaves(s, pt):
    for i, (x, y, a) in enumerate(((.26, 1.58, .15), (.72, 1.48, .5), (1.10, 1.16, .95), (1.34, .66, 1.35))): d = V(math.sin(a) * s, math.cos(a), .12); e = V(math.cos(a) * s, -math.sin(a), 0); c = V(s * x, y, .42 - .10 * i); hull([c - d * .1, c + d * .28 + e * .26, c + d * .28 - e * .26, c + d * .75, c + d * .3 + V(0, 0, .16)], "grass", V(1, 1, .85), k=20)
def locks(s, pt):
    for x, y, z, l in ((1.30, 1.0, .05, 2.4), (1.50, .6, -.10, 2.3)): tube([((s * x, y, z), .17), ((s * (x + .10), y - l * .35, z + .06), .21), ((s * (x - .02), y - l * .7, z), .17), ((s * (x + .06), y - l, z + .08), .05)], "green", W, METAL, n=5, k=16)
    c = pt(s * 2, 4) + V(-.12 * s, -.42, .10); hull([c + V(0, .34, 0), c + V(-.10, 0, .03), c + V(.10, 0, .03), c + V(0, -.12, 0), c + V(0, 0, .10)], "glass", V(.8, 1, 1), kind=GEM)
def flames(s, pt):
    for x, y, a, l in ((.22, 1.5, .08, .95), (.66, 1.45, .32, 1.15), (1.08, 1.2, .7, .95), (1.36, .75, 1.1, .75)): d = V(math.sin(a) * s, math.cos(a), 0); e = V(math.cos(a) * s, -math.sin(a), 0); c = V(s * x, y, .35 - x * .2); hull([c - e * .26, c + e * .26, c + V(0, 0, .22), c - V(0, 0, .2), c + d * l * .6 + e * .22, c + d * l + e * .02], "bronze", V(1, .82, .7), METAL, k=16)
    hull([pt(s * 1, 6) + V(-.12 * s, .02, .02), pt(s * 1, 6) + V(0, .24, .0), pt(s * 2, 6) + V(.06 * s, .20, 0), pt(s * 2, 6) + V(.05 * s, -.04, .02), (pt(s * 1, 6) + pt(s * 2, 6)) / 2 + V(0, .06, .20)], "rim", W, METAL)
    [hull([pt(s * 1, 2) + V(x, .02, .06), pt(s * 1, 2) + V(x + .16, .02, .06), pt(s * 1, 2) + V(x + .08, -.26, .08), pt(s * 1, 2) + V(x + .08, -.02, .16)], "pale", W) for x in (-.18 if s > 0 else -.02, .12 if s > 0 else -.30)]
def cap(s, pt):
    for x, y, r in ((.34, 1.66, .34), (.86, 1.48, .32), (1.22, 1.12, .28)): lump((s * x, y, .36 - x * .16), (r, r * .9, r * .8), "bronze", 9, V(1, .92, .82), METAL)
    if s > 0: g = [V(.02 + math.cos(a) * r_, 1.14 + math.sin(a) * r_, 1.16) for a, r_ in ((-2.2, .34), (-1.2, .36), (-.2, .34), (.8, .30))]; [strip_(a, b, .08, "light", W) for a, b in zip(g, g[1:])]
mask("laugh", leaves); mask("weep", locks); mask("rage", flames); mask("sleep", cap)
#MORE#
if __name__ == "__main__": write(sys.argv[1], sys.argv[2])
