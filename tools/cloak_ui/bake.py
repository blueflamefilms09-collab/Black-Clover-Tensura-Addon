"""Bakes the Cloak Table screen (look: screen.py) into textures/gui/cloak_table/{wood,base,bits,letters}.png and client/cloak/CloakAtlas.java: python3 -B tools/cloak_ui/bake.py
Every picture is drawn once on black and once on white; the difference is how much of the wood shows through. What the player can colour is baked in grey."""
import os, sys, math, numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter, ImageChops
HERE = os.path.dirname(os.path.abspath(__file__)); REPO = HERE + "/../../"; OUT = REPO + "src/main/resources/assets/anime_multiverse/textures/gui/cloak_table/"; os.makedirs(OUT, exist_ok=True)
sys.argv = ["screen.py", "", "0"]; N = {"__file__": HERE + "/screen.py"}; exec(open(HERE + "/screen.py").read().split("# title: a bolt")[0], N)
Z, px, patch, mix, rgb, text = N["Z"], N["px"], N["patch"], N["mix"], N["rgb"], N["text"]; LINEN, THREAD, INK = (222, 203, 168), (150, 72, 52), (70, 42, 28)
def layer(f):                                                # premultiplied RGBA of whatever f draws
    a = []
    for c in ((0, 0, 0), (255, 255, 255)): N["im"] = Image.new("RGB", (480 * Z, 270 * Z), c); N["R"].seed(7); f(); a.append(np.asarray(N["im"], int))
    al = np.clip(255 - (a[1] - a[0]).max(2), 0, 255); return Image.fromarray(np.dstack([np.minimum(a[0], al[..., None]), al]).astype(np.uint8), "RGBA")
g = lambda: ImageDraw.Draw(N["im"])
def glow(box, c, r, k, s=0): l = Image.new("L", N["im"].size); ImageDraw.Draw(l).rounded_rectangle([px(v) for v in box], px(s), fill=255); N["im"].paste(c, mask=l.filter(ImageFilter.GaussianBlur(px(r))).point(lambda v: int(v * k)))
# ---- what never changes
POCKET = [(150, 62 + i * 41) for i in range(3)]
def base():
    patch(150, 6, 180, 21, (52, 34, 38), (206, 138, 92), .7); patch(12, 34, 126, 190, LINEN, THREAD, 1.4); patch(342, 34, 126, 190, LINEN, THREAD, 1.4)
    for i in range(4): patch(21, 55 + i * 40, 108, 34, (247, 233, 203), (96, 62, 50), .6, 5, 2.4)
    d = g(); d.rounded_rectangle([px(262), px(46), px(318), px(152)], px(26), (104, 66, 38), (222, 172, 96), 6); d.rounded_rectangle([px(267), px(51), px(313), px(147)], px(22), (58, 70, 84), (60, 36, 22), 4)
    for i in range(3): d.line([px(272 + i * 3), px(100 - i * 9), px(292 + i * 3), px(76 - i * 9)], (84, 98, 112), 5)
    for t, c in ((206, (54, 32, 20)), (201, (132, 86, 50)), (198, (176, 122, 74))): d.ellipse([px(162), px(t - 13), px(268), px(t + 13)], c)
    patch(12, 232, 216, 30, (84, 54, 40), (214, 168, 104), 1); d = g()
    needle = [(px(a), px(b)) for a, b in [(236, 247), (262, 238), (440, 236), (456, 247), (440, 258), (262, 256)]]; l = Image.new("L", N["im"].size); ImageDraw.Draw(l).polygon(needle, fill=255)
    N["im"].paste((8, 4, 3), (0, 10), l.filter(ImageFilter.GaussianBlur(8)).point(lambda v: int(v * .7))); t = np.clip((N["yy"] - px(236)) / px(22), 0, 1); steel = np.stack([np.interp(t, [0, .22, .5, 1], c) for c in ((250, 214, 150, 88), (240, 214, 152, 92), (226, 208, 160, 104))], -1)
    N["im"].paste(Image.fromarray(steel.astype(np.uint8)), mask=l); d = g(); d.line(needle + needle[:1], (70, 58, 60), 5); d.rounded_rectangle([px(422), px(243.5), px(446), px(250.5)], px(3.5), (44, 26, 20), (66, 52, 54), 4)
# ---- the pieces that come and go: name -> (drawing, box in screen units)
def lit(): patch(21, 55, 108, 34, (255, 240, 205), (206, 138, 40), .6, 5, 2.4, glow=(255, 196, 92))
def button(): patch(352, 194, 50, 20, (247, 233, 203), THREAD, .5, 4, 2.4)
def arrow(): g().polygon([(px(26.5), px(75)), (px(33.5), px(69.5)), (px(33.5), px(80.5))], THREAD, (88, 40, 30))
def spool(part):
    def f():
        d = g(); x, y, w, h = 362, 60, 10, 14.6
        if part: 
            for i in range(px(h * .74)):
                for j in range(px(w) + 1): t = j / px(w); q = .42 + .58 * math.sin(math.pi * min(1, t * 1.12)) - .22 * (i % 7 < 2); N["im"].putpixel((px(x - w / 2) + j, px(y - h * .37) + i), (int(255 * max(.1, q)),) * 3)
        else:
            d.ellipse([px(x - w * .62), px(y + h * .38), px(x + w * .62), px(y + h * .66)], (30, 17, 11))
            for e in (-1, 1): d.rounded_rectangle([px(x - w * .6), px(y + e * h * .43) - 5, px(x + w * .6), px(y + e * h * .43) + 5], 5, (196, 146, 88), (92, 58, 34), 2)
    return f
def dye():
    d = g(); x, y = 354.5, 84; d.ellipse([px(x - 5), px(y - 4.6), px(x + 5), px(y + 5.4)], (70,) * 3); d.ellipse([px(x - 5), px(y - 5), px(x + 5), px(y + 5)], (255,) * 3, (140,) * 3, 3); d.arc([px(x - 4), px(y - 4), px(x + 4), px(y + 4)], 0, 360, (205,) * 3, 3)
    [d.ellipse([px(x + a) - 3, px(y + b) - 3, px(x + a) + 3, px(y + b) + 3], (96,) * 3) for a in (-1.3, 1.3) for b in (-1.3, 1.3)]
def dye_on(): g().ellipse([px(348), px(77.5), px(361), px(90.5)], None, (255, 206, 104), 6)
def hoop():
    d = g(); x, y, r = 379, 153, 32; d.ellipse([px(x - r), px(y - r) + 8, px(x + r), px(y + r) + 8], (112, 84, 60)); d.ellipse([px(x - r), px(y - r), px(x + r), px(y + r)], (190, 134, 78), (98, 60, 34), 4); d.ellipse([px(x - r + 1.5), px(y - r + 1.5), px(x + r - 1.5), px(y + r - 1.5)], None, (222, 168, 106), 3)
    d.rounded_rectangle([px(x - 4), px(y - r - 4), px(x + 4), px(y - r + 3)], 6, (212, 168, 92), (98, 60, 34), 3)
def cloth(): g().ellipse([px(351), px(125), px(407), px(181)], (255,) * 3, (120,) * 3, 4); a = np.asarray(N["im"], int).copy(); m = (N["xx"] - px(379)) ** 2 + (N["yy"] - px(153)) ** 2 < px(27) ** 2; a[m] = np.clip(236 + N["weave"][m][:, None] * 1.3, 0, 255); N["im"] = Image.fromarray(a.astype(np.uint8))
def stitch(): d = g(); d.rectangle([400, 400, 419, 419], (225,) * 3, (150,) * 3, 1); d.line([404, 404, 415, 415], (255,) * 3, 3); d.line([415, 404, 404, 415], (175,) * 3, 3)
def ready(): g().rounded_rectangle([px(421.4), px(116.8), px(436.6), px(131.2)], 8, (92, 60, 44), (60, 36, 26), 3)
def ready_on(): g().rounded_rectangle([px(420.6), px(116), px(437.4), px(132)], 10, None, (255, 206, 104), 6)
def slot(): g().rounded_rectangle([px(23), px(238), px(41), px(256)], 6, (40, 24, 18), (214, 168, 104), 3)
def pocket(): x, y = POCKET[0]; patch(x, y, 32, 32, (108, 70, 50), (214, 168, 104), .5, 7, 2.6); d = g(); d.rounded_rectangle([px(x + 6), px(y + 6), px(x + 26), px(y + 26)], px(4), (52, 31, 24), (34, 20, 15), 4)
def pocket_on(): x, y = POCKET[0]; glow((x, y, x + 32, y + 32), (255, 196, 92), 2.4, .95, 3)
def cell(): g().rounded_rectangle([px(350), px(56), px(367), px(73)], 6, (198, 174, 136), (150, 116, 84), 3)
def cell_on(): g().rounded_rectangle([px(349.4), px(55.4), px(367.6), px(73.6)], 8, None, (206, 120, 40), 5)
B = {"LIT": (lit, (12, 46, 126, 54)), "BUTTON": (button, (349, 191, 57, 28)), "ARROW": (arrow, (26, 69, 8, 12)), "SPOOL": (spool(0), (355, 52, 14, 19)), "THREAD": (spool(1), (356, 54, 12, 12)), "DYE": (dye, (349, 78, 11, 12)), "DYE_ON": (dye_on, (347, 76.5, 15, 15)), "HOOP": (hoop, (346, 116, 66, 72)), "CLOTH": (cloth, (350, 124, 58, 58)),
     "STITCH": (stitch, (100, 100, 5, 5)), "READY": (ready, (421, 116, 16, 16)), "READY_ON": (ready_on, (420, 115, 18, 18)), "SLOT": (slot, (22, 237, 20, 20)), "POCKET": (pocket, (147, 59, 40, 41)), "POCKET_ON": (pocket_on, (141, 53, 50, 50)), "CELL": (cell, (349, 55, 19, 19)), "CELL_ON": (cell_on, (348, 54, 21, 21))}
P = {n: layer(f).crop([px(b[0]), px(b[1]), px(b[0] + b[2]), px(b[1] + b[3])]) for n, (f, b) in B.items()}; P["WHITE"] = Image.new("RGBA", (16, 16), (255,) * 4)
yy, xx = np.mgrid[0:128, 0:128]; v = (np.clip(1 - np.hypot(xx - 63.5, yy - 63.5) / 64, 0, 1) ** 2 * 255).astype(np.uint8); P["ORB"] = Image.fromarray(np.dstack([v] * 4), "RGBA")
def pack(P, W, mode):
    pos = {}; x = y = sh = 0
    for n, i in sorted(P.items(), key=lambda q: -q[1].height):
        if x + i.width + 2 > W: x = 0; y += sh + 2; sh = 0
        pos[n] = (x, y, i.width, i.height); x += i.width + 2; sh = max(sh, i.height)
    at = Image.new(mode, (W, y + sh)); [at.paste(i, pos[n][:2]) for n, i in P.items()]; return at, pos
# ---- letters: white times coverage, no edge (ink on linen); the edge picture is the same letters a little bolder
CH = "".join(map(chr, range(33, 127))); GL, F = [], {}
for z in (24, 38, 60):
    f = ImageFont.truetype(N["F"], z); st = max(1, round(z * .05)); e = round(z * .12) + st + 1; rows = []
    for c in CH:
        a0, b0, a1, b1 = f.getbbox(c, anchor="ls", stroke_width=st); w, h = a1 - a0 + 2 * e, b1 - b0 + 2 * e
        for k in (0, 1): m = Image.new("L", (w, h)); ImageDraw.Draw(m).text((e - a0, e - b0), c, font=f, fill=255, anchor="ls", stroke_width=st * k); F[(z, c, k)] = m.filter(ImageFilter.GaussianBlur(z * .05)) if k else m
        rows.append((c, w, h, a0 - e, b0 - e, f.getlength(c)))
    GL.append((z, -f.getbbox("H", anchor="ls")[1], f.getlength(" "), rows))
def save(im, n): im.save(OUT + n + ".png", optimize=True); open(OUT + n + ".png.mcmeta", "w").write('{\n  "texture": {\n    "blur": true\n  }\n}\n'); print(n, im.size, im.mode, os.path.getsize(OUT + n + ".png") // 1024, "KB")
bits, BP = pack(P, 1024, "RGBA"); let, TP = pack(F, 1024, "L"); save(bits, "bits"); save(Image.merge("LA", (let, let)), "letters"); b = layer(base); save(b.quantize(256, Image.FASTOCTREE, dither=Image.NONE) if "small" in sys.argv else b, "base")
wood = Image.fromarray(np.clip(N["base"], 0, 255).astype(np.uint8)).resize((1280, 720), Image.LANCZOS); save(wood.quantize(256, Image.MEDIANCUT, dither=Image.FLOYDSTEINBERG).convert("RGB"), "wood")
arr = lambda v: "{" + ", ".join(str(round(q)) for q in v) + "}"
S = ["package com.newuniverse.nusmp.client.cloak;", "", "/** Made by tools/cloak_ui/bake.py, do not edit: where each picture lies in textures/gui/cloak_table/bits.png (4 pixels a unit). No game class. */", "final class CloakAtlas {", "    private CloakAtlas() {}", "", f"    static final int W = {bits.width}, H = {bits.height}, LW = {let.width}, LH = {let.height};"]
S += [f"    static final int[] {n} = {arr(BP[n])};" for n in sorted(BP)] + ["    /** Letters, see client.ui.art.ArtInk.Letters. */", "    static final int[] SIZE = " + arr([q[0] for q in GL]) + ", CAP = " + arr([q[1] for q in GL]) + ", SPACE = " + arr([q[2] * 64 for q in GL]) + ";"]
for i, (z, _, _, rows) in enumerate(GL): v = []; [v.extend([*TP[(z, c, 0)][:2], *TP[(z, c, 1)][:2], w, h, l, t, a * 64]) for c, w, h, l, t, a in rows]; S.append(f"    private static int[] font{i}() {{ return new int[]{arr(v)}; }}")
S += ["    static final int[][] FONT = {" + ", ".join(f"font{i}()" for i in range(len(GL))) + "};", "}"]; open(REPO + "src/main/java/com/newuniverse/nusmp/client/cloak/CloakAtlas.java", "w").write("\n".join(S) + "\n")
