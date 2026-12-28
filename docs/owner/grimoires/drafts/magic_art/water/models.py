"""Blocky figures of the Water drawings, built and baked in Blender through spell_lib. Run: python -W ignore models.py out"""
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
from spell_lib import *
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['deep'] = ramp('061A4A 0B2C74 1246A4 1C66CC 2E8CE6 5AB6F6')
R['aqua'] = ramp('0E5AA8 1C86D6 34AEEE 66D0FA A6E8FF DCF8FF')
R['foam'] = ramp('7FC0E8 AEDCF6 D6F0FF EEFAFF FFFFFF FFFFFF')
R['glow'] = ramp('9FF4FF D8FFFF F4FFFF FFFFFF FFFFFF')
R['maw'] = ramp('04102E 081C48 0E2C66 164088 20569E')
R['pearl'] = ramp('6E86B8 9AB2D8 C4D6EE E4EEFA F8FCFF FFFFFF')

def horn(b, x, y, z, s, lean, segs, mat):
    """a horn swept back and up, in a few boxes that thin out"""
    p = V((x, y, z)); a = -55
    for k, (w, l) in enumerate(segs):
        box(b, p.x, p.y - w / 2, p.z, w, w, l + 1.2, mat, rot=(0, 0, 0), at=None) if False else None
        m = Euler((math.radians(a), 0, 0)).to_matrix(); d = m @ V((0, l, 0))
        box(b, p.x, p.y, p.z, w, l + 1.0, w, mat, rot=(a, 0, s * lean), at=(p.x, p.y, p.z))
        p = p + Euler((math.radians(a), 0, math.radians(s * lean))).to_matrix() @ V((0, l, 0)); a -= 14

# ---------------------------------------------------------------- the great sea dragon's head (front +z)
model('water_head'); sk = bone('skull', -1, 0, 0, 0); jw = bone('jaw', sk, 0, -3, 6)
box(sk, 0, -5, -4, 17, 15, 12, 'deep', art='scales')                 # neck root
box(sk, 0, -4, 8, 22, 15, 16, 'deep', art='scales')                  # cranium
box(sk, 0, -3, 22, 16, 9, 14, 'aqua', art='plate')                   # muzzle
box(sk, 0, -2, 33, 13, 7, 10, 'aqua', art='plate')
box(sk, 0, -1, 39, 9, 6, 4, 'deep')                                  # nose tip
box(sk, 0, 5, 27, 5, 3, 22, 'deep', art='bands')                     # ridge of the nose
box(sk, 0, -5, 22, 14, 2, 30, 'maw')                                 # roof of the mouth
for s in (1, -1):
    box(sk, s * 4, 4, 37, 3, 3, 4, 'foam')                            # nostrils
    box(sk, s * 9, 7, 17, 7, 5, 9, 'deep', rot=(0, s * 12, -s * 14))  # brow
    box(sk, s * 10.4, 3.5, 17.5, 2, 4, 6, 'glow')                     # eye
    box(sk, s * 10.8, 4.2, 18.6, 2, 2.4, 2, 'maw')
    box(sk, s * 11.5, -3, 10, 2, 10, 12, 'aqua', rot=(0, s * 8, 0))   # cheek plate
    horn(sk, s * 8, 9, 9, s, -18, ((6, 10), (4.4, 9), (3, 8), (1.8, 6)), 'foam')
    horn(sk, s * 11, 2, 6, s, -48, ((3.4, 8), (2.4, 7), (1.4, 5)), 'pearl')
    # cheek fins: a fan of thin blades
    for k, (yy, l, a) in enumerate(((6, 17, -18), (0, 20, 2), (-5, 15, 24))):
        box(sk, s * 13.2, yy, 2 - k, 1.2, 4, l, 'aqua' if k % 2 else 'foam', rot=(a, -s * 22, 0), at=(s * 11.5, yy + 2, 8))
    for i, z in enumerate((38, 33, 28, 23, 18)):                      # upper teeth
        h = 6 if i in (0, 2) else 3.6
        box(sk, s * (5.6 if z > 26 else 6.8), -5 - h + 1, z, 2.2, h, 2.4, 'foam')
    box(jw, s * 6.5, -10, 12, 3, 8, 8, 'deep')                       # jaw hinge
    for i, z in enumerate((34, 29, 24, 19)):                          # lower teeth
        h = 5 if i == 1 else 3
        box(jw, s * 5.2, -6, z, 2, h, 2.2, 'foam')
for i, z in enumerate((12, 4, -3)):                                   # crest
    box(sk, 0, 10 - i, z, 2, 10 - i * 1.6, 7, 'foam', rot=(-34, 0, 0), at=(0, 10 - i, z))
box(jw, 0, -10, 22, 13, 4, 30, 'deep', art='scales')                  # lower jaw
box(jw, 0, -11, 33, 8, 3, 10, 'aqua')
box(jw, 0, -6.4, 21, 10, 1, 27, 'maw')
box(jw, 0, -5.8, 20, 5, 1.2, 18, 'aqua')                             # tongue
box(jw, 0, -16, 34, 2, 6, 3, 'foam', rot=(-40, 0, 0))                # chin spike

# ---------------------------------------------------------------- the leaner serpent of the Wrath
model('water_serpent'); sk = bone('skull', -1, 0, 0, 0); jw = bone('jaw', sk, 0, -3, 4)
box(sk, 0, -4, -3, 12, 11, 10, 'deep', art='scales')
box(sk, 0, -3, 8, 15, 11, 13, 'deep', art='scales')
box(sk, 0, -2, 22, 10, 7, 17, 'deep', art='plate')
box(sk, 0, 4, 22, 3, 2, 18, 'aqua', art='bands')
box(sk, 0, -1, 33, 7, 5, 8, 'aqua')
box(sk, 0, -3.5, 20, 9, 1.5, 26, 'maw')
box(sk, 0, 2, 36, 2, 9, 3, 'foam', rot=(-30, 0, 0))                  # nose blade
for s in (1, -1):
    box(sk, s * 7.2, 3, 14, 1.8, 3, 6, 'glow'); box(sk, s * 6.5, 6.4, 14, 5, 2.6, 9, 'aqua', rot=(0, 0, -s * 24))
    horn(sk, s * 5, 7, 6, s, -10, ((3.4, 11), (2.4, 10), (1.4, 8)), 'aqua')
    for k, (a, l) in enumerate(((-42, 19), (-12, 22), (18, 18), (48, 13))):     # a ruff of spines
        box(sk, s * 8, -.5, 3, 1, 2.4, l, 'foam', rot=(a, s * 38, 0), at=(s * 7, .7, 8)) if False else None
        box(sk, s * 8.2, -.5, 8 - l, 1.4, 3, l, 'foam' if k % 2 else 'aqua', rot=(a, -s * 30, 0), at=(s * 7.4, 1, 8))
    for i, z in enumerate((32, 27, 22, 17)):
        h = 5 if i == 0 else 3
        box(sk, s * 3.8, -3.5 - h + 1, z, 1.6, h, 1.8, 'foam')
        box(jw, s * 3.4, -5.5, z - 2.5, 1.5, 3, 1.6, 'foam')
box(jw, 0, -8.5, 17, 9, 3.5, 28, 'deep', art='scales')
box(jw, 0, -5.4, 16, 6, .8, 24, 'maw')

# ---------------------------------------------------------------- a length of the body, and the tail fluke
model('water_seg'); b = bone('body', -1, 0, 0, 0)
box(b, 0, -7, 0, 14, 14, 13, 'deep', art='scales')
box(b, 0, -8.2, 0, 10, 2.4, 11, 'foam', art='plates')
box(b, 0, 6.6, -1, 1.6, 9, 7, 'foam', rot=(-32, 0, 0), at=(0, 7, 1))
box(b, 0, 6, 2, 3, 2.6, 8, 'aqua')
for s in (1, -1):
    box(b, s * 7.4, -2, -1, 1.2, 6, 8, 'aqua', rot=(0, s * 24, 0), at=(s * 7, 1, 2))

model('water_fluke'); b = bone('fluke', -1, 0, 0, 0)
box(b, 0, -3, -4, 6, 6, 12, 'deep', art='scales')
for s in (1, -1):
    for k, (l, a, mm) in enumerate(((20, 16, 'aqua'), (24, 34, 'foam'), (16, 54, 'aqua'))):
        box(b, 0, -1, -8 - l / 2, 2.0 - k * .3, 3.6 - k * .6, l, mm, rot=(s * a, 0, 0), at=(0, .5, -6))

# ---------------------------------------------------------------- the Valkyrie's tide lance (points to +z)
model('water_lance'); b = bone('lance', -1, 0, 0, 0)
box(b, 0, -1.5, -16, 3, 3, 14, 'gold', art='bands')                  # grip
box(b, 0, -3, -20, 6, 6, 5, 'gold', art='plate')                     # pommel
for k, (w, z, mm) in enumerate(((15, -2, 'gold'), (12, 1.4, 'deep'), (9, 4.4, 'gold'))):   # vamplate, twelve cornered
    for turn in (0, 30, 60):
        box(b, 0, -w / 2, z + turn * .004, w, w, 3.6, mm, rot=(0, 0, turn), art='plate')
for k, (w, l, z, mm) in enumerate(((11, 12, 12, 'aqua'), (11.6, 3, 21, 'gold'), (9.6, 11, 25, 'deep'), (8.2, 11, 35, 'aqua'), (8.4, 3, 43, 'gold'), (6.2, 10, 47, 'deep'), (4.6, 9, 56, 'aqua'), (3, 8, 64, 'pearl'), (1.6, 6, 71, 'foam'))):
    w *= 1.35; box(b, 0, -w / 2, z, w, w, l, mm, rot=(0, 0, 0 if k % 2 == 0 else 45), art='plate' if w > 3 else None)
for s in (1, -1):
    for a in (0, 90):
        box(b, 0, -1, -1, 2.0, 2, 1, 'gold') if False else None
    box(b, s * 11, -1.5, -1, 8, 3, 3, 'pearl', rot=(0, s * 34, 0), at=(s * 7, 0, -1))     # little wings at the guard
    box(b, s * 14.5, -1, -5, 7, 2, 2.4, 'foam', rot=(0, s * 48, 0), at=(s * 11, 0, -3))

# ---------------------------------------------------------------- one scale of the mail
model('water_scale'); b = bone('scale', -1, 0, 0, 0)
box(b, 0, 6, 0, 13, 8, 2, 'deep', art='plate')
box(b, 0, 3, 0, 10, 3, 2, 'deep', art='plate')
box(b, 0, .6, 0, 6, 2.4, 2, 'aqua')
box(b, 0, -1.2, 0, 2.6, 1.8, 2, 'foam')
box(b, 0, 6, 1.1, 8, 7, 1, 'aqua', art='plate')
box(b, 0, 7, 1.9, 2, 6, 1, 'foam')

# ---------------------------------------------------------------- the Valkyrie's tide lance
finish(sys.argv[1], 'magic_kit_draft', 512)
