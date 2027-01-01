"""The Dawn Lotus, version 2 (PREVIEW). Made with the Relics chat's weapon maker in Blender's Python module; geometry and pixels scripted, not hand-modelled in the window.
    <python with bpy> -B make_lotus_v2.py       -> ../weapon/dawn_lotus.{txt,png,_glow.png,blend}      1 unit = 1/40 block, y up out of the palms
The same white lotus with the small rising sun, but lit from inside: petals that go from gold over ivory to rose and carry one bright vein, a round glowing sun, eight small dawn signs that circle over it."""
from kit_out import *
w = Weapon(33)
def bent(a, turn, r0, y0, tilt, curl):
    """what was drawn since a stood flat along y: it is laid along a line that starts at r0, y0, rises by `tilt` and bends `curl` degrees a unit more, and turned about the upright axis"""
    c, s = math.cos(math.radians(turn)), math.sin(math.radians(turn))
    for k in range(a, len(w.q)):
        P = []
        for p in w.q[k][3]:
            n = 12; r, y = r0, y0
            for i in range(n): t = math.radians(tilt + curl * p[1] * (i + .5) / n); r += math.cos(t) * p[1] / n; y += math.sin(t) * p[1] / n
            t = math.radians(tilt + curl * p[1]); d = p[2] + .035 * p[0] ** 2                      # and it is hollow across
            r -= math.sin(t) * d; y += math.cos(t) * d; P.append(np.array((r * c - p[0] * s, y, r * s + p[0] * c)))
        w.q[k] = (*w.q[k][:3], P, w.q[k][4])
def silk(warm, tip):
    def lore(a, g, R):
        h, n = a.shape[:2]
        for i in range(n):
            u = (i + .5) / n; c = mix(rgb("FFC860"), rgb("FFF2DC"), u / warm) if u < warm else mix(rgb("FFF6EE"), rgb("FFB8C4"), (u - tip) / (1 - tip)) if u > tip else rgb("FFF6EE")
            for j in range(h):
                e = min(j, h - 1 - j); mid_ = abs(j - (h - 1) / 2) < .8; v = mix(c, rgb("F59AAA"), .55) if e == 0 else mix(c, rgb("FFD68A"), .6) if mid_ and u < .72 else c
                if (i * 5 + j * 3) % 9 == 0: v = mix(v, rgb("F2C4C0"), .3)
                a[j, i, :3] = v; g[j, i] = [*v, round(68 + 48 * max(0, 1 - u / .55) + (50 if mid_ and u < .72 else 0) + (25 if e == 0 else 0))]
    return lore
def petal(turn, r0, y0, tilt, L, k, curl, warm=.3, tip=.62):
    a = len(w.q); w.blade([(0, 0), (0, L / 2), (0, L)], pts((0, k * .45), (.3, k * .92), (.55, k), (.8, k * .62), (1, .04)), edge="", th=.45, seg=4, pal=pal("F2BCBC", "FFF0E8", "FFF8F0", "FFFFFF"), hamon=0, glow="FFD8C0", lore=silk(warm, tip), part="petal"); bent(a, turn, r0, y0, tilt, curl)
for i in range(8): petal(45 * i + 22.5, 3.0, 1.4, 2, 14.5, 4.0, 2.6)
for i in range(8): petal(45 * i, 3.0, 2.4, 26, 12, 3.6, 2.7)
for i in range(6): petal(60 * i + 15, 3.6, 3.0, 56, 7.6, 2.8, 2.2, .5, .7)
G = "D9A93F"; w.prism("cup", -1.6, 1.4, 4, 4, 1.1, w.metal(3, 5, *M(G)), w.metal(4, 5, *M(G)), w1=8.6, d1=8.6); w.prism("cup", 1.4, 3.2, 8.6, 8.6, 2.4, w.metal(2, 9, *M(G)), w.metal(9, 9, "FFE9A0", "FFFFFF", "FFC860"), w1=7.4, d1=7.4)
# the sun: a round ball, white-hot below where it leaves the water, gold above
with turning(w, axis=(0, 1, 0), speed=.6, at=(0, 6, 0)):
    a = len(w.q); w.orb(8.6, 5.2, "FFB43C", "FFF0B8", "FF7A30")
    w.q[a:] = [q for q in w.q[a:] if not q[0].endswith("_glow")]
    SIGNS = (["..W..", "W.W.W", ".WWW.", ".....", "WWWWW"], ["W.W.W", ".WWW.", "..W..", "..W..", "..W.."], [".WWW.", "W...W", "W.W.W", ".....", "..W.."], ["..W..", ".W.W.", "W...W", ".....", ".WWW."])
    for i in range(8):                                                       # eight small signs that circle over the petals, light only
        im = sprite(SIGNS[i % 4], {"W": "FFD070"}); at = w.alloc(im, glow_of(im, lambda q: q[..., 3] > 0, "FFC050", 235)); t = math.radians(45 * i); o, u = np.array((math.cos(t), 0, math.sin(t))), np.array((-math.sin(t), 0, math.cos(t))); m = o * 12.4 + np.array((0, 13.2 + .8 * (i % 2), 0))
        for z in (1, -1): w.quad("sign", [m + u * 1.5 * k * z + np.array((0, 1.5 * j, 0)) + o * .05 * z for k, j in ((-1, 1), (1, 1), (1, -1), (-1, -1))], w.rect(at, 5, 5), o * z, 0)
def dawn(dx, dy): r = math.hypot(dx, dy); return ("FFE0A0" if r < .45 else "FF9A60"), 190 * max(0, 1 - r) ** 1.7
def beam(dx, dy): return "FFE6B0", 85 * max(0, 1 - abs(dx) * (1.3 + 1.2 * (dy + 1))) * max(0, 1 - (dy + 1) / 2) ** 1.2 * min(1, (dy + 1) * 6)
for turn in (0, 90):
    for f, y, s in ((dawn, 8.6, 11.5), (beam, 14.5, 7.5)):
        a = len(w.q); soft(w, 0, y, s, f); c = turn == 90
        for k in range(a, len(w.q)): q = w.q[k]; w.q[k] = (*q[:3], [np.array((0, p[1], p[0])) for p in q[3]] if c else q[3], q[4])
im = ico("spark", "FFC060"); im = glow_of(im, lambda q: q[..., 3] > 0, "FFE0A0", 220); at = w.alloc(np.zeros_like(im), im)
for x, y, z, k in ((-9, 15, 4, .26), (9, 17, -3, .32), (4, 18, 7, .22), (-5, 18, -6, .24)):
    for ax, o in (((1, 0, 0), (0, 0, 1)), ((0, 0, 1), (1, 0, 0))): w.quad("motes", [np.array((x, y + 2.5 * k * j, z)) + np.array(ax) * 2.5 * k * i for i, j in ((-1, 1), (1, 1), (1, -1), (-1, -1))], w.rect(at, 5, 5), o, 2)
save(w, "dawn_lotus", os.path.join(HERE, "..", "weapon"), 0, "FFD890 0.08 0.5 1.0", "0.50000 0.50000 0.000 0.025000 -1.200")
