"""The little night moths of Never Never Land: blocky, in our night colours. Centred on 0,0,0, face to +z. Run: python -W ignore models.py out"""
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
from spell_lib import *
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['mothhood'] = ramp('0C0E34 1C2468 34409C 5C6CD0 A8B4F4')
R['mothdark'] = ramp('04050E 080A1C 0E1230')
R['mothfur'] = ramp('8C98D8 B8C2F0 DCE2FF F4F6FF FFFFFF')
R['mothwing'] = ramp('5A66B8 96A4EC CCD4FF F0F3FF FFFFFF')
R['mothglow'] = ramp('E8F0FF F8FAFF FFFFFF')
model('star_fairy')
b = bone('body', -1, 0, 0, 0)
box(b, 0, -2.2, 0, 3.6, 2.6, 3, 'mothfur'); box(b, 0, -4.6, -.3, 3.0, 2.4, 2.6, 'mothhood'); box(b, 0, -6.8, -.8, 2.2, 2.2, 2.0, 'mothhood'); box(b, 0, -8.6, -1.4, 1.2, 1.6, 1.2, 'mothglow')   # a moth's body, it bends back and ends in a light
box(b, 0, -.4, 0, 4.8, 1.6, 4.0, 'mothfur')
h = bone('head', 0, 0, 1, 0)
box(h, 0, 2.0, 0, 5.0, 4.4, 4.4, 'mothhood'); box(h, 0, 1.7, 2.3, 3.6, 2.8, .4, 'mothdark')
for s in (1, -1):
    box(h, s * .95, 1.9, 2.55, .8, 1.3, .3, 'mothglow')
    box(h, s * 2.2, 5.6, .8, 2.0, 2.4, .4, 'mothfur')
for n, s in (('wl', 1), ('wr', -1)):
    w = bone(n, 0, s * .6, 0, -1.6)                                          # wings in steps: narrow at the body, wide and lifted outside, dark at the tips
    box(w, s * 3.0, .4, -1.8, 4.6, 3.6, .3, 'mothwing'); box(w, s * 6.8, 2.0, -1.8, 4.0, 6.0, .3, 'mothwing'); box(w, s * 9.8, 3.8, -1.8, 2.4, 5.0, .3, 'mothhood')
    box(w, s * 3.8, -3.4, -1.9, 3.6, 4.2, .3, 'mothwing'); box(w, s * 5.2, -6.0, -1.9, 2.0, 2.0, .3, 'mothhood')
finish(sys.argv[1], 'magic_kit_draft', 256)
