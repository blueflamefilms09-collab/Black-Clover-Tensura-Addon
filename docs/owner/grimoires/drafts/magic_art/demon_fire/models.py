"""Demon Fire Magic: charred devil's things (throne, gate, claw), blocky, built, lit and baked in Blender through spell_lib; then the pictures of the black fire.
Run: python -W ignore models.py out     Front +z, up +y, one unit = one pixel = 1/16 block."""
import sys, math; sys.path[:0] = ['/home/user/Black-Clover-Tensura-Addon/tools/blender', '/tmp/claude-0/s/965077976365/scratchpad/magic/work/lib']
import spell_lib
from spell_lib import *
import pic; from pic import c, licks, fbm, rgba, pick, tile2, equal
spell_lib.K = 1
R['char'] = np.stack([c(h) for h in '07040C 0E0816 180E24 261636 38224C 523468'.split()]); R['horn'] = np.stack([c(h) for h in '0A0612 1A0E28 32204A 54386E 846098 C0A0CC'.split()]); R['heat'] = np.stack([c(h) for h in '3C0C6C 7A1EC0 C24AF0 FF9CF6 FFF0FF'.split()]); R['eye'] = np.stack([c(h) for h in 'E860FF FFC8FF FFFFFF'.split()])
def skin(f, light):
    """char: burnt stone in big pixels, broken by cracks that still glow. horn: rings, pale towards the point. heat: what glows"""
    h, w = light.shape; g = seed(f['id']); y, x = np.mgrid[0:h, 0:w]; m, side = f['mat'], f['side']; n1, n2 = noise(g, h, w, 4), noise(g, h, w, 6); s = 1-(y+.5)/h
    if m == 'eye': return R[m][np.minimum(2, (n1*3).astype(int))].copy()
    if m == 'heat': return R[m][np.clip((n1*.5+.5*s+.1)*5, 0, 4).astype(int)].copy()
    if m == 'horn': v = .22+.45*s+(n1-.5)*.12; v = np.where((y % 5) == 0, v+.18, v); v = np.where((y % 5) == 4, v-.12, v)
    else: v = .34+(n1-.5)*.30+.10*s; v = np.where(y < 1, .84, v) if side not in ('top', 'bottom') else v; v = np.where(x == 0, v+.16, v)
    v = np.clip(v+(light-.55)*.55, 0, .999); o = R[m][(v*len(R[m])).astype(int)].copy()
    if m == 'char' and min(h, w) > 3: d = np.abs(n2-.5); o[d < .07] = c('4A1284'); o[d < .035] = c('B044E8'); o[(d < .02) & (n1 > .5)] = c('FFC4FF')
    return o
spell_lib.paint = skin
def bx(b, x, y, z, w, h, d, mat='char', rot=(0,0,0), at=None): box(b, x, y, z, w, h, d, mat, rot=rot, at=at)
def horn(b, x, y, z, s, l, w, lean, curl, n=5, back=0):
    """a horn of n pieces, rooted at x y z, that leans outward (s = side) and curls"""
    p = V((x, y, z)); a = lean
    for k in range(n):
        q = l/n; W = w*(1-.80*k/(n-1)); box(b, p.x, p.y-.3, p.z, W, q+.9, W, 'horn', rot=(-back*k, 0, -s*a), at=tuple(p)); p = p+Euler((math.radians(-back*k), 0, math.radians(-s*a))).to_matrix() @ V((0, q, 0)); a += curl
# ---------------------------------------------------------------- the claw of the devil: wrist at 0, fingers along +y, palm +z. joints: 1-3 fingers, 4 thumb
model('demon_fire_claw'); r = bone('root', -1, 0, 0, 0)
bx(r, 0, -16, 0, 8, 12, 7); bx(r, 0, -6, 0, 10, 7, 8); bx(r, 0, 0, 0, 13, 10, 6); bx(r, 0, 2, -3.4, 10, 7, 2, 'horn')
for s in (-1, 1): horn(r, s*4, -8, -2, s, 10, 3, 60, -14, 4)
for k, (x, q) in enumerate(((-5,12),(0,0),(5,-12))):
    f = bone(f'f{k}', r, x, 9, 0); bx(f, x, 8.4, 0, 3.6, 8, 4, rot=(0,0,q), at=(x,9,0)); X = x-math.sin(math.radians(q))*7.4; g = bone(f'g{k}', f, X, 16, 0); bx(g, X, 15.4, .4, 3, 7, 3.4, rot=(18,0,q), at=(X,16,0)); bx(g, X*1.15, 21, 2.8, 2.4, 9, 2.6, 'horn', rot=(40,0,q)); bx(g, X*1.24, 27, 7.6, 1.2, 6, 1.4, 'heat', rot=(58,0,q))
t = bone('thumb', r, -6, 1, 1); bx(t, -8, 0, 2, 3.4, 8, 3.6, rot=(16,0,42), at=(-6,1,1)); bx(t, -13, 5, 4.6, 2.4, 8, 2.4, 'horn', rot=(34,0,24))
# ---------------------------------------------------------------- the gate: two leaning piers of burnt stone, a lintel that is the brow of a devil. Opening 32 wide, 44 high, front +z
model('demon_fire_gate'); r = bone('root', -1, 0, 0, 0)
for s in (-1, 1):
    bx(r, s*24, -4, 0, 18, 12, 18); bx(r, s*23, 8, 0, 13, 16, 13, rot=(0,0,s*3)); bx(r, s*22, 23, 0, 11, 16, 11, rot=(0,0,s*4)); bx(r, s*20.5, 38, 0, 12, 11, 13, rot=(0,0,s*6)); bx(r, s*23, 10, 7, 5, 26, 2.4, 'horn', rot=(0,0,s*3))
    horn(r, s*30, 6, 0, s, 24, 6, 50, -16, 5); horn(r, s*28, 26, 0, s, 16, 4.6, 48, -16, 4); horn(r, s*17, 58, -1, s, 40, 9, 58, -20, 7, 2)
    bx(r, s*8, 55, 8.4, 8, 3, 2, 'eye', rot=(0,0,s*16)); bx(r, s*8.4, 58, 8, 11, 4, 5, 'horn', rot=(0,0,s*16))
    for k in range(3): bx(r, s*(3.2+5*k), 40-1.6*(k % 2)-k, 6, 2.6, 8+1.6*(k % 2)+k, 3, 'horn')
bx(r, 0, 46, 0, 42, 9, 14); bx(r, 0, 54, 0, 32, 11, 15); bx(r, 0, 64, -1, 20, 7, 12); bx(r, 0, 49, 7.4, 6, 6, 4, 'horn'); bx(r, 0, 70, -1, 6, 12, 6, 'horn', rot=(-8,0,0))
# ---------------------------------------------------------------- the throne: seat at 16, back with three tall horns, arms that end in claws, on two steps. Front +z
model('demon_fire_throne'); r = bone('root', -1, 0, 0, 0)
bx(r, 0, -2, 0, 56, 6, 48); bx(r, 0, 4, -2, 44, 6, 36); bx(r, 0, 9, -4, 30, 8, 24); bx(r, 0, 17, -4, 26, 2, 22, 'horn')
bx(r, 0, 17, -15, 28, 34, 6, rot=(-5,0,0)); bx(r, 0, 50, -18, 20, 10, 6, rot=(-5,0,0)); bx(r, 0, 24, -11.6, 14, 24, 1.6, 'heat', rot=(-5,0,0)); bx(r, 0, 23, -11.2, 3, 27, 2.4, rot=(-5,0,0))
bx(r, 0, 58, -19, 8, 22, 5, 'horn', rot=(-7,0,0)); bx(r, 0, 79, -21.6, 4, 14, 3, 'horn', rot=(-7,0,0)); bx(r, 0, 51, -14, 9, 8, 4, 'horn'); 
for s in (-1, 1):
    bx(r, s*16, 9, -3, 7, 18, 24); bx(r, s*16, 26, -1, 9, 4, 28, 'horn')
    for k in range(3): bx(r, s*(13.4+2.6*k), 21, 13.4, 2, 7, 2.4, 'horn', rot=(-24,0,0))
    horn(r, s*13, 48, -17, s, 40, 8, 38, -13, 7, 1); horn(r, s*15, 34, -16, s, 30, 6.4, 66, -16, 6, 1); horn(r, s*22, 6, -8, s, 26, 7, 54, -16, 5); horn(r, s*26, 2, 12, s, 18, 5, 54, -18, 4)
    bx(r, s*2.8, 54.4, -11.8, 3, 1.6, 1, 'eye', rot=(0,0,s*18))
finish(sys.argv[1], 'magic_kit_draft', 512)
# ---------------------------------------------------------------- pictures (rows from 320 down)
from PIL import Image
f = sys.argv[1]+'/magic_kit_draft.png'; im = Image.open(f).convert('RGBA'); print('models end', im.getbbox()); assert im.crop((0, 250, 512, 512)).getbbox() is None, im.getbbox()
def put(a, x, y): im.paste(Image.fromarray(np.clip(a, 0, 255).astype(np.uint8)), (x, y))
W = np.array([255., 255, 255])
H = licks(64, 60, 3, (9, 26), .35); put(tile2(rgba(W, .6+.4*H)), 0, 384)                                              # the glow: white, coloured when drawn
S = fbm(64, 9, 4); y, x = np.mgrid[0:64, 0:64]; hair = np.zeros((64, 64)); g = np.random.default_rng(4)          # the black over it: ink with dry brush hairs that run upwards
for i in range(26):
    X, Y, L, a = g.random()*64, g.random()*64, 10+26*g.random(), g.random()*6
    for k in range(int(L)): hair[int(Y-k) % 64, int(X+2.2*math.sin(a+k*.16)) % 64] = 1-.6*abs(2*k/L-1)
col = pick('050208 07030C 0A0512 0F0719 160A24', S); col[hair > .3] = c('34135A'); col[hair > .75] = c('6A2AA8'); put(tile2(rgba(col, H)), 128, 384)
# the burnt ground 96 x 96: soot torn at its edge, cracks that glow
n = 96; y, x = np.mgrid[0:n, 0:n]; r2 = np.hypot(x-47.5, y-47.5)/47.5; N = fbm(n, 5, 4); N2 = fbm(n, 12, 3, 3); an = np.arctan2(y-47.5, x-47.5); ray = fbm(96, 6, 4)[((an+math.pi)*96/6.284).astype(int) % 96, 40]; hi = np.clip((.62+.62*ray-r2)*2.2+.9*(N-.5), 0, 1)*(r2 < .985); col = pick('08050C 0C0812 140D1C 1C1426', fbm(n, 7, 8)); d = np.abs(N2-.5)*(.7+.9*r2); col[d < .050] = c('3E1070'); col[d < .026] = c('9A34DC'); col[(d < .013) & (r2 < .6)] = c('FFC0FF'); put(rgba(col, hi), 256, 384)
# the thin black sheet for the great surfaces that must be closed: wool of smoke 64, two times
N = fbm(64, 21, 4); put(tile2(rgba(pick('07040B 0B0711 120B1A 1B1126 271836', N), .25+.75*fbm(64, 33, 4))), 352, 384)
# one lick 32 x 48, an ember 8 x 8, a scrap of ash 12 x 12, plain white
n, h = 32, 48; y, x = np.mgrid[0:h, 0:n]; a = np.zeros((h, n))                                                    # one flame: three forked tongues out of one foot that is cut off by the ground
for X0, W0_, L, sway, ph in ((15, 8.5, 1.0, 5.5, 0), (7.5, 5.6, .58, -4.5, 1), (24, 5.2, .72, 4.2, 2.4), (18, 4, .86, -6.5, 3)):
    q = (1-(y+.5)/h)/L; bend = sway*q**1.5+1.3*np.sin(q*6+ph)*q; half = W0_*np.clip(1-q, 0, 1)**.75*(1+.35*np.sin(q*7+ph)*q); d = np.abs(x-X0-bend)/np.maximum(half, .01); a = np.maximum(a, np.where((d < 1) & (half > .45), np.clip(.45+.55*(1-d), 0, 1), 0))
put(rgba(W, a), 256, 336); inner = (a > .60); col = np.zeros((h, n, 3)); col[:] = c('08040E'); N = fbm(48, 8, 5)[:, :32]; col[N > .80] = c('3A1664'); put(rgba(col, np.where(inner, 1, 0)), 292, 336)
# the devil's brand 128 x 128: a ring torn open in three places, a horned mark in it, all of it drawn by a hot iron
n = 128; y, x = np.mgrid[0:n, 0:n]; X = (x-63.5)/63.5; Y = (y-63.5)/63.5; r = np.hypot(X, Y); an = np.arctan2(Y, X); wob = .018*np.sin(an*5)+.012*np.sin(an*11+1); D = np.full((n, n), 9.)
D = np.minimum(D, np.where(np.abs(np.sin(an*1.5+.4)) > .16, np.abs(r-.88-wob)-.045*np.abs(np.sin(an*1.5+.4))**.4, 9)); D = np.minimum(D, np.where(np.abs(np.sin(an*2.5)) > .30, np.abs(r-.70+wob)-.018, 9))
def seg(p, w0, w1):
    global D
    for (ax, ay), (bx_, by), f0, f1 in zip(p[:-1], p[1:], np.linspace(0, 1, len(p))[:-1], np.linspace(0, 1, len(p))[1:]):
        k = np.clip(((X-ax)*(bx_-ax)+(Y-ay)*(by-ay))/((bx_-ax)**2+(by-ay)**2), 0, 1); D = np.minimum(D, np.hypot(X-ax-k*(bx_-ax), Y-ay-k*(by-ay))-(w0+(w1-w0)*(f0+(f1-f0)*k)))
for s in (-1, 1): seg([(s*.06, .10), (s*.24, .02), (s*.40, -.16), (s*.44, -.38), (s*.34, -.62)], .085, .012); seg([(s*.10, .16), (s*.30, .24), (s*.50, .14)], .05, .01); seg([(s*.13, -.12), (s*.20, -.20)], .035, .015)
seg([(0, .02), (0, .30), (.03, .62)], .075, .012)
for k in range(9): A = .35+k*TAU/9 if 'TAU' in globals() else .35+k*2*math.pi/9; seg([(.88*math.cos(A), .88*math.sin(A)), (.99*math.cos(A+.10), .99*math.sin(A+.10))], .035, .008)
N = fbm(128, 14, 9); D2 = D+.030*(N-.5); a = np.clip(1-.55*np.clip((D2+.05)/.05, 0, 1), 0, 1)*(D2 < .012); col = np.zeros((n, n, 3)); col[:] = c('14081E'); col[D2 < .006] = c('6A20B0'); col[D2 < -.006] = c('B84CFF'); col[D2 < -.018] = c('FF9CFF'); col[D2 < -.036] = c('FFF0FF'); put(rgba(col, a*(.75+.25*N)), 0, 256)
n = 8; y, x = np.mgrid[0:n, 0:n]; d = np.abs(x-3.5)+np.abs(y-3.5); a = np.zeros((n, n, 4)); a[d < 4.1] = (*c('8A2AD0'), 255); a[d < 3.1] = (*c('F070F0'), 255); a[d < 1.6] = (*c('FFF4FF'), 255); put(a, 330, 336)
for i in range(3): N = fbm(12, 40+i, 3, 2); y, x = np.mgrid[0:12, 0:12]; a = np.zeros((12, 12, 4)); q = N-.5*np.hypot(x-5.5, y-5.5)/6 > .10; a[q] = (*c('0C0712'), 255); q2 = q & ~(np.roll(q, 1, 0) & np.roll(q, -1, 0) & np.roll(q, 1, 1) & np.roll(q, -1, 1)); a[q2] = (*c('B044E8'), 255); put(a, 342+14*i, 336)
im.paste((255,)*4, (384, 336, 392, 344)); im.save(f)
bg = Image.new('RGBA', im.size, (120, 140, 180, 255)); bg.alpha_composite(im); bg.resize((1024, 1024), 0).save('tmp/sheet_look.png')
