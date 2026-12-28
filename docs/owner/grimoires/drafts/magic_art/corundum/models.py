"""Corundum Magic figures (own designs, blocky): the bastion's tower and wall, and the Ideal Closer armour. Run: bv/bin/python -W ignore models.py out"""
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1                                                                  # 16 units = a block, one texel a pixel of it

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['ruby'] = ramp('3A0414 700A28 A81238 DA2448 FF5C74 FFC0CA')
R['sapph'] = ramp('060E38 0C2066 1638A0 2660DC 5C9CFF C4E0FF')
R['corstone'] = ramp('20203A 36375A 55577E 7C7FA8 A6AACE D2D6EE')        # raw corundum: lavender grey
R['cordeep'] = ramp('0C0A1C 141230 201E44 2E2C58 403E70')

def cube(b, x, y, z, w, h, d, mat, art='plate', rot=(0, 0, 0), at=None): box(b, x, y - h / 2, z, w, h, d, mat, rot=rot, at=at, art=art)      # y = middle
def jewel(b, x, y, z, w, h, d, mat, rot=(0, 0, 0)):      # a six-sided stud: two boxes crossed
    for a in (-30, 30): cube(b, x, y, z, w, h, d, mat, art='chip', rot=(rot[0], rot[1], rot[2] + a))
def spike(b, x, y, z, w, h, mat, lean=(0, 0, 0)):        # a blocky crystal: a shaft and two smaller steps, leaning about its foot
    at = (x, y, z)
    for q, f, l in ((1.0, 0, .62), (.68, .62, .22), (.36, .84, .18)):
        cube(b, x, y + h * (f + l / 2), z, w * q, h * l, w * q, mat, art='chip', rot=lean, at=at)

# ---------------------------------------------------------------- a bastion tower, 3.4 blocks high, its foot at 0, front +z
model('corundum_tower')
t = bone('tower', -1, 0, 0, 0)
cube(t, 0, 3, 0, 24, 6, 24, 'cordeep'); cube(t, 0, 22, 0, 18, 32, 18, 'corstone'); cube(t, 0, 40, 0, 23, 5, 23, 'corstone')
for x in (-9, 9):
    for z in (-9, 9):
        cube(t, x, 45.5, z, 5.5, 6, 5.5, 'corstone'); spike(t, x, 48, z, 4.2, 10, 'ruby' if x * z > 0 else 'sapph', lean=(z, 0, -x))
jewel(t, 0, 27, 9.4, 7, 9, 1.4, 'ruby'); spike(t, 0, 42, 0, 9, 18, 'sapph')
for x in (-9.6, 9.6): cube(t, x, 20, 0, 1.6, 22, 5, 'sapph', art='chip')
spike(t, -11, 4, 9, 6, 16, 'ruby', lean=(20, 0, 22)); spike(t, 11, 4, 9, 5, 12, 'sapph', lean=(24, 0, -26))

# ---------------------------------------------------------------- a stretch of its wall, 3.6 blocks long (along x), 1.3 high
model('corundum_rampart')
w = bone('wall', -1, 0, 0, 0)
cube(w, 0, 2, 0, 58, 4, 11, 'cordeep'); cube(w, 0, 10, 0, 58, 13, 7, 'corstone'); cube(w, 0, 17.5, 0, 58, 2.5, 9, 'corstone')
for k, x in enumerate((-23, -8, 8, 23)): cube(w, x, 21.5, 0, 8, 6, 8, 'ruby' if k % 2 else 'sapph', art='chip')
for k, x in enumerate((-15, 0, 15)): jewel(w, x, 10, 3.8, 6, 7, 1.2, 'sapph' if k % 2 else 'ruby')

# ---------------------------------------------------------------- the Ideal Closer: a larger body of corundum round its user; the middle is left open
model('corundum_closer')
root = bone('root', -1, 0, 0, 0)
helm = bone('helm', root, 0, 36, 0)                                      # 1
pr = bone('pauldR', root, -19, 31, -1); ar = bone('armR', pr, -21, 29, -1)      # 2 3
pl = bone('pauldL', root, 19, 31, -1); al = bone('armL', pl, 21, 29, -1)        # 4 5
gr = bone('legR', root, -12, 22, -2); gl = bone('legL', root, 12, 22, -2)        # 6 7
# the yoke across the shoulders (above the user's head) and the helm on it, a Y-shaped opening for eyes and mouth
cube(helm, 0, 36.5, -5, 27, 4.4, 8, 'corstone'); cube(helm, 0, 36.5, -9.4, 10, 6, 1.4, 'ruby', art='chip')
cube(helm, 0, 46, -1, 17, 15, 15, 'corstone'); cube(helm, 0, 54.6, -1, 13, 3, 12, 'corstone'); cube(helm, 0, 38.6, 0, 13, 3, 12, 'cordeep')
for a in (-1, 1):
    cube(helm, a * 3.6, 48.4, 7, 7.4, 2.6, 1, 'cordeep', art='chip', rot=(0, 0, a * 24)); cube(helm, a * 3.6, 48.4, 7.6, 4.6, 1.2, .8, 'ruby', art=None, rot=(0, 0, a * 24))
    cube(helm, a * 9.4, 45, -1, 2.4, 9, 9, 'sapph', art='chip'); spike(helm, a * 6, 54, -2, 4.6, 13, 'sapph', lean=(-14, 0, a * -28))
    jewel(helm, a * 4, 46, -9, 5, 6, 1.4, 'ruby' if a > 0 else 'sapph')
cube(helm, 0, 43, 7, 2.8, 8.4, 1, 'cordeep', art='chip'); cube(helm, 0, 43, 7.6, 1.2, 6.4, .8, 'ruby', art=None); spike(helm, 0, 55, 1, 5.4, 12, 'ruby', lean=(-6, 0, 0))
for s, p, a in ((-1, pr, ar), (1, pl, al)):
    main, other = ('ruby', 'sapph') if s < 0 else ('sapph', 'ruby')
    cube(p, s * 20, 34, -1, 15, 11, 16, 'corstone', rot=(0, 0, s * -14)); cube(p, s * 21.5, 40, -1, 11, 3, 13, 'cordeep', rot=(0, 0, s * -14))
    jewel(p, s * 20, 33.5, 7.4, 7, 7, 1.4, main); jewel(p, s * 20, 33.5, -9.4, 7, 7, 1.4, main)
    spike(p, s * 21, 39, -3, 6.5, 15, main, lean=(-12, 0, s * -22)); spike(p, s * 26, 37, 2, 4.6, 12, other, lean=(8, 0, s * -54))
    cube(p, s * 13, 27, -5, 6, 13, 7, 'corstone', rot=(0, 0, s * 16)); cube(p, s * 11.5, 19, -4, 7, 4, 9, main, art='chip')       # the flank under the shoulder
    cube(a, s * 27, 27, -1, 8, 13, 8, 'cordeep', rot=(0, 0, s * 46)); cube(a, s * 33, 21, 0, 11, 8, 11, main, art='chip')
    cube(a, s * 35, 16, 5, 12, 12, 12, 'corstone', rot=(-22, 0, s * 8)); jewel(a, s * 41.4, 17, 5, 1.4, 7, 6, other)
    cube(a, s * 35.5, 9, 14, 17, 13, 15, 'corstone', rot=(-12, 0, 0)); cube(a, s * 35.5, 16.4, 13, 12, 2.6, 10, main, art='chip', rot=(-12, 0, 0))
    for k in range(4): jewel(a, s * (29.5 + k * 4), 9.6, 22.4, 3.4, 6, 4, main if k % 2 == 0 else other)
    jewel(a, s * 35.5, 10, 5.6, 7, 7, 2, main); cube(a, s * 26, 8, 15, 4, 5, 9, 'cordeep')
for s, g in ((-1, gr), (1, gl)):
    main, other = ('sapph', 'ruby') if s < 0 else ('ruby', 'sapph')
    cube(g, s * 12.5, 18, -2, 7, 10, 8, 'cordeep', rot=(0, 0, s * 8)); cube(g, s * 13.5, 9, -2, 10, 12, 11, 'corstone'); cube(g, s * 14, 2.5, 0, 12, 5, 15, 'corstone')
    jewel(g, s * 13.5, 11, 4, 5.5, 8, 1.6, main); spike(g, s * 18, 13, -2, 4.6, 10, other, lean=(0, 0, s * -36)); cube(g, s * 13.5, 16, -2, 11, 2.6, 12, main, art='chip')

finish(sys.argv[1], 'magic_kit_draft', 512)
