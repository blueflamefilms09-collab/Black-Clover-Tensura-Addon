"""Models the solid things of the Stormcaller Regent's attacks in Blender: the storm crown, the arm of cloud (forearm, cuff, palm, two finger joints), five steps and the throne, the glass tree, kettledrum, bird cage, cloud horses and carriage, roof ridge with weathercock, kite with bows and key.
Unwraps them onto magic_kit_stormcaller.png, bakes the soft shade of joints into the corners' colours, saves kit.blend beside this file and writes StormcallerModels.java (drawn by Props.thing).
  <python with bpy> make_kit.py <StormcallerModels.java to write> <magic_kit_stormcaller.png>
The modelling helpers (hull, loft, skin ...) and the export are the Granite Warden's (granite_warden/kit/make_kit.py, read, not changed). Blocks, y up, the front looks along +z."""
import math, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.dont_write_bytecode = True
src = open(os.path.join(HERE, "../../granite_warden/kit/make_kit.py"), encoding="utf8").read(); a, b = src.index("# ================================================================== the lion"), src.index("# ------------------------------------------------------------------ into Blender")
exec(src[:a].replace("HERE = os.path.dirname(os.path.abspath(__file__)); ", ""))
G = 1.0
def tub(rows, cell, sides=5, **q): loft(path([(c, r, r) for c, r in rows], sides), cell, **q)
def face(f, uv, want, col=W, kind=MATTE):
    """one face whose outside looks along `want`"""
    f = [V(p) for p in f]; n = np.cross(f[2] - f[0], f[3] - f[1])
    if n @ V(want) < 0: f, uv, col = [f[i] for i in (1, 0, 3, 2)], [uv[i] for i in (1, 0, 3, 2)], (col if np.ndim(col[0]) == 0 else [col[i] for i in (1, 0, 3, 2)])
    quad(f, uv, col, kind)
def turned(n, rows, cell, rep=1, col=W, kind=MATTE, out=1, c=(0, 0, 0), v=None):
    """a turned piece of n sides through (radius, height) rows going up; the picture goes `rep` times round it"""
    x, y, w, h = AT[cell]
    for i, ((r0, y0), (r1, y1)) in enumerate(zip(rows, rows[1:])):
        v0, v1 = v[i] if v else (0, 1)
        for k in range(n):
            a0, a1 = T * k / n, T * (k + 1) / n; q = lambda a, r, yy: V(c) + V(math.sin(a) * r, yy, math.cos(a) * r); m = (a0 + a1) / 2; per = n / rep; u0 = (k % per) / per; u1 = u0 + 1 / per
            face([q(a0, r0, y0), q(a1, r0, y0), q(a1, r1, y1), q(a0, r1, y1)], [(x + .15 + (w - .3) * u, y + h - .15 - (h - .3) * z) for u, z in ((u0, v0), (u1, v0), (u1, v1), (u0, v1))], V(math.sin(m) * (y1 - y0), -(r1 - r0), math.cos(m) * (y1 - y0)) * out, col, kind)
def disc(n, r, yy, cell, up=1, col=W, kind=MATTE, c=(0, 0, 0)):
    x, y, w, h = AT[cell]; p = [V(c) + V(math.sin(T * k / n) * r, yy, math.cos(T * k / n) * r) for k in range(n)]; uv = [(x + w / 2 + math.sin(T * k / n) * (w / 2 - .3), y + h / 2 + math.cos(T * k / n) * (h / 2 - .3)) for k in range(n)]
    for i in range(n // 2 - 1): j = (i, i + 1, n - 2 - i, n - 1 - i); face([p[q] for q in j], [uv[q] for q in j], (0, up, 0), col, kind)
def gem(c, r, out, d, col=W):
    """a cut ruby that stands out of a side: a square to a point"""
    c, d = V(c), unit(V(d)); s = unit(np.cross(V(0, 1, 0), d)); u = np.cross(d, s); p = [c + s * r, c + u * r * 1.25, c - s * r, c - u * r * 1.25]; t = c + d * out; x, y, *_ = AT["ruby"]
    for i in range(4): a, b = p[i], p[(i + 1) % 4]; face([a, b, t, t], [(x + 1, y + 14), (x + 14, y + 14), (x + 6, y + 3), (x + 6, y + 3)], (a + b) / 2 - c + d * .3, W * (1.15, 1.0, .72, .85)[i], GEM)
def puffs(rows, cell, n=9, **q): [lump(c, r, cell, n, **q) for c, r in rows]

# ================================================================== the storm crown: 10 blocks wide; its spikes are lightning and drawn by the game
N = 24; RR = 5.0
turned(N, [(RR - .02, -.10), (RR + .13, -.02), (RR + .13, .12), (RR + .02, .18)], "gold", 12, W * 1.05, METAL); turned(N, [(RR + .02, .18), (RR + .20, 1.32)], "band", 12, W, METAL); turned(N, [(RR + .20, 1.32), (RR + .33, 1.40), (RR + .33, 1.52), (RR + .20, 1.58)], "gold", 12, W * 1.1, METAL)
turned(N, [(RR + .20, 1.58), (RR + .02, 1.55)], "gold", 12, W * 1.2, METAL); turned(N, [(RR - .16, -.10), (RR + .02, 1.55)], "inner", 12, W * .95, METAL, -1); turned(N, [(RR - .02, -.10), (RR - .16, -.10)], "gold", 12, W * .6, METAL, -1)
for k in range(8):
    a = T * k / 8; o, s = V(math.sin(a), 0, math.cos(a)), V(math.cos(a), 0, -math.sin(a)); P = lambda x, y, z: o * (RR + .14 + z) + s * x + V(0, y, 0)                 # a lily of gold carries each spike
    hull([P(*p) for x in (1, -1) for p in ((.62 * x, 1.50, -.10), (.55 * x, 1.50, .14), (.80 * x, 1.92, .05), (.40 * x, 1.86, .16))] + [P(0, 1.5, .2), P(0, 2.05, .2), P(0, 2.05, -.08)], "gold", W * 1.06, METAL)
    hull([P(*p) for p in ((-.30, 1.75, .02), (.30, 1.75, .02), (0, 1.72, .22), (0, 1.8, -.12), (0, 3.05, .10))], "gold", W * 1.18, METAL); gem(P(0, 1.62, .20), .24, .15, o)
    a += T / 16; o, s = V(math.sin(a), 0, math.cos(a)), V(math.cos(a), 0, -math.sin(a)); gem(o * (RR + .155) + V(0, .75, 0), .30, .20, o)
    hull([o * (RR + .20) + s * x + V(0, y, 0) for x, y in ((-.3, 1.52), (.3, 1.52), (0, 2.0))] + [o * RR + s * x + V(0, y, 0) for x, y in ((-.3, 1.52), (.3, 1.52), (0, 2.0))], "gold", W, METAL)
done("crown", .5, .6)
# ================================================================== the arm of cloud: the wrist is the origin, the fingers point up, the palm looks along +z, the thumb lies at -x
loft(path([((0, -5.2, -.05), .62, .60), ((0, -4.2, 0), .98, .92), ((.05, -3.1, .03), 1.02, .96), ((0, -2.1, 0), .90, .86), ((0, -1.2, 0), .72, .68), ((0, -.7, 0), .60, .56)], 9, .10), "cloud", tint=.03)
puffs([((.62, -3.5, .35), (.62, .55, .55)), ((-.60, -2.7, .30), (.55, .50, .55)), ((.40, -2.3, -.52), (.55, .5, .5)), ((-.52, -4.0, -.30), (.6, .6, .55)), ((.1, -3.4, .72), (.5, .5, .4)), ((-.05, -2.9, -.70), (.6, .55, .45))], "cloud", tint=.03); done("forearm", .8, .62)
turned(12, [(.70, -1.12), (.92, -1.02), (.92, -.90), (.80, -.84)], "gold", 4, W, METAL); turned(12, [(.80, -.84), (.86, -.30)], "band", 6, W, METAL); turned(12, [(.86, -.30), (1.02, -.24), (1.02, -.10), (.92, -.04), (.60, -.10)], "gold", 4, W * 1.1, METAL)
for k in range(4): a = T * (k + .5) / 4 * 1; a = (0, .5, 1, 1.5)[k] * math.pi; o = V(math.sin(a), 0, math.cos(a)); gem(o * .84 + V(0, -.57, 0), .20, .16, o)
done("cuff", .4, .65)
hull([(x, y, z) for x, y, z in ((-.52, -.15, .30), (.52, -.15, .30), (-.52, -.15, -.32), (.52, -.15, -.32), (-.80, .45, .26), (.78, .45, .30), (-.82, .5, -.30), (.80, .5, -.34), (-.88, 1.25, .24), (.86, 1.20, .24), (-.88, 1.25, -.30), (.86, 1.15, -.32), (-.6, 1.58, .16), (.55, 1.50, .16), (-.6, 1.58, -.26), (.55, 1.50, -.26), (0, 1.66, .15), (0, 1.66, -.28), (0, .6, .34), (0, .8, -.46))], "cloud", tint=.03)
puffs([((-.66, .38, .22), (.36, .42, .30)), ((.60, .42, .22), (.32, .44, .28)), ((-.55, 1.25, .22), (.30, .26, .20)), ((0, 1.32, .24), (.34, .26, .18)), ((.55, 1.22, .22), (.30, .26, .20)), ((-.2, .75, -.36), (.5, .5, .24)), ((.45, 1.1, -.30), (.36, .36, .22)), ((-.5, 1.2, -.30), (.36, .34, .22))], "cloud", 9, tint=.03); done("palm", .5, .66)
loft(path([((0, -.10, 0), .20, .20), ((0, .10, 0), .27, .27), ((0, .48, .02), .23, .24), ((0, .82, 0), .25, .25)], 6, .05), "cloud", W * 1.04, tint=.03); done("finger", .3, .75)
loft(path([((0, -.10, 0), .19, .19), ((0, .08, 0), .245, .245), ((0, .45, .02), .20, .21), ((0, .72, .02), .13, .14), ((0, .84, .02), .04, .04)], 6, .05), "cloud", W * 1.10, tint=.03); done("tip", .3, .75)
# ================================================================== five steps of cloud: broad slabs with a rolled edge and a flat pale top; each stands on the ground of the one before
def wide(r, n=18): return [V(math.sin(T * k / n), 0, math.cos(T * k / n)) * r * (1 + .10 * (min(1 / max(abs(math.sin(T * k / n)), abs(math.cos(T * k / n))), 1.42) - 1) / .42) for k in range(n)]
for i, r in enumerate((3.70, 3.18, 2.68, 2.22, 1.78)):
    n = 18; wob = [1 + .035 * math.sin(k * 2.4 + i) for k in range(n)]; A, B, C, D_ = (([p * s * w + V(0, y, 0) for p, w in zip(wide(r, n), wob)]) for s, y in ((.985, -.02), (1.03, .15), (1.0, .33), (.93, .43)))
    for lo_, hi_, tone in ((A, B, .92), (B, C, 1.0), (C, D_, 1.14)):
        for k in range(n):
            j = (k + 1) % n; f = [lo_[k], lo_[j], hi_[j], hi_[k]]; m = unit((f[0] + f[1]) * V(1, 0, 1)); x, y, w, h = AT["cloud"]; u = (k * 1.0 * 16 + i * 7) % 78; z = {.92: 60, 1.0: 40, 1.14: 20}[tone]; face(f, [(x + u, y + z + 14), (x + u + 17, y + z + 14), (x + u + 17, y + z), (x + u, y + z)], m + V(0, .4 if tone > 1 else 0, 0), W * tone)
    x, y, w, h = AT["pale"]
    for q in range(n // 2 - 1): j = (q, q + 1, n - 2 - q, n - 1 - q); face([D_[g] for g in j], [(x + 32 + D_[g][0] / r * 30, y + 24 + D_[g][2] / r * 22) for g in j], (0, 1, 0), W * 1.02)
    done(f"step{i}", .4, .8)
# ================================================================== the throne: towers of cloud for a back, gold arms and posts, red cushions, a red canopy with a gold hem; the seat is .62 high, the back edge lies at z -.75
puffs([((0, .30, -.05), (.98, .40, .80)), ((-.72, .35, -.45), (.55, .55, .5)), ((.72, .35, -.45), (.55, .55, .5)), ((0, 1.2, -.72), (.95, .95, .42)), ((-.72, 1.25, -.66), (.5, .7, .42)), ((.74, 1.15, -.66), (.5, .7, .42)), ((-.55, 2.15, -.74), (.55, .75, .42)), ((.52, 2.25, -.74), (.55, .7, .42)), ((0, 2.7, -.76), (.62, .75, .42)), ((-1.02, .75, -.6), (.36, .5, .36)), ((1.04, .7, -.6), (.36, .5, .36))], "cloud", 13, tint=.03)
part = 1; stone(-.60, .60, .46, .64, -.42, .56, "cushion", .06, col=W * 1.05); hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.48, .66, -.40), (.55, 1.0, -.38), (.55, 1.75, -.36), (.36, 2.10, -.36), (.45, .75, -.28), (.46, 1.7, -.25), (.2, 2.0, -.26))], "cushion", W * 1.05)
part = 2                                                                                  # arms: a post in front, a rail that rolls up at its end
for s in (1, -1):
    stone(s * .78 - .12, s * .78 + .12, .10, .98, .42, .66, "lacq", .03, kind=METAL); stone(s * .78 - .17, s * .78 + .17, .02, .16, .37, .71, "gold", .04, kind=METAL)
    loft(path([((s * .78, 1.04, -.55), .13, .08), ((s * .78, 1.03, .1), .14, .08), ((s * .78, 1.06, .55), .15, .09), ((s * .78, 1.16, .80), .16, .09), ((s * .78, 1.34, .84), .16, .08), ((s * .78, 1.42, .72), .15, .07), ((s * .78, 1.34, .62), .13, .05)], 4), "gold", W * 1.05, METAL); gem((s * .78, .60, .665), .09, .06, (0, 0, 1)); gem((s * .945, 1.24, .74), .08, .06, (s, 0, 0))
    loft(path([((s * .98, .0, -.62), .085, .085), ((s * .98, 1.8, -.62), .07, .07), ((s * .98, 3.42, -.62), .07, .07)], 6), "gold", W, METAL); lump((s * .98, 3.55, -.62), (.14, .16, .14), "gold", 9, kind=METAL)
loft(path([((-1.0, 3.40, -.60), .07, .07), ((0, 3.40, -.60), .07, .07), ((1.0, 3.40, -.60), .07, .07)], 4), "gold", W, METAL)
part = 3                                                                                  # the canopy: a tent of four fields from a gold bolt down to a hanging hem; it stands out over the head
top = V(0, 4.55, -.35); rim = [V(1.12, 3.62, .52), V(.40, 3.72, .74), V(-.40, 3.72, .74), V(-1.12, 3.62, .52), V(-1.12, 3.52, -.80), V(1.12, 3.52, -.80)]; x, y, w, h = AT["red"]; mid = [top + (p - top) * .52 + V(0, .16, 0) for p in rim]
for i in range(6):
    j = (i + 1) % 6; m = (rim[i] + rim[j]) / 2 - V(0, 3.2, -.2); u = 10 * i; [face([a, b, c, d], [(x + 1 + u % 40, y + v0), (x + 21 + u % 40, y + v0), (x + 19 + u % 40, y + v1), (x + 3 + u % 40, y + v1)], m, W * t) for a, b, c, d, v0, v1, t in ((rim[i], rim[j], mid[j], mid[i], 60, 30, 1.0), (mid[i], mid[j], top, top, 30, 4, 1.16))]
    lx, ly, lw, lh = AT["lining"]; face([rim[i], rim[j], top, top], [(lx + 2, ly + 30), (lx + 30, ly + 30), (lx + 16, ly + 2), (lx + 16, ly + 2)], -m, W * .8)
    if i != 4:
        a, b = rim[i], rim[j]; hx, hy, hw, hh = AT["hem"]; e = lambda p: p * V(1.03, 1, 1.03) - V(0, .30, 0); face([e(a), e(b), b, a], [(hx + .2, hy + 15.8), (hx + 31.8, hy + 15.8), (hx + 31.8, hy + .2), (hx + .2, hy + .2)], m * V(1, 0, 1), W * 1.05, LEAF)
part = 4; hull([(-.14, 4.45, -.35), (.14, 4.45, -.35), (0, 4.45, -.21), (0, 4.45, -.49), (.09, 4.75, -.35), (-.09, 4.75, -.35)], "gold", W * 1.1, METAL)      # a bolt for a finial
for q in ([(-.02, 5.35), (.14, 5.35), (.05, 5.05), (-.10, 5.05)], [(-.07, 5.10), (.15, 5.10), (-.02, 4.68), (-.06, 4.68)]): hull([(x, y, z) for x, y in q for z in (-.31, -.39)], "gold", W * 1.2, METAL)
done("throne", .6, .62)
# ================================================================== a tree of glass, as lightning leaves it in sand: a hollow-looking trunk, crooked arms that fork, a crust of melted sand
def twig(p, r0, r1, sides=5): n = len(p); tub([(q, r0 + (r1 - r0) * i / (n - 1)) for i, q in enumerate(p)], "glass", sides, kind=GEM, tint=.12)
twig([(0, -.05, 0), (.07, .45, .03), (-.04, .95, -.02), (.05, 1.45, .04), (-.02, 1.95, .0), (.08, 2.45, .03)], .23, .03, 6)
for p, r in (([(.05, .62, .02), (.34, .92, .12), (.62, 1.08, .10), (.80, 1.48, .20)], .12), ([(-.03, .85, 0), (-.36, 1.12, -.10), (-.55, 1.50, -.22), (-.88, 1.72, -.20)], .12), ([(0, 1.08, 0), (.05, 1.30, -.36), (.22, 1.66, -.55), (.18, 2.02, -.80)], .10), ([(.03, 1.30, 0), (-.05, 1.50, .32), (-.26, 1.86, .50), (-.22, 2.2, .66)], .09), ([(.60, 1.08, .10), (.88, 1.10, -.05), (1.12, 1.32, -.10)], .06), ([(-.54, 1.48, -.2), (-.52, 1.84, -.30), (-.66, 2.10, -.36)], .06), ([(.03, 1.6, .02), (.30, 1.92, .06), (.36, 2.25, .0)], .07)): twig(p, r, .015, 4)
done("glass", .35, .7)
for i in range(9): a = T * i / 9; p = V(math.sin(a), 0, math.cos(a)); lump(p * (.50 + .16 * (i % 3)), (.26, .10 + .05 * (i % 2), .24), "sand", 8, col=W * 1.05)
done("crust", .2, .8)
hull([(-.10, 0, -.05), (.12, 0, -.04), (0, 0, .09), (.02, .46, .0), (.10, .25, .05)], "glass", kind=GEM); done("splinter", .1, 1)
# ================================================================== the kettledrum: the skin looks up; r .66, .9 high, its foot at the origin
turned(12, [(.10, 0), (.40, .14), (.58, .40), (.66, .74)], "lacq", 3, W * 1.25, METAL, v=((0, .2), (.2, .5), (.5, 1))); turned(12, [(.66, .74), (.73, .77), (.73, .88), (.66, .92)], "gold", 3, W * 1.1, METAL); disc(12, .665, .92, "drum", 1, W * 1.03); disc(12, .10, 0, "gold", -1, W * .6)
for k in range(6):                                                                         # red cords laced in points from the rim to a ring low on the bowl
    for s in (0, 1): a0, a1 = T * (k + .5 * s) / 6, T * (k + .5 * s + .5) / 6; a0, a1 = (a0, a1) if s else (a1, a0); p = lambda a, r, y, d: V(math.sin(a + d) * r, y, math.cos(a + d) * r); f = [p(a0, .46, .18, -.06), p(a0, .46, .18, .06), p(a1, .71, .76, .035), p(a1, .71, .76, -.035)]; x, y, w, h = AT["rope"]; face(f, [(x + 2, y + 12), (x + 2, y + 2), (x + 34, y + 2), (x + 34, y + 12)], (f[0] + f[2]) * V(1, 0, 1), W * 1.1)
for k in range(6): a = T * k / 6; lump((math.sin(a) * .74, .80, math.cos(a) * .74), (.07, .09, .07), "gold", 7, col=W * 1.15, kind=METAL)
done("drum", .3, .7)
# ================================================================== the bird cage: one bar (it lies in the plane of +z), its rings, the roof with the ring to hang it, the door, the swing. 1.65 wide to each side, 4.6 high
loft(path([((0, 4.02, .16), .040, .040), ((0, 3.92, .52), .042, .042), ((0, 3.62, 1.02), .044, .044), ((0, 3.12, 1.44), .046, .046), ((0, 2.45, 1.62), .046, .046), ((0, 1.2, 1.64), .046, .046), ((0, .14, 1.60), .046, .046)], 4), "gold", W * 1.1, METAL); done("bar", .1, .9)
def hoopy(r, y0, y1, t, cell="gold", n=20): turned(n, [(r, y0), (r + t, (y0 + y1) / 2), (r, y1)], cell, 5, W * 1.05, METAL); turned(n, [(r - t * .8, y0), (r - t * .8, y1)], "inner", 5, W, METAL, -1)
turned(20, [(1.52, 0), (1.80, .03), (1.80, .13), (1.66, .16), (1.68, .40), (1.74, .43), (1.74, .50), (1.58, .52)], "gold", 5, W, METAL); done("foot", .2, .75); hoopy(1.61, 2.38, 2.52, .07); done("belt", .1, .9)
turned(8, [(.05, 4.62), (.13, 4.50), (.10, 4.36), (.34, 4.14), (.42, 3.98), (.36, 3.86), (.05, 3.90)][::-1], "gold", 2, W * 1.05, METAL, 1)
tub([(V(math.sin(T * i / 9) * .24, 4.86 - math.cos(T * i / 9) * .24, 0), .045) for i in range(10)], "gold", 4, kind=METAL); done("roof", .3, .7)
for p in ([(-.40, .52, 0), (-.40, 1.75, 0)], [(.40, .52, 0), (.40, 1.75, 0)], [(0, .52, 0), (0, 2.0, 0)], [(-.42, .54, 0), (.42, .54, 0)], [(-.42, 1.15, 0), (.42, 1.15, 0)], [(-.40, 1.72, 0), (-.22, 1.96, 0), (0, 2.04, 0), (.22, 1.96, 0), (.40, 1.72, 0)]): tub([(q, .036) for q in p], "gold", 4, kind=METAL, col=W * 1.1)
gem((.0, 1.15, .05), .09, .06, (0, 0, 1)); done("door", .1, .9)
for s in (1, -1): tub([((s * .42, 0, 0), .018), ((s * .10, 1.3, 0), .018)], "gold", 4, kind=METAL)
tub([((-.52, 0, 0), .045), ((.52, 0, 0), .045)], "wood", 5); [lump((s * .55, 0, 0), (.07, .07, .07), "gold", 7, kind=METAL) for s in (1, -1)]; done("swing", .1, .9)
# ================================================================== a horse of cloud, looking along +z: trunk (its middle 1.15 over the ground is the origin), neck with head (origin = where it leaves the breast), upper and lower leg (origin = the joint)
loft(path([((0, .12, -.98), .20, .24), ((0, .10, -.78), .36, .40), ((0, .02, -.40), .38, .41), ((0, -.05, .05), .36, .39), ((0, .02, .45), .37, .44), ((0, .10, .74), .28, .36), ((0, .16, .88), .12, .16)], 8, .05), "horse", tint=.03)
part = 1; turned(8, [(.40, -.07), (.40, .07)], "red", 1, W * 1.1); g = Q[-8:]; del Q[-8:]; [quad([V(p[0], p[2] * 1.10 + .01, p[1] + .16) for p in f][::-1], uv[::-1], c, k) for f, uv, c, _, k in g]
tub([(V(math.sin(T * i / 8) * .40, .16 + math.cos(T * i / 8) * .42, .60 - .16 * math.cos(T * i / 8)), .065) for i in range(9)], "gold", 4, kind=METAL); part = 0; done("horse", .4, .7)
loft(path([((0, -.18, -.10), .25, .36), ((0, .22, .10), .20, .30), ((0, .60, .30), .165, .22), ((0, .86, .42), .15, .19)], 7, .04), "horse", tint=.03)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.13, 1.02, .36), (.15, .82, .36), (.17, .90, .58), (.15, .70, .62), (.10, .82, .86), (.10, .60, .92), (.11, .74, 1.02), (.09, .56, 1.04), (.06, 1.06, .50))], "horse", W * 1.08, tint=.03)
both([(.04, 1.02, .36), (.14, 1.00, .36), (.10, 1.02, .44), (.11, 1.30, .36)], "horse", W * 1.1); both([(.13, .86, .60), (.185, .90, .66), (.18, .84, .72), (.14, .82, .66), (.13, .92, .68)], "eye", W * 1.2, GEM, k=40)
part = 1; hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.125, .86, .80), (.125, .56, .88), (.125, .88, .85), (.125, .55, .94))], "gold", kind=METAL); done("neck", .4, .7)
loft(path([((0, .16, 0), .16, .22), ((0, -.10, 0), .155, .21), ((0, -.38, .02), .095, .12), ((0, -.55, 0), .085, .10)], 6, .03), "horse", tint=.03); done("thigh", .3, .75)
loft(path([((0, .06, 0), .08, .095), ((0, -.25, -.01), .058, .065), ((0, -.46, 0), .062, .07), ((0, -.52, .02), .10, .12), ((0, -.62, .03), .11, .13)], 6), "horse", W * 1.12, tint=.03); done("shin", .2, .85)
# ================================================================== the carriage: an open tub of red lacquer on gold wheels, floor .62 high; it looks along +z, open to the back. The wheel stands on its edge, its axle along x, the origin in its middle
def prof(z, w, h, y0): return [V(-w, y0, z), V(-w * 1.10, y0 + h, z), V(-w * 1.10 + .07, y0 + h, z), V(-w + .07, y0 + .05, z)]
S_ = [(-.72, .52, .34, .62), (-.35, .56, .44, .60), (.15, .58, .62, .58), (.55, .52, .86, .60)]
for s in (1, -1):
    for (z0, w0, h0, b0), (z1, w1, h1, b1) in zip(S_, S_[1:]):
        o = [V(s * w0, b0, z0), V(s * w1, b1, z1), V(s * w1 * 1.12, b1 + h1, z1), V(s * w0 * 1.12, b0 + h0, z0)]; x, y, w, h = AT["red"]; uv = [(x + 4 + z0 * 14 + 12, y + 60), (x + 4 + z1 * 14 + 12, y + 60), (x + 4 + z1 * 14 + 12, y + 60 - h1 * 32), (x + 4 + z0 * 14 + 12, y + 60 - h0 * 32)]
        face(o, uv, (s, 0, 0), W * 1.08); i_ = [p - V(s * .06, 0, 0) for p in o]; face(i_, skin(i_, V(1, 0, 0), "cushion"), (-s, 0, 0), W * .8)
    tub([(V(s * (w * 1.12 - .03), b + h, z), .05) for z, w, h, b in S_] + [(V(s * .56, 1.62, .66), .05), (V(s * .56, 1.66, .78), .03)], "gold", 5, kind=METAL); tub([(V(s * (w - .01), b + .02, z), .045) for z, w, h, b in S_], "gold", 5, kind=METAL)
fr = [V(s * x, y, .55) for s, x, y in ((-1, .52, .60), (1, .52, .60), (1, .585, 1.46), (-1, .585, 1.46))]; bend = lambda p, k: p + V(0, 0, k); m0, m1 = (fr[0] + fr[1]) / 2 + V(0, 0, .16), (fr[2] + fr[3]) / 2 + V(0, .05, .20); x, y, w, h = AT["lacq"]
for q, u0, u1 in (([fr[0], m0, m1, fr[3]], 0, 31.8), ([m0, fr[1], fr[2], m1], .2, 32)): face(q, [(x + u0, y + 47.8), (x + u1, y + 47.8), (x + u1, y + .2), (x + u0, y + .2)], (0, 0, 1), W * 1.3, METAL); i_ = [p - V(0, 0, .06) for p in q]; face(i_, skin(i_, V(0, 0, -1), "cushion"), (0, 0, -1), W * .8)
tub([(fr[3], .05), (m1, .055), (fr[2], .05)], "gold", 5, kind=METAL); gem(V(0, 1.18, .74), .13, .09, (0, 0, 1))
stone(-.52, .52, .52, .60, -.72, .58, "wood", .03); tub([((-.86, .55, -.15), .05), ((.86, .55, -.15), .05)], "gold", 5, kind=METAL); tub([((0, .56, .6), .05), ((0, .74, 1.3), .045), ((0, .95, 2.35), .04)], "gold", 5, kind=METAL); tub([((-.55, .95, 2.1), .04), ((.55, .95, 2.1), .04)], "gold", 5, kind=METAL); done("carriage", .4, .7)
def wheel():
    n = 14; x, y, w, h = AT["wheel"]; R0, R1, hw = .66, .55, .045; p = lambda a, r, xx: V(xx, math.cos(a) * r, math.sin(a) * r); uv = lambda q: (x + 32 + q[2] / R0 * 31.4, y + 32 - q[1] / R0 * 31.4)
    for k in range(n):
        a0, a1 = T * k / n, T * (k + 1) / n; m = p((a0 + a1) / 2, 1, 0); f = [p(a0, R0, -hw), p(a0, R0, hw), p(a1, R0, hw), p(a1, R0, -hw)]; face(f, skin(f, m, "gold"), m, W * 1.1, METAL); f = [p(a0, R1, -hw), p(a0, R1, hw), p(a1, R1, hw), p(a1, R1, -hw)]; face(f, skin(f, m, "comb"), -m, W * .8)
        for s in (1, -1): f = [p(a0, R1, s * hw), p(a1, R1, s * hw), p(a1, R0, s * hw), p(a0, R0, s * hw)]; face(f, [uv(q) for q in f], (s, 0, 0))
    for k in range(4):
        a = math.pi * k / 4; d, e = p(a, 1, 0), p(a + math.pi / 2, 1, 0); hull([d * t * R1 + e * s * .035 + V(xx, 0, 0) for t in (1, -1) for s in (1, -1) for xx in (.022, -.022)], "gold", W * 1.1, METAL)
    lump((0, 0, 0), (.10, .12, .12), "gold", 10, kind=METAL)
wheel(); done("wheel", .1, .9)
# ================================================================== the roof ridge (it runs along x), the rod with its four letters, and the golden cock: its feet stand on the origin, it looks along +z
L_ = 1.75; H_ = 1.02; D0 = 1.08; x, y, w, h = AT["slate"]
for s in (1, -1):
    for i in range(3):
        for j in range(2):
            u0, u1, v0, v1 = -L_ + 2 * L_ * i / 3, -L_ + 2 * L_ * (i + 1) / 3, j / 2, (j + 1) / 2; sag = lambda u: -.10 * (1 - (u / L_) ** 2); P = lambda u, v: V(u, H_ * v + sag(u) * v, s * D0 * (1 - v) + s * .04); f = [P(u0, v0), P(u1, v0), P(u1, v1), P(u0, v1)]; face(f, [(x + .2 + (i % 2) * 28 + 28 * ((f[k][0] - u0) / (u1 - u0)), y + 47.8 - 47.6 * (.5 * j + .5 * (k > 1))) for k in range(4)], (0, 1, s), W * 1.08)
    f = [V(-L_, 0, s * D0), V(L_, 0, s * D0), V(L_, -.12, s * (D0 - .03)), V(-L_, -.12, s * (D0 - .03))]; face(f, skin(f, V(0, 0, 1), "wood"), (0, 0, s))
    f = [V(s * (L_ - .06), 0, -D0), V(s * (L_ - .06), 0, D0), V(s * (L_ - .06), H_, .02), V(s * (L_ - .06), H_, -.02)]; face(f, skin(f, V(1, 0, 0), "wood"), (s, 0, 0), W * .9)
    for q in (1, -1): hull([(s * (L_ + a), yy + b, q * zz) for a in (-.08, .05) for yy, zz in ((-.10, D0 + .05), (H_ + .05, 0)) for b in (0, .16)], "wood", W * 1.2)
for i in range(7): u = -L_ + .12 + i * (2 * L_ - .24) / 6; c = -.10 * (1 - (u / L_) ** 2); hull([(u + a, H_ + c + b, z) for a in (-.27, .27) for b, z in ((-.10, .17), (-.10, -.17), (.07, .09), (.07, -.09))], "slate", W * (1.25 + .12 * (i % 2)))
done("ridge", .3, .75)
tub([((0, 0, 0), .06), ((0, 1.2, 0), .05), ((0, 2.35, 0), .035)], "iron", 6, kind=METAL); lump((0, .28, 0), (.17, .17, .17), "gold", 14, kind=METAL); lump((0, 1.52, 0), (.12, .12, .12), "gold", 12, kind=METAL)
for i, (dx, dz) in enumerate(((0, 1), (1, 0), (0, -1), (-1, 0))):
    d = V(dx, 0, dz); tub([(d * .05 + V(0, .92, 0), .028), (d * .86 + V(0, .92, 0), .028)], "iron", 4, kind=METAL); c = d * 1.05 + V(0, .92, 0); s = V(-dz, 0, dx) if i % 2 else V(1, 0, 0); X_, Y_, *_ = AT["letters"]; n = np.cross(s, V(0, 1, 0))
    n = V(0, 0, 1) if i % 2 == 0 else V(0, 0, 1); s = V(1, 0, 0); e = .20; o = [c + s * a + V(0, b, 0) for a, b in ((-e, -e), (e, -e), (e, e), (-e, e))]
    for z in (1, -1): f = [p + n * z * .035 for p in o]; f = f if z > 0 else [f[k] for k in (1, 0, 3, 2)]; quad(f, [(X_ + 12 * i + a, Y_ + b) for a, b in ((.2, 11.8), (11.8, 11.8), (11.8, .2), (.2, .2))], W * 1.1, METAL)
    for a, b in ((0, 1), (1, 2), (2, 3), (3, 0)): f = [o[a] + n * .035, o[a] - n * .035, o[b] - n * .035, o[b] + n * .035]; face(f, skin(f, V(0, 1, 0), "gold"), (o[a] + o[b]) / 2 - c, W * .9, METAL)
done("rod", .2, .85)
loft(path([((0, .62, -.52), .05, .06), ((0, .52, -.38), .19, .22), ((0, .46, -.08), .27, .29), ((0, .56, .22), .26, .29), ((0, .82, .40), .18, .21), ((0, 1.10, .44), .125, .15), ((0, 1.30, .47), .135, .15), ((0, 1.44, .46), .06, .07)], 8), "breast", W * 1.05, METAL)
hull([(0, 1.30, .60), (.05, 1.24, .58), (-.05, 1.24, .58), (0, 1.22, .84), (0, 1.17, .60)], "gold", W * 1.2, METAL); both([(.10, 1.31, .53), (.145, 1.34, .55), (.14, 1.28, .57), (.10, 1.33, .59)], "ink" if "ink" in AT else "iron", W * .5)
for z, h_, l in ((.62, 1.52, .10), (.54, 1.70, .12), (.43, 1.72, .12), (.33, 1.60, .10)): hull([(s * .03, y, zz) for s in (1, -1) for y, zz in ((1.36, z - l * .8), (1.36, z + l * .6), (h_, z - .10), (h_ - .10, z + .02))], "comb", W * 1.25)
both([(.01, 1.16, .60), (.07, 1.14, .57), (.05, .94, .62), (.02, .97, .55), (.03, 1.1, .66)], "comb", W * 1.2)
for s in (1, -1): hull([(s * x, y, z) for x, y, z in ((.24, .70, .22), (.31, .52, .10), (.33, .56, -.18), (.28, .74, -.10), (.30, .46, -.38), (.24, .64, -.46), (.34, .62, -.02))], "plume", W * 1.12, METAL); tub([((s * .10, .24, 0), .055), ((s * .10, .06, .02), .03), ((s * .10, 0, .04), .035)], "gold", 4, kind=METAL); hull([(s * .10 + a, y, z) for a, y, z in ((-.08, 0, .2), (.08, 0, .2), (0, 0, -.1), (0, .05, .05), (0, 0, .26))], "gold", W, METAL)
part = 1                                                                                  # the tail: seven sickles that rise and fall back
for i, (a, reach, hi, w_) in enumerate(((0, .62, 1.62, .11), (.16, .80, 1.46, .11), (-.16, .80, 1.46, .11), (.30, .92, 1.20, .10), (-.30, .92, 1.20, .10), (.42, .92, .90, .09), (-.42, .92, .90, .09))):
    pts = [V(math.sin(a) * .5 * t, .60 + (hi - .60) * math.sin(min(1, t * 1.35) * math.pi / 2) - .42 * max(0, t - .60) ** 1.5 * 2.4, -.42 - reach * t) for t in (0, .28, .55, .80, 1)]; loft(path([(p, .028, ww) for p, ww in zip(pts, (w_ * .7, w_ * 1.2, w_ * 1.3, w_, .02))], 4), "plume", W * (1.15 - .06 * (i // 2)), METAL)
done("cock", .3, .72)
# ================================================================== the kite (its face looks along +z, the string leaves from the origin, 2.2 high), a bow of its tail, and the brass key
x, y, w, h = AT["kite"]; K = lambda a, b: V(a, b, .20 * (1 - (abs(a) / .95) ** 1.5) - .05); PT = dict(t=(0, 1.0), l=(-.92, .30), r=(.92, .30), b=(0, -1.25), c=(0, .30), ml=(-.48, .30), mr=(.48, .30)); uvk = lambda p: (x + 32 + p[0] / .95 * 31.6, y + .3 + (1.0 - p[1]) / 2.25 * 63.4)
for q in ("tlml", ):
    for a, b, c_ in (("t", "l", "ml"), ("t", "ml", "c"), ("t", "c", "mr"), ("t", "mr", "r"), ("b", "ml", "l"), ("b", "c", "ml"), ("b", "mr", "c"), ("b", "r", "mr")): f = [K(*PT[k]) for k in (a, b, c_, c_)]; uv = [uvk(PT[k]) for k in (a, b, c_, c_)]; face(f, uv, (0, 0, 1), W * 1.12); face([p - V(0, 0, .02) for p in f], [skin([p], V(0, 0, 1), "lining")[0] if False else (AT["lining"][0] + 32 + p[0] * 30, AT["lining"][1] + 14 - p[1] * 11) for p in f], (0, 0, -1), W * 1.7)
tub([(K(0, 1.06) - V(0, 0, .05), .03), (K(0, .3) - V(0, 0, .05), .03), (K(0, -1.3) - V(0, 0, .05), .03)], "wood", 4); tub([(K(a, .30) - V(0, 0, .05), .03) for a in (-.96, -.48, 0, .48, .96)], "wood", 4)
E_ = [PT["t"], PT["l"], PT["b"], PT["r"]]
for a, b in zip(E_, E_[1:] + E_[:1]): tub([(K(*a), .032), (K((a[0] + b[0]) / 2, (a[1] + b[1]) / 2), .032), (K(*b), .032)], "gold", 4, kind=METAL, col=W * 1.1)
done("kite", .1, .95)
for s in (1, -1): hull([(s * .02, .06, .03), (s * .02, -.06, .03), (s * .02, .06, -.03), (s * .02, -.06, -.03), (s * .30, .17, .05), (s * .30, -.15, .05), (s * .30, .17, -.05), (s * .30, -.15, -.05), (s * .22, 0, .08)], "red", W * 1.25)
lump((0, 0, 0), (.07, .08, .07), "gold", 8, kind=METAL); done("bow", .1, .9)
tub([(V(math.sin(T * i / 8) * .20, .12 - math.cos(T * i / 8) * .17, 0), .045) for i in range(9)], "gold", 5, kind=METAL); tub([((0, -.05, 0), .048), ((0, -.86, 0), .045)], "gold", 6, kind=METAL); [lump((0, yy, 0), (.09, .05, .09), "gold", 8, kind=METAL) for yy in (-.12, -.30)]
for y0, y1, r in ((-.60, -.68, .24), (-.72, -.78, .15), (-.80, -.88, .27)): stone(.02, r, y1, y0, -.03, .03, "gold", .012, kind=METAL)
done("key", .1, .85)
tail = src[b:].replace("GraniteModels {", "StormcallerModels {").replace("GraniteModels()", "StormcallerModels()").replace("Granite Warden", "Stormcaller Regent").replace("granite_warden", "stormcaller_regent"); exec(tail)
