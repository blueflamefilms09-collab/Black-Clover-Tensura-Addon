"""Paints the two pictures of the Ironvine Duelist's magic, pixel by pixel:  python3 -B paint.py <folder>
magic_kit_ironvine.png (128 x 128): the sheet of the solid things; its alpha is the height by which they burn away. magic_sign_ironvine.png (256 x 256, white): the casting sigil: two twined vines with thorns, a band of letters made of blades and buds, a rose of five petals crossed by the rapier in its ring guard."""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw
OUT = sys.argv[1]; R = np.random.RandomState(11); tau = 2 * math.pi
hx = lambda h: np.array([h >> 16 & 255, h >> 8 & 255, h & 255], float)
def ramp(cols, v): cols = [hx(c) for c in cols]; return cols[max(0, min(len(cols) - 1, int(v)))]
STEEL = (0x3E4A5A, 0x5C6B7E, 0x8493A6, 0xAFBCCB, 0xD6E0EA, 0xF6FBFF); PATINA = (0x1E3F40, 0x2F5F5C, 0x468479, 0x69A898, 0x97CDBC, 0xCDEFE2); BARK = (0x27323A, 0x3A4A52, 0x54676C, 0x748C8C, 0x9DB8B2, 0xCFE4DC); EARTH = (0x3A2A20, 0x533C2C, 0x6E523C, 0x8A6A4E)
im = np.zeros((128, 128, 4))
def put(x0, y0, w, h, f):
    n = R.rand(h, w)
    for y in range(h):
        for x in range(w): c, a = f(x, y, n[y, x]); im[y0 + y, x0 + x] = (*c, a)
def petal(cols, back):
    def f(x, y, n):
        u, v = (x + .5) / 32 * 2 - 1, 1 - (y + .5) / 32                         # v: 0 foot, 1 rim
        s = 1.0 + 2.6 * v + .6 * math.cos(u * 2.2); vein = abs((abs(u) * 5.2 * (1.25 - .5 * v) + .35 * math.sin(v * 5)) % 1 - .5) < .13
        if vein: s -= .9
        if abs(u) < .06: s += .7 if back else -.8
        if y < 2 or (y < 3 and x % 5 == 1): s = 5
        s += (n > .93) * .7 - (n < .07) * .7; return ramp(cols, s + .5), 255 * (.62 + .30 * v + .08 * n)
    return f
put(0, 0, 32, 32, petal(STEEL, False)); put(32, 0, 32, 32, petal(PATINA, True))
def leaf(x, y, n):
    u, v = abs((x + .5) / 24 * 2 - 1), 1 - (y + .5) / 32; s = 2.2 + 1.6 * v; rib = (v * 8 - u * 2.6) % 1
    if rib < .22: s += 1.2
    if u < .1: s = 5
    elif u > .86: s = 4.4
    return ramp(PATINA, s + (n > .94) - (n < .06)), 255 * (.64 + .28 * v + .08 * n)
put(64, 0, 24, 32, leaf)
def blade(x, y, n):
    u, v = (x + .5) / 16, 1 - (y + .5) / 64; s = 2.6 + .8 * v
    if u > .80: s = 5
    elif u > .70: s = 4.2
    elif .12 < u < .26: s = 1.2
    elif (y + int(u * 9)) % 9 == 0: s -= .8                                    # the smith's lines run across it
    return ramp(STEEL, s + (n > .88) - (n < .10)), 255 * (.66 + .26 * v + .08 * n)
put(88, 0, 16, 64, blade)
def bark(x, y, n):
    k = (x + y * .5) % 16; s = (0.6, 1.5, 2.2, 3.0, 3.6, 4.2, 3.2, 2.4, 1.7, 1.0, .4, 1.4, 2.0, 2.6, 2.2, 1.4)[int(k)]
    c = ramp(PATINA if (x * 7 + y * 3) % 29 < 5 or n > .9 else BARK, s); return c, 255 * (.70 + .22 * n)
put(0, 32, 32, 32, bark)
def bloom(x, y, n):
    u, v = x - 7.5, y - 7.5; r = math.hypot(u, v); a = math.atan2(v, u); s = 5 if r < 2 else 1 if r < 3 else 2.4 + 1.6 * math.cos(6 * a) + .15 * r; return ramp(STEEL if r >= 3 else PATINA, s), 255 * (.8 + .15 * n)
put(32, 32, 16, 16, bloom); put(48, 32, 16, 16, lambda x, y, n: (ramp(EARTH, n * 4), 255 * (.7 + .28 * n)))
put(64, 32, 16, 16, lambda x, y, n: (hx(0xFFFFFF), 255 * (.55 + .45 * (1 - abs(y - 7.5) / 8))))                    # the glow of a rim
put(32, 48, 24, 16, lambda x, y, n: (ramp(STEEL, 1.4 + (2.4 if y in (1, 2) else 0) + (y in (7, 8)) * 1.6 - (y > 12) + (n > .9)), 255 * (.8 + .15 * n)))      # a flat iron bar
Image.fromarray(im.clip(0, 255).astype(np.uint8), "RGBA").save(os.path.join(OUT, "magic_kit_ironvine.png"))

# ------------------------------------------------------------------ the sigil, drawn at 1536 and made small
N = 1536; C = N / 2; pic = Image.new("L", (N, N)); d = ImageDraw.Draw(pic)
at = lambda r, a: (C + r * C * math.sin(a), C - r * C * math.cos(a))
def line(p, w): w = int(w); d.line(p, fill=255, width=w, joint="curve"); [d.ellipse((x - w / 2, y - w / 2, x + w / 2, y + w / 2), fill=255) for x, y in (p[0], p[-1])]
def ring(r, w): line([at(r, tau * i / 240) for i in range(241)], w)
# 1: two vines twined, thorns outside, small leaves inside (1 .. .805)
for s in (1, -1): line([at(.905 + .045 * s * math.sin(14 * a), a) for a in np.linspace(0, tau, 900)], 13)
for i in range(28):
    a = tau * i / 28; q = .905 + .045
    if i % 2: d.polygon([at(q - .02, a - .035), at(q - .02, a + .02), at(q + .045, a + .055)], fill=255)
    else: d.polygon([at(.862, a - .012), at(.835, a + .035), at(.812, a + .075), at(.838, a + .062), at(.866, a + .024)], fill=255)
ring(.79, 6)
# 2: the letters, made of blades, buds and tendrils (.805 .. .595)
for i in range(14):
    a = tau * i / 14; o = lambda r, x: at(r, a + x / r); w = 10
    k = i % 7; line([o(.635, 0), o(.755, 0)], w)
    if k == 0: d.polygon([o(.775, 0), o(.715, -.028), o(.695, 0), o(.715, .028)], fill=255); line([o(.655, -.04), o(.655, .04)], w)
    elif k == 1: line([o(.755, 0), o(.735, .04), o(.70, .045), o(.69, 0)], w)
    elif k == 2: line([o(.64, 0), o(.66, .045), o(.70, .05)], w); line([o(.69, 0), o(.71, -.045), o(.75, -.05)], w)
    elif k == 3: d.ellipse((*(np.array(o(.70, 0)) - 26), *(np.array(o(.70, 0)) + 26)), outline=255, width=9)
    elif k == 4: line([o(.72, -.045), o(.755, 0), o(.72, .045)], w); line([o(.67, -.045), o(.705, 0), o(.67, .045)], w)
    elif k == 5: line([o(.645, -.045), o(.645, .045)], w); line([o(.755, 0), o(.72, -.045), o(.69, -.03)], w)
    else: line([o(.70, -.045), o(.70, .045)], w); d.polygon([o(.665, .03), o(.65, .05), o(.632, .03), o(.65, .012)], fill=255)
    b = a + tau / 28; x, y = at(.70, b); d.ellipse((x - 9, y - 9, x + 9, y + 9), fill=255)
ring(.603, 7)
# 3: the rose: five petals, five between them, a turned heart; the rapier through it
for q, r0, r1, wd in ((0, .17, .555, .60), (.5, .14, .40, .55)):
    for i in range(5):
        a = tau * (i + q) / 5; p = [at(r0 + (r1 - r0) * math.sin(math.pi * min(1, f * 1.0)) ** .62 * (1 - .10 * math.exp(-((f - .5) / .07) ** 2)), a + wd * (f - .5) * 2 * (.55 + .5 * math.sin(math.pi * f))) for f in np.linspace(0, 1, 60)]; line(p, 9 if q == 0 else 8)
        if q == 0: line([at(.40 + .11 * f, a) for f in (0, 1)], 6); [line([at(.42, a + s * .10), at(.49, a + s * .16)], 5) for s in (1, -1)]
line([at(.02 + .115 * f, f * 2.3 * tau) for f in np.linspace(0, 1, 120)], 8)
g = Image.new("L", (N, N)); keep = d; d = ImageDraw.Draw(g); d.polygon([(C, C - .60 * C), (C - 30, C - .50 * C), (C - 24, C + .20 * C), (C + 24, C + .20 * C), (C + 30, C - .50 * C)], fill=255); d.ellipse((C - 150, C + .17 * C, C + 150, C + .29 * C), fill=255); pic.paste(0, mask=g); d = keep
line([(C, C - .585 * C), (C - 13, C - .49 * C), (C - 11, C + .20 * C)], 8); line([(C, C - .585 * C), (C + 13, C - .49 * C), (C + 11, C + .20 * C)], 8)
d.ellipse((C - 135, C + .18 * C, C + 135, C + .28 * C), outline=255, width=11); line([(C, C + .23 * C), (C, C + .46 * C)], 20); d.ellipse((C - 24, C + .46 * C, C + 24, C + .46 * C + 48), fill=255)
a = np.asarray(pic.resize((256, 256), Image.LANCZOS)); o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = a; Image.fromarray(o, "RGBA").save(os.path.join(OUT, "magic_sign_ironvine.png"))
