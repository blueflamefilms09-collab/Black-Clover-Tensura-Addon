"""Paints the sheet of the solid things in the Primordial Dragon's second eleven attacks (magic_kit_dragonb.png, 256 x 256, pixel art) and the sigil of True Shape (magic_sign_dragonb.png, white on clear).
  python3 dragonb_paint.py <folder of the pictures>"""
import math, os, sys
import numpy as np
from PIL import Image, ImageDraw
AT = {"scale": (0, 0, 64, 64), "moon": (64, 0, 64, 64), "pearl": (128, 0, 64, 64), "water": (192, 0, 64, 64),
      "bone": (0, 64, 48, 48), "mstone": (48, 64, 48, 48), "stone": (96, 64, 48, 48), "lava": (144, 64, 48, 48), "gold": (192, 64, 64, 32), "foam": (192, 96, 64, 16),
      "horn": (0, 112, 32, 48), "belly": (32, 112, 32, 48), "raw": (64, 112, 32, 32), "iron": (96, 112, 32, 32), "wood": (128, 112, 32, 32), "leaf": (160, 112, 32, 32), "moss": (192, 112, 32, 32),
      "ink": (224, 112, 16, 16), "light": (240, 112, 16, 16), "gemr": (224, 128, 16, 16), "gemb": (240, 128, 16, 16), "velvet": (64, 144, 16, 16), "ember": (80, 144, 48, 16), "band": (0, 160, 128, 16), "crack": (128, 144, 64, 32)}
FLAMES = [(40 * i, 192, 40, 64) for i in range(6)]
H = lambda h: np.array((h >> 16 & 255, h >> 8 & 255, h & 255), int)
def blobs(w, h, size, seed):
    """soft noise 0..1 that repeats"""
    g = np.random.RandomState(seed); o = np.zeros((h, w)); k = 1.; s = size
    while s >= 2:
        a = g.rand(max(1, h // s), max(1, w // s)); yy, xx = np.mgrid[0:h, 0:w]; fy, fx = yy / h * a.shape[0], xx / w * a.shape[1]; y0, x0 = fy.astype(int), fx.astype(int); fy, fx = fy - y0, fx - x0; fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx); q = lambda i, j: a[(y0 + i) % a.shape[0], (x0 + j) % a.shape[1]]
        o += k * ((q(0, 0) * (1 - fx) + q(0, 1) * fx) * (1 - fy) + (q(1, 0) * (1 - fx) + q(1, 1) * fx) * fy); k *= .6; s //= 2
    o -= o.min(); return o / o.max()
def walks(n, seed, many, long_, low=0, up=1.):
    g = np.random.RandomState(seed); h, w = n.shape
    for _ in range(many):
        x, y, a = g.rand() * w, g.rand() * h, g.rand() * 6.28
        for _ in range(g.randint(long_ // 2, long_)): n[int(y) % h, int(x) % w] = low; n[(int(y) + 1) % h, int(x) % w] += up; a += (g.rand() - .5); x += math.cos(a); y += math.sin(a)
    return n
def kit(P):
    def put(n, idx, ramp): x, y, w, h = AT[n]; r = np.array([H(c) for c in ramp]); P[y:y + h, x:x + w, :3] = r[np.clip(np.round(idx).astype(int), 0, len(ramp) - 1)]; P[y:y + h, x:x + w, 3] = 255
    # scales in rows, each a rounded shield with a light upper edge; the joints between them glow like embers
    yy, xx = np.mgrid[0:64, 0:64]; row = yy // 8; u = (xx + 4 * (row % 2)) % 8 - 3.5; v = yy % 8; edge = np.abs(u) / 4 + np.maximum(0, v - 3) / 5.2; one = np.sin(row * 7.1 + ((xx + 4 * (row % 2)) // 8) * 3.3) * .7
    n = 5.4 - .42 * v + one + (blobs(64, 64, 16, 2) - .5) * 1.6; n = np.clip(n, 3, 7); n[(v == 0) & (edge < .8)] = 7; n[edge > 1.0] = 1 + (blobs(64, 64, 16, 3)[edge > 1.0] > .45) + (blobs(64, 64, 8, 4)[edge > 1.0] > .72)
    put("scale", n, (0x1E0A08, 0x4E1408, 0xB23A0C, 0x32140E, 0x4A1E14, 0x6A2C1A, 0x8E4222, 0xB86434))
    # the moon: warm grey with dark seas and craters that have a lit and a dark rim
    n = 3.8 + (blobs(64, 64, 32, 12) - .5) * 1.6; sea = blobs(64, 64, 32, 14); n[sea > .60] -= 2.1; n[(sea > .54) & (sea <= .60)] -= .9; g = np.random.RandomState(5)
    for _ in range(16):
        cx, cy, r = g.randint(64), g.randint(64), g.randint(2, 6); dx = (xx - cx + 32) % 64 - 32; dy = (yy - cy + 32) % 64 - 32; d = np.hypot(dx, dy); n[d < r - .5] -= .9; ring = np.abs(d - r) < .7; n[ring & (dx + dy > 0)] += 1.2; n[ring & (dx + dy <= 0)] -= 1.2
    put("moon", n, (0x565A78, 0x7C82A0, 0xA8AEC4, 0xDCDCE0, 0xF6F0DC, 0xFFFFF0, 0xFFFFFF))
    # mother-of-pearl: bands that run round the tooth (v 0 = the tip), cream over dark gold, with a sheen of sea green and rose
    n = blobs(64, 64, 32, 21); s = np.sin(yy * .42 + n * 5 + .5 * np.sin(xx * .2)) * .5 + .5; base = 3.6 + 1.6 * s - np.where(yy > 50, 1.2 * (yy - 50) / 14, 0) + (blobs(64, 64, 8, 22) - .5) * 1.2; put("pearl", base, (0x5A3418, 0x94622E, 0xC89658, 0xEAC890, 0xFAE6BE, 0xFFF8E2, 0xFFFFFF)); x, y, *_ = AT["pearl"]; q = P[y:y + 64, x:x + 64, :3].astype(float); hue = blobs(64, 64, 32, 23)[..., None]
    P[y:y + 64, x:x + 64, :3] = np.where(hue > .62, q * .5 + H(0x58D8C8) * .5, np.where(hue < .34, q * .55 + H(0xF08C78) * .45, q)).clip(0, 255)
    # dark sea water, light veins that run along v
    n = 1.7 + 1.0 * np.sin(xx * .196 + 1.4 * np.sin(yy * .098 + 1) + 3 * blobs(64, 64, 32, 31)) + (blobs(64, 64, 32, 32) - .5) * 1.8; n[np.abs(np.sin(xx * .098 + .9 * np.sin(yy * .196) + 2.5 * blobs(64, 64, 32, 33))) < .055] += 1.7; put("water", n, (0x062033, 0x0A3450, 0x0F5074, 0x1A749A, 0x36A2BE, 0x86DCE4))
    put("foam", 2.4 + (blobs(64, 16, 8, 33) - .5) * 4, (0x3AA0BC, 0x82D0DC, 0xBEECF0, 0xE8FCFC, 0xFFFFFF))
    n = 3 + (blobs(48, 48, 12, 41) - .5) * 2.4; g = np.random.RandomState(7)
    for _ in range(26): a, b, l = g.randint(48), g.randint(48), g.randint(6, 20); n[np.arange(b, b + l) % 48, a] -= 1.1
    put("bone", walks(n, 4, 4, 14, .4), (0x4A2E1C, 0x86643E, 0xBC9864, 0xE2C68E, 0xF6E4B4, 0xFFF8DC))
    yy, xx = np.mgrid[0:48, 0:48]; n = 2.9 + (blobs(48, 48, 16, 51) - .5) * 3; n[(xx + yy // 2) % 12 == 0] += 1.2; n[(xx * 2 + yy) % 23 == 0] -= 1.2; put("mstone", n, (0x26366E, 0x426098, 0x6A94C8, 0xA0C8E8, 0xD8F0FC, 0xFFFFFF))
    put("stone", walks(2.4 + (blobs(48, 48, 12, 61) - .5) * 2.8, 5, 6, 18), (0x241E20, 0x3C3230, 0x574A44, 0x76665A, 0x988674, 0xBCA890))
    # cooled lava: black crust in slabs, red seams with a yellow heart where they meet
    n = np.zeros((48, 48)); g = np.random.RandomState(9); pts = [(g.rand() * 48, g.rand() * 48) for _ in range(13)]; D = np.sort(np.stack([np.hypot((xx - a + 24) % 48 - 24, (yy - b + 24) % 48 - 24) for a, b in pts]), 0); seam = D[1] - D[0]
    n = 1.4 + (blobs(48, 48, 8, 62) - .5) * 2.6 + .05 * D[0]; n = np.clip(n, 0, 3); n[seam < 2.4] = 4; n[seam < 1.4] = 5; n[(seam < .8) | (seam < 1.6) & (D[2] - D[0] < 3)] = 6; put("lava", n, (0x0E0A0C, 0x1A1416, 0x2A2022, 0x40302E, 0x7A1A08, 0xE0480C, 0xFFC040))
    n = 2.6 + (blobs(64, 32, 16, 71) - .5) * 2.6; n[::16] += 1.2; n[15::16] -= 1.4; put("gold", walks(n, 6, 3, 10, .5), (0x3E240A, 0x6E4210, 0xA06A1C, 0xCC9430, 0xEEC458, 0xFFEEA4))
    yy, xx = np.mgrid[0:48, 0:32]; n = 1.6 + (blobs(32, 48, 8, 81) - .5) * 1.4; n[yy % 6 == 0] += 1.6; n[yy % 6 == 5] -= 1; n += (1 - yy / 47) * .8; put("horn", n, (0x0C090C, 0x1A1418, 0x2C2228, 0x443438, 0x6A5050, 0xA08070))
    n = 3 + (blobs(32, 48, 8, 82) - .5) * 1.6; n[yy % 8 == 0] += 1.4; n[yy % 8 == 7] = .2; put("belly", n, (0x4A2A0C, 0x7E5016, 0xB07C28, 0xD4A040, 0xF0C866, 0xFFECB0))
    put("raw", 2.4 + (blobs(32, 32, 8, 91) - .5) * 4.4, (0x7A1E08, 0xC23C0A, 0xF0700E, 0xFFA420, 0xFFD85A, 0xFFF6C0))
    n = 2 + (blobs(32, 32, 8, 92) - .5) * 3; put("iron", n, (0x1A1618, 0x2E282A, 0x484044, 0x665C60, 0x8A7E80)); x, y, *_ = AT["iron"]; r = blobs(32, 32, 16, 93) > .64; P[y:y + 32, x:x + 32, :3][r] = (P[y:y + 32, x:x + 32, :3][r] * .5 + H(0xB0501C) * .55).clip(0, 255)
    yy, xx = np.mgrid[0:32, 0:32]; n = 2.2 + 1.2 * np.sin(xx * .8 + np.sin(yy * .3)) + (blobs(32, 32, 8, 94) - .5) * 1.6; put("wood", n, (0x22140C, 0x3C2414, 0x5C3A20, 0x80562E, 0xA67C48))
    n = 2.4 - np.abs(xx % 16 - 7.5) * .12 + (blobs(32, 32, 8, 95) - .5) * 1.6; n[:, 7::16] += 1.6; n[(yy + np.abs(xx % 16 - 7)) % 5 == 0] -= .9; put("leaf", n, (0x2C2408, 0x54460E, 0x82701C, 0xB09A34, 0xDCC860))
    put("moss", 2 + (blobs(32, 32, 4, 96) - .5) * 4.4, (0x1C3410, 0x2E5018, 0x467424, 0x669C34, 0x96C850))
    put("ink", (blobs(16, 16, 8, 3) > .55) * 1., (0x0A0608, 0x1C1012)); put("light", np.zeros((16, 16)), (0xFFFFFF,)); yy, xx = np.mgrid[0:16, 0:16]; d = np.maximum(np.abs(xx - 7.5), np.abs(yy - 7.5)); n = np.where(d > 6.6, 0, np.where(xx + yy < 14, 3, 2)) + (d < 3) * 1.
    put("gemr", n, (0x4A0408, 0x8E0A10, 0xC81A18, 0xF04A30, 0xFFA888)); put("gemb", n, (0x061C4A, 0x0C3C8E, 0x1C68C8, 0x40A0F0, 0xB4E4FF)); put("velvet", 1.4 + (blobs(16, 16, 4, 97) - .5) * 2.4, (0x2C060C, 0x4C0C14, 0x70141C, 0x96242A))
    yy, xx = np.mgrid[0:16, 0:48]; put("ember", 2.4 + (blobs(48, 16, 8, 98) - .5) * 4.4, (0x5A1206, 0xA82C08, 0xE85C0C, 0xFF9A1C, 0xFFD660))
    # a band of old signs cut into gold: claws, eyes, flames
    yy, xx = np.mgrid[0:16, 0:128]; n = 2.8 + (blobs(128, 16, 8, 99) - .5) * 1.4; n[0] = 5; n[1] = 1; n[14] = 4; n[15] = 0; s = xx % 16
    n[((np.abs(s - 4) == (yy - 4) // 2) | (s == 4)) & (yy > 3) & (yy < 12)] = 0; n[(np.abs(np.hypot((s - 11.5) * .9, yy - 7.5) - 3) < .6) | (np.hypot(s - 11.5, yy - 7.5) < 1)] = 0; put("band", n, (0x3A2008, 0x6E4210, 0xA06A1C, 0xCC9430, 0xEEC458, 0xFFEEA4))
    x, y, *_ = AT["crack"]; P[y:y + 32, x:x + 64] = 0
    # six pictures of one tongue of the first fire: a dark red skin, orange, yellow, a pale heart low down
    ramp = [H(c) for c in (0x5A0E06, 0xA81E08, 0xE04A0A, 0xFF8414, 0xFFBE34, 0xFFF0A0)]
    for i, (X, Y, w, h) in enumerate(FLAMES):
        yy, xx = np.mgrid[0:h, 0:w]; f = 1 - yy / (h - 1.); ph = i * math.tau / 6; mid = w / 2 - .5 + f * (4.6 * np.sin(f * 5.2 - ph) + 2.2 * np.sin(f * 11 - 2 * ph)); wide = 16.5 * np.minimum(1, (f + .06) * 5) ** .5 * (1 - f) ** .72 + .2
        N = blobs(w, h * 2, 20, 101); N = np.roll(N, -i * (2 * h) // 6, 0)[:h]; side = np.abs(xx - mid) / wide; heat = 1.0 - .92 * side - (N - .45) * (.5 + 1.1 * f) - .26 * f
        lone = 0; heat = np.where(f < .02, heat - .2, heat); k = np.floor(heat * 7.4).astype(int); on = k >= 0; col = np.array(ramp)[np.clip(k, 0, 5)]; P[Y:Y + h, X:X + w, :3] = np.where(on[..., None], col, ramp[0]); P[Y:Y + h, X:X + w, 3] = on * 255
        P[Y:Y + 1, X:X + w, 3] = 0; P[Y:Y + h, X, 3] = 0; P[Y:Y + h, X + w - 1, 3] = 0
def sign():
    """the old sigil: a ring of scales, a ring of claw writing, and in the middle a slit eye under a crown of horns"""
    Z = 4; im = Image.new("L", (256 * Z, 256 * Z)); d = ImageDraw.Draw(im); R = 127 * Z; P = lambda a, r: (128 * Z + math.cos(a) * r * R, 128 * Z + math.sin(a) * r * R); T = math.tau
    circ = lambda r, w, v=255: d.ellipse([*(128 * Z - r * R,) * 2, *(128 * Z + r * R,) * 2], outline=v, width=int(w * Z)); line = lambda p, w, v=255: d.line(p, fill=v, width=int(w * Z), joint="curve")
    circ(.985, 2.4); circ(.825, 1.6); circ(.785, 2.0); circ(.615, 1.4); circ(.575, 2.2)
    for i in range(30):                                          # scales, one over the next
        a = T * i / 30; q = T / 60; line([P(a - q, .84), P(a - q * .9, .92), P(a, .965), P(a + q * .9, .92), P(a + q, .84)], 1.5); line([P(a, .85), P(a, .90)], 1.2, 190)
    g = np.random.RandomState(3)
    for i in range(24):                                          # writing: strokes a claw would make
        a = T * i / 24; w = T / 24
        for _ in range(3): u, v = g.rand() * .62 - .31, g.rand() * .62 - .31; line([P(a + u * w, .64 + .02 * g.rand()), P(a + (u + v) / 2 * w + .15 * w, .70), P(a + v * w, .765 - .02 * g.rand())], 1.7)
        if i % 4 == 0: x, y = P(a + w / 2, .70); d.ellipse([x - 3 * Z, y - 3 * Z, x + 3 * Z, y + 3 * Z], fill=255)
    X = lambda x, y: (128 * Z + x * R, 128 * Z + y * R)
    curve = lambda a, b, c, n=24: [X(*((1 - k) ** 2 * a[j] + 2 * k * (1 - k) * b[j] + k * k * c[j] for j in (0, 1))) for k in np.linspace(0, 1, n)]
    line(curve((-.42, .08), (0, -.24), (.42, .08)), 3); line(curve((-.42, .08), (0, .38), (.42, .08)), 3); d.polygon(curve((0, -.075), (.085, .08), (0, .23)) + curve((0, .23), (-.085, .08), (0, -.075)), fill=255); circ_ = lambda r, w: d.ellipse([128 * Z - r * R, (128 + .077 * 127) * Z - r * R, 128 * Z + r * R, (128 + .077 * 127) * Z + r * R], outline=255, width=int(w * Z)); circ_(.150, 1.6)
    for x0, x1, x2, y0, y1, y2, w in ((.05, .06, .0, -.12, -.3, -.50, .045), (.16, .24, .17, -.09, -.28, -.46, .045), (.28, .46, .36, -.03, -.2, -.36, .05)):
        for s in (1, -1): d.polygon(curve((s * (x0 - w), y0), (s * (x1 - w), y1), (s * x2, y2)) + curve((s * x2, y2), (s * (x1 + w * .4), y1), (s * (x0 + w), y0)), fill=255)
    for s in (1, -1): line(curve((s * .40, .16), (s * .26, .44), (0, .52)), 2.4); line(curve((s * .30, .24), (s * .2, .40), (0, .44)), 1.4)
    for k in (-2, -1, 0, 1, 2): x = k * .08; d.polygon([X(x - .025, .36 - .02 * abs(k)), X(x + .025, .36 - .02 * abs(k)), X(x, .44 - .03 * abs(k))], fill=255)
    a = np.asarray(im.resize((256, 256), Image.LANCZOS)); o = np.full((256, 256, 4), 255, np.uint8); o[..., 3] = a; return Image.fromarray(o)
if __name__ == "__main__":
    P = np.zeros((256, 256, 4), np.uint8); kit(P); Image.fromarray(P).save(os.path.join(sys.argv[1], "magic_kit_dragonb.png")); sign().save(os.path.join(sys.argv[1], "magic_sign_dragonb.png"))
