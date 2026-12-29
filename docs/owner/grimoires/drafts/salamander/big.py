def big():
    m=Model('firecast_dragon','big',1.5); C,B,limb=m.C,m.bone,m.limb; SK=('top','left','right','under'); ALL=('front','back','left','right')
    B('root',None,(0,0,0)); B('body','root',(0,8,0)); B('chest','body',(0,2,26))
    nk=D.spline([(0,1,53),(0,10,76),(0,6,100),(0,-12,117),(0,-39,122)],8)
    for i in range(4): B(f'neck{i+1}','chest' if i==0 else f'neck{i}',nk[i*2])
    h=Vector((0,-39,122)); K=1.16; B('head','neck4',h,(-7,0,0)); B('jaw','head',h+K*V(0,-7,-6),(-6,0,0))
    # torso: hips, waist, a heavy chest
    C('body','skin',(0,11,-3),(36,32,27)); C('body','skin',(0,4,17),(40,32,20),n=.8,lod=1); C('chest','skin',(0,-3,37),(56,40,30),ember=3); C('chest','skin',(0,0,55),(42,30,10),lod=1)
    C('body','belly',(0,-6.2,-9),(20,5,12),band='z',tag='hot',lod=0); C('body','belly',(0,-9.4,3.5),(25,8,13),band='z',tag='hot',lod=1); C('body','belly',(0,-14.5,16.5),(29,7,14),band='z',tag='hot',lod=1); C('chest','belly',(0,-24.4,37),(14,6,30),band='z',tag='hot'); C('chest','belly',(0,-17.6,56),(20,8,10),band='z',tag='hot',lod=1)
    for s in(-1,1): C('chest','skin',(s*16.8,-24.6,42),(19.4,7,19),lod=1,n=.7,ember=1,faces=('front','top','under','left','right')); C('chest','skin',(s*14.6,-22.6,28.6),(15,5,8),lod=0,n=.3,faces=('front','under','left','right'))
    # neck
    for lv,N_ in(('0',8),('1',4),('2',2)):
        g=8//N_
        for i in range(N_):
            a,b=nk[i*g],nk[i*g+g]; f=(i+.5)/N_; w=32-13*f; p=f'neck{i*g//2+1}'; R=D.frame(b-a,(0,1,.35)); c=(a+b)/2; L=(b-a).length; up=R@V(0,0,1)
            C(p,'skin',c,(w,L*1.24,w*.92),R,lod=lv,n=.9); C(p,'belly',c-up*w*.47,(w*.62,L*1.12,w*.14),R,lod=lv,band='y',tag='hot',faces=('under','left','right') if lv=='0' else ('under',))
            if lv!='2': C(p,'plate',c+up*(w*.46+1),(w*.52,L*1.06,3.4),R,lod=lv,plain=True,faces=('top','left','right')); C(p,'plate',c+up*(w*.5+6)-R@V(0,0,0),(3.8,9,14-6*f),R@E3(-32,0,0),lod=lv,plain=True,faces=('top','left','right','back')) if i%2==1 or i==0 and lv=='0' else 0
    # head
    def Hd(mat,c,z,R=None,part='head',**k): return C(part,mat,h+K*Vector(c),[K*v for v in z],R,**k)
    Hd('skin',(0,-7.5,3),(26.5,25,20),tag='cheek'); Hd('skin',(0,-26.5,.2),(18.6,17,12.6),n=.9,lod=1); Hd('skin',(0,-38.8,-.8),(16.6,11,11),tag='nose',n=.6,lod=1); Hd('skin',(0,-31,-.4),(17.6,27,11.6),tag='nose',lod='2')
    Hd('plate',(0,-9,14),(15,24,4),lod=1,trim=1); Hd('plate',(0,-24,7.6),(10,16,3.6),lod=0); Hd('plate',(0,-36.5,5.9),(7,12,2.6),lod=0,plain=True); Hd('mouth',(0,-26,-6.7),(15,34,1.6),lod=0,plain=True,faces=('under','left','right','front'))
    for s in(-1,1):
        o='right' if s>0 else 'left'
        Hd('eye',(s*12.2,-18.9,4.6),(8.6,4.6,7),E3(0,0,s*EY),lod=2,sx=s,faces=('front',)); Hd('plate',(s*11.7,-18.3,4.6),(9.8,4.6,8.2),E3(0,0,s*EY),lod=0,plain=True,faces=('front','left','right','under')); Hd('plate',(s*11.4,-16.8,10.8),(10.4,18.6,4.6),E3(15,-s*15,s*9),lod=1,trim=1)
        for k,(y,z,l,rx) in enumerate(((3,10,23,22),(5,3,20,3),(4,-5,16,-14))):                       # webbed fins behind the cheek
            R=E3(rx,0,-s*34); d=R@V(0,1,0); Hd('horn',V(s*11.6,y,z)+d*(l*.5),(2.6,l,8.4-k),R,lod=1 if k<1 else 0,ht=(1.4,3.6),faces=SK if k else SK+('back',))
        q=D.spline([(s*7.6,-1,12),(s*12,12,21),(s*20,28,32),(s*22,40,48),(s*17,45,64)],4)                                    # horns, swept back
        for i in range(4): r=10-2.*i; m.limb('head','antler',h+K*q[i],h+K*q[i+1],r*K,r*K,1.14,lod='0',ht=(.4+i*1.1,1.6+i*1.1),faces=SK+(('front',) if i==3 else ()))
        for i in range(2): r=7.6-2.6*i; m.limb('head','antler',h+K*q[i*2],h+K*q[i*2+2],r*K,r*K,1.1,lod='1',ht=(.6+i*2.2,2.6+i*2.2),faces=SK)
        t1,t2=V(s*30,31,40),V(s*33,34,53); m.limb('head','antler',h+K*q[2],h+K*t1,5.8*K,5.8*K,1.14,lod='0',ht=(2.2,3.4),faces=SK); m.limb('head','antler',h+K*t1,h+K*t2,3.8*K,3.8*K,1.1,lod='0',ht=(3.4,4.8),faces=SK+('front',)); m.limb('head','antler',h+K*q[2],h+K*t2,3.8*K,3.8*K,1.,lod='1',ht=(2.4,4.8),faces=SK)
        m.limb('head','gold',h+K*q[0].lerp(q[1],.62),h+K*q[0].lerp(q[1],.86),11.6*K,11.6*K,1.,lod='0',plain=True,faces=SK+('front',))
        for y,z,l in((-41.4,-8.8,7.4),(-34,-8.2,4.6),(-27,-8.2,6),(-20.5,-8,4.4)): Hd('fang',(s*(7.4 if y<-35 else 8.4),y,z-l*.25+.4),(2.2,2.6,l),lod=0,plain=True,faces=ALL if y<-40 else ('front',o,'back'))
        Hd('teeth',(s*6.7,-25,-5.4),(0,32,4.8),part='jaw',lod=0,up=False,faces=('right',))
    Hd('skin',(0,-24.5,-10.6),(15.4,34,5.4),part='jaw',n=.6); Hd('skin',(0,-41.6,-10),(11.6,4,6),part='jaw',lod=0,plain=True); Hd('belly',(0,-23,-13.7),(11,30,1.6),part='jaw',lod=0,band='y',tag='hot',faces=('under','left','right','front')); Hd('mouth',(0,-24,-7.3),(8,26,1.6),part='jaw',lod=0,plain=True,faces=('top','front'))
    for y,z,w,l in((-37.5,-15.6,5,5),(-35.5,-19.6,3.2,5)): Hd('plate',(0,y,z),(w,w,l),part='jaw',lod=0,plain=True,faces=ALL)
    Hd('teeth',(0,-42.4,-5.2),(11.4,0,4.2),part='jaw',lod=0,up=False,faces=('front',))
    # back: spikes and plates
    for p,y,z,l,rx in(('body',29,2,15,-48),('body',21,20,18,-40),('chest',18,38,20,-34),('chest',13,56,19,-26)): C(p,'plate',(0,y,z),(5,8.5,l),E3(rx,0,0),lod=1 if y==18 else 0,plain=True,faces=('top','left','right','back'))
    for s in(-1,1):
        N='L' if s>0 else 'R'; o='right' if s>0 else 'left'; a,e,w=V(s*32,-3,46),V(s*41,-7,20),V(s*33,-31,8); B('arm_'+N,'chest',a); B('fore_'+N,'arm_'+N,e); B('hand_'+N,'fore_'+N,w)
        C('arm_'+N,'skin',(s*33.5,-3,45),(21,24,22),n=.8,lod=1,ember=1); limb('arm_'+N,'skin',a+V(s*2,0,-6),e,15,16,1.1,(0,1,0),n=.8,lod=1); limb('arm_'+N,'skin',a,e,20,22,1.2,(0,1,0),lod='2',faces=SK); C('arm_'+N,'plate',(s*35,-3,57),(24,27,4.8),E3(0,s*13,0),lod=1,trim=1,faces=('front','top','left','right')); C('arm_'+N,'plate',(s*45,-3,48.5),(4,20,13),E3(0,s*8,0),lod=0,trim=1,faces=(o,'under','front','back'))
        limb('fore_'+N,'skin',e+V(0,3,1),w,14,14,1.08,n=.8,lod=1); limb('fore_'+N,'skin',e+V(0,3,1),w+V(0,-9,-2),14,13,1.,lod='2',faces=SK); limb('fore_'+N,'plate',e+V(s*2,1,8.5),w+V(s*2,3,7.5),9,3.4,.92,lod=0,trim=1,faces=('top','left','right','front'))
        C('hand_'+N,'skin',w+V(0,-6,-1.5),(14.5,12,7.6),lod=0,plain=True,faces=('top','under','left','right')); C('hand_'+N,'skin',w+V(0,-9,-1.5),(14.5,17,7),lod='1',plain=True,faces=('top','front','left','right','under'))
        for k in range(3): x=w.x+(k-1)*4.9; C('hand_'+N,'skin',(x,-46,6),(4,9,4.8),E3(16,0,0),lod=0,plain=True,faces=('top','front')+(('left','right') if k!=1 else ())); C('hand_'+N,'claw',(x,-51.6,1.4),(2.8,4,8),E3(20,0,0),lod=0,plain=True,faces=ALL)
        C('hand_'+N,'claw',(w.x-s*8.6,-37,3),(3,4,8),E3(14,s*18,0),lod=0,plain=True,faces=ALL)
        hip,kn,an=V(s*15,9,-2),V(s*25,-9,-20),V(s*22,9,-37); B('leg_'+N,'body',hip); B('shin_'+N,'leg_'+N,kn); B('foot_'+N,'shin_'+N,an)
        p=hip+V(s*2,2,2); limb('leg_'+N,'skin',p,kn,20,23,1.16,n=.9,ember=1,lod='1'); limb('leg_'+N,'skin',p+V(0,0,2),p.lerp(kn,.6),22,26,1.1,n=.9,ember=1,lod='0'); limb('leg_'+N,'skin',p.lerp(kn,.45),kn+V(0,-1,-1),16.5,18,1.1,n=.6,lod='0',faces=SK); C('leg_'+N,'plate',kn+V(s*1,-8.5,1),(13,4.4,15),E3(-24,0,s*14),lod='0',trim=1,faces=('front','top','left','right'))
        kc=kn+V(0,-1,2); limb('shin_'+N,'skin',kc,kc.lerp(an,.62)+V(0,1.6,0),15,16.5,1.06,(0,-1,0),lod='0',n=.6); limb('shin_'+N,'skin',kc.lerp(an,.5),an,10.4,11,1.16,(0,-1,0),lod='0',n=.3,faces=SK); limb('leg_'+N,'skin',hip+V(s*2,2,2),an+V(0,0,3),18,20,1.,lod='2',faces=SK); limb('shin_'+N,'skin',kc,an,12.5,13.5,1.14,(0,-1,0),lod='1',n=.6,faces=SK)
        C('foot_'+N,'skin',an+V(0,-9,-6.6),(16,25,8.4),n=.5,faces=('front','top','left','right','back'),lod=1); C('foot_'+N,'skin',an+V(0,-9,-6.6),(16,25,8.4),lod='2',faces=('front','top','left','right'))
        for k in range(3): C('foot_'+N,'claw',an+V((k-1)*5.4,-23.6,-8),(3.8,8,5.6),lod=0,plain=True,faces=('front','top','left','right'))
    # tail: down behind it, along the ground to its left, the tip up
    tp=D.spline([(0,24,-8),(0,52,-27),(6,84,-39),(22,112,-40),(46,128,-33),(66,126,-17),(74,114,4)],15); par='body'; wd=lambda i:27*(1-i/15)**.85+4
    for i in range(15): p=f't{i}' if i<14 else 'tail_tip'; B(p,par,tp[i]); par=p
    for lv,g in(('0',1),('1',3),('2',5)):
        for i in range(0,15,g):
            j=min(15,i+g); p=f't{i}' if i<14 else 'tail_tip'; a,b=tp[i],tp[j]; w=wd((i+j-1)/2); f=D.frame(b-a); up=f@V(0,0,1); limb(p,'skin',a,b,w,w*.88,1.2,n=.9,lod=lv,faces=SK+(('front',) if j>13 else ()))
            if lv=='2': continue
            if i<14 and (i%2==0 or lv=='1'): C(p,'plate',(a+b)/2+up*(w*.44+3),(3.6,8,10.5-i*.3),f@E3(-34,0,0),lod=lv,plain=True,faces=('top','left','right','back'))
    e=tp[-1]; f=D.frame(tp[-1]-tp[-2]); C('tail_tip','horn',e+f@V(0,-7,0),(4.4,15,4.4),f,lod=0,ht=(3.4,1.6),faces=SK+('front',))
    for s in(-1,1): C('tail_tip','horn',e+f@V(s*4.6,-2.6,0),(3,11,3),f@E3(0,0,s*34),lod=0,ht=(3.4,1.6),faces=SK+('front',))
    WT=[(188,-18,52),(186,36,47),(158,76,41),(114,94,38)]
    for s in(-1,1): wing(m,s,(17,11,52),(62,18,52),(98,-8,52),WT,(15,42,50),(58,-16,34),10.5,'chest',0)
    F=lambda *a,**k:flame(m,*a,**k)
    for i,(k,z) in enumerate(((7,17),(5,20),(3,21),(1,19))): c=(nk[k]+nk[k+1])/2; R=D.frame(nk[k+1]-nk[k],(0,1,.35)); F(f'mane{i}',f'neck{k//2+1}',c+R@V(0,0,(32-13*(k+.5)/8)*.46+1),z,(-(28,38,52,40)[i],0,0),lod=i%2,big=i%2==1)
    F('crown','head',h+K*V(0,2,13),18,(-36,0,0)); F('nose','head',h+K*V(0,-41,6),8,(-18,0,0),lod=0,big=False)
    for s in(-1,1):
        N='L' if s>0 else 'R'; F('sh'+N,'arm_'+N,(s*37,3,58.5),15,(-22,s*10,0),big=False); F('el'+N,'fore_'+N,V(s*41,-3,27),10,(-20,0,0),lod=0,big=False)
        for k,z in((1,12),(2,11)): t=WT[k-1]; F(f'w{k}{N}',f'wf{k}_{N}',(s*(t[0]-3),t[1],t[2]),z,UPR((58,-16,34),s)@E3(-24,s*12,0),lod=0,big=False)
    for i,(k,z) in enumerate(((14,17),(9,12))): F(f'tail{i}',f't{k}' if k<14 else 'tail_tip',(tp[k]+tp[k+1])/2+V(0,0,wd(k)*.4),z,(-14,0,0),big=k==14,lod=1 if k==14 else 0)
    # the throat: shells of light that rise before the breath (scaled to nothing otherwise)
    for i in range(4):
        a,b=nk[i*2],nk[i*2+2]; w=32-13*(2*i+1)/8; R=D.frame(b-a,(0,1,.35)); p=f'throat{i}'; c=(a+b)/2-(R@V(0,0,1))*w*.5; B(p,f'neck{i+1}',c); C(p,'fire',c,(w*.86,(b-a).length*1.02,w*.34),R,lod=1,throat=1,faces=('under','left','right'))
    c=V(0,-24.4,40); B('throat4','chest',c); C('throat4','fire',c+V(0,-3.4,0),(20,2.4,32),lod=1,throat=1,faces=('front',))
    m.mouth=('jaw',h+K*V(0,-22,-5),(13,28,8)); return m
