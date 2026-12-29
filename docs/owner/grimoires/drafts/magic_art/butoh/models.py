"""Blocky figures of the Butoh drawings (dancer, hands, sea blade, foot, metronome, temple, Sea God), built and baked in Blender through spell_lib. Run: python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
from spell_lib import *
import spell_lib; spell_lib.K = 0.62
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['deep'] = ramp('081C52 0E3280 1650AE 2272D0 3C96E6 6CC0F6')
R['aqua'] = ramp('0E5AA8 1C86D6 34AEEE 66D0FA A6E8FF DCF8FF')
R['foam'] = ramp('7FC0E8 AEDCF6 D6F0FF EEFAFF FFFFFF FFFFFF')
R['prism'] = ramp('0C3A3C 17585A 27807C 46A89C 78CCBC AEEAD8')
R['coral'] = ramp('5A1030 9A1E48 D8385E F86A78 FFA89C')
R['blade'] = ramp('2A78B8 52B4E8 9CE4FF D8FAFF FFFFFF')
R['pearl'] = ramp('6E86B8 9AB2D8 C4D6EE E4EEFA F8FCFF FFFFFF')
R['inkhair'] = ramp('060A18 0E162E 1A2646 2C3C64 46598A')

# ---------------------------------------------------------------- the temple dancer: a player-shaped figure with wide sleeves and a long sash (front +z)
model('butoh_dancer'); hp = bone('hips', -1, 0, 12, 0); to = bone('torso', hp, 0, 12, 0); hd = bone('head', to, 0, 24, 0)
ar = bone('armR', to, -5, 22, 0); al = bone('armL', to, 5, 22, 0); lr = bone('legR', hp, -2, 12, 0); ll = bone('legL', hp, 2, 12, 0); sa = bone('sash', hp, 0, 13, -2)
box(to, 0, 12, 0, 8, 12, 4, 'tan'); box(to, -3, 15, 0.3, 2.4, 9.2, 4.4, 'pearl', art='fold'); box(to, 3, 15, 0.3, 2.4, 9.2, 4.4, 'pearl', art='fold')
box(to, 0, 22.4, 0, 8.6, 1.8, 4.6, 'gold', art='belt'); box(to, 0, 19, 2.2, 2.2, 2.4, 0.6, 'aqua', art='gem')
box(hp, 0, 11.4, 0, 8.8, 3, 4.8, 'gold', art='belt')
box(hd, 0, 24, 0, 8, 8, 8, 'tan', art='face'); box(hd, 0, 30, -0.4, 8.8, 2.8, 8.6, 'inkhair'); box(hd, 0, 24, -4, 8.8, 7, 1.4, 'inkhair'); box(hd, -4.2, 26, -1, 0.9, 5, 6.6, 'inkhair'); box(hd, 4.2, 26, -1, 0.9, 5, 6.6, 'inkhair')
box(hd, 0, 32.4, -2.4, 3.4, 3.4, 3.4, 'inkhair'); box(hd, 0, 32.2, -2.4, 3.8, 1, 3.8, 'coral'); box(hd, 0, 22, -5, 2, 11, 1.4, 'inkhair', rot=(12, 0, 0)); box(hd, 0, 30.2, 4.3, 8.6, 1, 0.5, 'gold')
for b, s in ((ar, -1), (al, 1)):
    box(b, s * 6, 17, 0, 4, 6.4, 4, 'tan'); box(b, s * 6, 12, 0, 3.6, 5.2, 3.6, 'tan'); box(b, s * 6, 14.2, 0, 4.4, 1.4, 4.4, 'gold')
    box(b, s * 6.4, 10, -0.2, 5.6, 5, 5.6, 'aqua', art='fold'); box(b, s * 6.6, 5, -1.6, 3.4, 5.4, 3, 'aqua', art='fold', rot=(14, 0, 0)); box(b, s * 6, 9, 0.2, 3, 2.6, 3, 'tan')
for b, s in ((lr, -1), (ll, 1)):
    box(b, s * 2.2, 7, 0, 4.4, 5.4, 4.6, 'deep', art='fold'); box(b, s * 2.4, 2.4, 0, 5.4, 4.8, 5.6, 'deep', art='fold'); box(b, s * 2.4, 1.4, 0, 3.4, 1.2, 3.4, 'gold'); box(b, s * 2.4, 0, 0.6, 3.6, 1.6, 4.8, 'tan')
box(sa, 0, 4, -2.8, 4, 9, 0.8, 'aqua', art='fold', rot=(10, 0, 0)); box(sa, -1.4, -1, -4.2, 2.6, 6, 0.6, 'pearl', art='fold', rot=(18, 0, 6)); box(sa, 0, 5, 2.6, 3.6, 7, 0.6, 'pearl', art='fold')

# ---------------------------------------------------------------- a great hand of water in a temple cuff: fingers up, palm +z
model('butoh_hand'); wr = bone('wrist', -1, 0, 0, 0); fi = bone('fingers', wr, 0, 19, 0); tb = bone('thumb', wr, -6, 10, 0); ti = bone('tips', fi, 0, 25, 0)
box(wr, 0, -10, 0, 9, 10, 6, 'aqua', art='flow'); box(wr, 0, -6, 0, 12.4, 5, 8.4, 'deep', art='fold'); box(wr, 0, -1.6, 0, 11.4, 2.2, 7.6, 'gold', art='belt')
box(wr, 0, 0, 0, 9.4, 8, 5, 'aqua', art='flow'); box(wr, 0, 7, 0, 13, 12, 4.4, 'aqua', art='flow'); box(wr, 0, 10, 2.3, 4, 4, 0.6, 'pearl', art='gem')
for i, (x, l1, l2) in enumerate(((-4.9, 7, 6), (-1.65, 8, 7), (1.65, 7.6, 6.4), (4.9, 6, 5))):
    box(fi, x, 19, 0, 2.9, l1, 3.6, 'aqua', art='flow'); box(ti, x, 19 + l1 - .4, 0, 2.6, l2, 3.2, 'blade'); box(ti, x, 19 + l1 + l2 - 2.4, 1.7, 1.8, 2.6, .6, 'foam')
box(tb, -8, 8, 0.4, 3.6, 7, 3.8, 'aqua', art='flow', rot=(0, 0, 34), at=(-6, 9, 0)); box(tb, -9.6, 14, 0.4, 3.2, 6, 3.4, 'blade', rot=(0, 0, 14), at=(-9.6, 14, 0))

# ---------------------------------------------------------------- the temple's treasure blade, lying along +z, grip at the middle of the hand
model('butoh_sword'); sw = bone('sword', -1, 0, 0, 0)
box(sw, 0, -1.2, -4, 2.2, 2.4, 9, 'deep', art='bands'); box(sw, 0, -1.8, -9.4, 3.4, 3.6, 2.4, 'gold', art='gem'); box(sw, 0, -0.8, -11.6, 1.4, 1.6, 2.6, 'coral')
box(sw, 0, -4.4, 1.4, 3.2, 8.8, 2.2, 'gold', art='plate'); box(sw, 0, 4, 2.4, 2.4, 2.6, 2.2, 'coral'); box(sw, 0, -6.4, 2.4, 2.4, 2.6, 2.2, 'coral'); box(sw, 0, -1.6, 1.6, 4, 3.2, 3.2, 'aqua', art='gem')
for z0, y, h, l, m in ((2.4, -2.6, 5.4, 8, 'blade'), (10, -2.4, 6.0, 7.4, 'blade'), (17, -1.6, 6.6, 7.4, 'blade'), (24, -0.2, 6.2, 6.4, 'blade'), (30, 1.8, 4.8, 5, 'blade'), (34.6, 3.8, 2.8, 3.4, 'foam')):
    box(sw, 0, y, z0 + l / 2, 1.2, h, l + .4, m); box(sw, 0, y - .5, z0 + l / 2, 1.8, 1.2, l + .4, 'foam'); box(sw, 0, y + h - 1.4, z0 + l / 2 - .6, 1.7, 1.4, l, 'deep')

# ---------------------------------------------------------------- the heel: a bare foot with an anklet of little bells, toes +z, sole on y 0
model('butoh_foot'); ft = bone('foot', -1, 0, 0, 0)
box(ft, 0, 0, -6, 9, 6, 9, 'tan'); box(ft, 0, 1.4, 1, 9.6, 5.2, 8, 'tan'); box(ft, 0, 1.6, 7.4, 10.4, 4.2, 6, 'tan'); box(ft, 0, -0.6, -6, 8, 1, 8, 'leather'); box(ft, 0, .4, 7.4, 9.4, 1.4, 5.4, 'leather')
for x, w, l in ((-3.9, 3.2, 5.4), (-1.1, 2.3, 5), (1.3, 2.1, 4.4), (3.5, 2, 3.8), (5.4, 1.8, 3)):
    box(ft, x, 1.4, 10 + l / 2, w - .3, 3.2 if x < -2 else 2.6, l, 'tan'); box(ft, x, 3.4 if x < -2 else 3, 10 + l - 1.2, w - 1, 1, 1.8, 'pearl')
box(ft, 0, 5, -5, 7.4, 8, 7.4, 'tan'); box(ft, 0, 11, -5, 8.2, 11, 8.2, 'tan'); box(ft, 0, 9.6, -5, 9.4, 2, 9.4, 'gold', art='belt'); box(ft, 0, 13, -5, 9, 1, 9, 'gold')
for x, z in ((-4.8, -5), (4.8, -5), (0, -.2), (0, -9.8), (-3.4, -1.6), (3.4, -1.6)): box(ft, x, 7.8, z, 1.8, 2, 1.8, 'gold', art='gem')
box(ft, 0, 20, -5, 12, 9, 12, 'deep', art='fold'); box(ft, 0, 27, -5, 13.6, 4, 13.6, 'aqua', art='fold'); box(ft, 0, 19.4, -5, 12.6, 1.2, 12.6, 'foam')

# ---------------------------------------------------------------- a metronome of the temple stage: a stepped wooden case and a rod that swings
model('butoh_metronome'); cs = bone('case', -1, 0, 0, 0); rd = bone('rod', cs, 0, 8, 7.6)
box(cs, 0, 0, 0, 20, 3, 16, 'leather', art='plate'); box(cs, 0, 3, 0, 17, 1.6, 13.6, 'gold', art='belt')
for y, h, w, d in ((4.6, 8, 15, 12), (12.6, 8, 12.4, 10.4), (20.6, 8, 9.8, 8.8), (28.6, 7, 7.2, 7.2)): box(cs, 0, y, 0, w, h, d, 'timber', art='bands')
box(cs, 0, 7, 6.2, 8, 9, .5, 'pearl', art='bands'); box(cs, 0, 16, 5.3, 6, 9, .5, 'pearl', art='bands'); box(cs, 0, 25, 4.5, 4, 8, .5, 'pearl', art='bands')
box(cs, 0, 35.6, 0, 8.6, 2, 8.6, 'gold', art='plate'); box(cs, 0, 37.6, 0, 4, 4, 4, 'aqua', art='gem')
box(rd, 0, 8, 7.6, 1.3, 36, .8, 'gold'); box(rd, 0, 30, 8, 6, 5, 1.6, 'coral', art='plate'); box(rd, 0, 43, 7.6, 2.4, 2.4, 1.2, 'foam'); box(rd, 0, 6.4, 7.8, 3.2, 3.2, 1.4, 'gold', art='gem')

# ---------------------------------------------------------------- a column of the seabed temple with its sea lantern and coral
model('butoh_pillar'); pl = bone('pillar', -1, 0, 0, 0)
box(pl, 0, 0, 0, 16, 4, 16, 'prism', art='plate'); box(pl, 0, 4, 0, 13, 2, 13, 'prism', art='bands')
box(pl, 0, 6, 0, 10, 13, 10, 'prism', art='tiles'); box(pl, 0, 19, 0, 11.6, 2, 11.6, 'gold', art='belt'); box(pl, 0, 21, 0, 10, 13, 10, 'prism', art='tiles')
box(pl, 0, 34, 0, 13, 2.4, 13, 'prism', art='bands'); box(pl, 0, 36.4, 0, 16, 3, 16, 'prism', art='plate')
box(pl, 0, 39.4, 0, 8, 8, 8, 'light', art='gem'); box(pl, 0, 47.4, 0, 10, 1.6, 10, 'prism', art='plate')
for x, z, y, s in ((6.4, 4, 6, 1), (-6.4, -3, 22, -1), (4, -6.4, 38, 1)):
    box(pl, x, y, z, 2.4, 8, 2.4, 'coral', rot=(0, 0, -s * 24)); box(pl, x + s * 3.4, y + 4, z, 1.8, 6, 1.8, 'coral', rot=(0, 0, -s * 8)); box(pl, x + s * 1, y + 6, z + 1.6, 1.6, 5, 1.6, 'coral', rot=(26, 0, 0))

# ---------------------------------------------------------------- the temple gate
model('butoh_gate'); gt = bone('gate', -1, 0, 0, 0)
for s in (1, -1):
    box(gt, s * 22, 0, 0, 12, 4, 12, 'prism', art='plate'); box(gt, s * 22, 4, 0, 7, 46, 7, 'coral', art='bands'); box(gt, s * 22, 12, 0, 8.4, 3, 8.4, 'gold', art='belt'); box(gt, s * 22, 46, 0, 8.4, 3, 8.4, 'gold', art='belt')
    box(gt, s * 34, 54, 0, 8, 4.4, 8, 'prism', rot=(0, 0, s * 18)); box(gt, s * 38.6, 57.4, 0, 3, 6, 3, 'coral', rot=(0, 0, -s * 14))
box(gt, 0, 38, 0, 54, 4.4, 5, 'coral', art='bands'); box(gt, 0, 50, 0, 60, 5, 8, 'coral', art='bands'); box(gt, 0, 55, 0, 64, 3.6, 10, 'prism', art='plate')
box(gt, 0, 42.4, 0, 9, 8, 4, 'gold', art='plate'); box(gt, 0, 43.6, 2.2, 5, 5, .8, 'aqua', art='gem'); box(gt, 0, 58.6, 0, 7, 7, 3, 'light', art='gem')

# ---------------------------------------------------------------- the Sea God: a crowned colossus that rises from his own water (front +z)
model('butoh_god'); bd = bone('body', -1, 0, 20, 0); hd = bone('head', bd, 0, 42, 0)
ar = bone('armR', bd, -14, 38, 0); fr = bone('foreR', ar, -18, 26, 0); al = bone('armL', bd, 14, 38, 0); fl = bone('foreL', al, 18, 26, 0); be = bone('beard', hd, 0, 43, 7)
for y, h, w, d, m in ((0, 7, 34, 22, 'foam'), (6, 8, 27, 18, 'aqua'), (13, 8, 21, 14, 'deep')): box(bd, 0, y, 0, w, h, d, m, art='flow')
for s in (1, -1):
    for x, y, h in ((17, 2, 9), (12, -3, 8), (7, 1, 6)): box(bd, s * x, y, 10, 4, h, 3, 'aqua', art='flow', rot=(-10, 0, s * 14))
box(bd, 0, 20, 0, 19, 5, 12, 'gold', art='belt'); box(bd, 0, 18.6, 6.4, 7, 8, 1.4, 'aqua', art='gem'); box(bd, 0, 8, 7.4, 6, 12, 1.2, 'gold', art='bands')
box(bd, 0, 25, 0, 18, 8, 11, 'deep', art='scales'); box(bd, 0, 32, 0, 25, 11, 13, 'aqua', art='scales'); box(bd, -5.6, 34, 6.6, 10, 7.4, 1.4, 'deep', art='plate'); box(bd, 5.6, 34, 6.6, 10, 7.4, 1.4, 'deep', art='plate'); box(bd, 0, 37, 7.2, 4, 4, 1, 'foam', art='gem')
box(hd, 0, 43, 0, 13, 13, 12, 'pearl', art='godface'); box(hd, 0, 55, 0, 15, 3, 14, 'gold', art='belt'); box(hd, 0, 56, 7, 4, 4, 1.4, 'coral', art='gem')
box(hd, 0, 44, -7, 17, 14, 3, 'deep', art='flow'); box(hd, -7.6, 36, -3, 3, 19, 6, 'deep', art='flow'); box(hd, 7.6, 36, -3, 3, 19, 6, 'deep', art='flow')
for x, h, a in ((0, 11, 0), (-5, 8, 18), (5, 8, -18), (-8.6, 6, 38), (8.6, 6, -38)):
    box(hd, x, 58, 0, 2.6, h, 2.6, 'coral', rot=(0, 0, a), at=(x, 58, 0)); box(hd, x - math.sin(math.radians(a)) * h * .5 + 1.8, 58 + h * .45, 0, 1.6, h * .5, 1.6, 'coral', rot=(0, 0, a - 34)); box(hd, x - math.sin(math.radians(a)) * h, 58 + math.cos(math.radians(a)) * h - 1, 0, 2.2, 2.2, 2.2, 'foam')
for k in range(12):                                                   # the disc behind his head
    a = 2 * math.pi * (k + .5) / 12; x, y = math.cos(a) * 15.5, 50 + math.sin(a) * 15.5
    box(hd, x, y - 1.5, -9, 6.6, 3, 1.6, 'gold', rot=(0, 0, math.degrees(a) + 90)); 
    if k % 2: box(hd, math.cos(a) * 20, 50 + math.sin(a) * 20 - 3, -9, 2, 6.4, 1.2, 'foam', rot=(0, 0, math.degrees(a) - 90))
for x, l, w in ((0, 17, 4), (-3.6, 13, 3), (3.6, 13, 3), (-6, 8, 2), (6, 8, 2)): box(be, x, 45 - l, 6.6, w, l, 2, 'foam', art='hairs', rot=(-6, 0, x * 1.2), at=(x, 44, 6.6))
box(hd, 0, 44.6, 6.3, 10, 2.2, 1, 'foam', art='hairs')
for a, f, s in ((ar, fr, -1), (al, fl, 1)):
    box(a, s * 16, 36, 0, 10, 8, 12, 'gold', art='plate'); box(a, s * 17, 42, 0, 6, 4, 8, 'coral'); box(a, s * 18, 25, 0, 7, 13, 7, 'aqua', art='scales'); box(a, s * 18, 30, 0, 8.4, 2.6, 8.4, 'gold', art='belt')
    box(f, s * 18, 14, 0, 6.6, 13, 6.6, 'aqua', art='flow'); box(f, s * 18, 17, 0, 9, 7, 9, 'deep', art='fold'); box(f, s * 20, 6, -3, 5, 12, 2, 'deep', art='fold', rot=(14, 0, -s * 10))
    box(f, s * 18, 7, 0, 7, 7, 5, 'pearl')
    for k in range(3): box(f, s * 18 + (k - 1) * 2.3, 1.6, 1, 1.9, 5.6, 2.4, 'pearl')
    box(f, s * 18 - s * 4.4, 7, 1.4, 2.4, 5, 2.4, 'pearl', rot=(0, 0, -s * 30))

finish(sys.argv[1], 'magic_kit_draft', 512)
import numpy as np
sys.path.insert(0, __import__('os').path.dirname(__import__('os').path.abspath(__file__))); from sheet import Sheet, metal
def silk(u, e, R):
    q = e + .10 * np.sin(u * 5 + 1) + .04 * np.sin(u * 11); o = np.zeros(e.shape + (3,)); o[:] = R[2]
    for lo, k in ((-.6, 3), (.05, 4), (.62, 5)): o[q > lo] = R[k]
    o[np.abs(q + .2) < .07] = R[1]; o[np.abs(q - .42) < .05] = R[5]; o[np.abs(u) > .88] = R[1]; return o
s = Sheet(sys.argv[1] + '/magic_kit_draft.png')
s.env(0, silk, '081C52 0E3280 1650AE 2272D0 3C96E6 A6E8FF'); s.env(1, silk, '0E5AA8 1C86D6 34AEEE 66D0FA A6E8FF FFFFFF'); s.env(2, silk, '5A1030 9A1E48 D8385E F86A78 FFA89C FFE0D8'); s.env(3, silk, '7FC0E8 AEDCF6 D6F0FF EEFAFF FFFFFF FFFFFF')
own = np.full((32, 32, 4), 255.); own[..., :3] = (170, 170, 170); own[2:30, 2:30, :3] = (236, 236, 236); own[5:27, 5:27, :3] = (255, 255, 255); own[13:19, 13:19, :3] = (214, 214, 214)
s.tiles(own); s.smear('1650AE 2272D0 3C96E6 A6E8FF FFFFFF'); s.save()
