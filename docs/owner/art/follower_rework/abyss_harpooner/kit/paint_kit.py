"""Paints the two pictures of the Abyss Harpooner's magic: magic_kit_harpooner.png (the sheet of the solid things, 256x256) and magic_sign_harpooner.png (the sigil, white on transparent).
  python3 -B paint_kit.py <folder of the pictures>
The alpha of the sheet says what is there (0 = cut out)."""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
# where a thing lies on the sheet: x, y, wide, high
AT = {"rust": (0, 0, 64, 64), "iron": (64, 0, 32, 32), "brass": (96, 0, 32, 32), "wood": (128, 0, 64, 64), "sail": (192, 0, 64, 64), "chain": (64, 32, 16, 32), "rope": (80, 32, 8, 32), "wrap": (88, 32, 8, 32), "bone": (96, 32, 32, 32),
      "hide": (0, 64, 64, 64), "arm": (64, 64, 64, 64), "net": (128, 64, 48, 48), "tooth": (176, 64, 8, 32), "eye": (184, 64, 24, 24), "light": (208, 64, 16, 16), "cork": (224, 64, 16, 16), "lead": (240, 64, 16, 16), "feather": (208, 80, 16, 48), "weed": (224, 80, 16, 48), "float": (240, 80, 16, 16), "shell": (240, 96, 16, 16), "mouth": (240, 112, 16, 16),
      "tip": (128, 112, 48, 16), "gum": (176, 96, 32, 16), "rib": (176, 112, 32, 16),
      "red": (0, 128, 32, 32), "rose": (32, 128, 32, 32), "orange": (64, 128, 32, 32), "violet": (96, 128, 32, 32), "brain": (128, 128, 32, 32), "fan": (160, 128, 48, 48), "stem": (208, 128, 16, 48), "fish": (224, 128, 32, 24), "fin": (224, 152, 32, 24),
      "plate": (0, 160, 64, 32), "glass": (64, 160, 32, 32), "sand": (96, 160, 32, 32), "lamp": (128, 160, 32, 32),
      "drop": (0, 192, 32, 32), "bubble": (32, 192, 32, 32), "foam": (64, 192, 64, 64), "crystal": (128, 192, 32, 64), "ripple": (192, 192, 64, 64), "coat": (160, 192, 32, 32), "wreck": (160, 224, 32, 32), "mist": (0, 224, 32, 32), "plain": (32, 224, 32, 32)}
H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), float); P = np.zeros((256, 256, 4)); S = 0
def blobs(w, h, step, seed):
    g = np.random.RandomState(seed).rand(h // step + 3, w // step + 3); y, x = np.mgrid[0:h, 0:w] / step; i, j = y.astype(int), x.astype(int); f, e = y - i, x - j; f, e = f * f * (3 - 2 * f), e * e * (3 - 2 * e)
    return (g[i, j] * (1 - e) + g[i, j + 1] * e) * (1 - f) + (g[i + 1, j] * (1 - e) + g[i + 1, j + 1] * e) * f
def put(name, n, ramp, alpha=None):
    x, y, w, h = AT[name]; c = np.array([H(r) for r in ramp]); P[y:y + h, x:x + w, :3] = c[np.clip(np.round(n), 0, len(ramp) - 1).astype(int)]; P[y:y + h, x:x + w, 3] = 255 if alpha is None else alpha
def grid(name): x, y, w, h = AT[name]; Y, X = np.mgrid[0:h, 0:w]; return w, h, X, Y
def spot(name, x, y, w, h, col): a, b, *_ = AT[name]; P[b + y:b + y + h, a + x:a + x + w, :3] = H(col)
RUST = (0x24140F, 0x3A1F14, 0x56301C, 0x7A4424, 0x9A5C2E, 0xB97C42); BRASS = (0x4A2C14, 0x7C4C1C, 0xB0742A, 0xD9A344, 0xF5D583); IRON = (0x161314, 0x2A2524, 0x443C38, 0x6A5E54, 0x9C8D7B); BONE = (0x7E6E54, 0xA8977A, 0xC8B799, 0xDDCDAE, 0xEADFC6)
WOOD = (0x1E1612, 0x33251B, 0x4B3626, 0x644A33, 0x7E6144, 0x978058); SEA = (0x0F3D3F, 0x17605B, 0x23877A, 0x3CB39C, 0x8EEAD2, 0xE4FFF6)
def sheet():
    n = 2.4 + (blobs(64, 64, 14, 1) - .5) * 3 + (blobs(64, 64, 4, 2) - .5) * 1.6; n[blobs(64, 64, 9, 3) > .74] = 0; put("rust", n, RUST); g = np.random.RandomState(4)
    for _ in range(12): spot("rust", g.randint(2, 60), g.randint(2, 60), 2, 2, 0x4C6E62)
    put("iron", 1.8 + (blobs(32, 32, 7, 5) - .5) * 3, IRON); n = 2.2 + (blobs(32, 32, 10, 6) - .5) * 2.2; n[::16] = 4; n[15::16] = 0; put("brass", n, BRASS)
    w, h, X, Y = grid("wood"); n = 2.8 + (blobs(64, 64, 3, 7) - .5) * .8 + (blobs(4, 64, 2, 8).repeat(16, 1) - .5) * 1.2 + (np.random.RandomState(9).rand(8)[Y // 8] - .5) * 2.0; n[Y % 8 == 0] = 0; n[Y % 8 == 1] += 1; n[(X + Y // 8 * 23) % 37 == 0] = 0; put("wood", n, WOOD)
    for i in range(8): spot("wood", (i * 23 + 3) % 62, i * 8 + 3, 1, 2, 0x9C8D7B)
    a, b, *_ = AT["wood"]; m = blobs(64, 64, 9, 10) > .72; P[b:b + 64, a:a + 64][m & (n > 0), :3] = P[b:b + 64, a:a + 64][m & (n > 0), :3] * .45 + H(0x3E6A52) * .55
    # the torn sail: v 0 = its upper edge; long holes at the lower one, a pale anchor on it
    w, h, X, Y = grid("sail"); n = 2.5 + (blobs(64, 64, 16, 11) - .5) * 2 + .7 * np.sin(X * .8 + blobs(64, 64, 20, 12) * 5); al = np.full((64, 64), 255.); low = 40 + 15 * blobs(64, 1, 7, 13)[0] + 10 * (np.abs(np.sin(np.arange(64) * .43)) > .55); al[Y > low[X]] = 0; al[(blobs(64, 64, 8, 14) > .79) & (Y > 16)] = 0; n[0:2] = 4; n[:, 0] = n[:, -1] = 0; n[(X % 16 == 0)] -= 1
    im = Image.new("L", (64, 64)); D = ImageDraw.Draw(im); D.line([(32, 11), (32, 35)], 255, 3); D.line([(24, 16), (40, 16)], 255, 2); D.arc((21, 18, 43, 38), 20, 160, 255, 3); D.ellipse((29, 6, 35, 12), outline=255, width=2); n[np.array(im) > 100] = 5
    edge = (al > 0) & (np.roll(al, -1, 0) == 0); n[edge] = 0; put("sail", n, (0x1C3A38, 0x2C524C, 0x426E62, 0x5C8A78, 0x7CA890, 0xD8F0D8), al)
    # two links of a chain, one from the front and one from the side
    im = Image.new("L", (16, 32)); D = ImageDraw.Draw(im); D.rounded_rectangle((3, 0, 12, 17), 4, outline=255, width=3); D.rectangle((6, 14, 9, 31), fill=255); a = np.array(im); w, h, X, Y = grid("chain"); n = 3.6 - np.abs(X - 6) * .35 - (Y > 14) * .4; put("chain", n, IRON[1:] + (0xD6C4A6,), a)
    w, h, X, Y = grid("rope"); n = 2.6 + 1.6 * np.sin((X + Y) * math.pi / 4) - np.abs(X - 3.5) * .25; put("rope", n, (0x3A2A1C, 0x5C452E, 0x816545, 0xA88A62, 0xC9AE84)); n = 1.6 + 1.3 * np.sin((X * .5 + Y) * math.pi / 3); put("wrap", n, (0x1C1111, 0x2E1B17, 0x4D2F22, 0x6E4531, 0xA98A5E))
    put("bone", 2.6 + (blobs(32, 32, 8, 15) - .5) * 3, BONE)
    # skin like wet leather: folds, warts, a few cold spots of light
    n = 2.0 + (blobs(64, 64, 12, 16) - .5) * 3 + (blobs(64, 64, 4, 17) - .5) * 1.4; n[np.abs(blobs(64, 64, 14, 18) - .5) < .022] = 0; put("hide", n, (0x0E1512, 0x1A2620, 0x2A3A30, 0x3D5142, 0x566E58, 0x7A947A)); g = np.random.RandomState(19)
    for _ in range(9): x, y = g.randint(2, 60, 2); spot("hide", x, y, 2, 1, 0x57C8A8)
    # an arm of the kraken: u goes round it, the suckers sit in the middle (u = 1/2), v runs along it and repeats
    w, h, X, Y = grid("arm"); n = 2.4 + (blobs(64, 64, 8, 20) - .5) * 2.6; d = np.abs(X - 31.5); n[d < 17] = 5 + (blobs(64, 64, 8, 21)[d < 17] - .5) * 1.4; put("arm", n, (0x260D14, 0x3E141E, 0x5C1F2A, 0x7E3036, 0xA04A44, 0xC98F74, 0xE2B898))
    im = Image.new("RGBA", (64, 64)); D = ImageDraw.Draw(im)
    for r in range(4):
        for s in (0, 1): x = 23 + 17 * s; y = 8 + 16 * r + 8 * s - 4; [D.ellipse((x - q, y - q, x + q, y + q), fill=c) for yy in (0,) for q, c in ((7, (110, 44, 48, 255)), (6, (244, 220, 190, 255)), (3.6, (150, 70, 66, 255)), (2, (70, 22, 30, 255)))]
    a = np.array(im, float); x, y, *_ = AT["arm"]; m = a[..., 3] > 100; P[y:y + 64, x:x + 64, :3][m] = a[..., :3][m]
    # the net: rope in diamonds, knots where it crosses; it repeats
    w, h, X, Y = grid("net"); u, v = (X + Y) % 16, (X - Y) % 16; du, dv = np.minimum(u, 16 - u), np.minimum(v, 16 - v); on = (du < 1.6) | (dv < 1.6); knot = (du + dv) < 5; n = np.where(knot, 3.4, 1.8 + ((X + 2 * Y) % 4 < 2) * 1.2); put("net", n, (0x4A3622, 0x6E5434, 0x9A7A50, 0xC4A474, 0xE8D0A0), np.where(on | knot, 255, 0))
    w, h, X, Y = grid("tooth"); put("tooth", 4.4 - Y / 9 + (np.abs(X - 3) < 1.5) * .8, (0x6E6448, 0xA89A70, 0xD0C69C, 0xECE6C8, 0xFFFFF0))
    w, h, X, Y = grid("eye"); r = np.hypot(X - 11.5, Y - 11.5); n = np.where(r < 3.2, 0, np.where(r < 8.5, 3 + (blobs(24, 24, 4, 22) - .5) * 1.5, 1.4)); n[(np.hypot(X - 8, Y - 7) < 1.8)] = 5; put("eye", n, (0x06100E, 0x3A4A3A, 0x6F8C6E, 0xA8C89A, 0xD8EEC0, 0xFFFFFF))
    put("light", np.zeros((16, 16)), (0xFFFFFF,)); put("cork", 1.8 + (blobs(16, 16, 3, 23) - .5) * 3, (0x6A4426, 0x8E6238, 0xB28652, 0xCFA672)); put("lead", 1.4 + (blobs(16, 16, 5, 24) - .5) * 2.4, (0x2E3438, 0x485056, 0x687278, 0x8E989C)); w, h, X, Y = grid("float"); put("float", np.where(Y < 8, 1, 3) + (X < 4) * .6, (0x7C1A16, 0xC43026, 0xE65A40, 0xE8E0CC, 0xFFFFFF))
    w, h, X, Y = grid("shell"); put("shell", 2 + 1.6 * np.cos(X * 1.6) - Y * .08, (0x5C5648, 0x8C8470, 0xBCB49C, 0xE4DCC6)); put("mouth", .6 + (blobs(16, 16, 5, 25) - .5) * 1.4, (0x120608, 0x2A0C12, 0x46161E))
    w, h, X, Y = grid("feather"); d = np.abs(X - 7.5); wide = 7.4 * np.sin(np.clip((Y + 3) / 46, 0, 1) * math.pi) ** .55; n = 2.4 + ((Y + d.astype(int)) % 4 < 1) * -1.2 + (d < 1) * 2.4; n[Y < 14] += 0; put("feather", n, (0x7A1410, 0xA82018, 0xD03A26, 0xEA6A44, 0xFFF0D0), np.where((d < wide) & ~(((Y + d.astype(int)) % 13 == 0) & (d > 3)), 255, 0)); a, b, *_ = AT["feather"]
    for y in range(4, 14): P[b + y, a:a + 16, :3] = np.where(P[b + y, a:a + 16, :3].sum(-1, keepdims=True) > 0, H(0xF2EAD8), 0)
    w, h, X, Y = grid("weed"); c = 7.5 + 2.4 * np.sin(Y * .26); d = np.abs(X - c); wide = 1.6 + 3.4 * np.abs(np.sin(Y * .33)); wide = wide * np.clip((47 - Y) / 14 + .25, 0, 1) ** .0 * np.clip((Y + 2) / 12, .2, 1); put("weed", 2 + (d < 1) * 2 - (d > wide - 1), (0x142E20, 0x1F4A30, 0x2F6A40, 0x4A8E52, 0x7CBC70), np.where(d < wide, 255, 0))
    put("tip", 1.5 + (blobs(48, 16, 5, 26) - .5) * 3, (0x1E5A50, 0x2F8A78, 0x54BCA0, 0x94E8CC)); put("gum", 1.6 + (blobs(32, 16, 5, 27) - .5) * 2.4, (0x3A1420, 0x5C2230, 0x843A46, 0xAA5C62)); put("rib", 2.8 + (blobs(32, 16, 5, 28) - .5) * 2, BONE)
    def polyps(name, ramp, seed): w, h, X, Y = grid(name); n = 1.9 + (blobs(32, 32, 7, seed) - .5) * 2; o = (X + (Y // 5 % 2) * 3) % 6; n[(o == 1) & (Y % 5 == 1)] = 5; n[(o == 1) & (Y % 5 == 2)] = 0; put(name, n, ramp)
    polyps("red", (0x6A1418, 0x9A2422, 0xC93E32, 0xE4604A, 0xF48A6C, 0xFFD2B8), 31); polyps("rose", (0x6E2A48, 0x9A4668, 0xC06A88, 0xDA8CA4, 0xEEB4C2, 0xFFE4E8), 32); polyps("orange", (0x8A3A0C, 0xB85A14, 0xE07E22, 0xF4A03C, 0xFFC468, 0xFFF0B8), 33); polyps("violet", (0x36205E, 0x523488, 0x7450B2, 0x9470D0, 0xB89AE8, 0xEADCFF), 34)
    f = blobs(32, 32, 6, 35) * 14; n = 2.6 + 2.2 * np.sin(f * 2.2); put("brain", n, (0x7A4A1A, 0xA86C28, 0xCC9040, 0xE6B45E, 0xF8DC94)); w, h, X, Y = grid("fan"); dx, dy = X - 23.5, 47.5 - Y; r = np.hypot(dx, dy); a = np.arctan2(dx, dy); al = ((np.abs(np.sin(a * 9 + blobs(48, 48, 12, 36) * 2)) < .34) | (np.sin(r * .95 + blobs(48, 48, 10, 37) * 4) > .66)) & (r < 43 + 5 * np.sin(a * 7)) & (np.abs(a) < 1.15); al |= (np.abs(dx) < 2.2) & (r < 26); put("fan", 1.4 + r / 18 + (blobs(48, 48, 5, 38) - .5), (0x4A1C5A, 0x742E84, 0xA048AC, 0xCC70C8, 0xF0A8E0), np.where(al, 255, 0))
    w, h, X, Y = grid("stem"); put("stem", 1 + (47 - Y) / 14 + (X % 5 == 0) * .8, (0x8A3E5A, 0xB85E72, 0xE08C8A, 0xF6BC9E, 0xE8FFD8)); w, h, X, Y = grid("fish"); n = 3.4 - np.abs(Y - 12) * .10 - (Y < 8) * 1.4 + ((X // 3 + Y // 3) % 2) * .5; put("fish", n, (0x0F4A4E, 0x1E7A74, 0x44B29C, 0x90E6C8, 0xE0FFF0)); spot("fish", 25, 9, 3, 3, 0x0A1A1C); spot("fish", 26, 9, 1, 1, 0xFFFFFF); w, h, X, Y = grid("fin"); put("fin", 2 + (Y % 4 == 0) * -1.4 + X / 24, (0x0F4A4E, 0x1E7A74, 0x44B29C, 0x90E6C8, 0xE0FFF0))
    w, h, X, Y = grid("plate"); n = 2.0 + (blobs(64, 32, 12, 39) - .5) * 2.2; n[0] = 4; n[-1] = 0; n[Y == 8] = 0; n[Y == 9] = 3.6; m = blobs(64, 32, 8, 40) > .76; put("plate", n, BRASS); a, b, *_ = AT["plate"]; P[b:b + 32, a:a + 64][m, :3] = P[b:b + 32, a:a + 64][m, :3] * .5 + H(0x4F8E7A) * .5
    for x in range(3, 64, 8): [spot("plate", x, y, 2, 2, 0xF5D583) or spot("plate", x, y + 2, 2, 1, 0x4A2C14) for y in (3, 26)]
    w, h, X, Y = grid("glass"); put("glass", 1.6 + ((X + Y) % 26 < 7) * 1.6 + (X + Y) / 40, (0x0C2E30, 0x14504C, 0x1F7A6C, 0x3CB39C, 0x9CF0D8)); put("sand", 2 + (blobs(32, 32, 3, 41) - .5) * 4, (0xA8895A, 0xC4A674, 0xDCC292, 0xF0DDB4)); w, h, X, Y = grid("lamp"); r = np.hypot(X - 15.5, Y - 15.5); put("lamp", 5 - r / 3.4, SEA[1:]); w, h, X, Y = grid("crystal"); d = np.abs(X - 15.5); put("crystal", 1.2 + (d > 11) * 2.4 + (d < 1.5) * -1 + (np.abs(blobs(32, 64, 9, 42) - .5) < .03) * 3, SEA)
    put("coat", 2 + (blobs(32, 32, 8, 43) - .5) * 2.4, (0x12302E, 0x1C4643, 0x255554, 0x34706A, 0x4E9084)); n = 1.4 + (blobs(32, 32, 4, 44) - .5) * 2; put("wreck", n, (0x0E0B0A, 0x1C1512, 0x2C211A, 0x40301F))
    # soft ones: a drop, a bubble, a heap of foam, the net of light under water
    s = 4; r32 = lambda: np.mgrid[0:32 * s, 0:32 * s][::-1] / s; X, Y = r32()
    def soft(name, col, al): x, y, w, h = AT[name]; q = np.concatenate([np.broadcast_to(col, al.shape + (3,)) * 1., al[..., None] * 255], -1); a = q[..., 3:]; q[..., :3] *= a; q = q.reshape(h, s, w, s, 4).mean((1, 3)); q[..., :3] /= np.maximum(q[..., 3:], 1e-3); q[..., :3][q[..., 3] < 1] = np.broadcast_to(np.asarray(col).reshape(-1, 3).mean(0), (int((q[..., 3] < 1).sum()), 3)); P[y:y + h, x:x + w] = q
    d = np.hypot((X - 16) / (.35 + .65 * np.clip((Y - 2) / 17, 0, 1)), np.maximum(0, np.abs(Y - 19) - np.where(Y < 19, 7, 0))); k = np.clip(d / 9.5, 0, 1)[..., None]; hi = np.exp(-((X - 12.5) ** 2 + (Y - 17) ** 2) / 5)[..., None]; soft("drop", (H(0x2C8C84) * (1 - k) + H(0xA8F0E0) * k ** 2 + H(0x10484C) * (k - k ** 2)) * (1 - hi) + 255 * hi, (d < 9.8) * 1.)
    r = np.hypot(X - 16, Y - 16); hi = np.exp(-((X - 11) ** 2 + (Y - 11) ** 2) / 6)[..., None]; soft("bubble", H(0xC8FFF0) * (1 - hi) + 255 * hi, np.clip(np.clip(1 - np.abs(r - 13.2) / 1.6, 0, 1) + hi[..., 0] + .22 * (r < 13), 0, 1))
    X, Y = np.mgrid[0:256, 0:256][::-1] / 4.; al = np.zeros((256, 256)); g = np.random.RandomState(45); sh = np.zeros((256, 256))
    for _ in range(46): a, q = g.rand() * 6.28, 20 * math.sqrt(g.rand()); x, y, z = 32 + math.cos(a) * q, 32 + math.sin(a) * q, g.uniform(4, 9) * (1.25 - q / 30); r = np.hypot(X - x, Y - y); m = r < z; al[m] = 1; sh[m] = (1 - r[m] / z) * .7 + .3 * (1 - (Y[m] - y) / z) * .5 + .2
    sh = np.clip(sh, 0, 1)[..., None]; soft("foam", H(0x6FB8AC) * (1 - sh) + H(0xF4FFFA) * sh, al)
    v = np.abs(blobs(64, 64, 10, 46) - .5) + 0; v2 = np.abs(blobs(64, 64, 14, 47) - .5); al = np.clip(1.15 - np.minimum(v, v2) * 13, 0, 1) * np.clip((32 - np.hypot(*(np.mgrid[0:64, 0:64] - 31.5))) / 8, 0, 1); x, y, *_ = AT["ripple"]; P[y:y + 64, x:x + 64, :3] = 255; P[y:y + 64, x:x + 64, 3] = al * 255
    # the reef gone white: the sea fan and a patch of polyps, over the corner of the light net (HarpoonerMoves.show, bleach)
    P[192:256, 192:256] = 0; x, y, *_ = AT["fan"]; c = P[y:y + 48, x:x + 48].copy(); g = c[..., :3].mean(-1, keepdims=True); c[..., :3] = np.clip(H(0xF6EFDF) * (.72 + g / 700) + 14, 0, 255); P[192:240, 192:240] = c
    x, y, *_ = AT["red"]; c = P[y:y + 16, x:x + 16].copy(); g = c[..., :3].mean(-1, keepdims=True); c[..., :3] = np.clip(H(0xF4ECDA) * (.74 + g / 520), 0, 255); P[192:208, 240:256] = c
    x, y, *_ = AT["mist"]; r = np.hypot(*(np.mgrid[0:32, 0:32] - 15.5)) / 15.5; P[y:y + 32, x:x + 32, :3] = 255; P[y:y + 32, x:x + 32, 3] = 255 * np.clip(1 - r, 0, 1) ** 1.2; put("plain", np.zeros((32, 32)), (0xFFFFFF,))
    Image.fromarray(P.clip(0, 255).astype(np.uint8), "RGBA").save(os.path.join(OUT, "magic_kit_harpooner.png"))

def sigil():
    """a compass rose, on it the anchor, and eight arms that curl out of it through the band of soundings"""
    N = 2048; k = N / 2; im = Image.new("L", (N, N)); D = ImageDraw.Draw(im); C = lambda p: (k + p[0] * k, k - p[1] * k); pol = lambda r, a: (r * math.sin(a), r * math.cos(a)); tau = math.tau
    def line(p, w): p = [C(q) for q in p]; D.line(p, 255, int(w * k), joint="curve"); [D.ellipse((q[0] - w * k / 2, q[1] - w * k / 2, q[0] + w * k / 2, q[1] + w * k / 2), fill=255) for q in p]
    def brush(p, w0, w1, ink=255): n = len(p); [D.ellipse((x - r, y - r, x + r, y + r), fill=ink) for i, q in enumerate(p) for (x, y), r in [(C(q), (w0 + (w1 - w0) * i / (n - 1)) * k)]]
    fill = lambda p, ink=255: D.polygon([C(q) for q in p], fill=ink); ring = lambda r, w: line([pol(r, tau * i / 180) for i in range(181)], w)
    ring(.955, .014); ring(.905, .006); ring(.60, .012); ring(.565, .005)
    for i in range(72):                                            # the degrees of a compass, rubbed off here and there
        a = tau * i / 72
        if i % 9: line([pol(.905, a), pol(.955 if i % 3 else .875, a)], .007)
    for i in range(16):                                            # soundings and old sea signs between the arms
        a = tau * (i + .5) / 16; q = lambda x, y: pol(.755 + y, a + x / .755); j = i * 5 % 8
        for s in ([(-.03, -.05), (-.03, .05), (.03, 0), (-.03, -.02)], [(0, -.055), (0, .055), (-.03, .02)], [(-.035, .03), (-.012, .05), (.012, .01), (.035, .03)], [(-.03, .045), (.03, .045), (0, -.05), (-.03, .045)], [(-.03, -.05), (.03, .05)], [(0, .05), (.035, 0), (0, -.05), (-.035, 0), (0, .05)], [(-.03, .05), (-.03, -.05), (.03, -.05), (.03, .01)], [(-.035, 0), (.035, 0)])[j:j + 1]: line([q(*p) for p in s], .012)
        if j in (4, 7, 1): b = C(q(.028, -.035)); D.ellipse((b[0] - 11, b[1] - 11, b[0] + 11, b[1] + 11), fill=255)
    for i in range(8):                                             # the arms: from the rose out to the rim, curling round at the end; a row of suckers on their inner side
        a = tau * i / 8; way = 1 if i % 2 else -1; p = []
        for f in np.linspace(0, 1, 90):
            if f < .68: g = f / .68; p.append(pol(.30 + .53 * g, a + way * .17 * math.sin(g * math.pi * 1.15)))
            else:
                g = (f - .68) / .32; c = pol(.79, a - way * .10); r = .062 * (1 - .72 * g); b = 1.0 - g * 5.2; o = pol(1, a); s = (math.cos(a), -math.sin(a)); p.append((c[0] + r * (o[0] * math.cos(b * 1) + s[0] * way * math.sin(b)), c[1] + r * (o[1] * math.cos(b) + s[1] * way * math.sin(b))))
        for j in range(1, 90):
            if math.dist(p[j], p[j - 1]) > .03: p[j - 1:j + 1] = [p[j - 1], *[tuple(np.array(p[j - 1]) * (1 - z) + np.array(p[j]) * z) for z in np.linspace(.1, .9, 8)], p[j]]
        brush(p, .052, .010, 0); brush(p, .034, .006)
        for j in range(4, 58, 7): brush([p[j]], .011 - .0001 * j, .011, 0) if len(p) > 1 and False else D.ellipse((*[C(p[j])[z] - 13 + j * .1 for z in (0, 1)], *[C(p[j])[z] + 13 - j * .1 for z in (0, 1)]), fill=0)
    D.ellipse((*C((-.345, .345)), *C((.345, -.345))), fill=0); ring(.345, .008)
    for i in range(16):                                            # the rose: long points for the four winds, half of each filled
        a = tau * i / 16; l = .56 if i % 4 == 0 else .42 if i % 2 == 0 else .30; b = .10 if i % 2 == 0 else .05
        if i % 2 and l < .345: line([pol(.345, a), pol(.40, a)], .008); continue
        s = (math.cos(a) * b * .6, -math.sin(a) * b * .6); m = pol(.20, a); t = pol(l, a); r = (m[0] + s[0], m[1] + s[1]); q = (m[0] - s[0], m[1] - s[1]); z = pol(.12, a); fill([z, r, t, q], 0); line([z, r, t, q, z], .007); fill([z, r, t])
    D.ellipse((*C((-.205, .205)), *C((.205, -.205))), fill=0); ring(.205, .010)
    line([(0, .115), (0, -.15)], .024); line([(-.065, .07), (.065, .07)], .018); ring_ = [(.032 * math.sin(tau * i / 24), .145 + .030 * math.cos(tau * i / 24)) for i in range(25)]; line(ring_, .011)
    line([(.125 * math.sin(a), -.03 - .125 * math.cos(a)) for a in np.linspace(-1.15, 1.15, 30)], .020)
    for s in (1, -1): fill([(s * .150, -.045), (s * .085, -.072), (s * .128, -.110)])
    im = im.transpose(Image.FLIP_TOP_BOTTOM); big = im.resize((256, 256), Image.LANCZOS); glow = im.filter(ImageFilter.GaussianBlur(12)).resize((256, 256), Image.LANCZOS); a = np.clip(np.array(big, float) * 1.15 + np.array(glow, float) * .4, 0, 255).astype(np.uint8); o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = a; Image.fromarray(o, "RGBA").save(os.path.join(OUT, "magic_sign_harpooner.png"))
if __name__ == "__main__": OUT = sys.argv[1]; sheet(); sigil()
