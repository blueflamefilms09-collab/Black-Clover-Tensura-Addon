"""Everything visual.spellPages reads, into src/main/resources/assets/anime_multiverse/textures/grimoire_pages: the empty pages of each magic (blank/MAGIC.png), one picture per spell of the main magics (MAGIC/page.png), the shapes the other
spells are made of (sign/SHAPE.png, those that pages.txt of assign.py names)
and the letters (letters.png + letters.txt). Grey stands for a level as in the design sheets; 200 = clean paper. FONT = DancingScript.ttf (SIL Open Font License, licence next to the letters).
Run from the repo's root:  FONT=... python tools/grimoire_revamp/spell_pages/export.py [blank|pictures|letters|signs] [MAGIC...|SHAPE...]"""
import os,sys; A=sys.argv[1:]; sys.argv=['x']; sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
from pages import *
import main_magics
from PIL import ImageFilter
WHAT=['blank','pictures','letters','signs']; MAGICS={l.split()[0].lower() for l in open(os.path.dirname(os.path.abspath(__file__))+'/spell_names.txt') if l.strip()}|{k.split('/')[0].lower() for k in SP if '/' in k}; OUT='src/main/resources/assets/anime_multiverse/textures/grimoire_pages'
GREY8=np.array([0,85,170,255,30,60,115,200],np.uint8); HALO=6; N=255
def save(a,path):
    """as few bits a dot as the levels need"""
    os.makedirs(os.path.dirname(path),exist_ok=True); im=Image.fromarray(a.astype(np.uint8),'P'); im.putpalette([int(v) for g in GREY8 for v in (g,g,g)]+[0]*(768-24)); im.save(path,optimize=True,bits=3 if a.max()<8 else 8)
def blank(sgn):
    body,_,border,layout,kw,hand,n=D[sgn]; fw,fh=4.9,4.9*128/96; H,W=512,384; out=np.zeros((H,W*2),np.uint8)
    for right in (0,1):
        box=G.PAGE_R if right else G.PAGE_L; sh=G.Sheet(box,fw,fh); G.ruling(G.Pen(sh,mirror=((1,1),(-1,1),(1,-1),(-1,-1))),body,border); a=np.zeros((H,W),np.uint8); a[sh.done()]=2
        if right: sh=G.Sheet(box,fw,fh); G.script(G.Pen(sh),hand,sgn); a[sh.done()&(a==0)]=1
        else:
            u=W/9.8; cx,cy=W/2,H*.47; y0=(H/2-cy)/u; sh=G.Sheet((0,0,W/F,H/F),4.9,4.9*H/W); p=G.Pen(sh); P.ring(p,sum(map(ord,sgn))%8,y0)
            for i in range(72): t=i*TAU/72; R=3.15 if i%2 else 2.8; p.s([(pol(1.2,t)[0],y0+pol(1.2,t)[1]),(pol(R,t)[0],y0+pol(R,t)[1])],.012)
            p.s([(-1.5,-5.55),(1.5,-5.55)],.10); [p.p([(f*2.1,-5.55),(f*1.8,-5.4),(f*1.5,-5.55),(f*1.8,-5.7)]) for f in (1,-1)]; p.star(0,-5.55,.26,4,.4)
            a[sh.done()&(a==0)]=1; SP['_s']=P.PLATE.get(sgn,G.SIGN[sgn]); sm=drawing('_s',round(1.3*u),1.12,hatch=False)
            for sx in (-1,1):
                for y in (4.75,-3.95): P.lay(a,sm if sx>0 else sm[:,::-1],cx+sx*3.4*u,H/2-y*u,2)
        out[:,right*W:right*W+W]=a
    save(out,f'{OUT}/blank/{sgn}.png')
def picture(key,to=None):
    pic=drawing(key,N); a=np.pad(pic,HALO); wipe=np.asarray(Image.fromarray((a>0).astype(np.uint8)*255).filter(ImageFilter.MaxFilter(2*HALO+1)))
    o=Image.fromarray(np.pad(wipe,1)).copy(); ImageDraw.floodfill(o,(0,0),128); wipe=np.asarray(o)[1:-1,1:-1]!=128
    b=np.where(wipe,7,0); b[(a>0)&(a!=2)]=a[(a>0)&(a!=2)]; save(b,f'{OUT}/{to or key.lower()}.png')
def shape(name):
    import motifs; SP['s:'+name]=motifs.get(name.replace('flame_','FLAME/').replace('-','*')); picture('s:'+name,'sign/'+name)
def sign(k):
    """one of the 26 signs of a devil's hand: it hangs from a thorned line, a hooked stem and claws; drawn 4 times too big"""
    import random; r=random.Random(k*31+5); w,h=184,400; im=Image.new('L',(w+80,h),0); d=ImageDraw.Draw(im); pi=np.pi; B=lambda *q:[tuple(p) for p in bez(*q,90)]
    def stroke(P,w0,w1):
        for i,(x,y) in enumerate(P): t=i/(len(P)-1); q=(w0+(w1-w0)*t)*(.45+.9*sin(pi*min(1,t*1.05+.10))); d.ellipse([x+40-q,y-q,x+40+q,y+q],fill=255)
    d.polygon([(40,92),(40+w,92),(40+w,112),(40,112)],fill=255); x=62+k%3*28; deep=300+(70 if k%4==0 else 0)-(50 if k%4==2 else 0)
    d.polygon([(40+x-26,96),(40+x+10,40 if k%2 else 62),(40+x+24,96)],fill=255); stroke(B((x,100),(x+r.uniform(-26,26),170),(x+30,230),(x-24,deep)),17,5)
    if k%4!=2: stroke(B((x-24,deep),(x-44,deep+20),(x-60,deep-6),(x-50,deep-40)),7,3)
    for j in range(1+(k//2)%3): y=150+j*56; f=1 if (k+j)%2 else -1; stroke(B((x+4,y),(x+f*40,y-26),(x+f*74,y-4),(x+f*(50 if k%2 else 76),y+(44 if (k//3+j)%2 else -30))),13,4)
    if k%5==0: d.ellipse([40+130,250,40+158,278],fill=255)
    if k%5==2: d.polygon([(40+12,232),(40+32,206),(40+52,232),(40+32,258)],fill=255)
    if k%5==4: stroke(B((20,300),(60,340),(120,330),(168,280)),11,4)
    im=im.resize(((w+80)//4,h//4),Image.LANCZOS); b=im.getbbox(); return im.crop(b),(b[0]-10,b[1],b[2],b[3])
def letters():
    E=96; f=ImageFont.truetype(FONT,E); f.set_variation_by_axes([700]); chars=[chr(c) for c in range(32,127)]+list('àâäçèéêëíîïñóôöøùúûüāēīōū’–—×ÉÈÀÂÇÊÔ'); base=f.getbbox('x',anchor='ls'); mid=-(f.getbbox('H',anchor='ls')[3]+f.getbbox('H',anchor='ls')[1])/2*.8
    W,x,y,h=1024,1,1,0; sheet=Image.new('L',(W,2048),0); T=[str(E)]
    def put(code,im,ox,oy,adv):
        nonlocal x,y,h
        if x+im.width+1>W: x,y,h=1,y+h+1,0
        sheet.paste(im,(x,y)); T.append(' '.join(str(int(round(v))) for v in (code,x,y,im.width,im.height,ox,oy,adv))); x+=im.width+1; h=max(h,im.height)
    for c in chars:
        b=f.getbbox(c,anchor='ls'); w,g=max(1,b[2]-b[0]),max(1,b[3]-b[1]); im=Image.new('L',(w,g),0); ImageDraw.Draw(im).text((-b[0],-b[1]),c,font=f,fill=255,anchor='ls'); put(ord(c),im,b[0],b[1]+mid,f.getlength(c))
    for k in range(26): im,b=sign(k); put(0xE000+k,im,b[0],b[1]-54,45)
    sheet.crop((0,0,W,y+h+1)).quantize(16).convert('L').save(OUT+'/letters.png',optimize=True); open(OUT+'/letters.txt','w').write('\n'.join(T)+'\n')
if __name__=='__main__':
    from multiprocessing import Pool
    what=[a for a in A if a in WHAT] or WHAT; only=[a for a in A if a.isupper()]; NAMES=[a for a in A if a.islower() and a not in WHAT]
    os.makedirs(OUT,exist_ok=True); keys=[k for k in SP if '/' in k and (not only or k.split('/')[0] in only)]
    if 'letters' in what: letters()
    with Pool(4) as q:
        if 'blank' in what: q.map(blank,[o.lower() for o in only] or sorted(MAGICS),1)
        if 'pictures' in what: q.map(picture,keys,1)
        if 'signs' in what: q.map(shape,NAMES or sorted({l.split()[2] for l in open(OUT+'/pages.txt') if l[0] not in '#=\n'}),4)
