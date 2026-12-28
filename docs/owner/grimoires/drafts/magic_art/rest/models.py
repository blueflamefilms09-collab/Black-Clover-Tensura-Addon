import sys, numpy as np
sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
from spell_lib import *
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['gale']  = ramp('1F6A4C 2F9A6C 58C894 96E8C0 D4FBE8 FFFFFF')
R['deepw'] = ramp('08261F 0F4036 1A5C4A 287A5E 3C9A74')
R['white'] = ramp('7FB09E A8D2C4 D2EEE4 EEFFF8 FFFFFF')
R['wood']  = ramp('2A160E 4A2A18 6E4426 946238 BC8A54')
R['flint'] = ramp('1C1C22 34343E 50505C 767684 A2A2AE')
R['feath'] = ramp('8A8A92 B8B8C0 DEDEE4 F6F6F8 FFFFFF')
R['gold']  = ramp('8A5200 B87A08 E0A818 F8CC34 FFE56C FFF9C8')
R['shine'] = ramp('F0C040 FFE27A FFF2B8 FFFDE6 FFFFFF')
R['black'] = ramp('08080C 121218 1E1E28 2E2E3C 46465A')

# ---- Fanzell's sword of wind: a stick for a grip and a broad blade of wind grown from it; lies along +z
model('rest_gale')
g = bone('sword', -1, 0, 0, 0)
box(g, 0, -1.4, -9, 2.8, 2.8, 11, 'wood', art='bands'); box(g, 0, -1.8, -11, 3.6, 3.6, 2.2, 'wood')
for s in (1, -1): box(g, 0, s * 4.2 - 1.2, 3, 3, 2.4, 4, 'deepw'); box(g, 0, s * 7 - 1, 1, 2.2, 2, 4, 'gale')
box(g, 0, -3.4, 4, 2.4, 6.8, 4, 'gale', art='gem')
for z, h, d in ((11, 10, 10), (21, 9, 10), (30, 7.6, 8), (37, 5.4, 6), (42, 3.2, 4), (45, 1.4, 3)):
    box(g, 0, -h / 2, z, 1.4, h, d, 'gale', art='plate')
box(g, 0, -1.4, 24, 2.2, 2.8, 34, 'white')
for z, s in ((14, 1), (24, -1), (33, 1)): box(g, 0, s * 4.6 - 1, z, 1.2, 2, 7, 'white', rot=(s * 14, 0, 0))

# ---- the thief's cloud: chunky cubes of gathered wind, flat below, puffed above, with curls; front +z
model('rest_cloud')
c = bone('cloud', -1, 0, 0, 0)
for x, y, z, w, h, d, m in ((0, -3, 0, 24, 6, 30, 'white'), (0, -5, 0, 18, 2, 22, 'gale'), (-10, -2, 4, 12, 8, 14, 'white'), (10, -2, -3, 12, 8, 16, 'white'), (0, 0, 12, 16, 8, 10, 'white'),
                            (-7, 2, -9, 12, 7, 12, 'white'), (8, 2, 7, 10, 6, 10, 'white'), (0, 3, -2, 12, 3, 12, 'white'), (0, -2, -18, 14, 6, 9, 'white'), (-13, -3, -9, 7, 5, 9, 'gale'), (13, -3, 9, 7, 5, 9, 'gale')):
    box(c, x, y, z, w, h, d, m)
box(c, 0, -1, -25, 8, 4, 7, 'gale'); box(c, 0, 0, -30, 4.6, 2.6, 5, 'gale'); box(c, -15, -1, -17, 4, 3, 7, 'gale'); box(c, 15, -1, -15, 4, 3, 7, 'gale')

# ---- an arrow broken in two: each half sits round the middle so it can tumble on its own
model('rest_arrow')
a = bone('head', -1, 0, 0, 0)
box(a, 0, -.6, -1, 1.2, 1.2, 14, 'wood')
box(a, 0, -1.6, 7.4, 3.2, 3.2, 2, 'flint'); box(a, 0, -1.0, 9.2, 2, 2, 1.8, 'flint'); box(a, 0, -.5, 10.8, 1, 1, 1.6, 'flint')
b = bone('tail', -1, 0, 0, 0)
box(b, 0, -.6, 1, 1.2, 1.2, 14, 'wood')
box(b, 0, -3, -5, .5, 6, 5, 'feath', art='feather'); box(b, 0, -.25, -5, 6, .5, 5, 'feath')

# ---- a golden heart, as the game draws an absorption heart; faces +z
model('rest_heart')
h = bone('heart', -1, 0, 0, 0)
for row, spans in enumerate((((1, 3), (5, 7)), ((0, 4), (4, 8)), ((0, 8),), ((1, 7),), ((2, 6),), ((3, 5),))):
    for a0, a1 in spans:
        box(h, ((a0 + a1) / 2 - 4) * 2, 6 - row * 2 - 2, 0, (a1 - a0) * 2, 2, 4, 'gold')
box(h, -4, 2, 2.2, 2, 2, .8, 'shine'); box(h, -2, 4, 2.2, 2, 2, .8, 'shine')

# ---- the Demon-Dweller sword: long, thin and black, with the light running up it; lies along +z
model('rest_dweller')
g = bone('sword', -1, 0, 0, 0)
box(g, 0, -1.1, -11, 2.2, 2.2, 11, 'black', art='bands'); box(g, 0, -1.6, -13.4, 3.2, 3.2, 2.6, 'gold')
box(g, 0, -5, 0, 3.2, 10, 2.2, 'black', art='plate'); box(g, 0, -1.8, 0, 3.8, 3.6, 3, 'gold', art='gem')
for z, h, d in ((14, 6.4, 25), (31, 5.6, 10), (38, 4.2, 5), (42, 2.6, 4), (45, 1.2, 3)):
    box(g, 0, -h / 2, z, 1.2, h, d, 'black', art='plate')
box(g, 0, -.8, 20, 1.6, 1.6, 36, 'shine')
for s in (1, -1): box(g, 0, s * 3.4 - .4, 17, .9, .8, 28, 'shine')

# ---- a kite shield of light; faces +z
model('rest_shield')
s_ = bone('shield', -1, 0, 0, 0)
for y, w in ((5, 14), (1, 14), (-3, 12), (-6, 9), (-9, 6), (-11.4, 2.6)):
    hh = 4 if y >= -3 else 3 if y > -10 else 2.4
    box(s_, 0, y, 0, w, hh, 1.6, 'shine')
    for q in (1, -1): box(s_, q * (w / 2 + .4), y, .2, 1.8, hh, 2.6, 'gold', art='plate')
box(s_, 0, 8.6, .2, 17, 2, 2.6, 'gold', art='plate')
box(s_, 0, -7, 1, 2.4, 15, 1.4, 'gold'); box(s_, 0, 0, 1, 10, 2.4, 1.4, 'gold'); box(s_, 0, -.6, 1.8, 3.6, 3.6, 1.4, 'gold', art='gem')
finish(sys.argv[1], 'magic_kit_draft', 512)
