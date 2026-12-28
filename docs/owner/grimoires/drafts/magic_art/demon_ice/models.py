"""Demon Ice figures (own designs, blocky): horned frost skull, barbed splinter, horned lance, biting jaws, a great fang, a clawed arm, the black comet, a thorn tree of ice, a horn.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.1

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['bice'] = ramp('03040C 080C1E 101838 1A2858 2A4288 4668B8')       # black glassy ice
R['deep'] = ramp('0A1440 122470 1C3CA8 2C5CD8 4C84F4 80B0FF')       # the royal blue under it
R['rime'] = ramp('4A78B8 70A4DC 9CCCF4 C8E8FF EAF8FF FFFFFF')       # frost and tooth
R['seam'] = ramp('2A56E0 3A72FF 62A0FF 98C8FF CCE6FF FFFFFF')       # light in the cracks
R['maw'] = ramp('010106 030410 060820 0A0E30 101640')

def rot_to(d, twist=45):
    d = V(d).normalized(); q = V((0, 1, 0)).rotation_difference(d)
    m = q.to_matrix() @ Euler((0, math.radians(twist), 0)).to_matrix()
    return tuple(math.degrees(a) for a in m.to_euler('XYZ'))

def seg(b, p0, p1, w, mat, art='chip', twist=45):
    """one square bar from p0 to p1, turned on its edge"""
    p0, p1 = V(p0), V(p1); c = (p0 + p1) / 2; l = (p1 - p0).length
    box(b, c.x, c.y - l / 2, c.z, w, l, w, mat, rot=rot_to(p1 - p0, twist), art=art)

def spike(b, pts, w0, mat='bice', tip='rime', n=None):
    """a tapering crystal through the points, the last piece a pale point"""
    k = len(pts) - 1
    for i in range(k):
        w = w0 * (1 - i / k * .72)
        a, c = V(pts[i]), V(pts[i + 1]); e = (c - a).normalized()
        seg(b, a - e * w * .25, c, w, tip if i == k - 1 and tip else mat)

def cube(b, x, y, z, w, h, d, mat, art='chip', rot=(0, 0, 0), at=None): box(b, x, y - h / 2, z, w, h, d, mat, rot=rot, at=at, art=art)

# ---------------------------------------------------------------- the frost skull: a horned beast, snout to +z, the jaw on its own joint
model('demon_ice_head')
s = bone('skull', -1, 0, 0, 0); j = bone('jaw', s, 0, -2.5, -3)
cube(s, 0, 1.6, -1.5, 13, 8, 9, 'bice'); cube(s, 0, .2, 5.6, 8.4, 4.4, 7, 'bice'); cube(s, 0, 1.6, 9.6, 5, 2.6, 2.4, 'deep')
cube(s, 0, 4.6, 1.8, 14, 2.2, 3.4, 'deep', rot=(18, 0, 0)); cube(s, 0, 6.2, -2, 6, 2, 7, 'deep'); cube(s, 0, -2.4, -4, 9, 3, 4, 'bice')
for a in (-1, 1):
    cube(s, a * 3.9, 2.3, 3.2, 3.4, 2.4, .8, 'maw'); cube(s, a * 3.7, 2.2, 3.75, 2.6, 1.2, .5, 'seam', art=None, rot=(0, 0, a * 14))
    spike(s, [(a * 5.6, 4.4, -1), (a * 11, 7.5, -3), (a * 14, 13, -2.6), (a * 13.2, 19, .6)], 3.8)
    spike(s, [(a * 6.4, 1, -3), (a * 10.6, -.6, -7), (a * 12.4, .4, -12)], 2.8)
    spike(s, [(a * 2.6, 6, -4), (a * 4.2, 9.6, -8), (a * 4.6, 12, -13)], 2.4)
    for z, l in ((2.8, 3.6), (5.6, 2.6), (8.2, 4.2)): spike(s, [(a * 3.3, -1.4, z), (a * 3.2, -1.4 - l, z + .4)], 1.7, tip='rime')
    cube(s, a * 6.6, -.6, 0, 1.6, 4, 5, 'deep', rot=(0, 0, a * 16))
    cube(j, a * 3.9, -4.6, 1, 1.8, 2.6, 8, 'bice')
    for z, l in ((3.6, 2.6), (6.6, 3.6)): spike(j, [(a * 3.1, -4.4, z), (a * 3.1, -4.4 + l, z + .3)], 1.5, tip='rime')
cube(j, 0, -5.2, 3, 7.4, 2, 9.6, 'bice'); cube(j, 0, -4.1, 2.4, 4.6, .8, 7, 'maw'); spike(j, [(0, -6, 6.6), (0, -8.6, 9), (0, -10, 12)], 2.2)

# ---------------------------------------------------------------- a splinter of cursed ice, point to +z, barbed
model('demon_ice_splinter')
b = bone('splinter', -1, 0, 0, 0)
spike(b, [(0, 0, -2), (0, 0, 6), (0, 0, 14)], 4.2); spike(b, [(0, 0, -1), (0, 0, -9)], 3.4, tip=None)
for a in (-1, 1): spike(b, [(a * 1.2, 0, 1), (a * 4.4, a * .6, -3), (a * 5.6, a * 1.2, -8)], 1.9)
spike(b, [(0, 1.4, -2), (0, 4.6, -7)], 1.6)
seg(b, (0, 0, -6), (0, 0, 7), 1.2, 'seam', art=None, twist=0); cube(b, 0, 0, 0, 5.2, .5, 1.4, 'seam', art=None); cube(b, 0, 0, 0, .5, 5.2, 1.4, 'seam', art=None)

# ---------------------------------------------------------------- the piercing lance: point to +z at 40, horns sweeping back from the guard, the butt at -30
model('demon_ice_lance')
b = bone('lance', -1, 0, 0, 0)
spike(b, [(0, 0, 6), (0, 0, 24), (0, 0, 42)], 6.4); spike(b, [(0, 0, -30), (0, 0, -8), (0, 0, 8)], 3.0, tip=None)
for z in (-22, -15): cube(b, 0, 0, z, 3.8, 3.8, 1.4, 'deep', rot=(0, 0, 45))
cube(b, 0, 0, 6, 6.4, 6.4, 3.6, 'deep', rot=(0, 0, 45)); cube(b, 0, 0, 8.1, 2.2, 2.2, .8, 'seam', art=None, rot=(0, 0, 45))
for a in (-1, 1):
    spike(b, [(a * 2.4, 0, 6), (a * 8.5, 0, 6.5), (a * 12.6, 0, 1), (a * 13, 0, -9)], 3.2)
    spike(b, [(0, a * 2.4, 6), (0, a * 7, 4), (0, a * 8.6, -4)], 2.4)
    spike(b, [(a * 1.6, 0, 16), (a * 5.6, 0, 12), (a * 6.6, 0, 6)], 2.2)
    cube(b, a * 1.9, 0, 17, .5, .9, 16, 'seam', art=None); cube(b, 0, a * 1.9, 17, .9, .5, 16, 'seam', art=None)
spike(b, [(0, 0, -30), (0, 0, -38)], 4)

# ---------------------------------------------------------------- jaws: two halves hinged at the back, teeth toward each other, snout to +z
model('demon_ice_jaw')
u = bone('up', -1, 0, 0, -8); d = bone('lo', -1, 0, 0, -8)
for bn, s in ((u, 1), (d, -1)):
    cube(bn, 0, s * 4.2, -5, 14, 3.6, 7, 'bice'); cube(bn, 0, s * 4, 2.5, 11, 3, 9, 'bice'); cube(bn, 0, s * 3.8, 9, 7, 2.6, 5, 'bice'); cube(bn, 0, s * 6.4, -3, 7, 1.6, 9, 'deep')
    cube(bn, 0, s * 2.3, 2, 8.4, .8, 16, 'maw'); cube(bn, 0, s * 5.7, 4, 1.4, .6, 9, 'seam', art=None)
    for a in (-1, 1):
        for z, l, x in ((-4, 2.6, 6), (1, 3.2, 4.8), (5.5, 2.6, 4.2)): spike(bn, [(a * x, s * 2.6, z), (a * (x - .3), s * (2.6 - l), z + .5)], 1.8, tip='rime')
        spike(bn, [(a * 2.6, s * 2.8, 10.4), (a * 2.5, s * -2.6, 11.6)], 2.3, tip='rime')
        spike(bn, [(a * 5, s * 5, -6), (a * 9.4, s * 8.4, -10), (a * 10, s * 13, -11)], 2.8)
        cube(bn, a * 4.6, s * 6.1, -1.4, 2.6, 1.2, 2.2, 'seam', art=None, rot=(0, 0, a * s * -16))

# ---------------------------------------------------------------- one great fang, curving, its point to +z
model('demon_ice_fang')
b = bone('fang', -1, 0, 0, 0)
spike(b, [(0, -1.5, -8), (0, 2.4, -2), (0, 3, 5), (0, .8, 11), (0, -3.4, 15)], 6.6)
cube(b, 0, -1.8, -8.4, 8, 7.4, 4, 'maw', rot=(-32, 0, 0)); cube(b, 0, -1.6, -6.8, 8.8, 8.2, 1.4, 'deep', rot=(-32, 0, 0))
for a in (-1, 1):
    spike(b, [(a * 2.6, -1, -7), (a * 6.4, 1.4, -10), (a * 7.4, 4.4, -14)], 2.4)
    seg(b, (a * 2.6, 1.6, -3), (a * 2.1, 2.6, 6), .9, 'seam', art=None, twist=0)

# ---------------------------------------------------------------- the clawed arm: wrist at 0, fingers to +z, two joints a finger
model('demon_ice_hand')
p = bone('palm', -1, 0, 0, 0)
cube(p, 0, 0, 3.5, 11, 4.6, 7, 'bice'); cube(p, 0, 2.6, 3.5, 7, 1.4, 5, 'deep'); cube(p, 0, 0, -3, 7, 5.6, 6, 'bice'); cube(p, 0, 0, -10, 5.6, 4.6, 8, 'maw'); cube(p, 0, 0, -16.5, 4, 3.4, 5, 'maw')
cube(p, 0, 3.5, 3.5, 1.2, .6, 5.4, 'seam', art=None)
for a in (-1, 1): spike(p, [(a * 3, 2, -2), (a * 5.6, 5.4, -8), (a * 6, 7, -14)], 2.2); spike(p, [(a * 2.4, -1.6, -8), (a * 4, -3, -14)], 1.8)
spike(p, [(0, 2.8, -1), (0, 7, -5), (0, 9, -11)], 2.4)
for i, x in enumerate((-4.2, -1.4, 1.4, 4.2)):
    a1 = bone('f%da' % i, p, x, 0, 7); a2 = bone('f%db' % i, a1, x * 1.18, 0, 13)
    seg(a1, (x, 0, 6.6), (x * 1.18, 0, 13.2), 2.5, 'bice'); cube(a1, x * 1.18, 0, 13, 2.9, 2.9, 1.8, 'deep')
    spike(a2, [(x * 1.18, 0, 13), (x * 1.26, -.2, 18), (x * 1.3, -2.4, 22.4)], 2.4)
t1 = bone('ta', p, -5.5, -.5, 2); t2 = bone('tb', t1, -9.5, -1, 6)
seg(t1, (-5, -.5, 1.6), (-9.6, -1, 6.2), 2.8, 'bice'); spike(t2, [(-9.6, -1, 6.2), (-10.6, -1.6, 11), (-9, -3.4, 14.6)], 2.6)

# ---------------------------------------------------------------- the black comet: a jagged boulder of dark ice, seams lit, horns out of it
model('demon_ice_comet')
b = bone('rock', -1, 0, 0, 0)
cube(b, 0, 0, 0, 13, 13, 13, 'bice'); cube(b, 0, 0, 0, 11, 11, 11, 'deep', rot=(45, 0, 45)); cube(b, 0, 0, 0, 12, 12, 12, 'bice', rot=(30, 45, 10))
for k, d in enumerate(((1, .9, .2), (-1, .7, .5), (.2, 1, -.9), (-.6, -.3, 1), (.9, -.5, .7), (-1, -.4, -.6), (.4, -1, -.2), (.5, .2, 1), (-.2, .5, -1), (1, -.1, -.6))):
    d = V(d).normalized(); spike(b, [d * 5, d * (10 + k % 3 * 2.4), d * (14 + k % 3 * 3.6)], 4.4)
for a in (-1, 1): cube(b, a * 6.7, 0, 0, .5, 9, 1.2, 'seam', art=None, rot=(34, 0, 0)); cube(b, 0, a * 6.7, 0, 1.2, .5, 9, 'seam', art=None, rot=(0, 28, 0)); cube(b, 0, 0, a * 6.7, 9, 1.2, .5, 'seam', art=None, rot=(0, 0, 40))

# ---------------------------------------------------------------- a thorn tree of black ice: foot at 0, antler branches
model('demon_ice_tree')
b = bone('tree', -1, 0, 0, 0)
spike(b, [(0, -1, 0), (1.4, 11, .6), (-1, 22, -.8), (.8, 33, .4), (0, 44, 0)], 6.4, tip='deep')
for y, a, l, w in ((12, 0, 13, 3.4), (20, 2.4, 14, 3.2), (27, 4.4, 11, 2.8), (33, 1.2, 9, 2.4)):
    c, s = math.cos(a), math.sin(a)
    spike(b, [(0, y, 0), (c * l * .55, y + l * .28, s * l * .55), (c * l * .8, y + l * .9, s * l * .8)], w, tip='deep')
    spike(b, [(c * l * .55, y + l * .28, s * l * .55), (c * l, y + l * .24, s * l)], w * .6, tip='deep')
for k in range(5):
    a = k * 1.256 + .4; spike(b, [(math.cos(a) * 2, -1, math.sin(a) * 2), (math.cos(a) * 7, 2.6, math.sin(a) * 7), (math.cos(a) * 9, 7, math.sin(a) * 9)], 3.2)
seg(b, (1.4, 4, 3.2), (.4, 16, 3), .8, 'seam', art=None, twist=0)

# ---------------------------------------------------------------- one horn: foot at 0, up and forward to +z
model('demon_ice_horn')
b = bone('horn', -1, 0, 0, 0)
spike(b, [(0, -1, 0), (0, 7, -2.6), (0, 14, -2), (0, 19.6, 1.8), (0, 22, 7)], 7)
for y, z, w in ((3, -1.2, 7), (9, -2.5, 5.6)): cube(b, 0, y, z, w, 1.2, w, 'deep', rot=(-14, 45, 0))
seg(b, (0, 3, 2.6), (0, 13, 1), .9, 'seam', art=None, twist=0)

finish(sys.argv[1], 'magic_kit_draft', 512)
