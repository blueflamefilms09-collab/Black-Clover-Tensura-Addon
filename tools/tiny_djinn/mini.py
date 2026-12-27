"""mini: the third look of the tiny Djinn (the Lesser Summon's figure): blue Djinn of Magi in small, each with a body of its own instead of one chibi block on a wisp.

    python3 -B tools/tiny_djinn/mini.py <asset root> [ids...]     # writes geo/entity/tinydjinn_<id>_v3.geo.json and the four textures of each

Same 25 bones, clips and part recipes as before (tdlib / tdparts / tdanim), so the game code only needs the new file name. What is new: a 128 x 128 texture at two pixels
per model pixel, hand-placed faces, shoulders, arms with claws, a waist, gold, and materials with a pixel pattern (scales, strands, folds, feathers) for every cube.
Frame: y up, front -z, +x the model's left.
"""
import json
import math
import os
import sys

import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import tdlib as L          # noqa: E402
import tdparts as P        # noqa: E402

SIDES = (1, -1)
T = 128
HAND = (-5.7, -2.6, 0.0)                         # the grip of the right hand; the old recipes hold their weapon at P.G
PATTERN = {"skin": "flat", "skin2": "flat", "hair": "strand", "hair2": "strand", "cloth": "fold", "cloth2": "fold", "trim": "metal", "metal": "metal", "accent": "flat",
           "glow": "lit", "eye": "lit", "white": "strand", "black": "flat", "fire": "flame", "water": "wave", "ice": "wave", "leaf": "leaf", "wood": "strand", "bone": "flat",
           "gold": "metal", "silver": "metal", "crimson": "fold", "shadow": "flat", "gem": "lit", "bolt": "lit", "smoke": "flat", "wind": "wave", "iron": "metal", "feather": "feather",
           "coral": "flat", "dkthorn": "metal", "dkeye": "lit", "scale": "scale", "wing": "rib", "petal": "feather", "vine": "strand"}
LIFT = {"white": 1.18}                          # an old man's beard is white, not grey
FACES = {"north": "front", "south": "back", "east": "side", "west": "side", "up": "top", "down": "under"}
SHADE = {"front": 1.0, "back": 0.92, "side": 0.9, "top": 1.08, "under": 0.66}


def ramp(c, k):
    """Tone k of a colour, 0 dark .. 1 light: shadows lean to violet, lights to warm white, as hand-made pixel art does."""
    c = np.array(c, float)
    lo, hi = c * 0.42 + np.array([14, 6, 34]) * 0.6, c * 0.72 + np.array([255, 250, 232]) * 0.34
    k = np.clip(k, 0, 1)[..., None]
    return np.where(k < 0.5, lo + (c - lo) * k * 2, c + (hi - c) * (k - 0.5) * 2)


def noise(w, h, seed):
    y, x = np.mgrid[0:h, 0:w]
    v = np.sin(x * 12.9898 + y * 78.233 + seed * 37.719) * 43758.5453
    return v - np.floor(v)


def tone(pattern, w, h, face, seed):
    """Tones 0..1 of a face of w x h texels."""
    y, x = np.mgrid[0:h, 0:w]
    v, u = (y + 0.5) / h, (x + 0.5) / w
    n = noise(w, h, seed)
    t = 0.64 - 0.26 * v + (n - 0.5) * 0.08
    if pattern == "strand":
        t = 0.62 - 0.24 * v + (noise(w, 1, seed + 5)[0][None, :] - 0.5) * 0.46 + (n - 0.5) * 0.06
    elif pattern == "fold":
        t = 0.58 - 0.2 * v + 0.17 * np.sin(x * 1.7 + seed) + (n - 0.5) * 0.05
    elif pattern == "metal":
        d = (u + v * 0.8) % 1.0
        t = 0.44 + 0.5 * (np.abs(d - 0.36) < 0.13) - 0.22 * (v > 0.76)
    elif pattern == "scale":
        cx = (x + 2 * ((y // 3) % 2)) % 4
        t = 0.66 - 0.18 * v - 0.34 * ((y % 3 == 2) | ((cx == 0) & (y % 3 == 1))) + 0.12 * ((y % 3 == 0) & (cx == 2))
    elif pattern == "feather":
        t = 0.74 - 0.4 * v - 0.2 * ((x + y) % 3 == 0) + 0.16 * (np.abs(u - 0.5) < 0.8 / w)
    elif pattern == "rib":
        t = 0.6 - 0.24 * v - 0.26 * (x % 5 == 0) + (n - 0.5) * 0.08
    elif pattern == "leaf":
        t = 0.6 - 0.22 * v - 0.24 * ((x + 2 * y) % 5 == 0) + 0.2 * (n > 0.86)
    elif pattern == "wave":
        t = 0.56 + 0.2 * np.sin(y * 1.3 + np.sin(x * 0.9 + seed) * 1.2) - 0.08 * v
    elif pattern == "flame":
        t = 0.12 + 0.88 * v + (n - 0.5) * 0.24
    elif pattern == "lit":
        t = 0.86 - 0.3 * v
    if min(w, h) > 5 and pattern not in ("lit", "flame"):
        t = t - 0.13 * ((x == 0) | (x == w - 1) | (y == h - 1)) + 0.1 * (y == 0)
    return np.round(np.clip(t + 0.09, 0, 1) * 9) / 9


class Mini(L.Ctx):
    """A context the old part recipes can draw in: every cube gets a pixel texture of its own material and size."""

    def __init__(self, spec):
        super().__init__(spec)
        self.m.tex_w = self.m.tex_h = T
        self.rects, self.tiles = {}, []
        for b, pv in (("arm_l", (5.0, 5.0, 0)), ("arm_r", (-5.0, 5.0, 0)), ("hand_l", (5.7, -2.6, 0)), ("hand_r", HAND), ("weapon", (HAND[0], HAND[1], -1)),
                      ("tail1", (0, -3, 0)), ("tail2", (0, -7, 0)), ("tail3", (0, -11, 0)), ("tail4", (0, -14.5, 0))):
            self.m.bones[b]["pivot"] = list(pv)
        self.off = (0, 0, 0)

    def pack(self):
        """Lay the tiles out, tallest first, and point the faces at them."""
        x = y = row = 0
        for key in sorted(self.rects, key=lambda k: (-k[3], -k[2], str(k[:2]))):
            w, h = key[2], key[3]
            if x + w > T:
                x, y, row = 0, y + row, 0
            if y + h > T:
                raise RuntimeError("%s: the texture is full" % self.spec["id"])
            for face in self.rects[key]:
                face["uv"] = [x, y]
            self.tiles.append((x, y, w, h, key))
            x, row = x + w, max(row, h)
        self.y, self.row = y, row

    def cube(self, bone, origin, size, sw, rot=None, pivot=None, infl=0.0, art=None):
        """sw: a material name; art: {face: painter(T-array, glow, palette)} painted over it at two texels per pixel."""
        o = [round(a + b, 3) for a, b in zip(origin, self.off)]
        s = [round(v, 3) for v in size]
        uv = {}
        for f, face in FACES.items():
            a, b = (s[2], s[1]) if face == "side" else (s[0], s[2]) if face in ("top", "under") else (s[0], s[1])
            w, h = (max(1, int(round(v * 2))) for v in (a, b))
            if art and face in art:
                key = (sw, face, w, h, art[face])
            else:
                w, h = (next(q for q in (1, 2, 4, 6, 8, 12, 16, 20) if q >= min(v, 8 if face in ("top", "under") else 20)) for v in (w, h))      # few sizes, so like cubes share their texture
                key = (sw, face, w, h, None)
            uv[f] = {"uv": [0, 0], "uv_size": [w, h]}
            self.rects.setdefault(key, []).append(uv[f])
        piv = [round(a + b, 3) for a, b in zip(pivot, self.off)] if pivot is not None else None
        return self.m.cube(bone, o, s, uv=uv, inflate=infl, rotation=rot, pivot=piv)

    def seg(self, bone, a, b, w, sw, wz=None, over=0.3):
        """A bar from a to b, w wide (x) and wz deep."""
        d = [b[i] - a[i] for i in range(3)]
        n = math.sqrt(sum(v * v for v in d))
        rx, rz = math.degrees(math.asin(d[2] / n)), math.degrees(math.atan2(-d[0], d[1]))
        wz = w if wz is None else wz
        return self.cube(bone, (a[0] - w / 2, a[1], a[2] - wz / 2), (w, n + over, wz), sw, rot=(round(rx, 2), 0, round(rz, 2)), pivot=a)

    def chain(self, bone, pts, w0, w1, sw, flat=1.0):
        for i in range(len(pts) - 1):
            w = w0 + (w1 - w0) * i / max(1, len(pts) - 2)
            self.seg(bone, pts[i], pts[i + 1], w, sw, wz=w * flat)

    def recipe(self, f, *shift):
        """An old part recipe, moved by `shift`."""
        self.off = shift or (0, 0, 0)
        f(self)
        self.off = (0, 0, 0)

    # ---- textures
    def colours(self, dark):
        lp = L.light_palette(self.spec)
        pal = L.dark_palette(self.spec, lp) if dark else lp
        t = L.swatch_table(pal)
        c = {k: (L.mix(v[0], v[1], 0.45), v[2], v[3]) for k, v in t.items()}
        for k, src in (("scale", "cloth"), ("wing", "wing"), ("petal", "petal"), ("vine", "vine")):
            rgb = L.hexrgb(self.spec["pal"][src]) if src in self.spec["pal"] else pal["cloth"]
            c[k] = (L.mul(L.mix(rgb, (24, 16, 34), 0.72), 1.0) if dark and src in self.spec["pal"] else rgb, 255, 0.0)
        c["gold"] = ((214, 160, 52), 255, 0.0)
        return c, pal

    def textures(self, dark):
        c, pal = self.colours(dark)
        img, glow = np.zeros((T, T, 4)), np.zeros((T, T, 4))
        for i, (x, y, w, h, (sw, face, _, _, art)) in enumerate(self.tiles):
            rgb, a, g = c[sw]
            if sw == "fire":
                k = tone("flame", w, h, face, i)
                px = np.where(k[..., None] > 0.62, (255, 226, 120), np.where(k[..., None] > 0.34, (255, 142, 34), (214, 52, 20))) * (0.5 if dark else 1.0)
            else:
                px = np.clip(ramp(rgb, tone(PATTERN[sw], w, h, face, len(sw) * 7 + w * 3 + h)) * SHADE[face] * LIFT.get(sw, 1.0), 0, 255)
            block, lit = np.dstack([px, np.full((h, w), a)]), np.zeros((h, w, 4))
            if g > 0 and a > 0:
                lit = np.dstack([px * g * 0.8, np.full((h, w), 255)])
            if art:
                art(block, lit, dict({k: v[0] for k, v in c.items()}, eye=pal["eye"], glow=pal["glow"], gold=(232, 180, 70), white=(236, 236, 242)))
            img[y:y + h, x:x + w], glow[y:y + h, x:x + w] = block, lit
        return tuple(Image.fromarray(np.clip(v, 0, 255).astype(np.uint8), "RGBA") for v in (img, glow))


# ================================================================ the face: 20 x 18 texels
def dot(b, x, y, rgb, a=255):
    if 0 <= y < b.shape[0] and 0 <= x < b.shape[1]:
        b[y, x] = (*rgb[:3], a)


def face(eyes="stern", brow="hair", mouth="line", third=True, marks=(), eye_y=8, beard=False):
    """eyes: stern | calm | sly | closed | wide | lit; marks: extra (x, y, colour) texels, mirrored."""
    def paint(b, g, p):
        sk = np.array(p["skin"])
        dk, li, ink = sk * 0.62, np.minimum(255, sk * 1.16 + 12), np.array((26, 18, 40))
        iris, white = np.array(p["eye"]), np.array((244, 246, 252))

        def both(x, y, c, lit=0.0):
            for xx in (9 - x, 10 + x):                                     # x counts from the nose outward
                dot(b, xx, y, c)
                if lit:
                    dot(g, xx, y, np.array(c) * lit)
        y = eye_y
        for x in range(2, 8):                                              # the eye sockets
            both(x, y - 1, sk * 0.84)
            both(x, y + 3, sk * 0.9)
        if eyes == "closed":
            for x in range(2, 7):
                both(x, y + (2 if x in (3, 4, 5) else 1), ink)
        elif eyes == "lit":
            for x in range(2, 7):
                for k in range(3):
                    if not (k == 0 and x < 4) and not (k == 2 and x > 5):
                        both(x, y + k, np.minimum(255, iris * 0.6 + 120), 0.8)
            for x in range(1, 8):
                both(x, y - 1 if x > 3 else y, ink)
        else:
            top = {"stern": (0, 0, 0, 0, 0), "calm": (1, 0, 0, 0, 1), "sly": (1, 1, 0, 0, 0), "wide": (0, -1, -1, -1, 0)}[eyes]
            for i, x in enumerate(range(2, 7)):
                for k in range(top[i] + 1, 3):
                    both(x, y + k, white)
                both(x, y + top[i], ink)
            for x in (3, 4):
                for k in range(1, 3):
                    both(x, y + k, iris * (0.75 if k == 1 else 1.0), 0.45)
            both(3, y + 1, ink)
            both(4, y + 2, np.minimum(255, iris * 0.5 + 128), 0.6)
            both(7, y + (0 if eyes in ("sly", "calm") else -1 if eyes == "stern" else 0), ink)
        if brow:
            c = np.array(p[brow]) * 0.7
            for i, x in enumerate(range(1, 8)):
                dy = {"stern": (0, -1, -1, -2, -2, -3, -2), "lit": (0, -1, -1, -2, -2, -3, -2), "sly": (-1, -1, -2, -2, -3, -3, -2)}.get(eyes, (-2, -3, -3, -3, -3, -2, -1))[i]
                both(x, y - 1 + dy, c)
                if brow == "white" or eyes == "stern":
                    both(x, y - 2 + dy, c * 1.25)
        for k in range(3):                                                 # the nose
            both(0, y + 2 + k, li if k < 2 else dk)
        my = y + 7
        if mouth == "line":
            for x in range(3):
                both(x, my, dk * 0.7)
            both(1, my + 1, li)
        elif mouth == "smile":
            for x in range(4):
                both(x, my - (1 if x == 3 else 0), dk * 0.6)
        elif mouth == "lips":
            both(0, my - 1, (196, 70, 110)); both(1, my - 1, (196, 70, 110)); both(0, my, (226, 110, 140))
        elif mouth in ("grin", "fangs"):
            for x in range(6):
                up = 1 if x > 3 else 0
                both(x, my - 1 - up, ink)
                both(x, my - up, white if mouth == "grin" or x in (1, 4) else (110, 20, 40))
                both(x, my + 1 - up, ink)
        if third:                                                          # the third eye of a Djinn, standing upright in the forehead
            t = y - 6
            for (x, dy) in ((0, 0), (0, 4), (1, 1), (1, 2), (1, 3)):
                both(x, t + dy, ink if dy in (0, 4) else white)
            for dy in (1, 2, 3):
                both(0, t + dy, np.minimum(255, iris * 0.7 + 76), 0.85)
            dot(b, 9, t + 2, ink)
            dot(b, 10, t + 2, ink)
        for x, yy, c in marks:
            both(x, yy, p[c] if isinstance(c, str) else c, 0.5 if c == "glow" else 0.0)
    return paint


def chest(pecs=True, marks=()):
    """Muscle on a bare front: collar bones, pecs, the line of the belly."""
    def paint(b, g, p):
        h, w = b.shape[:2]
        sk = np.array(p["skin"])
        for y in range(h):
            for x in (w // 2 - 1, w // 2):
                b[y, x, :3] = b[y, x, :3] * (0.8 if y > 1 else 0.95)
        if pecs:
            for x in range(2, w - 2):
                if abs(x - (w - 1) / 2) > 1:
                    dot(b, x, h - 3 if w > 13 else h // 2, sk * 0.66)
                    dot(b, x, 2, np.minimum(255, sk * 1.2 + 10))
        for x, y, c in marks:
            for xx in (w // 2 - 1 - x, w // 2 + x):
                dot(b, xx, y, p[c])
                if c == "glow":
                    dot(g, xx, y, np.array(p[c]) * 0.6)
    return paint


# ================================================================ bodies
BUILD = {"buff": (10, 5.6, 6.4, 4.4, 3.3), "slim": (8, 4.6, 5.4, 3.8, 2.6), "lady": (6.8, 4.2, 4.6, 3.4, 2.1), "stout": (9.4, 6.4, 9.6, 7.4, 2.6)}


def torso(c, build="buff", top="skin", waist="skin", marks=(), claws="gold", sleeve=None, bracer="gold", pads="gold", fore="skin"):
    cw, cd, ww, wd, aw = BUILD[build]
    c.cube("body", (-cw / 2, 1, -cd / 2), (cw, 5, cd), top, art={"front": chest(build != "lady", marks)} if top == "skin" else None)
    if build == "lady":                                                    # dressed: a wrapped top, hips wider than the waist
        c.cube("body", (-3.1, 2.4, -3.0), (6.2, 2.4, 1.4), "cloth")
        c.cube("body", (-3.3, -3.4, -2.2), (6.6, 2.4, 4.4), "cloth")
    c.cube("body", (-ww / 2, -3, -wd / 2), (ww, 4.2, wd), waist, art={"front": chest(False)} if waist == "skin" else None)
    if build == "stout":
        c.cube("body", (-4.0, -2.6, -5.0), (8.0, 6.0, 2.6), waist)
    c.cube("head", (-1.8, 4.9, -1.8), (3.6, 1.6, 3.6), "skin2")
    for s in SIDES:
        a, h, x = P.sb("arm", s), P.sb("hand", s), s * 5.6
        c.cube(a, (x - aw / 2 - 0.2, 2.4, -aw / 2 - 0.2), (aw + 0.4, 3.6, aw + 0.4), sleeve or "skin")
        c.cube(a, (x - aw / 2 + 0.1, -1.9, -aw / 2 + 0.1), (aw - 0.2, 4.6, aw - 0.2), fore)
        if pads:
            c.cube(a, (x - aw / 2 - 0.7, 4.6, -aw / 2 - 0.7), (aw + 1.4, 1.9, aw + 1.4), pads)
            c.cube(a, (x - 0.7, 4.9, -aw / 2 - 1.1), (1.4, 1.4, 0.6), "gem")
        if bracer:
            c.cube(a, (x - aw / 2 - 0.25, -1.7, -aw / 2 - 0.25), (aw + 0.5, 1.8, aw + 0.5), bracer)
        c.cube(h, (x - aw / 2, -4.2, -aw / 2), (aw, 2.6, aw), "skin")
        if claws:
            for k in (-1, 0, 1):
                c.seg(h, (x + k * aw * 0.34, -4.0, -aw / 2 + 0.3), (x + k * aw * 0.42, -6.0, -aw / 2 - 0.5), 0.6, claws, over=0)


def dark_crest(c):
    """The Dark Djinn's thorn crown and eye crest: clear in the light texture."""
    for k in range(9):
        P.radial_spike(c, "dark", (0, 15.2, 0), 4.9, 2 * math.pi * k / 9, 3.6 + 1.2 * (k % 2), 1.0, 22, "dkthorn")
    c.cube("dark", (-1.8, 15.0, -5.2), (3.6, 1.3, 0.45), "dkthorn")
    c.cube("dark", (-0.5, 15.2, -5.4), (1.0, 0.9, 0.3), "dkeye")


def head(c, *a, w=10, sw="skin", lids=True, **k):
    c.cube("head", (-5, 6, -4.5), (10, 9, 9), sw, art={"front": face(*a, **k)})
    ey = 15 - (k.get("eye_y", 8) + 3) / 2
    for s in SIDES:
        c.cube("lids", (1 if s > 0 else -3.5, ey, -4.66), (2.5, 1.5, 0.16), "skin2" if lids else "black")


def necklace(c, y=5.2, drop=2, w=5.0, z=-2.9, gem=True):
    for k in range(-3, 4):
        c.cube("body", (k * w / 6 - 0.55, y - drop * (1 - (k / 3) ** 2) - 0.5, z - 0.3), (1.1, 1.1, 0.7), "gold")
    if gem:
        c.cube("body", (-0.8, y - drop - 1.7, z - 0.55), (1.6, 1.6, 0.7), "gem")


def belt(c, w, d, y=-3.2, sash="cloth"):
    c.cube("body", (-w / 2, y, -d / 2), (w, 1.3, d), "gold")
    c.cube("body", (-1.1, y - 0.3, -d / 2 - 0.4), (2.2, 1.9, 0.6), "gold")
    c.cube("body", (-0.6, y + 0.1, -d / 2 - 0.65), (1.2, 1.1, 0.4), "gem")
    if sash:
        c.cube("tail1", (-1.3, y - 5.4, -d / 2 - 0.1), (2.6, 5.6, 0.5), sash, rot=(-6, 0, 0), pivot=(0, y, -d / 2))


def robe(c, sw="cloth", trim="gold", wide=1.0, end="cloth2"):
    """A skirt that narrows into a trail of smoke."""
    for b, y, h, w, d in (("tail1", -7.2, 4.6, 7.6, 5.4), ("tail2", -11, 4.4, 6.0, 4.4), ("tail3", -14.4, 3.8, 4.2, 3.2), ("tail4", -18, 4.0, 2.4, 2.0)):
        c.cube(b, (-w * wide / 2, y, -d * wide / 2), (w * wide, h, d * wide), sw if b != "tail4" else end)
    if trim:
        c.cube("tail2", (-3.2 * wide, -7.6, -2.4 * wide), (6.4 * wide, 0.8, 4.8 * wide), trim)


def bat_wing(c, bone, s, sw="wing", bonec="cloth", y=4.0, big=1.0, z=3.0):
    """A wing of three fingers with skin between them."""
    r = (s * 2.0, y, z)
    el = (s * 7.5 * big, y + 7.0 * big, z + 1.4)
    c.seg(bone, r, el, 1.3, bonec)
    tips = [(s * 16 * big, y + 5.5 * big, z + 2.6), (s * 14.5 * big, y - 1.6 * big, z + 2.8), (s * 9.5 * big, y - 5.5 * big, z + 2.4)]
    for t in tips:
        c.seg(bone, el, t, 0.8, bonec)
    c.seg(bone, el, (el[0] + s * 0.6, el[1] + 2.4, el[2]), 0.7, "bone")
    pts = tips + [(s * 3.2, y - 3.5 * big, z + 1.0)]
    for i in range(3):                                                    # strips of skin fanned out from the elbow
        for k in (0.3, 0.7):
            t = tuple(pts[i][j] * (1 - k) + pts[i + 1][j] * k for j in range(3))
            e = tuple(el[j] + (t[j] - el[j]) * 0.86 for j in range(3))
            c.seg(bone, el, e, 3.7 * big, sw, wz=0.35, over=0)


def feather_wing(c, bone, s, root, n=6, a0=150, a1=20, length=10, w=2.4, sw="feather", tip="cloth"):
    """Feathers fanned out behind a shoulder: a0..a1 degrees from straight up towards the side."""
    for k in range(n):
        q = k / (n - 1)
        a = math.radians(a0 + (a1 - a0) * q)
        ln = length * (0.62 + 0.38 * math.sin(math.pi * (0.25 + 0.6 * q)))
        z = root[2] + k * 0.22
        e = (root[0] + s * math.sin(a) * ln, root[1] + math.cos(a) * ln, z + 1.2)
        m = tuple(root[i] + (e[i] - root[i]) * 0.72 for i in range(3))
        c.seg(bone, (root[0], root[1], z), m, w, sw, wz=0.5)
        c.seg(bone, m, e, w * 0.7, tip, wz=0.45)


# ================================================================ the Djinn
ALL = {}


def djinn(out):
    ALL[out.__name__] = out
    return out


@djinn
def baal(c):
    """Magi: a dragon: scaled, horned, bat-winged, a dark shaggy mane, a third eye, two necklaces and a belt. His tail ends in a bolt."""
    head(c, "stern", mouth="fangs", marks=((8, 12, "cloth"), (7, 13, "cloth"), (8, 14, "cloth"), (6, 14, "cloth")))
    torso(c, "buff", fore="scale", claws="bone", marks=((7, 3, "cloth"), (6, 4, "cloth"), (8, 5, "cloth")))
    necklace(c, 5.6, 1.6, 5.4, -3.1, False)
    necklace(c, 4.8, 3.0, 7.0, -3.2)
    belt(c, 7.2, 5.2)
    # the mane: locks swept back and down, a fringe that leaves the third eye free
    for s in SIDES:
        for k, (x, y, z, ex, ey, ez, w) in enumerate(((2.6, 15, -3.6, 6.2, 12.2, -5.0, 2.4), (4.6, 15, -2.0, 8.0, 9.0, -2.2, 2.8), (4.8, 14, 0.5, 8.4, 4.6, 1.6, 3.0),
                                                      (4.0, 14, 3.4, 6.4, 1.0, 5.6, 3.4), (1.6, 14.6, 4.0, 2.6, -1.0, 7.2, 3.6), (2.8, 15, 0, 5.6, 18.4, 4.0, 3.0), (1.2, 15.2, -2, 2.4, 19.4, 2.0, 2.8))):
            c.seg("hair", (s * x, y, z), (s * ex, ey, ez), w, "hair" if k % 3 else "hair2", wz=2.0)
        c.chain(P.sb("horn", s), [(s * 3.2, 14.6, -1.4), (s * 6.0, 17.6, -0.6), (s * 7.6, 21.0, 1.0), (s * 7.2, 24.6, 3.2)], 2.2, 0.8, "bone")
        c.cube(P.sb("horn", s), (s * 3.6 - 1.4, 14.8, -2.6), (2.8, 1.0, 2.8), "gold")
        c.seg(P.sb("ear", s), (s * 5, 10.4, -0.6), (s * 8.6, 12.0, 0.6), 1.6, "skin", wz=0.8)
        c.cube(P.sb("ear", s), (s * 5.4 - 0.4, 8.4, -0.8), (0.8, 1.8, 0.8), "gold")
        bat_wing(c, "back", s, big=1.0)
    c.cube("hair", (-5.3, 9.0, -1.0), (10.6, 6.6, 6.0), "hair")
    # a dragon's tail
    for b, y, h, w in (("tail1", -7.2, 4.6, 5.8), ("tail2", -11, 4.4, 4.6), ("tail3", -14.6, 4.0, 3.2)):
        c.cube(b, (-w / 2, y, -w / 2 + 0.4), (w, h, w), "scale")
        c.cube(b, (-w / 2 + 0.8, y, -w / 2 + 0.1), (w - 1.6, h, 0.4), "bone")
        c.seg(b, (0, y + h * 0.7, w / 2), (0, y + h, w / 2 + 2.2), 1.0, "gold", wz=1.2)
    c.chain("tail4", [(0, -14, 0.4), (1.6, -16.4, 0), (-1.2, -17.2, 0), (0.8, -20.6, 0)], 1.8, 0.8, "bolt")
    c.recipe(P.WEAPON["lance"], HAND[0] + 4, HAND[1] - 0.5, 0)


@djinn
def amon(c):
    """Magi: an old, bald man with a long beard, white cloth over his back and arms, claw-like nails, a third eye. He sits on fire."""
    head(c, "calm", brow="white", mouth="line")
    torso(c, "slim", top="skin", sleeve="cloth", fore="cloth", pads="gold", bracer="gold", claws="gold")
    for s in SIDES:
        c.cube(P.sb("arm", s), (s * 5.6 - 1.9, -3.2, -1.7), (3.8, 3.6, 3.8), "cloth")                  # wide sleeves
        c.cube(P.sb("arm", s), (s * 5.6 - 2.05, -3.4, -1.85), (4.1, 0.8, 4.1), "gold")
        c.seg(P.sb("ear", s), (s * 5, 10.4, 0), (s * 8.2, 11.6, 0.8), 1.6, "skin", wz=0.8)
        c.cube(P.sb("ear", s), (s * 5.5 - 0.6, 7.6, -0.8), (1.2, 2.2, 1.2), "gold")
        c.seg("brow", (s * 1.4, 11.9, -4.7), (s * 5.4, 13.0, -4.4), 1.0, "white", wz=0.8)              # bushy brows, a moustache
        c.chain("brow", [(s * 0.4, 8.2, -4.9), (s * 3.4, 7.4, -5.2), (s * 5.4, 4.6, -5.2)], 1.5, 0.8, "white", 0.8)
        c.cube("hair", (s * 5.0 - 0.7, 6.4, -2.2), (1.4, 5.0, 4.4), "white")
        c.cube("cape", (s * 2.6 - 2.6, -4.6, 2.4), (5.2, 10.4, 1.0), "cloth", rot=(10, 0, s * 5), pivot=(0, 5.6, 2.4))
        c.seg("scarf", (s * 5.6, 6.2, 1.2), (0, 4.4, -3.4), 2.0, "cloth", wz=1.0)                     # the cloth crosses over the chest
    for k, (x, y, w) in enumerate(((0, -2.4, 2.6), (-2.2, 0.0, 2.4), (2.2, 0.0, 2.4), (-1.1, -1.0, 2.4), (1.1, -1.0, 2.4))):
        c.seg("brow", (x * 1.1, 7.4, -4.5), (x * 0.5, y, -5.6 + 0.12 * k), w, "white" if k else "hair2", wz=1.3)
    c.cube("brow", (-4.6, 5.6, -4.9), (9.2, 2.2, 2.4), "white")
    c.cube("crown", (-5.4, 13.9, -4.9), (10.8, 1.2, 9.8), "gold")
    c.cube("head", (-4.3, 14.8, -3.9), (8.6, 1.5, 7.8), "skin")                                       # the bald crown of his head
    for k in range(7):                                                                                 # a wheel of flame behind his head
        a = math.radians(-78 + 26 * k)
        r0, r1 = 7.4, 10.8 + (1.4 if k % 2 else 0)
        c.seg("back", (math.sin(a) * r0, 11 + math.cos(a) * r0, 5.2), (math.sin(a) * r1, 11 + math.cos(a) * r1, 5.2), 2.2, "fire", wz=0.9)
    for k in range(9):
        a = math.radians(-100 + 25 * k)
        b = math.radians(-75 + 25 * k)
        if k < 8:
            c.seg("back", (math.sin(a) * 7.2, 11 + math.cos(a) * 7.2, 5.0), (math.sin(b) * 7.2, 11 + math.cos(b) * 7.2, 5.0), 1.0, "gold", wz=0.9)
    belt(c, 6.2, 4.6, sash="cloth2")
    c.cube("tail1", (-3.6, -7.4, -2.6), (7.2, 4.8, 5.2), "cloth")
    c.cube("tail1", (-3.8, -7.6, -2.8), (7.6, 0.9, 5.6), "gold")
    for b, y, n, r, ln in (("tail2", -7.2, 6, 2.0, 4.2), ("tail3", -10.4, 5, 1.4, 4.0), ("tail4", -13.8, 3, 0.7, 4.4)):
        for k in range(n):
            a = 2 * math.pi * k / n + y
            c.seg(b, (math.cos(a) * r, y, math.sin(a) * r), (math.cos(a) * r * 0.8, y - ln, math.sin(a) * r * 0.8), 2.2 if n > 3 else 1.6, "fire")
    c.recipe(P.WEAPON["firesword"], HAND[0] + 4, HAND[1] - 0.5, 0)


@djinn
def vinea(c):
    """The sea: a lady with long tide-blue hair, fin ears, a pearl tiara and a fish's tail. (No picture of her could be read; the fish tail follows her canon equip.)"""
    head(c, "calm", brow="hair", mouth="lips", marks=((7, 12, "glow"), (6, 13, "glow"), (8, 11, "glow")))
    torso(c, "lady", claws=None, pads=None, bracer="gold")
    necklace(c, 5.4, 1.4, 5.0, -2.5)
    for s in SIDES:
        c.cube(P.sb("arm", s), (s * 5.6 - 1.4, 2.0, -1.4), (2.8, 0.8, 2.8), "gold")
        c.seg(P.sb("arm", s), (s * 6.4, -0.6, 0.8), (s * 9.0, 1.8, 2.4), 2.2, "water", wz=0.4)
        for k, a in enumerate((58, 84, 110)):                                                          # fins for ears
            r = math.radians(a)
            c.seg(P.sb("ear", s), (s * 4.8, 10.4, 0.4), (s * (4.8 + math.sin(r) * (5.6 - 0.8 * k)), 10.4 + math.cos(r) * (5.6 - 0.8 * k), 1.6), 1.9, "water", wz=0.5)
        for k, (x, y, z, ex, ey, ez, w) in enumerate(((1.6, 15.2, -4.4, 5.6, 9.0, -5.1, 2.2), (4.4, 15, -2.6, 6.2, 4.0, -3.4, 2.6), (4.8, 14, 0.4, 7.2, -1.0, 0.6, 3.0),
                                                      (3.6, 14, 3.2, 6.2, -5.0, 5.0, 3.6), (1.2, 14, 4.2, 1.8, -7.0, 7.4, 3.6))):
            c.seg("hair", (s * x, y, z), (s * ex, ey, ez), w, "hair" if k % 2 else "hair2", wz=1.6)
    c.cube("hair", (-5.3, 8.0, -1.4), (10.6, 7.8, 6.6), "hair")
    for k, h in ((-2, 2.0), (-1, 3.2), (0, 4.8), (1, 3.2), (2, 2.0)):                                  # a shell tiara
        c.seg("crown", (k * 1.5, 14.8, -4.2 + abs(k) * 0.3), (k * 2.3, 14.8 + h, -4.6), 1.4, "coral" if k % 2 else "gold", wz=0.8)
    c.cube("crown", (-0.7, 15.0, -5.4), (1.4, 1.4, 0.8), "white")
    belt(c, 7.0, 4.8, sash=None)
    for b, y, h, w in (("tail1", -7.4, 4.8, 6.2), ("tail2", -11.2, 4.6, 4.8), ("tail3", -14.6, 4.0, 3.2)):
        c.cube(b, (-w / 2, y, -w * 0.38), (w, h, w * 0.76), "scale")
    for s in SIDES:
        c.seg("tail1", (s * 2.8, -4.0, 0), (s * 5.4, -7.4, 1.0), 2.0, "water", wz=0.5)
        c.chain("tail4", [(0, -14.2, 0), (s * 3.0, -16.6, 0.4), (s * 6.8, -17.6, 1.2)], 3.0, 2.2, "water", 0.3)
    c.seg("tail4", (0, -14.4, 0), (0, -17.6, 0.3), 2.2, "water", wz=0.6)
    c.recipe(P.WEAPON["trident"], HAND[0] + 4, HAND[1] - 0.5, 0)


@djinn
def focalor(c):
    """Magi: a very handsome man, long hair standing out with feathers round the body, much jewellery, feather marks under the eyes."""
    head(c, "sly", brow="hair", mouth="smile", marks=((3, 12, "glow"), (4, 13, "glow"), (5, 12, "glow"), (4, 12, "cloth"), (5, 13, "cloth"), (6, 12, "cloth")))
    torso(c, "slim", claws=None, marks=((6, 3, "cloth"), (5, 4, "cloth"), (6, 5, "cloth"), (4, 5, "cloth")))
    necklace(c, 5.6, 1.4, 5.4, -2.6, False)
    necklace(c, 4.8, 2.8, 6.4, -2.7)
    for s in SIDES:
        for k, (x, y, z, ex, ey, ez, w) in enumerate(((1.4, 15.2, -4.2, 6.4, 13.4, -5.0, 2.0), (3.4, 15.2, -2.4, 9.0, 14.4, -1.6, 2.4), (4.6, 14, 0.4, 10.4, 10.4, 1.6, 2.6),
                                                      (4.4, 12, 2.6, 9.8, 5.0, 4.0, 2.8), (3.4, 11, 4.2, 7.0, -1.4, 6.6, 3.0), (1.2, 13, 4.4, 2.0, -3.6, 8.0, 3.2), (1.6, 15.2, 0, 4.4, 19.2, 3.4, 2.6))):
            c.seg("hair", (s * x, y, z), (s * ex, ey, ez), w, "hair" if k % 2 else "hair2", wz=1.7)
        for k, (y, ex, ey) in enumerate(((12.4, 9.4, 16.4), (11.0, 10.2, 13.2), (9.6, 9.6, 9.8))):    # feathers stuck in the hair
            c.seg(P.sb("ear", s), (s * 4.8, y, -1.4), (s * ex, ey, -1.0), 1.5, "feather" if k != 1 else "gold", wz=0.4)
        c.cube(P.sb("ear", s), (s * 5.4 - 0.5, 6.8, -1.2), (1.0, 2.4, 1.0), "gold")
        feather_wing(c, "back", s, (s * 2.2, 4.2, 3.2), n=7, a0=165, a1=34, length=15)
        feather_wing(c, P.sb("arm", s), s, (s * 5.8, 1.0, 1.4), n=3, a0=170, a1=110, length=5.5, w=1.6)
    c.cube("hair", (-5.3, 8.6, -1.2), (10.6, 7.0, 6.2), "hair")
    c.cube("crown", (-5.4, 13.9, -4.9), (10.8, 1.0, 9.8), "gold")
    c.cube("hair", (-4.6, 14.6, -4.2), (9.2, 1.2, 8.4), "hair")
    c.cube("crown", (-0.8, 13.9, -5.8), (1.6, 1.4, 0.8), "gem")
    belt(c, 6.2, 4.6)
    for b, y, n, r, ln, w in (("tail1", -3.2, 8, 2.7, 6.4, 2.4), ("tail2", -7.4, 6, 1.9, 5.8, 2.2), ("tail3", -11, 5, 1.3, 5.0, 1.8), ("tail4", -14, 3, 0.6, 5.0, 1.5)):
        for k in range(n):                                                                            # a skirt of long feathers
            a = 2 * math.pi * (k + 0.5) / n
            c.seg(b, (math.cos(a) * r, y, math.sin(a) * r * 0.8), (math.cos(a) * r * 1.35, y - ln, math.sin(a) * r * 1.1), w, "feather" if k % 2 else "cloth", wz=0.7)
    c.recipe(P.WEAPON["glaive"], HAND[0] + 4, HAND[1] - 0.5, 0)


@djinn
def zagan(c):
    """The forest: a mask of bark with lit eyes, antlers with leaves, long dark hair, a body of roots, flowers. (Follows his masked, antlered equip.)"""
    head(c, "lit", brow=None, mouth="line", third=False)
    c.cube("head", (-5.1, 12.6, -4.7), (10.2, 2.6, 2.0), "hair")
    c.cube("brow", (-4.6, 7.0, -5.4), (9.2, 8.2, 1.2), "bone", art={"front": mask})
    c.seg("brow", (0, 7.4, -5.0), (0, 4.6, -5.6), 3.4, "bone", wz=1.0)
    torso(c, "slim", waist="vine", fore="vine", claws="wood", pads=None, bracer="gold", marks=((6, 2, "cloth"), (5, 3, "cloth"), (6, 5, "cloth")))
    for s in SIDES:
        b = P.sb("horn", s)
        c.chain(b, [(s * 3.0, 14.8, -0.6), (s * 5.6, 18.0, 0), (s * 6.4, 22.0, 0.4), (s * 9.0, 25.4, 0)], 1.9, 1.0, "wood")
        c.chain(b, [(s * 5.8, 18.4, 0), (s * 9.2, 19.6, -1.2), (s * 11.0, 22.4, -1.4)], 1.3, 0.8, "wood")
        c.seg(b, (s * 6.4, 21.6, 0.4), (s * 4.0, 24.8, 1.0), 1.0, "wood")
        for x, y, z in ((9.0, 25.2, 0), (11.0, 22.2, -1.4), (4.0, 24.6, 1.0), (8.4, 19.2, -1.0)):
            c.cube(b, (s * x - 1.2, y, z - 0.9), (2.4, 1.6, 1.8), "leaf", rot=(0, 30, s * 20), pivot=(s * x, y, z))
        c.cube(b, (s * 5.4 - 1.2, 16.2, -2.4), (2.4, 2.4, 1.2), "petal", rot=(0, 0, 45), pivot=(s * 5.4, 17.4, -1.8))
        c.cube(b, (s * 5.4 - 0.5, 16.9, -2.8), (1.0, 1.0, 0.6), "gold")
        for k, (x, y, z, ex, ey, ez, w) in enumerate(((4.0, 15, -3.6, 6.0, 6.0, -4.4, 2.2), (4.8, 14.4, -0.6, 7.0, 1.0, -0.6, 2.8), (4.2, 14, 2.8, 6.0, -3.0, 4.6, 3.4), (1.4, 14.4, 4.2, 1.8, -5.0, 6.6, 3.4))):
            c.seg("hair", (s * x, y, z), (s * ex, ey, ez), w, "hair" if k % 2 else "hair2", wz=1.6)
        for k, (x, y, z, a) in enumerate(((5.8, 5.6, 0, 60), (6.4, 5.0, 1.4, 88), (5.0, 6.0, -1.6, 40), (6.2, 4.4, -1.6, 104))):    # leaves on the shoulders
            r = math.radians(a)
            c.seg(P.sb("arm", s), (s * x, y, z), (s * (x + math.sin(r) * 4), y + math.cos(r) * 4, z), 2.4, "leaf", wz=0.6)
        c.chain(P.sb("arm", s), [(s * 7.2, 2.6, -1.4), (s * 4.4, 1.2, -1.8), (s * 7.2, -0.4, -1.6)], 0.7, 0.7, "leaf")
    c.cube("hair", (-5.3, 8.0, -1.0), (10.6, 7.6, 6.0), "hair")
    for k in range(5):
        c.seg("hair", (-4 + 2 * k, 15.2, -2 + (k % 2) * 3), (-5 + 2.5 * k, 17.0, -1 + (k % 2) * 3), 2.6, "leaf", wz=1.6)
    flower(c, "body", (0, 3.6, -3.0), 2.4)
    belt(c, 6.2, 4.6, sash="leaf")
    for b, y, n, r, ln, w in (("tail1", -3.2, 7, 2.4, 5.0, 2.2), ("tail2", -7.4, 5, 1.8, 4.6, 2.0), ("tail3", -11, 4, 1.2, 4.2, 1.6), ("tail4", -14.4, 3, 0.7, 4.4, 1.1)):
        for k in range(n):                                                                            # roots that twist round each other
            a, a2 = 2 * math.pi * k / n, 2 * math.pi * k / n + 0.7
            c.seg(b, (math.cos(a) * r, y, math.sin(a) * r), (math.cos(a2) * r * 0.75, y - ln, math.sin(a2) * r * 0.75), w, "vine" if k % 3 else "wood")
        a = y * 1.3
        c.seg(b, (math.cos(a) * r, y - 1.6, math.sin(a) * r), (math.cos(a) * (r + 3), y - 0.2, math.sin(a) * (r + 3)), 1.9, "leaf", wz=0.5)
    c.recipe(P.WEAPON["bloom_staff"], HAND[0] + 4, HAND[1] - 0.5, 0)


def mask(b, g, p):
    """A bark mask: slanted lit eyes, carved lines."""
    h, w = b.shape[:2]
    ink = np.array((44, 30, 30))
    for s in SIDES:
        def d(x, y, c, lit=0):
            xx = w // 2 + x if s > 0 else w // 2 - 1 - x
            dot(b, xx, y, c)
            if lit:
                dot(g, xx, y, np.array(c) * lit)
        for x in range(1, 7):
            for y in range(6, 11):
                d(x, y, ink)
        for x, y in ((2, 8), (3, 8), (3, 7), (4, 8), (4, 7), (5, 7), (3, 9), (4, 9)):
            d(x, y, p["eye"], 0.9)
        for x, y in ((0, 1), (0, 2), (0, 3), (1, 4), (2, 3), (3, 2), (4, 1), (7, 5), (7, 11), (6, 12), (5, 13), (0, 11), (0, 13), (1, 14)):
            d(x, y, p["cloth"])


def flower(c, bone, at, r, sw="petal"):
    for k in range(6):
        a = math.pi * k / 3
        c.seg(bone, at, (at[0] + math.cos(a) * r, at[1] + math.sin(a) * r, at[2] - 0.7), r * 0.72, sw, wz=0.5)
    c.cube(bone, (at[0] - r * 0.28, at[1] - r * 0.28, at[2] - 0.9), (r * 0.56, r * 0.56, 0.7), "gold")


@djinn
def zepar(c):
    """Magi: an imp with a potbelly, horns, bat wings and a mischievous smile."""
    head(c, "sly", brow="cloth", mouth="grin", marks=((8, 13, "cloth"), (7, 13, "cloth")))
    torso(c, "stout", claws="bone", pads=None, bracer="gold")
    c.cube("body", (-0.5, 0.2, -5.2), (1.0, 1.0, 0.3), "skin2")
    necklace(c, 5.6, 2.2, 7.6, -3.6)
    for s in SIDES:
        c.chain(P.sb("horn", s), [(s * 3.0, 14.6, -1.4), (s * 6.6, 16.6, -2.0), (s * 9.0, 19.6, -2.4), (s * 8.2, 23.0, -2.6), (s * 5.8, 24.8, -2.6)], 2.8, 1.0, "bone")
        c.cube(P.sb("horn", s), (s * 4.0 - 1.7, 14.4, -3.2), (3.4, 1.2, 3.4), "gold")
        c.chain(P.sb("ear", s), [(s * 4.8, 10.4, 0), (s * 9.0, 11.4, 0.8), (s * 11.4, 13.4, 1.4)], 3.0, 1.6, "skin", 0.4)
        c.ring(P.sb("ear", s), (s * 8.0, 8.8, 0.6), 0.9, 6, 0.6, 0.6, "gold")
        bat_wing(c, "back", s, big=0.86, y=3.0, z=4.0)
        c.cube("tail1", (s * 3.0 - 1.9, -8.0, -2.2), (3.8, 5.6, 4.4), "cloth")                       # short legs in baggy trousers, clawed feet
        c.cube("tail1", (s * 3.0 - 1.5, -9.2, -1.8), (3.0, 1.2, 3.6), "gold")
        c.cube("tail1", (s * 3.0 - 1.6, -10.8, -3.6), (3.2, 1.8, 5.4), "skin")
        for k in (-1, 0, 1):
            c.seg("tail1", (s * 3.0 + k, -10.2, -3.4), (s * 3.0 + k, -10.8, -4.8), 0.7, "bone")
    c.cube("hair", (-1.4, 15.0, -3.0), (2.8, 1.6, 7.0), "hair")
    for k in range(4):
        c.seg("hair", (0, 15.2, -2.6 + 2.2 * k), (0, 18.4 - 0.5 * k, -1.0 + 2.6 * k), 2.0, "hair2" if k % 2 else "hair", wz=1.8)
    c.cube("body", (-5.2, -4.2, -4.6), (10.4, 1.6, 8.6), "gold")
    c.cube("body", (-1.6, -4.6, -5.2), (3.2, 2.4, 0.9), "gold")
    c.cube("body", (-0.9, -4.0, -5.5), (1.8, 1.4, 0.5), "gem")
    c.cube("tail1", (-2.0, -8.4, -4.8), (4.0, 4.4, 0.5), "cloth2")
    c.chain("tail2", [(0, -5.0, 3.6), (1.2, -8.0, 6.4), (3.4, -9.0, 8.4)], 1.4, 1.1, "skin")         # an imp's tail
    c.chain("tail3", [(3.4, -9.0, 8.4), (6.0, -7.4, 9.0), (7.0, -4.4, 9.0)], 1.0, 0.8, "skin")
    c.seg("tail4", (7.0, -4.6, 9.0), (7.4, -0.8, 9.0), 2.6, "cloth", wz=0.8)
    c.recipe(P.WEAPON["axe"], HAND[0] + 4, HAND[1] - 0.5, 0)


# ---- the second six
def locks(c, table, tones=("hair2", "hair"), wz=1.6):
    """Locks of hair, mirrored: (x, y, z, end x, end y, end z, width)."""
    for s in SIDES:
        for k, (x, y, z, ex, ey, ez, w) in enumerate(table):
            c.seg("hair", (s * x, y, z), (s * ex, ey, ez), w, tones[k % 2], wz=wz)


def hair_cap(c, low=8.0, sw="hair"):
    c.cube("hair", (-5.3, low, -1.2), (10.6, 15.7 - low, 6.4), sw)


def muzzle(c, long=3.0, sw="skin", under="bone", teeth=True, y=7.0, w=5.0):
    """A beast's snout with a dark nose."""
    c.cube("brow", (-w / 2, y + 0.8, -4.5 - long), (w, 2.6, long + 0.2), sw)
    c.cube("brow", (-w / 2 + 0.4, y - 0.5, -4.2 - long * 0.9), (w - 0.8, 1.4, long * 0.9), under)
    c.cube("brow", (-1.0, y + 2.4, -4.9 - long), (2.0, 1.2, 1.0), "black")
    if teeth:
        for s in SIDES:
            for k in range(max(1, int(long / 1.6))):
                c.cube("brow", (s * (w / 2 - 0.3) - 0.3, y + 0.1, -4.4 - long + 0.5 + 1.5 * k), (0.6, 1.0, 0.6), "white")


def beast_ears(c, h, w, tilt, inner="petal", x=3.4):
    for s in SIDES:
        e = (s * (x + math.sin(math.radians(tilt)) * h), 14.6 + math.cos(math.radians(tilt)) * h, 0.6)
        m = tuple((s * x, 14.6, 0)[i] * 0.4 + e[i] * 0.6 for i in range(3))
        c.seg(P.sb("ear", s), (s * x, 14.4, 0), m, w, "skin", wz=1.4)
        c.seg(P.sb("ear", s), m, e, w * 0.6, "skin", wz=1.1)
        c.seg(P.sb("ear", s), (s * x, 14.8, -0.7), m, w * 0.5, inner, wz=0.4)


def beast_tail(c, sw, ridge=None, sizes=((5.8, 4.6), (4.6, 4.4), (3.4, 4.0), (2.0, 4.0)), tip=None):
    y = -2.6
    for k, (w, h) in enumerate(sizes):
        b = "tail%d" % (k + 1)
        y -= h - 0.4
        c.cube(b, (-w / 2, y, -w / 2 + 0.3), (w, h, w), tip if tip and k == 3 else sw)
        if ridge:
            c.seg(b, (0, y + h * 0.5, w / 2), (0, y + h, w / 2 + 2.4), 1.6, ridge, wz=1.2)


@djinn
def paimon(c):
    """Magi: a full-figured woman, long hair, pointed ears, marks round the eyes, very long nails, many earrings. The wind carries her skirt."""
    head(c, "sly", brow="hair", mouth="lips", marks=((7, 10, "cloth"), (8, 9, "cloth"), (7, 12, "cloth"), (6, 12, "cloth"), (3, 12, "cloth"), (3, 13, "cloth")))
    torso(c, "lady", claws="cloth", pads=None, bracer="gold")
    c.cube("body", (-3.8, 1.8, -3.5), (7.6, 3.0, 2.2), "cloth")
    c.cube("body", (-3.9, 1.5, -3.6), (7.8, 0.7, 2.4), "gold")
    necklace(c, 5.6, 1.2, 5.6, -2.7, False)
    locks(c, ((1.2, 15.2, -4.4, 6.0, 11.6, -5.0, 2.4), (4.0, 15.2, -2.8, 7.4, 6.0, -3.0, 2.8), (4.8, 14, 0.4, 9.0, 0.0, 1.0, 3.4), (3.8, 14, 3.2, 8.0, -6.0, 5.0, 4.0), (1.4, 14, 4.2, 2.6, -9.0, 7.6, 4.2),
              (2.0, 15.0, 0, 4.0, 17.6, 3.0, 3.2)))
    hair_cap(c)
    for s in SIDES:
        c.chain(P.sb("ear", s), [(s * 4.8, 10.2, 0), (s * 8.0, 11.4, 0.6), (s * 10.6, 13.6, 1.2)], 1.9, 0.9, "skin", 0.5)
        for k in range(4):
            c.cube(P.sb("ear", s), (s * (5.6 + 1.3 * k) - 0.4, 8.4 + 0.75 * k - 0.6 * (k == 0), 0.0), (0.8, 1.6 + 0.5 * (k == 0), 0.8), "gold")
        c.seg("scarf", (s * 4.6, 3.6, 2.0), (s * 9.4, -2.2, 4.0), 2.6, "wind", wz=0.4)                # a sash that floats
        c.seg("scarf", (s * 9.4, -2.2, 4.0), (s * 7.4, -8.4, 5.0), 2.2, "wind", wz=0.4)
        for k in (-1, 0, 1):
            c.seg(P.sb("hand", s), (s * 5.6 + k * 0.8, -4.0, -0.8), (s * 5.6 + k * 1.1, -7.6, -2.0), 0.5, "cloth", over=0)
    c.recipe(lambda q: [q.seg("crown", (k * 1.5, 14.6, -4.4), (k * 2.0, 17.6 - abs(k) * 0.9, -4.8), 1.0, "gold", wz=0.7) for k in (-2, -1, 0, 1, 2)])
    c.cube("crown", (-5.4, 13.8, -4.9), (10.8, 0.9, 3.0), "gold")
    belt(c, 7.0, 4.8, sash="cloth2")
    for b, y, n, r, ln, w in (("tail1", -3.4, 8, 2.6, 5.4, 2.6), ("tail2", -7.8, 6, 2.2, 4.8, 2.4), ("tail3", -11.4, 5, 1.7, 4.4, 2.0), ("tail4", -14.6, 4, 1.0, 4.6, 1.5)):
        for k in range(n):                                                                            # a skirt that turns into a whirl
            a = 2 * math.pi * k / n + y
            c.seg(b, (math.cos(a) * r, y, math.sin(a) * r), (math.cos(a + 0.8) * r * 1.1, y - ln, math.sin(a + 0.8) * r * 1.1), w, "cloth2" if k % 2 else "wind", wz=0.8)
    c.recipe(P.WEAPON["moon_glaive"], HAND[0] + 4, HAND[1] - 0.5, 0)


@djinn
def valefor(c):
    """Magi: a beast that can be towering or tiny. This is the tiny one: long ears, a snout, a ruff of fur, a thief's scarf, three keys on his tail."""
    head(c, "sly", brow="hair", mouth=None, marks=((7, 13, "white"), (8, 12, "white"), (8, 14, "white")))
    muzzle(c, 2.6)
    beast_ears(c, 9.5, 3.4, 24)
    torso(c, "slim", claws="bone", pads=None, bracer="gold", fore="hair")
    for k in range(9):                                                                                # the ruff
        a = 2 * math.pi * k / 9
        c.seg("scarf", (math.cos(a) * 2.6, 6.4, math.sin(a) * 2.4), (math.cos(a) * 6.0, 3.0, math.sin(a) * 5.4), 3.2, "white" if k % 2 else "hair2", wz=2.2)
    c.cube("scarf", (-3.4, 5.4, -3.2), (6.8, 1.8, 6.4), "crimson")
    for s in SIDES:
        c.chain("cape", [(s * 1.4, 6.0, 3.0), (s * 3.4, 2.4, 6.4), (s * 3.0, -2.6, 8.2)], 2.6, 2.0, "crimson", 0.3)
        c.seg("hair", (s * 1.6, 15, -3.6), (s * 3.6, 17.4, -3.0), 2.0, "hair2")
        c.seg("hair", (s * 4.6, 9.0, -1.5), (s * 7.2, 7.4, -1.0), 2.4, "white", wz=2.0)
        c.seg("brow", (s * 1.8, 8.8, -6.0), (s * 6.0, 9.4, -5.6), 0.35, "white")                     # whiskers
    c.seg("hair", (0, 15, -3.8), (0, 18.6, -3.2), 2.4, "hair")
    belt(c, 6.2, 4.6, sash="crimson")
    c.cube("hair", (-5.2, 7.0, 0.4), (10.4, 8.6, 5.0), "hair")                                        # fur down the back of the head
    locks(c, ((4.8, 13.6, 0.8, 7.8, 11.0, 2.6, 2.8), (4.8, 11.0, 1.4, 7.4, 6.4, 3.2, 3.0), (3.0, 13.4, 4.6, 5.0, 6.0, 7.6, 3.4), (1.0, 14.6, 4.4, 1.4, 4.6, 8.4, 3.4)))
    c.cube("tail1", (-2.4, -6.6, -2.0), (4.8, 4.0, 4.4), "hair")                                      # a great brush of a tail: tufts that stand off it, a white tip
    for b, y, n, r0, r1, ln, w, sw in (("tail2", -5.6, 8, 1.6, 4.6, 4.6, 3.0, "hair"), ("tail3", -8.8, 8, 2.8, 5.0, 4.6, 3.2, "hair2"), ("tail3", -12.0, 7, 3.0, 3.6, 4.2, 3.0, "hair"),
                                       ("tail4", -14.6, 6, 2.0, 1.2, 5.4, 2.6, "white")):
        c.cube(b, (-r0 - 0.6, y - ln, -r0 - 0.6), (2 * r0 + 1.2, ln, 2 * r0 + 1.2), sw)
        for k in range(n):
            a = 2 * math.pi * (k + 0.5 * (y < -8)) / n
            c.seg(b, (math.cos(a) * r0, y, math.sin(a) * r0), (math.cos(a) * r1, y - ln, math.sin(a) * r1), w, sw, wz=w * 0.8)
    for k, (x, z) in enumerate(((-3.6, -3.6), (3.6, -3.6), (0, -4.6))):
        c.cube("tail2", (x - 0.8, -8.8, z - 0.9), (1.6, 1.6, 0.6), "gold")
        c.cube("tail2", (x - 0.3, -11.6, z - 0.8), (0.6, 3.0, 0.5), "gold")
        c.cube("tail2", (x, -11.6, z - 0.8), (1.1, 0.6, 0.5), "gold")
    c.recipe(P.WEAPON["daggers"], HAND[0] + 4, HAND[1] - 0.5, 0)


@djinn
def vepar(c):
    """Magi: a lady with an insect's feelers, moth's wings, earrings and a necklace."""
    head(c, "calm", brow="hair", mouth="lips", marks=((7, 12, "petal"), (6, 12, "petal"), (8, 11, "petal")))
    torso(c, "lady", claws=None, pads=None)
    necklace(c, 5.4, 1.6, 5.6, -2.6)
    locks(c, ((1.4, 15.2, -4.4, 5.8, 10.4, -5.0, 2.4), (4.4, 15, -2.6, 6.6, 7.2, -3.0, 2.8), (4.8, 14, 0.6, 7.0, 4.4, 1.2, 3.2), (3.2, 14, 3.4, 4.8, 3.0, 5.6, 3.6), (1.2, 14.6, 3.8, 1.6, 2.4, 6.4, 3.6)))
    hair_cap(c)
    for s in SIDES:
        c.chain(P.sb("horn", s), [(s * 1.6, 15.0, -3.6), (s * 3.2, 18.6, -5.2), (s * 6.4, 21.4, -5.8), (s * 10.0, 21.8, -5.2)], 0.8, 0.7, "hair")
        for x, y, z, a in ((3.4, 18.9, -5.2, 70), (4.8, 20.2, -5.5, 40), (6.4, 21.3, -5.8, 20), (8.2, 21.7, -5.5, 0), (9.8, 21.8, -5.2, -20)):    # feathered feelers
            r = math.radians(a)
            c.seg(P.sb("horn", s), (s * x, y, z), (s * (x - math.sin(r) * 2.4), y + math.cos(r) * 2.4, z), 0.8, "petal", wz=0.4)
        for k, (ex, ey, w, sw) in enumerate(((17.0, 13.0, 5.0, "wing"), (17.6, 8.0, 5.6, "petal"), (14.4, 3.4, 5.0, "wing"), (11.2, -4.6, 4.8, "petal"), (7.4, -8.6, 4.0, "wing"))):
            y0 = 4.4 if k < 3 else 2.0
            m = (s * (2.0 + (ex - 2) * 0.55), y0 + (ey - y0) * 0.55, 4.2 + 0.24 * k)
            e = (s * ex, ey, 5.2 + 0.24 * k)
            c.seg("back", (s * 1.6, y0, 3.2 + 0.24 * k), m, w * 0.62, sw, wz=0.4)
            c.seg("back", m, e, w, sw, wz=0.4)
            c.seg("back", (e[0] * 0.93, y0 + (ey - y0) * 0.93, e[2]), (e[0] * 1.06, y0 + (ey - y0) * 1.06, e[2]), w * 0.94, "bone", wz=0.5)
            if k in (1, 3):
                c.cube("back", (m[0] * 1.3 - 1.2, y0 + (m[1] - y0) * 1.42 - 1.2, 4.3 + 0.24 * k), (2.4, 2.4, 0.9), "gem", rot=(0, 0, 45), pivot=(m[0] * 1.3, y0 + (m[1] - y0) * 1.42, 4.6))
        c.cube(P.sb("ear", s), (s * 5.5 - 0.6, 6.6, -1.4), (1.2, 3.2, 1.2), "gold")
        c.cube(P.sb("arm", s), (s * 5.6 - 1.5, 2.2, -1.5), (3.0, 1.0, 3.0), "petal")
    belt(c, 7.0, 4.8, sash="petal")
    for b, y, h, w, sw in (("tail1", -7.4, 5.0, 6.0, "cloth"), ("tail2", -11.0, 4.4, 5.4, "bone"), ("tail3", -14.4, 4.0, 4.2, "cloth"), ("tail4", -17.6, 3.8, 2.6, "bone")):      # a moth's ringed body
        c.cube(b, (-w / 2, y, -w / 2), (w, h, w), sw)
        c.cube(b, (-w / 2 - 0.3, y + h - 1.6, -w / 2 - 0.3), (w + 0.6, 0.8, w + 0.6), "petal")
    c.recipe(P.WEAPON["anchor"], HAND[0] + 4, HAND[1] - 0.5, 0)


@djinn
def agares(c):
    """Magi: like a fox, but with a crocodile's scales, and a third eye."""
    head(c, "stern", sw="skin", brow="cloth", mouth=None, marks=((8, 12, "cloth"), (7, 14, "cloth"), (8, 14, "cloth")))
    muzzle(c, 5.4, "scale", y=6.8, w=5.2)
    beast_ears(c, 6.4, 4.2, 16, "coral")
    torso(c, "buff", top="scale", waist="bone", sleeve="scale", fore="scale", claws="bone", pads="gold")
    c.cube("body", (-3.4, 1.2, -3.2), (6.8, 4.2, 0.6), "bone")
    c.cube("hair", (-5.2, 6.4, -1.0), (10.4, 9.0, 6.0), "scale")
    for s in SIDES:
        for k, (x, y, z, ex, ey, ez, w) in enumerate(((4.8, 12.0, -1.6, 8.8, 9.6, 0.6, 3.0), (4.8, 9.6, -1.8, 8.0, 5.8, 0.4, 3.0), (4.0, 7.6, 2.0, 6.6, 2.4, 4.0, 3.2))):
            c.seg("hair", (s * x, y, z), (s * ex, ey, ez), w, "hair" if k % 2 else "hair2", wz=1.8)
        c.cube(P.sb("arm", s), (s * 5.6 - 0.8, 5.8, 0.4), (1.6, 2.6, 1.6), "bone", rot=(30, 0, -s * 24), pivot=(s * 5.6, 5.8, 1.2))
    for k in range(5):                                                                                # plates down the spine
        y = 16.4 - 3.3 * k
        c.seg("hair" if k < 3 else "back", (0, y - 2.0, 2.4 + 0.4 * (k > 0)), (0, y + 0.6, 6.6 + 0.6 * k), 2.6, "gold" if k % 2 else "bone", wz=1.6)
    necklace(c, 5.4, 1.6, 6.8, -3.4)
    belt(c, 7.2, 5.2)
    beast_tail(c, "scale", "bone", ((6.2, 5.0), (5.0, 4.8), (3.6, 4.4), (2.2, 4.2)))
    c.recipe(P.WEAPON["harpoon"], HAND[0] + 4, HAND[1] - 0.5, 0)


@djinn
def crocell(c):
    """Magi: a crown with a horn that stands forward, a jaw guard that juts out, two stripes on each cheek, furry ears."""
    head(c, "stern", brow="hair", mouth="line", marks=((7, 12, "cloth"), (8, 12, "cloth"), (6, 14, "cloth"), (7, 14, "cloth"), (8, 14, "cloth"), (6, 12, "cloth")))
    torso(c, "buff", claws=None, pads="silver", bracer="silver")
    c.cube("brow", (-4.4, 5.0, -6.6), (8.8, 1.8, 2.6), "silver")                                      # the jaw guard
    c.seg("brow", (0, 5.4, -6.2), (0, 3.6, -8.8), 3.0, "silver", wz=1.4)
    for s in SIDES:
        c.seg("brow", (s * 4.6, 6.0, -5.6), (s * 5.4, 9.6, -1.2), 1.6, "silver", wz=1.6)
        for k, a in enumerate((52, 74, 96)):                                                          # furry ears
            r = math.radians(a)
            c.seg(P.sb("ear", s), (s * 5.0, 11.4 - k * 1.2, 0.4), (s * (5.0 + math.sin(r) * 5.0), 11.4 - k * 1.2 + math.cos(r) * 5.0, 1.6), 2.0, "white", wz=1.6)
        for k, (x, h) in enumerate(((1.8, 5.4), (3.6, 4.0), (5.2, 5.0))):
            c.seg("crown", (s * x, 14.8, -4.0 + k * 1.6), (s * (x + 0.8 + k * 0.6), 14.8 + h, -4.2 + k * 2.2), 1.8, "ice", wz=1.4)
        for k, a in enumerate((26, 54, 82)):                                                          # shards of ice on the shoulders
            r = math.radians(a)
            c.seg(P.sb("arm", s), (s * 5.6, 5.4, 0.6 - 0.6 * k), (s * (5.6 + math.sin(r) * 5.4), 5.4 + math.cos(r) * 5.4, 1.4 - 0.6 * k), 1.6, "ice", wz=1.2)
        c.cube("cape", (s * 2.8 - 2.8, -7.4, 3.0), (5.6, 13.0, 0.9), "cloth", rot=(12, 0, s * 6), pivot=(0, 5.6, 3.0))
    c.cube("crown", (-5.5, 13.6, -5.0), (11, 1.8, 10), "silver")
    c.chain("crown", [(0, 14.8, -4.8), (0, 16.4, -8.4), (0, 19.8, -10.4)], 2.4, 1.2, "ice")            # the horn
    locks(c, ((4.6, 13.4, 0.6, 6.4, 4.0, 1.4, 2.8), (3.4, 13.4, 3.4, 4.6, 0.0, 5.0, 3.2), (1.2, 13.4, 4.2, 1.6, -1.6, 6.2, 3.2)))
    hair_cap(c, 7.4)
    necklace(c, 5.4, 1.8, 7.0, -3.2)
    belt(c, 7.2, 5.2, sash="cloth2")
    for b, y, n, r, ln, w in (("tail1", -3.0, 7, 2.6, 5.6, 2.8), ("tail2", -7.4, 6, 2.0, 5.2, 2.4), ("tail3", -11.0, 5, 1.4, 4.6, 1.9), ("tail4", -14.0, 3, 0.6, 5.4, 1.4)):
        for k in range(n):                                                                            # a hanging cluster of icicles
            a = 2 * math.pi * k / n + y
            c.seg(b, (math.cos(a) * r, y, math.sin(a) * r), (math.cos(a) * r * 0.9, y - ln * (0.8 + 0.3 * (k % 2)), math.sin(a) * r * 0.9), w, "ice" if k % 2 else "cloth", wz=w * 0.8)
    c.recipe(P.WEAPON["crystal_staff"], HAND[0] + 4, HAND[1] - 0.5, 0)


def halved(b, g, p):
    """Half of the face white, half dark."""
    face("calm", brow=None, mouth="line")(b, g, p)
    w = b.shape[1]
    sk = np.array(p["skin"])
    for y in range(b.shape[0]):
        for x in range(w // 2):
            if np.abs(b[y, x, :3] - sk).max() < 70:
                b[y, x, :3] = b[y, x, :3] * 0.26 + np.array((12, 10, 30))


@djinn
def vassago(c):
    """Magi (his equip): an angel, one half of the body dark, the other white, a third eye."""
    head(c, "calm", brow=None, mouth="line")
    c.cube("head", (-5.02, 6, -4.55), (10.04, 9, 0.4), "skin", art={"front": halved})
    torso(c, "slim", top="white", waist="white", claws=None, pads=None, bracer="gold")
    for s, sw, hair, f1, f2 in ((1, "white", "white", "white", "wind"), (-1, "black", "black", "black", "shadow")):
        a = P.sb("arm", s)
        c.cube("body", (0 if s > 0 else -4.1, -3.05, -2.4), (4.1, 9.1, 4.8), sw)
        c.cube(a, (s * 5.6 - 1.6, 2.2, -1.6), (3.2, 3.9, 3.2), sw)
        c.cube(a, (s * 5.6 - 1.5, 5.2, -2.0), (3.0, 1.4, 4.0), "gold")
        for k, (x, y, z, ex, ey, ez, w) in enumerate(((0.4, 15.4, -4.2, 5.8, 11.4, -5.0, 2.6), (4.4, 15, -2.4, 6.6, 6.0, -2.8, 2.8), (4.6, 14, 1.0, 7.0, 1.0, 1.4, 3.2), (2.6, 14, 4.0, 4.0, -2.4, 6.0, 4.0))):
            c.seg("hair", (s * x, y, z), (s * ex, ey, ez), w, hair, wz=1.6)
        c.cube("hair", (0 if s > 0 else -5.3, 7.4, -1.2), (5.3, 8.3, 6.4), hair)
        feather_wing(c, "back", s, (s * 1.8, 4.6, 3.4), n=7, a0=150, a1=26, length=17, w=3.0, sw=f1, tip=f2)
        for b, y, h, w in (("tail1", -7.2, 4.6, 3.8), ("tail2", -11, 4.4, 3.0), ("tail3", -14.4, 3.8, 2.2), ("tail4", -18, 4.0, 1.3)):
            c.cube(b, (0 if s > 0 else -w, y, -w * 0.7), (w, h, w * 1.4), sw)
    for k in range(12):                                                                               # the halo
        a, d = 2 * math.pi * k / 12, 2 * math.pi * (k + 1) / 12
        c.seg("crown", (math.cos(a) * 5.4, 18.6 + math.sin(a) * 1.0, math.sin(a) * 5.0 + 1), (math.cos(d) * 5.4, 18.6 + math.sin(d) * 1.0, math.sin(d) * 5.0 + 1), 0.9, "gold")
    necklace(c, 5.4, 2.0, 5.6, -3.0)
    belt(c, 8.6, 5.4, sash="cloth")
    c.cube("tail2", (-3.2, -7.6, -2.4), (6.4, 0.8, 4.8), "gold")
    c.recipe(P.WEAPON["scythe"], HAND[0] + 4, HAND[1] - 0.5, 0)


# ---- Djinn of the anime whose looks no readable page describes: the common look of a Djinn (blue skin, third eye, gold) and what their name stands for
def hanging(c, rows, a_sw, b_sw, twist=0.0, flare=1.0, wz=0.8):
    """Strips that hang round the tail bones: (bone, y, count, radius, length, width)."""
    for b, y, n, r, ln, w in rows:
        for k in range(n):
            a = 2 * math.pi * (k + 0.5) / n + y * 0.3
            c.seg(b, (math.cos(a) * r, y, math.sin(a) * r * 0.85), (math.cos(a + twist) * r * flare, y - ln, math.sin(a + twist) * r * flare * 0.85), w, a_sw if k % 2 else b_sw, wz=w * wz)


SKIRT = (("tail1", -3.2, 8, 2.7, 5.6, 2.5), ("tail2", -7.6, 7, 2.2, 5.0, 2.3), ("tail3", -11.2, 5, 1.5, 4.6, 1.9), ("tail4", -14.4, 3, 0.6, 5.0, 1.5))


@djinn
def furfur(c):
    """A winged stag (the Furfur of legend) and a voice that breaks things: antlers hung with bells, a fawn's ears, a horn round his body."""
    head(c, "calm", brow="hair", mouth="smile", marks=((7, 12, "glow"), (5, 13, "cloth2"), (7, 14, "cloth2"), (8, 11, "cloth2")))
    torso(c, "slim", claws=None, sleeve="cloth")
    locks(c, ((1.4, 15.2, -4.4, 6.4, 12.4, -5.0, 2.2), (4.4, 15, -2.4, 7.6, 9.0, -2.0, 2.6), (4.8, 13.6, 0.8, 8.0, 5.6, 2.0, 2.8), (3.0, 13.6, 4.2, 5.0, 3.0, 6.8, 3.4), (1.0, 14, 4.4, 1.4, 1.6, 7.6, 3.2)))
    hair_cap(c)
    for s in SIDES:
        h = P.sb("horn", s)
        c.chain(h, [(s * 2.8, 14.8, -1.6), (s * 5.4, 18.4, -1.6), (s * 9.4, 20.6, -0.8), (s * 11.4, 25.0, 0.2)], 1.8, 0.9, "bone")
        for a, b in (((5.4, 18.2), (4.6, 23.0)), ((7.6, 19.8), (8.0, 24.4)), ((9.6, 21.0), (13.6, 21.8))):
            c.seg(h, (s * a[0], a[1], -1.2), (s * b[0], b[1], -1.6), 1.1, "bone")
        for x, y in ((5.8, 17.6), (9.2, 19.8), (13.0, 20.8)):                                         # bells
            c.cube(h, (s * x - 0.2, y - 1.0, -1.4), (0.4, 1.2, 0.4), "gold")
            c.cube(h, (s * x - 1.0, y - 2.8, -2.2), (2.0, 1.9, 2.0), "gold")
            c.cube(h, (s * x - 0.4, y - 3.4, -1.6), (0.8, 0.8, 0.8), "glow")
        c.chain(P.sb("ear", s), [(s * 4.8, 10.8, 0), (s * 7.8, 10.6, 0.4), (s * 10.0, 9.4, 0.8)], 2.6, 1.6, "skin", 0.5)
        feather_wing(c, "back", s, (s * 2.0, 4.6, 3.4), n=6, a0=146, a1=40, length=14, w=2.6, tip="cloth")
        c.cube("brow", (s * 5.2 - 0.6, 9.8, -4.0), (1.2, 2.6, 2.6), "gold")
    necklace(c, 5.6, 2.0, 5.8, -2.7)
    belt(c, 6.2, 4.6)
    hanging(c, SKIRT, "cloth", "cloth2", 0.3, 1.1)
    for b, y, r in (("tail2", -8.0, 4.4), ("tail3", -12.0, 3.6), ("tail4", -16.0, 2.8)):               # rings of sound round his body
        for k in range(8):
            a, d = 2 * math.pi * k / 8, 2 * math.pi * (k + 0.8) / 8
            c.seg(b, (math.cos(a) * r, y, math.sin(a) * r), (math.cos(d) * r, y + 0.7 * (-1) ** k, math.sin(d) * r), 0.6, "accent", over=0)
    c.recipe(P.WEAPON["horn"], HAND[0] + 4, HAND[1] - 0.5, 0)


@djinn
def barbatos(c):
    """The hunter: tall and broad, a hooded cloak of leaves and fur, war paint, one great plume, a quiver, his bow. (Magi only tells he is blue and strong.)"""
    head(c, "stern", brow="hair", mouth="line", marks=tuple((x, y, "white") for x in (5, 6, 7) for y in (12, 14)) + ((3, 15, "cloth"), (4, 15, "cloth"), (2, 16, "cloth")))
    torso(c, "buff", claws=None, pads=None, bracer="wood", marks=((7, 3, "white"), (6, 3, "white"), (7, 5, "white"), (6, 5, "white"), (5, 5, "white")))
    c.cube("hair", (-5.6, 7.0, -1.8), (11.2, 9.4, 7.0), "cloth")                                      # the hood
    c.cube("hair", (-5.8, 14.2, -5.0), (11.6, 2.4, 4.0), "cloth")
    c.seg("hair", (0, 15.6, 3.0), (0, 14.2, 8.6), 5.0, "cloth", wz=4.0)
    for s in SIDES:
        c.cube("hair", (s * 5.4 - 0.7, 6.4, -4.9), (1.4, 9.2, 3.4), "cloth")
        c.seg("hair", (s * 4.2, 8.0, -4.8), (s * 5.2, 2.6, -4.4), 1.8, "hair", wz=1.4)
        c.cube("hair", (s * 5.2 - 0.9, 2.0, -5.0), (1.8, 0.9, 1.8), "gold")
        for k, (a, ln) in enumerate(((38, 4.6), (66, 5.4), (96, 5.2), (126, 4.6))):                    # leaves and fur on the shoulders
            r = math.radians(a)
            c.seg(P.sb("arm", s), (s * 5.0, 5.6 - 0.5 * k, 0.8 - 0.8 * (k % 2)), (s * (5.0 + math.sin(r) * ln), 5.6 - 0.5 * k + math.cos(r) * ln, 1.4 - 1.6 * (k % 2)), 2.6, "leaf" if k % 2 else "vine", wz=1.2)
        for k in range(3):
            c.seg("cape", (s * (1.2 + 1.6 * k), 5.6, 3.0), (s * (1.8 + 2.4 * k), -6.6 + 1.6 * k, 5.4), 2.8, "leaf" if k % 2 else "cloth", wz=1.0)
        c.chain(P.sb("ear", s), [(s * 5.4, 10.6, -2.6), (s * 9.0, 12.0, -2.0)], 1.6, 1.0, "skin", 0.6)
    c.chain("crown", [(3.4, 16.0, -2.0), (6.0, 19.6, 0.6), (6.4, 23.6, 4.0), (4.4, 26.2, 7.0)], 2.4, 1.2, "white", 0.4)      # the plume
    c.cube("crown", (2.4, 14.8, -4.0), (2.2, 2.2, 1.6), "gold")
    c.seg("back", (-3.6, -1.0, 4.4), (4.6, 8.6, 5.4), 3.4, "wood", wz=2.6)                              # the quiver
    for k in range(3):
        c.seg("back", (4.0 + 0.9 * k, 8.0 - 0.7 * k, 5.2), (6.6 + 1.0 * k, 11.4 - 0.8 * k, 5.6), 1.3, "white" if k % 2 else "crimson", wz=0.5)
    c.seg("scarf", (4.6, 6.0, -3.0), (-3.4, -2.4, -2.8), 1.4, "wood", wz=0.6)
    belt(c, 7.2, 5.2, sash="leaf")
    hanging(c, SKIRT, "vine", "cloth", 0.2, 1.1)
    c.recipe(P.WEAPON["antler_bow"], HAND[0] + 4, HAND[1] - 0.5, 0)


@djinn
def gusion(c):
    """The seer who answers what was and will be: half his face behind a mirror, mirrors that float round him, a high collar. (No look of him is written down.)"""
    head(c, "closed", brow="hair", mouth="smile", marks=((3, 12, "glow"), (3, 14, "glow")))
    torso(c, "slim", top="cloth", waist="cloth", sleeve="cloth", claws=None, pads="silver", bracer="silver")
    c.cube("body", (-1.3, -2.8, -2.8), (2.6, 8.4, 0.6), "cloth2")
    locks(c, ((1.0, 15.3, -4.4, 5.8, 13.2, -5.0, 2.4), (4.6, 14.6, -2.4, 6.0, 5.4, -3.0, 2.4), (4.8, 14, 0.6, 6.2, 2.0, 1.0, 2.8), (3.2, 14, 3.4, 4.4, -2.0, 5.2, 3.4), (1.2, 14, 4.2, 1.6, -4.4, 6.2, 3.2)))
    hair_cap(c)
    c.cube("brow", (-5.2, 8.6, -5.3), (4.6, 4.6, 0.9), "ice")                                          # the mirror over one eye
    c.cube("brow", (-5.6, 8.2, -5.0), (5.4, 5.4, 0.6), "silver")
    for k in range(-2, 3):                                                                            # panes of glass, a crown
        c.seg("crown", (k * 1.9, 14.8, -3.6 + abs(k) * 0.7), (k * 3.0, 20.6 - abs(k) * 1.2, -4.0 + abs(k) * 0.9), 1.9, "ice", wz=0.5)
        c.cube("crown", (k * 1.9 - 1.0, 14.4, -4.6 + abs(k) * 0.7), (2.0, 1.0, 1.4), "silver")
    for s in SIDES:
        c.seg("scarf", (s * 2.6, 5.0, -2.6), (s * 5.4, 8.6, -1.0), 2.6, "cloth2", wz=0.7)
        c.cube(P.sb("arm", s), (s * 5.6 - 1.9, -3.4, -1.9), (3.8, 3.4, 3.8), "cloth2")
        c.cube(P.sb("ear", s), (s * 5.5 - 0.5, 6.8, -1.0), (1.0, 3.4, 1.0), "silver")
    for k, (a, y, r, h) in enumerate(((0.1, 6.0, 11.0, 6.0), (2.2, 1.6, 10.6, 4.6), (4.1, 4.2, 11.4, 5.4))):    # mirrors in orbit
        x, z = math.cos(a) * r, math.sin(a) * r
        c.cube("acc", (x - 2.0, y - 0.5, z - 0.4), (4.0, h + 1.0, 0.8), "silver", rot=(0, 90 - math.degrees(a), 8), pivot=(x, y, z))
        c.cube("acc", (x - 1.5, y, z - 0.55), (3.0, h, 1.1), "ice", rot=(0, 90 - math.degrees(a), 8), pivot=(x, y, z))
    necklace(c, 5.8, 1.6, 5.4, -3.0)
    belt(c, 6.4, 4.8, sash="cloth2")
    robe(c, trim="silver", end="water")
    hanging(c, (("tail4", -15.4, 6, 1.6, 4.4, 1.6),), "water", "wind", 0.8)
    c.recipe(P.WEAPON["mirror_rapier"], HAND[0] + 4, HAND[1] - 0.5, 0)


def small_face(kind):
    """A theatre mask, 8 x 10 texels: 'laugh' or 'weep'."""
    def paint(b, g, p):
        h, w = b.shape[:2]
        ink = np.array((40, 24, 52))
        for x in (0, 1):
            for xx in (w // 2 - 2 - x, w // 2 + 1 + x):
                dot(b, xx, 3 + (x if kind == "weep" else 1 - x), ink)
                dot(b, xx, 4, ink)
        for x in range(-2, 2):
            dot(b, w // 2 + x, 7 + (0 if (x in (-2, 1)) == (kind == "laugh") else 1), ink)
    return paint


@djinn
def dantalion(c):
    """Magi: a lady; her vessel is a fan with a golden handle and black feathers. Legend: many faces, a book in her hand. Fans of black feathers stand behind her."""
    head(c, "sly", brow="hair", mouth="lips", marks=((7, 12, "cloth"), (6, 13, "glow")))
    torso(c, "lady", claws=None, pads=None)
    c.cube("body", (-3.8, 1.6, -3.4), (7.6, 3.2, 2.0), "cloth")
    necklace(c, 5.6, 1.4, 5.2, -2.6)
    locks(c, ((1.2, 15.2, -4.4, 5.8, 12.0, -5.0, 2.4), (4.6, 14.8, -2.6, 5.8, 6.4, -3.6, 2.2)))
    hair_cap(c)
    for s in SIDES:
        c.cube("hair", (s * 4.6 - 2.1, 15.0, -0.4), (4.2, 4.0, 4.2), "hair")                           # two knots with gold pins
        c.seg("hair", (s * 2.4, 16.0, 1.6), (s * 9.4, 20.0, 1.6), 0.7, "gold")
        c.cube("hair", (s * 9.4 - 0.8, 19.6, 0.8), (1.6, 1.6, 1.6), "gem")
        for k in range(7):                                                                            # fans of black feathers
            a = math.radians(18 + 21 * k)
            x, y = s * 2.0, 4.0
            m, e = (x + s * math.sin(a) * 9.0, y + math.cos(a) * 9.0), (x + s * math.sin(a) * 13.0, y + math.cos(a) * 13.0)
            c.seg("back", (x, y, 3.4 + 0.2 * k), (m[0], m[1], 4.6 + 0.2 * k), 2.6, "black", wz=0.5)
            c.seg("back", (m[0], m[1], 4.6 + 0.2 * k), (e[0], e[1], 5.0 + 0.2 * k), 3.0, "petal", wz=0.5)
            c.cube("back", (m[0] * 1.0 - 0.8, m[1] - 0.8, 4.2 + 0.2 * k), (1.6, 1.6, 0.6), "gold")
        c.cube(P.sb("arm", s), (s * 5.6 - 1.9, -3.4, -1.8), (3.8, 5.4, 3.8), "cloth")                  # long sleeves
        c.cube(P.sb("arm", s), (s * 5.6 - 2.1, -3.8, -2.0), (4.2, 1.0, 4.2), "gold")
    for k, (a, y, kind, sw) in enumerate(((-0.6, 9.0, "laugh", "white"), (3.8, 9.6, "weep", "gold"), (1.6, 0.0, "laugh", "petal"))):      # the other faces
        x, z = math.cos(a) * 11, math.sin(a) * 8 - 2
        c.cube("acc", (x - 2.0, y, z - 0.5), (4.0, 5.0, 1.0), sw, art={"front": MASKS[kind]}, rot=(0, 0, 10 * (-1) ** k), pivot=(x, y, z))
    belt(c, 7.0, 4.8, sash="cloth2")
    hanging(c, SKIRT, "cloth", "cloth2", 0.0, 1.15)
    c.recipe(P.WEAPON["tome_staff"], HAND[0] + 4, HAND[1] - 0.5, 0)


MASKS = {k: small_face(k) for k in ("laugh", "weep")}


@djinn
def alloces(c):
    """The knight with a lion's face (the Alloces of legend): a mane like flames, a snout, a warrior's plates, a tail with a tuft of fire."""
    head(c, "stern", brow="hair", mouth=None, marks=((7, 13, "hair"), (8, 12, "hair")))
    muzzle(c, 1.8, "skin", "white", y=6.8, w=5.6)
    torso(c, "buff", claws="bone", fore="skin")
    for ring_r, n, w, ln, z, sw in ((4.6, 14, 3.4, 5.6, -2.0, "hair"), (4.4, 13, 3.6, 7.4, 1.0, "hair2"), (4.0, 12, 3.8, 8.6, 3.6, "hair")):
        for k in range(n):                                                                            # the mane, three rings round the head
            a = 2 * math.pi * (k + 0.5 * (z > 0)) / n
            x, y = math.cos(a), math.sin(a)
            up = 1.0 if y > -0.4 else 0.72
            c.seg("hair", (x * ring_r, 10.6 + y * ring_r, z), (x * (ring_r + ln * 0.62), 10.6 + y * (ring_r + ln * 0.62 * up), z + 2.2), w, sw, wz=1.4)
    for s in SIDES:
        c.cube(P.sb("ear", s), (s * 4.4 - 1.4, 14.4, -3.2), (2.8, 2.6, 1.6), "skin")
        c.cube(P.sb("ear", s), (s * 4.4 - 0.8, 14.8, -3.5), (1.6, 1.6, 0.6), "petal")
        c.cube(P.sb("arm", s), (s * 6.0 - 2.4, 5.0, -2.6), (4.8, 2.4, 5.2), "gold")
        c.cube(P.sb("arm", s), (s * 6.4 - 2.2, 3.4, -2.4), (4.4, 1.8, 4.8), "crimson")
        c.seg(P.sb("arm", s), (s * 7.0, 7.0, 0), (s * 9.6, 10.0, 0.6), 1.4, "gold")
    c.cube("hair", (-4.6, 6.2, 4.0), (9.2, 9.2, 2.6), "hair")
    c.seg("hair", (0, 11.4, 5.6), (0, 2.0, 7.6), 5.0, "hair2", wz=2.2)
    c.cube("body", (-4.4, 0.8, -3.4), (8.8, 4.0, 1.0), "gold")
    c.cube("body", (-1.5, 1.2, -4.0), (3.0, 3.0, 0.8), "gem")
    belt(c, 7.2, 5.2, sash="crimson")
    beast_tail(c, "skin", None, ((5.4, 4.8), (4.0, 4.6), (2.6, 4.4), (1.8, 2.2)))
    for k in range(7):
        a = 2 * math.pi * k / 7
        c.seg("tail4", (math.cos(a) * 0.6, -14.8, math.sin(a) * 0.6), (math.cos(a) * 2.4, -19.6 + (k % 2), math.sin(a) * 2.4), 1.8, "fire")
    c.recipe(P.WEAPON["lion_sword"], HAND[0] + 4, HAND[1] - 0.5, 0)


@djinn
def glasya_labolas(c):
    """Magi: of the ogre tribe, slaughter and arrogance. A hulk: tusks, one great pair of horns, a black mane, a dog's wings behind (his legend), chains."""
    head(c, "stern", brow="hair", mouth="grin", marks=((8, 9, "cloth"), (8, 10, "cloth"), (7, 11, "cloth"), (7, 12, "cloth"), (6, 13, "cloth")))
    torso(c, "buff", claws="bone", pads=None, bracer="iron", marks=((8, 2, "cloth"), (7, 3, "cloth"), (6, 4, "cloth"), (5, 5, "cloth"), (8, 5, "cloth")))
    c.cube("brow", (-4.0, 5.4, -5.4), (8.0, 1.6, 1.4), "skin2")                                        # an under-jaw with tusks
    for s in SIDES:
        c.chain("brow", [(s * 3.0, 6.4, -5.4), (s * 4.0, 8.6, -6.2), (s * 3.6, 10.6, -6.4)], 1.4, 0.8, "bone")
        c.chain(P.sb("horn", s), [(s * 2.8, 14.0, -3.6), (s * 5.6, 15.8, -7.0), (s * 6.6, 19.4, -9.4), (s * 5.4, 23.4, -9.6)], 2.8, 1.1, "black")
        c.cube(P.sb("horn", s), (s * 3.2 - 1.6, 13.6, -5.6), (3.2, 3.0, 2.0), "gold")
        c.chain(P.sb("ear", s), [(s * 4.8, 11.0, 0), (s * 8.6, 11.8, 1.0)], 2.0, 1.2, "skin", 0.6)
        a = P.sb("arm", s)
        c.cube(a, (s * 6.4 - 2.5, 2.2, -2.6), (5.0, 4.6, 5.2), "skin")                                 # an ogre's shoulders
        c.cube(a, (s * 6.4 - 2.7, 5.4, -2.8), (5.4, 1.8, 5.6), "iron")
        for k in (-1, 0, 1):
            c.seg(a, (s * (6.4 + k * 1.3), 7.0, 0), (s * (6.6 + k * 2.0), 10.2, 0.4), 1.2, "bone")
        bat_wing(c, "back", s, sw="black", bonec="cloth", big=0.9)
    locks(c, ((1.2, 15.2, -3.4, 3.4, 19.4, -1.0, 2.8), (3.6, 15.2, -1.4, 6.8, 18.0, 2.0, 2.8), (4.8, 14, 0.8, 8.6, 9.4, 3.4, 3.2), (4.0, 13.4, 3.6, 7.6, 3.4, 6.6, 3.6), (1.4, 14, 4.4, 2.4, 0.4, 8.0, 3.8)))
    hair_cap(c, 7.4)
    for k in range(9):                                                                                # a chain over the chest
        x = 5.0 - 1.25 * k
        c.cube("scarf", (x - 0.7, 5.0 - 0.95 * k - 0.6, -3.7), (1.4, 1.2, 0.7) if k % 2 else (1.0, 1.0, 1.0), "iron")
    c.cube("body", (-3.9, -4.0, -3.0), (7.8, 1.8, 6.0), "iron")
    c.cube("body", (-1.4, -4.4, -3.6), (2.8, 2.6, 0.9), "gold")
    c.cube("body", (-0.8, -3.9, -3.9), (1.6, 1.6, 0.5), "gem")
    hanging(c, SKIRT, "cloth", "black", 0.1, 1.2)
    c.recipe(P.WEAPON["claws"], HAND[0] + 4, HAND[1] - 0.5, 0)


@djinn
def belial(c):
    """The curse behind a beautiful face: pale hair, black tears, a torn dark halo, a robe that is hollow and burns inside. (No look of him is written down.)"""
    head(c, "calm", brow="hair", mouth="smile", marks=((3, 12, "black"), (3, 13, "black"), (3, 14, "black"), (3, 15, "black"), (5, 12, "black"), (5, 13, "black"), (7, 10, "cloth")))
    torso(c, "slim", top="cloth", waist="cloth", sleeve="cloth", fore="black", claws="crimson", pads=None)
    c.cube("body", (-1.9, -1.4, -2.75), (3.8, 6.2, 0.5), "black")                                     # the hollow in his chest, a burning heart in it
    c.cube("body", (-1.1, 1.6, -3.1), (2.2, 2.2, 0.6), "gem", rot=(0, 0, 45), pivot=(0, 2.7, -3))
    locks(c, ((0.8, 15.3, -4.4, 5.4, 12.6, -5.0, 2.4), (4.4, 15, -2.6, 6.8, 7.4, -3.2, 2.6), (4.8, 14, 0.4, 7.6, 0.6, 1.0, 3.0), (3.4, 14, 3.4, 6.2, -4.0, 5.4, 3.6), (1.2, 14, 4.2, 1.8, -6.6, 6.8, 3.4)), ("white", "hair"))
    hair_cap(c)
    for k in range(10):                                                                               # a broken halo with thorns
        if k in (3, 8):
            continue
        a, d = 2 * math.pi * k / 10, 2 * math.pi * (k + 0.86) / 10
        c.seg("back", (math.cos(a) * 8.6, 11 + math.sin(a) * 8.6, 5.6), (math.cos(d) * 8.6, 11 + math.sin(d) * 8.6, 5.6), 1.4, "black", wz=1.0)
        c.seg("back", (math.cos(a) * 8.6, 11 + math.sin(a) * 8.6, 5.4), (math.cos(a) * 12.0, 11 + math.sin(a) * 12.0, 5.4), 1.3, "crimson", wz=0.8)
        c.cube("back", (math.cos(a) * 8.6 - 0.6, 11 + math.sin(a) * 8.6 - 0.6, 4.7), (1.2, 1.2, 0.6), "gem")
    for s in SIDES:
        c.chain(P.sb("horn", s), [(s * 3.4, 14.6, -3.0), (s * 6.0, 15.8, -2.6), (s * 7.2, 13.6, -3.4), (s * 6.4, 11.6, -4.6)], 1.9, 0.9, "black")
        c.cube(P.sb("arm", s), (s * 5.6 - 2.0, -3.4, -2.0), (4.0, 4.4, 4.0), "cloth")
        c.cube(P.sb("arm", s), (s * 5.6 - 2.15, -3.7, -2.15), (4.3, 0.9, 4.3), "gold")
        c.seg("scarf", (s * 2.4, 5.0, -2.6), (s * 6.0, 9.4, 0.6), 2.8, "crimson", wz=0.7)
    belt(c, 6.4, 4.8, sash=None)
    c.cube("tail1", (-1.4, -9.0, -1.2), (2.8, 6.0, 2.4), "fire")
    c.cube("tail2", (-1.0, -12.4, -0.9), (2.0, 5.0, 1.8), "fire")
    hanging(c, (("tail1", -3.2, 7, 3.0, 6.0, 2.0), ("tail2", -7.6, 6, 2.6, 5.2, 1.7), ("tail3", -11.4, 5, 2.0, 5.0, 1.4), ("tail4", -14.6, 4, 1.2, 5.0, 1.0)), "cloth", "black", 0.2, 1.05, 0.5)
    c.recipe(P.WEAPON["hollow_sword"], HAND[0] + 4, HAND[1] - 0.5, 0)


# ---- the mod's own Djinn: no page of the wiki tells their looks, so the body comes from the Goetia and the concept proposed in docs/owner/djinn_concepts_proposal.md
def held(c, name):
    c.recipe(P.WEAPON[name], HAND[0] + 4, HAND[1] - 0.5, 0)


def orbit(c, bone, n, r, y, size, sw, lift=0.0, start=0.0, squash=0.8):
    """Blocks that hang in a ring round the body, each tilted its own way."""
    for k in range(n):
        a = start + 2 * math.pi * k / n
        x, z, yy, s = math.cos(a) * r, math.sin(a) * r * squash, y + lift * (-1) ** k, size * (0.75 + 0.5 * ((k * 7) % 5) / 5)
        c.cube(bone, (x - s / 2, yy - s / 2, z - s / 2), (s, s, s), sw[k % len(sw)], rot=(25 * k % 90, 40 * k % 90, 15 * k % 90), pivot=(x, yy, z))


def hoop(c, bone, at, r, n, w, sw, a0=0.0, a1=360.0, gap=1.0, wz=None):
    """A ring that stands upright, facing front, from a0 to a1 degrees (0 = the model's left, 90 = up)."""
    for k in range(n):
        a, b = (math.radians(a0 + (a1 - a0) * (k + q) / n) for q in (0, gap))
        c.seg(bone, (at[0] + math.cos(a) * r, at[1] + math.sin(a) * r, at[2]), (at[0] + math.cos(b) * r, at[1] + math.sin(b) * r, at[2]), w, sw, wz=wz or w * 0.7, over=0.2)


@djinn
def marchosias(c):
    """The she-wolf with wings (Goetia); concept Beast: a wolf's head, a thick white ruff, claws, a brush of a tail."""
    head(c, "sly", brow="hair", mouth=None, marks=((6, 14, "cloth"), (7, 13, "cloth"), (8, 12, "cloth")))
    muzzle(c, 3.4, "skin", "white", y=6.6, w=4.8)
    beast_ears(c, 5.6, 3.6, 16)
    torso(c, "slim", claws="bone", pads=None, bracer="cloth", marks=((3, 3, "cloth"), (4, 4, "cloth"), (3, 6, "cloth")))
    for z, n, r, ln, sw in ((-0.4, 11, 4.2, 4.6, "white"), (2.4, 9, 3.6, 5.4, "hair")):                # the ruff
        for k in range(n):
            a = 2 * math.pi * (k + 0.25) / n
            c.seg("scarf", (math.cos(a) * r * 0.8, 5.8, math.sin(a) * r * 0.6), (math.cos(a) * (r + ln * 0.62), 4.0 - ln * 0.3, math.sin(a) * (r + ln * 0.42)), 2.4, sw, wz=1.4)
    locks(c, ((1.2, 15.0, -3.2, 2.8, 18.6, 0.4, 2.6), (3.0, 15.2, 1.0, 5.4, 16.6, 5.4, 2.8), (4.6, 13.6, 2.0, 7.6, 9.2, 5.4, 3.0), (3.6, 12.4, 3.8, 6.4, 5.0, 7.6, 3.2), (1.2, 13, 4.4, 2.0, 2.6, 8.4, 3.4)))
    hair_cap(c, 9.0)
    for s in SIDES:
        feather_wing(c, "back", s, (s * 2.0, 3.6, 3.6), n=6, a0=128, a1=34, length=14.5, w=2.8, sw="cloth", tip="hair")
        c.cube(P.sb("ear", s), (s * 4.8 - 0.4, 15.6, -0.9), (0.8, 1.6, 0.8), "gold")
    necklace(c, 3.6, 2.4, 5.4, -4.6)
    belt(c, 6.2, 4.6)
    c.cube("hair", (-3.6, 14.5, -4.4), (7.2, 1.3, 9.0), "hair")
    beast_tail(c, "skin", None, ((5.2, 4.6), (4.6, 4.4), (4.4, 4.2), (3.2, 3.6)), tip="white")
    for b, y, r, ln, sw in (("tail3", -9.6, 2.0, 5.0, "hair"), ("tail4", -13.0, 1.8, 5.0, "white")):
        for k in range(6):
            a = 2 * math.pi * k / 6
            c.seg(b, (math.cos(a) * r, y, math.sin(a) * r), (math.cos(a) * (r + 1.0), y - ln, math.sin(a) * (r + 1.0)), 2.0, sw)
    held(c, "claws")


@djinn
def sitri(c):
    """The leopard-headed prince with griffin's wings (Goetia); concept Sun: a leopard's face, a disc with rays behind him, white and gold."""
    spots = tuple((x, y, "wood") for x, y in ((5, 2), (7, 3), (8, 6), (8, 12), (6, 14), (3, 2)))
    head(c, "calm", brow=None, mouth=None, marks=spots)
    muzzle(c, 1.6, "skin", "white", y=6.8, w=5.0, teeth=False)
    beast_ears(c, 2.8, 3.0, 20)
    torso(c, "slim", claws="gold", waist="cloth2", sleeve="cloth2", marks=((4, 2, "wood"), (3, 5, "wood"), (6, 4, "wood")))
    hoop(c, "back", (0, 11, 5.8), 8.2, 14, 1.7, "gold")
    for k in range(14):
        a = 2 * math.pi * (k + 0.5) / 14
        ln = 14.6 if k % 2 else 12.0
        c.seg("back", (math.cos(a) * 9.2, 11 + math.sin(a) * 9.2, 5.9), (math.cos(a) * ln, 11 + math.sin(a) * ln, 5.9), 1.6 if k % 2 else 1.1, "petal" if k % 2 else "gold", wz=0.7)
    for k in range(-2, 3):
        c.seg("crown", (k * 1.9, 14.6, -3.4), (k * 2.5, 18.6 - abs(k) * 1.1, -3.6), 1.3, "gold", wz=0.8)
    c.cube("crown", (-5.3, 14.0, -4.9), (10.6, 1.4, 9.4), "gold")
    c.cube("crown", (-1.0, 15.0, -5.3), (2.0, 2.0, 1.0), "gem", rot=(0, 0, 45), pivot=(0, 16, -5))
    for s in SIDES:
        c.cube("hair", (s * 5.4 - 0.9, 4.8, -3.0), (1.8, 9.4, 6.0), "cloth2")                          # a cloth over the back of the head, as a pharaoh wears it
        c.cube("hair", (s * 5.4 - 1.0, 4.4, -3.1), (2.0, 1.2, 6.2), "gold")
        c.cube(P.sb("arm", s), (s * 5.6 - 1.8, 2.0, -1.8), (3.6, 0.9, 3.6), "gold")
    c.cube("hair", (-5.2, 4.6, 2.4), (10.4, 10.2, 2.6), "cloth2")
    c.cube("body", (-4.6, 4.0, -3.3), (9.2, 1.9, 6.4), "gold")                                         # the broad collar
    c.cube("body", (-3.6, 2.8, -3.2), (7.2, 1.2, 1.0), "petal")
    c.cube("body", (-0.9, 3.4, -3.8), (1.8, 1.8, 0.8), "gem")
    belt(c, 6.4, 4.8, sash="gold")
    hanging(c, SKIRT, "cloth2", "petal", 0.0, 1.1)
    held(c, "bow")


@djinn
def bifron(c):
    """The one who moves the dead and lights candles over them (Goetia); concept Echo: everything twice, a second face, a second pair of arms, afterimages."""
    head(c, "lit", brow=None, mouth="line", marks=((4, 12, "glow"), (4, 13, "glow"), (4, 15, "glow")))
    torso(c, "slim", waist="cloth", claws="silver", bracer="silver", pads="silver")
    for s in SIDES:                                                                                   # two more faces, half gone, looking to both sides
        c.cube("hair", (s * 6.6 - 1.4, 6.8, -3.6), (2.8, 7.6, 7.4), "skin2")
        c.cube("hair", (s * 8.0 - 0.3, 10.4, -2.6), (0.6, 1.4, 1.6), "glow")
        c.cube("hair", (s * 8.0 - 0.3, 10.4, 0.6), (0.6, 1.4, 1.6), "glow")
        c.cube("hair", (s * 8.0 - 0.3, 7.8, -1.4), (0.6, 0.7, 2.8), "black")
        c.chain(P.sb("horn", s), [(s * 3.0, 14.6, -2.4), (s * 4.4, 18.4, -2.8), (s * 3.2, 22.4, -4.2)], 1.8, 0.9, "iron")
        c.chain(P.sb("horn", s), [(s * 5.6, 14.0, 0.0), (s * 8.4, 17.4, 0.4), (s * 8.6, 21.4, -0.6)], 1.6, 0.8, "cloth2")
        for k, (dx, dy) in enumerate(((4.6, 1.6), (7.2, 3.6))):                                        # arms that lag behind
            x = s * (5.4 + dx)
            c.seg("back", (s * 4.4, 4.0, 2.6 + k), (x, 2.0 + dy, 3.4 + k), 2.2 - 0.4 * k, "cloth2" if k else "skin2")
            c.seg("back", (x, 2.0 + dy, 3.4 + k), (x + s * 2.0, 6.4 + dy, 1.2 + k), 2.0 - 0.4 * k, "cloth2" if k else "skin2")
            for q in (-1, 0, 1):
                c.seg("back", (x + s * 2.0 + q * 0.7, 6.4 + dy, 1.0 + k), (x + s * 2.0 + q * 1.3, 8.6 + dy, 0.2 + k), 0.6, "glow", over=0)
    c.cube("hair", (-5.2, 14.6, -4.4), (10.4, 1.6, 9.0), "iron")
    hair_cap(c, 7.0)
    for k in range(3):
        c.seg("hair", ((k - 1) * 3.2, 9, 4.8), ((k - 1) * 4.2, -1.0 - 2 * (k == 1), 7.2), 3.2, "hair" if k % 2 else "hair2", wz=1.4)
    c.cube("body", (-3.2, 1.6, -3.0), (6.4, 3.4, 0.8), "iron")
    c.cube("body", (-1.0, 2.2, -3.4), (2.0, 2.0, 0.7), "gem", rot=(0, 0, 45), pivot=(0, 3.2, -3))
    belt(c, 6.4, 4.8)
    for b, y, r in (("tail1", -5.6, 4.4), ("tail2", -9.6, 4.0), ("tail3", -13.2, 3.4)):                # rings that ripple out
        for k in range(8):
            a, d = 2 * math.pi * (k + 0.2) / 8, 2 * math.pi * (k + 0.9) / 8
            c.seg(b, (math.cos(a) * r, y, math.sin(a) * r), (math.cos(d) * r, y, math.sin(d) * r), 0.6, "accent", over=0)
    robe(c, trim=None, end="cloth2", wide=0.9)
    held(c, "storm_glaive")


@djinn
def bael(c):
    """The first king (Goetia: heads of a man, a cat and a toad); concept Gravity: a heavy, round-shouldered king, stones that hang round him, a broken crown afloat."""
    head(c, "stern", brow="hair", mouth="line", marks=((7, 12, "gold"), (7, 13, "gold"), (8, 13, "gold")))
    torso(c, "buff", claws=None, pads=None, bracer="gold", waist="cloth", fore="skin")
    c.cube("brow", (-3.4, 3.4, -5.6), (6.8, 3.6, 2.2), "hair")
    c.cube("brow", (-2.2, 0.8, -5.5), (4.4, 3.0, 1.8), "hair2")
    c.cube("brow", (-1.3, -1.0, -5.4), (2.6, 2.0, 1.4), "gold")
    for s in SIDES:
        c.cube("brow", (s * 4.8 - 0.8, 6.2, -5.0), (1.6, 6.0, 2.2), "hair")
        a = P.sb("arm", s)
        c.cube(a, (s * 6.6 - 2.9, 3.6, -3.0), (5.8, 3.2, 6.0), "wood")                                 # shoulders of stone
        c.cube(a, (s * 7.0 - 2.4, 6.2, -2.4), (4.8, 1.8, 4.8), "gold")
        c.cube(a, (s * 6.9 - 1.0, 4.4, -3.5), (2.0, 1.6, 0.8), "gem")
        c.seg("cape", (s * 2.2, 5.6, 3.2), (s * 4.8, -9.6, 6.6), 4.8, "cloth", wz=1.0)
        c.seg("cape", (s * 3.4, 6.0, 3.0), (s * 6.0, 5.0, 3.6), 3.4, "white", wz=2.6)
        c.chain(P.sb("ear", s), [(s * 4.8, 10.6, 0), (s * 6.8, 11.2, 0.4)], 2.0, 1.4, "skin", 0.6)
    c.seg("cape", (0, 5.6, 3.6), (0, -11.0, 7.0), 4.4, "crimson", wz=1.0)
    locks(c, ((1.4, 15.2, -4.0, 5.2, 12.8, -4.8, 2.4), (4.8, 14, 0.6, 6.4, 6.4, 1.6, 2.8), (3.4, 14, 3.6, 4.8, 3.6, 5.6, 3.6), (1.2, 14, 4.2, 1.6, 2.6, 6.2, 3.2)))
    hair_cap(c)
    for k in range(7):                                                                                # the crown hangs over him in pieces
        a = 2 * math.pi * k / 7
        x, z = math.cos(a) * 5.4, math.sin(a) * 5.0
        h = 5.4 if k % 2 else 3.8
        c.cube("crown", (x - 1.3, 18.2 + 0.7 * (k % 3), z - 0.6), (2.6, h, 1.2), "gold", rot=(0, 90 - math.degrees(a), 6 * (-1) ** k), pivot=(x, 19, z))
        c.cube("crown", (x - 0.5, 19.0 + 0.7 * (k % 3), z - 0.8), (1.0, 1.0, 1.6), "gem", rot=(0, 90 - math.degrees(a), 0), pivot=(x, 19, z))
    orbit(c, "acc", 7, 12.6, 3.0, 3.0, ("wood", "iron", "bone"), 2.6, 0.4)
    c.cube("body", (-0.6, 1.6, -3.3), (1.2, 3.4, 0.6), "gold")
    belt(c, 7.2, 5.2, sash="crimson")
    for b, y, n, w in (("tail1", -5.4, 5, 3.0), ("tail2", -9.6, 4, 2.6), ("tail3", -13.2, 3, 2.2), ("tail4", -16.6, 2, 1.7)):        # below the belt he is rock that never falls
        orbit(c, b, n, w * 0.8, y, w * 1.2, ("wood", "iron"), 0.8, y)
    held(c, "claymore")


@djinn
def shax(c):
    """The stork that steals sight and hearing (Goetia; here the dove); concept Silence: eyes bound, a veil on the mouth, folded white wings, no colour."""
    head(c, "closed", brow=None, mouth=None, third=True)
    c.cube("brow", (-5.3, 9.2, -4.9), (10.6, 2.4, 9.6), "cloth")                                      # the band over the eyes
    c.cube("brow", (-4.2, 5.4, -5.1), (8.4, 3.0, 0.9), "cloth")                                        # and over the mouth
    c.cube("brow", (-0.35, 5.8, -5.4), (0.7, 2.2, 0.5), "black")
    torso(c, "slim", top="cloth", waist="cloth", sleeve="cloth2", fore="cloth2", claws=None, pads="silver", bracer="silver")
    locks(c, ((1.0, 15.3, -4.6, 5.0, 12.4, -5.4, 2.6), (4.6, 14.8, -2.4, 6.2, 9.4, -3.0, 2.4), (4.8, 14, 0.8, 6.4, 8.0, 1.8, 2.8), (3.4, 14, 3.6, 4.8, 7.0, 5.4, 3.4), (1.2, 14, 4.2, 1.6, 6.4, 6.0, 3.2)), ("white", "hair"))
    hair_cap(c, 9.0)
    for s in SIDES:
        c.seg("hair", (s * 4.6, 10.4, 4.4), (s * 8.4, 4.4, 8.0), 1.8, "cloth2", wz=0.6)                # ends of the band
        feather_wing(c, "back", s, (s * 1.8, 5.4, 3.4), n=7, a0=170, a1=52, length=16.5, w=3.0, sw="white", tip="feather")
        for k in range(4):                                                                            # small wings at the head cover his ears
            a = math.radians(30 + 28 * k)
            c.seg(P.sb("ear", s), (s * 5.2, 10.6, 0), (s * (5.2 + math.sin(a) * 6.0), 10.6 + math.cos(a) * 6.0, 2.2), 2.0, "white", wz=0.5)
        c.cube(P.sb("arm", s), (s * 5.6 - 1.9, -3.2, -1.9), (3.8, 3.6, 3.8), "cloth")
    c.cube("body", (-0.8, -2.8, -3.0), (1.6, 8.6, 0.7), "silver")
    c.cube("body", (-0.8, 2.6, -3.3), (1.6, 1.6, 0.7), "gem")
    c.cube("body", (-3.3, -3.4, -2.6), (6.6, 1.3, 5.2), "silver")
    hanging(c, SKIRT, "cloth", "cloth2", 0.0, 1.1)
    for k in range(5):
        c.seg("tail4", ((k - 2) * 0.5, -17.0, 0.6), ((k - 2) * 1.8, -21.6 + abs(k - 2) * 0.7, 1.4), 1.6, "white", wz=0.5)
    for k in range(6):                                                                                # feathers that never land
        a = 2 * math.pi * k / 6 + 0.4
        c.cube("acc", (math.cos(a) * 11 - 0.5, 1 + 9 * ((k * 3) % 5) / 5, math.sin(a) * 9 - 0.2), (1.0, 2.8, 0.4), "feather", rot=(20 * k, 30 * k, 35), pivot=(math.cos(a) * 11, 2, math.sin(a) * 9))
    held(c, "fans")


@djinn
def buer(c):
    """The healer whose legs make a wheel (Goetia, as drawn in the Dictionnaire Infernal: a lion's head, five legs round it); concept Renewal: he is the hub of a wheel."""
    head(c, "calm", brow="hair", mouth="smile", marks=((7, 11, "glow"), (8, 12, "glow")))
    c.cube("brow", (-2.4, 3.2, -5.3), (4.8, 3.4, 1.8), "hair")
    torso(c, "buff", claws=None, pads="gold", bracer="vine", marks=((4, 3, "glow"), (5, 4, "glow")))
    for r, z, n, sw in ((5.0, -1.4, 13, "hair"), (4.8, 2.0, 12, "leaf")):                              # a mane of leaves
        for k in range(n):
            a = 2 * math.pi * k / n
            if math.sin(a) < -0.75:
                continue
            c.seg("hair", (math.cos(a) * r, 10.8 + math.sin(a) * r, z), (math.cos(a) * (r + 3.4), 10.8 + math.sin(a) * (r + 3.4), z + 1.6), 2.8, sw, wz=1.2)
    c.cube("hair", (-4.8, 6.6, 3.2), (9.6, 8.8, 2.2), "hair")
    hoop(c, "back", (0, 1, 7.0), 12.4, 20, 1.8, "wood")                                                # the wheel
    hoop(c, "back", (0, 1, 7.0), 6.4, 12, 1.0, "gold")
    for k in range(10):
        a = 2 * math.pi * k / 10
        c.seg("back", (math.cos(a) * 1.4, 1 + math.sin(a) * 1.4, 7.0), (math.cos(a) * 12.4, 1 + math.sin(a) * 12.4, 7.0), 1.0, "wood", wz=0.8)
        c.seg("back", (math.cos(a) * 12.8, 1 + math.sin(a) * 12.8, 7.0), (math.cos(a + 0.2) * 15.4, 1 + math.sin(a + 0.2) * 15.4, 7.0), 2.0, "leaf" if k % 2 else "petal", wz=0.7)
    for s in SIDES:
        c.chain(P.sb("ear", s), [(s * 4.8, 11.4, -1.6), (s * 7.6, 12.0, -1.4)], 1.8, 1.0, "skin", 0.6)
    necklace(c, 5.6, 2.2, 6.6, -3.2)
    belt(c, 7.2, 5.2, sash="leaf")
    hanging(c, SKIRT, "leaf", "vine", 0.6, 1.15)
    c.cube("hair", (-5.2, 14.5, -4.0), (10.4, 1.6, 8.8), "leaf")
    held(c, "wheel_staff")


@djinn
def andrealphus(c):
    """The peacock who teaches the stars (Goetia); concept Stars: a fan of peacock feathers whose eyes are stars, a crest, night-blue robes."""
    head(c, "sly", brow="hair", mouth="smile", marks=((6, 12, "glow"), (7, 11, "glow"), (8, 10, "cloth2")))
    c.cube("brow", (-0.9, 9.0, -5.8), (1.8, 1.3, 1.6), "gold")
    torso(c, "slim", waist="cloth", claws=None, sleeve="cloth")
    locks(c, ((1.2, 15.2, -4.4, 5.8, 12.6, -5.2, 2.4), (4.8, 14, 0.2, 6.6, 6.0, 1.0, 2.8), (3.2, 14, 3.6, 4.6, 2.8, 5.8, 3.6), (1.2, 14, 4.2, 1.6, 1.6, 6.4, 3.2)))
    hair_cap(c)
    for n, ln, z in ((9, 18.0, 5.6), (8, 12.6, 4.6)):                                                  # the fan
        for k in range(n):
            a = math.radians(-100 + 200 * (k + 0.0) / (n - 1))
            d = lambda q: (math.sin(a) * q, 2 + math.cos(a) * q, z + q * 0.04)
            c.seg("back", d(1.5), d(ln * 0.72), 1.5, "leaf" if n == 9 else "cloth2", wz=0.4)
            c.seg("back", d(ln * 0.72), d(ln), 3.0, "cloth2", wz=0.5)
            q = d(ln * 0.88)
            c.cube("back", (q[0] - 1.0, q[1] - 1.0, q[2] - 0.6), (2.0, 2.0, 0.6), "cloth", rot=(0, 0, 45 - math.degrees(a)), pivot=q)
            c.cube("back", (q[0] - 0.5, q[1] - 0.5, q[2] - 0.8), (1.0, 1.0, 0.5), "glow", rot=(0, 0, 45 - math.degrees(a)), pivot=q)
    for k in range(-2, 3):                                                                            # the crest
        e = (k * 2.4, 21.6 - abs(k) * 0.9, -1.4)
        c.seg("crown", (k * 0.7, 15.0, -2.6), e, 0.6, "gold", over=0)
        c.cube("crown", (e[0] - 0.8, e[1] - 0.6, e[2] - 0.8), (1.6, 1.6, 1.6), "gem" if k % 2 == 0 else "cloth2", rot=(0, 0, 45), pivot=e)
    c.cube("crown", (-5.3, 13.8, -4.9), (10.6, 1.1, 9.4), "gold")
    necklace(c, 5.6, 2.2, 5.6, -2.7)
    belt(c, 6.4, 4.8, sash="cloth2")
    robe(c, end="cloth2")
    for b, y, n, r in (("tail1", -5.2, 5, 4.0), ("tail2", -9.4, 4, 3.3), ("tail3", -13.0, 3, 2.4)):    # stars on the robe
        orbit(c, b, n, r, y, 0.9, ("glow", "gold"), 0.9, y, 0.76)
    held(c, "star_lance")


@djinn
def kimaris(c):
    """The black rider (Goetia: a warrior on a black horse); concept Shadow: a horse's skull for a helm, a torn cloak, eyes in the dark, a shadow with hands of its own."""
    head(c, "lit", brow=None, mouth="line")
    torso(c, "buff", top="iron", waist="iron", claws="crimson", sleeve="iron", fore="iron", pads=None, bracer="crimson")
    c.cube("brow", (-3.2, 12.6, -7.4), (6.4, 3.4, 4.6), "bone")                                        # the skull, worn over the brow
    c.cube("brow", (-2.2, 11.6, -12.4), (4.4, 3.4, 5.4), "bone")
    c.cube("brow", (-1.8, 10.8, -12.0), (3.6, 1.0, 4.4), "wood")
    c.cube("hair", (-5.3, 7.4, -1.6), (10.6, 8.8, 6.8), "black")
    c.cube("hair", (-5.4, 14.6, -4.6), (10.8, 1.8, 6.0), "bone")
    for s in SIDES:
        c.cube("brow", (s * 2.6 - 0.8, 13.4, -7.7), (1.6, 1.6, 1.8), "black")
        c.cube("brow", (s * 2.6 - 0.4, 13.8, -7.9), (0.8, 0.8, 0.6), "glow")
        c.cube("brow", (s * 1.4 - 0.4, 13.6, -12.7), (0.8, 0.9, 0.8), "black")
        c.seg(P.sb("ear", s), (s * 3.6, 15.6, -1.4), (s * 4.8, 20.0, -0.6), 1.9, "bone", wz=1.2)
        c.cube("hair", (s * 5.2 - 0.7, 6.2, -4.4), (1.4, 6.6, 4.0), "black")
        a = P.sb("arm", s)
        c.cube(a, (s * 6.4 - 2.5, 4.4, -2.7), (5.0, 2.4, 5.4), "iron")
        c.seg(a, (s * 7.0, 6.4, 0), (s * 10.2, 9.6, 0.8), 1.5, "crimson")
        for k in range(3):
            c.seg("cape", (s * (1.4 + 1.6 * k), 5.8, 3.4), (s * (2.0 + 3.0 * k), -11.4 + 3.0 * k, 7.0 + k * 0.4), 2.9, "black" if k % 2 else "cloth", wz=0.7)
        c.chain("back", [(s * 3.0, -2.0, 7.0), (s * 10.6, 1.0, 5.6), (s * 13.4, 8.6, 3.4)], 2.8, 2.2, "shadow", 0.6)       # the shadow's arms
        for q in range(4):
            c.seg("back", (s * 13.4 + (q - 1.5) * 0.7, 8.6, 3.2), (s * 13.4 + (q - 1.5) * 1.9, 13.0 - abs(q - 1.5), 1.2), 0.9, "shadow")
    for k in range(6):                                                                                # a horse's mane down the neck
        c.seg("hair", (0, 16.4 - 1.8 * k, -2.0 + 1.6 * k if k < 4 else 5.0), (0, 18.6 - 2.6 * k, 1.8 + 1.7 * k if k < 4 else 9.4), 2.2, "hair" if k % 2 else "cloth2", wz=2.8)
    c.cube("body", (-1.0, 1.8, -3.5), (2.0, 2.0, 0.8), "gem", rot=(0, 0, 45), pivot=(0, 2.8, -3))
    c.cube("scarf", (-5.2, 4.6, -3.2), (10.4, 1.7, 6.6), "crimson")
    belt(c, 7.0, 5.0, sash="crimson")
    hanging(c, SKIRT, "black", "cloth", 0.2, 1.3, 0.5)
    held(c, "pennon_lance")


@djinn
def amdusias(c):
    """The unicorn whose trumpets are heard and never seen (Goetia); concept Music: one long horn, strings between his hair, notes and staves round him."""
    head(c, "calm", brow="white", mouth="smile", third=False, marks=((7, 11, "accent"), (8, 11, "accent"), (7, 12, "accent")))
    torso(c, "slim", top="cloth", waist="cloth", claws=None, sleeve="cloth2", fore="skin")
    c.cube("body", (-1.6, -2.8, -2.8), (3.2, 8.6, 0.7), "cloth2")
    for k in range(3):
        c.cube("body", (-0.5, 0.0 + 1.9 * k, -3.2), (1.0, 1.0, 0.6), "gold")
    for k in range(5):                                                                                # the horn, a spiral of two tones
        w = 2.3 - 0.42 * k
        c.cube("crown", (-w / 2, 13.2 + 2.3 * k, -5.4 - 1.0 * k - w / 2), (w, 2.7, w), "bone" if k % 2 == 0 else "gold", rot=(-22, 18 * k, 0), pivot=(0, 13.2 + 2.3 * k, -5.4 - 1.0 * k))
    for s in SIDES:
        c.chain(P.sb("ear", s), [(s * 4.4, 13.6, -0.4), (s * 7.4, 16.0, 0), (s * 8.4, 18.4, 0.4)], 2.2, 1.2, "skin", 0.5)
        c.seg("scarf", (s * 2.2, 5.4, -2.8), (s * 4.6, 7.6, -2.6), 2.6, "white", wz=1.0)
        c.cube(P.sb("arm", s), (s * 5.6 - 1.8, -2.4, -1.8), (3.6, 1.6, 3.6), "white")
    locks(c, ((1.0, 15.4, -4.4, 5.6, 13.0, -5.2, 2.6), (4.6, 14.8, -2.6, 7.4, 8.0, -3.0, 2.6), (4.8, 14, 0.6, 9.0, 2.0, 1.4, 2.8), (3.4, 14, 3.6, 8.0, -4.4, 5.8, 3.2), (1.4, 14, 4.2, 3.0, -7.0, 7.4, 3.4)), ("white", "hair"))
    hair_cap(c)
    for k in range(5):                                                                                # five lines of music bent round his back
        for q in range(8):
            a, d = (math.radians(200 - 220 * (q + t) / 8) for t in (0, 1))
            c.seg("back", (math.cos(a) * 12, -1 + 1.5 * k + 0.9 * math.sin(q), 1 + math.sin(a) * 9), (math.cos(d) * 12, -1 + 1.5 * k + 0.9 * math.sin(q + 1), 1 + math.sin(d) * 9), 0.32, "accent", over=0)
    for k in range(6):
        a = math.radians(190 - 200 * k / 5)
        x, y, z = math.cos(a) * 12, 0 + 1.5 * ((k * 2) % 5), 1 + math.sin(a) * 9
        c.cube("acc", (x - 0.9, y - 0.7, z - 0.5), (1.8, 1.4, 1.0), "black", rot=(0, 90 - math.degrees(a), 0), pivot=(x, y, z))
        c.cube("acc", (x + 0.5, y, z - 0.2), (0.5, 4.2, 0.4), "black", rot=(0, 90 - math.degrees(a), 0), pivot=(x, y, z))
    belt(c, 6.4, 4.8, sash="cloth2")
    hanging(c, SKIRT, "cloth", "cloth2", 0.5, 1.15)
    held(c, "horn_rapier")


def shard(c, bone, a, b, w, sw="ice"):
    """A crystal: a square bar turned on its edge, with a thinner tip."""
    m = tuple(a[i] + (b[i] - a[i]) * 0.66 for i in range(3))
    c.seg(bone, a, m, w, sw)
    c.seg(bone, m, b, w * 0.55, sw)


@djinn
def decarabia(c):
    """The star in a circle (Goetia: he comes as a star, the pentagram); here the star crab; concept Crystal: a shell of shards, a five-point star on the back, pincers."""
    head(c, "wide", brow=None, mouth="smile", marks=((7, 12, "glow"), (6, 13, "glow"), (8, 13, "glow")))
    torso(c, "stout", claws=None, pads=None, bracer=None, waist="cloth2")
    for k in range(3):
        c.cube("body", (-3.6 + 0.3 * k, -2.2 + 2.0 * k, -5.4 + 0.2 * k), (7.2 - 0.6 * k, 0.5, 0.6), "wood")
    c.cube("hair", (-5.8, 12.6, -5.2), (11.6, 3.4, 10.6), "cloth")                                     # the shell as a cap
    c.cube("hair", (-4.8, 15.6, -4.2), (9.6, 1.8, 8.6), "cloth")
    c.cube("hair", (-5.4, 7.4, 1.4), (10.8, 5.6, 4.2), "cloth")
    for k in range(5):                                                                                # shards grow out of it
        shard(c, "crown", ((k - 2) * 2.1, 16.4 - abs(k - 2) * 0.4, -1.0 + (k % 2)), ((k - 2) * 4.0, 24.0 - abs(k - 2) * 2.0, 0.6 + (k % 2)), 2.0 - 0.2 * abs(k - 2), "ice")
    for k in range(5):                                                                                # the star
        a = math.pi / 2 + 2 * math.pi * k / 5
        shard(c, "back", (0, 3.5, 6.4), (math.cos(a) * 14.0, 3.5 + math.sin(a) * 14.0, 6.4), 3.0, "petal")
        c.cube("back", (math.cos(a) * 14.0 - 0.7, 2.8 + math.sin(a) * 14.0, 5.7), (1.4, 1.4, 1.4), "gem")
        b = a + math.pi / 5
        shard(c, "back", (0, 3.5, 6.0), (math.cos(b) * 8.0, 3.5 + math.sin(b) * 8.0, 6.0), 2.0, "ice")
    for s in SIDES:
        c.chain(P.sb("horn", s), [(s * 2.2, 15.4, -4.6), (s * 3.2, 18.8, -6.0)], 0.9, 0.9, "wood")
        c.cube(P.sb("horn", s), (s * 3.2 - 0.9, 18.4, -6.9), (1.8, 1.8, 1.8), "gem")
        a = P.sb("arm", s)
        c.cube(a, (s * 6.2 - 2.2, 3.6, -2.4), (4.4, 3.2, 4.8), "cloth")
        shard(c, a, (s * 6.8, 6.4, 0), (s * 9.8, 11.0, 0.8), 1.7, "ice")
        for k in range(3):                                                                            # small legs under the shell
            y = -4.4 - 3.6 * k
            c.chain("tail%d" % (k + 1), [(s * 1.8, y, 0.6), (s * (7.2 - 1.2 * k), y + 1.8, 0.4), (s * (8.6 - 1.6 * k), y - 3.0, -0.8)], 1.5, 0.9, "cloth")
    necklace(c, 5.6, 1.6, 6.4, -3.6)
    beast_tail(c, "cloth", None, ((6.4, 4.4), (5.0, 4.2), (3.6, 4.0), (2.0, 4.6)), tip="ice")
    for k in range(3):
        c.cube("tail%d" % (k + 1), (-2.4 + 0.6 * k, -6.0 - 3.8 * k, -3.2 + 0.7 * k), (4.8 - 1.2 * k, 2.4, 0.8), "cloth2")
    held(c, "pincers")


@djinn
def seere(c):
    """The prince on a winged horse who goes anywhere in the blink of an eye (Goetia); concept Motion: swept back as if always running, streaks behind him, winged heels."""
    head(c, "wide", brow="hair", mouth="smile", marks=((7, 12, "accent"), (8, 12, "accent"), (6, 13, "accent"), (7, 13, "accent")))
    torso(c, "slim", claws=None, pads="gold", bracer="gold", waist="cloth2")
    c.seg("body", (3.0, 5.6, -2.6), (-2.8, -2.6, -2.5), 2.4, "cloth", wz=0.7)
    for s in SIDES:
        for k in range(4):                                                                            # hair blown straight back
            y = 15.0 - 2.2 * k
            c.seg("hair", (s * (1.6 + 1.1 * k), y, -3.4 + 1.2 * k), (s * (3.0 + 1.4 * k), y + 3.4 - 1.0 * k, 8.4 + 1.2 * (k % 2)), 2.7, "hair" if k % 2 else "white", wz=2.0)
        for k in range(3):                                                                            # wings at the temples
            c.seg(P.sb("ear", s), (s * 5.0, 10.6 + k * 1.1, -1.6), (s * (8.6 + k * 0.8), 12.6 + k * 2.4, 4.4 - k * 0.8), 1.8, "white", wz=0.5)
        for k in range(3):                                                                            # and at the wrists
            c.seg(P.sb("arm", s), (s * 7.0, -1.6 + 0.8 * k, 0.6), (s * (9.0 + 0.8 * k), 0.6 + 1.9 * k, 4.8), 1.5, "white", wz=0.4)
        c.seg("scarf", (s * 1.8, 5.6, 2.2), (s * 4.6, 6.8, 9.0), 2.8, "cloth", wz=0.8)
        c.seg("scarf", (s * 4.6, 6.8, 9.0), (s * 6.8, 4.6, 15.6), 2.2, "cloth2", wz=0.6)
        for k, (y, ln) in enumerate(((8.6, 8.0), (3.2, 11.0), (-1.2, 7.0))):                             # speed lines
            c.seg("acc", (s * (8.6 + 1.4 * (k % 2)), y, 2.0), (s * (9.6 + 1.4 * (k % 2)), y + 0.6, 2.0 + ln), 0.5, "glow", over=0)
    hair_cap(c, 9.0, "white")
    c.cube("scarf", (-3.6, 4.7, -3.0), (7.2, 2.0, 6.0), "cloth")
    c.cube("crown", (-5.2, 13.6, -4.8), (10.4, 0.9, 7.6), "gold")
    c.cube("crown", (-0.8, 13.2, -5.2), (1.6, 1.8, 0.8), "gem")
    belt(c, 6.2, 4.6, sash=None)
    for b, y, n, r, ln, w in (("tail1", -3.2, 7, 2.6, 5.4, 2.2), ("tail2", -7.2, 6, 2.2, 5.0, 2.0), ("tail3", -10.8, 5, 1.7, 5.0, 1.7), ("tail4", -14.4, 4, 1.1, 5.0, 1.3)):    # a skirt that streams behind
        for k in range(n):
            a = 2 * math.pi * k / n
            c.seg(b, (math.cos(a) * r, y, math.sin(a) * r * 0.8), (math.cos(a) * r, y - ln * 0.88, math.sin(a) * r * 0.8 + ln * 0.5), w, "cloth2" if k % 2 else "wind", wz=0.9)
    c.cube("hair", (-5.2, 14.5, -4.5), (10.4, 1.6, 9.4), "white")
    held(c, "sabre")


@djinn
def andromalius(c):
    """The judge with a great serpent in his hand (Goetia); concept Balance: half light, half dark, a pair of scales over his shoulders, the snake round him."""
    c.cube("head", (-5, 6, -4.5), (10, 9, 9), "skin", art={"front": halved})
    for s in SIDES:
        c.cube("lids", (1 if s > 0 else -3.5, 9.5, -4.66), (2.5, 1.5, 0.16), "skin2")
    torso(c, "slim", top="cloth", waist="cloth", claws=None, sleeve="cloth", fore="cloth", pads="gold", bracer="gold")
    for s, sw in ((1, "black"), (-1, "white")):                                                        # one half dark, one half light
        c.cube("body", (0 if s > 0 else -3.6, 1.2, -3.0), (3.6, 4.6, 0.6), sw)
        c.cube("body", (0 if s > 0 else -2.6, -2.8, -2.4), (2.6, 4.0, 0.5), sw)
        c.cube("hair", (0.05 if s > 0 else -5.75, 7.0, -1.6), (5.7, 9.4, 7.0), sw)                       # a hood in two colours
        c.cube("hair", (0.05 if s > 0 else -5.75, 14.6, -5.1), (5.7, 1.9, 4.0), sw)
        c.cube("hair", (s * 5.3 - 0.6, 6.4, -4.9), (1.2, 9.2, 3.4), sw)
        c.cube(P.sb("arm", s), (s * 5.6 - 1.9, -3.4, -1.9), (3.8, 5.0, 3.8), sw)
        c.seg("cape", (s * 2.0, 5.4, 3.2), (s * 3.4, -9.6, 6.2), 4.0, sw, wz=0.8)
        dy = 1.4 * s                                                                                   # the scales: the beam tips to one side
        e = (s * 11.6, 11.4 - dy, 4.4)
        c.seg("acc", (0, 11.4, 4.8), e, 0.9, "gold")
        for q in (-1, 1):
            c.seg("acc", e, (e[0] + q * 2.4, e[1] - 6.4, e[2]), 0.3, "gold", over=0)
        c.cube("acc", (e[0] - 2.8, e[1] - 7.2, e[2] - 2.6), (5.6, 0.9, 5.2), "gold")
        c.cube("acc", (e[0] - 1.3, e[1] - 6.2, e[2] - 1.3), (2.6, 2.6, 2.6), "gem" if s < 0 else "shadow", rot=(0, 45, 0), pivot=(e[0], e[1] - 5, e[2]))
        hanging_side = [("tail1", -3.2, 5.6, 2.4), ("tail2", -7.6, 5.0, 1.9), ("tail3", -11.4, 4.6, 1.3), ("tail4", -14.8, 5.0, 0.7)]
        for b, y, ln, r in hanging_side:
            for k in range(3):
                a = math.radians(-60 + 60 * k)
                x = s * math.cos(a) * r
                c.seg(b, (x, y, math.sin(a) * r), (x * 1.1, y - ln, math.sin(a) * r * 1.1), 2.1 if r > 1 else 1.5, sw, wz=1.6)
    c.seg("acc", (0, 9.0, 5.4), (0, 21.0, 5.0), 1.1, "gold")
    c.cube("acc", (-1.1, 20.2, 4.0), (2.2, 2.2, 2.0), "gem", rot=(0, 0, 45), pivot=(0, 21.3, 5))
    belt(c, 6.4, 4.8, sash="gold")
    pts = [(math.cos(t) * r, y, math.sin(t) * r * 0.9) for t, r, y in ((0.4, 4.2, -9.0), (1.6, 4.6, -7.6), (2.8, 4.8, -6.2), (4.0, 4.8, -4.8), (5.2, 4.8, -3.0), (6.2, 5.0, -0.6), (7.0, 4.8, 2.6))]
    c.chain("tail1", pts, 1.0, 2.0, "scale")                                                           # the serpent winds up to his shoulder
    c.seg("body", pts[-1], (7.8, 8.6, 0.6), 1.9, "scale")
    c.seg("body", (7.8, 8.4, 0.6), (9.0, 9.0, -3.0), 2.4, "scale", wz=1.8)
    c.cube("body", (7.8, 9.4, -2.2), (0.6, 0.6, 0.8), "glow")
    c.cube("body", (9.4, 9.4, -2.2), (0.6, 0.6, 0.8), "glow")
    held(c, "spear_eye")


@djinn
def haagenti(c):
    """The winged bull who turns metal to gold (Goetia); concept Metal: a bull's head, plates of bronze, molten gold that runs down him and drips."""
    head(c, "stern", brow="hair", mouth=None, marks=((6, 13, "gold"), (7, 14, "gold")))
    muzzle(c, 3.0, "skin", "skin2", y=6.2, w=6.4, teeth=False)
    hoop(c, "brow", (0, 6.6, -8.2), 1.5, 6, 0.6, "gold", 180, 360)                                      # the ring in his nose
    torso(c, "buff", claws=None, fore="skin", pads=None, bracer="gold")
    for s in SIDES:
        c.chain(P.sb("horn", s), [(s * 4.4, 13.4, -1.0), (s * 9.0, 14.0, -1.4), (s * 12.0, 17.0, -3.0), (s * 11.8, 21.0, -5.0)], 3.0, 1.2, "bone")
        c.cube(P.sb("horn", s), (s * 6.4 - 0.7, 11.8, -2.9), (1.4, 3.8, 3.8), "gold")
        c.seg(P.sb("horn", s), (s * 11.8, 20.4, -4.8), (s * 11.4, 22.8, -6.0), 1.0, "gold")
        c.chain(P.sb("ear", s), [(s * 4.8, 10.8, 0.4), (s * 8.4, 9.4, 1.0)], 2.4, 1.6, "skin", 0.5)
        a = P.sb("arm", s)
        c.cube(a, (s * 6.5 - 2.7, 4.0, -2.9), (5.4, 3.0, 5.8), "petal")
        c.cube(a, (s * 6.9 - 2.3, 6.4, -2.4), (4.6, 1.5, 4.8), "gold")
        for k in range(3):                                                                            # rivets
            c.cube(a, (s * 6.5 - 1.9 + 1.5 * k, 4.8, -3.2), (0.8, 0.8, 0.5), "gold")
        for k in range(4):                                                                            # wings of beaten plates
            t = math.radians(118 - 26 * k)
            c.seg("back", (s * 2.6, 3.4, 3.4 + 0.3 * k), (s * (2.6 + math.sin(t) * 13), 3.4 + math.cos(t) * 13, 5.0 + 0.3 * k), 3.2, "petal" if k % 2 else "gold", wz=0.6)
        c.seg("body", (s * 2.6, 1.4, -3.0), (s * 2.2, -1.8, -2.8), 1.0, "gem", wz=0.6)                  # molten gold
    c.cube("body", (-4.6, 1.2, -3.5), (9.2, 4.2, 1.2), "petal")
    c.cube("body", (-1.4, 1.8, -4.0), (2.8, 2.8, 0.8), "gold")
    c.cube("body", (-0.8, 2.4, -4.3), (1.6, 1.6, 0.6), "gem")
    locks(c, ((1.2, 15.0, -4.0, 2.6, 17.8, -3.0, 2.8), (3.4, 15.0, -1.0, 4.6, 17.0, 1.2, 2.8), (3.6, 14, 3.0, 5.0, 6.4, 5.8, 3.6), (1.2, 14, 4.0, 1.6, 4.6, 6.6, 3.2)))
    c.cube("hair", (-5.2, 9.0, 0.4), (10.4, 6.6, 4.8), "hair")
    belt(c, 7.2, 5.2, sash="petal")
    for b, y, r, n, ln in (("tail1", -3.4, 2.6, 6, 4.4), ("tail2", -7.0, 2.1, 5, 4.4), ("tail3", -10.8, 1.5, 4, 4.2)):     # plates that overlap, gold running between
        hanging(c, ((b, y, n, r, ln, 2.9),), "petal", "wood", 0.0, 1.1)
        for k in range(3):
            a = 2 * math.pi * k / 3 + y
            c.seg(b, (math.cos(a) * r * 1.3, y - 0.6, math.sin(a) * r * 1.2), (math.cos(a) * r * 1.4, y - ln - 0.8, math.sin(a) * r * 1.3), 0.8, "gem")
    for k, (y, w) in enumerate(((-15.0, 2.2), (-17.6, 1.6), (-20.0, 1.0))):
        c.cube("tail4", (-w / 2, y - w, -w / 2), (w, w * 1.3, w), "gem" if k else "gold")
    held(c, "cleaver")


@djinn
def furcas(c):
    """The cruel old knight with a long beard (Goetia); concept Ice: a beard of icicles, a helm with a crest of ice, plate white with frost, a cloak of snow."""
    head(c, "stern", brow="white", mouth=None, marks=((7, 12, "white"), (8, 13, "white"), (6, 13, "white")))
    torso(c, "buff", top="silver", waist="silver", claws="ice", sleeve="silver", fore="silver", pads=None, bracer="ice")
    c.cube("brow", (-4.0, 4.4, -5.6), (8.0, 3.2, 2.0), "white")
    c.cube("brow", (-2.4, 7.0, -5.3), (4.8, 1.0, 1.0), "white")
    for k in range(5):
        c.seg("brow", ((k - 2) * 1.6, 5.4, -5.0), ((k - 2) * 1.5, -2.4 + abs(k - 2) * 1.9, -5.4), 1.7, "ice" if k % 2 else "white", wz=1.4)
    c.cube("hair", (-5.5, 13.4, -5.0), (11, 3.0, 10.4), "silver")                                      # the helm
    c.cube("hair", (-5.4, 7.0, 0.4), (10.8, 7.0, 5.0), "silver")
    c.cube("hair", (-0.8, 12.0, -5.5), (1.6, 3.4, 0.8), "silver")
    for k in range(5):
        shard(c, "crown", (0, 15.8 - 0.8 * max(0, k - 2), -3.6 + 2.0 * k), (0, 22.4 - 0.9 * k, -4.4 + 3.4 * k), 2.0, "ice")
    for s in SIDES:
        c.cube("hair", (s * 5.2 - 0.6, 6.6, -4.8), (1.2, 7.4, 5.6), "silver")
        for k in range(3):
            shard(c, P.sb("ear", s), (s * 5.4, 12.6 - 1.6 * k, 0), (s * (10.4 - 1.4 * k), 16.6 - 2.8 * k, 2.4), 1.7, "ice")
        a = P.sb("arm", s)
        c.cube(a, (s * 6.4 - 2.5, 4.0, -2.7), (5.0, 2.8, 5.4), "silver")
        for k in (-1, 0, 1):
            shard(c, a, (s * (6.4 + 0.9 * k), 6.4, 0.4 * k), (s * (7.4 + 2.0 * k), 10.6 - abs(k), 0.8 * k), 1.5, "ice")
        for k in range(3):
            c.seg("cape", (s * (1.2 + 1.6 * k), 5.6, 3.4), (s * (2.0 + 2.6 * k), -10.0 + 2.4 * k, 6.8), 2.9, "cloth2" if k % 2 else "white", wz=0.8)
    c.cube("scarf", (-5.6, 4.8, -3.3), (11.2, 1.8, 7.0), "white")
    c.cube("body", (-1.0, 1.6, -3.4), (2.0, 2.0, 0.8), "gem", rot=(0, 0, 45), pivot=(0, 2.6, -3))
    belt(c, 7.0, 5.0, sash="cloth")
    hanging(c, SKIRT[:2], "silver", "cloth", 0.0, 1.2)
    for b, y, n, r, ln in (("tail3", -10.8, 6, 1.6, 6.0), ("tail4", -14.6, 4, 0.9, 7.0)):
        for k in range(n):
            a = 2 * math.pi * k / n
            shard(c, b, (math.cos(a) * r, y, math.sin(a) * r), (math.cos(a) * r * 0.8, y - ln * (0.7 + 0.3 * (k % 2)), math.sin(a) * r * 0.8), 1.7, "ice")
    held(c, "halberd")


@djinn
def balam(c):
    """The king with three heads, bull, man and ram, who tells past, present and future (Goetia); concept Fate: three faces, threads that run from his fingers to a spindle."""
    head(c, "closed", brow="hair", mouth="line", marks=((3, 12, "glow"), (3, 14, "glow"), (3, 16, "glow")))
    torso(c, "buff", waist="cloth", claws=None, bracer="gold", pads="gold")
    for s in SIDES:                                                                                   # bull and ram look to the sides
        c.cube("hair", (s * 7.0 - 2.0, 6.6, -3.4), (4.0, 7.4, 7.0), "skin2")
        c.cube("hair", (s * 10.0 - 1.6, 6.8, -2.0), (3.2, 3.2, 4.2), "skin2")
        c.cube("hair", (s * 11.7 - 0.3, 8.6, -1.4), (0.6, 0.9, 3.0), "black")
        for z in (-2.6, 1.6):
            c.cube("hair", (s * 9.0 - 0.25, 10.8, z), (0.5, 1.2, 1.5), "glow")
    for z in (-3.0, 3.4):                                                                             # the bull's horns
        c.chain("horn_l", [(7.0, 13.4, z), (8.4, 15.2, z * 1.8), (11.0, 17.6, z * 1.7)], 1.7, 0.9, "bone")
    for z in (-3.2, 3.6):                                                                             # the ram's
        c.chain("horn_r", [(-7.0, 13.6, z), (-6.6, 15.0, z * 1.7), (-7.8, 12.6, z * 2.1), (-9.4, 10.6, z * 1.9), (-10.4, 12.0, z * 1.6)], 2.0, 1.0, "wood")
    hoop(c, "crown", (0, 18.4, 0), 3.0, 10, 0.9, "gold")                                                # a crown that is a wheel of fate
    for k in range(5):
        a = math.pi / 2 + 2 * math.pi * k / 5
        c.seg("crown", (0, 18.4, 0), (math.cos(a) * 4.8, 18.4 + math.sin(a) * 4.8, 0), 0.6, "gold", over=0)
        c.cube("crown", (math.cos(a) * 4.8 - 0.6, 18.4 + math.sin(a) * 4.8 - 0.6, -0.6), (1.2, 1.2, 1.2), "gem")
    c.cube("crown", (-5.2, 14.4, -4.8), (10.4, 1.4, 9.6), "gold")
    c.cube("hair", (-5.0, 7.0, 3.6), (10, 8, 2.0), "hair")
    ends = [(9.0, -8.6, -6.0), (11.6, 1.0, -6.4), (8.0, 4.4, -8.4), (13.2, -3.4, -3.0), (6.8, -12.2, -4.4)]
    for k, e in enumerate(ends):                                                                       # threads from the left hand, each with its end
        c.seg("acc", (5.7, -4.4, -1.4), e, 0.28, "glow", over=0)
        c.cube("acc", (e[0] - 0.7, e[1] - 0.7, e[2] - 0.7), (1.4, 1.4, 1.4), ("gold", "gem", "bone")[k % 3], rot=(0, 45, 45), pivot=e)
    c.seg("scarf", (4.2, 5.8, -2.8), (-3.4, -2.8, -2.9), 2.8, "cloth2", wz=0.7)
    for s in SIDES:
        c.seg("scarf", (s * 3.0, 5.6, 3.0), (s * 5.4, -7.4, 6.0), 3.6, "cloth2", wz=0.8)
    necklace(c, 5.8, 2.0, 6.6, -3.3)
    belt(c, 7.2, 5.2, sash="cloth2")
    hanging(c, SKIRT, "cloth", "cloth2", 0.5, 1.15)
    held(c, "flame_trident")


@djinn
def camio(c):
    """The thrush who becomes a man with a sharp sword (Goetia; here the crow); concept Illusion: a crow's beak and cloak of feathers, half of him coming apart into crows."""
    head(c, "lit", brow=None, mouth=None, third=True)
    c.cube("brow", (-1.8, 8.4, -8.0), (3.6, 2.6, 3.8), "iron")                                          # the beak
    c.cube("brow", (-1.2, 7.8, -11.0), (2.4, 2.4, 3.4), "iron")
    c.cube("brow", (-0.7, 6.8, -12.4), (1.4, 2.2, 1.8), "iron")
    torso(c, "slim", waist="cloth", claws="iron", sleeve="black", pads=None, bracer="silver")
    c.cube("hair", (-5.5, 7.0, -1.4), (11, 9.2, 6.8), "black")
    c.cube("hair", (-5.6, 14.4, -5.0), (11.2, 1.8, 4.0), "black")
    for k in range(-2, 3):
        c.seg("crown", (k * 1.8, 15.6, -1.0), (k * 2.8, 20.4 - abs(k) * 1.0, 3.4), 2.0, "black" if k % 2 else "cloth2", wz=0.7)
    for s in SIDES:
        c.cube("hair", (s * 5.3 - 0.6, 7.6, -4.6), (1.2, 7.6, 3.6), "black")
        for r, (n, y, ln) in enumerate(((5, 5.8, 5.4), (5, 4.6, 8.0))):                                 # a collar of feathers
            for k in range(n):
                a = math.radians(-50 + 38 * k)
                c.seg("scarf", (s * math.cos(a) * 3.6, y, math.sin(a) * 2.8), (s * math.cos(a) * (3.6 + ln * 0.66), y - ln * 0.62, math.sin(a) * (2.8 + ln * 0.42)), 2.4, "black" if (k + r) % 2 else "cloth2", wz=0.6)
    feather_wing(c, "back", 1, (2.0, 4.2, 3.6), n=7, a0=150, a1=24, length=16, w=2.8, sw="black", tip="cloth2")       # one wing whole
    for k, (x, y, z, q) in enumerate(((-7.6, 6.4, 4.2, 1.2), (-11.0, 9.6, 3.4, 1.0), (-13.6, 4.4, 2.4, 1.0), (-10.4, 0.4, 5.0, 0.9), (-15.4, 11.6, 0.8, 0.8), (-13.0, 15.4, 3.0, 0.7))):   # the other is crows
        c.cube("acc", (x - 1.0 * q, y - 0.8 * q, z - 1.6 * q), (2.0 * q, 1.6 * q, 3.4 * q), "black")
        c.cube("acc", (x - 0.7 * q, y + 0.2 * q, z - 2.8 * q), (1.4 * q, 1.4 * q, 1.5 * q), "black")
        c.cube("acc", (x - 0.3 * q, y + 0.5 * q, z - 3.8 * q), (0.6 * q, 0.5 * q, 1.1 * q), "gold")
        for t in SIDES:
            c.seg("acc", (x, y, z), (x + t * 3.6 * q, y + (2.2 if k % 2 else -1.4) * q, z + 0.8), 2.0 * q, "cloth2", wz=0.4)
    c.cube("body", (-0.9, 1.4, -2.9), (1.8, 1.8, 0.8), "gem", rot=(0, 0, 45), pivot=(0, 2.3, -2.6))
    belt(c, 6.2, 4.6, sash=None)
    for b, y, n, r, ln, w in (("tail1", -3.2, 8, 2.8, 5.8, 2.3), ("tail2", -7.4, 7, 2.3, 5.4, 2.1), ("tail3", -11.0, 5, 1.6, 5.2, 1.9), ("tail4", -14.6, 4, 0.9, 6.0, 1.6)):
        for k in range(n):
            a = 2 * math.pi * k / n + y
            c.seg(b, (math.cos(a) * r, y, math.sin(a) * r * 0.85), (math.cos(a) * r * 1.35, y - ln, math.sin(a) * r * 1.2), w, "black" if k % 2 else "cloth2", wz=0.6)
    held(c, "quill_staff")


@djinn
def murmur(c):
    """The soldier on a vulture whom two trumpeters announce (Goetia: he makes the dead answer); concept Soul: a skull mask, drums on his back, pale souls that rise from him."""
    head(c, "lit", brow=None, mouth=None, third=False)
    c.cube("brow", (-4.6, 7.0, -5.3), (9.2, 8.6, 1.0), "bone", art={"front": skull})
    c.cube("brow", (-3.2, 5.0, -5.2), (6.4, 2.2, 1.2), "bone")
    for k in range(5):
        c.cube("brow", (-2.7 + 1.2 * k, 6.2, -5.6), (0.8, 1.2, 0.6), "white")
    torso(c, "buff", claws="bone", pads="bone", bracer="wood", marks=tuple((x, y, "white") for y in (3, 5, 7) for x in (1, 2, 3, 4, 5)))
    locks(c, ((1.0, 15.4, -3.6, 3.4, 19.4, -1.0, 1.9), (3.4, 15.2, -2.0, 7.4, 17.6, 1.0, 1.9), (4.8, 13.8, -0.6, 8.6, 8.4, 0.6, 1.8), (4.6, 13.4, 1.8, 7.6, 3.4, 4.4, 1.8), (3.2, 14, 3.8, 5.2, 0.6, 7.0, 1.8), (1.2, 14, 4.4, 1.8, -1.4, 7.8, 1.8)))
    hair_cap(c, 9.0)
    for s in SIDES:
        for x, y, z in ((8.4, 8.8, 0.6), (7.4, 4.2, 4.2), (5.1, 1.4, 6.8)):
            c.cube("hair", (s * x - 1.1, y, z - 1.1), (2.2, 0.9, 2.2), "gold")
        c.seg("scarf", (s * 3.4, 5.4, -3.0), (s * -2.0, -2.4, -2.9), 1.4, "wood", wz=0.7)
    for k in range(5):                                                                                # a ring of drums, as a thunder god carries
        a = math.radians(-20 + 55 * k)
        x, y = math.cos(a) * 11.0, 3.0 + math.sin(a) * 11.0
        c.cube("back", (x - 2.2, y - 2.2, 4.8), (4.4, 4.4, 2.6), "cloth", rot=(0, 0, 45 + math.degrees(a)), pivot=(x, y, 6))
        c.cube("back", (x - 1.8, y - 1.8, 4.4), (3.6, 3.6, 0.6), "bone", rot=(0, 0, 45 + math.degrees(a)), pivot=(x, y, 6))
        c.cube("back", (x - 0.7, y - 0.7, 4.2), (1.4, 1.4, 0.4), "accent", rot=(0, 0, 45 + math.degrees(a)), pivot=(x, y, 6))
    hoop(c, "back", (0, 3.0, 6.4), 11.0, 14, 0.8, "gold", -20, 200)
    for k in range(4):                                                                                # souls: a small pale head with a trail
        a = 0.6 + 2 * math.pi * k / 4
        x, z, y = math.cos(a) * 9.5, math.sin(a) * 7.5 - 1, -4.0 + 3.2 * (k % 3)
        c.cube("acc", (x - 1.3, y, z - 1.3), (2.6, 2.6, 2.6), "white", rot=(0, 90 - math.degrees(a) + 180, 0), pivot=(x, y, z))
        c.seg("acc", (x, y + 0.6, z), (x * 0.86, y - 4.6, z * 0.86 + 0.8), 1.6, "glow", wz=1.2)
        for q in SIDES:
            c.cube("acc", (x + q * 0.7 - 0.35, y + 1.1, z - 1.5), (0.7, 0.8, 0.4), "black")
    belt(c, 7.2, 5.2)
    hanging(c, SKIRT, "cloth", "cloth2", 0.3, 1.15)
    held(c, "drum_mace")


def skull(b, g, p):
    h, w = b.shape[:2]
    ink = np.array((30, 18, 44))
    for s in (0, 1):
        for x in range(2, 7):
            for y in range(6, 11):
                if (x, y) in ((2, 6), (6, 6), (6, 10), (2, 10)):
                    continue
                xx = w // 2 + x if s else w // 2 - 1 - x
                dot(b, xx, y, ink)
                if 3 <= x <= 4 and 7 <= y <= 8:
                    dot(b, xx, y, np.array(p["glow"]))
                    dot(g, xx, y, np.array(p["glow"]) * 0.9)
        for y in (12, 13, 14):
            dot(b, w // 2 + (1 if y == 14 else 0) if s else w // 2 - 1 - (1 if y == 14 else 0), y, ink)
        for y in range(1, 5):
            dot(b, w // 2 + (y % 2) + 4 * s - 2, y, np.array(p["accent"]))


LOOK = {  # skin, and what differs from the old table
    "baal": ("5F8FD6", dict(hair="1E2740", cloth="2A4C9C", cloth2="E8E4F4", wing="2B3C74", accent="3C8CFF", glow="BFE4FF", eye="FFE27A")),
    "amon": ("6FA0DE", dict(hair="FFFFFF", cloth="FFFBF0", cloth2="C8462A", accent="FF5A14", glow="FFB05A", eye="FF9A2E")),
    "vinea": ("74C0FA", dict(hair="1F5FC4", cloth="1F8FC0", cloth2="D8F6FF", accent="2D9CDB", glow="B5F0FF", eye="2FA8E8")),
    "focalor": ("6CA6E0", dict(hair="20303E", cloth="17806E", cloth2="C8F4E2", accent="2FD08E", glow="B8FFE0", eye="4FE8B0")),
    "zagan": ("7FB2D8", dict(hair="1F3A2A", cloth="2F7A3C", cloth2="A8D88A", vine="4E7A3A", petal="E878B4", accent="58C75A", glow="C8FF8A", eye="A8FF6A")),
    "zepar": ("5C84CC", dict(hair="3A1626", cloth="8E2434", cloth2="F0B87A", wing="7A2038", accent="D43A3A", glow="FF9A7A", eye="FFD24A")),
    "paimon": ("86B4EE", dict(hair="E6E0F4", cloth="1F9CB4", cloth2="F4F0FF", accent="4FC3D6", glow="DFFAFF", eye="C46CE8")),
    "valefor": ("7E8EDC", dict(hair="4A3A9A", cloth="5A3DB5", cloth2="E0D2FF", petal="F0A8C0", accent="5A3DB5", glow="D8C4FF", eye="FFE06A")),
    "vepar": ("7CC6E8", dict(hair="1E6A78", cloth="0F8C96", cloth2="D8FFF8", wing="1AB8BE", petal="F08CB8", accent="00A6B8", glow="BFFCFF", eye="38D8D0")),
    "agares": ("5E9ED0", dict(hair="D8893A", cloth="1F7A5C", cloth2="E8D8A8", accent="1FA37A", glow="B8FFE0", eye="FFC83A")),
    "crocell": ("76A8E4", dict(hair="DCEBFA", cloth="3C6CB8", cloth2="E8F6FF", accent="9ADCF0", glow="E4FAFF", eye="58C8F8")),
    "vassago": ("A8C8F0", dict(hair="FFFFFF", cloth="2F55D8", cloth2="D8E2FF", accent="2F55D8", glow="B8CCFF", eye="FFDC6A")),
    "furfur": ("7F9CE4", dict(hair="5C3A9C", cloth="7A48C8", cloth2="F4E4FF", accent="B77BFF", glow="F1DDFF", eye="FFB0F0")),
    "barbatos": ("5F9AC8", dict(hair="5A3420", cloth="2E6A34", cloth2="C8DCA0", vine="6A7A34", accent="2E7D32", glow="CFFFB0", eye="F0C83A")),
    "gusion": ("86B8E8", dict(hair="24405C", cloth="2E6490", cloth2="E4F2FC", accent="3D7EAA", glow="D6F2FF", eye="8FE8FF")),
    "dantalion": ("9AAEF0", dict(hair="2A2040", cloth="7A4CB8", cloth2="F0E6FF", petal="B48AF0", accent="C0A0FF", glow="F2E8FF", eye="E88AF8")),
    "alloces": ("5C94DC", dict(hair="E8892B", cloth="A83A1E", cloth2="FFE0A0", petal="F0A0A0", accent="E8892B", glow="FFF0B0", eye="FFD23A")),
    "glasya_labolas": ("4E74B8", dict(hair="241A24", cloth="A00000", cloth2="E0B0A0", accent="C01818", glow="FF9090", eye="FF5A3A")),
    "belial": ("A8B4E8", dict(hair="D8C8DC", cloth="5A0E2A", cloth2="FF9AB4", accent="D0204E", glow="FF7096", eye="FF4A78")),
    "marchosias": ("6F8CC4", dict(hair="5A1A14", cloth="B83A20", cloth2="F0B080", petal="E08A90", accent="E23A22", glow="FFA878", eye="FFD060")),
    "sitri": ("7FB0E4", dict(hair="F0D890", cloth="E0B030", cloth2="FFF8E4", petal="FFE070", accent="FFE070", glow="FFFFFF", eye="FFB830")),
    "bifron": ("7A74CC", dict(hair="2E2068", cloth="4A2CB8", cloth2="9C86FF", accent="9A78FF", glow="D2C2FF", eye="D2C2FF")),
    "bael": ("5A7CB4", dict(hair="3A2A1E", cloth="7A1428", cloth2="C9A227", accent="C9A227", glow="FFF0A0", eye="FFD850")),
    "shax": ("94A8D4", dict(hair="D4D6E4", cloth="4A4C68", cloth2="ECECF6", accent="8E8EA8", glow="F0F0FF", eye="C8C8E8")),
    "buer": ("6CAAD0", dict(hair="7A9A2C", cloth="5A8A28", cloth2="C8E870", petal="F0C850", vine="6A7A34", accent="9CCC3B", glow="F4FFC0", eye="D8F060")),
    "andrealphus": ("6C9CF0", dict(hair="16286A", cloth="1A3AA0", cloth2="38B8C8", accent="2F6FDB", glow="D8ECFF", eye="A8D4FF")),
    "kimaris": ("56608C", dict(hair="2A1E30", cloth="3A2444", cloth2="6A3A6A", accent="8A2A48", glow="FF6A8A", eye="FF6A8A")),
    "amdusias": ("A8ACEC", dict(hair="F0D0F4", cloth="9A4CC4", cloth2="F8E4FF", accent="D58AF0", glow="FFE3FF", eye="FF9CF0")),
    "decarabia": ("78B8DC", dict(hair="B87840", cloth="C87A3C", cloth2="F4E0B0", petal="F0C860", accent="E0B45A", glow="FFF4C8", eye="FFC850")),
    "seere": ("9CC8F0", dict(hair="F0ECC8", cloth="C8B060", cloth2="FFFCEC", accent="4C84C0", glow="FFFFFF", eye="90E0A0")),
    "andromalius": ("8CA0DC", dict(hair="1A1A50", cloth="4A50B4", cloth2="E4E8FF", accent="2B2B6B", glow="9CA8FF", eye="9CA8FF")),
    "haagenti": ("5C86B0", dict(hair="3A2414", cloth="6A4020", cloth2="B87333", petal="B8682C", accent="B87333", glow="FFB84A", eye="FFC04A")),
    "furcas": ("8CB4DC", dict(hair="F0F4F8", cloth="4A6A94", cloth2="C8DCF0", accent="AAB7C8", glow="E4F6FF", eye="8CE0FF")),
    "balam": ("6E92CC", dict(hair="5A2A14", cloth="A04818", cloth2="F0B060", accent="D1622A", glow="FFE0A0", eye="FFE0A0")),
    "camio": ("6A84B4", dict(hair="10141C", cloth="1E2A3C", cloth2="46587A", accent="2A3340", glow="A0C8FF", eye="A0C8FF")),
    "murmur": ("6E74B8", dict(hair="C8A8E8", cloth="4A2878", cloth2="A070D8", accent="8A50D0", glow="E8C8FF", eye="E8C8FF")),
}


def build(spec):
    c = Mini(spec)
    ALL[spec["id"]](c)
    dark_crest(c)
    c.pack()
    return c


def specs():
    with open(os.path.join(HERE, "specs.json")) as f:
        for s in json.load(f)["djinn"]:
            if s["id"] in ALL:
                skin, pal = LOOK[s["id"]]
                yield dict(s, skin=skin, pal=dict(s["pal"], **pal), out=s["id"] + "_v3")


def write(root, ids=()):
    for d in ("geo/entity", "textures/entity"):
        os.makedirs(os.path.join(root, d), exist_ok=True)
    for spec in specs():
        if ids and spec["id"] not in ids:
            continue
        c = build(spec)
        name = "tinydjinn_" + spec["out"]
        with open(os.path.join(root, "geo/entity", name + ".geo.json"), "w") as f:
            json.dump(c.m.geo(), f, separators=(",", ":"))
        for tag, dark in (("", False), ("_dark", True)):
            for part, img in zip(("", "_glow"), c.textures(dark)):
                img.save(os.path.join(root, "textures/entity", name + tag + part + ".png"), optimize=True)
        print("%-10s %3d cubes, texture %d of %d rows" % (spec["id"], c.count(), c.y + c.row, T))


if __name__ == "__main__":
    write(sys.argv[1], sys.argv[2:])
