import sys, numpy as np
sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
from spell_lib import *
import spell_lib as L
for k, c in {'mcgrass': '3F6B28 4E8231 5F9A3A 72B247 8BC95C', 'mcdirt': '4A2F1C 62402A 7A5234 93663F AD7E52', 'mcstone': '4E4E52 66666A 7D7D80 949496 AEAEAE', 'mcbark': '2E1F10 442F19 5A4023 6E512D 86663A',
             'mcend': '7A5E34 96753F AE8C4E C4A462 DABD7A', 'mcleaf': '173814 24541C 327026 438C30 5EAA3E', 'mcplank': '6A5030 82643B 9C7C49 B49258 C9A86C'}.items():
    R[k] = np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in c.split()], float)
base = L.paint
def mc(f, light):
    """Minecraft-like pixel block faces: coarse speckle in the ramp, a little baked light"""
    if not f['mat'].startswith('mc'): return base(f, light)
    h, w = light.shape; g = L.seed(f['id']); m, art = f['mat'], f['art']; y, x = np.mgrid[0:h, 0:w]; ramp = R[m]
    v = g.integers(0, 5, (h // 2 + 1, w // 2 + 1)).repeat(2, 0).repeat(2, 1)[:h, :w].astype(float)
    if art == 'cobble':
        cell = g.integers(0, 4, (h // 4 + 1, w // 4 + 1)).repeat(4, 0).repeat(4, 1)[:h, :w]; v = cell + .0 + 1.0 * ((x % 5 > 0) & (y % 4 > 0)) - 1.6 * ((x % 5 == 0) | (y % 4 == 0)) * (g.random((h, w)) < .75)
    if art == 'bark': v = 1 + 2.2 * (x % 4 > 1) + g.integers(-1, 2, (h, w))
    if art == 'rings': r = np.maximum(abs(x - (w - 1) / 2), abs(y - (h - 1) / 2)); v = 1.0 + 2.0 * (r.astype(int) % 3 == 0) + g.integers(0, 2, (h, w)) - 1.0 * (r > w / 2 - 2)
    if art == 'plank': v = 3 - 3 * (y % 4 == 3) + g.integers(-1, 2, (h, w)) - 2 * ((x % 9 == 0) & (y % 4 < 3))
    if art == 'leaf': v = g.integers(0, 5, (h, w)).astype(float); v[g.random((h, w)) < .18] = 0
    v = np.clip(np.round(v + (light - .62) * 2.6), 0, 4).astype(int)
    out = ramp[v].copy()
    if art == 'side':
        drop = g.integers(2, 6, w); top = y < drop[None, :]; out[top] = R['mcgrass'][v][top]
    return out.clip(0, 255).astype(np.uint8)
L.paint = mc

model('vortex_debris')
def cube(n, mat, art=None, topmat=None, topart=None):
    j = bone(n, -1, 0, 0, 0); before = len(L.F); box(j, 0, -4, 0, 8, 8, 8, mat, art=art)
    if topmat:
        for f in L.F[before:]:
            if f['side'] in ('top', 'bottom'): f['mat'] = topmat; f['art'] = topart
cube('grass', 'mcdirt', 'side'); 
for f in L.F[-6:]:
    if f['side'] == 'top': f['mat'] = 'mcgrass'; f['art'] = None
    if f['side'] == 'bottom': f['art'] = None
cube('dirt', 'mcdirt')
cube('cobble', 'mcstone', 'cobble')
cube('log', 'mcbark', 'bark', 'mcend', 'rings')
cube('leaves', 'mcleaf', 'leaf')
cube('plank', 'mcplank', 'plank')
finish(sys.argv[1], 'magic_kit_draft', 512)

import subprocess; subprocess.run([sys.executable, __file__.replace('models.py', 'water_tiles.py'), sys.argv[1] + '/tex/magic_kit_draft.png'])
