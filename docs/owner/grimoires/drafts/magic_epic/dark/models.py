import sys; sys.path.insert(0,'/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib
def ramp(s): return np.array([[int(h[i:i+2],16) for i in (0,2,4)] for h in s.split()],float)
R['ink']=ramp('030304 06070A 0A0C0F 101418 1A2026 48545C')
R['claw']=ramp('12161A 303A42 6E7A80 B8BDB8 F0E9DA')
R['ember']=ramp('4A1606 8E3208 D86414 FF9A34 FFD080 FFF0C8')
R['turf']=ramp('33501C 426424 537C32 628C3E 749E4E')
R['soil']=ramp('4A3020 5E4230 7A5840 8E6A4C A6825E')
R['stone']=ramp('4A4A4E 62626A 78787E 8C8C92 A0A0A6')
R['moon']=ramp('08090B 0F1215 181C20 242A30 363F46 606E77')
R['crater']=ramp('040507 080B0F 0E141A 172029')

# an arm out of the dark: stands on +y, bends towards +z
model('dark_arm')
u=bone('upper',-1,0,0,0); box(u,0,-6,0,9,20,9,'ink',art='plates'); box(u,0,12,0,7,14,7,'ink',art='plates'); box(u,0,20,-3.6,4,9,4,'ink',rot=(-24,0,0)); box(u,0,8,-5,3,8,3,'ink',rot=(-28,0,0))
f=bone('fore',u,0,26,0); box(f,0,23,0,8,8,8,'ink',art='plate'); box(f,0,29,0,7,12,7,'ink',art='plates'); box(f,0,38,0,9,11,8,'ink',art='plates')
box(f,0,30,-4.6,2.5,9,3,'ink',rot=(-26,0,0)); box(f,3.7,35,.5,.9,6,1.4,'claw',rot=(24,0,0)); box(f,-3.7,30,-1,.9,8,1.4,'claw',rot=(-18,0,0)); box(f,-1.4,28,3.6,1.4,7,.9,'claw',rot=(0,0,20))
h=bone('hand',f,0,50,0); box(h,0,48.5,0,12,9,6,'ink',art='plate'); box(h,0,51,-3.4,8,5,1.6,'ink',art='plates')
for k,x in enumerate((-4.3,0,4.3)):
    a=bone('f%da'%k,h,x,57,0); box(a,x,56,0,3.2,9,3.6,'ink',art='plate')
    b=bone('f%db'%k,a,x,64.5,0); box(b,x,63.6,0,2.6,6,2.8,'ink'); box(b,x,69,0.2,2.0,5,2.0,'claw'); box(b,x,73.4,0.9,1.1,3.4,1.1,'claw',rot=(12,0,0))
a=bone('ta',h,6,51,1); box(a,7.4,50,1.4,3.4,8,3.4,'ink',art='plate',rot=(0,0,-38),at=(6,51,1))
b=bone('tb',a,11,57,1.4); box(b,11.4,56,1.6,2.4,5.5,2.4,'ink',rot=(0,0,-14),at=(11,57,1.4)); box(b,12.6,61,1.8,1.6,5,1.6,'claw',rot=(0,0,-10),at=(11,57,1.4))

# loose pieces of the world, 1 block = 8 units
model('dark_bits')
b=bone('grass',-1,0,0,0); box(b,0,-4,0,8,6,8,'soil',art='dirt'); box(b,0,1.8,0,8.1,2.25,8.1,'turf',art='dirt')
b=bone('dirt',-1,0,0,0); box(b,0,-4,0,8,8,8,'soil',art='dirt')
b=bone('rock',-1,0,0,0); box(b,0,-4,0,8,8,8,'stone',art='dirt')
b=bone('chip',-1,0,0,0); box(b,0,-3,0,8,5,6,'stone',art='chip')
# single walls of the shaft (looking +z): x -4..4, y -8..0
def wall(n,mat):
    b=bone(n,-1,0,0,0); quad(b,((-4,-8,0),(4,-8,0),(4,0,0),(-4,0,0)),mat,(16,16)); spell_lib.F[-1]['art']='dirt'
wall('w0','soil'); wall('w1','soil'); wall('w2','stone'); wall('w3','stone')

# the moon: a ball of cells, broken into fourteen lumps, each stored round its own middle
model('dark_moon'); N=11; C=4.0; g=np.random.default_rng(5); half=(N-1)/2; rad=N/2
def d(i,j,k): return math.sqrt((i-half)**2+(j-half)**2+(k-half)**2)
cr=[]
for a,b_,s in ((200,.15,2.0),(250,-.35,1.5),(150,.5,1.3),(285,.45,1.6),(100,-.2,1.9),(40,.1,2.0),(330,-.1,1.5),(180,-.6,1.4),(225,.62,1.0)):
    q=math.sqrt(1-b_*b_); cr.append((half+rad*.98*q*math.cos(math.radians(a)),half+rad*.98*b_,half+rad*.98*q*math.sin(math.radians(a)),s))
outer={}; 
seeds=[]
for n in range(14): y=1-2*(n+.5)/14; q=math.sqrt(1-y*y); a=n*2.39996+.5*g.random(); seeds.append((half+4.2*q*math.cos(a),half+4.2*y,half+4.2*q*math.sin(a)))
cells={}
for i in range(N):
    for j in range(N):
        for k in range(N):
            e=d(i,j,k)
            if e>rad-.12 or e<rad-2.3: continue
            hole=any((i-c[0])**2+(j-c[1])**2+(k-c[2])**2<c[3]**2 for c in cr)
            if hole and e>rad-1.0: continue
            n=min(range(14),key=lambda n:sum((p-q)**2 for p,q in zip((i,j,k),seeds[n])))
            cells[(i,j,k)]=(n,'crater' if hole else 'ember' if e<rad-1.75 else 'moon')
for c,(n,mt) in list(cells.items()):
    if mt=='ember':
        v=[q-half for q in c]; e=math.sqrt(sum(q*q for q in v)); o=tuple(round(q+half+w/e*1.0) for q,w in zip(v,v))
        if o not in cells: cells[c]=(n,'crater')
mid=[]
for n in range(14):
    mine={c for c,v in cells.items() if v[0]==n}; m0=[sum(c[a] for c in mine)/len(mine)-half for a in range(3)]; mid.append([round(x*C,2) for x in m0]); bo=bone('m%d'%n,-1,0,0,0)
    left=set(mine)
    while left:                                    # greedy boxes of one material
        best=None
        for c in sorted(left):
            mt=cells[c][1]
            for order in ((0,1,2),(1,2,0),(2,0,1),(0,2,1)):
                s=[1,1,1]; grown=True
                for ax in order:
                    while True:
                        t=list(s); t[ax]+=1; pts=[(c[0]+a,c[1]+b,c[2]+e) for a in range(t[0]) for b in range(t[1]) for e in range(t[2])]
                        if all(p in left and cells[p][1]==mt for p in pts): s=t
                        else: break
                v=s[0]*s[1]*s[2]
                if best is None or v>best[0]: best=(v,c,tuple(s),mt)
        v,c,s,mt=best; left-={(c[0]+a,c[1]+b,c[2]+e) for a in range(s[0]) for b in range(s[1]) for e in range(s[2])}
        box(bo,(c[0]+(s[0]-1)/2-half-m0[0])*C,(c[1]-.5-half-m0[1])*C,(c[2]+(s[2]-1)/2-half-m0[2])*C,s[0]*C,s[1]*C,s[2]*C,mt,art='dirt')
print('MID',', '.join('%sf, %sf, %sf'%tuple(q) for q in mid))
finish(sys.argv[1],'magic_kit_draft',512)
