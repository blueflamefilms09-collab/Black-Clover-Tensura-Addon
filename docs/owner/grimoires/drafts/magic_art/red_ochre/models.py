# Red Ochre Magic: blocky fired clay with painted bands. python -W ignore models.py out
import sys; sys.path.insert(0,'/home/user/Black-Clover-Tensura-Addon/tools/blender')
import numpy as np
import spell_lib
from spell_lib import *

R['ochre'] = np.array([[58,16,8],[104,32,14],[150,52,22],[190,78,32],[218,108,48],[238,146,76]], float)
R['umber'] = np.array([[26,10,6],[48,20,12],[74,32,18],[102,48,26],[132,68,38]], float)
R['yochre'] = np.array([[96,56,10],[150,94,18],[198,134,30],[230,170,50],[248,204,90]], float)
R['chalk'] = np.array([[140,126,110],[184,170,150],[214,202,182],[238,228,208],[255,248,232]], float)
R['char'] = np.array([[10,8,8],[24,18,16],[40,30,26],[60,46,40],[84,68,58]], float)
R['wood'] = np.array([[36,20,10],[62,36,16],[92,56,24],[124,80,36],[158,108,54]], float)
R['wet'] = np.array([[70,12,6],[124,28,10],[170,44,16],[206,70,26],[244,150,100]], float)

WHITE, YEL, BLK, RED = (240,230,208), (232,172,52), (34,20,16), (170,44,20)
base = spell_lib.paint
def paint(f, light):
    out = base(f, light); h, w = light.shape; art = f['art']; g = seed('o', f['id']); y, x = np.mgrid[0:h, 0:w]
    edge = np.minimum(np.minimum(x, w-1-x), np.minimum(y, h-1-y))
    def put(mask, c):
        k = (.55 + .62*light)[...,None]; worn = g.random((h,w)) < .09          # paint that has flaked here and there
        m = mask & ~worn; out[m] = np.clip(np.array(c)*k[m], 0, 255)
    if f['mat'] in ('ochre','umber','yochre','wet','chalk','wood','char'):
        speck = g.random((h,w)); out[speck < .07] *= .80; out[speck > .95] = np.clip(out[speck > .95]*1.18, 0, 255)
        out[edge == 0] *= .80
    if art == 'zig':           # a white zigzag between two dark lines
        mid = h//2; z = np.abs((x % 8) - 4) - 2
        put((np.abs(y - mid - z) < 1.1), WHITE); put((y == mid-4) | (y == mid+4), BLK)
    if art == 'dots':
        put(((x % 5) < 2) & ((y % 6) >= 2) & ((y % 6) < 4) & (edge > 0), WHITE)
    if art == 'band':
        put((y >= 2) & (y < 4), WHITE); put((y >= 4) & (y < 6), BLK); put((y >= h-5) & (y < h-3), YEL); put(((x % 6) < 2) & (y >= 7) & (y < 9), WHITE)
    if art == 'sun' and f['side'] in ('front','back'):
        r = np.hypot(x-(w-1)/2, y-(h-1)/2); s = min(w,h)/2; a = np.arctan2(y-(h-1)/2, x-(w-1)/2)
        put((r < s*.28), YEL); put((r > s*.42) & (r < s*.58), WHITE); put((r > s*.64) & (r < s*.95) & (np.cos(a*8) > .5), WHITE); put((r >= s*.28) & (r <= s*.42), BLK)
    if art == 'mask' and f['side'] == 'front':   # a carved and painted face
        u, v = (x+.5)/w, (y+.5)/h
        put((v > .06) & (v < .15), WHITE)
        for c in (.28, .72):
            r = np.hypot((u-c)*w, (v-.38)*h); put(r < w*.19, WHITE); put(r < w*.10, BLK)
        put((np.abs(u-.5) < .07) & (v > .28) & (v < .64), YEL)
        put((v > .70) & (v < .86) & (np.abs(u-.5) < .34), BLK); put((v > .72) & (v < .84) & (np.abs(u-.5) < .30) & ((x % 4) < 2), WHITE)
        put((np.abs(v-.52 - np.abs(u-.5)*.3) < .04) & (np.abs(u-.5) > .2), RED if f['mat'] != 'ochre' else WHITE)
    if art == 'stripe':        # war paint drawn with three fingers
        d = (x + y*1.0) % 14; put((d < 2.2), WHITE); put((d >= 4) & (d < 6), BLK); put((d >= 8) & (d < 10), YEL)
    if art == 'hand' and f['side'] in ('front','back'):
        u, v = (x+.5)/w, (y+.5)/h; palm = np.hypot((u-.5)*w, (v-.62)*h) < w*.22
        put(palm, WHITE)
        for k, t in ((-.24,.28), (-.08,.18), (.08,.18), (.24,.26)):
            put((np.abs(u-.5-k) < .065) & (v > t) & (v < .62), WHITE)
    return np.clip(out, 0, 255)
spell_lib.paint = paint

# ---------------- the boar (Big Boar Rampage): front +z, feet at y 0, 16 units a block
model('red_ochre_boar')
body = bone('body',-1,0,14,0); head = bone('head',body,0,18,13)
fr = bone('legFR',body,6,10,8); fl = bone('legFL',body,-6,10,8); br = bone('legBR',body,6,10,-10); bl = bone('legBL',body,-6,10,-10)
box(body,0,8,3,18,17,18,'ochre',art='zig'); box(body,0,9,-11,15,14,12,'ochre',art='dots'); box(body,0,24,4,6,5,14,'umber'); box(body,0,22,-10,4,4,12,'umber')
for z,hh in ((11,6),(6,7),(1,6),(-4,5),(-9,4)): box(body,0,28 if z>-6 else 25,z,3,hh,3,'char',rot=(-18,0,0))
box(body,0,16,-18,3,3,6,'umber',rot=(35,0,0))
box(head,0,9,17,14,13,11,'ochre',art='band'); box(head,0,9,25,9,8,6,'umber'); box(head,0,10,28.4,7,5,1,'char')
for s in (1,-1):
    box(head,s*5.4,9,26,2.4,3,3,'chalk'); box(head,s*7,10,27,2,7,2,'chalk',rot=(12,0,-s*12))
    box(head,s*7.1,17,19,1,3,3,'light'); box(head,s*7.0,20,18.5,1,1.6,5,'char')
    box(head,s*6,21,13,3,7,3,'umber',rot=(-20,0,-s*28))
for b,x,z in ((fr,6,8),(fl,-6,8),(br,6,-10),(bl,-6,-10)):
    box(b,x,3,z,5.4,9,6,'ochre'); box(b,x,0,z,5,3.4,5.6,'char')

# ---------------- the totem pole: three carved faces, wings, a horned top
model('red_ochre_totem'); b = bone('c',-1,0,0,0)
box(b,0,0,0,18,5,18,'umber',art='zig')
box(b,0,5,0,13,15,13,'ochre',art='mask'); box(b,0,20,0,16,3,16,'chalk',art='zig')
box(b,0,23,0,12,14,12,'yochre',art='mask'); box(b,0,37,0,15,3,15,'umber',art='dots')
box(b,0,40,0,14,14,13,'ochre',art='mask')
for s in (1,-1):
    box(b,s*13,42,-1,13,6,3,'yochre',art='band',rot=(0,0,s*14)); box(b,s*18,45,-1,6,9,2,'chalk',art='stripe',rot=(0,0,s*14))
    box(b,s*6,54,0,3,10,3,'chalk',rot=(0,0,-s*26))
box(b,0,54,0,6,5,6,'char'); box(b,0,59,0,2,9,2,'light')

# ---------------- a hand of wet ochre: palm faces +z, fingers up, the wrist at 0
model('red_ochre_hand'); b = bone('c',-1,0,0,0)
box(b,0,-8,0,11,9,6,'wet'); box(b,0,0,0,20,17,6,'wet')
for x,l,a in ((-7.6,13,8),(-2.6,16,2),(2.6,15,-3),(7.6,11,-10)):
    box(b,x,16,0,4.4,l,5,'wet',rot=(0,0,a),at=(x,16,0)); 
box(b,11,5,0,5,12,5,'wet',rot=(0,0,-48),at=(11,5,0))
box(b,-3,-14,0,3,6,3,'wet'); box(b,4,-12,0,2,4,2,'wet')

# ---------------- clay armour: breast, back, shoulder, shin
model('red_ochre_breast'); b = bone('c',-1,0,0,0)
box(b,0,-7,0,12,13,3,'ochre',art='sun'); box(b,0,6,0,14,3,3.6,'umber',art='zig'); box(b,0,-10,0,11,3,3.6,'chalk',art='zig')
for s in (1,-1): box(b,s*7,-5,-1,3,11,3,'ochre',art='stripe',rot=(0,s*30,0))
model('red_ochre_pauldron'); b = bone('c',-1,0,0,0)
box(b,0,0,0,11,4,10,'ochre',art='band'); box(b,0,4,0,8,3,8,'ochre'); box(b,0,-4,0,12,4,11,'umber',art='zig'); box(b,0,7,0,3,4,3,'chalk')
model('red_ochre_greave'); b = bone('c',-1,0,0,0)
box(b,0,-7,0,8,13,4,'ochre',art='band'); box(b,0,6,0.6,9,4,5,'umber',art='dots'); box(b,0,-10,0.6,9,3,5,'chalk')

# ---------------- the spear of hardened clay: along +z, its middle at 0
model('red_ochre_spear'); b = bone('c',-1,0,0,0)
box(b,0,-1.6,-9,3.2,3.2,34,'wood')
for z in (-21,-6,5): box(b,0,-2.6,z,5.2,5.2,3,'chalk' if z!=-6 else 'yochre',art='zig')
box(b,0,-3,11,6,6,5,'umber',art='zig')
box(b,0,-3,17,15,6,8,'ochre',art='stripe'); box(b,0,-2.5,23,11,5,6,'ochre',art='dots'); box(b,0,-2,28,7,4,5,'ochre'); box(b,0,-1.4,32,3,2.8,4,'chalk')
for s in (1,-1):
    box(b,s*9,-2,14,5,4,5,'ochre'); box(b,s*11,-1.4,10,3,2.8,4,'umber')
    box(b,s*3.4,-1,-25,4,1.4,9,'chalk',art='stripe',rot=(0,s*16,0))
box(b,0,2,-25,1.4,5,9,'yochre')

# ---------------- a dart: a short shaft, a red-dipped head, three flights
model('red_ochre_dart'); b = bone('c',-1,0,0,0)
box(b,0,-1,-4,2,2,20,'wood'); box(b,0,-2,8,6,4,4,'wet'); box(b,0,-1.5,12,4,3,4,'wet'); box(b,0,-1,15,2,2,3,'wet'); box(b,0,-1.6,5,3.2,3.2,2,'chalk')
for s in (1,-1): box(b,s*3.6,-.6,-12,6,1.2,7,'chalk' if s>0 else 'yochre',art='stripe')
box(b,0,.6,-12,1.2,6,7,'wet')

# ---------------- the painter's brush: its bristles lead along +z
model('red_ochre_brush'); b = bone('c',-1,0,0,0)
box(b,0,-1.6,-26,3.2,3.2,28,'wood'); box(b,0,-2.2,-30,4.4,4.4,4,'chalk',art='band'); box(b,0,-2.4,-12,4.8,4.8,3,'yochre',art='zig')
box(b,0,-2.5,0,13,5,7,'umber',art='zig'); box(b,0,-3.2,6,14,6.4,5,'yochre',art='dots')
box(b,0,-3,13,14,6,9,'wet')
for x,l in zip((-6,-3,0,3,6),(6,10,8,12,5)): box(b,x,-2,17.5+l/2,2.6,4,l,'wet')

# ---------------- a clod of fired clay, and a standing stone
model('red_ochre_clod'); b = bone('c',-1,0,0,0)
box(b,0,-6,0,12,12,12,'ochre'); box(b,5,-2,3,7,8,8,'umber',rot=(0,22,14)); box(b,-4,1,-3,8,7,7,'ochre',art='dots',rot=(18,0,-20))
model('red_ochre_stone'); b = bone('c',-1,0,0,0)
box(b,0,0,0,12,9,9,'umber'); box(b,0,9,0,10,11,8,'ochre',art='hand'); box(b,.6,20,0,7,6,6,'ochre')

# ---------------- a slab of red earth that heaves up: foot at 0
model('red_ochre_slab'); b = bone('c',-1,0,0,0)
box(b,0,0,0,13,15,9,'ochre'); box(b,-1,15,0,9,8,7,'ochre',art='band',rot=(0,0,8)); box(b,0,23,0,5,6,5,'ochre',rot=(0,0,18)); box(b,5,0,2,7,9,8,'umber'); box(b,-6,0,-1,5,7,7,'umber')

# ---------------- the rite fire: logs crossed over a ring of stones
model('red_ochre_hearth'); b = bone('c',-1,0,0,0)
for a in (0,60,120): box(b,0,1,0,22,3,3,'wood',rot=(0,a,0))
for k in range(7):
    a = k*2*math.pi/7; box(b,math.cos(a)*11,0,math.sin(a)*11,5,4,5,'umber',rot=(0,-math.degrees(a),0))
box(b,0,3,0,7,3,7,'char')

finish(sys.argv[1], 'magic_kit_draft', 512)
