"""Game Magic figures (own designs, blocky): board pieces, the toy monster fish, a loot chest, a potion, the Dungeon Master's gavel and seal, an arcade button, table miniatures, an hourglass.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 1.3

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['ivory'] = ramp('6E6048 A8966E D2C29A EEE2C0 FFF8E2 FFFFFF')
R['crim'] = ramp('32040E 5E0A1C 921426 C62634 EC5048 FF8A70')
R['night'] = ramp('0A0820 16123A 241E58 362E7A 4E46A0 706AC4')
R['wood'] = ramp('2A1608 4A2A10 6E4018 945A24 B87A36 D89C52')
R['teal'] = ramp('04222A 0A3E46 126066 1E8886 3CB4A6 80DECC')
R['glass'] = ramp('5A7A9A 86AAC6 B0D2E6 D6ECF6 F4FCFF')
R['potion'] = ramp('5A0424 940A3A D01C54 FF4672 FF86A0 FFC4D0')
R['slime'] = ramp('0E3A10 1C6420 2E9232 4CBE48 84E46C C4FFA8')
R['iron'] = ramp('1A1A22 30303C 4A4A5A 6A6A7E 9090A6 BEBED0')
R['blue'] = ramp('04143E 0A2872 1244AC 2468E0 4C96FF A4CCFF')
R['yell'] = ramp('5A3A02 946202 D09204 FCC214 FFE250 FFF6B0')
R['green'] = ramp('022E14 065A24 0C8834 18B846 4AE070 A8FFB8')

def cube(b, x, y, z, w, h, d, mat, art='chip', rot=(0, 0, 0), at=None): box(b, x, y - h / 2, z, w, h, d, mat, rot=rot, at=at, art=art)      # y = middle
def stand(b, x, y, z, w, h, d, mat, art='plate', rot=(0, 0, 0), at=None): box(b, x, y, z, w, h, d, mat, rot=rot, at=at, art=art)          # y = foot

# ---------------------------------------------------------------- board pieces: a joint each, all standing on 0; even joints ivory, odd crimson
model('game_pieces')
def base(b, m):
    stand(b, 0, 0, 0, 12, 3, 12, m); stand(b, 0, 3, 0, 9, 2, 9, 'gold'); 
for kind in ('pawn', 'rook', 'knight', 'king'):
    for m in ('ivory', 'crim'):
        b = bone(kind + m, -1, 0, 0, 0); base(b, m)
        if kind == 'pawn':
            stand(b, 0, 5, 0, 7, 3, 7, m); stand(b, 0, 8, 0, 4.6, 7, 4.6, m); stand(b, 0, 15, 0, 8, 2, 8, 'gold'); stand(b, 0, 17, 0, 7.4, 7, 7.4, m); stand(b, 0, 24, 0, 4, 2, 4, m)
        elif kind == 'rook':
            stand(b, 0, 5, 0, 8, 12, 8, m, art='wall'); stand(b, 0, 17, 0, 11, 4, 11, m)
            for x, z in ((-4, -4), (4, -4), (-4, 4), (4, 4), (0, 4), (0, -4), (4, 0), (-4, 0)):
                if x and z: stand(b, x, 21, z, 3.4, 4, 3.4, m)
            stand(b, 0, 11, 4.2, 2.6, 4, .6, 'night', art=None)
        elif kind == 'knight':
            stand(b, 0, 5, -1, 8, 5, 8, m); stand(b, 0, 8, -1.6, 6, 14, 6, m, rot=(10, 0, 0)); cube(b, 0, 22, 1.6, 6.6, 7, 10, m); cube(b, 0, 20.4, 7.6, 5.4, 4.6, 4, m)
            for a in (-1, 1): stand(b, a * 2.2, 25.4, -1, 1.8, 4, 2.6, m); cube(b, a * 3.4, 23.4, 3.6, .4, 1.8, 1.8, 'gold', art=None)
            for y in (13, 17, 21): cube(b, 0, y, -5 + (y - 13) * .12, 2, 3.4, 2.4, 'gold')
        else:
            stand(b, 0, 5, 0, 8, 4, 8, m); stand(b, 0, 9, 0, 5.4, 11, 5.4, m); stand(b, 0, 20, 0, 9, 3, 9, 'gold'); stand(b, 0, 23, 0, 7, 5, 7, m); stand(b, 0, 28, 0, 9, 1.6, 9, 'gold')
            stand(b, 0, 29.6, 0, 2.2, 7, 2.2, 'gold', art=None); cube(b, 0, 34, 0, 6.4, 2.2, 2.2, 'gold', art=None)

# ---------------------------------------------------------------- the toy monster: a wind-up anglerfish of painted wood, mouth to +z, middle of the body at 0
model('game_fish')
body = bone('body', -1, 0, 0, 0); jaw = bone('jaw', body, 0, -4, -1); tail = bone('tail', body, 0, 0, -11); tail2 = bone('tail2', tail, 0, 0, -17); key = bone('key', body, 0, 10, -4); finl = bone('finl', body, 9, -2, -2); finr = bone('finr', body, -9, -2, -2); lure = bone('lure', body, 0, 9, 7)
cube(body, 0, 2, -3, 18, 14, 16, 'teal', art='plate'); cube(body, 0, 4, 8, 17, 9, 9, 'teal', art='plate'); cube(body, 0, 9.6, -3, 14, 2.4, 14, 'teal', art='plate'); cube(body, 0, -4.6, -6, 15, 3, 10, 'ivory', art='plate')
cube(body, 0, -1.2, 7.4, 15, 1.6, 9, 'crim', art=None)                        # the roof of the mouth
for x in (-7, -4, -1.2, 1.6, 4.4, 7.2):
    cube(body, x, -2.6 - (abs(x) % 2), 12, 1.9, 3.6, 1.4, 'ivory', art=None)
for a in (-1, 1):
    for z in (6, 9): cube(body, a * 7.8, -2.4, z, 1.2, 3, 1.8, 'ivory', art=None)
    cube(body, a * 8.8, 5.6, 5.6, 1.2, 8.6, 8.6, 'ivory', art=None); cube(body, a * 9.6, 5.6, 6.6, .6, 4.6, 4.6, 'night', art=None); cube(body, a * 10, 6.8, 7.8, .4, 1.6, 1.6, 'light', art=None)
    cube(body, a * 3.6, 8, 12.6, 3.4, 2, .8, 'night', art=None, rot=(0, 0, a * 24))
    for z in (-8, -3, 2): cube(body, a * 9.2, 1, z, .6, 2.4, 2.4, 'gold', art=None)          # rivets of a toy
for z, h in ((-8, 4), (-3, 6), (2, 4.6)): cube(body, 0, 10 + h / 2, z, 2, h, 3.4, 'crim', art='plate', rot=(-18, 0, 0))
cube(jaw, 0, -7.4, 6, 16, 4.4, 15, 'teal', art='plate'); cube(jaw, 0, -10, 5, 13, 1.6, 12, 'ivory', art='plate'); cube(jaw, 0, -4.9, 6, 13, .8, 12, 'crim', art=None); cube(jaw, 0, -4, 7, 6, 1.2, 8, 'potion', art=None)
for x in (-6.8, -3.6, -.4, 2.8, 6): cube(jaw, x + .4, -3.4 - (abs(x) % 2) * .6, 12.6, 1.9, 3.8, 1.4, 'ivory', art=None)
for a in (-1, 1):
    for z in (5, 8.6): cube(jaw, a * 7, -3.8, z, 1.3, 2.8, 1.8, 'ivory', art=None)
cube(tail, 0, 1, -14, 11, 9, 7, 'teal', art='plate'); cube(tail, 0, 6, -14, 2, 2.6, 5, 'crim', art='plate')
cube(tail2, 0, 1, -20, 6, 5, 7, 'teal', art='plate'); cube(tail2, 0, 8, -27, 2.6, 15, 8, 'crim', art='plate', rot=(-34, 0, 0)); cube(tail2, 0, -6, -27, 2.6, 15, 8, 'crim', art='plate', rot=(34, 0, 0))
cube(key, 0, 13, -4, 2.2, 6, 2.2, 'iron', art='plate'); 
for a in (-1, 1): cube(key, a * 4, 19, -4, 6.4, 7, 2, 'gold', art='plate'); cube(key, a * 4, 19, -4, 2.2, 2.6, 2.4, 'night', art=None)
cube(key, 0, 17, -4, 3, 3, 2.6, 'gold', art=None)
for a, b in ((1, finl), (-1, finr)):
    cube(b, a * 13, -3, -3, 8, 1.6, 8, 'crim', art='plate', rot=(0, a * 16, -a * 16)); cube(b, a * 17.6, -4.6, -5, 4, 1.4, 6, 'gold', art='plate', rot=(0, a * 24, -a * 24))
cube(lure, 0, 14, 8.6, 1.2, 9, 1.2, 'wood', art=None, rot=(24, 0, 0)); cube(lure, 0, 17.4, 12.4, 1.2, 1.2, 7, 'wood', art=None); cube(lure, 0, 15, 16, 4.4, 4.4, 4.4, 'light', art=None)

# ---------------------------------------------------------------- a loot chest, lid hinged at the back; 0 = its floor
model('game_chest')
c = bone('chest', -1, 0, 0, 0); lid = bone('lid', c, 0, 10, -6)
stand(c, 0, 0, 0, 16, 10, 12, 'wood', art='bands')
for a in (-1, 1):
    stand(c, a * 7.6, -.2, 0, 1.6, 10.4, 12.6, 'iron'); 
    for z in (-1, 1): stand(c, a * 7.4, -.4, z * 5.6, 2.2, 2.4, 2.2, 'gold')
stand(c, 0, 9.4, 0, 14, .9, 10, 'light', art=None); stand(c, -3, 9.6, 1, 5, 3, 5, 'gold', art=None); stand(c, 3.4, 9.6, -1, 4, 4.4, 4, 'teal', art='gem'); stand(c, 1, 9.6, 2.6, 3, 2.4, 3, 'potion', art='gem')
stand(c, 0, 6, 6.3, 3.4, 5, 1, 'gold', art='plate')
stand(lid, 0, 10, 0, 16.4, 4, 12.4, 'wood', art='bands'); stand(lid, 0, 14, 0, 16.4, 2.4, 8.6, 'wood', art='bands')
for a in (-1, 1): stand(lid, a * 7.6, 9.9, 0, 1.8, 4.4, 12.8, 'iron'); stand(lid, a * 7.6, 14, 0, 1.8, 2.8, 9, 'iron')
stand(lid, 0, 10, 6.4, 3, 2.6, 1, 'gold')

# ---------------------------------------------------------------- the health potion: a great bottle, 0 = its foot
model('game_potion')
p = bone('bottle', -1, 0, 0, 0); cork = bone('cork', p, 0, 25, 0)
stand(p, 0, 0, 0, 10, 2, 10, 'glass'); stand(p, 0, 2, 0, 15, 11, 15, 'potion', art='chip'); stand(p, 0, 13, 0, 13, 2, 13, 'glass'); stand(p, 0, 15, 0, 9, 2, 9, 'glass'); stand(p, 0, 17, 0, 6, 6, 6, 'glass'); stand(p, 0, 23, 0, 8, 2.4, 8, 'gold')
for a in (-1, 1):
    cube(p, a * 7.6, 9, a * 3, .5, 4.6, 2, 'glass', art=None); cube(p, a * -3, 9, a * 7.6, 2, 4.6, .5, 'glass', art=None)
    cube(p, 0, 7, a * 7.7, 7, 2.2, .5, 'ivory', art=None); cube(p, 0, 7, a * 7.8, 2.2, 7, .5, 'ivory', art=None)         # the white cross of healing
    cube(p, a * 7.7, 7, 0, .5, 2.2, 7, 'ivory', art=None); cube(p, a * 7.8, 7, 0, .5, 7, 2.2, 'ivory', art=None)
stand(cork, 0, 25, 0, 5, 4, 5, 'wood', art='bands')

# ---------------------------------------------------------------- the gavel: the grip end at 0, the handle up +y, the head across it (it strikes towards +z); and its sounding block
model('game_gavel')
g = bone('gavel', -1, 0, 0, 0); blk = bone('block', -1, 0, 0, 0)
stand(g, 0, -1, 0, 4.4, 3, 4.4, 'gold'); stand(g, 0, 2, 0, 3, 22, 3, 'wood', art='bands'); stand(g, 0, 8, 0, 4, 1.6, 4, 'gold'); 
cube(g, 0, 29, 0, 11, 11, 14, 'wood', art='bands'); 
for a in (-1, 1):
    cube(g, 0, 29, a * 9, 12.6, 12.6, 4, 'wood', art='plate'); cube(g, 0, 29, a * 6.6, 13.4, 13.4, 1.4, 'gold', art='plate'); cube(g, 0, 29, a * 11.4, 10, 10, 1, 'gold', art='plate')
stand(blk, 0, 0, 0, 22, 3, 22, 'night'); stand(blk, 0, 3, 0, 17, 3, 17, 'wood', art='bands'); stand(blk, 0, 6, 0, 12, 1.4, 12, 'gold')

# ---------------------------------------------------------------- the seal of the verdict: a great stamp, its printing face at 0
model('game_stamp')
s = bone('stamp', -1, 0, 0, 0)
stand(s, 0, 0, 0, 22, 2.4, 22, 'crim'); stand(s, 0, 2.4, 0, 20, 5, 20, 'gold'); stand(s, 0, 7.4, 0, 14, 2, 14, 'wood'); stand(s, 0, 9.4, 0, 7, 9, 7, 'wood', art='bands'); stand(s, 0, 18.4, 0, 12, 7, 12, 'crim'); stand(s, 0, 25.4, 0, 8, 2, 8, 'gold')
for a in (-1, 1):
    for r in (-45, 45):
        cube(s, 0, 4.9, a * 10.2, 1.8, 6.4, .6, 'crim', art=None, rot=(0, 0, r)); cube(s, a * 10.2, 4.9, 0, .6, 6.4, 1.8, 'crim', art=None, rot=(r, 0, 0))

# ---------------------------------------------------------------- an arcade button, its face to +z, middle at 0: the housing and a dome in four colours, each with its own sign
model('game_button')
h = bone('housing', -1, 0, 0, 0)
for w, hh in ((18, 10), (10, 18), (15, 15)): cube(h, 0, 0, -2.6, w, hh, 5, 'iron', art='plate')
for w, hh in ((15, 8), (8, 15), (12.4, 12.4)): cube(h, 0, 0, .2, w, hh, 1.4, 'night', art='plate')
for k, m in enumerate(('crim', 'blue', 'green', 'yell')):
    b = bone(m, -1, 0, 0, 0)
    for w, hh, z, d in ((13, 7, 2.4, 4), (7, 13, 2.4, 4), (11, 11, 2.4, 4), (10, 5, 5, 1.8), (5, 10, 5, 1.8), (8, 8, 5, 1.8)): cube(b, 0, 0, z, w, hh, d, m, art='plate')
    for i in range(4):
        y = 3 - i * 1.0 if k < 2 else -3 + i * 1.0
        if k % 2 == 0: cube(b, 0, y, 6.2, 1.6 + i * 1.8, 1.1, .5, 'ivory', art=None)          # an arrow up, down
        else: cube(b, y, 0, 6.2, 1.1, 1.6 + i * 1.8, .5, 'ivory', art=None)                    # right, left
    if k % 2 == 0: cube(b, 0, -2.6 if k == 0 else 2.6, 6.2, 2.4, 3.4, .5, 'ivory', art=None)
    else: cube(b, -2.6 if k == 1 else 2.6, 0, 6.2, 3.4, 2.4, .5, 'ivory', art=None)

# ---------------------------------------------------------------- table miniatures on their round stands, facing +z: a slime, a goblin, a little red dragon
model('game_minis')
def foot(b):
    for w, d in ((16, 9), (9, 16), (13, 13)): stand(b, 0, 0, 0, w, 2, d, 'night')
    for w, d in ((14, 7), (7, 14), (11, 11)): stand(b, 0, 2, 0, w, .8, d, 'gold', art=None)
a = bone('slime', -1, 0, 0, 0); foot(a); stand(a, 0, 2.8, 0, 13, 10, 12, 'slime', art='chip'); stand(a, 0, 12.8, 0, 9, 2.4, 8, 'slime')
for x in (-3, 3): cube(a, x, 8.6, 6.2, 2.6, 3, .5, 'night', art=None); cube(a, x + .6, 9.4, 6.5, 1, 1, .3, 'ivory', art=None)
cube(a, 0, 5, 6.2, 6, 1.2, .5, 'night', art=None)
g2 = bone('goblin', -1, 0, 0, 0); foot(g2)
for x in (-2.4, 2.4): stand(g2, x, 2.8, 0, 3, 5, 3.4, 'leather')
stand(g2, 0, 7.8, 0, 9, 7, 6, 'wood', art='belt'); stand(g2, 0, 14.8, 0, 9, 8, 8, 'slime', art='chip')
for a_ in (-1, 1):
    cube(g2, a_ * 6.6, 19, 0, 5, 2.2, 1.6, 'slime', rot=(0, 0, a_ * 24)); cube(g2, a_ * 2.2, 19.6, 4.1, 2.2, 1.4, .5, 'yell', art=None); stand(g2, a_ * 6, 8, 0, 2.8, 7, 3, 'slime', rot=(0, 0, a_ * 16))
cube(g2, 0, 16.6, 4.1, 5, 1.2, .5, 'night', art=None); stand(g2, 7.6, 6, 3, 2, 16, 2, 'wood', art=None); cube(g2, 7.6, 23, 3, 5, 5, 4, 'iron', art='plate')
d = bone('drake', -1, 0, 0, 0); foot(d)
stand(d, 0, 2.8, -1, 9, 8, 9, 'crim', art='scales'); stand(d, 0, 9, 3, 5, 9, 5, 'crim', art='scales', rot=(24, 0, 0)); cube(d, 0, 20, 7, 7, 6, 8, 'crim'); cube(d, 0, 18.6, 12.4, 5, 3.4, 4, 'crim')
for a_ in (-1, 1):
    cube(d, a_ * 3.6, 21, 9, .4, 1.6, 1.8, 'yell', art=None); cube(d, a_ * 2.4, 24.4, 4, 1.6, 4.4, 1.6, 'ivory', rot=(-30, 0, 0))
    cube(d, a_ * 9, 14, -3, 10, 9, 1.2, 'night', art='plate', rot=(0, a_ * 20, a_ * 26)); cube(d, a_ * 14.6, 19, -4.6, 3, 7, 1.4, 'crim', rot=(0, a_ * 24, a_ * 34))
stand(d, 0, 2.8, -8, 4, 3, 6, 'crim'); stand(d, 0, 3, -12, 2.4, 2, 4, 'yell')

# ---------------------------------------------------------------- an hourglass, middle at 0
model('game_hourglass')
hg = bone('glass', -1, 0, 0, 0)
for a in (-1, 1):
    cube(hg, 0, a * 12, 0, 16, 3, 16, 'wood', art='plate'); cube(hg, 0, a * 14, 0, 11, 1.6, 11, 'gold')
    for w, y in ((11, 8.6), (7, 5), (3.4, 2)): cube(hg, 0, a * y, 0, w, 3.6, w, 'glass', art=None)
    for x in (-1, 1): cube(hg, x * 6.8, a * 5.4, x * a * 6.8, 2, 11, 2, 'gold', art=None)
cube(hg, 0, -8.6, 0, 11.6, 3.8, 11.6, 'yell', art=None); cube(hg, 0, -5, 0, 4, 3.8, 4, 'yell', art=None); cube(hg, 0, 0, 0, 1, 10, 1, 'yell', art=None); cube(hg, 0, 9, 0, 11.4, 2, 11.4, 'yell', art=None)

finish(sys.argv[1], 'magic_kit_draft', 512)
import numpy as np
sys.path.insert(0, __import__('os').path.dirname(__import__('os').path.abspath(__file__))); from sheet import Sheet, metal
def silk(u, e, R):
    q = e + .10 * np.sin(u * 5 + 1) + .04 * np.sin(u * 11); o = np.zeros(e.shape + (3,)); o[:] = R[2]
    for lo, k in ((-.6, 3), (.05, 4), (.62, 5)): o[q > lo] = R[k]
    o[np.abs(q + .2) < .07] = R[1]; o[np.abs(q - .42) < .05] = R[5]; o[np.abs(u) > .88] = R[1]; return o
s = Sheet(sys.argv[1] + '/magic_kit_draft.png')
s.env(0, silk, '5A3A02 946202 D09204 FCC214 FFE250 FFF6B0'); s.env(1, metal, '0A0820 16123A 241E58 4E46A0 8C86E0 DCDAFF'); s.env(2, silk, '32040E 5E0A1C 921426 C62634 EC5048 FF8A70'); s.env(3, metal, '6E6048 A8966E D2C29A EEE2C0 FFF8E2 FFFFFF')
own = np.full((32, 32, 4), 255.); own[..., :3] = (170, 170, 170); own[2:30, 2:30, :3] = (236, 236, 236); own[5:27, 5:27, :3] = (255, 255, 255); own[13:19, 13:19, :3] = (214, 214, 214)
s.tiles(own); s.smear('5E0A1C C62634 FCC214 FFE250 FFF6B0'); s.save()
