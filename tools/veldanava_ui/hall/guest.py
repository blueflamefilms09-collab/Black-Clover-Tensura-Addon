"""The guests of the hall (Miren, Asta, Noelle): their owner-approved skins and models as parts that move, light of the hall painted on.
guest.py <folder with the front.png of an EMPTY=1 render, after comp.py>: writes guests.png, desk.png (the throne without the dragon, only the piece that differs) and veldanava_menu/guests.bin (same form as parts.bin)
Per guest: head, face (eyes open), lid (eyes shut), body, arm0/1, fore0/1, tail0/1 (hair that swings), card0-4 (Miren), at (the joints). Part space = hall space: x right, y away, z up, zero in the joint."""
import sys, os, struct, numpy as np
from PIL import Image
H=os.path.dirname(os.path.abspath(__file__)); ROOT=H+'/../../../'; sys.path.insert(0,ROOT+'npc_skin_guide/tools'); import skin_render as r
A=ROOT+'src/main/resources/assets/anime_multiverse/'; X=ROOT+'npc_skin_guide/examples/'; K=.3; I=lambda p:Image.open(p).convert('RGBA')
def closed(im,x,y,k,rows,lash,skin):      # the eyes shut: skin over them, one dark line where the lids meet
    im=im.copy(); p=im.load()
    for i in range(8*k):
        c=skin(i)
        if c is None: continue
        for j in rows: p[x+i,y+j]=c
        p[x+i,y+rows[-1]]=lash
    return im
G={}
def skin(name,slim,geo,tail):
    im=I(X+name+'.png');
    def parts(a):
        out={}
        for n in r.PARTS:
            keep={n:r.PARTS[n]}; old=dict(r.PARTS); r.PARTS.clear(); r.PARTS.update(keep); out[n]=r.skin_quads(a,slim); r.PARTS.clear(); r.PARTS.update(old)
        return out
    P=parts(im); px=im.load(); lash=px[9,8+3] if name=='noelle' else (58,58,72,255)
    eyes=[i for i in range(8) if i in(1,2,5,6)]; shut=closed(im,8,8,1,(4,5),lash,lambda i:px[8+i,8+6] if i in eyes else None); sp=shut.load()
    for i in eyes:
        for j in(4,5): sp[40+i,8+j]=(0,0,0,0) if px[40+i,8+j][3] and i in(1,2,5,6) else px[40+i,8+j]
    S=parts(shut); front=lambda f:f[3][2]<-.9; e=r.geo_quads(X+f'pmx_{name}_{geo}.geo.json',I(X+f'pmx_{name}_{geo}.png'))
    d={'head':[f for f in P['head'] if not front(f)],'face':[f for f in P['head'] if front(f)],'lid':[f for f in S['head'] if front(f)],'body':P['body']}
    if tail: d['tail0']=[f for f in e if f[0][0]<0]; d['tail1']=[f for f in e if f[0][0]>=0]
    else: d['head']+=e
    for s,n in enumerate(('arm_r','arm_l')):
        for f in P[n]:
            p,U,V,N,t,(u,v,w,h)=f
            if abs(N[1])>.5: d.setdefault(('arm' if N[1]>0 else 'fore')+str(s),[]).append(f); continue
            d.setdefault(f'arm{s}',[]).append((p,U,V*7/12,N,t,(u,v,w,h*7/12))); d.setdefault(f'fore{s}',[]).append((p+V*5/12,U,V*7/12,N,t,(u,v+h*5/12,w,h*7/12)))      # both reach over the elbow: no gap when it bends
    G[name]=(d,dict(head=(0,24,0),arm=(5,22,0),fore=(5.7,18,0),tail=(6,29,.5)))
def miren():
    g=A+'geo/entity/summon_miren_new.geo.json'; im=I(A+'textures/entity/summon_miren_new.png'); import json; B=[b['name'] for b in json.load(open(g))['minecraft:geometry'][0]['bones']]
    q=lambda *n,a=im:r.geo_quads(g,a,[b for b in B if b not in n]); px=im.load(); shut=closed(im,0,26,2,(8,9,10),(0x26,0x1b,0x20,255),lambda i:px[i,26+11] if i in(2,3,4,5,10,11,12,13) else None)
    face=lambda f:f[3][2]<-.99 and abs(np.linalg.norm(f[1])-8)<.01 and abs(np.linalg.norm(f[2])-8)<.01; h=q('head')
    d={'head':[f for f in h if not face(f)]+q('hairb1','hairb2','hairb3'),'face':[f for f in h if face(f)],'lid':[f for f in q('head',a=shut) if face(f)],'body':q('body','skirt',*[b for b in B if b.startswith('cape')])}
    for s,n in enumerate('rl'): d[f'arm{s}']=q('arm_'+n); d[f'fore{s}']=q(f'arm_{n}_low'); d[f'tail{s}']=q(f'hairs_{n}1',f'hairs_{n}2')
    for i in range(5): d[f'card{i}']=q(f'seal{i+1}')
    G['miren']=(d,dict(head=(0,24,0),arm=(4.6,22.4,0),fore=(5.6,17.6,0),tail=(4.3,28,-2.6)))
CARD=[(-9.53,19,-8),(-5.5,19,-9.46),(0,19,-10),(5.5,19,-9.46),(9.53,19,-8)]
miren(); skin('asta',False,'spikes',False); skin('noelle',True,'tails',True)
def light(N,py,part):
    n=np.array(N)/np.linalg.norm(N); c=np.array([.42,.46,.60])+.50*max(0,-n[2])*np.array([1,.95,.90])+np.array([.30,.46,.85])*max(0,n[1]*.8+n[2]*.6)+abs(n[0])*np.array([.10,.18,.36])+max(0,-n[1])*np.array([.10,.03,-.08])
    return c*(1 if part in('head','face','lid') else np.interp(py,[11,22,22.4,24],[.62,.95,.72,.72] if part=='body' else [.72,1,1,1]))
W=512; tiles=[]; quads=[]
for g,(d,at) in G.items():
    for part,fs in d.items():
        b=part.rstrip('01234'); s=-1 if part.endswith('0') else 1; pv=np.array(CARD[int(part[-1])] if b=='card' else (0,24,0) if b in('head','face','lid') else (0,12,0) if b=='body' else (s*at[b][0],*at[b][1:]),float); keep=[]
        for p,U,V,N,t,(u,v,w,h) in fs:
            x0,x1=sorted((u,u+w)); y0,y1=sorted((v,v+h)); a,c,e,f=int(np.floor(x0+1e-6)),int(np.floor(y0+1e-6)),int(np.ceil(x1-1e-6)),int(np.ceil(y1-1e-6))
            if e<=a or f<=c: continue
            im=np.array(t[c:f,a:e],float); 
            if not (im[...,3]>25).any(): continue
            if w<0: im=im[:,::-1]
            if h<0: im=im[::-1]
            for j in range(im.shape[0]): im[j,:,:3]*=light(N,p[1]+V[1]*(j+.5)/im.shape[0],b)
            im[...,3]=(im[...,3]>25)*255; im=im.clip(0,255).round().astype('uint8'); u0,v0=(x0-a,y0-c); keep.append(([p,p+V,p+U+V,p+U],np.cross(U,V)@N<0,pv,len(tiles),(u0,v0,u0+abs(w),v0+abs(h)))); tiles.append(im)
        quads.append((g+'.'+part,keep))
# pack: one pixel of its own colour around every piece, the same pieces once
same={}; place={}; order=sorted(range(len(tiles)),key=lambda i:-tiles[i].shape[0]); x=y=sh=0
for i in order:
    k=(tiles[i].shape,tiles[i].tobytes())
    if k in same: place[i]=place[same[k]]; continue
    same[k]=i; h,w=tiles[i].shape[:2]
    if x+w+2>W: x=0; y+=sh; sh=0
    place[i]=(x+1,y+1); x+=w+2; sh=max(sh,h+2)
HT=-(-(y+sh)//64)*64; at=np.zeros((HT,W,4),'uint8')
for i in same.values(): a,b=place[i]; h,w=tiles[i].shape[:2]; at[b-1:b+h+1,a-1:a+w+1]=np.pad(tiles[i],((1,1),(1,1),(0,0)),'edge')
OUT=A+'textures/gui/veldanava_menu/'; Image.fromarray(at).save(OUT+'guests.png',optimize=True)
D=(760,472,1288,912); im=Image.open(sys.argv[1]+'/front.png').crop(D); im.save(OUT+'desk.png',optimize=True); open(OUT+'desk.png.mcmeta','w').write(open(OUT+'front.png.mcmeta').read())
with open(A+'veldanava_menu/guests.bin','wb') as f:
    f.write(struct.pack('>i',len(quads)+len(G)))
    name=lambda n:f.write(struct.pack('>H',len(n))+n.encode())
    for n,q in quads:
        name(n); f.write(struct.pack('>i',len(q)))
        for P,turned,pv,i,(u0,v0,u1,v1) in q:
            a,b=place[i]; e=.02; Q=list(zip(P,((u0+e,v0+e),(u0+e,v1-e),(u1-e,v1-e),(u1-e,v0+e)))); Q=Q[::-1] if turned else Q      # undersides run the other way round
            for p,(u,v) in Q: t=(p-pv)*K; f.write(struct.pack('>5f',t[0],t[2],t[1],(a+u)/W,(b+v)/HT))
    for g,(d,j) in G.items():          # the joints, 3 numbers each: neck, shoulder, elbow from the shoulder, hair from the neck; one square of 20 numbers
        P=[np.array(j['head'],float)-(0,12,0),np.array(j['arm'],float)-(0,12,0),np.array(j['fore'],float)-j['arm'],np.array(j['tail'],float)-j['head']]; v=[c for p in P for c in(p[0]*K,p[2]*K,p[1]*K)]; name(g+'.at'); f.write(struct.pack('>i',1)+struct.pack('>20f',*v,*[0]*(20-len(v))))
print({g:sum(len(q) for n,q in quads if n.startswith(g+'.')) for g in G},at.shape,[os.path.getsize(p)//1024 for p in(OUT+'guests.png',OUT+'desk.png',A+'veldanava_menu/guests.bin')],'KB')
