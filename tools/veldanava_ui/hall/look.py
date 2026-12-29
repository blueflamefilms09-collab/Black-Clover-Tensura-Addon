"""quick look at the dragon alone. look.py <out.png> <yaw> <pitch> [size]"""
import sys,os,math,bpy,numpy as np; sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
from geo import light,camera,setup; import dragon as D; from mathutils import Vector
from PIL import Image
out,yaw,pitch=sys.argv[1],float(sys.argv[2]),float(sys.argv[3]); bpy.ops.wm.read_factory_settings(use_empty=True)
cubes=D.head()+D.neck()+D.body(); P,F=D.atlas(cubes); Image.fromarray(P).save(out+'.skin.png'); H,W=P.shape[:2]
m=bpy.data.materials.new('m'); m.use_nodes=True; nt=m.node_tree; t=nt.nodes.new('ShaderNodeTexImage'); t.image=bpy.data.images.load(out+'.skin.png'); t.interpolation='Closest'; b=nt.nodes['Principled BSDF']; nt.links.new(t.outputs[0],b.inputs['Base Color']); b.inputs['Roughness'].default_value=.6
em=m.copy(); em.name='em'; b=em.node_tree.nodes['Principled BSDF']; t=[n for n in em.node_tree.nodes if n.type=='TEX_IMAGE'][0]; em.node_tree.links.new(t.outputs[0],b.inputs['Emission Color']); b.inputs['Emission Strength'].default_value=1.2
hx=math.sin(math.radians(yaw))*2.4; pts=D.spline([(0,5.9,5.6),(0,5.3,7.6),(hx*.4,3.9,9.3),(hx*.9,1.7,9.9),(hx,-.2,9.2)],D.NECK); HR=D.E3(pitch,0,yaw); H0=pts[-1]
T={'head':(HR,H0),'jaw':(HR,H0),'eye':(HR,H0),'lid':None,'body':(D.E3(0,0,0),Vector((0,0,0)))}
for i in range(D.NECK): a,c=pts[i],pts[i+1]; f=(i+.5)/D.NECK; T[f'neck{i}']=(D.frame(c-a,(0,1-f,.2+f)),(a+c)/2)
v=[];f=[];uv=[];mi=[]
for c,q,(x,y,w,h) in F:
    if T[c.part] is None: continue
    R,o=T[c.part]; n=len(v); v+=[o+R@p for p in q]; f.append((n,n+1,n+2,n+3)); uv+=[(x/W,1-y/H),((x+w)/W,1-y/H),((x+w)/W,1-(y+h)/H),(x/W,1-(y+h)/H)]; mi.append(1 if c.mat in('eye','gem') else 0)
me=bpy.data.meshes.new('d'); me.from_pydata(v,[],f); l=me.uv_layers.new(); l.data.foreach_set('uv',[a for p in uv for a in p]); me.materials.append(m); me.materials.append(em); me.polygons.foreach_set('material_index',mi); bpy.context.scene.collection.objects.link(bpy.data.objects.new('d',me))
light('AREA',(-3,17,17),(.62,.76,1),5200,7,at=(0,2,7)); light('AREA',(9,15,14),(.5,.66,1),2300,5,at=(2,4,7)); light('AREA',(-9,-12,12),(.55,.68,1),950,7,at=(0,2,6)); light('AREA',(8,-13,7),(1,.74,.5),260,6,at=(0,0,6)); light('SPOT',(-7,-11,13.5),(.86,.92,1),3600,1.2,at=(0,-2.5,8.6),spot_size=math.radians(40),spot_blend=.9)
s=bpy.context.scene; w=bpy.data.worlds.new('w'); s.world=w; w.use_nodes=True; w.node_tree.nodes['Background'].inputs[0].default_value=(.05,.075,.15,1); w.node_tree.nodes['Background'].inputs[1].default_value=.9; s.view_settings.view_transform='AgX'; s.view_settings.look='AgX - Medium High Contrast'
camera((0,-20.2,3.7),(0,0,7.4),48); setup(900,700,12,out); bpy.ops.render.render(write_still=True)
