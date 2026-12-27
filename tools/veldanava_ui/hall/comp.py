"""Puts sky, moon and mist into the two layers of the hall: comp.py <folder> -> hall.png (sky and wall) and front.png (all in front of the wings)."""
import sys, numpy as np
from PIL import Image, ImageFilter
S=sys.argv[1]        # folder with <layer>_r.png and <layer>_d.png of hall.py, sky.png and moon.png; the picture shows 512 x 288 menu units
R=Image.open(f'{S}/back_r.png'); W,H=R.size; k=W/2048
sky=Image.open(f'{S}/sky.png').convert('RGB').resize((W,H),0).convert('RGBA'); m=Image.open(f'{S}/moon.png'); ms=int(500*k); m=m.resize((ms,ms),0); q=np.array(m,float); q[...,:3]*=[.62,.68,.78]; m=Image.fromarray(q.astype('uint8')); mx,my=int(624*k),int(96*k)
halo=Image.new('L',(W,H)); halo.paste(m.getchannel('A'),(mx,my)); h1=np.array(halo.filter(ImageFilter.GaussianBlur(110*k)),float)/255
s=np.array(sky,float)[...,:3]; s=s+h1[...,None]*np.array([70,95,150]); sky=Image.fromarray(np.clip(s,0,255).astype('uint8')).convert('RGBA'); sky.alpha_composite(m,(mx,my)); o=np.array(sky,float)[...,:3]/255
yy=np.linspace(0,1,H)[:,None]; col=np.array([.20,.29,.50])+h1[...,None]*np.array([.28,.3,.3]); L={}
for n in('back','front'):
    f=np.array(Image.open(f'{S}/{n}_r.png').convert('RGBA'),float)/255; d=np.array(Image.open(f'{S}/{n}_d.png').convert('L').resize((W,H)),float)/255*50; mist=(np.clip((d-21)/22,0,1)*(.30+.45*np.clip((yy-.25)/.6,0,1)))[...,None]; L[n]=((f[...,:3]*(1-mist)+col*mist)*f[...,3:],f[...,3:])
wall=L['back'][0]+o*(1-L['back'][1]); c,a=L['front']; g=c+wall*(1-a)
bl=np.array(Image.fromarray((np.clip(g-.72,0,1)*255).astype('uint8')).filter(ImageFilter.GaussianBlur(14*k)),float)/255*.7
Y,X=np.mgrid[-1:1:H*1j,-1:1:W*1j]; v=(1-.42*np.clip(np.hypot(X*.95,Y*.85)-.55,0,1))[...,None]; b8=lambda x:(np.clip(x,0,1)*255).round().astype('uint8')
Image.fromarray(b8((wall+bl*(1-a))*v)).save(f'{S}/hall.png'); m=(c+bl*a)*v; soft=lambda x:np.array(Image.fromarray((x*255).clip(0,255).round().astype('uint8')).filter(ImageFilter.GaussianBlur(3)),float)/255
s=soft(a[...,0])[...,None]; rgb=np.where(a>.02,m/np.maximum(a,.02),np.where(s>.01,soft(m)/np.maximum(s,.01),0)); Image.fromarray(np.dstack([b8(rgb),b8(a)])).save(f'{S}/front.png')          # the colour runs on a little past every edge: no dark rim
