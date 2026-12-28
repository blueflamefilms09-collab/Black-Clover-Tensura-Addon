"""A follower's look as wearable armour. quads(id) -> [(slot, quad, info)] in the space of skin_render; slot = head body legs feet."""
import sys,os,glob,colorsys; import numpy as np; from PIL import Image
D=os.path.dirname(os.path.abspath(__file__)); RR=os.path.abspath(os.path.join(D,'..','..','..')); sys.path[:0]=[D,RR+'/npc_skin_guide/tools',RR+'/tools/armour']
from look import load; from skin_render import faces,box_uv,PARTS,skin_quads,draw
T=RR+'/src/main/resources/assets/anime_multiverse/textures/entity/gacha/look/'
PIV=[(-5,22,0),(5,22,0),(-1.9,12,0),(1.9,12,0),(0,24,0),(0,24,0)]
HAIR={'hair','locks','braid','braids','beard','moustache','curl','curls','bun','mane','nape','fringe','tail','wisps'}
from picks import KEEP,DROP,BAND,SHIFT
hexs=lambda im:{tuple(c[:3]) for c in np.asarray(im.convert('RGBA')).reshape(-1,4) if c[3]>200}
def near(c,pal,t):
    a=np.array(list(pal),float); return np.min(np.abs(a-np.array(c[:3],float)).sum(1))<=t
def clusters(qs):
    """quads that share corners belong to one piece"""
    par=list(range(len(qs)))
    def f(i):
        while par[i]!=i: par[i]=par[par[i]]; i=par[i]
        return i
    seen={}
    for i,q in enumerate(qs):
        for p in q['v']:
            k=tuple(round(x*16,2) for x in p[:3]); j=seen.setdefault(k,i); par[f(i)]=f(j)
    out={}
    for i in range(len(qs)): out.setdefault(f(i),[]).append(i)
    return list(out.values())
def quad(q,limb,tex,slim):
    pv=np.array(PIV[limb],float); W,H=tex.shape[1],tex.shape[0]; v=[]
    for x,y,z,a,b in q['v']:
        x,y,z=x*16,y*16,z*16
        if slim and limb<2: s=1 if limb==0 else -1; x=s*(1+(s*x-1)*4/3)
        v.append((pv+np.array([x,-y,z]),a*W,b*H))
    i=1 if abs(v[1][1]-v[0][1])>=abs(v[1][2]-v[0][2]) else 3; j=4-i; n=np.array([q['n'][0],-q['n'][1],q['n'][2]])
    return (v[0][0],v[i][0]-v[0][0],v[j][0]-v[0][0],n,tex,(v[0][1],v[0][2],v[i][1]-v[0][1],v[j][2]-v[0][2]))
def follower(id):
    L=load(id); tex=np.asarray(Image.open(T+id+'_look.png').convert('RGBA')); sk=Image.open(T+id+'.png').convert('RGBA'); hair=hexs(sk.crop((8,0,16,8))); out=[]; heads=[]
    by={}
    for q in L['quads']: by.setdefault(q['g'],[]).append(q)
    for g,qs in by.items():
        G=L['groups'][g]; limb=G['limb']; name=G['name']
        if G['held']: continue
        for c in clusters(qs):
            col=[]
            for i in c:
                _,_,_,_,_,(u,v,w,h)=quad(qs[i],limb,tex,False)
                col.append(tex[int(np.clip(v+h/2,0,tex.shape[0]-1)),int(np.clip(u+w/2,0,tex.shape[1]-1))])
            ishair=limb==4 and (name in HAIR or np.mean([near(p,hair,30) for p in col])>.6)
            if limb==4 and name in KEEP.get(id,()): ishair=False
            if limb==4 and name=='' and min(c) in DROP.get(id,()): ishair=True
            P=np.concatenate([[PIV[limb]+np.array([p[0]*16,-p[1]*16,p[2]*16]) for p in qs[i]['v']] for i in c]); lo,hi=P.min(0),P.max(0)
            slot='head' if limb==4 else 'body' if limb in(0,1,5) else ('feet' if hi[1]<=6.2 else 'legs')
            for i in c: out.append(dict(slot=slot,limb=limb,name=name,hair=ishair,g=g,box=(lo,hi),q=quad(qs[i],limb,tex,L['slim']),c=(g,min(c)),src=qs[i]))
    if id in SHIFT: out=[dict(p,q=(p['q'][0]+np.array([0,SHIFT[id],0]),*p['q'][1:])) if p['limb']==4 else p for p in out]
    return L,sk,out
TOL={'eclipse_queen':80,'sunpetal_cleric':85,'tempest_dancer':50,'verdant_oracle':50,'grace_of_the_first_dawn':40,'heavenpiercer':50,'starforge_artificer':40,'tempest_archon':45,'ember_archmage':45}; SOLID={'fenrir','winterfang','primordial_dragon','obsidian_juggernaut','clockwork','world_tree_guardian','stonehide','titan_of_ash'}; FULL={'fenrir','winterfang','primordial_dragon','obsidian_juggernaut','clockwork'}
def cloth(sk,slim,boot,id=''):
    """the painted clothes as shells, bare skin left open"""
    skin=hexs(sk.crop((16,0,24,8))); a=np.asarray(sk).copy(); out=[]
    for n,(o,s,uv,ouv,inf) in PARTS.items():
        if n=='head':
            if id in FULL:
                t=np.asarray(sk)
                for (u,v),i in ((uv,.56),(ouv,.68)): out+=[('head',(*q,t,box_uv(u,v,(8,8,8))[f])) for f,q in faces(o,s,i).items()]
            continue
        w=3 if slim and n[:3]=='arm' else s[0]
        for (u,v),i in ((uv,.3),(ouv,.55)):
            t=a.copy()
            for f,(x,y,ww,h) in box_uv(u,v,(w,12,4)).items():
                for Y in range(y,y+h):
                    for X in range(x,x+ww):
                        if id not in SOLID and t[Y,X,3] and near(t[Y,X],skin,TOL.get(id,24)): t[Y,X,3]=0
            for f,q in faces(o,s,i).items():
                x,y,ww,h=box_uv(u,v,(w,12,4))[f]
                if n[:3]!='leg': out.append(('body',(*q,t,(x,y,ww,h)))); continue
                P,U,V,N=q
                if f=='top': out.append(('legs',(*q,t,(x,y,ww,h))))
                elif f=='bottom': out.append(('feet',(*q,t,(x,y,ww,h))))
                else: k=(12-boot)/12; out.append(('legs',(P,U,V*k,N,t,(x,y,ww,12-boot)))); out.append(('feet',(P+V*k,U,V*(1-k),N,t,(x,y+12-boot,ww,boot))))
    return out

def band(id):
    """a circlet one pixel high in the set's trim, a gem on the brow"""
    trim,gem=BAND[id]; from skin_kit import ramp; r=[ramp(trim)[k] for k in (1,2,3)]; g=ramp(gem)[3]; t=np.zeros((1,40,4),np.uint8)
    for x in range(40): t[0,x]=(*r[(x*7%5)%3],255)
    t[0,11]=t[0,12]=(*g,255); out=[]
    for f,(P,U,V,N) in faces((-4,29.4,-4),(8,.2,8),.62).items(): out.append(('head',(P,U,V,N,t,{'right':(0,0,8,1),'front':(8,0,8,1),'left':(16,0,8,1),'back':(24,0,8,1),'top':(0,0,8,1),'bottom':(0,0,8,1)}[f])))
    return [q for q in out if abs(q[1][3][1])<.5]
def armour(id,boot=5):
    L,sk,ps=follower(id); return [(p['slot'],p['q']) for p in ps if not p['hair']]+cloth(sk,L['slim'],boot,id)+(band(id) if id in BAND else [])
