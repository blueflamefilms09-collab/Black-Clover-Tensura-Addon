"""Black Thunder Awakening icon, made the way the New Order / One For All icons are: 32x32, a big clear block head, hard dark outline, thick frame. usage: python tools/fran_race/gen_icon.py OUT.png"""
import sys
from PIL import Image, ImageChops, ImageDraw, ImageFilter
Z = 8; K = (10, 10, 18); W = (255, 255, 250); VIO = (176, 108, 255); HOT = (236, 214, 255); BLK = (22, 14, 36)
mix = lambda a, b, t: tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))
class Pen:                                      # 32x32 units on a sheet 8 times as big, shrunk to hard pixels with an outline
    def __init__(s): s.im = Image.new("RGBA", (32 * Z, 32 * Z)); s.d = ImageDraw.Draw(s.im)
    def p(s, pts, c): s.d.polygon([(x * Z, y * Z) for x, y in pts], fill=c + (255,))
    def put(s, im, line=K):
        a = s.im.resize((32, 32), Image.BOX); m = a.split()[3].point(lambda v: 255 if v > 118 else 0); a.putalpha(m)
        if line:
            o = Image.new("RGBA", (32, 32), line + (0,)); g = m
            for d in ((1, 0), (-1, 0), (0, 1), (0, -1)): g = ImageChops.lighter(g, ImageChops.offset(m, *d))
            o.putalpha(g); im.alpha_composite(o)
        im.alpha_composite(a)
def px(im, rows, x, y, C):
    for r, row in enumerate(rows):
        for i, ch in enumerate(row):
            if ch != ".": im.putpixel((x + i, y + r), C[ch] + (255,))
def bolt(im, pts):                              # a fat black bolt with a violet edge
    p = Pen(); p.p(pts, BLK); p.put(im, VIO)
# her head, 16 wide: black hair, cat ears, gold eyes, calm mouth
HEAD = [
"..KK........KK..",
".KHHK......KHHK.",
".KHPHK....KHPHK.",
"KHPPHHKKKKHHPPHK",
"KHPHHHLLLLHHHPHK",
"KHHHLLLHHLLLHHHK",
"KHHLLHHHHHHLLHHK",
"KHHLHHHHHHHHHHDK",
"KHHHHHDHHDHHHHDK",
"KHHDHHDSSDHHDHDK",
"KHDSDDSSSSDDSDDK",
"KHDKKKSSSSKKKsDK",
"KHDYYKSSSSKYYsDK",
"KHDYWKSSSSKWYsDK",
"KHDSSSSSSSSSSsDK",
"KHDPSSSSSSSSPsDK",
"KHHSSSSMMSSSssDK",
"KDHDSSSSSSSssDDK",
"KDKKDsssssssDKDK",
".K..KKKKKKKK..K."]
C = {"K": K, "H": (58, 48, 84), "L": (112, 98, 156), "D": (34, 27, 52), "P": (238, 140, 170), "S": (246, 208, 178), "s": (206, 152, 126), "Y": (255, 200, 40), "W": (255, 246, 170), "M": (176, 84, 84)}
def draw():
    im = Image.new("RGBA", (32, 32))
    for y in range(32):
        for x in range(32): im.putpixel((x, y), mix(mix(VIO, (20, 24, 44), .55), (12, 8, 24), min(1, (((x - 15.5) ** 2 + (y - 14) ** 2) ** .5) // 2 * 2 / 15)) + (255,))
    bolt(im, [(9.5, 2), (5.5, 2), (3.4, 13), (6, 13), (4, 25), (10.5, 10.5), (7.6, 10.5)])
    bolt(im, [(26.5, 2), (22.5, 2), (23, 11), (25.4, 11), (24.6, 22), (29.4, 9), (26.4, 9)])
    p = Pen(); p.p([(7, 32), (9, 26), (13, 24.4), (19, 24.4), (23, 26), (25, 32)], (70, 78, 110)); p.p([(18, 24.4), (19, 24.4), (23, 26), (25, 32), (20, 32)], (46, 50, 78)); p.p([(13, 24.4), (19, 24.4), (16, 28)], (206, 152, 126)); p.p([(10, 25), (22, 25), (22, 27), (10, 27)], (196, 52, 70)); p.put(im)
    px(im, HEAD, 8, 6, C)
    g = Image.new("RGB", (32, 32)); d = ImageDraw.Draw(g)       # the gold of her eyes shines
    for x, y in ((12, 18), (19, 18)): d.point((x, y), fill=(150, 104, 10))
    d.line([(6, 3), (5, 10), (7, 10), (6, 15)], fill=(120, 70, 190)); d.line([(25, 3), (24, 7), (27, 7), (25, 12)], fill=(120, 70, 190))
    im = ImageChops.add(ImageChops.add(im.convert("RGB"), g), g.filter(ImageFilter.GaussianBlur(1.1))).convert("RGBA"); d = ImageDraw.Draw(im)
    d.rectangle((0, 0, 31, 31), outline=K); d.rectangle((1, 1, 30, 30), outline=mix(VIO, K, .5)); d.rectangle((2, 2, 29, 29), outline=VIO); d.rectangle((3, 3, 28, 28), outline=mix(VIO, K, .75))
    for q in ((1, 1), (30, 1), (1, 30), (30, 30), (15, 1), (16, 1), (15, 30), (16, 30), (1, 15), (1, 16), (30, 15), (30, 16)): d.point(q, fill=W)
    return im
if __name__ == "__main__": draw().save(sys.argv[1])
