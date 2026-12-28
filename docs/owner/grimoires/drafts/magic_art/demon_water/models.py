"""Blocky figures of the Demon Water drawings, built and baked in Blender through spell_lib. Run: python -W ignore models.py out"""
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
from spell_lib import *
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['abyss'] = ramp('02090D 06202A 0A3A44 0F5A5C 17807A 2FAE9A')
R['ink'] = ramp('010304 03090C 071419 0C2128 143038')
R['belly'] = ramp('1D5A58 3A8F80 66BBA2 9FDFC4 D4F6E2')
R['tooth'] = ramp('7FA89C B8D8C8 E4F4E4 FAFFF4 FFFFFF')
R['venom'] = ramp('6A8A08 A8D010 DCF62A F4FF7A FDFFD0')
R['maw'] = ramp('12020E 24061C 3A0C2C 551640 702256')

def horn(b, x, y, z, rx, rz, segs, mat='ink'):
    """a horn that grows from x,y,z, leaning rx (back) and rz (out), in a few boxes that thin out and curl"""
    p = V((x, y, z))
    for k, (w, l) in enumerate(segs):
        box(b, p.x, p.y - .5, p.z, w, l + 1, w, mat, rot=(rx, 0, rz), at=(p.x, p.y, p.z))
        p = p + Euler((math.radians(rx), 0, math.radians(rz))).to_matrix() @ V((0, l, 0)); rx -= 16

def teeth(b, xs, y, zs, hs, up, w=2.0, tip=True):
    for z, h in zip(zs, hs):
        for s in (1, -1):
            x = s * xs(z)
            box(b, x, y - (0 if up else h * .6), z, w, h * .6, w, 'tooth')
            if tip: box(b, x, y + (h * .6 if up else -h), z, w * .55, h * .42, w * .55, 'tooth')

# ---------------------------------------------------------------- the eyeless hydra of Darkneros (front +z)
def hydra(name, full):
    global sk, jw
    model(name); sk = bone('skull', -1, 0, 0, 0); jw = bone('jaw', sk, 0, -2, 2)
    box(sk, 0, -5, -8, 13, 12, 10, 'abyss', art='scales')                # neck root
    box(sk, 0, -2, 3, 18, 11, 14, 'abyss', art='scales')                 # blind cranium
    box(sk, 0, 7, 2, 12, 4, 12, 'ink', art='bands')                      # brow plate, smooth where eyes should be
    box(sk, 0, 0, 16, 14, 8, 12, 'abyss', art='scales')                  # muzzle
    box(sk, 0, 1, 27, 11, 6, 10, 'abyss', art='scales')
    box(sk, 0, 2, 34, 8, 4, 5, 'ink')                                    # snout hook
    box(sk, 0, -3, 34, 4, 6, 4, 'ink')
    box(sk, 0, -3, 18, 11, 1.6, 26, 'maw')                               # roof of the mouth
    teeth(sk, lambda z: 5.6 if z < 20 else 4.4, -3, (9, 15, 21, 27), (4.5, 5.5, 5, 7), False, tip=full)
    if full: teeth(sk, lambda z: 2.0, -3, (33,), (6,), False)
    for s in (1, -1):
        horn(sk, s * 6, 8, -1, -62, -s * 16, ((4.6, 7), (3.2, 7), (2, 7), (1.1, 5)))
        horn(sk, s * 9, 3, 2, -68, -s * 52, ((3.2, 6), (2.2, 6), (1.2, 5)))
        if full: horn(sk, s * 9, -1, -5, -78, -s * 80, ((2.6, 5), (1.6, 5)), 'belly')
        if full: horn(sk, s * 5.5, 8, 15, -40, -s * 20, ((2.4, 4), (1.3, 4)))
        if not full: continue
        box(sk, s * 9.2, 0, 6, 1.4, 6, 9, 'ink', rot=(0, s * 8, 0))      # gill slits
        box(sk, s * 9.8, 1, 4, 1, 4, 1.2, 'belly'); box(sk, s * 9.8, 1, 8, 1, 4, 1.2, 'belly')
        box(sk, s * 4.2, 5.6, 30, 1.6, 1.4, 3, 'belly')                  # nostril pits
    for i, z in enumerate((-9, -3, 4, 11, 19) if full else (-6, 6)):                          # spine
        horn(sk, 0, 9 - (i > 2) * 2 - (i > 3), z, -45, 0, ((2.6, 6 - i * .6), (1.3, 5 - i * .5)), 'belly')
    box(jw, 0, -9, 8, 14, 4, 16, 'abyss', art='scales')
    box(jw, 0, -8.6, 23, 10, 3.4, 16, 'abyss', art='scales')
    box(jw, 0, -5.4, 18, 8, 1, 24, 'maw')
    box(jw, 0, -11, 14, 8, 2, 22, 'belly', art='plates')
    teeth(jw, lambda z: 5.2 if z < 18 else 3.6, -5, (8, 14, 20, 26), (4, 5, 4, 6), True, tip=full)
    for s in (1, -1):
        box(jw, s * 7, -7, 2, 2.6, 7, 6, 'abyss')                        # jaw hinge
        if full: horn(jw, s * 6, -9, 6, -130, -s * 30, ((2.4, 5), (1.2, 4)), 'belly')
    horn(jw, 0, -10, 28, 150, 0, ((2.4, 4), (1.2, 4)), 'ink')
hydra('demon_water_hydran', False)

# ---------------------------------------------------------------- one joint of a serpent's neck: scales, a spined back, a pale belly
model('demon_water_seg'); s0 = bone('seg', -1, 0, 0, 0)
box(s0, 0, -5, 0, 11, 10, 9, 'abyss', art='scales')
box(s0, 0, -6, 0, 8, 2, 9.4, 'belly', art='plates')
box(s0, 0, 4.6, -.6, 3, 2, 8, 'ink')
horn(s0, 0, 5, 1.5, -42, 0, ((2.8, 4.5), (1.4, 4.5)), 'belly')
for s in (1, -1): horn(s0, s * 5, 1, 0, -60, -s * 78, ((2.4, 4), (1.2, 3.6)), 'ink')

# ---------------------------------------------------------------- the deep serpent the caster becomes: horned, with eyes that are open
model('demon_water_serpent'); k0 = bone('skull', -1, 0, 0, 0); k1 = bone('jaw', k0, 0, -3, 2)
box(k0, 0, -5, -7, 13, 12, 9, 'ink', art='scales')
box(k0, 0, -3, 3, 17, 12, 13, 'ink', art='scales')
box(k0, 0, -1, 15, 12, 7, 13, 'abyss', art='plate')
box(k0, 0, 0, 25, 8, 5, 8, 'abyss', art='plate')
box(k0, 0, 4.4, 17, 3, 3, 20, 'ink', art='bands')
box(k0, 0, -3.6, 14, 10, 1.4, 24, 'maw')
teeth(k0, lambda z: 4.8 if z < 18 else 3.2, -3.6, (10, 17, 23, 28), (4, 4, 3.6, 7), False)
for s in (1, -1):
    box(k0, s * 7.6, 6.6, 8, 6, 3, 8, 'ink', rot=(0, s * 14, s * 20))       # heavy brow
    box(k0, s * 8.6, 2.6, 8.5, 1.6, 4, 6.4, 'venom')                        # the eye
    box(k0, s * 9.3, 2.8, 9.2, .8, 3.6, 1.2, 'ink')                         # slit
    horn(k0, s * 6.5, 8, 2, -58, -s * 30, ((5, 8), (3.6, 8), (2.4, 7), (1.3, 6)), 'belly')
    horn(k0, s * 8.5, 0, -2, -88, -s * 62, ((3, 7), (2, 6), (1.1, 5)), 'abyss')
    horn(k0, s * 4, -3, 26, -170, -s * 28, ((1.8, 4), (1, 4)), 'tooth')
    for k, (yy, l, a) in enumerate(((5, 14, -20), (-1, 18, 4), (-6, 12, 26))):
        box(k0, s * 11, yy, -6, 1, 3.4, l, 'belly', rot=(a, -s * 26, 0), at=(s * 9, yy + 2, 1))
for i, z in enumerate((-8, -1, 6)): horn(k0, 0, 9, z, -40, 0, ((3, 7), (1.5, 6)), 'belly')
box(k1, 0, -9, 12, 11, 3.6, 24, 'ink', art='scales')
box(k1, 0, -5.8, 13, 8, 1, 20, 'maw')
teeth(k1, lambda z: 4.2 if z < 18 else 3, -5.4, (9, 16, 22), (3.4, 4, 5), True)

# ---------------------------------------------------------------- the drowning claw: a hand of the deep with clawed fingers (palm down, fingers to +z)
model('demon_water_claw'); h0 = bone('palm', -1, 0, 0, 0)
box(h0, 0, -3, 0, 16, 6, 14, 'abyss', art='scales')
box(h0, 0, -4, -11, 10, 8, 9, 'abyss', art='scales')
box(h0, 0, -2.5, -18, 7, 5, 7, 'ink')
box(h0, 0, 3, 0, 11, 2, 10, 'ink', art='plate')
box(h0, 0, 4.8, -1, 6, 1.6, 6, 'venom'); box(h0, 0, 6.2, -1, 1.4, .8, 5, 'ink')      # an eye on the back of the hand
for s in (1, -1): horn(h0, s * 6, 3, -5, -68, -s * 30, ((2.8, 5), (1.6, 5)), 'belly')
for i, x in enumerate((-6, -2, 2, 6)):
    a = bone('f%d' % i, h0, x, 0, 6); b = bone('t%d' % i, a, x, 0, 16)
    l = 1 if i in (1, 2) else .85
    box(a, x, -2, 6 + 5 * l, 3.4, 4, 10 * l, 'abyss', art='bands')
    box(a, x, 1.4, 7.5, 2.4, 2, 3, 'ink')
    box(b, x, -1.7, 16 + 3 * l, 3, 3.4, 7, 'abyss', art='bands')
    box(b, x, -2.6, 16 + 8 * l, 2.2, 3, 5, 'tooth', rot=(24, 0, 0), at=(x, -.4, 16 + 6 * l))
    box(b, x, -5.4, 16 + 10 * l, 1.3, 3, 2, 'tooth', rot=(30, 0, 0), at=(x, -.4, 16 + 9 * l))
th = bone('thumb', h0, -8, -1, -3); tt = bone('thumbtip', th, -15, -1, 3)
box(th, -12, -3, 0, 4, 4, 10, 'abyss', art='bands', rot=(0, -48, 0), at=(-11.5, -1, 0))
box(tt, -15.5, -2.6, 7, 3.4, 3.4, 8, 'abyss', rot=(0, -10, 0), at=(-15.5, -1, 7))
box(tt, -16, -3.4, 13, 2, 2.6, 5, 'tooth', rot=(24, -10, 0), at=(-16, -1, 11))

# ---------------------------------------------------------------- the head of the tide spear: a barbed, fanged blade with one eye (points +z)
model('demon_water_spear'); p0 = bone('head', -1, 0, 0, 0)
box(p0, 0, -2.5, -10, 5, 5, 12, 'ink', art='bands')                   # socket
box(p0, 0, -5, -2, 9, 10, 8, 'abyss', art='scales')
box(p0, 0, -1.5, 9, 3.6, 3, 14, 'belly', art='flow')                  # mid rib
for s in (1, -1):
    box(p0, 0, s * 3.4 - 2, 7, 2.6, 4, 11, 'abyss', art='flow', rot=(s * 10, 0, 0), at=(0, s * 3.4, 2))    # the blade, broad and tapering
    box(p0, 0, s * 2.2 - 1.3, 16, 2.2, 2.6, 8, 'abyss', art='flow', rot=(s * 9, 0, 0), at=(0, s * 2.2, 13))
    horn(p0, 0, s * 5, -1, -90 if s > 0 else -90, 0, ((1, 1),)) if False else None
    box(p0, 0, s * 7 - 1.2, -6, 2.2, 2.4, 13, 'ink', rot=(s * 28, 0, 0), at=(0, s * 4, 0))       # barbs swept back
    box(p0, 0, s * 12 - .8, -14, 1.4, 1.6, 8, 'tooth', rot=(s * 30, 0, 0), at=(0, s * 10, -10))
    box(p0, s * 6, -1.4, -5, 2.4, 2.8, 12, 'ink', rot=(0, -s * 30, 0), at=(s * 4, 0, 0))
    box(p0, s * 11, -1, -13, 1.6, 2, 8, 'tooth', rot=(0, -s * 32, 0), at=(s * 9, 0, -9))
    box(p0, s * 4.7, -2.4, -2, 1, 4.6, 5.4, 'venom'); box(p0, s * 5.3, -2, -2, .6, 3.8, 1, 'ink')
box(p0, 0, -.9, 25, 1.8, 1.8, 7, 'tooth')                              # the point

# ---------------------------------------------------------------- the fin that cuts the ground, its foot at 0 (front +z)
model('demon_water_fin'); f0 = bone('fin', -1, 0, 0, 0)
for i, (y, l, z, w) in enumerate(((0, 22, 0, 4.4), (5, 18, -3, 3.8), (10, 14, -6, 3.2), (15, 10, -9, 2.6), (20, 7, -12, 2), (25, 4, -15, 1.4))):
    box(f0, 0, y, z, w, 5.6, l, 'ink' if i % 2 else 'abyss', art='scales')
    box(f0, 0, y + 1, z + l / 2 + 1, 1.2, 3, 3, 'tooth', rot=(-24, 0, 0))
horn(f0, 0, 29, -16, -80, 0, ((1.6, 5), (.9, 4)), 'tooth')
for s in (1, -1):
    box(f0, s * 2.6, 6, 2, .8, 4.4, 6, 'venom'); box(f0, s * 3.1, 6.4, 2.4, .5, 3.6, 1.2, 'ink')

# ---------------------------------------------------------------- the healing lantern: a small horned jelly with its eyes closed
model('demon_water_jelly'); j0 = bone('bell', -1, 0, 0, 0)
box(j0, 0, 0, 0, 16, 5, 16, 'belly', art='bands')
box(j0, 0, 5, 0, 13, 4, 13, 'belly', art='flow')
box(j0, 0, 9, 0, 8, 2.6, 8, 'tooth')
box(j0, 0, -2, 0, 9, 2.4, 9, 'venom')                                  # the light inside
for s in (1, -1):
    horn(j0, s * 5, 9, 0, -20, -s * 30, ((2.4, 3.6), (1.3, 3.6)), 'ink')
    box(j0, s * 3.6, 2.4, 8.1, 4, 1, .8, 'ink'); box(j0, s * 5.2, 1.6, 8.1, 1.2, 1, .8, 'ink')    # closed eyes
    for t in (1, -1): box(j0, s * 6.6, -3, t * 6.6, 2, 3.2, 2, 'abyss')

# ---------------------------------------------------------------- a plate of the abyss: a horned shield of deep-sea shell with an eye (faces +z)
model('demon_water_plate'); q0 = bone('plate', -1, 0, 0, 0)
box(q0, 0, -10, 0, 14, 18, 3, 'abyss', art='scales')
box(q0, 0, -14, -.4, 8, 4, 2.6, 'abyss', art='scales')
box(q0, 0, -17, -.8, 3, 3, 2, 'tooth')
for s in (1, -1):
    box(q0, s * 8.4, -8, -1.6, 4, 14, 2.6, 'ink', art='bands', rot=(0, s * 28, 0), at=(s * 7, 0, 0))
    horn(q0, s * 6, 7, 0, 10, -s * 34, ((3.6, 5), (2.2, 5), (1.2, 4)), 'tooth')
box(q0, 0, -5, 1.8, 10, 8, 1, 'ink')
box(q0, 0, -3.6, 2.4, 8, 5, 1, 'venom'); box(q0, 0, -3.8, 3, 1.4, 5.4, .8, 'ink')
for y in (-11, 5): box(q0, 0, y, 1.8, 12, 1.4, 1, 'belly')

finish(sys.argv[1], 'magic_kit_draft', 512)
