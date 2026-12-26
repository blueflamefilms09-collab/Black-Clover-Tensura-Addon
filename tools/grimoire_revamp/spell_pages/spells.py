"""Pictures of single spells for the grimoire pages (samples, NOT in the mod). From the repo's root: python -B tools/grimoire_revamp/spell_pages/spells.py OUT.png  -> a sheet of all drawings (numpy, Pillow, scipy)"""
import sys, math, types, random
import numpy as np
from PIL import Image
R='tools/blender/'
def load(name, fine):
    src=open(R+name+'.py').read()
    if name=='grimoire_designs': src=src.replace('FINE = 2 ','FINE = %d '%fine,1)
    m=types.ModuleType(name); m.__file__=R+name+'.py'; sys.modules[name]=m; exec(compile(src,R+name+'.py','exec'),m.__dict__); return m
sys.path.insert(0,R)
G=load('grimoire_designs',4); P=load('grimoire_plates',4)
from math import pi as PI, sin, cos
bez,arc,TAU,pol=G.bez,G.arc,G.TAU,G.pol
LIT,DIM,PAPER,INK=220,180,240,140
SP={}
def spell(f): SP[f.__name__]=f; return f
def page(*keys):
    """the picture of these spells: MAGIC/page id"""
    def put(f):
        for k in keys: SP[k]=f
        return f
    return put
def mir(pts): return [(-x,y) for x,y in pts]
def flame(p,x,y,a,L,w,bend=.25,v=255,core=True):
    """a licking tongue: root at (x,y), points along a"""
    q=p.at(x,y,a-PI/2)
    A=bez((-w/2,0),(-w*.75,L*.35),(bend*L*.1,L*.55),(bend*L,L),14); B=bez((bend*L,L),(bend*L*.55+w*.35,L*.62),(w*.75,L*.30),(w/2,0),14)
    q.p(A+B,v)
    if core: q.s(bez((0,L*.10),(-w*.12,L*.35),(bend*L*.3,L*.5),(bend*L*.75,L*.78),10),.035,.01,v=0)

@spell
def leo_rugiens(p):
    p=p.at(0,-.04,0,1.08)
    r=random.Random(4)
    for ring,(n,r0,L,w) in enumerate(((17,.50,.62,.34),(13,.42,.42,.30))):                # the mane: two wreaths of flame
        for i in range(n):
            a=PI/2+(i-(n-1)/2)*TAU/(n+.6); up=.5+.5*sin(a); l=L*(.80+.30*up+r.uniform(-.08,.08)); b=.30*(1 if cos(a)<0 else -1)*(1-abs(sin(a))*.5)
            x,y=r0*cos(a),r0*sin(a)*.98
            flame(p,x,y,a,l+.05,w+.07,b,0,False); flame(p,x,y,a,l,w,b,255 if ring else DIM if i%2 else 255,ring==0)
    face=bez((0,.56),(.26,.58),(.44,.42),(.42,.16),12)+bez((.42,.16),(.42,-.10),(.32,-.30),(.26,-.52),12)+bez((.26,-.52),(.18,-.74),(.06,-.78),(0,-.78),8)
    p.p([(x*1.10,y*1.06) for x,y in face]+[(x*1.10,y*1.06) for x,y in mir(face)[::-1]],0); p.p(face+mir(face)[::-1],LIT)
    for f in (1,-1):
        F=lambda pts:[(f*x,y) for x,y in pts]
        p.p(F(bez((.30,.42),(.34,.68),(.52,.70),(.52,.48),10)+[(.42,.30)]),0); p.p(F(bez((.33,.42),(.36,.62),(.48,.63),(.48,.47),10)+[(.41,.33)]),DIM)            # ears
        p.p(F(bez((.09,.10),(.16,.25),(.30,.29),(.39,.24),10)+bez((.39,.24),(.34,.10),(.20,.05),(.09,.10),8)),INK); p.p(F(bez((.135,.115),(.19,.215),(.29,.235),(.35,.215),10)+bez((.35,.215),(.31,.12),(.21,.085),(.135,.115),8)),PAPER); p.d(f*.245,.165,.050,INK); p.d(f*.232,.182,.016,PAPER)      # eyes
        p.p(F([(.055,.20),(.10,.20),(.24,.32),(.42,.37),(.40,.31),(.24,.25),(.10,.12)]),INK)                                                                   # an angry brow
        p.p(F(bez((.42,.10),(.36,.0),(.30,-.10),(.28,-.28),8)+[(.36,-.16),(.41,.0)]),DIM)
        p.s(F([(.07,.16),(.10,-.06)]),.03,v=0); p.p(F(bez((.03,-.17),(.10,-.12),(.27,-.16),(.27,-.30),9)+bez((.27,-.30),(.20,-.37),(.08,-.34),(.02,-.29),9)),PAPER)       # muzzle
        [p.d(f*(.12+.05*k),-.25+.02*(k%2),.013,0) for k in range(3)]
        for k in range(3): p.s(F(bez((.26,-.24-k*.03),(.42,-.22-k*.05),(.52,-.24-k*.08),(.60,-.20-k*.12),8)),.022,.008,v=0)
    p.p([(-.115,-.05),(.115,-.05),(.07,-.14),(0,-.19),(-.07,-.14)],INK); p.p([(-.07,-.068),(-.01,-.068),(-.04,-.095)],PAPER)                                                             # nose
    p.p(bez((-.23,-.33),(-.12,-.40),(.12,-.40),(.23,-.33),12)+bez((.23,-.33),(.20,-.60),(.10,-.68),(0,-.68),8)+bez((0,-.68),(-.10,-.68),(-.20,-.60),(-.23,-.33),8),0)      # the roar
    p.p(bez((-.11,-.60),(-.06,-.49),(.06,-.49),(.11,-.60),8)+[(0,-.655)],DIM)
    for f in (1,-1): p.p([(f*.19,-.35),(f*.12,-.375),(f*.145,-.50)],PAPER); p.p([(f*.16,-.60),(f*.10,-.64),(f*.115,-.52)],PAPER)
    for x in (-.06,0,.06): p.p([(x-.025,-.385),(x+.025,-.385),(x,-.42)],PAPER)
    p.s([(0,.52),(0,.34)],.03,v=0); [p.s([(f*.09,.50),(f*.07,.36)],.025,v=0) for f in (1,-1)]

@spell
def exploding_fireball(p):
    a0=PI*.78                                                                                # the ball comes down to the lower right, its tail behind it
    for k,(da,L,w,o) in enumerate(((.42,1.10,.56,.40),(-.42,1.14,.56,-.40),(.21,1.44,.60,.24),(-.22,1.38,.60,-.22),(0,1.66,.56,0))):
        c=(.34-o*sin(a0)*.6,-.36+o*cos(a0)*.6); flame(p,*c,a0+da*.40,L+.04,w+.08,.10*(1 if da>0 else -1),0,False); flame(p,*c,a0+da*.40,L,w,.10*(1 if da>0 else -1),DIM if k<2 else 255)
    p.d(.36,-.38,.58,0); p.d(.36,-.38,.54,LIT)
    for i in range(3):                                                                       # fire turning in on itself
        a=i*TAU/3+.3; q=p.at(.36,-.38,a); q.t(bez((.48,.02),(.42,.36),(.02,.44),(-.12,.16),16),.22,DIM); q.s(bez((.50,-.04),(.50,.36),(.04,.50),(-.16,.20),14),.03,.012,v=0)
    p.d(.36,-.38,.19,0); p.d(.36,-.38,.155,PAPER); p.star(.36,-.38,.12,6,.5,v=LIT)
    for x,y,r in ((-.42,-.62,.07),(-.68,-.18,.055),(.72,.55,.06),(.98,.28,.05),(-.18,-.92,.05),(-.92,.18,.04)): p.at(x,y,a0-PI/2).drop(0,0,r)
    for a in (-1.30,-.86,-.44,-.04,.34,-1.74): x,y=pol(.66,a); X,Y=pol(.86,a); p.s([(.36+x,-.38+y),(.36+X,-.38+Y)],.05,.01)

@spell
def calidos_brachium(p):
    p=p.at(0,.02,0,.86); q=p.at(.02,.10,-.22)                                                                     # the paw of the lioness, all of fire, coming down with its claws out
    for x,a,L,w,v in ((-.40,4.05,.95,.40,DIM),(.42,5.38,.95,.40,DIM),(-.24,4.42,1.22,.46,255),(.26,5.02,1.22,.46,255),(0,4.72,1.36,.50,LIT)): flame(q,x,-.18,a,L+.05,w+.09,-.10 if x<0 else .10,0,False); flame(q,x,-.18,a,L,w,-.10 if x<0 else .10,v)
    for x,y,a,L,v in ((-.62,.02,2.75,.44,255),(.62,.02,.40,.44,DIM),(-.66,.30,2.45,.36,DIM),(.66,.30,.70,.36,255)): flame(q,x,y,a,L+.04,.34,0,0,False); flame(q,x,y,a,L,.27,0,v)
    palm=bez((-.62,.02),(-.70,-.42),(-.30,-.58),(0,-.56),12)+bez((0,-.56),(.30,-.58),(.70,-.42),(.62,.02),12)+bez((.62,.02),(.60,.44),(-.60,.44),(-.62,.02),16)
    q.p([(x*1.08,y*1.08) for x,y in palm],0); q.p(palm,LIT); q.p(bez((.62,.02),(.70,-.42),(.30,-.58),(0,-.56),12)+bez((0,-.56),(.36,-.46),(.48,-.20),(.50,.20),12),DIM)
    for x,y,a,r in ((-.56,.40,.42,.235),(-.20,.62,.13,.26),(.20,.62,-.13,.26),(.56,.40,-.42,.235)):
        t=q.at(x,y,a); claw=bez((-.085,.16),(-.10,.36),(-.03,.50),(.05,.62),10)+bez((.05,.62),(.09,.46),(.10,.32),(.085,.16),10)
        t.p([(X*1.5,.10+(Y-.10)*1.10) for X,Y in claw],0); t.p(arc(0,0,r+.045,0,TAU,30,1.18),0); t.p(arc(0,0,r,0,TAU,30,1.18),LIT if x<.3 else 255); t.p(claw,PAPER); t.p(claw[10:]+[(.0,.16)],DIM) if x>0 else None
        t.p(arc(0,-.03,r*.50,0,TAU,24,1.2),0); t.p(arc(0,-.03,r*.40,0,TAU,24,1.2),DIM)
    pad=bez((0,.18),(.20,.22),(.30,.02),(.38,-.14),10)+bez((.38,-.14),(.42,-.38),(.16,-.36),(0,-.28),10)
    q.p([(x*1.10,y*1.12) for x,y in pad+mir(pad)[::-1]],0); q.p(pad+mir(pad)[::-1],DIM); q.s(bez((-.22,-.06),(-.14,.08),(-.04,.11),(.04,.10),8),.035,.012,v=PAPER)
    for x,y,r in ((-.92,.72,.05),(.95,.50,.055),(-1.0,-.52,.05),(.92,-.72,.045),(-.52,1.10,.04)): p.drop(x,y,r)

@spell
def sea_dragons_roar(p):
    p=p.at(.04,.02,0,.92)
    spine=bez((-1.02,-.74),(-.30,-1.30),(.86,-1.05),(.80,-.46),26)+bez((.80,-.46),(.74,.02),(-.86,-.28),(-.72,.34),26)[1:]+bez((-.72,.34),(-.64,.66),(-.40,.66),(-.18,.52),14)[1:]
    n=len(spine)
    def band(v,k,lo=0.0):
        L,Rr=[],[]
        for i,(x,y) in enumerate(spine):
            a,b=spine[max(0,i-1)],spine[min(n-1,i+1)]; dx,dy=b[0]-a[0],b[1]-a[1]; l=math.hypot(dx,dy); w=(.05+.20*min(1,i/(n*.75)))*k
            L.append((x-dy/l*w,y+dx/l*w)); Rr.append((x+dy/l*w*(1-lo),y-dx/l*w*(1-lo)))
        p.p(L+Rr[::-1],v)
        return L,Rr
    for i in range(6,n-10,3):                                                                 # the crest of waves down its back
        x,y=spine[i]; a,b=spine[i-1],spine[i+1]; t=math.atan2(b[1]-a[1],b[0]-a[0]); w=.05+.20*min(1,i/(n*.75)); s=1
        flame(p,x-sin(t)*w*.55,y+cos(t)*w*.55,t+PI/2+.60,.25+w*1.05,.25,.3,0,False); flame(p,x-sin(t)*w*.55,y+cos(t)*w*.55,t+PI/2+.60,.20+w*1.0,.19,.3,DIM,False)
    band(0,1.18); L,Rr=band(LIT,1.0)
    for i in range(3,n-3,2):                                                                 # belly rings
        x,y=spine[i]; X,Y=Rr[i]; p.s([(x*.55+X*.45,y*.55+Y*.45),(X,Y)],.028,v=0)
    for i in range(4,n-4,3): x,y=spine[i]; X,Y=L[i]; p.s(arc(x*.5+X*.5,y*.5+Y*.5,.05,.3,2.8,6),.02,v=0)
    h=p.at(-.10,.44,.16,.80)                                                                 # the head, roaring to the right
    for a,x,y,Lh in ((2.62,-.10,.42,.98),(2.90,-.22,.26,.80)): flame(h,x,y,a,Lh+.06,.28,-.22,0,False); flame(h,x,y,a,Lh,.20,-.22,255)                             # horns
    for a,Lh in ((3.35,.66),(3.70,.60),(4.05,.52)): flame(h,-.26,-.06,a,Lh+.05,.30,.12,0,False); flame(h,-.26,-.06,a,Lh,.22,.12,DIM)                                     # the fin of its cheek
    up=bez((-.42,.10),(-.36,.52),(.08,.62),(.34,.46),14)+bez((.34,.46),(.60,.40),(.92,.52),(1.22,.36),12)+bez((1.22,.36),(1.34,.26),(1.26,.12),(1.10,.10),8)+bez((1.10,.10),(.80,.06),(.52,.10),(.26,-.06),12)+[(-.10,-.16),(-.38,-.10)]
    lo=[(-.40,-.02),(.24,-.10)]+bez((.24,-.10),(.44,-.38),(.70,-.44),(1.02,-.40),12)+bez((1.02,-.40),(1.10,-.54),(.86,-.64),(.62,-.62),8)+bez((.62,-.62),(.20,-.60),(-.10,-.46),(-.42,-.20),12)
    def fat(pts,k):
        cx=sum(x for x,_ in pts)/len(pts); cy=sum(y for _,y in pts)/len(pts); return [(cx+(x-cx)*k,cy+(y-cy)*(k+.06)) for x,y in pts]
    h.p(fat(lo,1.10),0); h.p(fat(up,1.08),0); h.p([(.10,-.12),(.95,.12),(.90,-.42),(.40,-.42)],0); h.p(lo,DIM); h.p(up,LIT)
    h.p(bez((.22,-.20),(.50,-.10),(.72,-.24),(.86,-.18),10)+bez((.86,-.18),(.74,-.36),(.50,-.36),(.34,-.34),8),PAPER)                                             # tongue
    for x,y,s in ((1.10,.12,.20),(.92,.085,.12),(.76,.08,.12),(.60,.06,.11),(.45,.02,.10)): h.p([(x-.05,y+.01),(x+.05,y+.01),(x+.01,y-s)],PAPER)
    for x,y,s in ((.95,-.41,.18),(.80,-.42,.11),(.66,-.40,.11),(.53,-.35,.10)): h.p([(x-.05,y-.01),(x+.05,y-.01),(x+.02,y+s)],PAPER)
    h.p([(.10,.24),(.34,.36),(.44,.28),(.30,.20)],0); h.p([(.17,.255),(.33,.325),(.38,.28),(.29,.235)],PAPER); h.d(.30,.275,.03,0); h.s(bez((.02,.30),(.16,.46),(.36,.46),(.52,.34),10),.045,.02,v=0)
    h.d(1.12,.30,.035,0); h.s(bez((1.06,.36),(.90,.38),(.76,.32),(.62,.22),8),.03,.01,v=0)
    for x,y,r in ((1.02,-.02,.07),(1.06,-.32,.05),(.70,1.02,.055),(-.98,-.30,.06),(-.30,-.62,.05),(.92,.90,.045)): p.drop(x,y,r)

@spell
def sea_dragons_cradle(p):
    p.d(0,.10,.96,0); p.d(0,.10,.92,LIT); p.d(.0,.10,.80,PAPER)                               # a ball of turning water, the caster safe in the middle
    for k,(r,a,w,L) in enumerate(((.80,.35,.30,1.7),(.80,2.45,.32,1.7),(.80,4.55,.30,1.7))):
        q=p.at(0,.10,a); q.t(arc(0,0,r,0,L,24),w+.07,0); q.t(arc(0,0,r,0,L,24),w,255 if k else DIM); q.s(arc(0,0,r+.03,.30,L*.85,16),.024,.01,v=0); q.t(arc(0,0,r-.21,.5,L+.2,18),.09,DIM)
    q=p.at(0,.02,0,.98)                                                                     # she stands with open arms, her two long tails of hair on the water
    for f in (1,-1):
        T=bez((f*.10,.47),(f*.46,.62),(f*.34,.16),(f*.56,-.10),18); q.t(T,.21,0); q.t(T,.14,DIM if f>0 else 255)
        q.p([(f*x,y) for x,y in ((.06,.20),(.40,.10),(.43,.02),(.10,.04))],0); q.p([(f*x,y) for x,y in ((.06,.175),(.38,.085),(.39,.04),(.10,.06))],PAPER); q.d(f*.40,.06,.04,PAPER)
        q.p([(f*x,y) for x,y in ((.05,-.36),(.135,-.36),(.10,-.64),(.05,-.64))],0); q.p([(f*x,y) for x,y in ((.065,-.36),(.11,-.36),(.085,-.62),(.06,-.62))],PAPER)
    dress=[(-.115,.26),(.115,.26),(.09,.02)]+bez((.09,.02),(.16,-.16),(.26,-.28),(.33,-.42),8)+bez((.33,-.42),(.12,-.50),(-.12,-.50),(-.33,-.42),10)+bez((-.33,-.42),(-.26,-.28),(-.16,-.16),(-.09,.02),8)
    q.p([(x*1.16,y*1.05-.0) for x,y in dress],0); q.p(dress,LIT); q.p([(.01,.26),(.115,.26),(.09,.02)]+bez((.09,.02),(.16,-.16),(.26,-.28),(.33,-.42),8)+[(.05,-.47)],DIM)
    q.s([(-.09,.02),(.09,.02)],.03,v=0); q.s([(-.05,-.06),(-.13,-.40)],.022,v=0)
    q.d(0,.42,.18,0); q.d(0,.42,.145,PAPER); q.p(arc(0,.42,.15,-.05,PI+.05,20)+[(-.13,.36),(-.06,.47),(.01,.39),(.07,.47),(.13,.37)],LIT); [q.s([(f*.04,.37),(f*.085,.375)],.02,v=0) for f in (1,-1)]
    for x,y,r in ((.44,.52,.05),(.33,.66,.032),(-.46,.48,.04),(-.36,-.44,.035),(.50,-.36,.045)): p.o(x,y,r,.022,0)
    for f in (1,-1):                                                                         # two waves carry it
        W=bez((-.02,-1.14),(.66,-1.18),(1.22,-.90),(1.12,-.30),18)+bez((1.12,-.30),(1.06,-.10),(.84,-.14),(.84,-.32),10)+bez((.84,-.32),(.96,-.26),(1.02,-.44),(.90,-.58),8)+bez((.90,-.58),(.66,-.90),(.30,-.94),(-.02,-.92),12)
        p.p([(f*(.4+(x-.4)*1.05),-.7+(y+.7)*1.08) for x,y in W],0); p.p([(f*x,y) for x,y in W],LIT if f<0 else 255); p.s([(f*x,y) for x,y in bez((.06,-1.04),(.60,-1.08),(1.02,-.84),(1.02,-.40),16)],.026,.01,v=0); p.s([(f*x,y) for x,y in bez((.20,-.99),(.52,-1.0),(.80,-.84),(.90,-.68),12)],.022,.01,v=0)
        for x,y,r in ((1.12,.02,.05),(.98,.06,.03)): p.drop(f*x,y,r)

@spell
def valkyrie_dress(p):
    p=p.at(0,-.04,0,.98)
    for f in (1,-1):                                                                         # wings of water, three rows of feathers
        q=p.at(f*.14,.22,0,1,f)
        for k in range(7):
            a=1.12-k*.29; L=1.06-.075*k; z=q.at(0,0,a); w=.15
            out=lambda g:bez((.05,-w*g),(L*.5,-w*1.15*g),(L*.9,-w*.8*g),(L+.04*(g-1)*5,.03),12)+bez((L+.04*(g-1)*5,.03),(L*.8,w*.9*g),(L*.4,w*.8*g),(.05,w*.7*g),12)
            z.p(out(1.35),0); z.p(out(1),255 if k%2==0 else LIT); z.s([(L*.42,.0),(L*.86,.02)],.022,.008,v=0)
        for k in range(5): a=.98-k*.36; z=q.at(0,0,a); z.p(bez((.02,-.13),(.30,-.17),(.46,-.08),(.50,.02),8)+bez((.50,.02),(.40,.12),(.24,.12),(.02,.08),8),0); z.p(bez((.02,-.10),(.28,-.13),(.42,-.06),(.45,.02),8)+bez((.45,.02),(.36,.08),(.24,.09),(.02,.06),8),DIM)
    for f in (1,-1): T=bez((f*.08,.70),(f*.52,.74),(f*.30,.20),(f*.50,-.20),20); p.t(T,.24,0); p.t(T,.17,LIT if f<0 else 255); p.s([(x-.01,y) for x,y in T[3:14]],.02,.008,v=0)          # her hair
    R=bez((.15,-.14),(.30,-.42),(.48,-.70),(.60,-1.12),12); skirt=[(-.15,-.14),(.15,-.14)]+R+[(.40,-1.0),(.22,-1.16),(0,-1.02),(-.22,-1.16),(-.40,-1.0)]+mir(R)[::-1]
    p.p([(x*1.09,-.6+(y+.6)*1.05) for x,y in skirt],0); p.p(skirt,LIT); p.p([(.05,-.14),(.15,-.14)]+R+[(.40,-1.0),(.30,-1.08)],DIM); p.p([(-.06,-.14),(.06,-.14),(.13,-.96),(0,-1.02),(-.13,-.96)],PAPER)
    for x,X in ((-.07,-.14),(.07,.14),(-.11,-.36),(.11,.36)): p.s([(x,-.22),(X,-.95)],.026,.02,v=0)
    b=bez((0,.36),(.20,.40),(.25,.30),(.23,.14),8)+bez((.23,.14),(.14,.0),(.12,-.08),(.17,-.18),8)+[(0,-.26)]
    p.p([(x*1.18,y*1.05+.01) for x,y in b+mir(b)[::-1]],0); p.p(mir(b)+[(0,.36)],LIT); p.p(b+[(0,.36)],DIM); p.s(bez((-.22,.14),(-.12,.02),(-.04,.06),(0,.10),8)+bez((0,.10),(.04,.06),(.12,.02),(.22,.14),8),.026,v=0); p.p([(0,.29),(.05,.22),(0,.12),(-.05,.22)],PAPER)
    l=p.at(.60,-.14,-.10)                                                                    # her lance, a drill of water
    l.p([(-.05,-.95),(.05,-.95),(.05,.10),(-.05,.10)],0); l.p([(-.022,-.93),(.022,-.93),(.022,.10),(-.022,.10)],PAPER); l.p([(-.21,.06),(.21,.06),(0,1.24)],0); l.p([(-.155,.10),(0,.10),(0,1.12)],LIT); l.p([(0,.10),(.155,.10),(0,1.12)],DIM)
    for k in range(6): y=.17+k*.145; w=.15*(1-(y-.1)/1.02); l.s(bez((-w,y),(-w*.3,y-.02),(w*.3,y+.02),(w,y+.08),6),.024,v=0)
    for f,A in ((1,((.24,.30),(.44,.10),(.60,-.10))),(-1,((-.24,.30),(-.40,.06),(-.34,-.20)))):                                                                                 # arms and pauldrons
        p.s(A,.17,.13,v=0); p.s(A,.105,.075,v=PAPER); p.s(A[1:],.12,.10,v=LIT if f<0 else DIM); p.d(*A[2],.075,0); p.d(*A[2],.05,PAPER)
        P2=bez((.13,.36),(.30,.52),(.46,.36),(.40,.16),12)+[(.26,.18)]; p.p([(f*(.28+(x-.28)*1.22),.32+(y-.32)*1.22) for x,y in P2],0); p.p([(f*x,y) for x,y in P2],LIT if f<0 else DIM); p.s([(f*x,y) for x,y in bez((.17,.31),(.28,.40),(.36,.32),(.36,.22),8)],.022,v=0)
    p.p([(-.05,.36),(.05,.36),(.05,.50),(-.05,.50)],PAPER)                                    # the winged helm
    p.d(0,.62,.225,0); p.p(bez((-.15,.64),(-.16,.42),(-.04,.40),(0,.40),8)+bez((0,.40),(.04,.40),(.16,.42),(.15,.64),8),PAPER)
    H=bez((-.185,.52),(-.22,.86),(.22,.86),(.185,.52),16); p.p(H+[(.12,.62),(.02,.68),(0,.60),(-.02,.68),(-.12,.62)],LIT); p.p(H[8:]+[(.12,.62),(.02,.68),(0,.60)],DIM); p.s([(0,.80),(0,.66)],.022,v=0); p.star(0,.72,.055,4,.4,v=PAPER)
    for f in (1,-1): p.s(bez((f*.035,.545),(f*.055,.53),(f*.085,.53),(f*.105,.55),6),.024,v=0)
    p.s([(-.018,.455),(.018,.455)],.016,v=0)
    for f in (1,-1):
        for k in range(3): z=p.at(f*.17,.70-.035*k,0,1,f).at(0,0,1.02-.34*k); L=.50-.08*k; z.p(bez((0,-.06),(L*.5,-.12),(L*.9,-.05),(L+.03,.05),10)+bez((L+.03,.05),(L*.6,.09),(L*.3,.09),(0,.06),10),0); z.p(bez((.02,-.03),(L*.5,-.08),(L*.86,-.03),(L-.02,.04),10)+bez((L-.02,.04),(L*.6,.055),(L*.3,.055),(.02,.03),10),PAPER)

@spell
def avidya_slash(p):
    p=p.at(.03,.03,0,.93)
    def moon(cx,cy,r,a0,a1,w,v,cut=True):
        o=arc(cx,cy,r,a0,a1,44); th=lambda t:w*sin(PI*t)**.75
        I=[(cx+pol(r-th(t),a0+(a1-a0)*t)[0],cy+pol(r-th(t),a0+(a1-a0)*t)[1]) for t in np.linspace(1,0,44)]; p.p(o+I,v)
        if cut: 
            for g,b,e in ((.30,.16,.84),(.58,.26,.70)): p.s([(cx+pol(r-g*th(t),a0+(a1-a0)*t)[0],cy+pol(r-g*th(t),a0+(a1-a0)*t)[1]) for t in np.linspace(b,e,26)],.022,.008,v=0)
    for a,L in ((-1.0,.26),(-.68,.34),(-.36,.40),(-.04,.44),(.28,.42),(.60,.38),(.92,.32),(1.22,.24)):                                                                     # the dark burns off it like smoke
        x,y=pol(1.02,a); flame(p,-.34+x,-.06+y,a+.62,L+.04,.30,.22,0,False); flame(p,-.34+x,-.06+y,a+.62,L,.23,.22,DIM)
    moon(-.34,-.06,1.13,-1.36,1.52,.50,0,False); moon(-.34,-.06,1.09,-1.30,1.46,.42,255); moon(-.52,-.10,.86,-1.12,1.26,.25,0,False); moon(-.52,-.10,.82,-1.06,1.20,.17,DIM,False)
    q=p.at(-.26,-.12,-.86)                                                                   # the katana, point up to the right
    L=lambda d:bez((-.075-d,-.36),(-.07-d,.25),(-.02-d,.85),(.17,1.36+d*2),24); Rr=lambda d:bez((.17,1.36+d*2),(.17+d,1.16),(.085+d,.70),(.075+d,-.36),24)
    M=bez((-.005,-.36),(.0,.25),(.05,.80),(.13,1.16),24)
    q.p(L(.05)+Rr(.05),0); q.p(L(0)+Rr(0),PAPER); q.p(M+Rr(0),DIM); q.s(M,.022,v=0); q.s([(.13,1.16),(.165,1.17)],.02,v=0)
    q.p([(-.27,-.33),(.27,-.33),(.23,-.47),(-.23,-.47)],0); q.p([(-.22,-.36),(.22,-.36),(.19,-.44),(-.19,-.44)],LIT)
    q.p([(-.115,-.46),(.115,-.46),(.105,-1.24),(-.105,-1.24)],0); q.p([(-.075,-.48),(.075,-.48),(.07,-1.20),(-.07,-1.20)],INK)
    for k in range(4): y=-.51-k*.165; q.p([(0,y),(.055,y-.075),(0,y-.15),(-.055,y-.075)],PAPER)
    for x,y,r in ((.10,1.04,.09),(-.62,.86,.06),(.42,-1.12,.07),(-.95,.42,.05)): p.star(x,y,r,4,.32)

@spell
def black_hole(p):
    for k in range(4):                                                                       # everything is drawn in
        a=k*TAU/4+.35; q=p.at(0,0,a)
        L=[pol(.42+.72*t**1.15,2.5*t) for t in np.linspace(0,1,34)]; Rr=[pol(.42+.72*t**1.15-.02-.23*sin(PI*min(1,t*1.02))**.8,2.5*t+.10) for t in np.linspace(1,0,34)]
        q.p(L+Rr,255 if k%2 else DIM); q.s([pol(.36+.70*t**1.15-.06*sin(PI*t),2.5*t+.05) for t in np.linspace(.12,.86,24)],.028,.01,v=0)
    p.d(0,0,.56,0); p.d(0,0,.53,PAPER); p.d(0,0,.47,INK); p.d(0,0,.455,INK)
    p.s(arc(0,0,.36,1.7,3.1,14),.03,.01,v=PAPER); p.s(arc(0,0,.27,1.95,2.8,10),.02,.01,v=PAPER)
    r=random.Random(3)                                                                      # stones, a broken spell and stars on their way in
    for x,y,s,a in ((.86,.66,.15,.4),(-.78,.80,.12,1.1),(-.96,-.52,.13,.2),(.74,-.86,.12,2.0),(.12,1.06,.08,.5),(-.18,-1.06,.08,1.4)):
        q=p.at(x,y,a); pts=[pol(s*r.uniform(.75,1.15),i*TAU/6) for i in range(6)]; q.p([(X*1.35,Y*1.35) for X,Y in pts],0); q.p(pts,PAPER); q.p([pts[0],pts[1],pts[2],(0,0)],LIT); q.p([pts[3],pts[4],pts[5],(0,0)],DIM)
    for x,y in ((.46,.98),(-1.0,.16),(1.04,-.20),(.36,-1.0)): p.star(x,y,.09,4,.3)

@spell
def dimension_slash(p):
    q=p.at(0,0,-.70)                                                                         # one cut, and what stood there is two; the night looks through the gap
    r=random.Random(8)
    for f in (1,-1):
        z=q.at(f*.20,f*.13)
        C=[(f*.80*cos(a),.80*sin(a)) for a in np.linspace(-PI/2+.10,PI/2-.10,40)]; z.p([(x*1.05+f*.0,y*1.05) for x,y in C],0); z.p(C,PAPER); z.p([(f*.80*cos(a),.80*sin(a)) for a in np.linspace(-PI/2+.10,PI/2-.10,40)][:22]+[(f*.30,.05),(f*.05,-.50)],DIM if f>0 else LIT)
        for x,y,R in ((.34,.34,.15),(.48,-.16,.11),(.22,-.42,.09),(.58,.18,.06),(.24,.02,.055)): z.d(f*x,y,R,0); z.d(f*x,y,R-.035,DIM); z.d(f*(x-.02),y-.02,R*.55,LIT)
        for y0,y1 in ((.50,.62),(.12,.02),(-.28,-.36)): z.s([(f*.03,y0),(f*.10,(y0+y1)/2+.05),(f*.17,y1)],.03,.01,v=0)
    lens=lambda k,h:bez((0,h),(k*.35,h*.45),(k,h*.25),(k,0),18)+bez((k,0),(k,-h*.25),(k*.35,-h*.45),(0,-h),18)
    for k,h,v in ((.26,1.62,0),(.225,1.58,PAPER),(.17,1.46,INK)): q.p(lens(k,h)+mir(lens(k,h))[::-1],v)
    for x,y,s in ((.02,.52,.085),(-.05,.20,.11),(.07,-.06,.07),(-.05,-.34,.10),(.03,-.66,.07),(.09,.30,.035),(-.10,.02,.035),(.06,-.24,.035),(0,.80,.045),(-.01,-.92,.04),(.0,-.50,.03)): q.star(x,y,s,4,.30,v=PAPER)
    for f in (1,-1):                                                                         # splinters, and the wind of the blade
        for x,y,s,a in ((.42,1.02,.085,.3),(.66,.98,.055,1.0),(.36,-.98,.07,2.0),(.62,-1.0,.10,.7),(.30,1.26,.05,.2)):
            w=q.at(f*x,y,a); w.p([(-s*1.3,-s*.8),(s*.9,-s*1.3),(s*1.3,s*.7),(-s*.4,s*1.3)],0); w.p([(-s*.9,-s*.5),(s*.6,-s*.9),(s*.9,s*.45),(-s*.25,s*.9)],PAPER); w.p([(-s*.9,-s*.5),(s*.6,-s*.9),(0,0)],DIM)

def blur(a,r):
    k=np.exp(-.5*(np.arange(-int(3*r),int(3*r)+1)/r)**2); k/=k.sum()
    f=lambda m:np.apply_along_axis(lambda v:np.convolve(np.pad(v,len(k)//2,mode='edge'),k,'valid'),0,m)
    return f(f(a).T).T
def drawing(name,n,zoom=1.18,over=3,line=None,hatch=True):
    """like grimoire_plates.drawing, for a finer page: ink as wide as there, clean round shading, and engraved lines in the shade"""
    from PIL import ImageFilter
    from scipy import ndimage as N
    sh=G.Sheet((0,0,n/4,n/4),zoom,zoom,over); fn=SP.get(name); fn(G.Pen(sh)); v=np.asarray(sh.im).astype(int); M=v>127
    z=n/424*over; line=(line or 2.3)*z
    disk=lambda r:(lambda y,x:x*x+y*y<=r*r+.3)(*np.mgrid[-int(r+.5):int(r+.5)+1,-int(r+.5):int(r+.5)+1])
    grow=lambda m,r:N.distance_transform_edt(~m)<=r; thin=lambda m,r:N.distance_transform_edt(np.pad(m,1))[1:-1,1:-1]>r
    c=np.pad(M,60); c=thin(grow(c,5.2*z),5.2*z)[60:-60,60:-60]|M                              # narrow cuts belong to the drawing: they are its inner lines
    lab,k=N.label(~c); size=np.bincount(lab.ravel()); c|=(size[lab]<620*z*z)&(lab>0)
    I=thin(M,line*.35); ink=c&~I; rim=c&~thin(c,line*1.15); ink|=rim|(M&(v<160))
    h=M.astype(float); s1=4; H=h[::s1,::s1]; g=0
    for r,k in ((n*over/26/s1,1),(n*over/11/s1,.8)): b=blur(H,r); gy,gx=np.gradient(b); g=g+(gx+gy)*r*k*2
    g=N.zoom(g,s1,order=1)[:h.shape[0],:h.shape[1]]
    small=lambda a,t=.5:a.reshape(n,over,n,over).mean((1,3))>t
    out=np.zeros((n,n),np.uint8); lit=(v>=200)&(v<230)&M; dim=(v>160)&(v<200)&M; pap=(v>=230)&(v<250)&M; mid=M&~lit&~dim&~pap
    out[small(c,.4)]=3; out[small(mid&(g<-.36))]=5; out[small(mid&(g>.36))]=6; out[small(mid&(g>.95))]=2; out[small(dim)]=5; out[small(lit)]=6; out[small(pap)]=2; out[small(lit&(g<-.50))]=3; out[small(pap&(g<-.62))]=6
    if hatch:
        y,x=np.mgrid[0:n,0:n]; e=N.zoom(g,1/over,order=1)[:n,:n]; d=N.distance_transform_edt(out!=0); step=max(4,round(6.4*n/424)); t=(x+y)%step
        out[(out==5)&(e<-.10)&(t<1.3)]=1; out[(out==5)&(e<-.75)&((x-y)%step<1.3)]=1; out[(out==3)&(e<-.12)&(t<1.0)]=1; out[(out==6)&(e<-.30)&(t<1.0)]=3
    out[small(ink,.42)]=1
    return out
if __name__=='__main__':
    names=sys.argv[2:] or list(SP); n=424
    pal={0:(247,238,214),1:(46,24,16),2:(247,238,214),3:(226,120,80),5:(150,60,40),6:(240,180,140)}
    tint={'l':(1,.62,.42),'e':(1,.62,.42),'c':(1,.62,.42),'s':(.55,.75,1),'v':(.55,.75,1),'a':(.72,.55,.95),'b':(.72,.55,.95),'d':(.72,.55,.95)}
    o=Image.new('RGB',(3*(n+20),((len(names)+2)//3)*(n+20)),(247,238,214))
    from multiprocessing import Pool
    with Pool(3) as pool: A=pool.starmap(drawing,[(k,n) for k in names])
    for i,k in enumerate(names):
        a=A[i]; t=tint[k[0]]; im=np.zeros(a.shape+(3,),np.uint8); im[:]=(247,238,214)
        for l,f in ((3,.86),(5,.52),(6,1.0)): im[a==l]=[int(min(255,c*255*f+ (40 if l==6 else 0))) for c in t]
        im[a==1]=(46,24,16); o.paste(Image.fromarray(im),(i%3*(n+20)+10,i//3*(n+20)+10))
    o.save(sys.argv[1])
