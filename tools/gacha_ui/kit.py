# The look of the new Gacha menu: gold lettering, shaped boxes, gems and the star gate, all in GUI pixels at any scale Z. The gate, gems and leaf corners are cut from the card backs that are in the mod;
# the cards themselves are only ever drawn whole and unchanged (owner). Lettering: Cinzel (SIL Open Font Licence, fonts/OFL.txt).
import os,math,random
from collections import deque
from functools import lru_cache
import numpy as np
from PIL import Image,ImageDraw,ImageFont,ImageFilter,ImageChops,ImageEnhance
HERE=os.path.dirname(os.path.abspath(__file__)); T=HERE+"/../../src/main/resources/assets/anime_multiverse/textures/"; A=T+"gui/gacha/"; Z=float(os.environ.get("Z","4")); W,H=480,270; PW,PH=round(W*Z),round(H*Z); px=lambda v:round(v*Z)
RAR=["E","N","R","SR","SSR","SSSR","UR","SUR","EX"]; COL=dict(E=(150,150,160),N=(205,205,215),R=(110,225,120),SR=(90,170,255),SSR=(190,120,255),SSSR=(255,176,60),UR=(255,84,64),SUR=(255,84,190),EX=(200,255,230))
BACK=dict(E="",N="",R="_r",SR="",SSR="_ssr",SSSR="_sssr",UR="_ur",SUR="_sur",EX="_ex"); PRISM=[(255,186,170),(255,236,180),(160,255,205),(140,215,255),(206,160,255)]
@lru_cache(None)
def art(n): return Image.open(A+n+".png").convert("RGBA").crop((0,0,640,896))
def back(r): return art("card_back"+BACK[r])
@lru_cache(256)
def card(n,h,w=None): return art(n).resize((max(1,px(h*5/7) if w is None else w),px(h)),Image.LANCZOS)
def lerp(a,b,t): t=max(0,min(1,t)); return tuple(a[i]+(b[i]-a[i])*t for i in range(3))
def ease(t): t=max(0,min(1,t)); return 1-(1-t)**3
def smooth(t): t=max(0,min(1,t)); return t*t*(3-2*t)
def pop(t): t=max(0,min(1,t)); return 1+2.2*(t-1)**3+1.2*(t-1)**2
def ramp(stops,v):      # v in 0..1 (array) to RGB
    p=np.linspace(0,1,len(stops)); return np.stack([np.interp(v,p,[c[i] for c in stops]) for i in range(3)],-1)
METAL=[(74,40,10),(150,94,30),(222,162,70),(255,226,142),(255,250,222)]
def cloudmap(w,h,seed,cells=(4,9,19)):
    R=np.random.RandomState(seed); o=np.zeros((h,w)); k=.55
    for n in cells: m=max(2,round(n*h/max(w,1))+1); o+=k*np.asarray(Image.fromarray((R.rand(m,n)*255).astype(np.uint8)).resize((w,h),Image.BICUBIC),float)/255; k*=.55
    return (o-o.min())/(o.max()-o.min()+1e-6)
def shape(w,h,notch,pad=0):     # signed distance (GUI px, negative inside) of a box whose four corners are scooped out
    ww,hh=px(w+2*pad),px(h+2*pad); y,x=np.mgrid[0:hh,0:ww]; x=(x+.5)/Z-pad; y=(y+.5)/Z-pad; d=np.maximum(np.maximum(-x,x-w),np.maximum(-y,y-h))
    for cx in (0,w):
        for cy in (0,h): d=np.maximum(d,notch-np.hypot(x-cx,y-cy))
    return d,x,y
aa=lambda d:np.clip(.5-d*Z,0,1)
@lru_cache(None)
def box(w,h,th,kind="panel",hot=False):       # kind: panel (small scoops) or plaque (scoops as deep as half the height: pointed ends)
    notch=9 if kind=="panel" else 4 if kind=="slot" else h*.47; d,x,y=shape(w,h,notch,1); ny,nx=np.gradient(d); n=np.hypot(nx,ny)+1e-6; light=np.clip(.5+(-.45*nx-.75*ny)/n*.55,0,1)
    u=th=="unique"; k=np.clip(y/h,0,1); base=ramp([(26,58,150),(12,24,84),(7,12,46)] if u else [(92,62,140),(46,32,96),(24,16,56)],k)
    if hot: base=ramp([(120,190,255),(46,110,235),(18,48,150)],k) if u else ramp(PRISM,np.clip(x/w,0,1))*(.66-.34*k[...,None])
    c=cloudmap(d.shape[1],d.shape[0],round(w*7+h)); base=base*(.72+.6*c[...,None]); R=np.random.RandomState(round(w+h*3)); s=(R.rand(*d.shape)>1-.0016*(4/Z)**2)[...,None]; base=np.where(s,base*.3+np.array([190,205,255])*.8,base)
    sheen=np.clip(1-np.hypot((x-w*.5)/(w*.62),(y+h*.12)/(h*.52)),0,1)**1.2; base=base+sheen[...,None]*(70 if hot else 34)*np.array([1,1,1.15])
    base=base*(1-.55*np.exp(-np.clip(-d-1.5,0,99)/2.4))[...,None]                 # the edge shades the glass
    out=np.clip(base,0,255); rim=aa(np.abs(d+.9)-.9); inner=aa(np.abs(d+3.0)-.22)*(.85 if kind=="panel" else .7); out=out*(1-inner[...,None])+ramp(METAL,.45+.4*light)*inner[...,None]
    prof=1-np.abs(d+.9)/.9; gold=ramp(METAL,np.clip(light*.75+.32*prof-.06,0,1)); out=out*(1-rim[...,None])+gold*rim[...,None]
    a=aa(d)*np.where(d>-2.0,1,.97 if kind!="panel" else .90); return Image.fromarray(np.dstack([np.clip(out,0,255),a*255]).astype(np.uint8),"RGBA")
@lru_cache(None)
def glowbox(w,h,notch,c,r=6,a=.8):
    d,_,_=shape(w,h,notch,r*2.5); m=Image.fromarray((aa(d)*255).astype(np.uint8)); v=np.clip(np.asarray(m.filter(ImageFilter.GaussianBlur(r*Z*.75)),float)/255*1.5*a+np.asarray(m.filter(ImageFilter.GaussianBlur(r*Z*.2)),float)/255*.35*a,0,1); return Image.fromarray((v[...,None]*np.array(c)).astype(np.uint8),"RGB")
@lru_cache(None)
def orb(r,c,p=2.2):         # soft light, drawn by adding
    n=max(3,px(2*r)); y,x=np.mgrid[0:n,0:n]; v=np.clip(1-np.hypot(x-n/2+.5,y-n/2+.5)/(n/2),0,1)**p; return Image.fromarray((v[...,None]*np.array(c)).clip(0,255).astype(np.uint8),"RGB")
@lru_cache(4000)
def spark(r,c,k=1.0):       # a four-point star of light
    n=max(5,px(2*r)); y,x=np.mgrid[0:n,0:n]; x=np.abs(x-n/2+.5)/(n/2); y=np.abs(y-n/2+.5)/(n/2); v=np.clip(1-(x**.5+(y*.9)**.5),0,1)**.8+np.clip(1-np.hypot(x,y)*2.6,0,1)**2*.8; return Image.fromarray((np.clip(v*k,0,1)[...,None]*np.array(c)).astype(np.uint8),"RGB")
@lru_cache(None)
def font(s,wt=700): f=ImageFont.truetype(HERE+"/fonts/Cinzel.ttf",max(6,px(s))); f.set_variation_by_axes([wt]); return f
STY=dict(gold=[(255,253,232),(255,226,140),(214,142,52),(255,220,140)],pearl=[(255,255,255),(226,232,255),(190,204,250)],dim=[(196,204,240),(158,168,216),(138,148,200)])
@lru_cache(3000)
def text(t,s,sty="pearl",wt=700):
    f=font(s,wt); st=max(1,px(s*.075)); g=px(s*.35); x0,y0,x1,y1=f.getbbox(t,stroke_width=st); w,h=x1-x0+2*g,y1-y0+2*g; asc=f.getbbox("H")
    m=Image.new("L",(w,h),0); ImageDraw.Draw(m).text((g-x0,g-y0),t,font=f,fill=255); o=Image.new("L",(w,h),0); ImageDraw.Draw(o).text((g-x0,g-y0),t,font=f,fill=255,stroke_width=st)
    stops=STY[sty] if isinstance(sty,str) else [lerp(sty,(255,255,255),.72),lerp(sty,(255,255,255),.18),lerp(sty,(0,0,0),.12)]
    top=g-y0+asc[1]; k=np.clip((np.arange(h)-top)/max(1,asc[3]-asc[1]),0,1); col=np.repeat(ramp(stops,k)[:,None,:],w,1); fill=Image.fromarray(np.dstack([col,np.asarray(m)]).astype(np.uint8),"RGBA")
    sh=o.filter(ImageFilter.GaussianBlur(px(s)*.09)); im=Image.new("RGBA",(w,h),(6,3,16,0)); im.putalpha(ImageChops.lighter(sh.point(lambda v:int(v*.9)),o.point(lambda v:int(v*.82)))); im.alpha_composite(fill); return im,(g/Z,(top)/Z,(asc[3]-asc[1])/Z,(w-2*g)/Z)
def poly_mask(pts,size,ss=4):
    m=Image.new("L",(size[0]*ss,size[1]*ss),0); ImageDraw.Draw(m).polygon([(x*ss,y*ss) for x,y in pts],fill=255); return m.resize(size,Image.LANCZOS)
@lru_cache(None)
def gemsrc(r):              # the jewel of the card corner, cut on its own middle (44.3 , 50.6)
    im=back(r).crop((14,13,75,89)); im.putalpha(poly_mask([(30.3,.6),(59.6,37.6),(30.3,74.6),(1,37.6)],im.size)); return im
@lru_cache(None)
def gem(r,h,lit=True):
    g=gemsrc(r).resize((px(h*61/76),px(h)),Image.LANCZOS)
    if not lit: a=g.getchannel("A"); g=ImageEnhance.Brightness(ImageEnhance.Color(g).enhance(.25)).enhance(.38); g.putalpha(a)
    return g
@lru_cache(None)
def corner(r,s):            # the gold leaf corner of the card, everything the sky reaches from the middle is cut away
    c=back(r).crop((0,0,250,250)); p=c.load(); w=h=250; seen=np.zeros((h,w),bool); q=deque((x,y) for x in range(w) for y in range(h) if x+y>262); [seen.__setitem__((y,x),True) for x,y in q]; gold=lambda v:v[0]>105 and v[0]>v[2]*1.12
    while q:
        x,y=q.popleft()
        for a,e in ((x+1,y),(x-1,y),(x,y+1),(x,y-1)):
            if 0<=a<w and 0<=e<h and not seen[e,a] and not gold(p[a,e]): seen[e,a]=True; q.append((a,e))
    m=~seen; keep=np.zeros((h,w),bool); q=deque([(x,0) for x in range(w) if m[0,x]]+[(0,y) for y in range(h) if m[y,0]]); [keep.__setitem__((y,x),True) for x,y in q]
    while q:
        x,y=q.popleft()
        for a,e in ((x+1,y),(x-1,y),(x,y+1),(x,y-1)):
            if 0<=a<w and 0<=e<h and m[e,a] and not keep[e,a]: keep[e,a]=True; q.append((a,e))
    c.putalpha(ImageChops.multiply(c.getchannel("A"),Image.fromarray((keep*255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(.6)))); return c.resize((px(s),px(s)),Image.LANCZOS)
CX,CY=320,412; GR=300      # the gate in the card back
def _disc(cx,cy,r): y,x=np.mgrid[0:896,0:640]; return np.clip(r-np.hypot(x-cx,y-cy)+.5,0,1)
STAR=[(0,-247),(23,-47),(112,-103),(52,-28),(201,0),(52,28),(114,101),(23,47),(0,243),(-23,47),(-114,101),(-52,28),(-201,0),(-52,-28),(-112,-103),(-23,-47)]
@lru_cache(None)
def gate_parts(r,s):        # disc, left crescent, right crescent, star; each a square of side s (GUI px) with the gate's middle in its middle
    b=np.asarray(back(r)).astype(float); star=np.asarray(poly_mask([(CX+x*1.02+(3 if x>0 else -3 if x<0 else 0),CY+y*1.02) for x,y in STAR],(640,896))).astype(float)/255
    L=np.clip(_disc(211,415,178)-_disc(267,413,145),0,1); R=np.clip(_disc(429,415,178)-_disc(373,413,145),0,1); L*=1-star; R*=1-star
    y,x=np.mgrid[0:896,0:640]; d=np.hypot(x-CX,y-CY); c=cloudmap(640,896,5,(7,15,31)); deep=ramp([(4,8,34),(16,42,130),(60,130,235)] if r!="EX" else [(118,140,170),(170,220,215),(236,255,246)],c*.9)
    under=np.clip(np.maximum(np.maximum(L,R),np.maximum(_disc(211,415,180)*(1-_disc(267,413,140)),_disc(429,415,180)*(1-_disc(373,413,140))))+star*1.0,0,1)[...,None]; disc=b[...,:3]*(1-under)+deep*under; da=np.clip((268-d)/9,0,1)
    if r=="EX": q=ramp(PRISM+[PRISM[0]],(np.arctan2(y-CY,x-CX)/math.tau+.5)%1); disc=disc*.9+q*(.16+.34*np.clip(d/268,0,1)**2)[...,None]*(1-under*.6)      # the open gate shines in all colours
    def cut(rgb,a): im=Image.fromarray(np.dstack([rgb,a*255]).clip(0,255).astype(np.uint8),"RGBA"); o=Image.new("RGBA",(GR*2,GR*2)); o.paste(im.crop((CX-GR,CY-GR,CX+GR,CY+GR))); return o.resize((px(s),px(s)),Image.LANCZOS)
    return cut(disc,da),cut(b[...,:3],L),cut(b[...,:3],R),cut(b[...,:3],star)
@lru_cache(None)
def skybg(th,seed=3):
    u=th in ("unique","night"); k=np.linspace(0,1,PH)[:,None]*np.ones((1,PW)); o=ramp([(5,8,34),(9,22,74),(4,6,26)] if u else [(30,16,62),(46,40,104),(20,12,46)],k)
    for i,(c,m) in enumerate((((36,96,230),.8),((90,60,220),.65),((30,170,230),.45)) if u else (((255,150,200),.62),((110,240,220),.62),((255,220,150),.42),((150,130,255),.7))): v=np.clip((cloudmap(PW//4,PH//4,seed*9+i,(5,10,22))-.42)/.58,0,1)**1.2; v=np.asarray(Image.fromarray((v*255).astype(np.uint8)).resize((PW,PH),Image.BICUBIC),float)/255; o=o*(1-m*v[...,None])+np.array(c)*m*v[...,None]
    y,x=np.mgrid[0:PH,0:PW]; v=np.clip(1.18-np.hypot((x/PW-.5)*1.25,(y/PH-.5)*1.25),.35,1); o=o*v[...,None]*(.8 if th!="night" else .5); return Image.fromarray(o.clip(0,255).astype(np.uint8),"RGB")
@lru_cache(None)
def rays(cs,n=26,seed=1):   # light that a gate throws, a big square to turn
    s=px(620); o=Image.new("RGB",(s//2,s//2)); d=ImageDraw.Draw(o); R=random.Random(seed); c=s//4
    for i in range(n): a=i*math.tau/n+R.random()*.08; q=R.uniform(.02,.075); d.polygon([(c,c)]+[(c+2*c*math.cos(a+v),c+2*c*math.sin(a+v)) for v in (-q,q)],fill=tuple(int(v*R.uniform(.16,.34)) for v in cs[i%len(cs)]))
    y,x=np.mgrid[0:s//2,0:s//2]; f=np.clip(1.05-np.hypot(x-c,y-c)/c,0,1); return Image.fromarray((np.asarray(o.filter(ImageFilter.GaussianBlur(px(1.2))),float)*f[...,None]).astype(np.uint8),"RGB")
class Frame:
    def __init__(s,bg): s.im=bg.copy(); s.check=None
    def put(s,im,x,y,a=1.0,mid=False):
        if a<=0: return
        if mid: x-=im.width/Z/2; y-=im.height/Z/2
        m=im.getchannel("A") if im.mode=="RGBA" else None
        if a<1: m=(m or Image.new("L",im.size,255)).point(lambda v:int(v*a))
        s.im.paste(im.convert("RGB") if im.mode=="RGBA" else im,(px(x),px(y)),m)
    def add(s,im,x,y,k=1.0,mid=True):
        if k<=0.01: return
        X,Y=(px(x)-im.width//2,px(y)-im.height//2) if mid else (px(x),px(y)); L,U,R,D=max(0,X),max(0,Y),min(PW,X+im.width),min(PH,Y+im.height)
        if L>=R or U>=D: return
        q=im.crop((L-X,U-Y,R-X,D-Y)); q=q if k==1 else q.point(lambda v:min(255,int(v*k))); s.im.paste(ImageChops.add(s.im.crop((L,U,R,D)),q),(L,U))
    def text(s,x,y,t,sz=7,sty="pearl",mid=False,right=False,a=1.0,wt=700,scale=1.0,room=None):   # y is the top of the capitals
        if room:
            while text(t,sz,sty,wt)[1][3]>room: sz*=.96
        im,(g,top,cap,w)=text(t,sz,sty,wt); X=x-w/2 if mid else x-w if right else x
        if s.check is not None: s.check.append((X,y,w,cap,t))
        if scale!=1: q=im.resize((max(1,round(im.width*scale)),max(1,round(im.height*scale))),Image.BICUBIC); s.put(q,X-g+im.width/Z/2,y-top+im.height/Z/2,a,mid=True)
        else: s.put(im,X-g,y-top,a)
        return X,w,cap
    def shine(s,x,y,t,sz,k,wt=700):     # a light that runs over gold letters
        im,(g,top,cap,w)=text(t,sz,"gold",wt); m=np.asarray(im.getchannel("A"),float)/255; c=(k*1.6-.3)*im.width; xx=np.arange(im.width)[None,:]-np.arange(im.height)[:,None]*.5; v=np.exp(-((xx-c)/(px(sz)*.7))**2)*m; s.add(Image.fromarray((v[...,None]*np.array([255,250,220])*.8).astype(np.uint8),"RGB"),x-w/2-g,y-top,1,mid=False)
    def fade(s,c,a):
        if a>0: s.im=Image.blend(s.im,Image.new("RGB",s.im.size,c),min(1,a))

@lru_cache(None)
def streak(l,b):            # a passing star, drawn as one thin slanted line
    n=px(l+4); o=Image.new("L",(n*2,n*2),0); a=math.pi*.19; ImageDraw.Draw(o).line((px(2)*2,n*2-px(2)*2,px(2)*2+math.cos(a)*px(l)*2,n*2-px(2)*2-math.sin(a)*px(l)*2),fill=255,width=max(2,px(.45)*2)); q=np.asarray(o.resize((n,n),Image.LANCZOS),float)/255; f=np.linspace(1,.05,n)[None,:]; return Image.fromarray(((q*f)[...,None]*np.array([205,220,255])*b).astype(np.uint8),"RGB")
@lru_cache(None)
def arc(r,a0,a1):           # the thin gold bow that carries the crystals
    n=px(2*r+8); s=2; o=Image.new("L",(n*s,n*s),0); c=n*s/2; ImageDraw.Draw(o).arc((c-r*Z*s,c-r*Z*s,c+r*Z*s,c+r*Z*s),a0,a1,fill=255,width=max(2,px(.9)*s)); o=o.resize((n,n),Image.LANCZOS); im=Image.new("RGBA",(n,n),(226,172,84,0)); im.putalpha(o); return im
