"""Blocky Minecraft-like models for spells, built, lit and baked in Blender (bpy), coloured pixel by pixel in small ramps. Taken from painting_spells.py, for any magic.
from spell_lib import *;  model('name'); b = bone('body', -1, 0, 0, 0); box(b, x, y, z, w, h, d, 'gold', art='plate');  finish(out_folder, 'magic_kit_<magic>', 512)
Units: 1 = K texture pixels. Front +z, up +y. Writes <model>.txt and the sheet."""
SIZE, K, OUT, SHEET = 512, 2, '.', 'sheet'
import bpy, sys, math, zlib
import numpy as np
from mathutils import Vector as V, Euler, Matrix
R = {k: np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in c.split()], float) for k, c in {
    'gold': '4A2A08 8A5510 C98A1C F0BC34 FFE070 FFF9C8', 'fur': '7A6A58 B5A58A DDD0B2 F4ECD6 FFFFFF', 'hair': '6E7486 A3A9BA D0D5E0 EEF1F6 FFFFFF',
    'skin': '5A2A1C 8E4E30 BE7A4C E2A673 F7CD9E', 'cape': '0E1638 182A60 234490 3568C0 5C98E6', 'leather': '2A160E 4A2A18 6E4426 946238 BC8A54',
    'pelt': 'A08C5C CDBB8C E8DCB6 F7F0D8 FFFDF2 FFFFFF', 'petal': '0E5A8C 1E8CC8 38C0EC 8CE6FF E8FCFF', 'marble': '2E3850 566580 8896AE B8C4D4 DDE5EE F6F9FC FFFFFF', 'cloth': '34435F 6A7C9C A2B2CA D2DCE9 F0F5FA FFFFFF', 'mud': '24120A 43240F 663A1B 8C552B B17843 DAA670',
    'moss': '10281A 1B4426 2C6832 4A9040 86C65A', 'rock': '26262C 42424A 64646C 8A8A90 B4B4B6', 'cloud': '7488B0 A3B5D2 CFDCED F0F6FC FFFFFF', 'light': 'E8A82C FFD768 FFF0B0 FFFCEA FFFFFF',
    'scale': '0A1712 16301F 275036 3F7549 68A062 A6D08C', 'belly': '56563F 88876A B6B58F DAD9B8 F3F2DA', 'fang': 'B8AE90 E6DEC4 FFFCEE FFFFFF', 'pale': '4C465E 7E7894 B0AAC2 D8D4E4 F2F0F8 FFFFFF', 'plum': '1C0E26 361A46 582C6C 804A9A AE7CC4', 'sea': '1466B0 1E92DC 40BCF4 7CDEFF B8F4FF F0FFFF',
    'plaster': '8E7E66 BCAA88 DECFAA F2E8CA FCF8E6 FFFFFF', 'roof': '12402E 1E6244 2F885A 4CAE70 8AD890', 'timber': '3A2212 603A1C 8A5A2C B8844A DCB278', 'pane': '7A1C2C B8323C E85C50 FF9C78 FFE0B0', 'robe': '2A3C78 4460A8 7090D0 A8C2EC DCE8FC FFFFFF', 'tan': '6E3A22 A4623A D29566 F0BE90 FFE0BC'}.items()}
B, F = [], []           # joints, faces
MODEL = None
def model(name):
    global MODEL; MODEL = name
def bone(name, parent, x, y, z): B.append((MODEL, name, parent, V((x, y, z)))); return len(B) - 1
def seed(*a): return np.random.default_rng(zlib.crc32(repr(a).encode()))
SIDES = {'front': ((0, 0, 1), (1, 0, 0), (0, 1, 0)), 'back': ((0, 0, -1), (-1, 0, 0), (0, 1, 0)), 'right': ((1, 0, 0), (0, 0, -1), (0, 1, 0)), 'left': ((-1, 0, 0), (0, 0, 1), (0, 1, 0)), 'top': ((0, 1, 0), (1, 0, 0), (0, 0, -1)), 'bottom': ((0, -1, 0), (1, 0, 0), (0, 0, 1))}
def box(b, x, y, z, w, h, d, mat, rot=(0, 0, 0), at=None, art=None):
    """a box standing at x (middle), y (its foot), z (middle); rot in degrees round `at` (its own middle if left out)"""
    c = V((x, y + h / 2, z)); m = Euler([math.radians(r) for r in rot]).to_matrix(); at = V(at) if at else c; half = V((w / 2, h / 2, d / 2))
    for side, (n, r, u) in SIDES.items():
        n, r, u = V(n), V(r), V(u); a, bb, e = (abs(sum(p * q for p, q in zip(k, half))) for k in (r, u, n))
        F.append(dict(model=MODEL, bone=b, side=side, mat=mat, art=art, size=(max(1, round(2 * a * K)), max(1, round(2 * bb * K))), n=m @ n, rot=rot,
                      p=[at + m @ (c - at + n * e + r * a * i + u * bb * j) for i, j in ((-1, -1), (1, -1), (1, 1), (-1, 1))], box=(c, half, m, at), y0=y, x0=x, id=len(F)))
def mirror(f):
    for s in (1, -1): f(s)
def quad(b, p, mat, size): p = [V(q) for q in p]; F.append(dict(model=MODEL, bone=b, side='front', mat=mat, art=None, size=size, n=(p[1] - p[0]).cross(p[3] - p[0]).normalized(), rot=(0, 0, 0), p=p, box=None, y0=p[0].y, x0=p[0].x, id=len(F)))

def lock(b, x, y, z, a, l, w, d, mat='hair', lean=0, curl=16, n=3):
    """a lock of hair that tapers and curls: rooted at x, y, z, `a` degrees from upright round z"""
    p = V((x, y, z)); t = 0
    for k in range(n):
        q = (.46, .36, .30)[k] * l; t = a + curl * k; box(b, p.x, p.y - .4, p.z, w * (1, .78, .5)[k], q + .8, d * (1, .85, .6)[k], mat, rot=(lean, 0, t), at=tuple(p)); p = p + Euler((math.radians(lean), 0, math.radians(t))).to_matrix() @ V((0, q * .92, 0))
def tufts(b, y, rx, rz, l, n, mat, tilt=14, front=True):
    """a ring of fur ends hanging from y"""
    for k in range(n):
        a = 2 * math.pi * (k + .5) / n; c, q = math.cos(a), math.sin(a); r = 1 / max(abs(c) / rx, abs(q) / rz); x, z = c * r, q * r
        if not front and q > .5: continue
        box(b, x, y - l * (.8 + .4 * (k * 7 % 5) / 4), z, 5.6, l, 5.2, mat, rot=(-tilt * q, 0, tilt * c), at=(x, y, z))

# ---------------------------------------------------------------- colour
def noise(g, h, w, k):
    a = g.random((h // k + 2, w // k + 2)); y, x = np.mgrid[0:h, 0:w] / k; i, j = y.astype(int), x.astype(int); fy, fx = y - i, x - j
    return (a[i, j] * (1 - fy) + a[i + 1, j] * fy) * (1 - fx) + (a[i, j + 1] * (1 - fy) + a[i + 1, j + 1] * fy) * fx
def grain(g, h, w, ky, kx):
    """noise stretched along y: strands, brush marks"""
    a = g.random((int(h / ky) + 2, int(w / kx) + 2)); y, x = np.mgrid[0:h, 0:w].astype(float); y /= ky; x /= kx; i, j = y.astype(int), x.astype(int); fy, fx = y - i, x - j
    return (a[i, j] * (1 - fy) + a[i + 1, j] * fy) * (1 - fx) + (a[i, j + 1] * (1 - fy) + a[i + 1, j + 1] * fy) * fx
def paint(f, light):
    """one face: a value for every pixel (own pattern + baked light), then a colour of the ramp"""
    h, w = light.shape; g = seed(f['id']); m, art, side = f['mat'], f['art'], f['side']; y, x = np.mgrid[0:h, 0:w]; up = h - 1 - y; flat = side in ('top', 'bottom'); edge = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, up)); over = {}
    v = .5 + (noise(g, h, w, 5) - .5) * .16 + (g.random((h, w)) - .5) * .05; push = .95
    if m in ('fur', 'hair', 'pelt'):
        q = x + (grain(g, h, w, 9, 6) - .5) * 5; a = grain(g, h, w, 40, 2.1); b = grain(g, h, w, 26, 4.5); v = (.50 if m == 'hair' else .54) + (a - .5) * .50 + (b - .5) * .62 - .26 * (np.abs(b - .34) < .04) - .16 * ((x < 1) | (x == w - 1)) * (w > 5)      # strands gathered in clumps, a dark parting between them
        v += .16 * np.exp(-((y / h - .28) / .12) ** 2) - .22 * (up < 1 + (a * 6).astype(int)); push = 1.15
        if art == 'feather': q = np.abs(x - (w - 1) / 2); v = .70 - .30 * (q < .8) - .16 * ((y + q.astype(int)) % 5 == 0) + .14 * (x == w - 1) - .30 * (up < 3) - .16 * (y > h - 6)
        if art == 'mantle': v -= .10 * np.sin(x * .28 + b * 3) + .05
        if art == 'tabard':
            v = .62 + .10 * np.sin(x * .7); o = np.abs(x - (w - 1) / 2) / 1.0 + np.abs(y % 16 - 8) * .9; over = {(int(a), int(b)): (226, 160, 40) if o[a, b] > 2 else (255, 226, 110) for a, b in zip(*np.where((edge < 2) | (o < 4.5)))}
    if m == 'cloud': n = noise(g, h, w, 9); t = np.clip(up / max(1, h - 1), 0, 1) if not flat else .85; v = .16 + .56 * t + (n - .5) * .30 + .10 * (edge < 2) * (np.asarray(t) > .5)
    if art == 'quilt':
        q = 8; a, b = (x + (y // q % 2) * q // 2) % q, y % q; bulge = np.sin(np.pi * (a + .5) / q) * np.sin(np.pi * (b + .5) / q); v = .24 + .46 * bulge + .22 * ((a < 4) & (b < 3) & (a > 0) & (b > 0)) - .26 * ((a == q - 1) | (b == q - 1)) + .34 * ((a == q - 1) & (b == q - 1)); push = .8
    if art == 'plate': v += .02 + .36 * (y < 1) + .20 * (y == 1) + .18 * (x == 0) - .34 * (up < 1) - .20 * (x == w - 1) - (.26 * (edge == 3) - .14 * (edge == 4) if min(h, w) > 11 else 0) + .20 * (((x - y) % 17 < 2) & (edge > 4)); over = {(a, b): (255, 246, 190) for a in (1, h - 3) for b in (1, w - 3)} if min(h, w) > 11 else {}
    if art == 'bands': v += .34 * (y % 6 == 0) + .10 * (y % 6 == 1) - .40 * (y % 6 == 5) - .16 * (x == w - 1) + .12 * (((x // 3) % 2 == 0) & (y % 6 == 3))
    if art == 'belt': v += -.3 * (edge < 1) + .1 * (edge == 1); over = {(a, b): c for xx in range(2, w - 3, 6) for a, b, c in ((h // 2 - 1, xx, (255, 232, 140)), (h // 2 - 1, xx + 1, (246, 200, 76)), (h // 2, xx, (246, 200, 76)), (h // 2, xx + 1, (150, 96, 20)))}
    if art == 'boot': v += -.22 * (y % 7 == 6) + .16 * (y % 7 == 0) - .1 * (edge < 1)
    if art == 'gem':
        v += .3 * (edge < 1) * (y < h / 2) - .3 * (edge < 1) * (y >= h / 2); r = np.hypot(x - (w - 1) / 2, y - (h - 1) / 2); q = min(w, h) * .32
        if min(w, h) > 5: over = {(int(a), int(b)): (90, 50, 8) if r[a, b] > q else (236, 254, 255) if (x[a, b] - w / 2 + q * .35) ** 2 + (y[a, b] - h / 2 + q * .4) ** 2 < q * q * .13 else (120, 226, 255) if y[a, b] < h / 2 else (34, 120, 220) for a, b in zip(*np.where(r < q + 1.1))}
    if m == 'marble':
        n = noise(g, h, w, 13); c = noise(g, h, w, 9); vein = np.abs(c - .5) < .030; v = .52 + (n - .5) * .26 - .30 * vein + .10 * (np.abs(c - .5) < .05) * ~vein
        if art == 'muscle': v += .10 * np.sin(np.pi * (x + .5) / w) - .16 * (up < 2) - .10 * (edge < 1)
        if art == 'pec': v += .20 * np.sin(np.pi * (x + .5) / w) * np.sin(np.pi * np.clip((y + 2) / h, 0, 1)) + .10 * (y < 2) - .30 * (up < 2) - .16 * (edge < 1) - .04
        if art == 'finger': v += .16 * np.sin(np.pi * (x + .5) / w) - .34 * (x == 0) - .18 * (x == w - 1) - .18 * (up < 1) + .06
        over = {(int(a), int(b)): (222, 204, 140) for a, b in zip(*np.where((noise(g, h, w, 15) > .80) & ~vein & (edge > 0)))} if art != 'godface' else {}
    if m == 'cloth': n = grain(g, h, w, 30, 6); v = .56 + .30 * np.sin(np.pi * (x + .5) / w) + (n - .5) * .5 - .46 * (x < 1) - .30 * (x == w - 1) - .16 * (np.abs(n - .5) < .04)
    if m == 'mud':
        n = grain(g, h, w, 16, 5); c = noise(g, h, w, 4); v = .50 + (n - .5) * .46 + .12 * np.sin((x * .30 + n * 5) * 1.3) - .24 * (np.abs(n - .48) < .025) + .20 * (c > .80) - .18 * (c < .17)      # brush marks, creases, flecks of wet paint
        if art == 'knuckle': v += .22 * np.sin(np.pi * (x + .5) / w) * (y < h * .5) - .16 * (up < 3) - .14 * (edge < 1) - .18 * (np.abs(y - h * .5) < .8) * (edge > 2)
        if art == 'finger': v += .20 * np.sin(np.pi * (x + .5) / w) - .04 - .36 * (x < 2) - .30 * (x > w - 3) - .24 * ((np.abs(y - h * .45) < .8) | (np.abs(y - h * .56) < .8)) * (edge > 2)
        if art == 'nail': v = .84 + .1 * (y < 2) - .3 * (edge < 1)
        if art == 'drip': v = .50 + .40 * (np.abs(x - w * .3) < 1) - .20 * (x == w - 1) + .1 * (y < 2)
    if m == 'moss': v += (noise(g, h, w, 3) - .5) * .5 - .16 * (up < 3)
    if m == 'petal': r = np.hypot(x - (w - 1) / 2, y - (h - 1) / 2); v = .40 + r / max(r.max(), 1) * .5; over = {(int(a), int(b)): (255, 246, 170) for a, b in zip(*np.where(r < 1.3))} if min(w, h) > 2 else {}
    if art == 'chip': v = .48 + (noise(g, h, w, 5) - .5) * .5 + .20 * (y < 2) + .12 * (x < 1) - .2 * (up < 1) - .26 * (np.abs(noise(g, h, w, 8) - .5) < .03)
    if art == 'scales':         # plates of hide, no two alike, with a dark seam between them
        q = 9 if m == 'scale' else 6; near = np.full((h, w), 99.); next_ = near.copy(); who = np.zeros((h, w), int)
        for r in range(-1, h // q + 2):
            for c in range(-1, w // q + 2):
                e = np.hypot(x - (c + .5 + r % 2 * .5) * q - g.uniform(-1.6, 1.6), (y - (r + .5) * q - g.uniform(-1.4, 1.4)) * 1.12); new = e < near; next_ = np.where(new, near, np.minimum(next_, e)); who = np.where(new, r * 31 + c + 40, who); near = np.minimum(near, e)
        v = .56 + (np.array([seed(f['id'], k).random() for k in range(int(who.max()) + 1)])[who] - .5) * .30 - .030 * near + .012 * (h / 2 - y) / h * 8; v += .12; v = np.where(next_ - near < 1.3, .08, v) + .20 * ((next_ - near >= 1.5) & (next_ - near < 2.8) & (np.roll(next_ - near, 1, 0) < 1.5)); push = .7
    if art == 'clay': v = .80 + (noise(g, h, w, 5) - .5) * .24 + .08 * np.sin(np.pi * (x + .5) / w) - .12 * (up < 1); push = .7
    if art == 'dirt':           # the ground itself: clods and pebbles, as the block has them
        a = np.kron(g.random((h // 2 + 1, w // 2 + 1)), np.ones((2, 2)))[:h, :w]; v = .43 + (a - .5) * .38 + (noise(g, h, w, 8) - .5) * .36 + .12 * (y < 2) - .12 * (up < 2); push = .85
    if art == 'plates': v += .26 * (y % 7 == 0) + .10 * (y % 7 == 1) - .34 * (y % 7 == 6) + .08 * np.sin(np.pi * (x + .5) / w)
    if art == 'web': n = grain(g, h, w, 18, 4); v = .40 + .30 * (1 - y / h) + (n - .5) * .5 - .24 * (np.abs(n - .5) < .05) + .22 * (x < 1)
    if art == 'down': v = .62 + .16 * np.sin(np.pi * (x + .5) / w) - .16 * ((y + (x // 3) % 2 * 2) % 5 == 4) + .10 * ((y + (x // 3) % 2 * 2) % 5 == 0)
    if art in ('hairs', 'drip2'): n = grain(g, h, w, 24, 2.4); v = (.70 if art == 'hairs' else .40) + (n - .5) * .8 - .14 * (up < 2) + .12 * (y < 2) * (art == 'drip2')
    if art == 'flow': n = grain(g, h, w, 7, 9) if w > h else grain(g, h, w, 14, 3); v = .52 + (n - .5) * .9 + .16 * (y < 1); push = .5
    if art == 'wall': v = .66 + (noise(g, h, w, 11) - .5) * .20 + (g.random((h, w)) - .5) * .06 - .22 * (up < 2) + .10 * (y < 1) - .16 * ((y % 8 == 7) & (g.random((h, w)) < .5) & (noise(g, h, w, 10) > .55))
    if art == 'fold' and m == 'plaster': v = .62 + .22 * np.sin(np.pi * (x + .5) / w) - .22 * (x % 4 == 3)
    if art == 'tiles': r = y // 5; c = (x + r % 2 * 3) % 6; v = .50 + (g.random((h // 5 + 2, w // 6 + 3))[r, (x + r % 2 * 3) // 6] - .5) * .34 + .22 * (y % 5 == 0) - .30 * (y % 5 == 4) - .18 * (c == 5)
    if art == 'window': v = .74 - .4 * (np.abs(x - (w - 1) / 2) + np.abs(y - (h - 1) / 2)) / (w + h) * 2 + (((x + y) // 4 + (x - y) // 4) % 2) * .12; light = light * 0 + .5; over = {(int(a), int(b)): (92, 58, 26) for a, b in zip(*np.where((edge < 3) | (np.abs(x - (w - 1) / 2) < .8) | (np.abs(y - h * .45) < .8)))}
    if art == 'shield': r = np.maximum(np.abs(x - (w - 1) / 2) / w, np.abs(y - (h - 1) / 2) / h) * 2; v = .30 + .5 * (r > .84) + .16 * (((x - w / 2) * (y - h / 2)) > 0); over = {(int(a), int(b)): c for a, b in zip(*np.where((r <= .84) & (r > .34))) for c in ((196, 56, 48) if (x[a, b] - w / 2) * (y[a, b] - h / 2) > 0 else (248, 240, 214),)}
    if art == 'eye': over = {(int(a), int(b)): (18, 6, 6) if abs(x[a, b] - (w - 1) / 2) < 1 and 0 < y[a, b] < h - 1 else (255, 232, 120) if y[a, b] < h * .4 else (226, 40, 30) for a, b in zip(*np.where(y >= 0))}; light = light * 0 + .76
    if art == 'ceil': v = np.where(edge < 3, .72 - .14 * (edge == 2), .34 + .10 * ((x // 5) % 2) + (g.random((h, w)) - .5) * .08); q = np.abs(x - (w - 1) / 2) + np.abs(y - (h - 1) / 2); light = light * 0 + .55; over = {(int(a), int(b)): (246, 200, 76) if q[a, b] > 6 else (255, 240, 170) for a, b in zip(*np.where((q < 9) & (q != 6)))}
    if art == 'throat': v = .16 + .3 * (y / h)
    if side == 'front' and art in ('ladyface', 'maidface', 'mudface', 'sirenface', 'giantface'):
        dark, iris, white = {'ladyface': ((52, 24, 66), (200, 90, 230), (255, 255, 255)), 'maidface': ((110, 56, 30), (60, 130, 230), (255, 255, 255)), 'mudface': ((34, 16, 8), (34, 16, 8), (34, 16, 8)), 'sirenface': ((20, 100, 180), (255, 255, 255), (255, 255, 255)), 'giantface': ((26, 12, 6), (255, 190, 70), (255, 236, 150))}[art]; e = round(h * .46); c = (w - 1) / 2; u = w / 16
        for a in range(h):
            for z in range(w):
                q = abs(z - c) / u; k = a - e; big = art == 'giantface'
                if 1.4 < q < 5.4 and 0 <= k < 2 * u + big: over[(a, z)] = iris if 1.9 < q < 3.9 else white
                if 1.2 < q < 6 and -2 + (q < 2.6 and big) <= k < 0 + (q < 2.6) * big: over[(a, z)] = dark
                if q < (3.4 if big else 1.7) and k == round(6.2 * u): over[(a, z)] = dark if art not in ('ladyface', 'maidface') else (176, 60, 84)
        v += .08
    if m == 'light' and art is None: e = np.minimum(x, w - 1 - x); v = .10 + .95 * np.clip(e / max(1, w / 3.2), 0, 1) + .06 * (g.random((h, w)) - .5); light = light * 0 + .5
    if m == 'skin': v += .10 * np.sin(np.pi * (x + .5) / w) - .14 * (up < 2)
    if art == 'face' and side == 'front': over = face(w, h, .43, (74, 34, 26), (120, 226, 255)); v += .06
    if art == 'godface' and side == 'front': over = face(w, h, .40, (30, 40, 66), (150, 236, 255)); v += .04 - .16 * (np.abs(x - (w - 1) / 2) > 10.5)
    ramp = R[m]; k = np.clip(v + (light - .5) * push, 0, .999) * len(ramp); out = ramp[k.astype(int)].copy()
    for (a, b), c in over.items():
        if 0 <= a < h and 0 <= b < w: out[a, b] = np.array(c) * (.62 + .5 * light[a, b])
    return np.clip(out, 0, 255)
def face(w, h, at, dark, iris):
    """deep-set, stern eyes under a heavy brow; furrows between them"""
    o = {}; e = round(h * at)
    for s in (0, 1):
        q = lambda i: i if s == 0 else w - 1 - i
        for i in range(3, 11): o[(e - 3 + (i > 5) + (i > 8), q(i))] = dark; o[(e - 2 + (i > 5) + (i > 8), q(i))] = dark
        for i in range(4, 10): o[(e, q(i))] = (238, 246, 252) if 5 <= i <= 8 else dark; o[(e + 1, q(i))] = (238, 246, 252) if 5 <= i <= 8 else dark; o[(e + 2, q(i))] = dark
        for i in (6, 7): o[(e, q(i))] = iris; o[(e + 1, q(i))] = tuple(int(c * .55) for c in iris)
        for i, j in ((4, 4), (5, 5), (6, 5), (11, -5), (11, -6), (10, -7)): o[(e + j, q(i))] = tuple(int(c * .5 + 90) for c in dark)
    return o

# ---------------------------------------------------------------- put together
def finish(out, sheet, size=512):
    global SIZE, OUT, SHEET, BOXES, SAME; SIZE, OUT, SHEET = size, out, sheet
    def hidden(f):
        """inside another box of the same joint: nobody ever sees it"""
        if not f['box']: return False
        pts = [sum((f['p'][i] * k for i, k in enumerate(((1 - a) * (1 - b), a * (1 - b), a * b, (1 - a) * b))), V((0, 0, 0))) + f['n'] * .05 for a in (.02, .5, .98) for b in (.02, .5, .98)]
        for o in BOXES[(f['model'], f['bone'])]:
            if o is f['box']: continue
            c, half, m, at = o; inv = m.transposed()
            if all(all(abs(q) <= e + .02 for q, e in zip(at + inv @ (p - at) - c, half)) for p in pts): return True
        return False
    BOXES = {}
    for f in F:
        if f['box'] and f['side'] == 'front': BOXES.setdefault((f['model'], f['bone']), []).append(f['box'])
    F[:] = [f for f in F if not hidden(f) ]
    x = y = row = 0           # the sheet, packed in shelves; the four sides of the hall share their pixels where they look alike
    SAME = {}
    for f in sorted(F, key=lambda f: (-f['size'][1], -f['size'][0])):
        w, h = f['size']; key = f['id']
        if key in SAME: f['uv'] = SAME[key]['uv']; f['same'] = SAME[key]; continue
        SAME[key] = f
        if x + w > SIZE: x = 0; y += row; row = 0
        f['uv'] = (x, y); x += w; row = max(row, h)
    print({m: sum(f['size'][0] * f['size'][1] for f in F if f['model'] == m and 'same' not in f) >> 10 for m in dict.fromkeys(f['model'] for f in F)}, 'thousand pixels')
    assert y + row <= SIZE, y + row
    print({m: sum(f['model'] == m for f in F) for m in dict.fromkeys(f['model'] for f in F)}, 'faces; sheet rows', y + row)
    bpy.ops.wm.read_factory_settings(use_empty=True)
    ORDER = list(dict.fromkeys(f['model'] for f in F)); ARM = {'armR': 1, 'foreR': 1, 'handR': 1, 'armL': -1, 'foreL': -1, 'handL': -1}
    def spread(f, p): s = ARM.get(B[f['bone']][1], 0) if f['model'] in ('wargod', 'cloudgod', 'earthgiant') else 0; return p + V((ORDER.index(f['model']) * 200 + s * 22, 0, 0))      # arms held off the body, or their shadow stays on it
    vs, fs, uvs = [], [], []
    for f in F:
        i = len(vs); vs += [spread(f, p) for p in f['p']]; fs.append((i, i + 1, i + 2, i + 3)); (a, b), (w, h) = f['uv'] if 'same' not in f else (-9, -9), f['size'] if 'same' not in f else (0, 0); uvs += [((a + i * w) / SIZE, 1 - (b + h - j * h) / SIZE) for i, j in ((0, 0), (1, 0), (1, 1), (0, 1))]
    me = bpy.data.meshes.new('all'); me.from_pydata(vs, [], fs); layer = me.uv_layers.new(name='uv')
    for i, uv in enumerate(uvs): layer.data[i].uv = uv
    ob = bpy.data.objects.new('all', me); s = bpy.context.scene; s.collection.objects.link(ob); im = bpy.data.images.new('light', SIZE, SIZE, float_buffer=True); im.colorspace_settings.name = 'Non-Color'
    mat = bpy.data.materials.new('m'); mat.use_nodes = True; nt = mat.node_tree; nt.nodes['Principled BSDF'].inputs['Base Color'].default_value = (.8, .8, .8, 1); nt.nodes['Principled BSDF'].inputs['Roughness'].default_value = 1; tn = nt.nodes.new('ShaderNodeTexImage'); tn.image = im; nt.nodes.active = tn; me.materials.append(mat)
    def sun(d, e, a): l = bpy.data.lights.new('s', 'SUN'); l.energy = e; l.angle = a; o = bpy.data.objects.new('s', l); o.rotation_mode = 'QUATERNION'; o.rotation_quaternion = V(d).to_track_quat('-Z', 'Y'); s.collection.objects.link(o)
    sun((-.45, -.95, -.75), 2.1, .5); sun((.8, -.2, .5), .45, .8)
    wd = bpy.data.worlds.new('w'); s.world = wd; wd.use_nodes = True; wd.node_tree.nodes['Background'].inputs[0].default_value = (1, 1, 1, 1); wd.node_tree.nodes['Background'].inputs[1].default_value = .62
    s.render.engine = 'CYCLES'; s.cycles.samples = 24; s.cycles.device = 'CPU'; s.render.bake.margin = 0; bpy.context.view_layer.objects.active = ob; ob.select_set(True)
    bpy.ops.object.bake(type='COMBINED', pass_filter={'DIRECT', 'INDIRECT', 'DIFFUSE'})
    lit = np.array(im.pixels[:]).reshape(SIZE, SIZE, 4)[::-1, :, 0]; lit = np.clip(np.clip(lit, 0, 1.3) ** .75 * .80, .26, 1)
    sheet = np.zeros((SIZE, SIZE, 4), np.uint8); g = seed('burn')
    for f in F:
        if 'same' in f: continue
        (a, b), (w, h) = f['uv'], f['size']; sheet[b:b + h, a:a + w, :3] = paint(f, np.clip(lit[b:b + h, a:a + w], 0, 1)); sheet[b:b + h, a:a + w, 3] = np.kron(g.integers(236, 256, (h // 2 + 1, w // 2 + 1)), np.ones((2, 2)))[:h, :w]         # the alpha says in what order the pixels are painted in
    from PIL import Image
    Image.fromarray(sheet).save(OUT + '/' + SHEET + '.png', optimize=True)
    E = .03
    for m in ORDER:
        ids = [i for i, b in enumerate(B) if b[0] == m]
        with open(f'{OUT}/{m}.txt', 'w') as o:
            for i in ids: _, n, p, at = B[i]; o.write('b %s %d %.3f %.3f %.3f\n' % (n, -1 if p < 0 else ids.index(p), *at))
            for f in F:
                if f['model'] != m: continue
                (a, b), (w, h) = f['uv'], f['size']; o.write('q %d ' % ids.index(f['bone']) + ' '.join('%.3f %.3f %.3f %.5f %.5f' % (*p, (a + (w - E if i else E)) / SIZE, (b + (E if j else h - E)) / SIZE) for p, (i, j) in zip(f['p'], ((0, 0), (1, 0), (1, 1), (0, 1)))) + '\n')

