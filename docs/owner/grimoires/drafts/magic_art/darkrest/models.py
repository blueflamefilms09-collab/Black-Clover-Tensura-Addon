import sys; sys.path.insert(0,'/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
def ramp(s): return np.array([[int(h[i:i+2],16) for i in (0,2,4)] for h in s.split()],float)
R['night']=ramp('020104 05030B 0B0618 150C2C 2A1854 6A40C0')     # darkness: black body, violet where light catches an edge
R['deep']=ramp('0C0620 190C3C 2C1462 462494 7A48DC AE80FF')
R['edge']=ramp('3A1C78 6030B8 8C54F0 B488FF E6D4FF FFFFFF')
R['fang']=ramp('3A3052 6A5C8C A898C8 D8CCF0 F8F2FF FFFFFF')
R['moon']=ramp('06040C 0E0A1A 19122C 261C40 382A58 54407E')

# a great arm of shadow: elbow at the origin, up +y, the palm looks to +z. joints: 0 forearm, 1 hand, 2 fingers, 3 finger tips, 4 thumb
model('dark2_hand'); a=bone('arm',-1,0,0,0); h=bone('hand',a,0,22,0); f=bone('fingers',h,0,31,0); t=bone('tips',f,0,38,0); th=bone('thumb',h,5,24,0)
box(a,0,-1,0,7.6,13,7.0,'night',art='plate'); box(a,0,11,0,6.4,11.5,5.8,'night',art='plate')
box(a,0,19.4,0,7.4,3.0,6.8,'deep',art='bands')                                   # the cuff
box(h,0,22,0,10,9.5,4.6,'night',art='plate')
for k,(x,l) in enumerate(((-3.75,6.0),(-1.25,7.2),(1.25,7.4),(3.75,6.4))):
    box(f,x,31,0,2.2,l,2.6,'night',art='plate'); box(t,x,38,0,1.9,l-1.2,2.3,'night',art='plate'); box(t,x,38+l-1.2,0,1.1,2.2,1.4,'edge')
box(th,6.0,23,0.6,2.8,6.4,2.8,'night',rot=(0,0,-34),art='plate'); box(th,8.4,28,0.6,2.0,4.6,2.0,'deep',rot=(0,0,-18))

# Yami's afterimage: a blocky swordsman of darkness, feet at y 0, front +z. joints: 0 body, 1 head, 2 right arm, 3 left arm, 4 right leg, 5 left leg
model('dark2_man'); b=bone('body',-1,0,12,0); hd=bone('head',b,0,24,0); ar=bone('armR',b,-6,22,0); al=bone('armL',b,6,22,0); lr=bone('legR',b,-2,12,0); ll=bone('legL',b,2,12,0)
box(b,0,12,0,8.4,12,4.6,'night',art='plate')
box(b,0,11.6,0,8.8,2.2,5.0,'deep',art='belt')                                    # belt
box(hd,0,24,0,8,8,8,'night',art='plate')
for x,z,w,hh in ((-2.6,1.8,2.6,3.0),(0.2,-0.6,3.2,4.0),(2.8,1.0,2.4,2.4),(-1.6,-3.0,3.0,2.6),(2.2,-2.8,2.6,3.2),(0,3.0,2.2,2.0)): box(hd,x,31.5,z,w,hh,w,'night',art='plate')
box(hd,-1.8,27.3,4.1,1.9,0.9,0.3,'edge'); box(hd,1.8,27.3,4.1,1.9,0.9,0.3,'edge')           # the eyes
for s,bn in ((-1,ar),(1,al)):
    box(bn,6.2*s,12.6,0,3.9,11.6,3.9,'night',art='plate')
for s,bn in ((-1,lr),(1,ll)):
    box(bn,2.1*s,0,0,4.0,12,4.2,'night',art='plate'); box(bn,2.1*s,0,0.6,4.3,3.2,5.0,'deep',art='plate')
box(ar,-6.2,11.6,3.0,1.4,1.4,5.0,'deep')                                          # grip
box(ar,-6.2,11.0,5.6,3.4,2.8,1.0,'edge')                                          # guard
box(ar,-6.2,11.8,14.8,0.8,2.4,18,'night',art='plate'); box(ar,-6.2,14.0,14.8,0.5,0.5,18,'edge')

# the thrown lance: along +z, its middle of weight at z 0
model('dark2_lance'); s=bone('root',-1,0,0,0)
box(s,0,-0.8,-6,1.7,1.7,30,'night',art='bands')
for z in (-17,-4,6.5): box(s,0,-1.4,z,2.8,2.8,1.6,'deep',art='plate')
box(s,0,-1.0,-21.6,2.1,2.1,2.0,'edge')
for d in (-1,1):                                                                   # the wings under the head
    box(s,3.0*d,-0.55,11.0,4.6,1.1,2.6,'deep'); box(s,5.2*d,-0.55,13.2,1.5,1.1,4.6,'night',art='plate'); box(s,5.2*d,-0.4,16.4,0.8,0.8,2.0,'edge')
    box(s,0,3.0*d-0.55,11.0,1.1,4.6,2.6,'deep'); box(s,0,5.2*d-0.55,13.2,1.1,1.5,4.6,'night',art='plate')
for z0,w,l in ((9.0,4.0,3.0),(12.0,7.4,4.0),(16.0,6.0,4.0),(20.0,4.4,3.6),(23.6,2.8,3.0),(26.6,1.4,2.6)):
    box(s,0,-0.6,z0+l/2,w,1.2,l,'night',art='plate')
    for d in (-1,1): box(s,d*(w/2+0.25),-0.3,z0+l/2,0.5,0.6,l,'edge')
box(s,0,-1.2,17.0,1.2,2.4,16,'deep')

# the shadow's head: front +z, the hinge of the jaw at the origin. joints: 0 upper, 1 lower
model('dark2_maw'); u=bone('upper',-1,0,0,0); lo=bone('lower',u,0,0,0)
box(u,0,0,-3,22,14,9,'night',art='chip')                                          # the back of the head
box(u,0,1,8.5,20,9,14,'night',art='chip'); box(u,0,1,19,16,7,8,'night',art='chip')
for d in (-1,1): box(u,5.6*d,12.4,12.5,10,2.6,7,'deep',rot=(0,0,19*d))              # brows drawn down in anger
for d in (-1,1):
    box(u,5.6*d,10.0,15.8,5.4,2.8,0.9,'edge',rot=(0,0,20*d))                        # eyes
    box(u,9.0*d,11,-1,4,8,4,'night',art='chip',rot=(-30,0,-24*d)); box(u,11.6*d,17.5,-4.5,2.8,8,2.8,'deep',rot=(-44,0,-30*d)); box(u,13.8*d,23,-10,1.8,7,1.8,'edge',rot=(-66,0,-22*d)); box(u,12.0*d,3,2,5,3,3,'night',rot=(0,0,28*d)); box(u,11.0*d,9,3,4,2.4,3,'night',rot=(0,0,-20*d))   # horns
    for z,l in ((4,3.4),(9,3.0),(14,4.2),(19,3.0),(22,5.4)): box(u,(8.8 if z<18 else 6.8)*d,1-l,z,2.2,l+.4,2.2,'fang')
for x,l in ((-4,4.6),(-1.3,2.6),(1.3,2.6),(4,4.6)): box(u,x,1-l,22,1.8,l+.4,1.8,'fang')
box(u,0,0.4,11,18,1.2,24,'deep',art='throat')
box(lo,0,-6,9,19,5,20,'night',art='chip'); box(lo,0,-6,21,14,5,6,'night',art='chip'); box(lo,0,-8,0,20,8,8,'night',art='chip')
box(lo,0,-1.4,11,17,0.8,22,'deep',art='throat')
for d in (-1,1):
    for z,l in ((6,3.0),(11,3.4),(16,2.8),(21,4.8)): box(lo,(8.4 if z<18 else 5.8)*d,-1.4,z,2.0,l,2.0,'fang')
for x in (-2.6,0,2.6): box(lo,x,-1.4,23,1.6,2.8,1.6,'fang')

# a moon of blocks: every cube a block, craters painted on it
model('dark2_moon'); m=bone('root',-1,0,0,0)
S=4.0
for i in range(-4,4):
    for j in range(-4,4):
        for k in range(-4,4):
            x,y,z=(i+.5)*S,(j+.5)*S,(k+.5)*S
            if x*x+y*y+z*z<=13.6**2: box(m,x,y-S/2,z,S,S,S,'moon',art='chip')
finish(sys.argv[1],'magic_kit_draft',512)
