"""Small Blender helpers for the Veldanava hall: pixel materials, lights, camera."""
import bpy
from mathutils import Vector
def pixel(name, path, rough=.6, emit=None, strength=0, metal=0, alpha=True, sub=0):
    m=bpy.data.materials.new(name); m.use_nodes=True; nt=m.node_tree; p=nt.nodes['Principled BSDF']
    t=nt.nodes.new('ShaderNodeTexImage'); t.image=bpy.data.images.load(path); t.interpolation='Closest'
    nt.links.new(t.outputs['Color'],p.inputs['Base Color']); p.inputs['Roughness'].default_value=rough; p.inputs['Metallic'].default_value=metal
    if alpha: nt.links.new(t.outputs['Alpha'],p.inputs['Alpha'])
    if emit:
        e=nt.nodes.new('ShaderNodeTexImage'); e.image=bpy.data.images.load(emit); e.interpolation='Closest'
        nt.links.new(e.outputs['Color'],p.inputs['Emission Color']); p.inputs['Emission Strength'].default_value=strength
    return m
def flat(name, col, rough=.6, metal=0, emit=0):
    m=bpy.data.materials.new(name); m.use_nodes=True; p=m.node_tree.nodes['Principled BSDF']; p.inputs['Base Color'].default_value=(*col,1); p.inputs['Roughness'].default_value=rough; p.inputs['Metallic'].default_value=metal
    if emit: p.inputs['Emission Color'].default_value=(*col,1); p.inputs['Emission Strength'].default_value=emit
    return m
def camera(loc, at, lens=35):
    c=bpy.data.cameras.new('c'); c.lens=lens; o=bpy.data.objects.new('c',c); o.location=loc; o.rotation_euler=(Vector(at)-Vector(loc)).to_track_quat('-Z','Y').to_euler()
    bpy.context.scene.collection.objects.link(o); bpy.context.scene.camera=o; return o
def light(kind, loc, col, power, size=1, at=None, **k):
    l=bpy.data.lights.new('l',kind); l.color=col; l.energy=power
    if kind=='AREA': l.size=size
    elif kind!='SUN': l.shadow_soft_size=size
    for a,v in k.items(): setattr(l,a,v)
    o=bpy.data.objects.new('l',l); o.location=loc
    if at is not None: o.rotation_euler=(Vector(at)-Vector(loc)).to_track_quat('-Z','Y').to_euler()
    bpy.context.scene.collection.objects.link(o); return o
def setup(w,h,samples,out):
    s=bpy.context.scene; s.render.engine='CYCLES'; s.cycles.device='CPU'; s.cycles.samples=samples; s.cycles.use_denoising=True
    s.render.resolution_x=w; s.render.resolution_y=h; s.render.filepath=out; s.view_layers[0].cycles.use_denoising=True; s.cycles.max_bounces=5
