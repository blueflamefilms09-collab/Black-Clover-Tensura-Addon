import sys, math; sys.path.insert(0, __file__.rsplit('/', 1)[0]); from pic import *
def put(a, x, y): im.paste(Image.fromarray(np.clip(a, 0, 255).astype(np.uint8)), (x, y))
W = np.array([255., 255, 255]); TAU_ = 2*math.pi
# soul flame: the glow (white, coloured when drawn) 0,384 and the pale body over it 128,384
H = licks(64, 60, 5, (9, 26), .35); put(tile2(rgba(W, .6+.4*H)), 0, 384)
S = fbm(64, 9, 4); put(tile2(rgba(pick('0C5866 127C86 1FA6A6 3CC8B8 7CE8D2 E0FFF6', .04+.60*H+.45*(S-.4)), H)), 128, 384)
# the sweep of the scythe 128 x 40 at 160,256
y, x = np.mgrid[0:40, 0:128].astype(float); u = (x+.5)/128; g = np.random.default_rng(7); body = 16*np.sin(math.pi*np.clip(u, 0, 1)**.72)**.8; tear = np.repeat(g.random(43), 3)[:128]; low = body*(.55+.8*tear)
d = y-6; A = np.where((d >= 0) & (d <= low) & (body > .6), 1-.72*np.clip(d/np.maximum(low, .1), 0, 1), 0); V_ = np.where(d < 1.6, .99, np.where(d < 3.4, .84, np.where(d < 7, .60, .36))); put(rgba(pick('0E5868 1C8C92 2FBBB2 84E8D2 DCFFF4 FFFFFF', V_), A), 160, 256)
# cracks the soul fire leaves 96 x 96 at 256,384, and the pale pool 96 x 96 at 352,384
n = 96; y, x = np.mgrid[0:n, 0:n]; X = x-47.5; Y = y-47.5; r = np.hypot(X, Y)/47.5; an = np.arctan2(Y, X); N = fbm(96, 3, 6); M_ = np.abs(fbm(96, 8, 7)-.5)
crack = (M_ < .045) & (r < .9-.3*N); edge = (M_ < .10) & (r < .8-.3*N); col = np.zeros((n, n, 3)); col[:] = c('08303C'); col[crack] = c('7CF0D8'); A = np.where(crack, 1., np.where(edge, .8, np.where(r < .55*N+.18, .55, 0))); put(rgba(col, A), 256, 384)
ray = .5+.3*(fbm(96, 6, 7)-.5)+.08*np.sin(an*9)+.9*(fbm(96, 22, 6)-.5); hi = np.clip((.5+.7*ray-r)*2.2, 0, 1)*(r < .985); put(rgba(pick('06202C 0A3440 0E4A56 14626C 1C8C92', fbm(96, 16, 8)*.55+.45*r), hi*.92), 352, 384)
# the circle of the soul 128 x 128 at 384,256: two rings, small notches, a triple knot and a hollow face
n = 128; y, x = np.mgrid[0:n, 0:n]; X = (x-63.5)/63.5; Y = (63.5-y)/63.5; r = np.hypot(X, Y); an = np.arctan2(Y, X); D = np.minimum(np.abs(r-.95)-.018, np.abs(r-.76)-.012)
D = np.minimum(D, np.where(np.abs(np.sin(an*12)) < .28, np.maximum(.79-r, r-.92), 9))
for k in range(3): q = math.pi/2+k*TAU_/3; D = np.minimum(D, np.abs(np.hypot(X-.30*math.cos(q), Y-.30*math.sin(q))-.44)-.012)
for sx in (-1, 1): D = np.minimum(D, np.hypot((X-sx*.085)*1.3, Y-.05)-.075)
D = np.minimum(D, np.hypot(X*1.4, Y+.13)-.075)
A = np.clip(-D/.012+1, 0, 1)*(.6+.4*fbm(128, 4, 16)); put(rgba(pick('C8E8E4 E8FFF8 FFFFFF', np.clip(-D/.02+.45, 0, 1)), A*(A > .3)), 384, 256)
put(rgba(W, np.ones((12, 12))), 232, 296)                                            # plain white
y, x = np.mgrid[0:8, 0:8]; d = np.abs(x-3.5)+np.abs(y-3.5); a = np.zeros((8, 8, 4)); a[d < 4.1] = (*c('2FBBB2'), 255); a[d < 2.6] = (*c('E8FFF8'), 255); put(a, 330, 336)   # a spark of soul
im.save(f); print('pictures', im.size)
