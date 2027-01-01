"""Spatial Magic figures (own designs, blocky): an angel wing of space, one feather, the two leaves and the frame of the Door of Fate, the wall of the Red Room.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.25

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['hair'] = ramp('120A2E 24165A 3B2A86 5A46B4 8A70E0')              # night feathers
R['pelt'] = ramp('6A52C0 9274E8 B088FF D0B8FF F2EAFF FFFFFF')        # their lit edges
R['stone'] = ramp('1A1630 2A2448 403866 5A5086 7C72AA A8A0CE')       # the frame of the door
R['door'] = ramp('201448 30206A 463090 6448B4 8668D6')
R['gilt'] = ramp('8A5AE0 B088FF D8C4FF F2EAFF FFFFFF')
R['blood'] = ramp('3A040C 6E0A18 A81628 E02C3C FF6A6A')
R['dusk'] = ramp('14030A 26060F 400A18 5E1022 82182E')

# ---------------------------------------------------------------- one wing, the right one: shoulder at 0, reaching to +x
model('spatial_wing')
root = bone('root', -1, 0, 0, 0); mid = bone('mid', root, 11, 8, 0); tip = bone('tip', mid, 23, 12, 0)
def limb(b, x0, y0, x1, y1, th):
    l = math.hypot(x1 - x0, y1 - y0); a = math.degrees(math.atan2(y1 - y0, x1 - x0))
    box(b, (x0 + x1) / 2, (y0 + y1) / 2 - th / 2, 0, l + 1.5, th, th * .8, 'pelt', rot=(0, 0, a))
limb(root, 0, 0, 11, 8, 3.6); limb(mid, 11, 8, 23, 12, 3.2); limb(tip, 23, 12, 34, 9, 2.6)
def feather(b, x, y, l, w, lean, z, mat='hair'):
    """hangs from x, y; lean in degrees away from straight down towards +x"""
    at = (x, y, z); box(b, x, y - l * .78, z, w, l * .78, .9, mat, rot=(0, 0, lean), at=at, art='feather')
    box(b, x, y - l, z, w * .6, l * .24, .8, mat, rot=(0, 0, lean), at=at, art='feather')
for i in range(5):                                                     # secondaries under the arm
    f = (i + .4) / 5; feather(root, 11 * f, 8 * f, 11 + i * 1.3, 3.6, 4 + i * 4, -.4 - (i % 2) * .5)
for i in range(5):
    f = (i + .4) / 5; feather(mid, 11 + 12 * f, 8 + 4 * f, 16 + i * 1.2, 3.4, 22 + i * 7, -.5 - (i % 2) * .5)
for i, (l, a) in enumerate(((20, 52), (21, 66), (20, 78), (17, 90), (13, 102))):     # primaries fan out from the wrist
    f = (i + .3) / 5; feather(tip, 23 + 11 * f, 12 - 3 * f, l, 3.2, a, -.6 - (i % 2) * .5)
for i in range(4):                                                     # pale coverts on top
    f = (i + .5) / 4; feather(root, 11 * f, 8 * f + 1, 6.4, 3.6, 8 + i * 5, .9, 'pelt')
    feather(mid, 11 + 12 * f, 8 + 4 * f + .8, 7, 3.2, 28 + i * 9, .9, 'pelt')

# ---------------------------------------------------------------- one loose feather
model('spatial_feather')
b = bone('body', -1, 0, 0, 0)
box(b, 0, -5, 0, 3.4, 8, .8, 'hair', art='feather'); box(b, 0, 3, 0, 2, 3, .7, 'pelt', art='feather'); box(b, 0, -7, 0, .8, 3, .8, 'pelt')

# ---------------------------------------------------------------- the Door of Fate: frame (opening 28 wide, 46 high), a leaf hinged at x = 0
model('spatial_doorframe')
b = bone('body', -1, 0, 0, 0)
for s in (1, -1):
    for k in range(6): box(b, s * (18 + (k % 2) * .5), k * 7.6, 0, 7.4 - (k % 2), 7.6, 7.6 - (k % 2), 'stone', art='chip')
    box(b, s * 18, -2, 0, 11, 4, 11, 'stone', art='plate'); box(b, s * 18, 45.6, 0, 10, 4, 10, 'stone', art='plate')
    box(b, s * 18, 20, 4.2, 2.6, 2.6, .6, 'gilt', rot=(0, 0, 45), art='gem'); box(b, s * 18, 8, 4.2, 1.2, 8, .6, 'gilt'); box(b, s * 18, 30, 4.2, 1.2, 8, .6, 'gilt')
    box(b, s * 11, 49, 0, 11, 6, 7, 'stone', rot=(0, 0, s * -18), art='chip')
box(b, 0, 51, 0, 14, 7, 8, 'stone', art='plate'); box(b, 0, 52.5, 4.4, 4.4, 4.4, .8, 'gilt', rot=(0, 0, 45), art='gem')
for s in (1, -1): box(b, s * 12, 57, 0, 2.4, 6, 2.4, 'gilt', rot=(0, 0, s * -28))
box(b, 0, 59, 0, 2.6, 8, 2.6, 'gilt')

model('spatial_doorleaf')                                             # from the hinge at x 0 to the middle at x 14
b = bone('body', -1, 0, 0, 0)
box(b, 7, 0, 0, 13.6, 42, 2, 'door', art='plate'); box(b, 5.5, 42, 0, 10.6, 3.6, 2, 'door', art='plate'); box(b, 3, 45.4, 0, 5.6, 2.6, 2, 'door')
for z in (1.3, -1.3):
    for y in (4, 25): box(b, 7, y, z, 9, 15, .8, 'stone', art='plate')
    box(b, 7, 21, z, 13.6, 2, .9, 'gilt'); box(b, 11.6, 20.2, z * 1.5, 2.6, 2.6, .9, 'gilt', art='gem')
    box(b, 7, 30, z * 1.45, 4.6, 4.6, .6, 'gilt', rot=(0, 0, 45), art='gem')

# ---------------------------------------------------------------- the wall of the Red Room: a lattice 48 wide and high with a door that has no handle
model('spatial_redwall')
b = bone('body', -1, 0, 0, 0)
for y in (0, 45): box(b, 0, y, 0, 48, 3, 3, 'blood', art='plate')
for s in (1, -1): box(b, s * 22.5, 3, 0, 3, 42, 3, 'blood', art='plate')
box(b, 0, 3, 0, 16, 29, 1.6, 'dusk', art='plate')
for s in (1, -1): box(b, s * 9, 3, 0, 2.6, 31, 2.6, 'blood', art='plate')
box(b, 0, 32, 0, 20.6, 2.6, 2.6, 'blood', art='plate')
for y in (6, 20):
    box(b, 0, y, .9, 11, 10, .6, 'blood', art='chip'); box(b, 0, y, -.9, 11, 10, .6, 'blood', art='chip')
for s in (1, -1):
    box(b, s * 15.5, 38, 0, 13, 1.4, 1.4, 'blood'); box(b, s * 15.5, 17, 0, 10, 1.4, 1.4, 'blood')
box(b, 0, 34.6, 0, 1.4, 10.4, 1.4, 'blood')

finish(sys.argv[1], 'magic_kit_draft', 512)
