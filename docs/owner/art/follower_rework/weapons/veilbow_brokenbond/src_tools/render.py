"""Offline before / after renders of the Veilbow and the Brokenbond. NOT the game: the repo's own software rasteriser (tools/item_preview/preview_weapons.py: z-buffer, cutout skin,
additive glow layer, no bloom) fed with the mesh files, the item models' display blocks, the grip rule and vanilla's arm pose.   python3 -B render.py [views|hand|stages]"""
import json
import math
import os
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont

OUT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
ROOT = os.path.abspath(os.path.join(OUT, *[".."] * 6))
for d in ("weapon_grip", "item_preview", "relics"):
    sys.path.insert(0, os.path.join(ROOT, "tools", d))
import grip_lib as gl  # noqa: E402
import preview_grip as pg  # noqa: E402
import preview_weapons as pw  # noqa: E402
import bow_size  # noqa: E402
from hand_preview import Rx, Ry, Rz, S, T  # noqa: E402

A = pg.ASSETS
BG = np.array([0.135, 0.13, 0.175])
WHO = {"veilbow": "veil_empress", "brokenbond": "fenrir"}


def load(wid, new, stage="", phase=0.0):
    mdir, sdir = (os.path.join(OUT, "mesh"),) * 2 if new else (os.path.join(A, "weapon_meshes"), os.path.join(A, "textures", "entity", "weapon"))
    path = os.path.join(mdir, wid + stage + ".txt")
    place = glow = None
    orbit, quads = {}, []
    for line in open(path):
        v = line.split()
        if not v:
            continue
        if v[0] == "place":
            place = [float(x) for x in v[1:]]
        elif v[0] == "glow":
            glow = (int(v[1], 16), float(v[2]), float(v[3]), float(v[4]))
        elif v[0] == "orbit":
            orbit[int(v[1])] = [float(x) for x in v[2:]]
        elif v[0] == "q":
            ly, pts, n = int(v[1]), np.array([float(x) for x in v[2:22]]).reshape(4, 5), np.array([float(x) for x in v[22:25]])
            if ly > 2:                                                       # WeaponUpgrade.draw: turned about the y axis at its pivot, body then glow
                o = orbit[ly]
                R = Ry(o[7] + o[6] * phase)[:3, :3]
                pts = pts.copy()
                pts[:, :3] = (pts[:, :3] - o[:3]) @ R.T + o[:3]
                quads += [(0, pts, R @ n), (2, pts, R @ n)]
            else:
                quads.append((ly, pts, n))
    skin, gtex = pw.tex(os.path.join(sdir, wid + ".png")), pw.tex(os.path.join(sdir, wid + "_glow.png"))
    k = skin.shape[1] / 128.0
    quads = [(ly, np.concatenate([p[:, :3], p[:, 3:] * k], 1), n) for ly, p, n in quads]
    _, directive, xyz, body = gl.load_mesh(path)
    table = json.load(open(os.path.join(A, "weapon_grips.json")))
    cls = gl.grip_class(wid, gl.classes(), table)
    grip = gl.grip_point(body, cls, gl.classes()["classes"][cls]["grip"], override=(table.get("fractions") or {}).get(wid), directive=directive, explicit=xyz)
    return dict(quads=quads, skin=skin, glow=gtex, tint=glow, place=place, grip=grip[:3], id=wid, length=bow_size.mesh_length(path.replace(stage + ".txt", ".txt") if stage else path))


def scene(groups, cam, size, ss=2, bg=BG):
    """groups: [(quads, skin, glow texture, glow)]; every body first, then every additive layer, as the game's buffers end."""
    n = size * ss
    pw.W = pw.H = n
    img = np.zeros((n, n, 3), np.float32) + bg * (1.15 - 0.35 * np.linspace(0, 1, n)[:, None, None])
    zb = np.full((n, n), np.inf, np.float32)
    l1, l2 = np.array([0.2, 1.0, -0.7]) / 1.237, np.array([-0.2, 1.0, 0.7]) / 1.237
    proj = pg.project_default(n) if not cam[4:] else cam[4](n)
    for layer in (0, 2):
        for quads, skin, gtex, glow in groups:
            if layer == 2 and gtex is None:
                continue
            tint = np.array([1, 1, 1], np.float32) * (glow[3] if glow else 1)
            for ly, pts, nn in quads:
                if ly != layer:
                    continue
                P = proj(pts[:, :3], cam[:4])
                if np.any(P[:, 2] <= 0.01):
                    continue
                a = P[:, 0] * np.roll(P[:, 1], -1) - P[:, 1] * np.roll(P[:, 0], -1)
                if a.sum() > 0:
                    continue
                sh = 0.5 + 0.35 * max(0, nn @ l1) + 0.35 * max(0, nn @ l2)
                for tri in ((0, 1, 2), (0, 2, 3)):
                    pw.raster(img, zb, P[list(tri)], pts[list(tri), 3:5], layer, sh, skin if layer == 0 else gtex, tint)
    img = np.clip(img, 0, 1).reshape(size, ss, size, ss, 3).mean((1, 3))
    return Image.fromarray((img * 255).astype(np.uint8))


FONT = ImageFont.load_default(size=17)


def label(im, s):
    d = ImageDraw.Draw(im)
    d.text((9, 7), s, fill=(236, 232, 244), font=FONT)
    return im


def sheet(rows, name, note="Offline render (software rasteriser), not in-game"):
    w = max(sum(i.width for i in r) for r in rows)
    out = Image.new("RGB", (w, sum(r[0].height for r in rows) + 26), (18, 17, 24))
    y = 0
    for r in rows:
        x = 0
        for i in r:
            out.paste(i, (x, y))
            x += i.width
        y += r[0].height
    ImageDraw.Draw(out).text((9, y + 3), note, fill=(170, 165, 185), font=ImageFont.load_default(size=14))
    out.save(os.path.join(OUT, name), optimize=True)
    print("wrote", name, out.size)


def free(w, yaw, pitch, size, zoom=1.0, ctr=None):
    """The mesh standing upright, in blocks."""
    s = w["place"][3]
    q = [(ly, np.concatenate([p[:, :3] * s, p[:, 3:]], 1), n) for ly, p, n in w["quads"]]
    P = np.concatenate([p[:, :3] for ly, p, _ in q if ly == 0])
    lo, hi = P.min(0), P.max(0)
    c = (lo + hi) / 2 if ctr is None else np.array(ctr) * s
    dist = (float((hi - lo).max()) * 0.62) / math.tan(math.radians(25)) / zoom + 0.15
    return scene([(q, w["skin"], w["glow"], w["tint"])], pg.view_at(c, yaw, pitch, dist), size)


# ================================================================ the figure
def fig(skin, arms, legs=(0, 0), head=(0, 0)):
    """A 64 x 64 player skin on vanilla's boxes (layer space: px, y down, -z front). arms: ((rx, ry, rz) right, left) in degrees. World blocks, y up."""
    out = []
    H = skin.shape[0]

    def part(u, v, x, y, z, w, h, d, piv, M, inflate=0.0):
        a, b = np.array([x, y, z], float) - inflate, np.array([x + w, y + h, z + d], float) + inflate
        c = lambda i, j, k: (a[0] if i == 0 else b[0], a[1] if j == 0 else b[1], a[2] if k == 0 else b[2])          # noqa: E731
        faces = [((0, 0, -1), [(0, 0, 0), (0, 1, 0), (1, 1, 0), (1, 0, 0)], (u + d, v + d, w, h)), ((0, 0, 1), [(1, 0, 1), (1, 1, 1), (0, 1, 1), (0, 0, 1)], (u + 2 * d + w, v + d, w, h)),
                 ((-1, 0, 0), [(0, 0, 1), (0, 1, 1), (0, 1, 0), (0, 0, 0)], (u, v + d, d, h)), ((1, 0, 0), [(1, 0, 0), (1, 1, 0), (1, 1, 1), (1, 0, 1)], (u + d + w, v + d, d, h)),
                 ((0, -1, 0), [(0, 0, 1), (0, 0, 0), (1, 0, 0), (1, 0, 1)], (u + d, v, w, d)), ((0, 1, 0), [(0, 1, 0), (0, 1, 1), (1, 1, 1), (1, 1, 0)], (u + d + w, v, w, d))]
        for n, vs, (uu, vv, ww, hh) in faces:
            p = np.array([c(*q) for q in vs])
            p = (np.c_[p, np.ones(4)] @ (T(*piv) @ M).T)[:, :3]
            uv = np.array([(uu, vv), (uu, vv + hh), (uu + ww, vv + hh), (uu + ww, vv)], float)
            out.append((0, np.c_[world(p), uv], WORLD @ (M[:3, :3] @ np.array(n, float))))
    I = np.eye(4)
    hd = Ry(head[1]) @ Rx(head[0])
    slim = skin[20, 47 + 0, 3] < .1 and skin[52, 47, 3] < .1
    aw = 3 if slim else 4
    arm = lambda r: Rz(r[2]) @ Ry(r[1]) @ Rx(r[0])                             # noqa: E731
    for k, inf in ((0, 0.0), (1, 0.27)):
        part(32 * k, 0, -4, -8, -4, 8, 8, 8, (0, 0, 0), hd, inf * 1.8)
        part(16, 16 + 16 * k, -4, 0, -2, 8, 12, 4, (0, 0, 0), I, inf)
        part(40, 16 + 16 * k, -3 if aw == 4 else -2, -2, -2, aw, 12, 4, (-5, 2, 0), arm(arms[0]), inf)
        part(32 if not k else 48, 48, -1, -2, -2, aw, 12, 4, (5, 2, 0), arm(arms[1]), inf)
        part(0, 16 + 16 * k, -2, 0, -2, 4, 12, 4, (-1.9, 12, 0), Rx(legs[0]), inf)
        part(16 if not k else 0, 48, -2, 0, -2, 4, 12, 4, (1.9, 12, 0), Rx(legs[1]), inf)
    return out


WORLD = np.diag([-1.0, -1.0, 1.0])


def world(p):
    return (p @ WORLD) / 16.0 + [0, 1.5, 0]


def in_hand(w, rot, bigbow=True):
    """The weapon's quads in the right hand of a figure whose right arm is turned by rot, through the item model's own display block, the grip rule and BowSize."""
    model = json.load(open(os.path.join(A, "models", "item", w["id"] + ".json")))
    r, t, sc = gl.read_display(model, "thirdperson_righthand")
    tgt = gl.display_for(model, "thirdperson_righthand")
    shift = np.array(gl.shift_for(w["place"], w["grip"], tgt))
    land = np.array(gl.cube_point(w["place"], *w["grip"])) + shift
    kk = min(bow_size.C["MAX_FACTOR"], max(1.0, bow_size.TIERS["RELIC"][0] / (w["length"] * bow_size.C["TP_SCALE"]))) if w["id"] == "veilbow" else 1.0
    R = np.array(gl.rot_matrix(*r))
    M = S(16) @ T(-5 / 16, 2 / 16, 0) @ Rz(rot[2]) @ Ry(rot[1]) @ Rx(rot[0]) @ Rx(-90) @ Ry(180) @ T(1 / 16, 0.125, -0.625)
    N = pg.rot_to_cube(w["place"])
    out = []
    for ly, pts, n in w["quads"]:
        c = np.array([gl.cube_point(w["place"], *p[:3]) for p in pts]) + shift
        c = land + kk * (c - land)
        h = np.array(t) / 16.0 + (sc * (c - 0.5)) @ R.T
        out.append((ly, np.c_[world((np.c_[h, np.ones(4)] @ M.T)[:, :3]), pts[:, 3:]], WORLD @ (M[:3, :3] / 16 @ R @ N @ n)))
    return out


def first_person(w, size):
    model = json.load(open(os.path.join(A, "models", "item", w["id"] + ".json")))
    disp = gl.read_display(model, "firstperson_righthand")
    tgt = gl.fp_target(disp)
    _, _, _, body = gl.load_mesh(os.path.join(OUT if w["new"] else A, "mesh" if w["new"] else "weapon_meshes", w["id"] + ".txt"))
    sh = np.array(gl.shift_for(w["place"], w["grip"], tgt))
    sh = sh * gl.fp_share(w["place"], gl.body_box(body), tuple(sh), disp, False)
    qh, *_ = pg.hand_frame_quads(w["quads"], w["place"], sh, disp, False, True)
    cam = (np.zeros(3), np.array([0, 0, -1.0]), np.array([1.0, 0, 0]), np.array([0, 1.0, 0]), pg.fp_project)
    return scene([(qh, w["skin"], w["glow"], w["tint"])], cam, size)


REST = ((-18, 0, 0), (2, 0, 0))
AIM = ((-90, -5.7, 0), (-90, 28.6, 0))


def held(w, yaw, pitch, size, arms=REST, target=(0, 0.95, 0), dist=3.1):
    skin = pw.tex(os.path.join(ROOT, "docs", "owner", "art", "npc_skins", WHO[w["id"]], "skin.png"))
    f = fig(skin, arms, (-14, 14))
    return scene([(f, skin, None, None), (in_hand(w, arms[0]), w["skin"], w["glow"], w["tint"])], pg.view_at(np.array(target, float), yaw, pitch, dist), size)


def main(what):
    for wid in WHO:
        old, new = load(wid, False), load(wid, True, phase=20)
        old["new"], new["new"] = False, True
        nm = wid.capitalize()
        if "views" in what:
            rows = []
            for tag, w in (("BEFORE", old), ("AFTER", new)):
                rows.append([label(free(w, y, p, 560), "%s %s, %s" % (nm, tag, s)) for y, p, s in ((0, 0, "front"), (90, 0, "side"), (35, 14, "three-quarter"), (180, 0, "back"))])
            sheet(rows, wid + "_before_after.png")
        if "close" in what:
            v = {"veilbow": ((20, 8, 3.0, (16, 0, 0)), (28, 6, 2.6, (8, 36, 0)), (-30, 10, 2.6, (12, 20, 0))), "brokenbond": ((24, 12, 3.6, (-1, 62, 0)), (14, 8, 2.0, (-20, 82, 0)), (20, 12, 2.0, (-28, -14, 0)))}[wid]
            sheet([[label(free(new, a, b, 640, z, c), nm + " AFTER, close") for a, b, z, c in v]], wid + "_close.png")
        if "hand" in what:
            rows = []
            for tag, w in (("BEFORE", old), ("AFTER", new)):
                r = [label(held(w, y, p, 520), "%s %s, in hand, %s" % (nm, tag, s)) for y, p, s in ((180, 4, "front"), (90, 4, "side"), (140, 10, "three-quarter"))]
                rows.append(r + [label(first_person(w, 520), "%s %s, first person" % (nm, tag))])
            sheet(rows, wid + "_in_hand.png")
        if "stages" in what and wid == "veilbow":
            rows = []
            for tag, isnew in (("BEFORE", False), ("AFTER", True)):
                rows.append([label(held(load(wid, isnew, "_pull%d" % k, 20), 90, 3, 520, AIM, (0, 1.35, -0.6), 2.9), "%s %s, draw stage %d" % (nm, tag, k)) for k in (1, 2, 3)])
                rows[-1].append(label(held(load(wid, isnew, "_pull3", 20), 150, 8, 520, AIM, (0, 1.3, -0.5), 2.9), "%s %s, full draw" % (nm, tag)))
            sheet(rows, "veilbow_draw_stages.png")


if __name__ == "__main__":
    main(sys.argv[1:] or ["views", "close", "hand", "stages"])
