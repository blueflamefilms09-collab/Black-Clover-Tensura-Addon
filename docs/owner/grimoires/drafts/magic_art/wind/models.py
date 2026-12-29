import sys, numpy as np
sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
from spell_lib import *
import spell_lib as L
for k, c in {'white': '6E9C94 9CC8BC CCE9DE EEFFF7 FFFFFF', 'mint': '17493C 24705A 3AA87A 6EDCA2 B8F5D2', 'deep': '08261F 0F4036 1A5C4A 287A5E 3C9A74', 'ice': '2A4E78 4A7CAC 7EB4DA BCE4F4 F4FDFF',
             'spirit': '3E8A74 66B596 96DCB8 C8F4DC F0FFF6', 'hairg': '1C5E46 2E8A60 4EBA7C 86E29E C8FAC8', 'gold2': '6A5410 A08418 D4B82C F2DC58 FFF4A0', 'olive': '2E4A10 4C7018 74A026 A8D040 E0F878', 'eyeg': '083020 0C4A30 10603E 18784C 20905A'}.items():
    R[k] = np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in c.split()], float)

# ---- the great white bow: in the y-z plane, the arrow leaves along +z; grip at the middle
model('wind_bow')
root = bone('grip', -1, 0, 0, 0); up = bone('up', root, 0, 3, 0); dn = bone('down', root, 0, -3, 0)
box(root, 0, -5, 0, 5, 10, 5.4, 'deep', art='bands'); box(root, 0, -1.8, 2, 6.4, 3.6, 3.4, 'gold2', art='gem')
for s, j in ((1, up), (-1, dn)):
    def limb(y, h, z, w, d, mat, ang, art=None):
        box(j, 0, y if s > 0 else -y - h, z, w * 1.5, h, d * 1.3, mat, rot=(s * ang, 0, 0), art=art)
    limb(4, 9, -.6, 3.4, 4.4, 'white', -12, 'plate'); limb(12, 9, -3.4, 3, 4, 'white', -24, 'plate'); limb(19.5, 8, -7.4, 2.6, 3.4, 'white', -36); limb(26, 7, -11.6, 2, 2.6, 'white', -40); limb(31, 6, -12.4, 1.6, 2, 'mint', 18); limb(35, 5, -9.6, 1.2, 1.4, 'mint', 40)
    # wind wings growing off the back of the limbs
    for k, (y, l) in enumerate(((5, 12), (10, 10), (15, 8), (20, 6))):
        limb(y, 2.6, 1.6 - k * 1.6 + l / 2, 1.2, l, 'mint' if k % 2 else 'white', -30 - 6 * k)

# ---- the hawk of wind: front +z, wings along x
model('wind_hawk')
b = bone('body', -1, 0, 0, 0)
box(b, 0, -4, 0, 9, 8, 16, 'white', art='feather'); box(b, 0, -5, 4, 7.6, 4, 8, 'white'); box(b, 0, 2, -2, 7, 3, 12, 'mint', art='feather')
h = bone('head', b, 0, 1, 8)
box(h, 0, -1, 10, 7, 7, 7, 'white'); box(h, 0, 5, 9, 6, 1.6, 6, 'mint'); box(h, 0, 0, 14.6, 3, 3.4, 3.4, 'gold2'); box(h, 0, -1.6, 16, 2.4, 3, 1.8, 'gold2')
for s in (1, -1): box(h, s * 3.5, 2.4, 11.6, .8, 1.8, 1.8, 'eyeg'); box(h, s * 3.3, 4.0, 11.4, 1.4, 1, 4, 'deep')
t = bone('tail', b, 0, 0, -8)
for k in (-2, -1, 0, 1, 2): box(t, k * 3.4, -1 - abs(k) * .3, -16 + abs(k) * 1.4, 3.2, 1.4, 16 - abs(k) * 2, 'white' if k % 2 == 0 else 'mint', rot=(0, k * 9, 0), at=(0, 0, -8), art='feather')
for s in (1, -1):
    w = bone('wing', b, s * 4, 2, 2); w2 = bone('tip', w, s * 22, 2, 2)
    box(w, s * 13, 1, 4, 18, 3, 6, 'white', art='plate')
    for k in range(5): box(w, s * (6.5 + k * 3.8), 1.6, -3 - k * .5, 4, 1.4, 10 + k, 'white', art='feather'); box(w, s * (6.5 + k * 3.8), 1.7, -9 - k, 3.6, 1.3, 3, 'mint', art='feather')
    box(w2, s * 30, 1.2, 4.2, 16, 2.4, 4.6, 'white', art='plate')
    for k in range(6):
        l = 13 + k * 2.6
        box(w2, s * (24 + k * 3.6), 1.4, 2 - l / 2, 3.8, 1.2, l, 'white', rot=(0, -s * (6 + k * 9), 0), at=(s * (24 + k * 3.6), 1.4, 2), art='feather')
        box(w2, s * (24 + k * 3.6), 1.5, 2 - l, 3.2, 1.1, 3.4, 'mint' if k < 4 else 'deep', rot=(0, -s * (6 + k * 9), 0), at=(s * (24 + k * 3.6), 1.4, 2), art='feather')
    box(b, s * 2.4, -7, -1, 1.6, 3.4, 1.6, 'gold2'); box(b, s * 2.4, -8, .8, 2.6, 1.2, 4, 'gold2')

# ---- the ark of wind: front +z, deck at y 0
model('wind_ark')
a = bone('hull', -1, 0, 0, 0)
for z, w, y in ((-24, 20, -1), (-12, 25, -2), (0, 27, -2), (12, 24, -2), (22, 18, -1), (30, 11, 0)):
    box(a, 0, y - 3, z, w, 3, 12 if z < 22 else 9, 'white', art='plates'); box(a, 0, y - 7, z, w * .72, 4, 11 if z < 22 else 8, 'mint', art='plates'); box(a, 0, y - 10, z, w * .38, 3, 9 if z < 22 else 6, 'deep')
    for s in (1, -1): box(a, s * (w / 2 + .4), y - .4, z, 1.8, 3.4, 12 if z < 22 else 9, 'mint', art='bands')
# stern, raised, open in the middle
for s in (1, -1): box(a, s * 8.4, 0, -29, 3, 6, 4, 'white', art='plate'); box(a, s * 8.4, 6, -30, 2, 3, 2, 'gold2', art='gem')
box(a, 0, -1, -30, 16, 4, 3, 'white', art='plates')
# the prow: a neck that curls up into a bird's head
for y, z, hh, dd in ((-2, 35, 7, 5), (3, 38, 8, 4), (9, 40, 8, 3.6)): box(a, 0, y, z, 3.6, hh, dd, 'white', art='plate')
box(a, 0, 15, 41, 4.6, 5.4, 7, 'white'); box(a, 0, 16, 46, 2.4, 2.4, 4, 'gold2'); box(a, 0, 19.6, 38, 2, 3, 7, 'mint', rot=(28, 0, 0))
for s in (1, -1): box(a, s * 2.4, 17.6, 42.4, .8, 1.6, 1.6, 'eyeg')
# mast and square sail toward the front, high so that the eyes pass under it
m_ = bone('sail', a, 0, 0, 24)
box(m_, 0, 0, 24, 2.4, 48, 2.4, 'deep', art='bands'); box(m_, 0, 44, 24.6, 30, 2, 2, 'gold2', art='bands'); box(m_, 0, 25, 24.6, 26, 1.6, 1.6, 'gold2', art='bands')
for k in range(5):
    z = 25.6 + (1.4, 3.2, 3.8, 3.2, 1.4)[k]
    box(m_, -11.2 + k * 5.6, 26.6, z, 5.8, 17.4, 1.2, 'white' if k != 2 else 'mint', art='fold' if k != 2 else 'plate')
# great wing-oars to the sides
for s in (1, -1):
    w = bone('wing', a, s * 13, -1, 0)
    box(w, s * 24, -1, 6, 24, 2, 3.4, 'mint', art='plate')
    for k in range(6):
        l = 9 + k * 2.6
        box(w, s * (16 + k * 4.4), -1.4, 5 - l / 2, 4, 1, l, 'white' if k % 2 else 'mint', rot=(0, -s * (8 + k * 6), 0), at=(s * (16 + k * 4.4), -1, 5), art='feather')

# ---- a sword of wind (Wintry Wind, the shower): lies along +z, point forward, guard at the origin
model('wind_sword')
g = bone('sword', -1, 0, 0, 0)
box(g, 0, -1, -7, 2, 2, 7, 'deep', art='bands'); box(g, 0, -1.6, -9, 3.2, 3.2, 2.4, 'mint', art='gem'); box(g, 0, -5.5, 0, 2.8, 11, 2, 'mint', art='plate')
box(g, 0, -2.5, 14, 1.2, 5, 24, 'white', art='plate'); box(g, 0, -1.7, 29, 1, 3.4, 6, 'white'); box(g, 0, -.8, 33.4, .8, 1.6, 3, 'white'); box(g, 0, -.6, 13, 1.8, 1.2, 22, 'mint')

# ---- the sword of Zephyr: green, a hilt of crosses and wings; lies along +z
model('wind_zephyr')
g = bone('sword', -1, 0, 0, 0)
box(g, 0, -1.2, -10, 2.4, 2.4, 10, 'deep', art='bands'); box(g, 0, -1, -15, 2, 2, 5, 'gold2'); box(g, 0, -1, -13.6, 6, 2, 2, 'gold2')
box(g, 0, -2.2, 1.5, 6, 4.4, 4.4, 'gold2', art='gem')
for s in (1, -1):
    box(g, s * 6, -1, 1, 6, 2, 2.4, 'gold2', art='plate'); box(g, s * 8, -1, 3.4, 2, 2, 7, 'gold2'); box(g, s * 8, -1, -2.4, 2, 2, 4.4, 'gold2')
    for k, (x, z, l) in enumerate(((11, 0, 10), (14.5, -2, 9), (17.5, -4.5, 7))): box(g, s * x, -.5, z - 3, 3.6, 1, l, 'spirit' if k % 2 else 'white', rot=(0, s * (28 + k * 16), 0), at=(s * x, 0, z + 2), art='feather')
box(g, 0, -.8, 22, 7.6, 1.6, 36, 'mint', art='plate'); box(g, 0, -1.1, 21, 2, 2.2, 32, 'spirit'); box(g, 0, -.7, 43, 5.6, 1.4, 7, 'mint'); box(g, 0, -.6, 48.4, 3.4, 1.2, 4.4, 'spirit'); box(g, 0, -.5, 52, 1.6, 1, 3, 'white')
for s in (1, -1): box(g, s * 3.9, -.5, 22, .8, 1, 36, 'white')

# ---- the halberd of Boreas: the shaft along +y, the axe to +z
model('wind_halberd')
g = bone('pole', -1, 0, 0, 0)
box(g, 0, -20, 0, 2.2, 54, 2.2, 'deep', art='bands'); box(g, 0, -24, 0, 3.4, 4, 3.4, 'ice', art='gem'); box(g, 0, 32, 0, 4, 5, 4, 'gold2', art='gem')
box(g, 0, 37, 0, 1.6, 14, 4, 'ice', art='plate'); box(g, 0, 51, 0, 1.2, 5, 2.4, 'white'); box(g, 0, 56, 0, .8, 4, 1.2, 'white')
for y, h_, x, d in ((24, 3, 5, 7), (27, 4, 8, 13), (31, 8, 9.5, 16), (39, 4, 8, 13), (43, 3, 6, 8), (20, 5, 3.4, 3)):
    box(g, x, y, 0, d, h_, 1.6, 'ice', rot=(0, 45, 0), at=(0, y, 0)); box(g, x + d / 2 + .8, y, 0, 1.6, h_, 1.1, 'white', rot=(0, 45, 0), at=(0, y, 0))
for y, h_, x, d in ((30, 6, -5, 7), (32, 2.6, -11, 6), (32.8, 1.2, -15, 3)): box(g, x, y, 0, d, h_, 1.6, 'ice', rot=(0, 45, 0), at=(0, y, 0))
for s in (1, -1):
    for k in range(3): box(g, -1, 30 - k * 4, s * (3 + k * 2), 1.4, 9 - k * 2, 2, 'white' if k % 2 else 'ice', rot=(s * (30 + k * 18), 0, 0), at=(0, 34, s * 1.5))

# ---- the wind spirit, a small winged girl: front +z, feet at y 0
def fairy(skin, hair, dress, trim, wing, long_hair):
    b = bone('body', -1, 0, 9, 0)
    box(b, 0, 8, 0, 5, 6, 3, dress, art='bands'); box(b, 0, 5, 0, 6.6, 3.4, 4.4, dress); box(b, 0, 3.6, 0, 7.4, 1.6, 5, trim); box(b, 0, 13.4, 0, 2, 1.4, 2, skin)
    h = bone('head', b, 0, 15, 0)
    box(h, 0, 14.6, 0, 8, 8, 7, skin)
    for s in (1, -1): box(h, s * 2, 17, 3.6, 1.8, 2.4, .6, 'eyeg'); box(h, s * 1.7, 18.4, 3.9, .7, .8, .3, 'white'); box(h, s * 5.2, 17.2, 0, 3, 1.4, 1.2, skin, rot=(0, 0, s * 24), at=(s * 4, 17.6, 0)); box(h, s * 4.3, 14, 1.6, 1.6, 7, 3, hair, art='feather')
    box(h, 0, 17.6, 3.4, 1.4, .1, .2, skin); box(h, 0, 15.6, 3.6, 2, .8, .4, 'deep')
    box(h, 0, 22.2, -.2, 8.8, 2, 8, hair); box(h, 0, 20.4, 3.6, 8.6, 2.4, 1, hair, art='feather'); box(h, 0, 14, -4, 8.8, 9, 1.6, hair, art='feather'); box(h, 1.6, 23.8, 1, 3, 2, 3, hair, rot=(0, 0, -26))
    hr = bone('hair', h, 0, 20, -4)
    if long_hair:
        for k, (x, l) in enumerate(((-3, 16), (0, 21), (3, 17))): box(hr, x, 20 - l, -5.4 - k % 2, 3.6, l, 2, hair, art='feather'); box(hr, x * 1.3, 18 - l - 7, -5.4, 2.4, 8, 1.6, trim if k == 1 else hair, rot=(8, 0, x * 4), at=(x, 20 - l, -5.4))
    else:
        for x in (-2.6, 2.6): box(hr, x, 12, -5.2, 3.4, 9, 2, hair, rot=(14, 0, x * 5), at=(x, 21, -4.4), art='feather')
    for s in (1, -1):
        a = bone('arm', b, s * 3.4, 13, 0)
        box(a, s * 4, 8, 0, 1.8, 6, 1.8, skin); box(a, s * 4, 12, 0, 2.4, 2.4, 2.4, dress)
    for s in (1, -1):
        g = bone('leg', b, s * 1.4, 5, 0)
        box(g, s * 1.5, -1, 0, 2, 6, 2, skin); box(g, s * 1.5, -2, .4, 2.3, 2.4, 3, trim)
    for s in (1, -1):
        w = bone('wing', b, s * 1.5, 12, -2)
        for k, (ang, l, wd) in enumerate(((38, 16, 3.6), (8, 13, 3.2), (-30, 10, 2.6))):
            box(w, s * (2 + l / 2), 12 - wd / 2 - k, -2.6 - k * .3, l, wd, .6, wing if k != 1 else 'white', rot=(0, 0, s * ang), at=(s * 2, 12 - k, -2.6), art='feather')
model('wind_sylph'); fairy('spirit', 'hairg', 'white', 'mint', 'spirit', False)
model('wind_sister'); fairy('spirit', 'gold2', 'olive', 'white', 'spirit', True)

finish(sys.argv[1], 'magic_kit_draft', 512)
