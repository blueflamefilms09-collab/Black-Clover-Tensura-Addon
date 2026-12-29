"""ARMOUR for the base NPCs (original designs), built with the guide's Armour class: a Bedrock/GeckoLib geo.json + a 128x128 texture whose pixel size equals the skin's (1 texel = 1 unit), double shells, big shoulders, something hanging, 30-60 boxes, the face stays free.
Run from this folder: python3 make_gacha_armour.py <id>   (writes docs/owner/art/npc_armour/<id>/{armour.geo.json, armour.png, preview.png}).  Not wired; the owner reviews the preview first (rule 18/19)."""
import math, os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
from skin_kit import *; from skin_render import skin_quads, geo_quads, turnaround
from PIL import Image
OUT = os.path.abspath(os.path.join(D, '..', '..', 'docs', 'owner', 'art', 'npc_armour'))
R = lambda w, h, f: [''.join(f(x, y) for x in range(w)) for y in range(h)]

def ember():
    """Cinder Regalia: crimson and black plate with gold trim and ruby, flame-motif tabard, long back cape, three-plate pauldrons with a gold horn, gold-black bracers, boots with crimson cuffs, slim gold circlet."""
    a = Armour({'c': ramp('#a8222e', 1.1), 'k': ramp('#2a1a22', 1.2), 'g': ramp('#e8b84c', 1.1), 'r': ramp('#d61e32', 1.2), 'f': ramp('#ff7a1c', 1.1)}, 128)
    # chest: breastplate shell (gold border, ruby diamond emblem), raised plate, back plate, belt
    chest = R(8, 8, lambda x, y: 'g' if y in (0, 7) or x in (0, 7) else ('r' if abs(x - 3.5) + abs(y - 3) <= 1.5 else ('f' if abs(x - 3.5) + abs(y - 3) <= 2.5 else 'c')))
    back = R(8, 8, lambda x, y: 'g' if y in (0, 7) else ('k' if x in (3, 4) else 'c'))
    side = R(4, 8, lambda x, y: 'g' if y in (0, 7) else ('c' if x else 'k'))
    a.box('armorBody', [-4, 16, -2], [8, 8, 4], {'front': chest, 'back': back, 'left': side, 'right': side, 'top': ['g' * 8] * 4, 'bottom': ['k' * 8] * 4}, .55, seed=3)
    a.box('armorBody', [-3.5, 17.2, -3.3], [7, 3, 1], {'front': R(7, 3, lambda x, y: 'g' if y == 0 or x in (0, 6) else ('r' if x == 3 else 'c')), 'top': ['ggggggg'], 'left': ['g', 'g', 'c'], 'right': ['g', 'g', 'c'], 'bottom': ['ccccccc']}, .1, seed=5)
    belt = lambda w: R(w, 2, lambda x, y: 'g' if y == 1 or (w == 8 and x in (3, 4)) else 'c')
    a.box('armorBody', [-4, 13.2, -2], [8, 2, 4], {'front': belt(8), 'back': belt(8), 'left': belt(4), 'right': belt(4), 'top': ['c' * 8] * 4, 'bottom': ['c' * 8] * 4}, .5, seed=6)     # slim crimson belt with gold trim and buckle
    # tabard with flame motif + long cape
    tab = R(6, 11, lambda x, y: 'g' if y == 10 else ('g' if x in (0, 5) else ('f' if x in (2, 3) and y % 3 == 1 else ('r' if x in (2, 3) and y == 4 else 'c'))))
    a.box('armorBody', [-3, 1.5, -3.2], [6, 11, 1], {'front': tab, 'back': ['kkkkkk'] * 11, 'left': ['c'] * 11, 'right': ['c'] * 11}, .05, seed=7)
    cape = R(10, 21, lambda x, y: 'g' if y == 20 else ('k' if x in (4, 5) and y > 3 else 'c'))
    a.box('armorBody', [-5, 3, 2.9], [10, 21, 1], {'front': ['k' * 10] * 21, 'back': cape, 'left': ['c'] * 21, 'right': ['c'] * 21}, 0, [-4, 0, 0], [0, 24, 3], seed=8)
    # skirt plates (follow the legs) + hip plates hinged outward
    sk = R(4, 6, lambda x, y: 'g' if y == 5 else ('k' if x == 0 else 'c'))
    a.box('armorRightLeg', [-5.2, 6, -3], [1, 6, 6], {'right': R(6, 6, lambda x, y: 'g' if y in (0, 5) else 'c'), 'left': R(6, 6, lambda x, y: 'k'), 'front': ['g', 'c', 'c', 'c', 'c', 'k'], 'back': ['g', 'c', 'c', 'c', 'c', 'k'], 'top': ['g'] * 6}, .1, [0, 0, 16], [-4.2, 13, 0], seed=3)
    a.box('armorRightLeg', [-4.4, 4.6, -2.9], [4, 6, 1], {'front': sk, 'back': ['kkkk'] * 6, 'left': ['c'] * 6, 'right': ['c'] * 6}, .2, seed=4)
    # pauldrons: bigger, rounder, three stacked plates with a gold ridge; two small gold horns swept outward and back (smaller than before)
    for k, (y, h, w, rz) in enumerate(((21.2, 3, 6, 8), (19.6, 2, 6, 14), (18.2, 2, 5, 20))):
        a.box('armorRightArm', [-9.4 + k * .3, y, -3], [w, h, 6], {'front': R(w, h, lambda x, yy: 'g' if yy == h - 1 else ('f' if yy == 0 and x == 2 else 'c')), 'back': R(w, h, lambda x, yy: 'g' if yy == h - 1 else 'c'), 'right': R(6, h, lambda x, yy: 'g' if yy == h - 1 else 'c')} | {'top': R(w, 6, lambda x, yy: 'g' if x in (0, w - 1) or yy in (0, 5) or (x == w // 2) else 'c'), 'left': ['c' * 6] * h, 'bottom': ['k' * w] * 6}, .2 - .05 * k, [0, 0, rz], [-5, 24, 0], seed=2 + k)
    a.box('armorRightArm', [-9.2, 24.4, -1.2], [2, 3, 2], {f: R(2, 3, lambda x, y: 'f' if y == 0 else 'g') for f in ('front', 'back', 'left', 'right')} | {'top': ['ff', 'ff'], 'bottom': ['gg', 'gg']}, 0, [0, 12, 34], [-8.5, 24.2, 0], seed=9)
    a.box('armorRightArm', [-8.4, 24.2, 1.4], [1, 2, 1], {f: ['f', 'g'] for f in ('front', 'back', 'left', 'right')} | {'top': ['f'], 'bottom': ['g']}, 0, [0, 0, 30], [-8, 24, 1.8], seed=10)
    # bracers + wrist flare
    a.box('armorRightArm', [-7.9, 12, -2], [4, 5, 4], {f: R(4, 5, lambda x, y: 'g' if y in (0, 4) else ('f' if (x, y) == (1, 2) else 'c')) for f in ('front', 'back', 'right', 'left')}, .4, seed=7)
    a.box('armorRightArm', [-8.2, 9.8, -2.3], [5, 2, 5], {f: R(5, 2, lambda x, y: 'g' if y == 1 else 'c') for f in ('front', 'back', 'right', 'left')}, .1, seed=8)
    # boots with crimson cuffs and gold toe
    boot = {'front': ['cccc', 'cggc', 'kkkk', 'kkkk', 'kkkk', 'kkkk', 'gggg'], 'right': ['cccc', 'cggc', 'kkkk', 'kkkk', 'kkkk', 'kkkk', 'gggg'], 'left': ['cccc', 'cggc', 'kkkk', 'kkkk', 'kkkk', 'kkkk', 'gggg'], 'back': ['cccc', 'cggc', 'kkkk', 'kkkk', 'kkkk', 'kkkk', 'gggg'], 'bottom': ['kkkk'] * 4}
    a.box('armorRightBoot', [-4, 0, -2], [4, 7, 4], boot, .45, seed=9)
    # circlet: thin gold band + three points + ruby (the face stays free)
    a.box('armorHead', [-4, 29.4, -4], [8, 1, 8], {f: ['g' * 8] for f in ('front', 'back', 'left', 'right')} | {'top': ['g' * 8] * 8, 'bottom': ['g' * 8] * 8}, .6, seed=3)
    for k, (x, h) in enumerate(((-2.5, 2), (0, 3), (2.5, 2))): a.box('armorHead', [x - .5, 30.4, -4.6], [1, h, 1], {f: ['g'] * h for f in ('front', 'back', 'left', 'right')} | {'top': ['g'], 'bottom': ['g']}, .1, seed=10 + k, mirror=False)
    a.box('armorHead', [-.5, 29.5, -4.9], [1, 1, 1], {f: ['r'] for f in ('front', 'back', 'left', 'right', 'top', 'bottom')}, .1, seed=14, mirror=False)
    return a


def FC(w, h, d, fn):
    """faces dict for a w x h x d box from fn(face, x, y, fw, fh) -> material letter ('.' = empty)."""
    return {f: R(fw, fh, lambda x, y, f=f, fw=fw, fh=fh: fn(f, x, y, fw, fh)) for f, (fw, fh) in (('front', (w, h)), ('back', (w, h)), ('left', (d, h)), ('right', (d, h)), ('top', (w, d)), ('bottom', (w, d)))}
def PT(fill, edge=None, low=None, top=None, mark=None, front_only=False):
    """piece pattern: fill, optional edge colour on the sides/top rows, low = bottom row colour, top = colour of top/bottom faces, mark(face,x,y,fw,fh) overrides."""
    def fn(f, x, y, fw, fh):
        if mark:
            m = mark(f, x, y, fw, fh)
            if m: return m
        if f in ('top', 'bottom'): return top or edge or fill
        if low and y == fh - 1: return low
        if edge and (x in (0, fw - 1) or y == 0): return edge
        return fill
    return fn
def BX(a, bone, o, sz, fn, infl=0, rot=None, piv=None, seed=1, mirror=True): a.box(bone, o, sz, FC(sz[0], sz[1], sz[2], fn), infl, rot, piv, seed=seed, mirror=mirror)
def std(a, m, chest_mark=None, belt=('k', 'g'), arm=None):
    pass

def winterfang():
    """Frost Hunter (light hunter, not plate): leather harness straps over a bare chest, a white wolf-pelt draped over the RIGHT shoulder and down the back, one steel pauldron with ice crystals on the LEFT, studded leather bracers with fur cuffs, a plated fur-lined loin flap, fur-topped boots. Chest and abs stay visible; the tail stays free."""
    a = Armour({'l': ramp('#5a4636', 1.1), 's': ramp('#7da2d0', 1.0), 'w': ramp('#f2f7fd', .8), 'i': ramp('#6fe0ff', 1.1), 'k': ramp('#1c2a52', 1.2), 'g': ramp('#c9d6e8', 1.0), 'd': ramp('#9db0c8', 1.0)}, 128)
    strap = lambda f, x, y, fw, fh: ('l' if (f in ('front', 'back')) and (x == y or x == fw - 1 - y) else ('i' if f == 'front' and (x, y) == (3, 3) else '.'))
    BX(a, 'armorBody', [-4, 16, -2], [8, 8, 4], lambda f, x, y, fw, fh: strap(f, x, y, fw, fh) if f in ('front', 'back') else ('l' if y == 0 else '.'), .5, seed=3)                  # crossed straps only, the chest shows through
    BX(a, 'armorBody', [-4, 12.4, -2], [8, 2, 4], PT('l', 'g', 'g', 'l', lambda f, x, y, fw, fh: 'i' if f == 'front' and x in (3, 4) else None), .45, seed=4)
    BX(a, 'armorBody', [-3, 3.5, -3.3], [6, 9, 1], PT('s', 'g', 'w', None, lambda f, x, y, fw, fh: 'i' if f == 'front' and x in (2, 3) and y in (2, 5) else None), .1, seed=5)   # plated loin flap, fur hem
    BX(a, 'armorRightArm', [-9.6, 21, -3.4], [7, 4, 7], PT('w', None, 'w', 'w', lambda f, x, y, fw, fh: 'd' if (x + y * 3) % 7 == 0 else None), .25, [0, 0, 10], [-5, 24, 0], seed=6)    # wolf pelt on the right shoulder
    BX(a, 'armorBody', [-8, 8, 2.4], [5, 14, 2], PT('w', None, 'd', 'w', lambda f, x, y, fw, fh: 'd' if (x * 5 + y) % 6 == 0 else None), .1, [0, 0, -4], [-6, 22, 2.4], seed=7, mirror=False)      # pelt hanging down the back
    BX(a, 'armorLeftArm', [3.6, 21.2, -3], [6, 3, 6], PT('s', 'g', 'g', 'g'), .2, [0, 0, -8], [5, 24, 0], seed=8, mirror=False)                    # left steel pauldron only
    for k, (x, y, h, rz) in enumerate(((4.6, 24.0, 4, -16), (6.4, 24.4, 3, -26))): BX(a, 'armorLeftArm', [x, y, -.6], [1, h, 1], PT('i'), 0, [0, 0, rz], [x, y, 0], seed=9 + k, mirror=False)
    BX(a, 'armorRightArm', [-7.9, 12, -2], [4, 6, 4], PT('l', 'g', 'g', None, lambda f, x, y, fw, fh: 's' if (x + y) % 4 == 0 and y in (1, 3) else None), .4, seed=11); BX(a, 'armorRightArm', [-8.2, 17.4, -2.3], [5, 1, 5], PT('w', None, 'w'), .1, seed=12)
    BX(a, 'armorRightLeg', [-4.2, 5, -2.2], [4, 5, 4], PT('l', 'g', 'g'), .3, seed=13)
    BX(a, 'armorRightBoot', [-4, 0, -2], [4, 5, 4], PT('l', 'g', 'g'), .45, seed=15); BX(a, 'armorRightBoot', [-4.4, 4.4, -2.4], [5, 1, 5], PT('w', None, 'w'), .1, seed=16)
    return a

def hollow_star():
    """Starless Vestments (MAGE): a tall pointed wizard hat with a star band and a bent tip, a flowing open robe over an indigo undercoat, a short star-sky mantle, fitted sleeves with small flared cuffs, a gold sash, cloth boots. No plate at all."""
    a = Armour({'v': ramp('#3a2f86', 1.1), 'k': ramp('#14103a', 1.2), 'g': ramp('#e8c460', 1.1), 'p': ramp('#8a6ae0', 1.1), 'w': ramp('#fff8d8', 1.0)}, 128)
    star = lambda f, x, y, fw, fh: 'w' if (x * 7 + y * 5) % 11 == 0 else None
    BX(a, 'armorHead', [-7, 31.2, -7], [14, 1, 14], PT('v', 'g', 'g', 'v', star), 0, [4, 0, 0], [0, 31.2, 0], seed=3, mirror=False)                       # wide brim
    BX(a, 'armorHead', [-4.5, 32.2, -4.5], [9, 3, 9], PT('v', None, 'g', 'v', star), 0, seed=4, mirror=False)                                           # hat base with gold band
    BX(a, 'armorHead', [-3.5, 35.2, -3.5], [7, 3, 7], PT('v', None, None, 'v', star), 0, [-6, 0, 0], [0, 35.2, 0], seed=5, mirror=False)
    BX(a, 'armorHead', [-2.5, 38.2, -2.5], [5, 3, 5], PT('v', None, None, 'v', star), 0, [-14, 0, 0], [0, 38.2, 0], seed=6, mirror=False)
    BX(a, 'armorHead', [-1.5, 41.0, -1.5], [3, 3, 3], PT('p', None, None, 'w'), 0, [-26, 0, 0], [0, 41, 0], seed=7, mirror=False)                       # bent tip
    robe = lambda f, x, y, fw, fh: ('g' if f == 'front' and x in (3, 4) and y % 3 == 0 else ('k' if f == 'front' and x in (3, 4) else ('g' if y == fh - 1 else None)))
    BX(a, 'armorBody', [-4, 12, -2], [8, 12, 4], PT('v', 'g', 'g', 'v', robe), .55, seed=8)                                                             # robe body with a dark gold-clasped front opening
    BX(a, 'armorBody', [-4.5, 0.5, -3.5], [4, 12, 1], PT('v', 'g', 'g', None, lambda f, x, y, fw, fh: 'p' if f == 'back' else None), .05, [0, 0, 5], [-2.5, 12.5, 0], seed=9, mirror=False)  # open robe flap, left
    BX(a, 'armorBody', [0.5, 0.5, -3.5], [4, 12, 1], PT('v', 'g', 'g', None, lambda f, x, y, fw, fh: 'p' if f == 'back' else None), .05, [0, 0, -5], [2.5, 12.5, 0], seed=10, mirror=False)  # open robe flap, right
    BX(a, 'armorBody', [-4.6, 0, 2.6], [9, 21, 1], PT('k', None, 'g', 'k', lambda f, x, y, fw, fh: 'w' if f == 'back' and (x * 5 + y * 3) % 12 == 0 else None), 0, [-3, 0, 0], [0, 24, 3], seed=11, mirror=False)   # robe back with star dots
    BX(a, 'armorBody', [-6, 20, -3.4], [12, 4, 6.8 and 7], PT('v', 'g', 'g', 'v', star), .05, seed=12, mirror=False)                                     # short mantle over the shoulders
    BX(a, 'armorBody', [-4.6, 12.4, -2.6], [9, 2, 5], PT('g', None, 'g', 'g'), 0, seed=13, mirror=False)                                      # gold sash
    BX(a, 'armorBody', [1.5, 3, -3.2], [1, 10, 1], PT('g', None, 'g'), 0, seed=14, mirror=False)                                                        # sash tail
    BX(a, 'armorRightArm', [-8.1, 12, -2.1], [4, 10, 4], PT('v', 'g', 'g', 'v', lambda f, x, y, fw, fh: 'w' if f == 'front' and (x, y) == (1, 3) else None), .3, seed=15)          # fitted robe sleeve
    BX(a, 'armorRightArm', [-8.5, 9.8, -2.5], [5, 3, 5], PT('p', 'g', 'g', 'p', lambda f, x, y, fw, fh: '.' if y == fh - 1 and x % 2 == 0 and f != 'top' else None), .1, seed=16)      # small flared cuff (no big box)
    BX(a, 'armorRightBoot', [-4, 0, -2], [4, 6, 4], PT('k', 'g', 'g'), .45, seed=16)
    return a

def last_bulwark():
    """Bastion Plate (FORTRESS): stone-and-gold slabs with glowing cyan runes: SQUARE stacked tower pauldrons, a chest slab with a big glowing core, a back slab, three-slab tassets, knee blocks, heavy gauntlets and a stone crest ridge on the head. No cape."""
    a = Armour({'s': ramp('#7a838f', 1.0), 'g': ramp('#d9a93c', 1.1), 'c': ramp('#5fe4ff', 1.2), 'k': ramp('#2f343c', 1.2), 'm': ramp('#5f7a45', 1.0)}, 128)
    core = lambda f, x, y, fw, fh: 'c' if f == 'front' and 2 <= x <= 5 and 2 <= y <= 5 and not (x in (2, 5) and y in (2, 5)) else ('g' if f == 'front' and 1 <= x <= 6 and 1 <= y <= 6 and (x in (1, 6) or y in (1, 6)) else None)
    BX(a, 'armorBody', [-4, 16, -2], [8, 8, 4], PT('s', 'g', 'g', 'g', core), .8, seed=3)
    BX(a, 'armorBody', [-4, 12.2, -2], [8, 4, 4], PT('k', 'g', 'g', 'k'), .6, seed=4)
    BX(a, 'armorBody', [-4, 8, 2.8], [8, 14, 2], PT('s', 'g', 'g', 'g', lambda f, x, y, fw, fh: 'c' if f == 'back' and x in (3, 4) and y in (2, 3, 4, 8, 9) else None), 0, seed=5)      # back slab
    BX(a, 'armorBody', [-3, 2.6, -3.4], [6, 10, 1.4 and 1], PT('s', 'g', 'g', None, lambda f, x, y, fw, fh: 'c' if f == 'front' and x == 3 and y in (2, 3, 6) else None), .1, seed=6)
    for k, (y, w, h) in enumerate(((20.6, 8, 2), (22.6, 7, 2))): BX(a, 'armorRightArm', [-10.6 + k * .4, y, -4 + k * .5], [w, h, 8 - k], PT('s', 'g', 'g', 'g', lambda f, x, yy, fw, fh: 'c' if f == 'front' and (x, yy) == (3, 0) else None), .2, seed=7 + k)   # SQUARE tower pauldrons
    BX(a, 'armorRightArm', [-9.6, 24.6, -1.4], [3, 1, 3], PT('m'), 0, seed=9)
    BX(a, 'armorRightArm', [-8.2, 12, -2.3], [5, 6, 5], PT('s', 'g', 'g', None, lambda f, x, y, fw, fh: 'c' if f == 'front' and (x, y) == (2, 2) else None), .45, seed=10)
    for k, (y, h) in enumerate(((10.0, 3), (7.0, 3), (4.0, 3))): BX(a, 'armorRightLeg', [-6.6, y, -2.6], [2, h, 5], PT('s', 'g', 'g'), .1, [0, 0, 8 + 2 * k], [-4.2, 13, 0], seed=11 + k)   # three tasset slabs
    BX(a, 'armorRightLeg', [-4.4, 4.2, -2.4], [5, 3, 5], PT('s', 'g', 'g', 'g'), .3, seed=14); BX(a, 'armorRightBoot', [-4.2, 0, -2.2], [5, 4, 5], PT('k', 'g', 'g'), .45, seed=15)             # knee block + boots
    BX(a, 'armorHead', [-1, 32, -4], [2, 2, 8], PT('s', 'g', 'g', 'c'), .1, seed=16, mirror=False)                                                       # stone crest ridge
    return a

def crimson_sovereign():
    """Sanguine King: a tall gold crown with a big ruby, a fur-trimmed royal crimson mantle (ermine collar) over rounded gold-and-black plate, a gold gorget, a crimson tabard with a gold crest, full gauntlets, greaves and sabatons."""
    a = Armour({'k': ramp('#1c1620', 1.2), 'c': ramp('#b81e38', 1.1), 'g': ramp('#e0b050', 1.1), 'r': ramp('#ff4a5a', 1.1), 'w': ramp('#f4f0f6', .8)}, 128)
    BX(a, 'armorBody', [-4, 16, -2], [8, 8, 4], PT('k', 'g', 'g', 'g', lambda f, x, y, fw, fh: 'g' if f == 'front' and (x in (3, 4) and 1 <= y <= 6 or (y == 2 and 2 <= x <= 5)) else None), .6, seed=3)    # plate with a gold cross crest
    BX(a, 'armorBody', [-3, 23.2, -2.7], [6, 2, 5.4 and 5], PT('g', None, 'g', 'g'), .1, seed=4)                                                        # gorget
    BX(a, 'armorBody', [-4, 12.4, -2], [8, 4, 4], PT('k', 'g', 'g', 'k'), .45, seed=5)
    BX(a, 'armorBody', [-3, 1.5, -3.4], [6, 12, 1], PT('c', 'g', 'g', None, lambda f, x, y, fw, fh: 'g' if f == 'front' and ((x in (2, 3) and y in (2, 3)) or (x in (1, 4) and y == 3)) else None), .05, seed=6)   # tabard with crest
    BX(a, 'armorBody', [-6.2, 22.2, -3.6], [12, 3, 7], PT('w', None, 'w', 'w', lambda f, x, y, fw, fh: 'k' if (x * 7 + y * 3) % 9 == 0 else None), .1, seed=7, mirror=False)                    # ermine collar
    BX(a, 'armorBody', [-6, 1, 3.0], [12, 23, 1.4 and 1], PT('c', None, 'g', 'c', lambda f, x, y, fw, fh: 'k' if f == 'front' else None), 0, [-4, 0, 0], [0, 24, 3], seed=8, mirror=False)               # royal mantle
    for k, (y, h, w, rz) in enumerate(((21.4, 3, 6, 6), (19.8, 2, 6, 12), (18.4, 2, 5, 18))): BX(a, 'armorRightArm', [-9.6, y, -3.2], [w, h, 6.4 and 6], PT('g', 'k', 'k', 'g'), .2, [0, 0, rz], [-5, 24, 0], seed=9 + k)   # rounded gold pauldrons
    BX(a, 'armorRightArm', [-7.9, 12, -2], [4, 7, 4], PT('k', 'g', 'g', None, lambda f, x, y, fw, fh: 'c' if f == 'front' and (x, y) == (1, 3) else None), .4, seed=12)           # long gauntlets
    BX(a, 'armorRightLeg', [-4.2, 3, -2.2], [4, 9, 4], PT('k', 'g', 'g'), .3, seed=13); BX(a, 'armorRightBoot', [-4, 0, -2], [4, 5, 4], PT('g', 'k', 'k'), .45, seed=14)
    BX(a, 'armorHead', [-4, 29.6, -4], [8, 2, 8], PT('g', 'g', 'g', 'g'), .65, seed=15)
    for k, (x, h) in enumerate(((-3, 3), (-1.5, 4), (0, 6), (1.5, 4), (3, 3))): BX(a, 'armorHead', [x - .5, 31.6, -4.7], [1, h, 1], PT('g'), .12, seed=16 + k, mirror=False)
    BX(a, 'armorHead', [-1, 30, -5.1], [2, 2, 1], PT('r'), .1, seed=22, mirror=False)
    return a

def veil_empress():
    """Imperial Veil Robes (EMPRESS): a tall jewelled crown with pearl strands and a gold fan behind the head, a stiff high collar, a crossed-over rose robe with a wide gold obi, long layered skirt panels and a train, very long hanging kimono-style sleeves, wide gold shoulder boards, anklets only (barefoot)."""
    a = Armour({'r': ramp('#d87a98', 1.1), 'p': ramp('#f2b6c8', 0.9), 's': ramp('#b8c0d8', 1.0), 'w': ramp('#f6f0fa', 0.8), 'g': ramp('#e8d890', 1.1), 'k': ramp('#4a2a48', 1.2)}, 128)
    cross = lambda f, x, y, fw, fh: ('p' if f == 'front' and x == y + 1 else ('g' if f == 'front' and x == y + 2 else None))
    BX(a, 'armorBody', [-4, 15, -2], [8, 9, 4], PT('r', 'g', 'g', 'g', cross), .5, seed=3)                                                               # crossed-over robe front
    BX(a, 'armorBody', [-4.4, 23.4, -2.4], [9, 2, 5], PT('g', None, 'g', 'g'), .2, seed=4)                                                    # stiff collar
    BX(a, 'armorBody', [-4.8, 11, -2.8], [10, 5, 6], PT('g', 'r', 'r', 'g', lambda f, x, y, fw, fh: 'w' if f == 'front' and x in (4, 5) and y in (1, 2) else None), .1, seed=5)    # wide obi
    BX(a, 'armorBody', [-2.5, 7, 3.2], [5, 8, 2], PT('p', 'g', 'g', 'p'), 0, seed=6, mirror=False)                                                      # obi bow at the back
    for k, (w, y, c) in enumerate(((10, 1.0, 'r'), (9, 2.5, 'p'), (8, 4.0, 'w'))): BX(a, 'armorBody', [-w / 2, y, -3.6 - k * .3], [w, 11 - k, 1], PT(c, None, 'g', None, lambda f, x, yy, fw, fh: '.' if yy >= fh - 2 and (x + yy) % 3 == 0 else None), .05, seed=7 + k, mirror=False)   # layered skirt panels
    BX(a, 'armorBody', [-5, 0, 2.8], [10, 17, 2], PT('p', 'g', 'g', 'p', lambda f, x, y, fw, fh: '.' if y >= fh - 3 and x % 3 == 0 else None), 0, [-4, 0, 0], [0, 17, 3], seed=10, mirror=False)    # train
    BX(a, 'armorRightArm', [-8.1, 12, -2.1], [4, 10, 4], PT('r', 'g', 'g', 'r', lambda f, x, y, fw, fh: 'w' if y == fh - 3 and f != 'top' else None), .3, seed=11)                      # fitted sleeve
    BX(a, 'armorRightArm', [-8.5, 9.8, -2.5], [5, 2, 5], PT('p', 'g', 'g', 'p'), .1, seed=12)                                                                                  # cuff
    BX(a, 'armorRightArm', [-9.4, 21.4, -3], [6, 2, 6], PT('g', 'r', 'r', 'g'), .2, [0, 0, 8], [-5, 24, 0], seed=12)                                                   # rounded gold shoulder plate
    BX(a, 'armorHead', [-4, 29.8, -4], [8, 2, 8], PT('g', 'g', 'g', 'g'), .65, seed=13)
    for k, (x, h) in enumerate(((-3.5, 4), (-1.7, 6), (0, 8), (1.7, 6), (3.5, 4))): BX(a, 'armorHead', [x - .5, 31.8, -4.7], [1, h, 1], PT('g'), .12, seed=14 + k, mirror=False)
    BX(a, 'armorHead', [-1, 30.2, -5.2], [2, 2, 1], PT('p'), .1, seed=20, mirror=False)
    for k, x in enumerate((-5.4, 4.4)): BX(a, 'armorHead', [x, 21, -2.4], [1, 9, 1], PT('w', None, 'g'), .1, seed=21 + k, mirror=False)               # pearl strands at the temples
    BX(a, 'armorHead', [-5, 31, 4.6], [10, 9, 1], PT('g', 'r', 'r', 'g', lambda f, x, y, fw, fh: 'p' if f in ('front', 'back') and 3 <= x <= 6 and 3 <= y <= 5 else None), 0, seed=24, mirror=False)   # gold fan behind the head
    BX(a, 'armorRightBoot', [-4, 0, -2], [4, 1, 4], PT('g'), .5, seed=25)
    return a

def fenrir():
    """Gleipnir Cuffs (NOT full armour, he stays an animal-man): gold shackle bracelets with broken chain stubs on the wrists, upper-arm bands, thigh bands, steel knee braces, ankle cuffs, and a thin chain belt. Chest, shoulders and abs stay bare."""
    a = Armour({'s': ramp('#4a5668', 1.1), 'g': ramp('#e0b050', 1.1), 'i': ramp('#58d8ff', 1.1), 'k': ramp('#1c2432', 1.2)}, 128)
    BX(a, 'armorRightArm', [-7.9, 12, -2], [4, 2, 4], PT('g', 'k', 'k', 'k', lambda f, x, y, fw, fh: '.' if x == 2 and f == 'front' else None), .45, seed=3)                    # wrist shackle (broken)
    BX(a, 'armorRightArm', [-7.9, 14.2, -2], [4, 1, 4], PT('k'), .45, seed=4); BX(a, 'armorRightArm', [-7.9, 20.2, -2], [4, 2, 4], PT('s', 'g', 'g'), .4, seed=5)        # forearm ring, upper-arm band
    for k, (x, h) in enumerate(((-7.2, 3), (-5.4, 2))): BX(a, 'armorRightArm', [x, 9.2 - h * .1, -.6], [1, h, 1], PT('g'), 0, seed=6 + k)                                   # chain stubs hanging from the shackle
    BX(a, 'armorRightLeg', [-4.2, 5.2, -2.2], [4, 3, 4], PT('s', 'k', 'k', 'k', lambda f, x, y, fw, fh: 'i' if f == 'front' and (x, y) == (1, 1) else None), .3, seed=9)   # knee brace
    BX(a, 'armorRightLeg', [-4.2, 1.6, -2.2], [4, 2, 4], PT('k', 'g', 'g', 'k'), .3, seed=10)                                                           # ankle cuff
    for k, x in enumerate((-8.2 + 0, -6.2)): BX(a, 'armorRightLeg', [x + 3.4, 1.0, -.6], [1, 2, 1], PT('g'), 0, seed=11 + k, mirror=False)
    BX(a, 'armorBody', [-4, 12.8, -2], [8, 1, 4], PT('g', 'k', 'k', 'g', lambda f, x, y, fw, fh: 'i' if f == 'front' and x in (3, 4) else None), .45, seed=13)  # thin chain belt
    BX(a, 'armorBody', [2, 6, -2.8], [1, 6, 1], PT('g', None, 'g'), 0, seed=14, mirror=False)
    return a

def preview(cid, a):
    sd = os.path.join(D, '..', '..', 'docs', 'owner', 'art', 'npc_skins', cid); d = os.path.join(OUT, cid); os.makedirs(d, exist_ok=True)
    a.save(os.path.join(d, 'armour'))
    sk = Image.open(os.path.join(sd, 'skin.png')); slim = cid in ('ember_archmage', 'hollow_star', 'veil_empress')
    q = skin_quads(sk, slim); extra = []
    if os.path.exists(os.path.join(sd, 'body_parts.geo.json')): extra += geo_quads(os.path.join(sd, 'body_parts.geo.json'), Image.open(os.path.join(sd, 'body_parts.png')))
    a_q = geo_quads(os.path.join(d, 'armour.geo.json'), a.img)
    turnaround(q + extra + a_q, 10, size=(26, 36)).save(os.path.join(d, 'preview.png')); turnaround(q + extra, 10, size=(26, 36)).save(os.path.join(d, 'preview_without.png'))
if __name__ == '__main__':
    for cid in sys.argv[1:]:
        preview(cid, {'ember_archmage': ember, 'winterfang': winterfang, 'hollow_star': hollow_star, 'last_bulwark': last_bulwark, 'crimson_sovereign': crimson_sovereign, 'veil_empress': veil_empress, 'fenrir': fenrir}[cid]()); print(cid, 'ok')
