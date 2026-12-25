"""All sheets of the Cinder Sage, drawn with the shared tool. Offline renders, not pictures from the game. Run: python3 -B render.py look | details | clear | <effect name> ...
Two things the shared tool does not do: the staff is moved 1 pixel outward to the middle of the arm (where the game's hand is), and Burning Pages gets four training dummies (picture only, not part of the effect)."""
import json, math, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "_tool")); import preview as P
import numpy as np
from PIL import Image
OUT = lambda n: os.path.join(HERE, "..", n); V = P.V

def follower(n):
    f = P.Follower(os.path.join(HERE, n + ".json")); s = json.load(open(os.path.join(HERE, n + ".json"))); f.staff = []
    if s.get("weapons"): k = sum(1 for l in open(os.path.join(HERE, s["weapons"][0]["mesh"])) if l.startswith("q ")); f.parts, st = f.parts[:-k], f.parts[-k:]; y = math.radians(s["weapons"][0].get("outward", 0)); H = V(-5, 13.2, .32) / 16; R = V([[math.cos(y), 0, -math.sin(y)], [0, 1, 0], [math.sin(y), 0, math.cos(y)]]); lay = [l[2] for l in open(os.path.join(HERE, s["weapons"][0]["mesh"])) if l.startswith("q ")]; f.sparks = {i for i, l in enumerate(lay) if l == "4"}; f.staff = [(a, (p - H) @ R.T + H + V(-1 / 16, 0, 0), *r) for a, p, *r in st]
    f.body = f.parts; f.parts = f.body + f.staff; return f

def look():
    ims = []
    for n in ("before", "after"):
        f = follower(n); tiles = []
        for label, yaw, pitch, z in (("front", 0, 4, 0), ("three-quarter, his left", -38, 12, .15), ("three-quarter, staff side", 38, 12, .3), ("right side", 90, 4, .45), ("back", 180, 4, 0)): v = P.View(400, 560, yaw, pitch, 2.75, (0, 1.16, z)); f.draw(v); tiles.append((label, v.image()))
        im = P.sheet(tiles, 5, f.name, f"{f.cubes} cubes on top of the skin" + (f", staff {f.weapon_quads} quads, held level in the fist as the game holds a staff." if f.staff else ".")); im.save(OUT(f"look_{n}.png")); ims.append(im)
    o = Image.new("RGB", (ims[0].width, sum(i.height for i in ims))); [o.paste(im, (0, i * ims[0].height)) for i, im in enumerate(ims)]; o.save(OUT("look_before_after.png"))

def details():
    f = follower("after"); tiles = []
    def shot(label, yaw, pitch, across, center, pose=None, only=None, staff=True):
        v = P.View(470, 470, yaw, pitch, across, center); f.parts = ([q for q in f.body if not only or q[0] in only]) + (f.staff if staff else []); f.draw(v, pose); tiles.append((label, v.image()))
    W = {"arm_r": [45, 6, 0], "arm_l": [-45, 3, 0], "leg_r": [-45, 0, 0], "leg_l": [45, 0, 0]}; X = {"arm_r": [-45, 6, 0], "arm_l": [45, 3, 0], "leg_r": [45, 0, 0], "leg_l": [-45, 0, 0]}
    shot("head", 0, 3, 1.15, (0, 1.6, 0), staff=False); shot("head, his left", -45, 8, 1.35, (0, 1.6, 0), staff=False); shot("head, behind", 155, 12, 1.5, (0, 1.5, 0), staff=False); shot("the hand on the staff", 62, 14, 1.0, (-.4, .85, .1))
    shot("walk, staff arm forward", 40, 10, 3.0, (0, 1.25, .3), W); shot("the same from his left", -40, 10, 3.0, (0, 1.25, .3), W); shot("walk, staff arm back", 40, 10, 3.0, (0, 1.05, .2), X); shot("the same from behind", 140, 12, 3.0, (0, 1.05, .2), X)
    shot("casting: left hand up", -35, 8, 2.7, (0, 1.2, .1), {"arm_l": [85, 15, 0]}); shot("casting: staff raised", 30, 6, 3.4, (0, 1.6, .2), {"arm_r": [85, 24, 0], "arm_l": [30, 20, 0]}); shot("the crook", 65, 8, 1.5, (-.4, .8, 1.25)); shot("the last book, his left", -75, 8, 1.5, (.1, .7, 0))
    f.parts = f.body + f.staff; P.sheet(tiles, 4, "Cinder Sage AFTER (proposal): close views, the grip, and the 45 degree walk check", "Skin and pieces script-made, staff made in Blender.").save(OUT("look_after_details.png"))

def clear(f=None, swings=range(-45, 46, 9), out=6, say=True):
    """Self-check: does the staff go through any cube of him, standing and at every 9 degrees of the walk? Arm cubes are left out: the fist is meant to hold it. The loose sparks are left out too."""
    f = f or follower("after"); q = [p for p in f.body[72:] if p[4] == "solid"]; assert len(q) == 6 * f.cubes; hits = []
    for a in swings:
        pose = {"arm_r": [18 if a == 0 else a, out, 0], "leg_r": [-a, 0, 0], "leg_l": [a, 0, 0]}
        def at(name, pts): r = pose.get(name, (0, 0, 0)); r = (r[0], -r[1], r[2]) if name.endswith("_l") else r; pv = V(P.PIVOT[name]) * (1, 1, -1) / 16; return (pts - pv) @ P.turn(r).T + pv
        S = np.concatenate([[p[0] * (1 - u) * (1 - v) + p[1] * u * (1 - v) + p[2] * u * v + p[3] * (1 - u) * v for u in (0, .33, .67, 1) for v in (0, .33, .67, 1)] for p in (at(s[0], s[1]) for i, s in enumerate(f.staff) if i not in f.sparks)])
        for i in range(f.cubes):
            six = q[6 * i:6 * i + 6]
            if six[0][0].startswith("arm"): continue
            C = np.concatenate([at(k[0], k[1]) for k in six]); m = C.mean(0); ok = np.ones(len(S), bool)
            for k in six: c = at(k[0], k[1]); n = P.unit(np.cross(c[1] - c[0], c[3] - c[0])); d = (c[0] - m) @ n; ok &= (S - m) @ n * np.sign(d) < abs(d) - .003
            if ok.any(): hits.append((a, i, six[0][0], int(ok.sum())))
    if say: print("staff through cubes (swing, cube, limb, points):", hits or "none")
    return hits

BOX = lambda c, h: [[V(c) + V(h) * q for q in f] for f in ([(x, a, b) for a, b in ((-1, -1), (1, -1), (1, 1), (-1, 1))] for x in (-1, 1))] + [[V(c) + V(h) * q for q in f] for f in ([(a, y, b) for a, b in ((-1, -1), (1, -1), (1, 1), (-1, 1))] for y in (-1, 1))] + [[V(c) + V(h) * q for q in f] for f in ([(a, b, z) for a, b in ((-1, -1), (1, -1), (1, 1), (-1, 1))] for z in (-1, 1))]
def dummy(v, at):
    for c, h, col in (((0, .75, 0), (.07, .75, .07), (112, 84, 58)), ((0, 1.15, 0), (.25, .35, .14), (150, 118, 80)), ((0, 1.3, 0), (.5, .07, .07), (112, 84, 58)), ((0, 1.72, 0), (.2, .2, .2), (176, 146, 104))):
        for q in BOX(V(at) + V(c), h): n = P.unit(np.cross(q[1] - q[0], q[3] - q[0])); n = n if n @ (v.eye - q[0]) > 0 else -n; v.quad(V(q), None, None, colors=np.tile(V(*[k * (.5 + .5 * max(0, n @ P.SUN)) * v.light for k in col], 255), (4, 1)))

STEP = int(os.environ.get("STEP", 1))                          # STEP=4: a rough quad count while designing
LIMIT = {"pyre_of_the_last_library": 300, "smoulder_ward": 300, "burning_pages": 160}
def effect(name):
    e = P.load(OUT(f"effects/{name}.py")); f = follower("after"); far = e.SIZE * 1.2; tiles = []
    peak = max((P.build(e, t, V(e.CENTER) + far * P.unit((math.sin(a * .3927), h, math.cos(a * .3927)))).count(), t) for t in range(0, e.DURATION + 1, STEP) for h in (.25, 1.1) for a in range(0, 16, STEP)); print(name, "peak", peak, "limit", LIMIT[name])
    for scene, S in (("dusk", P.DUSK), ("daylight", P.DAY)):
        for t in e.MOMENTS:
            yaw, pitch, size, c = getattr(e, "VIEWS", {}).get(t, (e.YAW, 13, e.SIZE, e.CENTER)); v = P.View(560, 450, yaw, pitch, size, c, S); f.draw(v, e.pose(t)); [dummy(v, (x, 0, z)) for x, y, z in getattr(e, "FOES", ()) if t > 12]; P.build(e, t, v.eye).draw(v); tiles.append((f"tick {t} of {e.DURATION}, {scene}", v.image()))
    P.sheet(tiles, 3, e.__doc__.split("\n")[0], f"Peak {peak[0]} quads at tick {peak[1]} (budget {LIMIT[name]})." + (" The wooden dummies stand for foes and are not part of the effect; at tick 9 they are left out because they stand before the camera." if hasattr(e, "FOES") else "")).save(OUT(f"effect_{name}.png")); assert peak[0] <= LIMIT[name], peak

if __name__ == "__main__":
    for a in sys.argv[1:] or ["look", "details", "clear", *LIMIT]: {"look": look, "details": details, "clear": clear}.get(a, lambda a=a: effect(a))()
