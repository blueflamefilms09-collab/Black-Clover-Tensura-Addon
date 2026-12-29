"""Chain Magic figures (own designs, blocky iron): spear tip, arrow tip, kunai, viper head, scorpion sting, iron ball, grappling claw, meat hook, chained fist.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.6

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['iron'] = ramp('08090F 12151E 1E232F 2F3645 4A5468 748098')        # the dark chain iron
R['steel'] = ramp('1B2130 343D52 566178 818DA6 B4C0D4 EEF4FF')       # ground edges
R['wrap'] = ramp('140E12 241A1E 362428 4A3034 644044')               # grip cord
R['venom'] = ramp('0C3A0E 1C6A14 38A022 6CD43A B0F468 EEFFC0')
R['red'] = ramp('3A0404 7A0A08 C01C10 F4442A FF9060 FFE0B0')

_paint = L.paint
def rusted(f, light):                                       # rust in patches and a bright worn edge on the iron
    out = _paint(f, light)
    if f['mat'] in ('iron', 'steel'):
        h, w = light.shape; g = L.seed('rust', f['id']); n = L.noise(g, h, w, 4); r = (n > .86) & (g.random((h, w)) < .5); k = .55 + .7 * light
        out[r] = np.clip(np.array((150, 74, 30), float) * k[r][:, None], 0, 255); deep = n > .93; out[deep] = np.clip(np.array((92, 40, 16), float) * k[deep][:, None], 0, 255)
        if f['art'] == 'plate' and min(h, w) > 2: out[0, :] = np.clip(out[0, :] * 1.35 + 40, 0, 255); out[:, 0] = np.clip(out[:, 0] * 1.2 + 22, 0, 255)
    return out
L.paint = rusted
def cube(b, x, y, z, w, h, d, mat, art='plate', rot=(0, 0, 0), at=None): box(b, x, y - h / 2, z, w, h, d, mat, rot=rot, at=at, art=art)      # y = middle
def blade(b, rows, thick, mat='iron', edge='steel', z0=0):
    """a flat blade along +z from [(z, width, length)]: dark body, bright ground edges, a ridge"""
    for z, w, d in rows:
        cube(b, 0, 0, z0 + z, w, thick, d, mat)
        for a in (-1, 1): cube(b, a * (w / 2 + .35), 0, z0 + z, .9, thick * .45, d, edge, art=None)
    zs = [z for z, w, d in rows]; cube(b, 0, 0, z0 + (zs[0] + zs[-1]) / 2, 1.1, thick + 1, zs[-1] - zs[0], edge, art=None)

# ---- the sharpened spear end of Chain Strike: eyelet 0, point to +z
model('chain_spear'); b = bone('spear', -1, 0, 0, 0)
cube(b, 0, 0, 1, 3, 3, 3, 'iron'); cube(b, 0, 0, 4, 4.6, 4.6, 2.4, 'steel'); cube(b, 0, 0, 6, 3.4, 3.4, 2, 'iron')
blade(b, [(8, 6, 2.6), (10.4, 9, 2.6), (13, 10, 2.8), (15.8, 8.4, 2.8), (18.6, 6.4, 2.8), (21.4, 4.4, 2.8), (24, 2.6, 2.6), (26, 1.2, 2)], 2.2)
for a in (-1, 1): cube(b, a * 6.2, 0, 7.6, 2.2, 1.4, 6, 'steel', rot=(0, a * 28, 0))

# ---- the arrow-tipped end of the binding: short, broad, deep barbs
model('chain_arrow'); b = bone('arrow', -1, 0, 0, 0)
cube(b, 0, 0, 1.5, 3, 3, 4, 'iron'); cube(b, 0, 0, 6, 8.6, 2.6, 4.4, 'iron'); cube(b, 0, 0, 10, 5.6, 2.6, 3.6, 'iron'); cube(b, 0, 0, 13, 2.8, 2.6, 2.6, 'steel'); cube(b, 0, 0, 15.2, 1.2, 2, 2, 'steel', art=None)
for a in (-1, 1): cube(b, a * 5.6, 0, 3.6, 2.4, 2, 6, 'steel', rot=(0, a * 24, 0))

# ---- kunai: ring pommel, cord grip, diamond blade
model('chain_kunai'); b = bone('kunai', -1, 0, 0, 0)
for x, y, z, w, h, d in ((-2.6, 0, 1.6, 1.6, 1.6, 4), (2.6, 0, 1.6, 1.6, 1.6, 4), (0, 0, 0, 6.8, 1.6, 1.6), (0, 0, 3.6, 5, 1.6, 1.6)): cube(b, x, y, z, w, h, d, 'steel', art=None)
cube(b, 0, 0, 8, 2.8, 2.8, 8, 'wrap', art='bands'); cube(b, 0, 0, 12.6, 6, 2.4, 1.6, 'iron')
blade(b, [(14.6, 5, 2.4), (16.8, 8.4, 2.4), (19, 7.4, 2.4), (21.2, 5.8, 2.4), (23.4, 4.2, 2.4), (25.6, 2.8, 2.4), (27.6, 1.2, 2)], 2)

# ---- viper head forged of chain iron: hinge of the jaw at z 2, snout to +z
model('chain_viper'); s = bone('skull', -1, 0, 0, 0); j = bone('jaw', s, 0, -1.2, 2.5)
cube(s, 0, 0, -.5, 6.4, 6, 3, 'iron'); cube(s, 0, .4, 3, 10.4, 6.4, 6, 'iron'); cube(s, 0, .2, 8, 8.4, 5, 5, 'iron'); cube(s, 0, -.2, 12.2, 6.4, 3.8, 4, 'iron'); cube(s, 0, -.3, 15, 4.4, 2.8, 2.4, 'steel')
cube(s, 0, 4, 2.2, 6, 1.4, 6, 'steel'); cube(s, 0, 3.2, 7.6, 3.6, 1.2, 5.4, 'steel'); cube(s, 0, 2.2, 12, 2.2, 1.2, 4.2, 'steel', art=None)
for a in (-1, 1):
    cube(s, a * 4.6, 3.4, 6.2, 2.6, 1.8, 4.4, 'steel', rot=(0, a * -10, a * -14))            # heavy brow
    cube(s, a * 4.5, 1.7, 7.4, .9, 1.9, 2.6, 'red', art=None); cube(s, a * 4.9, 1.7, 7.7, .4, 1.9, .7, 'iron', art=None)      # eye with a slit
    cube(s, a * 5.6, 2.6, -.2, 2, 2, 7, 'steel', rot=(-10, a * -28, 0))                      # swept back horns
    cube(s, a * 4.6, -1.6, 2.4, 1.6, 2.6, 5, 'iron', rot=(0, 0, a * 16))
    cube(s, a * 2.3, -3.6, 13.4, 1.3, 4.4, 1.3, 'steel', art=None, rot=(-8, 0, 0)); cube(s, a * 2.3, -6.2, 13.9, .7, 1.8, .7, 'steel', art=None, rot=(-18, 0, 0))     # fangs
    for z in (6.6, 9.4): cube(s, a * 2.7, -2.7, z, .8, 1.6, .8, 'steel', art=None)
    cube(s, a * 1.4, .5, 16.3, .9, .9, .5, 'red', art=None)
cube(j, 0, -2.6, 4.4, 8, 2.6, 5, 'iron'); cube(j, 0, -3, 9.4, 6, 2, 5.2, 'iron'); cube(j, 0, -3.1, 13.4, 3.8, 1.6, 3, 'steel')
cube(j, 0, -1.1, 8, 4.6, .6, 9, 'red', art=None)
for a in (-1, 1): cube(j, a * 1.7, -.9, 13.4, .9, 2.6, .9, 'steel', art=None); cube(j, a * 2.8, -1, 8, .8, 1.6, .8, 'steel', art=None)
cube(j, 0, -.7, 15.6, .7, .5, 4, 'red', art=None); 
for a in (-1, 1): cube(j, a * .9, -.7, 18.4, .5, .4, 2.2, 'red', art=None, rot=(0, a * 30, 0))

# ---- scorpion sting: the six-sided weight and the hooked venom barb, seen from the side
model('chain_sting'); b = bone('sting', -1, 0, 0, 0)
cube(b, 0, 0, 1, 3.4, 3.4, 3, 'steel'); cube(b, 0, 0, 5.4, 8, 8, 6, 'iron'); cube(b, 0, 0, 5.4, 9.4, 5, 5, 'iron', rot=(0, 0, 45)); cube(b, 0, 0, 5.4, 6, 10, 4.4, 'iron')
cube(b, 0, 0, 9.4, 6, 6, 2.6, 'steel'); cube(b, 0, .2, 12.2, 4.6, 4.6, 4, 'iron'); cube(b, 0, -.9, 15.4, 3.4, 3.6, 3.6, 'iron', rot=(22, 0, 0)); cube(b, 0, -3.2, 17.6, 2.4, 2.6, 3.6, 'steel', rot=(48, 0, 0))
cube(b, 0, -5.8, 18.6, 1.6, 3.6, 1.6, 'venom', art=None, rot=(-6, 0, 0)); cube(b, 0, -8.4, 18.2, .9, 2.4, .9, 'venom', art=None, rot=(10, 0, 0))
for a in (-1, 1): cube(b, a * 4.2, .2, 5.4, .6, 2.4, 3.4, 'venom', art=None); cube(b, a * 1.2, 3.4, 11, 1.2, 3, 1.4, 'steel', art=None, rot=(-34, 0, a * -20))

# ---- the huge iron ball, middle at 0, its eyelet to -z
model('chain_ball'); b = bone('ball', -1, 0, 0, 0)
cube(b, 0, 0, 0, 18, 12, 12, 'iron'); cube(b, 0, 0, 0, 12, 18, 12, 'iron'); cube(b, 0, 0, 0, 12, 12, 18, 'iron'); cube(b, 0, 0, 0, 15.4, 15.4, 15.4, 'iron')
for ax in range(3):
    for a in (-1, 1):
        for k, (sz, off) in enumerate(((3.6, 10), (2.2, 12), (1, 13.6))):
            p = [0, 0, 0]; p[ax] = a * off; d = [sz, sz, sz]; d[ax] = 2.2
            if not (ax == 2 and a == -1): cube(b, p[0], p[1], p[2], *d, 'steel' if k else 'iron')
for x in (-1, 1):
    for y in (-1, 1):
        for z in (-1, 1): cube(b, x * 7.6, y * 7.6, z * 7.6, 2.6, 2.6, 2.6, 'steel', art=None); cube(b, x * 9, y * 9, z * 9, 1.4, 1.4, 1.4, 'steel', art=None)
for x in (-2.4, 2.4): cube(b, x, 0, -11.4, 1.8, 2.4, 5, 'steel')
cube(b, 0, 0, -13.6, 6.6, 2.4, 1.8, 'steel')

# ---- grappling claw: eyelet at 0, three claws that curve back
model('chain_grapple'); b = bone('claw', -1, 0, 0, 0)
cube(b, 0, 0, 5, 3, 3, 10, 'iron'); cube(b, 0, 0, 1, 4.4, 4.4, 2, 'steel'); cube(b, 0, 0, 10.6, 5, 5, 3, 'iron'); cube(b, 0, 0, 13, 2.4, 2.4, 3, 'steel')
for k in range(3):
    a = k * 120 + 90
    for x, y, z, w, h, d, rx, mat in ((0, 4, 11.4, 2.4, 6, 2.4, -20, 'iron'), (0, 8, 10, 2.2, 4, 2.4, -55, 'iron'), (0, 9.8, 6.8, 2, 2, 4.6, 0, 'steel'), (0, 9.2, 3.8, 1.2, 1.2, 2.6, -18, 'steel')):
        box(b, x, y - h / 2, z, w, h, d, mat, rot=(rx, 0, a - 90), at=(0, 0, z), art='plate')

# ---- the hooked chain's great hook, flat in x z, eye at 0
model('chain_hook'); b = bone('hook', -1, 0, 0, 0)
for x in (-1.8, 1.8): cube(b, x, 0, 1.6, 1.6, 2.2, 4.4, 'steel', art=None)
cube(b, 0, 0, 4, 5.2, 2.2, 1.6, 'steel', art=None); cube(b, 0, 0, 10, 3.6, 3.2, 11, 'iron')
for x, z, w, d, ry, mat in ((-1, 17, 3.8, 5, 18, 'iron'), (-4, 20.4, 3.8, 5, 55, 'iron'), (-8.4, 21, 3.6, 5.4, 96, 'iron'), (-11.8, 18.6, 3.4, 5, 142, 'iron'), (-12.8, 14.4, 2.8, 5, 180, 'steel'), (-12.8, 10.4, 1.8, 3.6, 180, 'steel'), (-12.8, 8, .8, 1.8, 180, 'steel')):
    box(b, x, -1.4, z, w, 2.8, d, mat, rot=(0, ry, 0), art='plate')
cube(b, -10.4, 0, 12.2, 1.2, 1.6, 5.4, 'steel', art=None, rot=(0, -42, 0))
for x, z, ry in ((2.6, 15, 20), (-2.4, 22.8, 60), (-10, 23.4, 118)): cube(b, x, 0, z, .8, 1, 4.6, 'steel', art=None, rot=(0, ry, 0))

# ---- an arm bound in chain down to a weighted fist, knuckles to +z
model('chain_fist'); b = bone('fist', -1, 0, 0, 0)
cube(b, 0, 0, -5, 7, 7, 10, 'wrap', art='bands'); cube(b, 0, 0, 3.4, 9.4, 8.6, 7, 'iron')
for i, x in enumerate((-3.4, -1.15, 1.15, 3.4)):
    cube(b, x, 1.6, 8, 2.1, 4, 3.4, 'iron'); cube(b, x, -2.2, 7.4, 2.1, 3, 2.4, 'iron'); cube(b, x, 2, 10.2, 1.5, 1.8, 1.4, 'steel')
cube(b, -5.6, -1.6, 4.6, 2.4, 3, 6, 'iron', rot=(0, 16, 0))
for k, z in enumerate((-9, -6, -3, 0, 3)):                      # chain wound round and round, every second ring turned a little
    w = 8.6 if z < 1 else 10.8
    for x, y, ww, hh in ((0, w / 2, w, 1.7), (0, -w / 2, w, 1.7), (w / 2, 0, 1.7, w), (-w / 2, 0, 1.7, w)): cube(b, x, y, z + (k % 2) * .3, ww, hh, 1.8, 'steel' if k == 4 else 'iron', art='plate', rot=(0, 0, 9 * (k % 2 * 2 - 1)), at=(0, 0, z))

finish(sys.argv[1], 'magic_kit_draft', 512)
sys.path.insert(0, __import__('os').path.dirname(__import__('os').path.abspath(__file__))); from sheet import Sheet, metal
s = Sheet(sys.argv[1] + '/magic_kit_draft.png'); s.env(0, metal, '0A0B12 1A1E2A 303848 56617A 94A2BC EAF2FF'); s.env(1, metal, '14161E 3A4152 667088 95A1B8 C8D2E2 FFFFFF'); s.tiles(); s.smear('0E1018 39435A 7F8DAA C9D6EC FFFFFF'); s.save()
