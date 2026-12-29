"""Briar Magic: Charlotte's sword, the great blue rose, crown and gown of the Queen of Briars: blocky pixel models built, lit and baked in Blender through spell_lib; then the pictures of the living briar (bark, thorn, roses, leaf, earth).
Run: python -W ignore models.py out     Front +z, up +y, one unit = one pixel = 1/16 block."""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
import spell_lib
from spell_lib import *
spell_lib.K = 1
def ramp(s): return np.array([[int(h[i:i+2],16) for i in (0,2,4)] for h in s.split()], float)
BARK = ramp('080E10 101B1C 1A2D2A 28443A 3D6049 5E8058 8FA66E'); BLUE = ramp('081232 0F2468 1A44A8 2B6EDC 5AA4F4 B4E0FF'); RED = ramp('25040C 540A1A 8E1224 C8202E EC4A44 FFA08A')
R['iron'] = ramp('05080C 0C1418 14211F 1E3430 35564A 7FA890'); R['bark'] = BARK; R['root'] = ramp('0A1214 13211F 1C312C 2A473A 40654A 648A5A'); R['blue'] = BLUE; R['queen'] = ramp('0E1816 1A2C28 294238 3A5C48 5A8258 A6C486'); R['mask'] = ramp('0C1416 16241F 24382E 385442 5C7E5C 90AE80'); R['gilt'] = ramp('34462E 5C7644 8CA45C BCC884 E8ECB8'); R['thorn'] = ramp('16241E 2A4232 48684A 7C9860 B8C888 E8EAC0'); R['lit'] = ramp('F4FFF8 FFFFFF'); R['socket'] = ramp('04070A 060A0E'); R['red'] = RED; R['brass'] = ramp('2C1A08 5C3A12 94641E C8963A F0CC6A FFF2B4'); R['steel'] = ramp('1A2230 3A4658 66768C 9CAEC2 D2DEEA FFFFFF'); R['hide'] = ramp('140E10 2A1C1E 463034 6A4A4A'); R['scar'] = ramp('16040A 340912 5E1020 8E1C2C BE3440 EE8878'); R['mint'] = ramp('58E0C8 A8FFE8 F0FFFA'); R['helm'] = ramp('0A1020 121C38 1E3058 34508A 5C80C0 A8C8F0')
def briar(f, light):
    h, w = light.shape; g = seed(f['id']); y, x = np.mgrid[0:h, 0:w]; side = f['side']; m = f['mat']; long = w > h
    if m in ('bark', 'scar'):
        a, b = (y, x) if long else (x, y); wob = 1.3*np.sin(b*.5+g.random()*6)+.7*np.sin(b*1.1+g.random()*6); q = (a+wob) % 3.4
        v = np.where(q < .9, .14, np.where(q < 2, .52, .72))+(noise(g, h, w, 4)-.5)*.22; v = np.where(noise(g, h, w, 5) > .80, .95, v); 
        if side == 'top' and not long: v = v+.1
    elif m == 'iron': v = np.where(x < max(1, w*.3), .80 if side in ('front', 'right') else .55, np.where(x >= w-max(1, w*.3), .10, .42)) if w > 1 else np.full((h, w), .5); v = np.where((y % 5 == 0) & (x > 0), v-.18, v)+(noise(g, h, w, 4)-.5)*.10
    elif m in ('blue', 'red'):
        s = y/max(1, h-1); c = np.abs(x-(w-1)/2)/max(1, w/2); v = (.80-.52*s if side != 'back' else .50-.30*s)+(noise(g, h, w, 4)-.5)*.16; v = np.where((y == 0) & (h > 2), .97 if side != 'back' else .6, v); v = np.where(((x*3+y) % 9 == 0) & (s > .3), v-.12, v); v = v-.10*c; v = np.where((w > 5) & ((x == 0) | (x == w-1)), .03, v)
        if side == 'top': v = np.full((h, w), .92)
        if f['art'] == 'heart': v = np.where((np.maximum(np.abs(x-(w-1)/2), np.abs(y-(h-1)/2)).astype(int)) % 2 == 0, .10, .46)
    elif m == 'root':                                                                    # calm: laid lengthwise, a lit ridge, a dark groove, a joint here and there
        a, b, n = (y, x, h) if long else (x, y, w); q = a % 4; v = np.where(q == 0, .66, np.where(q == 3, .14, .44)) if n > 2 else np.where(a == 0, .62, .34); v = np.where((b+3*(a//4)+int(g.random()*9)) % 11 == 0, v-.20, v)
    elif m in ('queen', 'mask', 'gilt', 'thorn'):                                      # smooth old bark: fine grain along it, its edges worn pale
        v = .47+(noise(g, h, w, 3)-.5)*.10-.10*((x*3+int(g.random()*5)) % 7 == 0)*(w > 4); v = np.where((x == 0) | (x == w-1), v+(.20 if m != 'mask' else .10), v); v = np.where((y == 0), v+.08, v)
    elif m in ('lit', 'socket'): v = np.full((h, w), .7)
    elif m == 'steel': v = .62+.24*(x < w/2)-.22*((x-y*.4).astype(int) % 11 == 0); v = np.where(x == w-1, .25, v)
    elif m == 'hide': v = np.where((y+x//2) % 3 == 0, .15, .65)
    elif m == 'helm': v = .50+.3*(y == 0)-.35*(y == h-1)+(noise(g, h, w, 5)-.5)*.2
    else: v = .60+.30*(y == 0)-.35*(y == h-1)-.15*(x == w-1)+(noise(g, h, w, 4)-.5)*.1
    v = v+(light-.55)*(.55 if m != 'mint' else 0); return R[m][(np.clip(v, 0, .999)*len(R[m])).astype(int)].copy()
spell_lib.paint = briar
def bx(b, x, y, z, w, h, d, mat='bark', rot=(0,0,0), at=None, art=None): box(b, x, y, z, w, h, d, mat, rot=rot, at=at, art=art)
# ---------------------------------------------------------------- her sword: plain knight's sword; grip in the hand at 0,0,0, point up
model('briar_sword'); g = bone('hilt', -1, 0, 0, 0); b = bone('blade', -1, 0, 0, 0)
bx(g, 0, -4, 0, 2, 9, 2, 'hide'); bx(g, 0, -7, 0, 3.4, 3, 3.4, 'brass', rot=(0,45,0)); bx(g, 0, 5, 0, 13, 2.2, 3, 'brass'); bx(g, 0, 4.2, 0, 4, 4, 3.8, 'brass')
for s in (-1, 1): bx(g, s*7, 5.4, 0, 3, 3, 3.4, 'brass', rot=(0,0,s*30))
bx(g, 0, 5.4, 2, 2, 2, 1, 'blue', rot=(0,0,45))
bx(b, 0, 8, 0, 3.4, 12, 1.4, 'steel'); bx(b, 0, 20, 0, 3, 11, 1.2, 'steel'); bx(b, 0, 31, 0, 1.8, 4, 1, 'steel')
# ---------------------------------------------------------------- the great rose: every petal a joint, foot at 0, 0, 0; heart up
model('briar_rose'); 
def petal(n, a, r, y, w, h, lean, roll):
    c, s = math.sin(a), math.cos(a); j = bone(n, -1, c*r*.35, 0, s*r*.35); q = math.degrees(a)
    def p(w, h, d, up, out, tilt):
        m = Euler((math.radians(tilt), 0, 0)).to_matrix(); m = Euler((0, a, 0)).to_matrix() @ m; e = [math.degrees(v) for v in m.to_euler()]; o = Euler((0, a, 0)).to_matrix() @ V((0, up, out)); box(j, o.x, o.y-h/2, o.z, w, h, d, 'blue', rot=tuple(e))
    L = math.radians(lean); p(w*.62, h*.40, 2, y+h*.20*math.cos(L), r+h*.20*math.sin(L), lean); p(w, h*.44, 1.8, y+h*.58*math.cos(L), r+h*.58*math.sin(L), lean+2); L2 = math.radians(lean+roll); p(w*.66, h*.26, 1.4, y+h*.78*math.cos(L)+h*.12*math.cos(L2), r+h*.78*math.sin(L)+h*.12*math.sin(L2), lean+roll)
for k in range(6): petal('o%d' % k, math.tau*k/6, 5, 0, 17, 22, 30, 46)
for k in range(5): petal('m%d' % k, math.tau*(k+.5)/5, 4, 3, 13, 20, 14, 34)
for k in range(3): petal('i%d' % k, math.tau*(k+.2)/3, 2.4, 6, 9, 18, 4, 22)
h = bone('heart', -1, 0, 0, 0); bx(h, 0, 5, 0, 5, 18, 5, 'blue', rot=(0,20,0), art='heart'); bx(h, 0, -2, 0, 8, 6, 8, 'bark')
# ---------------------------------------------------------------- crown: origin = middle of the neck line, head 8 x 8 x 8 above it
model('briar_crown'); r = bone('root', -1, 0, 0, 0)
bx(r, 0, 5.4, 0, 9.4, 3.2, 9.4, 'helm'); bx(r, 0, 8, 0, 8.6, 1.4, 8.6, 'helm'); bx(r, 0, 5, 4.9, 3, 4.2, 1, 'steel', rot=(0,0,0)); bx(r, 0, 4.6, 4.8, 9.8, 1, 1.2, 'steel')
bx(r, 0, 9.0, 0, 10.4, 1.6, 10.4, 'bark')
for k in range(8):      # tall thorns of black wood: highest over the brow and at the back, each in three pieces to a point
    a = math.tau*k/8; c, s = math.sin(a), math.cos(a); l = 15 if k == 0 else (12.5, 8, 10)[k % 3]; t = 13+3*(k % 2); q = Euler((math.radians(t*s), 0, math.radians(-t*c))).to_matrix(); f0 = V((c*4.7, 9.6, s*4.7))
    for w, u, h in ((2.5,0,.42),(1.7,.38,.36),(.8,.70,.32)): e = f0+q @ V((0, (u+h/2)*l, 0)); bx(r, e.x, e.y-h*l/2, e.z, w, h*l, w, 'iron', rot=(t*s, 0, -t*c))
    a += math.tau/16; c, s = math.sin(a), math.cos(a); bx(r, c*5.2, 9.8, s*5.2, 1.4, 3.6, 1.4, 'iron', rot=(34*s, 0, -34*c))
# ---------------------------------------------------------------- gown: origin = between the feet. Bodice of plaited briar, a ruff of thorn blades, sleeves are left to the arms
model('briar_gown'); r = bone('root', -1, 0, 0, 0); cl = bone('ruffR', r, 3, 23, -1); c2 = bone('ruffL', r, -3, 23, -1)
bx(r, 0, 12, 0, 9, 4, 5.2, 'helm'); bx(r, 0, 16, 0, 9.2, 7.6, 5, 'helm')
for k in range(5): 
    for s in (-1, 1): bx(r, s*1.9, 12.6+2.1*k, 2.9, 5.4, 1.3, 1.2, 'bark', rot=(0,0,s*28)); 
for k in range(3):
    for s in (-1, 1): bx(r, s*1.9, 13+3.4*k, -2.9, 5.4, 1.3, 1.2, 'bark', rot=(0,0,-s*28))
bx(r, 0, 11, 0, 10, 1.8, 6.2, 'bark'); bx(r, 0, 23, 0, 8.6, 1.4, 5.6, 'bark')
for s, j in ((1, cl), (-1, c2)):      # each blade three pieces, broad, narrower, a point; the longest reach over the head like wings
    for k, (l, a, b) in enumerate(((8,12,30),(12,26,8),(15,42,-10),(13,60,-24),(9,80,-36))):
        q = Euler((math.radians(b*.6),0,math.radians(-s*a))).to_matrix(); f0 = V((s*3.4, 22.6, -1.0-.25*k))
        for w, u, h, d in ((3.4,0,.44,1.3),(2.6,.40,.36,1.1),(1.3,.72,.30,.9)): c = f0+q @ V((0, (u+h/2)*l, 0)); bx(j, c.x, c.y-h*l/2, c.z, w, h*l, d, 'iron', rot=(b*.6,0,-s*a))
# ---------------------------------------------------------------- head of the scarlet spear: origin = where the braid ends, point up (+y). Three thick strands twisted to one point, three long thorn blades round them
model('briar_lance'); a0 = bone('foot', -1, 0, 0, 0); a1 = bone('neck', -1, 0, 0, 0); a2 = bone('point', -1, 0, 0, 0)
for k, (y, h, w, o, j) in enumerate(((-3,7,4.6,2.3,a0),(3,7,4.4,2.1,a0),(9,7,4,1.8,a0),(15,7,3.6,1.5,a1),(21,7,3,1.2,a1),(27,7,2.6,.8,a1))):
    for i in range(3):
        a = math.tau*i/3+k*.55; bx(j, math.cos(a)*o, y, math.sin(a)*o, w, h, w, 'scar', rot=(0, -math.degrees(a), 0))
bx(a2, 0, 33, 0, 3.2, 8, 3.2, 'scar', rot=(0,20,0)); bx(a2, 0, 40, 0, 2.2, 8, 2.2, 'iron', rot=(0,40,0)); bx(a2, 0, 47, 0, 1.2, 7, 1.2, 'iron', rot=(0,60,0))
for i in range(3):      # the blades: out from the neck, then along the point; each in four pieces, with a barb turned back
    j = bone('blade%d' % i, -1, 0, 0, 0); a = math.tau*(i+.5)/3; e = Euler((0, a, 0)).to_matrix()
    for y, o, w, h, d, t in ((2,4.2,1.6,9,4,24),(10,7.0,1.6,10,5,8),(19,6.8,1.4,10,4,-10),(27.5,4.6,1.2,9,2.6,-18)):
        c = e @ V((0, 0, o)); m = (e @ Euler((math.radians(t), 0, 0)).to_matrix()).to_euler(); bx(j, c.x, y, c.z, w, h, d, 'iron' if y > 15 else 'scar', rot=tuple(math.degrees(v) for v in m))
    c = e @ V((0, 0, 8.2)); m = (e @ Euler((math.radians(150), 0, 0)).to_matrix()).to_euler(); bx(j, c.x, 1, c.z, 1.4, 7, 2.2, 'iron', rot=tuple(math.degrees(v) for v in m))
# ---------------------------------------------------------------- coat of thorns, everybody's: origin = between the feet. Plaits over chest and back, a pad on each shoulder, spines like a hedgehog's
model('briar_coat'); r = bone('root', -1, 0, 0, 0); pr = bone('padR', r, 4, 23, 0); pl = bone('padL', r, -4, 23, 0); sp = bone('spine', r, 0, 18, -3)
for k in range(4):
    for s in (-1, 1): bx(r, s*1.9, 13.2+2.7*k, 2.7, 5.6, 1.7, 1.3, 'bark', rot=(0,0,s*26)); bx(r, s*1.9, 13.2+2.7*k, -2.7, 5.6, 1.7, 1.3, 'bark', rot=(0,0,-s*26)); bx(r, s*4.3, 13.4+2.5*k, 0, 1.3, 1.7, 5.4, 'bark', rot=(s*14,0,0))
bx(r, 0, 11.6, 0, 9.6, 2, 6, 'bark', rot=(0,0,3))
for s, j in ((1, pr), (-1, pl)):
    bx(j, s*6, 24.2, 0, 5.4, 2.2, 5.6, 'bark', rot=(0,0,-s*10)); bx(j, s*5.4, 25.8, 0, 3.6, 2, 4, 'bark', rot=(0,25,-s*10))
    for x, z, l, a, b in ((7.4,0,11,52,0),(5.6,-1.6,14,24,-26),(6.4,1.8,8,44,30),(8.4,-1,7,84,-8)):
        q = Euler((math.radians(b),0,math.radians(-s*a))).to_matrix(); f0 = V((s*x, 25, z))
        for w, u, h in ((2.4,0,.44),(1.6,.40,.36),(.8,.72,.30)): c = f0+q @ V((0, (u+h/2)*l, 0)); bx(j, c.x, c.y-h*l/2, c.z, w, h*l, w, 'bark' if u == 0 else 'iron', rot=(b,0,-s*a))
for k, (x, y, l, a, b) in enumerate(((0,22,13,0,-46),(-2.6,19,10,30,-66),(2.6,19,10,-30,-66),(0,16,11,0,-80),(-2.6,13.5,8,36,-92),(2.6,13.5,8,-36,-92))):
    q = Euler((math.radians(b),0,math.radians(a))).to_matrix(); f0 = V((x, y, -3))
    for w, u, h in ((2.4,0,.44),(1.6,.40,.36),(.8,.72,.30)): c = f0+q @ V((0, (u+h/2)*l, 0)); bx(sp, c.x, c.y-h*l/2, c.z, w, h*l, w, 'bark' if u == 0 else 'iron', rot=(b,0,a))
# ---------------------------------------------------------------- the Thorn Empress, from the waist up (0, 0, 0 = the waist): slim, smooth, tapering; a narrow mask of dark bark with two lit eyes under seven long thorns
def loft(b, rings, n, mat, art=None, ph=0.):
    """a body through rings (x, y, z, half width, half depth), n sides, every side one tapering face"""
    at = lambda q, i: V((q[0]+math.sin(math.tau*(i+ph)/n)*q[3], q[1], q[2]+math.cos(math.tau*(i+ph)/n)*q[4]))
    for lo, hi in zip(rings, rings[1:]):
        if lo[1] > hi[1]: lo, hi = hi, lo
        for i in range(n):
            p = [at(lo, i), at(lo, i+1), at(hi, i+1), at(hi, i)]; w = max((p[1]-p[0]).length, (p[2]-p[3]).length); h = (p[3]-p[0]).length; quad(b, p, mat, (max(1, round(w)), max(1, round(h)))); F[-1]['art'] = art
model('briar_empress'); r = bone('root', -1, 0, 0, 0); ch = bone('chest', r, 0, 4, 0); hd = bone('head', ch, 0, 28, 0); ar = bone('armR', ch, 9, 22, 0); fr = bone('foreR', ar, 9, 8, 0); hr = bone('handR', fr, 9, -6, 0); al = bone('armL', ch, -9, 22, 0); fl = bone('foreL', al, -9, 8, 0); hl = bone('handL', fl, -9, -6, 0)
loft(r, ((0,-5,0,7.4,6),(0,-1,0,5.4,4.4),(0,3.5,0,4,3.4)), 8, 'queen')
loft(ch, ((0,3,0,4,3.4),(0,9,0,5.4,4.2),(0,15,.9,7.4,5.6),(0,20,.2,9.6,4.6),(0,23.4,-.2,6,3.6),(0,25.4,0,2.5,2.4),(0,31,.4,2,2.1)), 8, 'queen')
loft(ch, ((0,18.6,.5,9.4,5.7),(0,21.4,.3,10.2,5.4)), 8, 'gilt')                                 # the edge of the dress, pale
for s in (-1, 1):                                                                        # two leaves of bark stand up from each shoulder
    for x, y, l, o in ((8.4,20.5,11,7.5),(6.2,22,13,3.4)): p = V((s*x, y, -2)); tip = V((s*(x+o), y+l, -3.5)); mid = p.lerp(tip, .5)+V((s*1.6,-.6,0)); quad(ch, [p+V((-s*2.6,0,1.4)), p+V((s*1.8,-1,-1)), mid+V((s*1.6,0,0)), mid+V((-s*1.4,.8,.8))] if s > 0 else [p+V((s*1.8,-1,-1)), p+V((-s*2.6,0,1.4)), mid+V((-s*1.4,.8,.8)), mid+V((s*1.6,0,0))], 'queen', (5, 6)); quad(ch, [mid+V((-s*1.4,.8,.8)), mid+V((s*1.6,0,0)), tip, tip] if s > 0 else [mid+V((s*1.6,0,0)), mid+V((-s*1.4,.8,.8)), tip, tip], 'queen', (4, 6))
loft(hd, ((0,29.6,2.2,1.1,1.5),(0,32,1,3.1,3.7),(0,36,.4,4.3,4.6),(0,40.5,0,4.6,4.8),(0,44.5,-.4,3.6,4),(0,46.4,-.6,1.4,1.6)), 8, 'mask')
loft(hd, ((0,41.4,-.1,5,5.2),(0,43.4,-.3,4.9,5.1)), 8, 'gilt')                                        # the band under the thorns
for s in (-1, 1):
    for z, m_, q in ((.10,'socket',((.35,36.6),(3.5,37.6),(3.7,40.0),(.5,38.5))),(.24,'lit',((.8,37.1),(3.0,37.9),(3.2,39.3),(1.0,38.1)))):
        f = [V((s*x, y, 4.75-.42*x+z)) for x, y in q]; quad(hd, f if s > 0 else [f[1], f[0], f[3], f[2]], m_, (4, 3))
for a, l, o in ((180,25,1.5),(128,20,4),(-128,20,4),(78,16,5.5),(-78,16,5.5),(36,9,3.5),(-36,9,3.5)):   # seven thorns: out, then up and in again like the arms of a lyre
    c, q = math.sin(math.radians(a)), math.cos(math.radians(a)); loft(hd, [(c*(4.4+o*math.sin(math.pi*u*.86)), 42.4+l*u, q*(4.6+o*math.sin(math.pi*u*.86)*.6)-.3-2*u*u, w, w) for u, w in ((0,1.75),(.36,1.35))], 4, 'queen', ph=.5); loft(hd, [(c*(4.4+o*math.sin(math.pi*u*.86)), 42.4+l*u, q*(4.6+o*math.sin(math.pi*u*.86)*.6)-.3-2*u*u, w, w) for u, w in ((.36,1.35),(.70,.72),(1,.02))], 4, 'thorn', ph=.5)
for s, a, f_, h_ in ((1, ar, fr, hr), (-1, al, fl, hl)):
    x = s*9; loft(a, ((x-s*.6,23.4,0,1.6,1.8),(x,21.4,0,3,3),(x,17,0,2.2,2.3),(x,7.4,0,1.7,1.8)), 6, 'queen'); loft(f_, ((x,8.6,0,1.8,1.9),(x,5,0,2.3,2.4),(x,-6.4,0,1.15,1.25)), 6, 'queen'); loft(f_, ((x,-3.4,0,2.3,2.4),(x,-5.6,0,1.9,2)), 6, 'gilt')
    loft(h_, ((x,-5.8,0,1.2,1.2),(x,-9,.2,2.3,1.4),(x,-11,.4,2,1.2)), 6, 'queen')
    for k in range(4): e = k-1.5; loft(h_, ((x+e*1.1,-10.6,.4,.75,.75),(x+e*1.7,-15.4,1.2,.6,.6),(x+e*2.0,-20.6+abs(e),.2,.02,.02)), 3, 'queen')
    loft(h_, ((x-s*2,-8.4,.6,.75,.75),(x-s*3.6,-13.6,1.8,.02,.02)), 3, 'queen')
finish(sys.argv[1], 'magic_kit_draft', 512)
# ---------------------------------------------------------------- the living briar, painted pixel by pixel
from PIL import Image
f = sys.argv[1]+'/magic_kit_draft.png'; im = Image.open(f).convert('RGBA'); assert im.crop((0, 352, 512, 512)).getbbox() is None, im.getbbox()
def put(a, x, y): im.paste(Image.fromarray(a.astype(np.uint8)), (x, y))
def bark(turn, n, rows, sd):
    """bark once round the vine, twice side by side: ropes of old wood that wander, black clefts between them, worn pale ridges, a scar here and there"""
    g = np.random.default_rng(sd); y, x = np.mgrid[0:rows, 0:turn]; w = turn/n; bend = w*.45*np.sin(y*.17+1)+w*.25*np.sin(y*.41+2); lane = ((x+bend)/w) % n; k = lane.astype(int) % n; q = lane % 1; lift = g.random(n)[k]*.22
    v = np.where(q < .22, .02, np.where(q < .40, .34, np.where(q < .72, .60, .44)))+lift*(q > .22); cut = (y+(g.random(n)*30)[k].astype(int)) % 17; v = np.where((cut == 0) & (q > .3), .10, np.where((cut == 1) & (q > .3), v+.20, v)); v = v+(g.random((rows, turn))-.5)*.10; v = np.where((noise(g, rows, turn, 6) > .84) & (q > .3), .93, v)
    a = np.full((rows, turn*2, 4), 255.); a[..., :3] = np.concatenate([BARK[(np.clip(v, 0, .999)*len(BARK)).astype(int)]]*2, 1); return a
put(bark(32, 5, 64, 3), 0, 384); put(bark(16, 3, 64, 5), 64, 384)
INK = np.array((8, 10, 16))
def shape(n, m, inside, color):
    a = np.zeros((m, n, 4)); y, x = np.mgrid[0:m, 0:n]; i = inside(x+.5, y+.5); p = np.pad(i, 1); edge = i & ~(p[:-2, 1:-1] & p[2:, 1:-1] & p[1:-1, :-2] & p[1:-1, 2:]); a[..., :3] = color(x, y); a[edge, :3] = INK; a[..., 3] = np.where(i, 255, 0); return a
# thorn, 12 x 20: broad foot below, hooked point above
hook = lambda y: 6+4.2*((20-y)/20)**2.2*1.0-1.2
put(shape(12, 20, lambda x, y: np.abs(x-hook(y)) < .5+4.6*(y/20)**.8, lambda x, y: BARK[np.clip((np.where(x+.5 < hook(y), 5.4, 3)+(6-y)*.14).astype(int), 1, 6)]), 136, 384)
def rose(ramp_, sd, whole):
    """seen from above: 24 px, a ragged round of petals, each with a pale lip and a dark root, turning inward"""
    g = np.random.default_rng(sd); y, x = np.mgrid[0:24, 0:24]; dx, dy = x-11.5, y-11.5; r = np.hypot(dx, dy); a = np.arctan2(dy, dx); v = np.full((24, 24), .02); who = np.zeros((24, 24), bool)
    for R0, n, o in (((11.4, 6, .2), (8.6, 5, .8)) if whole else ((11.4, 5, .1), (8, 4, .7), (4.6, 3, .2))):
        for k in range(n):
            c = o+math.tau*k/n; px, py = math.cos(c)*R0*.50, math.sin(c)*R0*.50; d = np.hypot(dx-px, dy-py)/(R0*.56); i = (d < 1) & (r < R0); out = r/R0
            v = np.where(i, np.where(d > .86, .05, np.where((out > .80) & (d <= .86), .93, .22+.50*out+(((x*2+y) % 5) == 0)*-.06)), v); who |= i
    if not whole: v = np.where(r < 2, .10, np.where(r < 3, .55, v))
    z = np.zeros((24, 24, 4)); z[..., :3] = ramp_[(np.clip(v, 0, .999)*6).astype(int)]; p = np.pad(who, 1); z[who & ~(p[:-2, 1:-1] & p[2:, 1:-1] & p[1:-1, :-2] & p[1:-1, 2:]), :3] = INK; z[..., 3] = np.where(who, 255, 0); return z
for i, q in enumerate((BLUE, RED)): put(rose(q, 1, True), 152+48*i, 384); put(rose(q, 2, False), 176+48*i, 384)
# leaf 12 x 16, petals 8 x 8, a clod of earth 12 x 12, broken ground 32 x 32
LEAF = ramp('0C1C1A 18382E 28563E 46804C 7CA85C')
put(shape(12, 16, lambda x, y: np.abs(x-6) < 5.6*np.sin(np.pi*np.clip((y/16)**.8, 0, 1))+((y.astype(int) % 3 == 0)*.9), lambda x, y: LEAF[np.where(np.abs(x-5.5) < 1, 4, np.where((y+np.abs(x-6)).astype(int) % 4 == 0, 1, np.where(x < 6, 3, 2)))]), 248, 384)
for i, q in enumerate((BLUE, RED)): put(shape(8, 8, lambda x, y: (np.abs(x-4) < 1.2+2.6*np.sin(np.pi*(y/8)**.7)), lambda x, y: q[np.clip(5-y//2, 1, 5)]), 260+8*i, 384)
EARTH = ramp('1C1410 34251A 4E3826 6A4E34 86663F A5834F'); g = np.random.default_rng(8)
n1 = g.random((12, 12)); put(shape(12, 12, lambda x, y: np.maximum(np.abs(x-6)*1.0, np.abs(y-6)*1.1)+(np.abs(x-6)+np.abs(y-6))*.28 < 6.6, lambda x, y: EARTH[np.clip((2.6+(5-y)*.22+n1[y, x]*1.8).astype(int), 0, 5)]), 280, 384)
a = np.full((32, 32, 4), 255.); a[..., :3] = EARTH[np.clip((np.kron(g.random((16, 16)), np.ones((2, 2)))*2.4+g.random((32, 32))*1.6).astype(int), 0, 4)]; put(a, 296, 384)
# the scarlet briar: the same bark and thorn in red; a thorn that has drunk blood
SCAR = ramp('12040A 2C0810 520E1C 7C1828 A82C38 D25450 F0A48C'); keep = BARK.copy(); BARK[:] = SCAR; put(bark(32, 5, 64, 3), 328, 384); put(bark(16, 3, 64, 5), 392, 384)
put(shape(12, 20, lambda x, y: np.abs(x-hook(y)) < .5+4.6*(y/20)**.8, lambda x, y: BARK[np.clip((np.where(x+.5 < hook(y), 5.4, 3)+(6-y)*.14).astype(int), 1, 6)]), 136, 408); BARK[:] = keep
put(shape(12, 20, lambda x, y: np.abs(x-hook(y)) < .5+4.6*(y/20)**.8, lambda x, y: np.where((y < 9+2*(x % 3 == 0))[..., None], SCAR[np.clip((np.where(x+.5 < hook(y), 4.6, 2.6)).astype(int), 1, 6)], BARK[np.clip((np.where(x+.5 < hook(y), 5.4, 3)+(6-y)*.14).astype(int), 1, 6)])), 152, 410)
# single petals for roses with a depth of their own, the turned-in heart, and the plain wild rose of the hedges
DEEP = ramp('140206 300410 560A1A 7E1022 A21A2C C8443F'); NIGHT = ramp('060A22 0B1848 14307E 1E4EB4 3478DC 7CBCF6')
def petal_(q, sd):
    g = np.random.default_rng(sd); lob = 1+.5*np.sin(np.arange(20)*.9)
    return shape(14, 16, lambda x, y: (np.abs(x-7) < 6.9*np.clip((18-y)/9, .45, 1)**.8) & (y > .3+3.4*(np.abs(x-7)/7)**2.4+(np.abs(x-9) < 1)*.8), lambda x, y: q[np.clip((4.9-y*.30-(np.abs(x-6.5) < .8)*.7+((x+y*2) % 5 == 0)*-.6+(y < 3)*.7).astype(int), 0, 5)])
def heart_(q):
    y, x = np.mgrid[0:12, 0:12]; d = np.hypot(x-5.5, y-5.5); a = np.arctan2(y-5.5, x-5.5); v = ((d*.55-a/6.2832) % 1); z = np.zeros((12, 12, 4)); z[..., :3] = q[np.where(v < .28, 0, np.where(v < .7, 2, 3)) + (d > 4.4)]; z[..., 3] = np.where(d < 5.9, 255, 0); return z
for i, q in enumerate((NIGHT, DEEP)):
    p = petal_(q, i); e = (p[..., 3] > 0) & (p[..., :3].sum(-1) == INK.sum()); p[e, :3] = q[0]; put(p, 176+16*i, 412); put(heart_(q), 208+14*i, 412)
WILD = ramp('6E3A4C B07484 DDA9AE F2D0CC FFF1EA')
def wild(whole):
    y, x = np.mgrid[0:18, 0:18]; dx, dy = x-8.5, y-8.5; d = np.hypot(dx, dy); a = (np.arctan2(dy, dx)/6.2832*5+5.25) % 1; b = np.abs(a-.5); R = 8.8-5.6*np.clip(b-.30, 0, 1)*2.2-np.where(b < .07, 1.1, 0); i = d < R; v = np.where(d > R-1.2, 3, np.where(d < 4, 2, 4))-(b > .40)*2; z = np.zeros((18, 18, 4)); z[..., :3] = WILD[np.clip(v, 0, 4)]; c = d < 2.9; z[c, :3] = np.where(((x+y) % 2 == 0)[c][:, None], (240, 200, 84), (176, 120, 40)); z[d < 1.1, :3] = (110, 140, 60); z[..., 3] = np.where(i | c, 255, 0); return z
put(wild(True), 238, 410)
# one pleat of the Empress's gown, 32 x 60: long leaves laid over each other, dark in the fold, pale on the ridge
g = np.random.default_rng(31); y, x = np.mgrid[0:60, 0:32]; LV = ramp('0E1C1A 183028 264A38 386648 548458 80A870 B4CE90'); q = 1-np.abs(x-15.5)/16; row = (y+np.abs((x % 16)-7.5)*1.1+8*((x//16) % 2)) % 15; v = .10+.52*q**.8+.20*(row < 2)-.22*((row >= 2) & (row < 3.4))+(g.random((60, 32))-.5)*.08-.12*(np.abs((x % 16)-7.5) < .6); v = v+.16*(y > 55); a = np.full((60, 32, 4), 255.); a[..., :3] = LV[(np.clip(v, 0, .999)*len(LV)).astype(int)]; put(a, 0, 450)
# the living briar of Charlotte's own pages: smooth, lime, lit from inside: a dark groove, a pale ridge, a joint now and then; and its thorn
LIVE = ramp('1C2E06 3C5A0A 6A8A12 A2BC1C D0DE36 F4F88C')
def live(turn, rows, sd):
    g = np.random.default_rng(sd); y, x = np.mgrid[0:rows, 0:turn]; w = turn/2; q = (x+1.6*np.sin(y*math.tau/rows*2)) % w/w; v = np.where(q < .10, .22, np.where(q < .30, .52, np.where(q < .58, .68, np.where(q < .80, .92, .60))))
    grain = np.kron(g.random((rows//8+1, turn)), np.ones((8, 1)))[:rows]; v = np.where(grain > .86, v+.16, np.where(grain < .12, v-.16, v))
    a = np.full((rows, turn*2, 4), 255.); a[..., :3] = np.concatenate([LIVE[(np.clip(v, 0, .999)*6).astype(int)]]*2, 1); return a
put(live(32, 62, 3), 40, 449); put(live(16, 62, 5), 104, 449)
put(shape(12, 20, lambda x, y: np.abs(x-hook(y)) < .5+4.6*(y/20)**.8, lambda x, y: LIVE[np.clip((np.where(x+.5 < hook(y), 4.6, 2.4)+(6-y)*.10).astype(int), 1, 5)]), 140, 450)
im.paste(Image.open(sys.argv[1]+'/../tex/skin_steve.png').convert('RGBA'), (448, 448)); im.paste((255,)*4, (440, 448, 447, 455)); im.save(f)
im.crop((0, 384, 440, 448)).resize((1760, 256), 0).save(sys.argv[1]+'/sprites.png'); im.crop((0, 0, 512, 352)).resize((1024, 704), 0).save(sys.argv[1]+'/sheet.png')
