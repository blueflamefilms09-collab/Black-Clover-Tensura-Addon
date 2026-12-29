"""Blender bakes the contact shadows of the rest pose into the skins (cycles, ambient occlusion)"""
import sys; sys.dont_write_bytecode=True; import os,json,bpy,numpy as np; sys.path.insert(0,os.path.dirname(os.path.abspath(__file__))); import geomath as G
from PIL import Image
out=sys.argv[1]
for n,dist in(('firecast_dragon',30),('firecast_salamander',6)):
    for l in('','_lod1','_lod2'):
        bpy.ops.wm.read_factory_settings(use_empty=True); s=bpy.context.scene; s.render.engine='CYCLES'; s.cycles.samples=48; s.render.threads_mode='FIXED'; s.render.threads=3; w=bpy.data.worlds.new('w'); s.world=w; w.light_settings.distance=dist
        B,W,H=G.load(f'{out}/{n}{l}.geo.json'); web={(tuple(b['pivot']),i) for b in B for i,c in enumerate(b.get('cubes',[])) if 0 in c['size']}
        for b in B: b['cubes']=[c for c in b.get('cubes',[]) if 0 not in c['size'] and not b['name'].startswith('fl')]
        q=G.pose(B); v=[];f=[];uv=[]
        for Q,(a,b,c,d),_ in q: k=len(v); v+=Q; f.append((k+3,k+2,k+1,k)); uv+=[a/W,1-d/H,c/W,1-d/H,c/W,1-b/H,a/W,1-b/H]
        me=bpy.data.meshes.new('d'); me.from_pydata([tuple(map(float,p)) for p in v],[],f); me.uv_layers.new().data.foreach_set('uv',uv); o=bpy.data.objects.new('d',me); s.collection.objects.link(o)
        im=bpy.data.images.new('ao',W,H,float_buffer=True); im.generated_color=(1,1,1,1); m=bpy.data.materials.new('m'); m.use_nodes=True; t=m.node_tree.nodes.new('ShaderNodeTexImage'); t.image=im; m.node_tree.nodes.active=t; me.materials.append(m)
        o.select_set(True); bpy.context.view_layer.objects.active=o; bpy.ops.object.bake(type='AO',margin=1,use_clear=False)
        A=np.array(im.pixels[:]).reshape(H,W,4)[::-1,:,:3].mean(2); p=f'{out}/{n}{l}.png'; P=np.asarray(Image.open(p)).astype(float); g=np.asarray(Image.open(f'{out}/{n}{l}_glow.png'))[...,3]>0
        k=np.clip(A,0,1)[...,None]; k=.42+.58*k; tint=np.array((1,.86,.8))**(1-k)     # the shade is warm, never grey
        P[...,:3]=np.where(g[...,None],P[...,:3],P[...,:3]*k*tint); Image.fromarray(P.clip(0,255).astype('uint8')).save(p); print(n+l,'shade',round(A.min(),2),round(A.mean(),2))
