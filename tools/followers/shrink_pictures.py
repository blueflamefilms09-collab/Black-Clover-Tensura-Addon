"""Shrinks the pictures of the followers without changing a pixel (pip install pyoxipng). Run from the root of the repository."""
import glob,io,json,os,re,sys,numpy as np,oxipng
from PIL import Image
R='src/main/resources/assets/anime_multiverse/'
v=glob.glob(R+'textures/entity/gacha/**/*.png',recursive=True)+glob.glob(R+'textures/particle/magic_*.png')
v+=[p for p in glob.glob(R+'textures/**/*.png',recursive=True) if 'icon' in p and 'follower' in p]
v=sorted(set(v)); a=b=0
px=lambda d:np.asarray(Image.open(io.BytesIO(d)).convert('RGBA'))
for p in v:
    d=open(p,'rb').read(); n=oxipng.optimize_from_memory(d,level=5); a+=len(d)
    if len(n)<len(d) and np.array_equal(px(d),px(n)): open(p,'wb').write(n); b+=len(n)
    else: b+=len(d)
print(len(v),a/1e6,b/1e6)
