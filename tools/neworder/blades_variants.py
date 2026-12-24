# Three sword looks side by side, for the owner to pick. Run: python3 blades_variants.py <outdir>
import sys,os,re
from math import sin,cos,pi
OUT=os.path.abspath(sys.argv[1]); os.makedirs(OUT,exist_ok=True); HERE=os.path.dirname(os.path.abspath(__file__))
src=open(f"{HERE}/fx3d.py").read(); head=src[src.index("from math"):src.index("\nFN=dict")]; head=re.sub(r"(?m)^A=sys\.argv.*$","",head)
G={"__file__":f"{HERE}/fx3d.py","OUT":OUT}
exec("import bpy,sys,json,math,random,os\n"+head,G)
exec('''
BLUE=(.02,.07,.32,1); RED=(.6,.015,.03,1); WH=(.85,.87,.92,1); GOLDc=(.9,.52,.06,1); LIT=(.3,.75,1,1)
def sw(kind):
    e=bpy.data.objects.new("w",None); C.objects.link(e)
    def b(sz,x,z,c,m="solid",tilt=0,y=0): return box(sz,(y,x,z),c,m,e,(tilt,0,0))
    def tip(z,w,c,m="solid"): b((.07,w*.72,w*.72),0,z,c,m,pi/4)
    def grip(a,c): 
        for i in range(4): b((.09,.09,.08),0,.07-.08*i,a if i%2==0 else c)
        b((.14,.14,.14),0,-.3,GOLDc,tilt=pi/4)
    if kind=="A":      # flag broadsword: red and white blade, blue guard with a gold star
        for i,c in enumerate((RED,WH,RED,WH,RED)): b((.07,.066,1.05),(i-2)*.066,.76,c)
        tip(1.29,.33,RED); b((.13,.66,.2),0,.16,BLUE); b((.13,.12,.3),.34,.2,BLUE,tilt=.5); b((.13,.12,.3),-.34,.2,BLUE,tilt=-.5)
        for k in range(5): a=2*pi*k/5; box((.03,.05,.15),(.08,sin(a)*.07,.16+cos(a)*.07),GOLDc,"solid",e,(-a,0,0))
        grip(RED,WH)
    elif kind=="B":    # energy blade: a bright core with a blue edge, short gold hilt
        b((.05,.09,1.15),0,.78,(.9,.97,1,1),"glow"); b((.03,.2,1.1),0,.76,LIT,"glow"); tip(1.33,.2,LIT,"glow"); b((.12,.4,.09),0,.17,GOLDc); b((.14,.14,.14),0,.17,LIT,"glow"); grip(BLUE,BLUE)
    else:              # law blade: huge gold-edged greatsword, blue middle, the rule written down it
        b((.07,.3,1.0),0,.75,BLUE); b((.08,.07,1.0),.18,.75,GOLDc); b((.08,.07,1.0),-.18,.75,GOLDc); tip(1.25,.43,GOLDc)
        for i in range(6): b((.085,.09,.05),0,.36+.15*i,WH,"glow")
        b((.14,.8,.11),0,.19,GOLDc); b((.14,.11,.24),.42,.28,GOLDc); b((.14,.11,.24),-.42,.28,GOLDc); grip(BLUE,GOLDc)
    return e
for k in "ABC":
    reset(); S=bpy.context.scene; S.render.engine='CYCLES'; S.cycles.samples=40; S.render.resolution_x=520; S.render.resolution_y=520
    ground(); y=you(); y.set((-.35,0,0),0,arm=8,arm2=-8,head=0)
    for loc,rz,tl,s in (((.75,-.3,.95),.25,.12,1.25),((-1.45,.25,.9),-.2,-.12,1.25),((-.3,.9,1.75),0,.0,1.1)):
        o=sw(k); o.location=loc; o.rotation_euler=(tl,0,pi/2+rz); o.scale=(s,)*3
    cam((3.9,-6.2,2.8),(-.35,0,1.35)); S.camera.data.lens=60; S.render.filepath=f"{OUT}/{k}.png"; bpy.ops.render.render(write_still=True)
''',G)
from PIL import Image,ImageDraw,ImageFont
ims=[Image.open(f"{OUT}/{k}.png").convert("RGB") for k in "ABC"]; W,H=ims[0].size
out=Image.new("RGB",(W*3+8,H+40),(14,18,44)); d=ImageDraw.Draw(out)
try: F=ImageFont.truetype("DejaVuSans-Bold.ttf",22)
except OSError: F=ImageFont.load_default()
for i,(im,t) in enumerate(zip(ims,("A  Flag sword","B  Energy sword","C  Law greatsword"))): out.paste(im,(i*(W+4),40)); d.text((i*(W+4)+12,7),t,fill=(255,200,70),font=F)
out.save(f"{OUT}/sword_looks.png")
