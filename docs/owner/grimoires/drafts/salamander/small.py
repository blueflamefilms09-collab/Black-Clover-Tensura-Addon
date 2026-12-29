def small():
    m=Model('firecast_salamander','small',3.); C,B,limb=m.C,m.bone,m.limb; SK=('top','left','right','under'); ALL=('front','back','left','right')
    B('root',None,(0,0,0)); B('body','root',(0,2,12)); B('neck1','body',(0,-7,13)); B('neck2','neck1',(0,-10,14.4)); h=V(0,-12,15.4); B('head','neck2',h,(-3,0,0)); B('jaw','head',h+V(0,-3,-3.6))
    C('body','skin',(0,-1.6,11.4),(13.4,14,10.4),ember=2); C('body','skin',(0,8.4,10.6),(11,9,8.8),ember=1); C('body','belly',(0,-8.2,10),(8.2,1.6,7.6),band='z',tag='hot',lod=1,faces=('front','left','right')); C('body','belly',(0,0,5.9),(8,17,1.2),band='y',lod=0)
    C('body','plate',(0,-1.4,17),(9,12.6,1.8),lod=1,faces=('front','top','left','right')); C('body','plate',(0,8.4,15.3),(7.4,8,1.6),lod=1,faces=('back','top','left','right'))
    C('neck1','skin',(0,-8.6,14),(10.4,5.4,8.6),plain=True); C('neck2','skin',(0,-11.4,15),(9.4,4.4,8),lod=0,plain=True); C('neck1','belly',(0,-9.6,10),(6.4,4,1.4),lod=1,band='y',tag='hot')
    for y,z,l,r in((-6,19.4,5.8,-30),(0,19.4,6.4,-34),(6,18.4,5.8,-38),(11.4,16,4.6,-44)): C('body','plate',(0,y,z),(2,3.6,l),E3(r,0,0),lod=1 if y in(-6,6) else 0,plain=True)
    Hd=lambda mat,c,z,R=None,part='head',**k:C(part,mat,h+Vector(c),z,R,**k)
    Hd('skin',(0,-6,2.4),(17,12.4,12.4),tag='cheek',n=.7); Hd('skin',(0,-15,-1),(9.4,7.6,5.2),tag='nose',n=.5); Hd('plate',(0,-6,9),(10,12.6,2),lod=1,trim=1); Hd('plate',(0,-13.6,2.1),(5.2,8.4,2),E3(14,0,0),lod=1,plain=True)
    Hd('mouth',(0,-11,-3.8),(9,15,.8),lod=0,plain=True,faces=('under','left','right','front')); Hd('skin',(0,1.6,1.6),(12,4,9),lod=0,plain=True)
    for s in(-1,1):
        o='right' if s>0 else 'left'; Hd('eye',(s*7.2,-11.3,1.9),(6.6,3,5.4),E3(0,0,s*EY),lod=2,sx=s,faces=('front',)); Hd('plate',(s*6.9,-10.9,1.9),(7.6,3,6.4),E3(0,0,s*EY),lod=0,plain=True,faces=('front','left','right','under')); Hd('plate',(s*6.2,-9.9,6.2),(7.6,9.8,2.1),E3(12,-s*11,s*8),lod=1,trim=1)
        for k,(y,z,l,rx) in enumerate(((-.6,5.8,10.4,22),(.4,1.8,9,3),(0,-2.2,7,-14))): R=E3(rx,0,-s*40); Hd('horn',V(s*7.8,y,z)+R@V(0,l*.5,0),(1.4,l,4-k*.4),R,lod=1 if k<1 else 0,ht=(1.4,3.6),faces=SK+('back',))
        q=[V(s*4.6,-1.6,8.4),V(s*6.4,4,12),V(s*7.2,8,17)]
        for i in range(2): r=3.8-1.2*i; limb('head','antler',h+q[i],h+q[i+1],r,r,1.16,lod=1,ht=(.8+i*2,2.8+i*2),faces=SK+(('front',) if i else ()))
        for y,l in((-18,2.8),(-14.2,1.9)): Hd('fang',(s*4.1,y,-4.4),(1.2,1.2,l),lod=0,plain=True,faces=ALL if y<-17 else ('front',o,'back'))
        Hd('teeth',(s*3.9,-12.6,-3.4),(0,11,1.8),part='jaw',lod=0,up=False,faces=('right',))
        Hd('skin',(s*6.6,-7.4,-4.4),(4,8,3.4),lod=0,plain=True)
    C('jaw','belly',h+V(0,-10.6,-5.4),(8.6,14.6,2.6),band='y',lod=1); C('jaw','mouth',h+V(0,-11,-3.9),(5,10,.8),lod=0,plain=True,faces=('top','front'))
    for s in(-1,1):
        N='L' if s>0 else 'R'; o='right' if s>0 else 'left'; a,e,w=V(s*6.4,-5.4,11.6),V(s*10.6,-6.4,7.6),V(s*10,-11.4,4); B('arm_'+N,'body',a); B('fore_'+N,'arm_'+N,e); B('hand_'+N,'fore_'+N,w)
        C('arm_'+N,'skin',(s*7.9,-5.4,11),(6,7.4,7),lod=1,n=.8); limb('arm_'+N,'skin',a+V(s*1.4,0,0),e,4.8,5.4,1.2,plain=True,lod=0); C('arm_'+N,'plate',(s*9,-5.4,14.8),(6.4,8,1.8),E3(0,s*20,0),lod=1,trim=1); limb('fore_'+N,'skin',e,w,4.4,4.6,1.2,plain=True,faces=SK)
        C('hand_'+N,'skin',w+V(0,-1.4,-1),(5.6,4.4,2.8),plain=True,lod=1)
        for k in range(3): C('hand_'+N,'claw',w+V((k-1)*1.9,-4.4,-1.5),(1.4,2.6,2),lod=0,plain=True,faces=('front','top','left','right'))
        hip,kn,an=V(s*5.4,8.4,10.6),V(s*10.4,5.4,8),V(s*9.6,9.4,4); B('leg_'+N,'body',hip); B('shin_'+N,'leg_'+N,kn); B('foot_'+N,'shin_'+N,an)
        limb('leg_'+N,'skin',hip,kn+V(0,0,-.4),7,7.4,1.3,lod=1,n=.8,ember=1); limb('shin_'+N,'skin',kn,an,4.2,4.4,1.2,plain=True,lod=0); C('foot_'+N,'skin',an+V(0,-2.4,-1),(5,6.4,2.8),plain=True,faces=('front','top','left','right','back'))
        for k in range(3): C('foot_'+N,'claw',an+V((k-1)*1.8,-6.2,-1.4),(1.3,2.2,2),lod=0,plain=True,faces=('front','top','left','right'))
    # the tail curls up over the back, plated on the outside, and ends in a hook that burns
    tp=D.spline([(0,12.4,10.4),(0,19.6,9.6),(0,27,13.6),(0,31,22),(0,29.6,31.4),(0,22.6,38),(0,13.6,39.4),(0,7.4,35.6)],13); par='body'; mid=V(0,18,24); wd=lambda i:8.6*(1-i/13)**1.05+1.5
    for i in range(13): p=f't{i}' if i<12 else 'tail_tip'; B(p,par,tp[i]); par=p
    for lv,g in(('0',1),('1',2),('2',3)):
        for i in range(0,13,g):
            j=min(13,i+g); p=f't{i}' if i<12 else 'tail_tip'; w=wd((i+j-1)/2); a,b=tp[i],tp[j]; c=(a+b)/2; f=D.frame(b-a,c-mid); up=f@V(0,0,1)
            C(p,'skin',c,(w,(b-a).length*(1.24 if i>9 else 1.6 if g==1 else 1.35),w*.9),f,lod=lv,n=.8,faces=SK+(('front',) if j>11 else ())+(('back',) if lv=='0' and i<7 else ()))
            if i<12 and lv!='2': C(p,'plate',c+up*(w*.45),(w*.72,(b-a).length*1.3,1.6),f@E3(9,0,0),lod=lv,plain=True,faces=('top','left','right','back'))
            if lv=='0' and i%3==1 and 3<i<11: C(p,'plate',c+up*(w*.5+1.6),(1.6,2.6,4.4-i*.1),f@E3(-34,0,0),lod=0,plain=True,faces=('top','front','left','right','back'))
    e=tp[-1]; f=D.frame(tp[-1]-tp[-2],e-mid); hk=[e+f@V(*p) for p in((0,-1.6,0),(0,3.2,.5),(0,6,3.4),(0,4.6,6.8),(0,1.8,7.6))]
    for i in range(4): r=2.4-.42*i; limb('tail_tip','antler',hk[i],hk[i+1],r,r,1.2,lod=1 if i==0 else 0,ht=(.8+i,2.+i),faces=SK+(('front',) if i==3 else ()))
    WT=[(36,-5,16.4),(36.6,5,15.6),(31.4,13.4,14.6),(22.6,17,14)]
    for s in(-1,1): wing(m,s,(4.6,-.6,16.4),(13.6,1.6,16.4),(20.4,-3.4,16.4),WT,(4,8.4,16),(56,-16,42),2.7,'body',0)
    F=lambda *a,**k:flame(m,*a,**k)
    F('crown','head',h+V(0,0,9.2),6.6,(-38,0,0)); F('mane0','head',h+V(0,3,5.4),5.4,(-60,0,0)); F('mane1','neck1',(0,-6.4,18.2),5.6,(-40,0,0),big=False,lod=0)
    F('tail0','tail_tip',e+V(0,.6,.6),6.6,(6,0,0)); F('tail1','t8',(tp[8]+tp[9])/2+V(0,0,2),4.6,(-16,0,0),lod=0,big=False)
    for s in(-1,1): N='L' if s>0 else 'R'; F('w1'+N,'wf1_'+N,(s*35.4,-5,16.4),4.6,UPR((56,-16,42),s)@E3(-24,s*12,0),lod=0,big=False); F('w2'+N,'wf2_'+N,(s*36,5,15.6),4,UPR((56,-16,42),s)@E3(-24,s*12,0),lod=0,big=False)
    c=V(0,-10,9.4); B('throat0','neck1',c); C('throat0','fire',c+V(0,-.4,0),(7.6,5,2.6),lod=1,throat=1,faces=('under','left','right','front')); c=V(0,-9.2,10.4); B('throat1','body',c); C('throat1','fire',c,(9,.8,8.4),lod=1,throat=1,faces=('front',))
    m.mouth=('jaw',h+V(0,-9.6,-3),(7,12,3)); return m
