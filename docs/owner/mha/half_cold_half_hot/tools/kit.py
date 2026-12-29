"""Drawing kit for 32x32 icons. Copied from the One For All pack (one_for_all/tools/icons.py, lines 12-41, 222-224) so both skills share one quality."""
from PIL import Image, ImageDraw, ImageFont, ImageFilter, ImageChops
from math import sin, cos, pi, tau, hypot
import random
F = 16; Z = 8; K = (10, 10, 18); W = (255, 255, 250)
def mix(a, b, t): t = max(0, min(1, t)); return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))
class Pen:                                      # draws in 32x32 units on a big sheet
    def __init__(s): s.im = Image.new("RGBA", (32 * Z, 32 * Z)); s.d = ImageDraw.Draw(s.im)
    def p(s, pts, c): s.d.polygon([(x * Z, y * Z) for x, y in pts], fill=c + (255,))
    def r(s, x0, y0, x1, y1, c, rad=0): s.d.rounded_rectangle((x0 * Z, y0 * Z, x1 * Z, y1 * Z), rad * Z, fill=c + (255,))
    def o(s, x, y, r, c, ry=None): ry = ry or r; s.d.ellipse(((x - r) * Z, (y - ry) * Z, (x + r) * Z, (y + ry) * Z), fill=c + (255,))
    def l(s, pts, c, w=1):
        s.d.line([(x * Z, y * Z) for x, y in pts], fill=c + (255,), width=int(w * Z), joint="curve")
        for x, y in pts: s.o(x, y, w / 2, c)
    def small(s, line=True):
        a = s.im.resize((32, 32), Image.BOX); m = a.split()[3].point(lambda v: 255 if v > 118 else 0); a.putalpha(m)
        if not line: return a
        o = Image.new("RGBA", (32, 32), K + (0,)); o.putalpha(ImageChops.lighter(ImageChops.lighter(ImageChops.offset(m, 1, 0), ImageChops.offset(m, -1, 0)), ImageChops.lighter(ImageChops.offset(m, 0, 1), ImageChops.offset(m, 0, -1))))
        o.alpha_composite(a); return o
def bg(c, f):
    a, b = mix(c, (20, 24, 44), .62), mix(c, (8, 9, 20), .9); im = Image.new("RGBA", (32, 32))
    for y in range(32):
        for x in range(32): im.putpixel((x, y), mix(a, b, (hypot(x - 15.5, y - 15) // 2 * 2) / 16) + (255,))
    return im
def frame(im, c, f, big=False):
    d = ImageDraw.Draw(im); lo = mix(c, K, .5)
    d.rectangle((0, 0, 31, 31), outline=K); d.rectangle((1, 1, 30, 30), outline=lo); d.rectangle((2, 2, 29, 29), outline=c); d.rectangle((3, 3, 28, 28), outline=mix(c, K, .75))
    for x, y in ((1, 1), (30, 1), (1, 30), (30, 30)): d.point((x, y), fill=W)
    if big:
        for x, y in ((15, 1), (16, 1), (15, 30), (16, 30), (1, 15), (1, 16), (30, 15), (30, 16)): d.point((x, y), fill=W)
    p = int(f / F * 112)
    for k in range(6):
        q = (p - k) % 112; x, y = (2 + q, 2) if q < 28 else (29, 2 + q - 28) if q < 56 else (29 - (q - 56), 29) if q < 84 else (2, 29 - (q - 84)); d.point((min(29, x), min(29, y)), fill=mix(W, c, k / 6))
def glow(im, g, r=1.1):                          # light added on top, with a soft edge
    b = im.convert("RGB"); g = g.convert("RGB"); return ImageChops.add(ImageChops.add(b, g), g.filter(ImageFilter.GaussianBlur(r))).convert("RGBA")
def font(s): return ImageFont.truetype("C:/Windows/Fonts/verdanab.ttf", s)
def gif(fr, path, ms=90, cols=255):
    pal = Image.new("RGB", (fr[0].width, fr[0].height * 4)); [pal.paste(fr[i * len(fr) // 4], (0, i * fr[0].height)) for i in range(4)]; pal = pal.quantize(cols, method=0); q = [x.quantize(palette=pal, dither=0) for x in fr]; q[0].save(path, save_all=True, append_images=q[1:], duration=ms, loop=0)
