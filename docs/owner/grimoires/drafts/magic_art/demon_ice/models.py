"""Demon Ice Magic: the frozen one of the pit, the comet, one link of the chain, blocky, built, lit and baked in Blender through spell_lib; then the pictures of the black ice.
Run: python -W ignore models.py out     Front +z, up +y, one unit = one pixel = 1/16 block."""
import sys, math; sys.path[:0] = ['/home/user/Black-Clover-Tensura-Addon/tools/blender', '/tmp/claude-0/s/965077976365/scratchpad/magic/work/lib']
import spell_lib
from spell_lib import *
import pic; from pic import c, licks, fbm, rgba, pick, tile2, equal
spell_lib.K = 1
RAMP = '04070F 081022 0D1B36 152C52 214674 3A72A4 7CB8DC C8ECFC F4FCFF'
R['ice'] = np.stack([c(h) for h in RAMP.split()]); R['rime'] = np.stack([c(h) for h in '4E86B4 86BCDC B8E0F4 DCF4FF FFFFFF'.split()]); R['eye'] = np.stack([c(h) for h in '5CD8FF B8F4FF FFFFFF'.split()])
def skin(f, light):
    """ice: black and clear inside, facets, white where an edge catches the light, cracks. rime: the white crust"""
    h, w = light.shape; g = seed(f['id']); y, x = np.mgrid[0:h, 0:w]; m, side = f['mat'], f['side']; n1, n2 = noise(g, h, w, 5), noise(g, h, w, 7); s = 1-(y+.5)/h
    if m == 'eye': return R[m][np.minimum(2, (n1*3).astype(int))].copy()
    if m == 'rime': return R[m][np.clip(((n1-.5)*.6+.35+light*.6)*5, 0, 4).astype(int)].copy()
    v = .24+.16*s+.20*(((x*.7+y+g.integers(0, 40))//max(3, (h+w)//5)) % 2)+(n1-.5)*.12+(light-.5)*.35; o = R['ice'][(np.clip(v, 0, .74)*9).astype(int)].copy(); edge = (y < 1) | (x < 1)
    if side not in ('bottom',): o[edge & (n2 > .22)] = c('C8ECFC'); o[(y == 1) & (n2 > .62)] = c('7CB8DC'); o[(x == w-1) & (n2 > .5)] = c('3A72A4')
    if min(h, w) > 4: d = np.abs(n2-.5); o[(d < .022) & ~edge] = c('7CB8DC'); o[(d < .008) & ~edge] = c('F4FCFF')
    return o
spell_lib.paint = skin
def bx(b, x, y, z, w, h, d, mat='ice', rot=(0,0,0), at=None): box(b, x, y, z, w, h, d, mat, rot=rot, at=at)
def horn(b, x, y, z, s, l, w, lean, curl, n=5, back=0, mat='ice'):
    p = V((x, y, z)); a = lean
    for k in range(n):
        q = l/n; W = w*(1-.82*k/(n-1)); box(b, p.x, p.y-.3, p.z, W, q+.9, W, mat, rot=(-back*k, 0, -s*a), at=tuple(p)); p = p+Euler((math.radians(-back*k), 0, math.radians(-s*a))).to_matrix() @ V((0, q, 0)); a += curl
# ---------------------------------------------------------------- the frozen one: a horned giant, stuck in the ice up to the chest, two wings of ice; joints 1 head, 2/3 arms, 4/5 wings
model('demon_ice_giant'); r = bone('root', -1, 0, 0, 0)
bx(r, 0, -6, 0, 40, 24, 20); bx(r, 0, 16, -1, 48, 12, 22); bx(r, 0, 27, -2, 16, 6, 12); bx(r, 0, 8, 10.4, 26, 12, 2, 'ice', rot=(-6,0,0)); bx(r, 0, 2, 10.6, 6, 22, 2.6, 'rime')
for s in (-1, 1):
    for k in range(4): horn(r, s*(11+6*k), 27-k*1.5, -4, s, 13-2*k, 5, 12+9*k, 5, 3)
    for k in range(3): bx(r, s*8.4, 3+6*k, 10.8, 10, 2, 1.6, 'rime', rot=(0,0,s*14))
h = bone('head', 0, 0, 32, 1); bx(h, 0, 32, 1, 18, 16, 17); bx(h, 0, 29.5, 3.4, 13, 5, 13); bx(h, 0, 43, 9.8, 19, 3, 2.4, 'rime', rot=(8,0,0)); bx(h, 0, 48, 0, 12, 4, 11)
for s in (-1, 1):
    bx(h, s*4.6, 39.6, 9.4, 4.6, 1.8, 1, 'eye', rot=(0,0,s*16)); horn(h, s*8, 44, 0, s, 34, 7, 62, -17, 7); horn(h, s*6, 47, -4, s, 16, 4.6, 24, -8, 4); bx(h, s*8.2, 34, 7, 2.6, 7, 5, 'rime')
    for k in range(3): bx(h, s*(1.6+2.4*k), 28.4-.9*k, 9.2, 1.4, 3.6+k, 1.2, 'rime')
for s in (-1, 1):
    a = bone('arm', 0, s*25, 23, 0); bx(a, s*29, 12, 0, 12, 16, 13); bx(a, s*31, -4, 5, 10, 18, 11, rot=(-24,0,s*4)); bx(a, s*32, -9, 14, 14, 8, 14); horn(a, s*31, 26, -2, s, 15, 6, 26, 8, 4)
    for k in range(4): horn(a, s*(27.5+3.2*k), -6, 20, s, 11, 3.4, 8-3*k, 0, 3, -34)
for s in (-1, 1):
    w = bone('wing', 0, s*12, 22, -11); horn(w, s*12, 20, -11, s, 58, 8, 34, 7, 7)
    for k in range(6): q = .30+.13*k; X = 12+q*46*.80; Y = 20+q*46*(.80-.28*q); bx(w, s*X, Y-(30-3.4*k), -11.5, 7-.5*k, 34-3.2*k, 2.2, 'ice', rot=(0,0,s*(10+7*k)), at=(s*X, Y, -11.5)); bx(w, s*X, Y-(24-3*k), -10.2, 1.4, 27-2.6*k, 1, 'rime', rot=(0,0,s*(10+7*k)), at=(s*X, Y, -10.2))
# ---------------------------------------------------------------- the comet: a torn block of black ice
model('demon_ice_comet'); r = bone('root', -1, 0, 0, 0); g = np.random.default_rng(5)
bx(r, 0, -10, 0, 22, 20, 20, rot=(10,20,14), at=(0,0,0)); bx(r, 0, -9, 0, 18, 18, 26, rot=(-22,40,8), at=(0,0,0)); bx(r, 0, -8, 0, 28, 15, 15, rot=(30,-15,-24), at=(0,0,0))
for i in range(15):
    z = 1-2*(i+.5)/15; q = math.sqrt(1-z*z); a = i*2.4; d = V((q*math.cos(a), z, q*math.sin(a))); e = d.to_track_quat('Y', 'X').to_euler(); L = 9+9*g.random(); W = 5+4*g.random(); e = [math.degrees(v) for v in e]
    p = d*8; bx(r, p.x, p.y, p.z, W, L*.7, W, 'ice', rot=e, at=tuple(p)); bx(r, p.x, p.y+L*.6, p.z, W*.55, L*.55, W*.55, 'rime' if i % 3 == 0 else 'ice', rot=e, at=tuple(p))
# ---------------------------------------------------------------- one link: long along y, flat in z
model('demon_ice_link'); r = bone('root', -1, 0, 0, 0)
for s in (-1, 1): bx(r, s*3.4, -5, 0, 2.6, 10, 2.6)
bx(r, 0, 4, 0, 8.4, 2.6, 2.8); bx(r, 0, -6.6, 0, 8.4, 2.6, 2.8); bx(r, 5.2, 0, 0, 3, 1.6, 1.4, 'rime', rot=(0,0,-20))
finish(sys.argv[1], 'magic_kit_draft', 512)
# ---------------------------------------------------------------- pictures
from PIL import Image
f = sys.argv[1]+'/magic_kit_draft.png'; im = Image.open(f).convert('RGBA'); print('models end', im.getbbox()); assert im.crop((0, 250, 512, 512)).getbbox() is None, im.getbbox()
def put(a, x, y): im.paste(Image.fromarray(np.clip(a, 0, 255).astype(np.uint8)), (x, y))
# eight sides of crystals 16 x 64, foot at the bottom: black and deep below, clearer to the point, white edges, one crack each
P = np.stack([c(h) for h in RAMP.split()]); g = np.random.default_rng(2); y, x = np.mgrid[0:64, 0:16]; N = fbm(64, 5, 6)
for i in range(8):
    s = 1-(y+.5)/64; k = g.uniform(-.9, .9); off = g.uniform(0, 30); band = np.floor((y+k*x*2.2+off)/g.uniform(11, 17)); jump = np.array([g.random() for _ in range(40)])[band.astype(int) % 40]
    v = [.7, 1.5, .4, 2.2, 1.0, 2.8, .6, 1.7][i]+4.6*s**1.7+1.5*jump*(.4+s)+(N[:, i*6:i*6+16]-.5)*1.1; ridge = np.abs(x-(5+5*g.random()+3*np.sin(y*.09+i))); v[ridge < .7] += 1.6; o = P[np.clip(v, 0, 7.6).astype(int)].copy()
    e = np.minimum(x, 15-x); q = N[:, 40:56]; o[(e == 0) & (q > .10)] = P[7]; o[(e == 0) & (q > .55)] = P[8]; o[(e == 1) & (q > .62)] = P[6]
    X = 3+9*g.random(); Y = 8+30*g.random()
    for j in range(16): X += g.uniform(-1.3, 1.3); Y += 1; o[int(Y) % 64, int(np.clip(X, 1, 14))] = P[7 if j % 4 else 8]
    o[y < 5] = np.where((g.random((64, 16)) > .35)[..., None], P[8], P[6])[y < 5]; put(rgba(o, np.ones((64, 16))*.97), 16*i, 384)
# ferns of rime 128 x 128
n = 128; H = np.zeros((n, n)); g = np.random.default_rng(12)
def grow(X, Y, a, L, w, dep):
    k = 0
    while k < L:
        X += math.cos(a); Y += math.sin(a); a += g.normal(0, .035); k += 1; r = math.hypot(X-63.5, Y-63.5)/63.5
        if r > .99 or r < .05 and k > 8: return
        i, j = int(Y), int(X); H[i, j] = max(H[i, j], 1.10-r)
        if w > 1: H[min(127, i+1), j] = max(H[min(127, i+1), j], 1.05-r)
        if dep and k % (4 if dep > 1 else 3) == 0:
            for s in (-1, 1): grow(X, Y, a+s*(1.0+g.normal(0, .08)), (L-k)*(.42 if dep > 1 else .34)+1, 1, dep-1)
for i in range(9): grow(63.5, 63.5, i*2*math.pi/9+g.normal(0, .12), 48+15*g.random(), 1, 2)
y, x = np.mgrid[0:n, 0:n]; r = np.hypot(x-63.5, y-63.5)/63.5; N = fbm(n, 31, 6); base = np.clip((.80-r)*1.5+.8*(N-.5), 0, 1); col = pick('2C5C86 4684AE 7CB4D4 A6D6EE C8ECFC E6F8FF', .5*fbm(n, 4, 10)+.35*N+.45*np.clip(.55-r, 0, 1)); hi = base*.80; hi[base < .12] = 0
m_ = (H > 0) & ((r > .34) | (N > .52)); col[m_] = c('A6D6EE'); col[m_ & (fbm(n, 8, 9) > .5)] = c('E6F8FF'); hi = np.maximum(hi, np.clip(1.12-1.35*r, 0, 1)*(r < .44)); hi = np.where(m_, np.maximum(hi, np.clip(.92-.62*r, 0, 1)), hi); put(rgba(col, hi), 0, 256)
# a sheet of black ice 128 x 128: deep, white cracks, a torn rim with a white lip
N = fbm(n, 17, 5); a_ = np.arctan2(y-63.5, x-63.5); edge = .90+.10*np.sin(a_*5+1)*.6+.16*(fbm(n, 23, 7)-.5); inside = r < edge; col = pick('03060D 060C1A 0A1428 101F3A 18304F', .7*N+.3*fbm(n, 6, 12)); pts = g.random((26, 2))*n; d = np.sort(np.stack([np.hypot(x-p[0]+3*np.sin(y*.2), y-p[1]+3*np.sin(x*.17)) for p in pts]), 0); q = d[1]-d[0]; col[q < 2.6] = c('214674'); col[q < 1.3] = c('7CB8DC'); col[(q < .7) & (N > .4)] = c('F4FCFF'); lip = inside & (r > edge-.045); col[lip] = c('A8DCF4'); col[inside & (r > edge-.018)] = c('F4FCFF'); put(rgba(col, np.where(inside, np.clip(1.25-r+.3*(N-.5), .5, 1), 0)), 128, 256)
# snow carried by the wind, 64 x 64, two times: long thin streaks
def streak(salt):
    g = np.random.default_rng(salt); H = np.zeros((64, 64))
    for i in range(70):
        X, Y, L, a = g.random()*64, g.random()*64, 10+30*g.random(), g.normal(0, .06); t_ = .3+.7*g.random()
        for k in range(int(L)): H[int(Y+a*k+1.2*math.sin(k*.15+i)) % 64, int(X+k) % 64] = max(H[int(Y+a*k+1.2*math.sin(k*.15+i)) % 64, int(X+k) % 64], t_*(1-abs(2*k/L-1)**2))
    return H
S = streak(3); S = np.maximum(S, streak(8)); B_ = sum(np.roll(S, k, 0)*w for k, w in ((-3,.35),(-2,.6),(-1,.85),(0,1),(1,.85),(2,.6),(3,.35)))/4.6; B_ = (B_+np.roll(B_, 1, 1)+np.roll(B_, 2, 1)+np.roll(B_, 3, 1))/4; F_ = .5*fbm(64, 9, 3)+.5*B_/B_.max(); T = np.clip(F_+.10*S, 0, 1); put(tile2(rgba(pick('A9CFE6 C4E0F0 DCEFF9 F0F9FE FFFFFF', equal(T)), equal(T))), 256, 384)
# two snowflakes 24 x 24, a grain 6 x 6, plain white
for i in range(2):
    a = np.zeros((24, 24, 4)); 
    for k in range(6):
        for j in range(12):
            q = k*math.pi/3+.26*i; u, w = 11.5+j*math.cos(q), 11.5+j*math.sin(q); a[int(round(w)) % 24, int(round(u)) % 24] = (*c('FFFFFF' if j % 3 else 'BCE8FF'), 255)
            if j in ((4, 8) if i == 0 else (6,)):
                for s in (-1, 1):
                    for b in range(1, 5 if j < 7 else 3): u2, w2 = u+b*math.cos(q+s*1.05), w+b*math.sin(q+s*1.05); a[int(round(w2)) % 24, int(round(u2)) % 24] = (*c('DCF4FF'), 255)
    put(a, 272+24*i, 336)
a = np.zeros((6, 6, 4)); yy, xx = np.mgrid[0:6, 0:6]; q = np.abs(xx-2.5)+np.abs(yy-2.5); a[q < 3.1] = (*c('A8DCF4'), 255); a[q < 2.1] = (*c('FFFFFF'), 255); put(a, 320, 336)
im.paste((255,)*4, (384, 336, 392, 344)); im.save(f)
bg = Image.new('RGBA', im.size, (100, 140, 90, 255)); bg.alpha_composite(im); bg.resize((1024, 1024), 0).save('tmp/sheet_look.png')
