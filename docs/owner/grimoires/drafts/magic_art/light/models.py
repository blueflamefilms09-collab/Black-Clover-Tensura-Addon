import sys; sys.path.insert(0,'/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import numpy as np
def ramp(s): return np.array([[int(h[i:i+2],16) for i in (0,2,4)] for h in s.split()], float)
R['sun']  = ramp('A85C04 DA9410 FFC42C FFE264 FFF4BC FFFFFF')    # golden-white body
R['rim']  = ramp('7A3A00 A85C04 D88C0C F7B81C FFD84A FFEC9A')    # the yellow edge
R['white']= ramp('E0B450 FFE08A FFF0C0 FFF9E0 FFFFFF FFFFFF')
R['light']= ramp('D08808 F6AE14 FFCC34 FFE476 FFF6C4 FFFFF4')

def taper(b, z0, z1, w0, w1, t, mat, n):
    """a blade: n slices from z0 to z1, width w0 -> w1"""
    for i in range(n):
        a, c = z0+(z1-z0)*i/n, z0+(z1-z0)*(i+1)/n; w = w0+(w1-w0)*(i+.5)/n
        box(b, 0, -t/2, (a+c)/2, w, t, abs(c-a)+.05, mat)

# ------------- the shard of the Sword of Judgment: pointed both ways, four lines through it
model('light_sword'); b = bone('body', -1, 0, 0, 0)
box(b, 0, -1.6, 0, 6.4, 3.2, 14, 'light')
taper(b, 7, 25, 5.8, 1.2, 2.4, 'light', 4); box(b, 0, -.5, 26.5, .9, 1, 4, 'white')
taper(b, -7, -17, 5.6, 1.4, 2.4, 'light', 3)
box(b, 0, -2.3, 2, 2.0, 4.6, 26, 'white')
for z, w in ((-9, 17), (-2.5, 30), (4.5, 28), (11.5, 15)):
    box(b, 0, -.8, z, w, 1.6, 1.8, 'rim')
    for s in (-1, 1): box(b, s*(w/2+1.4), -.45, z, 3, .9, .9, 'sun')
for z, h in ((-2.5, 14), (4.5, 12)):
    box(b, 0, -h/2, z, 1.4, h, 1.6, 'rim')

# ------------- an arrow of judgment
model('light_arrow'); b = bone('body', -1, 0, 0, 0)
box(b, 0, -.9, -3, 1.8, 1.8, 30, 'sun')
for i, w in enumerate((8.6, 5.4, 2.2)): box(b, 0, -1.1, 13+i*3.4, w, 2.2, 3.5, 'sun' if i < 2 else 'white')
for i, w in enumerate((8, 5.6)):
    box(b, 0, -.4, -17+i*3.4, w, .8, 3.5, 'rim'); box(b, 0, -w/2, -17+i*3.4, .8, w, 3.5, 'rim')

# ------------- an imperial sword of conviction: a king's greatsword of light
model('light_imperial'); b = bone('body', -1, 0, 0, 0)
box(b, 0, -1.2, 8, 8, 2.4, 24, 'light'); taper(b, 20, 29, 6, 1.2, 2.4, 'light', 3)
box(b, 0, -1.6, 9, 2.2, 3.2, 28, 'white')
box(b, 0, -1.8, -5.4, 12, 3.6, 3.4, 'rim'); box(b, 0, -2.2, -5.4, 4.4, 4.4, 4.4, 'white')
for s in (-1, 1):
    box(b, s*8, -1.4, -4.6, 5, 2.8, 2.8, 'rim'); box(b, s*11.2, -1.2, -2.4, 2.4, 2.4, 4, 'rim'); box(b, s*12.4, -.9, .8, 1.6, 1.8, 3, 'sun')
box(b, 0, -1.3, -11, 2.6, 2.6, 8, 'rim'); box(b, 0, -2.4, -16.4, 4.8, 4.8, 3.6, 'sun'); box(b, 0, -1, -19, 2, 2, 2, 'white')

# ------------- the light-step: the shape of a person, left behind
model('light_step'); b = bone('body', -1, 0, 16, 0)
box(b, 0, 12, 0, 8, 12, 4, 'sun'); box(b, 0, 24, 0, 8, 8, 8, 'white')
for s, leg, arm in ((1, 24, -34), (-1, -30, 40)):
    box(b, s*2, 0, 0, 4, 12, 4, 'rim', rot=(leg, 0, 0), at=(s*2, 12, 0))
    box(b, s*6, 12, 0, 4, 12, 4, 'rim', rot=(arm, 0, 0), at=(s*6, 23, 0))

# ------------- the Absolute Monarch of Divine Brilliance
model('light_monarch'); body = bone('body', -1, 0, 0, 0)
# robe: flaring skirt of panels
for i, (w, d, y, h) in enumerate(((27, 18, 0, 8), (23, 16, 8, 8), (19, 14, 16, 8))):
    n = 5 - (i > 1)
    for k in range(n):
        box(body, -w/2 + w*(k+.5)/n, y, 0, w/n + .1, h, d + (1.6 if k % 2 == 0 else -1.2), 'light' if k % 2 == 0 else 'sun')
    box(body, 0, y - (0 if i else .0), 0, w + 1.2, 1.6, d + 2.4, 'rim')
box(body, 0, 0, 9.4, 6, 22, 1.6, 'white'); box(body, 0, 0, 10.4, 2, 22, 1, 'rim')
for s in (-1, 1):
    box(body, s*13, 0, 0, 4, 16, 10, 'rim', rot=(0, 0, s*14), at=(s*13, 16, 0))
box(body, 0, 24, 0, 14, 4, 9, 'rim', art='belt')
box(body, 0, 28, 0, 16, 16, 10, 'light'); box(body, 0, 32, 5.4, 7, 7, 1.6, 'white', art='gem')
box(body, 0, 43, 0, 22, 4, 11, 'rim')
for s in (-1, 1):
    box(body, s*13, 41, 0, 9, 8, 12, 'light'); box(body, s*15.5, 47, 0, 5, 4, 8, 'rim'); box(body, s*17.5, 50, 0, 2.4, 6, 3, 'white', rot=(0, 0, -s*18))
# cape
for i in range(3): box(body, 0, 30-i*14, -7-i*2.6, 24+i*7, 17, 2, 'rim', rot=(10, 0, 0))
head = bone('head', body, 0, 47, 0)
box(head, 0, 47, 0, 10, 11, 10, 'white', art='godface')
box(head, 0, 56, 0, 12, 3, 12, 'rim')
for x, z, h in ((0, 5.4, 9), (-4.6, 5.4, 6), (4.6, 5.4, 6), (-5.4, -4, 7), (5.4, -4, 7), (0, -5.4, 8), (-5.6, 1, 5), (5.6, 1, 5)): box(head, x, 58.6, z, 2.2, h, 1.4, 'light')
box(head, 0, 56.4, 6.2, 2.4, 2.4, 1, 'white')
for s in (1, -1):
    a = bone('armR' if s > 0 else 'armL', body, s*14, 45, 0)
    box(a, s*14.5, 32, 0, 6, 13, 6, 'light')
    f = bone('foreR' if s > 0 else 'foreL', a, s*14.5, 32, 0)
    box(f, s*14.5, 20, 0, 6.6, 12, 6.6, 'light'); box(f, s*14.5, 30, 0, 7.6, 2.4, 7.6, 'rim'); box(f, s*14.5, 16, 0, 5, 5, 5, 'white')
    if s > 0:   # a sceptre-sword held upright in the right hand
        h = bone('blade', f, 14.5, 18, 0)
        box(h, 14.5, 10, 0, 2.2, 14, 2.2, 'rim'); box(h, 14.5, 23, 0, 11, 2.6, 3, 'rim')
        for i, w in enumerate((5, 4.6, 4.2, 3, 1.4)): box(h, 14.5, 25.6+i*7, 0, w, 7.1, 1.6, 'white' if i > 2 else 'light')
finish(sys.argv[1], 'magic_kit_draft', 512)
