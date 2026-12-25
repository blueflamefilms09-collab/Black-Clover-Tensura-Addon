# Mock-up: the New Order menu, in GUI pixels shown at 4x, from the game's own card and seal art. Every text, icon and plate claims a box; an overlap or a box that leaves its panel fails the run.
# Run: python3 book_preview.py <rules.txt> <outdir>   (rules.txt: ordinal|title|shape|gives|opens|themis|price|seconds|rest|colour|about|great)
import sys,os,math
from PIL import Image,ImageDraw,ImageFont
HERE=os.path.dirname(os.path.abspath(__file__)); ART=f"{HERE}/../../src/main/resources/assets/anime_multiverse/textures/gui/neworder/"
CARD=Image.open(ART+"card.png").convert("RGBA"); SEALS=Image.open(ART+"seals.png").convert("RGBA"); Z=4; MASTERY=60; CHOSEN=3
R=[l.split("|") for l in open(sys.argv[1]).read().split("\n") if l]; OUT=sys.argv[2]; os.makedirs(OUT,exist_ok=True)
NAVY,ROWC,SELC,LINE,GOLD,WHITE,DIM=(14,20,56),(29,41,102),(84,62,22),(58,74,156),(255,208,88),(244,244,250),(122,128,152)
FONTS={}
def F(s,bold=True):
    k=(round(s*Z),bold)
    if k not in FONTS: FONTS[k]=ImageFont.truetype("DejaVuSans-Bold.ttf" if bold else "DejaVuSans.ttf",k[0])
    return FONTS[k]
class Screen:
    def __init__(s,W,H): s.W,s.H=W,H; s.im=Image.new("RGBA",(W*Z,H*Z),(8,11,32,255)); s.d=ImageDraw.Draw(s.im); s.boxes={}
    def claim(s,panel,box,name):
        px,py,pw,ph=panel; x,y,w,h=box
        assert x>=px and y>=py and x+w<=px+pw+.01 and y+h<=py+ph+.01, f"{s.W}x{s.H}: '{name}' {box} leaves its panel {panel}"
        for o,n in s.boxes.get(panel,[]):
            assert x+w<=o[0]+.01 or o[0]+o[2]<=x+.01 or y+h<=o[1]+.01 or o[1]+o[3]<=y+.01, f"{s.W}x{s.H}: '{name}' {box} overlaps '{n}' {o}"
        s.boxes.setdefault(panel,[]).append((box,name))
    def rect(s,x,y,w,h,fill,edge=None):
        s.d.rectangle((round(x*Z),round(y*Z),round((x+w)*Z)-1,round((y+h)*Z)-1),fill=fill,outline=edge,width=Z if edge else 0)
    def frame(s,x,y,w,h):     # plain gold frame: nothing tiled, so nothing is ever cut in half
        for i,c in enumerate([(58,36,8),(255,226,142),(206,150,40),(92,60,14)]): s.rect(x+i,y+i,w-2*i,h-2*i,c)
        s.rect(x+4,y+4,w-8,h-8,NAVY); return (x+5,y+5,w-10,h-10)
    def width(s,t,size,bold=True): return F(size,bold).getlength(t)/Z
    def text(s,panel,x,y,t,size,col=WHITE,room=None,mid=False,bold=True,name=None):
        if room: size=min(size,size*room/max(.1,s.width(t,size,bold)))
        assert size>=3.9, f"{s.W}x{s.H}: '{t}' only fits at an unreadable size {size:.1f}"
        f=F(size,bold); w=f.getlength(t)/Z; h=sum(f.getmetrics())/Z
        if mid: x-=w/2
        s.claim(panel,(x,y,w+.6,h+.6),name or t)
        s.d.text(((x+.6)*Z,(y+.6)*Z),t,font=f,fill=(0,0,0)); s.d.text((x*Z,y*Z),t,font=f,fill=col)
        return h
    def put(s,panel,src,x,y,w,h,name,shade=1.0,claim=True):
        if claim: s.claim(panel,(x,y,w,h),name)
        a=src.resize((round(w*Z),round(h*Z)),Image.NEAREST)
        if shade<1: l=a.convert("L").point(lambda v:int(v*shade*1.4)); a=Image.merge("RGBA",(l,l,l,a.getchannel("A")))
        s.im.alpha_composite(a,(round(x*Z),round(y*Z)))
    def icon(s,panel,n,x,y,sz,name,shade=1.0): s.put(panel,CARD.crop((n%16*16,64+n//16*16,n%16*16+16,80+n//16*16)),x,y,sz,sz,name,shade)
    def seal(s,panel,o,x,y,sz,name,ok=True): s.put(panel,SEALS.crop((o%7*64,o//7*64,o%7*64+64,o//7*64+64)),x,y,sz,sz,name,1.0 if ok else .45)
    def wrap(s,t,size,room,bold=False):
        lines=[""]
        for word in t.split():
            n=(lines[-1]+" "+word).strip()
            if s.width(n,size,bold)<=room or not lines[-1]: lines[-1]=n
            else: lines.append(word)
        return lines
def star(s,cx,cy,r,col):
    s.d.polygon([((cx+math.sin(i*math.pi/5)*(r if i%2==0 else r*.45))*Z,(cy-math.cos(i*math.pi/5)*(r if i%2==0 else r*.45))*Z) for i in range(10)],fill=col)
def flag(s,x,y,w,h,t):      # a whole flag, waving: 2 px columns moved by a sine; stands still at the pole
    cw,ch=w*.4,h*7/13
    def dy(px): return math.sin((px-x)/13-t*math.tau)*2.2*min(1,(px-x)/30)
    px=x
    while px<x+w:
        o=dy(px); shade=1+.16*math.cos((px-x)/13-t*math.tau)*min(1,(px-x)/30)
        for i in range(13):
            c=(188,30,50) if i%2==0 else (232,230,224)
            if px<x+cw and i<7: c=(34,48,112)
            s.rect(px,y+i*h/13+o,min(2,x+w-px),h/13+.3,tuple(min(255,int(v*shade)) for v in c))
        px+=2
    cols=max(3,int(cw/9))
    for r in range(3):
        for i in range(cols-(r%2)):
            sx=x+(i+.75+(r%2)*.5)*cw/(cols+.5); star(s,sx,y+(r+.5)*ch/3+dy(sx),min(2.2,ch/9),WHITE)
def opens(r): return r[5]!="true" and MASTERY>=int(r[4])
def draw(W,H,t=0.0):
    s=Screen(W,H); all_=(0,0,W,H)
    first={}
    for r in R: first.setdefault(int(r[0]),r)
    # ---- header: title plate, the flag, mastery plate
    HH=34; tw=max(s.width("THE ORDERS",10),s.width(f"New Order - {len(R)} to choose from",5.5))+18; mw=max(s.width(f"Mastery {MASTERY}%",5.5)+12,58)
    s.claim(all_,(4,3,tw,HH),"title plate"); p=s.frame(4,3,tw,HH)
    a=s.text(p,4+tw/2,p[1]+1,"THE ORDERS",10,GOLD,mid=True); s.text(p,4+tw/2,p[1]+1+a+1.5,f"New Order - {len(R)} to choose from",5.5,(215,222,245),mid=True)
    s.claim(all_,(W-4-mw,3,mw,HH),"mastery plate"); p=s.frame(W-4-mw,3,mw,HH)
    s.text(p,W-4-mw/2,p[1]+3,f"Mastery {MASTERY}%",5.5,(255,232,160),mid=True)
    for i in range(5): s.icon(p,18,p[0]+(p[2]-5*8-4*1)/2+i*9,p[1]+14,8,f"star {i}",1.0 if i<3 else .35)
    fx,fw=4+tw+6,W-4-mw-6-(4+tw+6)
    if fw>=30: s.claim(all_,(fx,3,fw,HH),"flag"); flag(s,fx,6,fw,HH-6,t)
    # ---- bottom: what stands now
    by=H-30; s.claim(all_,(4,by,W-8,27),"standing bar"); p=s.frame(4,by,W-8,27)
    lw=s.width("STANDING",5.5)+4; s.text(p,p[0]+2,p[1]+2,"STANDING",5.5,GOLD); s.text(p,p[0]+2,p[1]+9.5,"NOW",5.5,GOLD)
    cell=(p[2]-lw-4)/4
    for i,(o,n,u) in enumerate([(0,"Body: Strong","until dropped"),(4,"Bind","4 s left"),(None,"Free seal","Themis only"),(None,"Free seal","Themis only")]):
        x=p[0]+lw+4+i*cell
        if o is None: s.claim(p,(x,p[1]+1,15,15),f"empty {i}"); s.d.ellipse((x*Z,(p[1]+1)*Z,(x+15)*Z,(p[1]+16)*Z),outline=(96,104,140),width=Z)
        else: s.seal(p,o,x,p[1]+1,15,f"standing {i}")
        a=s.text(p,x+17,p[1]+1,n,5.5,WHITE if o is not None else DIM,room=cell-19,name=f"n{i}"); s.text(p,x+17,p[1]+1+a+1,u,5,(160,170,205),room=cell-19,bold=False,name=f"u{i}")
    # ---- left: every rule
    top=HH+6; ph=by-top-3; lw=min(150,int(W*.44)); s.claim(all_,(4,top,lw,ph),"rules panel"); p=s.frame(4,top,lw,ph)
    base=[r for r in first.values() if r[5]!="true"]; them=[r for r in first.values() if r[5]=="true"]
    cw=p[2]/5; lab=9; rowh=(p[3]-lab)/4; sz=min(cw-4,rowh-9.5,22)
    def grid(rs,y0):
        for i,r in enumerate(rs):
            x=p[0]+(i%5)*cw; y=y0+(i//5)*rowh; o=int(r[0]); ok=opens(r); name=r[1].replace("World of Order","World"); label=name if ok or r[5]=="true" else f"{name} {r[4]}%"
            if o==CHOSEN: s.rect(x+.5,y,cw-1,rowh-.5,SELC,GOLD)
            s.seal(p,o,x+(cw-sz)/2,y+1,sz,name+" seal",ok)
            s.text(p,x+cw/2,y+sz+1.5,label,5,(255,224,138) if o==CHOSEN else (225,230,250) if ok else DIM,room=cw-1,mid=True)
    grid(base,p[1]); s.text(p,p[0]+p[2]/2,p[1]+3*rowh+.5,"- THEMIS -",5.5,(205,176,255),mid=True); grid(them,p[1]+3*rowh+lab)
    # ---- right: the chosen rule and each order it can become
    rx=4+lw+4; rw=W-4-rx; s.claim(all_,(rx,top,rw,ph),"rule panel"); p=s.frame(rx,top,rw,ph); x0,y0,w,h=p
    rows=[r for r in R if int(r[0])==CHOSEN]
    hs=min(28,int(w*.15)); s.seal(p,CHOSEN,x0+1,y0+1,hs,"big seal")
    tx=x0+hs+5; a=s.text(p,tx,y0+1,rows[0][1].upper(),9,(143,200,255))
    yy=y0+1+a+1
    for i,l in enumerate(s.wrap(rows[0][10],5.5,w-hs-7)): yy+=s.text(p,tx,yy,l,5.5,bold=False,name=f"about{i}")+.7
    head=max(y0+1+hs,yy)+2; s.claim(p,(x0,head,w,2),"rule line"); s.rect(x0,head,w,2,(188,30,50))
    chips=[(14,f"{int(float(rows[0][6]))} magicule+"),(15,f"lasts {rows[0][7]} s"),(16,f"rests {rows[0][8]} s")]
    hint="Click an order to put it on your skill key"; hy=y0+h-8.5; s.text(p,x0+w/2,hy,hint,5.5,GOLD,room=w-4,mid=True)
    cy=hy-12.5; cw3=(w-4)/3
    for k,(n,txt) in enumerate(chips):
        x=x0+k*(cw3+2); s.claim(p,(x,cy,cw3,11),f"chip {k}"); s.rect(x,cy,cw3,11,(10,14,40),LINE); box=(x,cy,cw3,11)
        s.icon(box,n,x+2,cy+1.5,8,f"chip icon {k}"); s.text(box,x+12,cy+2,txt,5.5,room=cw3-14,name=f"chip text {k}")
    area=(x0,head+4,w,cy-2-(head+4))
    def card(k,r,x,y,cwid,chei,size,with_text=True):
        on=k==0; box=(x,y,cwid,chei); s.claim(p,box,f"card {r[2]}"); s.rect(x,y,cwid,chei,SELC if on else ROWC,GOLD if on else LINE)
        s.icon(box,4+k,x+3,y+3,10,f"icon {k}")
        a=s.text(box,x+16,y+3,r[2],6.5,(255,224,138) if on else WHITE,room=cwid-(29 if on else 19),name=f"form {k}")
        if on: s.icon(box,18,x+cwid-11,y+3,8,"picked star")
        if with_text:
            ly=y+15
            for n,l in enumerate(s.wrap(r[3],size,cwid-8)): ly+=s.text(box,x+4,ly,l,size,(255,243,208) if on else (211,218,240),bold=False,name=f"form{k} line{n}")+.7
    cols,nrows=2,(len(rows)+1)//2; cwid=(area[2]-3)/cols; chei=(area[3]-3*(nrows-1))/nrows
    size=next((z for z in (6,5.5,5,4.6) if all(15+len(s.wrap(r[3],z,cwid-8))*(sum(F(z,False).getmetrics())/Z+.7)+1.5<=chei for r in rows)),None)
    if size:        # room for all: each form with its words
        for k,r in enumerate(rows): card(k,r,area[0]+(k%2)*(cwid+3),area[1]+(k//2)*(chei+3),cwid,chei,size)
    else:           # small window: the forms as buttons, the words of the pointed one below
        for k,r in enumerate(rows): card(k,r,area[0]+(k%2)*(cwid+3),area[1]+(k//2)*19,cwid,17,0,False)
        dy=area[1]+nrows*19+1; box=(area[0],dy,area[2],area[1]+area[3]-dy); s.claim(p,box,"words"); s.rect(*box,(10,14,40),LINE); ly=dy+2
        for n,l in enumerate(s.wrap(rows[0][3],5.5,area[2]-8)): ly+=s.text(box,area[0]+4,ly,l,5.5,bold=False,name=f"word{n}")+.7
    return s
for W,H in ((480,270),(427,240),(320,240),(640,360)):
    s=draw(W,H); s.im.convert("RGB").save(f"{OUT}/menu_{W}x{H}.png"); print(f"{W}x{H}: {sum(map(len,s.boxes.values()))} boxes, no overlap")
fr=[draw(480,270,i/16).im.convert("RGB").resize((960,540),Image.LANCZOS) for i in range(16)]
fr[0].save(f"{OUT}/menu_flag.gif",save_all=True,append_images=fr[1:],duration=80,loop=0,optimize=True)
