import sys; sys.path.insert(0,'/home/user/Black-Clover-Tensura-Addon/tools/blender'); import spell_lib; from spell_lib import *
def ramp(s): return np.array([[int(h[i:i+2],16) for i in (0,2,4)] for h in s.split()],float)
# faces that burn from the rim to the middle: the ramp runs from the edge inward
G = {'gleam': '6E2E04 C9780E F7B524 FFE27A FFFBE4 FFFFFF FFFFFF', 'black': 'FFFFFF C9D4EC 3A3F56 0B0A12 040308 040308 020204 020204', 'king': '24408C 7FA6E6 D9EAFF FFFFFF FFFFFF FFFFFF FFFFFF FFFFFF FFFFFF', 'kingmid': 'C98A14 F0C040 FFE68C FFFBE0 FFFFFF'}
for k, v in G.items(): R[k] = ramp(v)
R['rim'] = ramp('5A2604 8E4A06 C07A10 EFB028 FFDC68'); R['white'] = ramp('F2C860 FFEEB0 FFFFFF FFFFFF'); R['dirt'] = ramp('2A1A10 43291A 5E3C26 7A5236 96694A'); R['turf'] = ramp('24401A 335A24 467530 5C9140 78AE56')
R['gold'] = ramp('6A3C06 A86A10 DCA028 FFD45C FFF4B8'); R['soot'] = ramp('020204 06060C 101018 E8F0FF')
_paint = spell_lib.paint
def paint(f, light):
    if f['mat'] not in G: return _paint(f, light)
    R['light'] = R[f['mat']]; return _paint(dict(f, mat='light'), light)
spell_lib.paint = paint
# every sword lies along +z, point forward, its flat side up (width along x), the grip end behind 0
def verdict(name, fine):
    model(name); b = bone('root',-1,0,0,0)
    box(b,0,-1,15,6,2,30,'gleam'); box(b,0,-1,34.5,4.2,2,9,'gleam'); box(b,0,-1,42,2.2,2,6,'gleam')
    box(b,0,-1.3,-1.4,15,2.6,2.8,'rim'); box(b,0,-1,-8,2.2,2,10.4,'rim')
    if fine:
        box(b,0,-1.7,17,1.6,3.4,32,'white')
        for s in (-1,1): box(b,s*6.6,-1.2,2,2.0,2.4,5,'rim'); box(b,s*5.2,-1.1,-4.6,2,2.2,4,'rim')
        box(b,0,-1.6,-13.8,3.4,3.2,3,'rim')
verdict('light_verdict',True); verdict('light_verdict_s',False)
# the black light: no guard, crooked, barbed, like something broken off
model('light_black'); b = bone('root',-1,0,0,0)
box(b,0,-1,10,5.4,2,20,'black'); box(b,-1.3,-1,24,4.6,2,10,'black'); box(b,.6,-1,34,3.4,2,9,'black'); box(b,-.6,-1,42,1.8,2,6,'black'); box(b,0,-1,-7,2.2,2,9,'black'); box(b,-.8,-1.3,0,10.5,2.6,2.6,'black')
# the king's greatsword: a slab as wide as a door, three leaves on the guard
model('light_king'); b = bone('root',-1,0,0,0)
box(b,0,-1.4,24,15.6,2.8,40,'king'); box(b,0,-1.9,27,4,3.8,36,'kingmid'); box(b,0,-1.5,7,4,3,6,'gold')
box(b,0,-1.4,47,15.6,2.8,6,'king'); box(b,0,-1.4,52.5,11.6,2.8,5,'king'); box(b,0,-1.4,57,7.4,2.8,4,'king'); box(b,0,-1.4,60.6,3.2,2.8,3.4,'king')
box(b,0,-2,1.6,24,4,4,'gold',art='plate')
for s in (-1,1): box(b,s*12.6,-2.2,3.6,4.4,4.4,7,'gold',art='plate'); box(b,s*12.6,-1.5,8.8,2.4,3,3.6,'king'); box(b,s*3.5,-3,1.6,4.6,6,4.6,'king')
box(b,0,-3,5.6,4.6,6,4.6,'king'); box(b,0,-3.3,2.6,2.6,6.6,2.6,'gold')
box(b,0,-1.3,-9,2.6,2.6,17.4,'gold',art='bands'); box(b,0,-2.2,-19.4,5.4,4.4,4,'gold',art='plate'); box(b,0,-1.6,-22.4,2.8,3.2,2.4,'king')
# clods of the ground it ploughs up
model('light_clod')
for i,(w,h,d) in enumerate(((8,7,8),(6,5,7),(4,4,4))):
    b = bone('c%d'%i,-1,0,0,0); box(b,0,-h/2,0,w,h-2,d,'dirt',art='dirt'); box(b,0,h/2-2,0,w,2,d,'turf',art='dirt')
finish(sys.argv[1],'magic_kit_draft',256)
