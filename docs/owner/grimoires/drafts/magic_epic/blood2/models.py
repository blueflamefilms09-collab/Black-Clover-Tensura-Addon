"""Blood Magic: the Red Beast (own creature), the reaping scythe and the thorny frame, blocky models built, lit and baked in Blender through spell_lib; then the pictures of the liquid, the glass and the thin sheet.
Run: python -W ignore models.py out     Front +z, up +y, one unit = one pixel = 1/16 block."""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
import spell_lib
from spell_lib import *
spell_lib.K = 1
def ramp(s): return np.array([[int(h[i:i+2],16) for i in (0,2,4)] for h in s.split()], float)
WET = ramp('16040A 2C060E 480914 6E0E1C 98162A C42A3A F07C74 FFE9DF'); GLASS = ramp('0C0408 1A060C 2C0A14 44101C 641A28 8E2C38 D46C6A FFE4DC')
R['wet'] = WET; R['glass'] = GLASS; R['edge'] = ramp('2C060E 5A0C18 9A1826 D02C3A F0685E FFC2AE'); R['maw'] = ramp('080204 12040A 200810'); R['pole'] = ramp('1C040C 3A0812 6A101C 9A1C28 C83A40'); R['back'] = ramp('6A1420 8E2430 AC3640 C44C50 E07A74 FFD0C4'); R['belly'] = ramp('12030A 26060E 3E0A14 560E1A 74141F'); R['cut'] = ramp('5A0C18 9A1826 D8343E FF8272 FFE9DF'); R['slab'] = ramp('2A060E 470A15 640F1C 821723 A0222E C43C42'); R['lamp'] = ramp('FF9A7A FFD8B0 FFFFF0')
def skin(f, light):
    """wet: a lit upper lip that runs down in drips, a dark belly, one hard window of light. glass: planes broken across with sharp seams. edge: brighter towards one side"""
    h, w = light.shape; g = seed(f['id']); y, x = np.mgrid[0:h, 0:w]; m, side = f['mat'], f['side']; n1 = noise(g, h, w, 5); c = (x+.5)/w; s = 1-(y+.5)/h
    if m == 'lamp': return R[m][np.minimum(2, (n1*3).astype(int))].copy()
    if m == 'maw': return R[m][np.clip((n1*3).astype(int), 0, 2)].copy()
    if m == 'back': v = .30+.34*s+(n1-.5)*.12; v = np.where((y < 1) & (side not in ('top', 'bottom')), .86, v)
    elif m == 'belly': v = .62+(n1-.5)*.2; n2 = noise(g, h, w, 4); v = np.where(n2 > .56, .12, v); v = np.where(np.abs(n2-.56) < .035, .92, v)
    elif m == 'cut': v = .25+.70*(y/max(1, h-1)) if side != 'top' else .3+0*y
    elif m == 'pole': v = .30+.45*(1-c)+(n1-.5)*.2; v = np.where((y % 6) < .9, .12, v)
    elif m == 'slab': v = .40+.22*s+(n1-.5)*.12; k = (y+x*17.3+4*np.sin(x*2.1)) % 23; v = np.where(k < 8, v-.17, v); v = np.where((k > 15) & (k < 18), v+.15, v); v = np.where(x < 1, .95, v); v = np.where(x >= w-1, .08, v)
    elif m == 'wet':
        run = h*(.26+.16*np.sin(x*.9+g.random()*6)+.12*np.sin(x*2.1+g.random()*6)); v = np.where(y < run, .56, .34)-.10*(np.abs(y-run) < .8)+(n1-.5)*.16
        if side == 'top': v = .60+.12*(n1 > .55)
        if side == 'bottom': v = v*0+.18
        if side not in ('top', 'bottom') and h > 3: v = np.where(y < 1, .78, v); v = np.where(y >= h-1, .10, v)
        if min(w, h) > 5 and side != 'bottom': v = np.where((np.abs(x-w*.28) < 1.1) & (np.abs(y-h*.24) < min(2.4, h*.16)), .70, v); v = np.where((np.abs(x-w*.28) < .6) & (np.abs(y-h*.20) < 1.1), .97, v); v = np.where((np.abs(x-w*.28) < 1.1) & (np.abs(y-h*.24-min(2.4, h*.16)-1.2) < .7), .80, v)
    elif m == 'glass':
        k = (x*.8+y*.55+g.random()*9); q = np.floor(k/6.5); v = .20+.34*((q*.618+g.random()) % 1)+.10*s; v = np.where(k % 6.5 < .9, .80, v); v = np.where(y < 1, .74, v) if side != 'bottom' else v*.5; v = np.where(x == w-1, .06, v)
    else: v = .22+.62*(1-c)**1.6*(side != 'bottom'); v = np.where(x == 0, .95, v); v = v-.08*(((x+y) % 7) == 0)
    v = v+(light-.55)*.5; return R[m][(np.clip(v, 0, .999)*len(R[m])).astype(int)].copy()
spell_lib.paint = skin
def bx(b, x, y, z, w, h, d, mat='wet', rot=(0,0,0), at=None): box(b, x, y, z, w, h, d, mat, rot=rot, at=at)
# ---------------------------------------------------------------- the Red Beast, upper half only. foot (where the liquid takes over) at y 0, it leans forward
model('blood_body'); r = bone('root', -1, 0, 0, 0)
bx(r, 0, 0, -2, 16, 10, 12); bx(r, 0, 8, 0, 24, 11, 15, rot=(10,0,0)); bx(r, 0, 17, 2, 32, 12, 17, rot=(16,0,0))                 # waist, ribs, the great yoke of the shoulders
bx(r, 0, 12, 9.5, 14, 13, 4, 'glass', rot=(18,0,0)); bx(r, 0, 5, 7, 9, 8, 3, 'glass', rot=(8,0,0))                                  # breastplate of hardened blood
def back(s): bx(r, s*13, 23, 0, 10, 9, 13, 'glass', rot=(8,0,-s*18)); bx(r, s*15.5, 29, -2, 4, 11, 4, 'glass', rot=(-22,0,-s*30)); bx(r, s*9.5, 30, -5, 3.4, 9, 3.4, 'glass', rot=(-34,0,-s*12))
mirror(back)
for k in range(5): bx(r, 0, 26-6*k, -8.5-1.0*(k % 2), 5-.4*k, 8, 4, 'glass', rot=(-34,0,0))                                      # ridge
neck = bone('neck', r, 0, 26, 8); bx(neck, 0, 24, 11, 14, 9, 12, rot=(28,0,0)); bx(neck, 0, 31, 7, 10, 5, 11, 'glass', rot=(24,0,0))
head = bone('head', neck, 0, 30, 16)
bx(head, 0, 27, 20, 14, 9, 11); bx(head, 0, 28.4, 30, 10, 6, 13); bx(head, 0, 34, 28.5, 7, 2.2, 15, 'glass', rot=(5,0,0)); bx(head, 0, 29.6, 37, 7.4, 4, 3, 'glass')   # long flat muzzle under a plate, no eyes in front
def face(s):
    bx(head, s*6.2, 33, 23, 3, 2.6, 9, 'glass', rot=(8,s*12,0)); bx(head, s*7.1, 30.8, 24.4, .8, 1.5, 4.4, 'lamp', rot=(6,0,0))
    bx(head, s*7, 34, 15, 4, 4, 11, 'glass', rot=(-26,-s*18,0)); bx(head, s*9.4, 38.4, 5.4, 2.8, 2.8, 11, 'glass', rot=(-10,-s*26,0)); bx(head, s*10.8, 38.6, -3, 1.6, 1.6, 8, 'edge', rot=(14,-s*8,0))      # horns laid back
    for k in range(4): bx(head, s*4.6, 25.6-.5*(k % 2), 26+3.4*k, 1.4, 3.4+.7*(k == 3), 1.8, 'edge')
    for k in range(3): bx(head, s*(7.6+.4*k), 20+2*k, 20-3.4*k, 1.8, 12-1.5*k, 3, rot=(-12-6*k,0,-s*8))                               # hanging drips of a mane
mirror(face)
jaw = bone('jaw', head, 0, 27, 19); bx(jaw, 0, 22.6, 26, 10.6, 3.6, 17, rot=(6,0,0)); bx(jaw, 0, 25.8, 26, 7.4, .8, 14, 'maw', rot=(6,0,0))
for s in (-1, 1):
    for k in range(3): bx(jaw, s*4.2, 25, 26.5+3.2*k, 1.3, 3.2, 1.6, 'edge', rot=(6,0,0))
for x, l in ((-2.6,7),(1.2,10),(3.4,5)): bx(jaw, x, 22.6-l, 28+x, 1.4, l, 1.4)
# the arm lies along +y from its joint, the outside is +x
model('blood_upper'); r = bone('root', -1, 0, 0, 0); bx(r, 0, -3, 0, 9, 14, 10); bx(r, 0, 9, 0, 7, 13, 7.4); bx(r, 4, -2, 0, 3, 12, 8, 'glass', rot=(0,0,8)); bx(r, 4.6, 8, 0, 2, 6, 3, 'glass', rot=(0,0,-34))
model('blood_fore'); r = bone('root', -1, 0, 0, 0); bx(r, 0, -3, 0, 7.4, 8, 7.4); bx(r, 0, 4, 0, 9.4, 12, 9.4); bx(r, 0, 15, 0, 7, 10, 7.4); bx(r, 4.8, 3, 0, 2.4, 15, 7, 'glass', rot=(0,0,6)); bx(r, 6.4, -1, 0, 2, 9, 3, 'glass', rot=(0,0,40)); bx(r, 6.8, 8, 0, 1.8, 7, 2.6, 'glass', rot=(0,0,34))
# the hand: palm +z, three scythes and a thumb, each three pieces that hook towards +z
model('blood_hand'); r = bone('root', -1, 0, 0, 0); bx(r, 0, -2, 0, 11, 9, 5.4); bx(r, 0, 0, -3, 9, 6, 2, 'glass')
for k, (x, q) in enumerate(((-4.4,13),(0,0),(4.4,-13))):
    bx(r, x*1.05, 6, .2, 3.4, 7, 4, rot=(8,0,q), at=(x,6,0)); X = x+math.sin(math.radians(-q))*7
    bx(r, X, 11.6, 1.4, 2.8, 8, 3.4, 'glass', rot=(26,0,q)); bx(r, X*1.18, 17.6, 5.4, 2, 8, 2.6, 'edge', rot=(48,0,q)); bx(r, X*1.24, 21.6, 10.4, 1.1, 6, 1.5, 'edge', rot=(72,0,q))
bx(r, -6.4, 1, 2.4, 2.8, 7, 3, rot=(34,0,30)); bx(r, -8.4, 5, 6.4, 1.6, 6, 2, 'edge', rot=(56,0,30))
# ---------------------------------------------------------------- the scythe: a very long thin pole along +y with the hand at 0 and a small lance tip at the butt; one huge smooth slim crescent crosses its head, the point far out at +z. Pale band along the back, dark cracked belly
model('blood_reaper'); r = bone('root', -1, 0, 0, 0)
for k in range(5): bx(r, 0, -16+12*k, 0, 1.7, 12.6, 1.7, 'pole', rot=(0,45*(k % 2),0))
bx(r, 0, -18.6, 0, 2.6, 3, 2.6, 'back', rot=(0,45,0)); bx(r, 0, -23, 0, 3.0, 5, 1.0, 'cut'); bx(r, 0, -27, 0, 1.6, 5, .8, 'cut')
bx(r, 0, 41, 0, 3.4, 5.4, 3.4, 'back', rot=(0,45,0)); bx(r, 0, 46, 0, 1.4, 5, 1.4, 'cut', rot=(0,45,0))
def cres(q): a = math.radians(118-126*q); return 6+44*math.cos(a)*1.32, 1+44*math.sin(a), 11.5*math.sin(math.pi*min(1, .10+.90*q))**.8*(1 if q > .30 else .16+2.8*q)      # z, y, breadth
N = 15; P = [cres(k/N) for k in range(N+1)]
for (z0,y0,b0), (z1,y1,b1) in zip(P, P[1:]):
    L = math.hypot(z1-z0, y1-y0)+1.7; a = -math.degrees(math.atan2(y1-y0, z1-z0)); zm, ym, bm = (z0+z1)/2, (y0+y1)/2, max(.8, (b0+b1)/2); q = math.radians(-a)
    up = lambda d: (ym+math.cos(q)*d, zm-math.sin(q)*d)
    for mat, lo, hi, th in (('back', -.24, 0, 2.6), ('belly', -.74, -.22, 1.8), ('cut', -1, -.72, .8)):
        yy, zz = up(bm*(lo+hi)/2); bx(r, 0, yy-bm*(hi-lo)/2, zz, th, bm*(hi-lo), L, mat, rot=(a,0,0))
# ---------------------------------------------------------------- the needle that rises behind a foe: one tall slim flat blade of set blood, roots at its foot, no arms. The foe stands before it at -z
model('blood_spire'); r = bone('root', -1, 0, 0, 0)
bx(r, 0, -4, 0, 5.4, 44, 3.4, 'slab', rot=(1.5,0,0)); bx(r, 0, 38, 1.1, 3.6, 24, 2.4, 'slab', rot=(1.5,0,0)); bx(r, 0, 60, 1.7, 1.7, 13, 1.4, 'slab', rot=(1.5,0,0)); bx(r, 0, 71, 2, .8, 7, .7, 'cut', rot=(1.5,0,0))
for s in (-1, 1):       # two long narrow planes lean together, so its edges run straight up into the point
    bx(r, s*4.2, -4, .2, 3.8, 50, 2.4, 'slab', rot=(1.5,0,s*3.6), at=(s*4.2,-4,.2)); bx(r, s*1.75, 38, 1.3, 1.6, 26, 1.5, 'slab', rot=(1.5,0,s*2.8), at=(s*1.75,38,1.3))
    bx(r, s*6.2, -4, 0, 2.8, 17, 2.4, 'slab', rot=(0,0,s*13)); bx(r, s*8.6, -4, 1, 2.2, 9, 2, 'slab', rot=(0,0,s*36)); bx(r, s*2.6, -3, 3.0, 2.4, 11, 2.4, 'slab', rot=(20,0,s*8))
# ---------------------------------------------------------------- the herd: three small ones of the same family, on four legs. joints: root 0, head 1, jaw 2, legs fl fr bl br 3..6, tail 7
def hound(name, chest, low, head_w, muzzle, kind):
    model(name); r = bone('root', -1, 0, low, 0); cw, ch, cd = chest; y = low
    bx(r, 0, y-1, 6, cw, ch, cd, rot=(-6,0,0)); bx(r, 0, y+1, -7, cw*.68, ch*.70, 15); bx(r, 0, y-.5, -16, cw*.80, ch*.82, 9)
    for k in range(3): bx(r, 0, y+ch-2.2-1.1*k, 6-9*k, 4-.5*k, 7-1.2*k+(3 if kind == 2 else 0), 5, 'glass', rot=(-38,0,0))
    for s in (-1, 1): bx(r, s*cw*.52, y+ch*.36, 8, 3, ch*.62, cd*.72, 'glass', rot=(-6,0,-s*12))
    hd = bone('head', r, 0, y+ch*.6, 12); bx(hd, 0, y+ch*.22, 15, cw*.62, ch*.62, 9, rot=(-20,0,0)); hy = y+ch*.42
    bx(hd, 0, hy, 21, head_w, 6.4, 8); bx(hd, 0, hy+.6, 21+4+muzzle/2, head_w*.70, 4.4, muzzle); bx(hd, 0, hy+4.6, 22+muzzle/2, head_w*.55, 2, muzzle+6, 'glass', rot=(6,0,0))
    for s in (-1, 1):
        bx(hd, s*head_w*.5, hy+3, 23, .9, 1.4, 3.6, 'lamp', rot=(8,0,0)); bx(hd, s*head_w*.30, hy-1.6, 23+muzzle, 1.2, 3.6, 1.5, 'edge')
        if kind == 0: bx(hd, s*head_w*.42, hy+6, 14, 2, 2, 12, 'glass', rot=(-24,-s*20,0)); bx(hd, s*head_w*.80, hy+10.6, 5, 1.2, 1.2, 8, 'edge', rot=(-6,-s*6,0))
        if kind == 1: bx(hd, s*head_w*.62, hy-1, 24, 2.6, 2.6, 10, 'glass', rot=(14,s*30,0)); bx(hd, s*head_w*1.02, hy+.4, 31, 1.6, 1.6, 8, 'edge', rot=(-38,-s*14,0))
        if kind == 2: bx(hd, s*head_w*.55, hy+5, 17, 1.4, 8, 5, 'glass', rot=(-30,0,-s*34))
    jw = bone('jaw', hd, 0, hy+.6, 19); bx(jw, 0, hy-2.6, 21+3+muzzle/2, head_w*.62, 2.8, muzzle+2, rot=(6,0,0)); bx(jw, 0, hy+.1, 23+3+muzzle*.7, head_w*.40, 1.8, 1.4, 'edge')
    for n, s, z in (('fl',-1,8), ('fr',1,8), ('bl',-1,-16), ('br',1,-16)):
        w = 5 if kind == 1 and z > 0 else 3.8; b = bone(n, r, s*cw*.42, y+3, z); x = s*(cw*.44+(3 if kind == 2 else 0)); bx(b, x, y*.42, z, w, y*.58+4, w+.8, rot=(0,0,s*(16 if kind == 2 else 4))); bx(b, x+s*(1.6 if kind == 2 else .4), .8, z+(1.5 if z > 0 else -1), w*.72, y*.5+1, w*.8, 'glass', rot=(-8 if z > 0 else 12,0,0)); bx(b, x+s*(1.6 if kind == 2 else .4), 0, z+2.6, w*1.1, 1.8, 5, 'edge')
    tl = bone('tail', r, 0, y+ch*.6, -19); n = 4 if kind == 2 else 2
    for k in range(n): bx(tl, 0, y+ch*.42-1.1*k, -23-7*k, 3.6-.8*k if n < 4 else 4-.8*k, 3.6-.7*k, 9, rot=(-8,0,0))
hound('blood_hound0', (9.5,11,14), 12, 7.5, 11, 0); hound('blood_hound1', (15,14,15), 9, 9, 7, 1); hound('blood_hound2', (11,8,15), 6.5, 8.5, 13, 2)
finish(sys.argv[1], 'magic_kit_draft', 512)
# ---------------------------------------------------------------- pictures. across = how far the surface is turned sideways, down = how high the mirrored ray looks
from PIL import Image
c = lambda s: np.array([int(s[i:i+2],16) for i in (0,2,4)], float)
def liquid(u, e):
    """thick blood: almost black in the depth, a hard torn window of sky, a second small one, warm light from the ground underneath, scarlet where the edge is thin"""
    w = .09*np.sin(u*6.3+.8)+.05*np.sin(u*15+2); o = np.zeros(e.shape+(3,)); o[:] = c('4A0813')
    o[e+w > .10] = c('6A0C1A'); o[e+w > .34] = c('8E1422'); o[(e+w > .50) & (np.abs(u+.05) < .74)] = c('B82432'); o[(e+w > .60) & (e+w < .86) & (np.abs(u+.12+.2*e) < .50)] = c('EE7A70'); o[(e+w*1.3 > .66) & (e+w*1.3 < .80) & (np.abs(u+.14+.2*e) < .36)] = c('FFEDE4')
    o[(e > .16) & (e < .25) & (np.abs(u-.45-w) < .18)] = c('E86A64')
    o[np.abs(e+w) < .09] = c('1C030A'); o[e+w < -.14] = c('34060F'); o[e+w < -.42] = c('580A16'); o[e+w*1.4 < -.70] = c('8A1220'); o[np.abs(u) > .83] = c('A01624'); o[np.abs(u) > .91] = c('E0303A'); return o
def hard(u, e):
    """the same set hard: flat planes that jump from one tone to the next"""
    A, B = (u*3.1+e*1.7)*.95, (e*2.7-u*1.1)*.9; k = np.floor(A); j = np.floor(B); q = (np.abs(np.sin(k*12.9+j*78.2))*43.7) % 1; t = np.clip(1.2+q*2.6+(e > .2)*1.0, 0, 5).astype(int); o = GLASS[t].copy(); o[A % 1 < .045] = GLASS[5]; o[B % 1 < .03] = GLASS[4]; o[(e > .52) & (e < .70) & (np.abs(u+.2) < .20)] = GLASS[6]; o[(e > .58) & (e < .63) & (np.abs(u+.2) < .07)] = GLASS[7]; o[np.abs(u) > .92] = c('8E2230'); return o
f = sys.argv[1]+'/magic_kit_draft.png'; im = Image.open(f).convert('RGBA'); print('models end', im.getbbox()); assert im.crop((0, 131, 512, 512)).getbbox() is None, im.getbbox()
def put(a, x, y): im.paste(Image.fromarray(np.clip(a, 0, 255).astype(np.uint8)), (x, y))
n = 128; y, x = np.mgrid[0:n, 0:n]; u, e = (x+.5)/n*2-1, 1-(y+.5)/n*2
for at, fn in ((0, liquid), (176, hard)): a = np.full((n, n, 4), 255.); a[..., :3] = fn(u, e); put(a, at, 384)
n = 32; y, x = np.mgrid[0:n, 0:n]; u, v = (x+.5)/n*2-1, 1-(y+.5)/n*2; r2 = u*u+v*v; a = np.zeros((n, n, 4)); a[..., :3] = c('5E0A16'); a[v > .25-.3*u*u, :3] = c('8E1422'); a[(v < -.35), :3] = c('360610'); a[(v < -.62), :3] = c('8A1220'); a[r2 > .62, :3] = c('A81826'); a[r2 > .80, :3] = c('1C030A'); a[(u+.34)**2+(v-.40)**2 < .05, :3] = c('FFEDE4'); a[(u+.05)**2+(v-.52)**2 < .010, :3] = c('F08A7E'); a[..., 3] = np.where(r2 <= 1, 255, 0); put(a, 136, 384)
# the thin sheet, light falls through it: scarlet, thick dark veins that run along it, small windows, one end torn into fingers (row 0 = the torn end)
g = np.random.default_rng(5); y, x = np.mgrid[0:64, 0:64]; T = lambda k: x*math.tau/64*k; wv = 2.2*np.sin(T(1)+y*.10)+1.2*np.sin(T(3)+y*.17); a = np.full((64, 64, 4), 255.); s = y/63
a[..., :3] = c('D41E2C'); a[(y+wv) % 13 < 5, :3] = c('B41624'); a[(y+wv*1.6+4) % 13 < 1.4, :3] = c('FF6A58'); a[(y+wv+7) % 21 < 2.4, :3] = c('6A0C1A'); a[s > .84+.03*np.sin(T(4)), :3] = c('8E1422'); a[s > .93, :3] = c('3A0610')
reach = 9+7*np.sin(T(2)+.7)*np.sin(T(5))+4*np.sin(T(9)); a[y < reach, 3] = 0; a[(y >= reach) & (y < reach+2), :3] = c('7E101E')
for k in range(7): i, j = g.integers(4, 60), g.integers(16, 44); d = np.hypot((x-i)/3.2, (y-j)/1.7); a[d < 1, 3] = 0; a[(d >= 1) & (d < 1.7), :3] = c('FF6A58')
put(a, 312, 384)
# a plane of broken glass for the spikes, foot = row 63
y, x = np.mgrid[0:64, 0:32]; k = x*.9+y*.42; a = np.full((64, 32, 4), 255.); a[..., :3] = GLASS[np.clip(2+((np.floor(k/7)*.618) % 1)*2.6+(1-y/63)*1.4, 0, 5).astype(int)]; a[k % 7 < .9, :3] = GLASS[6]; a[y > 58, :3] = GLASS[1]; put(a, 380, 384)
# ---------------------------------------------------------------- her language: veins that branch, motes, flat torn splashes
VEIN = [c(h) for h in ('1C030A', '5A0C18', '98162A', 'D42636', 'FF5A58', 'FFB0A6', 'FFF2EC')]
def web(w, h, seeds, salt):
    """a net of fine veins that repeats sideways: distance between the nearest and the second nearest of scattered points, bent; returns how near a vein is and a thickness field"""
    g = np.random.default_rng(salt); y, x = np.mgrid[0:h, 0:w].astype(float); X = x+3.0*np.sin(y*.19+x*math.tau*5/w)+1.6*np.sin(y*.43+x*math.tau*11/w); Y = y+2.6*np.sin(x*math.tau*7/w+y*.13)+1.3*np.sin(x*math.tau*17/w)
    p = np.stack([g.random(seeds)*w, g.random(seeds)*(h+30)-15], 1); D = np.sort(np.stack([np.hypot((np.abs(X-a) % w+w/2) % w-w/2, (Y-b)*.8) for a, b in p]), 0); return D[1]-D[0]
def threads(w, h, stems, salt, wide=2.2):
    """trees of veins that grow from the lowest row upwards and fork; 0 none, else height of the core 0..1"""
    g = np.random.default_rng(salt); o = np.zeros((h, w)); yy, xx = np.mgrid[0:h, 0:w]
    def grow(x, y, a, r, left):
        while left > 0 and y > -2 and r > .32:
            d = np.hypot((np.abs(xx-x) % w+w/2) % w-w/2, yy-y); o[:] = np.maximum(o, np.clip(1.25-d/(r+.35), 0, 1)); x += math.sin(a); y -= math.cos(a); a += g.normal(0, .17)-a*.035; r *= .988; left -= 1
            if g.random() < .055 and r > .6: s = 1 if g.random() < .5 else -1; grow(x, y, a+s*(.5+.5*g.random()), r*.72, left*.7); a -= s*.22
    for i in range(stems): grow((i+.3+.4*g.random())*w/stems, h+1, g.normal(0, .3), wide*(.6+.6*g.random()), h*(.45+.75*g.random()))
    return o
# the skin of the dome 256 x 128, round the way, row 127 = the ground: thin crimson light, a dense web in it, bright threads that climb like lightning
W1, H1 = 256, 128; d = web(W1, H1, 230, 3); d2 = web(W1, H1, 60, 8); th = threads(W1, H1, 6, 21, 1.6); a = np.zeros((H1, W1, 4)); a[..., :3] = c('B01226')
a[d < .75] = (*c('A01024'), 255); a[d2 < 1.9] = (*c('6A0818'), 255); a[d2 < .8] = (*c('F03A46'), 255); q = th > .30; a[q] = (*c('F03A46'), 255); a[th > .62, :3] = c('FFA8A4'); a[th > .88, :3] = c('FFF2EC'); put(a, 0, 256)
# roots that run out over the ground 192 x 48, row 47 = where they leave the pool
th = threads(192, 48, 26, 5, 1.9); a = np.zeros((48, 192, 4)); q = th > .05; a[q] = (*c('2C060E'), 255); q = th > .36; a[q, :3] = c('8E1422'); q = th > .62; a[q, :3] = c('D42636'); q = th > .90; a[q, :3] = c('FF6A60'); put(a, 260, 256)
# a disc of web for behind the one who is held 124 x 124, torn at its edge
n = 124; yy, xx = np.mgrid[0:n, 0:n]; r2 = np.hypot(xx-61.5, yy-61.5)/61.5; an = np.arctan2(yy-61.5, xx-61.5); d = web(n, n, 110, 11); d2 = web(n, n, 26, 12); lim = .74+.16*np.sin(an*5+1)*np.sin(an*3)+.09*np.sin(an*13); a = np.zeros((n, n, 4))
q = (d < .9) & (r2 < lim); a[q] = (*c('5A0A18'), 255); q = (d2 < 2.0) & (r2 < lim+.14); a[q] = (*c('2C060E'), 255); q = (d2 < .9) & (r2 < lim+.12); a[q] = (*c('D42636'), 255); put(a, 0, 131)
# two strands across 8, along 32: a wet vein with a lit side, and a thread of light
g = np.random.default_rng(9)
for at, cols in ((260, ((28,3,10,255), (90,12,24,255), (152,22,42,255), (226,48,60,255), (255,148,136,255), (178,24,42,255), (90,12,24,255), (28,3,10,255))), (272, ((226,30,52,0), (240,50,66,255), (255,110,110,255), (255,244,238,255), (255,244,238,255), (255,110,110,255), (240,50,66,255), (226,30,52,0)))):
    a = np.array([cols]*32, float); [a.__setitem__((slice(i, i+int(g.integers(2, 5))), 4), a[0, 3].copy()) for i in range(0, 32, 7)]; put(a, at, 312)
# a mote 16 x 16: soft in three steps
n = 16; yy, xx = np.mgrid[0:n, 0:n]; r2 = np.hypot(xx-7.5, yy-7.5); a = np.zeros((n, n, 4)); a[..., :3] = c('F0283C'); a[r2 < 7.8, 3] = 70; a[r2 < 6, 3] = 150; q = r2 < 4.4; a[q] = (*c('FF4C58'), 235); q = r2 < 2.4; a[q] = (*c('FFB4AE'), 255); put(a, 284, 312)
# a star that holds on 24 x 24: seven little roots from one knot
n = 24; a = np.zeros((n, n, 4)); yy, xx = np.mgrid[0:n, 0:n]; g = np.random.default_rng(4); o = np.zeros((n, n))
for i in range(7):
    b = math.tau*i/7+g.normal(0, .15); X = Y = 11.5; l = 8+4*g.random()
    for k in range(int(l*2)): o = np.maximum(o, np.clip(1.3-np.hypot(xx-X, yy-Y)/(2.3*(1-k/(l*2))+.5), 0, 1)); X += .5*math.cos(b); Y += .5*math.sin(b); b += g.normal(0, .16)
q = o > .05; a[q] = (*c('2C060E'), 255); q = o > .45; a[q, :3] = c('A81826'); q = o > .8; a[q, :3] = c('F0424C'); a[np.hypot(xx-11, yy-11) < 1.6, :3] = c('FFD0C6'); put(a, 304, 312)
# four flat torn splashes 32 x 32: white, coloured when drawn
for i in range(4):
    n = 32; yy, xx = np.mgrid[0:n, 0:n]; g = np.random.default_rng(30+i); o = np.zeros((n, n)); b = .6*i
    for k in range(5): X, Y = 16+g.normal(0, 5), 16+g.normal(0, 4); o = np.maximum(o, 1.25-np.hypot((xx-X)*(.7+.5*g.random()), (yy-Y)*(.7+.7*g.random()))/(2.5+3.4*g.random()))
    for k in range(5):
        t0 = g.random()*math.tau; X, Y = 16+3*math.cos(t0), 16+3*math.sin(t0); L = 9+5*g.random()
        for z in range(int(L)): o = np.maximum(o, 1.25-np.hypot(xx-X, yy-Y)/(1.0+1.4*(1-z/L)+(1.1 if z > L-3 else 0))); X += math.cos(t0); Y += math.sin(t0)*.8; t0 += g.normal(0, .12)
    e = np.minimum.reduce([xx, yy, n-1-xx, n-1-yy]); a = np.full((n, n, 4), 255.); a[..., 3] = np.where((o > .25) & (e > 0), 255, 0); put(a, 332+34*i, 312)
im.paste(Image.open('/tmp/claude-0/s/965077976365/scratchpad/magic/work/hq_blood/tex/skin_steve.png').convert('RGBA'), (448, 448)); im.paste((255,)*4, (440, 448, 447, 455)); im.save(f)
bg = Image.new('RGBA', im.size, (120, 140, 180, 255)); bg.alpha_composite(im); bg.resize((1024, 1024), 0).save('/tmp/claude-0/s/965077976365/scratchpad/magic/work/hq_blood/tmp/sheet_look.png')
