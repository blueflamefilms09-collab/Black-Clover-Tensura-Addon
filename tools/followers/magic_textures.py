"""Paints the height maps of the followers' magic (textures/particle/magic_*.png, read by vfx/client/follower/MagicMesh.java). White, the height is the alpha. python3 -B tools/followers/magic_textures.py [out dir]  Needs numpy + pillow."""
import os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
OUT = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(os.path.abspath(__file__)), *"../../src/main/resources/assets/anime_multiverse/textures/particle".split("/"))
tau = 2 * np.pi; R = np.random.RandomState(7)
def noise(h, w, fy, fx, seed):
    """value noise that repeats at every edge"""
    g = np.random.RandomState(seed).rand(fy, fx); y, x = np.mgrid[0:h, 0:w]; y, x = y * fy / h, x * fx / w; a, b = y.astype(int), x.astype(int); s = lambda t: t * t * (3 - 2 * t); u, v = s(y - a), s(x - b); G = lambda i, j: g[(a + i) % fy, (b + j) % fx]
    return (G(0, 0) * (1 - v) + G(0, 1) * v) * (1 - u) + (G(1, 0) * (1 - v) + G(1, 1) * v) * u
def fbm(h, w, fy, fx, seed, n=4): o = sum(noise(h, w, fy << i, fx << i, seed + i) * .55 ** i for i in range(n)); return (o - o.min()) / (o.max() - o.min())
def bend(img, dy, dx): h, w = img.shape; y, x = np.mgrid[0:h, 0:w]; return img[(y + dy).astype(int) % h, (x + dx).astype(int) % w]
def even(a): r = a.ravel().argsort().argsort().reshape(a.shape); return r / r.max()                 # every height equally often: burning away goes at a steady pace
def save(name, a, size=None):
    a = np.clip(a, 0, 1) * 255; a = np.round(a / 4) * 4; o = np.full((*a.shape, 4), 255, np.uint8); o[..., 3] = np.clip(a, 0, 255); im = Image.fromarray(o)
    if size: im = im.resize(size, Image.LANCZOS)
    os.makedirs(OUT, exist_ok=True); im.save(os.path.join(OUT, f"magic_{name}.png"), optimize=True)
N = 128; y, x = np.mgrid[0:N, 0:N]; u, v = (x + .5) / N * 2 - 1, (y + .5) / N * 2 - 1; r = np.hypot(u, v); ang = np.arctan2(v, u)
w1, w2 = fbm(N, N, 3, 3, 11), fbm(N, N, 3, 3, 21)
flame = bend(fbm(N, N, 2, 5, 31), w1 * 34, w2 * 26); veins = 1 - np.abs(bend(fbm(N, N, 2, 4, 41), w2 * 30, w1 * 30) * 2 - 1); save("flame", even(flame * .62 + veins ** 3 * .55))      # tongues with bright veins, runs along v
st = even(noise(N, N, 1, 24, 51) * .5 + bend(fbm(N, N, 1, 14, 61, 3), w1 * 14, w2 * 6) * .8); save("streak", st)
side = np.cos(u * np.pi / 2) ** 1.1; save("ribbon", side * (.42 + .75 * even(bend(fbm(N, N, 2, 7, 71), w1 * 22, w2 * 10))))
puff = np.clip(1.05 - r, 0, 1) ** 1.2 * (.35 + .85 * even(bend(fbm(N, N, 3, 3, 81), w1 * 26, w2 * 26))); save("smoke", puff * (r < 1), (64, 64))
# a single tongue of fire, root at the bottom of the picture (v = 1), point at the top
wob = np.sin(v * 4.2 + 1) * .16 * (1 - (v + 1) / 2); wide = np.clip((v + 1) / 2, 0, 1) ** .75 * np.sqrt(np.clip(1 - np.clip((v - .45) / .55, 0, 1) ** 2, 0, 1)) * .72 + 1e-3; q = np.clip(1 - np.abs(u - wob) / wide, 0, 1)
save("lick", q ** .7 * (.45 + .65 * even(bend(fbm(N, N, 3, 5, 91), w1 * 20, w2 * 16))) * np.clip((v + 1) * 5, 0, 1), (64, 64))
save("spark", np.clip(np.exp(-(np.abs(u) * 26)) * (1 - np.abs(v)) ** 1.6 + np.exp(-(np.abs(v) * 26)) * (1 - np.abs(u)) ** 1.6 * .7 + np.exp(-r * r * 40), 0, 1) * (r < 1), (64, 64))
save("crack", np.clip(1 - r, 0, 1) ** .5 * np.clip(1 - np.abs(np.sin(ang * 4.5 + (fbm(N, N, 4, 4, 101) - .5) * 5 + np.sin(r * 9) * .5)) * r * 9, 0, 1))
save("leaf", (np.clip(1 - np.abs(u) / (np.sqrt(np.clip(1 - v * v, 0, 1)) * (.62 + .2 * v) + 1e-3), 0, 1) ** .45) * (.62 + .2 * (np.abs(np.sin((v * 5 - np.abs(u) * 4) * 3)) < .25) + .4 * (np.abs(u) < .06)), (64, 64))
cr = even(fbm(64, 64, 4, 4, 111)); save("moon", .80 + .2 * cr)                               # firm all over, a little lighter and darker: moons, black discs, bodies
# the face of the moon seen from the front: pale stone, a few seas and craters with a lit lip, in 64 big pixels
c64 = (np.mgrid[0:64, 0:64] + .5) / 32 - 1; face = .80 + .20 * fbm(64, 64, 6, 6, 121); sea = fbm(64, 64, 3, 3, 131); face -= .30 * np.clip((sea - .56) * 6, 0, 1)
for cx, cy, cr in ((-.42, -.30, .20), (.50, .34, .23), (.62, -.36, .15), (-.20, .52, .17), (.14, -.02, .12), (.80, .02, .11), (-.70, .18, .13), (.20, -.68, .15), (.34, .74, .10), (-.05, -.42, .08), (-.55, .60, .09), (.90, -.22, .06), (.38, .08, .07)):
    q = np.hypot(c64[1] - cx, c64[0] - cy) / cr; face -= .46 * np.clip((1 - q) * 5, 0, 1) * (.75 + .25 * (c64[1] - cx - c64[0] + cy) / cr); face += .16 * np.exp(-((q - 1.1) * 7) ** 2)
save("moon_face", np.kron(np.clip(face, .22, 1), np.ones((2, 2))))
# ---- the signs: drawn as lines at four times the size, with a thin glow round them
S = 1024; C = S / 2
class Sign:
    def __init__(s): s.im = Image.new("L", (S, S)); s.d = ImageDraw.Draw(s.im)
    def p(s, a, k): return (C + np.sin(a) * k * C, C - np.cos(a) * k * C)
    def circle(s, k, w=8): s.d.ellipse([C - k * C, C - k * C, C + k * C, C + k * C], outline=255, width=w)
    def line(s, pts, w=8): s.d.line(pts, fill=255, width=w, joint="curve")
    def poly(s, n, k, turn=0., step=1, w=7): q = [s.p(tau * i * step / n + turn, k) for i in range(n)]; [s.line([q[i], q[(i + 1) % n]], w) for i in range(n)]
    def dot(s, a, k, m): x, y = s.p(a, k); s.d.ellipse([x - m, y - m, x + m, y + m], fill=255)
    def ticks(s, n, k0, k1, w=5): [s.line([s.p(tau * i / n, k0), s.p(tau * i / n, k1)], w) for i in range(n)]
    def glyphs(s, n, k, size, set_):
        """small signs standing on a ring, each a few strokes in its own square (-1..1, up = outward)"""
        for i in range(n):
            a = tau * i / n; o, t = np.array((np.sin(a), -np.cos(a))), np.array((np.cos(a), np.sin(a))); c = np.array((C, C)) + o * k * C
            for stroke in set_[i % len(set_)]: s.line([tuple(c + (t * X + o * Y) * size) for X, Y in stroke], 7)
    def moon(s, a, k, m, lit):
        x, y = s.p(a, k); s.d.ellipse([x - m, y - m, x + m, y + m], fill=255)
        if lit < 1: e = m * 2 * lit; s.d.ellipse([x - m + e, y - m, x + m + e, y + m], fill=0); s.d.ellipse([x - m, y - m, x + m, y + m], outline=255, width=4)
    def save(s, name): a = np.asarray(s.im.resize((256, 256), Image.LANCZOS), float) / 255; g = np.asarray(s.im.filter(ImageFilter.GaussianBlur(14)).resize((256, 256), Image.LANCZOS), float) / 255; save("sign_" + name, np.clip(a * .95 + g * .55, 0, 1))
arc = lambda x, y, m, a, b, n=9: [(x + m * np.sin(q), y + m * np.cos(q)) for q in np.linspace(a, b, n)]
SUNS = [[arc(0, 0, .55, 0, tau), [(0, .55), (0, 1)], [(0, -.55), (0, -1)]], [arc(0, 0, .8, .5, 5.8), arc(.25, 0, .5, .3, 6)], [[(-.7, -.8), (0, .9), (.7, -.8)], [(-.35, 0), (.35, 0)]], [arc(0, .2, .6, -1.6, 1.6), [(0, .2), (0, -1)], [(-.5, -.6), (.5, -.6)]], [[(-.6, .8), (.6, .8), (-.6, -.8), (.6, -.8)]]]
FANGS = [[[(-.6, .9), (0, -.9), (.6, .9)], [(0, .9), (0, -.2)]], [[(-.7, -.8), (-.2, .9), (.2, -.3), (.7, .8)]], [arc(0, 0, .8, .7, 4.6), [(-.1, -.1), (.8, .8)]], [[(-.8, 0), (0, .9), (.8, 0), (0, -.9), (-.8, 0)], [(0, .4), (0, -.4)]]]
TWIGS = [[[(0, -1), (0, 1)], [(0, -.2), (.7, .5)], [(0, -.6), (-.7, .1)]], [arc(0, .3, .6, -2.6, 2.6), [(0, .3), (0, -1)]], [[(-.6, -.9), (-.6, .9)], [(-.6, .9), (.6, .2)], [(-.6, .2), (.6, -.5)]], [[(0, -1), (0, 1)], arc(0, .3, .7, 1.2, 5.1)]]
WINDS = [[[(-.7, -.7), (.7, .7)], [(0, .8), (.7, .7), (.8, 0)]], [arc(0, 0, .75, 0, 4.7), [(.0, .75), (.5, 1)]], [[(-.8, .4), (0, .9), (.8, .4)], [(-.8, -.3), (0, .2), (.8, -.3)]], [[(0, -1), (0, 1)], [(-.5, .4), (0, 1), (.5, .4)]]]
DEWS = [[arc(0, -.2, .55, 0, tau), [(-.4, .2), (0, 1), (.4, .2)]], [arc(-.35, 0, .6, .4, 2.7), arc(.35, 0, .6, 3.6, 5.9)], [[(0, -.9), (0, .9)], [(-.7, .2), (.7, .2)]], [arc(0, -.5, .5, -1.6, 1.6), arc(0, .4, .5, -1.6, 1.6)]]
s = Sign(); s.circle(.96, 10); s.circle(.90, 5); s.circle(.68, 6); s.glyphs(20, .79, 38, SUNS); s.poly(5, .66, 0, 2); s.circle(.40, 9); s.circle(.30, 5); s.ticks(40, .30, .38, 5); [s.moon(tau * i / 5, .54, 44, (0, .25, .5, .75, 1)[i]) for i in range(5)]; s.save("sun")
s = Sign(); s.circle(.95, 16); s.circle(.62, 6); s.glyphs(14, .78, 54, FANGS); s.poly(3, .60, 0); s.poly(3, .60, np.pi); [s.line([s.p(tau * i / 9 + q * .35, .30 + q * .28) for q in np.linspace(0, 1, 9)], 12) for i in range(9)]; s.circle(.26, 10); s.d.ellipse([C - 32, C - 118, C + 32, C + 118], fill=255); s.save("dragon")
s = Sign(); s.circle(.96, 7); s.circle(.70, 7); s.glyphs(18, .83, 46, TWIGS); [s.line([s.p(tau * i / 6 + b * .5 * q * q, .1 + .58 * q) for q in np.linspace(0, 1, 9)], 9) for i in range(6) for b in (-1, 0, 1)]; [s.dot(tau * i / 12, .60, 16) for i in range(12)]; s.circle(.12, 9); s.save("tree")
s = Sign(); s.circle(.96, 6); s.circle(.88, 12); s.circle(.62, 5); s.glyphs(16, .75, 44, WINDS); s.poly(8, .60, 0, 3, 5); s.poly(4, .60, 0, 1, 10); s.ticks(4, .12, .60, 12); s.circle(.14, 8); s.save("sky")
s = Sign(); s.circle(.96, 6); s.circle(.74, 6); s.glyphs(16, .85, 40, DEWS)
for n, k0, k1, wd, t in ((8, .30, .72, .30, 0), (8, .16, .50, .34, tau / 16), (6, .02, .28, .42, 0)):
    for i in range(n): a = tau * i / n + t; [s.line([s.p(a + b * wd * np.sin(q * np.pi) ** .8, k0 + (k1 - k0) * q) for q in np.linspace(0, 1, 15)], 8) for b in (-1, 1)]
s.save("lotus")
print("ok", sum(os.path.getsize(os.path.join(OUT, f)) for f in os.listdir(OUT) if f.startswith("magic_")))
