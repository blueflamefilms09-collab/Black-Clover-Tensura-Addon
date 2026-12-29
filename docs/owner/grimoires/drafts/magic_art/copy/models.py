"""Copy Magic figures (own designs, blocky): the printed double of the caster, and copies of a sword, an arrow, a fist and an open hand.
Run: bv/bin/python -W ignore models.py out"""
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.3
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['print'] = ramp('5A6AA8 8292CC A8B6E4 C8D2F2 E4EAFC FAFCFF')     # the pale paper-blue of a copy
R['ink'] = ramp('0C0A24 171440 242060 342E86 4A44B0 6C68D8')        # its writing and edges
R['glyph'] = ramp('2A50C0 3C74E8 5C9CFF 8CC4FF C0E4FF F0FBFF')
def cube(b, x, y, z, w, h, d, mat, art='chip', rot=(0, 0, 0), at=None): box(b, x, y - h / 2, z, w, h, d, mat, rot=rot, at=at, art=art)      # y = middle

# ---------------------------------------------------------------- the double: a player's shape, lines of writing on its clothes, feet at 0
model('copy_double')
root = bone('body', -1, 0, 0, 0); head = bone('head', root, 0, 24, 0); ar = bone('armR', root, -6, 22, 0); al = bone('armL', root, 6, 22, 0); lr = bone('legR', root, -2, 12, 0); ll = bone('legL', root, 2, 12, 0)
cube(root, 0, 18, 0, 8, 12, 4, 'print', art='bands'); cube(root, 0, 12.6, 0, 8.3, 1.4, 4.3, 'ink'); cube(root, 0, 19, 2.15, 3.4, 4.4, .3, 'ink'); cube(root, 0, 19, 2.35, 1.6, 2.4, .2, 'glyph', art=None)
cube(head, 0, 28, 0, 8, 8, 8, 'print'); cube(head, 0, 31.6, -.3, 8.6, 1.8, 8.8, 'ink'); cube(head, 0, 29, -4.2, 8.6, 5, .6, 'ink'); cube(head, -4.2, 29.6, -.6, .5, 3.6, 7.4, 'ink'); cube(head, 4.2, 29.6, -.6, .5, 3.6, 7.4, 'ink'); cube(head, 1.6, 31, 4.1, 3.6, 1.4, .5, 'ink')
for x in (-2, 2): cube(head, x, 28.2, 4.1, 2.2, 1.2, .3, 'glyph', art=None); cube(head, x, 29.4, 4.1, 2.6, .8, .3, 'ink')
cube(head, 0, 25.8, 4.1, 2.4, 1.8, .3, 'ink')
for j, x in ((ar, -6), (al, 6)): cube(j, x, 18, 0, 4, 12, 4, 'print', art='bands'); cube(j, x, 13.4, 0, 4.3, 2.8, 4.3, 'ink')
for j, x in ((lr, -2), (ll, 2)): cube(j, x, 6, 0, 3.9, 12, 3.9, 'print', art='bands'); cube(j, x, 1.6, .1, 4.2, 3.2, 4.3, 'ink')

# ---------------------------------------------------------------- a copied sword: grip at 0, point towards +z, flat in y
model('copy_sword')
s = bone('sword', -1, 0, 0, 0)
cube(s, 0, 0, -5.5, 3.2, 2.6, 2.4, 'ink', art='plate'); cube(s, 0, 0, -1.6, 2, 2, 5.6, 'ink', art='bands')
cube(s, 0, 0, 2.2, 12, 2.6, 2.2, 'ink', art='plate'); cube(s, -5.2, 0, 3.8, 2, 2.4, 2, 'ink'); cube(s, 5.2, 0, 3.8, 2, 2.4, 2, 'ink'); cube(s, 0, 0, 2.2, 2.4, 3, 2.4, 'glyph', art=None)
cube(s, 0, 0, 14, 4.6, 1.3, 21.6, 'print', art='plate'); cube(s, 0, 0, 13.4, 1.2, 1.7, 19, 'glyph', art=None)
for x in (-2.7, 2.7): cube(s, x, 0, 13.6, 1.1, 1, 20.8, 'ink')
cube(s, 0, 0, 26, 3.2, 1.2, 2.4, 'print'); cube(s, 0, 0, 28, 1.6, 1.1, 1.8, 'print')

# ---------------------------------------------------------------- a copied arrow, as the game has it: point towards +z, its middle at 0
model('copy_arrow')
a = bone('arrow', -1, 0, 0, 0)
cube(a, 0, 0, -1, 1.8, 1.8, 24, 'ink', art='bands')
for z, w in ((10.6, 8), (12.8, 6), (15, 4), (17, 2)): cube(a, 0, 0, z, w, 1.6, 2.3, 'print', art='plate'); cube(a, 0, 0, z, 1.6, w, 2.3, 'print', art='plate')
for z, w in ((-12.5, 9), (-10.3, 7.4), (-8.3, 5.4)): cube(a, 0, 0, z, w, .7, 2.3, 'glyph', art=None); cube(a, 0, 0, z, .7, w, 2.3, 'glyph', art=None)
cube(a, 0, 0, -14, 2.6, 2.6, 1.6, 'print')

# ---------------------------------------------------------------- a copied arm and fist, knuckles to +z, the wrist at 0
model('copy_fist')
f = bone('fist', -1, 0, 0, 0)
cube(f, 0, 0, -10, 6, 6, 14, 'print', art='bands'); cube(f, 0, 0, -3, 6.6, 6.6, 3, 'ink', art='plate'); cube(f, 0, 0, 1.5, 8.6, 8, 7, 'print')
for x in (-3.2, -1.07, 1.07, 3.2): cube(f, x, 1.4, 5.8, 1.9, 5.4, 2.4, 'print', art='plate'); cube(f, x, -2.6, 5, 1.9, 2.6, 2.2, 'print')
cube(f, -4.9, -1.8, 3, 2.2, 3, 6, 'print', rot=(0, 16, 0)); cube(f, 0, 4.2, 2, 6, .5, 1.6, 'glyph', art=None)
for x in (-2.14, 0, 2.14): cube(f, x, .6, 6.2, .55, 7.4, 2.6, 'ink', art=None)
cube(f, 0, -1.0, 6.9, 8.6, .55, .6, 'ink', art=None); cube(f, -4.4, -1.8, 6.1, 2.4, 3.2, .5, 'ink', art=None)

# ---------------------------------------------------------------- a copied open hand, fingers to +z, palm down
model('copy_hand')
h = bone('hand', -1, 0, 0, 0); fi = bone('fingers', h, 0, 0, 3)
cube(h, 0, 0, -9, 5, 3.6, 8, 'print', art='bands'); cube(h, 0, 0, -5, 5.6, 4.2, 1.8, 'ink', art='plate'); cube(h, 0, 0, -1, 9, 3, 8, 'print'); cube(h, 0, -1.6, -.8, 3.4, .5, 3.4, 'glyph', art=None)
cube(h, -5.8, -.4, -1, 2.2, 2.4, 6.6, 'print', rot=(0, -38, 0))
for x, l in ((-3.3, 6.4), (-1.1, 8), (1.1, 8.4), (3.3, 6)): cube(fi, x, 0, 3 + l / 2, 1.9, 2.2, l, 'print', art='plate'); cube(fi, x, 0, 3 + l - .6, 2.05, 2.35, 1.3, 'ink')

# ---------------------------------------------------------------- the open grimoire: spine at 0 along z, the two halves swing up (joints), lines of writing on the pages
model('copy_book')
root = bone('body', -1, 0, 0, 0); lf = bone('left', root, 0, 0, 0); rt = bone('right', root, 0, 0, 0); pg = bone('page', root, 0, 1.6, 0)
cube(root, 0, .2, 0, 1.6, 1.6, 18, 'ink', art='bands')
for b, s in ((lf, 1), (rt, -1)):
    cube(b, s * 7, 0, 0, 13, 1.2, 18, 'ink', art='plate'); cube(b, s * 6.6, 1.0, 0, 12, 1.4, 16.4, 'print', art='plate')
    for k in range(6): cube(b, s * (6.4 + (k % 3) * .3), 1.85, -6 + k * 2.4, 8.4 - (k % 2) * 2.4, .25, .9, 'glyph', art=None)
    for x in (.9, 12.6): cube(b, s * x, 1.0, 8.6, 1.2, 1.8, 1.2, 'glyph', art=None)
cube(pg, 6, 1.6, 0, 11.6, .4, 15.6, 'print', art='plate')
for k in range(4): cube(pg, 6, 1.9, -4.5 + k * 3, 7.6, .25, .9, 'ink', art=None)
finish(sys.argv[1], 'magic_kit_draft', 512)

sys.path.insert(0, __import__('os').path.dirname(__import__('os').path.abspath(__file__))); from sheet import Sheet, metal
def silk(u, e, R):
    """paper seen as a ghost: soft broad bands, one bright crease, pale all over"""
    q = e + .10 * np.sin(u * 5 + 1) + .04 * np.sin(u * 11); o = np.zeros(e.shape + (3,)); o[:] = R[2]
    for lo, k in ((-.6, 3), (.05, 4), (.62, 5)): o[q > lo] = R[k]
    o[np.abs(q + .2) < .07] = R[1]; o[np.abs(q - .42) < .05] = R[5]; o[np.abs(u) > .88] = R[1]; return o
def well(u, e, R):
    q = e + .14 * np.sin(u * 4 + .5) + .05 * np.sin(u * 13); o = np.zeros(e.shape + (3,)); o[:] = R[1]
    for lo, k in ((-.55, 2), (-.05, 3), (.50, 4), (.86, 5)): o[q > lo] = R[k]
    o[np.abs(q + .55) < .05] = R[0]; o[np.abs(q - .2) < .05] = R[4]; return o
s = Sheet(sys.argv[1] + '/magic_kit_draft.png')
s.env(0, silk, '5A6AA8 8292CC A8B6E4 C8D2F2 E4EAFC FFFFFF'); s.env(1, well, '05040F 171440 242060 342E86 4A44B0 9C98F0'); s.env(2, well, '0A1850 2A50C0 3C74E8 5C9CFF 8CC4FF F0FBFF'); s.env(3, silk, '2A3468 46549A 6A7CC0 93A6E0 C4D2F6 F4F8FF')
own = np.full((32, 32, 4), 255.); H = lambda h: np.array([int(h[i:i+2], 16) for i in (0, 2, 4)], float); own[..., :3] = H('C8D2F2'); own[1:31, 1:31, :3] = H('E4EAFC')
for y in range(5, 28, 5): own[y:y+2, 4:28 - (y % 3) * 4, :3] = H('342E86')
s.tiles(own); s.smear('171440 6C68D8 8CC4FF C8D2F2 FFFFFF'); s.save()
