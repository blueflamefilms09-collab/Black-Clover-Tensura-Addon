"""Models the solid things of the Cinder Sage's four newer attacks in Blender: coal and tongs, the smithy crane with its chains and grate, the clay urn, the old face of ash, bellows on their stand, campfire, tripod and kettle. Unwraps them onto magic_kit_cinder.png,
bakes the soft shade of joints into the corners' colours, saves cinder_kit.blend beside this file and writes CinderModels.java (drawn by CinderMoves.show).
  <python with bpy> cinder_kit.py <CinderModels.java to write> <magic_kit_cinder.png>
Blocks, y up, fronts look along +z, +x is their left. The modelling helpers and the export are those of granite_warden/kit/make_kit.py (read, not changed)."""
import os, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
src = open(os.path.join(HERE, "../../granite_warden/kit/make_kit.py"), encoding="utf8").read(); a, b = src.index("import base64"), src.index("# ================================================================== the lion"); exec(src[a:b].replace("from paint_kit import AT", "from cinder_paint import AT"))
END = src[src.index("# ------------------------------------------------------------------ into Blender"):].replace("GraniteModels", "CinderModels").replace("Granite Warden", "Cinder Sage").replace("granite_warden/kit/make_kit", "cinder_sage/kit/cinder_kit").replace("kit.blend", "cinder_kit.blend")
cs = lambda a: (math.cos(a), math.sin(a))
def lathe(rows, cell, n=8, axis="y", caps=(True, True), at=(0, 0, 0), **q):
    f = {"y": lambda c, s, r, h: V(s * r, h, c * r), "z": lambda c, s, r, h: V(c * r, s * r, h), "x": lambda c, s, r, h: V(h, s * r, c * r)}[axis]; loft([[V(at) + f(*cs(T * (j + .5) / n), r, h) for j in range(n)] for r, h in rows], cell, caps=caps, **q)
def cloth(R0, cell, turns=1., kind=MATTE, col=W, flip=False, vs=None):
    """rings joined by faces that show a picture of the sheet, `turns` times round and once along (or at the heights vs)"""
    X, Y, a, b = AT[cell]; m = len(R0) - 1; n = len(R0[0]); vs = vs or [k / m for k in range(m + 1)]
    for i in range(m):
        for j in range(n):
            u0 = (turns * j / n) % 1; u1 = min(1., u0 + turns / n); A, B = R0[i], R0[i + 1]; k = (j + 1) % n; p = [A[j], A[k], B[k], B[j]]; uv = [(X + .3 + (a - .6) * u, Y + .3 + (b - .6) * v) for u, v in ((u0, vs[i]), (u1, vs[i]), (u1, vs[i + 1]), (u0, vs[i + 1]))]
            if flip: p, uv = [p[i_] for i_ in (1, 0, 3, 2)], [uv[i_] for i_ in (1, 0, 3, 2)]
            quad(p, uv, V(col), kind)
def picture(pts, cell, col=W, kind=LEAF, sub=(0, 0, 1, 1)):
    x, y, a, b = AT[cell]; x0, y0, x1, y1 = x + a * sub[0] + .3, y + b * sub[1] + .3, x + a * sub[2] - .3, y + b * sub[3] - .3; quad(pts, [(x0, y1), (x1, y1), (x1, y0), (x0, y0)], V(col), kind)
ringy = lambda r, y, n, x=0., z=0., w=1.: [V(x + math.sin(T * j / n) * r * w, y, z + math.cos(T * j / n) * r) for j in range(n)]
box = lambda x0, x1, y0, y1, z0, z1, cell, bev=0, col=W, kind=MATTE, **k: hull([(x, y, z) for x in (x0, x1) for y in (y0, y1) for z in (z0, z1)], cell, col, kind=kind, **k)      # six plain faces, where a bevel would never be seen
bar = lambda p, q, r, cell, n=4, **k: loft(path([(p, r, r), (q, r, r)], n), cell, **k)

# ================================================================== the coal (its own size about .5), a small one, the tongs (jaws at 0, handles along -z; part 0 and 1 = the two arms)
lump((0, 0, 0), (.50, .44, .50), "coal", 16, k=36); done("coal", .1, .9)
lump((0, 0, 0), (.17, .14, .17), "ember", 8, k=40); done("bit", .1, .95)
for s in (1, -1):
    part = 0 if s > 0 else 1
    loft(path([((s * .015, 0, .10), .022, .05), ((s * .10, 0, .02), .025, .035), ((s * .11, 0, -.12), .025, .03), ((0, 0, -.30), .028, .03), ((-s * .055, 0, -.62), .022, .024), ((-s * .085, 0, -.86), .022, .024)], 4), "iron", kind=METAL); lathe([(.045, -.98), (.05, -.90), (.03, -.82)], "brass", 5, axis="z", at=(-s * .085, 0, 0), kind=METAL)
part = 0; lathe([(.05, -.05), (.05, .05)], "brass", 6, axis="y", at=(0, 0, -.30), kind=METAL); done("tongs", .1, .8)

# ================================================================== the smithy crane: a charred post at 0, its arm towards -z (3.4 long) at y 6; part 1 = the arm with its brace and hook wheel
stone(-.75, .75, 0, .28, -.75, .75, "stone", .08); stone(-.52, .52, .24, .52, -.52, .52, "stone", .08)
for y0, y1 in ((.4, 2.6), (2.6, 4.8), (4.8, 6.7)): stone(-.24, .24, y0, y1, -.24, .24, "timber", .04)
for y in (.75, 2.55, 4.75, 6.35): box(-.29, .29, y, y + .20, -.29, .29, "iron", kind=METAL)
hull([(x, y, z) for x in (-.33, .33) for z in (-.33, .33) for y in (6.68, 6.80)] + [(0, 7.15, 0)], "iron", kind=METAL)
part = 1
stone(-.19, .19, 5.72, 6.14, -3.7, .55, "timber", .04); loft(path([((0, 3.7, -.2), .13, .13), ((0, 4.9, -.95), .14, .14), ((0, 5.75, -2.1), .13, .13)], 4), "timber")
for z in (-3.45, -2.0, .35): box(-.24, .24, 5.67, 6.19, z - .09, z + .09, "iron", kind=METAL)
for s in (1, -1): lathe([(.20, s * .24), (.20, s * .31)], "stud", 6, axis="x", at=(0, 5.93, -2.75), kind=METAL)
done("crane", .5, .65)
# the grate: an iron fire basket 2.6 long (x), its middle at 0, hung at (+-1.45, .55); heaped coals = part 1
for x in (-1.32, 1.32): box(x - .07, x + .07, -.42, .50, -.95, .95, "iron", kind=METAL); bar((x * 1.02, .42, 0), (x * 1.13, .55, 0), .06, "rust")
for z in (-.92, .92): box(-1.35, 1.35, .38, .52, z - .07, z + .07, "iron", kind=METAL); box(-1.32, 1.32, -.08, .03, z * .93 - .05, z * .93 + .05, "iron", kind=METAL)
for i in range(7): x = -1.08 + .36 * i; loft(path([((x, .45, -.92), .045, .045), ((x, -.30, -.80), .045, .045), ((x, -.42, -.55), .045, .045), ((x, -.42, .55), .045, .045), ((x, -.30, .80), .045, .045), ((x, .45, .92), .045, .045)], 3), "iron", kind=METAL)
for x in (-1.32, 1.32):
    for z in (-.95, .95): hull([(x, .72, z), (x + .09, .50, z + .09), (x - .09, .50, z + .09), (x + .09, .50, z - .09), (x - .09, .50, z - .09)], "iron", kind=METAL)
part = 1; bm_ = np.random.RandomState(3); hull([(x, -.36, z) for x in (-1.15, 1.15) for z in (-.68, .68)] + [(x, .36, z) for x in (-1.2, 1.2) for z in (-.82, .82)] + [(-.6, .62, .3), (.1, .72, -.1), (.65, .60, .25), (-.2, .64, -.45), (.75, .56, -.4), (-.85, .50, -.3)], "coal", k=26)
for i in range(7): lump((-1.0 + .34 * i, .50 + .12 * math.sin(i * 2.2), .55 * math.sin(i * 1.9)), (.27, .22, .27), "coal" if i % 2 else "lit", 7, k=36)
done("grate", .4, .7)
for i in range(3):
    for s in (0, 1): x_, z_ = (.10, 0) if s else (0, .10); picture([V(-x_, i * .5, -z_), V(x_, i * .5, z_), V(x_, (i + 1) * .5, z_), V(-x_, (i + 1) * .5, -z_)], "chain", kind=LEAF)
done("chain", .1, 1)

# ================================================================== the clay urn (1.5 high, its mouth +y at y .75), open
n = 10; pr = [(.24, -.75), (.30, -.66), (.52, -.30), (.62, .05), (.55, .34), (.34, .52), (.27, .62), (.40, .76)]
cloth([ringy(r, y, n) for r, y in pr], "clay", 2, vs=[1 - (y + .75) / 1.51 for r, y in pr], flip=False); cloth([ringy(.40, .76, n), ringy(.33, .74, n), ringy(.22, .58, n), ringy(.30, .30, n)], "hole", 1); hull(ringy(.24, -.75, n) + ringy(.20, -.72, n), "clay"); hull(ringy(.30, .30, 6) + ringy(.30, .28, 6), "hole")
for s in (1, -1): loft(path([((s * .30, .56, 0), .05, .05), ((s * .62, .60, 0), .055, .06), ((s * .74, .36, 0), .055, .06), ((s * .60, .08, 0), .05, .05)], 5), "clay", W * .9)
done("urn", .3, .7)

# ================================================================== the old man of ash, only his face (2.6 wide, 3 high, its middle at 0, it looks along +z): part 0 head, 1 beard, 2 lower jaw and lip, 3 upper lids
sk = dict(k=18)
def shell(rows, cell, **q): loft([[V(*p) for p in r] for r in rows], cell, **q)
hd = lambda y, w, d, z=0.: [V(math.cos(T * (j + .5) / 10) * w, y, z + math.sin(T * (j + .5) / 10) * d) for j in range(10)]
loft([hd(-1.05, .78, .55, -.05), hd(-.55, 1.02, .75), hd(.0, 1.14, .84, -.04), hd(.55, 1.16, .84, -.10), hd(1.05, 1.02, .72, -.18), hd(1.45, .66, .46, -.26)], "ashskin", **sk)
for s in (1, -1):
    hull([V(s * x, y, z) for x, y, z in ((.10, .52, .92), (.16, .78, .80), (.55, .74, .92), (.98, .42, .66), (1.06, .22, .50), (.60, .48, .98), (.92, .56, .56))], "beard", W * 1.1, k=20)      # brow: high at the nose, it falls outward: sad
    hull([V(s * x, y, z) for x, y, z in ((.34, -.12, .78), (.92, -.16, .56), (.96, -.48, .50), (.40, -.52, .82), (.64, -.26, .84), (.62, .02, .66))], "ashskin", **sk)                          # cheek
    e_ = [V(s * .26, -.04, .84), V(s * .86, -.10, .66), V(s * .84, .42, .62), V(s * .26, .46, .80)]; e_ = [p + V(0, 0, .03) for p in e_]; picture(e_ if s > 0 else [e_[i] for i in (1, 0, 3, 2)], "eye", kind=MATTE)
    hull([V(s * x, y, z) for x, y, z in ((1.08, .30, .05), (1.30, .36, -.08), (1.34, .0, -.10), (1.12, -.32, .10), (1.06, .0, .20))], "ashskin", **sk)                                             # ear
hull([V(s * x, y, z) for s in (1, -1) for x, y, z in ((.10, .60, .84), (.13, .20, 1.02), (.27, -.38, 1.02), (.12, -.44, 1.30), (.16, -.24, 1.22), (.22, -.56, .84))], "ashskin", W * 1.08, **sk)      # a long nose
for i in range(9):                                                                                                                                                                              # hair on the sides and at the back
    a_ = -.5 + (math.pi + 1.0) * i / 8; c, s = -math.cos(a_), -math.sin(a_); y1 = 1.32; loft(path([((c * .66, y1, s * .52 - .22), .20, .12), ((c * 1.10, .72, s * .82 - .14), .24, .14), ((c * 1.22, -.05, s * .92 - .10), .22, .12), ((c * 1.16, -.95, s * .90 - .05), .06, .04)], 4), "beard", W * (.86 if i % 2 else 1.), k=14)
part = 3
for s in (1, -1): e_ = [V(s * .24, .14, .91), V(s * .88, .06, .73), V(s * .86, .46, .68), V(s * .24, .50, .87)]; picture(e_ if s > 0 else [e_[i] for i in (1, 0, 3, 2)], "ashskin", W * .82, MATTE, (0, 0, .5, .35))
part = 2
hull([V(s * x, y, z) for s in (1, -1) for x, y, z in ((.44, -.86, .70), (.40, -1.08, .66), (.16, -.88, .94), (.14, -1.10, .90))], "ashskin", W * .9, **sk); picture([V(-.36, -.92, .80), V(.36, -.92, .80), V(.34, -.68, .84), V(-.34, -.68, .84)], "mouth", kind=MATTE)
part = 1
for s in (1, -1): loft(path([((s * .04, -.60, .98), .10, .10), ((s * .40, -.72, .95), .13, .11), ((s * .74, -1.02, .74), .12, .10), ((s * .86, -1.55, .66), .03, .03)], 5), "beard", W * 1.12, k=16)      # moustache
for i, (x, l, w_) in enumerate(((-.78, 1.5, .24), (-.48, 2.2, .27), (-.17, 2.9, .28), (.17, 3.1, .28), (.48, 2.3, .27), (.78, 1.6, .24))):
    z = .62 - .30 * abs(x); y0 = -.98 + .35 * abs(x); zz = [0, .16, .10, -.05]; X, Y, a, b = AT["beard"]; pts = [((x * (1 - .25 * k_ * (abs(x) > .3)) + .08 * math.sin(k_ * 3 + i), y0 - l * k_, z + .16 * math.sin(k_ * math.pi)), w_ * (1.0, 1.05, .72, .10)[q_], (.20, .22, .15, .03)[q_]) for q_, k_ in enumerate((0, .35, .72, 1.0))]
    loft(path(pts, 5), "beard", W * (1.05 if i % 2 else .9), axis=((x, y0, z), (0, -1, 0), l))
done("face", .4, .6)

# ================================================================== the bellows, 2.5 long, brass nose along +z at (0, 1.0, 1.5): part 0 stand, lower board, nose; 1 upper board with its handle (hinge at y 1.12, z .78); the leather between them is part 2 (it is folded when it is drawn: y 0 .. 1 from board to board)
pl = lambda g=1.: [V(x * g, 0, z * g + (.0)) for x, z in ((.16, .80), (.50, .45), (.70, -.05), (.72, -.50), (.52, -.95), (.18, -1.18), (-.18, -1.18), (-.52, -.95), (-.72, -.50), (-.70, -.05), (-.50, .45), (-.16, .80))]
def board(y0, y1, out):
    A, B = [p + V(0, y0, 0) for p in pl()], [p + V(0, y1, 0) for p in pl()]; X, Y, a, b = AT["board"]; uv = lambda p: (X + a * (.5 - p[2] / 2.1 - .08), Y + b * (.5 + p[0] / 1.5))
    for R0, up in ((B, 1), (A, -1)):
        for f in ((0, 1, 10, 11), (1, 2, 9, 10), (2, 3, 8, 9), (3, 4, 7, 8), (4, 5, 6, 7)): f = f if up > 0 else f[::-1]; p = [R0[i] for i in f]; quad(p, [uv(q_) for q_ in p], W * (1 if up == out else .7), MATTE)
    n = 12
    for j in range(n): k_ = (j + 1) % n; x, y, a, b = AT["brass"]; p = [A[k_], A[j], B[j], B[k_]]; nn = np.cross(p[2] - p[0], p[3] - p[1]); p = p if nn @ (A[j] + A[k_]) > 0 else [p[i] for i in (1, 0, 3, 2)]; quad(p, [(x + 1, y + 14), (x + 30, y + 14), (x + 30, y + 1), (x + 1, y + 1)], W, METAL)
board(.86, .96, -1)
for s in (1, -1):
    for z, zz in ((.45, .72), (-.70, -1.0)): loft(path([((s * .40, .88, z), .07, .07), ((s * .62, .42, zz * .95), .07, .07), ((s * .74, 0, zz), .08, .08)], 4), "timber", W * 1.5)
    bar((s * .62, .40, .66), (s * .62, .40, -.92), .045, "timber", col=W * 1.4)
bar((-.62, .42, -.12), (.62, .42, -.12), .045, "timber", col=W * 1.4)
stone(-.24, .24, .80, 1.24, .62, .98, "timber", .04, col=W * 1.4); lathe([(.21, .94), (.23, 1.02), (.15, 1.10), (.11, 1.45), (.085, 1.75), (.12, 1.80), (.12, 1.86)], "brass", 8, axis="z", at=(0, 1.02, 0), kind=METAL); lathe([(.07, 1.865), (.07, 1.875)], "hole", 6, axis="z", at=(0, 1.02, 0)); done("stand", .4, .7)
board(.0, .10, 1); lathe([(.05, .08), (.05, .26)], "timber", 5, at=(0, 0, -.98), col=W * 1.5); lathe([(.06, -.24), (.075, 0), (.06, .24)], "timber", 6, axis="x", at=(0, .30, -.98), col=W * 1.6); lathe([(.10, .10), (.10, .14)], "brass", 6, at=(0, 0, -.30), kind=METAL); done("lid", .3, .75)
X, Y, a, b = AT["leather"]; f5 = 5; n = 12      # five pleats: rings go in and out
rings = [[p * V(g, 0, g) + V(0, i / (2 * f5), 0) for p in pl()] for i in range(2 * f5 + 1) for g in [.97 if i % 2 == 0 else .80]]
for i in range(2 * f5):
    v0, v1 = (.06, .5) if i % 2 == 0 else (.5, .94)
    for j in range(1, n): k_ = (j + 1) % n; u = (j % 4) / 4; p = [rings[i][k_], rings[i][j], rings[i + 1][j], rings[i + 1][k_]]; nn = np.cross(p[2] - p[0], p[3] - p[1]); p = p if nn @ ((p[0] + p[1]) * V(1, 0, 1)) > 0 else [p[m] for m in (1, 0, 3, 2)]; quad(p, [(X + a * u + .3, Y + b * (1 - v0)), (X + a * (u + .25) - .3, Y + b * (1 - v0)), (X + a * (u + .25) - .3, Y + b * (1 - v1)), (X + a * u + .3, Y + b * (1 - v1))], W * (1.0 if i % 2 else .72), MATTE)
done("pleats", .01, 1.)

# ================================================================== the hearth of an ally: ring of stones (part 0), three logs that lean together (part 1), heap of embers (part 2); tripod and kettle
for i in range(7): a_ = T * i / 7; c, s = cs(a_); o_ = [(c * .70 + x * c - z * s, y, s * .70 + x * s + z * c) for x, y, z in ((-.16, -.05, -.28), (.18, -.05, -.28), (-.16, -.05, .28), (.18, -.05, .28), (-.11, .20 + .06 * (i % 3), -.19), (.10, .17, -.19), (-.11, .22, .18), (.10, .16 + .06 * (i % 2), .18))]; hull(o_, "stone", W * (.85 + .12 * (i % 3)))
part = 2; hull([V(c * .55, 0, s * .55) for c, s in (cs(T * i / 9) for i in range(9))] + [V(c * .30, .15, s * .30) for c, s in (cs(T * i / 6) for i in range(6))] + [V(0, .20, 0)], "coal", k=34); done("ring", .3, .75)
for i in range(3):
    a_ = T * i / 3 + .5; c, s = cs(a_); p0, p1 = V(c * .62, .10, s * .62), V(-c * .16, .62, -s * .16); d = unit(p1 - p0); L_ = np.linalg.norm(p1 - p0); x_ = unit(np.cross(d, V(0, 1, 0))); y_ = np.cross(d, x_); X, Y, a, b = AT["log"]
    A, B = ([q_ + (x_ * math.cos(T * j / 6) + y_ * math.sin(T * j / 6)) * r for j in range(6)] for q_, r in ((p0, .135), (p1, .105)))
    for j in range(6): k_ = (j + 1) % 6; p = [A[j], A[k_], B[k_], B[j]]; uv = [(X + .3, Y + 5.3 * j + .3), (X + .3, Y + 5.3 * (j + 1)), (X + a - .3, Y + 5.3 * (j + 1)), (X + a - .3, Y + 5.3 * j + .3)]; nn = np.cross(p[2] - p[0], p[3] - p[1]); out_ = sum(p) / 4 - (p0 + p1) / 2; p, uv = (p, uv) if nn @ (out_ - d * (out_ @ d)) > 0 else ([p[m] for m in (1, 0, 3, 2)], [uv[m] for m in (1, 0, 3, 2)]); quad(p, uv, W, MATTE)
    hull([q_ - d * .0 for q_ in A] + [q_ - d * .02 for q_ in A], "logend")
done("logs", .25, .75)
for i in range(3): a_ = T * i / 3 + 1.55; c, s = cs(a_); loft(path([((c * .80, 0, s * .80), .035, .035), ((c * .06, 1.75, s * .06), .03, .03), ((-c * .06, 1.92, -s * .06), .03, .03)], 3), "iron", kind=METAL)
lathe([(.07, 1.68), (.09, 1.76), (.07, 1.84)], "rust", 6); picture([V(-.07, 1.30, 0), V(.07, 1.30, 0), V(.07, 1.72, 0), V(-.07, 1.72, 0)], "chain"); picture([V(0, 1.30, -.07), V(0, 1.30, .07), V(0, 1.72, .07), V(0, 1.72, -.07)], "chain"); done("tripod", .1, .85)
n = 7; pr = [(.20, -.24), (.32, -.20), (.36, -.04), (.33, .10), (.22, .19)]; cloth([ringy(r, y, n) for r, y in pr], "kettle", 2, vs=[1 - (y + .24) / .46 for r, y in pr]); hull(ringy(.20, -.24, 6) + ringy(.18, -.25, 6), "iron", kind=METAL); lathe([(.24, .18), (.10, .27)], "kettle", 7, kind=METAL); lathe([(.05, .27), (.05, .36)], "brass", 4, kind=METAL)
loft(path([((0, -.06, .32), .07, .08), ((0, .02, .50), .055, .06), ((0, .24, .66), .04, .045)], 4), "kettle", kind=METAL); loft(path([((math.cos(q_) * .30, .14 + math.sin(q_) * .36, 0), .022, .022) for q_ in np.linspace(.05, math.pi - .05, 5)], 3), "iron", kind=METAL); done("kettle", .2, .75)
exec(END)
