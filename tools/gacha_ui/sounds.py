# Every sound of the Gacha menu, made here from sine waves and noise (no samples, no outside service). python3 sounds.py -> assets/anime_multiverse/sounds/gacha/*.ogg. All of it is in D major, so cues fit over the music.
import os,subprocess,sys
import numpy as np
SR=44100; OUT=os.path.dirname(os.path.abspath(__file__))+"/../../src/main/resources/assets/anime_multiverse/sounds/gacha/"; R=np.random.RandomState(7)
N={n:i for i,n in enumerate("C C# D D# E F F# G G# A A# B".split())}
def hz(n): return 440*2**((N[n[:-1]]+12*(int(n[-1])+1)-69)/12)
def buf(s): return np.zeros((int(s*SR),2))
def add(b,at,x,g=1.0,pan=0.0,wrap=False):       # pan -1..1; wrap: the tail runs over into the start of the loop
    i=int(at*SR); st=x if x.ndim==2 else np.stack([x*np.sqrt((1-pan)/2),x*np.sqrt((1+pan)/2)],1)
    if wrap: np.add.at(b,(np.arange(i,i+len(st))%len(b)),st*g)
    else: e=min(len(b),i+len(st)); b[i:e]+=st[:max(0,e-i)]*g
def T(d): return np.arange(int(d*SR))/SR
def env(t,a,d,s=0.0): return np.clip(t/a,0,1)*np.maximum(np.exp(-np.maximum(t-a,0)/d),s)
def bell(f,d=1.6,b=1.0): t=T(d); e=np.clip((d-t)/.08,0,1); return e*env(t,.003,d*.24)*(np.sin(2*np.pi*f*t)+.42*b*np.sin(2*np.pi*f*2.0*t)*np.exp(-t*5)+.22*b*np.sin(2*np.pi*f*3.01*t)*np.exp(-t*8)+.13*b*np.sin(2*np.pi*f*5.43*t)*np.exp(-t*14))
def harp(f,d=1.4): t=T(d); return np.clip((d-t)/.1,0,1)*env(t,.004,d*.22)*sum(np.sin(2*np.pi*f*k*t)*np.exp(-t*k*1.8)/k**1.35 for k in range(1,7))
def pad(f,d,a=.9,r=1.2,h=5,det=(0,-3.1,3.4)): t=T(d); e=np.clip(t/a,0,1)**1.4*np.clip((d-t)/r,0,1)**1.4; L=sum(np.sin(2*np.pi*f*k*2**(c/1200)*t+c+k)/k**1.75 for c in det for k in range(1,h+1)); Q=sum(np.sin(2*np.pi*f*k*2**(-c/1200)*t+c*2+k)/k**1.75 for c in det for k in range(1,h+1)); return np.stack([L,Q],1)*e[:,None]/3
def choir(f,d,a=.15,r=.9):       # a soft "ah": partials shaped by three vowel bands, with vibrato
    t=T(d); ph=2*np.pi*f*t+.03*f/5*np.sin(2*np.pi*5.1*t)*np.clip(t*2,0,1); o=0
    for k in range(1,18): q=f*k; o=o+np.sin(ph*k+k)*sum(g*np.exp(-((q-c)/w)**2) for c,w,g in ((760,190,1),(1180,210,.62),(2650,330,.22)))/k**.35
    return o*np.clip(t/a,0,1)*np.clip((d-t)/r,0,1)*.8
def brass(f,d,a=.05,r=.5): t=T(d); return sum(np.sin(2*np.pi*f*k*t+.3*k)*np.clip(1-np.exp(-t*(22-k*1.6)),0,1)/k**1.15 for k in range(1,11))*np.clip(t/a,0,1)*np.clip((d-t)/r,0,1)*.7
def noise(d): return R.randn(int(d*SR))
def band(x,lo,hi): X=np.fft.rfft(x); f=np.fft.rfftfreq(len(x),1/SR); return np.fft.irfft(X*np.exp(-(np.log(np.maximum(f,1)/np.sqrt(lo*hi))/np.log(hi/lo)*2)**2),len(x))
def sweep(d,f0,f1,w=.7,n=36):          # noise whose colour glides from f0 to f1
    o=np.zeros(int(d*SR)); x=noise(d); t=np.linspace(0,1,len(o)); 
    for i in range(n): c=f0*(f1/f0)**(i/(n-1)); o+=band(x,c*2**-w,c*2**w)*np.clip(1-np.abs(t*(n-1)-i)/1.6,0,1)
    return o/np.abs(o).max()
def boom(d=1.4,f0=120,f1=38): t=T(d); f=f1+(f0-f1)*np.exp(-t*16); return np.sin(2*np.pi*np.cumsum(f)/SR)*np.exp(-t*3.6/d*1.3)+.25*band(noise(d),60,500)*np.exp(-t*20)*3
def reverb(b,s=2.2,wet=.3,loop=False,bright=5200):
    t=T(s); ir=np.stack([band(noise(s),180,bright) for _ in range(2)],1)*np.exp(-t*5.2/s)[:,None]*np.clip(t/.012,0,1)[:,None]; ir/=np.sqrt((ir**2).sum(0)); n=len(b) if loop else len(b)+len(ir)
    if loop: q=np.zeros((n,2)); np.add.at(q,np.arange(len(ir))%n,ir); ir=q
    return np.fft.irfft(np.fft.rfft(b,n,axis=0)*np.fft.rfft(ir,n,axis=0),n,axis=0)[:len(b)]*wet+b
def save(name,b,peak=.8,q=3):
    b=b-b.mean(0); b=b/np.abs(b).max()*peak
    p=subprocess.Popen(["ffmpeg","-y","-loglevel","error","-f","f32le","-ar",str(SR),"-ac","2","-i","-","-map_metadata","-1","-fflags","+bitexact","-flags:a","+bitexact","-c:a","libvorbis","-q:a",str(q),OUT+name+".ogg"],stdin=subprocess.PIPE); p.communicate(b.astype("<f4").tobytes()); print(name,round(len(b)/SR,2),"s",os.path.getsize(OUT+name+".ogg")//1024,"KB")
def shimmer(b,at,d,notes,g=.12,n=26,wrap=False):
    for i in range(n): add(b,at+d*(i/n)**.9+R.rand()*.03,bell(hz(notes[R.randint(len(notes))]),.7,.4),g*(1-.6*i/n)*(.5+.5*R.rand()),R.rand()*1.6-.8,wrap)
HI="D6 E6 F#6 A6 B6 D7 E7".split()
# ---------------------------------------------------------------- the music: 20 bars of 4/4 at 72, calm; chords in long pads, a music-box line on top, a harp underneath
def music():
    bt=60/72; bar=4*bt; CH=[("D3 A3 E4 F#4","D2"),("B2 F#3 A3 D4","B1"),("G2 D3 B3 F#4","G1"),("A2 E3 B3 D4","A1"),("D3 A3 C#4 F#4","D2"),("F#2 C#3 A3 E4","F#1"),("G2 D3 A3 B3","G1"),("E3 B3 D4 G4","E2"),("B2 F#3 C#4 D4","B1"),("G2 D3 F#3 B3","G1"),("D3 A3 E4 F#4","D2"),("A2 E3 A3 C#4","A1"),("G2 D3 B3 E4","G1"),("A2 E3 C#4 E4","A1"),("B2 F#3 A3 D4","B1"),("E3 B3 D4 F#4","E2"),("G2 D3 A3 B3","G1"),("G2 E3 A#3 D4","G1"),("D3 A3 E4 F#4","D2"),("A2 E3 B3 D4","A1")]
    MEL=["F#5:1.5 E5:.5 D5:1 A5:1","B5:2 A5:1 F#5:1","G5:1.5 F#5:.5 D5:2","E5:3 -:1","A5:1.5 B5:.5 C#6:1 A5:1","F#5:2 E5:1 C#5:1","D5:1 B5:1 A5:1.5 G5:.5","F#5:1 E5:3","D6:1.5 C#6:.5 B5:1 F#5:1","G5:1 A5:1 B5:2","A5:1.5 F#5:.5 D5:1 E5:1","E5:2 C#5:1 E5:1","B5:1 D6:1 E6:1.5 D6:.5","C#6:2 A5:2","B5:1 A5:1 F#5:2","G5:1 F#5:1 D5:2","B5:1.5 A5:.5 G5:1 D5:1","A#5:1 G5:1 D5:2","F#5:3 E5:1","E5:1 D5:1 -:2"]
    b=buf(bar*len(CH)); W=True
    for i,(c,bs) in enumerate(CH):
        at=i*bar; ns=c.split()
        for j,n in enumerate(ns): add(b,at-.35+bar*0 if i else len(b)/SR-.35,pad(hz(n),bar+1.3),.105,0,W)
        add(b,at,pad(hz(bs),bar+.6,a=.25,h=3),.17,0,W)
        ar=[ns[0],ns[1],ns[2],ns[3],ns[2],ns[3],ns[1],ns[2]]
        for j,n in enumerate(ar): add(b,at+j*bt/2+R.rand()*.012,harp(hz(n)*2,1.7),.055+.02*(j==0),-.45+.9*(j%4)/3,W)
        p=0
        for m in MEL[i].split():
            n,l=m.split(":"); l=float(l)
            if n!="-": add(b,at+p*bt+R.rand()*.01,bell(hz(n),2.6,.7),.15,.15,W); add(b,at+p*bt+bt*.75,bell(hz(n),1.6,.4),.035,-.6,W)
            p+=l
        if i%4==3: shimmer(b,at+bt*2,bt*1.8,HI,.03,10,W)
        if i>=8 and i<16: add(b,at,choir(hz(ns[2]),bar+.8,a=1.1,r=1.4),.030,-.3,W); add(b,at,choir(hz(ns[3]),bar+.8,a=1.3,r=1.4),.026,.3,W)
    save("menu_music",reverb(b,3.4,.42,True,4200),.62,2)
# ---------------------------------------------------------------- the cues, second try (owner, 2025-12-25: the first ones "get annoying very fast"): felt piano, harp and soft pads only, low and quiet, no hiss, no horns,
# no thumps; common wins are one or two small notes in three versions, only the rare ones are a moment
def low(b,fc):          # rolls the top off, so nothing is sharp
    X=np.fft.rfft(b,axis=0); f=np.fft.rfftfreq(len(b),1/SR); return np.fft.irfft(X/np.sqrt(1+(f/fc)**6)[:,None],len(b),axis=0)
def felt(f,d=1.6): t=T(d); return np.clip((d-t)/.15,0,1)*np.clip(t/.009,0,1)*sum(np.sin(2*np.pi*f*k*(1+.0002*k*k)*t)*np.exp(-t*(2.0+1.5*k)/d*1.5)/k**1.9 for k in range(1,6))
def cue(d,f,wet=.35,s=2.0,peak=.5,fc=2600): b=buf(d); f(b); b=low(reverb(b,s,wet,False,2600),fc); n=int(min(.5,d*.35)*SR); b[-n:]*=np.linspace(1,0,n)[:,None]**1.5; return b,peak
def seq(b,notes,step,g=.4,d=1.6,at=0,f=felt,up=0.0):
    ns=notes.split()
    for i,n in enumerate(ns): add(b,at+i*step,f(hz(n),d),g*(1+up*i/max(1,len(ns)-1)),(-.35+.7*i/max(1,len(ns)-1)))
def chord(b,at,notes,d,g=.12,a=.25,r=1.2): ns=notes.split(); [add(b,at,pad(hz(n),d,a=a,r=r,h=3),g) for n in ns]
def C_tab(b): add(b,0,felt(hz("A4"),.5),.5)
def C_open(b): seq(b,"D4 A4 E5 F#5",.09,.30,1.6,f=harp); chord(b,0,"D3 A3",1.9,.10,.4,1.1)
def C_spin(b): seq(b,"D4 F#4 A4 B4 D5 E5 F#5 A5",.125,.16,1.2,f=harp,up=.7); chord(b,0,"D3 A3",2.0,.13,.9,.9); chord(b,1.05,"D3 A3 D4 F#4",1.9,.13,.12,1.5)      # a harp run that climbs with the star, a warm chord as the gate opens
def C_star(b): chord(b,0,"D3 A3",3.1,.12,1.1,1.0); chord(b,.5,"E4 F#4",2.6,.05,1.2,1.0); [add(b,at,harp(hz(n),1.3),.075,p) for at,n,p in ((.25,"F#5",.5),(.95,"D5",.1),(1.6,"B4",-.2),(2.2,"A4",-.4))]      # one long breath, four falling notes
def C_step(b): add(b,0,felt(hz("D5"),1.1),.45); add(b,.02,felt(hz("A4"),1.1),.25)
def C_land(b): chord(b,0,"D3 A3 D4",1.9,.16,.06,1.5); add(b,0,felt(hz("D4"),1.6),.25)
def C_flip(b): t=T(.22); add(b,0,band(noise(.22),350,1500)*np.sin(np.pi*t/.22)**2,.5)
def small(ns): return lambda b: seq(b,ns,.10,.42,1.0)
def C_sssr(ns): return lambda b: (seq(b,ns,.10,.34,1.6),chord(b,.1,"D3 A3 F#4",1.9,.09,.3,1.2))
def C_ur(b): seq(b,"D4 A4 D5 F#5 A5",.12,.30,1.9,f=harp); seq(b,"D4 F#4 A4",.0,.20,2.2,.6); chord(b,.45,"D3 A3 D4 F#4",2.4,.13,.35,1.4)
def C_sur(b): seq(b,"D4 A4 D5 E5 F#5 A5",.12,.28,2.0,f=harp); seq(b,"G3 B3 D4",.0,.18,1.4,.72); seq(b,"D4 F#4 A4 D5",.0,.18,2.4,1.45); chord(b,.6,"G2 D3 B3",1.2,.12,.3,.6); chord(b,1.4,"D3 A3 D4 F#4",2.6,.13,.3,1.6); add(b,1.4,choir(hz("A4"),2.4,.5,1.4),.035,-.3); add(b,1.4,choir(hz("D4"),2.4,.5,1.4),.035,.3)
def C_ex(b):
    seq(b,"D4 A4 D5 E5 F#5 A5",.13,.26,2.0,f=harp)
    for at,ns in ((.85,"G3 B3 D4 A4"),(1.7,"A3 C#4 E4 B4"),(2.55,"B3 D4 F#4 C#5"),(3.4,"D3 A3 D4 F#4 A4")): seq(b,ns,.03,.19,2.2,at); chord(b,at-.05,ns,1.5 if at<3 else 3.0,.085,.3,.8 if at<3 else 1.9); add(b,at,choir(hz(ns.split()[-2]),1.4 if at<3 else 2.8,.4,.8 if at<3 else 1.6),.035)
    seq(b,"D5 F#5 A5 D6",.16,.14,2.2,3.7,f=harp)
CUES=dict(tab=(C_tab,.6,.2,.8,.22),open=(C_open,2.4,.4,2,.32),spin=(C_spin,3.2,.4,2,.42),star=(C_star,3.4,.4,1.8,.30),step=(C_step,1.3,.35,1.4,.26),land=(C_land,2.2,.35,2,.36),flip=(C_flip,.35,.1,.5,.14),
    win_low_1=(small("A4"),1.0,.3,1.2,.22),win_low_2=(small("F#4"),1.0,.3,1.2,.22),win_low_3=(small("B4"),1.0,.3,1.2,.22),win_sr_1=(small("D5 A4"),1.3,.33,1.4,.27),win_sr_2=(small("F#4 A4"),1.3,.33,1.4,.27),win_sr_3=(small("B4 D5"),1.3,.33,1.4,.27),
    win_ssr_1=(small("D4 A4 D5"),1.7,.35,1.6,.32),win_ssr_2=(small("F#4 A4 E5"),1.7,.35,1.6,.32),win_ssr_3=(small("B4 A4 D5"),1.7,.35,1.6,.32),win_sssr_1=(C_sssr("D4 F#4 A4 E5"),2.4,.38,1.8,.38),win_sssr_2=(C_sssr("A4 D5 B4 F#5"),2.4,.38,1.8,.38),
    win_ur=(C_ur,3.4,.4,2.2,.46),win_sur=(C_sur,4.4,.42,2.6,.50),win_ex=(C_ex,6.6,.44,3.0,.52))
if __name__=="__main__":
    os.makedirs(OUT,exist_ok=True)
    for n,(f,d,wet,s,pk) in CUES.items():
        if len(sys.argv)<2 or n in sys.argv[1:] or "cues" in sys.argv[1:]: b,p=cue(d,f,wet,s,pk); save(n,b,p)
    if len(sys.argv)<2 or "music" in sys.argv[1:]: music()
