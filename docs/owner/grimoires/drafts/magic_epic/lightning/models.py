import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
ramp = lambda s: np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['teal'] = ramp('02161E 053A48 0A5E6E 128C9C 2CC4CC 8CF6F2'); R['deep'] = ramp('010A10 031A24 062E3A 0A4854 126C7A 2AA8B0'); R['hot'] = ramp('0E8C9C 24BCC6 56E4E6 9CF8F4 DCFFFC'); R['claw'] = ramp('04070B 0A1218 131F28 20323E 3C5A66 78A4AC')
R['storm'] = ramp('06041C 100C3A 1E1868 3028A4 4C44E0 8C90FF'); R['quill'] = ramp('241A90 3C36D0 5C58F4 8C94FF C0CAFF E8EEFF'); R['night'] = ramp('05040F 0C0A22 16133C 241F5C 3C3890'); R['gild'] = ramp('4A3A10 947A24 D8BC50 FFEEA0 FFFFE8')

def zig(b, pts, w, d, mat, art='flow', thin=.35):
    """a jagged blade that gets thinner: boxes from point to point"""
    n = len(pts) - 1
    for k, (p, q) in enumerate(zip(pts, pts[1:])):
        p, q = V(p), V(q); v = q - p; l = v.length; g = 1 - (1 - thin) * k / max(1, n - 1); e = v.to_track_quat('Y', 'Z').to_euler(); c = (p + q) / 2
        box(b, c.x, c.y - (l + w * .5) / 2, c.z, w * g, l + w * .5 * g, d * g, mat, rot=tuple(math.degrees(a) for a in e), art=art)

# ---------------- the war form of the fist fighter: single pieces, each drawn at its own limb (front +z, up +y)
model('lightning_fiend')
g = bone('glove', -1, 0, 0, 0)                                      # the arm points down; 0 = the knuckles
box(g, 0, 3, 0, 6, 6.5, 6, 'teal', art='plate'); box(g, 0, 8.4, 0, 7.2, 1.6, 7.2, 'hot', art='plate'); box(g, 0, -2, 0, 5.4, 5.4, 5.6, 'deep', art='plate'); box(g, 0, 10, 0, 5.4, 2.6, 5.4, 'deep')
for z in (-2, 0, 2): box(g, 0, -1, z, 6.4, 2.6, 1.5, 'hot')
for k, z in enumerate((-2.4, 0, 2.4)): zig(g, [(0, -2, z), (1.6, -6, z * 1.5), (-.2, -8.4, z * 1.7), (-1.6, -13 - (k == 1) * 2, z * 1.9)], 1.9, 1.5, 'claw', art='plates', thin=.4)
mirror(lambda s: zig(g, [(s * 3, 8, 0), (s * 5.4, 11, 0), (s * 4.6, 12.6, 0), (s * 7, 17, 0)], 2, 2.4, 'teal'))
o = bone('boot', -1, 0, 0, 0)                                       # 0 = the sole
box(o, 0, 0, .6, 5.4, 3.4, 7.4, 'deep', art='plate'); box(o, 0, 3, 0, 5.6, 5.4, 5.6, 'teal', art='plate'); box(o, 0, 7.6, 0, 6.6, 1.4, 6.6, 'hot', art='plate'); box(o, 0, .4, 4.6, 4.2, 2.6, 2.6, 'hot')
for x in (-1.7, 1.7): zig(o, [(x, 1.4, 5), (x, 1.2, 7.6), (x, .3, 9.6)], 1.5, 1.4, 'claw', thin=.5)
zig(o, [(0, 8, 3), (0, 11.4, 4.6), (0, 12.2, 3.4), (0, 16, 5)], 2.4, 2, 'teal'); mirror(lambda s: zig(o, [(s * 2.8, 4, -1.6), (s * 4, 6.4, -4.4), (s * 3.6, 7.4, -4), (s * 5, 11.6, -8)], 2, 1.6, 'teal'))
h = bone('shoulder', -1, 0, 0, 0)                                   # +x = away from the neck
box(h, 1, -1.6, 0, 7.4, 4, 7.6, 'teal', rot=(0, 0, -12), art='plate'); box(h, 2, -4.6, 0, 6.2, 3.4, 6.4, 'deep', rot=(0, 0, -6), art='plate'); box(h, .6, 1.8, 0, 6, 1.6, 6.4, 'hot', rot=(0, 0, -16))
for z, l in ((-2.6, .8), (0, 1.15), (2.6, .8)): zig(h, [(1.5, 1.8, z), (4 + 1 * l, 3 + 2.4 * l, z * 1.25), (4 + .4 * l, 4.4 + 2.8 * l, z * 1.3), (6 + 4 * l, 6 + 6.4 * l, z * 1.7)], 2.5, 2, 'teal', thin=.35)
c = bone('chest', -1, 0, 0, 0)                                      # 0 = the middle of the chest, half way between front and back
mirror(lambda s: (box(c, s * 2.3, -1.4, 2.5, 4.4, 5.6, 1.6, 'teal', rot=(0, 0, s * 8), art='plate'), box(c, s * 1.9, -5.4, 2.4, 3.2, 3.4, 1.3, 'deep', rot=(0, 0, s * 14)), box(c, s * 3.2, 3.6, 0, 3, 1.8, 6, 'hot'), box(c, s * 2.3, -3, -2.6, 4, 7.4, 1.4, 'deep', art='plate')))
zig(c, [(1.4, 5, 3.6), (-1, 1, 3.6), (1, .2, 3.6), (-1.2, -5.4, 3.6)], 1.7, .9, 'hot', thin=.4)
for k in range(4): zig(c, [(0, 3.4 - 2.6 * k, -3), (0, 5 - 2.6 * k, -5.4 - .5 * (1.5 - abs(k - 1.5)))], 1.8, 1.8, 'teal')
r = bone('brow', -1, 0, 0, 0)                                       # 0 = the middle of the head
box(r, 0, 1.4, 4.4, 8.8, 1.8, 1.2, 'teal', art='plate'); box(r, 0, 2.6, 4.8, 2.6, 3, 1.2, 'hot'); mirror(lambda s: (box(r, s * 4.4, .6, .2, 1.2, 2.6, 8.8, 'teal', art='plate'), box(r, s * 4.7, -2.4, 2.6, .9, 3.6, 2, 'deep'))); box(r, 0, 1.2, -4.3, 8.6, 2.4, 1.2, 'deep')
mirror(lambda s: zig(r, [(s * 2.6, 3, 3.8), (s * 4.8, 6, 3), (s * 4, 7.4, 2.8), (s * 7.4, 13.4, .6)], 2.5, 2, 'claw', thin=.3))          # two horns
for k, (x, y, z, l) in enumerate(((0, 4, 2, 7), (-3, 4, 0, 6.6), (3, 4, -.4, 7), (-1.4, 4, -1.6, 8.6), (1.6, 4, -3, 8))): zig(r, [(x, y - 1, z), (x * 1.3 + .8 * (-1) ** k, y + l * .45, z - 1.4), (x * 1.3 - .3 * (-1) ** k, y + l * .55, z - 1.8), (x * 1.9, y + l, z - 4.2)], 2.6, 2.4, 'teal' if k % 2 else 'deep', thin=.3)     # the hair stands up
d = bone('drum', -1, 0, 0, 0)                                       # one of the thunder drums behind the back, its skin looks along z
box(d, 0, -3.4, 0, 6.8, 6.8, 4, 'claw'); box(d, 0, -3.4, 0, 6.8, 6.8, 3.9, 'claw', rot=(0, 0, 45)); box(d, 0, -3.9, 0, 7.8, 7.8, 1.4, 'teal'); box(d, 0, -2.6, 0, 5.2, 5.2, 5, 'hot')
for z in (2.5, -2.5): zig(d, [(1.4, 2.4, z), (-1, -.2, z), (1, .2, z), (-1.4, -2.4, z)], 1.2, .5, 'deep', thin=.6)

# ---------------- the thunderbird
model('lightning_bird')
b = bone('body', -1, 0, 0, 0)
box(b, 0, -4, 0, 9, 8, 16, 'storm', art='down'); box(b, 0, -4.6, 5, 7.6, 8, 8, 'storm', art='down'); box(b, 0, -5, 1, 6, 2, 11, 'quill', art='down')
for k in range(4): zig(b, [(0, 3.4, 5 - 4 * k), (0, 6.6, 2.6 - 4 * k)], 1.8, 1.6, 'quill')
mirror(lambda s: [zig(b, [(s * 2.4, -4, -2), (s * 3, -7.4, -3.6), (s * 2.8, -9, -1.6)], 2, 2, 'gild')] + [zig(b, [(s * 2.8 + x, -8.6, -1.6), (s * 2.8 + x * 1.7, -10.4, 1.4), (s * 2.8 + x * 1.7, -12.4, 1.6)], 1.1, 1.1, 'gild', thin=.6) for x in (-1, 1)])
hd = bone('head', b, 0, 1, 9)
box(hd, 0, -1, 10.6, 5.6, 6, 6, 'storm', art='down'); box(hd, 0, -.4, 15, 6, 5.4, 6, 'storm', art='down'); box(hd, 0, 3.6, 16.4, 6.6, 1.4, 5.4, 'quill', rot=(14, 0, 0)); box(hd, 0, .4, 19.4, 3.4, 3, 4, 'gild'); box(hd, 0, -.6, 22.2, 2.2, 3.2, 2.6, 'gild', rot=(28, 0, 0)); box(hd, 0, -2.4, 23, 1.4, 2.4, 1.2, 'gild', rot=(8, 0, 0))
mirror(lambda s: (box(hd, s * 3.05, 2, 16.2, .5, 1.5, 2.2, 'gild'), zig(hd, [(s * 2, 4, 14), (s * 3, 6.8, 11), (s * 2.6, 7.4, 10.4), (s * 4, 11, 4.6)], 2, 1.8, 'quill')))
zig(hd, [(0, 4.4, 15), (0, 8.6, 12.2), (0, 8.4, 10.8), (0, 13, 5)], 2.2, 2, 'quill')
j = bone('jaw', hd, 0, .4, 17); box(j, 0, -1, 19, 2.8, 1.5, 4.6, 'gild')
for s, n in ((1, 'l'), (-1, 'r')):
    w = bone('wing' + n, b, s * 4, 1, 4)
    box(w, s * 10, 0, 4.4, 14, 3, 4.4, 'storm', art='down'); box(w, s * 9.6, .2, 7, 12.6, 1.8, 1.4, 'quill')
    for k in range(5): zig(w, [(s * (5 + 2.9 * k), 1.2, 3), (s * (5.6 + 3.1 * k), 1, -4), (s * (4.6 + 3.1 * k), 1, -5.4), (s * (6 + 3.4 * k), .4, -12.5 - 1.6 * k)], 3.2, 1, 'storm' if k % 2 else 'night', thin=.45)
    f = bone('tip' + n, w, s * 16.6, 1.4, 4.4)
    box(f, s * 21.4, .2, 4, 11, 2.4, 3.6, 'storm', rot=(0, s * -10, 0), art='down'); box(f, s * 21.4, .3, 6.2, 10, 1.5, 1.2, 'quill', rot=(0, s * -10, 0))
    for k in range(5):
        a = math.radians(8 + 15 * k); q = V((s * (18 + 1.9 * k), 1.2, 4 - .2 * k)); v = V((s * math.sin(a), 0, -math.cos(a))); u = V((s * math.cos(a), 0, math.sin(a))); l = 20 + 1.6 * k
        zig(f, [q, q + v * l * .42 + u * .8, q + v * l * .48 - u * 1.2, q + v * l], 3.1, 1, ('storm', 'night')[k % 2], thin=.35)
tl = bone('tail', b, 0, 0, -8)
for k, x in enumerate((-2, -1, 0, 1, 2)): zig(tl, [(x * 1.2, 0, -7), (x * 2.2 + .8, 0, -14), (x * 2.2 - .8, 0, -15.6), (x * 4, 0, -25 + abs(x) * -2.4)], 2.8, 1, 'night' if k % 2 else 'storm', thin=.4)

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
finish(sys.argv[1], 'magic_kit_draft', 512)
