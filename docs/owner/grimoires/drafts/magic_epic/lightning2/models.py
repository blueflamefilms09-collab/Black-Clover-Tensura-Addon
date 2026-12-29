import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
ramp = lambda s: np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['storm'] = ramp('06041C 100C3A 1E1868 2A2296 3E36C8 6A6CF0'); R['quill'] = ramp('241A90 3C36D0 5C58F4 8C94FF C0CAFF E8EEFF'); R['night'] = ramp('05040F 0C0A22 16133C 241F5C 3C3890'); R['gild'] = ramp('4A3A10 947A24 D8BC50 FFEEA0 FFFFE8')

SWAP, paint = {}, box                                               # a second dress for the same shapes
def box(b, x, y, z, w, h, d, mat, **k): paint(b, x, y, z, w, h, d, SWAP.get(mat, mat), **k)

def zig(b, pts, w, d, mat, art='flow', thin=.35):
    """a jagged blade that gets thinner: boxes from point to point"""
    n = len(pts) - 1
    for k, (p, q) in enumerate(zip(pts, pts[1:])):
        p, q = V(p), V(q); v = q - p; l = v.length; g = 1 - (1 - thin) * k / max(1, n - 1); e = v.to_track_quat('Y', 'Z').to_euler(); c = (p + q) / 2
        box(b, c.x, c.y - (l + w * .5) / 2, c.z, w * g, l + w * .5 * g, d * g, mat, rot=tuple(math.degrees(a) for a in e), art=art)

# ---------------- the thunder drum behind the fist fighter, in the colours of the gloves and boots the mod has (white over electric blue), and black
def drum():
    d = bone('drum', -1, 0, 0, 0)                                       # one of the thunder drums behind the back, its skin looks along z
    box(d, 0, -3.4, 0, 6.8, 6.8, 4, 'claw'); box(d, 0, -3.4, 0, 6.8, 6.8, 3.9, 'claw', rot=(0, 0, 45)); box(d, 0, -3.9, 0, 7.8, 7.8, 1.4, 'teal'); box(d, 0, -2.6, 0, 5.2, 5.2, 5, 'hot')
    for z in (2.5, -2.5): zig(d, [(1.4, 2.4, z), (-1, -.2, z), (1, .2, z), (-1.4, -2.4, z)], 1.2, .5, 'deep', thin=.6)

R['teal'] = ramp('0A2A78 1466DE 2A9CF8 43CBFF 9DEBFF F8FEFF'); R['deep'] = ramp('061C58 0C3EA0 1466DE 2A9CF8 43CBFF 9DEBFF'); R['hot'] = ramp('43CBFF 9DEBFF D8F6FF F4FBFF FFFFFF'); R['claw'] = ramp('051A50 0A3288 1058C8 1C80EC 43CBFF 9DEBFF')
R['teal_b'] = ramp('020306 07090E 10141B 1C232C 2E3A46 9DEBFF'); R['deep_b'] = ramp('1466DE 2A9CF8 43CBFF 9DEBFF F8FEFF'); R['hot_b'] = ramp('010204 04060A 090C12 11161D 1C242D'); R['claw_b'] = ramp('0A2A78 1466DE 2A9CF8 43CBFF 9DEBFF')
model('lightning_drum'); drum()
SWAP.update({k: k + '_b' for k in ('teal', 'deep', 'hot', 'claw')}); model('lightning_drum_black'); drum(); SWAP.clear()

def feather(b, x, y, z, a, l, w, s=1):
    """one great feather from x, z backwards, turned out by a: a broad slab, a narrower tip, a light edge"""
    v = (s * math.sin(a), -math.cos(a)); r = (0, -s * math.degrees(a), 0); u = (math.cos(a) * s, math.sin(a))
    box(b, x + v[0] * l * .33, y, z + v[1] * l * .33, w, 1.3, l * .66, 'storm', rot=r, art='down'); box(b, x + v[0] * l * .8, y + .2, z + v[1] * l * .8, w * .62, .9, l * .42, 'night', rot=r, art='down'); box(b, x + v[0] * l * .4 + u[0] * w * .44, y + .9, z + v[1] * l * .4 + u[1] * w * .44, 1, .8, l * .74, 'quill', rot=r)

# ---------------- the thunderbird: two broad wings of a few great feathers, a big head with a hooked beak
model('lightning_bird')
b = bone('body', -1, 0, 0, 0)
box(b, 0, -4, -1, 9, 8, 15, 'storm', art='down'); box(b, 0, -5, 5, 8, 9, 7, 'night', art='down'); box(b, 0, -5.4, 6, 5, 6, 6.6, 'quill', art='down')
mirror(lambda s: [zig(b, [(s * 2.6, -4, -3), (s * 3, -8.6, -1.6)], 2.6, 2.6, 'gild')] + [zig(b, [(s * 3 + x, -8, -1.4), (s * 3 + x * 1.6, -11.6, 1.8)], 1.6, 1.6, 'gild', thin=.6) for x in (-1.5, 1.5)])
hd = bone('head', b, 0, 1, 8)
box(hd, 0, -1.4, 10, 6, 7, 6, 'storm', art='down'); box(hd, 0, 0, 15.6, 9, 8, 9, 'storm', art='down'); box(hd, 0, 7, 16.4, 9.8, 1.8, 9, 'quill', rot=(10, 0, 0), art='down')
box(hd, 0, 2.4, 22.4, 5.4, 3.6, 6, 'gild'); box(hd, 0, 1.4, 26.4, 4, 4, 3.4, 'gild', rot=(24, 0, 0)); box(hd, 0, -1.8, 27.6, 2.4, 3.6, 2, 'gild', rot=(6, 0, 0))
mirror(lambda s: (box(hd, s * 4.5, 3.6, 17.6, .7, 2, 3.4, 'gild'), zig(hd, [(s * 3, 7.6, 13), (s * 4.4, 10.6, 8), (s * 6, 14, 0)], 3.4, 2, 'quill')))
zig(hd, [(0, 8, 14), (0, 13, 8), (0, 17.6, -1)], 3.6, 2.4, 'storm')
j = bone('jaw', hd, 0, 1.6, 18); box(j, 0, .2, 22, 4.2, 1.9, 6.4, 'gild')
for s, n in ((1, 'l'), (-1, 'r')):
    w = bone('wing' + n, b, s * 4, 1, 4)
    box(w, s * 10.6, -.2, 4.6, 14, 3.4, 5, 'storm', art='down'); box(w, s * 10.6, .2, 7.4, 14, 2, 1.6, 'quill'); box(w, s * 10.6, .5, -1.6, 14.4, 1.7, 9, 'night', art='down')
    for k in range(3): feather(w, s * (6 + 5 * k), .2 - .25 * k, -4, .06 + .05 * k, 17 + 1.6 * k, 5.4, s)
    f = bone('tip' + n, w, s * 17, 1.4, 4.4)
    box(f, s * 21.4, .1, 4.2, 10, 2.8, 4.4, 'storm', art='down'); box(f, s * 21.4, .3, 6.8, 10, 1.6, 1.4, 'quill'); box(f, s * 20.6, .6, -.6, 8, 1.5, 6.6, 'night', art='down')
    for k in range(4): feather(f, s * (18.6 + 2.5 * k), .1 + .3 * k, -1 + 1.5 * k, math.radians(12 + 21 * k), 23 + 1.6 * k, 5.6, s)
tl = bone('tail', b, 0, 0, -8)
for x in (-1, 0, 1): feather(tl, x * 3, -.2 * abs(x), -7, .26 * abs(x), 21 - 2 * abs(x), 6, x or 1)

# ---------------- the bow: two wings for limbs, the arrow, the hand grip; it stands up along y, shoots along +z
model('lightning_bow')
b = bone('grip', -1, 0, 0, 0)
box(b, 0, -3, 0, 2.6, 6, 3, 'night'); box(b, 0, -4, .2, 3.6, 1.6, 4, 'gild'); box(b, 0, 2.4, .2, 3.6, 1.6, 4, 'gild'); box(b, 0, -1.4, 2, 2, 2.8, 2, 'quill')
for s, n in ((1, 'u'), (-1, 'd')):
    l = bone('limb' + n, b, 0, s * 3.4, 0)
    zig(l, [(0, s * 3.4, 0), (0, s * 9, 3.6), (0, s * 11.6, 2.2), (0, s * 18, 3.4), (0, s * 20, 1.4), (0, s * 28, -4)], 3, 3.4, 'storm', art='plates', thin=.4)
    zig(l, [(0, s * 4, 1.8), (0, s * 9.4, 5.6), (0, s * 12, 4.2), (0, s * 18.4, 5.2)], 1.4, 1.3, 'quill', thin=.6)
    for k, (y, z, q) in enumerate(((9, 4.6, 7), (13, 4, 9), (17, 4.4, 10), (21, 2, 9))): zig(l, [(0, s * y, z), (0, s * (y + q * .42), z + 3.4), (0, s * (y + q * .5), z + 2.4), (0, s * (y + q), z + 4.4)], 1.7, 1.2, 'quill' if k % 2 else 'storm', thin=.35)
a = bone('arrow', -1, 0, 0, 0)
box(a, 0, -.7, 0, 1.4, 1.4, 26, 'quill'); zig(a, [(0, 0, 13), (0, .9, 17), (0, -.6, 18), (0, 0, 26)], 2.4, 2.2, 'quill', thin=.35)
for s in (1, -1): zig(a, [(0, s * .6, 14), (0, s * 3.4, 12), (0, s * 5, 8)], 1.5, 1.2, 'storm'); zig(a, [(s * .6, 0, 14), (s * 3.4, 0, 12), (s * 5, 0, 8)], 1.5, 1.2, 'storm'); zig(a, [(0, s * .5, -9), (0, s * 3, -13), (0, s * 3, -17)], 1.6, .8, 'storm'); zig(a, [(s * .5, 0, -9), (s * 3, 0, -13), (s * 3, 0, -17)], .8, 1.6, 'storm')

# ---------------- torn ground
model('lightning_clod')
b = bone('grass', -1, 0, 0, 0); box(b, 0, -4, 0, 8, 6, 8, 'mud', art='dirt'); box(b, 0, 2, 0, 8, 2, 8, 'moss')
b = bone('slab', -1, 0, 0, 0); box(b, 0, -3, 0, 10, 4, 7, 'mud', art='dirt'); box(b, 0, 1, 0, 10, 1.6, 7, 'moss'); box(b, 2, -5, 1, 5, 3, 4, 'rock', art='chip')
b = bone('stone', -1, 0, 0, 0); box(b, 0, -2.5, 0, 5, 5, 5, 'rock', art='chip')
# ---------------- the thunder god of the one who calls it out of the ground: violet, broad as a gate, open mouth, bolts for hair and fists
R['gv'] = ramp('1E0638 3E0E6E 6A1CB0 9A38E8 C878FF F0D4FF'); R['gd'] = ramp('0C0218 1C0634 340C5C 541890 7C2CC8'); R['gb'] = ramp('9A38E8 C878FF E4B4FF F8EAFF FFFFFF'); R['gi'] = ramp('050109 0A0214 14051F 1E0A2E 2A1040')
model('lightning_god')
body = bone('body', -1, 0, 0, 0)
box(body, 0, -6, 0, 9, 8, 7, 'gb', art='flow'); box(body, 0, 0, 0, 14, 9, 9, 'gv', art='flow'); box(body, 0, 8, 0, 18, 9, 11, 'gd', art='plates'); box(body, 0, 16, 0, 28, 13, 14, 'gv', art='plates')
mirror(lambda s: (box(body, s * 6.8, 18.4, 6.8, 11.5, 8, 2.4, 'gb', art='plates'), box(body, s * 4.4, 9, 5.4, 6, 5.6, 1.6, 'gv'), box(body, s * 16.5, 24, 0, 11, 9, 13, 'gd', rot=(0, 0, -s * 14), art='plates'), box(body, s * 16.8, 31.2, 0, 11.6, 2, 13.6, 'gb', rot=(0, 0, -s * 14))))
box(body, 0, 27, 0, 8, 4, 8, 'gd')
head = bone('head', body, 0, 29, 0)
box(head, 0, 29, 1, 13, 13, 12, 'gv'); box(head, 0, 37.6, 7, 14, 2.8, 2.4, 'gb'); mirror(lambda s: (box(head, s * 3.4, 34.4, 6.9, 4.8, 2.6, .5, 'gd', rot=(0, 0, s * 16)), box(head, s * 3.3, 34.9, 7.2, 3.6, 1.5, .6, 'gb', rot=(0, 0, s * 16)), zig(head, [(s * 6, 40, 1), (s * 12, 45, 1), (s * 9, 48, 0), (s * 17, 57, -2)], 4.4, 4, 'gb')))
box(head, 0, 29.8, 6.8, 7.4, 3.6, 1, 'gi'); box(head, 0, 32.2, 7.2, 6, 1, .8, 'gb'); mirror(lambda s: zig(head, [(s * 4, 29, 6), (s * 6, 25, 7), (s * 3.4, 23, 7), (s * 4.6, 18, 8)], 3, 2.6, 'gb'))
zig(head, [(0, 42, 0), (-2, 47, -1), (2, 50, -1), (-1, 60, -4)], 6, 5, 'gb')
for s, n in ((1, 'l'), (-1, 'r')):
    up = bone('up' + n, body, s * 19, 27, 0)
    box(up, s * 23, 19, 0, 10, 12, 10, 'gv', rot=(0, 0, -s * 25), art='flow')
    fore = bone('fore' + n, up, s * 28, 19, 0)
    box(fore, s * 28, 6, 0, 10, 14, 10, 'gd', art='plates'); box(fore, s * 28, 5, 0, 12, 4, 12, 'gb'); box(fore, s * 28, -6, 0, 12, 11, 12, 'gv', art='plates'); [box(fore, s * 28 + (k - 1.5) * 3, -7, 5, 2.6, 6, 4, 'gb') for k in range(4)]

# ---------------- the thrown lance: a long shaft of bolts, a broad barbed head; it looks along z
R['lv'] = ramp('04282C 0A5A5C 12968E 1FD8C4 86F6E6 E8FFFA'); R['ld'] = ramp('021214 06282C 0A4448 10686A 189490'); R['lb'] = ramp('1FD8C4 7CF2E2 C8FFF4 F4FFFD FFFFFF')
model('lightning_lance')
b = bone('body', -1, 0, 0, 0)
box(b, 0, -1.6, -8, 3.2, 3.2, 40, 'ld', art='bands'); box(b, 0, -.8, -8, 1.4, 3.8, 38, 'lb'); [box(b, 0, -2.4, z, 4.8, 4.8, 2.4, 'lv') for z in (8, -4, -16, -27)]
mirror(lambda s: (zig(b, [(s * 1.6, 0, 26), (s * 5.4, 0, 16), (s * 3.8, 0, 14), (s * 8, 0, 4)], 4.4, 2, 'lv', thin=.5), zig(b, [(s * 1, 0, 28), (s * 3.4, 0, 18), (s * 2.6, 0, 14)], 2.4, 2.8, 'lb', thin=.6), zig(b, [(0, s * 1.4, 20), (0, s * 4.6, 13), (0, s * 3.4, 11), (0, s * 6.6, 5)], 2, 3, 'lb', thin=.5), zig(b, [(s * 1, 0, -24), (s * 4.6, 0, -30), (s * 3.4, 0, -32), (s * 6.4, 0, -40)], 3, 1.6, 'lv', thin=.5)))
box(b, 0, -2.6, 16, 5.6, 5.2, 9, 'lv', art='plates'); box(b, 0, -2, 24, 3.8, 4, 8, 'lb'); box(b, 0, -1.2, 30.6, 2, 2.4, 6, 'lb'); box(b, 0, -.5, 35, .9, 1, 4, 'lb')
finish(sys.argv[1], 'magic_kit_draft', 512)
