from q import *
import os,geomath as G, numpy as np, random, math, sys
C={}
def mouth(n,clip,t,k,at,turn):
    if n not in C: C[n]=(G.load(f'{O}/out/firecast_{n}_fx.geo.json')[0],G.clips(f'{O}/out/firecast_{n}.animation.json'))
    B,A=C[n]; q=[Q for Q,_,b in G.pose(B,A[clip],t) if b=='jaw'][0]; q=np.array(q); c=q.mean(0); d=np.cross(q[1]-q[0],q[3]-q[0]); d/=np.linalg.norm(d); d*=-1 if d[1]>0 else 1; a=math.radians(turn); R=np.array([[math.cos(a),-math.sin(a),0],[math.sin(a),math.cos(a),0],[0,0,1]]); return np.array(at)+k*(R@c),R@np.array((0,-1,-.12))
def breath(n,t,L,k,at,turn,size):
    """the preview's own fire: in the game the page's spell leaves the mouth here"""
    if t<.8*L/2: return [],[]
    r=random.Random(3); out=[]
    for i in range(170):
        b=(.8+.72*i/170)*L/2; age=t-b; v=[r.gauss(0,.1) for _ in range(3)]; sp=r.uniform(.8,1.2)*11*size; life=.5; z=r.uniform(.7,1.3)
        if not 0<=age<life: continue
        p,d=mouth(n,'breathe',b,k,at,turn); f=age/life; q=p+(d+np.array(v))*sp*age; q[2]+=1.3*size*f*f; col=[(1,.5,.06),(1,.24,.01),(.7,.07,0),(.3,.02,0)][min(3,int(f*4))]; out.append([[float(x) for x in q],size*z*(.2+.75*f),col,[1.,.6,.4,.22][min(3,int(f*4))]])
    p,d=mouth(n,'breathe',t,k,at,turn); on=min(1,max(0,(1.6*L/2-t)*6)); return out,[['POINT',[float(x) for x in p+d*1.2*size],[1,.45,.12],500*on*size**2+1,.6]]
def frame(i,clip,t,sz=(640,370),sam=5):
    M=[];cu=[];li=[]; F=((1/25,[-3.4,0,3.9],24,.9),(1/9.5,[6.0,-3,2.4],-26,.55)) if clip!='breathe' else ((1/25,[-6.0,0,3.5],62,.9),(1/13,[2.2,-5,2.6],62,.42))
    for n,(k,at,turn,s) in zip(('dragon','salamander'),F):
        L={'dragon':2.0,'salamander':1.6}[n]; M.append(model(n,turn,clip,t if clip!='breathe' else min(t,L),k=k,at=at))
        if clip=='breathe' and t<L: a,b=breath(n,t,L,k,at,turn,s); cu+=a; li+=b
    return dict(out=f'{O}/shots/f/{i:04d}.png',size=list(sz),samples=sam,cam=[[0,-24,7.4],[0.2,0,5.6],42],models=M,cubes=cu,lights=li)
def jobs(FPS=10):
    J=[]
    for clip,T in(('idle',3.2),('look_round',3.6),('fly',2.8),('breathe',2.2)):
        for f in range(round(T*FPS)): J.append(frame(len(J),clip,f/FPS))
    return J
if __name__=='__main__':
    os.makedirs(O+'/shots/f',exist_ok=True); J=jobs(); a=sys.argv[1:]
    if a[0]=='t': J=[J[int(x)] for x in a[1:]]; run(J,'ft'); grid([j['out'] for j in J],2,O+'/shots/ft.png')
    else:                      # a chunk: what is still missing, for at most n frames
        J=[j for j in J if not os.path.exists(j['out'])][:int(a[0])]; run(J,'film'); print('left',len([j for j in jobs() if not os.path.exists(j['out'])]))
