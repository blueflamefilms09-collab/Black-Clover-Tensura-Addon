"""Compass Magic figures (own designs, blocky): brass dials, needles, the great meridian lance, a horseshoe magnet, a lodestone, cogs, map sheet, dividers, the four letters.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
TAU_ = 2 * math.pi
L.K = 1.25

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['brass'] = ramp('5A3408 9A6212 D09624 F4C440 FFE278 FFF8C8')
R['bronze'] = ramp('2E1A06 4E300A 74490E 9C6816 C48A24 E4AE44')
R['enamel'] = ramp('0A241A 124030 1C5C44 2A7C5C 40A078 6CCCA0')
R['jade'] = ramp('1E6E4C 34A474 54D29C 86F0C0 C4FFE4 FFFFFF')
R['ivory'] = ramp('8C7C58 BCAA80 E2D4AC F6EECE FFFBE8 FFFFFF')
R['paper'] = ramp('7A6438 A68E58 CCB67E E4D29C F2E4B8 FCF2D0')
R['ink'] = ramp('1A0E04 2E1A08 46280C 5E3A14 76501E 8E682C')
R['iron'] = ramp('2A2C34 454854 666A78 8E93A2 BCC1CE E8ECF4')
R['stone'] = ramp('26242C 3C3A44 55535E 706E7A 8E8C98 AEACB8')
R['crimson'] = ramp('3E0A0A 6E1410 A62418 D83C24 F86A40 FFA878')

def cube(b, x, y, z, w, h, d, mat, art=None, ry=0, at=None): box(b, x, y - h / 2, z, w, h, d, mat, rot=(0, ry, 0), at=at, art=art)      # y = middle

def disc(b, r, y, h, step, mat):
    z = -r + step / 2
    while z < r:
        w = 2 * math.sqrt(max(0, r * r - z * z)); cube(b, 0, y, z, w, h, step, mat); z += step

def ring(b, r, y, n, w, h, d, mat, art=None, turn=0):
    for k in range(n):
        a = 2 * math.pi * k / n + turn; cube(b, r * math.sin(a), y, r * math.cos(a), w, h, d, mat, art, ry=math.degrees(a))

def star(b, y, long, short, wide, hi, mat, mat2):
    """eight points on a flat face: four long on the quarters, four short between"""
    for k in range(8):
        big = k % 2 == 0; a = k * math.pi / 4; l = long if big else short; w = wide if big else wide * .66
        for i, (f0, f1, q) in enumerate(((0, .36, 1), (.36, .70, .62), (.70, 1, .26))):
            m = (f0 + f1) / 2 * l; cube(b, m * math.sin(a), y + (.12 if big else 0), m * math.cos(a), w * q, hi, (f1 - f0) * l, mat if big else mat2, ry=math.degrees(a))

# ---------------------------------------------------------------- the great dial: face up, north to +z; joint 1 is its needle
model('compass_dial')
c = bone('case', -1, 0, 0, 0); n = bone('needle', c, 0, 0, 0)
disc(c, 12.6, -.2, 1.4, 2.1, 'enamel'); ring(c, 13.6, .2, 24, 4.0, 3.4, 2.6, 'brass', 'plate'); ring(c, 15.2, -.6, 24, 3.4, 2.0, 1.2, 'bronze', turn=.13)
star(c, .9, 11.4, 6.8, 3.6, .8, 'brass', 'ivory')
for k in range(16):
    if k % 4: a = k * math.pi / 8; cube(c, 10.9 * math.sin(a), .8, 10.9 * math.cos(a), .9, .7, 2.4, 'ivory', ry=math.degrees(a))
cube(c, 0, 1.2, 14.0, 2.2, 3.0, 2.2, 'jade', 'gem'); cube(c, 0, .2, 17.0, 3.6, 1.6, 1.8, 'brass'); cube(c, 0, .2, 18.6, 1.8, 1.4, 1.6, 'brass')   # the crown at north
for z, w, l in ((2.4, 3.2, 4.8), (6.4, 2.2, 3.4), (9.3, 1.2, 2.4)): cube(n, 0, 2.6, z, w, 1.2, l, 'ivory')
for z, w, l in ((-2.4, 3.2, 4.8), (-6.4, 2.2, 3.4), (-9.3, 1.2, 2.4)): cube(n, 0, 2.6, z, w, 1.2, l, 'crimson')
cube(n, 0, 2.9, 0, 4.2, 2.0, 4.2, 'brass', 'plate', ry=45); cube(n, 0, 4.1, 0, 2.2, 1.0, 2.2, 'jade', 'gem')

# ---------------------------------------------------------------- a small dial for rings of several
model('compass_mini')
c = bone('case', -1, 0, 0, 0); n = bone('needle', c, 0, 0, 0)
disc(c, 6, 0, 1.4, 2.4, 'enamel'); ring(c, 6.6, .2, 12, 3.8, 2.6, 1.8, 'brass', 'plate')
for k in range(4):
    a = k * math.pi / 2; cube(c, 2.6 * math.sin(a), .9, 2.6 * math.cos(a), 1.2, .6, 4.6, 'brass', ry=math.degrees(a)); cube(c, 1.6 * math.sin(a + .785), .85, 1.6 * math.cos(a + .785), .8, .5, 3, 'ivory', ry=math.degrees(a + .785))
cube(c, 0, .2, 8.2, 2.4, 1.6, 1.6, 'brass')
cube(n, 0, 1.8, 2.4, 1.8, .9, 4.4, 'ivory'); cube(n, 0, 1.8, -2.4, 1.8, .9, 4.4, 'crimson'); cube(n, 0, 2.2, 0, 2.2, 1.2, 2.2, 'jade', 'gem', ry=45)

# ---------------------------------------------------------------- a flying needle, point to +z, 34 long; finned both ways so it reads from behind
model('compass_needle')
b = bone('needle', -1, 0, 0, 0)
for z, w, l in ((8, 7.6, 2.4), (10.4, 5.6, 2.4), (12.8, 3.8, 2.4), (15.2, 2.2, 2.4), (17.2, 1.0, 1.8)):
    cube(b, 0, 0, z, w, 1.3, l, 'ivory'); cube(b, 0, 0, z, 1.3, w * .72, l, 'brass')
cube(b, 0, 0, -2, 1.8, 1.8, 20, 'brass', 'bands'); cube(b, 0, 0, 3.5, 3.4, 3.4, 2, 'bronze', 'plate'); cube(b, 0, 0, -3, 4.4, 4.4, 4.4, 'jade', 'gem')
for z, w, l in ((-10, 3.6, 2.4), (-12.4, 5.6, 2.4), (-14.8, 7.6, 2.4)):
    cube(b, 0, 0, z, w, 1.0, l, 'brass'); cube(b, 0, 0, z, 1.0, w * .8, l, 'brass')

# ---------------------------------------------------------------- the meridian lance, point to +z, 64 long
model('compass_lance')
b = bone('lance', -1, 0, 0, 0)
for z, w, h, l in ((12, 9, 5, 4), (16, 11, 6, 4), (20, 9, 5, 4), (24, 7, 4, 4), (28, 5, 3, 4), (31.5, 2.8, 2, 3), (34, 1.4, 1.2, 2)):
    cube(b, 0, 0, z, w, 1.6, l, 'ivory'); cube(b, 0, 0, z, 1.6, w * .8, l, 'ivory'); cube(b, 0, 0, z, h * .8, h * .8, l, 'brass', 'plate')
for z in (8, -6, -18): cube(b, 0, 0, z, 6.6, 6.6, 2.6, 'brass', 'plate'); cube(b, 0, 0, z, 8.4, 8.4, 1.0, 'bronze')
cube(b, 0, 0, -6, 3.6, 3.6, 34, 'bronze', 'bands'); cube(b, 0, 0, 1, 5.0, 5.0, 5.0, 'jade', 'gem'); cube(b, 0, 0, -12, 4.6, 4.6, 4.6, 'jade', 'gem')
for z, w in ((-22, 6), (-25, 9), (-28, 12)):
    cube(b, 0, 0, z, w, 1.4, 3.2, 'brass', 'plate'); cube(b, 0, 0, z, 1.4, w, 3.2, 'brass', 'plate')

# ---------------------------------------------------------------- a horseshoe magnet, its mouth to +z
model('compass_magnet')
b = bone('magnet', -1, 0, 0, 0)
cube(b, 0, 0, -8, 10, 5, 4, 'crimson', 'plate')
for s in (-1, 1):
    cube(b, s * 6.2, 0, -5.4, 4.2, 5, 4.4, 'crimson', 'plate'); cube(b, s * 7, 0, 0, 4.4, 5, 8, 'crimson', 'plate')
    cube(b, s * 7, 0, 4.6, 5.0, 5.6, 1.6, 'brass', 'plate'); cube(b, s * 7, 0, 7.6, 4.4, 5, 4.6, 'iron', 'plate')
cube(b, 0, 2.9, -8, 4, 1.2, 3, 'jade', 'gem')

# ---------------------------------------------------------------- the lodestone, a block 12 wide standing on 0
model('compass_lodestone')
b = bone('stone', -1, 0, 0, 0)
box(b, 0, 0, 0, 12, 10, 12, 'stone', art='chip'); box(b, 0, 10, 0, 13, 1.6, 13, 'iron', art='plate'); box(b, 0, -.4, 0, 13, 1.6, 13, 'iron', art='plate')
for s in (-1, 1):
    box(b, s * 6.2, 2.4, 0, .8, 5.4, 5.4, 'iron', art='plate'); box(b, 0, 2.4, s * 6.2, 5.4, 5.4, .8, 'iron', art='plate')
    box(b, s * 6.7, 3.9, 0, .5, 2.4, 2.4, 'jade', art='gem'); box(b, 0, 3.9, s * 6.7, 2.4, 2.4, .5, 'jade', art='gem')
box(b, 0, 11.6, 0, 6, 1, 6, 'brass', art='plate')

# ---------------------------------------------------------------- a brass cog and a scrap of iron, one joint each
model('compass_bits')
g = bone('cog', -1, 0, 0, 0); s = bone('scrap', -1, 0, 0, 0)
cube(g, 0, 0, 0, 7, 2.4, 7, 'brass', 'plate'); cube(g, 0, 0, 0, 7, 2.2, 7, 'brass', ry=45); cube(g, 0, .4, 0, 2.6, 2.6, 2.6, 'bronze')
for k in range(6):
    a = k * math.pi / 3; cube(g, 5.4 * math.sin(a), 0, 5.4 * math.cos(a), 2.4, 2.2, 2.6, 'brass', ry=math.degrees(a))
cube(s, 0, 0, 0, 4.6, 3, 8, 'iron', 'plate'); cube(s, 0, 2.0, 0, 3.0, 1.4, 6, 'iron'); cube(s, 1.6, -.6, 3.4, 2.4, 2.4, 3.4, 'iron', ry=24)

# ---------------------------------------------------------------- the four letters of the quarters, standing on 0, 10 wide 14 high; one joint each
model('compass_letters')
FONT = {'N': ['X...X', 'XX..X', 'XX..X', 'X.X.X', 'X..XX', 'X..XX', 'X...X'], 'E': ['XXXXX', 'X....', 'X....', 'XXXX.', 'X....', 'X....', 'XXXXX'],
        'S': ['.XXXX', 'X....', 'X....', '.XXX.', '....X', '....X', 'XXXX.'], 'W': ['X...X', 'X...X', 'X...X', 'X.X.X', 'X.X.X', 'XX.XX', 'X...X']}
for ch, rows in FONT.items():
    j = bone(ch, -1, 0, 0, 0)
    for r, row in enumerate(rows):
        i = 0
        while i < 5:
            if row[i] != 'X': i += 1; continue
            e = i
            while e < 5 and row[e] == 'X': e += 1
            box(j, (i + e - 5), (6 - r) * 2, 0, (e - i) * 2, 2, 3, 'brass', art='plate'); i = e

# ---------------------------------------------------------------- a map sheet lying flat, 32 wide: grid lines, a coast, a dotted route and its cross
model('compass_map')
b = bone('map', -1, 0, 0, 0)
cube(b, 0, 0, 0, 32, .8, 32, 'paper', 'chip')
for s in (-1, 1):
    cube(b, s * 16.6, .2, 0, 2.0, 1.6, 35, 'bronze', 'bands'); cube(b, 0, .1, s * 16.6, 31.4, 1.2, 1.4, 'brass')
for v in (-8, 0, 8): cube(b, v, .5, 0, .5, .3, 31, 'bronze'); cube(b, 0, .45, v, 31, .3, .5, 'bronze')
for x, z, w, d in ((-11, -9, 6, 2), (-7, -7, 3, 4), (-4, -4, 5, 2), (9, 7, 3, 7), (7, 12, 6, 3), (-12, 8, 4, 5)): cube(b, x, .65, z, w, .4, d, 'enamel')
for x, z in ((-9, 3), (-6, 1.5), (-3, -.5), (0, 0), (3, 2), (5.5, 4.5)): cube(b, x, .8, z, 1.6, .4, 1.6, 'ink')
for a in (45, -45): cube(b, 9, 1.0, 7, 1.6, .5, 8, 'crimson', ry=a)

# ---------------------------------------------------------------- brass dividers: hinge at y 24, the two legs are joints (turn them round z)
model('compass_dividers')
h = bone('head', -1, 0, 24, 0); l = bone('legL', h, 0, 24, 0); r = bone('legR', h, 0, 24, 0)
cube(h, 0, 24, 0, 5, 5, 4, 'brass', 'plate'); cube(h, 0, 28, 0, 2.4, 4, 2.4, 'bronze', 'bands'); cube(h, 0, 24, 2.3, 2.4, 2.4, .8, 'jade', 'gem')
for j, s in ((l, -1), (r, 1)):
    cube(j, s * 1.0, 16, 0, 2.6, 13, 2.2, 'brass', 'plate'); cube(j, s * 1.0, 6.5, 0, 1.8, 7, 1.8, 'iron'); cube(j, s * 1.0, 1.5, 0, 1.0, 3, 1.0, 'iron')

# ---------------------------------------------------------------- the north star: stands in the x y plane, 30 wide
model('compass_star')
b = bone('star', -1, 0, 0, 0)
for k in range(8):
    big = k % 2 == 0; a = k * math.pi / 4; l = 15 if big else 8.5; w = 5.2 if big else 3.6
    for f0, f1, q in ((0, .34, 1), (.34, .68, .6), (.68, 1, .24)):
        m = (f0 + f1) / 2 * l; ll = (f1 - f0) * l
        box(b, m * math.sin(a), m * math.cos(a) - ll / 2, 0, w * q, ll, 2.0 if big else 1.4, 'ivory' if big else 'brass', rot=(0, 0, -math.degrees(a)), at=(m * math.sin(a), m * math.cos(a), 0))
box(b, 0, -2.6, 0, 5.2, 5.2, 3.6, 'jade', art='gem')

# ---------------------------------------------------------------- a charted place's marker: point at 0, head above
model('compass_pin')
b = bone('pin', -1, 0, 0, 0)
for y, w in ((0, .8), (1.6, 1.8), (3.6, 3.2), (6, 5), (8.6, 7.4)): box(b, 0, y, 0, w, 2.6, w, 'crimson', art='plate')
box(b, 0, 11, 0, 9, 4, 9, 'crimson', art='plate'); box(b, 0, 15, 0, 7, 2, 7, 'crimson'); box(b, 0, 11.4, 0, 10, 1.4, 10, 'brass', art='plate'); box(b, 0, 11.6, 4.6, 3.6, 3.6, 1.2, 'jade', art='gem'); box(b, 0, 11.6, -4.6, 3.6, 3.6, 1.2, 'jade', art='gem')

finish(sys.argv[1], 'magic_kit_draft', 512)

sys.path.insert(0, __import__('os').path.dirname(__import__('os').path.abspath(__file__))); from sheet import Sheet, metal, noise
from PIL import Image
def ferro(u, e, R):
    """dark magnetic mana: near black, one hard cold window, a jade rim from below"""
    q = e+.08*np.sin(u*5+.6); o = np.zeros(e.shape+(3,)); o[:] = R[1]; o[q > .05] = R[2]; o[(q > .38) & (np.abs(u+.1) < .7)] = R[3]; o[(q > .60) & (q < .80) & (np.abs(u+.22) < .36)] = R[5]; o[np.abs(q-.02) < .07] = R[0]
    o[q < -.45] = R[2]; o[(q < -.62) & (np.abs(u) < .8)] = R[4]; o[np.abs(u) > .90] = R[0]; return o
def pull(u, e, R):
    """the field: running jade, lines along it"""
    q = e+.10*np.sin(u*3+.5); o = np.zeros(e.shape+(3,)); o[:] = R[1]
    for lo, k in ((-.50, 2), (0, 3), (.50, 4), (.84, 5)): o[q > lo] = R[k]
    o[np.abs(q+.50) < .05] = R[0]; o[np.abs(q-.22) < .05] = R[4]; o[np.abs(q+.22) < .05] = R[1]; return o
s = Sheet(sys.argv[1] + '/magic_kit_draft.png')
s.env(0, ferro, '05070E 0E1424 1B2A40 3B5F78 2FA886 D8FFF0'); s.env(1, pull, '05302A 0E6650 1FA47C 5CDCA8 B4FFDC FFFFFF'); s.env(2, metal, '2E0808 6E1410 B02A1A E8502C FF9468 FFE6C8'); s.env(3, metal, '3A2206 7A4A0C C08618 F0BE3C FFE68A FFFFF0')
a = np.array(s.im); H = lambda h: np.array([int(h[i:i+2], 16) for i in (0, 2, 4)], float)
# the painted face of a great dial, 128 x 128: night enamel, a sea chart in it, rings of gold
y, x = np.mgrid[0:64, 0:64]; u, v = (x-31.5)/32, (y-31.5)/32; d = np.hypot(u, v); w = np.arctan2(v, u); g = np.random.default_rng(4); nz = noise(g, 64, 64, 9)
f = np.full((64, 64, 4), 255.); f[..., :3] = H('0E2030'); f[nz > .55, :3] = H('14303E'); f[np.abs(nz-.55) < .035, :3] = H('2C7A66'); f[(np.abs(np.sin(w*8)) < .10) & (d > .3), :3] = H('3A6C72')
for r, t in ((.30, 'C08618'), (.62, '7A4A0C'), (.80, 'F0BE3C'), (.83, '7A4A0C')): f[np.abs(d-r) < .018, :3] = H(t)
k = (np.round((w/TAU_)*72) % 1 == 0); tick = np.abs((w/TAU_*36) % 1-.5) > .36; f[(d > .86) & (d < .95) & tick, :3] = H('FFE68A'); big = np.abs((w/TAU_*8) % 1-.5) > .44; f[(d > .66) & (d < .95) & big, :3] = H('FFF6D8')
a[104:232, 0:128] = np.kron(f, np.ones((2, 2, 1)))
# the degree tape, 256 x 32
f = np.full((16, 128, 4), 255.); f[..., :3] = H('0E2030'); f[4:12, :, :3] = H('14303E')
for r, t in ((0, '5A3408'), (1, 'F4C440'), (2, 'D09624'), (3, '5A3408'), (12, '5A3408'), (13, 'D09624'), (14, 'F4C440'), (15, '5A3408')): f[r, :, :3] = H(t)
for q in range(0, 128, 4): f[4:(11 if q % 32 == 0 else 9 if q % 16 == 0 else 6), q:q+(2 if q % 32 == 0 else 1), :3] = H('FFF6D8' if q % 16 == 0 else 'E0B850')
a[104:136, 128:384] = np.kron(f, np.ones((2, 2, 1)))
# stuffs for the cut faces: ivory, crimson, night, gold, jade
for q, t in enumerate(('BCAA80 E2D4AC F6EECE FFFBE8', '6E1410 A62418 D83C24 F86A40', '0A1420 12283A 1C4050 2C6A72', '9A6212 D09624 F4C440 FFE68A', '0E6650 1FA47C 5CDCA8 B4FFDC')):
    R = np.array([H(h) for h in t.split()]); z = noise(g, 16, 16, 4)*.8+.2*g.random((16, 16)); f = np.full((16, 16, 4), 255.); f[..., :3] = R[np.clip((z*4).astype(int), 0, 3)]; f[0, :, :3] = R[3]; f[-1, :, :3] = R[0]; f[:, 7:9, :3] = R[2]; a[144:176, 128+32*q:160+32*q] = np.kron(f, np.ones((2, 2, 1)))
s.im = Image.fromarray(a.astype(np.uint8))
own = np.full((32, 32, 4), 255.); own[..., :3] = H('5A3408'); own[2:30, 2:30, :3] = H('D09624'); own[2:20, 2:28, :3] = H('F4C440'); own[4:8, 4:24, :3] = H('FFE278'); own[4:6, 4:14, :3] = H('FFF8C8')
s.tiles(own); s.smear('05070E 0E6650 5CDCA8 B4FFDC FFFFFF'); s.save()
