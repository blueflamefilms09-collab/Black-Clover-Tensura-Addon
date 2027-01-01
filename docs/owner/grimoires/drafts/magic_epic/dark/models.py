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

# an arm out of the dark: stands on +y, bends towards +z; uneven flesh, no two lumps alike. Two builds with the same joints: heavy and starved
def arm(name,lumps_u,lumps_f,hw,fw,cl,bones):
    model(name)
    u=bone('upper',-1,0,0,0); [box(u,*q[:6],'ink',rot=q[6],art='drip2') for q in lumps_u]
    f=bone('fore',u,0,26,0); [box(f,*q[:6],'ink',rot=q[6],art='drip2') for q in lumps_f]; [box(f,*q[:6],'claw',rot=q[6]) for q in bones]
    h=bone('hand',f,0,50,0); box(h,-.5,47.5,0,hw,6,6,'ink',rot=(0,0,5),art='drip2'); box(h,.4,51,-.5,hw-1.5,7,5,'ink',rot=(0,0,-4),art='drip2')
    for k,x in enumerate((-4.3,0,4.3)):
        a=bone('f%da'%k,h,x,57,0); box(a,x,55.5,0,fw+.3*k,10,fw+.5,'ink',rot=(0,0,(-4,2,5)[k]),art='drip2')
        b=bone('f%db'%k,a,x,64.5,0); box(b,x,63.4,0,fw-.8,5.5,fw-.5,'ink',art='drip2'); box(b,x,68,0.2,1.7,cl-k%2,1.8,'claw'); box(b,x,67.5+cl,0.9,.9,3,.9,'claw',rot=(14,0,0))
    a=bone('ta',h,6,51,1); box(a,6.6,47.5,1.2,fw+.6,10.5,fw+.6,'ink',art='drip2',rot=(0,0,-38),at=(6,51,1))
    b=bone('tb',a,11,57,1.4); box(b,11.4,56,1.6,fw-1,5.5,fw-1,'ink',rot=(0,0,-14),at=(11,57,1.4)); box(b,12.6,61,1.8,1.6,cl,1.6,'claw',rot=(0,0,-10),at=(11,57,1.4))
arm('dark_arm',[(0,-6,0,11,18,10,(0,0,3)),(-3,3,2,8,13,8,(6,0,11)),(3,9,-1.5,8,12,7,(-5,0,-9)),(0,16,0,7,12,7,(0,0,2)),(-1,15,-4,3.5,8,3,(-24,0,8))],
    [(.5,22,0,9,8,9,(0,12,6)),(-1.5,27,1,8.5,11,8,(5,0,7)),(2.4,31,-1,6,10,7,(-6,0,-10)),(0,37,0,6,12,6,(0,0,-2)),(1,29,-4.6,2.6,7,2.6,(-30,0,-8))],11,3.4,5,
    [(4.6,33,.6,1.1,7,1.3,(30,0,-24)),(-4.4,37,-1.5,1,5,1.1,(-26,0,28)),(-3.4,24,-3.6,1.2,6,1.2,(-38,0,16))])
arm('dark_arm_thin',[(0,-6,0,6.5,20,6,(0,0,-3)),(1.4,6,1,5,12,5,(4,0,-8)),(-.8,14,0,4.6,13,5,(0,0,4))],
    [(0,22.5,0,6.5,6,7,(0,20,0)),(.8,27,.6,4.6,14,5,(3,0,-5)),(-.6,38,0,4,11,4.4,(0,0,4)),(0,22,-4,2,8,2,(-40,0,0))],9,2.6,7,
    [(-2.4,32,-1.6,.9,8,1,(-20,0,20)),(2.4,40,.5,.8,5,1,(22,0,-26))])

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

# a shade: a tall hooded thing with nobody in it, a broken bone mask, sleeves to the ground
model('dark_shade'); g=np.random.default_rng(3)
b=bone('body',-1,0,0,0); box(b,0,20,0,10,17,7,'ink',art='drip2'); box(b,0,33,-.5,16,6,9,'ink',rot=(4,0,2),art='drip2'); box(b,-5,30,1,7,7,8,'ink',rot=(0,0,14),art='drip2'); box(b,5.5,31,0,7,6,8,'ink',rot=(0,0,-11),art='drip2')
lo=bone('hem',b,0,22,0)
for k in range(9): a=2*math.pi*k/9+.3; box(lo,6*math.cos(a),(2+7*g.random())*(k%2)-1,4.6*math.sin(a),4.5+2*g.random(),24-6*(k%2),3,'ink',rot=(11*math.sin(a),0,-13*math.cos(a)),at=(6*math.cos(a),24,4.6*math.sin(a)),art='drip2')
h=bone('head',b,0,38,0); box(h,0,37,-1.5,10,12,9,'ink',art='drip2'); box(h,0,47,-2.5,7,4,8,'ink',rot=(-14,0,0),art='drip2'); box(h,-4.6,36,3.5,2.4,12,3.5,'ink',rot=(0,0,4),art='drip2'); box(h,4.6,37,3.5,2.4,11,3.5,'ink',rot=(0,0,-5),art='drip2'); box(h,0,47,3.2,9,2.4,4,'ink',rot=(10,0,0))
box(h,-.7,39,3.4,5,7.5,1,'claw',rot=(-4,0,4)); box(h,-2.1,42.8,4,2,1,.6,'crater',rot=(0,0,-22)); box(h,.9,42.5,4,1.8,.9,.6,'crater',rot=(0,0,20)); box(h,-.7,39,4,.7,3,.6,'crater',rot=(0,0,6))

# the lance: a thorn grown for one throw; points to +z
model('dark_lance'); b=bone('lance',-1,0,0,0)
for z,l,w,r in ((-26,14,2.2,6),(-15,14,3.4,-5),(-4,14,5,7),(8,13,4.4,-6),(18,10,3,4)): box(b,0,-w/2,z,w,w,l,'ink',rot=(0,(r/3),r*4),art='drip2')
box(b,0,-1.1,27,2.2,2.2,12,'claw',rot=(0,0,20)); box(b,0,-.6,36,1.2,1.2,8,'claw',rot=(0,0,45))
for z,a,l in ((14,40,11),(10,160,13),(6,275,10),(-4,100,12),(-9,220,11),(-16,330,9),(-20,60,8)): r=math.radians(a); box(b,2.6*math.cos(r),2.6*math.sin(r)-.8,z-l*.4,1.5,1.5,l,'claw' if a in (40,220) else 'ink',rot=(24*math.sin(r),-24*math.cos(r),0),at=(1.6*math.cos(r),1.6*math.sin(r),z))

# the snare: two half rings of flesh with ribs on them that lie splayed on the ground (hinge along z) and close over the head
model('dark_trap'); b=bone('plate',-1,0,0,0); box(b,0,-1,0,5,3,24,'ink',art='drip2'); box(b,0,-.6,-12.5,5,4,4,'ink',rot=(0,20,0)); box(b,0,-.6,12.5,5,4,4,'ink',rot=(0,-15,0))
for s_,n in ((-1,'l'),(1,'r')):
    j=bone('j'+n,-1,0,1,0)
    for k in range(5):
        a=math.radians(-66+33*k); c,q=math.cos(a),math.sin(a); box(j,12*c*s_,-.6,12*q,3.6+k%2,3,8,'ink',rot=(0,-math.degrees(a)*s_,0),art='drip2')
        p=V((12*c*s_,1,12*q))
        for L,w,th,mat in (((11,13,12,13.5,11)[k]*.55,2.7,-10,'ink'),((11,13,12,13.5,11)[k]*.6,2.1,12,'claw'),(6.5+k%2,1.6,44,'claw'),(4.6,1.0,74,'claw')):
            r=(-th*q,0,th*c*s_); box(j,p.x,p.y-.3,p.z,w,L+.6,w*1.15,mat,rot=r,at=tuple(p),art='drip2' if mat=='ink' else None); p=p+Euler([math.radians(v) for v in r]).to_matrix()@V((0,L,0))

# a hound without eyes; runs towards +z
model('dark_hound'); b=bone('body',-1,0,16,0); box(b,0,12,5,9,10,11,'ink',rot=(-6,0,0),art='drip2'); box(b,0,13,-6,7,7.5,14,'ink',rot=(5,0,0),art='drip2'); box(b,.6,20,4,4,6,8,'ink',rot=(-34,0,6),art='drip2'); box(b,-.5,19,-3,3,5,7,'ink',rot=(-30,0,-8),art='drip2')
h=bone('head',b,0,20,10); box(h,0,17,12,5.5,6.5,9,'ink',rot=(-18,0,0),art='drip2'); box(h,0,19,19,6,5,8,'ink',art='drip2'); box(h,0,19.6,25.5,4,3.2,7,'claw',art='chip'); [box(h,2.4*q,23,15.5,1.6,6,2.4,'ink',rot=(-46,0,12*q)) for q in (-1,1)]; [box(h,1.6*q,17.4,27.4,.8,2.6,.8,'claw') for q in (-1,1)]
j=bone('jaw',h,0,19,18); box(j,0,17,23,3.6,1.8,11,'ink'); [box(j,1.3*q,18.4,27,.8,2.2,.8,'claw') for q in (-1,1)]
for n,x,z in (('fl',-3.4,8),('fr',3.4,8),('bl',-3,-10),('br',3,-10)): l=bone(n,b,x,14,z); box(l,x,7,z,3.6,9,4.6,'ink',rot=(10 if z>0 else -14,0,0),art='drip2'); box(l,x,-.5,z+(-1 if z>0 else 2),2.3,9,2.6,'ink',rot=(-8 if z>0 else 12,0,0)); box(l,x,-.5,z+1.6,2.8,1.6,4,'claw')
l=bone('tail',b,0,18,-12); box(l,0,16,-18,2.6,2.6,13,'ink',rot=(-14,0,0),art='drip2')

# the maw: a head too big for any body; looks to +z, neck goes down behind it
model('dark_maw'); n=bone('neck',-1,0,0,-10); box(n,0,-16,-17,22,22,16,'ink',rot=(-24,0,3),art='drip2'); box(n,1,-2,-12,19,20,16,'ink',rot=(-14,0,-4),art='drip2')
h=bone('skull',n,0,12,-6); box(h,0,10,-2,24,15,18,'ink',art='drip2'); box(h,0,12,13,17,9,18,'ink',rot=(5,0,0),art='drip2'); box(h,0,17,13,8,7,20,'claw',rot=(9,0,0),art='chip'); box(h,-8,20,3,7,6,12,'ink',rot=(-10,0,14),art='drip2'); box(h,8,20,3,7,6,12,'ink',rot=(-10,0,-14),art='drip2')
[box(h,8.6*q,17,9.2,2.6,1.6,9,'claw',rot=(16,0,-12*q),art='chip') for q in (-1,1)]; [box(h,8.4*q,14.8,10,1.6,2.0,5.5,'crater',rot=(16,0,-8*q)) for q in (-1,1)]; [box(h,8.7*q,15.2,11.2,1.4,.9,1.6,'claw',rot=(16,0,-8*q)) for q in (-1,1)]
for x,z,l,a in ((-9,-6,20,-16),(9.5,-5,15,14),(-4,-9,16,-6),(4.5,-8,22,7),(0,-3,12,0)): box(h,x,22,z,4,l,5,'ink',rot=(-48,0,-a),at=(x,22,z),art='drip2')
for q in (-1,1):
    for k,(z,l) in enumerate(((20,9),(15.5,6),(11,7.5),(6,5))): box(h,7*q,12.5-l,z,2,l+1,2.2,'claw',rot=(0,0,5*q))
[box(h,x,12.6-l,21.4,2,l+1,2,'claw') for x,l in ((-3.6,5),(0,3.6),(3.8,6))]; box(h,0,9.6,6,13,1,24,'crater')
j=bone('jaw',n,0,10,-6); box(j,0,3,8,16,6,28,'ink',art='drip2'); box(j,0,8.7,8,11,1,25,'crater'); box(j,0,-1,-1,19,8,12,'ink',rot=(8,0,0),art='drip2')
for q in (-1,1):
    for k,(z,l) in enumerate(((19.5,8),(14,5),(9,6.5),(4,4.5))): box(j,6.4*q,8,z,1.9,l,2,'claw',rot=(0,0,-6*q))
[box(j,x,8,20.6,1.7,l,1.8,'claw') for x,l in ((-2.6,4.4),(2.4,5.4))]; box(j,0,9,6,6,2,20,'ink',rot=(-4,0,0),art='flow')

# Ichika's katana and its scabbard: front +z, the hand grips round z = 0. Slim, long handle in indigo, a round guard with a crescent cut out, a wave of temper along the edge
R['steel']=ramp('2A2E36 5A626E 8E98A4 BCC6CE E6ECF0'); R['wrap']=ramp('0C1020 16203C 22305A 34467C'); R['silver']=ramp('3A3E46 666C76 989EA8 C8CED6')
model('ichika_katana'); b=bone('root',-1,0,0,0); box(b,0,-.9,-7,1.7,1.8,12.5,'wrap',art='bands'); box(b,0,-1.05,-13.6,2,2.1,1.1,'silver')
[box(b,x,y,-.1,w,h,.9,'silver') for x,y,w,h in ((0,-2.7,4.2,1.3),(0,1.4,4.2,1.3),(-2.4,-1.6,1.3,3.2),(2.4,-1.6,1.3,3.2),(-.9,-1.6,1.6,3.2))]; box(b,0,-1.1,1.2,1.2,2.2,1.5,'silver')
z=2.
for k,(l,y) in enumerate(((8,0),(8,.18),(8,.5),(7,1.0))): box(b,0,-1.05+y,z+l/2,.55,1.35,l+.2,'steel',rot=(-1.2*k,0,0)); box(b,0,-1.05+y+1.2,z+l/2,.8,.95,l+.2,'moon',rot=(-1.2*k,0,0)); z+=l
box(b,0,.45,z+1,.6,1.3,2.2,'steel',rot=(-16,0,0))
model('ichika_sheath'); b=bone('root',-1,0,0,0); z=2.
for k,(l,y) in enumerate(((8,0),(8,.18),(8,.5),(8.5,1.0))): box(b,0,-1.4+y,z+l/2,1.9,2.9,l+.2,'moon' if k else 'wrap',rot=(-1.2*k,0,0)); z+=l
box(b,0,-1.5,2.4,2.3,3.2,1,'silver'); box(b,1.1,-1.2,8,.5,1.8,4.5,'wrap',art='bands'); box(b,0,-.5,z,2.2,3,1.2,'silver')

# the thing behind the night: head and arms over the edge of the world; looks to +z
model('dark_titan'); g=np.random.default_rng(9); b=bone('torso',-1,0,0,0); box(b,0,-10,0,30,34,18,'ink',art='drip2'); box(b,0,20,-2,40,14,20,'ink',rot=(6,0,2),art='drip2'); box(b,-18,22,0,18,13,19,'ink',rot=(0,0,17),art='drip2'); box(b,18,23,0,18,12,19,'ink',rot=(0,0,-14),art='drip2')
[box(b,x,y,9.4,w,3,3,'claw',rot=(0,0,r)) for x,y,w,r in ((-7,15,13,-12),(7,15.5,13,10),(-6.5,8,11,-15),(7,9,10,13),(-5,2,8,-18),(6,2.6,8,15))]
for k in range(8): x=-21+6*k; box(b,x,6+5*g.random(),-8,6,18+6*g.random(),4,'ink',rot=(-8,0,(k-3.5)*3),art='drip2')
h=bone('head',b,0,32,2); box(h,0,28,2,13,17,14,'ink',art='drip2'); box(h,0,43,-1,10,6,14,'ink',rot=(-14,0,0),art='drip2'); box(h,-6.4,28,8.5,3.4,17,5,'ink',rot=(0,0,4),art='drip2'); box(h,6.4,29,8.5,3.4,16,5,'ink',rot=(0,0,-5),art='drip2')
box(h,0,30,8.8,8,12,1.4,'claw',art='chip'); box(h,-2.1,36,9.4,2.2,3,.9,'crater',rot=(0,0,-10)); box(h,2.1,36,9.4,2.2,3,.9,'crater',rot=(0,0,10)); box(h,0,30.6,9.4,1,4,.9,'crater')
for q in (-1,1):
    box(h,8*q,44,0,2.6,13,2.6,'claw',rot=(0,0,-38*q),at=(5*q,45,0)); box(h,13.6*q,52,0,2.2,12,2.2,'claw',rot=(-10,0,-6*q)); box(h,16*q,53,1,1.6,8,1.6,'claw',rot=(12,0,-48*q)); box(h,9*q,50,0,1.5,8,1.5,'claw',rot=(0,0,14*q))
for q,n in ((-1,'l'),(1,'r')):
    u=bone('u'+n,b,24*q,31,0); box(u,24*q,6,0,10,28,11,'ink',rot=(0,0,2*q),art='drip2'); box(u,26*q,14,1,9,14,12,'ink',rot=(0,0,-9*q),art='drip2')
    f=bone('f'+n,u,24*q,6,0); box(f,24*q,-20,0,8,28,9,'ink',art='drip2'); box(f,25.5*q,-8,-1,8,13,9,'ink',rot=(0,0,8*q),art='drip2'); box(f,28.6*q,-12,0,1.6,14,2,'claw',rot=(10,0,-14*q)); box(f,20.5*q,-19,2,1.4,9,1.8,'claw',rot=(-16,0,18*q))
    p=bone('h'+n,f,24*q,-20,0); box(p,24*q,-31,0,12,12,6,'ink',art='drip2')
    e=bone('c'+n,p,24*q,-30,0)
    for k in range(4): x=(19.2+3.2*k)*q; l=(10,12.5,12,9.5)[k]; box(e,x,-30-l,0,2.8,l+1,3.2,'ink',rot=(0,0,(k-1.5)*5*q),at=(x,-30,0),art='drip2'); box(e,x+(k-1.5)*1.4*q,-37-l,.6,1.7,8,1.8,'claw',rot=(-10,0,(k-1.5)*5*q))
    box(p,17*q,-33,1.6,3,10,3,'ink',rot=(-10,0,-34*q),at=(18*q,-24,1.6),art='drip2'); box(p,13*q,-39,2.6,1.8,7,1.8,'claw',rot=(-14,0,-20*q))
# the armour of the black warrior: one piece for each part of the player, 1 = a pixel of the skin, joint at 0, hanging down; +x = the left of the wearer
R['lacq']=ramp('030406 06070C 0A0D15 10141F 192136 34436A'); R['cord']=ramp('101A3A 1C2C60 2C4488 4A66B4 7C94D8')
def row(b,x,y,z,w,h,d,rot=(0,0,0),at=None,rim=True):        # one strip of lamellae with a silver lower edge and two cords
    at=at or (x,y+h,z); box(b,x,y,z,w,h,d,'lacq',rot=rot,at=at,art='bands')
    if rim: box(b,x,y-.35,z+.12*(1 if z>=0 else -1),w+.3,.7,d+.25,'silver',rot=rot,at=at)
model('bw_helm'); b=bone('root',-1,0,0,0); box(b,0,-3.3,-.2,9.5,3.2,9.7,'lacq'); box(b,0,-.3,-.3,7.9,1.5,8.1,'lacq'); box(b,0,1,-.4,4.6,.8,4.8,'silver'); box(b,0,-.2,-.3,1.1,1.6,8.7,'silver')
box(b,0,-3.7,5,10.3,.9,1.7,'silver',rot=(14,0,0)); box(b,0,-3.2,4.75,8.2,1.5,.7,'lacq')
box(b,0,-8.5,4.35,8.9,2.9,1.1,'lacq',art='bands'); box(b,0,-7.6,4.9,2.6,2.6,.9,'silver',rot=(0,0,45)); mirror(lambda s: box(b,4.45*s,-8.3,2.2,.8,4,4.6,'lacq')); mirror(lambda s: box(b,2.9*s,-9.2,4.5,2.4,1.1,.9,'silver',rot=(0,0,-14*s)))
for k,(y,w) in enumerate(((-5.4,11),(-7.5,12.2),(-9.6,13.4))):
    row(b,0,y,-4.9-.55*k,w,2.2,.9,rot=(-14,0,0)); mirror(lambda s: row(b,s*(5.1+.5*k),y,-1.8,.9,2.2,6.2-.6*k,rot=(0,0,14*s)))
c=bone('moon',b,0,-1,5); n=11       # the crest: a crescent moon that stands on one side, one horn long, one broken short
for k in range(n):
    a=math.radians(-150+22*k); r=5.4; w=(1.0,1.7,2.3,2.7,2.9,2.8,2.5,2.1,1.6,1.1,.7)[k]; x,y=2.2+r*math.cos(a)*-1,5.2+r*math.sin(a); box(c,x,y-1.35,5.2+.05*(k%2),w,2.7,.8,'steel' if k%4 else 'silver',rot=(0,0,-math.degrees(a)))
model('bw_chest'); b=bone('root',-1,0,0,0); mirror(lambda q: [box(b,0,-5.6,2.6*q,8.9,5.5,1.2,'lacq'),box(b,0,-1.0,2.7*q,6.2,1.0,1.6,'silver'),row(b,0,-7.5,2.75*q,8.9,2.1,1.3),row(b,0,-9.6,2.65*q,8.7,2.1,1.2)])
box(b,-1.7,-5.2,3.4,1.3,5.6,.7,'cord',rot=(0,0,-34),art='bands'); box(b,2.2,-3.6,3.4,2.4,2.4,.6,'silver',rot=(0,0,45)); mirror(lambda s: box(b,3.1*s,-.4,0,1.9,1,6.6,'lacq'))
box(b,0,-11.3,0,9.3,1.7,5.4,'cord',art='bands'); mirror(lambda s: box(b,4.2*s,-10,0,.8,7.5,4.6,'lacq',art='bands')); box(b,1.4,-11.7,2.9,2.6,2.5,1,'silver'); box(b,1.0,-15.5,3.1,.9,4.2,.5,'cord',rot=(0,0,-8)); box(b,2.4,-14.4,3.1,.9,3.1,.5,'cord',rot=(0,0,10))
f=bone('front',b,0,-11,2.6); [row(f,-1.9,-13.5-2.2*k,3.0+.25*k,4.0+.3*k,2.3,.8) for k in range(2)]; [row(f,2.5,-13.5-2.2*k,2.95+.25*k,3.7+.3*k,2.3,.8) for k in range(3)]
h=bone('back',b,0,-11,-2.6); [row(h,0,-13.5-2.2*k,-3.1-.4*k,8.8+.7*k,2.3,.8) for k in range(3)]; [box(h,x,-19-l,-4.4,w,l+.5,.5,'lacq',rot=(-5,0,r)) for x,w,l,r in ((-3.7,2.4,4.5,-4),(-1.0,2.7,7,2),(1.9,2.5,5.3,-2),(4.1,1.9,3,6))]
for q,nm in ((1,'l'),(-1,'r')): g=bone('hip'+nm,b,4.6*q,-11,0); [row(g,(4.9+.35*k)*q,-13.5-2.2*k,0,.8,2.3,5.4+.3*k) for k in range(3 if q>0 else 2)]
def sleeve(name,s,n):
    model(name); b=bone('root',-1,0,0,0); p=bone('plate',b,0,1,0); box(p,.6*s,-.2,0,5.4,1.6,5.6,'lacq'); box(p,.9*s,1.2,0,3.4,.7,4,'silver')
    for k in range(n): row(p,(2.9+.85*k)*s,-2.4-2.0*k,0,1.1,2.4,6.4+.5*k,rot=(0,0,(16+3*k)*s))
    box(b,0,-7.2,0,4.5,7,4.5,'lacq',art='bands'); [box(b,0,-3.2-2.1*k,0,4.8,.6,4.8,'cord') for k in range(2)]
    box(b,0,-10,0,4.9,3.4,4.9,'lacq',art='bands'); box(b,.4*s,-9.6,2.5,2.6,2.8,.6,'silver'); box(b,0,-6.9,0,5.1,.8,5.1,'silver'); box(b,0,-10.6,0,5.1,.8,5.1,'cord'); box(b,2.3*s,-12.2,0,.8,2,3.6,'lacq')
sleeve('bw_arm_l',1,4); sleeve('bw_arm_r',-1,2)
model('bw_leg'); b=bone('root',-1,0,0,0); row(b,0,-4.8,2.3,4.6,2.6,.8); box(b,0,-7.3,2.4,3.6,2.4,1.2,'silver'); box(b,0,-11,2.3,4.4,3.9,.9,'lacq',art='bands'); box(b,0,-10.8,2.9,1.1,3.6,.6,'silver'); mirror(lambda s: box(b,2.25*s,-10.6,0,.7,3.6,4.3,'lacq')); box(b,0,-8.2,0,4.7,.8,4.6,'cord'); box(b,0,-12.05,.6,4.7,1.5,5.6,'lacq'); box(b,0,-12.05,3.2,3.2,1.1,1,'silver')
finish(sys.argv[1],'magic_kit_draft',1024)
