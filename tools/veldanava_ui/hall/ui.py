"""Lays the words over the finished picture. Pixel letters at 1/3 size, blown up, so they sit in the same blocky world."""
import os, sys
from PIL import Image, ImageDraw, ImageFont
bg,out,tier,ch,btn=sys.argv[1:6]; names=sys.argv[6:9]; desc=sys.argv[9]; tier=int(tier); ch=int(ch); Z=3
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
for i,(x,n) in enumerate(zip((167,320,473),names)):
    on=i==ch; w=max(100,int(d.textlength(n,font=f))+18); slab(x-w//2,277,x+w//2,295,on); tx(x,286,n,GOLD if on else WHITE)
tx(320,314,desc,WHITE); slab(270,325,370,347,True); tx(320,336,btn,GOLD,g)
T=['Normal','Trial','Purgatory','Abyss','Hell']; C=[(214,222,236),(120,200,255),(190,130,255),(255,120,70),(255,56,56)]
x=20; tx(x,322,'Your difficulty',GREY,a='lm'); tx(x,337,T[tier],C[tier]+(255,),g,'lm'); x+=int(d.textlength(T[tier],font=g))+10
for k in range(5):
    q=x+k*11; d.polygon([(q,337),(q+4,333),(q+8,337),(q+4,341)],fill=(10,10,16,255)); d.polygon([(q+1,337),(q+4,334),(q+7,337),(q+4,340)],fill=C[tier]+(255,) if k<=tier else (52,56,70,255))
tx(620,337,'Choose 1 skill',GREY,a='rm')
sh=Image.new('RGBA',(W,H)); sd=ImageDraw.Draw(sh)
for y in range(880,H): sd.line((0,y,W,y),fill=(6,7,12,int(165*(y-880)/(H-880))))
im.alpha_composite(sh); im.alpha_composite(L.resize((W,H),0)); im.convert('RGB').save(out,quality=94)
