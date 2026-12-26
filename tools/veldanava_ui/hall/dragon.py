"""Veldanava himself: few, clean cubes in parts that can move, and a hand-painted skin where every face has its own place.
Before (2026-12-26) every cube showed a random piece of one busy tile and the head was full of slanted cubes cutting through each other: it looked broken. Numbers are hall units; -Y looks at the viewer."""
import math, numpy as np
from mathutils import Matrix, Vector
DENS=16                 # painted pixels per unit
K=1.62                  # size of the head
E3=lambda x,y,z:(Matrix.Rotation(math.radians(z),3,'Z')@Matrix.Rotation(math.radians(x),3,'X')@Matrix.Rotation(math.radians(y),3,'Y'))
hx=lambda s:np.array([[int(c[i:i+2],16) for i in(0,2,4)] for c in s.split()],float)
RAMP={'scale':hx('4a5680 7c8cb4 a9b9d8 cbd7eb e4ebf7 f8fbff'),'blue':hx('131b46 1f2f78 2f4cab 4870d2 769aec abc5fb'),'gold':hx('4a2f0e 86591c bb8a34 e0b856 f6db8c fff3ca'),
 'belly':hx('7b6a5c ad9a82 d2c1a4 e6d9bf f3ead8 fdf9ef'),'claw':hx('15141f 232130 353246 4c4862 6d6888 9691b4'),'dark':hx('0a0b14 0f111d 151828 1b1f33 222740 2a304d'),'fin':hx('101a4a 1a2d7a 2a4bb0 4377dc 74a8f6 b2d6ff')}
class Cube:
    def __init__(s,part,mat,c,size,R=None,taper=1.,tz=None,band=None,plain=False): s.part,s.mat,s.c,s.s,s.R,s.taper,s.tz,s.band,s.plain=part,mat,Vector(c),size,R or Matrix.Identity(3),taper,taper if tz is None else tz,band,plain
    def faces(s):
        """corner lists (top left, top right, bottom right, bottom left), width, height, which side, seen from outside"""
        x,y,z=[v/2 for v in s.s]; p=lambda a,b,d:s.c+s.R@Vector((a*x*(s.taper if b<0 else 1),b*y,d*z*(s.tz if b<0 else 1)))
        for q,w,h,n in(([(-1,-1,1),(1,-1,1),(1,-1,-1),(-1,-1,-1)],0,2,'front'),([(1,1,1),(-1,1,1),(-1,1,-1),(1,1,-1)],0,2,'back'),([(1,-1,1),(1,1,1),(1,1,-1),(1,-1,-1)],1,2,'right'),([(-1,1,1),(-1,-1,1),(-1,-1,-1),(-1,1,-1)],1,2,'left'),([(-1,1,1),(1,1,1),(1,-1,1),(-1,-1,1)],0,1,'top'),([(-1,-1,-1),(1,-1,-1),(1,1,-1),(-1,1,-1)],0,1,'under')):
            yield [p(*k) for k in q],s.s[w],s.s[h],n
TILES={}
def skin(cube,w,h,side,rng):
    """the painted pixels of one face: calm base colour, a light upper edge, a dark lower edge, few marks"""
    if cube.mat.startswith('tile:'):
        t=TILES[cube.mat[5:]]; H,W=t.shape[:2]; x,y=rng.integers(0,W//8)*8,rng.integers(0,H//8)*8; return t[(np.arange(h)+y)%H][:,(np.arange(w)+x)%W]
    r=RAMP[cube.mat]; a=np.full((h,w),3.)
    if not cube.plain:
        if h>2: a[0]+=1; a[-1]-=1
        if w>3: a[:,0]-=.5; a[:,-1]-=.5
    if cube.band=='y' and side in('under','top','left','right') or cube.band=='z' and side in('front','back','left','right'):
        t=np.arange(w)[None,:] if side in('left','right') and cube.band=='y' else np.arange(h)[:,None]; a=a+np.where(t%6==5,-1.6,np.where(t%6==0,.8,0))
    elif cube.mat in('scale','blue') and not cube.plain and w>=7 and h>=6:                      # small scales in even rows, one shade apart
        for y in range(4,h-2,5):
            o=(w%8)//2+(4 if (y//5)%2 else 0)
            for x in range(o,w-4,8): a[y,x+1:x+4]-=.55; a[y-1,x]-=.55; a[y-1,x+4]-=.55; a[y-1,x+1:x+4]+=.3
    elif cube.mat=='gold' and not cube.plain and max(w,h)>6: a=a+np.where((np.arange(h)[:,None] if h>=w else np.arange(w)[None,:])%5==4,-.9,0)
    elif cube.mat=='fin': a=a+np.where((np.arange(h)[:,None])%3==2,-1.2,0)
    a=a+(rng.random((h,w))<.03)*-.6; i=np.clip(a,0,5); lo=np.floor(i).astype(int); f=(i-lo)[...,None]; return r[lo]*(1-f)+r[np.minimum(lo+1,5)]*f
def eye(w,h):
    a=np.zeros((h,w,3)); a[:]=(255,196,64); a[0]=(255,150,30); a[-1]=(255,232,150); m=w/2-.5
    for x in range(w):
        if abs(x-m)<=.6: a[:,x]=(40,16,4)
    return a
def spline(p,n):
    p=[Vector(q) for q in p]; p=[2*p[0]-p[1]]+p+[2*p[-1]-p[-2]]; o=[]
    for i in range(n+1):
        t=i/n*(len(p)-3); k=min(int(t),len(p)-4); f=t-k; a,b,c,d=p[k:k+4]; o.append(.5*((2*b)+(c-a)*f+(2*a-5*b+4*c-d)*f*f+(3*b-a-3*c+d)*f**3))
    return o
def frame(d,up=(0,0,1)): y=-Vector(d).normalized(); x=y.cross(Vector(up)).normalized(); z=x.cross(y); return Matrix((x,y,z)).transposed()
NECK_REST=[(0,5.9,5.6),(0,5.3,7.6),(0,3.9,9.3),(0,1.7,9.9),(0,-.2,9.2)]
NECK=9                  # pieces of the neck; each lies in its own space, -Y towards the head
def neck_width(i): return 2.75-1.05*((i+.5)/NECK)
def head():
    o=[]; C=lambda part,m,c,s,R=None,**k:o.append(Cube(part,m,Vector(c)*K,[v*K for v in s],R,**k))
    C('head','scale',(0,-.45,.08),(1.46,1.5,1.12)); C('head','scale',(0,.42,.0),(1.2,.5,.94)); C('head','blue',(0,-.35,.7),(.92,1.5,.2),taper=.7,tz=1); C('head','blue',(0,.2,.86),(.3,1.0,.26),E3(14,0,0),taper=.6)
    C('head','scale',(0,-1.55,-.03),(1.08,1.0,.68),taper=.9); C('head','scale',(0,-2.4,-.1),(.92,1.0,.54),taper=.8,tz=.86); C('head','scale',(0,-2.98,-.12),(.68,.3,.4),plain=True)
    C('head','blue',(0,-1.65,.33),(.5,1.2,.12),taper=.8,tz=1); C('head','blue',(0,-2.48,.19),(.36,.9,.1),E3(5,0,0),taper=.6,tz=1)
    C('head','gold',(0,-1.16,.66),(.4,.4,.2),plain=True); C('head','gem',(0,-1.34,.67),(.2,.12,.2)); C('head','gold',(0,-1.12,.86),(.16,.26,.24),E3(20,0,0),plain=True)
    C('head','dark',(0,-1.75,-.4),(.84,2.2,.06),taper=.74,plain=True); C('jaw','scale',(0,-1.6,-.54),(.88,2.3,.24),taper=.68,tz=.9); C('jaw','belly',(0,-1.45,-.69),(.6,2.0,.08),taper=.7,band='y')
    for y,z,w,h in((-2.5,-.76,.3,.24),(-2.42,-.98,.22,.26),(-2.34,-1.2,.13,.22)): C('jaw','blue',(0,y,z),(w,w,h),plain=True)
    for s in(-1,1):
        C('head','dark',(s*.2,-3.13,-.05),(.12,.05,.08),plain=True); C('head','scale',(s*.27,-2.84,.13),(.2,.36,.12),plain=True); C('head','belly',(s*.33,-2.74,-.42),(.09,.11,.2),plain=True); C('head','gold',(s*.47,-1.95,-.33),(.06,1.7,.07),E3(0,0,s*-4.5),plain=True)
        E=E3(0,s*12,0); C('eye','eye',(s*.64,-1.09,.16),(.24,.32,.2),E); C('lid','blue',(s*.64,-1.09,.16),(.26,.34,.22),E,plain=True); C('head','dark',(s*.625,-1.07,.15),(.25,.3,.3),E,plain=True)
        C('head','blue',(s*.62,-.82,.4),(.4,1.0,.2),E3(6,s*16,s*4)); C('head','gold',(s*.6,-1.3,.34),(.44,.14,.12),E3(0,s*16,s*4),plain=True)
        C('head','blue',(s*.76,-.4,-.2),(.14,1.0,.66),taper=.9); C('head','gold',(s*.8,-.42,-.5),(.12,1.0,.1),plain=True)
        for k,(y,z,l) in enumerate(((.36,.4,1.2),(.4,.06,1.05),(.4,-.28,.85))):               # three fins behind the cheek, all rooted in the skull
            R=E3((16,2,-12)[k],0,-s*34); C('head','fin',(s*(.74+l*.28),y+l*.34,z+(.13,.02,-.08)[k]),(.1,l,.34),R); C('head','gold',(s*(.74+l*.55),y+l*.74,z+(.27,.03,-.17)[k]),(.12,.2,.2),R,plain=True)
        for pts,r0,r1,n in(([(s*.42,.0,.6),(s*.68,.75,.98),(s*1.02,1.5,1.5),(s*1.12,1.95,2.3),(s*1.0,2.0,2.9)],.46,.1,8),([(s*.6,.3,.5),(s*1.02,1.0,.72),(s*1.42,1.5,1.12),(s*1.5,1.6,1.55)],.27,.08,5)):
            q=spline(pts,n)
            for i in range(n): r=r0+(r1-r0)*(i+.5)/n; d=q[i+1]-q[i]; C('head','gold',(q[i]+q[i+1])/2,(r,d.length*1.2,r),frame(d),plain=True)
    return o
def neck():
    o=[]; L=1.32
    for i in range(NECK):
        w=neck_width(i); p=f'neck{i}'; o+= [Cube(p,'scale',(0,0,0),(w,L,w*.9),taper=.95),Cube(p,'belly',(0,-.02,-w*.46),(w*.62,L*1.0,w*.12),band='y'),Cube(p,'blue',(0,0,w*.46),(w*.5,L*.96,w*.12)),Cube(p,'gold',(0,.12,w*.62),(w*.12,L*.5,w*.34),E3(-24,0,0),plain=True)]+[Cube(p,'fin',(t*w*.56,.2,w*.12),(w*.2,L*.62,w*.09),E3(0,0,-t*34),plain=True) for t in(-1,1)]
    return o
def body():
    o=[]; C=lambda m,c,s,R=None,**k:o.append(Cube('body',m,c,s,R,**k)); V=lambda x,y,z:Vector((x,y,z))
    C('scale',(0,6.2,3.3),(4.6,4.2,5.2)); C('belly',(0,4.02,3.1),(2.5,.3,4.6),band='z'); C('scale',(0,5.9,6.1),(3.5,3.2,1.5)); C('gold',(0,5.55,6.72),(3.3,3.3,.34)); C('gold',(0,3.86,6.45),(.9,.3,.8),plain=True); C('gem',(0,3.68,6.45),(.5,.12,.46))
    for s in(-1,1):
        C('scale',(s*1.75,4.35,4.7),(1.2,.7,2.2)); C('scale',(s*2.75,5.0,4.7),(1.9,2.2,2.3)); C('blue',(s*2.85,4.95,5.75),(1.9,2.3,.5),E3(0,s*8,0)); C('gold',(s*2.9,3.78,5.68),(1.8,.12,.18),E3(0,s*8,0),plain=True); a,b=V(s*3.0,4.6,4.5),V(s*3.3,2.2,3.75); C('scale',(a+b)/2,(1.3,(b-a).length*1.1,1.4),frame(b-a)); a,b=V(s*3.25,2.3,3.85),V(s*2.5,.1,4.05); C('scale',(a+b)/2,(1.05,(b-a).length*1.1,1.0),frame(b-a))
        C('gold',(s*3.7,2.9,4.6),(.3,.9,.3),E3(-30,0,0),plain=True); C('blue',(s*2.42,-.2,4.12),(1.3,1.1,.42)); C('scale',(s*2.42,-.25,3.85),(1.4,1.2,.4)); C('gold',(s*2.42,-.72,4.2),(1.34,.1,.12),plain=True)
    return o
# the fingers move in the game; each lies around its knuckle
KNUCKLE=[(s*2.42+(k-1)*.46,-.78,3.98) for s in(-1,1) for k in range(3)]
def fingers(): return [Cube(f'finger{i}',m,c,z,plain=True) for i in range(6) for m,c,z in(('scale',(0,-.2,-.08),(.36,.5,.4)),('scale',(0,-.4,-.43),(.32,.3,.5)),('claw',(0,-.46,-.9),(.2,.2,.5)))]
def seen(c,q):
    """a face that never turns to the viewer needs no picture"""
    n=(q[1]-q[0]).cross(q[3]-q[0]); n=-n.normalized(); return n.y<.8
def atlas(cubes,W=512,pad=1,seed=3):
    """paints and packs every face; returns the picture and per face: cube, corners, uv in pixels"""
    rng=np.random.default_rng(seed); F=[]
    for c in cubes:
        for q,w,h,n in c.faces():
            if not seen(c,q): continue
            w,h=max(1,round(w*DENS)),max(1,round(h*DENS)); im=eye(w,h) if c.mat=='eye' else np.full((h,w,3),(110,190,255.)) if c.mat=='gem' else skin(c,w,h,n,rng); F.append((c,q,im))
    order=sorted(range(len(F)),key=lambda i:-F[i][2].shape[0]); x=y=row=0; at={}
    for i in order:
        h,w=F[i][2].shape[:2]
        if x+w+2*pad>W: x=0; y+=row; row=0
        at[i]=(x+pad,y+pad); x+=w+2*pad; row=max(row,h+2*pad)
    H=(y+row+15)//16*16; P=np.zeros((H,W,3)); out=[]
    for i,(c,q,im) in enumerate(F):
        x,y=at[i]; h,w=im.shape[:2]; P[y-pad:y+h+pad,x-pad:x+w+pad]=np.pad(im,((pad,pad),(pad,pad),(0,0)),'edge'); out.append((c,q,(x,y,w,h)))
    return P.clip(0,255).astype('uint8'),out
# ------------------------------------------------ the stands; their stone and gold come from the tiles of paint.py
def stand(star=False):
    o=[]; C=lambda part,m,c,s,R=None:o.append(Cube(part+('_star' if star else ''),m,c,s,R)); G='scale' if star else 'tile:gold'; Q='blue' if star else 'tile:horn'
    C('base','tile:slab',(0,0,.15),(1.9,1.7,.3)); C('base','tile:stone',(0,0,.4),(1.5,1.35,.22)); C('base','tile:pillar',(0,0,1.05),(1.02,.95,1.1)); C('base',G,(0,-.02,.56),(1.14,1.08,.09)); C('base','tile:slab',(0,0,1.72),(1.5,1.35,.26)); C('base',G,(0,-.02,1.88),(1.36,1.22,.07))
    for a in(-1,1): C('base','blue',(a*.62,-.3,2.02),(.2,.24,.3),E3(0,a*18,0)); C('base','tile:horn',(a*.76,-.3,2.3),(.15,.18,.4),E3(0,a*10,0)); C('base','tile:horn',(a*.76,-.3,2.62),(.1,.12,.3),E3(0,-a*16,0))
    r=.66                       # the frame lies around its own middle: (0, -.3, 3.02) on the stand
    for a,b in((0,1),(0,-1),(1,0),(-1,0)): C('frame',G,(a*r,0,b*r),(.13 if a else 2*r+.13,.2,.13 if b else 2*r+.13))
    for a in(-1,1):
        for b in(-1,1): C('frame',Q,(a*r,-.03,b*r),(.26,.28,.26)); C('frame',Q,(a*(r+.17),0,b*(r+.17)),(.12,.2,.12))
    C('frame','dark',(0,.07,0),(2*r,.04,2*r))
    if star:
        for q,h in((0,.3),(-.3,.18),(.3,.18)): C('frame','gem',(q,0,r+.3+h*.4),(.13,.13,h),E3(0,0,45))
    return o
