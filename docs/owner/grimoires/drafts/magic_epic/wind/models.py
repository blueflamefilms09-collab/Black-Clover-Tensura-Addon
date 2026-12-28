import sys, math, numpy as np
sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
from spell_lib import *
for k, c in {'leaf': '0A2A18 1A5228 3A8A36 74C048 B4E674 EEFFC0', 'pale': '2E5C34 5E9A50 9ACC70 CDF09C EEFFCC FFFFF0', 'night': '020C10 06181E 0C2A30 164248 2E6468', 'pine': '03100B 082219 113B28 1C5A38 2F7E48', 'down': '6E8F62 A9CC93 D6F0BE F2FFE2 FFFFFF',
             'frost': '23464A 4B7A7C 84B0A8 BFDED0 E6F8EC FFFFFF', 'chill': '061E26 0E383E 1D5A5C 3F8884 84C2B6 D8FAEC', 'snow': '6E9498 A8C8C8 D8ECE6 F6FFFB FFFFFF', 'iron': '0A1414 16262A 2A4248 4A6A6E 7E9E9C',
             'black': '08070C 121018 1E1B26 2C2836 3E394A', 'coat': '14131C 201E2C 2E2B3E 403C54 565070', 'skn': '8E5E42 B98260 DBA57E F0C4A0 FBDcc0', 'soil': '2A190E 442A18 63401F 855A2E A87A44', 'turf': '1C3E12 2F611C 49862A 6CAE3E 96D25A'}.items():
    R[k] = np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in c.split()], float)

def body(wings):
    """the joints of a player, front +z, its left is +x; every set of armour has the same ones"""
    hip = bone('hip', -1, 0, 12, 0); chest = bone('chest', hip, 0, 12, 0); head = bone('head', chest, 0, 24, 0); ar = bone('armR', chest, -5.9, 22.6, 0); al = bone('armL', chest, 5.9, 22.6, 0)
    lr = bone('legR', hip, -2, 12, 0); ll = bone('legL', hip, 2, 12, 0); cape = bone('cape', chest, 0, 23, -2.6); hem = bone('hem', cape, 0, 13, -3.4); w = []
    for s in wings: a = bone('wing', chest, s * 2.6, 21, -3); w += [(s, a, bone('tip', a, s * 13, 28, -5))]
    return hip, chest, head, ar, al, lr, ll, cape, hem, w

# ---- the man himself (for the film only)
model('wind_man'); hip, chest, head, ar, al, lr, ll, cape, hem, w = body(())
box(chest, 0, 12, 0, 8, 12, 4, 'coat'); box(chest, 0, 12, 0, 8.3, 1.6, 4.3, 'black', art='belt'); box(chest, 0, 13.6, 2.05, 1.2, 10, .3, 'black')
box(head, 0, 24, 0, 8, 8, 8, 'skn'); box(head, 0, 29, 0, 8.7, 3.6, 8.7, 'black', art='hairs'); box(head, 0, 25, -3.2, 8.7, 5, 2.4, 'black', art='hairs')
for x, h, r in ((-3.2, 3, 8), (-1, 4, -6), (1.4, 3.4, 10), (3.4, 2.6, -8)): box(head, x, 29.4 - h, 4.3, 2.2, h, .7, 'black', rot=(0, 0, r))
for x, z, r, q in ((-2.6, 0, 18, 0), (0, 1, -6, 12), (2.6, -1, -20, 0), (0, -3, 0, -24)): box(head, x, 32, z, 2.6, 3, 3, 'black', rot=(q, 0, r))
for s in (1, -1): box(head, s * 1.9, 27, 4.02, 1.6, 1.2, .1, 'leaf')
for s, a, l in ((-1, ar, lr), (1, al, ll)):
    box(a, s * 5.95, 14, 0, 3.8, 9.9, 3.8, 'coat'); box(a, s * 5.95, 12.2, 0, 3.6, 2.2, 3.6, 'skn'); box(l, s * 2, 0, 0, 3.8, 12, 3.8, 'black'); box(l, s * 2, 0, .3, 4.1, 3, 4.5, 'black', art='boot')

def plume(b, x, y, z, w, l, d, mat, rot, tip='pale'):
    """a feather that is also a blade: a dark quill edge, a pale vane that narrows in three steps"""
    at = (x, y, z)
    box(b, x, y, z, w, l * .62, d, mat, rot=rot, at=at, art='hairs'); box(b, x, y + l * .6, z, w * .5, l * .40, d * .7, tip if tip == 'snow' else mat, rot=rot, at=at, art='hairs'); 
def crown(h, side, n, y, r, tall, mat, tip):
    """quills that hang in the air round the head: a band, and upright blades with a point above and a small one below"""
    for i in range(n):
        a = math.radians((8 + 164 * i / (n - 1)) if side else 360 * i / n); x, z = math.sin(a) * r, math.cos(a) * r; t = tall * (.78 + .22 * math.cos(4 * a) if not side else .72 + .28 * math.sin(a)); deg = math.degrees(a); rot = (0, deg, 0); at = (x, y, z)
        q = Euler((math.radians(0), math.radians(deg), 0)).to_matrix()
        def b_(dy, w, hh, d, m_, r2=0): box(h, x, y + dy, z, w, hh, d, m_, rot=(12, deg, r2), at=at)
        b_(-1.2, 1.1, t, .9, mat); b_(t - 1.4, 2.1, 1.5, .8, tip, 0); b_(t, 1.3, 1.7, .7, tip); b_(t + 1.6, .6, 1.3, .5, tip); b_(-2.6, .6, 1.5, .6, tip)
        step = (164 / (n - 1)) if side else 360 / n
        if not side or i < n - 1:
            c = math.radians(deg + step / 2); l = 2 * r * math.sin(math.radians(step / 2)) + .5; box(h, math.sin(c) * r * .985, y + .6, math.cos(c) * r * .985, l, 1.2, .8, tip, rot=(0, math.degrees(c), 0))
def wing(s, root, tip, big, mat, edge):
    """one wing: a bent arm of plates, and blades of wind that hang from it in a fan and close to one sheet"""
    box(root, s * 7.8, 23.4, -4.4, 13.5 * big, 3.4, 2.6, edge, rot=(0, s * 8, s * 36), at=(s * 2.6, 21, -3), art='plate'); box(tip, s * 21, 27, -5.4, 17 * big, 2.6, 2.1, edge, rot=(0, s * 4, s * 24), at=(s * 13, 28, -5), art='plate'); box(tip, s * 13, 26, -5, 4.4, 4.8, 3.6, mat, art='plate'); box(tip, s * 30.5, 27.4, -5.4, 5, 1.4, 1.4, 'snow' if mat == 'frost' else 'pale', rot=(0, s * 4, s * 24), at=(s * 13, 28, -5))
    for k in range(4): plume(root, s * (4.4 + 2.7 * k), 23 + 1.7 * k, -4.7 - .3 * (k % 2), 3.7, (13 + 4.4 * k) * big, .8, mat if k % 2 else ('night' if mat == 'frost' else 'pine'), (6, 0, s * (184 + 3 * k)), edge)
    for k in range(7): plume(tip, s * (14.4 + 2.5 * k), 28.6 + 1.0 * k, -5.7 - .3 * (k % 2), 4.2, (27 + 2.4 * k - (k > 4) * 5 * (k - 4)) * big, .8, mat if k % 2 == 0 else ('night' if mat == 'frost' else 'pine') if k == 3 else 'chill' if mat == 'frost' else 'leaf', (5, 0, s * (196 + 13 * k)), edge)

# ---- Zephyr: only his left half is turned to wind
model('wind_zephyr_armour'); hip, chest, head, ar, al, lr, ll, cape, hem, w = body((1,))
box(chest, 2.3, 17.4, .1, 4.9, 6.2, 5, 'pale', art='plate'); box(chest, 2.4, 13.4, .1, 4.5, 4, 4.7, 'leaf', art='plates'); box(chest, -1.1, 14.6, 2.3, 1.5, 9, .9, 'pale', rot=(0, 0, 24)); box(chest, .4, 20, 2.75, 2.6, 2.6, .9, 'leaf', rot=(0, 0, 45), art='plate'); box(chest, .4, 20.8, 3.2, 1, 1, .6, 'pale', rot=(0, 0, 45))
for i in range(9):          # a collar of down round the left side of the neck
    a = math.radians(-20 + 25 * i); x, z = math.sin(a) * 4.9, math.cos(a) * 3.9; box(chest, x, 22.2, z, 2.9, 3 + i % 2 * .8, 2.2, 'down' if i % 2 else 'pale', rot=(-16, math.degrees(a), (i * 37 % 20) - 10), art='down')
for k, (y, x, l) in enumerate(((21.6, 7.2, 8), (19.8, 8.2, 7.4), (18.2, 8.6, 6))): box(al, x + .8, y, -.6 - k * .3, l, 2, 6.6 - k * .5, 'pale' if k % 2 == 0 else 'leaf', rot=(0, 10, 24 + 16 * k), art='plate')
plume(al, 9, 22.4, -2, 2.6, 9, 1, 'leaf', (-52, 0, -26)); plume(al, 7, 23, -2.4, 2.4, 8, 1, 'pale', (-60, 0, -8))
box(al, 6, 12, 0, 4.7, 5.4, 4.7, 'pale', art='plates'); box(al, 6, 11.4, 0, 4.2, 1.4, 4.2, 'pine'); box(al, 8.7, 13, 0, 1, 7, 3, 'leaf', rot=(0, 0, -10), art='plate')
for k in range(3): box(al, 7.4, 12.5 + k * 1.6, -2.4 - k * .4, 1, 1.4, 4.4, 'pale', rot=(-38, 0, 0))
box(hip, 3.6, 7.6, .2, 3.4, 5.6, 5.4, 'pale', rot=(0, 0, 9), at=(3.4, 12.6, 0), art='plates'); box(hip, 2.2, 6.4, 2.7, 3.6, 6.4, .9, 'leaf', rot=(-10, 0, 5), at=(2, 12.6, 2.2), art='plate'); box(chest, 1.6, 11.6, .1, 6.4, 1.7, 5, 'pine', art='bands')
box(ll, 2, 0, .2, 4.6, 6.6, 4.8, 'pale', art='plates'); box(ll, 2, 6, 1.9, 3.4, 3.4, 1.6, 'leaf', rot=(0, 0, 45), art='plate'); box(ll, 2, 0, 1.6, 4.4, 2, 5, 'leaf', art='plate')
for k in range(2): plume(ll, 4.4, 4 + k * 1.4, -1.6, 2, 6 + k, .8, 'leaf', (-48, 0, -14 - 12 * k))
for k in range(4): box(cape, 4.9 - k * 2.05, 13 + k * .5, -3 - (k % 2) * .35, 2.2, 10 - k * .5, .7, 'leaf' if k % 2 else 'pine', art='hairs', rot=(0, 0, 3 - k)); box(hem, 5.2 - k * 2.15, 4.4 + k * 1.9, -3.4 - (k % 2) * .35, 2.2, 9 - k * 1.5, .7, 'leaf' if k % 2 else 'pine', art='hairs', rot=(0, 0, 4 - k * 2)); box(hem, 5.3 - k * 2.2, 2.6 + k * 2, -3.4, 1.2, 2.4, .6, 'pale')
crown(head, True, 6, 29.6, 6.2, 8.5, 'pale', 'pale')
wing(*w[0], 1.12, 'leaf', 'pale')

# ---- Boreas: the whole man, heavier, colder
model('wind_boreas_armour'); hip, chest, head, ar, al, lr, ll, cape, hem, w = body((1, -1))
box(chest, 0, 16.6, .2, 10, 7, 6, 'frost', art='plate'); box(chest, 0, 12, .1, 9, 5, 5.2, 'chill', art='plates'); box(chest, 0, 11.4, .1, 9.6, 1.8, 5.8, 'night', art='bands'); box(chest, 0, 10.8, 3, 3.2, 3.2, 1.2, 'snow', rot=(0, 0, 45))
for s in (1, -1):
    for k in range(3): box(chest, s * 2.4, 13.6 + k * 3.1, 3.2 + (k > 0) * .1, 1.3, 1.3, .8, 'snow')
for i in range(9):
    a = math.radians(40 * i); box(chest, math.sin(a) * 5.7, 22 + (i % 2) * .4, math.cos(a) * 4.7, 4.4, 3.6 + i % 3 * .6, 2.8, 'snow' if i % 2 else 'down', rot=(-22, 40 * i, (i * 53 % 24) - 12), art='down')
for s, a, l in ((-1, ar, lr), (1, al, ll)):
    for k, (y, x, n) in enumerate(((21.8, 7.4, 9), (19.4, 8.6, 8.4), (17.4, 9, 7))): box(a, s * (x + .8), y, 0, n, 2.6, 7.8 - k * .6, 'frost' if k % 2 == 0 else 'chill', rot=(0, 0, s * (16 + 18 * k)), art='plate')
    for k in range(2): plume(a, s * (6.6 + 2 * k), 23.4 - k * .8, -.6 - k, 2.8, 9 - k, 1.2, 'chill' if k % 2 else 'frost', (-40 - 8 * k, 0, s * (-10 - 18 * k)), 'snow')
    box(a, s * 6, 11.8, 0, 5.2, 6, 5.2, 'frost', art='plates'); box(a, s * 6, 17, 0, 5.8, 1.6, 5.8, 'snow', art='down'); box(a, s * 9.1, 12.4, 0, 1.2, 8, 3.4, 'chill', rot=(0, 0, s * -9), art='plate')
    for k in range(2): box(hip, s * (2.6 + 2.6 * k), 4.6 + k, 2.9 - k * 1.8, 3.6, 8, 1.1 if k == 0 else 4.6, 'frost' if k == 0 else 'chill', rot=(-10 if k == 0 else 0, 0, s * (4 + 9 * k)), at=(s * 3, 12.4, 1), art='plates')
    box(hip, s * 2.7, 3.8, 3.1, 3.9, 1.6, 1.3, 'snow', rot=(-10, 0, s * 4), at=(s * 3, 12.4, 1), art='down')
    box(l, s * 2, 0, .2, 5, 7.4, 5.2, 'frost', art='plates'); box(l, s * 2, 6.4, .1, 5.6, 1.8, 5.8, 'snow', art='down'); box(l, s * 2, 0, 2.2, 4.6, 2.4, 5, 'chill', art='plate')
for k in range(6):
    x = -5.6 + 2.24 * k; box(cape, x, 13, -3.3 - (k % 2) * .5, 2.5, 10.4, .9, 'chill' if k % 2 else 'night', art='hairs'); box(hem, x * 1.2, 2.4 + (k % 2), -3.8 - (k % 2) * .5, 2.8, 10.8, .9, 'chill' if k % 2 else 'night', art='hairs', rot=(0, 0, x * .8)); box(hem, x * 1.32, 1 + (k % 2), -3.9, 3, 2.2, 1.8, 'snow', art='down', rot=(0, 0, x))
crown(head, False, 10, 30, 6.6, 10, 'frost', 'snow')
for q in w: wing(*q, 1.0, 'frost', 'snow')

# ---- the sword of Zephyr: pressed wind; grip at the origin, the blade along +z, flat side up (its edges are +x and -x)
model('wind_sword_zephyr'); g = bone('sword', -1, 0, 0, 0)
box(g, 0, -1, -9, 2, 2, 17, 'pine', art='bands'); box(g, 0, -1.4, -18.4, 2.8, 2.8, 2.4, 'pale', rot=(0, 45, 0)); box(g, 0, -1.6, 1, 3.6, 3.2, 3.6, 'leaf', art='plate')
for s in (1, -1):          # the guard: two bent quills that close to a broken ring round the grip
    for k, (x, z, l, a) in enumerate(((3.6, 1.4, 6, 78), (7.4, -.6, 5.6, 26), (8.4, -5.4, 5.4, -8), (6.6, -9.8, 5, -40))): box(g, s * x, -.8, z, 1.5, 1.6, l, 'pale' if k % 2 else 'leaf', rot=(0, s * a, 0))
    for k in range(3): box(g, s * (5.4 + 2.6 * k), -.5, 4.4 - k * 2.4, 1.4, 1, 7 - k, 'pale', rot=(0, s * (18 + 26 * k), 0))
for z, w_, l in ((8, 5.4, 12), (19, 6.2, 11), (29.6, 5.6, 11), (39.6, 4.2, 10)): box(g, 0, -.55, z, w_, 1.1, l, 'leaf', art='flow'); box(g, 0, -.85, z, 1.4, 1.7, l, 'pine')
for z, x, l in ((8, 3, 13), (20, 3.4, 12), (31, 3, 11), (41, 2.2, 9)):
    for s in (1, -1): box(g, s * x, -.35, z, .9, .7, l, 'pale')
box(g, 0, -.4, 47, 2.6, .8, 5.6, 'pale'); box(g, 0, -.3, 51, 1.2, .6, 3.6, 'pale')
for s, z, a in ((1, 14, 24), (-1, 24, 24), (1, 34, 20)): box(g, s * 4, -.4, z, 1.6, .8, 6, 'pale', rot=(0, s * -a, 0))

# ---- the weapon of Boreas: a spear with a great axe on it; held at the origin, the point along +z, the axe blade to -x
model('wind_poleaxe'); g = bone('pole', -1, 0, 0, 0)
box(g, 0, -1.1, 0, 2.2, 2.2, 46, 'iron', art='bands'); box(g, 0, -1.6, -23, 3.2, 3.2, 3, 'frost', art='plate'); box(g, 0, -.8, -27, 1.6, 1.6, 6, 'snow')
for z in (12, 16.4): box(g, 0, -2, z, 4, 4, 2, 'snow', art='down', rot=(0, 0, 45))
box(g, 0, -2, 22, 5, 4, 8, 'frost', art='plate'); box(g, 0, -1.5, 30, 3.6, 3, 9, 'chill', art='plate'); box(g, 0, -1, 40, 4.6, 2, 12, 'frost', art='plate'); box(g, 0, -.8, 48.6, 3, 1.6, 7, 'snow'); box(g, 0, -.5, 54, 1.4, 1, 5, 'snow')
for s in (1, -1): box(g, s * 3.4, -.7, 35, 1.6, 1.4, 8, 'frost', rot=(0, s * 24, 0))
for k, (z, x, d, l) in enumerate(((14.5, 8, 9, 3.4), (17.4, 9.6, 14, 3.6), (20.8, 10.6, 17, 3.8), (24.4, 11, 18.4, 3.8), (28, 10.6, 17, 3.8), (31.4, 9.6, 13.5, 3.6), (34.6, 9.2, 8, 3.2))):   # the axe: slabs stepped to a moon
    box(g, -x, -.8 - .3 * (k == 3), z, d, 1.6 + .6 * (k == 3), l, 'chill' if k % 2 else 'frost', art='plate'); e = x + d / 2; box(g, -e - .9, -.45, z, 2, .9, l + .3, 'snow')
box(g, -13, -.4, 11.6, 4, .8, 4.6, 'snow', rot=(0, 34, 0)); box(g, -13.4, -.4, 38, 4, .8, 4.8, 'snow', rot=(0, -34, 0))
for k, (z, x, d) in enumerate(((22, 5.6, 7), (25, 7, 9), (24, 12.4, 5), (22.6, 15.6, 3.4))): box(g, x, -.8 + .1 * k, z, d, 1.6 - .2 * k, 3.4 - .5 * k, 'frost' if k < 2 else 'snow', art='plate')

# ---- what the wind tears out of the ground
model('wind_turf'); r = bone('root', -1, 0, 0, 0)
for k, (w_, h_, d_) in enumerate(((8, 7, 8), (6, 5, 5), (9, 4, 6), (4, 4, 4), (5, 7, 5))):
    b = bone('clod', r, 0, 0, 0); box(b, 0, -h_ / 2, 0, w_, h_ * .7, d_, 'soil', art='dirt'); box(b, 0, h_ * .2, 0, w_ + .3, h_ * .3, d_ + .3, 'turf', art='dirt')
import spell_lib as L
def keep(f):          # hairline sides of the armour are never seen as more than a pixel
    w, h = f['size']; return not (f['model'].endswith('armour') and (min(w, h) <= 2 and max(w, h) <= 9 or w * h <= 6)) and not (f['art'] == 'hairs' and f['side'] in ('top', 'bottom'))
L.F[:] = [f for f in L.F if keep(f)]
finish(sys.argv[1], 'magic_kit_draft', 512)
