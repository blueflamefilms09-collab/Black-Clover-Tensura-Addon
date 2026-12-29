"""Time and Sealing: our own clock face, ribbon of Roman numerals, lock seal and rune band, with the followers' pen"""
import sys; src=open('magic_textures.py').read(); a=src.index("w1, w2 = fbm"); b=src.index("# ---- the signs"); c=src.index("s = Sign(); s.circle(.96, 10)"); d=src.index("# ---- the casting sigils"); e=src.index("# heaven: an archer")
sys.argv=['x','tex']; exec(src[:a]+src[b:c]+src[d:e])
from PIL import ImageFont
ROM="XII I II III IV V VI VII VIII IX X XI".split(); FT='/usr/share/fonts/truetype/liberation/LiberationSerif-Bold.ttf'
def big(s,name,n,flip):                                     # sharper than the others: the clock is 24 blocks wide
    im=s.im.transpose(Image.FLIP_TOP_BOTTOM) if flip else s.im
    a=np.asarray(im.resize((n,n),Image.LANCZOS),float)/255; g=np.asarray(im.filter(ImageFilter.GaussianBlur(9)).resize((n,n),Image.LANCZOS),float)/255
    save("sigil_"+name,np.clip(a*.98+g*.34,0,1)*(np.hypot(*(np.mgrid[0:n,0:n]-(n-1)/2))<n/2-1))
# the clock of TimeMagicLayer drawn again, four times as sharp: rim, twelve numerals, minute marks between two thin circles
s=Sigil(); s.circle(.985,11); s.circle(.705,5); s.circle(.615,3)
for i in range(60):
    k=i%5==0; x,y=s.p(tau*i/60,.70); u,v=s.p(tau*i/60,.625 if k else .66); s.d.line([(x,y),(u,v)],fill=255,width=15 if k else 6)
f=ImageFont.truetype(FT,int(.30*C))
for i,t in enumerate(ROM):
    x0,y0,x1,y1=f.getbbox(t); g=Image.new('L',(x1-x0+8,y1-y0+8),0); ImageDraw.Draw(g).text((4-x0,4-y0),t,font=f,fill=255); g=g.resize((int(min(g.size[0]*.80,.34*C)),int(.200*C)),Image.LANCZOS)
    g=g.rotate(-30*i,expand=True,resample=Image.BICUBIC); x,y=s.p(tau*i/12,.838); s.im.paste(255,(int(x-g.size[0]/2),int(y-g.size[1]/2)),g)
s.d=ImageDraw.Draw(s.im); big(s,"clock",512,True)
# the ribbon of TimeMagicLayer drawn again: pale band, blue numerals XII to XI in order, a blue line along both edges
H,WW=64,1024; im=Image.new('L',(WW*2,H*2),236); q=ImageDraw.Draw(im); [q.rectangle([0,y,WW*2,y+9],fill=84) for y in (0,H*2-10)]
f=ImageFont.truetype(FT,104); G2=[]
for t in ROM: x0,y0,x1,y1=f.getbbox(t); g=Image.new('L',(x1-x0,y1-y0),0); ImageDraw.Draw(g).text((-x0,-y0),t,font=f,fill=255); G2.append(g.resize((int(g.size[0]*.82),76),Image.LANCZOS))
gap=(WW*2-sum(g.size[0] for g in G2))/12; x=gap/2
for g in G2: im.paste(66,(int(x),26),g); x+=g.size[0]+gap
save("numerals",np.asarray(im.resize((WW,H),Image.LANCZOS),float)/255)
# the ribbon as in the anime (ep. 26, 91): pale blue, white numerals big and small, high and low, C D L M among them, a thin dark line along both edges. One tile is 16 widths long
H,WW=64,1024; im=Image.new('L',(WW*2,H*2),0); q=ImageDraw.Draw(im); q.rectangle([0,4,WW*2,H*2-5],fill=138); [q.rectangle([0,y,WW*2,y+5],fill=66) for y in (4,H*2-10)]
ROW=[("C",.62,.1),("VII",.40,-.45),("I",.78,0),("VII",.40,.42),("L",.48,-.36),("X",.84,.06),("IV",.46,-.40),("II",.50,0),("C",.52,.32),("VII",.90,-.02),("VI",.52,.36),("I",.52,-.30),("XII",.90,.04),("V",.50,-.38),("D",.66,.16),("V",.84,-.06),("M",.50,.34),("IX",.86,0),("IV",.48,.34),("III",.66,-.1),("VII",.46,-.02),("L",.76,.06),("VI",.44,-.40),("IX",.50,.30)]
G2=[]
for t,k,up in ROW:
    f=ImageFont.truetype(FT,int(150*k)); x0,y0,x1,y1=f.getbbox(t); g=Image.new('L',(x1-x0,y1-y0),0); ImageDraw.Draw(g).text((-x0,-y0),t,font=f,fill=255); G2.append((g.resize((max(6,int(g.size[0]*.80)),g.size[1]),Image.LANCZOS),up))
gap=(WW*2-sum(g.size[0] for g,_ in G2))/len(G2); x=gap/2; print("gap",gap)
for g,up in G2: y=H+up*46-g.size[1]/2; y=max(14,min(H*2-14-g.size[1],y)); im.paste(255,(int(x),int(y)),g); x+=g.size[0]+gap
save("numerals_anime",np.asarray(im.resize((WW,H),Image.LANCZOS),float)/255)
# the seal: the six-pointed star of the present seal circle with a small ring on every point, tight script, a keyhole in the middle
LOCKS=[[[(-.6,.9),(.6,.9),(.6,-.1),(-.6,-.1),(-.6,.9)],[(0,-.1),(0,-.9)]],[[(-.7,.8),(.7,-.8)],[(.7,.8),(0,0)],[(-.7,-.3),(-.7,-.9),(-.1,-.9)]],[[(0,.9),(.7,.1),(0,-.6),(-.7,.1),(0,.9)],[(-.4,-.9),(.4,-.9)]],[[(-.7,.9),(-.7,-.9)],[(-.7,.5),(.7,.5),(.7,-.9)],[(0,0),(0,-.5)]],[[(-.7,.8),(.7,.8),(-.7,-.8),(.7,-.8)],[(0,.3),(0,-.3)]]]
s=Sigil(); s.circle(.985,9); s.circle(.935,3); s.circle(.825,6); s.ticks(72,.945,.975,4); s.sat(6,.90,46,lambda x,y,a,i:(s.oval(x,y,26,4),s.oval(x,y,9,4,255))); G(24,LOCKS,38,s); s.circle(.585,6); s.poly(3,.575,0,1,9); s.poly(3,.575,np.pi,1,9); s.circle(.325,5)
s.d.ellipse([C-.29*C,C-.29*C,C+.29*C,C+.29*C],fill=0); s.circle(.29,3); s.poly(4,.27,0,1,4); s.poly(4,.27,tau/8,1,4); s.d.ellipse([C-.15*C,C-.15*C,C+.15*C,C+.15*C],fill=0,outline=255,width=6)
s.oval(C,C-.035*C,.052*C,4,255); s.d.polygon([(C-.022*C,C-.01*C),(C+.022*C,C-.01*C),(C+.042*C,C+.10*C),(C-.042*C,C+.10*C)],fill=255); big(s,"seal",384,False)
# the rune band: the same script between two double lines, light on nothing
im=Image.new('L',(1024,128),0); q=ImageDraw.Draw(im); [q.rectangle([0,y,1024,y+h],fill=255) for y,h in ((4,6),(16,2),(118,6),(110,2))]
for i in range(16):
    cx=(i+.5)*64; [q.line([(cx+X*22,64-Y*32) for X,Y in st],fill=255,width=7,joint='curve') for st in LOCKS[(i*3)%5]]; q.ellipse([i*64-4,60,i*64+4,68],fill=255)
A=np.asarray(im.resize((512,64),Image.LANCZOS),float)/255; g=np.asarray(im.filter(ImageFilter.GaussianBlur(9)).resize((512,64),Image.LANCZOS),float)/255; save("runes_seal",np.clip(A*.98+g*.4,0,1))
