from PIL import Image
f = sys.argv[1]+'/magic_kit_draft.png'; im = Image.open(f).convert('RGBA'); print('models end', im.getbbox()); a = np.array(im).astype(float); g = np.random.default_rng(3); a[..., 3] = np.where(a[..., 3] > 0, 150+105*g.random(a.shape[:2])**.6, 0); im = Image.fromarray(a.astype(np.uint8)); assert im.getbbox()[3] < 180   # the coat falls apart hair by hair when a beast goes
VIO = '05030A 0B0716 150D26 23153E 38215F 573390 8354C6 B68CF0'
def put(a, x, y): im.paste(Image.fromarray(np.clip(a, 0, 255).astype(np.uint8)), (x, y))
def strands(n, many, salt, long=(.4, 1.1), thick=(1.0, 3.2), sway=2.2):
    """many hairs that run along y and repeat at every edge: height 0..1 (what stays longest), brightness 0..1"""
    g = np.random.default_rng(salt); H = np.zeros((n, n)); B = np.zeros((n, n))
    for i in range(many):
        X, Y, L, w, p, k = g.random()*n, g.random()*n, n*(long[0]+(long[1]-long[0])*g.random()), thick[0]+(thick[1]-thick[0])*g.random()**2, g.random()*6.3, .35+.65*g.random(); bb = g.random()
        for j in range(int(L)):
            q = j/L; ww = w*np.sin(math.pi*(.04+.92*q))**.7*(1-.5*q); cx = X+sway*math.sin(p+j*TAU_/n); 
            for d in range(-int(ww)-1, int(ww)+2):
                if abs(d) > ww: continue
                yy, xx = int(Y-j) % n, int(cx+d) % n; h = k*(1-.5*abs(d)/max(ww, .5))
                if h > H[yy, xx]: H[yy, xx] = h; B[yy, xx] = bb*.6+.4*(d < 0)
    return equal(H+g.random((n, n))*1e-3), B
TAU_ = 2*math.pi
# the aura 64 x 64, twice each way: hair of darkness that streams along v. 0,384
H, S = strands(64, 90, 5); v = .10+.46*S*H+.20*(fbm(64, 8, 6)-.5); put(tile2(rgba(pick(VIO, v), .12+.88*H)), 128, 384)
# the same hair lit through: the pale rim that lies under it. 128,384
put(tile2(rgba(pick('38215F 573390 8354C6 B68CF0 E6D4FF', .2+.8*S), .12+.88*H)), 0, 384)
# six locks 24 x 64, root below, a full brush that only splits near its tip. 0,256
for i in range(6):
    g = np.random.default_rng(20+i); y, x = np.mgrid[0:64, 0:24].astype(float); A = np.zeros((64, 24)); D = np.zeros((64, 24)); lean = g.normal(0, 2.5)
    for j in range(6):
        o = (j-2.5)/2.5; L = (.80, .92, 1.0, .88, .97, .72)[(j+i) % 6]; q = (1-(y+.5)/64)/L; mid = 11.5+o*(5.2+3.0*np.sin(q*2.4))+lean*q**2; half = (6.4-1.6*abs(o))*np.clip(1-q, 0, 1)**.7; d = (x-mid)/np.maximum(half, .01); ok = (np.abs(d) < 1) & (half > .35); h = np.clip(.55+.40*(1-np.abs(d))-.1*abs(o), 0, 1); t_ = .18+.18*g.random()+.12*(d < 0)+.34*(d < -.62)+.24*q; new = ok & (h > A); D[new] = t_[new]; A = np.where(new, h, A)
    st = g.random((16, 24))[(y//4).astype(int), x.astype(int)]; put(rgba(pick(VIO, D+(st-.5)*.14), A), i*26, 256)
# the stroke of a claw 128 x 40: runs from left (thin) over a full belly to a hooked end; black inside, a hot pale line on the outer edge, hairs of aura torn off the inner one. 160,256
y, x = np.mgrid[0:40, 0:128].astype(float); u = (x+.5)/128; g = np.random.default_rng(7); body = 15*np.sin(math.pi*np.clip(u, 0, 1)**.72)**.8; r = g.random(128); hair = np.convolve(np.tile(r, 3), np.ones(3)/3, 'same')[128:256]; tear = np.repeat(g.random(43), 3)[:128]; low = body*(.62+.95*tear*hair**.5)
d = y-6; A = np.where((d >= 0) & (d <= low) & (body > .6), 1-.72*np.clip(d/np.maximum(low, .1), 0, 1), 0); V_ = np.where(d < 1.0, .99, np.where(d < 2.2, .84, np.where(d < 3.6, .62, .34+.26*((x+3*np.sin(y*.4)) % 7 < 1.6)*(d/np.maximum(low, 1) > .35)))); put(rgba(pick(VIO+' F4EAFF', V_), A), 160, 256)
# torn ground: three furrows of a claw, 96 x 96. 256,384
n = 96; y, x = np.mgrid[0:n, 0:n].astype(float); A = np.zeros((n, n)); col = np.zeros((n, n, 3)); N = fbm(n, 5, 8); N2 = fbm(n, 9, 14, 2)
for j, (X, a0, a1) in enumerate(((24, 10, 80), (47, 3, 93), (70, 14, 86))):
    q = np.clip((y-a0)/(a1-a0), 0, 1); half = 8.2*np.sin(math.pi*q**.8)**.7+3*(N-.5); d = np.abs(x-X-7*np.sin(q*2.2+j)+3); inn = (d < half) & (y > a0) & (y < a1); rim = (d < half+3.2*N2+.6) & (y > a0-2) & (y < a1+2)
    col[rim & ~inn & (A < .9)] = c('6B4A32'); A = np.where(rim & (A < .5), .30+.3*N, A); deep = d/np.maximum(half, .1); cc = pick('0A0512 150C1C 2A1A22 442C28', deep*.9+.2*(N-.5)); col[inn] = cc[inn]; A = np.where(inn, .98-.55*np.clip(deep, 0, 1), A); lo = inn & (deep < .16) & (q > .2) & (q < .8); col[lo] = c('5A2FA0')
put(rgba(col, A), 256, 384)
# black pool of the aura on the ground, combed outward, 96 x 96. 352,384
X = x-47.5; Y = y-47.5; r2 = np.hypot(X, Y)/47.5; an = np.arctan2(Y, X); ray = .5+.14*(fbm(96, 6, 7)-.5)+.07*np.sin(an*13)+.9*(fbm(96, 22, 6)-.5); hi = np.clip((.55+.75*ray-r2)*2.0+.5*(N-.5), 0, 1)*(r2 < .985); V_ = .06+.30*(fbm(96, 16, 12)[((an+math.pi)*192/6.284).astype(int) % 96, (r2*20).astype(int)] > .7)+.10*r2; put(rgba(pick(VIO, V_), hi), 352, 384)
# the magic circle 128 x 128: two rings, notches like teeth, a horned star, an eye in the middle; pale light. 0,128 .. drawn with a light tone
n = 128; y, x = np.mgrid[0:n, 0:n]; X = (x-63.5)/63.5; Y = (63.5-y)/63.5; r = np.hypot(X, Y); an = np.arctan2(Y, X); D = np.minimum(np.abs(r-.95)-.018, np.abs(r-.74)-.012)
def seg(ax, ay, bx, by, w0, w1):
    global D
    k = np.clip(((X-ax)*(bx-ax)+(Y-ay)*(by-ay))/((bx-ax)**2+(by-ay)**2), 0, 1); D = np.minimum(D, np.hypot(X-ax-k*(bx-ax), Y-ay-k*(by-ay))-(w0+(w1-w0)*k))
P = [(.74*math.cos(math.pi/2+k*TAU_/6), .74*math.sin(math.pi/2+k*TAU_/6)) for k in range(6)]
for k in range(6): seg(*P[k], *P[(k+2) % 6], .012, .012); q = math.pi/2+k*TAU_/6; D = np.minimum(D, np.abs(np.hypot(X-.845*math.cos(q+.52), Y-.845*math.sin(q+.52))-.055)-.010)
g = np.random.default_rng(31)
for k in range(48):
    q = k*TAU_/48; 
    if k % 8 in (3, 4, 5): continue
    l = .045+.075*g.random(); seg(.80*math.cos(q), .80*math.sin(q), (.80+l)*math.cos(q+.03), (.80+l)*math.sin(q+.03), .012, .008); 
    if k % 2: seg((.80+l)*math.cos(q+.03), (.80+l)*math.sin(q+.03), (.79+l)*math.cos(q-.05), (.79+l)*math.sin(q-.05), .008, .008)
e = np.abs(np.hypot(X, (np.abs(Y)+.20))-.36)-.014; D = np.minimum(D, np.where(np.abs(X) < .32, e, 9)); D = np.minimum(D, np.maximum(np.abs(X)*2.6+np.abs(Y)-.13, -9)*.5)
A = np.clip(-D/.012+1, 0, 1)*(.55+.45*fbm(128, 4, 16)); col = pick('6A3AB0 A070E8 E2CCFF FFFFFF', np.clip(-D/.02+.45, 0, 1)); put(rgba(col, A*(A > .3)), 384, 256)
# scales 64 x 64, two times: shingles that lie over each other, slate and violet, one edge lit. 0,192? -> 256,256 block is used by circle, so 256,300
n = 64; y, x = np.mgrid[0:n, 0:n]; row = y//8; X = (x+4*(row % 2)) % 8; yy = y % 8; cell = ((x+4*(row % 2)) % 64)//8; g = np.random.default_rng(12); tone = g.random((8, 8))[row, cell]; dd = np.hypot((X-3.5)/4.2, (yy-1.0)/6.6); v = .34+.30*tone-.42*(dd > 1)+.26*((dd > .72) & (dd <= 1))+.06*(X < 3); put(tile2(rgba(pick('07060F 100F20 1C1E3A 2D3156 454B7A 6A72A8 A2A8DC', v), .5+.5*g.random((n, n)))), 448, 384) if False else None
SC = rgba(pick('07060F 100F20 1C1E3A 2D3156 454B7A 6A72A8 A2A8DC', v), .5+.5*g.random((n, n))); put(SC[:, :], 256, 304); put(SC[:, :], 320, 304)
# one great scale 24 x 32 (hanging, point below). 160,300
n, h = 24, 32; y, x = np.mgrid[0:h, 0:n]; q = (y+.5)/h; half = 11.4*np.sqrt(np.clip(1-((q-.36)/.66)**2, 0, 1)); half = np.where(q < .36, 11.4, half); d = np.abs(x-11.5); ok = d < half; v = .30+.34*(1-q)+.20*(d < 1)-.14*(d/12)+.30*((half-d < 1.8) & (q > .2))+.10*(fbm(32, 6, 6)[:h, :n]-.5); put(rgba(pick('0A0814 15142A 24274A 383E6C 565E98 8A92CE CCD2FF', v), ok*(.6+.4*g.random((h, n)))), 160, 300)
# a quill 8 x 64: black root, bands, white point (above). 188,300 ; a thorn of bone 8 x 24. 200,300 ; drop 8 x 8 211,300 ; plain white 384,384?
y, x = np.mgrid[0:64, 0:8]; q = 1-(y+.5)/64; v = np.where(q > .80, .97, np.where(((q*9).astype(int) % 2) == 0, .16, .74))+.10*(x < 3)-.10*(x > 5); put(rgba(pick('0E0818 241638 4A3462 8A7690 C4B4B4 EEE4D4 FFFFFF', v), np.ones((64, 8))), 188, 300)
y, x = np.mgrid[0:24, 0:8]; q = 1-(y+.5)/24; ok = np.abs(x-3.5) < 4.2*(1-q)**.7; v = .35+.45*q+.18*(x < 3)-.16*(x > 5); put(rgba(pick('3E3248 6E6070 A4978E D2C8B2 F4EEDA', v), ok*1.), 200, 300)
y, x = np.mgrid[0:8, 0:8]; d = np.hypot(x-3.5, y-3.5); a = np.zeros((8, 8, 4)); a[d < 4] = (*c('2A0816'), 255); a[d < 3] = (*c('7A1430'), 255); a[(d < 1.6) & (y < 4)] = (*c('D85A70'), 255); put(a, 212, 300)
a = np.zeros((8, 8, 4)); d = np.abs(x-3.5)+np.abs(y-3.5); a[d < 4.1] = (*c('6A3AB0'), 255); a[d < 3.1] = (*c('B68CF0'), 255); a[d < 1.6] = (*c('FFFFFF'), 255); put(a, 224, 300)
im.paste((255,)*4, (236, 300, 244, 308)); im.save(f)
bg = Image.new('RGBA', im.size, (120, 150, 110, 255)); bg.alpha_composite(im); bg.resize((1024, 1024), 0).save('tmp/s.png')
