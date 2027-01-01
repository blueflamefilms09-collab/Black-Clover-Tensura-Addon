"""BASE NPC skins for the 7 gacha characters (no armour; armour comes later from the owner's armour prompt). Plain 64x64 Minecraft player skins painted with the guide's kit (skin_kit.py: ramps, material maps, shading rules),
plus a few 3D body parts that are NOT armour (wolf ears/tails, snout, long hair, the hollow-star disc) written as 'x_' kit bones. Underclothes per the owner rules: women = t-shirt + leggings (never shirtless), fit men = boxers + defined six-pack,
golem = stone body. Own characters, own pixels. Run from this folder: python make_gacha_bases.py  (writes docs/owner/art/npc_skins/<id>/...)"""
import math, os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
from skin_kit import *; from heads import paint_head; from skin_render import skin_quads, geo_quads, turnaround
OUT = os.path.abspath(os.path.join(D, '..', '..', 'docs', 'owner', 'art', 'npc_skins'))

def body_rows(front, side='s', back=None, n=12):
    return ['%s|%s|%s|%s' % (side[min(i, len(side) - 1)] * 4 if False else (side if isinstance(side, str) and len(side) == 1 else side)[0] * 4, f, (side)[0] * 4, (back or f)) for i, f in enumerate(front)]
def R(side, front, back): return '%s|%s|%s|%s' % (side * 4, front, side * 4, back)
def uni(rowsmat):                      # one material per row, all faces
    return [R(m, m * 8, m * 8) for m in rowsmat]

def female_base(name, skin, hair, eyes, tee, leg, accent, print_col, slim=True, head='charlotte', lash='#4a2a20', hairmat=None, tee_trim=None):
    """t-shirt + leggings, barefoot (never shirtless)."""
    s = Skin({'s': skin, 'h': ramp(hair, .95), 't': ramp(tee, .9), 'l': ramp(leg, 1.05), 'a': ramp(accent), 'p': ramp(print_col)}, slim=slim)
    paint_head(s, head, eyes[0], eyes[1], lash, shadow='#b1afc4')
    tm = ['t'] * 10 + ['l', 'l']
    rows = []
    for i, m in enumerate(tm):
        front = m * 8
        if i == 0: front = 'tssttsst'[:8] if False else 'tt' + 'ss' + 'ss' + 'tt'       # round neckline
        if i == 1: front = 't' * 3 + 'ss' + 't' * 3
        if 3 <= i <= 6 and m == 't':
            front = 't' * 3 + 'pp' + 't' * 3 if i in (4, 5) else front              # chest print
        rows.append(R(m, front, m * 8))
    s.strip('body', rows, seed=3); s.cap('body', 'top', ['tttttttt'] * 4); s.cap('body', 'bottom', ['llllllll'] * 4)
    aw = 3 if slim else 4
    arm = [R('t', 't' * aw, 't' * aw)[:0] for _ in range(0)]
    a_rows = []
    for i in range(12):
        m = 't' if i < 5 else 's'
        a_rows.append('|'.join([m * 4, m * aw, m * 4, m * aw]))
    s.strip('arm_r', a_rows, seed=5, folds=.12); s.cap('arm_r', 'top', ['t' * aw] * 4); s.cap('arm_r', 'bottom', ['s' * aw] * 4)
    l_rows = ['|'.join(['l' * 4] * 4) if i < 10 else '|'.join(['s' * 4] * 4) for i in range(12)]
    s.strip('leg_r', l_rows, seed=6, folds=.2); s.cap('leg_r', 'top', ['llll'] * 4); s.cap('leg_r', 'bottom', ['ssss'] * 4)
    # overlay: tee hem + sleeve hem (a lighter edge) and one leg cuff accent; asymmetry: an accent anklet on the left leg only
    s.strip('body', ['....|........|....|........'] * 9 + ['tttt|tttttttt|tttt|tttttttt', 'aaaa|aaaaaaaa|aaaa|aaaaaaaa', '....|........|....|........'], over=True, seed=2, lift=1)
    s.strip('arm_r', ['|'.join(['.' * 4, '.' * aw, '.' * 4, '.' * aw])] * 4 + ['|'.join(['t' * 4, 't' * aw, 't' * 4, 't' * aw])] + ['|'.join(['.' * 4, '.' * aw, '.' * 4, '.' * aw])] * 7, over=True, seed=7, lift=1)
    for x in range(4):
        for f in ('front', 'back', 'right', 'left'): s.px('leg_l', f, x, 9, ('a', 3), over=True)
    for y in range(0, 10): s.px('leg_r', 'right', 0, y, ('a', 2), over=True); s.px('leg_l', 'left', 0, y, ('a', 2), over=True)         # side seam stripe on the leggings
    for x in (2, 3, 4, 5): s.px('body', 'front', x, 0, ('a', 3), over=True)                                                       # collar trim
    for y in (4,):
        for f in ('front', 'right', 'left', 'back'):
            for x in range(3 if slim else 4): s.px('arm_r', f, x, y, ('a', 3), over=True)                                              # sleeve hem trim
    return s

def male_fit(name, skin, hair, eyes, box, trim, head='asta', lash='#3a3a48', slim=False, hairmat='h'):
    """boxers + defined six-pack (owner rule); bare feet."""
    s = Skin({'s': skin, 'h': ramp(hair, .95), 'b': ramp(box, 1.0), 'a': ramp(trim)}, slim=slim)
    paint_head(s, head, eyes[0], eyes[1], lash, shadow='#b4b6c6')
    rows = [R('s', 's' * 8, 's' * 8) for _ in range(10)] + [R('b', 'b' * 8, 'b' * 8), R('a', 'a' * 8, 'a' * 8)]
    s.strip('body', rows, seed=3, folds=.1); s.cap('body', 'top', ['ssssssss'] * 4); s.cap('body', 'bottom', ['bbbbbbbb'] * 4)
    # six-pack, SOFT (owner: the ladder looked like a rib cage): two rounded pecs (one step lighter) with a short shadow under each, then three rows of lit ab blocks (2 x 3), separated by the plain skin between them, no dark bars and no centre line
    for y in (0, 1, 2):
        for x in (0, 1, 2, 5, 6, 7): s.px('body', 'front', x, y, ('s', 3))                       # pecs
    for x in (1, 2, 5, 6): s.px('body', 'front', x, 3, ('s', 1))                                 # pec shadow
    for y in (4, 6, 8):
        for x in (1, 2, 5, 6): s.px('body', 'front', x, y, ('s', 3))                             # ab blocks
    aw = 3 if slim else 4
    s.strip('arm_r', ['|'.join(['s' * 4, 's' * aw, 's' * 4, 's' * aw])] * 12, seed=5, folds=.1); s.cap('arm_r', 'top', ['s' * aw] * 4); s.cap('arm_r', 'bottom', ['s' * aw] * 4)
    s.strip('leg_r', ['|'.join(['b' * 4] * 4) if i < 5 else '|'.join(['s' * 4] * 4) for i in range(12)], seed=6, folds=.1); s.cap('leg_r', 'top', ['bbbb'] * 4); s.cap('leg_r', 'bottom', ['ssss'] * 4)
    s.strip('body', ['....|........|....|........'] * 10 + ['bbbb|bbbbbbbb|bbbb|bbbbbbbb', 'aaaa|aaaaaaaa|aaaa|aaaaaaaa'], over=True, seed=2, lift=1)   # waistband
    s.strip('leg_r', ['|'.join(['b' * 4] * 4) if i < 5 else '|'.join(['.' * 4] * 4) for i in range(12)], over=True, seed=2, lift=1)
    return s

def golem_base(skin_mid, glow):
    """Last Bulwark: a stone-bodied guardian in a plain wide player model: cracked stone, glowing seams, moss on one shoulder, no clothing."""
    st = ramp(skin_mid, .9); s = Skin({'s': st, 'h': ramp('#4d5560', 1.0), 'g': ramp(glow, 1.2), 'm': ramp('#5f7a45'), 'd': ramp('#2f343c')})
    paint_head(s, 'folgen', '#12303a', glow, '#2a2f38', shadow='#8d97a3')
    rows = ['|'.join(['s' * 4, 's' * 8, 's' * 4, 's' * 8])] * 12; rows[10] = R('d', 'd' * 8, 'd' * 8); rows[11] = R('d', 'd' * 8, 'd' * 8)
    s.strip('body', rows, seed=3, folds=.45); s.cap('body', 'top', ['s' * 8] * 4); s.cap('body', 'bottom', ['d' * 8] * 4)
    s.strip('arm_r', ['|'.join(['s' * 4] * 4)] * 12, seed=5, folds=.5); s.cap('arm_r', 'top', ['m' * 4] * 4); s.cap('arm_r', 'bottom', ['s' * 4] * 4)
    s.strip('leg_r', ['|'.join(['s' * 4] * 4) if i < 9 else '|'.join(['d' * 4] * 4) for i in range(12)], seed=6, folds=.5); s.cap('leg_r', 'top', ['d' * 4] * 4); s.cap('leg_r', 'bottom', ['d' * 4] * 4)
    s.strip('body', ['hhhh|hhhhhhhh|hhhh|hhhhhhhh'] + ['....|........|....|........'] * 9 + ['dddd|dddddddd|dddd|dddddddd', 'dddd|dddddddd|dddd|dddddddd'], over=True, seed=2, lift=1)           # stone rim at the shoulders + dark waist band (overlay)
    s.strip('arm_r', ['hhhh|hhhh|hhhh|hhhh'] + ['....|....|....|....'] * 11, over=True, seed=3, lift=1)
    s.strip('leg_r', ['....|....|....|....'] * 9 + ['dddd|dddd|dddd|dddd'] * 3, over=True, seed=4, lift=1)
    for (part, face, pts) in (('body', 'front', ((3, 2), (4, 2), (3, 3), (4, 3), (3, 4), (4, 5), (3, 6), (4, 7))), ('body', 'front', ((1, 5), (2, 6), (6, 4), (5, 7))), ('arm_r', 'front', ((1, 3), (2, 4), (1, 7))), ('leg_r', 'front', ((2, 2), (2, 3), (1, 6)))):
        for x, y in pts:
            for p in ((part,) if part != 'arm_r' and part != 'leg_r' else (part, part[:-1] + 'l')): s.px(p, face, x if p == part else 3 - x, y, ('g', 3))   # glowing seams
    for x, y in ((0, 0), (1, 0), (0, 1), (2, 1)): s.px('arm_r', 'front', x, y, ('m', 2)); s.px('arm_r', 'top', x, y, ('m', 2))   # moss on the shoulder (right arm only = asymmetry)
    return s

def wolf_ears(a, inner='i', seed=0):
    """small wolf ears, spread apart on the top corners of the head, upright, not tilted: a 3x3x2 base with a pale inner pixel and a 2x2x1 tip."""
    for sx in (1, -1):
        x = 1.6 if sx > 0 else -4.6
        a.box('armorHead', [x, 32, -0.5], [3, 3, 2], {'front': ['hhh', 'hih', 'hhh'], 'back': ['hhh'] * 3, 'left': ['hh'] * 3, 'right': ['hh'] * 3, 'top': ['hhh'] * 2, 'bottom': ['hhh'] * 2}, 0, seed=seed + sx, mirror=False)
        a.box('armorHead', [x + .5, 35, -0.2], [2, 2, 1], 'h', 0, seed=seed + 5 + sx, mirror=False, lift=1)
def wolf_tail(a, seed=30, fluff=True):
    """bushy tail: seven overlapping segments that swell then taper and curl up behind, pale tip, side fur tufts."""
    for k, (w, y, z, ang) in enumerate(((4, 10, 2, 0), (5, 10.0, 4, 12), (6, 10.8, 6.2, 22), (7, 12.0, 8.2, 32), (6, 13.6, 10.0, 42), (5, 15.4, 11.4, 52), (4, 17.4, 12.4, 62))):
        a.box('armorBody', [-w / 2, y, z], [w, w, 3], 'w' if k == 6 else 'h', 0, [ang, 0, 0], [0, y + w / 2, z + 1.5], seed=seed + k, mirror=False, lift=1 if k % 2 else 0)
    if fluff:
        for k, (x, y, z) in enumerate(((-2, 11, 5), (2, 12.5, 8), (-2, 13.8, 10.8), (2, 15.2, 13.2))): a.box('armorBody', [x - 1, y + 1, z], [2, 3, 2], 'w', 0, seed=seed + 10 + k, mirror=False, lift=2)
def extras(kind, s):
    """non-armour 3D body parts as x_ kit bones (ears, tails, snout, long hair, disc). Returns the Armour (kit=True) or None."""
    a = Armour({'h': s.mats['h'], 'a': s.mats.get('a', s.mats['h']), 'r': ramp('#d87a98'), 'i': ramp('#e89aa8'), 'm': ramp('#6f86a6'), 'k': ramp('#2a2f3a'), 'w': ramp('#eef4fb'), 'g': ramp('#e8b84c'), 'v': ramp('#6a4fc0')}, 128)
    if kind == 'wolf':
        wolf_ears(a, seed=3)
        for k, (w, y, z, ang) in enumerate(((4, 10, 2, 0), (5, 10.0, 4, 12), (6, 10.8, 6.2, 22), (7, 12.0, 8.2, 32), (6, 13.6, 10.0, 42), (5, 15.4, 11.4, 52), (4, 17.4, 12.4, 62))):    # bushy tail: segments overlap and curl upward (rotated about x)
            a.box('armorBody', [-w / 2, y, z], [w, w, 3], 'w' if k == 6 else 'h', 0, [ang, 0, 0], [0, y + w / 2, z + 1.5], seed=30 + k, mirror=False, lift=1 if k % 2 else 0)
        for k, (x, y, z) in enumerate(((-2, 11, 5), (2, 12.5, 8), (-2, 13.8, 10.8), (2, 15.2, 13.2))):                       # fur tufts on the sides of the tail
            a.box('armorBody', [x - 1, y + 1, z], [2, 3, 2], 'w', 0, seed=40 + k, mirror=False, lift=2)
        a.box('armorHead', [-1, 24, 3.9], [2, 7, 2], 'h', 0, seed=50, mirror=False, lift=1)             # braid: head part, then three tapering segments hugging the back (body back is z=2)
        a.box('armorBody', [-1, 17, 2.3], [2, 7, 2], 'h', 0, seed=51, mirror=False)
        a.box('armorBody', [-1, 11, 2.3], [2, 6, 2], 'h', 0, seed=52, mirror=False, lift=-1)
        a.box('armorBody', [-0.5, 8, 2.3], [1, 3, 2], 'i', 0, seed=53, mirror=False, lift=2)          # ice-blue bead at the end
        return a
    if kind == 'swept':                  # Crimson Sovereign: a short swept-back crown: five low wedges leaning back a little, nape tufts
        for k, (x, h) in enumerate(((-4, 2), (-2, 3), (0, 3), (2, 3), (4, 2))):
            xx = x - 1.5
            a.box('armorHead', [xx, 31.6, -1.0], [3, h, 4], 'h', 0, [14, 0, 0], [xx + 1.5, 31.6, 1.0], seed=60 + k, mirror=False, lift=1 + (k % 2))
        for k, xx in enumerate((-3.5, 0.5)): a.box('armorHead', [xx, 26, 4.0], [3, 5, 1], 'h', 0, seed=70 + k, mirror=False, lift=1)
        return a
    if kind == 'bun1':                      # Ember: one high top-knot bun, gold hair tie, short strands at the nape
        a.box('armorHead', [-2.5, 32, 0.5], [5, 4, 4], 'h', 0, seed=2, mirror=False, lift=1)
        a.box('armorHead', [-1.5, 36, 1.0], [3, 1, 3], 'h', 0, seed=3, mirror=False, lift=2)
        a.box('armorHead', [-3, 32.0, 0.2], [6, 1, 5], 'g', 0, seed=4, mirror=False, lift=3)
        a.box('armorHead', [-4, 24.2, 3.9], [8, 7, 1], 'h', 0, seed=5, mirror=False)
        return a
    if kind == 'bun2':                      # Veil Empress: two side buns with a rose hair-band and a pearl each
        for sx in (1, -1):
            x = 3.2 if sx > 0 else -7.2
            a.box('armorHead', [x, 29.0, -1.0], [4, 4, 4], 'h', 0, seed=2 + sx, mirror=False, lift=1)
            a.box('armorHead', [x + (.5 if sx > 0 else 1.5), 33.0, -.5], [2, 1, 3], 'h', 0, seed=4, mirror=False, lift=2)
            a.box('armorHead', [x + (1.5 if sx > 0 else 1.5), 29.8, -2.1], [1, 1, 1], 'w', 0, seed=6, mirror=False, lift=4)
        a.box('armorHead', [-4, 24.2, 3.9], [8, 7, 1], 'h', 0, seed=5, mirror=False)
        return a
    if kind == 'snout':
        a.box('armorHead', [-2, 25, -7], [4, 2, 3], 'h', 0, seed=3, mirror=False, lift=1); a.box('armorHead', [-1, 25, -8], [2, 1, 1], 'k', 0, seed=4, mirror=False)
        a.box('armorHead', [-5, 21, -3], [10, 3, 7], 'h', 0, seed=21, mirror=False, lift=1)                          # fur ruff round the neck (body part)
        a.box('armorBody', [-4.5, 21, -2.8], [9, 2, 1], 'h', 0, seed=22, mirror=False, lift=2)
        wolf_ears(a, seed=3); wolf_tail(a, 60); return a
    if kind == 'disc':
        for k, r in enumerate((14, 12, 10)):
            a.box('armorBody', [-r / 2, 12 + (14 - r) // 2 + 3, 4.2 + k * 1.2], [r, r, 1], 'v' if k != 1 else 'g', 0, seed=20 + k, mirror=False, lift=k)
        a.box('armorBody', [-1, 21, 6.4], [2, 2, 1], 'w', 0, seed=30, mirror=False)
        return a
    return None
def extras_add_wolf(a, s):
    wolf_ears(a, seed=3)
    for k, (w, h, d, y, z) in enumerate(((4, 4, 4, 10, 2), (5, 5, 5, 9, 5), (5, 5, 5, 11.5, 8), (4, 4, 4, 14, 11))): a.box('armorBody', [-w / 2, y, z], [w, h, d], 'h', 0, seed=10 + k, mirror=False, lift=k % 2)
    return a

def px2(s, part, face, pts, col, over=False, both=False):
    for x, y in pts:
        s.px(part, face, x, y, col, over)
        if both and part.endswith('_r'): s.px(part[:-1] + 'l', {'left': 'right', 'right': 'left'}.get(face, face), (3 if s.slim and part.startswith('arm') else 3) - x, y, col, over)
def decor(cid, s):
    """identity details: one asymmetry each, markings, jewellery, face marks. Pixel placed on the skin / overlay."""
    if cid == 'ember_archmage':
        s.mats['g'] = ramp('#e8b84c'); s.mats['f'] = ramp('#ff7a1c')
        px2(s, 'head', 'left', [(3, 5), (3, 6)], ('g', 3), True); px2(s, 'head', 'front', [(3, 1)], ('g', 4), True)              # gold earring + hair clip
        px2(s, 'arm_r', 'front', [(1, 7), (2, 8), (1, 9), (2, 10)], ('f', 3), False, False)                                       # ember-glyph brand on the right forearm only
        px2(s, 'body', 'front', [(2, 6), (5, 6)], ('f', 4)); px2(s, 'head', 'front', [(1, 5), (6, 5)], ('f', 3))
    if cid == 'winterfang':
        s.mats['i'] = ramp('#7fd8ff'); s.mats['w'] = ramp('#eef4fb')
        px2(s, 'arm_r', 'front', [(1, 2), (2, 3), (1, 4), (2, 5), (1, 6)], ('i', 3)); px2(s, 'arm_r', 'right', [(1, 3), (2, 4)], ('i', 3))      # frost-line markings on the right arm
        px2(s, 'body', 'front', [(0, 1), (7, 1), (0, 2), (7, 2)], ('w', 4), True)                                                    # fur ruff tufts at the shoulders (overlay)
        px2(s, 'head', 'front', [(2, 5), (5, 5)], ('i', 2)); px2(s, 'leg_r', 'front', [(1, 7), (2, 9), (1, 10)], ('i', 2))
    if cid == 'hollow_star':
        s.mats['y'] = ramp('#e8d890')
        px2(s, 'head', 'front', [(3, 1), (4, 2)], ('y', 4), True); px2(s, 'body', 'front', [(1, 4), (6, 6), (3, 8)], ('y', 4))     # tiny star dots on the tee
        px2(s, 'leg_r', 'front', [(1, 2), (2, 6), (1, 8)], ('y', 3)); px2(s, 'arm_r', 'front', [(1, 9)], ('y', 3))
    if cid == 'crimson_sovereign':
        s.mats['c'] = ramp('#c4203a')
        px2(s, 'head', 'front', [(1, 1), (2, 2), (2, 3)], ('c', 3), True)                                                            # crimson hair streak
        px2(s, 'head', 'front', [(6, 3), (6, 4), (5, 5)], ('c', 1))                                                                  # scar across the right cheek (as in the first version)
        px2(s, 'arm_r', 'front', [(1, y) for y in range(1, 9)] + [(2, 3), (2, 6)], ('c', 2)); px2(s, 'arm_r', 'right', [(1, 3), (1, 4), (1, 5)], ('c', 2))   # crimson sigil lines on the right arm
        px2(s, 'head', 'right', [(3, 5)], ('c', 4), True)                                                                            # earring
    if cid == 'veil_empress':
        s.mats['r'] = ramp('#d87a98'); s.mats['w'] = ramp('#f6f0fa')
        px2(s, 'head', 'front', [(0, 1), (7, 2), (3, 0)], ('w', 4), True); px2(s, 'head', 'left', [(2, 2), (5, 4)], ('w', 4), True)   # pearls in the hair
        px2(s, 'head', 'front', [(3, 6), (4, 6)], ('r', 2)); px2(s, 'body', 'front', [(2, 4), (5, 7)], ('r', 3))                     # rose lips, petal prints
    if cid == 'fenrir':
        s.mats['i'] = ramp('#4ad8ff'); s.mats['k'] = ramp('#2a3a58'); s.mats['g'] = ramp('#e8b84c')
        for part, y0 in (('arm_r', 7), ('leg_r', 8)):                                                                                   # darker fur on the lower arms and legs (wolf 'gloves and socks')
            for face in ('front', 'back', 'left', 'right'): px2(s, part, face, [(x, y) for x in range(4) for y in range(y0, 12)], ('k', 2), False, True)
        for face in ('front', 'back', 'left', 'right'): px2(s, 'arm_r', face, [(x, 6) for x in range(4)], ('g', 3), False, True)       # broken gold shackle bands at the wrists
        px2(s, 'arm_r', 'front', [(1, 11), (2, 11)], ('k', 1), False, True); px2(s, 'leg_r', 'front', [(1, 11), (2, 11)], ('k', 1), False, True)                                         # claws (dark fingertips)
        px2(s, 'body', 'front', [(2, 1), (2, 2), (1, 3), (5, 1), (5, 2), (6, 3)], ('i', 3))                                          # glowing frost-lightning veins
        px2(s, 'arm_r', 'front', [(1, 5), (2, 6)], ('i', 3)); px2(s, 'body', 'front', [(0, 0), (1, 0), (6, 0), (7, 0), (0, 1), (7, 1)], ('i', 2), True)
    if cid == 'last_bulwark':
        s.mats['g'] = ramp('#6fe4ff')
        px2(s, 'body', 'back', [(2, 2), (3, 3), (4, 3), (5, 4), (3, 6), (4, 7)], ('g', 3)); px2(s, 'head', 'front', [(3, 0), (4, 1)], ('g', 3), True)
CAST = [
 ('ember_archmage', lambda: female_base('ember', ramp('#c98f63'), '#d6451f', ('#8a5a10', '#f0c040'), '#efe3cf', '#a8222e', '#e8b84c', '#e8742a', slim=True, head='charlotte', lash='#5a1a10'), 'bun1', True),
 ('winterfang', lambda: male_fit('winterfang', ramp('#e8c4a8'), '#eef4fb', ('#2a6ea8', '#7fd8ff'), '#3d6aa8', '#dfeaf7', head='asta', lash='#9fb4cc'), 'wolf', False),
 ('hollow_star', lambda: female_base('hollow', ramp('#ecd2c4'), '#b9a6e8', ('#4a3a9a', '#c8b8ff'), '#2a2a5a', '#1c1c3e', '#e8d890', '#e8d890', slim=True, head='noelle', lash='#5a4a8a'), None, True),
 ('last_bulwark', lambda: golem_base('#7e8794', '#6fe4ff'), None, False),
 ('crimson_sovereign', lambda: male_fit('crimson', ramp('#e6c6b4'), '#2a1a22', ('#7a1020', '#ff4a5a'), '#1c1620', '#c4203a', head='folgen', lash='#1a1018'), None, False),
 ('veil_empress', lambda: female_base('veil', ramp('#f0d4c6'), '#1c1822', ('#6a3a58', '#e88aa8'), '#e8c8d4', '#9aa4b8', '#e8e0f0', '#d87a98', slim=True, head='shizu', lash='#2a1a28'), 'bun2', True),
 ('fenrir', lambda: male_fit('fenrir', ramp('#cfd8e6'), '#e6eef8', ('#1a5ea8', '#4ad8ff'), '#5a7aa8', '#eef4fb', head='asta', lash='#7a90b0'), 'snout', False),
]
if __name__ == '__main__':
    only = sys.argv[1:]
    for cid, mk, ex, slim in CAST:
        if only and cid not in only: continue
        d = os.path.join(OUT, cid); os.makedirs(d, exist_ok=True)
        s = mk(); decor(cid, s); s.save(os.path.join(d, 'skin.png'))
        q = skin_quads(s.img, slim)
        a = extras(ex, s) if ex else None
        if a: a.save(os.path.join(d, 'body_parts'), kit=True); q += geo_quads(os.path.join(d, 'body_parts.geo.json'), a.img)
        turnaround(q, 10).save(os.path.join(d, 'preview.png')); print(cid, 'ok', 'parts' if a else '')
