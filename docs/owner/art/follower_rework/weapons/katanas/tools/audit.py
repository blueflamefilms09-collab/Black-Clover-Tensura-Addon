"""Audit of every katana the mod draws today: one sheet (renders/audit_all_katanas.png) and the measurements (renders/audit.json).

Bow: how far the middle of the blade's centre line lies off the chord habaki -> tip, as a share of the blade; + = the EDGE side is convex (a real katana),
- = the edge side is concave (bent the wrong way, like a sickle)."""
import json, os
import numpy as np
import view as V

M, S = os.path.join(V.A, "weapon_meshes"), os.path.join(V.A, "textures/entity/weapon")
# id -> (mesh, skin base, model json id, name); the mesh is the one drawn with default settings (up/ = visual.upgrade)
def e(i, js=None, mesh=None, skin=None, name=None):
    return i, (os.path.join(M, (mesh or i) + ".txt"), os.path.join(S, skin or i), js or i, name or i)
LIST = dict([
    e("demon_slasher_katana"), e("miasma_infused_katana", name="miasma_infused_katana (Yami's Katana)"), e("bloodbound_katana"), e("hakurou_school_practice_katana"), e("selection_hopefuls_bokken"),
    e("katana_of_carnage"), e("katana_of_the_crimson_shogun"), e("shadowsteel_katana"), e("corpse_eater"), e("ilmare_gin_the_starlight_silver"), e("dragon_tooth_blade_red"), e("wavebreaker"),
    e("kusanagi_the_grass_cutter", mesh="up/kusanagi_the_grass_cutter", skin="up/kusanagi_the_grass_cutter"), e("void_origin_katana", mesh="../weapon_meshes_vu/void_origin_katana", skin="../weapon_vu/void_origin_katana"),
    e("hellblaze_the_demon_sin", mesh="up/hellblaze_the_demon_sin__katana", skin="up/hellblaze_the_demon_sin__katana"), e("shishou_form_katana", js="shishou_katana"),
    e("vassal_katana"), *[e("vassal_katana__%s_katana" % k, js="vassal_katana") for k in ("white_tiger", "soul_eater", "siderite", "sakura_stone")],
    e("legendary_sword__wind_king_katana", js="legendary_sword")])


# where the hamon and the fukura show the edge to be on +x (toward the holder) instead of -x (forward)
EDGE_BACK = {"vassal_katana"}


def display(js):
    p = os.path.join(V.A, "models/item", js + ".json")
    return json.load(open(p)) if os.path.exists(p) else {}


def side(m, skin, sc_mul, w=760, h=150, span=2.6, zoom=None, edge_on=False, bg=V.BG, extra=None):
    """The weapon lying on its side: butt left, tip right, edge (mesh -x) down. span = blocks across the picture."""
    ly, P, UV, N = m["quads"]
    k = m["place"][3] * sc_mul
    lo = P[ly == 0].reshape(-1, 3)
    c = np.array([(lo[:, 0].min() + lo[:, 0].max()) / 2, (lo[:, 1].min() + lo[:, 1].max()) / 2, 0]) if zoom is None else np.array([zoom[1], zoom[0], 0])
    T = np.array([[0, 1, 0], [1, 0, 0], [0, 0, -1]], float)
    if edge_on:
        T = np.array([[0, 1, 0], [0, 0, 1], [1, 0, 0]], float)
    X = lambda p, d: p @ T.T if d else ((p - c) * k) @ T.T
    fov = 8; dist = span * h / w / 2 / np.tan(np.radians(fov / 2))
    s = V.Scene(w, h, (0, 0, dist), (0, 0, 0), fov, bg)
    s.zb[:] = 1e9
    V.put(s, m, skin, X)
    if extra: extra(s, X)
    return s.image()


def measure(m):
    ly, P, _, _ = m["quads"]
    p = P[ly == 0].reshape(-1, 3); y0, y1 = p[:, 1].min(), p[:, 1].max(); L = y1 - y0
    c, w, t, side_ = [], [], [], []
    for f in np.linspace(0.36, 0.97, 24):
        y, xs, zs = y0 + f * L, [], []
        for q in P[ly == 0]:
            for a, b in zip(q, np.roll(q, -1, 0)):
                if (a[1] - y) * (b[1] - y) < 0:
                    k = (y - a[1]) / (b[1] - a[1]); r = a + (b - a) * k; xs.append(r[0]); zs.append(r[2])
        if not xs: continue
        if 0.45 < f < 0.8:                                                  # which side the thick part (the ridge, the spine) lies on
            zz = np.array(zs); xx = np.array(xs); side_.append(np.average(xx, weights=np.abs(zz) + 1e-6) - (xx.min() + xx.max()) / 2)
        c.append((y, (min(xs) + max(xs)) / 2)); w.append(max(xs) - min(xs)); t.append(max(zs) - min(zs))
    c = np.array(c); a, b = c[0], c[-1]
    line = a[1] + (c[:, 0] - a[0]) * (b[1] - a[1]) / (b[0] - a[0]); off = c[:, 1] - line
    bow = off[np.abs(off).argmax()] / (b[0] - a[0])
    return dict(quads=int(len(ly)), body=int((ly == 0).sum()), glow=int((ly == 2).sum()), length_mu=round(float(L), 1), width_share="1/%.0f" % (L / np.median(w)),
                t_over_w=round(float(np.median(t) / np.median(w)), 2), bow_pct=round(float(-bow * 100), 2),
                sharp_side="-x" if np.mean(side_) > 0.01 * np.median(w) else "+x" if np.mean(side_) < -0.01 * np.median(w) else "both")


if __name__ == "__main__":
    res, tiles = {}, []
    for i, (mesh, skin, js, name) in LIST.items():
        m = V.load(mesh); d = display(js); s = V.gl.read_display(d, "thirdperson_righthand")[2]
        r = measure(m); r["bow_pct"] *= -1 if i in EDGE_BACK else 1; r["blocks_in_hand"] = round(r["length_mu"] * m["place"][3] * s, 2); res[i] = r
        r["skin"] = V.tex(skin + ".png").shape[0]; r.pop("sharp_side")
        print(i, r, flush=True)
        tiles.append(V.label(side(m, skin, s, span=max(2.3, r["blocks_in_hand"] * 1.08)), name, "blade width %s of length | bow %+.1f%% (%s) | %d quads | %.2f blocks" % (r["width_share"], r["bow_pct"], "right curve, but the edge faces the holder" if i in EDGE_BACK else "edge convex, right" if r["bow_pct"] > 0.3 else "EDGE CONCAVE, wrong way" if r["bow_pct"] < -0.3 else "straight", r["quads"], r["blocks_in_hand"])))
    json.dump(res, open(os.path.join(V.OUT, "renders/audit.json"), "w"), indent=1)
    V.grid([tiles[k:k + 2] for k in range(0, len(tiles), 2)]).save(os.path.join(V.OUT, "renders/audit_all_katanas.png"), optimize=True)
