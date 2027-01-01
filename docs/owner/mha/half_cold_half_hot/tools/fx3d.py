# Half-Cold Half-Hot effects in 3D. Scene helpers down to "own part" are copied from the One For All / New Order packs, so all My Hero pictures share one world.
# usage: blender -b --factory-startup -P fx3d.py -- ice_path,ice_wall,frost_grip,heaven <out dir> 48 [frames]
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
def link(o,p,q,w,h=None): d=Vector(q)-Vector(p); o.rotation_mode='QUATERNION'; o.location=(Vector(p)+Vector(q))/2; o.rotation_quaternion=d.to_track_quat('X','Z'); o.scale=(max(d.length*1.04,1e-3),max(w,1e-3),max(h or w,1e-3))
def sword(col,m,par=None):
    e=bpy.data.objects.new("sw",None); C.objects.link(e); e.parent=par; box((.07,.05,.28),(0,0,-.02),(.12,.06,.03,1) if m=="solid" else col,m,e); box((.12,.42,.08),(0,0,.16),(.8,.5,.1,1) if m=="solid" else col,m,e); box((.05,.15,1.15),(0,0,.76),col,m,e); box((.05,.09,.14),(0,0,1.38),col,m,e); return e
def arrow(col=(.3,.18,.08,1),tip=(.75,.78,.85,1)):
    e=bpy.data.objects.new("ar",None); C.objects.link(e); e.rotation_mode='QUATERNION'; box((.8,.05,.05),(0,0,0),col,"solid",e); box((.16,.13,.13),(.44,0,0),tip,"solid",e,(.78,0,0)); box((.2,.02,.2),(-.36,0,0),(.9,.9,.9,1),"solid",e); box((.2,.2,.02),(-.36,0,0),(.9,.9,.9,1),"solid",e); return e
def aim(o,p,d,s=1): o.location=p; o.rotation_quaternion=Vector(d).to_track_quat('X','Z'); o.scale=(max(s,1e-3),)*3
# ---------------------------------------------------------------- own part
P=1.8/32; ICE=(.13,.46,.86,1); ICD=(.045,.22,.62,1); ICL=(.50,.82,.98,1); SNOW=(.86,.95,1,1)
def imat(k):          # ice: hard shiny facets with light inside; "clear" lets you see who is in it
    if k in MAT: return MAT[k]
    m=bpy.data.materials.new(k); m.use_nodes=True; n=m.node_tree.nodes; L=m.node_tree.links; p=n.get("Principled BSDF"); o=n.get("Material Output"); oi=n.new("ShaderNodeObjectInfo"); g=n.new("ShaderNodeNewGeometry"); lw=n.new("ShaderNodeLayerWeight"); lw.inputs[0].default_value=.3
    r=n.new("ShaderNodeMapRange"); L.new(g.outputs["Random Per Island"],r.inputs[0]); r.inputs[3].default_value=-.0; r.inputs[4].default_value=.30; mx=n.new("ShaderNodeMix"); mx.data_type='RGBA'; L.new(r.outputs[0],mx.inputs[0]); L.new(oi.outputs["Color"],mx.inputs[6]); mx.inputs[7].default_value=(.75,.94,1,1)
    L.new(mx.outputs[2],p.inputs["Base Color"]); p.inputs["Roughness"].default_value=.18; p.inputs["Emission Color"].default_value=(.16,.5,.95,1); p.inputs["Emission Strength"].default_value=.13
    if k=="clear":
        tr=n.new("ShaderNodeBsdfTransparent"); ms=n.new("ShaderNodeMixShader"); a=n.new("ShaderNodeMath"); a.operation='MULTIPLY_ADD'; a.inputs[1].default_value=.6; a.inputs[2].default_value=.34; L.new(lw.outputs["Facing"],a.inputs[0]); L.new(a.outputs[0],ms.inputs[0]); L.new(tr.outputs[0],ms.inputs[1]); L.new(p.outputs[0],ms.inputs[2]); L.new(ms.outputs[0],o.inputs[0]); m.surface_render_method='BLENDED'; m.use_backface_culling=True
    MAT[k]=m; return m
def shard_me(seed):   # one crystal, foot at 0, tip at z=1: six uneven sides, a shoulder, a slanted point. Every facet is its own island, so each catches its own light
    r=random.Random(seed); n=6; w=[r.uniform(.72,1.12) for _ in range(n)]; sh=[r.uniform(.55,.74) for _ in range(n)]; tip=Vector((r.uniform(-.16,.16),r.uniform(-.16,.16),1)); q=[]
    A=[Vector((cos(tau*i/n)*.5*w[i],sin(tau*i/n)*.5*w[i],0)) for i in range(n)]; Bb=[Vector((a.x*.86+tip.x*.4,a.y*.86+tip.y*.4,sh[i])) for i,a in enumerate(A)]
    for i in range(n): j=(i+1)%n; q+=[(A[i],A[j],Bb[j],Bb[i]),(Bb[i],Bb[j],tip)]
    v=[];f=[]
    for c in q: b=len(v); v+=[tuple(a) for a in c]; f.append(tuple(range(b,b+len(c))))
    return frompy(v,f)
def shard(col=ICE,seed=0,m="ice"): o=ob(mesh(f"shard{seed%7}",lambda:shard_me(seed%7)),imat(m),col); o.visible_shadow=True; o.rotation_mode='QUATERNION'; o.scale=(1e-3,)*3; return o
def grow(o,p,d,h,w,k): d=Vector(d); o.location=p; o.rotation_quaternion=d.to_track_quat('Z','Y'); o.scale=(max(w*min(1,k*1.6),1e-3),)*2+(max(h*k,1e-3),)
def cube_ice(size,col=ICE,m="ice"):
    def b():
        c=cube_me(); v=[];f=[]
        for p in c.polygons: b0=len(v); v+=[tuple(c.vertices[i].co) for i in p.vertices]; f.append(tuple(range(b0,b0+4)))
        return frompy(v,f)
    o=ob(mesh("cubei",b),imat(m),col,(0,0,-9),size); o.visible_shadow=(m=="ice"); return o
def fill():
    l=bpy.data.lights.new('fill','SUN'); l.energy=1.6; l.color=(.95,.97,1); l.use_shadow=False; o=bpy.data.objects.new('fill',l); o.rotation_euler=(1.05,0,-.35); C.objects.link(o)
def shoto():          # facing +x his right side is toward -y: white hair, ice arm. Left side +y: red hair, fire arm
    fill(); NV=(.035,.075,.24,1); y=Man(NV,(.03,.055,.17,1),(.80,.84,.92,1)); R=(.52,.03,.035,1); V=(.42,.46,.54,1); M=(.34,.37,.43,1)
    b=lambda s,l,c,par:box([a*P for a in s],[a*P for a in l],c,"solid",par)
    b((8.75,4.4,2.75),(0,2.2,7),R,y.h); b((3.15,4.4,6.1),(-2.9,2.2,4.6),R,y.h); b((5,.35,3.2),(.6,4.1,5),R,y.h); b((5,.35,3.2),(.6,-4.1,5),(.80,.84,.92,1),y.h)
    b((.3,2.6,2.6),(4.12,2.2,4.0),(.42,.13,.12,1),y.h); b((.36,1.9,1.2),(4.16,2,3.6),WHT,y.h); b((.42,.95,1.2),(4.17,1.5,3.6),(.03,.55,.6,1),y.h)
    b((4.55,8.5,7),(0,0,6.6),V,y.bd); b((4.7,2,11.4),(0,0,6),NV,y.bd); b((4.8,8.8,1.6),(0,0,1),(.55,.36,.12,1),y.bd); [b((1.4,1,1.5),(2.7,s,1),M,y.bd) for s in(-2.6,0,2.6)]
    for a in y.ar: b((4.5,4.5,2.2),(0,0,-7.4),M,a)
    for l in y.lg: b((5,4.6,4.6),(.3,0,-9.9),(.78,.81,.86,1),l); b((5.2,4.8,.8),(.3,0,-11.8),(.2,.22,.27,1),l)
    y.fr=[]
    for i,(x,yy,z,dx,dy,dz) in enumerate(((1,-2,-7,.5,-1,-.4),(-1,-2,-9.6,-.3,-1,-.2),(2,-.4,-10,1,-.4,-.3),(0,-2.1,-3.4,.1,-1,.5),(-1.6,-1.6,-.6,-.4,-1,.7),(1.8,-1.4,-5,1,-.7,.2))): o=shard(ICL,i); o.parent=y.ar[0]; y.fr.append((o,(x*P,yy*P,z*P),(dx,dy,dz),2.6+1.2*(i%3)))
    return y
def frost(y,k,arm=0): # crystals on the ice arm; they follow the arm
    for i,(o,p,d,h) in enumerate(y.fr): grow(o,p,d,h*P*1.3,1.9*P,max(0,min(1,k*1.6-.1*i)))
class Dust:           # frost dust: small white blocks that puff up from one place and settle
    def __init__(s,n=22,seed=1,size=.1,col=SNOW): s.b=Bits(n,col,size,seed)
    def set(s,c,u,r=1,up=.7):
        def f(q): a=q[0]*tau; d=out(u)*r*(.3+.7*q[1]); return ((c[0]+cos(a)*d,c[1]+sin(a)*d*.8,c[2]+.05+up*q[2]*4*u*(1-u)*(1-.4*u)),(1-u)*(.7+q[3]) if 0<u<1 else 0)
        s.b.set(f)
class Chunks:         # broken ice: thrown out, turns, falls, lies a moment, melts
    def __init__(s,n,seed=1,size=.3): r=random.Random(seed); s.o=[]; s.q=[]; [ (s.o.append(shard((ICE,ICL,ICD)[i%3],i) if i%2 else cube_ice(1,(ICL,ICE)[i%4//2])),s.q.append([r.random() for _ in range(8)])) for i in range(n)]; s.s=size
    def set(s,c,u,box3=(1,1,1),v=2.4,g=6,T=1.0):   # u 0..1 over T seconds
        for o,q in zip(s.o,s.q):
            tt=u*T*1.6; x=c[0]+(q[0]-.5)*box3[0]+(q[3]-.5)*v*tt; yy=c[1]+(q[1]-.5)*box3[1]+(q[4]-.5)*v*tt; z0=c[2]+q[2]*box3[2]; vz=q[5]*v*.9; z=z0+vz*tt-g*tt*tt/2; z=max(.08,z); k=(1-ease(seg(u,.7,1))) if 0<u<1 else 0; sz=s.s*(.5+q[6])*k
            o.location=(x,yy,z); o.rotation_mode='XYZ'; o.rotation_euler=(q[7]*6+u*5*q[0],q[6]*6+u*4*q[1],q[5]*6); o.scale=(max(sz*.75,1e-3),max(sz*.75,1e-3),max(sz,1e-3))
def E_ice_path():     # he runs in, real ice blocks spring up under his feet and climb over a foe; he slides across and off the other side
    ground(); cam((1.6,-14.6,4.6),(.3,0,2.35)); y=shoto(); f=foe(); sw=sword((.62,.66,.74,1),"solid",f.ar[1]); sw.location=(0,0,-.6); sw.rotation_euler=(0,pi/2,0); r=random.Random(3); xs=list(range(-5,8)); hz=lambda x:0 if x<-4 else 3.1*ease(seg(x,-4.5,0))*(1-ease(seg(x,2.4,6.8)))+.42
    H=[max(.5,round(hz(x+.5)*2)/2) for x in xs]; BL=[]; SP=[]; dust=[Dust(12,i,.13) for i in range(5)]
    for i,(x,h) in enumerate(zip(xs,H)):
        z=h; n=0
        while z>0 and n<2: s=min(1,z); BL.append((cube_ice(1,(ICE,(.19,.54,.90,1),(.08,.36,.78,1))[r.randrange(3)]),x,z-s/2,s,n)); z-=s; n+=1
        for s in(-1,1):
            for j in range(2): SP.append((shard((ICE,ICD,ICL)[r.randrange(3)],r.randrange(7)),x+.25+.5*j,s*.42,h-.35,(r.uniform(-.7,-.1),s*r.uniform(.7,1.2),r.uniform(.1,.75)),r.uniform(.6,1.15),x))
    top=lambda X:sum(H[i]*max(0,1-abs(X-(x+.5))) for i,x in enumerate(xs)) if -4.5<=X<=7.5 else (H[0]*seg(X,-5.2,-4.5) if X<0 else H[-1])
    def fr(t):
        X=-8.2+16.6*(t*.92+.04+.03*sin(tau*t)); run=1-ease(seg(X,-5,-4)); z=top(X); y.set((X,0,z),0,arm=40*sin(tau*5*t)*run+(-38)*(1-run),arm2=-40*sin(tau*5*t)*run+48*(1-run),spread=.75*(1-run)+.05,lean=.16+.12*(1-run)*(1 if X<1 else -.2),walk=.6*sin(tau*5*t)*run+.42*(1-run),head=-.1); frost(y,1-run*.7)
        for o,x,zz,s,n in BL: k=out(seg(X,x-2.9,x-1.7)); m=1-ease(seg(X,x+7.6,x+9.6)) if x<-1 else 1; m*=1-ease(seg(t,.93,.995)); k*=m; o.location=(x+.5,0,zz*k-(1-k)*.4); o.scale=(1.0*max(k,1e-3),max(k,1e-3)*1.0,max(s*k,1e-3))
        for o,x,yy,zz,d,h,bx in SP: k=out(seg(X,bx-2.4,bx-.9))*(1-ease(seg(t,.9,.98))); grow(o,(x,yy,max(.02,zz)),d,h,.36,k)
        for i,d in enumerate(dust): u=(t*8+i/5)%1; e=X+2.1-1.6*u; d.set((e+.4,0,(top(min(7.2,max(-4.4,e))) if e>-4.6 else 0)),u if -4.6<e<8 else 0,.9,.55)
        hop=.45*abs(sin(tau*4*t))*pulse(t,.4,.44,.62,.68); f.set((1.2,-2.0,hop),180-70*pulse(t,.34,.46,.7,.9),arm=40*pulse(t,.38,.45,.6,.7),arm2=20+(120+30*sin(tau*8*t))*pulse(t,.38,.45,.62,.7),walk=.1+.3*hop,head=-.4*pulse(t,.3,.42,.62,.7)); return [("YOU",(X,0,z+2.35)),("FOE",(1.2,-2.0,2.35+hop))]
    return fr
def E_ice_wall():     # palm up: a wall 5 wide and 3 high slams up block by block, arrows and a bomb hit it, one block bursts, you are safe
    ground(); cam((2.1,-12.6,5.0),(1.05,0,1.2)); y=shoto(); fs=[foe(),foe()]; r=random.Random(7); BL=[]; W=[]; ar=[arrow() for _ in range(5)]; bomb=box(.42,(0,0,-9),(.05,.05,.07,1)); fuse=box(.13,(0,0,-9),(1,.55,.1,1),"glow"); boom=Bits(34,(1,.45,.08,1),.3,4); ch=Chunks(16,5,.34); hits=[Dust(8,20+i,.09) for i in range(5)]; dst=[Dust(12,40+i,.15) for i in range(3)]
    for j in range(5):
        for k in range(3): BL.append((cube_ice(1,(ICE,(.19,.54,.90,1),(.08,.36,.78,1),ICE)[r.randrange(4)]),j-2,k,abs(j-2)))
        for i in range(2): W.append((shard((ICE,ICL,ICD)[r.randrange(3)],r.randrange(7)),r.uniform(-.25,.25),j-2+(i-.5)*.5,r.uniform(.5,1.15),(r.uniform(-.25,.25),(j-2)*.16+r.uniform(-.2,.2),1),2.94)); W.append((shard((ICE,ICD)[r.randrange(2)],r.randrange(7)),.4,j-2+(i-.5)*.5,r.uniform(.6,1.0),(1,r.uniform(-.3,.3),r.uniform(.25,.8)),.08))
    hit=[(-1.2,1.4),(.6,2.2),(-.2,.9),(1.5,1.6),(-1.8,2.3)]
    def fr(t):
        up=pulse(t,.10,.17,.80,.9); y.set((-2.2,0,0),0,arm=95*pulse(t,.06,.12,.22,.3)+55*pulse(t,.2,.3,.76,.86),arm2=35*pulse(t,.2,.3,.76,.86),lean=.3*pulse(t,.08,.13,.72,.82),walk=.38*pulse(t,.08,.13,.72,.82),spread=.15,head=.1); frost(y,.35+.65*up); hole=t>.6
        for o,j,k,d in BL:
            g=out(seg(t,.11+.022*d+.022*k,.17+.022*d+.022*k)); ml=ease(seg(t,.80+.02*(2-k)+.015*d,.9+.02*(2-k)+.015*d)); g*=1-ml; sh=.05*pulse(t,.595,.6,.61,.65)*sin(tau*30*t); gone=hole and j==0 and k==2; kk=1e-3 if gone else max(g,1e-3); o.location=(sh,j,(k+.5)*g-(1-g)*.5); o.scale=(kk,kk*.995,kk)
        for o,x,yy,h,d,z in W: g=out(seg(t,.18+.03*abs(yy)*.6,.25+.03*abs(yy)*.6))*(1-ease(seg(t,.77,.83))); g=0 if hole and abs(yy)<.6 and z>1 else g; grow(o,(x,yy,z),d,h,.42,g)
        for i,a in enumerate(ar):
            t0=.25+.06*i; u=seg(t,t0,t0+.075); hy,hz=hit[i]; st=Vector((4.5,[-1.1,1.1][i%2],1.35)); p=st.lerp(Vector((.95,hy,hz)),u); p.z+=.35*sin(pi*u); fall=seg(t,.78,.86); p.z=max(.06,p.z-2.6*fall*fall*1.6); aim(a,p,(-1,(hy-st.y)*.2,(-.25 if u>.5 else .15)-fall),1 if 0<u and t<.9 else 0); hits[i].set((.6,hy,hz-.1),seg(t,t0+.07,t0+.17),.6,.3)
        u=seg(t,.47,.6); p=Vector((4.5,-1.1,1.6)).lerp(Vector((.75,0,2.4)),u); p.z+=1.5*sin(pi*u); on=1 if 0<u<1 else 0; bomb.location=p; bomb.scale=(.42*on+1e-4,)*3; bomb.rotation_euler=(u*6,u*9,0); fuse.location=p+Vector((0,0,.3)); fuse.scale=(.14*on+1e-4,)*3; burst(boom,(.7,0,2.4),t,.6,.74,1.7,.25); ch.set((.2,0,2.1),seg(t,.6,.84),(.8,1,.8),2.6)
        for i,d in enumerate(dst): d.set((.1,(i-1)*1.8,.1),seg(t,.12+.02*abs(i-1),.27),1.5,.7)
        for i,f in enumerate(fs): s=pulse(t,.24+.06*i,.27+.06*i,.52,.58); f.set((4.5,[-1.1,1.1][i],0),180,arm=88*s+(60*pulse(t,.44,.47,.49,.55) if i==0 else 0),arm2=70*s,walk=.12,lean=-.05*s)
        return [("YOU",(-2.2,0,2.4)),("FOE",(4.5,-1.1,2.4)),("FOE",(4.5,1.1,2.4))]
    return fr
def E_frost_grip():   # a stamp, a line of crystals runs over the ground, first the feet freeze, then the whole foe; then it shatters
    ground(); cam((1.3,-9.9,3.6),(.75,0,1.1)); y=shoto(); f=foe(); s=sword((.62,.66,.74,1),"solid",f.ar[0]); s.location=(0,0,-.6); s.rotation_euler=(0,pi/2,0); r=random.Random(9); FX=1.75
    LN=[(shard((ICE,ICL,ICD)[i%3],i),-1.75+3.2*i/22+r.uniform(-.05,.05),r.uniform(-.22,.22),r.uniform(.28,.62),(r.uniform(.1,.7),r.uniform(-.6,.6),1),i/22) for i in range(23)]
    FT=[(shard((ICE,ICL,ICD)[i%3],i),(FX+cos(tau*i/11)*.36,sin(tau*i/11)*.34,0),(cos(tau*i/11)*.45,sin(tau*i/11)*.45,1),r.uniform(.6,.95),.4) for i in range(11)]
    BD=[(shard((ICE,ICL,ICD)[i%3],i,"clear" if i%8 in(5,6,7) else "ice"),(FX+cos(tau*i/8+.2)*.46,sin(tau*i/8+.2)*.52,.0+.75*(i//8)),(cos(tau*i/8+.2)*.5,sin(tau*i/8+.2)*.5,1.0),r.uniform(.8,1.15),.44) for i in range(24) if sin(tau*i/8+.2)>-.35 or i<8]
    blk=cube_ice(1,(.30,.66,.95,1),"clear"); ck=[box((1,1,1),(0,0,-9),SNOW,"glow") for _ in range(9)]; cp=[(-.3,.2),(-.05,.62),(.12,.95),(-.1,1.35),(.22,1.8)]; cr=[(cp[i],cp[i+1]) for i in range(4)]+[(cp[1],(-.45,.9)),(cp[2],(.5,.75)),(cp[2],(.52,1.25)),(cp[3],(-.5,1.55)),(cp[3],(.5,1.6))]; ch=Chunks(34,6,.36); d1=Dust(16,1,.12); d2=Dust(22,2,.13); d3=Dust(26,3,.14)
    def fr(t):
        walk=ease(seg(t,.0,.24)); X=4.4-(4.4-FX)*walk; fz=seg(t,.27,.34); full=ease(seg(t,.46,.57)); br=t>=.8; tug=sin(tau*14*t)*pulse(t,.33,.35,.44,.48); go=seg(t,.8,1)
        y.set((-2.1,0,0),0,arm=-30*pulse(t,.06,.12,.16,.2)+62*pulse(t,.16,.2,.36,.42)+92*pulse(t,.42,.47,.72,.8),arm2=-20*pulse(t,.1,.2,.7,.8),lean=.2*pulse(t,.16,.2,.72,.8),walk=.5*pulse(t,.1,.18,.7,.8),spread=.1); frost(y,.3+.7*pulse(t,.12,.2,.7,.85))
        shk=.03*sin(tau*24*t)*pulse(t,.72,.75,.79,.8); st=1-fz
        XX=X+shk+1.3*out(seg(t,.8,.9))+1.35*ease(seg(t,.9,1)); f.set((XX,0,.3*sin(pi*seg(t,.8,.88))),180,arm=60*(1-full)+45*full+25*tug,arm2=30*tug,lean=.14*tug-.1*full-.45*pulse(t,.8,.83,.88,.95),walk=.45*sin(tau*4*t)*st*(1-ease(seg(t,.22,.27)))+.15*fz*(1-go)+.4*sin(tau*4*t)*seg(t,.9,.95)*(1-seg(t,.99,1)),spread=.12*full)
        for o,x,yy,h,d,u in LN: grow(o,(x,yy,0),d,h,.24,out(seg(t,.19+.08*u,.23+.08*u))*(1-ease(seg(t,.62+.1*u,.72+.1*u))))
        for i,(o,p,d,h,w) in enumerate(FT): grow(o,(p[0]+shk,p[1],0),d,h,w,0 if br else out(seg(t,.265+.004*i,.31+.004*i)))
        for i,(o,p,d,h,w) in enumerate(BD): grow(o,(p[0]+shk,p[1],p[2]),d,h,w,0 if br else out(seg(t,.455+.0045*i,.52+.0045*i)))
        k=0 if br else full; blk.location=(FX+shk,0,1.06*k); blk.scale=(max(1.12*k,1e-3),max(.98*k,1e-3),max(2.12*k,1e-3))
        for i,(o,(a,b)) in enumerate(zip(ck,cr)): on=seg(t,.71+.008*i,.725+.008*i) if not br else 0; link(o,(FX+a[0],-.56,a[1]),(FX+b[0],-.56,b[1]),.045*on); o.hide_render=on<=0
        ch.set((FX,0,.1),seg(t,.8,.99),(1.1,1,2),3.4); d1.set((-1.7,-.2,0),seg(t,.17,.3),1,.5); d2.set((FX,0,0),seg(t,.27,.4),1.1,.6); d3.set((FX,0,.9),seg(t,.8,.96),1.9,.7)
        return [("YOU",(-2.1,0,2.4)),("FEET FROZEN" if .3<t<.47 else "FROZEN SOLID" if .5<t<.8 else "FOE",(XX,0,2.5))]
    return fr
def E_heaven():       # one stamp and a sweep of the right arm: a glacier of giant shards tears out of the ground, taller than a house, foes caught inside
    ground(); cam((-3.2,-23.5,6.2),(2.6,0,3.9)); y=shoto(); r=random.Random(12); fs=[foe() for _ in range(3)]; FP=[(1.6,-1.7),(4.6,-2.2),(7.8,-1.8)]; G=[]
    for i in range(74):
        u=i/73; x=-2.6+12.6*u; row=(i*7)%5-2; yy=row*.85+r.uniform(-.3,.3)+.6; hh=(1.5+7.2*ease(min(1,u*1.35))*(1-.35*seg(u,.8,1)))*(1-.17*abs(row))*r.uniform(.62,1.12)
        if row<0: hh*=.55
        G.append((shard((ICE,ICD,ICL,ICE,(.3,.68,.95,1))[r.randrange(5)],r.randrange(7)),(x,yy,-.15),(r.uniform(.3,.75),row*.14+r.uniform(-.15,.15),1),hh,.55+hh*.17,u))
    CL=[(shard((ICL,ICE)[i%2],i,"clear" if i%2 else "ice"),(p[0]+cos(a)*.45,p[1]+sin(a)*.4,0),(cos(a)*.35+.2,sin(a)*.35,1),1.5+.6*(i%3),.6,(p[0]+2.6)/12.6) for p in FP for i,a in enumerate([.3,1.3,2.3,3.3,4.2,5.3])]; EB=[cube_ice(1,(.3,.66,.95,1),"clear") for _ in FP]
    ds=[Dust(16,60+i,.34) for i in range(7)]; ch=[Chunks(16,80+i,.75) for i in range(5)]; d0=Dust(18,9,.14)
    def fr(t):
        a,b=.16,.34; e=lambda u:a+(b-a)*u; y.set((-4.2,-.2,0),0,arm=-55*pulse(t,.05,.12,.14,.18)+85*pulse(t,.14,.19,.72,.84),arm2=-25*pulse(t,.1,.18,.72,.84),lean=.12*-pulse(t,.04,.1,.12,.16)+.32*pulse(t,.13,.18,.72,.84),walk=-.5*pulse(t,.04,.1,.12,.16)+.5*pulse(t,.13,.18,.72,.84),spread=.2); frost(y,.25+.75*pulse(t,.08,.2,.76,.9))
        for i,(o,p,d,h,w,u) in enumerate(G+CL):
            q=seg(t,e(u),e(u)+.075); k=out(q)*(1+.07*sin(pi*seg(q,.6,1))); dn=ease(seg(t,.78+.07*u+.02*(i%3)/3,.86+.07*u+.02*(i%3)/3)); grow(o,(p[0],p[1],p[2]-.3*dn*h),d,h,w,k*(1-dn))
        for i,(f,(fx,fy),bk) in enumerate(zip(fs,FP,EB)):
            u=(fx+2.6)/12.6; q=out(seg(t,e(u),e(u)+.06)); fr1=q*(1-ease(seg(t,.8+.07*u,.86+.07*u))); lift=.7*fr1; w=1-q; f.set((fx-.9*0+1.0*(1-ease(seg(t,0,e(u))))*1.0,fy,lift),180,arm=70*q*fr1+20*sin(tau*4*t)*w,arm2=110*fr1-20*sin(tau*4*t)*w,walk=.45*sin(tau*4*t)*w*(1-seg(t,.95,1))*(1 if t<.5 else 0)+.2*fr1,lean=-.2*fr1); bk.location=(fx,fy,lift+1.0); bk.scale=(max(1.25*fr1,1e-3),max(1.05*fr1,1e-3),max(2.3*fr1,1e-3))
        for i,d in enumerate(ds): u=i/6; d.set((-2.2+12*u,-1.9,0),seg(t,e(u)-.01,e(u)+.16),2.0,1.5)
        for i,c in enumerate(ch): u=i/4; c.set((-.6+10*u,-.9,.3),seg(t,.78+.06*u,.99),(3,2.4,2+4*u),3.0,7)
        d0.set((-3.7,-.4,0),seg(t,.14,.28),1.1,.6); fro=t>.36 and t<.8
        return [("YOU",(-4.2,-.2,2.6))]+[("FROZEN" if fro else "FOE",(fx+(1.0*(1-ease(seg(t,0,e((fx+2.6)/12.6))))),fy,2.7+(.7 if fro else 0))) for fx,fy in FP]
    return fr
# ---------------------------------------------------------------- fire side: he faces -x, so the camera sees his left (red) half
FR=((1,.74,.12),(1,.46,.015),(1,.20,.004),(.80,.05,.002),(.22,.012,.004),(.03,.022,.024)); WHOT=((1,.97,.72),(1,.80,.20),(1,.44,.015),(1,.15,.004),(.62,.03,.002),(.03,.022,.024)); STEAM=((.95,.97,1),(.80,.86,.93),(.62,.70,.80),(.5,.58,.7),(.45,.52,.64)); STONE=((.27,.28,.31,1),(.33,.34,.37,1),(.22,.23,.26,1))
def fmat():           # fire: pure light in a full colour, brighter on the side that faces up and to you, so every block keeps its shape
    if "fire" in MAT: return MAT["fire"]
    m=bpy.data.materials.new("fire"); m.use_nodes=True; n=m.node_tree.nodes; L=m.node_tree.links; n.clear(); o=n.new("ShaderNodeOutputMaterial"); oi=n.new("ShaderNodeObjectInfo"); e=n.new("ShaderNodeEmission"); g=n.new("ShaderNodeNewGeometry"); d=n.new("ShaderNodeVectorMath"); d.operation='DOT_PRODUCT'; d.inputs[1].default_value=Vector((-.2,-.6,.75)).normalized(); L.new(g.outputs["Normal"],d.inputs[0]); r=n.new("ShaderNodeMapRange"); L.new(d.outputs["Value"],r.inputs[0]); r.inputs[1].default_value=-.6; r.inputs[2].default_value=.9; r.inputs[3].default_value=.55; r.inputs[4].default_value=1.12; L.new(oi.outputs["Color"],e.inputs[0]); L.new(r.outputs[0],e.inputs[1]); L.new(e.outputs[0],o.inputs[0]); MAT["fire"]=m; return m
def ramp(cs,v): v=max(0,min(.999,v))*(len(cs)-1); i=int(v); return (*Vector(cs[i]).lerp(Vector(cs[i+1]),v-i),1)
class Flame:          # one body of fire: blocks and pointed tongues that are born hot and bright, swell, redden and end as a little smoke
    def __init__(s,n,seed=1,cols=FR,tongue=.62):
        hot=cols is not STEAM
        r=random.Random(seed); s.c=cols; s.o=[]
        for i in range(n):
            q=[r.random() for _ in range(6)]; tg=q[5]<tongue; s.o.append((ob(mesh(f"shard{i%7}",lambda:shard_me(i%7)),fmat() if hot else "glow") if tg else box(1,(0,0,-9),WHT,fmat() if hot else "glow"),q,tg)); s.o[-1][0].rotation_mode='QUATERNION'
    def set(s,t,rate,a,b,fn,life=1):   # born between a and b; fn(u,q,born) -> point, direction, size
        n=len(s.o)
        for i,(o,q,tg) in enumerate(s.o):
            u=(i/n+rate*t)%1; tb=t-u/rate; on=a<=tb<=b
            if not on: o.scale=(1e-3,)*3; o.hide_render=True; continue
            p,d,z=fn(u,q,tb); d=Vector(d); d=d if d.length>1e-4 else Vector((0,0,1)); o.hide_render=False; k=max(.8*z*min(1,u*7+.25)*(1-seg(u,.5,1)**1.5),1e-3); o.color=ramp(s.c,u*.92+.12*(q[4]-.5))
            if tg: o.location=Vector(p)-d.normalized()*k*.5; o.rotation_quaternion=d.to_track_quat('Z','Y'); o.scale=(k*(.55+.3*q[3]),k*(.55+.3*q[3]),k*(1.7+1.1*q[2]))
            else: o.location=p; o.rotation_quaternion=Euler((q[0]*6+u*3,q[1]*6+u*2,q[2]*6)).to_quaternion(); o.scale=(k*.9,)*3
def lamp(col=(1,.27,.05)): l=bpy.data.lights.new('p','POINT'); l.color=col; l.energy=0; l.shadow_soft_size=.6; l.use_shadow=False; o=bpy.data.objects.new('p',l); C.objects.link(o); return o
def lit(o,p,e): o.location=p; o.data.energy=e*.42
def scorch(m,k):      # clothes and skin go dark with soot
    if not hasattr(m,'c0'): m.c0=[tuple(p.color) for p in m.parts]
    for p,c in zip(m.parts,m.c0): p.color=(*Vector(c[:3]).lerp(Vector((.03,.022,.022)),k),1)
def onbody(fl,t,a,b,pos,k=1):  # flames licking up a body
    fl.set(t,6,a,b,lambda u,q,tb:((pos[0]+cos(q[0]*tau)*(.36-.12*u),pos[1]+sin(q[0]*tau)*(.38-.12*u),pos[2]+.25+1.35*q[1]+.75*u),(0,0,1),.24*k))
def hero2(): y=shoto(); [o.hide_set(False) or setattr(o,"hide_render",True) for o,*_ in y.fr]; return y
def shift(p,v): return (p[0]+v[0],p[1]+v[1],p[2]+v[2])
def E_flame_stream(): # tap: a rolling stream from the left hand. Hold: a wide wave of fire that throws every foe in front back
    ground(); cam((-.6,-13.4,5.0),(-.7,0,1.25)); y=hero2(); B=[(-1.3,-.1),(-2.3,2.0),(-2.5,-2.1)]; fs=[foe() for _ in B]; st=Flame(190,1); wl=Flame(330,2,FR,.8); bn=[Flame(16,10+i) for i in range(3)]; L=lamp(); L2=lamp(); H=Vector((2.75,-.34,1.36))
    def fr(t):
        s=pulse(t,.07,.12,.36,.41); w=pulse(t,.46,.53,.70,.77); ch=pulse(t,.42,.46,.49,.53); y.set((3.4,0,0),180,arm=-28*s-30*w,arm2=90*s+35*ch+100*w,lean=.16*s-.12*ch+.32*w,walk=.32*s+.5*w,spread=.12*w)
        def path(u,q,tb): d=7.2*u**.85; a=q[0]*tau; r=(.05+.95*u)*q[1]**.5; wob=.22*sin(9*u-tau*6*t); return (H.x-d,H.y+.3*u+cos(a)*r+wob*u,H.z-.15*u+sin(a)*r*.9+.5*u*u),(-1,cos(a)*.25,sin(a)*.35+.35*u),.16+.62*u
        st.set(t,7,.12,.38,path)
        def wave(u,q,tb): d=.5+7.0*u**.9; sy=(q[0]-.5)*2; hh=(.5+2.7*min(1,u*2.2))*(1-.3*sy*sy); z=q[1]**.8*hh; return (H.x-d+.9*(q[2]-.5)-.5*q[1]+1.1*sy*sy*u,sy*(.7+3.0*u),.12+z),(-.28+.5*(q[3]-.5),sy*.3+.4*(q[4]-.5),1),.30+.50*min(1,u*1.6)*(1-.35*q[1])
        wl.set(t,4.4,.515,.60,wave); fk=.8+.2*sin(tau*13*t); lit(L,(-.4,-.8,1.6),900*s*fk+0); lit(L2,(-.8,-.6,1.8),2300*w*fk); out2=[("YOU",(3.4,0,2.4))]
        for i,(f,(bx,by)) in enumerate(zip(fs,B)):
            h1=pulse(t,.17,.21,.38,.44) if i==0 else 0; th=out(seg(t,.55+.02*i,.70+.02*i)); bk=ease(seg(t,.86,.995)); X=bx-.35*h1-3.0*th*(1-bk); z=.9*sin(pi*seg(t,.55+.02*i,.68+.02*i)); fl=th*(1-ease(seg(t,.8,.87))); f.set((X,by,z),0,arm=60*h1+80*fl+18*sin(tau*4*t)*(1-th),arm2=75*h1+95*fl-18*sin(tau*4*t)*(1-th),lean=-.22*h1-.2*fl,fall=.62*fl,walk=.12+.35*fl+.35*sin(tau*4*t)*pulse(t,.87,.9,.96,.995),spread=.3*fl); scorch(f,(.55*seg(t,.2,.36) if i==0 else 0)*(1-th)+.8*th*(1-ease(seg(t,.86,.97)))); onbody(bn[i],t,(.22 if i==0 else .57),.82,(X,by,z),1); out2.append(("BURNING" if (i==0 and .22<t<.5) or .58<t<.86 else "FOE",(X,by,z+2.35))) if i==0 or t<.55 or t>.88 else None
        return out2
    return fr
def E_flame_jet():    # jets from the left elbow and heel: a dash past a foe, a launch over a wall, a glide down the other side
    ground(); cam((-.3,-17.2,5.2),(-.3,0,2.8)); y=hero2(); f=foe(); j=Flame(110,3,WHOT); j2=Flame(110,4,WHOT); bn=Flame(16,12); L=lamp(); d0=Dust(18,2,.14); d1=Dust(14,3,.14); r=random.Random(5)
    for yy in range(-2,3):
        for z in range(4 if yy in(-2,0,2) else 3): k=STONE[r.randrange(3)]; box(1,(-2.9,yy,z+.5),k)
    def pos(t):
        x=9.2-2.6*seg(t,0,.12)-7.0*ease(seg(t,.13,.32))-.5*seg(t,.32,.40); z=0; up=seg(t,.38,.56); gl=seg(t,.56,.93)
        x-=2.3*up+5.6*gl; z=5.1*sin(up*pi/2)-(4.75*gl**1.25+.0); return Vector((x,-.9,max(0,z)))
    def pit(t): return .5*pulse(t,.11,.15,.28,.36)+.12*pulse(t,.38,.42,.52,.6)+.62*pulse(t,.56,.66,.84,.93)
    def fr(t):
        p=pos(t); a=pit(t); run=1-seg(t,.1,.13); g=pulse(t,.56,.64,.86,.93); up=pulse(t,.36,.42,.52,.6); y.set(p,180,arm=35*sin(tau*8*t)*run-20*(1-run)-35*g,arm2=-35*sin(tau*8*t)*run-(38*(1-run))-10*g+15*up,walk=.6*sin(tau*8*t)*run+.35*(1-run),spread=.25*(1-run)+.75*g,head=-a*.7); y.r.rotation_euler=(0,a,pi)
        def jet(off,dash):
            def fn(u,q,tb):
                P=pos(tb); b=pit(tb); dn=pulse(tb,.36,.41,.53,.6)+.55*pulse(tb,.56,.62,.88,.93); bkw=pulse(tb,.1,.14,.3,.36)+.6*pulse(tb,.56,.62,.88,.93); dr=Vector((bkw,0,-dn+.05)); dr=dr.normalized() if dr.length>.1 else Vector((0,0,-1)); o=Vector((off[0]*cos(b)+-off[2]*sin(b)+0,off[1],off[2]*cos(b)+off[0]*sin(b))); ln=(2.4 if dn<.9 else 3.0)*u; w=Vector((sin(q[0]*tau),cos(q[0]*tau),sin(q[1]*tau)))*.42*u*q[2]; e=P+o+dr*ln+w; e.z=max(.12,e.z+.25*u); return e,dr,.17+.30*u*(1-.3*u)
            return fn
        j.set(t,12,.115,.88,jet((.42,-.42,1.02),1)); j2.set(t,12,.115,.88,jet((.30,-.12,.10),1)); on=pulse(t,.11,.14,.84,.9); lit(L,(p.x+.8,p.y-.8,p.z+.5),420*on*(.8+.2*sin(tau*11*t))); d0.set((6.6,-.9,0),seg(t,.12,.26),1.4,.6); d1.set((-.9,-.9,0),seg(t,.38,.52),1.7,.8)
        h=pulse(t,.215,.24,.42,.6); f.set((2.7+.35*h,.45,.18*sin(pi*seg(t,.215,.3))),0+140*h,arm=70*h,arm2=85*h,lean=-.2*h,walk=.15); scorch(f,.6*pulse(t,.22,.3,.7,.9)); onbody(bn,t,.23,.56,(2.7+.35*h,.45,0)); return [("YOU",p+Vector((-.2*a,0,2.3-.2*a))),("BURNING" if .24<t<.66 else "FOE",(2.7+.35*h,.45,2.4))]
    return fr
def E_jet_kindling(): # the left fist goes from orange to white while the heat is pulled in, then one step, one punch, fire out of the elbow and through the foe
    ground(); cam((-.2,-11.9,3.9),(-.35,0,1.45)); y=hero2(); f=foe(); P0=P; gl=box((5*P,5*P,4.6*P),(0,0,-9.9*P),WHT,fmat(),y.ar[1]); cf=[box((5.1*P,5.1*P,.8*P),(0,0,(-6.4-1.5*i)*P),WHT,fmat(),y.ar[1]) for i in range(2)]; inn=Bits(34,(1,.5,.1,1),.085,3); lick=Flame(40,5,WHOT); el=Flame(110,6,WHOT); boom=Flame(190,7,WHOT,.6); bn=Flame(18,13); L=lamp(); L2=lamp((1,.35,.08)); d0=Dust(18,4,.12); sm=Flame(34,8,((.10,.08,.08),(.09,.07,.075),(.07,.06,.065),(.05,.045,.05),(.04,.036,.04)),.0); hitp=Vector((-.95,-.25,1.38))
    def px(t): return 2.5-1.95*ease(seg(t,.43,.485))+1.95*ease(seg(t,.82,.96))
    def fr(t):
        c=ease(seg(t,.05,.38)); off=1-ease(seg(t,.56,.76)); hot=c*off; go=seg(t,.43,.485); pn=pulse(t,.445,.485,.64,.8); wu=pulse(t,.06,.2,.42,.46); sh=.02*sin(tau*26*t)*pulse(t,.25,.36,.42,.45); X=px(t); y.set((X+sh,0,.22*sin(pi*go)),180,arm=35*wu-38*pn,arm2=-52*wu+94*pn,lean=-.10*wu+.38*pn,walk=.32*wu+.55*pn,spread=.1,head=.05*wu); col=ramp(((.78,.52,.36),(1,.34,.03),(1,.62,.12),(1,.95,.7),(1,1,.95)),hot); gl.color=col; k=1+.10*hot*(1+.4*sin(tau*12*t)); gl.scale=(5*P*k*(1 if hot>.03 else .01),5*P*k*(1 if hot>.03 else .01),4.6*P*k*(1 if hot>.03 else .01)); [setattr(o,"color",ramp(((.34,.37,.43),(.5,.2,.1),(1,.4,.05),(1,.75,.3),(1,.9,.6)),hot-.1*i)) for i,o in enumerate(cf)]
        h=y.hand(1); h=Vector(h)
        def ins(q): u=(q[2]+5*t)%1; a=q[0]*tau; e=(q[1]-.5)*2.4; d=(1-u)*1.5+.15; return (h.x+cos(a)*cos(e)*d,h.y+sin(a)*cos(e)*d,max(.1,h.z+sin(e)*d)),sin(pi*u)*pulse(t,.05,.12,.36,.42)
        inn.set(ins); lick.set(t,8,.08,.44,lambda u,q,tb:((h.x+cos(q[0]*tau)*.17,h.y+sin(q[0]*tau)*.17,h.z-.05+.55*u),(0.1,0,1),(.10+.12*c)))
        E=Vector((X+.42,-.42,1.3)); el.set(t,12,.44,.60,lambda u,q,tb:((px(tb)+.35+3.0*u**.8,-.4+cos(q[0]*tau)*.6*u*q[1],1.33+sin(q[0]*tau)*.55*u*q[1]+.25*u),(1,cos(q[0]*tau)*.2,sin(q[0]*tau)*.3),.17+.42*u))
        def bm(u,q,tb): a=q[0]*tau; r=q[1]**.5*(.25+1.25*u); return (hitp.x+.25-4.2*u**.62*(.45+.55*q[2]),hitp.y+cos(a)*r,max(.15,hitp.z+sin(a)*r+.4*u*u)),(-1,cos(a)*.7,sin(a)*.7),.26+.62*u
        boom.set(t,8,.482,.56,bm); sm.set(t,4,.52,.62,lambda u,q,tb:((-1.2-2.6*q[0],-.3+(q[1]-.5)*1.6,1.0+q[2]*.9+1.6*u),(0,0,1),.3+.3*u)); fl=pulse(t,.478,.487,.5,.6); lit(L,(h.x,h.y-.5,h.z+.2),160*hot); lit(L2,(-1.3,-1.2,1.7),1500*fl)
        th=out(seg(t,.485,.62)); bk=ease(seg(t,.84,.99)); fx=-1.0-3.0*th*(1-bk); z=1.0*sin(pi*seg(t,.485,.63)); lay=th*(1-ease(seg(t,.78,.86))); f.set((fx,0,z),0,arm=45*(1-th)*pulse(t,.02,.1,.46,.48)+100*lay,arm2=60*(1-th)*pulse(t,.02,.1,.46,.48)+80*lay,fall=.8*lay,lean=-.15*lay,walk=.1+.3*lay+.4*sin(tau*4*t)*pulse(t,.86,.88,.95,.99),spread=.35*lay); scorch(f,.8*th*(1-bk)); onbody(bn,t,.5,.78,(fx+.3*lay,0,z-.1)); d0.set((X+.2,0,0),seg(t,.46,.6),1.2,.5)
        return [("WHITE-HOT" if .32<t<.46 else "YOU",(X,0,2.4)),("BURNING" if .52<t<.86 else "FOE",(fx-.3*lay,0,z+2.4-.6*lay))]
    return fr
def E_warmth():       # a friend is stuck in ice; warm air rolls out from his left hand, the ice melts from the top, drips and steams, and the friend is free
    ground(); cam((-.2,-10.6,4.2),(-.1,0,1.15)); y=hero2(); a=ally(); r=random.Random(6); FX=-1.7; fl=Flame(46,3,FR,.8); ripple=Flame(210,4,FR[:5],.9); st=Flame(30,5,STEAM,0); L=lamp((1,.32,.08))
    blk=cube_ice(1,(.19,.54,.90,1),"clear"); SH=[(shard((ICE,ICL,ICD)[i%3],i,"clear" if i%2 or i>9 else "ice"),(FX+cos(tau*i/10+.2)*.5,sin(tau*i/10+.2)*.52,.0 if i<10 else .7),(cos(tau*i/10+.2)*.45,sin(tau*i/10+.2)*.45,1),r.uniform(.7,1.2),.42) for i in range(20) if i<10 or sin(tau*i/10+.2)>-.3]
    PT=[(shard((ICE,ICL,ICD)[i%3],i),(x,yy,0),(r.uniform(-.4,.4),r.uniform(-.4,.4),1),r.uniform(.3,.6)) for i,(x,yy) in enumerate(((.3,1.4),(.0,1.7),(-.3,1.3),(2.6,1.9),(2.9,1.6),(-3.6,-1.0),(-3.9,-.7),(-3.4,-.6),(.5,-1.7),(.2,-1.9),(-3.2,1.9),(-3.5,2.1)))]; drip=Bits(26,(.35,.72,1,1),.075,8); snow=[Dust(10,70+i,.1) for i in range(2)]
    def fr(t):
        k=pulse(t,.10,.2,.72,.82); refr=ease(seg(t,.90,.985)); m=ease(seg(t,.24,.60)); ice=max(1-m,refr); y.set((1.7,0,0),180,arm=10*k,arm2=82*k,lean=.10*k,walk=.2*k,spread=.08); h=Vector(y.hand(1)); br=.5+.5*sin(tau*4*t)
        fl.set(t,7,.12,.76,lambda u,q,tb:((h.x-.08+cos(q[0]*tau)*.2*(1-u*.6),h.y+sin(q[0]*tau)*.2*(1-u*.6),h.z+.05+.95*u),(0,0,1),.27*(1-.35*u))); lit(L,(h.x-.4,h.y-.4,h.z+.5),620*k*(.85+.15*br))
        def rp(u,q,tb): an=q[0]*tau; d=.6+5.0*u; hh=.42*sin(pi*min(1,u*1.3))*(.6+.4*sin(tau*6*t+q[2]*6)); return (1.3+cos(an)*d,sin(an)*d*.8,.10+hh*(.4+q[1])),(cos(an)*.25,sin(an)*.25,1),(.24*(1-.35*u) if (tb*9)%1<.45 else 1e-3)
        ripple.set(t,3,.16,.68,rp); H=2.12*ice; blk.location=(FX,0,H/2); blk.scale=(max((1.12+.12*m)*(1 if ice>.02 else 0),1e-3),max((1.0+.1*m)*(1 if ice>.02 else 0),1e-3),max(H,1e-3))
        for i,(o,p,d,hh,w) in enumerate(SH): kk=(1-ease(seg(t,.22+(.12 if i<10 else 0)+.004*i,.42+(.2 if i<10 else 0)+.004*i))); kk=max(kk,out(refr)); grow(o,p,d,hh*kk,w*(.6+.4*kk),kk)
        for o,p,d,hh in PT: dd=math.hypot(p[0]-1,p[1]); kk=1-ease(seg(t,.2+.055*dd,.3+.055*dd)); grow(o,p,d,hh,.3,max(kk,out(refr)))
        wet=pulse(t,.26,.32,.56,.64); drip.set(lambda q:((FX+(q[0]-.5)*1.2,-.5+(q[1]-.5)*.2,max(.05,H*(1-((q[2]+5*t)%1)**2))),wet*(.6+q[3]*.6))); st.set(t,4,.26,.66,lambda u,q,tb:((FX+(q[0]-.5)*1.3+.25*sin(4*u+q[2]*6),(q[1]-.5)*1.0,.3+1.9*(1-m)*q[2]+1.9*u),(0,0,1),.16+.16*u))
        hp=.55*abs(sin(tau*4.0*(t-.64)))*pulse(t,.64,.66,.82,.87); free=ease(seg(t,.5,.6))*(1-refr); a.set((FX,0,hp),0,arm=62*(1-free)+(140+25*sin(tau*8*t))*pulse(t,.63,.67,.8,.87)*free,arm2=30*(1-free)+(140-25*sin(tau*8*t))*pulse(t,.63,.67,.8,.87)*free,lean=-.08*(1-free),walk=.1); c=.55*max(1-ease(seg(t,.38,.6)),refr)
        if not hasattr(a,'c0'): a.c0=[tuple(p.color) for p in a.parts]
        for p,c0 in zip(a.parts,a.c0): p.color=(*Vector(c0[:3]).lerp(Vector((.35,.62,.9)),c),1)
        return [("YOU",(1.7,0,2.4)),("FROZEN FRIEND" if t<.56 or t>.95 else "FREE",(FX,0,2.45+hp))]
    return fr
def E_hell_spider():  # five white-hot threads from the fingertips sweep sideways through a stone wall; it comes apart in clean slices, and the foe behind is hit
    ground(); cam((.9,-11.2,4.3),(-.7,0,1.35)); y=hero2(); f=foe(); r=random.Random(8); WX=-1.3; zs=[0,.5,1.0,1.55,2.1,2.7,3.3]; SL=[]; hs=[]
    for i in range(6):
        e=bpy.data.objects.new("s",None); C.objects.link(e); h=zs[i+1]-zs[i]
        for j in range(4): box((1.0,1.0,h*.995),(0,j-1.5,0),STONE[(i//2*3+j+r.randrange(2))%3],"solid",e)
        g=box((1.02,4.02,.05),(0,0,-h/2+.02),WHT,fmat(),e); SL.append((e,h)); hs.append(g)
    N=5; bw=[box((1,1,1),(0,0,-9),(1,.93,.55,1),fmat()) for _ in range(N)]; bo=[box((1,1,1),(0,0,-9),(1,.22,.005,1),fmat()) for _ in range(N)]; tip=[box(.09,(0,0,-9),(1,.7,.15,1),fmat()) for _ in range(N)]; sp=Flame(90,4,WHOT,.2); em=Bits(34,(1,.55,.12,1),.07,5); bn=Flame(18,14); L=lamp(); ds=[Dust(18,30+i,.16,(.55,.55,.58,1)) for i in range(2)]
    def fr(t):
        k=pulse(t,.12,.16,.52,.57); sw=-1+2*ease(seg(t,.2,.5)); aim_=pulse(t,.05,.12,.56,.68); y.set((3.0,0,0),180,arm=-25*aim_,arm2=92*aim_,lean=.12*aim_,walk=.4*aim_,spread=-.0); y.ar[1].rotation_euler.x+=-.30*sw*aim_; h=Vector(y.hand(1)); rebuild=ease(seg(t,.90,.985))
        for i in range(N):
            a=h+Vector((-.10,(i-2)*.055,(i-2)*.055)); yy=sw*2.3; z=zs[i+1]; w=Vector((WX,yy,z)); d=(w-a); e=a+d*1.0; far=a+d*(1+.62*(1 if abs(yy)>2 or t>.26 else 1)); far.z=max(.05,far.z) ; q=ease(seg(t,.12+.008*i,.17+.008*i)); en=a.lerp(far,q); j=.012*sin(tau*30*t+i*2)
            link(bw[i],a,en,.034*k*(1+.2*sin(tau*17*t+i))); link(bo[i],a+Vector((0,.03,-.028+j)),en+Vector((0,.03,-.028+j)),.05*k); bw[i].hide_render=bo[i].hide_render=k<.02; tip[i].location=a; tip[i].scale=(max(.10*aim_,1e-3),)*3
        cut=lambda y0:seg(sw,y0-.1,y0+.1)
        sp.set(t,9,.19,.50,lambda u,q,tb:((WX+.55+1.1*u*q[1],(-1+2*ease(seg(tb,.2,.5)))*2.0+(q[0]-.5)*.5,max(.05,zs[1+int(q[2]*4.99)]+(q[3]-.3)*.8*u-1.3*u*u)),(1,0,.4),.10+.08*u)); lit(L,(WX+1.1,sw*2-.6,1.7),520*k)
        for i,((e,h_),g) in enumerate(zip(SL,hs)):
            s=seg(t,.50+.012*(6-i),.80+.012*(6-i)); dr=(1 if i%2 else -1); sl=ease(min(1,s*2.2)); fallk=s; base=(zs[i]+zs[i+1])/2; X=WX; Z=base; ry=0
            if i>0: X=WX-dr*(.30*sl)-(.4+.27*i)*max(0,fallk-.35)*1.5*(1 if i%2 else -.0)+(1.0+.2*i)*max(0,fallk-.35)*1.3*(0 if i%2 else 1); Z=max(h_/2+.02+(.45 if i in(1,2) else 0)*1,base-9*max(0,fallk-.35)**2*(1 if i>1 else .3)); ry=(-1 if i%2 else 1)*.25*seg(s,.35,.8)*(1 if i>2 else .3)*(1-seg(s,.8,1)*.6)
            v=1-ease(seg(t,.84,.90)); nb=out(rebuild)
            if rebuild>0: X,Z,ry=WX,base,0; v=nb
            e.location=(X,0,Z); e.rotation_euler=(0,ry,0); e.scale=(1,1,1) if v>.999 else (max(v,1e-3),)*3; hot=pulse(t,.24,.5,.58,.82); g.color=ramp(((.05,.04,.04),(.6,.08,.01),(1,.3,.03),(1,.7,.2),(1,.95,.6)),hot); g.hide_render=(i==0 or hot<.05 or t>.86)
        em.set(lambda q:((WX+(q[0]-.5)*2.2,(q[1]-.5)*4,.3+2.6*q[2]+1.2*((q[3]+2*t)%1)),pulse(t,.35,.48,.66,.8)*sin(pi*((q[3]+2*t)%1)))); ds[0].set((WX+.7,-.8,0),seg(t,.66,.86),2.2,.6); ds[1].set((WX-.9,.6,0),seg(t,.68,.88),2.0,.6)
        hh=pulse(t,.36,.40,.72,.86); f.set((-4.3-.5*hh,0,.0),0,arm=20+75*hh,arm2=20+60*hh,lean=-.28*hh,walk=.1+.25*hh); scorch(f,.55*pulse(t,.36,.45,.8,.94)); onbody(bn,t,.38,.70,(-4.3-.5*hh,0,0),.8); return [("YOU",(3.0,0,2.4)),("BURNING" if .38<t<.8 else "FOE",(-4.3-.5*hh,0,2.4))]
    return fr
# ---------------------------------------------------------------- both sides, and Phosphor
COLD=((.80,1,.97),(.16,.95,.90),(.015,.66,.70),(.006,.30,.46),(.004,.09,.20),(.01,.02,.05)); PURE=((1,1,1),(1,1,.96),(.92,.98,1),(.7,.88,1),(.4,.6,.85))
def thin():           # a very clear ice skin, only its edges and facets catch light
    if "thin" in MAT: return MAT["thin"]
    m=imat("clear").copy(); MAT["thin"]=m
    for n in m.node_tree.nodes:
        if n.type=='MATH' and n.operation=='MULTIPLY_ADD': n.inputs[1].default_value=.62; n.inputs[2].default_value=.07
    return m
class Phos:           # the X: four arms of real flame out of the heart, over the shoulders and round the waist; cold on his right, hot on his left; it beats
    def __init__(s,y,seed=40):
        s.y=y; s.f=[Flame(46,seed+i,COLD if i<2 else FR,.85) for i in range(4)]; s.c=box(.2,(0,0,-9),WHT,fmat()); s.hr=[Flame(14,seed+5+i,COLD if i==0 else FR,1) for i in range(2)]; s.l=[lamp((.05,.75,.8)),lamp((1,.3,.05))]; s.sp=[Bits(12,(.25,1,.95,1),.06,seed+8),Bits(12,(1,.5,.05,1),.06,seed+9)]
    @staticmethod
    def beat(t,n=4): u=(t*n)%1; return max(1-seg(u,0,.22),.75*(1-seg(u,.26,.55)) if u>.26 else 0)
    def set(s,t,a,b,k=1,n=4):
        bpy.context.view_layer.update(); m=s.y.bd.matrix_world.copy(); h=s.y.h.matrix_world.copy(); bt=s.beat(t,n); g=(.82+.34*bt)*k; up=(m.to_3x3()@Vector((0,0,1)))
        for i,f in enumerate(s.f):
            sy=-1 if i<2 else 1; sz=1 if i%2==0 else -1
            def fn(u,q,tb,sy=sy,sz=sz):
                d=(.06+1.02*u)*g; w=(q[0]-.5)*.17*(1-.5*u); v=.05*sin(tau*(3*t-u)+q[1]*3); p=Vector((.20-.10*u*u+.10*(q[2]-.5),sy*(d*.74+sz*w),.42+sz*d*.66+sy*0-w*1.0+v*u)); return m@p,(m.to_3x3()@Vector((0,sy*.75,sz*.62)))+Vector((0,0,.30)),(.27-.12*u)*(.7+.4*g)
            f.set(t,8,a,b,fn)
        bs=(.17+.13*bt)*k; s.c.location=m@Vector((.24,0,.42)); s.c.rotation_mode='QUATERNION'; s.c.rotation_quaternion=(m.to_3x3().to_4x4()@Matrix.Rotation(pi/4,4,'X')).to_quaternion(); s.c.scale=(max(.12*k,1e-3),max(bs,1e-3),max(bs,1e-3)); s.c.color=(1,1,.94,1); s.c.hide_render=k<.03
        for i,f in enumerate(s.hr): f.set(t,8,a,b,lambda u,q,tb,i=i:(h@Vector((-.12+(q[0]-.5)*.36,(-1 if i==0 else 1)*(.03+.20*q[1]),.42))+up*(.42*u)+Vector((0,0,.05*u)),(0,0,1),.17*(1-.3*u)))
        for i,o in enumerate(s.l): lit(o,m@Vector((.75,(-1 if i==0 else 1)*.75,.5)),130*k*(.6+.6*bt))
        for i,b_ in enumerate(s.sp): b_.set(lambda q,i=i:(m@Vector((.25+.4*q[0],(-1 if i==0 else 1)*(.25+.8*q[1]),-.3+1.9*((q[2]+3*t)%1))),sin(pi*((q[2]+3*t)%1))*k))
def cools(m,k):       # a frozen, frosted body
    if not hasattr(m,'c0'): m.c0=[tuple(p.color) for p in m.parts]
    for p,c in zip(m.parts,m.c0): p.color=(*Vector(c[:3]).lerp(Vector((.38,.66,.92)),k),1)
def E_heatwave():     # cold in one hand, fire in the other; he claps them together and the air bursts: white flash, ice first, then fire, then a ring of steam
    ground(); cam((1.0,-14.8,4.7),(1.05,0,1.5)); y=shoto(); B=[(1.0,.1),(2.1,1.9),(2.3,-1.7)]; fs=[foe() for _ in B]; cold=Flame(56,31,COLD,.35); hot_=Flame(56,32,FR,.8); fl=Flame(60,33,PURE,.2); ic=Flame(150,34,COLD,.75); fi=Flame(190,35,WHOT,.75); st=Flame(170,36,STEAM,0); ch=Chunks(30,37,.36); L=lamp((.7,.8,1)); L2=lamp(); bn=[Flame(12,20+i) for i in range(3)]; O=Vector((-1.35,-.25,1.3))
    def fr(t):
        k=pulse(t,.05,.12,.33,.36); c=ease(seg(t,.24,.33)); hold=pulse(t,.05,.12,.62,.74); push=pulse(t,.33,.36,.58,.72); rec=-.35*pulse(t,.34,.39,.55,.72); y.set((-2.2+rec,0,0),-22,arm=78*hold,arm2=78*hold,lean=-.08*k+.22*push,walk=.42*hold); sp=.75*(1-c)*k; y.ar[0].rotation_euler.x=-sp+.32*c*hold; y.ar[1].rotation_euler.x=sp-.32*c*hold; frost(y,k*.9+.2)
        a=Vector(y.hand(0)); b=Vector(y.hand(1)); cold.set(t,8,.06,.33,lambda u,q,tb:(a+Vector((cos(q[0]*tau),sin(q[0]*tau),(q[1]-.4)))*(.16+.42*u)+Vector((.1,0,.12*u)),(cos(q[0]*tau),sin(q[0]*tau),.4),.20*(.6+.5*seg(tb,.06,.3)))); hot_.set(t,8,.06,.33,lambda u,q,tb:(b+Vector((cos(q[0]*tau)*.2*(1-u),sin(q[0]*tau)*.2*(1-u),.75*u)),(0,0,1),.27*(.6+.5*seg(tb,.06,.3))))
        fl.set(t,9,.335,.365,lambda u,q,tb:(O+Vector(((.2+2.2*q[2])*u**.5,cos(q[0]*tau)*1.7*u**.5*q[1],sin(q[0]*tau)*1.4*u**.5*q[1])),(1,cos(q[0]*tau),sin(q[0]*tau)),.75))
        def cone(r0,r1,ln,z0): 
            def fn(u,q,tb): v=u**.55; a_=q[0]*tau; r=q[1]**.5*(r0+r1*v); return (O.x+.2+ln*v*(.35+.65*q[2]),O.y+.2+cos(a_)*r,max(.12,O.z+z0*u+sin(a_)*r*.8)),(1,cos(a_)*.6,sin(a_)*.6+.2),.30+.55*u
            return fn
        ic.set(t,6,.34,.39,cone(.2,2.2,5.6,.2)); fi.set(t,5,.385,.46,cone(.2,2.4,5.0,.7)); ch.set((.9,0,.7),seg(t,.345,.72),(1.4,1.6,1.4),6.5,7)
        def ring(u,q,tb): an=q[0]*tau; d=.8+3.6*(1-(1-u)**2.2); return (2.1+cos(an)*d*.92,sin(an)*d*.85,.3+.75*q[1]+.9*u+.12*sin(an*5+u*4)),(0,0,1),.34+.30*u
        st.set(t,2.3,.40,.47,ring); lit(L,(O.x+.8,-1.4,2),2600*pulse(t,.335,.345,.355,.42)); lit(L2,(1.2,-1.6,1.8),1300*pulse(t,.39,.42,.48,.6)); out2=[("YOU",(-2.2+rec,0,2.45))]
        for i,(f,(bx,by)) in enumerate(zip(fs,B)):
            th=out(seg(t,.355+.012*i,.55+.012*i)); bk=ease(seg(t,.85,.995)); lay=th*(1-ease(seg(t,.78,.86))); X=bx+2.7*th*(1-bk); Y=by*(1+.45*th*(1-bk)); z=1.5*sin(pi*seg(t,.355+.012*i,.56+.012*i)); f.set((X,Y,z),180,arm=20+75*lay+15*sin(tau*3*t)*(1-th),arm2=20+95*lay-15*sin(tau*3*t)*(1-th),fall=.85*lay,walk=.1+.35*lay+.4*sin(tau*4*t)*pulse(t,.87,.89,.95,.99),spread=.35*lay); scorch(f,.75*th*(1-bk)); onbody(bn[i],t,.42,.72,(X-.3*lay,Y,z),.9); out2.append(("FOE",(X,Y,z+2.4-.5*lay)))
        return out2
    return fr
def E_phosphor():     # the heart beats once, twice; the X tears open. A fire blast and an ice blast hit him from both sides and do nothing
    ground(); cam((.0,-7.6,2.55),(0,0,1.18)); y=shoto(); ph=Phos(y); f1=Flame(120,51,FR); f2=[(shard((ICE,ICL,ICD)[i%3],i),random.Random(i).random(),random.Random(i+50).random(),random.Random(i+90).random()) for i in range(26)]; burst0=Flame(90,53,PURE,.6); ringc=Flame(70,54,COLD,.8); ringh=Flame(70,55,FR,.8); ch=[Dust(10,60+i,.09) for i in range(3)]
    def fr(t):
        pre=max(pulse(t,.05,.065,.07,.10),pulse(t,.125,.14,.145,.18)); k=max(.8*pre,ease(seg(t,.19,.225)))*(1-ease(seg(t,.92,.975))); on=pulse(t,.19,.225,.90,.97); bt=Phos.beat(t,8 if t<.0 else 6)*on; crouch=pulse(t,.02,.08,.16,.19); rise=.10*pulse(t,.2,.27,.84,.95); br=.02*sin(tau*6*t); y.set((0,0,rise+.0),-90,arm=8+22*crouch-10*on,arm2=8+22*crouch-10*on,spread=.10+.42*on+.03*bt,lean=.30*crouch-.08*on+br*.4,head=.22*crouch-.06*on,walk=0); y.lg[0].rotation_euler.x=-.13*on; y.lg[1].rotation_euler.x=.13*on; frost(y,.5*on)
        ph.set(t,.03,.90,k,6); m=y.bd.matrix_world; c=m@Vector((.2,0,.42)); burst0.set(t,9,.195,.225,lambda u,q,tb:(c+Vector(((q[0]-.5)*2.6,-.3*q[1],(q[2]-.5)*2.6))*u**.6,((q[0]-.5),-.2,(q[2]-.5)),.42))
        for fl,s in((ringc,-1),(ringh,1)): fl.set(t,5,.20,.27,lambda u,q,tb,s=s:((s*(.35+2.9*u)*abs(cos((q[0]-.5)*pi)),-(.35+1.6*u)*sin((q[0]-.5)*pi),.18+.38*q[1]*(1-u)),(s*.3,-.1,1),.34*(1-.4*u)))
        def strm(u,q,tb): x=3.9-3.45*min(1,u/.62); v=max(0,u-.62)/.38; a=q[0]*tau; r=.10+.30*min(1,u/.62)*q[1]; return (x+v*1.0*q[2],cos(a)*r-.9*v*(1 if q[3]>.4 else -1),1.25+sin(a)*r+v*1.5*(q[4]-.3)),(-1+2*v,-.5*v,.25+.8*v*(q[4]-.2)),.20+.30*u
        f1.set(t,5,.44,.66,strm)
        for o,q0,q1,q2 in f2:
            u=(q0+5*t)%1; tb=t-u/5; go=.44<tb<.66; o.hide_render=not go
            if go: v=max(0,u-.6)/.4; x=-3.9+3.35*min(1,u/.6); grow(o,(x-v*1.3*q2,(q1-.5)*.5-1.1*v*(q2-.1),1.2+(q2-.5)*.7+1.5*v*(q1-.35)-1.3*v*v),(1-1.6*v,-.3*v,.1+.6*v*(q1-.5)),.50*(1-.75*v),.20*(1-.7*v),1)
        for i,d in enumerate(ch): d.set((-.45,-.1,1.15),(t*6+i/3)%1 if .52<t<.76 else 0,.9,.4)
        return [("PHOSPHOR" if .23<t<.92 else "YOU",(0,0,2.62+rise))]+([("FIRE SKILLS -60%",(2.35,0,1.95)),("ICE SKILLS -40%",(-2.35,0,1.95))] if .5<t<.8 else [])
    return fr
def E_pale_blade():   # cold fire freezes together into one rough blade, as long as a house is wide; one swing, everything in front is gone
    ground(); cam((1.1,-15.6,7.3),(1.1,-.1,1.05)); y=shoto(); ph=Phos(y); bl=bpy.data.objects.new("bl",None); C.objects.link(bl); bl.rotation_mode='XYZ'; r=random.Random(21); N_=30; IS=[]
    for i in range(N_): u=(i+.5)/N_; IS.append((shard((ICE,ICL,ICD,ICL)[i%4],i),(.55+4.5*u,-.04-.22*sin(pi*min(1,u*1.25))*(i%2),(r.random()-.5)*.26),(1,-.42*r.uniform(.3,1.3)*(1 if i%2 else .5),r.uniform(-.28,.28)),r.uniform(.8,1.45)*(1.1-.35*u),.56*(1-.45*u),u)); IS[-1][0].parent=bl
    seam=box((1,1,1),(0,0,0),(1,1,.95,1),fmat(),bl); hf=Flame(170,61,FR,.9); tr1=Flame(150,62,COLD,.8); tr2=Flame(150,63,FR,.8); gc=Flame(60,64,COLD,.6); gh=Flame(60,65,FR,.6); B=[(1.4,2.5),(2.9,.6),(2.2,-1.7)]; HT=[.475,.505,.535]; fs=[foe() for _ in B]; ch=Chunks(26,66,.42); L=lamp((1,.6,.35)); bn=[Flame(12,70+i,COLD if i%2 else FR) for i in range(3)]; O=Vector((-1.7,0,1.25))
    ang=lambda t:1.45-2.95*ease(seg(t,.445,.56))-.12*seg(t,.56,.70)
    def fr(t):
        gt=pulse(t,.08,.14,.24,.29); form=out(seg(t,.27,.40)); fd=1-ease(seg(t,.70,.76)); sw=seg(t,.445,.56); a=ang(t); act=pulse(t,.1,.2,.72,.82); fc=math.degrees(a)*.55 if t>.27 else 0; fc*=ease(seg(t,.27,.38))*(1-ease(seg(t,.72,.84))); y.set((O.x-.25,0,0),fc-12*(1-act),arm=60*gt+92*pulse(t,.25,.31,.70,.78),arm2=60*gt+92*pulse(t,.25,.31,.70,.78),lean=.12*act+.16*pulse(t,.46,.5,.62,.72),walk=.48*act); w=.5*gt-.38*pulse(t,.25,.31,.7,.78); y.ar[0].rotation_euler.x=-w; y.ar[1].rotation_euler.x=w; ph.set(t,.0-.2,1.2,.62*(1-.0),6)
        h=(Vector(y.hand(0))+Vector(y.hand(1)))/2; a0=Vector(y.hand(0)); b0=Vector(y.hand(1)); gc.set(t,8,.09,.27,lambda u,q,tb:(a0+Vector((cos(q[0]*tau),sin(q[0]*tau),q[1]-.3))*(.5*(1-u)+.08),(cos(q[0]*tau),sin(q[0]*tau),.5),.20+.10*u)); gh.set(t,8,.09,.27,lambda u,q,tb:(b0+Vector((cos(q[0]*tau),sin(q[0]*tau),q[1]-.3))*(.5*(1-u)+.08),(cos(q[0]*tau),sin(q[0]*tau),.8),.20+.10*u))
        bl.location=(h.x-.1,h.y,h.z+.05); tilt=.42*(1-ease(seg(t,.43,.50)))*form; bl.rotation_euler=(0,-tilt-.02,a); K=form*fd; seam.location=(.35+2.5*K,.02,0); seam.scale=(max(5.0*K,1e-3),max(.09*K,1e-3),max(.12*K,1e-3)); seam.hide_render=K<.02
        for o,p,d,hh,wd,u in IS: kk=out(seg(form,u*.7,u*.7+.3))*(0 if t>.70 else 1); grow(o,p,d,hh,wd,kk)
        bpy.context.view_layer.update(); M=bl.matrix_world.copy(); R3=M.to_3x3(); hf.set(t,9,.29,.70,lambda u,q,tb:(M@Vector(((.5+4.7*q[0])*form,.10+.10*q[1]+.62*u,(q[2]-.5)*.42)),R3@Vector((.8,1,0))+Vector((0,0,.35)),.44*(1-.35*q[0])*(1-.3*u)))
        def trail(R0,R1):
            def fn(u,q,tb): A=ang(tb)+.10*q[2]; Rr=R0+(R1-R0)*q[0]; return (O.x+.35+cos(A)*Rr,O.y+sin(A)*Rr,1.25+(q[1]-.5)*.42+.55*u),(-sin(A)*-1.0,-cos(A),.5),.44*(1-.35*u)
            return fn
        tr1.set(t,5,.45,.565,trail(3.4,5.3)); tr2.set(t,5,.45,.565,trail(1.5,3.5)); ch.set(tuple(M@Vector((3,0,-.4))),seg(t,.70,.97),(4.2,1.4,.5),2.6); lit(L,M@Vector((3,-.5,.9)),420*K); L_=[("YOU",(O.x-.25,0,2.5))]
        for i,(f,(bx,by),ht) in enumerate(zip(fs,B,HT)):
            th=out(seg(t,ht,ht+.17)); bk=ease(seg(t,.86,.995)); lay=th*(1-ease(seg(t,.80,.87))); d=Vector((bx-O.x,by-O.y-1.6,0)).normalized(); X=bx+d.x*2.5*th*(1-bk); Y=by+d.y*2.2*th*(1-bk); z=1.35*sin(pi*seg(t,ht,ht+.18)); f.set((X,Y,z),180,arm=30+70*lay,arm2=22+90*lay,fall=.85*lay,walk=.1+.3*lay+.4*sin(tau*4*t)*pulse(t,.88,.9,.95,.99),spread=.3*lay); (cools if i%2 else scorch)(f,.6*th*(1-bk)); onbody(bn[i],t,ht+.02,.74,(X-.2*lay,Y,z),.9); L_.append(("FOE",(X,Y,z+2.4-.5*lay)))
        return L_
    return fr
def E_aegir():        # the right fist glows white, he dashes in and hits: a dome of cold fire swells over the land, puts out every flame, freezes the foes, then bursts into embers and snow
    ground(); cam((.8,-19.0,6.6),(.7,0,2.35)); y=shoto(); ph=Phos(y); fg=Flame(60,71,((1,1,1),(.8,1,.98),(.2,.95,.92),(.02,.6,.68),(.01,.2,.3)),.7); B=[(1.6,0),(4.3,1.4),(3.9,-2.0)]; fs=[foe() for _ in B]; FP=[(-.6,2.4),(3.0,2.9),(5.6,-.4),(1.5,-2.7),(-1.2,-1.9)]; fires=[Flame(34,80+i,FR,.9) for i in range(5)]; HC=Vector((1.35,-.1,0)); r=random.Random(31)
    def ico():
        import bmesh; b=bmesh.new(); bmesh.ops.create_icosphere(b,subdivisions=3,radius=1); v=[];f=[]
        for p in b.faces:
            if p.calc_center_median().z>.0: b0=len(v); v+=[tuple(x.co) for x in p.verts]; f.append((b0,b0+1,b0+2))
        return frompy(v,f)
    dm=ob(mesh("ico",ico),thin(),(.10,.62,.80,1)); crest=Flame(330,86,COLD,.85); emb=Bits(110,(1,.42,.03,1),.19,87); sno=Bits(110,SNOW,.17,88); GS=[]
    for i in range(120):
        a=r.random()*tau; d=(.30+.70*r.random())**.5; px=HC.x+cos(a)*d*4.9; py=sin(a)*d*4.0
        if any(abs(px-qx)<.95 and qy-3.4<py<qy+1.6 for qx,qy in [(.65,0)]+B): continue
        GS.append((shard((ICE,ICD,ICL)[i%3],i),(HC.x+cos(a)*d*4.9,sin(a)*d*4.0,-.03),(cos(a)*.5+r.uniform(-.3,.3),sin(a)*.5+r.uniform(-.3,.3),1),r.uniform(.3,.75)*(1+.8*(d>.8)),d))
    CL=[(shard((ICL,ICE)[j%2],j,"clear" if j%2 else "ice"),i,(cos(tau*j/7)*.45,sin(tau*j/7)*.42),(cos(tau*j/7)*.4,sin(tau*j/7)*.4,1),.45+.22*(j%3)) for i in range(3) for j in range(7)]; L=lamp((.3,.9,1))
    def fr(t):
        ch=pulse(t,.03,.12,.24,.28); da=ease(seg(t,.25,.335)); pn=pulse(t,.29,.335,.62,.72); bk=ease(seg(t,.86,.98)); X=-4.1+4.75*da*(1-bk); hop=.35*sin(pi*da)*(1-bk); y.set((X,0,hop),0 if bk<.02 or bk>.98 else 0,arm=-58*ch*(1-pn)-25*seg(t,.2,.25)*(1-da)+92*pn,arm2=50*ch-38*pn,lean=-.10*ch+.40*pn+.25*sin(pi*da),walk=.35*ch+.6*pn*(1)-.4*sin(tau*5*t)*pulse(t,.87,.89,.95,.98)); frost(y,.4+.6*max(ch,pn)); ph.set(t,-.3,1.3,.75,6); h=Vector(y.hand(0)); fg.set(t,10,.06,.36,lambda u,q,tb:(h+Vector((cos(q[0]*tau)*.24-.5*u*(1 if tb>.24 else 0),sin(q[0]*tau)*.24,(q[1]-.5)*.3+.5*u)),(-.3,0,1),.18+.20*seg(tb,.05,.24)))
        g=out(seg(t,.34,.52)); R=4.9*g; end=t>=.72; ex=seg(t,.72,.97); dm.location=HC; dm.scale=(max(R,1e-3),max(R*.84,1e-3),max(R*.78,1e-3)); dm.hide_render=end or g<=0
        def cr(u,q,tb): gg=out(seg(t-u*.06,.34,.52)); a=q[0]*tau; e=q[1]**1.35*pi/2; lo=(1+.03*sin(tau*4*t+q[2]*9))*(1+.05*u); n=Vector((cos(a)*cos(e),sin(a)*cos(e)*.84,sin(e)*.78)); near=1 if .10<e<(.95 if sin(a)<.25 else .72) and abs(cos(a))*cos(e)<.80 else 0; return Vector(HC)+n*(4.9*gg*lo),n+Vector((0,0,.55)),(.60*(.45+.55*gg))*(.0 if near else 1)+1e-3
        crest.set(t,7,.34,.68,cr); lit(L,(HC.x-.4,-1.2,1.6),1500*pulse(t,.33,.35,.4,.55))
        for i,(o,p,d,hh,rd) in enumerate(GS): kk=out(seg(t,.36+.13*rd,.42+.13*rd))*(1-ease(seg(t,.74+.10*(i%5)/5,.82+.10*(i%5)/5))); grow(o,p,d,hh,.42,kk)
        for i,(f_,(fx,fy)) in enumerate(zip(fires,FP)): dd=math.hypot(fx-HC.x,(fy)/.84); off=.34+.18*(1-(1-min(1,dd/4.9))**.5); rl=t>.93; f_.set(t,6,-.5 if not rl else -.5,off if t<.93 else -.4,lambda u,q,tb,fx=fx,fy=fy:((fx+cos(q[0]*tau)*.34*(1-.5*u),fy+sin(q[0]*tau)*.34*(1-.5*u),.1+1.25*u),(0,0,1),.42*(1-.4*u)*(1)))
        if t>.88:
            for f_,(fx,fy) in zip(fires,FP): f_.set(t,6,.88,9,lambda u,q,tb,fx=fx,fy=fy:((fx+cos(q[0]*tau)*.34*(1-.5*u),fy+sin(q[0]*tau)*.34*(1-.5*u),.1+1.25*u),(0,0,1),.42*(1-.4*u)))
        def bits_(q): a=q[0]*tau; e=q[1]*pi/2; d=(1+.45*out(ex)); return ((HC.x+cos(a)*cos(e)*4.9*d+.3*sin(ex*6+q[2]*6),sin(a)*cos(e)*4.1*d,max(.06,sin(e)*3.8*d-(3.2+1.5*q[3])*ex*ex)),(1-ex)*(.7+q[4]) if ex>0 else 0)
        emb.set(bits_); sno.set(lambda q:bits_((1-q[0],q[2],q[1],q[4],q[3]))); L_=[("YOU",(X,0,2.5+hop))]
        for i,(f,(bx,by)) in enumerate(zip(fs,B)):
            dd=math.hypot(bx-HC.x,by); fz=ease(seg(t,.35+.03*dd,.39+.03*dd))*(1-ease(seg(t,.74,.78))); f.set((bx+.35*fz*(i==0),by,0),180,arm=25+45*fz+18*sin(tau*3*t)*(1-fz)*(t<.34),arm2=25+80*fz,lean=-.25*fz*(i==0)+.35*pulse(t,.76,.79,.86,.95),walk=.15); cools(f,.45*max(fz,pulse(t,.6,.7,.8,.92))); L_.append(("FROZEN" if fz>.5 else "FOE",(bx,by,2.45)))
            for o,ii,p,d,hh in CL:
                if ii==i: grow(o,(bx+p[0]+.3*(i==0),by+p[1],0),d,hh,.5,out(fz))
        return L_
    return fr
FN=dict(ice_path=E_ice_path,ice_wall=E_ice_wall,frost_grip=E_frost_grip,heaven=E_heaven,flame_stream=E_flame_stream,flame_jet=E_flame_jet,jet_kindling=E_jet_kindling,warmth=E_warmth,hell_spider=E_hell_spider,heatwave=E_heatwave,phosphor=E_phosphor,pale_blade=E_pale_blade,aegir=E_aegir); LENS=dict(ice_path=46,ice_wall=50,frost_grip=54,heaven=52,flame_stream=50,flame_jet=42,jet_kindling=47,warmth=52,hell_spider=50,heatwave=50,phosphor=52,pale_blade=48,aegir=50)
def unlit():          # fire lights up people and walls, never the grass: no bright rings on the ground
    rec=bpy.data.collections.new("rec"); [rec.objects.link(o) for o in S.objects if o.type=='MESH' and len(o.data.polygons)<2000]
    for o in S.objects:
        if o.type=='LIGHT' and o.data.type=='POINT': o.light_linking.receiver_collection=rec
import time
for n in NAMES:
    t0=time.time(); reset(); random.seed(1); fr=FN[n](); S.camera.data.lens=LENS.get(n,50); lab={}; unlit(); os.makedirs(f"{OUT}/{n}",exist_ok=True)
    for i in (ONLY or range(NF)):
        L=fr(i/NF); bpy.context.view_layer.update(); lab[i]=[(s,*[round(v,4) for v in world_to_camera_view(S,S.camera,Vector(p))[:2]]) for s,p in L]; S.render.filepath=f"{OUT}/{n}/{i:03d}.png"; bpy.ops.render.render(write_still=True)
    json.dump(lab,open(f"{OUT}/{n}/lab.json","w")); print("DONE",n,round(time.time()-t0,1),flush=True)
