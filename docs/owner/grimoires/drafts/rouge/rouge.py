"""ROUGE, the cat of the Red Thread of Fate: the mod's first cube cat (tools/gen_rouge_cat.py, 0.49) grown up: the same square head, gold eyes, three woven reds and upright seat,
with joints, a slim body wound of threads you can see, and a long tail that ends as a loose thread. X right, -Y front, Z up; she stands in the file, the clips sit her down.
rouge.py <folder>: writes geo, skin and glow for three levels of detail"""
import sys,os; sys.dont_write_bytecode=True; HERE=os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0,HERE+'/../salamander')
import sal_core as S; from sal_core import *
S.RAMP['rouge']={}
#         groove  shade   body    lit     edge          the three reds of the first cat; none leans to pink
REDS=[hx('260307 4c070c 86101a a8161c c42420'),hx('2e0407 6a0a10 a01218 c01c1c d8301f'),hx('1a0206 300509 540a11 6e0f16 8a1a1c')]
GLOW=hx('8e0408 dc0a14 ff2a22')
def wound(w,h,rng,across=True,dark=False,glow=0.):
    """threads laid side by side round the limb, two pixels each: lit above, dark below; here and there a bundle runs over them the other way"""
    H,W=(h,w) if across else (w,h); im=np.zeros((H,W,3)); L=np.zeros((H,W,3)); y,x=np.mgrid[0:H,0:W]; o=rng.integers(0,3); s=y+(x+o)//7; t=s//2; r=s%2; k=(t+(x+t%3*5)//15+o)%3
    if dark: k=np.where(k==1,0,2)
    lv=np.where(r==0,2.9,1.6)+(rng.random((H,W))<.04)*-.5
    for q in range(max(1,H*W//260)):                       # a bundle over the winding: its shadow, then three threads
        c=rng.integers(0,W+H); d=y+x//2-c*2//3
        on=(d>=0)&(d<4); lv=np.where(d==4,.2,lv); lv=np.where(on,np.where(d%2==0,3.5,1.9),lv); k=np.where(on,0 if dark else 1,k)
    if H>4: lv[0]+=.5; lv[-1]-=.8
    lv=np.clip(lv,0,4); 
    for i in range(3): m=k==i; im[m]=REDS[i][np.round(lv).astype(int)][m]
    if glow:                                               # some threads carry the light
        for q in range(max(1,round(H*glow))): a=rng.integers(0,max(1,H//2)); m=(t==a)&(r==0)&(x%9<7); im[m]=GLOW[1]; L[m]=GLOW[1]*.7
    return (im,L) if across else (im.transpose(1,0,2)[::-1],L.transpose(1,0,2)[::-1])
EYE=('.kkkkkk.','kkOOOOkk','kGGYsYGk','.GYYsWYG','..OGsGO.')                      # the lid lies low on the eye: calm, a little proud
def paint(c,w,h,side,m,rng):
    t=c.tag; along=c.k.get('along'); L=np.zeros((h,w,3))
    if c.mat=='thread':                                    # one single thread, twisted
        y,x=np.mgrid[0:h,0:w]; v=np.where((x+y)%3==0,2,1) if c.k.get('hot') else np.where((x+y)%3==0,0,1); im=(GLOW if c.k.get('hot') else REDS[1][[2,4]])[v]; L=im*(.9 if c.k.get('hot') else .25)
    elif t=='ear' and side=='front': im,_=wound(w,h,rng,False,True); im=im*.55
    elif t=='lid': im,_=wound(w,h,rng,True); im[-3:-1,1:-1]=(20,2,5); im[-4,[0,-1]]=(20,2,5); im[-3:-1,w//2-2:w//2+2]=im[0,0]
    else:
        ac=side in('front','back','left','right') if along!='y' else side in('front','back'); im,L=wound(w,h,rng,ac,c.mat=='dark',c.k.get('glow',0.) if side!='under' else 0)
    if side=='under': im=im*.62; L=L*0
    if side=='top': im=im*1.08
    if t=='head' and side=='front':
        E=EYE if w>20 else('kkkkk','GYsYG','OYsYO') if w>11 else('kkk','YYk'); a=len(E[0]); z=h-round(h*.36)-len(E)
        for s in(0,1):
            for i,row in enumerate(E):
                for j,q in enumerate(row):
                    X=1+j if s==0 else w-2-j
                    if q=='.' or not 0<=X<w: continue
                    col={'k':(24,3,6),'G':(236,160,28),'Y':(255,214,64),'W':(255,252,214),'O':(168,86,12),'s':(26,5,5)}[q]; im[z+i,X]=col
                    if q in'GYW': L[z+i,X]=np.array(col)*.9
    if t=='muzzle' and side=='front': im[-1,1:-1]=(44,5,9); im[-2:,w//2-(w%2==0):w//2+1]=(44,5,9)
    if t=='paw' and side=='front' and w>4: im[1:,[w//3,w-1-w//3]]=(34,4,8)
    if c.mat=='nose': im[:]=(30,4,8); im[0]=(92,12,18)
    return np.dstack([im,np.full((h,w),255.)]),L
S.paint=paint
def rouge():
    m=Model('rouge','rouge',2.6); m.W0=256; C,B,limb=m.C,m.bone,m.limb; SK=('top','left','right','under'); RD=('front','left','right','back'); W='weave'
    B('root',None,(0,0,0)); B('body','root',(0,5,9.6)); B('chest','body',(0,-1,10)); B('neck','chest',(0,-6.4,12)); B('head','neck',(0,-7.6,14.4))
    # a slim trunk: hips, a narrow waist, a proud chest
    C('body',W,(0,4.6,9.6),(5.8,6.8,6.2),along='y',glow=.12); C('body',W,(0,.3,9.8),(4.7,4.6,5.2),along='y',lod=1); C('chest',W,(0,-3.8,9.7),(5.6,6.2,6.6),along='y',glow=.12); C('chest',W,(0,-7.2,9.9),(4,1.2,4.6),lod=1,faces=('front','top','left','right','under'))
    limb('neck',W,(0,-5.8,11.6),(0,-8.2,15.4),3.9,4,1.1,along='y',faces=SK)
    for i,(y,z,w,h) in enumerate(((-6.2,12.4,4.7,4.8),(-7,13.7,4.5,4.6))): C('neck','thread',(0,y,z),(w,.62,h),E3(-58,0,0),lod=0,hot=i==1)          # two threads tied round the neck instead of a collar
    C('body','thread',(0,1.2,9.8),(5.1,.55,5.6),E3(0,0,7),lod=0); C('chest','thread',(0,-1.5,9.8),(5.4,.55,6),E3(0,0,-9),lod=0)
    h=V(0,-7.6,14.4); H=lambda mat,c,z,R=None,p='head',**k:C(p,mat,h+Vector(c),z,R,**k)
    H(W,(0,-2.8,3),(9.4,7.6,7.6),tag='head',glow=.08); H(W,(0,-2.9,1.3),(10.3,5.4,3.6),lod=1,faces=('left','right','top','under','front','back')); H(W,(0,-2.6,7),(6.8,5.4,.8),lod=0,along='y',faces=('front','top','left','right','back')); H(W,(0,1.4,3),(7.4,1.2,5.6),lod=0,faces=('back','top','left','right','under'))
    H(W,(0,-7.2,.9),(4.4,1.8,2.5),tag='muzzle',lod=1,faces=('front','top','left','right','under')); H('dark',(0,-6.9,-.7),(2.8,1.6,.9),lod=0,faces=('front','left','right','under')); H('nose',(0,-8.2,1.9),(1.3,.5,.75),lod=0,faces=('front','top','left','right'))
    B('lid','head',h+V(0,-6.7,4.8)); H(W,(0,-6.72,3.35),(8.6,.16,2.7),p='lid',lod=1,tag='lid',faces=('front',))
    for s in(-1,1):
        N='l' if s<0 else 'r'                               # as in arc_rouge.geo.json: _l is the file's +x side (see post)
        N={'l':'r','r':'l'}[N]
        for i in range(2): H('thread',(s*4.4,-7.5,1.5-i*1.),(4.4,.24,.24),E3(0,s*(8-i*16),-s*16),lod=0,faces=('front','top','back'))    # whiskers: loose ends
        e=h+V(s*3.1,-2.6,6.6); B('ear_'+N,'head',e,(0,0,0)); Q=E3(0,s*9,0)
        for lv,(z,w,l,d) in enumerate(((1.1,3.9,2.4,2.4),(3.1,2.7,1.8,1.9),(4.6,1.4,1.5,1.4))): C('ear_'+N,W if lv<2 else 'dark',e+Q@V(0,0,z),(w,d,l),Q,tag='',lod=(2,2,1)[lv],faces=('front','back','left','right','top'))
        C('ear_'+N,'dark',e+Q@V(-s*.1,-1.2,1.9),(2.2,.3,2.9),Q,tag='ear',lod=0,faces=('front',))
        # front leg
        a,b,w_=V(s*1.75,-4.6,8.4),V(s*1.75,-3.9,4.7),V(s*1.75,-4.8,1.3); B('arm_'+N,'chest',a); B('forearm_'+N,'arm_'+N,b); B('hand_'+N,'forearm_'+N,w_)
        limb('arm_'+N,W,a+V(s*.35,0,.6),b,2.5,3.1,1.12,(0,1,0),lod=2,faces=SK); limb('forearm_'+N,W,b+V(0,0,.3),w_,2.1,2.3,1.06,(0,1,0),lod=2,faces=SK); C('hand_'+N,W,w_+V(0,-.7,-.45),(2.6,3.6,1.7),tag='paw',faces=('front','top','left','right','back','under'),lod=1); C('forearm_'+N,'thread',b.lerp(w_,.55),(2.5,2.7,.5),E3(0,s*8,0),lod=0,faces=RD,hot=0)
        # hind leg: thigh, hock, long foot
        a,b,w_=V(s*2.3,5.2,8.8),V(s*2.6,3.6,5),V(s*2.6,7,1.7); B('leg_'+N,'body',a); B('shin_'+N,'leg_'+N,b); B('foot_'+N,'shin_'+N,w_)
        limb('leg_'+N,W,a+V(0,.4,.6),b+V(0,.2,-.3),2.9,5,1.1,(0,-1,0),lod=2,glow=.1); limb('shin_'+N,W,b,w_,2,2.5,1.16,(0,-1,0),lod=2,faces=SK); C('foot_'+N,W,w_+V(0,-1.7,-.85),(2.6,5.2,1.7),tag='paw',faces=('front','top','left','right','back','under'),lod=1)
        # threads that stand off the winding: round the thigh, the upper arm, the paw; loose ends at the elbow and the heel
        a,b=V(s*2.3,5.6,8.8),V(s*2.6,3.6,5); C('leg_'+N,'thread',a.lerp(b,.35)+V(s*.1,.2,0),(3.35,5.5,.55),D.frame(b-a,(0,-1,0))@E3(82,0,0),lod=0,faces=RD); C('leg_'+N,'thread',a.lerp(b,.72)+V(s*.1,.2,0),(3.3,5.4,.5),D.frame(b-a,(0,-1,0))@E3(100,0,s*6),lod=0,faces=RD,hot=1)
        C('arm_'+N,'thread',(s*1.95,-4.35,6.6),(2.95,3.6,.5),E3(-14,s*7,0),lod=0,faces=RD); limb('forearm_'+N,'thread',(s*1.9,-3,4.6),(s*2.5,-1.2,3.7),.32,.32,1,lod=0,faces=SK); limb('shin_'+N,'thread',(s*2.9,6.6,3),(s*3.5,8.6,2.3),.32,.32,1,lod=0,faces=SK)
        C('head','thread',h+V(s*4.75,-1.4,3.4),(.35,.5,7.2),E3(12,0,0),lod=0,faces=('front','back','left','right'))
    # the tail: long and thin, and its end is not a tail any more but the thread she is made of
    tp=D.spline([(0,7.4,11),(0,11.4,11.2),(0,15.6,9.6),(0,20,9),(0,25,10.4),(0,29.5,13.6)],9); par='body'; m.tp=tp
    for i in range(9): B(f'tail{i+1}',par,tp[i]); par=f'tail{i+1}'
    for lv,g in(('0',1),('1',2),('2',3)):
        for i in range(0,9,g): j=min(9,i+g); w=2.1-.13*(i+j)/2; limb(f'tail{i+1}',W if i<7 else 'dark',tp[i],tp[j],w,w,1.2,lod=lv,along='y',faces=SK+(('back',) if False else ())+(('front',) if j==9 else ()),glow=.1 if i<7 else 0)
    for i in(1,3,5): f=D.frame(tp[i+1]-tp[i]); w=2.5-.13*(2*i+1)/2; C(f'tail{i+1}','thread',(tp[i]+tp[i+1])/2,(w,.5,w),f@E3(0,0,14),lod=0,hot=i==5,faces=('top','under','left','right'))
    q=[tp[9]+V(0,-.3,0),tp[9]+V(0,3,1.4),tp[9]+V(0,6.2,1.6),tp[9]+V(0,9.4,.4),tp[9]+V(0,12.4,.2)]
    for i in range(4): B(f'thread{i+1}',par,q[i]); par=f'thread{i+1}'; limb(par,'thread',q[i],q[i+1],.5,.5,1.08,lod=1,hot=1,faces=SK)
    for s in(-1,1): limb('tail9','thread',tp[9]+V(0,-.4,0),tp[9]+V(s*1.4,2,2.2),.34,.34,1.,lod=0,faces=SK)                             # two short frayed ends
    return m
if __name__=='__main__':
    out=sys.argv[1]; m=rouge()
    for l in(0,1,2): print(*build(m,l,out))
    for l in('','_lod1','_lod2'):                           # bones of today's file that a cat has no body part for stay as empty ones
        p=f'{out}/rouge{l}.geo.json'; g=json.load(open(p)); b=g['minecraft:geometry'][0]['bones']; n={x['name'] for x in b}
        b+=[dict(name=k,parent=q,pivot=v) for k,q,v in(('hair','head',[0,21.5,-10]),('hair_back','head',[0,18,-6]),('skirt_l','root',[1.5,6.5,5]),('skirt_r','root',[-1.5,6.5,5])) if k not in n]; json.dump(g,open(p,'w'),separators=(',',':'))
