"""Inventory icons (16x16) of the 28 follower armour items, rendered from the approved armour models (docs/owner/art/npc_armour/<npc>/armour.geo.json + armour.png): each piece is drawn from the front with its own
bones only, cropped, shrunk with a box filter and given a one-pixel dark outline. Replaces the generated silhouettes of make_gacha_armour_item_assets.py (kept in docs/owner/art/npc_armour/item_icons_v1/).
Run from the repo root:  python3 tools/npc_skin_kit/make_gacha_armour_item_icons.py   (needs pillow, numpy)"""
import os, sys, json
import numpy as np
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, '..', '..'))
sys.path.insert(0, HERE)
import skin_render as sr
SETS = [('ember_archmage', 'cinder_regalia'), ('winterfang', 'frost_hunter'), ('hollow_star', 'starweaver_vestments'), ('last_bulwark', 'bastion_plate'),
        ('crimson_sovereign', 'crimson_king'), ('veil_empress', 'imperial_veil'), ('fenrir', 'fenrir_bindings')]
PIECES = [('_hood', ('armorHead',)), ('', ('armorBody', 'armorRightArm', 'armorLeftArm')), ('_leggings', ('armorRightLeg', 'armorLeftLeg')), ('_boots', ('armorRightBoot', 'armorLeftBoot'))]
BG = (255, 0, 255)
OUT = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'anime_multiverse', 'textures', 'item')

def icon(npc, bones, geo=None, png=None):
    geo = geo or os.path.join(ROOT, 'docs', 'owner', 'art', 'npc_armour', npc, 'armour.geo.json')
    img = Image.open(png or os.path.join(ROOT, 'docs', 'owner', 'art', 'npc_armour', npc, 'armour.png'))
    allb = [b['name'] for b in json.load(open(geo))['minecraft:geometry'][0]['bones']]
    q = sr.geo_quads(geo, img, skip=tuple(b for b in allb if b not in bones))
    im = sr.draw(q, yaw=0, pitch=0, scale=20, size=(30, 44), center=(0, 16, 0), bg=BG)
    a = np.asarray(im); mask = ~np.all(a == np.array(BG), axis=2)
    if not mask.any(): return None                      # a piece with no cubes in the approved model (e.g. no leggings on a robe): keep the generated silhouette
    ys, xs = np.where(mask); y0, y1, x0, x1 = ys.min(), ys.max() + 1, xs.min(), xs.max() + 1
    rgba = np.dstack([a, (mask * 255).astype(np.uint8)])[y0:y1, x0:x1]
    c = Image.fromarray(rgba.astype(np.uint8), 'RGBA'); s = 14.0 / max(c.size)
    c = c.resize((max(1, round(c.width * s)), max(1, round(c.height * s))), Image.BOX)
    p = np.array(c); p[..., 3] = np.where(p[..., 3] > 110, 255, 0); c = Image.fromarray(p, 'RGBA')
    out = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); out.paste(c, ((16 - c.width) // 2, (16 - c.height) // 2), c)
    o = np.array(out); al = o[..., 3] > 0; edge = np.zeros_like(al)
    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)): edge |= np.roll(np.roll(al, dx, 1), dy, 0)
    ring = edge & ~al
    o[ring] = (18, 14, 24, 255)
    return Image.fromarray(o, 'RGBA')

if __name__ == '__main__':
    for npc, sid in SETS:
        for suf, bones in PIECES:
            ic = icon(npc, bones)
            if ic is None: print('no cubes, kept:', sid + suf); continue
            ic.save(os.path.join(OUT, sid + suf + '.png'))
    print('done')
