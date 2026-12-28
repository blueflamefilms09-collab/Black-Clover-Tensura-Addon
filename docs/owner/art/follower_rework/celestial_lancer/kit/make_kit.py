"""Models the solid things of the Celestial Lancer's attacks in Blender (the fair of the sky): the comet's crystal, the posts of the lane, the chandelier, the carousel with its horses, the giant lance, the swan, sweets, music box, kaleidoscope, rocket, cushion and rosette. Unwraps them onto magic_kit_lancer.png,
bakes the soft shade of joints into the corners' colours, saves kit.blend beside this file and writes LancerModels.java (drawn by LancerMoves.show).
  <python with bpy> make_kit.py <LancerModels.java to write> <magic_kit_lancer.png>
Blocks, y up, fronts look along +z, +x is their left. The modelling helpers and the export are those of granite_warden/kit/make_kit.py (read, not changed). A face whose kind has 32 in it takes the dye of the moment."""
import os, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
src = open(os.path.join(HERE, "../../granite_warden/kit/make_kit.py"), encoding="utf8").read(); a, b = src.index("import base64"), src.index("# ================================================================== the lion"); exec(src[a:b])
END = src[src.index("# ------------------------------------------------------------------ into Blender"):].replace("GraniteModels", "LancerModels").replace("Granite Warden", "Celestial Lancer").replace("granite_warden", "celestial_lancer")
DYE = 32; cs = lambda a: (math.cos(a), math.sin(a))
def lathe(rows, cell, n=8, axis="y", caps=(True, True), at=(0, 0, 0), **q):
    """a turned piece through (radius, along) rows"""
    f = {"y": lambda c, s, r, h: V(s * r, h, c * r), "z": lambda c, s, r, h: V(c * r, s * r, h), "x": lambda c, s, r, h: V(h, s * r, c * r)}[axis]; loft([[V(at) + f(*cs(T * (j + .5) / n), r, h) for j in range(n)] for r, h in rows], cell, caps=caps, **q)
def wrap(rows, cell, n, turns=1., span=(0., 1.), axis="y", kind=MATTE, col=W, start=.5, at=(0, 0, 0)):
    """a turned skin that shows a picture of the sheet, `turns` times round it, rows of (radius, along, how far down the picture)"""
    X, Y, a, b = AT[cell]; f = (lambda c, s, r, h: V(s * r, h, c * r)) if axis == "y" else (lambda c, s, r, h: V(c * r, s * r, h))
    for (r0, h0, v0), (r1, h1, v1) in zip(rows, rows[1:]):
        for j in range(n):
            g0, g1 = T * (j + start) / n, T * (j + 1 + start) / n; u0 = (turns * j / n) % 1; u1 = u0 + turns / n; u1 = min(u1, 1.); p = [V(at) + f(*cs(g), r, h) for g, r, h in ((g0, r0, h0), (g1, r0, h0), (g1, r1, h1), (g0, r1, h1))]
            uv = [(X + .3 + (a - .6) * u, Y + .3 + (b - .6) * v) for u, v in ((u0, v0), (u1, v0), (u1, v1), (u0, v1))]; quad(p, uv, V(col), kind)
def picture(pts, cell, col=W, kind=MATTE): x, y, a, b = AT[cell]; quad(pts, [(x + .3, y + b - .3), (x + a - .3, y + b - .3), (x + a - .3, y + .3), (x + .3, y + .3)], col, kind)
def slab(x0, x1, y0, y1, z0, z1, cell, c=.05, **q): stone(x0, x1, y0, y1, z0, z1, cell, c, **q)
def spike(foot, d, l, half, sides, cell, col=W, kind=GEM, waist=.3):
    """a cut spike: thin at the foot, widest at `waist`, a point; the picture runs along it, its facets go light and dark in turn"""
    d = unit(V(d)); foot = V(foot); x = unit(np.cross(d, V(.31, .2, .93))); y = np.cross(d, x); X, Y, a, b = AT[cell]; ring = lambda f, r: [foot + d * l * f + (x * math.cos(T * j / sides) + y * math.sin(T * j / sides)) * r for j in range(sides)]; A, B, C = ring(0, half * .55), ring(waist, half), foot + d * l
    for j in range(sides):
        k = (j + 1) % sides; u = X + 8 * (j % 8); tone = V(col) * (.80, 1.06, .92, 1.0)[j % 4]
        for f, uv in (([A[j], A[k], B[k], B[j]], [(u + .4, Y + b - 1), (u + 7.6, Y + b - 1), (u + 7.6, Y + b * .62), (u + .4, Y + b * .62)]), ([B[j], B[k], C, C], [(u + .4, Y + b * .62), (u + 7.6, Y + b * .62), (u + 4, Y + 1), (u + 4, Y + 1)])):
            n = np.cross(f[2] - f[0], f[3] - f[1] if f[2] is not f[3] else f[2] - f[1]); f, uv = (f, uv) if n @ (sum(f) / 4 - foot - d * l * .4) > 0 else ([f[i] for i in (1, 0, 3, 2)], [uv[i] for i in (1, 0, 3, 2)]); quad(f, uv, tone, kind)
ROSE_, BLUE_, PALE_ = V(1, .62, .78), V(.55, .66, 1), V(1, .9, .95)

# ================================================================== Comet Charge: the crystal in the head (it flies along +z), a post of the lane, the great star
spike((0, 0, -.9), (0, 0, 1), 3.0, .62, 8, "crys", V(1, .72, .84))
for j in range(8): c, s = cs(T * (j + .5) / 8); spike((c * .30, s * .30, .35 if j % 2 else .1), (c * .9, s * .9, -1.0 if j % 2 else -.55), 1.75 if j % 2 else 1.25, .27, 4, "crys", BLUE_ * 1.15 if j % 2 else ROSE_, waist=.25)
done("core", .3, .7)
slab(-.24, .24, 0, .14, -.24, .24, "white", .03); lathe([(.19, .14), (.19, .22), (.11, .30)], "gold", 6, kind=METAL); wrap([(.085, .28, 1), (.085, 3.25, 0)], "stripe", 6, 1.0); lathe([(.10, 3.2), (.17, 3.27), (.17, 3.38), (.09, 3.46)], "gold", 6, kind=METAL); spike((0, 3.44, 0), (0, 1, 0), .62, .11, 4, "gold", kind=METAL); done("post", .2, .7)
for v, l, h, c in [((s if i == 0 else 0, s if i == 1 else 0, s if i == 2 else 0), 1.0, .17, V(1, .95, .85)) for i in range(3) for s in (1, -1)] + [((a, b_, c), .62, .13, V(1, .66, .80)) for a in (1, -1) for b_ in (1, -1) for c in (1, -1)]: spike(V(v) * 0, v, l, h, 4, "crys", c, waist=.2)
done("nova", .1, .85)

# ================================================================== The Chandelier: its stem (y 0 = the lowest ring of arms), one arm along +z (4 long, three candles), one arm for one candle, a drop, the end of a candle
lathe([(.05, -2.35), (.16, -2.2), (.05, -2.0)], "gold", 6, kind=METAL); lathe([(.04, -2.0), (.30, -1.62), (.10, -1.25)], "crys", 6, col=V(.86, .92, 1.0), kind=GEM); lathe([(.10, -1.3), (.42, -1.1), (.30, -.85), (.55, -.55), (.85, -.28), (.85, -.05), (.40, .10), (.24, .35), (.24, .85), (.52, 1.05), (.36, 1.3), (.62, 1.55), (.62, 1.75), (.28, 1.95), (.18, 2.6), (.40, 2.8), (.28, 3.0), (.46, 3.2), (.46, 3.35), (.18, 3.5), (.10, 4.2), (.24, 4.4), (.10, 4.6)], "gold", 8, kind=METAL)
wrap([(.87, -.28, 1), (.87, -.05, 0)], "trim", 8, 1, kind=METAL); lathe([(.245, .35), (.33, .60), (.245, .85)], "rose", 8, caps=(False, False), kind=GEM); done("stem", .5, .6)
def candle(x, y, z, r=.13, h=.66): lathe([(r * 2.1, y - .05), (r * 2.5, y + .10)], "gold", 6, caps=(True, True), at=(x, 0, z), kind=METAL); lathe([(r, y + .08), (r * .95, y + h)], "wax", 6, caps=(False, True), at=(x, 0, z), k=30)
def arm_(pts, w): loft(path([((0, y, z), w * s, w * s * 1.25) for z, y, s in pts], 4, 0, .5), "gold", kind=METAL)
arm_([(.5, -.15, 1.0), (1.1, -.62, 1.1), (1.9, -.86, 1.05), (2.8, -.72, .95), (3.5, -.22, .85), (3.95, .30, .7)], .15); arm_([(.65, .02, .8), (1.15, .42, .7), (1.65, .30, .6), (1.62, -.10, .5), (1.32, -.10, .35)], .13)
arm_([(2.9, -.60, .7), (3.05, -.05, .6), (2.72, .18, .5), (2.52, -.08, .35)], .12); loft(path([((-.62, .20, 3.86), .07, .09), ((0, .10, 3.98), .09, .10), ((.62, .20, 3.86), .07, .09)], 4), "gold", kind=METAL); [candle(x, .34, z) for x, z in ((-.62, 3.86), (0, 3.98), (.62, 3.86))]; done("arm3", .25, .65)
arm_([(.3, -.12, 1.0), (.9, -.50, 1.1), (1.6, -.52, 1.0), (2.2, -.12, .9), (2.5, .30, .7)], .13); arm_([(.55, .05, .8), (1.0, .32, .7), (1.32, .12, .6), (1.15, -.12, .4)], .11); candle(0, .32, 2.5, .15, .78); done("arm1", .25, .65)
lathe([(.02, 0), (.05, -.06), (.02, -.12)], "gold", 4, kind=METAL); spike((0, -.62, 0), (0, 1, 0), .52, .15, 5, "crys", V(.95, .92, 1.0), waist=.42); done("drop", .1, .8)
lathe([(.14, 0), (.16, .25), (.13, .5)], "wax", 6, k=30); lathe([(.02, .5), (.02, .62)], "hole", 4); done("stub", .1, .8)

# ================================================================== The Carousel: platform (radius 3.9), canopy (its rim at y 0, radius 4.35), the mirrored crown that hangs in its middle, a column, a horse on its pole
n = 12; pt = lambda r, h, j: V(r * math.sin(T * (j + .5) / n), h, r * math.cos(T * (j + .5) / n))
wrap([(3.95, 0, 1), (3.95, .34, 0)], "trim", n, 3, kind=METAL); wrap([(3.95, .34, 0), (3.60, .42, .3)], "gold", n, 1, kind=METAL)
for j in range(n):
    X, Y, a, b = AT["planks"]; f = [pt(3.60, .42, j), pt(3.60, .42, j + 1), pt(1.5, .42, j + 1), pt(1.5, .42, j)]; u = a / 4 * (j % 4); quad(f, [(X + u + .4, Y + .4), (X + u + 15.6, Y + .4), (X + u + 11.5, Y + b - .4), (X + u + 4.5, Y + b - .4)], W * (1.04 if j % 2 else .9))
X, Y, a, b = AT["plate"]; cc = V(X + 24, Y + 24); R1 = [pt(1.52, .50, j) for j in range(n)]; uv = lambda p: tuple(cc + V(p[0], p[2]) / 1.52 * 21.5)
wrap([(1.52, .42, 1), (1.52, .50, 0)], "gold", n, 1, kind=METAL)
for f in ((0, 1, 2, 3), (0, 3, 4, 11), (11, 4, 5, 10), (10, 5, 6, 9), (9, 6, 7, 8)): quad([R1[i] for i in f], [uv(R1[i]) for i in f])
done("platform", .4, .7)
def cone(rows, flip=1, col=W):
    X, Y, a, b = AT["stripe"]
    for (r0, h0, v0), (r1, h1, v1) in zip(rows, rows[1:]):
        for j in range(n):
            u = X + 16 * (j % 4); f = [pt(r0, h0, j), pt(r0, h0, j + 1), pt(r1, h1, j + 1), pt(r1, h1, j)]; uvs = [(u + .4, Y + b * v0), (u + 15.6, Y + b * v0), (u + 15.6, Y + b * v1), (u + .4, Y + b * v1)]; f, uvs = (f, uvs) if flip > 0 else ([f[i] for i in (1, 0, 3, 2)], [uvs[i] for i in (1, 0, 3, 2)]); quad(f, uvs, V(col))
cone([(4.35, 0, .99), (2.6, .95, .55), (.55, 1.75, .02)]); cone([(4.30, -.02, .99), (1.1, 1.1, .4)], -1, W * .72)
wrap([(4.42, -.62, 1), (4.42, .02, 0)], "scal", n, 3, kind=LEAF); wrap([(4.36, 0, 1), (4.50, .07, .5), (4.32, .18, 0)], "gold", n, 1, kind=METAL)
lathe([(.62, 1.66), (.70, 1.80), (.30, 1.95), (.16, 2.15), (.30, 2.32), (.12, 2.48)], "gold", 6, kind=METAL); spike((0, 2.42, 0), (0, 1, 0), .8, .16, 4, "gold", kind=METAL); done("canopy", .4, .75)
n = 8
for j in range(n): X, Y, a, b = AT["mirror"]; u = 32 * (j % 2); quad([pt(.95, -1.1, j), pt(.95, -1.1, j + 1), pt(1.15, .9, j + 1), pt(1.15, .9, j)], [(X + u + .4, Y + b - .4), (X + u + 31.6, Y + b - .4), (X + u + 31.6, Y + .4), (X + u + .4, Y + .4)], W * (1.08 if j % 2 else .95), GEM); loft(path([((pt(.97, -1.12, j)), .06, .06), ((pt(1.17, .92, j)), .06, .06)], 3), "gold", kind=METAL)
wrap([(.80, -1.30, 1), (1.02, -1.26, .6), (1.02, -1.06, 0)], "trim", 8, 1, kind=METAL); lathe([(.05, -1.75), (.30, -1.5), (.82, -1.28)], "gold", 8, caps=(True, False), kind=METAL); done("crown", .3, .75)
lathe([(.14, 0), (.07, .2)], "gold", 5, kind=METAL); wrap([(.065, .15, 1), (.065, 4.0, 0)], "rope", 4, 1, kind=METAL); lathe([(.07, 3.85), (.17, 4.12)], "gold", 5, kind=METAL); done("column", .2, .8)
# the horse: 2.3 long, its middle (where the pole goes through) at 0; parts: 0 body, 1 fore legs (joint 0 -.18 .55), 2 hind legs (joint 0 -.10 -.62), 3 tail (joint 0 .22 -.95), 4 head and neck, 5 pole
def oval(z, y, w, h, sides=6): return [V(math.cos(T * (j + .5) / sides) * w, y + math.sin(T * (j + .5) / sides) * h, z) for j in range(sides)]
hs = dict(kind=MATTE | DYE, k=14); part = 0
loft([oval(-.98, .16, .12, .14), oval(-.82, .10, .27, .30), oval(-.45, .04, .33, .36), oval(.45, .04, .34, .38), oval(.72, .12, .25, .33), oval(.86, .20, .14, .20)], "horse", **hs)
hull([V(s * x, y, z) for s in (1, -1) for x, y, z in ((.325, -.10, -.22), (.325, -.10, .26), (.31, .22, .28), (.31, .22, -.24), (.16, .37, .24), (.16, .37, -.20))], "saddle"); hull([V(s * x, y, z) for s in (1, -1) for x, y, z in ((.18, .34, -.20), (.18, .52, -.26), (.14, .36, .18), (.10, .50, .20), (.16, .42, 0))], "blue", W * 1.1)
for z in (.27,): hull([V(s * x, y, z + d) for s in (1, -1) for d in (-.045, .045) for x, y in ((.36, .02), (.18, .42), (.18, -.38))], "gold", kind=METAL)
part = 4
loft(path([((0, .12, .62), .20, .30), ((0, .48, .80), .16, .23), ((0, .86, .94), .125, .17), ((0, 1.10, 1.02), .11, .15)], 6), "horse", **hs)
loft([[V(x * w, 1.13 + c + y * h, z) for x, y in ((1, -.4), (.85, .6), (0, 1), (-.85, .6), (-1, -.4), (0, -1))] for z, w, h, c in ((.90, .10, .12, .04), (1.05, .135, .17, .02), (1.30, .105, .12, -.08), (1.52, .085, .10, -.17), (1.60, .06, .06, -.20))], "horse", **hs)
for s in (1, -1): spike((s * .075, 1.24, .97), (s * .25, 1, -.1), .24, .05, 4, "horse", kind=MATTE | DYE); X, Y, a, b = AT["eye"]; q = [V(s * .128, 1.11, 1.10), V(s * .115, 1.11, 1.20), V(s * .112, 1.22, 1.20), V(s * .124, 1.22, 1.10)]; q = q if s < 0 else [q[i] for i in (1, 0, 3, 2)]; q = [p + V(s * .012, 0, 0) for p in q]; quad(q, [(X, Y + b), (X + a, Y + b), (X + a, Y), (X, Y)])
for (y0, z0), (y1, z1), (y2, z2) in (((.30, .50), (.48, .62), (.74, .60)), ((.66, .66), (.88, .78), (1.10, .76)), ((1.02, .80), (1.26, .90), (1.34, 1.02))): hull([V(x, y, z) for x in (.055, -.055) for y, z in ((y0, z0 + .06), (y1, z1), (y2, z2 + .10), (y0 + .06, z0 - .16), (y2 - .14, z2 - .14))], "mane")
for i, (x, y, z) in enumerate(((.20, .34, .76), (-.20, .34, .76), (0, .30, .96))): hull([V(x, y, z) + V(*d) * .13 for d in ((0, 1, 0), (0, -1, 0), (0, .2, 1), (0, .2, -1), (1 if x >= 0 else -1, 0, 0))], ("white", "sapph")[i // 2], W * 1.1)
hull([V(s * .115, y, z) for s in (1, -1) for y, z in ((1.02, 1.38), (1.14, 1.36), (1.02, 1.43), (1.14, 1.41))], "gold", kind=METAL)
part = 1
for s, a1, a2 in ((1, .20, -.36), (-1, .42, -.10)): x = s * .19; loft(path([((x, -.08, .55), .11, .14), ((x, -.46, .56 + a1 * 1.35), .068, .08), ((x, -.80, .56 + a1 * 1.5 + a2 * .5), .045, .05), ((x, -.92, .56 + a1 * 1.5 + a2 * .62), .055, .065)], 4), "horse", **hs); lathe([(.085, -1.05), (.065, -.92)], "gold", 4, at=(x, 0, .57 + a1 * 1.5 + a2 * .64), kind=METAL)
part = 2
for s, a1, a2 in ((1, -.10, -.34), (-1, -.30, -.40)): x = s * .19; loft(path([((x, -.0, -.62), .13, .19), ((x, -.34, -.62 + a1 * .5), .09, .12), ((x, -.50, -.68 + a1), .06, .075), ((x, -.92, -.72 + a1 + a2), .055, .065)], 4), "horse", **hs); lathe([(.085, -1.05), (.065, -.92)], "gold", 4, at=(x, 0, -.72 + a1 + a2 * 1.05), kind=METAL)
part = 3; loft(path([((0, .22, -.93), .07, .07), ((0, .34, -1.18), .12, .12), ((0, .16, -1.45), .14, .13), ((0, -.14, -1.60), .10, .09), ((0, -.40, -1.78), .01, .01)], 5), "mane")
part = 5; wrap([(.045, -1.55, 1), (.045, 1.9, 0)], "rope", 4, 1, kind=METAL); lathe([(.05, 1.85), (.11, 1.95), (.02, 2.12)], "gold", 4, kind=METAL); done("horse", .3, .65)
# ================================================================== Twelve Paces: the giant lance along +z (10 long, seven parts that break off from the point), a splinter, the bell guard is part 7
RA = lambda z: .10 + .80 * (1 - z / 10) ** .85; cut_ = (0, 1.5, 3.0, 4.5, 6.0, 7.4, 8.7, 10)
for g in range(7):
    part = g; z0, z1 = cut_[g], cut_[g + 1]; X, Y, a, b = AT["crys"]; n = 8
    for j in range(n):
        c0, s0 = cs(T * j / n); c1, s1 = cs(T * (j + 1) / n); r0, r1 = RA(z0), .015 if g == 6 else RA(z1); f = [V(c0 * r0, s0 * r0, z0), V(c1 * r0, s1 * r0, z0), V(c1 * r1, s1 * r1, z1), V(c0 * r1, s0 * r1, z1)]; u = X + 8 * j; v = Y + 9 * g
        quad(f, [(u + .4, v + 9), (u + 7.6, v + 9), (u + 7.6, v + .3), (u + .4, v + .3)], (BLUE_ * 1.08, V(1, .60, .78), V(1, .80, .90), V(1, .52, .72))[j % 4], GEM)
    m = 5
    for w_ in (0, 1): loft(path([((math.cos(q) * (RA(z) + .03), math.sin(q) * (RA(z) + .03), z), .05 + .07 * (1 - z / 10), .10 + .12 * (1 - z / 10)) for z in np.linspace(z0, min(z1, 9.3), m) for q in [z * 1.05 + w_ * math.pi]], 3), "gold", kind=METAL)
part = 7; lathe([(.10, -2.4), (.22, -2.2), (.10, -2.0), (.13, -1.9), (.13, -.9), (.55, -.75), (1.15, -.15), (1.30, .12), (.90, .20)], "gold", 10, axis="z", caps=(True, True), kind=METAL); done("great", .2, .8)
spike((0, 0, -.7), (0, 0, 1), 1.5, .26, 4, "crys", V(1, .66, .82), waist=.4); done("splinter", .1, .85)

# ================================================================== The Swan: body (its front +z), neck (straight along +z, 1 long, for bending), head with beak (part 1 = lower beak), crown, one wing along +x (4.4 long)
sk = dict(kind=GEM, col=V(1.0, .97, 1.0)); ov = lambda z, y, w, h, n=8: [V(math.cos(T * (j + .5) / n) * w, y + math.sin(T * (j + .5) / n) * h * (1 if math.sin(T * (j + .5) / n) > 0 else 1.15), z) for j in range(n)]
loft([ov(-1.75, .55, .10, .10), ov(-1.35, .35, .45, .38), ov(-.6, .10, .82, .68), ov(.25, .02, .88, .76), ov(.95, .10, .66, .66), ov(1.40, .30, .34, .42)], "down", k=16, **sk)
X, Y, a, b = AT["feather"]
def plume(p0, p1, w0, w1, u, col=W, up=(0, 1, 0)):
    p0, p1 = V(p0), V(p1); s = unit(np.cross(p1 - p0, V(up))); quad([p0 - s * w0, p0 + s * w0, p1 + s * w1, p1 - s * w1], [(X + u * 8 + .3, Y + 1), (X + u * 8 + 15.7, Y + 1), (X + u * 8 + 15.7, Y + 63.6), (X + u * 8 + .3, Y + 63.6)], V(col), LEAF)
for i, (x, y, z) in enumerate(((0, 1.35, -2.75), (-.45, 1.15, -2.75), (.45, 1.15, -2.75), (-.8, .8, -2.5), (.8, .8, -2.5), (0, .8, -2.95))): plume((x * .3, .35 + .1 * (i == 0), -1.35), (x, y, z), .20, .34, i % 4 * 2, V(1, .92, .97) if i % 2 else V(.86, .90, 1))
done("swan", .4, .7)
loft([ov(z, 0, w, w * 1.05, 7) for z, w in ((0, .40), (.12, .335), (.25, .285), (.38, .25), (.5, .225), (.62, .21), (.75, .195), (.88, .19), (1, .20))], "down", caps=(False, False), k=30, **sk); done("neck", .3, .75)
loft([ov(-.32, 0, .16, .17, 7), ov(-.12, .06, .27, .27, 7), ov(.14, .05, .26, .25, 7), ov(.36, -.02, .16, .16, 7)], "white", k=20, **sk)
hull([V(s * x, y, z) for s in (1, -1) for x, y, z in ((.15, -.01, .30), (.13, .10, .32), (.10, .02, .95), (.05, -.02, 1.02), (.08, .10, .60))], "beak"); lump((0, .16, .40), (.10, .09, .10), "hole", 5)
for s in (1, -1): e_ = [V(s * .262, .02, -.02), V(s * .262, .02, .16), V(s * .245, .18, .16), V(s * .245, .18, -.02)]; ex, ey, ew, eh = AT["eye"]; e_ = e_ if s < 0 else [e_[i] for i in (1, 0, 3, 2)]; quad([p + V(s * .02, 0, 0) for p in e_], [(ex, ey + eh), (ex + ew, ey + eh), (ex + ew, ey), (ex, ey)])
part = 1; hull([V(s * x, y, z) for s in (1, -1) for x, y, z in ((.13, -.04, .30), (.11, -.12, .32), (.08, -.05, .88), (.05, -.08, .90))], "beak", W * .85); done("swanhead", .2, .75)
wrap([(.24, 0, 1), (.27, .16, 0)], "trim", 8, 1, kind=METAL)
for j in range(5): c, s = cs(T * j / 5); spike((c * .23, .12, s * .23), (c * .35, 1, s * .35), .34, .10, 4, "gold", kind=METAL); lump((c * .35, .48, s * .35), (.05, .05, .05), "rose", 5, col=W * 1.15)
done("crown_", .1, .85)
loft(path([((.0, .0, .0), .16, .30), ((1.2, .12, .22), .14, .26), ((2.4, .06, .30), .10, .18), ((3.4, -.04, .10), .05, .09)], 5), "down", k=24, **sk)
for i in range(6): x = .1 + .56 * i; plume((x, .08, .1), (x + .15 + .10 * i, -.10, -1.30 - .16 * i), .32, .36, i % 4 * 2, V(1, .93, .97))
for i in range(6): f = i / 5; plume((2.0 + 1.35 * f, .04, .16), (2.7 + 1.75 * f, -.06, -2.15 + 2.15 * f ** 1.3), .20, .30, (i + 1) % 4 * 2, V(.84, .89, 1) if i % 2 else V(1, .90, .96))
for i in range(5): x = .1 + .62 * i; plume((x, .20, .18), (x + .12, .16, -.72), .33, .34, i % 4 * 2, V(1, .84, .92))
done("wing", .35, .75)

# ================================================================== A sugar star (dyed), the paper bag with its bow
kn = [V(0, 1, 0), V(0, -1, 0)] + [V(math.cos(T * j / 5) * .90, .42, math.sin(T * j / 5) * .90) for j in range(5)] + [V(math.cos(T * (j + .5) / 5) * .90, -.42, math.sin(T * (j + .5) / 5) * .90) for j in range(5)]
lump((0, 0, 0), (.62, .62, .62), "sugar", 8, col=W * .95, kind=MATTE | DYE)
for k_ in kn:
    d_ = unit(k_); x_ = unit(np.cross(d_, V(.3, .2, .93))); y_ = np.cross(d_, x_); loft([[d_ * h + (x_ * math.cos(T * j / 5) + y_ * math.sin(T * j / 5)) * r for j in range(5)] for r, h in ((.36, .42), (.29, .76), (.16, .93))], "sugar", caps=(False, True), col=W * 1.04, kind=MATTE | DYE)
done("sweet", .5, .6)
# a crumb: two of its knobs still on a jagged bit of the candy
for d_, k in ((unit(V(.35, 1, .1)), 1.0), (unit(V(-.9, .35, .25)), .85)):
    x_ = unit(np.cross(d_, V(.3, .2, .93))); y_ = np.cross(d_, x_); loft([[d_ * h * k + (x_ * math.cos(T * j / 5) + y_ * math.sin(T * j / 5)) * r * k for j in range(5)] for r, h in ((.44, .02), (.36, .52), (.18, .84))], "sugar", caps=(True, True), col=W * 1.0, kind=MATTE | DYE)
done("crumb", .5, .6)
R0 = [V(x, -.55, z) for x, z in ((.34, .24), (-.34, .24), (-.34, -.24), (.34, -.24))]; R1 = [V(x, .40, z) for x, z in ((.38, .27), (-.38, .27), (-.38, -.27), (.38, -.27))]; R2 = [V(x, .52, z) for x, z in ((.16, .10), (-.16, .10), (-.16, -.10), (.16, -.10))]; R3 = [V(x, .86, z) for x, z in ((.36, .16), (-.36, .16), (-.36, -.16), (.36, -.16))]
for A_, B_, v0, v1 in ((R0, R1, 1, .12), (R1, R2, .12, .06), (R2, R3, .06, 0)):
    for j in range(4): bx, by_, bw, bh = AT["bag"]; f = [A_[(j + 1) % 4], A_[j], B_[j], B_[(j + 1) % 4]]; quad(f, [(bx + .3, by_ + .3 + 63.4 * v0), (bx + 63.7, by_ + .3 + 63.4 * v0), (bx + 63.7, by_ + .3 + 63.4 * v1), (bx + .3, by_ + .3 + 63.4 * v1)], W, LEAF)
quad(R0, [(97, 97), (127, 97), (127, 127), (97, 127)], W * .8)
for s in (1, -1): loft(path([((0, .52, .13), .03, .07), ((s * .22, .68, .20), .03, .13), ((s * .42, .56, .20), .03, .13), ((s * .22, .46, .18), .03, .10), ((0, .52, .13), .03, .05)], 4), "blue"); loft(path([((s * .02, .50, .15), .02, .06), ((s * .16, .28, .26), .02, .08), ((s * .24, .06, .30), .02, .09)], 4), "blue")
lump((0, .52, .16), (.08, .08, .07), "gold", 6, kind=METAL); done("bag", .2, .75)

# ================================================================== The music box (6.4 wide): floor with walls (part 0), lid hinged at the back edge (y 1.0, z -2.6; part 1, drawn standing up), drum, comb, key, turntable
slab(-3.1, 3.1, .0, .18, -2.5, 2.5, "gold", .06, kind=METAL); vx_, vy_, vw_, vh_ = AT["velvet"]
for i in range(4):
    for j in range(3): x0, x1 = -2.9 + 1.45 * i, -1.45 + 1.45 * i; z0, z1 = -2.3 + 4.6 / 3 * j, -2.3 + 4.6 / 3 * (j + 1); quad([V(x0, .20, z1), V(x1, .20, z1), V(x1, .20, z0), V(x0, .20, z0)], [(vx_ + .5, vy_ + 31), (vx_ + 63, vy_ + 31), (vx_ + 63, vy_ + .5), (vx_ + .5, vy_ + .5)], W * (1.05 if (i + j) % 2 else .92))
def panel(p, q, h0, h1, th, n):
    p, q = V(p), V(q); d = (q - p) / n; o = unit(np.cross(V(0, 1, 0), q - p)) * th
    for i in range(n):
        A_, B_ = p + d * i, p + d * (i + 1); up_ = lambda v, h: v + V(0, h, 0); picture([up_(B_ - o, h0), up_(A_ - o, h0), up_(A_ - o, h1), up_(B_ - o, h1)], "lacq"); picture([up_(A_ + o, h0), up_(B_ + o, h0), up_(B_ + o, h1), up_(A_ + o, h1)], "blue"); picture([up_(A_ + o, h1), up_(B_ + o, h1), up_(B_ - o, h1), up_(A_ - o, h1)], "gold", kind=METAL)
panel((3.0, 0, 2.45), (-3.0, 0, 2.45), .12, .92, .09, 3); panel((-3.0, 0, -2.45), (3.0, 0, -2.45), .12, .92, .09, 3); panel((-3.0, 0, 2.45), (-3.0, 0, -2.45), .12, .92, .09, 2); panel((3.0, 0, -2.45), (3.0, 0, 2.45), .12, .92, .09, 2)
for x in (-3.02, 3.02):
    for z in (-2.47, 2.47): lathe([(.26, 0), (.30, .10), (.20, .22), (.20, .90), (.30, 1.0), (.26, 1.10)], "rose", 6, at=(x, 0, z)); lump((x, 1.24, z), (.20, .20, .20), "gold", 6, kind=METAL)
part = 1
slab(-3.1, 3.1, 1.0, 5.1, -2.72, -2.55, "lacq", .05); x0, y0, w0, h0 = AT["mirror"]
for i in range(2): quad([V(-2.55 + 2.55 * i, 1.35, -2.53), V(2.55 * i, 1.35, -2.53), V(2.55 * i, 4.55, -2.53), V(-2.55 + 2.55 * i, 4.55, -2.53)], [(x0 + 32 * i + .4, y0 + 63.6), (x0 + 32 * i + 31.6, y0 + 63.6), (x0 + 32 * i + 31.6, y0 + .4), (x0 + 32 * i + .4, y0 + .4)], W * 1.05, GEM)
for a_, b_ in (((-2.65, 1.30), (2.65, 1.30)), ((-2.65, 4.62), (2.65, 4.62)), ((-2.62, 1.3), (-2.62, 4.62)), ((2.62, 1.3), (2.62, 4.62))): loft(path([((a_[0], a_[1], -2.50), .10, .08), ((b_[0], b_[1], -2.50), .10, .08)], 4), "gold", kind=METAL)
loft(path([((s_, y_, -2.62), .13, .11) for s_, y_ in ((-3.1, 5.05), (-1.9, 5.45), (-.7, 5.30), (0, 5.85), (.7, 5.30), (1.9, 5.45), (3.1, 5.05))], 4), "gold", kind=METAL); lump((0, 5.98, -2.6), (.26, .26, .16), "rose", 6, kind=GEM); done("box", .5, .6)
wrap([(.48, -1.5, 1), (.48, 1.5, 0)], "drum", 10, 1, axis="z", kind=METAL); lathe([(.56, -1.62), (.56, -1.48)], "gold", 10, axis="z", kind=METAL); lathe([(.56, 1.48), (.56, 1.62)], "gold", 10, axis="z", kind=METAL)
for i in range(18): c, s = cs(i * 2.4); spike((c * .46, s * .46, -1.35 + 2.7 * (i * .618 % 1)), (c, s, 0), .16, .05, 3, "gold", W * 1.1, METAL)
done("drum", .2, .8)
slab(-.10, .30, -.05, .12, -1.5, 1.5, "gold", .03, kind=METAL)
for i in range(10): z = -1.38 + .306 * i; hull([V(x, y, w) for x in (-.65 - .03 * i, -.08) for y in (.02, .08) for w in (z - .10, z + .10)], "mirror", kind=METAL)
done("comb", .1, .85)
lathe([(.08, 0), (.08, .75), (.16, .8), (.10, .9)], "gold", 6, axis="z", kind=METAL)
for s in (1, -1):
    ring_ = [(s * (.12 + .42 * (1 - math.cos(a)) * .5 * 1.55), .36 * math.sin(a), 1.0) for a in np.linspace(0, T, 9)]; loft(path([(p, .085, .085) for p in ring_], 4), "gold", kind=METAL); lump((s * .46, 0, 1.0), (.20, .22, .05), "rose", 6, kind=GEM)
lump((0, 0, 1.0), (.15, .15, .15), "gold", 6, kind=METAL); done("key", .1, .8)
n = 12; pt = lambda r, h, j: V(r * math.sin(T * (j + .5) / n), h, r * math.cos(T * (j + .5) / n)); px_, py_, a, b = AT["plate"]; cc = V(px_ + 24, py_ + 24); R1 = [pt(1.15, .34, j) for j in range(n)]; uv = lambda p: tuple(cc + V(p[0], p[2]) / 1.15 * 21.5)
wrap([(1.22, .16, 1), (1.22, .28, .4), (1.15, .34, 0)], "gold", n, 1, kind=METAL); [quad([R1[i] for i in f], [uv(R1[i]) for i in f]) for f in ((0, 1, 2, 3), (0, 3, 4, 11), (11, 4, 5, 10), (10, 5, 6, 9), (9, 6, 7, 8))]; done("turntable", .3, .8)

# ================================================================== The kaleidoscope: an open brass tube along +z (its mouth at 0, radius 1.9 there), pieces of coloured glass (flat in x y, dyed)
n = 12
wrap([(1.98, -2.6, 0), (2.05, .10, 1)], "brass", n, 4, axis="z", kind=METAL); wrap([(1.62, -5.2, 0), (1.72, -2.5, 1)], "blue", n, 3, axis="z"); wrap([(1.28, -7.4, 0), (1.38, -5.1, 1)], "brass", n, 3, axis="z", kind=METAL)
for r0, z0, z1 in ((2.22, .22, -.12), (2.12, -2.35, -2.68), (1.82, -5.0, -5.30), (1.50, -7.2, -7.62)): lathe([(r0 * .93, z1), (r0, z1 + .06), (r0, z0 - .06), (r0 * .93, z0)], "gold", n, axis="z", caps=(z1 > -7 or True, False), kind=METAL)
mx, my, mw, mh = AT["mirror"]
for j in range(n):      # inside: mirrors that run into the dark
    c1, s1 = cs(T * (j + .5) / n); c0, s0 = cs(T * (j + 1.5) / n); q_ = [V(c1 * 2.06, s1 * 2.06, .22), V(c0 * 2.06, s0 * 2.06, .22), V(c0 * 1.6, s0 * 1.6, -1.9), V(c1 * 1.6, s1 * 1.6, -1.9)]; u = 16 * (j % 4); quad(q_, [(mx + u + .4, my + .4), (mx + u + 15.6, my + .4), (mx + u + 15.6, my + 63.6), (mx + u + .4, my + 63.6)], W * (.95 if j % 2 else .72)); quad([V(c1 * 1.6, s1 * 1.6, -1.9), V(c0 * 1.6, s0 * 1.6, -1.9), V(0, 0, -2.0), V(0, 0, -2.0)], [(34, 130), (46, 130), (40, 142), (40, 142)], W)
done("tube", .3, .75)
def pane(pts, z=.10):
    k = len(pts); c = sum(V(*p, 0) for p in pts) / k; F = [V(*p, z * .4) for p in pts]; I = [c + (V(*p, 0) - c) * .72 + V(0, 0, z) for p in pts]; G_ = dict(kind=GEM | DYE)
    fit_ = lambda f, t: ([f[i] for i in t]); gx, gy, gw, gh = AT["glass"]; U = lambda p: (gx + 16 + 13 * p[0] / 1.0, gy + 16 - 13 * p[1] / 1.0)
    for s in (1, -1):
        S_ = V(1, 1, s); f = [p * S_ for p in I]; f = f if s > 0 else f[::-1]
        if k == 3: f = [f[0], f[1], f[2], f[2]]
        if k in (3, 4): quad(f, [U(p) for p in f], W, GEM | DYE)
        else: [quad([f[0], f[i], f[i + 1], f[min(i + 2, k - 1)]], [U(p) for p in (f[0], f[i], f[i + 1], f[min(i + 2, k - 1)])], W, GEM | DYE) for i in range(1, k - 1, 2)]
        for i in range(k): j = (i + 1) % k; e = [F[i] * S_, F[j] * S_, I[j] * S_, I[i] * S_]; e = e if s > 0 else [e[m_] for m_ in (1, 0, 3, 2)]; quad(e, [(gx + 1, gy + 30), (gx + 30, gy + 30), (gx + 26, gy + 27), (gx + 5, gy + 27)], W * (.78 + .1 * (i % 3)), GEM | DYE)
pane([(0, -.95), (.42, -.1), (0, .95), (-.42, -.1)]); done("glass0", .0, 1); pane([(-.62, -.5), (.62, -.5), (0, .72)]); done("glass1", .0, 1); pane([(.55 * c, .55 * s) for c, s in (cs(T * j / 6) for j in range(6))]); done("glass2", .0, 1)

# ================================================================== The rocket (its nose +y), its stick, and the fuse end at y -1.1
wrap([(.46, -1.0, 1), (.46, .80, 0)], "stripe", 8, 2); lathe([(.50, -1.06), (.50, -.90)], "gold", 8, kind=METAL); lathe([(.50, .72), (.50, .88)], "gold", 8, kind=METAL); lathe([(.60, .84), (.60, .90), (.02, 1.85)], "blue", 8); lump((0, 1.9, 0), (.12, .12, .12), "gold", 6, kind=METAL); lathe([(.30, -1.18), (.36, -1.04)], "hole", 8); done("rocket", .3, .75)
slab(-.07, .07, -4.3, .55, .44, .58, "planks", .02); hull([V(s * x, y, z) for s in (1, -1) for x, y, z in ((.10, -.55, .42), (.10, -.35, .42), (.10, -.55, .62), (.10, -.35, .62))], "gold", kind=METAL); done("stick", .1, .85)

# ================================================================== The cushion with its tassels, the prize rosette (front +z): pleats part 0 rose and 1 blue, star part 2, tails part 3
loft([[V(x * w, y, z * w) for x, z in ((.5, .42), (0, .47), (-.5, .42), (-.54, 0), (-.5, -.42), (0, -.47), (.5, -.42), (.54, 0))] for w, y in ((.72, -.13), (1.0, -.04), (1.0, .05), (.72, .14))], "velvet", W * 1.15); loft(path([((x, .0, z), .03, .03) for x, z in ((.54, .45), (0, .50), (-.54, .45), (-.57, 0), (-.54, -.45), (0, -.50), (.54, -.45), (.57, 0), (.54, .45))], 4), "gold", kind=METAL)
for x in (-.55, .55):
    for z in (-.46, .46): lump((x, -.02, z), (.06, .06, .06), "gold", 5, kind=METAL); tx, ty, tw, th_ = AT["tassel"]; [quad([V(x - .07 * c, -.36, z - .07 * s), V(x + .07 * c, -.36, z + .07 * s), V(x + .05 * c, -.05, z + .05 * s), V(x - .05 * c, -.05, z - .05 * s)], [(tx + .3, ty + 31.7), (tx + 15.7, ty + 31.7), (tx + 15.7, ty + .3), (tx + .3, ty + .3)], W, LEAF) for c, s in ((1, 0), (0, 1))]
done("cushion", .3, .75)
def pleats(r0, r1, z, n, cell, fold):
    x, y, a, b = AT[cell]
    for j in range(2 * n):
        c0, s0 = cs(T * j / (2 * n)); c1, s1 = cs(T * (j + 1) / (2 * n)); h0, h1 = (fold, 0) if j % 2 == 0 else (0, fold); f = [V(c0 * r0, s0 * r0, z), V(c0 * r1, s0 * r1, z + h0 - .06), V(c1 * r1, s1 * r1, z + h1 - .06), V(c1 * r0, s1 * r0, z)]; u = x + 8 * (j // 2 % 4) + 4 * (j % 2); quad(f, [(u + .2, y + 31.5), (u + .2, y + .4), (u + 3.8, y + .4), (u + 3.8, y + 31.5)], W * (1.08 if j % 2 else .82), MATTE); quad(f[::-1], [(u + .2, y + 31.5), (u + .2, y + .4), (u + 3.8, y + .4), (u + 3.8, y + 31.5)][::-1], W * .7, MATTE | 8)
part = 0; pleats(.45, 1.12, .0, 14, "pleat", .16); part = 1; pleats(.25, .74, .10, 12, "bpleat", .13)
part = 2; lathe([(.40, .10), (.44, .16), (.44, .22), (.38, .27)], "white", 10, axis="z"); P5 = [V(math.sin(T * j / 10) * (.36 if j % 2 == 0 else .155), math.cos(T * j / 10) * (.36 if j % 2 == 0 else .155), .28) for j in range(10)]; top_ = V(0, 0, .42); gx, gy, gw, gh = AT["gold"]
for j in range(10): A_, B_ = P5[j], P5[(j + 1) % 10]; quad([B_, A_, top_, top_], [(gx + 2, gy + 14), (gx + 20, gy + 14), (gx + 11, gy + 1), (gx + 11, gy + 1)], W * (1.12 if j % 2 else .85), METAL)
part = 3
for s, cell, l in ((1, "ribr", 2.1), (-1, "ribb", 1.8)):
    x, y, a, b = AT[cell]; k_ = 4
    for i in range(k_):
        f0, f1 = i / k_, (i + 1) / k_; g = lambda f: V(s * (.22 + .42 * f), -.45 - l * f, -.04 + .10 * math.sin(f * 5)); w_ = .24; A_, B_ = g(f0), g(f1); quad([A_ - V(w_, 0, 0), B_ - V(w_, 0, 0), B_ + V(w_, 0, 0), A_ + V(w_, 0, 0)], [(x + a * f0 + .2, y + .3), (x + a * f1 - .2, y + .3), (x + a * f1 - .2, y + b - .3), (x + a * f0 + .2, y + b - .3)], W, LEAF)
done("rosette", .25, .8)
exec(END)
