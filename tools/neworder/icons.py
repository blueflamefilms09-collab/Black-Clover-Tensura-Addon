from lib import *
import sys
OUT=sys.argv[1]; F=16
def bg(kind,f):
    c1,c2={"g":((44,58,122),(12,14,38)),"s":((36,92,104),(8,22,34)),"t":((92,70,150),(24,14,48)),"n":((60,80,160),(14,16,46)),"m":((120,96,170),(30,18,58))}[kind]
    im=Image.new("RGB",(32,32))
    for y in range(32):
        for x in range(32): im.putpixel((x,y),mix(c1,c2,(hypot(x-15.5,y-14)//2*2)/17))
    d=ImageDraw.Draw(im)
    rnd=random.Random(5)
    for i in range(5):
        x,y=rnd.randint(4,27),rnd.randint(4,14)
        if (f+i*3)%16<9: im.putpixel((x,y),(200,215,255))
    return im
def frame(im,kind,f):
    d=ImageDraw.Draw(im); a,b,h={"g":(G,GD,W),"s":((130,225,225),(38,120,130),W),"t":((214,188,255),(112,78,176),W),"n":(G,GD,W),"m":(W,(170,140,90),W)}[kind]
    d.rectangle((0,0,31,31),outline=K); d.rectangle((1,1,30,30),outline=b); d.rectangle((2,2,29,29),outline=a); d.rectangle((3,3,28,28),outline=mix(b,K,.55))
    for x,y in((1,1),(30,1),(1,30),(30,30)): d.point((x,y),fill=h)
    if kind in "nm":
        for x,y in((15,1),(16,1),(15,30),(16,30),(1,15),(1,16),(30,15),(30,16)): d.point((x,y),fill=h)
    p=int(f/F*112); 
    for k in range(5):                                    # a glint running round the frame
        q=(p-k)%112; x,y=(2+q,2) if q<28 else (29,2+q-28) if q<56 else (29-(q-56),29) if q<84 else (2,29-(q-84))
        d.point((min(29,max(2,x)),min(29,max(2,y))),fill=mix(W,a,k/5))
def man(d,x,y,c,h=9,arm=0):
    d.rectangle((x-1,y-h,x+1,y-h+2),fill=(240,205,170)); d.rectangle((x-2,y-h+3,x+2,y-3),fill=c); d.rectangle((x-2,y-2,x-1,y),fill=mix(c,K,.5)); d.rectangle((x+1,y-2,x+2,y),fill=mix(c,K,.5))
    if arm: d.line((x+2*(arm>0)-0,y-h+4,x+5*arm,y-h+3),fill=(240,205,170))
def draw(n,f):
    t=f/F; kind="n" if n=="new_order" else "m" if n=="themis" else "t" if n in THEMIS else "s" if n in SMALL else "g"
    im=bg(kind,f); d=ImageDraw.Draw(im); g=Image.new("RGB",(32,32)); e=ImageDraw.Draw(g); s=sin(tau*t); c=cos(tau*t)
    if n=="body":
        for i in range(7):
            y=(26-((f*1.5+i*7)%22)); x=7+i*3; e.line((x,y,x,y+3),fill=mix(G,K,.35))
        d.ellipse((13,6,18,11),fill=(245,214,178)); d.polygon([(8,13),(23,13),(20,25),(11,25)],fill=(226,176,72)); d.polygon([(11,14),(15,14),(15,19),(11,18)],fill=(255,226,130)); d.polygon([(16,14),(20,14),(20,18),(16,19)],fill=(255,226,130))
        d.rectangle((5,13,8,20),fill=(245,214,178)); d.rectangle((23,13,26,20),fill=(245,214,178)); d.line((15,19,15,25),fill=GD)
        if s>0: e.ellipse((12,14,19,21),outline=mix(K,G,s*.7))
    if n=="weapon":
        o=1 if f%8<4 else 2
        d.line((9+o+1,20,23+o+1,6),fill=(80,110,190),width=2)
        d.line((7,23,22,8),fill=(205,215,235),width=3); d.line((8,22,23,7),fill=W); d.line((6,18,12,24),fill=G,width=2); d.line((5,26,8,23),fill=(120,74,40),width=2)
        q=int(t*18); e.ellipse((8+q-1,22-q-1,8+q+1,22-q+1),fill=(255,240,190))
    if n=="giant":
        a=int(2*s); bc=(150,190,240)
        d.ellipse((11,4+0,20,12),fill=mix(bc,W,.3)); d.polygon([(6,13),(25,13),(23,28),(8,28)],fill=mix(bc,N,.35)); d.rectangle((21,13+a,27,19+a),fill=mix(bc,W,.45)); d.line((21,15+a,27,15+a),fill=bc); d.line((21,17+a,27,17+a),fill=bc)
        d.point([(14,8),(17,8)],fill=W); man(d,11,27,(226,176,72),9,1); e.arc((5,3,26,30),180+f*20,240+f*20,fill=B)
    if n=="vacuum":
        d.ellipse((7,6,24,23),fill=(4,5,14)); d.ellipse((7,6,24,23),outline=(110,140,200))
        for i in range(8):
            a=tau*i/8+t*tau/4; r=13-((f*0.8+i*2)%13); x,y=15.5+cos(a)*r,14.5+sin(a)*r; e.line((x,y,x+cos(a)*2,y+sin(a)*2),fill=mix(K,B,.4+r/20))
        d.rectangle((15,14,16,15),fill=W)
    if n=="bind":
        man(d,15,25,(170,60,70),15)
        for i,y in enumerate((14,18,22)):
            w=9+int(s*(1 if i%2 else -1)); e.arc((15-w,y-3,16+w,y+3),0,180,fill=G); 
            for k in range(4): x=15-w+((f+k*5+i*2)%(2*w)); e.point((x,y+2),fill=W)
    if n=="volley":
        for i in range(4):
            q=(t+i*.0)%1; y0=7+i*4; x=6+q*18; y=y0+(max(0,q-.45)*1.8)**1.5*(18-y0)*1.0
            e.line((x-4,y0+(max(0,q-.62)*1.8)**1.5*(18-y0),x,y),fill=(150,180,255)); d.rectangle((x,y-1,x+1,y),fill=W)
        d.ellipse((22,19,27,24),outline=R); d.point((24,21),fill=R)
    if n=="catch":
        r=4+(s>0); d.rectangle((9,20,21,25),fill=(245,214,178)); d.rectangle((6,14,8,22),fill=(245,214,178))
        for i in range(4): d.rectangle((10+i*3,17,11+i*3,21),fill=mix((245,214,178),(190,140,110),.2*(i%2)))
        d.rectangle((9,24,21,26),fill=(38,60,140)); e.ellipse((15-r,10-r,16+r,11+r),fill=(150,60,40)); d.ellipse((13,8,18,13),fill=(255,170,90)); d.rectangle((15,10,16,11),fill=W)
        for i in range(3): a=tau*(t+i/3); e.point((15.5+cos(a)*8,10.5+sin(a)*4),fill=W)
    if n=="wall":
        for y in range(4):
            for x in range(3): 
                X=6+x*7-(3 if y%2 else 0); sh=.35+.35*sin(tau*t+x+y); d.rectangle((max(5,X),6+y*5,min(26,X+5),9+y*5),fill=mix((60,100,180),(190,225,255),sh))
        e.line((5+f*1.4,5,1+f*1.4,26),fill=(120,150,200))
    if n=="rebel":
        e.ellipse((7,6,24,23),outline=G); d.ellipse((9,8,22,21),fill=(120,24,34)); d.ellipse((9,8,22,21),outline=R)
        d.line((16,8,13,13,17,16,14,21),fill=W if f%8<5 else G)
        for i in range(8): a=tau*i/8; r=9+((f+i*2)%8); e.line((15.5+cos(a)*r,14.5+sin(a)*r,15.5+cos(a)*(r+1),14.5+sin(a)*(r+1)),fill=R)
    if n=="hazard":
        h=int(2*s); d.polygon([(15,8-h),(20,15),(19,22),(12,22),(11,15)],fill=(240,110,40)); d.polygon([(15,13+h),(18,18),(17,22),(13,22),(13,18)],fill=(255,220,110))
        d.arc((5,5,26,26),0,360,fill=(130,225,225)); d.line((8,23,23,8),fill=W,width=1); e.arc((5,5,26,26),f*22,f*22+60,fill=W)
    if n=="footing":
        for i,(x,y) in enumerate(((5,24),(12,19),(19,14))):
            l=(int(t*3)==i); d.rectangle((x,y,x+7,y+1),fill=mix((70,170,180),W,.6 if l else .1)); e.rectangle((x,y+2,x+7,y+3),fill=mix(K,(80,200,210),.5 if l else .2))
        j=int(t*3)%3; man(d,(8,15,22)[j],(23,18,13)[j],(226,176,72),9)
    if n=="slick":
        for i in range(4): 
            r=3+((f*.5+i*3)%12); e.ellipse((15-r,21-r*.4,16+r,21+r*.4),outline=mix((130,225,225),K,r/16))
        man(d,14+int(2*s),20,(170,60,70),10,1); d.line((6,14,9,14),fill=W); d.line((5,17,8,17),fill=W)
    if n=="shove":
        d.rectangle((6,12,10,19),fill=(245,214,178)); 
        for i in range(3): d.rectangle((10,12+i*3,12,13+i*3),fill=(245,214,178))
        for i in range(3): x=13+((f+i*5)%14); e.arc((x-5,7+i*0,x+3,24),-60,60,fill=mix(W,(60,150,160),(x-13)/14))
    if n=="heal_cut":
        p=1 if s>.3 else 0
        d.ellipse((7-p,8-p,16,17),fill=(210,50,80)); d.ellipse((15,8-p,24+p,17),fill=(210,50,80)); d.polygon([(7-p,14),(24+p,14),(15.5,25+p)],fill=(210,50,80)); d.rectangle((10,10,12,11),fill=(255,170,180))
        d.line((7,24,24,7),fill=K,width=4); e.line((7,24,24,7),fill=(130,225,225)); q=int(t*17); d.point((7+q,24-q),fill=W)
    if n=="world":
        e.ellipse((6,5,25,24),outline=V); d.ellipse((9,8,22,21),fill=(70,46,130)); d.ellipse((9,8,22,21),outline=(214,188,255))
        d.rectangle((14,11,17,16),fill=W); d.rectangle((14,18,17,19),fill=W if f%8<5 else V)
        for i in range(6): a=tau*(i/6+t/6); e.rectangle((15+cos(a)*11,14+sin(a)*11,16+cos(a)*11,15+sin(a)*11),fill=G)
    if n=="gravity":
        for i in range(4): y=4+((f*1.3+i*6)%20); x=7+i*6; d.line((x,y-3,x,y),fill=(214,188,255)); d.line((x-1,y-1,x,y,x+1,y-1),fill=(214,188,255))
        d.rectangle((11,23,20,26),fill=(170,60,70)); d.rectangle((20,23,23,25),fill=(245,214,178)); e.ellipse((6,24,25,28),outline=V)
    if n=="sanctuary":
        e.arc((5,6,26,34),180,360,fill=mix(G,W,.5+.5*s)); d.arc((6,7,25,33),180,360,fill=G); 
        for x,cc in((10,(90,160,90)),(16,(226,176,72)),(22,(90,120,200))): man(d,x,25,cc,9)
    if n=="refuse":
        q=t; x,y=(25-q*2*9,7+q*2*7) if q<.5 else (16+(q-.5)*2*9,14+(q-.5)*2*9)
        man(d,10,26,(226,176,72),13); e.arc((2,8,18,30),-70,60,fill=W if .4<q<.7 else V); d.ellipse((x-2,y-2,x+1,y+1),fill=(130,60,190)); e.line((x,y,x+3,y-3 if q<.5 else y-2),fill=V)
    if n=="new_order":
        d.rectangle((11,14,20,23),fill=(245,214,178)); 
        for i,h in enumerate((9,7,7,9)): d.rectangle((11+i*3-(i>1)*0,h,12+i*3,15),fill=(245,214,178)); d.point((12+i*3,h),fill=W)
        d.rectangle((7,15,10,17),fill=(245,214,178)); d.rectangle((11,22,20,26),fill=(38,60,140)); d.line((11,22,20,22),fill=G)
        for k in(0,.5):
            a=tau*(t+k); x,y=15.5+cos(a)*10,14+sin(a)*5; (e if sin(a)>-.2 else e).ellipse((x-2,y-2,x+2,y+2),outline=G); d.point((x,y),fill=W)
        e.ellipse((14,17,17,20),fill=mix(K,G,.6+.4*s))
    if n=="themis":
        for x in(6,22): d.rectangle((x,10,x+3,24),fill=(232,226,214)); d.line((x+1,11,x+1,23),fill=(190,176,160)); d.rectangle((x-1,8,x+4,9),fill=W); d.rectangle((x-1,25,x+4,26),fill=W)
        d.polygon([(4,8),(15.5,3),(27,8)],fill=(232,226,214)); d.line((4,8,27,8),fill=G)
        e.ellipse((11,11,20,20),outline=G); d.polygon([(15.5,11),(17,15),(20,15.5),(17,17),(15.5,20),(14,17),(11,15.5),(14,15)],fill=W); 
        for i,(x,y) in enumerate(((11,23),(20,23),(14,24),(17,24))): e.point((x,y),fill=G if (f//2+i)%4 else W)
        e.line((15,20,15,26),fill=mix(K,G,.4+.3*s)); 
    im=add(im,g,1); frame(im,kind,f); return im
if __name__=="__main__":
    names=["new_order","themis"]+[r[0] for r in RULES]; T=dict(RULES,new_order="NEW ORDER",themis="THEMIS"); A={}
    for n in names:
        fr=[draw(n,f) for f in range(F)]; A[n]=fr
        gif([x.resize((128,128),0) for x in fr],f"{OUT}/icons/{n}.gif",90,96)
    fs=[]
    for f in range(F):
        s=Image.new("RGB",(1120,790),(24,24,34)); d=ImageDraw.Draw(s); d.text((24,16),"New Order: icons (mock-up, 32x32 like the mod's own, all animated)",font=font(24,True),fill=G)
        for i,n in enumerate(names):
            if i<2: x,y,z=30+i*560,60,160
            else: x,y,z=30+((i-2)%6)*183,260+((i-2)//6)*176,128
            s.paste(A[n][f].resize((z,z),0),(x,y))
            if i<2: d.text((x+176,y+36),T[n],font=font(30,True),fill=W); d.text((x+176,y+80),"Unique skill" if i==0 else "Ultimate skill",font=font(20),fill=B)
            else: d.text((x+64,y+z+6),T[n],font=font(17,True),fill=(214,188,255) if n in THEMIS else (150,230,230) if n in SMALL else G,anchor="ma")
        fs.append(s)
    gif(fs,f"{OUT}/1_icons.gif",90,255); fs[5].save(f"{OUT}/1_icons_still.png")
