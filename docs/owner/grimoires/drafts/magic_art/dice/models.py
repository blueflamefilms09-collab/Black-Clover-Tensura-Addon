import sys, math
sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
import spell_lib
from spell_lib import *
spell_lib.K = 0.9
from mathutils import Vector as V, Euler
import numpy as np

def hx(c): return np.array([int(c[i:i + 2], 16) for i in (0, 2, 4)], float)
def ramp(s): return np.array([hx(c) for c in s.split()], float)
# body ramps (dark -> light) of the dice
BODY = {'ivory': ramp('9A8FB8 C4BCD8 E6E2F2 F8F6FF FFFFFF'), 'red': ramp('57080E 8E1018 C41E28 EC4440 FF8878'), 'gold': ramp('6A3E08 A86C10 E0A424 FFD24C FFF2A8'),
        'jade': ramp('06210F 0C3A1C 14602C 22863C 48B456'), 'violet': ramp('1C0C44 30187A 4A2AAE 7046D8 A884FF'), 'crimson': ramp('3A0410 720A1E A81830 D83448 FF7078'),
        'green': ramp('0A4420 0F6A30 179044 28B45A 6AE08C'), 'black': ramp('0A080E 16121C 26202E 3A3244 584C66'), 'felt': ramp('073A26 0A5434 0F6E44 178856 2AA870'),
        'leather': ramp('2A140A 4A2410 70381A 9A5428 C47A40')}
for k, v in list(BODY.items()): R[k] = v

FONT = {'0': '111 101 101 101 111', '1': '010 110 010 010 111', '2': '111 001 111 100 111', '3': '111 001 111 001 111', '4': '101 101 111 001 001', '5': '111 100 111 001 111',
        '6': '111 100 111 101 111', '7': '111 001 010 010 010', '8': '111 101 111 101 111', '9': '111 101 111 001 111'}
RUNES = ['00100 01110 10101 00100 00100', '10001 01010 00100 01010 10001', '00100 01010 10001 01010 00100', '11111 00100 01110 00100 11111', '10101 01110 00100 01110 10101',
         '11100 10000 11111 00001 00111', '01110 10001 10101 10001 01110', '00100 00100 11111 01010 10001', '10001 11011 10101 10001 10001', '00111 01000 11110 01000 00111']
PIPS = {1: [(0, 0)], 2: [(-1, -1), (1, 1)], 3: [(-1, -1), (0, 0), (1, 1)], 4: [(-1, -1), (1, -1), (-1, 1), (1, 1)], 5: [(-1, -1), (1, -1), (0, 0), (-1, 1), (1, 1)], 6: [(-1, -1), (1, -1), (-1, 0), (1, 0), (-1, 1), (1, 1)]}

TRI = {}      # face id -> (A, B, C, n) of the triangle faces
orig = spell_lib.paint

def flat(f, w, h):
    """where each pixel of a level four-cornered face lies (x, z), as the two triangles of the face show it"""
    c = np.array(f['corners'], float); y, x = np.mgrid[0:h, 0:w].astype(float); u = (x + .5) / w; v = 1 - (y + .5) / h
    low = (v <= u)[..., None]
    a = c[0] * (1 - u)[..., None] + c[1] * (u - v)[..., None] + c[2] * v[..., None]
    b = c[0] * (1 - v)[..., None] + c[2] * u[..., None] + c[3] * (v - u)[..., None]
    p = np.where(low, a, b); return p[..., 0], p[..., 1]

def shaded(rampname, v, light, push=.75):
    r = R[rampname]; k = np.clip(v + (light - .55) * push, 0, .999) * len(r); return r[k.astype(int)].copy()

def paint(f, light):
    art = f['art']
    if not art or ':' not in art: return orig(f, light)
    h, w = light.shape; y, x = np.mgrid[0:h, 0:w].astype(float); kind, *a = art.split(':'); g = seed(f['id'])
    edge = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y))
    if kind == 'pip':
        n, style = int(a[0]), a[1]
        body = {'ivory': 'ivory', 'red': 'red', 'gold': 'gold', 'snake': 'jade'}[style]
        v = .72 + (g.random((h, w)) - .5) * .06
        v = np.where((y < 2) | (x < 2), .96, v); v = np.where((y > h - 3) | (x > w - 3), .36, v); v = np.where(edge < 1, .26 + .5 * ((x < 1) | (y < 1)), v)
        if style == 'snake': v += -.16 * (((x + (y // 4 % 2) * 2) % 5 == 0) | (y % 4 == 0)) * (edge > 1)
        out = shaded(body, v, light, .55)
        rad = w * (.195 if n == 1 else .115)
        for px, py in PIPS[n]:
            cx, cy = w / 2 - .5 + px * w * .25, h / 2 - .5 + py * h * .25
            d = np.hypot(x - cx, y - cy)
            if style == 'snake':
                d = np.hypot((x - cx) * .85, (y - cy) * 1.15); rr = rad * (1.55 if n == 1 else 1.1)
                eye = d < rr; out[d < rr + 1.4] = hx('041408')
                out[eye] = hx('FFD028'); out[eye & (y < cy - rr * .25)] = hx('FFF070'); out[eye & (y > cy + rr * .3)] = hx('E87818')
                out[eye & (np.abs(x - cx) < max(.8, rr * .2))] = hx('12060A'); out[np.hypot(x - cx + rr * .45, y - cy + rr * .4) < 1.2] = hx('FFFFFF')
            else:
                pip = d < rad
                col = {'ivory': ('1C1220', '4A3A5C', '6E5A80'), 'red': ('FFF4E8', 'FFFFFF', 'C89090'), 'gold': ('3A1804', '6A3408', 'A86018')}[style]
                if style == 'ivory' and n == 1: col = ('D8242C', 'FF5A50', '8A1018')
                out[d < rad + 1.1] = hx({'ivory': 'A89CC0', 'red': '6A0810', 'gold': '8A5408'}[style])
                out[pip] = hx(col[0]); out[pip & (y > cy + rad * .25)] = hx(col[1]); out[pip & (y < cy - rad * .45)] = hx(col[2])
        return out
    if kind in ('num', 'rune', 'numg'):
        A, B, C, nn = TRI[f['id']]; u = (x + .5) / w; vv = 1 - (y + .5) / h
        A_, B_, C_ = np.array(A), np.array(B), np.array(C)
        P = A_ * (1 - u)[..., None] + B_ * (u - vv)[..., None] + C_ * vv[..., None]
        cen = (A_ + B_ + C_) / 3; up = C_ - cen; up /= np.linalg.norm(up); right = np.cross(up, np.array(nn)); right /= np.linalg.norm(right)
        s = (P - cen) @ right; t = (P - cen) @ up
        edge_len = np.linalg.norm(B_ - A_); inr = edge_len / (2 * math.sqrt(3))
        # barycentric distance to the sides, for the bevel
        side = np.minimum(np.minimum(vv, u - vv), 1 - u) * 3 * inr
        body = 'gold' if kind == 'numg' else a[1]
        base = .62 + (g.random((h, w)) - .5) * .10
        base = np.where(side < inr * .16, .98, base); base = np.where(side < inr * .06, .30, base)
        out = shaded(body, base, light, .7)
        n = int(a[0])
        if kind == 'rune':
            rows = RUNES[n % len(RUNES)].split(); gw, gh = 5, 5; px = inr * .24
        else:
            digits = str(n); rows = ['0'.join(FONT[d].split()[r] for d in digits) for r in range(5)]; gw, gh = len(rows[0]), 5; px = inr * (.20 if len(digits) > 1 else .25)
        gx = np.floor(s / px + gw / 2).astype(int); gy = np.floor(-t / px + gh / 2).astype(int)
        def lit(gx, gy):
            m = (gx >= 0) & (gx < gw) & (gy >= 0) & (gy < gh); o = np.zeros(gx.shape, bool)
            tab = np.array([[c == '1' for c in row] for row in rows]); o[m] = tab[gy[m], gx[m]]; return o
        core = lit(gx, gy)
        shadow = lit(np.floor((s - px * .45) / px + gw / 2).astype(int), np.floor(-(t + px * .45) / px + gh / 2).astype(int))
        ink = {'numg': ('3A1804', 'FFF8D0'), 'num': ('FFF6D0', '14062E'), 'rune': ('FFE08A', '14062E')}[kind]
        out[shadow & ~core] = hx(ink[1]); out[core] = hx(ink[0])
        return out
    if kind == 'chip':
        body = a[0]; cx, cy = w / 2 - .5, h / 2 - .5
        if a[1] == 'top':
            # polygon units, centred
            X, Z = flat(f, w, h); r = np.hypot(X, Z) / 5.7; an = np.arctan2(Z, X)
            v = .66 + (g.random((h, w)) - .5) * .08
            out = shaded(body, v, light, .5)
            out[(r > .70) & (((an + math.pi) / (2 * math.pi) * 12) % 2 < 1)] = hx('F4F0FA')
            out[(r > .46) & (r < .56)] = hx('F4F0FA'); out[r < .20] = hx('FFD24C')
        else:
            v = .5 + .2 * (y < 2) - .2 * (y > h - 3); out = shaded(body, v, light, .5); out[(x % 10) < 4] = hx('E8E2F2')
        return out
    if kind == 'felt':
        # x0, z0, x1, z1 of the piece in model units: the lines of the layout are drawn in the model's frame
        X, Z = flat(f, w, h)
        v = .56 + (g.random((h, w)) - .5) * .22
        out = shaded('felt', v, light, .4)
        rr = np.maximum(np.maximum(np.abs(X), np.abs(Z)), (np.abs(X) + np.abs(Z)) * .7071)
        out[np.abs(rr - 33) < .7] = hx('F2E6B0'); out[np.abs(rr - 24) < .5] = hx('F2E6B0'); out[np.abs(rr - 9) < .6] = hx('FFD24C')
        an = np.arctan2(Z, X); out[(rr > 24) & (rr < 33) & (np.abs(((an / (math.pi / 4)) % 1) - .5) < .022 * 33 / np.maximum(rr, 1))] = hx('F2E6B0')
        for i in range(8):            # pips of a die face in every other field, a red bar in the rest
            c = (i + .5) * math.pi / 4 - math.pi; cx, cz = 28.5 * math.cos(c), 28.5 * math.sin(c)
            if i % 2 == 0:
                for px, py in PIPS[1 + (i // 2) * 1 + 2]: out[np.hypot(X - cx - px * 2, Z - cz - py * 2) < 1.0] = hx('FFFFFF')
            else: out[np.hypot(X - cx, Z - cz) < 2.6] = hx('C42A30')
        return out
    return orig(f, light)
spell_lib.paint = paint

# ------------------------------------------------ six sided dice: 16 units a side, 6 on top (+y), 1 below, 5 front, 2 back, 3 to +x, 4 to -x
def die6(name, style, mat):
    model(name); b = bone('die', -1, 0, 0, 0)
    box(b, 0, -8, 0, 16, 16, 16, mat)
    for f in F[-6:]:
        f['art'] = 'pip:%d:%s' % ({'top': 6, 'bottom': 1, 'front': 5, 'back': 2, 'right': 3, 'left': 4}[f['side']], style)
die6('dice_d6', 'ivory', 'ivory'); die6('dice_d6r', 'red', 'red'); die6('dice_d6g', 'gold', 'gold'); die6('dice_d6s', 'snake', 'jade')

# ------------------------------------------------ d20: numbers as on a real die (opposite faces add to 21)
phi = (1 + 5 ** .5) / 2
VS = [V(p).normalized() for p in [(-1, phi, 0), (1, phi, 0), (-1, -phi, 0), (1, -phi, 0), (0, -1, phi), (0, 1, phi), (0, -1, -phi), (0, 1, -phi), (phi, 0, -1), (phi, 0, 1), (-phi, 0, -1), (-phi, 0, 1)]]
FS = [(0, 11, 5), (0, 5, 1), (0, 1, 7), (0, 7, 10), (0, 10, 11), (1, 5, 9), (5, 11, 4), (11, 10, 2), (10, 7, 6), (7, 1, 8), (3, 9, 4), (3, 4, 2), (3, 2, 6), (3, 6, 8), (3, 8, 9), (4, 9, 5), (2, 4, 11), (6, 2, 10), (8, 6, 7), (9, 8, 1)]
normals = [((VS[a] + VS[b] + VS[c]) / 3).normalized() for a, b, c in FS]
number = [0] * 20; used = set(); nxt = 1
for i in range(20):
    if number[i]: continue
    j = min(range(20), key=lambda k: normals[k].dot(normals[i]))
    number[i] = nxt; number[j] = 21 - nxt; nxt += 1
RAD = 10.5
def die20(name, kind, mat, extra=''):
    model(name); b = bone('die', -1, 0, 0, 0)
    for i, (a, c, d) in enumerate(FS):
        A, B, C = VS[a] * RAD, VS[c] * RAD, VS[d] * RAD
        if (B - A).cross(C - A).dot(normals[i]) < 0: A, B = B, A
        quad(b, [A, B, C, C], mat, (32, 32))
        F[-1]['art'] = '%s:%d:%s' % (kind, number[i], mat); F[-1]['n'] = normals[i]
        TRI[F[-1]['id']] = (tuple(A), tuple(B), tuple(C), tuple(normals[i]))
die20('dice_d20', 'num', 'violet'); die20('dice_d20g', 'numg', 'gold'); die20('dice_d20r', 'num', 'crimson')

# the turn (round x, then round z) that lays face n on top: printed for the Java side
rows = {}
for i in range(20):
    nx, ny, nz = normals[i]; rows[number[i]] = (math.atan2(-nz, ny), math.atan2(nx, math.hypot(ny, nz)))
open('d20.txt', 'w').write('{' + ', '.join('%.4ff, %.4ff' % rows[n] for n in range(1, 21)) + '}\n')

# ------------------------------------------------ casino chips: eight sided, 10 units across, 2.4 thick
def chip(name, mat):
    model(name); b = bone('chip', -1, 0, 0, 0); r = 6.0
    P = [(r * math.cos(math.pi / 8 + k * math.pi / 4), r * math.sin(math.pi / 8 + k * math.pi / 4)) for k in range(8)]
    for y, flip in ((1.2, False), (-1.2, True)):
        for quadset in ((0, 1, 2, 3), (3, 4, 7, 0), (4, 5, 6, 7)):
            q = [(P[k][0], y, P[k][1]) for k in quadset]
            if not flip: q = q[::-1]
            quad(b, q, mat, (16, 16)); F[-1]['art'] = 'chip:%s:top' % mat; F[-1]['corners'] = [(p[0], p[2]) for p in q]
    for k in range(8):
        (x0, z0), (x1, z1) = P[k], P[(k + 1) % 8]
        quad(b, [(x1, -1.2, z1), (x0, -1.2, z0), (x0, 1.2, z0), (x1, 1.2, z1)], mat, (10, 5)); F[-1]['art'] = 'chip:%s:side' % mat
chip('dice_chipr', 'red'); chip('dice_chipg', 'green'); chip('dice_chipk', 'black')

# ------------------------------------------------ the dice cup: a tall leather beaker, mouth up (+y), foot at y = -10
model('dice_cup'); b = bone('cup', -1, 0, 0, 0)
def ring(r, y): return [(r * math.cos(k * math.pi / 5), y, r * math.sin(k * math.pi / 5)) for k in range(10)]
def band(y0, y1, r0, r1, mat, art, inward=False, size=(10, 40)):
    lo, hi = ring(r0, y0), ring(r1, y1)
    for k in range(10):
        j = (k + 1) % 10
        q = [lo[j], lo[k], hi[k], hi[j]] if not inward else [lo[k], lo[j], hi[j], hi[k]]
        quad(b, q, mat, size); F[-1]['art'] = art
band(-10, 9, 6.6, 9.0, 'leather', 'bands')
band(9, 11.4, 9.8, 10.0, 'gold', 'plate', size=(12, 6))
band(-11.4, -9.4, 7.6, 7.4, 'gold', 'plate', size=(10, 5))
band(-2.6, -0.2, 8.2, 8.5, 'gold', 'plate', size=(12, 6))
band(-9, 11.4, 5.6, 8.4, 'black', 'throat', inward=True)
lo, hi = ring(8.4, 11.4), ring(10.0, 11.4)
for k in range(10):
    j = (k + 1) % 10; quad(b, [hi[k], lo[k], lo[j], hi[j]], 'gold', (8, 4)); F[-1]['art'] = 'plate'
P = ring(6.6, -10)
for k in range(10): quad(b, [(0, -10, 0), P[(k + 1) % 10], P[k], (0, -10, 0)], 'leather', (8, 8))

# ------------------------------------------------ a bowling pin, foot at 0, 26 units high
model('dice_pin'); b = bone('pin', -1, 0, 0, 0)
box(b, 0, 0, 0, 6, 2, 6, 'marble'); box(b, 0, 2, 0, 9, 9, 9, 'marble'); box(b, 0, 11, 0, 7, 3, 7, 'marble'); box(b, 0, 14, 0, 4, 2, 4, 'marble')
box(b, 0, 16, 0, 5, 1.6, 5, 'red'); box(b, 0, 17.6, 0, 4.4, 1.2, 4.4, 'marble'); box(b, 0, 18.8, 0, 5, 1.6, 5, 'red'); box(b, 0, 20.4, 0, 6, 5, 6, 'marble'); box(b, 0, 25.4, 0, 4, 1.4, 4, 'marble')

# ------------------------------------------------ the lucky seven: a thick golden figure with a red heart, 26 high, faces +z
model('dice_seven'); b = bone('seven', -1, 0, 0, 0)
box(b, 0, 7, 0, 22, 7, 7, 'gold', art='plate'); box(b, -9, 3, 0, 5, 5, 7, 'gold', art='plate')
for k in range(5): box(b, 6.6 - k * 2.7, 2 - k * 4.6, 0, 7.4, 6, 6.4, 'gold', art='plate')
for k in range(5): box(b, 6.6 - k * 2.7, 3.4 - k * 4.6, 3.3, 3, 3, .6, 'red')
box(b, 0, 9, 3.6, 16, 3, .6, 'red')

# ------------------------------------------------ a four leaf clover, facing +z, 18 across
model('dice_clover'); b = bone('clover', -1, 0, 0, 0)
for k in range(4):
    a = 45 + 90 * k
    for off, turn in ((-22, 0), (22, 0)):
        t = math.radians(a + off); box(b, 4.6 * math.cos(t), 4.6 * math.sin(t) - 3.0, 0, 5.6, 6, 2 + .3 * (off > 0), 'green', rot=(0, 0, a - 90 + off * .4))
    t = math.radians(a); box(b, 3.2 * math.cos(t), 3.2 * math.sin(t) - 1.6, .4, 3.2, 3.2, 2.2, 'moss', rot=(0, 0, a))
box(b, 0, -2, .6, 3.4, 4, 2.4, 'gold', art='gem')
box(b, 1.5, -11, -.4, 1.8, 8, 1.8, 'moss', rot=(0, 0, 16))

# ------------------------------------------------ the craps table: an eight sided felt with a padded rail, radius 40 units
model('dice_table'); b = bone('table', -1, 0, 0, 0)
r = 40.0
P = [(r * math.cos(math.pi / 8 + k * math.pi / 4), r * math.sin(math.pi / 8 + k * math.pi / 4)) for k in range(8)]
for quadset in ((0, 1, 2, 3), (3, 4, 7, 0), (4, 5, 6, 7)):
    q = [(P[k][0], 1.0, P[k][1]) for k in quadset][::-1]
    quad(b, q, 'felt', (120, 56)); F[-1]['art'] = 'felt:'
    F[-1]['corners'] = [(p[0], p[2]) for p in q]
side = 2 * r * math.sin(math.pi / 8)
for k in range(8):
    a = (k + 1) * math.pi / 4; c = r * math.cos(math.pi / 8)
    box(b, c * math.cos(a), 0, c * math.sin(a), 4.6, 4.2, side + 1.6, 'timber', rot=(0, -math.degrees(a), 0), art='bands')
    box(b, (c - .4) * math.cos(a), 4.2, (c - .4) * math.sin(a), 3.4, 1.8, side - 2, 'leather', rot=(0, -math.degrees(a), 0))
    box(b, (r - .6) * math.cos(a + math.pi / 8), 0, (r - .6) * math.sin(a + math.pi / 8), 5.4, 7, 5.4, 'gold', rot=(0, -math.degrees(a + math.pi / 8), 0), art='plate')

# ------------------------------------------------ a curved arrow lying level, radius 20, with a stepped pixel head at the end that goes round from +x to +z
model('dice_arrow'); b = bone('arrow', -1, 0, 0, 0)
for k in range(8):
    a = math.radians(k * 17); box(b, 20 * math.cos(a), -.8, 20 * math.sin(a), 2.0 + k * .2, 1.6, 6.8, 'sea' if k < 3 else 'green', rot=(0, -k * 17, 0), art='plate')
for i, wide in enumerate((12.0, 9.0, 6.2, 3.4)):
    a = math.radians(134 + i * 7.2); box(b, 20 * math.cos(a), -1.0 - .03 * i, 20 * math.sin(a), wide, 2.0, 2.8, 'green', rot=(0, -(134 + i * 7.2), 0), art='plate')

finish(sys.argv[1], 'magic_kit_draft', 512)
import numpy as np
sys.path.insert(0, __import__('os').path.dirname(__import__('os').path.abspath(__file__))); from sheet import Sheet, metal
def silk(u, e, R):
    q = e + .10 * np.sin(u * 5 + 1) + .04 * np.sin(u * 11); o = np.zeros(e.shape + (3,)); o[:] = R[2]
    for lo, k in ((-.6, 3), (.05, 4), (.62, 5)): o[q > lo] = R[k]
    o[np.abs(q + .2) < .07] = R[1]; o[np.abs(q - .42) < .05] = R[5]; o[np.abs(u) > .88] = R[1]; return o
s = Sheet(sys.argv[1] + '/magic_kit_draft.png')
s.env(0, silk, '16063A 3A1470 6C2CC0 A050FF C890FF F0E0FF'); s.env(1, metal, '5A3A02 946202 D09204 FFD868 FFE8A0 FFFCE6'); s.env(2, silk, '32040E 6A0A18 A81824 E0323C F86A5A FFB0A0'); s.env(3, silk, '6A6478 9C96AC C8C4D8 E4E2F0 F6F4FF FFFFFF')
own = np.full((32, 32, 4), 255.); own[..., :3] = (170, 170, 170); own[2:30, 2:30, :3] = (236, 236, 236); own[5:27, 5:27, :3] = (255, 255, 255); own[13:19, 13:19, :3] = (214, 214, 214)
s.tiles(own); s.smear('3A1470 6C2CC0 A050FF E0C0FF FFFFFF'); s.save()
