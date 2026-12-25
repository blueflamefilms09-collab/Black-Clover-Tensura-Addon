"""Swaying hair: the approved long hairstyles, unchanged; only the hanging pieces move. For the owner's yes, not in the mod yet. Drawn by script, not in Blockbench.
A strand is a chain of boxes, each hinged on the one above. The movement is a few numbers (walk step, speed, turn, head up or down), which the game already has."""
import math, os, sys
from multiprocessing import Pool
import numpy as np
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
import make_styles as S, make_hair2 as H2, make_hair3 as H3
from make_styles import *
from skin_render import PARTS
S_, C_ = lambda t: math.sin(math.radians(t)), lambda t: math.cos(math.radians(t))
def rx(t): return np.array([[1, 0, 0], [0, C_(t), -S_(t)], [0, S_(t), C_(t)]])
def rz(t): return np.array([[C_(t), -S_(t), 0], [S_(t), C_(t), 0], [0, 0, 1.]])
def turn(q, M, pv): return [(M @ (p - pv) + pv, M @ U, M @ V, M @ N, *r) for p, U, V, N, *r in q]
ALL = {n: (h, e) for n, h, e, *_ in list(S.HAIRS) + H2.GROUP1 + H3.GROUP2}
# name: (hair colour, strands as box numbers from the top down, how the strand hangs: back, side or front of the shoulder)
STYLES = {"Long": ("#2b2a35", [([0], "back"), ([1], "back"), ([2], "back")]), "Ponytail": ("#d8d6de", [([1, 2], "back")]), "High ponytail": ("#a83a4a", [([2, 3, 4], "back")]),
          "Twin tails": ("#d9bb6a", [([1, 2], "side"), ([4, 5], "side")]), "Hime cut": ("#3a4fa8", [([3], "back"), ([4], "back"), ([5], "back")]),
          "Twin braids": ("#c96a9a", [(list(range(0, 8)), "front"), (list(range(8, 16)), "front")]), "Side braid": ("#c9854a", [(list(range(6, 13)), "front")])}

def build(name):
    head, extra = ALL[name]; s = base(("#3f6a8a", "#d8d6c0", "#d9a93c", "#46382c", "#5a4632"), HUMAN, STYLES[name][0], "folgen", ("#1f4f8a", "#5b9ad9")); s.mats["u"] = [tuple(int(c * .78) for c in q) for q in s.mats["h"]]
    paint_head(s, head, "#1f4f8a", "#5b9ad9", "#33303c", "#b4b6c6"); s.img.paste(Image.open(os.path.join(D, "..", "bodies", "human.png")).crop((0, 16, 64, 64)), (0, 16)); a = extra(s)
    q = quads(s, a, os.path.join(T, "_sway_" + fname(name))); n = 12 * len(PARTS); cubes = json.load(open(os.path.join(T, "_sway_" + fname(name) + ".geo.json")))["minecraft:geometry"][0]["bones"]
    cubes = [c for b in cubes for c in b["cubes"]]; assert len(q) == n + 6 * len(cubes)
    return {p: q[12 * i:12 * i + 12] for i, p in enumerate(PARTS)}, [q[n + 6 * i:n + 6 * i + 6] for i in range(len(cubes))]
fname = lambda n: n.lower().replace(" ", "_")

RIDES = {"Hime cut": {4: (6, 7)}}                                               # the bow sits on the middle strand
def halves(b):
    """A long box as an upper and a lower half, so that it bends instead of swinging like a board."""
    up, low = [], []
    for p, U, V, N, tex, (u, v, w, h) in b:
        if abs(N[1]) > .8: (up if N[1] > 0 else low).append((p, U, V, N, tex, (u, v, w, h))); continue
        t = math.ceil(h / 2) / h; up.append((p, U, V * t, N, tex, (u, v, w, h * t))); low.append((p + V * t, U, V * (1 - t), N, tex, (u, v + h * t, w, h * (1 - t))))
    return [up, low]
def chain(hair, name, s):
    out = []
    for i in s:
        b = hair[i]; P = np.array([p + V * t for p, U, V, *_ in b for t in (0, 1)]); part = halves(b) if np.ptp(P[:, 1]) > 7 else [b]
        for j in RIDES.get(name, {}).get(i, ()): part[0] = part[0] + hair[j]
        out += part
    return out

def strand(boxes, how, k, step, go, yaw, up, clock):
    """k: which strand, so that no two move alike. Angles in degrees; the first box gets most, each lower one a little more, a beat later."""
    n = len(boxes); done = []; M, o = np.eye(3), np.zeros(3)
    for i, b in enumerate(boxes):
        late = step - 50 * i / max(1, n - 1) - 25 * k; share = 1 if i == 0 else .55 / (n - 1)
        idle = 1.6 * math.sin(math.radians(clock + 70 * k - 40 * i)); side = (go * 7 * math.sin(math.radians(late)) + yaw * 24 + idle) * share
        lift = (go * (26 + 6 * math.sin(math.radians(2 * late))) + abs(idle)) * share if how == "back" else (go * (18 + 6 * math.sin(math.radians(2 * late))) * share if how == "side" else -go * (5 + 4 * math.sin(math.radians(2 * late))) * share)
        if i == 0 and how != "front": lift += max(0, up)                         # hair hangs down when the head looks up, instead of going into the back
        elif i == 0: lift += min(0, up)
        P = np.array([p + s * U + t * V for p, U, V, *_ in b for s in (0, 1) for t in (0, 1)]); top = P[P[:, 1] > P[:, 1].max() - 1.2].mean(0)
        if how == "back": E = P[P[:, 1] > P[:, 1].max() - 1.2]; top[2] = E[:, 2].min() + .3      # hinged on the inner side, so it lifts away from the back
        R = rz(side) @ rx(-lift); pv = M @ top + o; M2 = R @ M; o = pv - M2 @ top; M = M2
        done += [(M @ p + o, M @ U, M @ V, M @ N, *r) for p, U, V, N, *r in b]
    return done

def figure(model, name, step, go, yaw=0, up=0, clock=0, sway=True):
    parts, hair = model; strands = STYLES[name][1]; out = []; moving = {i for s, _ in strands for i in s} | {j for v in RIDES.get(name, {}).values() for j in v}
    for p, q in parts.items():
        if p.startswith("leg") or p.startswith("arm"):
            a = go * 42 * math.sin(math.radians(step)) * (1 if p in ("leg_r", "arm_l") else -1); q = turn(q, rx(a), np.array([0, 12 if p.startswith("leg") else 22, 0]))
        if p != "head": out += q
    head = list(parts["head"]) + [q for i, b in enumerate(hair) if not (sway and i in moving) for q in b]
    if sway:
        for k, (s, how) in enumerate(strands): head += strand(chain(hair, name, s), how, k, step, go, yaw, up, clock)
    return out + turn(head, rx(up), np.array([0, 24, 0.]))

def shot(job):
    model, name, kw, yaws, scale, size, center = job; q = figure(model, name, **kw); ims = [draw(q, y, 6, scale, size=size, center=center) for y in yaws]
    o = Image.new("RGB", (sum(i.width for i in ims), ims[0].height)); x = 0
    for i in ims: o.paste(i, (x, 0)); x += i.width
    return o
WALK = [dict(step=30 * k, go=min(1, max(0, g))) for k, g in enumerate([0] * 6 + [.25, .55, .85] + [1] * 24 + [.7, .4, .15] + [0] * 6)]
FR = [dict(w, clock=360 / len(WALK) * 2 * k, yaw=(.9 * math.sin(math.pi * (k - 20) / 8) if 20 <= k < 28 else 0)) for k, w in enumerate(WALK)]
if __name__ == "__main__":
    names = list(STYLES); view = lambda n: (35, 90) if "braid" in n else (150, 90); M = {n: build(n) for n in names}
    st = dict(scale=12, size=(32, 40), center=(0, 18, 3)); cases = (("standing", dict(step=0, go=0)), ("running", dict(step=60, go=1)), ("turning", dict(step=200, go=.4, yaw=.9)))
    jobs = [(M[n], n, kw, view(n), *st.values()) for n in names for _, kw in cases]; caps = [f"{n}: {c}" for n in names for c, _ in cases]
    up = [(M[n], n, dict(step=0, go=0, up=40, sway=s), (90,), 14, (30, 38), (0, 17, 1)) for n in ("Long", "Hime cut") for s in (False, True)]
    gif = [(M[n], n, f, view(n), 6, (31, 39), (0, 18, 3)) for f in FR for n in names]
    with Pool() as pool: s, u, g = pool.map_async(shot, jobs, 1), pool.map_async(shot, up, 1), pool.map(shot, gif, 8); s, u = s.get(), u.get()
    grid(list(zip(caps, s)), 3, os.path.join(D, "sheet_hair_sway.png")); grid(list(zip(["Long, looking up: NOW", "WITH SWAY", "Hime cut, looking up: NOW", "WITH SWAY"], u)), 4, os.path.join(D, "sheet_hair_look_up.png"))
    fr = []
    for k in range(len(FR)): p = os.path.join(T, "_g.png"); sys.stdout = open(os.devnull, "w"); grid(list(zip(names, g[k * len(names):(k + 1) * len(names)])), 4, p); sys.stdout = sys.__stdout__; fr.append(Image.open(p).convert("RGB").quantize(200))
    fr[0].save(os.path.join(D, "hair_sway.gif"), save_all=True, append_images=fr[1:], duration=60, loop=0); print(len(fr), "frames", fr[0].size)
