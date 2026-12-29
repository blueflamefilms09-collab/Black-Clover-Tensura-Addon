from q import *
run([dict(out=f'{O}/shots/p_salamander_{c}.png',size=[330,330],samples=6,cam=[[0,-22,8.2],[0,0,5.9],42],models=[model('salamander',34,c,t,k=1/6.2,at=[0,0,2.6],face=f)]) for c,t,f in(('sleepy_curl',1.,'sleepy'),('head_tilt',.6,None))],'t2'); grid([f'{O}/shots/p_salamander_{c}.png' for c in('sleepy_curl','head_tilt')],2,O+'/shots/t.png')
