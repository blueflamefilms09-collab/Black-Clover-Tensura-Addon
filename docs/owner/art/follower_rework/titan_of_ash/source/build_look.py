"""Titan of Ash (UR tank): skin 64x64, head pieces (statue face, crown of broken rock, stone curls, ash smoke) and stone armour, robe and open hand. PREVIEW ONLY; writes ../model/ and groups.txt. Needs pillow, numpy.
Script-made with npc_skin_guide/tools/skin_kit.py (the rule 15 fallback): NOT Blender, NOT Blockbench. One texel = one model unit = one skin pixel.   python3 -B build_look.py"""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, "..", "model")
sys.path.insert(0, os.path.join(HERE, *[".."] * 6, "npc_skin_guide", "tools"))
from skin_kit import *; from heads import paint_head

# s pale weathered stone, d deep stone, r robe of stone folds, b pale bronze, c the faded red cloth of the card, a ash smoke, e the pale light (glow mask)
M = {"s": ["#3b3435", "#645a58", "#8b7f7a", "#b0a49c", "#d6ccc2"], "d": ["#211c20", "#38312f", "#524846", "#6e625e", "#8c7f78"], "r": ["#2c2526", "#443936", "#5f514b", "#7d6c63", "#a08f83"],
     "b": ["#4b3421", "#7d5c33", "#b08b51", "#d6b478", "#f3deac"], "c": ["#401f20", "#64302c", "#8a443a", "#a95f4e", "#c4866f"], "a": ["#352f32", "#544b4a", "#776c69", "#9b8f89", "#c0b5ac"],
     "e": ["#b9772f", "#eeb457", "#ffdc90", "#fff0c4", "#fffcec"]}
h3 = lambda a, b, s: (((int(a) * 73856093 ^ int(b) * 19349663 ^ int(s) * 83492791) & 0xffffffff) * 2654435761 >> 13) % 997 / 997
lim = lambda v: max(0, min(4, int(v)))

# ---------------------------------------------------------------- pixel painters: f(i, j, w, h) -> (material, step 0..4) or None (see-through)
def crack(seed, i, j, w, h):
    """one crack that walks down the face, a pixel to the side now and then"""
    if w < 4 or h < 4 or h3(seed, 5, w) < .25: return False
    x = 1 + int(h3(seed, 1, h) * (w - 2))
    for k in range(j): x += (0, 1, 0, -1)[int(h3(seed, k, 3) * 4)]
    return i == max(0, min(w - 1, x)) and j < h * (.3 + .45 * h3(seed, 2, w))
def rock(seed, m="s", base=2, lit=False):
    """hewn stone: patches two pixels wide, a light upper edge, a dark lower one, one crack; lit = the pale light shows in part of the crack"""
    def f(i, j, w, h):
        if crack(seed, i, j, w, h): return ("e", 1) if lit and j % 5 == 2 else ("d" if m != "d" else "d", 0)
        p = h3((i + (j // 3) % 2) // 3, j // 3, seed); return m, lim(base + (p > .74) - (p < .20) + (j == 0) - (j == h - 1 and h > 2))
    return f
def plate(seed, m="s", miss=(0,), base=2, edge="b"):
    """a stone plate: its lower edge is broken (miss = pixels torn off per column) and bound in pale bronze, as on the card"""
    g = rock(seed, m, base)
    def f(i, j, w, h):
        b = h - 1 - miss[i % len(miss)]; return None if j > b else (edge, lim(2 + (h3(i, seed, 9) > .4) + (h3(i, seed, 2) > .8))) if j == b else g(i, j, w, h) if j < b - 1 else (m, lim(g(i, j, w, h)[1] - 1))
    return f
def scales(seed, m="s"):
    """rows of overlapping stone scales, three pixels high, each with a bronze lower edge"""
    def f(i, j, w, h):
        k = j // 3; x = (i + 2 * (k % 2)) % 4; y = j % 3; return ("b", 2) if y == 2 and x == 1 else ("d", 1) if y == 2 else ("d", 0) if x == 3 and y == 1 else (m, lim(2 + (y == 0) + (h3((i + 2 * (k % 2)) // 4, k, seed) > .6) - (h3((i + 2 * (k % 2)) // 4, k, seed) < .25)))
    return f
def fold(seed, m="r", crumble=0, base=2, hem=None):
    """cloth turned to stone: long folds; crumble = how many rows at the hem break up into ash, paler the lower"""
    def f(i, j, w, h):
        left = h - 1 - j; tear = int(h3((i + seed) // 2, seed, 1) * crumble)
        if crumble and left < tear and not (left == tear - 2 and h3(i, seed, 6) > .55): return None
        if crumble and left < tear + 2: return "a", 2 + (h3(i, j, seed) > .4) + (left == tear)
        if hem and left == 0: return hem, 2 + (i % 3 == 1)
        return m, lim(base + (1, 0, -1, 0, 1, -1)[(i + seed) % 6] - (h3(i, j // 4, seed) > .8) + (h3(i, j // 5, seed + 2) > .84) + (j == 0))
    return f
def ragged(seed, crumble=4, m="c"):
    g = fold(seed, m)
    def f(i, j, w, h): t = int(h3(i, seed, 1) * crumble); left = h - 1 - j; return None if left < t else (m, 1) if left == t else ("d", 1) if h3(i, j // 2, seed + 4) > .93 and j > 2 else g(i, j, w, h)
    return f
PUFF = ((3, 3, 4, 3, 2), (2, 3, 3, 2, 1), (2, 2, 2, 1, 1), (1, 1, 1, 0, 0))
def smoke(seed, base=0, lit=False):
    """ash cloud: round puffs, lit from above, dark in between; here and there the light below shines through"""
    def f(i, j, w, h):
        k = j // 4; u = i + 3 * (k % 2) + seed; v = PUFF[j % 4][u % 5]; return ("e", 1) if v == 0 and lit and h3(i, j, seed) > .82 else ("a", lim(v + base - (h3(u // 5, k, seed) > .75)))
    return f
def strip(seed, m="d"):                                                                                            # a tongue of the war skirt: bronze rim, a stud, a pointed end
    def f(i, j, w, h):
        if w > 1 and j == h - 1 and i in (0, w - 1): return None
        if j >= h - 2 or (w > 2 and i in (0, w - 1)): return "b", lim(2 + (j == h - 2) - (i == w - 1))
        if j == h - 4 and i == w // 2 and w > 2: return "b", 3
        return m, lim(3 - (i + seed) % 2 - (h3(i, j // 2, seed) > .7))
    return f
def flat(m, v=2): return lambda i, j, w, h: (m, lim(v + (j == 0) - (j == h - 1 and h > 1)))
def rows(R, side): return {"front": lambda i, j, w, h: None if R[j][i] == "." else (R[j][i].lower(), 3 if R[j][i].isupper() else 1), "*": side}
WHEEL = {"front": lambda i, j, w, h: None if (i in (0, w - 1) and j in (0, h - 1)) else ("b", ((0, 3, 4, 3, 0), (3, 1, 1, 1, 3), (3, 1, 4, 1, 2), (3, 1, 1, 1, 2), (0, 2, 2, 2, 0))[j][i]), "*": lambda i, j, w, h: None if min(w, h) == 1 and max(i, j) in (0, 4) or min(w, h) == 1 and (i + j) == 0 else ("b", 1)}      # the sun wheel brooch of the card, spokes and hub

# ---------------------------------------------------------------- turned cubes
def euler(R): return [round(math.degrees(v), 2) + 0. for v in (-math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), -math.atan2(R[1, 0], R[0, 0]))]
def frame(down, front): y = -np.array(down, float); y /= np.linalg.norm(y); f = np.array(front, float); f -= y * (f @ y); z = -f / np.linalg.norm(f); return np.stack([np.cross(y, z), y, z], 1)
class Pieces(Armour):
    """skin_kit's Armour with a pixel painter; every "e" pixel also goes on the glow mask; group() notes which cubes move together"""
    def __init__(self, file): super().__init__(M, 128); self.file, self.glow, self.n, self.moves = file, Image.new("RGBA", (128, 128)), 0, []
    def add(self, bone, o, size, art, inf=0., rot=None, pivot=None):
        w, h, d = size; W, H = 2 * (w + d), h + d; x, y, r = self.row
        if x + W > 128: x, y, r = 0, y + r, 0
        assert y + H <= 128, "sheet full"; self.row = [x + W, y, max(r, H)]; art = art if isinstance(art, dict) else {"*": art}
        for f, (a, b, fw, fh) in face_rects(x, y, size).items():
            fn = art.get(f, art.get("*"))
            for j in range(fh):
                for i in range(fw):
                    q = fn(i, j, fw, fh) if fn else None
                    if q is None: continue
                    v = q[1] if q[0] == "e" or f in art else lim(q[1] + (f == "top") - (f == "bottom")); c = (*self.mats[q[0]][v], 255); self.img.putpixel((a + i, b + j), c)
                    if q[0] == "e": self.glow.putpixel((a + i, b + j), c)
        c = {"origin": [round(v, 2) for v in o], "size": list(size), "uv": [x, y], "inflate": inf}
        if rot: c["rotation"], c["pivot"] = [round(v, 1) for v in rot], [round(v, 2) for v in (pivot or [o[k] + size[k] / 2 for k in range(3)])]
        self.cubes[bone].append(c); self.n += 1
    def bar(self, bone, p, q, w, d, art, front=(0, 0, -1), inf=0.):
        """a cube from p to q; its painted front looks towards `front`, row 0 of the picture is at p"""
        p, q = np.array(p, float), np.array(q, float); n = max(1, round(float(np.linalg.norm(q - p)))); self.add(bone, (p[0] - w / 2, p[1] - n, p[2] - d / 2), (w, n, d), art, inf, euler(frame(q - p, front)), list(p))
    def group(self, name, bone, build, how): n = len(self.cubes[bone]); build(); self.moves.append((name, bone, n, len(self.cubes[bone]) - 1, how))
    def save(self, kit=False): stem = os.path.join(OUT, "titan_of_ash_" + self.file); super().save(stem, kit); self.glow.save(stem + "_glow.png")

def skin():
    s = Skin({**{k: M[k] for k in "drbce"}, "h": M["a"], "s": M["s"]}); paint_head(s, "folgen", "#eeb457", "#fff0c4", "#211c20", "#eeb457")      # fixed head; hair = grey stone curls, skin = pale stone
    F = lambda x, y, c, over=False: s.px("head", "front", x, y, c, over)
    face = ("ssssssss", "ssssssss", "SSSSSSSS", "dddddddd", "dEeSSeEd", "sssSSsss", "SSDDDDSS", "sSSSSSSs")                 # brow, sockets with small lit eyes, nose, a closed mouth that points down, jaw
    for y, line in enumerate(face):
        for x, m in enumerate(line):
            if y > 1: F(x, y, {"S": ("s", 3), "s": ("s", 2), "d": ("d", 0), "D": ("d", 1), "E": ("e", 1), "e": ("e", 4)}[m])
    for x, y, c in ((0, 5, ("s", 1)), (7, 5, ("s", 1)), (2, 6, ("d", 2)), (5, 6, ("d", 2)), (1, 7, ("s", 1)), (6, 5, ("s", 1)), (0, 7, ("s", 1)), (7, 7, ("s", 1))): F(x, y, c)
    for x in (1, 2, 5, 6): F(x, 2, None, True) if s.img.getpixel((40 + x, 10))[3] else None
    for n, p in enumerate(("body", "arm_r", "arm_l", "leg_r", "leg_l")):
        for k, f in enumerate(("right", "front", "left", "back", "top", "bottom")):
            w, h = s.rect(p, f)[2:]; m = "r" if p == "body" or p[:3] == "leg" else "s"; g = scales(n) if (p == "body" and f != "top") else fold(n + k, "r") if m == "r" else rock(3 + 7 * n + k, "s")
            for j in range(h):
                for i in range(w):
                    q = g(i, j, w, h)
                    if p == "body" and f in ("front", "back") and j >= 10: q = "b", 1 + (i % 3 == 1) + (j == 10)
                    if p[:3] == "leg" and f not in ("top", "bottom"): q = rock(20 + n + k)(i, j, w, h) if j > 5 else q
                    s.px(p, f, i, j, q)
    # overlay: the red cloth across the chest, bronze cuffs, sandal straps
    for y in range(12):
        for i in range(2):
            x = 1 + y // 4 - i
            if 0 <= x < 8: s.px("body", "front", x, y, ("c", 3 - i), True); s.px("body", "back", 7 - x, y, ("c", 2 - i), True)
    for p in ("arm_r", "arm_l"):
        for f in ("right", "front", "left", "back"):
            for x in range(4): s.px(p, f, x, 8, ("b", 2 + (x == 1)), True)
    for p in ("leg_r", "leg_l"):
        for f in ("right", "front", "left", "back"):
            for x in range(4): s.px(p, f, x, 7, ("b", 2 + (x == 1)), True); s.px(p, f, x, 10, ("b", 1 + (x == 2)), True)
    s.save(os.path.join(OUT, "titan_of_ash.png"))

def parts():
    a = Pieces("parts"); H = "armorHead"
    # ---- the statue's face: dark sockets with the light deep inside, a brow ledge, a straight nose, a heavy jaw
    a.add(H, (-4, 27, -4.2), (8, 2, 1), {"front": lambda i, j, w, h: ("d", 0) if j == 0 or i in (0, 7) else None if i in (3, 4) else ("e", 4 if i in (2, 5) else 2)})
    a.add(H, (-4.5, 28.4, -5.2), (9, 1, 2), rock(11, "s", 3)); a.bar(H, (0, 28.8, -4.3), (0, 26.6, -5.0), 2, 1, rock(3, "s", 3)); a.add(H, (-2, 23.7, -4.7), (4, 1, 1), rock(8, "s", 3), .1)
    # ---- crown of broken rock: a stone hoop, ten slabs of uneven height, the tallest in front and at their right
    a.add(H, (-5, 30, -5), (10, 2, 10), {**{f: lambda i, j, w, h: ("b", 2 + (i % 4 == 1) - (i % 7 == 6)) if j == 1 else rock(5, "d", 3)(i, j, w, h) for f in ("front", "back", "left", "right")}, "*": rock(6, "d")}, .1)
    for k, (p, q, w, d) in enumerate((((-.6, 30.6, -4.6), (-1.0, 38.2, -5.4), 4, 2), ((-4.0, 30.6, -4.0), (-5.6, 35.4, -4.8), 3, 3), ((2.6, 30.6, -4.6), (3.0, 34.6, -5.2), 3, 2), ((4.8, 30.6, -3.4), (6.0, 36.6, -4.0), 2, 3), ((-4.8, 30.6, .6), (-7.2, 37.4, .8), 2, 5),
                                      ((4.9, 30.6, 1.2), (6.6, 34.4, 1.6), 2, 5), ((-3.0, 30.6, 4.7), (-3.8, 35.2, 5.8), 4, 2), ((1.8, 30.6, 4.7), (2.4, 36.4, 6.2), 5, 2))):
        a.bar(H, q, p, w, d, rock(30 + 3 * k, "s", 3 - (k % 4 == 3), lit=k in (0, 4)))
    # ---- hair: chiselled curls at the temples, three heavy locks on the neck
    for sx in (-1, 1): a.bar(H, (sx * 4.7, 30, -2.8), (sx * 5.5, 24.4 + (sx > 0), -3.7), 2, 2, smoke(3 + sx, 1), inf=.1); a.bar(H, (sx * 4.8, 30, .8), (sx * 5.9, 22.8, 1.4), 2, 4, smoke(6 + sx), inf=.1)
    a.group("hair", H, lambda: [a.bar(H, p, q, w, 2, smoke(12 + 2 * k), (0, 0, 1)) for k, (p, q, w) in enumerate((((-3, 30.4, 4.6), (-4.4, 20.6, 5.8), 4), ((3, 30.4, 4.6), (4.2, 21.4, 5.8), 4), ((0, 30.4, 5.0), (0, 18.8, 6.8), 4)))], "sway=(1.5, 0, 1), T=120, out=1")
    # ---- the ash that never stops rising out of the crown: ever smaller puffs that drift back over their left shoulder
    P = ([((.5, 34.5, 1), (8, 5, 8), 8), ((-4.4, 37.2, 2.6), (5, 4, 6), 26), ((4.8, 37.6, 1.6), (6, 5, 6), -14), ((0, 38.8, 4.2), (6, 5, 6), 38), ((.4, 37.6, -1.8), (5, 4, 4), -22)],
         [((2, 42, 4.6), (8, 6, 7), 16), ((-3.8, 41.6, 6.2), (6, 5, 6), 34), ((7.8, 42.2, 5.0), (6, 5, 6), -14), ((4.6, 45.6, 6.4), (7, 5, 6), -30), ((-1.4, 45.4, 7.8), (5, 4, 5), 12), ((10.0, 45.8, 8.2), (4, 4, 5), 24)],
         [((6.4, 48.8, 9.0), (6, 5, 6), 12), ((11.4, 49.2, 11.0), (5, 4, 5), -20), ((2.0, 49.0, 10.2), (4, 4, 4), 34), ((9.4, 52.0, 12.6), (5, 4, 4), 26), ((13.2, 53.0, 14.4), (3, 3, 3), -10)])
    for k, (cs, how) in enumerate(zip(P, ("sway=(1.5, 0, 1.5), T=110, pivot=(0, 32, 0)", "sway=(2.5, 0, 2.5), T=110, late=14, pivot=(1.5, 39, 3), parent={p}", "sway=(4, 0, 4), T=110, late=28, pivot=(5.5, 45, 7), parent={p}"))):
        a.group("smoke", H, lambda: [a.add(H, [c[i] - z[i] / 2 for i in range(3)], z, smoke(21 + 5 * k + 3 * n, (1, 1, 0, 1, 0, 1)[n] if k else 1, True), 0, ((-14, 6, -22, 10)[n % 4], t, (-8, 12, -3, -16, 7)[n % 5])) for n, (c, z, t) in enumerate(cs)], how)
    a.save(kit=True); return a

UP = 60                                                                                                                  # degrees their right arm is lifted at rest; the open hand is built for it
def armour():
    a = Pieces("armour"); B, RA, LA, RL, LL = "armorBody", "armorRightArm", "armorLeftArm", "armorRightLeg", "armorLeftLeg"
    # ---- chest: scale coat, two breast plates and a belly plate one over the other, a collar of rock, two sun wheel brooches
    a.add(B, (-4.5, 12, -2.5), (9, 12, 5), scales(2, "d"), .15); a.add(B, (-3.5, 13.6, -3.5), (7, 5, 1), plate(41, "s", (2, 1, 0, 0, 0, 1, 2), 2), 0, (4, 0, 0))
    a.add(B, (-5.4, 17.4, -4.1), (5, 6, 1), plate(43, "s", (0, 1, 0, 1, 2), 3), 0, (3, 6, -5)); a.add(B, (.4, 17.4, -4.1), (5, 6, 1), plate(45, "s", (2, 1, 0, 0, 1), 3), 0, (3, -6, 5))
    a.add(B, (-5, 22.4, -3.5), (10, 2, 7), {"*": rock(47, "s", 2), **{f: plate(47 + k, "s", (0,), 2) for k, f in enumerate(("front", "back", "left", "right"))}}, .1)
    a.add(B, (-8.2, 18.8, -5.4), (5, 5, 1), WHEEL, .1, (0, 14, 0)); a.add(B, (3.2, 18.8, -5.4), (5, 5, 1), WHEEL, -.1, (0, -14, 0))
    a.bar(B, (4.8, 20, -3.9), (-4.6, 12.4, -3.8), 2, 1, fold(3, "r", 0, 3))                                                         # belt strap, across to their right hip
    a.group("sash", B, lambda: [a.bar(B, p, q, w, 1, art, (-.2, 0, -1)) for p, q, w, art in (((-5.7, 19.6, -4.7), (-6.0, 13.0, -5.2), 3, fold(5, "c")), ((-6.0, 13.6, -5.0), (-7.4, 7.4, -5.8), 4, fold(8, "c")), ((-7.3, 8.0, -5.5), (-9.6, 2.6, -5.6), 4, ragged(9, 5)))], "sway=(-4, 0, -3), T=74, out=1, pivot=(-5.7, 19.6, -4.7), walk=(1, (-.5, 0, 0), 60)")
    a.add(B, (-5, 11, -3), (10, 2, 6), lambda i, j, w, h: ("b", 4 if i % 3 == 1 and j == 0 else 2 - (j == h - 1)), .1); a.add(B, (-2, 10.4, -4.1), (4, 3, 1), rows(["bBBb", "BeEB", "bBBb"], flat("b", 1)), .1)
    a.group("tongue", B, lambda: a.add(B, (-1.5, 2.6, -4.0), (3, 9, 1), strip(1), 0, (-5, 0, 0), (0, 11, -3.4)), "sway=(-3, 0, 0), T=66, out=1, pivot=(0, 11, -3.4), walk=(3, (-1.1, 0, 0), 70)")
    # ---- the robe: three stone folds on the back, each with a lower length that breaks up into ash
    for k, (x, y, z, T) in enumerate(((-3.6, 1.6, 8.4, 92), (3.6, 3.0, 8.0, 104), (0, .6, 9.6, 84))):
        up = (x * .85, 23.6, 3.2 + .5 * (k == 2)); mid = (x * 1.25, 11.8, 5.6 + .7 * (k == 2)); low = (x * 1.6, y, z)
        a.group("robe", B, lambda: a.bar(B, up, mid, 5, 1, fold(14 + 2 * k, "r", 0, 2 + (k == 2)), (0, 0, 1)), f"sway=(3, 0, 0), T={T}, out=1, walk=(4, (8, 0, 0), 1)")
        a.group("robe", B, lambda: a.bar(B, mid, low, 6, 1, fold(23 + 4 * k, "r", 7, 2 + (k == 2)), (0, 0, 1)), f"sway=(3, 0, {2 if k == 1 else -2}), T={T}, late=10, out=1, parent={{p}}")
    # ---- their right arm: three plates down the shoulder, bound wrist, and the great open hand held up to the enemy
    a.add(RA, (-10.4, 19.6, -3.5), (7, 5, 7), {"*": plate(51, "s", (0, 1, 0, 0, 2, 1, 0), 3), "top": rock(52, "s", 2)}, .1, (0, 0, 12), (-6, 22, 0)); a.add(RA, (-10.0, 16.8, -3.2), (6, 4, 6), {"*": plate(54, "s", (1, 0, 0, 1, 0, 2), 2), "top": rock(55, "d", 1), "bottom": None}, 0, (0, 0, 7), (-6, 18, 0))
    a.add(RA, (-8.6, 13.4, -2.6), (5, 5, 5), fold(7, "r", 0, 2), .1); a.add(RA, (-9, 11.6, -3), (6, 2, 6), lambda i, j, w, h: ("b", 3 - (i % 3 == 2) - (j == h - 1)), 0)
    c, s = math.cos(math.radians(UP)), math.sin(math.radians(UP)); at = lambda x, u, f: (-6 + x, 11.4 + u * c - f * s, -(u * s + f * c) + .4); face = (0, -s, -c)                           # u = up along the lifted hand, f = towards the enemy
    palm = lambda i, j, w, h: ("e", 1 + (j == 3)) if (i, j) in ((2, 0), (2, 1), (3, 2), (3, 3), (4, 4), (4, 5), (5, 2), (6, 1)) else ("s", 3 - (j == h - 1) - ((i + j) % 7 == 5) - (i in (0, 7)))
    a.bar(RA, at(0, 5.4, 1.0), at(0, -1.6, .4), 8, 3, {"front": palm, "*": rock(62, "s", 2)}, face)
    for k, (x, n, lean, f) in enumerate(((-3.2, 4.6, -1.5, 1.2), (-1.1, 6.0, -.5, .7), (1.1, 6.2, .5, .7), (3.2, 5.2, 1.4, 1.1))): a.bar(RA, at(x + lean, 5.2 + n, f + .9), at(x, 5.2, 1), 2, 2, rock(64 + k, "s", 2 + k % 2), face)
    a.bar(RA, at(6.4, 3.4, 2.6), at(3.4, .4, 1.4), 2, 3, rock(70, "s", 2), face); a.bar(RA, at(7.0, 6.2, 3.2), at(6.3, 2.9, 2.6), 2, 2, rock(71, "s", 3), face)
    # ---- their left arm: two plates, a fall of the robe, bronze cuff; the fist is the skin's own and holds the keep
    a.add(LA, (3.6, 19.8, -3.4), (6, 5, 7), {"*": plate(73, "s", (1, 0, 2, 0, 0, 1), 3), "top": rock(74, "s", 2)}, .1, (0, 0, -12), (6, 22, 0)); a.add(LA, (3.5, 15.4, -2.6), (5, 6, 5), {"*": fold(9, "r", 3, 2), "bottom": None}, .15, (0, 0, -4), (6, 20, 0)); a.add(LA, (3.7, 14.2, -2.3), (5, 2, 5), lambda i, j, w, h: ("b", 3 - (i % 3 == 2) - (j == h - 1)), -.1)
    # ---- legs like the columns of a temple: war skirt, broken thigh plates, greaves and square stone feet
    for G, x, n in ((RL, -1, 0), (LL, 1, 1)):
        k = 80 + 9 * n; o = lambda lo, w: lo if x > 0 else -lo - w
        for q in (0, 1): a.add(G, (o(1.6 + 2.3 * q, 2), 3.8 + .8 * q, -3.6 - .3 * q), (2, 8, 1), strip(k + q), 0, (-6 - q, 0, x * (3 + 3 * q)), (x * 2.5, 12, -3))
        a.add(G, (o(4.0, 1), 5.4, -3.1), (1, 7, 6), plate(k + 2, "s", (0, 1, 2, 0, 1, 0), 3), .1, (0, 0, x * 13), (x * 4.4, 12, 0)); a.add(G, (o(3.7, 1), 3.0, -2.6), (1, 6, 5), plate(k + 3, "s", (1, 0, 0, 2, 0), 2), 0, (0, 0, x * 8), (x * 4.2, 8.5, 0))
        a.add(G, (o(-.3, 5), 1, -2.6), (5, 6, 5), {"*": lambda i, j, w, h, g=rock(k + 5): ("b", 2 + (i == 1)) if j == 1 else g(i, j, w, h)}, .05); a.add(G, (o(-.6, 5), 0, -4.4), (5, 2, 7), rock(k + 6, "s", 2), .05)
    a.save(); return a

def groups(P):
    """the ready line for GROUPS in tools/followers/bake_looks.py"""
    name = {"armorHead": "H", "armorBody": "AB"}; out = []
    for a in P:
        for n, bone, i, j, how in a.moves: out.append(f'g("{n}", (*{name[bone]}, {i}, {j}), {how.format(p=len(out) - 1)})'); assert (a.file == "parts") == (bone == "armorHead")
    return '    "titan_of_ash": [' + ", ".join(out) + "],\n"
IDLE = 'Idle stance: planted like a column, feet a little apart, breath of 1 degree in 6 seconds; the open right hand stays lifted (rest pose arm_r 60 forward, 30 out) and only the smoke is never still; swing for the L table: (.15, .2), the keep barely moves.\n'

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True); skin(); P = parts(), armour(); n = [p.n for p in P]; solid, lit = (sum(v > 25 for p in P for v in getattr(p, k).getchannel("A").tobytes()) for k in ("img", "glow"))
    open(os.path.join(HERE, "groups.txt"), "w").write(groups(P) + IDLE); print("cubes", n, sum(n), f"glow {lit} of {solid} texels = {lit / solid:.1%}"); assert sum(n) <= 85 and lit / solid < .05
