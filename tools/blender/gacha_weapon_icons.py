"""Inventory icons (16x16) of the seven gacha weapons: the headless preview's front render of each mesh, cropped, shrunk and keyed on its background.
Run from the repo root after gacha_weapons_export.py:  python3 tools/blender/gacha_weapon_icons.py"""
import os, sys
import numpy as np
from PIL import Image
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
sys.path.insert(0, os.path.join(ROOT, 'tools', 'item_preview'))
import preview_weapons as pw
IDS = ['emberwake_staff', 'rimefang_dagger', 'starless_orrery', 'bastion_aegis', 'sanguine_regalia', 'veilbow', 'brokenbond']
for item in IDS:
    quads, glow = pw.load(item)
    d = os.path.join(pw.ASSETS, 'textures', 'entity', 'weapon')
    skin, gt = pw.tex(os.path.join(d, item + '.png')), pw.tex(os.path.join(d, item + '_glow.png'))
    k = skin.shape[1] / 128.0
    quads = [(ly, np.concatenate([p[:, :3], p[:, 3:5] * k], axis=1), n) for (ly, p, n) in quads]
    allp = np.concatenate([p[:, :3] for (_, p, _) in quads]); lo, hi = allp.min(0), allp.max(0)
    ctr, dist = (lo + hi) / 2, max(1.9, float((hi - lo).max()) * 2.1)
    a = pw.render(quads, skin, gt, glow, pw.view(35, 20, dist=dist, target=ctr))
    img = (np.clip(a, 0, 1) * 255).astype(np.uint8)[..., :3]
    bg = img[2, 2]
    mask = np.abs(img.astype(int) - bg.astype(int)).sum(2) > 14
    ys, xs = np.where(mask); y0, y1, x0, x1 = ys.min(), ys.max() + 1, xs.min(), xs.max() + 1
    rgba = np.dstack([img, (mask * 255).astype(np.uint8)])[y0:y1, x0:x1]
    c = Image.fromarray(rgba, 'RGBA'); s = 15.0 / max(c.size)
    c = c.resize((max(1, round(c.width * s)), max(1, round(c.height * s))), Image.BOX)
    al = np.array(c); al[..., 3] = np.where(al[..., 3] > 100, 255, 0); c = Image.fromarray(al, 'RGBA')
    out = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); out.paste(c, ((16 - c.width) // 2, (16 - c.height) // 2), c)
    out.save(os.path.join(pw.ASSETS, 'textures', 'item', item + '.png')); print(item, c.size)
