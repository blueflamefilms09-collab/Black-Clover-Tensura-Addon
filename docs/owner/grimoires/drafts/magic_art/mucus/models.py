# The great mucus snail (Yagos' canon mucus creature), blocky. Run: bv/bin/python -W ignore models.py out
import sys, math; sys.path.insert(0,'/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
ramp = lambda s: np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['goo'] = ramp('2A3A06 496208 6E8C10 9CB81C CBE234 F2FF8E')
R['shell'] = ramp('182002 2E3A06 48560C 667012 8A901C B0B238')
R['ridge'] = ramp('5A7208 86A414 B4D02A DCF052 F8FFA8')
R['white'] = ramp('9AA878 C8D4A8 EEF4D8 FFFFFF FFFFFF')
R['ink'] = ramp('060A02 101804 1C2808 2C3C10 40541A')
model('mucus_snail')
b = bone('body', -1, 0, 0, 0); h = bone('head', b, 0, 5, 10); el = bone('eyeL', h, -3, 13, 14); er = bone('eyeR', h, 3, 13, 14)
# the foot: a long flat slab with a wavy skirt and a tapering tail
box(b, 0, 0, -1, 13, 4, 30, 'goo', art='drip'); box(b, 0, 0, -18, 9, 3, 6, 'goo', art='drip'); box(b, 0, 0, -23, 5, 2, 5, 'goo')
for k in range(6):
    for s in (1, -1): box(b, s * 7, 0, -13 + k * 5.2, 2.4, 2 + (k % 2), 4, 'goo')
box(b, 0, 4, 1, 9, 3, 18, 'goo')
# the head, raised, with a wide mouth and dripping lips
box(h, 0, 3, 13, 11, 10, 9, 'goo', art='drip'); box(h, 0, 4.5, 17.8, 7, 1.6, 1, 'ink'); box(h, 0, 11, 12.5, 9, 3, 7, 'goo')
for x, l in ((-3.6, 3), (-1, 1.6), (2.4, 4)): box(h, x, 4.6 - l, 17.6, 1.3, l, 1.3, 'ridge', art='drip')
for s, j in ((-1, el), (1, er)):
    box(j, s * 3, 13, 14, 2.4, 9, 2.4, 'goo'); box(j, s * 3.2, 21, 14.4, 5, 5, 5, 'white'); box(j, s * 3.2, 22.4, 17.0, 2.2, 2.4, .8, 'ink')
# the shell: an eight-sided drum with a raised spiral on both cheeks
cy, cz = 18, -5
box(b, 0, cy - 13, cz, 11, 26, 11, 'shell'); box(b, 0, cy - 5.5, cz, 11, 11, 26, 'shell'); box(b, 0, cy - 11.5, cz, 10.6, 23, 17, 'shell'); box(b, 0, cy - 8.5, cz, 10.4, 17, 23, 'shell')
n = 30
for k in range(n):
    f = k / (n - 1); a = -math.pi / 2 + f * 4.3 * math.pi; r = 11.2 * (1 - f) + 1.0 * f; q = 3.4 * (1 - .5 * f)
    for s in (1, -1): box(b, s * (6 + f * 1.2), cy + math.sin(a) * r - q / 2, cz + math.cos(a) * r, 1.6, q, q + .8, 'ridge', rot=(-math.degrees(a) + 90, 0, 0))
# goo poured over the top of the shell
box(b, 0, cy + 11.6, cz, 8, 3, 11, 'goo', art='drip')
for z, l, s in ((-10, 7, 1), (-2, 10, -1), (2, 5, 1), (-7, 4, -1)): box(b, s * 5.4, cy + 12.4 - l, z, 1.6, l, 2.4, 'goo', art='drip'); box(b, s * 5.6, cy + 11.6 - l, z, 2.4, 2.4, 3, 'ridge')
finish(sys.argv[1], 'magic_kit_draft', 512)
