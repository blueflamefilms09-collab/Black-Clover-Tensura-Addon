"""Cotton Magic figures: blocky cotton sheep, the boxing sheep, the glutton wolf, lamb, teeth, fork, food, candy, quilt and small bits. Own designs.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.0

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
for k, c in {'wool': 'A99C8C CBBFAA E4DBC6 F4EEDD FFFDF4', 'face': 'B59A7E CFB597 E4CDAE F2E0C4 FFF2DC', 'horn': '4A3624 6E5238 927052 B8946E D8BA90',
             'ink': '0C0808 181010 241818 33201E 44302C', 'eyew': '9CC8D8 C4E4EE E4F6FA FFFFFF FFFFFF', 'pink': 'B8546E DA7890 F29CB0 FFC0CC FFDCE2',
             'wolf': '141022 221C34 342C4C 4A4268 6A6290', 'maw': '2C020A 52060F 7E0E1C AC1C2C D84050', 'yell': 'B87800 E8A800 FFD000 FFEC50 FFFFB0',
             'tooth': 'B4A890 D8CEB8 F0E8D8 FFFCF0', 'silver': '4A5266 767E94 A8B0C4 D6DCE8 FFFFFF', 'crust': '5A300C 884E16 B47226 D89840 F0C070',
             'meat': '42140A 68260F 92401A BC5E2A E08244', 'bone': 'B0A488 D4CAB0 EEE6D2 FFFBEE', 'soup': '8A3404 C25808 EA8014 FFA830 FFD060',
             'wood': '2E1A0A 4C2C12 6E431E 92602E B48044', 'nori': '081208 0E200E 163014 20421C', 'rice': 'C8C4BC E4E0D8 F6F4EE FFFFFF',
             'red': '6A0814 9C1020 CC2434 EE4850 FF8080', 'blue': '1A3C78 2A5CAA 4A84D4 7AB0F0 B8DCFF', 'candy': 'C2487A E2689A F890BC FFB4D4 FFDCEC',
             'sky': '2A6CA8 48A0D8 74C8F0 A8E4FF DCF6FF', 'orange': '8A3C08 BC5C10 E4801C FCA434 FFCC70', 'lemon': 'A8801C D4AC2C F4D448 FFEC80 FFFAC0',
             'green': '143410 245220 3A7430 569A40 7CC060', 'lilac': '4A3C90 6A58C0 8C7CE4 B4A8FF DCD6FF', 'page': 'B8A070 D8C498 EEDFB8 F8EED0 FFF8E4'}.items():
    R[k] = ramp(c)

_paint = L.paint
def paint(f, light):
    out = _paint(f, light)
    h, w = light.shape
    if f['mat'] == 'wool' and min(h, w) > 2:                        # curls of wool: small rings, light above, shadow below
        g = seed('curl', f['id']); v = .66 + (np.kron(g.random((h // 2 + 1, w // 2 + 1)), np.ones((2, 2)))[:h, :w] - .5) * .20
        for k in range(max(1, w * h // 14)):
            a, b = int(g.integers(0, h - 1)), int(g.integers(0, w - 1)); v[a, b] += .18; v[a + 1, b + 1] -= .20; v[a, b + 1] += .06
        v[0, :] += .10; v[h - 1, :] -= .16
        k = np.clip(v + (light - .5) * .72, 0, .999) * len(R['wool']); out = R['wool'][k.astype(int)].copy()
    return out
L.paint = paint

SC = [1]
def b(bn, x, y, z, w, h, d, mat='wool', rot=(0, 0, 0), at=None):
    k = SC[0]; box(bn, x * k, y * k, z * k, w * k, h * k, d * k, mat, rot=rot, at=None if at is None else tuple(k * q for q in at))

def horns(h, y, z, s=1.0, mat='horn'):
    for x in (1, -1):
        b(h, x * 5.2 * s, y, z, 3 * s, 2.6 * s, 3 * s, mat); b(h, x * 6.8 * s, y - 2 * s, z - .4, 2.6 * s, 3 * s, 2.6 * s, mat)
        b(h, x * 6.6 * s, y - 4.6 * s, z + .6, 2.2 * s, 2.6 * s, 2.2 * s, mat); b(h, x * 5.6 * s, y - 5 * s, z + 2.6 * s, 1.8 * s, 1.8 * s, 2 * s, mat)

def head(h, y, z, closed=False, brow=False):
    """the sheep's pale face, its wool cap, round eyes, pink cheeks"""
    b(h, 0, y - 4, z, 7.6, 8.4, 5, 'face'); b(h, 0, y - 4, z + 2.6, 4.4, 3.6, 2, 'face'); b(h, 0, y - 1.6, z + 3.7, 2, 1.1, .5, 'pink')
    b(h, 0, y + 3.4, z - .6, 9, 3.4, 6); b(h, 0, y + 6.4, z - .8, 5.6, 1.6, 4)
    for s in (1, -1):
        b(h, s * 4.4, y - 4, z - 1, 1.6, 7.6, 3.4)
        if closed: b(h, s * 2.2, y + 1.0, z + 2.6, 2.4, .9, .5, 'ink')
        else: b(h, s * 2.2, y + .3, z + 2.55, 2.4, 2.4, .4, 'eyew'); b(h, s * 2.0, y + .5, z + 2.85, 1.2, 1.7, .4, 'ink')
        if brow: b(h, s * 2.3, y + 2.6, z + 2.8, 3, .9, .6, 'ink', rot=(0, 0, s * 20))
        b(h, s * 3.1, y - 1.4, z + 2.6, 1.5, 1.1, .4, 'pink')
        b(h, s * 5.6, y - .4, z - 1.4, 3.4, 1.8, 1.6, 'face', rot=(0, 0, -s * 22))
    b(h, 0, y - 2.8, z + 3.7, 2.4, .7, .4, 'ink')

def quad_sheep(name, closed=False, brow=False, cap=False, hs=1.0):
    model(name)
    body = bone('body', -1, 0, 9, 0)
    b(body, 0, 5, 0, 13, 9.5, 14); b(body, 0, 14.5, -.6, 9.6, 2, 10); b(body, 0, 3.8, -.5, 9, 1.4, 11)
    for s in (1, -1): b(body, s * 6.9, 6.6, -.6, 1.4, 6.6, 10.4)
    b(body, 0, 6.6, -7.6, 8.6, 6.6, 1.4); b(body, 0, 10, -9.2, 4, 4, 2.6)
    h = bone('head', body, 0, 12, 6)
    head(h, 15, 9, closed, brow); horns(h, 17.6, 8.6, hs)
    for i, (x, z) in enumerate(((4, 4.6), (-4, 4.6), (4, -4.6), (-4, -4.6))):
        lg = bone('leg%d' % i, body, x, 6, z)
        b(lg, x, 1.6, z, 3, 5, 3, 'face'); b(lg, x, 0, z, 3.4, 1.8, 3.6, 'horn')
    if cap:
        c = bone('cap', h, 0, 22, 8)
        b(c, 0, 21.2, 8, 9.6, 1.8, 6.6, 'rice'); b(c, 0, 23, 7.6, 7.6, 2.4, 5.4, 'blue'); b(c, .6, 25.2, 6, 5.4, 2.4, 4.4, 'rice'); b(c, 2.4, 26.6, 3.6, 4, 2.6, 3.6, 'blue'); b(c, 4.8, 26, 1.4, 2.8, 2.8, 2.8, 'rice'); b(c, 7, 22.6, 1.4, 3.8, 3.8, 3.8)

quad_sheep('cotton_sheep')
quad_sheep('cotton_sleeper', closed=True, cap=True)

# the lamb that carries you: a round ball of wool with great curled horns, head down to butt
model('cotton_lamb')
body = bone('body', -1, 0, 9, 0)
b(body, 0, 4.4, -1, 14, 12, 14); b(body, 0, 16.4, -1.4, 10, 2, 10); b(body, 0, 3, -1, 10, 1.4, 10)
for s in (1, -1): b(body, s * 7.4, 6.4, -1.4, 1.4, 8, 10)
b(body, 0, 6.4, -8.6, 9, 8, 1.4); b(body, 0, 11, -10.4, 4, 4, 2.6)
h = bone('head', body, 0, 12, 5)
head(h, 14, 8.6, False, True); horns(h, 17.4, 9, 1.55, 'lemon')
for i, (x, z) in enumerate(((4.6, 4), (-4.6, 4), (4.6, -5.4), (-4.6, -5.4))):
    lg = bone('leg%d' % i, body, x, 5.4, z)
    b(lg, x, 1.4, z, 3, 4.4, 3, 'face'); b(lg, x, 0, z, 3.4, 1.6, 3.6, 'horn')

# the giant sheep that punches (upper body on the wool it rose from)
model('cotton_boxer')
body = bone('body', -1, 0, 0, 0)
b(body, 0, 0, -.5, 13, 8, 10); b(body, 0, 6, 0, 19, 12, 12); b(body, 0, 18, -.5, 15, 3, 10); b(body, 0, 8, 6, 11, 8, 2)
for s in (1, -1): b(body, s * 10, 9, -.5, 2, 8, 9)
h = bone('head', body, 0, 19, 2)
head(h, 26, 4, False, True); horns(h, 29, 3.6, 1.35)
for n, s in (('A', 1), ('B', -1)):
    a = bone('arm' + n, body, s * 11, 16, 0)
    b(a, s * 13, 8, 0, 5.4, 10, 5.4); b(a, s * 12.4, 14, 0, 7.4, 6, 7.4)
    f = bone('fore' + n, a, s * 13, 9, 0)
    b(f, s * 13, 1, 0, 4.6, 9, 4.6, 'face'); b(f, s * 13, 7, 0, 7, 4, 7)
    b(f, s * 13, -9, 0, 11, 11, 11); b(f, s * 13, -10.4, .6, 9.4, 1.6, 9.4)
    for k in (-2.4, 0, 2.4): b(f, s * 13 + k, -10.9, .6, .7, .7, 8.6, 'face'); b(f, s * 13, -7.6, 0, 12.4, 7.4, 8); b(f, s * 13, -7.6, 0, 8, 7.4, 12.4); b(f, s * 7.2, -6, 3, 2.6, 4, 3.6, 'face')

# a fist of cotton: four fat knuckles and a thumb, the wrist trailing wool (+z forward)
model('cotton_fist')
f = bone('body', -1, 0, 0, 0)
b(f, 0, -6, -4, 15, 12, 10)
for i, x in enumerate((-5.7, -1.9, 1.9, 5.7)):
    b(f, x, -5.2, 6, 3.6, 10.4, 5 - .5 * (i == 0 or i == 3)); b(f, x, -1.4, 8.2, 2.6, 5, 1.6, 'face')
b(f, -9.4, -5, 1, 4.6, 6, 9, rot=(0, 0, -12)); b(f, -10, -4.4, 6.4, 4, 4.4, 4.4, 'face')
for x in (-5.7, -1.9, 1.9, 5.7): b(f, x, 5.4, 2.6, 3.1, 2.6, 4.4); b(f, x, 6.2, -1.6, 3.1, 1, 3.4, 'face')
b(f, 0, 6, -4, 10, 2, 8); b(f, 0, -8, -4, 10, 2, 8); b(f, 0, -5, -11, 11, 10, 4); b(f, 0, -3.6, -14.4, 8, 7.2, 3); b(f, 0, -2, -17, 4.6, 4, 2.4)
for s in (1, -1): b(f, s * 8, -4, -5, 2, 8, 8)

# the glutton: a great wolf head out of the torn sheep, upper and lower half (+z forward)
for half in ('up', 'lo'):
    model('cotton_wolf' + half)
    ruff = bone('body', -1, 0, 0, -5)
    for i in range(14):
        a = i / 14 * math.tau + .22; x, y = math.cos(a) * 15.6, math.sin(a) * 12.4 + 1.5; sz = 4.2 + (i * 5 % 3) * 1.1
        if (y > 0) != (half == 'up'): continue
        b(ruff, x, y - sz / 2, -8 + (i % 2) * 2.2, sz, sz, sz)
        b(ruff, x * 1.24, y * 1.2 - 2, -11, 2.4, 2.4, 2.4)
        b(ruff, x * .66, y * .9 - 1, -9.2, 2.6, 2.6, 3.6, 'wolf', rot=(0, 0, a * 57))
    if half == 'up':
        for s in (1, -1): b(ruff, s * 18, 9, -5, 4, 3.6, 4, 'horn'); b(ruff, s * 21, 6, -5.4, 3.6, 4.4, 3.6, 'horn'); b(ruff, s * 20.6, 2, -3.6, 3, 4, 3, 'horn'); b(ruff, s * 18.6, 1.4, -.8, 2.6, 2.6, 3.4, 'horn')
    if half == 'up':
        up = ruff
        b(up, 0, 2.6, -1, 23, 11, 14, 'wolf'); b(up, 0, 13, -2, 17, 3, 10, 'wolf'); b(up, 0, 2.6, 13, 15, 7.4, 16, 'wolf'); b(up, 0, 9.6, 9, 8, 2, 9, 'wolf')
        b(up, 0, 4.6, 21.4, 9, 6.4, 2.4, 'wolf'); b(up, 0, 7.4, 22.6, 6, 4, 2.6, 'ink'); b(up, 0, 1.4, 7, 13, 1.4, 26, 'maw')
        for s in (1, -1):
            b(up, s * 6.6, 8.2, 6.2, 6.6, 4.2, .8, 'ink'); b(up, s * 6.6, 8.8, 6.9, 5.2, 3, .6, 'yell'); b(up, s * 6.0, 9.0, 7.4, 1.2, 2.6, .5, 'ink')
            b(up, s * 6.6, 12, 6, 8, 2.4, 3, 'wolf', rot=(0, 0, s * 17))
            b(up, s * 9.4, 13, -4, 7, 7, 4, 'wolf', rot=(0, 0, -s * 14)); b(up, s * 10.6, 19, -4, 4.6, 5, 3, 'wolf', rot=(0, 0, -s * 20)); b(up, s * 11.6, 23.4, -4, 2.4, 3.4, 2, 'wolf', rot=(0, 0, -s * 24))
            b(up, s * 9.2, 14.4, -2, 3.4, 5.6, .8, 'maw', rot=(0, 0, -s * 16))
            b(up, s * 13, 2, -2, 4, 8, 9, 'wolf'); b(up, s * 15.6, 0, -3, 3, 5, 6, 'wolf')
            b(up, s * 6.2, -4.6, 19.2, 3, 7.4, 3, 'tooth'); b(up, s * 6.2, -6.4, 19.6, 1.6, 2, 1.6, 'tooth')
            for k, z in enumerate((14.6, 10.6, 6.8, 3)): b(up, s * 6.6, -1.8 + (k % 2) * .7, z, 2.2, 4 - (k % 2) * .9, 2.4, 'tooth')
        for x in (-3.4, 0, 3.4): b(up, x, -.8, 20.4, 2.4, 3, 2.2, 'tooth')
    else:
        lo = ruff
        b(lo, 0, -8.4, -1, 21, 6.4, 13, 'wolf'); b(lo, 0, -8, 12, 14, 5.6, 17, 'wolf'); b(lo, 0, -9.6, 13, 9, 2, 12, 'wolf'); b(lo, 0, -2.6, 8, 12.4, 1.4, 24, 'maw')
        b(lo, 0, -1.6, 9, 6.4, 1.4, 18, 'pink'); b(lo, 0, -1.2, 18.6, 4.4, 1.2, 3, 'pink')
        for s in (1, -1):
            b(lo, s * 5.8, -2.4, 18.4, 2.8, 6.4, 2.8, 'tooth'); b(lo, s * 5.8, 3.8, 18.8, 1.5, 1.8, 1.5, 'tooth')
            for k, z in enumerate((13, 9, 5, 1.4)): b(lo, s * 6.2, -2.4, z, 2.2, 3.4 - (k % 2) * .8, 2.4, 'tooth')
            b(lo, s * 11.6, -7, -3, 3, 5, 8, 'wolf')
        for x in (-2.6, 2.6): b(lo, x, -2.4, 19.6, 2.2, 2.6, 2.2, 'tooth')

# two rows of teeth that chomp: a U of gum and fangs, the upper and the lower
model('cotton_jaws')
root = bone('root', -1, 0, 0, 0)
for n, s in (('top', 1), ('bottom', -1)):
    j = bone(n, root, 0, 0, -12)
    pts = [(-12, -9), (-12, -3), (-11, 3), (-8.4, 8), (-4, 11), (0, 12), (4, 11), (8.4, 8), (11, 3), (12, -3), (12, -9)]
    for i, (x, z) in enumerate(pts):
        big = i in (3, 7)
        b(j, x, s * 7 - 1.6, z, 5.4, 3.2, 5.6, 'maw')
        hh = 7.4 if big else 4.6
        y = s * 7 - 1.6 - hh if s > 0 else s * 7 + 1.6
        b(j, x, y, z, 3.2, hh, 3.2, 'tooth'); b(j, x, y - 1.8 if s > 0 else y + hh, z, 1.6, 1.8, 1.6, 'tooth')

# the banquet's fork and knife, their length along y, the working end up
model('cotton_fork')
r = bone('body', -1, 0, 0, 0)
b(r, 0, -18, 0, 3, 18, 2.2, 'silver'); b(r, 0, -21, 0, 4.4, 4, 3, 'lilac'); b(r, 0, 0, 0, 2, 3, 1.8, 'silver'); b(r, 0, 3, 0, 11, 3, 1.8, 'silver')
for x in (-4.5, -1.5, 1.5, 4.5): b(r, x, 6, 0, 2, 11, 1.4, 'silver'); b(r, x, 17, 0, 1, 2, 1, 'silver')
model('cotton_knife')
r = bone('body', -1, 0, 0, 0)
b(r, 0, -19, 0, 3.4, 17, 2.6, 'lilac'); b(r, 0, -2, 0, 4.6, 2.4, 3, 'silver'); b(r, .6, .4, 0, 5, 14, 1.2, 'silver'); b(r, 0, 14.4, 0, 3.8, 3, 1.2, 'silver'); b(r, -.8, 17.4, 0, 2.2, 2.4, 1.2, 'silver')

# ---- small things, each round its own middle
def one(n): model(n); return bone('body', -1, 0, 0, 0)

r = one('cotton_tuft')
b(r, 0, -4, 0, 8, 8, 8); b(r, 0, 4, 0, 5, 1.6, 5); b(r, 0, -5.6, 0, 5, 1.6, 5)
for s in (1, -1): b(r, s * 4.7, -2.4, 0, 1.6, 5, 5); b(r, 0, -2.4, s * 4.7, 5, 5, 1.6)
r = one('cotton_roast')
b(r, -1.6, -5, 0, 11, 10, 9, 'meat'); b(r, -7.6, -3.4, 0, 2, 6.8, 6.4, 'meat'); b(r, 4.6, -3.4, 0, 2.4, 6.8, 6.4, 'meat'); b(r, 8.4, -1.3, 0, 6, 2.6, 2.6, 'bone'); b(r, 11.8, .2, 0, 2.6, 2.6, 2.6, 'bone'); b(r, 11.8, -2.8, 0, 2.6, 2.6, 2.6, 'bone')
r = one('cotton_bread')
b(r, 0, -4, 0, 15, 6, 9, 'crust'); b(r, 0, 2, 0, 13, 2.6, 7.6, 'crust')
for x in (-4, 0, 4): b(r, x, 4.4, 0, 1.6, .6, 7, 'page', rot=(0, 30, 0))
r = one('cotton_soup')
b(r, 0, -5, 0, 8, 2, 8, 'wood'); b(r, 0, -3, 0, 12, 4, 12, 'red'); b(r, 0, 1, 0, 14, 2, 14, 'rice'); b(r, 0, 3, 0, 11, .6, 11, 'soup')
for x, z, m in ((-2, 2, 'green'), (3, -1, 'meat'), (-1, -3, 'lemon'), (2, 3, 'rice')): b(r, x, 3.6, z, 2.4, 1.2, 2.4, m)
r = one('cotton_rice')
b(r, 0, -6, 0, 13, 5, 5.6, 'rice'); b(r, 0, -1, 0, 10, 3.4, 5.2, 'rice'); b(r, 0, 2.4, 0, 6.6, 2.8, 4.8, 'rice'); b(r, 0, 5.2, 0, 3.4, 1.8, 4.4, 'rice'); b(r, 0, -6.4, 0, 6, 6.4, 6.4, 'nori')
r = one('cotton_heart')
for y, xs in ((3, (-4, -2, 2, 4)), (1, (-5, -3, -1, 1, 3, 5)), (-1, (-4, -2, 0, 2, 4)), (-3, (-2, 0, 2)), (-5, (0,))):
    for x in xs: b(r, x, y, 0, 2, 2, 3, 'red' if (x, y) != (-4, 3) else 'pink')
for n, m in (('cotton_candy', 'candy'), ('cotton_candyb', 'sky')):
    r = one(n)
    b(r, 0, -18, 0, 2, 17, 2, 'page'); b(r, 0, -2, 0, 12, 11, 12, m); b(r, 0, 9, 0, 8, 4, 8, m); b(r, 0, -4, 0, 8, 2, 8, m)
    for s in (1, -1): b(r, s * 7, 0, 0, 3, 7, 8, m); b(r, 0, 0, s * 7, 8, 7, 3, m)
    b(r, 3.4, 9.4, 3.4, 4.4, 4.4, 4.4, m); b(r, -4, 6.4, -4, 4, 4, 4, m); b(r, -5, -1.4, 5, 3.6, 3.6, 3.6, 'rice')
r = one('cotton_zed')
b(r, 0, 4, 0, 11, 3, 3, 'lilac'); b(r, 0, -7, 0, 11, 3, 3, 'lilac')
for k in range(4): b(r, -3 + 2 * k, -4 + 2 * k, 0, 3.4, 2.2, 2.8, 'lilac')
r = one('cotton_yarn')
b(r, 0, -5, 0, 10, 10, 10); b(r, 0, 5, 0, 6, 1.6, 6); b(r, 0, -6.6, 0, 6, 1.6, 6)
for s in (1, -1): b(r, s * 5.6, -3, 0, 1.6, 6, 6); b(r, 0, -3, s * 5.6, 6, 6, 1.6)
for k in (-3, 2.4): b(r, k, -5.4, 0, 1.2, 10.8, 10.8, 'candy', rot=(0, 0, 24))
b(r, 0, -.6, 0, 11.4, 1.2, 10.8, 'sky', rot=(20, 0, -14)); b(r, 0, -.6, 0, 10.8, 1.2, 11.4, 'candy', rot=(-42, 0, 10))
r = one('cotton_boll')
b(r, 0, -12, 0, 1.4, 10, 1.4, 'wood'); b(r, 2.6, -8, 0, 4, 1, 2.6, 'green', rot=(0, 0, 25)); b(r, -2.6, -10, 0, 4, 1, 2.6, 'green', rot=(0, 0, -25))
b(r, 0, -2.4, 0, 5.4, 1.4, 5.4, 'wood'); b(r, 0, -1, 0, 6.4, 6, 6.4); b(r, 0, 5, 0, 4, 1.6, 4)
for s in (1, -1): b(r, s * 4, 0, 0, 2.6, 4, 4.4); b(r, 0, 0, s * 4, 4.4, 4, 2.6); b(r, s * 3.4, -2.6, 0, 1.2, 4, 2, 'wood', rot=(0, 0, s * -30))
r = one('cotton_cloudlet')
b(r, 0, -4, 0, 18, 8, 10, 'rice'); b(r, -3, 4, 0, 10, 4, 8, 'rice'); b(r, 5.6, 3, 0, 6, 3, 7, 'rice'); b(r, -10, -3, 0, 3, 5, 7, 'rice'); b(r, 10, -3, 0, 3, 5, 7, 'rice'); b(r, 0, -5.6, 0, 13, 1.6, 8, 'sky')
for s in (1, -1): b(r, s * 3.6, -.6, 5.1, 2, 3, .6, 'ink'); b(r, s * 6.4, -2.6, 5.1, 2.4, 1.4, .5, 'pink')
b(r, 0, -2.4, 5.1, 2.6, 1, .5, 'ink')
r = one('cotton_moon')
for y, x0, w in ((10, 0, 6), (7, -4, 8), (4, -6, 7), (1, -7, 7), (-2, -7, 7), (-5, -6, 7), (-8, -4, 9), (-11, 0, 7)):
    b(r, x0 + w / 2, y, 0, w, 3, 4, 'lemon')
b(r, -3.6, -1, 2.2, 3, .9, .5, 'ink'); b(r, -3, -4, 2.2, 1.6, 1, .5, 'pink')
r = one('cotton_page')
for s in (1, -1):
    b(r, s * 9, -12, 0, 17, 24, 1, 'page'); b(r, s * 9.6, -13.4, -1, 19, 27, 1, 'lilac')
    for k in range(6): b(r, s * 9, 7.6 - 3.6 * k, .7, 12 - (k * 7 % 4), 1.1, .5, 'horn')
b(r, 0, -13.4, -.8, 2.4, 27, 2.4, 'horn')
r = one('cotton_quilt')
cols = ('red', 'orange', 'lemon', 'page', 'pink', 'orange', 'red', 'page')
for i in range(3):
    for j in range(4):
        x, y = (i - 1) * 6, (j - 1.5) * 6
        b(r, x, y - 2.8, 0, 5.6, 5.6, 1.4 + ((i + j) % 2) * .4, cols[(i * 3 + j * 5) % 8])
b(r, 0, -13.6, 0, 19.6, 1.8, 2.4); b(r, 0, 11.8, 0, 19.6, 1.8, 2.4)
for s in (1, -1): b(r, s * 9.7, -12, 0, 1.6, 24, 2.2)

# the sleeping giant under you: her head with folded hooves, built at twice the pixels
r = one('cotton_bighead'); SC[0] = 2
head(r, 8, 0, True); horns(r, 10.6, -.4, 1.2); b(r, 0, -1, -5, 9, 10, 4); b(r, 0, 10, -5, 7, 3, 5)
for s in (1, -1): b(r, s * 4.2, -2, 2.4, 4, 3.4, 5, 'face'); b(r, s * 4.2, -2, 5.4, 4.2, 3.6, 1.4, 'horn'); b(r, s * 5.2, -1, -3, 4, 8, 4)
SC[0] = 1
r = one('cotton_peek')
head(r, 8, 0); horns(r, 10.6, -.4, 1.0)
for s in (1, -1): b(r, s * 6, -.6, 2.6, 3, 3.4, 3, 'face'); b(r, s * 6, -1.8, 3.4, 3.2, 1.4, 3, 'horn')
r = one('cotton_patch')
for x, y, z, w, h, d in ((0, 0, 0, 16, 7, 14), (-9, 0, 3, 9, 5, 9), (9, 0, -2, 9, 5.6, 10), (2, 0, 9, 11, 4, 8), (-3, 0, -9, 10, 4.4, 8), (-2, 7, -1, 9, 3, 9), (5, 6.4, 3, 6, 2.6, 6), (-10, 0, -6, 6, 3.4, 6), (10, 0, 7, 6, 3, 6)):
    b(r, x, y, z, w, h, d)
finish(sys.argv[1], 'magic_kit_draft', 512)
