"""Gel Magic figures (own designs, blocky): the gel salamander (a wide-headed, frill-gilled axolotl of clear lilac gel) and a fist of gel.
Run: bv/bin/python -W ignore models.py out"""
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.5

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['gel'] = ramp('4E3888 6C52AA 8C72C8 AC94E2 CAB4F4 E6DAFF')       # the lilac gel
R['belly'] = ramp('7C64B8 A28CD6 C4B0EC E0D2FC F6F0FF')
R['frill'] = ramp('582478 7E3A9C A456BC C878DA E8A8F2')            # gills and crest, rose
R['dark'] = ramp('0C0620 1A0E34 28184A 3A2664 4C3880')             # eyes, mouth
R['shine'] = ramp('D8CCFF ECE4FF FFFFFF FFFFFF FFFFFF')

_paint = L.paint
def paint(f, light):
    # a slime block's look: every face of the clear gel has a dark rim and a square shine by one corner
    out = _paint(f, light)
    if f['mat'] in ('gel', 'belly', 'frill'):
        h, w = light.shape; y, x = np.mgrid[0:h, 0:w]
        if min(h, w) >= 3:
            edge = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y)) < 1
            out[edge] = (out[edge] * np.array([.52, .44, .70])).astype(out.dtype)
        if min(h, w) >= 5 and f['mat'] != 'frill':
            s = max(1, min(h, w) // 5); shine = (x >= 1) & (x <= s + 1) & (y >= 1) & (y <= s)
            out[shine] = (out[shine] * .25 + np.array([255, 250, 255]) * .75).astype(out.dtype)
    return out
L.paint = paint

def cube(b, x, y, z, w, h, d, mat, art=None, rot=(0, 0, 0), at=None): box(b, x, y - h / 2, z, w, h, d, mat, rot=rot, at=at, art=art)      # y = middle

# ---------------------------------------------------------------- the salamander: stands on y 0, looks +z, about 14 ahead of its middle and 27 behind
model('gel_salamander')
body = bone('body', -1, 0, 4, 0); head = bone('head', body, 0, 4, 6); jaw = bone('jaw', head, 0, 3, 7)
cube(body, 0, 4.4, 0, 8.4, 5.6, 12.6, 'gel', art='down'); cube(body, 0, 2, 0, 7, 2.4, 12, 'belly'); cube(body, 0, 7.4, -.5, 5.4, 1.2, 9, 'gel')
for z in (3, -2): cube(body, 0, 8.4, z, 1.2, 1.4, 2.6, 'frill', rot=(-24, 0, 0))
cube(body, -2.4, 8.1, 1.5, 1.6, .5, 4, 'shine')
cube(head, 0, 5.4, 9.8, 12.4, 5.4, 8, 'gel', art='down'); cube(head, 0, 5.0, 14.2, 10, 3.6, 1.4, 'gel'); cube(head, 0, 8.4, 9, 9, 1, 5.6, 'gel')
for a in (-1, 1):
    cube(head, a * 5.3, 7.2, 12.6, 2.6, 2.6, 2.4, 'gel'); cube(head, a * 5.6, 7.3, 13.7, 1.8, 1.9, .7, 'dark'); cube(head, a * 5.2, 7.9, 14.15, .7, .7, .3, 'shine'); cube(head, a * 6.6, 7.3, 12.8, .5, 1.9, 1.8, 'dark')
    cube(head, a * 2, 6, 14.95, .8, .8, .4, 'dark'); cube(head, a * 3.6, 3.4, 14.4, 3, .6, 1.2, 'dark')
cube(head, 0, 3.4, 14.7, 4.6, .6, .9, 'dark'); cube(head, -3, 9.05, 10, 2, .4, 3, 'shine'); cube(head, 0, 3.0, 9.8, 10.6, .7, 7.6, 'dark')       # the mouth's roof
cube(jaw, 0, 1.9, 10.6, 11, 1.8, 8.2, 'belly'); cube(jaw, 0, 2.95, 10.6, 9, .4, 6.6, 'dark'); cube(jaw, 0, 3.2, 10, 4.4, .5, 4, 'frill')
for a, name in ((1, 'gillL'), (-1, 'gillR')):
    g = bone(name, head, a * 6, 5.5, 7)
    for k, (dy, up, ln) in enumerate(((2.0, 46, 8.6), (-.2, 12, 9.4), (-2.4, -20, 8))):
        root = (a * 6, 5.5 + dy, 7)
        cube(g, a * (6 + ln / 2), 5.5 + dy, 6.6 - k * .2, ln, 1.7, 1.5, 'frill', rot=(0, a * 24, a * up), at=root)
        cube(g, a * (6 + ln * .68), 5.5 + dy, 6.5, ln * .5, 3.0, .8, 'frill', rot=(0, a * 24, a * up), at=root)
t1 = bone('tail1', body, 0, 4, -6); t2 = bone('tail2', t1, 0, 4, -13); t3 = bone('tail3', t2, 0, 4, -20)
cube(t1, 0, 4.1, -9.6, 6.2, 4.6, 7.8, 'gel', art='down'); cube(t1, 0, 6.9, -9.5, .8, 1.4, 6.4, 'frill')
cube(t2, 0, 3.9, -16.4, 4.4, 3.6, 7.8, 'gel', art='down'); cube(t2, 0, 6.3, -16.6, .8, 1.8, 6.4, 'frill'); cube(t2, 0, 1.7, -16.6, .7, 1.0, 6, 'belly')
cube(t3, 0, 3.8, -23, 2.6, 2.4, 6.8, 'gel'); cube(t3, 0, 5.6, -23.4, .7, 2.2, 6.4, 'frill'); cube(t3, 0, 2.2, -23.4, .7, 1.2, 5.6, 'belly'); cube(t3, 0, 3.9, -27.2, .7, 3.0, 2.2, 'frill')
for name, ax, az, out in (('legFL', 1, 4, 1), ('legFR', -1, 4, 1), ('legBL', 1, -4, -1), ('legBR', -1, -4, -1)):
    g = bone(name, body, ax * 3.8, 3.4, az)
    cube(g, ax * 5.8, 2.9, az + out * .6, 4.4, 2.6, 2.8, 'gel', rot=(0, 0, ax * -22))
    cube(g, ax * 7.6, 1.5, az + out * 1.4, 2.4, 2.4, 2.4, 'gel')
    cube(g, ax * 8.2, .6, az + out * 2.2, 3.4, 1.2, 3, 'belly')
    for j in (-1.2, 0, 1.2): cube(g, ax * 8.2 + j, .5, az + out * 4.1, .9, 1, 1.8, 'frill')

# ---------------------------------------------------------------- a fist of gel, knuckles to +z, the middle at 0
model('gel_fist')
f = bone('fist', -1, 0, 0, 0)
cube(f, 0, 0, -1.6, 13, 10, 8, 'gel', art='down')
for i, x in enumerate((-4.8, -1.6, 1.6, 4.8)):
    cube(f, x, 2.2, 4.6, 2.9, 5.2, 5.4, 'gel'); cube(f, x, -2.6, 4.0, 2.8, 4.4, 4.2, 'belly'); cube(f, x, 3, 7.55, 2.1, 2.4, .7, 'belly'); cube(f, x - .6, 3.8, 7.95, .7, .9, .3, 'shine')
cube(f, -7.2, -2.4, 1.6, 3.4, 4, 7.6, 'gel', rot=(0, 14, 0)); cube(f, -5.6, -2.8, 6, 3, 3.4, 3, 'belly', rot=(0, 30, 0))
cube(f, 0, 0, -7.4, 10, 8, 4, 'gel'); cube(f, 0, 0, -10.4, 7.4, 6, 2.4, 'frill'); cube(f, -3.4, 5.15, -2, 3, .5, 4.4, 'shine')

finish(sys.argv[1], 'magic_kit_draft', 512)
