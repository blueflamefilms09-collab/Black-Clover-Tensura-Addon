# Black Asta, own blocky design: black that runs over the right half of the player (skin overlay), veins over the chest, tongues under the right eye, one horn and one torn wing on the right.
# python3 form.py -> form/black_form.png (overlay, alpha = order), form/black_form_lip.png, form/black_form_parts.png + .geo.json (cubes), form/parts.txt (for the film)
import json, math, numpy as np
from PIL import Image
rs=np.random.RandomState(11); B=[(12,9,11),(18,14,17),(26,20,24),(38,30,35)]; RED=(196,22,34); WINE=(96,10,20)
S=2; ov=np.zeros((64*S,64*S,4),np.uint8); lip=ov.copy()             # twice as fine as the skin, else the veins are lumps
def dot(x,y,d,c=None):                                   # d = way from the hand, 0..1: the higher, the later it turns black
    a=int(255*(1-.58*max(0,min(1,d)))); ov[y,x]=(*(c or (B[0] if rs.rand()<.86 else B[1])),a); lip[y,x]=(*RED,a)
def strip(u0,v0,w,h,dd,i,j):                             # the four sides of a part unrolled: his right, front, left, back
    return u0*S+int(i)%(2*(w+dd)*S),(v0+dd)*S+max(0,min(h*S-1,int(j)))
def vein(box,pts,d0,d1,thick):                            # a black vein, drawn round: as thick going down as going across; its end a point
                            # a black vein: thick at its root, a point at its end
    n=60; P0=np.array(pts,float)
    for k in range(n):
        f=k/(n-1); q=f*(len(P0)-1); i=min(len(P0)-2,int(q)); g=q-i; g=g*g*(3-2*g); x,y=P0[i]*(1-g)+P0[i+1]*g; r=thick*(1-f)**.7
        for e in range(max(1,int(round(r)))): dot(*strip(*box,x+(e if e%2 else 0),y+(0 if e%2 else e/2)),d0+(d1-d0)*f)
arm=(40,16,4,12,4); body=(16,16,8,12,4); head=(0,0,8,8,8)
for y in range(16*S,32*S):
    for x in range(40*S,56*S): dot(x,y,.34*(1-(y/S-20)/12))
for j in range(24):                                      # the shoulder is black, its rim runs out in flames
    for i in range(-8,8+8):
        edge=8+(5,3,6,2,4,1,2,0)[j//1] if j<8 else 0
        if j<8 and i<edge and i>=-(6 if j<5 else 3): dot(*strip(*body,i,j),.36+.10*max(0,i-6)/8)
for x in range(8): 
    for y in range(8): dot(20*S+x,16*S+y,.36+.01*x)
# they run from the shoulder over collarbone and chest, down and across, each fork a point
vein(body,[(12,1),(16,3),(20,2),(23,4)],.42,.62,2.2); vein(body,[(10,4),(13,7),(17,8),(19,12),(22,13)],.42,.68,2.6); vein(body,[(9,6),(11,11),(14,14),(15,19)],.44,.70,2.4); vein(body,[(7,7),(7,13),(10,17),(9,22)],.44,.70,2.2); vein(body,[(15,8),(18,5),(20,6)],.55,.64,1.2); vein(body,[(13,13),(17,15),(18,18)],.60,.69,1.2)
vein(body,[(-3,2),(-7,4),(-10,3),(-14,6)],.42,.62,2.6); vein(body,[(-3,6),(-6,10),(-10,10),(-12,14)],.44,.66,2.6)
for i in range(16):                                      # the hair on his right: top, side and back
    for j in range(16):
        if i<8-((j//2)%2): dot(8*S+i,j,.60+.02*i)
for j in range(16):
    for i in range(16):
        if j<8+(i//2)%2*2: dot(i,8*S+j,.60+.01*j)
        if i>7+(j//2)%2 and j<11+(i//2)%2*2: dot(24*S+i,8*S+j,.62+.01*j)
for i in range(8):
    for j in range((5,4,6,3,4,2,3,2)[i]): dot(8*S+i,8*S+j,.64+.02*j)      # strands over the brow
vein(head,[(20,10),(18,12),(20,14),(18,15.9)],.74,.90,2.4); vein(head,[(17,9),(16,12),(17,14)],.74,.86,1.6)      # the tongues from the eye down the cheek
for x in range(2):
    for y in range(2): dot(10*S+x,12*S+y,.70,(236,30,38) if x==0 else (40,4,8)); lip[12*S+y,10*S+x]=(*RED,120)
cubes=[]; P=np.zeros((256,256,4),np.uint8); X=Y=H=0
def cube(bone,x,y,z,w,h,d,kind):
    global X,Y,H
    W,HH,D=(max(1,math.ceil(q-.01)) for q in (w,h,d)); tw,th=2*(W+D),D+HH
    if X+tw>256: X,Y,H=0,Y+H,0
    assert Y+th<=256; u,v=X,Y; X+=tw; H=max(H,th); cubes.append((bone,x,y,z,w,h,d,u,v,W,HH,D))
    for j in range(th):
        for i in range(tw):
            if j<D and (i<D or i>=D+2*W): continue
            q=rs.rand(); c=B[0] if q<.5 else B[1] if q<.8 else B[2]
            if kind=='bone': c=B[2] if q<.6 else B[1] if q<.9 else B[3]
            if kind=='skin' and (i%2==0) and q<.5: c=(7,5,6)
            if kind=='horn' and j>=D and (j-D)%3==2: c=B[2]
            P[v+j,u+i]=(*c,255)
# the horn: from the right side of the head, out, up and in again
for a in [(3,5,-1.6,3,3,3.2),(4.8,6.8,-1.3,2.7,3,2.6),(5.9,9.2,-1,2.1,3,2),(5.5,11.6,-.7,1.6,2.6,1.5),(4.4,13.5,-.45,1.3,2,1.1),(3.4,14.9,-.3,1.1,1.3,.8)]: cube('horn',*a,'horn')
# the wing: three limbs, each with its bone on top and torn slabs below
def limb(bone,spar,at,w,top):                                                 # the bone on top, below it one torn sheet, cut out of the picture like the wings of the bat
    global X,Y,H
    for x,y,W,h in spar: cube(bone,x,y,-.7,W,h,1.4,'bone')
    h=30; X,Y,H=0,Y+H,0; u,v=X,Y; H=h+1; cubes.append((bone,-.5,top-h,-.1,w,h,.2,u,v,w,h,1))
    for q,l,wide,lean in at:                                                  # one long feather each: narrow at the root, a point at its end, air between them; red only at the root
        for j in range(int(l)):
            f=j/l; half=wide/2*min(1,.55+2.2*f)*(1-max(0,f-.45)/.55)**.8; mid=q+lean*j+rs.uniform(-.12,.12)
            for i in range(w):
                if abs(i+.5-mid)>max(.5,half): continue
                c=RED if j<3 and rs.rand()<.6 else WINE if j<6 and rs.rand()<.5 else B[2] if abs(i+.5-mid)<.5 and f<.8 else B[0] if rs.rand()<.8 else B[1]
                for z in (u+1+i,u+2+w+w-1-i): P[v+1+j,z]=(*c,255)
limb('wing1',[(-.5,-1,3.5,2.2),(2.5,.6,4,2),(6,2.2,4.6,2)],[(1.6,14,2.6,.02),(5.4,19,2.8,.06),(9.2,23,2.8,.12)],13,3.0)
limb('wing2',[(0,0,4,1.9),(3.6,1,4,1.7),(7.2,1.8,3.6,1.6),(-.9,1.5,1.7,2.4),(-.4,3.7,1,1.6)],[(2,25,3,.12),(6,27,3,.17),(9.8,27,2.8,.24)],18,2.4)
limb('wing3',[(0,0,3.6,1.5),(3.2,-1,3.2,1.3),(6,-2.5,2.6,1.2),(8.2,-4.3,2,1.1)],[(1.5,26,2.8,.32),(4.8,24,2.6,.42),(7.6,19,2.4,.55)],20,1.0)
open('form/parts.txt','w').write('\n'.join(' '.join(map(str,c)) for c in cubes))
Image.fromarray(ov).save('form/black_form.png'); Image.fromarray(lip).save('form/black_form_lip.png'); Image.fromarray(P).save('form/black_form_parts.png')
base={'horn':(0,0,0),'wing1':(2,-3,-2.4),'wing2':(12.5,.2,-2.4),'wing3':(23,2.8,-2.4)}; par={'horn':'head','wing1':'body','wing2':'wing1','wing3':'wing2'}; r=lambda q:round(q,3)
bones=[{'name':b,'parent':par[b],'pivot':[r(-o[0]),r(24+o[1]),r(-o[2])],'cubes':[{'origin':[r(-(o[0]+c[1]+c[4])),r(24+o[1]+c[2]),r(-(o[2]+c[3]+c[6]))],'size':[c[4],c[5],c[6]],'uv':[c[7],c[8]]} for c in cubes if c[0]==b]} for b,o in base.items()]
json.dump({'format_version':'1.12.0','minecraft:geometry':[{'description':{'identifier':'geometry.black_form_parts','texture_width':256,'texture_height':256,'visible_bounds_width':5,'visible_bounds_height':4,'visible_bounds_offset':[0,1.25,0]},'bones':bones}]},open('form/black_form_parts.geo.json','w'),indent=1)
print(len(cubes),'cubes',len(cubes)*6,'faces, sheet used to',Y+H)
