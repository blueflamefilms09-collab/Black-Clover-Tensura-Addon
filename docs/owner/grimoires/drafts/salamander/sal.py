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
def big():
    m=Model('firecast_dragon','big',1.5); C,B,limb=m.C,m.bone,m.limb; SK=('top','left','right','under'); ALL=('front','back','left','right')
    B('root',None,(0,0,0)); B('body','root',(0,8,0)); B('chest','body',(0,2,26))
    nk=D.spline([(0,1,53),(0,10,76),(0,6,100),(0,-12,117),(0,-39,122)],8)
    for i in range(4): B(f'neck{i+1}','chest' if i==0 else f'neck{i}',nk[i*2])
    h=Vector((0,-39,122)); K=1.16; B('head','neck4',h,(-7,0,0)); B('jaw','head',h+K*V(0,-7,-6),(-6,0,0))
    # torso: hips, waist, a heavy chest
    C('body','skin',(0,11,-3),(36,32,27)); C('body','skin',(0,4,17),(40,32,20),n=.8,lod=1); C('chest','skin',(0,-3,37),(56,40,30),ember=3); C('chest','skin',(0,0,55),(42,30,10),lod=1)
    C('body','belly',(0,-6.2,-9),(20,5,12),band='z',tag='hot',lod=0); C('body','belly',(0,-9.4,3.5),(25,8,13),band='z',tag='hot',lod=1); C('body','belly',(0,-14.5,16.5),(29,7,14),band='z',tag='hot',lod=1); C('chest','belly',(0,-24.4,37),(14,6,30),band='z',tag='hot'); C('chest','belly',(0,-17.6,56),(20,8,10),band='z',tag='hot',lod=1)
    for s in(-1,1): C('chest','skin',(s*16.8,-24.6,42),(19.4,7,19),lod=1,n=.7,ember=1,faces=('front','top','under','left','right')); C('chest','skin',(s*14.6,-22.6,28.6),(15,5,8),lod=0,n=.3,faces=('front','under','left','right'))
    # neck
    for lv,N_ in(('0',8),('1',4),('2',2)):
        g=8//N_
        for i in range(N_):
            a,b=nk[i*g],nk[i*g+g]; f=(i+.5)/N_; w=32-13*f; p=f'neck{i*g//2+1}'; R=D.frame(b-a,(0,1,.35)); c=(a+b)/2; L=(b-a).length; up=R@V(0,0,1)
            C(p,'skin',c,(w,L*1.24,w*.92),R,lod=lv,n=.9); C(p,'belly',c-up*w*.47,(w*.62,L*1.12,w*.14),R,lod=lv,band='y',tag='hot',faces=('under','left','right') if lv=='0' else ('under',))
            if lv!='2': C(p,'plate',c+up*(w*.46+1),(w*.52,L*1.06,3.4),R,lod=lv,plain=True,faces=('top','left','right')); C(p,'plate',c+up*(w*.5+6)-R@V(0,0,0),(3.8,9,14-6*f),R@E3(-32,0,0),lod=lv,plain=True,faces=('top','left','right','back')) if i%2==1 or i==0 and lv=='0' else 0
    # head
    def Hd(mat,c,z,R=None,part='head',**k): return C(part,mat,h+K*Vector(c),[K*v for v in z],R,**k)
    Hd('skin',(0,-7.5,3),(26.5,25,20),tag='cheek'); Hd('skin',(0,-26.5,.2),(18.6,17,12.6),n=.9,lod=1); Hd('skin',(0,-38.8,-.8),(16.6,11,11),tag='nose',n=.6,lod=1); Hd('skin',(0,-31,-.4),(17.6,27,11.6),tag='nose',lod='2')
    Hd('plate',(0,-9,14),(15,24,4),lod=1,trim=1); Hd('plate',(0,-24,7.6),(10,16,3.6),lod=0); Hd('plate',(0,-36.5,5.9),(7,12,2.6),lod=0,plain=True); Hd('mouth',(0,-26,-6.7),(15,34,1.6),lod=0,plain=True,faces=('under','left','right','front'))
    for s in(-1,1):
        o='right' if s>0 else 'left'
        Hd('eye',(s*12.2,-18.9,4.6),(8.6,4.6,7),E3(0,0,s*EY),lod=2,sx=s,faces=('front',)); Hd('plate',(s*11.7,-18.3,4.6),(9.8,4.6,8.2),E3(0,0,s*EY),lod=0,plain=True,faces=('front','left','right','under')); Hd('plate',(s*11.4,-16.8,10.8),(10.4,18.6,4.6),E3(15,-s*15,s*9),lod=1,trim=1)
        for k,(y,z,l,rx) in enumerate(((3,10,23,22),(5,3,20,3),(4,-5,16,-14))):                       # webbed fins behind the cheek
            R=E3(rx,0,-s*34); d=R@V(0,1,0); Hd('horn',V(s*11.6,y,z)+d*(l*.5),(2.6,l,8.4-k),R,lod=1 if k<1 else 0,ht=(1.4,3.6),faces=SK if k else SK+('back',))
        q=D.spline([(s*7.6,-1,12),(s*12,12,21),(s*20,28,32),(s*22,40,48),(s*17,45,64)],4)                                    # horns, swept back
        for i in range(4): r=10-2.*i; m.limb('head','antler',h+K*q[i],h+K*q[i+1],r*K,r*K,1.14,lod='0',ht=(.4+i*1.1,1.6+i*1.1),faces=SK+(('front',) if i==3 else ()))
        for i in range(2): r=7.6-2.6*i; m.limb('head','antler',h+K*q[i*2],h+K*q[i*2+2],r*K,r*K,1.1,lod='1',ht=(.6+i*2.2,2.6+i*2.2),faces=SK)
        t1,t2=V(s*30,31,40),V(s*33,34,53); m.limb('head','antler',h+K*q[2],h+K*t1,5.8*K,5.8*K,1.14,lod='0',ht=(2.2,3.4),faces=SK); m.limb('head','antler',h+K*t1,h+K*t2,3.8*K,3.8*K,1.1,lod='0',ht=(3.4,4.8),faces=SK+('front',)); m.limb('head','antler',h+K*q[2],h+K*t2,3.8*K,3.8*K,1.,lod='1',ht=(2.4,4.8),faces=SK)
        m.limb('head','gold',h+K*q[0].lerp(q[1],.62),h+K*q[0].lerp(q[1],.86),11.6*K,11.6*K,1.,lod='0',plain=True,faces=SK+('front',))
        for y,z,l in((-41.4,-8.8,7.4),(-34,-8.2,4.6),(-27,-8.2,6),(-20.5,-8,4.4)): Hd('fang',(s*(7.4 if y<-35 else 8.4),y,z-l*.25+.4),(2.2,2.6,l),lod=0,plain=True,faces=ALL if y<-40 else ('front',o,'back'))
        Hd('teeth',(s*6.7,-25,-5.4),(0,32,4.8),part='jaw',lod=0,up=False,faces=('right',))
    Hd('skin',(0,-24.5,-10.6),(15.4,34,5.4),part='jaw',n=.6); Hd('skin',(0,-41.6,-10),(11.6,4,6),part='jaw',lod=0,plain=True); Hd('belly',(0,-23,-13.7),(11,30,1.6),part='jaw',lod=0,band='y',tag='hot',faces=('under','left','right','front')); Hd('mouth',(0,-24,-7.3),(8,26,1.6),part='jaw',lod=0,plain=True,faces=('top','front'))
    for y,z,w,l in((-37.5,-15.6,5,5),(-35.5,-19.6,3.2,5)): Hd('plate',(0,y,z),(w,w,l),part='jaw',lod=0,plain=True,faces=ALL)
    Hd('teeth',(0,-42.4,-5.2),(11.4,0,4.2),part='jaw',lod=0,up=False,faces=('front',))
    # back: spikes and plates
    for p,y,z,l,rx in(('body',29,2,15,-48),('body',21,20,18,-40),('chest',18,38,20,-34),('chest',13,56,19,-26)): C(p,'plate',(0,y,z),(5,8.5,l),E3(rx,0,0),lod=1 if y==18 else 0,plain=True,faces=('top','left','right','back'))
    for s in(-1,1):
        N='L' if s>0 else 'R'; o='right' if s>0 else 'left'; a,e,w=V(s*32,-3,46),V(s*41,-7,20),V(s*33,-31,8); B('arm_'+N,'chest',a); B('fore_'+N,'arm_'+N,e); B('hand_'+N,'fore_'+N,w)
        C('arm_'+N,'skin',(s*33.5,-3,45),(21,24,22),n=.8,lod=1,ember=1); limb('arm_'+N,'skin',a+V(s*2,0,-6),e,15,16,1.1,(0,1,0),n=.8,lod=1); limb('arm_'+N,'skin',a,e,20,22,1.2,(0,1,0),lod='2',faces=SK); C('arm_'+N,'plate',(s*35,-3,57),(24,27,4.8),E3(0,s*13,0),lod=1,trim=1,faces=('front','top','left','right')); C('arm_'+N,'plate',(s*45,-3,48.5),(4,20,13),E3(0,s*8,0),lod=0,trim=1,faces=(o,'under','front','back'))
        limb('fore_'+N,'skin',e+V(0,3,1),w,14,14,1.08,n=.8,lod=1); limb('fore_'+N,'skin',e+V(0,3,1),w+V(0,-9,-2),14,13,1.,lod='2',faces=SK); limb('fore_'+N,'plate',e+V(s*2,1,8.5),w+V(s*2,3,7.5),9,3.4,.92,lod=0,trim=1,faces=('top','left','right','front'))
        C('hand_'+N,'skin',w+V(0,-6,-1.5),(14.5,12,7.6),lod=0,plain=True,faces=('top','under','left','right')); C('hand_'+N,'skin',w+V(0,-9,-1.5),(14.5,17,7),lod='1',plain=True,faces=('top','front','left','right','under'))
        for k in range(3): x=w.x+(k-1)*4.9; C('hand_'+N,'skin',(x,-46,6),(4,9,4.8),E3(16,0,0),lod=0,plain=True,faces=('top','front')+(('left','right') if k!=1 else ())); C('hand_'+N,'claw',(x,-51.6,1.4),(2.8,4,8),E3(20,0,0),lod=0,plain=True,faces=ALL)
        C('hand_'+N,'claw',(w.x-s*8.6,-37,3),(3,4,8),E3(14,s*18,0),lod=0,plain=True,faces=ALL)
        hip,kn,an=V(s*15,9,-2),V(s*25,-9,-20),V(s*22,9,-37); B('leg_'+N,'body',hip); B('shin_'+N,'leg_'+N,kn); B('foot_'+N,'shin_'+N,an)
        p=hip+V(s*2,2,2); limb('leg_'+N,'skin',p,kn,20,23,1.16,n=.9,ember=1,lod='1'); limb('leg_'+N,'skin',p+V(0,0,2),p.lerp(kn,.6),22,26,1.1,n=.9,ember=1,lod='0'); limb('leg_'+N,'skin',p.lerp(kn,.45),kn+V(0,-1,-1),16.5,18,1.1,n=.6,lod='0',faces=SK); C('leg_'+N,'plate',kn+V(s*1,-8.5,1),(13,4.4,15),E3(-24,0,s*14),lod='0',trim=1,faces=('front','top','left','right'))
        kc=kn+V(0,-1,2); limb('shin_'+N,'skin',kc,kc.lerp(an,.62)+V(0,1.6,0),15,16.5,1.06,(0,-1,0),lod='0',n=.6); limb('shin_'+N,'skin',kc.lerp(an,.5),an,10.4,11,1.16,(0,-1,0),lod='0',n=.3,faces=SK); limb('leg_'+N,'skin',hip+V(s*2,2,2),an+V(0,0,3),18,20,1.,lod='2',faces=SK); limb('shin_'+N,'skin',kc,an,12.5,13.5,1.14,(0,-1,0),lod='1',n=.6,faces=SK)
        C('foot_'+N,'skin',an+V(0,-9,-6.6),(16,25,8.4),n=.5,faces=('front','top','left','right','back'),lod=1); C('foot_'+N,'skin',an+V(0,-9,-6.6),(16,25,8.4),lod='2',faces=('front','top','left','right'))
        for k in range(3): C('foot_'+N,'claw',an+V((k-1)*5.4,-23.6,-8),(3.8,8,5.6),lod=0,plain=True,faces=('front','top','left','right'))
    # tail: down behind it, along the ground to its left, the tip up
    tp=D.spline([(0,24,-8),(0,52,-27),(6,84,-39),(22,112,-40),(46,128,-33),(66,126,-17),(74,114,4)],15); par='body'; wd=lambda i:27*(1-i/15)**.85+4
    for i in range(15): p=f't{i}' if i<14 else 'tail_tip'; B(p,par,tp[i]); par=p
    for lv,g in(('0',1),('1',3),('2',5)):
        for i in range(0,15,g):
            j=min(15,i+g); p=f't{i}' if i<14 else 'tail_tip'; a,b=tp[i],tp[j]; w=wd((i+j-1)/2); f=D.frame(b-a); up=f@V(0,0,1); limb(p,'skin',a,b,w,w*.88,1.2,n=.9,lod=lv,faces=SK+(('front',) if j>13 else ()))
            if lv=='2': continue
            if i<14 and (i%2==0 or lv=='1'): C(p,'plate',(a+b)/2+up*(w*.44+3),(3.6,8,10.5-i*.3),f@E3(-34,0,0),lod=lv,plain=True,faces=('top','left','right','back'))
    e=tp[-1]; f=D.frame(tp[-1]-tp[-2]); C('tail_tip','horn',e+f@V(0,-7,0),(4.4,15,4.4),f,lod=0,ht=(3.4,1.6),faces=SK+('front',))
    for s in(-1,1): C('tail_tip','horn',e+f@V(s*4.6,-2.6,0),(3,11,3),f@E3(0,0,s*34),lod=0,ht=(3.4,1.6),faces=SK+('front',))
    WT=[(188,-18,52),(186,36,47),(158,76,41),(114,94,38)]
    for s in(-1,1): wing(m,s,(17,11,52),(62,18,52),(98,-8,52),WT,(15,42,50),(58,-16,34),10.5,'chest',0)
    F=lambda *a,**k:flame(m,*a,**k)
    for i,(k,z) in enumerate(((7,17),(5,20),(3,21),(1,19))): c=(nk[k]+nk[k+1])/2; R=D.frame(nk[k+1]-nk[k],(0,1,.35)); F(f'mane{i}',f'neck{k//2+1}',c+R@V(0,0,(32-13*(k+.5)/8)*.46+1),z,(-(28,38,52,40)[i],0,0),lod=i%2,big=i%2==1)
    F('crown','head',h+K*V(0,2,13),18,(-36,0,0)); F('nose','head',h+K*V(0,-41,6),8,(-18,0,0),lod=0,big=False)
    for s in(-1,1):
        N='L' if s>0 else 'R'; F('sh'+N,'arm_'+N,(s*37,3,58.5),15,(-22,s*10,0),big=False); F('el'+N,'fore_'+N,V(s*41,-3,27),10,(-20,0,0),lod=0,big=False)
        for k,z in((1,12),(2,11)): t=WT[k-1]; F(f'w{k}{N}',f'wf{k}_{N}',(s*(t[0]-3),t[1],t[2]),z,UPR((58,-16,34),s)@E3(-24,s*12,0),lod=0,big=False)
    for i,(k,z) in enumerate(((14,17),(9,12))): F(f'tail{i}',f't{k}' if k<14 else 'tail_tip',(tp[k]+tp[k+1])/2+V(0,0,wd(k)*.4),z,(-14,0,0),big=k==14,lod=1 if k==14 else 0)
    # the throat: shells of light that rise before the breath (scaled to nothing otherwise)
    for i in range(4):
        a,b=nk[i*2],nk[i*2+2]; w=32-13*(2*i+1)/8; R=D.frame(b-a,(0,1,.35)); p=f'throat{i}'; c=(a+b)/2-(R@V(0,0,1))*w*.5; B(p,f'neck{i+1}',c); C(p,'fire',c,(w*.86,(b-a).length*1.02,w*.34),R,lod=1,throat=1,faces=('under','left','right'))
    c=V(0,-24.4,40); B('throat4','chest',c); C('throat4','fire',c+V(0,-3.4,0),(20,2.4,32),lod=1,throat=1,faces=('front',))
    m.mouth=('jaw',h+K*V(0,-22,-5),(13,28,8)); return m
# ------------------------------------------------------------------ the young one
def small():
    m=Model('firecast_salamander','small',3.); C,B,limb=m.C,m.bone,m.limb; SK=('top','left','right','under'); ALL=('front','back','left','right')
    B('root',None,(0,0,0)); B('body','root',(0,2,12)); B('neck1','body',(0,-7,13)); B('neck2','neck1',(0,-10,14.4)); h=V(0,-12,15.4); B('head','neck2',h,(-3,0,0)); B('jaw','head',h+V(0,-3,-3.6))
    C('body','skin',(0,-1.6,11.4),(13.4,14,10.4),ember=2); C('body','skin',(0,8.4,10.6),(11,9,8.8),ember=1); C('body','belly',(0,-8.2,10),(8.2,1.6,7.6),band='z',tag='hot',lod=1,faces=('front','left','right')); C('body','belly',(0,0,5.9),(8,17,1.2),band='y',lod=0)
    C('body','plate',(0,-1.4,17),(9,12.6,1.8),lod=1,faces=('front','top','left','right')); C('body','plate',(0,8.4,15.3),(7.4,8,1.6),lod=1,faces=('back','top','left','right'))
    C('neck1','skin',(0,-8.6,14),(10.4,5.4,8.6),plain=True); C('neck2','skin',(0,-11.4,15),(9.4,4.4,8),lod=0,plain=True); C('neck1','belly',(0,-9.6,10),(6.4,4,1.4),lod=1,band='y',tag='hot')
    for y,z,l,r in((-6,19.4,5.8,-30),(0,19.4,6.4,-34),(6,18.4,5.8,-38),(11.4,16,4.6,-44)): C('body','plate',(0,y,z),(2,3.6,l),E3(r,0,0),lod=1 if y in(-6,6) else 0,plain=True)
    Hd=lambda mat,c,z,R=None,part='head',**k:C(part,mat,h+Vector(c),z,R,**k)
    Hd('skin',(0,-6,2.4),(17,12.4,12.4),tag='cheek',n=.7); Hd('skin',(0,-15,-1),(9.4,7.6,5.2),tag='nose',n=.5); Hd('plate',(0,-6,9),(10,12.6,2),lod=1,trim=1); Hd('plate',(0,-13.6,2.1),(5.2,8.4,2),E3(14,0,0),lod=1,plain=True)
    Hd('mouth',(0,-11,-3.8),(9,15,.8),lod=0,plain=True,faces=('under','left','right','front')); Hd('skin',(0,1.6,1.6),(12,4,9),lod=0,plain=True)
    for s in(-1,1):
        o='right' if s>0 else 'left'; Hd('eye',(s*7.2,-11.3,1.9),(6.6,3,5.4),E3(0,0,s*EY),lod=2,sx=s,faces=('front',)); Hd('plate',(s*6.9,-10.9,1.9),(7.6,3,6.4),E3(0,0,s*EY),lod=0,plain=True,faces=('front','left','right','under')); Hd('plate',(s*6.2,-9.9,6.2),(7.6,9.8,2.1),E3(12,-s*11,s*8),lod=1,trim=1)
        for k,(y,z,l,rx) in enumerate(((-.6,5.8,10.4,22),(.4,1.8,9,3),(0,-2.2,7,-14))): R=E3(rx,0,-s*40); Hd('horn',V(s*7.8,y,z)+R@V(0,l*.5,0),(1.4,l,4-k*.4),R,lod=1 if k<1 else 0,ht=(1.4,3.6),faces=SK+('back',))
        q=[V(s*4.6,-1.6,8.4),V(s*6.4,4,12),V(s*7.2,8,17)]
        for i in range(2): r=3.8-1.2*i; limb('head','antler',h+q[i],h+q[i+1],r,r,1.16,lod=1,ht=(.8+i*2,2.8+i*2),faces=SK+(('front',) if i else ()))
        for y,l in((-18,2.8),(-14.2,1.9)): Hd('fang',(s*4.1,y,-4.4),(1.2,1.2,l),lod=0,plain=True,faces=ALL if y<-17 else ('front',o,'back'))
        Hd('teeth',(s*3.9,-12.6,-3.4),(0,11,1.8),part='jaw',lod=0,up=False,faces=('right',))
        Hd('skin',(s*6.6,-7.4,-4.4),(4,8,3.4),lod=0,plain=True)
    C('jaw','belly',h+V(0,-10.6,-5.4),(8.6,14.6,2.6),band='y',lod=1); C('jaw','mouth',h+V(0,-11,-3.9),(5,10,.8),lod=0,plain=True,faces=('top','front'))
    for s in(-1,1):
        N='L' if s>0 else 'R'; o='right' if s>0 else 'left'; a,e,w=V(s*6.4,-5.4,11.6),V(s*10.6,-6.4,7.6),V(s*10,-11.4,4); B('arm_'+N,'body',a); B('fore_'+N,'arm_'+N,e); B('hand_'+N,'fore_'+N,w)
        C('arm_'+N,'skin',(s*7.9,-5.4,11),(6,7.4,7),lod=1,n=.8); limb('arm_'+N,'skin',a+V(s*1.4,0,0),e,4.8,5.4,1.2,plain=True,lod=0); C('arm_'+N,'plate',(s*9,-5.4,14.8),(6.4,8,1.8),E3(0,s*20,0),lod=1,trim=1); limb('fore_'+N,'skin',e,w,4.4,4.6,1.2,plain=True,faces=SK)
        C('hand_'+N,'skin',w+V(0,-1.4,-1),(5.6,4.4,2.8),plain=True,lod=1)
        for k in range(3): C('hand_'+N,'claw',w+V((k-1)*1.9,-4.4,-1.5),(1.4,2.6,2),lod=0,plain=True,faces=('front','top','left','right'))
        hip,kn,an=V(s*5.4,8.4,10.6),V(s*10.4,5.4,8),V(s*9.6,9.4,4); B('leg_'+N,'body',hip); B('shin_'+N,'leg_'+N,kn); B('foot_'+N,'shin_'+N,an)
        limb('leg_'+N,'skin',hip,kn+V(0,0,-.4),7,7.4,1.3,lod=1,n=.8,ember=1); limb('shin_'+N,'skin',kn,an,4.2,4.4,1.2,plain=True,lod=0); C('foot_'+N,'skin',an+V(0,-2.4,-1),(5,6.4,2.8),plain=True,faces=('front','top','left','right','back'))
        for k in range(3): C('foot_'+N,'claw',an+V((k-1)*1.8,-6.2,-1.4),(1.3,2.2,2),lod=0,plain=True,faces=('front','top','left','right'))
    # the tail curls up over the back, plated on the outside, and ends in a hook that burns
    tp=D.spline([(0,12.4,10.4),(0,19.6,9.6),(0,27,13.6),(0,31,22),(0,29.6,31.4),(0,22.6,38),(0,13.6,39.4),(0,7.4,35.6)],13); par='body'; mid=V(0,18,24); wd=lambda i:8.6*(1-i/13)**1.05+1.5
    for i in range(13): p=f't{i}' if i<12 else 'tail_tip'; B(p,par,tp[i]); par=p
    for lv,g in(('0',1),('1',2),('2',3)):
        for i in range(0,13,g):
            j=min(13,i+g); p=f't{i}' if i<12 else 'tail_tip'; w=wd((i+j-1)/2); a,b=tp[i],tp[j]; c=(a+b)/2; f=D.frame(b-a,c-mid); up=f@V(0,0,1)
            C(p,'skin',c,(w,(b-a).length*(1.24 if i>9 else 1.6 if g==1 else 1.35),w*.9),f,lod=lv,n=.8,faces=SK+(('front',) if j>11 else ())+(('back',) if lv=='0' and i<7 else ()))
            if i<12 and lv!='2': C(p,'plate',c+up*(w*.45),(w*.72,(b-a).length*1.3,1.6),f@E3(9,0,0),lod=lv,plain=True,faces=('top','left','right','back'))
            if lv=='0' and i%3==1 and 3<i<11: C(p,'plate',c+up*(w*.5+1.6),(1.6,2.6,4.4-i*.1),f@E3(-34,0,0),lod=0,plain=True,faces=('top','front','left','right','back'))
    e=tp[-1]; f=D.frame(tp[-1]-tp[-2],e-mid); hk=[e+f@V(*p) for p in((0,-1.6,0),(0,3.2,.5),(0,6,3.4),(0,4.6,6.8),(0,1.8,7.6))]
    for i in range(4): r=2.4-.42*i; limb('tail_tip','antler',hk[i],hk[i+1],r,r,1.2,lod=1 if i==0 else 0,ht=(.8+i,2.+i),faces=SK+(('front',) if i==3 else ()))
    WT=[(36,-5,16.4),(36.6,5,15.6),(31.4,13.4,14.6),(22.6,17,14)]
    for s in(-1,1): wing(m,s,(4.6,-.6,16.4),(13.6,1.6,16.4),(20.4,-3.4,16.4),WT,(4,8.4,16),(56,-16,42),2.7,'body',0)
    F=lambda *a,**k:flame(m,*a,**k)
    F('crown','head',h+V(0,0,9.2),6.6,(-38,0,0)); F('mane0','head',h+V(0,3,5.4),5.4,(-60,0,0)); F('mane1','neck1',(0,-6.4,18.2),5.6,(-40,0,0),big=False,lod=0)
    F('tail0','tail_tip',e+V(0,.6,.6),6.6,(6,0,0)); F('tail1','t8',(tp[8]+tp[9])/2+V(0,0,2),4.6,(-16,0,0),lod=0,big=False)
    for s in(-1,1): N='L' if s>0 else 'R'; F('w1'+N,'wf1_'+N,(s*35.4,-5,16.4),4.6,UPR((56,-16,42),s)@E3(-24,s*12,0),lod=0,big=False); F('w2'+N,'wf2_'+N,(s*36,5,15.6),4,UPR((56,-16,42),s)@E3(-24,s*12,0),lod=0,big=False)
    c=V(0,-10,9.4); B('throat0','neck1',c); C('throat0','fire',c+V(0,-.4,0),(7.6,5,2.6),lod=1,throat=1,faces=('under','left','right','front')); c=V(0,-9.2,10.4); B('throat1','body',c); C('throat1','fire',c,(9,.8,8.4),lod=1,throat=1,faces=('front',))
    m.mouth=('jaw',h+V(0,-9.6,-3),(7,12,3)); return m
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
