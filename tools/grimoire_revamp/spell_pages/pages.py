"""The two pages of a spell as level sheets lv_MAGIC_spell.png in the current folder; Spread.java paints them with the mod's own painter. FONT = DancingScript.ttf (OFL)"""
import os,sys; sys.argv=['x']; sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
from spells import *
from PIL import ImageDraw, ImageFont
import importlib
FONT=os.environ.get('FONT','DancingScript.ttf')
D=G.D
JOB=[('FLAME','flame',[('leo_rugiens','Leo Rugiens'),('exploding_fireball','Exploding Fireball'),('calidos_brachium','Calidos Brachium')]),
     ('WATER','water',[('sea_dragons_roar',"Sea Dragon's Roar"),('sea_dragons_cradle',"Sea Dragon's Cradle"),('valkyrie_dress','Valkyrie Dress')]),
     ('DARK','dark',[('avidya_slash','Dark Cloaked\nAvidya Slash'),('black_hole','Black Hole'),('dimension_slash','Dark Cloaked\nDimension Slash')])]
F=4; GREY=np.array([0,85,170,255,30,60,115],np.uint8)
def name_on(page,text,hand):
    H,W=page.shape; lines=text.split('\n'); big=4
    size=int((62 if len(lines)==1 else 50)*big)
    def f(z): t=ImageFont.truetype(FONT,z); t.set_variation_by_axes([700]); return t
    while max(f(size).getlength(l) for l in lines)>W*.76*big: size-=big
    t=f(size); lead=size*.98; top=52*big; h=int(top+lead*len(lines)+30*big); im=Image.new('L',(W*big,h),0); d=ImageDraw.Draw(im)
    for i,l in enumerate(lines): d.text((W*big/2,top+lead*(i+.5)),l,font=t,fill=255,anchor='mm')
    y=top+lead*len(lines)+12*big; d.line((W*big*.24,y,W*big*.76,y),fill=255,width=int(2.0*big)); r=7*big; d.polygon([(W*big/2,y-r),(W*big/2+r*1.8,y),(W*big/2,y+r),(W*big/2-r*1.8,y)],fill=255)
    a=np.asarray(im.resize((W,h//big),Image.BOX))>110; b=a.shape[0]; x0,x1=int(W*.115),int(W*.885)
    z=page[:b]; z[a]=1
    return b+6
def build(job):
    M,sgn,(key,title)=job
    body,_,border,layout,kw,hand,n=D[sgn]; fw,fh=4.9,4.9*128/96; H,W=512,384
    out=np.zeros((G.H*F,G.W*F),np.uint8)
    for box,right in ((G.PAGE_L,False),(G.PAGE_R,True)):
        sh=G.Sheet(box,fw,fh); G.ruling(G.Pen(sh,mirror=((1,1),(-1,1),(1,-1),(-1,-1))),body,border); a=np.zeros((H,W),np.uint8); a[sh.done()]=2
        if right:
            sh=G.Sheet(box,fw,fh); G.script(G.Pen(sh),hand,key); s=sh.done().copy(); t=np.zeros_like(a); b=name_on(t,title,hand)
            free=[y for y in range(b,H) if not s[y].any()]; s[:free[0] if free else b]=False; a[s&(a==0)]=1; a[t==1]=1
        else:
            u=W/9.8; cx,cy=W/2,H*.47; y0=(H/2-cy)/u; sh=G.Sheet((0,0,W/F,H/F),4.9,4.9*H/W); p=G.Pen(sh); P.ring(p,sum(map(ord,sgn))%8,y0)
            for i in range(72): t=i*TAU/72; R=3.15 if i%2 else 2.8; p.s([(pol(1.2,t)[0],y0+pol(1.2,t)[1]),(pol(R,t)[0],y0+pol(R,t)[1])],.012)
            p.s([(-1.5,-5.55),(1.5,-5.55)],.10); [p.p([(f*2.1,-5.55),(f*1.8,-5.4),(f*1.5,-5.55),(f*1.8,-5.7)]) for f in (1,-1)]; p.star(0,-5.55,.26,4,.4)
            a[sh.done()&(a==0)]=1; P.lay(a,drawing(key,round(6.5*u/3)*3//1),cx,cy,6)
            SP['_s']=P.PLATE.get(sgn,G.SIGN[sgn]); sm=drawing('_s',round(1.3*u),1.12,line=3.2*round(1.3*u)**-1*424/2.6 if False else None,hatch=False)
            for sx in (-1,1):
                for y in (4.75,-3.95): P.lay(a,sm if sx>0 else sm[:,::-1],cx+sx*3.4*u,H/2-y*u,2)
        out[box[1]*F:(box[1]+box[3])*F,box[0]*F:(box[0]+box[2])*F]=a
    Image.fromarray(GREY[out]).save('lv_%s_%s.png'%(M,key))
if __name__=='__main__':
    from multiprocessing import Pool
    with Pool(4) as q: q.map(build,[(M,s,k) for M,s,l in JOB for k in l])
