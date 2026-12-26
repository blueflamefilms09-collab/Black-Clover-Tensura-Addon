"""Puts sky, moon and mist behind and into the render."""
import sys, numpy as np
from PIL import Image, ImageFilter
S,out=sys.argv[1:3]        # folder with r.png and d.png of hall.py back, sky.png and moon.png; the picture shows 512 x 288 menu units
r=Image.open(f'{S}/r.png').convert('RGBA'); W,H=r.size; k=W/2048
sky=Image.open(f'{S}/sky.png').convert('RGB').resize((W,H),0).convert('RGBA'); m=Image.open(f'{S}/moon.png'); ms=int(500*k); m=m.resize((ms,ms),0); q=np.array(m,float); q[...,:3]*=[.62,.68,.78]; m=Image.fromarray(q.astype('uint8')); mx,my=int(624*k),int(96*k)
halo=Image.new('L',(W,H)); halo.paste(m.getchannel('A'),(mx,my)); h1=np.array(halo.filter(ImageFilter.GaussianBlur(110*k)),float)/255
s=np.array(sky,float)[...,:3]; s=s+h1[...,None]*np.array([70,95,150]); sky=Image.fromarray(np.clip(s,0,255).astype('uint8')).convert('RGBA'); sky.alpha_composite(m,(mx,my))
b=np.array(sky,float)[...,:3]/255; f=np.array(r,float)/255; a=f[...,3:]; c=f[...,:3]
d=np.array(Image.open(f'{S}/d.png').convert('L').resize((W,H)),float)/255*50; yy=np.linspace(0,1,H)[:,None]
mist=np.clip((d-21)/22,0,1)*(.30+.45*np.clip((yy-.25)/.6,0,1)); mist=mist[...,None]; col=np.array([.20,.29,.50])+h1[...,None]*np.array([.28,.3,.3])
c=c*(1-mist)+col*mist; o=c*a+b*(1-a)
im=Image.fromarray((np.clip(o,0,1)*255).astype('uint8')); g=np.array(im,float)/255; br=np.clip(g-.72,0,1)
bl=np.array(Image.fromarray((br*255).astype('uint8')).filter(ImageFilter.GaussianBlur(14*k)),float)/255; g=g+bl*.7
yy,xx=np.mgrid[-1:1:H*1j,-1:1:W*1j]; v=1-.42*np.clip(np.hypot(xx*.95,yy*.85)-.55,0,1)
Image.fromarray((np.clip(g*v[...,None],0,1)*255).astype('uint8')).save(out)
