import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import numpy as np
# white, sky blue and gold feathers ('fur', 'hair', 'pelt' get the strand and shaft painting), silver for the armour
R['fur'] = np.array([[95, 118, 166], [143, 169, 210], [188, 209, 236], [226, 237, 250], [246, 250, 255], [255, 255, 255]], float)
R['hair'] = np.array([[20, 69, 126], [36, 112, 188], [61, 156, 228], [110, 196, 248], [174, 226, 255], [230, 247, 255]], float)
R['pelt'] = np.array([[90, 51, 6], [150, 96, 12], [206, 146, 26], [244, 194, 56], [255, 228, 122], [255, 248, 204]], float)
R['steel'] = np.array([[58, 70, 96], [102, 116, 142], [152, 166, 190], [198, 210, 228], [232, 239, 248], [255, 255, 255]], float)
R['ink'] = np.array([[10, 14, 26], [20, 28, 48], [32, 42, 70], [46, 58, 92], [62, 76, 114]], float)

# ---- one flight feather lying along +z (front), flat: quill at -z, sky tip at +z
model('wing_feather'); f = bone('f', -1, 0, 0, 0)
box(f, 0, -.7, -5, 1.2, 1.4, 26, 'gold')
box(f, -.5, -.45, -8, 7, .9, 7, 'fur', art='feather')
box(f, -.3, -.5, -1, 11, 1.0, 8, 'fur', art='feather')
box(f, .2, -.45, 6, 9, .9, 7, 'fur', art='feather')
box(f, .2, -.5, 11.5, 7, 1.0, 5, 'hair', art='feather')
box(f, 0, -.45, 15.5, 4, .9, 3.5, 'hair', art='feather')
box(f, -.2, -.5, 18, 2, 1.0, 2.4, 'hair')

# ---- the razor feather: narrow and long, a gold cutting edge
model('wing_blade'); f = bone('f', -1, 0, 0, 0)
box(f, 0, -.8, -13, 1.6, 1.6, 8, 'gold', art='plate')
box(f, 0, -1.1, -9.5, 7, 2.2, 1.6, 'gold', art='plate')
box(f, -1, -.5, -3, 4.6, 1.0, 12, 'fur', art='feather')
box(f, -.7, -.45, 7, 4, .9, 9, 'fur', art='feather')
box(f, -.3, -.5, 14, 3, 1.0, 6, 'hair', art='feather')
box(f, 0, -.45, 18.5, 1.6, .9, 4, 'hair')
box(f, 2.0, -.7, -1, 1.6, 1.4, 16, 'pelt', art='feather')
box(f, 1.4, -.65, 9, 1.4, 1.3, 7, 'pelt')

# ---- a great wing, root at 0, reaching +x, hanging in the upright plane: gold bone, coverts, secondaries, primaries
def feather(b, x, y, z, ln, wd, ang, body='fur', tip='hair'):
    """hangs from x,y: ang degrees from straight down towards +x"""
    at = (x, y, z)
    box(b, x, y - ln * .68, z, wd, ln * .68, 1.0, body, art='feather', rot=(0, 0, ang), at=at)
    box(b, x, y - ln * .90, z, wd * .82, ln * .24, 1.1, tip, art='feather', rot=(0, 0, ang), at=at)
    box(b, x, y - ln, z, wd * .46, ln * .11, 1.0, tip, rot=(0, 0, ang), at=at)

def wing(name, bonemat, white, blue):
    model(name); root = bone('root', -1, 0, 0, 0); arm = bone('arm', root, 0, 0, 0); tip = bone('tip', arm, 17, 6, 0)
    # arm bone, rising
    box(arm, 8.5, -1.4, 0, 20, 3.2, 2.8, bonemat, art='plate', rot=(0, 0, 19), at=(8.5, .2, 0))
    box(arm, .6, -2, 0, 4.4, 4.4, 3.4, bonemat, art='plate')
    for i, (x, ln) in enumerate(((2, 13), (5.5, 16), (9, 18), (12.5, 20), (16, 22))):
        feather(arm, x, x * .34 + .5, -.55 + .22 * (i % 2), ln, 5.2, 5 + i * 5, white, blue)
    for i, x in enumerate((2.5, 6.5, 10.5, 14.5)):
        feather(arm, x, x * .34 + 1.3, .75, 9 + i, 5.0, 8 + i * 6, white, white)
    for x in (3.5, 8, 12.5, 16):
        feather(arm, x, x * .34 + 2.0, 1.4, 4.6, 4.2, 25, white, white)
    # hand bone and primaries, fanning out to the point
    box(tip, 22.5, 6.6, 0, 13, 2.6, 2.4, bonemat, art='plate', rot=(0, 0, 9), at=(22.5, 7.9, 0))
    box(tip, 29, 7.4, 0, 3.2, 3.2, 2.0, bonemat, art='plate', rot=(0, 0, 40), at=(29, 9, 0))
    for i, (x, y, ang, ln) in enumerate(((18, 6.4, 30, 23), (20.5, 6.8, 42, 23), (23, 7.2, 54, 22), (25.5, 7.8, 67, 21), (27.5, 8.4, 80, 19), (29, 9, 94, 16))):
        feather(tip, x, y, -.7 + .28 * (i % 3), ln, 4.4, ang, white, blue)
    for i, (x, y, ang) in enumerate(((19, 7.4, 34), (22.5, 8, 52), (26, 8.6, 74))):
        feather(tip, x, y, .75, 10, 4.2, ang, white, white)

wing('wing_one', 'gold', 'fur', 'hair')
wing('wing_mailwing', 'gold', 'steel', 'pelt')

# ---- a lighter wing for where many are shown at once: bone and eight broad feathers, joints root, arm
model('wing_lite'); root = bone('root', -1, 0, 0, 0); arm = bone('arm', root, 0, 0, 0)
box(arm, 11, -1.4, 0, 24, 3, 2.6, 'gold', art='plate', rot=(0, 0, 18), at=(11, 0, 0))
for i, (x, y, ang, ln) in enumerate(((3, 1, 4, 13), (7.5, 2.4, 10, 17), (12, 3.8, 18, 20), (16.5, 5.2, 30, 22), (20, 6.4, 46, 22), (22, 7.2, 63, 21), (23, 7.8, 80, 19), (23.5, 8.2, 96, 15))):
    feather(arm, x, y, -.6 + .3 * (i % 3), ln, 6.4, ang)

# ---- a little wing of five feathers, for a flock of them
model('wing_tiny'); root = bone('root', -1, 0, 0, 0); arm = bone('arm', root, 0, 0, 0)
box(arm, 9, -1.5, 0, 20, 3.6, 2.6, 'gold', art='plate', rot=(0, 0, 18), at=(9, 0, 0))
for i, (x, y, ang, ln) in enumerate(((3, 1, 6, 14), (9, 3, 22, 19), (14, 4.6, 44, 21), (17, 5.8, 68, 20), (19, 6.6, 94, 16))):
    box(arm, x, y - ln * .7, -.6 + .3 * (i % 3), 7.4, ln * .7, 1.0, 'fur', art='feather', rot=(0, 0, ang), at=(x, y, 0))
    box(arm, x, y - ln, -.6 + .3 * (i % 3), 5.6, ln * .34, 1.1, 'hair', art='feather', rot=(0, 0, ang), at=(x, y, 0))

# ---- the hawk: front +z, wings flat (joints 1 2 right, 3 4 left), head 5, tail 6, legs 7
model('wing_hawk'); body = bone('body', -1, 0, 0, 0)
wr = bone('wr', body, 4, 2, 1); tr = bone('tr', wr, 15, 2, 1); wl = bone('wl', body, -4, 2, 1); tl = bone('tl', wl, -15, 2, 1)
head = bone('head', body, 0, 2, 7); tail = bone('tail', body, 0, 0, -8); legs = bone('legs', body, 0, -3, -2)
box(body, 0, -4, 0, 8, 8, 14, 'fur', art='feather')
box(body, 0, -4.6, 3, 6.6, 3, 7, 'pelt', art='feather')
box(body, 0, 3, -2, 6, 2, 11, 'hair', art='feather')
box(head, 0, -1, 10, 6.4, 6.4, 6, 'fur')
box(head, 0, 4.6, 8.6, 4, 1.6, 6, 'hair', art='feather', rot=(-14, 0, 0))
box(head, 0, .4, 14, 3.2, 2.8, 3, 'gold', art='plate')
box(head, 0, -1.4, 15.2, 2.2, 2.4, 1.6, 'gold')
for s in (1, -1):
    box(head, s * 3.0, 2.2, 11.6, .9, 1.6, 2.2, 'ink'); box(head, s * 3.1, 3.9, 11.4, 1.0, .9, 3.2, 'gold')
    b, t = (wr, tr) if s > 0 else (wl, tl)
    box(b, s * 9.5, 1.3, 3.5, 11, 2.0, 3, 'gold', art='plate')
    for i, (x, ln) in enumerate(((6, 9), (9, 10), (12, 11))):
        box(b, s * x, 1.5 + .2 * (i % 2), 2.5 - ln / 2, 3.6, 1.0, ln, 'fur', art='feather'); box(b, s * x, 1.45 + .2 * (i % 2), 2.5 - ln - 1.6, 2.8, 1.1, 3.4, 'hair', art='feather')
    box(b, s * 9.5, 2.6, .8, 11, .9, 4.6, 'fur', art='feather')
    box(t, s * 18.5, 1.4, 3.2, 8, 1.7, 2.6, 'gold', art='plate')
    for i, (x, ang, ln) in enumerate(((15.5, 8, 12), (18, 22, 13), (20.5, 38, 13), (22, 55, 12), (23, 72, 10))):
        at = (s * x, 2, 2.6)
        box(t, s * x, 1.4 + .25 * (i % 3), 2.6 - ln / 2, 3.2, 1.0, ln, 'fur', art='feather', rot=(0, -s * ang, 0), at=at)
        box(t, s * x, 1.35 + .25 * (i % 3), 2.6 - ln - 2.6, 2.4, 1.1, 5.4, 'hair', art='feather', rot=(0, -s * ang, 0), at=at)
for i, ang in enumerate((-34, -17, 0, 17, 34)):
    at = (0, .5, -7)
    box(tail, 0, .2 + .22 * (i % 2), -12, 3.8, 1.0, 10, 'fur', art='feather', rot=(0, ang, 0), at=at)
    box(tail, 0, .15 + .22 * (i % 2), -18, 3.2, 1.1, 3.4, 'hair', art='feather', rot=(0, ang, 0), at=at)
for s in (1, -1):
    box(legs, s * 2.4, -6.4, -1, 3.2, 3.6, 3.2, 'fur', art='feather')
    box(legs, s * 2.4, -9.4, -.6, 1.8, 3.4, 1.8, 'gold', art='plate')
    for dx in (-1.6, 0, 1.6):
        box(legs, s * 2.4 + dx, -10.6, 1.4, 1.1, 1.3, 4, 'gold'); box(legs, s * 2.4 + dx, -12.2, 3.6, .9, 2.4, 1.2, 'ink', rot=(-24, 0, 0))
    box(legs, s * 2.4, -10.6, -2.6, 1.1, 1.3, 2.8, 'gold'); box(legs, s * 2.4, -12, -3.8, .9, 2.2, 1.2, 'ink', rot=(24, 0, 0))

# ---- a raptor's foot the size of a man: feathered shank, gold toes, long hooked claws (root at the ankle, toes forward and down)
model('wing_talon'); foot = bone('foot', -1, 0, 0, 0)
box(foot, 0, -1, -4, 8, 8, 7, 'fur', art='feather', rot=(38, 0, 0), at=(0, 0, 0))
for dx in (-3.4, 0, 3.4):
    box(foot, dx, -2.6, -1.8, 3.4, 6, 2, 'fur', art='feather', rot=(34, 0, dx * 3), at=(dx, 3, -1.8))
    box(foot, dx, -5.4, -2.2, 2.4, 3, 1.6, 'hair', art='feather', rot=(34, 0, dx * 3), at=(dx, 3, -1.8))
box(foot, 0, -7, 1, 4.6, 8, 4.6, 'gold', art='bands')
for dx, yaw in ((-3.6, -24), (0, 0), (3.6, 24)):
    at = (dx * .5, -6, 2)
    box(foot, dx * .5, -8, 6.5, 2.8, 2.8, 9, 'gold', art='bands', rot=(14, yaw, 0), at=at)
    box(foot, dx * .5, -11.5, 11.5, 2.3, 4.5, 2.6, 'gold', art='bands', rot=(-8, yaw, 0), at=at)
    box(foot, dx * .5, -15.5, 12.0, 1.7, 4.6, 2.0, 'fur', rot=(-30, yaw, 0), at=at)
    box(foot, dx * .5, -18.6, 9.6, 1.1, 3.6, 1.3, 'ink', rot=(-58, yaw, 0), at=at)
box(foot, 0, -8, -3.5, 2.6, 2.6, 6, 'gold', art='bands', rot=(-18, 0, 0), at=(0, -6, 0))
box(foot, 0, -13, -6.6, 1.7, 4.6, 2.0, 'fur', rot=(34, 0, 0), at=(0, -7, -5))

# ---- a tuft of down
model('wing_down'); d = bone('d', -1, 0, 0, 0)
box(d, 0, -2, 0, 4.4, 4, 4.4, 'fur', art='down')
for x, y, z, w, m in ((3, 0, 1, 3, 'fur'), (-3, -1, -1, 2.8, 'hair'), (.5, 2.2, -1.5, 2.6, 'fur'), (-1, -3.8, 1.5, 2.4, 'fur'), (1, 1, 3, 2.4, 'hair')):
    box(d, x, y - w / 2, z, w, w, w, m, art='down', rot=(28, 40, 18))

# ---- the armour of the Wing Armour page, in pixels of a body (y 0 = its middle): each piece its own joint so that it can fly in
model('wing_mail'); chest = bone('chest', -1, 0, 0, 0); pr = bone('pr', -1, 0, 0, 0); pl = bone('pl', -1, 0, 0, 0); belt = bone('belt', -1, 0, 0, 0)
gr = bone('gr', -1, 0, 0, 0); gl = bone('gl', -1, 0, 0, 0); vr = bone('vr', -1, 0, 0, 0); vl = bone('vl', -1, 0, 0, 0); helm = bone('helm', -1, 0, 0, 0)
box(chest, 0, 1, 0, 9.4, 7.4, 5.6, 'steel', art='plate')
box(chest, 0, 7.2, 0, 10, 1.6, 6.2, 'gold', art='plate')
box(chest, 0, -.4, 0, 8.8, 1.8, 5.8, 'gold', art='bands')
box(chest, 0, 3.4, 2.8, 2.8, 2.8, 1, 'hair', art='gem')
for s in (1, -1):
    for i, a in enumerate((58, 80, 104)):
        box(chest, s * 3.6, 4.6 - i * 1.3, 2.9, 5, 1.3, .6, 'gold', rot=(0, 0, s * (a - 80)), at=(s * 1.4, 5 - i * 1.3, 2.9))
for s, b, gb, vb in ((1, pr, gr, vr), (-1, pl, gl, vl)):
    box(b, s * 7, 6, 0, 5.6, 3.4, 5.8, 'steel', art='plate'); box(b, s * 7.6, 8.8, 0, 4.4, 1.6, 6.2, 'gold', art='plate')
    for i in range(3):
        box(b, s * (9 + i * .7), 6.6 + i * 1.7, -.4 - i, 5.6 + i, 1.3, 3.6, 'fur' if i < 2 else 'hair', art='feather', rot=(0, 0, s * (24 + 12 * i)), at=(s * 8, 6.6 + i * 1.7, 0))
    box(vb, s * 6, -3.6, 0, 4.8, 5.4, 4.8, 'steel', art='plate'); box(vb, s * 6, 1.6, 0, 5.2, 1.2, 5.2, 'gold', art='plate')
    for i in range(3):
        box(vb, s * 8.9, -3 + i * 1.8, -1.4, .9, 1.4, 5, 'fur', art='feather', rot=(24, 0, 0), at=(s * 8.9, -2 + i * 1.8, 0))
    box(gb, s * 2.1, -16.4, 0, 4.8, 6.4, 5, 'steel', art='plate'); box(gb, s * 2.1, -10.4, 0, 5, 1.4, 5.2, 'gold', art='plate'); box(gb, s * 2.1, -16.6, 1.6, 4.6, 2, 4, 'gold', art='plate')
    for i in range(3):
        box(gb, s * 5.2, -14 + i * 1.5, -2.6 - i * .8, .9, 1.3, 4.4 + i, 'fur' if i < 2 else 'hair', art='feather', rot=(20 + 14 * i, 0, 0), at=(s * 5.2, -13.4 + i * 1.5, 0))
    box(helm, s * 4.7, 11, -.8, 1.2, 2.4, 3.6, 'gold', art='plate')
    for i in range(3):
        box(helm, s * 5.0, 12 + i * 1.5, -3.6 - i * .8, .9, 1.3, 5 + i, 'fur' if i < 2 else 'hair', art='feather', rot=(16 + 12 * i, 0, 0), at=(s * 5, 12 + i * 1.5, -1))
box(belt, 0, -2.4, 0, 9.6, 2, 5.8, 'gold', art='belt')
for x in (-3.2, 0, 3.2):
    for z in (2.6, -2.6):
        box(belt, x, -7.2, z, 2.9, 4.8, .9, 'fur', art='feather', rot=(-14 if z > 0 else 14, 0, 0), at=(x, -2.4, z)); box(belt, x, -9, z, 2.2, 2, 1.0, 'hair', art='feather', rot=(-14 if z > 0 else 14, 0, 0), at=(x, -2.4, z))

# ---- the mantle: a collar and three rows of feathers down the back (the back is -z)
model('wing_mantle'); col = bone('collar', -1, 0, 0, 0); r1 = bone('r1', col, 0, 7, -3); r2 = bone('r2', r1, 0, 2, -4); r3 = bone('r3', r2, 0, -3, -5)
box(col, 0, 6.6, -3.2, 13, 3, 2.4, 'gold', art='plate')
for s in (1, -1):
    box(col, s * 5.8, 6.8, -.4, 3.2, 2.6, 5.4, 'gold', art='plate'); box(col, s * 2.8, 7, 2.6, 3.4, 2, .8, 'gold', art='plate')
    for i, (ang, ln, tipm) in enumerate(((28, 12, 'hair'), (52, 14, 'hair'), (78, 13, 'hair'), (104, 11, 'fur'))):
        at = (s * 5.6, 7.6, -1.4 - i * .5); rz = -s * ang
        box(col, s * 5.6, 7.6, -1.4 - i * .5, 3.6, ln * .72, 1.0, 'fur', art='feather', rot=(-14, 0, rz), at=at)
        box(col, s * 5.6, 7.6 + ln * .68, -1.4 - i * .5, 2.8, ln * .34, 1.1, tipm, art='feather', rot=(-14, 0, rz), at=at)
def row(b, y, n, wd, ln, z, spread, tipm):
    for i in range(n):
        u = i - (n - 1) / 2
        x = u * wd * .86; zz = z - .25 * (i % 2)
        box(b, x, y - ln * .7, zz, wd, ln * .7, 1.0, 'fur', art='feather', rot=(9, 0, u * spread), at=(x, y, zz))
        box(b, x, y - ln * .92, zz, wd * .8, ln * .24, 1.1, tipm, art='feather', rot=(9, 0, u * spread), at=(x, y, zz))
        box(b, x, y - ln, zz, wd * .42, ln * .1, 1.0, tipm, rot=(9, 0, u * spread), at=(x, y, zz))
row(r1, 8, 5, 3.6, 9, -3.9, 5, 'fur')
row(r2, 3, 6, 3.8, 11, -4.6, 7.5, 'hair')
row(r3, -2, 7, 3.8, 14, -5.2, 8.5, 'hair')
finish(sys.argv[1], 'magic_kit_draft', 512)

# the card asks white-lilac: turn the sky blues to lilac, then lay the swatches for the parts drawn in Java in the bottom 64 rows
from PIL import Image
im = np.array(Image.open(sys.argv[1] + '/magic_kit_draft.png').convert('RGBA')); assert not im[448:].any()
r, g_, b = [im[..., i].astype(float) for i in range(3)]
blue = (b > r + 18) & (b > 60)
im[..., 0] = np.where(blue, np.clip(r * .55 + b * .42, 0, 255), r).astype(np.uint8)
im[..., 1] = np.where(blue, np.clip(g_ * .78, 0, 255), g_).astype(np.uint8)
def ramp2(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
g = np.random.default_rng(3)
y, x = np.mgrid[0:32, 0:32].astype(float)
def put(u, pal, v):
    p = ramp2(pal); o = np.zeros((32, 32, 4), np.uint8); o[..., :3] = p[np.clip((v * len(p)).astype(int), 0, len(p) - 1)]; o[..., 3] = 255; im[448:480, u:u + 32] = o
barb = .62 + (g.random((32, 32)) - .5) * .16 - .3 * (((x + np.abs(y - 16)) % 6) < 1.5) - .25 * (np.abs(y - 16) < 1)
put(0, 'B4ACD0 CFC8E6 E6E2F4 F6F4FF FFFFFF', barb + .15)                 # white feather
put(32, '5A4A8A 7A68B0 9C8AD0 BCAEE6 DCD2F8', barb)                      # lilac
put(64, '6E4A0E 9A7014 C89A26 ECC44A FFE486', barb)                      # gold
put(96, 'E8E4FF F4F0FF FFFFFF', g.random((32, 32)))                      # light
put(128, '24183E 372660 4E3884 6A50A8', barb)                            # deep violet
put(192, 'FFFFFF', x * 0)
Image.fromarray(im).save(sys.argv[1] + '/magic_kit_draft.png', optimize=True)
