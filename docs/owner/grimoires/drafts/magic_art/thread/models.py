"""Thread Magic figures: Rouge (a cat woven of red thread, gold eyes), a weaving spider, a marionette cross, a gloved puppeteer hand, a needle, a peg, a loom frame, a shuttle and a spool. Own designs.
Run: bv/bin/python -W ignore models.py out"""
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.6

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['yarn'] = ramp('4A050C 76090F A8121E D4202E EE4A50 FF8A86')
R['deep'] = ramp('1C0206 30040B 4A0812 6E0D1A 901422')
R['glove'] = ramp('2C0620 490B34 6C1248 941C60 BC3078 E0589A')
R['silver'] = ramp('4A4E5E 767C90 A6ADBE D2D8E4 F6F8FF')
R['brass'] = ramp('5A3406 8E5C0E C48E1E EEC23C FFE680 FFF8C8')
R['eyes'] = ramp('FFC21E FFD23C FFE35C FFF08A')
R['wood'] = ramp('2E1608 4A260E 6C3A16 8E5222 B06E32 CE9250')

_paint = L.paint
def paint(f, light):
    out = _paint(f, light)
    h, w = light.shape
    if f['mat'] in ('yarn', 'deep', 'glove') and f['art'] == 'knit' and min(h, w) > 1:      # woven strands: rows of twisted thread
        y, x = np.mgrid[0:h, 0:w]; s = (x + y * 2) % 4
        k = np.where(s == 0, 1.35, np.where(s == 1, 1.05, np.where(s == 2, .82, .55)))
        out = np.clip(out * k[..., None] + (s == 0)[..., None] * np.array((34., 6, 8)), 0, 255)
        out[0, :] = out[0, :] * .5 + np.array((255., 120, 126)) * .5
    if f['mat'] == 'eyes':
        out = np.zeros_like(out) + np.array((255., 208, 52)); out[:, w // 2] = (60, 6, 8); out[0, :] = (255, 246, 160)
    return out
L.paint = paint

def b(bn, x, y, z, w, h, d, mat='yarn', art='knit', rot=(0, 0, 0), at=None): box(bn, x, y, z, w, h, d, mat, rot=rot, at=at, art=art)

# ------------------------------------------------ Rouge, sitting upright: a big head, pricked ears, a slim chest, the tail curled up high behind
model('thread_cat')
root = bone('body', -1, 0, 0, 0)
b(root, 0, 0.6, -2.2, 6.0, 4.6, 5.6); b(root, 0, 3.2, -0.6, 4.6, 7, 4.2, rot=(14, 0, 0))
for s in (1, -1):
    b(root, s * 3.6, 0, -2.0, 1.8, 3.6, 5.0, 'deep'); b(root, s * 1.5, 0, 2.4, 1.7, 7.6, 1.7); b(root, s * 1.5, 0, 3.2, 2.1, 1.2, 2.8, 'deep'); b(root, s * 3.6, 0, 1.0, 2.0, 1.1, 2.4, 'deep')
head = bone('head', root, 0, 10, 1.2)
b(head, 0, 9.6, 1.4, 10.4, 7.8, 6.4)
for s in (1, -1):
    b(head, s * 3.5, 17.2, 1.2, 3.4, 1.8, 1.6); b(head, s * 3.9, 19.0, 1.2, 2.2, 1.7, 1.5); b(head, s * 4.4, 20.7, 1.2, 1.1, 1.6, 1.3, 'deep'); b(head, s * 3.5, 17.4, 2.0, 1.4, 2.4, .3, 'glove', None)
    box(head, s * 2.6, 12.6, 4.75, 3.0, 2.8, .3, 'eyes')
    b(head, s * 5.8, 10.0, 1.6, 1.4, 3.0, 4.0, 'deep')
    for y, a in ((11.2, -8), (10.0, 10)): b(head, s * 6.4, y, 4.2, 5.0, .35, .35, 'silver', None, rot=(0, 0, s * a), at=(s * 4, y, 4.2))
b(head, 0, 9.8, 4.9, 3.8, 2.2, 1.0); b(head, 0, 11.2, 5.5, 1.4, .9, .3, 'deep', None)
tail = bone('tail', root, 0, 2, -4.6)
b(tail, 0, 1.2, -6.4, 1.8, 1.8, 4, 'deep'); b(tail, 0, 1.8, -8.8, 1.7, 6, 1.7, rot=(-14, 0, 0))
tip = bone('tip', tail, 0, 7.6, -9.6)
b(tip, 0, 7.2, -10.0, 1.6, 6, 1.6, rot=(4, 0, 0)); b(tip, 0, 12.6, -9.6, 1.5, 5, 1.5, rot=(36, 0, 0)); b(tip, 0, 16.2, -6.8, 1.6, 1.9, 2.6, 'glove')

# ------------------------------------------------ the weaving spider (Arachne), hangs from its thread; body centred at 0
model('thread_spider')
root = bone('body', -1, 0, 0, 0)
b(root, 0, -2.5, 0, 6, 5, 6, 'deep'); b(root, 0, -4, -8, 10, 9, 10); b(root, 0, 5, -8, 3, 1.4, 6, 'glove'); b(root, 0, -2.6, 5, 7, 6, 4, 'deep')
for x, y, sz in ((-2.2, .6, 1.8), (.0, 1.8, 1.0), (2.2, .6, 1.8), (-1, -1.2, .9), (1, -1.2, .9)): box(root, x, y - sz / 2, 7.1, sz, sz, .5, 'eyes')
for s in (1, -1): b(root, s * 1.3, -4.6, 6.4, 1.2, 2.6, 1.2, 'silver', None)
for s in (1, -1):
    for k, z in enumerate((3.4, 1.0, -1.4, -3.6)):
        j = bone('leg%d%d' % (s + 1, k), root, s * 3, 0, z); yaw = s * (-54 + k * 36)
        def leg(x, y, w, h, m): box(j, s * (3 + x), y, z, w, h, 2.2, m, rot=(0, yaw, 0), at=(s * 3, 0, z), art='knit')
        box(j, s * 8.0, -1.0, z, 11, 2.4, 2.4, 'yarn', rot=(0, yaw, s * 36), at=(s * 3, 0, z), art='knit')
        leg(11.6, -3.4, 2.5, 11, 'deep'); leg(13.2, -11.4, 2.1, 9.2, 'yarn')

# ------------------------------------------------ the marionette's cross: two wooden bars lying flat, a hand grip on top
model('thread_cross')
root = bone('body', -1, 0, 0, 0)
box(root, 0, -1.2, 0, 26, 2.4, 3.2, 'wood', art='bands'); box(root, 0, -1.0, 1, 3.2, 2.4, 20, 'wood', art='bands')
box(root, 0, 1.2, 0, 1.8, 4, 1.8, 'wood'); box(root, 0, 5.0, 0, 8, 2, 2.2, 'wood', art='bands')
for x, z in ((-12, 0), (12, 0), (0, 10), (0, -8), (0, 0)):
    b(root, x, -1.6, z, 3.8 if x else 4.0, 3.2, 4.0 if x else 3.8)

# ------------------------------------------------ the puppeteer's gloved hand: palm down, fingers hanging
model('thread_hand')
palm = bone('palm', -1, 0, 0, 0)
b(palm, 0, 0, 0, 13, 4, 11, 'glove'); b(palm, 0, 1, -8.5, 10, 4, 6, 'glove'); b(palm, 0, 1.2, -14.5, 9, 4.4, 6, 'deep'); b(palm, 0, 1.0, -12.0, 10.2, 5, 1.4, 'brass', 'bands')
for k, (x, ln) in enumerate(((-5.0, 6.0), (-1.7, 7.6), (1.7, 8.0), (5.0, 6.8))):
    f1 = bone('f%d' % k, palm, x, 1.5, 5.5); b(f1, x, 0, 5.5 + ln / 2, 2.9, 3.0, ln, 'glove')
    f2 = bone('t%d' % k, f1, x, 1.5, 5.5 + ln); b(f2, x, .2, 5.5 + ln + 2.8, 2.6, 2.6, 5.6, 'glove'); b(f2, x, -.1, 5.5 + ln + 4.4, 3.2, 3.2, 1.3, 'brass', None)
th = bone('thumb', palm, -6.5, 1, -2)
b(th, -8.2, -.3, 0.5, 3.2, 3.2, 7, 'glove', rot=(0, -30, 0), at=(-8.2, 1, -2))
th2 = bone('thumbtip', th, -9.6, 1, 3)
b(th2, -10.2, 0, 6.0, 2.9, 2.9, 5.5, 'glove', rot=(0, -14, 0), at=(-10.2, 1, 3))

# ------------------------------------------------ a needle, its point at +z, 30 units long
model('thread_needle')
root = bone('body', -1, 0, 0, 0)
box(root, 0, -1.1, -2, 2.2, 2.2, 20, 'silver', art='bands'); box(root, 0, -.8, 10, 1.6, 1.6, 5, 'silver', art='plate'); box(root, 0, -.45, 13.8, .9, .9, 3, 'silver', art='plate')
for s in (1, -1): box(root, s * 1.35, -1.1, -15, .9, 2.2, 6.4, 'brass', art='plate')
box(root, 0, -1.1, -18.8, 3.6, 2.2, 1.4, 'brass', art='plate'); box(root, 0, -1.1, -11.4, 3.6, 2.2, 1.4, 'brass', art='plate')

# ------------------------------------------------ a peg driven into the ground, wound with thread
model('thread_stake')
root = bone('body', -1, 0, 0, 0)
box(root, 0, -2, 0, 2.6, 11, 2.6, 'wood', art='bands'); box(root, 0, 9, 0, 3.6, 1.6, 3.6, 'wood', art='plate'); b(root, 0, 4.6, 0, 3.4, 3.6, 3.4)

# ------------------------------------------------ one end of a loom: two posts, a beam, the warp roll, red caps; 34 wide, 22 high
model('thread_loom')
root = bone('body', -1, 0, 0, 0)
for s in (1, -1):
    box(root, s * 16, 0, 0, 3.6, 22, 3.6, 'wood', art='bands'); box(root, s * 16, 0, 0, 5, 2.4, 9, 'wood', art='plate'); box(root, s * 16, 22, 0, 5, 2.4, 5, 'brass', art='plate')
box(root, 0, 17.5, 0, 36, 2.6, 2.6, 'wood', art='bands'); box(root, 0, 5.5, 0, 36, 2.0, 2.0, 'wood', art='bands')
b(root, 0, 4.4, 0, 27, 4.4, 4.4)
for x in (-9, -3, 3, 9): b(root, x, 16.4, 0, 3.2, 4.8, 4.8, 'deep' if x in (-3, 9) else 'yarn')

# ------------------------------------------------ the shuttle, pointed both ways, a bobbin of red yarn in it
model('thread_shuttle')
root = bone('body', -1, 0, 0, 0)
box(root, 0, -1.6, 0, 7, 3.2, 14, 'wood', art='plate')
for s in (1, -1):
    box(root, 0, -1.3, s * 9.4, 5, 2.6, 5, 'wood', art='bands'); box(root, 0, -1.0, s * 13.4, 3, 2.0, 3.2, 'brass', art='plate')
b(root, 0, 1.6, 0, 4.4, 2.2, 9)

# ------------------------------------------------ a spool of red thread, its axle along x
model('thread_spool')
root = bone('body', -1, 0, 0, 0)
for s in (1, -1):
    box(root, s * 6, -6, 0, 2.2, 12, 9, 'wood', art='plate'); box(root, s * 6, -4.5, 0, 2.0, 9, 12, 'wood', art='plate')
b(root, 0, -4, 0, 10, 8, 8); b(root, 0, -3, 0, 9.6, 6, 10); box(root, 0, -1, 0, 16, 2, 2, 'wood', art='bands')

finish(sys.argv[1], 'magic_kit_draft', 512)
