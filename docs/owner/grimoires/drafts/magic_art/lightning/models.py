import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
ramp = lambda s: np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['volt'] = ramp('0C1E66 1440B8 1E72EC 46B4FF A8ECFF FFFFFF'); R['deep'] = ramp('060C2C 0C1850 132C86 1C48BC 2C78E8 6CC8FF')
R['bright'] = ramp('2A8CF0 58C4FF A0E8FF E0FAFF FFFFFF'); R['lacquer'] = ramp('200608 4A0C10 7C161A AC2A24 DA5232')
R['skinw'] = ramp('8A7A5C B8A884 DCD0AC F4ECD0 FFFCEE'); R['ink'] = ramp('05070F 0C1224 162040 243060 34488C')

def zig(b, pts, w, mat, art='flow'):
    """a flat jagged limb of light: boxes from point to point in the x-y plane"""
    for (x0, y0, z0), (x1, y1, z1) in zip(pts, pts[1:]):
        l = math.hypot(x1 - x0, y1 - y0); a = math.degrees(math.atan2(-(x1 - x0), y1 - y0))
        box(b, (x0 + x1) / 2, (y0 + y1) / 2 - (l + w * .6) / 2, (z0 + z1) / 2, w, l + w * .6, w * .8, mat, rot=(0, 0, a), art=art)

# ---------------- the god of thunder: chest, horned head, both fists raised with a bolt between them
model('lightning_god')
body = bone('body', -1, 0, 0, 0)
box(body, 0, 0, 0, 12, 8, 8, 'deep', art='flow'); box(body, 0, 8, 0, 16, 8, 10, 'volt', art='flow'); box(body, 0, 16, 0, 26, 12, 13, 'volt', art='plates')
mirror(lambda s: box(body, s * 6.5, 18, 6.6, 11, 8, 2, 'bright'))
mirror(lambda s: box(body, s * 16, 24, 0, 9, 8, 11, 'bright', rot=(0, 0, -s * 12)))
for k, (x, h) in enumerate(((-7, 9), (-2.5, 13), (3, 8), (7.5, 11))): box(body, x, -h + 1, 1.5 - k % 2 * 3, 3, h, 3, 'volt', rot=(0, 0, (-1) ** k * 9), art='flow')
box(body, 0, 27, 0, 6, 3, 6, 'deep')
head = bone('head', body, 0, 29, 0)
box(head, 0, 29, 0, 12, 12, 11, 'volt'); box(head, 0, 29, 5.6, 10, 4, 1, 'bright', art='flow'); box(head, 0, 38, 5.6, 12.6, 2.4, 1.6, 'deep')
mirror(lambda s: box(head, s * 3, 35.4, 5.6, 3.6, 2.2, 1, 'bright')); box(head, 0, 31, 6, 6, 1.6, 1, 'ink')
mirror(lambda s: zig(head, [(s * 5, 40, 0), (s * 10, 44, 0), (s * 8, 46, 0), (s * 13, 53, 0)], 3, 'bright'))
box(head, 0, 41, 0, 5, 4, 5, 'bright'); box(head, 0, 45, 0, 2.6, 5, 2.6, 'bright')
for s, n in ((1, 'l'), (-1, 'r')):
    up = bone('up' + n, body, s * 17, 27, 0)
    box(up, s * 21, 22, 0, 8, 9, 8, 'volt', rot=(0, 0, -s * 25), art='flow'); box(up, s * 24, 17, 0, 7, 9, 7, 'deep', rot=(0, 0, -s * 40))
    fore = bone('fore' + n, up, s * 26, 20, 0)
    box(fore, s * 27, 20, 0, 7.5, 12, 7.5, 'volt', art='flow'); box(fore, s * 27, 30, 0, 9.5, 4, 9.5, 'bright'); box(fore, s * 27, 34, 0, 8.5, 8, 8.5, 'volt')
    zig(fore, [(s * 27, 42, 0), (s * 32, 49, 0), (s * 25, 52, 0), (s * 31, 63, 0)], 3.6, 'bright')

# ---------------- the thunderbird: a sharp head, wings of jagged feathers, a forked tail
model('lightning_bird')
b = bone('body', -1, 0, 0, 0)
box(b, 0, -2, 0, 4, 4, 9, 'volt', art='flow'); box(b, 0, -1.4, 6, 3.4, 3.4, 4, 'bright'); box(b, 0, -1.4, 9, 1.6, 1.8, 3.4, 'bright'); box(b, 0, 1.4, 5, .8, 2.4, 4, 'bright', rot=(-35, 0, 0))
mirror(lambda s: box(b, s * 1.75, .2, 7, .4, 1, 1.4, 'ink'))
mirror(lambda s: box(b, s * 1.6, -.6, -8, 1.4, 1, 9, 'volt', rot=(0, s * 16, 0), art='flow'))
box(b, 0, -.4, -7, 1.2, .9, 7, 'bright')
box(b, 0, 1.2, -10, .9, 4.4, 5, 'bright', rot=(32, 0, 0)); box(b, 0, -3.6, -10, .9, 3.2, 5, 'deep', rot=(-28, 0, 0)); box(b, 0, 2.6, 3.4, .8, 4.4, 5, 'bright', rot=(-48, 0, 0))   # tail fan and crest: the side of the bird
for s, n in ((1, 'l'), (-1, 'r')):
    w = bone('wing' + n, b, s * 2, 0, 0)
    box(w, s * 6, -.6, 1.6, 9, 1.4, 4, 'volt', art='flow'); box(w, s * 12.5, -.6, .2, 7, 1.2, 3, 'volt', rot=(0, s * 24, 0), art='flow'); box(w, s * 18, -.6, -3, 7, 1, 2, 'bright', rot=(0, s * 42, 0))
    for k, (x, z, l, a) in enumerate(((5, -2.6, 6, 14), (9, -3.4, 7.5, 24), (13, -4.6, 7, 36))): box(w, s * x, -.4, z, 2.4, .8, l, 'deep' if k == 1 else 'bright', rot=(0, s * a, 0))

# ---------------- the thunder lance: a long winged blade
model('lightning_lance')
b = bone('body', -1, 0, 0, 0)
box(b, 0, -1.2, -10, 2.4, 2.4, 34, 'deep', art='bands')
box(b, 0, -2.6, 9, 6.5, 5.2, 4, 'volt'); box(b, 0, -3.5, 13, 3.2, 7, 7, 'volt', art='flow'); box(b, 0, -2.6, 18, 2.6, 5.2, 6, 'bright'); box(b, 0, -1.7, 23, 2, 3.4, 5, 'bright'); box(b, 0, -.9, 27, 1.2, 1.8, 4, 'bright'); box(b, 0, -.4, 30, .7, .8, 3, 'bright')
mirror(lambda s: (box(b, s * 4.5, -.7, 10, 5, 1.4, 2.4, 'bright', rot=(0, s * 30, 0)), box(b, s * 7, -.7, 7.4, 1.6, 1.4, 5, 'bright')))
mirror(lambda s: (box(b, 0, s * 4.4 - .7, 10, 1.4, 3, 2.4, 'bright'), box(b, 0, s * 6.2 - .7, 8, 1.4, 1.6, 5, 'bright')))
box(b, 0, -2.2, -28, 4.4, 4.4, 3, 'volt'); box(b, 0, -1, -32, 2, 2, 5, 'bright')

# ---------------- one drum of the thunder god: lacquer barrel, gold hoops, a skin with three commas
model('lightning_drum')
b = bone('body', -1, 0, 0, 0)
box(b, 0, -5, 0, 10, 10, 8, 'lacquer'); box(b, 0, -5, 0, 10, 10, 8, 'lacquer', rot=(0, 0, 45))
for z in (4.2, -4.2):
    box(b, 0, -6, z, 12, 12, 1.4, 'gold', art='plate'); box(b, 0, -6, z, 12, 12, 1.2, 'gold', rot=(0, 0, 45), art='plate')
    q = z + (.9 if z > 0 else -.9); box(b, 0, -4.4, q, 8.8, 8.8, .6, 'skinw'); box(b, 0, -4.4, q, 8.8, 8.8, .5, 'skinw', rot=(0, 0, 45))
    for k in range(3):
        a = 2 * math.pi * k / 3; d = math.degrees(a); t = q + (.55 if z > 0 else -.55)
        box(b, 2.2 * math.sin(a), 2.2 * math.cos(a) - 1.3, t, 2.6, 2.6, .5, 'ink', rot=(0, 0, -d)); box(b, 3.0 * math.sin(a + .9), 3.0 * math.cos(a + .9) - .6, t, 2.4, 1.2, .5, 'ink', rot=(0, 0, -d - 55))

# ---------------- a body made of lightning, for the afterimage and for the man who is the bolt
model('lightning_man')
b = bone('body', -1, 0, 12, 0)
box(b, 0, 12, 0, 8, 12, 4, 'volt', art='flow')
h = bone('head', b, 0, 24, 0); box(h, 0, 24, 0, 8, 8, 8, 'volt'); mirror(lambda s: box(h, s * 2, 27, 4.2, 2, 1.4, .6, 'bright'))
for s, n in ((1, 'l'), (-1, 'r')):
    a = bone('arm' + n, b, s * 5.5, 23, 0); box(a, s * 6, 12, 0, 3.6, 12, 3.6, 'volt', art='flow'); box(a, s * 6, 10.5, 0, 4.2, 3, 4.2, 'bright')
    l = bone('leg' + n, b, s * 2, 12, 0); box(l, s * 2.1, 0, 0, 3.8, 12, 3.8, 'volt', art='flow'); box(l, s * 2.1, -.5, .4, 4.4, 3, 5, 'bright')
finish(sys.argv[1], 'magic_kit_draft', 512)
