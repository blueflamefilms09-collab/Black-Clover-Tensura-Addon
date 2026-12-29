"""Soul Magic objects: a spirit hand, the harvest scythe, a ward shield, a grimoire tower, an open grimoire. Blocky, own designs.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['spirit'] = ramp('1B5868 2F8C92 55C4BA 8CE8D6 C4FAEC F4FFFC')
R['ink'] = ramp('040C14 0A1A26 122C3A 1C4252 2E5E70')
R['ivory'] = ramp('6E7C90 9CAEBC C6D8DA E6F4EE FAFFFA FFFFFF')
R['gild'] = ramp('4A3008 8A6418 C89A30 ECC85A FFEA9C FFF9DA')
R['slate'] = ramp('101C2C 1C2E44 2E4660 465F7C 647E9A')

# ---------------------------------------------------------------- a spirit hand: wrist at 0, fingers to +z, palm down
for NAME, SKIN, BONE, TRIM in (("soul_hand", "spirit", "ivory", "ivory"), ("soul_holy", "ivory", "gild", "spirit")):
    model(NAME)
    p = bone('palm', -1, 0, 0, 0)
    box(p, 0, -2, 5, 11, 4, 10, SKIN, art='flow')
    box(p, 0, -1.6, -1, 8, 3.2, 3, SKIN, art='flow'); box(p, .4, -1.2, -4, 6.4, 2.4, 3.4, SKIN, art='flow'); box(p, -.6, -.8, -7, 4.2, 1.8, 3.2, SKIN, art='flow'); box(p, .5, -.5, -9.6, 2, 1.2, 2.4, SKIN)
    box(p, 0, 2, 5, 4.6, .6, 4.6, TRIM, art='gem')
    for k, (x, l) in enumerate(((-4.2, 5.2), (-1.4, 6.2), (1.4, 6.6), (4.2, 5.4))):
        a = bone('f%d' % k, p, x, 0, 10)
        box(a, x, -1.3, 10 + l / 2, 2.5, 2.6, l, SKIN)
        box(a, x, -1.5, 10.6, 2.9, 3, 1.4, BONE)
        b = bone('t%d' % k, a, x, 0, 10 + l)
        box(b, x, -1.15, 10 + l + l * .35, 2.2, 2.3, l * .7, SKIN)
        box(b, x, -.8, 10 + l * 1.7 + .7, 1.4, 1.6, 1.6, BONE)
    th = bone('thumb', p, -5.5, -.4, 2)
    box(th, -7.6, -1.8, 4.6, 3, 3, 6, SKIN, rot=(0, -36, 0), at=(-5.5, -.4, 2))
    box(th, -7.6, -1.6, 9.4, 2.4, 2.4, 4.4, SKIN, rot=(0, -36, 0), at=(-5.5, -.4, 2))

# ---------------------------------------------------------------- the harvest scythe: grip at 0, the blade at the top toward +z
model('soul_scythe')
s = bone('body', -1, 0, 0, 0)
box(s, 0, -26, 0, 2.2, 50, 2.2, 'ink', art='bands')
for y in (-26, -8, 6, 21): box(s, 0, y, 0, 3.4, 2.2, 3.4, 'gild', art='plate')
box(s, 0, -30, 0, 1.6, 4, 1.6, 'spirit'); box(s, 0, 24, 0, 4.4, 5, 4.4, 'ivory', art='chip')
for sx in (1, -1): box(s, sx * 2.4, 25.4, 0, .6, 2, 2, 'ink')
box(s, 0, 29, 0, 2.6, 3, 2.6, 'gild')
# the blade: stepped segments that curve down to the point, a pale edge under a dark spine
pts = [(3, 25.6, 7.6), (9, 25.2, 9.2), (15, 23.6, 9.0), (21, 21, 8.0), (26.5, 17.4, 6.4), (31, 13, 4.6), (34.5, 8.4, 2.8), (37, 4.4, 1.4)]
for i in range(len(pts) - 1):
    (z0, y0, h0), (z1, y1, h1) = pts[i], pts[i + 1]
    L_ = math.hypot(z1 - z0, y1 - y0); ang = math.degrees(math.atan2(y0 - y1, z1 - z0)); cz, cy, h = (z0 + z1) / 2, (y0 + y1) / 2, (h0 + h1) / 2
    box(s, 0, cy - h / 2, cz, 1.2, h, L_ + .9, 'spirit', art='flow', rot=(ang, 0, 0), at=(0, cy, cz))
    box(s, 0, cy + h / 2 - .9, cz, 1.9, 1.7, L_ + .7, 'ink', rot=(ang, 0, 0), at=(0, cy, cz))
    box(s, 0, cy - h / 2 - .35, cz, .6, .9, L_ + .9, 'ivory', rot=(ang, 0, 0), at=(0, cy, cz))
box(s, 0, 24, -5, 1.6, 3.6, 7, 'ink', rot=(-14, 0, 0)); box(s, 0, 23, -9.6, 1.2, 2.4, 3.4, 'spirit', rot=(-30, 0, 0))

# ---------------------------------------------------------------- a ward shield with a soul's face on it (foot 0, 26 tall, front +z)
model('soul_shield')
s = bone('body', -1, 0, 0, 0)
for y, h, w in ((0, 3, 5), (3, 4, 10), (7, 15, 14), (22, 3, 12), (25, 2, 6)):
    box(s, 0, y, 0, w, h, 1.6, 'ink', art='plates')
    for sx in (1, -1): box(s, sx * (w / 2), y, .1, 1.4, h, 2.4, 'gild', art='bands')
box(s, 0, -.8, .1, 5.4, 1.2, 2.4, 'gild'); box(s, 0, 26.6, .1, 6.6, 1.2, 2.4, 'gild'); box(s, 0, 27.6, .1, 2, 2.4, 2, 'spirit')
box(s, 0, 11, 1.1, 8, 8.6, 1, 'spirit', art='flow'); box(s, 0, 19.4, 1.1, 5.6, 1.6, 1, 'spirit'); box(s, .8, 7.6, 1.1, 3.6, 3.6, .9, 'spirit', art='flow'); box(s, 1.8, 5, 1.1, 1.8, 2.8, .8, 'spirit')
for sx in (1, -1): box(s, sx * 2.1, 14.2, 1.8, 2.2, 3, .6, 'ink')
box(s, 0, 11.6, 1.8, 2.4, 1.8, .6, 'ink')
box(s, 0, 22.4, 1.1, 2.6, 2.6, .8, 'ivory', art='gem')

# ---------------------------------------------------------------- a grimoire tower (foot 0, about 56 tall)
model('soul_tower')
t = bone('body', -1, 0, 0, 0)
box(t, 0, 0, 0, 14, 3, 14, 'slate', art='chip'); box(t, 0, 3, 0, 11, 3, 11, 'slate', art='chip')
box(t, 0, 6, 0, 8.4, 28, 8.4, 'slate', art='plates')
for x in (-4.4, 4.4):
    for z in (-4.4, 4.4): box(t, x, 6, z, 2, 26, 2, 'slate', art='bands')
for y in (11, 19, 27):
    for sx, sz, w, d in ((0, 4.3, 2.4, .5), (0, -4.3, 2.4, .5), (4.3, 0, .5, 2.4), (-4.3, 0, .5, 2.4)):
        box(t, sx, y, sz, w, 4.4, d, 'spirit', art='flow')
box(t, 0, 34, 0, 12, 2.4, 12, 'gild', art='plate'); box(t, 0, 36.4, 0, 9.6, 7, 9.6, 'slate', art='plates')
for sx, sz, w, d in ((0, 4.9, 4.4, .5), (0, -4.9, 4.4, .5), (4.9, 0, .5, 4.4), (-4.9, 0, .5, 4.4)): box(t, sx, 37.4, sz, w, 5, d, 'ivory', art='window')
box(t, 0, 43.4, 0, 11, 2, 11, 'ink'); box(t, 0, 45.4, 0, 8, 3, 8, 'ink', art='tiles'); box(t, 0, 48.4, 0, 5.4, 3, 5.4, 'ink', art='tiles'); box(t, 0, 51.4, 0, 3, 3, 3, 'ink'); box(t, 0, 54.4, 0, 1.4, 4, 1.4, 'gild')
for x in (-5, 5):
    for z in (-5, 5): box(t, x, 45.4, z, 1.6, 5, 1.6, 'gild')

# ---------------------------------------------------------------- an open grimoire (lies in x z, spine along z)
model('soul_book')
b = bone('body', -1, 0, 0, 0)
box(b, 0, -1.6, 0, 1.8, 1.4, 17, 'gild', art='plate')
for sx, n in ((1, 'right'), (-1, 'left')):
    w = bone(n, b, 0, -.8, 0)
    box(w, sx * 6.6, -1.6, 0, 12.6, 1.2, 17, 'ink', art='plates')
    box(w, sx * 6, -.4, 0, 11, 1.8, 15.4, 'ivory', art='clay')
    for z in (-5.2, -2.6, 0, 2.6, 5.2): box(w, sx * 6.2, 1.4, z, 7.6, .3, .9, 'spirit')
    for z in (-8, 8): box(w, sx * 12, -1.8, z, 2.4, 1.6, 2.4, 'gild')

# ---------------------------------------------------------------- a spirit: hollow eyes, open mouth, reaching arms, a tail instead of legs (foot 0, 31 tall, front +z)
R['hood'] = ramp('052430 0A3A46 10545C 1A747A 2C9A98 56C4B8')
model('soul_spirit')
b = bone('body', -1, 0, 0, 0)
box(b, 0, 20, 0, 10, 10, 9, 'spirit', art='flow'); box(b, 0, 29.4, -.8, 11.4, 2, 10.4, 'hood', art='flow'); box(b, 0, 19.4, -4.8, 11.4, 11, 2, 'hood', art='flow')
for sx in (1, -1): box(b, sx * 2.4, 24.6, 4.5, 2.6, 3.4, .7, 'ink'); box(b, sx * 2.2, 24.8, 4.9, .9, 1, .4, 'ivory')
box(b, 0, 21, 4.5, 3.2, 2.6, .7, 'ink')
box(b, 0, 12, -.6, 8.4, 8, 5, 'spirit', art='flow'); box(b, 0, 6.6, -1.6, 6, 5.6, 4, 'spirit', art='flow'); box(b, .6, 2.6, -3.2, 3.8, 4.2, 3, 'spirit', art='flow'); box(b, -.4, -.4, -5.4, 2, 3.2, 2.2, 'spirit'); box(b, .8, -2.4, -8, 1.1, 2.2, 1.6, 'ivory')
for sx, n in ((1, 'armr'), (-1, 'arml')):
    a = bone(n, b, sx * 5, 18, 0)
    box(a, sx * 5.6, 16, 2.4, 2.8, 2.8, 7, 'spirit', art='flow'); box(a, sx * 5.4, 16.2, 8, 2.2, 2.2, 5, 'spirit')
    for k in (-1, 0, 1): box(a, sx * 5.4 + k * 1.1, 16.4 + abs(k) * -.3, 11.4, .7, .9, 2.6, 'ivory')
# ---------------------------------------------------------------- one link of a soul chain (long along z, thin in x)
model('soul_link')
b = bone('body', -1, 0, 0, 0)
for y in (-3, 1.4): box(b, 0, y, 0, 1.8, 1.6, 9, 'spirit', art='flow')
for z in (-4.6, 4.6): box(b, 0, -1.6, z, 1.8, 3.2, 1.7, 'ivory')
finish(sys.argv[1], 'magic_kit_draft', 512)
from PIL import Image
f = sys.argv[1]+'/magic_kit_draft.png'; im = Image.open(f).convert('RGBA'); print('models end', im.getbbox()); assert im.getbbox()[3] <= 256
exec(open(__file__.replace('models.py','pictures.py')).read())
