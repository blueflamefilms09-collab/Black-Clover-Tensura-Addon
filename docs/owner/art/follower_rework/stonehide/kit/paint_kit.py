"""Paints the two pictures of the Stonehide Brute's four newer attacks: the sheet of their solid things (magic_kit_stone.png, 256 x 256, pixel art: canyon rock, banded canyon wall, soil, turf, hot stone, bark, leaves, mole fur)
and their flow drawings (magic_sign_stone.png, white on clear: a band of canyon dust and a band of cracks that repeat along u, two rolls of dust).
  python3 paint_kit.py <folder of the two pictures>"""
import math, os, sys
import numpy as np
from PIL import Image
AT = {"rock": (0, 0, 96, 96), "strata": (96, 0, 96, 96), "magma": (192, 0, 64, 64), "ember": (192, 64, 64, 32), "earth": (0, 96, 64, 64), "turf": (64, 96, 48, 48), "side": (112, 96, 48, 24), "root": (112, 120, 48, 24), "bark": (160, 96, 32, 48), "leaf": (192, 96, 48, 48),
      "fur": (240, 96, 16, 32), "dark": (240, 128, 16, 16), "pink": (240, 144, 16, 16), "pale": (0, 160, 64, 64), "crust": (64, 160, 64, 64), "cloth": (128, 160, 32, 32), "hide": (160, 160, 32, 32), "gold": (192, 160, 16, 16), "sand": (128, 192, 64, 32), "hot": (208, 160, 32, 32)}
H = lambda *h: np.array([(x >> 16 & 255, x >> 8 & 255, x & 255) for x in h], float)
ROCK = H(0x3E342C, 0x5A4C3F, 0x776655, 0x92806A, 0xAC9A80, 0xC6B497); PALE = H(0x6E5C48, 0x93805F, 0xB39F78, 0xCDBA90, 0xE2D2A8, 0xF0E4C2); EARTH = H(0x2C1D12, 0x40291A, 0x573923, 0x6E4A2E, 0x86603C, 0xA07A50); TURF = H(0x25461A, 0x335E20, 0x447A29, 0x589634, 0x72B042, 0x90C658); LEAF = H(0x173A1C, 0x235226, 0x316C2E, 0x44883A, 0x5EA448, 0x7EBC58); HOT = H(0x8E1E08, 0xC63C08, 0xF06A10, 0xFF9A24, 0xFFC848, 0xFFF0A0)
def wrap(n, w, h, cells, seed):
    """soft noise that repeats at the edges, 0..1"""
    r = np.random.RandomState(seed); o = np.zeros((h, w)); amp = 1.; tot = 0
    for k in range(n):
        cx, cy = max(1, round(cells * w / 64) << k), max(1, round(cells * h / 64) << k); g = r.rand(cy, cx); x = np.arange(w) * cx / w; y = np.arange(h) * cy / h; i, j = x.astype(int), y.astype(int); a, b = x - i, y - j; a = a * a * (3 - 2 * a); b = (b * b * (3 - 2 * b))[:, None]; q = lambda dy, dx: g[(j + dy) % cy][:, (i + dx) % cx]
        o += amp * ((q(0, 0) * (1 - a) + q(0, 1) * a) * (1 - b) + (q(1, 0) * (1 - a) + q(1, 1) * a) * b); tot += amp; amp *= .55
    o /= tot; return (o - o.min()) / (o.max() - o.min())
def chips(w, h, n, seed, squash=1.):
    """cells of broken stone that repeat at the edges: distance to the joint, number of the cell, the way its face looks"""
    r = np.random.RandomState(seed); p = np.stack([r.rand(n) * w, r.rand(n) * h], 1); y, x = np.mgrid[0:h, 0:w] + .5; d = []
    for a, b in p: dx = (x - a + w / 2) % w - w / 2; dy = ((y - b + h / 2) % h - h / 2) * squash; d.append(np.hypot(dx, dy) + r.rand() * 1.5)
    d = np.array(d); s = np.sort(d, 0); i = d.argmin(0); up = np.zeros((h, w))
    for k, (a, b) in enumerate(p): m = i == k; up[m] = (((x - a + w / 2) % w - w / 2) * -.5 + ((y - b + h / 2) % h - h / 2) * -.9)[m]
    return s[1] - s[0], i, up / math.sqrt(w * h / n)
def tone(v, ramp): return ramp[np.clip((v * len(ramp)).astype(int), 0, len(ramp) - 1)]
def rock(w, h, ramp, n, seed, squash=1., joint=1.3):
    e, i, up = chips(w, h, n, seed, squash); r = np.random.RandomState(seed + 1); base = r.rand(n)[i]; v = .50 + .16 * (base - .5) + .38 * up + .20 * (wrap(3, w, h, 8, seed + 2) - .5); v = np.where(e < joint, v - .30, v); lit = np.roll(e < joint, 1, 0) & (e >= joint); v = np.where(lit, v + .13, v); return tone(np.clip(v, 0, .999), ramp)
if __name__ == "__main__":
    OUT = sys.argv[1]; P = np.zeros((256, 256, 4), np.uint8)
    def put(n, a): x, y, w, h = AT[n]; assert a.shape[:2] == (h, w), n; P[y:y + h, x:x + w, :3] = np.clip(a, 0, 255); P[y:y + h, x:x + w, 3] = 255
    R = np.random.RandomState(3)
    put("rock", rock(96, 96, ROCK, 34, 5)); put("pale", rock(64, 64, PALE, 13, 11)); put("sand", rock(64, 32, PALE, 14, 17, 1.6, .8))
    # the canyon wall: layers of red, rust, brown and sand, each its own thickness, worn in and out
    w, h = 96, 96; wob = (wrap(2, w, 1, 3, 9)[0] * 5).astype(int); v = wrap(3, w, h, 9, 21); g = np.zeros((h, w, 3)); LAY = [(9, 0xB4552E), (4, 0x7A3320), (11, 0xC9744A), (3, 0xE2B27C), (8, 0x9C4427), (5, 0xD08A5A), (12, 0x8A5A3C), (3, 0xE8C492), (9, 0xB4552E), (6, 0x6E3A28), (10, 0xC9744A), (4, 0xDCA470), (12, 0xA04A2A)]
    row = [(k, i, c) for k, (n, c) in enumerate(LAY) for i in range(n)]
    for x in range(w):
        for y in range(h):
            k, i, c = row[(y + wob[x]) % len(row)]; n = LAY[k][0]; f = 1 + .20 * (v[y, x] - .5) + (.14 if i == 0 else -.24 if i == n - 1 else 0); g[y, x] = H(c)[0] * f
    for _ in range(16):                                                    # upright breaks through a few layers
        x, y, n = R.randint(w), R.randint(h), R.randint(6, 22)
        for i in range(n): g[(y + i) % h, x % w] *= .60; g[(y + i) % h, (x + 1) % w] *= 1.12; x += R.choice((0, 0, 0, 1, -1))
    put("strata", g)
    e, i, _ = chips(64, 64, 15, 31); v = np.clip(.95 - e * .16 + .2 * (wrap(2, 64, 64, 8, 33) - .5), 0, .999); g = tone(v, HOT); core = e > 4.6; g[core] = tone(np.clip(.35 + .5 * wrap(3, 64, 64, 10, 35), 0, .999), ROCK[:4] * np.array((1.15, .85, .75)))[core]; put("magma", g); put("hot", tone(np.clip(.45 + .55 * wrap(3, 32, 32, 6, 38), 0, .999), HOT))
    g = rock(64, 32, ROCK, 10, 41); e, _, _ = chips(64, 32, 10, 41); e2 = np.roll(e, 0); g[e2 < 2.0] = HOT[2]; g[e2 < 1.0] = HOT[4]; put("ember", g)
    g = tone(np.clip(.12 + .62 * wrap(4, 64, 64, 10, 51), 0, .999), EARTH)
    for _ in range(26): x, y, s = R.randint(64), R.randint(64), R.randint(1, 4); c = ROCK[R.randint(2, 5)]; [g.__setitem__(((y + j) % 64, (x + i) % 64), c * (1.15 if j == 0 else .75 if j == s - 1 and s > 1 else 1)) for i in range(s + 1) for j in range(s)]
    put("earth", g)
    def grass(w, h, ramp, seed, n, long):
        r = np.random.RandomState(seed); g = tone(np.clip(.15 + .35 * wrap(3, w, h, 10, seed), 0, .999), ramp)
        for _ in range(n): x, y, l, c = r.randint(w), r.randint(h), r.randint(2, long), r.randint(2, 6); [g.__setitem__(((y - i) % h, (x + (i > l // 2) * r.randint(0, 2)) % w), ramp[max(0, c - (i == 0) * 2 - (i == 1))]) for i in range(l)]
        return g
    put("turf", grass(48, 48, TURF, 61, 330, 5)); put("leaf", grass(48, 48, LEAF, 63, 190, 4))
    g = tone(np.clip(.1 + .6 * wrap(3, 48, 24, 10, 71), 0, .999), EARTH)
    for x in range(48): n = R.randint(5, 13); g[:n, x] = TURF[np.clip(5 - np.arange(n) // 3 - R.randint(0, 2), 0, 5)]
    put("side", g); g = tone(np.clip(.1 + .5 * wrap(3, 48, 24, 10, 73), 0, .999), EARTH)
    for x in range(0, 48, 5): y = R.randint(0, 6); [g.__setitem__((min(23, y + i), int(x + 1.5 * math.sin(i * .5 + x)) % 48), PALE[2] * (.75 + .3 * (i % 5 == 0))) for i in range(R.randint(8, 19))]
    put("root", g); v = wrap(3, 32, 48, 8, 81); g = np.array([[EARTH[int(np.clip(1.4 + 3.2 * abs(math.sin(x * .8 + 1.2 * math.sin(y * .22))) + 1.2 * (v[y, x] - .5), 0, 5))] for x in range(32)] for y in range(48)]); put("bark", g * np.array((.95, .95, 1.05)))
    v = wrap(3, 16, 32, 20, 91); put("fur", tone(v * .999, H(0x231C22, 0x322830, 0x43363F, 0x55454E))); put("dark", np.ones((16, 16, 3)) * H(0x17100C)[0]); put("pink", tone(wrap(2, 16, 16, 16, 93) * .999, H(0xE07A86, 0xF09AA0, 0xFFBCBC))); put("gold", tone(wrap(2, 16, 16, 16, 95) * .999, H(0xC07A20, 0xE8A838, 0xFFD870)))
    g = rock(64, 64, ROCK, 9, 101); e, _, _ = chips(64, 64, 9, 101); g[e < 2.4] = ROCK[0]; g[e < 1.1] = HOT[3]; put("crust", g)
    v = wrap(3, 32, 32, 8, 111); put("cloth", np.array([[H(0x6E1414, 0x8E1E1A, 0xAE2A20, 0xC83C2A)[int(np.clip(v[y, x] * 2.4 + (x % 4 == 0) + .2, 0, 3))] for x in range(32)] for y in range(32)])); put("hide", tone(np.clip(.15 + .7 * wrap(3, 32, 32, 10, 113), 0, .999), H(0x3A2216, 0x56321E, 0x744628, 0x8E5C36)))
    Image.fromarray(P).save(f"{OUT}/magic_kit_stone.png")
    # ------------------------------------------------------------------ the flow pictures: alpha is how thick the dust is there
    F = np.zeros((256, 256)); Y, X = np.mgrid[0:64, 0:256]
    w1 = wrap(4, 256, 64, 5, 121); bend = (wrap(2, 256, 64, 3, 123) - .5) * 10; lines = .5 + .5 * np.sin((Y + bend) * 2 * math.pi / 13 + 2 * w1); env = np.sin(np.clip((Y + .5) / 64, 0, 1) * math.pi) ** .55; F[0:64] = env * (.30 + .34 * lines + .20 * w1 + .34 * (wrap(5, 256, 64, 14, 125) - .4))      # pressed dust in layers, like the canyon itself
    r = np.random.RandomState(7); C = np.zeros((64, 256))                                              # a seam that breaks from left to right, with branches; it closes on itself
    def line(x, y, a, n, wide):
        for i in range(n):
            yy, xx = np.mgrid[0:64, 0:256]; d = np.hypot((xx - x + 128) % 256 - 128, yy - y); C[:] = np.maximum(C, np.clip(1.25 - d / wide, 0, 1)); x += math.cos(a) * 1.5; y += math.sin(a) * 1.5
            if i % 9 == 8: a = r.uniform(-.8, .8) - (y - 32) * .03
            if wide > 3 and i % 26 == 13: line(x, y, a + r.choice((-1, 1)) * r.uniform(.7, 1.2), r.randint(9, 18), wide * .55)
    line(0, 32, .1, 176, 4.5); F[64:128] = C
    def roll(seed, n, flat):
        """a heavy roll of dust: ragged lobes of every size one over the other, each darker at its foot, torn at the edge"""
        r = np.random.RandomState(seed); y, x = np.mgrid[0:128, 0:128].astype(float); x += 9 * (wrap(3, 128, 128, 4, seed + 2) - .5); y += 8 * (wrap(3, 128, 128, 4, seed + 3) - .5); o = np.zeros((128, 128)); L = [(64, 70, 30)]
        for a in np.linspace(0, 6.28, n, endpoint=False): q = a + r.rand() * .5; d = r.uniform(18, 40); L.append((64 + math.cos(q) * d, 70 + math.sin(q) * d * flat, r.uniform(12, 25) * (1 - .3 * (d > 32))))
        for a, b, s in sorted(L, key=lambda q: q[1]): d = np.hypot(x - a, (y - b) * 1.1) / s; h = np.sqrt(np.clip(1 - d * d, 0, 1)) * (.78 - .34 * np.clip((y - b) / s, -1, 1)); e = np.clip((1 - d) * 3.2, 0, 1); o = np.where(d < 1, o * (1 - e) + np.maximum(o * .72, .26 + .70 * h) * e, o)
        o *= .76 + .40 * wrap(4, 128, 128, 6, seed + 1); g = np.hypot(np.mgrid[0:128, 0:128][1] - 64, np.mgrid[0:128, 0:128][0] - 64); return np.clip(o, 0, 1) * np.clip((62 - g) / 9, 0, 1)
    F[128:256, 0:128] = roll(131, 15, .55); F[128:256, 128:256] = roll(147, 13, .72)
    S = np.full((256, 256, 4), 255, np.uint8); S[..., 3] = np.clip(F * 255, 0, 255); Image.fromarray(S).save(f"{OUT}/magic_sign_stone.png")
