"""The Veldanava screen's hall and everything in it, made of cubes in Blender.
hall.py <folder> back|front <width> <samples>: the hall in two layers, the wings beat between them: back = the wall, front = everything else with Veldanava's body (<layer>_r.png, and <layer>_d.png: how far away each point is, for the mist)
with EMPTY=1 in the environment: the hall without him, for the guests (guest.py)
hall.py <folder> parts <samples>: the parts that move in the game, their light baked into their own picture: parts.png, wing.png and parts.bin (read by client/nameless/hall/HallMesh)"""
import sys, os, math, random, struct, bpy, numpy as np
from mathutils import Matrix, Vector
from PIL import Image
sys.path.insert(0,os.path.dirname(os.path.abspath(__file__))); from geo import pixel, flat, camera, light, setup; import dragon as D
S,MODE=sys.argv[1:3]
random.seed(11); bpy.ops.wm.read_factory_settings(use_empty=True)
P=lambda n,**k: pixel(n,f'{S}/{n}.png',alpha=False,**k)
MAT={n:P(n,rough=r,metal=m) for n,r,m in(('scale',.42,.15),('scale_dark',.45,.15),('belly',.5,.1),('horn',.32,.75),('claw',.3,.1),('brick',.85,0),('slab',.7,0),('pillar',.85,0),('stone',.9,0),('gold',.3,.85),('bone',.7,0),('cloth',.95,0))}
MAT['wall']=MAT['brick']
MAT['wing']=pixel('wing',f'{S}/wing.png',rough=.6,alpha=False,emit=f'{S}/wing_e.png',strength=1.6)
MAT['flame']=flat('flame',(1,.5,.14),emit=16); MAT['core']=flat('core',(1,.85,.5),emit=22); MAT['dark']=flat('dark',(.012,.013,.02),.95)
WALL=[]; WINGS=[]; SKINS={}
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
# ------------------------------------------------ the dragon's body; its skin is painted by dragon.py
BODY=D.body()
def limb(m,p,n,r0,r1,over=1.3):          # the wings: part arm0 (left) and arm1 (right)
    q=spline(p,n)
    for i in range(n): d=q[i+1]-q[i]; r=r0+(r1-r0)*(i+.5)/n; WINGS.append(D.Cube(ARM,m,(q[i]+q[i+1])/2,(r,d.length*over,r),frame(d),plain=r<.5))
for s in(-1,1):
    ARM=f'arm{(s+1)//2}'; V=lambda x,y,z:Vector((s*x,y,z)); sh,el,wr=V(1.7,6.8,6.2),V(4.3,8.2,9.6),V(6.6,7.4,13.2)
    limb('scale',[sh,(sh+el)/2+V(0,.3,.2),el],3,1.25,.95,1.15); limb('scale',[el,(el+wr)/2,wr],3,.9,.65,1.15); WINGS.append(D.Cube(ARM,'blue',el,(1.15,1.15,1.15),E3(0,s*30,0),plain=True)); WINGS.append(D.Cube(ARM,'gold',wr+V(-.1,-.2,.8),(.3,.3,1.5),E3(0,s*14,0),plain=True)); WINGS.append(D.Cube(ARM,'gold',wr+V(.05,-.2,1.7),(.18,.18,.8),E3(0,s*26,0),plain=True))
    T=[V(15.6,6.4,14.6),V(16.2,5.6,9.8),V(13.4,5.0,5.4),V(9.2,5.0,2.6)]; ctl=[V(11,8.0,15.2),V(12.2,7.0,12.2),V(10.6,6.6,9.4),V(8.3,6.6,7.6)]
    for c,t in zip(ctl,T): limb('blue',[wr,c,t],7,.42,.14,1.12)
    fin=[spline([wr,c,t],9) for c,t in zip(ctl,T)]
    for t,c in zip(T,ctl): WINGS.append(D.Cube(ARM,'gold',t+(t-c).normalized()*.25,(.13,.6,.13),frame(t-c),plain=True))
    inner=spline([wr,el,sh,V(2.2,7,3.6),V(3.4,6.6,1.6)],9); fin.append(inner)
    for a,b in zip(fin,fin[1:]):
        n=9; m=5; tip=(a[-1]+b[-1])/2; pull=(wr-tip)*.24; G=[]
        for i in range(n+1):
            row=[]
            for j in range(m+1):
                f=j/m; p=a[i].lerp(b[i],f)+pull*(4*f*(1-f))*(i/n)**2+Vector((0,.55*4*f*(1-f)*(i/n),0)); row.append(p)
            G.append(row)
        for i in range(n):
            for j in range(m):
                SKINS.setdefault('skin'+ARM[3:],[]).append([G[i][j],G[i][j+1],G[i+1][j+1],G[i+1][j]])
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
        box('wall',(x+.5,12.5+random.choice((0,0,.12,-.1)),z+.5),(1,1,1))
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
# ------------------------------------------------ painted cubes: the body in the hall, or the moving parts
def painted(cubes,name):
    P,F=D.atlas(cubes); Image.fromarray(P).save(f'{S}/{name}_skin.png'); H,W=P.shape[:2]; m=pixel(name,f'{S}/{name}_skin.png',rough=.5,alpha=False,emit=f'{S}/{name}_skin.png',strength=0); g=m.copy(); g.name=name+'_glow'; g.node_tree.nodes['Principled BSDF'].inputs['Emission Strength'].default_value=1.1; return P,F,m,g
# the corners run clockwise; Blender wants them the other way round, or the light is baked on the inside
def mesh(name,faces,W,H,m,g,at=Vector((0,0,0)),R=Matrix.Identity(3)):
    me=bpy.data.meshes.new(name); me.from_pydata([at+R@p for _,q,_ in faces for p in q[::-1]],[],[tuple(range(i*4,i*4+4)) for i in range(len(faces))]); l=me.uv_layers.new(); l.data.foreach_set('uv',[c for _,_,(x,y,w,h) in faces for c in(x/W,1-(y+h)/H,(x+w)/W,1-(y+h)/H,(x+w)/W,1-y/H,x/W,1-y/H)])
    me.materials.append(m); me.materials.append(g); me.polygons.foreach_set('material_index',[c.mat in('eye','gem') for c,_,_ in faces]); o=bpy.data.objects.new(name,me); bpy.context.scene.collection.objects.link(o); return o
def skins(layer=None):          # the wings' stars; in wing.png the left wing has the left half
    for n,Q in SKINS.items():
        me=bpy.data.meshes.new(n); me.from_pydata([p for q in Q for p in q],[],[tuple(range(i*4,i*4+4)) for i in range(len(Q))]); l=me.uv_layers.new(name='tile'); l.data.foreach_set('uv',[c for q in Q for v in q for c in(v.x*.062+.5,v.z*.062)]); l.active_render=True
        b=me.uv_layers.new(name='bake'); b.data.foreach_set('uv',[c for q in Q for v in q for c in WUV(v)]); me.uv_layers.active=b; me.materials.append(MAT['wing']); o=bpy.data.objects.new(n,me); bpy.context.scene.collection.objects.link(o); yield n,o
WUV=lambda v:((v.x+17.5)/35,(v.z-.5)/16.5)
if MODE!='parts' and not os.environ.get('EMPTY'):
    P,F,m,g=painted(BODY+WINGS+[D.Cube('f',c.mat,c.c+Vector(D.KNUCKLE[int(c.part[6:])]),c.s,plain=True) for c in D.fingers()],'body'); mesh('body',[f for f in F if f[0].part=='body'],P.shape[1],P.shape[0],m,g)
    mesh('moving',[f for f in F if f[0].part!='body'],P.shape[1],P.shape[0],m,g).visible_camera=False          # what moves only throws its shadow here
    for _,o in skins(): o.visible_camera=False
if MODE!='parts':
    for m,(v,f,u) in BUF.items():
        me=bpy.data.meshes.new(m); me.from_pydata(v,[],f); l=me.uv_layers.new(); l.data.foreach_set('uv',[c for p in u for c in p]); me.materials.append(MAT[m]); o=bpy.data.objects.new(m,me); bpy.context.scene.collection.objects.link(o); o.visible_camera=(m=='wall')==(MODE=='back')
    if MODE=='back' and 'body' in bpy.data.objects: bpy.data.objects['body'].visible_camera=False
# ------------------------------------------------ light: a cold moon behind, warm candles below
light('AREA',(-3,17,17),(.62,.76,1),5200,7,at=(0,2,7)); light('AREA',(9,15,14),(.5,.66,1),2300,5,at=(2,4,7)); light('AREA',(-9,-12,12),(.55,.68,1),950,7,at=(0,2,6)); light('AREA',(8,-13,7),(1,.74,.5),260,6,at=(0,0,6)); light('POINT',(0,-3.6,4.4),(1,.6,.28),110,.8); light('SPOT',(-7,-11,13.5),(.86,.92,1),3600,1.2,at=(0,-2.5,8.6),spot_size=math.radians(40),spot_blend=.9)
s=bpy.context.scene; w=bpy.data.worlds.new('w'); s.world=w; w.use_nodes=True; w.node_tree.nodes['Background'].inputs[0].default_value=(.05,.075,.15,1); w.node_tree.nodes['Background'].inputs[1].default_value=.45; 
s.view_settings.view_transform='AgX'; s.view_settings.look='AgX - Medium High Contrast'
if MODE!='parts':
    WID,SPP=int(sys.argv[3]),int(sys.argv[4]); HEI=WID*9//16; camera((0,-20.2,3.7),(0,0,5.0),25*480/512); s.render.film_transparent=True       # 512 x 288 menu units: a little more than the screen
    setup(WID,HEI,SPP,f'{S}/{MODE}_r.png'); s.render.image_settings.color_mode='RGBA'; bpy.ops.render.render(write_still=True)
    d=bpy.data.materials.new('d'); d.use_nodes=True; nt=d.node_tree; e=nt.nodes.new('ShaderNodeEmission'); c=nt.nodes.new('ShaderNodeCameraData'); k=nt.nodes.new('ShaderNodeMath'); k.operation='DIVIDE'; k.inputs[1].default_value=50
    nt.links.new(c.outputs['View Z Depth'],k.inputs[0]); nt.links.new(k.outputs[0],e.inputs['Color']); nt.links.new(e.outputs[0],nt.nodes['Material Output'].inputs[0])
    s.view_layers[0].material_override=d; s.view_settings.view_transform='Raw'; s.view_settings.look='None'; setup(WID,HEI,4,f'{S}/{MODE}_d.png'); s.cycles.use_denoising=False; bpy.ops.render.render(write_still=True)
else:
    D.TILES.update({n:np.array(Image.open(f'{S}/{n}.png').convert('RGB'),float) for n in('slab','stone','pillar','gold','horn')}); P,F,m,g=painted(D.head()+D.neck()+D.fingers()+WINGS+D.stand()+D.stand(True),'parts'); H,W=P.shape[:2]; setup(64,64,int(sys.argv[3]),f'{S}/x.png')
    pic=bpy.data.images.new('parts',W*2,H*2,float_buffer=True)
    for q in(m,g): t=q.node_tree.nodes.new('ShaderNodeTexImage'); t.image=pic; q.node_tree.nodes.active=t
    pts=D.spline(D.NECK_REST,D.NECK); names=list(dict.fromkeys(c.part for c,_,_ in F)); O={}
    for n in names:                    # each part lies where it rests in the hall and is lit alone: nothing black where two parts meet
        at,R=(Vector((0,-7.2,0)),Matrix.Identity(3)) if n[:4]=='base' else (Vector((0,-7.5,3.02)),Matrix.Identity(3)) if n[:5]=='frame' else (Vector(D.KNUCKLE[int(n[6:])]),Matrix.Identity(3)) if n[:6]=='finger' else (Vector((0,0,0)),Matrix.Identity(3)) if n[:3]=='arm' else (pts[-1],E3(24,0,-10)); 
        if n[:4]=='neck': i=int(n[4:]); a,b=pts[i],pts[i+1]; at,R=(a+b)/2,frame(b-a,(0,1-(i+.5)/D.NECK,.2+(i+.5)/D.NECK))
        O[n]=mesh(n,[f for f in F if f[0].part==n],W,H,m,g,at,R)
    light('POINT',(0,-10.2,4.6),(.95,.85,.8),42,.5); s.render.bake.margin=2; s.render.bake.use_clear=False
    wpic=bpy.data.images.new('wing_bake',1024,512,float_buffer=True); nt=MAT['wing'].node_tree; t=nt.nodes.new('ShaderNodeTexImage'); t.image=wpic; nt.nodes.active=t; O.update(skins())
    for n,o in O.items():
        for q in O.values(): q.hide_render=q is not o; q.select_set(q is o)
        bpy.context.view_layer.objects.active=o; bpy.ops.object.bake(type='COMBINED')
    s.render.image_settings.color_mode='RGB'; pic.save_render(f'{S}/parts.png',scene=s); wpic.save_render(f'{S}/wing_bake.png',scene=s)
    with open(f'{S}/parts.bin','wb') as o:          # per part: its name, how many squares, and per square four corners x y z u v
        o.write(struct.pack('>i',len(names)+len(SKINS))); total=0
        for n in names:
            Q=[]
            for c,q,(x,y,w,h) in F:
                if c.part!=n: continue
                e=.25; nu,nv=max(1,math.ceil((q[1]-q[0]).length/1.15)),max(1,math.ceil((q[3]-q[0]).length/1.15)); at=lambda i,j:(q[0].lerp(q[1],i/nu)).lerp(q[3].lerp(q[2],i/nu),j/nv)       # big faces in pieces: the game bends pictures on slanted squares
                U=lambda i:(x+e/2+(w-e)*i/nu)/W; T=lambda j:(y+e/2+(h-e)*j/nv)/H
                for i in range(nu):
                    for j in range(nv): Q.append([(*at(a,b),U(a),T(b)) for a,b in((i,j),(i,j+1),(i+1,j+1),(i+1,j))])
            b=n.encode(); o.write(struct.pack('>h',len(b))+b+struct.pack('>i',len(Q))); total+=len(Q); [o.write(struct.pack('>5f',*p)) for k in Q for p in k]
        for n,Q in SKINS.items(): b=n.encode(); o.write(struct.pack('>h',len(b))+b+struct.pack('>i',len(Q))); total+=len(Q); [o.write(struct.pack('>5f',*p,WUV(p)[0],1-WUV(p)[1])) for q in Q for p in q]
        print('squares',total,'picture',W*2,H*2)
