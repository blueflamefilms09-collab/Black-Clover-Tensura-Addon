# Sandstone Magic: cut yellow sandstone. Layered bands, chiselled reliefs, desert temple inlays. Block textures of our own, baked light.
import sys; sys.path.insert(0,'/home/user/Black-Clover-Tensura-Addon/tools/blender')
import numpy as np
import spell_lib
from spell_lib import *
spell_lib.K = 1        # one unit = one texture pixel = 1/16 block

def rgb(h): return np.array([int(h[i:i+2],16) for i in (0,2,4)], float)
CREAM, TAN, OCHRE, RUST, JOINT, PALE = rgb('EBD9A2'), rgb('D9BC7A'), rgb('C29455'), rgb('A4703C'), rgb('6E4A26'), rgb('FBEFC4')
ORANGE, BLUE, GOLD = rgb('C8642C'), rgb('2D5C9E'), rgb('FFC23C')
def speck(g, base, a=.07): return base * (1 + (g.integers(-2, 3, (16,16)) * a / 2))[...,None]
def top(g):
    t = speck(g, CREAM * .45 + TAN * .55, .08); t[0] = PALE; t[:,0] = PALE; t[15] = OCHRE; t[:,15] = OCHRE; return t
def side(g):          # layers: a pale lip, wavy courses of cream, ochre and rust, a heavy foot
    t = speck(g, TAN, .06); y, x = np.mgrid[0:16,0:16]; w = (np.sin(x * .8 + 1) * 1.1).round().astype(int)
    for row, c, n in ((4, CREAM, 2), (7, OCHRE, 1), (8, RUST, 1), (10, CREAM, 2), (13, OCHRE, 1)):
        for k in range(n): t[np.clip(row + k + w, 0, 15), x[0]] = c * (1 + (g.random(16) - .5) * .08)[:,None]
    t[0] = PALE; t[1] = CREAM; t[2] = OCHRE; t[15] = JOINT; t[14] = RUST; return t
def cut(g):
    t = speck(g, CREAM * .35 + TAN * .65, .06)
    for row, col in ((0, 5), (8, 11)):
        t[row] = PALE; t[row+7] = JOINT; t[row:row+8, col] = RUST; t[row+1:row+7, (col+1) % 16] = PALE
    return t
def frame(t):
    t[0] = PALE; t[:,0] = PALE; t[15] = JOINT; t[:,15] = JOINT; t[2,2:14] = RUST; t[2:14,2] = RUST; t[13,2:14] = PALE; t[2:14,13] = PALE; return t
def chisel(g):        # the eye of the sun over two waves, cut deep
    t = frame(speck(g, CREAM * .3 + TAN * .7, .05))
    art = ["................","................","................","......DDDD......",".....DOOOOD.....","....DO.GG.OD....","....DOGGGGOD....",".....DOOOOD.....","......DDDD......",
           "...BB..DD..BB...",".....BB..BB.....","..DD..DD..DD....","....DD..DD..DD..","................","................","................"]
    col = {'D': JOINT, 'O': ORANGE, 'G': GOLD, 'B': BLUE}
    for y, row in enumerate(art):
        for x, ch in enumerate(row):
            if ch in col: t[y, x] = col[ch]
    return t
def glyph(g):         # a column of small signs between two rails
    t = speck(g, TAN * .6 + CREAM * .4, .05); t[:,3] = RUST; t[:,4] = PALE; t[:,11] = RUST; t[:,12] = PALE
    for y0, m in ((1, ["JJJJ",".JJ.","J..J","JJJJ"]), (6, [".JJ.","J..J",".JJ.","..J."]), (11, ["J...","JJJ.","..JJ","JJJJ"])):
        for j, row in enumerate(m):
            for i, ch in enumerate(row):
                if ch == 'J': t[y0+j, 6+i] = JOINT if (y0 != 6) else BLUE
    return t
def terra(g):         # the desert temple: orange terracotta, a blue diamond in the middle, sandstone rails
    t = speck(g, ORANGE, .05); y, x = np.mgrid[0:16,0:16]; d = np.abs(x - 7.5) + np.abs(y - 7.5)
    t[(d < 6.5)] = CREAM; t[(d < 4.5)] = BLUE; t[(d < 1.5)] = ORANGE; t[:2] = TAN; t[14:] = TAN; t[2] = JOINT; t[13] = JOINT; t[0] = PALE
    for k in (0, 1, 14, 15): t[4:12, k] = BLUE
    return t
def rough(g):
    a = g.choice(5, (8,8), p=[.10,.24,.34,.22,.10]); t = np.array([RUST, OCHRE, TAN, TAN*.5+CREAM*.5, CREAM])[a]; t = np.kron(t, np.ones((2,2,1))); t = t * (1 + (g.random((16,16)) - .5) * .12)[...,None]
    for _ in range(4):
        y, x = g.integers(1, 14), g.integers(1, 12); t[y, x:x+3] = JOINT; t[y+1, x:x+3] = PALE
    return t
def gold(g):
    t = speck(g, GOLD, .04); t[0] = rgb('FFF6B8'); t[:,0] = rgb('FFF0A0'); t[15] = rgb('A86A10'); t[:,15] = rgb('B87A18'); t[5:7, 3:7] = rgb('FFF6B8'); return t
def stripes(g):       # the headdress of a king: gold and blue
    t = speck(g, GOLD, .04)
    for k in range(0, 16, 4): t[k:k+2] = BLUE
    t[:,0] = rgb('FFF0A0'); t[:,15] = rgb('8A5A10'); return t
def plate(g):
    t = speck(g, CREAM * .5 + TAN * .5, .05); t[0] = PALE; t[1] = GOLD; t[15] = JOINT; t[14] = GOLD * .8; t[:,0] = PALE; t[:,15] = RUST; t[7:9, 2:14] = OCHRE; return t
def dark(g): return speck(g, RUST * .55 + JOINT * .45, .08)
TILES = {'top': top, 'side': side, 'cut': cut, 'chisel': chisel, 'glyph': glyph, 'terra': terra, 'rough': rough, 'gold': gold, 'stripes': stripes, 'plate': plate, 'dark': dark,
         'orange': lambda g: speck(g, ORANGE, .07), 'blue': lambda g: speck(g, BLUE, .07), 'sand': lambda g: speck(g, TAN * .7 + CREAM * .3, .12), 'face': lambda g: speck(g, CREAM * .4 + TAN * .6, .05)}
def paint(f, light):
    h, w = light.shape; g = seed('s', f['mat'], w, h); m = f['mat']
    if m == 'stone': m = 'top' if f['side'] in ('top','bottom') else 'side'
    if m == 'carve': m = 'top' if f['side'] in ('top','bottom') else 'chisel' if f['side'] in ('front','back') else 'glyph'
    if m == 'ashlar': m = 'top' if f['side'] in ('top','bottom') else 'cut'
    t = TILES[m](seed(m, w, h))
    if m in ('chisel', 'terra', 'plate', 'gold', 'stripes') and (w != 16 or h != 16):        # one picture, fitted to the face
        out = t[(np.arange(h) * 16 // h)][:, (np.arange(w) * 16 // w)].copy()
    elif m == 'glyph':
        out = np.tile(t, (h//16+1, w//16+1, 1))[:h, (np.arange(w) + (16 - w)//2) % 16].copy() if w < 16 else np.tile(t, (h//16+1, w//16+1, 1))[:h,:w].copy()
    else:
        out = np.tile(t, (h//16+1, w//16+1, 1))[:h,:w].copy()
        if m in ('side', 'cut') and h < 16: out[0] = PALE; out[-1] = JOINT
    if m == 'face' and f['side'] == 'front':           # the sphinx: heavy brows, lit eyes, a flat nose, a closed mouth
        u = lambda a: min(w-1, int(a * w / 12)); v = lambda a: min(h-1, int(a * h / 12))
        for s0 in (1, 7):
            out[v(3):v(4), u(s0):u(s0+4)] = JOINT; out[v(4):v(6), u(s0):u(s0+4)] = rgb('2A1808'); out[v(4):v(6), u(s0+1):u(s0+3)] = rgb('7CF0FF'); out[v(6):v(7), u(s0+1):u(s0+4)] = JOINT
        out[v(5):v(8), u(5):u(7)] = PALE; out[v(8):v(9), u(5):u(7)] = RUST; out[v(9):v(10), u(3):u(9)] = JOINT; out[v(10):v(11), u(4):u(8)] = OCHRE
    out = out * (.56 + .58 * light)[...,None]
    return np.clip(out, 0, 255)
spell_lib.paint = paint
for n in list(TILES) + ['stone', 'carve', 'ashlar']: R[n] = np.zeros((2,3))
def cube(b, x, y, z, w, h, d, mat, **k): box(b, x, y, z, w, h, d, mat, **k)

# a whole chiselled block, its middle at 0
model('sandstone_block'); b = bone('c',-1,0,0,0); cube(b,0,-8,0,16,16,16,'carve')
model('sandstone_cube'); b = bone('c',-1,0,0,0); cube(b,0,-8,0,16,16,16,'ashlar')
# a torn lump of it
model('sandstone_chunk'); b = bone('c',-1,0,0,0)
cube(b,0,-6,0,12,11,13,'rough',rot=(8,20,6)); cube(b,4,-2,2,9,8,8,'rough',rot=(-14,40,20)); cube(b,-4,-7,-3,9,7,9,'rough',rot=(20,-30,-12))
# a standing relief slab: foot, body, cornice; 1 block wide, 2 tall
model('sandstone_stele'); b = bone('c',-1,0,0,0)
cube(b,0,0,0,18,4,9,'ashlar'); cube(b,0,4,0,14,9,6,'side'); cube(b,0,13,0,16,14,7,'chisel'); cube(b,0,27,0,14,3,6,'terra'); cube(b,0,30,0,18,3,8,'ashlar'); cube(b,0,33,0,12,2,6,'top')
# the bolt: a little obelisk that flies, its point along +z, middle at 0
model('sandstone_dart'); b = bone('c',-1,0,0,0)
cube(b,0,-5,-13,10,10,6,'ashlar'); cube(b,0,-4,-6,8,8,8,'side'); cube(b,0,-5,0,10,10,3,'terra'); cube(b,0,-4,6,8,8,9,'side'); cube(b,0,-3,13,6,6,5,'gold'); cube(b,0,-2,17,4,4,4,'gold'); cube(b,0,-1,20.5,2,2,3,'gold')
mirror(lambda s: (cube(b,s*7,-1.5,-14,6,3,8,'cut'), cube(b,0,s*7-1.5,-14,3,6,8,'cut')))
# a column drum and a capital: the ruins that fall
model('sandstone_drum'); b = bone('c',-1,0,0,0)
cube(b,0,-7,0,16,14,10,'side'); cube(b,0,-7,0,10,14,16,'side'); cube(b,0,-7.5,0,13.5,15,13.5,'glyph')
model('sandstone_capital'); b = bone('c',-1,0,0,0)
cube(b,0,-9,0,10,8,10,'side'); cube(b,0,-1,0,14,3,14,'terra'); cube(b,0,2,0,18,3,18,'ashlar'); cube(b,0,5,0,22,4,22,'ashlar')
# a tapering temple tower, 1.5 blocks wide, 3.5 tall
model('sandstone_pylon'); b = bone('c',-1,0,0,0)
cube(b,0,0,0,26,5,15,'ashlar'); cube(b,0,5,0,22,14,12,'side'); cube(b,0,19,0,20,16,10,'carve'); cube(b,0,35,0,18,10,9,'side'); cube(b,0,45,0,20,3,11,'terra'); cube(b,0,48,0,24,4,13,'ashlar'); cube(b,0,52,0,16,3,9,'top')
# a thin obelisk with a gold point
model('sandstone_obelisk'); b = bone('c',-1,0,0,0)
cube(b,0,0,0,13,4,13,'ashlar'); cube(b,0,4,0,9,16,9,'glyph'); cube(b,0,20,0,8,16,8,'glyph'); cube(b,0,36,0,7,8,7,'side'); cube(b,0,44,0,6,3,6,'gold'); cube(b,0,47,0,4,3,4,'gold'); cube(b,0,50,0,2,3,2,'gold')
# one wall segment a block wide and three high, carved on both faces
model('sandstone_wall'); b = bone('c',-1,0,0,0)
cube(b,0,0,0,16,4,19,'ashlar'); cube(b,0,4,0,15.6,14,17,'side'); cube(b,0,18,0,15.8,16,18,'carve'); cube(b,0,34,0,15.6,9,17,'side'); cube(b,0,43,0,16,3,19,'terra'); cube(b,0,46,0,16,3,21,'ashlar')
# one side of the prison: 2 blocks wide and high, a plate of courses with a great relief; its face is +z
model('sandstone_cell'); b = bone('c',-1,0,0,0)
cube(b,0,0,0,32,6,5,'ashlar'); cube(b,0,6,0,32,5,4,'side'); cube(b,0,11,0,8,14,4,'side',); mirror(lambda s: cube(b,s*12,11,0,8,14,4,'glyph')); cube(b,0,11,.8,16,14,3.4,'chisel'); cube(b,0,25,0,32,5,4,'side'); cube(b,0,30,0,32,3,5,'terra'); cube(b,0,33,0,32,3,6,'ashlar')
# the roof and floor of it
model('sandstone_lid'); b = bone('c',-1,0,0,0)
cube(b,0,0,0,36,4,36,'ashlar'); cube(b,0,4,0,28,3,28,'ashlar'); cube(b,0,7,0,16,2,16,'terra')
# a floor tile, flat: plain, carved, inlaid
for name, mat in (('sandstone_tile','cut'), ('sandstone_tile_sun','chisel'), ('sandstone_tile_temple','terra')):
    model(name); b = bone('c',-1,0,0,0); cube(b,0,0,0,16,4,16,'dark'); quad(b,((-8,4.05,8),(8,4.05,8),(8,4.05,-8),(-8,4.05,-8)),mat,(16,16))
# the slab that is quarried and swept: 3 blocks wide, 1.75 high, raked faces, its face +z
model('sandstone_quarry'); b = bone('c',-1,0,0,0)
cube(b,0,0,0,48,6,14,'ashlar'); cube(b,0,6,-1,46,9,12,'side'); cube(b,0,15,0,48,5,13,'terra'); cube(b,0,20,-1,46,8,11,'side'); cube(b,0,6,6,16,16,3,'chisel')
mirror(lambda s: (cube(b,s*16,6,5.4,7,15,2.4,'glyph'), cube(b,s*14,28,-1,10,5,9,'rough'), cube(b,s*25,4,3,6,10,8,'rough',rot=(0,s*20,s*12))))
cube(b,3,28,0,9,3,8,'rough')
# armour of the Dune Plate: one stacked plate, curved by three faces; its face +z
model('sandstone_plate'); b = bone('c',-1,0,0,0)
cube(b,0,-3,0,7,6,2.4,'plate'); mirror(lambda s: cube(b,s*4.6,-3,-.9,3,6,2,'plate',rot=(0,s*32,0))); cube(b,0,-1,1.4,2.4,2.4,.8,'blue')
model('sandstone_band'); b = bone('c',-1,0,0,0)
cube(b,0,-3,0,7,6,2.4,'ashlar'); mirror(lambda s: cube(b,s*4.6,-3,-.9,3,6,2,'ashlar',rot=(0,s*32,0))); cube(b,0,-3.4,.2,7.4,1.2,2.6,'gold')
model('sandstone_tasset'); b = bone('c',-1,0,0,0)
cube(b,0,-4,0,6,8,1.6,'side'); cube(b,0,-5.4,0,4,1.6,1.8,'gold'); cube(b,0,-2,.5,3,4,1,'terra'); cube(b,0,3.6,0,6.4,1.2,2,'blue')
model('sandstone_pauldron'); b = bone('c',-1,0,0,0)
cube(b,0,-3,0,8,4,8,'plate'); cube(b,.8,1,0,6,3,7,'plate'); cube(b,0,-4,0,9,1.6,9,'gold'); cube(b,2,4,0,3,2.4,4,'blue')
# one petal of the shell: courses that lean inward as they rise; face +z, its foot at 0
model('sandstone_shellseg'); b = bone('c',-1,0,0,0)
cube(b,0,0,0,12,7,3.4,'ashlar'); cube(b,0,6.4,-1,11,6,3,'side',rot=(-14,0,0),at=(0,6.4,-1)); cube(b,0,11.8,-2.6,9,5,2.8,'chisel',rot=(-30,0,0),at=(0,11.8,-2.6)); cube(b,0,16,-5,7,3,2.6,'ashlar',rot=(-46,0,0),at=(0,16,-5))

# ------------------------------------------------ the sphinx: a couched lion, paws stretched forward, haunches folded, a king's striped headdress. Joints: body, head, two forepaws, hind, tail
model('sandstone_sphinx')
body = bone('body',-1,0,8,0); head = bone('head',body,0,26,10); fr = bone('foreR',body,-6,6,8); fl = bone('foreL',body,6,6,8); hind = bone('hind',body,0,8,-14); tail = bone('tail',hind,7,3,-24)
# the long low back, sloping up to an upright chest
cube(body,0,3,-10,14,13,24,'side'); cube(body,0,15.6,-9,10,2,20,'ashlar'); cube(body,0,3,3,16,16,11,'side'); cube(body,0,17,6,13,8,8,'side')
cube(body,0,19,10.6,14,3,1.6,'gold'); cube(body,0,16.6,10.4,12,2.4,1.4,'blue'); cube(body,0,14.4,10.2,10,2.2,1.2,'gold')
for bn, s in ((fr,-1),(fl,1)):
    cube(bn,s*7,0,8,5.6,11,7,'sand'); cube(bn,s*6.6,0,19,5,5,18,'sand'); cube(bn,s*6.6,0,29,6,4.2,4,'ashlar')
    for k in (-2,0,2): cube(bn,s*6.6+k,0,31.4,1,2,1,'dark')
    cube(bn,s*6.6,4.6,14,5.4,1,3,'gold')
mirror(lambda s: (cube(hind,s*8.4,0,-17,6,15,13,'sand'), cube(hind,s*8.6,13,-18,5,4,10,'sand'), cube(hind,s*9.6,0,-8,5,4.6,15,'sand'), cube(hind,s*9.6,0,1.4,5.6,3.6,4,'ashlar')))
cube(tail,6,0,-24.5,4,3.4,5,'side'); cube(tail,10,0,-24,6,3,3,'side'); cube(tail,13,0,-17,3,3,15,'side'); cube(tail,13,0,-8.6,4.6,4.6,4.6,'gold')
# head: a broad face in the frame of the headdress, which widens in steps down to the shoulders
cube(head,0,19.5,13,12,12,8,'face')
cube(head,0,31.5,11,13,4,11,'stripes'); cube(head,0,35.1,10,9,2.4,8,'stripes')
mirror(lambda s: (cube(head,s*7,25.5,11.4,3.4,8,7,'stripes'), cube(head,s*8.8,19.5,11,3.6,9,6,'stripes'), cube(head,s*10.6,15.5,10,3.4,8,5,'stripes'), cube(head,s*6.6,10.5,13.2,4.6,11,2.4,'stripes')))
cube(head,0,20.5,7,15,13,4,'stripes'); cube(head,0,12.5,5,6,9,4,'stripes')
cube(head,0,30.9,17,11.6,2,1.4,'gold'); cube(head,0,32.1,17.2,2.4,4.6,1.8,'gold'); cube(head,0,35.9,17.6,3.4,2.4,2.2,'blue')
cube(head,0,14.5,16,3.4,5.4,2.4,'stripes'); cube(head,0,13.1,16,4.2,1.8,3,'gold')

# share pixels between faces that look alike
for f in F:
    lit = tuple(int(round(c)) for c in f['n'])
    f['id'] = (f['model'] == 'sandstone_sphinx', f['mat'], f['size'], f['side'] if f['mat'] in ('face','stone','carve','ashlar') else '', lit)
finish(sys.argv[1],'magic_kit_draft',512)
