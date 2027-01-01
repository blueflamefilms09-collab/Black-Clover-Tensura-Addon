"""Iron Magic figures (own designs, cube built, Minecraft-like black forged iron): spike, arm casing, gauntlet, scraps, sword, cuff, cannonball, temple bell with its guardian, anvil, hammer, lodestone and the iron war god.
Run: bv/bin/python -W ignore models.py out     Flying things point to +z; standing things stand on y 0 with their front to +z."""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.0

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['iron'] = ramp('0E1118 171C26 222936 2F3848 3E495C 56627A')          # black forged iron
R['band'] = ramp('252D3A 36404F 4C586A 67758A 8796AC B4C2D6')          # worked iron, edges
R['edge'] = ramp('45516A 6A7A94 93A6C0 BDCCE0 E2ECF8 FFFFFF')          # ground edges of blades
R['hot'] = ramp('5E1004 A0260A E0500E FF8420 FFC052 FFF0C0')           # red hot
R['rust'] = ramp('2C130A 4A2210 6E3614 94501C BC7430 DE9E50')          # rust
R['hide'] = ramp('140C08 24160E 382216 4E3020 68422C')                 # grip

plain = L.paint
def paint(f, light):
    m = f['mat']
    if m not in ('iron', 'band', 'edge', 'hot', 'rust', 'hide'): return plain(f, light)
    h, w = light.shape; g = seed(f['id']); art = f['art']; y, x = np.mgrid[0:h, 0:w]; up = h - 1 - y
    two = np.kron(g.random((h // 2 + 1, w // 2 + 1)), np.ones((2, 2)))[:h, :w]
    dent = noise(g, h, w, 4)
    v = .46 + (two - .5) * .24 + (dent - .5) * .34 + (g.random((h, w)) - .5) * .08
    v += .10 * (((x - y) % 13 < 2) & (dent > .5))                       # hammer strokes
    v += .34 * ((y < 1) | (x < 1)) - .30 * ((up < 1) | (x > w - 2)) + .08 * ((y == 1) & (h > 5))
    if art == 'rivet' and min(h, w) >= 7:
        ys = [2, h - 4] if h >= 12 else [h // 2 - 1]
        xs = list(range(2, max(3, w - 5), 10)) + [w - 4]
        for a in ys:
            for b in xs:
                v[a:a + 2, b:b + 2] = .84; v[a, b] = 1.0; v[a + 2:a + 3, b + 1:b + 3] = .06
    if art == 'ridge': v += .30 * (np.abs(x - (w - 1) / 2) < 1) - .12 * (np.abs(x - (w - 1) / 2 - 2) < 1)
    if art == 'grooves': v += .24 * (y % 5 == 0) - .30 * (y % 5 == 4)
    if art == 'wrap': a = (x + y) % 6; v += .26 * (a < 2) - .24 * (a > 4)
    if m == 'hot':
        n = noise(g, h, w, 5); v = .62 + (two - .5) * .3 + (n - .5) * .5 - .34 * (n < .24) + .16 * ((y < 1) | (x < 1)); light = light * 0 + .6
    if m == 'rust':
        n = noise(g, h, w, 5); c = noise(g, h, w, 3); v = .50 + (two - .5) * .42 + (n - .5) * .55 - .28 * (c < .2) + .16 * (c > .78) + .18 * ((y < 1) | (x < 1)) - .2 * ((up < 1) | (x > w - 2))
    ramp_ = R[m]; k = np.clip(v + (light - .5) * .75, 0, .999) * len(ramp_); out = ramp_[k.astype(int)].copy()
    if art == 'scorch':                      # iron with a red heat creeping in from the front edge
        t = np.clip((noise(g, h, w, 4) * .9 + (1 - up / max(1, h - 1)) * .9 - 1.0) * 2.2, 0, 1)
        out = out * (1 - t[..., None]) + R['hot'][np.clip((t * 5).astype(int), 0, 5)] * t[..., None]
    if art == 'rusty':
        t = (noise(g, h, w, 6) > .56) | (noise(g, h, w, 3) > .74); out[t] = R['rust'][np.clip(((two[t] * .7 + light[t] * .6) * 4).astype(int), 0, 5)]
    return np.clip(out, 0, 255)
L.paint = paint

def cube(b, x, y, z, w, h, d, mat, art=None, rot=(0, 0, 0), at=None): box(b, x, y - h / 2, z, w, h, d, mat, rot=rot, at=at, art=art)      # y = middle
def octa(b, z, r, long_, mat, art=None, x=0, y=0):
    """a short eight sided drum on the z axis: two square bars turned against each other"""
    cube(b, x, y, z, r * 1.86, r * 1.86, long_, mat, art, rot=(0, 0, 0)); cube(b, x, y, z, r * 1.62, r * 1.62, long_ * .94, mat, art, rot=(0, 0, 45))

# ---------------------------------------------------------------- Iron Strike: a forged spike, point to +z, 44 long
model('iron_spike'); s = bone('spike', -1, 0, 0, 0)
cube(s, 0, 0, -6, 5.4, 5.4, 20, 'iron', 'wrap', rot=(0, 0, 45))
cube(s, 0, 0, -17.5, 8.4, 8.4, 4, 'band', 'rivet'); cube(s, 0, 0, -21, 5, 5, 3, 'iron')
cube(s, 0, 0, 5.5, 9, 9, 3.4, 'band', 'rivet', rot=(0, 0, 45))
for i, (w, l) in enumerate(((7.4, 8), (6, 6), (4.6, 5), (3.2, 4), (1.8, 3.4), (.8, 2.6))):
    z = 7 + sum((8, 6, 5, 4, 3.4, 2.6)[:i])
    cube(s, 0, 0, z + l / 2, w, w, l, 'iron' if i < 2 else 'hot', 'scorch' if i == 1 else None, rot=(0, 0, 45))
for a in (-1, 1):                                                        # barbs swept back
    cube(s, a * 4.6, 0, 6, 1.6, 2.6, 10, 'band', rot=(0, -a * 24, 0)); cube(s, 0, a * 4.6, 6, 2.6, 1.6, 10, 'band', rot=(a * 24, 0, 0))

# ---------------------------------------------------------------- Iron Bullet: the casing that was round the arm, nose to +z
model('iron_casing'); c = bone('casing', -1, 0, 0, 0)
octa(c, -12, 9.6, 4, 'band', 'rivet'); octa(c, -6, 8.6, 9, 'iron', 'rivet'); octa(c, 0, 9.4, 3, 'band', 'rivet'); octa(c, 6, 8.6, 9, 'iron', 'ridge'); octa(c, 12, 9.2, 3, 'band', 'rivet')
for z, r, l in ((15.5, 7.6, 4), (19, 6, 3.2), (22, 4.4, 3), (24.6, 2.8, 2.6), (26.8, 1.4, 2)): octa(c, z, r, l, 'iron', 'scorch' if z > 18 else None)
octa(c, -14.6, 6.4, 1.6, 'hot')
for a in range(4):
    t = math.radians(a * 90); cube(c, math.cos(t) * 10.4, math.sin(t) * 10.4, -9, 2.4, 2.4, 13, 'band', 'rivet', rot=(0, 0, a * 90))      # the clamps that held the arm
    cube(c, math.cos(t) * 9.6, math.sin(t) * 9.6, 4, 1.2, 1.2, 9, 'hot', rot=(0, 0, a * 90))

# ---------------------------------------------------------------- a forged gauntlet fist, knuckles to +z, 16 wide
model('iron_gauntlet'); f = bone('fist', -1, 0, 0, 0)
cube(f, 0, .5, -1.6, 15, 10, 7, 'iron', 'rivet')
for i, x in enumerate((-6.3, -2.1, 2.1, 6.3)):                                  # four curled fingers with air between them, a spike on each knuckle
    out = (0, 1.2, .8, -.4)[i]
    cube(f, x, 4.2, 3.6 + out, 3.3, 4.2, 6.6, 'iron'); cube(f, x, .4, 6.4 + out, 3.3, 4.4, 3.2, 'iron', 'grooves'); cube(f, x, -3.4, 4.2 + out, 3.3, 3.2, 4.6, 'band')
    cube(f, x, 3.4, 7.4 + out, 2.6, 2.2, 1.4, 'hot'); cube(f, x, 5.4, 7.6 + out, 1.7, 1.7, 3.6, 'edge', rot=(0, 0, 45))
    cube(f, x, 7, 1.6, 3, 1.6, 3.4, 'band')
cube(f, -8.8, -2.8, 2.6, 3.8, 4.4, 8, 'iron', rot=(0, 18, 0)); cube(f, -6.4, -4.4, 7.4, 6, 3.4, 3.2, 'band', rot=(0, -12, 0))       # the thumb, wrapped across the front
cube(f, 0, 6, -2.6, 10, 1.8, 5, 'band', 'rivet')
cube(f, 0, 0, -7, 9.6, 7.6, 4, 'band', 'grooves'); cube(f, 0, 0, -11.4, 12, 9.6, 5, 'iron', 'rivet'); cube(f, 0, 0, -15, 15, 12, 2.6, 'band', 'rivet'); cube(f, 0, 0, -16.6, 11, 8.4, .8, 'hot')

# ---------------------------------------------------------------- loose scraps, one joint each, round 0
model('iron_bits'); J = [bone('p%d' % i, -1, 0, 0, 0) for i in range(9)]
cube(J[0], 0, 0, 0, 9, 3.4, 5, 'iron', rot=(10, 20, 24)); cube(J[0], 4, 1.6, 0, 5, 2.4, 3, 'band', rot=(0, 30, 55)); cube(J[0], -4, -1, 1, 4, 2, 3, 'hot', rot=(0, 0, -20))       # shards
cube(J[1], 0, 0, 0, 4, 12, 2.6, 'iron', rot=(0, 0, 32)); cube(J[1], -3, 4.4, 0, 3, 6, 2, 'edge', rot=(0, 0, 58))
cube(J[2], 0, 0, 0, 7, 7, 6, 'iron', rot=(24, 38, 12)); cube(J[2], 2.6, 2.6, 1, 4, 4, 4, 'hot', rot=(0, 20, 45))
cube(J[3], 0, 0, 0, 12, 4, 2.4, 'band', rot=(0, 0, -18)); cube(J[3], 4, 3.4, 0, 3, 5, 2.2, 'iron', rot=(0, 0, 26))
cube(J[4], 0, 0, 0, 14, 14, 3, 'iron', 'rivet')                                                                    # a plate
cube(J[5], 0, 0, 0, 2, 2, 12, 'band'); cube(J[5], 0, 0, -6.6, 4.4, 4.4, 1.6, 'iron')                             # a nail, point +z
cube(J[6], 0, 0, 0, 4, 11, 2.4, 'rust', rot=(0, 0, -28)); cube(J[6], 2.4, 3, 0, 4, 4, 2, 'rust', rot=(0, 0, 40))     # rust flake
cube(J[7], 0, 0, 0, 16, 2.2, 14, 'rust'); cube(J[7], 3, 1.4, -2, 8, 1.6, 7, 'rust', rot=(0, 30, 0))                 # a rusted crust plate
cube(J[8], 0, 0, 0, 1.2, 1.2, 8, 'edge', rot=(0, 0, 45))                                                             # a filing

# ---------------------------------------------------------------- a forged sword, point to +z, 46 long
model('iron_sword'); s = bone('sword', -1, 0, 0, 0)
cube(s, 0, 0, -18, 4.4, 4.4, 4, 'band', 'rivet'); cube(s, 0, 0, -12, 2.6, 2.6, 9, 'hide', 'wrap'); cube(s, 0, 0, -6.4, 14, 3.6, 2.8, 'iron', 'rivet')
for a in (-1, 1): cube(s, a * 8, 0, -5, 2.6, 2.8, 3.4, 'band', rot=(0, -a * 35, 0))
cube(s, 0, 0, 7, 6.4, 1.8, 24, 'iron'); cube(s, 0, 0, 7, 1.6, 2.2, 22, 'band')
for a in (-1, 1): cube(s, a * 3.6, 0, 7, .9, 1.0, 24, 'edge')
for i, (w, l) in enumerate(((5.6, 2.4), (4, 2.2), (2.6, 2), (1.2, 2))): cube(s, 0, 0, 19 + 2.2 * i + l / 2, w, 1.6, l, 'hot' if i > 0 else 'edge')

# ---------------------------------------------------------------- a shackle: two halves of a heavy cuff lying level round 0, radius 9
model('iron_cuff'); A, B_ = bone('left', -1, 0, 0, -10), bone('right', -1, 0, 0, -10)
for k in range(8):
    a = math.radians(22.5 + 45 * k); x, z = math.sin(a) * 9.4, math.cos(a) * 9.4; j = A if x < 0 else B_
    cube(j, x, 0, z, 8.2, 5, 3.4, 'iron', 'rivet', rot=(0, 22.5 + 45 * k, 0)); cube(j, x * 1.06, 2.8, z * 1.06, 8, 1.2, 3, 'band', rot=(0, 22.5 + 45 * k, 0)); cube(j, x * 1.06, -2.8, z * 1.06, 8, 1.2, 3, 'band', rot=(0, 22.5 + 45 * k, 0))
cube(A, -1.8, 0, -11.6, 3.6, 7, 3, 'band', 'rivet'); cube(B_, 1.8, 0, -11.6, 3.6, 7, 3, 'band', 'rivet')
cube(B_, 0, 0, 11.6, 5, 4, 4, 'band'); cube(B_, 0, 0, 14.4, 2.4, 2.4, 3, 'hot')

# ---------------------------------------------------------------- the cannonball of the charge: radius 14
model('iron_ball'); b = bone('ball', -1, 0, 0, 0)
cube(b, 0, 0, 0, 19, 19, 19, 'iron', 'rivet')
for ax in range(3):
    for s_ in (-1, 1):
        d = [0, 0, 0]; d[ax] = s_ * 11; wh = [15, 15, 15]; wh[ax] = 4
        cube(b, *d, *wh, 'iron', 'rivet')
        d[ax] = s_ * 14; wh = [8, 8, 8]; wh[ax] = 3; cube(b, *d, *wh, 'band', 'rivet')
cube(b, 0, 0, 0, 24, 3, 24, 'band', 'rivet'); cube(b, 0, 0, 0, 3, 24, 24, 'band', 'rivet')
for sx in (-1, 1):
    for sy in (-1, 1):
        for sz in (-1, 1):
            u = V((sx, sy, sz)).normalized(); q = V((0, 1, 0)).rotation_difference(u).to_euler(); rot = tuple(math.degrees(v) for v in q)
            for dist, w, l in ((15, 5.4, 5), (19, 3.4, 4), (22.4, 1.6, 3.4)): p = u * dist; cube(b, p.x, p.y, p.z, w, l, w, 'iron' if dist < 17 else 'band' if dist < 21 else 'hot', rot=rot)

# ---------------------------------------------------------------- the temple bell of the Guardian Deity: one twelfth of it, its face to +z at radius 56 (lip) .. 46 (shoulder)
def strip(b, y0, y1, r, t, mat, art=None, lean=0):
    w = 2 * (r + t / 2) * math.tan(math.pi / 12) + .3
    cube(b, 0, (y0 + y1) / 2, r, w, y1 - y0, t, mat, art)
model('iron_bell_lo'); b = bone('strip', -1, 0, 0, 0)
strip(b, 0, 4, 58, 7, 'band', 'rivet'); strip(b, 4, 8, 56, 5, 'iron'); strip(b, 8, 11, 55.6, 5.4, 'band', 'rivet'); strip(b, 11, 30, 53.6, 3.4, 'iron'); strip(b, 30, 33, 53.6, 5, 'band', 'rivet'); strip(b, 33, 44, 52, 3.4, 'iron')
cube(b, 0, 21, 55.6, 7, 14, 1.4, 'band', 'rivet')
model('iron_bell_hi'); b = bone('strip', -1, 0, 0, 0)
strip(b, 44, 47, 52, 5, 'band', 'rivet'); strip(b, 47, 70, 50.4, 3.4, 'iron'); strip(b, 70, 74, 49.6, 5, 'band', 'rivet'); strip(b, 74, 82, 47, 4, 'iron'); strip(b, 82, 89, 42, 5, 'iron', 'rivet'); strip(b, 89, 94, 34, 9, 'iron'); strip(b, 94, 97, 23, 14, 'band', 'rivet'); strip(b, 97, 99, 10, 17, 'iron')
for x in (-7, 7):                                                        # the rows of bosses every temple bell wears
    for y in (54, 62): cube(b, x, y, 52.8, 5, 5, 3, 'band')
model('iron_crown'); c = bone('crown', -1, 0, 0, 0)
cube(c, 0, 3, 0, 22, 6, 22, 'band', 'rivet'); cube(c, 0, 8, 0, 14, 4, 14, 'iron', 'rivet')
for a in (-1, 1):
    cube(c, a * 9, 16, 0, 6, 14, 7, 'iron', 'rivet', rot=(0, 0, a * 14)); cube(c, a * 12, 9, 0, 9, 5, 9, 'band', 'rivet'); cube(c, a * 15, 13, 0, 4, 6, 5, 'iron', rot=(0, 0, -a * 30))
cube(c, 0, 24, 0, 18, 6, 7, 'iron', 'rivet'); cube(c, 0, 29, 0, 7, 5, 7, 'band'); cube(c, 0, 33, 0, 4, 4, 4, 'hot')

# ---------------------------------------------------------------- the guardian on the bell (the immovable king: sword, rope, fire behind), feet on 0, 48 tall, flat
model('iron_guardian'); g_ = bone('g', -1, 0, 0, 0)
for k, (x, y, h, a) in enumerate(((-13, 26, 14, 34), (-10, 36, 15, 20), (-4, 42, 13, 7), (4, 42, 13, -7), (10, 36, 15, -20), (13, 26, 14, -34), (-13, 15, 11, 48), (13, 15, 11, -48), (0, 45, 10, 0))):
    cube(g_, x, y, -2 - (k % 2) * .4, 5.4, h, 2.2, 'rust', rot=(0, 0, a)); cube(g_, x * 1.14, y + h * .42, -2.4, 2.6, h * .6, 1.6, 'hot', rot=(0, 0, a))
cube(g_, 0, 2, 0, 24, 4, 6, 'band', 'rivet'); cube(g_, 0, 5.4, .4, 18, 3, 5, 'iron', 'grooves')
for a in (-1, 1): cube(g_, a * 5, 10, 1, 7, 7, 5, 'band', 'ridge')
cube(g_, 0, 15, 1, 16, 5, 6, 'band', 'rivet'); cube(g_, 0, 22.5, 1, 12, 10, 5, 'edge', 'ridge'); cube(g_, 0, 26, 2.4, 14, 3, 3, 'band', 'rivet')
cube(g_, 0, 33, 1.4, 10, 10, 6, 'edge'); cube(g_, 0, 39, 1.2, 12, 3, 6, 'band', 'rivet'); cube(g_, 0, 42, 1.2, 5, 3, 4, 'band')
cube(g_, -2.4, 34, 4.6, 3, 1.8, .8, 'hot'); cube(g_, 2.4, 34, 4.6, 3, 1.8, .8, 'hot'); cube(g_, -2.4, 35.6, 4.6, 4, 1.2, 1, 'iron', rot=(0, 0, -16)); cube(g_, 2.4, 35.6, 4.6, 4, 1.2, 1, 'iron', rot=(0, 0, 16)); cube(g_, 0, 30, 4.6, 5, 1.6, .8, 'iron'); cube(g_, -1.6, 29, 4.8, .9, 1.8, .8, 'edge'); cube(g_, 1.6, 29, 4.8, .9, 1.8, .8, 'edge')
cube(g_, -9, 23, 2, 4.6, 10, 4.6, 'band', rot=(0, 0, -30)); cube(g_, -13, 21, 4.4, 4.6, 5, 4.6, 'edge')                        # the right arm and the sword, upright
cube(g_, -13, 25, 5, 6.6, 2, 3, 'hot'); cube(g_, -13, 37, 5, 3.6, 22, 1.6, 'edge', 'ridge'); cube(g_, -13, 49, 5, 2, 3, 1.4, 'edge'); cube(g_, -13, 17.6, 5, 2.2, 4, 2.2, 'hide')
cube(g_, 9, 23, 2, 4.6, 10, 4.6, 'band', rot=(0, 0, 30)); cube(g_, 12, 19, 4, 4.6, 5, 4.6, 'edge')                            # the left hand and the rope
for k in range(7): cube(g_, 12 + 2.2 * math.sin(k * 1.4), 16 - k * 2.4, 4.4, 2, 2.8, 2, 'rust', rot=(0, 0, 30 * math.cos(k * 1.4)))

# ---------------------------------------------------------------- the anvil, as the block has it, 56 long (x), 40 high, foot on 0
model('iron_anvil'); a = bone('anvil', -1, 0, 0, 0)
cube(a, 0, 4, 0, 40, 8, 32, 'iron', 'rivet'); cube(a, 0, 10.5, 0, 32, 5, 26, 'iron'); cube(a, 0, 17, 0, 18, 8, 16, 'iron', 'grooves'); cube(a, 0, 23, 0, 24, 4, 20, 'iron')
cube(a, -3, 32, 0, 46, 14, 26, 'iron', 'rivet'); cube(a, -3, 39.6, 0, 46, 1.6, 26, 'band')
for i, (w, h, d) in enumerate(((8, 11, 20), (7, 8, 14), (6, 5, 8))):       # the horn
    cube(a, 20 + (4, 11.4, 17.8)[i], 39 - h / 2, 0, w, h, d, 'iron', 'scorch' if i == 2 else None)
cube(a, -28, 34, 0, 4, 8, 18, 'band', 'rivet')
for s_ in (-1, 1):
    cube(a, -3, 27, s_ * 12.6, 44, 3, 1.6, 'hot'); cube(a, -10, 33, s_ * 13.4, 7, 7, 1, 'band', 'rivet'); cube(a, 6, 33, s_ * 13.4, 7, 7, 1, 'band', 'rivet')

# ---------------------------------------------------------------- the smith's hammer: the head 0, the handle down -y
model('iron_hammer'); h = bone('hammer', -1, 0, 0, 0)
cube(h, 0, 0, 0, 16, 10, 10, 'iron', 'rivet'); cube(h, -9, 0, 0, 3, 11.4, 11.4, 'band'); cube(h, 9, 0, 0, 3, 11.4, 11.4, 'hot'); cube(h, 0, -14, 0, 3.4, 18, 3.4, 'hide', 'wrap'); cube(h, 0, -24, 0, 5, 3, 5, 'band')

# ---------------------------------------------------------------- the lodestone the grimoire becomes, 16 wide
model('iron_lodestone'); l = bone('stone', -1, 0, 0, 0)
cube(l, 0, 0, 0, 16, 16, 16, 'band', 'grooves')
for y in (-9, 9): cube(l, 0, y, 0, 18, 3, 18, 'iron', 'rivet')
for ax in (0, 2):
    for s_ in (-1, 1):
        d = [0, 0, 0]; d[ax] = s_ * 8.4; wh = [8, 8, 8]; wh[ax] = 1.4; cube(l, *d, *wh, 'iron', 'rivet'); d[ax] = s_ * 9.4; wh = [3, 3, 3]; wh[ax] = 1; cube(l, *d, *wh, 'hot')
for y, m in ((13, 'hot'), (-13, 'edge')): cube(l, 0, y, 0, 6, 5, 6, m)

# ---------------------------------------------------------------- Iron God of War: an armoured war god of black iron, 160 high, standing astride
model('iron_god')
hips = bone('hips', -1, 0, 62, 0); torso = bone('torso', hips, 0, 74, 0); head = bone('head', torso, 0, 122, 0); armR = bone('armR', torso, -28, 112, 0); foreR = bone('foreR', armR, -38, 86, 0)
armL = bone('armL', torso, 28, 112, 0); foreL = bone('foreL', armL, 38, 86, 0); legR = bone('legR', hips, -18, 64, 0); legL = bone('legL', hips, 18, 64, 0)
for j, s_ in ((legR, -1), (legL, 1)):
    x = s_ * 30
    cube(j, s_ * 22, 50, 0, 17, 30, 19, 'iron', 'rivet', rot=(0, 0, s_ * 20)); cube(j, x, 36, 2, 20, 9, 22, 'band', 'rivet'); cube(j, x, 21, 1, 18, 26, 20, 'iron', 'ridge'); cube(j, x, 21, 11.6, 8, 24, 2, 'band', 'rivet')
    cube(j, x, 5, 4, 23, 10, 30, 'iron', 'rivet'); cube(j, x, 2.4, 20, 19, 4.8, 4, 'hot')
cube(hips, 0, 66, 0, 32, 12, 24, 'iron', 'rivet'); cube(hips, 0, 73, 0, 36, 5, 27, 'band', 'rivet'); cube(hips, 0, 73, 14.2, 11, 9, 2, 'hot')
for i, x in enumerate((-13, 0, 13)):                                     # the skirt of hanging plates
    for k in range(3): cube(hips, x, 66 - k * 7, 13 + k * 1.8, 12, 7.6, 3, 'iron', 'rivet', rot=(-8, 0, 0)); cube(hips, x, 66 - k * 7, -13 - k * 1.8, 12, 7.6, 3, 'iron', 'rivet', rot=(8, 0, 0))
for s_ in (-1, 1):
    for k in range(3): cube(hips, s_ * (19 + k * 2.4), 66 - k * 7, 0, 3, 7.6, 20, 'iron', 'rivet', rot=(0, 0, s_ * 14))
cube(torso, 0, 83, 0, 32, 18, 22, 'iron', 'grooves'); cube(torso, 0, 103, 0, 46, 24, 28, 'iron', 'rivet'); cube(torso, 0, 117, 0, 40, 5, 24, 'band', 'rivet')
for s_ in (-1, 1): cube(torso, s_ * 12, 105, 14.6, 19, 17, 3, 'band', 'rivet', rot=(0, s_ * 8, 0))
cube(torso, 0, 98, 15.4, 9, 9, 3, 'hot', rot=(0, 0, 45)); cube(torso, 0, 98, 15, 13, 13, 2, 'iron', rot=(0, 0, 45))
for y in (80, 86): cube(torso, 0, y, 11.6, 26, 3, 1.6, 'band', 'rivet')
for s_ in (-1, 1): cube(torso, s_ * 13, 112, -15, 6, 34, 4, 'band', 'rivet', rot=(0, 0, -s_ * 24)); cube(torso, s_ * 21, 132, -15, 5, 10, 3, 'hot', rot=(0, 0, -s_ * 24))      # two banner irons behind
cube(head, 0, 131, 0, 20, 18, 20, 'iron'); cube(head, 0, 126, 10.4, 17, 8, 2.4, 'band', 'grooves'); cube(head, 0, 141.4, 0, 26, 7, 26, 'iron', 'rivet'); cube(head, 0, 146.6, 0, 18, 4, 18, 'band', 'rivet'); cube(head, 0, 150, 0, 5, 4, 5, 'hot')
for s_ in (-1, 1):
    cube(head, s_ * 4.6, 133.6, 10.4, 5.4, 2.6, 1, 'hot'); cube(head, s_ * 5, 136.6, 11.4, 9, 2.4, 2.4, 'iron', rot=(0, 0, s_ * 16))
    cube(head, s_ * 13, 148, 11, 4, 14, 2.4, 'edge', rot=(0, 0, -s_ * 34)); cube(head, s_ * 20.4, 158, 11, 3, 10, 2, 'edge', rot=(0, 0, -s_ * 18))      # the horns of the helmet
    cube(head, s_ * 14.6, 130, -1, 4, 15, 22, 'iron', 'rivet', rot=(0, 0, s_ * 20))
cube(head, 0, 130, -13, 24, 15, 4, 'iron', 'rivet', rot=(14, 0, 0))
for j, k_, s_ in ((armR, foreR, -1), (armL, foreL, 1)):
    for i in range(4): cube(j, s_ * (33 + i * 2.6), 119 - i * 6.4, 0, 16, 5.6, 32 - i * 2, 'iron', 'rivet', rot=(0, 0, -s_ * (20 + i * 6)))
    cube(j, s_ * 33, 100, 0, 13, 28, 14, 'iron', 'ridge', rot=(0, 0, s_ * 18))
    cube(k_, s_ * 39, 85, 0, 17, 9, 18, 'band', 'rivet'); cube(k_, s_ * 41, 72, 0, 16, 22, 17, 'iron', 'rivet'); cube(k_, s_ * 41, 62, 0, 19, 6, 20, 'band', 'rivet'); cube(k_, s_ * 41, 53, 0, 15, 14, 15, 'iron', 'grooves')
cube(foreR, -41, 53, 6, 7, 7, 26, 'hide', 'wrap'); cube(foreR, -41, 53, -9, 9, 9, 5, 'band', 'rivet'); cube(foreR, -41, 53, 20, 16, 16, 4, 'band', 'rivet')      # the great iron club, held level forward
cube(foreR, -41, 53, 48, 14, 14, 52, 'iron', 'ridge'); cube(foreR, -41, 53, 76, 11, 11, 5, 'hot')
for z in (30, 42, 54, 66):
    for dx, dy in ((9, 0), (-9, 0), (0, 9), (0, -9)): cube(foreR, -41 + dx, 53 + dy, z, 4.4, 4.4, 4.4, 'edge', rot=(0, 0, 45) if dy == 0 else (45, 0, 0))

# faces nobody sees: the seams between the bell's strips, the back of the relief
F[:] = [f for f in F if not (f['model'] in ('iron_bell_lo', 'iron_bell_hi') and f['side'] in ('left', 'right')) and not (f['model'] == 'iron_guardian' and f['side'] in ('back', 'bottom'))]
finish(sys.argv[1], 'magic_kit_draft', 512)
