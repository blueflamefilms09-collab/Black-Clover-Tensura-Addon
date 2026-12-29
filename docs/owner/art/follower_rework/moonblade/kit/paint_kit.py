"""Paints the two pictures of the Moonblade Dancer's four newer attacks: the sheet of their solid things (magic_kit_moonblade.png, 256 x 256, pixel art: violet moon-metal with its writing, rice, black and red lacquer, dumplings, glaze, pampas, the face of the moon, night cloud, rabbit fur, paper)
and their flow drawings (magic_sign_moonblade.png, white on clear: a band of milk-soft light and a band of moon script that repeat along u, one stroke of the brush, a curl of milk, a splash).
  python3 paint_kit.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image
AT = {"blade": (0, 0, 128, 48), "violet": (128, 0, 32, 48), "gold": (160, 0, 32, 32), "silver": (192, 0, 32, 32), "stalk": (224, 0, 32, 48), "ear": (0, 48, 32, 48), "vase": (32, 48, 64, 48), "pampas": (96, 48, 32, 48), "lacquer": (128, 48, 64, 48), "red": (192, 48, 32, 32), "dumpling": (224, 48, 32, 32), "cloud": (0, 96, 64, 48),
      "fur": (64, 96, 48, 48), "belly": (112, 96, 32, 32), "wood": (144, 96, 32, 32), "paper": (176, 96, 32, 32), "eye": (208, 96, 16, 16), "pink": (224, 96, 16, 16), "cord": (240, 96, 16, 16), "leaf": (208, 112, 32, 32), "moon": (0, 144, 112, 112), "night": (112, 144, 32, 32), "petal": (144, 144, 32, 48), "lit": (176, 144, 32, 32)}
H = lambda *h: np.array([(x >> 16 & 255, x >> 8 & 255, x & 255) for x in h], float)
VIOLET = H(0x1D1240, 0x33206B, 0x4C319A, 0x6B49C4, 0x8E6BE2, 0xB79CF4, 0xE4D8FF); GOLD = H(0x7A4310, 0xAE6A18, 0xDB9426, 0xF6BC40, 0xFFDC78, 0xFFF3BE); SILVER = H(0x5C5688, 0x8781B2, 0xB3AED6, 0xD8D5F0, 0xF4F2FF); LACQ = H(0x0C0A14, 0x16121F, 0x231C30, 0x3A3050, 0x6A5C88); MOON = H(0xA86A1C, 0xC98A2A, 0xE4AC44, 0xF6CB62, 0xFFE38C, 0xFFF2B8)
def wrap(n, w, h, cells, seed):
    """soft noise that repeats at the edges, 0..1"""
    r = np.random.RandomState(seed); o = np.zeros((h, w)); amp = 1.; tot = 0
    for k in range(n):
        cx, cy = max(1, round(cells * w / 64) << k), max(1, round(cells * h / 64) << k); g = r.rand(cy, cx); x = np.arange(w) * cx / w; y = np.arange(h) * cy / h; i, j = x.astype(int), y.astype(int); a, b = x - i, y - j; a = a * a * (3 - 2 * a); b = (b * b * (3 - 2 * b))[:, None]; q = lambda dy, dx: g[(j + dy) % cy][:, (i + dx) % cx]
        o += amp * ((q(0, 0) * (1 - a) + q(0, 1) * a) * (1 - b) + (q(1, 0) * (1 - a) + q(1, 1) * a) * b); tot += amp; amp *= .55
    o /= tot; return (o - o.min()) / (o.max() - o.min())
def tone(v, ramp): return ramp[np.clip((np.asarray(v) * len(ramp)).astype(int), 0, len(ramp) - 1)]
def letter(r, n=7):
    """one sign of the moon script, n x n: a bow or a round, a stem, a dot"""
    g = np.zeros((n, n), bool); y, x = np.mgrid[0:n, 0:n]; c = (n - 1) / 2; k = r.randint(5)
    d = np.hypot(x - c, y - c)
    if k in (0, 1, 2): g |= (np.abs(d - c * .86) < .62) & ((x < c + .5) if k == 0 else (y > c - .5) if k == 1 else (x > c - .5))
    if k == 3: g |= np.abs(d - c * .62) < .6
    if k in (0, 2, 4): g[:, int(c)] = True
    if k in (1, 4): g[int(c) - 1 + r.randint(3), 1:n - 1] = True
    if r.rand() < .6: g[r.randint(2) * (n - 1), r.randint(n)] = True
    return g
if __name__ == "__main__":
    OUT = sys.argv[1]; P = np.zeros((256, 256, 4), np.uint8); R = np.random.RandomState(5)
    def put(n, a): x, y, w, h = AT[n]; assert a.shape[:2] == (h, w), (n, a.shape); P[y:y + h, x:x + w, :3] = np.clip(a, 0, 255); P[y:y + h, x:x + w, 3] = 255
    # the crescent's side: along u its length, from the back (above) to the cutting edge (below): thick dark back, the writing, the hollow grind, the white edge
    y, x = np.mgrid[0:48, 0:128]; n = wrap(3, 128, 48, 12, 7); sheen = .5 + .5 * np.sin((x + y * 1.4) * .16 + 3 * n); v = np.where(y < 4, .62, np.where(y < 7, .12, np.where(y < 21, .26 + .16 * sheen, np.where(y < 24, .10, np.clip(.42 + (y - 24) * .017 + .20 * sheen, 0, .82))))); g = tone(v, VIOLET); g[y >= 42] = SILVER[3]; g[y >= 45] = SILVER[4]; g[(y == 5) | (y == 22)] = SILVER[2]
    for i in range(12): m = letter(R, 9); q = g[9:18, 4 + i * 10:13 + i * 10]; q[m] = SILVER[4]; s = np.roll(m, 1, 0) & ~m; q[s] = VIOLET[0]
    put("blade", g)
    y, x = np.mgrid[0:48, 0:32]; put("violet", tone(np.clip(.32 + .34 * np.sin(x * .2 + 2 * wrap(2, 32, 48, 6, 9)) + .16 * wrap(3, 32, 48, 10, 11), .02, .85), VIOLET))
    y, x = np.mgrid[0:32, 0:32]; put("gold", tone(np.clip(.52 + .30 * np.sin((x + y) * .24) + .2 * (wrap(3, 32, 32, 10, 13) - .5), 0, .99), GOLD)); put("silver", tone(np.clip(.60 + .30 * np.sin((x + y) * .24) + .2 * (wrap(3, 32, 32, 10, 15) - .5), 0, .99), SILVER))
    y, x = np.mgrid[0:48, 0:32]; put("stalk", tone(np.clip(.34 + .5 * (1 - y / 48) + .24 * (np.sin(x * 1.57) > 0) - .12, 0, .99), H(0x6E5A18, 0x94781E, 0xBC9A28, 0xDDBC3E, 0xF6DC6C))); y, x = np.mgrid[0:32, 0:32]; put("leaf", tone(np.clip(.25 + .45 * wrap(2, 32, 32, 6, 17) + .22 * (x % 6 == 0), 0, .99), H(0x7A7A1C, 0x9C9628, 0xC4B436, 0xE6D458, 0xFBEE90)))
    # heavy grains in rows, each lit from above
    g = np.zeros((48, 32, 3))
    for j in range(-1, 9):
        for i in range(-1, 6):
            cx, cy = i * 6.4 + (j % 2) * 3.2 + 1.6, j * 6 + 3; yy, xx = np.mgrid[0:48, 0:32]; d = np.hypot((xx - cx) / 3.2, (yy - cy) / 4.2); m = d < 1; g[m] = tone(np.clip(.78 - .42 * (yy - cy) / 4.2 - .16 * (xx - cx) / 3.2 - .16 * d, 0, .99), GOLD)[m]
    g[g.sum(2) == 0] = GOLD[0]; put("ear", g)
    # the vase: deep blue-violet glaze, silver waves at its foot, a bow of the moon
    y, x = np.mgrid[0:48, 0:64]; g = tone(np.clip(.20 + .22 * np.sin(x * .1 + 1) + .15 * wrap(3, 64, 48, 8, 19), .02, .6), VIOLET); w = y > 40 - 4 * np.abs(np.sin(x * math.pi / 16)); g[w] = VIOLET[4]; g[np.abs(y - (40 - 4 * np.abs(np.sin(x * math.pi / 16)))) < 1] = SILVER[4]; g[(y == 3) | (y == 6)] = GOLD[3]
    for cx in (16, 48): m = (np.hypot(x - cx, y - 21) < 8.5) & (np.hypot(x - cx - 4, y - 19) > 7.5); g[m] = SILVER[4]
    put("vase", g)
    y, x = np.mgrid[0:48, 0:32]; n = wrap(4, 32, 48, 16, 21); put("pampas", tone(np.clip(.52 + .5 * (n - .5) + .20 * np.sin(x * 1.3 + y * .5), 0, .99), H(0x8E7A5C, 0xB9A47E, 0xDCCBA4, 0xF2E6C8, 0xFFF9E6)))
    # black lacquer with grasses and a moon in gold dust
    y, x = np.mgrid[0:48, 0:64]; g = tone(np.clip(.22 + .55 * np.exp(-((y - 7 - 2 * np.sin(x * .1)) / 3.) ** 2) + .1 * wrap(2, 64, 48, 6, 23), 0, .99), LACQ); g[(y < 2) | (y > 45)] = GOLD[3]
    for i in range(17): cx, l, b = R.randint(64), R.randint(10, 27), R.uniform(-.7, .7); [g.__setitem__((44 - k, int(cx + b * k * k / 14) % 64), GOLD[2 + (k > l * .5) + (k > l * .8)]) for k in range(l)]
    m = np.hypot(x - 46, y - 18) < 7; g[m] = GOLD[4]; g[m & (np.hypot(x - 43, y - 16) > 7)] = GOLD[2]; put("lacquer", g)
    y, x = np.mgrid[0:32, 0:32]; put("red", tone(np.clip(.35 + .4 * np.exp(-((y - 6) / 3.) ** 2) + .15 * wrap(2, 32, 32, 6, 25), 0, .99), H(0x5A0E14, 0x8A1820, 0xB4262A, 0xDA4438, 0xF68A6C))); put("dumpling", tone(np.clip(1.08 - (y / 32) * .55 + .12 * (wrap(3, 32, 32, 8, 27) - .5), 0, .99), H(0x9A8EC0, 0xC4BADC, 0xE4DEF0, 0xF6F2F8, 0xFFFDF6)))
    n = wrap(3, 64, 48, 9, 29); y, x = np.mgrid[0:48, 0:64]; put("cloud", tone(np.clip(.78 - y / 48 * .60 + .34 * (n - .5), 0, .99), H(0x2A1E56, 0x3A2C70, 0x52418F, 0x7462B4, 0xA294D8, 0xD9D2F6)))
    n = wrap(4, 48, 48, 14, 31); y, x = np.mgrid[0:48, 0:48]; put("fur", tone(np.clip(.66 + .42 * (n - .5) + .10 * np.sin(x * .9 + y * .7), 0, .99), H(0x6A54B4, 0x9484D2, 0xC0B6EA, 0xE2DDFA, 0xFAF8FF))); put("belly", tone(np.clip(.75 + .4 * (wrap(3, 32, 32, 12, 33) - .5), 0, .99), H(0xA99CDC, 0xD6CFF4, 0xF2EFFF, 0xFFFFFF)))
    y, x = np.mgrid[0:32, 0:32]; put("wood", tone(np.clip(.48 + .28 * np.sin(y * .9 + 2 * wrap(2, 32, 32, 5, 35)) + .2 * (wrap(3, 32, 32, 12, 37) - .5), 0, .99), H(0x5A3418, 0x7E4E26, 0xA66E38, 0xC89050, 0xE6B878)))
    g = tone(np.clip(.8 + .3 * (wrap(3, 32, 32, 10, 39) - .5), 0, .99), H(0xCFC3A4, 0xE9DFC4, 0xF8F1DE, 0xFFFCF0))
    for i in range(4):
        yy = 2
        while yy < 26: k = R.randint(3, 6); q = g[yy:yy + 5, 3 + i * 7:8 + i * 7]; m = letter(R, 5)[:q.shape[0]]; q[m] = VIOLET[1]; yy += k + 3
    put("paper", g); put("eye", np.ones((16, 16, 3)) * H(0xC81E3C)[0]); put("pink", tone(wrap(2, 16, 16, 16, 41) * .99, H(0xE48CB4, 0xF4A8C8, 0xFFC8DC))); put("cord", tone(wrap(2, 16, 16, 16, 43) * .99, H(0x9A1822, 0xC82A2E, 0xE8503E)))
    # the face of the moon: gold, soft light seas, among them the rabbit that pounds rice
    y, x = np.mgrid[0:112, 0:112]; u, w = (x + .5 - 56) / 56, (y + .5 - 56) / 56; n = wrap(4, 112, 112, 5, 45); v = .80 - .26 * np.hypot(u + .25, w + .3) + .16 * (n - .5); sea = np.zeros((112, 112)); blob = lambda a, b, r, s=1., t=0.: np.clip((1 - np.hypot(((u - a) * math.cos(t) + (w - b) * math.sin(t)) / s, -(u - a) * math.sin(t) + (w - b) * math.cos(t)) / r) * 5 + (n - .5) * 1.2, 0, 1)
    for a in ((.02, .20, .24, 1.15, .3), (-.10, -.10, .15, 1., 0), (-.16, -.36, .065, 2.7, 1.25), (.00, -.36, .065, 2.7, 1.75), (.20, .38, .16, 1.3, .2), (-.22, .10, .07, 2., .6), (-.46, .30, .14, 1.0, 0), (-.46, .10, .045, 3.0, 1.57), (.56, -.30, .13, 1.4, .8), (.42, -.58, .09, 1.6, .4)): sea = np.maximum(sea, blob(*a))
    g = tone(np.clip(v, 0, .99), MOON) * (1 - .62 * sea[..., None]) + H(0x9A7C6A)[0] * .62 * sea[..., None]
    for _ in range(9):
        a, b, r = R.randint(8, 104), R.randint(8, 104), R.uniform(2, 4.5); d = np.hypot(x - a, y - b); m = d < r; g[m] = g[m] * .86; m = (np.abs(d - r) < .8) & (y > b); g[m] = np.minimum(255, g[m] * 1.14)
    put("moon", g); n = wrap(3, 32, 32, 9, 47); put("night", tone(.45 * n, VIOLET)); y, x = np.mgrid[0:48, 0:32]; g = tone(np.clip(.22 + y / 48 * .80 + .1 * np.sin(np.abs(x - 15.5) * .9 - y * .3), 0, .99), np.concatenate([VIOLET[2:6], SILVER[3:]])); g[np.abs(x - 15.5) < 1] = SILVER[4]; put("petal", g); put("lit", np.ones((32, 32, 3)) * H(0xFFF1C4)[0] * (.92 + .1 * wrap(2, 32, 32, 6, 49)[..., None]))
    Image.fromarray(P).save(f"{OUT}/magic_kit_moonblade.png")
    # ------------------------------------------------------------------ the flow pictures: alpha is how thick the light is there
    F = np.zeros((256, 256)); y, x = np.mgrid[0:64, 0:256]; n = wrap(3, 256, 64, 2, 121); bend = (n - .5) * 26; fold = .5 + .5 * np.sin((y + bend) * 2 * math.pi / 21); env = np.sin((y + .5) / 64 * math.pi) ** .6; F[0:64] = env * np.clip(.30 + .52 * fold ** 1.6 + .22 * wrap(2, 256, 64, 3, 123), 0, 1)          # milk: few, thick, smooth folds
    r = np.random.RandomState(9)
    for i in range(11): m = np.kron(letter(r, 11), np.ones((2, 2))); x0 = 1 + round(i * 256 / 11); q = F[69:91, x0:x0 + 22]; q[m[:, :q.shape[1]] > 0] = .95
    # one stroke of a thick brush: pointed where it starts, fat, dry and split where it ends
    y, x = np.mgrid[0:32, 0:256]; u = x / 255.; wide = 14.5 * np.sin(np.clip(u, 0, 1) ** .62 * math.pi) ** .7; d = np.abs(y - 15.5 - 1.5 * np.sin(u * 5)) / np.maximum(.6, wide); hair = wrap(3, 256, 32, 1, 125); hair = np.tile(np.random.RandomState(3).rand(32, 1), (1, 256)) * .7 + .3 * hair; F[96:128] = np.clip((1 - d) * 3, 0, 1) * np.clip(.55 + .45 * (1 - d) - np.clip(u - .55, 0, 1) * 2.4 * hair, 0, 1)
    # a curl of milk: a soft round cloud with one fat spiral in it
    y, x = np.mgrid[0:128, 0:128].astype(float); a, b = (x - 63.5) / 60, (y - 63.5) / 60; q, t = np.hypot(a, b), np.arctan2(b, a); lobes = .84 + .15 * np.abs(np.sin(t * 3.5 + .6)); s = .5 + .5 * np.sin(t + 9.5 * np.sqrt(q)); F[128:256, 0:128] = np.clip((lobes - q) * 4.5, 0, 1) * np.clip(.34 + .56 * s ** 1.5, 0, 1)
    # four blows, one for each attack (64 x 64 each): the bow of the moon, flying grains of rice, a splash of rice dough, the rings of a clear tone
    big = 256; y, x = np.mgrid[0:big, 0:big].astype(float); a, b = (x - 127.5) / 122, (y - 127.5) / 122; q, t = np.hypot(a, b), np.arctan2(b, a); small = lambda g: np.clip(g, 0, 1).reshape(64, 4, 64, 4).mean((1, 3)); r = np.random.RandomState(15)
    ou, inn = .97 - q, np.hypot(a - .44, b) - .82; k = np.minimum(ou, inn); F[128:192, 128:192] = small(np.clip(k * 16, 0, 1) * (.55 + .45 * np.clip(1 - ou * 5, 0, 1)))
    g = np.zeros((big, big))
    for many, far, l, w, tw in ((6, .36, .20, .075, .5), (10, .74, .23, .080, .35)):
        for i in range(many):
            u = 2 * math.pi * (i + r.uniform(-.18, .18)) / many; f = far + r.uniform(-.06, .05); cx, cy = f * math.cos(u), f * math.sin(u); p = u + tw; s, c = (a - cx) * math.cos(p) + (b - cy) * math.sin(p), -(a - cx) * math.sin(p) + (b - cy) * math.cos(p); d = np.clip(1 - (np.abs(s) / l) ** 1.6, 0, 1) * w - np.abs(c); g = np.maximum(g, np.clip(d * 34, 0, 1) * (.62 + .38 * np.clip(1 - np.abs(c + .02) / w * 1.6, 0, 1)))
    F[128:192, 192:256] = small(g)
    ph = (t * 7 / (2 * math.pi)) % 1 - .5; which = np.floor(t * 7 / (2 * math.pi)).astype(int) % 7; high = np.array([.44, .30, .40, .26, .46, .32, .38])[which]; edge = .46 + high * np.exp(-(ph / .17) ** 2); g = np.clip((edge - q) * 18, 0, 1) * (.50 + .5 * np.clip((q - .28) * 3, 0, 1))
    for i in range(7): u = 2 * math.pi * (i + .02) / 7; f = .80 + .10 * (i % 2); g = np.maximum(g, np.clip((.065 + .02 * (i % 3) - np.hypot(a - f * math.cos(u), b - f * math.sin(u))) * 24, 0, 1) * .95)
    F[192:256, 128:192] = small(g); ring = lambda rr, w: np.clip((w - np.abs(q - rr)) * 30, 0, 1); g = np.maximum(ring(.90, .045), np.maximum(ring(.66, .030) * .85, ring(.44, .022) * .7))
    for i in range(12): u = 2 * math.pi * i / 12; g = np.maximum(g, np.clip((.045 - np.hypot(a - .78 * math.cos(u), b - .78 * math.sin(u))) * 40, 0, 1))
    F[192:256, 192:256] = small(g)
    S = np.full((256, 256, 4), 255, np.uint8); S[..., 3] = np.clip(F * 255, 0, 255); Image.fromarray(S).save(f"{OUT}/magic_sign_moonblade.png")
