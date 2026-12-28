"""Soul Corpse Magic figures: coffin, grave arm, skull, bone, headstone, grave cross, crypt gate, open grimoire, revenant, soul. Blocky, own designs.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.25

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['bone'] = ramp('5E5870 8E8A96 BDB6AC E2DCC8 F6F1E2 FFFCF4')
R['wood'] = ramp('1E1018 331C28 4A3140 6B4656 8E6470 A88088')
R['iron'] = ramp('0C0A12 1A1A28 30324A 4C5070 767CA0')
R['zombie'] = ramp('222C34 3A4A50 586C6E 7E9490 ACC0B4')
R['rag'] = ramp('14101E 241E34 3A3252 544A76 766AA0')
R['stone'] = ramp('22222E 3A3D52 565B74 7A819B A3AAC4')
R['soul'] = ramp('6A52C0 8C74DC A890EC C8B4F8 E8DEFF FFFFFF')
R['wrap'] = ramp('5E5446 8A8070 B8AE9A DAD2BE F2ECDC')

# ---------------------------------------------------------------- the coffin (foot 0, 38 tall, open side +z); the lid hangs on its foot edge
model('soul_corpse_coffin')
b = bone('body', -1, 0, 0, 0)
SEG = ((0, 5, 11), (5, 6, 13), (11, 6, 15), (17, 7, 17), (24, 5, 18), (29, 5, 15), (34, 4, 11))
for y, h, w in SEG:
    box(b, 0, y, -3.6, w, h, 1.6, 'wood', art='plates')
    for s in (1, -1): box(b, s * (w / 2 - .7), y, 0, 1.6, h, 7, 'wood', art='bands')
    box(b, 0, y, -2.6, w - 3, h, .5, 'iron')
box(b, 0, -1, 0, 12, 1.6, 8, 'iron', art='chip'); box(b, 0, 37.6, 0, 12, 1.4, 8, 'iron', art='chip')
box(b, 0, 12, -5.0, 2.4, 20, .8, 'bone'); box(b, 0, 25, -5.1, 9.4, 2.4, .8, 'bone')
for y in (5, 33): box(b, 0, y, -4.8, 10, 1.6, .8, 'iron', art='chip')
lid = bone('lid', b, 0, 0, 3.6)
for y, h, w in SEG:
    box(lid, 0, y, 4.4, w + .6, h, 1.6, 'wood', art='plates')
    for s in (1, -1): box(lid, s * (w / 2), y, 4.6, 1.2, h, 1.8, 'iron')
box(lid, 0, 10, 5.6, 2.4, 22, .8, 'bone'); box(lid, 0, 24, 5.7, 10, 2.4, .8, 'bone')
for y in (4, 33): box(lid, 0, y, 5.4, 9, 1.4, .8, 'iron', art='chip')

# ---------------------------------------------------------------- an arm of the dead out of the ground (26 tall)
model('soul_corpse_arm')
a = bone('arm', -1, 0, 0, 0)
box(a, 0, 0, 0, 6.6, 7, 6.6, 'rag', art='web'); box(a, 1.6, 6, 1.6, 3, 4, 3.4, 'rag', art='web'); box(a, -2, 6, -1.4, 2.4, 2.6, 2.6, 'rag')
box(a, 0, 5, 0, 5, 13, 5, 'zombie', art='chip')
box(a, 1.4, 12, 2.2, 2, 4, 1, 'bone')
h = bone('hand', a, 0, 18, 0)
box(h, 0, 17.6, 0, 7, 5, 3.6, 'zombie', art='chip')
box(h, -4.4, 18.6, .2, 2.2, 3, 2.4, 'zombie', rot=(0, 0, 36), at=(-3.5, 19, 0)); box(h, -5.8, 21, .2, 1.8, 3, 2, 'zombie', rot=(12, 0, 18), at=(-5.4, 21, 0))
f = bone('fingers', h, 0, 22.4, 0)
for k, l in enumerate((3.6, 4.6, 4.2)):
    x = -2.4 + k * 2.4
    box(f, x, 22.4, 0, 1.9, l, 2.2, 'zombie'); box(f, x, 22.2 + l, .9, 1.7, 3, 1.9, 'zombie', rot=(34, 0, 0), at=(x, 22.4 + l, .2)); box(f, x, 24.4 + l, 2.6, 1.1, 1.8, 1.1, 'iron', rot=(52, 0, 0))

# ---------------------------------------------------------------- a screaming skull (origin in its middle)
model('soul_corpse_skull')
k = bone('head', -1, 0, 0, 0)
box(k, 0, -1, -.6, 11, 8, 10.4, 'bone', art='chip')
box(k, 0, 7, -.8, 9, 1.4, 8.4, 'bone', art='chip')
for s in (1, -1):
    box(k, s * 2.6, 1, 4.4, 3.8, 3.6, 1, 'iron'); box(k, s * 2.4, 1.8, 4.9, 1.6, 1.6, .5, 'soul')
    box(k, s * 4.6, -3, 2.6, 2, 2.4, 4, 'bone')
box(k, 0, -1, 4.6, 1.6, 2, .8, 'iron')
box(k, 0, -2.8, 3.6, 7.4, 2, 2.6, 'bone')
for x in (-2.6, -.9, .9, 2.6): box(k, x, -4.2, 4.2, 1.1, 1.5, 1, 'bone')
j = bone('jaw', k, 0, -2, -2)
box(j, 0, -8.2, 1, 7.6, 2.2, 7, 'bone', art='chip')
for s in (1, -1): box(j, s * 3.4, -6.4, -1.4, 1.2, 4, 2, 'bone')
for x in (-2.6, -.9, .9, 2.6): box(j, x, -6.1, 4, 1.1, 1.5, 1, 'bone')

# ---------------------------------------------------------------- a big thigh bone along +z (front)
model('soul_corpse_bone')
b = bone('body', -1, 0, 0, 0)
box(b, 0, -1.8, 0, 3.6, 3.6, 18, 'bone', art='chip')
for z in (-10, 10):
    for s in (1, -1): box(b, s * 2.2, -2.6, z + (1 if z > 0 else -1) * .4, 4.2, 5.2, 4.6, 'bone', art='chip')
    box(b, 0, -2.2, z - (2 if z > 0 else -2), 5, 4.4, 2, 'bone')
box(b, 0, -2.3, -3, 4.4, 4.6, 2, 'rag', art='web'); box(b, 0, -2.4, 2.6, 4.6, 4.8, 1.2, 'wrap')

# ---------------------------------------------------------------- a headstone on its mound, and a wooden grave cross
model('soul_corpse_grave')
b = bone('body', -1, 0, 0, 0)
box(b, 0, 0, 0, 11, 13, 3, 'stone', art='chip'); box(b, 0, 13, 0, 8.6, 2.2, 3, 'stone', art='chip'); box(b, 0, 15, 0, 5, 1.4, 3, 'stone')
box(b, 0, 6, 1.7, 1.6, 7, .6, 'iron'); box(b, 0, 9.6, 1.7, 5.4, 1.6, .6, 'iron')
box(b, 0, 0, 1.4, 12.4, 2.4, 3.6, 'stone', art='chip'); box(b, 2.6, 2.4, 1.7, 3, 1.4, .8, 'zombie', art='chip')
model('soul_corpse_rood')
b = bone('body', -1, 0, 0, 0)
box(b, 0, 0, 0, 2.6, 24, 2.2, 'wood', art='bands'); box(b, 0, 15, .2, 12.4, 2.6, 2.4, 'wood', art='bands', rot=(0, 0, 4))
box(b, 0, 14.8, .4, 3.4, 3, 2.8, 'wrap', art='bands')
for s in (1, -1): box(b, s * 6.6, 15, .2, 1.2, 3.4, 3, 'iron', rot=(0, 0, 4), at=(0, 16.3, 0))

# ---------------------------------------------------------------- the gate of the necropolis (42 tall, 26 wide), a violet door
model('soul_corpse_crypt')
b = bone('body', -1, 0, 0, 0)
for s in (1, -1):
    box(b, s * 10, 0, 0, 8, 3, 9, 'stone', art='chip'); box(b, s * 10, 3, 0, 6, 22, 7, 'stone', art='plates'); box(b, s * 10, 25, 0, 8, 3, 9, 'stone', art='chip')
    box(b, s * 10, 28, 0, 3.4, 6, 3.4, 'stone'); box(b, s * 10, 34, 0, 1.8, 3, 1.8, 'iron')
    box(b, s * 6, 3, 1, 2, 21, 4, 'iron', art='chip')
box(b, 0, 24, 0, 14, 5, 7.6, 'stone', art='chip'); box(b, 0, 29, 0, 10, 3.6, 6.6, 'stone', art='chip'); box(b, 0, 32.6, 0, 6, 3.2, 5.6, 'stone'); box(b, 0, 35.8, 0, 2, 6, 2, 'iron'); box(b, 0, 37.6, 0, 6, 1.8, 1.8, 'iron')
box(b, 0, 0, -1.2, 11, 24, 1, 'soul', art='flow')
box(b, 0, 25, 4.4, 5.4, 5, 2, 'bone', art='chip')
for s in (1, -1): box(b, s * 1.3, 27, 5.6, 1.6, 1.6, .5, 'iron')
box(b, 0, 23.6, 4.2, 3.6, 1.6, 1.6, 'bone')

# ---------------------------------------------------------------- an open grimoire (lies in the x z plane, spine along z)
model('soul_corpse_book')
b = bone('body', -1, 0, 0, 0)
box(b, 0, -1.6, 0, 1.6, 1.4, 17, 'iron', art='chip')
for s, n in ((1, 'right'), (-1, 'left')):
    w = bone(n, b, 0, -.8, 0)
    box(w, s * 6.6, -1.6, 0, 12.6, 1.2, 17, 'wood', art='plates')
    box(w, s * 6, -.4, 0, 11, 1.8, 15.4, 'wrap', art='clay')
    for z in (-5.2, -2.6, 0, 2.6, 5.2): box(w, s * 6.2, 1.4, z, 7.6, .3, .9, 'soul')
    for z in (-8, 8): box(w, s * 12, -1.8, z, 2.4, 1.6, 2.4, 'gold')

# ---------------------------------------------------------------- the revenant: a lunging, wrapped corpse with long claws (front +z)
model('soul_corpse_revenant')
hip = bone('hips', -1, 0, 14, 0)
box(hip, 0, 13, 0, 9, 4, 5, 'rag', art='web')
ch = bone('chest', hip, 0, 16, 0)
box(ch, 0, 16, 2, 11, 12, 6, 'rag', art='web', rot=(30, 0, 0), at=(0, 16, 0)); box(ch, 0, 20, 2.2, 11.6, 2, 6.6, 'wrap', art='bands', rot=(30, 0, 0), at=(0, 16, 0))
box(ch, -2, 16, 2, 2.2, 10, 6.8, 'wrap', art='bands', rot=(30, 0, 20), at=(0, 16, 0))
hd = bone('head', ch, 0, 26, 7)
box(hd, 0, 25, 8.4, 9, 9, 9, 'zombie', art='chip', rot=(12, 0, -8)); box(hd, 0, 29.4, 8.4, 9.6, 2.2, 9.6, 'wrap', art='bands', rot=(12, 0, -8), at=(0, 29.5, 8.4))
for s in (1, -1): box(hd, s * 2.2, 29.2 - s * .4, 13.2, 2.4, 1.4, .8, 'soul', rot=(12, 0, -8), at=(0, 29.5, 8.4))
box(hd, 0, 26, 12.6, 5, 2.2, .8, 'iron', rot=(12, 0, -8), at=(0, 29.5, 8.4))
for s, n in ((1, 'armR'), (-1, 'armL')):
    u = bone(n, ch, s * 7, 25, 5)
    box(u, s * 7.6, 15, 5, 4.4, 11, 4.4, 'rag', art='web', at=(s * 7, 25, 5)); box(u, s * 7.6, 4, 5, 3.8, 11, 3.8, 'zombie', art='chip'); box(u, s * 7.6, 9, 5, 4.4, 3, 4.4, 'wrap', art='bands')
    box(u, s * 7.6, .4, 5.4, 5, 4, 4, 'zombie')
    for k in range(3): box(u, s * 7.6 + (k - 1) * 1.7, -4.6, 6.6, 1.1, 6, 1.2, 'bone', rot=(-22, 0, (k - 1) * 9), at=(s * 7.6 + (k - 1) * 1.7, 1, 6))
for s, n, a in ((1, 'legR', -30), (-1, 'legL', 34)):
    g = bone(n, hip, s * 2.6, 14, 0)
    box(g, s * 2.6, 0, 0, 4, 14, 4, 'rag', art='web', rot=(a, 0, 0), at=(s * 2.6, 14, 0)); box(g, s * 2.6, 3, 0, 4.6, 2.4, 4.6, 'wrap', art='bands', rot=(a, 0, 0), at=(s * 2.6, 14, 0))
tl = bone('tail', ch, 0, 25, -2)
for k, (x, l) in enumerate(((-3.6, 14), (0, 18), (3.6, 12))): box(tl, x, 24, -3 - l / 2, 1.8, .7, l, 'wrap', art='bands', rot=(-8 - k * 5, (k - 1) * 9, 0), at=(x, 24, -2))

# ---------------------------------------------------------------- a soul: a pale head with a tail that thins away below
model('soul_corpse_soul')
b = bone('body', -1, 0, 0, 0)
box(b, 0, 0, 0, 9, 8, 8, 'soul', art='flow')
for s in (1, -1): box(b, s * 2.1, 3, 4, 2.2, 2.8, .6, 'iron')
box(b, 0, .8, 4, 2.6, 1.8, .6, 'iron')
t = bone('tail', b, 0, 0, 0)
box(t, 0, -5, -.6, 7, 5.4, 6, 'soul', art='flow'); box(t, .8, -9.4, -1.8, 4.6, 4.6, 4, 'soul', art='flow'); box(t, -.4, -12.8, -3.4, 2.6, 3.8, 2.4, 'soul'); box(t, .6, -15.4, -4.8, 1.4, 2.8, 1.4, 'soul')
for s in (1, -1): box(t, s * 5, -4, -.6, 1.8, 5, 2, 'soul', rot=(0, 0, s * 34))

# ---------------------------------------------------------------- a spike of stone torn out of the ground (30 tall), blocky steps
model('soul_corpse_spike')
b = bone('body', -1, 0, 0, 0)
for k, (y, h, w) in enumerate(((0, 8, 9), (8, 7, 7), (15, 6, 5), (21, 5, 3.2), (26, 4, 1.6))):
    box(b, (k % 2) * .7 - .3, y, (k % 3) * .5 - .5, w, h + .2, w, 'stone', art='chip', rot=(0, k * 17, 0))
box(b, 3.6, 0, 2.6, 4, 7, 4, 'stone', art='chip', rot=(0, 30, -18), at=(3.6, 0, 2.6))

finish(sys.argv[1], 'magic_kit_draft', 512)
