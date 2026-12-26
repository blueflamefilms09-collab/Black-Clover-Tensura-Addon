"""Lays the words over the finished picture. Pixel letters at 1/3 size, blown up, so they sit in the same blocky world."""
import os, sys
from PIL import Image, ImageDraw, ImageFont
bg,out,tier,ch,btn=sys.argv[1:6]; bonus='--bonus' in sys.argv; *names,desc=[a for a in sys.argv[6:] if a!='--bonus']; tier=int(tier); ch=int(ch); Z=3; N=len(names)
XS=[round(320+(i-(N-1)/2)*{2:5.2,3:4.35,4:3.1}.get(N,2.75)*35.2) for i in range(N)]        # where the stands of hall.py are on the screen
F=os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','fonts','PixelifySans-Medium.ttf')
im=Image.open(bg).convert('RGBA'); W,H=im.size; L=Image.new('RGBA',(W//Z,H//Z)); d=ImageDraw.Draw(L); d.fontmode='1'; f=ImageFont.truetype(F,12); g=ImageFont.truetype(F,16)
def tx(x,y,t,c,ft=f,a='mm'): d.text((x+1,y+1),t,font=ft,fill=(8,8,14,255),anchor=a,features=['-liga']); d.text((x,y),t,font=ft,fill=c,anchor=a,features=['-liga'])
def slab(x0,y0,x1,y1,on=False):
    """a stone plate with chipped corners and a metal lip"""
    lip=(233,186,92,255) if on else (92,100,122,255); lo=(122,82,30,255) if on else (46,50,64,255); fill=(38,30,30,238) if on else (24,26,36,232)
    d.rectangle((x0+2,y0,x1-2,y1),fill=(10,10,16,255)); d.rectangle((x0,y0+2,x1,y1-2),fill=(10,10,16,255)); d.rectangle((x0+2,y0+1,x1-2,y1-1),fill=lo); d.rectangle((x0+1,y0+2,x1-1,y1-2),fill=lo); d.line((x0+2,y0+1,x1-2,y0+1),fill=lip); d.line((x0+1,y0+2,x0+1,y1-2),fill=lip); d.rectangle((x0+3,y0+3,x1-3,y1-3),fill=fill)
    for x in(x0+2,x1-3):
        for y in(y0+2,y1-3): d.rectangle((x,y,x+1,y+1),fill=lip)
WHITE=(232,236,246,255); GOLD=(255,214,122,255); GREY=(160,168,190,255)
def two(n):
    w=n.split(); k=len(w)//2+len(w)%2 if len(w)>2 else 1; return [' '.join(w[:k]),' '.join(w[k:])] if N>3 and len(w)>1 and d.textlength(n,font=f)>74 else [n]
for i,(x,n) in enumerate(zip(XS,names)):
    on=i==ch; q=two(n); w=max(88 if N>3 else 100,max(int(d.textlength(t,font=f)) for t in q)+16); y=286 if N<=3 else 288; h=9 if N<=3 else 14
    slab(x-w//2,y-h,x+w//2,y+h,on); star=bonus and i==N-1
    for k,t in enumerate(q): tx(x,y+(k*11-5 if len(q)>1 else 0),t,GOLD if on else (150,205,255,255) if star else WHITE)
    if star: tx(x,177,'Great fight!',(150,205,255,255))
tx(320,314,desc,WHITE); slab(270,325,370,347,True); tx(320,336,btn,GOLD,g)
T=['Normal','Trial','Purgatory','Abyss','Hell']; C=[(214,222,236),(120,200,255),(190,130,255),(255,120,70),(255,56,56)]
x=20; tx(x,322,'Your difficulty',GREY,a='lm'); tx(x,337,T[tier],C[tier]+(255,),g,'lm'); x+=int(d.textlength(T[tier],font=g))+10
for k in range(5):
    q=x+k*11; d.polygon([(q,337),(q+4,333),(q+8,337),(q+4,341)],fill=(10,10,16,255)); d.polygon([(q+1,337),(q+4,334),(q+7,337),(q+4,340)],fill=C[tier]+(255,) if k<=tier else (52,56,70,255))
tx(620,337,'Choose 1 skill',GREY,a='rm')
sh=Image.new('RGBA',(W,H)); sd=ImageDraw.Draw(sh)
for y in range(880,H): sd.line((0,y,W,y),fill=(6,7,12,int(165*(y-880)/(H-880))))
im.alpha_composite(sh); im.alpha_composite(L.resize((W,H),0)); im.convert('RGB').save(out,quality=94)
