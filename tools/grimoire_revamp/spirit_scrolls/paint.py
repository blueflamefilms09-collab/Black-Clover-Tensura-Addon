"""Paints the four Spirit Scroll icons (32 px, own designs): an unrolled scroll with the spirit's sign glowing on it.  python3 paint.py <out dir>"""
import math, random, sys
from PIL import Image, ImageDraw, ImageFilter, ImageChops
K, N = 16, 32                     # painted 16 times larger, then shrunk to 32 px
P = lambda *a: [(x * K, y * K) for x, y in a]


def curve(pts, n=24):             # smooth closed outline through the points
    out, m = [], len(pts)
    for i in range(m):
        a, b, c, d = (pts[(i + k) % m] for k in (-1, 0, 1, 2))
        for j in range(n):
            t = j / n
            out.append(tuple(.5 * (2 * b[k] + (c[k] - a[k]) * t + (2 * a[k] - 5 * b[k] + 4 * c[k] - d[k]) * t * t + (3 * b[k] - a[k] - 3 * c[k] + d[k]) * t ** 3) * K for k in (0, 1)))
    return out


def mask(draw):
    m = Image.new('L', (N * K, N * K)); draw(ImageDraw.Draw(m)); return m


def fill(im, m, top, bottom):     # light above, dark below
    g = Image.new('RGBA', im.size); d = ImageDraw.Draw(g); b = m.getbbox()
    for y in range(b[1], b[3]):
        t = (y - b[1]) / max(1, b[3] - b[1])
        d.line([(0, y), (im.width, y)], fill=tuple(int(p + (q - p) * t) for p, q in zip(top, bottom)) + (255,))
    im.paste(g, (0, 0), m)


def sign(name):
    def flame(d):                   # three tongues of fire over a low bed, the middle one tallest
        d.polygon(curve([(16.4, 8.2), (17.6, 11.4), (18.8, 13.6), (20.4, 11.2), (21.6, 15.4), (20.8, 19.6), (17.6, 21.8), (14.2, 21.8), (11.2, 19.6), (10.4, 15.6), (11.6, 12.4), (13.2, 14.6), (14.8, 11.8)]), fill=255)
        d.line(P((13.4, 20), (14.4, 17.4), (15.8, 18.8), (16.4, 15.4), (17.8, 18.4), (19, 17.2)), fill=0, width=int(1.0 * K), joint='curve')
    def drop(d):
        d.polygon(curve([(16, 8), (18.2, 11.6), (20.6, 15.4), (19.9, 19.8), (16, 21.8), (12.1, 19.8), (11.4, 15.4), (13.8, 11.6)]), fill=255)
        d.line(P(*[(10 + i * .5, 16.4 + 1.1 * math.sin(i * .9)) for i in range(25)]), fill=0, width=int(1.1 * K))
        d.line(P(*[(12.6 + i * .5, 19.2 + .8 * math.sin(i * .9)) for i in range(14)]), fill=0, width=int(.8 * K))
    def wind(d):
        def gust(x0, x1, y, r, up):   # a straight gust whose end curls up or down
            pts = [(x0 + (x1 - x0) * i / 30, y) for i in range(31)]
            pts += [(x1 + r * math.sin(t / 10), y + up * (r - r * math.cos(t / 10))) for t in range(46)]
            for i, (x, y_) in enumerate(pts):
                w = .75 * min(1, .35 + i / 24); d.ellipse(P((x - w, y_ - w), (x + w, y_ + w)), fill=255)
        gust(10, 18.2, 14.6, 2.7, -1); gust(12, 17.4, 17.4, 2.0, 1)
    def stone(d):
        d.polygon(P((16, 8), (21.4, 14.2), (10.6, 14.2)), fill=255)          # Gnome's pointed hat over a cut stone
        d.polygon(P((11.4, 15.4), (20.6, 15.4), (21.4, 18.6), (18.6, 21.8), (13.4, 21.8), (10.6, 18.6)), fill=255)
        d.line(P((13.6, 15.4), (16, 18.4), (15, 21.8)), fill=0, width=int(.8 * K)); d.line(P((16, 18.4), (20.6, 17.6)), fill=0, width=int(.8 * K))
    return mask(dict(salamander=flame, undine=drop, sylph=wind, gnome=stone)[name])


LOOK = dict(  # sign light, sign dark, rollers light, dark, knob
    salamander=((255, 236, 150), (236, 74, 24), (150, 44, 30), (74, 14, 18), (255, 190, 80)),
    undine=((190, 246, 255), (34, 120, 226), (40, 84, 150), (14, 32, 80), (170, 226, 255)),
    sylph=((226, 255, 196), (44, 176, 104), (42, 122, 84), (12, 54, 46), (190, 255, 190)),
    gnome=((255, 228, 150), (176, 112, 40), (112, 80, 48), (52, 34, 24), (232, 184, 96)))


def paint(name):
    hi, lo, r1, r2, knob = LOOK[name]; rnd = random.Random(name)
    im = Image.new('RGBA', (N * K, N * K))
    edge = [(7.4, 5), (24.6, 5)] + [(24.6 + rnd.uniform(-.7, .3), y) for y in range(8, 25, 3)] + [(24.6, 26), (7.4, 26)] + [(7.4 + rnd.uniform(-.3, .7), y) for y in range(23, 7, -3)]
    paper = mask(lambda d: d.polygon(P(*edge), fill=255))
    fill(im, paper, (250, 232, 190), (206, 168, 112))
    shade = Image.new('L', im.size); d = ImageDraw.Draw(shade)             # paper darkens to its sides and under the rollers
    for x in range(im.width): d.line([(x, 0), (x, im.height)], fill=int(110 * min(1, abs(x / K - 15) / 9.6) ** 3))
    d.rectangle(P((0, 7), (32, 8.6)), fill=105)
    im = Image.composite(Image.composite(Image.new('RGBA', im.size, (120, 74, 44, 255)), im, shade), im, paper)
    m = sign(name)
    glow = ImageChops.multiply(m.filter(ImageFilter.GaussianBlur(1.6 * K)).point(lambda v: min(255, int(v * 1.1))), paper)
    im.paste(Image.new('RGBA', im.size, lo + (255,)), (0, 0), glow.point(lambda v: int(v * .55)))
    im.paste(Image.new('RGBA', im.size, tuple(c // 3 for c in lo) + (255,)), (0, 0), m.filter(ImageFilter.MaxFilter(2 * (K // 3) + 1)))
    fill(im, m, hi, lo)
    for y in (4.6, 26.2):                                                   # rollers with knobs
        fill(im, mask(lambda d: d.rounded_rectangle(P((5, y - 2.1), (27, y + 2.1)), 2 * K, fill=255)), r1, r2)
        ImageDraw.Draw(im).line(P((6.5, y - 1), (25.5, y - 1)), fill=tuple(min(255, c + 70) for c in r1) + (255,), width=K // 2)
        for x in (4.2, 27.8): fill(im, mask(lambda d: d.ellipse(P((x - 1.7, y - 1.7), (x + 1.7, y + 1.7)), fill=255)), knob, tuple(c // 2 for c in knob))
        for x in (10, 22): ImageDraw.Draw(im).line(P((x, y - 2), (x, y + 2)), fill=knob + (255,), width=int(.8 * K))
    s = im.resize((N, N), Image.BOX)
    a = s.getchannel('A').point(lambda v: 255 if v > 110 else 0); s.putalpha(a)
    dark = tuple(c // 3 for c in r2)
    out = Image.new('RGBA', (N, N)); grow = a.filter(ImageFilter.MaxFilter(3))
    out.paste(Image.new('RGBA', (N, N), dark + (255,)), (0, 0), grow); out.alpha_composite(s)
    return out


if __name__ == '__main__':
    for n in LOOK: paint(n).save('%s/spirit_scroll_%s.png' % (sys.argv[1], n), optimize=True)
