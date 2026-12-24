import bpy,sys,json,math,random,os
from math import sin,cos,pi,tau
from mathutils import Vector,Matrix,Euler
from bpy_extras.object_utils import world_to_camera_view
A=sys.argv[sys.argv.index("--")+1:]; NAMES=A[0].split(","); OUT=os.path.abspath(A[1]); NF=int(A[2]); ONLY=[int(x) for x in A[3].split(",")] if len(A)>3 else None
HERE=os.path.dirname(os.path.abspath(__file__))
GOLD=(1,.62,.14,1);PALE=(1,.74,.3,1);TEAL=(.12,.85,.9,1);VIO=(.5,.24,1,1);SKY=(.35,.66,1,1);RED=(1,.13,.1,1);GRN=(.2,1,.4,1);ORG=(1,.33,.05,1);WHT=(1,1,1,1)
def seg(t,a,b): return max(0.,min(1.,(t-a)/(b-a)))
def ease(x): return x*x*(3-2*x)
def out(x): return 1-(1-x)**3
def pulse(t,a,b,c,d): return ease(seg(t,a,b))*(1-ease(seg(t,c,d)))
def al(c,a): return (c[0],c[1],c[2],a)
def lerp(a,b,t): return Vector(a).lerp(Vector(b),t)
S=None; C=None
def reset():
    global S,C,MAT,MESH
    bpy.ops.wm.read_factory_settings(use_empty=True); S=bpy.context.scene; C=S.collection; MAT={}; MESH={}
    S.render.engine='BLENDER_EEVEE'; S.eevee.taa_render_samples=12; S.render.resolution_x=640; S.render.resolution_y=400; S.view_settings.view_transform='Standard'
    S.render.image_settings.file_format='PNG'; S.render.image_settings.compression=15
    w=bpy.data.worlds.new("w"); S.world=w; w.use_nodes=True; b=w.node_tree.nodes.get("Background") or w.node_tree.nodes.new("ShaderNodeBackground"); b.inputs[0].default_value=(.20,.32,.62,1); b.inputs[1].default_value=1.0
    l=bpy.data.lights.new("sun",'SUN'); l.energy=2.6; l.color=(1,.9,.76); l.angle=.05; o=bpy.data.objects.new("sun",l); o.rotation_euler=(.85,.25,.6); C.objects.link(o)
    c=bpy.data.cameras.new("cam"); c.lens=45; o=bpy.data.objects.new("cam",c); C.objects.link(o); S.camera=o; cam((2.6,-11.2,4.9),(0,0,1.25))
def cam(p,look): S.camera.location=p; S.camera.rotation_euler=(Vector(look)-Vector(p)).to_track_quat('-Z','Y').to_euler()
def mat(k,tex=None):
    key=k+(tex or "")
    if key in MAT: return MAT[key]
    m=bpy.data.materials.new(key); m.use_nodes=True; n=m.node_tree.nodes; L=m.node_tree.links; n.clear(); o=n.new("ShaderNodeOutputMaterial"); oi=n.new("ShaderNodeObjectInfo")
    if k=="solid":
        p=n.new("ShaderNodeBsdfPrincipled"); p.inputs["Roughness"].default_value=.85; L.new(oi.outputs["Color"],p.inputs["Base Color"]); L.new(p.outputs[0],o.inputs[0])
    elif k=="glow":     # lit from the side a little, so a glowing thing still has a round form
        e=n.new("ShaderNodeEmission"); lw=n.new("ShaderNodeLayerWeight"); lw.inputs[0].default_value=.35; mx=n.new("ShaderNodeMix"); mx.data_type='RGBA'; mx.blend_type='MIX'
        L.new(lw.outputs["Facing"],mx.inputs[0]); wh=n.new("ShaderNodeMix"); wh.data_type='RGBA'; wh.inputs[0].default_value=.15; L.new(oi.outputs["Color"],wh.inputs[6]); wh.inputs[7].default_value=(1,1,1,1)
        L.new(wh.outputs[2],mx.inputs[6]); L.new(oi.outputs["Color"],mx.inputs[7]); L.new(mx.outputs[2],e.inputs[0]); g2=n.new("ShaderNodeNewGeometry"); d2=n.new("ShaderNodeVectorMath"); d2.operation='DOT_PRODUCT'; d2.inputs[1].default_value=Vector((-.45,-.4,.8)).normalized(); L.new(g2.outputs["Normal"],d2.inputs[0]); m2=n.new("ShaderNodeMapRange"); L.new(d2.outputs["Value"],m2.inputs[0]); m2.inputs[1].default_value=-.5; m2.inputs[2].default_value=.95; m2.inputs[3].default_value=.32; m2.inputs[4].default_value=1.12; L.new(m2.outputs[0],e.inputs[1]); L.new(e.outputs[0],o.inputs[0])   # light side and dark side: solid, not painted
    elif k=="shell":    # a real ball of glass: clear in the middle, bright at the rim, a shine on the lit side
        e=n.new("ShaderNodeEmission"); tr=n.new("ShaderNodeBsdfTransparent"); ms=n.new("ShaderNodeMixShader"); lw=n.new("ShaderNodeLayerWeight"); lw.inputs[0].default_value=.5
        pw=n.new("ShaderNodeMath"); pw.operation='POWER'; pw.inputs[1].default_value=2.2; L.new(lw.outputs["Facing"],pw.inputs[0])
        ge=n.new("ShaderNodeNewGeometry"); dt=n.new("ShaderNodeVectorMath"); dt.operation='DOT_PRODUCT'; dt.inputs[1].default_value=Vector((-.45,-.62,.64)).normalized(); L.new(ge.outputs["Normal"],dt.inputs[0])
        sp=n.new("ShaderNodeMath"); sp.operation='POWER'; sp.use_clamp=True; sp.inputs[1].default_value=95; ab=n.new("ShaderNodeMath"); ab.operation='MAXIMUM'; ab.inputs[1].default_value=0; L.new(dt.outputs["Value"],ab.inputs[0]); L.new(ab.outputs[0],sp.inputs[0])
        ad=n.new("ShaderNodeMath"); ad.operation='MULTIPLY_ADD'; ad.inputs[1].default_value=.85; ad.inputs[2].default_value=.06; L.new(pw.outputs[0],ad.inputs[0])
        a2=n.new("ShaderNodeMath"); a2.operation='ADD'; L.new(ad.outputs[0],a2.inputs[0]); L.new(sp.outputs[0],a2.inputs[1]); a3=n.new("ShaderNodeMath"); a3.operation='MULTIPLY'; a3.use_clamp=True; L.new(a2.outputs[0],a3.inputs[0]); L.new(oi.outputs["Alpha"],a3.inputs[1])
        mx=n.new("ShaderNodeMix"); mx.data_type='RGBA'; L.new(sp.outputs[0],mx.inputs[0]); L.new(oi.outputs["Color"],mx.inputs[6]); mx.inputs[7].default_value=(1,1,1,1); L.new(mx.outputs[2],e.inputs[0]); e.inputs[1].default_value=1.1
        L.new(a3.outputs[0],ms.inputs[0]); L.new(tr.outputs[0],ms.inputs[1]); L.new(e.outputs[0],ms.inputs[2]); L.new(ms.outputs[0],o.inputs[0]); m.surface_render_method='BLENDED'; m.use_backface_culling=True
    elif k=="band":     # the spoken rule, written on a solid ribbon
        i=n.new("ShaderNodeTexImage"); i.image=bpy.data.images.load(f"{HERE}/tex/{tex}.png",check_existing=True); i.image.colorspace_settings.name='Non-Color'; e=n.new("ShaderNodeEmission"); mx=n.new("ShaderNodeMix"); mx.data_type='RGBA'
        L.new(i.outputs[0],mx.inputs[0]); mx.inputs[6].default_value=(.012,.016,.06,1); L.new(oi.outputs["Color"],mx.inputs[7]); ge=n.new("ShaderNodeNewGeometry")
        uv=n.new("ShaderNodeUVMap"); sx=n.new("ShaderNodeSeparateXYZ"); cx=n.new("ShaderNodeCombineXYZ"); f1=n.new("ShaderNodeMath"); f1.operation='MULTIPLY_ADD'; f1.inputs[1].default_value=-2; f1.inputs[2].default_value=1; f2=n.new("ShaderNodeMath"); f2.operation='MULTIPLY'   # turn the writing round on the inside, so both sides can be read
        L.new(uv.outputs[0],sx.inputs[0]); L.new(ge.outputs["Backfacing"],f1.inputs[0]); L.new(sx.outputs[0],f2.inputs[0]); L.new(f1.outputs[0],f2.inputs[1]); L.new(f2.outputs[0],cx.inputs[0]); L.new(sx.outputs[1],cx.inputs[1]); L.new(cx.outputs[0],i.inputs[0])
        mr=n.new("ShaderNodeMapRange"); L.new(ge.outputs["Backfacing"],mr.inputs[0]); mr.inputs[3].default_value=1.15; mr.inputs[4].default_value=.3
        L.new(mx.outputs[2],e.inputs[0]); L.new(mr.outputs[0],e.inputs[1]); L.new(e.outputs[0],o.inputs[0])
    MAT[key]=m; return m
def ob(me,m,col=WHT,loc=(0,0,0),scale=1,parent=None,rot=(0,0,0)):
    o=bpy.data.objects.new("o",me); C.objects.link(o)
    if not me.materials: me.materials.append(None)
    o.material_slots[0].link='OBJECT'; o.material_slots[0].material=mat(m) if isinstance(m,str) else m
    o.color=col; o.visible_shadow=(m if isinstance(m,str) else m.name).split('.')[0] in('solid','g'); o.location=loc; o.scale=(scale,)*3 if isinstance(scale,(int,float)) else scale; o.rotation_euler=rot; o.parent=parent; return o
def mesh(k,build):
    if k not in MESH: MESH[k]=build(); 
    return MESH[k]
def frompy(v,f,smooth=False,uv=None):
    m=bpy.data.meshes.new("m"); m.from_pydata(v,[],f); 
    if smooth: m.polygons.foreach_set("use_smooth",[True]*len(m.polygons))
    if uv: l=m.uv_layers.new(); [setattr(l.data[i],"uv",u) for i,u in enumerate(uv)]
    m.update(); return m
def cube_me(): 
    v=[(x,y,z) for x in(-.5,.5) for y in(-.5,.5) for z in(-.5,.5)]; return frompy(v,[(0,1,3,2),(4,6,7,5),(0,4,5,1),(2,3,7,6),(0,2,6,4),(1,5,7,3)])
def box(size,loc,col,m="solid",parent=None,rot=(0,0,0)): return ob(mesh("cube",cube_me),m,col,loc,size,parent,rot)
def ball_me(top=pi,n=48,k=24,bot=0,l0=0,l1=tau):
    v=[];f=[]
    for i in range(k+1):
        a=bot+(top-bot)*i/k
        for j in range(n+1): b=l0+(l1-l0)*j/n; v.append((sin(a)*cos(b),sin(a)*sin(b),cos(a)))
    for i in range(k):
        for j in range(n): p=i*(n+1)+j; f.append((p,p+n+1,p+n+2,p+1))
    return frompy(v,f,True)
def orb(col,loc=(0,0,0),r=1,parent=None): return ob(mesh("ball",ball_me),"shell",col,loc,r,parent)
def dome(col,loc,r): return ob(mesh("dome",lambda:ball_me(pi/2)),"shell",col,loc,r)
def core(col,loc=(0,0,0),r=.2,parent=None): return ob(mesh("ball",ball_me),"glow",col,loc,r,parent)
def torus(r,col,loc=(0,0,0),thick=.03,parent=None,rot=(0,0,0)):
    def b():
        v=[];f=[];n,k=72,8
        for i in range(n):
            for j in range(k): a,c=tau*i/n,tau*j/k; v.append(((1+thick/r*cos(c))*cos(a),(1+thick/r*cos(c))*sin(a),thick/r*sin(c)))
        for i in range(n):
            for j in range(k): f.append((i*k+j,((i+1)%n)*k+j,((i+1)%n)*k+(j+1)%k,i*k+(j+1)%k))
        return frompy(v,f,True)
    return ob(mesh(f"t{thick/r:.4f}",b),"glow",col,loc,r,parent,rot)
def band(name,r,h,col,loc=(0,0,0),rot=(0,0,0),parent=None,rep=None):
    im=bpy.data.images.load(f"{HERE}/tex/{name}.png",check_existing=True); asp=im.size[0]/im.size[1]; n=96; q=rep or max(1,round(tau*r/(h*asp)))
    v=[];f=[];uv=[]
    for i in range(n+1): a=tau*i/n; v+=[(r*cos(a),r*sin(a),-h/2),(r*cos(a),r*sin(a),h/2)]
    for i in range(n): f.append((2*i,2*i+2,2*i+3,2*i+1)); u0,u1=q*i/n,q*(i+1)/n; uv+=[(u0,0),(u1,0),(u1,1),(u0,1)]
    o=ob(frompy(v,f,True,uv),mat("band",name),col,loc,1,parent,rot); return o
class Gyro:            # two or three written rings that turn on their own tilt, like the number rings of the time magic
    def __init__(s,name,r,col,n=2,h=None): s.p=bpy.data.objects.new("g",None); C.objects.link(s.p); s.b=[band(name,r*(1.12+.1*i),h or r*.24,col,parent=s.p) for i in range(n)]; s.k=[(.45,.0),(-.62,1.1),(1.25,2.2)]
    def set(s,loc,t,sc=1,turn=1):
        s.p.location=loc; s.p.scale=(max(sc,1e-3),)*3
        for i,b in enumerate(s.b): tl,ph=s.k[i]; b.matrix_local=Matrix.Rotation(ph,4,'Z')@Matrix.Rotation(tl,4,'X')@Matrix.Rotation(tau*t*turn*(1 if i%2==0 else -1),4,'Z')
class Field:           # area circle: solid rings that float in the air at two heights, standing teeth, a written ring on the rim. Nothing lies on the ground.
    def __init__(s,name,r,col,col2=None,h=.34,z=.16):
        s.p=bpy.data.objects.new("f",None); C.objects.link(s.p); s.z=z; s.r=r; col2=col2 or col; k=min(1.6,.75+r*.17); torus(r,col,(0,0,0),.055*k,s.p); s.up=torus(r*.8,col2,(0,0,.16*k),.035*k,s.p); s.a=bpy.data.objects.new("a",None); C.objects.link(s.a); s.a.parent=s.p
        for i in range(24):
            a=tau*i/24; hh=(.34 if i%3==0 else .17)*k; box((.09*k,.05*k,hh),(cos(a)*r*.9,sin(a)*r*.9,hh/2-.03),col2 if i%3 else col,"glow",s.a,(0,0,a))
        s.o=[]
        for i in range(4): a=tau*i/4+pi/4; e=bpy.data.objects.new("e",None); C.objects.link(e); e.parent=s.a; e.location=(cos(a)*r*.58,sin(a)*r*.58,.16*k); core(col,(0,0,0),r*.05,e); torus(r*.12,col2,(0,0,0),.028*k,e); s.o.append(e)
        s.q=bpy.data.objects.new("q",None); C.objects.link(s.q); s.q.parent=s.p
        for m in range(2):
            v=[(cos(m*pi/4+tau*i/4)*r*.78,sin(m*pi/4+tau*i/4)*r*.78,.03+.1*k*m) for i in range(4)]
            for i in range(4): p,q=Vector(v[i]),Vector(v[(i+1)%4]); d=q-p; box((d.length,.055*k,.07*k),(p+q)/2,col2,"glow",s.q,(0,0,math.atan2(d.y,d.x)))
        s.b=band(name,r*1.05,h,col,(0,0,h*.62),parent=s.p) if h else None
    def set(s,loc,t,sc=1):
        s.p.location=(loc[0],loc[1],s.z+(loc[2] if len(loc)>2 else 0)+.03*sin(tau*2*t)); s.p.scale=(max(sc,1e-3),)*3; s.a.rotation_euler.z=tau*t/4; s.q.rotation_euler.z=-tau*t/4; s.b and setattr(s.b,"rotation_euler",(0,0,tau*t/2))
        for i,e in enumerate(s.o): e.rotation_euler=(1.1*sin(tau*(t+i/4)),1.1*cos(tau*(t+i/4)),0)
class Man:
    def __init__(s,top,leg,hair,scale=1,m="solid",col=None):
        P=1.8/32; s.r=bpy.data.objects.new("man",None); C.objects.link(s.r); s.r.rotation_mode='XYZ'; s.s=scale; sk=(.78,.52,.36,1); g=lambda c:col or c; s.parts=[]
        def piv(z,x=0,y=0): e=bpy.data.objects.new("p",None); C.objects.link(e); e.parent=s.r; e.location=(y,x,z); return e
        def bx(sz,loc,c,par): b=box([k*P for k in sz],[k*P for k in loc],g(c),m,par); s.parts.append(b); return b
        s.bd=piv(12*P); bx((4,8,12),(0,0,6),top,s.bd); s.h=bpy.data.objects.new("p",None); C.objects.link(s.h); s.h.parent=s.bd; s.h.location=(0,0,12*P); bx((8,8,8),(0,0,4),sk,s.h)
        if m=="solid":
            bx((4.3,8.3,1.6),(0,0,.9),(.08,.06,.05,1),s.bd); bx((4.4,2.2,10),(0.02,0,6.6),tuple(min(1,k*1.7) for k in top[:3])+(1,),s.bd)
            bx((8.6,8.6,2.6),(0,0,7),hair,s.h); bx((3,8.6,6),(-2.9,0,4.6),hair,s.h)
            for y in(-2,2): bx((.3,1.9,1.3),(4.05,y,3.6),(1,1,1,1),s.h); bx((.36,.9,1.3),(4.08,y*.75,3.6),(.03,.03,.08,1),s.h)
        else:
            for y in(-2,2): b=box((.5*P,2*P,1.1*P),(4.2*P,y*P,4*P),WHT,"glow",s.h); s.parts.append(b)
        s.ar=[];s.lg=[]
        for y in(-1,1):
            e=bpy.data.objects.new("p",None); C.objects.link(e); e.parent=s.bd; e.location=(0,y*6*P,11*P); bx((4,4,7),(0,0,-2.5),top,e); bx((3.8,3.8,5),(0,0,-8.5),sk,e); s.ar.append(e)
            l=piv(12*P,y*2*P); bx((4,3.98,9),(0,0,-4.5),leg,l); bx((4.4,4.1,3),(.2,0,-10.5),(.06,.05,.05,1),l); s.lg.append(l)
    def set(s,loc,face=0,arm=0,arm2=0,walk=0,fall=0,lean=0,head=0,spread=0):   # face: degrees, 0 = +x. arm: 0 down, 90 forward, 180 up
        s.r.location=(loc[0],loc[1],(loc[2] if len(loc)>2 else 0)+.14*sin(min(fall,1)*pi/2)*s.s); s.r.scale=(s.s,)*3; s.r.rotation_euler=(0,-fall*pi/2,math.radians(face)); s.bd.rotation_euler=(0,lean,0); s.h.rotation_euler=(0,head,0)
        s.ar[0].rotation_euler=(-spread,-math.radians(arm),0); s.ar[1].rotation_euler=(spread,-math.radians(arm2),0); s.lg[0].rotation_euler=(0,walk,0); s.lg[1].rotation_euler=(0,-walk,0)
    def hand(s,i=0): bpy.context.view_layer.update(); return s.ar[i].matrix_world@Vector((0,0,-.62))
    def tint(s,a): 
        for p in s.parts: p.color=al(p.color,a)
you=lambda:Man((.05,.2,.55,1),(.05,.07,.16,1),(.09,.05,.03,1)); foe=lambda:Man((.55,.05,.05,1),(.12,.05,.06,1),(.02,.02,.02,1)); ally=lambda:Man((.08,.38,.14,1),(.1,.13,.08,1),(.25,.12,.04,1)); thief=lambda:Man((.2,.06,.34,1),(.05,.03,.09,1),(.6,.6,.66,1))
def ground(hole=None):
    r=random.Random(4); V=[];F=[];col=[]
    def blk(x,y,z,c,h=1):
        b=len(V); V.extend([(x+i,y+j,z-h*(1-k)) for i in(0,1) for j in(0,1) for k in(0,1)]); fs=[(0,1,3,2),(4,6,7,5),(0,4,5,1),(2,3,7,6),(0,2,6,4),(1,5,7,3)]; F.extend([tuple(b+q for q in f) for f in fs]); dirt=(.13,.075,.04)
        for i in range(6): col.append(c if i==5 or z>0 else dirt)
    for x in range(-26,28):
        for y in range(-10,26):
            if hole and hole[0]<=x<hole[1] and hole[2]<=y<hole[3]: continue
            k=r.uniform(.9,1.1); z=0
            if y>13: z=max(0,int((y-13)*.22+.9*sin(x*.3)))
            blk(x,y,z,(.075*k,.21*k,.055*k),6 if hole and abs(x)<9 and y<8 else 1+z)
    for tx,ty in((-10,15),(5,17),(-3,19),(13,14),(-17,17)):
        z0=max(0,int((ty-13)*.22+.9*sin(tx*.3)))
        for i in range(4): blk(tx,ty,z0+1+i,(.11,.06,.03))
        for i in range(-2,3):
            for j in range(-2,3):
                for q in range(3):
                    if abs(i)+abs(j)+q<5: k=r.uniform(.75,1.15); blk(tx+i,ty+j,z0+5+q,(.04*k,.13*k,.05*k))
    m=frompy(V,F); a=m.color_attributes.new("c",'FLOAT_COLOR','CORNER'); [setattr(a.data[i],"color",(*col[p.index],1)) for p in m.polygons for i in p.loop_indices]
    mt=bpy.data.materials.new("g"); mt.use_nodes=True; n=mt.node_tree; p=n.nodes.get("Principled BSDF"); p.inputs["Roughness"].default_value=1; c=n.nodes.new("ShaderNodeVertexColor"); c.layer_name="c"; n.links.new(c.outputs[0],p.inputs["Base Color"]); ob(m,mt)
class Bits:            # small glowing cubes; every path is a smooth function of t, so nothing jumps
    def __init__(s,n,col,size=.07,seed=1,m="glow"): r=random.Random(seed); s.s=size; s.o=[box(size,(0,0,-9),col,m) for _ in range(n)]; s.q=[tuple(r.random() for _ in range(5)) for _ in range(n)]
    def set(s,fn):
        for o,q in zip(s.o,s.q): p,k=fn(q); o.location=p; o.scale=(max(k,1e-3)*s.s,)*3; o.rotation_euler=(q[0]*6,q[1]*6,q[2]*6)
def burst(bits,c,t,a,b,r,up=0):
    k=seg(t,a,b)
    def f(q): 
        an=q[0]*tau; el=(q[1]-.35)*pi*.8; d=out(k)*r*(.4+.6*q[2]); return ((c[0]+cos(an)*cos(el)*d,c[1]+sin(an)*cos(el)*d,max(.05,c[2]+sin(el)*d+up*k*(1-k)*4-k*k*.8)),(1-k)*(1.4) if 0<k<1 else 0)
    bits.set(f)
def shock(o,c,t,a,b,r): k=seg(t,a,b); o.location=c; o.scale=(max(out(k)*r,1e-3),)*2+(max((1-k)*r*.9,1e-3),) if 0<k<1 else (1e-3,)*3
def sword(col,m,par=None):
    e=bpy.data.objects.new("sw",None); C.objects.link(e); e.parent=par; box((.07,.05,.28),(0,0,-.02),(.12,.06,.03,1) if m=="solid" else col,m,e); box((.12,.42,.08),(0,0,.16),(.8,.5,.1,1) if m=="solid" else col,m,e); box((.05,.15,1.15),(0,0,.76),col,m,e); box((.05,.09,.14),(0,0,1.38),col,m,e); return e
def arrow(col=(.3,.18,.08,1),tip=(.75,.78,.85,1)):
    e=bpy.data.objects.new("ar",None); C.objects.link(e); e.rotation_mode='QUATERNION'; box((.8,.05,.05),(0,0,0),col,"solid",e); box((.16,.13,.13),(.44,0,0),tip,"solid",e,(.78,0,0)); box((.2,.02,.2),(-.36,0,0),(.9,.9,.9,1),"solid",e); box((.2,.2,.02),(-.36,0,0),(.9,.9,.9,1),"solid",e); return e
def aim(o,p,d,s=1): o.location=p; o.rotation_quaternion=Vector(d).to_track_quat('X','Z'); o.scale=(max(s,1e-3),)*3
class Fire:
    def __init__(s,locs,h=.8): s.l=locs; s.h=h; r=random.Random(5); s.b=[[(box(.2,(0,0,0),c,"glow"),r.random(),r.random()*tau) for c in((1,.2,.02,1),(1,.2,.02,1),(1,.42,.04,1),(1,.42,.04,1),(1,.75,.2,1))] for _ in locs]
    def set(s,t,k=1):
        for L,bs in zip(s.l,s.b):
            kk=k(L) if callable(k) else k
            for i,(o,q,a) in enumerate(bs): h=s.h*(.55+.3*sin(tau*(2*t+q))+.12*i)*kk; rr=.22*(1-i/6); w=.24*(1-i*.1); o.location=(L[0]+cos(a+i*2.4)*rr,L[1]+sin(a+i*2.4)*rr,(L[2] if len(L)>2 else 0)+h/2); o.scale=(w*max(kk,.001),)*2+(max(h,1e-3),); o.rotation_euler.z=a
LAB={}
def E_body():
    ground(); y=you(); f=foe(); g=Gyro("body",.95,GOLD,2,.24); fl=Field("body",1.25,GOLD,PALE,0); b=Bits(26,GOLD,.08); hit=Bits(22,PALE,.1,3); sh=torus(1,PALE,thick=.05)
    def fr(t):
        w=(t*2)%1; p=pulse(w,.12,.26,.34,.6); y.set((-.6,0,0),0,arm=95*p-25*pulse(w,0,.1,.12,.2),arm2=-12,lean=.22*p); k=pulse(w,.24,.34,.5,.95); f.set((1.1+.9*k,0,0),180,arm=-30*k,arm2=-30*k,lean=-.35*k)
        g.set((-.6,0,1.02),t); fl.set((-.6,0),t); b.set(lambda q:((-.6+cos(q[0]*tau+t*2)*(.5+.4*q[1]),sin(q[0]*tau+t*2)*(.5+.4*q[1]),((q[2]+t)%1)*2.4),sin(pi*((q[2]+t)%1)))); burst(hit,(.62,0,1.3),w,.24,.62,1.2); shock(sh,(.62,0,1.3),w,.24,.5,.8); sh.rotation_euler=(0,pi/2,0); return [("YOU",(-.6,0,2.3)),("FOE",(1.1+.9*k,0,2.2))]
    return fr
def E_weapon():
    ground(); y=you(); f=foe(); s=sword((.72,.76,.85,1),"solid"); gs=[sword(SKY,"glow"),sword((.12,.3,.75,1),"glow")]; g=Gyro("weapon",.75,SKY,1,.2); hit=Bits(20,WHT,.09,3); hit2=Bits(20,SKY,.1,8)
    def pose(w): return 175*ease(seg(w,.02,.16))-150*ease(seg(w,.2,.36))-25*ease(seg(w,.7,.95))
    def fr(t):
        w=t; a=pose(w); y.set((-.7,0,0),0,arm=a,arm2=-15,lean=.18*pulse(w,.2,.36,.6,.9)); k=pulse(w,.3,.36,.42,.5)*.5+pulse(w,.5,.56,.65,.95); f.set((1.05+.5*k,0,0),180,arm=-35*k,arm2=-35*k,lean=-.3*k)
        def put(o,ang,off=0): 
            y.set((-.7,0,0),0,arm=ang,arm2=-15,lean=.18*pulse(w,.2,.36,.6,.9)); h=y.hand(0); o.location=h+Vector((0,-off,0)); o.rotation_euler=(0,pi/2-math.radians(ang)+math.radians(35)+(0),0)
        put(gs[0],pose(max(0,w-.2)) if w>.2 else 0,.12); put(gs[1],pose(max(0,w-.24)) if w>.24 else 0,.16); put(s,a); v=pulse(w,.12,.24,.66,.85); [setattr(o,"scale",(max(v*1.25,1e-3),)*3) for o in gs]
        g.set((-.7,0,1.0),t,.95); burst(hit,(.75,0,1.3),w,.32,.56,1.0); burst(hit2,(.75,0,1.35),w,.52,.82,1.3); return [("YOU",(-.7,0,2.75)),("FOE",(1.05+.5*k,0,2.2))]
    return fr
def E_giant():
    ground(); cam((4.2,-14.5,5.6),(0,.6,2.5)); y=you(); f=foe(); G=Man(SKY,SKY,SKY,3.3,"shell",al(SKY,.85)); g=Gyro("giant",2.0,SKY,2,.44); w_=Field("giant",1.5,RED,ORG,0); sh=torus(1,WHT,thick=.05); sh2=torus(1,SKY,thick=.05); deb=Bits(30,(.13,.09,.05,1),.24,4,"solid"); bt=Bits(30,SKY,.13,6)
    def fr(t):
        a=165*ease(seg(t,.12,.42))-105*ease(seg(t,.52,.62))-60*ease(seg(t,.84,.98)); ln=-.12*ease(seg(t,.12,.42))+.62*ease(seg(t,.52,.62))-.5*ease(seg(t,.84,.98)); ag=165*ease(seg(t,.12,.42))-70*ease(seg(t,.52,.62))-95*ease(seg(t,.86,.99)); lg=-.12*ease(seg(t,.12,.42))+1.12*ease(seg(t,.52,.62))-1.0*ease(seg(t,.86,.99)); k=pulse(t,.02,.2,.84,.98); y.set((-3.0,-1.4,0),0,arm=a,lean=ln*.4); G.set((-2.1,.9,0),-14,arm=ag,arm2=-15,lean=lg); G.s=3.3*max(.01,k); G.tint(2.4*k)
        g.set((-2.1,.9,2.15),t,k); ko=ease(seg(t,.6,.68))*(1-ease(seg(t,.9,.99))); f.set((1.15,.1,0),180,arm=150*pulse(t,.35,.5,.6,.66),arm2=150*pulse(t,.35,.5,.6,.66),fall=ko); w_.set((1.15,.1),t*2,pulse(t,.1,.25,.62,.7)); shock(sh,(1.15,.1,.1),t,.6,.84,3.6); shock(sh2,(1.15,.1,.1),t,.64,.9,2.6); burst(deb,(1.15,.1,.2),t,.6,.88,2.8,.9); bt.set(lambda q:((-2.1+cos(q[0]*tau+t*tau)*1.9,.9+sin(q[0]*tau+t*tau)*1.9,((q[2]+t)%1)*5.5),k*sin(pi*((q[2]+t)%1)))); return [("YOU",(-3,-1.4,2.3)),("FOE",(1.15,.1,2.3))]
    return fr
def E_vacuum():
    ground(); y=you(); f=foe(); o=orb(al((.16,.3,1,1),.85),r=1); o2=orb(al((.03,.05,.25,1),.9),r=1); g=Gyro("vacuum",1.7,SKY,2,.34); fire=Fire([(.7,-1.1)],.9); b=Bits(44,SKY,.075); rim=torus(1,SKY,thick=.03)
    def fr(t):
        k=pulse(t,.08,.25,.86,.98); c=(1.9,0,1.05); o.location=o2.location=c; o.scale=(max(1.72*k,1e-3),)*3; o2.scale=(max(1.66*k,1e-3),)*3; g.set(c,t,k); rim.location=(1.9,0,.12); rim.scale=(max(1.36*k,1e-3),)*3; fire.set(t,1-ease(seg(t,.22,.36))+ease(seg(t,.95,1)))
        y.set((-2.2,0,0),0,arm=88*pulse(t,.02,.1,.8,.95)); ch=pulse(t,.35,.5,.86,.97); f.set((1.9,0,.05*ch),180,arm=150*ch,arm2=150*ch,lean=.12*ch*(1+.4*sin(tau*4*t)),head=-.25*ch)
        b.set(lambda q:((lambda u:((c[0]+cos(q[0]*tau+u*2)*1.75*(1-u)*cos((q[1]-.5)*2.6),c[1]+sin(q[0]*tau+u*2)*1.75*(1-u)*cos((q[1]-.5)*2.6),max(.05,c[2]+1.6*(1-u)*sin((q[1]-.5)*2.6))),k*sin(pi*u)))((q[2]+2*t)%1))); return [("YOU",(-2.2,0,2.2)),("FOE",(1.9,0,3.15))]
    return fr
def E_bind():
    ground(); y=you(); f=foe(); bs=[band("bind",.72,.26,GOLD) for _ in range(3)]; g=torus(.3,GOLD,thick=.035); fl=Field("bind",1.15,GOLD,PALE,0); b=Bits(24,PALE,.08,3)
    def fr(t):
        y.set((-2,0,0),0,arm=88*pulse(t,.02,.1,.3,.42)); mv=ease(seg(t,.22,.4)); x=1.9-.9*mv+.9*ease(seg(t,.93,1)); f.set((x,0,0),180,walk=.6*sin(seg(t,.22,.4)*tau*1.5)*(1-seg(t,.4,.42)),arm=20*sin(seg(t,.22,.4)*tau*1.5),lean=.12*pulse(t,.4,.46,.85,.93)); k=ease(seg(t,.38,.5))*(1-ease(seg(t,.9,.98)))
        for i,q in enumerate(bs): q.location=(x,0,.5+.42*i); s=(2.3-1.45*k)*(1 if k>.01 else 1e-3); q.scale=(s,s,1 if k>.01 else 1e-3); q.rotation_euler=(.12*(i-1),.1*(1-i),tau*t*(1 if i%2 else -1)*.5+i)
        g.location=(x,0,2.12+.05*sin(tau*2*t)); g.scale=(.3*(pulse(t,.08,.16,.95,1)+1e-3),)*3; fl.set((x,0),t,k); burst(b,(x,0,1.0),t,.46,.75,1.4); return [("YOU",(-2,0,2.2)),("FOE",(x,0,2.45))]
    return fr
def E_volley():
    ground(); cam((-1.2,-12.4,6.2),(.2,.6,1.3)); y=you(); f=foe(); ar=[arrow() for _ in range(8)]; tr=[box((1,.05,.05),(0,0,-9),GOLD,"glow") for _ in ar]; gate=band("volley",1.25,.3,GOLD); ga=torus(1.05,PALE,thick=.035); fl=Field("volley",1.0,RED,ORG,0); hit=Bits(26,PALE,.1,3)
    for o in tr: o.rotation_mode='QUATERNION'
    def pos(i,u): 
        oy=(i%4-1.5)*.32; oz=(i//4)*.32
        if u<.5: return Vector((-3+u*2*4.0,-1.6+oy,1.35+oz))
        v=(u-.5)*2; p0=Vector((1.0,-1.6+oy,1.35+oz)); p1=Vector((3.0,-1.2+oy,1.9+oz)); p2=Vector((2.0+oy*.3,2.6,1.0+oz*.6)); return p0*(1-v)**2+p1*2*v*(1-v)+p2*v*v
    def fr(t):
        y.set((-3.5,-1.6,0),0,arm=88,arm2=88*pulse(t,0,.05,.12,.25)); hitk=pulse(t,.72,.78,.85,.97); f.set((2.0,2.8,0),-120,fall=hitk*.9,arm=60*hitk); fl.set((2.0,2.8),t*2,pulse(t,.3,.4,.74,.8)); gk=pulse(t,.22,.36,.56,.7); gate.location=ga.location=(1.0,-1.6,1.5); gate.rotation_euler=Matrix.Rotation(pi/2,4,'Y').to_euler(); gate.matrix_world=Matrix.Translation((1.0,-1.6,1.5))@Matrix.Rotation(pi/2,4,'Y')@Matrix.Rotation(tau*t,4,'Z')@Matrix.Scale(max(gk,1e-3),4); ga.rotation_euler=(0,pi/2,0); ga.scale=(max(1.05*gk,1e-3),)*3
        for i,(a,b) in enumerate(zip(ar,tr)): u=seg(t,.05+i*.008,.74+i*.008); p=pos(i,u); d=pos(i,min(1,u+.02))-pos(i,max(0,u-.02)); s=1 if 0<u<1 else 0; aim(a,p,d if d.length>1e-6 else (1,0,0),s); turned=u>.5; b.location=p-d.normalized()*.75 if d.length>1e-6 else p; b.rotation_quaternion=a.rotation_quaternion; b.scale=(1.1*s,.045,.045) if turned and s else (1e-3,)*3
        burst(hit,(2.0,2.5,1.1),t,.73,.95,1.5); return [("YOU",(-3.5,-1.6,2.2)),("FOE",(2.0,2.8,2.3))]
    return fr
def E_catch():
    ground(); y=you(); f=foe(); c=core(ORG,r=.26); fl_=[core(ORG,r=.1) for _ in range(9)]; o=orb(al(GOLD,1),r=.62); g=Gyro("catch",.62,GOLD,2,.17); hit=Bits(30,GOLD,.1,3); sh=torus(1,PALE,thick=.05)
    def path(t):
        if t<.3: return lerp((2.3,0,1.35),(-1.15,0,1.4),ease(seg(t,.06,.3)))
        if t<.62: return Vector((-1.15,0,1.4+.05*sin((t-.3)/.32*tau)))
        return lerp((-1.15,0,1.4),(2.0,0,1.25),seg(t,.62,.76)**1.4)
    def fr(t):
        p=path(t); on=t>.06 and t<.76; y.set((-2,0,0),0,arm=88*pulse(t,.05,.2,.8,.95),arm2=60*pulse(t,.05,.2,.6,.7)); k=pulse(t,.76,.8,.86,.98); f.set((2.5+.7*k,0,0),180,arm=88*(1-seg(t,.1,.25))*seg(t,0,.05),lean=-.4*k,arm2=-30*k); m=ease(seg(t,.34,.55)); col=tuple(ORG[i]*(1-m)+GOLD[i]*m for i in range(4)); c.color=col; c.location=p; c.scale=(.27*(1+.06*sin(tau*4*t)) if on else 1e-3,)*3
        for i,b in enumerate(fl_): q=path(max(.0,t-.012*(i+1))); b.location=q+Vector((0,.05*sin(i*2+t*tau*2),.05*cos(i*2.4+t*tau*2))); b.color=col; b.scale=(.2*(1-i/9.5) if on and (q-p).length>.12*(i+1)*.3 else 1e-3,)*3
        ok=ease(seg(t,.27,.36)) if t<.76 else 0; o.location=p; o.scale=(max(.62*ok,1e-3),)*3; g.set(p,t*2,ok); burst(hit,(2.0,0,1.25),t,.76,.98,1.6); shock(sh,(2.0,0,1.25),t,.76,.94,1.2); sh.rotation_euler=(0,pi/2,0); return [("YOU",(-2,0,2.25)),("FOE",(2.5+.7*k,0,2.2))]
    return fr
def E_wall():
    ground(); y=you(); f=foe(); r=random.Random(3); br=[]; 
    for j in range(5):
        for i in range(-3,4): br.append((box((.3,.66,.5),(0,0,0),al(SKY,1.0),"shell"),Vector((0,(i+(.5 if j%2 else 0))*.7,.27+j*.54)),r.random(),r.random(),j))
    ed=band("wall",.5,.2,SKY); ar=[arrow() for _ in range(3)]; rip=[torus(1,WHT,thick=.05) for _ in range(3)]; b=Bits(26,SKY,.12,6)
    def fr(t):
        y.set((-2.3,0,0),0,arm=150*pulse(t,.02,.1,.18,.3)); f.set((2.7,0,0),180,arm=88,arm2=70+20*sin(tau*3*t)); 
        for o,p,a,c,j in br:
            up=out(seg(t,.03+j*.025,.14+j*.025)); q=seg(t,.78,.98); l=0
            for h in range(3): kk=seg(t,.3+h*.16,.44+h*.16); d=(p-Vector((0,(h-1)*.8,1.4))).length; l+=.9*max(0,1-abs(d-kk*2.4)*1.6)*(1-kk)*(kk>0)
            o.location=p+Vector((-.3+(-1.6*q*(a+.2)),(c-.5)*1.6*q,-(1-up)*.6+(1.2*q*c-2.8*q*q))); o.rotation_euler=(q*5*(a-.5),q*6*(c-.5),q*3*a); sc=up*(1-q**3); o.scale=(max(.3*sc,1e-3),max(.66*sc,1e-3),max(.5*sc,1e-3)); o.color=(min(1,SKY[0]+l*.6),min(1,SKY[1]+l*.3),1,.95+l)
        for h,(a,s) in enumerate(zip(ar,rip)): u=seg(t,.16+h*.16,.3+h*.16); p=lerp((2.2,0,1.4),(.28,(h-1)*.8,1.4),u); fall=seg(t,.3+h*.16,.42+h*.16); aim(a,p+Vector((.35*fall,0,-1.3*fall*fall)),(-1,0,-1.2*fall),1 if u>0 and fall<1 else 0); shock(s,(-.1,(h-1)*.8,1.4),t,.3+h*.16,.46+h*.16,.9); s.rotation_euler=(0,pi/2,0)
        ed.location=(-2.3,0,1.02); ed.scale=(1.5*pulse(t,.02,.1,.76,.84)+1e-3,)*3; ed.rotation_euler=(.2,0,tau*t); burst(b,(-.3,0,1.4),t,.78,.98,2.2); return [("YOU",(-2.3,0,2.3)),("FOE",(2.7,0,2.2))]
    return fr
def E_rebel():
    ground(); y=you(); f=thief(); c=core(GOLD,r=.22); o=orb(al(GOLD,1),r=.5); g=Gyro("rebel",.5,GOLD,2,.16); ch=[torus(.11,VIO,thick=.03) for _ in range(12)]; 
    def cone():
        n=12; v=[(cos(tau*i/n)*.5,sin(tau*i/n)*.5,0) for i in range(n)]+[(0,0,1)]; return frompy(v,[(i,(i+1)%n,n) for i in range(n)])
    r=random.Random(2); sp=[]; 
    for i in range(18): z=1-2*(i+.5)/18; a=i*2.4; d=Vector((cos(a)*math.sqrt(1-z*z),sin(a)*math.sqrt(1-z*z),z)); q=ob(mesh("cone",cone),"glow",RED); q.rotation_mode='QUATERNION'; q.rotation_quaternion=d.to_track_quat('Z','X'); sp.append((q,d))
    b=Bits(34,RED,.11,3); sh=torus(1,RED,thick=.05)
    def fr(t):
        u=ease(seg(t,.12,.42)); back=ease(seg(t,.72,.92)); p=lerp((-1.6,0,1.25),(1.05,0,1.35),u).lerp(Vector((-1.6,0,1.25)),back); y.set((-2.1,0,0),0,arm=50*pulse(t,.15,.3,.8,.95)); k=ease(seg(t,.52,.62))*(1-seg(t,.95,1)); f.set((1.9+.8*k,0,.5*sin(pi*seg(t,.52,.64))),180,arm=88*(1-k)*seg(t,0,.1),arm2=70*(1-k)*seg(t,0,.1),fall=k)
        an=ease(seg(t,.4,.5))*(1-ease(seg(t,.68,.8))); col=tuple(GOLD[i]*(1-an)+RED[i]*an for i in range(4)); w=.04*sin(t*tau*10)*an; c.location=o.location=p; c.color=col; o.color=al(col,1); [setattr(q,"color",col) for q in g.b]; c.scale=(.22*(1+.5*an+w),)*3; o.scale=(.5*(1+.2*an+w),)*3; g.set(p,t*2,1+.15*an); s=pulse(t,.47,.52,.62,.74)
        for q,d in sp: q.location=p+d*.42; q.scale=(max(.2*s,1e-3),max(.2*s,1e-3),max(.75*s,1e-3))
        hand=Vector((1.35,0,1.3))
        for i,q in enumerate(ch): v=(i+.5)/12; on=pulse(t,.06,.14,.48,.52); q.location=p.lerp(hand,v); q.scale=(.11*on+1e-3,)*3; q.rotation_euler=(pi/2*(i%2),pi/2*(i%2==0)*.2,0)
        burst(b,p,t,.5,.78,2.0); shock(sh,p,t,.5,.68,1.5); return [("YOU",(-2.1,0,2.2)),("THIEF",(1.9+.8*k,0,2.25 if k<.5 else 1.2))]
    return fr
def E_hazard():
    ground(); y=you(); r=random.Random(7); L=[(x*.95+r.uniform(-.2,.2),yy*.9+r.uniform(-.2,.2)) for x in range(-4,5) for yy in range(-2,3)]; F=Fire(L,1.0); [box((1,1,.02),(x-.5+.0,yy-.5,.012),(.9,.16,.02,1),"glow") for x in range(-3,5) for yy in range(-1,3) if (x*3+yy)%4==0]; o=orb(al(TEAL,1),r=1.25); g=Gyro("hazard",1.12,TEAL,2,.24); b=Bits(30,ORG,.07,4); rim=torus(1,TEAL,thick=.04)
    def fr(t):
        x=-3.4+6.8*t; e=pulse(t,0,.06,.94,1); y.set((x,0,0),0,walk=.6*sin(tau*4*t),arm=-28*sin(tau*4*t),arm2=28*sin(tau*4*t)); c=(x,0,1.0); o.location=c; o.scale=(1.3*e+1e-3,)*3; g.set(c,t*2,e); rim.location=(x,0,.13); rim.scale=(.85*e+1e-3,)*3
        F.set(t,lambda q:ease(max(0,min(1,(math.hypot(q[0]-x,q[1])-.95)/.6)))); b.set(lambda q:((-4.3+8.6*q[0],-2+4*q[1],((q[2]+t)%1)*2.6),sin(pi*((q[2]+t)%1)))); return [("YOU",(x,0,2.75))]
    return fr
def E_footing():
    ground((-3,3,-10,3)); box((6,13,.2),(0,-3.5,-4.6),(1,.22,.02,1),'glow'); cam((3.6,-9.6,6.4),(0,0,.4)); y=you(); P=[]
    for i in range(9): x=-3.4+i*.85; p=bpy.data.objects.new("p",None); C.objects.link(p); box((.78,1.0,.12),(0,0,-.07),al(TEAL,1.1),"shell",p); [box(s,l,TEAL,"glow",p) for s,l in(((.8,.045,.045),(0,.5,-.02)),((.8,.045,.045),(0,-.5,-.02)),((.045,1.0,.045),(.39,0,-.02)),((.045,1.0,.045),(-.39,0,-.02)))]; P.append((p,x,torus(.5,PALE,thick=.02)))
    g=Gyro("footing",.6,TEAL,1,.18); b=Bits(26,TEAL,.07,2)
    def fr(t):
        x=-4.3+8.6*t; y.set((x,0,0),0,walk=.6*sin(tau*5*t),arm=-28*sin(tau*5*t),arm2=28*sin(tau*5*t))
        for p,px,rg in P: d=x-px; k=ease(seg(d,-1.3,-.35))*(1-ease(seg(d,1.6,2.8))); p.location=(px,0,-.6*(1-ease(seg(d,-1.3,-.35)))-.5*ease(seg(d,1.6,2.8))); p.scale=(max(k,1e-3),)*3; q=seg(d,-.2,.9); rg.location=(px,0,.03); rg.scale=(max(.5*out(q)*(0<q<1)*1.2,1e-3),)*2+(max(.5*(1-q),1e-3),)
        g.set((x,0,.35),t*2,1.1); b.set(lambda q:((x-1.4*q[0],(q[1]-.5)*.9,-.1-1.4*((q[2]+t*2)%1)),1-((q[2]+t*2)%1))); return [("YOU",(x,0,2.2))]
    return fr
def E_slick():
    ground(); y=you(); f=foe(); d=ob(mesh("slab",lambda:frompy([(0,0,1)]+[(cos(tau*i/64)*w,sin(tau*i/64)*w,z) for w,z in((.95,1),(1,.55),(1,-1)) for i in range(64)],[(0,i+1,(i+1)%64+1) for i in range(64)]+[(1+64*b+i,1+64*(b+1)+i,1+64*(b+1)+(i+1)%64,1+64*b+(i+1)%64) for b in(0,1) for i in range(64)])),"solid",(.3,.75,.85,1),(1,0,.06),2.4)
    m=bpy.data.materials.new("ice"); m.use_nodes=True; p=m.node_tree.nodes["Principled BSDF"]; p.inputs["Base Color"].default_value=(.16,.5,.62,1); p.inputs["Roughness"].default_value=.08; p.inputs["Metallic"].default_value=.55; d.material_slots[0].material=m; F=Field("slick",2.6,TEAL,WHT,.3); S_=[torus(1,WHT,thick=.02) for _ in range(3)]; b=Bits(22,WHT,.07,5)
    def fr(t):
        k=pulse(t,.04,.18,.92,1); d.scale=(2.35*k+1e-3,2.35*k+1e-3,.13*k+1e-3); F.set((1,0),t,k); y.set((-2.9,-.3,0),0,arm=70*pulse(t,.02,.08,.2,.35),lean=.15*pulse(t,.02,.08,.2,.35)); u=ease(seg(t,.2,.9)); x=2.6-2.6*u; sp=360*ease(seg(t,.3,.7)); w=pulse(t,.2,.3,.82,.95); fl=0; f.set((x,.5*sin(u*pi),.19*k),180+sp,arm=60+40*sin(tau*3*t)*w-40*(1-w),arm2=60-40*sin(tau*3*t)*w-40*(1-w),spread=.9*w,walk=.7*sin(tau*3*t)*w,lean=.25*sin(tau*2*t)*w,fall=fl)
        for i,s in enumerate(S_): q=(t*2+i/3)%1; s.location=(1,0,.22); s.scale=(2.5*q*k+1e-3,)*2+(.3*k*(1-q)+1e-3,)
        b.set(lambda q:((x+.9*q[0]*(q[1]+.2)+.2,.5*sin(u*pi)+(q[1]-.5)*1.2,.1+.25*q[2]),w*q[3])); return [("YOU",(-2.9,-.3,2.2)),("FOE",(x,0,2.3))]
    return fr
def E_shove():
    ground(); cam((1.6,-12.6,5.4),(.6,0,1.3)); y=you(); fs=[foe() for _ in range(3)]; cap=[ob(mesh("cap",lambda:ball_me(pi*.36)),"shell",al(TEAL if i%2 else WHT,1.15),rot=(0,pi/2,0)) for i in range(3)]; rg=[band("shove",1,.2,TEAL) for _ in range(2)]; b=Bits(40,WHT,.09,3); dust=Bits(26,(.35,.33,.28,1),.2,8,"solid")
    def fr(t):
        y.set((-3.2,0,0),0,arm=88*pulse(t,.06,.16,.6,.8)-30*pulse(t,0,.05,.06,.12),arm2=88*pulse(t,.06,.16,.6,.8)-30*pulse(t,0,.05,.06,.12),lean=.25*pulse(t,.06,.16,.5,.7)); fx=-2.4+5.6*out(seg(t,.14,.62))
        for i,o in enumerate(cap): q=seg(t,.14+i*.03,.62+i*.03); s=.5+1.7*out(q); o.location=(-2.4+5.6*out(q)-s,0,1.15); o.scale=(s if 0<q<1 else 1e-3,)*3; o.color=al(o.color,1.2*(1-q**2))
        for i,o in enumerate(rg): q=seg(t,.16+i*.06,.62+i*.06); s=(.4+1.2*out(q)) if 0<q<1 else 1e-3; o.matrix_world=Matrix.Translation((-2.4+5.2*out(q)-.5,0,1.15))@Matrix.Rotation(pi/2,4,'Y')@Matrix.Rotation(t*tau,4,'Z')@Matrix.Scale(s,4)
        P=((.4,.1),(1.2,-1.1),(1.4,1.1)); lab=[("YOU",(-3.2,0,2.2))]
        for i,(m,(x,yy)) in enumerate(zip(fs,P)): t0=.14+.05*(x+1.2)*.5; q=seg(t,t0+.04,t0+.42); r=ease(seg(t,.93,1)); X=x+2.0*out(q)*(1-r); m.set((X,yy*(1+.3*out(q)*(1-r)),1.3*sin(pi*q)),180,arm=120*sin(pi*q)+20*q,arm2=120*sin(pi*q)+20*q,fall=min(1,q*1.5)*(1-r)); i or lab.append(("FOES",(X,yy,2.4+.8*sin(pi*q))))
        b.set(lambda q:((fx-1.8*q[0],(q[1]-.5)*2.4,.2+2.1*q[2]),pulse(t,.14,.2,.5,.66)*(1-q[0]*.6))); burst(dust,(0,0,.1),t,.2,.7,2.6,.3); return lab
    return fr
def E_heal():
    ground(); y=you(); f=foe(); g=band("heal_cut",.95,.26,TEAL); g2=torus(.95,WHT,thick=.03); PL=[]
    for i in range(6): e=bpy.data.objects.new("p",None); C.objects.link(e); box((.36,.12,.12),(0,0,0),GRN,"glow",e); box((.12,.12,.36),(0,0,0),GRN,"glow",e); PL.append(e)
    b=Bits(36,GRN,.08,3); bar=[box((1.3,.1,.2),(0,0,0),(.02,.02,.03,1)),box((1,.12,.13),(0,0,0),GRN,"glow"),box((.1,.121,.13),(0,0,0),(.5,.03,.05,1),"glow")]
    def fr(t):
        k=pulse(t,.04,.16,.95,1); y.set((-1.9,0,0),0,arm=88*pulse(t,.02,.1,.25,.4)); f.set((1.5,0,0),180,arm=15,arm2=15); g.matrix_world=Matrix.Translation((1.5,0,1.95))@Matrix.Rotation(.18,4,'X')@Matrix.Rotation(tau*t,4,'Z')@Matrix.Scale(max(k,1e-3),4); g2.location=(1.5,0,1.95); g2.rotation_euler=(.18,0,0); g2.scale=(.8*k+1e-3,)*3
        for i,e in enumerate(PL): u=(t*2+i/6)%1; a=i*2.4; r=.62; z=.2+2.7*u; passed=z>1.95 and i%2==0 and k>.5; e.location=(1.5+cos(a)*r,sin(a)*r,z); e.rotation_euler.z=.3*sin(tau*u); s=min(1,u*5)*(1-seg(u,.85,1)); e.scale=((max(1e-3,s*(1-seg(z,1.8,2.0)) if i%2==0 and k>.5 else s*.9)),)*3
        b.set(lambda q:((lambda w:((1.5+cos(q[0]*tau)*(.62+.5*w),sin(q[0]*tau)*(.62+.5*w),1.95+.25*q[1]-.9*w*w),k*(1-w)))((q[2]+2*t)%1))); h=.3+.22*t; bar[0].location=(1.5,0,3.3); bar[1].location=(1.5-.6+.6*h,-.01,3.3); bar[1].scale=(1.2*h,.12,.13); w=.22*(1-t); bar[2].location=(1.5-.6+1.2*h+.6*w,-.01,3.3); bar[2].scale=(1.2*w+1e-3,.121,.13)
        return [("YOU",(-1.9,0,2.2)),("FOE",(1.5,0,3.75))]
    return fr
def E_world():
    ground(); cam((3.4,-17.5,8.2),(0,.4,1.6)); y=you(); f=foe(); f2=foe(); D=dome(al(VIO,.8),(0,0,0),1); F=Field("world",4.8,VIO,GOLD,.72); top=band("world",2.0,.62,GOLD); c=core(ORG,r=.2); pil=ob(mesh("cyl",lambda:frompy([(cos(tau*i/32),sin(tau*i/32),z) for z in(0,1) for i in range(32)],[(i,(i+1)%32,(i+1)%32+32,i+32) for i in range(32)],True)),"shell",al(GOLD,2.2)); pc=ob(mesh("cyl",cube_me),"glow",PALE); sh=torus(1,GOLD,thick=.05); b=Bits(30,GOLD,.13,3); mo=Bits(46,VIO,.09,9); hold=Gyro("world",.8,GOLD,1,.3)
    def fr(t):
        k=pulse(t,.04,.26,.93,1); y.set((-2.2,-.6,0),0,arm=170*pulse(t,.02,.1,.3,.42)); D.scale=(4.8*k+1e-3,)*3; F.set((0,0),t,k); top.location=(0,0,4.6); top.rotation_euler=(.0,0,tau*t); top.scale=(k+1e-3,)*3; cs=pulse(t,.48,.56,.62,.66); ko=ease(seg(t,.64,.7))*(1-ease(seg(t,.95,1))); f.set((2.3,.4,0),180,arm=88*pulse(t,.46,.54,.62,.68),fall=ko); f2.set((1.1,2.6,0),215); c.location=(1.45,.4,1.35); c.scale=(.26*cs+1e-3,)*3
        p=pulse(t,.6,.65,.72,.84); pil.location=(2.3,.4,0); pil.scale=(.62*p+1e-3,.62*p+1e-3,9*min(1,p*2)+1e-3); pc.location=pil.location; pc.scale=(.16*p+1e-3,.16*p+1e-3,9*min(1,p*2)+1e-3); shock(sh,(2.3,.4,.08),t,.64,.84,2); burst(b,(2.3,.4,.4),t,.64,.9,1.9,.6); hold.set((2.3,.4,.5),t*2,ko); mo.set(lambda q:((cos(q[0]*tau+t*tau/2)*4.4*math.sqrt(q[1]),sin(q[0]*tau+t*tau/2)*4.4*math.sqrt(q[1]),((q[2]+t)%1)*3),k*sin(pi*((q[2]+t)%1)))); return [("YOU",(-2.2,-.6,2.2)),("FOE",(2.3,.4,2.3)),("OBEYS: SAFE",(1.1,2.6,2.4))]
    return fr
def E_gravity():
    ground(); cam((3.2,-13.2,6.4),(0,0,1.6)); y=you(); f=foe(); f2=foe(); F=Field("gravity",2.7,VIO,PALE,.34); R_=[torus(1,VIO,thick=.022) for _ in range(5)]; g=[band("gravity",2.3,.3,VIO)]; o=ob(mesh("ball",ball_me),"solid",(.02,.005,.05,1),(0,0,0),.4); os_=orb(al(VIO,1.2),r=.6); gy=Gyro("gravity",.62,VIO,2,.17); st=[box((.05,.05,.7),(0,0,0),VIO,"glow") for _ in range(36)]; r=random.Random(3); sq=[(r.random()*tau,math.sqrt(r.random())*2.5,r.random()) for _ in st]; sh=torus(1,WHT,thick=.05); deb=Bits(26,(.13,.09,.05,1),.2,4,"solid"); g[0].scale=(1e-3,)*3
    def fr(t):
        c=(1,0); k=pulse(t,.05,.2,.93,1); y.set((-3.1,-.3,0),0,arm=(150-90*ease(seg(t,.2,.32)))*pulse(t,.02,.1,.6,.8)); F.set(c,t,k); op=(1,0,4.35); o.location=os_.location=op; o.scale=(.4*k+1e-3,)*3; os_.scale=(.62*k+1e-3,)*3; gy.set(op,t*2,k)
        for i,q in enumerate(R_): u=(t*2+i/5)%1; q.location=(1,0,4.2-4.1*u); q.scale=((.5+2.1*ease(u))*k+1e-3,)*2+(1.2*k*sin(pi*u)+1e-3,)
        for s,(a,d,q) in zip(st,sq): u=(q+t*3)%1; s.location=(1+cos(a)*d*(.3+.7*u),sin(a)*d*(.3+.7*u),4.0-3.8*u); s.scale=(.045,.045,.65*sin(pi*u)*k+1e-3)
        fall=seg(t,.24,.4)**2; ko=ease(seg(t,.34,.42))*(1-ease(seg(t,.95,1))); z=2.3*(1-fall)+2.3*ease(seg(t,.95,1)); f.set((1.9,.2,z),180,arm=70*(1-ko)+20,arm2=70*(1-ko)+20,spread=.8*(1-ko),fall=ko); f2.set((.1,.9,-.0),200,lean=.75*k*seg(t,.2,.4),arm=30*k,arm2=30*k,head=.3*k); shock(sh,(1.9,.2,.08),t,.4,.6,1.8); burst(deb,(1.9,.2,.1),t,.4,.66,1.8,.7); return [("YOU",(-3.1,-.3,2.2)),("FLYING FOE",(1.9,.2,z+(2.2 if ko<.5 else 1)))]
    return fr
def E_sanct():
    ground(); y=you(); a=[ally(),ally()]; f=foe(); D=dome(al(GOLD,1.0),(-1,0,0),2.15); F=Field("sanctuary",2.15,GOLD,PALE,.34); m=[torus(1,GOLD,thick=.016) for _ in range(3)]; c=[core(ORG,r=.24) for _ in range(2)]; tr=[core(ORG,r=.1) for _ in range(12)]; rip=[torus(1,PALE,thick=.05) for _ in range(2)]; b=[Bits(20,ORG,.1,3),Bits(20,ORG,.1,5)]; mo=Bits(24,GOLD,.07,6)
    n=Vector((.8,-.15,.45)).normalized()
    def fr(t):
        k=1-.0*t; y.set((-1,-.2,0),0,arm=165,arm2=0); a[0].set((-2,.6,0),0); a[1].set((-.2,.7,0),0,arm=10); f.set((3.1,-.2,0),180,arm=88,arm2=50+40*sin(tau*2*t)); F.set((-1,0),t); D.scale=(2.15,)*3; 
        for i,q in enumerate(m): q.location=(-1,0,0); q.rotation_euler=(pi/2,0,tau*t/6+i*pi/3); q.scale=(2.14,)*3
        for h in range(2):
            w=(t+h*.5)%1; u=seg(w,.05,.4); hitp=Vector((-1,0,0))+n*2.2; p=lerp((2.55,-.2,1.35),hitp,u); on=0<u<1; c[h].location=p; c[h].scale=(.24 if on else 1e-3,)*3
            for i in range(6): q=tr[h*6+i]; uu=max(0,u-.05*(i+1)); q.location=lerp((2.55,-.2,1.35),hitp,uu); q.scale=(.19*(1-i/6.5) if on and u>.05*(i+1) else 1e-3,)*3
            shock(rip[h],hitp,w,.4,.72,1.1); rip[h].rotation_mode='QUATERNION'; rip[h].rotation_quaternion=n.to_track_quat('Z','X'); burst(b[h],hitp,w,.4,.75,1.2)
        mo.set(lambda q:((-1+cos(q[0]*tau)*1.8*q[1],sin(q[0]*tau)*1.8*q[1],((q[2]+t)%1)*1.9),sin(pi*((q[2]+t)%1)))); return [("YOU",(-1,-.2,2.35)),("FRIEND",(-2.75,.6,1.9)),("FOE",(3.1,-.2,2.2))]
    return fr
def E_refuse():
    ground(); y=you(); f=foe(); c=ob(mesh("ball",ball_me),"solid",(.16,.02,.3,1),(0,0,0),.22); o=orb(al(GRN,1.2),r=.34); g=torus(.45,GRN,thick=.025); cap=ob(mesh("cap2",lambda:ball_me(pi*.33)),"shell",al(VIO,1.6),(-1.9,0,1.1),1.35,rot=(0,pi/2,0)); r1=band("refuse",1.12,.22,VIO); r2=torus(1.17,PALE,thick=.03); rip=torus(1,WHT,thick=.05); b=Bits(30,GRN,.09,3); tr=[core(GRN,r=.08) for _ in range(8)]
    def path(t): 
        if t<.42: return lerp((2.0,0,1.35),(-.5,0,1.25),ease(seg(t,.08,.42)) if t<.42 else 1)
        u=seg(t,.42,.72); return Vector((-.5+2.0*u,-.6*u,1.25+3.0*u-1.1*u*u))
    def fr(t):
        y.set((-1.9,0,0),0,arm=88*pulse(t,.28,.38,.6,.75)); f.set((2.6,0,0),180,arm=88*pulse(t,0,.06,.3,.5)); p=path(t); on=.06<t<.72; w=1+.08*sin(tau*4*t); [setattr(q,"location",p) for q in(c,o,g)]; c.scale=(.2*w*on+1e-3,)*3; o.scale=(.34*w*on+1e-3,)*3; g.scale=(.45*on+1e-3,)*3; g.rotation_euler=(1+t*9,t*12,0)
        for i,q in enumerate(tr): pp=path(max(.06,t-.014*(i+1))); q.location=pp; q.scale=(.13*(1-i/8.5) if on and (pp-p).length>.05 else 1e-3,)*3
        k=pulse(t,.3,.4,.6,.78); cap.scale=(1.35*k+1e-3,)*3; cap.color=al(VIO,1.6*k); M=Matrix.Translation((-1.9+.72*1.35*k*.98+.0,0,1.1))@Matrix.Rotation(pi/2,4,'Y'); r1.matrix_world=M@Matrix.Rotation(tau*t,4,'Z')@Matrix.Scale(k+1e-3,4); r2.matrix_world=M@Matrix.Scale(1.17*k+1e-3,4); shock(rip,(-.55,0,1.25),t,.42,.62,1.0); rip.rotation_euler=(0,pi/2,0); burst(b,path(.72),t,.72,.95,1.2); return [("YOU",(-1.9,0,2.75 if k>.3 else 2.25)),("FOE",(2.6,0,2.2))]
    return fr
FN=dict(body=E_body,weapon=E_weapon,giant=E_giant,vacuum=E_vacuum,bind=E_bind,volley=E_volley,catch=E_catch,wall=E_wall,rebel=E_rebel,hazard=E_hazard,footing=E_footing,slick=E_slick,shove=E_shove,heal_cut=E_heal,world=E_world,gravity=E_gravity,sanctuary=E_sanct,refuse=E_refuse)
import time
for n in NAMES:
    t0=time.time(); reset(); random.seed(1); fr=FN[n](); S.camera.data.lens=dict(body=72,weapon=66,vacuum=48,bind=60,catch=54,refuse=54,heal_cut=58,rebel=50,wall=50,volley=52,sanctuary=50,slick=50).get(n,45); lab={}; os.makedirs(f"{OUT}/{n}",exist_ok=True)
    for i in (ONLY or range(NF)):
        L=fr(i/NF); bpy.context.view_layer.update(); lab[i]=[(s,*[round(v,4) for v in world_to_camera_view(S,S.camera,Vector(p))[:2]]) for s,p in L]; S.render.filepath=f"{OUT}/{n}/{i:03d}.png"; bpy.ops.render.render(write_still=True)
    json.dump(lab,open(f"{OUT}/{n}/lab.json","w")); print("DONE",n,round(time.time()-t0,1),flush=True)
