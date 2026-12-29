"""Created things of Creation Magic: blocky weapons, a wall, beasts, a steed, a colossus, built, lit and baked in Blender through spell_lib.
16 units = one block, one texture pixel a unit. Run: python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
import numpy as np, spell_lib
from spell_lib import *
spell_lib.K = 1
def rgb(h): return np.array([(h >> 16) & 255, (h >> 8) & 255, h & 255], float)
def pick(cols, g, h, w): a = np.array([rgb(c) for c in cols]); return a[g.integers(0, len(cols), (h, w))]
FLAT = {'ivory': (0xEFE8D2, 0xE6DEC4, 0xF7F2E2, 0xDDD4B8), 'ivory2': (0xC9BFA0, 0xBEB394, 0xD4CBAE), 'gold': (0xEDB72E, 0xF8CC48, 0xD99E1E, 0xFFD960), 'steel': (0xC3D3E4, 0xD4E2F0, 0xB0C2D6),
        'wrap': (0x14505C, 0x103F49, 0x1B6270), 'wood': (0x9A7446, 0x8A663C, 0xA88254), 'dark': (0x4C505E, 0x424654, 0x585D6C), 'hide': (0xE9E8F2, 0xDDDBE8, 0xF5F5FC),
        'sea': (0x22468A, 0x1D3B76, 0x28529C), 'seabelly': (0x6C8FC4, 0x5F80B6, 0x7A9DD0), 'seafin': (0x46A8E0, 0x58BCEC, 0x3A92CC), 'wind': (0x9CF0D0, 0x84E4C2, 0xB8FCE0), 'wind2': (0x1E9C84, 0x178670, 0x2AB498),
        'canvas': (0xF4EFE0, 0xECE6D4, 0xF8F4E8), 'pbody': (0xF0ECE4, 0xE4DFD4), 'pmane': (0xF0ECE4, 0xE4DFD4), 'cloth': (0x128C88, 0x0F7A78, 0x17A09A)}
for k in list(FLAT) + ['quartz', 'stone', 'stone2', 'mana', 'eye', 'bench', 'furnace', 'picture', 'crystal', 'crystal2', 'cobble']: R[k] = R['rock']   # painted below, not from a ramp
_paint = spell_lib.paint
def blocks(f, light):
    m = f['mat']; h, w = light.shape; g = seed(f['id']); y, x = np.mgrid[0:h, 0:w]; side = f['side']; up = h - 1 - y
    edge = lambda out, a, b: (out.__setitem__((y == 0) | (x == 0), out[(y == 0) | (x == 0)] * a), out.__setitem__((y == h - 1) | (x == w - 1), out[(y == h - 1) | (x == w - 1)] * b))
    if m in FLAT:
        out = pick(FLAT[m], g, h, w)
        if min(w, h) > 2: edge(out, 1.14, .74)
        if m == 'steel' and w > 3 and side in ('front', 'back'): out[:, :1] = rgb(0xF4FBFF); out[:, -1:] = rgb(0xF4FBFF); out[:, 1:2] *= .9
        if m == 'wood': u = x if h >= w else y; out[u % 3 == 2] *= .82
        if m == 'wrap': out[(x + y) % 4 == 0] *= 1.45
        if m == 'sea':
            out[(x + (y // 3) % 2 * 2) % 4 == 0] *= .8; out[y % 3 == 2] *= .84; sp = noise(g, h, w, 3); out[sp > .74] = rgb(0xEAF4FF)
        if m == 'seafin': out[(x % 3) == 0] *= .7; out[y == 0] = rgb(0xBFE4FF)
        if m in ('wind', 'wind2'): u = y if h >= w else x; out[u % 4 == 0] = rgb(0xF4FFFB) if m == 'wind' else rgb(0xBFF8E4); light = light * .35 + .55
        if m == 'hide': out[noise(g, h, w, 4) > .7] *= .94
        if m == 'pmane': out *= .8
        if m in ('pbody', 'pmane'):
            u = x if h >= w else y; out[(u % 4 == 1) & (noise(g, h, w, 3) > .45)] *= .72; out[noise(g, h, w, 4) > .72] = rgb(0xFFFFFF)      # brush strokes; the paint's colour is laid on in the game
        if m == 'cloth': out[(y == h - 2)] = rgb(0xF8CC48)
    elif m == 'quartz':
        out = pick((0xF1EBDA, 0xEAE3CF, 0xF6F1E4), g, h, w); row = up // 16; u = x + row % 2 * 8
        out[up % 16 == 0] = rgb(0xA89C7E); out[u % 16 == 0] = rgb(0xA89C7E); out[up % 16 == 15] *= 1.08; out[u % 16 == 1] *= 1.06; out[up % 16 == 1] *= .9
    elif m in ('stone', 'stone2'):
        out = pick((0xB9B4A6, 0xADA899, 0xC5C0B2, 0xA29D90) if m == 'stone' else (0x87847C, 0x7B7871, 0x94918A), g, h, w); row = up // 8; u = x + row % 2 * 8
        out[up % 8 == 0] = rgb(0x55524C); out[u % 16 == 0] = rgb(0x55524C); out[up % 8 == 7] *= 1.14
        if min(w, h) > 6: edge(out, 1.16, .7)
    elif m == 'cobble':
        out = pick((0x8A8A8A, 0x76767A, 0x9C9C9C, 0x6A6A6E), g, h // 2 + 1, w // 2 + 1).repeat(2, 0).repeat(2, 1)[:h, :w]; edge(out, 1.15, .65)
    elif m == 'mana':
        out = pick((0x22D8C4, 0x30E8D0, 0x17BCB0), g, h, w)
        if min(w, h) > 2: out[(y == 0) | (x == 0)] = rgb(0xC8FFF4); out[(y == h - 1) | (x == w - 1)] = rgb(0x0C7C84)
        if min(w, h) > 4: out[2:4, 2:4] = rgb(0xF4FFFF)
        light = light * 0 + .78
    elif m in ('crystal', 'crystal2'):
        a = noise(g, h, w, 4); d = ((x + y) // 4) % 3; out = np.array([rgb(c) for c in (0x6FD8F0, 0x9CECFF, 0x4CB4E0)])[d]
        if m == 'crystal2': out = np.array([rgb(c) for c in (0xC9A8FF, 0xE4D0FF, 0xA880F0)])[d]
        if min(w, h) > 2: out[(y == 0) | (x == 0)] = rgb(0xF2FFFF); out[(y == h - 1) | (x == w - 1)] = rgb(0x2A6CA8)
        out[(x - y) % 11 == 0] = rgb(0xE8FCFF); light = light * .3 + .6
    elif m == 'eye':
        out = pick((0x0E5A60, 0x0E5A60), g, h, w); out[:max(1, h // 2), :max(1, w // 2)] = rgb(0xE8FFFA); out[h // 2:, w // 2:] = rgb(0x30E8D0); light = light * 0 + .8
    elif m == 'bench':
        out = pick((0x9A7446, 0x8A663C, 0xA88254), g, h, w); out[x % 4 == 0] *= .8
        if side == 'top': out[(x % 5 == 0) | (y % 5 == 0)] = rgb(0x3A2814); edge(out, .7, .7)
        elif side != 'bottom':
            out[:3] = rgb(0x6A4A28); out[5:11, 2:6] = rgb(0xB8BCC4); out[5:7, 2:6] = rgb(0x6A6E78); out[5:13, 10:12] = rgb(0x5A3C1E); out[4:7, 9:14] = rgb(0xC8CCD4); edge(out, 1.1, .7)
    elif m == 'furnace':
        out = pick((0x84848A, 0x74747A, 0x94949A), g, h // 2 + 1, w // 2 + 1).repeat(2, 0).repeat(2, 1)[:h, :w]; edge(out, 1.15, .65)
        if side == 'front': out[8:14, 3:13] = rgb(0x1A1418); out[10:14, 4:12] = pick((0x30E8D0, 0x8CFFF0, 0x12A6A0), g, 4, 8); out[3:6, 3:13] = rgb(0x4A4A50)
    elif m == 'picture':
        out = pick((0xF4EFE0, 0xECE6D4), g, h, w)
        if side == 'front':
            art = ["................", "..##........##..", "..###......###..", "..####....####..", "..############..", "..#oo######oo#..", "..############..", "...##########...", "....###..###....", "....##....##....", ".....######.....", "......####......"]
            cols = (0xE8303C, 0x2F6CE8, 0xF8C423, 0x2FB86A); n = noise(seed(f['id'], 7), h, w, 5)
            for yy in range(h):
                for xx in range(w):
                    a = int(yy * len(art) / h); b = int(xx * 16 / w); c = art[a][b]
                    if c == '#': out[yy, xx] = rgb(cols[int(np.clip((n[yy, xx] - .25) * 8, 0, 3))])
                    if c == 'o': out[yy, xx] = rgb(0x14141C)
    else: return _paint(f, light)
    return np.clip(out * (.62 + .55 * light)[..., None], 0, 255)
spell_lib.paint = blocks

def one(name): model(name); return bone('root', -1, 0, 0, 0)
def c(b, x, y, z, w, h, d, m, **k): box(b, x, y, z, w, h, d, m, **k)      # x, z the middle, y the foot
S = (1, -1)

# ---- the sword: stands up, the pommel at 0
r = one('creation_blade'); c(r, 0, 0, 0, 4, 3, 3, 'gold'); c(r, 0, .5, 0, 2, 2, 4, 'mana'); c(r, 0, 3, 0, 2.4, 7, 2.4, 'wrap'); c(r, 0, 10, 0, 14, 2.5, 3, 'gold')
for s in S: c(r, s * 8, 9, 0, 2.5, 5, 3, 'gold'); c(r, s * 8, 14, 0, 1.5, 2, 1.5, 'mana')
c(r, 0, 9.5, 0, 5, 4, 4.4, 'mana'); c(r, 0, 12.5, 0, 7, 23, 1.6, 'steel'); c(r, 0, 14, 0, 2, 19, 2.4, 'mana'); c(r, 0, 35.5, 0, 5, 2, 1.6, 'steel'); c(r, 0, 37.5, 0, 3, 2, 1.6, 'steel'); c(r, 0, 39.5, 0, 1.2, 2, 1.4, 'steel')
# ---- the spear
r = one('creation_spear'); c(r, 0, 0, 0, 3.4, 38, 3.4, 'wood'); c(r, 0, -3, 0, 4, 4, 4, 'gold'); c(r, 0, 12, 0, 3.4, 2, 3.4, 'gold'); c(r, 0, 16, 0, 3, 7, 3, 'wrap'); c(r, 0, 37, 0, 5, 3, 5, 'gold')
for s in S: c(r, s * 4.5, 39, 0, 4, 2, 2, 'gold'); c(r, s * 6, 41, 0, 1.5, 3, 1.5, 'gold'); c(r, s * 2.6, 31, 0, 1.2, 6, 1.2, 'mana')
for y, w, h in ((40, 8, 4), (44, 13, 4), (48, 10, 3), (51, 7, 3), (54, 4, 3), (57, 2, 3)): c(r, 0, y, 0, w, h, 2.4, 'steel')
c(r, 0, 40, 0, 2.6, 14, 3.6, 'mana')
# ---- the axe
r = one('creation_axe'); c(r, 0, 0, 0, 2.6, 34, 2.6, 'wood'); c(r, 0, -2, 0, 4, 3, 4, 'gold'); c(r, 0, 5, 0, 3.4, 7, 3.4, 'wrap'); c(r, 0, 24, 0, 5, 11, 4, 'gold'); c(r, 0, 35, 0, 2, 5, 2, 'steel'); c(r, 0, 27.5, 0, 3, 4, 5, 'mana')
for s in S: c(r, s * 4.5, 25, 0, 5, 9, 2, 'steel'); c(r, s * 8, 23, 0, 3, 13, 1.6, 'steel'); c(r, s * 10.5, 21, 0, 2.4, 17, 1.2, 'steel')
# ---- the hammer: a long grip and a great head
r = one('creation_hammer'); c(r, 0, 0, 0, 5, 42, 5, 'wood'); c(r, 0, -3, 0, 6, 4, 6, 'gold'); c(r, 0, 4, 0, 6.4, 11, 6.4, 'wrap'); c(r, 0, 22, 0, 6.6, 2.4, 6.6, 'gold'); c(r, 0, 38, 0, 8, 3, 8, 'gold'); c(r, 0, 41, 0, 26, 14, 14, 'stone')
for s in S: c(r, s * 15.5, 39.5, 0, 6, 17, 17, 'ivory'); c(r, s * 9, 40, 0, 2.4, 16, 16, 'gold'); c(r, s * 19, 43, 0, 1.6, 10, 10, 'mana')
c(r, 0, 45, 0, 7, 7, 15.6, 'mana'); c(r, 0, 55, 0, 10, 2, 10, 'gold')
# ---- the bow
r = one('creation_bow'); c(r, 0, 14, 0, 3, 8, 3, 'wrap')
for y, x, h in ((22, .8, 6), (27, 2.6, 5), (31, 4.6, 4)): c(r, x, y, 0, 2.6, h, 2, 'ivory'); c(r, x, 36 - y - h, 0, 2.6, h, 2, 'ivory')
for y in (34, -2): c(r, 6.8, y, 0, 3.4, 3.4, 2.4, 'gold')
c(r, 7.6, 0, 0, .7, 36, .7, 'mana'); c(r, -1.6, 16, 0, 1.6, 4, 3.4, 'mana')
# ---- the shield, its face +z
r = one('creation_shield'); c(r, 0, 4, 0, 16, 16, 2, 'ivory'); c(r, 0, 2, 0, 12, 2, 2, 'ivory'); c(r, 0, 0, 0, 8, 2, 2, 'ivory'); c(r, 0, 20, 0, 20, 2.4, 3.4, 'gold')
for s in S:
    c(r, s * 9, 6, 0, 2.4, 14, 3.4, 'gold')
    for x, y in ((7.4, 3.8), (5.4, 1.8), (3.4, -.2)): c(r, s * x, y, 0, 2.6, 2.4, 3.4, 'gold')
c(r, 0, -2, 0, 4.6, 2.2, 3.4, 'gold'); c(r, 0, 2, 1.1, 3, 17, 1, 'cloth'); c(r, 0, 12, 1.1, 14, 3, 1, 'cloth'); c(r, 0, 10.5, 1.8, 6.5, 6, 1.6, 'gold'); c(r, 0, 12, 3, 3.4, 3.4, 1.2, 'mana')
# ---- the arrow
r = one('creation_arrow'); c(r, 0, 0, 0, 1.6, 22, 1.6, 'wood'); c(r, 0, 21, 0, 8, 2.4, 2.4, 'steel'); c(r, 0, 23.4, 0, 5, 2, 2.4, 'steel'); c(r, 0, 25.4, 0, 2, 2.4, 1.6, 'steel'); c(r, 0, 20, 0, 2.6, 1.4, 2.6, 'gold'); c(r, 0, -1, 0, 2.4, 1.6, 2.4, 'gold')
for s in S:
    c(r, s * 3.6, 19.4, 0, 1.8, 2, 2, 'steel'); c(r, s * 2.6, .6, 0, 3.8, 7, 1, 'mana'); c(r, 0, .6, s * 2.6, 1, 7, 3.8, 'mana'); c(r, s * 4.8, -.8, 0, 1.4, 5, 1, 'mana'); c(r, 0, -.8, s * 4.8, 1, 5, 1.4, 'mana')
# ---- the steed (front +z, hooves on 0)
model('creation_steed'); r = bone('root', -1, 0, 0, 0)
c(r, 0, 12, 0, 10, 10, 21, 'hide'); c(r, 0, 12.6, 8, 11, 9.8, 5, 'ivory'); c(r, 0, 15, -2, 10.8, 7.6, 10, 'cloth'); c(r, 0, 22, -2, 8, 2, 9, 'wrap'); c(r, 0, 23, 2, 8.4, 3, 1.6, 'gold'); c(r, 0, 23, -6, 8.4, 3, 1.6, 'gold'); c(r, 0, 15.5, 10.6, 6, 5, 1, 'gold'); c(r, 0, 17, 11.2, 2.6, 2.6, .8, 'mana')
nk = bone('neck', r, 0, 19, 9); P = (0, 19, 9)
c(nk, 0, 17, 10, 5.6, 13, 6.4, 'hide', rot=(28, 0, 0), at=P); c(nk, 0, 17, 6.4, 2.2, 14, 2.4, 'mana', rot=(28, 0, 0), at=P); c(nk, 0, 25.5, 17, 6.4, 6.4, 8.4, 'hide'); c(nk, 0, 25, 22.8, 4.6, 4.6, 4, 'hide'); c(nk, 0, 29, 19, 4.2, 3.4, 7, 'gold'); c(nk, 0, 32, 20, 1.6, 4, 1.6, 'mana'); c(nk, 0, 24.6, 23.5, 5, 1.4, 4.2, 'gold')
for s in S: c(nk, s * 2.2, 31.4, 14, 1.6, 3.4, 1.6, 'hide'); c(nk, s * 3.3, 27.6, 18.6, .6, 2, 2.4, 'eye')
for s, z in ((1, 8), (-1, 8), (1, -8), (-1, -8)):
    lg = bone('leg%d%d' % (s, z), r, s * 3.6, 13, z); c(lg, s * 3.6, 3, z, 3.8, 10, 4, 'hide'); c(lg, s * 3.6, 0, z, 4.4, 3.4, 4.6, 'gold'); c(lg, s * 3.6, 3.4, z, 4.6, 1.4, 4.8, 'mana')
tl = bone('tail', r, 0, 21, -10); c(tl, 0, 12, -11, 3.4, 10, 3.6, 'mana', rot=(32, 0, 0), at=(0, 21, -10)); c(tl, 0, 6, -11, 2.4, 7, 2.6, 'mana', rot=(32, 0, 0), at=(0, 21, -10))
# ---- the hawk of wind (front +z, its middle at 0); wings at joints 1..4
model('creation_hawk'); r = bone('root', -1, 0, 0, 0)
c(r, 0, -3, 0, 6.4, 6, 12, 'wind'); c(r, 0, -3.6, 1, 5, 2, 9, 'wind2'); c(r, 0, -.6, 7.6, 5.4, 5.4, 5.6, 'wind'); c(r, 0, .2, 11.4, 2.4, 2.4, 2.6, 'gold'); c(r, 0, -.8, 12.4, 1.6, 1.4, 1.2, 'gold'); c(r, 0, -1.6, -8, 6, 1.6, 6, 'wind2')
c(r, 0, 2.6, -1, 2.4, 1, 10, 'wind2')
for s in S: c(r, s * 2.8, 1.8, 8.8, .6, 1.8, 1.8, 'eye'); c(r, s * 3.4, -1.4, -12.6, 3, 1.2, 7, 'wind'); c(r, s * 2, -6, 2, 1.6, 3.4, 1.6, 'gold')
c(r, 0, -1.4, -13, 3.4, 1.2, 8, 'wind')
for s in S:
    a = bone('wing%d' % s, r, s * 3, 0, 1); c(a, s * 9, -.8, .4, 12, 1.8, 8.6, 'wind'); c(a, s * 9, -.9, -5.2, 11, 1.2, 4, 'wind2'); c(a, s * 9, -.6, 4.6, 12, 2.2, 1.6, 'wind2')
    t = bone('tip%d' % s, a, s * 15, 0, 1); c(t, s * 20.5, -.7, -1.2, 11, 1.5, 6.6, 'wind'); c(t, s * 19.5, -.5, 2.4, 9, 1.9, 1.5, 'wind2')
    for x, z, w, d in ((28, .4, 5, 2), (29, -2.6, 7, 2.2), (27.5, -5.6, 6, 2.2), (22, -6.4, 7, 3.4)): c(t, s * x, -.5, z, w, 1, d, 'wind2')
# ---- the coelacanth (front +z, its middle at 0)
model('creation_coelacanth'); r = bone('root', -1, 0, 0, 0)
c(r, 0, -7, 3, 10, 14, 16, 'sea'); c(r, 0, -8.6, 3, 8, 2, 14, 'seabelly'); c(r, 0, -6, 15, 9, 12, 8, 'sea'); c(r, 0, -3.6, 20.5, 7, 7.6, 3.4, 'sea'); c(r, 0, -7.4, 19, 7.4, 3, 7, 'seabelly'); c(r, 0, 7, 6, 1.2, 8, 7, 'seafin', rot=(-18, 0, 0)); c(r, 0, 6.6, 2, 2, 1.4, 12, 'seafin')
for s in S: c(r, s * 4.7, .4, 16.4, .8, 3.6, 3.6, 'gold'); c(r, s * 5.2, 1.2, 16.4, .5, 2, 2, 'eye'); c(r, s * 4.8, -5, 11.4, .8, 9, 1.4, 'seabelly')
mid = bone('mid', r, 0, 0, -5); c(mid, 0, -5.4, -9.5, 8, 11, 10, 'sea'); c(mid, 0, 5, -10, 1, 6.5, 5.4, 'seafin', rot=(-26, 0, 0)); c(mid, 0, -11, -10, 1, 6.5, 5.4, 'seafin', rot=(26, 0, 0))
tl = bone('tail', mid, 0, 0, -14.5); c(tl, 0, -3.4, -17.5, 5, 7, 7, 'sea'); c(tl, 0, -9, -23, 1.2, 18, 5, 'seafin'); c(tl, 0, -6.4, -26.6, 1.2, 13, 3, 'seafin'); c(tl, 0, -2.6, -30.6, 1.6, 5.4, 6, 'seafin')
for s in S:
    fn = bone('fin%d' % s, r, s * 5, -4, 9); c(fn, s * 7, -6.4, 8.6, 4, 2.6, 4, 'sea', rot=(0, 0, s * 30), at=(s * 5, -4, 9)); c(fn, s * 11, -10, 7, 4.4, 1.2, 8, 'seafin', rot=(16, 0, s * 38), at=(s * 9, -8, 8))
    c(r, s * 4, -12, -1, 1.2, 5, 4.6, 'seafin', rot=(0, 0, s * 22))
# ---- the wall that covers the blocks: four wide, three high, a little over one thick
r = one('creation_wall'); c(r, 0, 0, 0, 64, 44, 17, 'quartz'); c(r, 0, 0, 0, 68, 4, 20, 'ivory2'); c(r, 0, 44, 0, 68, 4, 21, 'ivory2'); c(r, 0, 33, 0, 65, 2.4, 18.6, 'gold')
for s in S: c(r, s * 30, 4, 0, 9, 42, 21, 'quartz'); c(r, s * 30, 46, 0, 12, 4, 24, 'gold'); c(r, s * 30, 50, 0, 6, 5, 6, 'mana')
for x in (-16, 0, 16): c(r, x, 48, 0, 10, 8, 19, 'quartz'); c(r, x, 56, 0, 11, 2, 20, 'gold')
c(r, 0, 14, 0, 16, 16, 19, 'gold'); c(r, 0, 17, 0, 10, 10, 20.6, 'mana')
# ---- the cage's bar
r = one('creation_bar'); c(r, 0, 0, 0, 8, 4, 8, 'gold'); c(r, 0, 4, 0, 4.4, 44, 4.4, 'ivory'); c(r, 0, 15, 0, 6.4, 3, 6.4, 'gold'); c(r, 0, 34, 0, 6.4, 3, 6.4, 'gold'); c(r, 0, 48, 0, 7, 3.6, 7, 'gold'); c(r, 0, 51.6, 0, 4.6, 3.4, 4.6, 'mana'); c(r, 0, 55, 0, 2.4, 3.4, 2.4, 'mana')
# ---- the padlock
r = one('creation_lock'); c(r, 0, -6, 0, 13, 11, 6, 'gold'); c(r, 0, -5, 0, 14, 2, 7, 'ivory2')
for s in S: c(r, s * 4.2, 5, 0, 2.8, 7, 2.8, 'steel')
c(r, 0, 11, 0, 11.2, 2.8, 2.8, 'steel'); c(r, 0, -2, 0, 3.6, 3.6, 6.8, 'mana'); c(r, 0, -4.4, 0, 1.8, 2.8, 6.8, 'wrap')
# ---- the workshop
r = one('creation_anvil'); c(r, 0, 0, 0, 14, 4, 12, 'dark'); c(r, 0, 4, 0, 8, 5, 8, 'dark'); c(r, 0, 9, 0, 17, 6, 10, 'dark'); c(r, 11, 11, 0, 5, 4, 7, 'dark'); c(r, 15, 12.4, 0, 3, 2.6, 4, 'dark'); c(r, -10.5, 10, 0, 4, 5, 8, 'dark'); c(r, 0, 15, 0, 17, 1, 10, 'steel'); c(r, 0, 4, 0, 9, 1.4, 9, 'gold')
r = one('creation_bench'); c(r, 0, 0, 0, 16, 16, 16, 'bench')
r = one('creation_furnace'); c(r, 0, 0, 0, 16, 16, 16, 'furnace'); c(r, 0, 16, 0, 8, 7, 8, 'cobble')
r = one('creation_mallet'); c(r, 0, 0, 0, 2.4, 15, 2.4, 'wood'); c(r, 0, 13, 0, 12, 7, 7, 'ivory'); c(r, 0, -1, 0, 3.4, 2, 3.4, 'gold')
for s in S: c(r, s * 6.6, 12.4, 0, 1.8, 8.2, 8.2, 'gold')
# ---- the colossus (front +z, feet on 0): arms at joints armR/foreR/armL/foreL
model('creation_colossus'); r = bone('root', -1, 0, 0, 0)
for s in S: c(r, s * 17, 0, 2, 18, 9, 22, 'stone2'); c(r, s * 17, 9, 0, 12, 13, 13, 'stone'); c(r, s * 17, 21, 0, 16, 7, 17, 'gold'); c(r, s * 17, 27, 0, 14, 14, 15, 'stone'); c(r, s * 17, 7, 11, 6, 3, 4, 'mana')
c(r, 0, 38, 0, 40, 10, 17, 'stone2'); c(r, 0, 45, 0, 43, 4, 20, 'gold'); c(r, 0, 32, 8.4, 12, 14, 2, 'cloth')
to = bone('torso', r, 0, 48, 0)
c(to, 0, 49, 0, 32, 9, 17, 'stone'); c(to, 0, 57, 0, 48, 20, 24, 'ivory'); c(to, 0, 77, 0, 40, 5, 20, 'gold'); c(to, 0, 61, 11.6, 15, 14, 2.4, 'gold'); c(to, 0, 63, 12.6, 10, 10, 2.4, 'mana')
for s in S: c(to, s * 15, 60, 12, 12, 3, 1.4, 'gold'); c(to, s * 15, 66, 12, 12, 3, 1.4, 'gold')
c(to, 0, 82, 1, 17, 14, 16, 'stone'); c(to, 0, 87, 9.4, 13, 3.6, 1.4, 'mana'); c(to, 0, 93, 9.4, 19, 3, 2, 'gold'); c(to, 0, 96, 1, 19, 4, 18, 'gold'); c(to, 0, 100, 1, 4, 8, 14, 'mana')
for s, n in ((1, 'R'), (-1, 'L')):
    a = bone('arm' + n, to, s * 30, 72, 0); c(a, s * 33, 68, 0, 22, 13, 22, 'ivory'); c(a, s * 33, 66, 0, 23, 3, 23, 'gold'); c(a, s * 40, 81, 0, 6, 8, 6, 'mana'); c(a, s * 33, 48, 0, 12, 19, 13, 'stone2')
    e = bone('fore' + n, a, s * 33, 49, 0); c(e, s * 34, 30, 0, 15, 20, 15, 'stone'); c(e, s * 34, 26, 0, 19, 5, 19, 'gold'); c(e, s * 34, 8, 1, 20, 18, 20, 'ivory2'); c(e, s * 34, 12, 11.4, 14, 6, 2, 'mana')
# ---- an easel with its painting (face +z)
r = one('creation_canvas'); c(r, 0, 10, 0, 22, 20, 1.4, 'picture')
for s in S: c(r, s * 12, 0, .4, 2.4, 32, 2, 'wood'); c(r, 0, 10 + (21 if s > 0 else -1.6), .8, 26, 2.4, 2.4, 'gold')
c(r, 0, 0, -7, 2.4, 28, 2, 'wood', rot=(18, 0, 0))
# ---- the painted beast (front +z, paws on 0)
model('creation_wolf'); r = bone('root', -1, 0, 0, 0)
c(r, 0, 8, -3, 7, 7, 12, 'pbody'); c(r, 0, 7, 4.5, 9.4, 10, 7, 'pmane')
hd = bone('head', r, 0, 14, 7); c(hd, 0, 11, 10.4, 8, 8, 6, 'pmane'); c(hd, 0, 11, 15, 4, 4, 4.6, 'pbody'); c(hd, 0, 14, 17.4, 2, 1.6, .8, 'dark')
for s in S: c(hd, s * 2.8, 19, 9.6, 2.4, 3.4, 1.6, 'pmane'); c(hd, s * 2.2, 15.6, 13.6, 1.8, 1.4, .6, 'eye')
for s, z in ((1, 5), (-1, 5), (1, -7), (-1, -7)):
    lg = bone('leg%d%d' % (s, z), r, s * 2.6, 9, z); c(lg, s * 2.6, 0, z, 2.8, 9.4, 3, 'pbody')
tl = bone('tail', r, 0, 14, -9); c(tl, 0, 12.6, -13.5, 2.8, 2.8, 9, 'pmane', rot=(30, 0, 0), at=(0, 14, -9))
# ---- the crystal armour: the body piece (middle at the hips), one shoulder, one greave
r = one('creation_cuirass'); c(r, 0, 0, 0, 10, 12.6, 6, 'crystal'); c(r, 0, 3, 3.2, 6, 7, 1.2, 'crystal2'); c(r, 0, -1, 0, 10.6, 2, 6.6, 'gold'); c(r, 0, 5, -3.2, 3, 8, 1.4, 'crystal2')
r = one('creation_pauldron'); c(r, 0, 0, 0, 6, 4.6, 7.4, 'crystal'); c(r, .6, 4, 0, 3, 3.6, 4, 'crystal2'); c(r, .8, 7, 0, 1.4, 3, 2, 'crystal2'); c(r, 0, -1, 0, 6.6, 1.4, 8, 'gold')
r = one('creation_greave'); c(r, 0, 0, 0, 5, 9, 5.6, 'crystal'); c(r, 0, 6, 2.8, 3, 4, 1.4, 'crystal2'); c(r, 0, 0, 0, 5.6, 1.6, 6.2, 'gold')

finish(sys.argv[1], 'magic_kit_draft', 512)

import numpy as np
sys.path.insert(0, __import__('os').path.dirname(__import__('os').path.abspath(__file__))); from sheet import Sheet, metal
def silk(u, e, R):
    q = e + .10 * np.sin(u * 5 + 1) + .04 * np.sin(u * 11); o = np.zeros(e.shape + (3,)); o[:] = R[2]
    for lo, k in ((-.6, 3), (.05, 4), (.62, 5)): o[q > lo] = R[k]
    o[np.abs(q + .2) < .07] = R[1]; o[np.abs(q - .42) < .05] = R[5]; o[np.abs(u) > .88] = R[1]; return o
s = Sheet(sys.argv[1] + '/magic_kit_draft.png')
s.env(0, silk, '4E6A86 7E9AB4 B4C8DA D8E6F0 F0F8FC FFFFFF'); s.env(1, metal, '0E3A3C 17665E 2AB498 6CE0C0 C8FFF0 FFFFFF'); s.env(2, metal, '3A2206 7A4A0C C08618 F0BE3C FFE68A FFFFF0'); s.env(3, silk, '12322E 1C5A52 2AB498 6CE0C0 B8FCE0 FFFFFF')
own = np.full((32, 32, 4), 255.); H = lambda h: np.array([int(h[i:i+2], 16) for i in (0, 2, 4)], float); own[..., :3] = H('17A09A'); own[2:30, 2:30, :3] = H('9CF0D0'); own[4:28, 4:28, :3] = H('F0ECE4'); own[4:8, 4:28, :3] = H('FFFFFF')
s.tiles(own); s.smear('17665E 2AB498 9CF0D0 E8FFF8 FFFFFF'); s.save()
