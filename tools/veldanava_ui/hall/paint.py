"""Pixel textures for the Veldanava hall, painted by hand-made rules: small tiles, few colours, nearest filter."""
import sys, numpy as np
from PIL import Image
O=sys.argv[1]; R=np.random.default_rng(7)
def hexs(*h): return np.array([[int(x[i:i+2],16) for i in(0,2,4)] for x in h],float)
def save(n,a,al=None):
    a=np.clip(a,0,255).astype('uint8'); im=Image.fromarray(a,'RGB')
    if al is not None: im.putalpha(Image.fromarray(al.astype('uint8')))
    im.save(f'{O}/{n}.png')
def pal(idx,p): return p[np.clip(idx,0,len(p)-1).astype(int)]
def blot(n,k,s):
    a=np.zeros((n,n))
    for _ in range(k):
        x,y,r=R.integers(0,n),R.integers(0,n),R.integers(1,s+1); yy,xx=np.mgrid[0:n,0:n]
        dx=np.minimum(abs(xx-x),n-abs(xx-x)); dy=np.minimum(abs(yy-y),n-abs(yy-y)); a[(dx+dy)<=r]+=R.choice([-1,1])
    return a
# scales: offset rows of rounded plates, lit from above, dark gap under each
def scales(p,n=64,w=8,h=6,seed=0):
    a=np.zeros((n,n))
    shape=["34444443","23444432","13333331","12333321","01222210","00111100"]
    nn=n//h*h
    for y in range(n):
        for x in range(n):
            r=(y//h); xx=(x+(r%2)*(w//2))%w; a[y,x]=int(shape[y%h][xx])
    tint=np.repeat(np.repeat(R.integers(0,2,(n//h+1,n//w)),h,0)[:n],w,1)
    return pal(a+tint-(R.random((n,n))<.05),p)
save('scale',scales(hexs('3a4670','6272a0','9aabcf','c8d5ea','e6eef8','ffffff'))[:60])
save('scale_dark',scales(hexs('18245a','283a80','3f58a8','5f7dca','88a4e2','b4c9f4'))[:60])
# belly plates: wide bands
n=64; a=np.tile((np.array([5,4,4,3,3,2,2,0]))[np.arange(n)%8][:,None],(1,n))+(R.random((n,n))<.08)-(R.random((n,n))<.08)
save('belly',pal(a,hexs('6b5636','927747','b99a5f','d8bd82','ecd9a6','fbf0cf')))
a=np.tile((np.array([4,3,2,1]))[np.arange(n)%4][:,None],(1,n))+(np.arange(n)%16<2)-(np.arange(n)%16>13)
save('horn',pal(a+0*(R.random((n,n))),hexs('4a3212','7d5a22','b08a3c','d9b660','f3dc94','fff3c4')))
a=2+blot(n,40,3)*.6; save('claw',pal(np.round(a),hexs('14131c','1f1d2a','2d2a3b','403c52','5a5670')))
# stone: 16 px blocks
def bricks(p,rows,cracks=5,seed=0,n=64):
    a=2.0+np.clip(blot(n,90,3),-1,1)*.6+(R.random((n,n))-.5)*.9
    h=n//rows
    for r in range(rows):
        off=(r%2)*8; y=r*h
        for c in range(n//16):
            x=(c*16+off)%n; t=R.choice([-.6,0,0,.5]); xs=(np.arange(16)+x)%n
            a[y:y+h][:,xs]+=t
            a[y,xs]+=1; a[y+h-1,xs]=0; a[y:y+h,xs[15]]=0; a[y+1:y+h-1,xs[0]]+=.7
    for _ in range(cracks):
        x,y=R.integers(0,n),R.integers(0,n)
        for _ in range(R.integers(6,14)): a[y%n,x%n]=0; a[(y+1)%n,x%n]+=.4; x+=R.integers(-1,2); y+=R.integers(0,2)
    return pal(np.round(a),p)
ST=hexs('15161f','23252f','333643','454957','5a5f6e','747a88')
save('brick',bricks(ST,8)); save('slab',bricks(ST,4,9)); save('pillar',bricks(hexs('191a22','2a2c36','3d404d','535766','6b7080','888d9b'),4,7))
a=2+np.clip(blot(n,100,3),-1,1)*.8+(R.random((n,n))-.5); 
for y in(0,1): a[y]+=1
save('stone',pal(np.round(a),ST))
save('gold',pal(np.round(2.4+np.clip(blot(n,60,3),-1,1)+(np.arange(n)%16==0)[:,None]*1.2),hexs('5a3c12','8a6322','b98d38','dcb556','f5da88','fff4c8')))
save('bone',pal(np.round(2.5+np.clip(blot(n,90,3),-1,1)*.8),hexs('5b5244','857a66','aca087','cdc2a8','e6dec8')))
a=2+np.clip(blot(n,80,3),-1,1)*.6; a[:,::8]=0; a[:,1::8]+=1; save('cloth',pal(np.round(a),hexs('1a0d1c','2c1430','43204a','5e2f66','7b4384')))
# wing skin: a night sky held in the membrane
N=256; yy,xx=np.mgrid[0:N,0:N]
f=np.zeros((N,N))
for o,w in((8,1.),(16,.6),(32,.35),(64,.2)):
    g=R.random((o,o)); f+=w*np.array(Image.fromarray((g*255).astype('uint8')).resize((N,N),3))/255
f=(f-f.min())/(f.max()-f.min()); bay=np.array([[0,8,2,10],[12,4,14,6],[3,11,1,9],[15,7,13,5]])/16
i=np.floor(f*5+bay[yy%4,xx%4]*.9-.2); m=pal(i,hexs('0b1030','121b48','1d2b66','2e4488','4a66ae','6f8ccc')); e=np.zeros_like(m)
for _ in range(330):
    x,y=R.integers(2,N-2,2); c=hexs('ffffff','cfe0ff','ffe9b0')[R.integers(0,3)]; m[y,x]=c; e[y,x]=c
    if R.random()<.16:
        for dx,dy in((1,0),(-1,0),(0,1),(0,-1)): m[y+dy,x+dx]=c*.6; e[y+dy,x+dx]=c*.5
save('wing',m); save('wing_e',e+m*.12)
# sky
W,H=480,270; s=np.zeros((H,W,3)); g=np.linspace(0,1,H)[:,None]
i=np.floor(g*7+np.tile(bay,(H//4+1,W//4))[:H,:W]); s[:]=pal(i,hexs('060918','0a1026','0f1836','152248','1d2f5c','283f70','36528a','466a9f'))
for _ in range(420):
    x,y=R.integers(1,W-1),R.integers(1,H-1); s[y,x]=hexs('ffffff','aebfe8','6f84b8','6f84b8')[R.integers(0,4)]
save('sky',s)

# moon
n=72; yy,xx=np.mgrid[0:n,0:n]; d=np.hypot(xx-35.5,yy-35.5); a=4.4-d/22+np.clip(blot(n,26,6),-1,1)*.55+(bay[yy%4,xx%4]-.5)*.8
save('moon',pal(np.round(a),hexs('6d86bd','8ea6d4','b3c6e6','d3e0f4','edf4fd','ffffff')),(d<35.5)*255)
