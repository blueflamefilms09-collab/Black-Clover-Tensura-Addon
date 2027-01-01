"""Ravenshot's bow "Twin Omen": a tall black recurve whose two tips are raven heads (PREVIEW, nothing goes into src/). Modelled in Blender as a Python module (bpy), not by hand in the Blender window.
  <python with bpy, numpy, pillow> -B make_bow.py [other out folder]
The mesh helpers and the export are the ones of ../../_archers/make_bows.py (read, not changed); limbs, ravens, thorns and grip are new.
Mesh space: y along the bow, +x = AWAY from the archer, string on -x, 0 0 0 = the middle of the grip and the line of the arrow.
Output: twin_omen.txt (strung), _nock (arrow laid on), _pull1 / _pull2 / _pull3 = _full (drawn), .png, _glow.png, .blend, .glb"""
import math, os, shutil, sys
sys.dont_write_bytecode = True
import bpy  # first: it brings mathutils
from mathutils import Vector
HERE = os.path.dirname(os.path.abspath(__file__)); ARCH = os.path.abspath(os.path.join(HERE, "..", "..", "_archers", "make_bows.py"))
M = {"__name__": "archers", "__file__": ARCH}; exec(compile(open(ARCH, encoding="utf8").read(), ARCH, "exec"), M); K, TMP = M["K"], M["TMP"]
bl, np, material, tag, box, rect, octa, halo, aura_path, ramp_chart = (M[n] for n in ("bl", "np", "material", "tag", "box", "rect", "octa", "halo", "aura_path", "ramp_chart")); up, lay, feather, along, stone, metal, mirrored = (M[n] for n in ("up", "lay", "feather", "along", "stone", "metal", "mirrored"))
M["NOCK"] = NOCK = 30.0; STRING, HORN = M["STRING"], M["HORN"]; K["AURA"].update(omen=(150, 84, 255))                 # taller than the other bows; the string's place and the draw length stay the same
LIMB = [(1.4, 8.0), (4.4, 12.5), (5.4, 18.0), (3.4, 24.0), (-2.2, 28.4), (-7.0, 31.2), (-8.4, 34.6), (-5.8, 37.6)]

def twin_omen():
    def lacquer_(P, n, d, s): return .9 * ((np.floor(P[..., 1] * .5 + P[..., 0]) % 7) == 0) - .3
    black = material("lacquer", ("0f0b18", "1a1426", "2a203a", "43325c", "6a5290"), lacquer_, edge=.9, grain=.35)
    gold = metal("gold", ("5e3a14", "9a6a24", "d8a850", "f2d07a", "fff0b8")); horn = material("beak", ("15111c", "2b2436", "4a4058", "7a6c8c", "b0a2c0"), edge=.7, grain=.3)
    lit = material("lit", ("f0c860", "ffdc88", "ffeab0", "fff6da", "ffffff"), lambda P, n, d, s: .8 * (d > .9), glow=.7, edge=0)
    violet = material("violet", ("5a24a8", "8a45e0", "b478ff", "dcb8ff", "ffffff"), glow=.55); eye = material("eye", ("a860ff", "cc98ff", "f0dcff"), glow=1., edge=0)
    wrap = material("wrap", ("22102e", "3a1c4c", "55296e", "7a4296", "d8a850"), lambda P, n, d, s: np.where((np.floor(P[..., 1] + P[..., 2] + 20) % 5) < 1, 1.6, -.3), edge=0, grain=.5)
    def plume(c, r):
        t = c["tt"]; w = t.shape[1]; i = np.where(t < .2, 0, np.where(t < .6, 1, np.where(t < .86, 2, 3)))
        if w > 2: i[:, w // 2] = 0; i[:, 0] = np.minimum(4, i[:, 0] + 1)
        return r[i], np.zeros(t.shape)
    quill = material("plume", ("120d1c", "231a32", "3a2a56", "5b3f8a", "8a66c4"), chart=plume); shaft = material("shaft", ("120d1c", "231a32", "382a4c", "5a4478"), edge=.8, grain=.2)
    path = bl.smooth_path([(x, y, 0) for x, y in LIMB], 2); n = len(path) - 1
    for s in (1, -1):
        P = [Vector((p.x, p.y * s, 0)) for p in path]; tag(bl.sweep("limb", P, octa(1, 1, .22), black, scale=lambda t: (4.6 - 2.3 * t, 4.0 - 1.9 * t), part="limb"), (0, 1, 0), "limb")
        # gold: a rail on the back of the limb, a vein that winds over both faces, thorns that grow out of the rail
        N = K["normals_2d"](path); rail = [Vector((p.x - q.x * (2.3 - 1.1 * i / n), (p.y - q.y * (2.3 - 1.1 * i / n)) * s, 0)) for i, (p, q) in enumerate(zip(path, N))][:n - 2]
        tag(bl.sweep("rail", rail, rect(1, 1), gold, scale=lambda t: (1.1 - .5 * t, 2.4 - 1.3 * t), part="rail"), (0, 1, 0), "limb")
        for z in (1, -1):
            v = [along(path, .62 * i / 16)[0] + N[round(.62 * i / 16 * n)] * (1.15 - .035 * i) * math.sin(i * math.pi / 3.2) for i in range(17)]; tag(bl.sweep("vein", [Vector((p.x, p.y * s, z * (1.95 - .85 * .62 * i / 16))) for i, p in enumerate(v)], rect(.75, .5), gold, part="vein"), (0, 1, 0), "limb")
        for t, L, a in ((.07, 6.4, 46), (.30, 5.2, 34), (.52, 4.2, 30)):
            p, b = along(path, t); q = p + Vector((math.cos(math.radians(b)), -math.sin(math.radians(b)), 0)) * (2.0 - t); lay(bl.loft("thorn", [[Vector((x, y, z_)) for x, z_ in ((-w, -w * .7), (w, -w * .7), (w, w * .7), (-w, w * .7))] for y, w in ((-.8, 1.25), (L * .45, .85), (L, .08))], gold, part="thorn"), s, b + a, q)
        for t in (.07, .30): p, b = along(path, t); [up(stone("gem", (p.x, p.y, z * (2.1 - t)), 1.05, 1.9, violet), s) for z in (1, -1)]
        lay(box("clasp", (0, 0, 0), (4.4, 1.7, 3.8), gold), s, along(path, .60)[1], along(path, .60)[0]); up(box("nock", (STRING + .5, NOCK + .3, 0), (2.6, 1.5, 3.0), gold), s)
        # the raven at the tip: a neck of black feathers, a flat skull, a heavy bent beak that looks at the foe, one violet eye on each side
        sec = lambda x, y, h, w: [Vector((x, y + b * h, a * w)) for a, b in ((-1, -.55), (-.5, -1), (.5, -1), (1, -.55), (1, .55), (.5, 1), (-.5, 1), (-1, .55))]
        up(tag(bl.loft("skull", [sec(-8.6, 37.2, 1.5, 1.3), sec(-6.6, 38.4, 2.8, 2.3), sec(-3.2, 39.0, 2.9, 2.4), sec(-.6, 38.6, 2.0, 1.7)], black, part="raven"), (1, 0, 0)), s)
        B = lambda x, y, h, w: [Vector((x, y - h, -w)), Vector((x, y + h, -w * .7)), Vector((x, y + h, w * .7)), Vector((x, y - h, w))]; up(tag(bl.loft("beak", [B(-1.0, 38.7, 1.6, 1.5), B(2.0, 38.6, 1.35, 1.1), B(4.6, 37.7, .9, .7), B(6.0, 36.4, .25, .2)], horn, part="raven"), (1, 0, 0)), s)
        up(tag(bl.loft("jaw", [B(-1.0, 36.9, .6, 1.2), B(1.8, 36.5, .5, .8), B(3.6, 36.2, .15, .2)], horn, part="raven"), (1, 0, 0)), s); up(box("ring", (-.9, 38.3, 0), (1.0, 4.4, 3.8), gold), s)
        for z in (1, -1): up(box("eye", (-3.0, 39.6, z * 2.35), (1.7, 1.4, .5), eye), s)
        for L, a, z, y in ((8.2, -78, .9, 39.6), (7.2, -104, -.9, 38.4), (6.6, -52, -.5, 40.4)): lay(feather(L, 2.8, quill, "hackle"), s, a, (-5.0, y, z))
        halo("eye_halo", (-3.0, 39.6 * s, 0), 4.2, "omen", .4, planes="z", role="limb"); box("horn", (1.6, HORN * s, 0), (4.8, 2.0, 4.6), gold)
    tag(bl.sweep("grip", [Vector((0, y, 0)) for y in (-HORN, 0, HORN)], octa(4.0, 4.0, .28), wrap, part="grip"))
    M["string_and_arrow"](lit, violet, quill, "omen", shaft); pull = lambda f: M["pull"](f, flex=6.4, tip=NOCK)
    return dict(height=1.2, place="0.92426 0.92426 225.000", gripxyz=(0., 0., 0.), glow="FFFFFF 0.05 0.45 0.80", stages={"_nock": pull(0.), "_pull1": pull(.4), "_pull2": pull(.75), "_pull3": pull(1.), "_full": pull(1.)}, grip=.5)

if __name__ == "__main__":
    out = os.path.abspath(sys.argv[1]) if len(sys.argv) > 1 else HERE; K["DESIGNS"]["twin_omen"] = twin_omen; K["build"]("twin_omen")
    for d in ("mesh", "model"):
        for f in os.listdir(os.path.join(TMP, d)): shutil.move(os.path.join(TMP, d, f), os.path.join(out, f))
    shutil.rmtree(TMP)
