import sys; sys.argv=['x']; exec(open('oldfilm2.py').read().split('cls=classes')[0]); from PIL import Image
import spells, numpy as np
size(1600,900)
N={"stasis":((1.9,1.75,3.3),(0,.95,0)),"clock":((5,1.7,11.5),(0,8.4,0)),"rewind":((1.9,2.2,3.1),(0,.8,0)),"accel":((1.8,2.0,3.0),(0,.95,0)),"chains":((1.8,1.8,3.2),(0,.85,0)),"trinity":((2.6,2.2,5.0),(0,1.25,0))}
for k,(e,l) in N.items():
    x=V[k]; K="near"+k; pp=x[9]; SP[K]=(K,(e,l),[(0,0,FOE)]+([(3,2,FOE)] if pp==2 else []),[],[],x[5],9); a=np.asarray(spells.bg_of(K,tuple(map(tuple,spells.people(K,0))))[0]); Image.fromarray((a*255).clip(0,255).astype('uint8')).save('/tmp/claude-0/s/965077976365/scratchpad/flow/film/bgn_%s.png'%k); print(k,*[",".join(map(str,v)) for v in (e,l)],x[5])
