"""Ice Wedge figures (own designs, blocky): the driven wedge, its split half, the ice nail, the maul, a broken chunk, the Martyr, a bay and the spire of the church.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.0

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['wice'] = ramp('062A48 0A4268 105F8A 187FA8 2CA6C8 5CD0E4 A8F0FA')     # glacier teal
R['wdeep'] = ramp('041526 072640 0A395A 0F5478 17749A 2A9CBC')           # the dense core
R['wpale'] = ramp('17607F 2A84A4 46AAC4 70CCE0 A4E8F2 D8FBFF FFFFFF')     # struck faces, edges
R['wglow'] = ramp('5AD8F0 8AEEFF B8FAFF E0FFFF FFFFFF')                  # light inside
R['wdark'] = ramp('020810 05121F 08202F 0C2E42 11405A')                  # hollows

old = L.paint
def paint(f, light):
    if f['art'] not in ('ice', 'glow'): return old(f, light)
    h, w = light.shape; g = seed(f['id']); y, x = np.mgrid[0:h, 0:w]; m = f['mat']
    if f['art'] == 'glow':
        v = .62 + .3 * np.minimum(x, w - 1 - x) / max(1, w / 2) + (g.random((h, w)) - .5) * .2; light = light * 0 + .5
        out = R[m][(np.clip(v, 0, .999) * len(R[m])).astype(int)].copy(); return out
    blk = np.kron(g.random((h // 2 + 1, w // 2 + 1)), np.ones((2, 2)))[:h, :w]
    band = ((x * 2 + y * 3 + int(g.integers(0, 40))) // 13) % 3
    v = .50 + (noise(g, h, w, 6) - .5) * .36 + (blk - .5) * .16 + (band - 1) * .07
    n = noise(g, h, w, 5); crack = (np.abs(n - .5) < .028) & (noise(g, h, w, 9) > .45)
    v = v - .24 * crack + .30 * np.roll(crack, 1, 0) * ~crack
    if min(h, w) > 3:
        v = v + .34 * ((x == 0) | (y == 0)) + .12 * ((x == 1) | (y == 1)) - .22 * ((x == w - 1) | (y == h - 1))
    sh = (((x - y * .7 + int(g.integers(0, 30))) % 23) < 2.2) & (noise(g, h, w, 8) > .42); v = v + .26 * sh
    ramp_ = R[m]; k = (np.clip(v + (light - .55) * .85, 0, .999) * len(ramp_)).astype(int); out = ramp_[k].copy()
    deep = (noise(g, h, w, 9) > .66) & (x > 1) & (y > 1) & (x < w - 2)
    if m == 'wice': out[deep] = R['wdeep'][np.clip((k[deep] * .75).astype(int) + 1, 0, len(R['wdeep']) - 1)]
    glint = g.random((h, w)) > .992; out[glint] = (255, 255, 255)
    return np.clip(out, 0, 255)
L.paint = paint

def Q(b, p, mat, art='ice'):
    p = [V(q) for q in p]; w = max((p[1] - p[0]).length, (p[2] - p[3]).length); h = max((p[3] - p[0]).length, (p[2] - p[1]).length)
    quad(b, p, mat, (max(1, round(w)), max(1, round(h)))); F[-1]['art'] = art
def slab(b, a, c, mat, sides=None, art='ice'):
    """a solid between two rectangles given as (centre, half x, half y) across z: the back end a, the front end c"""
    (ax, ay, az), aw, ah = a; (cx, cy, cz), cw, ch = c
    p = [V((ax - aw, ay - ah, az)), V((ax + aw, ay - ah, az)), V((ax + aw, ay + ah, az)), V((ax - aw, ay + ah, az)),
         V((cx - cw, cy - ch, cz)), V((cx + cw, cy - ch, cz)), V((cx + cw, cy + ch, cz)), V((cx - cw, cy + ch, cz))]
    s = sides or {}
    Q(b, (p[1], p[0], p[3], p[2]), s.get('back', mat), art); Q(b, (p[4], p[5], p[6], p[7]), s.get('front', mat), art)
    Q(b, (p[3], p[7], p[6], p[2]), s.get('top', mat), art); Q(b, (p[0], p[1], p[5], p[4]), s.get('bottom', mat), art)
    Q(b, (p[5], p[1], p[2], p[6]), s.get('right', mat), art); Q(b, (p[0], p[4], p[7], p[3]), s.get('left', mat), art)
def cube(b, x, y, z, w, h, d, mat, rot=(0, 0, 0), at=None, art='ice'): box(b, x, y - h / 2, z, w, h, d, mat, rot=rot, at=at, art=art)

def rot_to(d, twist=45):
    d = V(d).normalized(); q = V((0, 1, 0)).rotation_difference(d)
    m = q.to_matrix() @ Euler((0, math.radians(twist), 0)).to_matrix()
    return tuple(math.degrees(a) for a in m.to_euler('XYZ'))
def bar(b, p0, p1, w, mat, twist=45, art='ice', d=None):
    p0, p1 = V(p0), V(p1); c = (p0 + p1) / 2; l = (p1 - p0).length
    box(b, c.x, c.y - l / 2, c.z, w, l, d or w, mat, rot=rot_to(p1 - p0, twist), art=art)
def blade(b, p0, p1, w, t, mat, tip='wpale', nrm=(0, 0, 1)):
    """a flat tapering wedge of ice from p0 (broad) to p1 (edge): w wide in the plane, t thick"""
    p0, p1 = V(p0), V(p1); d = (p1 - p0).normalized(); n = V(nrm).normalized(); n = (n - d * n.dot(d)).normalized(); s = d.cross(n)
    a = [p0 - s * w - n * t, p0 + s * w - n * t, p0 + s * w + n * t, p0 - s * w + n * t]
    e = [p1 - s * w * .18, p1 + s * w * .18, p1 + s * w * .18 + n * .2, p1 - s * w * .18 + n * .2]
    Q(b, (a[3], a[2], e[2], e[3]), mat); Q(b, (a[1], a[0], e[0], e[1]), mat); Q(b, (a[2], a[1], e[1], e[2]), tip); Q(b, (a[0], a[3], e[3], e[0]), 'wdeep'); Q(b, (a[0], a[1], a[2], a[3]), 'wpale')

# ---------------------------------------------------------------- the driven wedge: struck head at -z, chisel edge at +z
model('ice_wedge_wedge')
b = bone('root', -1, 0, 0, 0)
slab(b, ((0, 0, -11), 6, 6), ((0, 0, 14), 5, .35), 'wice', {'back': 'wpale', 'front': 'wpale'})
slab(b, ((0, 0, -14), 6.9, 6.9), ((0, 0, -10.6), 7.4, 7.4), 'wpale')                                  # the mushroomed head
slab(b, ((0, 0, -15.2), 4.4, 4.4), ((0, 0, -14), 5.6, 5.6), 'wice')
for sx in (-1, 1):
    slab(b, ((sx * 5.7, 0, -10), .9, 6.3), ((sx * 5.0, 0, 13), .7, .7), 'wpale')                     # bright side edges
    slab(b, ((sx * 6.8, 0, -9), 1.4, 3), ((sx * 7.8, 0, -3), .3, .5), 'wdeep')                        # barbs
for sy in (-1, 1):
    Q(b, [(-1.1, sy * 6.25, -10), (1.1, sy * 6.25, -10), (.25, sy * 1.0, 11), (-.25, sy * 1.0, 11)][::sy], 'wglow', 'glow')     # the seam of light
    slab(b, ((0, sy * 7.6, -12.5), 2.2, .8), ((0, sy * 7.9, -11.4), 1.4, .6), 'wpale')

# ---------------------------------------------------------------- the +x half of a split wedge, its torn face lit
model('ice_wedge_half')
b = bone('root', -1, 0, 0, 0)
slab(b, ((3, 0, -11), 3, 6), ((2.5, 0, 14), 2.5, .35), 'wice', {'left': 'wglow', 'back': 'wpale'})
slab(b, ((3.7, 0, -14), 3.7, 6.9), ((3.9, 0, -10.6), 3.9, 7.4), 'wpale', {'left': 'wglow'})
slab(b, ((5.7, 0, -10), .9, 6.3), ((5.0, 0, 13), .7, .7), 'wpale')
slab(b, ((6.8, 0, -9), 1.4, 3), ((7.8, 0, -3), .3, .5), 'wdeep')
for i, (z, l) in enumerate(((-7, 3.4), (-1, 2.6), (5, 1.8))):
    slab(b, ((-.2, (-1) ** i * 1.6, z), .5, 1.6), ((-l, (-1) ** i * .6, z + 2.5), .2, .2), 'wglow')   # splinters off the torn face

# ---------------------------------------------------------------- a spur of ice: square foot at 0, point at +z (24 long, 6 wide)
model('ice_wedge_spur')
b = bone('root', -1, 0, 0, 0)
lo = [V((-3, -3, 0)), V((3, -3, 0)), V((3, 3, 0)), V((-3, 3, 0))]; mi = [V((-2.3, -2.3, 13)), V((2.3, -2.3, 13)), V((2.3, 2.3, 13)), V((-2.3, 2.3, 13))]; tip = [V((-.15, -.15, 24)), V((.15, -.15, 24)), V((.15, .15, 24)), V((-.15, .15, 24))]
for i, mat in enumerate(('wice', 'wice', 'wpale', 'wdeep')):
    j = (i + 1) % 4; Q(b, (lo[i], lo[j], mi[j], mi[i]), mat); Q(b, (mi[i], mi[j], tip[j], tip[i]), 'wpale' if mat != 'wdeep' else 'wice')

# ---------------------------------------------------------------- an ice nail: flat head, square shank, long point
model('ice_wedge_nail')
b = bone('root', -1, 0, 0, 0)
slab(b, ((0, 0, -13), 4.2, 4.2), ((0, 0, -10.5), 3.4, 3.4), 'wpale')
slab(b, ((0, 0, -10.5), 2.0, 2.0), ((0, 0, 4), 1.7, 1.7), 'wice')
slab(b, ((0, 0, 4), 2.4, 2.4), ((0, 0, 14), .12, .12), 'wice', {'top': 'wpale', 'right': 'wpale'})
slab(b, ((0, 0, -7), 2.7, 2.7), ((0, 0, -5.6), 2.7, 2.7), 'wdeep')

# ---------------------------------------------------------------- the maul that drives it: face at +z, haft downward
model('ice_wedge_maul')
b = bone('root', -1, 0, 0, 0)
cube(b, 0, 0, 0, 13, 11, 13, 'wdeep')
for z in (-7.4, 7.4): cube(b, 0, 0, z, 15, 13, 3, 'wice')
cube(b, 0, 0, 9.4, 11, 9, 1.4, 'wpale'); cube(b, 0, 6.2, 0, 4, 2, 7, 'wpale')
cube(b, 0, -14.5, 0, 3.4, 18, 3.4, 'wice'); cube(b, 0, -24, 0, 5, 3, 5, 'wpale'); cube(b, 0, -7, 0, 5.4, 3, 5.4, 'wpale')

# ---------------------------------------------------------------- a broken chunk
model('ice_wedge_chunk')
b = bone('root', -1, 0, 0, 0)
cube(b, 0, 0, 0, 8, 8, 8, 'wice', rot=(12, 25, 8)); cube(b, 3.4, 3, 1.5, 5, 5, 5, 'wpale', rot=(30, -20, 30))

# ---------------------------------------------------------------- World End Martyr: angel wings of blades, two halos, a cross for a face, talons
model('ice_wedge_martyr')
root = bone('root', -1, 0, 0, 0); head = bone('head', root, 0, 50, 0); wl = bone('wingL', root, 6, 46, -5); wr = bone('wingR', root, -6, 46, -5)
h1 = bone('halo1', root, 0, 70, -1); h2 = bone('halo2', root, 0, 77, -1); al = bone('armL', root, 12, 45, 0); ar = bone('armR', root, -12, 45, 0)
for s in (-1, 1):
    hip, knee, ankle = (s * 5, 27, 0), (s * 10, 17, 6), (s * 10, 6, -1)
    bar(root, hip, knee, 6.4, 'wice'); bar(root, knee, ankle, 4.6, 'wdeep'); bar(root, ankle, (s * 10, 2, 2), 4.2, 'wice')
    for dx, dz in ((-4.2, 9.5), (4.2, 9.5), (0, -8)):
        bar(root, (s * 10, 3, 1), (s * 10 + dx, 3.2, 1 + dz * .65), 2.6, 'wice'); blade(root, (s * 10 + dx, 3.4, 1 + dz * .65), (s * 10 + dx * 1.25, -.4, 1 + dz * 1.15), 1.5, 1.1, 'wpale', nrm=(1, 0, 0))
    blade(root, (s * 6, 29, 1), (s * 9, 12, -5), 3.2, 1.2, 'wdeep')                                     # hip blade
slab(root, ((0, 27, 0), 7, 4), ((0, 27, 0.1), 6, 4), 'wdeep')
box(root, 0, 24, 0, 13, 8, 9, 'wdeep', art='ice'); box(root, 0, 32, 0, 9, 7, 8, 'wice', art='ice')
box(root, 0, 38, 0, 20, 12, 12, 'wice', art='ice'); box(root, 0, 48, -1, 15, 3, 10, 'wpale', art='ice')
for s in (-1, 1):
    box(root, s * 6.2, 40, 4.2, 8, 9, 4.6, 'wpale', art='ice')
    box(root, s * 13, 44, 0, 8, 6, 9, 'wpale', art='ice'); blade(root, (s * 14, 49, 0), (s * 22, 62, -3), 3, 1.4, 'wice'); blade(root, (s * 12, 49, -2), (s * 14, 57, -7), 2.2, 1.1, 'wpale')
    blade(root, (s * 4, 25, 4), (s * 6, 9, 8), 2.8, .9, 'wice')                                         # skirt of blades
blade(root, (0, 26, 5), (0, 8, 9), 3.6, 1.0, 'wpale')
def cross(b, x, y, z, w, h, t):
    """a cross of light in a dark setting"""
    box(b, x, y - h * .62, z - .5, t + 2, h * 1.12 + 2, 1.2, 'wdark', art='ice'); box(b, x, y + h * .04 - t / 2 - 1, z - .45, w + 2, t + 2, 1.2, 'wdark', art='ice')
    box(b, x, y - h * .62 + 1, z + .4, t, h * 1.12, 1.0, 'wglow', art='glow'); box(b, x, y + h * .04 - t / 2, z + .45, w, t, 1.0, 'wglow', art='glow')
cross(root, 0, 45, 7.2, 10, 11, 2.4)
box(root, 0, 37, -6.6, 2.4, 12, 1.0, 'wglow', art='glow'); box(root, 0, 43, -6.7, 10, 2.4, 1.0, 'wglow', art='glow')
for s, j in ((1, al), (-1, ar)):
    bar(j, (s * 14, 45, 0), (s * 21, 34, 2), 5, 'wdeep'); bar(j, (s * 21, 34, 2), (s * 23, 23, 8), 6.2, 'wice'); blade(j, (s * 22, 34, 1), (s * 29, 43, -2), 2.6, 1.2, 'wpale')
    for dx, dz in ((-3, 2.5), (0, 5), (3.4, 2.5)):
        blade(j, (s * 23 + dx * .6, 24, 8 + dz * .4), (s * 23 + dx * 1.3, 13, 9 + dz), 1.5, 1.0, 'wpale', nrm=(1, 0, 1))
# head: a tall helm, no face but the cross
box(head, 0, 50, 0, 6, 3, 6, 'wdeep', art='ice'); box(head, 0, 52.5, .5, 11, 12, 9, 'wpale', art='ice'); box(head, 0, 64.5, 0, 7, 2, 7, 'wice', art='ice')
cross(head, 0, 59.5, 5.6, 8.4, 10, 2.2)
box(head, 0, 53.5, -4.3, 2.2, 10, .8, 'wglow', art='glow'); box(head, 0, 59.2, -4.4, 8, 2.2, .8, 'wglow', art='glow')
for s in (-1, 1):
    box(head, s * 6.2, 53, -.5, 2, 9, 7, 'wice', art='ice'); blade(head, (s * 6, 61, -1), (s * 12, 72, -5), 2, 1.1, 'wice')
for s, j in ((1, wl), (-1, wr)):
    a, e, t = (s * 6, 46, -6), (s * 26, 62, -9), (s * 50, 66, -8)
    bar(j, a, e, 4.2, 'wpale'); bar(j, e, t, 3.2, 'wpale')
    for k in range(5):                                                                                 # long primaries, short coverts over them
        u = (k + .5) / 5; p = V(a).lerp(V(e), u); blade(j, p, (p.x + s * (1 + k * 2.2), p.y - 20 - k * 3.4, p.z - 2), 3.6, .9, 'wice')
        blade(j, p + V((0, 1, 1.2)), (p.x + s * (1 + k), p.y - 9 - k, p.z + .6), 3.2, .9, 'wpale')
    for k in range(6):
        u = k / 5; p = V(e).lerp(V(t), u); blade(j, p, (p.x + s * (6 + k * 3.2), p.y - 36 + k * 5.6, p.z - 2), 3.6 - k * .2, .9, 'wice' if k % 2 else 'wpale')
        if k % 2 == 0: blade(j, p + V((0, 1, 1.2)), (p.x + s * (3 + k * 1.5), p.y - 14 + k * 1.6, p.z + .6), 2.8, .8, 'wpale')
    blade(j, t, (s * 62, 80, -10), 2.6, 1.0, 'wpale')
    blade(j, e, (s * 28, 76, -10), 2.4, 1.0, 'wpale')
for j, y, r in ((h1, 70, 11), (h2, 77, 7)):
    n = 10
    for i in range(n):
        a0, a1 = 2 * math.pi * i / n, 2 * math.pi * (i + 1.08) / n
        bar(j, (math.cos(a0) * r, y, math.sin(a0) * r - 1), (math.cos(a1) * r, y, math.sin(a1) * r - 1), 1.9, 'wglow', art='glow')

# ---------------------------------------------------------------- one bay of the church: +z outward, pillar on the left, open lancet arch, gable, rib to the middle
model('ice_wedge_bay')
b = bone('root', -1, 0, 0, 0)
X = 21.4
box(b, -X, 0, 0, 9.6, 6, 9.6, 'wdeep', art='ice'); box(b, -X, 6, 0, 7.6, 36, 7.6, 'wice', art='ice'); box(b, -X, 42, 0, 9.4, 4, 9.4, 'wpale', art='ice')
box(b, -X, 46, 0, 5, 9, 5, 'wice', art='ice'); blade(b, (-X, 55, 0), (-X, 72, 0), 2.8, 2.2, 'wpale', tip='wice')
for k in (1,): blade(b, (-X + k * 3, 46, 0), (-X + k * 4.4, 58, 0), 1.6, 1.2, 'wice')
blade(b, (-X, 2, 5), (-X, 30, 4.6), 3.4, 2.4, 'wpale', tip='wice', nrm=(1, 0, 0))                        # buttress edge
for s in (-1, 1):
    arch = [(s * 17.4, 0), (s * 17.4, 20), (s * 14.4, 30), (s * 8.4, 38), (0, 44)]
    for i in range(4):
        (x0, y0), (x1, y1) = arch[i], arch[i + 1]; bar(b, (x0, y0, 0), (x1, y1, 0), 3.4, 'wpale' if i else 'wice', twist=0)
    bar(b, (s * 19, 44, 0), (0, 62, 0), 3.2, 'wice', twist=0)                                             # the gable
    for i in (2,):
        u = i / 4; x = s * 19 * (1 - u); y = 44 + 18 * u; blade(b, (x, y + 1, 0), (x + s * 1.5, y + 8, 0), 1.3, .9, 'wpale')
    for x, y, l in ((s * 10, 35.5, 8),): blade(b, (x, y, 0), (x, y - l, 0), 1.5, .8, 'wice')
bar(b, (0, 61, 0), (0, 73, 0), 2.4, 'wpale', twist=0); bar(b, (-4, 68.5, 0), (4, 68.5, 0), 2.4, 'wpale', twist=0)
for i in range(6):                                                                                        # the rose window
    a0, a1 = 2 * math.pi * i / 6, 2 * math.pi * (i + 1.1) / 6
    bar(b, (math.cos(a0) * 6, 51 + math.sin(a0) * 6, 0), (math.cos(a1) * 6, 51 + math.sin(a1) * 6, 0), 2.0, 'wpale', twist=0)
box(b, 0, 46.6, -.4, 8.6, 8.8, .8, 'wglow', art='glow'); box(b, 0, 46, 0, 1.4, 10, 1.4, 'wdeep', art='ice'); box(b, 0, 50.3, 0, 10, 1.4, 1.4, 'wdeep', art='ice')
rib = [(-X, 46, 0), (-X * .84, 64, -9), (-X * .58, 77, -21), (-X * .3, 86, -35), (0, 91, -51.7)]
for i in range(4): bar(b, rib[i], rib[i + 1], 3.0, 'wice' if i % 2 else 'wpale')
for i in (2,): blade(b, rib[i], (rib[i][0], rib[i][1] - 9, rib[i][2]), 1.4, 1.0, 'wpale')

# ---------------------------------------------------------------- the spire over the crossing
model('ice_wedge_spire')
b = bone('root', -1, 0, 0, 0)
box(b, 0, 88, 0, 16, 5, 16, 'wpale', art='ice'); box(b, 0, 93, 0, 10, 10, 10, 'wice', art='ice'); box(b, 0, 103, 0, 13, 3, 13, 'wpale', art='ice')
for a in (-1, 1):
    for c in (-1, 1): blade(b, (a * 7, 92, c * 7), (a * 9.4, 116, c * 9.4), 2.2, 1.8, 'wpale', tip='wice')
box(b, 0, 96, 5.2, 4, 6, .6, 'wglow', art='glow'); box(b, 0, 96, -5.2, 4, 6, .6, 'wglow', art='glow'); box(b, 5.2, 96, 0, .6, 6, 4, 'wglow', art='glow'); box(b, -5.2, 96, 0, .6, 6, 4, 'wglow', art='glow')
slab(b, ((0, 106, 0), 5, 5), ((0, 106, 0.1), 5, 5), 'wice')
for y0, y1, w0, w1 in ((106, 118, 4.6, 2.8), (118, 130, 2.8, 1.2)):
    p = lambda y, w: [(-w, y, -w), (w, y, -w), (w, y, w), (-w, y, w)]
    lo, hi = p(y0, w0), p(y1, w1)
    for i in range(4): Q(b, (lo[(i + 1) % 4], lo[i], hi[i], hi[(i + 1) % 4]), 'wpale' if i % 2 else 'wice')
box(b, 0, 130, 0, 2.6, 18, 2.6, 'wpale', art='ice'); box(b, 0, 140, 0, 12, 2.6, 2.6, 'wpale', art='ice')

finish(sys.argv[1], 'magic_kit_draft', 512)
import numpy as np
sys.path.insert(0, __import__('os').path.join(__import__('os').path.dirname(__import__('os').path.abspath(__file__)), '..', 'sound')); from sheet import Sheet, metal
def silk(u, e, R):
    q = e + .10 * np.sin(u * 5 + 1) + .04 * np.sin(u * 11); o = np.zeros(e.shape + (3,)); o[:] = R[2]
    for lo, k in ((-.6, 3), (.05, 4), (.62, 5)): o[q > lo] = R[k]
    o[np.abs(q + .2) < .07] = R[1]; o[np.abs(q - .42) < .05] = R[5]; o[np.abs(u) > .88] = R[1]; return o
s = Sheet(sys.argv[1] + '/magic_kit_draft.png')
s.env(0, silk, '041C30 0A4268 187FA8 2CA6C8 5CD0E4 A8F0FA'); s.env(1, silk, '2A84A4 46AAC4 70CCE0 A4E8F2 D8FBFF FFFFFF'); s.env(2, silk, '0A3A62 14609A 2890D0 58C0F0 98E4FF E0FAFF'); s.env(3, silk, 'B8E4F0 D0F2FA E4FBFF F2FEFF FFFFFF FFFFFF')
own = np.full((32, 32, 4), 255.); own[..., :3] = (170, 170, 170); own[2:30, 2:30, :3] = (236, 236, 236); own[5:27, 5:27, :3] = (255, 255, 255); own[13:19, 13:19, :3] = (214, 214, 214)
s.tiles(own); s.smear('105F8A 187FA8 5CD0E4 C4F8FF FFFFFF'); s.save()
