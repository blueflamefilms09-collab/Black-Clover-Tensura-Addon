import sys; sys.path.insert(0,'/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib; spell_lib.K = 1.55
def ramp(k, s): R[k] = np.array([[int(h[i:i+2], 16) for i in (0, 2, 4)] for h in s.split()], float)
ramp('pfur', '1A0828 34104A 521E72 723494 9654B8')
ramp('pale', '6E5A86 A08AB8 CCBCE0 ECE2F8 FFFFFF')
ramp('ink', '08040E 100818 1C0E28 2C1A3C 3E2A52')
ramp('venom', '1E4A08 3E8210 70B81C A8E632 DCFF70 F4FFC0')
ramp('eye', '9CF020 C4FF40 E4FF80 F4FFC8 FFFFFF')
ramp('pscale', '1C0830 351052 521C76 742E9A 9A4CBC C486DA')
ramp('gut', '26380C 436016 6A8A22 98B83A C8E068')
ramp('toad', '222608 3C420E 5C6416 848C22 ACB038 D0CC60')
ramp('blot', '4A3404 805C0A B8901A E4C034 FCE878')
ramp('mouth', '30041E 5A0A36 8C1854 B83478 DC64A0')
ramp('hatc', '0C070E 180E1C 26182C 38263E 4E3854')
ramp('mask', '7E7462 AEA48C D6CCB0 F0EAD6 FFFCF0')
ramp('glass', '1C7470 2AA89A 4CD4BC 92F2DC D8FFF4')
ramp('mint', '50E090 80FFB0 B0FFD0 E0FFF0 FFFFFF')
ramp('iron', '141218 26222E 3A3446 524A60 70667E')
ramp('wall', '24102E 3A1C46 542C60 72427C 926098')
ramp('tile', '14061E 280C38 401656 5C2476 7E3A98')
ramp('dark', '1A0C08 301A10 482A1A 62402A 7E5A3C')
ramp('sack', '3A2614 604322 8A6636 B28C54 D2B27A')
ramp('rot', '14081A 281030 401C46 5A2E5C 76486E')

# ------------------------------------------------ badger (Aufwachen Dachs)
model('poison_badger'); body = bone('body', -1, 0, 9, 0)
box(body, 0, 6, -3, 13, 10, 17, 'pfur', art='hairs'); box(body, 0, 7, 6, 11, 10, 6, 'pfur', art='hairs')
box(body, 0, 15.6, -3, 5, 1.4, 14, 'pale', art='hairs')
for x, y, z, s in ((-4.6, 15.6, -7, 2.2), (4.8, 15.6, 1, 2.8), (-6.6, 10, 3, 2.4), (6.6, 9, -6, 2.6)): box(body, x, y, z, s, 1, s, 'venom')
for x, z, h in ((-3, 2, 3.4), (2, -5, 2.6), (4, 5, 4), (-4, -9, 2.2)): box(body, x, 6 - h, z, 1.6, h, 1.6, 'venom', art='drip')
head = bone('head', body, 0, 11, 8)
box(head, 0, 7, 12.5, 11, 9, 8, 'pale', art='hairs'); box(head, 0, 7, 18.5, 7, 5, 5, 'pale'); box(head, 0, 10.4, 21.2, 3.4, 2.4, 1.2, 'ink')
for s in (-1, 1):
    box(head, s * 3.6, 9.4, 12.6, 3.4, 7.2, 8.6, 'ink')                 # the two dark stripes of a badger, over the eyes
    box(head, s * 2.4, 11.6, 19, 1.6, 1.0, 5, 'ink')
    box(head, s * 5.0, 12.4, 16.6, 1.0, 2.2, 1.8, 'eye'); box(head, s * 3.6, 12.4, 17.1, 2.0, 2.2, .6, 'eye')
    box(head, s * 4.2, 16, 10, 3, 3, 2, 'ink'); box(head, s * 4.2, 16.7, 10.9, 1.4, 1.6, .6, 'mouth')
    box(head, s * 2.2, 4.8, 19.6, 1.0, 2.4, 1.0, 'mask')
jaw = bone('jaw', head, 0, 7, 11)
box(jaw, 0, 4.6, 15.6, 6.4, 2.6, 9, 'ink'); box(jaw, 0, 7.0, 15.6, 5.2, .5, 8, 'mouth')
for s in (-1, 1): box(jaw, s * 2.4, 7.2, 19, .9, 1.8, .9, 'mask')
for n, x, z in (('fl', 5.6, 6), ('fr', -5.6, 6), ('bl', 5.8, -9), ('br', -5.8, -9)):
    g = bone(n, body, x, 9, z)
    box(g, x, 2, z, 4.6, 8, 5, 'ink', art='hairs'); box(g, x, 0, z + 1, 5.2, 2.6, 6.4, 'pfur')
    for k in (-1.7, 0, 1.7): box(g, x + k, 0, z + 5, .9, 1.4, 2.6, 'mask')
tail = bone('tail', body, 0, 12, -11)
box(tail, 0, 9, -13.5, 6, 6, 6, 'pfur', art='hairs'); box(tail, 0, 9.6, -17.5, 4, 4.6, 3, 'pale', art='hairs')

# ------------------------------------------------ basilisk (its breath)
model('poison_basilisk'); n0 = bone('n0', -1, 0, 0, -4)
box(n0, 0, 0, -4, 11, 9, 10, 'pscale', art='scales'); box(n0, 0, 0, 1.2, 8, 9, 1.6, 'gut', art='bands')
n1 = bone('n1', n0, 0, 8, -4)
box(n1, 0, 7.5, -3.5, 10, 9, 9, 'pscale', art='scales'); box(n1, 0, 7.5, 1.2, 7, 9, 1.6, 'gut', art='bands')
n2 = bone('n2', n1, 0, 16, -3)
box(n2, 0, 15.5, -2.5, 9, 9, 8.5, 'pscale', art='scales'); box(n2, 0, 15.5, 2, 6.4, 9, 1.4, 'gut', art='bands')
for g, y in ((n0, 3), (n1, 11), (n2, 19)): box(g, 0, y, -9.4, 1.8, 6, 3, 'venom', rot=(-20, 0, 0))
head = bone('head', n2, 0, 24, -2)
box(head, 0, 22.5, 1, 13, 8, 12, 'pscale', art='scales'); box(head, 0, 23.5, 10.5, 10, 6, 8, 'pscale', art='scales'); box(head, 0, 22.4, 10.5, 9, 1.2, 8, 'mouth')
for s in (-1, 1):
    box(head, s * 4.4, 29.6, 5.6, 5, 2.4, 5, 'ink', rot=(0, 0, -s * 16))     # the heavy brow
    box(head, s * 6.4, 26.4, 5.6, .9, 3.4, 4.2, 'eye'); box(head, s * 4.6, 26.4, 7.1, 3.4, 3.2, .7, 'eye'); box(head, s * 4.6, 26.6, 7.6, .9, 2.8, .4, 'ink')
    box(head, s * 2.6, 28.2, 14.6, 1.4, 1.4, .8, 'ink')
    box(head, s * 3.8, 18.6, 13, 1.4, 4.4, 1.6, 'mask'); box(head, s * 3.2, 20.6, 9, 1.1, 2.4, 1.1, 'mask')
    for k, (z, l) in enumerate(((1, 9), (-2.4, 7), (-5, 5))): box(head, s * 7.6 + s * l * .4, 23 + k * 2.6, z, l, 1.2, 2.6, 'venom', rot=(0, s * 30, s * 26))
for k, (x, h) in enumerate(((-4.6, 5), (-2.4, 7), (0, 10), (2.4, 7), (4.6, 5))):                   # its crown
    box(head, x, 30.5, -.5, 1.9, h * .62, 2.2, 'blot', rot=(-16, 0, -x * 4), at=(x, 30.5, -.5)); box(head, x, 30.5 + h * .6, -.5, 1.1, h * .42, 1.3, 'blot', rot=(-16, 0, -x * 4), at=(x, 30.5, -.5))
jaw = bone('jaw', head, 0, 22.5, 0)
box(jaw, 0, 19.6, 6.5, 9.4, 3, 15, 'pscale', art='scales'); box(jaw, 0, 22.3, 7, 8, .6, 13, 'mouth'); box(jaw, 0, 22.7, 8, 2.4, .7, 12, 'venom')
for s in (-1, 1):
    for z, h in ((13, 3.4), (10, 2), (7, 1.8)): box(jaw, s * 3.6, 22.6, z, 1.1, h, 1.1, 'mask')

# ------------------------------------------------ toad (Blight Spit)
model('poison_toad'); body = bone('body', -1, 0, 6, 0)
box(body, 0, 2, -3, 18, 9, 14, 'toad', art='scales'); box(body, 0, 11, -4, 14, 3, 10, 'toad', art='scales')
box(body, 0, 8.6, 6, 17, 6.4, 8, 'toad'); box(body, 0, 8.2, 6.4, 16, .7, 7.4, 'mouth')
for x, y, z, s in ((-5, 13.4, -5, 3.4), (4, 13.6, -2, 2.6), (1, 13.6, -8, 3), (-8.6, 7, -6, 3), (8.6, 5, -2, 3.4), (-9, 4, 1, 2.4), (6, 13.8, -7, 2)): box(body, x, y, z, s, 1.6, s, 'blot')
for s in (-1, 1):
    box(body, s * 5.6, 14.4, 5, 6.2, 5.6, 5.6, 'toad'); box(body, s * 5.6, 15.4, 8, 4.4, 4, .7, 'blot'); box(body, s * 5.6, 16.6, 8.5, 3.6, 1.2, .5, 'ink')
    box(body, s * 2, 12.6, 10.2, 1.2, .9, .5, 'ink')
    box(body, s * 8.6, 0, 6, 4, 8, 4.4, 'toad', rot=(0, 0, s * 12)); box(body, s * 9.6, 0, 8.6, 6, 1.8, 5, 'gut')
    box(body, s * 10.6, 1, -5, 6, 7, 11, 'toad', art='scales'); box(body, s * 11.6, 0, 1, 5, 2, 8, 'gut')
jaw = bone('jaw', body, 0, 8, 1)
box(jaw, 0, 4.4, 6, 16, 3.6, 9, 'gut'); box(jaw, 0, 7.6, 6.4, 14.6, .7, 7.6, 'mouth'); box(jaw, 0, 2.4, 6.2, 11, 2.2, 7, 'blot', art='down')

# ------------------------------------------------ scorpion tail and claw (Paralytic Sting)
model('poison_sting'); prev = -1
y = 0
for k, (w, h) in enumerate(((9, 8), (8.2, 7.6), (7.4, 7.2), (6.6, 6.8), (5.8, 6.4))):
    g = bone('s%d' % k, prev, 0, y, 0); box(g, 0, y + .2, 0, w, h - .2, w, 'pscale', art='plates'); box(g, 0, y + h - 2, 0, w + 1.4, 1.6, w + 1.4, 'ink'); box(g, 0, y + 1.6, -w / 2 - .8, 1.6, 2.6, 2, 'venom'); y += h; prev = g
g = bone('sting', prev, 0, y, 0)
box(g, 0, y, 0, 8, 7, 8, 'pscale', art='scales'); box(g, 0, y + 1, 4.4, 4.6, 4, 1.2, 'venom')
box(g, 0, y + 6.6, .4, 4.2, 5, 4.2, 'venom', rot=(14, 0, 0)); box(g, 0, y + 11, 2.6, 2.8, 5, 2.8, 'venom', rot=(42, 0, 0)); box(g, 0, y + 14, 6, 1.6, 5, 1.6, 'mask', rot=(74, 0, 0))

model('poison_claw'); arm = bone('arm', -1, 0, 0, 0)
box(arm, 0, 0, 0, 5, 14, 5, 'pscale', art='plates'); box(arm, 0, 12.6, 0, 6.4, 3, 6.4, 'ink')
hand = bone('hand', arm, 0, 14, 0)
box(hand, 0, 14, 0, 11, 9, 7, 'pscale', art='scales'); box(hand, 0, 16, 3.8, 6, 4, .8, 'venom')
for n, s, l in (('a', 1, 13), ('b', -1, 10)):
    g = bone(n, hand, s * 3.4, 22, 0)
    box(g, s * 4.2, 22, 0, 4.4, l * .6, 4.6, 'pscale', art='plates'); box(g, s * 3.2, 22 + l * .55, 0, 3, l * .35, 3, 'ink', rot=(0, 0, s * 26)); box(g, s * 1.8, 22 + l * .82, 0, 1.6, l * .26, 1.8, 'venom', rot=(0, 0, s * 48))
    for k in (0, 1, 2): box(g, s * 1.6, 23.6 + k * 2.6, 0, 1.4, 1.2, 1.2, 'mask')

# ------------------------------------------------ the house of the poison cloud (Poison Cloud's Abode)
model('poison_house'); h = bone('house', -1, 0, 0, 0)
box(h, 0, 0, 0, 20, 2.4, 18, 'iron', art='wall'); box(h, 0, 2.4, 0, 17, 13, 15, 'wall', art='wall')
for x in (-8.8, 8.8):
    for z in (-7.8, 7.8): box(h, x, 2.4, z, 2, 13, 2, 'dark', art='bands')
box(h, 0, 14.6, 0, 19, 1.6, 17, 'dark')
box(h, 0, 2.4, 7.9, 6.6, 8.6, .8, 'dark'); box(h, 0, 2.8, 8.4, 4.8, 7.4, .4, 'ink'); box(h, 0, 4.4, 8.8, 3.2, 3.4, .3, 'eye')
for s in (-1, 1):
    box(h, s * 6, 8, 7.8, 3.8, 4.2, .8, 'dark'); box(h, s * 6, 8.6, 8.4, 2.6, 3, .3, 'eye'); box(h, s * 8.8, 7.6, 0, .8, 5, 5, 'dark'); box(h, s * 9.3, 8.4, 0, .4, 3.4, 3.4, 'eye')
for k, (w, d, hh, ox, oz, t) in enumerate(((23, 21, 3.4, 0, 0, 0), (18.6, 17, 3.4, .5, 0, 2), (14.2, 13, 3.6, 1.1, 0, 4), (10, 9.4, 3.8, 2, -.3, 8), (6.4, 6, 4, 3.2, -.6, 14), (3.6, 3.4, 4, 5, -1, 30))):
    y = 16 + (0, 3.2, 6.4, 9.8, 13.3, 16.8)[k]; box(h, ox, y, oz, w, hh, d, 'tile', art='tiles', rot=(0, 0, -t))
box(h, 8.6, 19.4, 0, 1.8, 2, 1.8, 'blot'); box(h, -7, 15, -4, 4, 14, 4, 'iron', art='wall', rot=(0, 0, 10)); box(h, -8.4, 28.4, -4, 5.4, 2, 5.4, 'dark')
box(h, 8, 2.4, 9.4, 3.4, 3, 3.4, 'iron'); box(h, 8, 5.2, 9.4, 2.6, .6, 2.6, 'venom')

# ------------------------------------------------ the neighbours: stitched curse dolls
model('poison_doll'); body = bone('body', -1, 0, 6, 0)
box(body, 0, 5, 0, 8, 9, 5, 'sack', art='wall'); box(body, 0, 9.6, 2.6, 3.4, 3.4, .5, 'mouth'); box(body, 0, 7.4, 2.7, 6, .7, .4, 'ink')
for s in (-1, 1): box(body, s * 2.4, 0, 0, 3.2, 5.4, 3.4, 'sack'); box(body, s * 2.4, 0, .6, 3.6, 1.6, 4.2, 'rot')
head = bone('head', body, 0, 14, 0)
box(head, 0, 14, 0, 12, 10, 8.4, 'sack', art='wall'); box(head, 0, 22.6, 0, 12.8, 2.2, 9.2, 'rot', art='hairs')
for s in (-1, 1):
    for a in (45, -45): box(head, s * 3, 18.4, 4.4, 4.6, 1.1, .5, 'ink', rot=(0, 0, a))
    box(head, s * 3, 18.5, 4.3, 1.4, 1.2, .5, 'eye')
box(head, 0, 15.6, 4.4, 7, .8, .5, 'ink')
for x in (-2.4, -.8, .8, 2.4): box(head, x, 15, 4.5, .6, 2.2, .4, 'ink')
for x, y, z, r in ((4, 23, 1, -34), (-5, 12, 1.6, 52)):
    g = head if y > 14 else body; box(g, x, y, z, .7, 6, .7, 'mask', rot=(0, 0, r), at=(x, y, z)); box(g, x + (3.6 if r < 0 else -4.8), y + (4.2 if r < 0 else 3.2), z, 1.8, 1.8, 1.8, 'venom')
for n, s in (('armL', 1), ('armR', -1)):
    g = bone(n, body, s * 4, 12.4, 0); box(g, s * 7.6, 10.8, 0, 7.6, 3, 3, 'sack'); box(g, s * 11.8, 10.6, 0, 1.6, 3.4, 3.4, 'rot')

# ------------------------------------------------ the rotting hand (Withering Touch)
model('poison_hand'); arm = bone('arm', -1, 0, 0, -12)
box(arm, 0, -3, -14, 6.4, 6, 13, 'rot', art='wall'); box(arm, 0, -3.4, -19, 8.4, 6.8, 4, 'ink', art='hairs'); box(arm, 2.4, 1.6, -13, 2.2, 1.6, 4, 'venom')
palm = bone('palm', arm, 0, 0, -7)
box(palm, 0, -2.2, -3, 10.6, 4.4, 9, 'rot', art='wall'); box(palm, -2, 2, -2, 3, .8, 3, 'venom'); box(palm, 0, 2.2, -3, 1.2, .9, 8, 'mask')
for k, x in enumerate((-4, -1.35, 1.35, 4)):
    l = (6, 7.4, 7, 5.4)[k]
    a = bone('f%d' % k, palm, x, 0, 1.4); box(a, x, -1.3, 1.4 + l / 2, 2.3, 2.6, l, 'rot'); box(a, x, -1.7, 1.4 + l - .4, 2.9, 3.4, 1.8, 'mask')
    b = bone('g%d' % k, a, x, 0, 1.4 + l); box(b, x, -1.1, 1.4 + l + l * .36, 1.9, 2.2, l * .7, 'rot'); box(b, x, -1.4, 1.4 + l + l * .7 + 1.3, 1.2, 1.6, 3.4, 'venom', rot=(24, 0, 0))
th = bone('thumb', palm, -5, -1, -4); box(th, -7.2, -2.4, -1.4, 2.8, 2.8, 7, 'rot', rot=(0, -30, 0)); box(th, -9.4, -2.2, 3.2, 1.6, 2, 5, 'venom', rot=(20, -10, 0))

# ------------------------------------------------ plague doctor's mask (Pestilence Stream)
model('poison_mask'); m = bone('mask', -1, 0, 0, 0)
box(m, 0, -6, -4, 13, 14, 9, 'hatc', art='wall'); box(m, 0, -5, 1, 10, 11, 1.6, 'mask', art='wall')
box(m, 0, 8, -2, 21, 1.6, 19, 'hatc'); box(m, 0, 9.6, -2.6, 12, 7, 11, 'hatc', art='wall'); box(m, 0, 9.8, -2.6, 12.6, 2, 11.6, 'mouth')
for s in (-1, 1):
    box(m, s * 3, -.4, 2, 4.4, 4.4, 1.2, 'iron'); box(m, s * 3, .4, 2.8, 2.8, 2.8, .6, 'eye')
    for y in (-3, -.6): box(m, s * 5.2, y, .4, .7, .7, 1.8, 'ink')
for k, (w, h, z, y) in enumerate(((7, 6.4, 4, -6), (6, 5.4, 7, -6.8), (4.8, 4.2, 10, -7.8), (3.4, 3, 12.8, -9), (2, 2, 15, -10.4))): box(m, 0, y, z, w, h, 3.4, 'mask', rot=(10 + k * 6, 0, 0))
box(m, 0, -.6, 6, .6, .6, 8, 'ink', rot=(16, 0, 0))
box(m, 0, -11, -3, 17, 5, 11, 'hatc', art='hairs'); box(m, 0, -13.4, -3, 22, 3, 13, 'hatc', art='hairs'); box(m, 0, -9, 2.8, 3, 3, 1, 'blot')

# ------------------------------------------------ the draught (Antidote)
model('poison_bottle'); b = bone('b', -1, 0, 0, 0)
box(b, 0, 0, 0, 13, 1.6, 13, 'glass'); box(b, 0, 1.6, 0, 16, 10, 16, 'glass', art='gem'); box(b, 0, 11.6, 0, 12, 2, 12, 'glass'); box(b, 0, 13.6, 0, 6, 4.4, 6, 'glass'); box(b, 0, 17, 0, 8, 1.6, 8, 'mask')
for s in (-1, 1):
    box(b, 0, 3, s * 8.2, 3, 8, .5, 'mint'); box(b, 0, 5.5, s * 8.35, 8, 3, .5, 'mint')
cork = bone('cork', b, 0, 18.6, 0); box(cork, 0, 18.6, 0, 5.4, 4, 5.4, 'sack', art='wall')

# ------------------------------------------------ the cauldron (Deluge of Venom)
model('poison_cauldron'); c = bone('c', -1, 0, 0, 0)
for y, h, w in ((3, 3, 17), (6, 5, 23), (11, 6, 27), (17, 4.6, 23)):
    box(c, 0, y, 0, w, h, w - 8, 'iron', art='wall'); box(c, 0, y, 0, w - 8, h, w, 'iron', art='wall')
for s in (-1, 1):
    box(c, s * 13, 21, 0, 3.2, 3.6, 14, 'iron', art='plate'); box(c, 0, 21, s * 13, 14, 3.6, 3.2, 'iron', art='plate')
    for z in (-1, 1): box(c, s * 9.6, 21.05, z * 9.6, 3.2, 3.5, 11.4, 'iron', art='plate', rot=(0, -s * z * 45, 0))
    box(c, s * 15, 15, 0, 2.4, 2, 10, 'ink'); box(c, s * 15, 10, 0, 2, 5, 2, 'ink')
    for z in (-1, 1): box(c, s * 7.5, 0, z * 7.5, 4.6, 4, 4.6, 'ink')
for x, h in ((-9, 8), (-4, 5), (6, 11), (10, 4)):
    box(c, x * .65, 24.6 - h, 14.4, 2.6, h, 1, 'venom', art='drip'); box(c, -x * .65, 24.6 - h * .8, -14.4, 2.6, h * .8, 1, 'venom', art='drip')
    box(c, 14.4, 24.6 - h * .9, x * .65, 1, h * .9, 2.6, 'venom', art='drip'); box(c, -14.4, 24.6 - h * .7, -x * .65, 1, h * .7, 2.6, 'venom', art='drip')
box(c, 0, 9, 13.8, 7, 7, .8, 'pale'); box(c, -1.8, 11.4, 14.4, 2, 2.4, .4, 'ink'); box(c, 1.8, 11.4, 14.4, 2, 2.4, .4, 'ink'); box(c, 0, 7, 13.8, 4, 2, .8, 'pale')
box(c, 0, 21, 0, 25, 2, 13, 'venom', art='flow'); box(c, 0, 21.05, 0, 13, 2, 25, 'venom', art='flow'); box(c, 0, 21.1, 0, 19, 2, 19, 'venom', art='flow')

# ------------------------------------------------ the fog bomb
model('poison_bomb'); b = bone('b', -1, 0, 0, 0)
box(b, 0, -7, 0, 14, 14, 14, 'iron', art='plate')
for ax in (0, 1, 2):
    box(b, 0, -5.5, 0, 16.4 if ax == 0 else 9, 11 if ax != 1 else 9, 16.4 if ax == 2 else 9, 'iron')
box(b, 0, -1.6, 0, 16.8, 3.2, 16.8, 'tile')
box(b, 0, -5, 8.4, 8, 8, .6, 'pale'); box(b, -2, -1.6, 8.9, 2.2, 2.6, .4, 'eye'); box(b, 2, -1.6, 8.9, 2.2, 2.6, .4, 'eye'); box(b, 0, -4.6, 8.9, 4, 1.4, .4, 'ink')
box(b, 0, 7, 0, 6, 3, 6, 'dark'); box(b, .6, 10, 0, 1.4, 4, 1.4, 'sack', rot=(0, 0, -26))

# ------------------------------------------------ the needle
model('poison_needle'); n = bone('n', -1, 0, 0, 0)
box(n, 0, -1.6, -5, 3.2, 3.2, 14, 'ink'); box(n, 0, -2.6, 3, 5.2, 5.2, 3, 'pscale'); box(n, 0, -1.8, 7.5, 3.6, 3.6, 6, 'venom'); box(n, 0, -1.2, 12.5, 2.4, 2.4, 4.4, 'venom'); box(n, 0, -.6, 16.4, 1.2, 1.2, 4, 'mask')
for s in (-1, 1):
    box(n, s * 3, -.5, -10, 4, 1, 6, 'venom', rot=(0, s * 24, 0)); box(n, 0, s * 3 - 2, -10, 1, 4, 6, 'pscale', rot=(-s * 24, 0, 0))
    box(n, s * 2.8, -.5, 2.4, 2.2, 1, 3, 'mask', rot=(0, s * 40, 0))

finish(sys.argv[1], 'magic_kit_draft', 512)

# painted swatches below the figures: four pixel clouds (64x64 at y 384), a liquid band (256), a drop (320), a pool (0,448), white (448,448)
import numpy as np
from PIL import Image
out = sys.argv[1] + '/magic_kit_draft.png'; im = np.array(Image.open(out).convert('RGBA')); assert not im[384:, :, 3].any()
g = np.random.default_rng(31)
pal = np.array([[int(h[i:i+2], 16) for i in (0, 2, 4)] for h in '6C6874 87838E A29EAA BEBAC4 D6D2DC EAE7EF FBFAFD'.split()], np.uint8)
def noise(n, c): return np.kron(g.random((n // c + 1, n // c + 1)), np.ones((c, c)))[:n, :n]
up = lambda q: np.kron(q, np.ones((2, 2) + (1,) * (q.ndim - 2)))
def cloud(k):
    y, x = np.mgrid[0:32, 0:32] + .5
    wx = x + (noise(32, 4) - .5) * 5 + np.sin(y * .45 + k) * 1.6; wy = y + (noise(32, 4) - .5) * 4 + np.sin(x * .38 + 2 * k) * 1.4
    f = np.zeros((32, 32))
    for cx, cy, r in [(16, 17, 9.5), (10.5, 19, 6.5), (21.5, 18, 6.8), (13, 11.5, 6), (20, 11, 5.2)]:
        cx += g.uniform(-1.5, 1.5); cy += g.uniform(-1.5, 1.5); f += np.clip(1 - np.hypot(wx - cx, wy - cy) / (r * 1.25), 0, 1) ** 1.5
    v = .50 + (f - np.roll(f, 3, 0)) * .55 - (y - 16) / 55 + (noise(32, 2) - .5) * .22 + (noise(32, 4) - .5) * .18
    h = np.clip((f - .10) / .45 + (noise(32, 2) - .5) * .7, 0, 1); a = np.where(h > .06, 70 + 185 * h, 0); a[[0, -1]] = 0; a[:, [0, -1]] = 0
    im[384:448, k * 64:k * 64 + 64, :3] = up(pal[(np.clip(v, 0, .999) * 7).astype(int)]); im[384:448, k * 64:k * 64 + 64, 3] = up(a)
for k in range(4): cloud(k)
# liquid: a wet band (u along the flow): ragged dark rim, a bright streak, dark bubbles with a glint
v = .62 + .0 * np.zeros((32, 32)); y, x = np.mgrid[0:32, 0:32] + .5
v = .58 + .14 * np.sin(x * .5 + np.sin(y * .4) * 2) + (noise(32, 2) - .5) * .16 - .26 * (np.abs(y - 16) > 10)
v[(np.abs(y - 10 - 1.5 * np.sin(x * .4)) < 1.4)] = .98
a = np.where(np.abs(y - 16 - 1.2 * np.sin(x * .7)) < 14 - 3 * noise(32, 2), 255, 0)
for bx, by, r in [(7, 18, 3), (19, 21, 4), (26, 14, 2.2), (13, 24, 2)]:
    d = np.hypot(x - bx, y - by); v[d < r] = .16; v[(d < r) & (d > r - 1.1)] = .42; v[np.hypot(x - bx + r * .4, y - by + r * .4) < .9] = .99
im[384:448, 256:320, :3] = up(pal[(np.clip(v, 0, .999) * 7).astype(int)]); im[384:448, 256:320, 3] = up(a)
y, x = np.mgrid[0:16, 0:16] + .5; d = np.hypot(x - 8, y - 8)
sp = np.zeros((16, 16, 4), np.uint8); sp[d < 7] = (110, 106, 120, 255); sp[d < 5.4] = (222, 218, 228, 255); sp[np.hypot(x - 6, y - 6) < 2.2] = (255, 255, 255, 255)
im[384:400, 320:336] = sp
# pool: an uneven puddle, darker rim, bubbles
y, x = np.mgrid[0:32, 0:32] + .5; an = np.arctan2(y - 16, x - 16); d = np.hypot(x - 16, y - 16)
edge = 12.5 + 2 * np.sin(an * 3 + 1) + 1.3 * np.sin(an * 7) + (noise(32, 2) - .5) * 2.5
v = .55 + (noise(32, 4) - .5) * .28 + (noise(32, 2) - .5) * .14; v[d > edge - 2.2] = .24
for k in range(9):
    bx, by = g.uniform(8, 24, 2); r = g.uniform(1.1, 2.6); q = np.hypot(x - bx, y - by); v[q < r] = .80; v[q < r - 1] = .34; v[np.hypot(x - bx + r * .35, y - by + r * .35) < .8] = .99
im[448:512, 0:64, :3] = up(pal[(np.clip(v, 0, .999) * 7).astype(int)]); im[448:512, 0:64, 3] = up(np.where(d < edge, 255, 0))
im[448:464, 448:464] = 255
Image.fromarray(im).save(out, optimize=True)
