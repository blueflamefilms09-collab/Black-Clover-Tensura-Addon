"""Last Light of Totality, the Eclipse Queen's sceptre, version 2 (PREVIEW). Made with the Relics chat's weapon maker in Blender's Python module; geometry and pixels scripted, not hand-modelled in the window.
    <python with bpy> -B make_sceptre.py        -> ../weapon/last_light_of_totality.{txt,png,_glow.png,blend}
A black sun with a burning rim lies in a gold crescent; six gold signs turn on its face, the five phases of the moon turn round the neck."""
from kit_out import *
CY, R, L = 200, 27, 250                                                      # the sun's middle and radius
GOLD = "D9A93F"; w = Weapon(21)
arc = lambda r, a0, a1, n=17: [(r * math.cos(math.radians(a)), CY + r * math.sin(math.radians(a))) for a in np.linspace(a0, a1, n)]
# ---- shaft: black, slim, one gold line winding up it, a wrapped grip, a clear crystal at the foot
w.pole(10, 150, 5, "221B26", "4C404C", "0E0A10", part="shaft"); coil(w, 20, 80, 3.4, GOLD, 2.5, 1, .8)
w.grip(88, 112, 6.4, ("6A4A2A", "4A3018"), ("120C12", "2A2028", "8A6A30"))
for y, k in ((84, 7.6), (112, 7.6), (144, 7.4), (12, 7), (52, 6.4)): w.band(y, 3.4, k, M(GOLD))
blade(w, 13, -2, 3.4, "BFE9F5", "diamond", glow="BFF0FF", th=3, seg=4, part="foot")
# ---- neck: a gold bud under the crescent
w.band(146, 5, 8, M(GOLD)); w.pole(150, 160, 4, GOLD, "FFE9A0", "8A5F1C", part="neck"); w.gem(155, 9, "FFC040", "FFF6D0")
for s in (1, -1): curve(w, [(s * 1.5, 148), (s * 8, 153), (s * 9, 162)], 2.6, GOLD, "horn", "FFE9A0", 2, 6)
# ---- the crescent: thick below, two clean horns, open above
def etch(a, g, R_):
    h, n = a.shape[:2]
    for c in range(12, n - 12, 9):
        for d in range(3): a[h // 2 - 1 + d % 2, c + d, :3] = rgb("7A4F14"); g[h // 2 - 1 + d % 2, c + d] = [*rgb("FF9A30"), 120]
w.blade(arc(R + 11, -205, 25, 21), lambda u: 6.4 * math.sin(math.pi * min(1, max(0, u))) ** .8, lambda u: 2.4 * math.sin(math.pi * u) ** .8, edge="", th=3.4, seg=18, pal=pal("7A4F14", "D9A93F", "FFE490", "FFF6D0"), hamon=0, lore=etch, part="crescent")
for a in (-205, 25): x, y = arc(R + 11, a, a, 1)[0]; w.gem(y + 1, 4.4, "FFE6A8", "FFFFFF", x=x)
# ---- the burning rim: tongues that all lean one way, long above, short in the crescent
rnd = np.random.default_rng(4); n = 18
for i in range(n):
    a = 360 * i / n + 4; up = max(0, math.sin(math.radians(a))); l = (5 + 17 * up ** .7) * (1 if i % 2 else .55) * (.85 + .3 * rnd.random()); p = lambda r, d: (r * math.cos(math.radians(a + d)), CY + r * math.sin(math.radians(a + d)))
    curve(w, [p(R - 3, -3), p(R + l * .45, 3), p(R + l, 13 + 5 * (i % 2))], 3.4 + 1.8 * up, pal("E8641A", "FF9A2A", "FFD25A", "FFF6D0"), "petal", "FF9A30", 1.4, 3, z=(i % 2) * .5, part="flame")
# ---- the black sun: a lens, darker than anything, with the last thin line of light round it
disc = lambda u: R * math.sqrt(max(0, 1 - (2 * u - 1) ** 2))
def dark(a, g, R_):
    h, n = a.shape[:2]; j, i = np.mgrid[0:h, 0:n]; u = (i + .5) / n; W_ = np.array([2 * disc(k) for k in (np.arange(n) + .5) / n]); d = np.hypot((u * 2 - 1) * R, ((j + .5) / h - .5) * W_[i])
    for lim, c in ((99, "030204"), (24.5, "0A070C"), (18, "110C14"), (10, "0A070C")): a[d < lim, :3] = rgb(c)
w.blade([(-R, CY), (0, CY), (R, CY)], disc, edge="", th=4.2, seg=18, pal=pal("050307", "0B080D", "0B080D", "0B080D"), hamon=0, lore=dark, part="sun")
ring(w, 0, CY, R - .4, pal("FFB040", "FFD880", "FFF0C0", "FFFFFF"), 1.5, "FFF0C0", 2.2, seg=20, part="rim")
# the diamond: the one bead of sun that is left
x, y = arc(R, 52, 52, 1)[0]; w.gem(y, 7, "FFF6D8", "FFFFFF", x=x)
def light(dx, dy):
    r = math.hypot(dx, dy) * 62; b = math.exp(-((r - R) / 7.) ** 2) if r > R else math.exp(-((r - R) / 1.6) ** 2); far = max(0, 1 - r / 60) ** 1.4 if r > R else 0; return "FFB040" if b > .5 else "FF7A20", 105 * b + 60 * far
soft(w, 0, CY, 62, light, 2.6)
def flare(dx, dy): return "FFF0C8", 235 * max(0, 1 - abs(dx) * 14 / (1.15 - abs(dx))) * (abs(dx) < 1) * (abs(dy) < .07) + 235 * (abs(dy) < 1) * (abs(dx) < .07) * max(0, 1 - abs(dy)) + 120 * max(0, 1 - math.hypot(dx, dy) * 2.4)
soft(w, x, y, 13, flare, 5.4)
# ---- six gold signs on the dark face, turning slowly; each its own shape
SIGNS = (["..W..", ".W.W.", "W...W", ".W.W.", "..W.."], ["WW...", "W.W..", "W..WW", "W.W..", "WW..."], ["..W..", "..W..", "WWWWW", ".W.W.", "W...W"], [".WWW.", "W....", "W.WW.", "W....", ".WWW."], ["W...W", ".W.W.", "..W..", "..W..", "WWWWW"], ["..W..", ".WWW.", "W.W.W", "..W..", "..W.."])
with turning(w, axis=(0, 0, 1), speed=.7, at=(0, CY, 0)):
    for i, s in enumerate(SIGNS):
        im = sprite(s, {"W": "FFD070"}); at = w.alloc(im, glow_of(im, lambda q: q[..., 3] > 0, "FFB040", 235)); a = math.radians(60 * i); u, o = np.array((-math.sin(a), math.cos(a), 0)), np.array((math.cos(a), math.sin(a), 0)); m = np.array((0, CY, 0)) + o * 16.5
        for z in (1, -1): w.quad("sign", [m - u * 4 * k * z + o * 4 * j + np.array((0, 0, 4.4 * z)) for k, j in ((-1, 1), (1, 1), (1, -1), (-1, -1))], w.rect(at, 5, 5), (0, 0, z), 0)
# ---- the five phases round the neck
def phase(k):
    im = np.zeros((9, 9, 4)); g = im.copy()
    for j in range(9):
        for i in range(9):
            x_, y_ = i - 4, 4 - j
            if x_ * x_ + y_ * y_ > 18: continue
            half = math.sqrt(18.5 - y_ * y_); lit = x_ >= half * k if k < 9 else False; im[j, i] = [*rgb(("FFFFFF" if (i * 3 + j * 5) % 7 else "D8D0E4") if lit else "4A3C5C"), 255]
            if lit: g[j, i] = [*rgb("CFC4FF"), 110]
    return im, g
with turning(w, axis=(.18, 1, 0), speed=1.6, at=(0, 137, 0)):
    for i, k in enumerate((.5, 0., -2, 9)):
        im, g = phase(k); a = 2 * math.pi * i / 4; o, u = np.array((math.cos(a), 0, math.sin(a))), np.array((-math.sin(a), 0, math.cos(a))); w.plate("phase", im, 1.2, lambda v, o=o, u=u: np.array((0, 137, 0)) + o * (14 + v[2]) + u * v[0] + np.array((0, v[1], 0)), g, px=1.4)
# ---- a few sparks that rise from the rim: light only
im = ico("spark", "FF9A30"); im = glow_of(im, lambda q: q[..., 3] > 0, "FFC060", 230); at = w.alloc(np.zeros_like(im), im)
for x, y, k in ((-31, 238, .9), (22, 248, 1.1), (3, 254, .7), (38, 228, .7)):
    for ax, o in (((1, 0, 0), (0, 0, 1)), ((0, 0, 1), (1, 0, 0))): w.quad("motes", [np.array((x, y + 2.5 * k * j, 0)) + np.array(ax) * 2.5 * k * i for i, j in ((-1, 1), (1, 1), (1, -1), (-1, -1))], w.rect(at, 5, 5), o, 2)
save(w, "last_light_of_totality", os.path.join(HERE, "..", "weapon"), 100, "FFFFFF 0.10 0.60 1.0")
