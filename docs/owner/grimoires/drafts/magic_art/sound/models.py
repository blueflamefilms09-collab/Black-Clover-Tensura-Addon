"""Sound Magic's solid things (Minecraft-like): a great tuning fork, the mallet that strikes it, a silenced speaker.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['chrome'] = ramp('16263A 2E4C6C 4E7EA6 86B6D6 C8E8FA FFFFFF')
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

# a speaker struck out with a red cross (silence), facing +z; 0 = its middle
model('sound_mute')
q = bone('speaker', -1, 0, 0, 0)
cube(q, -7, 0, 0, 6, 9, 5, 'chrome')
for k, h in enumerate((9, 12, 15, 18)): cube(q, -3.2 + k * 1.9, 0, 0, 2, h, 4.4, 'black' if k < 3 else 'chrome')
x = bone('cross', -1, 0, 0, 0)
for a in (45, -45): cube(x, 9.5, 0, 0, 3, 15, 3.6, 'red', rot=(0, 0, a), at=(9.5, 0, 0))
finish(sys.argv[1], 'magic_kit_draft', 512)
