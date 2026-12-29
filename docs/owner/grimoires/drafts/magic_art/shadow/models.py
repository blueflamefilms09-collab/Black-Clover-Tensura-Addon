"""Blocky shadow beasts, devil heads, clones, wings, shields and the tomb of the Shadow drawings, built and baked in Blender through spell_lib. Run: python -W ignore models.py out
Black bodies get a violet line along their upper edges; front +z, up +y."""
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
import spell_lib
from spell_lib import *
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['shade'] = ramp('040207 08050E 0D0916 141020 1F1831 2E2449')
R['shstone'] = ramp('0A0812 141020 201A30 2E2644 40365C')
R['shfeather'] = ramp('05030A 0C0814 161024 241C3A 342A54')
R['ember'] = ramp('C2500A F07A12 FF9E22 FFC23C FFE480')
R['mask'] = ramp('7A2E06 A8460A D0620E EE8418 FFA834')
R['red'] = ramp('4A0610 7C0C16 B4161C E02C26 FF5A40')
R['beak'] = ramp('6E4A10 A8761A D8A428 F6CC48 FFE684')
R['eyew'] = ramp('B89CFF D8C8FF F0E8FF FFFFFF')
R['rune'] = ramp('6A4CC0 8E6CF0 B496FF DCC8FF')
base_paint = spell_lib.paint
def paint(f, light):
    out = base_paint(f, light)
    m = f['mat']
    if m in ('shade', 'shstone', 'shfeather') and f['side'] != 'bottom':
        h, w = light.shape
        if h > 2 and w > 2:
            rim = np.array([104, 78, 176] if m != 'shstone' else [120, 100, 170], float)
            out[0, :] = out[0, :] * .35 + rim * .65
            if f['side'] == 'top': out[-1, :] = out[-1, :] * .5 + rim * .5; out[:, 0] = out[:, 0] * .5 + rim * .5; out[:, -1] = out[:, -1] * .5 + rim * .5
            else: out[1:, 0] = out[1:, 0] * .8 + rim * .2
    return out
spell_lib.paint = paint
K = 'shade'
def eye(b, x, y, z, w, h, mat='ember'): box(b, x, y, z, w, h, .6, mat)
def horn(b, s, x, y, z, segs, mat=K):
    """a curved horn: (length, width, degrees outward)"""
    p = V((x, y, z))
    for l, w, a in segs:
        box(b, p.x, p.y - .3, p.z, w, l + .6, w, mat, rot=(0, 0, -s * a), at=tuple(p)); p = p + Euler((0, 0, math.radians(-s * a))).to_matrix() @ V((0, l, 0))

# ---- the hound of the Canis pack: lean, ragged, orange eyes
model('shadow_hound'); r = bone('root', -1, 0, 0, 0); hd = bone('head', r, 0, 12, 7); jw = bone('jaw', hd, 0, 11.5, 12)
box(r, 0, 8, -2, 7, 7, 14, K); box(r, 0, 7, 4, 9, 10, 7, K)
for z, h in ((5, 3.4), (2, 2.6), (-1, 3), (-4, 2.2), (-7, 2.6)): box(r, 0, 15.5 if z > 1 else 14.5, z, 1.6, h, 2.2, K, rot=(-35, 0, 0))
box(hd, 0, 11, 10.5, 8, 8, 6, K); box(hd, 0, 11.5, 15.5, 4.4, 4, 5, K); box(hd, 0, 14.6, 18, 2, 1.4, 1.2, 'shstone')
for s in (1, -1):
    box(hd, s * 2.8, 18.6, 9.4, 2.2, 3.4, 1.6, K, rot=(-10, 0, -s * 8)); box(hd, s * 3.0, 21.6, 9.0, 1.2, 2.2, 1.2, K, rot=(-12, 0, -s * 10))
    eye(hd, s * 2.2, 15.4, 13.8, 2.6, 1.4)
    box(hd, s * 1.6, 10.4, 17.2, .7, 1.4, .7, 'fang')
box(jw, 0, 9.6, 14.8, 3.6, 1.6, 6, K); box(jw, 0, 11.2, 16.8, 2.6, .8, .7, 'fang')
for i, (x, z) in enumerate(((3.2, 5), (-3.2, 5), (3.0, -7), (-3.0, -7))):
    g = bone('leg%d' % i, r, x, 9, z); box(g, x, 4, z, 2.8, 6, 3, K); box(g, x, 0, z + .3, 2.2, 4.4, 2.2, K); box(g, x, 0, z + 1.4, 2.8, 1.4, 3.4, K)
t = bone('tail', r, 0, 13, -8); box(t, 0, 12, -11, 2.6, 2.6, 6.5, K); box(t, 0, 12.6, -16, 1.8, 1.8, 5, K)

# ---- the four devils: a neck that stands out of the shadow, the head with its mask, a jaw
def bust(name):
    model(name); r = bone('root', -1, 0, 0, 0); hd = bone('head', r, 0, 13, 0); jw = bone('jaw', hd, 0, 16, 4)
    box(r, 0, 0, -1, 24, 5, 12, K); box(r, 0, 4, -1, 17, 5, 10, K); box(r, 0, 8, -1, 11, 7, 9, K)
    for s in (1, -1): box(r, s * 12, 0, 0, 4, 9, 6, K, rot=(0, 0, -s * 14)); box(r, s * 9, 6, -2, 3, 6, 4, K, rot=(0, 0, -s * 24))
    return r, hd, jw
# Gimodelo: black, long black horns, an orange dog mask
r, hd, jw = bust('shadow_gimodelo')
box(hd, 0, 14, 0, 15, 13, 11, K)
box(hd, 0, 17, 5.9, 12.4, 9, 1.2, 'mask', art='plate'); box(hd, 0, 16.5, 8.6, 7, 5.5, 5, 'mask', art='plate'); box(hd, 0, 20.5, 11.4, 3, 1.8, 1.2, K)
for s in (1, -1):
    box(hd, s * 3.6, 22, 6.6, 3.8, 2.6, .6, K, rot=(0, 0, s * 16)); eye(hd, s * 3.4, 22.6, 7.0, 2.0, 1.2, 'beak')
    box(hd, s * 6.6, 25, 3, 3.4, 6, 2.4, 'mask', rot=(0, 0, -s * 20)); box(hd, s * 7.8, 30, 3, 1.8, 3, 1.6, 'mask', rot=(0, 0, -s * 24))
    box(hd, s * 7.8, 19, 1.5, .9, 5, 8, 'mask'); box(hd, s * 7.9, 17, -1, .9, 2, 5, 'mask')
    horn(hd, s, s * 5, 26, -2, ((5, 3.6, 48), (5, 2.8, 22), (5, 2.0, -4), (3.5, 1.2, -26)))
    box(hd, s * 2.6, 15.4, 10.2, .9, 1.8, .9, 'fang')
box(jw, 0, 13.6, 7, 7.4, 1.8, 8, K); box(jw, 0, 15.2, 10.4, 5, 1, .8, 'fang')
# Walgner: a red rooster mask, comb, beak and wattle
r, hd, jw = bust('shadow_walgner')
box(hd, 0, 14, 0, 11, 12, 10, K)
box(hd, 0, 16, 5.4, 11, 9, 1.2, 'red', art='plate'); box(hd, 0, 18.6, 8.2, 4, 3, 5, 'beak', art='plate'); box(hd, 0, 18.9, 11.4, 2.4, 2.2, 2.6, 'beak', rot=(14, 0, 0))
for z, h, y in ((4, 5.5, 25.6), (1.4, 9, 26), (-1.6, 11, 25.4), (-4.4, 8, 24.6), (-6.4, 5, 22)): box(hd, 0, y, z, 3.4, h, 2.9, 'red', rot=(-14, 0, 0))
for s in (1, -1):
    box(hd, s * 3.4, 22, 6.2, 3.2, 2.8, .7, 'beak'); box(hd, s * 3.4, 22.6, 6.6, 1.3, 1.6, .6, K)
    box(hd, s * 1.6, 11, 6.4, 2.4, 5.6, 2, 'red', rot=(0, 0, s * 8))
    for k in range(3): box(hd, s * (6.2 + k * .9), 17 - k * 2.6, -1 - k, 2, 6, 3, 'shfeather', rot=(0, 0, s * (24 + 8 * k)))
box(jw, 0, 16.4, 7.8, 3.6, 2, 5, 'beak')
# Plumede: a cat, tall ears, slit eyes, whiskers
r, hd, jw = bust('shadow_plumede')
box(hd, 0, 14, 0, 16, 12, 10, K); box(hd, 0, 15, 5.6, 7, 4.6, 2, K); box(hd, 0, 18.4, 7, 2.2, 1.4, 1, 'rune')
for s in (1, -1):
    box(hd, s * 5.4, 26, 0, 5, 3.4, 3, K, rot=(0, 0, -s * 8)); box(hd, s * 6, 29, 0, 3.4, 3, 2.6, K, rot=(0, 0, -s * 10)); box(hd, s * 6.5, 31.6, 0, 1.6, 2.4, 2, K)
    box(hd, s * 5.4, 26.4, 1.6, 2.4, 3, .6, 'rune')
    box(hd, s * 4.3, 20.4, 5.4, 4.6, 3.4, .7, 'beak', rot=(0, 0, s * 14)); box(hd, s * 4.3, 20.6, 5.9, .9, 3, .5, K)
    for k in range(2): box(hd, s * 8.6, 16.4 + k * 1.8, 5.6, 8, .5, .5, 'eyew', rot=(0, 0, s * (k * 14 - 8)))
    box(hd, s * 9, 14, 0, 3, 6, 7, K, rot=(0, 0, s * 30))
    box(hd, s * 1.8, 13.6, 6.4, .8, 1.8, .8, 'fang')
box(jw, 0, 12.6, 5, 6.4, 1.6, 4, K)
# Slotos: a horse, long face, a torn mane
r, hd, jw = bust('shadow_slotos')
box(hd, 0, 14, 0, 9, 14, 9, K); box(hd, 0, 21, 3.4, 10, 9, 8, K); box(hd, 0, 19, 9.5, 7, 8, 6, K); box(hd, 0, 17.4, 13.5, 7.6, 7, 4, K)
box(hd, 0, 24, 8, 2.4, 6.2, .8, 'eyew', rot=(48, 0, 0))
for s in (1, -1):
    box(hd, s * 3.4, 30, 1, 2.4, 4.4, 2, K, rot=(-8, 0, -s * 10))
    eye(hd, s * 3.4, 26.4, 7.4, 2.4, 1.8, 'eyew'); box(hd, s * 2.1, 19.6, 15.6, 1.4, 1.8, .6, 'rune')
for k in range(7): box(hd, 0, 30 - k * 3.1, -3.6 - min(k, 3) * .7, 2.4, 5.2, 4.6, 'shfeather', rot=(-28 - 4 * k, 0, 0))
box(jw, 0, 15.4, 10, 5.6, 2.2, 9, K)

# ---- a shadow of a person: player proportions, white eyes
model('shadow_man'); r = bone('root', -1, 0, 0, 0)
hd = bone('head', r, 0, 24, 0); ar = bone('armR', r, -6, 22, 0); al = bone('armL', r, 6, 22, 0); lr = bone('legR', r, -2, 12, 0); ll = bone('legL', r, 2, 12, 0)
box(r, 0, 12, 0, 8, 12, 4, K); box(hd, 0, 24, 0, 8, 8, 8, K)
for s in (1, -1): eye(hd, s * 2, 27.4, 4.1, 2, 1.2, 'eyew')
for k, (x, h) in enumerate(((-3, 2.4), (-1, 3.4), (1.4, 2.2), (3.2, 2.8))): box(hd, x, 31.5, (-1) ** k, 1.8, h, 1.8, K, rot=(-14, 0, -x * 7))
box(ar, -6, 12, 0, 4, 12, 4, K); box(al, 6, 12, 0, 4, 12, 4, K); box(lr, -2, 0, 0, 3.9, 12, 4, K); box(ll, 2, 0, 0, 3.9, 12, 4, K)
for s in (1, -1): box(r, s * 2.4, 6, -2.4, 3.6, 8, .8, 'shfeather', rot=(14, 0, -s * 8))
box(r, 0, 22, -.2, 9, 2.6, 5, 'shfeather')

# ---- Walgner's wings: stepped black feathers, a joint at the shoulder and one at the wrist
model('shadow_wings'); r = bone('root', -1, 0, 0, 0)
for s, n in ((1, 'R'), (-1, 'L')):
    a = bone('wing' + n, r, s * 2, 0, 0); b = bone('tip' + n, a, s * 17, 7, 0)
    box(a, s * 9.5, 1.6, 0, 17, 4, 2.6, K, rot=(0, 0, s * 20))
    for k in range(6):
        x = 4 + k * 2.6; y = -.5 + k * 1.0; l = 9 + k * 1.7
        box(a, s * x, y - l + 2, -.3 - (k % 2) * .35, 2.9, l, 1, 'shfeather', rot=(0, 0, s * (6 + k * 4)), at=(s * x, y + 2, 0))
    box(b, s * 24, 7.4, 0, 14, 3, 2.2, K, rot=(0, 0, -s * 6))
    for k in range(7):
        x = 17 + k * 2.3; y = 8 - k * .2; l = 18 - abs(k - 2) * .8 - k * .9
        box(b, s * x, y - l + 2, -.3 - (k % 2) * .35, 2.6, l, .9, 'shfeather', rot=(0, 0, s * (24 + k * 9)), at=(s * x, y + 2, 0))

# ---- Slotos' guard of the arm: a tall shield of shadow with a horse shoe
model('shadow_shield'); r = bone('root', -1, 0, 0, 0)
box(r, 0, 2, 0, 12, 14, 2.4, K, art='plate'); box(r, 0, 16, 0, 10, 2.4, 2.2, K); box(r, 0, 18.4, 0, 6, 2, 2, K); box(r, 0, -1, 0, 8, 3, 2.2, K); box(r, 0, -3.6, 0, 4, 2.6, 2, K)
for s in (1, -1):
    box(r, s * 6.8, 6, 0, 2, 12, 3.2, 'shstone')
    for z in (1.5, -1.5): box(r, s * 3, 6, z, 1.6, 8, .7, 'rune')
for z in (1.5, -1.5): box(r, 0, 13, z, 7.6, 1.6, .7, 'rune')

# ---- the Monument of Atonement: a stepped black stele with a pale mark
model('shadow_tomb'); r = bone('root', -1, 0, 0, 0)
box(r, 0, 0, 0, 24, 3, 14, 'shstone', art='plate'); box(r, 0, 3, 0, 19, 2.6, 10, 'shstone')
box(r, 0, 5.6, 0, 14, 22, 5, 'shstone', art='plate'); box(r, 0, 27.6, 0, 17, 2.6, 6.4, 'shstone'); box(r, 0, 30.2, 0, 11, 3.4, 5, 'shstone'); box(r, 0, 33.6, 0, 6, 2.6, 4, 'shstone'); box(r, 0, 36.2, 0, 2.6, 2.4, 2.6, K)
for s in (1, -1):
    box(r, s * 8.6, 5.6, 0, 2.6, 15, 3.6, K, art='plate'); box(r, s * 8.6, 20.6, 0, 1.4, 3.4, 2, K)
    z = s * 2.7
    box(r, 0, 10, z, 1.8, 15, .5, 'rune'); box(r, 0, 19.4, z, 8, 1.8, .5, 'rune'); box(r, 0, 8.6, z, 5, 1, .5, 'rune')
    for q in (1, -1): box(r, q * 4.6, 23, z, 1.4, 1.4, .5, 'rune')

finish(sys.argv[1], 'magic_kit_draft', 512)
