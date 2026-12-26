"""Two checks. 1: do pieces that move against each other cut through each other (boxes against boxes, whole walking swing and tail sway)? 2: seen from 8 sides, does any pixel of the look hang loose in the air?
The box test (turn, boxes, depth) is copied from ../../winterfang/source/clip_check.py."""
import itertools, json, os, sys
sys.dont_write_bytecode = True; H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H)
import numpy as np, sheet as S
rot = S.P.sr.rot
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

def clip():
    P, A = boxes("fenrir_parts.geo.json"), boxes("fenrir_armour.geo.json"); head, tail = P["x_head"], P["x_body"]; L, R, B = A["armorLeftArm"], A["armorRightArm"], A["armorBody"]
    tall = [p for p in L if p[:, 1].max() < 21.5 and p[:, 2].min() > 2]; assert len(tall) == 6, "the shoulder chain has a ring and five links"        # the shoulder chain
    plate = {s: [max(a, key=lambda p: p[:, 1].max())] for s, a in (("left", L), ("right", R))}; worst = {}
    def test(name, xs, ys): d = max(depth(a, b) for a in xs for b in ys); worst[name] = max(worst.get(name, -99), d)
    links = [p for p in L if p[:, 0].max() > 9.2 and p[:, 1].max() < 15 and p[:, 2].max() < 2.5]; test("shoulder chain and wrist links (both hang on the left arm)", tall, links)
    for a in range(-45, 46, 5):
        l, r = [turn(p, a, "x", (5, 22, 0)) for p in L], [turn(p, -a, "x", (-5, 22, 0)) for p in R]; c = [turn(p, a, "x", (5, 22, 0)) for p in tall]; legs = [turn(p, k * a, "x", (x, 12, 0)) for k, x, n in ((1, -2, "Right"), (-1, 2, "Left")) for p in A[f"armor{n}Leg"] + P[f"armor{n}Leg"]]
        test("shoulder plates and mane", [turn(p, a, "x", (5, 22, 0)) for p in plate["left"]] + [turn(p, -a, "x", (-5, 22, 0)) for p in plate["right"]], head); test("shoulder chain and body, tail, mane", c, B + tail + head); test("shoulder chain and legs", c, legs); test("wrists, claws and tail", [turn(p, a, "x", (5, 22, 0)) for p in links] + l[-3:] + r[-3:], tail)
    for a in range(-26, 27, 4): test("tail sway and legs' irons", [turn(p, a, "y", (0, 12, 3.5)) for p in tail[2:]], A["armorRightLeg"] + A["armorLeftLeg"])
    for y in (-26, -13, 13, 26):
        for a in (-45, -30, -15, 0): test("shoulder chain and swaying tail at once", [turn(p, a, "x", (5, 22, 0)) for p in tall], [turn(p, y, "y", (0, 12, 3.5)) for p in tail])
    for k, d in worst.items(): print(f"{k}: {'apart by at least ' + format(-d, '.1f') if d <= 0 else 'overlap ' + format(d, '.2f')} px")
    return [k for k, d in worst.items() if d > (.8 if "mane" in k and "plates" in k else .3)]          # fur may lie on the plates

def loose():
    """the outline without the weapon (its shards float on purpose) must be one piece from every side"""
    f = S.Fenrir(os.path.join(H, "after.json")); f.shine = []; f.parts = [p for p in f.parts if p[3].shape[0] in (64, 128)]; bad = []
    for yaw in range(0, 360, 45):
        v = S.P.View(300, 330, yaw, 8, 3.2, (0, 1.05, -.15)); f.draw(v); m = np.isfinite(v.z); seen = np.zeros_like(m); parts = []
        for y, x in zip(*np.nonzero(m)):
            if seen[y, x]: continue
            stack, n = [(y, x)], 0; seen[y, x] = True
            while stack:
                j, i = stack.pop(); n += 1
                for q in ((j + a, i + b) for a in (-1, 0, 1) for b in (-1, 0, 1)):
                    if 0 <= q[0] < m.shape[0] and 0 <= q[1] < m.shape[1] and m[q] and not seen[q]: seen[q] = True; stack.append(q)
            parts.append(n)
        parts = [n for n in parts if n > 5]          # a blade of fur is 1 px thin: seen edge-on it breaks into dots
        if len(parts) > 1: bad.append((yaw, sorted(parts)))
    print("loose pixels from 8 sides:", bad or "none"); return bad

if __name__ == "__main__":
    a, b = clip(), loose(); sys.exit(f"cut: {a} loose: {b}" if a or b else 0)
