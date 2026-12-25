# Mock-ups of the new Gacha menu in GUI pixels (480 x 270) shown at 4x, made from the mod's own card art. Text and boxes claim their room: an overlap or a box that leaves its panel fails the run.
# Run: python3 mockup.py <outdir>
import sys,os,math,random
from collections import deque
from PIL import Image,ImageDraw,ImageFilter,ImageChops,ImageEnhance
HERE=os.path.dirname(os.path.abspath(__file__)); T=HERE+"/../../src/main/resources/assets/anime_multiverse/textures/"; A=T+"gui/gacha/"; OUT=sys.argv[1]; os.makedirs(OUT,exist_ok=True); Z=4; W,H=480,270
RAR=["E","N","R","SR","SSR","SSSR","UR","SUR","EX"]; COL=dict(E=(120,120,130),N=(190,190,200),R=(110,215,120),SR=(90,170,255),SSR=(186,124,255),SSSR=(255,176,60),UR=(255,92,72),SUR=(255,96,190),EX=(190,255,225))
BACK=dict(E="",N="",R="_r",SR="",SSR="_ssr",SSSR="_sssr",UR="_ur",SUR="_sur",EX="_ex"); GOLD=(255,214,124); WHITE=(246,244,255); DIM=(150,156,196)
def back(r): return Image.open(A+f"card_back{BACK[r]}.png").convert("RGBA").crop((0,0,640,896))
def face(n): return Image.open(A+n+".png").convert("RGBA").crop((0,0,640,896))
# --- a 5 x 7 pixel font, close to the game's letters (the game draws its own font in the real screen)
G5="""A0E11111F111111 B1E11111E11111E C0E11101010110E D1E11111111111E E1F10101E10101F F1F10101E101010 G0E11101711110F H1111111F111111 I0E04040404040E J0702020202120C K11121418141211 L1010101010101F M111B1515111111 N11111915131111 O0E11111111110E P1E11111E101010 Q0E11111115120D R1E11111E141211 S0F10100E01011E T1F040404040404 U1111111111110E V11111111110A04 W1111111515150A X11110A040A1111 Y1111110A040404 Z1F01020408101F
a00000E010F110F b10101619111 11E c00000E1010110E d01010D1311110F e00000E111F100E f0609081C080808 g000F11110F010E h10101619111111 i04000C0404040E j0200060202120C k10101214181412 l0C04040404040E m00001A15151111 n00001619111111 o00000E1111110E p00001E111E1010 q00000D130F0101 r00001619101010 s00000E100E011E t08081C0808090 6 u0000111111130D v00001111110A04 w0000111115150A x0000110A040A11 y000011110F010E z00001F0204081F
00E11131519110E 1040C040404040E 20E11010204081F 31F02040201110E 402060A121F0202 51F101E0101110E 60608101E11110E 71F010204080808 80E11110E11110E 90E11110F01020C
.00000000000C0C ,000000000C0408 :000C0C000C0C00 /00010204081000 +0004041F040400 -0000001F000000 %18190204081303 '0C040800000000 !04040404000004 ?0E110102040004 (02040808080402 )08040202020408 x00001 10A040A11 *04040A1F0E1B11"""
FN={}
for tok in G5.replace("111 11E","11111E").replace("090 6","0906").replace("x00001 10A040A11","").split():
    k,h=tok[0],tok[1:]; assert len(h)==14,tok
    rows=[int(h[i:i+2],16) for i in range(0,14,2)]; used=[b for b in range(5) if any(r>>(4-b)&1 for r in rows)]; FN[k]=([[r>>(4-b)&1 for b in range(used[0],used[-1]+1)] for r in rows])
def tw(t,s=1): return sum((4 if c==" " else len(FN[c][0])+1) for c in t)*s-s
class S:
    def __init__(s,theme,seed=3):
        s.th=theme; s.im=sky(theme,seed); s.d=ImageDraw.Draw(s.im); s.box=[]
    def claim(s,x,y,w,h,n,panel=None):
        p=panel or (0,0,W,H); assert x>=p[0]-.01 and y>=p[1]-.01 and x+w<=p[0]+p[2]+.01 and y+h<=p[1]+p[3]+.01,f"'{n}' {(x,y,w,h)} leaves {p}"
        for o,m in s.box: assert x+w<=o[0]+.01 or o[0]+o[2]<=x+.01 or y+h<=o[1]+.01 or o[1]+o[3]<=y+.01,f"'{n}' overlaps '{m}'"
        s.box.append(((x,y,w,h),n))
    def text(s,x,y,t,col=WHITE,sz=1,mid=False,right=False,panel=None,free=False):
        w=tw(t,sz); x=x-w/2 if mid else x-w if right else x
        if not free: s.claim(x,y,w,7*sz,t,panel)
        for off,c in ((sz,tuple(int(v*.2) for v in col)),(0,col)):
            cx=x
            for ch in t:
                if ch!=" ":
                    for j,r in enumerate(FN[ch]):
                        for i,b in enumerate(r):
                            if b: s.d.rectangle((round((cx+i*sz+off)*Z),round((y+(j+(ch in "gpqy"))*sz+off)*Z),round((cx+(i+1)*sz+off)*Z)-1,round((y+(j+1+(ch in "gpqy"))*sz+off)*Z)-1),fill=c)
                cx+=(4 if ch==" " else len(FN[ch][0])+1)*sz
        return w
    def put(s,im,x,y): s.im.alpha_composite(im,(round(x*Z),round(y*Z))); s.d=ImageDraw.Draw(s.im)
    def tint(s,x,y,w,h,c,a):
        o=Image.new("RGBA",(round(w*Z),round(h*Z)),(*c,a)); s.put(o,x,y)
    def glow(s,x,y,w,h,c,r=5,a=190):
        o=Image.new("RGBA",(round((w+8*r)*Z),round((h+8*r)*Z)),(*c,0)); m=Image.new("L",o.size,0); ImageDraw.Draw(m).rectangle((4*r*Z,4*r*Z,(4*r+w)*Z,(4*r+h)*Z),fill=a); o.putalpha(m.filter(ImageFilter.GaussianBlur(r*Z*.8)))
        ox,oy=round((x-4*r)*Z),round((y-4*r)*Z); L,Tp=max(0,-ox),max(0,-oy); o=o.crop((L,Tp,min(o.width,W*Z-ox),min(o.height,H*Z-oy))); s.im.alpha_composite(o,(ox+L,oy+Tp)); s.d=ImageDraw.Draw(s.im)
    def panel(s,x,y,w,h,fill=(8,10,34,222),lit=None,hot=False):
        w_,h_=round(w*Z),round(h*Z); o=Image.new("RGBA",(w_,h_),fill); g=Image.new("L",(1,h_)); [g.putpixel((0,i),int(46*(1-i/h_)**2)) for i in range(h_)]
        o.alpha_composite(Image.merge("RGBA",[Image.new("L",(w_,h_),c) for c in (lit or TH[s.th]["lit"])]+[g.resize((w_,h_))]))
        if s.th=="ultimate": q=prism(w_,h_); q.putalpha(Image.new("L",(w_,h_),92 if hot else 34)); o.alpha_composite(q)
        e=TH[s.th]["edge"]; t=e.height
        for k in range(4):
            q=o.rotate(90*k,expand=True); q.alpha_composite(e.resize((q.width,t)),(0,0)); o=q.rotate(-90*k,expand=True)
        dd=ImageDraw.Draw(o); c=11
        for cx,cy in ((0,0),(w_-1,0),(0,h_-1),(w_-1,h_-1)):          # small gold diamonds on the corners
            for q,cc in ((c,(92,56,14)),(c-3,(255,222,140)),(c-7,TH[s.th]["lit"])): dd.polygon([(cx-q,cy),(cx,cy-q),(cx+q,cy),(cx,cy+q)],fill=(*cc,255))
        s.put(o,x,y); return (x+5,y+5,w-10,h-10)
    def gem(s,r,x,y,h,lit=True):
        g=GEM[r].resize((round(h*Z*GEM[r].width/GEM[r].height),round(h*Z)),Image.LANCZOS)
        if not lit: a=g.getchannel("A"); g=ImageEnhance.Brightness(ImageEnhance.Color(g).enhance(.12)).enhance(.42); g.putalpha(a)
        elif lit!=1: pass
        s.put(g,x-g.width/Z/2,y); return g.width/Z
    def button(s,x,y,w,h,t,sub=None,hot=False,sz=1):
        c=TH[s.th]["lit"]
        if hot: s.glow(x,y,w,h,c,4,150)
        s.claim(x,y,w,h,"button "+t); p=s.panel(x,y,w,h,(*[int(v*(.5 if hot else .24)) for v in c],240),hot=hot)
        th=7*sz+(9 if sub else 0); ty=y+(h-th)/2; s.text(x+w/2,ty,t,(255,240,196) if hot else GOLD,sz,mid=True,free=True); assert tw(t,sz)<=w-10,t
        if sub: s.text(x+w/2,ty+7*sz+2,sub,WHITE,1,mid=True,free=True); assert tw(sub)<=w-10,sub
    def bar(s,x,y,w,h,k,c):
        s.d.rectangle((x*Z,y*Z,(x+w)*Z-1,(y+h)*Z-1),fill=(4,5,18),outline=(150,104,40),width=2)
        n=round((w-1)*k*Z); 
        for j in range(round((h-1)*Z)): 
            f=1.25-abs(j/((h-1)*Z)-.3)*1.1; s.d.line(((x+.5)*Z,(y+.5)*Z+j,(x+.5)*Z+max(0,n-1),(y+.5)*Z+j),fill=tuple(min(255,int(v*f)) for v in c))
    def card(s,im,x,y,h,dark=1.0,glow=None):
        w=h*5/7
        if glow: s.glow(x,y,w,h,glow,3,230)
        a=im.resize((round(w*Z),round(h*Z)),Image.LANCZOS)
        if dark<1: q=a.getchannel("A"); a=ImageEnhance.Brightness(ImageEnhance.Color(a).enhance(.55)).enhance(dark); a.putalpha(q)
        s.put(a,x,y); return w
    def stars(s,cx,y,n,r=3.2,mx=5):
        for i in range(mx):
            x=cx+(i-(mx-1)/2)*(r*2.15); on=i<n
            for q,c in ((r,(70,40,6) if on else (30,32,54)),(r-.7,(255,208,70) if on else (74,78,112))):
                s.d.polygon([((x+math.sin(k*math.pi/5)*(q if k%2==0 else q*.45))*Z,(y+r-math.cos(k*math.pi/5)*(q if k%2==0 else q*.45))*Z) for k in range(10)],fill=c)
    def save(s,n): s.im.convert("RGB").save(f"{OUT}/{n}.png"); print(n)
def corner(b):      # the gold leaf corner of the card: everything the sky reaches from the middle is cut away
    c=b.crop((0,0,250,250)); px=c.load(); w,h=c.size; seen=[[False]*w for _ in range(h)]; q=deque((x,y) for x in range(w) for y in range(h) if x+y>262); [seen[y].__setitem__(x,True) for x,y in q]
    gold=lambda p:p[0]>105 and p[0]>p[2]*1.12
    while q:
        x,y=q.popleft()
        for a,e in ((x+1,y),(x-1,y),(x,y+1),(x,y-1)):
            if 0<=a<w and 0<=e<h and not seen[e][a] and not gold(px[a,e]): seen[e][a]=True; q.append((a,e))
    m=Image.new("L",(w,h),255); mp=m.load(); [mp.__setitem__((x,y),0) for y in range(h) for x in range(w) if seen[y][x]]
    lab=set(); start=[(x,0) for x in range(0,w)]+[(0,y) for y in range(h)]; q=deque(p for p in start if mp[p]); keep=set(q)      # drop the loose stars
    while q:
        x,y=q.popleft()
        for a,e in ((x+1,y),(x-1,y),(x,y+1),(x,y-1)):
            if 0<=a<w and 0<=e<h and (a,e) not in keep and mp[a,e]: keep.add((a,e)); q.append((a,e))
    m=Image.new("L",(w,h),0); mp=m.load(); [mp.__setitem__(p,255) for p in keep]; c.putalpha(ImageChops.multiply(c.getchannel("A"),m.filter(ImageFilter.GaussianBlur(.6)))); return c
def gem(b):
    g=b.crop((14,16,70,92)); w,h=g.size; m=Image.new("L",(w*4,h*4),0); ImageDraw.Draw(m).polygon([(w*2,0),(w*4-1,h*2),(w*2,h*4-1),(0,h*2)],fill=255); g.putalpha(m.resize((w,h),Image.LANCZOS)); return g
def gate(b):
    R=300; g=b.crop((320-R,412-R,320+R,412+R)); m=Image.new("L",(R*2,R*2),0); ImageDraw.Draw(m).ellipse((10,10,R*2-10,R*2-10),fill=255); g.putalpha(m.filter(ImageFilter.GaussianBlur(7))); return g
TH={}
for k,r,lit in (("unique","SR",(64,132,255)),("ultimate","EX",(176,150,255))):
    b=back(r); e=b.crop((310,0,311,20)) if 0 else b.crop((250,0,251,19)); e=e.resize((1,19)); TH[k]=dict(back=b,corner=corner(b),gate=gate(b),edge=e.crop((0,2,1,19)).resize((1,13),Image.LANCZOS),lit=lit)
GEM={r:gem(back(r)) for r in RAR}
PRISM=[(255,196,170),(255,240,190),(170,255,205),(150,225,255),(206,170,255)]
def prism(w,h,a=255):
    g=Image.new("RGBA",(len(PRISM),1)); [g.putpixel((i,0),(*c,a)) for i,c in enumerate(PRISM)]; return g.resize((max(1,w),max(1,h)),Image.BICUBIC)
def cloud(R,c,k):
    o=Image.new("L",(W*Z//4,H*Z//4),0)
    for n,s in ((5,.5),(10,.3),(22,.2)):
        q=Image.new("L",(n,max(2,n*9//16))); q.putdata([R.randrange(256) for _ in range(q.width*q.height)]); o=ImageChops.add(o,q.resize(o.size,Image.BICUBIC).point(lambda v,s=s:int(v*s)))
    o=o.point(lambda v:int(max(0,(v-118)/137)**1.25*255*k)).resize((W*Z,H*Z),Image.BICUBIC); return Image.merge("RGBA",[Image.new("L",o.size,v) for v in c]+[o])
def sky(th,seed):
    R=random.Random(seed); u=th=="unique"; g=Image.new("RGB",(1,3)); [g.putpixel((0,i),c) for i,c in enumerate(((5,8,34),(9,22,74),(4,6,26)) if u else ((30,16,62),(46,40,104),(20,12,46)))]; bg=g.resize((W*Z,H*Z),Image.BICUBIC).convert("RGBA")
    for c,k in (((36,96,230),1.2),((90,60,220),.9),((30,170,230),.7)) if u else (((255,150,200),.9),((110,240,220),.95),((255,220,150),.7),((150,130,255),1.0)): bg.alpha_composite(cloud(R,c,k))
    if not u:          # the open gate throws light
        o=Image.new("RGBA",bg.size,(0,0,0,0)); d=ImageDraw.Draw(o)
        for i in range(26):
            a=i*math.tau/26+.06; q=.035 if i%2 else .07; c=PRISM[i%5]; d.polygon([(960,416)]+[(960+1500*math.cos(a+v),416+1500*math.sin(a+v)) for v in (-q,q)],fill=(*c,46 if i%2 else 62))
        bg.alpha_composite(o.filter(ImageFilter.GaussianBlur(9)))
    d=ImageDraw.Draw(bg); R=random.Random(seed)
    for _ in range(190):
        x,y,v=R.randrange(W*Z),R.randrange(H*Z),R.randrange(90,250); q=R.choice((1,1,1,2,3)); d.rectangle((x,y,x+q,y+q),fill=(v,v,min(255,v+25)))
    for _ in range(9):          # long gold four-point stars, as on the cards
        x,y,l=R.randrange(W*Z),R.randrange(H*Z),R.randrange(9,20); d.polygon([(x,y-l),(x+2,y-2),(x+l*.7,y),(x+2,y+2),(x,y+l),(x-2,y+2),(x-l*.7,y),(x-2,y-2)],fill=(255,226,160))
    v=Image.new("L",(W*Z,H*Z),110); ImageDraw.Draw(v).ellipse((-200,-160,W*Z+200,H*Z+160),fill=0); bg.alpha_composite(Image.merge("RGBA",[Image.new("L",v.size,0)]*3+[v.filter(ImageFilter.GaussianBlur(120))]))
    return bg
def shell(s,tab):
    e=TH[s.th]["edge"]
    for k in range(4):
        q=s.im.rotate(90*k,expand=True); q.alpha_composite(e.resize((q.width,13)),(0,8)); s.im=q.rotate(-90*k,expand=True)
    c=TH[s.th]["corner"]; c=c.resize((200,200),Image.LANCZOS)
    for im,x,y in ((c,0,0),(c.transpose(0),W*Z-200,0),(c.transpose(1),0,H*Z-200),(c.transpose(0).transpose(1),W*Z-200,H*Z-200)): s.im.alpha_composite(im,(x,y))
    s.d=ImageDraw.Draw(s.im); x=240-(3*76+8)/2
    for n in ("The Gate","Followers","Prizes"): s.button(x,8,76,17,n,hot=n==tab); x+=80
def gate_page(th,lines,left,density,rolls,wide,r1,r10):
    s=S(th); shell(s,"The Gate"); lit=TH[th]["lit"]; s.glow(190,70,100,100,lit,16,120); g=TH[th]["gate"]; s.put(g,240-g.width/Z/2,104-g.height/Z/2)
    p=s.panel(14,60,104,24+len(lines)*25+1); s.text(66,67,"Guaranteed",GOLD,mid=True,panel=p); y=80
    for r,now,mx in lines:
        s.gem(r,24,y,15); s.text(33,y+1,r,COL[r],panel=p); s.text(111,y+1,f"in {mx-now}",WHITE,right=True,panel=p); s.bar(33,y+10,78,4,now/mx,COL[r]); y+=25
    p=s.panel(362,60,104,106); s.text(414,67,"Your luck today",GOLD,mid=True,panel=p); y=81
    for a,b,k,c in (("Rolls",f"{left[0]}/{left[1]}",left[0]/left[1],(255,206,96)),("Magicule","18,400",.74,(96,190,255))): s.text(369,y,a,DIM,panel=p); s.text(459,y,b,WHITE,right=True,panel=p); s.bar(369,y+10,90,4,k,c); y+=22
    s.text(369,y,"Fate Shards",DIM,panel=p); s.text(459,y,"135",(255,176,236),right=True,panel=p); y+=15
    s.text(369,y,"Open Density",WHITE,panel=p); s.text(369,y+10,"3x the price",DIM,panel=p); s.d.rounded_rectangle((439*Z,(y+9)*Z,459*Z,(y+18)*Z),18,fill=(40,120,90) if wide else (26,28,60),outline=(214,164,70),width=3); kx=454 if wide else 444; s.d.polygon([((kx-4)*Z,(y+13.5)*Z),(kx*Z,(y+9.7)*Z),((kx+4)*Z,(y+13.5)*Z),(kx*Z,(y+17.3)*Z)],fill=(255,226,150))
    for i,r in enumerate(("R","SR","SSR","SSSR","UR","EX")):
        x=240+(i-2.5)*22; on=i<density
        if on: s.glow(x-3,190,6,10,COL[r if th=="ultimate" else "SR"],3,150)
        s.gem(r if th=="ultimate" else "SR",x,184,21,on)
    s.text(240,208,f"Mana density {density} of 6",WHITE,mid=True)
    s.button(140,221,94,30,"Roll x1",r1,sz=1); s.button(246,221,94,30,"Roll x10",r10,hot=True); return s
FACE=lambda n:face(n)
if __name__=="__main__":
    s=gate_page("unique",[("SSR",18,30)],(23,30),4,0,False,"920 magicule","9,200 magicule"); s.save("gacha_1_gate_unique")
    s=gate_page("ultimate",[("SSSR",5,9),("UR",11,25),("SUR",38,55),("EX",52,135)],(163,200),6,0,True,"920 magicule","pay for 3 only"); s.save("gacha_2_gate_ultimate")
    # the roll itself: the sky darkens, the cards fly out of the gate and turn
    s=S("ultimate"); g=TH["ultimate"]["gate"].resize((960,960),Image.LANCZOS); s.put(g,120,15); s.tint(0,0,W,H,(4,4,16),120)
    res=[("SR","moonblade_dancer","+Star"),("SSR","aurora_maid","New"),("SR","hearthguard","+Star"),("SSSR","shadow_ronin","New"),("SSR","frostweaver","+Star"),("UR","celestial_lancer","New"),("SR","dusk_acolyte","+Star"),("SUR","eclipse_queen","New"),("SSR",None,""),("EX",None,"")]
    s.text(240,12,"The gate opens",GOLD,2,mid=True)
    for i,(r,n,t) in enumerate(res):
        h=98; w=70; x=49+i%5*78; y=34+i//5*114
        s.card(face(n) if n else back(r),x,y,h,glow=COL[r]); 
        if n: s.text(x+w/2,y+h+2,n.replace("_"," ").title(),COL[r],.75,mid=True); s.text(x+w/2,y+h+9,t,WHITE,.75,mid=True)
    s.save("gacha_3_roll")
    # followers
    s=S("unique",5); shell(s,"Followers"); p=s.panel(14,32,148,224); s.card(face("aurora_maid"),41,40,132,glow=COL["SSR"]); s.stars(88,176,3); s.text(88,188,"Aurora Maid",COL["SSR"],mid=True,panel=p); s.text(88,199,"SSR healer  Level 500",WHITE,mid=True,panel=p)
    s.button(20,211,66,17,"Summon",hot=True); s.button(90,211,66,17,"Abilities"); x=20
    for n,bw in (("Follow",38),("Guard",33),("Assist",37),("Stay",28)):
        i=n!="Follow"
        s.tint(x,232,bw,16,(60,110,220) if i==0 else (18,22,60),235); s.d.rectangle((x*Z,232*Z,(x+bw)*Z-1,248*Z-1),outline=(255,214,124) if i==0 else (110,84,44),width=3); s.text(x+bw/2,236.5,n,WHITE if i==0 else DIM,mid=True,panel=(x+1,233,bw-2,14)); x+=bw
    x=170
    for r,a,b in (("All",19,47),("SR",9,9),("SSR",6,10),("SSSR",3,9),("UR",1,9),("SUR",0,10)):
        on=r=="All"; s.tint(x,32,46,20,(60,110,220) if on else (12,14,44),230); s.d.rectangle((x*Z,32*Z,(x+46)*Z-1,52*Z-1),outline=(255,214,124) if on else (110,84,44),width=3); s.text(x+23,34.5,r,COL.get(r,GOLD),mid=True,panel=(x,32,46,20)); s.text(x+23,43.5,f"{a}/{b}",WHITE,mid=True,panel=(x,32,46,20)); x+=49.2
    s.panel(170,56,296,200); own=[("SSR","aurora_maid",3,"sel"),("SSR","cinder_sage",1,""),("SSR","gale_lancer",2,"out"),("SSR","ravenshot",1,""),("SSR","granite_warden",1,"rest"),("SSR","tempest_dancer",1,""),("SSR",None,0,""),("SSSR","shadow_ronin",1,""),("SSSR","void_fletcher",2,""),("SSSR","phoenix_vestal",1,"out"),("SSSR",None,0,""),("SSSR",None,0,""),("UR","celestial_lancer",1,""),("UR",None,0,""),("UR",None,0,"")]
    for i,(r,n,st,f) in enumerate(own):
        if i>9: break
        h=60; w=h*5/7; x=177+i%5*56+6; y=64+i//5*94
        if f=="sel": s.glow(x,y,w,h,(255,240,190),3,255)
        s.card(face(n) if n else back(r),x,y,h)      # the cards are never darkened, tinted or written on (owner)
        if not n: s.text(x+w/2,y+h+3,"Not won",DIM,.75,mid=True); continue
        s.stars(x+w/2,y+h+2,st,2.6); q=n.replace("_"," ").title().split(); q=q if tw(" ".join(q),.75)>52 else [" ".join(q)]
        for k,l in enumerate(q): s.text(x+w/2,y+h+10+k*7,l,COL[r],.75,mid=True)
        if f: 
            if f!="sel": s.text(x+w/2,y+h+10+len(q)*7,dict(out="Out now",rest="Back in 4:12")[f],(130,255,170) if f=="out" else (255,190,120),.75,mid=True)
    s.d.rectangle((459*Z,64*Z,462*Z,248*Z),fill=(10,12,36)); s.d.rectangle((459*Z,64*Z,462*Z,104*Z),fill=(255,214,124)); s.save("gacha_4_followers")
    # prizes
    s=S("unique",8); shell(s,"Prizes"); s.panel(14,32,102,186); y=39
    import glob
    for i,(n,c) in enumerate((("All",0),("Relics",0),("Minecraft",0),("Tensura",0),("Mod items",0),("Passive cores",0),("Hero weapons",0),("Beast Wills",0))):
        on=i==1; s.tint(20,y,90,19,(60,110,220) if on else (18,22,60),230); s.d.rectangle((20*Z,y*Z,110*Z-1,(y+19)*Z-1),outline=(255,214,124) if on else (110,84,44),width=3); s.text(27,y+6,n,WHITE if on else DIM); y+=21.6
    s.panel(122,32,344,186); fs=[T+"item/"+n+".png" for n in """hunter_exam_goggles knight_of_the_shadow_ring arcane_tricksters_glove kelpies_bridle dragon_satchel tomb_wardens_greaves mantle_of_selflessness fairy_glitter_gauntlets ironbreaker_leggings armor_of_the_lionheart sorrows_edge hunter_guild_utility_belt greed_island_original_binder cloak_of_the_depths adventurers_mana_flask_belt hunters_utility_belt beastkin_hunters_boots adventurers_handaxe aegis_of_the_abyss magebane_longsword marids_valor bag_of_realistic_capacity lotus_shade_boots healers_last_breath_locket aegis_boots soul_searchers joyboys_straw_hat survey_corps_signal_flare_charm soul_shatter_blade babel_street_sandals elf_village_herb_pouch arcanists_circlet marine_recruits_boots amulet_of_the_sea_of_stars cursed_spirit_sash beast_clan_whistle aquas_party_trick_fan primordial_hearth_blade ilmare_gin_the_starlight_silver bewitching_lyre aincrad_teleport_crystal_chip abyssal_curse_mantle""".split()]; fs=[f for f in fs if os.path.exists(f)]; fs=(fs*2)[:84]
    for i in range(12*7):
        x=130+i%12*27; y=39+i//12*25
        s.tint(x,y,22,22,(20,26,70),225); s.d.rectangle((x*Z,y*Z,(x+22)*Z-1,(y+22)*Z-1),outline=(132,98,46),width=2)
        if i<len(fs): a=Image.open(fs[i]).convert("RGBA"); s.put(a.resize((72,72),Image.LANCZOS if a.width>72 else Image.NEAREST),x+2,y+2)
    s.d.rectangle((458*Z,40*Z,461*Z,210*Z),fill=(10,12,36)); s.d.rectangle((458*Z,40*Z,461*Z,74*Z),fill=(255,214,124))
    s.panel(14,222,452,34); s.text(24,228,"Your odds",GOLD); s.text(24,240,"at full density",DIM); x=104
    for r,o in (("E",8),("N",17),("R",25),("SR",40),("SSR",10)): 
        w=o/100*352; s.tint(x,227,w,11,tuple(int(v*.62) for v in COL[r]),255); s.d.rectangle((x*Z,227*Z,(x+w)*Z-1,238*Z-1),outline=(255,214,124),width=2); s.text(x+w/2,229,r,WHITE,mid=True); s.text(x+w/2,241.5,f"{o}%",COL[r],mid=True); x+=w
    s.save("gacha_5_prizes")
