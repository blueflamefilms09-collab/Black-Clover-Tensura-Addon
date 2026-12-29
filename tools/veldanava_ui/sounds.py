# Every sound of the Veldanava hall, made here from sine waves and noise (no samples, no outside service), with the helpers of the Gacha sounds. python3 tools/veldanava_ui/sounds.py [name ...] -> sounds/veldanava/*.ogg. Low and quiet: a stone hall
# at night, a big calm animal in it. The music is in D minor, so choose, gift and refuse fit over it.
import os,sys
sys.path.insert(0,os.path.join(os.path.dirname(os.path.abspath(__file__)),"..","gacha_ui"))
import sounds as S
from sounds import *
S.OUT=os.path.join(os.path.dirname(os.path.abspath(__file__)),"..","..","src","main","resources","assets","anime_multiverse","sounds","veldanava","")
def hump(d,a,p=1.6): t=T(d)/d; return np.where(t<a,(t/a)**p,np.clip((1-t)/(1-a),0,1)**p)
def air(d,lo,hi,a=.35,p=1.6): x=band(noise(d),lo,hi); return x/np.abs(x).max()*hump(d,a,p)
def rough(d,rate,deep=.5): return 1-deep+deep*np.abs(np.sin(np.pi*rate*T(d)+1.5*np.sin(T(d)*3)))
def growl(d,f=46): t=T(d); w=f*(1+.05*np.sin(t*4)); ph=2*np.pi*np.cumsum(w)/SR; return sum(np.sin(ph*k+k)/k**1.1 for k in range(1,9))*rough(d,23,.45)*hump(d,.4)*.35
def rumble(b): add(b,0,air(3.0,28,110,.3),.9); add(b,.15,growl(2.6,41),.5); add(b,0,boom(1.6,70,34),.35)
def candle(b): add(b,0,air(.32,500,2200,.15,2),.4); add(b,.03,felt(hz("A5"),.7),.10)
def wing(b): add(b,0,air(1.05,60,420,.42),1,-.25); add(b,.06,air(.95,60,380,.42),.9,.25); add(b,.42,boom(.6,70,40),.18)
def flutter(b): [add(b,i*.13,air(.24,110,700,.4),.7-.08*i,-.4 if i%2 else .4) for i in range(5)]
def breath(b): add(b,0,air(1.9,110,620,.32),.55); add(b,.1,growl(1.7,52),.6)
def tap(b): t=T(.09); add(b,0,band(noise(.09),900,3000)*np.exp(-t*75)*3,.5); add(b,0,np.sin(2*np.pi*300*t)*np.exp(-t*60),.5); add(b,0,np.sin(2*np.pi*130*t)*np.exp(-t*45),.35)
def sneeze(b): add(b,0,air(.42,250,1300,.8,2),.22); add(b,.44,air(.75,140,1500,.05,2.2),1); add(b,.44,growl(.6,64),.5)
def stand(b): add(b,0,air(.75,70,420,.5)*rough(.75,17,.6),.7); add(b,.60,boom(.5,95,48),.42); add(b,.74,boom(.45,95,50),.26)
def hover(b): add(b,0,felt(hz("A4"),.6),.4)
def choose(b): seq(b,"D4 A4",.08,.36,1.5,f=harp); add(b,.05,felt(hz("F5"),1.4),.18)
def refuse(b): add(b,0,felt(hz("F3"),1.4),.4); add(b,.16,felt(hz("D3"),1.6),.45)
def gift(b):
    seq(b,"D4 F4 A4 C5 E5 A5",.15,.24,1.9,f=harp,up=.4); chord(b,.2,"D3 A3",2.0,.12,.7,.9); chord(b,1.25,"A#2 F3 D4 A4",2.4,.12,.25,1.6); add(b,1.25,choir(hz("D4"),2.4,.5,1.5),.05,-.25); add(b,1.3,choir(hz("A4"),2.4,.6,1.5),.04,.25); add(b,.1,growl(1.6,44),.10)
CUES=dict(rumble=(rumble,3.4,.35,2.4,.55,900),candle=(candle,1.0,.3,1.2,.20,2600),wing=(wing,1.7,.35,1.8,.50,1400),flutter=(flutter,1.3,.3,1.2,.30,1800),breath=(breath,2.6,.35,2,.36,1500),tap=(tap,.5,.25,.9,.22,3200),sneeze=(sneeze,1.9,.32,1.6,.42,2200),
    stand=(stand,1.7,.35,1.6,.36,1600),hover=(hover,.7,.2,.8,.14,2600),choose=(choose,1.8,.38,1.8,.30,2600),refuse=(refuse,1.9,.38,1.8,.30,1800),gift=(gift,4.0,.42,2.6,.48,2600))
def music():        # 16 bars of 4/4 at 58: long low chords, a few felt notes far apart, a distant choir, wind through the broken wall
    bt=60/58; bar=4*bt; CH="D2:D3:A3:F4 D2:D3:A3:E4 A#1:D3:F3:A3 A#1:F3:A3:D4 G1:D3:G3:A#3 G1:D3:A#3:C4 A1:E3:A3:D4 A1:E3:A3:C#4 D2:D3:F3:A3 C2:E3:G3:C4 A#1:D3:F3:C4 F1:C3:F3:A3 G1:D3:F3:A#3 E2:D3:G3:A#3 A1:E3:A3:D4 A1:E3:G3:C#4".split()
    MEL=["A4:0 D5:2","F5:0 E5:2.5","D5:1","A4:0 C5:2","A#4:0 D5:2","G4:1.5","E5:0 D5:2","C#5:1","D5:0 F5:1 A5:2","G5:0 E5:2","F5:.5 D5:2.5","C5:1","D5:0 A#4:2","G4:0 A#4:1 D5:2","E5:0","C#5:0 E4:2.5"]
    b=buf(bar*len(CH)); L=len(b)/SR
    for i,c in enumerate(CH):
        ns=c.split(":"); at=i*bar
        for n in ns[1:]: add(b,(at-.8)%L,pad(hz(n),bar+2.2,a=1.6,r=1.9,h=3),.10,0,True)
        add(b,at%L,pad(hz(ns[0]),bar+1.0,a=.8,r=1.4,h=4),.17,0,True)
        for m in MEL[i].split(): n,p=m.split(":"); at2=at+float(p)*bt; add(b,at2%L,felt(hz(n),3.6),.17,.2,True); add(b,(at2+bt*1.5)%L,felt(hz(n),2.6),.045,-.6,True)
        if i%8>=4: add(b,(at-.4)%L,choir(hz(ns[2]),bar+1.6,a=1.8,r=2),.022,-.35,True); add(b,(at-.4)%L,choir(hz(ns[3]),bar+1.6,a=2,r=2),.018,.35,True)
    n=len(b); w=np.stack([band(R.randn(n),140,700) for _ in range(2)],1); w/=np.abs(w).max(); t=np.arange(n)/n*2*np.pi; b+=w*(.075*(1.2+np.sin(3*t)+.6*np.sin(7*t+1)))[:,None]      # whole turns only, so the loop closes
    save("music",reverb(b,3.8,.45,True,3400),.6,1)
if __name__=="__main__":
    os.makedirs(S.OUT,exist_ok=True); want=sys.argv[1:]
    for n,(f,d,wet,s,pk,fc) in CUES.items():
        if not want or n in want: b,p=cue(d,f,wet,s,pk,fc); save(n,b,p)
    if not want or "music" in want: music()
