"""Models the solid things of the Gale Lancer's four newer attacks in Blender: the swallow and its wing, the laurel blade, the sapling, farm gate, bucket and straw hat, mast, vane and silk carp, clod and grass. Unwraps them onto magic_kit_gale.png,
bakes the soft shade of joints into the corners' colours, saves gale_kit.blend beside this file and writes GaleModels.java (drawn by GaleMoves.show).
  <python with bpy> gale_kit.py <GaleModels.java to write> <magic_kit_gale.png>
Blocks, y up, fronts look along +z, +x is their left. The modelling helpers and the export are those of granite_warden/kit/make_kit.py (read, not changed). A face whose kind has 32 in it takes the dye of the moment."""
import os, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
src = open(os.path.join(HERE, "../../granite_warden/kit/make_kit.py"), encoding="utf8").read(); a, b = src.index("import base64"), src.index("# ================================================================== the lion"); exec(src[a:b].replace("from paint_kit import AT", "from gale_paint import AT"))
END = src[src.index("# ------------------------------------------------------------------ into Blender"):].replace("GraniteModels", "GaleModels").replace("Granite Warden", "Gale Lancer").replace("granite_warden/kit/make_kit", "gale_lancer/kit/gale_kit").replace("kit.blend", "gale_kit.blend")
DYE = 32; cs = lambda a: (math.cos(a), math.sin(a))
def lathe(rows, cell, n=8, axis="y", caps=(True, True), at=(0, 0, 0), **q):
    f = {"y": lambda c, s, r, h: V(s * r, h, c * r), "z": lambda c, s, r, h: V(c * r, s * r, h), "x": lambda c, s, r, h: V(h, s * r, c * r)}[axis]; loft([[V(at) + f(*cs(T * (j + .5) / n), r, h) for j in range(n)] for r, h in rows], cell, caps=caps, **q)
def cloth(R0, cell, turns=1., kind=MATTE, col=W, flip=False, span=(0., 1.)):
    """rings joined by faces that show a picture of the sheet, `turns` times round and once along"""
    X, Y, a, b = AT[cell]; m = len(R0) - 1; n = len(R0[0])
    for i in range(m):
        v0, v1 = (span[0] + (span[1] - span[0]) * k / m for k in (i, i + 1))
        for j in range(n):
            u0 = (turns * j / n) % 1; u1 = min(1., u0 + turns / n); A, B = R0[i], R0[i + 1]; k = (j + 1) % n; p = [A[j], A[k], B[k], B[j]]; uv = [(X + .3 + (a - .6) * u, Y + .3 + (b - .6) * v) for u, v in ((u0, v0), (u1, v0), (u1, v1), (u0, v1))]
            if flip: p, uv = [p[i_] for i_ in (1, 0, 3, 2)], [uv[i_] for i_ in (1, 0, 3, 2)]
            quad(p, uv, V(col), kind)
def picture(pts, cell, col=W, kind=LEAF, sub=(0, 0, 1, 1)):
    """pts from the lower left, round; sub = part of the cell"""
    x, y, a, b = AT[cell]; x0, y0, x1, y1 = x + a * sub[0] + .3, y + b * sub[1] + .3, x + a * sub[2] - .3, y + b * sub[3] - .3; quad(pts, [(x0, y1), (x1, y1), (x1, y0), (x0, y0)], V(col), kind)
def plume(p0, p1, w0, w1, u, col=W, up=(0, 1, 0), cell="plume", n=1):
    """a flight feather (or n side by side) from its root to its tip"""
    x, y, a, b = AT[cell]; p0, p1 = V(p0), V(p1); s = unit(np.cross(p1 - p0, V(up))); quad([p0 - s * w0, p0 + s * w0, p1 + s * w1, p1 - s * w1], [(x + u + .3, y + .5), (x + u + 8 * n - .3, y + .5), (x + u + 8 * n - .3, y + b - .4), (x + u + .3, y + b - .4)], V(col), LEAF)
oval = lambda z, y, w, h, n=8: [V(math.cos(T * (j + .5) / n) * w, y + math.sin(T * (j + .5) / n) * h, z) for j in range(n)]

# ================================================================== the swallow: beak +z, 4.4 long with its streamers. part 0 body, 1 head, 2 tail
bird = dict(top=("back", .02, 1.), k=15)
loft([oval(-1.15, .10, .10, .08), oval(-.85, .06, .25, .20), oval(-.35, .0, .40, .36), oval(.20, -.02, .44, .42), oval(.62, .03, .36, .36), oval(.88, .09, .27, .28)], "belly", **bird)
part = 1
loft([oval(.72, .10, .27, .26), oval(.95, .16, .31, .30), oval(1.20, .17, .28, .26), oval(1.40, .13, .16, .15)], "belly", **bird)
hull([V(s * x, y, z) for s in (1, -1) for x, y, z in ((.17, -.12, 1.0), (.20, .02, 1.12), (.10, .02, 1.42), (.08, -.14, 1.22), (.19, -.16, .86))], "throat")
hull([V(s * x, y, z) for s in (1, -1) for x, y, z in ((.13, .11, 1.36), (.05, .20, 1.36), (.13, .05, 1.36), (.012, .08, 1.74))], "beak")
for s in (1, -1): q = [V(s * .318, .10, 1.02), V(s * .285, .10, 1.24), V(s * .262, .30, 1.22), V(s * .300, .30, 1.03)]; q = q if s < 0 else [q[i] for i in (1, 0, 3, 2)]; picture([p + V(s * .02, 0, 0) for p in q], "eye", kind=MATTE)
part = 2
for s in (1, -1):
    X, Y, a, b = AT["tailf"]; way = [V(s * .06, .12, -1.0), V(s * .30, .14, -1.7), V(s * .62, .12, -2.45), V(s * .74, .04, -3.15)]; ws = (.17, .15, .10, .03)
    for i in range(3): d = V(1, 0, 0) * s; quad([way[i] - V(ws[i], 0, 0), way[i] + V(ws[i], 0, 0), way[i + 1] + V(ws[i + 1], 0, 0), way[i + 1] - V(ws[i + 1], 0, 0)], [(X + .3, Y + b * i / 3 + .3), (X + a - .3, Y + b * i / 3 + .3), (X + a - .3, Y + b * (i + 1) / 3 - .3), (X + .3, Y + b * (i + 1) / 3 - .3)], W, LEAF)
for i, x in enumerate((-.22, 0, .22)): plume((x * .5, .12 - .01 * i, -.95), (x * 1.6, .12, -1.75 - .1 * abs(i - 1)), .10, .15, 16 + 8 * i)
done("swallow", .3, .65)
# one wing along +x, scythe-shaped: arm with small feathers, ten long pinions
loft(path([((0, 0, .10), .10, .30), ((.62, .05, .34), .085, .20), ((1.25, .03, .22), .065, .13), ((2.0, -.02, -.22), .02, .04)], 5), "back", k=15)
for i in range(9):
    f = i / 8; r = V(.10 + 1.86 * f, .015 - .012 * i, .20 + .22 * math.sin(math.pi * min(1, f * 1.15)) - .42 * f ** 2); t = V(.02 + 2.95 * f ** 1.12, -.02, -.78 - .55 * f - 1.15 * f ** 2.2); plume(r, t, .15, .17 - .05 * f, 8 * (i % 8), W * (1.0 if i % 2 else .86))
for i in range(5): f = i / 4; r = V(.08 + 1.15 * f, .075, .28 + .10 * math.sin(math.pi * f)); plume(r, r + V(.02 + .22 * f, .0, -.52), .17, .17, 8 * (i % 8), V(1.15, 1.2, 1.1))
done("wing", .3, .7)

# ================================================================== the laurel blade: tip +z, 2.5 long with its stalk, a thick sword of a leaf with a sharp rim
rows = [(.0, .10), (.22, .28), (.55, .42), (.95, .47), (1.35, .43), (1.72, .32), (2.02, .17), (2.25, .012)]; X, Y, a, b = AT["blade"]; bow = lambda z: .16 * math.sin(z / 2.25 * math.pi) - .05
for (z0, w0), (z1, w1) in zip(rows, rows[1:]):
    for s in (1, -1):
        for f in (1, -1):
            hub = lambda z, w: V(0, bow(z) + f * (.02 + .16 * w), z); rim = lambda z, w: V(s * w, bow(z) + .20 * w * (1 if w > .1 else 0) * .35, z); v = lambda z: Y + b - .4 - (b - .8) * z / 2.25; cu = X + a / 2; e = X + a - .3 if s > 0 else X + .3
            p = [hub(z0, w0), rim(z0, w0), rim(z1, w1), hub(z1, w1)]; uv = [(cu, v(z0)), (e, v(z0)), (e, v(z1)), (cu, v(z1))]; p, uv = (p, uv) if s * f < 0 else ([p[i] for i in (1, 0, 3, 2)], [uv[i] for i in (1, 0, 3, 2)]); quad(p, uv, W * (1.05 if f > 0 else .82), MATTE)
loft(path([((0, 0, -.38), .035, .035), ((0, -.02, -.1), .05, .05), ((0, -.02, .25), .055, .055)], 5), "bark"); done("laurel", .2, .8)

# ================================================================== the sapling, straight: 4.4 high; it is bent when it is drawn
loft([[V(math.cos(T * j / 6) * r, y, math.sin(T * j / 6) * r) for j in range(6)] for y, r in ((0, .20), (.12, .14), (.6, .115), (1.1, .105), (1.6, .098), (2.1, .09), (2.6, .08), (3.1, .07), (3.6, .055), (4.05, .04), (4.4, .015))], "bark")
for j in range(5): c, s = cs(T * j / 5 + .3); loft(path([((c * .08, .22, s * .08), .05, .05), ((c * .28, .05, s * .28), .05, .05), ((c * .50, -.06, s * .50), .02, .02)], 4), "bark")
def twig(c, d, l, w): c, d = V(c), unit(V(d)); s = unit(np.cross(d, V(.2, 1, .1))); picture([c - s * w * .5, c + s * w * .5, c + d * l + s * w * .5, c + d * l - s * w * .5], "twig")
for i, y in enumerate((1.5, 1.85, 2.2, 2.5, 2.8, 3.1, 3.4, 3.65, 3.9, 4.1)):
    a_ = i * 2.4; c, s = cs(a_); l = .62 - .03 * i; loft(path([((0, y, 0), .025, .025), ((c * l * .5, y + l * .35, s * l * .5), .018, .018)], 3), "bark"); [twig((c * l * .45 * k, y + l * .32 * k, s * l * .45 * k), d, .52, .30) for k, d in ((1, (c, .55, s)), (.9, (c - s * .9, .2, s + c * .9)), (.9, (c + s * .9, .2, s - c * .9)))]
twig((0, 4.3, 0), (.1, 1, 0), .5, .28); done("sapling", .3, .7)

# ================================================================== what the whirlwind took from a farm: gate (2.6 wide), bucket, straw hat
for x in (-1.25, 1.25): stone(x - .11, x + .11, -.86, .92, -.11, .11, "wood", .03)
for y in (-.62, -.24, .14, .52): stone(-1.2, 1.2, y - .085, y + .085, -.05, .05, "wood", .02)
loft(path([((-1.12, -.66, .09), .05, .10), ((1.12, .56, .09), .05, .10)], 4), "wood", W * .85)
for y in (-.42, .42): stone(-1.40, -.70, y - .05, y + .05, .10, .15, "iron", .02, kind=METAL)
lathe([(.05, 0), (.05, .22)], "iron", 5, at=(1.25, .92, 0), kind=METAL); done("gate", .3, .65)
n = 10; R1 = lambda r, y: [V(math.sin(T * j / n) * r, y, math.cos(T * j / n) * r) for j in range(n)]
cloth([R1(.36, .36), R1(.27, -.36)], "stave", 2.0, flip=True); cloth([R1(.31, .36), R1(.24, -.28)], "wood", 1, col=W * .55); cloth([R1(.36, .36), R1(.31, .36)], "iron", 1, METAL)
for y in (-.36, -.28): f = R1(.27 if y < -.3 else .24, y); [picture([f[i] for i in g][:: 1 if y > -.3 else -1], "wood", W * (.8 if y < -.3 else .4), MATTE) for g in ((0, 1, 2, 3), (0, 3, 4, 9), (9, 4, 5, 8), (8, 5, 6, 7))]
loft(path([(( .35 * math.cos(a_), .34 + .42 * math.sin(a_), 0), .025, .025) for a_ in np.linspace(0, math.pi, 7)], 4), "iron", kind=METAL); done("bucket", .25, .7)
n = 12; R1 = lambda r, y, w=0.: [V(math.sin(T * j / n) * r, y + w * math.sin(T * j / n * 2 + 1), math.cos(T * j / n) * r) for j in range(n)]
cloth([R1(.98, -.02, .07), R1(.62, .05, .04), R1(.36, .07)], "strawt", 2, flip=False); cloth([R1(.98, -.05, .07), R1(.62, .0, .04), R1(.30, .04)], "strawt", 2, col=W * .7, flip=True); cloth([R1(1.0, -.035, .07), R1(.98, -.02, .07)], "straw", 2); cloth([R1(.98, -.05, .07), R1(1.0, -.035, .07)], "straw", 2)
cloth([R1(.375, .06), R1(.37, .20)], "red", 1); cloth([R1(.365, .20), R1(.34, .42), R1(.20, .52)], "strawt", 1); f = R1(.20, .52); [picture([f[i] for i in g], "strawt", kind=MATTE) for g in ((0, 1, 2, 3), (0, 3, 4, 11), (11, 4, 5, 10), (10, 5, 6, 9), (9, 6, 7, 8))]
for s in (1, -1): loft(path([((.10 * s, .14, -.37), .02, .05), ((.16 * s, .02, -.62), .02, .07), ((.24 * s, -.02, -1.10), .015, .08)], 4), "red")
done("hat", .25, .7)

# ================================================================== the mast (7.6 high) with its crossbar, the vane on top, the silk carp (mouth at 0, it swims towards +z's back: 4 long along -z, dyed)
n = 6; X, Y, a, b = AT["mast"]
for i in range(5): y0, y1, r0, r1 = 1.5 * i, 1.5 * (i + 1), .15 - .012 * i, .15 - .012 * (i + 1); A, B = ([V(math.sin(T * j / n) * r, y, math.cos(T * j / n) * r) for j in range(n)] for y, r in ((y0, r0), (y1, r1))); cloth([A, B], "mast", 1)
lathe([(.34, 0), (.34, .14), (.20, .30), (.20, .5)], "wood", 6); lathe([(.10, 7.45), (.20, 7.55), (.20, 7.68), (.07, 7.8)], "gold", 6, kind=METAL); lathe([(.20, 6.0), (.20, 6.35)], "gold", 6, kind=METAL)
lathe([(.075, -2.45), (.075, 2.45)], "wood", 5, axis="x", at=(0, 6.18, 0)); [lathe([(.05, s * 2.45), (.13, s * 2.5), (.13, s * 2.62), (.03, s * 2.72)], "gold", 5, axis="x", at=(0, 6.18, 0), kind=METAL) for s in (1, -1)]
for s in (1, -1): loft(path([((s * .10, 5.35, 0), .045, .045), ((s * .95, 6.14, 0), .045, .045)], 4), "wood")
done("mast", .3, .7)
lathe([(.13, -.10), (.13, .10)], "gold", 6, axis="z", kind=METAL)
for j in range(8): c, s = cs(T * j / 8); d, g = V(c, s, 0), V(-s, c, 0); hull([d * .1 + g * .02, d * .1 - g * .02, d * .75 + g * .03 + V(0, 0, .02), d * .75 - g * .03 - V(0, 0, .02), d * .8 + g * .15, d * .8 - g * .02, d * .5 + g * .06, d * .62 + g * .16 + V(0, 0, .05)], "gold" if j % 2 else "edge", kind=METAL if j % 2 else MATTE)
done("vane", .15, .8)
n = 8; prof = [(0, .40, .46), (-.25, .47, .55), (-.6, .52, .62), (-1.0, .52, .61), (-1.45, .47, .54), (-1.9, .39, .45), (-2.35, .30, .35), (-2.75, .21, .26), (-3.1, .14, .20)]; ov = lambda z, w, h, k=1.: [V(math.sin(T * (j + .5) / n) * w * k, math.cos(T * (j + .5) / n) * h * k, z) for j in range(n)]
rg = [ov(*p) for p in prof]; cloth(rg[:3], "face", 1, MATTE | DYE); cloth(rg[2:6], "scale", 1, MATTE | DYE); cloth(rg[5:], "scale", 1, MATTE | DYE)
cloth([ov(0, .40, .46, .97), ov(-.55, .40, .46, .7)], "hole", 1, flip=True); lathe([(.36, -.55), (.02, -.6)], "hole", 8, axis="z", caps=(False, False))
ro = [ov(.05, .44, .51), ov(-.02, .47, .54), ov(-.10, .455, .53)]; cloth(ro, "gold", 1, METAL); cloth([ov(.05, .44, .51), ov(-.06, .385, .445)], "gold", 1, METAL, flip=True)
for s in (1, -1):
    e_ = [V(s * .53, -.04, -.72), V(s * .515, -.04, -.26), V(s * .50, .36, -.26), V(s * .515, .36, -.72)]; e_ = [p + V(s * (.035 - .16 * (p[1] > .1)) , 0, 0) for p in e_]; picture(e_ if s > 0 else [e_[i] for i in (1, 0, 3, 2)], "ceye", kind=LEAF)
    root = [V(s * .45, -.22, -.85), V(s * .45, -.30, -1.35)]; tip = [V(s * 1.05, -.62, -1.25), V(s * .85, -.62, -1.85)]; picture([tip[0], tip[1], root[1], root[0]], "fin", kind=LEAF | DYE)
picture([V(0, 1.02, -1.75), V(0, .95, -.95), V(0, .58, -.65), V(0, .50, -1.6)], "fin", kind=LEAF | DYE); picture([V(0, -.85, -2.4), V(0, -.80, -1.95), V(0, -.42, -1.75), V(0, -.33, -2.3)], "fin", kind=LEAF | DYE)
for s in (1, -1): picture([V(0, s * .95, -4.25), V(0, s * .28 + .0, -3.75), V(0, 0, -3.0), V(0, s * .20, -3.0)], "fin", W * (1.0 if s > 0 else .9), LEAF | DYE)
done("carp", .25, .75)

# ================================================================== torn ground: a clod with its grass, a tuft
lump((0, 0, 0), (.26, .20, .26), "turf", 9, top=("sod", .45, 1.)); [picture([V(-.22 * c, .14, -.22 * s), V(.22 * c, .14, .22 * s), V(.24 * c, .46, .24 * s), V(-.24 * c, .46, -.24 * s)], "grass") for c, s in (cs(.4), cs(2.0))]; done("clod", .2, .75)
[picture([V(-.4 * c, 0, -.4 * s), V(.4 * c, 0, .4 * s), V(.44 * c, .55, .44 * s), V(-.44 * c, .55, -.44 * s)], "grass") for c, s in (cs(.2), cs(1.3), cs(2.4))]; done("tuft", .1, .9)
exec(END)
