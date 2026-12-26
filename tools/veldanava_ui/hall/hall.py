"""The Veldanava screen's picture: Veldanava bends over the broken throne of the King of the Dead and holds out three skills. All cubes, made in Blender.
usage: hall.py <folder> <chosen 0-2 or -1> <width> <samples> <icon icon icon>"""
import sys, math, random, bpy, bmesh
from mathutils import Matrix, Vector, Quaternion
sys.path.insert(0,sys.argv[1]); from geo import pixel, flat, camera, light, setup
S,CH,WID,SPP=sys.argv[1],int(sys.argv[2]),int(sys.argv[3]),int(sys.argv[4]); IC=sys.argv[5:8]
random.seed(11); bpy.ops.wm.read_factory_settings(use_empty=True)
P=lambda n,**k: pixel(n,f'{S}/{n}.png',alpha=False,**k)
MAT={n:P(n,rough=r,metal=m) for n,r,m in(('scale',.42,.15),('scale_dark',.45,.15),('belly',.5,.1),('horn',.32,.75),('claw',.3,.1),('brick',.85,0),('slab',.7,0),('pillar',.85,0),('stone',.9,0),('gold',.3,.85),('bone',.7,0),('cloth',.95,0))}
MAT['wing']=pixel('wing',f'{S}/wing.png',rough=.6,alpha=False,emit=f'{S}/wing_e.png',strength=1.6)
MAT['eye']=flat('eye',(1,.5,.06),emit=3.2); MAT['pupil']=flat('pupil',(.02,.01,.0)); MAT['flame']=flat('flame',(1,.5,.14),emit=16); MAT['core']=flat('core',(1,.85,.5),emit=22); MAT['glow']=flat('glow',(.35,.55,1),emit=5); MAT['tongue']=flat('tongue',(.32,.07,.12),.5); MAT['dark']=flat('dark',(.012,.013,.02),.95)
TILE={'wing':(256,256),'scale':(64,60),'scale_dark':(64,60)}; BUF={}
def face(m,vs,uv): 
    b=BUF.setdefault(m,([],[],[])); n=len(b[0]); b[0].extend(vs); b[1].append(tuple(range(n,n+len(vs)))); b[2].extend(uv)
def box(m,c,s,R=None,dens=16,taper=1,taperz=None):
    """c = centre, s = size; taper shrinks the -Y end"""
    c=Vector(c); R=R or Matrix.Identity(3); x,y,z=[v/2 for v in s]; tz=taper if taperz is None else taperz; W,H=TILE.get(m,(64,64))
    p=lambda a,b,d:(c+R@Vector((a*x*(taper if b<0 else 1),b*y,d*z*(tz if b<0 else 1))))
    F=[([(-1,-1,1),(1,-1,1),(1,-1,-1),(-1,-1,-1)],s[0],s[2]),([(1,1,1),(-1,1,1),(-1,1,-1),(1,1,-1)],s[0],s[2]),([(1,-1,1),(1,1,1),(1,1,-1),(1,-1,-1)],s[1],s[2]),([(-1,1,1),(-1,-1,1),(-1,-1,-1),(-1,1,-1)],s[1],s[2]),([(-1,1,1),(1,1,1),(1,-1,1),(-1,-1,1)],s[0],s[1]),([(-1,-1,-1),(1,-1,-1),(1,1,-1),(-1,1,-1)],s[0],s[1])]
    for q,w,h in F:
        u0=random.randrange(0,W,8)/W; v0=random.randrange(0,H//2)*2/H; u1=u0+max(1,round(w*dens))/W; v1=v0+max(1,round(h*dens))/H
        face(m,[p(*k) for k in q],[(u0,1-v0),(u1,1-v0),(u1,1-v1),(u0,1-v1)])
def frame(d,up=(0,0,1)):
    """turns -Y to d, keeping Z near up"""
    y=-Vector(d).normalized(); x=y.cross(Vector(up)).normalized(); z=x.cross(y); return Matrix((x,y,z)).transposed()
def spline(p,n):
    p=[Vector(q) for q in p]; p=[2*p[0]-p[1]]+p+[2*p[-1]-p[-2]]; o=[]
    for i in range(n+1):
        t=i/n*(len(p)-3); k=min(int(t),len(p)-4); f=t-k; a,b,c,d=p[k:k+4]
        o.append(.5*((2*b)+(c-a)*f+(2*a-5*b+4*c-d)*f*f+(3*b-a-3*c+d)*f**3))
    return o
def chain(m,p,n,r0,r1,over=1.25,up=(0,0,1),flat_=1,dens=16,power=1):
    q=spline(p,n)
    for i in range(n):
        a,b=q[i],q[i+1]; r=r0+(r1-r0)*((i+.5)/n)**power; box(m,(a+b)/2,(r,(b-a).length*over,r*flat_),frame(b-a,up),dens)
    return q
E3=lambda x,y,z:(Matrix.Rotation(math.radians(z),3,'Z')@Matrix.Rotation(math.radians(x),3,'X')@Matrix.Rotation(math.radians(y),3,'Y'))
# ------------------------------------------------ the dragon
turn={0:-34,1:-30,2:34,-1:-30}[CH]; hx={0:.5,1:1.9,2:-.5,-1:1.9}[CH]; tilt={0:-7,1:-9,2:7,-1:-9}[CH]
box('scale',(0,6.2,3.6),(4.6,4.4,5.2)); box('scale_dark',(0,6.6,6.3),(3.6,3.4,1.2)); box('belly',(0,3.95,3.4),(2.8,.3,4.6))
nk=spline([(0,6,5.2),(0,5.2,8.0),(hx*.5,3.7,9.6),(hx*1.0,1.2,9.95),(hx,-1.2,8.75)],13)
for i in range(13):
    a,b=nk[i],nk[i+1]; f=(i+.5)/13; w=2.9-1.5*f**.8; R=frame(b-a,(0,1,.35) if i<6 else (0,.6,1)); mid=(a+b)/2; L=(b-a).length
    box('scale',mid,(w,L*1.35,w*.92),R,taper=.93); box('scale_dark',mid+R@Vector((0,.1,w*.44)),(w*.62,L*1.2,w*.2),R)
    s=-1 if i>=5 else -1
    box('belly',mid+R@Vector((0,0,-w*.45)),(w*.66,L*.92,w*.16),R)
    box('horn',mid+R@Vector((0,.15,w*.72)),(w*.12,L*.7,w*.42),R@E3(-28,0,0)); box('horn',mid+R@Vector((0,.42,w*.95)),(w*.08,L*.4,w*.34),R@E3(-42,0,0))
H=E3(27,tilt,turn); H0=Vector(nk[-1])+Vector((0,.1,-.1)); K=1.5
def hb(m,c,s,R=None,taper=1,tz=None): box(m,H0+H@(Vector(c)*K),[v*K for v in s],H@R if R else H,20,taper,tz)
hb('scale',(0,-.7,.12),(1.75,1.7,1.25),None,.9); hb('scale_dark',(0,-.75,.8),(1.1,1.6,.22),None,.7)
hb('scale',(0,-2.35,.02),(1.24,1.9,.7),None,.8,.75); hb('scale_dark',(0,-2.3,.4),(.5,1.9,.16),None,.6); hb('scale',(0,-3.45,.0),(1.02,.5,.56),None,.86); hb('horn',(0,-3.5,.36),(.2,.36,.22),E3(-24,0,0)); hb('glow',(0,-1.6,-.42),(.7,.4,.14))
for s in(-1,1):
    hb('dark',(s*.28,-3.71,.08),(.18,.04,.13)); hb('dark',(s*.5,-3.5,.08),(.06,.2,.13)); hb('scale_dark',(s*.34,-3.4,.28),(.26,.4,.14),E3(12,0,0))
    hb('eye',(s*.63,-1.57,.28),(.46,.1,.26),E3(0,s*16,s*18)); hb('pupil',(s*.6,-1.64,.28),(.08,.05,.26),E3(0,s*16,s*18)); hb('eye',(s*.86,-1.3,.3),(.1,.5,.28)); hb('pupil',(s*.895,-1.32,.3),(.06,.09,.28))
    hb('scale_dark',(s*.6,-1.5,.56),(.78,.62,.2),E3(6,s*20,s*14)); hb('horn',(s*.66,-1.86,.6),(.62,.14,.1),E3(0,s*20,s*14))
    hb('scale_dark',(s*.92,-.62,-.18),(.22,1.1,.8),E3(0,0,s*8))
    for k in range(3): hb('horn',(s*(1.12+.08*k),-.28+.12*k,-.5+.42*k),(.16,.9-.1*k,.16),E3(-8+14*k,0,-s*(38+4*k)),1.0)
    for k in range(6): hb('bone',(s*(.56-.022*k),-1.75-.36*k,-.42),(.1,.13,.36 if k in(1,5) else .2))
    for k in range(5): hb('bone',(s*(.46-.03*k),-1.75-.36*k,-.6-.06*k),(.09,.11,.3 if k==4 else .18))
    for pts,n,r0,r1 in(([(s*.62,.0,.7),(s*1.05,.95,1.2),(s*1.5,1.75,1.85),(s*1.8,2.3,2.3),(s*1.7,2.3,2.9)],13,.46,.1),([(s*.85,.1,.4),(s*1.4,.9,.5),(s*1.95,1.4,.95),(s*2.2,1.3,1.5)],9,.32,.07),([(s*.3,-.2,.85),(s*.42,.45,1.35),(s*.42,.85,1.9)],7,.24,.07)):
        chain('horn',[H0+H@(Vector(q)*K) for q in pts],n,r0*K,r1*K,1.4,dens=20)
hb('horn',(0,-.95,1.1),(.2,.9,.5),E3(-20,0,0)); hb('eye',(0,-1.5,.93),(.2,.1,.3)); J=E3(9,0,0); hb('scale',(0,-2.05,-.82),(1.04,2.7,.28),J,.72); hb('belly',(0,-1.95,-1.0),(.72,2.5,.14),J,.72); hb('tongue',(0,-1.95,-.64),(.5,2.1,.1),J,.6)
for k in range(3): hb('horn',(0,-3.0+.55*k,-1.32+.1*k),(.13,.16,.5-.06*k),E3(34,0,0))
# wings
for s in(-1,1):
    V=lambda x,y,z:Vector((s*x,y,z)); sh,el,wr=V(1.7,6.8,6.2),V(4.3,8.2,9.6),V(6.6,7.4,13.2)
    chain('scale',[sh,(sh+el)/2+V(0,.3,.2),el],5,1.25,.85,1.3); chain('scale',[el,(el+wr)/2,wr],5,.85,.6,1.3); box('horn',wr+V(-.1,-.2,.8),(.28,.28,1.5),E3(0,s*14,0)); box('horn',wr+V(.05,-.2,1.7),(.16,.16,.8),E3(0,s*26,0))
    T=[V(15.6,6.4,14.6),V(16.2,5.6,9.8),V(13.4,5.0,5.4),V(9.2,5.0,2.6)]; ctl=[V(11,8.0,15.2),V(12.2,7.0,12.2),V(10.6,6.6,9.4),V(8.3,6.6,7.6)]
    fin=[chain('scale_dark',[wr,c,t],9,.42,.12,1.2) for c,t in zip(ctl,T)]; fin=[spline([wr,c,t],14) for c,t in zip(ctl,T)]
    for t,c in zip(T,ctl): box('horn',t+(t-c).normalized()*.25,(.12,.6,.12),frame(t-c))
    inner=spline([wr,el,sh,V(2.2,7,3.6),V(3.4,6.6,1.6)],14); fin.append(inner)
    for a,b in zip(fin,fin[1:]):
        n=14; m=10; tip=(a[-1]+b[-1])/2; pull=(wr-tip)*.24; G=[]
        for i in range(n+1):
            row=[]
            for j in range(m+1):
                f=j/m; p=a[i].lerp(b[i],f)+pull*(4*f*(1-f))*(i/n)**2+Vector((0,.55*4*f*(1-f)*(i/n),0)); row.append(p)
            G.append(row)
        for i in range(n):
            for j in range(m):
                q=[G[i][j],G[i][j+1],G[i+1][j+1],G[i+1][j]]; face('wing',q,[(v.x*.062+.5,v.z*.062) for v in q])
    # arm and claw on the throne's shoulder
    ar=[V(2.2,4.6,5.0),V(3.5,3.4,4.3),V(3.3,1.7,3.6),V(2.5,.2,3.9)]
    chain('scale',ar[:3],5,1.5,1.05,1.3); chain('scale',ar[2:],4,1.05,.8,1.3); box('scale_dark',V(2.4,-.25,3.95),(1.35,1.1,.55)); box('horn',V(3.75,3.7,4.6),(.24,1.1,.24),E3(-40,0,0))
    for k in range(4):
        x=1.86+.37*k; box('scale',V(x,-.9,3.92),(.28,.7,.36),E3(10,0,0)); box('scale',V(x,-1.3,3.66),(.25,.3,.6)); box('claw',V(x,-1.42,3.2),(.17,.2,.5),E3(-10,0,0)); box('claw',V(x,-1.38,2.88),(.1,.13,.28),E3(-16,0,0))
# ------------------------------------------------ the broken throne
box('slab',(0,.4,1.75),(6.6,1.0,3.5)); box('gold',(0,-.13,3.42),(6.7,.1,.16))
for s in(-1,1):
    box('pillar',(s*3.2,.1,1.9),(.8,1.5,3.8)); box('gold',(s*3.2,-.02,3.86),(.95,1.6,.16)); box('bone',(s*3.2,-.72,2.9),(.5,.24,.46)); box('dark',(s*3.32,-.86,2.94),(.12,.05,.13)); box('dark',(s*3.08,-.86,2.94),(.12,.05,.13)); box('bone',(s*3.2,-.72,2.6),(.34,.2,.16))
box('slab',(0,-.9,.8),(4.6,1.8,1.6)); box('cloth',(0,-1.83,.75),(1.9,.08,1.5)); box('cloth',(0,-.9,1.63),(1.9,1.8,.06))
for k,(y,w) in enumerate(((-2.5,8),(-3.4,10),(-4.3,12))): box('slab',(0,y,.45-.15*k),(w,1.0,.3)); box('cloth',(0,y-.0,.615-.15*k),(1.9,1.02,.04))
# floor, wall, pillars, rubble
for x in range(-13,14):
    for y in range(-14,13):
        if y>-5 and abs(x)<6 and y<1: z=-.05
        else: z=random.choice((0,0,0,0,-.03,.04,.02))
        box('slab' if random.random()<.75 else 'stone',(x+.5,y+.5,-.5+z),(1,1,1))
for x in range(-15,16):
    for z in range(0,19):
        e=((x+.5)/10.5)**2+(max(0,z-7)/9.5)**2
        if e<1 and z>1.5+random.random(): continue
        if e<1.12 and random.random()<.3: continue
        if z>15+3*math.sin(x*.9)+random.random()*2: continue
        box('brick',(x+.5,12.5+random.choice((0,0,.12,-.1)),z+.5),(1,1,1))
for s in(-1,1):
    for x,y,h in((9.4,3.5,19),(10.6,-3.0,20)):
        box('slab',(s*x,y,.5),(2.6,2.6,1)); box('gold',(s*x,y,1.06),(2.3,2.3,.14))
        for z in range(1,h): box('pillar',(s*x,y,z+.6),(1.9+.1*(z%5==0),1.9+.1*(z%5==0),1))
        box('cloth',(s*(x-.0),y-1.03,6.6),(1.15,.07,5.4)); box('gold',(s*x,y-1.06,9.35),(1.4,.12,.16)); box('gold',(s*x,y-1.09,7.4),(.5,.05,.5),E3(0,45,0)); box('cloth',(s*x-.3,y-1.03,3.7),(.4,.07,.6)); box('cloth',(s*x+.32,y-1.03,3.8),(.32,.07,.4))
    for _ in range(46):
        x=random.uniform(4.6,12.5); y=random.uniform(-4,10); r=random.choice((.25,.35,.5,.7,1)); box(random.choice(('brick','slab','stone')),(s*x,y,r*.4),(r,r*random.uniform(.6,1.2),r*.8),E3(random.uniform(-20,20),random.uniform(-20,20),random.uniform(0,90)))
def candle(x,y,z,h,lit=True):
    box('bone',(x,y,z+h/2),(.16,.16,h)); box('claw',(x,y,z+h+.03),(.03,.03,.08)); box('flame',(x,y,z+h+.15),(.09,.09,.17)); box('core',(x,y,z+h+.12),(.05,.095,.08))
    if lit: light('POINT',(x,y-.12,z+h+.3),(1,.55,.2),14,.08)
for s in(-1,1):
    for x,y,z,h,l in((3.9,-2.9,.3,.7,1),(4.25,-2.7,.3,.4,0),(4.1,-3.25,.0,.55,0),(6.6,-5.6,0,.5,1),(6.95,-5.35,0,.85,0),(7.25,-5.75,0,.3,0),(7.9,-1.6,0,.6,1),(8.2,-1.9,0,.35,0)): candle(s*x,y,z,h,l)
# ------------------------------------------------ the three stands
XS=(-4.35,0,4.35); YS=-7.2
for i,x in enumerate(XS):
    on=i==CH; box('slab',(x,YS,.15),(1.9,1.7,.3)); box('stone',(x,YS,.4),(1.5,1.35,.22)); box('pillar',(x,YS,1.05),(1.02,.95,1.1)); box('gold',(x,YS-.02,.56),(1.14,1.08,.09)); box('slab',(x,YS,1.72),(1.5,1.35,.26)); box('gold',(x,YS-.02,1.88),(1.36,1.22,.07))
    for a in(-1,1):
        box('scale_dark',(x+a*.62,YS-.3,2.02),(.2,.24,.3),E3(0,a*18,0)); box('horn',(x+a*.76,YS-.3,2.3),(.15,.18,.4),E3(0,a*10,0)); box('horn',(x+a*.76,YS-.3,2.62),(.1,.12,.3),E3(0,-a*16,0))
    z=3.02+(.12 if on else 0); y=YS-.3; r=.66
    for a,b in((0,1),(0,-1),(1,0),(-1,0)): box('gold',(x+a*r,y,z+b*r),(.13 if a else 2*r+.13,.2,.13 if b else 2*r+.13))
    for a in(-1,1):
        for b in(-1,1): box('horn',(x+a*r,y-.03,z+b*r),(.26,.28,.26)); box('horn',(x+a*(r+.17),y,z+b*(r+.17)),(.12,.2,.12))
    box('dark',(x,y+.07,z),(2*r,.04,2*r))
    m=pixel(f'ic{i}',IC[i],alpha=False,emit=IC[i],strength=1.7 if on else .75,rough=.8); me=bpy.data.meshes.new('i'); q=r-.06; me.from_pydata([(x-q,y-.0,z+q),(x+q,y-.0,z+q),(x+q,y-.0,z-q),(x-q,y-.0,z-q)],[],[(0,1,2,3)]); l=me.uv_layers.new()
    for k,u in enumerate(((0,1),(1,1),(1,0),(0,0))): l.data[k].uv=u
    me.materials.append(m); bpy.context.scene.collection.objects.link(bpy.data.objects.new('i',me))
    if on:
        light('POINT',(x,y-1.0,z+.1),(1,.72,.32),95,.3); light('POINT',(x,y+1.0,z+.5),(1,.72,.32),150,.4); light('SPOT',(x,YS-.6,11),(1,.8,.48),1500,.35,at=(x,YS-.2,0),spot_size=math.radians(24),spot_blend=.5)
    else: light('POINT',(x,y-.9,z),(.5,.65,1),16,.3)
for m,(v,f,u) in BUF.items():
    me=bpy.data.meshes.new(m); me.from_pydata(v,[],f); l=me.uv_layers.new(); l.data.foreach_set('uv',[c for p in u for c in p]); me.materials.append(MAT[m]); bpy.context.scene.collection.objects.link(bpy.data.objects.new(m,me))
# ------------------------------------------------ light: a cold moon behind, warm candles below
light('AREA',(-3,17,17),(.62,.76,1),5200,7,at=(0,2,7)); light('AREA',(9,15,14),(.5,.66,1),2300,5,at=(2,4,7)); light('AREA',(-9,-12,12),(.55,.68,1),950,7,at=(0,2,6)); light('AREA',(8,-13,7),(1,.74,.5),260,6,at=(0,0,6)); light('POINT',(0,-3.6,4.4),(1,.6,.28),110,.8); light('SPOT',(-7,-11,13.5),(.86,.92,1),3600,1.2,at=(hx,-2.5,8.6),spot_size=math.radians(40),spot_blend=.9)
s=bpy.context.scene; w=bpy.data.worlds.new('w'); s.world=w; w.use_nodes=True; w.node_tree.nodes['Background'].inputs[0].default_value=(.05,.075,.15,1); w.node_tree.nodes['Background'].inputs[1].default_value=.45; 
camera((0,-20.2,3.7),(0,0,5.0),25); s.render.film_transparent=True; s.view_settings.view_transform='AgX'; s.view_settings.look='AgX - Medium High Contrast'
setup(WID,WID*9//16,SPP,f'{S}/r{CH}.png'); s.render.image_settings.color_mode='RGBA'; bpy.ops.render.render(write_still=True)
if '--depth' in sys.argv:       # a second quick picture: how far away each point is, for the mist
    d=bpy.data.materials.new('d'); d.use_nodes=True; nt=d.node_tree; e=nt.nodes.new('ShaderNodeEmission'); c=nt.nodes.new('ShaderNodeCameraData'); k=nt.nodes.new('ShaderNodeMath'); k.operation='DIVIDE'; k.inputs[1].default_value=50
    nt.links.new(c.outputs['View Z Depth'],k.inputs[0]); nt.links.new(k.outputs[0],e.inputs['Color']); nt.links.new(e.outputs[0],nt.nodes['Material Output'].inputs[0])
    s.view_layers[0].material_override=d; s.view_settings.view_transform='Raw'; s.view_settings.look='None'; setup(WID,WID*9//16,4,f'{S}/d{CH}.png'); s.cycles.use_denoising=False; bpy.ops.render.render(write_still=True)
