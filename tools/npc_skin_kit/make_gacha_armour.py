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
    """Frostmane Plate: frost-blue steel with silver trim, a white wolf-fur mantle round the shoulders, ice gems, fur-cuffed bracers and boots, no cape (the tail stays free)."""
    a = Armour({'s': ramp('#5a86c0', 1.1), 'g': ramp('#c9d6e8', 1.0), 'w': ramp('#f2f7fd', .8), 'i': ramp('#6fe0ff', 1.1), 'k': ramp('#1c2a52', 1.2)}, 128)
    BX(a, 'armorBody', [-4, 16, -2], [8, 8, 4], PT('s', 'g', 'g', 'g', lambda f, x, y, fw, fh: ('i' if f == 'front' and abs(x - 3.5) + abs(y - 3) <= 1.2 else ('k' if f == 'front' and x in (1, 6) and 2 <= y <= 5 else None))), .55, seed=3)       # breastplate with ice gem
    BX(a, 'armorBody', [-4.6, 22.4, -2.6], [9, 2, 5], PT('w', None, 'w', 'w'), .3, seed=4)                                                      # fur mantle collar round the neck/shoulders
    BX(a, 'armorBody', [-4, 12.4, -2], [8, 3.6 and 4, 4], PT('k', 'g', 'g', 'k', lambda f, x, y, fw, fh: 'i' if f == 'front' and x in (3, 4) and y in (1, 2) else None), .45, seed=5)  # belt, ice buckle
    BX(a, 'armorBody', [-3, 3, -3.2], [6, 9, 1], PT('s', 'g', 'w', None, lambda f, x, y, fw, fh: 'i' if f == 'front' and x in (2, 3) and y in (2, 4) else None), .05, seed=6)  # fur-hemmed tabard
    for k, (y, h, w, rz) in enumerate(((21.4, 3, 6, 8), (19.8, 2, 6, 14))):
        BX(a, 'armorRightArm', [-9.4, y, -3], [w, h, 6], PT('s', 'g', 'w'), .2, [0, 0, rz], [-5, 24, 0], seed=7 + k)                       # fur-trimmed pauldrons
    for k, (x, y, h) in enumerate(((-8.6, 24.0, 4), (-7.2, 24.6, 3))): BX(a, 'armorRightArm', [x, y, -.6], [1, h, 1], PT('i'), 0, [0, 0, 18 + 8 * k], [x, y, 0], seed=9 + k)   # ice spikes
    BX(a, 'armorRightArm', [-7.9, 12, -2], [4, 5, 4], PT('s', 'g', 'g'), .4, seed=11); BX(a, 'armorRightArm', [-8.2, 16.4, -2.3], [5, 2, 5], PT('w', None, 'w'), .1, seed=12)   # bracer + fur cuff
    BX(a, 'armorRightLeg', [-4.2, 5, -2.2], [4, 7, 4], PT('s', 'g', 'g'), .3, seed=13); BX(a, 'armorRightLeg', [-4.4, 4.2, -2.4], [5, 2, 5], PT('w', None, 'w'), .1, seed=14)  # greave + fur top
    BX(a, 'armorRightBoot', [-4, 0, -2], [4, 5, 4], PT('k', 'g', 'g'), .45, seed=15)
    return a

def hollow_star():
    """Starless Vestments: indigo armour-robe with gold stars, a night-sky cape, crescent shoulder plates, star-marked bracers; light mage armour."""
    a = Armour({'v': ramp('#3a2f86', 1.1), 'k': ramp('#14103a', 1.2), 'g': ramp('#e8c460', 1.1), 'p': ramp('#8a6ae0', 1.1), 'w': ramp('#fff8d8', 1.0)}, 128)
    star = lambda f, x, y, fw, fh: 'w' if f == 'front' and (x, y) in ((3, 2), (4, 2), (3, 3), (4, 3), (2, 3), (5, 3), (3, 4), (4, 1)) else None
    BX(a, 'armorBody', [-4, 16, -2], [8, 8, 4], PT('v', 'g', 'g', 'g', star), .5, seed=3)
    BX(a, 'armorBody', [-4, 12.4, -2], [8, 4, 4], PT('k', 'g', 'g', 'k'), .4, seed=4)
    sky = lambda f, x, y, fw, fh: 'w' if f in ('back',) and (x * 7 + y * 3) % 13 == 0 else None
    BX(a, 'armorBody', [-5, 3, 2.9], [10, 21, 1], PT('k', None, 'g', 'k', sky), 0, [-4, 0, 0], [0, 24, 3], seed=5)                     # night-sky cape
    BX(a, 'armorBody', [-3.5, 1.5, -3.2], [7, 11, 1], PT('v', 'g', 'g', None, lambda f, x, y, fw, fh: ('p' if f == 'front' and x == 3 and y % 3 == 1 else None)), .05, seed=6)     # long front robe panel
    BX(a, 'armorRightLeg', [-6.4, 4, -2.8], [2, 8, 6], PT('v', 'g', 'g'), .1, [0, 0, 10], [-4.2, 13, 0], seed=7)                        # open side robe panels
    for k, (y, h, w, rz) in enumerate(((21.4, 3, 5, 6), (19.8, 2, 4, 12))): BX(a, 'armorRightArm', [-9, y, -2.8], [w, h, 6], PT('v', 'g', 'g'), .2, [0, 0, rz], [-5, 24, 0], seed=8 + k)   # shoulder plates
    BX(a, 'armorRightArm', [-8.4, 24.2, -1], [2, 3, 2], PT('g', None, 'g'), 0, [0, 0, 30], [-8, 24.2, 0], seed=10)                    # small crescent tip
    BX(a, 'armorRightArm', [-7.9, 12, -2], [4, 5, 4], PT('k', 'g', 'g', None, lambda f, x, y, fw, fh: 'w' if f == 'front' and (x, y) == (1, 2) else None), .4, seed=11)
    BX(a, 'armorRightBoot', [-4, 0, -2], [4, 6, 4], PT('k', 'g', 'g'), .45, seed=12)
    BX(a, 'armorHead', [-4, 29.6, -4], [8, 1, 8], PT('g', 'g', 'g', 'g'), .6, seed=13)                                                    # thin gold star-crown band
    for k, x in enumerate((-2.5, 0, 2.5)): BX(a, 'armorHead', [x - .5, 30.6, -4.6], [1, 2, 1], PT('w'), .1, seed=14 + k, mirror=False)
    return a

def last_bulwark():
    """Bastion Plate: heavy stone-and-gold slabs with glowing cyan runes: huge pauldrons, chest slab, tasset slabs, greaves, gauntlets; no cape."""
    a = Armour({'s': ramp('#7a838f', 1.0), 'g': ramp('#d9a93c', 1.1), 'c': ramp('#5fe4ff', 1.2), 'k': ramp('#2f343c', 1.2), 'm': ramp('#5f7a45', 1.0)}, 128)
    rune = lambda f, x, y, fw, fh: 'c' if f == 'front' and ((x in (3, 4) and 1 <= y <= 6) or (y == 3 and x in (2, 5))) else None
    BX(a, 'armorBody', [-4, 16, -2], [8, 8, 4], PT('s', 'g', 'g', 'g', rune), .7, seed=3)
    BX(a, 'armorBody', [-4, 12.4, -2], [8, 4, 4], PT('k', 'g', 'g', 'k'), .55, seed=4)
    BX(a, 'armorBody', [-3.5, 2.6, -3.3], [7, 10, 1], PT('s', 'g', 'g', None, lambda f, x, y, fw, fh: 'c' if f == 'front' and x == 3 and y in (2, 3, 6) else None), .1, seed=5)       # tasset slab
    for k, (y, h, w, rz) in enumerate(((20.8, 4, 6, 6), (19.0, 2, 7, 10))): BX(a, 'armorRightArm', [-10, y, -3.4], [w, h, 7], PT('s', 'g', 'g', 'g'), .25, [0, 0, rz], [-5, 24, 0], seed=6 + k)    # huge pauldrons
    BX(a, 'armorRightArm', [-9, 24.6, -1.6], [3, 2, 3], PT('m'), 0, seed=8); BX(a, 'armorRightArm', [-8.6, 21.0, -3.5], [2, 2, 1], PT('c'), 0, seed=9)     # moss + rune gem
    BX(a, 'armorRightArm', [-8.2, 12, -2.3], [5, 6, 5], PT('s', 'g', 'g', None, lambda f, x, y, fw, fh: 'c' if f == 'front' and (x, y) == (2, 2) else None), .45, seed=10)   # heavy gauntlet
    BX(a, 'armorRightLeg', [-4.3, 4, -2.3], [5, 8, 5], PT('s', 'g', 'g'), .35, seed=11); BX(a, 'armorRightBoot', [-4.2, 0, -2.2], [5, 4, 5], PT('k', 'g', 'g'), .45, seed=12)
    BX(a, 'armorRightLeg', [-6.2, 7, -3.4], [2, 5, 7], PT('s', 'g', 'g'), .1, [0, 0, 14], [-4.2, 13, 0], seed=13)                        # hip slab
    return a

def crimson_sovereign():
    """Sanguine Coat: black plate with crimson trim, a high collar, gold spiked pauldrons, a long split coat-tail behind, black-gold bracers and boots, a thin five-point crown band."""
    a = Armour({'k': ramp('#1c1620', 1.2), 'c': ramp('#b81e38', 1.1), 'g': ramp('#e0b050', 1.1), 'r': ramp('#ff4a5a', 1.1), 's': ramp('#5a5668', 1.0)}, 128)
    BX(a, 'armorBody', [-4, 16, -2], [8, 8, 4], PT('k', 'c', 'c', 'c', lambda f, x, y, fw, fh: 'r' if f == 'front' and abs(x - 3.5) + abs(y - 3.5) <= 1.0 else ('g' if f == 'front' and x in (3, 4) and y in (5, 6) else None)), .55, seed=3)
    BX(a, 'armorBody', [-4, 12.4, -2], [8, 4, 4], PT('k', 'g', 'g', 'k'), .45, seed=4)
    coat = lambda f, x, y, fw, fh: ('.' if f in ('back', 'front') and x in (4, 5) and y > 8 else None)
    BX(a, 'armorBody', [-5, 1.5, 2.9], [10, 22, 1], PT('k', None, 'c', 'k', coat), 0, [-3, 0, 0], [0, 24, 3], seed=5)                         # split coat-tail
    BX(a, 'armorBody', [-5.2, 24, -1.5], [2, 5, 4], PT('k', 'c', None, 'c'), .1, [0, 0, -8], [-4, 24, 0], seed=6)                              # high collar plate
    for k, (y, h, w, rz) in enumerate(((21.2, 3, 6, 8), (19.6, 2, 6, 14))): BX(a, 'armorRightArm', [-9.4, y, -3], [w, h, 6], PT('k', 'c', 'c', 'c'), .2, [0, 0, rz], [-5, 24, 0], seed=7 + k)
    for k, (x, y, h, rz) in enumerate(((-9.0, 24.4, 4, 30), (-7.6, 25.0, 3, 18))): BX(a, 'armorRightArm', [x, y, -.6], [1, h, 1], PT('g'), 0, [0, 0, rz], [x, y, 0], seed=9 + k)    # gold spikes
    BX(a, 'armorRightArm', [-7.9, 12, -2], [4, 5, 4], PT('k', 'g', 'g', None, lambda f, x, y, fw, fh: 'c' if f == 'front' and (x, y) == (1, 2) else None), .4, seed=11)
    BX(a, 'armorRightLeg', [-4.2, 4, -2.2], [4, 8, 4], PT('k', 'c', 'c'), .3, seed=12); BX(a, 'armorRightBoot', [-4, 0, -2], [4, 5, 4], PT('k', 'g', 'g'), .45, seed=13)
    BX(a, 'armorHead', [-4, 29.8, -4], [8, 1, 8], PT('g', 'g', 'g', 'g'), .6, seed=14)
    for k, (x, h) in enumerate(((-3, 2), (-1.5, 3), (0, 4), (1.5, 3), (3, 2))): BX(a, 'armorHead', [x - .5, 30.8, -4.6], [1, h, 1], PT('g'), .1, seed=15 + k, mirror=False)
    return a

def veil_empress():
    """Petal Veil Gown: a rose-and-silver bodice, layered veil skirts at different angles with ragged hems, shoulder veils, a crown with a hanging back veil, silver bracelets, barefoot (anklets only)."""
    a = Armour({'r': ramp('#d87a98', 1.1), 'p': ramp('#f2b6c8', 0.9), 's': ramp('#b8c0d8', 1.0), 'w': ramp('#f6f0fa', 0.8), 'g': ramp('#e8d890', 1.1), 'k': ramp('#4a2a48', 1.2)}, 128)
    BX(a, 'armorBody', [-4, 16, -2], [8, 8, 4], PT('r', 's', 's', 's', lambda f, x, y, fw, fh: 'w' if f == 'front' and (x, y) in ((3, 3), (4, 3), (3, 2), (4, 4)) else None), .5, seed=3)
    BX(a, 'armorBody', [-4, 12.6, -2], [8, 3, 4], PT('s', 'g', 'g', 's', lambda f, x, y, fw, fh: 'p' if f == 'front' and x in (3, 4) and y == 1 else None), .45, seed=4)
    for k, (w, y, rz, c) in enumerate(((7, 2, 0, 'r'), (8, 1, 0, 'p'), (9, 0, 0, 'w'))):                                                        # layered veil skirt panels (front)
        BX(a, 'armorBody', [-w / 2, 2 + y, -3.4 - k * .3], [w, 10, 1], PT(c, None, 's', None, lambda f, x, y, fw, fh, c=c: ('.' if f in ('front', 'back') and y >= 9 and (x + y) % 3 == 0 else None)), .05, [0, 0, rz], [0, 13, 0], seed=5 + k, mirror=False)
    BX(a, 'armorBody', [-5, 2, 2.9], [10, 22, 1], PT('p', None, 's', 'p', lambda f, x, y, fw, fh: ('.' if y >= 19 and x % 3 == 0 else None)), 0, [-3, 0, 0], [0, 24, 3], seed=9)                      # long back veil
    for k, (y, rz) in enumerate(((21.6, 8), (20.0, 14))): BX(a, 'armorRightArm', [-9.2, y, -2.8], [5, 2, 6], PT('p', 's', 's'), .15, [0, 0, rz], [-5, 24, 0], seed=10 + k)   # shoulder veils
    BX(a, 'armorRightArm', [-7.9, 13, -2], [4, 3, 4], PT('s', 'g', 'g'), .4, seed=12)                                                      # bracelet band
    BX(a, 'armorRightArm', [-8.4, 10.4, -2.4], [5, 2, 5], PT('p', None, 's', None, lambda f, x, y, fw, fh: '.' if y == 1 and x % 2 == 0 else None), .05, seed=13)   # wrist veil frill
    BX(a, 'armorRightBoot', [-4, 0, -2], [4, 1, 4], PT('g'), .5, seed=14)                                                                   # anklet
    BX(a, 'armorHead', [-4, 29.6, -4], [8, 1, 8], PT('g', 'g', 'g', 'g'), .6, seed=15)
    for k, x in enumerate((-2.5, 0, 2.5)): BX(a, 'armorHead', [x - .5, 30.6, -4.6], [1, 2, 1], PT('p'), .1, seed=16 + k, mirror=False)
    BX(a, 'armorHead', [-4.4, 14, 4.3], [8.8 and 9, 18, 1], PT('w', None, 's', None, lambda f, x, y, fw, fh: ('.' if y >= 15 and x % 2 == 0 else None)), 0, seed=20, mirror=False)    # hanging crown veil down the back of the head
    return a

def fenrir():
    """Gleipnir Harness: dark steel chest harness crossed by broken gold chains, a grey fur mantle, spiked shoulder guards, armguards with broken shackle cuffs, a chain belt with hanging links, shin guards."""
    a = Armour({'s': ramp('#4a5668', 1.1), 'g': ramp('#e0b050', 1.1), 'f': ramp('#9aa8be', 0.9), 'i': ramp('#58d8ff', 1.1), 'k': ramp('#1c2432', 1.2)}, 128)
    chain = lambda f, x, y, fw, fh: ('g' if f == 'front' and (x == y or x == 7 - y) and 0 <= y <= 7 else None)
    BX(a, 'armorBody', [-4, 16, -2], [8, 8, 4], PT('s', 'k', 'k', 'k', chain), .55, seed=3)                                                    # harness plate with crossed chains
    BX(a, 'armorBody', [-4.6, 22.4, -2.6], [9, 2, 5], PT('f', None, 'f', 'f'), .3, seed=4)                                                      # fur mantle
    BX(a, 'armorBody', [-4, 12.4, -2], [8, 4, 4], PT('k', 'g', 'g', 'k', lambda f, x, y, fw, fh: 'i' if f == 'front' and x in (3, 4) and y == 2 else None), .45, seed=5)
    for k in range(4): BX(a, 'armorBody', [-3.4 + k * 2.2, 3.2, -3.2], [1, 9 - (k % 2) * 3, 1], PT('g', None, 'g'), 0, seed=6 + k, mirror=False)      # hanging chain links
    for k, (y, h, w, rz) in enumerate(((21.4, 3, 6, 8), (19.8, 2, 6, 14))): BX(a, 'armorRightArm', [-9.4, y, -3], [w, h, 6], PT('s', 'k', 'k', 'k'), .2, [0, 0, rz], [-5, 24, 0], seed=10 + k)
    for k, (x, y, h, rz) in enumerate(((-9.0, 24.4, 4, 30), (-7.6, 25.0, 3, 18))): BX(a, 'armorRightArm', [x, y, -.6], [1, h, 1], PT('g'), 0, [0, 0, rz], [x, y, 0], seed=12 + k)
    BX(a, 'armorRightArm', [-7.9, 12, -2], [4, 6, 4], PT('s', 'k', 'k'), .4, seed=14); BX(a, 'armorRightArm', [-8.3, 11.2, -2.4], [5, 1, 5], PT('g', None, 'g', None, lambda f, x, y, fw, fh: '.' if x == 2 and f in ('front',) else None), 0, seed=15)   # armguard + broken shackle band
    BX(a, 'armorRightLeg', [-4.2, 3, -2.2], [4, 9, 4], PT('s', 'k', 'k'), .3, seed=16); BX(a, 'armorRightBoot', [-4, 0, -2], [4, 3, 4], PT('k', 'g', 'g'), .45, seed=17)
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
