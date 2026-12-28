"""The little wind spirits of Never Never Land: blocky, in our night colours. Centred on 0,0,0, face to +z. Run: python -W ignore models.py out"""
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
from spell_lib import *
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['fairyskin'] = ramp('B98A6A D8AC86 F0CCA6 FFE6C8 FFF6E6')
R['fairyhair'] = ramp('8A4E08 C07A14 E8AC2C FFD860 FFF2B4')
R['fairycloth'] = ramp('1C1050 34209A 5A38C8 8A68F0 C4B0FF')
R['fairywing'] = ramp('6A50D8 9A88F4 C8BCFF ECE6FF FFFFFF')
R['fairyeye'] = ramp('08041A 120A30 1E1250')
model('star_fairy')
b = bone('body', -1, 0, 0, 0)
box(b, 0, -3, 0, 3, 4, 2, 'fairycloth', art='bands'); box(b, 0, -4.6, 0, 4.4, 1.8, 3.2, 'fairycloth')
for s in (1, -1):
    box(b, s * .8, -7.6, -.2, 1.1, 3.2, 1.1, 'fairyskin')
    box(b, s * 2.1, -2.4, .3, 1, 3.4, 1, 'fairyskin')
h = bone('head', 0, 0, 1, 0)
box(h, 0, 1, 0, 5, 5, 5, 'fairyskin'); box(h, 0, 4.2, -.1, 5.6, 2.2, 5.6, 'fairyhair'); box(h, 0, .2, -2.4, 5.6, 5, 1.2, 'fairyhair')
for s in (1, -1):
    box(h, s * 2.7, 1.4, -.6, .7, 3.6, 3.6, 'fairyhair'); box(h, s * 1.2, 2.2, 2.45, .9, 1.4, .3, 'fairyeye')
box(h, 0, 6.2, 0, 1.4, 1.6, 1.4, 'fairywing')
for n, s in (('wl', 1), ('wr', -1)):
    w = bone(n, 0, s * .6, 0, -1.2)
    box(w, s * 3.4, -.6, -1.4, 5.4, 4.6, .3, 'fairywing', art='plate'); box(w, s * 5.0, 3.6, -1.4, 3.6, 2.2, .3, 'fairywing'); box(w, s * 2.6, -3.4, -1.4, 3.2, 3.0, .3, 'fairywing')
finish(sys.argv[1], 'magic_kit_draft', 256)
