# Paints Asta's anti-magic: flat black bands and flames, every edge of them burning red, the great blade, licks, frayed scraps, the cut in the ground. python3 paint.py -> tex/magic_kit_draft.png
import numpy as np
from PIL import Image
from scipy.ndimage import gaussian_filter as G
rs=np.random.RandomState(7); S=3
def noise(h,w,sy,sx): n=G(rs.rand(h,w),(sy,sx),mode='reflect'); return (n-n.min())/(n.max()-n.min())
def rank(n): o=np.empty(n.size); o[np.argsort(n.ravel())]=np.linspace(0,1,n.size); return o.reshape(n.shape)
kit=np.zeros((512,512,4))
BLACK,SOOT,ASH=np.array([6,4,5.]),np.array([30,23,25.]),np.array([74,64,67.]); WINE,RED,HOT=np.array([86,8,18.]),np.array([206,20,34.]),np.array([255,96,66.])
def put(x,y,rgb,a,order):                          # order 0..1: what has the lowest tears away first
    h,w=a.shape; f=lambda q:np.array(Image.fromarray(q.astype(np.float32),'F').resize((w//S,h//S),Image.BOX)); A=f(a); O=f(order); c=np.dstack([f(rgb[...,k]*a)/np.maximum(A,1e-3) for k in range(3)]); on=A>.45
    kit[y:y+h//S,x:x+w//S,:3]=np.where(on[...,None],c,0); kit[y:y+h//S,x:x+w//S,3]=np.where(on,255*(.42+.58*np.clip(O,0,1)),0)
def grid(w,h): return np.meshgrid((np.arange(w*S)+.5)/(w*S),(np.arange(h*S)+.5)/(h*S))
def edged(a,lip,seed,hairs=None):                   # flat near-black, every edge and every hole of it burning red: thick here, thin there, as the pictures have it
    h,w=a.shape; p=np.pad(a>0,((1,1),(1,1))); d=E(p)[1:-1,1:-1]/S; g=lip*(.55+.95*rank(noise(h,w,3*S,16*S))); rgb=np.where((d>0)[...,None],BLACK,BLACK)
    if hairs is not None: rgb=np.where(((hairs>.90)&(d>g*2.4))[...,None],SOOT,rgb); rgb=np.where(((hairs>.975)&(d>g*3))[...,None],ASH,rgb)
    rgb=np.where((d<g*2.0)[...,None],WINE,rgb); rgb=np.where((d<g*1.25)[...,None],RED,rgb); return np.where((d<g*.5)[...,None],HOT,rgb)
def curve(w,s,k=1.): n=noise(S,w*S,1,s*S)[0]; return (n-.5)*k
def ribbon(x,y,w,h,fat,holes,lip,rough):            # a long soft band that swells and thins, its tail torn into holes and drops, its head round
    U,V=grid(w,h); u=U[0]; swell=np.clip(u*3.2,0,1)**.7*np.clip((1-u)*11,0,1)**.5; e1,e2=[curve(w,34,.34)+curve(w,9,.13*rough)+curve(w,2.6,.07*rough) for _ in range(2)]
    top=.5-(fat/2+e1)*swell; low=.5+(fat/2+e2)*swell; n=rank(noise(h*S,w*S,2.2*S,11*S)); a=(V>top)&(V<low)&(swell>.03)&~(n>1-holes*np.clip(1.15-1.5*u,0,1))
    m=rank(noise(h*S,w*S,3*S,6*S)); near=(V>top-.13)&(V<low+.13)&(m>.90)&(u>.05)&(u<.9); a=(a|near)&(V>.03)&(V<.97); hr=rank(noise(h*S,w*S,.5*S,44*S)); f=a.astype(float)
    put(x,y,edged(f,lip,0,hr),f,.60*U+.34*(1-np.abs(V-.5)*2)+.30*(n-.5))
from scipy.ndimage import distance_transform_edt as E
ribbon(0,0,512,96,.66,.42,1.5,1.0)                  # the great cut
ribbon(0,100,512,36,.62,.30,1.0,.8)                 # the fine cut of the katana
ribbon(0,140,512,72,.56,.30,1.3,.45)                # the hurricane: smoother
# the blade of anti-magic: ruler-straight, longer than two bodies, cut off slanting to a point; dark charcoal with black veins like a leaf
w,h=256,96; U,V=grid(w,h); wide=.56+.36*np.clip(U[0]*3,0,1); top=.5-wide/2; bot=.5+wide/2; a=((V>top)&(V<bot)&(U<.995-.17*np.clip((V-.10),0,1)/.8)&(U>.004)).astype(float)
mid=.5+.02*np.sin(U*9); vein=np.abs(V-mid)<.018*(1.25-U)
for i in range(8):
    b=.02+.118*i+rs.uniform(-.03,.03); k=rs.uniform(.75,1.1); wob=.016*np.sin(V*(9+2.3*i)+i)+.05*np.abs(V-.5)*np.sin(i*2.3)
    for sgn in (-1,1): q=(V-mid)*sgn; vein|=(q>0)&(np.abs(U-(b+q*.34*k)-wob)<.0085*np.clip(1.25-q*2.6,.12,1))
    if i%2: q=(V-mid)*(1 if i%4==1 else -1); vein|=(q>.12)&(q<.36)&(np.abs(U-(b+.055-q*.10))<.004)
grey=np.where((rank(noise(h*S,w*S,.7*S,24*S))>.86)[...,None],np.array([44,41,46.]),np.array([27,25,29.])); rgb=np.where(vein[...,None],BLACK,grey)
p=np.pad(a>0,1); d=E(p)[1:-1,1:-1]/S; g=1.5*(.6+.9*rank(noise(h*S,w*S,4*S,14*S))); rgb=np.where((d<5)[...,None],BLACK,rgb); rgb=np.where((d<g*1.6)[...,None],WINE,rgb); rgb=np.where((d<g)[...,None],RED,rgb); rgb=np.where((d<g*.4)[...,None],HOT,rgb); put(0,216,rgb,a,.70*(1-U)+.30*rank(noise(h*S,w*S,4*S,10*S)))
# licks: a foot, a bent neck, a hooked tip, a drop or two that came loose
for i in range(4):
    w,h=60,96; U,V=grid(w,h); Y=1-V; mid=.5+.20*np.sin(2.6*Y+i*1.7)*Y; wd=(.38*(1-Y)**.8*(.5+1.7*Y*(1-Y)*2)+.012)*(1+.8*(noise(h*S,w*S,4*S,30*S)-.5)); n=rank(noise(h*S,w*S,5*S,2.5*S)); a=(np.abs((U-mid)/wd)<1)&~((n>.88)&(Y>.15)&(Y<.6)); a|=(np.hypot((U-mid-.20*(1 if i%2 else -1))*w,(Y-.50-.08*i)*h*.6)<3.2+i*.7); a=a.astype(float); put(256+62*i,216,edged(a,1.25,0,rank(noise(h*S,w*S,12*S,.6*S))),a,.9*(1-Y)+.25*(n-.5)+.05)
# frayed scraps: what is left of a spell that goes out: a few torn slivers; white, so that it takes any colour
for i in range(6):
    w,h=80,80; U,V=grid(w,h); X,Y=U*2-1,V*2-1; a=np.zeros((h*S,w*S)); o=np.zeros_like(a); k=np.zeros_like(a); n=rank(noise(h*S,w*S,.8*S,7*S)); r=noise(h*S,w*S,1.5*S,2.5*S)
    for j in range(5):
        y0=-.62+.31*j+rs.uniform(-.06,.06); c=rs.uniform(-.25,.25); l=rs.uniform(.35,.72); b=rs.uniform(.04,.11); w0=rs.uniform(-.75,.75); cc,ss=np.cos(w0),np.sin(w0); q=((X-c)*cc+(Y-y0)*ss)/l; d=np.abs((Y-y0)*cc-(X-c)*ss-.16*rs.uniform(-1,1)*q*q)/(b*np.sqrt(np.clip(1-q*q,1e-6,1))*(.55+.9*r)); on=(np.abs(q)<1)&(d<1)&~((n>.72)&(np.abs(q)>.25)); a=np.where(on,1,a); o=np.where(on,1-.75*np.abs(q)+.3*(n-.5),o); k=np.where(on,1-d+.5*n,k)
    rgb=np.array([[120,120,126],[186,186,192],[255,255,255.]])[np.digitize(k,[.35,.85])]; put(80*i,320,rgb,a,np.clip(o,0,1))
# the cut in the ground, seen from above: a black slit, thin red on both lips, splinters of thrown soil
w,h=512,56; U,V=grid(w,h); mid=.5+.05*(noise(S,w*S,1,20*S)[0]-.5); r1=noise(S,w*S,1,3*S)[0]; e=np.clip(U[0]*14,0,1)*np.clip((1-U[0])*5,0,1); half=(.10+.11*r1)*e; d=np.abs(V-mid); sp=rank(noise(S,w*S,1,.9*S))[0]; soil=half+(.02+.36*sp**6)*e; a=((d<soil)&(e>.02)).astype(float)
rgb=np.where((d<half)[...,None],BLACK,np.array([58,40,28.])); rgb=np.where((np.abs(d-half)*h<1.1)[...,None],RED,rgb); put(0,404,rgb,a,.45*(1-d*2)+.4*noise(h*S,w*S,3*S,8*S)+.15)
# the black round a blade: torn to a point at both ends
ribbon(0,462,512,48,.70,.16,1.3,1.2)
im=Image.fromarray(kit.clip(0,255).astype(np.uint8),'RGBA'); im.save('tex/magic_kit_draft.png'); hard=im.copy(); hard.putalpha(im.getchannel('A').point(lambda q:255 if q>0 else 0)); v=Image.new('RGB',(1024,1024),(150,185,235)); v.paste((92,138,56),(0,800,1024,1024)); b=hard.resize((1024,1024),Image.NEAREST); v.paste(b,(0,0),b); v.save('st/paint.png')
