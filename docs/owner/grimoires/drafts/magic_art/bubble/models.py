import sys, math; sys.path.insert(0,'/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
R['shell'] = np.array([[int(h[i:i+2],16) for i in (0,2,4)] for h in 'C8A0C8 E4C4DC F6DCE6 FFF0EC FFFAF4 FFFFFF'.split()], float)
R['blush'] = np.array([[int(h[i:i+2],16) for i in (0,2,4)] for h in 'A8588E C8709E E48CB4 F4A8C6 FFC4D8 FFDCE8'.split()], float)
R['duck'] = np.array([[int(h[i:i+2],16) for i in (0,2,4)] for h in '8A5208 C8860E F0BA1C FFE044 FFF488'.split()], float)
R['bill'] = np.array([[int(h[i:i+2],16) for i in (0,2,4)] for h in '6A1E08 A83C0C E86A14 FF9430 FFC070'.split()], float)
R['soap'] = np.array([[int(h[i:i+2],16) for i in (0,2,4)] for h in '8A3A72 C0609A EC8CBA FFB8D4 FFE0EE FFFFFF'.split()], float)

# a scallop: ribs fan out from the hinge at 0 toward +z, 40 units long, cupped at the rim
model('bubble_shell'); b = bone('body', -1, 0, 0, 0)
N, HALF = 9, 58
step = 2*HALF/N
for i in range(N):
    a = -HALF + step*(i+.5); k = 1 - .12*(abs(i-(N-1)/2)/((N-1)/2))**2; lift = .35 if i % 2 == 0 else 0
    for r0, r1, y, h in ((4, 15, 0, 1.8), (15, 28, 1.0, 2.0), (28, 39, 3.0, 2.2)):
        w = 2*math.tan(math.radians(step/2))*r1*k
        box(b, 0, y + lift, (r0+r1)/2*k, w*.98, h, (r1-r0)*k + .6, 'blush', rot=(0, a, 0), at=(0, 0, 0))
        box(b, 0, y + lift, (r0+r1)/2*k, w*.42, h + 1.8, (r1-r0)*k + .2, 'shell', rot=(0, a, 0), at=(0, 0, 0))     # the ridge of the rib
    box(b, 0, 4.6 + lift, 39.6*k, 2*math.tan(math.radians(step/2))*39*k*.62, 2.4, 3.0, 'shell', rot=(0, a, 0), at=(0, 0, 0))   # the scalloped lip
box(b, 0, 0, 2, 13, 3.4, 6, 'blush'); box(b, -7.5, 0, 1.5, 4, 2.6, 4, 'shell'); box(b, 7.5, 0, 1.5, 4, 2.6, 4, 'shell')

# a bath duck, 14 units long, front +z
model('bubble_duck'); b = bone('body', -1, 0, 0, 0)
box(b, 0, 0, -.5, 8, 5, 10, 'duck'); box(b, 0, 1, -6.2, 5, 3.4, 2, 'duck'); box(b, 0, 3.6, -6.8, 3.4, 2.2, 1.8, 'duck', rot=(25, 0, 0))
for s in (1, -1): box(b, s*4.4, 1.2, -1, 1.2, 3.0, 6, 'duck', rot=(-8, 0, 0))
box(b, 0, 4.6, 3.4, 6, 6, 5.6, 'duck')
box(b, 0, 5.6, 7.2, 4.4, 1.3, 2.6, 'bill'); box(b, 0, 4.6, 6.9, 3.6, 1.0, 2.0, 'bill')
for s in (1, -1):
    box(b, s*3.05, 7.6, 4.6, .4, 1.7, 1.5, 'rock'); box(b, s*3.2, 8.5, 4.9, .3, .7, .6, 'cloth')
    box(b, s*1.6, 7.7, 6.25, 1.3, 1.6, .3, 'rock')

# a bar of bath soap, 12 units long
model('bubble_soap'); b = bone('body', -1, 0, 0, 0)
box(b, 0, 0, 0, 8, 4, 12, 'soap'); box(b, 0, 4, 0, 6.6, .9, 10.6, 'soap', art='plate'); box(b, 0, -.9, 0, 6.6, .9, 10.6, 'soap')
box(b, 4.2, .5, 0, .5, 3, 10.4, 'soap'); box(b, -4.2, .5, 0, .5, 3, 10.4, 'soap'); box(b, 0, .5, 6.2, 6.4, 3, .5, 'soap'); box(b, 0, .5, -6.2, 6.4, 3, .5, 'soap')

finish(sys.argv[1], 'magic_kit_draft', 512)
