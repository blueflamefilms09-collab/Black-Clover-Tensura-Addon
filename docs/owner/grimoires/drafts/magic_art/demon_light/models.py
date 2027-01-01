import sys; sys.path.insert(0,'/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
def ramp(s): return np.array([[int(h[i:i+2],16) for i in (0,2,4)] for h in s.split()],float)
R['void']=ramp('030106 08040E 100818 1C0E2A 2E1844 4A2A66')      # black glass
R['bone']=ramp('7A6C90 A99CC0 D2C8E6 EEE8FA FFFFFF')           # the pale rim of black light
R['mag']=ramp('3A0430 6E0C56 B0188A E82CBC FF6AE0 FFC0F4')      # the magenta bloom

# a horned demon eye that opens: front +z, centre at 0,0,0, 32 wide
model('demon_light_eye'); r=bone('root',-1,0,0,0); up=bone('lidTop',0,0,8,3); dn=bone('lidBot',0,0,-8,3)
ALM=((-7,2,10),(-5,2,21),(-3,2,29),(-1,2,37),(1,2,29),(3,2,21),(5,2,10))        # an almond, pointed at both corners
for y,h,w in ALM:
    box(r,0,y,0,w,h,3,'bone')
    for s in (1,-1): box(r,s*(w/2+1.3),y,0.4,2.6,h,4.4,'void')                  # the black outline
box(r,0,-9,0.4,12,2,4.4,'void'); box(r,0,7,0.4,12,2,4.4,'void')
for y,w in ((-6,5),(-4,10),(-2,12),(0,12),(2,10),(4,5)): box(r,0,y,1.4,w,2,1.4,'mag')                    # round iris
for y,w in ((-7.6,1.0),(-5,2.2),(-2,3.4),(1,2.2),(3.6,1.0)): box(r,0,y,2.4,w,3,1.2,'void')               # slit
box(r,-3.6,1.4,2.7,2.2,2.2,.8,'bone')
for s,l in ((1,up),(-1,dn)):                                                     # heavy lids, shut at rest
    for y,h,w in ((0,2.6,38),(2.6,2.6,28),(5.2,2.4,15)):
        box(l,0,y if s>0 else -y-h,3.6,w,h,1.2,'void',art='plate')
    box(l,0,-.1 if s>0 else -.8,4.1,36,.9,.8,'mag')
for s in (1,-1):                                                                  # horns swept up and out
    p=V((s*13,5,0)); a=-s*50
    for k,(q,w) in enumerate(((7,4.6),(7,3.4),(6,2.2),(5,1.2))):
        box(r,p.x,p.y-.5,p.z,w,q+.8,w*.8,'void' if k<3 else 'bone',rot=(0,0,a),at=tuple(p)); p=p+Euler((0,0,math.radians(a))).to_matrix()@V((0,q*.92,0)); a+=s*17
    for k in range(3): box(r,s*(8+k*3.2),9.2-k*1.2,.5,1.6,4.4-k*.9,1.6,'bone',rot=(0,0,-s*(14+k*13)),at=(s*(8+k*3.2),9.2-k*1.2,.5))   # fangs on the brow

# a shard of black light with four lines through it: point along +z, 36 long
model('demon_light_shard'); r=bone('root',-1,0,0,0)
seg=((-17,3,2.0),(-14,4,3.6),(-10,5,5.6),(-5,5,7.4),(0,5,6.6),(5,4,5.2),(9,4,3.6),(13,3,2.2),(16,3,1.0))
for z,d,w in seg:
    box(r,0,-.9,z+d/2,w,1.8,d,'void',art='plate')
    for s in (1,-1): box(r,s*(w/2+.45),-.45,z+d/2,.9,.9,d,'bone')
box(r,0,-.45,19.6,.9,.9,1.4,'bone'); box(r,0,-.45,-17.6,.9,.9,1.4,'bone')
box(r,0,.95,0,1.0,.5,30,'mag'); box(r,0,-1.45,0,1.0,.5,30,'mag')
for k,(z,l) in enumerate(((-9,13),(-3.5,17),(2,15),(7.5,11))):                  # the four lines
    if k%2==0:
        box(r,0,-.8,z,l,1.6,1.4,'void')
        for s in (1,-1): box(r,s*(l/2+.8),-.8,z,1.8,1.6,1.4,'bone')
    else:
        box(r,0,-l/2,z,1.6,l,1.4,'void')
        for s in (1,-1): box(r,0,s*(l/2+.8)-.9,z,1.6,1.8,1.4,'bone')

# a barbed arrow of judgment: point along +z
model('demon_light_arrow'); r=bone('root',-1,0,0,0)
box(r,0,-.8,0,1.6,1.6,30,'void',art='plate'); box(r,0,.8,0,.5,.4,28,'mag')
for z,w in ((15,7.0),(17.5,5.0),(20,3.2),(22.5,1.8),(24.8,.9)):
    box(r,0,-.9,z,w,1.8,2.6,'void'); 
    for s in (1,-1): box(r,s*(w/2+.35),-.45,z,.7,.9,2.6,'bone')
for s in (1,-1):
    box(r,s*4.6,-.7,12.2,2.2,1.4,6.4,'void',rot=(0,s*28,0),at=(s*3,0,15)); box(r,s*5.6,-.4,9.6,1.0,.8,3.6,'bone',rot=(0,s*28,0),at=(s*3,0,15))
for a,b,c,d in ((1,0,.0,0),(-1,0,0,0),(0,1,0,0),(0,-1,0,0)):
    for k in range(3):
        z=-15+k*3; e=(5.6,4.2,2.6)[k]
        box(r,a*(.8+e/2),b*(.8+e/2)-(e/2 if b else .35),z,e if a else .7,e if b else .7,3,'void')
        box(r,a*(.8+e+.3),b*(.8+e+.3)-(.3 if b else .35),z,.7 if a else .7,.7,3,'bone')

# a pane of black mirror with a horned head: foot at 0,0,0, faces +z
model('demon_light_mirror'); r=bone('root',-1,0,0,0)
y=0
for h,w in ((3,5),(3,9),(4,13),(8,15),(4,13),(3,10),(3,6)):
    box(r,0,y,0,w,h,1.2,'void',art='plate')
    for s in (1,-1): box(r,s*(w/2+.6),y,0,1.2,h+.6,2.0,'bone')
    y+=h
box(r,0,-1.2,0,5,1.6,2,'bone'); box(r,0,28,0,7,1.4,2,'bone')
for s in (1,-1):
    p=V((s*3.4,27,0)); a=-s*38
    for k,(q,w) in enumerate(((5,3.2),(4.4,2.2),(3.6,1.2))):
        box(r,p.x,p.y-.4,0,w,q+.6,w*.8,'void' if k<2 else 'bone',rot=(0,0,a),at=tuple(p)); p=p+Euler((0,0,math.radians(a))).to_matrix()@V((0,q*.9,0)); a+=s*22
for x,y0,l in ((-2.5,7,11),(.5,13,8),(3.2,8,5)):                                 # the glint across the glass
    for f in (1,-1): box(r,x,y0,f*.75,1.1,l,.4,'bone' if l>6 else 'mag',rot=(0,0,-34))

# a wing of black light: root at 0,0,0, spreads along +x, in the x-y plane
model('demon_light_wing'); r=bone('root',-1,0,0,0); e=bone('hand',r,15,9,0)
def limb(b,a,c,w,m='void'):
    a,c=V(a),V(c); d=c-a; l=d.length; ang=math.degrees(math.atan2(-d.x,d.y)); box(b,a.x,a.y-.3,a.z,w,l+.6,w,m,rot=(0,0,ang),at=tuple(a))
limb(r,(0,0,0),(8,9,0),3.4); limb(r,(8,9,0),(15,9,0),3.0); limb(r,(0,.9,.4),(8,10.2,.4),1.0,'bone'); limb(r,(8,10.6,.4),(15,10.6,.4),1.0,'bone')
for k in range(7):                                                               # feathers of the upper arm
    x=1+k*2.1; top=min(9,1+x*1.05); l=7+k*1.3
    box(r,x,top-l,0,2.0,l,.8,'void',art='plate',rot=(0,0,6),at=(x,top,0)); box(r,x,top-l-1.6,0,1.0,1.8,.8,'mag',rot=(0,0,6),at=(x,top,0))
for k,(tx,ty) in enumerate(((36,14),(35,3),(29,-6),(21,-10))):
    limb(e,(15,9,0),(tx,ty,0),1.7); limb(e,(15,9,.7),(tx,ty,.7),.6,'bone')
    a,c=V((15,9,0)),V((tx,ty,0))
    for j in range(1,6):                                                          # long blades of light under each finger
        p=a.lerp(c,j/5.2); l=(9-k*.8)*(.55+.45*math.sin(j*.55))
        box(e,p.x,p.y-l,-.2*k,3.0,l,.7,'void',art='plate',rot=(0,0,16),at=(p.x,p.y,0)); box(e,p.x,p.y-l-2,-.2*k,1.4,2.2,.7,'mag' if j%2 else 'bone',rot=(0,0,16),at=(p.x,p.y,0))

# a demon's clawed hand, palm to +z, fingers up; wrist at 0,0,0
model('demon_light_hand'); r=bone('root',-1,0,0,0); f=bone('fingers',r,0,12,0)
box(r,0,-6,0,6,8,5,'void',art='plate'); box(r,0,1,0,11,11,4,'void',art='plate'); box(r,0,-1,2.1,8,.9,.5,'mag'); box(r,0,4,2.1,1,8,.5,'mag')
box(r,-7.4,1,0,3.4,8,3.4,'void',rot=(0,0,32),at=(-6,2,0)); box(r,-10.6,8.2,1.4,2.8,6,2.8,'void',rot=(-30,0,8),at=(-10.6,8.2,0)); box(r,-10.6,13,4.4,1.4,4,1.4,'bone',rot=(-55,0,5),at=(-10.6,13,4))
for k,x in enumerate((-4.2,-1.4,1.4,4.2)):
    l=8+(1.6 if k in (1,2) else 0)
    box(f,x,11.6,0,2.4,l*.6,2.6,'void',art='plate',rot=(-14,0,-x*1.6),at=(x,12,0))
    p=V((x,12,0))+Euler((math.radians(-14*-1),0,math.radians(-x*1.6))).to_matrix()@V((0,l*.56,0))
    box(f,p.x,p.y-.4,p.z,2.1,l*.5,2.2,'void',art='plate',rot=(48,0,-x*1.6),at=tuple(p)); p=p+Euler((math.radians(48),0,math.radians(-x*1.6))).to_matrix()@V((0,l*.46,0))
    box(f,p.x,p.y-.3,p.z,1.2,4.4,1.3,'bone',rot=(82,0,-x*1.6),at=tuple(p))
finish(sys.argv[1],'magic_kit_draft',512)
