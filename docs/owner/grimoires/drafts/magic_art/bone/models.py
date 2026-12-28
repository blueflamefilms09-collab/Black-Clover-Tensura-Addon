"""Bone Magic figures, blocky: fang spike, long bone, forked bone, rib, vertebra, skull, bone sword, spinning bullet. Own designs.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
import numpy as np
L.K = 1.5
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['bone'] = ramp('34304A 57536E 86818F BEB8AE E4DECB FBF8EA')
R['old'] = ramp('302A38 504650 7A706A A89C86 CEC3A8 EAE2CA')
R['hollow'] = ramp('0E0A18 1C1630 2E2648 463A66')
R['gleam'] = ramp('6E58B8 9A86E0 C4B4F4 E8DEFF FFFFFF')
plain = L.paint
def paint(f, light):
    """bone: pale with long grain, a few pores and cracks, darker where one piece meets the next"""
    if f['mat'] not in ('bone', 'old'): return plain(f, light)
    h, w = light.shape; g = seed(f['id'], 'b'); y, x = np.mgrid[0:h, 0:w]; up = h - 1 - y
    v = .62 + (grain(g, h, w, 9, 2.2) - .5) * .30 + (noise(g, h, w, 4) - .5) * .22
    v -= .34 * ((g.random((h, w)) < .045) & (w > 3)) + .20 * (up < 1) + .10 * (x == w - 1) - .16 * (y < 1) - .08 * (x == 0)
    if min(w, h) > 6: v -= .30 * (np.abs(noise(g, h, w, 7) - .5) < .022)
    ramp_ = R[f['mat']]; k = np.clip(v + (light - .55) * 1.1, 0, .999) * len(ramp_)
    return ramp_[k.astype(int)].copy()
L.paint = paint

def seg(b, p, ang, l, w, d=None, mat='bone'):
    """a piece from p, `ang` degrees from upright toward +z; gives its end"""
    d = d or w; box(b, p[0], p[1] - .3, p[2], w, l + .6, d, mat, rot=(ang, 0, 0), at=tuple(p))
    a = math.radians(ang); return (p[0], p[1] + l * math.cos(a), p[2] + l * math.sin(a))
def knob(b, p, w, h=None, mat='bone'): h = h or w * .6; box(b, p[0], p[1] - h / 2, p[2], w, h, w, mat)

# ---------------------------------------------------------------- the fang: jointed, a little hooked, sharp (34 tall, foot 0)
model('bone_spike')
b = bone('body', -1, 0, 0, 0)
box(b, 0, 0, 0, 8.6, 4, 7.4, 'bone'); box(b, 3.4, .6, 1.2, 4, 4.6, 4.6, 'bone'); box(b, -3.4, .2, -1, 4, 4.2, 4.6, 'bone')
p = seg(b, (0, 3.4, 0), -6, 9, 5.6); knob(b, p, 8, 3.6)
p = seg(b, p, 4, 8.6, 4.6); knob(b, p, 6, 2.6)
p = seg(b, p, 12, 5.4, 3.4); p = seg(b, p, 18, 4, 2.2); p = seg(b, p, 24, 3, 1.1)

# ---------------------------------------------------------------- a long bone with a knobbed end at both ends (32 tall, foot 0)
model('bone_long')
b = bone('body', -1, 0, 0, 0)
box(b, 0, 3, 0, 5, 26, 4.6, 'bone'); box(b, 0, 6, 0, 6, 3, 5.6, 'bone'); box(b, 0, 23, 0, 6, 3, 5.6, 'bone')
for y, s in ((0, 1), (27, -1)):
    box(b, 2.8, y, 0, 5.4, 5.4, 6, 'bone'); box(b, -2.8, y + .7 * s, .3, 5, 5, 5.6, 'bone'); box(b, 0, y + 1.4, 0, 7, 3.6, 4.4, 'bone')

# ---------------------------------------------------------------- the branching bone: one trunk, three points (34 tall)
model('bone_fork')
b = bone('body', -1, 0, 0, 0)
box(b, 0, 0, 0, 9, 3.6, 8, 'bone')
p = seg(b, (0, 3, 0), 3, 10, 6); knob(b, p, 8.2, 4)
for side, l in ((34, 8.5), (-30, 7.2)):
    q = seg(b, p, side, l, 4.2); knob(b, q, 5.2, 2.4); q = seg(b, q, side * .45, 6.4, 3); q = seg(b, q, side * .2, 4, 1.8); seg(b, q, 0, 2.6, .9)
    q2 = (p[0], p[1] + l * .8 * math.cos(math.radians(side)), p[2] + l * .8 * math.sin(math.radians(side)))
    box(b, q2[0], q2[1], q2[2], 1.8, 6.5, 1.8, 'bone', rot=(0, 0, 55 if side > 0 else -55), at=q2)
q = seg(b, p, 2, 9, 3.8); knob(b, q, 4.6, 2.2); q = seg(b, q, -6, 6, 2.6); q = seg(b, q, -10, 4, 1.5); seg(b, q, -14, 2.4, .8)

# ---------------------------------------------------------------- a rib: up from the spine, out, and curling in toward +z (about 30 tall, 24 deep)
model('bone_rib')
b = bone('body', -1, 0, 0, 0)
knob(b, (0, 1, 0), 7, 4)
p = (0, 1, 0)
for i, (a, w) in enumerate(((-34, 3.8), (-18, 3.5), (0, 3.3), (20, 3.1), (42, 2.9), (64, 2.6), (86, 2.2), (106, 1.7), (122, 1.0))):
    p = seg(b, p, a, 6.4 if i < 7 else 4.6, w, w * .72)

# ---------------------------------------------------------------- a vertebra (origin in its middle): the back nub toward -z, wings to the sides
model('bone_vert')
b = bone('body', -1, 0, 0, 0)
box(b, 0, -3, 1, 8, 6, 7, 'bone'); box(b, 0, -3.8, 1, 9, 1.4, 8, 'bone'); box(b, 0, 2.4, 1, 9, 1.4, 8, 'bone')
box(b, 0, -1.6, -4, 2.8, 3.6, 5, 'bone'); box(b, 0, -.6, -7.4, 1.8, 2.4, 3, 'bone', rot=(-18, 0, 0))
for s in (1, -1):
    box(b, s * 6, -1.2, -1, 5.4, 2.6, 3, 'bone', rot=(0, 0, 12 * s)); box(b, s * 8.8, -.4, -1.2, 2.6, 2, 2.2, 'bone', rot=(0, 0, 24 * s))
box(b, 0, -1.4, 4.4, 3, 2.8, .6, 'hollow')

# ---------------------------------------------------------------- a skull (origin in its middle, looks +z), long teeth, the jaw on its own joint
model('bone_skull')
k = bone('head', -1, 0, 0, 0)
box(k, 0, -2, -1.5, 16, 12, 13, 'bone'); box(k, 0, 10, -2, 13, 2, 11, 'bone'); box(k, 0, -1, -8.6, 12, 9, 2, 'old')
box(k, 0, 4.6, 5.4, 16.6, 3, 1.8, 'bone')
for s in (1, -1):
    box(k, s * 4.2, 0, 5.2, 5.6, 4.6, .8, 'hollow'); box(k, s * 4, 1.4, 5.7, 1.7, 1.7, .4, 'gleam')
    box(k, s * 7.6, -3.6, 3, 2.4, 3.4, 5, 'old'); box(k, s * 8.4, 5, -2, 1.2, 4, 7, 'old')
box(k, 0, -2.4, 5.4, 2.2, 3, .6, 'hollow')
box(k, 0, -5, 3.2, 10.4, 3.2, 5.6, 'bone')
for i, x in enumerate((-4.2, -2.5, -.85, .85, 2.5, 4.2)): box(k, x, -7.4 - (1.2 if i in (0, 5) else 0), 5.4, 1.2, 2.6 + (1.2 if i in (0, 5) else 0), 1.1, 'bone')
box(k, -3.4, 8, 4.6, 1, 3.4, .5, 'hollow', rot=(0, 0, 24))
j = bone('jaw', k, 0, -4, -4)
box(j, 0, -11.4, 1.6, 11.4, 2.6, 8.6, 'old')
for s in (1, -1): box(j, s * 5.6, -10, -2.6, 1.8, 6.4, 2.8, 'old')
for x in (-3.4, -1.2, 1.2, 3.4): box(j, x, -9, 5.2, 1.1, 2.2, 1, 'bone')

# ---------------------------------------------------------------- a sword grown out of bone: knuckled grip, two horns for a guard, a notched blade (62 tall, grip at 0)
model('bone_sword')
s_ = bone('body', -1, 0, 0, 0)
knob(s_, (0, -8, 0), 6, 4)
box(s_, 0, -6, 0, 3, 14, 3, 'old')
for y in (-4, -.5, 3): box(s_, 0, y, 0, 4.2, 1.8, 4.2, 'bone')
box(s_, 0, 7, 0, 11, 5, 5, 'bone')
for s in (1, -1):
    box(s_, s * 7.6, 8, 0, 6, 3.4, 3.6, 'bone', rot=(0, 0, 24 * s), at=(s * 5, 9, 0)); box(s_, s * 11, 11, 0, 2.6, 5, 2.4, 'bone', rot=(0, 0, -14 * s), at=(s * 11, 11, 0))
box(s_, 0, 12, 0, 9, 20, 2.6, 'bone'); box(s_, 0, 32, 0, 7.8, 14, 2.4, 'bone'); box(s_, .6, 46, 0, 6, 6, 2.2, 'bone'); box(s_, 1.4, 52, 0, 4, 4, 1.8, 'bone'); box(s_, 2, 56, 0, 2, 3, 1.4, 'bone')
box(s_, .2, 12, 0, 1.8, 36, 3.4, 'old')
for i in range(5):
    y = 15 + i * 7.4; box(s_, -5.4 + i * .12, y, 0, 3.4, 3.6, 2, 'bone', rot=(0, 0, 34), at=(-4.2, y, 0))

# ---------------------------------------------------------------- the bone bullet: a sharp spinning fragment with three twisted fins (points +y, origin in its middle)
model('bone_drill')
d = bone('body', -1, 0, 0, 0)
box(d, 0, -6, 0, 6, 9, 6, 'bone'); box(d, 0, -8, 0, 7.6, 2.4, 7.6, 'bone'); box(d, 0, 3, 0, 4.4, 5, 4.4, 'bone'); box(d, 0, 8, 0, 2.6, 4, 2.6, 'bone'); box(d, 0, 12, 0, 1.2, 3, 1.2, 'bone')
box(d, 0, -10, 0, 3.6, 2.4, 3.6, 'old')
for i in range(3):
    a = i * 120; c, s = math.cos(math.radians(a)), math.sin(math.radians(a))
    box(d, c * 4.6, -9, s * 4.6, 5.4, 8, 1.4, 'bone', rot=(18, -a, 0), at=(c * 4.6, -5, s * 4.6))
    box(d, c * 6.6, -11.6, s * 6.6, 2.2, 5, 1.2, 'old', rot=(30, -a, 0), at=(c * 6.6, -9, s * 6.6))

# ---------------------------------------------------------------- one length of a long jointed bone (32 tall, foot 0): knuckle at its foot, a thin shaft
model('bone_seg')
b = bone('body', -1, 0, 0, 0)
box(b, 0, -1.8, 0, 6.6, 4.4, 6, 'bone'); box(b, .3, 2, 0, 4.6, 3, 4.6, 'bone'); box(b, 0, 2, 0, 3.6, 30.5, 3.4, 'bone')

# ---------------------------------------------------------------- a short sharp point (22 tall, foot 0)
model('bone_point')
b = bone('body', -1, 0, 0, 0)
box(b, 0, -1.2, 0, 6, 3.4, 5.6, 'bone'); box(b, 0, 1.6, 0, 4, 8, 3.8, 'bone'); box(b, .2, 9.2, 0, 2.8, 7, 2.6, 'bone'); box(b, .5, 15.8, 0, 1.6, 4.4, 1.6, 'bone'); box(b, .8, 19.8, 0, .8, 2.6, .8, 'bone')

finish(sys.argv[1], 'magic_kit_draft', 256)
