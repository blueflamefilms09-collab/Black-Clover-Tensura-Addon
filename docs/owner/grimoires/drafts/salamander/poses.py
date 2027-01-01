"""every other clip on the new bones, one picture each at its strongest moment"""
from q import *
import geomath as G
J=[];N=[]
for n,k,z,la,cs in(('dragon',1/27,3.4,6.4,('hover','roar','wing_display','claw_swipe','hurt','descend','land','perch')),('salamander',1/6.2,2.6,5.9,('grip_tighten','head_tilt','tail_flick','wing_stretch','yawn','flinch','puff_up','sleepy_curl'))):
    A=G.clips(f'{O}/out/firecast_{n}.animation.json')
    for c in cs: J.append(dict(out=f'{O}/shots/p_{n}_{c}.png',size=[330,330],samples=6,cam=[[0,-22,8.2],[0,0,la],42],models=[model(n,34,c,A[c]['animation_length']*(1 if c=='sleepy_curl' else .5),k=k,at=[0,0,z],face='sleepy' if c=='sleepy_curl' else None)])); N.append(c)
run(J,'poses'); grid([j['out'] for j in J],8,O+'/shots/poses.png',N)
