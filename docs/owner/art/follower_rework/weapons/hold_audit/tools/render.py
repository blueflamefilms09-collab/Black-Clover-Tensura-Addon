"""Contact sheets of held weapons: OFFLINE RENDERS (a software rasteriser, not the game), placed with the very numbers audit.py measured.

    python -B render.py out.png id[=note] ...            three views each: whole figure, close-up of the hand, first person
    python -B render.py --mesh out.png id[=note] ...     the bare mesh as modelled (forward = left) with a cut through the blade at 60 % of its length
    python -B render.py --left out.png id ...            the same as the first, left hand

Needs numpy, pillow, numba. The rasteriser is ../../katanas/tools/view.py. The mannequin has bright hands so it is clear what is in them; vanilla draws no arm in first person, so a ring marks the spot of a sword's hilt."""
import json, math, os, sys, tempfile
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path[:0] = [HERE]
import audit as au                        # noqa: E402
sys.path.insert(0, os.path.join(HERE, "../../katanas/tools"))
import importlib.util                     # noqa: E402
_s = importlib.util.spec_from_file_location("katview", os.path.join(HERE, "../../katanas/tools/view.py")); kv = sys.modules["katview"] = importlib.util.module_from_spec(_s); _s.loader.exec_module(kv)
ha, gl, A = au.ha, au.gl, au.A
D = json.load(open(os.path.join(au.OUT, "audit.json"))); FILES = {f[1]: f for f in au.files()}
FONT = ImageFont.load_default(13); TW, TH = 196, 250


def mannequin():
    a = np.zeros((64, 64, 4), np.uint8); a[:32, :32] = (150, 156, 170, 255); a[16:32] = (92, 100, 122, 255); a[16:32, :16] = (66, 70, 88, 255); a[48:, 16:32] = (66, 70, 88, 255); a[48:, 32:48] = (92, 100, 122, 255)
    a[32:48] = 0; a[29:32, 40:56] = (240, 176, 120, 255); a[61:, 32:48] = (240, 176, 120, 255); a[16:20, 48:52] = (240, 176, 120, 255); a[48:52, 40:44] = (240, 176, 120, 255)
    a[8:16, 8:16] = (176, 182, 196, 255); a[11:13, 9:11] = a[11:13, 13:15] = (30, 34, 48, 255); a[0:32, 32:64][:16] = 0; a[48:, :16] = 0; a[48:, 48:] = 0
    p = os.path.join(tempfile.mkdtemp(), "m.png"); Image.fromarray(a).save(p); return p


SKIN = mannequin()


def skin(i, kind):
    T = os.path.join(A, "textures/entity"); b = gl.STATE_SUFFIX.sub("", i)
    names = {"vu": ["weapon_vu/" + i, "weapon_vu/" + b], "godb": ["weapon/up/" + i], "up": ["weapon/up/" + i, "weapon/up/" + b, "weapon/up/hellblaze_the_demon_sin__katana"]}.get(kind, []) + ["weapon/" + i, "weapon/" + b, "weapon/" + i.split("__")[0]]
    return next(os.path.join(T, n) for n in names if os.path.exists(os.path.join(T, n + ".png")))


def mapping(i, ctx, arm, over=None):
    """Mesh points -> figure pixels (third person) or camera blocks (first person)."""
    r = D[i]; left = ctx.endswith("left"); disp = au.vanilla_display(au.item_json(i)[1])[ha.CTX.index(ctx)]; pl = kv.load(FILES[i][2])["place"] if i in FILES else None
    disp = over or disp                    # another display block than the shipped one (the shields sheet)

    def pts(p):
        s = p.shape; p = p.reshape(-1, 3)
        if r["kind"] == "flat": q = au.flat_hand(i, ha.CTX.index(ctx), p)
        elif r["kind"] == "json": q = ha.to_hand(disp, left, p)
        elif r.get("frame") == "shield": k = r["fit_fp" if ctx.startswith("fp") else "fit"]; q = ha.to_hand(disp, left, p * k[0] + np.array(k[1:]))
        elif r.get("frame") == "worn": q = au.to_glove(i, p, left)
        else:
            v = np.array(r[ctx]["put"]); c = ha.to_cube(pl, p) + v[:3]; q = ha.to_hand(disp, left, v[3:6] + v[6] * (c - v[3:6]))
        if ctx.startswith("fp"): return (q + [-gl.HAND_FP[0] if left else gl.HAND_FP[0], gl.HAND_FP[1], gl.HAND_FP[2]]).reshape(s)
        return au.to_body(q, left, arm).reshape(s) * kv.K
    return pts


def put(sc, i, f):
    if D[i]["kind"] == "flat":
        q, col = au.flat_quads(i); P = f(q); N = np.repeat(np.cross(P[:, 1] - P[:, 0], P[:, 2] - P[:, 1])[:, None], 4, 1)
        for c in np.unique(col, axis=0): k = (col == c).all(1); sc.draw(P[k], np.zeros((k.sum(), 4, 2)), N[k], c[None, None], cull=False)
        return
    if D[i]["kind"] == "json":
        P = f(np.concatenate([q for _, q in au.json_quads(i)])); N = np.repeat(np.cross(P[:, 1] - P[:, 0], P[:, 2] - P[:, 1])[:, None], 4, 1)
        for (n, _), k in zip(au.json_quads(i), range(0, len(P), 6)):
            col = (.75, .6, .3, 1) if "grip" in n or "pommel" in n else (.25, .55, .75, 1)
            sc.draw(P[k:k + 6], np.zeros((6, 4, 2)), N[k:k + 6], np.array([[col]]), cull=False)
        return
    m = kv.load(FILES[i][2]); ly, P, UV, _ = m["quads"]; Q = f(P); N = np.repeat(np.cross(Q[:, 2] - Q[:, 0], Q[:, 3] - Q[:, 1])[:, None], 4, 1)
    m2 = dict(m, quads=(ly, Q, UV, N)); kv.put(sc, m2, skin(i, FILES[i][3]), pulse=.75)


def third(i, left=False):
    arm = 90 if "_pull" in i or i.endswith("_charged") else 18; f = mapping(i, "tp_left" if left else "tp_right", arm)
    src = au.flat_quads(i)[0] if D[i]["kind"] == "flat" else np.concatenate([q for _, q in au.json_quads(i)]) if D[i]["kind"] == "json" else kv.load(FILES[i][2])["quads"][1]
    W = f(src).reshape(-1, 3); W = np.concatenate([W, [[.25, 1.8, 0], [-.25, 0, 0]]]); c = (W.min(0) + W.max(0)) / 2; ext = float(np.linalg.norm(np.ptp(W, axis=0))); sx = -1 if left else 1
    hand = np.array([sx * 6.0, 22 - 10 * math.cos(math.radians(arm)) - 2 * math.sin(math.radians(arm)), -10 * math.sin(math.radians(arm)) - 1]) * kv.K; out = []
    for eye, tgt, fov in ((c + np.array([sx * .86, .2, -.5]) * ext * 1.9, c, 34), (hand + np.array([sx * 1.5, .45, -.75]), hand, 38)):
        sc = kv.Scene(TW, TH, eye, tgt, fov); fig(sc, arm, left); put(sc, i, f); out.append(sc.image())
    return out


def fig(sc, arm, left):
    if left:                                   # mirror the figure: the raised arm on -x
        d = sc.draw; sc.draw = lambda P, UV, N, t, **k: d(P * [-1, 1, 1], UV, N * [-1, 1, 1], t, **k); kv.figure(sc, SKIN, arm=arm, out=0); sc.draw = d
    else: kv.figure(sc, SKIN, arm=arm, out=0)


def first(i, left=False, over=None):
    w, h = 340, 191; sc = kv.Scene(w, h, (0, 0, 0), (0, 0, -1), 70)            # 16:9, the default field of view
    if D[i].get("frame") != "worn": put(sc, i, mapping(i, "fp_left" if left else "fp_right", 0, over))
    im = sc.image(); d = ImageDraw.Draw(im); k = h / 2; x, y = w / 2 + (-1 if left else 1) * .69 * 1.778 * k, h - 4; d.ellipse((x - 9, y - 9, x + 9, y + 9), outline=(255, 70, 60), width=2); d.line((w / 2 - 5, k, w / 2 + 5, k), fill=(230,) * 3); d.line((w / 2, k - 5, w / 2, k + 5), fill=(230,) * 3)
    return im


def shield_views(i):
    """First person, right hand: as shipped (lowered), with the proposed values, and raised as shipped."""
    c = 2; low = au.vanilla_display(au.item_json(i)[1])[c]; up = au.vanilla_display(au.jsn(D[i]["item"] + "_blocking") or au.item_json(i)[1])[c]
    return [first(i, over=o) for o in (low, (low[0], (low[1][0], D[i]["own"]["y"][0], -10), low[2]), up)]


def mesh_view(i):
    m = kv.load(FILES[i][2]); ly, P, UV, N = m["quads"]; b = P[ly == 0].reshape(-1, 3); lo, hi = b.min(0), b.max(0); L = hi[1] - lo[1]; c = (lo + hi) / 2; out = []
    for t, w, ext in (((c[0], c[1]), 230, L * 1.08), ((c[0], lo[1] + .72 * L), 230, L * .5)):
        sc = kv.Scene(w, 420, (t[0], t[1], ext * 6), (t[0], t[1], 0), 2 * math.degrees(math.atan(1 / 12))); s2 = dict(m, quads=(ly, P, UV, N)); kv.put(sc, s2, skin(i, FILES[i][3]), pulse=.4); out.append(sc.image())
    cut = Image.new("RGB", (150, 420), (26, 28, 38)); d = ImageDraw.Draw(cut); s = au.load(FILES[i][2])
    for n, f in enumerate((.45, .6, .75)):
        y = lo[1] + f * L; a, e = s["body"], np.roll(s["body"], -1, 1); ax = (a[..., 1] - y) * (e[..., 1] - y) < 0; seg = []
        t = (y - a[..., 1]) / np.where(np.abs(e[..., 1] - a[..., 1]) < 1e-9, 1, e[..., 1] - a[..., 1]); p = a + (e - a) * t[..., None]
        for q in range(len(a)):
            if ax[q].sum() == 2: seg.append(p[q][ax[q]])
        if not seg: continue
        g = np.array(seg); w = np.ptp(g[..., 0]) or 1; k = 120 / max(w, np.ptp(g[..., 2])); mx, mz = (g[..., 0].min() + g[..., 0].max()) / 2, (g[..., 2].min() + g[..., 2].max()) / 2; cy = 330 - n * 125
        for u, v in g: d.line([75 + (u[0] - mx) * k, cy + (u[2] - mz) * k, 75 + (v[0] - mx) * k, cy + (v[2] - mz) * k], fill=(255, 214, 140), width=2)
        d.text((4, cy + 44), "cut at %d%%" % (f * 100), font=FONT, fill=(200,) * 3)
    d.text((4, 2), "< forward", font=FONT, fill=(120, 220, 255))
    return out + [cut]


def cell(ims, name, note):
    c = kv.grid([ims], 2); o = Image.new("RGB", (c.width, c.height + 40), (18, 20, 28)); o.paste(c, (0, 40)); d = ImageDraw.Draw(o)
    d.text((5, 3), name, font=ImageFont.load_default(15), fill=(255, 255, 255)); d.text((5, 22), note, font=FONT, fill=(255, 190, 110)); return o


def sheet(path, title, items, mode="", cols=2):
    cells = []
    for it in items:
        i, _, note = it.partition("="); cells.append(cell(mesh_view(i) if mode == "mesh" else shield_views(i) if mode == "shield" else third(i, mode == "left") + [first(i, mode == "left")], i, note))
    g = kv.grid([cells[k:k + cols] for k in range(0, len(cells), cols)], 8); o = Image.new("RGB", (g.width, g.height + 46), (10, 11, 16)); o.paste(g, (0, 46)); d = ImageDraw.Draw(o)
    d.text((8, 4), title, font=ImageFont.load_default(18), fill=(255, 255, 255))
    d.text((8, 26), "Offline render, not in-game. " + ("Left: whole weapon, middle: blade, right: cuts." if mode == "mesh" else "First person, right hand: lowered as shipped / lowered with the proposed values / raised as shipped." if mode == "shield" else "Whole figure / close-up of the hand / first person (red ring = where a sword's hilt sits, vanilla draws no arm)."), font=FONT, fill=(170, 176, 190)); o.save(path, optimize=True); print(path, o.size)


if __name__ == "__main__":
    v = sys.argv[1:]; mode = v.pop(0)[2:] if v[0].startswith("--") else ""; sheet(v[0], os.path.basename(v[0])[:-4].replace("_", " "), v[1:], mode, 3 if mode == "mesh" else 2)
