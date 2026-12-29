"""Fang Storm, second version: the snow wolf in real parts (trunk with chest, neck and ruff; head; jaw; upper and lower foreleg with its paw), modelled in Blender. Paints two new cells (its coat, its dark saddle) into empty places of the sheet,
unwraps onto it, bakes the shade of the joints, saves kit_fenrira_fix2.blend beside this file and writes FenrirAModels2.java (drawn by Props.thing in FenrirAMoves.storm).
  <python with bpy> fenrira_fix2.py <FenrirAModels2.java to write> <magic_kit_fenrira.png, changed in place>
Blocks, y up, it looks along +z. The trunk's origin is the middle of the chest, the head's the middle of the skull, a leg's its upper joint. Helpers and bake are read from granite_warden/kit/make_kit.py."""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, HERE)
import paint_kit_fenrira; import numpy as np; from PIL import Image
AT_ = paint_kit_fenrira.AT; NEW = {"coat": (112, 208, 64, 48), "saddle": (176, 208, 48, 48)}; AT_.update(NEW)
def paint(png):
    """short fur: rows of small tufts, each with a light tip and a shade under it"""
    P = np.array(Image.open(png).convert("RGBA")); H = lambda h: (h >> 16 & 255, h >> 8 & 255, h & 255, 255)
    for n, seed, ramp, base in (("coat", 3, (0x7F96CC, 0xA9BCE4, 0xCFDCF4, 0xEAF1FD, 0xFFFFFF), 2.9), ("saddle", 8, (0x27325E, 0x3A4A80, 0x5468A4, 0x7488C2, 0x9CB0E0), 2.0)):
        x, y, w, h = NEW[n]; g = np.random.RandomState(seed); I = np.zeros((h, w)) + base
        for r in range(0, h, 6):
            for c in range(0, w, 4):
                o = c + 2 * (r // 6 % 2) + g.randint(2); d = g.randint(-1, 2); t = .35 * g.randn(); l = g.randint(5, 8)
                for k in range(l):
                    for q in range(-1, 2): I[(r + k + d) % h, (o + q) % w] = base + t + 1.3 * (1 - k / l) - .5 - (1.3 if q == 1 else 0) - (.8 if k == l - 1 else 0)
        P[y:y + h, x:x + w] = np.array([H(c) for c in ramp], np.uint8)[np.clip(np.round(I).astype(int), 0, 4)]
    Image.fromarray(P).save(png)
paint(sys.argv[2]); sys.modules["paint_kit"] = paint_kit_fenrira
SRC = open(os.path.join(HERE, "../../granite_warden/kit/make_kit.py"), encoding="utf8").read(); CUTS = "# ================================================================== the lion, sitting", "# ------------------------------------------------------------------ into Blender"
exec(SRC[:SRC.index(CUTS[0])]); R = np.random.RandomState(4); cos, sin, pi = math.cos, math.sin, math.pi
def outward(f, uv, c):
    n = np.cross(f[2] - f[0], f[3] - f[1]); return (f, uv) if n @ (sum(f) / 4 - V(c)) > 0 else ([f[i] for i in (1, 0, 3, 2)], [uv[i] for i in (1, 0, 3, 2)])
def lock(b, d, l, w, th=.5, cell="coat", col=W, up=(0, 1, 0)):
    """a tuft: a point of three faces (two above, one below) that lies along d"""
    b, d = V(b), unit(V(d)); s = unit(np.cross(V(up), d)); n = np.cross(d, s); x, y, a, h = AT[cell]; u = R.randint(0, a - 14); tip = b + d * l; ring = [b - s * w, b + n * w * th, b + s * w]
    for j in range(3):
        k = (j + 1) % 3; q = 6 * (j % 2); f, t = outward([ring[j], ring[k], tip, tip], [(x + u + q, y + h * .6), (x + u + q + 6, y + h * .6), (x + u + q + 3, y + 1), (x + u + q + 3, y + 1)], b + d * l * .4); quad(f, t, V(col) * (1.06, 1.06, .74)[j])
def tooth(b, l, r, back=0.):
    b = V(b); tip = b + V(0, l, back); x, y, a, h = AT["tooth"]; ring = [b + V(cos(T * j / 3 + pi / 2) * r, 0, sin(T * j / 3 + pi / 2) * r * 1.3) for j in range(3)]
    for j in range(3): f, t = outward([ring[j], ring[(j + 1) % 3], tip, tip], [(x + 2, y + 20), (x + 9, y + 20), (x + 6, y + 2), (x + 6, y + 2)], b + V(0, l * .4, back * .4)); quad(f, t, W * 1.05, GEM)
def flat(pts, cell, col, kind=MATTE):
    f = [V(p) for p in pts]; x, y, a, h = AT[cell]; f, t = outward(f, [(x + 1, y + h - 1), (x + a - 1, y + h - 1), (x + a - 1, y + 1), (x + 1, y + 1)], (0, 0, 0)); quad(f, t, col, kind)
# ------------------------------------------------------------------ the trunk: a deep narrow chest, the back falls to where the body turns to snow, a thick neck that rises forward
def body(rows, sides):
    """rows of (place, half width, half height); the underside is narrower, and the back wears the saddle"""
    P = [V(r[0]) for r in rows]; rings = []
    for i, (c, rx, ry) in enumerate(rows):
        d = unit(P[min(i + 1, len(P) - 1)] - P[max(i - 1, 0)]); up = np.cross(d, V(1, 0, 0)); rings.append([P[i] + V(1, 0, 0) * cos(a) * rx * (1 - .22 * max(0, -sin(a))) + up * sin(a) * ry for a in (T * (j + .5) / sides for j in range(sides))])
    for i in range(len(rows) - 1):
        for j in range(sides):
            k = (j + 1) % sides; f = [rings[i][j], rings[i][k], rings[i + 1][k], rings[i + 1][j]]; m = (P[i] + P[i + 1]) / 2; n = np.cross(f[2] - f[0], f[3] - f[1]); f = f if n @ (sum(f) / 4 - m) > 0 else [f[q] for q in (1, 0, 3, 2)]; n = unit(np.cross(f[2] - f[0], f[3] - f[1])); top = n[1] > .30
            quad(f, skin(f, n, "saddle" if top else "coat", 26), W * (1. if top else 1.06 if n[1] > -.3 else .80))
body((((0, .06, -1.06), .13, .15), ((0, .02, -.60), .29, .34), ((0, -.07, -.08), .37, .50), ((0, .06, .32), .37, .47), ((0, .40, .70), .27, .30)), 7)
for i in range(8):                                                                 # the ruff: a collar of long points that stands off the neck
    a = pi / 2 + T * i / 8; o = V(cos(a), sin(a), 0); lock(o * V(.15, .17, 0) + V(0, .50, .80), o * V(1.0, .90, 0) + V(0, -.12, -.85), .74 + .10 * (i % 2), .25, .5, "saddle" if sin(a) > .5 else "coat", W * (1.12 if sin(a) > .5 else 1.08), up=o)
for x, y in ((-.15, .02), (.15, .02), (0, -.16)): lock((x, y, .52), (x * .6, -1, -.22), .55, .21, .5, "coat", W * 1.1, up=(0, .3, 1))         # the breast
for x, z in ((0, -.62), (0, -.15)): lock((x, .28 if z < -.4 else .36, z), (x * .8, .25, -1), .50, .15, .5, "saddle", W * 1.1)                    # hackles
done("wolf_trunk", .35, .55)
# ------------------------------------------------------------------ the head: broad flat skull, a stop, a long square muzzle, short ears, slanted eyes in a dark mask
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.19, .24, -.18), (.28, .02, -.22), (.20, -.18, -.16), (.17, .22, .10), (.27, .02, .08), (.18, -.17, .14), (.12, .14, .25))], "coat", W * 1.04, k=26)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.10, .135, .16), (.135, .0, .20), (.125, -.13, .18), (.065, .055, .74), (.09, -.01, .72), (.085, -.12, .70))], "coat", W * 1.12, k=26)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.055, .075, .70), (.06, .0, .78), (.03, -.05, .77))], "ink", W * 1.6)
flat([(-.055, .085, .66), (.055, .085, .66), (.05, .255, .02), (-.05, .255, .02)], "saddle", W * 1.05)                                                       # the dark stripe over nose and brow
both([(.06, .165, .24), (.22, .22, .13), (.27, .13, .10), (.14, .045, .29), (.24, .04, .16)], "furdark", W * 1.25)                                             # brow and mask
for s in (1, -1): flat([(s * .115, .065, .292), (s * .225, .10, .205), (s * .225, .145, .19), (s * .12, .108, .285)], "eye", W * 1.15, GEM)
both([(.07, .20, .0), (.23, .16, -.02), (.10, .20, -.14), (.22, .16, -.14), (.185, .46, -.09)], "furdark", W * 1.35)                                           # short upright ears
for s in (1, -1): flat([(s * .10, .235, .006), (s * .205, .205, -.008), (s * .18, .40, -.062), (s * .175, .40, -.062)], "tongue", W * 1.1)
for s in (1, -1): lock((s * .22, -.02, .0), (s * .62, -.32, -.75), .38, .12, .5, "coat", W * 1.1, up=(s, .3, 0)); lock((s * .20, -.14, .06), (s * .40, -.72, -.65), .32, .11, .5, "coat", W, up=(s, .1, 0)); tooth((s * .062, -.115, .655), -.15, .026, -.02); tooth((s * .085, -.115, .47), -.075, .024)
flat([(-.10, -.133, .20), (.10, -.133, .20), (.075, -.125, .69), (-.075, -.125, .69)], "tongue", W * .6); done("wolf_head", .25, .6)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.12, .02, -.04), (.075, .01, .55), (.105, -.08, .02), (.05, -.065, .54))], "coat", W * .92, k=26)
flat([(-.085, .022, .04), (.085, .022, .04), (.06, .018, .53), (-.06, .018, .53)], "tongue", W * 1.0)
for s in (1, -1): tooth((s * .052, .01, .50), .12, .024, -.02); tooth((s * .075, .01, .30), .06, .022)
lock((0, -.06, .10), (0, -.75, -.6), .26, .10, .5, "coat", W * .95, up=(0, -.3, 1)); done("wolf_jaw", .2, .6)
# ------------------------------------------------------------------ the foreleg: hangs along -y, elbow to the back; a broad paw with dark claws
loft(path([((0, .10, .0), .15, .22), ((0, -.24, -.02), .115, .15), ((0, -.50, -.05), .085, .10)], 5), "coat", W, caps=(False, True), k=26); done("wolf_arm", .2, .7)
loft(path([((0, .04, .0), .09, .10), ((0, -.42, .02), .075, .08)], 5), "coat", W * 1.06, caps=(True, False), k=26)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.10, -.36, -.06), (.135, -.52, -.05), (.14, -.52, .18), (.09, -.39, .14))], "coat", W * 1.14, k=26)
for x in (-.075, 0, .075): f = [V(x - .028, -.505, .17), V(x + .028, -.505, .17), V(x, -.455, .19), V(x, -.525, .33)]; [quad(*outward([f[a], f[b], f[c], f[c]], [(AT["claw"][0] + 2, AT["claw"][1] + 40), (AT["claw"][0] + 8, AT["claw"][1] + 40), (AT["claw"][0] + 5, AT["claw"][1] + 30), (AT["claw"][0] + 5, AT["claw"][1] + 30)], sum(f) / 4), W * .9, GEM) for a, b, c in ((0, 2, 3), (1, 2, 3))]
done("wolf_shin", .2, .7)
exec(SRC[SRC.index(CUTS[1]):].replace('"kit.blend"', '"kit_fenrira_fix2.blend"').replace("The Granite Warden's solid things", "The snow wolf of Fang Storm").replace("granite_warden/kit/make_kit.py", "fenrir/kit/fenrira_fix2.py").replace("GraniteModels", "FenrirAModels2"))
