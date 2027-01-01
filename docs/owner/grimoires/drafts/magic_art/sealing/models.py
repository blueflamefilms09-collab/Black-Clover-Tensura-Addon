import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *

# the grimoire that is shut: left half on the root, right half hinged at the page face (x 6, z 3)
model('sealing_book'); b = bone('left', -1, 0, 0, 0); c = bone('right', b, 6, 15, 3)
box(b, 0, 0, -1, 13, 30, 2, 'leather', art='plate'); box(b, .5, 1.5, 1.5, 11, 27, 3, 'pelt')
for i in range(5): box(b, .5, 6 + i * 4.4, 3.2, 8 - (i % 3), 1, .5, 'plum')
box(c, 12, 0, -1, 13, 30, 2, 'leather', art='plate'); box(c, 11.5, 1.5, 1.5, 11, 27, 3, 'pelt')
for i in range(5): box(c, 11.5 - (i % 2), 5.5 + i * 4.4, 3.2, 8, 1, .5, 'plum')
box(b, -6.5, 0, 0, 2, 30, 3.4, 'gold', art='bands')                                            # spine
for x, p in ((-5, b), (17, c)):
    for y in (0, 26): box(p, x, y, -2.3, 4, 4, 1, 'gold', art='plate')                         # brass corners
# the sealed emblem on the outer face of the front cover (it faces out once shut)
box(c, 12, 10, -2.6, 9, 10, 1, 'gold', art='plate'); box(c, 12, 12, -3.2, 5, 6, 1, 'pane'); box(c, 12, 15, -3.8, 2, 2, .6, 'plum'); box(c, 12, 12.8, -3.8, 1, 2.4, .6, 'plum')

# the signet stamp: its face looks along +z, the origin in the middle of the face
model('sealing_stamp'); b = bone('stamp', -1, 0, 0, 0)
box(b, 0, -9, -4, 14, 18, 6, 'gold', art='plate'); box(b, 0, -7, -4, 18, 14, 5.6, 'gold', art='plate')
box(b, 0, -7, 0, 14, 14, 2, 'pane')                                                             # the red wax on the face
for k in range(12):
    a = k * math.pi / 6; box(b, 5 * math.cos(a), 5 * math.sin(a) - 1, 1.3, 2.4, 2, 1, 'light')
box(b, 0, -.5, 1.5, 3, 3, 1, 'light'); box(b, 0, -3.6, 1.5, 1.6, 3.4, 1, 'light')                  # a keyhole
box(b, 0, -3.5, -9, 7, 7, 4, 'gold', art='bands'); box(b, 0, -3, -15, 6, 6, 9, 'timber', art='bands'); box(b, 0, -5.5, -21, 11, 11, 7, 'timber', art='plate'); box(b, 0, -2.5, -23, 5, 5, 2, 'gold', art='gem')

# the closing gate: stone posts with a beam, two iron doors on hinges, half the seal on each
model('sealing_gate'); b = bone('frame', -1, 0, 0, 0); l = bone('doorL', b, -16, 0, 0); r = bone('doorR', b, 16, 0, 0)
for s in (-1, 1):
    box(b, s * 19.5, 0, 0, 7, 39, 8, 'rock', art='chip'); box(b, s * 19.5, 0, 0, 9, 4, 10, 'rock', art='chip')
    for y in (10, 26): box(b, s * 19.5, y, 0, 8, 3, 9, 'gold', art='plate')
box(b, 0, 37, 0, 50, 6, 10, 'rock', art='chip'); box(b, 0, 43, 0, 56, 3, 12, 'gold', art='plate'); box(b, 0, 46, 0, 40, 2, 8, 'rock'); box(b, 0, 37.5, 5.4, 7, 7, 1, 'gold', art='gem')
for p, s in ((l, -1), (r, 1)):
    box(p, s * 8, .5, 0, 15.8, 36, 3, 'plum', art='plate')
    for z in (-1.9, 1.9):
        for y in (4, 30): box(p, s * 8, y, z, 15.6, 2.4, .8, 'gold', art='plate')
        for k in range(5):                                                                       # half a ring
            a = math.radians(-72 + 36 * k); box(p, s * 9 * math.cos(a), 18 + 9 * math.sin(a) - 1.7, z, 3.4, 3.4, .9, 'light')
        for k in range(3):
            a = math.radians(-60 + 60 * k); box(p, s * 4.4 * math.cos(a), 18 + 4.4 * math.sin(a) - 1, z, 2, 2, .9, 'gold')
        box(p, s * 1.2, 16.5, z, 2.4, 3, 1.1, 'light'); box(p, s * .7, 13.5, z, 1.4, 3.4, 1.1, 'light')

# the great stake of the forbidden art: the point at the origin, a square head
model('sealing_stake'); b = bone('stake', -1, 0, 0, 0)
box(b, 0, 0, 0, 2.4, 4, 2.4, 'rock'); box(b, 0, 4, 0, 4.4, 4, 4.4, 'rock'); box(b, 0, 8, 0, 6.6, 32, 6.6, 'plum', art='plate')
for y in (12, 24, 36): box(b, 0, y, 0, 8, 2.4, 8, 'gold', art='plate')
box(b, 0, 40, 0, 12, 9, 12, 'rock', art='chip'); box(b, 0, 49, 0, 8, 3, 8, 'gold', art='plate'); box(b, 0, 52, 0, 4, 4, 4, 'pane', art='gem')
for s in (-1, 1): box(b, s * 6, 45, 0, 3, 9, 3, 'plum', rot=(0, 0, -s * 24)); box(b, s * 8.2, 52, 0, 2, 6, 2, 'pane', rot=(0, 0, -s * 8))   # the horns of forbidden magic
for z in (-6.4, 6.4):
    box(b, 0, 26, z, 6, 18, .8, 'pelt'); box(b, 0, 37, z * 1.12, 3.4, 3.4, .6, 'pane')
    for y in (29, 32): box(b, 0, y, z * 1.12, 3, 1, .6, 'plum')

# a paper talisman, the origin in its middle
model('sealing_ofuda'); b = bone('slip', -1, 0, 0, 0)
box(b, 0, -13, 0, 11, 26, 1, 'pelt'); box(b, 0, 13, 0, 13, 2.4, 2, 'gold', art='plate')
for z in (-.8, .8):
    box(b, 0, 5, z, 7, 7, .5, 'pane'); box(b, 0, 7, z * 1.4, 2.4, 3, .5, 'light')
    for y, w, x in ((2, 7, 0), (-1, 3, -1), (-4, 6, 0), (-8, 4, 1)): box(b, x, y, z, w, 1.4, .5, 'plum')
    box(b, 0, -11, z, 1.4, 10, .5, 'plum')

finish(sys.argv[1], 'magic_kit_draft', 512)
