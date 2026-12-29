"""Vine Magic figures: a thorn dart, a three-clawed vine hook, a vine serpent's head, the strangling bloom and a bud. Blocky, pixel textured, own designs.
The bottom 64 rows of the sheet are pixel swatches (vine bark, two leaves, a petal, moss, soil, thorn wood) for the parts drawn in Java.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.0

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['leaf'] = ramp('163A10 24561A 37761F 52992A 76BC38 A6DC52')
R['vine'] = ramp('13300E 1E4A14 2E661C 468626 66A832 96CC48')
R['lime'] = ramp('2E5A14 4E8A1E 78B82C A6DC40 D2F668 F4FFB0')
R['thorn'] = ramp('3C2A14 6A5024 9C8240 CDB66A EBDD9C FFF8D0')
R['pink'] = ramp('6E1446 A62464 DA3E7E F86A94 FF9CAE FFD2D0')
R['cream'] = ramp('A08850 CDB87A EADFA4 FAF4CE FFFFF0')
R['maw'] = ramp('1E040E 3C0A1C 68142C 98283A C44A4A')
R['sun'] = ramp('8A5206 C4860C ECB41C FFDC40 FFF284 FFFCD0')

def b0(): return bone('body', -1, 0, 0, 0)
def cube(b, x, y, z, w, h, d, mat, rot=(0, 0, 0), at=None, art='chip'): box(b, x, y, z, w, h, d, mat, rot=rot, at=at, art=art)
def mid(b, x, y, z, w, h, d, mat, rot=(0, 0, 0), at=None, art='chip'): box(b, x, y - h / 2, z, w, h, d, mat, rot=rot, at=at, art=art)      # y is the middle

# the thorn dart: a long thorn along +z, a knot of vine behind it, leaves for fletching
model('vine_dart'); b = b0()
mid(b, 0, 0, -6, 5, 5, 4, 'vine', art='bands'); mid(b, 0, 0, -6, 6, 2, 2, 'lime'); mid(b, 0, 0, -6, 2, 6, 2, 'lime')
mid(b, 0, 0, -1.5, 4.6, 4.6, 5, 'thorn', rot=(0, 0, 45), art='flow'); mid(b, 0, 0, 3.5, 3.4, 3.4, 5.5, 'thorn', rot=(0, 0, 45), art='flow')
mid(b, 0, 0, 8.5, 2.3, 2.3, 5, 'thorn', rot=(0, 0, 45), art='flow'); mid(b, 0, 0, 12.6, 1.2, 1.2, 3.6, 'cream', rot=(0, 0, 45))
for k in range(3):      # barbs that lean back
    a = k * 120; r = math.radians(a)
    mid(b, math.sin(r) * 2.8, math.cos(r) * 2.8, -1.0, 1.2, 3.2, 1.2, 'cream', rot=(-34 * math.cos(r), 34 * math.sin(r), -a), at=(math.sin(r) * 1.8, math.cos(r) * 1.8, 0))
for k in range(3):      # three leaf vanes
    a = k * 120 + 60
    for j, (w, z, out) in enumerate(((3, -7.5, 3.6), (5, -10.5, 4.2), (3.4, -13.5, 4.0))):
        r = math.radians(a); mid(b, math.sin(r) * out, math.cos(r) * out, z, .9, w, 3.4, 'leaf', rot=(0, 0, -a), art='flow')
mid(b, 0, 0, -11, 2.4, 2.4, 6, 'vine', art='bands')

# the hook: a knot of wound vine with three claws that reach forward and curl back in
model('vine_hook'); b = b0()
mid(b, 0, 0, -2, 6, 6, 6, 'vine', art='bands'); mid(b, 0, 0, -1, 7.2, 2, 2, 'lime'); mid(b, 0, 0, -3.6, 2, 7.2, 2, 'lime')
for k in range(3):
    a = math.radians(k * 120)
    def at(out, z, a=a): return (math.sin(a) * out, math.cos(a) * out, z)
    def seg(p, q, w, mat, a=a, art='flow'):
        (o0, z0), (o1, z1) = p, q; ln = math.hypot(o1 - o0, z1 - z0); tilt = math.degrees(math.atan2(o1 - o0, z1 - z0))
        c = at((o0 + o1) / 2, (z0 + z1) / 2)
        cube(b, c[0], c[1] - w / 2, c[2], w, w, ln + w * .5, mat, rot=(-tilt * math.cos(a), tilt * math.sin(a), 0), art=art)
    seg((2, 0), (6.4, 4), 2.8, 'vine'); seg((6.4, 4), (7.6, 9), 2.4, 'thorn'); seg((7.6, 9), (5.2, 12.6), 1.9, 'thorn'); seg((5.2, 12.6), (2.6, 13.2), 1.2, 'cream', art='chip')
    seg((7.2, 6), (10.4, 3.6), 1.2, 'cream', art='chip')

# the serpent's head: wound vine over a blocky skull, a jaw, thorn fangs, yellow eyes, a crest of leaves
model('vine_serpent'); b = b0(); j = bone('jaw', b, 0, -1, -3)
mid(b, 0, 1.0, 0, 10, 5, 10, 'vine', art='scales'); mid(b, 0, 0.4, 7.5, 7.6, 3.6, 6, 'vine', art='scales'); mid(b, 0, 0.6, 11.2, 5.4, 3, 2.4, 'leaf', art='scales')
mid(b, 0, 3.9, -1, 7, 1.6, 7, 'lime', art='bands'); mid(b, 0, 2.8, 6, 5.4, 1.6, 6, 'lime', art='bands')
for s in (1, -1):
    mid(b, s * 3.6, 3.4, 3.4, 3.6, 2.2, 4.6, 'leaf', rot=(8, s * -8, s * -20))                        # brows
    mid(b, s * 5.1, 1.7, 3.6, .9, 2.6, 3.0, 'sun', art=None); mid(b, s * 5.55, 1.7, 4.0, .5, 2.0, .9, 'maw', art=None)
    mid(b, s * 2.6, -2.6, 9.4, 1.3, 3.4, 1.3, 'cream', rot=(8, 0, 0)); mid(b, s * 2.9, -2.0, 5.6, 1.0, 2.0, 1.0, 'cream')   # fangs
    mid(b, s * 1.7, 2.6, 11.6, 1.2, 1.2, 1.2, 'maw', art=None)                                          # nostrils
    mid(b, s * 5.6, -0.4, -3.6, 1.8, 1.8, 7, 'lime', rot=(0, s * -16, 0), art='bands')                  # whisker vines
mid(b, 0, -1.3, 6, 6.4, .8, 9, 'maw', art=None)
mid(j, 0, -3.0, 2.5, 8.4, 2.4, 10, 'vine', art='scales'); mid(j, 0, -2.9, 8.6, 6, 2.0, 3.6, 'leaf', art='scales'); mid(j, 0, -1.7, 3.5, 6, .7, 9, 'maw', art=None)
for s in (1, -1): mid(j, s * 2.4, -0.6, 8.8, 1.1, 2.6, 1.1, 'cream'); mid(j, s * 3.6, -0.9, 4.6, .9, 1.8, .9, 'cream')
for k, (w, h, z, tilt) in enumerate(((2.4, 9, -4.5, -48), (2.0, 7.5, -1.6, -40), (1.6, 6, 1.2, -34))):
    cube(b, 0, 2.6, z, w, h, 3.4 - k * .4, 'leaf', rot=(tilt, 0, 0), at=(0, 2.6, z), art='flow')
    for s in (1, -1): cube(b, s * 4, 1.8, z - 1, 1.2, h * .82, 2.8, 'leaf', rot=(tilt - 6, 0, s * -42), at=(s * 4, 1.8, z - 1), art='flow')
mid(b, 0, .2, -6.4, 7.6, 6, 3.2, 'vine', art='bands'); mid(b, 0, .2, -8.6, 6, 5, 2.4, 'leaf', art='bands')

# the strangling bloom: six great petals, each on its own hinge, a mouth ringed with teeth, sepals under it
model('vine_bloom'); b = b0()
P = []
for k in range(6):
    g = math.radians(k * 60); P.append(bone('petal%d' % k, b, math.sin(g) * 3.4, 0, math.cos(g) * 3.4))
for k in range(6):
    a = k * 60; g = math.radians(a); p = P[k]
    def put(d, y, w, ln, t, mat, art='flow', p=p, a=a, g=g):
        mid(p, math.sin(g) * d, y, math.cos(g) * d, w, t, ln, mat, rot=(0, a, 0), art=art)
    put(5.4, .2, 5, 4, 1.2, 'pink'); put(9.2, .5, 7.6, 4.4, 1.2, 'pink'); put(12.8, .9, 6.2, 3.6, 1.1, 'pink'); put(15.4, 1.5, 3.4, 2.4, 1.0, 'pink')
    put(8.6, 1.3, 1.2, 8, .5, 'cream', art='chip')
    for s in (1, -1):
        d, off = 9.8, 2.2 * s; mid(p, math.sin(g) * d + math.cos(g) * off, 1.3, math.cos(g) * d - math.sin(g) * off, 1.2, .5, 1.2, 'cream', rot=(0, a, 0))
    mid(b, math.sin(g + .52) * 7, -1.6, math.cos(g + .52) * 7, 3.2, .9, 9, 'leaf', rot=(8, a + 30, 0))     # sepals
mid(b, 0, -.6, 0, 8.4, 3, 8.4, 'maw', art=None); mid(b, 0, 1.0, 0, 5, .8, 5, 'maw', art='throat')
for k in range(10):
    g = math.radians(k * 36); mid(b, math.sin(g) * 3.7, 1.9, math.cos(g) * 3.7, 1.1, 2.6, 1.1, 'cream', rot=(-18 * math.cos(g), 0, 18 * math.sin(g)))
for k in range(3):
    g = math.radians(k * 120 + 20); mid(b, math.sin(g) * 1.3, 2.8, math.cos(g) * 1.3, .7, 4, .7, 'cream'); mid(b, math.sin(g) * 1.5, 5.2, math.cos(g) * 1.5, 1.7, 1.5, 1.7, 'sun', art=None)
mid(b, 0, -3.2, 0, 5.4, 2.8, 5.4, 'vine', art='bands')

# a closed bud that points along +z
model('vine_bud'); b = b0()
mid(b, 0, 0, 0, 6, 6, 5, 'pink', rot=(0, 0, 45), art='flow'); mid(b, 0, 0, 3.8, 4.4, 4.4, 3.4, 'pink', rot=(0, 0, 45), art='flow'); mid(b, 0, 0, 6.6, 2.4, 2.4, 2.6, 'cream', rot=(0, 0, 45))
for k in range(4):
    a = k * 90; r = math.radians(a)
    mid(b, math.sin(r) * 3.5, math.cos(r) * 3.5, -.4, 3.6, .8, 7, 'leaf', rot=(10 * math.cos(r), -10 * math.sin(r), -a), art='flow')
mid(b, 0, 0, -3.6, 4.6, 4.6, 2.6, 'vine', art='bands')

finish(sys.argv[1], 'magic_kit_draft', 512)

# ---------------------------------------------------------------- swatches, one pixel a pixel, in the bottom 64 rows
from PIL import Image
im = np.array(Image.open(sys.argv[1] + '/magic_kit_draft.png').convert('RGBA')); assert not im[448:].any(), 'figures reach into the swatches'
g = np.random.default_rng(7)
def put(x, a): h, w = a.shape[:2]; im[448:448 + h, x:x + w] = a
def rgba(v, pal, mask=None):
    c = pal[np.clip((v * len(pal)).astype(int), 0, len(pal) - 1)]; o = np.zeros(v.shape + (4,), np.uint8); o[..., :3] = c; o[..., 3] = 255
    if mask is not None: o[~mask] = 0
    return o
y, x = np.mgrid[0:32, 0:32].astype(float)
# 0..32: vine bark: two twisting strands, light on top, dark grooves
a = (x / 32 * 2 + y / 32 * 1) % 1.0; v = .28 + .5 * np.sin(np.pi * a) + (g.random((32, 32)) - .5) * .28 - .3 * (a < .09)
v += .22 * ((np.abs(a - .55) < .05) & (g.random((32, 32)) < .7)); put(0, rgba(v, R['vine']))
# 32..64 and 64..96: a leaf standing on its stalk (root at the bottom), and a darker one
def leaf(pal, lift):
    t = (31 - y) / 31                                      # 0 root .. 1 tip
    half = np.where(t < .12, .7, 14.5 * np.sin(np.pi * np.clip((t - .1) / .9, 0, 1) ** .8) ** .85 + .4)
    half = np.round(half / 2) * 2 + (((y.astype(int) // 3) % 2 == 0) & (t > .2) & (t < .85)) * 1.0      # a toothed edge
    q = np.abs(x - 15.5); m = q <= np.maximum(half, .9)
    v = lift + .2 * (x < 15.5) + (g.random((32, 32)) - .5) * .2 + .08 * np.floor(t * 3) / 3
    v = np.where(q < 1.0, .9, v); vein = (((y + q).astype(int)) % 7 == 0) & (q > 1) & (q < half - 2); v = np.where(vein, v + .22, v)
    v = np.where((half - q < 1.6) & (q > 1), v - .3, v); return rgba(v, pal, m)
put(32, leaf(R['leaf'], .48)); put(64, leaf(R['lime'], .36))
# 96..112: a petal, white (tinted by the vertex colour), root at the bottom
yy, xx = np.mgrid[0:16, 0:16].astype(float); t = (15 - yy) / 15; half = np.round(1 + 6.6 * np.sin(np.pi * np.clip(t * .82 + .06, 0, 1)) ** .9); q = np.abs(xx - 7.5)
white = ramp('9A9AAA C4C4CE E2E2E8 F6F6F8 FFFFFF'); v = .45 + .5 * t + (g.random((16, 16)) - .5) * .18 - .25 * (q < .8) * (t < .6) - .2 * (half - q < 1.2); put(96, rgba(v, white, q <= half))
# 112..144: a mat of moss with a ragged edge
r = np.hypot(x - 15.5, y - 15.5); n = np.kron(g.random((8, 8)), np.ones((4, 4))); n2 = np.kron(g.random((16, 16)), np.ones((2, 2)))
m = r + (n - .5) * 9 < 14.5; v = .25 + n * .3 + n2 * .35 + .18 * (n2 > .8); put(112, rgba(v, ramp('14300E 1F4814 2E651C 3F8224 5AA02C 7EC23C'), None))
# 144..176: soil; 176..192: thorn wood; 192..208: plain white
n2 = np.kron(g.random((16, 16)), np.ones((2, 2))); put(144, rgba(n2 * .8 + g.random((32, 32)) * .2, ramp('24140A 3A2210 543218 6E4624 8A5E34')))
yy, xx = np.mgrid[0:16, 0:16].astype(float); put(176, rgba(.25 + yy / 15 * -.2 + .5 * np.sin(np.pi * (xx + .5) / 16) + .3 * (g.random((16, 16))) + .1, R['thorn']))
put(192, rgba(np.ones((16, 16)), ramp('FFFFFF')))
Image.fromarray(im).save(sys.argv[1] + '/magic_kit_draft.png', optimize=True)
