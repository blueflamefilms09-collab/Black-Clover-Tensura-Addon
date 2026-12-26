"""First pictures of the Veldanava screen (for the owner). Run from an empty folder: python one.py, then ui.py; it reads the skill icons from ./ic/<skill>.png (Tensura's own, never committed)."""
from draw import *
import time,pickle
t=time.time(); s=scene(); s.normals(); print(time.time()-t)
G=(1.0,.80,.46); B=(.55,.72,1.25)
neb=noise(21,70,30,12,5); ne2=noise(22,50,20,8)
stars=np.zeros((PH,PW),np.float32); R=random.Random(4)
for i in range(1500):
    x,y=R.randrange(3,PW-3),R.randrange(3,PH-3); k=R.random()**5; stars[y,x]+=.25+2.2*k
    if k>.35: stars[y-1:y+2,x-1:x+2]+=.5*k; stars[y,x-3:x+4]+=.4*k; stars[y-3:y+4,x]+=.4*k
col=lambda a,c:a[...,None]*np.array(c,np.float32)
void=np.ones((PH,PW,3),np.float32)*np.array((.008,.011,.028))+col(np.clip(neb-.45,0,1)**1.5,(.05,.06,.16))+col(stars*.35,(.8,.9,1.2))
o=s.lit([(240,130,40,(2.6,2.0,1.2),52),(110,-60,120,(1.0,1.25,1.9),190),(370,-60,120,(1.0,1.25,1.9),190),(240,-30,90,(.9,1.0,1.4),90)])
o=np.where((s.h>.2)[...,None],o,void)*1
cos=np.clip(neb*1.35-.35,0,1); w=s.wing*(1-s.cover)
o+=col(w*cos**1.6*.80,(.10,.24,.62))+col(w*np.clip(ne2-.5,0,1)**1.4*1.6,(.34,.12,.50))+col(w*np.clip(ne2*neb*2.6-1.0,0,1)**2*1.1,(.95,.72,.40))+col(w*stars*.95,(.9,.95,1.1))
o+=col(s.vein*w*.10,B)+col(s.edge*(1-s.cover)*.55,B)
fade=np.clip((Y-150)/50,0,1)*np.clip(1-(np.abs(HX-240)-20)/16,0,1)*(1-s.wing); o=o*(1-fade[...,None])+void*fade[...,None]
np.save('o.npy',o.astype(np.float32)) if 0 else None; o+=col(s.eye*3.2,(1.0,.85,.45))+col(s.eyeglow*.45,(1.0,.62,.20)); np.savez('m.npz',eye=s.eye,glow=s.eyeglow,ring=s.ring,cover=s.cover,edge=s.edge*(1-s.cover),fade=fade)
np.save('o.npy',o.astype(np.float32)); Image.fromarray((tone(o+bloom(o)*.5)*255).astype(np.uint8)).save('a.png'); print(time.time()-t)
