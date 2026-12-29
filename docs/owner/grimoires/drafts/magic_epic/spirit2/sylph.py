"""For the film only: the mod's own Sylph in her SMALL form (short hair), in her cast pose, read from its geometry and turned into one stiff figure. Leave wind_sylph.txt and her pictures out of the game: there she is drawn by the mod.
FORM, set by sylph_hair.py only: the powered form as it is, and a proposal for its hair (the same blocks, only turned: back and to her left)."""
import json, numpy as np
from PIL import Image
from mathutils import Matrix, Euler, Vector as V
import math
R = '/home/user/Black-Clover-Tensura-Addon/src/main/resources/assets/anime_multiverse/'; FORM = globals().get('FORM', 'small'); small = FORM == 'small'; kind = 'small' if small else 'powered'
clip = json.load(open(R + f'animations/entity/sylph_{kind}.animation.json'))['animations']['cast' if small else 'powered_cast']['bones']
def key(b, what, d):
    c = clip.get(b, {}).get(what)
    if c is None: return d
    if isinstance(c, dict): c = c[min(c, key=float)]
    if isinstance(c, dict): c = c.get('vector', c.get('post', d))
    return [c] * 3 if isinstance(c, (int, float)) else [float(x) if not isinstance(x, str) else 0 for x in c]
rows = []
for n, ox, oy, w, h in (('sylph_small', 512, 332, 384, 296), ('sylph_small_wings', 512, 664, 320, 164)) if small else (('sylph_powered', 512, 332, 512, 332), ('sylph_powered_wings', 512, 664, 512, 176)):
    im = Image.open(R + f'textures/entity/{n}.png').convert('RGBA'); g = json.load(open(R + f'geo/entity/{n}.geo.json'))['minecraft:geometry'][0]; tw, th = g['description']['texture_width'], g['description']['texture_height']; sheet[oy:oy + h, ox:ox + w] = np.array(im.resize((w, h), Image.BOX))
    M = {}
    for b in g['bones']:
        p = b.get('pivot', [0, 0, 0]); p = V((-p[0], p[1], p[2])); a, c = b.get('rotation', [0, 0, 0]), key(b['name'], 'rotation', [0, 0, 0]); s = key(b['name'], 'scale', [1, 1, 1]); mv = key(b['name'], 'position', [0, 0, 0])
        if FORM == 'fall' and b['name'].startswith('hair'): row, link = int(b['name'][4]), int(b['name'][6]); a = [(-84, -52, -30, 6)[link], 0, 0]; c = [0, 0, (row - 2) * -7 + 16 if link == 0 else (8 if link % 2 else -5)]
        up = M.get(b.get('parent'), Matrix()); r = [a[i] + c[i] for i in range(3)]; ax = -a[0] + c[0]; rot = (Matrix.Rotation(math.radians(r[2]), 4, 'Z') @ Matrix.Rotation(math.radians(-r[1]), 4, 'Y') @ Matrix.Rotation(math.radians(ax), 4, 'X')) @ Matrix.Diagonal((*s, 1)); M[b['name']] = m = up @ Matrix.Translation(p + V((-mv[0], mv[1], mv[2]))) @ rot @ Matrix.Translation(-p)
        if abs(m.determinant()) < 1e-4: continue
        for q in b.get('cubes', []):
            x0, y0, z0 = q['origin']; sx, sy, sz = q['size']; x1, y1, z1 = -x0, y0 + sy, z0 + sz; x0 = x1 - sx; cm = m
            if 'rotation' in q: a = q['rotation']; o = q.get('pivot', [0, 0, 0]); o = V((-o[0], o[1], o[2])); cm = m @ Matrix.Translation(o) @ Matrix.Rotation(math.radians(a[2]), 4, 'Z') @ Matrix.Rotation(math.radians(-a[1]), 4, 'Y') @ Matrix.Rotation(math.radians(-a[0]), 4, 'X') @ Matrix.Translation(-o)
            F = {'north': ((x1, y1, z0), (x0, y1, z0), (x0, y0, z0), (x1, y0, z0)), 'south': ((x0, y1, z1), (x1, y1, z1), (x1, y0, z1), (x0, y0, z1)), 'east': ((x1, y1, z1), (x1, y1, z0), (x1, y0, z0), (x1, y0, z1)), 'west': ((x0, y1, z0), (x0, y1, z1), (x0, y0, z1), (x0, y0, z0)), 'up': ((x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1)), 'down': ((x0, y0, z1), (x1, y0, z1), (x1, y0, z0), (x0, y0, z0))}
            for name, t in q['uv'].items():
                if name not in F or n.endswith('wings') and name == 'south': continue
                (u, v), (du, dv) = t['uv'], t['uv_size']; e = .15; uv = ((u + e, v + e), (u + du - e, v + e), (u + du - e, v + dv - e), (u + e, v + dv - e)); rows.append('q 0 ' + ' '.join('%.3f %.3f %.3f %.5f %.5f' % (-c[0], c[1], -c[2], (ox + a / tw * w) / SIZE, (oy + d / th * h) / SIZE) for c, (a, d) in ((cm @ V(p), k) for p, k in zip(F[name], uv))))
open(OUT + '/wind_sylph.txt', 'w').write('b all -1 0 0 0\n' + '\n'.join(rows) + '\n'); print('sylph', len(rows))
