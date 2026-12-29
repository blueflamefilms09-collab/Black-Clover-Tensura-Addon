"""Hip sheaths for the katanas that keep their own sword model (port_katanas.py makes the sheaths of the remade ones): the sheath is fitted to the blade of the mesh the game draws."""
import os, sys, tempfile, json
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.dont_write_bytecode = True
from port_katanas import *

# id -> (lacquer, fittings); the mesh and skin carry the id itself
OTHERS = {"void_origin_katana": ("0A0612", "8A5AD0"), "vassal_katana": ("14141A", "C9A23A"), "vassal_katana__white_tiger_katana": ("D8D8DE", "2A2A32"),
          "vassal_katana__siderite_katana": ("14121E", "7A6ACF"), "shishou_form_katana": ("101014", "C9A23A")}


def make(i, dark, fitting):
    mesh = i
    js = R + '/models/item/%s.json' % i.split('__')[0]
    old = V.load(MESH + '/%s.txt' % mesh); sc = V.gl.read_display(A.display(js), "thirdperson_righthand")[2]
    ly, P, _, _ = old["quads"]; p = P[ly == 0].reshape(-1, 3); gy = V.grip_of(old, "katana")[1]; top = p[:, 1].max()
    bins = np.arange(gy, top, 2.0)
    def span(y):
        q = p[np.abs(p[:, 1] - y) < 3.0][:, 0]
        return (q.min(), q.max()) if len(q) else (0.0, 0.0)
    near = [y for y in bins if y < gy + .28 * (top - gy)]
    mouth_y = max(near, key=lambda y: span(y)[1] - span(y)[0]) + 4                       # the guard is the widest slice above the grip
    ys = np.linspace(mouth_y, top - 2, 9)
    spans = [span(y) for y in ys]
    half = float(np.median([(b - a) / 2 for a, b in spans])) + 1.6
    mid = [(a + b) / 2 for a, b in spans]
    path = [(float(np.median(mid[max(0, n - 1):n + 2])), float(y)) for n, y in enumerate(ys)]
    X = lambda y: float(np.interp(y, [q[1] for q in path], [q[0] for q in path]))
    w = Weapon(7)
    w.blade(path, pts((0, half + .6), (.9, half), (1, 3)), th=3.2, pal=pal("050507", dark, dark, dark), edge="", hamon=0, seg=30, part="saya")
    f_ = metal(fitting)
    w.band(mouth_y - 2, 5, 2 * half + 2, f_, d=8.4, x=X(mouth_y)); w.band(ys[-1] - 7, 8, 2 * half + 1, f_, d=8.2, x=X(ys[-1] - 7))
    with tempfile.TemporaryDirectory() as t:
        export(w, i + '__saya', t, old, (0, 24, 0), 24, 200, length=200)              # f = 1, no shift: the sheath is built in the sword's own coordinates
        mouth = np.array((X(mouth_y), mouth_y, V.grip_of(old, "katana")[2])); k = old["place"][3] * sc
        head = ["# made by tools/weaponkit/sheath_others.py: blocks, the sheath's mouth at 0", "place 0 0 0 1 0", "orient manual"]
        keep = lambda l: not l.startswith('orient')
        saya = lines_of('%s/%s__saya.txt' % (t, i), mouth, k, lambda y, ly: ly == 0)
        hilt = lines_of(MESH + '/%s.txt' % mesh, mouth, k, lambda y, ly: ly == 0 and y < mouth_y)
        assert hilt and all(l.startswith(('q ', 'qn ', 'orient', 'glow')) for l in hilt), i + ": no hilt quads (a qn mesh?)"
        open(MESH + '/sheath/%s__saya.txt' % i, 'w').write('\n'.join(head + list(filter(keep, saya))) + '\n')
        open(MESH + '/sheath/%s__hilt.txt' % i, 'w').write('\n'.join(head + list(filter(keep, hilt))) + '\n')
        os.replace('%s/%s__saya.png' % (t, i), SKIN + '/sheath/%s__saya.png' % i)


if __name__ == "__main__":
    for i, a in OTHERS.items():
        make(i, *a); print(i)
