"""Paints the Mistwalker's two pictures: magic_sign_mistwalker.png (the rain sign, white on clear; its four corners hold a ripple, a drop, a feather and a wisp) and magic_kit_mistwalker.png (the sheet of the heron and the reeds, pixel by pixel).
  python3 -B paint.py <folder>"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
OUT = sys.argv[1]; tau = 2 * math.pi
# ------------------------------------------------------------------ the sign: a hat's brim seen from above, a ring of rain written in strokes, and in the middle one drop that has fallen between lines of fog
S = 8; N = 256 * S; C = N / 2; im = Image.new("L", (N, N)); d = ImageDraw.Draw(im); U = C * .925
P = lambda a, r: (C + math.cos(a) * r * U, C + math.sin(a) * r * U)
def ring(r, w, a0=0, a1=360): R = r * U; d.arc((C - R, C - R, C + R, C + R), a0, a1, 255, int(w * S))
def line(*p, w=1.6): d.line([q for q in p], 255, int(w * S), joint="curve"); [d.ellipse((x - w * S / 2, y - w * S / 2, x + w * S / 2, y + w * S / 2), 255) for x, y in (p[0], p[-1])]
def curve(f, n=24, w=1.6): line(*[f(i / n) for i in range(n + 1)], w=w)
def drop(a, r, size, fill=True, w=1.4):
    """a drop with its point to the rim"""
    x, y = P(a, r); s = size * U; u = (math.cos(a), math.sin(a)); v = (-u[1], u[0]); pts = []
    for i in range(49): g = tau * i / 48; h = math.cos(g); b = math.sin(g) * (1 - max(0, h)) ** .62 * .62; pts.append((x + u[0] * h * s + v[0] * b * s, y + u[1] * h * s + v[1] * b * s))
    d.polygon(pts, 255) if fill else d.line(pts, 255, int(w * S), joint="curve")
ring(1., 2.2); ring(.955, 1.0)
for k in range(12):                                            # the brim: straw laid over and under
    a = tau * k / 12
    for j in range(5): q = a + (j - 2) * .05; line(P(q - .03, .945), P(q + .03, .855), w=1.2)
    ring(.90, 1.4, math.degrees(a) + 9.5, math.degrees(a) + 20.5)
ring(.845, 1.6)
glyphs = "drsfrdwrfsrw"                                          # drop, rain, reed, fog, wave
for k, g in enumerate(glyphs):
    a = tau * (k + .5) / 12; at = lambda x, y, a=a: P(a + x / .72, .715 + y)
    if g == "d": drop(a, .715, .062, False); line(at(0, -.045), at(0, -.04), w=2.2)
    if g == "r": [line(at(-.05 + .05 * i, .055 - .02 * (i % 2)), at(-.075 + .05 * i, -.05 + .03 * (i % 2)), w=1.7) for i in range(3)]
    if g == "s": line(at(0, -.06), at(0, .065)); curve(lambda t, at=at: at(.055 * t ** .6, -.03 + .085 * t)); curve(lambda t, at=at: at(-.055 * t ** .6, -.05 + .085 * t))
    if g == "f": [line(at(-.055 + .012 * i, .045 - .045 * i), at(.055 - .012 * i, .045 - .045 * i)) for i in range(3)]
    if g == "w": [curve(lambda t, at=at, j=j: at(-.06 + .12 * t, .028 - .055 * j + .017 * math.sin(tau * t))) for j in range(2)]
    b = tau * k / 12; line(P(b, .685), P(b, .745), w=1.1)
ring(.605, 1.8); ring(.565, .9)
for k in range(3):                                             # ripples that are not closed: the fog goes through them
    a = 120 * k + 30; ring(.47, 1.7, a + 14, a + 106); ring(.375, 1.3, a - 40, a + 40); drop(math.radians(a), .47, .062)
    q = math.radians(a + 60); curve(lambda t: P(q + .20 * t * t, .60 - .30 * t), w=1.5); curve(lambda t: P(q - .20 * t * t, .60 - .24 * t), w=1.2)
for s in (1, -1):
    for j, (y, w) in enumerate(((.10, .30), (.17, .22), (.24, .12))): line((C - w * U, C + s * y * U), (C - w * U * .25, C + s * y * U), w=1.6 - .2 * j); line((C + w * U * .1, C + s * y * U), (C + w * U, C + s * y * U), w=1.6 - .2 * j)
line((C - .345 * U, C), (C - .10 * U, C), w=1.8); line((C + .10 * U, C), (C + .345 * U, C), w=1.8); d.ellipse((C - .05 * U, C - .05 * U, C + .05 * U, C + .05 * U), 255); ring(.085, 1.0)
sharp = np.asarray(im.resize((256, 256), Image.LANCZOS), float) / 255; glow = np.asarray(im.resize((256, 256), Image.LANCZOS).filter(ImageFilter.GaussianBlur(3)), float) / 255; a = np.clip(sharp * .97 + glow * .42, 0, 1)
y, x = np.mgrid[0:256, 0:256]; r = np.hypot(x - 127.5, y - 127.5); a[r > 123.5] = 0
g = np.mgrid[0:34, 0:34]; Y, X = (g[0] - 16.5) / 16.5, (g[1] - 16.5) / 16.5; q = np.hypot(X, Y); an = np.arctan2(Y, X); bump = lambda x, c, w: np.exp(-((x - c) / w) ** 2)
ripple = np.clip(bump(q, .84, .085) * (.86 + .14 * np.sin(an * 3)) + .62 * bump(q, .56, .07) * (.8 + .2 * np.sin(an * 2 + 1)) + .4 * bump(q, .28, .07), 0, 1) * (q < .99)
t = (Y + 1) / 2; wide = .60 * np.sin(np.pi * np.clip(t, 0, 1) ** 2.1); body = np.clip((wide - np.abs(X)) * 7, 0, 1); dropp = body * (.42 + .5 * np.clip(1 - (wide - np.abs(X)) * 3.2, 0, 1) + .75 * bump(np.hypot((X + .2) * 1.3, Y - .32), 0, .2)); dropp = np.clip(dropp, 0, 1)
fw = .42 * np.sin(np.pi * np.clip(t, 0, 1) ** .8) ** .8; feather = np.clip((fw - np.abs(X + .12 * np.sin(t * 3))) * 8, 0, 1) * (.5 + .22 * np.sin((np.abs(X) * 1.1 + Y) * 26)) + bump(X + .12 * np.sin(t * 3), 0, .06) * (np.abs(Y) < .95); feather = np.clip(feather, 0, 1)
wisp = np.clip(bump(Y + .22 * np.sin(X * 3.2), 0, .22) * np.clip(1.15 - np.abs(X) ** 2 * 1.15, 0, 1), 0, 1)
for (oy, ox), p in (((0, 0), ripple), ((0, 222), dropp), ((222, 0), feather), ((222, 222), wisp)): a[oy:oy + 34, ox:ox + 34] = p
Image.fromarray(np.dstack([np.full((256, 256, 3), 255), np.round(a * 255)]).astype("uint8"), "RGBA").save(os.path.join(OUT, "magic_sign_mistwalker.png"))
# ------------------------------------------------------------------ the sheet, 128 x 128. Colours in steps, no blur
R = np.random.RandomState(7); A = np.zeros((128, 128, 4), "uint8"); H = lambda h: (h >> 16 & 255, h >> 8 & 255, h & 255, 255)
SLATE = [H(c) for c in (0x3A4A60, 0x4E627C, 0x687F9A, 0x86A0B8, 0xA9C1D3, 0xCFE0EA)]; WHITE = [H(c) for c in (0x9FB4C6, 0xBFD0DD, 0xDCE8EF, 0xF4FAFD)]; INK = [H(c) for c in (0x1A2436, 0x26344A, 0x35475F)]
def put(x, y, c): A[y % 128, x % 128] = c
def pick(ramp, v): return ramp[int(max(0, min(len(ramp) - 1, v)))]
for y in range(32):                                            # 0,0 64x32: small feathers in rows, each with a pale edge
    for x in range(64):
        row = y // 5; fx = (x + (row % 2) * 4) % 8 - 3.5; fy = y % 5; edge = fy >= 4 - (abs(fx) > 2.2) - (abs(fx) > 3.2); v = 2 + .5 * (row % 3 == 1) + (R.rand() < .10); put(x, y, pick(SLATE, 4 if edge and R.rand() < .85 else v - (fy == 0) - (abs(fx) < .6) * (fy < 3)))
for y in range(32):                                            # 64,0 64x32: the neck, u round it (0 = back), v along it: grey behind, white in front with two rows of black strokes
    for x in range(64):
        f = 1 - abs(x - 31.5) / 32; c = pick(SLATE, 2 + 2.4 * f + (R.rand() < .12)) if f < .55 else pick(WHITE, 1 + 2.6 * (f - .5) * 2 + (R.rand() < .15))
        if .80 < f < .93 and (y + (x > 32) * 2) % 6 < 3: c = pick(INK, 1 + (y % 6 == 0))
        put(64 + x, y, c)
for x in range(64):                                            # 0,32 64x48: the open wing, u = from the shoulder to the tip, v = from the front edge to the ends of the feathers (cut out)
    for y in range(48):
        k = (x + 1.5 * (y / 48)) % 8; e = abs(k - 3.5) / 4; long_ = 47 - 6 * e ** 3 * 2.2 - (5 if (x // 8) % 2 else 0) * (x < 40) - 8 * max(0, (24 - x) / 24)
        if y > long_: continue
        if y < 3: c = pick(WHITE, 1 + (y == 1))
        elif y < 14: row = (y - 3) // 4; fx = (x + row % 2 * 3) % 6 - 2.5; c = pick(SLATE, 4 if (y - 3) % 4 == 3 - (abs(fx) > 2) else 3 - (abs(fx) < .6))
        elif y < 24: fx = (x + 2) % 7 - 3; c = pick(SLATE, 4 if y >= 23 - abs(fx) * .8 else 2 + (abs(fx) < .6))
        else: c = pick(INK, 0 if e > .86 else 2) if x > 18 else pick(SLATE, 1 - (e > .86)); c = pick(SLATE, 1 + (x < 30)) if k in (3, 3.5) or abs(k - 3) < .55 else c
        put(x, 32 + y, c)
for y in range(32):                                            # 64,32 12x32 legs: horn plates
    for x in range(12): put(64 + x, 32 + y, H((0x59604A, 0x77805E, 0x959E78)[(1 + (x in (4, 5, 6))) if y % 4 else 0]))
for x in range(40):                                            # 80,32 40x10 beak, root at the left
    for y in range(10): v = (y < 5) + (y in (1, 2)); put(80 + x, 32 + y, H((0x8C7A4A, 0xB9A263, 0xE2CE8E)[v]) if y != 5 else H(0x4C4430)); x > 32 and y != 5 and put(80 + x, 32 + y, H((0x5C5644, 0x787058, 0x787058)[v]))
for x in range(32):                                            # 80,44 32x20 the side of the head, forehead at the right: white, a black band from the eye back
    for y in range(20):
        c = pick(WHITE, 3 - (y > 13) - (R.rand() < .15)); band = abs(y - 6 - (x < 14) * (14 - x) * .12) < 2.6 - .05 * abs(x - 12)
        if band and x < 24: c = pick(INK, 1 + (R.rand() < .3))
        put(80 + x, 44 + y, c)
for x, y, c in ((23, 7, 0xF6D35A), (24, 7, 0xF6D35A), (23, 8, 0xF6D35A), (24, 8, 0x10131C), (25, 7, 0xF6D35A), (25, 8, 0xF6D35A), (24, 6, 0x10131C), (23, 6, 0x10131C), (25, 6, 0x10131C)): put(80 + x, 44 + y, H(c))
for x in range(32):                                            # 80,66 32x8 crest plumes, root at the left
    for y in range(8): put(80 + x, 66 + y, pick(INK, (y in (3, 4)) + (x > 24)))
for x in range(128):                                           # 0,84 128x12 a reed leaf along its length, root at the left; 0,98 128x6 a stem
    k = x / 127
    for y in range(12): v = 1 + 2.2 * k + (y == 5) * 1.2 - (y in (0, 11)) + (R.rand() < .12); put(x, 84 + y, pick([H(c) for c in (0x2E4A34, 0x41663F, 0x5C8650, 0x7DA765, 0xA3C583, 0xC9DDA4)], v))
    for y in range(6): put(x, 98 + y, pick([H(c) for c in (0x4A6A3E, 0x6B8E52, 0x90B06C)], (y in (2, 3)) + (x % 32 != 0) * (y != 5)))
for y in range(16):                                            # 0,108 32x16 the cattail's velvet
    for x in range(32): put(x, 108 + y, pick([H(c) for c in (0x4A2C1E, 0x643C27, 0x7F4F33, 0x9C6A46)], 1 + (R.rand() < .35) + (R.rand() < .12) - (R.rand() < .2) + (x % 8 in (3, 4))))
for y in range(20):                                            # 40,106 40x20 long hanging plumes of the breast (cut out)
    for x in range(40):
        k = x % 5
        if y <= 19 - abs(k - 2) * 4 - (x // 5) % 3 * 2: put(40 + x, 106 + y, pick(WHITE, 1 + (k == 2) + (y < 6)))
# the alpha is a height map, as in every picture of the magic: things burn away along it. The shader darkens low places, so the colours are lifted there
low = np.kron(R.rand(33, 33), np.ones((4, 4)))[:128, :128]; high = (.46 + .54 * np.clip(.62 * (low + np.roll(low, (2, 2), (0, 1))) / 1.24 * 1.0 + .42 * R.rand(128, 128) - .02, 0, 1)); on = A[..., 3] > 0
A[..., :3] = np.clip(A[..., :3] * .93 / (.35 + .65 * high)[..., None], 0, 255); A[..., 3] = np.where(on, np.round(high * 255), 0)
Image.fromarray(A, "RGBA").save(os.path.join(OUT, "magic_kit_mistwalker.png"))
