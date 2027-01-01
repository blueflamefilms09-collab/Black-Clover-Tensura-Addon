"""The Heavenpiercer's bow, "First Feather" (PREVIEW, nothing goes into src/). Modelled in Blender 5.3 as a Python module: python -B make_bow.py  (interpreter with bpy, numpy, pillow)
The mesh helpers, the flat pixel charts and the export are the ones of ../../weapons/veilbow_brokenbond/src_tools/build.py (read, not changed); the bow itself is new.
Mesh space: y along the bow, +x = towards the foe, the string is on -x, the grip is at 0 0 0. Output: heavenpiercer_bow.txt, _pull1..3.txt, .png, _glow.png, .blend, .glb"""
import math, os, shutil, sys, tempfile
sys.dont_write_bytecode = True
import bpy  # first: it brings mathutils
from mathutils import Vector
HERE = os.path.dirname(os.path.abspath(__file__)); SRC = os.path.abspath(os.path.join(HERE, "..", "..", "weapons", "veilbow_brokenbond", "src_tools", "build.py"))
code = open(SRC, encoding="utf8").read()
for a, b in (('{"veilbow": veilbow, "brokenbond": brokenbond}[wid]()', "DESIGNS[wid]()"), ("docs/owner/art/follower_rework/weapons/veilbow_brokenbond/src_tools/build.py", "docs/owner/art/follower_rework/heavenpiercer/weapon/make_bow.py")): assert a in code; code = code.replace(a, b)
K = {"__name__": "kit", "__file__": SRC, "DESIGNS": {}}; exec(compile(code, SRC, "exec"), K); TMP = K["OUT"] = tempfile.mkdtemp(dir=os.environ.get("TMPDIR")); K["BUDGET"] = 2000
bl, np, material, tag, box, rect, octa, grade, halo, aura_path, normals_2d = (K[n] for n in ("bl", "np", "material", "tag", "box", "rect", "octa", "grade", "halo", "aura_path", "normals_2d"))
K["AURA"]["dawn"] = (255, 226, 160)

BRACE, NOCK = 9.5, 28.5                                   # string to grip at rest; height of the string's ends
REST, SIDE = 9.3, -3.4                                    # the arrow lies on top of the fist and beside the riser, not through hand and arm
def bow():
    # ---- skins: the feather of the mantle (bronze root and quill, pale leading edge), black horn, red and black leather, light
    def plume(c, r):
        t = c["tt"]; h, w = t.shape; i = np.full(t.shape, 3)
        if w > 2: i[:, w // 2] = 1; i[:, 0] = 4; i[:, -1] = 2; i[:, 1:w // 2] = np.where(np.arange(h)[:, None] % 5 == 0, 2, 3)      # one quill, a pale leading edge, short barbs
        i = np.where(t < .14, 0, np.where(t < .30, np.minimum(i, 2), np.where(t > .88, 4, i))); i = i if w > 2 else np.where(t > .88, 4, 1 + (t > .3)); return r[i], .22 * (t > .88)
    GOLD = ("7e4a1e", "a96c22", "d99e34", "f3c85a", "fff0b8")
    feather_m = material("plume", GOLD, chart=plume); covert_m = material("covert", ("a96c22", "c98a2c", "f0c050", "ffe08a", "fff8dc"), chart=plume)
    gold = material("gold", ("70401a", "a96c22", "d99e34", "f3c85a", "ffeb9e"), lambda P, n, d, s: .8 * ((np.floor(P[..., 0] + P[..., 1]) % 7) == 0))
    horn = material("horn", ("17121d", "241b29", "362a36", "4b3b45", "66525a"), lambda P, n, d, s: .8 * (n[2] ** 2 > .5) * ((np.floor(P[..., 1]) % 6) == 0), edge=.6, grain=.4)
    bone = material("bone", ("a96c22", "ffeb9e", "fff0b8", "fff6cf", "fffbe6"), lambda P, n, d, s: -.6 * (np.floor(P[..., 1]) % 4 == 0), edge=.6, grain=.3)
    wrap = material("wrap", ("3f0c1e", "650f26", "8e1a2f", "b32b3a", "d99e34"), lambda P, n, d, s: np.where((np.floor(P[..., 1] + P[..., 0] + 20) % 5) < 1, 1.4, -.3), edge=0, grain=.5)
    light = material("light", ("ffd970", "ffeaa6", "fff7da", "ffffff", "ffffff"), lambda P, n, d, s: .8 * (d > .9), glow=.7, edge=0)
    eye = material("eye", ("ffc14a", "ffd970", "fff7da"), glow=.9, edge=0)
    crystal = material("crystal", ("7f9ed4", "a9cbea", "cfe8f6", "effaff", "ffffff"), glow=.25)

    def quill(L, W, m, part, lean=0.):
        """a feather plate that grows along +y: four sections, one side runs on to the point"""
        R = [bl.ring(y * L, rect(w * W, th), ox=o * W) for y, w, th, o in ((0, .7, 1.1, 0), (.22, 1., 1.0, 0), (.80, .96, .8, .02 * lean), (1., .14, .5, .40 * lean))]
        return grade(bl.loft(part, R, m, part=part), lambda p: min(1, max(0, p.y / L)))
    def put(ob, s, ang, at, tilt=0.):
        """ang = degrees the piece leans from +y towards +x; the lower half is the mirror image"""
        bl.move(ob, rot=(0, tilt, 0)); bl.move(ob, rot=(0, 0, -ang))
        if s < 0: bl.move(ob, scale=(1, -1, 1)); bl.outward(ob)
        a = math.radians(ang); bl.move(ob, (at[0], at[1] * s, at[2])); return tag(ob, (math.sin(a), s * math.cos(a), 0), "limb")
    spine = bl.smooth_path([(2.6, 8.8, 0), (4.4, 14.0, 0), (3.2, 19.5, 0), (-.4, 24.5, 0), (-5.4, 28.8, 0), (-10.6, 32.0, 0)], 2); n = len(spine) - 1
    at = lambda t: spine[int(t * n)].lerp(spine[min(n, int(t * n) + 1)], t * n % 1)
    def lean(t): d = at(min(1, t + .05)) - at(max(0, t - .05)); return math.degrees(math.atan2(d.x, d.y))
    for s in (1, -1):
        path = [Vector((p.x, p.y * s, 0)) for p in spine]
        tag(bl.sweep("limb", path, rect(1, 1), horn, scale=lambda t: (4.4 - 2.4 * t, 3.0 - 1.6 * t), part="limb"), (0, 1, 0), "limb")
        inner = [p + Vector((-2.2 + .9 * i / n, 0, 0)) for i, p in enumerate(path)]; tag(bl.sweep("edge", inner[1:], rect(1, 1), gold, scale=lambda t: (.9 - .3 * t, 3.2 - 1.9 * t), part="edge"), (0, 1, 0), "limb")
        # the wing: eight long feathers off the outer side, longer towards the tip, the last one is the point of the bow; two rows of short ones lie over their roots on both faces
        for i, (t, L, W, out) in enumerate(((.04, 9.5, 4.8, 44), (.15, 11.5, 5.0, 38), (.27, 13.5, 5.2, 32), (.40, 15.0, 5.2, 27), (.54, 16.0, 5.0, 22), (.68, 16.5, 4.8, 16), (.82, 16.0, 4.4, 10), (.94, 15.0, 4.0, 3))):
            p = at(t); put(quill(L, W, feather_m, "primary", 1), s, lean(t) + out, (p.x + .5, p.y, (.4, -.4)[i % 2]))
        for z in (1, -1):
            for i, (t, L, W, out) in enumerate(((.02, 7.0, 4.4, 30), (.18, 8.0, 4.6, 25), (.36, 8.5, 4.6, 20), (.55, 8.5, 4.2, 14), (.74, 8.0, 3.6, 8))):
                p = at(t); put(quill(L, W, covert_m, "covert", 1), s, lean(t) + out, (p.x + .2, p.y, z * (1.75 - .7 * t)))
        # the eagle at the end of the riser: neck, skull, brow, hooked beak, an eye of light on both faces, two crest feathers
        neck = [Vector((x, y * s, 0)) for x, y in ((0, 5.5), (.4, 7.6), (1.8, 9.6), (4.2, 11.2))]; tag(bl.sweep("neck", neck, octa(1, 1, .25), gold, scale=lambda t: (3.4 + 1.0 * t, 3.6 + .6 * t), part="riser"), (0, 1, 0))
        box("skull", (6.6, 11.6 * s, 0), (6.0, 5.0, 4.8), gold, rot=(0, 0, -12 * s)); box("brow", (7.8, 14.0 * s, 0), (6.4, 1.4, 5.6), gold, rot=(0, 0, -16 * s))
        beak = [[Vector((x, (y + dy) * s, dz)) for dy, dz in ((-h, -w), (h, -w), (h, w), (-h, w))] for x, y, h, w in ((9.2, 11.2, 1.9, 1.8), (12.0, 10.6, 1.5, 1.4), (14.0, 8.8, 1.3, 1.1), (14.4, 6.8, .7, .8))]; b = bl.loft("beak", beak, bone, part="beak"); bl.outward(b); tag(b, (1, 0, 0))
        for z in (1, -1): box("eye", (8.0, 12.1 * s, z * 2.45), (1.7, 1.3, .5), eye, rot=(0, 0, -16 * s))
        for i, (L, a, z) in enumerate(((7.5, -62, .9), (6.0, -36, -.9))): put(quill(L, 2.6, covert_m, "crest", -1), s, a, (4.8, 13.0, z))["role"] = "static"
        box("cuff", (.2, 5.9 * s, 0), (5.2, 1.6, 5.2), gold)
        tag(bl.gem("nock_gem", 1.2, crystal, (-9.4, NOCK * s, 0), sides=4, depth=1.0, part="nock"), role="limb")
        # the string of light
        q = [Vector((-BRACE, NOCK * s, 0)), Vector((-BRACE, REST, 0))]; tag(bl.sweep("string", q, rect(.6, .6), light, part="string"), (0, 1, 0), "string")
        aura_path("string_aura", [q[0].lerp(q[1], x) for x in (0, .1, .5, 1.)], .2, lambda t: 1.9, "dawn", .55, fade=.1, open_end=True, role="string")
    tag(bl.sweep("grip", [Vector((0, y, 0)) for y in (-5.6, 0, 5.6)], octa(4.0, 4.2, .28), wrap, part="grip"))
    # ---- drawn only: the arrow of white light, a cut crystal for a head, four small feathers of light at the string
    old = set(K["bpy"].data.objects); full = 34.8; ar = [Vector((-BRACE, REST, 0)), Vector((46.0, REST, 0))]
    tag(bl.sweep("arrow", ar, rect(1.3, 1.3), light, part="arrow"), (1, 0, 0), "arrow")
    spear = material("spear", ("ffeaa6", "ffffff", "ffffff"), chart=lambda c, r: (r[np.where(c["d"] < .7, 0, np.where(c["d"] < 1.9, 1, 2))], np.full(c["d"].shape, .45)))
    tag(bl.loft("arrow_head", [[Vector((x, REST + a * w, b * w)) for a, b in ((1, 0), (0, 1), (-1, 0), (0, -1))] for x, w in ((42.5, .5), (46.5, 3.4), (58.5, .15))], spear, part="arrow"), (1, 0, 0), "arrow")
    for turn in (0, 90):
        for sg in (1, -1): f = quill(9.0, 2.6, spear, "arrow_feather", 1); bl.move(f, rot=(0, 0, 90 + 20)); bl.move(f, (-.5, .3, 0)); bl.move(f, scale=(1, sg, 1)); bl.outward(f); bl.move(f, (-BRACE + 8, REST, 0), (turn, 0, 0)); tag(f, (1, 0, 0), "arrow")
    aura_path("arrow_aura", [ar[0].lerp(ar[1], x) for x in (0, .2, .6, 1)], .6, 2.2, "dawn", .5, role="arrow"); halo("head_halo", (49, REST, 0), 6.5, "dawn", .3, role="arrow")
    for o in set(K["bpy"].data.objects) - old: o["pull_only"] = True
    draw, flex, yn = full - BRACE, 7.5, 32.0
    def pull(f):
        def fn(p, role):
            t = min(1.3, abs(p[1]) / yn); bend = -f * flex * t ** 1.8
            if role == "limb": return (p[0] + bend, p[1] * (1 - .07 * f * t), p[2])
            if role == "string": k, tn = min(1., abs((p[1] - REST) / (math.copysign(NOCK, p[1] - REST) - REST))), NOCK / yn; return (p[0] - f * (flex * tn ** 1.8 * k + draw * (1 - k)), p[1] * (1 - .07 * f * tn * k), p[2])
            if role == "arrow": return (p[0] - f * draw, p[1], p[2] + SIDE * (p[0] + BRACE) / (BRACE + f * draw))
            return p
        return fn
    return dict(height=1.2, place="0.92426 0.92426 225.000", gripxyz=(0., 0., 0.), glow="FFFFFF 0.05 0.40 0.70", stages={"_pull1": pull(.4), "_pull2": pull(.75), "_pull3": pull(1.)}, grip=.5)

if __name__ == "__main__":
    W = "heavenpiercer_bow"; K["DESIGNS"][W] = bow; K["build"](W)
    for d in ("mesh", "model"):
        for f in os.listdir(os.path.join(TMP, d)): shutil.copy(os.path.join(TMP, d, f), HERE)
    shutil.rmtree(TMP)
