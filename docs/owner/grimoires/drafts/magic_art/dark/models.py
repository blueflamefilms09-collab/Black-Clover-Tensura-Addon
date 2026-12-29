import sys; sys.path.insert(0,'/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
def ramp(s): return np.array([[int(h[i:i+2],16) for i in (0,2,4)] for h in s.split()],float)
R['steel']=ramp('2A2838 45445A 6C6C86 9C9CB6 CECEE4 F4F2FF')
R['tsuba']=ramp('1C1408 3A2A10 62481A 8C6C2A C2A048 E6CE80')
R['wrap']=ramp('0C0818 191028 2C1C48 45307A 6A4CB0')
R['lacq']=ramp('050308 0E0A18 1B1230 2E2050 4C3882')

# Yami's katana: front +z, the hand grips round z = 0; 1 unit = 1 pixel of an item. A gentle curve built from leaning segments.
model('dark_katana'); b=bone('root',-1,0,0,0)
box(b,0,-1.0,-6.5,2.0,2.0,11,'wrap',art='bands')                    # handle
box(b,0,-1.2,-12.6,2.4,2.4,1.4,'tsuba',art='plate')                  # pommel cap
box(b,0,-2.8,-0.2,5.2,5.6,1.2,'tsuba',art='plate')                   # guard
box(b,0,-1.3,1.1,1.6,2.6,1.6,'tsuba')                                # collar
z=1.9; y=-1.3
for k,(l,lift) in enumerate(((8,0.0),(8,0.25),(7,0.6),(6,1.1))):
    box(b,0,y+lift,z+l/2,0.9,2.6-(0.2 if k==3 else 0),l+0.3,'steel',art='plate')
    z+=l; y+=0
box(b,0,0.35,z+1.2,0.8,1.6,2.6,'steel')                              # the point
box(b,0,0.95,z+3.0,0.7,0.8,1.4,'steel')

# the scabbard, lacquered black
model('dark_sheath'); s=bone('root',-1,0,0,0)
box(s,0,-1.6,3.5,1.8,3.2,8,'lacq',art='plate')
box(s,0,-1.4,11.5,1.7,3.0,8.3,'lacq',art='plate')
box(s,0,-1.0,19.3,1.6,3.0,7.8,'lacq',art='plate')
box(s,0,-0.4,26.2,1.5,2.9,6.4,'lacq',art='plate')
box(s,0,-1.8,0.2,2.6,3.6,1.6,'tsuba',art='plate')                    # mouth
box(s,0,-0.6,29.9,1.8,3.1,1.6,'tsuba',art='plate')                   # end cap
box(s,0,-2.0,7.0,2.2,4.0,1.2,'wrap')                                  # cord
finish(sys.argv[1],'magic_kit_draft',512)
