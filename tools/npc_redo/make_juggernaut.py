"""The Juggernaut (DanMachi): a dinosaur fossil wearing armour. Cubes on the arc boss bones, one texel per unit. Rotations are in the preview's signs (skin_render)."""
import json, math, sys, random
import numpy as np
from PIL import Image
sys.path.insert(0,'npc_skin_guide/tools'); import skin_render as R
OUT=sys.argv[1]
H=lambda s:tuple(int(s[i:i+2],16) for i in(0,2,4))
MAT={'bone':['7c766f','a39c92','c9c3b8','e9e4da'],'plate':['4b4850','6d6972','918c93','b9b4b8'],'dark':['17141a','221e26','2f2a34','3d3744'],'claw':['4a1420','7d2230','c9c3b8','f3eee4'],'glow':['b3121c','e02a2a','ff5a4a','ffb09a']}
bones={}; cubes=[]
def bone(n,parent,pivot): bones[n]=dict(name=n,parent=parent,pivot=list(pivot),cubes=[])
def box(b,c,size,mat,rot=(0,0,0),pivot=None,**k):
    s=[max(1,round(x)) for x in size]; o=[c[i]-s[i]/2 for i in range(3)]
    q=dict(origin=o,size=s,_m=mat,_k=k,_b=b)
    if any(rot): q['rotation']=list(rot); q['pivot']=list(pivot or c)
    bones[b]['cubes'].append(q); cubes.append(q)
def limb(b,p,q,w,d,mat,ext=0,**k):
    p,q=(p,q) if q[1]>=p[1] else (q,p); v=np.array(q,float)-np.array(p,float); L=np.linalg.norm(v); n=v/L
    th=math.asin(max(-1,min(1,n[2]))); ph=math.atan2(-n[0],n[1])
    box(b,[(p[i]+q[i])/2 for i in range(3)],(w,L+ext,d),mat,(-math.degrees(th),0,-math.degrees(ph)),**k)
# ---- rig
bone('root',None,(0,0,0)); bone('body','root',(0,26,5)); bone('head','body',(0,43,-13)); bone('jaw','head',(0,41,-15))
T=[(0,27,9),(0,23,18),(0,18,27),(0,14,36),(0,13,45),(0,16,54)]
for i in range(5): bone(f'tail{i+1}','body' if i==0 else f'tail{i}',T[i])
for s,k in((1,'l'),(-1,'r')):
    bone('arm_'+k,'body',(9*s,41,-5)); bone('forearm_'+k,'arm_'+k,(14*s,31,-1)); bone('hand_'+k,'forearm_'+k,(14*s,22,-12))
    bone('leg_'+k,'root',(5.5*s,26,5)); bone('shin_'+k,'leg_'+k,(7*s,17,-4))
# ---- torso: black body, red heart, white ribs, armour over the back
box('body',(0,26,6),(9,7,9),'dark'); box('body',(0,27.5,6.5),(11,4,8),'plate',(-12,0,0),seam=1); limb('body',(0,28,5),(0,40,-5),7,8,'dark')
box('body',(0,38.5,-3),(11,10,7),'dark',(-28,0,0)); box('body',(0,33.5,-6.5),(6,7,6),'glow',(-28,0,0)); box('body',(0,33.5,-6.5),(8,2,7),'dark',(-28,0,0))
for i in range(4):
    y,z=41.5-i*3.3,-9.6+i*2.5; w=13-i*1.5
    for s in(1,-1):
        box('body',(s*w/2,y,z+3),(2,2,9),'bone',(-28,s*6,0)); box('body',(s*(w/2-2),y-.9,z-1.6),(w/2-1,2,2),'bone',(-20,s*-22,s*10))
box('body',(0,36,-11),(2,12,2),'bone',(-34,0,0))
for i,(y,z,w) in enumerate(((45,-7,15),(42,-1,13),(38,4,11),(33.5,8,9))): box('body',(0,y,z),(w,3,7),'plate',(-34-i*6,0,0),seam=1)
for i,(y,z,l) in enumerate(((46,-8,8),(45,-3,12),(41,2,11),(36,7,9),(31,10,6))): limb('body',(0,y,z),(0,y+l*.72,z+l*.7),2,3,'bone'); limb('body',(0,y+l*.6,z+l*.6),(0,y+l*1.0,z+l*1.12),1,2,'bone')
for p,q in(((0,43,-9),(0,45,-13)),): limb('body',p,q,5,5,'dark',ext=2)
box('body',(0,46,-11),(5,3,4),'bone',(20,0,0))
# ---- skull
hd=lambda *a,**k:box('head',*a,**k)
hd((0,46,-16),(10,8,8),'bone',nocrack=1); hd((0,45,-24),(7,5,10),'bone',(-5,0,0),nocrack=1); hd((0,48,-22.5),(3,2,11),'plate',(-10,0,0),nocrack=1); hd((0,43.6,-29.4),(6,4,2),'bone',nocrack=1)
hd((0,50.4,-14.5),(8,2,10),'plate',(-14,0,0),nocrack=1); hd((0,47,-14),(8,5,5),'dark')
for s in(1,-1):
    hd((s*4.4,46.8,-18.6),(3,4,5),'dark'); hd((s*4.9,46.9,-20.3),(3,2,2),'glow',eye=1); hd((s*4.7,49.4,-19.4),(3,1,7),'bone',(-10,s*8,s*-16),nocrack=1); hd((s*1.9,45.6,-30.2),(1,2,1),'dark')
    limb('head',(s*4,49,-13),(s*7,55,-3),3,3,'bone'); limb('head',(s*7,54.6,-4),(s*6.4,57,5),2,2,'bone'); limb('head',(s*5,43.4,-14),(s*8,41,-7),2,2,'bone'); limb('head',(s*5,45,-13),(s*8.5,46,-5),2,2,'bone')
    for i,l in enumerate((5,2,3,2,3)): hd((s*3,42.6-l/2,-28.6+i*2.3),(1,l,1),'bone',nocrack=1)
hd((-1,41.6,-30),(1,2,1),'bone',nocrack=1); hd((1,41.6,-30),(1,2,1),'bone',nocrack=1)
box('jaw',(0,38.6,-21.5),(6,2,13),'bone',(13,0,0),nocrack=1); box('jaw',(0,40.6,-15),(8,5,4),'dark'); box('jaw',(0,40.4,-20),(4,1,8),'glow',(10,0,0))
for s in(1,-1):
    for i,l in enumerate((4,2,3)): box('jaw',(s*2.5,39.6+l/2-1,-26+i*2.5),(1,l,1),'bone',nocrack=1)
# ---- limbs
for s,k in((1,'l'),(-1,'r')):
    a,f,h,l,n='arm_'+k,'forearm_'+k,'hand_'+k,'leg_'+k,'shin_'+k; S,E,W=(9.5*s,41,-5),(14.5*s,31,0),(14.5*s,22,-12)
    limb(a,S,E,4,4,'dark',ext=2); limb(a,(11*s,39,-4),(14.4*s,32.4,-.4),5,2,'bone')
    box(a,(11.5*s,43,-5),(9,4,10),'plate',(0,0,14*s),seam=1); box(a,(13.6*s,40,-5),(6,3,9),'bone',(0,0,26*s)); limb(a,(12*s,44,-5),(16*s,50,-1),2,2,'bone'); limb(a,(10*s,44.6,-2),(12.5*s,49,3),2,2,'bone')
    box(f,E,(5,5,5),'glow'); limb(f,E,W,4,4,'dark',ext=1); limb(f,(15*s,31.6,-1.5),(15*s,23.6,-13),5,5,'plate',seam=1); limb(f,(16*s,31,2),(18*s,35,9),2,2,'bone')
    box(h,W,(5,4,5),'bone',(-20,0,0)); box(h,(14.5*s,20.6,-12.6),(4,2,4),'glow')
    for i,x in enumerate((-2.8,0,2.8)):
        x0=14.5*s+x; z=-(i==1)*1.5; c=(x0+x*.45,17.5,-19+z); limb(h,(x0,21.4,-13),c,2,3,'dark',ext=1); limb(h,(c[0],c[1]+1,c[2]),(x0+x*.7,8.5,-21.5+z),2,4,'claw',tone=0); limb(h,(x0+x*.7,9.5,-21.5+z),(x0+x*.7,1.5,-18+z),1,3,'claw',tone=1)
    limb(h,(12.5*s,21,-12),(10*s,15,-13),1,2,'claw',tip=1)
    HP,K,AN,F=(5.5*s,26,5),(7*s,17,-4),(7*s,8,6),(7*s,2,1)
    limb(l,HP,K,6,6,'dark',ext=3); limb(l,(7.5*s,26,2),(8.5*s,18,-6),5,3,'plate',seam=1); box(l,(6.6*s,27,4),(5,5,7),'bone',(0,0,10*s))
    box(n,K,(5,4,4),'glow'); limb(n,K,AN,4,4,'dark',ext=1); limb(n,(7*s,17.6,-2.4),(7*s,9.6,6.6),5,3,'plate'); limb(n,(7*s,18.6,-6),(7.6*s,22,-9.5),2,2,'bone')
    limb(n,AN,F,3,4,'bone',ext=1); limb(n,(7*s,9,7),(7*s,13,12),2,2,'bone')
    for x in(-2.4,0,2.4): limb(n,(7*s+x*.6,2.6,0),(7*s+x*1.3,1,-6),2,2,'bone'); limb(n,(7*s+x*1.3,1.3,-5.5),(7*s+x*1.4,.8,-9),1,1,'claw')
# ---- tail
for i in range(5):
    w=7-i; limb(f'tail{i+1}',T[i],T[i+1],max(2,w-1),max(2,w-1),'dark',ext=1); m=[(T[i][j]+T[i+1][j])/2 for j in range(3)]
    d=np.array(T[i+1],float)-np.array(T[i]); up=np.array([0,d[2],-d[1]])/np.linalg.norm(d)
    limb(f'tail{i+1}',[T[i][j]+up[j]*w*.42 for j in range(3)],[m[j]+d[j]*.22+up[j]*w*.42 for j in range(3)],w,2,'bone'); t=[m[j]+up[j]*(w*.4+5-i*.5) +d[j]*.25 for j in range(3)]; limb(f'tail{i+1}',m,t,2,2,'bone')
limb('tail5',T[5],(0,21,62),2,3,'claw',tip=1); [limb('tail5',(0,16,54),(s*5,18,59),1,2,'claw',tip=1) for s in(1,-1)]
# ---- texture atlas: one rectangle per face
TW=TH=256; tex=np.zeros((TH,TW,4),np.uint8); glow=np.zeros((TH,TW,4),np.uint8); rng=random.Random(37)
faces=[]
for c in cubes:
    w,h,d=c['size']; c['uv']={}
    for f,(a,b) in dict(north=(w,h),south=(w,h),east=(d,h),west=(d,h),up=(w,d),down=(w,d)).items(): faces.append((b,a,f,c))
faces.sort(key=lambda t:(-t[0],-t[1])); x=y=row=0
for h,w,f,c in faces:
    if x+w>TW: x=0; y+=row+0; row=0
    row=max(row,h); assert y+h<=TH,'atlas full'
    pal=[H(z) for z in MAT[c['_m']]]; m=c['_m']; k=c['_k']; g=rng.randrange(1<<30); r=random.Random(g)
    for j in range(h):
        for i in range(w):
            t=2 if f in('north','south','east','west') else 3 if f=='up' else 0
            if j==0 and h>2: t=3
            if j==h-1 and h>2: t=min(t,1)
            if (i==0 or i==w-1) and w>3 and f!='up': t=max(0,t-1)
            if r.random()<.10: t=max(0,t-1)
            elif r.random()<.05: t=min(3,t+1)
            if m=='claw': t=0 if j<h*.3 else 1 if j<h*.45 else 2 if j<h*.75 else 3
            if k.get('tone')==0: t=0 if j<h*.35 else 1 if j<h*.8 else 1+(r.random()<.5)
            if k.get('tone')==1: t=1+(r.random()<.5) if j<1 else 2 if j<h*.55 else 3
            if m=='glow': t=3 if abs(i-(w-1)/2)<=.6 and abs(j-(h-1)/2)<=.6 else 2 if abs(i-(w-1)/2)<=1.6 and abs(j-(h-1)/2)<=1.6 else 1 if r.random()<.7 else 0
            if k.get('eye'): t=2 if j==0 else 1
            col=pal[t]; em=m=='glow'
            if k.get('seam') and w>4 and h>2 and (i in(1,w-2)) and 0<j<h-1 and f!='down': col=H('6d6972') if t<3 else H('918c93')
            tex[y+j,x+i]=(*col,255)
            if em: glow[y+j,x+i]=(*col,255)
    if m in('bone','plate') and not k.get('nocrack') and w>=4 and h>=3 and r.random()<.75:         # a crack, some of them with the red light behind it
        cx,cy=r.randrange(1,w-1),0; red=r.random()<.3
        for _ in range(h+2):
            if 0<=cx<w and cy<h:
                col=H('ff5a4a') if red else H('3d3744' if m=='plate' else '7c766f'); tex[y+cy,x+cx]=(*col,255)
                if red: glow[y+cy,x+cx]=(*col,255)
            cy+=1; cx+=r.choice((-1,0,1))
    c['uv'][f]=dict(uv=[x,y],uv_size=[w,h]); x+=w
print('cubes',len(cubes),'faces',len(faces),'atlas used',y+row)
for b in bones.values():
    if b['parent'] is None: del b['parent']
    b['cubes']=[{k:v for k,v in c.items() if k[0]!='_'} for c in b['cubes']]
json.dump({"format_version":"1.12.0","minecraft:geometry":[{"description":{"identifier":"geometry.arc_juggernaut","texture_width":TW,"texture_height":TH,"visible_bounds_width":6,"visible_bounds_height":5,"visible_bounds_offset":[0,2,0]},"bones":list(bones.values())}]},open(OUT+'/arc_juggernaut.geo.json','w'),indent=1)
Image.fromarray(tex).save(OUT+'/arc_juggernaut.png'); Image.fromarray(glow).save(OUT+'/arc_juggernaut_glow.png')
q=R.geo_quads(OUT+'/arc_juggernaut.geo.json',Image.fromarray(tex))
pl=R.skin_quads(Image.open('src/main/resources/assets/anime_multiverse/textures/entity/playermodel/bc_asta.png')) if 0 else R.skin_quads(Image.open('npc_skin_guide/examples/asta.png'))
pl=[(P+np.array((-27,0,-6)),*r) for P,*r in pl]
V=[('front',0,6,74,(-8,28,0)),('three',38,14,92,(3,27,8)),('side',90,6,94,(0,28,14)),('back',205,16,72,(0,28,8))]
ims=[R.draw(q+(pl if n=='front' else []),yw,p,12,size=(w,64),center=c) for n,yw,p,w,c in V]
from PIL import ImageDraw,ImageFont
F=lambda n: ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',n)
W=max(ims[0].width+ims[1].width,ims[2].width+ims[3].width)+12; h=ims[0].height; o=Image.new('RGB',(W,h*2+112),(24,26,32)); d=ImageDraw.Draw(o)
d.text((18,14),'The Juggernaut',font=F(40),fill='white'); d.text((18,64),'The Dungeon sends it when you stay on one floor too long. About 3.5 blocks tall with its horns (player for size).',font=F(20),fill=(190,195,205))
for i,(x,y,t) in enumerate(((0,100,'Front'),(ims[0].width+12,100,'Three-quarter'),(0,h+112,'Side'),(ims[2].width+12,h+112,'Back'))): o.paste(ims[i],(x,y)); d.text((x+14,y+10),t,font=F(20),fill=(255,130,110))
o.save(OUT+'/look.png')
