"""Plant Magic figures: blocky flowers, a sunflower face, leaf and log blocks, a guidepost, wisteria, a bellflower, a note, a rose, a seed and a bud. Own designs.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.0                                     # one texture pixel a unit, as Minecraft is

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['leaf'] = ramp('14300E 1F4A14 2E6A1C 448C26 62AC34 8CCC4A')
R['stem'] = ramp('1B3A10 2C5A18 447C22 649C30 8CBC48')
R['bark'] = ramp('1E1208 33200F 4C3218 684622 86602F A47C40')
R['wood'] = ramp('4A2C12 6E461E 93622C B7853F D6A85C F0C97E')
R['red'] = ramp('5E0A10 96141C CC2028 EE4038 FF7A58')
R['pink'] = ramp('8E2458 C03C76 E86498 FF92B8 FFC4D8 FFE8F0')
R['blue'] = ramp('142062 1E349E 2E54D4 4A80F2 80B0FF C0DCFF')
R['yellow'] = ramp('9A5A04 CC8A0A F2B614 FFD832 FFEE78 FFFBC0')
R['orange'] = ramp('6E2E04 A04C08 D07410 F29A1C FFC040')
R['white'] = ramp('8C92AA B4BACC D8DCE6 F2F4F8 FFFFFF')
R['purple'] = ramp('2A0E52 431A7E 6030AA 8450D0 AA7CEC CFAAFF')
R['lil'] = ramp('4A3A9A 6E5CC4 9684E4 BCAEF8 DCD2FF F4F0FF')
R['seed'] = ramp('22120A 3C2210 5A3618 7C5024 9E6C32 C28C46')
R['gold'] = ramp('6A3C04 A0660A D09612 F4C430 FFE46A FFF8C0')

def b0(): return bone('body', -1, 0, 0, 0)
def cube(b, x, y, z, w, h, d, mat, rot=(0, 0, 0), at=None, art='chip'): box(b, x, y, z, w, h, d, mat, rot=rot, at=at, art=art)

def stalk(b, high):
    cube(b, 0, 0, 0, 1.2, high, 1.2, 'stem', art='flow')
    for s in (1, -1): quad(b, [(0, high * .2, -.2), (s * 3.4, high * .2 + 2.2, -1.6), (s * 4.6, high * .2 + 3.6, 0), (s * 2.2, high * .2 + 2.0, 1.8)], 'leaf', (5, 3))

def petals4(b, y, mat, reach, w, lift, turn=0, t=1.0):
    for k in range(4):
        a = turn + k * 90; r = math.radians(a)
        cube(b, math.sin(r) * reach, y + lift, math.cos(r) * reach, w, t, reach * 1.35, mat, rot=(-lift * 14, a, 0))

model('plant_poppy'); b = b0(); stalk(b, 9)
petals4(b, 8.8, 'red', 2.0, 4.0, .7); cube(b, 0, 8.4, 0, 3.2, 1.6, 3.2, 'red'); cube(b, 0, 9.8, 0, 1.6, 1.2, 1.6, 'seed')
model('plant_corn'); b = b0(); stalk(b, 10)
for k in range(2):
    cube(b, 0, 10.2 + k * .5, 0, 8.6, .9, 1.8, 'blue', rot=(0, k * 90, 0)); cube(b, 0, 10.0 + k * .3, 0, 6.6, .8, 1.6, 'blue', rot=(0, k * 90 + 45, 0))
cube(b, 0, 9.6, 0, 2.6, 2.4, 2.6, 'purple')
model('plant_dandy'); b = b0(); stalk(b, 8)
cube(b, 0, 7.8, 0, 5, 1.6, 5, 'yellow'); cube(b, 0, 9.4, 0, 3, 1.4, 3, 'gold')
model('plant_daisy'); b = b0(); stalk(b, 9)
for k in range(4): cube(b, 0, 9 + k * .15, 0, 8.4, .7, 1.8, 'white', rot=(0, k * 45, 0))
cube(b, 0, 9, 0, 2.8, 2, 2.8, 'yellow')
model('plant_tulip'); b = b0(); stalk(b, 8)
cube(b, 0, 7.6, 0, 3.4, 2, 3.4, 'pink')
for k in range(4):
    a = k * 90; r = math.radians(a); cube(b, math.sin(r) * 2.1, 8.6, math.cos(r) * 2.1, 3.2, 4.6, 1.1, 'pink', rot=(15, a, 0))
model('plant_allium'); b = b0(); stalk(b, 11)
cube(b, 0, 10.6, 0, 4.2, 4.2, 4.2, 'purple'); cube(b, 0, 11.4, 0, 6, 2.4, 2.4, 'lil'); cube(b, 0, 11.4, 0, 2.4, 2.4, 6, 'lil')

# a sunflower head that looks along +z, turning round its middle
model('plant_sunface'); b = b0()
cube(b, 0, -4.5, 0, 9, 9, 2.4, 'seed', art='dirt'); cube(b, 0, -3, 1.2, 6, 6, 1.2, 'bark', art='dirt'); cube(b, 0, -1.5, 2.0, 3, 3, .8, 'seed')
for k in range(12):
    cube(b, 0, 4.0, .2 - (k % 2) * .5, 3.2, 6.4, 1.0, 'yellow', rot=(0, 0, k * 30), at=(0, 0, .2), art='flow')
    cube(b, 0, 3.8, -1.0, 2.6, 4.6, .9, 'orange', rot=(0, 0, k * 30 + 15), at=(0, 0, -1.0), art='flow')
for k in range(6): cube(b, 0, 2.5, -2.0, 3, 4.4, .9, 'leaf', rot=(0, 0, k * 60 + 8), at=(0, 0, -2.0), art='dirt')
cube(b, 0, -2.5, -2.4, 5, 5, 2.2, 'stem')

# blocks: leaves, flowering leaves, a log, grass
model('plant_leaves'); b = b0(); cube(b, 0, -8, 0, 16, 16, 16, 'leaf', art='dirt')
model('plant_bloomleaves'); b = b0(); cube(b, 0, -8, 0, 16, 16, 16, 'leaf', art='dirt')
for k, (x, y, z) in enumerate(((8, 2, -3), (-8, -3, 3), (2, 8, 4), (-4, 4, 8), (4, -4, -8), (-3, -8, -2))):
    cube(b, x, y - 2.2, z, 4.4, 4.4, 4.4, 'pink'); cube(b, x * 1.14, y * 1.14 - 1, z * 1.14, 2, 2, 2, 'yellow')
model('plant_log'); b = b0(); cube(b, 0, -8, 0, 16, 16, 16, 'bark', art='flow')
cube(b, 0, 7.9, 0, 12, .4, 12, 'wood', art='bands')

# the guidepost: boards that point along +z, a lamp, a vine round the post
model('plant_sign'); b = b0()
cube(b, 0, 0, 0, 2.4, 26, 2.4, 'bark', art='flow'); cube(b, 0, 26, 0, 3.4, 1.4, 3.4, 'bark')
cube(b, 0, 17, 3.5, 1.6, 6, 13, 'wood', art='bands'); cube(b, 0, 17.9, 10, 1.55, 4.2, 4.2, 'wood', rot=(45, 0, 0))
cube(b, 0, 10.5, 2.8, 1.6, 4.4, 9, 'wood', rot=(0, 14, 0), at=(0, 12, 0), art='bands'); cube(b, 0, 11.2, 7.2, 1.55, 3, 3, 'wood', rot=(45, 14, 0), at=(0, 12, 0))
cube(b, 0, 28.4, 0, 3.4, 3.4, 3.4, 'yellow'); cube(b, 0, 27.4, 0, 4.4, 1, 4.4, 'seed'); cube(b, 0, 31.8, 0, 4.4, 1, 4.4, 'seed')
for k, (x, y, z) in enumerate(((1.6, 3, 1), (-1.6, 7, -.6), (1.4, 13, -1.4), (-1.5, 22, 1.2), (0, 0, 2.4), (-2.6, 0, -1.6), (2.8, 0, -1))):
    cube(b, x, y, z, 2.8, 2.2, 2.8, 'leaf', art='dirt')
    if k % 2 == 0: cube(b, x * 1.5, y + 1.4, z * 1.5, 1.8, 1.8, 1.8, 'pink')

# wisteria: a cluster that hangs from y 0
model('plant_wist'); b = b0()
cube(b, 0, -5, 0, .8, 5, .8, 'stem')
for s in (1, -1): cube(b, s * 2.2, -1.4, 0, 4.4, .8, 2.4, 'leaf', rot=(0, s * 24, -s * 26), art='dirt')
for k, (w, y) in enumerate(((5.4, -7.5), (5.8, -10.6), (5.0, -13.6), (4.2, -16.2), (3.2, -18.5), (2.4, -20.4), (1.6, -22), (1.0, -23.4))):
    cube(b, math.sin(k * 2.2) * .9, y, math.cos(k * 2.2) * .9, w, w * .62, w, 'purple' if k % 2 == 0 else 'lil', rot=(0, k * 37, 0))
    if k < 5: cube(b, math.sin(k * 2.2 + 2.4) * w * .62, y + .6, math.cos(k * 2.2 + 2.4) * w * .62, 2, 2, 2, 'lil' if k % 2 == 0 else 'white')

# a bellflower: hangs from y 0, the mouth downward
model('plant_bell'); b = b0()
cube(b, 0, -2.4, 0, 4, 2.4, 4, 'stem')
for s in (1, -1): cube(b, s * 2.6, -2, 0, 3.4, .9, 3.4, 'leaf', rot=(0, 0, -s * 30), art='dirt')
cube(b, 0, -6, 0, 7.6, 3.8, 7.6, 'lil')
for k in range(4):
    a = k * 90; r = math.radians(a)
    cube(b, math.sin(r) * 4.6, -13.6, math.cos(r) * 4.6, 8.4, 8.6, 1.4, 'lil', rot=(-13, a, 0), art='flow')
    cube(b, math.sin(r) * 6.2, -15.8, math.cos(r) * 6.2, 4.4, 3.2, 1.3, 'purple', rot=(-42, a, 0))
    for s in (1, -1): cube(b, math.sin(r) * 5.4 + math.cos(r) * s * 3.3, -15, math.cos(r) * 5.4 - math.sin(r) * s * 3.3, 2.2, 2.2, 1.2, 'white', rot=(-28, a, 0))
cube(b, 0, -16, 0, .9, 10, .9, 'gold'); cube(b, 0, -18.4, 0, 2.8, 2.8, 2.8, 'yellow')

model('plant_note'); b = b0()
cube(b, 0, 0, 0, 4.4, 3.2, 2, 'lil', rot=(0, 0, 18)); cube(b, 1.8, 1.4, 0, 1.0, 10, 1.0, 'lil'); cube(b, 3.4, 9.4, 0, 3.6, 1.8, 1.0, 'lil', rot=(0, 0, -30)); cube(b, 4.6, 7.2, 0, 1.6, 2.6, 1.0, 'lil', rot=(0, 0, -10))

# a blue rose (the briar's own), looking up
model('plant_rose'); b = b0()
cube(b, 0, 0, 0, 5.4, 2, 5.4, 'blue')
for k in range(4):
    a = k * 90; r = math.radians(a); cube(b, math.sin(r) * 3.4, .4, math.cos(r) * 3.4, 6, 3.8, 1.2, 'blue', rot=(24, a, 0))
    a += 45; r = math.radians(a); cube(b, math.sin(r) * 1.9, 1.2, math.cos(r) * 1.9, 3.4, 3.8, 1.0, 'blue', rot=(10, a, 0))
    cube(b, math.sin(r) * 4.2, -.6, math.cos(r) * 4.2, 2.6, .8, 3.6, 'leaf', rot=(14, a, 0), art='dirt')
cube(b, 0, 2, 0, 2.4, 3, 2.4, 'blue', rot=(0, 45, 0))

# a great seed that flies along +z, two leaf wings and a sprout behind it
model('plant_seed'); b = b0()
cube(b, 0, -5, 0, 10, 10, 11, 'seed', art='dirt'); cube(b, 0, -3.8, 6.4, 7.6, 7.6, 3, 'seed', art='dirt'); cube(b, 0, -2.4, 9.2, 4.8, 4.8, 2.8, 'wood'); cube(b, 0, -1.1, 11.6, 2.2, 2.2, 2.6, 'gold')
cube(b, 0, -6, -4.5, 12, 12, 2.2, 'bark', art='dirt'); cube(b, 0, -4, -6.6, 8, 8, 2.4, 'bark', art='dirt')
for s in (1, -1):
    cube(b, s * 10.5, -.6, -7, 11, 1.6, 7, 'leaf', rot=(28, s * 24, s * 34), at=(s * 4, 0, -6), art='dirt')
    cube(b, s * 17.5, .2, -10.5, 6, 1.4, 5.2, 'leaf', rot=(28, s * 24, s * 34), at=(s * 4, 0, -6), art='dirt')
cube(b, 0, 4, -7, 1.6, 8, 1.6, 'stem', rot=(-38, 0, 0), at=(0, 4, -7)); cube(b, 0, 11.5, -12, 5, 1.2, 7, 'leaf', rot=(-20, 0, 0), art='dirt')

# a closed bud that flies along +z
model('plant_bud'); b = b0()
cube(b, 0, -3.5, -1, 7, 7, 8, 'pink'); cube(b, 0, -2.6, 4.2, 5.2, 5.2, 3, 'pink'); cube(b, 0, -1.6, 6.8, 3.2, 3.2, 2.8, 'white'); cube(b, 0, -.8, 9, 1.6, 1.6, 2, 'yellow')
for k in range(4):
    cube(b, 0, 3.2, -1.5, 3.8, 1, 10, 'leaf', rot=(8, 0, k * 90 + 45), at=(0, 0, -1.5), art='dirt')
    cube(b, 0, 3.4, 2, 3.2, .9, 7, 'pink', rot=(6, 0, k * 90), at=(0, 0, 1))
cube(b, 0, -1.6, -6.8, 3.2, 3.2, 3.6, 'stem')

finish(sys.argv[1], 'magic_kit_draft', 512)
