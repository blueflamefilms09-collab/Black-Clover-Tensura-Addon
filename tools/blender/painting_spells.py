"""The figures of Rill-style Painting Magic: war god, cloud god, earth fist, sword of light. Minecraft-like boxes, built, lit and baked in Blender (bpy), then coloured pixel by pixel in small ramps.
Run: python tools/blender/painting_spells.py <out folder> [two]     (two: the second sheet, magic_kit_painting_two.png: lindworm, vouivre, earth giant, mud riders and their wave, sirens, hall and shield-maidens)
Units: 1 = K pixels of the texture (at the size they are drawn that is Minecraft's own 16 pixels a block). Front +z, up +y. Writes <model>.txt ("b name parent px py pz" = a joint, "q joint" + 4 corners x y z u v) and magic_kit_painting.png.
Own designs after the idea of each spell; no picture of the show is used or copied."""
import bpy, sys, math, zlib
import numpy as np
from mathutils import Vector as V, Euler, Matrix
SIZE, K = 1024, 2
OUT = sys.argv[1]; TWO = sys.argv[2:3] == ['two']
R = {k: np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in c.split()], float) for k, c in {
    'gold': '4A2A08 8A5510 C98A1C F0BC34 FFE070 FFF9C8', 'fur': '7A6A58 B5A58A DDD0B2 F4ECD6 FFFFFF', 'hair': '6E7486 A3A9BA D0D5E0 EEF1F6 FFFFFF',
    'skin': '5A2A1C 8E4E30 BE7A4C E2A673 F7CD9E', 'cape': '0E1638 182A60 234490 3568C0 5C98E6', 'leather': '2A160E 4A2A18 6E4426 946238 BC8A54',
    'pelt': 'A08C5C CDBB8C E8DCB6 F7F0D8 FFFDF2 FFFFFF', 'petal': '0E5A8C 1E8CC8 38C0EC 8CE6FF E8FCFF', 'marble': '2E3850 566580 8896AE B8C4D4 DDE5EE F6F9FC FFFFFF', 'cloth': '34435F 6A7C9C A2B2CA D2DCE9 F0F5FA FFFFFF', 'mud': '24120A 43240F 663A1B 8C552B B17843 DAA670',
    'moss': '10281A 1B4426 2C6832 4A9040 86C65A', 'rock': '26262C 42424A 64646C 8A8A90 B4B4B6', 'cloud': '7488B0 A3B5D2 CFDCED F0F6FC FFFFFF', 'light': 'E8A82C FFD768 FFF0B0 FFFCEA FFFFFF',
    'scale': '0A1712 16301F 275036 3F7549 68A062 A6D08C', 'belly': '56563F 88876A B6B58F DAD9B8 F3F2DA', 'fang': 'B8AE90 E6DEC4 FFFCEE FFFFFF', 'pale': '4C465E 7E7894 B0AAC2 D8D4E4 F2F0F8 FFFFFF', 'plum': '1C0E26 361A46 582C6C 804A9A AE7CC4', 'sea': '1466B0 1E92DC 40BCF4 7CDEFF B8F4FF F0FFFF',
    'plaster': '8E7E66 BCAA88 DECFAA F2E8CA FCF8E6 FFFFFF', 'roof': '12402E 1E6244 2F885A 4CAE70 8AD890', 'timber': '3A2212 603A1C 8A5A2C B8844A DCB278', 'pane': '7A1C2C B8323C E85C50 FF9C78 FFE0B0', 'robe': '2A3C78 4460A8 7090D0 A8C2EC DCE8FC FFFFFF', 'tan': '6E3A22 A4623A D29566 F0BE90 FFE0BC'}.items()}
B, F = [], []           # joints, faces
MODEL = None
def bone(name, parent, x, y, z): B.append((MODEL, name, parent, V((x, y, z)))); return len(B) - 1
def seed(*a): return np.random.default_rng(zlib.crc32(repr(a).encode()))
SIDES = {'front': ((0, 0, 1), (1, 0, 0), (0, 1, 0)), 'back': ((0, 0, -1), (-1, 0, 0), (0, 1, 0)), 'right': ((1, 0, 0), (0, 0, -1), (0, 1, 0)), 'left': ((-1, 0, 0), (0, 0, 1), (0, 1, 0)), 'top': ((0, 1, 0), (1, 0, 0), (0, 0, -1)), 'bottom': ((0, -1, 0), (1, 0, 0), (0, 0, 1))}
def box(b, x, y, z, w, h, d, mat, rot=(0, 0, 0), at=None, art=None):
    """a box standing at x (middle), y (its foot), z (middle); rot in degrees round `at` (its own middle if left out)"""
    c = V((x, y + h / 2, z)); m = Euler([math.radians(r) for r in rot]).to_matrix(); at = V(at) if at else c; half = V((w / 2, h / 2, d / 2))
    for side, (n, r, u) in SIDES.items():
        n, r, u = V(n), V(r), V(u); a, bb, e = (abs(sum(p * q for p, q in zip(k, half))) for k in (r, u, n))
        F.append(dict(model=MODEL, bone=b, side=side, mat=mat, art=art, size=(max(1, round(2 * a * K)), max(1, round(2 * bb * K))), n=m @ n, rot=rot,
                      p=[at + m @ (c - at + n * e + r * a * i + u * bb * j) for i, j in ((-1, -1), (1, -1), (1, 1), (-1, 1))], box=(c, half, m, at), y0=y, x0=x, id=len(F)))
def mirror(f):
    for s in (1, -1): f(s)
def quad(b, p, mat, size): p = [V(q) for q in p]; F.append(dict(model=MODEL, bone=b, side='front', mat=mat, art=None, size=size, n=(p[1] - p[0]).cross(p[3] - p[0]).normalized(), rot=(0, 0, 0), p=p, box=None, y0=p[0].y, x0=p[0].x, id=len(F)))

def lock(b, x, y, z, a, l, w, d, mat='hair', lean=0, curl=16, n=3):
    """a lock of hair that tapers and curls: rooted at x, y, z, `a` degrees from upright round z"""
    p = V((x, y, z)); t = 0
    for k in range(n):
        q = (.46, .36, .30)[k] * l; t = a + curl * k; box(b, p.x, p.y - .4, p.z, w * (1, .78, .5)[k], q + .8, d * (1, .85, .6)[k], mat, rot=(lean, 0, t), at=tuple(p)); p = p + Euler((math.radians(lean), 0, math.radians(t))).to_matrix() @ V((0, q * .92, 0))
def tufts(b, y, rx, rz, l, n, mat, tilt=14, front=True):
    """a ring of fur ends hanging from y"""
    for k in range(n):
        a = 2 * math.pi * (k + .5) / n; c, q = math.cos(a), math.sin(a); r = 1 / max(abs(c) / rx, abs(q) / rz); x, z = c * r, q * r
        if not front and q > .5: continue
        box(b, x, y - l * (.8 + .4 * (k * 7 % 5) / 4), z, 5.6, l, 5.2, mat, rot=(-tilt * q, 0, tilt * c), at=(x, y, z))

# ---------------------------------------------------------------- the war god
def wargod():
    global MODEL; MODEL = 'wargod'
    root = bone('body', -1, 0, 30, 0); legs = bone('legs', root, 0, 30, 0)
    for s in (1, -1):
        x = s * 9; box(legs, x, 0, 1.6, 10, 3.6, 14, 'leather', art='boot'); box(legs, x, 0, 7.4, 10.8, 4.4, 4, 'gold', art='plate'); box(legs, x, 3, 0, 8.6, 10, 8.6, 'gold', art='bands'); box(legs, x, 4, 4.4, 5, 8, 1.6, 'gold', art='plate')
        box(legs, x, 10, 0, 11, 4.6, 11, 'pelt'); tufts2 = [box(legs, x + dx, 7.2, dz, 3.6, 4.4, 3.6, 'pelt', rot=(-dz * 2.4, 0, dx * 2.4)) for dx, dz in ((-4, 4.6), (0, 5.4), (4, 4.6), (s * 5.4, 0), (-3, -5), (3, -5))]
        box(legs, x, 14, 0, 8.6, 9, 9, 'leather', art='boot'); box(legs, x, 14.4, 4.4, 6, 5.4, 2, 'gold', art='gem')
    for k, (y, w, d) in enumerate(((13.6, 38, 21), (18, 35, 20), (22.4, 32, 19), (26.8, 29, 18))): box(legs, 0, y, 1.6 - k * .4, w, 5, d, 'gold', art='quilt')
    box(legs, 0, 11.4, 1.6, 39.4, 3.4, 22, 'pelt'); tufts(legs, 12.8, 19, 11.4, 4.6, 18, 'pelt')
    box(legs, 0, 9.6, 13.2, 9, 19.6, 1.8, 'pelt', art='tabard', rot=(-9, 0, 0), at=(0, 29, 11)); mirror(lambda s: box(legs, s * 12, 17, 11.8, 5, 12, 1.6, 'gold', art='plate', rot=(-9, 0, s * 5), at=(s * 11, 29, 10)))
    box(root, 0, 30.6, 0, 28, 5.4, 18, 'leather', art='belt'); box(root, 0, 35.4, 0, 25.6, 1.8, 16, 'gold', art='bands'); box(root, 0, 29.4, 8.8, 9.4, 7.8, 2.6, 'gold', art='gem')
    mirror(lambda s: (box(root, s * 7.6, 30.6, 9, 5, 5.4, 1.8, 'gold', art='gem'), box(root, s * 12.6, 30.8, 8.2, 3.6, 5, 2, 'gold', art='plate')))
    box(root, 0, 37, 0, 23.4, 7.6, 14.4, 'gold', art='quilt'); box(root, 0, 44, 0, 29, 9.4, 17, 'gold', art='quilt')
    mirror(lambda s: (box(root, s * 7.4, 43.6, 7.8, 12.6, 9, 3, 'gold', art='plate', rot=(-3, s * 8, 0)), box(root, s * 6, 38, 6.8, 6, 5.4, 1.6, 'gold', art='plate', rot=(0, s * 5, s * -8))))
    box(root, 0, 45, 9, 6, 6, 2.4, 'gold', art='gem', rot=(0, 0, 45)); box(root, 0, 39.4, 8, 4.4, 4.4, 2, 'gold', art='gem', rot=(0, 0, 45)); box(root, 0, 36, 7.6, 2, 9, 1.4, 'gold')
    box(root, 0, 52, -1, 33, 4.6, 20, 'pelt'); tufts(root, 53.4, 17, 10, 7, 16, 'pelt', 24, False)
    mirror(lambda s: box(root, s * 12, 54, -1, 11, 4.6, 17, 'pelt', rot=(0, 0, s * -13)))
    # the mantle of white fur: three lengths that swing one under the other
    c1 = bone('cape1', root, 0, 54, -9.6); box(c1, 0, 40, -10.6, 37, 14.6, 2.6, 'pelt', art='mantle'); mirror(lambda s: box(c1, s * 18.6, 40, -10, 4.4, 14.6, 5, 'pelt'))
    c2 = bone('cape2', c1, 0, 40, -10.6); box(c2, 0, 24, -10.6, 43, 16.6, 2.6, 'pelt', art='mantle'); mirror(lambda s: box(c2, s * 21.6, 24, -10, 4.8, 16.6, 5.4, 'pelt'))
    c3 = bone('cape3', c2, 0, 24, -10.6); box(c3, 0, 7, -10.6, 49, 17.6, 2.6, 'pelt', art='mantle'); mirror(lambda s: box(c3, s * 24.6, 7, -10, 5.2, 17.6, 5.8, 'pelt'))
    for k in range(11): box(c3, -25 + k * 5, 2.6 + (k * 3 % 4) * .8, -10.4, 5.4, 6.4, 4.4, 'pelt', rot=(0, 0, (k - 5) * 2.2))
    head = bone('head', root, 0, 55, 0)
    box(head, 0, 55, 0, 13, 13, 13, 'skin', art='face'); box(head, 0, 64, 0, 15.4, 4, 15.4, 'gold', art='plate'); box(head, 0, 67.6, 0, 13.4, 2.6, 13.6, 'gold', art='plate'); box(head, 0, 69.8, 0, 9.6, 1.8, 10.4, 'gold', art='plate'); box(head, 0, 62.8, 0, 16.4, 2, 16.4, 'gold', art='bands')
    mirror(lambda s: (box(head, s * 4.2, 62, 7.9, 8, 2.6, 2.2, 'gold', art='plate', rot=(0, 0, s * 13)), box(head, s * 7.5, 55.6, 2.6, 2, 8.6, 7, 'gold', art='plate', rot=(0, 0, s * 4)), box(head, s * 7.9, 57, 3, 1.6, 3.4, 3.4, 'gold', art='gem')))
    box(head, 0, 57.8, 7.6, 2.4, 6.4, 2.2, 'gold', art='plate'); box(head, 0, 65, 8, 4.8, 4.8, 1.8, 'gold', art='gem', rot=(0, 0, 45)); box(head, 0, 66.4, -.6, 2.2, 6, 17, 'gold', art='bands')
    mirror(lambda s: lock(head, s * .6, 57.6, 7.6, s * -112, 10, 3.6, 3, curl=s * -20, n=2))
    box(head, 0, 50.6, 5.4, 14.4, 7, 5.6, 'hair')
    for k, (x, y, l, a) in enumerate(((0, 53, 25, 180), (-3.9, 53, 21, 177), (3.9, 53, 20, 183), (-6.8, 55, 15, 172), (6.8, 55, 15, 188))): lock(head, x, y, 9 - 1.1 * (k > 0) - 1.1 * (k > 2), a, l, 4.6 - .5 * (k > 2), 4.4, lean=-5, curl=(6, -9, 9, -13, 13)[k])
    box(head, 0, 50, -7, 16.6, 14, 5, 'hair')
    for k, (y, l, a, w) in enumerate(((62, 19, 78, 7), (58, 22, 92, 7.6), (54, 21, 106, 7), (50, 18, 122, 6.4), (48, 15, 146, 6))): lock(head, -5, y, -5.4 - (k % 2) * 1.2, a, l, w, 5.4, lean=-8, curl=(-14, 12, 14, 12, 8)[k])      # blown to one side
    for k, (y, l, a) in enumerate(((57, 9, -110), (52, 12, -140), (49, 12, -165))): lock(head, 5, y, -5.6, a, l, 6, 5, lean=-6, curl=-12, n=2)
    for s in (1, -1):         # wings on the helmet: two fans of feathers, turned outwards so they are seen from the front too
        for k, (l, a) in enumerate(((21, 6), (20.6, 18), (19, 31), (16, 44), (12.6, 57), (9, 70))): box(head, s * 9.6, 65.6, -1.4 - k * .55, 4.4, l, 1.4, 'hair', art='feather', rot=(-10 - k * 5, 0, s * -a), at=(s * 8.8, 66, -.6))
        for k, (l, a) in enumerate(((11, 12), (10.4, 28), (8.6, 45), (6.6, 62))): box(head, s * 9.6, 65.6, .4 - k * .4, 4, l, 1.4, 'hair', art='feather', rot=(-8 - k * 5, 0, s * -a), at=(s * 8.8, 66, .6))
        box(head, s * 8.8, 63.4, .4, 3.2, 5.6, 6.4, 'gold', art='gem')
    for s, n in ((1, 'R'), (-1, 'L')):
        a = bone('arm' + n, root, s * 15, 50, 0); x = s * 19.4
        for k in range(3): box(a, x + s * k * .9, 48.6 - k * 3.4, 0, 14.6 - k * 1.1, 5, 15 - k * .9, 'gold', art='plate', rot=(0, 0, s * (-16 + k * 5)))
        box(a, x - s, 51.6, 0, 6, 3.6, 6, 'gold', art='gem', rot=(0, 0, s * -16)); box(a, x + s, 39.6, 0, 11.6, 3.6, 12.4, 'pelt'); box(a, x, 32, 0, 8.8, 10, 9.4, 'skin', art='muscle'); box(a, x, 34.6, .6, 9.8, 5, 10, 'skin', art='muscle'); box(a, x, 38, 0, 9.8, 1.6, 10.4, 'gold')
        f = bone('fore' + n, a, x, 33, 0); box(f, x, 30.4, 0, 12.4, 3.6, 13, 'pelt'); box(f, x, 26, 0, 11.4, 5, 12, 'gold', art='plate'); box(f, x, 21.4, 0, 10.2, 5.4, 10.6, 'gold', art='bands'); box(f, x, 17.6, 0, 9, 4.4, 9.4, 'gold', art='plate'); box(f, x + s * 5.6, 19, 0, 1.8, 11.6, 5.6, 'gold', art='plate'); box(f, x + s * 6.4, 24, 0, 1.6, 4.6, 4.6, 'gold', art='gem', rot=(45, 0, 0))
        h = bone('hand' + n, f, x, 18, 0); box(h, x, 9.6, 0, 5.4, 8.6, 10.4, 'gold', art='plate'); box(h, x + s * 2.4, 10.6, 0, 1.6, 6, 8, 'gold', art='bands')
        for k in range(4):
            z = -4 + k * 2.7; q = (k in (1, 2)) * 1.6; r = ((k - 1.5) * -11, 0, 0); t = (x, 10.6, z); box(h, x, 5.4 - q * .5, z, 3.2, 5.4 + q * .5, 2.4, 'gold', art='bands', rot=r, at=t); box(h, x - s * .3, 1.2 - q, z, 2.6, 4.8 + q * .5, 2, 'gold', art='bands', rot=r, at=t)
        box(h, x, 9, 6, 3.2, 5, 2.6, 'gold', art='bands', rot=(-46, 0, 0), at=(x, 14.4, 5)); box(h, x, 5.6, 6, 2.6, 4, 2.2, 'gold', art='bands', rot=(-46, 0, 0), at=(x, 14.4, 5))

# ---------------------------------------------------------------- the god in the clouds, from the waist up
def cloudgod():
    global MODEL; MODEL = 'cloudgod'
    root = bone('body', -1, 0, 0, 0)
    box(root, 0, -3, 0, 24, 15, 14, 'marble', art='muscle'); box(root, 0, 11, -.4, 33, 9, 16, 'marble', art='muscle'); box(root, 0, 19, -1, 37, 6.4, 15, 'marble', art='muscle')
    mirror(lambda s: (box(root, s * 8, 13.4, 7.6, 15, 10.4, 4.4, 'marble', art='pec', rot=(-6, s * 9, s * 3)), box(root, s * 13, 5, 2, 6, 11, 11, 'marble', art='muscle', rot=(0, 0, s * -9)), box(root, s * 9, 24, -1.4, 13, 4.6, 11, 'marble', art='muscle', rot=(0, 0, s * -20))))
    for k in range(3): mirror(lambda s: box(root, s * 4.4, 8.4 - k * 4.8, 7, 8, 4.4, 2.6, 'marble', art='pec', rot=(0, s * 7, 0)))
    box(root, 0, 24, 0, 11, 6, 11, 'marble', art='muscle')
    # the robe: folds from his left shoulder across the chest
    for k in range(6): box(root, 3.2 + k * 2.9, -4 + k * 1.1, 10.4 - abs(k - 2) * .55, 3.3, 31.5 - k * 1.2, 2.6 + (k % 2) * 1.2, 'cloth', art='fold', rot=(0, 0, -23 + k * 2.1))
    for k in range(4): box(root, 12.4 + k * 2.7, 24.4 - k * .7, 0, 3.2, 3.4 + (k % 2), 19.5, 'cloth', art='fold', rot=(0, 0, -10))
    for k in range(5): box(root, 1.5 + k * 3.4, -2, -9 - (k % 2), 3.8, 28, 2.6, 'cloth', art='fold', rot=(0, 0, 21 - k * 2))
    box(root, 0, -5, 0, 29, 7, 19, 'cloth', art='fold'); box(root, -3, 1, .4, 28, 4.4, 19, 'cloth', art='fold', rot=(0, 0, 10)); box(root, -3, 4, .4, 27, 1.6, 19.6, 'gold', art='bands', rot=(0, 0, 11)); box(root, 13, 24, 8.4, 6, 6, 3, 'gold', art='gem', rot=(0, 0, 20))
    head = bone('head', root, 0, 28, 1)
    box(head, 0, 28, 1, 13, 14, 13, 'marble', art='godface'); mirror(lambda s: (box(head, s * 3.6, 37.2, 8, 7, 2.6, 2.6, 'marble', art='pec', rot=(8, 0, s * 13)), box(head, s * 4.6, 31.4, 7.6, 4, 3.2, 1.8, 'marble', art='pec', rot=(0, s * 12, 0)))); box(head, 0, 32.6, 8.3, 2.6, 5.6, 2.6, 'marble', art='pec', rot=(-6, 0, 0))
    mirror(lambda s: (lock(head, s * .5, 32.4, 8.8, s * -112, 10.5, 3.6, 3.2, curl=s * -18, n=2), box(head, s * 3.8, 38.4, 8.7, 6, 1.8, 2, 'hair', rot=(0, 0, s * 17))))
    box(head, 0, 24.4, 5.4, 15, 7.4, 6.4, 'hair')
    for k, (x, y, l, a) in enumerate(((0, 28, 25, 180), (-4, 28, 21, 177), (4, 28, 20, 183), (-7, 30, 15, 171), (7, 30, 15, 189))): lock(head, x, y, 9.6 - 1.2 * (k > 0) - 1.2 * (k > 2), a, l, 4.8 - .5 * (k > 2), 4.6, lean=-10, curl=(7, -10, 11, -13, 13)[k])
    box(head, 0, 40.4, -.4, 15.4, 4.4, 15, 'hair'); box(head, 0, 27, -7, 17, 16, 5, 'hair')
    for k, (x, y, z, a, l, w) in enumerate(((3, 43, 6, 62, 14, 6.6), (5, 42.6, 1.5, 48, 19, 7.6), (0, 43.4, -3, 58, 20, 8), (-5, 42, 3.6, 72, 20, 7.6), (-6, 38, 0, 84, 23, 8), (-6, 33, -3, 97, 23, 8), (-6, 28, -4, 110, 21, 7.4), (-5, 24, -4.6, 128, 17, 7), (-2, 23, -6.4, 156, 15, 7))): lock(head, x, y, z, a, l, w, 7, lean=-10, curl=(18, 17, 13, -11, 12, -10, 12, 12, 8)[k])      # the mane, blown back over his shoulder
    for k, (y, l, a) in enumerate(((42, 9, -52), (38, 9, -98), (33, 9, -122), (28, 10, -150))): lock(head, 6, y, -1.6, a, l, 6.2, 7, lean=-6, curl=-18, n=2)
    for s, n in ((1, 'R'), (-1, 'L')):
        a = bone('arm' + n, root, s * 17, 21, 0); x = s * 21.6
        box(a, x - s, 13.6, 0, 14.4, 12, 15, 'marble', art='muscle', rot=(0, 0, s * -12)); box(a, x + s * .6, 11, 0, 13, 9, 13.6, 'marble', art='pec', rot=(0, 0, s * -4)); box(a, x, 2.6, 0, 11, 13, 12, 'marble', art='muscle'); box(a, x - s * .6, 4, 3, 9.6, 9, 8, 'marble', art='pec', rot=(7, 0, 0)); box(a, x, 3.4, -4, 9, 9, 6, 'marble', art='muscle', rot=(-6, 0, 0))
        f = bone('fore' + n, a, x, 4, 0); box(f, x, -8.4, 0, 11.6, 13, 12.4, 'marble', art='muscle'); box(f, x + s * 1.6, -4.6, 0, 11.6, 8, 11, 'marble', art='pec', rot=(0, 0, s * 6)); box(f, x, -15, 0, 9.4, 8, 10, 'marble', art='muscle')
        for k, (y, w) in enumerate(((-8.4, 13.4), (-11, 12.6), (-13.6, 11.8))): box(f, x, y, 0, w, 2, w + .6, 'gold', art='bands', rot=((-4, 3, -2)[k], 0, (3, -4, 2)[k]))
        h = bone('hand' + n, f, x, -14, 0); box(h, x + s * .8, -25.4, 0, 9.6, 11.4, 12.4, 'marble', art='muscle')
        for k in range(4):
            z = -4.8 + k * 3.2; box(h, x + s * 1.2, -28 - (k in (1, 2)) * .7, z, 8.4, 5, 2.9, 'marble', art='finger'); box(h, x - s * 4, -27.4 - (k in (1, 2)) * .6, z, 4.4, 8.4, 2.9, 'marble', art='finger'); box(h, x - s * 5.6, -21.8, z, 2.8, 4.6, 2.7, 'marble', art='finger'); box(h, x + s * 5.4, -27.6, z, 2, 4, 2.4, 'marble', art='pec')
        box(h, x - s * 3, -21, 6.4, 5, 7.6, 3.6, 'marble', art='finger', rot=(16, 0, 0)); box(h, x - s * 6, -24.6, 4.6, 3.4, 4, 5.6, 'marble', art='finger', rot=(-12, 0, 0))
    cl = bone('cloud', -1, 0, 0, 0); g = seed('clouds')
    for k in range(46):       # a heap of round puffs, big in the middle and small at the rim
        a = k * 2.399; q = math.sqrt((k + .5) / 46); e = (15.5 - 7.5 * q) * g.uniform(.85, 1.15); x, z = math.cos(a) * q * 39, math.sin(a) * q * 27; y = -15 + (1 - q * q) * 9 + g.uniform(-2, 3); t = g.uniform(-14, 14); box(cl, x, y, z, e, e * .92, e, 'cloud', rot=(g.uniform(-8, 8), t, g.uniform(-8, 8)))
        if k % 2 == 0: box(cl, x, y - e * .1, z, e * 1.24, e * .62, e * .8, 'cloud', rot=(0, t + 20, 0))

# ---------------------------------------------------------------- the fist of earth
def flower(b, x, y, z, t):
    for r in (0, 45): box(b, x, y, z, 4.4, 1.5, 1.6, 'petal', rot=(0, t, r)); box(b, x, y - 1.4, z, 1.5, 4.4, 1.6, 'petal', rot=(0, t, r))
def fist():
    global MODEL; MODEL = 'earthfist'
    root = bone('arm', -1, 0, 0, 0); g = seed('fist')
    for k, (y, w, h, d, ox) in enumerate(((-16, 29, 15, 28, 0), (-2, 33, 12, 31, .8), (9, 34, 11, 32, .4), (19, 30, 10, 28, -.6), (28, 24, 8, 22, -.4), (35, 20, 9, 19, 0))): box(root, ox, y, 0, w, h, d, 'mud', art='stroke', rot=(0, (-6, 4, -3, 5, -3, 0)[k], 0))
    for k in range(9):       # the muscles of the forearm
        a = k * 2 * math.pi / 9 + .1; c, q = math.cos(a), math.sin(a); r = 12.6; y = -5 + g.uniform(-3, 4); l = g.uniform(24, 34); box(root, c * r, y, q * r * .93, 12.6, l, 9.6, 'mud', art='stroke', rot=(q * 6, 90 - math.degrees(a), -c * 6), at=(c * r, y, q * r))
    for k in range(3): box(root, -6 + k * 6, 23, 8.4 - abs(k - 1), 4.4, 20, 4, 'mud', art='stroke', rot=(-4, 0, (k - 1) * -3))      # sinews of the wrist
    h = bone('hand', root, 0, 42, 0); box(h, 0, 42, -4, 36, 21, 21, 'mud', art='stroke'); box(h, 0, 61.6, -5, 33, 4, 17, 'mud', art='stroke'); box(h, 0, 39, -3, 28, 5, 18, 'mud', art='stroke')
    for k in range(4): box(h, -12.6 + k * 8.6, 46, -13.4, 6, 17, 3, 'mud', art='knuckle', rot=(-3, 0, (k - 1.5) * 4)); box(h, -13 + k * 8.9, 60, -10.6, 6.4, 5, 5, 'mud', art='knuckle')
    for k in range(4):
        x = -13.4 + k * 9.1; o = (-1.4, 1.4, 1.8, -.2)[k]; z = (-.8, .4, .5, -.4)[k]
        box(h, x, 56 + o, 6 + z, 8.6, 10.6, 16, 'mud', art='knuckle', rot=(9, 0, 0)); box(h, x, 64.4 + o, .4, 7, 4.4, 8, 'mud', art='knuckle', rot=(14, 0, 0)); box(h, x, 61 + o, 13.4 + z, 7.6, 5, 5, 'mud', art='knuckle', rot=(28, 0, 0))
        box(h, x, 46.6 + o, 15.4 + z, 8.4, 14, 8.6, 'mud', art='finger', rot=(-3, 0, 0)); box(h, x, 50 + o, 19.4 + z, 6.6, 6, 1.6, 'mud', art='knuckle'); box(h, x, 43 + o, 11 + z, 7.8, 6, 13, 'mud', art='finger', rot=(6, 0, 0)); box(h, x, 43.6 + o, 17 + z, 5, 3.6, 1.4, 'mud', art='nail')
    box(h, 18.6, 42, 3, 9, 16, 15, 'mud', art='stroke', rot=(0, 0, -11)); box(h, 17, 38.6, 13, 10, 10, 11, 'mud', art='knuckle', rot=(0, 24, 8)); box(h, 9.4, 37.6, 20.6, 14, 8.4, 8.6, 'mud', art='finger', rot=(0, 0, 13)); box(h, -1.4, 35.8, 21.4, 10.4, 8, 8, 'mud', art='knuckle', rot=(0, 0, 18)); box(h, -4.6, 37, 25.4, 5.4, 4.6, 1.2, 'mud', art='nail', rot=(0, 0, 18))
    for k in range(9):       # wet paint still running down
        a = k * 2.399; b, y = ((h, 43) if k < 5 else (root, 17)); w = 16 if k < 5 else 15; l = g.uniform(3, 7); x, z = math.copysign(min(abs(math.cos(a)) * 22, w), math.cos(a)), math.copysign(min(abs(math.sin(a)) * 19, w - 3), math.sin(a)); box(b, x, y - l, z, 2.4, l + 1, 2.4, 'mud', art='drip'); box(b, x, y - l - 2.4, z, 3.6, 3.6, 3.6, 'mud', art='drip')
    for k in range(9): a = k * .698 + .3; box(root, math.cos(a) * 18, g.uniform(-11, -3), math.sin(a) * 17.4, 10, g.uniform(9, 16), 4, 'moss', rot=(0, 90 - math.degrees(a), 0))
    for k in range(6):        # vines with blue flowers climb the arm
        a = k * 1.047 + .5; y = -4
        for j in range(4):
            c, q = math.cos(a), math.sin(a); r = (19.6, 20, 18.4, 16.4)[j]; l = 9.4; lean = (-1) ** (j + k) * 24; box(root, c * r, y, q * r * .95, 1.8, l, 1.8, 'moss', rot=(0, 90 - math.degrees(a), lean))
            if (j + k) % 2 == 0: flower(root, c * (r + 1.2) - q * lean * .12, y + l * .8, q * (r + 1.2) * .95 + c * lean * .12, 90 - math.degrees(a))
            y += l * .85; a += math.radians(-lean * .5)
    for k in range(7): a = k * .9; box(root, math.cos(a) * 16.4, 15 + g.uniform(-6, 12), math.sin(a) * 15, 6, 5, 6, 'rock', art='chip', rot=tuple(g.uniform(-30, 30, 3)))
    MODEL = 'rubble'
    for k, (m, w) in enumerate((('rock', 9), ('mud', 8), ('moss', 8))): b = bone('c%d' % k, -1, 0, 0, 0); box(b, 0, -w / 2, 0, w, w * .8, w * .9, m, art='chip'); box(b, w * .3, -w * .3, w * .2, w * .6, w * .7, w * .7, m, art='chip', rot=(20, 30, 10))
    b = bone('flower', -1, 0, 0, 0); flower(b, 0, 5, 0, 0); box(b, 0, 0, 0, 1.2, 5.4, 1.2, 'moss'); box(b, 1.6, 1, 0, 3, 1.2, 1.8, 'moss', rot=(0, 0, 30))

# ---------------------------------------------------------------- the sword of light
def sword():
    global MODEL; MODEL = 'lightsword'; b = bone('sword', -1, 0, 0, 0)
    def spike(x, y, dx, dy, w, d, l):            # a four-sided point from its root
        u = V((dx, dy, 0)).normalized(); s = V((-u.y, u.x, 0)); o = V((x, y, 0)); r = [o + s * w, o + V((0, 0, d)), o - s * w, o - V((0, 0, d))]; t = o + u * l; mid = o + u * l * .45
        m2 = [mid + s * w * 1.12, mid + V((0, 0, d)), mid - s * w * 1.12, mid - V((0, 0, d))]
        for i in range(4): j = (i + 1) % 4; quad(b, [r[i], r[j], m2[j], m2[i]], 'light', (max(6, round(w * 3)), max(4, round(l * .9)))); quad(b, [m2[i], m2[j], t, t], 'light', (max(6, round(w * 3)), max(4, round(l * 1.1))))
    spike(0, 0, 0, 1, 8.6, 3.4, 84); spike(0, 0, 0, -1, 8.6, 3.4, 40)
    for y, l in ((24, 20), (9, 36), (-4, 27), (-16, 17)):
        for s in (1, -1): spike(s * 4, y, s, 0, 2.6, 1.9, l)


# ================================================================ the second sheet
# ---------------------------------------------------------------- the four-headed lindworm: one neck (drawn four times), and the coil it grows from
def lindworm():
    global MODEL; MODEL = 'lindneck'; p = -1
    for k in range(6):
        w = 17 - k * .9; p = bone('n%d' % k, p, 0, k * 10, 0); y = k * 10
        box(p, 0, y - 1.4, -1.6, w, 12.4, w * .84, 'scale', art='scales'); box(p, 0, y - 1, w * .36, w * .78, 11.6, 4, 'belly', art='plates'); box(p, 0, y + 1.5, -w * .46, 3.4, 7, 5, 'scale', art='chip', rot=(-24, 0, 0))
        mirror(lambda s: box(p, s * w * .47, y + .6, -1, 3, 8.6, w * .56, 'scale', art='scales', rot=(0, 0, s * -7)))
    h = bone('head', p, 0, 60, 0)
    box(h, 0, 57, -1, 21, 13, 20, 'scale', art='scales'); box(h, 0, 59.4, 14, 17.4, 8.6, 14, 'scale', art='scales'); box(h, 0, 59, 21, 14, 6.4, 5, 'scale', art='scales'); box(h, 0, 69, -3, 15, 3.6, 17, 'scale', art='scales'); box(h, 0, 67, 11, 10, 2.6, 12, 'scale', art='scales', rot=(9, 0, 0))
    mirror(lambda s: (box(h, s * 9.4, 66.6, 7, 4.6, 3.4, 9.6, 'scale', art='chip', rot=(6, s * 6, s * -12)), box(h, s * 10, 62.4, 7.4, 2.4, 4.4, 5.4, 'pane', art='eye'), box(h, s * 4, 65.4, 22, 2.4, 1.8, 2.2, 'scale', art='chip')))
    mirror(lambda s: [box(h, s * (10 - k * 1.4), 64 + k * 3.4, -11 + k, 3.6, 3.6, 13 - k * 2, 'belly', art='chip', rot=(24 + k * 8, s * (34 - k * 9), 0), at=(s * (10 - k * 1.4), 65 + k * 3, -8)) for k in range(3)])        # a crest of spines
    mirror(lambda s: [box(h, s * x, 59.4 - l, z, 2, l, 2, 'fang', rot=(0, 45, 0)) for x, z, l in ((6.4, 21.6, 6), (7.8, 15, 3.4), (8, 10.4, 3))]); box(h, 0, 58.2, 8, 13, 1.4, 22, 'pane', art='throat')
    j = bone('jaw', h, 0, 57.6, 3); box(j, 0, 52.6, 11, 15.4, 4.6, 21, 'belly', art='plates'); box(j, 0, 56.6, 11, 12, 1, 18, 'pane', art='throat'); mirror(lambda s: (box(j, s * 7.4, 54, 9, 2.4, 4.6, 18, 'scale', art='scales'), box(j, s * 5.8, 56.8, 20, 1.8, 4.6, 1.8, 'fang', rot=(0, 45, 0)), box(j, s * 6.4, 56.8, 14, 1.6, 3, 1.6, 'fang', rot=(0, 45, 0)))); box(j, 0, 57.4, 12, 4, 1.2, 15, 'pane', rot=(-5, 0, 0))
    MODEL = 'lindcoil'; b = bone('coil', -1, 0, 0, 0)
    for k in range(30):
        a = k * .42 + .5; f = k / 29; w = 18 - 12 * max(0, f - .55) / .45; rx, rz = 44 - 13 * f, 21 - 5 * f; y = max(0, (k - 14) * .8) if k > 14 else 0; y = min(y, 9) if f < .8 else max(0, 9 - (f - .8) * 45); x, z = math.cos(a) * rx, math.sin(a) * rz; yaw = -math.degrees(math.atan2(rz * math.cos(a), -rx * math.sin(a)))
        box(b, x, y + w * .16, z, 16, w * .84, w, 'scale', art='scales', rot=(0, yaw, 0)); box(b, x, y, z, 15, w * .3, w * 1.1, 'belly', art='plates', rot=(0, yaw, 0))
        if k % 2 == 0: box(b, x, y + w * .92, z, 7, 4, 3.4, 'scale', art='chip', rot=(0, yaw, 16))

# ---------------------------------------------------------------- the vouivre: head and body of a woman, wings of a bat, legs of a bird, tail of a dragon
def vouivre():
    global MODEL; MODEL = 'vouivre'
    b = bone('body', -1, 0, 30, 0)
    box(b, 0, 27, 0, 15, 8, 11, 'plum', art='scales'); box(b, 0, 34, .4, 11, 8, 8.6, 'plum', art='scales'); box(b, 0, 41, .6, 15.4, 9, 10, 'pale', art='down'); mirror(lambda s: box(b, s * 3.7, 41.6, 4.6, 7.2, 7, 4.6, 'pale', art='down', rot=(-8, s * 6, 0))); box(b, 0, 49.4, 0, 17.6, 4, 8.6, 'plum', art='scales'); box(b, 0, 52, .4, 5, 4.4, 5, 'pale')
    mirror(lambda s: [box(b, s * (8.6 + k * 1.3), 50.6 - k * 1.2, -1 - k, 3, 8 - k, 4.4, 'plum', art='feather', rot=(-20, 0, s * (-34 - k * 14)), at=(s * 8, 51, -1)) for k in range(3)]); box(b, 0, 37.6, 4.8, 5, 5, 1.6, 'gold', art='gem', rot=(0, 0, 45)); box(b, 0, 33, 0, 12.6, 1.8, 9.8, 'gold', art='bands')
    for k in range(5): box(b, 0, 30 + k * 4.4, -5.6 - (k in (1, 2, 3)), 2.6, 3.6, 4.6, 'fang', rot=(-34, 0, 0))
    h = bone('head', b, 0, 55, .6)
    box(h, 0, 54.6, 1, 11.4, 12, 11.4, 'pale', art='ladyface'); box(h, 0, 64.4, .4, 12.8, 3.4, 13, 'fang', art='hairs'); box(h, 0, 56, -5.4, 13, 11, 4, 'fang', art='hairs'); mirror(lambda s: (box(h, s * 6.2, 57, -1, 2, 9, 8, 'fang', art='hairs'), box(h, s * 7.4, 59, 2, 6, 2, 3, 'pale', rot=(0, s * 24, s * 26))))
    mirror(lambda s: [lock(h, s * (4 + k * .8), 66 - k * 3.4, -2.4 - k, s * (-38 - k * 24), 17 - k * 1.6, 5.4, 4.6, 'fang', lean=-34, curl=s * (15 if k % 2 else -13)) for k in range(4)]); lock(h, 0, 67, -2, 0, 16, 5.6, 5, 'fang', lean=-46, curl=8)
    mirror(lambda s: [box(h, s * (4.4 + k * .9), 66.4 + k * 4.4, 1.6 - k * 2.2, 3 - k * .7, 5.4, 3 - k * .7, 'plum', art='bands', rot=(-24 - 12 * k, 0, s * (-14 + k * 4))) for k in range(3)]); box(h, 0, 64.6, 6.4, 3.4, 3.4, 1.4, 'gold', art='gem', rot=(0, 0, 45))
    for s, n in ((1, 'R'), (-1, 'L')):
        w = bone('wing' + n, b, s * 8, 50, -3); box(w, s * 17, 48, -4, 20, 4.6, 5, 'pale', art='bands', rot=(0, 0, s * 38), at=(s * 8, 50, -3)); x, y = s * (8 + 19 * .788), 50 + 19 * .616
        for k in range(4): box(w, s * (9.4 + k * 4.6), 31 + k * 4.4, -4.4 - k * .16, 5.6, 21 + k * 1.4, 1, 'plum', art='web', rot=(0, 0, s * (2 + k * 3)))
        q = bone('tip' + n, w, x, y, -4); box(q, x, y - 2, -4, 5, 5, 5.6, 'pale'); box(q, x + s * 1, y + 1, -1.4, 2, 7, 2.4, 'fang', rot=(30, 0, s * 12))
        for k, (a, l) in enumerate(((-20, 47), (-50, 50), (-80, 48), (-108, 42), (-134, 37), (-158, 33))):       # the fingers, and the skin between them
            box(q, x, y, -4 - k * .1, 2.6, l, 2.6, 'pale', art='bands', rot=(0, 0, s * a), at=(x, y, -4))
            if k < 5: aa = a - 14; box(q, x, y + 1, -4.3 - k * .12, l * .50, l * .86, 1, 'plum', art='web', rot=(0, 0, s * aa), at=(x, y, -4)); box(q, x, y + l * .84, -4.3 - k * .12, l * .24, 4, 1, 'plum', art='web', rot=(0, 0, s * aa), at=(x, y, -4))
    for s, n in ((1, 'R'), (-1, 'L')):
        l = bone('leg' + n, b, s * 5.6, 29, 0); x = s * 6.6; box(l, x, 14, 1, 8, 16, 9.6, 'pale', art='down', rot=(-16, 0, s * 4)); box(l, x, 6, -2.4, 4.4, 11, 4.4, 'fang', art='bands', rot=(26, 0, 0)); box(l, x, 2.4, -1, 5, 4.4, 5, 'fang', art='bands')
        for t in (-1, 0, 1): box(l, x + t * 2.6, .8, 4, 2.4, 2.4, 9, 'fang', art='bands', rot=(0, t * 18, 0)); box(l, x + t * 4, 0, 9, 1.6, 2.6, 3, 'plum', rot=(24, t * 18, 0))
        box(l, x, .8, -4.6, 2.4, 2.4, 5, 'fang', art='bands')
    p = b
    for k in range(4):
        z0 = -4 - k * 15; p = bone('tail%d' % k, p, 0, 30, z0); w = (10, 7.6, 5.4, 3.4)[k]; box(p, 0, 30 - w * .5, z0 - 7.5, w, w, 17, 'plum', art='scales'); box(p, 0, 29.4 - w * .5, z0 - 7.5, w * .7, 2, 16.6, 'fang', art='bands'); [box(p, 0, 30 + w * .4, z0 - 4 - j * 7, 1.8, 4.4, 3.6, 'fang', rot=(-28, 0, 0)) for j in (0, 1)]
    [box(p, 0, 28, -68 - k * 5, w2, 2.4, 6, 'plum', art='web') for k, w2 in enumerate((9, 14, 9, 4))]

# ---------------------------------------------------------------- the giant of dense earth, down to the waist
def earthgiant():
    global MODEL; MODEL = 'earthgiant'; g = seed('giant'); b = bone('body', -1, 0, 0, 0)
    box(b, 0, -8, 0, 27, 20, 17, 'mud', art='dirt'); box(b, 0, 9, -.6, 36, 11, 19, 'mud', art='dirt'); box(b, 0, 18, -2, 42, 9, 18, 'mud', art='dirt'); box(b, 0, 25, -4, 25, 6, 14, 'mud', art='dirt')
    mirror(lambda s: (box(b, s * 9, 12, 8.4, 17, 12, 5, 'mud', art='dirt', rot=(-7, s * 9, s * 3)), box(b, s * 14.4, 2, 1, 7, 13, 14, 'mud', art='dirt', rot=(0, 0, s * -10)), box(b, s * 11, 12, -10, 17, 14, 5, 'mud', art='dirt', rot=(8, s * -7, 0)))); [mirror(lambda s: box(b, s * 5, 6.4 - k * 5.4, 8.2, 9, 5, 2.8, 'mud', art='dirt', rot=(0, s * 7, 0))) for k in range(3)]
    for k in range(13): a = k * .483 + .2; box(b, math.cos(a) * 17, -13 + g.uniform(0, 5), math.sin(a) * 12.5, 11, g.uniform(8, 15), 5, 'moss' if k % 3 else 'mud', art=None if k % 3 else 'dirt', rot=(0, 90 - math.degrees(a), g.uniform(-9, 9)))
    for k in range(5): box(b, -17 + k * 2.6, -4 + k * 4.8, -12.4 + abs(k - 2) * .6, 13 - k, 9, 4, 'moss', rot=(6, 14, -12 + k * 5))         # moss creeping up his back, with vines and blue flowers
    for x, y, z, r in ((-15, 6, -14, 20), (-9, 14, -15, -18), (-16, 17, -13, 12), (-4, 8, -14, 28), (-11, 0, -14, -10)): box(b, x, y, z, 1.8, 9, 1.8, 'moss', rot=(0, 0, r)); flower(b, x - r * .1, y + 9, z - 1.2, 180)
    for x, y in ((-13, 25), (14, 5), (-19, 10)): flower(b, x, y, 10 if x != -13 else 6, 0)
    h = bone('head', b, 0, 29, 3); box(h, 0, 28.6, 4, 15, 15, 14, 'mud', art='giantface'); box(h, 0, 37.4, 11, 13.4, 3, 3, 'mud', art='dirt', rot=(10, 0, 0)); box(h, 0, 33, 11.4, 3.4, 5, 3, 'mud', art='dirt'); box(h, 0, 26.4, 8, 11, 5.4, 7, 'mud', art='dirt')
    box(h, 0, 41.6, 2, 18, 4.4, 17, 'mud', art='dirt'); box(h, 0, 29, -5, 18, 15, 5.4, 'mud', art='dirt')
    for k in range(15): a = math.radians(158 - k * 22.7); c, q = math.cos(a), math.sin(a); long = 13 if q > .3 else 21; (q > .75) or box(h, c * 9.6, 43 - long, 2 + q * 9, 5.6, long + 1, 4.4, 'mud', art='drip2', rot=(q * -7, 90 - math.degrees(a), c * 9), at=(c * 9, 43, 2 + q * 9))      # the shaggy hair, wet earth in thick strands
    for k in range(4): box(h, -6 + k * 4, 38.4 - (k % 2) * 2, 10.8, 4, 6 + (k % 2) * 2, 2.6, 'mud', art='drip2', rot=(-10, 0, (k - 1.5) * 9))
    for s, n in ((1, 'R'), (-1, 'L')):
        a = bone('arm' + n, b, s * 20, 22, 0); x = s * 25; box(a, x - s, 14, 0, 17, 13, 18, 'mud', art='dirt', rot=(0, 0, s * -13)); box(a, x, 1, 0, 13, 15, 14, 'mud', art='dirt'); box(a, x + s * .8, 5, 2.6, 13, 9, 11, 'mud', art='dirt')
        if s < 0: box(a, x - 1, 20, -3, 14, 8, 12, 'moss', rot=(0, 0, 13)); flower(a, x - 6, 23, 6, 0); flower(a, x + 2, 27, -2, 40)
        f = bone('fore' + n, a, x, 2, 0); box(f, x, -14, 0, 14, 17, 15, 'mud', art='dirt'); box(f, x + s, -8, 0, 15, 9, 13, 'mud', art='dirt'); box(f, x, -20, 0, 11.6, 8, 12.6, 'mud', art='dirt'); [box(f, x + s * (k * 5 - 5), -13 - k * 3, 5 - k * 6, 2.6, 6 + k * 2, 2.6, 'mud', art='drip2') for k in range(3)]
        d = bone('hand' + n, f, x, -19, 0); box(d, x, -33, 0, 14, 15, 17, 'mud', art='dirt'); [box(d, x + s * .6, -36.4 - (k in (1, 2)), -6.4 + k * 4.3, 13, 6.4, 4, 'mud', art='dirt') for k in range(4)]; [box(d, x - s * 6.4, -34.6, -6.4 + k * 4.3, 4.6, 9, 4, 'mud', art='dirt') for k in range(4)]; box(d, x - s * 5, -27, 8.4, 7, 9, 4.6, 'mud', art='dirt', rot=(14, 0, 0))

# ---------------------------------------------------------------- the wave of dirt, and one that rides it (from the hips up)
def groundswell():
    global MODEL; MODEL = 'swell'; b = bone('wave', -1, 0, 0, 0); g = seed('swell')
    for c in range(7):
        x = (c - 3) * 10.6; m = 1 - abs(c - 3) * .10; o = g.uniform(-2, 2)
        for y, z, h, d, r in ((-6, -9, 17, 25, -16), (4, -5, 18, 19, -6), (15, -1, 15, 15, 14), (25, 6, 11, 15, 38), (31, 16, 8, 16, 66)):
            box(b, x + g.uniform(-1.4, 1.4), y * m, (z + o) * m, 12.4, round(h * m / 2) * 2, round(d * m / 3) * 3, 'mud', art='dirt', rot=(r + g.uniform(-6, 6), g.uniform(-6, 6), g.uniform(-7, 7)))
    for k in range(17):       # tongues of earth that lick ahead of it
        x = g.uniform(-34, 34); m = 1 - abs(x) / 90; y = g.uniform(2, 33) * m; l = g.uniform(11, 20); box(b, x, y, 7 * m + y * .26, 6.4, 5.4, l, 'mud', art='dirt', rot=(g.uniform(-26, 10), g.uniform(-16, 16), 0)); box(b, x, y + 1.4, 7 * m + y * .26 + l * .6, 4, 3.4, l * .5, 'mud', art='dirt', rot=(-14, 0, 0))
    for k in range(9): x = (k - 4) * 8; box(b, x, 32 - abs(k - 4) * 2.6 + g.uniform(-2, 2), 14 + g.uniform(-3, 3), 7, 8, 6, 'mud', art='dirt', rot=(52, 0, g.uniform(-20, 20)))
    for k in range(8): box(b, g.uniform(-36, 36), g.uniform(0, 10), g.uniform(-22, -14), 8, 7, 7, ('rock', 'moss')[k % 2], art='chip', rot=tuple(g.uniform(-40, 40, 3)))
    MODEL = 'rider'; b = bone('body', -1, 0, 0, 0); box(b, 0, -3, -.4, 9.4, 9, 7, 'mud', art='clay'); box(b, 0, 5, .2, 11, 8.4, 7, 'mud', art='clay'); box(b, 0, 13, 0, 4, 2.4, 4, 'mud')
    h = bone('head', b, 0, 14, 0); box(h, 0, 14, .4, 8.6, 9, 8.6, 'mud', art='mudface'); box(h, 0, 21.4, -.6, 9.8, 3, 9.8, 'mud', art='dirt'); box(h, 0, 13.4, -4.4, 9.8, 9, 2.6, 'mud', art='dirt'); mirror(lambda s: box(h, s * 4.8, 17, -1.6, 1.6, 6, 6, 'mud', art='dirt')); box(h, 1.4, 21, -7.4, 5, 3.4, 7, 'mud', art='dirt', rot=(-20, 0, 0))
    for s, n in ((1, 'R'), (-1, 'L')): a = bone('arm' + n, b, s * 5.4, 11.6, 0); box(a, s * 7, 4, 0, 4, 9, 4.6, 'mud', art='clay'); box(a, s * 7, -3.6, .4, 3.6, 8.4, 4, 'mud', art='clay'); box(a, s * 7, -6.4, .4, 4.4, 4, 4.8, 'mud', art='clay')

# ---------------------------------------------------------------- a siren of water, swimming along +z
def siren():
    global MODEL; MODEL = 'siren'; b = bone('body', -1, 0, 0, 0); box(b, 0, -3, 0, 8.6, 6, 10, 'sea', art='flow'); box(b, 0, -2.4, -8, 6.6, 5, 7, 'sea', art='flow'); mirror(lambda s: box(b, s * 2, -4.6, 1.4, 3.8, 3, 5, 'sea', art='flow'))
    h = bone('head', b, 0, 0, 5); box(h, 0, -2, 9.6, 7.6, 8, 7.6, 'sea', art='sirenface'); box(h, 0, 5, 8.4, 8.6, 2.4, 9, 'sea', art='flow'); box(h, 0, -1.4, 5, 8.6, 8, 2.4, 'sea', art='flow')
    for k, (x, y, l, r) in enumerate(((0, 6, 22, 7), (-3.4, 4.6, 19, 13), (3.4, 4.6, 20, 11), (-4.4, 1, 16, 4), (4.4, 1, 15, 5))): box(h, x, y, 5 - l / 2, 3.8, 3.4, l, 'sea', art='flow', rot=(r, x * 2.4, 0), at=(x, y, 5)); box(h, x * 1.5, y + math.sin(math.radians(r)) * l, 3 - l, 2.4, 2.4, 9, 'sea', art='flow', rot=(-r, x * 2, 0))
    for s, n in ((1, 'R'), (-1, 'L')): a = bone('arm' + n, b, s * 5, 1, 4); box(a, s * 5.4, -1, 9.4, 3, 3, 12, 'sea', art='flow'); box(a, s * 5, -.8, 20, 2.6, 2.6, 11, 'sea', art='flow'); box(a, s * 4.8, -.8, 27, 3.4, 1.8, 5, 'sea', art='flow'); [box(a, s * (4.8 + (k - 1) * 1.4), -.6, 31, .9, 1.2, 5, 'sea', art='flow', rot=(0, (k - 1) * s * 12, 0)) for k in range(3)]
    p = b
    for k in range(4): z = -10 - k * 9; p = bone('tail%d' % k, p, 0, 0, z); w = (8.6, 7.4, 5.6, 4)[k]; box(p, 0, -w * .4, z - 4.6, w, w * .84, 11, 'sea', art='scales'); box(p, 0, w * .4, z - 4.6, 1.2, 3, 8, 'sea', art='flow', rot=(12, 0, 0))
    mirror(lambda s: [box(p, 0, -.6, -46, 5 - k * .6, 1.4, 17 - k * 2.4, 'sea', art='flow', rot=(0, s * (16 + k * 24), 0), at=(0, 0, -45 + 8)) for k in range(3)])

# ---------------------------------------------------------------- the hall of Valhalla: open below so one can stand in it and see out; and a shield-maiden
def hall():
    global MODEL; MODEL = 'hall'; b = bone('hall', -1, 0, 0, 0); H = 42
    def ring(f):
        for r in range(4): f(r)
    def at(r, u, v): return [(u, v), (v, -u), (-u, -v), (-v, u)][r]        # u along a side, v outwards
    def side(r, u, y, v, w, h, d, mat, art=None, tilt=0, roll=0): x, z = at(r, u, v); box(b, x, y, z, w, h, d, mat, art=art, rot=(tilt, r * 90, 0)) if not roll else box(b, x, y, z, w, h, d, mat, art=art, rot=(0, 0, roll)) if r % 2 == 0 else box(b, x, y, z, d, h, w, mat, art=art, rot=(roll, 0, 0))
    def one(r):
        for u in (-14, 14): side(r, u, 0, H, 5.4, 28, 5.4, 'plaster', 'fold'); side(r, u, 0, H, 8, 3.4, 8, 'gold', 'bands'); side(r, u, 27, H, 8, 3.4, 8, 'gold', 'bands')
        for u in (-28, 0, 28): side(r, u, 35, H, 24, 4, 4.6, 'plaster', 'wall'); [side(r, u + s * 9.4, 30.4, H, 6, 5, 4.6, 'plaster', 'wall') for s in (1, -1)]
        side(r, 0, 38.6, H, 88, 4, 7.4, 'timber', 'bands'); side(r, 0, 42.4, H - 2, 84, 24, 3.4, 'plaster', 'wall'); side(r, 0, 66, H, 90, 3.4, 8, 'gold', 'bands')
        for k, u in enumerate((-26, 0, 26)): side(r, u, 46.4, H + .6, 13, 15.4, 2.6, 'pane' if (k + r) % 2 else 'moss', 'window')
        for u in (-13, 13): side(r, u, 48, H + .6, 9, 9, 2.4, 'gold', 'shield', roll=45)
    ring(one)
    for sx in (1, -1):
        for sz in (1, -1):        # four corner towers with green caps
            x, z = sx * 43, sz * 43; box(b, x, 0, z, 9, 40, 9, 'plaster', art='fold'); box(b, x, 40, z, 14, 34, 14, 'plaster', art='wall'); box(b, x, 73, z, 17, 3.4, 17, 'gold', art='bands')
            for k, w in enumerate((18, 13.6, 9.4, 5.4)): box(b, x, 76 + k * 6, z, w, 6.4, w, 'roof', art='tiles')
            box(b, x, 100, z, 1.6, 9, 1.6, 'gold'); box(b, x + 4, 104, z, 7, 4.4, 1, 'pane', art='bands'); [box(b, x + sx * (dx * 7.4), 52, z + sz * ((1 - dx) * 7.4), 1.4 if dx else 6, 11, 6 if dx else 1.4, 'pane', art='window') for dx in (0, 1)]
    for k in range(6):        # the great roof, step by step, hung with shields
        w = 84 - k * 14.6; mirror(lambda s: box(b, s * (w / 2 - 4.6), 69 + k * 7, 0, 9.2, 7.4, 86 - k * 2.4, 'roof', art='tiles'))
        for z in (1, -1):
            box(b, 0, 69 + k * 7, z * (42.4 - k * 1.2), w - 7, 7.4, 3, 'plaster', art='wall')
        if k < 5: mirror(lambda s: [box(b, s * (w / 2 - 1), 70.4 + k * 7, z, 2.4, 7.4, 7.4, 'gold', art='shield', rot=(45, 0, 0)) for z in ((-26, 0, 26) if k % 2 else (-14, 14))])
    for z in (1, -1): box(b, 0, 80, z * 44.4, 13, 13, 2.6, 'gold', art='shield', rot=(0, 0, 45)); box(b, 0, 83.6, z * 46, 6, 6, 2, 'gold', art='gem')
    box(b, 0, 110, 0, 5, 6, 88, 'gold', art='bands'); [box(b, 0, 115, z, w, h, w, 'gold', art='plate') for z in (0, 41, -41) for w, h in ((4, 9), (8, 5))]; box(b, 0, 128, 0, 5, 5, 5, 'gold', art='gem', rot=(45, 0, 45))
    for k in range(16): box(b, -31.5 + k % 4 * 21, 37.6, -31.5 + k // 4 * 21, 21, 2, 21, 'timber', art='ceil')         # the ceiling, in panels
def maiden():
    global MODEL; MODEL = 'maiden'; b = bone('body', -1, 0, 24, 0); box(b, 0, 23, 0, 8.6, 6, 6, 'gold', art='bands'); box(b, 0, 28, 0, 9.6, 8, 6.6, 'gold', art='plate'); mirror(lambda s: box(b, s * 2.4, 30, 2.8, 4.6, 4.4, 2.6, 'gold', art='plate', rot=(-6, s * 6, 0))); box(b, 0, 31.6, 4.2, 2.6, 2.6, 1.4, 'gold', art='gem', rot=(0, 0, 45)); box(b, 0, 36, 0, 3.6, 2, 3.6, 'tan')
    k0 = bone('skirt', b, 0, 24, 0); [box(k0, 0, 17 - k * 6.4, -.6 * k, 10 + k * 2.4, 7.4, 7.6 + k * 2, 'robe', art='fold') for k in range(3)]; mirror(lambda s: box(k0, s * 4.6, 16, 2.4, 3.6, 8.6, 5.4, 'gold', art='plate', rot=(-6, 0, s * 8))); mirror(lambda s: box(k0, s * 2.4, 0, .6, 3.4, 6, 4.4, 'gold', art='bands'))
    h = bone('head', b, 0, 38, 0); box(h, 0, 37.6, 0, 8, 8, 8, 'tan', art='maidface'); box(h, 0, 43.4, 0, 9.2, 3.4, 9.2, 'gold', art='plate'); mirror(lambda s: (box(h, s * 4.6, 39.4, -.6, 1.2, 5, 5.6, 'gold', art='plate'), [box(h, s * 5, 42.6, -1 - k, 1.6, 8 - k * 1.6, 2.8, 'hair', art='feather', rot=(-16 - k * 16, 0, s * (-16 - k * 14)), at=(s * 4.8, 43, -.6)) for k in range(2)])); box(h, 0, 43.6, 4.6, 2.4, 2.4, 1.2, 'gold', art='gem', rot=(0, 0, 45)); box(h, 0, 26, -5, 7, 17, 2.6, 'light', art='hairs'); mirror(lambda s: box(h, s * 4.2, 29, -2, 2, 10, 2.6, 'light', art='hairs'))
    a = bone('armR', b, 6, 34, 0); box(a, 6.8, 32, 0, 4.6, 4, 5.4, 'gold', art='plate', rot=(0, 0, -14)); box(a, 6.8, 24.6, 0, 3.2, 8, 3.6, 'tan'); box(a, 6.8, 20, 0, 4, 6, 4.4, 'gold', art='bands'); box(a, 6.8, 17.4, 0, 3.4, 3, 3.6, 'tan'); box(a, 6.8, 18.2, -4, 1.4, 1.4, 46, 'timber', art='bands'); box(a, 6.8, 17.4, 21, 3, 3, 3, 'gold', art='gem'); box(a, 6.8, 18.2, 27, 3.6, 1.4, 9, 'fang', rot=(0, 0, 0)); box(a, 6.8, 18.2, 33, 1.8, 1.4, 6, 'fang')
    a = bone('armL', b, -6, 34, 0); box(a, -6.8, 32, 0, 4.6, 4, 5.4, 'gold', art='plate', rot=(0, 0, 14)); box(a, -6.8, 24.6, 0, 3.2, 8, 3.6, 'tan'); box(a, -6.8, 18, 0, 4, 7.4, 4.4, 'gold', art='bands'); box(a, -9.6, 14, 1, 1.8, 14, 14, 'gold', art='shield', rot=(45, 0, 0)); box(a, -10.8, 18.6, 1, 1.6, 5, 5, 'gold', art='gem')
    for s, n in ((1, 'R'), (-1, 'L')):
        w = bone('wing' + n, b, s * 2.6, 34, -3.6)
        for k, (l, t) in enumerate(((28, 42), (29, 62), (26, 84), (20, 108), (14, 134))): box(w, s * 3, 34, -4 - k * .4, 6.6, l, 1.2, 'hair', art='feather', rot=(0, 0, s * -t), at=(s * 3, 34, -4))
        for k, (l, t) in enumerate(((16, 50), (15, 78))): box(w, s * 3, 34, -3 - k * .3, 6.4, l, 1.2, 'hair', art='feather', rot=(0, 0, s * -t), at=(s * 3, 34, -3))
        box(w, s * 5, 33, -3.4, 5, 5, 3, 'gold', art='plate')

# ---------------------------------------------------------------- colour
def noise(g, h, w, k):
    a = g.random((h // k + 2, w // k + 2)); y, x = np.mgrid[0:h, 0:w] / k; i, j = y.astype(int), x.astype(int); fy, fx = y - i, x - j
    return (a[i, j] * (1 - fy) + a[i + 1, j] * fy) * (1 - fx) + (a[i, j + 1] * (1 - fy) + a[i + 1, j + 1] * fy) * fx
def grain(g, h, w, ky, kx):
    """noise stretched along y: strands, brush marks"""
    a = g.random((int(h / ky) + 2, int(w / kx) + 2)); y, x = np.mgrid[0:h, 0:w].astype(float); y /= ky; x /= kx; i, j = y.astype(int), x.astype(int); fy, fx = y - i, x - j
    return (a[i, j] * (1 - fy) + a[i + 1, j] * fy) * (1 - fx) + (a[i, j + 1] * (1 - fy) + a[i + 1, j + 1] * fy) * fx
def paint(f, light):
    """one face: a value for every pixel (own pattern + baked light), then a colour of the ramp"""
    h, w = light.shape; g = seed(f['id']); m, art, side = f['mat'], f['art'], f['side']; y, x = np.mgrid[0:h, 0:w]; up = h - 1 - y; flat = side in ('top', 'bottom'); edge = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, up)); over = {}
    v = .5 + (noise(g, h, w, 5) - .5) * .16 + (g.random((h, w)) - .5) * .05; push = .95
    if m in ('fur', 'hair', 'pelt'):
        q = x + (grain(g, h, w, 9, 6) - .5) * 5; a = grain(g, h, w, 40, 2.1); b = grain(g, h, w, 26, 4.5); v = (.50 if m == 'hair' else .54) + (a - .5) * .50 + (b - .5) * .62 - .26 * (np.abs(b - .34) < .04) - .16 * ((x < 1) | (x == w - 1)) * (w > 5)      # strands gathered in clumps, a dark parting between them
        v += .16 * np.exp(-((y / h - .28) / .12) ** 2) - .22 * (up < 1 + (a * 6).astype(int)); push = 1.15
        if art == 'feather': q = np.abs(x - (w - 1) / 2); v = .70 - .30 * (q < .8) - .16 * ((y + q.astype(int)) % 5 == 0) + .14 * (x == w - 1) - .30 * (up < 3) - .16 * (y > h - 6)
        if art == 'mantle': v -= .10 * np.sin(x * .28 + b * 3) + .05
        if art == 'tabard':
            v = .62 + .10 * np.sin(x * .7); o = np.abs(x - (w - 1) / 2) / 1.0 + np.abs(y % 16 - 8) * .9; over = {(int(a), int(b)): (226, 160, 40) if o[a, b] > 2 else (255, 226, 110) for a, b in zip(*np.where((edge < 2) | (o < 4.5)))}
    if m == 'cloud': n = noise(g, h, w, 9); t = np.clip(up / max(1, h - 1), 0, 1) if not flat else .85; v = .16 + .56 * t + (n - .5) * .30 + .10 * (edge < 2) * (np.asarray(t) > .5)
    if art == 'quilt':
        q = 8; a, b = (x + (y // q % 2) * q // 2) % q, y % q; bulge = np.sin(np.pi * (a + .5) / q) * np.sin(np.pi * (b + .5) / q); v = .24 + .46 * bulge + .22 * ((a < 4) & (b < 3) & (a > 0) & (b > 0)) - .26 * ((a == q - 1) | (b == q - 1)) + .34 * ((a == q - 1) & (b == q - 1)); push = .8
    if art == 'plate': v += .02 + .36 * (y < 1) + .20 * (y == 1) + .18 * (x == 0) - .34 * (up < 1) - .20 * (x == w - 1) - (.26 * (edge == 3) - .14 * (edge == 4) if min(h, w) > 11 else 0) + .20 * (((x - y) % 17 < 2) & (edge > 4)); over = {(a, b): (255, 246, 190) for a in (1, h - 3) for b in (1, w - 3)} if min(h, w) > 11 else {}
    if art == 'bands': v += .34 * (y % 6 == 0) + .10 * (y % 6 == 1) - .40 * (y % 6 == 5) - .16 * (x == w - 1) + .12 * (((x // 3) % 2 == 0) & (y % 6 == 3))
    if art == 'belt': v += -.3 * (edge < 1) + .1 * (edge == 1); over = {(a, b): c for xx in range(2, w - 3, 6) for a, b, c in ((h // 2 - 1, xx, (255, 232, 140)), (h // 2 - 1, xx + 1, (246, 200, 76)), (h // 2, xx, (246, 200, 76)), (h // 2, xx + 1, (150, 96, 20)))}
    if art == 'boot': v += -.22 * (y % 7 == 6) + .16 * (y % 7 == 0) - .1 * (edge < 1)
    if art == 'gem':
        v += .3 * (edge < 1) * (y < h / 2) - .3 * (edge < 1) * (y >= h / 2); r = np.hypot(x - (w - 1) / 2, y - (h - 1) / 2); q = min(w, h) * .32
        if min(w, h) > 5: over = {(int(a), int(b)): (90, 50, 8) if r[a, b] > q else (236, 254, 255) if (x[a, b] - w / 2 + q * .35) ** 2 + (y[a, b] - h / 2 + q * .4) ** 2 < q * q * .13 else (120, 226, 255) if y[a, b] < h / 2 else (34, 120, 220) for a, b in zip(*np.where(r < q + 1.1))}
    if m == 'marble':
        n = noise(g, h, w, 13); c = noise(g, h, w, 9); vein = np.abs(c - .5) < .030; v = .52 + (n - .5) * .26 - .30 * vein + .10 * (np.abs(c - .5) < .05) * ~vein
        if art == 'muscle': v += .10 * np.sin(np.pi * (x + .5) / w) - .16 * (up < 2) - .10 * (edge < 1)
        if art == 'pec': v += .20 * np.sin(np.pi * (x + .5) / w) * np.sin(np.pi * np.clip((y + 2) / h, 0, 1)) + .10 * (y < 2) - .30 * (up < 2) - .16 * (edge < 1) - .04
        if art == 'finger': v += .16 * np.sin(np.pi * (x + .5) / w) - .34 * (x == 0) - .18 * (x == w - 1) - .18 * (up < 1) + .06
        over = {(int(a), int(b)): (222, 204, 140) for a, b in zip(*np.where((noise(g, h, w, 15) > .80) & ~vein & (edge > 0)))} if art != 'godface' else {}
    if m == 'cloth': n = grain(g, h, w, 30, 6); v = .56 + .30 * np.sin(np.pi * (x + .5) / w) + (n - .5) * .5 - .46 * (x < 1) - .30 * (x == w - 1) - .16 * (np.abs(n - .5) < .04)
    if m == 'mud':
        n = grain(g, h, w, 16, 5); c = noise(g, h, w, 4); v = .50 + (n - .5) * .46 + .12 * np.sin((x * .30 + n * 5) * 1.3) - .24 * (np.abs(n - .48) < .025) + .20 * (c > .80) - .18 * (c < .17)      # brush marks, creases, flecks of wet paint
        if art == 'knuckle': v += .22 * np.sin(np.pi * (x + .5) / w) * (y < h * .5) - .16 * (up < 3) - .14 * (edge < 1) - .18 * (np.abs(y - h * .5) < .8) * (edge > 2)
        if art == 'finger': v += .20 * np.sin(np.pi * (x + .5) / w) - .04 - .36 * (x < 2) - .30 * (x > w - 3) - .24 * ((np.abs(y - h * .45) < .8) | (np.abs(y - h * .56) < .8)) * (edge > 2)
        if art == 'nail': v = .84 + .1 * (y < 2) - .3 * (edge < 1)
        if art == 'drip': v = .50 + .40 * (np.abs(x - w * .3) < 1) - .20 * (x == w - 1) + .1 * (y < 2)
    if m == 'moss': v += (noise(g, h, w, 3) - .5) * .5 - .16 * (up < 3)
    if m == 'petal': r = np.hypot(x - (w - 1) / 2, y - (h - 1) / 2); v = .40 + r / max(r.max(), 1) * .5; over = {(int(a), int(b)): (255, 246, 170) for a, b in zip(*np.where(r < 1.3))} if min(w, h) > 2 else {}
    if art == 'chip': v = .48 + (noise(g, h, w, 5) - .5) * .5 + .20 * (y < 2) + .12 * (x < 1) - .2 * (up < 1) - .26 * (np.abs(noise(g, h, w, 8) - .5) < .03)
    if art == 'scales':         # plates of hide, no two alike, with a dark seam between them
        q = 9 if m == 'scale' else 6; near = np.full((h, w), 99.); next_ = near.copy(); who = np.zeros((h, w), int)
        for r in range(-1, h // q + 2):
            for c in range(-1, w // q + 2):
                e = np.hypot(x - (c + .5 + r % 2 * .5) * q - g.uniform(-1.6, 1.6), (y - (r + .5) * q - g.uniform(-1.4, 1.4)) * 1.12); new = e < near; next_ = np.where(new, near, np.minimum(next_, e)); who = np.where(new, r * 31 + c + 40, who); near = np.minimum(near, e)
        v = .56 + (np.array([seed(f['id'], k).random() for k in range(int(who.max()) + 1)])[who] - .5) * .30 - .030 * near + .012 * (h / 2 - y) / h * 8; v += .12; v = np.where(next_ - near < 1.3, .08, v) + .20 * ((next_ - near >= 1.5) & (next_ - near < 2.8) & (np.roll(next_ - near, 1, 0) < 1.5)); push = .7
    if art == 'clay': v = .80 + (noise(g, h, w, 5) - .5) * .24 + .08 * np.sin(np.pi * (x + .5) / w) - .12 * (up < 1); push = .7
    if art == 'dirt':           # the ground itself: clods and pebbles, as the block has them
        a = np.kron(g.random((h // 2 + 1, w // 2 + 1)), np.ones((2, 2)))[:h, :w]; v = .43 + (a - .5) * .38 + (noise(g, h, w, 8) - .5) * .36 + .12 * (y < 2) - .12 * (up < 2); push = .85
    if art == 'plates': v += .26 * (y % 7 == 0) + .10 * (y % 7 == 1) - .34 * (y % 7 == 6) + .08 * np.sin(np.pi * (x + .5) / w)
    if art == 'web': n = grain(g, h, w, 18, 4); v = .40 + .30 * (1 - y / h) + (n - .5) * .5 - .24 * (np.abs(n - .5) < .05) + .22 * (x < 1)
    if art == 'down': v = .62 + .16 * np.sin(np.pi * (x + .5) / w) - .16 * ((y + (x // 3) % 2 * 2) % 5 == 4) + .10 * ((y + (x // 3) % 2 * 2) % 5 == 0)
    if art in ('hairs', 'drip2'): n = grain(g, h, w, 24, 2.4); v = (.70 if art == 'hairs' else .40) + (n - .5) * .8 - .14 * (up < 2) + .12 * (y < 2) * (art == 'drip2')
    if art == 'flow': n = grain(g, h, w, 7, 9) if w > h else grain(g, h, w, 14, 3); v = .52 + (n - .5) * .9 + .16 * (y < 1); push = .5
    if art == 'wall': v = .66 + (noise(g, h, w, 11) - .5) * .20 + (g.random((h, w)) - .5) * .06 - .22 * (up < 2) + .10 * (y < 1) - .16 * ((y % 8 == 7) & (g.random((h, w)) < .5) & (noise(g, h, w, 10) > .55))
    if art == 'fold' and m == 'plaster': v = .62 + .22 * np.sin(np.pi * (x + .5) / w) - .22 * (x % 4 == 3)
    if art == 'tiles': r = y // 5; c = (x + r % 2 * 3) % 6; v = .50 + (g.random((h // 5 + 2, w // 6 + 3))[r, (x + r % 2 * 3) // 6] - .5) * .34 + .22 * (y % 5 == 0) - .30 * (y % 5 == 4) - .18 * (c == 5)
    if art == 'window': v = .74 - .4 * (np.abs(x - (w - 1) / 2) + np.abs(y - (h - 1) / 2)) / (w + h) * 2 + (((x + y) // 4 + (x - y) // 4) % 2) * .12; light = light * 0 + .5; over = {(int(a), int(b)): (92, 58, 26) for a, b in zip(*np.where((edge < 3) | (np.abs(x - (w - 1) / 2) < .8) | (np.abs(y - h * .45) < .8)))}
    if art == 'shield': r = np.maximum(np.abs(x - (w - 1) / 2) / w, np.abs(y - (h - 1) / 2) / h) * 2; v = .30 + .5 * (r > .84) + .16 * (((x - w / 2) * (y - h / 2)) > 0); over = {(int(a), int(b)): c for a, b in zip(*np.where((r <= .84) & (r > .34))) for c in ((196, 56, 48) if (x[a, b] - w / 2) * (y[a, b] - h / 2) > 0 else (248, 240, 214),)}
    if art == 'eye': over = {(int(a), int(b)): (18, 6, 6) if abs(x[a, b] - (w - 1) / 2) < 1 and 0 < y[a, b] < h - 1 else (255, 232, 120) if y[a, b] < h * .4 else (226, 40, 30) for a, b in zip(*np.where(y >= 0))}; light = light * 0 + .76
    if art == 'ceil': v = np.where(edge < 3, .72 - .14 * (edge == 2), .34 + .10 * ((x // 5) % 2) + (g.random((h, w)) - .5) * .08); q = np.abs(x - (w - 1) / 2) + np.abs(y - (h - 1) / 2); light = light * 0 + .55; over = {(int(a), int(b)): (246, 200, 76) if q[a, b] > 6 else (255, 240, 170) for a, b in zip(*np.where((q < 9) & (q != 6)))}
    if art == 'throat': v = .16 + .3 * (y / h)
    if side == 'front' and art in ('ladyface', 'maidface', 'mudface', 'sirenface', 'giantface'):
        dark, iris, white = {'ladyface': ((52, 24, 66), (200, 90, 230), (255, 255, 255)), 'maidface': ((110, 56, 30), (60, 130, 230), (255, 255, 255)), 'mudface': ((34, 16, 8), (34, 16, 8), (34, 16, 8)), 'sirenface': ((20, 100, 180), (255, 255, 255), (255, 255, 255)), 'giantface': ((26, 12, 6), (255, 190, 70), (255, 236, 150))}[art]; e = round(h * .46); c = (w - 1) / 2; u = w / 16
        for a in range(h):
            for z in range(w):
                q = abs(z - c) / u; k = a - e; big = art == 'giantface'
                if 1.4 < q < 5.4 and 0 <= k < 2 * u + big: over[(a, z)] = iris if 1.9 < q < 3.9 else white
                if 1.2 < q < 6 and -2 + (q < 2.6 and big) <= k < 0 + (q < 2.6) * big: over[(a, z)] = dark
                if q < (3.4 if big else 1.7) and k == round(6.2 * u): over[(a, z)] = dark if art not in ('ladyface', 'maidface') else (176, 60, 84)
        v += .08
    if m == 'light' and art is None: e = np.minimum(x, w - 1 - x); v = .10 + .95 * np.clip(e / max(1, w / 3.2), 0, 1) + .06 * (g.random((h, w)) - .5); light = light * 0 + .5
    if m == 'skin': v += .10 * np.sin(np.pi * (x + .5) / w) - .14 * (up < 2)
    if art == 'face' and side == 'front': over = face(w, h, .43, (74, 34, 26), (120, 226, 255)); v += .06
    if art == 'godface' and side == 'front': over = face(w, h, .40, (30, 40, 66), (150, 236, 255)); v += .04 - .16 * (np.abs(x - (w - 1) / 2) > 10.5)
    ramp = R[m]; k = np.clip(v + (light - .5) * push, 0, .999) * len(ramp); out = ramp[k.astype(int)].copy()
    for (a, b), c in over.items():
        if 0 <= a < h and 0 <= b < w: out[a, b] = np.array(c) * (.62 + .5 * light[a, b])
    return np.clip(out, 0, 255)
def face(w, h, at, dark, iris):
    """deep-set, stern eyes under a heavy brow; furrows between them"""
    o = {}; e = round(h * at)
    for s in (0, 1):
        q = lambda i: i if s == 0 else w - 1 - i
        for i in range(3, 11): o[(e - 3 + (i > 5) + (i > 8), q(i))] = dark; o[(e - 2 + (i > 5) + (i > 8), q(i))] = dark
        for i in range(4, 10): o[(e, q(i))] = (238, 246, 252) if 5 <= i <= 8 else dark; o[(e + 1, q(i))] = (238, 246, 252) if 5 <= i <= 8 else dark; o[(e + 2, q(i))] = dark
        for i in (6, 7): o[(e, q(i))] = iris; o[(e + 1, q(i))] = tuple(int(c * .55) for c in iris)
        for i, j in ((4, 4), (5, 5), (6, 5), (11, -5), (11, -6), (10, -7)): o[(e + j, q(i))] = tuple(int(c * .5 + 90) for c in dark)
    return o

# ---------------------------------------------------------------- put together
for make in (lindworm, vouivre, earthgiant, groundswell, siren, hall, maiden) if TWO else (wargod, cloudgod, fist, sword): make()
def hidden(f):
    """inside another box of the same joint: nobody ever sees it"""
    if not f['box']: return False
    pts = [sum((f['p'][i] * k for i, k in enumerate(((1 - a) * (1 - b), a * (1 - b), a * b, (1 - a) * b))), V((0, 0, 0))) + f['n'] * .05 for a in (.02, .5, .98) for b in (.02, .5, .98)]
    for o in BOXES[(f['model'], f['bone'])]:
        if o is f['box']: continue
        c, half, m, at = o; inv = m.transposed()
        if all(all(abs(q) <= e + .02 for q, e in zip(at + inv @ (p - at) - c, half)) for p in pts): return True
    return False
BOXES = {}
for f in F:
    if f['box'] and f['side'] == 'front': BOXES.setdefault((f['model'], f['bone']), []).append(f['box'])
F = [f for f in F if not hidden(f) and not (f['model'] in ('lindcoil', 'swell') and f['side'] == 'bottom') and not (f['art'] == 'ceil' and f['side'] != 'bottom')]
x = y = row = 0           # the sheet, packed in shelves; the four sides of the hall share their pixels where they look alike
SAME = {}
for f in sorted(F, key=lambda f: (-f['size'][1], -f['size'][0])):
    w, h = f['size']; key = (f['mat'], f['art'], f['size'], f['y0'] < 40 and f['model'] == 'hall', tuple(round(c) for c in f['n']) if f['side'] in ('top', 'bottom') else f['n'].x + f['n'].z > 0) if f['model'] in ('hall', 'lindcoil', 'swell') else f['id']
    if key in SAME: f['uv'] = SAME[key]['uv']; f['same'] = SAME[key]; continue
    SAME[key] = f
    if x + w > SIZE: x = 0; y += row; row = 0
    f['uv'] = (x, y); x += w; row = max(row, h)
print({m: sum(f['size'][0] * f['size'][1] for f in F if f['model'] == m and 'same' not in f) >> 10 for m in dict.fromkeys(f['model'] for f in F)}, 'thousand pixels')
assert y + row <= SIZE, y + row
print({m: sum(f['model'] == m for f in F) for m in dict.fromkeys(f['model'] for f in F)}, 'faces; sheet rows', y + row)
bpy.ops.wm.read_factory_settings(use_empty=True)
ORDER = list(dict.fromkeys(f['model'] for f in F)); ARM = {'armR': 1, 'foreR': 1, 'handR': 1, 'armL': -1, 'foreL': -1, 'handL': -1}
def spread(f, p): s = ARM.get(B[f['bone']][1], 0) if f['model'] in ('wargod', 'cloudgod', 'earthgiant') else 0; return p + V((ORDER.index(f['model']) * 200 + s * 22, 0, 0))      # arms held off the body, or their shadow stays on it
vs, fs, uvs = [], [], []
for f in F:
    i = len(vs); vs += [spread(f, p) for p in f['p']]; fs.append((i, i + 1, i + 2, i + 3)); (a, b), (w, h) = f['uv'] if 'same' not in f else (-9, -9), f['size'] if 'same' not in f else (0, 0); uvs += [((a + i * w) / SIZE, 1 - (b + h - j * h) / SIZE) for i, j in ((0, 0), (1, 0), (1, 1), (0, 1))]
me = bpy.data.meshes.new('all'); me.from_pydata(vs, [], fs); layer = me.uv_layers.new(name='uv')
for i, uv in enumerate(uvs): layer.data[i].uv = uv
ob = bpy.data.objects.new('all', me); s = bpy.context.scene; s.collection.objects.link(ob); im = bpy.data.images.new('light', SIZE, SIZE, float_buffer=True); im.colorspace_settings.name = 'Non-Color'
mat = bpy.data.materials.new('m'); mat.use_nodes = True; nt = mat.node_tree; nt.nodes['Principled BSDF'].inputs['Base Color'].default_value = (.8, .8, .8, 1); nt.nodes['Principled BSDF'].inputs['Roughness'].default_value = 1; tn = nt.nodes.new('ShaderNodeTexImage'); tn.image = im; nt.nodes.active = tn; me.materials.append(mat)
def sun(d, e, a): l = bpy.data.lights.new('s', 'SUN'); l.energy = e; l.angle = a; o = bpy.data.objects.new('s', l); o.rotation_mode = 'QUATERNION'; o.rotation_quaternion = V(d).to_track_quat('-Z', 'Y'); s.collection.objects.link(o)
sun((-.45, -.95, -.75), 2.1, .5); sun((.8, -.2, .5), .45, .8)
wd = bpy.data.worlds.new('w'); s.world = wd; wd.use_nodes = True; wd.node_tree.nodes['Background'].inputs[0].default_value = (1, 1, 1, 1); wd.node_tree.nodes['Background'].inputs[1].default_value = .62
s.render.engine = 'CYCLES'; s.cycles.samples = 24; s.cycles.device = 'CPU'; s.render.bake.margin = 0; bpy.context.view_layer.objects.active = ob; ob.select_set(True)
bpy.ops.object.bake(type='COMBINED', pass_filter={'DIRECT', 'INDIRECT', 'DIFFUSE'})
lit = np.array(im.pixels[:]).reshape(SIZE, SIZE, 4)[::-1, :, 0]; lit = np.clip(np.clip(lit, 0, 1.3) ** .75 * .80, .26, 1)
sheet = np.zeros((SIZE, SIZE, 4), np.uint8); g = seed('burn')
for f in F:
    if 'same' in f: continue
    (a, b), (w, h) = f['uv'], f['size']; sheet[b:b + h, a:a + w, :3] = paint(f, np.clip(lit[b:b + h, a:a + w], 0, 1)); sheet[b:b + h, a:a + w, 3] = np.kron(g.integers(236, 256, (h // 2 + 1, w // 2 + 1)), np.ones((2, 2)))[:h, :w]         # the alpha says in what order the pixels are painted in
from PIL import Image
Image.fromarray(sheet).save(OUT + '/magic_kit_painting%s.png' % ('_two' if TWO else ''), optimize=True)
E = .03
for m in ORDER:
    ids = [i for i, b in enumerate(B) if b[0] == m]
    with open(f'{OUT}/{m}.txt', 'w') as o:
        for i in ids: _, n, p, at = B[i]; o.write('b %s %d %.3f %.3f %.3f\n' % (n, -1 if p < 0 else ids.index(p), *at))
        for f in F:
            if f['model'] != m: continue
            (a, b), (w, h) = f['uv'], f['size']; o.write('q %d ' % ids.index(f['bone']) + ' '.join('%.3f %.3f %.3f %.5f %.5f' % (*p, (a + (w - E if i else E)) / SIZE, (b + (E if j else h - E)) / SIZE) for p, (i, j) in zip(f['p'], ((0, 0), (1, 0), (1, 1), (0, 1)))) + '\n')
