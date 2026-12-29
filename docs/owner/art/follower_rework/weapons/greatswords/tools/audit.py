"""Audit of every greatsword the mod draws today -> ../renders/audit_1..n.png and audit.json. Draws through the katana folder's offline viewer (view.py).

    <python with numpy, pillow, numba> -B audit.py"""
import json, os, re, sys, tempfile
import numpy as np
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "../../katanas/tools"))
sys.dont_write_bytecode = True
import view as V
from importlib.machinery import SourceFileLoader as _L
_k = _L("katana_audit", os.path.join(HERE, "../../katanas/tools/audit.py")).load_module()
display, side = _k.display, _k.side

OUT = os.path.dirname(HERE)
M, S = os.path.join(V.A, "weapon_meshes"), os.path.join(V.A, "textures/entity/weapon")
UP = {i + "_dark" for i in ("djinn_weapon_amon", "djinn_weapon_bael", "djinn_weapon_belial")} | {"rimeheart_greatblade"}      # drawn from up/ by default
VU = {"blackrazor", "elsdocia", "demon_slayer_sword"}                                                                       # drawn from weapon_meshes_vu/ by default
JS = {"shishou_form_greatsword": "shishou_greatsword"}


_load, _put = V.load, V.put
V.grip_of = lambda m, f=V.grip_of: f(m, "greatsword")
_v = np.zeros((32, 32, 4)); _v[..., 3] = 1                                  # stand-in for the renderer's animated demon void: near black with crimson swirls
for _y in range(32):
    for _x in range(32): _v[_y, _x, :3] = np.array((.95, .08, .14)) * max(.12, np.sin(_x * .55 + 2.4 * np.sin(_y * .35)) * .8) ** 1.4


def load(path):
    """view.load plus layer 1, the void quads (position only)."""
    text = open(path).read(); P = []
    if "demon_slayer_sword" in path: text = re.sub(r"(?m)^g (s\d|clover|rags|fragments)\b", "g -", text)          # its blade is four moving shards: put them back together
    with tempfile.NamedTemporaryFile("w", suffix=".txt") as t:
        t.write(text); t.flush(); m = _load(t.name)
    for line in text.split("\n"):
        v = line.split()
        if v and v[0] in ("q", "qn") and v[1] == "1": P.append(np.array(v[2:22], float).reshape(4, 5)[:, :3] if v[0] == "q" else np.array(v[2:34], float).reshape(4, 8)[:, :3])
    m["void"] = np.array(P)
    return m


def _put2(sc, m, skin, X=None, bright=1.0, pulse=1.0):
    P = m.get("void", ())
    if len(P):
        X_ = X or (lambda p, d: p)
        sc.draw(X_(P, False), P[..., :2] * .09 % 1, np.tile((0., 1., 0.), (len(P), 4, 1)), _v, cull=True)
    _put(sc, m, skin, X, bright, pulse)


V.put = _put2


def ids():
    """weapon_classes.json's greatswords + the ones only the grip table knows + Shishou's form."""
    c = json.load(open(os.path.join(V.A, "weapon_classes.json")))["weapons"]
    g = json.load(open(os.path.join(V.A, "weapon_grips.json")))["classOf"]
    out = [k for k, v in c.items() if v == "greatsword"] + [k for k, v in g.items() if v == "greatsword"]
    return sorted(dict.fromkeys(out + ["shishou_form_greatsword"]))


def files(i):
    if i in VU: return os.path.join(V.A, "weapon_meshes_vu", i + ".txt"), os.path.join(V.A, "textures/entity/weapon_vu", i)
    if i in UP: return os.path.join(M, "up", i + ".txt"), os.path.join(S, "up", i)
    return os.path.join(M, i + ".txt"), os.path.join(S, i)


def disp(i): return display(JS.get(i, i))
def scale(i): return V.gl.read_display(disp(i), "thirdperson_righthand")[2]


def measure(i, m):
    ly, P, _, _ = m["quads"]; p = P[ly == 0].reshape(-1, 3); y0, y1 = p[:, 1].min(), p[:, 1].max(); L = y1 - y0
    w, t = [], []
    for f in np.linspace(.45, .8, 12):
        xs, zs = [], []
        for q in P[ly == 0]:
            for a, b in zip(q, np.roll(q, -1, 0)):
                if (a[1] - y0 - f * L) * (b[1] - y0 - f * L) < 0:
                    r = a + (b - a) * (y0 + f * L - a[1]) / (b[1] - a[1]); xs.append(r[0]); zs.append(r[2])
        if xs: w.append(max(xs) - min(xs)); t.append(max(zs) - min(zs))
    k = m["place"][3] * scale(i)
    sk = V.tex(files(i)[1] + ".png")
    return dict(quads=len(ly), glow=int((ly == 2).sum()), blocks=round(float(L * k), 2), blade_w=round(float(np.median(w) * k), 3), blade_t=round(float(np.median(t) * k), 3),
                t_over_w=round(float(np.median(t) / np.median(w)), 2), skin=sk.shape[0], glow_px=int((V.tex(files(i)[1] + "_glow.png")[..., 3] > .05).sum()) if os.path.exists(files(i)[1] + "_glow.png") else 0)


if __name__ == "__main__":
    res, tiles = {}, []
    for i in ids():
        f, sk = files(i)
        if not (os.path.exists(f) and os.path.exists(sk + ".png")): print("NO FILE", i, f); continue
        m = load(f); r = res[i] = measure(i, m); print(i, r, flush=True)
        a = side(m, sk, scale(i), 620, 190, max(2.4, r["blocks"] * 1.1)); b = side(m, sk, scale(i), 620, 70, max(2.4, r["blocks"] * 1.1), edge_on=True, bg=V.DARK)
        tiles.append(V.grid([[V.label(a, i, "%.2f blocks, blade %.2f wide, %.3f thick | %d quads, %d glow" % (r["blocks"], r["blade_w"], r["blade_t"], r["quads"], r["glow"]))], [V.label(b, "OFFLINE RENDER, not in-game", size=9)]], 1))
    json.dump(res, open(os.path.join(OUT, "renders/audit.json"), "w"), indent=1)
    for n, k in enumerate(range(0, len(tiles), 12)):
        V.grid([tiles[j:j + 2] for j in range(k, min(k + 12, len(tiles)), 2)]).save(os.path.join(OUT, "renders/audit_%d.png" % (n + 1)), optimize=True)
