"""Do pieces that move against each other cut through each other? Boxes against boxes (separating axis test) over the whole walking swing and the tail sway. Fails when a listed pair overlaps by more than 0.3 of a pixel."""
import itertools, json, os, sys
sys.dont_write_bytecode = True; H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(H, *[".."] * 6, "npc_skin_guide", "tools"))
import numpy as np; from skin_render import rot
def turn(p, a, axis, pv):                                      # a > 0: a hanging limb goes forward (-z) / the tail goes to his left
    c, s = np.cos(np.radians(a)), np.sin(np.radians(a)); R = np.array([[1, 0, 0], [0, c, -s], [0, s, c]]) if axis == "x" else np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]]); return p @ R.T + np.array(pv, float) - np.array(pv, float) @ R.T
def boxes(f):
    out = {}
    for b in json.load(open(os.path.join(H, "..", "model", f)))["minecraft:geometry"][0]["bones"]:
        for c in b.get("cubes", []):
            o, s = np.array(c["origin"], float), np.array(c["size"], float); p = np.array([o + s * k for k in itertools.product((0, 1), repeat=3)]); p += (p > o + s / 2) * 2 * c["inflate"] - c["inflate"]
            if c.get("rotation"): pv = np.array(c["pivot"], float); p = (p - pv) @ rot(c["rotation"]).T + pv
            out.setdefault(b["name"], []).append(p)
    return out
def depth(a, b):
    """how deep two boxes sit in each other; <= 0 = apart"""
    A, B = ([p[4] - p[0], p[2] - p[0], p[1] - p[0]] for p in (a, b)); best = 99
    for n in A + B + [np.cross(u, v) for u in A for v in B]:
        l = np.linalg.norm(n)
        if l > 1e-6: x, y = a @ n / l, b @ n / l; best = min(best, min(x.max() - y.min(), y.max() - x.min()))
    return best
box = lambda o, s: np.array([np.array(o, float) + np.array(s) * k for k in itertools.product((0, 1), repeat=3)])
bad = 0
for v in ("", "_wolf"):
    P, A = boxes(f"winterfang{v}_parts.geo.json"), boxes("winterfang_armour.geo.json"); head, tail = P["x_head"], P["x_body"]; n = 28
    braid, tie = head[n:n + 4], [head[n - 1], head[n - 7 + 3]]; assert abs(braid[3][:, 1].min() - 15.5) < .5 and abs(tie[0][:, 1].min() - 15.7) < .6, "piece order changed"
    arm, leg = {"R": (-5, 22, 0), "L": (5, 22, 0)}, {"Right": (-2, 12, 0), "Left": (2, 12, 0)}; worst = {}
    def test(name, xs, ys): d = max(depth(a, b) for a in xs for b in ys); worst[name] = max(worst.get(name, -99), d)
    for a in range(-45, 46, 5):
        r = [turn(p, a, "x", arm["R"]) for p in A["armorRightArm"] + [box((-8, 12, -2), (4, 12, 4))]]; test("braid and right arm", braid, r)
        q = {s: [turn(p, k * a, "x", leg[s]) for p in A[f"armor{s}Leg"] + A[f"armor{s}Boot"] + [box((-4 if k > 0 else 0, 0, -2), (4, 12, 4))]] for s, k in (("Right", 1), ("Left", -1))}
        test("cloth halves and the other leg", q["Right"][:1], q["Left"]) ; test("cloth halves and the other leg", q["Left"][:1], q["Right"]); test("cloth and its own shin and boot", q["Right"][:1], q["Right"][2:5]); test("cloth and its own shin and boot", q["Left"][:1], q["Left"][2:5])
    for a in range(-26, 27, 4): test("pink tie and tail", tie, [turn(p, a, "y", (0, 12, 3.5)) for p in tail])
    for k, d in worst.items(): print(f"winterfang{v}: {k}: {'apart by at least ' + format(-d, '.1f') if d <= 0 else 'overlap ' + format(d, '.2f')} px"); bad += d > .3
sys.exit("pieces cut through each other" if bad else 0)
