"""reads Bedrock geo + clips the way the mod's GeoDraw does (file frame x,y up,-z front) and gives posed quads in Blender's frame (x, -y front, z up)"""
import json, math, numpy as np
def Rf(r):
    x,y,z=[math.radians(a) for a in r]; cx,sx,cy,sy,cz,sz=math.cos(x),math.sin(x),math.cos(y),math.sin(y),math.cos(z),math.sin(z)
    return np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])@np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]])@np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]])
def load(p):
    g=json.load(open(p))['minecraft:geometry'][0]; d=g['description']; return g['bones'],d['texture_width'],d['texture_height']
def clips(p): return json.load(open(p))['animations']
def sample(tr,t,fill):
    if tr is None: return None
    if isinstance(tr,(int,float)): return [tr]*3
    if isinstance(tr,list): return tr
    k=sorted((float(a),b if isinstance(b,list) else b.get('post',b.get('vector'))) for a,b in tr.items())
    if t<=k[0][0]: return k[0][1]
    for (a,p),(b,q) in zip(k,k[1:]):
        if t<=b: f=(t-a)/max(b-a,1e-6); return [u+(v-u)*f for u,v in zip(p,q)]
    return k[-1][1]
CORN={'east':((0,1,1),(0,1,0),(0,0,0),(0,0,1)),'north':((0,1,0),(1,1,0),(1,0,0),(0,0,0)),'west':((1,1,0),(1,1,1),(1,0,1),(1,0,0)),'south':((1,1,1),(0,1,1),(0,0,1),(1,0,1)),'up':((0,1,1),(1,1,1),(1,1,0),(0,1,0)),'down':((0,0,0),(1,0,0),(1,0,1),(0,0,1))}  # picture corners: tl tr br bl
def pose(bones,clip=None,t=0):
    """list of (4 points in Blender's frame, uv rect x0 y0 x1 y1, bone)"""
    M={}; out=[]; an=(clip or {}).get('bones',{}); L=(clip or {}).get('animation_length',1); t=t%L if clip and clip.get('loop') else min(t,L)
    for b in bones:
        pv=np.array(b['pivot'],float); r=np.array(b.get('rotation',[0,0,0]),float); a=an.get(b['name'],{}); q=sample(a.get('rotation'),t,0); o=sample(a.get('position'),t,0); s=sample(a.get('scale'),t,1)
        if q is not None: r=r+q
        A=Rf(r)
        if s is not None: A=A@np.diag(s)
        T=pv+(np.array(o) if o is not None else 0)-A@pv
        if b.get('parent') in M: PA,PT=M[b['parent']]; T=PA@T+PT; A=PA@A
        M[b['name']]=(A,T)
        for c in b.get('cubes',[]):
            o=np.array(c['origin'],float); z=np.array(c['size'],float); i=c.get('inflate',0); o=o-i; z=z+2*i; C=Rf(c['rotation']) if 'rotation' in c else None; cp=np.array(c.get('pivot',pv),float)
            for n,f in (c['uv'] if isinstance(c['uv'],dict) else {}).items():
                Q=[]
                for k in CORN[n]:
                    p=o+z*np.array(k)
                    if C is not None: p=C@(p-cp)+cp
                    p=A@p+T; Q.append((p[0],p[2],p[1]))
                (u,v),(w,h)=f['uv'],f['uv_size']
                if n=='down': v,h=v+h,-h
                out.append((Q,(u,v,u+w,v+h),b['name']))
    return out
