from q import *
J=[dict(out=f'{O}/shots/b_{i}.png',size=[760,760],samples=12,cam=c,models=m) for i,(c,m) in enumerate([
 ([[0,-20,6],[0,0,8.2],50],[model('dragon',22,t=.6)]),
 ([[0,-20.2,3.7],[0,0,7.4],48],[dict(veld=True,scale=1,turn=22)]),
 ([[0,-20,8],[0,0,6.4],62],[model('salamander',22,t=.6)]),
 ([[0,-20,8],[0,0,6.4],55],[model('dragon',150,t=.6,k=1/22)])])]
run(J,'b'); grid([j['out'] for j in J],2,O+'/shots/b.png')
