"""Picture of the Cloak Table screen, before anything is built (rule 26: show first). python3 -B tools/cloak_ui/screen.py <out.jpg> <design 0-5> [hood]
A tailor's bench: linen cards sewn on wood, colours are spools of thread, the badge is drawn in an embroidery hoop, the button is a needle pulling a thread."""
import sys, os, math, numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(D, "..", "armour", "older"))
import cloak as K
Z = 4; W, H = 480, 270; R = np.random.RandomState(4); F = os.path.join(D, "..", "veldanava_ui", "fonts", "Marcellus-Regular.ttf"); d = dict(K.SAMPLES[int(sys.argv[2])]); up = "hood" in sys.argv
px = lambda v: int(round(v * Z)); rgb = lambda h: tuple(int(h.lstrip("#")[i:i + 2], 16) for i in (0, 2, 4)); mix = lambda a, b, t: tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))
def smooth(sx, sy): return np.asarray(Image.fromarray((R.rand(max(2, H * Z // sy), max(2, W * Z // sx)) * 255).astype(np.uint8)).resize((W * Z, H * Z), Image.BICUBIC), float) / 255
yy, xx = np.mgrid[0:H * Z, 0:W * Z]
wood = .5 * smooth(260, 5) + .3 * smooth(90, 3) + .2 * smooth(400, 26); plank = yy // px(30); wood = wood * (.84 + .16 * np.array([.4, 1, .65, .9, .3, .8, .55, .95, .5, .7])[plank % 10]); gap = (yy % px(30) < 5); lamp = np.exp(-(((xx - px(238)) / px(190)) ** 2 + ((yy - px(105)) / px(150)) ** 2))
base = np.array((92, 56, 34)) * (wood[..., None] * 1.15 + .15) * (.30 + 1.05 * lamp[..., None]) * np.where(gap, .45, 1)[..., None]; base[..., 0] += 22 * lamp; base[..., 1] += 10 * lamp
im = Image.fromarray(np.clip(base, 0, 255).astype(np.uint8)); weave = (((xx // 3 + yy // 3) % 2) * 9 - 4 + (smooth(40, 40) - .5) * 20)
def font(s): return ImageFont.truetype(F, px(s))
def text(t, x, y, s, c=(74, 44, 28), a="mm", sh=None):
    g = ImageDraw.Draw(im)
    if sh: g.text((px(x), px(y) + 3), t, sh, font(s), a)
    g.text((px(x), px(y)), t, c, font(s), a)
def patch(x, y, w, h, c, stitch, wob=1.2, shadow=9, r=3, edge=None, glow=None):          # a piece of cloth sewn on: uneven edge, weave, dashes of thread
    pts = []; n = int((w + h) / 5)
    for (ax, ay), (bx, by) in zip([(x, y), (x + w, y), (x + w, y + h), (x, y + h)], [(x + w, y), (x + w, y + h), (x, y + h), (x, y)]):
        for i in range(n): t = i / n; pts.append((px(ax + (bx - ax) * t + (R.rand() - .5) * wob), px(ay + (by - ay) * t + (R.rand() - .5) * wob)))
    m = Image.new("L", im.size); ImageDraw.Draw(m).polygon(pts, fill=255); m = m.filter(ImageFilter.GaussianBlur(1))
    s = Image.new("L", im.size); s.paste(m, (shadow // 2, shadow)); im.paste((8, 4, 3), mask=s.filter(ImageFilter.GaussianBlur(shadow)).point(lambda v: int(v * .7)))
    if glow: im.paste(glow, mask=m.filter(ImageFilter.GaussianBlur(px(3))).point(lambda v: int(min(255, v * 1.1))))
    box = (px(x - 2), px(y - 2), px(x + w + 2), px(y + h + 2)); sl = np.s_[box[1]:box[3], box[0]:box[2]]; k = 1.06 - .16 * (yy[sl] - box[1]) / (box[3] - box[1]); im.paste(Image.fromarray(np.clip(np.array(c) * k[..., None] + weave[sl][..., None], 0, 255).astype(np.uint8)), box[:2], m.crop(box))
    g = ImageDraw.Draw(im); q = r; 
    for (ax, ay), (bx, by) in (((x + q, y + q), (x + w - q, y + q)), ((x + q, y + h - q), (x + w - q, y + h - q)), ((x + q, y + q), (x + q, y + h - q)), ((x + w - q, y + q), (x + w - q, y + h - q))):
        L = math.hypot(bx - ax, by - ay); n = max(2, int(L / 4.2))
        for i in range(n):
            a, b = (i + .18) / n, (i + .78) / n; P = lambda t: (px(ax + (bx - ax) * t), px(ay + (by - ay) * t)); u, v = P(a), P(b); g.line([u[0] + 1, u[1] + 3, v[0] + 1, v[1] + 3], (30, 18, 12), 4); g.line([*u, *v], stitch, 4)
def spool(x, y, c, on=False, s=1.0):
    g = ImageDraw.Draw(im); w, h = 9 * s, 13 * s
    if on: l = Image.new("L", im.size); ImageDraw.Draw(l).ellipse([px(x - 10 * s), px(y - 11 * s), px(x + 10 * s), px(y + 11 * s)], fill=230); im.paste((255, 210, 120), mask=l.filter(ImageFilter.GaussianBlur(px(2.4)))); g = ImageDraw.Draw(im)
    g.ellipse([px(x - w * .62), px(y + h * .38), px(x + w * .62), px(y + h * .66)], (30, 17, 11))
    for i in range(px(h * .74)):
        yy_ = px(y - h * .37) + i
        for j in range(px(w) + 1): t = j / px(w); q = .55 + .75 * math.sin(math.pi * min(1, t * 1.12)) - .28 * (i % 7 < 2); im.putpixel((px(x - w / 2) + j, yy_), tuple(int(min(255, 12 + v * q)) for v in c))
    for e in (-1, 1): g.rounded_rectangle([px(x - w * .6), px(y + e * h * .43) - 5, px(x + w * .6), px(y + e * h * .43) + 5], 5, (196, 146, 88), (92, 58, 34), 2)
def figure(yaw, h, cx, foot, crop=None, design=d, pitch=8):
    z = h * Z / 34; k = dict(design, up=up); a = np.asarray(K.picture(k, yaw, 25, 38, z, bg=(255, 0, 254), pitch=pitch)).astype(int); m = (np.abs(a - np.array((255, 0, 254))).sum(2) > 40); f = Image.fromarray(a.astype(np.uint8)).convert("RGB"); al = Image.fromarray((m * 255).astype(np.uint8))
    rows = np.where(m.any(1))[0]; cols = np.where(m.any(0))[0]; b = (cols[0], rows[0], cols[-1] + 1, rows[-1] + 1); f, al = f.crop(b), al.crop(b); im.paste(f, (px(cx) - f.width // 2, px(foot) - f.height), al); return f.size
# title: a bolt of cloth in the player's own colours
C = {k: rgb(K.DYES[d.get(k) or "yellow"]) for k in ("cloth", "trim", "lining", "thread")}; LINEN = (222, 203, 168); INK = (70, 42, 28)
patch(150, 6, 180, 21, mix(C["cloth"], (20, 14, 16), .15), mix(C["trim"], (255, 235, 200), .35), .7); text("Cloak Table", 240, 16.2, 13, (255, 240, 212), sh=(20, 10, 8))
# left: the cut, one linen card a part, the chosen one lit
patch(12, 34, 126, 190, LINEN, (150, 72, 52), 1.4); text("The Cut", 75, 45, 9.5)
rows = [("Shape", d["shape"]), ("Pattern", d.get("pattern", "Plain")), ("Collar", d.get("collar", "None")), ("Clasp", d.get("clasp", "None"))]
for i, (n, v) in enumerate(rows):
    y = 55 + i * 40; patch(21, y, 108, 34, (247, 233, 203) if i else (255, 240, 205), C["cloth"] if i else (206, 138, 40), .6, 5, 2.4, glow=(255, 196, 92) if i == 0 else None); text(n, 75, y + 10.5, 6.8, (136, 98, 70)); text(v, 75, y + 22, 9)
    g = ImageDraw.Draw(im)
    for e in (-1, 1): x = 75 + e * 44; g.polygon([(px(x + e * 4.5), px(y + 20)), (px(x - e * 2.5), px(y + 14.5)), (px(x - e * 2.5), px(y + 25.5))], (150, 72, 52), (88, 40, 30))
# middle: a round stand with the player on it, seen from the back in a mirror
l = Image.new("L", im.size); g = ImageDraw.Draw(l); g.ellipse([px(168), px(48), px(312), px(214)], fill=150); im.paste((255, 214, 150), mask=l.filter(ImageFilter.GaussianBlur(px(20))).point(lambda v: int(v * .55)))
g = ImageDraw.Draw(im)
g.rounded_rectangle([px(262), px(46), px(318), px(152)], px(26), (104, 66, 38), (222, 172, 96), 6); g.rounded_rectangle([px(267), px(51), px(313), px(147)], px(22), (58, 70, 84), (60, 36, 22), 4)
for i in range(5): g.line([px(272 + i * 3), px(100 - i * 9), px(292 + i * 3), px(70 - i * 9 + 6)], (84, 98, 112), 5) if i < 3 else None
for t, c in ((206, (54, 32, 20)), (201, (132, 86, 50)), (198, (176, 122, 74))): g.ellipse([px(162), px(t - 13), px(268), px(t + 13)], c)
figure(28, 143, 215, 203); figure(205, 84, 290, 143)
text("Drag to turn", 240, 221, 6.6, (232, 204, 164))
# right: spools, then the hoop
patch(342, 34, 126, 190, LINEN, (150, 72, 52), 1.4); text("Colours", 405, 45, 9.5)
for i, (k, n) in enumerate((("cloth", "Cloth"), ("trim", "Trim"), ("lining", "Lining"), ("thread", "Thread"))): x = 362 + i * 28.5; spool(x, 60, C[k], i == 0, 1.12); text(n, x, 72.5, 6.4)
for i, (n, c) in enumerate(K.DYES.items()):
    x, y = 354.5 + i % 8 * 14.4, 84 + i // 8 * 12; g = ImageDraw.Draw(im); g.ellipse([px(x - 5), px(y - 4.6), px(x + 5), px(y + 5.4)], (96, 62, 40)); g.ellipse([px(x - 5), px(y - 5), px(x + 5), px(y + 5)], rgb(c), (255, 214, 110) if n == d["cloth"] else mix(rgb(c), (0, 0, 0), .45), 7 if n == d["cloth"] else 3)
    [g.ellipse([px(x + a) - 3, px(y + b) - 3, px(x + a) + 3, px(y + b) + 3], mix(rgb(c), (0, 0, 0), .55)) for a in (-1.3, 1.3) for b in (-1.3, 1.3)]
text("Your Badge", 405, 109, 9.5); hx, hy, hr = 379, 153, 32; g = ImageDraw.Draw(im)
g.ellipse([px(hx - hr), px(hy - hr) + 8, px(hx + hr), px(hy + hr) + 8], (112, 84, 60)); g.ellipse([px(hx - hr), px(hy - hr), px(hx + hr), px(hy + hr)], (190, 134, 78), (98, 60, 34), 4); g.ellipse([px(hx - hr + 4), px(hy - hr + 4), px(hx + hr - 4), px(hy + hr - 4)], mix(C["cloth"], (255, 255, 255), .06), (98, 60, 34), 4); g.rounded_rectangle([px(hx - 4), px(hy - hr - 4), px(hx + 4), px(hy - hr + 3)], 6, (214, 170, 92), (98, 60, 34), 3)
q = 5.1; b = d.get("badge") or ["." * 8] * 8
for j in range(8):
    for i in range(8):
        x, y = hx - 4 * q + i * q, hy - 4 * q + j * q; o = b[j][i] != "."; bx = [px(x) + 1, px(y) + 1, px(x + q) - 2, px(y + q) - 2]; g.rectangle(bx, None if not o else mix(C["thread"], (255, 255, 255), .12), mix(C["cloth"], (255, 255, 255), .2) if not o else mix(C["thread"], (0, 0, 0), .35), 1)
        if o: g.line([bx[0] + 4, bx[1] + 4, bx[2] - 4, bx[3] - 4], mix(C["thread"], (255, 255, 255), .5), 3); g.line([bx[2] - 4, bx[1] + 4, bx[0] + 4, bx[3] - 4], mix(C["thread"], (0, 0, 0), .2), 3)
for i, (n, rowsb) in enumerate(K.BADGES.items()):
    x, y = 429 + i % 2 * 19, 124 + i // 2 * 17; on = rowsb == d.get("badge"); g.rounded_rectangle([px(x - 7.6), px(y - 7.2), px(x + 7.6), px(y + 7.2)], 8, (92, 60, 44), (255, 206, 104) if on else (60, 36, 26), 6 if on else 3)
    [g.rectangle([px(x - 5.2 + a * 1.3), px(y - 5.2 + c * 1.3), px(x - 5.2 + a * 1.3) + 4, px(y - 5.2 + c * 1.3) + 4], (244, 214, 140)) for c in range(8) for a in range(8) if rowsb[c][a] != "."]
for i, n in enumerate(("Clear", "Flip")): patch(352 + i * 58, 194, 50, 20, (247, 233, 203), (150, 72, 52), .5, 4, 2.4); text(n, 377 + i * 58, 204, 8)
# bottom: what it costs and the needle
patch(12, 232, 216, 30, (84, 54, 40), (214, 168, 104), 1); g = ImageDraw.Draw(im)
tex = os.path.join(D, "..", "..", "src/main/resources/assets/anime_multiverse/textures/item")
for i, (n, have, c) in enumerate((("Wool", "8 / 8", C["cloth"]), ("String", "4 / 4", (230, 226, 214)), ("Dye", "2 / 3", C["trim"]))):
    x = 32 + i * 68; ok = i < 2; g.rounded_rectangle([px(x - 9), px(238), px(x + 9), px(256)], 6, (40, 24, 18), (214, 168, 104), 3)
    for a in range(12):
        for e in range(12):
            on = i == 0 or (i == 1 and (a + e) % 5 < 2 and 1 < a < 10) or (i == 2 and (a - 5.5) ** 2 + (e - 7) ** 2 < 17); 
            if on: v = .75 + .25 * R.rand() + (.12 if e < 3 else 0); g.rectangle([px(x - 6.6 + a * 1.1), px(240.4 + e * 1.1), px(x - 6.6 + a * 1.1) + 4, px(240.4 + e * 1.1) + 4], tuple(int(min(255, u * v)) for u in c))
    text(n, x + 13, 243.5, 7, (250, 230, 196), "lm"); text(have, x + 13, 252, 7, (150, 226, 140) if ok else (255, 138, 116), "lm")
l = Image.new("L", im.size); g = ImageDraw.Draw(l); needle = [(236, 247), (262, 238), (440, 236), (456, 247), (440, 258), (262, 256)]; needle = [(px(a), px(b)) for a, b in needle]; g.polygon(needle, fill=255)
im.paste((255, 190, 90), mask=l.filter(ImageFilter.GaussianBlur(px(3))).point(lambda v: int(v * .6))); t = np.clip((yy - px(236)) / px(22), 0, 1); steel = np.stack([np.interp(t, [0, .22, .5, 1], c) for c in ((250, 214, 150, 88), (240, 214, 152, 92), (226, 208, 160, 104))], -1); im.paste(Image.fromarray(steel.astype(np.uint8)), mask=l); g = ImageDraw.Draw(im); g.line(needle + needle[:1], (66, 52, 54), 5)
g.rounded_rectangle([px(422), px(243.5), px(446), px(250.5)], px(3.5), (44, 26, 20), (66, 52, 54), 4); pts = [(px(434 + 30 * u), px(247 - 13 * math.sin(u * 5) * (1 - u * .2))) for u in np.linspace(0, 1.25, 40)]; g.line([(a, b + 5) for a, b in pts], (20, 10, 8), 9, "curve"); g.line(pts, mix(C["thread"], (255, 255, 255), .15), 8, "curve")
text("Sew it", 340, 247, 11.5, (48, 28, 24))
im.save(sys.argv[1], quality=92)
