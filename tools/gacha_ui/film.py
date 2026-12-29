# The new Gacha menu, moving. python3 film.py still <outdir> | python3 film.py film <out.mp4>. Z = pixels per GUI pixel (Z=4: 1920 x 1080).
from kit import *
import sys,subprocess
from multiprocessing import Pool
DEC=dict(unique="SR",ultimate="EX"); LIT=dict(unique=(60,140,255),ultimate=(200,170,255)); GX,GY=240,107
STARS=[(random.Random(i*7).random(),random.Random(i*7+1).random(),random.Random(i*7+2).random()) for i in range(170)]
def sky(th,t,rot=True):
    f=Frame(skybg(th))
    for i,(x,y,z) in enumerate(STARS):
        k=.35+.65*(.5+.5*math.sin(t*(1+z*2.4)+i)); X=(x*W-t*(1+z*3))%W; f.add(spark(1+3.2*z**3+(2.6 if i%17==0 else 0),(255,232,180) if i%17==0 else (205,220,255)),X,y*H,k)
    return f
def turned(im,a,scale=1.0,h=None):
    q=im.rotate(a,Image.BICUBIC)
    return q if scale==1 else q.resize((max(1,round(q.width*scale)),)*2,Image.BICUBIC)
def raysat(f,cs,x,y,t,k=1.0): r=rays(cs); q=r.rotate(t*5%360,Image.BILINEAR).resize((r.width*2,r.height*2),Image.BILINEAR); f.add(q,x,y,k)
def gate(f,th,t,x=GX,y=GY,s=150,open_=0.0,spin=0.0,core=0.0,k=1.0):
    r=DEC[th]; disc,L,R,star=gate_parts(r,s); lit=LIT[th]; f.add(orb(s*.78,lit),x,y,(.55+.12*math.sin(t*1.7))*k); f.put(disc,x,y,k,mid=True)
    if open_>0: f.add(orb(s*.42*(.5+open_),(255,250,235),1.1),x,y,open_)
    o=open_*s*.30; f.put(L,x-o,y,k,mid=True); f.put(R,x+o,y,k,mid=True)
    for i in range(12):         # beads on their orbit
        a=i*math.tau/12+t*.16; bx,by=x+s*.487*math.cos(a),y+s*.487*math.sin(a); f.add(orb(3.2 if i%3==0 else 2.1,(255,214,130),1.6),bx,by,k)
    pul=1+.018*math.sin(t*2.1)
    if core<1: f.put(turned(star,spin,pul*(1-.6*core)),x,y,k,mid=True)
    f.add(orb(s*.17,(235,250,255)),x,y,(.55+.25*math.sin(t*2.1))*k+core); g=(t*.55)%1; f.add(orb(s*.05,(255,255,255),1.3),x,y-s*.40+g*s*.8,math.sin(g*math.pi)*.55*k)      # a glint that runs down the long ray
    if core>0: f.add(spark(s*.9*core,(255,255,255)),x,y,1); f.add(orb(s*.5*core,(255,245,225),1.2),x,y,1)
def shell(f,th,tab,k=1.0):
    r=DEC[th]; c=corner(r,58); rim=box(W-8,H-8,th,"panel"); 
    for im,x,y in ((c,0,0),(c.transpose(0),W-58,0),(c.transpose(1),0,H-58),(c.transpose(0).transpose(1),W-58,H-58)): f.put(im,x-(1-k)*30*(1 if x==0 else -1),y,k)
    x=240-88
    for n in ("The Gate","Followers","Prizes"): plaque(f,th,x,17-(1-k)*20,82,17,n,hot=n==tab,sz=6.4,gems=False); x+=88
def plaque(f,th,cx,cy,w,h,t,sub=None,hot=False,sz=8.2,press=0.0,shine=None,gems=True,subsz=5.4):
    if hot: f.add(glowbox(w,h,h*.47,LIT[th],7,.62),cx,cy,1-.4*press)
    f.put(box(w,h,th,"plaque",hot),cx,cy+press,mid=True); th_=sz*.72+(subsz*.72+4.2 if sub else 0); y=cy+press-th_/2; f.text(cx,y,t,sz,"gold",mid=True,wt=800,room=w-h*.55-3)
    if shine is not None and 0<shine<1: f.shine(cx,y,t,sz,shine,800)
    if sub: f.text(cx,y+sz*.72+4.2,sub,subsz,"pearl",mid=True,room=w-h*.7)
    if gems: [f.put(gem(DEC[th],10),cx+q*(w/2-.4),cy+press,mid=True) for q in (-1,1)]
def panel(f,th,x,y,w,h,title=None,k=1.0):
    f.put(box(w,h,th),x-1,y-1,k)
    for cx,cy in ((x+3.2,y+3.2),(x+w-3.2,y+3.2),(x+3.2,y+h-3.2),(x+w-3.2,y+h-3.2)): f.put(gem(DEC[th],9.6),cx,cy,k,mid=True)
    if title: plaque(f,th,x+w/2,y+1,min(w-18,90),15,title,sz=6.2,gems=False)
@lru_cache(None)
def barart(w,h,c,k):
    d,x,y=shape(w,h,h*.45,.6); v=ramp([(4,5,20),(16,18,44)],np.clip(y/h,0,1)); on=(x<w*k)[...,None]; b=(1.2-np.abs(y/h-.32)*1.25)[...,None]*np.array(c)+np.clip(1-np.abs(x-w*k)/2.2,0,1)[...,None]*110; v=np.where(on,b,v); r=aa(np.abs(d+.25)-.32)[...,None]; v=v*(1-r)+np.array([226,172,84])*r; return Image.fromarray(np.dstack([v.clip(0,255),aa(d-.1)*255]).astype(np.uint8),"RGBA")
def bar(f,x,y,w,h,k,c): f.put(barart(w,h,c,round(k*w)/w),x-.6,y-.6); f.add(orb(3.4,c),x+w*k,y+h/2,.8)
DATA=dict(unique=dict(rows=[("SSR",18,30)],left=(23,30),den=4,wide=False,ten="9,200 magicule"),ultimate=dict(rows=[("SSSR",5,9),("UR",11,25),("SUR",38,55),("EX",52,135)],left=(163,200),den=6,wide=True,ten="for the price of 3"))
def gatepage(th,t,k=1.0,hover=0,press=0.0,ui=1.0,**g):
    f=sky(th,t); D=DATA[th]
    if th=="ultimate": raysat(f,tuple(PRISM),GX,GY,t,.95)
    gate(f,th,t,s=150*(.86+.14*ease(k*1.3)),**g)
    if ui<=0: return f
    e=ease(k*1.4-.2); n=len(D["rows"])
    x0=16-(1-e)*130; hh=17+n*24; y0=60; panel(f,th,x0,y0,104,hh,"Guaranteed"); y=y0+17
    for r,now,mx in D["rows"]: f.put(gem(r,17),x0+15,y+7.6,mid=True); f.add(orb(8,COL[r]),x0+15,y+7.6,.28+.12*math.sin(t*2+y)); f.text(x0+27,y+1,r,7,COL[r],wt=800); f.text(x0+95,y+1.6,f"in {mx-now}",6.2,right=True); bar(f,x0+27,y+10,68,4,now/mx*ease(k*1.6-.5),COL[r]); y+=24
    x0=360+(1-e)*130; panel(f,th,x0,y0,104,106,"Your luck"); y=y0+18
    for a,b,q,c in (("Rolls",f"{D['left'][0]} / {D['left'][1]}",D["left"][0]/D["left"][1],(255,200,90)),("Magicule","18,400",.74,(90,190,255))): f.text(x0+10,y,a,6.2,"dim"); f.text(x0+94,y,b,6.2,right=True); bar(f,x0+10,y+8.4,84,4,q*ease(k*1.6-.5),c); y+=21
    f.text(x0+10,y,"Fate Shards",6.2,"dim"); f.text(x0+94,y,"135",7,(255,150,225),right=True,wt=800); y+=14
    f.text(x0+10,y,"Open Density",6.2); f.text(x0+10,y+9,"3x the price",5.4,"dim"); sx=x0+72; f.put(barart(22,9,(70,200,150) if D["wide"] else (30,34,80),1 if D["wide"] else 0),sx-.6,y+5-.6); f.put(gem("SSSR",12),sx+(18 if D["wide"] else 4),y+9.5,mid=True)
    f.put(arc(91,31,149),GX,GY,e*.8,mid=True)
    for q in (31,149): f.add(orb(3.4,(255,214,130),1.5),GX+91*math.cos(math.radians(q)),GY+91*math.sin(math.radians(q)),e)
    for i,r in enumerate(("R","SR","SSR","SSSR","UR","EX")):          # six crystals on the gate's own circle, three on each side of its middle
        a=math.radians(90+(2.5-i)*19); gx,gy=GX+91*math.cos(a),GY+91*math.sin(a); on=i<D["den"] and k*1.8>.7+i*.13; q=r if th=="ultimate" else "SR"
        f.add(orb(12,COL[q]),gx,gy,(.75+.25*math.sin(t*2.4-i*.7)) if on else 0); f.put(gem(q,19,on),gx,gy,mid=True)
        fl=1-abs((k*1.8-.7-i*.13)*6-.5); f.add(spark(15,(255,255,255)),gx,gy,fl if D["den"]>i else 0)
    f.text(GX,GY+107,f"Mana density {D['den']} of 6",6.6,"pearl",mid=True,a=e)
    dy=(1-e)*60; s=(t*.38)%1.6; plaque(f,th,GX-55,240+dy,100,29,"Roll x1","920 magicule",hot=hover==1); plaque(f,th,GX+55,240+dy,100,29,"Roll x10",D["ten"],hot=hover==10,press=press,shine=s)
    shell(f,th,"The Gate",e)
    if ui<1: g2=sky(th,t); 
    return f
def cursor(f,x,y,click=0):
    s=px(11); o=Image.new("RGBA",(s*4,s*4)); d=ImageDraw.Draw(o); d.polygon([(v*s*.23,w*s*.23) for v,w in ((1,1),(1,13),(4,10.3),(6.2,15),(8.4,14),(6.2,9.4),(10,9))],fill=(255,255,255,255),outline=(20,14,40,255),width=5); f.put(o.resize((s,s),Image.LANCZOS),x,y)
    if click>0: f.add(orb(16*click+3,(255,240,200),1.4),x+1,y+1,1-click)
# ---------------------------------------------------------------- the wish: a falling star tells the best win by its colour, then the gate opens for each one
LADDER=["SR","SSR","SSSR","UR","SUR","EX"]
def tail(f,x,y,l,c,ang,wd=1.0,k=1.0):
    dx,dy=math.cos(ang),math.sin(ang); n=int(l/3)
    for i in range(n): q=1-i/n; f.add(orb(max(1.2,(9*q**1.5+1)*wd),lerp(c,(255,255,255),q**6*.8),1.7),x+dx*i*3,y+dy*i*3,q**1.4*.5*k)
    f.add(orb(24*wd,c),x,y,.9*k); f.add(spark(20*wd,(255,255,255)),x,y,k); f.add(orb(7*wd,(255,255,255),1.2),x,y,k)
@lru_cache(None)
def clouds(seed): 
    v=cloudmap(PW*2//4,PH//8,seed,(9,21,40)); h=v.shape[0]; v=np.clip((v-.35)/.65,0,1)*np.clip(np.linspace(-.2,1.5,h),0,1)[:,None]; q=Image.fromarray((v*255).astype(np.uint8)).resize((PW*2,PH//2),Image.BICUBIC); return Image.merge("RGB",[q.point(lambda p,c=c:int(p*c)) for c in (.34,.40,.78)])
def fall(t,T,best):       # t of T: the star crosses the night
    k=t/T; f=Frame(skybg("night",7)); B=LADDER.index(best); st=min(B,int(k*(B+1)/.80)); c=COL[LADDER[st]]; since=(k-st*.80/(B+1))*T
    for i,(x,y,z) in enumerate(STARS+[(b,a,c_) for a,b,c_ in STARS]):
        sp=30+150*z; X=(x*W+t*sp)%(W+20)-10; Y=(y*H-t*sp*.62)%(H+20)-10; l=3+z*9
        f.add(streak(round(4+z*22),round(.35+.65*z,1)),X,Y)
    for i,v in enumerate((5,9)): cl=clouds(v); f.add(cl,(W-(t*(50+40*i))%W),H-34+18*i-t*3,.8,mid=True)
    R=random.Random(4)
    for i in range(9):    # the other nine, small, each in its own colour
        d=i*.07*T+.1; q=(t-d)/(T*.62); r=RES[i][0]
        if 0<q<1.15: sx=R.uniform(150,520); tail(f,sx-q*330,R.uniform(-60,60)+q*230,34,COL[r],-math.pi*.19,.34,.8)
        else: R.uniform(0,1); R.uniform(0,1)
    m=k**.85; x=W*.99-m*W*.52; y=8+m*H*.50; near=smooth((k-.72)/.28); wob=math.sin(t*22)*.6; f.add(orb(60+240*near,c,1.3),x,y,.25+.75*near); tail(f,x,y+wob,150,c,-math.pi*.19,1.1+.5*max(0,1-since*3)+2.2*near)
    if st>0 and since<.45: q=since/.45; f.add(orb(20+120*q,c,.9),x,y,(1-q)*.8); [f.add(spark(6*(1-q)+2,lerp(c,(255,255,255),.5)),x+math.cos(a)*q*60,y+math.sin(a)*q*60,1-q) for a in [j*math.tau/12 for j in range(12)]]
    R=random.Random(9)
    for i in range(46): a=R.random(); q=(t*1.6+a)%1; f.add(spark(1.5+2*R.random(),lerp(c,(255,255,255),.4)),x+q*130+R.uniform(-9,9),y-q*88+R.uniform(-9,9)+q*q*20,(1-q)*.9)
    f.fade((255,255,255),smooth((k-.93)/.07)); return f
def reveal(t,r,n,name,role,got):      # one win: the crescents part, the card comes out of the light and turns, then its name and rarity
    c=COL[r]; f=sky("ultimate",t+3); f.fade((10,6,26),.62); cs=tuple([lerp(c,(255,255,255),.15),lerp(c,(120,80,255),.35),c,(255,225,160)]); big=RAR.index(r)>=6; e=ease((t-.05)/.7); land=ease((t-1.5)/.55); x=GX-96*land; y=134
    raysat(f,cs,x,y,t*2.4,(1.5 if big else .9)*ease(t/.5)); f.add(orb(150,c),x,y,.75)
    _,L,R,_=gate_parts("EX" if big else "SR",250); o=78*e+22*land; f.put(L,x-o+30,y,.95-.35*land,mid=True); f.put(R,x+o-30,y,.95-.83*land,mid=True)
    turn=1.25; h=30+(206-30)*ease(t/turn); a=(1-ease(t/turn))*math.pi*5; face=math.cos(a)>0 and t>turn*.55; w=abs(math.cos(a)); q=card(n if face else "card_back"+BACK[r],206); hh=px(h); ww=max(2,round(hh*5/7*w)); f.add(glowbox(206*5/7,206,0,c,9,.9),x,y,ease((t-turn*.7)*3)*(.8+.2*math.sin(t*4))) if t>turn*.7 else None
    f.put(q if (ww,hh)==q.size else q.resize((ww,hh),Image.LANCZOS),x,y,mid=True)
    b=(t-turn*.8)/.8
    if 0<b<1:
        f.add(orb(60+190*b,lerp(c,(255,255,255),.4),.8),x,y,(1-b)**1.5*1.1); R=random.Random(3)
        for i in range(70 if big else 36): an=R.uniform(0,math.tau); d=ease(b)*R.uniform(60,230); f.add(spark(R.uniform(2,8)*(1-b*.6),lerp(c,(255,250,220),R.random())),x+math.cos(an)*d,y+math.sin(an)*d*.8+b*b*18,1-b)
    if land>0:            # the name on the right
        X=344; sl=(1-land)*50; u=ease((t-1.75)/.4)
        for i,ch in enumerate(r):
            q=(t-1.95-i*.17)/.22
            if q>0: cx=X-(len(r)-1)*17+i*34; s=1+1.6*(1-ease(q)); f.text(cx,62,ch,42,PRISMSTY if r=="EX" else c,mid=True,wt=900,a=ease(q*1.5),scale=s); hit=(t-1.95-i*.17-.16)/.4; f.add(orb(14+44*hit,c,.9),cx,78,(1-hit)*.8 if 0<hit<1 else 0); f.add(spark(34*(1-hit)+2,(255,255,255)),cx,78,1-hit if 0<hit<1 else 0)
        f.put(box(212,44,"ultimate","plaque"),X+sl,134,u,mid=True); f.text(X+sl,127.5,name,17,"gold",mid=True,wt=900,a=u,room=160); sh=(t-2.3)/.9; f.shine(X,127.5,name,fit(name,17,160,900),sh,900) if 0<sh<1 else None
        [f.put(gem(r,17),X+sl+q*105.6,134,u,mid=True) for q in (-1,1)]
        f.text(X,168,role,8.4,"pearl",mid=True,a=ease((t-2.0)/.4)); u=ease((t-2.45)/.3); f.text(X,186,got,9.5,(130,255,170) if got.startswith("New") else (255,214,110),mid=True,wt=800,a=u,scale=1+.5*(1-u))
        f.text(462,254,"Click: next     Hold: skip",5.2,"dim",right=True,a=.8*u)
    R=random.Random(8)
    for i in range(26): p=(t*.22+R.random())%1; f.add(spark(1.5+3*R.random(),lerp(c,(255,240,200),.5)),R.random()*W,H-p*H,math.sin(p*math.pi)*.8)
    f.fade((255,255,255),1-ease(t/.35)); return f
PRISMSTY=(200,255,230)
def fit(t,sz,room,wt):
    while text(t,sz,"gold",wt)[1][3]>room: sz*=.96
    return sz
RES=[("SR","moonblade_dancer","Moonblade Dancer","+1 star"),("SSR","aurora_maid","Aurora Maid","New"),("SR","hearthguard","Hearthguard Squire","+1 star"),("SSSR","shadow_ronin","Shadow Ronin","New"),("SSR","frostweaver","Frostweaver","+1 star"),("SR","dusk_acolyte","Dusk Acolyte","+1 star"),("SSR","cinder_sage","Cinder Sage","+1 star"),("SSR","ravenshot","Ravenshot","New"),("UR","celestial_lancer","Celestial Lancer","New"),("SUR","eclipse_queen","Eclipse Queen","New")]
def summary(t):
    f=sky("ultimate",t+6); raysat(f,tuple(PRISM),GX,132,t,.6); f.fade((8,5,24),.42); shell_c(f); u=ease(t/.5); f.text(GX,13-(1-u)*20,"The gate has answered",13,"gold",mid=True,wt=900); s=(t*.6-.3); f.shine(GX,13,"The gate has answered",13,s,900) if 0<s<1 else None
    for i,(r,n,nm,g) in enumerate(RES):
        q=(t-.15-i*.07)/.5
        if q<=0: continue
        e=pop(q); h=80; w=h*5/7; tx=GX+(i%5-2)*80; ty=77+i//5*102; x=GX+(tx-GX)*e; y=150+(ty-150)*e; f.add(glowbox(w,h,0,COL[r],4,.9),x,y,(.75+.25*math.sin(t*3-i))*min(1,q)); f.put(card(n,h),x,y,mid=True)
        a=ease((q-1)*2); f.text(x,ty+h/2+4,nm,5.4,COL[r],mid=True,a=a,room=76,wt=800); f.text(x,ty+h/2+11.4,g,5.2,(130,255,170) if g=="New" else (255,220,130),mid=True,a=a)
        hit=(q-1)*1.6; f.add(spark(40*(1-hit),lerp(COL[r],(255,255,255),.5)),x+w/2-3,y-h/2+3,1-hit if 0<hit<1 and RAR.index(r)>=5 else 0)
    plaque(f,"ultimate",GX-50,252,84,17,"Roll again",hot=True,sz=6.6,gems=False); plaque(f,"ultimate",GX+50,252,84,17,"Done",sz=6.6,gems=False); return f
def shell_c(f,r="EX"):
    c=corner(r,46); [f.put(im,x,y) for im,x,y in ((c,0,0),(c.transpose(0),W-46,0),(c.transpose(1),0,H-46),(c.transpose(0).transpose(1),W-46,H-46))]
OWN=[("SSR","aurora_maid","Aurora Maid",3,"sel"),("SSR","cinder_sage","Cinder Sage",1,""),("SSR","gale_lancer","Gale Lancer",2,"Out now"),("SSR","ravenshot","Ravenshot",1,""),("SSR","granite_warden","Granite Warden",1,"Back in 4:12"),("SSR","tempest_dancer","Tempest Dancer",1,""),("SSR",None,"",0,""),("SSSR","shadow_ronin","Shadow Ronin",1,""),("SSSR","void_fletcher","Void Fletcher",2,""),("SSSR","phoenix_vestal","Phoenix Vestal",1,"Out now")]
@lru_cache(None)
def starart(r,on):
    n=px(2*r)*4; o=Image.new("RGBA",(n,n)); d=ImageDraw.Draw(o); P=lambda q:[(n/2+math.sin(k*math.pi/5)*q*n/2*(1 if k%2==0 else .46),n/2-math.cos(k*math.pi/5)*q*n/2*(1 if k%2==0 else .46)) for k in range(10)]; d.polygon(P(1),fill=(96,56,10,255) if on else (34,36,66,255)); d.polygon(P(.76),fill=(255,214,84,255) if on else (76,82,124,255)); return o.resize((px(2*r),)*2,Image.LANCZOS)
def stars(f,cx,y,n,r=3,t=0):
    for i in range(5): f.put(starart(r,i<n),cx+(i-2)*r*2.1,y+r,mid=True); f.add(orb(r*1.6,(255,200,90)),cx+(i-2)*r*2.1,y+r,(.35+.3*math.sin(t*4-i*.9)) if i<n else 0)
def followers(t,k=1.0):
    th="unique"; f=sky(th,t+2); e=ease(k*1.5); dx=-(1-e)*160; panel(f,th,16+dx,36,146,218); f.add(glowbox(94,131.6,0,COL["SSR"],6,.8),89+dx,110,.75+.25*math.sin(t*2)); f.put(card("aurora_maid",131.6),89+dx,110,mid=True); stars(f,89+dx,179,3,3.8,t); f.text(89+dx,191,"Aurora Maid",9,"gold",mid=True,wt=900); f.text(89+dx,202.5,"SSR healer  -  Level 500",5.4,"pearl",mid=True)
    plaque(f,th,57+dx,219,62,16,"Summon",hot=True,sz=6.4,gems=False); plaque(f,th,122+dx,219,62,16,"Abilities",sz=6.4,gems=False)
    for i,n in enumerate(("Follow","Guard","Assist","Stay")): plaque(f,th,40.5+i*32.4+dx,238,31.6,13,n,hot=i==0,sz=5,gems=False)
    x=192.5
    for i,(r,a) in enumerate((("All","19/47"),("SR","9/9"),("SSR","6/10"),("SSSR","3/9"),("UR","1/9"),("SUR","0/10"))): y=46-(1-ease(k*1.6-i*.08))*30; f.put(box(46,20,th,"plaque",i==0),x,y,mid=True); f.text(x,y-6.4,r,6.4,COL.get(r,"gold"),mid=True,wt=800); f.text(x,y+1.8,a,5,"pearl",mid=True); x+=49.4
    panel(f,th,170,60,294,194,k=e)
    for i,(r,n,nm,st,s) in enumerate(OWN):
        q=ease(k*2-.4-i*.07)
        if q<=0: continue
        h=62; w=h*5/7; x=203+i%5*57; y=102+i//5*94+(1-q)*16; up=2.2*math.sin(t*2.2) if s=="sel" else 0
        f.add(glowbox(w,h,0,COL[r] if s!="sel" else (255,232,170),4,.8 if s=="sel" else .4),x,y,q); f.put(card(n or "card_back"+BACK[r],h),x,y,q,mid=True)
        if not n: f.text(x,y+h/2+5,"Not won",5,"dim",mid=True,a=q); continue
        if q<.5: continue
        stars(f,x,y+h/2+2.4,st,2.5,t); f.text(x,y+h/2+10.4,nm,5,COL[r],mid=True,wt=800,room=54,a=q)
        if s and s!="sel": f.text(x,y+h/2+17.4,s,4.8,(120,255,170) if s[0]=="O" else (255,190,120),mid=True)
    f.put(barart(3,180,(255,210,120),1),459-1.5,67,.0); shell(f,th,"Followers",e); return f
PRZ="hunter_exam_goggles knight_of_the_shadow_ring arcane_tricksters_glove kelpies_bridle dragon_satchel tomb_wardens_greaves mantle_of_selflessness fairy_glitter_gauntlets ironbreaker_leggings armor_of_the_lionheart sorrows_edge hunter_guild_utility_belt greed_island_original_binder cloak_of_the_depths adventurers_mana_flask_belt beastkin_hunters_boots adventurers_handaxe aegis_of_the_abyss magebane_longsword marids_valor bag_of_realistic_capacity healers_last_breath_locket soul_searchers joyboys_straw_hat survey_corps_signal_flare_charm soul_shatter_blade elf_village_herb_pouch arcanists_circlet amulet_of_the_sea_of_stars cursed_spirit_sash beast_clan_whistle aquas_party_trick_fan primordial_hearth_blade ilmare_gin_the_starlight_silver bewitching_lyre aincrad_teleport_crystal_chip abyssal_curse_mantle".split()
@lru_cache(None)
def itemart(n): a=Image.open(T+"item/"+n+".png").convert("RGBA"); return a.resize((px(17),)*2,Image.NEAREST if a.width<=px(17) else Image.LANCZOS)
def prizes(t):
    th="unique"; f=sky(th,t+4); panel(f,th,16,36,104,180); 
    for i,n in enumerate(("All","Relics","Minecraft","Tensura","Mod items","Passive cores","Hero weapons","Beast Wills")): plaque(f,th,68,54+i*20.6,88,17,n,hot=i==1,sz=5.8,gems=False)
    panel(f,th,126,36,338,180)
    for i in range(12*6):
        x=149+i%12*26.6; y=57+i//12*27.4; f.put(box(23,23,th,"slot"),x,y,mid=True); f.put(itemart(PRZ[i%len(PRZ)]),x,y,mid=True)
    panel(f,th,16,222,448,34); f.text(28,230,"Your odds",7.4,"gold",wt=900); f.text(28,241,"at full density",5.2,"dim"); x=104; O=[(1,"E",8),(1,"N",17),(1,"R",25),(1,"SR",40),(1,"SSR",10)]
    for _,r,o in O: w=o/100*346; f.put(barart(w-1.5,11,tuple(int(v*.8) for v in COL[r]),1),x-.6,229-.6); f.text(x+w/2,232,r,6,"pearl",mid=True,wt=800); f.text(x+w/2,243.6,f"{o}%",5.6,COL[r],mid=True); x+=w
    shell(f,th,"Prizes"); return f
SEQ=[("a",4.2),("b",3.6),("spin",1.15),("fall",3.3),("r1",4.3),("r2",3.6),("sum",4.0),("fol",3.8)]; FPS=30
def at(T):
    for n,d in SEQ:
        if T<d: break
        T-=d
    if n=="a": f=gatepage("unique",T+1,T/1.5)
    elif n=="b": f=gatepage("ultimate",T+5,T/1.3,hover=10 if T>1.9 else 0,press=1.6 if 3.0<T<3.25 else 0); m=smooth((T-1.1)/.9); cursor(f,430-m*122,262-m*20+math.sin(T*3)*.5,(T-3.05)/.45 if 3.05<T<3.5 else 0)
    elif n=="spin": k=T/1.15; f=gatepage("ultimate",T+8.6,2,open_=smooth(k)*.6,spin=-900*k*k,core=smooth((k-.35)/.65)); g=sky("ultimate",T+8.6); raysat(g,tuple(PRISM),GX,GY,T+8.6,1+k); gate(g,"ultimate",T+8.6,s=150*(1+.5*k*k),open_=smooth(k)*.6,spin=-900*k*k,core=smooth((k-.35)/.65)); f.im=Image.blend(f.im,g.im,smooth(k*2.4)); f.fade((255,255,255),smooth((k-.8)/.2))
    elif n=="fall": f=fall(T,3.3,"SUR"); f.fade((255,255,255),1-ease(T/.3))
    elif n=="r1": f=reveal(T,"UR","celestial_lancer","Celestial Lancer","Warrior","New follower!")
    elif n=="r2": f=reveal(T*1.12,"SUR","eclipse_queen","Eclipse Queen","Mage","New follower!")
    elif n=="sum": f=summary(T)
    else: f=followers(T,T/1.5)
    if n in ("b","fol","sum"): f.fade((0,0,0),1-ease(T/.35))
    return f.im
def job(i): return at(i/FPS).resize((1280,720),Image.LANCZOS).tobytes()
if __name__=="__main__":
    if sys.argv[1]=="still":
        O=sys.argv[2]; os.makedirs(O,exist_ok=True); todo=dict(gate=lambda:gatepage("unique",2.6,2),ultimate=lambda:gatepage("ultimate",2.6,2,hover=10),fall=lambda:fall(2.5,3.3,"SUR"),reveal=lambda:reveal(3.4,"SUR","eclipse_queen","Eclipse Queen","Mage","New follower!"),summary=lambda:summary(2.2),followers=lambda:followers(2,2),prizes=lambda:prizes(2))
        for i,n in enumerate(todo):
            if len(sys.argv)<4 or n in sys.argv[3:]: todo[n]().im.save(f"{O}/{i+1}_{n}.png"); print(n)
    else:
        N=int(sum(d for _,d in SEQ)*FPS); p=subprocess.Popen(["ffmpeg","-y","-loglevel","error","-f","rawvideo","-pix_fmt","rgb24","-s","1280x720","-r",str(FPS),"-i","-","-c:v","libx264","-preset","slow","-crf","19","-pix_fmt","yuv420p","-movflags","+faststart",sys.argv[2]],stdin=subprocess.PIPE)
        with Pool(4) as pool:
            for b in pool.imap(job,range(N),chunksize=6): p.stdin.write(b)
        p.stdin.close(); print(p.wait(),N)
