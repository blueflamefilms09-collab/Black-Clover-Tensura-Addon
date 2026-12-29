"""Key Magic figures (own designs, blocky): a key of its own for every spell that needs one, the doors, the gate of doom, the bolted door, the keyhole walls, padlock, lock cylinder, grimoire, the two-faced head.
Keys lie along +z (tip forward, bow behind), bits down. Doors and walls stand on y 0 and look along +z. Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.45

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['bone'] = ramp('4A3E30 7E6E56 B0A084 D8CAAA F0E6CC FFFBEC')
R['steel'] = ramp('1E2430 3A4456 5E6C82 8C9CB2 BCC8DA EEF4FC')
R['iron'] = ramp('0B0A10 17151F 26232F 393545 514C60 726C84')
R['night'] = ramp('07040E 120A22 1E1236 30204E 473270 664C98')      # the black stone of the gate of doom
R['cyan'] = ramp('063A4C 0C6C88 14A6B4 38F0E0 A8FFF6 F4FFFF')
R['rose'] = ramp('3A0624 6E0E44 B41E70 F04A9C FF9CCB FFE0F0')
R['oak'] = ramp('1C0F08 36200F 533418 724A24 956632 B88A4E')
R['grey'] = ramp('2A2C32 46494F 686C72 8E9298 B8BCC0 DCDEE2')       # what has turned to stone

def cube(b, x, y, z, w, h, d, mat, art=None, rot=(0, 0, 0), at=None): box(b, x, y - h / 2, z, w, h, d, mat, rot=rot, at=at, art=art)      # y = middle
def loop(b, x, y, z, r, w, d, mat, n=8, plane='yz', art='plate'):
    """a ring bent from a bar: in the y-z plane (a key bow seen from the side) or x-y"""
    s = 2 * r * math.tan(math.pi / n) + w * .7
    for k in range(n):
        a = 2 * math.pi * k / n; c, q = math.cos(a), math.sin(a)
        if plane == 'yz': cube(b, x, y + r * q, z + r * c, d, w, s, mat, art, rot=(math.degrees(a) + 90 - 180 * 0, 0, 0))
        elif plane == 'xy': cube(b, x + r * c, y + r * q, z, s, w, d, mat, art, rot=(0, 0, math.degrees(a) + 90))
        else: cube(b, x + r * c, y, z + r * q, s, d, w, mat, art, rot=(0, -math.degrees(a) - 90, 0))

# ---------------- the first key: a spike of gold with a ring for a handle (44 long: z -20 .. 24)
model('key_spike')
k = bone('key', -1, 0, 0, 0)
loop(k, 0, 0, -15, 5.0, 2.4, 2.4, 'gold', n=8, plane='xy') if False else None
for a in range(8):
    t = 2 * math.pi * a / 8; cube(k, 0, 5.2 * math.sin(t), -15 + 5.2 * math.cos(t), 2.6, 2.4, 5.0, 'gold', 'plate', rot=(math.degrees(t) + 90, 0, 0))
cube(k, 0, 0, -15, 2.0, 2.6, 2.6, 'cyan', 'gem')
cube(k, 0, 0, -8.5, 4.4, 4.4, 2.0, 'gold', 'plate'); cube(k, 0, 0, -6, 3.0, 3.0, 3.0, 'gold')
cube(k, 0, 0, 4, 2.4, 2.4, 18, 'gold', 'plate'); cube(k, 0, 0, 14, 4.0, 4.0, 2.0, 'gold', 'bands')
cube(k, 0, 0, 17, 3.2, 3.2, 4, 'gold', 'plate'); cube(k, 0, 0, 20.5, 2.2, 2.2, 3, 'gold'); cube(k, 0, 0, 23, 1.1, 1.1, 3, 'light')
cube(k, 0, -3.2, 9, 1.4, 4.6, 2.2, 'gold', 'plate'); cube(k, 0, -2.4, 6, 1.4, 3.0, 1.6, 'gold', 'plate')

# ---------------- a skeleton key: thin, a skull for a bow (z -17 .. 19)
model('key_skull')
k = bone('key', -1, 0, 0, 0)
cube(k, 0, .6, -12.5, 7.6, 7.0, 7.0, 'bone', 'chip'); cube(k, 0, -3.4, -12, 5.0, 2.6, 5.4, 'bone', 'plate')
for s in (-1, 1):
    cube(k, s * 3.9, .2, -11.4, .5, 2.6, 2.4, 'night'); cube(k, s * 4.05, .2, -11.4, .4, 1.2, 1.1, 'rose', 'gem')
    cube(k, s * 1.8, .4, -16.1, 2.4, 2.6, .5, 'night'); cube(k, s * 1.8, .4, -16.3, 1.1, 1.2, .4, 'rose', 'gem')
for x in (-1.6, 0, 1.6): cube(k, x, -4.9, -13.6, 1.0, 1.2, 1.0, 'bone')
cube(k, 0, 0, -7.4, 3.6, 3.6, 2.4, 'bone', 'bands'); cube(k, 0, 0, 4, 1.6, 1.6, 21, 'bone'); cube(k, 0, 0, -3, 2.6, 2.6, 1.2, 'bone'); cube(k, 0, 0, 15.4, 2.6, 2.6, 1.6, 'bone'); cube(k, 0, 0, 17.6, 1.4, 1.4, 2.8, 'bone')
cube(k, 0, -3.0, 13.6, 1.2, 4.6, 1.4, 'bone'); cube(k, 0, -4.6, 11.6, 1.2, 1.4, 3.2, 'bone'); cube(k, 0, -2.2, 9.6, 1.2, 3.0, 1.4, 'bone')

# ---------------- the key of Janus Baptism: a head with two faces for a bow (z -20 .. 20)
model('key_janus')
k = bone('key', -1, 0, 0, 0)
cube(k, 0, 0, -13, 8, 10, 8, 'gold', 'plate')
for s in (-1, 1):
    cube(k, s * 4.3, 1.6, -11.2, .7, 1.6, 2.2, 'night'); cube(k, s * 4.3, 1.6, -14.8, .7, 1.6, 2.2, 'night')
    cube(k, s * 4.55, 1.6, -11.2, .5, .9, 1.0, 'cyan', 'gem'); cube(k, s * 4.55, 1.6, -14.8, .5, .9, 1.0, 'cyan', 'gem')
    cube(k, s * 4.6, -.6, -13, 1.2, 3.2, 1.6, 'gold'); cube(k, s * 4.4, -3.0, -13, .6, .9, 4.0, 'night'); cube(k, s * 4.3, 3.6, -13, 1.0, 1.0, 7.6, 'gold', 'bands')
for z in (-16, -13, -10): cube(k, 0, 6.6, z, 2.0, 3.6 if z == -13 else 2.6, 2.0, 'gold', 'plate')
cube(k, 0, -5.8, -13, 4, 1.6, 4, 'grey'); cube(k, 0, 0, -7.6, 4.8, 4.8, 2.2, 'grey', 'bands'); cube(k, 0, 0, 3.5, 2.8, 2.8, 20, 'gold', 'plate')
for z in (-2, 6): cube(k, 0, 0, z, 3.8, 3.8, 1.4, 'grey', 'plate')
cube(k, 0, 0, 15.5, 3.4, 3.4, 4, 'grey', 'chip'); cube(k, 0, 0, 19, 1.8, 1.8, 3, 'grey')
for z, h, d in ((9, 5.6, 2.0), (12.4, 3.4, 1.8), (15.6, 6.4, 2.4)): cube(k, 0, -1.2 - h / 2, z, 1.8, h, d, 'grey', 'chip')

# ---------------- the master key: three loops about a sapphire, a crown, a comb of teeth (z -26 .. 24)
model('key_master')
k = bone('key', -1, 0, 0, 0)
for cy, cz, r in ((0, -20, 5.2), (6.6, -14.4, 3.6), (-6.6, -14.4, 3.6)):
    for a in range(8):
        t = 2 * math.pi * a / 8; cube(k, 0, cy + r * math.sin(t), cz + r * math.cos(t), 2.6, 2.0, r * .95, 'gold', 'plate', rot=(math.degrees(t) + 90, 0, 0))
cube(k, 0, 0, -20, 3.6, 4.6, 4.6, 'cyan', 'gem', rot=(45, 0, 0)); cube(k, 0, 0, -13, 3.0, 5.4, 5.0, 'gold', 'plate')
for y, z, l, t in ((0, -27.4, 4.4, 0), (4.2, -25.6, 3.2, 38), (-4.2, -25.6, 3.2, -38)): cube(k, 0, y, z, 1.6, 1.6, l, 'gold', rot=(t, 0, 0)); cube(k, 0, y * 1.28, z - l * .42, 2.2, 2.2, 1.6, 'light', rot=(t, 0, 0))
cube(k, 0, 0, -8, 5.4, 5.4, 2.4, 'gold', 'bands'); cube(k, 0, 0, -5.4, 3.8, 3.8, 2.8, 'gold', 'plate'); cube(k, 0, 0, 6, 3.0, 3.0, 20, 'gold', 'plate')
for z in (0, 4): cube(k, 0, 0, z, 4.4, 4.4, 1.2, 'gold', 'plate')
cube(k, 0, 0, 16.8, 4.6, 4.6, 2.0, 'gold', 'bands'); cube(k, 0, 0, 20, 2.8, 2.8, 4.4, 'gold', 'plate'); cube(k, 0, 0, 23.2, 1.6, 1.6, 2.4, 'light')
cube(k, 0, -5.6, 13.4, 2.0, 8.4, 2.4, 'gold', 'plate'); cube(k, 0, -8.8, 10.8, 2.0, 2.2, 3.4, 'gold', 'plate'); cube(k, 0, -4.4, 10.4, 2.0, 5.8, 1.8, 'gold', 'plate'); cube(k, 0, -5.4, 7.4, 2.0, 7.6, 1.8, 'gold', 'plate'); cube(k, 0, -3.0, 8.9, 1.6, 1.4, 3.4, 'gold')
cube(k, 0, 3.2, 13.4, 1.4, 3.2, 2.0, 'gold', 'plate')

# ---------------- a key-spear of the armory: a diamond at the butt, the bit a barbed blade, a long point (z -22 .. 30)
model('key_spear')
k = bone('key', -1, 0, 0, 0)
cube(k, 0, 0, -18, 2.2, 6.0, 6.0, 'gold', 'plate', rot=(45, 0, 0)); cube(k, 0, 0, -18, 3.0, 2.6, 2.6, 'cyan', 'gem', rot=(45, 0, 0))
cube(k, 0, 0, -13, 3.2, 3.2, 1.6, 'gold', 'bands'); cube(k, 0, 0, 0, 2.0, 2.0, 26, 'gold', 'plate'); cube(k, 0, 0, 13.6, 5.0, 4.0, 2.0, 'gold', 'plate')
cube(k, 0, 0, 19, 1.6, 5.2, 9, 'light', 'plate'); cube(k, 0, 0, 25, 1.3, 3.4, 4, 'light'); cube(k, 0, 0, 28.4, 1.0, 1.6, 3.4, 'light')
cube(k, 0, -4.4, 17.4, 1.6, 4.0, 2.4, 'gold', 'plate'); cube(k, 0, -5.6, 15.2, 1.6, 1.8, 3.0, 'gold'); cube(k, 0, 3.8, 16.6, 1.4, 3.2, 1.8, 'gold', 'plate'); cube(k, 0, 5.0, 14.8, 1.4, 1.6, 2.4, 'gold')

# ---------------- the lock pick: a wrapped grip, a thin steel shank, the tip bent up (z -16 .. 22)
model('key_pick')
k = bone('pick', -1, 0, 0, 0)
cube(k, 0, 0, -10, 3.2, 4.2, 12, 'oak', 'bands'); cube(k, 0, 0, -17, 3.8, 4.8, 2.4, 'steel', 'plate'); cube(k, 0, 0, -3.2, 3.8, 4.8, 1.8, 'gold', 'plate')
cube(k, 0, 0, 5.5, 1.5, 2.2, 16, 'steel', 'plate'); cube(k, 0, 1.0, 15.4, 1.3, 1.8, 5.2, 'steel', rot=(-20, 0, 0)); cube(k, 0, 3.2, 18.8, 1.3, 4.4, 1.6, 'steel'); cube(k, 0, 5.6, 17.6, 1.3, 1.4, 3.0, 'light')

# ---------------- an arched door: golden frame, two leaves of deep blue with their keyhole, a small two-faced head over the arch (20 wide, 33 high)
model('key_door')
fr = bone('frame', -1, 0, 0, 0); lf = bone('leafL', -1, -8, 0, 0); rt = bone('leafR', -1, 8, 0, 0)
for s in (-1, 1):
    cube(fr, s * 9.4, 12, 0, 2.8, 24, 3.6, 'gold', 'plate'); cube(fr, s * 9.4, 1.2, 0, 4.2, 2.4, 4.8, 'gold', 'bands'); cube(fr, s * 9.4, 24.6, 0, 4.0, 2.0, 4.4, 'gold', 'plate')
    cube(fr, s * 7.4, 27.4, 0, 3.0, 5.4, 3.4, 'gold', 'plate', rot=(0, 0, s * 38)); cube(fr, s * 3.4, 30.2, 0, 3.0, 6.4, 3.4, 'gold', 'plate', rot=(0, 0, s * 68))
    cube(fr, s * 11.6, 28.6, 0, 1.0, 5.0, 1.0, 'gold'); cube(fr, s * 11.6, 31.8, 0, 1.8, 1.8, 1.8, 'cyan', 'gem', rot=(0, 0, 45))
cube(fr, 0, 33.4, 0, 6.0, 6.4, 4.4, 'gold', 'plate')
for s in (-1, 1): cube(fr, s * 3.2, 33.8, 0, .8, 1.6, 2.0, 'cyan', 'gem'); cube(fr, s * 3.5, 32.0, 0, .8, .7, 2.6, 'night')
cube(fr, 0, 37.6, 0, 1.8, 3.4, 1.8, 'gold'); cube(fr, 0, -.2, 0, 17, 1.6, 4.4, 'gold', 'plate')
for b, s in ((lf, -1), (rt, 1)):
    cube(b, s * 4.0, 13, 0, 7.9, 24.4, 1.2, 'cyan', 'fold'); cube(b, s * 3.2, 27, 0, 6.2, 3.8, 1.2, 'cyan')
    for y in (1.8, 9, 21.6): cube(b, s * 4.0, y, 0, 8.0, 1.4, 2.0, 'gold', 'plate')
    cube(b, s * 7.3, 13, 0, 1.3, 24.4, 2.0, 'gold'); cube(b, s * .7, 13, 0, 1.3, 26.4, 2.0, 'gold', 'plate')
    cube(b, s * 1.8, 16.4, 0, 3.4, 4.6, 2.4, 'gold', 'plate'); cube(b, s * 1.0, 16.8, 0, 1.6, 2.0, 2.8, 'night'); cube(b, s * .8, 15.0, 0, 1.0, 2.2, 2.8, 'night')
    for y in (5.4, 12, 24.6): cube(b, s * 4.2, y, 0, 2.6, 2.6, 1.8, 'gold', rot=(0, 0, 45))

# ---------------- the gate of doom: black stone towers, a horned skull for a keystone, two leaves with a red-lit lock split between them (40 wide, 50 high)
model('key_doom')
fr = bone('frame', -1, 0, 0, 0); lf = bone('leafL', -1, -14, 0, 0); rt = bone('leafR', -1, 14, 0, 0)
for s in (-1, 1):
    cube(fr, s * 17.5, 20, 0, 7, 40, 7, 'night', 'chip'); cube(fr, s * 17.5, 2, 0, 10, 4, 10, 'night', 'plate'); cube(fr, s * 17.5, 41, 0, 9.4, 3, 9, 'iron', 'plate')
    cube(fr, s * 17.5, 45, 0, 4.4, 6, 4.4, 'night', 'chip'); cube(fr, s * 17.5, 50, 0, 2.2, 5, 2.2, 'iron'); cube(fr, s * 17.5, 26, 0, 8.2, 2.0, 8.2, 'iron', 'plate'); cube(fr, s * 17.5, 12, 0, 8.2, 2.0, 8.2, 'iron', 'plate')
    cube(fr, s * 21.6, 33, 0, 4.0, 2.0, 2.0, 'iron', rot=(0, 0, s * 25)); cube(fr, s * 24.0, 35, 0, 2.6, 1.3, 1.3, 'iron', rot=(0, 0, s * 45))
    cube(fr, s * 10.5, 42.5, 0, 9, 5, 5, 'night', 'chip', rot=(0, 0, s * -14))
    cube(fr, s * 17.5, 33, 3.7, 1.6, 8, .5, 'rose'); cube(fr, s * 17.5, 19, 3.7, 1.6, 8, .5, 'rose'); cube(fr, s * 17.5, 33, -3.7, 1.6, 8, .5, 'rose'); cube(fr, s * 17.5, 19, -3.7, 1.6, 8, .5, 'rose')
cube(fr, 0, 46.5, 0, 13, 9, 8, 'bone', 'chip'); cube(fr, 0, 41, 1, 8, 4, 6, 'bone', 'plate')
for s in (-1, 1):
    cube(fr, s * 3.0, 47, 4.1, 3.6, 3.0, .6, 'night'); cube(fr, s * 3.0, 47, 4.4, 1.6, 1.4, .4, 'rose', 'gem')
    cube(fr, s * 8.5, 50, 0, 5, 3, 3, 'night', rot=(0, 0, s * 32)); cube(fr, s * 11.6, 53.4, 0, 2.6, 6, 2.6, 'night', rot=(0, 0, s * -18))
    for x in (1.6, 4.0): cube(fr, s * x, 39, 3.6, 1.2, 2.0, 1.0, 'bone')
cube(fr, 0, -.4, 0, 30, 2, 9, 'night', 'plate')
for b, s in ((lf, -1), (rt, 1)):
    cube(b, s * 7.1, 19.5, 0, 13.8, 39, 2.4, 'iron', 'plate')
    for y in (3, 11, 30, 37): cube(b, s * 7.1, y, 0, 13.9, 2.0, 3.6, 'night', 'plate')
    for x in (3.4, 10.4): cube(b, s * x, 20, 0, 1.4, 38, 3.2, 'night', 'bands')
    for y in (7, 15.5, 26, 33.5):
        for x in (6.9,): cube(b, s * x, y, 0, 2.2, 2.2, 3.8, 'bone', rot=(0, 0, 45))
    cube(b, s * 4.0, 21, 0, 7.9, 12, 4.4, 'gold', 'plate'); cube(b, s * 1.4, 23.4, 0, 2.8, 4.4, 4.9, 'rose'); cube(b, s * .9, 19.0, 0, 1.8, 4.6, 4.9, 'rose')
    cube(b, s * 11.5, 39.6, 0, 3.0, 3.6, 2.4, 'iron'); cube(b, s * 7.0, 40.0, 0, 3.0, 2.4, 2.4, 'iron')

# ---------------- the bolted door: planks below, iron bars above so the eyes stay free, three bolts that slide home (24 wide, 30 high)
model('key_vault')
fr = bone('door', -1, 0, 0, 0); bolts = [bone('bolt%d' % i, -1, 0, 0, 0) for i in range(3)]
for x in (-9, -4.5, 0, 4.5, 9): cube(fr, x, 7, 0, 4.4, 13, 2.4, 'oak', 'bands')
cube(fr, 0, .9, 0, 24, 1.8, 3.6, 'iron', 'plate'); cube(fr, 0, 13.6, 0, 24, 2.2, 3.6, 'iron', 'plate')
for s in (-1, 1): cube(fr, s * 11.6, 15, 0, 2.4, 30, 3.4, 'iron', 'plate'); cube(fr, s * 11.6, 30.8, 0, 3.2, 2.0, 4.2, 'gold', 'plate')
cube(fr, 0, 29, 0, 24, 2.2, 3.2, 'iron', 'plate')
for x in (-6, -2, 2, 6): cube(fr, x, 21.6, 0, 1.0, 14, 1.0, 'steel')
for x in (-9, -4.5, 0, 4.5, 9):
    for y in (2.6, 11.8): cube(fr, x, y, 0, 1.2, 1.2, 3.4, 'steel')
for b, y in zip(bolts, (4.4, 9.6, 24.0)):
    cube(b, -1, y, 1.9, 17, 2.0, 1.4, 'steel', 'plate'); cube(b, -9.6, y, 1.9, 2.2, 3.4, 1.8, 'gold', 'plate'); cube(b, 8.4, y, 1.9, 2.4, 2.8, 2.0, 'gold', 'plate'); cube(b, -3, y, 3.0, 1.6, 1.6, 1.6, 'gold')

# ---------------- a wall of the locked room: a black slab with a great keyhole rimmed in gold, lit on both sides (18 wide, 24 high)
model('key_wall')
w = bone('wall', -1, 0, 0, 0)
cube(w, -6.6, 12, 0, 4.8, 24, 2.0, 'iron', 'plate'); cube(w, 6.6, 12, 0, 4.8, 24, 2.0, 'iron', 'plate'); cube(w, 0, 3, 0, 8.4, 6, 2.0, 'iron', 'plate'); cube(w, 0, 22, 0, 8.4, 4, 2.0, 'iron', 'plate')
for d in (-1.2, 1.2):
    for a in range(10):
        t = math.radians(-50 + a * 280 / 9); cube(w, 4.4 * math.cos(t), 15.6 + 4.4 * math.sin(t), d, 1.5, 2.6, .9, 'gold', rot=(0, 0, math.degrees(t)))
    for s in (-1, 1): cube(w, s * 3.3, 9.0, d, 1.5, 6.8, .9, 'gold', rot=(0, 0, s * 9))
    cube(w, 0, 5.8, d, 8.6, 1.5, .9, 'gold')
for s in (-1, 1):
    cube(w, s * 9.6, 12, 0, 1.6, 26, 3.0, 'gold', 'bands'); cube(w, s * 9.6, 26.2, 0, 2.6, 2.6, 2.6, 'cyan', 'gem', rot=(0, 0, 45))
cube(w, 0, 24.6, 0, 18, 1.6, 2.8, 'gold', 'plate'); cube(w, 0, .6, 0, 18, 1.4, 3.0, 'gold', 'plate')

# ---------------- a padlock: the body and its shackle (the shackle lifts)
model('key_lock')
b = bone('body', -1, 0, 0, 0); s_ = bone('shackle', -1, -4.4, 4, 0)
cube(b, 0, -3, 0, 14, 12, 6, 'gold', 'plate'); cube(b, 0, -9.6, 0, 12, 1.6, 5, 'gold'); cube(b, 0, 3.4, 0, 15, 1.4, 6.8, 'gold', 'bands')
for d in (-1, 1): cube(b, 0, -1.8, d * 3.2, 3.6, 3.6, .6, 'night', rot=(0, 0, 45)); cube(b, 0, -5.4, d * 3.2, 1.8, 4.6, .6, 'night'); cube(b, 0, -1.8, d * 3.5, 1.3, 1.3, .4, 'cyan', 'gem')
for x in (-4.4, 4.4): cube(s_, x, 8.4, 0, 2.4, 9, 2.4, 'steel', 'plate')
cube(s_, 0, 13.6, 0, 7.4, 2.4, 2.4, 'steel', 'plate'); cube(s_, -3.7, 12.6, 0, 2.6, 2.6, 2.4, 'steel', rot=(0, 0, 45)); cube(s_, 3.7, 12.6, 0, 2.6, 2.6, 2.4, 'steel', rot=(0, 0, 45))

# ---------------- the plug of a lock, seen from the front: a brass wheel with its keyway, and the pins that spring out
model('key_plug')
p = bone('plug', -1, 0, 0, 0)
for a in range(12):
    t = 2 * math.pi * a / 12; cube(p, 8.4 * math.cos(t), 8.4 * math.sin(t), 0, 4.8, 3.2, 4, 'gold', 'plate', rot=(0, 0, math.degrees(t) + 90))
cube(p, 0, 0, -.6, 14, 14, 2, 'gold', 'bands'); cube(p, 0, 0, -.6, 14, 14, 1.8, 'gold', rot=(0, 0, 45))
cube(p, 0, 0, .9, 2.6, 10, .8, 'night'); cube(p, 1.4, 1.6, .9, 2.0, 1.8, .8, 'night'); cube(p, -1.4, -2.0, .9, 2.0, 1.8, .8, 'night'); cube(p, 0, 4.6, 1.1, 1.0, 1.0, .5, 'cyan', 'gem')
model('key_pins'); pins = [bone('pin%d' % i, -1, 0, 0, 0) for i in range(5)]
for i, b in enumerate(pins):
    x = -6 + i * 3; h = (4, 5.4, 3.4, 4.8, 4.2)[i]
    cube(b, x, 10 + h / 2, 0, 2.0, h, 2.0, 'steel', 'bands'); cube(b, x, 10 + h + .8, 0, 2.6, 1.6, 2.6, 'gold'); cube(b, x, 8.6, 0, 1.4, 2.4, 1.4, 'steel')

# ---------------- the grimoire that is locked, and the same turned to stone
for name, cover, page, band in (('key_book', 'oak', 'light', 'gold'), ('key_bookstone', 'grey', 'grey', 'grey')):
    model(name); b = bone('book', -1, 0, 0, 0)
    cube(b, 0, 0, 0, 12, 16, 3.4, page, 'bands')
    for d in (-2.2, 2.2): cube(b, 0, 0, d, 13.4, 17.4, 1.2, cover, 'plate' if cover == 'grey' else 'bands')
    cube(b, -6.4, 0, 0, 1.4, 17.6, 5.8, band, 'bands')
    for x, y in ((-5, 7.2), (5, 7.2), (-5, -7.2), (5, -7.2)): cube(b, x, y, 0, 3.0, 3.0, 6.0, band, 'plate')
    for x, y, rr in ((-2.6, 2.6, 0), (2.6, 2.6, 0), (0, -2.4, 0), (0, 1, 45)): cube(b, x, y, 0, 3.6, 3.6, 6.2, band, 'plate' if rr == 0 else None, rot=(0, 0, rr))

# ---------------- the two-faced head: one face looks left, one right, a crown over both (the watcher of the space behind the doors)
model('key_mask')
h = bone('head', -1, 0, 0, 0)
cube(h, 0, 0, 0, 14, 17, 12, 'gold', 'plate')
for s in (-1, 1):
    cube(h, s * 7.3, 2.6, 2.8, .7, 2.8, 4.0, 'night'); cube(h, s * 7.3, 2.6, -2.8, .7, 2.8, 4.0, 'night')
    cube(h, s * 7.6, 2.6, 2.8, .5, 1.4, 2.0, 'cyan', 'gem'); cube(h, s * 7.6, 2.6, -2.8, .5, 1.4, 2.0, 'cyan', 'gem')
    cube(h, s * 7.4, 4.8, 2.8, 1.2, 1.2, 5.0, 'gold', rot=(s * 0, 0, 0)); cube(h, s * 7.4, 4.8, -2.8, 1.2, 1.2, 5.0, 'gold')
    cube(h, s * 7.8, -.4, 0, 2.0, 5.4, 2.4, 'gold'); cube(h, s * 7.3, -5.0, 0, .7, 1.4, 6.4, 'night'); cube(h, s * 6.2, -9.4, 0, 3.0, 3.6, 8, 'gold', 'bands')
    cube(h, s * 8.2, 1.0, 0, 1.0, 12, 1.0, 'cyan')
for x, z, ht in ((-6, -5, 5), (-6, 0, 7), (-6, 5, 5), (6, -5, 5), (6, 0, 7), (6, 5, 5), (0, -5.4, 6), (0, 5.4, 6), (0, 0, 10)):
    cube(h, x, 8.5 + ht / 2, z, 2.4, ht, 2.4, 'gold', 'plate'); cube(h, x, 9.2 + ht, z, 1.6, 1.6, 1.6, 'light', rot=(0, 0, 45))
cube(h, 0, 9.4, 0, 15, 2.0, 13, 'gold', 'bands')

finish(sys.argv[1], 'magic_kit_draft', 512)

sys.path.insert(0, __import__('os').path.dirname(__import__('os').path.abspath(__file__))); from sheet import Sheet, metal, noise
from PIL import Image
TAU_ = 2 * math.pi
def well(u, e, R):
    """the space behind a lock, as a skin mirrors it: bands running, one bright window"""
    q = e+.14*np.sin(u*4+.5)+.05*np.sin(u*13); o = np.zeros(e.shape+(3,)); o[:] = R[1]
    for lo, k in ((-.55, 2), (-.05, 3), (.50, 4), (.86, 5)): o[q > lo] = R[k]
    o[np.abs(q+.55) < .05] = R[0]; o[np.abs(q-.20) < .05] = R[4]; o[np.abs(q+.25) < .05] = R[1]; return o
s = Sheet(sys.argv[1] + '/magic_kit_draft.png')
s.env(0, metal, '3A2206 7A4A0C C08618 F0BE3C FFE68A FFFFF0'); s.env(1, well, '03202C 0A5A72 14A6B4 38F0E0 A8FFF6 FFFFFF'); s.env(2, well, '07040E 1E1236 473270 7C4CC0 C8A0FF FFF0FF'); s.env(3, well, '1C0412 6E0E44 B41E70 F04A9C FF9CCB FFFFFF')
a = np.array(s.im); H = lambda h: np.array([int(h[i:i+2], 16) for i in (0, 2, 4)], float)
# the whirlpool of the space behind, 128 x 128, one for each of the three wells
g = np.random.default_rng(11)
for q, t in enumerate(('03202C 0A5A72 14A6B4 38F0E0 F4FFFF', '07040E 241446 55368A 9A6CE0 F4E8FF', '1C0412 6E0E44 B41E70 F04A9C FFE0F0')):
    R = [H(h) for h in t.split()]; y, x = np.mgrid[0:64, 0:64]; u, v = (x-31.5)/32, (y-31.5)/32; d = np.hypot(u, v); w = np.arctan2(v, u); z = np.sin(w*3 + d*11 + .6*np.sin(w*2+d*5)) + .35*np.sin(w*7 - d*19); nz = noise(g, 64, 64, 6)
    f = np.full((64, 64, 4), 255.); f[..., :3] = R[1]; f[z > .1, :3] = R[2]; f[z > .85, :3] = R[3]; f[z < -.8, :3] = R[0]; f[d < .22, :3] = R[3]; f[d < .12, :3] = R[4]; f[(nz > .80) & (d > .35), :3] = R[4]
    a[256:384, 128+128*q:256+128*q] = np.kron(f, np.ones((2, 2, 1)))
s.im = Image.fromarray(a.astype(np.uint8))
own = np.full((32, 32, 4), 255.); own[..., :3] = H('5A3408'); own[2:30, 2:30, :3] = H('D09624'); own[2:20, 2:28, :3] = H('F4C440'); own[4:8, 4:24, :3] = H('FFE278'); own[4:6, 4:14, :3] = H('FFF8C8')
s.tiles(own); s.smear('5A3408 C08618 F4C440 FFE278 FFFFF0'); s.save()
