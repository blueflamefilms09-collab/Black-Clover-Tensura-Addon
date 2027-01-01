import sys; sys.argv=['x']; exec(open('oldfilm2.py').read().split('cls=classes')[0]); from PIL import Image
import spells, numpy as np
size(960,540)
for k,x in V.items():
    K="old"+k; pp=x[9]; SP[K]=(K,(x[7],x[8]),[(0,0,FOE)]+([(3,2,FOE)] if pp==2 else []),[],[],x[5],9); g=spells.bg_of(K,tuple(map(tuple,spells.people(K,0)))); a=np.asarray(g[0]); print(k,a.shape,a.dtype,a.max(),len(g)); Image.fromarray(a.astype('uint8') if a.max()>2 else (a*255).clip(0,255).astype('uint8')).save('/tmp/claude-0/s/965077976365/scratchpad/flow/film/bg_%s.png'%k)
