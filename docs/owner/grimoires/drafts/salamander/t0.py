import json
A='/home/user/Black-Clover-Tensura-Addon/src/main/resources/assets/anime_multiverse/'; O='/tmp/claude-0/s/965077976365/scratchpad/magic/work/salamander/shots/'
J=[]
for n,k,z in(('dragon',1/16,3.2),('salamander',1/6,1.5)):
    J.append(dict(out=O+'t_'+n+'.png',size=[500,500],samples=8,cam=[[-9,-18,8],[0,0,6],45],models=[dict(geo=A+f'geo/entity/firecast_{n}.geo.json',tex=A+f'textures/entity/firecast_{n}.png',fx=A+f'geo/entity/firecast_{n}_fx.geo.json',fxtex=A+f'textures/entity/firecast_{n}_fx.png',anim=A+f'animations/entity/firecast_{n}.animation.json',clip='idle',t=0,scale=k,at=[0,0,z])]))
json.dump(J,open(O+'t0.json','w'))
