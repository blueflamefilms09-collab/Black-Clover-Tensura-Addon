# The flag swords as the game code builds them. Run: python3 sword_from_java.py <outdir> <joml.jar>
import sys,os,re,json,subprocess,tempfile
from math import sin,cos,pi,tau
OUT=os.path.abspath(sys.argv[1]); JAR=os.path.abspath(sys.argv[2]); os.makedirs(OUT,exist_ok=True); HERE=os.path.dirname(os.path.abspath(__file__)); SRC=f"{HERE}/../../src/main/java/com/newuniverse/nusmp/vfx/client"
W=tempfile.mkdtemp(); os.makedirs(f"{W}/com/newuniverse/nusmp/vfx/client")
open(f"{W}/com/newuniverse/nusmp/vfx/client/OrderMesh.java","w").write('''package com.newuniverse.nusmp.vfx.client;
import org.joml.Vector3f;
public class OrderMesh {
    public final java.util.List<String> boxes = new java.util.ArrayList<>();
    private static String v(Vector3f a) { return "[" + a.x + "," + a.y + "," + a.z + "]"; }
    public void box(Vector3f c, Vector3f x, Vector3f y, Vector3f z, int argb) { boxes.add("[" + v(c) + "," + v(x) + "," + v(y) + "," + v(z) + "," + Integer.toUnsignedString(argb) + "]"); }
}''')
subprocess.run(["javac","-proc:none","-d",W,"-cp",JAR,f"{W}/com/newuniverse/nusmp/vfx/client/OrderMesh.java",f"{SRC}/FlagSword.java",f"{HERE}/SwordDump.java"],check=True)
SWORD=json.loads(subprocess.run(["java","-cp",f"{W}:{JAR}","SwordDump"],check=True,capture_output=True,text=True).stdout)
src=open(f"{HERE}/fx3d.py").read(); head=src[src.index("from math"):src.index("\nFN=dict")]; head=re.sub(r"(?m)^A=sys\.argv.*$","",head)
G={"__file__":f"{HERE}/fx3d.py","OUT":OUT,"SWORD":SWORD}
exec("import bpy,sys,json,math,random,os\n"+head,G)
exec('''
from mathutils import Vector,Matrix
SUN=Vector((.35,.85,.40)).normalized(); MATS={}
def flat(c):    # the game's own shading: 0.46 + 0.54 * light on the face, no scene lights
    if c not in MATS:
        m=bpy.data.materials.new("f"); m.use_nodes=True; n=m.node_tree.nodes; n.clear(); o=n.new("ShaderNodeOutputMaterial"); e=n.new("ShaderNodeEmission")
        lin=lambda v:((v/255)/12.92 if v/255<=.04045 else (((v/255)+.055)/1.055)**2.4)
        e.inputs[0].default_value=(*[lin(x) for x in c],1); m.node_tree.links.new(e.outputs[0],o.inputs[0]); MATS[c]=m
    return MATS[c]
B=lambda v:Vector((v[0],-v[2],v[1]))     # game is y-up
def sword(hilt,up,across,s,alpha=1.0):
    u=Vector(up).normalized(); a=Vector(across).normalized(); d=u.cross(a).normalized(); base=lambda v:a*v[0]+u*v[1]+d*v[2]   # sword space to blender space
    for c,x,y,z,argb in SWORD:
        C0=Vector(hilt)+base(c)*s; ax=[base(x)*s,base(y)*s,base(z)*s]; rgb=((argb>>16)&255,(argb>>8)&255,argb&255)
        for i in range(3):
            for sg in(-1,1):
                nrm=ax[i].normalized()*sg; g=Vector((nrm.x,nrm.z,-nrm.y)); shade=.46+.54*max(0,g.dot(SUN)); p=C0+ax[i]*sg; q,r=ax[(i+1)%3],ax[(i+2)%3]
                me=bpy.data.meshes.new("q"); me.from_pydata([p-q-r,p+q-r,p+q+r,p-q+r],[],[(0,1,2,3)]); me.materials.append(flat(tuple(int(k*shade) for k in rgb))); o=bpy.data.objects.new("q",me); C.objects.link(o); o.visible_shadow=False
def ring(n,age,in_=1.0,scale=1.1,at=Vector((0,0,0))):     # the same circle NewOrderLayer draws
    for i in range(n):
        t=age*.045+tau*i/n; out=Vector((cos(t),-sin(t),0)); tan=Vector((-out.y,out.x,0))
        sword(at+out*1.3+Vector((0,0,.45+.35*in_+.09*sin(age*.11+i*2.1))),out*.16+Vector((0,0,1)),tan,scale*in_)
def shot(name,fn,w,h,pos,look,lens,samples=24):
    MATS.clear(); reset(); S=bpy.context.scene; S.render.engine='CYCLES'; S.cycles.samples=samples; S.render.resolution_x=w; S.render.resolution_y=h; fn(); cam(pos,look); S.camera.data.lens=lens; S.render.filepath=f"{OUT}/{name}.png"; bpy.ops.render.render(write_still=True)
def who(n,age,strike=False):
    def f():
        ground(); y=you(); y.set((0,0,0),0,arm=8,arm2=-8); ring(n,age)
        if strike:
            g=foe(); g.set((3.1,.3,0),180,arm=-30,arm2=-30,lean=-.3)
            sword((1.6,.2,1.3),(1,.07,-.12),(0,0,1),.9)
    return f
shot("one",who(1,14),460,520,(3.0,-5.6,2.6),(0,0,1.15),55)
shot("three",who(3,30,True),680,520,(2.0,-7.2,3.0),(.7,0,1.15),52)
shot("five",who(5,16),560,520,(3.0,-6.0,3.5),(0,0,1.1),53)
def close():
    ground(); sword((0,0,1.55),(0,0,1),(1,.22,0),1.9)
shot("close",close,420,520,(.4,-6.2,2.5),(0,0,1.95),62,40)
''',G)
from PIL import Image,ImageDraw,ImageFont
P=[("close","Up close"),("one","Opens: 1 sword"),("three","Mastered: 3, one striking"),("five","Themis: 5")]
ims=[Image.open(f"{OUT}/{k}.png").convert("RGB") for k,_ in P]; out=Image.new("RGB",(sum(i.width for i in ims)+12,560),(14,18,44)); d=ImageDraw.Draw(out)
try: F=ImageFont.truetype("DejaVuSans-Bold.ttf",22)
except OSError: F=ImageFont.load_default()
x=0
for im,(_,t) in zip(ims,P): out.paste(im,(x,40)); d.text((x+12,7),t,fill=(255,200,70),font=F); x+=im.width+4
out.save(f"{OUT}/flag_swords.png")
