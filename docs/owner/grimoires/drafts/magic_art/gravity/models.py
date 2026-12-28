"""Gravity Magic figures (own designs, blocky): torn ground blocks, a fist of pressed stone, the rock great sword, an anchor, the great weight, the shade of the demon king.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.25

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['void'] = ramp('05020A 0E0716 1A0E26 2A1A3A 40294E 5A3E66')       # stone pressed until it is black
R['crim'] = ramp('5A0828 96103E D2225C FF4A82 FF90B4 FFD6E4')       # the violet-red weight in its cracks
R['dirt'] = ramp('2A180E 44281A 5E3A24 7A5030 956A40 B08654')
R['grass'] = ramp('1E3A14 2C541C 3E7026 528C30 6CA83E 8CC454')
R['stone'] = ramp('26242C 3A3742 514D5A 6A6572 86818E A6A2AE')
R['iron'] = ramp('0C0A12 18141F 28222F 3C3446 564C62 787086')
R['hide'] = ramp('12040E 22081A 360C28 4C1238 66184A 862660')       # the skin of the wings

def cube(b, x, y, z, w, h, d, mat, art='chip', rot=(0, 0, 0), at=None): box(b, x, y - h / 2, z, w, h, d, mat, rot=rot, at=at, art=art)      # y = middle

# ---------------------------------------------------------------- ground blocks: one joint each, all round 0 so a block can be thrown alone
model('gravity_rubble')
s = bone('stone', -1, 0, 0, 0); g = bone('grass', -1, 0, 0, 0); d = bone('dark', -1, 0, 0, 0); v = bone('vein', -1, 0, 0, 0)
cube(s, 0, 0, 0, 8, 8, 8, 'stone'); cube(s, 2, 3, 2, 4.4, 3.2, 4.4, 'stone'); cube(s, -3, -2, -1.6, 3, 4, 5, 'stone')
cube(g, 0, -.8, 0, 8, 6.4, 8, 'dirt', art='dirt'); cube(g, 0, 3.2, 0, 8.4, 1.8, 8.4, 'grass', art='dirt')
for x, z in ((-2.6, 4), (1.8, 4), (4, -1), (-4, 1.2), (0, -4)): cube(g, x, 1.6, z, 1.6, 2, 1.6 if abs(x) < 4 else 2, 'grass', art='dirt')
cube(d, 0, 0, 0, 7, 6, 7, 'void'); cube(d, 1.4, 2.6, -1, 4, 4, 4, 'void', rot=(12, 20, 16)); cube(d, -2, -2, 1.6, 4, 3.6, 4, 'void', rot=(-14, 30, -8))
cube(v, 0, 0, 0, 8, 8, 8, 'void')
for a in (-1, 1):                                                        # the cracks glow through every side
    cube(v, a * 4.1, .5, -1, .4, 6, 1.1, 'crim', art=None, rot=(30, 0, 0)); cube(v, a * 4.1, -1.5, 1.6, .4, 3.6, .9, 'crim', art=None, rot=(-40, 0, 0))
    cube(v, -1, a * 4.1, .5, 6, .4, 1.1, 'crim', art=None, rot=(0, 34, 0)); cube(v, .5, 1.2, a * 4.1, 1.1, 6, .4, 'crim', art=None, rot=(0, 0, 38)); cube(v, -1.8, -1.8, a * 4.1, 1, 3.4, .4, 'crim', art=None, rot=(0, 0, -30))

# ---------------------------------------------------------------- a fist of pressed stone, knuckles to +z
model('gravity_fist')
f = bone('fist', -1, 0, 0, 0)
cube(f, 0, 0, -2, 14, 11, 9, 'void', art='chip')
for i, x in enumerate((-5.1, -1.7, 1.7, 5.1)):
    cube(f, x, 2.4 - (i in (0, 3)) * .5, 4.6, 3.1, 5.6, 6, 'void', art='chip'); cube(f, x, -2.8, 4.0, 3.0, 4.6, 4.6, 'void'); cube(f, x, 3.2, 7.75, 2.3, 2.2, .7, 'iron', art='plate')
    cube(f, x, 5.35 - (i in (0, 3)) * .5, 3.5, .8, .6, 4.4, 'crim', art=None)
cube(f, -7.6, -2.6, 2.0, 3.6, 4.2, 8, 'void', rot=(0, 14, 0)); cube(f, 0, 0, -8.5, 11, 9, 4.5, 'iron', art='plate'); cube(f, 0, 0, -12, 8.4, 7, 3, 'void')
for a in (-1, 1): cube(f, a * 7.1, 1, -2, .5, 1.2, 9, 'crim', art=None, rot=(22 * a, 0, 0)); cube(f, a * 3.5, 5.6, -2.5, 1.2, .5, 8, 'crim', art=None, rot=(0, 24 * a, 0))

# ---------------------------------------------------------------- the great sword of compressed rock: grip at 0, the point towards +z
model('gravity_sword')
w = bone('sword', -1, 0, 0, 0)
cube(w, 0, 0, -9, 3.4, 3.4, 4, 'void'); cube(w, 0, 0, -4, 2.4, 2.4, 8, 'dirt', art='bands'); cube(w, 0, 0, 1.2, 15, 3.6, 3.4, 'void'); cube(w, -8, 0, 2.2, 3, 3, 4, 'stone', rot=(0, -20, 0)); cube(w, 8, 0, 2.2, 3, 3, 4, 'stone', rot=(0, 20, 0))
for z, wd, th in ((8, 11, 4.2), (15, 12, 4.0), (22, 11, 3.8), (29, 10, 3.5), (35.5, 8.4, 3.1), (40.5, 6, 2.6), (44, 3.8, 2.1), (46.6, 1.8, 1.5)):
    h = 3 if z > 36 else 3.6
    cube(w, 0, 0, z - .2 if z < 40 else z, wd, th, 7.6 if z < 36 else h + 1.6, 'stone')
for z, x, wd, ln in ((7, -4.9, 1.6, 4), (13, 5.4, 1.8, 3), (19, -5.3, 1.8, 5), (27, 4.6, 1.5, 4), (32, -4.3, 1.4, 3)): cube(w, x, 0, z, wd, 1.9, ln, 'void', rot=(0, 18 if x > 0 else -18, 0))
for a in (-1, 1):
    cube(w, 0, a * 2.15, 18, 2.2, .5, 26, 'crim', art=None)
    for z, x, r in ((12, 1.9, 40), (21, -1.9, -40), (29, 1.7, 40)): cube(w, x, a * 2.1, z, 1, .45, 5, 'crim', art=None, rot=(0, r, 0))
    cube(w, 0, a * 1.9, 1.2, 3, .5, 3, 'crim', art=None, rot=(0, 45, 0))

# ---------------------------------------------------------------- an anchor of pressed iron, its crown on the ground at 0, the eye on top
model('gravity_anchor')
a_ = bone('anchor', -1, 0, 0, 0)
cube(a_, 0, 13, 0, 3.6, 22, 3.6, 'iron', art='plate'); cube(a_, 0, 1.6, 0, 6, 3.6, 5, 'void'); cube(a_, 0, 21, 0, 16, 2.8, 2.8, 'iron', art='plate')
for a in (-1, 1):
    cube(a_, a * 8.6, 21, 0, 2.6, 4.2, 4.2, 'void'); cube(a_, a * 5, 2.8, 0, 8, 3.4, 3.4, 'iron', art='plate', rot=(0, 0, a * 22)); cube(a_, a * 9.8, 6.4, 0, 3.6, 7, 3.4, 'iron', art='plate', rot=(0, 0, a * -14))
    cube(a_, a * 10.6, 10.6, 0, 5.8, 3.2, 1.8, 'void', rot=(0, 0, a * -40)); cube(a_, a * 3.4, 27.4, 0, 2, 7, 2, 'iron', art='plate')
    cube(a_, 0, 12, a * 1.9, 1, 15, .4, 'crim', art=None)
cube(a_, 0, 31.6, 0, 8.8, 2, 2, 'iron', art='plate'); cube(a_, 0, 24.8, 0, 6, 1.8, 2.8, 'void')

# ---------------------------------------------------------------- the great weight: stepped, broad at the foot, a ring handle, one burning eye of a crack on every side
model('gravity_weight')
q = bone('weight', -1, 0, 0, 0)
cube(q, 0, 2.5, 0, 28, 5, 28, 'void'); cube(q, 0, 11, 0, 23, 12, 23, 'iron', art='plate'); cube(q, 0, 19, 0, 18, 4, 18, 'void'); cube(q, 0, 22, 0, 12, 2, 12, 'iron', art='plate')
for a in (-1, 1): cube(q, a * 4.6, 26, 0, 2.6, 6, 3, 'void')
cube(q, 0, 30, 0, 12, 2.6, 3, 'void')
for a in (-1, 1):
    for k in (0, 1):
        def side(x, y, wd, ht, r=0):
            if k: cube(q, a * 11.7, y, x, .5, ht, wd, 'crim', art=None, rot=(r, 0, 0))
            else: cube(q, x, y, a * 11.7, wd, ht, .5, 'crim', art=None, rot=(0, 0, r))
        side(0, 11, 2.2, 8); side(-3.4, 12.6, 6, 1.4, 34); side(3.4, 12.6, 6, 1.4, -34); side(-3.4, 8.4, 6, 1.4, -34); side(3.4, 8.4, 6, 1.4, 34)
    for x in (-10, 10): cube(q, x, 5.6, a * 12.6, 3, 3, 3, 'stone')

# ---------------------------------------------------------------- the shade of the demon king: chest at 0, looking +z, long horns, a broken crown, wide wings, hands that press down
model('gravity_demon')
root = bone('root', -1, 0, 0, 0); head = bone('head', root, 0, 8, 0)
armR = bone('armR', root, 9, 5, 0); handR = bone('handR', armR, 22, 3, 6); armL = bone('armL', root, -9, 5, 0); handL = bone('handL', armL, -22, 3, 6)
wingR = bone('wingR', root, 5, 6, -5); wingL = bone('wingL', root, -5, 6, -5)
cube(root, 0, 2, 0, 17, 10, 9, 'void'); cube(root, 0, -7, 0, 11, 8, 7, 'void'); cube(root, 0, -14, 0, 7, 6, 5, 'iron'); cube(root, 0, -19, 0, 3.6, 5, 3, 'void')
cube(root, 0, 2, 4.7, 4, 5, .6, 'crim', art=None, rot=(0, 0, 45))
for a in (-1, 1): cube(root, a * 5, 4.4, 4.7, 6, 1.1, .5, 'crim', art=None, rot=(0, 0, a * 26)); cube(root, a * 9.5, 7.4, 0, 8, 5, 10, 'iron', art='plate'); cube(root, a * 12, 11.4, 0, 2.4, 5, 2.4, 'void', rot=(0, 0, a * -30))
cube(head, 0, 12.5, 0, 9, 9, 8, 'void'); cube(head, 0, 9, 3, 6, 3, 3.6, 'iron')
for a in (-1, 1):
    cube(head, a * 2.4, 13, 4.2, 2.8, 1.3, .5, 'crim', art=None, rot=(0, 0, a * 16))
    cube(head, a * 6.6, 15, 0, 6, 3.4, 3.4, 'iron', art='plate', rot=(0, 0, a * 22)); cube(head, a * 10.4, 19, 0, 3, 7, 3, 'iron', art='plate', rot=(0, 0, a * -20)); cube(head, a * 11, 24.4, 0, 1.8, 6, 1.8, 'stone', rot=(0, 0, a * 10))
    cube(head, a * 2.8, 18.4, 1, 1.6, 4 , 1.6, 'crim', art=None, rot=(0, 0, a * -10))
cube(head, 0, 19.6, 1, 2, 6.4, 1.8, 'crim', art=None); cube(head, 0, 17, .5, 9.6, 1.6, 8.6, 'iron', art='plate')
for a, arm, hand in ((1, armR, handR), (-1, armL, handL)):
    cube(arm, a * 13.5, 4.5, 1, 10, 5, 5.4, 'void', rot=(0, 0, a * -5)); cube(arm, a * 19, 3.4, 4, 5.4, 4.6, 9, 'iron', art='plate', rot=(0, a * -18, 0))
    cube(hand, a * 23, 2.4, 9, 10, 3.4, 8, 'void')
    for i in range(4):
        x = a * (19.4 + i * 2.6); cube(hand, x, 2.2, 15.4, 2, 2.4, 6.4, 'void'); cube(hand, x, .4, 19, 1.6, 4, 2, 'iron'); cube(hand, x, -2, 19, 1, 2, 1, 'crim', art=None)
    cube(hand, a * 17, 2, 11, 2.4, 2.4, 6, 'void', rot=(0, a * -30, 0))
for a, wg in ((1, wingR), (-1, wingL)):
    box(wg, a * 10.5, 9.6, -6, 13, 2.2, 1.8, 'iron', rot=(0, 0, a * 34)); box(wg, a * 24, 13.6, -6, 18, 2.0, 1.6, 'iron', rot=(0, 0, a * -8)); cube(wg, a * 33.5, 18.4, -6, 1.2, 5, 1.2, 'stone', rot=(0, 0, a * -28))
    # the skin: one column beside the next, long where a finger ends and short between, so the lower edge is scalloped
    for x, top, low in ((7, 8, -5), (11, 12, -1), (15, 15, -12), (19, 16, -4), (23, 15, -1), (27, 14, -9), (31, 14, -3), (35, 13, 3)):
        cube(wg, a * x, (top + low) / 2, -6.6, 4.05, top - low, .7, 'hide', art=None)
    for x0, y0, x1, y1 in ((16, 14, 15, -12), (16, 14, 27, -9), (16, 14, 36, 4), (16, 14, 7, -5)):
        cube(wg, a * (x0 + x1) / 2, (y0 + y1) / 2, -5.9, math.hypot(x1 - x0, y1 - y0), 1.1, .9, 'iron', art=None, rot=(0, 0, math.degrees(math.atan2(y1 - y0, a * (x1 - x0)))))

finish(sys.argv[1], 'magic_kit_draft', 512)
