"""Eye Magic props: the tall gaze mirrors of Reflect Iris. Blocky, own design.
Run: bv/bin/python -W ignore models.py out"""
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['rose'] = ramp('4A1430 7E2A50 B8507A E08AA4 FFC8D4 FFF0F2')
R['plumd'] = ramp('12040E 24081E 3A1232 5A2050 80347A')
R['glass'] = ramp('6A5C8C 8E86BC B4B4E0 D8DCF8 F4F6FF')
R['gold'] = ramp('5A3404 9A640A D49A18 FAC838 FFEA84 FFFBD0')

model('eye_mirror'); b = bone('body', -1, 0, 0, 0)
box(b, 0, 2, -.6, 14, 28, 1.2, 'glass', art='wall')                       # the glass
for s in (1, -1):
    box(b, s * 8, 1, 0, 2.6, 30, 3, 'rose', art='bands')                  # the two posts
    box(b, s * 8, 31, 0, 3.6, 3, 4, 'gold', art='plate'); box(b, s * 8, -1.5, 0, 3.6, 2.6, 4, 'gold', art='plate')
    box(b, s * 8, 14, .4, 3.4, 4, 3.6, 'plumd', art='plate'); box(b, s * 8, 15, 2.4, 1.6, 2, .8, 'gold', art='gem')
    box(b, s * 5.4, 30.5, 0, 5.6, 2.4, 2.4, 'gold', art='plate', rot=(0, 0, -s * 24))
    box(b, s * 5.4, -.4, 0, 5.6, 2.2, 2.4, 'gold', art='plate', rot=(0, 0, s * 24))
box(b, 0, 30, 0, 14, 2.4, 3, 'rose', art='bands'); box(b, 0, .2, 0, 14, 2.4, 3, 'rose', art='bands')
box(b, 0, 32.4, 0, 7, 4, 2.6, 'plumd', art='plate'); box(b, 0, 33.4, 1.2, 4.4, 2, .8, 'light'); box(b, 0, 33.6, 1.7, 1.2, 1.6, .5, 'plumd')
box(b, 0, 36.4, 0, 2.2, 2.2, 2, 'gold', rot=(0, 0, 45), art='plate')
box(b, 0, -3.4, 0, 3, 3, 2.4, 'gold', rot=(0, 0, 45), art='plate')

finish(sys.argv[1], 'magic_kit_draft', 256)
