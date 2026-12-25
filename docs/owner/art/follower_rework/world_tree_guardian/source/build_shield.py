"""The World-Tree Guardian's shield, a slice of the World-Tree. PREVIEW ONLY.   <python with bpy> build_shield.py   -> ../model/year_ring_shield (.blend, .txt mesh, .png, _glow.png)
Geometry: scripted in Blender's Python module (bpy) with the weapon lane's kit (../../weapons/gear_lower_ranks/source/kit.py). Pixels: painted by that kit from the rules below. One texel = one body pixel.
The rings are real: thirteen low terraces that climb to the heart. One crystal river cuts through all of them and runs off the lower edge."""
import math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "weapons", "gear_lower_ranks", "source"))
import bpy, numpy as np
from kit import Kit, Mat, noise
OUT, U, BAR, GRIP, FACE = os.path.join(HERE, "..", "model"), .43, 15.2, -1., 25                      # U: body pixels per mesh unit; the fist sits at (0, GRIP, -BAR)
RX, RY, N = 20., 28.5, 16
W = np.random.default_rng(4).uniform(-.05, .05, N)
BARK = "2c1b16 4a2f20 6b4a2d 8a673f ab8855"
def edge(a, k=1.):                                                                                  # the outline: a tall slice, a little uneven, shoulders wider than the foot
    i = (a / math.tau * N) % N; w = W[int(i)] * (1 - i % 1) + W[(int(i) + 1) % N] * (i % 1); s = math.sin(a); return ((RX + 1.6 * s) * k * (1 + w) * math.cos(a), RY * k * (1 + w * .6) * s)
def depth(x, y): a = math.atan2(y / RY, x / RX); ex, ey = edge(a); return np.hypot(x, y) / np.hypot(ex, ey)          # 0 at the heart, 1 at the bark
# the year rings, outside in: (outer edge as a share of the slice, colour, glow, height)
RINGS = [(.90, "c08a44", 0), (.83, "ffd977", .40), (.775, "7a4a1e", 0), (.70, "d6a04e", 0), (.60, "a8702e", 0), (.555, "ffd977", .40), (.50, "7a4a1e", 0), (.44, "e0ae5a", 0), (.34, "ffe08c", .45), (.29, "8a5624", 0), (.23, "e8bc68", 0), (.13, "ffd977", .30), (.06, "fff2c0", .45)]
STEPS = [(k, 1.0 + .32 * i) for i, (k, _, _) in enumerate(RINGS)]
RIVER = [(4.5, 29.5), (6.4, 23.5), (4.2, 17.5), (6.2, 11), (3.2, 5), (4.8, -1.5), (1.6, -8), (3.4, -14.5), (.8, -21), (2.2, -27.5), (1.6, -31)]
level = lambda x, y: next((z for k, z in reversed(STEPS) if depth(x, y) < k), .6)

def shield():
    k = Kit("year_ring_shield")
    pts = [edge(math.tau * i / N) for i in range(N)]
    def year(col, glow, i):                                                                           # one ring: flat, with a few long grains a shade darker
        c = [int(col[j:j + 2], 16) for j in (0, 2, 4)]; dark = "%02x%02x%02x" % tuple(int(v * .86) for v in c)
        return Mat(" ".join([col] * 5), "calm", 0, .5, decal=lambda P, n: [((np.floor((np.arctan2(P[:, 1], P[:, 0]) + i) * 2.2) % 3 == 0) & (n[2] > .6), dark, 0), (np.full(len(P), n[2] > .6 and glow > 0), col, glow)])
    def back(P, n):
        d = np.array([depth(x, y) for x, y in P[:, :2]]); yield (n[2] < -.6) & (np.floor(d * 13).astype(int) % 2 == 0), "4a2f20", 0
    k.prism(pts, -.6, 1.2, Mat(BARK, "calm", 0, .5, decal=back), "slice")
    for i, ((s, col, glow), (_, z)) in enumerate(zip(RINGS, STEPS)): k.prism([(x * s, y * s) for x, y in pts], z / 2, z / 2, year(col, glow, i), f"ring{i}")
    split = lambda a, r0, r1, w: k.prism([(math.cos(a) * RX * r0, math.sin(a) * RY * r0), (math.cos(a) * RX * r1 - math.sin(a) * w, math.sin(a) * RY * r1 + math.cos(a) * w), (math.cos(a) * RX * r1 + math.sin(a) * w, math.sin(a) * RY * r1 - math.cos(a) * w)], 2.7, 2.1, Mat("2c1b16 4a2f20", "calm", 0, .4), "split")
    split(2.75, .36, .90, .9); split(4.0, .50, .90, .7)                                          # old wood dries and splits towards the bark
    # bark all round: hewn pieces that follow the edge, thicker at the top
    bark, pale, moss = Mat(BARK, "wood", .20, .52), Mat("6d4828 93693a b98f53 d6b176", "wood", .2, .5), Mat("33451c 4c6622 6e8b2a 95ad3c bfcb5e", "calm", 0, .56)
    r = np.random.default_rng(12); M = 15
    for i in range(M):
        a, b = math.tau * i / M + .1, math.tau * (i + 1) / M + .1; p, q = np.array(edge(a, .97)), np.array(edge(b, .97)); m, d = (p + q) / 2, q - p
        k.box((*m, .6), (4.6 + r.uniform(-.6, 1.0) + 1.0 * (m[1] > 12), np.hypot(*d) + 1.4, 6.0 + r.uniform(-.8, 1.4)), bark, f"bark{i}", (0, 0, math.degrees(math.atan2(d[1], d[0])) - 90 + r.uniform(-4, 4)), .6, .3, i)
    # two living roots: one climbs the left edge, one ties the top right to the river's mouth
    way = lambda a0, a1, n, f: [(*edge(math.radians(a0 + (a1 - a0) * i / n), .93 + .07 * math.sin(i * 1.5 + f)), 4.4 + 1.2 * math.cos(i * 1.5 + f)) for i in range(n + 1)]
    k.tube(way(262, 118, 11, 0), lambda t: 2.3 - 1.3 * t, pale, "root left", 5); k.tube(way(-62, 58, 9, 1), lambda t: 2.0 - 1.0 * t, pale, "root right", 5)
    k.tube([(-19.5, 4, 4.2), (-15.5, 8, 4.6), (-13.2, 13, 4.4), (-14.6, 17, 4.0)], lambda t: 1.3 - .7 * t, pale, "twig", 4)
    # the river: a facetted crystal vein that lies in every terrace it crosses
    water = Mat("1c7a8a 33b0b8 6adfdc a6f4ee e6fffb", "calm", 0, .5, glow=("5fd8dc", .30)); foam = Mat("a6f4ee e6fffb", "calm", 0, .6, glow=("a6f4ee", .4))
    k.tube([(x, y, max(level(x, y), 4.4 if abs(y) > 25 else 0) + .3) for x, y in RIVER], lambda t: 1.35 + .35 * math.sin(t * 9), water, "river", 4)
    for i in (2, 5, 8): x, y = RIVER[i]; k.shard((x, y, level(x, y) + 1.4), 1.3, 2.6, foam, f"glint{i}", (20, 0, 24 * (-1) ** i))
    for x, y, h, t in ((9.6, 25.0, 4.0, -24), (7.4, 26.0, 2.8, 8)): k.shard((x, y, 3.6), 1.4, h, water, f"crystal{h}", (14, 0, t))
    # moss cushions, leaves and one sapling on the high left shoulder of the shield
    for i, (a, s) in enumerate(((112, (9, 4.6, 7.4)), (140, (8, 4.2, 7.2)), (72, (6, 3.6, 7.0)), (205, (5.4, 4, 7.0)))): x, y = edge(math.radians(a), 1.0); k.box((x, y, .8), s, moss, f"moss{i}", (0, 0, a - 90), .9, .5, i + 30)
    leaf, gold = Mat("2b5426 437a2d 6a9c36 9cbf47 cfde6c", "calm", 0, .6), Mat("7a4a14 aa7420 d6a236 f0c75c fde697", "calm", 0, .78)
    k.tube([(-9.5, 27.5, .8), (-10.6, 30.0, .8), (-10.0, 32.0, .8)], lambda t: 1.3 - .5 * t, bark, "sapling", 5)
    k.box((-10.0, 33.4, .8), (8.0, 4.8, 7.0), leaf, "crown", (0, 18, 8), .9, .5, 50)
    for i, (x, y, t) in enumerate(((-16.4, 13.4, 50), (-13.6, 18.6, -12), (-18.6, -3.4, 60), (15.8, -12.4, -58), (17.6, 6.4, -40), (-12.0, -20.0, 118))): k.prism([(0, -2.8), (1.9, -.4), (1.3, 1.6), (0, 3.4), (-1.3, 1.6), (-1.9, -.4)], 0, .45, gold if i % 2 else leaf, f"leaf{i}", at=(x, y, 6.0), rot=(-14, 0, t))
    # the back: a grown root is the handle, two root stubs carry it, one green cloth band with gold ends holds the forearm
    c, q = math.cos(math.radians(FACE)), math.sin(math.radians(FACE)); at = lambda u, v, y: (u * c + v * q, GRIP + y, -BAR - u * q + v * c); T = (0, FACE, 0)
    k.box(at(0, 0, 0), (17.6, 2.6, 2.6), pale, "grip", T, .5)
    for u in (-8.4, 8.4): x, y, z = at(u, 0, 0); k.box((x, y, z / 2 - .8), (3.0, 3.4, -z), bark, f"post{u}", (0, 0, 0), .5); k.box((x, y, -2.8), (6.0, 7.6, 2.0), pale, f"foot{u}", (0, 0, 12), .6)
    green = Mat("122c29 1b433a 285a49 39745b", "calm", 0, .55)
    for u in (-7.0, 7.0): k.box(at(u, 3.4, 8.2), (.9, 3.8, 20.6), green, f"band side{u}", T)
    k.box(at(0, -6.9, 8.2), (14.9, 3.8, .9), green, "band", T); k.box(at(0, -7.6, 8.2), (3.0, 3.0, .8), gold, "band leaf clasp", T)
    return k, 0, ("FFE9A8", .05, .55, 1.0)

if __name__ == "__main__":
    k, grip, glow = shield(); sc = U / 16
    for p in k.parts: p["d"] = U
    bpy.ops.wm.read_factory_settings(use_empty=True)
    for p in k.parts: me = bpy.data.meshes.new(p["name"]); p["bm"].to_mesh(me); bpy.context.scene.collection.objects.link(bpy.data.objects.new(p["name"], me))
    bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.abspath(os.path.join(OUT, "year_ring_shield.blend")))
    n = k.build(OUT, (.5, .5, 90, sc), grip, glow)["quads"]; assert n <= 2000, n
