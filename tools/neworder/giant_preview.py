# Mock-up: the Giant as a see-through copy of the player. Run: python3 giant_preview.py <outdir>
import sys,os,re
from math import sin,cos,pi
OUT=os.path.abspath(sys.argv[1]); os.makedirs(OUT,exist_ok=True); HERE=os.path.dirname(os.path.abspath(__file__))
src=open(f"{HERE}/fx3d.py").read(); head=src[src.index("from math"):src.index("\nFN=dict")]; head=re.sub(r"(?m)^A=sys\.argv.*$","",head)
G={"__file__":f"{HERE}/fx3d.py","OUT":OUT}
exec("import bpy,sys,json,math,random,os\n"+head,G)
exec('''
from mathutils import Vector
P=1.8/32; SKIN=(.78,.52,.36,1); SHIRT=(.05,.18,.55,1); PANTS=(.04,.06,.16,1); HAIR=(.09,.05,.03,1)
def blade(arm):    # the weapon in the right hand, in arm space: straight ahead of the fist
    s=[box((11*P,1*P,2*P),(7*P,0,-10.5*P),(.62,.68,.78,1),"solid",arm), box((1.2*P,1.4*P,5*P),(1.6*P,0,-10.5*P),(.9,.6,.08,1),"solid",arm), box((3.5*P,1*P,1*P),(-.6*P,0,-10.5*P),(.2,.1,.04,1),"solid",arm)]
    return s
def copy_of_you(scale,loc,arm,lean=0):
    m=Man(SHIRT,PANTS,HAIR,scale=scale); m.set(loc,0,arm=arm,arm2=-8,lean=lean); return m, m.parts+blade(m.ar[0])
def shot(name,arm,strike=False,w=760,h=600):
    def scene(giant):
        reset(); S=bpy.context.scene; S.render.engine='CYCLES'; S.cycles.samples=24; S.render.resolution_x=w; S.render.resolution_y=h
        ground(); copy_of_you(1,(0,0,0),arm)
        if strike:
            g=foe(); g.set((5.2,.2,0),180,arm=-20,arm2=-20,lean=-.25)
        if giant:
            _,parts=copy_of_you(3,(-2.6,.9,0),arm)
            if strike:
                for sz,z,c in(((.9,.9,1.5),3.55,SHIRT),((.86,.86,.9),2.35,SKIN)): parts.append(box(sz,(5.2,.2,z),c))
            for p in parts: p.visible_shadow=False
        cam((5.0,-14.5,5.6),(.9,0,2.5)); S.camera.data.lens=50; S.render.filepath=f"{OUT}/{name}_{int(giant)}.png"; bpy.ops.render.render(write_still=True)
    scene(False); scene(True)
shot("stand",10); shot("swing",95); shot("hit",95,True)
''',G)
from PIL import Image,ImageDraw,ImageFont
P=[("stand","It stands behind you"),("swing","You swing, it swings"),("hit","1 s later its arm hits the spot")]
ims=[Image.blend(Image.open(f"{OUT}/{k}_0.png").convert("RGB"),Image.open(f"{OUT}/{k}_1.png").convert("RGB"),.6) for k,_ in P]
out=Image.new("RGB",(sum(i.width for i in ims)+8,640),(14,18,44)); d=ImageDraw.Draw(out); F=ImageFont.truetype("DejaVuSans-Bold.ttf",24); x=0
for im,(_,t) in zip(ims,P): out.paste(im,(x,40)); d.text((x+12,6),t,fill=(255,200,70),font=F); x+=im.width+4
out.save(f"{OUT}/giant_copy.png")
