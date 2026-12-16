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
    a.box('armorBody', [-3.5, 17.2, -3.3], [7, 3, 1], {'front': R(7, 3, lambda x, y: 'g' if y == 0 or x in (0, 6) else ('r' if x == 3 else 'k')), 'top': ['ggggggg'], 'left': ['g', 'g', 'k'], 'right': ['g', 'g', 'k'], 'bottom': ['kkkkkkk']}, .1, seed=5)
    a.box('armorBody', [-4, 12.6, -2], [8, 3, 4], {'front': R(8, 3, lambda x, y: 'g' if x in (3, 4) and y in (0, 1) else 'k'), 'back': R(8, 3, lambda x, y: 'k'), 'left': R(4, 3, lambda x, y: 'k'), 'right': R(4, 3, lambda x, y: 'k'), 'top': ['k' * 8] * 4, 'bottom': ['k' * 8] * 4}, .5, seed=6)     # belt with buckle
    # tabard with flame motif + long cape
    tab = R(6, 11, lambda x, y: 'g' if y == 10 else ('g' if x in (0, 5) else ('f' if x in (2, 3) and y % 3 == 1 else ('r' if x in (2, 3) and y == 4 else 'c'))))
    a.box('armorBody', [-3, 1.5, -3.2], [6, 11, 1], {'front': tab, 'back': ['kkkkkk'] * 11, 'left': ['c'] * 11, 'right': ['c'] * 11}, .05, seed=7)
    cape = R(10, 21, lambda x, y: 'g' if y == 20 else ('k' if x in (4, 5) and y > 3 else 'c'))
    a.box('armorBody', [-5, 3, 2.9], [10, 21, 1], {'front': ['k' * 10] * 21, 'back': cape, 'left': ['c'] * 21, 'right': ['c'] * 21}, 0, [-4, 0, 0], [0, 24, 3], seed=8)
    # skirt plates (follow the legs) + hip plates hinged outward
    sk = R(4, 6, lambda x, y: 'g' if y == 5 else ('k' if x == 0 else 'c'))
    a.box('armorRightLeg', [-5.2, 6, -3], [1, 6, 6], {'right': R(6, 6, lambda x, y: 'g' if y in (0, 5) else 'c'), 'left': R(6, 6, lambda x, y: 'k'), 'front': ['g', 'c', 'c', 'c', 'c', 'k'], 'back': ['g', 'c', 'c', 'c', 'c', 'k'], 'top': ['g'] * 6}, .1, [0, 0, 16], [-4.2, 13, 0], seed=3)
    a.box('armorRightLeg', [-4.4, 4.6, -2.9], [4, 6, 1], {'front': sk, 'back': ['kkkk'] * 6, 'left': ['c'] * 6, 'right': ['c'] * 6}, .2, seed=4)
    # pauldrons: three stacked plates + gold horn
    for k, (y, h, w) in enumerate(((20.8, 4, 5), (19.2, 2, 5))):
        a.box('armorRightArm', [-8.6, y, -2.5], [w, h, 5], {f: R(w, h, lambda x, yy: 'g' if yy == h - 1 else 'c') for f in ('front', 'back', 'right')} | {'top': R(5, 5, lambda x, yy: 'g' if x in (0, 4) or yy in (0, 4) else 'c'), 'left': ['c' * 5] * h}, .2 - .05 * k, [0, 0, 8 + 6 * k], [-5, 24, 0], seed=2 + k)
    a.box('armorRightArm', [-8.4, 25, -1], [2, 4, 2], {f: ['g', 'g', 'g', 'g'] and R(2, 4, lambda x, y: 'g') for f in ('front', 'back', 'left', 'right')} | {'top': ['gg', 'gg']}, 0, [0, 0, 24], [-8, 24.6, 0], seed=9)
    # bracers + wrist flare
    a.box('armorRightArm', [-7.9, 12, -2], [4, 5, 4], {f: R(4, 5, lambda x, y: 'g' if y in (0, 4) else 'k') for f in ('front', 'back', 'right', 'left')}, .4, seed=7)
    a.box('armorRightArm', [-8.2, 9.8, -2.3], [5, 2, 5], {f: R(5, 2, lambda x, y: 'g' if y == 1 else 'c') for f in ('front', 'back', 'right', 'left')}, .1, seed=8)
    # boots with crimson cuffs and gold toe
    boot = {'front': ['cccc', 'cggc', 'kkkk', 'kkkk', 'kkkk', 'kkkk', 'gggg'], 'right': ['cccc', 'cggc', 'kkkk', 'kkkk', 'kkkk', 'kkkk', 'gggg'], 'left': ['cccc', 'cggc', 'kkkk', 'kkkk', 'kkkk', 'kkkk', 'gggg'], 'back': ['cccc', 'cggc', 'kkkk', 'kkkk', 'kkkk', 'kkkk', 'gggg'], 'bottom': ['kkkk'] * 4}
    a.box('armorRightBoot', [-4, 0, -2], [4, 7, 4], boot, .45, seed=9)
    # circlet: thin gold band + three points + ruby (the face stays free)
    a.box('armorHead', [-4, 29.4, -4], [8, 1, 8], {f: ['g' * 8] for f in ('front', 'back', 'left', 'right')} | {'top': ['g' * 8] * 8, 'bottom': ['g' * 8] * 8}, .6, seed=3)
    for k, (x, h) in enumerate(((-2.5, 2), (0, 3), (2.5, 2))): a.box('armorHead', [x - .5, 30.4, -4.6], [1, h, 1], {f: ['g'] * h for f in ('front', 'back', 'left', 'right')} | {'top': ['g'], 'bottom': ['g']}, .1, seed=10 + k, mirror=False)
    a.box('armorHead', [-.5, 29.5, -4.9], [1, 1, 1], {f: ['r'] for f in ('front', 'back', 'left', 'right', 'top', 'bottom')}, .1, seed=14, mirror=False)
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
        preview(cid, {'ember_archmage': ember}[cid]()); print(cid, 'ok')
