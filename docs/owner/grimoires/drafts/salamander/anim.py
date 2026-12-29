"""writes the clips of both forms: idle, perch, fly, hover, breathe and look_round are new; every other pose keeps its present data. All clips get the licking fire and the throat's light."""
import json,math,sys,random
A='/home/user/Black-Clover-Tensura-Addon/src/main/resources/assets/anime_multiverse/animations/entity/'; out=sys.argv[1]; TAU=math.tau; S=math.sin
def ease(t,keys):
    """smooth curve through (time, value)"""
    if t<=keys[0][0]: return keys[0][1]
    for (a,p),(b,q) in zip(keys,keys[1:]):
        if t<=b: f=(t-a)/(b-a); f=f*f*(3-2*f); return p+(q-p)*f
    return keys[-1][1]
def bake(L,n,f):
    r={}
    for i in range(n+1):
        t=L*i/n; k='%.3f'%t
        for b,tr in f(t).items():
            for ch,v in tr.items(): r.setdefault(b,{}).setdefault(ch,{})[k]=[round(x,3) for x in v]
    return r
def clip(L,loop,n,f): return dict(loop=loop,animation_length=L,bones=bake(L,n,f))
R=lambda *v:dict(rotation=v)
def rig(form):
    g=json.load(open(f'{out}/firecast_{form}_fx.geo.json'))['minecraft:geometry'][0]['bones']; h=json.load(open(f'{out}/firecast_{form}.geo.json'))['minecraft:geometry'][0]['bones']; return sorted({b['name'] for b in g+h})
def make(form):
    big=form=='dragon'; B=rig(form); NT=14 if big else 12; NN=4 if big else 2; old=json.load(open(A+f'firecast_{form}.animation.json'))['animations']; Z=1 if big else .14
    def tail(p,ay,ax,lag=.45): return {f't{i}':R(ax*S(p-i*lag+1),ay*S(p-i*lag),0) for i in range(NT)}|{'tail_tip':R(ax*S(p-NT*lag+1)*1.5,ay*S(p-NT*lag)*1.6,0)}
    def wings(raise_,fold,fan,sweep=0):
        r={}
        for n,s in(('L',1),('R',-1)):
            r['wing_'+n]=R(0,s*sweep,s*raise_); r['wingout_'+n]=R(0,0,s*fold)
            for k in range(4): r[f'wf{k+1}_{n}']=R(0,s*fan*(k-.5)*.5,s*fold*.25) if k<3 else R(0,0,0)
        return r
    def idle(L,yaw=5,look=None,up=0,sw=0):
        def f(t):
            p=TAU*t/L; y=look(t) if look else yaw*S(p); r=tail(p,3.0 if big else 3.6,1.1); r|=wings(3.2*S(p-.5)+(0 if big else 5*max(0,S(p*3+1))*max(0,S(p))**4)+up,2.6*S(p-1.1),2.*S(p-1.5),sw)
            for i in range(NN): r[f'neck{i+1}']=R(1.9*S(p-i*.55),y/NN*.6,0)
            r['head']=R(-2.6*S(p-.55*NN),y*.5,(look(t+.12)-look(t-.12))*.35 if look else 1.5*S(p+.6)); r['jaw']=R(-1.6-1.6*S(p-.4),0,0); r['body']=dict(position=(0,.55*S(p)*(2 if big else .35),0),rotation=(.7*S(p-.3),0,0))
            c=1+.016*S(p); 
            if big: r['chest']=dict(scale=(c,c,1+.03*S(p)))
            for n,s in(('L',1),('R',-1)):
                r['arm_'+n]=R(1.6*S(p+.7),0,s*1.4*S(p)); r['fore_'+n]=R(2.2*S(p+.2),0,0)
                if big: r['hand_'+n]=R(3.5*S(p-.5),0,0)
            return r
        return f
    def fly(L,a):
        def f(t):
            p=TAU*t/L; q=p+.35*S(p); up=S(q); r=tail(p,1.6,3.2,.5); r|=wings(a*up+(4 if big else -4),a*.62*S(q-1.05),4*S(q-1.4),5*S(q+1.2))
            r['body']=dict(position=(0,(-6 if big else -.9)*S(q-.55),0),rotation=(-3+2.4*S(q-.9),0,0))
            for i in range(NN): r[f'neck{i+1}']=R(1.4*S(q-.8-i*.4)+.8,0,0)
            r['head']=R(-2.2*S(q-1.2)-1,0,0); r['jaw']=R(-2-1.2*S(p),0,0)
            for n,s in(('L',1),('R',-1)): r['arm_'+n]=R(7+3*S(q-.8),0,s*4); r['fore_'+n]=R(6+3*S(q-1.2),0,0); r['hand_'+n]=R(-12+4*S(q-1.6),0,0); r['leg_'+n]=R((-26 if big else -14)+4*S(q-.8),0,s*3); r['shin_'+n]=R((22 if big else 10)+5*S(q-1.3),0,0); r['foot_'+n]=R(-24+5*S(q-1.7),0,0)
            return r
        return f
    def breathe(L):
        u=L/2.
        def f(t):
            t=t/u; k=lambda *q:ease(t,q); fire=k((.72,0),(.84,1),(1.5,1),(1.72,0)); sh=fire*S(t*70); back=k((0,0),(.52,1),(.66,1),(.84,-.75),(1.5,-.6),(2,0)); r=tail(TAU*t/2,2.2,1.6); r|=wings(k((0,0),(.55,17),(.85,-7),(1.45,-5),(2,0)),k((0,0),(.55,9),(.9,-5),(2,0)),k((0,0),(.55,5),(.9,-2),(2,0)))
            for i in range(NN): r[f'neck{i+1}']=R(back*(9 if big else 8)+sh*.35,0,0)
            r['head']=R(-back*(19 if big else 12)-6*fire*(0 if big else -.6)+sh*.6,0,0); r['jaw']=R(-1.6-(33 if big else 30)*k((.62,0),(.82,1),(1.5,.96),(1.76,0))+sh*1.2,0,0)
            r['body']=dict(rotation=(back*3.2,0,0),position=(0,0,Z*back*4)); s=k((0,0),(.52,1),(.68,1),(.95,-.3),(2,0)); 
            if big: r['chest']=dict(scale=(1+.06*s,1+.05*s,1+.09*s))
            for n,q in(('L',1),('R',-1)): r['arm_'+n]=R(back*-9,0,q*8*s); r['fore_'+n]=R(back*6,0,0); r['hand_'+n]=R(-12*max(0,-back),0,0)
            return r
        return f
    def throat(t,L,on):
        """chest first, then segment by segment up the neck; stays lit while the fire pours out"""
        r={}; order=['throat4','throat0','throat1','throat2','throat3'] if big else ['throat1','throat0']
        for i,b in enumerate(order):
            a=.1+i*(.11 if big else .2); q=ease(t*2/L,[(a,.001),(a+.2,1.04),(1.45,1),(1.8,.001)]) if on else .001; q*=1+(.05*S(t*31+i) if on else 0); r[b]=dict(scale=(q,q,q))
        return r
    look=lambda t:ease(t,[(0,0),(.55,30),(1.35,30),(2.0,-27),(2.85,-27),(3.6,0)])
    N={'idle':clip(old['idle']['animation_length'],True,16,idle(old['idle']['animation_length'])),'perch':clip(old['perch']['animation_length'],True,16,idle(old['perch']['animation_length'],9,None,*((0,0) if big else (24,-34)))),
       'fly':clip(old['fly']['animation_length'],True,14,fly(old['fly']['animation_length'],27 if big else 30)),'breathe':clip(old['breathe']['animation_length'],False,24,breathe(old['breathe']['animation_length'])),'look_round':clip(3.6,True,24,idle(3.6,look=look))}
    if big: N['hover']=clip(old['hover']['animation_length'],True,16,fly(old['hover']['animation_length'],15))
    res={}
    for k in list(old)+['look_round']:
        c=N.get(k) or json.loads(json.dumps(old[k])); L=c['animation_length']; c['bones']={b:v for b,v in c['bones'].items() if b in B and b[:3]!='wf4'}; rng=random.Random(4)
        if not big and k in('sleepy_curl','head_tilt'):      # the big young head would dive into the shoulder: less nod, less roll
            for b in('neck1','neck2','head'):
                for t,v in c['bones'].get(b,{}).get('rotation',{}).items(): c['bones'][b]['rotation'][t]=[v[0]*.3,v[1]*1.15,v[2]*.65]
        cy=max(1,round(L*1.7)); n=cy*6
        def lick(t):
            r={}
            for b in fl:
                f0,g,q=ph[b]; p=TAU*t/L; a=S(p*cy+f0)+.5*S(p*(cy+1)+g); w=1.6 if b[:3]=='flt' else 1.; r[b]=dict(rotation=(7*w*a,0,8*w*S(p*cy+g)),scale=(1-.07*w*a,1+.17*w*a,1-.07*w*a))
            return r
        fl=[b for b in B if b[:2]=='fl' and b[2] in'_t']; ph={b:(rng.random()*6.3,rng.random()*6.3,0) for b in fl}
        c['bones']|=bake(L,n,lick); c['bones']|=bake(L,24,lambda t:throat(t,L,True)) if k=='breathe' else {b:{'scale':[.001]*3} for b in throat(0,1,False)}
        res[k]=c
    p=f'{out}/firecast_{form}.animation.json'; json.dump({'format_version':'1.8.0','animations':res},open(p,'w'),separators=(',',':')); import os; print(form,len(res),'clips',os.path.getsize(p)//1024,'KB')
make('dragon'); make('salamander')
