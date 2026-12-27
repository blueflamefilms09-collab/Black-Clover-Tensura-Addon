"""Paints the two pictures of the Sparkwright's attacks: the sheet of the solid things (128 big pixels, saved twice as large) and their casting sigil (white, the height is the alpha).
  python3 -B paint.py <out folder>      the drawing tools of the sigil are those of tools/followers/magic_textures.py"""
import os, sys, tempfile
import numpy as np
from PIL import Image
sys.dont_write_bytecode = True
OUT = sys.argv[1]; HERE = os.path.dirname(os.path.abspath(__file__)); R = np.random.RandomState(12)
hexc = lambda h: np.array([h >> 16 & 255, h >> 8 & 255, h & 255], float)
ramp = lambda s: [hexc(int(x, 16)) for x in s.split()]
RED, STEEL, BRASS, IRON, COPPER, CREAM, GLASS = map(ramp, ("5a0f1c 8c1824 c02a2e e0483c ff8a68", "4c5468 747e92 a2acbc ccd4de f4f8fc", "5e3a18 966024 cc9238 f0c05c fff0b4", "1e1a24 332d38 4e4852 706a74 98929a", "5a2616 8e4422 c66a34 ee9a58 ffd8a0", "8e8478 bcb09c e0d6be f4ecd8 ffffff", "2c4a8c 4c7ec8 86bcf0 c0e6ff ffffff"))
A = np.zeros((128, 128, 3))
def tile(x, y, w, h, c, edge=True, along=0, wear=6):
    """a worked plate: lit along its upper edge, dark along the lower one, calm in between, a few scratches (not the brass: polished, one soft shine, or it looks like wood)"""
    B = np.empty((h, w, 3)); B[:] = c[2]
    B[R.rand(h, w) < .10] = c[2] * .9 + c[1] * .1
    if edge: B[: max(1, h // 8)] = c[3]; B[-max(1, h // 8):] = c[1]; B[h // 4: h // 4 + max(1, h // 8)] = c[3] * .6 + c[2] * .4
    for _ in range(wear): i, j, n = R.randint(2, h - 1), R.randint(0, max(1, w - 4)), R.randint(2, 5); B[i, j:j + n] = c[3] if R.rand() < .6 else c[1]
    A[y:y + h, x:x + w] = B
tile(0, 0, 64, 16, RED, wear=9); tile(64, 0, 32, 16, STEEL); tile(96, 0, 32, 16, BRASS); A[0:16, 96:128] = np.array([BRASS[i] for i in (3, 4, 3, 3, 3, 3, 2, 2, 3, 3, 2, 2, 2, 2, 1, 1)])[:, None]; tile(0, 16, 32, 16, IRON); tile(32, 16, 32, 16, COPPER)
for i in range(16): A[16 + i, 64:96] = COPPER[(3, 2, 1, 0)[i % 4]]                                        # windings, one after the other
for i in range(16): A[16 + i, 96:112] = CREAM[(4, 3, 3, 2, 2, 1, 2, 3, 4, 3, 3, 2, 2, 1, 1, 0)[i]]            # porcelain with a groove
for j in range(16): A[16:32, 112 + j] = GLASS[(1, 2, 4, 4, 3, 2, 2, 1, 1, 2, 3, 2, 2, 1, 1, 0)[j]]
for i in range(16): A[16 + i, 119 + int(round(np.sin(i * 1.1) * 1.2))] = hexc(0xFFB040)                         # the wire in it
y, x = np.mgrid[0:32, 0:32] + .5; d, a = np.hypot(x - 16, y - 16), np.degrees(np.arctan2(x - 16, 16 - y))       # the dial: 0 = up, clockwise
D = np.empty((32, 32, 3)); D[:] = CREAM[3]; D[(d > 9) & (d < 12.5) & (a > 45) & (a < 130)] = RED[3]; D[(d > 9) & (d < 12.5) & (a > -5) & (a < 45)] = BRASS[3]
for k in range(-120, 121, 30): q = np.radians(k); D[(np.abs((x - 16) * np.cos(q) + (y - 16) * np.sin(q)) < .75) & (d > 8.5) & (d < 13) & ((x - 16) * np.sin(q) - (y - 16) * np.cos(q) > 0)] = IRON[0]
D[(d > 13)] = BRASS[1]; D[d > 14.4] = BRASS[3]; D[(d < 3)] = IRON[1]; A[32:64, 0:32] = D
for n, (x0, rows) in enumerate(((32, ("#...#", "##..#", "#.#.#", "#..##", "#...#")), (48, (".####", "#....", ".###.", "....#", "####.")))):
    A[32:48, x0:x0 + 16] = STEEL[3]; A[32:34, x0:x0 + 16] = STEEL[4]; A[46:48, x0:x0 + 16] = STEEL[1]
    for i, r in enumerate(rows):
        for j, c in enumerate(r):
            if c == "#": A[35 + 2 * i:37 + 2 * i, x0 + 3 + 2 * j:x0 + 5 + 2 * j] = RED[1] if n == 0 else GLASS[0]
H = np.empty((32, 32, 3)); H[:] = BRASS[2]; H[d < 13] = BRASS[3]; H[(d < 13) & (x + y < 26)] = BRASS[4]; H[(np.abs(x - 16) < 2.6) | (np.abs(y - 16) < 2.6)] = BRASS[0]; H[d > 13] = BRASS[1]; A[32:64, 64:96] = H     # a screw's head with a cross in it
A[32:40, 96:104] = RED[3]; A[32:34, 96:104] = RED[4]; A[33:35, 98:100] = 255; A[32:40, 104:112] = 255; A[32:48, 112:120] = RED[2]; A[32:48, 112:114] = RED[4]
im = np.dstack([A, np.full((128, 128), 255.)]).clip(0, 255).astype(np.uint8); Image.fromarray(np.kron(im, np.ones((2, 2, 1), np.uint8))).quantize(64, dither=0).convert("RGBA").save(os.path.join(OUT, "magic_kit_sparkwright.png"), optimize=True)

# ------------------------------------------------------------------ the sigil: a cog for a ring, the signs of a wiring plan for a script, three wound coils and a spark between them
src = open(os.path.join(HERE, *"../../../../../../tools/followers/magic_textures.py".split("/")), encoding="utf8").read(); src = src[src.index("# ---- the signs"):src.index("# heaven:")]; src = src.replace('s.save("', 'None and s.save("')
tau = 2 * np.pi; from PIL import ImageDraw, ImageFilter
def save(name, a, size=None):
    a = np.round(np.clip(a, 0, 1) * 255 / 4) * 4; o = np.full((*a.shape, 4), 255, np.uint8); o[..., 3] = np.clip(a, 0, 255); Image.fromarray(o).save(os.path.join(OUT, "magic_sign_sparkwright.png"), optimize=True)
exec(src)
PLAN = [[[(0, -1), (0, -.25)], [(-.75, -.25), (.75, -.25)], [(-.75, .25), (.75, .25)], [(0, .25), (0, 1)]],                                          # condenser
        [[(-1, 0), (-.5, 0)]] + [arc(-.25 + .5 * i, 0, .26, -1.57, 1.57) for i in range(2)] + [[(.5, 0), (1, 0)]],                               # coil
        [[(0, 1), (0, .1)], [(-.8, .1), (.8, .1)], [(-.5, -.35), (.5, -.35)], [(-.2, -.8), (.2, -.8)]],                                            # earth
        [[(0, -1), (0, 1)], [(-.65, -.5), (.65, -.5), (0, .45), (-.65, -.5)], [(-.65, .5), (.65, .5)]],                                          # diode
        [arc(0, 0, .7, 0, tau, 15), [(-.5, -.5), (.5, .5)], [(-.5, .5), (.5, -.5)]],                                                               # lamp
        [[(0, -1), (0, -.45)], [(0, -.45), (.7, .5)], [(0, .55), (0, 1)]]]                                                                         # open switch
s = Sigil(); n = 24
for i in range(n):                                                                     # the cog
    a, w = tau * i / n, tau / n; s.line([s.p(a - w * .50, .90), s.p(a - w * .27, .90), s.p(a - w * .20, .975), s.p(a + w * .20, .975), s.p(a + w * .27, .90), s.p(a + w * .50, .90)], 8)
s.circle(.855, 4); s.circle(.825, 6); [s.dot(tau * (i + .5) / 12, .88, 7) for i in range(12)]; s.glyphs(12, .705, 46, PLAN); [s.dot(tau * (i + .5) / 12, .705, 8) for i in range(12)]
s.circle(.585, 7); s.circle(.55, 3)
for i in range(3):                                                                    # three coils stand round the middle, their wire wound seven times, a ball on each
    a = tau * i / 3; o = lambda k, side: tuple(np.array((C, C)) + np.array((np.sin(a), -np.cos(a))) * k * C + np.array((np.cos(a), np.sin(a))) * side * C)
    s.line([o(.53 - .012 * q - .10 * 0, .085 * np.sin(q * tau / 3.2)) for q in np.linspace(0, 19, 110)], 6); s.oval(*o(.235, 0), 24, 6, 0); s.oval(*o(.235, 0), 9, 4, 255)
    b = a + tau / 6; s.curve(lambda q: (b + .55 * (q - .5) * 2, .50 - .16 * (1 - (2 * q - 1) ** 2)), 30, 5); s.dot(b, .44, 13); s.curve(lambda q: (b + .30 * (q - .5) * 2, .27 - .06 * (1 - (2 * q - 1) ** 2)), 20, 4)
s.oval(C, C, 62, 5); s.fill([(q * tau / 8, .10 if q % 2 == 0 else .028) for q in range(8)]); s.save("sparkwright")
