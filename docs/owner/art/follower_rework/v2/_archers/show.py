import os,sys,numpy as np
sys.path.insert(0,os.environ["ART"]+"/_tool"); sys.dont_write_bytecode=True
import preview as P; from PIL import Image; V=P.V
def parts(b,stage="",K=1/20):
    rows=[l.split() for l in open(b+stage+".txt")]; t,g=(np.asarray(Image.open(b+e+".png").convert("RGBA"),float) for e in ("","_glow")); hi=next(float(v[4]) for v in rows if v and v[0]=="glow"); out=[]
    for v in rows:
        if v and v[0]=="q":
            q=V([float(x) for x in v[2:22]]).reshape(4,5); l=int(v[1]); im=g*(1,1,1,hi) if l==2 else t; out.append(("arm_r",q[:,:3]*K*(1,1,-1)*1.0,q[:,3:5]*im.shape[1]/128,im,"add" if l==2 else "solid"))
    return out
def pic(b,stage,yaw,pitch=6,w=330,h=420,across=3.6,c=(-.1,0,0)):
    f=object.__new__(P.Follower); f.pose={}; f.parts=parts(b,stage); f.scale=1; v=P.View(w,h,yaw,pitch,across,c); P.Follower.draw(f,v); return v.image()
rows=[]
for n in sys.argv[2:]:
    ims=[pic(n,"",0),pic(n,"",50),pic(n,"",90,0),pic(n,"_pull1",0),pic(n,"_pull3",0),pic(n,"_pull3",35)]; print(n,sum(l.startswith("q ") for l in open(n+".txt")),sum(l.startswith("q ") for l in open(n+"_pull3.txt")))
    o=Image.new("RGB",(330*6,420)); [o.paste(m,(330*i,0)) for i,m in enumerate(ims)]; rows.append(o)
o=Image.new("RGB",(1980,420*len(rows))); [o.paste(m,(0,420*i)) for i,m in enumerate(rows)]; o.save(sys.argv[1])
