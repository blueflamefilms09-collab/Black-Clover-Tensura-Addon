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
print("ok", sum(os.path.getsize(os.path.join(OUT, f)) for f in os.listdir(OUT) if f.startswith("magic_")))
