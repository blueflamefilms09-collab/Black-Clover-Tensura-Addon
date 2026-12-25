"""The look of the Soul Forge screen: the whole screen is one relief. Every shape writes height and material, then lamps and the glowing metal light it. bake.py turns it into the game's textures.
Lettering: Metamorphous (SIL OFL, fonts/OFL.txt)."""
import math, os, random
import numpy as np
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); T = HERE + "/../../src/main/resources/assets/anime_multiverse/textures/"
Z = int(os.environ.get("Z", 4)); W, H = 480, 270; PW, PH = W * Z, H * Z
Y, X = np.mgrid[0:PH, 0:PW].astype(np.float32); X = (X + .5) / Z; Y = (Y + .5) / Z
def blur(a, r):
    if a.ndim == 3: return np.dstack([blur(a[..., i], r) for i in range(a.shape[2])])
    p = int(3 * r * Z); q = np.pad(a, p, mode="edge"); g = lambda n, f: np.exp(-2 * (math.pi * f(n) * r * Z) ** 2)      # with a margin, or the blur comes back in on the other side
    return np.fft.irfft2(np.fft.rfft2(q) * g(q.shape[0], np.fft.fftfreq)[:, None] * g(q.shape[1], np.fft.rfftfreq)[None], q.shape)[p:-p, p:-p].astype(np.float32)
def noise(seed, *cells):
    R = np.random.RandomState(seed); o = 0; k = 1
    for c in cells: o = o + k * np.asarray(Image.fromarray(R.rand(int(H / c) + 3, int(W / c) + 3).astype(np.float32), "F").resize((PW, PH), Image.BICUBIC)); k *= .55
    return (o - o.min()) / (o.max() - o.min())
def rect(x, y, w, h, cut=0):                                 # signed distance, corners cut at 45 degrees
    dx, dy = np.abs(X - x - w / 2) - w / 2, np.abs(Y - y - h / 2) - h / 2; return np.maximum(np.maximum(dx, dy), (dx + dy + cut) * .7071)
def disc(x, y, r): return np.hypot(X - x, Y - y) - r
def ngon(x, y, r, n, turn=0): a = np.arctan2(Y - y, X - x) + turn; k = math.tau / n; return np.hypot(X - x, Y - y) * np.cos((a + k / 2) % k - k / 2) - r * math.cos(math.pi / n)
def poly(p):
    d = np.full(X.shape, 1e9, np.float32); s = np.ones(X.shape, np.float32)
    for (ax, ay), (bx, by) in zip(p, p[1:] + p[:1]):
        ex, ey = bx - ax, by - ay; wx, wy = X - ax, Y - ay; t = np.clip((wx * ex + wy * ey) / (ex * ex + ey * ey), 0, 1); d = np.minimum(d, np.hypot(wx - ex * t, wy - ey * t))
        a, b, c = Y >= ay, Y < by, ex * wy > ey * wx; s = np.where((a & b & c) | (~a & ~b & ~c), -s, s)
    return d * s
def line(pts): return np.minimum.reduce([(lambda ax, ay, bx, by: np.hypot(X - ax - (bx - ax) * (t := np.clip(((X - ax) * (bx - ax) + (Y - ay) * (by - ay)) / ((bx - ax) ** 2 + (by - ay) ** 2 + 1e-6), 0, 1)), Y - ay - (by - ay) * t))(*a, *b) for a, b in zip(pts, pts[1:])])
IRON, BRASS, STONE, HOLLOW = (.115, .108, .150), (.62, .40, .15), (.062, .052, .085), (.028, .020, .048)
class Forge:
    def __init__(s):
        s.h = noise(2, 26, 9, 3) * 1.1; s.alb = np.ones((PH, PW, 3), np.float32) * np.array(STONE) * (.6 + .8 * noise(3, 18, 5, 2))[..., None]; s.spec = np.full((PH, PW), .12, np.float32); s.halo = np.zeros((PH, PW), np.float32); s.core = s.halo.copy(); s.cover = s.halo.copy()
        br = np.zeros_like(s.h)                               # the wall: big black bricks
        for r in range(9):
            for c in range(-1, 9): d = rect(c * 62 + (r % 2) * 31, r * 31, 61, 30, 3); br = np.maximum(br, np.clip(-d / 2.2, 0, 1))
        s.h += br * 2.2; s.dents = noise(5, 5, 2.4) * .75 + noise(6, 1.1) * .16
    def put(s, d, base, bevel, top, mat, spec=.8, rough=1.0):
        s.cover = np.maximum(s.cover, np.clip(.5 - d * Z, 0, 1))
        a = np.clip(.5 - d * Z, 0, 1); k = np.clip(-d / bevel, 0, 1); hh = base + top * np.sin(k * math.pi / 2) + s.dents * rough * k
        s.h = s.h * (1 - a) + hh * a; s.alb = s.alb * (1 - a[..., None]) + np.array(mat, np.float32) * a[..., None]; s.spec = s.spec * (1 - a) + spec * a
    def plate(s, d, base=4): s.put(d, base, 2.2, 3, BRASS, 1.1, .35); s.put(d + 2.6, base + 1, 1.2, 1.2, IRON, .85)
    def sink(s, d, base=1.5, rim=True):
        if rim: s.put(d - 1.6, base + 5, 1.2, 1.6, BRASS, 1.1, .2)
        s.put(d, base + 3, 3, -3, HOLLOW, .25, .3)
    def rivet(s, x, y, r=1.9, mat=BRASS): s.put(disc(x, y, r), 8, r, 2.4, mat, 1.2, .1)
    def melt(s, d, w, k=1.0):                                 # metal that runs in a groove: a coloured glow and a white-hot middle, kept apart so the game can colour them
        t = np.clip(np.clip(1 - d / w, 0, 1) * 1.5 * (.6 + .7 * noise(11, 7, 3)), 0, 1); s.halo += k * (t * 1.25 - t ** 4 * .24 + np.exp(-np.maximum(d - w, 0) / 4.5) * .20); s.core += k * t ** 4 * .8
    def groove(s, d, w): a = np.clip(.5 - (d - w) * Z, 0, 1); s.h -= a * 2.4; s.alb *= (1 - .75 * a)[..., None]
    def normals(s):
        gy, gx = np.gradient(s.h * Z * .55); n = np.dstack([-gx, -gy, np.ones_like(gx)]); s.n = n / np.linalg.norm(n, axis=2, keepdims=True)
        s.ao = np.clip(1 - np.maximum(blur(s.h, 3.5) - s.h, 0) * .20, .25, 1) * np.clip(1 - np.maximum(blur(s.h, 1.0) - s.h, 0) * .22, .4, 1)
    def lamp(s, x, y, z, reach):                              # what one white lamp adds: (on the material, on its shine)
        l = np.dstack([x - X, y - Y, z - s.h]); r = np.linalg.norm(l, axis=2); l /= r[..., None]; f = 1 / (1 + (r / reach) ** 2); df = np.clip((s.n * l).sum(2), 0, 1); hv = l + np.array([0, 0, 1.]); hv /= np.linalg.norm(hv, axis=2, keepdims=True)
        return df * f, np.clip((s.n * hv).sum(2), 0, 1) ** 26 * s.spec * f * 1.6
    def lit(s, lamps):
        o = s.alb * .30
        for x, y, z, c, reach in lamps: df, sp = s.lamp(x, y, z, reach); o = o + (s.alb * df[..., None] + (s.alb * .75 + .055) * sp[..., None]) * np.array(c)
        return o * s.ao[..., None]
def bloom(g): return blur(np.clip(g - .25, 0, 2), 5) * .55 + blur(np.clip(g - .45, 0, 2), 16) * .5
def tone(o): o = o / (1 + np.maximum(o - .8, 0) * .8); return np.clip(o * 1.06 - .012, 0, 1) ** (1 / 1.5)
def crystal(s, x, y, size, seed):
    R = random.Random(seed)
    for i in sorted(range(7), key=lambda i: -abs(i - 3)):
        a = -math.pi / 2 + (i - 3) * .27 + R.uniform(-.08, .08); L = size * (1 - .14 * abs(i - 3)) * R.uniform(.8, 1.1); w = size * R.uniform(.09, .14); ux, uy = math.cos(a), math.sin(a); q = lambda u, v: (x + (i - 3) * size * .10 + ux * u - uy * v, y + uy * u + ux * v)
        for v0, v1, k in ((-w, -.1 * w, .95), (-.1 * w, w, .42)):
            d = poly([q(0, v0), q(L * .8, v0), q(L, (v0 + v1) * .1), q(L * .8, v1), q(0, v1)]); m = np.clip(.5 - d * Z, 0, 1)[..., None]; f = np.clip(((X - x) * ux + (Y - y) * uy) / L, 0, 1)[..., None]
            m = m[..., 0]; f = f[..., 0]; s.halo = s.halo * (1 - m) + m * k * (.10 + .75 * f ** 1.5); s.core = s.core * (1 - m) + m * f ** 6 * .30 * k; s.alb = s.alb * (1 - m[..., None]) + m[..., None] * np.array((.10, .07, .15)) * k; s.h = s.h * (1 - m) + m * 7; s.cover = np.maximum(s.cover, m)
