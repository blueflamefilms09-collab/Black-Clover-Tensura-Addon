"""Blocky star things of the Star Magic drawings, built and baked in Blender through spell_lib. Run: python -W ignore models.py out
Every star: centred on 0,0,0, flat face to +z, one point up."""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
from spell_lib import *
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['stargold'] = ramp('A85A08 D8900C F2B820 FFD848 FFEC88 FFFAD0')
R['starcore'] = ramp('F0B428 FFD860 FFEE9C FFFBDC FFFFFF')
R['night'] = ramp('08041A 120A30 1E1250 2E1E74 4830A0')
R['violet'] = ramp('4A24A0 7444D8 A070FF C8A8FF F0E4FF')
R['anti'] = ramp('040306 0A080E 14101A 221A28 362A3C')
R['ember'] = ramp('4A0408 8C0C12 D0201C FF5438 FFA878')
R['ice'] = ramp('163A8C 2668CC 48A0F0 8CD0FF D8F4FF FFFFFF')
R['stone'] = ramp('141830 242A4C 3A4470 586494 808CBC')

def star(r, body, core, edge=None, arm=1.0, thick=3.2):
    """five stepped points round a raised middle; `edge` = a second colour on the last step"""
    for k in range(5):
        a = -72 * k
        for j, (y0, h, w) in enumerate(((1.4, 3.6, 5.6), (5.0, 2.8, 4.0), (7.8, 2.4, 2.4), (10.2, 2.0, 1.1))):
            m = edge if edge and j > 1 else body
            box(r, 0, y0 * arm, 0, w, h * arm + .1, thick - .5 * j + k * .02, m, rot=(0, 0, a), at=(0, 0, 0))
    box(r, 0, -3.4, 0, 6.8, 6.8, thick + .4, body, art='plate')
    box(r, 0, -2.6, 0, 5.2, 5.2, thick + 1.0, body, rot=(0, 0, 45), at=(0, 0, 0))
    box(r, 0, -1.9, 0, 3.8, 3.8, thick + 2.2, core, art='plate')

model('star_gold'); star(bone('root', -1, 0, 0, 0), 'stargold', 'starcore')
model('star_night'); star(bone('root', -1, 0, 0, 0), 'night', 'violet', None, 1.3, 2.8)
model('star_anti'); star(bone('root', -1, 0, 0, 0), 'anti', 'ember', 'ember', 1.1, 3.6)

# ---- a little star creature: a chubby star with a face and two feet
model('star_imp'); r = bone('root', -1, 0, 0, 0)
star(r, 'stargold', 'stargold', None, .8, 6.0)
box(r, 0, -4.4, .2, 9.4, 8.8, 7.4, 'stargold', art='plate')
for s in (1, -1):
    box(r, s * 2.2, -1.0, 4.1, 1.8, 3.2, .5, 'anti')
    box(r, s * 2.6, 1.0, 4.5, .8, .9, .3, 'starcore')
    box(r, s * 3.4, -2.6, 4.0, 1.6, 1.0, .4, 'ember')
    box(r, s * 3.0, -7.4, .6, 3.2, 3.4, 4.2, 'stargold', art='plate')
box(r, 0, -2.8, 4.1, 2.0, .9, .5, 'anti')

# ---- the comet's head: a lump of star rock with blue crystal breaking out, its nose along +z
model('star_rock'); r = bone('root', -1, 0, 0, 0)
g = seed('rock')
box(r, 0, -5, 0, 10, 10, 10, 'stone', art='chip')
for x, y, z, w in ((5, 0, 1, 5), (-5, 1, 0, 5), (0, 5, 1, 6), (1, -5, 0, 5), (0, 0, 5, 6), (-3, 3, -4, 5), (3, -3, -4, 5), (3, 3, 3, 4), (-3, -3, 3, 4)):
    box(r, x, y - w / 2, z, w, w, w, 'stone', rot=(g.uniform(-20, 20), g.uniform(-20, 20), g.uniform(-20, 20)), art='chip')
for x, y, z, ax, az in ((2, 3, 6, 40, -20), (-4, -1, 6, 70, 30), (1, -4, 6, 110, -10), (-2, 5, 3, 20, 35), (6, 2, 2, 30, -70), (-6, -2, -1, 0, 100)):
    box(r, x, y, z, 2.6, 6, 2.6, 'ice', rot=(ax, 0, az), at=(x, y, z))
    box(r, x, y + 5.6, z, 1.3, 2.6, 1.3, 'ice', rot=(ax, 0, az), at=(x, y, z))

# ---- the meteor: the same kind of lump, black rock with burning seams
model('star_ember'); r = bone('root', -1, 0, 0, 0)
box(r, 0, -5, 0, 10, 10, 10, 'anti', art='chip')
for x, y, z, w in ((5, 0, 1, 5), (-5, 1, 0, 5), (0, 5, 1, 6), (0, 0, 5, 6), (-3, 3, -4, 5), (3, -3, -4, 5), (3, 3, 3, 4), (-3, -3, 3, 4)):
    box(r, x, y - w / 2, z, w, w, w, 'anti', rot=(g.uniform(-20, 20), g.uniform(-20, 20), g.uniform(-20, 20)), art='chip')
for x, y, z, ax, az in ((2, 4, 5, 30, -20), (-4, 2, 5, 40, 50), (4, -1, 5, 80, -60), (-2, 6, 0, 0, 25), (2, 6, -2, -20, -30), (-6, -1, 2, 30, 100)):
    box(r, x, y, z, 2.6, 5, 2.6, 'ember', rot=(ax, 0, az), at=(x, y, z))
    box(r, x, y + 4.6, z, 1.3, 2.2, 1.3, 'stargold', rot=(ax, 0, az), at=(x, y, z))

# ---- the spear of light: a stepped head along +y, a collar and a short haft
model('star_tip'); r = bone('root', -1, 0, 0, 0)
y = 0
for w, h in ((5, 4), (8, 5), (6.4, 4), (4.8, 4), (3.2, 4), (1.8, 4), (.8, 3)):
    box(r, 0, y, 0, w, h, w * .34 + .6, 'stargold', art='plate'); box(r, 0, y, 0, w * .34, h, w * .34 + 1.3, 'starcore'); y += h
for s in (1, -1):
    box(r, s * 4.6, -1, 0, 2.2, 8, 1.6, 'stargold', rot=(0, 0, s * 24), at=(s * 3, -1, 0))
    box(r, s * 6.4, 6, 0, 1.2, 4, 1.2, 'starcore', rot=(0, 0, s * 12), at=(s * 6, 6, 0))
box(r, 0, -3, 0, 6, 3, 4, 'starcore', art='plate')
box(r, 0, -14, 0, 2.2, 11, 2.2, 'stargold', art='bands')

model('star_tipn'); r = bone('root', -1, 0, 0, 0)
y = 0
for w, h in ((5, 4), (9, 5), (7.2, 4), (5.4, 4), (3.6, 4), (2.0, 4), (.9, 3)):
    box(r, 0, y, 0, w, h, w * .34 + .6, 'night', art='plate'); box(r, 0, y, 0, w * .3, h, w * .34 + 1.3, 'violet'); y += h
for s in (1, -1):
    box(r, s * 5.4, -2, 0, 2.6, 11, 1.8, 'night', rot=(0, 0, s * 32), at=(s * 3, -2, 0))
    box(r, s * 9.6, 7, 0, 1.4, 6, 1.4, 'violet', rot=(0, 0, s * 8), at=(s * 9, 7, 0))
box(r, 0, -3.4, 0, 7, 3.4, 4.4, 'violet', art='plate')
box(r, 0, -15, 0, 2.4, 12, 2.4, 'night', art='bands')

# ---- a blocky crescent moon
model('star_moon'); r = bone('root', -1, 0, 0, 0)
for k in range(13):
    a = math.radians(70 + k * 220 / 12); w = 1.6 + 4.6 * math.sin(math.pi * (k + .5) / 13)
    box(r, 10 * math.cos(a), 10 * math.sin(a) - 2.4, 0, w, 4.8, 3 + k * .02, 'starcore' if k % 3 == 1 else 'stargold', rot=(0, 0, math.degrees(a)), art='plate')

finish(sys.argv[1], 'magic_kit_draft', 512)
