"""Blocky house pieces for Recombination Magic (planks, doors, windows, roofs, chimneys, a room, a brick fist, a small house-bull ...), built, lit and baked in Blender through spell_lib.
16 units = one block, one texture pixel a unit, so the pictures have the grain of the game's blocks. Run: python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
import numpy as np, spell_lib
from spell_lib import *
spell_lib.K = 1
for k in ('oak', 'spruce', 'stone', 'cobble', 'brick', 'tile', 'slate', 'plaster', 'bark', 'door', 'glow', 'iron', 'hide', 'horn', 'eye', 'bamboo', 'red', 'nose'):
    R[k] = R['rock']                                             # the colours are painted below, not taken from a ramp
def rgb(h): return np.array([(h >> 16) & 255, (h >> 8) & 255, h & 255], float)
def pick(cols, g, h, w): a = np.array([rgb(c) for c in cols]); return a[g.integers(0, len(cols), (h, w))]
_paint = spell_lib.paint
def blocks(f, light):
    m = f['mat']; h, w = light.shape; g = seed(f['id']); y, x = np.mgrid[0:h, 0:w]; side = f['side']; up = h - 1 - y
    if m in ('oak', 'spruce', 'bamboo'):
        cols = {'oak': (0xB8945F, 0xAF8C57, 0xC29D62, 0xA98650), 'spruce': (0x735531, 0x6B4E2C, 0x7E5E37, 0x664A29), 'bamboo': (0xC8A84E, 0xBC9C44, 0xD6B85A, 0xB09040)}[m]
        out = pick(cols, g, h, w); flat = (w >= h); u, v = (x, y) if flat else (y, x); row = v // 4
        out[v % 4 == 3] *= .66; out[(u + row * 7) % 13 == 0] *= .72; out[(v % 4 == 0)] *= 1.08
    elif m == 'stone':
        out = pick((0x848484, 0x7C7C7C, 0x8E8E8E, 0x767676), g, h, w); row = up // 8; u = x + row % 2 * 8
        out[up % 8 == 0] = rgb(0x55555A); out[u % 16 == 0] = rgb(0x55555A); out[up % 8 == 7] *= 1.18; out[u % 16 == 1] *= 1.12
    elif m == 'cobble':
        gx, gy = w // 4 + 2, h // 4 + 2; px = np.arange(gx) * 4 - 2 + g.random((gy, gx)) * 3; py = (np.arange(gy) * 4 - 2)[:, None] + g.random((gy, gx)) * 3
        d = np.hypot(x[..., None, None] - px, y[..., None, None] - py).reshape(h, w, -1); o = np.argsort(d, axis=2); near = np.take_along_axis(d, o[..., :2], 2)
        tone = g.integers(0, 4, gx * gy); out = np.array([rgb(c) for c in (0x8A8A8A, 0x76767A, 0x9C9C9C, 0x6A6A6E)])[tone[o[..., 0]]]; out[near[..., 1] - near[..., 0] < .9] = rgb(0x4A4A4E)
    elif m == 'brick':
        out = pick((0x9C4C3A, 0x8E4234, 0xAA5A45, 0x97503E), g, h, w); row = up // 4; u = x + row % 2 * 4
        out[up % 4 == 0] = rgb(0xC2B6A8); out[u % 8 == 0] = rgb(0xC2B6A8); out[up % 4 == 3] *= 1.14
    elif m in ('tile', 'slate'):
        out = pick((0xA8382C, 0x9C3228, 0xB54236, 0x8C2C24) if m == 'tile' else (0x46566E, 0x3E4E64, 0x52627A, 0x394860), g, h, w); row = y // 4; u = x + row % 2 * 3
        out[y % 4 == 3] *= .55; out[y % 4 == 0] *= 1.2; out[u % 6 == 0] *= .72
    elif m == 'plaster':
        out = pick((0xE6DAB8, 0xDED0AC, 0xECE2C4, 0xD6C8A4), g, h, w); out[up < 1] *= .88
    elif m == 'bark':
        out = pick((0x5C4426, 0x513A20, 0x684E2C, 0x46321C), g, h, w)
        if (side in ('left', 'right') and w == h) or (side in ('front', 'back') and w == h and w <= 6):
            r = np.maximum(np.abs(x - (w - 1) / 2), np.abs(y - (h - 1) / 2)).astype(int); out = pick((0xB8945F, 0xAF8C57), g, h, w); out[r % 2 == 1] *= .76; out[r >= min(w, h) // 2 - 1] = rgb(0x513A20)
        else:
            u = x if h >= w else y; out[u % 3 == 0] *= .78
    elif m == 'door':
        out = pick((0x9E7A46, 0x94713F, 0xA8834E), g, h, w); out[x % 4 == 0] *= .72
        if side in ('front', 'back'):
            top = (y >= 3) & (y < int(h * .38)) & (x >= 2) & (x < w - 2); out[top] = rgb(0xFFCB6A) + (g.random((h, w))[top] * 30)[:, None] - 15
            out[top & ((x == w // 2) | (x == w // 2 - 1) | (y == int(h * .2)))] = rgb(0x6A4A24)
            for yy in (int(h * .46), int(h * .72)): out[yy:yy + int(h * .2), 3:w - 3] *= .82; out[yy, 3:w - 3] *= .7
            out[0:2] *= .7; out[:, 0:1] *= .6; out[:, -1:] *= .6; a = int(h * .55); out[a:a + 3, w - 4:w - 2] = rgb(0x3A3A40); out[a, w - 4] = rgb(0xB0B4BC)
    elif m == 'glow':
        out = pick((0xFFC95A, 0xFFBE48, 0xFFD772), g, h, w); out[((x + y) % 9 < 2)] = rgb(0xFFF0B4)
        if min(w, h) >= 6:
            e = (x < 1) | (x >= w - 1) | (y < 1) | (y >= h - 1) | (np.abs(x - (w - 1) / 2) < .8) | (np.abs(y - (h - 1) / 2) < .8); out[e] = rgb(0x5A3C1E)
        light = light * 0 + .72
    elif m == 'iron':
        out = pick((0x7E848E, 0x757B85, 0x8A909A), g, h, w); out[up < 1] *= .6; out[y < 1] *= 1.3
        for a in range(1, w - 1, 6): out[min(h - 1, h // 2), a] = rgb(0xD8DCE4)
    elif m == 'hide':
        n = noise(g, h, w, 4); out = pick((0x2A2429, 0x231E23, 0x312A30), g, h, w); out[n > .66] *= 1.22; out[n < .3] *= .8; out[y < 1] *= 1.35
    elif m == 'horn':
        out = pick((0xEADFC0, 0xDFD2B0, 0xF2EAD0), g, h, w); out[y % 3 == 2] *= .84; out[:, -1:] *= .8
    elif m == 'eye':
        out = pick((0xE8FF5A, 0xF4FF8C), g, h, w); out[y < 1] = rgb(0xFFFFD8); light = light * 0 + .8
    elif m == 'red':
        out = pick((0xE8303C, 0xD82632, 0xF23C48), g, h, w); out[(x < w // 3 + 1) & (y < h // 3 + 1)] = rgb(0xFF9AA0); light = light * .4 + .55
    elif m == 'nose':
        out = pick((0x6E5A58, 0x625050, 0x7A6462), g, h, w)
        if side == 'front': out[h // 2 - 1:h // 2 + 1, 1:3] = rgb(0x1A1012); out[h // 2 - 1:h // 2 + 1, w - 3:w - 1] = rgb(0x1A1012)
    else: return _paint(f, light)
    return np.clip(out * (.60 + .58 * light)[..., None], 0, 255)
spell_lib.paint = blocks

def one(name): model(name); return bone('root', -1, 0, 0, 0)
def cube(b, x, y, z, w, h, d, m, **k): box(b, x, y, z, w, h, d, m, **k)      # x, z the middle, y the foot

# ---- loose blocks (their middle at 0)
for n, m, w, h, d in (('planks', 'oak', 8, 8, 8), ('cobble', 'cobble', 8, 8, 8), ('brickblock', 'brick', 8, 8, 8), ('shingle', 'tile', 11, 3, 9), ('log', 'bark', 4, 4, 18)):
    r = one('recombination_' + n); cube(r, 0, -h / 2, 0, w, h, d, m)
r = one('recombination_pane'); cube(r, 0, -5, 0, 10, 10, 2, 'glow')
for s in (1, -1): cube(r, s * 5.5, -6, 0, 2, 12, 3, 'spruce'); cube(r, 0, -6 if s < 0 else 5, 0, 10, 1, 3, 'spruce')
# ---- a long board with two nails, along x
r = one('recombination_board'); cube(r, 0, -1.5, 0, 30, 3, 7, 'oak')
for s in (1, -1): cube(r, s * 11, 1.5, 0, 2, 1, 2, 'iron')
# ---- a door: hinge at x 0, foot at y 0
r = one('recombination_door'); cube(r, 8, 0, 0, 16, 32, 3, 'door')
for y in (4, 25): cube(r, 3, y, 0, 6, 2, 4, 'iron')
r = one('recombination_frame')
for x in (-2.5, 18.5): cube(r, x, 0, 0, 5, 33, 6, 'bark')
cube(r, 8, 33, 0, 30, 5, 7, 'bark'); cube(r, 8, -2, 0, 28, 2, 8, 'stone')
for x in (-4, 2, 8, 14, 20): cube(r, x, 38, 0, 5, 3, 5, 'brick')
# ---- a gable roof with its ridge along z
r = one('recombination_roof')
for i in range(6):
    w = 50 - 8.4 * i
    cube(r, 0, 4 * i, 0, w, 4, 38, 'tile')
    for z in (-19.5, 19.5): cube(r, 0, 4 * i, z, max(2, w - 7), 4, 1.5, 'plaster')
for s in (1, -1):
    for i in range(6): cube(r, s * (23 - 4.2 * i), 4 * i, 19.5, 4.5, 4, 3, 'bark'); cube(r, s * (23 - 4.2 * i), 4 * i, -19.5, 4.5, 4, 3, 'bark')
for z in (-20.7, 20.7): cube(r, 0, 5, z, 9, 9, 1, 'glow')
cube(r, 0, 24, 0, 5, 3, 42, 'bark'); cube(r, -13, 8, -8, 7, 20, 7, 'brick'); cube(r, -13, 28, -8, 9, 3, 9, 'stone')
# ---- a room of the house
r = one('recombination_house')
cube(r, 0, 0, 0, 34, 6, 26, 'stone'); cube(r, 0, 6, 0, 30, 17, 22, 'plaster')
for x in (-15, 15):
    for z in (-11, 11): cube(r, x, 6, z, 3, 17, 3, 'bark')
cube(r, 0, 22, 0, 33, 2, 25, 'bark'); cube(r, 0, 6, 11.2, 30, 2, 1, 'bark')
cube(r, -7, 6, 11.4, 8, 13, 1, 'door'); cube(r, 7, 11, 11.4, 8, 8, 1, 'glow')
for s in (1, -1): cube(r, s * 15.4, 11, 0, 1, 8, 9, 'glow')
cube(r, 0, 11, -11.4, 9, 8, 1, 'glow')
for i, d in enumerate((28, 22, 16, 10, 4)): cube(r, 0, 24 + 3 * i, 0, 37 - i, 3, d, 'tile')
cube(r, 9, 25, -5, 5, 15, 5, 'brick'); cube(r, 9, 40, -5, 7, 2, 7, 'stone')
# ---- a chimney
r = one('recombination_chimney')
cube(r, 0, 0, 0, 11, 28, 11, 'brick'); cube(r, 0, 0, 0, 14, 4, 14, 'stone')
for y in (10, 20): cube(r, 0, y, 0, 12.4, 2, 12.4, 'iron')
cube(r, 0, 28, 0, 15, 3, 15, 'stone')
for s in (1, -1): cube(r, s * 4.5, 31, 0, 3, 5, 11, 'brick'); cube(r, 0, 31, s * 4.5, 6, 5, 3, 'brick')
# ---- a wall of the house: stone foot, timbered plaster, a window, a crenel
r = one('recombination_wall')
cube(r, 0, 0, 0, 30, 9, 7, 'stone'); cube(r, 0, 9, 0, 30, 17, 4, 'plaster')
for x in (-14, -5.5, 5.5, 14): cube(r, x, 9, 0, 2.5, 17, 5.5, 'bark')
for s in (1, -1): cube(r, s * 10, 16.5, 0, 2, 11, 5, 'bark', rot=(0, 0, s * 33), at=(s * 10, 17.5, 0))
cube(r, 0, 13, 0, 8.5, 9, 5, 'glow'); cube(r, 0, 26, 0, 32, 3, 8, 'spruce')
for x in (-12, 0, 12): cube(r, x, 29, 0, 7, 5, 7, 'cobble')
# ---- a fist of brick on a timbered wrist; it strikes toward +z, its middle at 0
r = one('recombination_fist')
cube(r, 0, -12, 2, 29, 24, 12, 'brick')
for k, x in enumerate((-11.1, -3.7, 3.7, 11.1)):
    cube(r, x, 2, 12, 6.2, 11, 9, 'brick'); cube(r, x, -12, 10, 6.2, 12, 6, 'brick'); cube(r, x, 9, 16, 6.2, 7, 8, 'stone')   # finger, curled end, a stone knuckle standing proud on top
cube(r, 0, 0, 10.5, 29.6, 2, 9, 'hide')                                                                                          # the crease the fingers fold at
for x in (-7.4, 0, 7.4): cube(r, x, -12, 9.5, 1.6, 25, 4, 'hide')
cube(r, -4, -8, 17.5, 21, 7.5, 6, 'spruce'); cube(r, 8.5, -7, 20.8, 4, 5.5, 1, 'stone')                                          # the thumb across the front, in timber so it reads
cube(r, -16.5, -8, 9, 6, 7.5, 17, 'spruce'); cube(r, -16.5, -0.5, 9, 5, 1.6, 15, 'hide')
cube(r, 0, -10, -5, 19, 20, 3, 'iron')
cube(r, 0, -7, -12, 13, 14, 12, 'plaster')
for x in (-6.5, 6.5):
    for y in (-7.5, 4.5): cube(r, x, y, -12, 3, 3, 13, 'bark')
for s in (1, -1): cube(r, s * 6.8, -3, -12, 1, 6, 6, 'glow')
cube(r, 0, -9, -19, 17, 18, 3, 'cobble')
# ---- the small bull cut from the house (front +z)
model('recombination_bull')
r = bone('root', -1, 0, 0, 0)
cube(r, 0, 12, -2, 20, 14, 24, 'plaster')
for x in (-10, 10):
    for z in (-13, -2, 9): cube(r, x, 12, z, 2.5, 14, 2.5, 'bark')
    for z in (-7.5, 3.5): cube(r, x * 1.03, 16, z, 1, 7, 7, 'glow')
    cube(r, x * 1.02, 12, -2, 1.5, 2.5, 25, 'bark')
cube(r, 0, 10, -2, 18, 3, 22, 'stone')
for i, w in enumerate((24, 18, 12, 6)): cube(r, 0, 26 + 3 * i, -4, w, 3, 20, 'tile')
cube(r, -5, 28, -11, 5, 14, 5, 'brick'); cube(r, -5, 42, -11, 7, 2, 7, 'stone')
cube(r, 0, 13, 11, 18, 17, 5, 'hide'); cube(r, 0, 13, -14.5, 17, 16, 1.5, 'hide')
h = bone('head', r, 0, 24, 13)
cube(h, 0, 15, 19, 16, 15, 12, 'hide'); cube(h, 0, 12, 26, 11, 9, 5, 'nose'); cube(h, 0, 29, 19, 12, 3, 10, 'hide')
for s in (1, -1):
    cube(h, s * 4.6, 24, 25.2, 4, 2.5, 1, 'eye'); cube(h, s * 4.6, 26.5, 25.4, 5.5, 2, 1.5, 'hide', rot=(0, 0, s * 20), at=(s * 4.6, 27, 25.4))
    cube(h, s * 13, 26, 19, 12, 6, 6, 'horn'); cube(h, s * 21.5, 27, 20, 6.5, 12, 5.5, 'horn'); cube(h, s * 22.3, 39, 21.5, 4.5, 8, 4.5, 'horn'); cube(h, s * 22.3, 47, 23, 2.5, 5, 2.5, 'horn')
    cube(h, s * 9.5, 22, 17, 4, 3, 5, 'hide')
cube(h, 0, 9, 29, 7, 1.6, 1.6, 'iron'); cube(h, -3.5, 9, 28, 1.6, 4, 1.6, 'iron'); cube(h, 3.5, 9, 28, 1.6, 4, 1.6, 'iron')
for name, x, z in (('legFL', 7, 7), ('legFR', -7, 7), ('legBL', 7, -10), ('legBR', -7, -10)):
    b = bone(name, r, x, 13, z); cube(b, x, 3, z, 6.5, 10, 6.5, 'brick'); cube(b, x, 0, z, 8, 3.5, 8, 'stone')
t = bone('tail', r, 0, 22, -14); cube(t, 0, 14, -17, 3, 10, 3, 'bark', rot=(24, 0, 0), at=(0, 24, -15)); cube(t, 0, 10, -21.5, 5, 6, 5, 'cobble')
# ---- a block of scaffolding, its foot at 0
r = one('recombination_scaffold')
for x in (-7, 7):
    for z in (-7, 7): cube(r, x, 0, z, 2.4, 16, 2.4, 'bamboo')
for y in (14, 0):
    for s in (1, -1): cube(r, 0, y, s * 7, 12, 2, 2, 'bamboo'); cube(r, s * 7, y, 0, 2, 2, 12, 'bamboo')
for x in (-3.5, 0, 3.5): cube(r, x, 14.6, 0, 2, 1.2, 12, 'oak')
for s in (1, -1): cube(r, 0, 1, s * 7, 1.4, 17, 1.4, 'bamboo', rot=(0, 0, s * 42), at=(0, 8, s * 7))
# ---- one step of a stair (the high half toward +z)
r = one('recombination_stair')
cube(r, 0, 0, 0, 18, 7, 16, 'oak'); cube(r, 0, 7, 4, 18, 7, 8, 'oak')
for s in (1, -1): cube(r, s * 9.5, 0, 0, 2, 8, 16.5, 'spruce')
# ---- one leaf of a trapdoor: hinge at x 0, it reaches to +x, lying flat
r = one('recombination_leaf')
cube(r, 16, -3, 0, 32, 3, 62, 'spruce')
for z in (-22, 0, 22): cube(r, 15, 0, z, 29, 1.4, 4.5, 'iron')
for z in (-28, 28): cube(r, 16, 0, z, 31, 2, 5, 'oak')
cube(r, 1.5, 0, 0, 3, 3, 62, 'iron'); cube(r, 27, 1.4, 0, 3, 2, 10, 'iron')
# ---- a thin timbered partition of the maze
r = one('recombination_panel')
cube(r, 0, 0, 0, 32, 34, 3, 'plaster')
for x in (-15, 15): cube(r, x, 0, 0, 3, 36, 5, 'bark')
cube(r, 0, 33, 0, 34, 4, 6, 'spruce'); cube(r, 0, 0, 0, 30, 5, 4.4, 'stone'); cube(r, 0, 5, 0, 12, 22, 4, 'door')
# ---- a horn of the Black Bull: a tower of dark timber and bone that bends inward (toward -x)
r = one('recombination_horn')
cube(r, 0, 0, 0, 16, 9, 16, 'cobble'); cube(r, 0, 9, 0, 13, 12, 13, 'hide'); cube(r, 0, 21, 0, 15, 3, 15, 'iron')
p = np.array((0.0, 24.0)); 
for k, (w, l, a) in enumerate(((12, 13, 4), (10, 12, 14), (8, 11, 27), (6, 10, 40), (4, 9, 54), (2, 7, 66))):
    box(r, p[0], p[1] - 1, 0, w, l + 1, w, 'horn', rot=(0, 0, a), at=(p[0], p[1], 0)); p = p + np.array((-math.sin(math.radians(a)), math.cos(math.radians(a)))) * l
# ---- a pixel heart
r = one('recombination_heart')
for j, row in enumerate(('.##.##.', '#######', '#######', '.#####.', '..###..', '...#...')):
    i = 0
    while i < 7:
        if row[i] == '#':
            k = i
            while k < 7 and row[k] == '#': k += 1
            cube(r, (i + k - 1) / 2 * 2 - 6, 4 - 2 * j, 0, 2 * (k - i), 2, 3, 'red'); i = k
        else: i += 1
finish(sys.argv[1], 'magic_kit_draft', 512)
