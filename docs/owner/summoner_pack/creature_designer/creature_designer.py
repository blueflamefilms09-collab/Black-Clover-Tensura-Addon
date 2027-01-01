"""Creature model designer: one small JSON design -> GeckoLib model, texture, glow texture, 4 animations and a preview picture.
  python creature_designer.py designs/hatch.json [more.json ...] --out out
Needs only: pip install pillow numpy   (a tool for the computer, it never goes into the jar)
Plans: insect, bird, beast, serpent, fish, turtle, plant, golem, jelly; dragon and person are in big_plans.py. See CREATURE_GUIDE.md."""
import argparse, colorsys, glob, json, math, os, re, sys, zlib
import numpy as np
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from skin_render import draw, faces, geo_quads, rot
from big_plans import Big

DENS = 2  # texture pixels per model unit
FACE = {"front": "north", "back": "south", "right": "east", "left": "west", "top": "up", "bottom": "down"}


# ---------- colour ----------
def ramp(hexcol, n=6):
    """dark -> light; shadows turn towards violet, lights towards yellow (same rule as 01_SKINS.md)."""
    hx = hexcol.lstrip("#"); h, l, s = colorsys.rgb_to_hls(*[int(hx[i:i + 2], 16) / 255 for i in (0, 2, 4)]); out = []
    for i in range(n):
        t = i / (n - 1) - .5; d = (((.72 if t < 0 else .13) - h + .5) % 1) - .5
        L = l * (1 + 1.15 * t) if t < 0 else l + (1 - l) * t * .95
        out.append([int(255 * c) for c in colorsys.hls_to_rgb((h + d * abs(t) * .22) % 1, min(.97, max(.03, L)), min(1, s * (1 - .25 * t)))])
    return np.array(out)


# ---------- surface patterns: brightness offset per pixel ----------
def pattern(kind, w, h, rng):
    x, y = np.meshgrid(np.arange(w), np.arange(h)); v = np.zeros((h, w))
    if kind in ("feather", "scale"):
        a, b = (6, 5) if kind == "feather" else (4, 3)
        r = y // b; xx = (x + (r % 2) * a // 2) % a; yy = y % b; edge = (np.abs(xx - (a - 1) / 2) / (a / 2)) ** 2 * (b - 1)
        v = np.where(yy >= b - 1 - edge * .6, -.17, .05); v[(xx == a // 2 - 1) & (yy < b - 2)] += .1
    elif kind == "fur":
        off = rng.integers(0, 5, w); n = (y + off[x]) % 7; v = np.where(n == 0, -.16, np.where(n < 3, .08, 0)); v[x % 5 == 0] -= .05
    elif kind == "chitin":
        v = -.12 * (np.abs(x / max(1, w - 1) - .5) * 2) ** 2 + np.where(y % 9 == 8, -.2, 0) + np.where((y % 9 == 1) & (x > w * .2) & (x < w * .6), .24, 0)
    elif kind == "stone":
        k = max(2, w * h // 90); px, py = rng.uniform(0, w, k), rng.uniform(0, h, k)
        d = np.sqrt((x[..., None] - px) ** 2 + (y[..., None] - py) ** 2); o = np.sort(d, axis=2)
        v = np.where(o[..., 1] - o[..., 0] < .8, -.2, rng.uniform(-.07, .09, k)[np.argmin(d, axis=2)])
    elif kind == "leaf":
        c = np.abs(x - w // 2); v = np.where(c == 0, .18, np.where((y + c) % 5 == 0, -.12, .02))
    elif kind == "bark": v = np.where((x + y // 7) % 4 == 0, -.15, np.where((x + y // 7) % 4 == 1, .08, 0))
    elif kind == "metal": v = np.where(np.abs((x + y) % 14 - 4) < 2, .2, 0) - .04
    elif kind == "cloth": v = .1 * np.sin(x * 1.1 + np.sin(y * .25))
    elif kind == "membrane": v = np.where((x * 2 + y) % 11 == 0, -.17, .03)
    return v


class Model(Big):
    def __init__(s, d):
        s.ramp = ramp; s.dens = d.get("density", DENS)
        s.d, s.id, s.c, s.bones, s.order = d, d["id"], d["colors"], {}, []
        s.rng = np.random.default_rng(zlib.crc32(s.id.encode())); s.bone("root", None, (0, 0, 0))

    def bone(s, n, parent="root", pivot=(0, 0, 0), r=None):
        s.bones[n] = {"name": n, "parent": parent, "pivot": [round(float(p), 2) for p in pivot], "cubes": [], "r": r}; s.order.append(n); return n

    def pat(s, mat, pat): return pat or s.d.get("patterns", {}).get(mat) or (s.d.get("material", "fur") if mat in ("main", "belly") else "plain")

    def limb(s, bone, a, b, w, d, mat="main", pat=None, round_=False, ext=0., mark=None, fn=None):
        """Box from point a to point b. w = left-right, d = thickness. round_ = two crossed boxes, looks 8-sided."""
        a, b = np.array(a, float), np.array(b, float); L = np.linalg.norm(b - a); u = (b - a) / L; a = a - u * ext; L += 2 * ext
        R = [math.degrees(math.asin(max(-1, min(1, u[2])))), 0, -math.degrees(math.atan2(u[0], -u[1]) if abs(u[0]) + abs(u[1]) > 1e-6 else 0)]
        for w2, d2, l2 in ([(w, d * .7, L), (w * .7, d, L - .3)] if round_ and min(w, d) > 2 else [(w, d, L)]):
            s.bones[bone]["cubes"].append(dict(o=[a[0] - w2 / 2, a[1] - L + (L - l2) / 2, a[2] - d2 / 2], s=[w2, l2, d2], p=a, r=R, mat=mat, pat=s.pat(mat, pat), mark=mark, fn=fn))

    def box(s, bone, c, size, mat="main", pat=None, r=(0, 0, 0), mark=None, fn=None):
        c, z = np.array(c, float), np.array(size, float)
        s.bones[bone]["cubes"].append(dict(o=c - z / 2, s=list(z), p=c, r=list(r), mat=mat, pat=s.pat(mat, pat), mark=mark, fn=fn))

    def tube(s, bone, pts, ws, mat="main", mark=None, chain=None, pat=None):
        """Smooth body through points; ws = (width, height) at each point. chain = name: every piece is its own bone (tails, necks)."""
        for i in range(len(pts) - 1):
            if chain: bone = s.bone(f"{chain}{i + 1}", bone, pts[i])
            w, h = (np.array(ws[i], float) + np.array(ws[i + 1], float)) / 2
            s.limb(bone, pts[i], pts[i + 1], w, h, mat, pat, True, min(w, h) * .16, mark)
        return bone

    # ---------- shared parts ----------
    def eyes(s, bone, x, y, z, size=2., side=True, angle=0, pat="eye"):
        for k in (-1, 1): s.box(bone, (k * x, y, z), (.5, size, size * 1.15) if side else (size, size, .5), "eye", pat, (0, 0, 0 if side else k * angle))

    def horn(s, bone, p, kind="curved", n=4, size=2., length=9., k=1, mat="horn"):
        p = np.array(p, float); v = np.array({"curved": (.35, .9, .35), "back": (.3, .35, 1), "up": (.12, 1, .1), "ram": (.8, .5, .7)}[kind], float) * (k, 1, 1)
        for i in range(n):
            q = p + v / np.linalg.norm(v) * length / n; w = size * (1 - i / (n + .6)); s.limb(bone, p, q, w, w, mat, "plain", ext=.15); p = q
            v = v + {"curved": (0, .1, -.45), "back": (0, .3, 0), "up": (0, 0, 0), "ram": (-.25 * k, -.75, -.3)}[kind]

    def bird_wing(s, side, k, root, span, raise_=.35, feathers=9, length=12.):
        """Three bones and layers: arm, long flight feathers, short cover feathers. Never one flat plate."""
        x, y, z = root; A = np.array((k * x, y, z), float); B = A + (k * span * .34, span * raise_ * .55, 1.5); C = B + (k * span * .42, span * raise_ * .25, -1)
        b1 = s.bone("wing_" + side, "body", A); b2 = s.bone(f"wing_{side}_mid", b1, B); b3 = s.bone(f"wing_{side}_tip", b2, C)
        s.limb(b1, A, B, 3.2, 3.2, round_=True, ext=.5); s.limb(b2, B, C, 2.4, 2.4, ext=.4); cov = "accent" if s.c.get("accent") else "main"
        for i in range(feathers):
            t = i / (feathers - 1); seg = t * 1.15
            if seg < .45: P, bn = A + (B - A) * (seg / .45), b1
            elif seg < 1: P, bn = B + (C - B) * ((seg - .45) / .55), b2
            else: P, bn = C + (C - B) * (seg - 1) * .5, b3
            fan = np.array((k * t ** 1.6 * 1.15, -.12 - .1 * t, 1.)); fan /= np.linalg.norm(fan); l = length * (.62 + .55 * t); up = np.array((0, .1 * i, 0)); w = span / feathers * 1.12
            s.limb(bn, P - (0, .35, 0) + up, P - (0, .35, 0) + up + fan * l, w, .5, "dark" if t > .55 else "main", "feather")
            s.limb(bn, P + (0, .5, 0) + up, P + (0, .5, 0) + up + fan * l * .52, w, .5, cov, "feather")

    def bat_wing(s, side, k, root, span, depth=20.):
        x, y, z = root; A = np.array((k * x, y, z), float); B = A + (k * span * .3, span * .3, 2); C = B + (k * span * .12, span * .12, -3)
        b1 = s.bone("wing_" + side, "body", A); b2 = s.bone(f"wing_{side}_mid", b1, B); b3 = s.bone(f"wing_{side}_tip", b2, C)
        s.limb(b1, A, B, 3.2, 3.2, round_=True, ext=.6); s.limb(b2, B, C, 2.4, 2.4, ext=.5); s.horn(b3, C, "up", 2, 1.5, 4, k)
        ends = [C + np.array((k * span * a, span * b, depth * c)) for a, b, c in ((.56, -.1, .1), (.44, -.2, .6), (.2, -.3, .95))] + [A + (k * 2, -3, depth * .75)]
        for i in range(3): s.limb(b3, C, ends[i], 1.2, 1.2, "main", "plain", ext=.2)
        for p, q in ((ends[0], ends[1]), (ends[1], ends[2])):
            for j in range(6):  # thin strips from finger to finger, edge pulled in so it hangs between them
                t = (j + .5) / 6; a, b = C + (p - C) * t, C + (q - C) * t; s.limb(b3, a, b, np.linalg.norm(p - C) / 6 * 1.15, .4, "membrane", "membrane")
        for j in range(7):
            t = (j + .5) / 7; a = A + (C - A) * t; b = ends[3] + (ends[2] - ends[3]) * t; s.limb(b1, a, b + (a - b) * .1 * math.sin(math.pi * t), span * .075, .4, "membrane", "membrane")

    def extras(s):
        for e in s.d.get("extras", []):
            b = e.get("bone", "body"); p = e.get("at", [0, 0, 0]); n = e.get("count", 5); z = e.get("size", 2.); mat = e.get("color", "accent"); k = e["kind"]
            if b not in s.bones: raise SystemExit(f"{s.id}: extra '{k}' uses unknown bone '{b}'. Bones: {', '.join(s.order)}")
            if k == "limb": s.limb(b, e["from"], e["to"], e["w"], e["d"], mat, e.get("pattern"), e.get("round", False), e.get("ext", 0))
            elif k == "box": s.box(b, p, e["box"], mat, e.get("pattern"), e.get("rot", (0, 0, 0)))
            elif k == "horns":
                for q in (-1, 1): s.horn(b, (q * p[0], p[1], p[2]), e.get("shape", "curved"), n, z, e.get("length", 9), q, e.get("color", "horn"))
            elif k == "halo":
                r = e.get("radius", 6); P = [(p[0] + r * math.cos(math.tau * i / 12), p[1], p[2] + r * math.sin(math.tau * i / 12)) for i in range(13)]
                for i in range(12): s.limb(b, P[i], P[i + 1], z * .5, z * .5, mat, "plain", ext=.15)
            elif k == "spikes":  # a row from "at" to "to"
                for i in range(n):
                    t = i / max(1, n - 1); q = np.array(p, float) + (np.array(e["to"], float) - p) * t; g = z * (.6 + .9 * math.sin(math.pi * (.15 + .75 * t)))
                    s.limb(b, q - (0, .8, 0), q + (0, g * 1.5, g * .7), max(.8, g * .5), g, mat, e.get("pattern", "plain"))
            elif k == "crystals":
                for i in range(n): a = math.tau * i / n + .4; s.limb(b, p, np.array(p) + (math.cos(a) * z * 1.6, z * (2.2 + i % 3), math.sin(a) * z * 1.6), z * .8, z * .8, mat, "plain")
            elif k == "orbs":
                r = e.get("radius", 10)
                for i in range(n): a = math.tau * i / n; s.box(b, (p[0] + r * math.cos(a), p[1] + i % 2 * 2, p[2] + r * math.sin(a)), (z, z, z), mat, "plain", (45, 45, 0))
            else: raise SystemExit(f"{s.id}: unknown extra '{k}'")

    # ---------- body plans ----------
    def insect(s, o):
        H = o.get("height", 16); g = o.get("abdomen", 11); L = o.get("length", 18); hd = o.get("head", 7); sp = o.get("span", 24)
        s.bone("body", "root", (0, H, 0)); s.tube("body", [(0, H, -5), (0, H + 1, 0), (0, H, 5)], [(6, 6), (9, 8), (6, 6)]); s.bone("abdomen", "body", (0, H, 5))
        P = [(0, H, 5), (0, H - 1, 5 + L * .25), (0, H - 2.5, 5 + L * .55), (0, H - 5, 5 + L * .82), (0, H - 8, 5 + L)]
        s.tube("abdomen", P, [(5, 5), (g, g * .9), (g * 1.05, g * .95), (g * .7, g * .65), (2, 2)], mark="bands")
        if o.get("stinger", True): s.limb("abdomen", P[-1], (0, H - 13, 6 + L), 1.2, 1.2, "horn", "plain", ext=.4)
        s.bone("head", "body", (0, H + 1, -5)); s.tube("head", [(0, H + 1, -5), (0, H + 1.5, -5 - hd * .5), (0, H, -5 - hd)], [(hd * .8, hd * .8), (hd * 1.15, hd), (hd * .7, hd * .7)])
        s.eyes("head", hd * .55, H + 2.2, -5 - hd * .6, hd * .5, pat="scale"); s.bone("jaw", "head", (0, H - 1, -5 - hd))
        if o.get("ruff"):
            for i in range(10): a = math.tau * i / 10; s.limb("body", (2.5 * math.cos(a), H + 1 + 2.5 * math.sin(a), -4), (6.5 * math.cos(a), H + 1 + 6 * math.sin(a), -2), 3, 1.6, "belly", "fur")
        for side, k in (("r", -1), ("l", 1)):
            s.limb("jaw", (k * 2, H - 1.5, -4.5 - hd), (k * 2.6, H - 3.5, -7.5 - hd), 1.3, 1.3, "horn", "plain"); s.limb("jaw", (k * 2.6, H - 3.5, -7.5 - hd), (k * .8, H - 4.5, -9 - hd), 1, 1, "horn", "plain", ext=.2)
            b = s.bone("antenna_" + side, "head", (k * 2, H + 4, -4 - hd)); A = np.array([(k * 2, H + 4, -4 - hd), (k * 4, H + 9, -6 - hd), (k * 6, H + 10.5, -11 - hd)], float)
            for i in (0, 1): s.limb(b, A[i], A[i + 1], .9, .9, "dark", "plain", ext=.2)
            if o.get("feathery"):
                for i in range(6): q = A[1] + (A[2] - A[1]) * i / 5; s.limb(b, q, q + (k * 2.6, 1.2, 0), .7, .4, "accent", "plain")
            for i, z in enumerate((-3.5, 0, 3.5)):
                r = o.get("reach", 12); b = s.bone(f"leg{i + 1}_{side}", "body", (k * 4, H - 2, z)); a, c, e = np.array([(k * 3.5, H - 2, z), (k * r * .75, H + 3 - i, z * 2.1), (k * r * 1.1, 0, z * 3.2)], float); m = c * .45 + e * .55
                s.limb(b, a, c, 2, 2, "main", "chitin", ext=.3); s.limb(b, c, m, 1.6, 1.6, "main", "chitin", ext=.4); s.limb(b, m, e, 1, 1, "dark", "plain", ext=.2)
            if o.get("wings", True):
                for nm, zz, ln, up, back in (("wing_", -1, 1, .5, .55), ("wingb_", 3, .72, .2, .95)):
                    A = np.array((k * 2.5, H + 4.5, zz), float); b = s.bone(nm + side, "body", A); D = np.array((k, up, back)); D /= np.linalg.norm(D)
                    for t0, t1, w in ((0, .3, .2), (.25, .62, .34), (.58, .9, .4), (.86, 1, .26)): s.limb(b, A + D * sp * ln * t0, A + D * sp * ln * t1, .4, sp * w * ln * .85, "membrane", "membrane")
                    s.limb(b, A, A + D * sp * ln * .95 + (0, .3, -1), .9, .9, "dark", "plain")

    def bird(s, o):
        H = o.get("height", 12); g = o.get("girth", 9); L = o.get("length", 18); n = o.get("neck", 4); h = o.get("head", 6.5); bk = o.get("beak", 4); T = o.get("tail", 12); m = o.get("tail_feathers", 5)
        s.bone("body", "root", (0, H, 0)); s.tube("body", [(0, H + 1.5, -L * .5), (0, H, -L * .2), (0, H - .5, L * .12), (0, H + .5, L * .5)], [(g * .6, g * .6), (g, g), (g * .95, g * .9), (g * .35, g * .35)])
        s.limb("body", (0, H - g * .28, -L * .45), (0, H - g * .34, L * .25), g * .66, g * .5, "belly", "feather")
        N = np.array((0, H + 1.5 + n, -L * .5 - n * .6)); s.bone("head", "body", (0, H + 1.5, -L * .45)); s.tube("head", [(0, H + 1, -L * .42), N], [(g * .68, g * .68), (h * .85, h * .85)])
        s.limb("head", N + (0, 0, h * .45), N + (0, -.3, -h * .55), h * .95, h * .8, round_=True); s.limb("head", N + (0, -h * .3, h * .1), N + (0, -h * .33, -h * .5), h * .7, h * .5, "belly", "feather")
        s.limb("head", N + (0, -.3, -h * .5), N + (0, -.9, -h * .5 - bk * .65), 2.6, 1.7, "horn", "plain"); s.limb("head", N + (0, -.8, -h * .5 - bk * .5), N + (0, -1.6, -h * .5 - bk), 1.5, 1.3, "horn", "plain")
        s.bone("jaw", "head", N + (0, -1.4, -h * .45)); s.limb("jaw", N + (0, -1.5, -h * .42), N + (0, -1.9, -h * .5 - bk * .6), 1.9, .8, "horn", "plain"); s.eyes("head", h * .49, N[1] + .9, N[2] - h * .16, 1.9)
        if o.get("eyes", 2) > 2: s.eyes("head", h * .45, N[1] + 2.9, N[2] + h * .1, 1.4)
        for i in range(o.get("crest", 0)): s.limb("head", N + (0, h * .35, -h * .2 + i * 1.3), N + (0, h * .35 + 3.4 - i * .25, 2.2 + i * 1.7), 1.4, .6, "accent", "feather")
        s.bone("tail", "body", (0, H + .5, L * .45))
        for i in range(m):
            t = i / max(1, m - 1) * 2 - 1; l = T * (1 - .25 * abs(t) + o.get("fork", 0) * abs(t)); y = H + .5 + .1 * i
            s.limb("tail", (t * 1.2, y, L * .42), (t * T * .42, H - .5 + o.get("tail_lift", 0) * (1 - abs(t) * .4), L * .42 + l), 2.6, .5, "accent" if o.get("tail_color") == "mixed" and i % 2 else "dark", "feather")
        for side, k in (("r", -1), ("l", 1)):
            s.bird_wing(side, k, (g * .4, H + g * .25, -L * .18), o.get("span", 26), o.get("raise", .35), o.get("feathers", 9), o.get("feather_length", 12))
            x = k * g * .23; y = H - g * .38; b = s.bone("leg_" + side, "body", (x, H - g * .3, 1)); s.limb(b, (x, y + 1.5, 1), (x, y * .5, 2), 2.4, 2.8, "belly", "feather", ext=.3); s.limb(b, (x, y * .5, 2), (x, .6, .5), 1, 1, "horn", "plain", ext=.2)
            for e in ((x - 1.6, .4, -2.8), (x, .4, -3.2), (x + 1.6, .4, -2.8), (x, .4, 2.6)): s.limb(b, (x, .5, .5), e, .8, .8, "horn", "plain")

    def beast_head(s, nm, parent, N, h, o, yaw=0.):
        """Skull, muzzle, brow, jaw that opens, teeth, ears. N = end of the neck."""
        N = np.array(N, float); b = s.bone(nm, parent, N, [0, yaw, 0] if yaw else None); z = o.get("muzzle", .85) * h; mw = h * o.get("muzzle_width", .52); tag = nm[4:]; at = lambda x, y, zz: N + (x * h, y * h, zz * h)
        s.limb(b, at(0, .03, .35), at(0, .06, -.5), h, h * .88, round_=True); s.limb(b, at(0, -.08, -.38), at(0, -.16, -.45) - (0, h * .12 * bool(o.get("beak")), z), mw, h * .38, "horn" if o.get("beak") else "main", round_=True)
        if o.get("nose", True): s.box(b, at(0, .0, -.46) - (0, 0, z), (mw * .5, h * .16, h * .14), "dark", "plain")
        j = s.bone("jaw" + tag, b, at(0, -.3, -.3)); s.limb(j, at(0, -.34, -.2), at(0, -.44, -.38) - (0, 0, z * .92), mw * .86, h * .18, "horn" if o.get("beak") else "belly")
        for k in (-1, 1):
            s.limb(b, at(k * .12, .33, -.48), at(k * .42, .42, -.36), h * .3, h * .16, "main", "plain", ext=h * .08); s.box(b, at(k * .31, .2, -.53), (h * .25, h * .16, h * .1), "eye", "eye", (0, 0, k * 10))
            for i in range(o.get("teeth", 3)): q = N + (k * mw * .42, -h * .3, -h * .5 - z * (i + .6) / 3.2); s.limb(b, q, q - (0, h * (.1 + .1 * (i == 2)), 0), h * .07, h * .08, "horn", "plain")
            if o.get("ears", True): e = s.bone(("ear_r" if k < 0 else "ear_l") + tag, b, at(k * .32, .4, .1)); s.limb(e, at(k * .3, .36, .1), at(k * .42, .68, .16), h * .36, h * .18, ext=.1); s.limb(e, at(k * .42, .68, .16), at(k * .5, .9, .22), h * .24, h * .14, ext=.1); s.limb(e, at(k * .5, .9, .22), at(k * .54, 1.04, .25), h * .12, h * .1, "dark", "plain", ext=.1); s.limb(e, at(k * .31, .4, .02), at(k * .46, .84, .11), h * .16, h * .08, "belly", "plain")
            if o.get("cheeks"): [s.limb(b, at(k * .42, .16 - .24 * i, 0), at(k * .8, .1 - .34 * i, .55), h * .2, h * .26) for i in range(3)]
            if o.get("horns"): s.horn(b, at(k * .28, .42, .12), o["horns"], 4, h * .22, h * 1.15, k)

    def beast(s, o):
        H = o.get("height", 20); L = o.get("length", 26); g = o.get("girth", 11); sh = o.get("shoulder", 1.2); lw = o.get("leg", 4.2); h = o.get("head", 9); n = o.get("neck", 7); heads = o.get("heads", 1); sock = "dark" if o.get("socks") else "main"
        s.bone("body", "root", (0, H, 0)); s.tube("body", [(0, H + .5, -L * .5), (0, H + 1, -L * .22), (0, H, L * .15), (0, H + .3, L * .48)], [(g * .9, g * .9), (g * sh, g * sh * 1.05), (g * .82, g * .82), (g * .9, g * .86)], mark=o.get("marks"))
        s.limb("body", (0, H - g * .42, -L * .42), (0, H - g * .3, L * .35), g * .6, g * .34, "belly")
        for side, k in (("r", -1), ("l", 1)):
            for nm, z, f in (("leg_", -L * .34, 0), ("legb_", L * .36, 1)):
                x = g * .42 * k; X = x * 1.08; b = s.bone(nm + side, "body", (x, H, z)); kn = (X, H * .5, z + (-1.2 if f else 1.2)); an = (X, H * .2, z + (2.6 if f else -.2)); ft = (X, .9, z + (.6 if f else -.8))
                s.limb(b, (x, H + 1.5, z), kn, lw * 1.25, lw * (1.75 if f else 1.45), round_=True, ext=.5); s.limb(b, kn, an, lw * .82, lw * .95, ext=.7); s.limb(b, an, ft, lw * .72, lw * .75, sock, ext=.5); s.box(b, (X, 1.1, ft[2] - lw * .35), (lw * 1.15, 2.2, lw * 1.5), sock)
                for c in (-1, 0, 1): s.limb(b, (X + c * lw * .36, 1, ft[2] - lw * 1.05), (X + c * lw * .38, .3, ft[2] - lw * 1.5), .9, .9, "horn", "plain")
        for i in range(heads):
            t = i - (heads - 1) / 2; mid = t == 0; tag = "" if heads == 1 else str(i + 1); x = t * g * .42; z0 = -L * .44; A = np.array((x, H + 2.5, z0 + 2)); N = np.array((x * 2.15, H + 3 + n * o.get("neck_up", .6) * (1 if mid else .72), z0 - n * (.95 if mid else .72))); m = (A + N) / 2 + (0, .8, 0)
            nb = s.tube("body", [A, m, N], [(g * .78, g * .85), (h * .9, h * .95), (h * .8, h * .8)] if heads == 1 else [(g * .6, g * .8), (h * .85, h * .9), (h * .75, h * .75)], chain=f"neck{tag}_" if tag else "neck"); s.beast_head("head" + tag, nb, N, h * (1 if mid else .9), o, -t * 22)
        if o.get("mane"):
            for i in range(9): a = math.pi * i / 8; q = np.array((math.cos(a) * g * .5, H + 2 + math.sin(a) * g * .46, -L * .42)); s.limb("body", q, q + (q[0] * .65, 1 + 2.4 * math.sin(a), 7), 4, 3, "accent" if i % 2 else "main", "fur")
            for i in range(5): s.limb("body", (0, H + g * .5 + 1, -L * .36 + i * 3), (0, H + g * .5 + 4.6 - i * .6, -L * .32 + i * 3 + 2.5), 2.6, 2.2, "accent", "fur")
        T = o.get("tail", 16); tg = o.get("tail_girth", 4.); tn = o.get("tails", 1); seg = 5; prof = (.8, 1.25, 1.5, 1.35, .95, .4) if o.get("bushy") else (1.5, 1.25, 1., .75, .5, .25)
        for q in range(tn):
            dx = (q - (tn - 1) / 2) * .45; P = [(dx * (2 + T * i / seg), H + 1.5 + T * o.get("tail_up", .25) * math.sin(i / seg * 2.4) - T * o.get("tail_drop", 0) * i / seg, L * .46 + T * i / seg) for i in range(seg + 1)]
            e = s.tube("body", P, [(tg * p, tg * p) for p in prof], chain=f"tail{q + 1}_" if tn > 1 else "tail")
            if o.get("tail_blade"): [s.limb(e, P[-1], np.array(P[-1]) + (c * 3.6, .5, 6), 2, 1, "accent", "plain") for c in (-1, 0, 1)]
        for side, k in (("r", -1), ("l", 1)) if o.get("wings") else ():
            if o["wings"] == "bat": s.bat_wing(side, k, (g * .38, H + g * .5, -L * .2), o.get("span", 46), o.get("wing_depth", 24))
            else: s.bird_wing(side, k, (g * .38, H + g * .45, -L * .2), o.get("span", 30), .35, 10, o.get("wing_depth", 15))

    def serpent(s, o):
        H = o.get("height", 14); g = o.get("girth", 8); n = o.get("segments", 12); heads = o.get("heads", 1); s.bone("body", "root", (0, 2, 0))
        P = [(math.sin(i / n * math.tau * o.get("turns", 1.5)) * g * 1.5 * min(1, i / 3), g * .45, i * o.get("step", 5.5)) for i in range(n + 1)]; q = [1.05 - .85 * (i / n) ** 1.6 for i in range(n + 1)]
        s.tube("body", P, [(g * p, g * .92 * p) for p in q], mark=o.get("marks"), chain="tail")
        for i in range(heads):
            t = i - (heads - 1) / 2; tag = "" if heads == 1 else str(i + 1); y = H * (1 - .1 * abs(t)); Q = [(0, g * .45, 1), (t * g * .5, y * .42, -3), (t * g, y * .8, -1.5), (t * g * 1.3, y, -6)]; f = .62 if heads > 1 else 1
            nb = s.tube("body", Q, [(g * 1.05 * f, g * f), (g * f, g * .95 * f), (g * .85 * f, g * .85 * f), (g * .75 * f, g * .72 * f)], chain=f"neck{tag}_" if tag else "neck"); s.beast_head("head" + tag, nb, Q[-1], o.get("head", 8) * (1 if heads == 1 else .85), {"ears": False, "muzzle_width": .7, "nose": False, **o}, -t * 10)
        for side, k in (("r", -1), ("l", 1)) if o.get("legs") else ():
            for nm, i in (("leg_", 1), ("legb_", n // 2)): x, y, z = P[i]; b = s.bone(nm + side, f"tail{i}", (x + k * g * .4, y, z)); s.limb(b, (x + k * g * .4, y, z), (x + k * g * 1.1, y + 1, z - 1), 2.6, 2.6, ext=.4); s.limb(b, (x + k * g * 1.1, y + 1, z - 1), (x + k * g * 1.2, .8, z - 2.5), 2.2, 2.2, ext=.4); s.box(b, (x + k * g * 1.2, .7, z - 3.5), (3.6, 1.4, 4), "dark")

    def fish(s, o):
        H = o.get("height", 14); L = o.get("length", 40); w = o.get("width", 14); t = o.get("tall", 12); bl = o.get("blunt", .6); wh = o.get("whale"); F = o.get("fluke", 12); fl = o.get("fin", 12); d = o.get("dorsal", 8)
        s.bone("body", "root", (0, H, 0)); s.tube("body", [(0, H, -L * .22), (0, H + .4, L * .02), (0, H + .6, L * .24)], [(w, t), (w * .96, t * .95), (w * .68, t * .66)], mark=o.get("marks")); s.limb("body", (0, H - t * .3, -L * .25), (0, H - t * .18, L * .22), w * .72, t * .5, "belly")
        s.bone("head", "body", (0, H, -L * .22)); s.tube("head", [(0, H, -L * .2), (0, H + .2, -L * .36), (0, H, -L * .48)], [(w, t), (w * .92, t * .88), (w * bl, t * bl * .8)]); s.bone("jaw", "head", (0, H - t * .28, -L * .22)); s.limb("jaw", (0, H - t * .34, -L * .2), (0, H - t * .27, -L * .46), w * .8 * max(.75, bl), t * .3, "belly")
        s.eyes("head", w * .475, H + t * .02, -L * .33, o.get("eye", 1.8)); e = s.tube("body", [(0, H + .6, L * .22), (0, H + 1.2, L * .36), (0, H + 1.8, L * .48)], [(w * .66, t * .64), (w * .4, t * .42), (w * .18, t * .24)], chain="tail"); f = s.bone("fluke", e, (0, H + 1.8, L * .46))
        for side, k in (("r", -1), ("l", 1)):
            P = np.array((k * w * .42, H - t * .22, -L * .1)); b = s.bone("fin_" + side, "body", P)
            for i in range(3):
                a = np.array((0, H + 1.8, L * .46 + i * 1.5)); r = k * F * (1 - .22 * i); c = "main" if i < 2 else "accent"
                s.limb(f, a, a + ((r, F * .12, 3.5 + F * .22) if wh else (0, r, 3.5 + F * .3)), F * .28, 1, c, "cloth", ext=.2); s.limb(b, P + (0, 0, i * 2), P + (k * fl * (1 - .2 * i), -fl * .35, fl * .42 + i * 2.2), 3.2, 1.2, c, "cloth", ext=.3)
        for i in range(4 if d else 0): s.limb("body", (0, H + t * .42, -L * .02 + i * 2), (0, H + t * .44 + d * (1 - i * .24), L * .07 + i * 2.8), 1.2, 2.6, "main", "cloth")

    def turtle(s, o):
        H = o.get("height", 10); W = o.get("width", 34); n = 5; s.bone("body", "root", (0, H, 0))
        for i in range(n):
            t = i / n; r = math.cos(t * math.pi / 2.15); y = H + W * .34 * math.sin(t * math.pi / 2); dy = W * .107 * math.cos(t * 1.2) + .8
            s.box("body", (0, y + dy / 2, .5), (W * r * .72, dy, W * r * 1.12), "shell", "scale", mark="rim"); s.box("body", (0, y + dy / 2 - .1, .5), (W * r, dy - .2, W * r * .76), "shell", "scale", mark="rim")
        s.box("body", (0, H - 1, .5), (W * .66, 2.6, W * 1.02), "belly"); s.box("body", (0, H - 1.1, .5), (W * .92, 2.2, W * .7), "belly")
        for i in range(16): a = math.tau * i / 16; c, e = math.cos(a), math.sin(a); s.limb("body", (c * W * .46, H + .8, .5 + e * W * .52), (c * W * .57, H - .6, .5 + e * W * .64), 4.6, 2.2, "accent", "plain")
        for r, c, y in ((0, 1, .40), (W * .22, 6, .33)):
            for i in range(c): a = math.tau * i / c; s.box("body", (math.cos(a) * r, H + W * y, .5 + math.sin(a) * r * 1.15), (4, 2.4, 4), "glow", "plain", (0, 45, 0))
        nb = s.tube("body", [(0, H, -W * .46), (0, H + 1.5, -W * .62), (0, H + 3, -W * .76)], [(8, 7), (7.5, 7), (7, 7)], chain="neck"); s.beast_head("head", nb, (0, H + 3.4, -W * .8), o.get("head", 9), {"ears": False, "muzzle": .42, "muzzle_width": .74, "teeth": 0, "nose": False, **o})
        for side, k in (("r", -1), ("l", 1)):
            for nm, z, l in (("leg_", -W * .33, o.get("flipper", 24)), ("legb_", W * .4, o.get("flipper", 24) * .55)):
                P = np.array((k * W * .4, H - .5, z)); b = s.bone(nm + side, "body", P); d = np.array((k * .86, -.12, .5)); d /= np.linalg.norm(d)
                for t0, t1, ww in ((0, .35, .95), (.3, .72, 1.1), (.68, 1, .68)): s.limb(b, P + d * l * t0, P + d * l * t1, 2 * (1.25 - t0), l * .34 * ww, ext=.3)
        for i in range(o.get("snakes", 0)):  # snakes that grow from the back of the shell
            t = i - (o["snakes"] - 1) / 2; tag = str(i + 2); z = W * .46; Q = [(t * 6, H, z), (t * 12, H + W * .2, z + W * .3), (t * 18, H + W * .52, z + W * .22), (t * 20, H + W * .7, z - W * .02)]; nb = s.tube("body", Q, [(8, 8), (7.5, 7.5), (6.5, 6.5), (5.5, 5.5)], chain=f"neck{tag}_"); s.beast_head("head" + tag, nb, Q[-1], 7, {"ears": False, "muzzle_width": .75, "nose": False, "horns": "back"}, -t * 14)
        s.tube("body", [(0, H - .5, W * .52), (0, H - 1, W * .64), (0, H - 1.6, W * .76)], [(5, 3.5), (3.4, 2.6), (1.4, 1.4)], chain="tail")

    def plant(s, o):
        H = o.get("height", 8); w = o.get("width", 18); t = o.get("tall", 24); prof = o.get("profile", [.55, .85, 1, 1, .9, .68, .38]); n = len(prof); dy = t / n; s.bone("body", "root", (0, H, 0))
        for i, p in enumerate(prof):
            for a, b, c in ((1, .7, .5), (.7, 1, .3), (.88, .88, .4)): s.box("body", (0, H + dy * (i + .5), 0), (w * p * a, dy + c, w * p * b))
        F = o.get("face", .55); fy = H + t * F; fw = w * prof[int(F * n)]; s.bone("head", "body", (0, fy, 0)); s.eyes("head", fw * .2, fy + 1.5, -fw * .5 - .2, 2.8, False, 8); s.box("head", (0, fy - 2, -fw * .5 - .1), (fw * .34, 1, .5), "dark"); [s.box("head", (k * fw * .17, fy - 1.4, -fw * .5 - .1), (1, 1, .5), "dark") for k in (-1, 1)]
        if o.get("cap"):
            C = o["cap"]; y = H + t; s.bone("cap", "body", (0, y - 2, 0)); s.box("cap", (0, y - 4.2, 0), (C * .8, 1.2, C * .8), "belly", "bark")
            for i in range(5): r = math.cos(i / 5 * 1.45); [s.box("cap", (0, y - 3 + i * C * .085, 0), (C * a * r, C * .1, C * c * r), "accent", "cloth") for a, c in ((1, .62), (.62, 1), (.86, .86))]
            for j, (a, r, u, z) in enumerate(((.3, .42, .07, .17), (1.6, .46, .03, .14), (2.7, .34, .18, .15), (3.9, .46, .03, .16), (5.1, .38, .13, .18), (4.6, .46, .02, .2), (0, 0, .33, .2))): s.box("cap", (math.cos(a) * C * r, y - 2.6 + C * u, math.sin(a) * C * r), (C * z, C * z * .6, C * z), "belly", "plain", (0, 30 * j, 0))
        for i in range(o.get("leaves", 5)):
            a = math.tau * i / o.get("leaves", 5) + .3; l = o.get("leaf", 9); A = np.array((0, H + t - .5, 0)); b = s.bone(f"leaf{i + 1}", "body", A); D = np.array((math.cos(a), 0, math.sin(a))); B = A + D * l * .4 + (0, l * .62, 0); s.limb(b, A, B, 1.4, 1.4, "leaf", "leaf"); s.limb(b, B, B + D * l * .55 - (0, l * .1, 0), 4.4, 1.9, "leaf", "leaf", ext=.4)
        for side, k in (("r", -1), ("l", 1)):
            x = w * .48 * k; y = H + t * .5; b = s.bone("arm_" + side, "body", (x, y, 0)); E = (x + k * 4, y - 4.5, -1); s.limb(b, (x, y, 0), E, 2.4, 2.4, "leaf", "leaf", ext=.3); s.limb(b, E, (x + k * 4.5, y - 9, -3.5), 2.8, 2.8, "leaf", "leaf", ext=.4)
            x = w * .22 * k; b = s.bone("leg_" + side, "body", (x, H + 1, 0)); s.limb(b, (x, H + 2, 0), (x, 1, 0), 3.2, 3.2, "leaf", "leaf"); s.box(b, (x, 1.1, -1.2), (4.2, 2.2, 6), "leaf", "leaf")

    def golem(s, o):
        H = o.get("hip", 16); w = o.get("width", 20); t = o.get("tall", 18); h = o.get("head", 9); a = o.get("arm", 7); l = o.get("leg", 7.5); M = s.d.get("material"); Y = H + t
        s.bone("body", "root", (0, H, 0)); s.limb("body", (0, H - 1, 0), (0, H + 5, 0), w * .56, w * .42, round_=True, ext=.5); s.limb("body", (0, H + 4, .5), (0, Y, -.5), w * .92, w * .58, round_=True); s.box("body", (0, H + t * .6, -w * .34), (4.6, 4.6, 3), "glow", r=(0, 0, 45))
        for k in (-1, 1): s.box("body", (k * w * .22, H + t * .72, -w * .3), (w * .4, t * .42, 2.6), r=(8, 0, k * 4)); s.box("body", (k * w * .36, Y - 1, .4), (w * .42, 4.4, w * .5), "dark", M, (0, 0, k * -14))
        s.bone("head", "body", (0, Y, -1)); s.limb("head", (0, Y - .5, -1.5), (0, Y + h * .9, -2), h, h * .95, round_=True); s.box("head", (0, Y + h * .64, -2 - h * .5), (h * .9, h * .2, 1.8), "dark", M); s.eyes("head", h * .22, Y + h * .42, -2 - h * .5, h * .22, False, 6); s.box("head", (0, Y + h * .12, -2 - h * .46), (h * .62, h * .24, 1.6), "dark", M)
        if o.get("helm"): [s.horn("head", (k * h * .4, Y + h * .7, -h * .2), "curved", 4, h * .3, h * 1.1, k, "accent") for k in (-1, 1)]
        for side, k in (("r", -1), ("l", 1)):
            x = k * w * .56; b = s.bone("arm_" + side, "body", (x, Y - 2, 0)); E = np.array((x + k * 4, Y - t * .55, 1)); F = np.array((x + k * 4.5, Y - t * 1.12, -2)); s.limb(b, (x, Y + 1.5, 0), (x + k * 1.5, Y - 5, 0), a * 1.35, a * 1.35, round_=True); s.limb(b, (x + k, Y - 3, 0), E, a * .8, a * .85, ext=.4)
            c = s.bone(f"arm_{side}_low", b, E); s.limb(c, E, F, a * 1.1, a * 1.15, round_=True, ext=1); s.limb(c, F, F - (0, 5, 1), a, a * .95, "dark", M); s.limb(c, E + (k * a * .56, -1, 0), F + (k * a * .56, 0, 0), 1, 1.2, "glow")
            x = k * w * .25; b = s.bone("leg_" + side, "body", (x, H, 0)); s.limb(b, (x, H + 1, 0), (x * 1.15, H * .45, -1), l * .9, l * .95, round_=True, ext=.4); s.limb(b, (x * 1.15, H * .5, -1), (x * 1.15, 1.5, 0), l * 1.08, l * 1.1, round_=True, ext=.6); s.box(b, (x * 1.15, 1.4, -1.6), (l * 1.25, 2.8, l * 1.6), "dark", M)
        if o.get("shield"):
            c = "arm_l_low"; P = np.array(s.bones[c]["pivot"]) + (6, -5, -1); R = o["shield"]; [s.box(c, P, (2.4 + q / 90, R * .9, R * .9), "accent", "metal", (q, 0, 0)) for q in (0, 45)]; s.box(c, P + (1.6, 0, 0), (1.6, R * .34, R * .34), "glow", r=(45, 0, 0))
        if o.get("sword"):
            c = "arm_r_low"; P = np.array(s.bones[c]["pivot"]) + (-1, -12, -4); L = o["sword"]; v = np.array((-.1, .42, -1)); v /= np.linalg.norm(v); s.limb(c, P - v * 5, P + v * 3, 1.6, 1.6, "dark", "bark"); s.box(c, P + v * 3.4, (2, 7.5, 2), "accent", "metal", (-20, 0, 0)); s.limb(c, P + v * 4, P + v * L * .85, 1.3, 5, "horn", "metal"); s.limb(c, P + v * L * .83, P + v * L, 1.2, 2.8, "horn", "metal")

    def jelly(s, o):
        H = o.get("height", 24); C = o.get("bell", 22); n = o.get("arms", 8); s.bone("body", "root", (0, H, 0))
        for i in range(6): a = i / 6 * 1.45; r = C * math.cos(a); dy = C * .14 * (1.1 - i * .08); [s.box("body", (0, H + C * .52 * math.sin(a) + dy / 2, 0), (p * r, dy, q * r), "main" if i else "accent", "cloth", mark="rim") for p, q in ((1, .6), (.6, 1), (.85, .85))]
        s.bone("head", "body", (0, H + 3, 0)); s.box("head", (0, H + .4, 0), (C * .5, C * .3, C * .5), "glow"); s.eyes("head", C * .14, H + C * .2, -C * .49, 2.8, False)
        for i in range(12): a = math.tau * i / 12; s.limb("body", (math.cos(a) * C * .45, H + .8, math.sin(a) * C * .45), (math.cos(a) * C * .5, H - 2.6, math.sin(a) * C * .5), 3.4, 1.4, "accent", "cloth")
        for i in range(n):
            a = math.tau * (i + .5) / n; r = C * (.34 if i % 2 else .2); P = np.array((math.cos(a) * r, H, math.sin(a) * r)); w = 2.2 if i % 2 else 3.4; par = "body"
            for j in range(4): q = P + (math.cos(a + j) * 1.4, -H * (.88 if i % 2 else .7) / 4, math.sin(a + j) * 1.4); b = s.bone(f"arm{i + 1}_{j + 1}", par, P); s.limb(b, P, q, w * (1 - j * .18), 1.2, "accent" if i % 2 else "main", "cloth", ext=.2); P, par = q, b

    # ---------- texture ----------
    def paint(s, c, w, h, N, U, V):
        mat = c["mat"]; col = s.c.get(mat) or {"belly": s.c["main"], "horn": "#e6dcc3", "dark": "#26232c", "glow": "#7fe9ff", "eye": "#ffd34d", "membrane": s.c.get("accent", s.c["main"]), "shell": s.c["main"], "leaf": "#4f9a3c"}.get(mat) or sys.exit(f"{s.id}: colour '{mat}' is missing")
        X, Y = np.meshgrid(np.arange(w), np.arange(h)); gx, gy = (X + .5) / w, (Y + .5) / h; im = np.full((h, w, 4), 255, np.uint8)
        if c["pat"] == "eye":
            r = ramp(col); im[..., :3] = r[3]; im[gy < .34, :3] = r[1]; im[gy > .7, :3] = r[5]; im[np.abs(gx - .5) < .18, :3] = (18, 14, 24); im[(gx < .42) & (gx > .12) & (gy < .4), :3] = 255; return im
        v = .5 + .16 * N[1] + .34 * ((gy - .5) * V[1] + (gx - .5) * U[1]) + pattern(c["pat"], w, h, s.rng)
        if min(w, h) > 5: v[0] += .07; v[-1] -= .1; v[:, 0] -= .05; v[:, -1] -= .05
        if mat == "glow": v = .62 + .6 * (.5 - np.maximum(np.abs(gy - .5), np.abs(gx - .5)))
        q = np.clip((v * 6).astype(int), 0, 5); im[..., :3] = ramp(col)[q]
        if mat == "membrane" and s.d.get("clear_wings"): im[..., 3] = 170
        if c["mark"] and s.c.get("accent"):
            k = {"bands": Y > h * .58, "stripes": (Y + (np.abs(X - w / 2) * .7).astype(int)) % 12 < 4, "spots": (X % 9 - 4) ** 2 + ((Y + X // 9 % 2 * 4) % 9 - 4) ** 2 < 7, "rim": Y > h - 2}[c["mark"]]
            if c["mark"] in ("bands", "rim") or N[1] > -.5: im[k, :3] = ramp(s.c["accent"])[q[k]]
        return im

    def own(s, c, f, w, h, C0, U, V, N, R, k):
        """A box with its own painter: it gets the place of every pixel, so a pattern can run on over several boxes."""
        X, Y = np.meshgrid(np.arange(w), np.arange(h)); gx, gy = (X + .5) / w, (Y + .5) / h; L = C0 + gx[..., None] * U + gy[..., None] * V
        p = dict(face=f, X=X, Y=Y, gx=gx, gy=gy, W0=L / k, N0=N, W=((L - c["p"]) @ R.T + c["p"]) / k, N=R @ N); im = c["fn"](p)
        if s.d.get("split"):  # fusions: the left half of the body wears the colours of the second parent
            one = s.c; s.c = {**one, **s.d["split"]}; im = np.where(p["W"][..., :1] > 0, c["fn"](p), im); s.c = one
        return im

    def build(s):
        getattr(s, s.d["plan"])(s.d.get("options", {})); s.extras(); k = s.d.get("scale", 1); rects = []; nz = lambda a: a / max(1e-6, np.linalg.norm(a))
        for b in s.bones.values():
            b["pivot"] = [round(p * k, 3) for p in b["pivot"]]
            for c in b["cubes"]:
                c["o"], c["p"], c["s"] = np.array(c["o"]) * k, np.array(c["p"]) * k, np.array(c["s"]) * k; R = rot(c["r"])
                for f, (C0, U, V, N) in faces(c["o"], c["s"], 0).items(): w, h = (max(1, round(np.abs(q).sum() * s.dens / (k if s.d["plan"] == "person" else max(1, k)))) for q in (U, V)); rects.append((h, w, c, f, s.own(c, f, w, h, C0, U, V, N, R, k) if c["fn"] else s.paint(c, w, h, R @ N, nz(R @ U), nz(R @ V))))
        rects.sort(key=lambda r: (-r[0], -r[1])); size = 128
        while True:
            x = y = row = 0; pos = []
            for h, w, *_ in rects:
                if x + w > size: x, y, row = 0, y + row, 0
                pos.append((x, y)); x += w; row = max(row, h)
            if y + row <= size and max(r[1] for r in rects) <= size: break
            size *= 2
        tex = np.zeros((size, size, 4), np.uint8); glow = tex.copy(); used = np.zeros((size, size), bool)
        for (h, w, c, f, im), (x, y) in zip(rects, pos):
            at = np.s_[y:y + h, x:x + w]; assert not used[at].any(), "texture areas overlap"; used[at] = True; tex[at] = im; c.setdefault("uv", {})[FACE[f]] = {"uv": [x, y], "uv_size": [w, h]}
            if c["mat"] in ("glow", "eye"): glow[at] = im
        return Image.fromarray(tex), Image.fromarray(glow)

    def geo(s, size):
        out = []; r3 = lambda a: [round(float(v), 3) for v in a]
        for n in s.order:
            b = s.bones[n]; j = {"name": n, "pivot": b["pivot"]}
            if b["parent"]: j["parent"] = b["parent"]
            if b["r"]: j["rotation"] = b["r"]
            if b["cubes"]: j["cubes"] = [dict(origin=r3(c["o"]), size=r3(c["s"]), pivot=r3(c["p"]), rotation=r3(c["r"]), uv=c["uv"]) for c in b["cubes"]]
            out.append(j)
        return {"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": f"geometry.summon_{s.id}", "texture_width": size, "texture_height": size, "visible_bounds_width": 8, "visible_bounds_height": 6, "visible_bounds_offset": [0, 2, 0]}, "bones": out}]}

    # ---------- animations ----------
    def anims(s):
        """Loops are sine waves; the pieces of a tail or neck follow each other, so it flows. Attack and ability use keyframes."""
        B = s.order; o = s.d.get("options", {}); plan = s.d["plan"]; num = lambda b: int(re.search(r"\d*$", b)[0] or 0)
        def wave(L, parts, n=8):
            d = {}
            for b, axis, amp, ph, cyc in parts:
                if b in B:
                    r = d.setdefault(b, [[0, 0, 0] for _ in range(n + 1)])
                    for t in range(n + 1): r[t][axis] = round(r[t][axis] + amp * math.sin(math.tau * cyc * t / n + ph), 2)
            return {"loop": True, "animation_length": L, "bones": {b: {"rotation": {str(round(t * L / n, 4)): v for t, v in enumerate(r)}} for b, r in d.items()}}
        def key(L, d): return {"animation_length": L, "bones": {b: {k: {str(t): v for t, v in q.items()} for k, q in m.items()} for b, m in d.items() if b in B}}
        bug = plan == "insect" and "wing_r" in B; ta = 0 if o.get("whale") else 1; sw = 5 if plan in ("fish", "serpent") else 3; tails = [b for b in B if b.startswith("tail")]; arms = [b for b in B if b[:3] == "arm" and b[3].isdigit()]
        wings = lambda a, c: [(w + q + e, 2, a * g * (1 if q[0] == "r" else -1), -p - .5 * len(q[1:]) * int(q[1:] or 0), c) for w in ("wing_", "wingb_") for q in ("r", "l", "r2", "l2", "r3", "l3") for e, g, p in (("", 1, 0), ("_mid", .7, .7), ("_tip", .6, 1.3))]
        soft = [(b, ta, sw, -num(b) * .8, 1) for b in tails] + [(b, 0, 1.5, -num(b) * .7, 1) for b in B if b.startswith("neck")] + [(b, 0, 7, -num(b) * .9 + int(b[3:].split("_")[0]), 1) for b in arms] + [(f"leaf{i}", 2, 4, i, 1) for i in range(1, 9)] + [(b, 0, 2.5, -num(b) * .8 + len(b) % 3, 1) for b in B if re.match("hair|cape|beard|ribbon", b)] + [("skirt", 0, 1.5, 1, 1), ("halo", 2, 3, 0, 1)] + [(b, 2, 5, i * 2, 2) for i, b in enumerate(x for x in B if x.startswith(("flame", "seal")))] + [(f"antenna_{q}", 0, 6, i, 1) for i, q in enumerate("rl")] + [(b, 2, 4, i, 1) for i, b in enumerate(x for x in B if x.startswith("ear_"))]
        sides = lambda amp, *names: [(n + q, 2, amp * (1 if q == "r" else -1), 0, 1) for n in names for q in "rl"]
        # insects beat their wings fast: 8 beats in the 3.2 s loop need more keys
        out = {"idle": wave(3.2, (wings(16, 16) if bug else wings(4, 1)) + soft + sides(2, "arm_") + sides(6, "fin_") + [("head", 0, 2, 0, 1), ("body", 0, .8, 0, 1), ("abdomen", 0, 2, 0, 1)], 64 if bug else 8)}
        if plan == "turtle": legs = sides(16, "leg_") + [(b, a, m * .7, -1, c) for b, a, m, _, c in sides(16, "legb_")]
        else: legs = [("leg_r", 0, 28, 0, 1), ("leg_l", 0, 28, math.pi, 1), ("legb_r", 0, 28, math.pi, 1), ("legb_l", 0, 28, 0, 1)] + [(f"leg{i}_{q}", 1, 16, (i + (q == "l")) % 2 * math.pi, 1) for i in (1, 2, 3) for q in "rl"]
        out["walk"] = wave(1., legs + [(b, a, m * 2.2, p, c) for b, a, m, p, c in soft] + (wings(18, 5) if bug else wings(30, 1)) + sides(14, "fin_") + [("arm_r", 0, 22, math.pi, 1), ("arm_l", 0, 22, 0, 1), ("fluke", ta, 12, -2.4, 1)], 40 if bug else 8)
        Z = [0, 0, 0]; hd = [b for b in B if b.startswith("head")]; jw = [b for b in B if b.startswith("jaw")]; R = lambda q: {"rotation": q}
        out["attack"] = key(.6, {"body": {"rotation": {0.: Z, .18: [-8, 0, 0], .3: [12, 0, 0], .6: Z}, "position": {0.: Z, .18: [0, 0, 3], .3: [0, 0, -7], .6: Z}}, **{b: R({0.: Z, .18: [-16, 0, 0], .3: [14, 0, 0], .6: Z}) for b in hd}, **{b: R({0.: Z, .16: [32, 0, 0], .28: [32, 0, 0], .34: Z}) for b in jw},
                                  "abdomen": R({0.: Z, .18: [20, 0, 0], .3: [-55, 0, 0], .6: Z}), "arm_r": R({0.: Z, .18: [-120, 0, 10], .3: [-20, 0, -10], .6: Z}), "arm_r_low": R({0.: Z, .18: [-35, 0, 0], .3: Z})})
        out["ability"] = key(1.6, {"body": {"rotation": {0.: Z, .5: [-18, 0, 0], 1.: [-18, 0, 0], 1.15: [8, 0, 0], 1.6: Z}, "position": {0.: Z, .5: [0, 4, 0], 1.: [0, 4, 0], 1.15: Z}}, **{b: R({0.: Z, .5: [-24, 0, 0], 1.: [-28, 0, 0], 1.15: [12, 0, 0], 1.6: Z}) for b in hd}, **{b: R({0.: Z, .9: [5, 0, 0], 1.1: [38, 0, 0], 1.4: [38, 0, 0], 1.6: Z}) for b in jw},
                                   **{w + q: R({0.: Z, .5: [0, 0, 34 * k], 1.: [0, 0, 40 * k], 1.15: [0, 0, -30 * k], 1.6: Z}) for w in ("wing_", "wingb_", "fin_", "arm_") for q, k in (("r", 1), ("l", -1))}})
        if plan == "dragon":  # so big that a small turn of the body would push the tail into the ground
            fly = [(b, a, m, p, c) for b, a, m, p, c in wings(34, 1)]; out["walk"] = wave(1.6, [(b, a, 12, p, c) for b, a, _, p, c in legs[:4]] + soft + wings(5, 1) + [("head", 0, 3, 1, 1)]); out["fly"] = wave(1.6, fly + soft + [("body", 0, 2.5, 1.2, 1), ("head", 0, 4, 0, 1)], 16)
            for b, r, x in (("leg_r", 35, -1), ("leg_l", 35, 1), ("legb_r", 55, -1), ("legb_l", 55, 1)): out["fly"]["bones"][b] = {"rotation": {"0": [r, 0, 0], "1.6": [r, 0, 0]}}
            out["attack"]["bones"]["body"] = R({"0.0": Z, "0.18": [-2, 0, 0], "0.3": [3, 0, 0], "0.6": Z}); out["ability"]["bones"]["body"] = R({"0.0": Z, "0.5": [-4, 0, 0], "1.0": [-4, 0, 0], "1.15": [2, 0, 0], "1.6": Z})
        return {"format_version": "1.8.0", "animations": {f"animation.summon_{s.id}.{k}": v for k, v in out.items()}}


def check(g, a):
    """Stops on real mistakes; returns the number of boxes."""
    bones = g["minecraft:geometry"][0]["bones"]; names = [b["name"] for b in bones]; seen = set(); assert len(names) == len(set(names)), "two bones with one name"
    for b in bones: assert b.get("parent") is None or b["parent"] in seen, f"parent of {b['name']} is missing or comes later"; seen.add(b["name"])
    for n, q in a["animations"].items():
        for b, t in q["bones"].items():
            assert b in names, f"{n} moves unknown bone {b}"; v = list(t["rotation"].values()); assert max(abs(x - y) for x, y in zip(v[0], v[-1])) < .05, f"{n}/{b} jumps at the end"
    return sum(len(b.get("cubes", [])) for b in bones)


def make(path, out):
    m = Model(json.load(open(path, encoding="utf8"))); tex, glow = m.build(); g = m.geo(tex.width); a = m.anims(); cubes = check(g, a); n = "summon_" + m.id; warn = []
    P = {k: os.path.join(out, "assets", "anime_multiverse", k, "entity") for k in ("geo", "animations", "textures")}; [os.makedirs(p, exist_ok=True) for p in (*P.values(), os.path.join(out, "previews"))]
    gp = os.path.join(P["geo"], n + ".geo.json")
    for p, j in ((gp, g), (os.path.join(P["animations"], n + ".animation.json"), a)):
        with open(p, "w", encoding="utf8") as f: json.dump(j, f, separators=(",", ":"))
    tex.save(os.path.join(P["textures"], n + ".png"), optimize=True); glow.save(os.path.join(P["textures"], n + "_glowmask.png"), optimize=True)
    q = geo_quads(gp, tex); V = np.array([p + i * u + j * v for p, u, v, *_ in q for i in (0, 1) for j in (0, 1)]); lo, hi = V.min(0), V.max(0); r = max(np.linalg.norm(hi - lo) * (.66 if m.d["plan"] == "dragon" else .86), (hi - lo)[1] * 1.08)
    if lo[1] < -1.5: warn.append(f"goes {-lo[1]:.1f} units into the ground")
    if cubes > 260: warn.append("many boxes: use it for Rank A and S, not for swarms")
    sheet = Image.new("RGB", (1500, 500)); [sheet.paste(draw(q, y, p, 500 / r, (r, r), (lo + hi) / 2), (i * 500, 0)) for i, (y, p) in enumerate(((35, 14), (90, 6), (205, 24)))]
    sheet.save(os.path.join(out, "previews", n + ".png"), optimize=True); print(f"{m.id}: {cubes} boxes, {len(m.order)} bones, texture {tex.width}, size {(hi - lo).round(0).tolist()}", *("WARNING: " + w for w in warn), sep=" | "); return sheet


if __name__ == "__main__":
    p = argparse.ArgumentParser(); p.add_argument("design", nargs="+"); p.add_argument("--out", default="out"); p.add_argument("--sheet", help="also save all previews in one picture"); a = p.parse_args()
    ims = [make(f, a.out) for d in a.design for f in (sorted(glob.glob(d)) or [d])]
    if a.sheet:
        W = Image.new("RGB", (1500, math.ceil(len(ims) / 2) * 250)); [W.paste(i.resize((750, 250), Image.LANCZOS), (k % 2 * 750, k // 2 * 250)) for k, i in enumerate(ims)]; W.save(a.sheet, optimize=True)
