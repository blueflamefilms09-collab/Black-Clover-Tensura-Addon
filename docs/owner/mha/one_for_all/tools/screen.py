# Mock-up of the One For All screen and the small display in play. Not mod code: it only draws pictures.
# usage: python screen.py <frames dir from fx3d.py> <out dir> <minecraft 1.21.1 client jar (only its font is read)> <icons dir>
# Everything is drawn in game pixels (424 x 240, fits GUI scale 3 on a 1280 x 720 window) and made 3 times bigger.
import sys,io,json,zipfile,random
from PIL import Image,ImageDraw,ImageFont
SRC,OUT,JAR,ICO=sys.argv[1:5]; W,H,Z=424,240,3
FNT=Image.open(io.BytesIO(zipfile.ZipFile(JAR).read("assets/minecraft/textures/font/ascii.png"))).convert("RGBA").split()[3]
GL={}
for c in range(32,127): g=FNT.crop((c%16*8,c//16*8,c%16*8+8,c//16*8+8)); b=g.getbbox(); GL[chr(c)]=(g,4 if c==32 else b[2]+1)
def tw(s): return sum(GL[c][1] for c in s)-1
def text(im,x,y,s,col,sh=True,big=1):
    for dx,c in ([(big,tuple(v//4 for v in col))] if sh else [])+[(0,col)]:
        q=x+dx
        for ch in s: g,w=GL[ch]; g=g.resize((8*big,8*big),0) if big>1 else g; im.paste(c,(q,y+dx),g); q+=w*big
def wrap(s,w):
    L=[""]
    for p in s.split(" "):
        n=(L[-1]+" "+p).strip()
        if tw(n)<=w: L[-1]=n
        else: L.append(p)
    return L
def mix(a,b,k): return tuple(int(p+(q-p)*k) for p,q in zip(a,b))
WH=(255,255,255);GR=(150,176,168);DIM=(92,116,110);GO=(255,205,84);RD=(255,92,76);OK=(110,232,140);INK=(6,14,13);CL=(15,38,34);CL2=(19,47,42);ED=(44,98,86)
# name, holder, colour, opens at %, uses, now(mastery text), next
Q=dict(
 smash=("Smash","Your own strength",(240,244,240),0,[("Tap","Next move of the chain"),("Hold","Air Force, an air bullet"),("Sneak","Spinning kick")]),
 blackwhip=("Blackwhip","From the 5th holder",(255,150,54),10,[("Tap","Pull a foe, or grapple"),("Hold","Swing, or whip the foes"),("Sneak","Hold one foe still")]),
 float=("Float","From the 7th holder",(255,150,205),25,[("Tap","Hover on or off"),("Hold","Dash through the air")]),
 danger_sense=("Danger Sense","From the 4th holder",(112,232,120),40,[("Sneak","This part on or off")]),
 smokescreen=("Smokescreen","From the 6th holder",(186,124,255),55,[("Tap","Smoke cloud"),("Hold","Full Blast, much bigger"),("Sneak","Breathe smoke forward")]),
 fa_jin=("Fa Jin","From the 3rd holder",(255,84,74),70,[("Sneak","Again and again: fill it"),("Tap","Spend 25%: burst jump"),("Hold","Spend all: next hit harder")]),
 gearshift=("Gearshift","From the 2nd holder",(84,160,255),90,[("Tap","Gear up. Sneak: down"),("Hold","Slow foe, speed ally"),("Hold","Stop arrows in the air")]))
NOW={0:dict(smash=["Hits up to 6 foes","Rests 3 s"],blackwhip=["1 whip, reaches 12 blocks","Rests 4 s"],float=["20 s in the air","Costs a little magicule"],danger_sense=["Warns 0.5 s before a hit","Dodges 1 hit every 12 s"]),
     1:dict(smash=["Hits up to 6 foes","Rests 3 s"],blackwhip=["6 whips, reach 32 blocks","Rests 4 s"],float=["Fast flight, no limit"],danger_sense=["Warns 0.5 s before a hit","Dodges 1 hit every 6 s"],smokescreen=["14 blocks wide, 12 s"],fa_jin=["200%: next hit +150%","Then Sore Arm"],gearshift=["All 4 gears, 120 s","Then you must rest"])}
NEXT={0:dict(smash="At 55%: safe up to 30% power",blackwhip="At 100%: 3 whips, 24 blocks",float="At 100%: flight, no limit",danger_sense="At 100%: dodge every 8 s"),1:dict(smash="Fully grown",blackwhip="Extra: Deku Overlay. Whips move you when you cannot",float="With Fa Jin: Jet flight",danger_sense="Fully grown",smokescreen="Fully grown",fa_jin="With Gearshift: Overdrive",gearshift="Extra: Overdrive. Sneak + hold with Fa Jin full")}
CO=dict(smash=[("Faux 100 Percent",0),("Hidden Strike",0),("Transmission",0)],blackwhip=[("Faux 100 Percent",0),("Blackchain",0),("Deku Overlay",0)],float=[("Jet Flight",0)],danger_sense=[],smokescreen=[("Hidden Strike",0),("Slowed Smoke",0)],fa_jin=[("Overdrive",0),("Jet Flight",0),("Blackchain",0)],gearshift=[("Overdrive",0),("Transmission",0),("Slowed Smoke",0)])
ST={}
def icon(n,f,sz):
    if n not in ST: ST[n]=Image.open(f"{ICO}/{n}_strip.png").convert("RGB")
    return ST[n].crop((0,f%16*32,32,f%16*32+32)).resize((128,128),0).resize((sz*Z,sz*Z),Image.LANCZOS)
BD={};LB={}
def bod(n,f):
    k=(n,f%24)
    if k not in BD: BD[k]=Image.open(f"{SRC}/body_{n}/{f%24:03d}.png").convert("RGBA")
    if n not in LB: LB[n]=json.load(open(f"{SRC}/body_{n}/lab.json"))
    return BD[k],{a:(110+x*136,20+(1-y)*150) for a,x,y in LB[n][str(f%24)]}
def panel(d,x0,y0,x1,y1,fill=CL,edge=ED): d.rectangle((x0,y0,x1,y1),fill=INK); d.rectangle((x0+1,y0+1,x1-1,y1-1),fill=edge); d.rectangle((x0+2,y0+2,x1-2,y1-2),fill=fill)
def cloth():          # the costume: woven cloth, a yellow scarf on top, a red belt over the power bar
    im=Image.new("RGB",(W,H),(9,14,20)); d=ImageDraw.Draw(im); r=random.Random(2)
    for y in range(0,H,8):
        for x in range(0,W,8): c=mix((9,14,20),(20,34,40),r.random()*.7+.2*(y/H)); d.rectangle((x,y,x+7,y+7),fill=c)
    d.rectangle((3,3,W-4,H-4),fill=INK); d.rectangle((4,4,W-5,H-5),fill=CL)
    for y in range(5,H-5):
        for x in range(5,W-5):
            if (x+y)%4==0 or (x-y)%8==0: im.putpixel((x,y),CL2)
    d.rectangle((4,4,W-5,17),fill=(146,104,24)); d.rectangle((4,4,W-5,5),fill=(222,172,58)); d.rectangle((4,16,W-5,17),fill=(98,66,14))
    for x in range(8,W-8,6): d.point((x,14),(196,148,46))
    d.rectangle((4,199,W-5,203),fill=(128,22,28)); d.rectangle((4,199,W-5,199),fill=(200,52,52)); d.rectangle((4,203,W-5,203),fill=(76,10,16)); d.rectangle((203,197,221,205),fill=(76,56,12)); d.rectangle((204,198,220,204),fill=(232,184,66)); d.rectangle((208,200,216,202),fill=(128,22,28))
    return im
BASE=cloth()
def draw(s,f):        # s: sel, power, safe, mast, evo, mouse, hot (shown over), tip
    im=BASE.copy(); d=ImageDraw.Draw(im); e=s["evo"]; sel=s["sel"]; P=s["power"]; over=P>s["safe"]; name,holder,col,need,uses=Q[sel]; op=e or s["mast"]>=need
    late=[]          # things that need more detail than one game pixel: icons and the figure
    # head line
    late.append(("evolved" if e else "one_for_all",7,4,14)); text(im,25,7,"One For All",WH); x=25+tw("One For All")+9; text(im,x,7,"God-class Ultimate" if e else "Unique Skill",(60,38,6) if 0 else (255,226,150))
    m=s["mast"]; text(im,250,7,"Mastery %d%%"%m,WH); d.rectangle((322,7,414,13),fill=INK); d.rectangle((323,8,323+int(90*m/100),12),fill=GO)
    for k,v in Q.items():
        if v[3]: xx=323+int(90*v[3]/100); d.rectangle((xx,8,xx,12),fill=v[2] if m>=v[3] or e else (60,72,70))
    # the holders
    for i,(k,v) in enumerate(Q.items()):
        y=22+i*20; o=e or m>=v[3]; on=k==sel; hot=s.get("hot")==k; x0=8+(4 if on else 0); x1=106+(4 if on else 0); c=v[2] if o else (74,88,86)
        panel(d,x0,y,x1,y+18,mix(CL,c,.26 if on else .14 if hot else .05) if o else (12,22,21),c if on else mix(ED,c,.5) if o else (34,50,47)); d.rectangle((x0+2,y+2,x0+3,y+16),fill=c)
        if o: late.append(({"fa_jin":"fa_jin_200" if e else "fa_jin","gearshift":"gearshift_"+("low","mid","high","top")[f//8%4] if e else "gearshift"}.get(k,k),x0+5,y+1,16))
        else: g=(3,8,8); d.rectangle((x0+9,y+3,x0+16,y+9),fill=g); d.rectangle((x0+6,y+11,x0+19,y+16),fill=g)
        ex=dict(blackwhip="+ Overlay",gearshift="+ Overdrive").get(k) if e else None; sm=ex or (None if o else "Opens at %d%%"%v[3])
        text(im,x0+24,y+(2 if sm else 5),v[0],(WH if on else mix(v[2],WH,.45)) if o else DIM,o)
        if sm: text(im,x0+24,y+10,sm,GO if ex else (138,150,120))
    # lines of light, from every open holder to the part of the body it feeds
    bk="over" if over else sel if op else "none"; fig,A=bod(bk,f); figx,figy=110,20
    lns=[Image.new("RGBA",(W,H),(0,0,0,0)) for _ in(0,1)]   # the chosen line runs in front of the body, the quiet ones behind it
    for i,(k,v) in enumerate(Q.items()):
        if not(e or m>=v[3]): continue
        on=k==sel; l=ImageDraw.Draw(lns[on]); y=31+i*20; ax,ay=map(int,A[k]); x0=112 if on else 108; bx=126+(i%4)*3 if not on else 122; pts=[(x0,y),(bx,y)]; dy=ay-y; q=min(abs(dy),max(0,ax-bx-2)); pts+=[(bx+q,y+(q if dy>0 else -q)),(ax,ay)]; L=[]
        for a,b in zip(pts,pts[1:]):
            n=max(abs(b[0]-a[0]),abs(b[1]-a[1]),1); L+=[(round(a[0]+(b[0]-a[0])*j/n),round(a[1]+(b[1]-a[1])*j/n)) for j in range(n)]
        for j,p in enumerate(L):
            w=(j-f*7)%28; a=255 if on else 70
            if on: l.point((p[0],p[1]-1),v[2]+(110,)); l.point((p[0],p[1]+1),v[2]+(110,))
            l.point(p,(mix(v[2],WH,.85) if w<7 else v[2])+(a if not(w<5 and not on) else 190,))
        if on: l.rectangle((ax-2,ay-2,ax+2,ay+2),outline=v[2]+(255,)); l.point((ax,ay),(255,255,255,255))
    # what the chosen part gives
    X=252; panel(d,X,22,416,160,(11,29,26)); c=col if op else (110,124,120); d.rectangle((X+2,24,414,25),fill=c)
    if op:
        late.append(({"fa_jin":"fa_jin_200" if e else "fa_jin","gearshift":"gearshift_"+("low","mid","high","top")[f//8%4] if e else "gearshift"}.get(sel,sel),X+6,30,28)); text(im,X+40,33,name,WH); text(im,X+40,45,holder,mix(col,WH,.35)); y=63
        for k,u in uses: w=tw(k)+6; d.rectangle((X+6,y-1,X+6+w,y+9),fill=INK); d.rectangle((X+7,y,X+5+w,y+8),fill=(52,86,78)); text(im,X+10,y,k,WH); text(im,X+6+36,y,u,(216,230,224)) if tw(u)<=118 else [text(im,X+42,y+9*j,z,(216,230,224)) for j,z in enumerate(wrap(u,118))]; y+=12*1 if tw(u)<=118 else 20
        y+=2; d.rectangle((X+6,y,410,y),fill=ED); y+=4; now=list(NOW[e][sel])
        if sel=="smash": now[0]="Strength of a hit: %g"%round(3+.15*P,2)
        for z in now: text(im,X+6,y,z,WH); y+=10
        y=max(y+2,138)
        for j,z in enumerate(wrap(NEXT[e][sel],152)): text(im,X+6,y+10*j-(4 if len(wrap(NEXT[e][sel],152))>1 else 0),z,GO)
    else:
        text(im,X+8,33,name,(190,202,198)); text(im,X+8,45,holder,GR); text(im,X+8,68,"This power still sleeps.",(216,230,224)); text(im,X+8,84,"Opens at %d%% mastery"%need,GO); text(im,X+8,96,"You have %d%%"%m,WH); d.rectangle((X+8,112,410,118),fill=INK); d.rectangle((X+9,113,X+9+int(148*min(1,m/need)),117),fill=GO)
    # combos with the chosen part
    panel(d,X,163,416,196,(11,29,26)); cs=CO[sel] if op else []; rdy=lambda n: e or n in("Faux 100 Percent",) and 0
    if not cs: text(im,X+7,175,"No combos with this part" if op else "Combos show when it opens",DIM)
    for j,(n,_) in enumerate(cs): y=166+j*10; r=e; d.rectangle((X+7,y+1,X+12,y+6),fill=INK); d.rectangle((X+8,y+2,X+11,y+5),fill=OK if r else (54,70,66)); text(im,X+17,y,n,WH if r else GR); (lambda z: text(im,410-tw(z),y,z,OK if r else DIM))("ready" if r else {"Faux 100 Percent":"Fa Jin","Blackchain":"Fa Jin","Deku Overlay":"evolve","Jet Flight":"Fa Jin","Hidden Strike":"Smoke","Transmission":"Gear"}.get(n,"locked"))
    # passives
    panel(d,8,167,248,196,(11,29,26)); text(im,13,171,"Always",GR); al=(["Brace","Hold Together"]+(["Overlay"] if e else ["No theft"])); x=52
    for a in al: d.rectangle((x,173,x+3,176),fill=OK); text(im,x+7,171,a,WH); x+=tw(a)+15
    text(im,13,183,"Toggle",GR); x=52
    for a,t in(("Full Cowl",1),("Float",0),("Danger Sense",1)):
        d.rectangle((x,182,x+8,190),fill=INK); d.rectangle((x+1,183,x+7,189),fill=(36,66,60))
        if t: [d.point(p,OK) for p in((x+2,186),(x+3,187),(x+4,188),(x+5,186),(x+6,185),(x+4,187),(x+3,188),(x+5,187),(x+6,184))]
        text(im,x+12,183,a,WH if t else GR); x+=tw(a)+20
    # power bar
    text(im,10,209,"%d%%"%P,RD if over else WH,True,2); BX=62
    for i in range(20):
        x=BX+i*13; p=(i+1)*5; saf=p<=s["safe"]; on=p<=P; c=(OK if saf else mix((255,206,70),(255,60,46),(p-s["safe"])/max(1,100-s["safe"]))); d.rectangle((x,208,x+12,219),fill=INK); d.rectangle((x+1,209,x+11,218),fill=c if on else mix((14,30,28),c,.16)); 
        if on: d.rectangle((x+1,209,x+11,210),fill=mix(c,WH,.5))
    x=BX+s["safe"]//5*13; d.rectangle((x-1,206,x,221),fill=WH)
    hx=BX+P//5*13-6; d.rectangle((hx-3,205,hx+3,222),fill=INK); d.rectangle((hx-2,206,hx+2,221),fill=(236,240,238)); d.rectangle((hx,208,hx,219),fill=(120,130,128))
    if over: text(im,BX,225,"Over your limit: a Smash costs %g%% of your health"%round((P-s["safe"])*.2*.5,1),RD)
    else: text(im,BX,225,"Safe up to %d%%. It costs you no health."%s["safe"],GR)
    px=334; t=e; hot=s.get("hot")=="pass"; panel(d,px,207,416,232 if t else 232,(92,58,12) if t and hot else (58,38,10) if t else (12,22,21),GO if t else (34,50,47)); z="Pass On"; text(im,px+42-tw(z)//2,211 if not t else 216,z,WH if t else DIM); 
    if not t: text(im,px+42-tw("at 100%")//2,221,"at 100%",(138,150,120))
    # put it together, three times bigger
    b=im.resize((W*Z,H*Z),0); g=lns[0].resize((W*Z,H*Z),0); b.paste(g,(0,0),g); b.paste(fig,(figx*Z,figy*Z),fig if op or over else fig.split()[3].point(lambda v:v*3//5)); g=lns[1].resize((W*Z,H*Z),0); b.paste(g,(0,0),g)
    for n,x,y,sz in late: ic=icon(n,f,sz); b.paste(ic,(x*Z,y*Z))
    top=Image.new("RGBA",(W,H),(0,0,0,0)); d=ImageDraw.Draw(top)
    if s.get("tip"):
        L=s["tip"]; w=max(map(tw,L))+10; h=len(L)*10+7; x,y=min(s["mouse"][0]-w-4,W-w-4),s["mouse"][1]-h-4; panel(d,x,y,x+w,y+h,(20,12,34),(132,92,214)); [text(top,x+5,y+5+10*i,z,(255,205,84,255) if i==0 else (255,255,255,255),False) for i,z in enumerate(L)]
    mx,my=s["mouse"]; M=["1","11","121","1221","12221","122221","1222221","12222221","122221111","12211221","111 1221","1   1221","     11"]
    for j,rw in enumerate(M):
        for i,ch in enumerate(rw):
            if ch!=" " and 0<=mx+i<W and 0<=my+j<H: d.point((mx+i,my+j),(0,0,0,255) if ch=="1" else (255,255,255,255) if not s.get("down") else (255,226,140,255))
    g=top.resize((W*Z,H*Z),0); b.paste(g,(0,0),g); return b
def glide(K,t):
    for a,b in zip(K,K[1:]):
        if a[0]<=t<=b[0]: u=(t-a[0])/(b[0]-a[0]); u=u*u*(3-2*u); return [p+(q-p)*u for p,q in zip(a[1],b[1])]
    return K[-1][1]
def save(fr,n,ms): q=[x.quantize(255,method=0,kmeans=2,dither=0) for x in fr]; q[0].save(f"{OUT}/{n}.gif",save_all=True,append_images=q[1:],duration=ms,loop=0)
def tour(n,N,mouse,sel,pw,base,tips={}):   # sel: [(frame, part)]
    fr=[]
    for f in range(N):
        m=[int(v) for v in glide(mouse,f)]; k=[p for a,p in sel if a<=f][-1]; hot=None
        for i,q in enumerate(Q): 
            if 8<=m[0]<=108 and 22+i*20<=m[1]<40+i*20: hot=q
        if 334<=m[0]<=416 and 207<=m[1]<=232: hot="pass"
        p=int(round(glide(pw,f)[0]/5))*5; dn=any(a-1<=f<=a+1 for a,_ in sel[1:]) or any(a[1]!=b[1] and a[0]<=f<=b[0] for a,b in zip(pw,pw[1:])); fr.append(draw(dict(base,sel=k,power=p,mouse=m,hot=hot,down=dn,tip=tips.get(hot)),f))
    save(fr,n,100); return fr
def hud(n):           # in play: only the power, the charge, the gear and its clock
    fr=[]
    for part,a,b in(("fa_jin",0,90),("gearshift",0,72)):
        for f in range(a,b,2):
            t=f/b; g=Image.open(f"{SRC}/{part}/{f:03d}.png").convert("RGB").resize((1280,800),Image.LANCZOS); o=Image.new("RGBA",(320,200),(0,0,0,0)); d=ImageDraw.Draw(o); x,y=6,166
            panel(d,x,y,x+116,y+28,(11,29,26,215),(44,98,86,255)); P=45 if part=="fa_jin" else 100; c=Q[part][2]; d.rectangle((x+2,y+2,x+3,y+26),fill=c); text(o,x+28,y+4,"%d%%"%P,WH); nm=Q[part][0]; text(o,x+112-tw(nm),y+4,nm,mix(c,WH,.4))
            if part=="fa_jin":
                T=[.21,.34,.45,.54]; k=sum(t>=q for q in T) if t<.62 else 0; ic="fa_jin_%d"%(25*k) if k else "fa_jin"
                for i in range(4): xx=x+28+i*21; d.rectangle((xx,y+16,xx+19,y+22),fill=INK); d.rectangle((xx+1,y+17,xx+18,y+21),fill=mix((150,20,20),(255,170,150),i/3) if i<k else (30,48,45))
            else:
                k=sum(t>=q for q in(.15,.27,.39,.51)) if t<.8 else 0; k=max(k,1); ic="gearshift_"+("low","mid","high","top")[k-1]; s=120-int(t*4.3); text(o,x+28,y+15,("LOW","MID","HIGH","TOP")[k-1],[(200,220,255),(255,160,60),(110,232,120),(196,130,255)][k-1]); z="%d:%02d"%(s//60,s%60); text(o,x+112-tw(z),y+15,z,WH)
            z=o.resize((1280,800),0); g.paste(z,(0,0),z); q=ST.get(ic) or ST.setdefault(ic,Image.open(f"{ICO}/{ic}_strip.png").convert("RGB")); g.paste(q.crop((0,f%16*32,32,f%16*32+32)).resize((80,80),Image.BOX if 0 else 0),((x+6)*4-1,(y+4)*4)); fr.append(g.resize((960,600),Image.LANCZOS))
    save(fr,n,110); return fr
if __name__=="__main__":
    A=tour("10_screen",130,[(0,(150,120)),(18,(60,92)),(40,(60,92)),(50,(60,132)),(72,(60,132)),(80,(60,30)),(88,(60,30)),(94,(107,212)),(108,(316,212)),(122,(316,212)),(129,(150,120))],[(0,"blackwhip"),(20,"danger_sense"),(52,"fa_jin"),(82,"smash")],[(0,(20,)),(94,(20,)),(108,(100,)),(125,(100,)),(129,(20,))],dict(evo=0,mast=45,safe=20))
    E=tour("10_screen_evolved",120,[(0,(180,130)),(14,(60,150)),(34,(60,150)),(42,(60,130)),(60,(60,130)),(68,(60,52)),(86,(60,52)),(96,(400,218)),(114,(400,218)),(119,(180,130))],[(0,"smokescreen"),(16,"gearshift"),(44,"fa_jin"),(70,"blackwhip")],[(0,(100,)),(119,(100,))],dict(evo=1,mast=100,safe=100),{"pass":["Give One For All to a friend","You lose it and keep Last Embers.","Both of you must say yes."]})
    U=hud("10_small_display")
    for n,x in(("a1",A[10]),("a2",A[60]),("a3",A[115]),("e1",E[28]),("e2",E[105]),("u1",U[17]),("u2",U[36+20])): x.save(f"{SRC}/{n}.png")
