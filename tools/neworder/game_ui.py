import sys,os,json
HERE=os.path.dirname(os.path.abspath(__file__)); src=open(HERE+"/fx3d.py",encoding="utf-8").read().split("\nFN=dict(")[0]; exec(compile(src,HERE+"/fx3d.py","exec")); MODE=NAMES[0]
VOX=json.load(open(HERE+"/vox.json")); RN=["body","weapon","giant","vacuum","bind","volley","catch","wall","rebel","hazard","footing","slick","shove","heal_cut","world","gravity","sanctuary","refuse"]; SM={"hazard","footing","slick","shove","heal_cut","sanctuary","refuse"}; TH={"world","gravity","sanctuary","refuse"}
def lin(c): c/=255; return c/12.92 if c<.04045 else ((c+.055)/1.055)**2.4
def symbol(n,grey=False):
    V=[];F=[];col=[]; L=VOX[n]; x0=min(p[0] for p in L);x1=max(p[0] for p in L)+1;y0=min(p[1] for p in L);y1=max(p[1] for p in L)+1; k=1.36/max(x1-x0,y1-y0); cx,cy=(x0+x1)/2,(y0+y1)/2; h=.13
    for x,y,r,g,b in L:
        o=len(V); V+=[((x+i-cx)*k,(j-.5)*2*h,(cy-y-1+q)*k) for i in(0,1) for j in(0,1) for q in(0,1)]; F+=[tuple(o+q for q in f) for f in((0,1,3,2),(4,6,7,5),(0,4,5,1),(2,3,7,6),(0,2,6,4),(1,5,7,3))]
        if grey: r=g=b=(r+g+b)/9
        c=(lin(r),lin(g),lin(b)); col+=[c]*6
    m=frompy(V,F); a=m.color_attributes.new("c",'FLOAT_COLOR','CORNER'); [setattr(a.data[i],"color",(*col[p.index],1)) for p in m.polygons for i in p.loop_indices]
    if "vox" not in MAT:
        mt=bpy.data.materials.new("vox"); mt.use_nodes=True; t=mt.node_tree; p=t.nodes["Principled BSDF"]; c=t.nodes.new("ShaderNodeVertexColor"); c.layer_name="c"; t.links.new(c.outputs[0],p.inputs["Base Color"]); p.inputs["Roughness"].default_value=.7; t.links.new(c.outputs[0],p.inputs["Emission Color"]); p.inputs["Emission Strength"].default_value=.35; MAT["vox"]=mt
    return ob(m,MAT["vox"])
class Seal:
    def __init__(s,n,loc,r,beads=0,grey=False):
        c=(.25,.27,.34,1) if grey else VIO if n in TH else TEAL if n in SM else GOLD; s.r=r; s.p=bpy.data.objects.new("s",None); C.objects.link(s.p); s.loc=Vector(loc); s.o=orb(al(c,1.25),r=1,parent=s.p); s.back=ob(mesh("ball",ball_me),"solid",(.012,.016,.045,1),(0,.55,0),(.93,.3,.93),s.p); s.back.visible_shadow=False; s.y=symbol(n,grey); s.y.visible_shadow=False; s.y.parent=s.p; s.y.scale=(.95,)*3; s.y.location=(0,-.12,0); s.b=[core(c,(cos(pi/2-tau*i/beads)*1.22,0,sin(pi/2-tau*i/beads)*1.22),.075,s.p) for i in range(beads)]
        if grey: q=bpy.data.objects.new("k",None); C.objects.link(q); q.parent=s.p; q.location=(0,-1.0,-.1); box((.7,.2,.55),(0,0,-.1),(.8,.45,.08,1),"solid",q); torus(.24,(.7,.72,.8,1),(0,0,.2),.055,q,(pi/2,0,0))
    def set(s,t,ph=0,k=1,left=1): s.p.location=s.loc+Vector((0,0,.03*sin(tau*(t+ph)))); s.p.scale=(s.r*k,)*3; s.y.rotation_euler=(0,0,.42*sin(tau*(t+ph))); [setattr(b,"scale",(.075 if i<left*len(s.b) else .028,)*3) for i,b in enumerate(s.b)]
def flat(w,h,scale):
    S.render.resolution_x=w; S.render.resolution_y=h; S.render.film_transparent=True; S.render.image_settings.color_mode='RGBA'; S.camera.data.type='PERSP'; S.camera.data.sensor_fit='HORIZONTAL'; S.camera.data.lens=90; d=scale*90/36; S.camera.location=(0,-d,0); S.camera.rotation_euler=(pi/2,0,0)
    l=bpy.data.lights.new("k",'SUN'); l.energy=2.2; o=bpy.data.objects.new("k",l); o.rotation_euler=(.9,-.3,0); C.objects.link(o)
def P2(v): bpy.context.view_layer.update(); q=world_to_camera_view(S,S.camera,Vector(v)); return (round(q[0],4),round(q[1],4))
def wheel(them):
    flat(1280,720,16); ns=[n for n in RN if them or n not in TH]; lock=() if them else ("catch","rebel"); sel="world" if them else "giant"; o=[]; lab={}
    for i,n in enumerate(ns): a=pi/2-tau*i/len(ns); q=(5.75*cos(a),0,.25+3.15*sin(a)); o.append((n,Seal(n,q,.42,0,n in lock),i/len(ns))); lab[n]=P2((q[0],0,q[2]-.68 if n!=sel else q[2]-.86))
    F=Field("themis" if them else "neworder",2.62,GOLD,VIO if them else (.35,.5,1,1),.5); F.p.rotation_mode='XYZ'; F.p.rotation_euler=(pi/2-.0,0,0)
    big=[Seal("body",(-1.05,-.6,.75),.74,12),Seal("giant" if them else "bind",(1.05,-.6,.75),.74,12)]; sm=[Seal("sanctuary",(-.55,-.6,-.75),.4,10),Seal("refuse",(.55,-.6,-.75),.4,10)] if them else []
    g=Gyro(sel,.62,VIO if them else SKY,2,.17); base=ob(mesh("disc2",lambda:frompy([(0,0,0)]+[(cos(tau*i/64),sin(tau*i/64),0) for i in range(64)],[(0,i+1,(i+1)%64+1) for i in range(64)])),"solid",(.012,.016,.05,1),(0,.6,.25),2.7,rot=(pi/2,0,0))
    if them:
        for x in(-7.2,7.2):
            box((1.0,.8,.24),(x,.4,3.7),(.8,.77,.7,1)); box((1.0,.8,.24),(x,.4,-3.4),(.8,.77,.7,1)); box((.66,.3,6.9),(x,.45,.15),(.55,.52,.47,1)); [box((.13,.2,6.9),(x+dx,.18,.15),(.85,.82,.75,1)) for dx in(-.24,0,.24)]
    def fr(t):
        for n,s,ph in o: s.set(t,ph,1.32+.05*sin(tau*2*t) if n==sel else 1); 
        s=[q for q in o if q[0]==sel][0][1]; g.set(s.p.location,t); F.p.location=(0,.5,.25); F.a.rotation_euler.z=tau*t/4; F.q.rotation_euler.z=-tau*t/4; F.b.rotation_euler=(0,0,tau*t/2); F.q.scale=(1e-3,)*3; F.up.scale=(1e-3,)*3; [setattr(e,'scale',(1e-3,)*3) for e in F.o]
        for b,l in zip(big+sm,(.85,.4,.7,.5)): b.set(t,l,1,l)
    return fr,lab
def hudorbs():
    flat(560,240,7); a=[Seal("body",(-1.75,0,.25),.95,12),Seal("bind",(1.0,0,.25),.95,12)]
    def fr(t): a[0].set(t,0,1,.92); a[1].set(t,.3,1,1-t*.9)
    return fr,{"a":P2((-1.75,0,-1.2)),"b":P2((1.0,0,-1.2))}
def tablet():
    flat(860,300,8); 
    def rb(sz,loc,col,bev): o=box((1,1,1),loc,col); o.data=o.data.copy(); o.data.transform(Matrix.Diagonal((*sz,1))); m=o.modifiers.new("b",'BEVEL'); m.width=bev; m.segments=2; return o
    e=bpy.data.objects.new("e",None); C.objects.link(e); L=[rb((7.2,.5,2.2),(0,.3,0),(.62,.42,.1,1),.16),rb((6.8,.5,1.85),(0,.1,0),(.83,.8,.73,1),.12)]
    def txt(s,sz,z,c): u=bpy.data.curves.new("t",'FONT'); u.body=s; u.font=bpy.data.fonts.load("C:/Windows/Fonts/georgiab.ttf",check_existing=True); u.size=sz; u.extrude=.06; u.bevel_depth=.008; u.align_x='CENTER'; u.align_y='CENTER'; o=bpy.data.objects.new("t",u); C.objects.link(o); u.materials.append(mat("solid")); o.color=c; o.rotation_euler=(pi/2,0,0); o.location=(.0,-.2,z); o.visible_shadow=False; return o
    S.world.node_tree.nodes["Background"].inputs[1].default_value=.55
    L+=[txt("NO WARPING",.86,.24,(.025,.004,.1,1)),txt("starts in 2 seconds",.36,-.52,(.04,.015,.07,1))]
    for o in L: o.parent=e
    g=[core(VIO,r=.09) for _ in range(14)]
    def fr(t):
        e.rotation_euler=(.05*sin(tau*t),0,.09*sin(tau*t+1)); L[3].data.body="starts in 2 seconds" if t<.5 else "starts in 1 second"
        for i,q in enumerate(g): u=(i/14+t/2)%1; p=u*2*(7.4+2.4); W,H=3.75,1.22; per=[(2*W,(-W,H),(1,0)),(2*H,(W,H),(0,-1)),(2*W,(W,-H),(-1,0)),(2*H,(-W,-H),(0,1))]; d=u*(4*W+4*H)
        for i,q in enumerate(g):
            d=((i/14+t/2)%1)*(4*W+4*H)
            for ln,(x,z),(dx,dz) in per:
                if d<=ln: q.location=(x+dx*d,-.1,z+dz*d); break
                d-=ln
    return fr,{}
def fps(foeview):
    S.render.resolution_x=1280; S.render.resolution_y=720; S.camera.data.lens=24; ground(); lab={}; l=bpy.data.lights.new('fill','SUN'); l.energy=1.5; l.use_shadow=False; o=bpy.data.objects.new('fill',l); o.rotation_euler=(1.2,0,-pi/2 if not foeview else pi/2+.3); C.objects.link(o)
    if not foeview:
        cam((-1.6,0,1.62),(1.9,.05,1.25)); f=foe(); bs=[band("bind",.72,.26,GOLD) for _ in range(3)]; g=torus(.3,GOLD,thick=.035); fl=Field("bind",1.15,GOLD,PALE,0); arm=bpy.data.objects.new("arm",None); C.objects.link(arm); arm.location=(-1.02,-.42,1.2); arm.rotation_euler=(0,-.25,.42); box((.55,.2,.2),(-.2,0,0),(.05,.2,.55,1),"solid",arm); box((.3,.19,.19),(.2,0,0),(.78,.52,.36,1),"solid",arm)
        def fr(t):
            f.set((1.9,0,0),180,lean=.04*sin(tau*2*t)); arm.location.z=1.2+.015*sin(tau*t); fl.set((1.9,0),t); g.location=(1.9,0,2.14+.04*sin(tau*2*t)); g.scale=(.3,)*3
            for i,q in enumerate(bs): q.location=(1.9,0,.5+.42*i); q.scale=(.85,.85,1); q.rotation_euler=(.12*(i-1),.1*(1-i),tau*t*(1 if i%2 else -1)*.5+i)
        lab["f"]=P2((1.9,0,2.5)); return fr,lab
    cam((3.7,-1.2,1.7),(-2.2,0,2.15)); y=you(); D=ob(mesh("domein",lambda:ball_me(pi/2)),"shell",al(VIO,.9),(0,0,0),(-4.8,4.8,4.8)); F=Field("world2",4.8,VIO,GOLD,.72); mo=Bits(60,VIO,.07,9)
    def fr(t):
        y.set((-1.6,0,0),-10,arm=165,arm2=0); F.set((0,0),t); mo.set(lambda q:((cos(q[0]*tau+t*tau/2)*4.4*math.sqrt(q[1]),sin(q[0]*tau+t*tau/2)*4.4*math.sqrt(q[1]),((q[2]+t)%1)*3),sin(pi*((q[2]+t)%1))))
    bpy.context.view_layer.update(); [m.node_tree.nodes["Map Range"].inputs.__getitem__(4).__setattr__("default_value",1.0) for k,m in MAT.items() if k.startswith("band")]; lab["y"]=P2((-1.6,0,2.45)); return fr,lab
def grid():
    S.render.resolution_x=448; S.render.resolution_y=192; S.render.film_transparent=True; S.render.image_settings.color_mode='RGBA'; S.camera.data.type='ORTHO'; S.camera.data.sensor_fit='HORIZONTAL'; S.camera.data.ortho_scale=7*2.3; S.camera.location=(0,-30,0); S.camera.rotation_euler=(pi/2,0,0)
    l=bpy.data.lights.new("k",'SUN'); l.energy=2.2; o=bpy.data.objects.new("k",l); o.rotation_euler=(.9,-.3,0); C.objects.link(o)
    at=lambda i:((i%7-3)*2.3,0,(1-i//7)*2.3); o=[Seal(n,at(i),1.0) for i,n in enumerate(RN)]
    [core(c,at(18+i),.95) for i,c in enumerate((GOLD,TEAL,VIO))]
    def fr(t): [q.set(t,i/18) for i,q in enumerate(o)]
    return fr,{}
def hub():
    S.render.resolution_x=S.render.resolution_y=192; S.render.film_transparent=True; S.render.image_settings.color_mode='RGBA'; S.camera.data.type='ORTHO'; S.camera.data.ortho_scale=6.6; S.camera.location=(0,-30,0); S.camera.rotation_euler=(pi/2,0,0)
    F=Field("neworder",2.62,GOLD,VIO,.5); F.p.rotation_mode='XYZ'; F.p.rotation_euler=(pi/2-.0,0,0)
    base=ob(mesh("disc2",lambda:frompy([(0,0,0)]+[(cos(tau*i/64),sin(tau*i/64),0) for i in range(64)],[(0,i+1,(i+1)%64+1) for i in range(64)])),"solid",(.012,.016,.05,1),(0,.6,0),2.7,rot=(pi/2,0,0))
    def fr(t): F.p.location=(0,.5,0); F.a.rotation_euler.z=tau*t/4; F.q.rotation_euler.z=-tau*t/4; F.b.rotation_euler=(0,0,tau*t/2); F.q.scale=(1e-3,)*3; F.up.scale=(1e-3,)*3; [setattr(e,'scale',(1e-3,)*3) for e in F.o]
    return fr,{}
def ribbons():
    grid(); [setattr(q,"hide_render",True) for q in list(C.objects) if q.type=='MESH']      # the same cells as the seals: only the written rings, cut out where the ball (0.8 of a cell) hides them
    at=lambda i:((i%7-3)*2.3,0,(1-i//7)*2.3); o=[]
    for i,n in enumerate(RN):
        c=VIO if n in TH else TEAL if n in SM else GOLD; g=Gyro(n,.9,c,2,.24); g.set(Vector(at(i)),0); b=core(c,at(i),.8); b.is_holdout=True; o.append((g,at(i)))
    def fr(t): [g.set(Vector(p),t) for g,p in o]
    return fr,{}
def pillar():
    grid(); [setattr(q,"hide_render",True) for q in list(C.objects) if q.type=='MESH']; S.render.resolution_x=64; S.render.resolution_y=448; S.camera.data.ortho_scale=7.7; S.camera.data.sensor_fit='VERTICAL'
    x=0; box((1.0,.8,.24),(x,.4,3.7),(.8,.77,.7,1)); box((1.0,.8,.24),(x,.4,-3.4),(.8,.77,.7,1)); box((.66,.3,6.9),(x,.45,.15),(.55,.52,.47,1)); [box((.13,.2,6.9),(x+dx,.18,.15),(.85,.82,.75,1)) for dx in(-.24,0,.24)]
    return (lambda t:None),{}
reset(); fr,lab={"grid":grid,"hub":hub,"ribbons":ribbons,"pillar":pillar}[MODE](); os.makedirs(f"{OUT}/{MODE}",exist_ok=True)
for i in (ONLY or range(NF)): fr(i/NF); S.render.filepath=f"{OUT}/{MODE}/{i:03d}.png"; bpy.ops.render.render(write_still=True)
print("DONE",MODE)
