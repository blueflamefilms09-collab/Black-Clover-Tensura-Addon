"""Storm and Blizzard, second version of the dark wolf: its long-muzzled head with brow, eyes, ears and a mane of cloud that sweeps back behind the face, and its jaw, modelled in Blender. Paints its hide into empty places of the sheet, unwraps onto it, bakes the
shade of the joints, saves fenrirb_kit_fix2.blend beside this file and writes FenrirBModels2.java (drawn by Props.thing in FenrirBMoves.storm).
  <python with bpy> fenrirb_fix2.py <FenrirBModels2.java to write> <magic_kit_fenrirb.png, changed in place>
Blocks, y up, it looks along +z; the middle of the skull is the origin, the jaw hangs from (0, -.27, .22). Helpers and bake are read from fenrirb_make_kit.py, which is not changed."""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, HERE)
import fenrirb_paint_kit as kit; import numpy as np; from PIL import Image
NEW = {"hide": (128, 224, 64, 32), "muzzle": (0, 240, 64, 16), "gum": (64, 240, 32, 16), "heap": (32, 144, 96, 16)}; kit.AT.update(NEW)
T_ = 2 * np.pi
def paint(png):
    """hide: strands of storm-blue hair in long steps; muzzle: short pale hair; gum: dark red with a wet edge"""
    P = np.array(Image.open(png).convert("RGBA")); H = lambda h: (h >> 16 & 255, h >> 8 & 255, h & 255, 255)
    for n, seed, ramp, base, l0 in (("hide", 5, (0x0E1430, 0x182250, 0x253470, 0x364A92, 0x5169B4, 0x7C95D6), 1.9, 9), ("muzzle", 6, (0x46558C, 0x6678B0, 0x8A9CCC, 0xAFBEE2, 0xD4DEF4), 2.0, 5), ("gum", 7, (0x3A0E1C, 0x64182C, 0x962C40, 0xC24E58), 1.4, 4)):
        x, y, w, h = NEW[n]; g = np.random.RandomState(seed); I = np.zeros((h, w)) + base
        for _ in range(w * h // 9):
            c, r, l = g.randint(w), g.randint(h), g.randint(l0 // 2, l0); t = g.randn() * .8
            for k in range(l): I[(r + k) % h, c] = base + t + .9 * (1 - k / l)
            I[(r + l) % h, c] = base - 1.2
        P[y:y + h, x:x + w] = np.array([H(c) for c in ramp], np.uint8)[np.clip(np.round(I).astype(int), 0, len(ramp) - 1)]
    x, y, w, h = NEW["heap"]; g = np.random.RandomState(9); yy, xx = np.mgrid[0:h, 0:w]; I = 5.2 - yy / h * 5 + sum(g.rand() * .9 * np.sin(xx * f * T_ / w + yy * k + 6 * g.rand()) for f, k in ((5, .5), (9, -.7), (14, .9), (21, -.4)))      # thundercloud: pale rims at the points, night at the roots
    P[y:y + h, x:x + w] = np.array([H(c) for c in (0x141C40, 0x222E60, 0x354682, 0x5066A6, 0x7690CA, 0xA8BEE8, 0xDCE8FC)], np.uint8)[np.clip(np.round(I).astype(int), 0, 6)]
    Image.fromarray(P).save(png)
paint(sys.argv[2])
SRC = open(os.path.join(HERE, "fenrirb_make_kit.py"), encoding="utf8").read(); CUTS = "# ================================================================== a wolf's head", "# ------------------------------------------------------------------ into Blender"
exec(SRC[:SRC.index(CUTS[0])]); R = np.random.RandomState(12); cos, sin, pi = math.cos, math.sin, math.pi; AT = kit.AT
def outward(f, uv, c):
    n = np.cross(f[2] - f[0], f[3] - f[1]); return (f, uv) if n @ (sum(f) / 4 - V(c)) > 0 else ([f[i] for i in (1, 0, 3, 2)], [uv[i] for i in (1, 0, 3, 2)])
def plate(pts, cell, col, c=(0, 0, 0), kind=MATTE):
    x, y, a, h = AT[cell]; f, t = outward([V(p) for p in pts], [(x + 1, y + h - 1), (x + a - 1, y + h - 1), (x + a - 1, y + 1), (x + 1, y + 1)], c); quad(f, t, col, kind)
def plume(b, d, l, w, bend, cell="heap", col=W, up=(0, 1, 0), tip=1.5, th=.55):
    """a heavy lock of storm: three-sided, two joints, dark at its root and pale at its point, which is bent"""
    b, d, c = V(b), unit(V(d)), V(bend); s = unit(np.cross(V(up), d)); n = np.cross(d, s); P = [b, b + d * l * .5 + c * l * .25, b + d * l + c * l]; H = (w * .85, w, 0); x, y, a, h = AT[cell]; u = R.randint(0, a - 16)
    ring = [[p - s * r, p + n * r * th, p + s * r] for p, r in zip(P, H)]; tone = lambda i: V(col) * (.80, 1.05, tip)[i]
    for i in range(2):
        for j in range(3):
            k = (j + 1) % 3; f = [ring[i][j], ring[i][k], ring[i + 1][k], ring[i + 1][j]]; v = lambda q: y + h - 1 - (h - 2) * q / 2; uv = [(x + u + 7 * (j % 2), v(i)), (x + u + 7 * (j % 2) + 7, v(i)), (x + u + 7 * (j % 2) + 7, v(i + 1)), (x + u + 7 * (j % 2), v(i + 1))]; q = .72 if j == 2 else 1.
            m = (P[i] + P[i + 1]) / 2 + n * w * th * .3; nn = np.cross(f[2] - f[0], f[3] - f[1]); cs = [tone(i) * q, tone(i) * q, tone(i + 1) * q, tone(i + 1) * q]
            if nn @ (sum(f) / 4 - m) < 0: f, uv = [f[e] for e in (1, 0, 3, 2)], [uv[e] for e in (1, 0, 3, 2)]
            quad(f, uv, cs)
def fang(b, l, r, back=0., side=0., segs=2):
    b = V(b); x, y, a, h = AT["tooth"]; P = [b + V(side * q, l * q, back * q * q) for q in np.linspace(0, 1, segs + 1)]; ring = [[p + V(cos(T * j / 4) * r * (1 - (i / segs) ** 1.5), 0, sin(T * j / 4) * r * 1.3 * (1 - (i / segs) ** 1.5)) for j in range(4)] for i, p in enumerate(P)]
    for i in range(segs):
        for j in range(4): f, t = outward([ring[i][j], ring[i][(j + 1) % 4], ring[i + 1][(j + 1) % 4], ring[i + 1][j]], [(x + 2, y + 28 - 12 * i), (x + 12, y + 28 - 12 * i), (x + 12, y + 16 - 12 * i), (x + 2, y + 16 - 12 * i)], (P[i] + P[i + 1]) / 2); quad(f, t, W, GEM)
# ------------------------------------------------------------------ the head in one skin from the neck to the nose: z, top and its half width, cheek and its half width, lower edge and its half width
S = ((-.80, .40, .20, .04, .40, -.34, .24), (-.32, .68, .28, .10, .60, -.40, .34), (.12, .64, .25, .06, .63, -.36, .38), (.46, .47, .17, .03, .47, -.27, .33), (.74, .29, .12, .02, .31, -.24, .27), (1.25, .225, .105, .0, .245, -.235, .205), (1.70, .185, .10, .02, .195, -.215, .155), (1.84, .10, .07, .0, .12, -.15, .10))
ring = [[V(-tw, t, z), V(tw, t, z), V(mw, m, z), V(bw, b, z), V(-bw, b, z), V(-mw, m, z)] for z, t, tw, m, mw, b, bw in S]
for i in range(len(S) - 1):
    for j in range(6):
        k = (j + 1) % 6
        if j == 3 and .1 < S[i][0] < 1.7: continue                                 # the roof of the mouth is a plate of its own
        f = [ring[i][j], ring[i][k], ring[i + 1][k], ring[i + 1][j]]; f, _ = outward(f, f, (0, 0, (S[i][0] + S[i + 1][0]) / 2)); n = unit(np.cross(f[2] - f[0], f[3] - f[1])); pale = j in (2, 4) and S[i][0] > .0
        quad(f, skin(f, n, "muzzle" if pale else "hide", 26), W * (1.15 if j in (0,) else 1.05))
f = [ring[-1][q] for q in (0, 1, 3, 4)]; plate(f, "ink", W * 1.6)
hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.085, .215, 1.66), (.12, .10, 1.70), (.05, -.03, 1.88), (.10, .10, 1.90), (.075, .20, 1.86))], "ink", W * 2.2)            # the nose
both([(.05, .42, .74), (.10, .30, .84), (.50, .50, .44), (.60, .56, .22), (.46, .72, .10), (.16, .66, .40), (.44, .40, .52)], "hide", W * .72, k=26)                          # the brow: heavy, it falls towards the nose
both([(.60, .10, .02), (.66, -.02, .16), (.50, .02, .50), (.42, -.12, .56), (.52, -.24, .20), (.50, -.10, -.10)], "muzzle", W * .95, k=26)                                       # cheekbone
for s in (1, -1):
    plate([(s * .235, .10, .775), (s * .50, .20, .500), (s * .50, .41, .47), (s * .20, .33, .765)], "ink", W * 1.0); plate([(s * .262, .165, .782), (s * .455, .245, .570), (s * .465, .335, .545), (s * .262, .270, .775)], "eyes", W * 1.2, GEM)
for s in (1, -1):                                                                  # ears: tall, open to the front, a little apart
    hull([(s * x, y, z) for x, y, z in ((.12, .60, .06), (.56, .44, -.04), (.50, 1.42, -.22), (.18, .58, -.34), (.56, .42, -.30))], "hide", W * 1.12, axis=((s * .4, .45, 0), (s * .12, 1, -.15), 1.0)); plate([(s * .20, .67, .075), (s * .51, .56, -.005), (s * .485, 1.24, -.150), (s * .48, 1.24, -.150)], "gum", W * .95)
plate([(-.36, -.335, .12), (.36, -.335, .12), (.27, -.225, .74), (-.27, -.225, .74)], "gum", W * .5, (0, .3, .4)); plate([(-.27, -.225, .74), (.27, -.225, .74), (.155, -.20, 1.70), (-.155, -.20, 1.70)], "gum", W * .6, (0, .3, 1.2))
for s in (1, -1): fang((s * .15, -.20, 1.60), -.40, .062, -.10); fang((s * .06, -.20, 1.72), -.15, .036, 0, 0, 1); [fang((s * x, -.21, z), -l, .045, 0, 0, 1) for x, z, l in ((.18, 1.34, .16), (.205, 1.10, .20), (.225, .88, .16))]
for i in range(11):                                                                # the mane: a collar of cloud behind the ears, a second, longer row behind it. Nothing of it reaches in front of the ears
    a = pi / 2 + T * i / 11; o = V(cos(a), sin(a), 0); plume(o * V(.42, .40, 0) + V(0, .08, -.28 - .10 * (sin(a) > .6)), o * .95 + V(0, .02, -.80), .95 + .22 * (i % 2), .27, o * -.18 + V(0, .02, -.25), "heap", W, o, 1.3)
for i in range(9): a = pi / 2 + T * (i + .5) / 9; o = V(cos(a), sin(a), 0); plume(o * V(.32, .32, 0) + V(0, .06, -.62), o * .72 + V(0, 0, -1), 1.45 + .3 * R.rand(), .36, o * -.15 + V(0, .08, -.2), "heap", W, o, 1.3)
for i in range(5): a = pi / 2 + T * i / 5; o = V(cos(a), sin(a), 0); plume(o * V(.16, .16, 0) + V(0, .05, -.75), o * .30 + V(0, 0, -1), 1.75, .40, V(0, .08, -.1), "heap", W, o, 1.3)      # the innermost row closes the neck
done("storm_head2", .5, .5)
# ------------------------------------------------------------------ the jaw
J = ((-.16, .02, .36, -.26, .28), (.36, .0, .29, -.24, .20), (.98, -.01, .19, -.18, .13), (1.38, .01, .13, -.12, .08)); ring = [[V(-w, t, z), V(w, t, z), V(bw, b, z), V(-bw, b, z)] for z, t, w, b, bw in J]
for i in range(3):
    for j in range(4):
        k = (j + 1) % 4; f = [ring[i][j], ring[i][k], ring[i + 1][k], ring[i + 1][j]]; f, _ = outward(f, f, (0, -.1, (J[i][0] + J[i + 1][0]) / 2)); quad(f, skin(f, unit(np.cross(f[2] - f[0], f[3] - f[1])), "gum" if j == 0 else "muzzle", 26), W * (.7 if j == 0 else .95 if j != 2 else .8))
plate(ring[-1], "muzzle", W * .9, (0, 0, 0)); hull([(s * x, y, z) for s in (1, -1) for x, y, z in ((.15, .0, .2), (.12, .07, .75), (.05, .05, 1.10), (.12, -.01, 1.0))], "gum", W * 1.35)
for s in (1, -1): fang((s * .10, .0, 1.28), .30, .052, -.07); [fang((s * x, -.005, z), l, .04, 0, 0, 1) for x, z, l in ((.155, 1.02, .13), (.19, .80, .15), (.225, .56, .13))]
for x, z in ((-.16, .1), (.16, .1), (0, .5)): plume((x, -.20, z), (x * .8, -.9, -.6), .62, .17, (0, .05, -.25), "heap", W, (0, -.4, 1), 1.3)
done("storm_jaw2", .3, .6)
exec(SRC[SRC.index(CUTS[1]):].replace("fenrirb_kit.blend", "fenrirb_kit_fix2.blend").replace("The solid things of Fenrir's second ten attacks, modelled", "The dark wolf of Storm and Blizzard, modelled").replace("fenrirb_make_kit.py writes", "fenrirb_fix2.py writes").replace("Props#thing} and FenrirBMoves.spirit", "Props#thing}").replace("FenrirBModels", "FenrirBModels2"))
