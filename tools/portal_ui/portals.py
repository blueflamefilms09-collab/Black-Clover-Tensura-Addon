"""First look of the three round portals (witch forest, sea temple, dungeon), made of cubes in Blender. portals.py <folder> <forest|sea|dungeon> <size> <samples> -> <folder>/<name>.png. A picture for the owner, not a game file."""
import sys,os,math,random,bpy,numpy as np
from mathutils import Matrix,Vector
from PIL import Image
sys.path.insert(0,os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','veldanava_ui','hall')); from geo import pixel,flat,camera,light,setup
S,K,PX,SPP=sys.argv[1],sys.argv[2],int(sys.argv[3]),int(sys.argv[4]); os.makedirs(f'{S}/{K}_t',exist_ok=True)
R=np.random.default_rng(5); random.seed(5); bpy.ops.wm.read_factory_settings(use_empty=True)
hx=lambda s:np.array([[int(x[i:i+2],16) for i in(0,2,4)] for x in s.split()],float)
def tile(n,p,kind='rock'):
    p=hx(p); N=16; k=len(p); a=R.random((N,N))*k*.55+k*.2
    if kind=='bark': a=np.tile(R.integers(0,k,(1,N)).astype(float),(N,1)); a+=(R.random((N,N))<.16)*1.0-(R.random((N,N))<.12); a=np.where(R.random((N,N))<.5,np.roll(a,1,0),a)
    if kind=='brick':
        a=R.random((N,N))*1.3+k*.45
        for r in range(4): a[r*4+3]=0; a[r*4:r*4+3,(r%2*4+3)%8::8]=0; a[r*4,:]+=1; a[r*4+3]=0
    if kind=='trim': a[0]=a[-1]=k-1; a[1]=a[-2]=1; a[4:12:7]=k-2
    Image.fromarray(p[np.clip(a,0,k-1).astype(int)].astype('uint8')).save(f'{S}/{K}_t/{n}.png')
def vortex(n,p,arms,twist,N=72):          # the End's stars in the middle, the Nether's swirl round them
    p=hx(p); y,x=(np.mgrid[0:N,0:N]-N/2+.5)/(N/2); r=np.hypot(x,y)+1e-6; a=np.arctan2(y,x); w=np.sin(arms*a+twist*np.log(r)*2.2)+.55*np.sin((arms+2)*a-twist*r*5+1)+.35*np.sin(9*x+4*np.sin(7*y))
    v=(r**1.5*5.2+w*1.25*np.clip(r*2.2,0,1)+(R.random((N,N))-.5)*.5)/6.4; c=p[np.clip(v*len(p),0,len(p)-1).astype(int)]
    for _ in range(95): i,j=R.integers(4,N-4,2); q=.5+.5*R.random(); c[i,j]=c[i,j]*(1-q)+255*q
    for _ in range(10):
        i,j=R.integers(14,N-14,2); col=p[-1]*.6+100; c[i,j]=255
        for d,e in((0,1),(1,0),(0,-1),(-1,0)): c[i+d,j+e]=col
    Image.fromarray(c.clip(0,255).astype('uint8')).save(f'{S}/{K}_t/{n}.png')
C=dict(
 forest=dict(tiles=dict(a=('1c130b 2a1d11 38271a 463222 553e2b','bark'),b=('20351a 2c4a20 3c6129 4f7a33 67953f','rock'),floor=('1b2a16 26391c 324a23 3f5c2a 4d6d33','rock'),trim=('2c1840 4a2a68 70439a 9a68c8 c79af0','trim')),swirl='07030f 140826 2a0f4a 4a1c78 6f2fa8 8f4fd0 5fb06a 9df08a d8ffb8',arms=3,tw=2.3,glow=(.55,1,.45),sky=((.008,.012,.02),(.03,.06,.05)),key=(.55,.7,1)),
 sea=dict(tiles=dict(a=('1f4f4c 2c6a64 3d877e 57a497 7cc2b0','brick'),b=('16343f 1f4a58 2b6272 3d7f8e 59a0aa','rock'),floor=('8a7a55 a08f64 b6a576 c9b98a d8cba0','rock'),trim=('7a5518 b58428 e0b23f f7d873 fff2b0','trim')),swirl='020714 041430 07285a 0b4688 126fb0 1f9fd0 4accdf 9af0ee e6ffff',arms=4,tw=2.0,glow=(.35,.85,1),sky=((.004,.02,.045),(.012,.09,.13)),key=(.5,.85,1)),
 dungeon=dict(tiles=dict(a=('17171d 212129 2d2d37 3b3b47 4b4b59','brick'),b=('0f0f14 191920 24242c 303039 3d3d48','rock'),floor=('16161c 202028 2b2b34 373741 454551','brick'),trim=('5a3c10 91661c c4922f ecc257 ffeaa0','trim')),swirl='060104 180409 330810 5c0f16 8e1c1a c23a1c ee7424 ffb347 fff0b8',arms=3,tw=2.8,glow=(1,.45,.15),sky=((.006,.005,.01),(.035,.015,.02)),key=(.65,.7,1)))[K]
for n,(p,k) in C['tiles'].items(): tile(n,p,k)
vortex('swirl',C['swirl'],C['arms'],C['tw'])
MAT={n:pixel(n,f'{S}/{K}_t/{n}.png',rough=.35 if n=='trim' else .85,metal=.7 if n=='trim' and K!='forest' else 0,alpha=False,**(dict(emit=f'{S}/{K}_t/{n}.png',strength=.7) if n=='trim' and K=='forest' else {})) for n in C['tiles']}
MAT['swirl']=pixel('swirl',f'{S}/{K}_t/swirl.png',rough=1,alpha=False,emit=f'{S}/{K}_t/swirl.png',strength=2.6); MAT['glow']=flat('glow',C['glow'],emit=9); MAT['lamp']=flat('lamp',(1,.62,.25),emit=14)
BUF={}
def box(m,c,s,Q=None):
    c=Vector(c); Q=Q or Matrix.Identity(3); h=[v/2 for v in s]; b=BUF.setdefault(m,([],[],[]))
    for q,w,t in(([(-1,-1,1),(1,-1,1),(1,-1,-1),(-1,-1,-1)],s[0],s[2]),([(1,1,1),(-1,1,1),(-1,1,-1),(1,1,-1)],s[0],s[2]),([(1,-1,1),(1,1,1),(1,1,-1),(1,-1,-1)],s[1],s[2]),([(-1,1,1),(-1,-1,1),(-1,-1,-1),(-1,1,-1)],s[1],s[2]),([(-1,1,1),(1,1,1),(1,-1,1),(-1,-1,1)],s[0],s[1]),([(-1,-1,-1),(1,-1,-1),(1,1,-1),(-1,1,-1)],s[0],s[1])):
        u,v=random.randrange(16)/16,random.randrange(16)/16; n=len(b[0]); b[0].extend(c+Q@Vector([k[i]*h[i] for i in range(3)]) for k in q); b[1].append((n,n+1,n+2,n+3)); b[2].extend(((u,v+t),(u+w,v+t),(u+w,v),(u,v)))
rz=lambda x,y,z:Matrix.Rotation(math.radians(z),3,'Z')@Matrix.Rotation(math.radians(x),3,'X')@Matrix.Rotation(math.radians(y),3,'Y')
CZ=4.55; RI,RO=3.0,4.0; H=.5
for i in range(-10,11):               # the ring: half-block cubes, so it is round but still Minecraft
    for j in range(-10,11):
        x,z=i*H,j*H; r=math.hypot(x,z)
        if RI-.1<=r<RO+.05:
            inner=r<RI+.42; m='trim' if inner else 'a'
            if K=='forest' and not inner and random.random()<.33: m='b'
            if K!='forest' and not inner and random.random()<.18: m='b'
            d=1.5 if not inner else 1.1; box(m,(x,0,CZ+z),(H,d,H))
            if K=='forest' and not inner and random.random()<.3: a=math.atan2(z,x); box('a',(x+.3*math.cos(a),random.choice((-.5,.4)),CZ+z+.3*math.sin(a)),(.4,.5,.4))
for k in range(8):                    # eight key stones with a light
    a=k*math.pi/4+math.pi/8; Q=Matrix.Rotation(-a,3,'Y'); p=Vector((math.cos(a),0,math.sin(a))); c=Vector((0,0,CZ))+p*3.62; box('trim',c,(1.15,1.8,.8),Q); box('glow',c+Vector((0,-.93,0)),(.42,.12,.42),Q)
me=bpy.data.meshes.new('swirl'); n=64; me.from_pydata([(RI*1.02*math.cos(t*math.tau/n),0.05,CZ+RI*1.02*math.sin(t*math.tau/n)) for t in range(n)],[],[tuple(range(n))]); uv=me.uv_layers.new()
for l in me.loops: v=me.vertices[l.vertex_index].co; uv.data[l.index].uv=(v.x/RI/2.1+.5,(v.z-CZ)/RI/2.1+.5)
me.materials.append(MAT['swirl']); bpy.context.scene.collection.objects.link(bpy.data.objects.new('swirl',me))
for _ in range(34):                   # sparks drawn out of the portal
    a=random.random()*math.tau; r=random.random()**.5*3.6; e=random.choice((.07,.1,.15)); box('glow',(r*math.cos(a),-.5-3*random.random(),CZ+r*math.sin(a)),(e,e,e),rz(20,30,random.random()*90))
for k,(w,d) in enumerate(((9.5,5.6),(7.5,4.0),(5.5,2.6))): box('a' if k%2 else 'b',(0,-.2,.2+k*.36),(w,d,.4)); box('trim',(0,-.2-d/2-.01,.36+k*.36),(w+.04,.06,.1))
for x in range(-15,16):
    for y in range(-9,16):
        z=random.choice((0,0,0,.02,-.04)); box('floor' if random.random()<.8 else 'b',(x+.5,y+.5,-.5+z),(1,1,1))
def tree(x,y,h,w):
    for z in range(h): box('a',(x+random.uniform(-.1,.1),y,z+.5),(w,w,1.02))
    for a in range(0,360,60): Q=rz(0,0,a); box('a',Vector((x,y,.4))+Q@Vector((w*.75,0,0)),(w*.9,.5,.8),Q)
    for _ in range(26): box('b',(x+random.uniform(-2.4,2.4),y+random.uniform(-2,2),h-1+random.uniform(-.8,2.2)),(random.choice((1,1.5,2)),)*2+(1,))
if K=='forest':
    for x,y,h,w in((-8.4,3,9,1.5),(8.6,2,10,1.6),(-11.5,8,12,2),(4.6,11,12,1.6),(-4.4,12,13,1.8),(12,9,12,2)): tree(x,y,h,w)
    for x,y,s in((-5.4,-3.2,.8),(-6.3,-2.3,.55),(5.7,-3.0,.7),(6.6,-1.8,1),(4.9,-4.2,.45)): box('floor',(x,y,s*.5),(.25*s,.25*s,s)); box('trim',(x,y,s*1.1),(s,s,.35*s)); box('glow',(x,y,s*.9),(.6*s,.6*s,.08))
    for a in range(200,341,20):
        p=Vector((math.cos(math.radians(a))*4.2,-.9,CZ+math.sin(math.radians(a))*4.2)); box('b',p,(.5,.3,.9))
if K=='sea':
    for s in(-1,1):
        for x,y,h in((6.6,1.2,7),(9.6,5,9)):
            for z in range(h): box('a',(s*x,y,z+.5),(1.2,1.2,1))
            box('trim',(s*x,y,h+.15),(1.6,1.6,.3)); box('glow',(s*x,y,h+.75),(.7,.7,.7))
    cor=[flat(f'c{i}',c,.8) for i,c in enumerate(((.75,.13,.3),(.85,.42,.1),(.45,.16,.6)))]
    for i,m in enumerate(cor): MAT[f'c{i}']=m
    for x,y in((-5.6,-3),(5.4,-3.4),(6.7,-2.2),(-7,-1.6),(-4.6,-4.3)):
        m=f'c{random.randrange(3)}'
        for _ in range(11): e=random.uniform(.2,.4); box(m,(x+random.uniform(-.5,.5),y+random.uniform(-.4,.4),random.uniform(.1,1.3)),(e,e,random.uniform(.3,.8)))
if K=='dungeon':
    for s in(-1,1):
        for x,y,h in((6.8,1.2,10),(10.4,5,12)):
            for z in range(h): box('a',(s*x,y,z+.5),(1.5+.2*(z%4==0),1.5+.2*(z%4==0),1))
            box('trim',(s*x,y-.82,3.4),(.5,.12,.9)); box('lamp',(s*x,y-1.0,4.1),(.3,.3,.4))
        for k in range(9): box('trim',(s*(6.3-.32*k),.2,8.8-.26*k-.12*math.sin(k/8*math.pi)),(.42,.14,.2) if k%2 else (.42,.2,.12),rz(0,s*38,0))
    for x in range(-15,16):
        for z in range(0,15): box('b' if random.random()<.4 else 'a',(x+.5,12+random.choice((0,.15,-.1)),z+.5),(1,1,1))
for m,(v,f,u) in BUF.items():
    me=bpy.data.meshes.new(m); me.from_pydata(v,[],f); l=me.uv_layers.new(); l.data.foreach_set('uv',[c for p in u for c in p]); me.materials.append(MAT[m]); bpy.context.scene.collection.objects.link(bpy.data.objects.new(m,me))
w=bpy.data.worlds.new('w'); bpy.context.scene.world=w; w.use_nodes=True; w.node_tree.nodes['Background'].inputs[0].default_value=(*C['sky'][1],1); w.node_tree.nodes['Background'].inputs[1].default_value=.9
light('AREA',(-9,-9,13),C['key'],1500,5,at=(0,0,4)); light('AREA',(9,9,13),C['key'],2100,5,at=(0,0,4)); light('POINT',(0,-2.2,CZ),C['glow'],420,1.6); light('AREA',(8,-14,5),(1,.8,.6),260,6,at=(0,0,3))
if K=='dungeon': [light('POINT',(s*6.8,-.6,4.3),(1,.5,.2),160,.3) for s in(-1,1)]
camera((3.6,-17.5,5.2),(0,0,4.25),36); s=bpy.context.scene; s.view_settings.look='AgX - Medium High Contrast'; setup(PX,PX,SPP,f'{S}/{K}.png'); bpy.ops.render.render(write_still=True)
