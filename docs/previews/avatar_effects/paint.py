"""The avatar skill's own pictures (height maps, as MagicMesh reads them): three sigils and a woven cloth. python3 -B paint.py <out dir>. Own designs, drawn with PIL."""
import os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
OUT = sys.argv[1]; S = 1024; C = S / 2; T = 2 * np.pi
class Sigil:                                              # nothing may cross .60 and .80: the three rings turn apart
    def __init__(s): s.im = Image.new("L", (S, S)); s.d = ImageDraw.Draw(s.im)
    def p(s, a, k): return C + np.sin(a) * k * C, C - np.cos(a) * k * C
    def line(s, q, w=6): s.d.line(q, fill=255, width=w, joint="curve")
    def ring(s, k, w=6): s.d.ellipse([C - k * C, C - k * C, C + k * C, C + k * C], outline=255, width=w)
    def curve(s, f, n=80, w=6): s.line([s.p(*f(q)) for q in np.linspace(0, 1, n)], w)
    def dot(s, x, y, m, w=5, fill=None): s.d.ellipse([x - m, y - m, x + m, y + m], outline=255, width=w, fill=fill)
    def man(s, x, y, h, turn=0., w=6, fill=0):            # a small person: head, and one stroke for shoulders and robe
        c, n = np.cos(turn), np.sin(turn); P = lambda u, v: (x + (u * c - v * n) * h, y + (u * n + v * c) * h)
        s.d.polygon([P(0, -.18), P(.24, -.08), P(.30, .5), P(-.30, .5), P(-.24, -.08)], outline=255, fill=fill, width=w); a = P(0, -.34); s.dot(*a, .15 * h, w, fill)
    def script(s, n, seed):                               # knots: loops and strokes of one thread, never twice the same
        R = np.random.RandomState(seed)
        for i in range(n):
            a = T * i / n; k = R.randint(4); g = lambda u, v: (a + u * T / n * .34, .70 + v * .062); L = lambda f, m=24: s.line([s.p(*g(*f(q))) for q in np.linspace(0, 1, m)], 5)
            if k == 0: L(lambda q: (np.sin(q * T), np.sin(q * T * 2) * .8))
            elif k == 1: L(lambda q: (q * 2 - 1, np.cos(q * T * 1.5) * .8)); s.dot(*s.p(*g(0, 1.05)), 5, 5, 255)
            elif k == 2: L(lambda q: (np.cos(q * T) * .5, .35 + np.sin(q * T) * .5)); L(lambda q: (0, -.15 - q * .85), 2); L(lambda q: ((q - .5) * .5, -.95 + abs(q - .5)), 9)
            else: L(lambda q: (np.cos(q * 5) * (1 - q * .7), np.sin(q * 5) * (1 - q * .7)))
    def save(s, name):
        f = lambda i: np.asarray(i.resize((256, 256), Image.LANCZOS), float) / 255
        put(name, np.clip(f(s.im) * .98 + f(s.im.filter(ImageFilter.GaussianBlur(11))) * .42, 0, 1) * (np.hypot(*(np.mgrid[0:256, 0:256] - 127.5)) < 127))
def put(name, a): o = np.full((*a.shape, 4), 255, np.uint8); o[..., 3] = np.round(np.clip(a, 0, 1) * 63) * 4; Image.fromarray(o).save(os.path.join(OUT, name + ".png"), optimize=True)
os.makedirs(OUT, exist_ok=True)
# the loom: three threads plaited into the ring, eight spindles on it; a person in an almond of light, threads run to the heart
s = Sigil(); [s.curve(lambda q: (q * T, .895 + .055 * np.sin(q * T * 12 + p * T / 3)), 500, 6) for p in range(3)]; s.ring(.825, 4); s.ring(.975, 4)
for i in range(8): a = T * i / 8; x, y = s.p(a, .895); s.d.polygon([s.p(a, .985), s.p(a + .06, .895), s.p(a, .812), s.p(a - .06, .895)], outline=255, fill=0, width=6); s.dot(x, y, 9, 4, 255)
s.script(16, 3); s.ring(.58, 6)
for i in range(24): a = T * (i + .5) / 24; s.line([s.p(a, .56), s.p(a, .40 if i % 2 else .46)], 4)
[s.line([(C + b * np.sin(q * np.pi) * 150, C - 270 + 540 * q) for q in np.linspace(0, 1, 40)], 7) for b in (-1, 1)]; s.man(C, C + 22, 300, 0, 8); s.dot(C, C + 45, 16, 5, 255); [s.line([(C + 20 * np.sin(a), C + 45 - 20 * np.cos(a)), (C + 46 * np.sin(a), C + 45 - 46 * np.cos(a))], 4) for a in T * np.arange(8) / 8]; s.save("magic_sigil_loom")
# the twins: two arcs chase each other round, two souls lie head to tail in the middle, each with the other's heart
s = Sigil()
for i in range(2):
    a = T * i / 2; s.curve(lambda q: (a + .16 + q * 2.7, .955 - .10 * q), 90, 12); s.curve(lambda q: (a + .16 + q * 2.7, .855 + .10 * q), 90, 4); s.d.polygon([s.p(a + 3.05, .855), s.p(a + 2.80, .925), s.p(a + 2.86, .82)], fill=255); x, y = s.p(a, .90); s.dot(x, y, 46, 6, 0); s.man(x, y + 2, 62, a, 4)
s.script(14, 8); s.ring(.58, 7); s.ring(.545, 3)
for i in range(2):
    a = np.pi * i; g = lambda x, y: (C + (x * np.cos(a) - y * np.sin(a)) * C, C + (x * np.sin(a) + y * np.cos(a)) * C); s.line([g(-.26 * np.sin(q * np.pi), -.52 + .52 * q) for q in np.linspace(0, 1, 40)], 9); s.line([g(-.12 * np.sin(q * np.pi), -.44 + .40 * q) for q in np.linspace(0, 1, 40)], 4); s.dot(*g(.13, -.26), 52, 6); s.dot(*g(.13, -.26), 18, 5, 255 if i else 0); [s.line([g(-.30 - .05 * k, -.10 + .02 * k), g(-.40 - .02 * k, .16 + .03 * k)], 5) for k in range(3)]
s.save("magic_sigil_twins")
# the web of selves: twelve people stand on the ring, a web hangs between them, a crown of threads in its heart
s = Sigil(); s.ring(.985, 4); s.ring(.825, 7)
for i in range(12): a = T * i / 12; x, y = s.p(a, .905); s.man(x, y, 74, a, 5); s.curve(lambda q: (a + .10 + q * (T / 12 - .20), .925 - .05 * np.sin(q * np.pi)), 14, 4)
s.script(20, 21); s.ring(.58, 6); web = [.55, .43, .33, .24]
for i in range(12): a = T * i / 12; s.line([s.p(a, .16), s.p(a, .57)], 4)
for k in web: [s.curve(lambda q: (T * (i + q) / 12, k * (1 - .10 * np.sin(q * np.pi))), 10, 6 if k == .55 else 4) for i in range(12)]
[s.dot(*s.p(T * (i * 2 + j % 2) / 12, web[j]), 9 + 2 * j, 4, 255) for i in range(6) for j in range(4)]; s.d.ellipse([C - 100, C - 100, C + 100, C + 100], fill=0); s.ring(.195, 6)
s.line([(C - 62, C + 44), (C - 74, C - 36), (C - 34, C + 4), (C, C - 62), (C + 34, C + 4), (C + 74, C - 36), (C + 62, C + 44), (C - 62, C + 44)], 8); [s.dot(x, y, 9, 4, 255) for x, y in ((C - 74, C - 44), (C, C - 70), (C + 74, C - 44))]; s.save("magic_sigil_selves")
# cloth of light: fine slanting threads that cross, each with its own strength; repeats at every edge
N = 256; y, x = np.mgrid[0:N, 0:N] / N; R = np.random.RandomState(4); a = np.zeros((N, N)); n = 9
for s_ in (1, -1):
    u = (x + s_ * y + .012 * np.sin(T * (2 * x - s_ * y))) * n; k = np.floor(u).astype(int) % n; w = .35 + .65 * R.rand(n); d = np.abs(u % 1 - .5) * 2; run = .55 + .45 * np.sin(T * (y * 2 + R.rand(n)[k])); a = np.maximum(a, w[k] * run * (np.exp(-(d / .16) ** 2) * .85 + np.exp(-(d / .5) ** 2) * .22))
put("magic_weave", a)
