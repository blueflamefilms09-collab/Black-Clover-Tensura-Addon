"""Mercury Magic: the Silver Eagle and the lance of the cage, blocky pixel models built, lit and baked in Blender through spell_lib; then the mirror pictures of the liquid itself.
Run: python -W ignore models.py out     Front +z, up +y, one unit = one pixel = 1/16 block."""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
import spell_lib
from spell_lib import *
spell_lib.K = 1
def ramp(s): return np.array([[int(h[i:i+2],16) for i in (0,2,4)] for h in s.split()], float)
R['q'] = ramp('323B47 4C5765 6A7685 8794A3 A5B1BE BFCAD5 D6DFE7 EAF0F5 FBFDFF'); R['qd'] = ramp('28303B 3E4855 586473 73808F 8E9BAA A9B5C1 C1CBD5 D7DFE6 ECF1F5'); R['ink'] = ramp('07090E 0A0C12'); R['eye'] = ramp('E8F4FF FFFFFF')
_paint = spell_lib.paint
def metal(f, light):
    """a mirror bent over a block: pale sky above, a hard black line of land that wanders, dark ground below; one thin glint along the upper edge"""
    if f['mat'] == 'eye': return np.ones(light.shape + (3,)) * 250
    h, w = light.shape; g = seed(f['id']); y, x = np.mgrid[0:h, 0:w]; side = f['side']; up = (h - y - .5) / h; ph = g.random() * 6
    long = w > h * 1.6; a = (x if long else y) / max(w, h)
    wave = .13 * np.sin(x * .55 + ph) + .07 * np.sin(x * 1.3 + ph * 2) + (noise(g, h, w, 5) - .5) * .16
    if f['art'] == 'calm': v = np.full((h, w), .84 if side == 'top' else .34 if side == 'bottom' else .74); v = np.where((y >= h*.72) & (side not in ('top','bottom')), .44, v); v = np.where((y >= h-1) & (side not in ('top','bottom')), .16, v); v = np.where((x+y+int(ph*4)) % 23 < 2, v+.12, v)
    elif f['art'] == 'long':      # drawn along the metal: a lit side, a dark side, a bright rim, no marks where two pieces meet
        c = x/max(1, w-1); v = np.full((h, w), .88 if side == 'top' else .2 if side == 'bottom' else .80 if side == 'front' else .62 if side == 'back' else .30)
        if side in ('front', 'back') and w > 4: v = np.where(c < .5, v+.02, v-.26); v = np.where((x == 0) | (x == w-1), .97, v)
    elif f['art'] == 'feather' and side in ('top', 'bottom'):
        c = np.abs(x-(w-1)/2); s = y/max(1,h-1); v = .46+.40*s if side == 'top' else .86-.40*s; v = v+.07*np.sin(y*.45+ph); v = np.where(x == 0, .30, np.where(x == w-1, np.minimum(.97, v+.16), v)); v = v-(.10 if side == 'bottom' else 0)
    elif side == 'top': q = (x * .5 + y * .9 + 2.2 * np.sin(x * .5 + ph)) % 13; v = np.where(q < 2, .40, np.where(q < 3, .95, .74))
    elif side == 'bottom': v = .22 + .10 * (noise(g, h, w, 4) > .55)
    else:
        e = up + wave; v = np.where(e > .80, .62, np.where(e > .60, .82, np.where(e > .47, .95, np.where(e > .36, .40, np.where(e > .20, .26, .44)))))
        if h < 5: v = np.where(up > .6, .84, np.where(up > .3, .2, .4))
    if side != 'bottom' and h > 2 and f['art'] != 'long': v = np.where(y < 1, .97, v)
    if h > 3 and side != 'top' and f['art'] != 'long': v = np.where(y >= h - 1, .20, v)
    v = v + (light - .5) * .34; k = np.clip(v, 0, .999) * len(R[f['mat']]); return R[f['mat']][k.astype(int)].copy()
spell_lib.paint = metal
def bx(b, x, y, z, w, h, d, mat='q', rot=(0,0,0), at=None): box(b, x, y, z, w, h, d, mat, rot=rot, at=at)
# ---------------------------------------------------------------- the Silver Eagle: 104 from tip to tip, the rider's shins stand in its back at 0, 0, 0 (back at y 8)
model('merc_eagle'); r = bone('root', -1, 0, 0, 0)
bx(r, 0, -4, 1, 15, 12, 18); bx(r, 0, -2.5, 12, 12.4, 11.5, 8, rot=(-10,0,0)); bx(r, 0, -2, -11, 11, 9, 8, 'qd')      # breast like a ship's bow, loins
bx(r, 0, -6.4, 7, 8, 4, 16, 'qd', rot=(-8,0,0)); bx(r, 0, -4.6, 17, 3.6, 9, 4, 'q', rot=(-24,0,0))                          # keel
for s in (-1, 1):
    for k in range(3): bx(r, s*7.8, 2.4-3.1*k, 6-5.2*k, 1.6, 4.6, 7.6, 'q' if k%2 else 'qd', rot=(-14,0,s*8))              # breast feathers, three plates a side
def cx(b, x, y, z, w, h, d, mat='q', rot=(0,0,0)): box(b, x, y, z, w, h, d, mat, rot=rot, art='calm')
neck = bone('neck', r, 0, 4, 13)
bx(neck, 0, 2, 16, 11, 9, 9, rot=(-24,0,0), at=(0,4,14)); bx(neck, 0, 8, 19.4, 10, 8, 8.4, 'q', rot=(-12,0,0))
for k in range(4): bx(neck, 0, 5.4+3.1*k, 11+1.7*k, 9-1.2*k, 2.6, 8, 'qd' if k%2 else 'q', rot=(38-5*k,0,0))           # hackles, swept back like blades
for s in (-1, 1):
    for k in range(2): bx(neck, s*(5.4-.4*k), 5+4.4*k, 14+1.6*k, 1.6, 5.4, 7, 'qd' if k else 'q', rot=(28,s*8,0))
head = bone('head', neck, 0, 14, 20)
cx(head, 0, 13.4, 24, 10.6, 8.2, 11); cx(head, 0, 21, 22, 8.4, 1.8, 11, 'q', rot=(6,0,0))
bx(head, 0, 21.4, 14.6, 4, 2, 9, 'q', rot=(24,0,0)); bx(head, 0, 18.6, 13.4, 3, 1.8, 9, 'qd', rot=(12,0,0))
for s in (-1, 1): cx(head, s*4.9, 19, 26.4, 2.8, 2.4, 10, 'q', rot=(14,-s*6,0)); box(head, s*5.2, 15.8, 26.6, .8, 3, 4.6, 'ink', art='calm'); box(head, s*5.5, 16.9, 27.6, .7, 1.2, 1.8, 'eye'); bx(head, s*4.4, 18.8, 16.4, 2, 1.8, 8, 'qd', rot=(22,s*16,0)); cx(head, s*4.6, 13, 22, 2.4, 3.4, 8, 'qd', rot=(16,0,0))
cx(head, 0, 14.4, 31.6, 6.6, 6.4, 6, 'qd'); cx(head, 0, 13, 35.6, 5, 6.6, 4.6, 'qd', rot=(12,0,0)); cx(head, 0, 7.8, 37.4, 3.4, 7.4, 3.2, 'qd', rot=(16,0,0)); cx(head, 0, 11.6, 30.6, 5, 2, 6, 'qd', rot=(6,0,0))
def wing(s):
    """three joints; the feathers are blades that hang back, each longer than the one before, every second one darker and lower"""
    n = 'R' if s > 0 else 'L'; a = bone('arm'+n, r, s*7, 6, 6); f = bone('fore'+n, a, s*20, 7, 7); h = bone('hand'+n, f, s*36, 7.6, 9)
    bx(a, s*13.6, 4.4, 6, 14, 5, 8); bx(a, s*14, 5.2, -1, 13, 3, 8, 'qd')
    bx(f, s*28, 5.4, 8.6, 17, 4.2, 6.4); bx(f, s*28, 6, 3, 16.4, 2.6, 7, 'qd'); bx(f, s*35.4, 5.6, 11, 4, 4.4, 5, 'qd')
    bx(h, s*42.6, 6.4, 9.6, 13, 3, 4.6); bx(h, s*49, 6.8, 8.6, 5, 2, 3.2, 'qd')
    def feather(j, x, y, z, w, l, q, mat, tip=True):
        at = (x, y, z); box(j, x, y-.55, z-l/2, w, 1.1, l, mat, rot=(0,-s*q,0), at=at, art='feather')
        if tip: box(j, x, y-.5, z-l-1.8, w*.62, 1, 4.2, mat, rot=(0,-s*q,0), at=at, art='feather')
    for k in range(4): feather(a, s*(9.6+4*k), 5.2-.5*(k%2), -2, 4.9, 15+2*k, 1.5*k, 'q' if k%2 else 'qd')
    for k in range(4): feather(f, s*(25+4.1*k), 5.9-.5*(k%2), 2, 5, 22+1.6*k, 5+2.5*k, 'q' if k%2 else 'qd')
    for k, (l, q) in enumerate(((30,17),(33,27),(34,38),(33,50),(30,63),(24,77))): feather(h, s*(40+1.9*k), 6.9-.5*(k%2), 8, 5.4, l, q, 'q' if k%2 else 'qd')
    for k in range(5): feather(f if k > 1 else a, s*(12+5.6*k), 7.6-.4*(k%2), 4, 5.4, 11, 3*k, 'qd' if k%2 else 'q', False)      # the short row over their roots
wing(1); wing(-1)
tail = bone('tail', r, 0, 3, -14)
for k, q in enumerate((0, -13, 13, -27, 27)): l = 20-1.6*((k+1)//2); bx(tail, 0, 2.4-.7*((k+1)//2), -14-l/2, 4.4, 1.3, l, 'qd' if (k+1)//2 == 1 else 'q', rot=(0,q,0), at=(0,3,-13)); bx(tail, 0, 2.4-.7*((k+1)//2), -14-l-1.8, 2.4, 1.2, 4.6, 'q', rot=(0,q,0), at=(0,3,-13))
# ---------------------------------------------------------------- the lance: point up, foot at y 0, its middle on the axis
model('merc_lance'); b = bone('root', -1, 0, 0, 0)
bx(b, 0, 0, 0, 1.6, 12, 1.6, 'qd', rot=(0,45,0)); bx(b, 0, 12, 0, 2.6, 13, 2.6, 'q', rot=(0,45,0)); bx(b, 0, 24, 0, 5, 3, 3.4, 'q', rot=(0,45,0))
for w, y, h, d in ((6.4,26.6,5,2.4),(5,31.6,5,2.2),(3.4,36.6,5,1.8),(1.8,41.6,5,1.2)): bx(b, 0, y, 0, w, h, d)
for s in (-1, 1): bx(b, s*4.2, 23, 0, 1.8, 8, 1.6, 'qd', rot=(0,0,s*24)); bx(b, 0, 14+5*s, 0, 3.4, 1.4, 3.4, 'qd')
# ---------------------------------------------------------------- Silver Blade: double-edged, no hand is meant to hold it; point up
def lx(b, x, y, z, w, h, d, mat='q', rot=(0,0,0)): box(b, x, y, z, w, h, d, mat, rot=rot, art='long')
model('merc_blade'); b = bone('root', -1, 0, 0, 0)
lx(b, 0, 0, 0, 2.4, 2.4, 2.4, 'q', rot=(0,45,0)); lx(b, 0, 2.2, 0, 1.3, 7.4, 1.3, 'qd', rot=(0,45,0))
lx(b, 0, 9.4, 0, 13, 1.8, 2.0, 'q'); lx(b, 0, 8.8, 0, 3.6, 3.4, 2.8, 'qd')
for s in (-1, 1): lx(b, s*7.2, 7.4, 0, 1.6, 3.6, 1.5, 'q', rot=(0,0,-s*20))
for y, h, w in ((11.2,5,5),(16.2,16,6.6),(32.2,7,5.4),(39.2,5,3.8),(44.2,3.4,2.2),(47.6,2,1)): lx(b, 0, y, 0, w, h, 1.0, 'q')
lx(b, 0, 11.2, 0, 1.5, 26, 1.7, 'qd')
# ---------------------------------------------------------------- the spears of Silver Spear and Silver Guardian: a thin shaft, a long leaf with two hooks behind it
model('merc_spear'); b = bone('root', -1, 0, 0, 0)
for y, h, w in ((0,5,1),(5,10,1.7),(15,14,2.3)): lx(b, 0, y, 0, w, h, w, 'q', rot=(0,45,0))
lx(b, 0, 28, 0, 3.6, 2.4, 3.6, 'qd', rot=(0,45,0))
for s in (-1, 1): lx(b, s*2.6, 24.6, 0, 1.4, 8, 1.2, 'q', rot=(0,0,s*28))
for y, h, w, d in ((30.4,3,4,2),(33.4,8,6.4,2.4),(41.4,5,4.4,1.8),(46.4,4,2.6,1.2),(50.4,3.4,1.1,.8)): lx(b, 0, y, 0, w, h, d, 'q')
lx(b, 0, 30.4, 0, 1.5, 14, 3.2, 'qd')
# ---------------------------------------------------------------- the feather of Silver Wing Barrage: a square quill, a vane of slanted blades either side with two notches, a long point
model('merc_feather'); b = bone('root', -1, 0, 0, 0)
lx(b, 0, 0, 0, 1.3, 9, 1.3, 'qd'); lx(b, 0, 9, 0, 1.6, 28, 1.8, 'q')
for i, (y, w, l) in enumerate(((8,3.4,7),(12.5,4.6,8.4),(17,5.2,9),(21.5,5.0,9),(26,4.4,8.6),(30.4,3.4,8))):
    for s in (-1, 1): lx(b, s*(1.0+w*.40), y+(1.2 if s < 0 else 0), 0, w*(.86 if s < 0 else 1), l, .9, 'qd' if i%2 else 'q', rot=(0,0,-s*17))
lx(b, 0, 36, 0, 2.6, 4, 1.1, 'q'); lx(b, 0, 40, 0, 1.2, 3, .8, 'q')
# ---------------------------------------------------------------- the head of the Regal Spear: foot at 0, a collar, four wings, a long square point
model('merc_regal'); b = bone('root', -1, 0, 0, 0)
bx(b, 0, 0, 0, 5, 3, 5, 'qd', rot=(0,45,0)); bx(b, 0, 3, 0, 7.4, 2.4, 7.4, 'q', rot=(0,45,0)); bx(b, 0, 5.4, 0, 5, 4, 5, 'qd', rot=(0,45,0))
for k in range(4):
    a = 90*k+45; c, s = math.sin(math.radians(a)), math.cos(math.radians(a))
    for y, o, h, w, t in ((3,4.6,9,2.6,24),(10.6,8,7,2,10),(16.6,9.2,5,1.3,-8)): bx(b, c*o, y, s*o, 1.5, h, w, 'q' if y != 10.6 else 'qd', rot=(t*s, 0, -t*c))
for y, h, w in ((9.4,7,6),(16.4,7,4.8),(23.4,7,3.5),(30.4,6,2.1),(36.4,4.4,1.1)): bx(b, 0, y, 0, w, h, w, 'q', rot=(0,45,0))
finish(sys.argv[1], 'magic_kit_draft', 512)
# ---------------------------------------------------------------- the liquid: what a bent mirror shows. Across = how far the surface is turned sideways, down = how low it looks (sky, horizon, ground)
from PIL import Image
SEEN = ((-1,'C2CDD8'),(-.72,'98A5B4'),(-.42,'66737F'),(-.20,'465160'),(-.09,'5A6675'),(-.01,'B9C5D1'),(.05,'FFFFFF'),(.16,'F7FAFD'),(.38,'DBE4EC'),(.62,'BAC6D2'),(.84,'97A5B4'),(1,'808E9E'))
def seen(u, e):
    """pale heavy silver: a soft bright sky, one white edge of light over a dark land that melts away, light thrown up from below; no stripes, no black"""
    q = e + .10*np.sin(u*3.1+.6) + .05*np.sin(u*7.3+2) + .035*np.sin(u*5+e*4); x = [k for k, _ in SEEN]; o = np.stack([np.interp(q, x, [int(c[i:i+2], 16) for _, c in SEEN]) for i in (0,2,4)], -1)
    glint = np.clip(1-np.hypot((u+.35)/.30, (e-.55)/.10), 0, 1)[..., None]; return np.round((o+(255-o)*glint)/7)*7
f = sys.argv[1]+'/magic_kit_draft.png'; im = Image.open(f).convert('RGBA'); assert im.crop((0, 352, 512, 512)).getbbox() is None, im.getbbox()
n = 128; y, x = np.mgrid[0:n, 0:n]; a = np.full((n, n, 4), 255, np.uint8); a[..., :3] = seen((x+.5)/n*2-1, 1-(y+.5)/n*2); im.paste(Image.fromarray(a), (0, 384))
n = 32; y, x = np.mgrid[0:n, 0:n]; u, v = (x+.5)/n*2-1, 1-(y+.5)/n*2; r2 = u*u+v*v; z = np.sqrt(np.clip(1-r2, 0, 1)); a = np.zeros((n, n, 4), np.uint8); a[..., :3] = seen(u*.8, 2*z*v+.10); a[r2 > .86, :3] = a[r2 > .86, :3]*.45+np.array((22, 27, 34)).astype(np.uint8); a[(u+.36)**2+(v-.42)**2 < .035, :3] = 255; a[..., 3] = np.where(r2 <= 1, 255, 0); im.paste(Image.fromarray(a), (136, 384))
# pewter for the basic pages: the same mirror, breathed on: narrower range, a little warm, no white
def pewter(a): q = a.copy(); g = a[..., :3].astype(float)@(.3,.55,.15); q[..., :3] = np.clip(np.stack([14+g*.74, 18+g*.76, 24+g*.77], -1), 0, 255); q[a[..., 3] == 0] = 0; return q
for (x0, y0, n), at in (((0,384,128),(176,384)), ((136,384,32),(136,420))): im.paste(Image.fromarray(pewter(np.array(im.crop((x0, y0, x0+n, y0+n))))), at)
# the coat of the Silver Guardian: a player skin, 256 x 256 (four pixels to one), in the eagle's metal: bands of sky, land and ground run along every limb and sway with it, one narrow glint, and over it the metal has poured from shoulders, wrists and hem
MET = ramp('2A323D 4A5563 6B7786 8C99A8 A9B5C2 C2CDD7 DCE4EB FAFCFF'); k = np.zeros((256, 256, 4), np.uint8); g = np.random.default_rng(11)
BAND = np.array((1,2,3,4,5,5,7,6,5,5,4,4,3,2,2,3,4,3,2,1))      # across one side of a round limb: dark rim, land, sky, glint, sky, land, ground, a little light thrown up from below, rim
def flow(w, h, seed_, shift, dim, lips):
    """one side, w x h: the bands; then each lip (height, reach of its drips): bright on its roll, dark where it overhangs"""
    q = np.random.default_rng(seed_); y, x = np.mgrid[0:h, 0:w]; ph = q.random(4)*6; c = (x+.5)/w+shift+(.075*np.sin(y/h*4.2+ph[0])+.03*np.sin(y/h*10+ph[1]))*np.sin(np.pi*(x+.5)/w)
    t = BAND[np.clip(c*len(BAND), 0, len(BAND)-1).astype(int)]-dim
    for at, reach in lips:
        edge = at*h+reach*h*(.5*np.sin(x*2*np.pi/w*1.0+ph[2])+.5*np.sin(x*2*np.pi/w*2+ph[3])); d = y-edge
        t = np.where((d > -7) & (d <= -4), np.minimum(6, t+1), t); t = np.where((d > -4) & (d <= -2), 7-dim-(np.abs(c-.35) > .3), t); t = np.where((d > -2) & (d <= 0), 4-dim, t); t = np.where((d > 0) & (d <= 1.2), 0, t); t = np.where((d > 1.2) & (d <= 4), np.maximum(1, t-1), t)
    return MET[np.clip(t, 0, 7)]
for u, v, w, h, d, lips in ((0,0,8,8,8,((.90,.05),)),(16,16,8,12,4,((.26,.13),(.92,.06))),(40,16,4,12,4,((.24,.08),(.74,.07))),(0,16,4,12,4,((.10,.10),(.80,.07))),(32,48,4,12,4,((.24,.08),(.74,.07))),(16,48,4,12,4,((.10,.10),(.80,.07)))):
    for n, (at, wide, shift, dim) in enumerate(((0, d, -.08, 1), (d, w, 0, 0), (d+w, d, .06, 1), (2*d+w, w, .03, 0))):
        k[4*(v+d):4*(v+d+h), 4*(u+at):4*(u+at+wide), :3] = flow(4*wide, 4*h, u*7+v+n, shift, dim, lips)
    k[4*(v+d):4*(v+d+h), 4*u:4*(u+2*(w+d)), 3] = 255
    for q in (0, 1):
        yy, xx = np.mgrid[0:4*d, 0:4*w]; t = np.hypot((xx-2*w)/(2*w), (yy-2*d)/(2*d))+.12*np.sin(xx*.5+q); k[4*v:4*(v+d), 4*(u+d+q*w):4*(u+d+q*w+w), :3] = MET[np.where(t < .35, 6, np.where(t < .5, 7, np.where(t < .9, 5, np.where(t < 1.1, 4, 3))))-3*q]; k[4*v:4*(v+d), 4*(u+d+q*w):4*(u+d+q*w+w), 3] = 255
for x0 in (36, 52):      # the eyes stay: a dark socket and a hard light
    k[47:52, x0:x0+8, :3] = MET[0]; k[48:51, (x0+4 if x0 == 36 else x0+1):(x0+7 if x0 == 36 else x0+4), :3] = (232, 244, 255)
k[52:55, 46:50, :3] = MET[2]; k[52:55, 46, :3] = MET[7]; k[58:59, 42:54, :3] = MET[1]      # nose and mouth, only pressed through
Image.fromarray(k).save(sys.argv[1]+'/mercury_coat.png')
im.paste(Image.open('/tmp/claude-0/s/965077976365/scratchpad/magic/work/hq_mercury2/tex/skin_steve.png').convert('RGBA'), (448, 448)); im.paste((255,)*4, (440, 448, 447, 455)); im.save(f)
