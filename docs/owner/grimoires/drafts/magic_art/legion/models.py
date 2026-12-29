"""Legion Magic figures (own blocky designs): suits of armour shaped like chess pieces, a mounted knight, the great lance, the war banner,
the rook's stone blocks and the merged colossus. Run: bv/bin/python -W ignore models.py out"""
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 0.62
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['ivory'] = ramp('5E4A58 8E7684 C0AAB4 E4D4D6 F8EEEA FFFFFF')
R['ebony'] = ramp('100810 1E101E 301C30 482C46 684460 8A6480')
R['crimson'] = ramp('400410 74082A B01438 DC2A4A FF5468 FF98A0')
R['mail'] = ramp('22202E 3A3848 585668 7C7A8E A6A4B6')

def cube(b, x, y, z, w, h, d, mat, art='plate', rot=(0, 0, 0), at=None): box(b, x, y - h / 2, z, w, h, d, mat, rot=rot, at=at, art=art)      # y = middle

def legs(lr, ll):
    for j, x in ((lr, -3.2), (ll, 3.2)):
        cube(j, x, 8.5, 0, 4.4, 8, 4.6, 'mail', art='bands'); cube(j, x, 3.4, .2, 5.2, 7, 5.6, 'ivory'); cube(j, x, 1.2, 1.2, 5.6, 2.4, 7.4, 'ebony'); cube(j, x, 7.6, 2.4, 3.6, 2.8, 1.8, 'crimson')

def trunk(b, wide=1.0):
    cube(b, 0, 13.4, 0, 12 * wide, 3.6, 8, 'ivory', art='bands'); cube(b, 0, 11, 4.2, 4, 7, .8, 'crimson', art='flow'); cube(b, 0, 11, -4.2, 6, 7, .8, 'crimson', art='flow')
    cube(b, 0, 16.4, 0, 9 * wide, 3, 6.4, 'ebony'); cube(b, 0, 22.4, 0, 12 * wide, 9.4, 8, 'ivory'); cube(b, 0, 22.4, 4.3, 5.4, 6, .8, 'crimson', art='gem'); cube(b, 0, 27.8, 0, 13.4 * wide, 1.8, 9.4, 'gold')

def arm(j, x, big=1.0):
    s = 1 if x > 0 else -1
    cube(j, x, 25.4, 0, 6 * big, 5 * big, 7.4 * big, 'ivory'); cube(j, x + s * .8, 28.2, 0, 4 * big, 1.6, 5.4 * big, 'crimson'); cube(j, x + s * .4, 19.6, 0, 3.6, 7, 4, 'mail', art='bands'); cube(j, x + s * .5, 14.8, .6, 4.6, 5, 5.2, 'ivory')

def body(name, tall=1.0):
    model(name); b = bone('body', -1, 0, 0, 0); lr = bone('legR', b, -3.2, 12, 0); ll = bone('legL', b, 3.2, 12, 0); ar = bone('armR', b, -8.5, 25, 0); al = bone('armL', b, 8.5, 25, 0)
    return b, lr, ll, ar, al

def slit(b, y, z, w=6): cube(b, 0, y, z, w, 1.5, .7, 'light', art=None); cube(b, 0, y - 2.4, z, 1.3, 3.4, .7, 'ebony', art=None)

# ---------------------------------------------------------------- pawn: round helm, long spear, round-shouldered shield
b, lr, ll, ar, al = body('legion_pawn'); legs(lr, ll); trunk(b)
cube(b, 0, 34, 0, 9, 9, 9, 'ivory'); cube(b, 0, 34, 0, 11, 5.4, 6.4, 'ivory'); cube(b, 0, 34, 0, 6.4, 5.4, 11, 'ivory'); cube(b, 0, 39.4, 0, 5.6, 2, 5.6, 'gold'); slit(b, 34.6, 5.7)
arm(ar, -8.8); arm(al, 8.8)
cube(ar, -10, 27, 2.6, 1.6, 40, 1.6, 'timber', art='bands'); cube(ar, -10, 48.4, 2.6, 4, 3.6, 2, 'ivory'); cube(ar, -10, 52, 2.6, 2.6, 4.4, 1.4, 'ivory'); cube(ar, -10, 55.6, 2.6, 1.2, 3, 1, 'ivory'); cube(ar, -10, 46, 2.6, 5.6, 1.4, 2.6, 'gold'); cube(ar, -10, 43.4, .2, .7, 4, 4, 'crimson', art='flow')
cube(al, 11.2, 19, 4.6, 10, 13, 1.8, 'ivory'); cube(al, 11.2, 11.4, 4.6, 6.4, 2.4, 1.8, 'ivory'); cube(al, 11.2, 19, 5.7, 2.4, 11, .7, 'crimson', art=None); cube(al, 11.2, 21, 5.8, 8, 2.4, .7, 'crimson', art=None); cube(al, 11.2, 26, 4.6, 10.8, 1.4, 2.4, 'gold')

# ---------------------------------------------------------------- rook: a tower for a head, tower pauldrons, a wall of a shield
b, lr, ll, ar, al = body('legion_rook'); legs(lr, ll); trunk(b, 1.15)
cube(b, 0, 31.5, 0, 9, 5, 9, 'ivory', art='bands'); cube(b, 0, 36, 0, 12, 4.4, 12, 'ivory')
for x in (-4.5, 4.5):
    for z in (-4.5, 4.5): cube(b, x, 39.8, z, 3.4, 3.4, 3.4, 'ivory')
slit(b, 33, 4.8); cube(b, 0, 36, 6.2, 8, 1.2, .5, 'gold')
for j, x in ((ar, -10), (al, 10)):
    arm(j, x, 1.25)
    for dx in (-2.4, 2.4): cube(j, x + dx, 30.4, 0, 2, 2.6, 6, 'ivory')
cube(al, 11.6, 17.5, 5.6, 12, 22, 2.4, 'ivory', art='bands'); cube(al, 11.6, 29.6, 5.6, 3, 2.6, 2.4, 'ivory'); cube(al, 6.9, 29.6, 5.6, 2.6, 2.6, 2.4, 'ivory'); cube(al, 16.3, 29.6, 5.6, 2.6, 2.6, 2.4, 'ivory'); cube(al, 11.6, 17.5, 7.1, 3, 16, .6, 'crimson', art=None)
cube(ar, -11.5, 19, 3.5, 2, 30, 2, 'timber', art='bands'); cube(ar, -11.5, 36, 3.5, 7, 6, 6, 'mail'); cube(ar, -11.5, 36, 3.5, 7.6, 1.6, 6.6, 'gold')

# ---------------------------------------------------------------- bishop: a mitre with its slanting cut, a crosier
b, lr, ll, ar, al = body('legion_bishop'); legs(lr, ll); trunk(b, .92)
cube(b, 0, 32, 0, 8, 6, 8, 'ivory'); cube(b, 0, 37.4, 0, 9.4, 5, 7.6, 'ivory'); cube(b, 0, 42, 0, 7, 4.4, 6, 'ivory'); cube(b, 0, 45.6, 0, 4.4, 3.2, 4.4, 'ivory'); cube(b, 0, 48.4, 0, 2.6, 2.6, 2.6, 'gold'); slit(b, 32.6, 4.3, 5)
cube(b, .6, 39.8, 4, 2, 11, .6, 'crimson', art=None, rot=(0, 0, -34)); cube(b, 0, 35.2, 0, 10.2, 1.4, 8.4, 'gold')
arm(ar, -8.4); arm(al, 8.4)
cube(ar, -9.6, 25, 2.8, 1.6, 44, 1.6, 'gold', art='bands'); cube(ar, -9.6, 48, 2.8, 6, 2, 1.8, 'gold'); cube(ar, -7.4, 51, 2.8, 2, 6, 1.8, 'gold'); cube(ar, -10, 53.6, 2.8, 6, 2, 1.8, 'gold'); cube(ar, -12.4, 51.4, 2.8, 2, 3, 1.8, 'gold'); cube(ar, -9.6, 50.6, 2.8, 2.2, 2.2, 2.2, 'light', art=None)
cube(b, -3.6, 18, -4.8, 3.4, 20, .8, 'crimson', art='flow'); cube(b, 3.6, 18, -4.8, 3.4, 20, .8, 'crimson', art='flow')

# ---------------------------------------------------------------- knight on foot: a horse's head for a helm, a sword
b, lr, ll, ar, al = body('legion_knight'); legs(lr, ll); trunk(b)
cube(b, 0, 33, -.6, 7, 9, 7.4, 'ivory', rot=(12, 0, 0)); cube(b, 0, 40, 1, 7.6, 7, 8.4, 'ivory'); cube(b, 0, 38.6, 7.6, 5.4, 4.8, 6, 'ivory'); cube(b, 0, 36.4, 9, 4.6, 1.4, 4, 'ebony'); cube(b, -2.6, 45.4, -.4, 1.8, 4.4, 2.2, 'ivory'); cube(b, 2.6, 45.4, -.4, 1.8, 4.4, 2.2, 'ivory')
for y, z, h in ((43, -3.6, 5), (38.4, -5.4, 6), (33, -5.6, 6)): cube(b, 0, y, z, 2, h, 3, 'crimson', art='flow')
for x in (-3.9, 3.9): cube(b, x, 41, 2.6, .5, 1.8, 2.4, 'light', art=None)
arm(ar, -8.8); arm(al, 8.8)
cube(ar, -10, 16, 3.2, 1.8, 6, 1.8, 'ebony'); cube(ar, -10, 19.8, 3.2, 7, 1.8, 2.4, 'gold'); cube(ar, -10, 32, 3.2, 3.4, 22, 1.2, 'ivory'); cube(ar, -10, 44.4, 3.2, 1.8, 3, 1, 'ivory'); cube(ar, -10, 31, 3.2, 1, 19, 1.5, 'crimson', art=None)
cube(al, 11.2, 20, 4.6, 9, 11, 1.8, 'ivory'); cube(al, 11.2, 20, 5.7, 4, 6, .7, 'gold', art='gem')

# ---------------------------------------------------------------- queen: a flaring gown of plates, a high coronet, a sceptre; she floats
def royal(name, king):
    model(name); b = bone('body', -1, 0, 0, 0); cp = bone('cape', b, 0, 27, -4); d = bone('spare', b, 0, 0, 0); ar = bone('armR', b, -8, 25, 0); al = bone('armL', b, 8, 25, 0)
    for y, w, h in ((2.6, 19, 4), (6.6, 16.4, 4), (10.4, 13.6, 4), (13.8, 11, 3.2)): cube(b, 0, y, 0, w, h, w * .72, 'ivory'); cube(b, 0, y - h / 2 + .4, 0, w + .8, .9, w * .72 + .8, 'crimson', art=None)
    for x in (-6, 0, 6): cube(b, x, 6.4, 6.6, 2.4, 9, 1.2, 'crimson', art='flow', rot=(-16, 0, 0))
    cube(b, 0, 17, 0, 7, 4, 5, 'gold'); cube(b, 0, 22.4, 0, 10.6, 7.6, 7, 'ivory'); cube(b, 0, 22.8, 3.8, 3.6, 4.4, .8, 'crimson', art='gem'); cube(b, 0, 27, 0, 12, 1.8, 8, 'gold')
    cube(b, 0, 32.6, 0, 8, 9, 8, 'ivory'); slit(b, 33.4, 4.3, 5.4); cube(b, 0, 38, 0, 10, 2.4, 10, 'gold')
    if king:
        cube(b, 0, 40.6, 0, 8.4, 3, 8.4, 'crimson'); cube(b, 0, 46.4, 0, 2.2, 9, 2.2, 'gold'); cube(b, 0, 47.4, 0, 7, 2.2, 2.2, 'gold')
    else:
        for x, z, h in ((-4.2, 4.2, 4.6), (4.2, 4.2, 4.6), (-4.2, -4.2, 4.6), (4.2, -4.2, 4.6), (0, 4.6, 7), (0, -4.6, 7), (-4.6, 0, 6), (4.6, 0, 6)): cube(b, x, 39 + h / 2, z, 1.8, h, 1.8, 'gold'); cube(b, x, 39.6 + h, z, 2.4, 2.4, 2.4, 'light' if x == 0 else 'crimson', art=None)
    for x in (-6, 6): cube(b, x, 29.6, -3.6, 4, 8, 2, 'crimson', art='plate', rot=(0, 0, -16 if x > 0 else 16))
    cube(cp, 0, 19.6, -5.4, 14, 15, 1.2, 'crimson', art='flow', rot=(10, 0, 0)); cube(cp, 0, 8.4, -8.4, 17, 9.4, 1.2, 'crimson', art='flow', rot=(20, 0, 0)); cube(cp, 0, 19.6, -4.7, 15.4, 1.4, 1.2, 'gold', art=None)
    arm(ar, -8); arm(al, 8)
    if king:
        cube(ar, -9.4, 18, 3.4, 2, 7, 2, 'ebony'); cube(ar, -9.4, 22, 3.4, 9, 2.2, 2.6, 'gold'); cube(ar, -9.4, 39, 3.4, 4.6, 32, 1.4, 'ivory'); cube(ar, -9.4, 56.4, 3.4, 2.4, 3, 1.2, 'ivory'); cube(ar, -9.4, 38, 3.4, 1.2, 28, 1.8, 'crimson', art=None)
    else:
        cube(ar, -9.4, 27, 3, 1.6, 36, 1.6, 'gold', art='bands'); cube(ar, -9.4, 46.8, 3, 5, 5, 5, 'crimson', art='gem'); cube(ar, -9.4, 51, 3, 2, 3.4, 2, 'gold'); cube(ar, -9.4, 46.8, 3, 9, 1.4, 1.4, 'gold')
royal('legion_queen', False)
royal('legion_king', True)

# ---------------------------------------------------------------- the knight's gambit: a plated horse and its rider with a couched lance; middle at z 0, hooves at 0
model('legion_rider')
h = bone('horse', -1, 0, 0, 0); fr = bone('legFR', h, -4.6, 17, 9); fl = bone('legFL', h, 4.6, 17, 9); br = bone('legBR', h, -4.6, 17, -9); bl = bone('legBL', h, 4.6, 17, -9); hd = bone('neck', h, 0, 24, 10); ri = bone('rider', h, 0, 28, -2)
for j, x, z in ((fr, -4.6, 9), (fl, 4.6, 9), (br, -4.6, -9), (bl, 4.6, -9)):
    cube(j, x, 13, z, 4.6, 9, 5.6, 'ivory'); cube(j, x, 6.6, z + .2, 3.2, 6, 3.6, 'mail', art='bands'); cube(j, x, 2.8, z + .5, 4, 3, 4.6, 'ivory'); cube(j, x, .7, z + .8, 4.8, 1.8, 5.6, 'ebony')
cube(h, 0, 20.6, 0, 13, 11, 24, 'ivory'); cube(h, 0, 21, 10, 14.4, 12, 6, 'ivory'); cube(h, 0, 20, -10, 14.4, 11, 7, 'ivory'); cube(h, 0, 15.4, 0, 13.8, 4, 17, 'crimson', art='flow'); cube(h, 0, 13, 0, 14, 1, 17.4, 'gold', art=None); cube(h, 0, 26.6, -2, 10, 1.6, 9, 'ebony')
cube(h, 0, 23, -15, 5, 6, 5, 'crimson', art='flow', rot=(28, 0, 0)); cube(h, 0, 16, -18.6, 4, 10, 3.6, 'crimson', art='flow', rot=(16, 0, 0))
cube(hd, 0, 29, 13, 7, 14, 8, 'ivory', rot=(30, 0, 0)); cube(hd, 0, 36, 19, 7.6, 7.6, 9, 'ivory'); cube(hd, 0, 32.8, 24.6, 5.6, 5.4, 7, 'ivory'); cube(hd, 0, 30.6, 26, 4.8, 1.6, 4.4, 'ebony'); cube(hd, -2.6, 41.4, 16.6, 1.8, 5, 2.4, 'ivory'); cube(hd, 2.6, 41.4, 16.6, 1.8, 5, 2.4, 'ivory'); cube(hd, 0, 38.4, 23, 8.2, 2, 3, 'gold')
for y, z in ((38.6, 14), (33.6, 10.4), (28.4, 7.8)): cube(hd, 0, y, z, 2.2, 6.6, 3.4, 'crimson', art='flow', rot=(30, 0, 0))
for x in (-3.9, 3.9): cube(hd, x, 37, 21.6, .5, 2, 2.6, 'light', art=None)
cube(ri, 0, 32, -2, 9, 9, 7, 'ivory'); cube(ri, 0, 32.4, 1.8, 4, 5, .8, 'crimson', art='gem'); cube(ri, 0, 37, -2, 11, 1.8, 8, 'gold'); cube(ri, 0, 42, -2, 8, 8, 8, 'ivory'); cube(ri, 0, 42.4, 2.3, 5.6, 1.4, .6, 'light', art=None); cube(ri, 0, 48, -3, 2, 5, 7, 'crimson', art='flow'); cube(ri, 0, 30, -7, 9, 16, 1, 'crimson', art='flow', rot=(38, 0, 0))
for x in (-7, 7): cube(ri, x, 35, -2, 5, 4.6, 6, 'ivory'); cube(ri, x * 1.04, 28, -.6, 3.6, 9, 4, 'mail', art='bands'); cube(ri, x * 1.05, 25, 2.4, 4.4, 4, 5, 'ivory')
cube(ri, -8.6, 26, 12, 2.4, 2.4, 30, 'timber', art='bands'); cube(ri, -8.6, 26, 3, 5.4, 5.4, 2, 'gold'); cube(ri, -8.6, 26, 29, 3.2, 3.2, 5, 'ivory'); cube(ri, -8.6, 26, 33, 1.6, 1.6, 4, 'ivory'); cube(ri, -8.6, 28.6, 24, .7, 3.6, 6, 'crimson', art='flow')
cube(ri, 8.6, 31, 0, 1.8, 12, 9, 'ivory'); cube(ri, 9.7, 31, 0, .7, 8, 2.4, 'crimson', art=None); cube(ri, 9.8, 31, 0, .7, 2.4, 7, 'crimson', art=None)

# ---------------------------------------------------------------- the great lance, point along +z, grip at 0
model('legion_lance')
s = bone('lance', -1, 0, 0, 0)
cube(s, 0, 0, -14, 4.6, 4.6, 3, 'gold'); cube(s, 0, 0, -9, 3, 3, 8, 'ebony', art='bands'); cube(s, 0, 0, -3.6, 13, 13, 2.6, 'gold'); cube(s, 0, 0, -1.6, 9.4, 9.4, 1.6, 'crimson')
for i, (z, w) in enumerate(((3, 8.4), (9.4, 7.4), (15.8, 6.4), (22.2, 5.4), (28.4, 4.4), (34.2, 3.4))): cube(s, 0, 0, z, w, w, 6.6, 'ivory' if i % 2 == 0 else 'crimson', rot=(0, 0, 45 if i % 2 else 0))
cube(s, 0, 0, 40, 2.6, 2.6, 5.6, 'ivory'); cube(s, 0, 0, 44.4, 1.3, 1.3, 3.6, 'light', art=None)

# ---------------------------------------------------------------- the commander's banner: a pole, a cross bar, cloth in three pieces that wave
model('legion_banner')
po = bone('pole', -1, 0, 0, 0); c1 = bone('cloth1', po, 0, 72, 0); c2 = bone('cloth2', c1, 0, 58, 0); c3 = bone('cloth3', c2, 0, 44, 0)
cube(po, 0, 41, -1.4, 3, 82, 3, 'timber', art='bands'); cube(po, 0, 1.6, -1.4, 8, 3.2, 8, 'gold'); cube(po, 0, 73.4, -.6, 36, 2.6, 2.6, 'gold'); cube(po, -18.6, 73.4, -.6, 3.4, 3.8, 3.8, 'gold', art='gem'); cube(po, 18.6, 73.4, -.6, 3.4, 3.8, 3.8, 'gold', art='gem')
cube(po, 0, 85, -1.4, 5.4, 5.4, 5.4, 'ivory'); cube(po, 0, 90, -1.4, 3, 5, 3, 'ivory'); cube(po, 0, 93.6, -1.4, 1.4, 3, 1.4, 'gold')
for j, y in ((c1, 65), (c2, 51), (c3, 37)):
    cube(j, 0, y, .2, 28, 14, 1, 'crimson', art='flow')
    for x in (-13, 13): cube(j, x, y, .3, 2.2, 14, 1.4, 'gold', art=None)
cube(c1, 0, 66, 1, 14, 2.6, .8, 'gold'); cube(c1, -6, 69.4, 1, 2.4, 4.6, .8, 'gold'); cube(c1, 0, 70, 1, 2.4, 6, .8, 'gold'); cube(c1, 6, 69.4, 1, 2.4, 4.6, .8, 'gold')
cube(c2, 0, 56.6, 1, 8, 7, .8, 'ivory'); cube(c2, 0, 50.6, 1, 5, 5.4, .8, 'ivory'); cube(c2, 0, 46.4, 1, 11, 3.2, .8, 'ivory'); cube(c2, 0, 60.6, 1, 2, 2.6, .8, 'ivory')
for x, h in ((-10, 9), (0, 13), (10, 9)): cube(c3, x, 30 - h / 2, .2, 7.6, h, 1, 'crimson', art='flow'); cube(c3, x, 30 - h - .6, .2, 4, 2.4, 1.2, 'gold', art=None)

# ---------------------------------------------------------------- one block of rook's stone (16 = one block), and the battlement that crowns it
model('legion_brick')
s = bone('brick', -1, 0, 0, 0)
cube(s, 0, 8, 0, 15.2, 15.6, 15.2, 'mail', art=None)
for y, parts in ((4, ((-4, 7.6), (4, 7.6))), (12, ((-6, 3.6), (0, 7.6), (6, 3.6)))):
    for x, w in parts: cube(s, x, y, 0, w, 7.4, 16.2, 'ivory')
model('legion_merlon')
s = bone('merlon', -1, 0, 0, 0)
cube(s, 0, 2, 0, 17.6, 4, 17.6, 'ivory'); cube(s, 0, .4, 0, 18.4, 1, 18.4, 'gold', art=None)
for x in (-5.8, 5.8):
    for z in (-5.8, 5.8): cube(s, x, 7, z, 5.4, 6.4, 5.4, 'ivory'); cube(s, x, 10.6, z, 6, 1.2, 6, 'crimson', art=None)

# ---------------------------------------------------------------- the End Empress: every soldier in one, about 96 high
model('legion_colossus')
b = bone('body', -1, 0, 0, 0); hd = bone('head', b, 0, 70, 0); ar = bone('armR', b, -20, 63, 0); al = bone('armL', b, 20, 63, 0); lr = bone('legR', b, -8, 30, 0); ll = bone('legL', b, 8, 30, 0); cp = bone('cape', b, 0, 66, -9)
for j, x in ((lr, -8), (ll, 8)):
    cube(j, x, 24, 0, 11, 14, 12, 'mail', art='bands'); cube(j, x, 11, 0, 13, 18, 14, 'ivory'); cube(j, x, 2.6, 2, 15, 5.2, 19, 'ebony'); cube(j, x, 19, 6.6, 9, 8, 3.6, 'crimson'); cube(j, x, 11, 7.4, 3, 14, 1, 'gold', art=None)
cube(b, 0, 33, 0, 30, 9, 17, 'ivory', art='bands'); cube(b, 0, 27, 9.4, 10, 18, 2, 'crimson', art='flow', rot=(-8, 0, 0)); cube(b, 0, 41, 0, 21, 8, 13, 'ebony')
cube(b, 0, 55, 0, 32, 21, 18, 'ivory'); cube(b, 0, 55, 9.6, 13, 14, 2, 'crimson', art='gem'); cube(b, 0, 66.6, 0, 36, 4, 21, 'gold'); cube(b, 0, 47, 9.2, 22, 2.4, 1.4, 'gold')
for x in (-11, 11): cube(b, x, 56, 9.4, 3, 17, 1.4, 'gold', art=None, rot=(0, 0, 18 if x < 0 else -18))
cube(hd, 0, 78, 0, 17, 17, 16, 'ivory'); cube(hd, 0, 79.6, 8.4, 13, 3, 1, 'light', art=None); cube(hd, 0, 74, 8.4, 2.6, 8, 1, 'ebony', art=None); cube(hd, 0, 88, 0, 20, 4.4, 19, 'gold')
for x, z, h in ((-8, 8, 9), (8, 8, 9), (-8, -8, 9), (8, -8, 9), (0, 9, 14), (0, -9, 14), (-9, 0, 11), (9, 0, 11)): cube(hd, x, 89 + h / 2, z, 3.6, h, 3.6, 'gold'); cube(hd, x, 90 + h, z, 4.8, 4.8, 4.8, 'crimson', art=None)
for j, x, s in ((ar, -23, -1), (al, 23, 1)):
    cube(j, x, 64, 0, 15, 13, 17, 'ivory'); cube(j, x + s * 2, 72, 0, 11, 4, 12, 'ivory')
    for dx in (-4, 4): cube(j, x + s * 2 + dx, 76, 0, 3.4, 5, 12, 'ivory')
    cube(j, x + s, 49, 0, 9, 17, 10, 'mail', art='bands'); cube(j, x + s * 1.5, 35, 1, 13, 14, 14, 'ivory'); cube(j, x + s * 1.5, 25, 1, 11, 7, 12, 'ebony'); cube(j, x + s * 1.5, 41, 1, 14, 2.4, 15, 'crimson')
cube(cp, 0, 46, -11.6, 36, 40, 2, 'crimson', art='flow', rot=(9, 0, 0)); cube(cp, 0, 15, -17.6, 44, 24, 2, 'crimson', art='flow', rot=(17, 0, 0)); cube(cp, 0, 65, -10.6, 38, 3, 2, 'gold', art=None)
# her flanks: red hangings, gold bands and a gem, so she is as rich from the side
for x, s in ((-1, -1), (1, 1)):
    cube(b, x * 16.4, 52, 0, 1, 19, 11, 'crimson', art='flow'); cube(b, x * 16.8, 61, 0, 1, 2.4, 13, 'gold', art=None); cube(b, x * 15.4, 29, 0, 1.4, 14, 12, 'crimson', art='flow', rot=(0, 0, x * 8)); cube(b, x * 16, 33, 0, 1, 2.4, 17.6, 'gold', art=None)
    cube(hd, x * 8.8, 78, 0, 1, 7, 7, 'crimson', art='gem')
for j, x in ((ar, -1), (al, 1)): cube(j, x * 31, 64, 0, 1.2, 9, 12, 'crimson', art='gem'); cube(j, x * 31, 57.4, 0, 2, 2, 18, 'gold', art=None)
# the sceptre stands in her right hand, butt near the ground
cube(ar, -26, 48, 9, 4, 84, 4, 'gold', art='bands'); cube(ar, -26, 94, 9, 13, 13, 13, 'crimson', art='gem'); cube(ar, -26, 94, 9, 22, 3.4, 3.4, 'gold'); cube(ar, -26, 105, 9, 5, 9, 5, 'gold'); cube(ar, -26, 5, 9, 7, 5, 7, 'gold')

# ---------------------------------------------------------------- the small ranks: the same pieces with fewer boxes, for when eight stand at once
def small(name, piece):
    b, lr, ll, ar, al = body(name)
    if piece in ('queen', 'king'):
        for y, w, h in ((3.6, 18, 6), (9.4, 14.4, 5.6), (13.8, 11, 3.6)): cube(b, 0, y, 0, w, h, w * .72, 'ivory', art='bands')
        cube(b, 0, 9, 6.4, 4, 13, 1, 'crimson', art='flow', rot=(-14, 0, 0))
    else:
        for j, x in ((lr, -3.2), (ll, 3.2)): cube(j, x, 7, 0, 4.6, 10, 5, 'mail', art='bands'); cube(j, x, 1.6, 1, 5.6, 3.4, 7, 'ebony')
        cube(b, 0, 13.6, 0, 12, 4, 8, 'ivory', art='bands')
    w = 14 if piece == 'rook' else 11.6
    cube(b, 0, 22, 0, w, 12.4, 8, 'ivory'); cube(b, 0, 22.4, 4.4, 4.6, 6, .8, 'crimson', art='gem'); cube(b, 0, 28.6, 0, w + 1.6, 1.8, 9.4, 'gold')
    for j, x in ((ar, -9), (al, 9)): cube(j, x, 25.4, 0, 6, 5.4, 7.4, 'ivory'); cube(j, x, 18, .3, 3.8, 10, 4.4, 'mail', art='bands')
    if piece == 'pawn':
        cube(b, 0, 34, 0, 9, 9, 9, 'ivory'); cube(b, 0, 39.2, 0, 5.6, 2, 5.6, 'gold'); slit(b, 34.6, 4.7)
    if piece == 'rook':
        cube(b, 0, 33.6, 0, 11, 9, 11, 'ivory', art='bands'); slit(b, 34, 5.8)
        for x in (-4, 4):
            for z in (-4, 4): cube(b, x, 39.8, z, 3.4, 3.6, 3.4, 'ivory')
    if piece == 'bishop':
        for y, a, h in ((32, 8.4, 6), (37.4, 9.4, 5), (42, 6.6, 4.4), (45.8, 3.8, 3.2)): cube(b, 0, y, 0, a, h, a * .82, 'ivory')
        slit(b, 32.4, 4.4, 5); cube(b, .6, 39.4, 3.9, 1.8, 10, .6, 'crimson', art=None, rot=(0, 0, -34))
    if piece == 'knight':
        cube(b, 0, 36, -.4, 7.4, 13, 7.8, 'ivory', rot=(10, 0, 0)); cube(b, 0, 40, 5.6, 6, 5.4, 9, 'ivory'); cube(b, -2.6, 45, -.4, 1.8, 4.4, 2.2, 'ivory'); cube(b, 2.6, 45, -.4, 1.8, 4.4, 2.2, 'ivory'); cube(b, 0, 38, -5, 2.4, 14, 3, 'crimson', art='flow')
        for x in (-4, 4): cube(b, x, 41, 2.6, .5, 1.8, 2.4, 'light', art=None)
    if piece in ('queen', 'king'):
        cube(b, 0, 33.4, 0, 8, 9, 8, 'ivory'); slit(b, 34, 4.3, 5.4); cube(b, 0, 39, 0, 10, 2.4, 10, 'gold')
        if piece == 'king': cube(b, 0, 45.4, 0, 2.2, 10, 2.2, 'gold'); cube(b, 0, 46.4, 0, 7, 2.2, 2.2, 'gold')
        else:
            for x, z in ((-4, 4), (4, 4), (-4, -4), (4, -4)): cube(b, x, 43, z, 2, 6, 2, 'gold')
            cube(b, 0, 44, 0, 3, 3, 3, 'crimson', art=None)
    if piece == 'pawn': cube(ar, -10.4, 30, 2.6, 1.6, 44, 1.6, 'timber', art='bands'); cube(ar, -10.4, 54.6, 2.6, 3.6, 6, 1.6, 'ivory'); cube(al, 11.4, 19, 4.6, 10, 14, 1.8, 'ivory'); cube(al, 11.4, 19, 5.7, 2.6, 10, .7, 'crimson', art=None)
    elif piece == 'rook': cube(al, 12, 17.5, 5.4, 11, 22, 2.4, 'ivory', art='bands'); cube(al, 12, 17.5, 6.9, 3, 15, .6, 'crimson', art=None); cube(ar, -11, 26, 3, 2, 26, 2, 'timber', art='bands'); cube(ar, -11, 40, 3, 7, 6, 6, 'mail')
    elif piece == 'bishop': cube(ar, -10, 27, 2.8, 1.6, 44, 1.6, 'gold', art='bands'); cube(ar, -10, 51, 2.8, 6, 2, 1.8, 'gold'); cube(ar, -7.8, 53.6, 2.8, 2, 4, 1.8, 'gold')
    elif piece == 'queen': cube(ar, -10, 29, 3, 1.6, 36, 1.6, 'gold', art='bands'); cube(ar, -10, 49, 3, 5, 5, 5, 'crimson', art='gem')
    else: cube(ar, -10, 38, 3.4, 4.6, 32, 1.4, 'ivory'); cube(ar, -10, 22, 3.4, 9, 2.2, 2.6, 'gold')
    if piece in ('queen', 'king'): cube(b, 0, 16, -5.6, 15, 24, 1.2, 'crimson', art='flow', rot=(12, 0, 0))
for n, k in (('p', 'pawn'), ('r', 'rook'), ('n', 'knight'), ('b', 'bishop'), ('q', 'queen'), ('k', 'king')): small('legion_s' + n, k)

# ---------------------------------------------------------------- squares torn off the board: ivory, crimson, ebony (16 = one block, middle at 0)
for name, mat, rim in (('legion_sqw', 'ivory', 'gold'), ('legion_sqr', 'crimson', 'ivory'), ('legion_sqb', 'ebony', 'mail')):
    model(name); s = bone('square', -1, 0, 0, 0)
    cube(s, 0, 0, 0, 16, 7, 16, mat); cube(s, 0, 3.8, 0, 9, 1, 9, rim, art='plate'); cube(s, 0, 0, 0, 16.8, 1.2, 16.8, 'ebony' if mat != 'ebony' else 'gold', art=None)

# ---------------------------------------------------------------- the great shield of the rank, its face to +z, middle at 0
model('legion_shield')
s = bone('shield', -1, 0, 0, 0)
cube(s, 0, 4, 0, 34, 30, 4, 'ivory')
for i, w in enumerate((28, 20, 11)): cube(s, 0, -13.5 - i * 5, 0, w, 5.4, 4, 'ivory')
cube(s, 0, 20.4, .4, 38, 4, 5.4, 'gold', art='bands')
for x in (-17.6, 17.6): cube(s, x, 4, .4, 2.6, 30, 5, 'gold', art='bands')
cube(s, 0, 2, 2.6, 7, 34, 2, 'crimson'); cube(s, 0, 8, 2.8, 27, 7, 2, 'crimson'); cube(s, 0, 8, 4.2, 9, 9, 2, 'gold', art='gem')
for x in (-12.5, 12.5):
    for y in (16, -5): cube(s, x, y, 2.4, 3, 3, 1.4, 'gold', art=None)

# ---------------------------------------------------------------- the great chess knight: a stepped foot, a horse's head in profile; foot at 0, face to +z
model('legion_steed')
s = bone('steed', -1, 0, 0, 0)
cube(s, 0, 2.5, 0, 30, 5, 30, 'ivory'); cube(s, 0, 5.8, 0, 31, 1.6, 31, 'gold', art='bands'); cube(s, 0, 9, 0, 23, 5, 23, 'ivory'); cube(s, 0, 12.6, 0, 25, 2.2, 25, 'crimson')
cube(s, 0, 22, -3, 15, 18, 16, 'ivory', rot=(10, 0, 0)); cube(s, 0, 35, 0, 13, 16, 14, 'ivory', rot=(20, 0, 0)); cube(s, 0, 46, 5, 13, 13, 17, 'ivory'); cube(s, 0, 42.5, 17, 10, 10, 13, 'ivory', rot=(22, 0, 0)); cube(s, 0, 36.5, 17, 8, 2.6, 10, 'ebony', rot=(22, 0, 0))
for x in (-4.4, 4.4): cube(s, x, 56, 0, 3.4, 9, 4.6, 'ivory'); cube(s, x * 1.54, 48.5, 9, .9, 3.4, 4.4, 'light', art=None)
for y, z, h in ((52, -6, 10), (43, -10, 11), (33, -11, 11), (23, -13, 9)): cube(s, 0, y, z, 4, h, 6, 'crimson', art='flow', rot=(18, 0, 0))
cube(s, 0, 52.6, 8, 14, 2.2, 5, 'gold')

finish(sys.argv[1], 'magic_kit_draft', 512)
import numpy as np
sys.path.insert(0, __import__('os').path.dirname(__import__('os').path.abspath(__file__))); from sheet import Sheet, metal
def silk(u, e, R):
    q = e + .10 * np.sin(u * 5 + 1) + .04 * np.sin(u * 11); o = np.zeros(e.shape + (3,)); o[:] = R[2]
    for lo, k in ((-.6, 3), (.05, 4), (.62, 5)): o[q > lo] = R[k]
    o[np.abs(q + .2) < .07] = R[1]; o[np.abs(q - .42) < .05] = R[5]; o[np.abs(u) > .88] = R[1]; return o
s = Sheet(sys.argv[1] + '/magic_kit_draft.png')
s.env(0, silk, '400410 74082A B01438 DC2A4A FF5468 FF98A0'); s.env(1, metal, '5A3A02 946202 D09204 E8B848 FFE8A0 FFFCE6'); s.env(2, silk, '100810 2C1C30 4A0C22 6E0620 8A1430 B02848'); s.env(3, silk, '8E7684 C0AAB4 E4D4D6 F2E6E2 FFF8F4 FFFFFF')
own = np.full((32, 32, 4), 255.); own[..., :3] = (170, 170, 170); own[2:30, 2:30, :3] = (236, 236, 236); own[5:27, 5:27, :3] = (255, 255, 255); own[13:19, 13:19, :3] = (214, 214, 214)
s.tiles(own); s.smear('74082A B01438 DC2A4A FF98A0 FFFFFF'); s.save()
