import sys,shutil; from mixes import *
V={"stasis":("TimeMagicLayer","TIME_STASIS",(0,.98,0),(0,.98,0),1.42/.6,70,0xFFB4CCFF,(2.3,1.9,4.0),(0,1.0,0),1),"clock":("TimeMagicLayer","TIME_CLOCK",(0,0,0),(0,12,0),12,80,0xFF9C9CF5,(10,2.2,19),(0,8,0),2),"rewind":("TimeMagicLayer","TIME_REWIND",(0,.05,0),(0,1,0),1.6,40,0xFFB4CCFF,(2.4,2.7,3.9),(0,1.0,0),1),"accel":("TimeMagicLayer","TIME_ACCEL",(0,1,0),(0,1,0),1,40,0xFFB4CCFF,(2.4,2.5,4.0),(0,1.0,0),1),
"chains":("ArcaneSpellLayer","SEAL_CHAINS",(0,.9,0),(0,0,0),1,80,0xFFFFC870,(2.5,2.2,4.6),(0,1.0,0),1),"trinity":("ArcaneSpellLayer","SEAL_TRINITY",(0,.9,0),(0,0,0),1.125,40,0xFFFFC870,(3.2,2.7,6.2),(0,1.3,0),1)}
cls=classes(["TimeMagicLayer","ArcaneSpellLayer"])
for k in sys.argv[1:]:
    L,sh,at,to,p,d,col,ex,lk,pp=V[k]; c=dict(layer=L,shape=sh,power=p,dur=d,at=at,to=to,color=col,start=0,seed=77); v=(ex,lk); K="old"+k; SP[K]=(K,v,[(0,0,FOE)]+([(3,2,FOE)] if pp==2 else []),[],[],d,9); A=list(range(d)); size(960,540); q=quads(cls,c,*v,A); fr=drawn(K,q,A)
    o="/tmp/claude-0/s/965077976365/scratchpad/flow/film/old_"+k; shutil.rmtree(o,ignore_errors=True); os.makedirs(o); [x.save("%s/%03d.png"%(o,i)) for i,x in enumerate(fr)]; print(k,len(fr),max(map(len,q)))
