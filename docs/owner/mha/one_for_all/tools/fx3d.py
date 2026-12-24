# One For All effects in 3D. The scene helpers down to "own part" come from the New Order pack (tools/neworder/fx3d.py).
# usage: blender -b --factory-startup -P fx3d.py -- smash,blackwhip,float <out dir> 48 [frames]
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
# ---------------------------------------------------------------- own part
GREEN=(.16,1,.42,1);WTEAL=(.05,.8,.72,1);PINK=(1,.42,.72,1);HOT=(1,.16,.07,1);BLACK=(.012,.014,.022,1);YELL=(.85,.52,.09,1);P=1.8/32
def fill():           # a soft second light from the camera side, so faces and fronts are not in the dark
    l=bpy.data.lights.new('fill','SUN'); l.energy=1.5; l.color=(.95,.97,1); l.use_shadow=False; o=bpy.data.objects.new('fill',l); o.rotation_euler=(1.05,0,-.35); C.objects.link(o)
def hero():
    fill()
    y=Man((.03,.24,.15,1),(.025,.17,.11,1),(.13,.06,.025,1)); y.r.name="hero"
    for a in y.ar: box((4.5*P,4.5*P,4.2*P),(0,0,-9*P),(.8,.82,.86,1),"solid",a); box((4.6*P,4.6*P,1.1*P),(0,0,-6.6*P),(.55,.03,.04,1),"solid",a)
    for l in y.lg: box((5*P,4.5*P,5*P),(.3*P,0,-9.8*P),(.6,.03,.04,1),"solid",l)
    box((4.9*P,8.9*P,1.7*P),(0,0,.95*P),(.6,.03,.04,1),"solid",y.bd); box((5.2*P,8.8*P,2.4*P),(0,0,11.3*P),YELL,"solid",y.bd)
    y.sc=[box((.17,.3-.03*i,.05),(0,0,-9),YELL) for i in range(6)]
    y.vein=[box((.012,.03,s*P),(x*P,yy*P,z*P),HOT,"glow",y.ar[0]) for x,yy,z,s in((2.1,.6,-2,4),(2.1,-.8,-4.5,3))]+[box((.03,.012,s*P),(x*P,-2.1*P,z*P),HOT,"glow",y.ar[0]) for x,z,s in((.9,-1.6,4),(-.5,-3.6,4.4),(.8,-5,2.6))]
    return y
def scarf(y,t,back=.6,lift=0):               # the scarf trails behind the neck
    bpy.context.view_layer.update(); m=y.bd.matrix_world; p=m@Vector((-.13,.06,.66))
    for i,o in enumerate(y.sc): q=p+Vector((-.13*back*(i+.5),.03*sin(tau*(2*t)-i*.8),-.15*(1-back)*(i+.5)+lift*i*.05+.035*sin(tau*2*t-i*.9))); o.location=q; o.rotation_euler=(0,(1-back)*-1.0+.2*sin(tau*2*t-i*.9),0)
def link(o,p,q,w,h=None): d=Vector(q)-Vector(p); o.rotation_mode='QUATERNION'; o.location=(Vector(p)+Vector(q))/2; o.rotation_quaternion=d.to_track_quat('X','Z'); o.scale=(max(d.length*1.04,1e-3),max(w,1e-3),max(h or w,1e-3)) if w>.004 else (1e-4,)*3
class Cowl:           # lightning that jumps from one point of the body to another; each jump lives a few frames, then moves on
    def __init__(s,n=5,col=GREEN,seed=2,size=.032): s.b=[[box((1,1,1),(0,0,-9),col,"glow") for _ in range(4)] for _ in range(n)]; s.seed=seed; s.w=size
    def set(s,y,t,k=1,per=8):
        bpy.context.view_layer.update(); m=y.bd.matrix_world
        for i,b in enumerate(s.b):
            ph=t*per+i/len(s.b); c=int(ph)%per; u=ph%1; r=random.Random(s.seed*991+i*37+c); a=r.random()*tau; z=r.uniform(-.55,.75); e=a+r.uniform(-1.6,1.6); z2=z+r.uniform(-.55,.55); on=sin(pi*u)*k; pts=[]
            for j in range(5): w=j/4; an=a+(e-a)*w; rr=.36+.12*sin(pi*w)+r.uniform(-.05,.07); pts.append(m@Vector((cos(an)*rr*.85,sin(an)*rr*1.15,z+(z2-z)*w+r.uniform(-.09,.09))))
            for j,o in enumerate(b): link(o,pts[j],pts[j+1],s.w*on)
def edges_me(e=.13):       # four bright bars along the long corners of a block
    v=[];f=[]
    for sy in(-.5,.5):
        for sz in(-.5,.5):
            b=len(v); v+=[(x,sy+dy*e,sz+dz*e) for x in(-.5,.5) for dy in(-1,1) for dz in(-1,1)]; f+=[tuple(b+i for i in q) for q in((0,1,3,2),(4,6,7,5),(0,4,5,1),(2,3,7,6),(0,2,6,4),(1,5,7,3))]
    return frompy(v,f)
class Whip:           # a rope of solid black blocks with teal corners
    def __init__(s,n=22,w=.16,edge="edge"): s.n=n; s.w=w; s.o=[(box((1,1,1),(0,0,-9),BLACK),ob(mesh(edge,edges_me if edge=="edge" else lambda:edges_me(.05)),"glow",WTEAL if edge=="edge" else (.03,.5,.42,1),(0,0,-9))) for _ in range(n)]
    def set(s,fn,k=1,thin=.55):  # fn(u) -> point, k = how much of it is out
        pts=[Vector(fn(k*i/s.n)) for i in range(s.n+1)]
        for i,(a,b) in enumerate(s.o): w=(s.w*(1-(1-thin)*i/s.n) if k>.02 else 0)*(1.12 if i%2 else .92); link(a,pts[i],pts[i+1],w); link(b,pts[i],pts[i+1],w)
class Ring:           # air pushed forward: a ring of real blocks, flying along +x
    def __init__(s,n=18,col=(.75,1,.88,1)): s.o=[box((1,1,1),(0,0,-9),col,"glow") for _ in range(n)]
    def set(s,c,r,th,deep=1.4):
        n=len(s.o)
        for i,o in enumerate(s.o): a=tau*i/n; g=1+.18*(i%2); o.location=(c[0],c[1]+cos(a)*r*g,c[2]+sin(a)*r*g); o.rotation_euler=(a,0,0); o.scale=(max(th*deep,1e-3),max(th,1e-3),max(tau*r/n*.62 if th>.004 else 0,1e-3))
def E_smash():        # wind up, step in, hit; rings of air fly out, the foe is thrown into a stone wall and the wall bursts
    ground(); cam((1.5,-12.6,3.9),(1.45,0,1.35)); y=hero(); f=foe(); cw=Cowl(6); rg=[Ring() for _ in range(3)]; fl=[box((1,1,1),(0,0,-9),c,'glow',rot=q) for c,q in(((1,1,.92,1),(.6,.5,.2)),((.6,1,.7,1),(.2,1.1,.9)))]; hit=Bits(26,(.85,1,.9,1),.11,3); dirt=Bits(22,(.11,.07,.04,1),.17,8,"solid"); r=random.Random(7); W=[]
    for i in range(2):
        for j in range(3):
            for k in range(3):
                for a in range(2):
                    for b in range(2):
                        if k==2 and b==1: continue
                        g=r.uniform(.2,.36); W.append((box((.5,.5,.5),(0,0,0),(g,g,g*1.06,1)),Vector((3.55+i*.5,-1.25+j+a*.5-.0,.25+k*1.0+b*.5)),[r.uniform(-1,1) for _ in range(6)]))
    def fr(t):
        wind=pulse(t,.02,.2,.24,.3); hitk=ease(seg(t,.25,.31))*(1-ease(seg(t,.62,.8))); x=-1.9+1.35*ease(seg(t,.22,.31))-1.35*ease(seg(t,.78,.97)); y.set((x,0,0),0,arm=-70*wind+96*hitk,arm2=55*wind-35*hitk,walk=.55*hitk-.25*wind,lean=.3*hitk-.18*wind); scarf(y,t,.55+.35*hitk)
        pw=pulse(t,.03,.2,.6,.8); [setattr(v,"color",(1*(.3+.7*pw),.16*pw+.02,.05*pw,1)) for v in y.vein]; cw.set(y,t,.55+.75*pw); H=y.hand(0)
        p0=(.12,-.3,1.35); q=pulse(t,.28,.31,.33,.4); [(setattr(o,'location',H+Vector((.12,0,0))),setattr(o,'scale',((.46-.06*i)*q+1e-3,)*3)) for i,o in enumerate(fl)]
        for i,g in enumerate(rg): u=seg(t,.3+i*.045,.6+i*.045); g.set((p0[0]+3.3*out(u),p0[1]*(1-u),1.35),.3+.95*out(u),.17*(1-u) if 0<u<1 else 0)
        burst(hit,(.25,-.1,1.35),t,.3,.56,1.5); burst(dirt,(-.3,0,.1),t,.29,.6,1.5,.8)
        k=out(seg(t,.31,.45)); dn=ease(seg(t,.5,.6)); bk=ease(seg(t,.86,.98)); fx=.95+1.95*k; rc=1-.75*ease(seg(t,.64,.76)); f.set((fx*(1-bk)+.95*bk,0,(.55*sin(pi*k)*.6+.25*k)*(1-dn)),180,arm=80*k*(1-bk)*rc,arm2=70*k*(1-bk)*rc,spread=.5*k*(1-bk)*rc,lean=(-.55*rc+.3*(1-rc))*k*(1-bk),walk=.35*k*(1-bk),fall=0)
        w=seg(t,.43,.72); back=ease(seg(t,.88,.98))
        for o,l,v in W:
            if w<=0 or back>=1: o.location=l; o.rotation_euler=(0,0,0); o.scale=(.5,)*3; continue
            d=Vector((.35+1.25*abs(v[0])*(1.2-.25*abs(l.y)),l.y*.75+v[1]*.6,(l.z-.8)*.75+v[2]*.4)); q=l+d*out(w)+Vector((0,0,1.3*w-3.2*w*w)); q.z=max(.14,q.z); q=q.lerp(l,back); o.location=q; e=(1-back)*w*4; o.rotation_euler=(v[3]*e,v[4]*e,v[5]*e); o.scale=(.5*(1-.35*w*(1-back)),)*3
        return [("YOU",(x,0,2.25)),("FOE",(fx*(1-bk)+.95*bk,0,2.35))]
    return fr
def E_blackwhip():    # three whips leave the arm, coil round the foe, pull it close
    ground(); cam((.6,-12.4,3.9),(.42,0,1.2)); y=hero(); f=foe(); cw=Cowl(3); wh=[Whip() for _ in range(3)]; co=[Whip(12,.1) for _ in range(3)]; fx=Bits(18,WTEAL,.06,4)
    def fr(t):
        go=ease(seg(t,.08,.24)); coil=ease(seg(t,.2,.34)); pull=ease(seg(t,.44,.6)); rel=ease(seg(t,.8,.88)); hm=ease(seg(t,.86,.98)); X=3.0-2.75*pull+2.75*hm
        y.set((-2.1,0,0),0,arm=-20*pulse(t,0,.05,.07,.1)+92*pulse(t,.05,.12,.84,.95)-22*pulse(t,.44,.54,.7,.82),arm2=-18*pull*(1-rel),lean=.12*go*(1-rel)-.24*pulse(t,.42,.52,.66,.8),walk=.4*pulse(t,.05,.15,.8,.92)); scarf(y,t,.5); cw.set(y,t,.6); H=y.hand(0)
        s=coil*(1-rel); f.set((X,0,.16*pulse(t,.42,.5,.56,.62)),180,arm=60*pulse(t,.1,.2,.24,.32)+8*s,arm2=60*pulse(t,.1,.2,.24,.32)+8*s,lean=.13*pulse(t,.42,.5,.56,.64)+.05*sin(tau*6*t)*s,walk=.3*pulse(t,.42,.5,.54,.62))
        k=go*(1-rel); T=Vector((X-.25,0,1.15)); slack=(1-.86*coil)+.0; 
        for i,w in enumerate(wh):
            def fn(u,i=i): p=H.lerp(T+Vector((0,0,.42*(i-1))),u); e=sin(pi*min(u,1))**.8; a=tau*(u*1.3-t*3)+i*2.1; return p+Vector((0,cos(a)*.5*slack*e+(i-1)*.16*e,sin(a)*.62*slack*e+(i-1)*.24*e+.12*e))
            w.set(fn,k)
        for i,w in enumerate(co):
            def fn(u,i=i): a=pi+tau*1.0*u*(1 if i%2 else -1); c=abs(cos(a))+abs(sin(a)); R=1/max(abs(cos(a))/.24,abs(sin(a))/.5); z=.86+.27*i+.1*(u-.5)+.16*pulse(t,.42,.5,.56,.62); return (X+(z-.7)*.13*pulse(t,.42,.5,.56,.64)+cos(a)*R,sin(a)*R,z)
            w.set(fn,s if s>.03 else 0,1)
        fx.set(lambda q:((X+(q[0]-.5)*.9,(q[1]-.5)*1.1,.3+((q[2]+2*t)%1)*1.7),s*sin(pi*((q[2]+2*t)%1)))); return [("YOU",(-2.1,0,2.25)),("FOE",(X,0,2.3))]
    return fr
def E_float():        # step off the ground, hang in the air above the foe's reach, dash down and kick, drift back up
    ground(); cam((.5,-13.4,3.5),(.42,0,1.95)); y=hero(); f=foe(); cw=Cowl(3); air=Bits(30,PINK,.095,4); tr=[box((1,1,1),(0,0,-9),PINK,"glow") for _ in range(5)]; hit=Bits(22,(1,.85,.93,1),.12,3); sw=sword((.6,.64,.72,1),"solid",f.ar[1]); sw.location=(0,0,-.6); sw.rotation_euler=(0,pi/2,0)
    def pos(t):
        up=ease(seg(t,.03,.2)); d=ease(seg(t,.52,.62)); b=ease(seg(t,.68,.84)); dn=ease(seg(t,.86,.99)); hx=-2.2+1.1*ease(seg(t,.2,.45)); hz=1.95*up+.09*sin(tau*3*t)*up*(1-d); p=Vector((hx,0,hz)); p=p.lerp(Vector((.86,0,.75)),d); p=p.lerp(Vector((-2.2,0,1.95)),b); return p.lerp(Vector((-2.2,0,0)),dn)
    def fr(t):
        p=pos(t); a=min(1,p.z/1.0); d=pulse(t,.5,.6,.64,.74); y.set(p,0,arm=28*a+-50*d,arm2=22*a-60*d,spread=.42*a,walk=(.22*a)*(1-d),lean=.1*a-.5*d); y.lg[0].rotation_euler.y=.22*a*(1-d)-1.25*d; y.lg[1].rotation_euler.y=-.1*a*(1-d)+.55*d; scarf(y,t,.45+.4*d,.5*a); cw.set(y,t,.55)
        sl=[l.matrix_world@Vector((0,0,-.68)) for l in y.lg]; 
        def fn(q): u=(q[2]+3*t)%1; s=sl[int(q[0]*2)%2]; return ((s.x+(q[1]-.5)*.3-.1*u,s.y+(q[3]-.5)*.26,max(.05,s.z-u*.85)),a*(1-d)*(1-u)*min(1,u*8))
        air.set(fn); v=pos(t)-pos(t-.02); sp=min(1,v.length/.3)
        for i,o in enumerate(tr): q=p+Vector((0,(i%2-.5)*.34,.45+.27*i)); link(o,q-v*3.2*(1-.1*i)-v.normalized()*.3 if v.length>1e-4 else q,q-v*.6 if v.length>1e-4 else q+Vector((.01,0,0)),.075*sp*(1 if .5<t<.63 else 0))
        s=pulse(t,.28,.36,.4,.48); k=out(seg(t,.61,.72)); bk=ease(seg(t,.88,.99)); f.set((1.75+1.5*k*(1-bk),0,.35*sin(pi*k)),180,arm=0,arm2=20+140*s+40*k*(1-bk),lean=-.5*k*(1-bk)+.05,spread=.35*k*(1-bk),walk=.3*s); burst(hit,(1.5,-.1,1.3),t,.6,.84,1.4)
        return [("YOU",(p.x,0,p.z+2.2)),("FOE",(1.75+1.5*k*(1-bk),0,2.45))]
    return fr
class Bolt3:          # the warning: a thick yellow zigzag made of blocks
    def __init__(s,col=(1,.78,.05,1)):
        s.p=bpy.data.objects.new("bolt",None); C.objects.link(s.p); q=[(.2,.62),(-.06,.3),(.12,.26),(-.2,-.16)]
        for i in range(3): a,b=Vector((q[i][0],0,q[i][1])),Vector((q[i+1][0],0,q[i+1][1])); o=box((1,1,1),(0,0,0),col,"glow",s.p); link(o,a,b,.12+.03*(i==0),.1)
    def set(s,loc,k,tilt=0): s.p.location=loc; s.p.scale=(max(k,1e-3),)*3; s.p.rotation_euler=(0,tilt,0)
def E_danger_sense(): # a foe sneaks up from behind; the bolt snaps at the head; you are gone before the sword lands
    ground(); cam((.5,-12.2,4.0),(-.1,0,1.25)); y=hero(); f=foe(); cw=Cowl(3); b=Bolt3(); sp=[box((1,1,1),(0,0,-9),(1,.8,.1,1),"glow") for _ in range(6)]; sw=sword((.62,.66,.74,1),"solid",f.ar[0]); sw.location=(0,0,-.6); sw.rotation_euler=(0,pi/2,0); gh=[box((1,1,1),(0,0,-9),GREEN,"glow") for _ in range(4)]; dirt=Bits(16,(.11,.07,.04,1),.14,8,"solid")
    def fr(t):
        creep=seg(t,0,.27); bk=ease(seg(t,.82,.97)); fx=-3.0+1.75*creep-1.75*bk; swing=165*ease(seg(t,.2,.29))-115*ease(seg(t,.36,.41))-50*ease(seg(t,.66,.76)); f.set((fx,0,0),0,arm=20+swing,arm2=-10,walk=.45*sin(tau*9*t)*(pulse(t,0,.03,.24,.28)+pulse(t,.82,.85,.93,.97)),lean=.12+.3*pulse(t,.36,.41,.62,.72))
        d=ease(seg(t,.33,.39)); hm=ease(seg(t,.8,.95)); g=d*(1-hm); x=-.1+1.05*g; yy=-.95*g; face=180*ease(seg(t,.35,.46))*(1-ease(seg(t,.78,.88))); y.set((x,yy,.42*sin(pi*seg(t,.33,.41))),face,arm=12*(1-g)+70*g,arm2=8+38*g,walk=.4*g,lean=.1*g,head=-.12*pulse(t,.24,.28,.33,.37)); scarf(y,t,.35+.4*pulse(t,.33,.37,.4,.48)*(1)); cw.set(y,t,.55)
        k=pulse(t,.215,.245,.4,.46); j=1+.16*sin(tau*14*t); b.set((x-.5,yy-.1,2.02),k*j*1.15,-.25+.06*sin(tau*11*t)); u=seg(t,.23,.36)
        for i,o in enumerate(sp): a=-1.9+i*.55; c=Vector((-.1,-.45,1.7)); v=Vector((sin(a),0,cos(a))); link(o,c+v*(.42+.35*u),c+v*(.6+.55*u),.055*(1-u) if 0<u<1 else 0)
        for i,o in enumerate(gh): z=.35+.38*i; e=pulse(t,.33,.36,.39,.45); link(o,(x-1.0*e-.1,yy+.9*e,z),(x-.2,yy+.2,z),.05*e)
        burst(dirt,(-.35,0,.08),t,.4,.62,.9,.7); return [("YOU",(x,yy,2.95 if k>.1 else 2.3)),("FOE",(fx,0,2.55 if t<.36 or t>.7 else 2.2))]
    return fr
def puff_me():        # a round puff built from little blocks
    R=3.3; ins=lambda p: sum(c*c for c in p)<R*R; v=[];f=[]; rg=range(-4,5); D=[((1,0,0),(0,1,0),(0,0,1)),((0,1,0),(0,0,1),(1,0,0)),((0,0,1),(1,0,0),(0,1,0))]
    for a in rg:
        for b in rg:
            for c in rg:
                if not ins((a,b,c)): continue
                for n,u,w in D:
                    for s in(1,-1):
                        if ins((a+n[0]*s,b+n[1]*s,c+n[2]*s)): continue
                        i=len(v); q=[(-1,-1),(1,-1),(1,1),(-1,1)][::s]
                        for su,sw_ in q: v.append(tuple(((a,b,c)[k]+(n[k]*s+u[k]*su+w[k]*sw_)*.5)/R for k in range(3)))
                        f.append((i,i+1,i+2,i+3))
    return frompy(v,f)
def E_move(kind):     # the other ways to Smash, each with its own body move and its own way to throw the foe
    def scene():
        ground(); cam(*dict(kick=((.8,-12.4,3.6),(.75,0,1.25)),headbutt=((.6,-12.4,3.6),(.5,0,1.25)),upper=((.3,-12.6,3.6),(.1,0,2.05)),axe=((.1,-12.6,3.8),(-.1,0,1.75)))[kind]); y=hero(); f=foe(); cw=Cowl(5); rg=[Ring(14) for _ in range(3)]; hit=Bits(26,(.85,1,.9,1),.12,3); dirt=Bits(34,(.11,.07,.04,1),.19,8,"solid"); lv=[box((.03,.02,s*P),(xx*P,-2.35*P,z*P),HOT,"glow",y.lg[0]) for xx,z,s in((.8,-2,4),(-.7,-4.4,4),(.6,-6,2.6))]; tr=[box((1,1,1),(0,0,-9),GREEN,"glow") for _ in range(5)]
        fl=[box((1,1,1),(0,0,-9),c,"glow",rot=q) for c,q in(((1,1,.92,1),(.6,.5,.2)),((.6,1,.7,1),(.2,1.1,.9)))]
        def fr(t):
            wind=pulse(t,.03,.2,.25,.31); h=ease(seg(t,.26,.32))*(1-ease(seg(t,.6,.76))); back=ease(seg(t,.78,.95)); step=ease(seg(t,.22,.32))*(1-back); rc=ease(seg(t,.86,.98)); k=out(seg(t,.32,.46)); gone=k*(1-rc); q=pulse(t,.29,.32,.34,.41); near=leg2=None; z=0; face=0; fz=.4*sin(pi*k); fx=1.0+2.0*gone; fl_=0; ln=-.55*gone*(1-.8*ease(seg(t,.62,.76)))
            if kind=="kick": x=-1.6+1.5*step; y.set((x,0,.12*h),0,arm=-35*h+20*wind,arm2=45*h-30*wind,lean=.22*wind-.5*h); y.lg[0].rotation_euler.y=.75*wind-1.62*h; y.lg[1].rotation_euler.y=-.15*wind+.38*h; C0=(.72,-.1,1.12)
            elif kind=="upper": x=-1.6+1.75*step; z=.85*pulse(t,.29,.4,.46,.62); y.set((x,0,z-.0),0,arm=-55*wind+168*h,arm2=30*wind-35*h,lean=.42*wind-.12*h,walk=.45*wind-.3*h); C0=(.78,-.1,1.75); up=out(seg(t,.32,.52)); dn=seg(t,.52,.72)**2; fz=2.3*up*(1-dn); fx=1.0+.5*k*(1-rc); ln=-.5*gone*(1-ease(seg(t,.72,.8))); gone*=1-ease(seg(t,.72,.8))
            elif kind=="headbutt": x=-1.6+1.75*step; y.set((x,0,0),0,arm=-45*h-30*wind,arm2=-45*h-30*wind,lean=-.38*wind+.62*h,head=-.25*wind+.2*h,walk=.3*wind-.5*h,spread=.25*h); C0=(.78,-.1,1.55); fx=1.0+1.55*gone; fz=.12*sin(pi*k); w=pulse(t,.46,.52,.72,.84); ln=-.42*gone*(1-w)+.12*w*sin(tau*4*t)
            else: ju=ease(seg(t,.04,.2)); x=-1.7+1.75*ease(seg(t,.06,.32))*(1-back); z=2.0*ju*(1-seg(t,.24,.32)**2)+(1.0*sin(pi*back) if back<1 else 0); h=ease(seg(t,.25,.32))*(1-ease(seg(t,.5,.66))); wind=pulse(t,.08,.2,.25,.31); y.set((x,0,z),0,arm=60*wind-30*h,arm2=80*wind-40*h,spread=.4*wind,lean=-.25*wind+.3*h); y.lg[0].rotation_euler.y=-2.5*wind-.75*h; y.lg[1].rotation_euler.y=.45*wind+.35*h; C0=(.72,-.1,.75); d=ease(seg(t,.32,.37))*(1-ease(seg(t,.74,.9))); fx=.95; fz=0; ln=.95*d; gone=0; k=0
            if kind=="axe": f.set((fx,0,-.12*d),180,arm=30*d,arm2=30*d,lean=ln,walk=.5*d)
            else: f.set((fx,0,fz),180,arm=75*gone,arm2=65*gone,spread=.45*gone,lean=ln,walk=.35*gone)
            scarf(y,t,.4+.45*q,.2*h); pw=pulse(t,.05,.2,.55,.75); cw.set(y,t,.5+.7*pw); [setattr(v,"color",((.3+.7*pw),.15*pw+.02,.05*pw,1)) for v in y.vein+lv]
            [(setattr(o,"location",C0),setattr(o,"scale",((.44-.06*i)*q+1e-3,)*3)) for i,o in enumerate(fl)]; burst(hit,C0,t,.32,.6,1.4); burst(dirt,(C0[0],0,.1) if kind=="axe" else (x,0,.08),t,.31,.7 if kind=="axe" else .56,2.3 if kind=="axe" else 1.1,1.1 if kind=="axe" else .5)
            for i,g in enumerate(rg):
                u=seg(t,.32+.04*i,.58+.04*i); th=.15*(1-u) if 0<u<1 else 0
                if kind in("kick","headbutt"): g.set((C0[0]+(2.6 if kind=="kick" else 1.5)*out(u),0,C0[2]),.25+(.85 if kind=="kick" else .7)*out(u),th)
                else:
                    r0=(.3+.75*out(u)) if kind=="upper" else (.4+1.9*out(u))
                    for j,o in enumerate(g.o): a=tau*j/14; o.location=(C0[0]+cos(a)*r0,sin(a)*r0,C0[2]+2.3*out(u) if kind=="upper" else .35+.55*sin(pi*u)*(1+.5*(j%2))+.2*i); o.rotation_euler=(0,0,a); o.scale=(max(th,1e-3),max(tau*r0/14*.62 if th>.004 else 0,1e-3),max(th*1.3,1e-3))
            for i,o in enumerate(tr): e=pulse(t,.25,.29,.31,.37); p=Vector((x,(i%2-.5)*.4,.5+.3*i+z)); d2=Vector((-1,0,.9)) if kind=="axe" else Vector((-.3,0,-1)) if kind=="upper" else Vector((-1,0,0)); link(o,p+d2*(.25+.9*e),p+d2*.25,.055*e)
            return [("YOU",(x,0,z+2.25)),("FOE",(fx-.3*(ln if kind=="axe" else 0),0,fz+(2.3 if kind!="axe" else 2.3-.7*(ln>.4))))]
        return fr
    return scene
def spiral(w,m,R,z0,z1,turns,k,ph=0,c=(0,0)):      # a whip wound round a limb; it follows the limb
    def fn(u): a=ph+tau*turns*u; return m@Vector((c[0]+cos(a)*R[0],c[1]+sin(a)*R[1],z0+(z1-z0)*u))
    w.set(fn,k,.8)
def E_bw_swing():     # hook a beam, swing under it like a rope, let go and land on the other side; then back again
    ground(); cam((0,-15.5,3.4),(0,0,3.0)); y=hero(); cw=Cowl(3); w=Whip(24,.13); A=Vector((0,0,5.35)); st=lambda k:(.24*k,.25*k,.28*k,1); r=random.Random(3); puff=Bits(16,(.11,.07,.04,1),.14,8,"solid")
    for sx in(-1,1):
        for j in range(6): box((1,1,1),(sx*4.6,1.6,.5+j),st(r.uniform(.8,1.2)))
    for i in range(-5,6): box((1,1,1),(i*.92,1.6,6.2),st(r.uniform(.8,1.2)))
    for j in(0,1): box((.7,.8,.5),(0,1.1-.75*j,5.75),st(1-.1*j))
    L=3.15
    def fr(t):
        sg=1 if t<.5 else -1; v=(t*2)%1; top=lambda th:(A.x+L*sin(th),A.z-L*cos(th)-1.9); j=ease(seg(v,.06,.24)); T=1.0; s0=top(-T); s1=top(T)
        if v<.24: x=-3.7+(s0[0]+3.7)*j; z=s0[1]*j+.5*sin(pi*j)
        elif v<.72: th=-T*cos(pi*seg(v,.24,.72)); x,z=top(th)
        else: q=seg(v,.72,.92); x=s1[0]+(3.7-s1[0])*q; z=max(0,s1[1]*(1-q)+1.3*q*(1-q)*2)
        on=pulse(v,.14,.23,.71,.76); th=-T*cos(pi*seg(v,.24,.72)); mid=pulse(v,.22,.3,.66,.74); fl=pulse(v,.72,.78,.86,.93)
        y.set((sg*x,0,z),0 if sg>0 else 180,arm=178*on+60*fl,arm2=30*mid+70*fl-20*pulse(v,.0,.04,.08,.14),lean=-.75*th*mid*1.0+.2*fl,walk=.35*mid+.3*fl); y.lg[0].rotation_euler.y+=.5*th*mid; y.lg[1].rotation_euler.y+=.5*th*mid; scarf(y,t,.5); cw.set(y,t,.55)
        H=y.hand(0); w.set(lambda u:H.lerp(A,u)+Vector((sin(tau*(u*1.5-t*4))*.12*(1-mid)*sin(pi*u),0,0)),on); burst(puff,(sg*3.7,0,.05),v,.9,.999,.8,.5); return [("YOU",(sg*x,0,z+2.35 if on<.3 else z+1.1)) ] if on<.3 else [("YOU",(sg*x-sg*.95,0,z+1.0))]
    return fr
def E_bw_body():      # out of the back, the shoulders and the hips at once: four foes caught, lifted, dropped
    ground(); cam((0,-14.2,5.2),(0,.4,1.55)); y=hero(); cw=Cowl(4); F=[(-2.9,-.3),(2.9,-.3),(-1.7,2.1),(1.8,2.1)]; fs=[foe() for _ in F]; src=[(-.12,-.3,.6),(.1,-.3,.55),(-.14,.24,.62),(-.14,-.05,.55),(-.16,.12,.5),(-.16,-.12,.5)]; wh=[Whip(20,.14) for _ in range(6)]; co=[[Whip(11,.09) for _ in range(2)] for _ in F]; dirt=[Bits(9,(.11,.07,.04,1),.15,8+i,"solid") for i in range(4)]
    def fr(t):
        go=ease(seg(t,.08,.26)); s=ease(seg(t,.22,.34)); up=ease(seg(t,.36,.5)); off=ease(seg(t,.76,.82)); dn=seg(t,.76,.84)**2; k=go*(1-ease(seg(t,.8,.93))); hold=s*(1-off); sh=pulse(t,.02,.1,.8,.95)
        y.set((0,0,0),-90+0,arm=35*sh,arm2=35*sh,spread=.75*sh,lean=.1*sh,walk=.12*sh); scarf(y,t,.25,.3); cw.set(y,t,.6+.3*sh); bpy.context.view_layer.update(); m=y.bd.matrix_world
        for i,(f,(fx,fy)) in enumerate(zip(fs,F)):
            z=(1.25+.2*(i%2)+.1*sin(tau*2*t+i))*up*(1-dn); X=fx*(1-.12*up*(1-dn)); fc=math.degrees(math.atan2(-fy,-fx)); f.set((X,fy,z),fc,arm=20*hold,arm2=20*hold,spread=.1,lean=.06*sin(tau*6*t+i)*hold+.5*pulse(t,.83,.86,.9,.97),walk=.45*sin(tau*5*t+i*1.7)*up*(1-dn)); P0=m@Vector(src[i]); T=Vector((X,fy,z+1.05)); 
            def fn(u,P0=P0,T=T,i=i): e=sin(pi*min(1,u)); return P0.lerp(T,u)+Vector((.3*cos(tau*(u-t*2)+i)*e*(1-.6*s),0,(.75+.35*(i%2))*e+.3*sin(tau*(u-t*2)+i)*e*(1-.6*s)))
            wh[i].set(fn,k)
            for q,w in enumerate(co[i]):
                def f2(u,q=q,X=X,fy=fy,z=z,fc=math.radians(fc)): a=tau*u; R=1/max(abs(cos(a))/.24,abs(sin(a))/.5); p=Matrix.Rotation(fc,3,'Z')@Vector((cos(a)*R,sin(a)*R,0)); return Vector((X,fy,z+.9+.3*q))+p
                w.set(f2,hold if hold>.03 else 0,1)
            burst(dirt[i],(fx,fy,.08),t,.83,.98,.8,.5)
        for i in(4,5):
            P0=m@Vector(src[i]); sd=1 if i==4 else -1
            def fn(u,P0=P0,sd=sd): return P0+Vector((sd*(.25+.75*u)*u*1.1+.2*sin(tau*(u*1.1-t*2))*u,.35*u,2.0*u-.55*u*u*u))
            wh[i].set(fn,k*.95,.3)
        return [("YOU",(0,-.2,2.45 if k<.1 else .0-.18))]+[("FOE",(a[0]*(1-.12*up*(1-dn)),a[1],(1.25+.2*(i%2))*up*(1-dn)+2.35)) for i,a in enumerate(F)]
    return fr
def E_bw_brace():     # nearly down; whips come out of the back, wind round chest, arm and legs, stand you up, and you fight on
    ground(); cam((.95,-12,3.4),(.75,0,1.2)); y=hero(); f=foe(); cw=Cowl(4); wt=Whip(30,.075); wa=Whip(26,.065); wa2=Whip(26,.065); wl=[Whip(24,.07) for _ in range(2)]; fr2=[Whip(16,.1) for _ in range(2)]; hit=Bits(24,(.85,1,.9,1),.12,3); rg=[Ring(14) for _ in range(2)]; sw=sword((.62,.66,.74,1),"solid",f.ar[1]); sw.location=(0,0,-.6); sw.rotation_euler=(0,pi/2,0)
    def fr(t):
        hurt=1-ease(seg(t,.36,.5))*(1-ease(seg(t,.9,.99))); k=ease(seg(t,.14,.36))*(1-ease(seg(t,.86,.95))); wind=pulse(t,.5,.57,.59,.63); h=pulse(t,.59,.64,.72,.82); sx=.95*ease(seg(t,.56,.64))*(1-ease(seg(t,.82,.94))); x=-1.0+sx; tr=.03*sin(tau*13*t)*hurt
        y.set((x,0,-.13*hurt),0,arm=15*hurt-55*wind+96*h,arm2=48*hurt+30*wind-30*h,lean=.62*hurt+tr-.12*wind+.28*h,head=.3*hurt,walk=.5*hurt-.2*wind+.5*h); scarf(y,t,.2+.5*h); cw.set(y,t,.1+1.0*(1-hurt)); bpy.context.view_layer.update(); m=y.bd.matrix_world
        spiral(wt,m,(.2,.3),.62,.1,2,k); spiral(wa,y.ar[0].matrix_world,(.17,.17),.04,-.48,2,k,1); spiral(wa2,y.ar[1].matrix_world,(.17,.17),.04,-.48,2,k,1)
        for i,l in enumerate(y.lg): spiral(wl[i],l.matrix_world,(.165,.165),-.06,-.4,1.5,k,.5)
        for i,w in enumerate(fr2):
            P0=m@Vector((-.14,(i-.5)*.24,.5)); w.set(lambda u,P0=P0,i=i:P0+Vector((-.75*u+.14*sin(tau*(u-2*t)+i*2)*u,(i-.5)*.5*u,.95*u-.4*u*u)),k*.95,.25)
        g=out(seg(t,.64,.76)); rc=ease(seg(t,.86,.98)); gg=g*(1-rc); f.set((1.75+1.35*gg,0,.4*sin(pi*g)),180,arm2=25+110*pulse(t,.46,.54,.6,.66),arm=60*gg,lean=-.5*gg,spread=.35*gg,walk=.3*gg+.25*pulse(t,.46,.52,.58,.64)); burst(hit,(.95,-.1,1.32),t,.63,.86,1.3)
        for i,o in enumerate(rg): u=seg(t,.635+.04*i,.84+.04*i); o.set((1.0+1.7*out(u),0,1.3),.28+.75*out(u),.14*(1-u) if 0<u<1 else 0)
        return [("ALMOST DOWN" if hurt>.5 else "STILL STANDING",(x+.25*hurt,0,2.3-.2*hurt)),("FOE",(1.75+1.35*gg,0,2.4))]
    return fr
def E_bw_friend():    # a friend slips off a ledge; the whip catches them in the air and sets them back
    ground(); cam((.4,-14.4,3.9),(.6,0,2.75)); y=hero(); a=ally(); cw=Cowl(3); w=Whip(24,.14); co=[Whip(12,.09) for _ in range(2)]; r=random.Random(5)
    for i in range(3):
        for j in range(3):
            for k in range(2): g=r.uniform(.8,1.2); box((1,1,1),(2.7+i,-.5+k,.5+j),(.24*g,.25*g,.28*g,1))
    def fr(t):
        wob=pulse(t,.02,.06,.1,.14); st=ease(seg(t,.08,.15)); fall=seg(t,.13,.27)**2; b=ease(seg(t,.42,.62)); o=ease(seg(t,.58,.74)); d=ease(seg(t,.72,.82)); ax=2.75-1.25*st+1.25*o; az=3.0-1.85*fall-.18*sin(pi*seg(t,.27,.42))+2.4*b-.55*d; s=ease(seg(t,.2,.29))*(1-ease(seg(t,.82,.88))); go=ease(seg(t,.13,.25))*(1-ease(seg(t,.84,.94))); pan=pulse(t,.1,.15,.3,.42)
        a.set((ax,0,az),180,arm=150*pan+30*wob,arm2=120*pan+30*wob+150*pulse(t,.86,.9,.95,.99),spread=.6*pan,lean=.35*pan,walk=.45*sin(tau*7*t)*pulse(t,.13,.16,.55,.7))
        y.set((-2.0,0,0),0,arm=(62+58*b-10*d)*pulse(t,.1,.17,.86,.96),arm2=-20*go,lean=.15*pulse(t,.1,.17,.26,.34)-.2*pulse(t,.4,.5,.6,.72),walk=.35*go); scarf(y,t,.45); cw.set(y,t,.6); H=y.hand(0); T=Vector((ax-.25,0,az+1.05))
        w.set(lambda u:H.lerp(T,u)+Vector((0,.1*sin(tau*(u-3*t)),(.35-.2*s)*sin(pi*min(1,u))*(1+.5*sin(tau*(u-3*t))))),go)
        for q,c in enumerate(co): c.set(lambda u,q=q:(ax+cos(tau*u)/max(abs(cos(tau*u))/.24,abs(sin(tau*u))/.5),sin(tau*u)/max(abs(cos(tau*u))/.24,abs(sin(tau*u))/.5),az+.92+.28*q),s if s>.03 else 0,1)
        return [("YOU",(-2.0,0,2.3)),("FRIEND",(ax,0,az+2.3))]
    return fr
BLU=(.0,.17,1,1);LBL=(.3,.75,1,1);CY=(.12,1,.9,1);rad=math.radians
def night():          # late evening, so the light of the power carries the picture
    b=S.world.node_tree.nodes.get("Background"); b.inputs[0].default_value=(.035,.06,.16,1); s=[o for o in C.objects if o.type=='LIGHT']; s[0].data.energy=.75; s[0].data.color=(.6,.72,1)
    for o in s[1:]: o.data.energy=1.0
def keys(K,t):        # pose table: every number glides from one row to the next
    for a,b in zip(K,K[1:]):
        if a[0]<=t<=b[0]: u=ease((t-a[0])/(b[0]-a[0])); return [p+(q-p)*u for p,q in zip(a[1:],b[1:])]
    return list(K[-1][1:])
def pose(y,v):        # x y z | yaw pitch | lean twist head | arm0 out0 arm1 out1 | leg0 leg1 (degrees, forward is plus)
    x,yy,z,yaw,pit,lean,tw,hd,a0,s0,a1,s1,l0,l1=v; y.r.location=(x,yy,z); y.r.rotation_euler=(0,rad(pit),rad(yaw)); y.bd.rotation_euler=(0,rad(lean),rad(tw)); y.h.rotation_euler=(0,rad(hd),-rad(tw)*.8); y.ar[0].rotation_euler=(-rad(s0),-rad(a0),0); y.ar[1].rotation_euler=(rad(s1),-rad(a1),0); y.lg[0].rotation_euler=(0,-rad(l0),0); y.lg[1].rotation_euler=(0,-rad(l1),0)
def limbs(y): bpy.context.view_layer.update(); return [a.matrix_world@Vector((0,0,-9.5*P)) for a in y.ar]+[l.matrix_world@Vector((0,0,-10*P)) for l in y.lg]
def rimmat():
    m=bpy.data.materials.new("rim"); m.use_nodes=True; n=m.node_tree.nodes; L=m.node_tree.links; n.clear(); o=n.new("ShaderNodeOutputMaterial"); oi=n.new("ShaderNodeObjectInfo"); e=n.new("ShaderNodeEmission"); tr=n.new("ShaderNodeBsdfTransparent"); mx=n.new("ShaderNodeMixShader"); g=n.new("ShaderNodeNewGeometry"); L.new(oi.outputs["Color"],e.inputs[0]); e.inputs[1].default_value=1.3; L.new(g.outputs["Backfacing"],mx.inputs[0]); L.new(tr.outputs[0],mx.inputs[1]); L.new(e.outputs[0],mx.inputs[2]); L.new(mx.outputs[0],o.inputs[0]); MAT["rim"]=m
class Power:          # the look of the power on the body: a bright edge round every part, wild hair with lit tips, fire from the eyes, flames off hands and feet, thick streaks behind every limb
    def __init__(s,y,rim=BLU,tip=CY,n=9):
        rimmat(); s.y=y; s.rim=[]; kids=[o for o in y.r.children_recursive if o.type=='MESH']
        for o in kids: s.rim.append((ob(o.data,"rim",rim,o.location[:],o.scale[:],o.parent,o.rotation_euler[:]),Vector(o.scale)))
        r=random.Random(11); s.hair=[]
        for i in range(17):
            a=(i%6-2.5)*1.5; b=(i//6)*2.7-3.2; e=bpy.data.objects.new("hr",None); C.objects.link(e); e.parent=y.h; e.location=((-b)*P,a*P,(7.6-.5*(b<-2))*P); ln=r.uniform(3.4,5.6); tl=-(.35+.42*(i//6)); e.rotation_euler=(-a*.11,-.25+tl*.75+r.uniform(-.15,.15),0); box((1.9*P,1.7*P,ln*P),(0,0,ln/2*P),(.03,.05,.045,1),"solid",e); box((1.35*P,1.2*P,2.4*P),(0,0,(ln+1)*P),tip,"glow",e); box((.75*P,.7*P,1.4*P),(0,0,(ln+2.7)*P),(.6,1,.95,1),"glow",e); s.hair.append((e,e.rotation_euler.copy(),i))
        s.eye=[(box((1,1,1),(0,0,-9),CY if j else (.8,1,1,1),"glow",y.h),sd,j) for sd in(-1,1) for j in range(6)]; s.fl=[(box((1,1,1),(0,0,-9),(rim,LBL if rim==BLU else tip,rim)[i%3],"glow"),i%4,i) for i in range(44)]; s.tr=[[box((1,1,1),(0,0,-9),rim,"glow") for _ in range(n)] for _ in range(4)]; s.tc=[[box((1,1,1),(0,0,-9),(.55,.9,1,1),"glow") for _ in range(n-3)] for _ in range(4)]; s.n=n
    def set(s,t,fn,k,trail=1,fire=1,dt=.0055,w=(.25,.25,.22,.22)):     # fn(t) puts the body in its pose; it is asked for the moments before too, that gives true motion streaks
        hist=[]
        for j in range(s.n,-1,-1): fn((t-j*dt)%1 if t-j*dt>=0 else 0); hist.append(limbs(s.y))
        hist.reverse(); now=hist[0]
        for q in range(4):
            for bs,mul in((s.tr[q],1),(s.tc[q],.5)):
                for j,o in enumerate(bs): a,b=hist[j][q],hist[j+1][q]; d=(a-b).length; link(o,a,b,w[q]*mul*(1-j/len(bs))**.7*trail*min(1,d*9) if d>.012 else 0)
        for o,sz in s.rim: o.scale=sz+Vector((.055,)*3)*k; o.hide_render=k<.05
        for e,ro,i in s.hair: e.rotation_euler=(ro.x,ro.y+.1*sin(tau*(3*t+i*.23)),0); e.scale=(1,1,.62+.45*k+.07*k*sin(tau*(4*t+i*.31)))
        for o,sd,j in s.eye: q=1-j/6; o.location=((4.5-1.5*j)*P,sd*(2.3+.55*j+(1.6 if j>1 else 0)+.35*sin(tau*(4*t)-j))*P,(3.7+.8*j+.5*sin(tau*4*t-j*1.1))*P); o.scale=(max(2.5*P*q*k,1e-4),max(1.7*P*q*k,1e-4),max(2.2*P*q*k,1e-4))
        for o,q,i in s.fl: u=(i*.618+5*t)%1; a=i*2.4; p=now[q]; o.location=(p.x+cos(a)*.13*(1-u*.4)+.1*sin(tau*(u+i*.2))*u,p.y+sin(a)*.13*(1-u*.4),p.z+.95*u-.05); o.scale=(max(.17*(1-u)*k*fire,1e-3),)*2+(max(.26*(1-u)*k*fire,1e-3),); o.rotation_euler.z=a
        return now
class Web:            # lightning that shoots out of one point in all directions, forks, then thins out
    def __init__(s,n=13,seed=5,col=LBL,R=2.6):
        r=random.Random(seed); s.b=[]
        for i in range(n):
            a=tau*i/n+r.uniform(-.2,.2); el=r.uniform(-.12,1.15); d=Vector((cos(a)*cos(el),abs(sin(a))*cos(el)*.9+.12,sin(el))); pts=[Vector((0,0,0))]
            for j in range(6): pts.append(d*R*(j+1)/6*r.uniform(.85,1.15)+Vector([r.uniform(-.2,.2)*(1+j*.25) for _ in range(3)]))
            fk=[pts[3],pts[3]+d*.5+Vector([r.uniform(-.45,.45) for _ in range(3)]),pts[3]+d*1.0+Vector([r.uniform(-.7,.7) for _ in range(3)])]
            s.b.append(([(box((1,1,1),(0,0,-9),(.75,.95,1,1) if j<3 else col,"glow"),pts[j],pts[j+1],j/8) for j in range(6)]+[(box((1,1,1),(0,0,-9),col,"glow"),fk[j],fk[j+1],.5+j/6) for j in range(2)]))
    def set(s,c,g,k,w=.075):
        for b in s.b:
            for o,p,q,u in b: e=max(0,min(1,(g-u)*8)); a=Vector(c)+p; z=Vector(c)+q; a.z=max(a.z,.06); z.z=max(z.z,.06); link(o,a,a.lerp(z,max(e,.01)),w*k*(1.15-u) if e>0 else 0)
class Star:           # the white flash of a hit: crossed blocks, no picture
    def __init__(s,c): s.o=[box((1,1,1),(0,0,-9),(1,1,.95,1) if i<2 else c,"glow",rot=(.6*i,.5+.7*i,.3*i)) for i in range(5)]
    def set(s,c,k,r=.5):
        for i,o in enumerate(s.o): o.location=c; z=max(r*k*(1-.09*i if i<2 else 1.05),1e-3); o.scale=(z,z,z) if i<2 else (max(3.4*r*k,1e-3),max(.09*k,1e-3),max(.09*k,1e-3))
def shake(t,H,a=.07): return sum(a*(1-seg(t,h,h+.09))*sin((t-h)*260) for h in H if t>=h)
def hring(rg,c,u,r0,r1,th):                  # a ring of air blocks round the upright line, always high above the ground
    n=len(rg.o); r=r0+(r1-r0)*out(u); w=th*(1-u) if 0<u<1 else 0
    for i,o in enumerate(rg.o): a=tau*i/n; o.location=(c[0]+cos(a)*r,c[1]+sin(a)*r,c[2]); o.rotation_euler=(0,0,a); o.scale=(max(w*1.3,1e-3),max(tau*r/n*.7 if w>.004 else 0,1e-3),max(w,1e-3))
class Mood:           # the whole world takes one colour for a moment (gear colours, the blue and magenta of Overdrive); hero and foe are lit as before
    def __init__(s,*men):
        m=bpy.data.materials["g"]; n=m.node_tree.nodes; L=m.node_tree.links; p=n.get("Principled BSDF"); src=p.inputs["Base Color"].links[0].from_socket; bw=n.new("ShaderNodeRGBToBW"); L.new(src,bw.inputs[0]); s.g=n.new("ShaderNodeMix"); s.g.data_type='RGBA'; s.g.blend_type='MULTIPLY'; s.g.inputs[0].default_value=1; L.new(bw.outputs[0],s.g.inputs[6]); s.m=n.new("ShaderNodeMix"); s.m.data_type='RGBA'; L.new(src,s.m.inputs[6]); L.new(s.g.outputs[2],s.m.inputs[7]); L.new(s.m.outputs[2],p.inputs["Base Color"]); L.new(s.g.outputs[2],p.inputs["Emission Color"]); s.p=p; s.w=S.world.node_tree.nodes.get("Background"); s.b=Vector(s.w.inputs[0].default_value[:3])
        s.men=[(o,o.color[:]) for f in men for o in f.r.children_recursive if o.type=='MESH']
    def set(s,c,k):
        c=Vector(c[:3]); s.g.inputs[7].default_value=(*(c*5),1); s.m.inputs[0].default_value=k; s.p.inputs["Emission Strength"].default_value=.55*k; s.w.inputs[0].default_value=(*s.b.lerp(c,k),1)
        for o,b in s.men: l=.3*b[0]+.5*b[1]+.2*b[2]; o.color=(*Vector(b[:3]).lerp(c*(l*2.6+.12),k*.55),1)
def put(f,v,at,lo):   # pose the foe so that the point lo of its body (in body space) lies on the point at
    pose(f,(0,0,0)+tuple(v)); bpy.context.view_layer.update(); f.r.location=Vector(at)-f.bd.matrix_world@Vector(lo); bpy.context.view_layer.update()
GOR=(.95,.2,.01);GGR=(.02,.55,.08);GPU=(.3,.05,.75)
def E_gearshift():    # Transmission: one uppercut that stays in the foe; the world stands still, each gear shift changes its colour and lifts the foe more; then the sky; the bang comes late
    ground(); y=hero(); night(); f=foe(); pw=Power(y); mo=Mood(f); H=[.15,.27,.39,.51]; UP=.65; st=[Star(c) for c in(LBL,(1,.6,.1,1),(.4,1,.4,1),(.8,.45,1,1))]; hb=[Bits(22,c,.13,i+3) for i,c in enumerate(((.7,.9,1,1),(1,.75,.2,1),(.6,1,.5,1),(.85,.6,1,1)))]; up=[Ring(30,(.8,.94,1,1)) for _ in range(9)]; gr=[Ring(26,(.9,.97,1,1)) for _ in range(4)]; r=random.Random(5); ln=[(box((1,1,1),(0,0,-9),WHT,"glow"),r.uniform(-4.4,4.4),r.uniform(1.2,5),r.random(),r.uniform(.6,1.7)) for _ in range(46)]; dirt=Bits(46,(.12,.08,.05,1),.26,8,"solid"); beam=[box((1,1,1),(0,0,-9),c,"glow") for c in((.8,.95,1,1),LBL)]
    K=[(0,-2.7,0,-.16,0,0,42,-40,-30,-70,24,60,10,44,-46),(.09,-2.75,0,-.2,0,0,52,-50,-36,-88,26,70,8,48,-50),(.145,-.62,0,-.24,0,0,40,34,-46,150,4,-60,20,50,-54),(.26,-.62,0,-.22,0,0,38,36,-46,152,4,-62,20,50,-54),(.275,-.6,0,-.16,0,0,31,40,-46,158,4,-66,20,46,-50),(.38,-.6,0,-.15,0,0,30,40,-46,159,4,-66,20,46,-50),(.395,-.58,0,-.1,0,0,22,44,-46,166,4,-70,22,40,-44),(.5,-.58,0,-.09,0,0,21,44,-46,167,4,-70,22,40,-44),(.515,-.56,0,-.03,0,0,12,48,-44,172,4,-74,24,32,-36),(.63,-.56,0,-.03,0,0,14,46,-44,168,4,-74,24,32,-36),(.655,-.5,0,.5,0,0,-6,54,-40,182,2,-60,26,-16,-34),(.74,-.5,0,.62,0,0,-8,50,-44,182,2,-55,26,-22,-30),(.86,-.55,0,0,0,0,10,10,-60,20,14,24,14,20,-22),(1,-.55,0,0,0,0,4,0,-66,8,14,12,14,12,-14)]
    BE=[(0,2,0,34,20,28,20,8,-10),(.15,2,0,34,20,28,20,8,-10),(.165,-10,46,110,40,95,40,16,-6),(.27,-12,50,112,40,98,40,16,-6),(.285,-22,72,128,44,118,44,20,-4),(.39,-23,74,130,44,120,44,20,-4),(.405,-32,92,146,46,138,46,26,0),(.51,-33,94,148,46,140,46,26,0),(.525,-44,112,160,48,156,48,32,4),(.65,-46,114,162,48,158,48,32,4)]
    def body(t): pose(y,keys(K,t))
    def fr(t):
        s=shake(t,H+[UP],.08); z=ease(seg(t,.09,.16)); g=sum(t>=h for h in H); kk=.0
        for h in H[1:]: kk+=.35*ease(seg(t,h-.01,h+.03))
        rl=ease(seg(t,UP,UP+.07)); kk*=1-rl; cam((.05+.0*z,-10.6+1.6*z+.6*kk*-1-1.0*0+rl*-4.6,1.9-.75*z+.2*rl),(-1.15+1.0*z+s,s*.6,1.35+.25*z+1.25*rl-.2*ease(seg(t,.84,.93))))
        k=pulse(t,.02,.09,.86,.96); pw.set(t,body,k,1 if t<.2 or t>.63 else 0,1); scarf(y,t,.8,.35); w=keys(BE,t); hp=limbs(y)[0]; P1=hp+Vector((.03,0,.13))
        cs=(GOR,GGR,GPU); i=max(0,min(2,g-2)); mo.set(cs[i],(ease(seg(t,H[1]-.004,H[1]+.012)) if g>=1 else 0)*(1-ease(seg(t,UP-.004,UP+.03))))
        if t<.15: put(f,(180,)+tuple(w[:1])+(w[1],0,0)+tuple(w[2:]),(.35,0,.98),(0,0,.3))
        elif t<UP: put(f,(180,w[0],w[1]+2.5*sin(t*300),0,-10)+tuple(w[2:]),P1+Vector((.02*sin(t*420),0,0)),(.11,0,.24))
        else: u=seg(t,UP,.79); put(f,(180,-46-300*u,60,0,0,150,50,150,50,30,-20),(P1.x+.25*u,P1.y,1.9+6.5*u),(.11,0,.24))
        for i,h in enumerate(H):
            c=P1 if t>.14 else Vector((-.1,0,1.4)); st[i].set((c.x,-.1,c.z),pulse(t,h-.012,h+.004,h+.02,h+.06),.34+.05*i); burst(hb[i],(c.x,-.1,c.z),t,h,h+.11,1.0+.2*i); u=seg(t,h,h+.1); hring(gr[i],(c.x,.05,c.z+.1),u,.4,1.7+.3*i,.075)
        for o,x,yy,q,l in ln: u=(q+4.5*t)%1; on=pulse(t,H[1],H[1]+.02,UP-.02,UP); o.location=(x,yy,-.4+5.2*u); o.scale=(.035*on+1e-4,.035*on+1e-4,l*on+1e-4)
        e=pulse(t,UP-.01,UP+.015,UP+.05,UP+.13)
        for o,a in zip(beam,(.16,.34)): link(o,(P1.x,.05+a*.4,1.7),(P1.x+.1,.05+a*.4,8),a*e+1e-4)
        for i,o in enumerate(up): u=seg(t,UP+.012*i,UP+.17+.012*i); hring(o,(-.1,.15,2.1+.36*i),min(u,.999),.4,1.75-.13*i,.13) if u<1 else hring(o,(0,0,-9),0,1,1,0)
        burst(dirt,(-.55,.2,.08),t,.77,.95,2.6,.9); m=y.h.matrix_world.translation; L=[]
        if .15<=t<UP: L.append(("GEAR: "+("LOW","MID","HIGH","TOP")[max(0,g-1)],(m.x-.9,m.y,m.z+.25)))
        elif t>=.77 and t<.92: L.append(("BOOM! THE SOUND COMES LATE",(m.x,m.y,m.z+1.15)))
        elif t<.15 : L.append(("YOU",(m.x,m.y,m.z+1.05)))
        if t<.15: h=f.h.matrix_world.translation; L.append(("FOE",(h.x,h.y,h.z+.75)))
        return L
    return fr
def redarm(y):        # Fa Jin packed into the arm: it glows red to white at the fist
    a=y.ar[0]; return [(box((1,1,1),(0,0,z*P),c,"glow",a),w) for z,c,w in((-1.5,(.75,.03,.05,1),(4.5,4.5,3)),(-4.3,(1,.06,.1,1),(4.7,4.7,2.8)),(-6.8,(1,.25,.3,1),(4.9,4.9,2.4)),(-9.4,(1,.72,.74,1),(5.2,5.2,4.6)))]
def E_overdrive():    # red arm, blue body: one huge smash with a blue beam behind the fist throws the foe up; you are faster than it flies, get above it and drive it down with five more
    ground(); y=hero(); night(); f=foe(); pw=Power(y,n=11); mo=Mood(f); ra=redarm(y); RD=(1,.12,.1,1); H0=.25; H=[.45,.495,.54,.585,.63]; bm=[box((1,1,1),(0,0,-9),c,"glow") for c in((.85,.97,1,1),(.15,.6,1,1),(.01,.2,1,1))]; web=Web(15,9,(.9,.97,1,1),4.2); w0=Web(9,3,LBL,1.2); st=[Star(RD)]+[Star(LBL) for _ in H]; hb=[Bits(40,(.9,.97,1,1),.2,2)]+[Bits(14,LBL,.14,20+i) for i in range(5)]; rg=[Ring(30,LBL if i%2 else (.1,.45,1,1)) for i in range(5)]; rub=Bits(40,(.03,.04,.09,1),.4,13,"solid"); deb=Bits(50,(.13,.085,.055,1),.34,14,"solid"); inr=Bits(34,RD,.13,6); X=1.35
    sp=[(box((1,1,1),(0,0,-9),(.1,.075,.055,1) if i%3 else (.05,.11,.045,1)),tau*i/17+.1*(i%2),.95+.28*(i%2),.75+.5*((i*7)%5)/4) for i in range(17)]
    K=[(0,-2.6,0,-.05,0,0,18,-20,-12,-24,20,40,12,30,-32),(.1,-2.65,0,-.12,0,0,40,-54,-30,-100,30,66,6,48,-50),(.21,-2.7,0,-.14,0,0,44,-62,-34,-118,34,74,6,50,-52),(.25,-.15,0,.1,0,8,26,60,-20,104,0,-74,16,-52,50),(.31,.0,0,.1,0,8,26,60,-20,104,0,-74,16,-52,50),(.335,.0,0,.1,0,8,26,20,-20,60,0,-20,16,-40,40)]
    zf=lambda t: keys([(0,.0),(.25,0),(.34,3.0),(.445,3.15),(.455,2.75),(.49,2.7),(.5,2.2),(.535,2.15),(.545,1.6),(.58,1.55),(.59,1.0),(.625,.95),(.638,.1),(1,.1)],t)[0]
    def body(t):
        if t<.335: pose(y,keys(K,t)); return
        z=zf(t); n=max((i for i,h in enumerate(H) if t>=h-.02),default=-1); u=seg(t,H[n]-.02,H[n]) if n>=0 else 0; b=seg(t,H[n],H[n]+.024) if n>=0 else 0; hit=u*(1-b); R=n%2==0 or n==4
        if t<.44: q=ease(seg(t,.35,.42)); pose(y,(X-1.3*(1-q),0,1.2+3.2*q+.0,0,150*q,20,-40,0,-90,30,60,10,30,-40)); return
        if t<.66: k=hit if t<.62 else u; pose(y,(X-.42,0,z+2.62,0,150,18,(55 if R else -55)*k,0,(100 if R else -60)*k-20*(1-k),6,(-60 if R else 100)*k-20*(1-k),6,34,-26)); return
        q=ease(seg(t,.66,.7)); q2=ease(seg(t,.86,.93)); pose(y,(X-.5,0,.55-.6*q+.08*q2,0,60*(1-q),52*(1-q2)+8*q2,46*(1-q2),-28*(1-q2),70*(1-q2)+10,4,-60*(1-q2)+10,20,50*(1-q2)+12,-54*(1-q2)-12))
    def fr(t):
        s=shake(t,[H0,H[4]],.17)+shake(t,H[:4],.05); a=ease(seg(t,.2,.26)); b=ease(seg(t,.27,.35)); d=ease(seg(t,.56,.65)); dv=ease(seg(t,.4,.45)); cam((.1+.5*dv,-10.6-3.6*b+4.6*dv-1.0*d,1.7+.5*b),(-1.2+1.3*a+.35*b+.45*dv+s,s*.7,1.35+1.25*b+1.35*dv-2.45*d)); k=pulse(t,.02,.1,.86,.96); pw.set(t,body,k*1.15,1.0 if t<.33 else .55 if .44<t<.64 else 0,1.2); scarf(y,t,.8,.35); c=pulse(t,.04,.15,.84,.95); tint=pulse(t,.2,.215,.32,.36); mg=pulse(t,H0-.004,H0+.004,.37,.38); mo.set(Vector((.0,.12,.7)).lerp(Vector((.75,.02,.5)),mg),max(tint,.45*pulse(t,.43,.45,.66,.74)))
        for o,w in ra: o.scale=[max(a_*P*c*(1+.05*sin(tau*8*t)),1e-4) for a_ in w]
        hp=limbs(y)[0]; w0.set(hp,pulse(t,.08,.17,.2,.23)*1.4,pulse(t,.08,.13,.19,.225),.05)
        def ins(z): u=(z[2]+5*t)%1; a=z[0]*tau; d=(1-u)*1.15+.1; return ((hp.x+cos(a)*d,hp.y+sin(a)*d*.8,max(.08,hp.z+(z[1]-.5)*2*d)),pulse(t,.03,.07,.18,.215)*sin(pi*u))
        inr.set(ins); e=pulse(t,.212,.235,.29,.335); tail=Vector((-4.6,.9,3.1)); 
        for o,w in zip(bm,(.16,.34,.5)): link(o,hp+Vector((-.1,w*.35,0)),hp.lerp(tail,min(1,.05+1.1*seg(t,.212,.25))),w*e+1e-4)
        z=zf(t); n=max((i for i,h in enumerate(H) if t>=h),default=-1); jig=.05*sin(t*400)*(.44<t<.64)
        if t<H0: put(f,(180,2,8,0,0,34,20,28,20,8,-10),(.55,0,.98),(0,0,.3))
        elif t<.44: u=seg(t,H0,.34); put(f,(180,-60-300*u,-30,0,-20,120,60,120,60,26,-10),(.55+(X-.55)*out(u),0,z+.9),(0,0,.3))
        else: put(f,(180,-88*(1 if t<.95 else 1),-12+14*sin(t*200)*(t<.64),0,-20,112,56,112,56,30,14),(X+jig,0,max(z+.6,.2 if t>.64 else 0)),(0,0,.2))
        C0=(.5,-.1,1.35); st[0].set(C0,pulse(t,H0-.01,H0+.004,H0+.025,H0+.07),.5); burst(hb[0],C0,t,H0,.36,2.6); web.set((.5,.1,1.4),seg(t,H0,H0+.035)*1.6,pulse(t,H0-.01,H0,.3,.34),.1); burst(rub,(.4,.6,1.0),t,H0,.42,3.4,.7)
        for i,h in enumerate(H): zz=[2.95,2.4,1.8,1.2,.55][i]+.5; st[i+1].set((X,-.12,zz),pulse(t,h-.01,h+.003,h+.012,h+.035),.26+.12*(i==4)); burst(hb[i+1],(X,-.1,zz),t,h,h+.1,1.2); u=seg(t,h,h+.16); hring(rg[i],(X,.0,zz-.15),u,.45,1.5+.1*i,.2)
        kk=seg(t,.632,.86)
        def fly(q): a=q[0]*tau; d=out(kk)*(.9+2.7*q[1]); return ((X+cos(a)*d,abs(sin(a))*d*.8+.2,max(-.3,.1+(2+4.5*q[2])*2.1*kk*(1-kk*1.05)-.3*kk)),(.45+.75*q[3])*(1-seg(t,.8,.86)) if kk>0 else 0)
        deb.set(fly)
        cr=out(seg(t,.632,.66))
        for o,a,rr,hh in sp: o.location=(X+cos(a)*rr*1.25,sin(a)*rr*(1.05 if sin(a)>0 else .8),-.35+.42*cr*hh*(1 if sin(a)>-.3 else .45)); o.rotation_euler=(0,.6*cr,a); o.scale=(.42,.46,1.0*hh) if cr>.02 else (1e-3,)*3
        bpy.context.view_layer.update(); m=y.h.matrix_world.translation; h=f.h.matrix_world.translation; L=[]
        L.append(("OVERDRIVE 120%" if .05<t<.24 else "HIT %d OF 5"%(n+1) if n>=0 and t<.8 else "FASTER THAN IT FLIES" if .34<t<.45 else "YOU" if t<.05 or t>.8 else "SMASH",(m.x-(.9 if .34<t<.66 else 0),m.y,m.z+(1.05 if t<.34 or t>.66 else .75))))
        if t<H0: L.append(("FOE",(h.x,h.y,h.z+.75)))
        return L
    return fr
def poly(pts):        # a line with hard corners, like the cracked black web of the show
    pts=[Vector(p) for p in pts]; L=[(b-a).length for a,b in zip(pts,pts[1:])]; T=sum(L)
    def fn(u):
        d=min(u,1)*T
        for a,b,l in zip(pts,pts[1:],L):
            if d<=l: return a.lerp(b,d/max(l,1e-6))
            d-=l
        return pts[-1]
    return fn
def crack(p,q,seed,n=4,a=.16):      # the same line, broken in n places; the breaks stay where they are, so nothing flickers
    p=Vector(p); q=Vector(q); r=random.Random(seed); l=(q-p).length; return [p]+[p.lerp(q,(i+r.uniform(-.2,.2))/n)+Vector([r.uniform(-a,a)*min(l,2.5) for _ in range(3)]) for i in range(1,n)]+[q]
def E_deku_overlay(): # limp on the ground; stripes creep over the skin; whips burst out of the back, lift the body into the air and throw it at the foes, hung in a net of cracked black branches
    ground(); y=hero(); night(); A=foe(); B=foe(); mo=Mood(); pw=Power(y,(.05,.9,.7,1),(.3,1,.65,1)); AN=[(-4.7,2.2,4.6),(-2.2,2.6,5.4),(1.6,2.6,5.4),(4.8,2.2,4.7),(5.0,1.4,1.2),(-5.0,1.2,.9),(-1.7,1.5,0),(2.6,1.5,0)]; wh=[Whip(20,.13,'thin') for _ in AN]; sp=[Whip(9,.085,'thin') for _ in AN]; dr=[Whip(8,.07,'thin') for _ in range(6)]; S.world.node_tree.nodes.get('Background').inputs[0].default_value=(.055,.06,.075,1); H=[.5,.71]; st=[Star(WTEAL) for _ in H]; hb=[Bits(36,(.3,1,.8,1),.15,30+i) for i in range(2)]; sl=[box((1,1,1),(0,0,-9),(.5,1,.9,1) if i%2 else (.1,.75,.65,1),"glow") for i in range(24)]; w0=Web(11,4,(.3,1,.8,1),2.4); blk=[]; SK=(.34,.42,.86,1); LI=(.84,.84,.95,1); DK=(.012,.014,.035,1); dirt=Bits(34,(.12,.08,.05,1),.2,8,"solid"); r=random.Random(3); h=y.h
    for f in(A,B): s=sword((.62,.66,.74,1),"solid",f.ar[1]); s.location=(0,0,-.6); s.rotation_euler=(0,pi/2,0)
    def slab(sz,loc,par,c=DK,m="solid",rot=(0,0,0),w=0): sz=[a*P for a in sz]; blk.append((box(sz,[a*P for a in loc],c,m,par,rot),sz,w))
    slab((8.3,8.3,8.2),(0,0,4),h,SK,w=.55)
    for s in(-1,1):
        slab((.3,2.7,1.7),(4.35,s*2.1,4.2),h,WHT,"glow",(s*.35,0,0),.6); slab((.34,1.0,1.3),(4.42,s*1.7,4.1),h,(.03,.5,.25,1),"glow",w=.6); slab((.5,3.6,.9),(4.4,s*2.0,5.5),h,DK,"solid",(s*.42,0,0),.6)
        slab((.4,.8,3),(4.3,s*3.0,7),h,DK,"solid",(s*.4,0,0),.6); slab((3.2,.4,.8),(1.5,s*4.25,5.5),h,DK,"solid",(0,.4,0),.6); slab((2.6,.4,.7),(0,s*4.25,3.4),h,DK,"solid",(0,-.3,0),.6)
    slab((2.2,6.6,3.2),(4.3,0,1.3),h,(.05,.05,.12,1),w=.65); slab((2.0,3.8,2.6),(5.6,0,.3),h,(.03,.03,.08,1),"solid",(0,.5,0),.65)
    for a in y.ar:
        slab((4.55,4.55,12.4),(0,0,-4.9),a,SK,w=.2)
        for j in range(4): slab((4.75,2.6,1.5),(0,-1.1,.2-3*j),a,LI,"solid",(r.uniform(-.2,.2),0,0),.25)
        for j in range(6): slab((4.95,4.95,.8),(0,0,.9-2.1*j),a,DK,"solid",(r.uniform(-.45,.45),r.uniform(-.35,.35),0),.05+.09*j)
        for j in range(4): slab((1.2,1.05,4.4),(1.6,-1.95+1.3*j,-13),a,LI if j%2 else SK,"solid",(0,-.42,0),.5); slab((.85,.75,3),(3.1,-1.95+1.3*j,-16.2),a,DK,"solid",(0,.25,0),.55)
    slab((4.7,8.7,10),(0,0,6.4),y.bd,SK,w=.4); slab((4.85,4,3),(0,-2.4,8.5),y.bd,LI,w=.45); slab((4.85,3.4,2.6),(0,2.2,5),y.bd,LI,w=.45)
    for j in range(5): slab((5.1,9.0,.9),(0,0,2.2+2*j),y.bd,DK,"solid",(r.uniform(-.35,.35),r.uniform(-.3,.3),0),.35+.04*j)
    for l in y.lg: [slab((4.9,4.9,.9),(0,0,-1.4-2.3*j),l,DK,"solid",(r.uniform(-.35,.35),r.uniform(-.3,.3),0),.4) for j in range(3)]
    K=[(0,-1.3,0,-.34,-30,0,62,0,30,40,8,44,8,70,64),(.1,-1.3,0,-.34,-30,0,64,0,34,40,8,44,8,70,64),(.19,-1.3,0,-.3,-30,-4,40,0,20,20,20,20,20,60,50),(.26,-1.3,0,.95,-30,-8,-26,0,-44,-40,62,-40,62,-16,-30),(.32,-1.35,0,1.35,-30,-4,-30,0,-50,-46,66,-46,66,-10,-26),(.41,-1.9,0,2.2,-14,46,14,-46,-46,-70,40,120,14,-40,-14),(.455,-1.6,0,2.1,-10,62,14,-54,-54,-90,46,130,14,-46,-20),(.5,.55,0,1.25,-10,72,14,58,-60,135,10,-60,40,-40,-18),(.56,.95,0,1.0,-12,70,10,66,-60,60,0,-70,44,-44,-20),(.63,-.1,0,2.35,-90,20,10,0,-30,60,40,60,40,-30,-50),(.67,-.9,0,2.2,-170,56,14,54,-50,-70,40,125,14,-44,-16),(.71,-2.05,0,1.2,-170,70,14,-56,-58,-60,40,132,10,-40,-18),(.77,-2.2,0,1.05,-168,66,12,-60,-58,-60,40,60,4,-44,-20),(.86,-.8,0,1.75,-60,34,10,-20,-34,70,34,100,20,-40,-14),(1,-.7,0,1.95,-46,44,12,-20,-44,78,30,112,18,-42,-16)]
    q=lambda t,x,yy=0,z=0,p=0,l=6,a=35,b=60,s=8,g=14,yaw=180: (t,x,yy,z,yaw,p,l,0,0,a,s,b,s,g,-g)
    GA=[q(0,2.5),q(.3,2.5),q(.36,2.6,l=-16,b=90),q(.46,2.1,b=150,l=-8),q(.5,1.95,b=140),q(.53,2.4,z=.35,p=-30,l=-34,a=100,b=120,s=50),q(.6,3.6,z=.6,p=-60,l=-20,a=120,b=130,s=60),q(.68,4.2,z=.05,p=-88,l=0,a=100,b=100,s=50),q(1,4.2,z=.05,p=-88,l=0,a=100,b=100,s=50)]
    GB=[q(0,-3.7,.3,yaw=0),q(.5,-3.7,.3,yaw=0),q(.64,-3.3,.3,b=150,l=-8,yaw=0,g=26),q(.71,-3.25,.3,b=140,yaw=0),q(.74,-3.6,.3,.35,-30,-34,100,120,50,20,0),q(.81,-4.6,.4,.6,-60,-20,120,130,60,20,0),q(.88,-5.4,.4,.05,-88,0,100,100,50,10,0),q(1,-5.4,.4,.05,-88,0,100,100,50,10,0)]
    def body(t): pose(y,keys(K,t))
    def fr(t):
        s=shake(t,[.215]+H,.1); m=ease(seg(t,.2,.32)); sd=ease(seg(t,.6,.7))*(1-ease(seg(t,.8,.9))); bx,_,bz=keys(K,t)[:3]; fo=.42*ease(seg(t,.3,.4)); bz=.45*max(0,bz-.9)*fo/.42; cam((-.1-.9*sd+bx*fo,-9.0-.9*m-bz,1.5+.4*m),(-.9+.75*m-.6*sd+bx*fo+s,s*.7,1.0+.8*m+bz)); k=pulse(t,.05,.24,.99,1.2); fl=pulse(t,.19,.215,.24,.3); mo.set((.02,.3,.26),.75*fl); pw.set(t,body,ease(seg(t,.17,.22))*.45,.22 if t>.4 else 0,.12,.0055,(.2,.2,.12,.12)); scarf(y,t,.6,.2); pose(A,keys(GA,t)); pose(B,keys(GB,t))
        for o,sz,w in blk: kk=ease(max(0,min(1,(k-w*.85)/.15))); o.scale=[max(a*kk,1e-4) for a in sz]
        for j in y.vein: j.hide_render=k>.3
        bpy.context.view_layer.update(); M=y.bd.matrix_world; c=M@Vector((-.12,0,.4)); g0=[]
        for i,(w,an) in enumerate(zip(wh,AN)):       # every branch hooks on in the world; a knot halfway follows the body
            an=Vector(an); d=(an-c); ln=d.length; no=c+d.normalized()*(.95+.35*(i%3))+Vector((0,.75,.06*sin(tau*2*t+i*2))); gr=ease(seg(t,.2+.008*i,.27+.008*i)); P0=M@Vector((-.2,(-.17,.17)[i%2],.2+.13*(i%4))); g0.append(no); pts=crack(P0,no,i,3,.13)+crack(no,an,i+40,5,.07)[1:]; w.set(poly(pts),gr,.75)
        gg=ease(seg(t,.27,.33))
        od=sorted(range(8),key=lambda i: math.atan2(AN[i][2]-2.3,AN[i][0]))
        for j,w in enumerate(sp): p,z=g0[od[j]],g0[od[(j+1)%8]]; w.set(poly(crack(p,z,j+80,3,.1)),gg if (p-z).length<3.4 else 0,.9)
        for j,w in enumerate(dr): i=od[j]; a=g0[i].lerp(Vector(AN[i]),.42); b=g0[od[j+1]].lerp(Vector(AN[od[j+1]]),.36); w.set(poly(crack(a,b,j+120,4,.07)),gg*(1 if (a-b).length<4 else 0),.8)
        w0.set(c,seg(t,.2,.25)*1.4,pulse(t,.195,.21,.26,.31),.07); C1=(1.75,-.25,1.35); C2=(-3.0,-.1,1.3)
        for i,(cc,h_) in enumerate(((C1,H[0]),(C2,H[1]))): st[i].set(cc,pulse(t,h_-.01,h_+.005,h_+.015,h_+.05),.32); burst(hb[i],cc,t,h_,h_+.17,1.9)
        burst(dirt,(-1.3,0,.08),t,.2,.38,1.7,.8)
        for i,o in enumerate(sl):                    # four claw cuts hang in the air for a moment
            c_,j=i//6,i%6; v=j/5; p=lambda v: Vector((1.9+.45*sin(pi*v)+(c_-1.5)*.25,-.6,2.35-1.85*v-.12*c_)); on=pulse(t,.495+.01*v,.51+.01*v,.55,.62); link(o,p(v),p(min(1,v+.2)),.085*sin(pi*(v*.8+.1))*on)
        L=[]; hd=y.h.matrix_world.translation
        if t<.19: L.append(("CANNOT MOVE",(hd.x-.1,0,hd.z+.95)))
        elif t<.46: L.append(("DEKU OVERLAY",(hd.x,0,min(hd.z+1.1,4.0))))
        for f in(A,B):
            h_=f.h.matrix_world.translation
            if -4<h_.x<3.9: L.append(("FOE",(h_.x,h_.y,h_.z+.75)))
        return L
    return fr
def grit(y):          # wild dark hair, low brows, green eyes that glow a little
    pw=Power(y,BLU,(.012,.075,.04,1)); [box((.4*P,2.9*P,1.0*P),(4.4*P,sd*2.1*P,5.1*P),(.01,.012,.01,1),"solid",y.h,(sd*.38,0,0)) for sd in(-1,1)]; [box((.3*P,1.9*P,1.35*P),(4.3*P,sd*2*P,3.7*P),(.12,.9,.4,1),"glow",y.h) for sd in(-1,1)]
    for e,_,i in pw.hair:
        for c in e.children: c.material_slots[0].material=mat("solid")
    return pw
def mane(pw):
    for e,_,i in pw.hair: e.scale=(1.15,1.2,.8+.3*((i*5)%4)/3)
class Glow:           # the blue edge on anything that is shifted: a foe, a friend
    def __init__(s,man,col=BLU):
        "rim" in MAT or rimmat(); s.o=[(ob(o.data,"rim",col,o.location[:],o.scale[:],o.parent,o.rotation_euler[:]),Vector(o.scale)) for o in list(man.r.children_recursive) if o.type=='MESH']
    def set(s,k):
        for o,z in s.o: o.scale=z+Vector((.07,)*3)*k; o.hide_render=k<.05
class Path:           # the way you went: a thin blue line with hard corners, for no inertia means no curves
    def __init__(s,n=40): s.o=[[box((1,1,1),(0,0,-9),c,"glow") for _ in range(n)] for c in((.75,.95,1,1),BLU)]; s.n=n
    def set(s,pts,a,b,k,w=.07):      # from a to b along the way, 0..1
        F=poly(pts)
        for os_,m,d in((s.o[0],1,0),(s.o[1],2.3,.04)):
            for i,o in enumerate(os_): u=a+(b-a)*i/s.n; v=a+(b-a)*(i+1)/s.n; link(o,F(u)+Vector((0,d,0)),F(v)+Vector((0,d,0)),w*m*k*((i+1)/s.n)**.6 if b-a>.005 else 0)
def along(pts,u,yaw0=0):             # place and direction on a way with hard corners
    p=[Vector(a) for a in pts]; F=poly(p); c=F(u); d=F(min(1,u+.004))-F(max(0,min(1,u+.004)-.008)); return c,(math.degrees(math.atan2(d.y,d.x)) if d.length>1e-4 else yaw0)
RUN=lambda s,t: (0,30,0,0,60*s,14,-60*s,14,-48*s,48*s)
def flyoff(f,t,h,x,z=0,yaw=180,far=3.2,up=1.0,y=0):       # hit at time h: thrown back, lands on its back
    k=out(seg(t,h,h+.22)); s=-1 if yaw==180 else 1; pose(f,(x-s*far*k,y,z+up*sin(pi*min(1,k))*(1 if k<1 else 0)+.12*k,yaw,-88*k,10-20*k,0,0,30+90*k,10+45*k,25+90*k,10+45*k,8+22*k,-8))
def E_gs_self():      # your own speed: hard corners, no sliding; the foe hits only where you were
    ground(); y=hero(); night(); f=foe(); pw=Power(y); pt=Path(60); st=[Star(LBL) for _ in range(3)]; b=Bits(26,LBL,.12,3); s_=sword((.62,.66,.74,1),"solid",f.ar[1]); s_.location=(0,0,-.6); s_.rotation_euler=(0,pi/2,0)
    WAY=[(-3.1,0,0),(-1.5,-1.2,0),(.2,1.5,0),(1.9,-1.3,0),(2.9,.9,0),(1.35,.05,0)]; A=[(0,0),(.12,0),(.26,.19),(.36,.19),(.46,.46),(.53,.46),(.6,.72),(.64,.72),(.7,1),(1,1)]; HT=.72
    def pos(t):
        for a,b_ in zip(A,A[1:]):
            if a[0]<=t<=b_[0]: return a[1]+(b_[1]-a[1])*seg(t,a[0],b_[0])
        return 1
    def body(t):
        u=pos(t); c,yaw=along(WAY,u); mv=pos(min(1,t+.004))-pos(max(0,t-.004))>.0005
        if t>=HT-.03: k=ease(seg(t,HT-.03,HT)); q=ease(seg(t,.82,.92)); pose(y,(c.x,c.y,0,180,0,18*k*(1-q),-46*k*(1-q)+20*(1-k),0,-20+115*k*(1-q)+20*q,6,10-60*k*(1-q),14,-30*(1-q),30*(1-q)))
        elif mv: pose(y,(c.x,c.y,0,yaw)+RUN(sin(tau*13*t),t))
        else: d=-20 if t<.12 else math.degrees(math.atan2(0-c.y,.4-c.x)); pose(y,(c.x,c.y,-.08,d,0,16,0,0,20,18,20,18,24,-24))
    def fr(t):
        cam((0,-11.6,4.6),(-.1,0,.95)); k=pulse(t,.05,.13,.9,.98); pw.set(t,body,k,.45,.7); scarf(y,t,.85,.3); u=pos(t); pt.set([(a,b_,.95) for a,b_,_ in WAY],max(0,u-.42)+.42*seg(t,.74,.86)*min(1,u),u,pulse(t,.1,.14,.8,.88)); n=[.36,.53,.64]
        c=Vector(WAY[0]); 
        if t<HT:
            tgt=along(WAY,pos(max(0,t-.07)))[0]; yaw=math.degrees(math.atan2(tgt.y,tgt.x-.4)); sw=max(pulse(t,h-.1,h-.03,h-.02,h+.03) for h in n); dn=max(pulse(t,h-.025,h,h+.03,h+.06) for h in n); pose(f,(.4,0,0,yaw,0,8+14*dn,0,0,20,14,70+90*sw-40*dn,8,14,-14))
        else: flyoff(f,t,HT,.4,0,0,3.4,.9)
        C=(.75,-.1,1.35); st[0].set(C,pulse(t,HT-.01,HT+.005,HT+.02,HT+.06),.42); burst(b,C,t,HT,.86,1.6); h=y.h.matrix_world.translation; g="LOW" if t<.36 else "MID" if t<.53 else "HIGH"; L=[("GEAR: "+g if .12<t<.8 else "YOU",(h.x,h.y,h.z+.95))]; h=f.h.matrix_world.translation; L.append(("FOE",(h.x,h.y,h.z+.75))); return L if h.x>-4.2 else L[:1]
    return fr
def E_gs_foe():       # one touch and the foe nearly stops; you walk round it and pick your spot
    ground(); y=hero(); night(); f=foe(); gl=Glow(f); pw=Power(y); s_=sword((.62,.66,.74,1),"solid",f.ar[1]); s_.location=(0,0,-.6); s_.rotation_euler=(0,pi/2,0); st=[Star(LBL),Star((1,1,.9,1))]; b=Bits(26,LBL,.12,3); T0=.24; GO=.8
    K=[(0,-1.6,0,0,0,0,6,0,0,20,14,20,14,10,-10),(.17,-1.6,0,0,0,0,8,0,0,30,14,20,14,14,-14),(.24,-1.35,-.1,0,0,0,14,-30,0,92,2,-30,14,24,-24),(.32,-1.35,-.1,0,0,0,10,-26,0,88,2,-20,14,20,-20),(.42,-.75,-1.25,0,20,0,4,0,0,24,10,-24,10,-24,24),(.52,.35,-1.55,0,60,0,4,0,0,-24,10,24,10,24,-24),(.62,1.35,-1.0,0,120,0,4,0,0,24,10,-24,10,-24,24),(.69,1.55,-.1,0,180,0,4,0,0,10,10,10,10,8,-8),(.75,1.5,0,-.06,180,0,-6,34,0,-40,20,30,20,-40,24),(.8,1.15,0,.05,180,0,-16,-30,8,40,30,-50,30,98,-12),(.86,1.15,0,.05,180,0,-14,-26,8,36,30,-46,30,90,-12),(.95,1.3,0,0,180,0,4,0,0,8,8,8,8,6,-6),(1,1.3,0,0,180,0,4,0,0,8,8,8,8,6,-6)]
    def body(t): pose(y,keys(K,t))
    def fr(t):
        cam((0,-9.6,2.9),(-.05,0,1.1)); body(t); pw.set(t,body,pulse(t,.08,.18,.92,.99)*.8,.2,.4); scarf(y,t,.5,.1); g=pulse(t,T0,T0+.03,GO-.005,GO); gl.set(g); ph=min(t,T0)+(min(max(t-T0,0),GO-T0))*.12; sl=ph/(T0+.067)
        if t<GO: pose(f,(2.0-2.35*seg(ph,.04,.307),0,.05*abs(sin(ph*60)) if t<T0 else .06,180,0,16,0,0,-30*sin(ph*42),14,150-55*seg(ph,.22,.307),6,40*sin(ph*42),-40*sin(ph*42)))
        else: flyoff(f,t,GO,-.35,0,180 if False else 0,-3.4,.9) if False else pose(f,(-.32-3.4*out(seg(t,GO,.97)),0,.9*sin(pi*min(1,out(seg(t,GO,.97))))+.1*seg(t,GO,.9),180,88*out(seg(t,GO,.95)),10,0,0,100,30,100,30,20,-20))
        C=Vector((-.75,-.1,1.4)); st[0].set(C,pulse(t,T0-.01,T0+.005,T0+.02,T0+.06),.26); C=(.1,-.12,1.25); st[1].set(C,pulse(t,GO-.01,GO+.005,GO+.02,GO+.06),.45); burst(b,C,t,GO,.95,1.7); h=y.h.matrix_world.translation; L=[("YOU",(h.x,h.y,h.z+.95))]; h=f.h.matrix_world.translation
        if h.x>-3.6: L.append(("NEARLY STOPPED" if g>.5 else "FOE",(h.x,h.y,h.z+(1.15 if g>.5 else .75))))
        return L
    return fr
def E_gs_arrow():     # shots fly at you; you take their speed away, then give it back the other way
    ground(); y=hero(); night(); f=foe(); pw=Power(y); ar=[arrow() for _ in range(4)]; gb=[[box((1,1,1),(0,0,-9),c,"glow") for c in(LBL,BLU)] for _ in ar]; hl=[Bits(5,CY,.05,20+i) for i in range(4)]; b=Bits(24,LBL,.12,3); st=Star(LBL); bow=[box((.05,.05,.42),(0,0,-9),(.3,.18,.08,1)) for _ in range(3)]; rg=[Ring(14,LBL) for _ in range(2)]
    Z=[(1.55,-.1),(1.2,.25),(1.85,.2),(.9,-.2)]; X=[-1.55,-1.2,-1.0,-1.35]; GO=.66
    K=[(0,-2.5,0,0,0,0,6,0,0,14,12,14,12,10,-10),(.12,-2.5,0,0,0,0,10,0,0,20,12,20,12,14,-14),(.18,-2.5,0,-.05,0,0,10,-24,0,96,4,-24,20,26,-26),(.56,-2.5,0,-.05,0,0,8,-20,0,92,4,-20,20,26,-26),(.62,-2.6,0,-.08,0,0,-4,30,0,30,40,20,20,30,-30),(.66,-2.35,0,-.05,0,0,20,-46,0,104,2,-60,14,-30,30),(.78,-2.35,0,-.05,0,0,16,-40,0,96,2,-50,14,-28,28),(.92,-2.45,0,0,0,0,5,0,0,10,10,10,10,8,-8),(1,-2.45,0,0,0,0,5,0,0,10,10,10,10,8,-8)]
    def body(t): pose(y,keys(K,t))
    def fr(t):
        cam((.1,-10.4,2.5),(.05,0,1.15)); body(t); pw.set(t,body,pulse(t,.08,.17,.9,.98)*.85,.3,.5); scarf(y,t,.5,.12); hit=.735
        if t<hit: pose(f,(3.0,0,0,180,0,-2,30,0,90,2,86-14*max(pulse(t,h-.05,h,h+.004,h+.02) for h in(.08,.13,.18,.23)),30,12,-12))
        else: flyoff(f,t,hit,3.0,0,180,2.6,.7)
        bpy.context.view_layer.update(); hp=f.hand(0)
        for i,o in enumerate(bow): o.location=hp+Vector((-.06+.09*(i!=1),0,.36*(i-1))); o.rotation_euler=(0,.45*(i-1),0); o.scale=(.05,.05,.42) if t<hit else (1e-3,)*3
        for i,(o,(z,yy)) in enumerate(zip(ar,Z)):
            t0=.08+.05*i; ta=t0+.09; go=GO+.012*i; s=0; d=-1
            if t<t0: k=1e-3; x=2.6
            elif t<ta: k=1; x=2.6+(X[i]+.35-2.6)*seg(t,t0,ta)
            elif t<go: k=1; x=X[i]+.35-.35*seg(t,ta,GO); s=1; d=-1 if t<.6 else 1
            else: k=1 if t<go+.075 else 1e-3; x=X[i]+(2.8-X[i])*seg(t,go,go+.07); d=1; s=1
            tz=1.45+(z-1.45)*seg(t,t0,ta) if t<ta else z; w=.03*sin(tau*4*t+i) if s and t<go else 0; a=pi*ease(seg(t,.57,.63)); dv=(-cos(a) if t>.57 else d,sin(a)*.9 if .57<t<.63 else 0,0); aim(o,(x,yy,tz+w),dv,k)
            for m,q in enumerate(gb[i]): L_=.9 if t<GO else 2.4; link(q,(x-d*L_*(.2+.0*m) ,yy+.05*m,tz+w),(x-d*L_,yy+.05*m,tz+w),(.05+.07*m) if s and k>.5 and t>=go else 0)
            hl[i].set(lambda q: (Vector((x,yy,tz+w))+Vector((.5*(q[0]-.5)*1.7,cos(q[1]*tau+tau*2*t)*.16,sin(q[1]*tau+tau*2*t)*.16)),1.2 if s and t<go else 0))
        for i,g in enumerate(rg): u=seg(t,.17+.03*i,.3+.03*i); g.set((-1.9+.7*out(u),0,1.4),.2+.8*out(u),.09*(1-u) if 0<u<1 else 0)
        burst(b,(2.9,-.1,1.35),t,hit,.92,1.5); st.set((2.75,-.1,1.35),pulse(t,hit-.01,hit+.005,hit+.02,hit+.06),.4); h=y.h.matrix_world.translation; L=[("YOU",(h.x,h.y,h.z+.95))]; h=f.h.matrix_world.translation
        if .24<t<.6: L.append(("SPEED: ZERO",(-1.1,0,2.35)))
        if h.x<4.2: L.append(("FOE",(h.x,h.y,h.z+.75)))
        return L
    return fr
def E_gs_friend():    # a friend cannot get away; you touch them, they take your gear and are gone
    ground(); y=hero(); night(); f=foe(); a=ally(); gl=Glow(a); pw=Power(y); pt=Path(30); s_=sword((.62,.66,.74,1),"solid",f.ar[1]); s_.location=(0,0,-.6); s_.rotation_euler=(0,pi/2,0); st=Star(LBL); T0=.36; b=Bits(22,LBL,.1,4)
    def body(t): r_=ease(seg(t,.2,.33)); q=ease(seg(t,.55,.7)); pose(y,(.75-1.05*r_,-1.2+.55*r_,0,180-42*r_*(1-q),0,12*r_*(1-q)+4,-24*r_*(1-q),0,12-30*r_*(1-q),12,12+80*r_*(1-q),2,30*sin(tau*4*t)*(1 if .2<t<.33 else 0)+10,-30*sin(tau*4*t)*(1 if .2<t<.33 else 0)-10))
    def fr(t):
        cam((.1,-10.8,3.1),(.1,0,1.05)); body(t); pw.set(t,body,pulse(t,.1,.2,.88,.98)*.85,.3,.4); scarf(y,t,.5,.12); ax=-1.6+4.4*(.36*t)+0 if t<T0 else -1.6+4.4*.36*T0+7.5*ease(seg(t,T0+.04,.62))**1.2; g=pulse(t,T0,T0+.03,1.2,1.3); gl.set(g); sp=4 if t<T0 else 11; w=sin(tau*sp*t); pose(a,(ax,.15,.05*abs(w),0,0,16 if t<T0 else 34,0,0,45*w,10,-45*w,10,-38*w,38*w)); fx=ax-1.55 if t<T0 else -1.6+4.4*.36*T0-1.55-.05*ease(seg(t,T0,.5)); sw=pulse(t,.4,.48,.5,.56); dn=ease(seg(t,.5,.56)); w=sin(tau*4*t)*(1-seg(t,.46,.52)); pose(f,(fx,.15,.05*abs(w),0,0,12+26*dn*(1-seg(t,.8,.95)),0,0,-40*w,10,110+50*sw-70*dn,6,34*w+10*dn,-34*w-10*dn))
        x0=-1.6+4.4*.36*T0; pt.set([(x0,.15,.95),(6.5,.15,.95)],0,max(.001,min(1,(ax-x0)/(6.5-x0))),pulse(t,T0+.03,T0+.06,.6,.74),.08); C=(ax if t<T0+.05 else x0+.05,-.3,1.35); st.set((x0,-.35,1.35),pulse(t,T0-.01,T0+.005,T0+.02,T0+.06),.28); burst(b,(x0,-.2,1.2),t,T0,.55,1.2); L=[]; h=y.h.matrix_world.translation; L.append(("YOU",(h.x,h.y,h.z+.95)))
        if ax<3.9: h=a.h.matrix_world.translation; L.append(("FRIEND",(h.x+.1,h.y,h.z+.8)))
        h=f.h.matrix_world.translation; L.append(("FOE",(h.x-.1,h.y,h.z+.8))); return L
    return fr
class Red:            # the red arm of Overdrive, on either side; k = how full
    def __init__(s,y,i): s.o=[(box((1,1,1),(0,0,z*P),c,"glow",y.ar[i]),w,j) for j,(z,c,w) in enumerate(((-1.5,(.75,.03,.05,1),(4.5,4.5,3)),(-4.3,(1,.06,.1,1),(4.7,4.7,2.8)),(-6.8,(1,.25,.3,1),(4.9,4.9,2.4)),(-9.4,(1,.72,.74,1),(5.2,5.2,4.6))))]
    def set(s,k):
        for o,w,j in s.o: o.scale=[max(a*P,1e-4) for a in w] if k*4>3-j+.02 else (1e-4,)*3
ODR=(1,.12,.1,1)
class Beam:           # the thick straight blue beam behind the fist
    def __init__(s): s.o=[(box((1,1,1),(0,0,-9),c,"glow"),w) for c,w in(((.85,.97,1,1),.07),((.15,.6,1,1),.14),((.01,.2,1,1),.2))]
    def set(s,a,b,k):
        for o,w in s.o: link(o,Vector(a)+Vector((0,w*.35,0)),Vector(b)+Vector((0,w*.35,0)),w*k+1e-4)
def E_od_flurry():    # the loop: fist after fist, each one fills the other arm again; at 100% all of it goes into the last
    ground(); y=hero(); night(); f=foe(); pw=Power(y,n=6); R=[Red(y,0),Red(y,1)]; H=[.2,.27,.34,.4,.46,.52]; HF=.7; st=[Star(ODR if i%2 else LBL) for i in range(7)]; b=[Bits(12,LBL,.12,i) for i in range(6)]+[Bits(40,ODR,.17,9)]; web=Web(12,4,(.9,.97,1,1),2.8); bm=Beam(); rg=[Ring(20,LBL) for _ in range(2)]
    def body(t):
        if t<.6:
            n=max((i for i,h in enumerate(H) if t>=h-.03),default=-1); k=pulse(t,H[n]-.03,H[n],H[n]+.012,H[n]+.04) if n>=0 else 0; s=1 if n%2 else -1; g=ease(seg(t,.08,.17)); v=[30,30]; v[n%2]=30+68*k; v[1-n%2]=30-70*k; pose(y,(-1.75+1.05*g,0,-.05,0,0,14*g+4*k,s*-34*k*-1 if False else (34*k if n%2 else -34*k),0,v[0],8-6*k,v[1],8-6*k,-28*g,30*g))
        else: w=ease(seg(t,.6,.66)); k=ease(seg(t,.675,HF)); q=ease(seg(t,.84,.94)); pose(y,(-.7-.25*w*(1-k)+.35*k,0,-.1*w*(1-q),0,0,(20*w-0*k+8*k)*(1-q)+4*q,(40*w-90*k)*(1-q),0,(-80*w+180*k)*(1-q)+10*q,6,(30-60*k)*(1-q)+10*q,12,(-30-14*w)*(1-q),(34+14*w)*(1-q)))
    def fr(t):
        s=shake(t,H,.03)+shake(t,[HF],.12); cam((.2,-9.4,2.2),(.15+s,s*.6,1.15)); k=pulse(t,.03,.1,.9,.98); pw.set(t,body,k,.5 if t<.6 else .9,.6); scarf(y,t,.6,.2); n=sum(t>=h for h in H); ch=min(1,n/4) if t<HF+.03 else 0
        for i in(0,1): R[i].set((ch if (i==0 or t<.6) else 0) if .1<t else 0)
        j=max((pulse(t,h-.004,h+.01,h+.015,h+.05) for h in H),default=0)
        if t<HF: pose(f,(.5+.05*j,0,.02,180,0,16-34*j+14*(n>0),(14 if n%2 else -14)*j,-20*j,20+40*j,14+20*j,20+40*j,14+20*j,6,-10))
        else: flyoff(f,t,HF,.5,0,180,4.2,1.1)
        for i,h in enumerate(H): c=(.2,-.15+(.12 if i%2 else -.1),1.3+.16*((i*2)%3-1)); st[i].set(c,pulse(t,h-.01,h+.003,h+.012,h+.04),.25); burst(b[i],c,t,h,h+.12,1.0)
        C=(.3,-.12,1.35); st[6].set(C,pulse(t,HF-.01,HF+.005,HF+.025,HF+.07),.6); burst(b[6],C,t,HF,.9,2.6); web.set(C,seg(t,HF,HF+.04)*1.6,pulse(t,HF-.01,HF,.76,.82),.085); e=pulse(t,.675,.695,.76,.82); hp=limbs(y)[0]; bm.set((-3.8,.4,2.1),hp,e)
        for i,g in enumerate(rg): u=seg(t,HF+.02*i,HF+.16+.02*i); g.set((.6+2.4*out(u),0,1.35),.3+1.1*out(u),.15*(1-u) if 0<u<1 else 0)
        h=y.h.matrix_world.translation; L=[("FA JIN %d%%"%(int(ch*4)*25) if n and t<HF else "ALL AT ONCE" if HF<=t<.86 else "YOU",(h.x-.2,h.y,h.z+1.0))]; h=f.h.matrix_world.translation
        if h.x<3.6: L.append(("FOE",(h.x+.1,h.y,h.z+.8)))
        return L
    return fr
def E_od_reel():      # the whip takes the foe and tears it into the fist
    ground(); y=hero(); night(); f=foe(); pw=Power(y,n=8); R=Red(y,0); wh=Whip(26,.13); co=[Whip(12,.1) for _ in range(2)]; HF=.56; st=Star(ODR); b=Bits(40,ODR,.17,9); bw=Bits(24,WHT,.13,5); web=Web(14,4,(.9,.97,1,1),3.2); bm=Beam(); rub=Bits(24,(.03,.04,.09,1),.3,13,"solid")
    K=[(0,-2.3,0,0,0,0,6,0,0,14,10,14,10,10,-10),(.12,-2.35,0,-.05,0,0,-4,-34,0,-20,14,-60,20,-24,26),(.2,-2.2,0,-.05,0,0,16,34,0,-30,14,98,2,24,-26),(.36,-2.2,0,-.05,0,0,12,30,0,-50,14,94,2,24,-26),(.44,-2.35,0,-.12,0,0,-6,36,0,-90,20,40,16,34,-36),(.5,-2.2,0,-.12,0,0,6,40,0,-96,16,10,26,20,-30),(.56,-1.3,0,-.02,0,0,24,-52,0,102,0,-70,16,-44,46),(.72,-1.25,0,-.02,0,0,22,-50,0,100,0,-66,16,-42,44),(.88,-1.4,0,0,0,0,5,0,0,10,10,10,10,8,-10),(1,-1.4,0,0,0,0,5,0,0,10,10,10,10,8,-10)]
    def body(t): pose(y,keys(K,t))
    def fr(t):
        s=shake(t,[HF],.13); cam((.2,-10.4,2.4),(.2+s,s*.6,1.2)); body(t); pw.set(t,body,pulse(t,.03,.12,.9,.98),.7,.7); scarf(y,t,.6,.2); R.set(min(1,seg(t,.05,.4)*1.05) if t<.76 else 0); pl=ease(seg(t,.4,HF))**1.6; x=2.7-3.25*pl; cau=ease(seg(t,.24,.28))
        if t<HF: w=sin(tau*3*t)*(1-cau); pose(f,(x,0,.55*sin(pi*pl),180,30*pl,14-10*cau+20*pl,0,0,20*w+40*pl,8*(1-cau)+2,-20*w+40*pl,8*(1-cau)+2,24*w-20*pl,-24*w-30*pl))
        else: flyoff(f,t,HF,-.55,0,180,5.6,1.5)
        bpy.context.view_layer.update(); hd=y.hand(1); M=f.bd.matrix_world; g=ease(seg(t,.17,.25)); on=1 if t<HF-.01 else 0; tg=M@Vector((-.0,-.1,.35)) if t>.24 else Vector((2.7,-.1,1.05)); sag=.35*(1-ease(seg(t,.38,.44))); wh.set(lambda u: hd.lerp(tg,u)+Vector((0,0,-sag*sin(pi*u)+.08*sin(tau*(2*u-3*t))*(1-u))),g*on)
        for i,c in enumerate(co): spiral(c,M,(.24,.36),.12+.26*i,.3+.26*i,1.4,cau*on,i*2)
        C=(-.62,-.12,1.35); st.set(C,pulse(t,HF-.01,HF+.005,HF+.025,HF+.07),.62); burst(b,C,t,HF,.8,2.7); burst(bw,C,t,HF,.7,1.7); burst(rub,(-.6,.5,.6),t,HF,.8,2.6,.7); web.set((-.6,.1,1.35),seg(t,HF,HF+.04)*1.6,pulse(t,HF-.01,HF,.63,.7),.09); hp=limbs(y)[0]; bm.set((-4.8,.4,2.3),hp,pulse(t,.525,.55,.64,.7)); h=y.h.matrix_world.translation; L=[("YOU",(h.x-.1,h.y,h.z+1.0))]; h=f.h.matrix_world.translation
        if h.x<4: L.append(("FOE",(h.x+.15,h.y,h.z+.8)))
        return L
    return fr
def E_od_pinball():   # from foe to foe, one hit each, too fast for any of them to turn round
    ground(); y=hero(); night(); FP=[(-1.9,-.6),(.0,1.5),(1.2,-1.0),(3.0,.9)]; fs=[foe() for _ in FP]; pw=Power(y,n=6); R=[Red(y,0),Red(y,1)]; pt=Path(70); H=[.2,.32,.44,.56]; st=[Star(ODR if i%2 else LBL) for i in range(4)]; b=[Bits(20,LBL,.14,i) for i in range(4)]; WAY=[(-3.9,.6,0)]+[(x-.55 if i!=2 else x-.5,yy,0) for i,(x,yy) in enumerate(FP)]+[(3.7,-1.5,0),(1.4,.1,0)]; TT=[.12]+H+[.62,.68]; ln=[0]
    for a,c in zip(WAY,WAY[1:]): ln.append(ln[-1]+(Vector(c)-Vector(a)).length)
    U=[l/ln[-1] for l in ln]
    def pos(t):
        if t<=TT[0]: return 0
        for i in range(6):
            if t<=TT[i+1]: return U[i]+(U[i+1]-U[i])*ease(seg(t,TT[i]+(.045 if 0<i<5 else 0),TT[i+1]-.008))
        return 1
    def body(t):
        c,yaw=along(WAY,pos(t),0); n=min(range(4),key=lambda i:abs(t-H[i])); k=pulse(t,H[n]-.025,H[n],H[n]+.02,H[n]+.045); L=n%2
        if t>.68: q=ease(seg(t,.68,.72)); r_=ease(seg(t,.84,.94)); pose(y,(c.x,c.y,-.12*(1-r_),-20,0,24*(1-r_)+4,0,0,-40*(1-r_)+8,34*(1-r_)+8,30*(1-r_)+8,30*(1-r_)+8,46*(1-r_)+6,-40*(1-r_)-6)); return
        if k>.05: yaw=0
        pose(y,(c.x,c.y,.25*(1-k) if t>.13 else -.06,yaw,0,38-20*k,(40 if L else -40)*k,0,(-60 if L else 100)*k+30*(1-k),8,(100 if L else -60)*k-30*(1-k),8,-40,44))
    def fr(t):
        s=shake(t,H,.05); cam((.15,-12.2,5.2),(.15+s,s*.6,.95)); body(t); pw.set(t,body,pulse(t,.03,.1,.88,.98),.6,.5); scarf(y,t,.8,.3); [R[i].set(1 if .06<t<.74 else 0) for i in(0,1)]; u=pos(t); pt.set([(a,c,1.05) for a,c,_ in WAY],.0+seg(t,.72,.84)*u,max(u,.002),pulse(t,.12,.14,.76,.86),.075); L=[]
        for i,(g,(x,yy)) in enumerate(zip(fs,FP)):
            h=H[i]
            if t<h: a=math.degrees(math.atan2(y.r.location.y-yy,y.r.location.x-x)) if i==0 else 180; pose(g,(x,yy,0,a if i==0 else 180,0,8,0,0,40,12,30,12,10+4*sin(tau*2*t+i),-10-4*sin(tau*2*t+i)))
            else: flyoff(g,t,h,x,0,180,1.5,1.5,yy)
            st[i].set((x-.1,yy-.15,1.35),pulse(t,h-.01,h+.004,h+.018,h+.05),.42); burst(b[i],(x,yy-.1,1.3),t,h,h+.18,1.5)
            q=g.h.matrix_world.translation; i in(0,3) and t<h and L.append(("FOE",(q.x,q.y,q.z+.75)))
        h=y.h.matrix_world.translation; n=sum(t>=q for q in H); L.append(("HIT %d"%n if n and t<.68 else "YOU",(h.x,h.y,h.z+1.0))); return L
    return fr
def E_od_feint():     # you take your own speed away for a moment; the blow comes too early; then yours lands
    ground(); y=hero(); night(); f=foe(); pw=Power(y,n=8); R=Red(y,0); HF=.62; st=Star(ODR); b=Bits(40,ODR,.17,9); web=Web(13,6,(.9,.97,1,1),3.0); bm=Beam(); s_=sword((.62,.66,.74,1),"solid",f.ar[1]); s_.location=(0,0,-.6); s_.rotation_euler=(0,pi/2,0); bo=[box((1,1,1),(0,0,-9),(1,.8,.1,1),"glow") for _ in range(6)]; sl=[box((1,1,1),(0,0,-9),(.8,.85,.95,1),"glow") for _ in range(14)]
    K=[(0,-3.2,0,0,0,0,26,0,0,50,14,-50,14,-44,44),(.09,-2.5,0,.05,0,0,28,0,0,-50,14,50,14,44,-44),(.18,-1.55,0,.3,0,0,20,30,0,-70,14,40,14,-40,50),(.24,-1.3,0,.42,0,-6,2,34,0,-80,18,40,18,-44,46),(.46,-1.16,0,.42,0,-12,-6,36,-6,-86,18,36,20,-46,48),(.53,-1.12,0,.4,0,-10,-4,38,-4,-92,18,34,20,-48,50),(.62,-.35,0,.12,0,0,26,-52,0,104,0,-70,16,-46,46),(.76,-.3,0,.0,0,0,22,-48,0,98,0,-64,16,-42,42),(.9,-.45,0,0,0,0,5,0,0,10,10,10,10,8,-10),(1,-.45,0,0,0,0,5,0,0,10,10,10,10,8,-10)]
    def body(t): pose(y,keys(K,t))
    def fr(t):
        s=shake(t,[HF],.13); cam((-.1,-9.8,2.4),(-.05+s,s*.6,1.25)); body(t); pw.set(t,body,pulse(t,.02,.08,.9,.98),.6,.7); scarf(y,t,.7,.2); R.set(1 if t<.8 else 0); w=sin(tau*4*t); u=ease(seg(t,.3,.4)); m=ease(seg(t,.4,.52))
        if t<HF: pose(f,(.45,0,0,180,0,4+30*u,20*(1-u)-26*u,0,10,14,165*ease(seg(t,.14,.26))-125*u+10*m,4,10+16*u,-10-20*u))
        else: flyoff(f,t,HF,.45,0,180,4.6,1.2)
        bpy.context.view_layer.update()
        for i,o in enumerate(sl): v=i/14; F=lambda v: Vector((.45-1.38*sin(.25+1.9*v),-.3,1.25+1.42*cos(.25+1.9*v))); on=pulse(t,.3+.08*v,.32+.08*v,.42,.48); link(o,F(v),F(min(1,v+1/14)),.07*on*sin(pi*(v*.8+.1)))
        Hm=y.h.matrix_world; z=[Vector(p) for p in((.0,.0,.72),(.12,-.05,.9),(-.02,0,1.0),(.14,-.05,1.24))]; on=pulse(t,.16,.19,.27,.31); c=Hm.translation
        for j in range(3): link(bo[j],c+z[j],c+z[j+1],.085*on)
        C=(.35,-.12,1.4); st.set(C,pulse(t,HF-.01,HF+.005,HF+.025,HF+.07),.62); burst(b,C,t,HF,.86,2.7); web.set((.35,.1,1.4),seg(t,HF,HF+.04)*1.6,pulse(t,HF-.01,HF,.69,.76),.09); hp=limbs(y)[0]; bm.set((-4.4,.4,2.3),hp,pulse(t,.585,.61,.7,.76)); L=[(("YOU GO SLOW" if .22<t<.5 else "YOU"),(c.x-.1,c.y,c.z+(1.45 if .15<t<.31 else 1.05)))]; h=f.h.matrix_world.translation
        if h.x<3.8: L.append(("TOO EARLY" if .4<t<.6 else "FOE",(h.x+.2,h.y,h.z+.8)))
        return L
    return fr
class Knees:          # legs in two pieces, for a real squat: the feet stay where they are, the knees go out and forward
    def __init__(s,y):
        s.y=y; s.old=[o for l in y.lg for o in l.children_recursive if o.type=='MESH']; s.p=[]
        for i in(0,1): s.p.append([box((1,1,1),(0,0,-9),c,"solid") for c in((.025,.17,.11,1),(.025,.17,.11,1),(.6,.03,.04,1),(.6,.03,.04,1))])
    def set(s,on,hip,feet,yaw,wide=.5):
        for o in s.old: o.hide_render=on
        R=[]
        for i,sd in enumerate((-1,1)):
            fw=Vector((cos(yaw),sin(yaw),0)); si=Vector((-sin(yaw),cos(yaw),0)); H=Vector(hip)+si*sd*2.1*P; A=Vector(feet[i]); d=A-H; l=min(d.length,.7); n=d.normalized(); pole=fw*1.0+si*sd*wide*1.6+Vector((0,0,.25)); pole=(pole-n*pole.dot(n)).normalized(); K=H+n*l/2+pole*math.sqrt(max(0,.36**2-(l/2)**2)); fd=(fw+si*sd*wide*.7).normalized(); th,sh,bo,cu=s.p[i]
            def bar(o,a,b,w):
                z=(Vector(b)-Vector(a)); x=(fd-z.normalized()*fd.dot(z.normalized())).normalized(); q=z.normalized(); m=Matrix((x,q.cross(x),q)).transposed(); o.rotation_mode='QUATERNION'; o.rotation_quaternion=m.to_quaternion(); o.location=(Vector(a)+Vector(b))/2; o.scale=(w,w,z.length+w*.35) if on else (1e-4,)*3
            bar(th,H,K,4.3*P); bar(sh,K,A,4.1*P); bar(cu,K.lerp(A,.55),K.lerp(A,.78),4.9*P); bo.rotation_euler=(0,0,math.atan2(fd.y,fd.x)); bo.location=A+fd*.06+Vector((0,0,-.02)); bo.scale=(6.2*P,4.6*P,3.2*P) if on else (1e-4,)*3; R.append((H,K,A,fd))
        s.R=R; return R
def E_fa_jin():       # squat, squat, squat: the feet stay flat, the body pumps low and rocks from leg to leg, every pump lights the legs more; then the same legs let it all go
    ground(); y=hero(); night(); f=foe(); mo=Mood(f); RD=(1,.05,.04,1); HO=(1,.32,.27,1); WH=(1,.8,.74,1); cw=Cowl(3); kn=Knees(y); pw=grit(y); hp_=box((5.4*P,9.2*P,3.8*P),(0,0,.9*P),(.02,.14,.09,1),'solid',y.bd); r=random.Random(2); T=[.05,.135,.21,.278,.34,.397,.45,.5,.546]; GO=.6; HT=.65
    gk=[[box((1,1,1),(0,0,-9),c,"glow") for c in(HO,HO,RD,RD)] for _ in(0,1)]; gv=[[box((1,1,1),(0,0,-9),WH,"glow") for _ in range(8)] for _ in(0,1)]; gl=[(box((1,1,1),((.35 if z<-9 else 0)*P,0,z*P),c,"glow",l),(w,w*.98,h_)) for l in y.lg for z,w,h_,c in((-10,5.9,4.6,HO),(-6.9,4.9,2.0,HO),(-4.9,4.9,2.0,RD),(-2.7,4.8,2.2,RD))]
    lo=[[box((1,1,1),(0,0,-9),HO if j%2 else RD,"glow") for _ in range(9)] for j in range(8)]; inb=Bits(16,RD,.07,5); tr=[box((1,1,1),(0,0,-9),c,"glow") for c in(WH,RD)]; hx=[[box((1,1,1),(0,0,-9),(HO,RD)[j],"glow") for _ in range(26)] for j in range(2)]; bb=Bits(46,RD,.2,9); bw=Bits(26,WH,.14,4); st=Star(RD); rg=[Ring(22,HO if i%2 else RD) for i in range(3)]; dirt=Bits(44,(.12,.08,.05,1),.3,8,"solid"); X0=-2.3; YAW=-74; feet=[(X0-.36,-.1,.1),(X0+.36,-.1,.1)]
    def pump(t):      # 0 up, 1 down; and which leg carries the weight
        if t<T[0]: return ease(seg(t,.0,.05))*.35,0
        for i in range(8):
            if t<=T[i+1]: u=seg(t,T[i],T[i+1]); return .35+.65*sin(pi*u)**1.2,(1 if i%2 else -1)*sin(pi*u)
        return .35+.75*ease(seg(t,T[8],GO-.012)),0
    def body(t):
        if t<GO: d,w=pump(t); g=ease(seg(t,T[8],GO-.01)); hz=.66-.36*d; pose(y,(X0+.17*w,0,hz-12*P,YAW*(1-.75*g),0,16+24*d,-10*w,-14-10*d,22+16*d,14,22+16*d,14,0,0)); return
        u=ease(seg(t,GO,HT)); q=ease(seg(t,.76,.86)); pose(y,(X0+2.75*u,0,.62*sin(pi*min(1,u*.75))*(1-q),0,(-14*u)*(1-q),(-16*u)*(1-q)+4*q,-30*u*(1-q),10*(1-q),-50*u*(1-q)+8,30*(1-q)+8,60*u*(1-q)+8,30*(1-q)+8,(-16-14*u)*(1-q)-10*q,98*u*(1-q)+10*q))
    def fr(t):
        s=shake(t,[HT],.17)+shake(t,[GO],.06); d=ease(seg(t,.56,.63)); cam((-1.5+1.8*d,-6.0-5.4*d,1.0+.85*d),(-2.25+2.7*d+s,s*.6,.92+.5*d)); pw.set(t,body,0,0,0); mane(pw); body(t); scarf(y,t,.75,.25); sq=t<GO; cw.set(y,t,0 if sq else .35); hp_.hide_render=not sq; yw=y.r.rotation_euler.z; bpy.context.view_layer.update(); hip=y.bd.matrix_world.translation; R=kn.set(sq,hip,feet,yw,.62*(1-.4*ease(seg(t,T[8],GO)))); n=sum(ease(seg(t,T[i]+.4*(T[i+1]-T[i]),T[i+1]-.004)) for i in range(8)); sp=1-ease(seg(t,.68,.76)); mo.set((.32,.02,.02),.5*pulse(t,.56,.6,.67,.75))
        for i,(H_,K_,A_,fd) in enumerate(R):
            for j,(o,src) in enumerate(zip(gk[i],(kn.p[i][2],kn.p[i][1],kn.p[i][0],kn.p[i][3]))):
                k=max(0,min(1,(n-(0,1.6,3.6,1.2)[j])/1.4)) if sq else 0; o.rotation_mode=src.rotation_mode; o.rotation_euler=src.rotation_euler; o.rotation_quaternion=src.rotation_quaternion; o.location=src.location; o.scale=[max(a*(1+.02*0)+.025,1e-4) if k>.02 else 1e-4 for a in src.scale]; c=Vector((.45,.02,.02)).lerp(Vector(RD[:3]),k) if n<4 else Vector(RD[:3]).lerp(Vector((1,.5,.42)),min(1,(n-4)/4)); o.color=(*c,1)
            for j,o in enumerate(gv[i]): a,b_=(A_,K_) if j<4 else (K_,H_); v=(j%4+.3)/4; p=Vector(a).lerp(b_,v)+fd*.15+Vector((0,-.02,0)); link(o,p+Vector((.06*(j%2-.5),0,-.05)),p+Vector((-.08*(j%2-.5),0,.06)),.026 if sq and n>2.5+.6*j else 0)
        for o,w in gl: o.scale=[max(a*P*(0 if sq else sp),1e-4) for a in w]
        i0=next((i for i in range(8) if T[i]<=t<T[i+1]),None); u=(t-T[i0])/(T[i0+1]-T[i0]) if i0 is not None else 0
        for j,L_ in enumerate(lo):                   # loops of red light, flicked off the knees by every pump
            K_=R[j%2][1]; p=K_; dx=-1 if j%2==0 else 1; hi=(.5+.24*(j//2))*(.55+.07*(i0 or 0)); wd=.26+.13*(j//2); hd=seg(u,.1+.05*(j//2),.6+.05*(j//2)); tl=seg(u,.42+.05*(j//2),.97); on=1 if i0 is not None and j//2<=i0//2 else 0; F=lambda v: Vector((p.x+dx*(.06+wd*sin(pi*v*.9)),p.y-.08-.04*(j//2),p.z-.02+hi*1.5*v))
            for m,o in enumerate(L_): a=tl+(hd-tl)*m/9; b_=tl+(hd-tl)*(m+1)/9; link(o,F(a),F(b_),(.05-.006*(j//2))*sin(pi*(m+.5)/9)**.6*on if hd>tl+.01 else 0)
        def ins(q): v=(q[2]+5*t)%1; a=q[0]*tau; dd=(1-v)*1.0+.2; return ((X0+cos(a)*dd,-.1+sin(a)*dd*.7,.06+.5*q[1]*(1-v)+.08),pulse(t,.04,.08,.54,.58)*sin(pi*v))
        inb.set(ins); ft=y.lg[1].matrix_world@Vector((0,0,-10*P)); e=pulse(t,GO,GO+.012,.66,.74); st0=Vector((-2.5,.05,.35))
        for o,w in zip(tr,(.13,.3)): link(o,st0+Vector((0,w*.5,0)),ft+Vector((-.1,w*.5,0)),w*e+1e-4)
        for j,L_ in enumerate(hx):
            for m,o in enumerate(L_): v=m/26; v2=(m+1)/26; G=lambda v: st0.lerp(ft,v)+Vector((0,.42*sin(tau*(2.2*v+.5*j)+t*30)*(.35+.65*v),.42*cos(tau*(2.2*v+.5*j)+t*30)*(.35+.65*v))); link(o,G(v),G(v2),.07*e if e>.03 else 0)
        X=(.98,-.12,1.2); st.set(X,pulse(t,HT-.01,HT+.006,HT+.025,HT+.07),.55); burst(bb,X,t,HT,.85,2.8); burst(bw,X,t,HT,.78,1.9); burst(dirt,(-2.4,.1,.06),t,GO,.78,2.0,1.1)
        for i,g in enumerate(rg): u_=seg(t,HT+.03*i,HT+.15+.03*i); g.set((1.2+2.0*out(u_),.1,1.3),.35+1.05*out(u_),.17*(1-u_) if 0<u_<.86 else 0)
        k=out(seg(t,HT,.77)); pose(f,(1.35+5.2*k,0,.95*sin(pi*min(1,k*.9)),180,-70*k,6-34*k,0,0,34+80*k,8+50*k,28+80*k,8+50*k,10+20*k,-10)); bpy.context.view_layer.update(); m=int(n/2+.02)*25; hd=y.h.matrix_world.translation; h=f.h.matrix_world.translation; L=[("FA JIN %d%%"%m if m and t<GO else "+75% DAMAGE" if HT<=t<.86 else "YOU",(hd.x,hd.y,hd.z+.88))]
        if h.x<3.6 and t>.6: L.append(("FOE",(h.x,h.y,h.z+.75)))
        return L
    return fr
def smokemat(name,thick):       # smoke: the blocks give the form, the edge of every puff fades away
    m=bpy.data.materials.new(name); m.use_nodes=True; n=m.node_tree.nodes; L=m.node_tree.links; n.clear(); N=lambda k,op=None: (lambda x: (setattr(x,"operation",op) if op else None,x)[1])(n.new(k)); o=N("ShaderNodeOutputMaterial"); oi=N("ShaderNodeObjectInfo"); g=N("ShaderNodeNewGeometry"); sb=N("ShaderNodeVectorMath",'SUBTRACT'); L.new(g.outputs["Position"],sb.inputs[0]); L.new(oi.outputs["Location"],sb.inputs[1]); cr=N("ShaderNodeVectorMath",'CROSS_PRODUCT'); L.new(sb.outputs[0],cr.inputs[0]); L.new(g.outputs["Incoming"],cr.inputs[1]); le=N("ShaderNodeVectorMath",'LENGTH'); L.new(cr.outputs[0],le.inputs[0]); dv=N("ShaderNodeMath",'DIVIDE'); L.new(le.outputs["Value"],dv.inputs[0]); L.new(oi.outputs["Alpha"],dv.inputs[1])
    mr=N("ShaderNodeMapRange"); mr.interpolation_type='SMOOTHSTEP'; L.new(dv.outputs[0],mr.inputs[0]); mr.inputs[1].default_value=.5; mr.inputs[2].default_value=1.0; mr.inputs[3].default_value=thick; mr.inputs[4].default_value=0
    nz=N("ShaderNodeVectorMath",'NORMALIZE'); L.new(sb.outputs[0],nz.inputs[0]); am=N("ShaderNodeVectorMath",'MULTIPLY_ADD'); am.inputs[1].default_value=(.3,)*3; L.new(g.outputs["Normal"],am.inputs[0]); L.new(nz.outputs[0],am.inputs[2]); dt=N("ShaderNodeVectorMath",'DOT_PRODUCT'); dt.inputs[1].default_value=Vector((-.45,-.35,.82)).normalized(); L.new(am.outputs[0],dt.inputs[0]); m2=N("ShaderNodeMapRange"); L.new(dt.outputs["Value"],m2.inputs[0]); m2.inputs[1].default_value=-.8; m2.inputs[2].default_value=1; m2.inputs[3].default_value=.3; m2.inputs[4].default_value=1.3; e=N("ShaderNodeEmission"); L.new(oi.outputs["Color"],e.inputs[0]); L.new(m2.outputs[0],e.inputs[1]); tr=N("ShaderNodeBsdfTransparent"); mx=N("ShaderNodeMixShader"); L.new(mr.outputs[0],mx.inputs[0]); L.new(tr.outputs[0],mx.inputs[1]); L.new(e.outputs[0],mx.inputs[2]); L.new(mx.outputs[0],o.inputs[0]); m.surface_render_method='DITHERED'; m.use_backface_culling=True; MAT[name]=m
def E_smokescreen():  # one sweep of the arm and a violet wall rolls over the foes; they are only dark shapes, swinging at nothing; two green eyes, then one of them flies out
    ground(); y=hero(); smokemat('smoke',.97); smokemat('veil',.2); S.eevee.taa_render_samples=40; pw=grit(y); b=S.world.node_tree.nodes.get("Background"); A=foe(); B=foe(); cw=Cowl(4); r=random.Random(12); pu=[]; hit=Bits(26,(.5,1,.8,1),.13,3); st=Star((.4,1,.7,1)); X0=-2.4; HT=.7
    for f in(A,B): s=sword((.62,.66,.74,1),"solid",f.ar[1]); s.location=(0,0,-.6); s.rotation_euler=(0,pi/2,0)
    eye=[box((.05,2.2*P,1.5*P),(4.45*P,sd*2*P,3.8*P),(.2,1,.55,1),"glow",y.h) for sd in(-1,1)]
    for i in range(112):   # behind the people: thick, round, dark in the gaps; in front of them only a thin veil
        ve=i>=84; x=r.uniform(-3.1,3.4); top=2.7*(1-(abs(x-.1)/4.6)**3); z=r.random()**(1.6 if ve else .95)*top*(.75 if ve else 1); yy=r.uniform(-1.3,-.7) if ve else r.uniform(2.0,3.0)+.35*(1-z/2.8); q=z/2.8; v=r.uniform(.8,1.15); c=Vector((.25,.1,.46)).lerp(Vector((.62,.4,.92)),min(1,.1+q))*v; o=ob(mesh("puff",puff_me),"veil" if ve else "smoke",(*c,1)); o.visible_shadow=False; pu.append((o,x,yy,z,r.uniform(.62,1.05)*(1.1 if ve else 1),r.random()))
    dark=[[(o,o.color[:]) for o in f.r.children_recursive if o.type=='MESH'] for f in(A,B)]
    wk=[]
    for i in range(16): c=(.5,.32,.78); o=ob(mesh("puff",puff_me),"smoke",(*c,1)); o.visible_shadow=False; wk.append((o,r.random(),r.random(),r.random()))
    K=[(0,-2.4,0,0,0,0,6,0,0,10,10,10,10,10,-12),(.07,-2.4,0,-.06,0,0,20,-50,-10,-60,50,30,20,28,-30),(.13,-2.35,0,-.05,0,0,16,46,-6,96,40,-30,30,30,-30),(.24,-2.35,0,-.02,0,0,8,20,0,50,30,10,20,20,-22),(.34,-1.9,.5,-.08,12,0,30,0,-20,-30,16,30,16,40,-40),(.42,-.5,.75,-.05,5,0,34,0,-24,30,16,-30,16,-44,44),(.52,.75,.75,-.08,-20,0,34,0,-24,-30,16,30,16,44,-44),(.6,1.0,.4,-.12,-25,0,30,-40,-20,-60,30,50,16,36,-36),(.66,.95,.1,-.08,0,0,34,-50,-20,-95,24,60,10,44,-44),(.7,1.25,0,.05,0,0,22,56,-14,98,2,-66,20,-46,48),(.78,1.35,0,.02,0,0,18,52,-14,92,2,-60,20,-44,46),(.9,1.3,0,0,0,0,6,6,0,14,12,14,12,14,-16),(1,1.3,0,0,0,0,4,0,0,8,12,8,12,12,-14)]
    def body(t): pose(y,keys(K,t))
    def fr(t):
        s=shake(t,[HT],.12); cam((-.2,-10.8,2.6),(-.05+s+.35*ease(seg(t,.68,.76)),s*.6,1.35)); body(t); scarf(y,t,.7,.2); cw.set(y,t,.5); pw.set(t,body,0,0,0); mane(pw); go=seg(t,.1,.34); die=ease(seg(t,.86,.99)); hv=keys(K,t)
        for o in eye: o.scale=(.05,2.2*P,1.5*P) if .1<t<.95 else (1e-4,)*3
        for o,x,yy,z,sz,q in pu:                     # the wall rolls out from the hand: near puffs first, each one swells, turns and drifts up a little
            d=(x-X0)/5.8; k=out(max(0,min(1,(go*1.45-d*1.0-.08*q)/.45))); wob=t*tau; x1=X0+.5+(x-X0-.5)*(.35+.65*k)+.13*sin(wob+q*9); z1=z*(.25+.75*k)+.09*sin(wob*2+q*17)+.12; blow=0
            if t>HT and abs(z-1.25)<.95 and x>1.4: blow=out(seg(t,HT,HT+.05))*(1-.0)     # the thrown foe tears a hole
            rr=sz*(.25+.75*k)*(1+.06*sin(wob*2+q*30))*(1-.9*blow)*(1-die); on=k>.01; o.location=(x1+1.3*blow,yy+.12*cos(wob+q*13),z1+.7*die); o.scale=(max(rr,1e-3) if on else 1e-3,)*3; o.rotation_euler=(.35*sin(wob+q*5),.3*cos(wob+q*7),q*6+.5*sin(wob+q)); o.color=(*o.color[:3],max(rr,1e-3))
        bl=pulse(t,.28,.34,.95,.99); u=out(seg(t,HT,.84)); w=tau*t; ax=2.15+3.2*u; pose(A,(ax,0,.7*sin(pi*min(1,u)),180+bl*50*sin(3*w)*(1-seg(t,.6,.66)),-70*u,8-30*u,0,0,50*bl+60*u,10+40*u,20+bl*(50+45*sin(5*w))*(1-u)+90*u,10+40*u,10+10*u,-10)); pose(B,(-.6,1.35,0,180+bl*80*sin(2*w+1.2),0,8+8*bl*sin(4*w),0,0,50*bl,16,20+bl*(50+45*sin(4*w+2)),12,14*bl*sin(5*w)+4,-14*bl*sin(5*w)-4))
        for f,D in((A,dark[0]),(B,dark[1])):
            kk=pulse(t,.2 if f is B else .26,.27 if f is B else .33,HT if f is A else .88,HT+.02 if f is A else .97)
            for o,c in D: o.color=(*Vector(c[:3]).lerp(Vector((.045,.02,.09)),.88*kk),1)
        C1=(1.95,-.15,1.35); st.set(C1,pulse(t,HT-.01,HT+.005,HT+.02,HT+.06),.42); burst(hit,C1,t,HT,.88,1.9)
        for o,a,b_,q in wk:                          # smoke that hangs on the thrown foe
            v=max(0,u-.09*q*8*.35); rr=.42*(1-.5*a)*pulse(t,HT,HT+.03,.84,.93); o.location=(2.0+3.2*v*(1-.15*a),(b_-.5)*.7,1.0+.55*sin(pi*v)+(q-.5)*.8); o.scale=(max(rr,1e-3),)*3; o.color=(*o.color[:3],max(rr,1e-3)); o.rotation_euler=(a*6,b_*6,t*3)
        bpy.context.view_layer.update(); L=[]; h=y.h.matrix_world.translation; a=A.h.matrix_world.translation; b1=B.h.matrix_world.translation; L.append(("YOU",(h.x,h.y,h.z+.95)))
        if a.x<4.1: L.append(("CANNOT SEE YOU" if .36<t<.66 else "FOE",(a.x,a.y,2.75 if t<HT else a.z+.75)))
        if t<.3: L.append(("FOE",(b1.x,b1.y,b1.z+.7)))
        return L
    return fr
def E_body(k):        # the figure on the skill's screen: it faces you, sways a little, and shows the chosen part on the body. Clear background, loops
    def make():
        S.render.film_transparent=True; S.render.image_settings.color_mode='RGBA'; S.render.resolution_x=408; S.render.resolution_y=450; y=hero(); pw=grit(y); cw=Cowl(6 if k=="over" else 4,(.35,.75,1,1) if k=="over" else GREEN); RD=(1,.05,.04,1); r=random.Random(3)
        if k=="blackwhip": wh=[Whip(18,.12) for _ in range(6)]
        if k=="float": bt=Bits(16,PINK,.08,4)
        if k=="danger_sense": bo=[box((1,1,1),(0,0,-9),(1,.8,.1,1),"glow") for _ in range(8)]
        if k=="smokescreen": smokemat("smoke",.93); S.eevee.taa_render_samples=32; pu=[(ob(mesh("puff",puff_me),"smoke",(*(Vector((.25,.1,.46)).lerp(Vector((.62,.4,.92)),r.random())),1)),i/22*tau,r.random(),r.random()) for i in range(22)]
        if k=="fa_jin": gl=[(box((w*P,w*P,h*P),((.35 if z<-9 else 0)*P,0,z*P),c,"glow",l),h) for l in y.lg for z,w,h,c in((-10,5.9,4.6,(1,.4,.33,1)),(-6.9,4.9,2,(1,.16,.12,1)),(-4.9,4.9,2,RD),(-2.7,4.8,2.2,(.7,.03,.03,1)))]
        if k in("smash","over"): st=Star(HOT); inb=Bits(14,HOT,.07,5)
        if k=="over": li=[(box((.2*P,.35*P,q*P),((2.15 if j%2 else .6)*P,(r.uniform(-1.4,1.4) if j%2 else -2.12)*P,z*P),HOT,"glow",p,(r.uniform(-.5,.5),0,0)),0) for p,zs in((y.ar[0],(-1,-3,-5)),(y.ar[1],(-1,-3,-5)),(y.lg[0],(-2,-4,-6)),(y.lg[1],(-2,-4,-6))) for j,z in enumerate(zs) for q in(3,)]
        def body(t):
            b=sin(tau*t); up=.16+.05*b if k=="float" else 0; f=k in("smash","over"); fl=k=="float"; w=22 if k=="blackwhip" else 9
            pose(y,(0,0,up,-76+7*sin(tau*t),0,3+1.2*b,0,-2,(74+3*b) if f else 6,14 if f else w+2*b,-14 if f else 6,16 if f else w+2*b,-16-4*b if fl else 0,24+4*b if fl else 0)); s=rad(7); y.lg[0].rotation_euler.x=-s; y.lg[1].rotation_euler.x=s
        def fr(t):
            cam((0,-8.6,1.45),(0,0,1.0)); body(t); scarf(y,t,.5,.1); cw.set(y,t,1 if k!="none" else 0); pw.set(t,body,1 if k=="gearshift" else 0,0,.8 if k=="gearshift" else 0); mane(pw); bpy.context.view_layer.update(); M=y.bd.matrix_world; H=y.h.matrix_world; a=limbs(y)
            if k=="blackwhip":
                for i,w in enumerate(wh):
                    q=-1 if i%2 else 1; o=M@Vector((-.14,q*.16,.18+.17*(i//2))); z=(.95,.35,-.4)[i//2]; ph=tau*t+i*1.3
                    w.set(lambda u: o+Vector((q*(1.15*u+.12*sin(ph+4*u)*u),.35*u-.5*u*u,z*u+.24*sin(pi*u*1.5)+.13*sin(ph+5*u)*u)),1,.45)
            if k=="float": bt.set(lambda q: (((q[0]-.5)*.75,(q[1]-.5)*.5,.2-.5*((q[2]+2*t)%1)),sin(pi*((q[2]+2*t)%1))))
            if k=="danger_sense":
                for q in(-1,1):
                    on=.75+.25*sin(tau*3*t+q); z=[H@Vector(p) for p in((.05,q*.3,.62),(.05,q*.52,.5),(.05,q*.42,.36),(.05,q*.66,.18))]
                    for j in range(3): link(bo[j+(4 if q>0 else 0)],z[j],z[j+1],.085*on)
            if k=="smokescreen":
                for o,an,q,v in pu: rr=(.24+.2*q)*(1+.08*sin(tau*(t+v))); d=.42+.45*v+.05*sin(tau*(t+q)); o.location=(cos(an)*d,sin(an)*d*.7,.1+.55*q*q+.05*sin(tau*(t+v))); o.scale=(rr,)*3; o.rotation_euler=(.3*sin(tau*(t+v)),v*6,q*6); o.color=(*o.color[:3],rr)
            if k=="fa_jin":
                for i,(o,h) in enumerate(gl): o.scale.z=h*P*(1+.05*sin(tau*2*t-i))
            if k in("smash","over"):
                h=a[0]; st.set(h+Vector((0,-.16,0)),.5+.3*sin(tau*2*t),.16 if k=="smash" else .26); inb.set(lambda q: (h+Vector((-.2-.8*abs(cos(q[0]*tau)),-.3,sin(q[0]*tau)))*(.12+.6*(1-(q[2]+2*t)%1)),sin(pi*((q[2]+2*t)%1))))
            hd=H@Vector((.1,0,.22)); return [("smash",a[0]),("blackwhip",M@Vector((.1,-.28,.5))),("float",a[2]),("danger_sense",H@Vector((.23,-.2,.32))),("smokescreen",H@Vector((.23,0,.08))),("fa_jin",y.lg[0].matrix_world@Vector((.13,-.05,-.3))),("gearshift",M@Vector((.13,0,.32)))]
        return fr
    return make
FN=dict(gs_self=E_gs_self,gs_foe=E_gs_foe,gs_arrow=E_gs_arrow,gs_friend=E_gs_friend,od_flurry=E_od_flurry,od_reel=E_od_reel,od_pinball=E_od_pinball,od_feint=E_od_feint,smash=E_smash,blackwhip=E_blackwhip,float=E_float,danger_sense=E_danger_sense,smokescreen=E_smokescreen,fa_jin=E_fa_jin,bw_swing=E_bw_swing,bw_body=E_bw_body,bw_brace=E_bw_brace,bw_friend=E_bw_friend,gearshift=E_gearshift,overdrive=E_overdrive,deku_overlay=E_deku_overlay,**{'smash_'+k:E_move(k) for k in('kick','upper','headbutt','axe')},**{'body_'+k:E_body(k) for k in('none','smash','blackwhip','float','danger_sense','smokescreen','fa_jin','gearshift','over')})
import time
for n in NAMES:
    t0=time.time(); reset(); random.seed(1); fr=FN[n](); S.camera.data.lens=dict(smash=57,blackwhip=69,float=61,danger_sense=74,smokescreen=55,fa_jin=55,bw_swing=49,bw_body=62,bw_brace=68,bw_friend=50,gearshift=55,overdrive=55,deku_overlay=55,gs_self=56,gs_foe=58,gs_arrow=58,gs_friend=58,od_flurry=58,od_reel=58,od_pinball=58,od_feint=58,smash_kick=68,smash_upper=58,smash_headbutt=74,smash_axe=62).get(n,104 if n.startswith("body_") else 50); lab={}; os.makedirs(f"{OUT}/{n}",exist_ok=True)
    for i in (ONLY or range(NF)):
        L=fr(i/NF); bpy.context.view_layer.update(); lab[i]=[(s,*[round(v,4) for v in world_to_camera_view(S,S.camera,Vector(p))[:2]]) for s,p in L]; S.render.filepath=f"{OUT}/{n}/{i:03d}.png"; bpy.ops.render.render(write_still=True)
    json.dump(lab,open(f"{OUT}/{n}/lab.json","w")); print("DONE",n,round(time.time()-t0,1),flush=True)
