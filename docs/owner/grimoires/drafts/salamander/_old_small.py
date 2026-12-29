# ------------------------------------------------------------------ the young one
def small():
    m=Model('firecast_salamander','small',3.); C,B,limb=m.C,m.bone,m.limb
    B('root',None,(0,0,0)); B('body','root',(0,2,12)); B('neck1','body',(0,-7,13)); B('neck2','neck1',(0,-10,14.4)); h=V(0,-12,15.4); B('head','neck2',h,(-3,0,0)); B('jaw','head',h+V(0,-3,-3.6))
    C('body','skin',(0,-1.6,11.4),(13.4,14,10.4)); C('body','skin',(0,8.4,10.6),(11,9,8.8)); C('body','belly',(0,-8.2,10),(8.2,1.6,7.6),band='z',tag='hot'); C('body','belly',(0,0,5.9),(8,17,1.2),band='y',lod=1)
    C('body','plate',(0,-1.4,17),(8.6,12.6,1.6),lod=1); C('body','plate',(0,8.4,15.3),(7,8,1.4),lod=1)
    C('neck1','skin',(0,-8.6,14),(10.4,5.4,8.6),plain=True); C('neck2','skin',(0,-11.4,15),(9.4,4.4,8),lod=1,plain=True); C('neck1','belly',(0,-9.6,10),(6.4,4,1.4),lod=1,band='y',tag='hot')
    for y,z,l,r in((-6,19.4,5.4,-30),(0,19.4,6,-34),(6,18.4,5.4,-38),(11.4,16,4.4,-44)): C('body','plate',(0,y,z),(1.8,3.2,l),E3(r,0,0),lod=1,plain=True)
    Hd=lambda mat,c,z,R=None,part='head',**k:C(part,mat,h+Vector(c),z,R,**k)
    Hd('skin',(0,-6.6,2),(16.4,13,12),tag='cheek',n=.6); Hd('skin',(0,-15,-.2),(12.4,6,7.4),tag='nose',n=.4); Hd('plate',(0,-6.4,8.5),(10,13,1.8)); Hd('plate',(0,-14.6,4),(6,5.4,1.6),E3(14,0,0),lod=1,plain=True)
    Hd('mouth',(0,-10,-4),(11.4,15,.8),lod=1,plain=True)
    for s in(-1,1):
        Hd('eye',(s*7.2,-10.2,2.4),(3.4,5.4,5.6),E3(0,0,s*-6),lod=1,sx=s,faces=('front','right' if s>0 else 'left')); Hd('plate',(s*5.9,-10.4,6.8),(6.6,8.6,2.6),E3(9,s*15,s*8),lod=1)
        for k,(y,z,l,rx) in enumerate(((-.6,5.6,9.4,20),(.4,1.8,8.2,2),(0,-2,6.4,-14))): R=E3(rx,0,-s*38); Hd('horn',V(s*7.6,y,z)+R@V(0,l*.5,0),(1.4,l,3.8-k*.4),R,lod=1 if k<2 else 0,ht=(1.6,3.4))
        q=[V(s*4.4,-1.6,8),V(s*6,3.8,11.4),V(s*6.6,7.6,16)]
        for i in range(2): r=3.4-1.1*i; limb('head','horn',h+q[i],h+q[i+1],r,r,1.16,lod=1,ht=(1.4+i*1.6,3+i*1.6))
        for y,l in((-17,2.6),(-13.2,1.8)): Hd('fang',(s*5.3,y,-4.3),(1.2,1.2,l),lod=0,plain=True,faces=('front','back','left','right'))
        C('jaw','teeth',h+V(s*5,-11.6,-3.5),(0,11,1.6),lod=0,up=False,faces=('right',))
    C('jaw','skin',h+V(0,-9.8,-5.6),(11.4,14.4,2.8),plain=True); C('jaw','belly',h+V(0,-9.4,-7.2),(8.4,12.6,.8),lod=1,band='y'); C('jaw','mouth',h+V(0,-10.4,-4),(6,10,.8),lod=0,plain=True,faces=('top','front','left','right'))
    for s in(-1,1):
        N='L' if s>0 else 'R'; a,e,w=V(s*6.4,-5.4,11.6),V(s*10.4,-6.4,7.6),V(s*9.4,-11.4,4); B('arm_'+N,'body',a); B('fore_'+N,'arm_'+N,e); B('hand_'+N,'fore_'+N,w)
        C('arm_'+N,'skin',(s*7.9,-5.4,11),(6,7.4,7),lod=1); limb('arm_'+N,'skin',a+V(s*1.4,0,0),e,4.8,5.4,1.2,plain=True); C('arm_'+N,'plate',(s*9,-5.4,14.8),(6,8,1.6),E3(0,s*20,0),lod=1); limb('fore_'+N,'skin',e,w,4.2,4.4,1.2,plain=True)
        C('hand_'+N,'skin',w+V(0,-1.4,-1),(5.4,4.4,2.8),plain=True)
        for k in range(3): C('hand_'+N,'claw',w+V((k-1)*1.9,-4.4,-1.5),(1.3,2.6,2),lod=0 if k==1 else 1,plain=True)
        hip,kn,an=V(s*5.4,8.4,10.6),V(s*10.4,5.4,8),V(s*9.6,9.4,4); B('leg_'+N,'body',hip); B('shin_'+N,'leg_'+N,kn); B('foot_'+N,'shin_'+N,an)
        limb('leg_'+N,'skin',hip,kn+V(0,0,-.4),7,7.4,1.3); limb('shin_'+N,'skin',kn,an,4.2,4.4,1.2,plain=True); C('foot_'+N,'skin',an+V(0,-2.4,-1),(5,6.4,2.8),plain=True)
        for k in range(3): C('foot_'+N,'claw',an+V((k-1)*1.8,-6.2,-1.4),(1.3,2.2,2),lod=0,plain=True)
    tp=D.spline([(0,12.4,10.4),(0,19,10),(0,25.6,14),(0,28.4,22),(0,25.6,30.6),(0,18.6,36),(0,10.6,35.6),(0,6.4,31)],13); par='body'
    for i in range(13):
        p=f't{i}' if i<12 else 'tail_tip'; B(p,par,tp[i]); par=p; w=7.6*(1-i/13)**.7+1.7; a,b=tp[i],tp[i+1]; f=D.frame(b-a,(0,0,1) if i<3 else (0,1,0) if i<9 else (0,.6,1)); up=f@V(0,0,1)
        C(p,'skin',(a+b)/2,(w,(b-a).length*1.24,w*.9),f,plain=i%2==1)
        if i<12: C(p,'plate',(a+b)/2+up*(w*.45),(w*.66,(b-a).length*.86,1.3),f@E3(-9,0,0),lod=1 if i%2 else 0,plain=True)
    e=tp[-1]; f=D.frame(tp[-1]-tp[-2],(0,.6,1)); C('tail_tip','horn',e+f@V(0,-1.6,0),(1.8,4.6,1.8),f,lod=1,ht=(3.4,1.6))
    for s in(-1,1): wing(m,s,(4.6,-.6,16.4),(13.6,1.6,16.4),(20.4,-3.4,16.4),[(36,-5,16.4),(36.6,5,15.6),(31.4,13.4,14.6),(22.6,17,14)],(4,8.4,16),(56,8,42),2.6,'body',0)
    F=lambda *a,**k:flame(m,*a,**k)
    F('crown','head',h+V(0,-2.4,9.2),7.4,(-26,0,0)); F('mane0','head',h+V(0,2.4,5.4),6,(-50,0,0)); F('mane1','neck1',(0,-6.4,18.2),5,(-36,0,0)); 
    F('tail0','tail_tip',e+V(0,0,-.6),7,(24,0,0)); F('tail1','t8',(tp[8]+tp[9])/2+V(0,0,1.6),4,(-16,0,0),lod=0,big=False)
    for s in(-1,1): N='L' if s>0 else 'R'; F('w1'+N,'wf1_'+N,(s*35.4,-5,16.4),4,(-80,0,-s*60),big=False); F('w2'+N,'wf2_'+N,(s*36,5,15.6),3.4,(-85,0,-s*40),lod=0,big=False)
    c=V(0,-10,9.4); B('throat0','neck1',c); C('throat0','fire',c+V(0,-.4,0),(7.6,5,2.6),lod=1,throat=1,faces=('under','left','right','front')); c=V(0,-9.2,10.4); B('throat1','body',c); C('throat1','fire',c,(9,.8,8.4),lod=1,throat=1,faces=('front',))
    m.mouth=('jaw',h+V(0,-9.6,-3),(8.6,12,2.8)); return m
