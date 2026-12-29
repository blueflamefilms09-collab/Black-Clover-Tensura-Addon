"""a short film of the moves: sit and look round, walk, jump to a shoulder, sleep, and the touch that lights the thread"""
from r import *
from sheets import man
import math,sys,glob; FPS=12; K=.42; k=K*.28

def shot_(i,t):
    if i==0: return [cat('sit',t,25)] if t<1 else [cat('look_round',t-1,25)],[],[[0,-22,7.5],[0,0,5.0],32]
    if i==1: L=1.1; x=-7+t*4.6; return [cat('walk',t%L,90,at=(x,0,0))],[],[[0,-24,7],[-.6,0,5.2],27]
    if i==2:
        A,B=(-4.4,-3.4,8.2),(2.52*math.cos(math.radians(-20)),-.86,K*24); m=[man(K,turn=-20),man(K,at=(-4.4,-3.4,8.2-32.4*K),turn=25)]           # she leaves the ground at .62 s of the jump and lands at .12 s of the landing
        a,b=.62,1.05; f=min(1,max(0,(t-a)/(b-a))); P=[A[j]+(B[j]-A[j])*f for j in range(3)]; P[2]+=1.5*4*f*(1-f)*.5; turn=70-80*max(0,min(1,(t-.85)/.7))
        q=('jump',min(t,.9)) if t<.9 else ('land',min(t-.9,1.09)) if t<2 else ('sit',t-2)
        return m+[cat(q[0],q[1],turn,k=k,at=P)],[],[[0,-26,11.5],[-1,0,9.9],58]
    if i==3: return [cat('sleep',t,40)],[],[[0,-22,9],[-.6,0,2.6],38]
    s=1/2.6; m=cat('cast_big',min(t,2.39),90) if t<2.4 else cat('sit',t-2.4,90); r=max(0,(t-.98)*16); cu=[]          # the thread hangs in front of her paw, dull; from the paw outward it lights up
    for j in range(-40,41):
        z=j*.24; x=10.9*s+.25+.25*math.sin(z*.8+.3*math.sin(t*2)); d=abs(z); on=d<r; hot=on and d>r-1.4
        cu.append([[x,1.8*s*1.0,z+11.8*s],.25 if not hot else .3,([.9,.1,.03] if hot else [.5,0,0]) if on else [.035,0,0],1.5 if hot else 1.0])
    return [m],cu,[[0,-22,7.5],[1.2,0,5.3],31]
LEN=[4.6,3.0,2.6,2.4,3.2]
def jobs():
    J=[]
    for i,T in enumerate(LEN):
        for f in range(round(T*FPS)): m,c,cam=shot_(i,f/FPS); J.append(dict(out=f'{O}/shots/f/{len(J):04d}.png',size=[640,400],samples=5,cam=cam,models=m,cubes=c))
    return J
if __name__=='__main__':
    os.makedirs(O+'/shots/f',exist_ok=True); J=jobs(); a=sys.argv[1:]
    if a[0]=='t':
        n=[10,30,70,88,95,97,99,101,107,116,140,166]; J=[J[x] for x in n]; [x.update(out=x['out'].replace('/f/','/ft_')) for x in J]; run(J,'ft'); grid([x['out'] for x in J],4,O+'/shots/ft.png',[str(x) for x in n])
    else: J=[x for x in J if not os.path.exists(x['out'])][:int(a[0])]; run(J,'film'); print('left',len([x for x in jobs() if not os.path.exists(x['out'])]))
