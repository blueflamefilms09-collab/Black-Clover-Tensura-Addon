"""the first Rouge (tools/gen_rouge_cat.py) as a geo file, so that she stands in the same light"""
import sys,json; sys.dont_write_bytecode=True; R='/home/user/Black-Clover-Tensura-Addon/'; sys.path.insert(0,R+'tools')
from gen_rouge_cat import PARTS,faces; import math,shutil,os
O=os.path.dirname(os.path.abspath(__file__)); P={}; B=[]; T=dict(top='up',bottom='down',front='north',back='south',west='west',east='east')
for n,par,pv,r,bx in PARTS:
    o=P.get(par,(0,0,0)); a=[o[i]+pv[i] for i in range(3)]; P[n]=a; f=lambda x,y,z:[-(a[0]+x),24-(a[1]+y),a[2]+z]; cs=[]
    for u,v,x,y,z,w,h,d,mi,mat in bx:
        q=f(x+w,y+h,z); cs.append(dict(origin=q,size=[w,h,d],uv={T[k]:dict(uv=[s[0],s[1]],uv_size=[s[2],s[3]]) for k,s in faces(u,v,*[math.ceil(t) for t in(w,h,d)]).items()}))
    B.append(dict(name=n,pivot=f(0,0,0),rotation=[-math.degrees(r[0]),-math.degrees(r[1]),math.degrees(r[2])],cubes=cs,**({'parent':par} if par else {})))
json.dump({'minecraft:geometry':[dict(description=dict(texture_width=32,texture_height=32),bones=B)]},open(O+'/shots/old.geo.json','w')); shutil.copy(R+'src/main/resources/assets/anime_multiverse/textures/entity/rouge_cat.png',O+'/shots/old.png')
