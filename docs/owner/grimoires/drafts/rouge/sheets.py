from r import *
import sys
from PIL import Image,ImageDraw,ImageFont
V=[('front',0),('side',90),('back',180),('three-quarter',35)]
man=lambda k,at=(0,0,0),turn=0:dict(geo=O+'/shots/man.geo.json',tex=O+'/shots/man.png',scale=k,turn=turn,at=list(at))
J=[]; S=[430,430]
def j(n,m,cam,day=0,s=S,sam=14): J.append(dict(out=f'{O}/shots/s_{n}.png',size=list(s),samples=sam,day=day,cam=cam,models=m))
for v,a in V:
    j('old_'+v,[old(a,.72)],[[0,-22,7.5],[0,0,4.6],50]); j('girl_'+v,[girl(a,.27)],[[0,-22,7],[0,0,4.6],50]); j('new_'+v,[cat('sit',.4,a)],[[0,-22,7.5],[0,0,4.6],50]); j('stand_'+v,[cat('idle',.3,a)],[[0,-22,7.5],[0,0,5.2],43])
K=.42; sh=lambda s:[K*s*6,.0,K*24]
j('d1',[cat('sit',.4,30)],[[0,-22,7.5],[0,0,4.6],50],1); j('d2',[cat('walk',.2,60)],[[0,-22,7.5],[0,0,5.2],43],1); j('d3',[cat('cast_big',1.3,50)],[[0,-22,7.5],[0,0,4.6],50],1); j('d4',[cat('sleep',1,35)],[[0,-22,9],[0,0,3],50],1)
j('s1',[man(K,turn=-20),cat('sit',.4,-10,k=K*.28,at=[2.4,-.86,sh(1)[2]])],[[0,-26,9],[0,0,7],56],0,(430,430)); j('s2',[man(K,turn=-20),cat('sit',.4,-10,k=K*.28,at=[2.4,-.86,sh(1)[2]])],[[2,-26,13],[1.7,0,11.3],150],0,(430,430)); j('s3',[man(K,turn=200),cat('sit',.4,190,k=K*.28,at=[-2.4,.86,sh(1)[2]])],[[0,-26,13],[-1.2,0,11.3],130],1,(430,430)); j('s4',[cat('sit',.4,30,at=(-6,0,0)),cat('sit',.4,30,lod='_lod1'),cat('sit',.4,30,at=(6,0,0),lod='_lod2')],[[0,-26,7.5],[0,0,4.4],46],0,(430,430))
def compose():
    f=lambda z:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',z); I=lambda n:Image.open(f'{O}/shots/s_{n}.png').convert('RGB'); s=S[0]
    def page(rows,p,title):
        W=Image.new('RGB',(4*s+50,70+len(rows)*(s+44)),(14,14,18)); d=ImageDraw.Draw(W); d.text((14,16),title,font=f(30),fill=(240,232,220))
        for r,(cap,ns) in enumerate(rows):
            y=70+r*(s+44); d.text((14,y+6),cap,font=f(20),fill=(236,190,110))
            for c,n in enumerate(ns): W.paste(I(n),(10+c*(s+10),y+36))
        W.save(p,quality=93)
    v=[a for a,_ in V]
    page([('BEFORE 1: the original cat (0.49), still used on the ground',['old_'+a for a in v]),('BEFORE 2: today on the head (arc_rouge, a cat girl on two legs)',['girl_'+a for a in v]),('AFTER: the original cat, upgraded, sitting',['new_'+a for a in v]),('AFTER: standing',['stand_'+a for a in v])],O+'/SHEET_ROUGE.jpg','ROUGE: before and after')
    page([('In daylight: sit, walk, touching the thread, sleep',['d1','d2','d3','d4']),('On a shoulder at game size, close, from behind; and the near, middle and far model',['s1','s2','s3','s4'])],O+'/SHEET_ROUGE_2.jpg','ROUGE: daylight and size')
if __name__=='__main__':
    if len(sys.argv)>1: J=[x for x in J if any(a in x['out'] for a in sys.argv[1:])]
    run(J,'sheet'); compose()
