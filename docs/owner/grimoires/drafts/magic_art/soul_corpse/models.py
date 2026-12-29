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

R['skin'] = ramp('2A3634 45594F 667A6C 8C9E8C B4C0AC')
R['robe'] = ramp('7C7A74 A8A49A CCC8BC E8E4D8 FAF8F0')
R['strap'] = ramp('1A0E0A 32201A 4E342A 6E4E3E 8E6E5A')
R['patch'] = ramp('201A2C 342A44 4C4060 6A5A80 8A7AA0')
R['soul'] = ramp('3E5078 5A709C 7E94BC A8BCDA D4E2F4 FFFFFF')

def stitch(b, x, y, z, n, dx=0, dy=1.6):
    for k in range(n): box(b, x + dx * k, y + dy * k, z, 1.8, .45, .4, 'iron')

# one blocky dead body, 32 tall, front +z   joints 0 body, 1 head, 2 armR, 3 armL, 4 legR, 5 legL
def dead(name, skin='skin', cloth='rag', tw=8, th=12, aw=4, lw=4, lh=12, head=8, eyes='soul'):
    model(name); b = bone('body', -1, 0, lh, 0)
    box(b, 0, lh, 0, tw, th, 4.4, cloth, art='web')
    top = lh + th
    h = bone('head', b, 0, top, 0); box(h, 0, top, 0, head, head, head, skin, art='chip')
    for s in (1, -1): box(h, s * head * .2, top + head * .42, head / 2 + .1, head * .2, head * .13, .4, eyes)
    for s, n in ((1, 'armR'), (-1, 'armL')):
        x = s * (tw + aw) / 2; a = bone(n, b, x, top - 1, 0)
        box(a, x, top - 6, 0, aw, 6, aw, cloth, art='web'); box(a, x, top - 13, 0, aw * .9, 7, aw * .9, skin, art='chip'); box(a, x, top - 10, 0, aw * 1.08, 2.4, aw * 1.08, 'wrap', art='bands')
    for s, n in ((1, 'legR'), (-1, 'legL')):
        g = bone(n, b, s * lw / 2, lh, 0); box(g, s * lw / 2, 0, 0, lw - .1, lh, lw, cloth, art='web'); box(g, s * lw / 2, lh * .2, 0, lw * 1.08, 2.2, lw * 1.08, 'wrap', art='bands')
    return b, h, top

# the ordinary stitched zombie
b, h, top = dead('soul_corpse_zombie')
box(h, 0, top + 6, 0, 8.5, 1.6, 8.5, 'wrap', art='bands', rot=(0, 0, 10)); box(b, 0, 16, 0, 8.6, 2, 5, 'wrap', art='bands', rot=(0, 0, -18)); stitch(b, 1.4, 13, 2.4, 5); stitch(h, -2.2, top + 1, 4.3, 3)
# No.4: bandaged, gold ringed eyes
b, h, top = dead('soul_corpse_jimmy', skin='wrap', cloth='wrap', eyes='iron')
for s in (1, -1):
    for off, sz, m, z in ((0, 3.6, 'gold', 4.3), (0, 2.4, 'iron', 4.45), (.3, 1.3, 'gold', 4.6), (.3, .5, 'iron', 4.75)): box(h, s * 2.1 + off * s, top + 4.2 - sz / 2, z, sz, sz, .3, m)
for y in (14, 18, 22): box(b, 0, y, 0, 8.6, 1.2, 5, 'rag', rot=(0, 0, 14 if y % 4 else -12))
box(h, 3, top + 6.5, -1, 1, 4, 3, 'wrap', art='bands', rot=(0, 0, -34))
# No.3: huge, patched, humped
b, h, top = dead('soul_corpse_david', tw=15, th=13, aw=7, lw=6, lh=9, head=7)
box(b, 0, 18, -3, 14, 10, 6, 'skin', art='chip', rot=(20, 0, 0)); box(b, -3.6, 12, 2.2, 6, 6, .6, 'patch', art='clay'); box(b, 4, 17, 2.3, 5, 5, .6, 'wrap', art='clay'); box(b, 3, 10, 2.2, 4, 4, .6, 'strap')
stitch(b, -.6, 10, 2.8, 8); stitch(b, -6.6, 12, 2.8, 4)
for s in (1, -1): box(b, s * 11, 21, 0, 8, 5, 8, 'patch', art='clay', rot=(0, 0, -s * 12))
# No.2: hooded, plated and strapped
b, h, top = dead('soul_corpse_alfredo', cloth='iron', tw=9)
box(h, 0, top + 7, -.4, 10, 2.4, 10, 'patch', art='web'); box(h, 0, top - 1, -4.4, 10, 9, 1.6, 'patch', art='web')
for s in (1, -1): box(h, s * 4.6, top - 1, -.4, 1.4, 9, 9, 'patch', art='web'); box(b, s * 6.6, 21, 0, 5, 4, 6, 'iron', art='plates')
box(h, 0, top + .2, 4.2, 7.4, 2.8, .8, 'iron', art='chip')
for y, t in ((14, 16), (19, -16)): box(b, 0, y, 0, 9.6, 1.6, 5.2, 'strap', rot=(0, 0, t))
box(b, 0, 16, 2.5, 3, 3, .6, 'soul')
# No.1: tall, thin, white robe and a plain tall hat
model('soul_corpse_carl'); b = bone('body', -1, 0, 16, 0)
for y, hh, w, d in ((0, 6, 10, 8), (6, 6, 8.6, 6.6), (12, 8, 7, 5), (20, 10, 6, 4)): box(b, 0, y, 0, w, hh, d, 'robe', art='web')
box(b, 0, 2, 4.1, 1.4, 26, .4, 'soul'); box(b, 0, 28, 0, 8.4, 2.4, 5.6, 'robe', art='bands')
h = bone('head', b, 0, 30, 0); box(h, 0, 30, 0, 6.4, 7, 6, 'skin', art='chip')
for s in (1, -1): box(h, s * 1.4, 33, 3.1, 1.6, .7, .4, 'soul')
for y, hh, w in ((36.4, 3, 7.2), (39.4, 3, 6), (42.4, 2.6, 4.4), (45, 2, 2.6)): box(h, 0, y, 0, w, hh, 4, 'robe', art='web')
for s, n in ((1, 'armR'), (-1, 'armL')):
    a = bone(n, b, s * 4.6, 29, 0); box(a, s * 4.8, 16, 0, 2.8, 13, 3, 'robe', art='web'); box(a, s * 4.8, 10, 0, 2, 6, 2, 'skin', art='chip')
# No.0: blank white mask, grey tail of hair, dark coat
b, h, top = dead('soul_corpse_michael', cloth='iron', tw=9, th=13)
box(h, 0, top + .4, 4.2, 7.4, 7.2, .9, 'robe'); box(h, 0, top + 7, -.3, 8.8, 2, 8.8, 'hair', art='chip'); box(h, 0, top, -4.2, 8.8, 7, 1, 'hair', art='chip')
t = bone('tail', h, 0, top + 6, -4.6)
box(t, 0, top - 1, -5.6, 2.8, 7, 2.6, 'hair', art='flow', rot=(18, 0, 0)); box(t, 0, top - 8, -7.6, 2, 8, 2, 'hair', art='flow', rot=(12, 0, 0))
for s in (1, -1): box(b, s * 3.2, 3, -1.6, 3.6, 11, 1.4, 'iron', art='web', rot=(0, 0, s * 8)); box(b, s * 5.6, 24, 0, 4, 2, 6, 'strap')
box(b, 0, 12, 2.3, 1, 13, .3, 'soul')
# a small cloth doll with button eyes
model('soul_corpse_doll'); b = bone('body', -1, 0, 10, 0)
box(b, 0, 10, 0, 9, 12, 5, 'wrap', art='web'); h = bone('head', b, 0, 22, 0); box(h, 0, 21.4, 0, 11, 10, 8, 'wrap', art='web')
for s in (1, -1): box(h, s * 2.5, 25.6, 4.2, 2.4, 2.4, .5, 'iron')
stitch(h, -2.4, 23, 4.3, 4, 1.6, 0); stitch(b, 0, 12, 2.7, 5)
for s, n in ((1, 'armR'), (-1, 'armL')): a = bone(n, b, s * 5.6, 20, 0); box(a, s * 6, 10, 0, 3, 11, 3, 'patch', art='web')
for s, n in ((1, 'legR'), (-1, 'legL')): g = bone(n, b, s * 2.4, 10, 0); box(g, s * 2.4, 0, 0, 3.4, 10, 3.6, 'wrap', art='web')
# the puppeteer's bar: two long rails tied by one short one (origin in the middle)
model('soul_corpse_bar'); b = bone('body', -1, 0, 0, 0)
for x in (-6, 6):
    box(b, x, -1, 0, 2.4, 2, 20, 'wood', art='plates')
    for z in (-9, 9): box(b, x, -1.3, z, 3, 2.6, 1.4, 'soul')
box(b, 0, -.8, 0, 14, 1.6, 2.4, 'wood', art='plates'); box(b, 0, 1, 0, 3, 2, 3, 'wrap', art='bands')
# a plate of stitched cloth (front +z, origin in the middle)
model('soul_corpse_plate'); b = bone('body', -1, 0, 0, 0)
box(b, 0, -8, 0, 12, 16, 1.4, 'patch', art='clay'); box(b, -2, -6, .8, 6, 7, .4, 'wrap', art='clay'); box(b, 2.4, 1, .8, 5, 5, .4, 'rag', art='clay')
for x in (-6, 6): box(b, x, -8, .2, 1.2, 16, 1.8, 'wrap', art='bands')
stitch(b, -4.6, -6.6, 1.2, 8, 0, 1.8); stitch(b, 4.8, -6.4, 1.2, 8, 0, 1.8)
# a coffin nail, point +z
model('soul_corpse_nail'); b = bone('body', -1, 0, 0, 0)
box(b, 0, -1, -2, 2, 2, 14, 'iron', art='chip'); box(b, 0, -.6, 6.4, 1.2, 1.2, 3, 'iron'); box(b, 0, -.3, 8.6, .6, .6, 2, 'robe'); box(b, 0, -2.6, -9.6, 5.2, 5.2, 1.6, 'iron', art='chip'); box(b, 0, -1.6, -6, 3.2, 3.2, 3, 'wrap', art='bands')
# a rattling charm: three bone pieces tied together
model('soul_corpse_charm'); b = bone('body', -1, 0, 0, 0)
for x, y, z, l, a in ((-2.6, -5, 0, 10, 24), (2.6, -4, .6, 9, -30), (0, -7, -1.4, 12, 4)):
    box(b, x, y, z, 1.6, l, 1.6, 'bone', rot=(0, 0, a))
    for e in (-.4, l - 1.4): box(b, x, y + e, z, 2.6, 1.8, 2.2, 'bone', rot=(0, 0, a), at=(x, y + l / 2, z))
box(b, 0, -1.4, 0, 4, 2.6, 3.6, 'wrap', art='bands'); box(b, 0, -.8, 2, 1.2, 1.2, .6, 'soul')
# a soul: a soft light with a thinning tail below, no face
model('soul_corpse_soul'); b = bone('body', -1, 0, 0, 0)
box(b, 0, 0, 0, 8, 8, 8, 'soul', art='flow'); box(b, 0, 2, 0, 9.4, 4, 4, 'soul'); box(b, 0, 2, 0, 4, 4, 9.4, 'soul')
t = bone('tail', b, 0, 0, 0)
box(t, 0, -5, -.6, 6, 5.4, 5, 'soul', art='flow'); box(t, .8, -9.4, -1.8, 3.8, 4.6, 3.4, 'soul', art='flow'); box(t, -.4, -12.8, -3.4, 2.2, 3.8, 2, 'soul'); box(t, .6, -15.4, -4.8, 1.2, 2.8, 1.2, 'soul')

finish(sys.argv[1], 'magic_kit_draft', 512)
from PIL import Image
im = np.array(Image.open(sys.argv[1] + '/magic_kit_draft.png').convert('RGBA')); assert not im[448:].any()
g = np.random.default_rng(3); y, x = np.mgrid[0:32, 0:32].astype(float)
def put(u, pal, v):
    p = ramp(pal); o = np.zeros((32, 32, 4), np.uint8); o[..., :3] = p[np.clip((v * len(p)).astype(int), 0, len(p) - 1)]; o[..., 3] = 255; im[448:480, u:u + 32] = o
v = .62 + (g.random((32, 32)) - .5) * .2 - .22 * (((x + y) % 8) < 2)
put(0, '7C8AA8 A8B8D4 D8E4F6 FFFFFF', v)              # thread
put(32, '2A3450 44547A 6C7899 8C9CC0', v)             # wisp blue-grey
put(64, '0C1020 161C34 242C4A', v)                    # deep
put(96, 'E8F4FF F4FAFF FFFFFF', g.random((32, 32)))   # light
put(128, '8A8070 B8AE9A DAD2BE F2ECDC', .5 + (g.random((32, 32)) - .5) * .8)   # cloth
put(160, '8A5510 C98A1C F0BC34 FFE070', v)            # gold
put(192, 'FFFFFF', x * 0)
Image.fromarray(im).save(sys.argv[1] + '/magic_kit_draft.png', optimize=True)
