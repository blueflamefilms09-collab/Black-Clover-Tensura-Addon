import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
# 'cloud' is painted dark below and lit above by the library: here it is Lotus's heavy grey-violet smoke
R['cloud'] = ramp('0C0A10 141118 1E1B25 29262F 37333F 474253 5C566A 7C7690')
R['ember'] = ramp('C2400C F0640C FF9A2A FFC24A FFE488 FFF6D0')
R['fang'] = ramp('8A8496 B8B2C2 DCD8E4 FFFFFF')
R['moss'] = ramp('1A1E0C 2C3610 46521A 6A7822 94A634 C4D258 E4EC90')     # the sick fumes
R['bile'] = ramp('3A4418 5C6A22 8C983A BCC660 E0E894 F4F8C8')     # the bone of the fume skulls
R['void'] = ramp('050407 0B090E 100E14')
R['iron'] = ramp('0E0C12 1A1820 2A2732 3E3A48 5A5466 807990')
R['tarn'] = ramp('26180A 452C0E 6E4A16 9E7222 CC9E36 EED26A')            # the degenerate king's tarnished crown
R['plum'] = ramp('1C0E26 361A46 552C6C 7C4A9A AE7CC4 D8B0E4')
R['stem'] = ramp('100E16 1E1A28 2E2A38 46404E 625C6C')

# a heap of smoke built from cubes (middle at 0, radius about 8)
model('smoke_puff'); b = bone('body', -1, 0, 0, 0)
box(b, 0, -5, 0, 11, 10, 11, 'cloud')
box(b, 4.6, -3, 2.5, 6.6, 7.4, 7, 'cloud', rot=(0, 20, 8))
box(b, -4.8, -4, -1.5, 6.4, 7, 6.8, 'cloud', rot=(8, -18, 0))
box(b, -1.5, 1.6, 1, 7.4, 6.2, 7.4, 'cloud', rot=(0, 30, -10))
box(b, 1.6, -3.5, -5, 6.8, 6.4, 5.4, 'cloud', rot=(-8, 14, 0))
box(b, -2, -3, 5.4, 6, 6, 4.6, 'cloud', rot=(6, -26, 8))
box(b, 3.4, 3.4, -2.4, 4.4, 4.2, 4.4, 'cloud', rot=(20, 40, 14))
box(b, -5.2, -1.6, 2.6, 1.6, 1.6, 1.6, 'ember', rot=(30, 30, 0)); box(b, 2, -1, 6.2, 1.4, 1.4, 1.4, 'ember', rot=(0, 40, 30))

# the serpent's head: front +z, the neck at 0; a jaw of its own
model('smoke_head'); b = bone('head', -1, 0, 0, 0); j = bone('jaw', b, 0, -.5, -1)
box(b, 0, -1, 0, 10, 8, 8, 'cloud'); box(b, 0, .2, 6, 8.4, 5.6, 6, 'cloud'); box(b, 0, .2, 10.4, 6.4, 4.2, 4, 'cloud')
box(b, 0, 6.2, 2, 6, 2.2, 7, 'cloud')
for s in (-1, 1):
    box(b, s * 4.2, 4.2, 4.2, 2.6, 2.6, 4.4, 'cloud', rot=(8, s * 14, 0))        # heavy brows
    box(b, s * 4.35, 2.2, 5.2, 1.6, 2.2, 2.6, 'ember')                           # eyes
    box(b, s * 4.4, 5.6, -3, 2.4, 2.4, 8, 'iron', rot=(20, s * 16, 0))           # horns swept back
    box(b, s * 5, 8.2, -8.4, 1.6, 1.6, 6, 'iron', rot=(32, s * 22, 0))
    box(b, s * 2.4, -3.4, 10.8, 1.2, 3.8, 1.2, 'fang', rot=(10, 0, s * 4))
    box(b, s * 2.8, -1.8, 7.4, .9, 2, .9, 'fang')
    box(b, s * 1.5, 4, 12.2, 1.2, 1, .6, 'iron')
box(b, 0, 7.6, -1.6, 2, 3.4, 4, 'iron', rot=(-30, 0, 0)); box(b, 0, 6.4, -5.2, 1.8, 3, 3.4, 'iron', rot=(-40, 0, 0))
box(j, 0, -4.4, 3.2, 7.6, 2.8, 9, 'cloud'); box(j, 0, -4.2, 9, 5.4, 2.2, 3.4, 'cloud')
box(j, 0, -2, 4, 5, .8, 8, 'ember')
for s in (-1, 1):
    box(j, s * 2.2, -2, 9.8, 1, 2.6, 1, 'fang'); box(j, s * 3, -1.8, 5.6, .9, 1.8, .9, 'fang')

# one block of the serpent's body (middle at 0, long along z)
model('smoke_seg'); b = bone('body', -1, 0, 0, 0)
box(b, 0, -4, 0, 8.6, 8, 8, 'cloud')
box(b, 0, -4.8, .6, 6, 1.6, 6.4, 'stem')
box(b, 0, 3, -1, 2, 3.6, 4.2, 'iron', rot=(-34, 0, 0))
for s in (-1, 1): box(b, s * 4.2, -2, -.6, 1.8, 3.4, 4.6, 'cloud', rot=(-18, s * 20, 0))

# a man of smoke, the size of a player (feet at 0): the double and the clones
model('smoke_man'); body = bone('body', -1, 0, 12, 0); head = bone('head', body, 0, 24, 0); ar = bone('armR', body, 5.6, 22.5, 0); al = bone('armL', body, -5.6, 22.5, 0); lr = bone('legR', -1, 2.1, 12, 0); ll = bone('legL', -1, -2.1, 12, 0)
box(body, 0, 12, 0, 8, 12, 4.4, 'cloud'); box(body, 0, 19.5, 0, 9.4, 4.4, 5.4, 'cloud'); box(body, 0, 15, 2.3, 1.2, 4.6, .4, 'ember', rot=(0, 0, 14)); box(body, 1.6, 17.6, -2.4, 3, 3, 1.2, 'cloud', rot=(0, 0, 24))
box(head, 0, 24, 0, 8.4, 8.4, 8.4, 'cloud'); box(head, -1.6, 31, -1, 5, 3.4, 5.4, 'cloud', rot=(-8, 22, 10)); box(head, 2.8, 30, -3.4, 3.2, 3.6, 3.2, 'cloud', rot=(-20, -18, -14))
for s in (-1, 1): box(head, s * 2.2, 27.4, 4.2, 2.2, 1.2, .5, 'ember')
for arm, s in ((ar, 1), (al, -1)):
    box(arm, s * 6, 12, 0, 3.8, 12, 4, 'cloud'); box(arm, s * 6.2, 20.6, 0, 5.2, 4.6, 5.2, 'cloud', rot=(0, s * 18, s * 12)); box(arm, s * 6, 10.4, 0, 4.6, 3.6, 4.6, 'cloud', rot=(0, 30, 0))
for leg, s in ((lr, 1), (ll, -1)):
    box(leg, s * 2.1, 3.4, 0, 3.9, 8.8, 4, 'cloud'); box(leg, s * 2.3, 0, -.6, 5, 4.6, 5.6, 'cloud', rot=(0, s * 24, 0))

# the smoke bomb: a black ball with a band, a cap and a burning fuse (middle at 0)
model('smoke_bomb'); b = bone('body', -1, 0, 0, 0)
box(b, 0, -5, 0, 10, 10, 10, 'iron', art='plate'); box(b, 0, -3.4, 0, 12, 6.8, 6.8, 'iron'); box(b, 0, -3.4, 0, 6.8, 6.8, 12, 'iron'); box(b, 0, -6, 0, 6.8, 12, 6.8, 'iron')
box(b, 0, -1.3, 0, 12.6, 2.6, 7.2, 'cloud', art='belt'); box(b, 0, -1.3, 0, 7.2, 2.6, 12.6, 'cloud', art='belt')
box(b, 0, 6, 0, 4.6, 2, 4.6, 'tarn', art='plate'); box(b, 0, 7.8, 0, 1.4, 3, 1.4, 'stem'); box(b, .9, 10, 0, 1.4, 2.6, 1.4, 'stem', rot=(0, 0, -34), at=(0, 10, 0)); box(b, 2.4, 11.4, 0, 2.6, 2.6, 2.6, 'ember', rot=(0, 0, 45))

# a skull that hangs in the acrid fumes (middle at 0, face +z)
model('smoke_skull'); b = bone('body', -1, 0, 0, 0); j = bone('jaw', b, 0, -3, -1)
box(b, 0, -2, -.5, 11, 9, 10, 'bile'); box(b, 0, 7, -1, 9, 2, 8, 'bile'); box(b, 0, -4.4, 1.5, 7, 3, 7, 'bile')
for s in (-1, 1):
    box(b, s * 2.7, -.8, 4.3, 4, 4.4, 1, 'void'); box(b, s * 2.5, .4, 5, 1.6, 1.6, .4, 'ember'); box(b, s * 2.9, 3.6, 4.4, 5, 1.4, 1.4, 'bile', rot=(0, 0, s * 16))
box(b, 0, -3, 4.6, 1.8, 2.2, .8, 'void')
for x in (-2.4, -.8, .8, 2.4): box(b, x, -5.8, 4.8, 1.1, 1.6, .8, 'fang')
box(j, 0, -9.4, 1, 7.4, 2.4, 7.4, 'bile'); box(j, 0, -7, 3.6, 6.4, 1.6, .8, 'void')
for x in (-2.4, -.8, .8, 2.4): box(j, x, -7, 4.4, 1.1, 1.4, .8, 'fang')

# the degenerate king's crown, ragged and tarnished (middle of the ring at 0)
model('smoke_crown'); b = bone('body', -1, 0, 0, 0)
for k in range(8):
    a = k * 45; h = (9, 5, 7, 4, 8, 5, 6.4, 4)[k]
    box(b, 0, 0, 10, 8.6, 4, 2.2, 'tarn', art='plate', rot=(0, a, 0), at=(0, 0, 0))
    box(b, 0, 4, 10, 3.4, h * .6, 1.8, 'tarn', rot=(0, a, 0), at=(0, 0, 0)); box(b, 0, 4 + h * .6, 10, 1.6, h * .5, 1.4, 'tarn', rot=(0, a, 0), at=(0, 0, 0))
    if k % 2 == 0: box(b, 0, .8, 11.3, 2.2, 2.4, .8, 'ember' if k % 4 == 0 else 'plum', rot=(0, a, 0), at=(0, 0, 0))

# a lotus of smoke on a crooked stem (foot at 0): eight petals that open, each on its own joint
model('smoke_lotus'); s0 = bone('stem', -1, 0, 0, 0)
box(s0, 0, 0, 0, 2.4, 9, 2.4, 'stem', rot=(0, 0, 7), at=(0, 0, 0)); box(s0, -1.1, 8.4, 0, 2, 8, 2, 'stem', rot=(0, 0, -9), at=(-1.1, 8.4, 0))
box(s0, -3.6, 5, 0, 5.6, 1, 3.4, 'stem', rot=(0, 0, 24)); box(s0, 2.6, 10, 1, 4.6, 1, 3, 'stem', rot=(0, -20, -28))
box(s0, 0, 15.6, 0, 5, 3, 5, 'plum'); box(s0, 0, 18.2, 0, 3.2, 3, 3.2, 'ember')
for k in range(8):
    a = k * math.pi / 4; c, q = math.sin(a), math.cos(a); p = bone('petal%d' % k, s0, c * 2.4, 16.6, q * 2.4); deg = k * 45
    out = (lambda r, y: (c * r, y, q * r))
    x, y, z = out(5.4, 16.2); box(p, x, y, z, 4.8, 1.4, 6.4, 'plum' if k % 2 == 0 else 'cloud', rot=(0, deg, 0))
    x, y, z = out(9.4, 16.6); box(p, x, y, z, 3.4, 1.2, 3, 'cloud' if k % 2 == 0 else 'plum', rot=(0, deg, 0))
    x, y, z = out(11.6, 17); box(p, x, y, z, 1.6, 1.1, 2, 'fang', rot=(0, deg, 0))

# a plate forged from smoke: a flat slab with a raised rim and an ember seam (middle at 0, face +z)
model('smoke_plate'); b = bone('body', -1, 0, 0, 0)
box(b, 0, -5, 0, 9, 10, 2.4, 'iron', art='plate'); box(b, 0, -6.6, 0, 5.4, 2, 2, 'iron'); box(b, 0, 4.6, 0, 11.4, 2.4, 3.4, 'cloud'); box(b, -.3, -3.6, 1.4, 1, 7.4, .6, 'ember', rot=(0, 0, -16)); box(b, 2, -1, 1.4, .8, 3.6, .6, 'ember', rot=(0, 0, 40))

finish(sys.argv[1], 'magic_kit_draft', 512)

# painted swatches below the figures: four pixel clouds (64x64 at y 384), a wisp band (256), an ember (320), the white spot (448,448)
import numpy as np
from PIL import Image
out = sys.argv[1] + '/magic_kit_draft.png'; im = np.array(Image.open(out).convert('RGBA')); assert not im[384:, :, 3].any()
g = np.random.default_rng(11); pal = ramp('4A4358 5E566E 726A83 888098 A19AAF BCB6C8 D6D2DF')
def cloud(k):
    # one soft body: a few broad lobes merged, lit from above, edges torn into pixels and short tongues
    y, x = np.mgrid[0:32, 0:32] + .5
    def noise(c): return np.kron(g.random((32 // c, 32 // c)), np.ones((c, c)))
    wx = x + (noise(4) - .5) * 5 + np.sin(y * .45 + k) * 1.6; wy = y + (noise(4) - .5) * 4 + np.sin(x * .38 + 2 * k) * 1.4
    f = np.zeros((32, 32))
    for cx, cy, r in [(16, 17, 9.5), (10.5, 19, 6.5), (21.5, 18, 6.8), (13, 11.5, 6), (20, 11, 5.2)]:
        cx += g.uniform(-1.5, 1.5); cy += g.uniform(-1.5, 1.5); f += np.clip(1 - np.hypot(wx - cx, wy - cy) / (r * 1.25), 0, 1) ** 1.5
    above = np.roll(f, 3, 0); v = .50 + (f - above) * .55 - (y - 16) / 55 + (noise(2) - .5) * .22 + (noise(4) - .5) * .18
    c = pal[(np.clip(v, 0, .999) * len(pal)).astype(int)]
    h = np.clip((f - .10) / .45 + (noise(2) - .5) * .7, 0, 1); a = np.where(h > .06, 70 + 185 * h, 0)
    a[[0, -1]] = 0; a[:, [0, -1]] = 0
    up = lambda q: np.kron(q, np.ones((2, 2) + (1,) * (q.ndim - 2)))
    im[384:448, k * 64:k * 64 + 64, :3] = up(c); im[384:448, k * 64:k * 64 + 64, 3] = up(a)
for k in range(4): cloud(k)
y, x = np.mgrid[0:64, 0:64]; n = np.kron(g.random((16, 8)), np.ones((4, 8)))
im[384:448, 256:320, :3] = pal[(np.clip(.62 + (n - .5) * .5 - (y - 32) / 90, 0, .999) * len(pal)).astype(int)]
im[384:448, 256:320, 3] = 130 + 125 * np.clip(1 - np.abs(y - 31.5) / 32 + (n - .5) * .5, 0, 1)
im[384:400, 320:336] = 0; im[386:398, 324:332] = (255, 150, 40, 255); im[390:394, 320:336] = (255, 150, 40, 255); im[389:395, 325:331] = (255, 232, 150, 255)
im[448:464, 448:464] = 255
Image.fromarray(im).save(out, optimize=True)
