from r import *
T=[('sit',.4,28,0,0),('sit',.4,0,1,0),('sit',.4,90,0,0),('sit',.4,30,1,1),('walk',.2,60,0,0),('run',.1,75,0,0),('sleep',1,35,0,0),('sleep',1,35,0,1),('cast_big',1.3,50,0,0),('idle',.3,40,1,0),('jump',.55,60,0,0),('look_round',1.2,10,0,0)]
if __name__=='__main__': run([dict(out=f'{O}/shots/t{i}.png',size=[400,360],samples=8,day=d,cam=[[0,-22,7] if not u else [0,-14,18],[0,0,3.8] if not u else [0,0,2],42],models=[cat(c,t,a)]) for i,(c,t,a,d,u) in enumerate(T)],'t'); grid([f'{O}/shots/t{i}.png' for i in range(12)],4,O+'/shots/t.png',[x[0] for x in T])
