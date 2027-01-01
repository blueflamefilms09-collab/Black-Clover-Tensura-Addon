# Mock-up of the Weapon rule's spectral swords. Run: python3 blades_preview.py <outdir>.
import sys,os
OUT=os.path.abspath(sys.argv[1]); HERE=os.path.dirname(os.path.abspath(__file__))
import re
src=open(f"{HERE}/fx3d.py").read(); head=src[src.index("from math"):src.index("\nFN=dict")]; head=re.sub(r"(?m)^A=sys\.argv.*$","",head)
G={"__file__":f"{HERE}/fx3d.py"}
exec("import bpy,sys,json,math,random,os\n"+head,G)
exec('''
def ghost(c,alpha):
    m=bpy.data.materials.new("ghost"); m.use_nodes=True; n=m.node_tree.nodes; L=m.node_tree.links; n.clear(); o=n.new("ShaderNodeOutputMaterial"); e=n.new("ShaderNodeEmission"); t=n.new("ShaderNodeBsdfTransparent"); ms=n.new("ShaderNodeMixShader"); g=n.new("ShaderNodeNewGeometry"); d=n.new("ShaderNodeVectorMath"); d.operation='DOT_PRODUCT'; d.inputs[1].default_value=(-.4,-.7,.55); r=n.new("ShaderNodeMapRange")
    L.new(g.outputs["Normal"],d.inputs[0]); L.new(d.outputs["Value"],r.inputs[0]); r.inputs[1].default_value=-.6; r.inputs[2].default_value=.9; r.inputs[3].default_value=.35; r.inputs[4].default_value=1.25
    e.inputs[0].default_value=c; L.new(r.outputs[0],e.inputs[1]); ms.inputs[0].default_value=alpha; L.new(t.outputs[0],ms.inputs[1]); L.new(e.outputs[0],ms.inputs[2]); L.new(ms.outputs[0],o.inputs[0]); m.surface_render_method='BLENDED'; return m
GH=None
def parts(kind,solid):
    e=bpy.data.objects.new("w",None); C.objects.link(e)
    def b(sz,x,y,z,g=0,col=None,tilt=0):
        o=box(sz,(x,y,z),col or WHT,"solid",e,(tilt,0,0))
        if not solid: o.material_slots[0].material=GH[g]
    if solid:
        b((.08,.07,.3),0,0,-.02,col=(.12,.06,.03,1)); b((.12,.34,.08),0,0,.16,col=(.8,.5,.1,1)); b((.05,.15,.95),0,0,.68,col=(.72,.76,.85,1)); b((.05,.09,.12),0,0,1.2,col=(.72,.76,.85,1)); return e
    b((.07,.2,.86),0,0,.66); b((.07,.14,.16),0,0,1.17); b((.07,.07,.14),0,0,1.31)   # tapering blade
    b((.1,.05,.84),0,0,.66,2)                                                        # bright ridge
    b((.14,.2,.13),0,0,.17,1); b((.1,.2,.08),0,.18,.21,1,tilt=.35); b((.1,.2,.08),0,-.18,.21,1,tilt=-.35); b((.09,.12,.08),0,.32,.3,1,tilt=.75); b((.09,.12,.08),0,-.32,.3,1,tilt=-.75)   # winged guard
    b((.17,.07,.07),0,0,.17,2)
    for i,g in enumerate((3,2,3,2)): b((.09,.09,.07),0,0,.07-.07*i,g)              # striped grip
    b((.13,.13,.13),0,0,-.25,1,tilt=pi/4)
    return e
def G_S(): return bpy.context.scene
def scene(n,kind,scale,strike):
    global GH
    reset(); S=G_S(); S.render.engine='CYCLES'; S.cycles.samples=32; S.cycles.device='CPU'; GH=[ghost((.22,.55,1,1),.66),ghost((1,.68,.16,1),.85),ghost((.85,.95,1,1),.85),ghost((.9,.1,.12,1),.85)]; ground(); y=you(); y.set((-.9,0,0),0,arm=35,arm2=-10); h=y.hand(0); w=parts("sword",True); w.location=h; w.rotation_euler=(0,1.15,0)
    f=foe(); f.set((1.7,.3,0),180,arm=-30 if strike else 0,arm2=-30 if strike else 0,lean=-.3 if strike else 0)
    for i in range(n):
        a=tau*i/max(n,1)+2.4; c=parts(kind,False); c.scale=(scale,)*3
        if strike and i==0:
            c.location=(.45,.15,1.5); c.rotation_euler=(0,1.95,0); 
            for k in (1,2): g=parts(kind,False); g.location=(.45-.28*k,.15,1.5+.22*k); g.rotation_euler=(0,1.95-.4*k,0); g.scale=(scale*(1-.18*k),)*3
        else: c.location=(-.9+1.05*cos(a),1.05*sin(a),.75+.2*sin(a*2)); c.rotation_euler=(.22*sin(a),-.22*cos(a),a+pi/2)
    cam((.6,-8.6,3.6),(.25,0,1.15)); S.camera.data.lens=58
    S.render.filepath=f"{OUT}/{n}_{kind}.png"; bpy.ops.render.render(write_still=True)
''',G)
G["OUT"]=OUT; os.makedirs(OUT,exist_ok=True)
panels=[(1,"sword",1.0,False,"Opens (50%): 1 sword, 45 s, 20%"),(3,"sword",1.0,True,"Mastered: 3 swords, 60 s, 25% (one striking)"),(5,"sword",1.0,False,"Themis: 5 swords, 90 s, 30%")]
for n,k,s,st,_ in panels: G["scene"](n,k,s,st)
from PIL import Image,ImageDraw,ImageFont
ims=[Image.open(f"{OUT}/{n}_{k}.png").convert("RGB") for n,k,*_ in panels]
W,H=ims[0].size; out=Image.new("RGB",(W*3+8,H+36),(14,18,44)); d=ImageDraw.Draw(out)
try: F=ImageFont.truetype("DejaVuSans-Bold.ttf",19)
except OSError: F=ImageFont.load_default()
for i,(im,p) in enumerate(zip(ims,panels)): x=i*(W+4); out.paste(im,(x,36)); d.text((x+10,7),p[4],fill=(255,200,70),font=F)
out.save(f"{OUT}/sword_copies.png")
