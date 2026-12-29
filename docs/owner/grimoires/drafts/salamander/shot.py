"""Blender: renders geo models at Veldanava's light. jobs come as json: [{out,size,samples,cam:[loc,at,lens],models:[{geo,tex,glow,fx,fxtex,face,facetex,clip,anim,t,scale,at,turn}],breath}]"""
import sys; sys.dont_write_bytecode=True; import os,json,math,bpy,numpy as np
H='/home/user/Black-Clover-Tensura-Addon/tools/veldanava_ui/hall'; sys.path[:0]=[os.path.dirname(os.path.abspath(__file__)),H]
import geomath as G; from geo import light,camera,setup; from mathutils import Vector
IM={}
def img(p):
    if p not in IM: IM[p]=bpy.data.images.load(p)
    return IM[p]
def mat(tex,glow=None,add=0,gs=1.):
    m=bpy.data.materials.new('m'); m.use_nodes=True; n=m.node_tree; b=n.nodes['Principled BSDF']; o=n.nodes['Material Output']; t=n.nodes.new('ShaderNodeTexImage'); t.image=img(tex); t.interpolation='Closest'
    if add=='flat':         # full bright, its own colour, laid over what is behind
        e=n.nodes.new('ShaderNodeEmission'); e.inputs['Strength'].default_value=gs; tr=n.nodes.new('ShaderNodeBsdfTransparent'); a=n.nodes.new('ShaderNodeMixShader'); n.links.new(t.outputs[0],e.inputs[0]); n.links.new(t.outputs[1],a.inputs[0]); n.links.new(tr.outputs[0],a.inputs[1]); n.links.new(e.outputs[0],a.inputs[2]); n.links.new(a.outputs[0],o.inputs[0]); return m
    if glow:                # a lit texel is only light: no lamp whitens it
        g=n.nodes.new('ShaderNodeTexImage'); g.image=img(glow); g.interpolation='Closest'; e=n.nodes.new('ShaderNodeEmission'); e.inputs['Strength'].default_value=gs; n.links.new(t.outputs[0],e.inputs[0]); a=n.nodes.new('ShaderNodeMixShader'); n.links.new(g.outputs[1],a.inputs[0]); n.links.new(t.outputs[0],b.inputs['Base Color']); n.links.new(t.outputs[1],b.inputs['Alpha']); b.inputs['Roughness'].default_value=.6; n.links.new(b.outputs[0],a.inputs[1]); n.links.new(e.outputs[0],a.inputs[2]); n.links.new(a.outputs[0],o.inputs[0]); return m
    if add:                 # light: adds itself to what is behind
        e=n.nodes.new('ShaderNodeEmission'); e.inputs['Strength'].default_value=add; mx=n.nodes.new('ShaderNodeMixRGB'); mx.blend_type='MULTIPLY'; mx.inputs[0].default_value=1; n.links.new(t.outputs[0],mx.inputs[1]); n.links.new(t.outputs[1],mx.inputs[2]); n.links.new(mx.outputs[0],e.inputs[0])
        tr=n.nodes.new('ShaderNodeBsdfTransparent'); a=n.nodes.new('ShaderNodeAddShader'); n.links.new(e.outputs[0],a.inputs[0]); n.links.new(tr.outputs[0],a.inputs[1]); n.links.new(a.outputs[0],o.inputs[0]); return m
    n.links.new(t.outputs[0],b.inputs['Base Color']); n.links.new(t.outputs[1],b.inputs['Alpha']); b.inputs['Roughness'].default_value=.6
    if glow: g=n.nodes.new('ShaderNodeTexImage'); g.image=img(glow); g.interpolation='Closest'; n.links.new(g.outputs[0],b.inputs['Emission Color']); b.inputs['Emission Strength'].default_value=gs
    return m
def mesh(quads,W,HH,m,M):
    v=[];f=[];uv=[]
    for Q,(a,b,c,d),_ in quads:
        n=len(v); v+=[M(q) for q in Q]; f.append((n+3,n+2,n+1,n)); uv+=[a/W,1-d/HH,c/W,1-d/HH,c/W,1-b/HH,a/W,1-b/HH]
    me=bpy.data.meshes.new('d'); me.from_pydata(v,[],f); me.uv_layers.new().data.foreach_set('uv',uv); me.materials.append(m); o=bpy.data.objects.new('d',me); bpy.context.scene.collection.objects.link(o); return o
def scene():
    for o in list(bpy.data.objects): bpy.data.objects.remove(o)
    for m in list(bpy.data.materials): bpy.data.materials.remove(m)
    light('AREA',(-3,17,17),(.62,.76,1),5200,7,at=(0,2,7)); light('AREA',(9,15,14),(.5,.66,1),2300,5,at=(2,4,7)); light('AREA',(-9,-12,12),(.55,.68,1),950,7,at=(0,2,6)); light('AREA',(8,-13,7),(1,.74,.5),260,6,at=(0,0,6)); light('SPOT',(-7,-11,13.5),(.86,.92,1),3600,1.2,at=(0,-2.5,8.6),spot_size=math.radians(40),spot_blend=.9)
    light('AREA',(5,-16,9),(1,.95,.9),900,9,at=(0,0,6))          # a soft fill so that the shaded side of every model can be judged
def veld(M):
    """Veldanava's dragon as look.py stands him up, for the comparison"""
    import dragon as D
    from PIL import Image
    p=os.path.dirname(os.path.abspath(__file__))+'/shots/veld_skin.png'; P,F=D.atlas(D.head()+D.neck()+D.body()); Image.fromarray(np.dstack([P,np.full(P.shape[:2],255,'uint8')])).save(p); HH,W=P.shape[:2]
    pts=D.spline([(0,5.9,5.6),(0,5.3,7.6),(0,3.9,9.3),(0,1.7,9.9),(0,-.2,9.2)],D.NECK); HR=D.E3(0,0,0); T={k:(HR,pts[-1]) for k in('head','jaw','eye')}|{'lid':None,'body':(HR,Vector((0,0,0)))}
    for i in range(D.NECK): a,c=pts[i],pts[i+1]; f=(i+.5)/D.NECK; T[f'neck{i}']=(D.frame(c-a,(0,1-f,.2+f)),(a+c)/2)
    for g in(0,1):
        q=[([T[c.part][1]+T[c.part][0]@v for v in Q],(x,y,x+w,y+h),0) for c,Q,(x,y,w,h) in F if T[c.part] and (c.mat in('eye','gem'))==bool(g)]; mesh(q,W,HH,mat(p,glow=p if g else None,gs=1.2),M)
def main(jobs):
    bpy.ops.wm.read_factory_settings(use_empty=True); s=bpy.context.scene; w=bpy.data.worlds.new('w'); s.world=w; w.use_nodes=True; w.node_tree.nodes['Background'].inputs[0].default_value=(.05,.075,.15,1); w.node_tree.nodes['Background'].inputs[1].default_value=.9
    n=w.node_tree; lp=n.nodes.new('ShaderNodeLightPath'); mx=n.nodes.new('ShaderNodeMixRGB'); mx.inputs[1].default_value=(.05,.075,.15,1); mx.inputs[2].default_value=(.011,.013,.022,1); n.links.new(lp.outputs['Is Camera Ray'],mx.inputs[0]); n.links.new(mx.outputs[0],n.nodes['Background'].inputs[0])
    s.view_settings.view_transform='AgX'; s.view_settings.look='AgX - Medium High Contrast'; s.render.threads_mode='FIXED'; s.render.threads=3; s.cycles.transparent_max_bounces=24
    for j in jobs:
        scene(); day=j.get('day'); s.view_settings.view_transform='Standard' if day else 'AgX'; s.view_settings.look='None' if day else 'AgX - Medium High Contrast'; mx.inputs[2].default_value=(.19,.40,1,1) if day else (.011,.013,.022,1)
        if day:
            for o in list(bpy.data.objects): bpy.data.objects.remove(o)
            light('SUN',(-6,-9,16),(1,.97,.9),2.6,.05,at=(0,0,5)); light('AREA',(9,-14,8),(.7,.82,1),900,9,at=(0,0,6))
        for m in j['models']:
            k=m.get('scale',1/12); at=Vector(m.get('at',(0,0,0))); a=math.radians(m.get('turn',0)); c,sn=math.cos(a),math.sin(a); M=lambda q:at+k*Vector((c*q[0]-sn*q[1],sn*q[0]+c*q[1],q[2]))
            if m.get('veld'): veld(M); continue
            clip=G.clips(m['anim'])[m['clip']] if m.get('clip') else None
            for g,t,kw in((m['geo'],m['tex'],dict(glow=m.get('glow'),gs=m.get('gs',.7))),(m.get('face'),m.get('facetex'),dict(glow=m.get('facetex'),gs=.8)),(m.get('fx'),m.get('fxtex'),dict(add=m.get('add',1.1),gs=m.get('fs',1.)))):
                if g: B,W,HH=G.load(g); mesh(G.pose(B,clip,m.get('t',0)),W,HH,mat(t,**kw),M)
        for L in j.get('lights',[]): light(*L)
        for (c,z,col,e) in j.get('cubes',[]):          # the breath of the preview: glowing blocks
            bpy.ops.mesh.primitive_cube_add(size=z,location=c,rotation=(c[0]*9,c[1]*7,c[2]*5)); o=bpy.context.object; mm=bpy.data.materials.new('b'); mm.use_nodes=True; n=mm.node_tree; em=n.nodes.new('ShaderNodeEmission'); em.inputs[0].default_value=(*col,1); em.inputs[1].default_value=e; tr=n.nodes.new('ShaderNodeBsdfTransparent'); ad=n.nodes.new('ShaderNodeAddShader'); n.links.new(em.outputs[0],ad.inputs[0]); n.links.new(tr.outputs[0],ad.inputs[1]); n.links.new(ad.outputs[0],n.nodes['Material Output'].inputs[0]); o.data.materials.append(mm); o.visible_shadow=False
        camera(*j['cam']); setup(*j['size'],j.get('samples',12),j['out']); s.render.threads=3; bpy.ops.render.render(write_still=True); 
        if j.get('blend'): bpy.ops.wm.save_as_mainfile(filepath=j['blend'])
if __name__=='__main__': main(json.load(open(sys.argv[1])))
