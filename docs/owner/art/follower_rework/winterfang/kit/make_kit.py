"""Models the solid things of the Winterfang's ten newer attacks in Blender (bpy), saves kit.blend beside this file and writes WinterModels.java.
  <python with bpy> make_kit.py <WinterModels.java to write> <magic_kit_winter.png>"""
from kitlib import *
import kitlib
def rough(pts, k): return [V(p) + (R.rand(3) - .5) * 2 * k for p in pts]
def beam(a, b, wa, wb, ta, tb, cell, tip=.0, side=(0, 0, 1), **q):
    """a cut bar from a to b: a rhomb across (w to its sides, t towards `side`), drawn to a point at b when tip > 0 (how long the point is)"""
    a, b = V(a), V(b); d = unit(b - a); n = unit(V(side) - d * (V(side) @ d)); s = np.cross(d, n); e = b - d * tip; p = []
    for c, w, t in ((a, wa, ta), (e, wb, tb)): p += [c + s * w, c - s * w, c + n * t, c - n * t]
    if tip: p.append(b)
    hull(p, cell, W, METAL, along=d, melt=.03, skip=-d, **q)
def twig(a, b, w, t, tip): beam(a, b, w * 1.45, w * 1.15, t * .5, t * .42, "glass", tip * 1.25); a, b = V(a), V(b); d = unit(b - a); beam(a, b - d * tip * .35, w * .78, w * .55, t, t * .8, "core", tip * .9)
# ================================================================== Eternal Frost
# one arm of the great snow crystal, growing up from the hub (0) to its point (5): a rib with a dark glassy keel and a bright ridge on both sides, twigs at sixty degrees, broad plates near the end
S60, C60 = math.sin(math.pi / 3), .5
twig((0, .55, 0), (0, 5.0, 0), .20, .27, .7)
for y, l, w in ((2.75, 1.50, .17), (3.65, 1.05, .15)):
    for s in (1, -1): twig((s * .1, y, 0), (s * (.1 + l * S60), y + l * C60, 0), w, .21, .34)
# the wheel: between this arm and the next a pane of clear ice with a thick dark rim, a bright plate on both of its faces
rim = lambda r, k: V(r * S60 * k, r * (1 - C60 * k), 0)
beam(rim(2.55, -.02), rim(2.55, 1.02), .19, .19, .24, .24, "glass"); beam(rim(2.55, .16), rim(2.55, .84), .09, .09, .27, .27, "core")
hull([p + V(0, 0, z) for z in (.10, -.10) for p in (rim(.7, 0), rim(.7, 1), rim(2.5, 0), rim(2.5, 1))], "core", W * .92, METAL)
hull([p + V(0, 0, z) for z in (.17, -.17) for p in (rim(1.25, .16), rim(1.25, .84), rim(2.12, .10), rim(2.12, .90))], "frost", W, METAL)
hull([(x, y, z * .6) for z in (.16, -.16) for x, y in ((.0, 3.75), (.50, 4.02), (.50, 4.42), (0, 4.70), (-.50, 4.42), (-.50, 4.02))], "frost", W, METAL)
shade(lambda p: .78 + .30 * min(1, max(0, p[1] / 5))); done("arm", .5, .72)
# the hub: a thick six-sided plate, a star on both faces, and the ice column it sits on like a wheel on its axle, with a smaller plate at each end
hexa = lambda r, z, t=0.: [(math.sin(T * j / 6 + t) * r, math.cos(T * j / 6 + t) * r, z) for j in range(6)]
hull([*hexa(.98, .20, math.pi / 6), *hexa(.98, -.20, math.pi / 6), *hexa(.74, .30, math.pi / 6), *hexa(.74, -.30, math.pi / 6)], "glass", W, METAL)
for z in (1, -1):
    for j in range(6): a = T * j / 6; beam((0, 0, z * .30), (math.sin(a) * .80, math.cos(a) * .80, z * .30), .13, .10, .10, .06, "core", .2)
    hull([*hexa(.26, z * .30), *hexa(.20, z * 1.25)], "core", W, METAL); hull([*hexa(.52, z * 1.18), *hexa(.52, z * 1.34), *hexa(.40, z * 1.40)], "frost", W, METAL); hull([*hexa(.16, z * 1.36), (0, 0, z * 1.95)], "core", W, METAL)
done("hub", .4, .75)
# grass that has turned to ice: a bent handful, and a sharper one with a frozen flower head
for nr, L in enumerate((((0, 0, .9, .10), (1.3, .16, .7, .3), (2.7, .15, .8, .28), (4.0, .17, .55, .42), (5.3, .14, .66, .3)), ((.4, .02, 1.25, .12), (1.9, .18, .8, .4), (3.3, .16, .95, .34), (5.0, .18, .7, .44)))):
    for a, r, h, lean in L:
        c, s = math.cos(a), math.sin(a); p = V(c * r, -.05, s * r); t = V(-s, 0, c) * .09; o = V(c, 0, s) * .07; hull([p + t, p - t, p + o * 1.4, p + V(c * lean, h, s * lean)], "core" if nr else "frost", W * 1.02, METAL, k=20, skip=(0, -1, 0))
    done(f"blade{nr}", .3, .75)
# a wave of frozen air that stays as a crest of rime: thick ragged comb, leaning outward (+z), foot at 0
for i in range(5): x = (i - 2) * .52; h = (1.0, 1.7, 1.25, 1.95, .9)[i]; hull([*rough([(x - .30, 0, -.32), (x + .30, 0, -.30), (x - .27, 0, .34), (x + .27, 0, .34)], .06), (x + .05, h, .62)], ("glass", "frost", "core")[i % 3], W, METAL, skip=(0, -1, 0))
shade(lambda p: .62 + .4 * min(1, p[1] / 1.3)); done("rime", .6, .6)
# ================================================================== Winter's Judgement
def serac(x, z, w, d, h, lean=(0, 0), n=7, cell="berg", snow=True, base=-.6):
    """a tower of glacier ice: uneven foot, a broken head that leans, snow on what looks up"""
    t0 = R.rand() * T; f = [(x + math.cos(T * (j + t0) / n) * w * R.uniform(.85, 1.1), base, z + math.sin(T * (j + t0) / n) * d * R.uniform(.85, 1.1)) for j in range(n)]; mid = [(p[0] + lean[0] * .5 + R.uniform(-.1, .1), h * R.uniform(.52, .66), p[2] + lean[1] * .5 + R.uniform(-.1, .1)) for p in f]
    top = [(x + lean[0] + (p[0] - x) * R.uniform(.45, .8), h * R.uniform(.90, 1.0), z + lean[1] + (p[2] - z) * R.uniform(.35, .75)) for p in f]; hull([*f, *mid, *top], cell, W, METAL, k=13, along=(0, 1, 0), top=("snow", .5) if snow else None, skip=(0, -1, 0), melt=.16)
def crown(x, z, r, h, n=3):
    for i in range(n): a = T * i / n + R.rand(); q = r * R.uniform(.3, .9); s = R.uniform(.22, .36); H_ = h + R.uniform(.5, 1.3); X, Z = x + math.cos(a) * q, z + math.sin(a) * q; hull([*rough([(X - s, h - 1.7, Z - s), (X + s, h - 1.7, Z - s), (X - s, h - 1.7, Z + s), (X + s, h - 1.7, Z + s)], .06), (X + .1, H_ - .4, Z + .1), (X - .12, H_ - .6, Z)], "core", W, METAL)
HIGH = (3.3, 4.4, 5.6, 7.0, 8.6)
for nr, h in enumerate(HIGH):                                               # five parts of the front, each higher; z 0 = its near end, 4.4 long, 5.6 wide
    L = [(-1.7, 1.2, 1.15, 1.35, .80), (1.65, 1.0, 1.2, 1.25, .72), (0, 2.1, 1.35, 1.5, 1.0), (-1.75, 3.3, 1.1, 1.2, .66), (1.8, 3.2, 1.1, 1.3, .90)]
    for x, z, w, d, k in L: serac(x * R.uniform(.92, 1.08), z, w, d, h * k, (R.uniform(-.25, .25), .10 * h * .6))
    crown(0, 2.2, 1.0, h * .96, 2 + nr // 3)
    if nr == 4:                                                             # the brow that hangs over the front, icicles from it
        hull(rough([(-2.6, 5.2, 3.8), (2.6, 5.0, 3.8), (-2.3, 7.4, 3.3), (2.3, 7.2, 3.3), (-1.7, 6.1, 5.4), (1.6, 6.3, 5.6), (-1.4, 7.2, 5.0), (1.3, 7.3, 5.1), (0, 5.0, 4.6)], .15), "berg", W, METAL, k=13, along=(0, 1, 0), top=("snow", .6))
        for x, l in ((-1.9, 1.3), (-1.0, 2.1), (-.1, 1.5), (.9, 2.4), (1.8, 1.2)): beam((x, 5.9, 4.6), (x, 5.6 - l, 4.7), .26, .14, .22, .12, "core", l * .5)
    shade(lambda p: .66 + .40 * min(1, max(0, p[1] / 3.5))); done(f"glacier{nr}", 1.6, .42)
# what falls off its flanks: tall slabs, layered outside, bright and fresh where they broke (-x side); foot at 0
for nr, (w, h, d) in enumerate(((1.5, 3.4, .75), (1.2, 4.6, .85), (1.8, 2.6, .9))):
    o = [(d * R.uniform(.75, 1.1), y, z) for y, z in ((0, -w), (0, w), (h * .5, -w * 1.02), (h * .55, w * .96), (h * .92, -w * .6), (h, w * .35), (h * .8, w * .8))]; b = [(-d * .5 * R.uniform(.5, 1), y * .96, z * .92) for _, y, z in o]
    i0 = len(kitlib.Q); hull([*o, *b], "berg", W, METAL, k=13, along=(0, 1, 0), top=("snow", .7), melt=.12)
    for i in range(i0, len(kitlib.Q)):
        p, uv, c, a, k = kitlib.Q[i]; n = np.cross(p[1] - p[0], p[2] - p[0]); n = n if np.linalg.norm(n) > 1e-6 else np.cross(p[2] - p[0], p[3] - p[0])
        if unit(n)[0] < -.6: kitlib.Q[i] = (p, place("core", [(x[2] * 13, x[1] * 13) for x in p], (.3, .3)), c, a, k)
    done(f"slab{nr}", .6, .7)
# broken ice, about one block
hull(rough([(-.5, -.3, -.3), (.45, -.35, -.25), (-.4, -.3, .35), (.5, -.25, .3), (-.35, .3, -.25), (.3, .38, -.2), (-.3, .25, .3), (.42, .2, .3)], .10), "glass", W, METAL); done("lump0", .3, .8)
hull(rough([(-.55, -.12, -.2), (.5, -.2, -.3), (-.2, .3, .2), (.35, .22, -.1), (.1, -.25, .4), (-.35, .15, -.35), (.55, .05, .2)], .06), "core", W, METAL); done("lump1", .3, .8)
hull([(math.cos(i * 2.4) * math.sqrt(1 - y * y) * .52 * R.uniform(.85, 1.1), y * .46, math.sin(i * 2.4) * math.sqrt(1 - y * y) * .52 * R.uniform(.85, 1.1)) for i in range(13) for y in [1 - 2 * (i + .5) / 13]], "snow", W); done("lump2", .3, .7)
# frozen ground that is thrown up at the sides of the lane: a tipped plate, soil below, white grass above; outer side +x
top = rough([(-.1, 0, -1.0), (-.1, 0, 1.0), (1.05, .85, -.8), (1.0, 1.0, .75), (.5, .62, -1.1), (.5, .66, 1.1)], .08); hull([*top, *[p + V(.10, -.42, 0) for p in top]], "earth", W, top=("snow", .45)); done("clod", .5, .6)
# the longboat that has lain in the ice for ages: clinker planks, a curled stem at each end, shields along the rail, broken mast, oars; keel along z, middle at 0
def ship(cell_out="wood"):
    n = 9; prof = lambda u: (1.02 * (1 - abs(u) ** 2.6), .15 + .92 * abs(u) ** 2.4, u * 3.0)              # half width, how much the keel rises
    g = []
    for i in range(n):
        u = -1 + 2 * i / (n - 1); w, up, z = prof(u); w = max(w, .06); rim = .95 + .75 * abs(u) ** 2.2; g.append([(0, up - .30, z), (w * .62, up, z), (w * .92, (up + rim) / 2, z), (w, rim, z), (w * .84, rim, z), (w * .5, up + .26, z), (0, up + .10, z), (-w * .5, up + .26, z), (-w * .84, rim, z), (-w, rim, z), (-w * .92, (up + rim) / 2, z), (-w * .62, up, z)])
    loft(g, cell_out, W * 1.25, k=16, along=(0, 1, 0))
    for s in (1, -1):
        way = [((0, .86, s * 2.86), .13), ((0, 1.7, s * 3.22), .13), ((0, 2.45, s * 3.30), .12), ((0, 2.95, s * 3.05), .11), ((0, 2.92, s * 2.68), .10), ((0, 2.62, s * 2.62), .10), ((0, 2.55, s * 2.84), .08)]; tube(way, "knot", W * 1.1, n=5, k=16)
        for i in range(4): z = -1.5 + i * 1.0; w = prof(z / 3)[0]; c = V(s * (w + .10), .98 + .75 * abs(z / 3) ** 2.2, z); hull([*[c + V(s * .02, math.cos(T * j / 7) * .36, math.sin(T * j / 7) * .36) for j in range(7)], *[c + V(-s * .06, math.cos(T * j / 7) * .36, math.sin(T * j / 7) * .36) for j in range(7)]], ("cloth", "sail")[(i + (s > 0)) % 2], k=22); hull([c + V(s * .02, a, b) for a, b in ((.1, .1), (.1, -.1), (-.1, .1), (-.1, -.1))] + [c + V(s * .14, 0, 0)], "bronze", W, METAL)
    tube([((0, .2, .2), .12), ((0, 1.9, .12), .11), ((.05, 3.0, .0), .09)], "bark", W * 1.3, n=5); hull([(-.06, 2.9, 0), (.12, 2.95, .05), (.02, 3.45, -.05), (.1, 2.9, -.1)], "wood", W * 1.6)
    for z, x in ((-1, .5), (0, -.4), (1.1, .3)): hull([(x - .5, .72, z - .1), (x + .5, .72, z - .1), (x - .5, .72, z + .1), (x + .5, .72, z + .1), (x - .5, .64, z), (x + .5, .64, z)], "wood", W * 1.4)
    lump((0, .55, -1.6), (.62, .30, .8), "snow", 10); lump((.1, .55, 1.5), (.6, .34, .7), "snow", 10)
ship(); done("boat", .8, .5)
# an old spear in the ice: shaft, bronze collar, leaf blade; foot at 0, point up
tube([((0, 0, 0), .05), ((0, 2.5, 0), .045)], "bark", W * 1.4, n=5); tube([((0, 2.35, 0), .075), ((0, 2.62, 0), .07)], "bronze", W, METAL, n=5); beam((0, 2.6, 0), (0, 3.5, 0), .17, .15, .05, .045, "iron", .62); hull([(.03, 2.3, 0), (-.03, 2.3, .04), (.34, 1.75, .1), (.05, 1.7, .02), (.2, 1.62, .1)], "sail", W); done("spear", .3, .7)
# ================================================================== Fang Rend
# one sabre tooth of old ice, bent like a bow; its middle at 0, the point up (+y) and leaning to -x; the root is broken and held by two bronze rings
def bow(f): a = f * .70; return V(4 * math.cos(a) - 4, 4 * math.sin(a), 0), V(-math.sin(a), math.cos(a), 0), V(math.cos(a), math.sin(a), 0)
def across(f, wx, wz, n=8, sharp=0.):
    p, d, o = bow(f); return [p + o * (math.cos(T * (j + .5) / n) * wx - sharp * wx * (math.cos(T * (j + .5) / n) < -.5)) + V(0, 0, 1) * math.sin(T * (j + .5) / n) * wz for j in range(n)]
fs = [(-.98, .50, .42), (-.72, .56, .46), (-.40, .54, .43), (-.05, .48, .37), (.30, .39, .29), (.62, .27, .19), (.88, .13, .09), (1.02, .02, .02)]
for (a, b), cell in zip((((0, 3)), ((2, 6)), ((5, 8))), ("glass", "core", "frost")): loft([across(f, x, z, sharp=.25) for f, x, z in fs[a:b]], cell, W * (1.05 if cell == "core" else 1), METAL, caps=(False, a == 5), along=(0, 1, 0), k=13)
hull([*across(-.98, .50, .42), *rough(across(-1.10, .34, .28), .10), bow(-1.2)[0] + V(.1, 0, .05)], "frost", W, METAL)
for f0, r in ((-.90, 1.24), (-.70, 1.20)): loft([across(f0 - .035, .55 * r * .92, .46 * r * .92), across(f0 - .03, .55 * r, .46 * r), across(f0 + .03, .55 * r, .46 * r), across(f0 + .035, .55 * r * .92, .46 * r * .92)], "bronze", W * 1.1, METAL)
for j in range(4): p, d, o = bow(-.80); a = T * j / 4 + .4; c = p + o * math.cos(a) * .66 + V(0, 0, math.sin(a) * .55); lump(c, (.13, .13, .13), "gold", 6, W, METAL)
done("tusk", .6, .7)
beam((0, -.75, 0), (0, .85, 0), .20, .16, .15, .12, "core", .75); hull([(-.2, -.7, -.1), (.2, -.75, .1), (.1, -.7, -.16), (-.12, -.72, .16), (.05, -1.2, 0)], "frost", W, METAL); done("splint", .3, .8)
# ================================================================== Howl of the White
# the slope: a shoulder of the mountain under deep snow, dark rock where it is too steep; it falls towards +z, foot at y 0, 9 wide, 4.4 high
R.seed(21)
hull(rough([(-4.4, -.4, 1.6), (4.4, -.4, 1.6), (-4.0, 1.4, .3), (4.1, 1.2, .4), (-3.0, 3.5, -1.5), (-.6, 4.2, -1.9), (2.4, 3.4, -1.6), (3.4, 2.5, -1.7), (-4.2, 1.2, -2.2), (4.3, 1.0, -2.2), (-3.8, -.4, -3.0), (3.9, -.4, -3.0), (0, 2.2, .3), (0, -.4, 2.3), (1.8, 1.6, .7)], .15), "rock", W * 1.1, k=11, top=("snow", .34))
for x, y, z, r in ((-3.0, 1.35, .35, 1.25), (-1.1, 1.8, .15, 1.35), (1.2, 1.7, .25, 1.3), (3.1, 1.0, .4, 1.15), (-2.0, 3.0, -1.2, 1.2), (.2, 3.7, -1.5, 1.35), (2.2, 2.8, -1.2, 1.15), (-2.0, .5, 1.6, 1.1), (.5, .6, 1.9, 1.2), (2.6, .3, 1.6, 1.0), (-2.4, 1.6, -2.2, 1.5), (.2, 2.1, -2.4, 1.6), (2.6, 1.1, -2.2, 1.4)): lump((x, y, z), (r, r * .66, r * .85), "snow", 11, W, wild=.07, k=12)
for x, y, z in ((-3.7, 1.7, -.7), (1.9, 2.2, -.3), (-.4, .9, 1.3)): lump((x, y, z), (.6, .5, .5), "rock", 9, W * 1.1, wild=.25)
shade(lambda p: .74 + .28 * min(1, max(0, p[1] / 3.5))); done("slope", 1.4, .5)
# a fir under snow: four tiers of hanging boughs, foot at 0, 4.3 high
tube([((0, -.3, 0), .20), ((0, 1.0, 0), .16), ((0, 3.4, 0), .08)], "bark", W * 1.2, n=6)
for y, r, h in ((.70, 1.28, 1.25), (1.55, 1.05, 1.15), (2.35, .80, 1.05), (3.05, .55, 1.25)):
    n = 6; lo = [(math.cos(T * j / n + y) * r * (1.05 if j % 2 else .88), y - (.18 if j % 2 else .04), math.sin(T * j / n + y) * r * (1.05 if j % 2 else .88)) for j in range(n)]; hull([*lo, (0, y + h, 0)], "fir", W * 1.1, k=16, along=(0, 1, 0)); 
    hull([*[(x * .66, y + h * .40 + (.05 if j % 2 else 0), z * .66) for j, (x, _, z) in enumerate(lo) if j != 3], (0, y + h * 1.03, 0), *[(x * .80, y + h * .26, z * .80) for j, (x, _, z) in enumerate(lo) if j % 3 == 0]], "snow", W, skip=(0, -1, 0))
shade(lambda p: .80 + .22 * min(1, math.hypot(p[0], p[2]))); done("fir", .7, .55)
# two heavy rolls of an avalanche: round lumps grown together, about 1 in radius, blue in the hollows
for nr, L in enumerate((((0, 0, 0, .86), (.55, .30, .28, .58), (-.52, .34, -.18, .60), (.10, .62, -.30, .52), (-.22, -.2, .62, .56)), ((0, 0, 0, .80), (.62, -.05, -.2, .62), (-.60, .10, .25, .64), (.05, .56, .25, .56)))):
    for x, y, z, r in L: lump((x, y, z), (r, r * .9, r), "snow", 10, W, wild=.05, k=13)
    shade(lambda p: .70 + .34 * min(1, max(0, (p[1] + .7) / 1.5))); done(f"billow{nr}", .9, .42)
# the trunk that comes down with it: broken at both ends, stubs of boughs, a plate of roots; along y, middle at 0
tube([((0, -1.9, 0), .30), ((.05, -.6, .02), .25), ((-.03, .8, 0), .22), ((0, 1.9, 0), .18)], "bark", W * 1.35, n=7); hull([(.14, 1.85, 0), (-.14, 1.85, .05), (0, 1.85, -.14), (.06, 2.5, .03), (0, 2.1, .12)], "wood", W * 1.9)
for y, a, l in ((-.9, .5, .7), (-.1, 2.4, .9), (.6, 4.2, .75), (1.2, 1.2, .6)): c, z = math.cos(a), math.sin(a); tube([((c * .18, y, z * .18), .08), ((c * (.2 + l), y + l * .55, z * (.2 + l)), .035)], "bark", W * 1.3, n=4); lump((c * (.1 + l), y + l * .55, z * (.1 + l)), (.34, .16, .34), "fir", 8, wild=.25)
for a in (0, 1.2, 2.5, 3.7, 5.0): c, z = math.cos(a), math.sin(a); tube([((c * .15, -1.8, z * .15), .12), ((c * .6, -2.1, z * .6), .08), ((c * .85, -1.95 - .2 * (a > 2), z * .85), .03)], "bark", W, n=4)
lump((.05, .3, .24), (.18, .8, .14), "snow", 9); done("trunk", .6, .6)
# ================================================================== Glacier Fang Slash
# one length of the frozen run: a half pipe of blue ice, 2.3 long (z), open above, thick walls, snow on both rims; the lowest place of the run is at y 0
n = 9; ang = [math.pi * (1.12 + .76 * i / (n - 1)) for i in range(n)]; inn = lambda a, r: (math.cos(a) * r * 1.15, 1.55 + math.sin(a) * r, 0)
for a, b in zip(ang, ang[1:]):
    for r, o, cell in ((1.55, -1, "core"), (1.92, 1, "glass")):
        p = [V(inn(a, r)) + V(0, 0, -1.2), V(inn(b, r)) + V(0, 0, -1.2), V(inn(b, r)) + V(0, 0, 1.2), V(inn(a, r)) + V(0, 0, 1.2)]; m_ = (a + b) / 2; face(p, cell, W, METAL, out=V(math.cos(m_), math.sin(m_), 0) * o)
    for z in (-1.2, 1.2): face([V(inn(a, 1.55)) + V(0, 0, z), V(inn(b, 1.55)) + V(0, 0, z), V(inn(b, 1.92)) + V(0, 0, z), V(inn(a, 1.92)) + V(0, 0, z)], "frost", W, METAL, out=(0, 0, z))
for s in (1, -1): x, y = inn(ang[-1], 1.74)[:2]; [lump((s * x, y + .06, z), (.30, .20, .72), "snow", 10, W, wild=.12) for z in (-.62, .60)]
shade(lambda p: .74 + .30 * min(1, max(0, p[1] / 1.4))); done("pipe", .6, .62)
# the glacier knife: a bent fin of ice, its edge ahead (+z) and up, thick at the back and at the foot; foot at 0, 4.4 high
R.seed(5); fin = [(0, -2.2, 2.3, .62), (.9, -1.95, 1.62, .58), (1.9, -1.45, 1.25, .50), (2.9, -.80, 1.15, .40), (3.8, .05, 1.45, .28), (4.5, 1.05, 2.05, .15), (4.95, 2.35, 2.75, .02)]                      # height, its back, its edge, how thick
sect = lambda y, a, b, t: [(0, y, b), (t * .55, y, mix(a, b, .72)), (t, y, mix(a, b, .38)), (t * .62, y, a), (-t * .62, y, a), (-t, y, mix(a, b, .38)), (-t * .55, y, mix(a, b, .72))]
for a, b, cell in ((0, 3, "berg"), (2, 5, "glass"), (4, 7, "core")): loft([sect(*f) for f in fin[a:b]], cell, W * (1.15 if cell == "glass" else 1), METAL, caps=(False, b == 7), along=(0, 1, 0), k=12)
for f, g in zip(fin, fin[1:-1]): beam((0, f[0], f[2] + .04), (0, g[0], g[2] + .04), .07, .07, .11, .10, "frost")                                                                       # the bright cutting edge
for z, x, r in ((-1.4, .3, .6), (-.4, -.4, .7), (.7, .35, .65), (1.6, -.2, .5)): lump((x, .05, z), (r, r * .55, r), "snow", 11, W, wild=.12)
shade(lambda p: .78 + .28 * min(1, p[1] / 4)); done("knife", .5, .7)
# ================================================================== Frost Barrage
# the edge of an old roof under deep snow: rafters, shingles, a carved board along the edge; the icicles hang from y 0; 4.6 long (x), the roof climbs backwards (-z)
R.seed(9); L = 2.35
face([(-L, .16, .10), (L, .16, .10), (L, 1.72, -1.9), (-L, 1.72, -1.9)], "shingle", W * 1.1, k=13, out=(0, 1, .5)); face([(-L, .02, .06), (L, .02, .06), (L, 1.58, -1.9), (-L, 1.58, -1.9)], "wood", W * .9, out=(0, -1, -.5))
box(-L - .1, L + .1, -.08, .26, .02, .20, "wood", W * 1.5)
for x in (-1.8, -.6, .6, 1.8): hull([(x + a, y + b, z) for a in (-.09, .09) for y, z in ((-.12, .28), (1.50, -1.9)) for b in (0, .18)], "wood", W * 1.7)
for s in (1, -1):                                                           # the carved boards at both ends run out into curled heads
    hull([(s * (L + a), y + b, z) for a in (.02, .16) for y, z in ((-.02, .34), (1.76, -1.95)) for b in (0, .34)], "knot", W * 1.15, k=18, along=(0, .5, -1)); tube([((s * (L + .09), .14, .30), .16), ((s * (L + .09), .20, .62), .14), ((s * (L + .09), .50, .80), .12), ((s * (L + .09), .76, .66), .10), ((s * (L + .09), .72, .46), .06)], "knot", W * 1.2, n=5, k=18)
box(-L - .1, L + .1, 1.50, 1.84, -2.04, -1.82, "wood", W * 1.4)
for s in (1, -1): box(s * 2.0 - .13, s * 2.0 + .13, -5.0, 1.6, -1.98, -1.72, "knot", W * 1.1, k=18); beam((s * 2.0, -.7, -1.80), (s * 2.0, .85, -.75), .10, .10, .09, .09, "wood")      # two carved posts behind her, a brace on each
for i, (x, r) in enumerate(((-1.9, .62), (-1.0, .75), (-.1, .66), (.8, .78), (1.75, .66))):                                                # thick snow that has slid over the edge
    lump((x + .15, .30, .16), (r * .80, .22, .26), "snow", 12, W, wild=.05)
g = []
for i in range(9): x = -L + .05 + (2 * L - .1) * i / 8; h = .40 + .14 * math.sin(i * 1.9) + .06 * (i % 2); o = .16 + .16 * math.sin(i * 2.6 + 1); g.append([(x, .16, .06 + o), (x, .16 + h * .7, .16 + o), (x, .36 + h, -.35), (x, 1.10 + h, -1.15), (x, 1.80 + h * .7, -1.95), (x, 1.66, -1.98), (x, .9, -1.0)])
loft(g, "snow", W, k=12)
done("eave", .7, .6)
def ice_rod(way, cell="core", n=5, twist=0., sq=1., **q):
    """an icicle: rows of (height, half width, x, z)"""
    loft([[(x + math.cos(T * (j + .5) / n + twist * i) * r * (1.25 if n == 4 else 1), y, z + math.sin(T * (j + .5) / n + twist * i) * r * sq) for j in range(n)] for i, (y, r, x, z) in enumerate(way)], cell, W * q.pop("col", 1), METAL, k=16, along=(0, 1, 0), **q)
ice_rod([(.12, .24, 0, 0), (-.35, .25, 0, 0), (-.80, .20, 0, 0), (-1.25, .15, 0, 0), (-1.70, .09, 0, 0), (-2.15, .01, 0, 0)], "core", 4, .55); lump((0, .05, 0), (.34, .16, .34), "snow", 8); done("icicle0", .3, .7)                                                     # twisted
ice_rod([(.12, .20, -.10, 0), (-.7, .15, -.16, .02), (-1.75, .01, -.12, .05)], "core"); ice_rod([(.12, .17, .16, .04), (-.6, .13, .22, 0), (-1.25, .01, .20, 0)], "glass", 5, col=1.2); hull([(-.2, -.18, .1), (.24, -.2, .1), (-.2, -.36, -.08), (.24, -.34, -.08), (0, -.3, .16)], "frost", W, METAL); lump((0, .05, 0), (.42, .16, .30), "snow", 8); done("icicle1", .3, .7)      # double
ice_rod([(.12, .24, 0, 0), (-.5, .25, 0, 0), (-1.2, .20, .02, 0), (-1.95, .01, .03, 0)], "frost", 6); tube([((.02, .1, .22), .035), ((.12, -.9, .24), .03), ((.10, -1.55, .20), .02)], "bark", n=4)
for y, s in ((-.25, 1), (-.5, -1), (-.75, 1), (-1.0, -1), (-1.25, 1)): hull([(.07, y, .22), (.07, y - .1, .25), (.09 + s * .40, y - .30, .26), (.07 + s * .24, y - .28, .32), (.09 + s * .22, y - .08, .24)], "fir", W * 1.5)
lump((0, .05, 0), (.34, .16, .34), "snow", 8); done("icicle2", .3, .7)                                                                                                                                                                                          # with a fir twig
ice_rod([(.12, .25, 0, 0), (-.7, .24, .02, 0), (-1.45, .22, .0, 0)], "core", 7, caps=(True, False)); ice_rod([(-1.45, .22, 0, 0), (-1.70, .20, 0, 0)], "frost", 7, caps=(False, False)); ice_rod([(-1.72, .15, 0, 0), (-1.60, .15, 0, 0)], "dark", 7); [beam((math.cos(a) * .19, -1.65, math.sin(a) * .19), (math.cos(a) * .19, -1.65 - l, math.sin(a) * .19), .07, .05, .06, .04, "frost", l * .7) for a, l in ((.3, .45), (1.8, .28), (3.2, .52), (4.7, .33))]; lump((0, .05, 0), (.34, .16, .34), "snow", 8); done("icicle3", .3, .7)      # hollow like a pipe
ice_rod([(.12, .18, 0, 0), (-.25, .28, 0, 0), (-.50, .16, 0, 0), (-.80, .24, .02, 0), (-1.05, .13, .02, 0), (-1.35, .18, 0, 0), (-1.6, .08, 0, 0), (-1.95, .01, 0, 0)], "glass", 6, col=1.25); lump((0, .05, 0), (.32, .15, .32), "snow", 8); done("icicle4", .3, .7)      # beaded
ice_rod([(.12, .30, 0, 0), (-.55, .28, .06, 0), (-1.15, .22, .20, 0), (-1.65, .13, .42, 0), (-2.0, .01, .70, 0)], "core", 6, sq=.55); ice_rod([(.10, .13, .22, .10), (-.6, .11, .30, .10), (-1.1, .01, .42, .10)], "frost", 5); lump((0, .05, 0), (.40, .16, .30), "snow", 8); done("icicle5", .3, .7)      # bent like a claw
# ================================================================== Blizzard Circle: the old spirit of winter, looks along +z
R.seed(33)
hull(rough([(-.75, -.6, -.7), (.75, -.6, -.7), (-.95, .3, -.9), (.95, .3, -.9), (-.8, .95, -.6), (.8, .95, -.6), (0, 1.25, -.4), (-.85, .1, .45), (.85, .1, .45), (-.6, -.75, .5), (.6, -.75, .5), (-.6, .8, .5), (.6, .8, .5), (0, .3, .75), (0, -.7, .75)], .05), "spirit", W, k=16)
for s in (1, -1):
    hull([(s * x, y, z) for x, y, z in ((.10, .42, .92), (.95, .62, .62), (.12, .74, .80), (.92, .86, .40), (.16, .40, .60), (.98, .52, .30), (.55, .34, .98), (.55, .74, .92))], "snow", W)             # heavy brows, sunk in the middle
    hull([(s * x, y, z) for x, y, z in ((.16, .06, .72), (.72, .06, .60), (.16, .40, .76), (.72, .44, .58), (.44, .22, .40))], "dark", W); hull([(s * (.42 + a), .22 + b, .80 + c) for a, b, c in ((-.14, 0, 0), (.14, .02, -.06), (0, .10, -.02), (0, -.10, -.02), (0, 0, .07))], "eye", W * 1.4, GEM, k=30)
    hull([(s * x, y, z) for x, y, z in ((.30, -.02, .86), (.86, -.05, .56), (.40, -.38, .84), (.78, -.40, .60), (.55, -.16, 1.0), (.5, -.2, .5))], "spirit", W * 1.05)                                 # cheeks
    beam((s * .18, -.30, 1.02), (s * 1.05, -.95, .74), .17, .10, .13, .08, "snow", .5); beam((s * 1.0, -.1, .1), (s * 1.35, -1.5, .25), .26, .14, .24, .12, "beard", .9)                             # moustache, whiskers
hull([(-.13, .52, .82), (.13, .52, .82), (-.24, -.12, .98), (.24, -.12, .98), (0, .02, 1.42), (0, -.2, 1.2), (0, .30, 1.12)], "frost", W, METAL)                                                      # the nose
hull([(math.cos(a) * .24, -.52 + math.sin(a) * .20, .96) for a in np.linspace(0, T, 7)[:-1]] + [(0, -.52, .6)], "dark", W)                                                                                # he blows
for x, z, l, w in ((0, .82, 2.5, .24), (.34, .78, 2.1, .21), (-.36, .78, 2.2, .22), (.66, .60, 1.7, .20), (-.68, .60, 1.55, .20), (.20, .50, 2.7, .22), (-.22, .50, 2.4, .22), (.5, .25, 1.6, .2), (-.5, .25, 1.8, .2)): beam((x, -.62, z), (x * 1.15, -.62 - l, z + .25), w * 1.05, w * .75, w, w * .7, "beard", l * .55)
for a, y, l in ((-1.2, .9, 1.5), (-.7, 1.1, 1.9), (-.2, 1.2, 1.7), (.3, 1.2, 2.0), (.8, 1.1, 1.6), (1.3, .8, 1.7), (0, .6, 1.8), (-1.0, .3, 1.4), (1.0, .2, 1.5)): x = math.sin(a) * .75; hull(rough([(x - .32, y - .2, -.3), (x + .32, y - .2, -.3), (x - .26, y + .28, -.35), (x + .26, y + .28, -.35), (x - .2, y - .15, -.9), (x + .2, y + .2, -1.0), (x * 1.6, y + .18, -.5 - l)], .05), "spirit", W * 1.04, k=16)       # hair of blown snow
hull(rough([(-1.0, .85, .2), (1.0, .85, .2), (-.7, 1.35, .1), (.7, 1.35, .1), (0, 1.5, -.3), (-.9, 1.1, -.7), (.9, 1.1, -.7), (0, .95, .72)], .06), "snow", W); done("spirit_head", .8, .5)
# his shoulders and breast: a cloak of drifts that runs out into torn snow below; neck at 0
for x, y, z, a, b, c in ((0, -1.2, -.2, 1.65, 1.45, 1.05), (1.45, -.75, -.15, 1.05, .85, .90), (-1.45, -.75, -.15, 1.05, .85, .90), (0, -2.2, -.1, 1.55, 1.1, .9)): lump((x, y, z), (a, b, c), "spirit", 13, W, wild=.07, k=14)
for x, z, l in ((-1.5, .1, 1.7), (-.9, .4, 2.1), (-.3, .5, 2.4), (.4, .5, 2.2), (1.0, .35, 2.3), (1.5, .05, 1.8), (-1.0, -.6, 2.0), (.1, -.7, 2.3), (1.0, -.6, 1.9)): hull(rough([(x - .5, -2.2, z), (x + .5, -2.2, z), (x, -2.1, z - .4), (x, -2.1, z + .35), (x * 1.1 + .35, -2.2 - l, z * 1.2)], .08), "spirit", W * .98, k=14, along=(0, 1, 0))
for x, l in ((-1.75, .8), (-1.35, 1.1), (1.4, 1.0), (1.8, .75)): beam((x, -1.2, .35), (x, -1.2 - l, .45), .16, .12, .14, .10, "beard", l * .6)
done("spirit_body", 1.4, .5)
# his arm in two pieces, each along +y from its joint at 0: the sleeve of snow, then the forearm with its hand, open palm to +z
loft(rings([(-.4, .55, .55), (.3, .72, .70), (1.2, .74, .70), (2.2, .62, .60), (2.7, .40, .40)], 9, rough=.10), "spirit", W, k=14, along=(0, 1, 0)); [beam((x, .3 + .5 * i, z), (x * 1.6, -.1 + .5 * i, z * 2.4), .2, .14, .16, .1, "beard", .7) for i, (x, z) in enumerate(((.4, -.5), (-.35, -.55), (.3, -.5), (-.3, -.45)))]; done("spirit_arm", .9, .55)
loft(rings([(-.35, .45, .45), (.4, .62, .60), (1.4, .48, .46), (2.0, .34, .32)], 8, rough=.10), "spirit", W, k=14, along=(0, 1, 0)); loft(rings([(1.75, .52, .50), (2.02, .56, .54), (2.2, .40, .36)], 8, rough=.12), "snow", W, k=14)
hull(rough([(-.42, 2.1, -.18), (.42, 2.1, -.18), (-.42, 2.1, .16), (.42, 2.1, .16), (-.52, 2.95, -.14), (.52, 2.95, -.14), (-.52, 2.95, .16), (.52, 2.95, .16)], .04), "spirit", W * 1.04, k=16)
for i, x in enumerate((-.42, -.14, .14, .42)): l = (.55, .72, .70, .52)[i]; beam((x, 2.9, 0), (x * 1.12, 2.9 + l, .10), .15, .13, .15, .13, "snow", .1); beam((x * 1.12, 2.9 + l * .9, .10), (x * 1.18, 2.9 + l * 1.95, .48), .135, .09, .13, .09, "beard", .35)
beam((.42, 2.25, .05), (.98, 2.75, .25), .17, .14, .16, .13, "snow", .1); beam((.94, 2.7, .22), (1.15, 3.2, .48), .14, .1, .13, .09, "beard", .3); done("spirit_hand", .8, .55)
# her hand bell of bronze, handle up, mouth at y 0
loft(rings([(0, .30, .30), (.06, .29, .29), (.22, .20, .20), (.42, .17, .17), (.52, .08, .08)], 9), "bronze", W * 1.15, METAL, caps=(False, True), k=24); hull([(math.cos(T * j / 9) * .26, .02, math.sin(T * j / 9) * .26) for j in range(9)] + [(0, .3, 0)], "dark"); lump((0, .0, 0), (.08, .10, .08), "gold", 7, W, METAL); tube([((0, .5, 0), .05), ((0, .72, 0), .07), ((0, .95, 0), .05)], "horn", n=6); done("bell", .2, .7)
# ================================================================== Pounce Rend
# a snow leopard of blue ice shadow in its leap, looks along +z: deep chest, broad short head, small round ears; the middle of the body at 0
R.seed(77); O = lambda z, a, b, y: (z, a, b, 0, y)
loft(rings([O(-1.35, .20, .22, .02), O(-1.12, .40, .42, .02), O(-.62, .43, .46, .0), O(-.05, .36, .38, -.02), O(.45, .43, .50, .0), O(.88, .40, .46, .08), O(1.18, .30, .34, .20)], 7, axis="z"), "leo", W, k=16, along=(0, 0, 1))
hull([(x, y, z) for z, a, y0, y1 in ((-.60, .20, -.50, -.36), (.50, .26, -.55, -.38), (.95, .22, -.40, -.2)) for x in (a, -a) for y in (y0, y1)], "belly", W)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.30, .50, 1.02), (.40, .28, 1.22), (.36, .08, 1.18), (.26, .56, 1.34), (.37, .30, 1.48), (.28, .02, 1.46), (.20, .40, 1.62))], "leo", W * 1.06, k=16)                  # skull
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.24, .30, 1.50), (.24, .06, 1.48), (.17, .28, 1.78), (.20, .10, 1.80), (.12, .34, 1.60))], "belly", W * 1.2); hull([(.08, .29, 1.77), (-.08, .29, 1.77), (0, .19, 1.84), (.05, .27, 1.70), (-.05, .27, 1.70)], "dark", W)            # muzzle, nose
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.17, -.06, 1.42), (.13, -.12, 1.68), (.13, -.04, 1.72), (.17, .00, 1.44))], "belly", W * .9); hull([(s * .15, y, z) for s in (1, -1) for y, z in ((.10, 1.50), (.08, 1.74), (-.05, 1.70))], "dark", W)                  # the open jaw
for s in (1, -1):
    [beam((s * .11, y, 1.75), (s * .11, y + d, 1.75), .035, .02, .035, .02, "bone", .06) for y, d in ((.10, -.15), (-.07, .10))]
    hull([(s * (.28 + a), .52 + b, 1.16 + c) for a, b, c in ((-.13, -.02, .04), (.13, -.12, .04), (.13, .08, 0), (.02, .19, -.01), (-.11, .14, 0), (0, 0, -.12))], "coat", W); hull([(s * (.255 + a), .345 + b, 1.535 + c) for a, b, c in ((-.07, -.02, .05), (.07, .03, -.05), (0, .06, 0), (0, -.05, .02), (0, 0, .06))], "eye", W * 1.4, GEM, k=30)
    lump((s * .40, .12, .62), (.16, .34, .30), "leo", 7, W, wild=.05); lump((s * .40, .06, -.92), (.17, .40, .36), "leo", 7, W, wild=.05)                                                                                               # shoulder, thigh
shade(lambda p: .72 + .32 * min(1, max(0, (p[1] + .5) / .8))); done("leo", .8, .62)
def paw(y, z, s=1.): lump((0, y, z), (.18 * s, .12 * s, .22 * s), "coat", 7, W, wild=.03); [hull([(x * s + a, y + b, z + .13 * s) for a, b in ((.05, 0), (-.05, 0), (0, .07))] + [(x * s * 1.3, y - .06, z + .40 * s)], "frost", W, METAL, skip=(0, 0, -1)) for x in (-.09, .09)]
loft(rings([(.12, .17, .21), (-.35, .14, .16, 0, .04), (-.70, .10, .12, 0, -.02), (-1.02, .10, .11, 0, .06)], 5), "leo", W, caps=(False, False), k=16, along=(0, 1, 0)); paw(-1.08, .12); done("leo_fore", .5, .6)
loft([[(math.cos(T * (j + .5) / 6) * a, y + math.sin(T * (j + .5) / 6) * b * .5, z + math.sin(T * (j + .5) / 6) * b) for j in range(5)] for y, z, a, b in ((.15, 0, .18, .30), (-.36, .16, .15, .22), (-.62, -.10, .09, .13), (-1.0, .02, .09, .12))], "leo", W, caps=(False, False), k=16, along=(0, 1, 0)); paw(-1.06, .10, 1.05); done("leo_hind", .5, .6)
tube([((0, 0, 0), .13), ((0, 0, -.40), .15), ((0, 0, -.82), .15)], "leo", W, n=6, k=16); done("leo_tail", .5, .6); tube([((0, 0, .02), .15), ((0, 0, -.42), .17), ((0, 0, -.80), .15), ((0, 0, -1.0), .05)], "coat", W, n=6, k=16); done("leo_tip", .5, .6)
# one claw cut that stays standing: a thick sickle of ice in the xy plane, foot at 0, 3 high
way = [(-.95, -.15, .12, .09), (-.72, .70, .25, .20), (-.36, 1.50, .34, .25), (.10, 2.25, .33, .24), (.62, 2.92, .23, .16), (1.25, 3.55, .02, .02)]
for a, b, c in ((0, 4, "core"), (3, 6, "glass")): loft([[(x - v * .62, y + v * .78, 0), (x, y, w), (x + v * .62, y - v * .78, 0), (x, y, -w)] for x, y, v, w in way[a:b]], c, W * (.95 if c == "core" else 1), METAL, caps=(False, False), along=(.5, .8, 0), k=15)
hull(rough([(-1.45, -.1, .3), (-.6, -.1, .34), (-1.4, -.1, -.3), (-.55, -.1, -.34), (-1.1, .34, .12), (-.85, .30, -.14)], .05), "snow", W, skip=(0, -1, 0)); done("cut", .5, .75)
# ================================================================== Ice Prison
# a third of the frozen waterfall (its middle towards +z): pipes of ice that flow upward, between them a clear pane with the shape of the caught foe in it, frozen waves curling out at the top; the axis of the whole at 0
R.seed(12); at = lambda deg, r, y: V(math.sin(math.radians(deg)) * r, y, math.cos(math.radians(deg)) * r)
def pipe(deg, r, w, h, cell, lean=.0, curl=0):
    rows = [(0, w * 1.25), (h * .16, w * .95), (h * .55, w * 1.08), (h, w * .86)]; g = []
    for y, q in rows: c = at(deg, r - lean * y / h, y); g.append([c + V(math.cos(T * (j + .5) / 5 + math.radians(-deg)) * q, 0, math.sin(T * (j + .5) / 5 + math.radians(-deg)) * q) for j in range(5)])
    loft(g, cell, W * 1.04, METAL, caps=(False, not curl), along=(0, 1, 0), k=13)
    if curl:
        o = at(deg, 1, 0); c = at(deg, r - lean, h); tube([(c + V(0, -.1, 0), w * .90), (c - o * .16 + V(0, .50, 0), w * .98), (c + o * .02 + V(0, .98, 0), w * .84), (c + o * .42 + V(0, 1.10, 0), w * .58), (c + o * .60 + V(0, .84, 0), w * .30), (c + o * .46 + V(0, .66, 0), w * .06)], "frost", W * 1.05, METAL, caps=(False, False), n=5, k=14)
G = carve(lambda u, v: at(u * 33, 1.42 - .05 * math.cos(u * 6) - .10 * v, .05 + v * 3.35), 4, 3, "shade", W * 1.5, METAL, deep=.3)
for a, r, w, h, cell, l, c in ((-54, 1.36, .40, 4.25, "beard", .18, 1), (-31, 1.52, .25, 3.55, "core", .10, 0), (31, 1.52, .27, 3.85, "beard", .12, 0), (53, 1.38, .37, 4.75, "core", .20, 1), (2, 1.05, .42, 4.30, "beard", .34, 1)):
    i0 = len(Q); pipe(a, r, w, h, cell, l, c)
    if abs(a) < 20: Q[i0:] = [f for f in Q[i0:] if min(p[1] for p in f[0]) > 2.2]                                                    # over the pane hang only their upper halves
hull([at(d, r, y) for d, r, y in ((-32, 1.55, 3.25), (32, 1.55, 3.25), (-32, 1.2, 3.25), (32, 1.2, 3.25), (0, 1.74, 3.45), (-28, 1.62, 3.55), (28, 1.62, 3.55), (0, 1.3, 3.7))], "frost", W, METAL)      # what flows over it, frozen
for d, r, s in ((-48, 1.72, .42), (-16, 1.80, .34), (18, 1.76, .40), (46, 1.70, .36)): lump(at(d, r, .05), (s, s * .6, s * .8), "snow", 9, W, wild=.12)
hull([at(d, r, y) for d in (-60, 0, 60) for r, y in ((.1, .1), (.9, .1), (.9, 3.2), (.1, 3.2))], "core", W * .55, METAL)                                                                                 # its dark heart, seen when it falls apart
shade(lambda p: .74 + .30 * min(1, p[1] / 3)); done("prison", .7, .72)
# ================================================================== Pack Call
# the sled, drives along +z: carved sides, runners that curl up high at the front, a load of furs, a lantern on each side of the prow; runners on y 0
R.seed(8)
for s in (1, -1):
    tube([((s * .62, .07, -1.75), .07), ((s * .62, .10, 1.15), .08), ((s * .62, .72, 1.92), .09), ((s * .62, 1.30, 1.95), .09), ((s * .62, 1.62, 1.62), .08), ((s * .62, 1.44, 1.36), .05)], "wood", W * 1.7, n=4)
    hull([(s * x, y, z) for x in (.60, .72) for y, z in ((.42, -1.45), (.42, 1.10), (1.45, -1.62), (.92, -.6), (.86, .5), (1.12, 1.36))], "knot", W * 1.2, k=18, along=(0, 0, 1)); [beam((s * .62, .08, z), (s * .62, .46, z), .06, .06, .06, .06, "wood") for z in (-1.1, .6)]
    tube([((s * .66, 1.1, 1.30), .035), ((s * .82, 1.95, 1.42), .035), ((s * .82, 1.98, 1.72), .03)], "iron", W * 1.6, n=3); hull([(s * .82 + a, y, 1.72 + b) for y, r in ((1.86, .06), (1.80, .15), (1.48, .15), (1.42, .08)) for a, b in ((r, r), (-r, r), (r, -r), (-r, -r))], "lamp", W * 1.05, MATTE, k=20); hull([(s * .82 + a, y, 1.72 + b) for y, r in ((1.97, .03), (1.82, .19)) for a, b in ((r, r), (-r, r), (r, -r), (-r, -r))], "bronze", W * 1.1, METAL)
hull([(x, y, z) for x in (.62, -.62) for y, z in ((.40, -1.4), (.40, 1.1), (.54, -1.4), (.54, 1.1))], "wood", W * 1.3); hull([(x, y, z) for x in (.62, -.62) for y, z in ((.5, -1.42), (1.62, -1.66), (.5, -1.54), (1.62, -1.78))], "knot", W * 1.2, k=18)
for x, y, z, a, b, c, cell in ((.05, .86, -.75, .60, .42, .62, "coat"), (-.12, .78, .25, .55, .34, .55, "cloth"), (.18, 1.18, -.85, .42, .30, .45, "snow")): lump((x, y, z), (a, b, c), cell, 11, W * 1.1, wild=.08)
done("sled", .7, .6)
# a white elk in harness, runs along +z: high withers, long bearded throat, long nose, wide shovel antlers; hooves reach y 0, hips at 1.75
loft(rings([(-1.12, .16, .18, 0, 1.92), (-.95, .36, .40, 0, 1.86), (-.45, .42, .46, 0, 1.80), (.15, .42, .50, 0, 1.80), (.62, .40, .60, 0, 1.92), (.92, .26, .44, 0, 2.02)], 7, axis="z"), "coat", W * 1.04, k=14, along=(0, 0, 1))
loft([[(math.cos(T * (j + .5) / 6) * a, y + math.sin(T * (j + .5) / 6) * b * .75, z + -math.sin(T * (j + .5) / 6) * b * .55) for j in range(5)] for y, z, a, b in ((2.05, .70, .32, .62), (2.42, 1.15, .24, .46), (2.72, 1.45, .19, .34))], "coat", W * .94, caps=(False, False), k=14, along=(0, 1, 1)); hull([(.10, 2.30, 1.38), (-.10, 2.30, 1.38), (0, 1.62, 1.18), (.12, 2.0, 1.0), (-.12, 2.0, 1.0), (0, 2.3, 1.1)], "belly", W)      # neck, throat beard
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.15, 2.95, 1.36), (.18, 2.66, 1.38), (.17, 2.92, 1.66), (.16, 2.60, 1.70), (.12, 2.72, 2.12), (.13, 2.50, 2.10), (.10, 2.62, 2.28), (.10, 2.48, 2.24))], "coat", W * 1.05); hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.09, 2.64, 2.27), (.10, 2.50, 2.26), (.06, 2.60, 2.34), (.07, 2.50, 2.32))], "dark", W)
for s in (1, -1):
    hull([(s * (.17 + a), 2.80 + b, 1.66 + c) for a, b, c in ((0, .05, 0), (0, -.05, 0), (0, 0, .07), (0, 0, -.07), (.04, 0, 0))], "eye", W, GEM, k=30); hull([(s * x, y, z) for x, y, z in ((.14, 2.92, 1.36), (.18, 2.84, 1.46), (.46, 2.98, 1.26), (.30, 3.04, 1.36), (.28, 2.86, 1.30))], "belly", W * 1.1)
    tube([((s * .09, 2.94, 1.46), .06), ((s * .72, 3.32, 1.34), .07)], "horn", W * 1.1, n=3)                                                                                                                                                             # the shovel: a broad bent plate with six points
    hull([(s * x, y + d, z) for d in (0, .08) for x, y, z in ((.62, 3.24, 1.55), (.66, 3.28, 1.12), (1.10, 3.62, 1.62), (1.30, 3.80, 1.25), (1.12, 3.72, .86), (.86, 3.44, .84))], "horn", W * 1.2)
    for a, b in (((.70, 3.30, 1.52), (.72, 3.55, 1.95)), ((1.05, 3.60, 1.58), (1.22, 3.98, 1.88)), ((1.24, 3.76, 1.40), (1.58, 4.22, 1.48)), ((1.26, 3.80, 1.12), (1.60, 4.28, 1.02)), ((1.10, 3.72, .90), (1.32, 4.18, .62))): hull([V(s * a[0], *a[1:]) + V(q) for q in ((.09, 0, .06), (-.09, 0, .06), (0, 0, -.10))] + [(s * b[0], *b[1:])], "bone", W)
for a, z, y0, y1, w in (("cloth", .66, 1.28, 2.60, .46),): loft([[(math.cos(T * (j + .5) / 8) * w * k, 1.92 + math.sin(T * (j + .5) / 8) * .66 * k, z + d) for j in range(8)] for d, k in ((-.10, 1.0), (.10, 1.02))], a, W * 1.2, caps=(False, False), k=16)                      # the red harness
[lump((x, y, z), (.10, .11, .10), "gold", 6, W, METAL) for x, y, z in ((.36, 1.52, .74), (-.36, 1.52, .74))]; lump((0, 2.02, -1.22), (.10, .20, .12), "belly", 6)
shade(lambda p: .78 + .26 * min(1, max(0, (p[1] - 1.2) / 1.6))); done("elk", .9, .6)
loft(rings([(.18, .19, .26), (-.42, .13, .17, 0, .03), (-.80, .08, .10, 0, -.02)], 5), "coat", W, caps=(False, False), k=14, along=(0, 1, 0)); done("elk_thigh", .5, .6)
loft(rings([(.05, .08, .10), (-.74, .06, .07)], 4), "belly", W, k=14, caps=(False, False)); hull([(x, y, z) for x in (.08, -.08) for y, z in ((-.72, -.08), (-.72, .07), (-.94, -.10), (-.94, .15))], "dark", W); done("elk_shin", .5, .6)
# fur bands for a pair of feet: thick white fur round each ankle, a drop of blue ice in front; standing on y 0
for x in (.13, -.13):
    loft([[(x + math.cos(T * (j + .5) / 6) * r * (1 if j % 2 else .88), y, math.sin(T * (j + .5) / 6) * r * (1 if j % 2 else .88)) for j in range(6)] for y, r in ((.03, .20), (.18, .29), (.34, .16))], "snow", W * 1.05, caps=(False, False), k=20); hull([(x, .32, .24), (x + .07, .18, .24), (x - .07, .18, .24), (x, .18, .33)], "eye", W * 1.2, GEM)
done("band", .3, .75)
# her whistle, carved from a bone, along +z from her lips
tube([((0, 0, 0), .035), ((0, 0, .16), .05), ((0, .01, .34), .06), ((0, .03, .42), .035)], "bone", W * 1.1, n=6); [box(-.02, .02, .045, .065, z, z + .04, "dark") for z in (.14, .22)]; lump((0, -.09, .30), (.03, .05, .03), "eye", 6, W, GEM); done("whistle", .2, .7)
write(*sys.argv[1:3], "The Winterfang's solid things")
