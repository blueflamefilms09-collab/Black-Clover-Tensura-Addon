import sys; sys.path.insert(0,'/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
def ramp(s): return np.array([[int(h[i:i+2],16) for i in (0,2,4)] for h in s.split()],float)
R['slate']=ramp('08060A 100C12 1B161D 2A242C 403843 5E545F')
R['edge']=ramp('2A2630 3E3944 5A535E 7A727C 9C949C')
R['grip']=ramp('0C0708 1C0E0C 341A14 4E2A1C 6A3E28')
R['blood']=ramp('22020A 4A0612 7E0C1C B4182A E4363C')
R['guard']=ramp('121015 201D25 34303A 4C4753 6C6672')
R['brass']=ramp('1C1406 40300E 6E5418 9C7A26 C8A440')
R['hide']=ramp('050307 0C080E 161018 221A22 34262E 4C343A')
R['horn']=ramp('2A0A0E 4E1216 7E1E22 B83430 E45A48')

# The swords lie along +z (the blade forward), their width along y, the hand at z = 0. 1 unit = 1 item pixel.
def grip(b, z0, z1, col='grip', pom='slate'):
    box(b,0,-1.1,(z0+z1)/2,2.0,2.2,z1-z0,col,art='bands')

# Demon-Slayer Sword: the broad cleaver, a slanted top, chipped edges, the long slot over the guard
model('antimagic_slayer'); b=bone('root',-1,0,0,0)
grip(b,-9,1)
box(b,0,-2.0,-10.4,2.8,4.0,2.8,'guard',art='plate'); box(b,0,-.9,-10.4,3.2,1.8,1.4,'blood')
box(b,0,-7.5,2.0,2.6,15,2.2,'guard',art='plate'); box(b,0,-8.6,1.4,2.8,1.8,2.0,'guard'); box(b,0,6.8,1.4,2.8,1.8,2.0,'guard')
box(b,0,-4.8,11,1.6,3.8,16,'slate'); box(b,0,1.0,11,1.6,3.8,16,'slate')       # the two sides of the slot
box(b,0,-4.8,26,1.6,9.6,14,'slate'); box(b,0,-1.0,3.6,1.6,2.0,1.2,'slate')
for z,d,lo,hi in ((34,2,-4.8,3.4),(36,2,-4.8,1.2),(38,2,-4.8,-1.0),(39.6,1.2,-4.8,-3.0)):
    box(b,0,lo,z,1.6,hi-lo,d,'slate')
for y,z,d in ((-5.7,7,4),(-5.6,17,6),(-5.7,29,5),(4.7,12,5),(4.6,25,4),(4.7,31,3)):
    box(b,0,y,z,1.2,.9,d,'edge')                                              # the chipped edges
for y,z,w,h in ((-3.6,23,2,2.6),(1.4,29,3,1.8),(2.2,10,2.4,1.6),(-.6,33,1.6,1.4)):
    box(b,0,y,z,1.75,h,w,'blood')

# Demon-Dweller Sword: long and straight, a dark fuller broken by cross notches
model('antimagic_dweller'); b=bone('root',-1,0,0,0)
grip(b,-12,0,'guard')
box(b,0,-2.1,-13.5,3.0,4.2,3.0,'blood',art='plate')
box(b,0,-7.0,1.0,2.6,14,2.0,'guard',art='plate'); box(b,0,-8.2,1.8,3.0,1.6,3.2,'blood'); box(b,0,6.6,1.8,3.0,1.6,3.2,'blood')
box(b,0,-3.6,21,1.4,7.2,38,'slate',art='plate')
box(b,0,-4.2,21,1.0,.7,38,'edge'); box(b,0,3.5,21,1.0,.7,38,'edge')
box(b,0,-.7,19,1.7,1.4,32,'hide')
for z in (9,17,25,33):
    box(b,0,-2.2,z,1.75,4.4,1.3,'blood')
box(b,0,-2.6,41.5,1.3,5.2,3,'slate'); box(b,0,-1.4,44,1.2,2.8,2.4,'slate'); box(b,0,-.5,46,1.0,1.0,1.8,'edge')

# Demon-Destroyer Sword: heavy, straight, widening to the broken tip with the void hole in it, a clover guard
model('antimagic_destroyer'); b=bone('root',-1,0,0,0)
grip(b,-11,0,'guard')
box(b,0,-2.0,-12.4,3.0,4.0,3.0,'guard',art='plate')
for y,z in ((-6.6,.2),(2.6,.2),(-2.0,4.0),(-2.0,-3.4)): box(b,0,y,z,2.6,4.0,3.6,'guard',art='plate')
box(b,0,-2.0,.2,3.0,4.0,4.4,'blood',art='plate')
box(b,0,-4.4,17,1.6,8.8,24,'slate',art='chip'); box(b,0,-.35,16,1.8,.7,22,'blood')
box(b,0,-5.6,30.5,1.6,11.2,3,'slate',art='chip')
box(b,0,-7.0,37,1.6,4.6,10,'slate',art='chip'); box(b,0,2.4,37,1.6,4.6,10,'slate',art='chip')     # round the hole
box(b,0,-2.4,33,1.6,4.8,2,'slate'); box(b,0,-6.0,43,1.5,12,2.4,'slate',art='chip'); box(b,0,-3.6,45,1.4,7.2,1.8,'slate')
for y,z,h,d in ((-2.8,37,.8,7),(2.0,37,.8,7),(-2.2,33.8,4.4,.8),(-2.2,40.4,4.4,.8)): box(b,0,y,z,1.9,h,d,'blood')
box(b,0,-5.2,17,1.0,.9,22,'edge'); box(b,0,4.3,17,1.0,.9,22,'edge')

# Demon-Slasher Katana: black, curved, a saw of red along the cutting edge, a gold tsuba
model('antimagic_slasher'); b=bone('root',-1,0,0,0)
for k in range(4): box(b,0,-1.2,-12+3*k+1.5,2.0,2.4,3,'blood' if k%2 else 'hide')
box(b,0,-1.4,-13,2.4,2.8,2,'guard')
box(b,0,-4.0,.8,3.6,8,1.4,'brass',art='plate'); box(b,0,-1.6,2.4,2.0,3.2,2,'blood')
for k,(z,lift) in enumerate(((3.4,0),(10.4,.2),(17.4,.7),(24.4,1.5),(31.4,2.6),(38.4,4.0))):
    box(b,0,-2.0+lift,z+3.5,1.0,2.8,7.2,'slate',art='plate'); box(b,0,.8+lift,z+3.5,1.1,.6,7.2,'edge')
    for j in range(3): box(b,0,-2.9+lift+.1*j,z+1.2+2.4*j,.9,1.1,1.6,'blood')
box(b,0,3.0,46.4,.9,2.0,2.4,'slate'); box(b,0,4.2,48.2,.8,1.0,1.6,'edge')

# the bull of Bull Thrust: a blocky head of Anti-Magic, red eyes; its horns are the two blades drawn beside it
model('antimagic_bull'); b=bone('root',-1,0,0,0)
box(b,0,-6,-2,14,13,9,'hide',art='chip')                      # skull
box(b,0,7,-1,10,2.4,7,'hide',art='chip')                      # poll
box(b,0,-9,4,10,9,7,'hide',art='chip')                        # muzzle
box(b,0,-9.4,7.9,11,5,1.6,'guard',art='plate')                # nose
for s in (-1,1):
    box(b,s*2.6,-7.8,8.9,2.0,2.0,.8,'blood')                  # nostrils
    box(b,s*4.6,1.0,2.9,3.6,2.2,1.4,'blood',art='gem')        # eyes
    box(b,s*4.6,3.0,3.0,5.0,2.2,2.4,'hide',rot=(0,0,s*16))    # brow
    box(b,s*8.6,-.5,-3,4,3.4,2.4,'hide',rot=(0,0,s*-22))      # ears
    box(b,s*9.6,3.6,-1.5,6.0,4.4,4.4,'horn',rot=(0,0,s*12))
    box(b,s*13.4,5.2,-.8,4.2,4.0,4.0,'horn',rot=(0,s*-12,s*36))
    box(b,s*15.6,8.0,.6,3.4,5.6,3.4,'horn',rot=(14,0,s*-10))
    box(b,s*15.2,12.8,2.0,2.6,4.6,2.6,'blood',rot=(24,0,s*8))
    box(b,s*14.2,16.6,4.0,1.6,3.6,1.6,'edge',rot=(34,0,s*24))
    box(b,s*5.0,-10.8,3.0,1.4,2.4,1.4,'edge')                 # ring ends
box(b,0,-12,8.6,7,1.2,1.2,'brass')                            # nose ring
box(b,0,-12,8.6,1.0,3,1.0,'brass')
for k in range(5):
    box(b,(k-2)*2.4,5.6+(k%2)*1.0,-6.5,2.4,3.2,3,'hide',rot=(-50,0,(k-2)*-9))
finish(sys.argv[1],'magic_kit_draft',512)
