# Blocky figures of Demon Fire Magic: an imp skull, a great demon skull, a clawed hand, a soul, the inferno gate and a branding seal. Run: python models.py out
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
def ramp(c): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in c.split()], float)
R['abyss'] = ramp('07030C 100818 1C0E2A 2A1640 3E2460')        # obsidian hide of the abyss
R['horn'] = ramp('07040C 120A1C 24143A 3C2460 62409A 9470C8')  # ridged dark horn
R['light'] = ramp('6A1CA8 9A34E0 C45CFF DE9CFF F4E0FF')       # violet fire in seams and eyes
R['soul'] = ramp('5C4A7E 8C76B0 B8A4D8 DCCEF4 F6F0FF')        # a pale soul
R['fang'] = ramp('8E7E9A C2B4CC E8DEEE FFFFFF')

def horns(b, x, y, z, w, l, lean=-18, n=3, curl=24):
    for q in (-1, 1): lock(b, q * x, y, z, -q * 58, l, w, w, 'horn', lean=lean, curl=q * curl, n=n)

# ---------------- the imp skull that is spat as a bullet: 0 head, 1 jaw
model('demon_fire_imp')
h = bone('head', -1, 0, 0, 0); jw = bone('jaw', h, 0, -1, 0)
box(h, 0, -1, 0, 8, 6.4, 7, 'abyss', art='chip'); box(h, 0, 4.6, 1.6, 8.6, 1.6, 4.4, 'abyss', art='chip', rot=(14, 0, 0))
box(h, 0, -.6, 3.8, 4.4, 2.2, 1.4, 'abyss', art='chip')
for q in (-1, 1):
    box(h, q * 2.2, 2, 3.5, 2.4, 1.8, .8, 'light', rot=(0, 0, q * 22))
    box(h, q * 1.6, -2.6, 3.9, 1, 1.9, 1, 'fang'); box(h, q * 3.3, -2, 3.2, .9, 1.3, .9, 'fang')
    box(jw, q * 2.4, -2.9, 3.4, .9, 1.8, .9, 'fang')
horns(h, 3, 4.6, 1, 2.2, 7)
box(jw, 0, -4.4, .8, 6.2, 1.8, 6, 'abyss', art='chip'); box(jw, 0, -2.9, .4, 3.4, .5, 4, 'light')

# ---------------- the great demon skull: 0 head, 1 jaw
model('demon_fire_skull')
h = bone('head', -1, 0, 0, 0); jw = bone('jaw', h, 0, 0, -2)
box(h, 0, 1, -1, 14, 11, 11, 'abyss', art='chip'); box(h, 0, .4, 5.4, 8, 5, 3, 'abyss', art='chip')
box(h, 0, 9.4, 3, 15.4, 3, 6, 'abyss', art='chip', rot=(18, 0, 0))
box(h, 0, 11.6, -1, 4, 2.4, 9, 'horn', art='chip'); box(h, 0, 6.6, 6.6, 2, 3, 1.4, 'horn')
for q in (-1, 1):
    box(h, q * 4.2, 6.2, 4.8, 4.4, 2.6, 1.2, 'light', rot=(0, 0, q * 24))
    box(h, q * 4.2, 7, 5.5, 1, 1.4, .5, 'abyss')
    box(h, q * 1.4, 2.2, 6.6, 1.4, 1.8, .8, 'light')
    box(h, q * 7.4, 2, 1, 2.4, 4.4, 6, 'abyss', art='chip', rot=(0, 0, -q * 14))
    box(h, q * 3.4, -3, 5.8, 1.6, 4.2, 1.6, 'fang', rot=(0, 0, q * 6)); box(h, q * 1.3, -1.4, 6.2, 1.1, 2.2, 1.1, 'fang')
    box(h, q * 5.8, -1.4, 4, 1.2, 2.6, 1.2, 'fang')
    box(jw, q * 4.2, -5, 6.2, 1.4, 4, 1.4, 'fang', rot=(0, 0, -q * 8)); box(jw, q * 1.6, -5, 6.6, 1, 2.2, 1, 'fang')
    box(jw, q * 6, -5.4, 0, 2, 5.4, 4, 'abyss', art='chip')
    lock(h, q * 6, 9, 0, -q * 66, 15, 4.4, 4.4, 'horn', lean=-10, curl=q * 34, n=3)
    lock(h, q * 7, 4, -3, -q * 108, 9, 3, 3, 'horn', lean=-24, curl=q * 30, n=3)
box(jw, 0, -7.4, 1.6, 11, 2.8, 10, 'abyss', art='chip'); box(jw, 0, -4.7, .6, 6, .6, 7, 'light')

# ---------------- the clawed hand, fingers reaching +z, palm down: 0 palm, then two joints a finger (1..8), thumb 9 10
model('demon_fire_hand')
p = bone('palm', -1, 0, 0, 0)
box(p, 0, -1.4, 0, 10, 3, 9, 'abyss', art='chip'); box(p, 0, -1.8, -6.4, 7, 3.6, 5, 'abyss', art='chip'); box(p, 0, 1.6, .6, 6, .7, 5, 'light')
for i, x in enumerate((3.8, 1.3, -1.3, -3.8)):
    long = (5.6, 7, 6.6, 5)[i]
    a = bone('f%da' % i, p, x, 0, 4.4); b = bone('f%db' % i, a, x, 0, 4.4 + long)
    box(a, x, -1.1, 4.4 + long / 2, 2.1, 2.2, long, 'abyss', art='chip'); box(a, x, 1.1, 4.4 + long - .6, 1.4, .8, 1.4, 'horn')
    box(b, x, -1, 4.4 + long + 2.4, 1.8, 1.9, 4.8, 'abyss', art='chip')
    box(b, x, -.8, 4.4 + long + 6, 1.1, 1.3, 2.8, 'light'); box(b, x, -1.4, 4.4 + long + 8, .7, .9, 1.8, 'fang', rot=(22, 0, 0))
a = bone('ta', p, 5, 0, -1); b = bone('tb', a, 8.6, 0, 3)
box(a, 6.8, -1.2, 1, 2.6, 2.4, 5.8, 'abyss', art='chip', rot=(0, 40, 0)); box(b, 8.8, -1, 5.4, 2, 2, 4.8, 'abyss', art='chip'); box(b, 8.8, -.8, 8.8, 1, 1.2, 2.4, 'light')

# ---------------- a soul: 0 body, 1 head, 2 3 arms, 4 5 legs
model('demon_fire_soul')
b = bone('body', -1, 0, 12, 0); hd = bone('head', b, 0, 24, 0)
al = bone('armL', b, 5, 23, 0); ar = bone('armR', b, -5, 23, 0); ll = bone('legL', b, 2, 12, 0); lr = bone('legR', b, -2, 12, 0)
box(b, 0, 12, 0, 8, 12, 4, 'soul'); box(hd, 0, 24, 0, 8, 8, 8, 'soul')
for q in (-1, 1): box(hd, q * 1.8, 27, 3.9, 1.8, 2, .4, 'abyss')
box(hd, 0, 24.8, 3.9, 2.4, 2, .4, 'abyss')
box(al, 6, 12, 0, 4, 12, 4, 'soul'); box(ar, -6, 12, 0, 4, 12, 4, 'soul'); box(ll, 2, 0, 0, 4, 12, 4, 'soul'); box(lr, -2, 0, 0, 4, 12, 4, 'soul')

# ---------------- the inferno gate: 0 frame, 1 left door, 2 right door
model('demon_fire_gate')
fr = bone('frame', -1, 0, 0, 0)
dl = bone('doorL', fr, 15, 0, 0); dr = bone('doorR', fr, -15, 0, 0)
for q in (-1, 1):
    box(fr, q * 19, 0, 0, 11, 6, 10, 'abyss', art='chip'); box(fr, q * 19, 6, 0, 8, 26, 7, 'abyss', art='chip'); box(fr, q * 19, 32, 0, 10, 5, 9, 'abyss', art='chip')
    box(fr, q * 19, 10, 3.6, 2, 18, .6, 'light'); box(fr, q * 19, 10, -3.6, 2, 18, .6, 'light')
    lock(fr, q * 20, 36, 0, -q * 40, 22, 6, 6, 'horn', curl=q * 30, n=3)
    box(fr, q * 12.6, 31, 0, 6, 6.4, 6, 'abyss', art='chip', rot=(0, 0, q * 34))
    box(fr, q * 23.6, 14, 0, 2.4, 5, 2.4, 'horn', rot=(0, 0, -q * 40)); box(fr, q * 23.6, 24, 0, 2.4, 5, 2.4, 'horn', rot=(0, 0, -q * 40))
box(fr, 0, 36, 0, 24, 6, 7, 'abyss', art='chip'); box(fr, 0, 40.6, 0, 12, 5, 8, 'abyss', art='chip')
for x, l in ((-10, 5), (-6, 3), (-2, 6), (2, 6), (6, 3), (10, 5)): box(fr, x, 36.4 - l, 0, 2, l, 2, 'fang')
for bn, q in ((dl, 1), (dr, -1)):
    for k in range(4): box(bn, q * (13 - k * 3.6), 2, 0, 1.6, 26 + k * 2.4, 1.6, 'horn', art='chip'); box(bn, q * (13 - k * 3.6), 28 + k * 2.4, 0, 1, 3, 1, 'light')
    for y in (8, 20): box(bn, q * 7.6, y, 0, 14.4, 2.2, 2.2, 'abyss', art='chip')

# ---------------- the branding seal: a horned iron ring with a slit eye, its haft behind: 0 all
model('demon_fire_brand')
b = bone('brand', -1, 0, 0, 0)
for k in range(10):
    a = k * 36
    box(b, 0, 9, 0, 7.6, 2.8, 2.6, 'abyss', art='chip', rot=(0, 0, a), at=(0, 0, 0))
    box(b, 0, 9.7, 1.4, 6.6, 1.2, .5, 'light', rot=(0, 0, a), at=(0, 0, 0))
    if k % 2: box(b, 0, 11.6, 0, 1.4, 3.6, 1.4, 'horn', rot=(0, 0, a), at=(0, 0, 0))
box(b, 0, -7, .2, 2, 14, 1.8, 'light'); box(b, 0, -3.4, .8, 1, 7, 1.6, 'abyss')
for q in (-1, 1):
    box(b, q * 3.4, 1.4, 0, 7.6, 1.6, 2, 'abyss', art='chip', rot=(0, 0, q * 26)); box(b, q * 3.4, -3, 0, 7.6, 1.6, 2, 'abyss', art='chip', rot=(0, 0, -q * 26))
    lock(b, q * 6.4, 8.4, 0, -q * 34, 11, 3, 2.8, 'horn', curl=q * 30, n=3)
box(b, 0, -1, -4.4, 2.4, 2.4, 8, 'horn', art='chip')
finish(sys.argv[1], 'magic_kit_draft', 512)
