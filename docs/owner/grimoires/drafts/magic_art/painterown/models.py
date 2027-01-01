"""Blocky figures of the Painting drawings (Rill's own pages), built and baked in Blender through spell_lib. Run: python -W ignore models.py out"""
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
import spell_lib as S
from spell_lib import *
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['white'] = ramp('8E8E9C ACACBA CACAD4 E2E2EA F4F4F8 FFFFFF')
R['dim'] = ramp('1A1A22 2A2A36 3C3C4A 4E4E5E 60606E')
R['ink'] = ramp('04040E 0A0A26 14164A 222A78 3A52B8')
R['iron'] = ramp('3E424C 646A76 8C929E B4BAC4 DCE0E8 FAFCFF')
R['wood'] = ramp('2E1A0A 4E2E12 74481E 9C6830 C69048')
R['gilt'] = ramp('5A3208 8E5A0E C28C1C ECBC34 FFE272 FFF8C8')
R['heart'] = ramp('8A5A06 C8900E F2C41C FFE250 FFF6A8')
R['linen'] = ramp('B8AC90 D2C8AE E6DEC8 F4EEDC FCF8EC')
R['sign'] = ramp('8A5A08 C48E10 F0BC1C FFD83C FFEC80')

# ---------------------------------------------------------------- what spell_lib does not paint: thick brush marks, and pictures on canvas
SCENE = {}
def scene(u, v):
    """the picture on the screen: u 0..1 across all three panels, v 0..1 from the top"""
    sky = np.array([(70, 150, 235), (140, 205, 250), (235, 245, 255)], float)[np.clip((v * 4.2).astype(int), 0, 2)]
    out = sky.copy()
    def put(where, c): out[where] = c
    put((u - .5) ** 2 * 6 + (v - .28) ** 2 < .022, (232, 62, 40)); put((u - .5) ** 2 * 6 + (v - .28) ** 2 < .011, (255, 150, 60))
    for cx, cy, r in ((.14, .18, .05), (.20, .16, .07), (.27, .19, .045), (.78, .13, .06), (.85, .15, .045)): put(((u - cx) * 1.0) ** 2 + ((v - cy) * .55) ** 2 < (r * .8) ** 2, (255, 255, 255))
    h1 = .56 - .16 * np.exp(-((u - .22) / .17) ** 2) - .24 * np.exp(-((u - .80) / .15) ** 2) + .02 * np.sin(u * 40)
    put(v > h1, (84, 74, 190)); put((v > h1) & (v < h1 + .05), (250, 250, 255))
    h2 = .70 - .10 * np.sin(u * 7.5 + 1); put(v > h2, (46, 170, 96)); put((v > h2) & (v < h2 + .035), (150, 232, 110))
    h3 = .84 + .06 * np.sin(u * 12); put(v > h3, (30, 120, 70))
    for k in range(46):
        g = seed('bloom', k); cx, cy = g.random(), .80 + g.random() * .18
        put(((u - cx) * 1.5) ** 2 + (v - cy) ** 2 < .00045, [(255, 92, 150), (255, 214, 50), (255, 255, 255), (240, 70, 60)][k % 4])
    return out
orig = S.paint
def paint(f, light):
    h, w = light.shape; g = seed(f['id']); art = f['art']; y, x = np.mgrid[0:h, 0:w]; up = h - 1 - y; edge = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, up))
    if art == 'impasto':
        a = grain(g, h, w, 3, 14) if f['id'] % 3 else grain(g, h, w, 14, 3); b = grain(g, h, w, 2, 7); v = .66 + (a - .5) * .80 + (b - .5) * .40 - .30 * (edge < 1) + .14 * (y < 2)
        k = np.clip(v + (light - .5) * .8, 0, .999) * len(R[f['mat']]); return R[f['mat']][k.astype(int)]
    if art and art.startswith('scene'):
        n = int(art[5]); u = (n + (x + .5) / w) / 3; v = (y + .5) / h; out = scene(u, v)
        return np.clip(out * (.86 + (grain(g, h, w, 2, 6) - .5)[..., None] * .26 + (light - .5)[..., None] * .2 + .12), 0, 255)
    if art == 'canvas':
        v = .66 + (g.random((h, w)) - .5) * .12 + .10 * ((x + y) % 2) - .2 * (edge < 1); k = np.clip(v + (light - .5) * .5, 0, .999) * len(R['linen']); return R['linen'][k.astype(int)]
    if art == 'studio':       # the dark canvas inside a gallery frame: deep strokes of night colours
        a = grain(g, h, w, 4, 22); b = grain(g, h, w, 18, 6); c = np.array([(22, 14, 40), (38, 30, 88), (28, 60, 120), (110, 40, 96), (190, 96, 50)], float)[np.clip(((a * .7 + b * .5 + np.sin(x * .09 + y * .05) * .12) * 4.6 - .4).astype(int), 0, 4)]
        return np.clip(c * (.8 + (light - .5)[..., None] * .4), 0, 255)
    if art == 'warn':
        v = .72 + (g.random((h, w)) - .5) * .1 - .5 * (edge < 2) + .15 * (y == 2); k = np.clip(v + (light - .5) * .6, 0, .999) * len(R['sign']); out = R['sign'][k.astype(int)].copy()
        cx, cy = (w - 1) / 2, h * .56; drop = ((x - cx) ** 2 + (y - cy - 2) ** 2 < (h * .24) ** 2) | ((np.abs(x - cx) < (y - h * .14) * .55) & (y > h * .14) & (y < cy + 2))
        out[drop] = (40, 20, 90); out[drop & ((x - cx + 3) ** 2 + (y - cy - 1) ** 2 < 5)] = (170, 200, 255); return out
    return orig(f, light)
S.paint = paint

# ---------------------------------------------------------------- a bucket, and the paint in it (tinted)
model('painter_bucket'); b = bone('pail', -1, 0, 0, 0)
box(b, 0, 0, 0, 10, 2, 10, 'iron', art='bands')
for s in (1, -1):
    box(b, s * 5.6, 1, 0, 2, 11, 11.2, 'iron', art='plate'); box(b, 0, 1, s * 5.6, 9.2, 11, 2, 'iron', art='plate')
    box(b, s * 6.8, 10, 0, 1.4, 6, 1.6, 'iron'); box(b, s * 4.4, 15, 0, 5.4, 1.4, 1.6, 'iron', rot=(0, 0, -s * 24))
box(b, 0, 16, 0, 4.6, 2, 2.6, 'wood')
model('painter_fill'); b = bone('pail', -1, 0, 0, 0)
box(b, 0, 9, 0, 9.4, 2.4, 9.4, 'white', art='impasto')
for x, z, w, h in ((-4, 6.9, 2.4, 6), (1.6, 6.9, 3, 9), (5, 6.9, 1.6, 4), (6.9, -2, 2.4, 7), (-6.9, 2.4, 2.6, 5), (-2, -6.9, 3, 8)):
    box(b, x, 12.6 - h, z * .99, w if abs(z) == 6.9 else 1, h, 1 if abs(z) == 6.9 else w, 'white', art='impasto')
    box(b, x, 11.4, z * .86, w if abs(z) == 6.9 else 2.6, 1.6, 2.6 if abs(z) == 6.9 else w, 'white', art='impasto')

# ---------------------------------------------------------------- a dart of ink: a steel nib, a black shaft, four broad quill fins (front +z)
model('painter_dart'); b = bone('dart', -1, 0, 0, 0)
box(b, 0, -1.6, -2, 3.2, 3.2, 22, 'ink', art='bands')
box(b, 0, -2.6, 10, 5.2, 5.2, 3, 'gilt', art='plate')
for k, (w, z, d) in enumerate(((7, 13.5, 4), (5.4, 17.5, 4), (3.6, 21, 3), (1.8, 24, 3))):
    box(b, 0, -w / 2 * .6, z, w, w * .6, d, 'iron', art='plate')
box(b, 0, -1.9, 16, .8, 3.9, 8, 'ink')
for k in range(4):
    a = math.radians(45 + 90 * k); c, s = math.cos(a), math.sin(a)
    for i, (l, r, z) in enumerate(((7, 5, -5), (8, 8, -10), (7, 10.5, -15), (4, 12, -19))):
        box(b, c * r * .5, s * r * .5 - .5, z, r, 1.0, l, 'ink', art='flow', rot=(0, 0, 45 + 90 * k), at=(c * r * .5, s * r * .5, z))

# ---------------------------------------------------------------- the screen: a wooden frame, bare linen, and the picture (three panels of one scene)
model('painter_easel'); b = bone('frame', -1, 0, 0, 0)
for s in (1, -1):
    box(b, s * 9.2, 0, 0, 2.6, 30, 2.6, 'wood', art='bands'); box(b, s * 9.2, 29.4, 0, 3.6, 2.2, 3.6, 'gilt', art='plate')
box(b, 0, 3, 0, 16, 2.4, 2.4, 'wood'); box(b, 0, 26.6, 0, 16, 2.4, 2.4, 'wood')
model('painter_linen'); b = bone('cloth', -1, 0, 0, 0)
quad(b, ((-8, 5, 0), (8, 5, 0), (8, 27, 0), (-8, 27, 0)), 'linen', (32, 44)); S.F[-1]['art'] = 'canvas'
for n in range(3):
    model('painter_scene%d' % n); b = bone('cloth', -1, 0, 0, 0)
    for side in (.5, -.5):
        quad(b, ((-8, 5, side), (8, 5, side), (8, 27, side), (-8, 27, side)), 'linen', (32, 44)); S.F[-1]['art'] = 'scene%d' % n

# ---------------------------------------------------------------- the absorption heart, in gold
model('painter_heart'); b = bone('heart', -1, 0, 0, 0)
for row, (spans) in enumerate((((-0.5, .5),), ((-1.5, 1.5),), ((-2.5, 2.5),), ((-3.5, 3.5),), ((-3.5, 3.5),), ((-3.5, -.5), (.5, 3.5)), ((-2.5, -1.5), (1.5, 2.5)))):
    for a, c in spans: box(b, (a + c) * 1.6, row * 3.2 - 11, 0, (c - a + 1) * 3.2, 3.2, 5, 'heart')
box(b, -5.6, 2, 2.2, 3, 3, 1.4, 'white')

# ---------------------------------------------------------------- the gallery: a gilded frame with a night canvas, and the painted giant that steps out of it
model('painter_frame'); b = bone('frame', -1, 0, 0, 0)
for s in (1, -1):
    box(b, s * 21, 0, 0, 6, 60, 5, 'gilt', art='plate'); box(b, s * 21, 0, 0, 8, 8, 6.4, 'gilt', art='gem'); box(b, s * 21, 52, 0, 8, 8, 6.4, 'gilt', art='gem')
    box(b, s * 17.2, 6, .6, 1.6, 48, 3, 'wood')
box(b, 0, 0, 0, 36, 6, 4.4, 'gilt', art='bands'); box(b, 0, 54, 0, 36, 6, 4.4, 'gilt', art='bands'); box(b, 0, 60, 0, 14, 4, 4.4, 'gilt', art='plate'); box(b, 0, 63, 0, 6, 4, 4.4, 'gilt', art='gem')
for side in (.2, -.2):
    quad(b, ((-18, 6, side), (18, 6, side), (18, 54, side), (-18, 54, side)), 'linen', (72, 96)); S.F[-1]['art'] = 'studio'

model('painter_giant'); body = bone('body', -1, 0, 20, 0); head = bone('head', body, 0, 40, 0)
armR = bone('armR', body, 11, 37, 0); armL = bone('armL', body, -11, 37, 0); legR = bone('legR', -1, 5, 21, 0); legL = bone('legL', -1, -5, 21, 0)
box(body, 0, 19, 0, 15, 8, 9, 'white', art='impasto'); box(body, 0, 27, 0, 20, 13, 11, 'white', art='impasto'); box(body, 0, 25, 0, 17, 3, 10, 'dim', art='belt')
box(head, 0, 40, 0, 12, 12, 11, 'white', art='impasto'); box(head, 0, 50, -.6, 13.4, 3, 12, 'dim', art='impasto')
for s in (1, -1):
    box(head, s * 3, 45.4, 5.7, 3.6, 2.2, .8, 'dim'); box(head, s * 2.7, 45.8, 6.1, 1.6, 1.4, .6, 'white')
    a = armR if s > 0 else armL; lg = legR if s > 0 else legL
    box(a, s * 13.4, 34, 0, 8, 8, 9, 'white', art='impasto'); box(a, s * 14, 23, 0, 6, 12, 7, 'white', art='impasto'); box(a, s * 14.4, 13, 0, 9, 10, 10, 'white', art='impasto')
    box(lg, s * 5, 10, 0, 7.6, 12, 8, 'white', art='impasto'); box(lg, s * 5.2, 3, .2, 6.8, 8, 7.4, 'white', art='impasto'); box(lg, s * 5.4, 0, 2, 9, 4, 13, 'dim', art='impasto')
box(head, 0, 41.5, 5.6, 5, 1.2, .8, 'dim')

# ---------------------------------------------------------------- the painted beast that leaps off a canvas (front +z), and what some of them wear
model('painter_hound'); body = bone('body', -1, 0, 12, 0); head = bone('head', body, 0, 16, 8); jaw = bone('jaw', head, 0, 14, 12); tail = bone('tail', body, 0, 15, -9)
legs = [bone(n, body, x, 12, z) for n, x, z in (('fr', 4, 7), ('fl', -4, 7), ('br', 4, -7), ('bl', -4, -7))]
box(body, 0, 9, 3, 11, 10, 11, 'white', art='impasto'); box(body, 0, 10, -6, 9, 8, 9, 'white', art='impasto')
box(head, 0, 12, 11, 10, 10, 9, 'white', art='impasto'); box(head, 0, 14.5, 17, 6, 5, 6, 'white', art='impasto'); box(head, 0, 18, 20, 3, 2.4, 1.4, 'dim')
for s in (1, -1):
    box(head, s * 3.4, 22, 10, 3, 4.5, 2, 'white', art='impasto', rot=(0, 0, -s * 18)); box(head, s * 2.7, 18.4, 15.6, 2.4, 2, .8, 'dim'); box(head, s * 2.5, 18.8, 16, 1.2, 1.2, .6, 'white')
    box(head, s * 2, 12.8, 19.4, 1, 2.2, 1, 'white')
    box(jaw, s * 2, 12.6, 18.4, 1, 1.8, 1, 'white')
box(jaw, 0, 11, 16, 6, 2, 8, 'dim', art='impasto')
for k, (z, h) in enumerate(((7, 8), (4, 6.5), (1, 5))): box(body, 0, 17.6, z, 4, h, 4, 'dim', art='impasto', rot=(-34, 0, 0), at=(0, 17.6, z))
box(tail, 0, 13.6, -12, 3.4, 3.4, 8, 'white', art='impasto'); box(tail, 0, 15.4, -17.4, 4.6, 4.6, 6, 'dim', art='impasto', rot=(28, 0, 0))
for i, (x, z) in enumerate(((4, 7), (-4, 7), (4, -7), (-4, -7))):
    box(legs[i], x * 1.15, 5, z, 4.4, 8, 5, 'white', art='impasto'); box(legs[i], x * 1.15, 1.4, z, 3.4, 5, 3.6, 'white', art='impasto'); box(legs[i], x * 1.15, 0, z + 1, 4.4, 2.2, 5.6, 'dim', art='impasto')
model('painter_eyes'); body = bone('body', -1, 0, 12, 0); head = bone('head', body, 0, 16, 8)
for s in (1, -1):
    box(head, s * 2.7, 18.2, 16.3, 2.8, 2.2, .8, 'heart'); box(head, s * 2.3, 18.4, 16.8, 1, 1.8, .6, 'dim'); box(head, s * 5.2, 17.8, 13.6, .8, 2.2, 2.8, 'heart')
    box(head, s * 2, 12.4, 19.8, 1.2, 2.6, 1.2, 'white')
model('painter_wings'); wr = bone('wr', -1, 5, 18, 1); wl = bone('wl', -1, -5, 18, 1)
for b, s in ((wr, 1), (wl, -1)):
    box(b, s * 13, 18, 2, 17, 2.4, 3, 'white', art='impasto', rot=(0, s * 8, 0))
    for i, (x, l) in enumerate(((8, 9), (12.4, 11), (16.8, 13), (21, 12))): box(b, s * x, 18.4, 1.4 - l / 2, 4, .8, l, 'white', art='impasto', rot=(0, s * i * 7, 0), at=(s * x, 18.4, 1.4))
model('painter_horns'); b = bone('h', -1, 0, 0, 0)
for s in (1, -1):
    box(b, s * 6.6, 20, 10, 4.4, 3, 3, 'gilt', art='plate'); box(b, s * 8.8, 21, 10, 3, 6, 2.6, 'gilt', art='plate', rot=(0, 0, -s * 20)); box(b, s * 9.4, 26, 11.6, 2, 5, 2, 'gilt', rot=(34, 0, s * 8))

# ---------------------------------------------------------------- a paint roller (the drum turns on joint 1), its drum tinted
model('painter_roller'); b = bone('grip', -1, 0, 0, 0)
box(b, 0, 7, -6, 2, 2, 12, 'iron'); box(b, 11.6, 0, 0, 1.6, 9, 2, 'iron'); box(b, 6, 7, 0, 12.8, 2, 2, 'iron'); box(b, 0, 6.2, -17, 3.6, 3.6, 13, 'wood', art='bands')
model('painter_drum'); b = bone('grip', -1, 0, 0, 0); d = bone('drum', b, 0, 0, 0)
for a in (0, 30, 60): box(d, 0, -5, 0, 20, 10, 10, 'white', art='impasto', rot=(a, 0, 0), at=(0, 0, 0))

# ---------------------------------------------------------------- a board that warns of wet paint
model('painter_sign'); b = bone('post', -1, 0, 0, 0)
box(b, 0, 0, -1, 2.6, 14, 2, 'wood', art='bands'); box(b, 0, 11, .4, 15, 13, 1.6, 'sign', art='warn')

# ---------------------------------------------------------------- flowers of the meadow (the bloom is tinted)
model('painter_bloom'); b = bone('f', -1, 0, 0, 0)
for x, z in ((3.2, 0), (-3.2, 0), (0, 3.2), (0, -3.2)): box(b, x, 9, z, 3.4, 2, 3.4, 'white', art='impasto')
box(b, 0, 9.6, 0, 3, 2.4, 3, 'gilt')
model('painter_stalk'); b = bone('f', -1, 0, 0, 0)
box(b, 0, 0, 0, 1.4, 10, 1.4, 'moss')
for s in (1, -1): box(b, s * 2.6, 3, 0, 4.4, 1, 2.6, 'moss', rot=(0, 0, s * 26))

finish(sys.argv[1], 'magic_kit_draft', 512)
