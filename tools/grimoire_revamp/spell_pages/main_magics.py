"""The spells of Fire, Water, Dark, Wind and Anti-Magic, one picture each."""
from parts import *
for k,f in (('FLAME/leo_rugiens',leo_rugiens),('FLAME/exploding_fireball',exploding_fireball),('FLAME/calidos_brachium',calidos_brachium),('WATER/roar',sea_dragons_roar),('WATER/cradle',sea_dragons_cradle),('WATER/valkyrie_dress',valkyrie_dress),('DARK/avidya_slash',avidya_slash),('DARK/black_hole',black_hole),('DARK/dimension_slash',dimension_slash)): SP[k]=f

# ------------------------------------------------------------------ Fire
@page('FLAME/sol_linea')
def sol_linea(p):                                                                            # a line of sun: small suns on one burning beam
    q=p.at(0,0,.62); fl(q,1.0,0,PI,2.2,.34,0,255); sh(q,[(-1.05,-.05),(1.0,-.11),(1.0,.11),(-1.05,.05)],PAPER)
    for x,r in ((-.72,.17),(-.18,.25),(.52,.40)):
        for i in range(12): a=i*TAU/12+.1; fl(q,x+r*.8*cos(a),r*.8*sin(a),a,r*(.75 if i%2 else .5),r*.42,.2,255 if i%2 else DIM)
        q.d(x,0,r+.03,0); q.d(x,0,r,LIT); q.d(x,0,r*.62,PAPER); q.p(arc(x,0,r,-1.9,.6,16)+arc(x,0,r*.7,.5,-1.8,16),DIM)
@page('FLAME/calderos')
def calderos(p):                                                                             # the ground opens into a burning crater
    for k,(x,a,L,w) in enumerate(((-.62,2.0,.62,.30),(.62,1.14,.62,.30),(-.40,1.80,.98,.36),(.42,1.34,.98,.36),(0,1.56,1.42,.50),(-.18,1.75,1.05,.34),(.20,1.40,1.02,.32))): fl(p,x,-.42,a,L,w,.22*(-1)**k,(DIM,DIM,255,255,LIT,255,255)[k],k==4)
    R=[(-1.12,-.98),(-.86,-.52),(-.70,-.36),(-.52,-.46),(-.30,-.40),(0,-.48),(.28,-.40),(.50,-.47),(.70,-.35),(.88,-.55),(1.12,-.98)]; sh(p,R,INK); p.p([(.1,-.5),(.28,-.40),(.50,-.47),(.70,-.35),(.88,-.55),(1.12,-.98),(.3,-.98)],DIM)
    for L in ([(-.66,-.44),(-.60,-.62),(-.74,-.76),(-.70,-.92)],[(-.24,-.46),(-.30,-.64),(-.18,-.78),(-.24,-.94)],[(.30,-.46),(.22,-.62),(.34,-.78),(.28,-.94)],[(.68,-.44),(.62,-.60),(.76,-.74),(.74,-.92)]): p.s(L,.075,.03,v=PAPER)
    for x,y,s,a in ((-.86,.20,.11,.3),(.90,.30,.10,1),(-.66,.72,.08,2),(.68,.80,.09,.5)): rock(p,x,y,s,a,int(9+x*9))
def spiral(p,n,turn,w):
    for k in range(n):
        a=k*TAU/n+.5; L=[pol(.10+1.0*t,a+turn*t) for t in np.linspace(0,1,44)]; W=[pol(.10+1.0*t-w*sin(PI*min(1,t*1.03))**.7,a+turn*t+.14) for t in np.linspace(1,0,44)]; v=(255,LIT,DIM)[k%3]; sh(p,L+W,v); p.s([pol(.06+.96*t-w*.4*sin(PI*t),a+turn*t+.06) for t in np.linspace(.2,.88,26)],.03,.01,v=0)
        for t,s in ((.62,.34),(.78,.36),(.93,.30)): x,y=pol(.10+1.0*t-.05,a+turn*t); fl(p,x,y,a+turn*t+.95,s,.20,.25,v)
    p.d(0,0,.25,0); p.d(0,0,.21,PAPER); p.star(0,0,.17,8,.5,v=LIT)
@page('FLAME/spiral_flame')
def spiral_flame(p): spiral(p,3,3.6,.34)
@page('FLAME/leopold_deep_spiral_flame')
def deep_spiral(p):                                                                          # seen from the side: it drills into the ground
    for k in range(5):
        t=k/4; r=.22+.72*t; y=-.72+1.32*t; o=ell(0,y,r,r*.26,PI*.96,PI*2.04,26); sh(p,o+ell(0,y+.24+.06*t,r*1.12,r*.26,PI*2.04,PI*.96,26),(DIM,255,LIT,255,LIT)[k],.035); [fl(p,f*r*1.02,y+.20,PI/2-f*.75,.34,.18,.2*f,DIM if f>0 else 255) for f in (1,-1)]
    sh(p,ell(0,.88,1.04,.24),DIM,.03); blaze(p,0,.72,.46,.50); [rock(p,x,-.92,s,x*5,int(9+9*x)) for x,s in ((-.62,.12),(.60,.13),(-.34,.08))]
def spiral_flame(p,deep=False):
    for k in range(3):
        a=k*TAU/3+.5; L=[pol(.10+1.0*t,a+3.6*t) for t in np.linspace(0,1,44)]; W=[pol(.10+1.0*t-.34*sin(PI*min(1,t*1.03))**.7,a+3.6*t+.14) for t in np.linspace(1,0,44)]; sh(p,L+W,(255,LIT,DIM)[k]); p.s([pol(.06+.96*t-.14*sin(PI*t),a+3.6*t+.06) for t in np.linspace(.2,.88,26)],.03,.01,v=0)
        for t,s in ((.62,.34),(.78,.36),(.93,.30)): x,y=pol(.10+1.0*t-.05,a+3.6*t); fl(p,x,y,a+3.6*t+.95,s,.20,.25,(255,LIT,DIM)[k])
    p.d(0,0,.25,0); p.d(0,0,.21,PAPER); p.star(0,0,.17,8,.5,v=LIT)
@page('FLAME/wild_bursting_flame')
def wild_burst(p):
    r=random.Random(7)
    for n,r0,L,w,v in ((13,.34,.78,.34,DIM),(11,.26,.62,.34,255),(9,.14,.50,.32,LIT)):
        for i in range(n): a=i*TAU/n+n; fl(p,r0*cos(a),r0*sin(a),a,L*r.uniform(.78,1.12),w,r.choice((-.28,.28)),v)
    p.d(0,0,.24,0); p.star(0,0,.32,9,.55,v=PAPER)
    for i in range(9): a=i*TAU/9+.2; p.d(*pol(1.06,a),.045 if i%2 else .03)
@page('FLAME/ignis_columna')
def ignis_columna(p):                                                                        # a pillar of fire between two rings of light
    [blaze(p,f*.62,-.88,.80,.62,f,DIM,255,LIT) for f in (1,-1)]; blaze(p,0,-.90,2.0,1.22)
    for y,r in ((-.86,1.0),(-.26,.74)): o=ell(0,y,r,r*.20,PI,TAU,30); p.s(o,.16,v=0); p.s(o,.09,v=PAPER); [p.s([(r*cos(a),y+r*.2*sin(a)-.03),(r*cos(a),y+r*.2*sin(a)+.03)],.03,v=0) for a in np.linspace(PI*1.1,PI*1.9,9)]
    [p.d(x,y,r) for x,y,r in ((.72,.42,.045),(-.76,.52,.05),(.52,.86,.03),(-.56,.92,.035),(.94,.10,.03))]
def ignis_columna(p):                                                                        # a pillar of fire between two rings of light
    for k,(x,w,v) in enumerate(((-.34,.42,DIM),(.34,.42,DIM),(-.16,.50,255),(.18,.50,255),(0,.52,LIT))): fl(p,x,-.86,PI/2,1.55+.13*k,w,.20*(-1)**k,v,k==4)
    sh(p,[(-.13,-.86),(.13,-.86),(.07,.42),(0,.70),(-.07,.42)],PAPER)
    for y,r in ((-.86,.92),(-.34,.62)): o=ell(0,y,r,r*.20,PI*1.0,TAU,30); p.s(o,.15,v=0); p.s(o,.085,v=LIT); [p.s([(r*cos(a),y+r*.2*sin(a)-.03),(r*1.0*cos(a),y+r*.2*sin(a)+.03)],.03,v=0) for a in np.linspace(PI*1.1,PI*1.9,9)]
    for f in (1,-1): fl(p,f*.80,-.84,PI/2+f*.25,.52,.20,-f*.2,255); fl(p,f*.60,-.90,PI/2,.42,.18,f*.2,DIM); p.d(f*.72,.30,.045); p.d(f*.62,.72,.035); p.d(f*.88,-.06,.03)
@page('FLAME/crimson_lion_king')
def lion_king(p):                                                                            # the lion's head under a crown of fire
    leo_rugiens(p.at(0,-.22,0,.82)); 
    sh(p,[(-.40,.42),(-.52,.98),(-.24,.72),(0,1.12),(.24,.72),(.52,.98),(.40,.42)],PAPER); p.p([(0,1.12),(.24,.72),(.52,.98),(.40,.42),(0,.42)],LIT); sh(p,[(-.41,.42),(.41,.42),(.40,.56),(-.40,.56)],DIM,.025)
    for x,y,r in ((-.52,1.0,.06),(.52,1.0,.06),(0,1.13,.065)): p.d(x,y,r+.03,0); p.d(x,y,r,LIT)
    for x in (-.2,0,.2): p.p([(x,.55),(x+.05,.49),(x,.43),(x-.05,.49)],PAPER)
@page('FLAME/flame_armour')
def flame_armour(p):
    for x,y,a,L,v in ((-.62,.30,2.2,.66,DIM),(.62,.30,.94,.66,DIM),(-.40,.42,1.95,.70,255),(.40,.42,1.19,.70,255),(-.66,-.10,2.7,.46,255),(.66,-.10,.44,.46,255),(-.62,-.55,3.0,.44,DIM),(.62,-.55,.14,.44,DIM),(-.30,-.95,2.6,.55,255),(.30,-.95,.54,.55,255)): fl(p,x,y,a,L,.30,.2 if x<0 else -.2,v)
    fl(p,0,.72,PI/2,.56,.30,.15,LIT); fl(p,-.10,.70,2.0,.44,.22,0,255); fl(p,.10,.70,1.14,.44,.22,0,DIM); armour(p.at(0,-.02,0,.90))
@page('FLAME/phoenix_flare')
def phoenix(p): bird(p.at(0,.06,0,.90),crest=True,fire=True)
@page('FLAME/leo_parma')
def leo_parma(p):                                                                            # the lion as a shield
    for i in range(16): a=i*TAU/16; fl(p,.80*cos(a),.80*sin(a),a,.40,.30,.3,255 if i%2 else DIM)
    p.d(0,0,.88,0); p.d(0,0,.84,LIT); p.d(0,0,.72,0); p.d(0,0,.69,PAPER); [p.d(*pol(.775,i*TAU/12),.032,0) for i in range(12)]; leo_rugiens(p.at(0,-.01,0,.60))
@page('FLAME/salamanders_breath')
def salamander(p):
    q=p.at(-.22,-.02,0,.84); serpent(q,bez((-.30,-1.05),(.70,-1.10),(.45,-.30),(-.20,-.30),24)+bez((-.20,-.30),(-.85,-.30),(-.80,.42),(-.28,.44),24)[1:],.06,.17)
    blaze(p,.26,.30,.98,.98,lean=-PI/2-.10)
    dragonhead(q.at(-.02,.46,.02,.62)); [sh(q,[(-.70,.02),(-1.02,-.16),(-1.06,-.40),(-.92,-.34),(-.84,-.44),(-.78,-.30),(-.62,-.14)],DIM) for f in (1,)]
@page('FLAME/mereoleona_brachium_barrage')
def paw_barrage(p):
    for x,y,a,z in ((-.52,.52,.30,.50),(.56,.48,-.30,.50),(-.62,-.44,.10,.48),(.60,-.50,-.12,.48),(0,.02,0,.72)): calidos_brachium(p.at(x,y,a,z))
@page('FLAME/mereoleona_purgatory')
def purgatory(p):                                                                            # a burning paw comes down on its prison
    for x in (-.72,-.36,.36,.72): sh(p,[(x-.05,-1.05),(x+.05,-1.05),(x+.05,-.30),(x,-.16),(x-.05,-.30)],INK,.03)
    for k,(x,L) in enumerate(((-.90,.62),(.90,.62),(-.54,.52),(.54,.52),(-.18,.42),(.18,.42))): fl(p,x,-1.05,PI/2,L,.34,.2*(-1)**k,255 if k%2 else DIM)
    calidos_brachium(p.at(0,.24,.18,.80))
@page('FLAME/mereoleona_purgatory_abyss')
def purgatory_abyss(p):
    for r,v in ((1.10,255),(.92,DIM),(.74,INK)): p.d(0,0,r+.03,0); p.d(0,0,r,v)
    for i in range(14): a=i*TAU/14; fl(p,1.02*cos(a),1.02*sin(a),a+PI,.46,.28,.25,LIT if i%2 else 255)
    calidos_brachium(p.at(0,.0,0,.66)); [p.star(*pol(1.0,a),.07,4,.35,v=PAPER) for a in (.6,2.5,3.8,5.6)]
@page('FLAME/mereoleona_hellfire_incarnate')
def hellfire(p):                                                                             # the caster has become the fire
    for k,(x,a,L,w,v) in enumerate(((-.40,2.35,.95,.40,DIM),(.40,.80,.95,.40,DIM),(-.46,1.95,1.15,.44,255),(.46,1.20,1.15,.44,255),(0,1.57,1.30,.56,255))): fl(p,x,-.10,a,L,w,.2*(-1)**k,v)
    for i in range(9): a=.35+i*(PI-.7)/8; fl(p,.20*cos(a),.44+.16*sin(a),a,.62 if i%2 else .50,.24,.3*(1 if a>PI/2 else -1),LIT if i%2 else 255)
    q=p.at(0,-.16,0,1.18); person(q,arms=((-.62,.30),(.62,.30)),hair='spiky',skirt=False)
    for f in (1,-1): fl(q,f*.62,.34,PI/2+f*-.2,.48,.24,.2*f,255); fl(q,f*.20,-.70,PI/2-f*1.3,.50,.24,.2*f,DIM)
@page('FLAME/leopold_crimson_eruption')
def crimson_eruption(p):                                                                     # a mountain of fire with a lion's roar at its foot
    [blaze(p,f*.62,-1.0,1.25,.86,f,DIM,255,LIT) for f in (1,-1)]; blaze(p,0,-.98,2.08,1.50)
    [rock(p,x,y,s,a,int(20+x*9)) for x,y,s,a in ((-.96,.46,.12,.3),(.96,.50,.12,1),(-.66,.94,.09,2),(.66,.96,.09,.5))]; leo_rugiens(p.at(0,-.52,0,.56))
def crimson_eruption(p):                                                                     # a mountain of fire with a lion's roar at its foot
    for k,(x,a,L,w,v) in enumerate(((-.70,1.9,.90,.36,DIM),(.70,1.24,.90,.36,DIM),(-.42,1.72,1.35,.44,255),(.42,1.42,1.35,.44,255),(0,1.57,1.90,.60,LIT))): fl(p,x,-.86,a,L,w,.16*(-1)**k,v,k==4)
    for x,y,s,a in ((-.92,.34,.12,.3),(.92,.40,.12,1),(-.58,.90,.09,2),(.60,.92,.09,.5)): rock(p,x,y,s,a,int(20+x*9)); fl(p,x*1.0,y,PI/2+(.4 if x<0 else -.4),.24,.10,0,255)
    leo_rugiens(p.at(0,-.48,0,.58))
@page('FLAME/shining_flame_cross')
def flame_cross(p):
    for i in range(8): a=i*TAU/8+PI/8; ray(p,a,.52,1.06,.07)
    for a in (PI/2,PI,0,-PI/2):
        L=.86 if a!=-PI/2 else 1.12; q=p.at(0,-0+.12,a-PI/2)
        for f in (1,-1): fl(q,f*.14,L*.42,PI/2-f*.75,.34,.18,0,255); fl(q,f*.16,L*.75,PI/2-f*.6,.28,.16,0,DIM)
        fl(q,0,L*.74,PI/2,.34,.26,.1,255); sh(q,[(-.15,0),(-.19,L*.86),(0,L),(.19,L*.86),(.15,0)],LIT); q.p([(0,0),(0,L),(.19,L*.86),(.15,0)],DIM); q.s([(0,.12),(0,L*.8)],.05,.02,v=PAPER)
    p.d(0,.12,.27,0); p.d(0,.12,.23,PAPER); p.star(0,.12,.19,8,.5,v=LIT)
@page('FLAME/combo_eruption')
def combo_eruption(p):                                                                       # one after the other, each bigger than the last
    for x,z in ((-.84,.62),(-.30,1.10),(.50,1.78)): sh(p,ell(x,-.80-.05*z,.36*z,.085*z),INK,.03); blaze(p,x,-.86-.05*z,z*.98,z*.62); p.s(ell(x,-.80-.05*z,.40*z,.10*z,PI*1.08,PI*1.92,14),.05,v=0); p.s(ell(x,-.80-.05*z,.40*z,.10*z,PI*1.08,PI*1.92,14),.03,v=255)
    [p.d(x,y,r) for x,y,r in ((-.86,.10,.035),(-.38,.52,.04),(-.05,.78,.035),(1.04,.62,.04))]
def combo_eruption(p):                                                                       # one after the other, each bigger than the last
    for k,(x,z) in enumerate(((-.80,.46),(-.26,.70),(.50,1.05))):
        for j,(dx,a,L,w,v) in enumerate(((-.22,1.95,.95,.30,DIM),(.22,1.19,.95,.30,DIM),(-.10,1.70,1.30,.34,255),(.11,1.44,1.30,.34,255),(0,1.57,1.62,.40,LIT))): fl(p,x+dx*z,-.72-.1*z,a,L*z,w*z+.04,.2*(-1)**j,v)
        o=ell(x,-.78-.1*z,.42*z,.10*z); sh(p,o,INK,.03); p.s(ell(x,-.78-.1*z,.30*z,.06*z,PI*1.05,PI*1.95,12),.03,v=PAPER)

# ------------------------------------------------------------------ Water
@page('WATER/waterball')
def waterball(p):
    a0=PI*.80
    for k,(o,L,v) in enumerate(((.46,1.02,DIM),(-.46,1.02,255),(.22,1.40,255),(-.22,1.32,DIM),(0,1.62,LIT))): x,y=pol(o,a0+PI/2); fl(p,.24+x+.30*cos(a0),-.26+y+.30*sin(a0),a0-o*.35,L,.44,.12*(-1)**k,v)
    p.d(.26,-.26,.66,0); p.d(.26,-.26,.62,LIT); q=p.at(.26,-.26,0,.89); q.p(arc(0,0,.70,-2.0,.85,30)+arc(-.12,.14,.68,.55,-1.7,30),DIM)
    q.s(bez((-.60,.02),(-.25,.30),(.10,-.20),(.60,.08),16),.05,.02,v=0); q.s(bez((-.52,-.22),(-.2,.02),(.10,-.46),(.50,-.20),16),.035,.012,v=0); q.p(ell(-.28,.34,.17,.10),PAPER); q.d(-.02,.50,.045,PAPER); [q.d(x,y,r,PAPER) for x,y,r in ((.42,-.40,.07),(.22,-.50,.045),(.44,.30,.05))]
    for x,y,r in ((-.62,-.52,.08),(.52,.72,.08),(-.30,-.94,.06),(1.04,.40,.05),(-1.0,-.10,.05)): p.drop(x,y,r)
def waterball(p):
    a0=PI*.80
    for k,(da,L,v) in enumerate(((.45,1.0,DIM),(-.45,1.0,255),(.16,1.45,255),(-.16,1.35,LIT))): x,y=pol(.42,a0+PI/2 if da>0 else a0-PI/2); fl(p,.26+x*abs(da)*1.6,-.26+y*abs(da)*1.6,a0+da*.35,L,.36,.10*(1 if da>0 else -1),v)
    p.d(.26,-.26,.74,0); p.d(.26,-.26,.70,LIT); q=p.at(.26,-.26); q.p(arc(0,0,.70,-2.0,.85,30)+arc(-.12,.14,.68,.55,-1.7,30),DIM)
    q.s(bez((-.60,.02),(-.25,.30),(.10,-.20),(.60,.08),16),.05,.02,v=0); q.s(bez((-.52,-.22),(-.2,.02),(.10,-.46),(.50,-.20),16),.035,.012,v=0); q.p(ell(-.28,.34,.17,.10),PAPER); q.d(-.02,.50,.045,PAPER)
    for x,y,r in ((.42,-.42,.09),(.20,-.50,.06),(.44,.30,.06)): q.o(x,y,r,.03,0)
    for x,y,r in ((-.62,-.52,.08),(.52,.72,.08),(-.30,-.86,.06),(1.04,.40,.05),(-.95,.02,.05)): p.drop(x,y,r)
def javelin(q,L=2.3,w=.20):
    spear(q,L,.80,w); y=L/2-.80
    for f in (1,-1): sh(q,bez((0,y+.06),(f*.24,y+.10),(f*.34,y-.10),(f*.16,y-.26),10)+[(f*.05,y-.08)],LIT if f<0 else 255,.03)
    for k in range(5): z=-L/2+.18+k*.22; q.s(bez((-.10,z),(-.02,z+.10),(.05,z-.02),(.10,z+.12),6),.04,v=DIM)
@page('WATER/aqua_javelin')
def aqua_javelin(p):
    for x,y,z in ((-.34,.34,.72),(.36,-.34,.72)): javelin(p.at(x,y,-.80,z))
    q=p.at(0,0,-.80); [q.s([(f*.34,-1.0),(f*.34,-.35)],.05,.01) for f in (1,-1)]; javelin(q,2.5,.24); [p.drop(x,y,r) for x,y,r in ((.95,.30,.06),(.36,.98,.06),(-.95,.10,.05),(-.10,-.98,.05))]
@page('WATER/sea_dragons_nest')
def nest(p):                                                                                 # two dragons coiled into a dome over the ones inside
    q=p.at(0,-.16); dome=arc(0,-.52,.98,0,PI,40); sh(q,dome,LIT); q.p([(x*.84,-.52+(y+.52)*.84) for x,y in dome],PAPER)
    for x in (-.30,.0,.30): person(q.at(x,-.20 if x else -.14,0,.52 if x else .60),hair='long' if x<0 else 'spiky' if x else 'hood',v=LIT,cloak=DIM if x==0 else None)
    for f in (1,-1): z=q.at(0,0,0,1,f); serpent(z,arc(0,-.52,1.04,-.05,PI*.40,34)[:],.05,.13); dragonhead(z.at(.30,.62,PI-.55,.36,1).at(0,0,0,1,-1)) if f>0 else dragonhead(z.at(.30,.62,PI-.55,.36,1).at(0,0,0,1,-1))
    for x in (-.80,-.27,.27,.80): wave(p,x,-.80,.34,1 if x>0 else -1)
@page('WATER/sea_dragons_wrath')
def wrath(p):                                                                                # many heads at once
    for f in (1,-1):
        z=p.at(0,0,0,1,f); serpent(z,bez((.10,-1.10),(.62,-.90),(.92,-.50),(.62,-.05),26),.12,.10); dragonhead(z.at(.62,.10,.10,.42))
        serpent(z,bez((.05,-1.10),(.40,-.60),(.70,.10),(.32,.52),26),.12,.10); dragonhead(z.at(.36,.62,.45,.42))
    [wave(p,x,-.92,.36,1 if x>0 else -1) for x in (-.72,.72,-.25,.25)]; q=p.at(0,-.05); serpent(q,bez((0,-.98),(-.22,-.40),(.20,-.10),(-.10,.30),26),.14,.12); dragonhead(q.at(-.02,.40,.1,.56))
@page('WATER/tide_lance')
def tide_lance(p):
    q=p.at(0,0,-.78)
    for k in range(3): crescent(q,0,-.10-k*.34,.62-.10*k,.35,PI-.35,.20,255 if k%2 else DIM)
    sh(q,[(-.05,-1.25),(.05,-1.25),(.05,-.30),(-.05,-.30)],PAPER); sh(q,bez((0,1.30),(.10,.70),(.34,.10),(.30,-.30),16)+[(-.30,-.30)]+bez((-.30,-.30),(-.34,.10),(-.10,.70),(0,1.30),16),LIT); q.p(bez((0,1.30),(.10,.70),(.34,.10),(.30,-.30),16)+[(0,-.30)],DIM)
    for k in range(6): y=-.18+k*.21; w=.29*(1-(y+.18)/1.5); q.s(bez((-w,y),(-w*.3,y-.03),(w*.3,y+.03),(w,y+.11),8),.035,v=0)
    for f in (1,-1): sh(q,bez((f*.22,-.28),(f*.50,-.20),(f*.56,-.46),(f*.36,-.60),10)+[(f*.10,-.38)],255 if f<0 else DIM)
@page('WATER/scale_mail')
def scale_mail(p):
    armour(p.at(0,-.04,0,1.0)); q=p.at(0,-.04)
    for r in range(5):
        for k in range(-3,4):
            x=k*.115+(.057 if r%2 else 0); y=.26-r*.105
            if abs(x)<.34-.02*r: q.s(arc(x,y,.055,PI,TAU,8),.024,v=0)
    for f in (1,-1): fl(q,f*.60,.42,PI/2-f*.7,.42,.24,0,255); fl(q,f*.12,.74,PI/2-f*.75,.46,.22,0,DIM); fl(q,f*.70,-.40,-f*.1+(PI if f<0 else 0),.36,.20,0,255); [q.drop(f*x,y,r) for x,y,r in ((.98,.10,.05),(.62,-.95,.06))]
    fl(q,0,.76,PI/2,.34,.18,.1,LIT)
@page('WATER/torrent')
def torrent(p):
    p=p.at(.10,-.10,0,.84);                                                                              # the dragon pours a river out of the sky
    for k,(x,w,v) in enumerate(((-.36,.30,DIM),(.36,.30,DIM),(-.17,.30,255),(.19,.30,255),(0,.28,LIT))): B=bez((x*.42,.34),(x*.5,.1),(x*1.0,-.3),(x*1.35,-.80),16); sh(p,[(X-w*(.35+.65*i/15)/2,Y) for i,(X,Y) in enumerate(B)]+[(X+w*(.35+.65*i/15)/2,Y) for i,(X,Y) in reversed(list(enumerate(B)))],v,.03); p.s(B[3:14],.03,.012,v=0)
    for r,v in ((1.05,255),(.78,PAPER)): sh(p,ell(0,-.88,r,r*.20),v,.03)
    for f in (1,-1): wave(p,f*.62,-.66,.40,f); [p.drop(f*x,y,r) for x,y,r in ((.92,-.16,.07),(.66,.08,.05))]
    serpent(p,bez((-1.12,.02),(-1.10,1.02),(-.40,1.10),(-.06,.92),26),.05,.15); dragonhead(p.at(-.02,.86,-PI/2+.42,.56))
@page('WATER/mermaid_form')
def mermaid(p):
    q=p.at(-.06,.20,.10,1.12); T=bez((0,-.02),(.10,-.42),(.52,-.50),(.40,-.88),24)
    for s,v in ((1,DIM),(-1,LIT)): sh(q.at(.40,-.88,-.65+s*.0),bez((0,0),(s*.20,-.06),(s*.44,-.10),(s*.52,-.36),10)+bez((s*.52,-.36),(s*.26,-.34),(s*.10,-.24),(0,-.12),10),v)
    q.s(T,.44,.12,v=0); q.s(T,.34,.06,v=LIT); 
    for k in range(3,20,3): x,y=T[k]; [q.s(arc(x+d,y,.05,PI,TAU,6),.022,v=0) for d in (-.06,.05)]
    for f in (1,-1): B=bez((f*.08,.62),(f*.52,.66),(f*.34,.10),(f*.62,-.22),18); q.t(B,.26,0); q.t(B,.19,255 if f<0 else DIM)
    for f,A in ((-1,[(-.13,.26),(-.40,.18),(-.52,.44)]),(1,[(.13,.26),(.38,.12),(.50,.38)])): q.s(A,.17,.12,v=0); q.s(A,.105,.06,v=PAPER)
    sh(q,[(-.16,.32),(.16,.32),(.12,.06),(.19,-.12),(-.19,-.12),(-.12,.06)],PAPER); q.p([(-.15,.26),(0,.21),(.15,.26),(.13,.12),(0,.16),(-.13,.12)],DIM); sh(q,[(-.20,-.02),(.20,-.02),(.12,-.16),(0,-.10),(-.12,-.16)],255,.025)
    q.d(0,.50,.19,0); q.d(0,.50,.155,PAPER); q.p(arc(0,.51,.17,-.05,PI+.05,18)+[(-.12,.46),(-.03,.58),(.08,.50),(.14,.52)],LIT); [q.s([(f*.045,.47),(f*.09,.48)],.022,v=0) for f in (1,-1)]; q.star(0,.70,.09,5,.45,v=PAPER)
    [bubble(p,x,y,r) for x,y,r in ((-.86,.62,.09),(-.72,-.42,.07),(.86,.30,.08),(-.40,-.86,.06),(.66,.86,.06))]
@page('WATER/sea_dragon_god_form')
def sea_dragon_god(p):                                                                       # she wears the dragon: horns, wings, a halo of water
    for i in range(12): a=i*TAU/12; ray(p,a,.86,1.12,.07)
    p.o(0,.10,.84,.15,0); p.o(0,.10,.84,.08,LIT)
    for f in (1,-1):
        q=p.at(f*.10,.10,0,1,f); W=[(0,.05),(.34,.72),(.98,.98),(.86,.56),(1.08,.24),(.80,.08),(.86,-.26),(.52,-.22),(.36,-.46),(.10,-.18)]; sh(q,W,255); [q.s([(.05,.05),e],.045,.02,v=0) for e in ((.86,.56),(.80,.08),(.52,-.22))]; q.p([(.05,.05),(.34,.72),(.98,.98),(.30,.36)],LIT)
        sh(p,[(f*x,y) for x,y in bez((.10,.70),(.24,.96),(.46,.90),(.52,1.16),12)+bez((.52,1.16),(.64,.80),(.36,.72),(.18,.58),12)],PAPER)
    q=p.at(0,-.10,0,1.18); person(q,arms=((-.44,-.08),(.44,-.08)),hair='long',skirt=True); [q.s(arc(x,y,.05,PI,TAU,6),.022,v=0) for x,y in ((-.12,-.20),(0,-.20),(.12,-.20),(-.06,-.30),(.06,-.30),(-.17,-.34),(.17,-.34))]
    [wave(p,x,-.86,.34,1 if x>0 else -1) for x in (-.66,.66)]
@page('WATER/black_dragon_form')
def black_dragon(p):
    p=p.at(.10,-.02,0,.84)
    for i in range(9): a=.2+i*.7; x,y=pol(.86,a); fl(p,x,y,a+.5,.36,.24,.2,DIM)
    serpent(p,bez((.92,-.88),(.10,-1.35),(-1.15,-.95),(-.98,-.10),28)+bez((-.98,-.10),(-.84,.62),(-.40,.72),(-.16,.44),22)[1:],.05,.24,INK,DIM,belly=False)
    dragonhead(p.at(.0,.26,-.10,.92),INK,DIM,LIT,PAPER); person(p.at(.28,-.52,0,.62),arms=((-.34,.10),(.34,.10)),hair='long',skirt=True,v=LIT); [p.star(x,y,r,4,.3) for x,y,r in ((.95,.86,.09),(-.62,1.0,.07),(.98,-.36,.06))]
@page('WATER/point_blank_roar')
def point_blank(p):                                                                          # the dragon let loose straight out of the hand
    for i in range(7): a=-.75+i*.25; ray(p,a,.95,1.22,.09,-.15,0)
    for a,L in ((2.7,.5),(3.1,.62),(3.5,.5)): ray(p,a,.95,.95+L*.4,.07)
    sh(p,[(-1.12,-.20),(-.62,-.17),(-.62,.17),(-1.12,.20)],DIM); q=p.at(-.52,0,-PI/2,.52); hand(q); z=p.at(.10,-.02,0,.86); [fl(z,-.30,.0,a,.55,.26,0,255) for a in (2.4,3.9)]; dragonhead(z)
@page('WATER/aqua_curtain')
def aqua_curtain(p):
    B=lambda y:.16*sin(y*3); X=np.linspace(-.92,.92,8)
    for k in range(7):
        x0,x1=X[k],X[k+1]; b=-.72+.10*(k%2); pts=[(x0,.80)]+[(x1,.80)]+[(x1,b)]+bez((x1,b),(x1-.05,b-.18),(x0+.05,b-.18),(x0,b),8); sh(p,pts,(LIT,255,DIM)[k%3],.028); p.s(bez(((x0+x1)/2,.66),((x0+x1)/2-.05,.2),((x0+x1)/2+.05,-.2),((x0+x1)/2,b+.12),12),.035,.012,v=0)
    sh(p,[(-1.02,.78),(1.02,.78),(.96,.98),(-.96,.98)],PAPER); [p.s([(x-.06,.94),(x+.06,.82)],.03,v=0) for x in np.linspace(-.8,.8,9)]; [p.drop(x,-1.0,.055) for x in (-.70,-.24,.24,.70)]
    for x,y in ((-.45,.18),(.38,.0)): [p.s(ell(x,y,r,r*.8),.03,v=0) for r in (.10,.20)]
@page('WATER/cascade_destroyer')
def cascade(p):
    for k,(y,x) in enumerate(((.62,-.10),(.10,.06),(-.46,.20))): wave(p,x,y,.84+.10*k,1,(LIT,255,LIT)[k],255)
    [rock(p,x,y,s,x*3,int(30+9*x)) for x,y,s in ((.98,.72,.10),(1.02,.20,.09),(-.92,-.05,.08))]; [p.drop(x,y,r) for x,y,r in ((.55,1.06,.06),(.86,.98,.045),(-.86,.70,.05))]
@page('WATER/holy_water_assassination_bullet')
def holy_bullet(p):
    q=p.at(0,0,-.30)
    for k in range(4): x,rx,ry=-.86+k*.40,.12+.03*k,.27+.06*k; sh(q,ell(x,0,rx,ry),DIM if k%2 else 255,.03); q.p(ell(x,0,rx-.055,ry-.07),PAPER)
    [q.s([(-1.1,y),(-.2,y*.8)],.05,.015) for y in (-.12,.12)]; b=bez((.10,.20),(.55,.22),(.95,.14),(1.22,0),14); sh(q,b+[(x,-y) for x,y in b[::-1]],LIT); q.p([(x,-y) for x,y in b]+[(.10,0)],DIM); q.s([(.26,-.19),(.26,.19)],.035,v=0); q.s([(.40,.09),(.92,.07)],.045,.02,v=PAPER)
    sh(q,[(.55,.03),(.55,.30),(.61,.30),(.61,.03)],PAPER,.02) if False else None
    p.star(.10,.84,.26,4,.30,v=PAPER); p.star(-.10,-.84,.16,4,.30); p.star(.94,-.72,.12,4,.3); p.star(-.90,.72,.12,4,.3)

# ------------------------------------------------------------------ Dark
def smoke(p,L,v=DIM):
    for x,y,a,l,w in L: fl(p,x,y,a,l,w,.25,v)
@page('DARK/death_thrust')
def death_thrust(p):                                                                         # one point, straight through
    q=p.at(-.62,-.62,-PI/4); T=[(0,2.42),(.20,1.55),(.52,.95),(.36,1.02),(.46,.42),(.24,.62),(.20,.10)]
    sh(q,T+[(-x,y) for x,y in T[::-1]],DIM,.05); q.p([(x*.80,.10+(y-.10)*.93) for x,y in T]+[(-x*.80,.10+(y-.10)*.93) for x,y in T[::-1]],0); q.p([(x*.72,.10+(y-.10)*.91) for x,y in T]+[(-x*.72,.10+(y-.10)*.91) for x,y in T[::-1]],INK)
    katana(q,1.95,True,1.25)
    for f in (1,-1): [q.s([(f*x,y),(f*(x+.02),y-L)],.055,.01,v=v) for x,y,L,v in ((.72,1.15,.75,255),(.90,.70,.55,DIM),(.62,.35,.40,LIT))]
    stars(p,((.98,.30,.08),(.30,.98,.08)))
def death_thrust(p):                                                                         # one point, straight through
    for r,v in ((1.02,255),(.74,DIM),(.46,INK)): p.o(0,0,r,.17,0); p.o(0,0,r,.09,v if v!=INK else LIT)
    for i in range(10): a=i*TAU/10+.2; ray(p,a,.55,1.14,.07)
    q=p.at(-.62,-.62,-PI/4); smoke(q,((-.05,.5,2.3,.5,.22),(.06,.7,.8,.5,.22),(-.04,1.0,2.2,.45,.20),(.05,1.2,.9,.4,.18)),INK); katana(q,2.05,True,1.15)
@page('DARK/black_blade')
def black_blade(p):
    q=p.at(.02,-.42,0,1.02); smoke(q,((-.10,.15,2.5,.62,.28),(.10,.25,.6,.62,.28),(-.10,.60,2.3,.62,.28),(.10,.72,.8,.60,.26),(-.05,1.05,2.1,.50,.24),(.10,1.12,.95,.46,.22))); smoke(q,((-.06,.35,2.4,.40,.18),(.08,.50,.7,.40,.18),(-.04,.85,2.2,.40,.18)),255)
    katana(q,1.62,True,1.7); stars(p,((-.80,.72,.10),(.84,.30,.08),(-.72,-.60,.07),(.70,-.72,.10)))
@page('DARK/deep_black_blade')
def deep_blade(p):
    p.d(0,.08,.98,0); p.d(0,.08,.95,LIT); p.o(0,.08,.86,.03,0); q=p.at(.0,-.48,0,1.0)
    for f in (1,-1): [fl(q,f*.12,y,PI/2-f*a,L,.36,.18*f,INK) for y,a,L in ((.10,1.15,.72),(.46,.90,.78),(.84,.62,.70),(1.14,.36,.56))]
    katana(q,1.72,True,2.5); [q.s(bez((f*.16,.2),(f*.30,.5),(f*.18,.8),(f*.30,1.1),12),.03,.01,v=DIM) for f in (1,-1)]
def deep_blade(p):
    p.d(0,.10,.92,0); p.d(0,.10,.89,DIM); p.d(0,.10,.70,0); p.d(0,.10,.67,255); q=p.at(.02,-.46,0,1.0); smoke(q,((-.14,.10,2.7,.70,.32),(.14,.20,.45,.70,.32),(-.14,.55,2.4,.74,.32),(.14,.68,.75,.74,.32),(-.08,1.0,2.1,.62,.28),(.12,1.10,1.0,.56,.26)),INK); katana(q,1.70,True,2.3); [p.p(ell(x,y,.03,.09),PAPER) for x,y in ((-.52,.42),(.60,.36),(-.60,-.05),(.56,-.1))]
@page('DARK/avidya_wild_slash')
def wild_slash(p):
    for x,y,a,r,w,v in ((-.40,.46,.5,.80,.24,DIM),(.42,.36,2.2,.80,.24,255),(-.34,-.48,-1.2,.80,.24,255),(.42,-.42,3.6,.80,.24,DIM)): crescent(p.at(x,y,a),-.35,0,r,-1.1,1.1,w,v)
    crescent(p.at(0,0,.75),-.50,0,1.06,-1.25,1.25,.40,LIT); cutlight(p,0,0,-.7,1.1,.10,PAPER); stars(p,((.92,.92,.08),(-.95,.0,.07),(.0,-1.02,.07)))
@page('DARK/black_moon')
def black_moon(p):
    for r,v in ((1.08,255),(.92,DIM)): p.d(0,0,r+.03,0); p.d(0,0,r,v)
    for i in range(12): a=i*TAU/12+.1; fl(p,.80*cos(a),.80*sin(a),a+.6,.38,.24,.3,DIM if i%2 else LIT)
    p.d(0,0,.80,0); p.d(0,0,.77,INK); p.s(arc(0,0,.66,1.4,3.3,30),.06,.015,v=PAPER); p.s(arc(0,0,.52,1.7,2.8,20),.03,.01,v=PAPER); [p.o(x,y,r,.03,DIM) for x,y,r in ((.26,.12,.17),(-.08,-.34,.12),(.32,-.36,.08),(-.02,.42,.09))]
@page('DARK/iai_slash')
def iai(p):                                                                                  # drawn, cut, over: the sheath is still in the hand
    crescent(p,-.20,-.62,1.25,.05,1.75,.34,255); crescent(p,-.20,-.62,.86,.20,1.60,.16,DIM); q=p.at(-.34,-.38,-.98); katana(q,1.62,True,1.15)
    z=p.at(-.44,-.52,2.30); sh(z,bez((-.10,-.20),(-.10,.30),(-.04,.62),(.06,.98),12)+bez((.18,.94),(.12,.6),(.10,.3),(.10,-.20),12),INK) if False else None
    s=p.at(-.26,-.78,-1.30); sh(s,bez((-.09,-.80),(-.10,-.2),(-.06,.4),(.04,.92),14)+bez((.17,.90),(.10,.4),(.09,-.2),(.09,-.80),14),DIM); s.s(bez((-.04,-.74),(-.05,-.2),(.0,.4),(.09,.84),14),.025,v=PAPER); sh(s,[(-.12,-.86),(.12,-.86),(.12,-.72),(-.12,-.72)],PAPER,.02); stars(p,((.82,.60,.16),(.40,.98,.08),(1.0,.10,.07)))
@page('DARK/dimension_slash_equinox')
def equinox(p):                                                                              # day on one side of the cut, night on the other
    R=.96; p.d(0,0,R+.05,0); q=p.at(0,0,-.55); q.p([(R*cos(a),R*sin(a)) for a in np.linspace(PI/2,PI*1.5,40)],PAPER); q.p([(R*cos(a),R*sin(a)) for a in np.linspace(-PI/2,PI/2,40)],INK)
    for i in range(9): a=PI*.58+i*PI*.105; q.p([(-.42+.28*cos(a+.12-PI*0),.28*sin(a+.12)),(-.42+.46*cos(a),.46*sin(a)),(-.42+.28*cos(a-.12),.28*sin(a-.12))],DIM) 
    q.d(-.42,0,.26,0); q.d(-.42,0,.22,LIT); crescent(q,.46,0,.32,-2.6,1.2,.18,PAPER,False,.0); [q.star(x,y,r,4,.3,v=PAPER) for x,y,r in ((.30,.58,.08),(.62,.46,.05),(.70,-.40,.06),(.28,-.62,.09),(.22,.26,.04))]
    L=bez((0,1.32),(.10,.5),(.10,-.5),(0,-1.32),20); sh(q,L+mir(L)[::-1],PAPER,.05); q.s([(0,1.0),(0,-1.0)],.03,.03,v=INK)
    for f in (1,-1): [rock(q,f*.22,f*(1.04+.13*k),.055,k,3+k) for k in (0,1)]
@page('DARK/dark_cloak')
def dark_cloak(p):
    smoke(p,((-.56,.10,2.4,.70,.36),(.56,.10,.74,.70,.36),(-.70,-.40,2.8,.55,.32),(.70,-.40,.34,.55,.32),(-.30,.50,2.0,.66,.32),(.30,.50,1.14,.66,.32),(0,.6,1.57,.62,.34))); smoke(p,((-.50,-.75,3.0,.62,.30),(.50,-.75,.14,.62,.30)),255)
    C=bez((0,.62),(.36,.52),(.62,.10),(.78,-1.02),18); sh(p,C+[(.44,-.86),(.22,-1.06),(0,-.86),(-.22,-1.06),(-.44,-.86)]+mir(C)[::-1],INK); [p.s(bez((f*.10,.30),(f*.22,-.1),(f*.30,-.5),(f*(.36+.10*0),-.84),10),.03,.012,v=DIM) for f in (1,-1)]
    q=p.at(0,-.06,0,1.15); q.d(0,.52,.22,0); q.p(bez((0,.86),(.24,.82),(.28,.50),(.18,.30),12)+mir(bez((0,.86),(.24,.82),(.28,.50),(.18,.30),12))[::-1],DIM); q.p(ell(0,.50,.145,.18),INK); [q.p([(f*.03,.50),(f*.10,.54),(f*.09,.48)],PAPER) for f in (1,-1)]
    s=p.at(0,-.22,-.80,.80); katana(s.at(0,-.42),1.35,False)
@page('DARK/shadow_embrace')
def shadow_embrace(p):
    p.p(ell(0,-.92,1.05,.22),INK)
    for f in (1,-1):
        for x,h,a in ((.90,.62,-.20),(.62,1.02,-.05),(.32,1.30,.0)):
            q=p.at(f*x,-.95,0,1,f); T=bez((0,0),(.12,h*.4),(.10,h*.7),(-.10,h*.86),14); q.s(T,.24,.17,v=0); q.s(T,.16,.10,v=DIM); hand(q.at(-.16,h*.92,.75,.40),DIM,INK)
    person(p.at(0,-.10,0,.92),arms=((-.22,-.10),(.22,-.10)),hair='short',v=PAPER,v2=LIT); [p.s(arc(0,-.30,.44+.10*k,PI+.4,TAU-.4,20),.07,.03,v=DIM) for k in (0,1)]
    [p.p([(x-.05,y),(x,y+.03),(x+.05,y),(x,y-.03)],PAPER) for x,y in ((-.70,-.90),(-.58,-.90),(.58,-.90),(.70,-.90))]
@page('DARK/black_hole_collapse')
def collapse(p):                                                                             # the hole falls in on itself and takes everything with it
    for i in range(8): a=i*TAU/8+.2; q=p.at(0,0,a); sh(q,[(.40,-.03),(1.02,-.17),(.90,0),(1.02,.17),(.40,.03)],255 if i%2 else DIM,.03); rock(p,*pol(1.02,a+PI/8),.10 if i%2 else .075,a,i+3)
    p.d(0,0,.64,0); p.d(0,0,.60,LIT); p.d(0,0,.50,0); p.d(0,0,.47,PAPER); p.d(0,0,.38,0); p.d(0,0,.36,INK)
    q=p.at(0,0,-.35); L=[(1.12*cos(a),.24*sin(a)) for a in np.linspace(PI*.90,PI*2.10,44)]; I=[(1.02*cos(a),.12*sin(a)-.0) for a in np.linspace(PI*2.05,PI*.95,44)]; sh(q,L+I,PAPER,.05); q.s([(1.06*cos(a),.18*sin(a)) for a in np.linspace(PI*1.1,PI*1.9,30)],.03,.01,v=DIM); p.star(0,.12,.13,4,.25,v=PAPER)
def collapse(p):                                                                             # the hole falls in on itself and takes the ground with it
    for i in range(16): a=i*TAU/16; q=p.at(0,0,a); sh(q,[(.52,-.02),(1.14,-.13),(1.02,0),(1.14,.13),(.52,.02)],255 if i%2 else DIM,.025)
    for r,w,v in ((.60,.10,LIT),(.46,.05,PAPER)): p.o(0,0,r,w+.07,0); p.o(0,0,r,w,v)
    p.d(0,0,.40,0); p.d(0,0,.37,INK); q=p.at(0,0,-.35); q.s(ell(0,0,1.12,.20,PI*.93,PI*2.07,40),.17,v=0); q.s(ell(0,0,1.12,.20,PI*.93,PI*2.07,40),.09,v=PAPER); p.star(0,.0,.16,4,.25,v=PAPER)
    [rock(p,*pol(.84,a),s,a,int(a*7)) for a,s in ((.6,.13),(2.0,.12),(2.9,.10),(4.1,.13),(5.5,.12))]
@page('DARK/black_crescent_moon')
def black_crescent(p):
    for x,y,a,L,w in ((.50,.75,.9,.40,.24),(.82,.35,.5,.42,.24),(.90,-.10,.0,.42,.24),(.75,-.55,-.4,.42,.24),(.36,-.88,-.8,.36,.22)): fl(p,x-.05,y,a+.5,L,w,.25,DIM)
    crescent(p,-.10,0,1.0,-1.75,1.75,.56,INK,False,.05); [p.s([(-.10+pol(1.0-k*.52*sin(PI*t)**.75,-1.75+3.5*t)[0],pol(1.0-k*.52*sin(PI*t)**.75,-1.75+3.5*t)[1]) for t in np.linspace(b,1-b,40)],w,.01,v=PAPER) for k,b,w in ((.12,.10,.035),(.86,.16,.03))]
    katana(p.at(-.30,-.34,-.15,.62),1.62,True,1.2); stars(p,((-.85,.70,.12),(-.95,-.10,.07),(-.70,-.76,.10),(-.40,1.0,.06)))
@page('DARK/black_star')
def black_star(p):
    for i in range(10): a=i*TAU/10+PI/10+PI/2; ray(p,a,.62,1.12,.08)
    p.star(0,0,1.08,5,.44,v=0); p.star(0,0,1.0,5,.44,v=DIM); p.star(0,0,.80,5,.44,v=0); p.star(0,0,.74,5,.44,v=INK); [p.s([(0,0),pol(.66,PI/2+i*TAU/5)],.03,.01,v=PAPER) for i in range(5)]; p.d(0,0,.13,PAPER); p.d(0,0,.08,INK)

# ------------------------------------------------------------------ Wind
def windsword(q,L=1.8,w=.24):
    """a sword that is wind held in shape"""
    broadsword(q,L,w,tip=.5,guard=.10); [gust(q,f*.06,.0,PI/2-f*1.45,.44,.075,LIT if f<0 else 255,f) for f in (1,-1)]; [q.s(bez((-w*.8,y),(-w*.2,y+.10),(w*.2,y-.04),(w*.8,y+.10),8),.03,v=0) for y in (.35,.70,1.05)]
@page('WIND/kamaitachi')
def kamaitachi(p):
    for k,(x,y,r,w,v) in enumerate(((-.62,-.42,.62,.18,DIM),(-.46,-.24,.90,.26,255),(-.30,-.06,1.18,.36,LIT))): crescent(p.at(x,y,.60),0,0,r,-1.0,1.0,w,v)
    gust(p,-1.05,.42,.5,.62,.08); gust(p,-.30,-.98,.5,.62,.08,255,-1); stars(p,((.96,-.66,.07),(-.70,.98,.07)))
@page('WIND/gust_lane')
def gust_lane(p):                                                                            # a road of wind, and someone running on it
    for f in (1,-1): B=bez((f*.12,.60),(f*.24,.1),(f*.55,-.5),(f*1.05,-1.02),18); sh(p,B+[(f*.55,-1.02)]+bez((f*.55,-1.02),(f*.30,-.5),(f*.13,.1),(f*.05,.60),18),LIT if f<0 else DIM)
    for y,w,s in ((-.86,.42,.10),(-.52,.29,.08),(-.24,.20,.06),(-.02,.14,.05)): p.p([(-w,y-s),(0,y+s*.8),(w,y-s),(w*.9,y),(0,y+s*2),(-w*.9,y)],255)
    [gust(p,f*.30,y,PI/2-f*1.25,L,.085,255,f) for f in (1,-1) for y,L in ((.42,.44),(.02,.50))]; person(p.at(0,.36,0,.66),arms=((-.36,.0),(.34,.30)),hair='spiky',stride=.08,cloak=DIM)
@page('WIND/spirit_storm')
def spirit_storm(p):                                                                         # the arrow of the wind spirit
    for k in range(3): crescent(p.at(-.10-.30*k,-.10-.30*k,PI/4),-.62,0,.86-.10*k,-.95,.95,.20,(LIT,255,DIM)[k])
    q=p.at(.10,.10,-PI/4); [fl(q,f*.07,.20-.32*k,PI/2+PI+f*(-.55),.66,.24,.2*f,255 if k%2 else DIM) for k in range(3) for f in (1,-1)]; sh(q,[(-.05,-1.25),(.05,-1.25),(.05,.30),(-.05,.30)],PAPER); sh(q,[(0,1.20),(.36,.22),(.10,.36),(-.10,.36),(-.36,.22)],LIT); q.p([(0,1.20),(.36,.22),(.10,.36),(0,.36)],DIM); q.s([(0,.42),(0,1.0)],.03,.01,v=0); stars(p,((.96,-.10,.08),(-.10,.98,.08),(.98,.45,.05)))
@page('WIND/towering_tornado')
def towering(p): tornado(p.at(0,.0,0,.96)); [rock(p,x,y,s,x*4,int(9+x*8)) for x,y,s in ((-.80,-.46,.12),(.82,-.30,.10),(-.60,-.84,.08),(.62,-.80,.11))]; gust(p,-1.08,-.98,0,.52,.07); gust(p,1.08,-.98,PI,.52,.07,255,-1)
@page('WIND/slicing_wind_emperor')
def wind_emperor(p):                                                                         # a great winged blade of wind
    q=p.at(0,-.62,0,1.0); [sh(q.at(f*.08,.12,0,1,f),bez((0,-.05),(.40,-.10-.0),(.82-.10*k,.25+.20*k),(1.0-.12*k,.62+.22*k),12)+bez((1.0-.12*k,.62+.22*k),(.60-.06*k,.44+.18*k),(.30,.26+.10*k),(0,.18),12),(DIM,255,LIT)[k]) for k in range(3) for f in (1,-1)]
    windsword(q,1.78,.21); sh(q,[(-.26,-.62),(-.20,-.42),(-.10,-.54),(0,-.38),(.10,-.54),(.20,-.42),(.26,-.62)],PAPER,.025) if False else None; stars(p,((-.92,.86,.08),(.92,.86,.08),(-.78,-.86,.07),(.78,-.86,.07)))
@page('WIND/spirit_of_zephyr')
def zephyr(p):                                                                               # the sword of the spirit, bright, a halo of wind round it
    for i in range(16): a=i*TAU/16; ray(p,a,.66,1.14 if i%2 else .96,.06)
    p.o(0,0,.62,.17,0); p.o(0,0,.62,.10,LIT); [gust(p,*pol(.62,a),a+PI/2,.40,.09,255) for a in (0,TAU/3,2*TAU/3)]
    q=p.at(0,-.56,0,1.0); broadsword(q,1.74,.17,tip=.62,guard=.10); [sh(q,[(f*x,y) for x,y in bez((.02,.02),(.20,.16),(.36,.10),(.44,.34),8)+bez((.44,.34),(.46,.0),(.24,-.10),(.02,-.10),8)],PAPER) for f in (1,-1)]
@page('WIND/tornado_fang')
def tornado_fang(p):
    q=p.at(.05,.05,-PI/4-PI,.98); tornado(q,LIT,DIM,6,.72,-1.20,.62,.04); stars(p,((.98,.62,.08),(.60,.98,.06))); [gust(p,x,y,PI/4,.42,.07,255,c) for x,y,c in ((.22,-.62,-1),(-.70,.20,1))]
def sylph(q,v=PAPER):
    """the small wind spirit: long hair, leaf wings"""
    for f in (1,-1): [sh(q.at(f*.08,.16,0,1,f),bez((0,0),(.2,.30-.3*k),(.52,.52-.55*k),(.76,.40-.62*k),10)+bez((.76,.40-.62*k),(.50,.10-.40*k),(.22,-.02-.12*k),(0,-.08),10),255 if k else LIT) for k in (0,1)]
    B=bez((-.06,.66),(-.60,.70),(-.40,.10),(-.74,-.20),18); q.t(B,.28,0); q.t(B,.20,LIT); person(q,arms=((-.34,.36),(.40,.30)),hair='long',skirt=True,v=v,v2=LIT)
@page('WIND/sylphs_breath')
def sylphs_breath(p):
    sylph(p.at(-.50,.18,0,.86)); [gust(p,.02,.62-.28*k,-.10+.04*k,.84-.06*abs(k-1),.11,(255,LIT,255,DIM)[k],1 if k<2 else -1) for k in range(4)]; [p.at(x,y,a).p([(-.09,0),(0,.05),(.09,0),(0,-.05)]) for x,y,a in ((.10,-.62,.4),(.62,-.66,-.3),(.92,.98,.6),(.40,.95,-.2))]
@page('WIND/spirits_hushed_dance')
def hushed_dance(p):
    for r,v in ((1.02,255),(.78,LIT)): [p.t(arc(0,0,r,a,a+1.6,22),.20,0) or p.t(arc(0,0,r,a,a+1.6,22),.13,v) for a in (0,TAU/3,2*TAU/3)]
    for a in (PI/2,PI/2+TAU/3,PI/2+2*TAU/3): x,y=pol(.58,a); sylph(p.at(x,y,(a-PI/2)*0,.50))
    p.star(0,0,.13,4,.3)
@page('WIND/liable_tempest')
def liable_tempest(p):
    tornado(p.at(0,.02,0,.86)); [tornado(p.at(f*.72,-.30,0,.46),255,DIM,5) for f in (1,-1)]; [p.at(x,y,a).bolt(0,0,.24) for x,y,a in ((-.98,.36,.2),(1.0,.36,-.2))]
@page('WIND/gale_white_bow')
def white_bow(p): [gust(p,-1.08,y,0,.55,.07,255,c) for y,c in ((.62,1),(-.62,-1))]; bow(p.at(-.10,0,.10,.92),PAPER,LIT,wings=True); stars(p,((.92,.72,.10),(.92,-.62,.08)))
@page('WIND/swift_white_hawk')
def white_hawk(p): hawk(p.at(.02,-.14,-.12,.86)); [p.s([(-1.12,y),(-.62,y+.02)],.05,.01) for y in (-.42,-.62)]; stars(p,((.92,.72,.08),))
@page('WIND/heavenly_wind_ark')
def wind_ark(p):                                                                             # a ship of wind in the clouds
    sh(p,bez((-.98,.02),(-.86,-.46),(-.50,-.58),(0,-.58),14)+bez((0,-.58),(.56,-.58),(.90,-.36),(1.12,.22),14)+[(.80,-.02),(-.70,-.06)],LIT); p.p(bez((0,-.58),(.56,-.58),(.90,-.36),(1.12,.22),14)+[(.80,-.02),(.2,-.05)],DIM); [p.s([(-.84+.03*k,-.16-.13*k),(.84-.06*k,-.14-.13*k)],.024,v=0) for k in range(3)]
    sh(p,[(-.03,-.05),(.03,-.05),(.03,1.08),(-.03,1.08)],PAPER,.025)
    for x0,x1,y0,y1,v in ((.05,.72,.08,.92,PAPER),(-.05,-.66,.02,.80,LIT)): sh(p,[(x0,y1)]+bez((x0,y1),(x1*.8,y1*.8),(x1*1.1,y0+.25),(x1,y0),14)+[(x0,y0)],v); p.s(bez((x0+x1*.14,y1*.84),(x1*.6,y1*.64),(x1*.76,y0+.3),(x1*.70,y0+.06),10),.025,.01,v=0)
    sh(p,[(.03,1.08),(.40,1.0),(.03,.92)],DIM,.025); [sh(p,ell(x,y,r*1.5,r*.72),v,.03) for x,y,r,v in ((-.80,-.80,.24,PAPER),(.72,-.80,.26,PAPER),(-.30,-.88,.30,LIT),(.26,-.92,.30,PAPER))]; [gust(p,-1.12,y,0,.36,.06) for y in (.40,.72)]
@page('WIND/wind_blades_shower')
def blades_shower(p):
    for x,y,a,r,v in ((-.62,.74,-2.1,.50,DIM),(.10,.86,-2.1,.50,255),(.76,.66,-2.1,.50,DIM),(-.86,.12,-2.1,.50,255),(-.16,.18,-2.1,.62,LIT),(.56,.02,-2.1,.56,255),(-.60,-.52,-2.1,.50,DIM),(.12,-.50,-2.1,.60,LIT),(.80,-.62,-2.1,.44,255)): crescent(p.at(x-.02,y,-.62),-r*.75,0,r*.92,-.85,.85,.20,v); p.s([(x-.26,y+.10),(x-.42,y+.22)],.05,.01)
@page('WIND/spirit_of_boreas')
def boreas(p):                                                                               # the north wind as a spear, ice in its breath
    for k in range(5): y=-.86+k*.38; crescent(p.at(0,y),0,-.30,.62-.06*abs(k-2),.45,PI-.45,.16,255 if k%2 else DIM)
    q=p.at(0,0,0,1.05); spear(q,2.3,.98,.30,PAPER,LIT); [sh(q,[(f*.04,.12),(f*.46,.36),(f*.30,.06),(f*.40,-.14),(f*.04,-.02)],LIT if f<0 else DIM) for f in (1,-1)]
    for x,y,r in ((-.78,.66,.16),(.80,.58,.16),(-.80,-.52,.13),(.80,-.60,.13)): [p.s([(x-pol(r,a)[0],y-pol(r,a)[1]),(x+pol(r,a)[0],y+pol(r,a)[1])],.045) for a in (0,PI/3,2*PI/3)]
@page('WIND/slicing_wind_emperor_wintry_wind')
def wintry(p): windsword(p.at(-.46,-.56,-.75,.98)); [gust(p,x,y,.80,.44,.07,255,c) for x,y,c in ((-.92,.02,1),(.20,-.92,-1))]; [[p.s([(x-pol(r,a)[0],y-pol(r,a)[1]),(x+pol(r,a)[0],y+pol(r,a)[1])],.045) for a in (0,PI/3,2*PI/3)] for x,y,r in ((-.30,.72,.18),(.76,-.22,.18),(-.86,.70,.12),(.60,-.72,.12),(.20,1.02,.08))]
@page('WIND/slicing_wind_emperor_gale')
def gale(p): q=p.at(-.52,0,-PI/2,.96); [gust(p,-1.10,y,0,L,.08,(255,DIM)[k%2],1 if y>0 else -1) for k,(y,L) in enumerate(((.40,.62),(.68,.86),(-.40,.62),(-.68,.86)))]; windsword(q,1.75,.24); [p.s([(.90,f*.18),(.52,f*.46)],.06,.01) for f in (1,-1)]
@page('WIND/slicing_wind_emperor_mountain_retreat')
def mountain_retreat(p):                                                                     # the blow that carries the caster away over the hills
    sh(p,[(-1.12,-.92),(-.70,-.12),(-.52,-.34),(-.18,.36),(.12,-.16),(.30,.02),(.72,-.60),(1.12,-.92)],LIT); p.p([(-.18,.36),(.12,-.16),(.30,.02),(.72,-.60),(1.12,-.92),(.0,-.92),(-.02,-.3)],DIM); [p.p(L,PAPER) for L in ([(-.18,.36),(-.31,.09),(-.20,.13),(-.13,.02),(-.06,.12),(-.02,.08)],[(-.70,-.12),(-.80,-.31),(-.70,-.27),(-.60,-.25)])]
    B=bez((-.80,-.74),(-.30,.70),(.30,1.05),(.72,.62),20); p.s(B,.05,.16,v=0); p.s(B,.02,.09,v=255); q=p.at(.72,.42,.35,.62); person(q,arms=((-.44,.30),(.40,.0)),hair='spiky',stride=.12,cloak=INK); windsword(p.at(-.50,-.86,-1.15,.52))
@page('WIND/slicing_wind_emperor_whirlwind')
def whirlwind(p):
    for k in range(4): crescent(p.at(0,0,k*TAU/4),0,0,1.04,.05,1.5,.26,(LIT,255,DIM,255)[k]); 
    for k in range(2): p.t(arc(0,0,.62,k*PI,k*PI+2.4,24),.18,0); p.t(arc(0,0,.62,k*PI,k*PI+2.4,24),.11,DIM)
    windsword(p.at(-.36,-.36,-PI/4,.62))
@page('WIND/killing_kakara_blade')
def kakara(p):                                                                               # three blades that whirl round one point
    for k in range(3): q=p.at(0,0,k*TAU/3+.3); sh(q,bez((.10,-.14),(.55,-.42),(.98,-.30),(1.16,.26),18)+bez((1.16,.26),(.86,.02),(.50,.02),(.10,.16),18),LIT); q.p(bez((.10,-.14),(.55,-.42),(.98,-.30),(1.16,.26),18)+bez((1.16,.26),(.90,-.12),(.55,-.18),(.10,.0),18),DIM); q.s(bez((.30,.0),(.6,-.10),(.86,-.06),(1.04,.10),10),.03,.01,v=0); p.t(arc(0,0,1.10,k*TAU/3+.72,k*TAU/3+1.7,16),.10,255)
    p.d(0,0,.25,0); p.d(0,0,.21,PAPER); p.d(0,0,.11,INK)
@page('WIND/piercing_tornado_needle')
def needle(p):
    q=p.at(0,0,-PI/4); 
    for k in range(5): y=-.78+k*.30; r=.44-.065*k; o=ell(0,y,r,r*.30,PI*.98,PI*2.02,22); q.s(o,.17,v=0); q.s(o,.10,v=(255,DIM)[k%2])
    sh(q,[(-.085,-1.15),(.085,-1.15),(.06,.40),(0,1.30),(-.06,.40)],PAPER); q.p([(0,-1.15),(.085,-1.15),(.06,.40),(0,1.30)],LIT)
    for k in range(5): y=-.78+k*.30; r=.44-.065*k; o=ell(0,y,r,r*.30,PI*1.12,PI*1.88,18); q.s(o,.15,v=0); q.s(o,.085,v=(LIT,255)[k%2])
    stars(p,((.95,.42,.08),(.42,.95,.08)))

# ------------------------------------------------------------------ Anti-Magic
def black_flash(p,x,y,a,r,w,v=INK):
    q=p.at(x,y,a); crescent(q,-r*.45,0,r,-1.15,1.15,w+.10,PAPER,False,.05); crescent(q,-r*.45,0,r-.03,-1.12,1.12,w,v,False,.0)
def tatters(p,L):
    for x,y,a,l,w in L: fl(p,x,y,a,l,w,.3,INK)
@page('ANTI_MAGIC/demon_slayer_slash')
def black_slash(p):
    for k,(d,r,v) in enumerate(((-.50,.62,DIM),(-.16,.86,255))): crescent(p.at(d*.7+.10,d*.7+.10,PI/4),-r*.5,0,r,-1.1,1.1,.20,v)
    black_flash(p,.44,.44,PI/4,1.05,.36); tatters(p,((.86,.10,-.3,.34,.20),(.10,.90,1.9,.34,.20),(.72,.66,.8,.34,.20))); dweller(p.at(-.42,-.46,-PI/4,.88))
@page('ANTI_MAGIC/black_divider')
def black_divider(p):                                                                        # the great sword grown as tall as a tower, coming down
    q=p.at(.0,-.80,.0,1.0); [ray(p,a,.78,1.18,.07,0,.1) for a in (.2,.5,.9,PI-.2,PI-.5,PI-.9)]
    tatters(q,((-.26,.35,2.6,.50,.26),(.26,.35,.5,.50,.26),(-.28,.80,2.4,.55,.28),(.28,.80,.7,.55,.28),(-.26,1.25,2.2,.50,.26),(.26,1.25,.9,.50,.26),(0,1.70,1.6,.36,.26))); slayer(q,1.92)
    for f in (1,-1): p.s([(f*.30,-1.0),(f*1.05,-1.0)],.06,.01); rock(p,f*.76,-.80,.12,f,7+f); rock(p,f*.52,-.68,.07,f,3+f)
@page('ANTI_MAGIC/black_meteorite')
def black_meteor(p):                                                                         # he falls, spinning, with the whole weight of the sword
    a0=PI*.74
    for k,(da,L,w,v) in enumerate(((.40,1.05,.50,DIM),(-.40,1.05,.50,DIM),(.18,1.45,.54,INK),(-.18,1.40,.54,INK),(0,1.70,.50,255))): fl(p,.34,-.44,a0+da*.55,L,w,.12*(-1)**k,v)
    p.d(.34,-.44,.60,0); p.d(.34,-.44,.56,INK); p.s(arc(.34,-.44,.46,-1.9,1.2,26),.05,.015,v=PAPER); p.s(arc(.34,-.44,.46,1.7,4.0,26),.04,.012,v=PAPER); slayer(p.at(.10,-.10,PI+.78,.62)); [p.s([(x,-1.10),(X,-1.02)],.05,.01) for x,X in ((-.1,-.7),(.9,1.15))]; [rock(p,x,y,s,x,int(20+9*x)) for x,y,s in ((-.52,-.80,.10),(1.04,-.02,.09),(-.76,-.40,.07))]
@page('ANTI_MAGIC/black_hurricane')
def black_hurricane(p):
    for k in range(3): crescent(p.at(0,0,k*TAU/3+.4),0,0,1.10,-.1,1.75,.36,INK if k!=1 else DIM,False,.05); p.s(arc(0,0,1.0,k*TAU/3+.7,k*TAU/3+1.8,18),.035,.01,v=PAPER)
    for k in range(3): crescent(p.at(0,0,k*TAU/3+1.3),0,0,.68,-.1,1.6,.20,255)
    slayer(p.at(-.36,-.44,-PI/4+.05,.66)); stars(p,((.98,.86,.07),(-.98,.82,.07)))
@page('ANTI_MAGIC/black_form')
def black_asta(p):                                                                           # half of him is the demon: one horn, one black wing
    tatters(p,((.10,.30,.6,.66,.32),(.20,.10,.2,.72,.32),(.10,-.20,-.2,.62,.30)))
    q=p.at(.10,.12); sh(q,[(0,.0),(.30,.62),(.96,1.0),(.84,.58),(1.10,.34),(.86,.10),(.98,-.22),(.66,-.18),(.58,-.52),(.30,-.24)],INK,.05); [q.s([(.04,.04),e],.035,.015,v=DIM) for e in ((.84,.58),(.86,.10),(.66,-.18))]; q.s([(.30,.62),(.96,1.0)],.03,.01,v=PAPER)
    slayer(p.at(-.72,-.14,.30,.62)); z=p.at(-.04,-.08,0,1.24); person(z,arms=((-.46,-.06),(.44,-.02)),hair='spiky',v=LIT,v2=INK,face=PAPER)
    z.p([(.0,.36),(.145,.45),(.145,.55),(.05,.60),(.03,.50),(.06,.44)],INK); z.p([(.04,.485),(.11,.51),(.10,.46)],PAPER); sh(z,bez((.04,.68),(.10,.80),(.26,.80),(.36,1.06),12)+bez((.36,1.06),(.44,.80),(.34,.64),(.17,.58),12),INK); [z.s([(.10+.07*k,.75+.04*k*k),(.20+.05*k,.66+.04*k)],.02,v=PAPER) for k in range(3)]; sh(z,[(-.20,.60),(.20,.60),(.20,.545),(-.20,.545)],DIM,.015)
@page('ANTI_MAGIC/bull_thrust')
def bull_thrust(p): [ray(p,a,.80,1.18,.08) for a in (.0,.35,-.35,PI,PI-.35,PI+.35)]; dweller(p.at(0,-.46,0,.92)); wolfbull(p.at(0,-.22,0,.96))
def ink_katana(q,L=1.75): katana(q,L,True,1.15)
@page('ANTI_MAGIC/infinite_slash')
def infinite_slash(p):                                                                       # the loop without an end, cut in the air
    T=[(1.02*cos(t)/(1+.35*sin(t)**2),.86*sin(t)*cos(t)*1.35/(1+.35*sin(t)**2)*1.15) for t in np.linspace(0,TAU,90)]; p.s(T,.34,v=0); p.s(T,.26,v=PAPER); p.s(T,.19,v=INK); p.s(T[4:40],.03,.01,v=PAPER); p.s(T[50:86],.03,.01,v=PAPER)
    [cutlight(p,x,y,a,.42,.07,255) for x,y,a in ((-.60,.80,.4),(.62,.80,-.4),(-.60,-.80,-.4),(.62,-.80,.4))]; ink_katana(p.at(-.40,-.62,-.62,.88))
@page('ANTI_MAGIC/infinite_slash_equinox')
def infinite_equinox(p):                                                                     # one cut; day and night fall apart along it
    R=1.0; [p.at(.09*f*cos(-.6+PI/2),.09*f*sin(-.6+PI/2)).p([(0,0)]+arc(0,0,R,-.6+(0 if f>0 else PI),-.6+PI*(1 if f>0 else 2),40),INK if f>0 else PAPER) for f in (1,-1)]
    q=p.at(0,0,-.6); q.star(0,.56,.22,8,.55,v=PAPER); q.p(arc(0,-.56,.20,0,TAU,30),INK); q.p(arc(.08,-.50,.17,0,TAU,30),PAPER); [q.star(x,y,r,4,.3,v=PAPER) for x,y,r in ((-.55,.40,.07),(.52,.42,.06),(.30,.80,.04))]; [q.star(x,y,r,4,.3,v=INK) for x,y,r in ((-.52,-.42,.07),(.55,-.36,.05))]
    z=p.at(-.52*cos(-.6),-.52*sin(-.6),-.6-PI/2); ink_katana(z.at(0,0,0,1.0),1.85); [cutlight(p,x,y,a,.40,.07,255) for x,y,a in ((-.92,.90,-.6),(.94,-.88,-.6))]
def infinite_equinox(p):                                                                     # one cut that closes the whole ring
    R=1.02; p.d(0,0,R+.04,0); p.p(arc(0,0,R,-.6,PI-.6,40),INK); p.p(arc(0,0,R,PI-.6,TAU-.6,40),PAPER); p.o(0,0,R-.03,.03,DIM)
    for x,y,v in ((-.28,.44,PAPER),(.28,-.44,INK)): q=p.at(x,y,-.6,.50); q.s([(1.02*cos(t)/(1+.35*sin(t)**2),1.2*sin(t)*cos(t)/(1+.35*sin(t)**2)) for t in np.linspace(0,TAU,60)],.16,v=v)
    q=p.at(0,0,-.6-PI/2); L=bez((0,1.32),(.13,.5),(.13,-.5),(0,-1.32),20); sh(q,L+mir(L)[::-1],PAPER,.05); ink_katana(q.at(-.06,-.52,0,.98)); [rock(q,f*.30,f*1.10,.06,1,5) for f in (1,-1)]
