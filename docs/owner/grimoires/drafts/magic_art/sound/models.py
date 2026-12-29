"""Sound Magic's solid things (Minecraft-like): a great tuning fork, the mallet that strikes it, a silenced speaker.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['chrome'] = ramp('0E1420 222E42 40526E 6E86A6 AEC4DC F4FAFF')
R['dull'] = ramp('0C0B10 1C1A22 302C36 48424E 665E6C 8C8494')
R['pale'] = ramp('3A3A44 5A5C68 82848F B0B2BC D8DAE2 FFFFFF')
R['hum'] = ramp('0E4C78 1E78B0 3CAADC 70C8F0 B8ECFF FFFFFF')
R['black'] = ramp('08090E 12141C 1E222E 2C3242 3E465A')
R['grip'] = ramp('2C1A0A 4A2E14 6C4620 8E6232 B08248 CCA062')
R['red'] = ramp('3A060C 7A101A B81E26 E83A36 FF7A60 FFC0A0')
def cube(b, x, y, z, w, h, d, mat, art='plate', rot=(0, 0, 0), at=None): box(b, x, y - h / 2, z, w, h, d, mat, rot=rot, at=at, art=art)      # y = middle

# a tuning fork, standing, its prongs up, the middle of the fork (where the prongs join) at 0
model('sound_fork')
f = bone('fork', -1, 0, 0, 0)
cube(f, 0, -12, 0, 3, 12, 3, 'chrome'); cube(f, 0, -19, 0, 5, 3, 5, 'chrome'); cube(f, 0, -5, 0, 5, 2.4, 4, 'hum', art=None)
cube(f, 0, -2.4, 0, 7, 3, 4, 'chrome'); cube(f, 0, .2, 0, 12, 3.4, 4, 'chrome')
for s in (-1, 1):
    g = bone('prong%d' % s, f, 4.3 * s, 1, 0)
    cube(g, 4.3 * s, 12, 0, 3.4, 21, 4, 'chrome'); cube(g, 4.3 * s, 23.6, 0, 3.4, 2.4, 4, 'hum', art=None); cube(g, 4.3 * s, 25.4, 0, 2.2, 1.2, 2.6, 'hum', art=None)
    cube(g, 2.4 * s, 12, 0, .6, 19, 1.6, 'hum', art=None)

# the mallet: its grip down, its head at the top, round the hand at 0
model('sound_mallet')
m = bone('mallet', -1, 0, 0, 0)
cube(m, 0, 6, 0, 2, 16, 2, 'grip', art=None); cube(m, 0, -1, 0, 2.6, 3, 2.6, 'black')
cube(m, 0, 16.5, 0, 8, 6, 6, 'black'); cube(m, -4.4, 16.5, 0, 1.4, 5, 5, 'hum', art=None); cube(m, 4.4, 16.5, 0, 1.4, 5, 5, 'hum', art=None); cube(m, 0, 16.5, 0, 3, 6.6, 6.6, 'chrome')

# the bell of Silence: its crown at 0, mouth at y -21; the clapper is a bone of its own, bound in cloth
model('sound_bell'); b = bone('bell', -1, 0, 0, 0)
cube(b, 0, 2, 0, 3, 3, 3, 'dull', art=None); cube(b, 0, 4.4, 0, 7, 2.2, 2.6, 'dull')
for y, h, w in ((-.8, 2.6, 11), (-4, 4, 17), (-9.6, 7.4, 19.6), (-16, 5.6, 21.6), (-20.2, 3, 26)):
    for r in (0, 45): cube(b, 0, y, 0, w, h - (r > 0) * .3, w * .46, 'dull', rot=(0, r, 0), at=(0, y, 0), art=None); cube(b, 0, y, 0, w * .46, h - (r > 0) * .3 - .1, w, 'dull', art=None, rot=(0, r, 0), at=(0, y, 0))
for r in (0, 45): cube(b, 0, -12.2, 0, 20.6, 1, 9.6, 'pale', art=None, rot=(0, r, 0), at=(0, -12.2, 0)); cube(b, 0, -12.2, 0, 9.6, 1.1, 20.6, 'pale', art=None, rot=(0, r, 0), at=(0, -12.2, 0))
c = bone('clapper', b, 0, -4, 0)
cube(c, 0, -14, 0, 1.6, 20, 1.6, 'black', art=None); cube(c, 0, -25, 0, 7, 6, 7, 'red', art='bands'); cube(c, 0, -29, 0, 4, 2.4, 4, 'red', art=None)
finish(sys.argv[1], 'magic_kit_draft', 512)

sys.path.insert(0, __import__('os').path.dirname(__import__('os').path.abspath(__file__))); from sheet import Sheet, metal, noise
def air(u, e, R):
    """pressed air: flat steps of colour from the bright lip down to the deep, each step with a hard contour, no mirror horizon"""
    w = .07*np.sin(u*5+.6)+.04*np.sin(u*13); q = e+w; o = np.zeros(e.shape+(3,)); o[:] = R[1]
    for lo, k in ((-.62, 2), (-.14, 3), (.50, 4), (.90, 5)): o[q > lo] = R[k]
    for at, k in ((-.62, 0), (-.14, 1), (.50, 2)): o[np.abs(q-at) < .045] = R[k]
    o[(q > .16) & (q < .22)] = R[4]; o[(q < -.36) & (q > -.42)] = R[3]; return o
s = Sheet(sys.argv[1] + '/magic_kit_draft.png'); s.env(0, air, '061226 0D356A 1B78B4 4CC2E8 A8ECFB FFFFFF'); s.env(1, air, '10081E 2A1356 5829A0 955ADE D2AAFA FFF2FF'); s.env(2, metal, '0E0E14 24242E 3E404C 666A78 9CA0AE E4E6EE'); s.env(3, metal, '3A2614 6E4A26 A67C44 D2AC68 EED79A FFF6D8')
own = np.full((32, 32, 4), 255.)                    # one lamp of a level meter: dark frame, lit glass in three steps, a glint
own[..., :3] = (13, 53, 106); own[2:30, 2:30, :3] = (27, 120, 180); own[2:18, 4:28, :3] = (76, 194, 232); own[4:10, 6:22, :3] = (168, 236, 251); own[4:6, 6:14, :3] = 255
s.tiles(own); s.smear('061226 0D356A 4CC2E8 A8ECFB FFFFFF'); s.save()
