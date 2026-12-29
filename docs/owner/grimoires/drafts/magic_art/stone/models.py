# Stone Magic: hewn and carved stone. Stone bricks, chiselled reliefs, moss in the joints, pale blue runes, granite. Block textures of our own, light baked in Blender.
import sys; sys.path.insert(0,'/home/user/Black-Clover-Tensura-Addon/tools/blender')
import numpy as np
import spell_lib
from spell_lib import *
spell_lib.K = 1        # one unit = one texture pixel = 1/16 block

def rgb(h): return np.array([int(h[i:i+2],16) for i in (0,2,4)], float)
PALE, LIGHT, BASE, MID, DARK, JOINT = rgb('D6DAE0'), rgb('B4B8BF'), rgb('8F9299'), rgb('797C84'), rgb('5B5D66'), rgb('383A42')
MOSS, MOSSL, MOSSD = rgb('557F35'), rgb('7FAC4A'), rgb('34551F')
RUNE, RUNEH, RUNED = rgb('8FE4FF'), rgb('E8FCFF'), rgb('2E7FA8')
def speck(g, base, a=.10, k=2):
    n = g.integers(-2, 3, (16//k, 16//k)) * a / 2; return base * (1 + np.kron(n, np.ones((k,k))))[...,None]
def bevel(t, y0, y1, x0, x1, hi=PALE, lo=DARK):
    t[y0, x0:x1] = hi; t[y0:y1, x0] = hi*.94; t[y1-1, x0:x1] = lo; t[y0:y1, x1-1] = lo
def brick(g):
    t = speck(g, BASE, .10)
    for y0, cuts in ((0, (0, 16)), (8, (0, 8, 16))):
        for a, b in zip(cuts, cuts[1:]):
            bevel(t, y0, y0+7, a, b)
        t[y0+7] = JOINT
    for _ in range(3):
        y, x = g.integers(2, 13), g.integers(2, 11); t[y, x:x+3] = MID*.9; t[y+1, x+1:x+4] = LIGHT
    return t
def mossy(g):
    t = brick(g)
    for _ in range(9):
        y, x = g.integers(0, 14), g.integers(0, 14); t[y:y+2, x:x+g.integers(2,5)] = [MOSS, MOSSD, MOSSL][g.integers(3)]
    for x in range(16):
        d = g.integers(1, 5); t[0:d, x] = MOSS if x % 3 else MOSSL; t[d-1, x] = MOSSD
    return t
def smooth_(g):
    t = speck(g, BASE*.4+LIGHT*.6, .06); bevel(t, 0, 16, 0, 16, PALE, DARK); t[1:15,1] = LIGHT; t[14,1:15] = MID
    return t
def cracked(g):
    t = speck(g, MID, .14); bevel(t, 0, 16, 0, 16, LIGHT, JOINT)
    for _ in range(3):
        y, x = 0, int(g.integers(3, 12))
        while y < 16:
            t[y, x] = JOINT; t[y, min(15, x+1)] = LIGHT; y += 1; x = int(np.clip(x + g.integers(-1, 2), 0, 15))
    return t
def chisel(g):        # a square spiral cut into the face, the way of chiselled stone bricks
    t = speck(g, BASE, .08); bevel(t, 0, 16, 0, 16, PALE, JOINT)
    bevel(t, 2, 14, 2, 14, DARK, PALE); bevel(t, 3, 13, 3, 13, LIGHT, DARK)
    art = ["........", "DDDDDDD.", "......D.", "DDDD..D.", "D..D..D.", "D.....D.", "DDDDDDD.", "........"]
    for y, row in enumerate(art):
        for x, ch in enumerate(row):
            if ch == 'D': t[4+y, 4+x] = JOINT; t[5+y, 4+x] = PALE if art[min(7,y+1)][x] != 'D' else t[5+y, 4+x]
    return t
GLYPHS = [["...XX...", "..X..X..", ".X.XX.X.", "X..XX..X", "...XX...", "..XXXX..", ".X.XX.X.", "...XX..."],
          ["XXXXXXXX", "X......X", "X.XXXX.X", "X.X..X.X", "X.X.XX.X", "X.X....X", "X.XXXXXX", "X......."],
          ["X..XX..X", ".X.XX.X.", "..XXXX..", "...XX...", "XXXXXXXX", "...XX...", "..X..X..", ".X....X."]]
def rune(g, k=None):
    t = speck(g, BASE*.6+MID*.4, .08); bevel(t, 0, 16, 0, 16, PALE, JOINT); bevel(t, 2, 14, 2, 14, DARK, LIGHT)
    art = GLYPHS[int(g.integers(3)) if k is None else k]
    for y, row in enumerate(art):
        for x, ch in enumerate(row):
            if ch == 'X':
                t[4+y, 4+x] = RUNE
                if y == 0 or art[y-1][x] != 'X': t[3+y, 4+x] = JOINT
    t[7:9, 7:9] = RUNEH
    return t
def granite(g):
    pal = np.array([rgb('A39698'), rgb('BC9C94'), rgb('86787C'), rgb('DDD2CE'), rgb('4E464E'), rgb('BDB8BC')])
    a = g.choice(6, (16,16), p=[.34,.22,.20,.08,.08,.08]); return pal[a]
def granitecut(g):
    t = granite(g); bevel(t, 0, 16, 0, 16, rgb('EFE6E2'), rgb('403A42')); return t
def moss(g):
    t = speck(g, MOSS, .22, 1); a = g.random((16,16)); t[a < .16] = MOSSL; t[a > .85] = MOSSD; return t
def top(g):
    t = speck(g, LIGHT, .07); bevel(t, 0, 16, 0, 16, PALE, MID); return t
def mosstop(g):
    t = top(g); a = np.kron(g.random((8,8)), np.ones((2,2))); t[a < .5] = MOSS; t[a < .2] = MOSSL; t[a > .9] = MOSSD; return t
def dark(g): return speck(g, JOINT, .10)
TILES = {'brick': brick, 'mossy': mossy, 'smooth': smooth_, 'cracked': cracked, 'chisel': chisel, 'rune': rune, 'granite': granite, 'gcut': granitecut, 'moss': moss, 'top': top, 'mtop': mosstop, 'dark': dark,
         'glow': lambda g: speck(g, RUNE, .06), 'eye': lambda g: speck(g, RUNEH, .03)}
FIT = ('chisel', 'rune', 'glow', 'eye')
def paint(f, light):
    h, w = light.shape; g = seed('st', f['mat'], w, h, f['side'] if f['mat'] in ('mossy','moss') else ''); m = f['mat']
    if m == 'wall': m = 'top' if f['side'] in ('top','bottom') else 'brick'
    if m == 'mwall': m = 'mtop' if f['side'] == 'top' else 'top' if f['side'] == 'bottom' else 'mossy'
    if m == 'carve': m = 'top' if f['side'] in ('top','bottom') else 'chisel'
    if m == 'runed': m = 'top' if f['side'] in ('top','bottom') else 'rune' if f['side'] in ('front','back') else 'brick'
    if m == 'runetop': m = 'rune' if f['side'] == 'top' else 'brick' if f['side'] != 'bottom' else 'dark'
    t = TILES[m](seed(m, w, h, 7))
    if m in FIT and (w != 16 or h != 16):        # one picture, fitted to the face
        out = t[(np.arange(h) * 16 // h)][:, (np.arange(w) * 16 // w)].copy()
    else:
        out = np.tile(t, (h//16+1, w//16+1, 1))[:h,:w].copy()
        if m in ('brick','mossy','cracked','smooth','gcut') and (h < 16 or w < 16):
            out[0] = out[0]*.5 + PALE*.5; out[-1] = out[-1]*.5 + JOINT*.5; out[:,-1] = out[:,-1]*.6 + JOINT*.4
    k = np.clip(light, 0, 1)
    if m in ('glow','eye','rune'):
        lit = (.56 + .58 * k)[...,None]; glow = (np.abs(out - RUNE).sum(-1) < 40) | (np.abs(out - RUNEH).sum(-1) < 40) | (m != 'rune')
        out = np.where(glow[...,None], out, out * lit)
    else: out = out * (.52 + .64 * k)[...,None]
    return np.clip(out, 0, 255)
spell_lib.paint = paint
for n in list(TILES) + ['wall','mwall','carve','runed','runetop']: R[n] = np.zeros((2,3))
def cube(b, x, y, z, w, h, d, mat, **k): box(b, x, y, z, w, h, d, mat, **k)
def one(name): model('stone_'+name); return bone('c',-1,0,0,0)

# ---- loose blocks, their middle at 0
for n, m in (('brick','wall'), ('mossblock','mwall'), ('carved','carve'), ('runeblock','runed')):
    b = one(n); cube(b,0,-8,0,16,16,16,m)
b = one('chip'); cube(b,0,-5,0,11,10,12,'cracked',rot=(10,22,8)); cube(b,4,-1,2,8,8,7,'brick',rot=(-16,38,18)); cube(b,-4,-6,-3,8,6,8,'smooth',rot=(22,-28,-14))
b = one('pebble'); cube(b,0,-4,0,8,8,8,'smooth'); cube(b,0,-3,0,11,6,6,'smooth'); cube(b,0,-5.5,0,6,11,6,'smooth'); cube(b,0,-3,0,6,6,11,'cracked')
b = one('panel'); cube(b,0,-8,0,16,16,8,'wall')
# ---- the bolt: a dressed stone quarrel, point along +z
b = one('bolt')
cube(b,0,-5,-4,10,10,12,'runed'); cube(b,0,-6.5,-11,13,13,3,'carve'); cube(b,0,-6.5,3,13,13,3,'carve')
cube(b,0,-5,7,10,10,4,'brick'); cube(b,0,-4,11,8,8,4,'smooth'); cube(b,0,-3,15,6,6,4,'smooth'); cube(b,0,-2,18.5,4,4,3,'top'); cube(b,0,-1,21,2,2,2,'top')
cube(b,0,-4,-14,8,8,4,'brick')
mirror(lambda s: (cube(b,s*8,-1.5,-13,8,3,6,'smooth',rot=(0,s*-22,0)), cube(b,0,s*8-1.5,-13,3,8,6,'smooth',rot=(s*22,0,0))))
# ---- a slab pushed out of the ground: foot, chiselled body, mossy cap. 1.25 blocks wide, 2.3 tall
b = one('slab')
cube(b,0,0,0,22,5,9,'wall'); cube(b,0,5,0,18,10,7,'brick'); cube(b,0,15,0,18,14,7.6,'carve'); cube(b,0,29,0,18,6,7,'brick'); cube(b,0,35,0,21,4,9,'mwall'); cube(b,0,39,0,12,3,7,'mwall')
# ---- the piston stone of the field: its top carries a rune, the foot below the ground
b = one('flag'); cube(b,0,0,0,16,18,16,'wall'); cube(b,0,18,0,19,3,19,'smooth'); cube(b,0,21,0,14,2,14,'runetop')
# ---- the fist: four fingers stacked with dark gaps between them, the thumb over the top, a narrow wrist in a carved cuff. Point along +z
b = one('fist')
cube(b,0,-11,0,9,22,9,'dark')
for i, y in enumerate((5.6,-.2,-6,-11.8)):
    w = (19,20,19,17)[i]
    cube(b,0,y,8,w,5,11,('smooth','wall','smooth','wall')[i]); cube(b,0,y+.5,14.4,w-5,4,2.4,'top')
cube(b,0,-12,-3,18,24,12,'brick')
cube(b,0,11.4,5,8,6,18,'smooth',rot=(0,8,0)); cube(b,-2,8,15,8,8,6,'cracked',rot=(28,14,0)); cube(b,-2.6,6,18,7,5,2.4,'top',rot=(28,14,0))
cube(b,0,-7,-11,11,14,6,'cracked'); cube(b,0,-9.5,-16,19,19,5,'carve'); cube(b,0,-7,-23,14,14,10,'brick'); cube(b,0,-8.5,-29,17,17,3,'carve')
cube(b,9.6,-4,-3,1.2,9,9,'rune'); cube(b,-9.6,-4,-3,1.2,9,9,'rune'); cube(b,3,12,-4,8,1.4,7,'moss')
# ---- a standing tablet with a rounded head, a rune on both faces
b = one('tablet'); cube(b,0,0,0,20,3,7,'wall'); cube(b,0,3,0,16,6,4,'brick'); cube(b,0,9,0,16,16,4.6,'runed'); cube(b,0,25,0,14,3,4,'brick'); cube(b,0,28,0,10,3,4,'brick'); cube(b,0,31,0,5,2,4,'mwall')
# ---- the masonry armour: chest course, shoulder stones, a battlement, a belt tasset
b = one('chest'); cube(b,0,-5,0,9,10,3.4,'brick'); cube(b,0,-2.6,1.4,5.4,5.4,1.6,'rune'); cube(b,0,5,0,11,2.4,4,'smooth'); mirror(lambda s: cube(b,s*5.4,-4,-1,3,9,3,'brick',rot=(0,s*34,0)))
b = one('pauldron'); cube(b,0,-3,0,9,5,9,'wall'); cube(b,.6,2,0,7,3,8,'brick'); cube(b,0,-4.4,0,10,1.6,10,'smooth'); mirror(lambda s: cube(b,0,5,s*2.8,4,3,2.4,'mwall'))
b = one('tasset'); cube(b,0,-5,0,6,9,2,'brick'); cube(b,0,4,0,7,2,2.6,'smooth'); cube(b,0,-6.6,0,4,1.8,2,'dark')
b = one('merlon'); cube(b,0,0,0,16,5,16,'wall'); cube(b,0,5,0,12,9,12,'brick'); cube(b,0,14,0,14,2,14,'mtop')
# ---- skin of stone: a thin cracked plate
b = one('skin'); cube(b,0,-4,0,7,8,1.4,'cracked'); cube(b,.6,-1,.8,4,3,1,'smooth')
# ---- the crest of the sentinel: a tower shield and a block hammer
b = one('shield'); cube(b,0,0,0,18,22,3,'brick'); cube(b,0,22,0,22,3,4,'smooth'); cube(b,0,-5,0,12,5,3,'brick'); cube(b,0,-8,0,6,3,3,'dark'); cube(b,0,4,.6,12,14,3,'rune'); mirror(lambda s: cube(b,s*10,0,0,3,22,4,'smooth'))
b = one('hammer'); cube(b,0,-14,0,3,30,3,'dark'); cube(b,0,14,0,10,10,18,'carve'); mirror(lambda s: cube(b,0,13,s*10,12,12,3,'brick')); cube(b,0,24,0,6,3,6,'smooth'); cube(b,0,-16,0,5,3,5,'smooth')
# ---- the wall's end tower: a buttress 4.5 blocks high
b = one('buttress')
cube(b,0,0,0,21,8,26,'mwall'); cube(b,0,8,0,18,24,22,'wall'); cube(b,0,32,0,19,6,23,'smooth'); cube(b,0,38,0,17,22,19,'wall'); cube(b,0,43,0,18.4,12,12,'runed'); cube(b,0,60,0,21,4,23,'smooth'); cube(b,0,64,0,14,7,14,'brick'); cube(b,0,71,0,17,3,17,'mtop'); cube(b,0,74,0,7,5,7,'smooth')
# ---- the granite lance: a square spear of speckled stone, its point up
b = one('lance')
cube(b,0,0,0,13,4,13,'gcut'); cube(b,0,4,0,11,12,11,'granite'); cube(b,0,16,0,12,3,12,'gcut'); cube(b,0,19,0,9,9,9,'granite'); cube(b,0,28,0,7,8,7,'granite'); cube(b,0,36,0,5,7,5,'gcut'); cube(b,0,43,0,3,6,3,'gcut'); cube(b,0,49,0,1.4,4,1.4,'gcut')
mirror(lambda s: (cube(b,s*6,1,0,4,16,4,'granite',rot=(0,0,s*-18)), cube(b,0,1,s*6,4,13,4,'granite',rot=(s*18,0,0))))
# ---- a column: base, fluted shaft of drums, capital
b = one('pillar')
cube(b,0,0,0,24,5,24,'mwall'); cube(b,0,5,0,19,4,19,'smooth')
for i, y in enumerate((9,23,37)):
    cube(b,0,y,0,15,13,12,'brick'); cube(b,0,y,0,12,13,15,'brick'); cube(b,0,y+13,0,16,1,16,'dark')
cube(b,0,51,0,18,4,18,'smooth'); cube(b,0,55,0,22,5,22,'carve'); cube(b,0,60,0,26,4,26,'smooth'); cube(b,0,64,0,16,3,16,'mtop')
# ---- the falling keystone: a blocky round boulder 3 blocks across with carved bands, its middle at 0
b = one('boulder')
cube(b,0,-18,0,36,36,36,'wall'); cube(b,0,-24,0,26,48,26,'brick'); cube(b,0,-13,0,48,26,26,'brick'); cube(b,0,-13,0,26,26,48,'brick')
cube(b,0,-5,0,50,10,28,'carve'); cube(b,0,-5,0,28,10,50,'carve'); mirror(lambda s: (cube(b,0,-9,s*24.4,18,18,2,'rune'), cube(b,s*24.4,-9,0,2,18,18,'rune'))); cube(b,0,24,0,20,2.4,20,'moss'); cube(b,6,18,8,18,2,18,'moss')
# ---- a step of the quarry rim
b = one('step'); cube(b,0,0,0,26,8,12,'wall'); cube(b,-6,8,0,13,6,11,'brick'); cube(b,8,8,-1,9,3,9,'cracked',rot=(0,14,0)); cube(b,0,8,-1,26,.6,9,'mtop')
# ---- the colossus: a walking statue. body, head, arms, legs
model('stone_colossus')
body = bone('body',-1,0,26,0); head = bone('head',body,0,50,4); aR = bone('armR',body,-19,45,0); aL = bone('armL',body,19,45,0); lR = bone('legR',body,-8,26,0); lL = bone('legL',body,8,26,0)
cube(body,0,24,0,20,9,13,'brick'); cube(body,0,32,0,17,6,11,'dark'); cube(body,0,36,0,30,17,18,'wall'); cube(body,0,39,9,14,12,2.4,'rune'); cube(body,0,53,-1,26,4,16,'mwall'); cube(body,0,26,7,8,10,2,'carve')
mirror(lambda s: cube(body,s*11,53,-3,8,6,10,'mwall'))
cube(head,0,50,6,14,14,13,'smooth'); cube(head,0,62,6,18,4,16,'wall'); cube(head,0,58.4,12.4,15,3.4,2,'brick'); cube(head,0,48,11,10,7,4,'brick'); cube(head,0,52,13.2,3,7,1.4,'top')
mirror(lambda s: (cube(head,s*3.6,56.2,12.6,3.6,2,1,'eye'), cube(head,s*7,66,6,4,4,4,'brick'))); cube(head,0,66,11,4,4,4,'brick'); cube(head,0,66,1,4,4,4,'mwall')
for bn, s in ((aR,-1),(aL,1)):
    cube(bn,s*21,42,0,15,14,16,'mwall'); cube(bn,s*22.5,26,0,9,17,10,'brick'); cube(bn,s*23,11,1,13,17,14,'wall'); cube(bn,s*23,25,1,14.4,3,15.4,'carve'); cube(bn,s*23,2,2,15,10,16,'cracked'); cube(bn,s*23,1,10.2,14,7,3,'smooth'); cube(bn,s*29.4,14,1,1,10,8,'rune')
for bn, s in ((lR,-1),(lL,1)):
    cube(bn,s*8.6,14,0,10,14,11,'brick'); cube(bn,s*9,12,2,13,5,13,'carve'); cube(bn,s*9,3,0,11,10,12,'wall'); cube(bn,s*9.4,0,2,14,4,18,'mwall')

# share pixels between faces that look alike
for f in F:
    lit = tuple(int(round(c)) for c in f['n'])
    f['id'] = (f['model'] == 'stone_colossus', f['mat'], f['size'], f['side'] if f['mat'] in ('wall','mwall','carve','runed','runetop','mossy','moss') else '', lit)
finish(sys.argv[1],'magic_kit_draft',512)
