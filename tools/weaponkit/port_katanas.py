"""Puts the katanas of katanas.py into the mod: the sword meshes, and for each one its hip sheath (weapon_meshes/sheath/<id>__saya and __hilt, in BLOCKS with the sheath's mouth at 0,
client/KatanaSheathLayer). The old look must already be in classic_katana: its placement and grip point are kept."""
import os, sys, tempfile
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.dont_write_bytecode = True
from katanas import *
import numpy as np

R = ROOT + '/src/main/resources/assets/anime_multiverse'
MESH, SKIN = R + '/weapon_meshes', R + '/textures/entity/weapon'


def lines_of(path, mouth, k, keep):
    """The quads of a mesh file, moved so that `mouth` is 0 and scaled by k; keep(mean y before moving, layer)."""
    out = []
    for l in open(path).read().split('\n'):
        v = l.split()
        if not v: continue
        if v[0] not in ('q', 'qn'):
            if v[0] in ('glow', 'orient'): out.append(l)
            continue
        n = 5 if v[0] == 'q' else 8                                  # q: x y z u v; qn: plus a normal per corner (kept as it is)
        q = np.array(v[2:2 + 4 * n], float).reshape(4, n)
        if not keep(q[:, 1].mean(), int(v[1])): continue
        q[:, :3] = (q[:, :3] - mouth) * k
        out.append(' '.join([v[0], v[1]] + ['%.5f' % x for x in q.ravel()] + v[2 + 4 * n:]))
    return out


def port(key, S):
    i = ID.get(key, key)
    old = V.load(MESH + '/classic_katana/%s.txt' % i); js = old_of(i)[2]
    sc = V.gl.read_display(A.display(js), "thirdperson_righthand")[2]
    grip = V.grip_of(old, "katana"); length = (1.75 if S.get("long") else 1.57) / (old["place"][3] * sc)
    with tempfile.TemporaryDirectory() as t:
        export(katana(key, S), i, t, old, grip, 24, 200, length=length)
        text = open('%s/%s.txt' % (t, i)).read().replace("# PREVIEW, not in the mod: tools/weaponkit", "# made by tools/weaponkit/port_katanas.py")
        open(MESH + '/%s.txt' % i, 'w').write(text)
        for n in ('', '_glow'): os.replace('%s/%s%s.png' % (t, i, n), SKIN + '/%s%s.png' % (i, n))
        path = shape(key)[0]; tip = path[-1]
        X = lambda y: float(np.interp(y, [p[1] for p in path], [p[0] for p in path]))
        w = Weapon(7)
        dark = S["dark"]; lac = pal("050507", dark, dark, dark)
        wide = max(abs(x - path[0][0]) for x, _ in path) > 12 or key in ("miasma_infused_katana", "shadowsteel_katana")
        w.blade(list(path[:-1]) + [(tip[0] + 1.5, tip[1] + 6)], pts((0, 7.6 if wide else 6.4), (.9, 7 if wide else 5.8), (1, 3)), th=3.2, pal=lac, edge="", hamon=0, seg=30, part="saya")
        fit = metal(S["fit"])
        w.band(54, 5, 14, fit, d=8.4); w.band(78, 5, 14.6, metal(S["dark"]), d=8.8, x=X(78)); w.band(tip[1] - 6, 8, 13.6, fit, d=8.2, x=X(tip[1] - 6))
        export(w, i + '__saya', t, old, grip, 24, 200, length=length)
        f = length / 200; mouth = np.array((grip[0], 56 * f + grip[1] - 24 * f, grip[2])); k = old["place"][3] * sc
        head = ["# made by tools/weaponkit/port_katanas.py: blocks, the sheath's mouth at 0", "place 0 0 0 1 0"]
        saya = lines_of('%s/%s__saya.txt' % (t, i), mouth, k, lambda y, ly: ly == 0)
        hilt = lines_of(MESH + '/%s.txt' % i, mouth, k, lambda y, ly: ly == 0 and y < mouth[1])
        open(MESH + '/sheath/%s__saya.txt' % i, 'w').write('\n'.join(head + saya) + '\n')
        open(MESH + '/sheath/%s__hilt.txt' % i, 'w').write('\n'.join(head + hilt) + '\n')
        os.replace('%s/%s__saya.png' % (t, i), SKIN + '/sheath/%s__saya.png' % i)
    return i


if __name__ == "__main__":
    for key, S in SPEC.items(): print(port(key, S))
