# Mock-up: the New Order menu ("Book of Orders"), 480x270 GUI pixels shown at 4x, from the game's own card and seal art.
# Run: python3 book_preview.py <rules.txt> <out.png>   (rules.txt: ordinal|title|shape|gives|opens|themis|price|seconds|rest|colour|about|great)
import sys,os,random,textwrap
from PIL import Image,ImageDraw,ImageFont
HERE=os.path.dirname(os.path.abspath(__file__)); ART=f"{HERE}/../../src/main/resources/assets/anime_multiverse/textures/gui/neworder/"
CARD=Image.open(ART+"card.png").convert("RGBA"); SEALS=Image.open(ART+"seals.png").convert("RGBA"); Z=4; W,H=480,270; MASTERY=60; CHOSEN=3
R=[l.split("|") for l in open(sys.argv[1]).read().split("\n") if l]
im=Image.new("RGBA",(W*Z,H*Z),(10,14,40,255)); d=ImageDraw.Draw(im)
def put(src,x,y,w=None,h=None,shade=1.0,alpha=1.0):
    s=src.resize((round((w or src.width)*Z),round((h or src.height)*Z)),Image.NEAREST)
    if shade<1: r,g,b,a=s.split(); l=s.convert("L").point(lambda v:int(v*shade*1.4)); s=Image.merge("RGBA",(l,l,l,a))
    if alpha<1: s.putalpha(s.getchannel("A").point(lambda v:int(v*alpha)))
    im.alpha_composite(s,(round(x*Z),round(y*Z)))
def nine(x,y,w,h,u,v,size,c):
    mid=size-2*c
    for j in range(3):
        for i in range(3):
            sx=u+(0 if i==0 else c if i==1 else c+mid); sy=v+(0 if j==0 else c if j==1 else c+mid)
            px=x if i==0 else x+c if i==1 else x+w-c; py=y if j==0 else y+c if j==1 else y+h-c
            put(CARD.crop((sx,sy,sx+(mid if i==1 else c),sy+(mid if j==1 else c))),px,py,w-2*c if i==1 else c,h-2*c if j==1 else c)
ROW,SEL,VALUE,KEY,DROP,IDLE=range(6)
def plate(k,x,y,w,h): nine(x,y,w,h,112+k*16,8,16,3)
def icon(n,x,y,s,shade=1.0): put(CARD.crop((n%16*16,64+n//16*16,n%16*16+16,80+n//16*16)),x,y,s,s,shade)
def seal(o,x,y,s,open_=True): put(SEALS.crop((o%7*64,o//7*64,o%7*64+64,o//7*64+64)),x-s/2,y-s/2,s,s,1.0 if open_ else .45)
def F(s,bold=True): return ImageFont.truetype("DejaVuSans-Bold.ttf" if bold else "DejaVuSans.ttf",round(s*Z))
def text(x,y,t,s,col=(255,255,255),mid=False,bold=True):
    f=F(s,bold); x*=Z
    if mid: x-=d.textlength(t,font=f)/2
    d.text((x+Z*.6,y*Z+Z*.6),t,font=f,fill=(0,0,0)); d.text((x,y*Z),t,font=f,fill=col)
rng=random.Random(7)
for _ in range(90):
    x,y=rng.randrange(W),rng.randrange(H); d.rectangle((x*Z,y*Z,x*Z+Z-1,y*Z+Z-1),fill=(70,84,150))
# the flag header: stripes that wave, a canton of stars
for i in range(5):
    col=(196,34,54) if i%2==0 else (240,238,230)
    for x in range(0,W,4):
        dy=(x//24)%2; d.rectangle((x*Z,(4+i*6+dy)*Z,(x+4)*Z-1,(4+i*6+6+dy)*Z-1),fill=col)
nine(4,1,150,38,0,0,48,16)
for px in range(9,149,64): put(CARD.crop((48,0,48+min(64,149-px),27)),px,6)
d.rectangle((16*Z,10*Z,142*Z,31*Z),fill=(16,26,78))
text(79,10,"THE ORDERS",11,(255,208,88),True); text(79,23,"New Order  -  28 to choose from",5.2,(215,222,245),True)
plate(VALUE,372,8,100,16); [icon(18,376+i*10,11,10,1.0 if i<3 else .35) for i in range(5)]; text(430,12,f"Mastery {MASTERY}%",5.6,(255,232,160))
def opens(r): return r[5]!="true" and MASTERY>=int(r[4])
# left: every rule
nine(4,42,150,190,0,0,48,16)
first={}
for r in R: first.setdefault(int(r[0]),r)
base=[r for o,r in first.items() if r[5]!="true"]; themis=[r for o,r in first.items() if r[5]=="true"]
def grid(rs,top):
    for i,r in enumerate(rs):
        x,y=23+(i%5)*28,top+(i//5)*34; o=int(r[0]); ok=opens(r)
        if o==CHOSEN: plate(SEL,x-13,y-12,26,32)
        seal(o,x,y,22,ok); text(x,y+12,r[1].replace("World of Order","World"),4.4,(255,224,138) if o==CHOSEN else (225,230,250) if ok else (112,118,142),True)
        if not ok and r[5]!="true": text(x,y-3,f"{r[4]}%",5,(255,255,255),True)
grid(base,61); text(79,158,"- THEMIS -",5.5,(205,176,255),True); grid(themis,180)
text(79,215,"Grey = not open to you yet",4.4,(150,158,190),True,False)
# right: the chosen rule and every order it can become
rows=[r for r in R if int(r[0])==CHOSEN]; col=(143,200,255)
nine(158,42,318,190,0,0,48,16)
for px in range(163,471,64): put(CARD.crop((48,0,48+min(64,471-px),27)),px,47)
d.rectangle((200*Z,48*Z,466*Z,72*Z),fill=(16,26,78))
seal(CHOSEN,183,62,40)
text(208,49,rows[0][1].upper(),10,col); text(208,63,rows[0][10],5.4)
for px in range(163,471,32): put(CARD.crop((112,0,112+min(32,471-px),7)),px,74)
for k,r in enumerate(rows):
    x,y=165+(k%2)*154,85+(k//2)*56; on=k==0
    plate(SEL if on else ROW,x,y,150,52); icon(4+k,x+5,y+6,18)
    text(x+28,y+6,r[2],7,(255,224,138) if on else (255,255,255)); 
    if on: icon(18,x+136,y+4,10)
    for n,line in enumerate(textwrap.wrap(r[3],40)[:4]): text(x+28,y+18+n*7,line,4.7,(255,243,208) if on else (211,218,240),False,False)
for k,(n,t) in enumerate([(14,f"{int(float(rows[0][6]))} magicule or more"),(15,f"lasts {rows[0][7]} s"),(16,f"rests {rows[0][8]} s")]):
    plate(VALUE,165+k*102,201,100,15); icon(n,169+k*102,203,11); text(183+k*102,205,t,5,(255,255,255))
text(317,219,"Click an order to put it on your skill key",5,(255,208,88),True)
# bottom: what stands now
plate(ROW,4,235,472,31); text(12,247,"STANDING NOW",6,(255,208,88))
for i,(o,t,s) in enumerate([(0,"Body: Strong","until dropped"),(4,"Bind","4 s left"),(None,"empty","Themis"),(None,"empty","Themis")]):
    x=92+i*96
    if o is None: d.ellipse(((x)*Z,240*Z,(x+20)*Z,260*Z),outline=(96,104,140),width=Z)
    else: seal(o,x+10,250,22)
    text(x+25,242,t,5.4,(255,255,255) if o is not None else (130,138,170)); text(x+25,251,s,4.6,(160,170,205),False,False)
im.convert("RGB").save(sys.argv[2])
