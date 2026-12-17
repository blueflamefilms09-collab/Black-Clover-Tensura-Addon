"""LANE ART-1: the 8 gacha characters as BASE NPCs (plain 64x64 player skins, no armour), painted with the owner's npc_skin_guide kit (skin_kit / heads, Hinata-Shizu style: few colours, 5-step ramps, face templates).
Armour is NOT part of this (a separate armour prompt file comes later). Run: python3 tools/npc_skins/make_base_npcs.py -> out dir docs/owner/art/npc_designs/<id>/ : base_skin.png + base_turnaround.png"""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
from skin_kit import *; from heads import paint_head; from skin_render import skin_quads, geo_quads, turnaround
ROOT = os.path.abspath(os.path.join(HERE, '..', '..'))
SKIN = {'pale': ["#b9806f", "#d9a78c", "#f1cbab", "#fbe0c6", "#fff0dc"], 'tan': ramp("#c48a5e", 1.25), 'dark': ramp("#7d4c34", 1.3), 'porc': ["#c8a8ac", "#e4c8c4", "#f6e0da", "#fcefea", "#fffaf6"]}

def rows(front, back=None, d=4, side=None):
    """front = list of strings (face width); back derived from front (skin letter replaced by the row's cloth letter) unless given; sides = outer letter."""
    n8 = lambda r: r[:8].ljust(8, r[-1]); front = [n8(r) for r in front]; back = [n8(r) for r in back] if back else None
    out = []
    for j, f in enumerate(front):
        if back: b = back[j]
        else:
            cl = [c for c in f if c not in 's.'] ; b = f.replace('s', cl[0] if cl else 's') if len(set(f)) > 1 else f
            b = b[::-1] if False else b
        sd = (side[j] if side else (f[0] if f[0] != '.' else f[1])) * d
        out.append(sd + '|' + f + '|' + sd + '|' + b)
    return out

def band(s, y, mat, lvl, faces=('right', 'front', 'left', 'back'), over=True):
    for f in faces:
        w = 8
        for x in range(w): s.px('head', f, x, y, (mat, lvl), over=over)

def fix4(rs): return [r if len(r) == 4 else r + r[-1] * (4 - len(r)) for r in rs]

# skin_check: an overlay that is 100% filled "makes nothing stand out"; these overlay rows are left EMPTY so the base layer shows (coats, trims, cuffs and hems stay).
BLANK_OVERLAY = {'cinder_sage': {'body': (3, 4, 6, 7), 'arm': (2, 3, 4, 5, 6, 7), 'leg': (1, 2, 3, 4, 5, 6)},
                 'void_fletcher': {'body': (3, 4, 8, 9), 'leg': (6, 7, 9, 10)},
                 'war_doll': {'body': (4, 8, 9), 'leg': (1, 2, 5, 6)}}


def blank(rs, idx, w):
    return [('.' * w if k in idx else r) for k, r in enumerate(rs)] if rs else rs


def build(i, mats, head, hair_iris, skin, slim, body, arm, leg, body_o=None, arm_o=None, leg_o=None, body_back=None, extra=None, headfn=None, hairfn=None):
    bl_ = BLANK_OVERLAY.get(i, {}); body_o = blank(body_o, bl_.get('body', ()), 8); arm_o = blank(arm_o, bl_.get('arm', ()), 4); leg_o = blank(leg_o, bl_.get('leg', ()), 4)
    s = Skin(mats, slim=slim); leg = fix4(leg); leg_o = fix4(leg_o) if leg_o else None
    if slim and arm_o: arm_o = [r[:3] for r in arm_o]
    if headfn: headfn(s)
    else: paint_head(s, head, *hair_iris)
    s.strip('body', rows(body, body_back), seed=3); s.cap('body', 'top', [body[0][3] * 8] * 4 if False else [body[0].replace('s', body[0][0])[:8]] * 4); s.cap('body', 'bottom', [body[-1][:8]] * 4)
    w = 3 if slim else 4
    s.strip('arm_r', rows(arm, d=4)[:] if False else [('%s|%s|%s|%s' % (r[0] * 4, r, r[0] * 4, r)) for r in arm], seed=5, folds=.15)
    s.cap('arm_r', 'top', [arm[0]] * 4); s.cap('arm_r', 'bottom', [arm[-1]] * 4)
    s.strip('leg_r', [('%s|%s|%s|%s' % (r[0] * 4, r, r[0] * 4, r)) for r in leg], seed=6)
    s.cap('leg_r', 'top', [leg[0]] * 4); s.cap('leg_r', 'bottom', [leg[-1]] * 4)
    def obk(rs): return [r if set(r) == {'.'} else r.replace('.', [c for c in r if c != '.'][0]) for r in rs]
    if body_o: s.strip('body', rows(body_o, obk(body_o), side=[('.' if r[0] == '.' else r[0]) for r in body_o]), over=True, seed=8)
    if arm_o: s.strip('arm_r', [('%s|%s|%s|%s' % (r[0] * 4, r, r[0] * 4, r)) for r in arm_o], over=True, seed=7, lift=1)
    if leg_o: s.strip('leg_r', [('%s|%s|%s|%s' % (r[0] * 4, r, r[0] * 4, r)) for r in leg_o], over=True, seed=2, lift=1)
    if extra: extra(s)
    d = os.path.join(ROOT, 'docs', 'owner', 'art', 'npc_designs', i); os.makedirs(d, exist_ok=True)
    s.save(os.path.join(d, 'base_skin.png')); q = skin_quads(s.img, slim)
    if hairfn:
        a = hairfn(s); a.save(os.path.join(d, 'base_hair'), kit=True); q = q + geo_quads(os.path.join(d, 'base_hair.geo.json'), a.img)
        import shutil; a.img.save(os.path.join(d, 'base_hair.png'))
    turnaround(q, 12, size=(30, 40), center=(0, 18, 0)).save(os.path.join(d, 'base_turnaround.png')); print('wrote', i)

def H(s, extra=None):
    m = {'h': s.mats['h']}
    if extra: m.update({k: s.mats[k] for k in extra})
    return Armour(m, 128)
def side(a, x, h, z0, d, w, tint, rot=None, seed=1):
    a.box('armorHead', [x, 30 - h, z0], [w, h, d], tint, .2, rot, [x + w / 2, 30, z0 + d / 2] if rot else None, seed=seed, mirror=False)
def tail(a, x, y0, h, w, rz, seed, mat='h', tip=None):
    rows = [mat * w] * (h - 2) + ([tip * w] * 2 if tip else [mat * w] * 2)
    a.box('armorHead', [x, y0 - h, 3.8], [w, h, 2], {f: rows for f in ('front', 'back', 'left', 'right')} | {'top': [mat * w] * 2}, .25, [0, 0, rz], [x + w / 2, y0, 4.8], seed=seed, mirror=False)

def hair_aurora(s):
    a = H(s, 'p'); tp = lambda w, h: [('h' * w)] * (h - 3) + ['p' * w] * 3
    for sx in (1, -1):
        x = 4.2 if sx > 0 else -7.2
        a.box('armorHead', [x, 14, -1.5], [3, 16, 3], {f: tp(3, 16) for f in ('front', 'back', 'left', 'right')} | {'top': ['hhh'] * 3}, .3, [0, 0, 5 * sx], [x + 1.5, 30, 0], seed=3 + sx, mirror=False)
        a.box('armorHead', [x - (0 if sx > 0 else -0.5), 12, 0], [2, 4, 2], {f: ['pp'] * 4 for f in ('front', 'back', 'left', 'right')}, .2, [0, 0, 9 * sx], [x + 1.5, 30, 0], seed=8, mirror=False)
    a.box('armorHead', [-4.5, 14, 4.1], [9, 16, 1], {f: tp(9 if f in ('front', 'back') else 1, 16) for f in ('front', 'back', 'left', 'right')}, .2, seed=5, mirror=False)
    return a
def hair_gale(s):
    a = H(s)
    a.box('armorHead', [-1.5, 27, 3.6], [3, 5, 3], 'h', .35, seed=2, mirror=False)
    for k, (dz, rz, rx, h, w) in enumerate(((0, 0, -35, 11, 3), (-1.2, 8, -42, 9, 2), (1.2, -8, -42, 9, 2))):
        a.box('armorHead', [-w / 2 + dz, 18, 5.4], [w, h, 2], 'h', .25, [rx, 0, rz], [dz, 28, 5.2], seed=4 + k, mirror=False)
    for sx in (1, -1): a.box('armorHead', [4.3 if sx > 0 else -5.3, 21, -3.4], [1, 9, 2], 'h', .15, [0, 0, 3 * sx], [4.8 * sx, 30, -3], seed=9, mirror=False)
    return a
def hair_void(s):
    a = H(s, ['s'])
    for sx in (1, -1):                                          # elf ears: three stacked boxes that step up, back and out into a point (skin colour, plain 1 px pieces)
        x0 = 4.4 if sx > 0 else -5.4; xo = 1 if sx > 0 else -1
        a.box('armorHead', [x0, 23.5, -1], [1, 3, 2], 's', .05, seed=11, mirror=False)
        a.box('armorHead', [x0 + xo * .6, 26.5, -.2], [1, 2, 1], 's', .05, seed=12, mirror=False)
        a.box('armorHead', [x0 + xo * 1.2, 28.5, .6], [1, 2, 1], 's', .05, seed=13, mirror=False)
    a.box('armorHead', [-4.8, 16, 4.0], [10, 15, 2], 'h', .2, [4, 0, 0], [0, 30, 4], seed=3, mirror=False)
    for sx in (1, -1): a.box('armorHead', [4.4 if sx > 0 else -5.4, 21, -3.6], [1, 8, 2], 'h', .15, seed=7, mirror=False)
    return a
def hair_doll(s):
    a = H(s)
    for sx in (1, -1): a.box('armorHead', [4.3 if sx > 0 else -5.7, 23.5, -3.8], [1, 7, 8], 'h', .2, seed=3 + sx, mirror=False)
    a.box('armorHead', [-4.7, 23.5, 4.0], [9, 7, 1], 'h', .2, seed=6, mirror=False)
    return a
def hair_cinder(s):
    a = Armour({'h': s.mats['h'], 'w': s.mats['w']}, 128)
    a.box('armorHead', [-4, 25, 4.0], [8, 6, 1], 'h', .2, [2, 0, 0], [0, 30, 4], seed=3, mirror=False)                 # short back hair, swept up and back (no long curtain)
    a.box('armorHead', [-1.5, 20, 4.2], [3, 6, 2], 'h', .15, [8, 0, 0], [0, 26, 4], seed=4, mirror=False)             # short tied tail
    a.box('armorHead', [-2, 21, -4.8], [4, 3, 2], {f: (['w' * (4 if f in ('front', 'back') else 2)] * 3) for f in ('front', 'back', 'left', 'right')} | {'top': ['wwww'] * 2}, .1, seed=5, mirror=False)   # trimmed chin beard
    a.box('armorHead', [-1, 19, -4.6], [2, 2, 2], 'w', .05, seed=6, mirror=False)
    return a
def hair_dawn(s):
    a = H(s)
    for k, (x, z) in enumerate(((-3.5, -2), (0, -3), (3.5, -2), (-2, 1), (2, 1), (0, 3.5))): a.box('armorHead', [x - 1.4, 31.6, z - 1.4], [3, 2, 3], 'h', .25, seed=2 + k, mirror=False)
    return a
def hair_clock(s):
    a = Armour({'b': s.mats['b'], 'g': s.mats['g'], 'k': s.mats['k'], 'x': s.mats['x']}, 128)
    for sx in (1, -1):
        a.box('armorBody', [3.2 * sx - 1.5, 20, 2.6], [3, 4, 3], {f: ['bbb', 'bkb'] + ['kkk'] * 2 for f in ('front', 'back', 'left', 'right')} | {'top': ['kkk'] * 3}, .1, seed=3, mirror=False)
        a.box('armorBody', [3.2 * sx - 2, 24, 2.1], [4, 2, 4], {f: ['xxxx', 'kkkk'] for f in ('front', 'back', 'left', 'right')} | {'top': ['kkkk'] * 4}, .05, seed=4, mirror=False)
    a.box('armorBody', [-4, 12, 2.2], [8, 8, 1], {f: (['gbgbgbgb', 'bgggggb' + 'g', 'ggbkbkgg', 'bggbbggb', 'bggbbggb', 'ggbkbkgg', 'bgggggbg', 'gbgbgbgb'] if f in ('front', 'back') else ['g'] * 8) for f in ('front', 'back', 'left', 'right')}, .1, seed=5, mirror=False)
    return a

def muscles(s, m='s', pecs=True):
    """Soft, readable muscle shading on the BASE skin (owner references): rounded pecs with a gentle underline, a faint centre line, 2x3 ab blocks separated by 1px soft gaps, light obliques, shaded delts/biceps, lats on the back. Contrast kept low so it reads as anatomy, not a grid."""
    P = lambda x, y, l: s.px('body', 'front', x, y, (m, l)); Bk = lambda x, y, l: s.px('body', 'back', x, y, (m, l))
    for y in range(0, 10):
        for x in range(8): P(x, y, 2)
    for x in (1, 2, 5, 6): P(x, 1, 3); P(x, 2, 3)                                                # lit pecs
    P(0, 1, 2); P(7, 1, 2); P(3, 1, 2); P(4, 1, 2)
    for x in (1, 2, 3, 4, 5, 6): P(x, 3, 1)                                                      # soft pec underline
    P(3, 2, 1); P(4, 2, 1)                                                                       # between the pecs
    for y in range(4, 10): P(3, y, 1); P(4, y, 1)                                                # faint centre line
    for (y0, y1) in ((4, 5), (7, 8)):
        for x in (1, 2, 5, 6): P(x, y0, 3); P(x, y1, 2)
    for x in (1, 2, 5, 6): P(x, 6, 1); P(x, 9, 1)                                                # soft gaps
    for y in (5, 7, 9): P(0, y, 1); P(7, y, 1)                                                   # obliques (alternating, not a wall)
    for y in range(0, 10):
        for x in range(8): Bk(x, y, 2)
    for y in range(0, 10): Bk(3, y, 1); Bk(4, y, 1)
    for y in range(1, 5):
        for x in (1, 2, 5, 6): Bk(x, y, 3)
    for y in range(6, 10): Bk(0, y, 1); Bk(7, y, 1)
    for nm in ('arm_r', 'arm_l'):
        for x in range(4): s.px(nm, 'front', x, 1, (m, 1))
        for y in (2, 3):
            for x in (1, 2): s.px(nm, 'front', x, y, (m, 3))
        for x in range(4): s.px(nm, 'front', x, 5, (m, 1))
        for y in range(1, 5): s.px(nm, 'back', 1, y, (m, 3)); s.px(nm, 'back', 2, y, (m, 3))

# --- Stonehide Brute: tan brawler, leather vest open on a bare chest, fur collar, red headband, eyepatch + scar
def stonehide():
    m = {"s": SKIN['tan'], "h": ramp("#4a3326", 1.0), "v": ramp("#7a4a2c", 1.1), "t": ramp("#6a5240", 1.0), "b": ramp("#3a281e", 1.1), "k": ramp("#2c2018", 1.1), "g": ramp("#d6a84a"), "f": ramp("#d6bd96", .9), "r": ramp("#b03a2a", 1.1), "x": ramp("#8a8a90", 1)}
    def ex(s):
        muscles(s)
        for x, y in ((1, 3), (2, 3), (1, 4), (2, 4), (3, 3), (0, 2)): s.px('head', 'front', x, y, '#1c1418' if x < 3 else '#3a2e34')       # eyepatch
        for y in range(4, 8): s.px('head', 'front', 6, y, '#d98a80')                                                                        # scar
        band(s, 2, 'r', 3)                                                                                                                  # headband
    build('stonehide', m, 'asta', ("#2c4a2a", "#7a9a52", "#2a2018", "#b49a86"), 'tan', False,
          ["ssssssss"] * 10 + ["tttttttt", "tttttttt"], ["ssss"] * 8 + ["vvvv", "vvvv", "vvvv", "ssss"], ["tttt"] * 8 + ["bbbb", "bbbb", "bbbb", "kkkk"], extra=ex,
          body_o=["ffffffff", "fv....vf", "vv....vv", ".vv..vv.", "..vv.vv.".replace("..vv.vv.", "..v..v.."), "........", "........", "........", "........", "........", "kkkkkkkk", "kkkggkkk"], arm_o=["ffff"] + ["...."] * 7 + ["vvvv", "vgvg", "vvvv", "...."], leg_o=["...."] * 6 + ["ffff", "fff.", "...."] + ["...."] * 3, hairfn=None)

# --- Cinder Sage: old mage, long white hair + beard, charcoal robe with crimson trim, ember hem, amber eyes
def cinder():
    m = {"s": SKIN['pale'], "h": ramp("#e6e6ee", .9), "c": ramp("#3a3640", 1.1), "r": ramp("#8c2a2c", 1.1), "g": ramp("#d9a93c"), "o": ramp("#e0702a", 1.1), "p": ramp("#6a5e84", 1), "w": ramp("#e8e8f0", .8), "k": ramp("#241f2a", 1.2)}
    def ex(s):
        for y, xs in ((6, range(2, 6)), (7, range(2, 6))):
            for x in xs: s.px('head', 'front', x, y, ('w', 3 if y < 7 else 2))
    build('cinder_sage', m, 'folgen', ("#a8601a", "#ffbb44", "#e6e6ee", "#9a98ac"), 'pale', False,
          ["rcssssc r".replace(' ', ''), "rccppccr", "rcppppcr", "cccppccc", "cccppccc", "ccgggggc", "cccppccc", "cccppccc", "ccgggggc", "ccpppccc", "ccpppccc", "oooooooo"],
          ["cccc"] * 9 + ["gggg", "ssss", "ssss"], ["cccc"] * 8 + ["oooo", "oooo", "oooo", "kkkk"], extra=ex, hairfn=hair_cinder, body_o=['rrrrrrrr', 'rrc..crr', 'ccg..gcc', 'ccg..gcc', 'ccg..gcc', 'kkkggkkk', 'ccg..gcc', 'ccg..gcc', 'ccg..gcc', 'cccccccc', 'ccoccocc', 'oooooooo'], arm_o=['cccc', 'cccc', 'cccc', 'cccc', 'cccc', 'cccc', 'cccc', 'cccc', 'cccc', 'cccc', 'gggg', 'oo.o'], leg_o=['cccc', 'cccc', 'cccc', 'cccc', 'cccc', 'cccc', 'cccc', 'cccc', 'cccc', 'cocc', 'oooo', 'o.oo'])

# --- Gale Lancer: jade-haired lancer, white short coat with jade lapel and gold seams, black fingerless gloves, white thigh boots
def gale():
    m = {"s": SKIN['pale'], "h": ramp("#5fae86", 1.0), "w": ramp("#e8ece8", .8), "j": ramp("#3e8c6a", 1.05), "g": ramp("#d9a93c"), "k": ramp("#2a2a32", 1.2)}
    build('gale_lancer', m, 'charlotte', ("#2a7a5a", "#7adca0", "#3a6a52", "#aab4a8"), 'pale', True,
          ["wjssssjw", "wwjjjjww", "wwwjjwww", "wwwjjwww", "wwwwwwww", "kkkkkkkk", "kkkggkkk", "wwwwwwww", "wwwwwwww", "wwwwwwww", "wwwwwwww", "gggggggg"],
          ["www"] * 9 + ["ggg", "kkk", "kkk"], ["kkk"] * 3 + ["sss", "sss"] + ["www"] * 3 + ["ggg", "www", "www", "www"], hairfn=hair_gale, body_o=['jjjjjjjj', 'wj....jw', 'wj....jw', 'wg....gw', 'ww....ww', 'kkkkkkkk', 'kgkkkkgk', 'ww....ww', 'wwwwwwww', 'gwwwwwwg', 'wwwwwwww', 'gggggggg'], arm_o=['wwww', 'wwww', '....', '....', '....', '....', '....', '....', 'gggg', 'wwww', '....', '....'], leg_o=['kkkk', 'kkkk', 'kkkk', '....', 'wwww', 'wgwg', 'wwww', 'wwww', 'gggg', 'wwww', 'wwww', 'gggg'])

# --- Aurora Maid: teal maid dress with white apron, blue-to-pink hair, violet eyes
def aurora():
    m = {"s": SKIN['pale'], "h": ramp("#8fa8ee", 1.0), "t": ramp("#2a7b78", 1.0), "w": ramp("#f0eef6", .7), "g": ramp("#d9a93c"), "p": ramp("#f09ad4", 1.0), "k": ramp("#26222c", 1.2)}
    build('aurora_maid', m, 'noelle', ("#5a3a90", "#b890f0", "#5a4a90", "#b8b0d8"), 'pale', True,
          ["ttwwwwtt", "ttwwwwtt", "tpwwwwpt", "ttwwwwtt", "ttwwwwtt", "ttwwwwtt", "ttpppptt".replace(' ', ''), "wwwwwwww", "wwwwwwww", "wwwwwwww", "ttwwwwtt", "wwwwwwww"],
          ["ttt"] * 9 + ["www", "sss", "sss"], ["ttt"] * 5 + ["www"] * 5 + ["kkk", "kkk"], body_back=["tttttttt"] * 6 + ["tppppptt".replace('ppppp', 'pppp')[:8]] + ["tttttttt"] * 5, hairfn=hair_aurora, body_o=['wwwwwwww', 'tw....wt', 'tw....wt', 'ttw..wtt', 'tt....tt', 'ttw..wtt', 'pppppppp', 'wwwwwwww', 'wwwwwwww', 'wwwwwwww', 'wgwwwwgw', 'wwwwwwww'], arm_o=['wwww', 'tttt', '....', '....', '....', '....', '....', '....', 'wwww', 'wwww', 'wwww', '....'], leg_o=['wwww', 'wwww', 'wwww', 'wwww', 'wwww', 'wwww', 'wwww', 'wgwg', 'w.ww', '....', '....', '....'])

# --- Void Fletcher: elf archer, silver hair, violet eyes, black halter with gold chain, purple skirt, black arm warmers + thigh boots
def fletcher():
    m = {"s": SKIN['pale'], "h": ramp("#d8d6ea", .85), "k": ramp("#26202e", 1.2), "v": ramp("#6a3aa8", 1.1), "g": ramp("#d9a93c"), "w": ramp("#9a90b8", 1.0)}
    build('void_fletcher', m, 'hinata', ("#5a1a9a", "#c070ff", "#7a7690", "#9a90b0"), 'pale', True,
          ["kkssssk k".replace(' ', ''), "kkgsskgk".replace('gsskg', 'gssgk')[:8], "kkkgsgkk", "kkkkgkkk", "kkkgkgkk", "kkgkkkgk", "vvvvvvvv", "vgvvvvgv", "vvvvvvvv", "vvvvvvvv", "kvvvvvvk", "kkkkkkkk"],
          ["sss"] * 2 + ["kkk"] * 8 + ["ggg", "sss"], ["sss"] * 3 + ["ggg"] + ["kkk"] * 8, hairfn=hair_void, body_o=['kkkkkkkk', 'kk....kk', 'kkg..gkk', 'kkkgkgkk', 'kkk..kkk', 'kkg..gkk', 'vvvvvvvv', 'vgvvvvgv', 'vvvvvvvv', 'vvvvvvvv', 'kvvvvvvk', 'kkkkkkkk'], arm_o=['kkkk', 'kkkk', '....', '....', '....', '....', '....', '....', 'gggg', 'kkkk', 'kkkk', '....'], leg_o=['vvvv', 'vvvv', 'vvvv', 'vvvv', 'kkkk', 'kgkg', 'kkkk', 'kkkk', 'gggg', 'kkkk', 'kkkk', 'kkkk'])

# --- War-Doll Seraph: porcelain doll, silver bob, blue eyes, white dress with gold seams, navy underskirt, gold ball joints
def doll():
    m = {"s": SKIN['porc'], "h": ramp("#e8ecf6", .8), "w": ramp("#eeeef4", .75), "n": ramp("#34388c", 1.1), "g": ramp("#e8b84a"), "x": ramp("#c4c8dc", .9)}
    build('war_doll', m, 'charlotte', ("#2a4aa8", "#7ab0f0", "#a8b0cc", "#b8bcd6"), 'porc', True,
          ["wgssssgw", "wwgwwgww", "wwwggwww", "wwwwwwww", "wwwggwww", "wwwwwwww", "gggggggg", "nnnnnnnn", "nwnnnnwn", "nnnnnnnn", "wnnnnnnw", "gggggggg"],
          ["www"] * 4 + ["ggg"] + ["www"] * 4 + ["ggg", "sss", "sss"], ["nnn"] * 5 + ["www"] * 2 + ["ggg"] + ["www"] * 3 + ["ggg"], hairfn=hair_doll, body_o=['wwwwwwww', 'wg....gw', 'wwg..gww', 'wwwggwww', 'wwwwwwww', 'wwwggwww', 'gggggggg', 'nnnnnnnn', 'nwnnnnwn', 'nnnnnnnn', 'wnnnnnnw', 'gggggggg'], arm_o=['wwww', 'wwww', 'wwww', '....', 'wwww', 'gggg', 'wwww', 'wwww', 'wwww', 'gggg', 'wwww', '....'], leg_o=['nnnn', 'nnnn', 'nnnn', 'nnnn', 'wwww', 'wwww', 'wwww', 'wwww', 'gggg', 'wwww', 'wwww', 'gggg'])

# --- Clockwork Golem: brass automaton: domed helm with amber visor, riveted plates, gear chest, red sash, steel knees
def clockwork():
    m = {"b": ramp("#a8743a", 1.05), "g": ramp("#e0b04a", 1.0), "k": ramp("#2c2420", 1.2), "o": ramp("#ffb040", 1.0), "c": ramp("#a02a34", 1.1), "x": ramp("#7c8590", 1.0), "s": ramp("#b88a52", 1.0), "h": ramp("#a8743a", 1.0)}
    def hd(s):
        fr = ["bbbbbbbb", "bgbbbbgb", "bbbbbbbb", "kkkkkkkk", "kooookoo".replace('kooookoo', 'kkkkkkkk'), "kkkkkkkk", "bgbbbbgb", "xxxxxxxx"]
        sd = ["bbbbbbbb", "bbbbbbbb", "bbbbbbbb", "bbbbbbbb", "bbbbbbbb", "bbbbbbbb", "bbbbbbbb", "xxxxxxxx"]
        s.strip('head', [sd[j] + '|' + fr[j] + '|' + sd[j] + '|' + sd[j] for j in range(8)], seed=3)
        s.cap('head', 'top', ["bbbbbbbb", "bggggggb", "bggggggb", "bbbbbbbb", "bbbbbbbb", "bbbbbbbb", "bbbbbbbb", "bbbbbbbb"]); s.cap('head', 'bottom', ["kkkkkkkk"] * 8)
        s.px('head', 'front', 2, 3, ('o', 3)); s.px('head', 'front', 5, 3, ('o', 3)); s.px('head', 'front', 2, 4, ('o', 4)); s.px('head', 'front', 5, 4, ('o', 4))
    build('clockwork', m, None, None, None, False,
          ["bbxxxxbb", "bgggggbb".replace('bgggggbb', 'bbgggbbb'), "bgoggbbb".replace('bgoggbbb', 'bggoggbb'), "bbggggbb", "bbbggbbb", "bbbbbbbb", "ccccbbbb", "kkkkkkkk", "kkgggkkk", "bbbbbbbb", "bxbbbbxb", "bbbbbbbb"],
          ["bbbb"] * 3 + ["xxxx"] + ["bbbb"] * 4 + ["kkkk", "bbbb", "gggg", "kkkk"], ["bbbb"] * 4 + ["xxxx"] * 2 + ["bbbb"] * 3 + ["kkkk", "gggg", "kkkk"], headfn=hd, hairfn=hair_clock, body_o=['cc......', 'ccc.....', '........', '........', '........', '........', '........', '........', '........', '........', '........', '........'], arm_o=['bbbb', 'bbbb', '....', '....', '....', '....', '....', '....', 'gggg', 'kkkk', 'gggg', '....'], leg_o=['bbbb', 'bbbb', 'bbbb', 'xxxx', '....', '....', '....', '....', '....', '....', '....', '....'])

# --- Dawnbreaker Knight (base): dark skin, dark curls, amber eyes, white tunic with gold trim, orange sash
def dawn():
    m = {"s": SKIN['dark'], "h": ramp("#241b19", 1.0), "w": ramp("#ecebe6", .75), "g": ramp("#e8b84a"), "o": ramp("#e07a38", 1.0), "k": ramp("#6a4430", 1.0)}
    def ex(s):
        muscles(s)
        for y in range(1, 10): s.px('arm_r', 'front', 0, y, ('s', 1)) if False else None
    build('dawnbreaker', m, 'asta', ("#8a4a14", "#f0a840", "#1c1412", "#a87866"), 'dark', False,
          ["ssssssss"] * 10 + ["wwwwwwww", "wwwwwwww"], ["ssss"] * 8 + ["gggg", "ssss", "ssss", "ssss"], ["wwww"] * 8 + ["gggg", "wwww", "kkkk", "kkkk"], extra=ex,
          body_o=["gggggggg"] + ["........"] * 9 + ["oooooooo", "owgwwgwo"], arm_o=["gggg", "gggg"] + ["...."] * 6 + ["gggg", "gwgw", "gggg", "...."], leg_o=["wwww"] * 8 + ["gggg", "wwww", "kkkk", "kkkk"], hairfn=hair_dawn)

if __name__ == '__main__':
    for f in (stonehide, cinder, gale, aurora, fletcher, doll, clockwork, dawn): f()
