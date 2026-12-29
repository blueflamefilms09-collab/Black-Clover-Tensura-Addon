"""Ragnarok Hunt and Spectral Fenrir Lunge, second version of the great grey wolf: Fenrir himself, huge. White-blue fur in thick locks, a night-blue mask with a scar of light, long fangs; for the lunge also his chest with its
mane and his forelegs (what is behind them is spirit fire, drawn in code). Modelled in Blender: unwraps onto the sheet of the kit, bakes the shade of the joints, saves fenrirb_kit_fix3.blend beside this file and writes FenrirBModels3.java.
  <python with bpy> fenrirb_fix3.py <FenrirBModels3.java to write> <magic_kit_fenrirb.png, only read>
Blocks, y up, it looks along +z; the middle of the skull is the origin, the jaw hangs from (0, -.27, .22). Helpers and bake are read from fenrirb_make_kit.py and fenrirb_fix2.py, which are not changed."""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, HERE)
FIX2 = open(os.path.join(HERE, "fenrirb_fix2.py"), encoding="utf8").read().replace("paint(sys.argv[2])\n", "\n"); exec(FIX2[FIX2.index("import fenrirb_paint_kit"):FIX2.index("# ------------------------------------------------------------------ the head in one skin")])
R = np.random.RandomState(31); ICE_ = V(.55, .92, 1.25); COOL = V(.80, .90, 1.12)
lk = lambda b, d, l, w, bend=(0, 0, 0), cell="furw", col=W, up=(0, 1, 0), tip=1.12: plume(b, d, l, w, bend, cell, col, up, tip)
def two(b, d, l, w, bend=(0, 0, 0), cell="furw", col=W, up=(0, 1, 0), tip=1.12): [lk((s * b[0], b[1], b[2]), (s * d[0], d[1], d[2]), l, w, (s * bend[0], bend[1], bend[2]), cell, col, (s * up[0], up[1], up[2]), tip) for s in (1, -1)]
def skins(rows, cells, cols):
    """one skin over cross sections: z, top and its half width, cheek and its half width, lower edge and its half width"""
    ring = [[V(-tw, t, z), V(tw, t, z), V(mw, m, z), V(bw, b, z), V(-bw, b, z), V(-mw, m, z)] for z, t, tw, m, mw, b, bw in rows]
    for i in range(len(rows) - 1):
        for j in range(6):
            k = (j + 1) % 6; f = [ring[i][j], ring[i][k], ring[i + 1][k], ring[i + 1][j]]; mid = (rows[i][0] + rows[i + 1][0]) / 2; f, _ = outward(f, f, (0, (rows[i][1] + rows[i][5]) / 2, mid)); c = cells(j, mid)
            if c: quad(f, skin(f, unit(np.cross(f[2] - f[0], f[3] - f[1])), c, 26), cols(j, mid))
    return ring
# ------------------------------------------------------------------ the head
S = ((-.80, .42, .22, .04, .44, -.36, .26), (-.32, .70, .30, .12, .64, -.42, .36), (.12, .67, .28, .08, .67, -.38, .40), (.46, .50, .20, .04, .50, -.28, .34), (.74, .31, .14, .03, .33, -.24, .27), (1.25, .245, .12, .0, .26, -.235, .21), (1.70, .20, .11, .02, .205, -.215, .16), (1.84, .11, .07, .0, .12, -.15, .10))
ring = skins(S, lambda j, z: None if j == 3 and .1 < z < 1.7 else "furn" if j == 0 or j in (1, 5) and .3 < z < .8 else "furw", lambda j, z: W * (1.35 if j == 0 else 1.0) if j != 0 or z < .3 else W * 1.5)
plate([ring[-1][q] for q in (0, 1, 3, 4)], "ink", W * 1.6)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.09, .23, 1.66), (.125, .10, 1.70), (.05, -.03, 1.89), (.105, .10, 1.91), (.08, .215, 1.87))], "ink", W * 2.6)
both([(.05, .45, .76), (.10, .32, .87), (.54, .54, .46), (.66, .62, .20), (.50, .78, .06), (.16, .70, .40), (.46, .42, .54)], "furn", W * 1.15, k=26)                          # the brow
both([(.63, .12, .04), (.72, -.02, .16), (.52, .02, .52), (.44, -.12, .58), (.56, -.26, .20), (.52, -.10, -.10)], "furw", W * .98, k=26)                                      # cheekbone
for s in (1, -1):
    plate([(s * .235, .10, .800), (s * .53, .20, .520), (s * .53, .44, .49), (s * .20, .35, .790)], "ink", W * 1.0); plate([(s * .262, .165, .812), (s * .48, .245, .592), (s * .49, .365, .567), (s * .262, .290, .805)], "eyec", W * 1.2, GEM)
    plate([(s * .13, .255, 1.24), (s * .17, .262, 1.18), (s * .305, .52, .56), (s * .255, .53, .60)], "light", V(.45, .92, 1), kind=GLOW)                                         # a line of light runs up his nose over each eye
    plate([(s * .255, .55, .59), (s * .305, .54, .55), (s * .22, .80, .02), (s * .17, .80, .04)], "light", V(.45, .92, 1), kind=GLOW)
    # ears: tall, open to the front; the left one is torn
    top = 1.62 if s < 0 else 1.40
    hull([(s * x, y, z) for x, y, z in ((.12, .62, .06), (.60, .46, -.04), (.52, top, -.22), (.18, .60, -.36), (.60, .44, -.32))] + ([(.40, 1.36, -.14)] if s > 0 else []), "furn", W * 1.4, axis=((s * .4, .45, 0), (s * .12, 1, -.15), 1.1)); plate([(s * .20, .70, .080), (s * .54, .59, .0), (s * .50, top - .20, -.145), (s * .49, top - .20, -.145)], "pink", W * .8)
    lk((s * .22, .62, .10), (s * .3, 1, .1), .55, .10, (0, .1, -.2), up=(0, 0, 1)); lk((s * .40, .60, .08), (s * .4, 1, .1), .42, .09, (0, .1, -.2), up=(0, 0, 1))
plate([(-.38, -.345, .12), (.38, -.345, .12), (.28, -.225, .74), (-.28, -.225, .74)], "pink", W * .4, (0, .3, .4)); plate([(-.28, -.225, .74), (.28, -.225, .74), (.16, -.20, 1.70), (-.16, -.20, 1.70)], "pink", W * .5, (0, .3, 1.2))
for s in (1, -1): fang((s * .155, -.20, 1.60), -.52, .070, -.12); fang((s * .06, -.20, 1.73), -.16, .036, 0, 0, 1); [fang((s * x, -.21, z), -l, .05, 0, 0, 1) for x, z, l in ((.185, 1.34, .19), (.21, 1.10, .24), (.23, .88, .18))]
for y, l, w, z in ((.34, .95, .22, -.02), (-.02, 1.10, .24, .02), (-.30, .95, .22, .06)): two((.60, y, z), (.62, -.12 if y < 0 else .10, -1), l, w, (-.10, -.10, -.1), up=(1, 0, 0))      # the ruff of the cheeks
for i in range(11): a = pi / 2 + T * i / 11; o = V(cos(a), sin(a), 0); lk(o * V(.46, .44, 0) + V(0, .06, -.34), o * .80 + V(0, .02, -1), 1.15 + .25 * (i % 2), .30, o * -.15 + V(0, -.02, -.2), "furn" if sin(a) > .85 else "furw", W * (1.3 if sin(a) > .85 else 1.), o)
for i in range(9): a = pi / 2 + T * (i + .5) / 9; o = V(cos(a), sin(a), 0); lk(o * V(.34, .34, 0) + V(0, .04, -.66), o * .60 + V(0, 0, -1), 1.6 + .3 * R.rand(), .38, o * -.12 + V(0, .04, -.2), "furw", COOL, o)
for i in range(5): a = pi / 2 + T * i / 5; o = V(cos(a), sin(a), 0); lk(o * V(.18, .18, 0) + V(0, .02, -.80), o * .25 + V(0, 0, -1), 1.9, .42, V(0, .05, -.1), "furn", W * 1.3, o)
done("hunter_head", .5, .5)
# ------------------------------------------------------------------ the jaw
J = ((-.16, .02, .38, -.27, .30), (.36, .0, .30, -.25, .21), (.98, -.01, .20, -.19, .14), (1.38, .01, .14, -.13, .09)); ring = [[V(-w, t, z), V(w, t, z), V(bw, b, z), V(-bw, b, z)] for z, t, w, b, bw in J]
for i in range(3):
    for j in range(4): k = (j + 1) % 4; f = [ring[i][j], ring[i][k], ring[i + 1][k], ring[i + 1][j]]; f, _ = outward(f, f, (0, -.1, (J[i][0] + J[i + 1][0]) / 2)); quad(f, skin(f, unit(np.cross(f[2] - f[0], f[3] - f[1])), "pink" if j == 0 else "furw", 26), W * (.6 if j == 0 else 1. if j != 2 else .85))
plate(ring[-1], "furw", W, (0, 0, 0)); hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.15, .0, .2), (.12, .08, .75), (.05, .06, 1.12), (.12, -.01, 1.0))], "pink", W * 1.3)
for s in (1, -1): fang((s * .105, .0, 1.29), .40, .060, -.08); [fang((s * x, -.005, z), l, .044, 0, 0, 1) for x, z, l in ((.16, 1.02, .16), (.195, .80, .18), (.23, .56, .15))]
for x, z, l in ((-.18, .1, .7), (.18, .1, .7), (0, .5, .75), (-.10, .82, .45), (.10, .82, .45)): lk((x, -.20, z), (x * .8, -.9, -.65), l, .16, (0, .05, -.25), up=(0, -.4, 1))
done("hunter_jaw", .3, .6)
# ------------------------------------------------------------------ the chest of the ghost: the neck stands at its front, its back is open and frayed. The middle of the chest is the origin, the skull sits at (0, .92, 1.20)
C = ((-1.25, .52, .16, .10, .34, -.34, .16), (-.70, .70, .26, .16, .58, -.62, .28), (-.05, .78, .30, .14, .72, -.80, .34), (.45, .88, .28, .20, .64, -.70, .30), (.85, 1.10, .24, .52, .50, -.28, .26), (1.10, 1.20, .20, .80, .40, .30, .24))
skins(C, lambda j, z: "furn" if j == 0 else "furw", lambda j, z: W * 1.35 if j == 0 else W * (.92 if j == 3 else 1.0))
for z, y, n in ((.72, .75, 9), (.34, .38, 9), (-.10, .12, 9), (-.60, .10, 8)):                                                                                                 # rows of long locks, they lie back over each other
    for i in range(n):
        a = pi / 2 + T * (i + .5 * (z < .5)) / n; o = V(cos(a), sin(a), 0); hy, hx = (.44, .44) if z > .5 else (.66, .62) if z > -.3 else (.52, .50); lk(o * V(hx, hy, 0) + V(0, y, z), o * .42 + V(0, -.22, -1), (1.0 if z > -.3 else 1.5) * R.uniform(.9, 1.15), .30, o * -.12 + V(0, -.04, -.1), "furn" if sin(a) > .8 else "furw", W * 1.35 if sin(a) > .8 else (W if i % 2 else COOL), o)
two((.20, .10, .80), (.15, -1, .10), .95, .24, (0, .1, -.3), up=(0, 0, 1)); lk((0, .22, .86), (0, -1, .12), 1.1, .28, (0, .1, -.3), up=(0, 0, 1))                              # the bib
for s in (1, -1): plate([(s * .66, .02, .30), (s * .70, .08, .22), (s * .40, .78, .10), (s * .34, .78, .18)], "light", V(.45, .92, 1), kind=GLOW)
done("ghost_chest", .5, .5)
# ------------------------------------------------------------------ the foreleg: from the shoulder down to the elbow, then to the paw with its claws of ice
loft(path([((0, .20, 0), .20, .30), ((0, -.10, .02), .24, .33), ((0, -.50, .02), .16, .21), ((0, -.86, 0), .115, .14)], 6), "furw", W, axis=((0, .3, 0), (0, -1, 0), 1.2)); [lk((s * .16, y, -.06), (s * .15, -1, -.62), .52, .16, (0, 0, -.15), up=(s, 0, .2)) for s in (1, -1) for y in (.02, -.34)]; lk((0, -.42, -.16), (0, -1, -.55), .60, .15, (0, 0, -.1), up=(0, 0, -1)); done("ghost_arm", .3, .6)
loft(path([((0, .08, 0), .115, .14), ((0, -.35, .0), .10, .115), ((0, -.74, .03), .105, .12)], 6), "furw", COOL, axis=((0, .1, 0), (0, -1, 0), .9)); hull([(s * x, y0, q) for s in (1, -1) for x, y0, q in ((.13, -.98, -.12), (.19, -.98, .28), (.13, -.74, -.12), (.15, -.76, .16), (.11, -.84, .36))], "furw", W * .95); lk((0, -.50, -.10), (0, -1, -.5), .36, .11, (0, 0, -.1), up=(0, 0, -1))
[lock((x, -.92, .30), (0, -.35, 1), .26, .055, "ice", flat=1., kind=GEM) for x in (-.13, 0, .13)]; done("ghost_shin", .25, .6)
exec(SRC[SRC.index(CUTS[1]):].replace("fenrirb_kit.blend", "fenrirb_kit_fix3.blend").replace("The solid things of Fenrir's second ten attacks, modelled", "The great wolf of Ragnarok Hunt and Spectral Fenrir Lunge, modelled").replace("fenrirb_make_kit.py writes", "fenrirb_fix3.py writes").replace("Props#thing} and FenrirBMoves.spirit", "Props#thing} in GreatWolf").replace("FenrirBModels", "FenrirBModels3"))
