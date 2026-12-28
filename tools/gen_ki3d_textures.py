"""ki3d_*.png: every texture is 8 palettes side by side, 16 px each; V repeats."""
import numpy as np
from PIL import Image
OUT="src/main/resources/assets/anime_multiverse/textures/particle/"   # run from the repo root
hx=lambda s:[int(s[i:i+2],16) for i in (0,2,4)]
PAL=["0c3fa8 1f74e8 45b4ff 9be4ff f4fdff","a85a00 e89008 ffc81e ffea78 fffbe0","7a0512 c4101c f53428 ff8a60 ffe9d0","005f9e 00a0d8 1fd8f4 90f6ff f2ffff",
     "6d7894 a3aec8 d2dcf0 eef4ff ffffff","3a0a6e 6c1cb8 a644f0 d79aff faf0ff","8e0c34 d8203c ff5a48 ffa878 fff0dc","9a5200 d48808 f8bc20 ffe46a fffad0"]
PAL=np.array([[hx(c) for c in p.split()] for p in PAL],np.uint8)
def save(name,lev):
    lev=np.clip(lev,0,4).astype(int); h=lev.shape[0]; im=np.zeros((h,128,4),np.uint8); im[...,3]=255
    for i in range(8): im[:,i*16:i*16+16,:3]=PAL[i][lev]
    Image.fromarray(im).save(OUT+name+".png")
R=np.random.default_rng(5); y,x=np.mgrid[0:32,0:16]
a=np.full((32,16),2)                                              # flow: long streaks that run along the beam
for i in range(34):
    c,s,n,l=R.integers(16),R.integers(32),R.integers(5,17),R.choice([1,3,3,4]); a[(s+np.arange(n))%32,c]=l
    if l==4: a[(s+np.arange(n))%32,(c+1)%16]=3
save("ki3d_flow",a)
yy,xx=np.mgrid[0:16,0:16]                                         # core: bright cells with darker seams
g=np.zeros((16,16)); pts=[(R.random()*16,R.random()*16) for _ in range(9)]
D=np.sort(np.stack([np.hypot(np.minimum(abs(xx-px),16-abs(xx-px)),np.minimum(abs(yy-py),16-abs(yy-py))) for px,py in pts]),0); e=D[1]-D[0]
save("ki3d_core",np.where(e<.7,3,4))
f=np.where(yy>11,4,np.where(yy>7,3,np.where(yy>3,2,1)));           # flame: v=1 the hot foot, v=0 the tip
f+=((xx*5+yy*3)%7==0)*1-((xx*3+yy*5)%9==0)*1; f[:, [0,15,7,8]]-=(yy[:, [0,15,7,8]]<12); save("ki3d_flame",f)
s=np.full((16,16),2)                                              # scales: rows of small arcs
for r in range(4):
    d=np.min([np.hypot((xx-c*4-(r%2)*2+8)%16-8,yy-r*4) for c in range(4)],0); m=(yy>=r*4)&(yy<r*4+4); s=np.where(m,np.where(d<1.1,3,np.where(d<3.0,2,1)),s)
save("ki3d_scale",s)
h=np.full((16,16),4); h[:, [0,7,8,15]]=3; h[(xx+yy)%7==0]=3; save("ki3d_hot",h)
rk=np.array([hx(c) for c in "3e3a3c 5a5352 776e68 8f8579 a99d8c".split()],np.uint8); q=np.clip(2+R.integers(-1,2,(16,16))+(R.random((16,16))>.85),0,4); q[0]=3; q[-1]=0; im=np.zeros((16,128,4),np.uint8); im[...,3]=255; im[...,:3]=rk[np.tile(q,(1,8))]; Image.fromarray(im).save(OUT+"ki3d_rock.png")

n=64; yy,xx=np.mgrid[0:n,0:n]; d=np.clip(1-np.hypot(xx-31.5,yy-31.5)/31.5,0,1); g=np.zeros((n,n,4),np.uint8); g[...,:3]=255; g[...,3]=np.round(255*d**2.2); Image.fromarray(g).save(OUT+"ki3d_glow.png")
