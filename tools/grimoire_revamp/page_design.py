"""Design previews of the spell pages (drawing left, cursive right), not part of the mod.  WORK=dir with pack3d/ (the research pack) and ink/ (page_ink.js)  python -B tools/grimoire_revamp/page_design.py OUT_DIR"""
import sys,os,math,random,csv
import numpy as np
from PIL import Image,ImageDraw,ImageFont,ImageFilter,ImageChops
sys.path.insert(0,'tools/blender')
import grimoire_designs as G
S=os.environ['WORK'];K=S+'/pack3d'
W,H,Q=384,512,2
FT=lambda n,z,w=None:(lambda f:(f.set_variation_by_axes([w]) if w else None,f)[1])(ImageFont.truetype(K+'/pages/fonts/'+n,z))
CUR=lambda z,w=600:FT('DancingScript.ttf',z,w); INC=lambda z:FT('IMFellEnglish-Italic.ttf',z)
def noise(rng,w,h,c):
    a=rng.random((h//c+2,w//c+2)).astype('f4');return np.asarray(Image.fromarray((a*255).astype('u1')).resize((w,h),Image.BICUBIC)).astype('f4')/255
def paper(seed,dark=False):
    r=np.random.default_rng(seed);w,h=W*Q,H*Q
    n=.5*noise(r,w,h,120)+.3*noise(r,w,h,40)+.2*noise(r,w,h,9)
    y,x=np.mgrid[0:h,0:w];e=np.minimum(np.minimum(x,w-x),np.minimum(y,h-y))/90.
    edge=np.clip(1-e-.45*(n-.5),0,1)**2
    base=np.array((30,20,24) if dark else (236,222,188),'f4');low=np.array((12,6,9) if dark else (176,138,86),'f4')
    k=np.clip(edge*.75+(n-.5)*.35+.05,0,1)[...,None]
    a=base*(1-k)+low*k+r.normal(0,2.2,(h,w,1))
    return Image.fromarray(np.clip(a,0,255).astype('u1')).convert('RGB')
def mask(draw_fn,hw=4.8):
    class R(G.Sheet):pass
    sh=G.Sheet((0,0,W,H),hw,hw*H/W);draw_fn(G.Pen(sh));return sh.im.resize((W*Q,H*Q),Image.LANCZOS)
def lay(im,m,col,a=1.0):
    m=m.point(lambda v:int(v*a));im.paste(col,(0,0),m)
def frame(p,magic,border,hw=4.8):
    u,v=hw-.45,hw*H/W-.45
    q=G.Pen(p.sh,mirror=((1,1),(-1,1),(1,-1),(-1,-1)))
    G.BORDER[border](q,u,v)
    q.s([(0,v-.62),(u-1.5,v-.62)]+G.bez((u-1.5,v-.62),(u-.9,v-.62),(u-.62,v-.9),(u-.62,v-1.5),10)+[(u-.62,0)],.045)
    for a in(0,):
        q.s(G.curl(u-1.05,v-1.05,.42,.05,.6,1.25,30),.07,.03)
    q.p([(0,v-.62+.2),(.32,v-.62),(0,v-.62-.2)])
def artwork(kind,arg):
    """RGBA drawing -> (ink lines mask, wash RGB, alpha)"""
    n=640
    im=Image.open(arg).convert('RGBA').resize((n,n),Image.LANCZOS) if kind=='icon' else None
    if kind=='page':
        p=Image.open(arg).convert('RGB');w,h=p.size
        a=np.asarray(p).astype(int);bg=np.array((231,219,186));d=np.abs(a-bg).sum(2)>70
        sp=a.max(2)-a.min(2);pawn=(np.abs(a-np.array((110,93,76))).sum(2)<40)|(np.abs(a-np.array((184,170,134))).sum(2)<34)
        al=(d&~pawn).astype('u1')*255
        c=int(w*.095);al[:c]=0;al[-c:]=0;al[:,:c]=0;al[:,-c:]=0
        al=np.asarray(Image.fromarray(al).filter(ImageFilter.MedianFilter(5)))
        p=p.convert('RGBA');p.putalpha(Image.fromarray(al));s=max(p.size);q=Image.new('RGBA',(s,s));q.paste(p,((s-w)//2,(s-h)//2));im=q.resize((n,n),Image.LANCZOS)
    A=im.getchannel('A').point(lambda v:255*(v>128));big=A.filter(ImageFilter.MinFilter(9)).filter(ImageFilter.MaxFilter(15)) if kind=='page' else A;im.putalpha(ImageChops.multiply(im.getchannel('A'),big));bb=big.getbbox();im=im.crop(bb);k=n*.94/max(im.size);im=im.resize((int(im.width*k),int(im.height*k)),Image.LANCZOS)
    o=Image.new('RGBA',(n,n));o.paste(im,((n-im.width)//2,(n-im.height)//2));return o
def ink(im,seed,accent,dark=False):
    r=np.random.default_rng(seed);n=im.width;a=np.asarray(im).astype('f4');al=a[...,3]/255;rgb=a[...,:3]
    g=rgb.mean(2)*al+255*(1-al)
    e=sum(np.abs(np.roll(c,1,ax)-np.roll(c,-1,ax)) for c in(rgb[...,0]*al,rgb[...,1]*al,rgb[...,2]*al,al*255) for ax in(0,1))
    line=Image.fromarray(np.clip(e*1.3-60,0,255).astype('u1')).filter(ImageFilter.MaxFilter(3))
    y,x=np.mgrid[0:n,0:n];wob=lambda s:(noise(np.random.default_rng(seed+s),n,n,26)-.5)*7
    ix,iy=np.clip(x+wob(1),0,n-1).astype(int),np.clip(y+wob(2),0,n-1).astype(int)
    L=np.asarray(line)[iy,ix]/255.;L*=np.clip(.55+noise(r,n,n,14)*.9,0,1)
    gg,aa=g[iy,ix],al[iy,ix]
    ang=((x+y)%9<2.2)|(((x-y)%9<2)&(gg<60));hatch=((gg<105)&ang&(aa>.5))*.6+((gg<200)&((x+y)%18<1.8)&(aa>.5))*.35
    wash=rgb[iy,ix];m=wash.mean(2,keepdims=True);wash=m+(wash-m)*1.25
    wash=(wash*.72+72) if not dark else wash*.7
    wa=aa*np.clip(.42+.5*(noise(r,n,n,60)-.3),.45,.95)
    return np.clip(np.maximum(L,hatch),0,1),wash,wa
def put_art(page,art,cx,cy,size,inkc,seed,accent,dark):
    L,w,wa=ink(art,seed,accent,dark);k=(int(size),int(size));f=lambda m:Image.fromarray((m*255).astype('u1')).resize(k,Image.LANCZOS)
    pos=(int(cx-size/2),int(cy-size/2));reg=page.crop((*pos,pos[0]+k[0],pos[1]+k[1])).convert('RGB')
    ws=Image.fromarray(np.clip(w,0,255).astype('u1')).resize(k,Image.LANCZOS)
    mul=ImageChops.multiply(reg,ws) if not dark else ImageChops.screen(reg,ws)
    reg=Image.composite(mul,reg,f(wa).point(lambda v:min(255,int(v*1.5))));reg.paste(inkc,(0,0),f(L));page.paste(reg,pos)
def text_page(name,text,inc,magic,border,acc,inkc,seed,dark=False,sign=True,no=''):
    im=paper(seed,dark);d=ImageDraw.Draw(im);w,h=im.size
    lay(im,mask(lambda p:frame(p,magic,border)),acc,.9)
    def lines(txt,font,y,lead,col,center=False,y1=.93,pad=0,dry=False):
        words=txt.split();cur=[]
        while words and y<h*y1:
            a,b=.13,.87
            a+=pad;b-=pad
            cur=[]
            while words and d.textlength(' '.join(cur+[words[0]]),font=font)<(b-a)*w:cur.append(words.pop(0))
            if not cur:y+=lead*.5;continue
            t=' '.join(cur);x=a*w+((b-a)*w-d.textlength(t,font=font))/2 if center else a*w
            if not dry:d.text((x,y),t,font=font,fill=col)
            y+=lead
        return y if not words else 9999
    y=h*.095
    z=66 if len(name)<15 else 56
    y=lines(name,CUR(z,700),y,z*1.0,acc,True,pad=.05)+8
    a,b=.13,.87;c=(a+b)/2*w;q=(b-a)*w*.36
    d.line([(c-q,y+8),(c-22,y+8)],fill=acc,width=3);d.line([(c+22,y+8),(c+q,y+8)],fill=acc,width=3);d.polygon([(c-13,y+8),(c,y-1),(c+13,y+8),(c,y+17)],fill=acc)
    for s in(-1,1):d.ellipse((c+s*q-5,y+3,c+s*q+5,y+13),fill=acc)
    y+=34
    foot=.83
    for z in range(66,30,-3):
        e=lines(text,CUR(z,600),y,z*1.15,inkc,dry=True)+z*.5;e=lines('“'+inc+'”',INC(int(z*.92)),e,z*1.05,acc,True,dry=True)
        if e<h*foot:break
    gap=(h*foot-e)*.3
    e=lines(text,CUR(z,600),y+gap*.6,z*1.15,inkc)+z*.5+gap;lines('“'+inc+'”',INC(int(z*.92)),e,z*1.05,acc,True)
    m=mask(lambda p:G.SIGN[magic](p.at(0,-4.55,0,.62)));lay(im,m,acc,.85)
    return im
def pic_page(art,magic,border,acc,inkc,seed,dark=False,sub=''):
    im=paper(seed+7,dark);w,h=im.size
    lay(im,mask(lambda p:frame(p,magic,border)),acc,.9)
    def halo(p):
        p.o(0,.55,3.35,.05);p.o(0,.55,3.52,.09)
        for i in range(24):
            a=i*G.TAU/24;p.s([(G.pol(3.6,a)[0],.55+G.pol(3.6,a)[1]),(G.pol(3.72 if i%2 else 3.85,a)[0],.55+G.pol(3.72 if i%2 else 3.85,a)[1])],.06)
    lay(im,mask(halo),acc,.7);cx,cy,sz=w/2,h/2-.55*w/9.6,w*.6
    if isinstance(art,Image.Image):put_art(im,art,cx,cy,sz,inkc,seed,acc,dark)
    else:
        z=sz/w*4.8;m=mask(lambda p:G.SIGN[magic](p.at((cx/w-.5)*9.6,(.5-cy/h)*12.8,0,z)))
        n=np.asarray(m).astype('f4')/255;y,x=np.mgrid[0:h,0:w];t=n*(.62+.3*((x+y)%11<4));e=np.asarray(m.filter(ImageFilter.FIND_EDGES).filter(ImageFilter.MaxFilter(3)))/255.
        lay(im,Image.fromarray((np.clip(t,0,1)*255).astype('u1')),acc);lay(im,Image.fromarray((e*255).astype('u1')),inkc)
    if sub:
        d=ImageDraw.Draw(im);f=CUR(34,600);d.text(((w-d.textlength(sub,font=f))/2,h*.862),sub,font=f,fill=inkc)
    return im
# devil script
import importlib.util
def alphabet(n=24):
    r,o=random.Random("devil script v1"),[]
    while len(o)<n:
        st=((2,0),(2,6),r.choice(((0,5),(4,5),(0,6),(4,4))));mk=[]
        for _ in range(2):
            y=r.randrange(0,6);mk.append(r.choice([((0,y),(2,y+1)),((4,y),(2,y+1)),((0,y),(4,y)),((0,y),(1,y+1),(0,y+1)),((3,y),(4,y),(4,y+1),(3,y+1),(3,y)),((4,y),(3,y))]))
        s=tuple([st]+mk)
        if s not in o:o.append(s)
    return o
def devil_text(seed,acc,inkc):
    im=paper(seed,True);w,h=im.size;r=random.Random(seed);A=alphabet();d=ImageDraw.Draw(im)
    def gl(x,y,k,s,c,wd):
        for st in s:
            q=[(x+a*k+r.uniform(-.8,.8),y+b*k+r.uniform(-.8,.8)) for a,b in st];d.line(q,fill=c,width=wd,joint='curve')
            for a in(q[0],):d.ellipse((a[0]-wd*.9,a[1]-wd*.9,a[0]+wd*.9,a[1]+wd*.9),fill=c)
    lay(im,mask(lambda p:frame(p,'anti_magic','crack')),acc,.8)
    x=w*.24
    for _ in range(6):gl(x,h*.10,13,r.choice(A),acc,7);x+=72
    y=h*.24;d.line([(w*.2,y-14),(w*.8,y-14)],fill=acc,width=4)
    while y<h*.84:
        x=w*.15
        while x<w*.80:
            for _ in range(r.randint(2,5)):
                if x>w*.82:break
                gl(x,y,7,r.choice(A),inkc if r.random()<.93 else acc,4);x+=37
            x+=20
        y+=64
    b=Image.new('L',im.size);bd=ImageDraw.Draw(b)
    for _ in range(9):
        cx,cy,q=r.uniform(.1,.9)*w,r.uniform(.1,.95)*h,r.uniform(4,20);bd.ellipse((cx-q,cy-q,cx+q,cy+q),fill=150)
    lay(im,b,(90,8,20));return im
def spread(L,R,out):
    o=Image.new('RGB',(W*2*Q,H*Q));o.paste(L,(0,0));o.paste(R,(W*Q,0));o=o.resize((W*2,H),Image.LANCZOS);o.save(out);return o
hexc=lambda s:tuple(int(s[i:i+2],16) for i in(1,3,5))
if __name__=='__main__':
    ST={r['magic']:r for r in csv.DictReader(open(K+'/pages/styles.csv'))}
    def spell(m,i):
        if m=='flame':return dict(name='Fireball',text='A ball of flame leaps from the hand. It bursts where it lands, and the fire stays a while.',incantation='Burn, and be seen.')
        r=next(r for r in csv.DictReader(open(f'{K}/spells/{m}.csv',encoding='utf-8')) if r['id']==i)
        return dict(name=r['name'],text=r['text'].replace('|',' '),incantation=r['incantation'].replace('|',' '))
    out=sys.argv[1]
    for n,(m,i,b,kind) in enumerate([
        ('briar','thorn_lash','thorn','page'),('sword','skyfall_blades','double','icon'),('shadow','walpurgis_night','rope','icon'),('explosion','grand_explosion','zig','icon'),
        ('sealing','grand_seal','notch','icon'),('mist','bewildering_forest','scallop','icon'),('briar','blue_rose_paradise','thorn','page'),('flame','-','double','sign')]):
        s=spell(m,i);acc=hexc(ST[m.upper()]['accent']);inkc=tuple(int(c*.7+v*.3) for c,v in zip((48,30,20),hexc(ST[m.upper()]['ink'])))
        art=artwork(kind,f'{K}/pages/{m}/{i}.png' if kind=='page' else f'{S}/ink/{m}_{i}.png') if kind!='sign' else None
        seed=100+n*13
        spread(pic_page(art,m,b,acc,inkc,seed),text_page(s['name'],s['text'],s['incantation'],m,b,acc,inkc,seed),f'{out}/{m}_{i}.png')
    acc,inkc=(196,28,48),(214,196,186)
    spread(pic_page(None,'anti_magic','crack',acc,(240,60,70),71,True),devil_text(72,acc,inkc),f'{out}/devil.png')
