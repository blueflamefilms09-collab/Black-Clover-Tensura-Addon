# Magma Magic props, blocky: magma, obsidian, lava, slag. Modelled and light-baked in Blender through spell_lib; the pixels are painted here.
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
import math, numpy as np
import spell_lib as S
from spell_lib import model, bone, box, finish, seed

def ramp(c): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in c.split()], float)
CRUST = ramp('1A0C0A 2E1410 47201A 5E2C20 74392A')
CRACK = ramp('A52A06 E0520A FF8412 FFB526 FFE066')
OBS = ramp('07040C 100A1A 1D1230 31204C 5A3E86')
LAVA = ramp('B93205 E65A07 FF8A10 FFB622 FFDF55 FFF6B8')
BASALT = ramp('141112 231E1E 342C2B 463B38 5C4E49')
SLAG = ramp('1E1B1C 33302F 4A4644 635C58 80766F')
HOT = ramp('FF7A08 FFA614 FFD02E FFEB78 FFFAD0')
MINE = ('magma', 'obsidian', 'lava', 'basalt', 'slag', 'hot')

def cells(g, h, w, q):
    """distance to the nearest cell middle and to the one after it, and which cell: the plates of a crust"""
    y, x = np.mgrid[0:h, 0:w].astype(float); near = np.full((h, w), 99.); nxt = near.copy(); who = np.zeros((h, w), int)
    for r in range(-1, h // q + 2):
        for c in range(-1, w // q + 2):
            e = np.hypot(x - (c + .5) * q - g.uniform(-.42, .42) * q, y - (r + .5) * q - g.uniform(-.42, .42) * q); new = e < near
            nxt = np.where(new, near, np.minimum(nxt, e)); who = np.where(new, (r + 3) * 37 + c + 3, who); near = np.minimum(near, e)
    return near, nxt, who

def pick(r, v): return r[(np.clip(v, 0, .999) * len(r)).astype(int)]

old = S.paint
def paint(f, light):
    m = f['mat']
    if m not in MINE: return old(f, light)
    h, w = light.shape; g = seed('mg', f['id']); lit = (light - .5); noise = g.random((h, w)); big = S.noise(g, h, w, 5)
    near, nxt, who = cells(g, h, w, 8 if m == 'magma' else 4 if m == 'slag' else 6); tone = g.random(int(who.max()) + 1)[who]
    if m == 'magma':                                                       # dark plates, glowing seams between them
        out = pick(CRUST, .25 + .45 * tone + (noise - .5) * .25 + lit * .8).copy(); seam = nxt - near < 1.15; soft = (nxt - near < 2.4) & ~seam
        out[seam] = pick(CRACK, .35 + .65 * big + (noise - .5) * .2)[seam]; out[soft] = out[soft] * .45 + CRACK[0] * .55; return out
    if m == 'lava':                                                        # liquid: slow bright blotches, a few dark skins
        v = .30 + .85 * S.noise(g, h, w, 7) - .25 + .35 * big + (noise - .5) * .12; out = pick(LAVA, v).copy(); skin = (tone < .12) & (nxt - near > 2); out[skin] = CRUST[3]; return out
    if m == 'hot':
        v = .25 + .8 * big + (noise - .5) * .18; out = pick(HOT, v).copy(); seam = (nxt - near < .9) & (tone > .7); out[seam] = CRACK[1]; return out
    if m == 'obsidian':
        v = .22 + (big - .5) * .7 + (noise - .5) * .25 + lit * .9 + .25 * ((tone > .72) & (noise > .45)); out = pick(OBS, v).copy()
        y, x = np.mgrid[0:h, 0:w]; glint = ((x + y) % 11 == 3) & (noise > .62) & (big > .45); out[glint] = OBS[4] * 1.45; out[(y == 0) | (x == 0)] = np.minimum(255, out[(y == 0) | (x == 0)] * 1.7 + 8); return np.clip(out, 0, 255)
    if m == 'basalt':
        v = .42 + .25 * tone + (noise - .5) * .25 + lit * .95 - .25 * (nxt - near < 1.1); out = pick(BASALT, v).copy(); ember = (nxt - near < .9) & (big > .66) & (tone > .55); out[ember] = pick(CRACK, big - .2)[ember]; return out
    v = .45 + .3 * tone + (noise - .5) * .5 + lit * .9; out = pick(SLAG, v).copy(); hole = (near < 1.1) & (tone < .35); out[hole] = SLAG[0]; ember = (nxt - near < .8) & (big > .70); out[ember] = pick(CRACK, big - .3)[ember]; return out
S.paint = paint

# ---- chunks: each on its own joint, centred, 8 units = one block
model('magma_rubble')
for n, mat in (('block', 'magma'), ('obs', 'obsidian'), ('rock', 'basalt'), ('lava', 'lava'), ('slag', 'slag')):
    b = bone(n, -1, 0, 0, 0)
    if n in ('block', 'obs', 'lava'): box(b, 0, -4, 0, 8, 8, 8, mat)
    elif n == 'rock':
        box(b, -.6, -3.4, 0, 6.4, 6, 6.6, mat, rot=(8, 14, -6)); box(b, 1.8, -1.6, .9, 4.6, 5, 4.4, mat, rot=(-14, -20, 12)); box(b, -.4, -.4, -2.2, 4, 4.2, 3.6, 'magma', rot=(20, 8, 16))
    else:
        box(b, 0, -2.8, 0, 6, 5.2, 6.4, mat, rot=(0, 20, 10)); box(b, 2.4, -1, 1.4, 3.6, 4.2, 3.4, mat, rot=(25, 0, -18)); box(b, -2.4, -2, -1.4, 3.4, 3.2, 3.6, mat, rot=(-10, 30, 25)); box(b, -.4, 1.2, -.6, 3.4, 2.8, 3, 'magma', rot=(12, -25, 8))

b = bone('slab', -1, 0, 0, 0)                                                             # a splat gone to crust: thin, broken, flat
box(b, 0, -.6, 0, 6.6, 1.2, 6, 'basalt', rot=(0, 12, 0)); box(b, 2.6, -.5, 1.8, 3.6, 1.1, 3.8, 'magma', rot=(0, -24, 0)); box(b, -2.8, -.7, -2, 3.8, 1.2, 3.2, 'magma', rot=(0, 38, 0)); box(b, -1.4, -.4, 3, 3, 1, 2.6, 'basalt', rot=(0, -10, 0))

# ---- the volcanic bomb: a lumpy ball of blocks, about 16 units
model('magma_bomb'); b = bone('bomb', -1, 0, 0, 0)
box(b, 0, -6, 0, 12, 12, 12, 'magma')
for dx, dy, dz, sx, sy, sz, mat in ((0, 6, 0, 8, 2.4, 8, 'basalt'), (0, -8.4, 0, 8, 2.4, 8, 'basalt'), (7, -4, 0, 2.4, 8, 8, 'magma'), (-7, -4, 0, 2.4, 8, 8, 'basalt'), (0, -4, 7, 8, 8, 2.4, 'basalt'), (0, -4, -7, 8, 8, 2.4, 'magma')):
    box(b, dx, dy, dz, sx, sy, sz, mat)
for i, (x, y, z, s, mat) in enumerate(((5.6, 3.6, 4.6, 4.6, 'basalt'), (-5.8, 2.6, -4.2, 5, 'obsidian'), (-4.6, -7, 5, 4.2, 'magma'), (5, -6.6, -5.4, 4, 'obsidian'), (-5, 4.6, 4.6, 3.4, 'lava'), (4.8, 4.4, -5, 3.2, 'magma'))):
    box(b, x, y - s / 2, z, s, s, s, mat, rot=(10 * i, 17 * i, 7 * i))

# ---- the lance: a long spike of molten rock, front +z, about 44 units
model('magma_lance'); b = bone('lance', -1, 0, 0, 0)
def seg(z, d, w, mat, roll=45, y=0): box(b, 0, y - w / 2, z, w, w, d, mat, rot=(0, 0, roll))
seg(-17, 6, 2.6, 'obsidian'); seg(-12, 5, 3.6, 'basalt', 0); seg(-6.5, 7, 3.0, 'magma'); seg(0, 7, 3.4, 'magma', 0); seg(6, 6, 4.0, 'magma')
seg(10.5, 3.6, 7.6, 'obsidian'); seg(15, 6, 6.0, 'magma'); seg(20.5, 5.4, 4.2, 'lava'); seg(25, 4.4, 2.6, 'hot'); seg(28.4, 3, 1.3, 'hot')
for s in (-1, 1):
    box(b, s * 4.4, -1.1, 9.5, 2.2, 2.2, 7, 'obsidian', rot=(0, -s * 22, 0)); box(b, 0, s * 4.4 - 1.1, 9.5, 2.2, 2.2, 7, 'obsidian', rot=(s * 22, 0, 0))
    box(b, s * 2.6, -.8, -18.5, 3.4, 1.6, 3.2, 'basalt', rot=(0, s * 30, 0))

# ---- the fist: cooled rock with white-hot seams, front +z, about 18 wide
model('magma_fist'); b = bone('fist', -1, 0, 0, 0)
box(b, 0, -5.5, -2.5, 15.4, 11.5, 5.5, 'magma')                                             # the hand itself
for i, x in enumerate((-5.85, -1.95, 1.95, 5.85)):                                          # four curled fingers with glowing gaps between them
    drop = (i in (0, 3)) * 1.0 + (i == 3) * .6
    box(b, x, 3.6 - drop, 2.0, 3.0, 4.2, 9.0, 'basalt'); box(b, x, -2.8 - drop, 5.2, 3.0, 6.6, 3.8, 'basalt'); box(b, x, -5.8 - drop * .6, 2.4, 3.0, 3.2, 4.4, 'basalt')
    box(b, x, 4.6 - drop, 6.2, 2.4, 3.8, 1.6, 'hot'); box(b, x, 7.4 - drop, 2.2, 2.2, 1.4, 4.4, 'magma')
box(b, -9.0, -7.2, -.5, 4.2, 6.0, 7, 'basalt', rot=(0, 10, 0)); box(b, -5.2, -8.8, 5.4, 9.5, 4.2, 4.2, 'basalt', rot=(0, 4, 8)); box(b, -.2, -8.4, 6.2, 3.0, 3.6, 3.6, 'hot', rot=(0, 4, 8))
box(b, 0, -4.4, -8.4, 10, 9, 6.4, 'obsidian'); box(b, 0, -5.0, -12.8, 11.4, 10.2, 2.8, 'magma'); box(b, 0, -3.8, -17.4, 9, 8, 6.4, 'basalt'); box(b, 0, -2.6, -21.6, 6, 5.6, 2.4, 'obsidian')

# ---- a small volcano: stepped basalt with a lava mouth and runs down its flanks, foot at y 0, about 32 wide
model('magma_cone'); b = bone('cone', -1, 0, 0, 0)
for y, w, h, mat in ((0, 30, 5, 'basalt'), (5, 23, 5, 'basalt'), (10, 17, 5, 'magma'), (15, 12.5, 5, 'basalt')):
    box(b, 0, y, 0, w, h, w, mat)
box(b, 0, 19, 0, 9, 1.6, 9, 'hot')
for s, t in ((1, 0), (-1, 0), (0, 1), (0, -1)):
    box(b, s * 5.4, 19, t * 5.4, 2.6 if s else 9, 3.4, 2.6 if t else 9, 'basalt')
for i, (dx, dz) in enumerate(((1, 0), (0, 1), (-1, 0), (0, -1))):
    o = (i - 1.5) * 2.0
    for k, (r, y, h) in enumerate(((6.4, 15.4, 4.8), (8.7, 10.4, 5.2), (11.7, 5.4, 5.2), (15.2, .4, 5.2))):
        q = o + (k % 2) * 1.6 * (1 if i % 2 else -1)
        box(b, dx * r + (q if dz else 0), y, dz * r + (q if dx else 0), 1.2 if dx else 3.2, h, 1.2 if dz else 3.2, 'lava')
for x, y, z, s, mat in ((13.5, 0, 12.5, 6, 'basalt'), (-14, 0, 10, 5, 'obsidian'), (-11, 0, -13.5, 6.5, 'basalt'), (13, 0, -11, 4.5, 'obsidian'), (8, 8.5, 8, 4, 'obsidian'), (-8.5, 9, -7, 4.4, 'basalt')):
    box(b, x, y, z, s, s, s, mat, rot=(0, x * 3, 0))

# ---- an obsidian shard: foot at y 0, point up, about 22 tall
model('magma_shard'); b = bone('shard', -1, 0, 0, 0)
box(b, 0, 0, 0, 7, 7, 5, 'obsidian', rot=(0, 0, 3)); box(b, .3, 6.4, 0, 5.4, 6.4, 3.8, 'obsidian', rot=(0, 0, -4)); box(b, -.2, 12.2, 0, 3.6, 5.6, 2.8, 'obsidian', rot=(0, 0, 4)); box(b, .1, 17, 0, 1.8, 4.6, 1.8, 'obsidian')
box(b, 3.6, 0, 1, 3.4, 8, 3, 'obsidian', rot=(0, 0, -16)); box(b, -3.5, 0, -.8, 3, 6, 2.8, 'obsidian', rot=(0, 0, 18)); box(b, 0, .2, 2.8, 2.2, 5, .6, 'magma', rot=(0, 0, 10))

finish(sys.argv[1], 'magic_kit_draft', 512)
