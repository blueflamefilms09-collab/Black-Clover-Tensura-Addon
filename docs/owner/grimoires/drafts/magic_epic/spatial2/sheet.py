"""One sheet pair for the whole spatial book: the gates' sheet with Langris' static and Finral's blazing balls in the row of the old torn rim, and the book's firm sheet with the grove of the gates in its empty middle.  python3 sheet.py"""
import numpy as np
from PIL import Image
g=np.random.default_rng(5); sm=lambda a,b,x:(lambda t:t*t*(3-2*t))(np.clip((x-a)/(b-a),0,1))
own=np.asarray(Image.open('gate/tex/magic_own_draft.png'))[...,3].astype(float)/255
own[512:640]=0
def noise(n,c):                                                          # wraps round on both sides
    a=g.random((c,c));x=np.arange(n)*c/n;i=x.astype(int);f=x-i;f=f*f*(3-2*f);j=(i+1)%c;A=a[i][:,i];B=a[i][:,j];C=a[j][:,i];D=a[j][:,j];return (A*(1-f)+B*f)*(1-f[:,None])+(C*(1-f)+D*f)*f[:,None]
for k in range(4):                                                       # static: worms of light, four pictures, pixels of two
    r=.62*(1-np.abs(2*noise(64,16)-1)**.6)+.38*(1-np.abs(2*noise(64,30)-1)**.6);r+=.28*(g.random((64,64))-.5);r=np.round(np.clip((r-np.quantile(r,.38))/(np.quantile(r,.96)-np.quantile(r,.38)),0,1)*4)/4
    own[512:640,k*128:k*128+128]=r.repeat(2,0).repeat(2,1)
n=128;y,x=np.mgrid[0:n,0:n];X=(x-63.5)/64;Y=(y-63.5)/64;R=np.hypot(X,Y);A=np.arctan2(Y,X)/(2*np.pi)+.5
def spikes(num,lo,hi,seed):                                              # a ball with a jagged rim of flames, uneven
    q=np.random.default_rng(seed);h=q.uniform(.45,1,num);p=q.uniform(-.25,.25,num);u=A*num;i=u.astype(int)%num;f=u%1;t=np.clip(1-np.abs(f-.5-p[i])/(.5+np.abs(p[i])),0,1);return lo+(hi-lo)*h[i]*t**1.4
for k,(num,lo,hi,w) in enumerate(((17,.60,.98,.03),(17,.44,.76,.05))):   # first the green one, on it the pale heart
    own[512:640,512+k*128:640+k*128]=sm(1,-1,(R-spikes(num,lo,hi,3+k))/w)*(R<1)
own[512:640,768:896]=np.clip(np.exp(-((R-.80)/.055)**2)+.9*np.exp(-((R-.70)/.16)**2)*(R<.80),0,1)      # thin smooth rim, light falling inwards
t=(np.arange(128)/127)[None];b=np.linspace(-1,1,128)[:,None];own[512:640,896:1024]=0
rgba=np.full((1024,1024,4),255,np.uint8);rgba[...,3]=np.round(np.clip(own,0,1)*31)/31*255;Image.fromarray(rgba,'RGBA').save('tex/magic_own_draft.png',optimize=True)
kit=np.asarray(Image.open('old2/magic_kit_draft.png').convert('RGBA')).copy();kit[128:384]=np.asarray(Image.open('gate/tex/magic_kit_draft.png').convert('RGBA'))[0:256];Image.fromarray(kit).save('tex/magic_kit_draft.png',optimize=True)
