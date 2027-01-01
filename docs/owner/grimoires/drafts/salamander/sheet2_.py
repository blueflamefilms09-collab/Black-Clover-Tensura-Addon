"""the two sheets BEFORE / AFTER at Veldanava's light, and the third: bearer, sizes, moods, levels of detail"""
from q import *
V_=[('front',0),('side',90),('back',180),('three quarter',38)]
sx=lambda n,a:{('dragon',38):-1.3,('dragon',90):0}.get((n,a),0)
def big(n,k,z,part):
    J=[]
    for new in(False,True):
        if part and not new and k<.1 and False: continue
        for v,a in V_: J.append(dict(out=f'{O}/shots/s2_{n}_{int(new)}_{a}.png',size=[460,460],samples=10,cam=[[0,-22,8.2 if a!=180 else 10],[sx(n,a),0,6.6 if n=="dragon" else 6.2],38 if a==180 and n=='dragon' else 44 if n=='dragon' else 48],models=[model(n,a,'idle',.6,new=new,k=k,at=[0,0,z])]))
    return J
if __name__=='__main__':
    w=sys.argv[1]
    if w=='big': run(big('dragon',1/20.5,2.7,0),'sb')
    if w=='day': run([dict(out=f'{O}/shots/s2_day_{n}_{a}.png',size=[460,460],samples=10,day=1,cam=[[0,-22,8.2],[sx(n,a),0,6.4],44],models=[model(n,a,'idle',.6,k=k,at=[0,0,z])]) for n,k,z in(('dragon',1/20.5,2.7),('salamander',1/4.9,2.2)) for a in(38,150)],'sd')
    if w=='small': run(big('salamander',1/4.9,2.2,0),'ss')
    if w=='veld': run([dict(out=f'{O}/shots/s2_veld_{a}.png',size=[460,460],samples=10,cam=[[0,-22,8.2 if a!=180 else 10],[0,0,6.6],48],models=[dict(veld=True,scale=.92,turn=a)]) for a in(0,38)],'sv')
