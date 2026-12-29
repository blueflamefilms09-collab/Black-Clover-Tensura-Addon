"""Food Magic figures: giant blocky dishes, cutlery, a feast and the glutton's wolf. Own designs.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.0

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
for k, c in {'crust': '6A3008 9A5212 C87A20 E49C34 F6C25A FFE29A', 'meat': '4A1606 74280A A23E10 C85C18 E48228 F8AE46', 'bone': 'B8A888 D8CCB0 EEE6D0 FAF6E8 FFFFFF',
             'silver': '3A4256 606A80 8E9AB0 BCC8DA E2EAF6 FFFFFF', 'china': '8890A8 B8C0D4 DCE2EE F4F7FC FFFFFF', 'cream': 'D0B89A EAD8BC F8EED8 FFF9EC FFFFFF', 'red': '50040A 82080E B81814 E23A20 FF6E3C',
             'mold': '1C2E08 36520E 5A8014 86AC22 BADA46', 'rot': '241808 3E2A10 58421A 745C28 927A3C', 'cheese': 'A86408 D89210 FCBC20 FFD848 FFEE90', 'bread': '6C3406 9A540C C67C1C E2A440 F6CE72',
             'linen': '9A8670 C4B29A E4D6BC F6EEDA FFFCF0', 'wine': '300412 580A20 861030 B41E40 DC4058', 'wolf': '181A30 2A3054 40487A 5C669C 828CC0', 'mane': '5C6078 848AA2 AEB4C8 D8DCE8 FAFBFF',
             'syrup': '3C1402 6E2A02 A84A04 DC780C F8A81C FFD258', 'egg': 'B46E04 E49E0A FFC41A FFDE44 FFF294', 'leaf': '0E3A12 1C5E1E 30882E 4EB040 86D860', 'choc': '24100A 3E1C0E 5E2E16 7E4422 A06236',
             'pink': 'A8306A D04C88 F070A8 FF9CC6 FFD0E4', 'wood': '2E160A 4E2812 72401E 965C30 BC8048', 'gold': '6A3C04 A86E08 E0A414 FFD034 FFEC80 FFFCD8', 'ink': '06040A 0E0A14 18121E 241C2C 342A3E',
             'eye': 'C87800 F0A400 FFCE10 FFEA50 FFFAC0', 'tongue': '6E0C22 9A1834 C42C4A E45068 F88090', 'night': '0A0C28 141A44 222C66 34449A 5266C4', 'flame': 'FF8010 FFB020 FFDC50 FFF4A0 FFFFF0'}.items():
    R[k] = ramp(c)

_paint = L.paint
def paint(f, light):
    art = f['art']; h, w = light.shape; y, x = np.mgrid[0:h, 0:w]; g = seed('f', f['id'])
    mine = ('crumb', 'glaze', 'mold', 'steel', 'glow', 'sprinkle', 'fuzz')
    plain = dict(f); plain['art'] = None if art in mine else art
    out = _paint(plain, light)
    if art not in mine: return out
    ramp_ = R[f['mat']]; base = lambda v, push=.7: ramp_[(np.clip(v + (light - .5) * push, 0, .999) * len(ramp_)).astype(int)].copy()
    edge = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y))
    big = np.kron(g.random((h // 2 + 1, w // 2 + 1)), np.ones((2, 2)))[:h, :w]
    if art == 'crumb': v = .58 + (big - .5) * .46 + .16 * (y < 2) - .14 * (y > h - 3); out = base(v)
    if art == 'glaze':
        v = .50 + (big - .5) * .26 + .12 * (noise(g, h, w, 5) - .5); v = v + .36 * ((np.abs(x - w * .22 - y * .2) < 1.1) & (y > 0) & (y < h * .6)) - .14 * (edge < 1) * (y > h / 2); out = base(v)
    if art == 'mold':
        v = .42 + (big - .5) * .5; out = base(v); m = noise(g, h, w, 4) > .62; q = R['mold']; out[m] = q[(np.clip(noise(g, h, w, 2)[m], 0, .99) * len(q)).astype(int)]
    if art == 'fuzz': v = .55 + (g.random((h, w)) - .5) * .8; out = base(v)
    if art == 'steel':
        v = .54 + .12 * (noise(g, h, w, 9) - .5); v += .34 * (((x + y) % 14) < 2) + .14 * (((x + y) % 14) == 3) + .2 * (y < 1) + .1 * (x < 1) - .26 * (y > h - 2) - .16 * (x > w - 2); out = base(v, .85)
    if art == 'glow': v = .86 - .2 * (edge < 1) + (g.random((h, w)) - .5) * .1; out = ramp_[(np.clip(v, 0, .999) * len(ramp_)).astype(int)].copy()
    if art == 'sprinkle':
        v = .60 + (big - .5) * .18 + .1 * (y < 2); out = base(v)
        for k in range(max(1, w * h // 18)):
            a, b_ = int(g.integers(0, h)), int(g.integers(0, max(1, w - 1))); col = ((255, 90, 120), (90, 200, 255), (255, 230, 80), (120, 230, 120))[int(g.integers(0, 4))]; out[a, b_:b_ + 2] = col
    return out
L.paint = paint

def b(bn, x, y, z, w, h, d, mat, rot=(0, 0, 0), at=None, art=None): box(bn, x, y, z, w, h, d, mat, rot=rot, at=at, art=art)
def disc(bn, y, r, h, mat, art=None, x=0, z=0):
    """an eight cornered round slab, built of three boxes that do not share a face"""
    b(bn, x, y, z, 2 * r, h, r * 1.1, mat, art=art); b(bn, x, y + .02, z, r * 1.1, h, 2 * r, mat, art=art); b(bn, x, y - .02, z, r * 1.62, h, r * 1.62, mat, art=art)
def one(name): model(name); return bone('body', -1, 0, 0, 0)

# ---- Feast Strike: a great roast drumstick, meat forward (+z), the bone behind
a = one('food_drum')
b(a, 0, -7, 8, 14, 14, 12, 'meat', art='glaze'); b(a, 0, -5.4, 15.4, 10.8, 10.8, 3.4, 'meat', art='glaze'); b(a, 0, -5.6, .4, 11.2, 11.2, 3.6, 'meat', art='glaze'); b(a, 0, -3.8, -2.8, 7.6, 7.6, 3, 'crust', art='crumb')
b(a, 0, -1.8, -10, 3.6, 3.6, 12, 'bone'); b(a, 2.2, -1.6, -17, 4.4, 4.4, 4, 'bone'); b(a, -2.2, -2.4, -17, 4.4, 4.4, 4, 'bone')

# ---- Giant Fork: point first along +z, four tines
a = one('food_fork')
b(a, 0, -1.6, -33, 5, 3.2, 8, 'silver', art='steel'); b(a, 0, -1.3, -23, 3.4, 2.6, 14, 'silver', art='steel'); b(a, 0, -1.1, -12, 2.6, 2.2, 10, 'silver', art='steel'); b(a, 0, -1.6, -31, 2, 3.4, 3, 'gold', art='gem')
b(a, 0, -1.3, -5, 6, 2.6, 5, 'silver', art='steel'); b(a, 0, -1.4, -.6, 11, 2.8, 4, 'silver', art='steel'); b(a, 0, -1.5, 3, 17, 3, 4, 'silver', art='steel')
for x in (-7, -2.4, 2.4, 7):
    b(a, x, -1.3, 14, 3, 2.6, 18, 'silver', art='steel'); b(a, x, -1, 25, 2, 2, 4, 'silver', art='steel'); b(a, x, -.6, 28.4, 1, 1.2, 3, 'silver', art='steel')

# ---- Carving Knife: handle behind, a blade as long as a plank, edge down
a = one('food_knife')
b(a, 0, -2.4, -13, 4, 5.4, 14, 'wood', art='plates'); b(a, 0, -2.8, -21, 4.6, 6, 2.6, 'gold', art='plate'); b(a, 0, -3.4, -5, 4.8, 8.6, 2.4, 'gold', art='plate')
for z in (-17, -13, -9): b(a, 0, -.6, z, 4.6, 1.8, 1.8, 'gold', art='gem')
b(a, 0, -4, 14, 1.8, 12, 36, 'silver', art='steel'); b(a, 0, -2.4, 35, 1.6, 10, 6, 'silver', art='steel'); b(a, 0, 0, 40, 1.4, 7.4, 4, 'silver', art='steel'); b(a, 0, 3, 43.4, 1.2, 4.2, 3, 'silver', art='steel')
b(a, 0, -5.4, 13, 1, 1.6, 32, 'china'); b(a, 0, 7.6, 15, 2.2, 1.2, 36, 'silver', art='steel')

# ---- Pie: a tin, a braided rim, cream heaped with a cherry
a = one('food_pie')
disc(a, -3, 8, 2.2, 'silver', 'steel'); disc(a, -.9, 10, 2.4, 'crust', 'crumb')
for k in range(12):
    t = k * math.pi / 6; b(a, math.cos(t) * 9.2, 1.2, math.sin(t) * 9.2, 3.4, 2, 3.4, 'crust', art='crumb', rot=(0, -k * 30, 0))
disc(a, 1.5, 7.6, 1.8, 'cream'); disc(a, 3.3, 5.6, 2, 'cream'); disc(a, 5.2, 3.4, 2, 'cream'); b(a, .6, 7, .4, 2.6, 2, 2.6, 'cream'); b(a, 0, 8.6, 0, 3.4, 3.4, 3.4, 'red', art='glaze'); b(a, .6, 11.8, .2, .8, 2.6, .8, 'leaf', rot=(0, 0, -24))

# ---- a clean plate
a = one('food_plate'); disc(a, 0, 8.4, 1.2, 'gold'); disc(a, 1, 10, 1, 'china')

# ---- Rotten Feast: a month old dish: green meat, fish bones, mould, slime over the rim
a = one('food_rotten')
disc(a, -3, 9, 1.6, 'china'); disc(a, -1.8, 11, 1.4, 'rot', 'mold')
b(a, -3, -.6, -1, 9, 6, 8, 'rot', art='mold', rot=(0, 24, 0)); b(a, 4, -.6, 3, 7, 4.4, 6, 'mold', art='fuzz', rot=(0, -30, 0)); b(a, 3, -.6, -4.6, 5.4, 7, 5, 'rot', art='mold', rot=(0, 40, 8))
b(a, -2.4, 5.4, -1, 4.4, 2.8, 4, 'mold', art='fuzz'); b(a, 3.4, 6.4, -4.6, 3, 2.4, 3, 'mold', art='fuzz'); b(a, -6, -.6, 5, 4.4, 2.6, 4.4, 'mold', art='fuzz')
b(a, 2, 4.4, 2, 1, 1.2, 14, 'bone', rot=(-14, 36, 0))
for i in range(4): b(a, 2 + (i - 1.5) * 1.7, 4.4 + i * .1, 2 + (i - 1.5) * 2.4, 7 - i, .9, .9, 'bone', rot=(-14, 36, 0))
for x, z, hh in ((10, 1, 6), (-10, -3, 4.4), (2, 10.4, 5), (-4, -10, 3.4)): b(a, x, -1.6 - hh, z, 1.8, hh, 1.8, 'mold', art='glaze'); b(a, x, -2 - hh, z, 2.6, 2, 2.6, 'mold', art='glaze')

# ---- a fly
a = one('food_fly'); b(a, 0, -1.6, 0, 3.4, 3.4, 4.6, 'ink'); b(a, 0, -1, 3.4, 2.8, 2.4, 2.4, 'ink'); b(a, 1.2, -.2, 4.7, 1.4, 1.4, .5, 'red'); b(a, -1.2, -.2, 4.7, 1.4, 1.4, .5, 'red')
b(a, 3.8, 1.8, -.6, 5.6, .4, 3.4, 'mane', rot=(0, 20, 24)); b(a, -3.8, 1.8, -.6, 5.6, .4, 3.4, 'mane', rot=(0, -20, -24))

# ---- a picked fish
a = one('food_fishbone'); b(a, 0, -.7, 0, 1.4, 1.4, 20, 'bone')
for i, z in enumerate((-5, -1.5, 2, 5.5)): b(a, 0, -.5, z, 9 - abs(i - 1.5) * 1.6, 1, 1.2, 'bone'); 
b(a, 0, -3, 12.6, 5, 6, 5, 'bone'); b(a, 2.6, -.2, 13, .5, 1.6, 1.6, 'ink'); b(a, -2.6, -.2, 13, .5, 1.6, 1.6, 'ink'); b(a, 0, -3.4, -11, 1.2, 3.4, 4, 'bone', rot=(36, 0, 0)); b(a, 0, 0, -11, 1.2, 3.4, 4, 'bone', rot=(-36, 0, 0))

# ---- Silver Platter: a great dish held up, its face to +z
a = one('food_platter')
def round_(z, r, d, mat, art='steel'):
    b(a, 0, -r * .55, z, 2 * r, r * 1.1, d, mat, art=art); b(a, 0, -r, z + .02, r * 1.1, 2 * r, d, mat, art=art); b(a, 0, -r * .81, z - .02, r * 1.62, r * 1.62, d, mat, art=art)
round_(-1, 15, 2, 'silver'); round_(.6, 11, 1.6, 'china', 'steel'); round_(1.7, 4, 1.4, 'silver')
b(a, 0, -1.8, 3, 3.6, 3.6, 1.4, 'gold', art='gem'); round_(-2.4, 9, 1.2, 'gold', 'plate'); round_(-3.4, 7, 1.2, 'silver'); b(a, 0, -2.4, -4.6, 4.8, 4.8, 1.6, 'gold', art='gem')
for k in range(8):
    t = k * math.pi / 4; px, py = math.cos(t) * 13.4, math.sin(t) * 13.4; b(a, px, py - 1.5, .8, 3, 3, 1.6, 'gold', art='gem')
    u = t + math.pi / 8; b(a, math.cos(u) * 14.6, math.sin(u) * 14.6 - 1.6, 0, 11, 3.2, 3.2, 'silver', art='steel', rot=(0, 0, math.degrees(u) + 90))
for s in (1, -1):
    b(a, s * 19.4, -4, -.5, 2.4, 8, 2.4, 'gold', art='plate'); b(a, s * 17.4, 3.4, -.5, 4, 2.2, 2.2, 'gold', art='plate'); b(a, s * 17.4, -5.2, -.5, 4, 2.2, 2.2, 'gold', art='plate')

# ---- the lid
a = one('food_cloche')
disc(a, 0, 10, 1.6, 'gold', 'plate'); disc(a, 1.6, 9, 3.4, 'silver', 'steel'); disc(a, 5, 7.8, 2.6, 'silver', 'steel'); disc(a, 7.6, 6, 2.2, 'silver', 'steel'); disc(a, 9.8, 3.6, 1.4, 'silver', 'steel'); b(a, 0, 11.2, 0, 2, 2, 2, 'gold', art='plate'); b(a, 0, 13.2, 0, 4.4, 2.6, 4.4, 'gold', art='gem')

# ---- a roast bird
a = one('food_roast')
b(a, 0, 0, 0, 12, 9, 15, 'meat', art='glaze'); b(a, 0, 9, -.6, 8.4, 2.4, 11, 'meat', art='glaze'); b(a, 0, 1.2, 8.4, 9, 6.6, 3, 'meat', art='glaze'); b(a, 0, 2, -8.4, 7, 5, 2.4, 'crust', art='crumb')
for s in (1, -1):
    b(a, s * 6.6, 2, -2, 4.6, 5.4, 8, 'meat', art='glaze', rot=(-22, s * 14, 0)); b(a, s * 7.2, 5.4, -7.6, 2.2, 2.2, 6, 'bone', rot=(-32, s * 14, 0)); b(a, s * 7.8, 8.4, -10.6, 3.2, 3.2, 2.4, 'china', rot=(-32, s * 14, 0))
    b(a, s * 6.8, 3, 4.6, 2.4, 4.6, 6.6, 'crust', art='crumb')
for x, z, m in ((6, 8, 'leaf'), (-7, 7, 'leaf'), (8, -4, 'red'), (-8, 1, 'leaf'), (4, 10, 'red'), (-3, -10, 'egg')): b(a, x, 0, z, 3.2, 3, 3.2, m, rot=(0, x * 9, 0))

# ---- a bowl of stew
a = one('food_bowl')
disc(a, 0, 5, 2, 'wood', 'plates'); disc(a, 2, 7.6, 3.4, 'wood', 'plates'); disc(a, 5.4, 8.6, 1.8, 'wood', 'plates'); disc(a, 6.6, 7.4, 1, 'bread', 'glaze')
for x, z, m in ((2.4, 2, 'red'), (-3, 1, 'egg'), (1, -3, 'leaf'), (-1.6, -2.4, 'meat'), (3.6, -1, 'egg'), (-.6, 3.4, 'meat')): b(a, x, 7.2, z, 2.6, 1.8, 2.6, m, rot=(0, x * 20, 0))
b(a, 7, 7.6, 3, 2.2, 1, 10, 'silver', art='steel', rot=(-34, 40, 0))

# ---- a loaf, scored
a = one('food_bread'); b(a, 0, 0, 0, 9, 6, 16, 'bread', art='crumb'); b(a, 0, 6, 0, 7.6, 2.4, 14, 'crust', art='glaze')
for z in (-4, 0, 4): b(a, 0, 8.2, z, 6.4, .7, 1.6, 'cream', rot=(0, 28, 0))

# ---- a golden apple
a = one('food_apple'); b(a, 0, -4.6, 0, 9.6, 9, 9.6, 'gold', art='glaze'); b(a, 0, -5.8, 0, 7, 1.4, 7, 'gold', art='glaze'); b(a, 0, 4.2, 0, 7, 1.4, 7, 'gold', art='glaze'); b(a, 0, 5.2, 0, 1.4, 4, 1.4, 'wood', rot=(0, 0, 12)); b(a, 2.6, 7.4, 0, 4.4, 1, 2.8, 'leaf', rot=(0, 0, 24))

# ---- a wedge of cheese
a = one('food_cheese')
for i in range(5): b(a, 0, 0, -6 + i * 3.2, 13 - i * 2.6, 8 - .1 * i, 3.2, 'cheese', art='glaze')
for x, y, z, s in ((6.6, 3, -6, 2.4), (-3, 8, -6, 2.6), (2, 8, -2.6, 2), (-5.4, 2, -5, 2), (1, 2.4, -7.7, 2.6)): b(a, x, y - s / 2, z, s, s, .5 if z < -7 else s, 'bread')

# ---- a three tier cake
a = one('food_cake')
disc(a, 0, 13, 1.4, 'gold', 'plate'); disc(a, 1.4, 11.4, 7, 'cream'); disc(a, 8.4, 11.8, 1.8, 'pink', 'glaze'); disc(a, 10.2, 8, 5.4, 'cream'); disc(a, 15.6, 8.4, 1.6, 'choc', 'glaze'); disc(a, 17.2, 4.8, 4.2, 'cream'); disc(a, 21.4, 5.2, 1.4, 'pink', 'glaze')
for k in range(6):
    t = k * math.pi / 3; b(a, math.cos(t) * 11.6, 5 - (k % 3), math.sin(t) * 11.6, 2, 4 + (k % 3), 2, 'pink', art='glaze')
    b(a, math.cos(t + .3) * 9.6, 10.2, math.sin(t + .3) * 9.6, 2.8, 3, 2.8, 'red', art='glaze')
for k in range(5):
    t = k * math.pi * 2 / 5 + .4; b(a, math.cos(t) * 6.2, 15.6 + 1.6, math.sin(t) * 6.2, 2.2, 2.4, 2.2, 'red', art='glaze')
b(a, 0, 22.8, 0, 1.6, 6, 1.6, 'china'); b(a, 0, 28.8, 0, 1.8, 2.6, 1.8, 'flame', art='glow'); b(a, 0, 31.4, 0, 1, 1.4, 1, 'flame', art='glow')

# ---- a cupcake
a = one('food_cupcake')
b(a, 0, 0, 0, 8, 5.6, 8, 'wine', art='plates'); disc(a, 5.4, 5.6, 2.6, 'pink', 'sprinkle'); disc(a, 8, 4, 2.2, 'pink', 'sprinkle'); b(a, 0, 10, 0, 3.6, 2, 3.6, 'pink', art='sprinkle'); b(a, 0, 11.8, 0, 2.8, 2.8, 2.8, 'red', art='glaze')

# ---- a candelabrum
a = one('food_candle')
disc(a, 0, 4.4, 1.4, 'gold', 'plate'); b(a, 0, 1.4, 0, 1.8, 10, 1.8, 'gold', art='plate'); b(a, 0, 8, 0, 14, 1.4, 1.4, 'gold', art='plate')
for x, hh in ((-6.3, 0), (0, 2.6), (6.3, 0)):
    b(a, x, 9.4 + hh, 0, 3.2, 1.2, 3.2, 'gold', art='plate'); b(a, x, 10.6 + hh, 0, 1.8, 5, 1.8, 'china'); b(a, x, 15.8 + hh, 0, 2, 3, 2, 'flame', art='glow'); b(a, x, 18.8 + hh, 0, 1, 1.6, 1, 'flame', art='glow')

# ---- one length of a banquet table (32 long along x), cloth and runner
a = one('food_table')
b(a, 0, 11, 0, 32, 2, 16, 'linen'); 
for s in (1, -1):
    for i in range(4): b(a, -12 + i * 8, 8.6 - (i % 2) * 1.6, s * 8.2, 8, 2.6 + (i % 2) * 1.6, .8, 'wine', art='fold')
    b(a, 0, 11.4, s * 8.7, 32, .9, .4, 'gold')
    for x in (-13, 13): b(a, x, 0, s * 5.6, 2.8, 11, 2.8, 'wood', art='plates')
b(a, 0, 13, 0, 32, .5, 6, 'wine'); b(a, 0, 13.4, 3.4, 32, .3, .8, 'gold'); b(a, 0, 13.4, -3.4, 32, .3, .8, 'gold')

# ---- omelette over rice, with the sauce
a = one('food_omurice')
disc(a, 0, 14, 1.4, 'china'); disc(a, 1.2, 15.4, 1.2, 'china')
for k in range(8):
    t = k * math.pi / 4; b(a, math.cos(t) * 14.2, 2.4, math.sin(t) * 14.2, 1.8, .8, 9, 'gold', rot=(0, -k * 45, 0))
b(a, 0, 2.2, 0, 22, 2.6, 15, 'china', art='crumb'); b(a, 0, 4.6, 0, 20, 4.6, 13, 'egg', art='glaze'); b(a, 0, 9.2, 0, 16, 2.6, 10, 'egg', art='glaze'); b(a, 0, 11.8, 0, 11, 1.4, 7, 'egg', art='glaze')
for i, (x, z, ang) in enumerate(((-6, -1.4, 40), (-3, 0, -40), (0, -1, 40), (3, .6, -40), (6, -.6, 40))): b(a, x, 13 - abs(x) * .06, z, 1.8, 1, 5.4, 'red', art='glaze', rot=(0, ang, 0))
for x, z in ((11, 6), (9.4, 8), (12.4, 3.6)): b(a, x, 2.2, z, 3, 3.4, 3, 'leaf', art='fuzz', rot=(0, x * 17, 0))
for x, z in ((-11, 6.6), (-12.4, 3)): b(a, x, 2.2, z, 3.4, 3.4, 3.4, 'red', art='glaze')

# ---- a chilli, standing, bent at the tip
a = one('food_chili')
b(a, 0, 0, 0, 2.4, 4, 2.4, 'red', art='glaze', rot=(0, 0, -30), at=(0, 4, 0)); b(a, 0, 3.4, 0, 4.2, 5.4, 4.2, 'red', art='glaze', rot=(0, 0, -14), at=(0, 8.4, 0)); b(a, 0, 8.2, 0, 6, 8, 6, 'red', art='glaze'); b(a, 0, 16, 0, 5.4, 3, 5.4, 'red', art='glaze')
b(a, 0, 18.8, 0, 7, 1.6, 7, 'leaf'); b(a, 0, 20.2, 0, 2, 4, 2, 'leaf', rot=(0, 0, 18))

# ---- the syrup jug (pivot in its belly; spout to +x)
a = one('food_jug')
disc(a, -9, 7, 2, 'gold', 'plate'); disc(a, -7, 8.4, 11, 'syrup', 'glaze'); disc(a, 4, 7, 2, 'gold', 'plate'); disc(a, 6, 5.4, 4, 'china'); b(a, 7, 8, 0, 6, 2.4, 3.6, 'gold', art='plate', rot=(0, 0, 14)); b(a, 0, 10, 0, 9, 2, 9, 'gold', art='plate'); b(a, 0, 12, 0, 3, 3, 3, 'gold', art='gem')
b(a, -11, -5, 0, 2.4, 12, 2.4, 'gold', art='plate'); b(a, -8.6, 6, 0, 5, 2.4, 2.4, 'gold', art='plate'); b(a, -8.6, -5.4, 0, 5, 2.4, 2.4, 'gold', art='plate')

# ---- pancakes with butter
a = one('food_pancake')
disc(a, 0, 10, 2.6, 'bread', 'crumb'); disc(a, 2.6, 9.4, 2.6, 'crust', 'glaze', x=.8); disc(a, 5.2, 8.8, 2.6, 'bread', 'glaze', x=-.6); disc(a, 7.6, 6.4, 1, 'syrup', 'glaze'); b(a, .6, 8.4, 0, 4.6, 2.2, 4.6, 'egg', art='glaze', rot=(0, 20, 0))
for x, z, hh in ((8.8, 1, 5), (-7.8, -4, 3.6), (1, 9, 4.4)): b(a, x, 8 - hh, z, 1.8, hh, 1.8, 'syrup', art='glaze')

# ---- a heart and a healing cross, in the game's big pixels
a = one('food_heart')
for y, row in enumerate(('..#..', '.###.', '#####', '#####', '.#.#.')):
    for x, c in enumerate(row):
        if c == '#': b(a, (x - 2) * 2, (y - 2.5) * 2, 0, 2, 2, 2, 'red', art='glow')
a = one('food_goldheart')
for y, row in enumerate(('..#..', '.###.', '#####', '#####', '.#.#.')):
    for x, c in enumerate(row):
        if c == '#': b(a, (x - 2) * 2, (y - 2.5) * 2, 0, 2, 2, 2, 'gold', art='glow')
a = one('food_plus')
b(a, 0, -1.6, 0, 9.6, 3.2, 2.4, 'leaf', art='glow'); b(a, 0, 1.6, 0, 3.2, 3.2, 2.4, 'leaf', art='glow'); b(a, 0, -4.8, 0, 3.2, 3.2, 2.4, 'leaf', art='glow')

# ---- a sleeping moon
a = one('food_moon')
for i in range(11):
    t = math.radians(70 + i * 22); wdt = 7.4 * math.sin(math.pi * (i + .7) / 11.4) + 1.6; b(a, math.cos(t) * 14, math.sin(t) * 14 - wdt / 2, 0, wdt, wdt, 4 + .1 * (i % 2), 'egg', art='glaze', rot=(0, 0, math.degrees(t)))
b(a, -12, -1, 2.4, 4.4, .9, .5, 'ink'); b(a, -11, -6, 2.4, 3, .9, .5, 'ink'); b(a, -14.6, -4, 2.4, 2, 1.6, .5, 'pink')

# ---- jaws that snap: a horseshoe of gum with pointed fangs and gaps between them, upper on joint 1, lower on joint 2, the bite open to +z
model('food_jaws'); r = bone('body', -1, 0, 0, 0); up = bone('up', r, 0, 0, -9); lo = bone('lo', r, 0, 0, -9)
for s, j in ((1, up), (-1, lo)):
    Y = lambda y, h: y if s > 0 else -y - h
    for x, z, w_, d_, rot in ((0, 8.4, 9, 3.2, 0), (7, 6, 8, 3.1, 42), (-7, 6, 8, 3.1, -42), (10.2, -.4, 3.2, 9, 0), (-10.2, -.4, 3.2, 9, 0)):
        b(j, x, Y(5.4 + .03 * (rot != 0) + .06 * (w_ < 4), 2.4), z, w_, 2.4, d_, 'red', art='glaze', rot=(0, rot, 0))
    spots = ((-2.6, 8.8, 4.2), (2.6, 8.8, 4.2), (-7.4, 6.4, 8), (7.4, 6.4, 8), (-10.3, 1.6, 4), (10.3, 1.6, 4), (-10.3, -3, 3.2), (10.3, -3, 3.2)) if s > 0 else ((0, 8.8, 4.4), (-5, 8, 4.4), (5, 8, 4.4), (-9.6, 4.4, 6.6), (9.6, 4.4, 6.6), (-10.3, -1, 3.6), (10.3, -1, 3.6))
    for x, z, hh in spots:
        w_ = 2.8 if hh > 6 else 2.3
        b(j, x, Y(5.4 - hh * .5, hh * .5), z, w_, hh * .5, w_ * .8, 'bone'); b(j, x, Y(5.4 - hh * .8, hh * .3), z, w_ * .62, hh * .3, w_ * .55, 'bone'); b(j, x, Y(5.4 - hh, hh * .2), z, w_ * .3, hh * .2, w_ * .3, 'china')

# ---- the glutton's wolf, sitting up, a napkin round its neck, fork in the right paw and knife in the left
model('food_wolf')
body = bone('body', -1, 0, 0, 0); head = bone('head', body, 0, 36, 4); jaw = bone('jaw', head, 0, 40, 9)
armr = bone('armR', body, -13, 31, 4); forer = bone('foreR', armr, -15, 20, 4); arml = bone('armL', body, 13, 31, 4); forel = bone('foreL', arml, 15, 20, 4); tail = bone('tail', body, 0, 5, -10)
b(body, 0, 4, -1, 22, 18, 17, 'wolf', art='plate' if False else None); b(body, 0, 20, 0, 26, 15, 17, 'wolf'); b(body, 0, 33, -1.6, 18, 5, 12, 'wolf')
b(body, 0, 8, 8, 13, 24, 2, 'mane'); 
for y, w_ in ((31, 22), (27, 16)): b(body, 0, y, 8.6, w_, 4.4, 2.4, 'mane')
for s in (1, -1):
    b(body, s * 10, 0, -2, 9, 14, 17, 'wolf'); b(body, s * 10.4, 0, 10, 8, 4.6, 9, 'mane')
    for k in (-2.4, 0, 2.4): b(body, s * 10.4 + k, 0, 15, 1.8, 2.4, 1.6, 'bone')
    for y in (12, 22, 30): b(body, s * 13.4, y, -2, 3, 6, 9, 'wolf', rot=(0, 0, s * 26))
# the napkin
b(body, 0, 33.6, -8.4, 7, 4, 2.4, 'china'); b(body, -5, 34, -8.6, 5, 3, 1.6, 'china', rot=(0, 0, 24)); b(body, 5, 34, -8.6, 5, 3, 1.6, 'china', rot=(0, 0, -24)); b(body, -2.6, 27.6, -8.8, 2.4, 6.6, 1, 'china', rot=(0, 0, -14)); b(body, 2.6, 27.6, -8.8, 2.4, 6.6, 1, 'china', rot=(0, 0, 14))
for y in (9, 15, 21): b(body, 0, y, -9.6, 5, 4.4, 2, 'mane', rot=(20, 0, 0))
for y, z in ((53.6, -.4), (50, -4.2), (45, -4.6), (40, -4.6)): b(head, 0, y, z, 4.6, 4.6, 2.6, 'mane', rot=(24, 0, 0))
b(body, 0, 33.4, 9.6, 17, 2.6, 2, 'china'); 
for i, w_ in enumerate((16, 13, 10, 7, 4)): b(body, 0, 30.6 - i * 3, 10.2 + i * .1, w_, 3, 1.2, 'china')
b(body, 0, 27.4, 11.2, 9, 1.4, .5, 'red'); b(body, 0, 23.6, 11.4, 5, 1, .5, 'red')
# head
b(head, 0, 35, 4, 21, 17, 15, 'wolf'); b(head, 0, 51.6, 3, 13, 3, 11, 'wolf'); b(head, 0, 41.4, 18, 12, 6.6, 15, 'wolf'); b(head, 0, 47.6, 16, 6, 1.4, 12, 'mane'); b(head, 0, 40.2, 18, 12.6, 1.8, 14.6, 'mane'); b(head, 0, 45.6, 26, 7, 4.4, 3, 'ink', art='glaze')
for x in (-4.4, -2.2, 0, 2.2, 4.4): b(head, x, 37.8 - (abs(x) > 4) * 1.6, 24.4, 1.4, 2.4 + (abs(x) > 4) * 1.6, 1.4, 'bone')
for s in (1, -1):
    b(head, s * 5.8, 45.4, 11.7, 5.6, 3.4, .6, 'eye', art='glow'); b(head, s * 5.2, 45.4, 12.1, 1.4, 3.4, .4, 'ink'); b(head, s * 5.8, 48.8, 11.8, 7, 2, 1.2, 'ink', rot=(0, 0, s * 18))
    b(head, s * 8, 52, 2, 7, 6, 4, 'wolf'); b(head, s * 8.8, 58, 2, 4.6, 5, 3.4, 'wolf'); b(head, s * 9.6, 63, 2, 2.4, 3, 2.4, 'wolf'); b(head, s * 8, 53, 4.4, 3.4, 6, .8, 'ink')
    b(head, s * 12, 37, 6, 4, 9, 7, 'mane', rot=(0, 0, -s * 20)); b(head, s * 13.4, 40, 3, 3.6, 5, 6, 'wolf', rot=(0, 0, -s * 44)); b(head, s * 4.8, 35.6, 22, 1.8, 5, 1.8, 'bone')
b(head, 0, 38, 11, 8.6, 3, 2, 'wine')
# jaw
b(jaw, 0, 34, 17, 10, 4, 16, 'wolf'); b(jaw, 0, 33, 16, 8.4, 1.2, 15, 'mane'); b(jaw, 0, 38, 16.4, 7, .8, 14, 'tongue', art='glaze')
for x in (-4, -2, 0, 2, 4): b(jaw, x, 38, 23.6, 1.2, 2 + (abs(x) > 3) * 2, 1.2, 'bone')
# arms
for s, up_, lo_ in ((-1, armr, forer), (1, arml, forel)):
    b(up_, s * 15, 20, 4, 7.6, 14, 8, 'wolf'); b(lo_, s * 15.2, 9, 4, 6.8, 12, 7.2, 'wolf'); b(lo_, s * 15.2, 5, 4.2, 8, 5.4, 8.6, 'mane')
# fork (down the line of the right forearm)
b(forer, -15.2, -13, 4, 2.6, 19, 2.6, 'silver', art='steel'); b(forer, -15.2, -16, 4, 10.6, 3, 2.6, 'silver', art='steel')
for x in (-4.2, -1.4, 1.4, 4.2): b(forer, -15.2 + x, -28, 4, 1.8, 12, 2, 'silver', art='steel'); b(forer, -15.2 + x, -30.4, 4, .9, 2.4, 1.2, 'silver', art='steel')
b(forer, -15.2, 10, 4, 3.4, 4, 3.4, 'gold', art='gem')
# knife
b(forel, 15.2, -2, 4, 3.4, 8, 3.4, 'wood', art='plates'); b(forel, 15.2, -4, 4, 8, 2.4, 4, 'gold', art='plate'); b(forel, 15.2, -26, 5, 2, 22, 7.6, 'silver', art='steel'); b(forel, 15.2, -30, 6.2, 1.8, 4, 5, 'silver', art='steel'); b(forel, 15.2, -32.6, 7.4, 1.6, 2.8, 2.6, 'silver', art='steel')
b(forel, 15.2, 10, 4, 3.4, 4, 3.4, 'gold', art='gem')
# tail
b(tail, 0, 2, -14, 8, 8, 10, 'wolf'); b(tail, 0, 4, -21, 10, 10, 9, 'wolf', rot=(30, 0, 0)); b(tail, 0, 10, -26, 8, 9, 7, 'wolf', rot=(48, 0, 0)); b(tail, 0, 17, -28, 6, 7, 5.6, 'mane', rot=(30, 0, 0))

# ---- the wolf's head alone, for the hungry bite
model('food_pup'); h = bone('head', -1, 0, 0, 0); j = bone('jaw', h, 0, -1, -2)
b(h, 0, -1, -4, 17, 13, 11, 'wolf'); b(h, 0, 12, -4.6, 11, 2.6, 8, 'wolf'); b(h, 0, -.4, 8, 10, 6, 13, 'wolf'); b(h, 0, 5.2, 7, 5, 1.2, 10, 'mane'); b(h, 0, -1.4, 8, 10.4, 1.6, 12.6, 'mane'); b(h, 0, 3.6, 15, 5.4, 3.6, 2.4, 'ink', art='glaze')
for x in (-3.6, -1.8, 0, 1.8, 3.6): b(h, x, -3.6 - (abs(x) > 3) * 1.4, 13.6, 1.2, 2.2 + (abs(x) > 3) * 1.4, 1.2, 'bone')
for s in (1, -1):
    b(h, s * 4.8, 6, 1.7, 4.6, 3, .6, 'eye', art='glow'); b(h, s * 4.2, 6, 2.1, 1.2, 3, .4, 'ink'); b(h, s * 5, 9, 1.8, 6, 1.8, 1.2, 'ink', rot=(0, 0, s * 18))
    b(h, s * 6.4, 12, -5, 5.6, 5, 3.4, 'wolf'); b(h, s * 7, 17, -5, 3.6, 4, 2.8, 'wolf'); b(h, s * 7.6, 21, -5, 1.8, 2.4, 2, 'wolf'); b(h, s * 6.4, 13, -3, 2.8, 5, .8, 'ink')
    b(h, s * 9.6, 0, -2, 3.4, 7, 6, 'mane', rot=(0, 0, -s * 22))
b(j, 0, -7.4, 6, 8.4, 3.4, 15, 'wolf'); b(j, 0, -8.4, 5, 7, 1.2, 13, 'mane'); b(j, 0, -4, 5.6, 6, .8, 13, 'tongue', art='glaze')
for x in (-3, -1, 1, 3): b(j, x, -4, 12.6, 1.1, 2 + (abs(x) > 2) * 1.2, 1.1, 'bone')

finish(sys.argv[1], 'magic_kit_draft', 512)
