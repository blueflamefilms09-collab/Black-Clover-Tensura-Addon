"""Why: brings the armour of Yuno's five worn forms (built and unwrapped in Blender, folder magic_epic/spirit) into the mod: copies the figures and cuts the shared sheet down to the parts these figures use. python spirit_forms.py <figures folder> <sheet.png> <resources/assets/anime_multiverse>"""
import sys, os
import numpy as np
from PIL import Image
src, sheet, out = sys.argv[1:4]
A = np.array(Image.open(sheet).convert('RGBA')); H, W = A.shape[:2]; used = np.zeros((H, W), bool)
names = [f'wind_{n}_armour{f}' for n in ('zephyr', 'boreas', 'euros', 'notos', 'saint') for f in ('', '_far')] + ['spirit_crown_half', 'spirit_crown_half_far', 'spirit_crown_ring', 'spirit_crown_ring_far', 'spirit_cross']
for n in names:
    rows = []
    for r in open(f'{src}/{n}.txt').read().split('\n'):
        s = r.split(' ')
        if not r or s[0] == 'b': rows.append(r); continue
        v = [float(x) for x in s[2:]]; u = [v[i * 5 + 3] * W for i in range(4)]; w = [v[i * 5 + 4] * H for i in range(4)]
        x0, x1, y0, y1 = int(max(0, min(u) - 1)), int(min(W, max(u) + 2)), int(max(0, min(w) - 1)), int(min(H, max(w) + 2)); used[y0:y1, x0:x1] = True
        rows.append(r)
    open(f'{out}/paint_figures/{n}.txt', 'w').write('\n'.join(rows)); print(n, sum(1 for r in rows if r and r[0] != 'b'), 'faces')
A[~used] = 0
im = Image.fromarray(A); p = f'{out}/textures/entity/mode/spirit_forms.png'; im.save(p, optimize=True); print('sheet', os.path.getsize(p) // 1024, 'KB')
