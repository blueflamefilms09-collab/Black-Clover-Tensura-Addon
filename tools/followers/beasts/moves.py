"""Teaches the moves of a follower to its animal body: reads each baked move, and writes a copy with turns for the groups only the animal has (legs, neck, trunk). The two-legged look does not know those names, so one file serves both.
  python3 -B tools/followers/beasts/moves.py <out assets folder>"""
import glob, math, os, sys
import numpy as np
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(HERE + "/../../.."); from fxio import fx, save
FX = ROOT + "/src/main/resources/assets/anime_multiverse/follower_fx/"; CARDS = {"primordial_dragon": "primordial_*", "fenrir": "gleipnir_*"}; OWN = {"primordial_dragon": {}, "fenrir": {}}
step = lambda x, a, b: (lambda t: t * t * (3 - 2 * t))(np.clip((x - a) / (b - a), 0, 1))
def soft(v, n=2): k = np.ones(2 * n + 1) / (2 * n + 1); return np.convolve(np.pad(v, n, "edge"), k, "valid")
LEGS = {"primordial_dragon": (((21, 2), (12.6, -1.4), (3.6, 2)), ((21, -18), (11.4, -13.6), (6.6, -21)), (21, -17)), "fenrir": (((20.5, 2.6), (11.6, 1.2), (3.4, 2)), ((21, -17), (11.6, -14), (7.4, -20.4)), (21, -15))}          # (y, z) of shoulder, elbow, ankle; hip, knee, hock; and where the trunk bends: the pivots in dragon.py and wolf.py
def stay(card, hind, drop, tilt=0.):
    """the turns (degrees) of upper leg, lower leg and paw that keep the paw where it stands while the body is `drop` pixels lower and the front of the trunk is tilted"""
    s, k, a = (np.array(p, float) for p in LEGS[card][hind]); e = np.array(LEGS[card][2], float); drop, tilt = np.broadcast_arrays(np.asarray(drop, float), np.radians(tilt)); an = lambda v: np.arctan2(v[..., 1], v[..., 0]); turn = lambda v, x: np.stack([v[..., 0] * np.cos(x) - v[..., 1] * np.sin(x), v[..., 0] * np.sin(x) + v[..., 1] * np.cos(x)], -1)
    want = turn(np.stack([a[0] + drop, np.full(drop.shape, a[1])], -1) - e, -tilt) + e - s; l1, l2 = np.linalg.norm(k - s), np.linalg.norm(a - k); D = np.clip(np.linalg.norm(want, axis=-1), abs(l1 - l2) + .01, l1 + l2 - .01); bend = lambda D: np.arccos(np.clip((l1 ** 2 + D ** 2 - l2 ** 2) / (2 * l1 * D), -1, 1)); side = np.sign((an(k - s) - an(a - s) + np.pi) % (2 * np.pi) - np.pi)
    t1 = an(want) + side * bend(D); t2 = an(want - l1 * np.stack([np.cos(t1), np.sin(t1)], -1)); w = lambda x: np.degrees((x + np.pi) % (2 * np.pi) - np.pi); u, low = w(t1 - an(k - s)), w(t2 - an(a - k)); return u, low - u, -low - np.degrees(tilt)
def teach(card, name, d):
    N = d["ticks"] + 1; deg = lambda v: np.array(v, float).reshape(N, 3) / 1000 * 57.29578; L = {i: deg(v) for i, v in d["limb"].items()}; zero = np.zeros((N, 3)); arm = [np.maximum(0, -(L.get(i, zero)[:, 0] - L.get(i, zero)[0, 0])) for i in (0, 1)]; body = L.get(5, zero); T = {}
    def add(g, x=0, y=0, z=0): T[g] = T.get(g, np.zeros((N, 3))) + np.stack([np.broadcast_to(np.asarray(q, float), (N,)) for q in (x, y, z)], 1)
    ends = step(np.arange(N), 0, 4) * (1 - step(np.arange(N), N - 6, N - 1)); both = step(np.minimum(*arm), 45, 125); one = step(np.maximum(*arm), 60, 130); up = soft(both * (24 if card == "fenrir" else 17) + one * 5) * ends; add("rear", -up); add("neck_1", up * .45); add("head", up * .3)
    lift = np.array(d["lift"] or [0] * N, float) / 1000; low = np.maximum(0, -lift) * 16; F, H = stay(card, 0, low), stay(card, 1, low); air = step(lift, .12, .5) * (name != "gleipnir_aurora_howl")          # stands on the crag there
    for i, s in enumerate("rl"):
        r = soft(arm[i]) * ends; add(f"leg_f{s}", -np.minimum(r * .62, 78) + F[0] - 28 * air, y=(6 if s == "r" else -6) * step(r, 30, 90)); add(f"leg_f{s}_low", np.minimum(r * .3, 34) + F[1] + 62 * air); add(f"leg_f{s}_foot", F[2]);
        add(f"leg_b{s}", H[0] + 30 * air); add(f"leg_b{s}_low", H[1] + 10 * air); add(f"leg_b{s}_foot", H[2] + 14 * air)
    add("beast", body[:, 0] * .25 * 0, body[:, 1] * .5)
    if card == "primordial_dragon":
        t6 = deg(d["turns"]["tail_6"]) if "tail_6" in d["turns"] else zero; [add(g, *(t6 * k).T) for g, k in (("tail_7", .8), ("tail_8", .6))]
    elif "jaw" in d["turns"]:
        j = deg(d["turns"]["jaw"])[:, 0]; w = np.nonzero(j > 9)[0]
        if len(w): d["away"].append(("jaw_blade", int(max(0, w[0] - 2)), int(min(N - 1, w[-1] + 2))))
    OWN[card].get(name, lambda *a: None)(add, np.arange(N, dtype=float), T, d)
    for g, v in T.items():
        if np.abs(v).max() > .3: d["turns"][g] = [int(round(x / 57.29578 * 1000)) for x in v.ravel()]
def rest(card, d):
    """the idle: the stretch, the scent and the growl of the two-legged look, told with neck, shoulders, paws and ears"""
    N = d["ticks"] + 1; t = np.arange(N, dtype=float); up = lambda a, b, c, e: step(t, a, b) * (1 - step(t, c, e)); T = {}
    def add(g, x=0, y=0, z=0): T[g] = T.get(g, np.zeros((N, 3))) + np.stack([np.broadcast_to(np.asarray(q, float), (N,)) for q in (x, y, z)], 1)
    def bow(px):          # the shoulders go down by so many pixels, the forepaws stay where they are
        a = np.degrees(np.arcsin(px / 19)); add("rear", a); F = stay(card, 0, 0, a); [add(f"leg_f{s}{n}", v) for s in "rl" for n, v in zip(("", "_low", "_foot"), F)]
    def paw(s, k, high): add(f"leg_f{s}", -high * k); add(f"leg_f{s}_low", high * 1.25 * k)
    if card == "primordial_dragon":
        crouch, wide, growl = up(48, 86, 92, 126), up(96, 140, 172, 226), up(276, 314, 346, 392); bow(3.4 * crouch + 1.3 * growl)
        for i in range(1, 7): add(f"neck_{i}", 3.4 * crouch - (3.2 if i < 4 else -1.5) * wide + (3.6 if i < 4 else -2.6) * growl, -3.2 * growl)
        add("head", -9 * crouch - 9 * wide); paw("r", up(238, 247, 252, 262) + .8 * up(262, 270, 273, 284), 24); [add(f"tail_{i}", 0, 3 * np.sin(2 * np.pi * (t - 9 * i) * 3 / d["ticks"]) - 7 * up(280 + 5 * i, 312 + 5 * i, 330 + 5 * i, 380 + 4 * i)) for i in (7, 8)]
    else:
        sniff, low = up(56, 88, 122, 160), up(186, 216, 250, 290); bow(3.6 * low); add("neck_1", -7 * sniff + 13 * low); add("neck_2", -5 * sniff + 8 * low); add("head", 5 * sniff - 15 * low); flick = lambda a: up(a, a + 3, a + 4, a + 9)
        add("ear_r", -26 * low - 14 * flick(30), 0, -9 * flick(30)); add("ear_l", -26 * low - 14 * flick(150) - 10 * flick(160), 0, 9 * flick(150)); paw("r", up(222, 231, 233, 242) + up(242, 250, 252, 262), 22); w = np.sin(2 * np.pi * t * 6 / d["ticks"]); [add(g, 0, k * w * (1 - low)) for g, k in (("tail_b", 4), ("tail_c", 6), ("tail_d", 7))]
    for g, v in T.items(): v -= np.linspace(0, 1, N)[:, None] * (v[-1] - v[0]); assert np.abs(np.diff(v, axis=0)).max() < 7, (g, np.abs(np.diff(v, axis=0)).max()); d["turns"][g] = [int(round(x / 57.29578 * 1000)) for x in v.ravel()]
if __name__ == "__main__":
    out = os.path.join(sys.argv[1], "follower_fx"); os.makedirs(out, exist_ok=True)
    for card, pat in CARDS.items():
        for f in sorted(glob.glob(FX + pat + ".fx.gz")):
            n = os.path.basename(f)[:-len(".fx.gz")]
            if n.endswith("_idle"): continue
            d = fx(f); teach(card, n, d); assert len(d["turns"]) < 128; save(d, os.path.join(out, n + ".fx.gz"))
        d = fx(FX + card + "_idle.fx.gz"); rest(card, d); save(d, os.path.join(out, card + "_idle.fx.gz"))
        print(card, len(glob.glob(out + "/" + pat)))
