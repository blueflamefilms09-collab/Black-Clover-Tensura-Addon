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
# ---- the casting sigils (MagicMesh.sigil): three rings that turn apart from each other, so nothing may cross the gaps at .60 and .80. Outside the double ring with its small satellites, between them the script, inside the figure of the school. Own designs
class Sigil(Sign):
    THIN = 5
    def oval(s, x, y, m, w=5, fill=None): s.d.ellipse([x - m, y - m, x + m, y + m], outline=255, width=w, fill=fill)
    def sat(s, n, k, m, draw=None, turn=0.):
        """satellite circles sitting on the ring: the ring is cut away under them"""
        for i in range(n): x, y = s.p(tau * i / n + turn, k); s.oval(x, y, m, 6, 0); draw and draw(x, y, tau * i / n + turn, i)
    def arc(s, k, a, b, w=5): s.line([s.p(q, k) for q in np.linspace(a, b, max(3, int(abs(b - a) * 24)))], w)
    def curve(s, f, n=60, w=6): s.line([s.p(*f(q)) for q in np.linspace(0, 1, n)], w)
    def fill(s, pts): s.d.polygon([s.p(a, k) for a, k in pts], fill=255)
    def save(s, name): a = np.asarray(s.im.resize((256, 256), Image.LANCZOS), float) / 255; g = np.asarray(s.im.filter(ImageFilter.GaussianBlur(11)).resize((256, 256), Image.LANCZOS), float) / 255; f = np.clip(a * .98 + g * .42, 0, 1) * (np.hypot(*(np.mgrid[0:256, 0:256] - 127.5)) < 127); save("sigil_" + name, f)
VOIDS = [[[(-.7, .8), (.7, .8), (.7, -.8)], [(-.7, .2), (.1, .2), (.1, -.8)]], [[(-.7, -.8), (-.7, .8), (.7, .8), (.7, 0), (0, 0)]], [[(0, .9), (0, .2)], [(-.7, 0), (.7, 0)], [(0, -.2), (0, -.9)]], [[(-.7, .8), (.7, -.8)], [(-.7, -.1), (-.7, -.8), (0, -.8)]], [[(-.7, -.8), (.7, -.8), (.7, .8)], [(-.3, .8), (-.3, -.2), (.3, -.2)]]]
RIMES = [[[(0, -.9), (0, .9)], [(-.6, .4), (0, 0), (.6, .4)]], [[(-.6, -.9), (-.6, .9), (.6, 0), (-.6, -.3)]], [[(-.6, .9), (-.6, -.9)], [(.6, .9), (.6, -.9)], [(-.6, .5), (.6, -.1)]], [[(0, .9), (.6, .3), (0, -.3), (-.6, .3), (0, .9)], [(0, -.3), (0, -.9)]], [[(-.6, .9), (0, .3), (.6, .9)], [(0, .3), (0, -.9)], [(-.5, -.5), (.5, -.5)]]]
GUSTS = [[arc(0, .1, .7, -2.2, 1.6), [(0, .1), (.2, -.9)]], [[(-.8, .6), (.6, .6)], arc(.5, .25, .35, 0, 3), [(-.8, -.1), (.2, -.1)], [(-.8, -.7), (.6, -.7)]], [arc(-.35, 0, .55, 0, tau, 13), [(.2, 0), (.9, .7)]], [arc(0, 0, .8, 2.4, 6.6), [(0, .8), (0, -.2)]]]
INKS = [[[(-.7, .9), (-.7, -.9), (.6, -.9)], [(-.7, 0), (.4, 0)]], [arc(0, .3, .6, -2.4, 2.2), [(-.5, -.9), (.6, -.9)]], [[(-.6, .9), (.6, .9)], [(0, .9), (0, -.9)], arc(0, -.5, .4, 1.6, 4.7)], [[(-.6, -.9), (0, .9), (.6, -.9)], [(0, .3), (0, -.4)]], [[(-.6, .9), (-.6, .1), (.6, .1), (.6, -.9)], [(.6, .9), (.6, .6)]]]
G = lambda n, set_, size=48, s=None: s.glyphs(n, .70, size, set_)
# heaven: an archer's astrolabe. Eight small arrowheads look inward from the ring, in it a star of eight and the four winds as arrows
s = Sigil(); s.circle(.975, 6); s.circle(.93, 4); s.circle(.825, 5); s.ticks(72, .935, .965, 4); [s.fill([(a, .84), (a - .045, .905), (a, .888), (a + .045, .905)]) for a in tau * (np.arange(16) + .5) / 16]
s.sat(4, .90, 50, lambda x, y, a, i: (s.oval(x, y, 30, 4), s.oval(x, y, 11, 5, 255))); G(16, WINDS, s=s); s.circle(.58, 5); s.circle(.545, 3); s.poly(8, .54, 0, 3, 5); s.circle(.215, 5)
for i in range(4): a = tau * i / 4 + tau / 8; s.line([s.p(a, .06), s.p(a, .47)], 5); s.fill([(a, .53), (a - .10, .40), (a, .43), (a + .10, .40)])
s.poly(4, .15, 0, 1, 5); s.save("heaven")
# eclipse: the ring carries the five moons, two circles slide over each other in the middle and leave a crescent, thin rays stand round it
s = Sigil(); s.circle(.985, 4); s.circle(.90, 10); s.circle(.825, 4); [s.moon(tau * i / 5, .90, 48, (0, .25, .5, .75, 1)[i]) for i in range(5)]; [s.arc(.945, tau * i / 5 + .24, tau * (i + 1) / 5 - .24, 4) for i in range(5)]; G(15, SUNS, s=s)
s.circle(.58, 5); [s.line([s.p(tau * i / 30, .43), s.p(tau * i / 30, .55 if i % 3 == 0 else .49)], 6 if i % 3 == 0 else 4) for i in range(30)]; s.circle(.40, 6); s.oval(C, C, .35 * C, 5, 255); s.oval(C + 38, C - 30, .29 * C, 5, 0); s.oval(C + 38, C - 30, .16 * C, 4); s.oval(C + 38, C - 30, 14, 4, 255); s.save("eclipse")
# dragon: a ring of claws, three of them longer; a slit eye between two triangles
s = Sigil(); s.circle(.86, 9); s.circle(.825, 4)
for i in range(18): a = tau * i / 18; k = .985 if i % 3 == 0 else .935; s.fill([(a - .075, .875), (a - .02, .92), (a + .085, k), (a + .06, .91), (a + .07, .875)])
G(12, FANGS, 54, s); s.circle(.58, 9); s.poly(3, .56, 0, 1, 7); s.poly(3, .56, np.pi, 1, 7); [s.curve(lambda q: (tau * i / 3 + tau / 12 + q * .9, .50 - .22 * q), 14, 10) for i in range(6)]
s.d.ellipse([C - 118, C - 118, C + 118, C + 118], fill=0); s.line([s.p(np.pi / 2 * 3 + q * np.pi, .23 * (1 - .52 * np.sin(q * np.pi))) for q in np.linspace(0, 1, 20)], 8); s.line([s.p(np.pi / 2 + q * np.pi, .23 * (1 - .52 * np.sin(q * np.pi))) for q in np.linspace(0, 1, 20)], 8); s.fill([(0, .12), (np.pi / 2, .035), (np.pi, .12), (np.pi * 1.5, .035)]); s.save("dragon")
# nature: two shoots wind round each other as the ring, leaves on them; roots and branches of one tree in six
s = Sigil(); [s.curve(lambda q: (q * tau, .90 + .045 * np.sin(q * tau * 12 + p)), 400, 7) for p in (0, np.pi)]
for i in range(12):
    a = tau * (i + .25) / 12; s.fill([(a - .06, .90), (a, .945), (a + .07, .90), (a, .87)])
s.circle(.825, 4); G(16, TWIGS, s=s); s.circle(.58, 5)
for i in range(6):
    a = tau * i / 6; s.curve(lambda q: (a, .12 + .40 * q), 3, 9)
    for b in (-1, 1): s.curve(lambda q: (a + b * .40 * q ** .7, .24 + .24 * q), 14, 6); s.curve(lambda q: (a + b * .22 * q ** .7, .38 + .13 * q), 12, 5); x, y = s.p(a + b * .40, .49); s.oval(x, y, 12, 4, 255)
    x, y = s.p(a, .54); s.oval(x, y, 10, 4, 255)
s.circle(.12, 7); s.circle(.06, 5); s.save("nature")
# dawn: scallops of light outside, a lotus seen from above with a rising sun in it
s = Sigil(); s.circle(.835, 6)
for i in range(16): a = tau * i / 16; s.curve(lambda q: (a + (q - .5) * tau / 16, .845 + .135 * np.sin(q * np.pi) ** .6), 20, 6); s.curve(lambda q: (a + (q - .5) * tau / 30, .85 + .075 * np.sin(q * np.pi) ** .7), 12, 4)
[s.oval(*s.p(tau * (i + .5) / 16, .955), 9, 4, 255) for i in range(16)]; G(12, DEWS, 48, s); s.circle(.58, 4)
for n, k0, k1, wd, t in ((8, .20, .565, .26, 0), (8, .16, .44, .22, tau / 16)):
    for i in range(n): a = tau * i / n + t; [s.curve(lambda q: (a + b * wd * np.sin(q * np.pi) ** .85, k0 + (k1 - k0) * q), 24, 6) for b in (-1, 1)]; s.line([s.p(a, k0 + .08), s.p(a, k1 - .09)], 3)
s.d.ellipse([C - 96, C - 96, C + 96, C + 96], fill=0); s.circle(.175, 6); s.ticks(12, .10, .145, 5); s.oval(C, C, 34, 5, 255); s.save("dawn")
# void: broken rings that do not close, square signs, squares that sink into each other until a hole is left
s = Sigil(); [s.arc(.975, tau * i / 3 + .12, tau * (i + 1) / 3 - .30, 8) for i in range(3)]; [s.arc(.925, tau * i / 5 + .5, tau * (i + 1) / 5 + .22, 4) for i in range(5)]; [s.arc(.835, tau * i / 4 + .1, tau * (i + 1) / 4 - .12, 6) for i in range(4)]
for i in range(6): x, y = s.p(tau * i / 6 + .1, .88); q = tau * i / 6 + .1; d = 26; s.d.polygon([(x + d * np.cos(q + j * np.pi / 2), y + d * np.sin(q + j * np.pi / 2)) for j in range(4)], outline=255, fill=0, width=6)
G(14, VOIDS, 46, s); [s.poly(4, .575 * .80 ** i, i * .235, 1, 7 if i % 2 == 0 else 4) for i in range(7)]; s.oval(C, C, 30, 5, 255); s.oval(C, C, 20, 4, 0); s.save("void")
# frost: a six-sided ring with a crystal on each corner and a snow star
s = Sigil(); s.poly(6, .975, 0, 1, 6); s.circle(.825, 5); s.poly(6, .935, 0, 1, 3)
for i in range(6): a = tau * i / 6; s.d.polygon([s.p(a, .985), s.p(a + .055, .90), s.p(a, .835), s.p(a - .055, .90)], outline=255, fill=0, width=6); s.line([s.p(a, .97), s.p(a, .85)], 4)
G(18, RIMES, 44, s); s.poly(6, .58, tau / 12, 1, 5)
for i in range(6):
    a = tau * i / 6; s.line([s.p(a, .05), s.p(a, .55)], 8)
    for k, l in ((.24, .11), (.35, .13), (.46, .08)): o, t = np.array((np.sin(a), -np.cos(a))), np.array((np.cos(a), np.sin(a))); c = np.array((C, C)) + o * k * C; [s.line([tuple(c), tuple(c + (o * .75 + t * b) * l * C)], 6) for b in (-1, 1)]
s.poly(6, .15, 0, 1, 6); s.save("frost")
# storm: gusts of different length as the ring, three eyes of wind on it, a three-armed whirl
s = Sigil(); [s.arc(.835 + .035 * k, tau * i / 3 + .45 + .16 * k, tau * i / 3 + 1.95 - .22 * abs(k - 1), 8 - k) for i in range(3) for k in range(5) if k < 4]
s.sat(3, .885, 58, lambda x, y, a, i: [s.line([(x + 44 * (1 - q) * np.cos(a + q * 9), y + 44 * (1 - q) * np.sin(a + q * 9)) for q in np.linspace(0, .9, 30)], 6)]); G(15, GUSTS, 48, s); s.circle(.58, 5)
for i in range(3): [s.curve(lambda q: (tau * i / 3 + 2.6 * q + .16 * j, .06 + .49 * q ** 1.1), 40, 8 - 2 * j) for j in range(3)]
s.circle(.05, 6); s.save("storm")
# the burning book: the ring is written lines, four seals with a flame on it; an open book in a square, fire rising from the fold
s = Sigil(); s.circle(.98, 6)
for k in (.945, .905, .865):
    a = .0; i = int(k * 1000)
    while a < tau - .05: l = .05 + .16 * np.random.RandomState(i).rand(); s.arc(k, a, min(a + l, tau - .03), 7); a += l + .05; i += 1
s.circle(.825, 4); s.sat(4, .90, 52, lambda x, y, a, i: s.d.polygon([(x + np.sin(a) * v - np.cos(a) * u, y - np.cos(a) * v - np.sin(a) * u) for u, v in ((0, 40), (14, 8), (22, -14), (10, -32), (-10, -32), (-22, -14), (-14, 14), (-4, 8))], fill=255), tau / 8)
G(14, INKS, 48, s); s.poly(4, .575, 0, 1, 7); s.poly(4, .575, tau / 8, 1, 4); s.d.ellipse([C - 185, C - 185, C + 185, C + 185], fill=0); s.circle(.36, 5)
for b in (-1, 1):
    X = lambda u, v: (C + b * u, C + v); s.line([X(0, 88), X(40, 66), X(95, 60), X(140, 76), X(140, -30), X(95, -46), X(40, -40), X(0, -18), X(0, 88)], 7); [s.line([X(24, y), X(70, y - 14), X(118, y - 4)], 5) for y in (0, 24, 48)]
s.d.polygon([(C, C - 150), (C + 16, C - 104), (C + 42, C - 76), (C + 30, C - 44), (C, C - 24), (C - 30, C - 44), (C - 42, C - 84), (C - 18, C - 92)], fill=255); s.save("book")
# a cloud lit from above, soft at its edge (seen as height it is a heap of round heads)
c = np.zeros((N, N)); Rc = np.random.RandomState(5)
for i in range(26): a, q, m = Rc.rand() * tau, Rc.rand() ** .6 * .52, .20 + .20 * Rc.rand(); d = np.hypot(u - q * np.cos(a), (v - q * np.sin(a) * .8)) / m; c = np.maximum(c, np.sqrt(np.clip(1 - d * d, 0, 1)) * (1 - q * .55))
c = np.asarray(Image.fromarray((c * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(3.5)), float) / 255; save("cloud", c * (.62 + .5 * fbm(N, N, 4, 4, 121)) * np.clip((1 - r) * 5, 0, 1))
# a spiral galaxy seen from above: two wide arms that fray, dark lanes in them, a bright heart, single stars
M = 256; gy, gx = np.mgrid[0:M, 0:M]; gu, gv = (gx + .5) / M * 2 - 1, (gy + .5) / M * 2 - 1; gr = np.hypot(gu, gv); ga = np.arctan2(gv, gu); wave = ga * 2 - np.log(gr + .06) * 5.2; gn = fbm(M, M, 5, 5, 131); gm = fbm(M, M, 9, 9, 141, 3)
arm = (.5 + .5 * np.cos(wave + (gn - .5) * 2.6)) ** 1.7; lane = np.clip(1 - np.abs(np.sin(wave * .5 + .55 + (gm - .5) * 1.2)) * 5, 0, 1)
g = (arm * (.45 + .75 * gm) * np.clip(1 - gr, 0, 1) ** .55 * np.clip(gr * 5, 0, 1) * (1 - .55 * lane) + .16 * gn) * np.clip((1 - gr) * 3, 0, 1) + np.exp(-gr * gr * 34) * 1.1; Rg = np.random.RandomState(9)
for i in range(150): q, w, k = Rg.rand() ** .7 * .9, Rg.rand() * tau, .4 + .6 * Rg.rand(); g += k * np.exp(-((gu - q * np.cos(w)) ** 2 + (gv - q * np.sin(w)) ** 2) * (9000 if i % 6 else 3500))
save("galaxy", g)
# northern light: v runs along the curtain (it repeats), u goes up it: a sharp bright hem at the bottom, rays of different length that thin out to the top
h = np.linspace(0, 1, N)[None, :]; ray = even(noise(N, N, 22, 1, 151)[:, :1] * .8 + noise(N, N, 9, 1, 161)[:, :1] + .35 * noise(N, N, 64, 1, 171)[:, :1]); tall = .62 + .38 * even(noise(N, N, 7, 1, 181)[:, :1])
save("aurora", np.clip(h * 14, 0, 1) * np.clip(1 - h / tall, 0, 1) ** .85 * (.42 + .68 * ray) * (1 + .35 * np.exp(-((h - .07) / .05) ** 2)))
# the band of the milky way: u runs along it (it repeats), v across: thin heaps of light and a dark lane that branches down its middle. Its stars are single sprites
yy = (np.arange(M) + .5) / M * 2 - 1; ma, mb, mc = fbm(M, M, 4, 4, 191), fbm(M, M, 5, 6, 201, 5), fbm(M, M, 12, 14, 211, 4); mid = .16 * np.sin(np.arange(M) / M * tau + 1)[None, :] + (ma - .5) * .35; q = yy[:, None] - mid
g = np.exp(-np.abs(q / .46) ** 1.7) * (.30 + .75 * even(bend(mb, (ma - .5) * 60, (mc - .5) * 50))) * (.72 + .45 * mc); g *= 1 - .8 * np.exp(-((q + (mc - .5) * .5 + .04) / .075) ** 2) * np.clip(ma * 2.4 - .4, 0, 1)
save("milky", g / g.max() * np.clip((1 - np.abs(yy[:, None])) * 4, 0, 1))
# moon: the ring carries the eight phases on a thin orbit, the script is crescents and notches, in the middle three sabre moons chase each other round a small full one
CUTS = [[arc(0, 0, .8, .4, 2.8), arc(-.35, 0, .75, .75, 2.4)], [[(0, .9), (0, -.9)], arc(0, .1, .55, -1.5, 1.5)], [arc(0, 0, .8, 3.5, 5.9), arc(.35, 0, .75, 3.9, 5.5), [(.2, 0), (.8, 0)]], [arc(0, -.1, .6, 1.7, 4.6), [(0, .9), (0, .1)]], [[(-.6, .7), (.6, .7)], arc(0, -.3, .6, -1.2, 1.2), [(0, -.3), (0, -.9)]]]
s = Sigil(); s.circle(.985, 4); s.circle(.835, 6); s.circle(.905, 4)
def phase(x, y, a, i):
    o, t = np.array((np.sin(a), -np.cos(a))), np.array((np.cos(a), np.sin(a))); P = lambda u, v, m=40: tuple(np.array((x, y)) + (t * u + o * v) * m); e = np.cos(np.pi * i / 4); sg = 1 if i <= 4 else -1; w = np.linspace(-np.pi / 2, np.pi / 2, 20)
    if i: s.d.polygon([P(sg * np.cos(q), np.sin(q)) for q in w] + [P(sg * e * np.cos(q), np.sin(q)) for q in w[::-1]], fill=255)
s.sat(8, .905, 50, phase); [s.arc(.945, tau * i / 8 + .17, tau * (i + 1) / 8 - .17, 3) for i in range(8)]; G(16, CUTS, 46, s); s.circle(.58, 5); s.circle(.545, 3)
for i in range(3):
    a = tau * i / 3; c = s.p(a, .27); c = np.array(c); m1, m2 = .255 * C, .225 * C; f = lambda q, m, d: tuple(c + d + m * np.array((np.sin(q), -np.cos(q)))); d = np.array((np.sin(a + 2.3), -np.cos(a + 2.3))) * .085 * C
    big = [f(q, m1, 0) for q in np.linspace(0, tau, 80)]; lit = [z for z in big if np.hypot(*(np.array(z) - c - d)) >= m2]; far = max(range(80), key=lambda j: -np.hypot(*(np.array(big[j]) - c - d)) + 0); lit = [big[(far + j) % 80] for j in range(80) if np.hypot(*(np.array(big[(far + j) % 80]) - c - d)) >= m2]
    ins = [f(q, m2, d) for q in np.linspace(0, tau, 160)]; near = min(range(160), key=lambda j: np.hypot(*(np.array(ins[j]) - np.array(lit[-1])))); step = 1 if np.hypot(*(np.array(ins[(near + 8) % 160]) - c)) < m1 else -1; back = []
    for j in range(160):
        z = ins[(near + step * j) % 160]; back.append(z)
        if j > 10 and np.hypot(*(np.array(z) - np.array(lit[0]))) < 9: break
    s.d.polygon(lit + back, fill=255)
s.circle(.10, 5); s.oval(C, C, 26, 5, 255); s.save("moon")
# ---- Gleipnir: a band of chain for MagicMesh.ribbon, one link from the front and one from the edge to a tile. A tile is 4 wires wide and 6 long; every wire is round, with a dark gap where it passes over another
def wire(d, k=.5): return np.clip(1 - (d / k) ** 2, 0, 1) ** .5
Y, X = np.mgrid[0:256, 0:256]; X = ((X + .5) / 256 - .5) * 4; Y = (Y + .5) / 256 * 6; near = lambda c: (Y - c + 3) % 6 - 3
def oval(c, long, wide): q = np.maximum(np.abs(near(c)) - long, 0); return np.abs(np.hypot(X, q) - wide)
face = oval(1.5, .95, 1.18); a = wire(face) * (.60 + .40 * wire(face, .2)); a *= 1 - .45 * (np.abs(near(1.5)) < .62) * (np.abs(np.sin(near(1.5) * 7.6)) < .28) * (face < .3)      # signs cut into its long sides
edge = np.hypot(X, np.maximum(np.abs(near(4.5)) - 1.72, 0)); e = wire(edge, .52) * (.60 + .40 * wire(edge, .18)); a = np.where(edge < .52, e, a * np.clip((edge - .60) * 9, 0, 1)); save("chain", a)
# one arm of a snow crystal, root at v = 0: ribs with ridges, side arms at 60 degrees with their own twigs, small plates at the ends. It lies in a sixth of a circle (half as wide as .577 of its length), and its height falls to the tip, so that it grows out of the root when its alpha rises
rib = Image.new("F", (1024, 1024)); d = ImageDraw.Draw(rib); at = lambda x, y: (512 + x / .5774 * 512, y * 1024); T60 = (np.sin(np.pi / 3), np.cos(np.pi / 3)); ribs = [((0, .05), (0, .97), .025)]
for y0, l in ((.24, .10), (.33, .17), (.43, .235), (.53, .29), (.63, .25), (.72, .185), (.80, .125), (.87, .07)):
    for s in (-1, 1):
        ribs.append(((0, y0), (s * T60[0] * l, y0 + T60[1] * l), .0155))
        for q in np.arange(.075, l - .03, .07):                                              # twigs: one along the arm, one straight out
            p = (s * T60[0] * q, y0 + T60[1] * q); k = min(.05, (l - q) * .55); ribs += [(p, (p[0], p[1] + k), .0085), (p, (p[0] + s * T60[0] * k * .8, p[1] - T60[1] * k * .8), .0085)]
for wd, h in ((1.5, .34), (1., .62), (.55, .84), (.22, 1.)):
    for (a0, b0), (a1, b1), r in ribs: p, q = at(a0, b0), at(a1, b1); w = max(2, int(r * wd * 1024 * 1.5)); d.line([p, q], fill=h, width=w); [d.ellipse([c[0] - w / 2, c[1] - w / 2, c[0] + w / 2, c[1] + w / 2], fill=h) for c in (p, q)]
    for y0, k in ((.915, .055), (.17, .10)): d.polygon([at(0, y0 - k * wd), at(k * .55 * wd, y0 - k * .1 * wd), at(k * .55 * wd, y0 + k * .3 * wd), at(0, y0 + k * wd), at(-k * .55 * wd, y0 + k * .3 * wd), at(-k * .55 * wd, y0 - k * .1 * wd)], fill=h * (.8 if wd > .5 else .55))
a = np.asarray(rib.resize((256, 256), Image.BOX)); haze = np.asarray(Image.fromarray(np.uint8(a * 255)).filter(ImageFilter.GaussianBlur(6)), float) / 255; yy = (np.mgrid[0:256, 0:256][0] + .5) / 256; xx = np.abs((np.mgrid[0:256, 0:256][1] + .5) / 128 - 1) * .5774
save("rime", np.maximum(a, haze * .5) * (1.02 - .52 * np.hypot(xx, yy)) * (xx < yy * .5774 + .004))

# ---- two friezes that repeat along u. They are wrapped as standing bands, or laid down as rings and rosettes (net of MagicMesh)
class Frieze:
    """drawn at four times the size, three tiles side by side so nothing breaks at the seam. x 0..1 along the tile, y 0..1 down the picture"""
    def __init__(s): s.im = Image.new("L", (3 * S, S)); s.d = ImageDraw.Draw(s.im)
    def line(s, pts, w=8): [s.d.line([((x + k) * S, y * S) for x, y in pts], fill=255, width=w, joint="curve") for k in range(3)]
    def oval(s, x, y, m, w=6, fill=None): [s.d.ellipse([(x + k) * S - m, y * S - m, (x + k) * S + m, y * S + m], outline=255, width=w, fill=fill) for k in range(3)]
    def fill(s, pts, c=255): [s.d.polygon([((x + k) * S, y * S) for x, y in pts], fill=c) for k in range(3)]
    def get(s, soft, glow): f = lambda i: np.asarray(i.resize((768, 256), Image.LANCZOS), float)[:, 256:512] / 255; return np.clip(f(s.im) * .98 + f(s.im.filter(ImageFilter.GaussianBlur(soft))) * glow, 0, 1)
bez = lambda a, b, c, d, n=20: [tuple((1 - q) ** 3 * np.array(a) + 3 * (1 - q) ** 2 * q * np.array(b) + 3 * (1 - q) * q * q * np.array(c) + q ** 3 * np.array(d)) for q in np.linspace(0, 1, n)]
# the crown: v 0 .. .62 a band with stones, arches and one tall lily to a tile, with a pearl on a small point between two; v .66 .. 1 the band of the court: swords between two lines and a thorny vine
s = Frieze(); [s.line([(0, y), (1, y)], w) for y, w in ((.605, 12), (.585, 5), (.485, 5), (.465, 9))]
for x in (0, .5): s.fill([(x - .10, .535), (x, .50), (x + .10, .535), (x, .57)]); s.oval(x + .25, .535, 20, 6); s.oval(x + .25, .535, 7, 4, 255)
for b in (-1, 1):
    X = lambda x: .5 + b * x
    s.line(bez((X(.5), .30), (X(.40), .44), (X(.22), .47), (X(.10), .30)), 9); s.line(bez((X(.5), .35), (X(.40), .455), (X(.25), .47), (X(.16), .40)), 4)
    s.line(bez((X(.07), .455), (X(.02), .30), (X(.11), .22), (X(0), .03)), 9)                       # the tall leaf in the middle
    s.line(bez((X(.045), .30), (X(.12), .13), (X(.27), .12), (X(.25), .235)), 9); s.line(bez((X(.25), .235), (X(.21), .27), (X(.165), .235), (X(.20), .205)), 7)      # the two that roll outward
s.line([(.5, .10), (.5, .42)], 5); s.line([(.41, .315), (.59, .315)], 10); s.oval(.5, .385, 16, 5, 255); s.oval(0, .245, 34, 7); s.oval(0, .245, 15, 5, 255); s.line([(0, .285), (0, .455)], 7)
[s.line([(0, y), (1, y)], w) for y, w in ((.685, 5), (.705, 9), (.955, 9), (.975, 5))]
for x in (0, .5):
    s.fill([(x, .725), (x + .022, .765), (x + .018, .865), (x - .018, .865), (x - .022, .765)]); s.line([(x - .075, .872), (x + .075, .872)], 10); s.line([(x, .87), (x, .92)], 9); s.oval(x, .928, 11, 5, 255)
    s.line([(x + .11 + .28 * q, .83 + .055 * np.sin(q * tau)) for q in np.linspace(0, 1, 24)], 7)
    for q, up in ((.12, 1), (.34, -1), (.62, 1), (.84, -1)): c, y0 = x + .11 + .28 * q, .83 + .055 * np.sin(q * tau); s.fill([(c - .018, y0), (c + .028, y0 - up * .045), (c + .018, y0)])
save("crown", s.get(11, .42))
# her silk: v 0 .. .60 cloth in soft folds with small flowers woven in, to .80 the lace of its hem (scallops with a blossom in each); under it a row of four pictures of a quarter each: a blossom, two petals, a pearl
s = Frieze(); wave_ = lambda x: .765 - .045 * abs(np.sin(x * tau)) ** .8
s.line([(0, .598), (1, .598)], 8); s.line([(0, .615), (1, .615)], 4); xs = np.linspace(0, 1, 97); s.line([(x, wave_(x) + .02) for x in xs], 11); s.line([(x, wave_(x) - .012) for x in xs], 4)
def flower(cx, cy, r, w=6, turn=0.):
    for i in range(5):
        a = tau * i / 5 + turn; P = lambda q, k: (cx + r * k * np.sin(a + q), cy - r * k * np.cos(a + q)); s.line(bez(P(0, .22), P(-.75, .75), P(-.45, 1.12), P(0, .88)) + bez(P(0, .88), P(.45, 1.12), P(.75, .75), P(0, .22)), w)
    s.oval(cx, cy, r * S * .17, 4, 255)
for x in (.25, .75): flower(x, .675, .058, 6); [s.line(bez((x + b * .065, .69), (x + b * .12, .64), (x + b * .17, .65), (x + b * .20, .70)), 5) for b in (-1, 1)]; [s.oval(x + b * .215, .715, 11, 5, 255) for b in (-1, 1)]
for x, yy in ((.12, .47), (.62, .40), (.38, .25), (.88, .18)): flower(x, yy, .026, 4, x * 9)
lace = s.get(9, .4); py_, px_ = np.mgrid[0:256, 0:256] / 256.; fold = .5 + .30 * np.sin(px_ * tau * 3 + .7 * np.sin(px_ * tau * 2)) + .20 * np.sin(px_ * tau * 7 + 1); weave = fbm(256, 256, 3, 6, 191)
cloth = (.34 + .22 * fold ** 1.5 + .10 * weave) * (py_ < .60) + (.20 + .10 * fold) * ((py_ >= .60) & (py_ < np.vectorize(wave_)(px_) + .02)); pic = np.maximum(cloth, lace * .96)
row = np.zeros((48, 256)); g_ = np.mgrid[0:48, 0:64]; b_, a_ = (g_[0] - 23.5) / 22, (g_[1] - 31.5) / 22; rr_, an = np.hypot(a_, b_), np.arctan2(a_, -b_)
pet = np.abs(((an / tau * 5 + .5) % 1) - .5) * 2; edge = .60 + .40 * np.cos(pet * np.pi / 2) ** .6 - .10 * np.exp(-(pet / .16) ** 2)
row[:, 0:64] = np.clip((edge - rr_) * 9, 0, 1) * (.52 + .34 * np.clip(rr_ * 1.2, 0, 1) - .30 * np.exp(-((pet - 1) / .13) ** 2) * (rr_ > .16)) + .55 * np.exp(-(rr_ / .16) ** 2)
for i, (wd, lean_) in enumerate(((.62, .0), (.44, .28))):
    ax = a_ - lean_ * (1 - b_ * b_); wide = wd * np.sqrt(np.clip(1 - b_ * b_, 0, 1)) * (.72 - .34 * b_); notch = .22 * np.exp(-(ax / .16) ** 2); row[:, 64 + 64 * i:128 + 64 * i] = np.clip((1 - np.abs(ax) / (wide + 1e-3)) * 3.2, 0, 1) * np.clip((b_ + 1 - notch) * 9, 0, 1) * (.50 + .40 * np.clip(.5 - b_ * .5, 0, 1) - .10 * np.exp(-(ax / .07) ** 2))
row[:, 192:] = np.clip((.62 - rr_) * 9, 0, 1) * (.45 + .3 * np.clip(1 - np.hypot(a_ + .2, b_ + .22) / .5, 0, 1) + .25 * (rr_ > .52)); pic[208:] = row
save("silk", pic)
print("ok", sum(os.path.getsize(os.path.join(OUT, f)) for f in os.listdir(OUT) if f.startswith("magic_")))
# ice with a surface for the wolves and the fangs of White Hunt, in big pixels (4 x 4). Firm: the height is how light it is, and cracks and rims, the highest, light up first. Left: two strips for the tusks (root below); right: eight squares: snowy fur, facet, veined ice, head, leg (paw below), brush of the tail, white, rubble
def ice(seed=5):
    G = np.random.RandomState(seed); A = np.zeros((64, 64)); Y, X = np.mgrid[0:16, 0:16]
    def crack(a, x, y, dx, dy, n, k):
        for _ in range(n):
            if 0 <= int(y) < a.shape[0] and 0 <= int(x) < a.shape[1]: a[int(y), int(x)] = max(a[int(y), int(x)], k)
            x += dx + G.uniform(-.55, .55); y += dy + G.uniform(-.35, .35)
    def step(a, y, k, *turns):                                                 # a crack without gaps: across, then down
        x = 0
        for w, d in turns:
            for _ in range(w): a[min(15, y), min(15, x)] = k; x += 1
            for _ in range(d): a[min(15, y), min(15, x)] = k; y += 1
    def facet(lo, hi, cut): a = np.where(X + Y * .8 < cut, hi, lo) + G.choice((-.05, 0, .05), (16, 16)); return a
    def rim(a, k, l=.12): a[0], a[:, 0] = np.maximum(a[0], k), np.maximum(a[:, 0], k - .06); a[-1] -= l; a[:, -1] -= l * .6; return a
    def locks(a, n, lo, hi):                                                    # pointed locks of fur that run down the picture
        for i in range(n):
            x, y, l = G.randint(0, 16), G.randint(-4, 12), G.randint(4, 8)
            for j in range(l):
                if 0 <= y + j < 16: a[y + j, x % 16] = hi - (hi - lo) * j / l; a[y + j, (x + 1) % 16] = min(a[y + j, (x + 1) % 16], lo) if j > l // 2 else hi - .12
        return a
    fur = locks(np.full((16, 16), .95) + G.choice((-.03, 0, .03), (16, 16)), 17, .84, 1.)
    face = rim(facet(.62, .78, 13), .95); crack(face, 4, 15, .5, -1, 9, .9)
    vein = facet(.54, .66, 15); step(vein, 3, 1., (3, 1), (2, 3), (4, 2), (3, 1), (4, 0)); step(vein, 9, .92, (2, 2), (4, 1), (2, 3)); vein[2:7, 9] = .92; vein[1, 9:13] = .92; rim(vein, .74, .04)
    head = rim(facet(.86, .95, 12), 1., .1); leg = np.clip(.60 + .026 * Y, 0, .98) + G.choice((-.05, 0, .05), (16, 16)); leg[:, 0] = .92; leg[:, 15] -= .1; crack(leg, 8, 0, 0, 1, 9, .86)
    tail = locks(np.full((16, 16), .92) + G.choice((-.04, 0, .04), (16, 16)), 15, .76, 1.); gum = np.clip(.98 - .022 * Y, 0, 1) + G.choice((-.10, -.04, 0, .05), (16, 16))
    for i, a in enumerate((fur, face, vein, head, leg, tail, np.ones((16, 16)), gum)): A[i // 2 * 16:i // 2 * 16 + 16, 32 + i % 2 * 16:48 + i % 2 * 16] = a
    for s in range(2):                                                          # a tusk: two faces side by side, clear above, bubbles and cracks in the middle, rime climbing out of the root
        y, x = np.mgrid[0:64, 0:16]; h = 1 - y / 63; a = np.where((x % 8) + (y % 21) * .33 < 6, .74, .62) + .20 * h ** 2 + G.choice((-.04, 0, .04), (64, 16)); a[:, 0] = a[:, 8] = .96; a[:, 7] -= .10; a[:, 15] -= .10
        for i in range(5): crack(a, G.randint(1, 15), 60 - i * 11, G.uniform(-.25, .25), -1, 15, .95 - .03 * i)
        for x_ in range(16): k = 9 + G.randint(0, 9) + (4 if x_ % 8 in (0, 3) else 0); a[64 - k:, x_] = np.maximum(a[64 - k:, x_], .90 + G.choice((0, .06), k)); a[63 - k, x_] = .78
        A[:, s * 16:s * 16 + 16] = a
    return np.kron(np.clip(A, .14, 1), np.ones((4, 4)))
save("ice", ice())
# ---- a band of star runes for GlassDome (MagicMesh.STAR_RUNES): 512 x 64, repeats along u. Ten signs, each a small sky of its own: stars of two sizes, hairlines and bows between them; four-pointed stars part them. Own designs
def star_runes():
    k = 4; W, H = 512 * k, 64 * k; im = Image.new("L", (W, H)); d = ImageDraw.Draw(im); n = 10; bow = lambda x, y, m, a, b: [(x + m * np.cos(q), y + m * np.sin(q)) for q in np.linspace(a, b, 24)]
    P2 = np.pi; RUNES = [   # lines, big stars, small stars; x and y in -1..1, up = +
        ([[(-.6, -.8), (0, .8), (.6, -.8)], bow(0, -.75, .32, 0, P2)], [(0, .8)], [(-.6, -.8), (.6, -.8)]), ([bow(0, 0, .62, .6, 5.7), [(0, 0), (.62, 0)]], [(0, 0)], [(.52, .36), (.52, -.36)]),
        ([[(-.6, .7), (-.1, .1), (-.5, -.7)], [(-.1, .1), (.6, .1)]], [(.6, .1)], [(-.6, .7), (-.5, -.7)]), ([[(0, .9), (0, -.9)], bow(0, .1, .55, P2, 2 * P2)], [(0, .9)], [(-.55, .1), (.55, .1)]),
        ([[(-.6, .7), (.6, .3), (-.6, -.2), (.6, -.7)]], [(-.6, .7)], [(.6, .3), (-.6, -.2), (.6, -.7)]), ([bow(-.1, 0, .75, -1.9, 1.9), bow(-.45, 0, .7, -1.2, 1.2)], [(-.45, 0)], [(-.35, .7), (-.35, -.7)]),
        ([[(0, .85), (.6, 0), (0, -.85), (-.6, 0), (0, .85)]], [(0, 0)], [(0, .85), (0, -.85)]), ([[(-.6, -.3), (-.1, .2), (.1, -.8), (.6, .75)]], [(.6, .75)], [(-.6, -.3), (-.1, .2), (.1, -.8)]),
        ([[(-.55, .8), (.55, -.8)], [(.55, .8), (.1, .15)], [(-.55, -.8), (-.1, -.15)]], [(.55, .8)], [(-.55, .8), (-.55, -.8), (.55, -.8)]), ([bow(0, -.25, .5, 0, 2 * P2), [(0, .25), (0, .9)], [(-.35, .6), (.35, .6)]], [(0, -.25)], [(0, .9)])]
    def star(x, y, m): d.polygon([(x + np.cos(q * P2 / 4) * m * (1 if q % 2 == 0 else .22), y + np.sin(q * P2 / 4) * m * (1 if q % 2 == 0 else .22)) for q in range(8)], fill=255)
    for y0, w in ((5, 2.2), (59, 2.2), (9.5, .8), (54.5, .8)): d.rectangle([0, (y0 - w / 2) * k, W, (y0 + w / 2) * k], fill=255 if w > 1 else 150)
    for i, (lines, big, small) in enumerate(RUNES):
        cx = (i + .5) * W / n; at = lambda p: (cx + p[0] * 17 * k, H / 2 - p[1] * 17 * k)
        for l in lines: d.line([at(p) for p in l], fill=235, width=int(1.9 * k), joint="curve")
        for p in small: x, y = at(p); d.ellipse([x - 2.6 * k, y - 2.6 * k, x + 2.6 * k, y + 2.6 * k], fill=255)
        for p in big: star(*at(p), 7.5 * k)
        for e in (-W, 0, W): star((i * W / n) + e, H / 2, 6 * k)
    wide = np.tile(np.asarray(im, float), (1, 3)); f = lambda b: np.asarray(Image.fromarray(wide.astype(np.uint8)).filter(ImageFilter.GaussianBlur(b)).crop((W, 0, 2 * W, H)).resize((512, 64), Image.LANCZOS), float) / 255
    save("star_runes", np.clip(f(.1) + f(12) * .45, 0, 1))
star_runes()
# ---- the surfaces of the great props (number 42: swords of Sword Rain, columns of the Palace Garden, bookcases of the Pyre): one atlas of 256 x 256 pixels, each drawn as four so that it stays sharp from near; places are counted in 128ths. The only picture of the magic with colours.
# Rows that are used along their whole width repeat along u. docs/owner/art/follower_rework/v3/magic/models/props.py reads PROP_AT and PROP_BOOKS out of this file. The shader takes the colours only for firm bodies (follower_magic.fsh).
PROP_AT = {"flat": (0, 0, 128, 10), "bevel": (0, 10, 128, 4), "rune": (0, 14, 128, 7), "flute": (0, 21, 128, 10), "vein": (0, 31, 128, 7), "vine": (0, 38, 128, 10), "wood": (0, 48, 128, 12), "ember": (0, 60, 128, 8), "books": (0, 68, 128, 30),
           "leaf": (0, 98, 12, 16), "crest": (12, 98, 24, 16), "rose": (36, 98, 16, 16), "seal": (52, 98, 20, 16), "panel": (72, 98, 26, 16), "lily": (98, 98, 11, 16), "grip": (109, 98, 12, 16), "plain": (121, 98, 7, 16),
           "gold": (0, 114, 32, 10), "cornice": (32, 114, 32, 10), "egg": (64, 114, 24, 10), "marble": (88, 114, 20, 10), "gem": (108, 114, 10, 10), "paper": (118, 114, 10, 10), "wave": (0, 124, 128, 4)}
# four shelves of books, each 128 pixels wide and 30 high: volumes that belong together (how wide each is; how high; binding; gilding). No binding = a gap, gilding -1 = some books lying on each other
PROP_BOOKS = ((((10, 10, 10), 27, 0, 0), ((14,), 22, 4, 1), ((9, 11), 29, 2, 2), ((24,), 16, 3, -1), ((11, 11), 25, 1, 3), ((13,), 28, 5, 1), ((5,), 0, 0, 0)),
              (((12, 12), 24, 4, 3), ((8, 8, 8), 28, 3, 2), ((6,), 0, 0, 0), ((15,), 30, 0, 1), ((10, 10), 21, 6, 0), ((9, 9, 9), 26, 2, 3), ((12,), 29, 1, 2)),
              (((13,), 29, 5, 2), ((9, 9, 9), 23, 1, 0), ((12, 12), 28, 6, 1), ((22,), 13, 0, -1), ((10, 10), 26, 4, 2), ((14,), 30, 3, 3), ((8,), 21, 2, 1)),
              (((26,), 19, 5, -1), ((11, 11), 28, 0, 2), ((9, 9), 24, 6, 3), ((7,), 0, 0, 0), ((14,), 27, 2, 1), ((8, 8, 8), 30, 4, 0), ((9, 8), 22, 3, 2)))
def props():
    A = np.zeros((256, 256)); C = np.ones((256, 256, 3)); rs = np.random.RandomState(36); grain = lambda h, w, fy, fx, s: fbm(h, w, fy, fx, s, 3); hx = lambda c: np.array([c >> 16 & 255, c >> 8 & 255, c & 255]) / 255
    def put(n, a):                                                                   # a height only: the corner gives the colour
        x, y, w, h = PROP_AT[n]; k = 2 * h // a.shape[0]; A[2 * y:2 * y + 2 * h, 2 * x:2 * x + 2 * w] = np.clip(np.kron(a, np.ones((k, k))), 0, 1)
    def dye(n, f, mask=None):                                                       # a surface with its own colours, so that rgb * (.35 + .65 * height) gives them back
        x, y, w, h = PROP_AT[n]; f = np.clip(f, 0, 1); a = .5 + .5 * f.max(2); s = np.s_[2 * y:2 * y + 2 * h, 2 * x:2 * x + 2 * w]; f = np.clip(f / (.35 + .65 * a)[..., None], 0, 1)
        if mask is not None:                                                         # the colour goes on into the holes, or the edges would be white
            for _ in range(3):
                for d, ax in ((1, 0), (-1, 0), (1, 1), (-1, 1)): r, m = np.roll(f, d, ax), np.roll(known, d, ax) if _ else np.roll(mask, d, ax); known = known if _ or (d, ax) != (1, 0) else mask.copy(); g = m & ~known; f[g] = r[g]; known = known | g
            a = a * mask
        A[s] = a; C[s] = f
    def mask(rows, k=2): return np.kron(np.array([[c != "." for c in r] for r in rows]), np.ones((k, k))) > 0
    
    def cut_(m): p = np.pad(m.astype(float), 1); return np.clip(p[1:-1, 1:-1] * 2 - p[:-2, 1:-1] - p[1:-1, :-2], 0, 1), np.clip(p[1:-1, 1:-1] * 2 - p[2:, 1:-1] - p[1:-1, 2:], 0, 1)      # the edges that look to the light, and those that look away
    def carve(m, base, light, dark):                                                # a raised shape: lit from above on the left
        li, da = cut_(m); f = np.tile(hx(base), (*m.shape, 1)); f[da > 0] = hx(dark); f[li > 0] = hx(light); return f
    tone = lambda a, b, k: hx(a) + (hx(b) - hx(a)) * np.asarray(k)[..., None]
    # steel with a dark fuller, and his signs in it, each clear for itself
    prof = np.array([.70, .74, .82, 1.] + [0.] * 12 + [1., .84, .72, .66]); st = grain(20, 256, 4, 10, 361); f = tone(0x59606F, 0xE4EAF6, np.clip(prof[:, None] + .20 * (st - .5), 0, 1)); f[4:16] = tone(0x1E060C, 0x4A1019, np.array([0, .2, .5, .7, .8, .9, .9, .8, .7, .6, .8, 1.]))[:, None]; f[15] = hx(0x6A2630)
    ridge = tone(0x59606F, 0xE4EAF6, np.clip(np.array([.62, .64, .66, .7, .74, .78, .82, .88, .95, 1., .42, .46, .5, .54, .58, .6, .6, .58, .56, .54])[:, None] + .16 * (st - .5), 0, 1)); f[:, 206:] = ridge[:, 206:]
    for i in range(206, 216): d = i - 206; f[4 + d // 2 + 1:16 - d // 2 - 1, i] = f[4 + d // 2 + 1:16 - d // 2 - 1, 200]
    SIGNS = (("..#...", "#####.", "..#..#", "..#..#", "..####"), ("#....#", ".#..#.", "..##..", "..##..", "######"), ("######", "#.....", "#.##..", "#..#..", "####.."), (".####.", "#....#", "..##..", "#....#", ".####."), ("##....", ".##..#", "..####", ".##..#", "##...."), ("#.#.#.", "#.#.#.", "######", "..#...", "..#..."), ("...###", "...#..", "######", "#..#..", "#..###"), ("#....#", "##..##", "#.##.#", "#....#", "#....#"))
    glow = np.zeros((14, 256))
    for k, s in enumerate(SIGNS):
        x0 = 16 + 23 * k; m = mask(s); f[5:15, x0:x0 + 12][m] = hx(0xF01424); f[5:15, x0:x0 + 12][cut_(m)[0] > 0] = hx(0xFF5A46); glow[2:12, x0:x0 + 12][m] = 1; q = x0 + 16; f[9:11, q:q + 3] = hx(0xB01020); glow[6:8, q:q + 3] = .7
    dye("flat", f); soft = np.asarray(Image.fromarray(np.uint8(255 * glow)).filter(ImageFilter.GaussianBlur(2)), float) / 255; put("rune", np.clip(.40 * soft + .16 * glow, 0, .5))
    b = np.array([.34, .40, .47, .54, .60, .70, .96, 1.])[:, None] + .16 * (grain(8, 256, 2, 30, 362) - .5); nick = rs.rand(256); b[7, nick > .95] = .55; b[6, nick > .98] = .55; put("bevel", b)
    # marble: two round flutes on every side, a lit edge between them; thin pale veins in the stone
    g = np.array([1., 1., .74, .50, .36, .34, .46, .64, .86, 1.]); f = tone(0xA98C94, 0xFFFBF7, np.tile(np.r_[g, g][:, None], (1, 256))); s = grain(20, 256, 2, 7, 363); f *= (1 - .10 * np.clip(1 - np.abs(s - .5) * 22, 0, 1) - .05 * s)[..., None]; dye("flute", f)
    v = np.zeros((14, 256)); q = np.random.RandomState(8); ys = q.uniform(2, 11, 16); ys = np.interp(np.arange(257) * 16 / 256, np.arange(17), np.r_[ys, ys[0]]).astype(int)          # rose light in a crack of the marble, with small side cracks
    for i in range(256):
        lo, hi = sorted((ys[i], ys[(i + 1) % 256])); v[lo:hi + 1, i] = .56
        if i % 43 == 7:
            for k in range(q.randint(5, 14)): yy = ys[i] + (1 if i % 2 else -1) * (k * 2 // 3 + 1); 0 <= yy < 14 and v.__setitem__((yy, (i + k) % 256), max(v[yy, (i + k) % 256], .50 - .02 * k))
    side = (v > 0) & (v < .55); core = v > .55; f = np.tile(hx(0xF07FA4), (14, 256, 1)); f[side] = hx(0xE0A0B0); dye("vein", f, v > 0)
    # a rose vine: a stem with thorns, on both sides leaves with a light rib
    f = np.zeros((20, 256, 3)); m = np.zeros((20, 256), bool); stem = np.round(9 + 2.2 * np.sin(np.arange(256) * tau / 64)).astype(int); L = (".....##..", "...####..", "..######.", ".######o.", ".####oo#.", "####o###.", "##oo####.", "#o#####..", "o####....")
    LK = {"#": 0x4E8A46, "o": 0xA8D48A}
    for k in range(16):
        i = 16 * k + 3; up = k % 2 == 0; y = stem[(i) % 256] - 9 if up else stem[i % 256] + 2; l = L if up else L[::-1]
        for yy, r in enumerate(l):
            for xx, c in enumerate(r):
                if c != "." and 0 <= y + yy < 20: p = (y + yy, (i + xx) % 256); m[p] = True; f[p] = hx(LK[c]) * (1.12 if up == (yy < 4) else .86)
    for i in range(256):
        y = stem[i]; m[y:y + 2, i] = True; f[y, i] = hx(0x7E9A4C); f[y + 1, i] = hx(0x3C5A2E)
        if i % 16 == 14: s = -1 if i % 32 == 14 else 2; m[y + s, i] = True; f[y + s, i] = hx(0xC07A5A)
    dye("vine", f, m)
    # old oak: long grain in boards of six pixels, knots, a groove between the boards
    a = .62 + .34 * grain(12, 128, 6, 4, 364) + .10 * (np.sin(np.arange(128) * .22 + 6 * grain(12, 128, 3, 2, 365)) > .8); a[5] -= .34; a[11] -= .34; a[0] += .12; a[6] += .12
    for i, y in ((20, 3), (77, 8), (110, 2)): a[y - 1:y + 2, i:i + 4] -= .16; a[y, i + 1:i + 3] = .28
    put("wood", np.clip(a, .16, 1))
    # the glowing net of cracks in burning wood: thin lines first, wider as the corner's alpha rises
    q = np.random.RandomState(12); P = np.stack([q.uniform(0, 16, 60), q.uniform(0, 256, 60)], 1); P = np.concatenate([P + (i * 16, j * 256) for i in (-1, 0, 1) for j in (-1, 0, 1)]); yy, xx = np.mgrid[0:16, 0:256] + .5; d = np.sort(np.hypot((yy[..., None] - P[:, 0]) * 1.25, xx[..., None] - P[:, 1]), 2); d = d[..., 1] - d[..., 0]; put("ember", np.clip(1 - d / 4.4, 0, 1) * (.62 + .38 * fbm(16, 256, 2, 14, 369)))
    # the books. Backs rounded by light and shade, raised bands, worn gold
    BIND = (0x9E2A34, 0x5C3C74, 0x2F6654, 0xA87434, 0x33508A, 0x7C3626, 0x56663A); GILT, OLD_ = hx(0xF2C35A), hx(0xA9742C); f = np.zeros((60, 256, 3)); m = np.zeros((60, 256), bool)
    for r, row in enumerate(PROP_BOOKS):
        x = 128 * (r % 2); bottom = 30 * (r // 2) + 30; assert sum(sum(w) for w, *_ in row) == 128
        for (ws, h, c, how) in row:
            for n, w in enumerate(ws):
                s = np.s_[bottom - h:bottom, x:x + w]
                if h and how < 0:                                                    # lying: from the lowest to the highest, a little shorter each
                    k = max(2, round(h / 5.5)); e = np.linspace(0, h, k + 1).astype(int)
                    for j in range(k):
                        y1, y0 = bottom - e[j], bottom - e[j + 1]; a0, a1 = x + (0, 1, 3)[j % 3], x + w - (0, 2, 1)[j % 3]; t = np.linspace(1.05, .55, y1 - y0)[:, None, None]; f[y0:y1, a0:a1] = hx(BIND[(c + 2 * j) % 7]) * t; m[y0:y1, a0:a1] = True
                        for g in (a0 + 3, a1 - 5): f[y0:y1, g:g + 2] = GILT * np.clip(t[:, :, 0:1], .6, 1)
                        f[(y0 + y1) // 2, a0 + 8:a1 - 8] = OLD_
                elif h:
                    sh = np.interp(np.arange(w), (0, 1, 3, w * .55, w - 2, w - 1), (.45, .78, 1.08, 1., .66, .36)); t = np.tile(hx(BIND[c]), (h, w, 1)) * (1 + .10 * (rs.rand(h, w, 1) - .5)); gold = np.zeros((h, w), bool); u = w - 1
                    for y in ((2, 4, h - 4), (3, h - 7, h - 3), (2, 8, h - 9, h - 3), (4, h - 5))[how]: gold[y, 1:u] = True; t[min(h - 1, y + 1), 1:u] *= .6
                    y = h // 2 - 1; mid = w // 2
                    if how == 0: t[7:12, 1:u] = hx(BIND[(c + 3) % 7]) * .8; gold[8, 3:u - 2] = gold[10, 4:u - 3] = True; gold[h - 8 - n % 2, mid - 1:mid + 1] = True
                    elif how == 1: gold[y - 3:y + 4, mid] = gold[y - 2:y + 3, mid - 1] = True; gold[y, mid - 3:mid + 3] = True; gold[y, mid - 1:mid + 1] = False
                    elif how == 2: t[4:8, 1:u] = hx(0x2A1A1C); gold[5, 3:u - 2] = True; gold[y, mid - 2:mid + 2] = gold[y + 2, mid - 1:mid + 1] = True
                    else: gold[y - 2:y + 3, mid - 2] = gold[y - 2:y + 3, mid + 1] = gold[y - 2, mid - 2:mid + 2] = gold[y + 2, mid - 2:mid + 2] = True
                    t[gold] = (GILT * np.where(rs.rand(h, w) < .16, .62, 1.)[..., None])[gold]; t[0] *= .8; t[-1] *= .6; f[s] = t * sh[None, :, None]; m[s] = True
                x += w
    dye("books", f, m)
    # one leaf of acanthus: lobes that reach up on both sides of a light rib
    A_ = (".......ooooo", ".....oo####r", "....o######r", "....####d##r", ".....dd#d##r", "..oo...dd##r", ".o###o..d##r", "o######o.##r", "####d###o##r", ".dd##dd####r", "....d##dd##r", ".oo...d#d##r", "o###oo.dd##r", "######o.d##r", "####d##o.##r", ".dd##d##o##r", "...dd#dd###r", ".oo..ddd###r", "o###oo..d##r", "######oo.##r", "###d####o##r", ".dd##dd####r", "...dd##dd##r", "..oo..dddd#r", ".o##oo..d##r", ".#####oo.##r", ".####d##o##r", "..dd##dd###r", "....dd#dd##r", "......dd###r", ".......####r", ".......####r")
    LK = {"o": 0xFFFFFF, "#": 0xEADAD4, "d": 0xA98A8C, "r": 0xFFF8F0, ".": 0}; g = [r + r[::-1] for r in A_]; m = np.array([[c != "." for c in r] for r in g]); f = np.array([[hx(LK[c]) for c in r] for r in g]); dye("leaf", f, m)
    # three lilies on a beaded band, for his guard; one lily for her crown
    LILY = (".......#", "......##", "......##", ".....###", ".....###", ".....###", ".###..##", "#####.##", "##.##.##", "#..###.#", "....##.#", "....####", "...#####", "....####", ".......#", "......##", ".....###", "....####")
    fl = np.array([[c != "." for c in r + r[::-1]] for r in LILY]); m = np.zeros((32, 48), bool); m[4:22, :16] = m[4:22, 32:] = fl; m[0:22, 16:32] = fl[[0, 1, 2, 2, 3, 4, *range(5, 18), 17, 17, 17]]; m[22:] = True; f = carve(m, 0xF0B440, 0xFFF0A8, 0xA8661E); f[22:] = hx(0xD9982E); f[22:24] = hx(0xFFE896); f[24] = hx(0x7E4A18); f[30:] = hx(0x8E561C); f[29] = hx(0xFFE08A)
    for i in range(0, 48, 8): f[25:29, i + 2:i + 6] = hx(0xB01828); f[25:27, i + 2:i + 4] = hx(0xFF6A5A)
    dye("crest", f, m)
    m = mask(tuple(r + r[::-1] for r in ("..........#", ".........##", ".........##", "........###", "........###", ".......####", ".......####", ".......####", ".......####", "........###", "..###...###", ".#####..###", "######..###", "##..###..##", "#....##..##", "#....###.##", ".....###.##", "......##.##", "....#######", "....#######", "......#####", ".....###.##", "....###..##", "....##..###", ".......####", "......#####", "....#######", "...########", "...########", "...########", "..#########", "..#########")), 1); f = carve(m, 0xF0B440, 0xFFF0A8, 0xA8661E); f[18][m[18]] = hx(0xFFE896); f[19][m[19]] = hx(0xC07A24); f[4:16, 10:12] = hx(0xFFDC7C); dye("lily", f, m)
    q = np.mgrid[0:16, 0:16] - 7.5; rr = np.hypot(*q); an = np.arctan2(q[0], q[1]); edge = 7.7 - 1.1 * (np.cos(an * 5) < -.35); sp = .5 + .5 * np.cos(an * 2.5 + rr * 1.75); a = np.where(rr < edge, .50 + .46 * sp + .06 * (rr / 7), 0); a = np.where(rr < 1.4, .42, a); a = np.where((rr > edge - 1.1) & (rr < edge), .98, a); put("rose", a)
    # the library's seal: a burning book, carved and gilded, on a sunk oval field
    oak, oakl, oakd = 0x8A5830, 0xC08850, 0x4A2C18; yy, xx = np.mgrid[0:32, 0:40]; o = np.hypot((xx - 19.5) / 18.5, (yy - 15.5) / 14.5); f = tone(oak, oakd, .30 * grain(32, 40, 8, 3, 375)); f[o < 1] = hx(oakl); f[(o < 1) & ((xx - 19.5) + (yy - 15.5) < 0) & (o > .93)] = hx(0xE0AC6A); f[o < .88] = hx(oakd); f[o < .82] = hx(0x5E3820)
    m = mask((".........#..........", ".........##.........", "........###.........", "......#.####........", "......######.#......", "......#######.......", ".......#####........", "........###.........", "...#####....#####...", "..#######..#######..", "..#######..#######..", "..#######..#######..", "..#######..#######..", "...######..######...", "........####........", "....................")[:16]); g = carve(m, 0xE0A040, 0xFFE9A0, 0x8A5018); g[:14] = np.where((g[:14] == hx(0xE0A040)).all(-1)[..., None], hx(0xF07A2C), g[:14]); f[m] = g[m]
    for y in (20, 23): f[y, 7:16] = f[y, 24:33] = hx(0x9A6424)
    f[0] = hx(oakl); f[-1] = hx(oakd); dye("seal", f)
    # a carved door that stands: frame, sunk field, a tall flame in an arch
    a = np.full((52, 32), .74) + .20 * (grain(52, 32, 3, 9, 371) - .5); a[:2] = 1; a[:, :2] = .95; a[-2:] = .40; a[:, -2:] = .42; a[6:46, 5:27] = .50 + .10 * grain(40, 22, 3, 6, 374); a[6, 5:27] = a[6:46, 5] = a[7, 5:27] = .26; a[45, 5:27] = a[6:46, 26] = .98
    m = mask(("......#......", "......##.....", ".....###.....", ".....####....", "..#..####....", "..##.#####...", "..########.#.", ".#########.##", ".############", "#############", "#############", ".###########.", "..#########..")); m = np.pad(m, ((13, 13), (3, 3))); li, da = cut_(m); a[m] = .82; a[da > 0] = .36; a[li > 0] = 1; h = np.zeros_like(m); h[29:37, 13:18] = h[31:37, 11:20] = h[25:29, 14:17] = h[22:25, 15:16] = True; a[h] = .46
    for cy, cx in ((9, 8), (9, 21), (41, 8), (41, 21)): a[cy:cy + 3, cx:cx + 3] = .92; a[cy + 2, cx:cx + 3] = .34
    put("panel", a[::-1].T)                                                          # it lies in the picture: its length runs along u, from the foot
    yy, xx = np.mgrid[0:20, 0:64]; a = np.interp(yy, (0, 1, 2, 3, 4, 14, 15, 16, 18, 19), (1, .98, .84, .44, .86, .62, .36, .95, .74, .42)); d = np.maximum(np.abs(xx % 16 - 7.5), np.abs(yy - 9.5)); a[d < 2] = .98; a[(d < 2) & (yy > 9)] = .74; a[(yy == 12) & (d < 3)] = .44; put("gold", a)      # rims, a sunk field, studs
    a = np.full((10, 32), .70) + .12 * (rs.rand(10, 32) - .5); a[0] = 1; a[1] = .84; a[2] = .36
    for i in range(32): a[3:7, i] = (.92, .92, .92, .62, .24, .24, .24, .5)[i % 8]; a[7, i] = .34; a[8, i] = (.95, .8, .5, .8)[i % 4]
    a[9] = .5; put("cornice", a)
    st = fbm(10, 20, 2, 3, 372); put("marble", .92 + .10 * (st - .5) - .08 * np.clip(1 - np.abs(st - .5) * 14, 0, 1))
    yy, xx = np.mgrid[0:20, 0:48]; X = xx % 16; a = np.full((20, 48), .80); d = np.hypot((X - 7.5) / 5.2, (yy - 9) / 6.2); a[d < 1.28] = .50; a[d < 1.02] = .90; a[(d < 1.02) & (d > .74) & (X - 7.5 + yy - 9 < 0)] = 1; a[(d < 1.02) & (d > .70) & (X - 7.5 + yy - 9 > 2)] = .70; a[(np.minimum(X, 15 - X) < 1) & (yy > 5) & (yy < 14)] = .98; a[:2] = 1; a[2] = .94; a[3] = .52; a[16] = .54; a[17:] = .97; a[19] = .70; put("egg", a)
    put("grip", np.array([[(.98, .82, .60, .36, .22)[(i + 2 * j) % 5] if (i + 2 * j) // 5 % 4 else (1., .95, .7, .5, .3)[(i + 2 * j) % 5] for i in range(12)] for j in range(16)]))
    a = np.tile(np.linspace(.96, .66, 10)[:, None], (1, 10)); a[:, 0] = a[:, -1] = 1; a[2:6, 2:4] = 1; a[6, 2] = 1; a[7:, 6:9] -= .12; put("gem", a)
    a = np.tile((.95, .74, .88, .66, .92, .78, .60, .90, .72, .94), (10, 1)).T + .05 * (rs.rand(10, 10) - .5); a[:, 0] = a[:, -1] = .3; put("paper", a)
    put("plain", .80 + .18 * (fbm(16, 7, 3, 2, 373) - .5))
    w = ("################", "................", "....######......", "..##......##....", ".#...####...#...", "#...#...#....#..", "#...##.......###", "################"); put("wave", np.array([[1. if c == "#" else .55 for c in r] * 16 for r in w]))      # a running wave
    o = np.dstack([np.round(C * 63) * 255 / 63, np.round(A * 63) * 255 / 63]); Image.fromarray(np.kron(np.uint8(np.round(o)), np.ones((2, 2, 1), np.uint8))).save(os.path.join(OUT, "magic_props.png"), optimize=True)
props()
