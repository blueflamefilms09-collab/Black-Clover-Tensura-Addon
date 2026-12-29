"""our own sigils, with the followers' pen (magic_textures.py up to its first sigil)"""
import sys; src=open('magic_textures.py').read(); a=src.index("w1, w2 = fbm"); b=src.index("# ---- the signs"); c=src.index("s = Sign(); s.circle(.96, 10)"); d=src.index("# ---- the casting sigils"); e=src.index("# heaven: an archer")
sys.argv=['x','tex']; exec(src[:a]+src[b:c]+src[d:e])
STARS=[[[(0,.9),(0,-.9)],[(-.8,0),(.8,0)]],[[(-.7,-.8),(0,.9),(.7,-.8),(-.8,.3),(.8,.3),(-.7,-.8)]],[arc(0,0,.7,.6,5.7),[(.3,.9),(.8,.5)]],[[(0,.9),(.5,0),(0,-.9),(-.5,0),(0,.9)]],[arc(0,.3,.5,0,tau),[(0,-.2),(0,-1)],[(-.5,-.7),(.5,-.7)]]]
# the falling star: five small stars on the ring with a trail behind each, a star of five drawn in one line in the middle
s=Sigil(); s.circle(.975,5); s.circle(.825,6); [s.arc(.90,tau*i/5+.16,tau*(i+1)/5-.20,9) for i in range(5)]; [s.arc(.935,tau*i/5+.2,tau*i/5+.75,4) for i in range(5)]
def st5(x,y,m,t,w=0): s.d.polygon([(x+np.sin(t+tau*k/10)*m*(1 if k%2==0 else .42),y-np.cos(t+tau*k/10)*m*(1 if k%2==0 else .42)) for k in range(10)],fill=255)
s.sat(5,.90,52,lambda x,y,a,i:st5(x,y,40,a)); G(15,STARS,46,s); s.circle(.585,5); s.poly(5,.57,0,2,9); s.poly(5,.575,0,1,4); s.poly(5,.215,np.pi,2,5); st5(C,C,34,0); s.save("star")
# the watching thorn: two briar stems wound round each other with thorns, in the middle an open eye with a slit
s=Sigil()
for p in (0,np.pi):
    f=lambda q:(q*tau,.90+.04*np.sin(q*tau*7+p)); s.curve(f,400,9)
    for i in range(21):
        q=(i+.3)/21; A,K=f(q); o=1 if i%2 else -1; s.fill([(A-.035,K),(A+.035,K),(A+.05,K+.075*o)])
EYES=[[[(-.9,0),(-.4,.5),(.4,.5),(.9,0),(.4,-.5),(-.4,-.5),(-.9,0)],[(0,.35),(0,-.35)]],[[(0,-.9),(0,.9)],[(0,.1),(.7,.6)],[(0,-.4),(-.7,.1)]],[arc(0,0,.6,.5,5.8),[(0,.1),(0,-.1)]],[[(-.7,.7),(0,-.8),(.7,.7)],[(-.2,.5),(.2,.5)]]]
G(14,EYES,48,s); s.circle(.585,5); s.circle(.55,3)
lid=lambda k,sg:[(C+x*C,C+sg*k*C*(1-(abs(x)/.50)**2)**.8) for x in np.linspace(-.50,.50,41)]
s.line(lid(.30,1),9); s.line(lid(.30,-1),9); s.circle(.235,8); [s.line([s.p(tau*i/24,.15),s.p(tau*i/24,.215)],4) for i in range(24)]; s.d.ellipse([C-22,C-100,C+22,C+100],fill=255)
for i in range(-3,4): x=C+i*70; y=.30*C*(1-(abs(i*70/C)/.50)**2)**.8; [s.line([(x,C+g*(y+14)),(x+i*8,C+g*(y+52))],6) for g in (1,-1)]
s.save("thorn")
