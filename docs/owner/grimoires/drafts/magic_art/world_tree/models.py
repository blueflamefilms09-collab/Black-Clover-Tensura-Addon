import sys, math; sys.path.insert(0,'/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib; spell_lib.K = 1.8
ramp = lambda s: np.array([[int(h[i:i+2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['mud'] = ramp('57402C 7A6048 9C8262 BCA580 D8C49C EFE0BA')          # pale bark
R['moss'] = ramp('0B3A22 12602F 25883C 48B44A 84D85C CBF584')         # leaves, green into gold-green
R['sap'] = ramp('17804E 28B870 3CE08A 80F4B4 D8FFE8')
R['thornwood'] = ramp('22140C 3A2416 553620 6E4A2C 8C6640 B08C5C')
R['heart'] = ramp('9C7E54 BFA072 D9C090 EEDCAE FBF0C8 FFFBE6')
_paint = spell_lib.paint
def bark(f, light):
    if f['mat'] not in ('mud', 'thornwood'): return _paint(f, light)
    h, w = light.shape; g = seed(f['id']); y, x = np.mgrid[0:h, 0:w]
    a = grain(g, h, w, 22, 2.0); b = grain(g, h, w, 9, 3.0); v = .64 + (a - .5) * .30 + (b - .5) * .14 - .24 * (a < .26) + .10 * (x == 0) - .10 * (x == w - 1) - .16 * ((g.random((h, w)) < .025) | (np.roll(g.random((h, w)) < .012, 1, 1)))
    ramp = R[f['mat']]; return ramp[(np.clip(v + (light - .5) * .85, 0, .999) * len(ramp)).astype(int)]
spell_lib.paint = bark
R['berry'] = ramp('8E9A86 C4CEB8 E8EEDC FBFFF2 FFFFFF')

def seg(b, x, y, z, w, h, d, mat='mud', **k): box(b, x, y, z, w, h, d, mat, **k)

# a great root: five joints straight up, bent in the game
model('world_tree_root')
y = 0; p = -1
for i, (L, w) in enumerate(((14, 10), (13, 8.4), (12, 6.8), (11, 5.2), (10, 3.8))):
    p = bone('r%d' % i, p, 0, y, 0)
    seg(p, 0, y - 1, 0, w, L + 1.5, w * .9, rot=(0, i * 17, 0))
    seg(p, w * .38 * (1 if i % 2 else -1), y + L * .15, -w * .12, w * .5, L * .55, w * .55, rot=(0, 30, 8 if i % 2 else -8))
    seg(p, -w * .06 * (i % 2), y + L * .1, w * .47, max(1, w * .16), L * .8, 1, 'sap', rot=(0, i * 17, 3 if i % 2 else -3))
    if i < 4: seg(p, -w * .5 * (1 if i % 2 else -1), y + L * .55, w * .1, w * .34, w * .34, w * .34, rot=(0, 45, 45))
    y += L
seg(p, 0, y - 1, 0, 2.2, 6, 2.2, rot=(0, 45, 0))

# a braided trunk with buttress feet
model('world_tree_trunk'); b0 = bone('base', -1, 0, 0, 0); b1 = bone('top', b0, 0, 36, 0)
for k in range(3):
    for i in range(6):
        a = k * 2.094 + i * .73; q = 5.2 - i * .33; w = 8.6 - i * .55
        seg(b0 if i < 3 else b1, math.cos(a) * q, i * 12 - 1, math.sin(a) * q, w, 14, w, rot=(math.sin(a) * 7, -i * 30, -math.cos(a) * 7))
        if k == 0: seg(b0 if i < 3 else b1, math.cos(a) * (q + w * .46), i * 12 + 1, math.sin(a) * (q + w * .46), 1.3, 10, 1.3, 'sap', rot=(0, -i * 30, 0))
def turned(yaw, tilt): return tuple(math.degrees(v) for v in (Euler((0, yaw, 0)).to_matrix() @ Euler((0, 0, tilt)).to_matrix()).to_euler('XYZ'))
for k in range(5):
    a = k * math.pi * .4 + .3      # a root flange that runs down from the stem into the ground, and its toe
    box(b0, 11, 7, 0, 17, 7, 4.6, 'mud', rot=turned(a, -.55), at=(0, 10, 0))
    box(b0, 17, -1, 0, 8, 3.4, 3.4, 'mud', rot=turned(a + .16, -.06), at=(0, 0, 0))

# a crown of leaf blocks on pale boughs
model('world_tree_crown'); c = bone('c', -1, 0, 0, 0)
seg(c, 0, 3, 0, 21, 11, 21, 'moss')
for i in range(8):
    a = i * math.pi / 4 + .2; q = 15 if i % 2 else 17
    seg(c, math.cos(a) * q, 0 + (i % 3) * 2, math.sin(a) * q, 12, 8 + (i % 2) * 2, 12, 'moss', rot=(0, i * 23, 0))
seg(c, -3, 12, 2, 16, 7, 16, 'moss', rot=(0, 25, 0)); seg(c, 6, 14, -5, 9, 7, 9, 'moss', rot=(0, 50, 0))
for i in range(6):
    a = i * 1.05 + .8; seg(c, math.cos(a) * 20, -5 - (i % 3) * 3, math.sin(a) * 20, 4.5, 4.5, 4.5, 'moss', rot=(15, i * 40, 20))
for a, t in ((0, 1), (2.1, 1), (4.2, 1)):
    seg(c, math.cos(a) * 7, -6, math.sin(a) * 7, 4, 16, 4, rot=(math.sin(a) * 50, 0, -math.cos(a) * 50))

# mistletoe: a ball of paired leaves with white berries
model('world_tree_mistle'); c = bone('c', -1, 0, 0, 0)
seg(c, 0, -4, 0, 8, 8, 8, 'moss', rot=(0, 45, 0))
for i in range(8):
    u = 1 - 2 * (i + .5) / 8; a = i * 2.4; s = math.sqrt(1 - u * u); x, y, z = math.cos(a) * s, u, math.sin(a) * s
    e = V((x, y, z)); r = V((0, 1, 0)).rotation_difference(e).to_euler()
    for tw in (-24, 24):
        q = (V((0, 1, 0)).rotation_difference(e) @ Euler((0, 0, math.radians(tw))).to_quaternion()).to_euler()
        box(c, x * 4, y * 4 - 0, z * 4, 3.6, 8, 1.2, 'moss', rot=tuple(math.degrees(v) for v in q), at=(x * 4, y * 4, z * 4))
for i in range(7):
    u = 1 - 2 * (i + .5) / 7; a = i * 2.4 + 1.3; s = math.sqrt(1 - u * u)
    seg(c, math.cos(a) * s * 8, u * 8 - 1.7, math.sin(a) * s * 8, 3.4, 3.4, 3.4, 'berry', rot=(20, i * 40, 10))

# an ash frond: leaflets in pairs along a pale stalk, toward +z
model('world_tree_frond'); c = bone('f0', -1, 0, 0, 0); d = bone('f1', c, 0, 0, 18)
seg(c, 0, -1.5, 9, 3, 3, 19); seg(d, 0, -1, 27, 2, 2, 19)
for i in range(6):
    z = 6 + i * 5.6; b = c if z < 18 else d; L = 11 - i * .8
    for s in (1, -1):
        box(b, s * (L / 2 + .5), -.5 + (.4 if s > 0 else 0), z + 2.5, L, 1.2, 4.4, 'moss', rot=(8, -s * 34, s * 14), at=(s * .5, 0, z))
box(d, 0, -.6, 41, 4.4, 1.2, 10, 'moss')

# a dragon tree (Dracaena): a thick stem that forks and forks, a flat crown of blades like an umbrella
model('world_tree_dracaena'); c = bone('c', -1, 0, 0, 0)
seg(c, 0, -1, 0, 10, 14, 10, rot=(0, 20, 0)); seg(c, 0, 11, 0, 8, 10, 8, rot=(0, 45, 0)); seg(c, 0, 1, 5, 1.6, 15, 1.2, 'sap')
for k in range(4):
    a = k * math.pi / 2 + .5; x, z = math.cos(a), math.sin(a)
    box(c, x * 6, 17, z * 6, 5, 16, 5, 'mud', rot=(z * 36, 0, -x * 36), at=(x * 2, 20, z * 2))
    box(c, x * 11.5, 30, z * 11.5, 3.6, 10, 3.6, 'mud', rot=(z * 16, 0, -x * 16), at=(x * 11.5, 30, z * 11.5))
    seg(c, x * 14, 39, z * 14, 14, 5, 14, 'moss', rot=(z * 9, k * 33, -x * 9))
    a2 = a + math.pi / 4; seg(c, math.cos(a2) * 16, 37, math.sin(a2) * 16, 9, 4, 9, 'moss', rot=(math.sin(a2) * 14, k * 57, -math.cos(a2) * 14))
    for j in range(3):
        b = a + (j - 1) * .55; seg(c, math.cos(b) * (13 + 3 * (j == 1)), 43, math.sin(b) * (13 + 3 * (j == 1)), 2.4, 8, 2.4, 'moss', rot=(math.sin(b) * 34, 0, -math.cos(b) * 34))
seg(c, 0, 41, 0, 18, 6, 18, 'moss', rot=(0, 30, 0)); seg(c, 0, 46, 0, 8, 4, 8, 'moss')

# the wooden greatsword, point up
model('world_tree_blade'); c = bone('c', -1, 0, 0, 0)
seg(c, 0, -5, 0, 6, 6, 6, 'sap', rot=(0, 0, 45)); seg(c, 0, 0, 0, 3.6, 17, 3.6, 'thornwood', rot=(0, 30, 0)); seg(c, 0, 4, 0, 4.8, 1.8, 4.8, 'moss'); seg(c, 0, 10, 0, 4.8, 1.8, 4.8, 'moss')
seg(c, 0, 16, 0, 13, 6, 6)
for s in (1, -1):
    box(c, s * 11, 16, 0, 12, 4.4, 4, 'mud', rot=(0, 0, s * 20), at=(s * 5, 18, 0))
    box(c, s * 18.5, 22, 0, 4, 11, 3, 'mud', rot=(0, 0, s * 8), at=(s * 18.5, 22, 0))
    box(c, s * 19, 33, 0, 7, 9, 1.4, 'moss', rot=(0, 0, -s * 14), at=(s * 19, 33, 0))
seg(c, 0, 22, 0, 10, 46, 2.6, 'heart', art='plate'); seg(c, 0, 67, 0, 7.6, 7, 2.6, 'heart', art='plate'); seg(c, 0, 73, 0, 5, 5, 2.4, 'heart', art='plate'); seg(c, 0, 77, 0, 2.4, 5, 2.2, 'heart')
seg(c, 0, 22, 0, 2.4, 48, 3.6, 'sap')
for s in (1, -1): seg(c, s * 5.3, 23, 0, 1.3, 44, 3, 'sap')

# the sapling lance, toward +z
model('world_tree_lance'); c = bone('c', -1, 0, 0, 0)
seg(c, 0, -4, -8, 8, 8, 16); seg(c, 0, -3, 6, 6, 6, 14, rot=(0, 0, 25)); seg(c, 0, -2, 18, 4, 4, 12, rot=(0, 0, 45)); seg(c, 0, -1.2, 26, 2.4, 2.4, 8); seg(c, 0, -.6, 31, 1.2, 1.2, 5, 'sap')
for i in range(12):
    a = i * .9; q = 5.4 - i * .28; seg(c, math.cos(a) * q, math.sin(a) * q - 1.5, -14 + i * 3.4, 3, 3, 4.6, 'mud' if i % 3 else 'sap', rot=(0, 0, a * 57))
for k in range(4):
    a = k * math.pi / 2 + .6; x, y = math.cos(a), math.sin(a)
    box(c, x * 10, y * 10 - .7, -15, 14, 1.4, 6, 'moss', rot=(0, -28, math.degrees(a)), at=(x * 3, y * 3, -8))
    box(c, x * 7, y * 7 - .6, -22, 10, 1.2, 4, 'moss', rot=(0, -40, math.degrees(a) + 40), at=(x * 2, y * 2, -16))
seg(c, 0, -3, -20, 6, 6, 8, rot=(0, 0, 45))

# a thorn of Mistilteinn with its berries, toward +z
model('world_tree_thorn'); c = bone('c', -1, 0, 0, 0)
seg(c, 0, -2.6, -5, 5.2, 5.2, 11, 'thornwood', rot=(0, 0, 20)); seg(c, 0, -1.7, 4, 3.4, 3.4, 9, 'thornwood', rot=(0, 0, 45)); seg(c, 0, -.8, 11, 1.6, 1.6, 6, 'thornwood'); seg(c, 0, -.5, 15, 1, 1, 4, 'sap')
for k in range(4):
    a = k * math.pi / 2 + .5; x, y = math.cos(a), math.sin(a)
    box(c, x * 4, y * 4 - .7, -1, 1.4, 1.4, 10, 'thornwood', rot=(y * 32, -x * 32, 0), at=(x * 2, y * 2, 3))
    box(c, x * 4, y * 4 - .7, -9, 1.2, 1.2, 8, 'thornwood', rot=(y * 46, -x * 46, 0), at=(x * 2, y * 2, -6))
for s in (1, -1):
    seg(c, s * 3.2, -3.8 if s > 0 else .8, -7, 4, 4, 4, 'berry', rot=(0, 30, 30))

# the seed
model('world_tree_seed'); c = bone('c', -1, 0, 0, 0)
seg(c, 0, -6, 0, 12, 12, 13); seg(c, 0, -4.5, 8, 9, 9, 4); seg(c, 0, -3, 11, 6, 6, 3); seg(c, 0, -1.2, 13.5, 2.4, 2.4, 3, 'sap')
seg(c, 0, -5, -8, 10, 10, 4); seg(c, 0, -1.2, -12, 2.4, 2.4, 5)
for k in range(4):
    a = k * math.pi / 2 + .78; seg(c, math.cos(a) * 6.4, math.sin(a) * 6.4 - .7, 1, 1.4, 1.4, 12, 'sap', rot=(0, 0, 45))
for s in (1, -1): box(c, s * 7, 0, -15, 11, 1.2, 6, 'moss', rot=(0, -s * 30, s * 25), at=(s * 1, 0, -14))

# a great bough along +x with its leaf blocks: the sweep
model('world_tree_bough'); b0 = bone('b0', -1, 0, 0, 0); b1 = bone('b1', b0, 18, 0, 0); b2 = bone('b2', b1, 36, 0, 0)
for bn, x, w in ((b0, 9, 10.5), (b1, 27, 8.2), (b2, 44, 6)):
    seg(bn, x, -w / 2, 0, 19, w, w, rot=(20, 0, 0)); seg(bn, x, w / 2 - .4, 0, 14, 1.2, 1.2, 'sap')
    box(bn, x + 3, -1.5, 6, 3, 3, 13, 'mud', rot=(0, 35, 0), at=(x, 0, 0))
    seg(bn, x + 10, -2, 11, 8, 6, 8, 'moss', rot=(0, 30, 0)); box(bn, x - 2, -1, -5, 2.4, 2.4, 10, 'mud', rot=(0, 40, 0), at=(x, 0, 0)); seg(bn, x - 8, -2, -10, 6, 5, 6, 'moss', rot=(10, 55, 0))
seg(b2, 56, -5, 0, 13, 10, 13, 'moss', rot=(0, 25, 0)); seg(b2, 62, -2, 5, 8, 7, 8, 'moss', rot=(0, 55, 0)); seg(b2, 50, 2, -3, 8, 6, 8, 'moss', rot=(0, 10, 0))

finish(sys.argv[1], 'magic_kit_draft', 512)
