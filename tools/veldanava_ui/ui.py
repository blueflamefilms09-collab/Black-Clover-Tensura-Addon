from draw import *
o0=np.load('o.npy'); m0=np.load('m.npz')
POOL=[('curse','Curse','Lay a lingering curse on a foe.'),('mortal_fear','Mortal Fear','The dread of death itself; breaks the will to fight.'),('create_lesser_undead','Create Lesser Undead',''),('create_greater_undead','Create Greater Undead','Raise the stronger dead: wraiths and knights.'),('shadow_motion','Shadow Motion',''),('gravity_field','Gravity Field',''),('poison','Poison',''),('self_regeneration','Self Regeneration',''),('blood_mist','Blood Mist',''),('magic_resistance','Magic Resistance',''),('dark_cube','Dark Cube','Lock a foe inside a cube of black.'),('curse_bind','Curse Bind',''),('true_darkness','True Darkness','')]
GOLD=np.array((1.35,.92,.42)); ICE=np.array((.62,.85,1.45)); WHITE=np.array((1.2,1.15,1.05))
def at(x,y): return x,y+DY
YY=HY
def glow(x,y,r): return np.exp(-((HX-x)**2+(YY-y)**2)/(r*r)).astype(np.float32)
def flare(x,y,L,w=.45): return (np.exp(-np.abs(HX-x)/L-((YY-y)/w)**2)+np.exp(-np.abs(YY-y)/L-((HX-x)/w)**2)).astype(np.float32)
def path(p,n=30): return line([tuple(q) for q in bez(p,n)])
def shot(name,sel,owned,left,done=False):
    o=o0.copy(); C=GOLD if done else ICE; P=[at(*p) for p in PLACES]; cx,cy=240,130+DY
    kit.X=HX; kit.Y=HY
    if done:                                               # the whole sky turns to gold light
        lum=o.mean(2); wm=np.clip(lum*1.0,0,2); g=(m0['cover']*(1-m0['fade']))[...,None]; o=o*(1-g*.85)+col(wm*1.25,(1.30,.80,.26))*g+col(m0['edge']*.9,GOLD)
    left_i=[i for i in range(13) if i%2==0]; right_i=[i for i in range(13) if i%2]
    for L in ([0,2,4,6,8,10],[6,12],[1,3,5,7,9,11]):
        for a,b in zip(L,L[1:]):
            d=line([P[a],P[b]]); e=np.minimum(np.hypot(HX-P[a][0],YY-P[a][1]),np.hypot(HX-P[b][0],YY-P[b][1])); o+=col(np.exp(-(d/.35)**2)*(e>15.5)*.34,C)
    sx,sy=P[sel]; side=1 if sx<240 else -1
    d=path([(sx,sy),(sx+side*34,sy-26),(cx-side*62,cy+22),(cx,cy)]); out=np.minimum(np.hypot(HX-sx,YY-sy)-15.5,np.hypot(HX-cx,YY-cy)-27)>0
    o+=col((np.exp(-(d/.75)**2)*1.5+np.exp(-np.maximum(d,0)/3.2)*.34)*out,GOLD)
    R=random.Random(3); q=bez([(sx,sy),(sx+side*34,sy-26),(cx-side*62,cy+22),(cx,cy)],60)
    for i in range(16): a=q[R.randrange(10,58)]; o+=col(glow(a[0]+R.uniform(-4,4),a[1]+R.uniform(-4,4),R.uniform(.5,1.0))*1.6,WHITE)
    # the star in the claws
    inside=np.clip(.5-(np.hypot(HX-cx,YY-cy)-26.5)*Z,0,1); ang=np.arctan2(YY-cy,HX-cx); rr=np.hypot(HX-cx,YY-cy)
    swirl=.5+.5*np.sin(ang*3+rr*.22+noise(9,20,8)*4); o=o*(1-inside[...,None])+col(inside*(.05+.38*swirl*np.exp(-((rr-19)/7)**2)),(1.0,.62,.24))+col(inside*.10,(.3,.4,.9))
    o+=col(np.exp(-((rr-26.5)/.9)**2)*1.5+np.exp(-np.maximum(rr-26.5,0)/6)*(rr>26)*(.75 if done else .42),GOLD)
    rays=np.clip(np.sin(ang*14+.4)*.6+np.sin(ang*9+1.3)*.6,0,1)**2
    if done: o+=col(rays*np.exp(-rr/95)*(rr>27)*.55,GOLD)+col(flare(cx,cy-27,20,.6)*1.6+glow(cx,cy-27,3)*2,WHITE)
    for i,(x,y) in enumerate(P):
        r=np.hypot(HX-x,YY-y); own=i in owned; k=1.25 if i==sel else (.85 if own else .55); c=GOLD if (own or i==sel or done) else ICE
        o+=col(np.exp(-((r-14.3)/.7)**2)*k*1.1+np.exp(-np.maximum(r-15,0)/3.4)*(r>14.5)*k*.42,c)
        if i==sel: o+=col(flare(x,y-15,7)*1.5+glow(x,y-15,1.6)*2,WHITE)
    # the button: a long cut star
    by=226+6; bw=57; dim=done
    b=poly([(cx-bw-10,by),(cx-bw,by-9.5),(cx+bw,by-9.5),(cx+bw+10,by),(cx+bw,by+9.5),(cx-bw,by+9.5)]); f=np.clip(.5-b*Z,0,1); grad=np.clip((YY-by+10)/20,0,1)
    o=o*(1-f[...,None]*.92)+f[...,None]*(np.array((.42,.25,.07))*(1.25-grad)[...,None]*(1.0 if not dim else .55)); o+=col(np.exp(-(np.abs(b+.3)/.55)**2)*1.25+np.exp(-np.maximum(b,0)/3.5)*(b>0)*.35,GOLD)
    img=tone(o+bloom(o)*.42); im=Image.fromarray((img*255).astype(np.uint8)).convert('RGB')
    def icon(n,x,y,size,a=1,dimk=1):
        ic=Image.open('ic/%s.png'%n).convert('RGBA').resize((int(size*Z),)*2,Image.NEAREST); A=np.asarray(ic).astype(np.float32); A[...,:3]*=dimk; A[...,3]*=a; im.paste(Image.fromarray(A.astype(np.uint8)),(int((x-size/2)*Z),int((y-size/2)*Z)),Image.fromarray(A[...,3].astype(np.uint8)))
    for i,(x,y) in enumerate(P): icon(POOL[i][0],x,y,18,1,.55 if (i in owned and i!=sel) else 1)
    icon(POOL[sel][0],cx,cy,32)
    dr=ImageDraw.Draw(im)
    for i in owned:
        if i==sel and not done: continue
        x,y=P[i]; x+=10.5; y+=10.5; R_=5.2; dr.ellipse([(x-R_)*Z,(y-R_)*Z,(x+R_)*Z,(y+R_)*Z],fill=(24,62,40),outline=(255,214,130),width=int(.8*Z)); dr.line([((x-2.3)*Z,(y+.1)*Z),((x-.6)*Z,(y+1.9)*Z),((x+2.5)*Z,(y-1.9)*Z)],fill=(150,255,170),width=int(1.2*Z),joint='curve')
    def txt(s,x,y,z,c,font=TEXT,sh=1.0):
        f=F(font,z); l=Image.new('L',im.size); ImageDraw.Draw(l).text((x*Z,y*Z),s,255,f,anchor='mm'); a=np.asarray(l).astype(np.float32)/255; g=np.clip(blur(a,1.1)*2.2*sh,0,.92)
        arr=np.asarray(im).astype(np.float32); arr=arr*(1-g[...,None]); arr=arr*(1-a[...,None])+np.array(c,np.float32)*a[...,None]; im.paste(Image.fromarray(arr.astype(np.uint8)))
    txt('The Veldanava Menu',cx,9.5,11.5,(255,232,184),TITLE)
    for i,(x,y) in enumerate(P):
        c=(255,226,160) if i==sel else (222,196,140) if i in owned else (214,226,250); w=POOL[i][1].split(); L=[' '.join(w)] if len(POOL[i][1])<14 else [' '.join(w[:-1]),w[-1]]
        for j,q in enumerate(L): txt(q,x,y+20.5+j*7.2,6.4,c)
    txt(POOL[sel][1],cx,cy+45,11,(255,236,196)); w=POOL[sel][2].split(); L=['']
    for q in w:
        if F(TEXT,7).getlength(L[-1]+' '+q)/Z>118: L.append('')
        L[-1]=(L[-1]+' '+q).strip()
    if len(L)==2: k=min(range(1,len(w)),key=lambda k:abs(len(' '.join(w[:k]))-len(' '.join(w[k:])))); L=[' '.join(w[:k]),' '.join(w[k:])]
    for j,q in enumerate(L): txt(q,cx,cy+56+j*8.4,7,(206,216,240))
    txt('It is yours' if done else 'Take this star',cx,by,9.5,(255,240,205)); txt(left,cx,by+18,7,(190,204,236)); 
    im.save(name+'.png'); return im
def col(a,c): return a[...,None]*np.array(c,np.float32)
shot('v1',3,{0,6},'You may choose 1 skill'); shot('v2',3,{0,6,3},'No choice left',True)
