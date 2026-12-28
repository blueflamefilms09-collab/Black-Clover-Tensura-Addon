import sys; sys.path.insert(0,'/home/user/Black-Clover-Tensura-Addon/tools/blender')
import numpy as np
import spell_lib
from spell_lib import *
spell_lib.K = 1        # one unit = one texture pixel = 1/16 block

# ------------------------------------------------ own block textures, 16 x 16, tiled over every face
def rgb(h): return np.array([int(h[i:i+2],16) for i in (0,2,4)], float)
def tile_sand(g, tone):
    base = [rgb(c) for c in ('B98F4A','CFA75C','DDB96C','E8C97E','F3DA95')]
    a = g.choice(5, (16,16), p=[.08,.22,.38,.22,.10])
    t = np.array(base)[a]
    return t * tone
def tile_side(g):          # cut stone of sand: a pale lip, a dark joint, long grooves, a heavy foot
    t = tile_sand(g, 1.0) * .5 + rgb('D9B872') * .5
    t[0] = rgb('F6E2A6'); t[1:3] = t[1:3]*.4 + rgb('EFD691')*.6; t[3] = rgb('A67C3E'); t[12] = rgb('B08746'); t[15] = rgb('8A6430'); t[13:15] *= .90
    for y, x0, n in ((6,1,6),(9,8,7),(10,2,3),(5,11,4)): t[y, x0:x0+n] = rgb('B58C4A'); t[y+1, x0:x0+n] = rgb('EBD08C')
    return t
def tile_chisel(g):        # framed block with a sun over two waves
    t = tile_sand(g, 1.0) * .35 + rgb('D6B26C') * .65
    for k, c in ((0,'F4DE9E'),(1,'A87E40')): t[k, k:16-k] = rgb(c); t[k:16-k, k] = rgb(c)
    t[15] = rgb('80592A'); t[:,15] = rgb('90692F'); t[14,1:15] = rgb('E9CC86'); t[1:15,14] = rgb('E9CC86')
    y, x = np.mgrid[0:16,0:16]; r = np.hypot(x-7.5, y-6); t[(r < 3.6) & (r > 2.0)] = rgb('845B27'); t[r <= 2.0] = rgb('F7D36A')
    for a, b in ((6,2),(6,3),(6,12),(6,13),(2,7),(2,8),(3,4),(3,11)): t[a,b] = rgb('845B27')
    for i in range(3,13): t[11 + (i//2)%2, i] = rgb('845B27')
    return t
def tile_cut(g):
    t = tile_sand(g, 1.0) * .4 + rgb('D8B56E') * .6
    for row in (0,8): t[row] = rgb('F1D999'); t[row+7] = rgb('94702F'); t[row:row+8, (3 if row else 11)] = rgb('9E7738')
    return t
TILES = {'sand': lambda g: tile_sand(g,1.0), 'deep': lambda g: tile_sand(g,.82), 'side': tile_side, 'chisel': tile_chisel, 'cut': tile_cut, 'dark': lambda g: tile_sand(g,.55), 'gold': lambda g: tile_sand(g,.25)*.3 + rgb('FFC83A')*.8}
def paint(f, light):
    h, w = light.shape; g = seed(f['id']); m = f['mat']
    if m == 'stone': m = 'sand' if f['side'] in ('top','bottom') else 'side'
    t = TILES['sand' if m == 'face' else m](seed(m, f['size']))
    ox, oy = 0, 0
    if w < 16: ox = int(g.integers(0, 17-w))
    out = np.tile(t, (h//16+2, w//16+2, 1))[oy:oy+h, ox:ox+w].copy()
    if f['mat'] == 'face' and f['side'] == 'front':
        out[3:5,1:7] *= .78
        for x0 in (1,5): out[4:6, x0:x0+2] = rgb('3A230C'); out[4, x0+(0 if x0==1 else 1)] = rgb('FFE27A')
        out[6,3:5] *= .7
    out *= (.66 + .46*light)[...,None]
    return np.clip(out,0,255)
spell_lib.paint = paint
for n in ('dark','gold','sand','deep','side','chisel','cut','stone','face'): R[n] = np.zeros((2,3))

model('sand_cube'); b = bone('c',-1,0,0,0); box(b,0,-8,0,16,16,16,'sand')
model('sand_block'); b = bone('c',-1,0,0,0); box(b,0,-8,0,16,16,16,'stone')
model('sand_sigil'); b = bone('c',-1,0,0,0); box(b,0,-8,0,16,16,16,'chisel')

# the spear: a long shaft of packed sand, a broad head of sandstone with two barbs, pointing along +z, its middle at 0
model('sand_spear'); b = bone('c',-1,0,0,0)
box(b,0,-2,-8,4,4,38,'deep')
for z in (-24,-14,-4): box(b,0,-3,z,6,6,3,'cut')
box(b,0,-4,-29,7,8,5,'side')
box(b,0,-4,13,10,8,5,'chisel')
box(b,0,-3,18,18,6,6,'side'); box(b,0,-2.5,23,13,5,5,'side'); box(b,0,-2,28,9,4,5,'sand'); box(b,0,-1.5,32,5,3,4,'sand'); box(b,0,-1,35,2,2,3,'sand')
mirror(lambda s: (box(b,s*11,-2,15,5,4,4,'side'), box(b,s*12.5,-1.5,11,3,3,4,'sand')))

# a thin panel of cut sand that stands inside the real blocks of the wall
model('sand_slab'); b = bone('c',-1,0,0,0); box(b,0,-8,0,16,16,2,'side')

# a double of sand: the player's build with a hood and a short cloak
model('sand_double')
body = bone('body',-1,0,12,0); head = bone('head',body,0,24,0); ar = bone('armR',body,-6,23,0); al = bone('armL',body,6,23,0); lr = bone('legR',body,-2,12,0); ll = bone('legL',body,2,12,0)
box(body,0,12,0,8,12,4,'sand'); box(body,0,12,0,8.6,2,4.6,'cut'); box(body,0,11,-3,8.4,13,1.2,'deep',rot=(10,0,0),at=(0,24,-3)); box(body,0,22,0,9,2.4,5,'chisel')
box(head,0,24,0,8,8,8,'face'); box(head,0,31.6,-.6,9,1.4,9.4,'deep'); box(head,0,25,-4.3,9,7,1.4,'deep')
mirror(lambda s: box(head,s*4.4,25,-.8,1.2,7,8,'deep'))
box(ar,-6,12,0,4,12,4,'sand'); box(al,6,12,0,4,12,4,'sand'); box(lr,-2,0,0,4,12,4,'side'); box(ll,2,0,0,4,12,4,'side')

# a step pyramid that caps the tomb
model('sand_cap'); b = bone('c',-1,0,0,0)
box(b,0,0,0,40,7,40,'stone'); box(b,0,7,0,28,7,28,'cut'); box(b,0,14,0,16,7,16,'chisel'); box(b,0,21,0,6,6,6,'sand')

# the great coffin along x (head at -x, towards the caster), 16 units a block: walls (joint 0) and a lid (joint 1)
model('sand_coffin'); b = bone('walls',-1,0,0,0); lid = bone('lid',b,0,34,-48)
SEG = ((-64,-44,48), (-44,-26,72), (-26,-4,96), (-4,20,80), (20,44,62), (44,64,46))      # x from, x to, width
for i,(x0, x1, w) in enumerate(SEG):
    xc, d = (x0+x1)/2, x1-x0
    mirror(lambda s: (box(b,xc,0,s*(w/2-6),d,28,12,'stone'), box(b,xc,28,s*(w/2-5),d+.5,5,14,'cut'), box(b,xc,12,s*(w/2+.4),d*.5,5,1.5,'deep')))
box(b,-64+6,0,0,12,28,40,'stone'); box(b,64-6,0,0,12,28,38,'stone'); box(b,-64+5,28,0,14,5,42,'cut'); box(b,64-5,28,0,14,5,40,'cut')
for x0, x1, w in SEG:
    xc, d = (x0+x1)/2, x1-x0
    box(b,xc,0,0,d,4,w-10,'deep')
    box(lid,xc,34,0,d,8,w+8,'dark'); box(lid,xc,42,0,d+.3,5,w-12,'side')
box(lid,-48,47,0,22,9,24,'face',rot=(0,-90,0)); box(lid,-48,47,0,26,5,36,'chisel')      # the mask on the head end
box(lid,8,47,0,84,5,18,'dark'); box(lid,-18,47,0,16,6,58,'dark'); box(lid,8,51,0,80,2,7,'gold'); box(lid,-18,52,0,7,2,52,'gold')      # the great cross down the lid
mirror(lambda s: box(lid,-34,47,s*16,6,5,16,'dark'))
# one big face of sand at the top left of the sheet: the ground the drawings tile from
model('sand_ground'); b = bone('c',-1,0,0,0); quad(b,((-64,0,64),(64,0,64),(64,0,-64),(-64,0,-64)),'sand',(128,128))
finish(sys.argv[1],'magic_kit_draft',512)
