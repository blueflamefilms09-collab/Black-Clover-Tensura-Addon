"""The pictures of the new Black Thunder Awakening: its sigil, the edge of a black bolt, a tuft of the mane (height maps: the height is the alpha). fur + stripes come from Tiger.paint (Java), they follow the sculpted head."""
import sys, os
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
OUT=sys.argv[1]; tau=2*np.pi; S=1024; C=S/2
def save(name,a): o=np.full((*a.shape,4),255,np.uint8); o[...,3]=np.round(np.clip(a,0,1)*255/4)*4 if a.max()<=1.001 else a; Image.fromarray(o).save(f"{OUT}/{name}.png",optimize=True)
im=Image.new("L",(S,S)); d=ImageDraw.Draw(im)
P=lambda a,k:(C+np.sin(a)*k*C,C-np.cos(a)*k*C)
def circle(k,w): d.ellipse([C-k*C,C-k*C,C+k*C,C+k*C],outline=255,width=w)
def line(p,w): d.line(p,fill=255,width=w,joint="curve")
def bolt(a,k0,k1,w,zig=.05):     # a small bolt standing on a ring
    d.polygon([P(a-zig*.2,k1),P(a+zig,k0+(k1-k0)*.52),P(a+zig*.1,k0+(k1-k0)*.55),P(a+zig*.35,k0),P(a-zig,k0+(k1-k0)*.45),P(a-zig*.1,k0+(k1-k0)*.42)],fill=255)
# outer ring: two lines, teeth looking in, six seats for the strikes
circle(.975,8); circle(.93,4); circle(.825,5)
for i in range(48):
    a=tau*(i+.5)/48; d.polygon([P(a-.035,.928),P(a+.035,.928),P(a,.885)],fill=255)
for i in range(6):
    a=tau*i/6; x,y=P(a,.89); m=48; d.ellipse([x-m,y-m,x+m,y+m],outline=255,width=7,fill=0); q=np.array([(0,-34),(16,-4),(5,-4),(12,32),(-16,2),(-4,2)],float); c,s=np.cos(a),np.sin(a); d.polygon([(x+u*c-v*s,y+u*s+v*c) for u,v in q],fill=255)
# the script: claw strokes and bolts in turn
for i in range(18):
    a=tau*(i+.5)/18
    if i%3==0: bolt(a,.625,.785,6,.07)
    elif i%3==1:
        for j in (-1,0,1): line([P(a+.045*j+.03,.64+.012*abs(j)),P(a+.045*j-.005,.71),P(a+.045*j-.01,.775-.012*abs(j))],8)
    else:
        line([P(a-.07,.65),P(a,.77),P(a+.07,.65)],7); line([P(a,.72),P(a,.64)],7)
circle(.60,5)
# the figure: a jagged ring, a star of six bolts and the slit eye in the middle
z=[P(tau*i/36,.565 if i%2 else .515) for i in range(37)]; line(z,6)
for i in range(6): bolt(tau*(i+.5)/6,.27,.50,8,.13)
for i in range(6):
    a=tau*i/6; line([P(a+.02,.30),P(a-.05,.38),P(a+.05,.42),P(a,.50)],6)
circle(.245,7)
eye=lambda s:[(C+q*.205*C,C-s*.105*C*(1-abs(q)**1.7)) for q in np.linspace(-1,1,30)]
line(eye(1),8); line(eye(-1),8); d.polygon([(C,C-.10*C),(C+.028*C,C),(C,C+.10*C),(C-.028*C,C)],fill=255)
a=np.asarray(im.resize((256,256),Image.LANCZOS),float)/255; g=np.asarray(im.filter(ImageFilter.GaussianBlur(11)).resize((256,256),Image.LANCZOS),float)/255
save("thunder_sigil",np.clip(a*.98+g*.42,0,1)*(np.hypot(*(np.mgrid[0:256,0:256]-127.5))<127))
# a bolt's light: nothing in the middle (there the black core lies), hot along both its edges, thinning outward
def noise(h,w,fy,fx,seed):
    g=np.random.RandomState(seed).rand(fy,fx); y,x=np.mgrid[0:h,0:w]; y,x=y*fy/h,x*fx/w; a,b=y.astype(int),x.astype(int); s=lambda t:t*t*(3-2*t); u,v=s(y-a),s(x-b); G=lambda i,j:g[(a+i)%fy,(b+j)%fx]
    return (G(0,0)*(1-v)+G(0,1)*v)*(1-u)+(G(1,0)*(1-v)+G(1,1)*v)*u
W=64; u=np.abs((np.mgrid[0:W,0:W][1]+.5)/W*2-1); n=noise(W,W,6,4,3)
save("thunder_bolt",np.where(u<.34,np.clip((u-.20)/.14,0,1)*.95,np.exp(-(u-.34)*4.2)*.95)*(1-u**4)*(.86+.14*n))
# a tuft: v 0 root, v 1 point
H=128; yy,xx=np.mgrid[0:H,0:W]; u=(xx+.5)/W*2-1; v=(yy+.5)/H; wide=np.clip(1-v,0,1)**.7*np.clip(v*9+.35,0,1)*.95+1e-3; q=np.clip(1-np.abs(u-.12*np.sin(v*5))/wide,0,1); f=noise(H,W,3,14,5)*.6+noise(H,W,5,26,6)*.4
save("thunder_tuft",np.clip(q*1.8,0,1)*(.45+.55*f))
