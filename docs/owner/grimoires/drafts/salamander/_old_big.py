def big():
    m=Model('firecast_dragon','big',1.5); C,B,limb=m.C,m.bone,m.limb
    B('root',None,(0,0,0)); B('body','root',(0,8,0)); B('chest','body',(0,2,26))
    nk=D.spline([(0,1,55),(0,6,74),(0,1,93),(0,-15,107),(0,-33,111)],8)
    for i in range(4): B(f'neck{i+1}','chest' if i==0 else f'neck{i}',nk[i*2])
    h=Vector((0,-33,111)); B('head','neck4',h,(-7,0,0)); B('jaw','head',h+V(0,-7,-6),(-5,0,0))
    # torso: hips, waist, a heavy chest
    C('body','skin',(0,11,-3),(36,32,27)); C('body','skin',(0,4,17),(40,32,20),n=.7); C('chest','skin',(0,-3,37),(56,40,30)); C('chest','skin',(0,0,55),(42,30,10))
    for z,y,w,t,hh in((-9,-6.2,20,5,12),(3.5,-9.4,25,8,13)): C('body','belly',(0,y,z),(w,t,hh),band='z',tag='hot')
    C('body','belly',(0,-14.5,16.5),(29,7,14),band='z',tag='hot'); C('chest','belly',(0,-24.4,37),(14,6,30),band='z',tag='hot'); C('chest','belly',(0,-17.6,56),(20,8,10),band='z',tag='hot')
    for s in(-1,1): C('chest','skin',(s*16.6,-24.4,42),(19,7,19),lod=1,n=.5); C('chest','skin',(s*14.6,-22.6,28.6),(15,5,8),lod=1,n=.3)
    # neck
    for i in range(8):
        a,b=nk[i],nk[i+1]; w=31-13*(i+.5)/8; p=f'neck{i//2+1}'; R=D.frame(b-a,(0,1,.35)); c=(a+b)/2; L=(b-a).length; up=R@V(0,0,1)
        C(p,'skin',c,(w,L*1.24,w*.92),R,lod=1 if i%2 else 2,n=.9); C(p,'belly',c-up*w*.47,(w*.62,L*1.12,w*.14),R,lod=1,band='y',tag='hot')
        C(p,'plate',c+up*(w*.46+1),(w*.52,L*1.06,3.4),R,lod=1,plain=True)
        if i%2 or i==0: q=R@E3(-32,0,0); C(p,'plate',c+up*(w*.5+5.6),(3.6,8.6,12.5-i*.4),q,lod=1,tag='',plain=True)
    # head
    Hd=lambda mat,c,z,R=None,part='head',**k:C(part,mat,h+Vector(c),z,R,**k)
    Hd('skin',(0,-9,3),(27,24,20),tag='cheek'); Hd('skin',(0,5,2),(22,10,17),lod=1); Hd('skin',(0,-26.5,.2),(22,17,13),n=.9); Hd('skin',(0,-38.5,-.8),(18.5,11,11),tag='nose',n=.6)
    Hd('plate',(0,-9,14),(16,24,4)); Hd('plate',(0,-24,8),(11,16,3.4),lod=1); Hd('plate',(0,-36.5,6),(7.5,12,2.6),lod=1,plain=True); Hd('mouth',(0,-26,-6.9),(17,34,1.6),lod=1,plain=True)
    for s in(-1,1):
        Hd('skin',(s*5.6,-40.5,6),(5,6,3),lod=0,plain=True)
        Hd('eye',(s*12.4,-17.5,5.2),(4.4,7.6,6.6),E3(0,0,s*-8),lod=1,sx=s,faces=('front','right' if s>0 else 'left')); Hd('plate',(s*11.6,-16.5,11),(9,17,5),E3(11,s*12,s*6),lod=1); Hd('plate',(s*13.4,-14,.2),(4,14,3),E3(-4,0,s*-5),lod=0,plain=True)
        for k,(y,z,l,rx,t) in enumerate(((3,10,22,20,1),(5,3,19,2,1),(4,-5,15,-14,2))):                       # webbed fins behind the cheek
            R=E3(rx,0,-s*32); d=R@V(0,1,0); c=V(s*12,y,z)+d*(l*.5); Hd('web' if 0 else 'horn',c,(2.8,l,8.2-k),R,lod=1 if k<2 else 0,ht=(1.6,3.4))
        q=D.spline([(s*8,-1,12),(s*11,10,19),(s*14.5,23,24),(s*15.5,33,33)],3)                                    # horns, swept back
        for i in range(3): r=7.4-1.9*i; m.limb('head','horn',h+q[i],h+q[i+1],r,r,1.16,lod=1,ht=(1.2+i*1.2,2.4+i*1.2))
        for y,z,l in((-41,-8.8,7),(-33,-8.2,4.4),(-26,-8.2,5.6),(-19.5,-8,4)): Hd('fang',(s*(8.6 if y<-34 else 10),y,z-l*.25+.4),(2.2,2.6,l),lod=0,plain=True,faces=('front','back','left','right'))
        C('jaw','teeth',h+V(s*7.6,-25,-5.6),(0,32,4.6),lod=0,up=False,faces=('right',))
        for k,(y,z,l) in enumerate(((-6,-10,15),(-9,-14.5,11))): R=E3((-8,-24)[k],0,-s*30); C('jaw','horn',h+V(s*9.5,y,z)+R@V(0,l*.5,0),(2.6,l,6.4-k),R,lod=0,ht=(1.6,3.2))
    C('jaw','skin',h+V(0,-24.5,-10.6),(17.5,34,5.4),n=.6); C('jaw','skin',h+V(0,-41.6,-10),(13.4,4,6),lod=1,plain=True); C('jaw','belly',h+V(0,-23,-13.7),(12.6,30,1.6),lod=1,band='y'); C('jaw','mouth',h+V(0,-24,-7.3),(9.4,26,1.6),lod=0,plain=True,faces=('top','front','left','right'))
    for y,z,w,l in((-37.5,-15.6,5,5),(-35.5,-19.6,3.2,5)): C('jaw','plate',h+V(0,y,z),(w,w,l),lod=0,plain=True)
    C('jaw','teeth',h+V(0,-42.2,-5.4),(13,0,4),lod=0,up=False,faces=('front',))
    # back: plates and spikes
    for p,y,z,l,rx in(('body',29,2,15,-48),('body',21,20,18,-40),('chest',18,38,20,-34),('chest',13,56,19,-26)): C(p,'plate',(0,y,z),(5,8.5,l),E3(rx,0,0),lod=1,plain=True)
    for s in(-1,1): C('chest','plate',(s*12,17.5,40),(13,5,24),lod=0)
    # arms: hands open in front of the chest
    for s in(-1,1):
        N='L' if s>0 else 'R'; a,e,w=V(s*32,-3,46),V(s*41,-7,20),V(s*33,-31,8); B('arm_'+N,'chest',a); B('fore_'+N,'arm_'+N,e); B('hand_'+N,'fore_'+N,w)
        C('arm_'+N,'skin',(s*33.5,-3,45),(21,24,22),n=.8); limb('arm_'+N,'skin',a+V(s*2,0,-6),e,15,16,1.1,(0,1,0),n=.8); C('arm_'+N,'plate',(s*35,-3,57),(23,27,4.6),E3(0,s*13,0)); C('arm_'+N,'plate',(s*44.6,-3,49),(4,20,13),E3(0,s*8,0),lod=0)
        limb('fore_'+N,'skin',e+V(0,3,1),w,14,14,1.08,n=.8); limb('fore_'+N,'plate',e+V(s*2,1,8.5),w+V(s*2,3,7.5),9,3.4,.92,lod=1); C('fore_'+N,'horn',e+V(s*1.5,11,2),(4.6,12,4.6),E3(24,0,-s*6),lod=1,ht=(3.6,1.6))
        C('hand_'+N,'skin',w+V(0,-6,-1.5),(14.5,12,7.6),lod=2,plain=True)
        for k in range(3): x=w.x+(k-1)*4.9; C('hand_'+N,'skin',(x,-46,6),(4,9,4.8),E3(16,0,0),lod=0,plain=True); C('hand_'+N,'claw',(x,-51.6,1.4),(2.8,4,8),E3(20,0,0),lod=1,plain=True)
        C('hand_'+N,'claw',(w.x-s*8.6,-37,3),(3,4,8),E3(14,s*18,0),lod=0,plain=True)
        # legs
        hip,kn,an=V(s*15,9,-2),V(s*25,-9,-20),V(s*22,9,-37); B('leg_'+N,'body',hip); B('shin_'+N,'leg_'+N,kn); B('foot_'+N,'shin_'+N,an)
        limb('leg_'+N,'skin',hip+V(s*2,2,2),kn,20,23,1.16,n=.9); limb('shin_'+N,'skin',kn+V(0,-1,2),an,12.5,13.5,1.14,(0,-1,0),lod=2,n=.6); C('leg_'+N,'plate',kn+V(s*.6,-4.4,3),(13,7,10),E3(32,0,0),lod=0)
        C('foot_'+N,'skin',an+V(0,-9,-6.6),(16,25,8.4),n=.5)
        for k in range(3): C('foot_'+N,'claw',an+V((k-1)*5.4,-23.6,-8),(3.8,8,5.6),lod=0 if k==1 else 1,plain=True)
    # tail: down behind him, along the ground to his left, the tip up
    tp=D.spline([(0,24,-8),(0,52,-27),(6,84,-39),(22,112,-40),(46,128,-33),(66,126,-17),(74,114,4)],15); par='body'
    for i in range(15):
        p=f't{i}' if i<14 else 'tail_tip'; B(p,par,tp[i]); par=p; w=27*(1-i/15)**.85+4; a,b=tp[i],tp[i+1]; f=D.frame(b-a); up=f@V(0,0,1)
        limb(p,'skin',a,b,w,w*.88,1.2,n=.9); 
        if i<14 and i%2==0: C(p,'plate',(a+b)/2+up*(w*.44+3),(3.4,8,9.5-i*.3),f@E3(-34,0,0),lod=1,plain=True)
        elif i<13: C(p,'plate',(a+b)/2+up*(w*.45),(w*.56,(b-a).length*.9,2.6),f,lod=0,plain=True)
    e=tp[-1]; f=D.frame(tp[-1]-tp[-2]); C('tail_tip','horn',e+f@V(0,-7,0),(4.4,15,4.4),f,lod=1,ht=(3.4,1.6))
    for s in(-1,1): C('tail_tip','horn',e+f@V(s*4.6,-2.6,0),(3,11,3),f@E3(0,0,s*34),lod=0,ht=(3.4,1.6))
    for s in(-1,1): wing(m,s,(17,11,52),(62,18,52),(98,-8,52),[(188,-18,52),(186,36,47),(158,76,41),(114,94,38)],(15,42,50),(58,6,34),10.5,'chest',0)
    F=lambda *a,**k:flame(m,*a,**k)
    for i,(k,z) in enumerate(((7,13),(5,15),(3,16),(1,15))): c=(nk[k]+nk[k+1])/2; F(f'mane{i}',f'neck{k//2+1}',c+V(0,12.5-i*.3,6.5-i*1.6),z,(-34,0,0))
    F('crown','head',h+V(0,4,14),14,(-34,0,0)); F('nose','head',h+V(0,-41,7),6.5,(-18,0,0),lod=0,big=False)
    for s in(-1,1):
        N='L' if s>0 else 'R'; F('sh'+N,'arm_'+N,(s*37,3,58.5),12,(-22,s*10,0)); F('el'+N,'fore_'+N,V(s*41,-5,28),8.5,(-20,0,0),lod=0,big=False)
        for k,z in((1,9.5),(2,9)): t=[(188,-18,52),(186,36,47),(158,76,41)][k-1]; F(f'w{k}{N}',f'wf{k}_{N}',(s*(t[0]-3),t[1],t[2]),z,((-80,0,-s*60) if k==1 else (-85,0,-s*40)),lod=1 if k==1 else 0,big=False)
    for i,(k,z) in enumerate(((14,14),(10,9.5),(6,9.5))): F(f'tail{i}',f't{k}' if k<14 else 'tail_tip',(tp[k]+tp[k+1])/2+V(0,0,(27*(1-k/15)**.85+4)*.4),z,(-14,0,0),big=k==14,lod=1 if k==14 else 0)
    # the throat: four shells of light that rise before the breath (scaled to nothing otherwise)
    for i in range(4):
        a,b=nk[i*2],nk[i*2+2]; w=31-13*(2*i+1)/8; R=D.frame(b-a,(0,1,.35)); p=f'throat{i}'; c=(a+b)/2-(R@V(0,0,1))*w*.5; B(p,f'neck{i+1}',c); C(p,'fire',c,(w*.86,(b-a).length*1.02,w*.34),R,lod=1,throat=1,faces=('under','left','right'))
    c=V(0,-24.4,42); B('throat4','chest',c); C('throat4','fire',c+V(0,-3.4,0),(20,2.4,30),lod=1,throat=1,faces=('front',))
    m.mouth=('jaw',h+V(0,-22,-5),(13,28,7)); return m
