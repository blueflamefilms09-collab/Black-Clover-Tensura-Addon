"""Where a wide weapon is held in your own view so that its whole head is on a 16:9 screen: prints (id, scale now, scale that fits, `fpgrip` for FP in port_all.py, head x0 x1 y0 y1, nearest depth).
Run from the repo root: python3 -B tools/weaponkit/first_person_fit.py [ids]"""
import sys,json,math,itertools,numpy as np
from multiprocessing import Pool
sys.path.insert(0,'tools/weapon_grip'); import grip_lib as L, preview_grip as G
A='src/main/resources/assets/anime_multiverse/'
IDS='doom_hammer familia_smiths_mace mjolnir sage_forge_hammer starsplitter_hammer the_legacy the_librarians_maul time_hammer vanguard_hammer vassal_hammer'.split() if len(sys.argv) < 2 else sys.argv[1].split(',')
f=1/math.tan(math.radians(35))
def fit(i):
    pl,_,_,q=G.read_quads(A+'weapon_meshes/%s.txt'%i); b0=L.read_display(json.load(open(A+'models/item/%s.json'%i)),'firstperson_righthand')
    M=np.concatenate([x[1][:,:3] for x in q if x[0]==0]); M=np.unique(M.round(1),axis=0); box=[v for k in range(3) for v in (M[:,k].min(),M[:,k].max())]; K=box[3]-box[2]; c=box[2]+K*.62; h=M[:,1]>c
    g=[tuple(map(float,l.split()[1:])) for l in open(A+'weapon_meshes/%s.txt'%i) if l.startswith('gripxyz')][0]
    C=np.array([L.cube_point(pl,*m) for m in M])
    for s in np.arange(min(b0[2],.56),.2,-.02):
        b=(b0[0],b0[1],round(float(s),3)); t=L.fp_target(b,False); best=None
        e=[np.array(L.camera(b,False,v)) for v in ((0,0,0),(1,0,0),(0,1,0),(0,0,1))]; B=np.array([e[1]-e[0],e[2]-e[0],e[3]-e[0]])
        P0=C@B+e[0]
        for a,y,z in itertools.product((0,.1,.2,.3,.4),(0,.05,.1,.15,.2,.25,.3),np.arange(0,.85,.05)):
            p=(g[0]+a*K,g[1]+y*K,g[2]-z*K); d=np.array(L.shift_for(pl,p,t)); P=P0+d@B; Z=-P[:,2]
            if Z.min()<.3: continue
            X=P[:,0]/Z*f/(16/9); Y=P[:,1]/Z*f
            if X[h].min()<.22 or X[h].max()>.97 or Y[h].max()>.85 or Y[h].min()<-.72: continue
            if L.fp_share(pl,box,d,b,False)<1: continue
            cost=a*1.5+y+z
            if best is None or cost<best[0]: best=(cost,p,(X[h].min(),X[h].max(),Y[h].min(),Y[h].max(),Z.min()))
        if best: return i,b0[2],b[2],[round(float(v),2) for v in best[1]],[round(float(v),2) for v in best[2]]
    return i,None
if __name__=='__main__':
    with Pool(4) as p:
        for r in p.imap(fit,IDS): print(r,flush=True)
