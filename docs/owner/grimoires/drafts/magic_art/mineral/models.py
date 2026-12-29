"""Mineral Magic figures (ore doll, mineral titan, colossal fist, Laevateinn, harpe knife, geode) and the tiles of raw minerals in the last two rows of the sheet. Own designs, blocky.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
import numpy as np
from PIL import Image
L.K = 1.0                                      # texture pixels a unit: coarse, as Minecraft is

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
RAMPS = {'azure': '0C1E5C 16358E 2455C4 3C82E8 78B8FF D4EEFF', 'teal': '05342C 0A5C46 128862 25B482 6CE0AC D0FFE8', 'violet': '26084A 40147A 6426A8 8E46D4 BC82F0 EED8FF',
         'amber': '5A2604 8E4606 C4700C EE9E1C FFCC4C FFF2B8', 'rose': '4C0A28 7C1644 AE2A62 DC4C86 F88CB4 FFDCE8', 'brass': '3C2C08 66501A 92762C BEA246 E4CC70 FFF4B8',
         'ore': '18161E 28242E 383442 4C4856 646070 847E90'}
for n, s in RAMPS.items(): R[n] = ramp(s)
GEMS = ('azure', 'teal', 'violet', 'amber', 'rose', 'brass')

old = L.paint
def paint(f, light):
    """facets of a crystal; dark host rock with veins and specks of mineral"""
    art = f['art']
    if art not in ('facet', 'host'): return old(f, light)
    h, w = light.shape; g = seed(f['id']); y, x = np.mgrid[0:h, 0:w]; up = h - 1 - y
    if art == 'facet':
        d = (x * 1.0 / max(1, w) + y * .55 / max(1, h)) * 2.6 + g.random() * 3
        v = np.array([.62, .38, .50, .74, .44])[(d.astype(int)) % 5] + .10 * (np.abs(d - np.round(d)) < .10) + (g.random((h, w)) - .5) * .06
        v += .30 * (x == 0) + .22 * (y == 0) - .22 * (x == w - 1) - .18 * (up == 0)
        if w > 3 and h > 3: v[g.integers(1, h - 1), g.integers(1, max(2, w // 2))] = 1.2
        push = .65
    else:
        n = noise(g, h, w, 4); v = .46 + (n - .5) * .55 + (g.random((h, w)) - .5) * .12 + .14 * (y == 0) - .14 * (up == 0); push = .9
    ramp_ = R[f['mat']]; k = np.clip(v + (light - .55) * push, 0, .999) * len(ramp_); out = ramp_[k.astype(int)].copy()
    if art == 'host' and min(w, h) > 2:
        for i in range(max(1, w * h // 26)):
            a, b = int(g.integers(0, h - 1)), int(g.integers(0, w - 1)); c = R[GEMS[int(g.integers(0, 5))]]; q = light[a, b]
            out[a, b] = c[4] * (.55 + .6 * q); out[a, b + 1] = c[3] * (.55 + .6 * q); out[a + 1, b] = c[2] * (.6 + .5 * q)
    return np.clip(out, 0, 255)
L.paint = paint

def gem(b, x, y, z, w, h, d, mat, rot=(0, 0, 0), at=None): box(b, x, y, z, w, h, d, mat, rot=rot, at=at, art='facet')
def rock(b, x, y, z, w, h, d, rot=(0, 0, 0), at=None): box(b, x, y, z, w, h, d, 'ore', rot=rot, at=at, art='host')
def spur(b, x, y, z, w, l, mat, rot=(0, 0, 0)):
    """a raw crystal: a shaft turned on its own axis with a narrower point, leaning as rot says, rooted at x y z"""
    p = V((x, y, z)); m = Euler([math.radians(r) for r in rot]).to_matrix()
    for off, ln, k in ((0, l * .76, 1), (l * .76, l * .24, .52)):
        gem(b, x, y + off, z, w * k, ln, w * k, mat, rot=rot, at=(x, y, z))
def cluster(b, x, y, z, s, lean=0, roll=0, k=0):
    """three crystals of different colours from one foot"""
    for i, (dx, dz, l, r, q) in enumerate(((0, 0, 1.0, 0, 0), (.45, .15, .68, -28, 1), (-.4, -.2, .58, 30, 2))):
        spur(b, x + dx * s * .5, y, z + dz * s * .5, s * (.38 - i * .05), s * l, GEMS[(k + q * 2) % 5], rot=(lean + i * 6 - 6, 0, roll + r))

# ---------------------------------------------------------------- the ore doll, a body in the caster's image (feet at y 0, 32 tall)
model('mineral_talos')
root = bone('body', -1, 0, 12, 0)
gem(root, 0, 12, 0, 8, 6, 4, 'teal'); gem(root, 0, 18, 0, 8, 6, 4, 'azure'); gem(root, 0, 17, 2.1, 3.4, 3.4, .8, 'amber', rot=(0, 0, 45))
rock(root, 0, 11.6, 0, 8.6, 2.2, 4.6)
h = bone('head', root, 0, 24, 0)
rock(h, 0, 24, 0, 8, 8, 8)
for s in (1, -1): gem(h, s * 2, 27, 4.1, 2.2, 1.4, .5, 'amber')
gem(h, 0, 25, 4.1, 3, .8, .4, 'ore')
spur(h, 2, 31.4, -1, 2.4, 6, 'violet', rot=(-8, 0, -16)); spur(h, -1.4, 31.4, -1, 1.8, 4, 'teal', rot=(-4, 0, 24))
for s, a in ((1, 'armR'), (-1, 'armL')):
    u = bone(a, root, s * 4.5, 23, 0)
    gem(u, s * 6.2, 18, 0, 3.8, 6, 3.8, 'violet' if s > 0 else 'rose'); rock(u, s * 6.2, 12, 0, 3.6, 6, 3.6); gem(u, s * 6.2, 11, 0, 4.6, 4.4, 4.6, 'amber' if s > 0 else 'brass')
    spur(u, s * 6.4, 23.4, 0, 2.6, 6 if s > 0 else 4, 'azure' if s > 0 else 'amber', rot=(0, 0, -s * 30))
for s, a in ((1, 'legR'), (-1, 'legL')):
    u = bone(a, root, s * 2, 12, 0)
    rock(u, s * 2.1, 6, 0, 3.9, 6, 3.9); gem(u, s * 2.1, 0, 0, 3.8, 6, 3.8, 'violet' if s > 0 else 'teal'); gem(u, s * 2.1, 0, .5, 4.3, 3, 5.0, 'amber' if s > 0 else 'brass')

# ---------------------------------------------------------------- the Heavy Armored Titan: a suit of ore round a man (feet at y 0, about 88 tall, he stands between its legs)
model('mineral_titan')
root = bone('body', -1, 0, 40, 0)
for s, a in ((1, 'legR'), (-1, 'legL')):
    g = bone(a, root, s * 19, 40, 0)
    rock(g, s * 21, 0, 3, 14, 7, 20); gem(g, s * 21, 0, 13.5, 14.6, 4, 3, 'brass')
    rock(g, s * 21, 7, 0, 10, 15, 11); gem(g, s * 21, 9, 6, 7, 11, 2.4, 'azure')
    rock(g, s * 20.5, 21, 1, 13, 6, 14); gem(g, s * 20.5, 8, -6.4, 7, 12, 2.4, 'amber' if s > 0 else 'azure'); gem(g, s * 20.5, 21.5, 8.5, 5.5, 5.5, 3, 'amber', rot=(0, 0, 45))
    rock(g, s * 19.5, 26, 0, 12, 15, 13); gem(g, s * 19.5, 28, -7, 8, 11, 2.4, 'violet' if s > 0 else 'teal'); spur(g, s * 26, 26, 0, 5, 12, 'teal', rot=(0, 0, s * -28))
rock(root, 0, 40, -3, 50, 8, 14); gem(root, 0, 40.4, 4.4, 9, 7, 2, 'amber')
for s in (1, -1):
    for k in range(2): gem(root, s * (10 + k * 8), 33, -10.6, 6.4, 11, 2.4, GEMS[(k + 2 + (s > 0)) % 5], rot=(6, 0, s * 3))
    for k in range(3): gem(root, s * (9 + k * 6.4), 33 - (2 - k) * 2.4, 3.6, 5.4, 9 + (2 - k) * 2.4, 2, GEMS[(k + (s > 0)) % 5], rot=(-6, 0, s * 3))
t = bone('torso', root, 0, 48, -3)
rock(t, 0, 48, -3, 30, 8, 18); rock(t, 0, 55, -3, 44, 17, 25); rock(t, 0, 71, -4, 34, 6, 19)
for s in (1, -1):
    gem(t, s * 10, 57, -16, 16, 13, 3, 'teal' if s > 0 else 'rose', rot=(6, -s * 10, s * 6)); gem(t, s * 8, 49, -13, 10, 8, 3, 'amber', rot=(0, 0, -s * 8))
gem(t, 0, 63, -16.6, 8, 8, 3, 'azure', rot=(0, 0, 45))
for s in (1, -1):
    gem(t, s * 11, 58, 7, 18, 12, 3, 'azure' if s > 0 else 'violet', rot=(-5, s * 12, s * 7))
    gem(t, s * 9, 50, 4.6, 11, 6, 2.4, 'teal', rot=(0, s * 8, s * -6))
gem(t, 0, 62, 8.6, 9, 9, 3, 'amber', rot=(0, 0, 45))
for k, (x, z, s, a, c) in enumerate(((0, -11, 17, 0, 2), (11, -10, 13, -24, 0), (-11, -10, 13, 24, 1), (5, -13, 9, -12, 3))):
    cluster(t, x, 70, z, s, -26, a, c)
for s, a, f, q in ((1, 'armR', 'foreR', 0), (-1, 'armL', 'foreL', 2)):
    u = bone(a, t, s * 24, 68, -3)
    rock(u, s * 30, 62, -3, 17, 13, 20, rot=(0, 0, s * -10)); gem(u, s * 31, 74, -3, 14, 4, 17, 'brass', rot=(0, 0, s * -14))
    cluster(u, s * 33, 76, -5, 20, -8, -s * 30, q); spur(u, s * 28, 76, 2, 4, 11, GEMS[q + 1], rot=(12, 0, -s * 8))
    rock(u, s * 33, 48, -2, 10, 17, 11)
    e = bone(f, u, s * 33, 48, -2)
    rock(e, s * 35, 32, -1, 14, 17, 15); gem(e, s * 41, 34, -1, 3, 14, 9, GEMS[q], rot=(0, 0, s * -8))
    rock(e, s * 35, 17, 1, 17, 15, 17)
    for k in range(3): gem(e, s * 35 + (k - 1) * 5.4, 16, 9.6, 4.6, 8, 3, GEMS[(k + q) % 5], rot=(-10, 0, 0)); spur(e, s * 35 + (k - 1) * 5.4, 27, 9, 3.6, 8, 'brass', rot=(70, 0, 0))
h = bone('head', t, 0, 76, -2)
rock(h, 0, 74, -1, 15, 13, 13); gem(h, 0, 84, 0, 17, 4, 15, 'violet'); rock(h, 0, 74, 5.4, 11, 5, 3)
for s in (1, -1):
    gem(h, s * 3.6, 80.6, 5.8, 4.4, 2, 1, 'amber', rot=(0, 0, s * 12)); spur(h, s * 7.6, 82, 0, 4.4, 13, 'teal', rot=(-12, 0, -s * 42))
spur(h, 0, 87, -2, 5, 14, 'azure', rot=(-24, 0, 0))

# ---------------------------------------------------------------- the colossal fist, knuckles to +z, its middle at 0; about 48 wide
model('mineral_fist')
b = bone('body', -1, 0, 0, 0)
rock(b, 0, -20, -4, 44, 40, 28)
rock(b, 0, -15, -34, 30, 30, 34); gem(b, 0, -17, -24, 35, 34, 6, 'brass'); gem(b, 0, -13, -40, 33, 26, 5, 'azure')
gem(b, 0, -10, -52, 20, 20, 3, 'violet'); gem(b, 0, -5, -54, 10, 10, 2.4, 'amber', rot=(0, 0, 45))
for k in range(5): a = k * 1.2566 + .3; spur(b, math.cos(a) * 13, math.sin(a) * 13 - 1, -46, 6, 15, GEMS[k], rot=(-70, 0, math.degrees(a) - 90))
for k in range(4):
    x = -16.5 + k * 11; c = GEMS[k]
    rock(b, x, 2, 9, 10, 18, 16); rock(b, x, -18, 12, 10, 19, 11); gem(b, x, 3, 17.4, 8.6, 15, 3, c)
    rock(b, x, -21, 3, 9.6, 9, 12)
    spur(b, x, 10, 17, 7, 17 - abs(k - 1.5) * 3, c, rot=(78, 0, (k - 1.5) * -10)); spur(b, x + 1, 19, 6, 6, 12 - abs(k - 1.5) * 2, GEMS[(k + 2) % 5], rot=(40, 0, (k - 1.5) * -14))
rock(b, -25, -12, 6, 11, 16, 16, rot=(0, -20, 8)); rock(b, -18, -16, 18, 18, 12, 9, rot=(0, 12, 0)); gem(b, -18, -14, 22.5, 14, 8, 2.6, 'rose', rot=(0, 12, 0))
for k, (x, y, z, s, lean, roll) in enumerate(((10, 19, -6, 19, -30, -20), (-9, 19, -10, 15, -36, 22), (21, 6, -10, 13, -20, -74), (-21, 8, -12, 11, -24, 70), (0, 14, -30, 16, -52, 0), (13, 10, -42, 11, -58, -28))):
    cluster(b, x, y, z, s, lean, roll, k)

# ---------------------------------------------------------------- Laevateinn: a greatsword of ore, hilt at 0, blade to +z (about 100 long, its flat up)
model('mineral_blade')
b = bone('body', -1, 0, 0, 0)
def along(z0, ln, w, th, mat, art, x=0, yaw=0): box(b, x, -th / 2, z0 + ln / 2, w, th, ln, mat, rot=(0, yaw, 0), art=art)
along(-15, 15, 3.4, 3.4, 'ore', 'host'); gem(b, 0, -3.4, -17, 6.8, 6.8, 6.8, 'amber', rot=(0, 45, 0))
for s in (1, -1):
    gem(b, s * 8, -3, 1.5, 12, 6, 5, 'violet', rot=(0, s * -16, 0)); gem(b, s * 15, -2, 4.4, 7, 4, 3.4, 'rose', rot=(0, s * -34, 0))
rock(b, 0, -4, 2, 9, 8, 7); gem(b, 0, 3.6, 2, 4, 1.4, 4, 'teal', rot=(0, 45, 0))
along(4, 70, 6, 4.4, 'ore', 'host')
for k in range(5):
    z = 6 + k * 14; w = 6.4 - k * .25
    for s in (1, -1): along(z + (s > 0) * 3, 13, w, 2.6, ('azure', 'azure', 'teal', 'teal', 'violet')[k], 'facet', x=s * 5.6, yaw=s * 4)
    gem(b, 0, 1.8, z + 7, 3.4, 1.4, 6, ('amber', 'rose', 'amber', 'rose', 'amber')[k], rot=(0, 45, 0))
along(74, 10, 12, 3.4, 'violet', 'facet'); along(83, 9, 8, 2.8, 'violet', 'facet'); along(91, 7, 4, 2.2, 'violet', 'facet'); along(97, 4, 1.8, 1.6, 'violet', 'facet')

# ---------------------------------------------------------------- the harpe: a hooked knife of ore, tip to +z, its flat up
for i, (nm, c, c2) in enumerate((('mineral_harpea', 'azure', 'teal'), ('mineral_harpeb', 'violet', 'rose'), ('mineral_harpec', 'amber', 'brass'))):
    model(nm)
    b = bone('body', -1, 0, 0, 0)
    box(b, 0, -1.2, -8, 2.2, 2.4, 7, 'ore', art='host'); gem(b, 0, -1.8, -4.4, 7, 3.6, 2, c2)
    gem(b, 0, -.9, 1.5, 3.6, 1.8, 10, c); gem(b, -1.2, -.9, 9, 3.4, 1.8, 7, c, rot=(0, -20, 0)); gem(b, -3.6, -.9, 13.4, 3.0, 1.6, 5, c2, rot=(0, -52, 0)); gem(b, -6.6, -.8, 14, 4.6, 1.4, 1.8, c2, rot=(0, 24, 0))
    gem(b, 2.2, -.5, 4, 1.6, 1, 11, c2)

# ---------------------------------------------------------------- the geode: two halves of rock, crystals in their hollow, the split in the plane x 0
model('mineral_geode')
root = bone('body', -1, 0, 0, 0)
for s, nm in ((1, 'a'), (-1, 'b')):
    g = bone(nm, root, 0, -9, 0)
    rock(g, s * 5, -8, 0, 9.6, 16, 16); rock(g, s * 11.6, -5.5, 0, 4, 11, 11); rock(g, s * 5, 7.6, 0, 8, 3.4, 11); rock(g, s * 5, -11, 0, 8, 3.4, 11)
    rock(g, s * 5, -5.5, 8.6, 8, 11, 3); rock(g, s * 5, -5.5, -8.6, 8, 11, 3)
    for k in range(7):
        a = k * .9; y, z = (math.cos(a) * 4.6, math.sin(a) * 4.6) if k else (0, 0)
        spur(g, s * .6, y, z, 4.4 if k else 5.6, 6 if k else 8, GEMS[(2, 4, 0)[k % 3]], rot=(0, 0, s * 90))

finish(sys.argv[1], 'magic_kit_draft', 512)

# ---------------------------------------------------------------- tiles of raw mineral, 16 x 16 pixels each, in the last two rows of the sheet
def tile(i, gemname):
    g = np.random.default_rng(100 + i); y, x = np.mgrid[0:16, 0:16]
    if i < 6 or i == 14:
        ramp_ = R[gemname] if i < 6 else ramp('6A7C9C 93A9C8 B8CEE4 D8E8F6 F0F8FF FFFFFF')
        d = (x + y * .45) / 4.2 + g.random((16, 16)) * .25
        v = np.array([.66, .42, .56, .78, .48])[d.astype(int) % 5] + .16 * (np.abs(d - np.floor(d)) < .14)
        v = v + .34 * (x == 0) + .18 * (x == 1) - .26 * (x == 15) - .12 * (x == 14) + .24 * (y == 0) - .20 * (y == 15)
        for a, b in ((3, 4), (10, 9)): v[a, b] = v[a + 1, b] = v[a, b + 1] = 1.2
    else:
        ramp_ = R['ore']; n = np.kron(g.random((8, 8)), np.ones((2, 2))); v = .50 + (n - .5) * .5 + (g.random((16, 16)) - .5) * .18 + .14 * (y == 0) + .1 * (x == 0) - .16 * (y == 15) - .12 * (x == 15)
    out = ramp_[(np.clip(v, 0, .999) * len(ramp_)).astype(int)].copy()
    if i == 7 or i >= 8 and i < 14:
        for k, (a, b) in enumerate(((2, 3), (3, 10), (8, 6), (9, 12), (12, 2), (12, 9))):
            c = R[GEMS[(k if i == 7 else i - 8) % 6]]
            for da, db, q in ((0, 0, 5), (0, 1, 4), (1, 0, 3), (1, 1, 3), (0, 2, 3), (-1, 1, 4), (1, 2, 2), (2, 1, 1)): out[(a + da) % 16, (b + db) % 16] = c[q]
    a = g.integers(236, 256, (16, 16))
    return np.dstack([out, a]).astype(np.uint8)
im = np.array(Image.open(sys.argv[1] + '/magic_kit_draft.png'))
assert im[384:].max() == 0, 'figures run into the tiles'
for i in range(16):
    t = np.kron(tile(i, GEMS[i] if i < 6 else None), np.ones((4, 4, 1), np.uint8)); u, v = i % 8 * 64, 384 + i // 8 * 64
    im[v:v + 64, u:u + 64] = t
Image.fromarray(im).save(sys.argv[1] + '/magic_kit_draft.png', optimize=True)


# ---- follow-up: the sheet built above is then pulled into one blue-teal family (run on tex/magic_kit_draft.png)
def one_family(path="tex/magic_kit_draft.png"):
    # mineral: the earlier draft's sheet (figure paint and tiles) pulled into one family, blue-teal crystal on dull ore
    import numpy as np
    from PIL import Image
    a = np.array(Image.open(path).convert('RGBA')); h = np.array(Image.fromarray(a[..., :3]).convert('HSV')).astype(float)
    hue, sat = h[..., 0] / 255, h[..., 1] / 255
    new = 0.47 + 0.15 * ((hue + 0.35) % 1)                       # every mineral lands between teal and blue
    h[..., 0] = np.where(sat > 0.25, new, 0.58) * 255
    h[..., 1] = np.where(sat > 0.25, np.minimum(sat, 0.78), sat * 0.8) * 255
    rgb = np.array(Image.fromarray(h.astype(np.uint8), 'HSV').convert('RGB'))
    Image.fromarray(np.dstack([rgb, a[..., 3]])).save(path, optimize=True)
