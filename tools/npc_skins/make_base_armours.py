"""ART-1: ARMOUR for the 8 base NPCs of lane ART-1 (original designs, one silhouette each), built from the guide's 02_ARMOUR.md method with the
skin kit's Armour class: a GeckoLib geo.json + a 128x128 texture whose pixel size equals the skin's (1 texel = 1 model unit), double shells, big shoulders,
something hanging, 30-60 boxes, the face left free. NOT wired: previews only (rule 18/19, owner sees them first).
Run: python3 -B tools/npc_skins/make_base_armours.py [id ...]   -> docs/owner/art/npc_designs/<id>/armour.geo.json + armour.png + armour_preview.png (+ armour_without.png)
"""
import os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
from skin_kit import Armour, ramp
from skin_render import skin_quads, geo_quads, turnaround
from PIL import Image
import numpy as np, json
ROOT = os.path.abspath(os.path.join(D, '..', '..')); ND = os.path.join(ROOT, 'docs', 'owner', 'art', 'npc_designs')
SLIM = {'gale_lancer', 'aurora_maid', 'void_fletcher', 'war_doll'}
R = lambda w, h, f: [''.join(f(x, y) for x in range(w)) for y in range(h)]


def FC(w, h, d, fn):
    return {f: R(fw, fh, lambda x, y, f=f, fw=fw, fh=fh: fn(f, x, y, fw, fh)) for f, (fw, fh) in (('front', (w, h)), ('back', (w, h)), ('left', (d, h)), ('right', (d, h)), ('top', (w, d)), ('bottom', (w, d)))}


def PT(fill, edge=None, low=None, top=None, mark=None):
    def fn(f, x, y, fw, fh):
        if mark:
            m = mark(f, x, y, fw, fh)
            if m: return m
        if f in ('top', 'bottom'): return top or edge or fill
        if low and y == fh - 1: return low
        if edge and (x in (0, fw - 1) or y == 0): return edge
        return fill
    return fn


def BX(a, bone, o, sz, fn, infl=0, rot=None, piv=None, seed=1, mirror=True):
    sz = [max(1, int(round(v))) for v in sz]                # box sizes are whole texels (the kit's texture layout needs ints); origins and inflate stay fractional
    a.box(bone, o, sz, FC(sz[0], sz[1], sz[2], fn), infl, rot, piv, seed=seed, mirror=mirror)


def arm(slim): return (-7, 3) if slim else (-8, 4)          # right arm: x origin, width


def stones(f, x, y, fw, fh): return 'd' if (x * 3 + y * 5) % 7 == 0 else None


# ------------------------------------------------------------------------------------------------------------------------ 1. Stonehide
def stonehide():
    """Rubble Harness (BRUISER): a leather X-harness over the bare chest with a bronze disc, a heavy stone belt, a hide loincloth, towering stacked stone-slab pauldrons with moss,
    cracked stone cuffs, tassets, knee blocks and stone-capped boots. The abs stay visible."""
    a = Armour({'s': ramp('#b0a594', 1.1), 'd': ramp('#5a4e42', 1.2), 'l': ramp('#6a4a2e', 1.1), 'g': ramp('#c8963c', 1.1), 'm': ramp('#6a8a48', 1.0), 'c': ramp('#ffb040', 1.2)}, 128)
    x0, w = arm(False)
    cross = lambda f, x, y, fw, fh: ('l' if f in ('front', 'back') and (abs(x - y * 8 / max(fh - 1, 1)) < 1 or abs(x - (fw - 1) + y * 8 / max(fh - 1, 1)) < 1) else ('g' if f == 'front' and (x, y) in ((3, 3), (4, 3), (3, 4), (4, 4)) else '.'))
    BX(a, 'armorBody', [-4, 16, -2], [8, 8, 4], lambda f, x, y, fw, fh: cross(f, x, y, fw, fh) if f in ('front', 'back') else ('l' if y == 0 else '.'), .5, seed=3)
    BX(a, 'armorBody', [-4, 12, -2], [8, 3, 4], PT('s', 'd', 'd', 's', lambda f, x, y, fw, fh: 'g' if f == 'front' and x in (3, 4) and y == 1 else stones(f, x, y, fw, fh)), .55, seed=4)
    BX(a, 'armorBody', [-3, 3.5, -3.3], [6, 8.5, 1], PT('l', 'd', 'd', None, lambda f, x, y, fw, fh: 'g' if f == 'front' and x in (2, 3) and y == 2 else None), .1, seed=5)
    BX(a, 'armorBody', [-4.4, 4, 2.6], [8.8, 8, 1], PT('l', 'd', 'd'), .1, seed=6)
    for k, (y, h, ww, rz) in enumerate(((22.0, 3, 7, 6), (20.0, 2, 7, 10), (18.6, 2, 6, 14))):
        BX(a, 'armorRightArm', [x0 - 1.6 + k * .3, y, -3.4], [ww, h, 7], PT('s', 'd', 'd', 'm' if k == 0 else 's', lambda f, x, y, fw, fh: stones(f, x, y, fw, fh)), .1, [0, 0, rz], [-5, 24, 0], seed=7 + k)
    BX(a, 'armorRightArm', [x0, 12, -2], [4, 6, 4], PT('s', 'd', 'd', 's', lambda f, x, y, fw, fh: 'c' if (x, y) in ((1, 2), (2, 3)) else stones(f, x, y, fw, fh)), .45, seed=11)
    BX(a, 'armorRightArm', [x0 - .4, 17.6, -2.4], [5, 1, 5], PT('l', None, 'l'), .1, seed=12)
    for k in range(2): BX(a, 'armorRightLeg', [-5.4, 5.5 + k * 3, -3], [1, 4, 6], PT('s', 'd', 'd', 's', stones), .1, [0, 0, 6], [-5, 11, 0], seed=13 + k)
    BX(a, 'armorRightLeg', [-4.2, 3.5, -2.8], [4, 4, 5], PT('s', 'd', 'd', 's', lambda f, x, y, fw, fh: 'c' if (x, y) == (1, 1) else stones(f, x, y, fw, fh)), .35, seed=15)
    BX(a, 'armorRightBoot', [-4, 0, -2], [4, 3, 4], PT('l', 'd', 'd'), .4, seed=16); BX(a, 'armorRightBoot', [-4.2, 3, -2.4], [4.4, 1, 4.8], PT('g', None, 'g'), .1, seed=17)
    return a


# ------------------------------------------------------------------------------------------------------------------------ 2. Cinder Sage
def cinder_sage():
    """Ashen Cantor's Vestments (SCHOLAR-MAGE): a tall ash-grey standing collar, a long open coat with a burnt, ragged hem and ember trim, a shoulder mantle with glowing cracks,
    a red book pouch on a gold-clasped belt, ember-trimmed cuffs and ash boots with glowing soles. No helmet (the beard and hair stay)."""
    a = Armour({'a': ramp('#3a3238', 1.1), 'o': ramp('#ff7a2a', 1.1), 'g': ramp('#d9a93c', 1.1), 'r': ramp('#8c2a2c', 1.1), 'k': ramp('#1c161a', 1.2)}, 128)
    x0, w = arm(False)
    burnt = lambda f, x, y, fw, fh: ('.' if y == fh - 1 and (x * 7 + 3) % 3 == 0 else ('o' if y == fh - 1 or (y == fh - 2 and x % 3 == 1) else None))
    BX(a, 'armorBody', [-5, 23.4, -2.6], [10, 3, 5.2], PT('a', 'k', 'o', 'a'), .1, seed=3)
    BX(a, 'armorBody', [-4, 12.4, -2], [8, 11.6, 4], PT('k', 'a', 'a', 'k', lambda f, x, y, fw, fh: 'g' if f == 'front' and x in (3, 4) and y % 3 == 1 else None), .45, seed=4)
    for sx, name in ((-4.6, 'L'), (1.6, 'R')): BX(a, 'armorBody', [sx, 0.5, -3.3], [3, 14, 1], PT('a', 'o', 'o', None, burnt), .05, [0, 0, 3 if sx < 0 else -3], [sx + 1.5, 14, -3], seed=5, mirror=False)
    BX(a, 'armorBody', [-4.8, 0, 2.7], [9.6, 22, 1], PT('a', 'k', 'o', 'k', lambda f, x, y, fw, fh: burnt(f, x, y, fw, fh) if y > fh - 3 else ('o' if f == 'back' and x in (4, 5) and y % 4 == 1 else None)), 0, [-3, 0, 0], [0, 24, 3], seed=6, mirror=False)
    BX(a, 'armorBody', [-6.5, 19.6, -3.5], [13, 4, 7], PT('a', 'o', 'o', 'a', lambda f, x, y, fw, fh: 'o' if (x * 5 + y * 3) % 9 == 0 else None), .1, seed=7, mirror=False)
    BX(a, 'armorBody', [-4.2, 11.8, -2.6], [8.4, 1.6, 5.2], PT('g', None, 'g', 'g'), 0, seed=8, mirror=False)
    BX(a, 'armorBody', [1.4, 8.6, -3.4], [3, 3.4, 1.4], PT('r', 'g', 'g', None, lambda f, x, y, fw, fh: 'g' if f == 'front' and x == 1 and y == 1 else None), 0, seed=9, mirror=False)
    BX(a, 'armorRightArm', [x0, 12, -2], [4, 8, 4], PT('a', 'o', 'o', 'a', lambda f, x, y, fw, fh: 'k' if x == 0 and y % 2 else None), .35, seed=10)
    BX(a, 'armorRightArm', [x0 - .3, 9.6, -2.3], [4.6, 2, 4.6], PT('k', 'o', 'o'), .1, seed=11)
    BX(a, 'armorRightLeg', [-4.2, 5, -2.2], [4, 5, 4], PT('a', 'k', 'o'), .3, seed=12)
    BX(a, 'armorRightBoot', [-4, 0, -2], [4, 6, 4], PT('a', 'k', 'k', 'a', lambda f, x, y, fw, fh: 'o' if y >= fh - 1 else ('g' if y == 1 and f == 'front' else None)), .45, seed=13)
    return a


# ------------------------------------------------------------------------------------------------------------------------ 3. Gale Lancer
def gale_lancer():
    """Zephyr Leaf-Mail (WIND KNIGHT): a light white-and-jade cuirass with a leaf crest, leaf-shaped faulds that flare out at the hips, upswept leaf-fin pauldrons, finned vambraces,
    greaves with side fins and jade boots. Light, quick, nothing heavy."""
    a = Armour({'w': ramp('#eef2ec', .8), 'j': ramp('#3e8c6a', 1.05), 'l': ramp('#7adca0', 1.1), 'g': ramp('#d9a93c', 1.1), 'k': ramp('#2a2a32', 1.2)}, 128)
    x0, w = arm(True)
    leaf = lambda f, x, y, fw, fh: ('l' if f == 'front' and ((x, y) in ((3, 2), (4, 2), (3, 3), (4, 3), (3, 4)) or (x == 3 and y == 5)) else None)
    BX(a, 'armorBody', [-4, 16, -2], [8, 8, 4], PT('w', 'g', 'j', 'g', leaf), .5, seed=3)
    BX(a, 'armorBody', [-4, 12.6, -2], [8, 2, 4], PT('j', 'g', 'g', 'j'), .45, seed=4)
    for k, (x, rz) in enumerate(((-5.8, 22), (-3.2, 8))):                 # leaf faulds ride on the legs (right-leg boxes are mirrored to the left) so they follow a swing
        BX(a, 'armorRightLeg', [x, 5.2, -3.3], [3, 7, 1], PT('w', 'j', 'l', None, lambda f, x_, y, fw, fh: 'l' if f == 'front' and y == fh - 2 else None), .08, [0, 0, rz], [x + 1.5, 12.6, -3], seed=5 + k)
    BX(a, 'armorBody', [-3.6, 4, 2.6], [7.2, 9, 1], PT('j', 'g', 'l', 'j'), .05, seed=11, mirror=False)
    BX(a, 'armorRightArm', [x0 - 1.0, 21.2, -3], [5, 2.5, 6], PT('w', 'g', 'g', 'g'), .2, [0, 0, 10], [-5, 24, 0], seed=12)
    BX(a, 'armorRightArm', [x0 - 2.4, 23.4, -2], [3, 3, 4], PT('l', 'j', 'j', 'l'), .1, [0, 0, -14], [x0 - 1, 23.4, 0], seed=13)
    BX(a, 'armorRightArm', [x0, 12, -2], [3, 6, 4], PT('w', 'g', 'j', 'w'), .4, seed=15)
    BX(a, 'armorRightLeg', [-4.2, 5, -2.2], [4, 6, 4], PT('w', 'g', 'g'), .3, seed=17)
    BX(a, 'armorRightLeg', [-5.4, 6, -.8], [1, 5, 2], PT('l', 'j', 'j'), 0, [0, 0, 12], [-5, 11, 0], seed=18)
    BX(a, 'armorRightBoot', [-4, 0, -2], [4, 6, 4], PT('j', 'g', 'g', 'j'), .45, seed=19)
    BX(a, 'armorHead', [-1, 29.6, -4.6], [2, 2, 1], PT('l', 'g', 'g'), .1, seed=20, mirror=False)
    return a


# ------------------------------------------------------------------------------------------------------------------------ 4. Aurora Maid
def aurora_maid():
    """Aurora Maid Livery (ARMOURED MAID): a ruffled lace headband with a teal bow, a laced white corset with gold buttons, a gold-hemmed apron with a pocket, puff-sleeve shoulder guards
    with teal ribbons, two layers of frilled skirt, cuffs, ribbon garters and teal boots. Lace and ribbon first, plate second."""
    a = Armour({'w': ramp('#f6f6fa', .8), 't': ramp('#58b8c8', 1.05), 'g': ramp('#e0b04a', 1.1), 'p': ramp('#f0a8d0', 1.0), 'k': ramp('#5a4a90', 1.1)}, 128)
    x0, w = arm(True)
    BX(a, 'armorHead', [-4, 29.6, -4], [8, 1, 8], PT('w', None, 'w', 'w'), .3, seed=3, mirror=False)
    for k, sx in enumerate((2.0, 4.2)): BX(a, 'armorHead', [sx, 29.0, -4.3], [2, 2, 1], PT('t', 'g', 'g'), .05, [0, 0, 24 if k else -24], [sx + 1, 29.5, -4], seed=4 + k, mirror=False)
    BX(a, 'armorHead', [3.4, 29.2, -4.6], [1, 1, 1], PT('g'), .1, seed=6, mirror=False)
    lace = lambda f, x, y, fw, fh: ('t' if f == 'front' and x in (3, 4) and y % 2 == 0 else ('g' if f == 'front' and x in (2, 5) and y in (1, 4) else None))
    BX(a, 'armorBody', [-4, 16, -2], [8, 8, 4], PT('w', 'g', 'w', 'w', lace), .5, seed=7)
    BX(a, 'armorBody', [-4, 12.4, -2], [8, 2, 4], PT('t', 'g', 'g', 't', lambda f, x, y, fw, fh: 'g' if f == 'front' and x in (3, 4) else None), .45, seed=8)
    BX(a, 'armorBody', [-3.2, 1.8, -3.5], [6.4, 10.4, 1], PT('w', 'g', 'g', None, lambda f, x, y, fw, fh: 't' if f == 'front' and x in (1, 4) and y == 4 else ('p' if f == 'front' and (x, y) == (2, 3) else None)), .05, seed=9, mirror=False)
    for k, (y, hh) in enumerate(((10, 2), (8.0, 2))): BX(a, 'armorRightLeg', [-5.2 - k * .3, y, -3.5 - k * .2], [5, hh, 7], PT('w', 'w', 'g', 'w', lambda f, x, y_, fw, fh: '.' if y_ == fh - 1 and x % 2 == 0 and f in ('front', 'back', 'left', 'right') else None), .05, seed=10 + k)
    BX(a, 'armorBody', [-5, 14.2, 2.6], [10, 2, 1.4], PT('t', None, 't'), 0, seed=12, mirror=False)
    BX(a, 'armorBody', [-2, 12, 3.4], [4, 5, 1], PT('t', 'g', 't'), 0, [0, 0, 10], [0, 16, 3.4], seed=13, mirror=False)
    BX(a, 'armorRightArm', [x0 - .8, 21.4, -2.8], [5, 3, 5.6], PT('w', 'w', 'w', 'w', lambda f, x, y, fw, fh: 't' if y == fh - 1 and f != 'top' else None), .25, [0, 0, 8], [-5, 24, 0], seed=14)
    BX(a, 'armorRightArm', [x0, 12, -2], [3, 3, 4], PT('w', 'g', 'w', 'w'), .4, seed=15); BX(a, 'armorRightArm', [x0 - .3, 14.8, -2.3], [3.6, 1, 4.6], PT('t', None, 't'), .05, seed=16)
    BX(a, 'armorRightLeg', [-4.2, 5.5, -2.2], [4, 1, 4], PT('t', None, 't', 'p'), .35, seed=17)
    BX(a, 'armorRightBoot', [-4, 0, -2], [4, 5, 4], PT('t', 'g', 'g', 't'), .45, seed=18); BX(a, 'armorRightBoot', [-4.3, 4.4, -2.3], [4.6, 1, 4.6], PT('w', None, 'w'), .1, seed=19)
    return a


# ------------------------------------------------------------------------------------------------------------------------ 5. Void Fletcher
def void_fletcher():
    """Eclipse Ranger Kit (ARCHER): a black leather harness with a diagonal quiver strap and a back quiver of violet-fletched arrows, a big asymmetric mantle with a silver crescent on the
    LEFT shoulder only, a silver archer's guard on the right forearm, a belt with pouches, thigh straps and silver-cuffed boots."""
    a = Armour({'k': ramp('#241f2a', 1.2), 'v': ramp('#6a3aa8', 1.1), 's': ramp('#9a90b8', 1.0), 'g': ramp('#d9a93c', 1.1), 'f': ramp('#c070ff', 1.2)}, 128)
    x0, w = arm(True)
    diag = lambda f, x, y, fw, fh: ('k' if f in ('front', 'back') and abs(x - (fw - 1) * (1 - y / max(fh - 1, 1))) < 1.2 else ('g' if f == 'front' and (x, y) == (3, 3) else '.'))
    BX(a, 'armorBody', [-4, 16, -2], [8, 8, 4], lambda f, x, y, fw, fh: diag(f, x, y, fw, fh) if f in ('front', 'back') else ('k' if y == 0 else '.'), .5, seed=3)
    BX(a, 'armorBody', [-4, 12.2, -2], [8, 2, 4], PT('k', 'g', 'g', 'k', lambda f, x, y, fw, fh: 's' if f == 'front' and x in (3, 4) else None), .45, seed=4)
    BX(a, 'armorBody', [1.6, 11.4, -3.2], [2.4, 3, 1.4], PT('k', 'v', 'v'), 0, seed=5, mirror=False); BX(a, 'armorBody', [-3.8, 11.4, -3.2], [2.4, 3, 1.4], PT('k', 'v', 'v'), 0, seed=6, mirror=False)
    BX(a, 'armorBody', [-3, 9.6, 2.7], [3, 14, 2], PT('k', 's', 'k', 'k', lambda f, x, y, fw, fh: 'f' if f == 'back' and y in (0, 1) and x != 1 else None), 0, [0, 0, -9], [-1.5, 22, 3], seed=7, mirror=False)
    for k in range(3): BX(a, 'armorBody', [-3 + k * 1.0 - .5, 23.4 + k * .3, 2.8], [1, 2, 1], PT('f'), 0, [0, 0, -9], [-1.5, 22, 3], seed=8 + k, mirror=False)
    BX(a, 'armorLeftArm', [2.6, 20.8, -3.4], [6, 4, 7], PT('k', 'v', 'v', 'k', lambda f, x, y, fw, fh: 'v' if (x + y) % 5 == 0 else None), .2, [0, 0, -5], [5, 24, 0], seed=11, mirror=False)
    BX(a, 'armorLeftArm', [5.6, 24.6, -1.2], [1, 3, 3], PT('s', 'g', 'g'), 0, [0, 0, -14], [5.6, 24.6, 0], seed=12, mirror=False)
    BX(a, 'armorRightArm', [x0, 12, -2], [3, 7, 4], PT('s', 'g', 'g', 's', lambda f, x, y, fw, fh: 'v' if f == 'front' and x == 1 and y in (2, 4) else None), .4, seed=13)
    BX(a, 'armorLeftArm', [4, 12, -2], [3, 5, 4], PT('k', 'v', 'v', 'k'), .35, seed=14, mirror=False)
    BX(a, 'armorRightLeg', [-4.2, 8, -2.2], [4, 2, 4], PT('k', 'g', 'k'), .3, seed=15)
    BX(a, 'armorRightLeg', [-4.2, 4, -2.2], [4, 4, 4], PT('k', 's', 'v'), .35, seed=16)
    BX(a, 'armorRightBoot', [-4, 0, -2], [4, 4, 4], PT('k', 'g', 'k'), .45, seed=17); BX(a, 'armorRightBoot', [-4.4, 4, -2.4], [4.8, 1, 4.8], PT('s', None, 's'), .1, seed=18)
    return a


# ------------------------------------------------------------------------------------------------------------------------ 6. War-Doll
def war_doll():
    """Seraph Porcelain Plate (DOLL KNIGHT): pearl-white plates with gold seams and ball joints, a gem at the collar, disc pauldrons on gold ball joints, short fanned wing-plates on the back
    (the halberd carries the big fans), hip plates, a navy sash, knee and elbow ball joints, gauntlets and white boots with gold bands."""
    a = Armour({'w': ramp('#f4f4fa', .8), 'p': ramp('#c8cce8', 1.0), 'g': ramp('#e8b84a', 1.1), 'n': ramp('#34388c', 1.1), 'b': ramp('#78b4ff', 1.2)}, 128)
    x0, w = arm(True)
    BX(a, 'armorBody', [-4, 16, -2], [8, 8, 4], PT('w', 'g', 'p', 'g', lambda f, x, y, fw, fh: 'b' if f == 'front' and (x, y) in ((3, 1), (4, 1)) else ('g' if f == 'front' and x in (3, 4) and y > 1 else None)), .5, seed=3)
    BX(a, 'armorBody', [-4, 12.4, -2], [8, 2, 4], PT('n', 'g', 'g', 'n'), .45, seed=4)
    BX(a, 'armorBody', [-3, 3.8, -3.3], [6, 8.4, 1], PT('n', 'g', 'g', None, lambda f, x, y, fw, fh: 'g' if f == 'front' and x in (2, 3) and y == 2 else None), .1, seed=5, mirror=False)
    for k, (x, y, hh, rz) in enumerate(((-3.2, 17, 8, 14), (-3.8, 17.6, 7, 34), (-4.6, 18.2, 6, 54))):
        BX(a, 'armorBody', [x, y, 2.6 + k * .15], [2, hh, 1], PT('w', 'g', 'p', 'w'), .05, [0, 0, rz], [x + 1, y, 2.6], seed=6 + k)
        BX(a, 'armorBody', [-x - 2, y, 2.6 + k * .15], [2, hh, 1], PT('w', 'g', 'p', 'w'), .05, [0, 0, -rz], [-x - 1, y, 2.6], seed=9 + k, mirror=False)
    BX(a, 'armorRightArm', [x0 - .8, 21.6, -3], [5, 2, 6], PT('w', 'g', 'g', 'w'), .25, [0, 0, 8], [-5, 24, 0], seed=12)
    BX(a, 'armorRightArm', [x0 + .2, 19.4, -1.4], [2, 2, 2.8], PT('g', None, 'g'), .15, seed=13)
    BX(a, 'armorRightArm', [x0, 12, -2], [3, 5, 4], PT('w', 'g', 'g', 'w'), .4, seed=14); BX(a, 'armorRightArm', [x0 + .3, 17.2, -1.6], [2.4, 2, 3.2], PT('g', None, 'g'), .15, seed=15)
    BX(a, 'armorRightLeg', [-5.2, 6, -3], [1, 6, 6], PT('w', 'g', 'g', 'w'), .1, [0, 0, 18], [-5, 12, 0], seed=16)
    BX(a, 'armorRightLeg', [-4, 6.4, -1.4], [2.4, 2, 2.8], PT('g', None, 'g'), .2, seed=17)
    BX(a, 'armorRightLeg', [-4.2, 3.4, -2.2], [4, 4, 4], PT('w', 'g', 'g'), .3, seed=18)
    BX(a, 'armorRightBoot', [-4, 0, -2], [4, 4, 4], PT('w', 'g', 'g', 'w'), .45, seed=19)
    return a


# ------------------------------------------------------------------------------------------------------------------------ 7. Clockwork
def clockwork():
    """Brass Horologist Plate (CONSTRUCT): a riveted brass cuirass with a cream clock-face dial and hands, round cog pauldrons with teeth, a big cog on the back, a cog belt buckle,
    copper cuffs with gears, tassets, knee gears and brass boots. The amber lamp in the dial glows."""
    a = Armour({'b': ramp('#c9993c', 1.1), 'd': ramp('#4a3220', 1.2), 'c': ramp('#a8602c', 1.1), 's': ramp('#8892a0', 1.0), 'a': ramp('#ffb040', 1.2), 'w': ramp('#ece0bc', .8)}, 128)
    x0, w = arm(False)
    dial = lambda f, x, y, fw, fh: ('d' if f == 'front' and ((x, y) in ((3, 3), (3, 2), (3, 1), (4, 3), (5, 3)) or False) else ('w' if f == 'front' and 1 <= x <= 6 and 0 < y < fh - 1 and (x - 3.5) ** 2 + (y - 3.0) ** 2 <= 9.5 else ('d' if f == 'front' and (x - 3.5) ** 2 + (y - 3.0) ** 2 <= 13 else ('a' if f == 'front' and (x, y) == (3, 3) else None))))
    BX(a, 'armorBody', [-4, 16, -2], [8, 8, 4], PT('b', 'd', 'c', 'c', dial), .55, seed=3)
    for rx in (-3.6, 3.6): BX(a, 'armorBody', [rx - .5, 22.6, -2.4], [1, 1, 1], PT('s'), .1, seed=4, mirror=False)
    BX(a, 'armorBody', [-4, 12.2, -2], [8, 3, 4], PT('c', 'd', 'd', 'c', lambda f, x, y, fw, fh: 'a' if f == 'front' and x in (3, 4) and y == 1 else ('s' if f == 'front' and x in (2, 5) and y == 1 else None)), .55, seed=5)
    BX(a, 'armorBody', [-3, 4, -3.3], [6, 8, 1], PT('b', 'd', 'c', None, lambda f, x, y, fw, fh: 's' if f == 'front' and (x + y) % 4 == 0 else None), .1, seed=6, mirror=False)
    cog = lambda f, x, y, fw, fh: ('.' if f in ('front', 'back') and ((x in (0, fw - 1) and y in (0, fh - 1)) or (x % 2 == 0 and (y in (0, fh - 1)) and False)) else ('s' if f == 'back' and (x + y) % 3 == 0 else None))
    BX(a, 'armorBody', [-4, 12, 2.8], [8, 10, 1.5], PT('b', 'd', 'c', 'd', cog), .1, seed=7, mirror=False)
    BX(a, 'armorBody', [-2.4, 14.4, 4.3], [4.8, 4.8, 1], PT('c', 'd', 'a', 'd', lambda f, x, y, fw, fh: 'a' if f == 'back' and (x, y) == (2, 2) else ('.' if f in ('back', 'front') and x in (0, fw - 1) and y in (0, fh - 1) else None)), .1, seed=8, mirror=False)
    for k, (y, hh, ww) in enumerate(((22, 2.5, 7), (20.2, 1.8, 7))):
        BX(a, 'armorRightArm', [x0 - 1.0, y, -3], [6, hh, 6], PT('b', 'd', 'd', 'c', lambda f, x, y_, fw, fh: '.' if y_ == 0 and x % 2 == 0 and f != 'top' and k == 0 else None), .1, [0, 0, 3 + k * 4], [-5, 24, 0], seed=9 + k)
    BX(a, 'armorRightArm', [x0 - .6, 24.0, -2], [2, 1.5, 4], PT('s', 'd', 'd'), .05, [0, 0, 6], [-5, 24, 0], seed=11)
    BX(a, 'armorRightArm', [x0, 12, -2], [4, 6, 4], PT('c', 'd', 'd', 'c', lambda f, x, y, fw, fh: 's' if f == 'front' and (x, y) == (2, 2) else None), .45, seed=12)
    BX(a, 'armorRightArm', [x0 - .3, 17.6, -2.3], [4.6, 1, 4.6], PT('b', None, 'd'), .1, seed=13)
    BX(a, 'armorRightLeg', [-4.2, 5, -2.2], [4, 6, 4], PT('b', 'd', 'c'), .3, seed=14); BX(a, 'armorRightLeg', [-4.6, 7, -3.2], [3.4, 3.4, 1], PT('s', 'd', 'd', None, lambda f, x, y, fw, fh: 'a' if f == 'front' and (x, y) == (1, 1) else None), .1, seed=15)
    BX(a, 'armorRightBoot', [-4, 0, -2], [4, 5, 4], PT('b', 'd', 'c', 'c'), .45, seed=16)
    return a


# ------------------------------------------------------------------------------------------------------------------------ 8. Dawnbreaker
def dawnbreaker():
    """Sunforged Mail (SUN KNIGHT): a gold breastplate with a sun-disc emblem and rays, a long white tabard with an orange sun, gold pauldrons whose edge is a row of ray spikes, an orange cape,
    gold gauntlets, a sun-buckle belt, gold greaves and a small crown of five sun rays (the hair and face stay free)."""
    a = Armour({'g': ramp('#e0b040', 1.1), 'y': ramp('#ffd860', 1.2), 'o': ramp('#e0702a', 1.1), 'w': ramp('#f4efe4', .8), 'b': ramp('#6a4028', 1.1)}, 128)
    x0, w = arm(False)
    sun = lambda f, x, y, fw, fh: ('y' if f == 'front' and (x - 3.5) ** 2 + (y - 3.0) ** 2 <= 2.6 else ('o' if f == 'front' and (x - 3.5) ** 2 + (y - 3.0) ** 2 <= 6 else ('y' if f == 'front' and ((x in (0, 7) and y == 3) or (y in (0, 6) and x in (3, 4))) else None)))
    BX(a, 'armorBody', [-4, 16, -2], [8, 8, 4], PT('g', 'y', 'g', 'y', sun), .55, seed=3)
    BX(a, 'armorBody', [-4, 12.2, -2], [8, 3, 4], PT('b', 'g', 'g', 'b', lambda f, x, y, fw, fh: 'y' if f == 'front' and x in (3, 4) and y == 1 else None), .5, seed=4)
    BX(a, 'armorRightLeg', [-3, 1.5, -3.3], [3, 10, 1], PT('w', 'g', 'g', None, lambda f, x, y, fw, fh: 'o' if f == 'front' and (x + .5 - 3) ** 2 + (y - 3) ** 2 <= 4.5 else ('y' if f == 'front' and (x + .5 - 3) ** 2 + (y - 3) ** 2 <= 8 else None)), .1, seed=5)     # tabard halves ride on the legs (mirrored), so a stride does not push through them
    BX(a, 'armorBody', [-5, 1.5, 2.8], [10, 22, 1], PT('o', 'g', 'g', 'o', lambda f, x, y, fw, fh: 'y' if f == 'back' and x in (4, 5) and y % 5 == 2 else None), 0, [-4, 0, 0], [0, 24, 3], seed=6, mirror=False)
    for k, (y, rz) in enumerate(((21.4, 6), (19.8, 12))):
        BX(a, 'armorRightArm', [x0 - 1.6 + k * .3, y, -3.4], [7, 2.5, 7], PT('g', 'y', 'y', 'y'), .15, [0, 0, rz], [-5, 24, 0], seed=7 + k)
    BX(a, 'armorRightArm', [x0 + .4, 24.0, -1.6], [3, 1, 3.2], PT('y', None, 'o', 'y'), .1, seed=9)                       # one flat sun-ray crest on each shoulder (spikes read as fingers)
    BX(a, 'armorRightArm', [x0, 12, -2], [4, 6, 4], PT('g', 'y', 'y', 'g', lambda f, x, y, fw, fh: 'o' if f == 'front' and (x, y) == (1, 2) else None), .45, seed=13)
    BX(a, 'armorRightArm', [x0 - .4, 17.4, -2.4], [5, 1, 5], PT('y', None, 'y'), .1, seed=14)
    BX(a, 'armorRightLeg', [-4.2, 5, -2.2], [4, 6, 4], PT('g', 'y', 'y'), .3, seed=15); BX(a, 'armorRightLeg', [-5.2, 8, -3], [1, 4, 6], PT('g', 'y', 'y'), .1, [0, 0, 10], [-5, 12, 0], seed=16)
    BX(a, 'armorRightBoot', [-4, 0, -2], [4, 5, 4], PT('b', 'g', 'g', 'b'), .45, seed=17); BX(a, 'armorRightBoot', [-4.4, 5, -2.4], [4.8, 1, 4.8], PT('g', None, 'g'), .1, seed=18)
    BX(a, 'armorHead', [-4, 30.6, -4], [8, 1, 8], PT('y', None, 'y', 'y'), .55, seed=19, mirror=False)
    for k, x in enumerate((-3, -1.5, 0, 1.5, 3)): BX(a, 'armorHead', [x - .5, 31.6, -4.5], [1, 2 + (k == 2), 1], PT('y', None, 'y'), 0, [0, 0, (k - 2) * 14], [x, 31.6, -4], seed=20 + k, mirror=False)
    return a


DESIGNS = {'stonehide': stonehide, 'cinder_sage': cinder_sage, 'gale_lancer': gale_lancer, 'aurora_maid': aurora_maid, 'void_fletcher': void_fletcher, 'war_doll': war_doll, 'clockwork': clockwork, 'dawnbreaker': dawnbreaker}


def count_boxes(a): return sum(len(v) for k, v in a.cubes.items() if k.startswith('armorRight') or k in ('armorHead', 'armorBody')) + sum(len(a.cubes[k]) for k in a.cubes if k.startswith('armorLeft') and not any(c.get('mirror') for c in a.cubes[k]))


def preview(cid, a):
    d = os.path.join(ND, cid); a.save(os.path.join(d, 'armour'))
    sk = Image.open(os.path.join(d, 'base_skin.png')); q = skin_quads(sk, cid in SLIM); hair = os.path.join(d, 'base_hair.geo.json')
    if os.path.exists(hair): q = q + geo_quads(hair, Image.open(os.path.join(d, 'base_hair.png')))
    turnaround(q + geo_quads(os.path.join(d, 'armour.geo.json'), a.img), 10, size=(30, 40), center=(0, 18, 0)).save(os.path.join(d, 'armour_preview.png'))
    turnaround(q, 10, size=(30, 40), center=(0, 18, 0)).save(os.path.join(d, 'armour_without.png'))
    print(cid, 'ok', 'boxes', count_boxes(a))


# ---- swung pose: right arm back / left arm forward / right leg forward / left leg back, so the armour can be checked for boxes passing through each other (guide rule 6)
PIVOT = {'arm_r': (-5, 22, 0), 'arm_l': (5, 22, 0), 'leg_r': (-2, 12, 0), 'leg_l': (2, 12, 0)}
SWING = {'arm_r': -40, 'arm_l': 40, 'leg_r': 32, 'leg_l': -32}      # degrees of forward pitch (negative = backwards)


def _rx(deg):
    t = np.radians(deg); c, sn = np.cos(t), np.sin(t); return np.array([[1, 0, 0], [0, c, -sn], [0, sn, c]])


def _swing(quads, limb):
    R, pv = _rx(SWING[limb]), np.array(PIVOT[limb], float)
    return [(R @ (np.array(P, float) - pv) + pv, R @ np.array(U, float), R @ np.array(V, float), R @ np.array(N, float), tex, uv) for P, U, V, N, tex, uv in quads]


def _limb_of_point(P, U, V):
    c = np.array(P, float) + (np.array(U, float) + np.array(V, float)) / 2
    if c[1] < 12.2: return 'leg_r' if c[0] < 0 else 'leg_l'
    if 12 <= c[1] <= 24.5 and abs(c[0]) > 4.3: return 'arm_r' if c[0] < 0 else 'arm_l'
    return None


def swung_quads(cid, a):
    d = os.path.join(ND, cid); base = skin_quads(Image.open(os.path.join(d, 'base_skin.png')), cid in SLIM); fixed, groups = [], {k: [] for k in PIVOT}
    for q in base:
        l = _limb_of_point(q[0], q[1], q[2]); (groups[l] if l else fixed).append(q)
    hair = os.path.join(d, 'base_hair.geo.json')
    if os.path.exists(hair): fixed += geo_quads(hair, Image.open(os.path.join(d, 'base_hair.png')))
    geo = os.path.join(d, 'armour.geo.json'); names = [b['name'] for b in json.load(open(geo))['minecraft:geometry'][0]['bones']]
    keyed = {'arm_r': ('RightArm',), 'arm_l': ('LeftArm',), 'leg_r': ('RightLeg', 'RightBoot'), 'leg_l': ('LeftLeg', 'LeftBoot')}
    moving = [n for n in names if any(w in n for ws in keyed.values() for w in ws)]
    fixed += geo_quads(geo, a.img, skip=set(moving))
    for limb, ws in keyed.items():
        groups[limb] += geo_quads(geo, a.img, skip=set(n for n in names if not any(w in n for w in ws)))
    out = list(fixed)
    for limb, qs in groups.items(): out += _swing(qs, limb)
    return out


def swing_preview(cid, a):
    d = os.path.join(ND, cid)
    turnaround(swung_quads(cid, a), 10, yaws=(0, 35, 90, 145), size=(30, 40), center=(0, 18, 0)).save(os.path.join(d, 'armour_swing.png')); print(cid, 'swing ok')


if __name__ == '__main__':
    for cid in ([x for x in sys.argv[1:] if x != '--swing'] or list(DESIGNS)):
        a = DESIGNS[cid](); preview(cid, a); swing_preview(cid, a)
