"""the clips. Every clip name of arc_rouge.animation.json is kept; new: look_round, sleep, jump, land. Legs are found by a two-bone reach, so paws stay on the ground."""
import json,math,sys,random; from math import sin,cos,tau,pi; sys.dont_write_bytecode=True
out=sys.argv[1]; OLD=json.load(open('/home/user/Black-Clover-Tensura-Addon/src/main/resources/assets/anime_multiverse/animations/entity/arc_rouge.animation.json'))['animations']
D=math.degrees; rot=lambda p,a:(p[0]*cos(a)-p[1]*sin(a),p[0]*sin(a)+p[1]*cos(a))         # plane: (forward, up); a positive angle lifts the front
sub=lambda a,b:(a[0]-b[0],a[1]-b[1]); add=lambda a,b:(a[0]+b[0],a[1]+b[1]); ang=lambda v:math.atan2(v[1],v[0]); ln=lambda v:math.hypot(*v)
P=dict(body=(-5,9.6),chest=(1,10),neck=(6.4,12),head=(7.6,14.4),arm=(4.6,8.4),fore=(3.9,4.7),hand=(4.8,1.3),leg=(-5.2,8.8),shin=(-3.6,5),foot=(-7,1.7),tail=(-7.4,11))
def reach(piv,a0,b0,c0,A,base,tgt,side):
    """rotations of upper and lower limb so that joint c lands on tgt; side +1: the joint bends forward"""
    u,l=sub(b0,a0),sub(c0,b0); d=sub(tgt,A); L=min(ln(d),ln(u)+ln(l)-.02); L=max(L,abs(ln(u)-ln(l))+.05)
    q=math.acos(max(-1,min(1,(ln(u)**2+L*L-ln(l)**2)/(2*ln(u)*L)))); U=ang(d)+side*q; e=add(A,(ln(u)*cos(U),ln(u)*sin(U))); w=ang(sub(tgt,e)) if ln(d)<=L+.03 else ang(d)
    a=U-ang(u); b=w-ang(l); n=lambda x:(x+pi)%tau-pi; return n(a-base),n(b-a),b
def solve(z):
    """a pose in plain words -> bone rotations (degrees) and the shift of the body"""
    df,dz=z.get('at',(0,0)); bp,cp,np_,hp=[math.radians(z.get(k,0)) for k in('body','chest','neck','head')]; r={}
    Pb=add(P['body'],(df,dz)); Rb=bp; fk=lambda n,par,PP,a:add(PP,rot(sub(P[n],P[par]),a)); Pc=fk('chest','body',Pb,Rb); Rc=Rb+cp
    r['body']=dict(rotation=(D(bp),z.get('yaw',0),z.get('roll',0)),position=(0,dz,-df)); r['chest']=dict(rotation=(D(cp),z.get('cyaw',0),0)); r['neck']=dict(rotation=(D(np_-Rc),0,0)); y0=math.radians(z['cyaw']*.7+z['yaw']); r['head']=dict(rotation=eul((RY(y0)@RX(np_)).T@RY(y0+math.radians(z['hyaw']))@RZ(math.radians(z['hroll']))@RX(hp)))   # neck and head: world angles
    for N in'lr':
        for up,lo,ft,par,PP,A0,dflt,side,k in(('arm','fore','hand','chest',Pc,Rc,P['hand'],1,'F'),('leg','shin','foot','body',Pb,Rb,P['foot'],1,'H')):
            tgt,fp=z.get(k+N,z.get(k,(dflt,0))); base=fk(up,par,PP,A0); s=-1 if k=='F' else 1; a,b,w=reach(None,P[up],P[lo],P[ft],base,A0,tgt,s); nm={'fore':'forearm'}.get(lo,lo)
            r[f'{up}_{N}']=dict(rotation=(D(a),0,(z.get('spread',0) if k=='H' else 0)*(1 if N=='l' else -1))); r[f'{nm}_{N}']=dict(rotation=(D(b),0,0)); r[f'{ft}_{N}']=dict(rotation=(math.degrees(fp)*0+fp-D(w),0,0))
    # tail and thread: every piece has a steepness and a heading in the world and never goes through the floor
    piv=next(b['pivot'] for b in GEO if b['name']=='body'); hgt=add(Pb,rot(sub(P['tail'],P['body']),Rb))[1]; W=RZ(math.radians(z.get('roll',0)))@RY(math.radians(z.get('yaw',0)))@RX(Rb); hd=0; q=z['thread']; dr=z['droop']
    for i in range(13):
        if i<9: p,b=z['tail'][i]; n=f'tail{i+1}'; fl=1.05
        else: p,b=z['tail'][8][0]*(1-(i-8)/4)+(-22*(i-8)*dr if i<12 else -70*dr)+q[i-9][0],q[i-9][1]; n=f'thread{i-8}'; fl=.35
        hd+=b; low=(fl-hgt)/LEN[i]; p=math.radians(p); p=max(p,math.asin(max(-1,min(1,low)))) if z.get('floor',1) else p; hgt+=LEN[i]*sin(p)
        w=RY(math.radians(hd))@RX(-(p-math.radians(REST[i]))); m=W.T@w; W=w; r[n]=dict(rotation=eul(m))
    e=z.get('ears',(0,0)); r['ear_l']=dict(rotation=(e[0],0,e[1])); r['ear_r']=dict(rotation=(e[0],0,-e[1])); s=max(.001,z.get('lid',0)); r['lid']=dict(scale=(1,s,1)); 
    if 'root' in z: r['root']=z['root']
    return r
def mix(a,b,f):
    if isinstance(a,dict): return {k:mix(a.get(k,NEUT.get(k)),b.get(k,NEUT.get(k)),f) for k in set(a)|set(b) if a.get(k,NEUT.get(k)) is not None and b.get(k,NEUT.get(k)) is not None}
    if isinstance(a,(tuple,list)): return tuple(mix(x,y,f) for x,y in zip(a,b))
    return a+(b-a)*f
GEO=json.load(open(out+'/rouge.geo.json'))['minecraft:geometry'][0]['bones']; _q=[next(b['pivot'] for b in GEO if b['name']==n) for n in[f'tail{i}' for i in range(1,10)]+[f'thread{i}' for i in range(1,5)]]; _q.append([0,_q[-1][1]-.2,_q[-1][2]+3])
REST=[D(math.atan2(b[1]-a[1],b[2]-a[2])) for a,b in zip(_q,_q[1:])]; LEN=[math.hypot(b[1]-a[1],b[2]-a[2]) for a,b in zip(_q,_q[1:])]
import numpy as np
eul=lambda m:(D(math.atan2(m[2,1],m[2,2])),D(-math.asin(max(-1,min(1,m[2,0])))),D(math.atan2(m[1,0],m[0,0])))
RX=lambda a:np.array([[1,0,0],[0,cos(a),-sin(a)],[0,sin(a),cos(a)]]); RY=lambda a:np.array([[cos(a),0,sin(a)],[0,1,0],[-sin(a),0,cos(a)]]); RZ=lambda a:np.array([[cos(a),-sin(a),0],[sin(a),cos(a),0],[0,0,1]])
NEUT=dict(at=(0,0),body=0,chest=0,neck=0,head=0,yaw=0,roll=0,cyaw=0,hyaw=0,hroll=0,spread=0,lid=0,ears=(0,0),tail=[(0,0)]*9,thread=[(0,0,0)]*4,droop=1,F=(P['hand'],0),H=(P['foot'],0),Fl=(P['hand'],0),Fr=(P['hand'],0),Hl=(P['foot'],0),Hr=(P['foot'],0),root=dict(rotation=(0,0,0),position=(0,0,0),scale=(1,1,1)))
sm=lambda f:f*f*(3-2*f)
def path(t,keys):
    if t<=keys[0][0]: return keys[0][1]
    for (a,p),(b,q) in zip(keys,keys[1:]):
        if t<=b: return mix(p,q,sm((t-a)/(b-a)))
    return keys[-1][1]
def full(z): return {**{k:v for k,v in NEUT.items() if k not in'FH' and k!='root'},**{k+n:z[k] for k in'FH' if k in z for n in'lr'},**{k:v for k,v in z.items() if k not in'FH'}}
def tl(*a): return [tuple(x) for x in a]
wave=lambda T,p,ay=3,ax=2,lag=.5:[(a+ax*sin(p-i*lag),b+ay*sin(p-i*lag+1)*(.4+i*.12)) for i,(a,b) in enumerate(T)]
thr=lambda p,k=1:[(k*7*sin(p-i*.9),k*9*sin(p-i*.9+1.3),0) for i in range(4)]
UP=tl((38,0),(62,0),(80,0),(92,0),(92,0),(74,0),(48,0),(22,0),(4,0))                      # a question mark
WRAP=tl((-50,30),(-50,34),(-50,36),(-50,34),(-50,26),(-50,16),(-50,20),(-50,26),(-50,22))                      # round the paws
stand=full(dict(tail=UP))
sit=full(dict(at=(1.2,-5.4),body=57,chest=-10,neck=16,head=0,F=((5.4,1.3),0),H=((-1.6,1.7),0),tail=WRAP,spread=9))
sleep=full(dict(at=(0,-6.2),body=0,chest=-4,neck=-100,head=-4,F=((11.6,1.2),0),H=((-1.4,1.7),0),hyaw=24,hroll=10,lid=1,tail=tl((-50,30),(-50,34),(-50,34),(-50,30),(-50,18),(-50,10),(-50,14),(-50,22),(-50,20)),yaw=0,ears=(-14,10),spread=10))
def breathe(z,p,k=1): z=dict(z); z['chest']+=1.2*k*sin(p); z['head']+=.8*k*sin(p-1); z['at']=(z['at'][0],z['at'][1]+.08*k*sin(p)); return z
def alive(z,t,L,ay=3,k=1):
    p=tau*t/L; z=breathe(z,p*2,k); z['tail']=wave(z['tail'],p,ay); z['thread']=thr(p*2); return z
blink=lambda t,*c:max([0]+[max(0,1-abs(t-x)/.09) for x in c])
def f_idle(t,L):
    z=alive(stand,t,L,5); z['hyaw']=9*sin(tau*t/L); z['lid']=blink(t,2.3); return z
def f_sit(t,L):
    z=alive(sit,t,L,2.2); z['hyaw']=6*sin(tau*t/L); z['lid']=blink(t,1.1,1.35); z['tail'][8]=(z['tail'][8][0]+10*max(0,sin(tau*t/L*2)),z['tail'][8][1]); return z
def f_look(t,L):
    z=alive(sit,t,L,2.2); z['hyaw']=path(t,[(0,0),(.5,46),(1.3,50),(1.9,-44),(2.9,-48),(3.5,0),(L,0)]); z['head']=path(t,[(0,0),(.6,4),(1.9,-6),(2.6,12),(3.5,0)]); z['hroll']=path(t,[(0,0),(2.3,0),(2.6,-9),(3.1,-9),(3.5,0)]); z['lid']=blink(t,1.6,3.4); z['ears']=(path(t,[(0,0),(.4,-10),(1.2,0),(1.8,-10),(3,0)]),0); return z
def f_sleep(t,L):
    z=dict(sleep); p=tau*t/L; z['at']=(0,-6.2+.18*sin(p)); z['chest']=-4+1.6*sin(p); z['head']=-4+1.2*sin(p-.8); z['tail']=wave(sleep['tail'],p,1.2,.6); z['thread']=thr(p,.5); z['ears']=(-14+(9*max(0,sin(p*4)) if .55<t/L<.8 else 0),10); return z
def gait(t,L,step,lift,ph,bob,base):
    z=dict(base); p=tau*t/L
    for k,o in ph.items():
        c=P['hand' if k[0]=='F' else 'foot']; q=p+o*tau; a=q%tau; g=step*(1-2*a/(tau*.6)) if a<tau*.6 else step*(-1+2*sm((a-tau*.6)/(tau*.4))); u=0 if a<tau*.6 else lift*sin((a-tau*.6)/(tau*.4)*pi); z[k]=((c[0]+g+base['at'][0],c[1]+u),-24*u/lift)
    z['at']=(base['at'][0],base['at'][1]+bob*sin(2*p)); z['yaw']=2.5*sin(p); z['cyaw']=-5*sin(p); z['hyaw']=2.5*sin(p); z['head']=base['head']+1.5*sin(2*p); return z
def f_walk(t,L): z=gait(t,L,2.5,1.5,dict(Hl=0,Fl=.25,Hr=.5,Fr=.75),.18,full(dict(at=(0,-.35),neck=-4,head=3,tail=UP))); z['tail']=wave(UP,tau*t/L,5,2); z['thread']=thr(tau*t/L,1.4); return z
def f_run(t,L):
    p=tau*t/L; z=gait(t,L,4.6,2.2,dict(Hl=0,Hr=.08,Fl=.5,Fr=.6),.8,full(dict(at=(0,-.9),neck=-24,head=-2,tail=tl((14,0),(12,0),(8,0),(4,0),(2,0),(2,0),(6,0),(12,0),(16,0)),ears=(-26,6),droop=.25))); z['body']=7*sin(p+.6); z['chest']=-10*sin(p+.6); z['tail']=wave(z['tail'],p,3,7); z['thread']=thr(p,2); return z
crouch=full(dict(at=(-1.6,-3.6),body=-4,neck=-4,head=14,F=((5.2,1.3),0),H=((-5,1.7),0),tail=tl((-10,0),(-14,0),(-10,0),(-4,0),(0,4),(6,8),(12,10),(18,8),(24,4)),ears=(-8,0)))
air=full(dict(at=(1,3.6),body=30,chest=6,neck=8,head=14,droop=.3,F=((12.6,14),30),H=((-11.6,1),-70),tail=tl((-30,0),(-26,0),(-16,0),(-6,0),(2,0),(6,0),(6,0),(2,0),(-4,0)),ears=(-20,8)))
fall=full(dict(at=(1,3.4),body=-14,chest=-6,neck=6,head=-6,F=((9,3.6),-10),H=((-8,8),-60),tail=UP))
def f_jump(t,L): z=path(t,[(0,stand),(.35,crouch),(.55,crouch),(.72,air),(L,air)]); z['thread']=thr(t*9,1.6); return z
def f_land(t,L): z=path(t,[(0,fall),(.14,fall),(.3,crouch),(.55,stand),(.75,stand),(L,sit)]); z['thread']=thr(t*8,1.2); return z
def paw(z,f,h,fp=20,n='r'): z=dict(z); z['F'+n]=((f,h),fp); return z
def f_tap(t,L): z=path(t,[(0,sit),(.16,paw(sit,6.4,7.5,30)),(.3,{**paw(sit,11.2,10.4,38),'chest':-14,'head':6}),(.38,{**paw(sit,11.6,9,14),'chest':-15,'head':4}),(.55,paw(sit,6.4,7,20)),(L,sit)]); z['thread']=thr(t*9); return z
hold=lambda q:{**paw(sit,10.6,12.2+q,34),'chest':-13,'neck':20,'head':9}
def f_cast(t,L): p=tau*t/L; z=alive(hold(.35*sin(p)),t,L,3); z['ears']=(-4,0); return z
def f_fate(t,L):
    """she turns fate: looks at the thread, lifts a paw as if it were nothing, touches it, and holds still while it lights up; then back to her seat"""
    z=path(t,[(0,sit),(.35,{**sit,'head':10}),(.8,hold(1.6)),(.98,hold(0)),(1.75,hold(0)),(2.15,{**sit,'head':6}),(L,sit)]); q=path(t,[(0,0),(.95,0),(1.1,1),(1.7,1),(2.2,0)]); z['tail']=[mix(a,(b[0]*.9,b[1]+(6 if i>4 else 0)),q) for i,(a,b) in enumerate(zip(z['tail'],UP))]; z['thread']=thr(t*7,1+q); z['ears']=(-8*q,-4*q); z['lid']=blink(t,2.2); return z
def f_hurt(t,L): return path(t,[(0,stand),(.1,{**crouch,'ears':(-40,16),'lid':1,'head':-6}),(L,stand)])
def unravel(u,z,t):                                       # she comes apart: the tail pays out, she gets thin and is gone
    z=dict(z); z['thread']=thr(t*14,1+2*u); z['hroll']=16*u*sin(t*9); z['root']=dict(rotation=(0,200*u*u,0),position=(0,3*u,0),scale=(max(.02,1-u**1.5),max(.02,1+.5*u*(1-u)*2-u**3),max(.02,1-u**1.5))); z['tail']=[(a*(1-u),b*(1-u)+22*u) for a,b in z['tail']]; return z
def f_death(t,L): return unravel(sm(max(0,min(1,(t-.5)/(L-.6)))),path(t,[(0,stand),(.6,{**crouch,'lid':1})]),t)
def f_spawn(t,L): return unravel(1-sm(min(1,t/(L*.65))),path(t,[(0,stand),(L*.7,stand),(L,stand)]),t)
def f_trans(t,L): return unravel(sin(pi*t/L)**2*.8,stand,t)
F=dict(idle=(f_idle,1,24),walk=(f_walk,1,20),run=(f_run,1,16),attack=(f_tap,0,18),cast=(f_cast,1,16),cast_big=(f_fate,0,40),hurt=(f_hurt,0,10),transform=(f_trans,0,30),death=(f_death,0,34),spawn=(f_spawn,0,30),sit=(f_sit,1,32),look_round=(f_look,1,40),sleep=(f_sleep,1,24),jump=(f_jump,0,18),land=(f_land,0,20))
NEW=dict(look_round=4.,sleep=4.8,jump=.9,land=1.1); res={}
assert set(OLD)<=set(F),set(OLD)-set(F)
for k,(f,loop,n) in F.items():
    L=NEW.get(k) or OLD[k]['animation_length']; b={}
    for i in range(n+1):
        t=L*i/n; pose=solve(f(t,L)); q='%.3f'%t
        for bn,tr in pose.items():
            for ch,v in tr.items(): b.setdefault(bn,{}).setdefault(ch,{})[q]=[round(x,2 if ch!='scale' else 3) for x in v]
    for bn,tr in b.items():                                 # no jumps by a full turn between keys
        ks=list(tr.get('rotation',{}))
        for a,c in zip(ks,ks[1:]):
            for j in range(3):
                while tr['rotation'][c][j]-tr['rotation'][a][j]>180: tr['rotation'][c][j]-=360
                while tr['rotation'][c][j]-tr['rotation'][a][j]<-180: tr['rotation'][c][j]+=360
        for ch in list(tr):
            v=list(tr[ch].values())
            if all(x==v[0] for x in v): tr[ch]={'0.000':v[0]}
    if loop: 
        for bn,tr in b.items():
            for ch,kv in tr.items(): 
                v=list(kv.values()); assert all(abs(x-y)<2.5 for x,y in zip(v[0],v[-1])),(k,bn,ch,v[0],v[-1])
    res[k]=dict(loop=bool(loop),animation_length=L,bones=b)
p=f'{out}/rouge.animation.json'; json.dump({'format_version':'1.8.0','animations':res},open(p,'w'),separators=(',',':')); import os; print(len(res),'clips',os.path.getsize(p)//1024,'KB')
