"""SALAMANDER, the fire spirit, at two ages. Built from the parts of Veldanava's dragon (tools/veldanava_ui/hall/dragon.py: Cube, frame, spline, the calm painting),
in pixels: X right, -Y front, Z up. The game's files are (x, z, y). Cubes are plain boxes (the game's format knows no taper).
sal.py <folder>: writes geo, skins, glow, fire (fx), faces for both forms and the three levels of detail; prints the numbers."""
import sys,os,json,math,numpy as np; sys.dont_write_bytecode=True; import bpy
H='/home/user/Black-Clover-Tensura-Addon/tools/veldanava_ui/hall'; sys.path[:0]=[os.path.dirname(os.path.abspath(__file__)),H]
import dragon as D
from mathutils import Matrix, Vector
from PIL import Image
hx=D.hx; E3=D.E3; V=lambda *a:Vector(a)
RAMP={'big':{ 'skin':hx('7c260e a94210 d6691a f28b2c fdb053 ffd488'),'gold':hx('4a2406 7d4a0e b87a18 e6ae30 ffd45c fff0a8'),'antler':hx('140608 32100e 6e2e12 b8761c ecb83a ffe58c'),'plate':hx('1c0407 3a080b 610d10 861412 a82216 cc3e1e'),'belly':hx('9a4a18 c98032 e8b058 f7d083 fde4a6 fff2cc'),
  'claw':hx('16060a 2a0a0c 45120f 6b1d14 97331c c4582c'),'horn':hx('3a0a0a 6b1612 a5361a d9682a f5a04a ffd488'),'bone':hx('4a1008 7a1f10 ab3816 cf5a20 e98236 ffae5c'),'web':hx('5a120a 8e2a0e c04c14 e2701e f49836 ffc868'),'fang':hx('8c6a4c c0a27a e4d0a8 f4e8cc fdf6e4 ffffff'),'mouth':hx('1e0406 38080a 5a0f0e 801a14 a62c1c c8462a')},
 'small':{'skin':hx('470b0c 74140f 9c1c12 ba2c16 d2441f e8662e'),'gold':hx('4a2406 7d4a0e b87a18 e6ae30 ffd45c fff0a8'),'antler':hx('140608 32100e 6e2e12 b8761c ecb83a ffe58c'),'plate':hx('16050a 2c070b 4a0b0d 6a1210 8c1f15 b4381e'),'belly':hx('8a3410 bd6420 e2943a f5b75c fdd488 ffebb8'),
  'claw':hx('16060a 2a0a0c 45120f 6b1d14 97331c c4582c'),'horn':hx('3a0a0a 6b1612 a5361a d9682a f5a04a ffd488'),'bone':hx('3a090a 63120e 8e2013 b6351b d95a2a f5894a'),'web':hx('5a120a 8e2a0e c04c14 e2701e f49836 ffc868'),'fang':hx('8c6a4c c0a27a e4d0a8 f4e8cc fdf6e4 ffffff'),'mouth':hx('1e0406 38080a 5a0f0e 801a14 a62c1c c8462a')}}
EY=38          # the eyes sit across the corner of the skull: seen from the front and from the side
EMBER=hx('a82404 dc4604 ff7808 ffa81c ffd650 fff2a8')          # the light in the cracks
def ramp(r,a): a=np.clip(a,0,5); lo=np.floor(a).astype(int); f=(a-lo)[...,None]; return r[lo]*(1-f)+r[np.minimum(lo+1,5)]*f
SW=Matrix(((1,0,0),(0,0,1),(0,1,0)))
class Model:
    def __init__(s,name,form,dens): s.name,s.form,s.dens,s.bones,s.cubes=name,form,dens,[],[]
    def bone(s,n,parent,piv,rot=(0,0,0)): s.bones.append((n,parent,Vector(piv),rot))
    def C(s,part,mat,c,size,R=None,lod=2,tag='',band=None,faces=None,**k):
        q=D.Cube(part,mat,c,size,R,band=band,plain=k.get('plain',False)); q.lv=set(map(int,lod)) if isinstance(lod,str) else set(range(lod+1)); q.tag,q.only,q.k=tag,faces,k; s.cubes.append(q); return q
    def limb(s,part,mat,a,b,w,h,over=1.12,up=(0,0,1),**k):
        a,b=Vector(a),Vector(b); d=b-a; return s.C(part,mat,(a+b)/2,(w,d.length*over,h),D.frame(d,up),**k)
# ------------------------------------------------------------------ painting: one picture and one light picture per face
def scales(a,g,w,h,rng,dens,ember=0.,n=1.):
    """the pebbled hide of the anime: a few many-sided stones with a dark red rim, never touching each other"""
    st=int(11*max(1,dens/2.)); out=[]
    for y in range(2,h-4,st):
        for x in range(2+(y//st%2)*st//2,w-4,st):
            if rng.random()>.62*n: continue
            q=max(1,dens/2.); rw,rh=int(rng.integers(4,8)*q),int(rng.integers(4,6)*q); x0,y0=x+int(rng.integers(0,3)),y+int(rng.integers(0,3))
            if x0+rw+1>=w or y0+rh+1>=h: continue
            hot=rng.random()<ember
            for j in range(rh):
                for i in range(rw):
                    rim=i in(0,rw-1) or j in(0,rh-1); cor=i in(0,rw-1) and j in(0,rh-1)
                    if cor: continue
                    out.append((y0+j,x0+i,'hot' if rim and hot else 'rim' if rim else 'in'))
    for y,x,k in out:
        if k=='in': a[y,x]+=.55
        elif k=='rim': a[y,x]-=1.5
        else: g[y,x]=2.2+rng.random()*1.2
def cracks(a,g,w,h,rng,n):
    """the fire inside shows: thin cracks that run in from the edge, hot where they begin, dark-rimmed"""
    for _ in range(n):
        x,y=[(0,rng.integers(h//4,h)),(w-1,rng.integers(h//4,h)),(rng.integers(0,w),h-1)][rng.integers(0,3)]; dx=1 if x==0 else -1 if x==w-1 else rng.choice((-1,1)); up=x not in(0,w-1); L=int(rng.integers(7,16)*max(1,min(w,h)/26)); x,y=int(x),int(y)
        for k in range(L):
            if not(0<=x<w and 0<=y<h): break
            g[y,x]=3.4-3.*k/L; 
            if y+1<h and g[y+1,x]<0: a[y+1,x]-=1.3
            if k%5==4 and k<L*.6: 
                for q in range(1,4):
                    if 0<=y+q<h and 0<=x+dx*q//2<w: g[y+q,x+dx*(q//2)]=2.2-q*.6
            r=rng.random()
            if up: y-=1; x+=int(rng.integers(-1,2))
            elif r<.62: x+=dx
            else: x+=dx; y+=-1 if r<.85 else 1
def paint(c,w,h,side,m,rng):
    """rgba and light (rgb) of one face"""
    if c.mat=='heart': im=flameskin(w,h,True,rng); on=im[...,3]>70; im[...,3]=on*255; return im,im[...,:3]*on[...,None]*.9
    if c.mat=='web': return c.k['paint'](w,h)
    if c.mat=='eye': return eye('calm',w,h,side,c.k.get('sx',1))
    if c.mat=='teeth': return teeth(w,h,c.k.get('up',True))
    r=RAMP[m.form][c.mat]; a=np.full((h,w),3.); g=np.zeros((h,w))-1
    if h>2: a[0]+=1; a[-1]-=1.1
    if w>3: a[:,0]-=.4; a[:,-1]-=.4
    if side in('front','back','left','right') and h>8: a-=np.linspace(0,.55,h)[:,None]      # darker towards the ground
    if side=='under': a-=.9
    if side=='top': a+=.25
    if c.band and side in(('top','under','left','right') if c.band=='y' else ('front','back','left','right')):
        ax=np.arange(w)[None,:] if side in('left','right') and c.band=='y' else np.arange(h)[:,None]; P=max(6,round(5*m.dens)); a=a+np.where(ax%P==P-1,-1.7,np.where(ax%P==0,.8,0))
        if c.tag=='hot' and side in('front','under','top'):                         # the grooves of the belly glow, brightest in the middle
            q=np.abs(np.linspace(-1,1,w)); gl=np.clip(3.9-q*3.6,-1,5); 
            for y in range(P-1,h,P): g[y]=gl+rng.random(w)*.7; g[y-1]=np.where(q<.34,.9-q,-1)
    elif c.mat=='skin' and w>=9 and h>=7:
        if m.form=='small':                                                                 # the young one wears rows of small scales
            for y in range(4,h-2,5):
                for x in range((y//5%2)*4,w-3,8): a[y,x+1:x+5]-=.5; a[y-1,x]-=.4; a[y-1,min(w-1,x+5)]-=.4; a[y-1,x+1:x+5]+=.3
        else:
            for y in range(4,h-2,5):
                for x in range(1+(y//5%2)*4,w-3,8): a[y,x+1:x+4]-=.3; a[y-1,x]-=.25; a[y-1,min(w-1,x+4)]-=.25
        if not(c.tag=='nose' and side=='front'): scales(a,g,w,h,rng,m.dens,0,c.k.get('n',1.))
        if c.k.get('ember') and side!='under': cracks(a,g,w,h,rng,c.k['ember'])
    elif c.mat=='plate' and w>=8 and h>=6 and not c.plain:
        st=6
        for y in range(3,h-2,st):                                                          # overlapping rows
            for x in range((y//st%2)*4,w,8): a[y,x:x+7]-=.7; a[min(y+1,h-1),x:x+7]+=.45
    elif c.mat in('horn','antler'): 
        t=np.linspace(*c.k.get('ht',(2,3)),h if h>=w else w); a=a-3+(t[:,None] if h>=w else t[None,:]); a=a+np.where((np.arange(h)[:,None] if h>=w else np.arange(w)[None,:])%5==4,-.7,0)
    elif c.mat=='bone' and max(w,h)>10: a=a+np.where((np.arange(h)[:,None] if h>=w else np.arange(w)[None,:])%9==8,-.8,0)
    if c.tag=='cheek' and side in('left','right'):                                           # the dark flame mark behind the eye
        front=side=='left'; X=np.arange(w) if not front else np.arange(w)[::-1]       # X grows to the back
        X=X/w; Y=np.arange(h)/h
        for y in range(h):
            for x in range(w):
                u=X[x]; v=Y[y]; e=.30+.05*math.sin(u*23)
                if .3<u<.96 and abs(v-e-.05*math.sin(u*9))<.15*(1-(u-.3)/.66)+.02*math.sin(u*31+1): a[y,x]=.35 if rng.random()<.85 else .8
    if c.tag=='nose' and side=='front':
        y0=max(1,h//4); q=max(2,round(w*.16)); hh=max(2,h//4)
        for x0 in(round(w*.14),w-round(w*.14)-q): a[y0:y0+hh,x0:x0+q]=0; g[y0+hh-1,x0:x0+q]=1.
    if c.tag=='ash' and side in('top','front','left','right'): a-=np.linspace(0,2.2,h)[:,None]
    a+=(rng.random((h,w))<.03)*-.45
    rgb=ramp(r,a)
    if c.k.get('trim') and side!='under' and min(w,h)>5:                                     # a gold band along the edges of the great plates, with a dark seam inside
        t=max(1,round(m.dens*(1.3 if m.form=='big' else .5))); yy,xx=np.mgrid[0:h,0:w]; e=np.minimum(np.minimum(xx,w-1-xx) if side in('top','front') else 99,h-1-yy); gd=ramp(RAMP[m.form]['gold'],3.4-e*(1.2/t)+(rng.random((h,w))<.06)*-.8); rgb[e<t]=gd[e<t]; rgb[e==t]*=.45
    L=np.zeros((h,w,3)); on=g>0; lit=ramp(EMBER,np.clip(g,0,5)); rgb[on]=lit[on]; L[on]=lit[on]
    return np.dstack([rgb,np.full((h,w),255.)]),L
def eye(mood,w,h,side,sx=1):
    """a yellow slit eye with a light of its own"""
    a=np.zeros((h,w,3)); y=np.linspace(0,1,h)[:,None]; a[:]=(255,198,36); a+=(y-.5)[...,None]*np.array((0,70,60)); a[0]=(236,120,20); m=(w-1)/2-sx*w*.12
    for x in range(w):                                  # an iris that burns: orange round the slit, gold at the rim
        for j in range(h):
            q=math.hypot((x-m)/(w*.36),(j-(h-1)*.52)/(h*.46)); a[j,x]=a[j,x]*(1-max(0,1-q)*.8)+np.array((255,96,10))*max(0,1-q)*.8
    if w>8: a[:,0 if sx>0 else -1]=(214,96,16); a[-1]=(255,214,120)
    m=m; sl=max(.55,w*.1)*{'alert':.6,'sleepy':1.2}.get(mood,1)
    for x in range(w):
        for j in range(h):
            if abs(x-m)<=(sl*(1.35-1.7*abs(j/(h-1 or 1)-.5)))+.01: a[j,x]=(46,10,4)
    if w>5 and h>5: a[1:1+max(1,h//4),max(0,int(m-sl-2)):max(0,int(m-sl-2))+max(1,w//5)]=(255,255,236); a[-3:-1,int(m+sl+1.5):int(m+sl+1.5)+max(1,w//9)]=(255,236,170)
    L=a.copy(); lid=np.zeros((h,w),bool); X=np.linspace(0,1,w)[None,:]; inner=X if (sx>0)==(side!='front') else 1-X
    inner=np.repeat(1-X if sx>0 else X,h,0)                                         # 1 = towards the nose
    Y=np.repeat(y,w,1)
    if mood=='angry': lid=Y<.12+.42*inner
    elif mood=='sleepy': lid=(Y<.62)|(Y>.9)
    elif mood=='smug': lid=(Y<.4)|(Y>.86-.25*(1-inner))
    elif mood=='roaring': lid=Y<.05+.3*inner
    a[lid]=(98,18,12); L[lid]=0; 
    if lid.any():
        e=lid&~np.roll(lid,-1,0); a[e]=(44,8,8)
    return np.dstack([a,np.full((h,w),255.)]),L
def teeth(w,h,up):
    a=np.zeros((h,w,4)); P=6 if w>30 else 5; rng=np.random.default_rng(w)
    for x0 in range(0,w-2,P):
        l=h*(1. if (x0//P)%3==0 else .72)
        for x in range(P-1):
            d=abs(x-(P-2)/2)/((P-1)/2); n=int(round(l*(1-d*.75)))
            for k in range(n):
                yy=k if up else h-1-k
                if x0+x<w: a[yy,x0+x]=(*(np.array((255,246,222))*(1-.35*(k<2)-.12*(x>P/2))),255)
    return a,np.zeros((h,w,3))
def web(P,scal,m,veins,edge=True,seed=1):
    """a membrane: polygon P (3 corners, in the card's own pixels, origin top left); the side P1-P2 is the free edge: scalloped and burning"""
    A,B,Cc=[np.array(p,float) for p in P]
    def f(w,h):
        rng=np.random.default_rng(seed); r=RAMP[m.form]['web']; yy,xx=np.mgrid[0:h,0:w]; p=np.dstack([xx+.5,yy+.5]).astype(float)/m.dens
        T=np.linalg.inv(np.array([B-A,Cc-A]).T); q=(p-A)@T.T; s,t=q[...,0],q[...,1]; d=s+t; f_=np.where(d>1e-6,t/np.maximum(d,1e-6),0)
        lim=1-(scal*4*f_*(1-f_) if edge else 0); e=(lim-d)*np.linalg.norm((B+Cc)/2-A); ins=(s>=-.006)&(t>=-.006)&(d<=lim)
        v=2.5+np.clip(d,0,1)*1.5+.35*np.cos((f_-.5)*math.pi*2)
        for k in veins: v=np.where(np.abs(f_-k)*d*np.linalg.norm(Cc-B)<.8,v-.8,v)
        v+=(rng.random((h,w))<.05)*-.35; v=np.round(v*2)/2; rgb=ramp(r,v); g=np.zeros((h,w))-1
        if edge:
            z=3 if m.form=='big' else 2; n=rng.random((h//z+1,w//z+1)).repeat(z,0).repeat(z,1)[:h,:w]; W=4.2 if m.form=='big' else 1.35; k=(W*(.55+.9*n)-e)/W; g=np.where(k>0,.5+k*3.3,-1)
        L=np.zeros((h,w,3)); on=(g>0)&ins; lit=ramp(EMBER,np.clip(g,0,5)); rgb[on]=lit[on]; L[on]=lit[on]
        al=np.where(ins,255.,0); return np.dstack([rgb,al]),L
    return f
FIRE=hx('6a0a00 b01e00 e64000 ff6e00 ffae10 fff0a0')
def flameskin(w,h,hot,rng):
    """fire has no outline: tongues of different height, a white-gold root, orange, then red that thins out to nothing"""
    st=max(1,round(w/7)); n=(w+st-1)//st; x=np.linspace(-1,1,n); t=.5+.5*np.sqrt(np.clip(1-x**2,0,1)); t*=.62+.38*rng.random(n); t[np.argmax(1-abs(x-(rng.random()-.5)*.8))]=1.; top=np.repeat(t,st)[:w]
    y=1-(np.arange(h)[:,None]+.5)/h; f=y/top[None,:]; ins=(f<=1)&~((f<.16)&(np.abs(np.repeat(x,st)[:w])>.7)[None,:]); k=rng.random((h//st+1,w//st+1)).repeat(st,0).repeat(st,1)[:h,:w]; v=(5.6-np.abs(np.repeat(x,st)[:w])[None,:]*2.1 if hot else 3.2)-f*(3.8 if hot else 2.6)+(k-.5)*.9; c=ramp(FIRE,np.round(v*2)/2)
    al=ins*np.clip(1.15-f*.85,0,1) if hot else ins*(f>=.26)*(k*.4+f<1.2)*(np.abs(np.repeat(x,st)[:w])[None,:]+f>.5); return np.dstack([c,al*255])
# ------------------------------------------------------------------ wings: the same for both ages
def wing(m,s,S,E,W,T,B,rot,wd,parent,cupw,lodfinger=1):
    """s: side; S shoulder, E elbow, W wrist, T four finger tips, B where the skin meets the body; all for the left wing, laid flat"""
    N='L' if s>0 else 'R'; X=lambda p:V(s*p[0],p[1],p[2]); S,E,W,B=X(S),X(E),X(W),X(B); T=[X(t) for t in T]; a,b,c=rot
    m.bone('wing_'+N,parent,S,(a,s*b,s*c)); m.bone('wingout_'+N,'wing_'+N,E); 
    for k in range(4): m.bone(f'wf{k+1}_{N}','wingout_'+N,W)
    m.limb('wing_'+N,'skin',S,E,wd*1.25,wd*1.2,1.08,n=.8,lod='01'); m.limb('wingout_'+N,'skin',E,W,wd,wd*.95,1.08,n=.7,lod='01'); m.limb('wing_'+N,'skin',S,E,wd,wd,1,lod='2',faces=('top','front','under')); m.limb('wingout_'+N,'bone',E,W,wd*.9,wd*.9,1,lod='2',faces=('top','front','under')); m.C('wingout_'+N,'plate',E,(wd*1.5,wd*1.5,wd*1.5),E3(0,0,s*35),lod=0,plain=True)
    m.C('wingout_'+N,'horn',W+V(s*wd*.3,-wd*1.25,wd*.2),(wd*.42,wd*2.1,wd*.42),E3(12,0,-s*24),lod=0,ht=(3.6,1.6),faces=('top','left','right','under','front'))
    for k,t in enumerate(T):
        p=f'wf{k+1}_{N}'; d=t-W; side=d.cross(V(0,0,1)).normalized()*(-s); bend=W+d*.52-side*d.length*.045*(1 if k<3 else .4)
        m.limb(p,'bone',W,bend,wd*.52,wd*.52,1.04,lod='0',faces=('top','left','right','under')); m.limb(p,'bone',bend,t,wd*.36,wd*.36,1.02,lod='0',faces=('top','left','right','under'))
        m.limb(p,'bone',W,t,wd*.42,wd*.42,1,lod='1',faces=('top','under'))   # one straight finger at middle distance
    tri=[(f'wf{k+1}_{N}',W,T[k],T[k+1],.2,(.35,.68),1) for k in range(3)]+[(f'wf4_{N}',W,T[3],E,0,(.5,),0),(f'wingout_{N}',E,B,T[3],.17,(.3,.65),1),(f'wing_{N}',S,E+V(0,0,-wd*.05),B.lerp(T[3],.2).lerp(E,.17)+V(0,0,-wd*.05),0,(.5,),0)]   # the last one reaches under its neighbour, so that a folding wing shows no slit
    for i,(p,A,Q,R,sc,ve,ed) in enumerate(tri):
        u=((Q+R)/2-A).normalized(); n=(Q-A).cross(R-A).normalized(); v=n.cross(u); L=[(0.,0.)]+[((z-A).dot(u),(z-A).dot(v)) for z in(Q,R)]
        x0,x1=min(z[0] for z in L),max(z[0] for z in L); y0,y1=min(z[1] for z in L),max(z[1] for z in L); c=A+u*(x0+x1)/2+v*(y0+y1)/2
        R3=Matrix((u,v,u.cross(v))).transposed(); P=[(z[0]-x0,y1-z[1]) for z in L]            # picture: right = u, up = v
        m.C(p,'web',c,(x1-x0,y1-y0,0),R3,faces=('top',),paint=web(P,sc,m,ve,bool(ed),seed=i+7),tag='webedge' if ed else '')
UPR=lambda rot,s:(SW@(Matrix.Rotation(math.radians(s*rot[2]),3,'Z')@Matrix.Rotation(math.radians(s*rot[1]),3,'Y')@Matrix.Rotation(math.radians(rot[0]),3,'X'))@SW).transposed()   # undoes the wing's rest turn: fire rises
def flame(m,n,parent,at,size,lean=(0,0,0),lod=1,big=True):
    """a tongue of fire: a low wide shell, a hot heart in it, a tip that breaks off to one side; each on a bone that licks"""
    at=Vector(at); a=size; R=E3(*lean) if isinstance(lean,tuple) else lean; m.bone('fl_'+n,parent,at); m.bone('flt_'+n,'fl_'+n,at+R@V(0,0,a*.75))
    F4=('front','back','left','right'); q=lambda p,mat,c,s,hot,l:m.C(p,mat,at+R@Vector(c),s,R,lod=l,faces=F4,hot=hot)
    q('fl_'+n,'fire',(0,0,a*.55),(a*.84,a*.84,a*1.2),0,lod); q('fl_'+n,'heart',(0,0,a*.42),(a*.5,a*.5,a*.9),1,min(lod,1))
    if big: q('flt_'+n,'fire',(a*.12,a*.1,a*1.2),(a*.42,a*.42,a*.9),0,lod)
# ------------------------------------------------------------------ the old one
#BIG#
#SMALL#
# ------------------------------------------------------------------ files
FN={'front':'north','back':'south','right':'west','left':'east','top':'up','under':'down'}; SW=Matrix(((1,0,0),(0,0,1),(0,1,0)))
def euler(R): R=SW@R@SW; return [math.degrees(a) for a in(math.atan2(R[2][1],R[2][2]),math.asin(max(-1,min(1,-R[2][0]))),math.atan2(R[1][0],R[0][0]))]
def inside(p,c): q=c.R.transposed()@(p-c.c); return all(abs(q[i])<=c.s[i]/2-.02 for i in range(3))
def hidden(pts,me,pool):
    P=[pts[0].lerp(pts[1],a).lerp(pts[3].lerp(pts[2],a),b) for a in(.04,.35,.65,.96) for b in(.04,.35,.65,.96)]; O=[c for c in pool if c is not me and min(c.s)>0]; return all(any(inside(p,c) for c in O) for p in P)
RIGID={'fore':'arm','hand':'fore','shin':'leg','foot':'shin'}
def fam(c):
    p=c.part; return 'tail' if p[0]=='t' and p[1].isdigit() or p=='tail_tip' else 'neck' if p[:4] in('neck','ches','body') else p.split('_')[0][:4]+p[-1:] if p[-2:] in('_L','_R') else p
def build(m,lod,out,fx=False,seed=5):
    """one level of detail (or the light-only model): packs the faces, writes geo + skin"""
    rng=np.random.default_rng(seed); dens=m.dens*(1,.6,.35)[lod]; F=[]; pool=[c for c in m.cubes if c.mat not in('fire','heart','web','teeth')]
    if fx: use=[c for c in m.cubes if c.mat=='fire']; pool=[c for c in pool if 0 in c.lv]
    else: use=[c for c in m.cubes if c.mat!='fire' and lod in c.lv]
    keep=[]; md,m.dens=m.dens,dens
    for c in use:
        for q,w,h,n in c.faces():
            if c.only and n not in c.only: continue
            if not c.only and min(c.s)>0 and c.mat!='heart' and hidden(q,c,[k for k in pool if lod in k.lv and fam(k)==fam(c)] if c.mat not in('fire','heart') else []): continue
            W,Hh=max(1,round(w*dens)),max(1,round(h*dens))
            if fx: 
                if c.k.get('throat'): v=np.full((Hh,W),2.4)+rng.random((Hh,W))*.7; v-=np.abs(np.linspace(-1,1,W))[None,:]*1.6; r=ramp(EMBER,v); A=np.clip(1.1-np.abs(np.linspace(-1,1,W))[None,:]**2*.8,0,1).repeat(Hh,0) if n in('under','front') else np.linspace(.75,.1,Hh)[:,None].repeat(W,1); im,L=np.dstack([r*np.array((1,.72,.3)),A*255]),None
                else: im,L=flameskin(W,Hh,c.k['hot'],rng),None
            else: im,L=paint(c,W,Hh,n,m,rng)
            keep.append((c,q,n,im,L))
    name=m.name+(('','_lod1','_lod2')[lod] if not fx else '_fx')
    if fx:                                                           # what else gives light: eyes, the furnace of the mouth, the glowing grooves, the burning edge of the wings
        _,(P0,G0),F0=m.base
        for c,q,n,(x,y,w,h) in F0:
            if c.mat=='eye' or (c.k.get('ember') and n=='front' and G0[y:y+h,x:x+w].any()) or (c.tag in('hot','webedge') and G0[y:y+h,x:x+w].sum()>400*(1 if c.tag=='hot' else 1) and n in('front','under','top')): L=G0[y:y+h,x:x+w]; keep.append((c,q,n,np.dstack([L*(.5 if c.mat=='eye' else .7),(L.sum(2)>0)*255.]),None))
        p,c,s=m.mouth; k=D.Cube(p,'fire',c,s); k.k={}; k.tag='mouth'; q=[f for f in k.faces() if f[3]=='front'][0][0]; q=[v+V(0,s[1]*.18,0) for v in q]; W,Hh=round(s[0]*dens),round(s[2]*dens); yy,xx=np.mgrid[-1:1:Hh*1j,-1:1:W*1j]; v=4.6-3.6*np.sqrt(xx**2+yy**2); keep.append((k,q,'front',np.dstack([ramp(EMBER,v)*.9,np.clip(v/2.2,0,1)*255]),None)); k.front=q
    W=1024 if m.form=='big' else 512; W={0:W,1:W//2,2:W//4}[lod] if not fx else W//2
    while True:
        order=sorted(range(len(keep)),key=lambda i:(-keep[i][3].shape[0],-keep[i][3].shape[1])); x=y=row=0; at={}
        for i in order:
            hh,ww=keep[i][3].shape[:2]
            if x+ww+2>W: x=0; y+=row; row=0
            at[i]=(x+1,y+1); x+=ww+2; row=max(row,hh+2)
        Hh=y+row
        if Hh<=W: break
        W*=2
    P=np.zeros((W,W,4)); G=np.zeros((W,W,3)); out_f=[]
    for i,(c,q,n,im,L) in enumerate(keep):
        x,y=at[i]; h,w=im.shape[:2]; P[y-1:y+h+1,x-1:x+w+1]=np.pad(im,((1,1),(1,1),(0,0)),'edge'); out_f.append((c,q,n,(x,y,w,h)))
        if L is not None: G[y-1:y+h+1,x-1:x+w+1]=np.pad(L,((1,1),(1,1),(0,0)),'edge')
    m.dens=md
    cubes={}; T=Matrix.Identity(3)
    for c,q,n,(x,y,w,h) in out_f:
        if id(c) not in cubes:
            if c.tag=='mouth': b=sorted((min(p[i] for p in q),max(p[i] for p in q)) for i in range(0)) ; o=[min(p.x for p in q),min(p.z for p in q),q[0].y]; e=dict(origin=[round(v,3) for v in o],size=[round(max(p.x for p in q)-o[0],3),round(max(p.z for p in q)-o[1],3),0],uv={})
            else:
                e=dict(origin=[round(c.c[i]-c.s[i]/2,3) for i in(0,2,1)],size=[round(c.s[i],3) for i in(0,2,1)],uv={})
                r=euler(c.R)
                if max(map(abs,r))>.01: e['pivot']=[round(c.c[i],3) for i in(0,2,1)]; e['rotation']=[round(a,3) for a in r]
            cubes[id(c)]=(c.part,e)
        cubes[id(c)][1]['uv'][FN[n]]=dict(uv=[x,y+h],uv_size=[w,-h]) if n=='under' else dict(uv=[x,y],uv_size=[w,h])
    bones=[]; used=set()
    for p,_ in cubes.values():
        while p: used.add(p); p=next(b[1] for b in m.bones if b[0]==p)
    for n,par,pv,rot in m.bones:
        if n not in used: continue
        b=dict(name=n); 
        if par: b['parent']=par
        b['pivot']=[round(pv[i],3) for i in(0,2,1)]
        if any(rot): b['rotation']=list(rot)
        k=[e for p,e in cubes.values() if p==n]
        if k: b['cubes']=k
        bones.append(b)
    json.dump({'format_version':'1.12.0','minecraft:geometry':[{'description':{'identifier':'geometry.'+name,'texture_width':W,'texture_height':W,'visible_bounds_width':14,'visible_bounds_height':10,'visible_bounds_offset':[0,2,0]},'bones':bones}]},open(f'{out}/{name}.geo.json','w'),separators=(',',':'))
    save(P,G,f'{out}/{name}',not fx)
    if lod==0 and not fx: m.base=(name,(P,G),out_f); m.W=W
    return name,len(cubes),len(keep),W,round(Hh/W,2),len(bones)
def save(P,G,p,glow):
    Image.fromarray(P.clip(0,255).astype('uint8')).save(p+'.png')
    if glow: Image.fromarray(np.dstack([G,(G.sum(2)>0)*255]).clip(0,255).astype('uint8')).save(p+'_glow.png')
def faces(m,out):
    n=[]
    for mood in('alert','angry','sleepy','smug','roaring'):
        x=1; W=64 if m.form=='small' else 64; P=np.zeros((W,W,4)); G=np.zeros((W,W,3)); cs={}; y=1; k=0
        for c in m.cubes:
            if c.mat!='eye': continue
            e=dict(origin=[round(c.c[i]-c.s[i]/2-.12*m.dens**-.5,3) for i in(0,2,1)],size=[round(c.s[i]+.24*m.dens**-.5,3) for i in(0,2,1)],uv={},pivot=[round(c.c[i],3) for i in(0,2,1)],rotation=[round(a,3) for a in euler(c.R)])
            for _,w,h,s in c.faces():
                if s not in c.only: continue
                w,h=round(w*m.dens),round(h*m.dens); im,L=eye(mood,w,h,s,c.k['sx'])
                if x+w+1>W: x=1; y+=24
                P[y:y+h,x:x+w]=im; G[y:y+h,x:x+w]=L; e['uv'][FN[s]]=dict(uv=[x,y],uv_size=[w,h]); x+=w+2; k+=1
            cs.setdefault('head',[]).append(e)
        chain=[]; b='head'
        while b: q=next(z for z in m.bones if z[0]==b); chain.insert(0,q); b=q[1]
        B=[dict(name=a,**({'parent':p} if p else {}),pivot=[pv[0],pv[2],pv[1]],**({'rotation':list(r)} if any(r) else {}),**({'cubes':cs['head']} if a=='head' else {})) for a,p,pv,r in chain]
        nm=f'{m.name}_fx_face_{mood}'; json.dump({'format_version':'1.12.0','minecraft:geometry':[{'description':{'identifier':'geometry.'+nm,'texture_width':W,'texture_height':W},'bones':B}]},open(f'{out}/{nm}.geo.json','w')); save(P,G,f'{out}/{nm}',True); n.append(k)
    return max(n)
if __name__=='__main__':
    out=sys.argv[1]
    for m in(big(),small()):
        for l in(0,1,2): print(*build(m,l,out))
        print(*build(m,0,out,True)); print('face plates',faces(m,out))
