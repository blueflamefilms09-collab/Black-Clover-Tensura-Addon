# The Anti-Magic band: a ragged black tongue of spikes, tiling along v; alpha is the height map (core .45, so black stays black).
import numpy as np, sys
from PIL import Image
S = 256; g = np.random.default_rng(7)
u = (np.arange(S) + .5) / S; v = (np.arange(S) + .5) / S
def edge(seed, n):
    """depth of the edge from its side, per row: slanted spikes, long and short"""
    r = np.random.default_rng(seed); b = np.full(S, .27)
    starts = np.sort(r.random(n))
    for k in range(n):
        a = starts[k]; l = r.uniform(.07, .2); h = r.uniform(.12, .26) * (1.0 if k % 3 else .7)
        d = (v - a) % 1.0; m = d < l; b[m] = np.minimum(b[m], .28 - h * (d[m] / l) ** 1.6)      # rises slowly to a point, falls at once
    return np.clip(b + (r.random(S) - .5) * .012, .01, .32)
L, R = edge(3, 15), edge(11, 15)
U, V = np.meshgrid(u, v)
dl = U - L[:, None]; dr = (1 - U) - R[:, None]; d = np.minimum(dl, dr)
a = np.where(d > 0, .30 + .16 * np.clip(d / .09, 0, 1), 0.0)
for k in range(16):                      # torn slits inside, that open first when it fades
    cu, cv, l, w = g.uniform(.22, .78), g.random(), g.uniform(.06, .16), g.uniform(.006, .016); s = g.choice((-1, 1)) * g.uniform(.25, .6)
    dv = ((V - cv + .5) % 1.0) - .5; t = dv / l; across = np.abs(U - cu - s * dv)
    a = np.where((np.abs(t) < 1) & (across < w * (1 - np.abs(t))) & (a > 0), np.minimum(a, .10), a)
out = np.zeros((S, S, 4), np.uint8); out[..., :3] = 255; out[..., 3] = (a * 255).astype(np.uint8)
Image.fromarray(out).save(sys.argv[1])
