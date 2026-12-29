"""Scale Magic figures (own designs, cube built, Minecraft-like): the courtroom. Gold, white marble, dark judge's wood.
Run: bv/bin/python -W ignore models.py out     Standing things stand on y 0 with their front to +z."""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.0

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['wood'] = ramp('1E0A06 36140A 522010 6E2E16 8C4222 AA5C30')      # judge's mahogany
R['red'] = ramp('36060A 5C0A10 8C1418 B82420 DA4430 F07050')       # the court's cloth
R['ink'] = ramp('0A0810 141020 1E1830 2A2244 3A305A 4E447A')       # dark stone

def cube(b, x, y, z, w, h, d, mat, art=None, rot=(0, 0, 0), at=None): box(b, x, y - h / 2, z, w, h, d, mat, rot=rot, at=at, art=art)      # y = middle

# ---------------------------------------------------------------- the gavel: head along x, handle down -y, middle of the head at 0
model('scale_gavel'); s = bone('gavel', -1, 0, 0, 0)
cube(s, 0, 0, 0, 22, 12, 12, 'wood', 'bands'); cube(s, 0, 0, 0, 22, 10, 10, 'wood', rot=(45, 0, 0))
for a in (-1, 1):
    cube(s, a * 13, 0, 0, 5, 15, 15, 'gold', 'plate'); cube(s, a * 16.5, 0, 0, 2.4, 11, 11, 'gold', 'plate'); cube(s, a * 7.5, 0, 0, 1.8, 13.4, 13.4, 'gold')
cube(s, 0, -9, 0, 6.5, 6, 6.5, 'gold', 'plate'); cube(s, 0, -22, 0, 4.2, 22, 4.2, 'wood', 'belt')
cube(s, 0, -34, 0, 6, 4, 6, 'gold', 'plate'); cube(s, 0, -37.5, 0, 3.6, 3, 3.6, 'gold')

# ---------------------------------------------------------------- the block it strikes: foot at 0
model('scale_block'); s = bone('block', -1, 0, 0, 0)
box(s, 0, 0, 0, 30, 4, 30, 'wood', art='plate'); box(s, 0, 4, 0, 26, 3, 26, 'gold', art='plate'); box(s, 0, 7, 0, 22, 4, 22, 'wood', art='bands')

# ---------------------------------------------------------------- a court weight: foot at 0, 24 high, ring on top
model('scale_weight'); s = bone('weight', -1, 0, 0, 0)
box(s, 0, 0, 0, 20, 3, 20, 'gold', art='plate'); box(s, 0, 3, 0, 17, 11, 17, 'gold', art='plate'); box(s, 0, 14, 0, 14, 3, 14, 'gold')
box(s, 0, 17, 0, 8, 2, 8, 'ink', art='plate')
for a in (-1, 1): box(s, a * 3.4, 19, 0, 2.2, 6, 2.6, 'gold')
box(s, 0, 23.4, 0, 9, 2.2, 2.6, 'gold', art='plate')
cube(s, 0, 8.5, 8.8, 7, 7, 1, 'ink', rot=(0, 0, 45)); cube(s, 0, 8.5, 9.4, 3, 3, 1, 'light', rot=(0, 0, 45))
cube(s, 0, 8.5, -8.8, 7, 7, 1, 'ink', rot=(0, 0, 45))

# ---------------------------------------------------------------- a marble column of the court: foot at 0, 64 high
model('scale_column'); s = bone('column', -1, 0, 0, 0)
box(s, 0, 0, 0, 18, 4, 18, 'marble', art='plate'); box(s, 0, 4, 0, 14, 3, 14, 'gold', art='plate')
box(s, 0, 7, 0, 10, 46, 10, 'marble', art='muscle'); box(s, 0, 7, 0, 10, 46, 10, 'marble', art='muscle', rot=(0, 45, 0))
box(s, 0, 53, 0, 14, 3, 14, 'gold', art='plate'); box(s, 0, 56, 0, 18, 5, 18, 'marble', art='plate'); box(s, 0, 61, 0, 14, 3, 14, 'gold', art='plate')

# ---------------------------------------------------------------- the judge's bench with its high chair: foot at 0, front +z, 56 wide
model('scale_bench'); s = bone('bench', -1, 0, 0, 0)
box(s, 0, 0, 0, 62, 4, 30, 'ink', art='plate')                                   # dais
box(s, 0, 4, 4, 36, 24, 14, 'wood', art='bands'); box(s, 0, 28, 5, 40, 4, 18, 'wood', art='plate'); box(s, 0, 28.5, 14.4, 40, 2, 1, 'gold', art='plate')
for a in (-1, 1):
    box(s, a * 24, 4, 2, 12, 18, 14, 'wood', art='bands'); box(s, a * 24, 22, 2, 14, 3, 16, 'gold', art='plate')
    box(s, a * 18.5, 4, 11.6, 3, 24, 2, 'gold', art='plate'); box(s, a * 29, 25, 2, 3, 9, 3, 'gold'); box(s, a * 29, 34, 2, 5, 5, 5, 'gold', art='plate')
# the emblem on the front: a little balance
box(s, 0, 8, 11.6, 2, 14, 1, 'gold'); box(s, 0, 21, 11.8, 20, 2, 1, 'gold'); box(s, 0, 7, 11.8, 9, 2, 1, 'gold')
for a in (-1, 1): box(s, a * 9, 16, 12, .9, 5, .8, 'gold'); box(s, a * 9, 14, 12, 7, 2.4, 1.2, 'gold', art='plate')
box(s, 0, 4, -12, 26, 52, 4, 'wood', art='bands'); box(s, 0, 12, -9.6, 18, 36, 1, 'red', art='fold')  # the chair
box(s, 0, 56, -12, 30, 4, 6, 'gold', art='plate'); box(s, 0, 60, -12, 16, 4, 5, 'gold', art='plate'); box(s, 0, 64, -12, 6, 6, 4, 'gold', art='plate')
for a in (-1, 1): box(s, a * 14.5, 4, -12, 3.4, 56, 5, 'gold', art='plate'); box(s, a * 14.5, 60, -12, 5, 5, 5, 'gold', art='plate')

# ---------------------------------------------------------------- the law wyrm's head (front +z) and one segment of its body
model('scale_wyrmhead'); h = bone('head', -1, 0, 0, 0); j = bone('jaw', h, 0, -3, -6)
box(h, 0, -3, -2, 18, 12, 16, 'gold', art='plate'); box(h, 0, -3, 11, 13, 8, 12, 'gold', art='plate'); box(h, 0, -3, 19, 9, 6, 5, 'gold')
box(h, 0, 9, -3, 12, 3, 12, 'gold', art='plate'); box(h, 0, 4.4, 17, 3, 3, 8, 'gold', art='plate')
for a in (-1, 1):
    box(h, a * 9.2, 1, 3, 1.4, 5, 7, 'ink'); box(h, a * 10, 2.2, 4, 1.2, 3, 4, 'light')
    box(h, a * 8, 7.5, 3, 5, 3, 11, 'gold', art='plate')                           # brow
    for k in range(4): box(h, a * (6 + k * 1.5), 9 + k * 3.2, -8 - k * 4.4, 4.2 - k * .8, 4.2 - k * .8, 7, 'marble', rot=(30, a * -14, 0))   # horns
    for k in range(3): box(h, a * (10 + k * 1.2), -2 + k * 3.4, -7 - k * 2, 2, 3, 12 - k * 2, 'gold', art='plate', rot=(14, a * -24, 0))       # frills
    for k in range(4): box(h, a * (5.6 - k * .5), -6, 8 + k * 4, 1.6, 3.4, 1.6, 'fang')
box(j, 0, -10, 1, 13, 4, 16, 'gold', art='plate'); box(j, 0, -10, 13, 9, 3, 10, 'gold', art='plate'); box(j, 0, -6.4, 6, 9, .8, 20, 'red')
for a in (-1, 1):
    for k in range(3): box(j, a * (4.8 - k * .5), -6, 7 + k * 4.4, 1.4, 3, 1.4, 'fang')

model('scale_seg'); s = bone('seg', -1, 0, 0, 0)
cube(s, 0, 0, 0, 13, 13, 11, 'gold'); cube(s, 0, 0, 0, 11, 11, 11.4, 'gold', rot=(0, 0, 45))
cube(s, 0, 7.6, -1.6, 8, 3, 11, 'gold', 'plate', rot=(12, 0, 0)); cube(s, 0, 10.4, -4.4, 2.6, 5, 6, 'marble', rot=(34, 0, 0))
for a in (-1, 1): cube(s, a * 7.6, .6, -1.6, 2.4, 9, 11, 'gold', 'plate', rot=(0, a * -12, 0))
cube(s, 0, -7.4, -.6, 8, 2.4, 10, 'marble', 'plate', rot=(8, 0, 0))

# ---------------------------------------------------------------- a wing of justice, root at 0, reaching +x (white marble feathers, gold bone)
model('scale_wing'); w = bone('wing', -1, 0, 0, 0)
for k in range(5): cube(w, 4 + k * 9.6, k * 4.6 - k * k * .45, 0, 12, 5, 4.4, 'gold', 'plate', rot=(0, 0, 24 - k * 7))
for k in range(9):
    x = 6 + k * 5.2; top = (x - 4) / 9.6 * 4.6 - ((x - 4) / 9.6) ** 2 * .45; l = 14 + k * 3.0 - (8 if k == 8 else 0)
    cube(w, x, top - l / 2, -.6 - (k % 2) * .8, 5.6, l, 1.6, 'marble', 'plate', rot=(0, 0, k * 4.2), at=(x, top, 0))
    cube(w, x, top - l * .24, .7 + (k % 2) * .5, 5, l * .48, 1.6, 'gold' if k % 3 == 0 else 'marble', 'plate', rot=(0, 0, k * 3.6), at=(x, top, 0))

# ---------------------------------------------------------------- the law shield: a kite of gold plates, middle at 0, front +z, 40 wide 54 high
model('scale_kite'); s = bone('shield', -1, 0, 0, 0)
for i, (y, wdt, hgt) in enumerate(((19, 40, 10), (9, 40, 10), (-1, 34, 10), (-11, 24, 10), (-20, 14, 8), (-27, 6, 6))):
    cube(s, 0, y, 0, wdt, hgt, 3, 'marble' if i % 2 else 'marble', 'plate')
    for a in (-1, 1): cube(s, a * (wdt / 2 + .6), y, .8, 3.4, hgt + .4, 4.4, 'gold', 'plate')
cube(s, 0, 25.4, .8, 45, 4, 4.4, 'gold', 'plate')
cube(s, 0, -3, 2.2, 3, 34, 1.6, 'gold', 'plate'); cube(s, 0, 13, 2.6, 28, 2.6, 1.6, 'gold', 'plate'); cube(s, 0, -19, 2.4, 11, 2.6, 1.6, 'gold')
for a in (-1, 1): cube(s, a * 13, 8.5, 2.8, .9, 7, .9, 'gold'); cube(s, a * 13, 4, 3, 9, 3, 2, 'gold', 'plate')
cube(s, 0, 13, 3.4, 6, 6, 1.6, 'ink', rot=(0, 0, 45)); cube(s, 0, 13, 4.4, 3, 3, 1, 'light', rot=(0, 0, 45))

# ---------------------------------------------------------------- the balance: a post (foot at 0, pivot at 56), a beam (middle at 0, ends at x +-30), a pan hanging from 0
model('scale_post'); s = bone('post', -1, 0, 0, 0)
box(s, 0, 0, 0, 22, 4, 22, 'wood', art='plate'); box(s, 0, 4, 0, 16, 3, 16, 'gold', art='plate'); box(s, 0, 7, 0, 7, 40, 7, 'gold', art='plate'); box(s, 0, 47, 0, 10, 3, 10, 'gold'); box(s, 0, 50, 0, 4, 8, 4, 'gold', art='plate')
cube(s, 0, 62, 0, 9, 9, 3, 'gold', 'plate', rot=(0, 0, 45), at=(0, 62, 0)); cube(s, 0, 62, 0, 3.4, 3.4, 4, 'light', rot=(0, 0, 45), at=(0, 62, 0))
model('scale_beam'); s = bone('beam', -1, 0, 0, 0)
cube(s, 0, 0, 0, 58, 3.6, 3.6, 'gold', 'plate'); cube(s, 0, 0, 0, 30, 5, 4.4, 'gold', 'plate'); cube(s, 0, 0, 0, 9, 9, 6, 'gold', 'plate', rot=(0, 0, 45))
cube(s, 0, 0, 3.4, 4, 4, 1, 'light', rot=(0, 0, 45))
for a in (-1, 1): cube(s, a * 30, 0, 0, 5, 7, 5, 'gold', 'plate'); cube(s, a * 30, 5.5, 0, 2.2, 4, 2.2, 'gold')
model('scale_pan'); s = bone('pan', -1, 0, 0, 0)
cube(s, 0, -1, 0, 4, 3, 4, 'gold', 'plate')
for a, b in ((-1, 0), (1, 0), (0, 1), (0, -1)):
    cube(s, a * 6.2, -15.5, b * 6.2, 1.3, 30, 1.3, 'gold', rot=(-22.5 * b, 0, 22.5 * a), at=(a * 6.2, -15.5, b * 6.2))
    for k in range(3): cube(s, a * (2.6 + k * 3.8), -6.4 - k * 9.1, b * (2.6 + k * 3.8), 2.4, 2.4, 2.4, 'gold')
cube(s, 0, -31.5, 0, 26, 2.4, 26, 'gold', 'plate'); cube(s, 0, -34, 0, 18, 2.6, 18, 'gold', 'plate'); cube(s, 0, -36.4, 0, 8, 2.2, 8, 'wood', 'plate')
for a in (-1, 1): cube(s, a * 13, -29.6, 0, 2, 2.4, 28, 'gold', 'plate'); cube(s, 0, -29.6, a * 13, 28, 2.4, 2, 'gold', 'plate')

finish(sys.argv[1], 'magic_kit_draft', 512)

# swatches for the parts drawn in Java, bottom 64 rows
from PIL import Image
im = np.array(Image.open(sys.argv[1] + '/magic_kit_draft.png').convert('RGBA')); assert not im[448:].any()
g = np.random.default_rng(3)
y, x = np.mgrid[0:32, 0:32].astype(float)
def put(u, pal, v):
    p = ramp(pal); o = np.zeros((32, 32, 4), np.uint8); o[..., :3] = p[np.clip((v * len(p)).astype(int), 0, len(p) - 1)]; o[..., 3] = 255; im[448:480, u:u + 32] = o
edge = (x < 2) | (y < 2) | (x > 29) | (y > 29)
base = .55 + (g.random((32, 32)) - .5) * .2 + .25 * (((x + y) % 16) < 3) - .3 * edge
put(0, '5A3406 8A5A0E B8841C E0B030 F8D860 FFF4B0', base)                                    # gold plate
put(32, '2A1804 4A2C08 6E460E 96661A BC8A28', base)                                          # dark gold
put(64, '8A8CA0 B4B6C8 D6D8E4 ECEEF6 FFFFFF', .7 - .5 * (np.abs(((x * 2 + y + (g.random((32, 32)) * 3)) % 23) - 3) < 1.2) + (g.random((32, 32)) - .5) * .15)   # marble
put(96, 'F8E8A0 FFF4C0 FFFBE0 FFFFFF', g.random((32, 32)))                                   # pale light
put(128, '1C0830 341060 521C90 7430C0 A060E8 D0A8FF', base)                                  # foreign magic (violet)
put(160, '0E3A38 1C6660 2E968A 52C4B4 90EEDC', base)                                         # teal seal
put(192, 'FFFFFF', x * 0)
Image.fromarray(im).save(sys.argv[1] + '/magic_kit_draft.png', optimize=True)
