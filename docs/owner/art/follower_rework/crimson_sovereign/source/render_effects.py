"""Sheets of the effects, drawn with the shared tool, plus the quad check from 16 sides at every tick. Run: python3 -B render_effects.py [name ...]
Added to the tool: an effect may say where the follower stands (body(t)), which of his own pieces are away (HIDE), one closer frame (CLOSE), and the tool's ground grid is drawn without its fog, which swallows it in pictures this wide."""
import json, math, os, sys, tempfile
import numpy as np
HERE = os.path.dirname(os.path.abspath(__file__)); FX = os.path.join(HERE, "..", "effects"); sys.dont_write_bytecode = True; sys.path[:0] = [os.path.join(HERE, "..", "..", "_tool"), FX]; import preview as P
f = P.Follower(os.path.join(HERE, "after.json")); home = f.parts
def without(names):
    """his parts without some groups of moving_groups.json, read from a temporary copy of the geo"""
    spec = json.load(open(os.path.join(HERE, "after.json"))); M = os.path.join(HERE, "..", "model"); G = json.load(open(os.path.join(M, "moving_groups.json"))); geo = json.load(open(os.path.join(M, "crimson_sovereign_armour.geo.json"))); gone = {(G[n]["bone"], i) for n in names for i in range(G[n]["cubes"][0], G[n]["cubes"][1] + 1)}
    for b in geo["minecraft:geometry"][0]["bones"]: b["cubes"] = [c for i, c in enumerate(b.get("cubes", [])) if (b["name"], i) not in gone]
    with tempfile.TemporaryDirectory() as d:
        full = lambda o: {k: os.path.abspath(os.path.join(HERE, v)) if isinstance(v, str) and v.startswith("../") else full(v) if isinstance(v, dict) else [full(x) if isinstance(x, dict) else x for x in v] if isinstance(v, list) else v for k, v in o.items()}
        spec = full(spec); json.dump(geo, open(os.path.join(d, "g.json"), "w")); spec["pieces"][1]["geo"] = os.path.join(d, "g.json"); json.dump(spec, open(os.path.join(d, "s.json"), "w")); return P.Follower(os.path.join(d, "s.json")).parts
def ground(v, scene):
    gy, gx = np.mgrid[0:v.h, 0:v.w] + .5; ray = v.f + ((gx - v.w / 2) / v.k)[..., None] * v.right - ((gy - v.h / 2) / v.k)[..., None] * v.up; g = np.isfinite(v.z); hit = v.eye + ray * np.where(g, v.z, 0)[..., None]; tile = (np.floor(hit[..., 0]) + np.floor(hit[..., 2])) % 2
    far = np.clip((v.z - 40) / 160, 0, 1)[..., None]; v.rgb = np.where(g[..., None], P.V(scene["ground"]) * (.88 + .20 * tile[..., None]) * (1 - far) + P.V(scene["sky"][1]) * far, v.rgb)
for n in sys.argv[1:] or ("court_of_blades", "gravewalk", "falling_decree", "sword_rain"):
    e = P.load(os.path.join(FX, n + ".py")); far = e.SIZE * 1.4
    peak, at = max((P.build(e, t, P.V(e.CENTER) + far * P.unit((math.sin(k * math.tau / 8), h, math.cos(k * math.tau / 8)))).count(), t) for t in range(e.DURATION + 1) for k in range(8) for h in (.15, .8))
    print(n, "peak", peak, "at tick", at, "last tick", P.build(e, e.DURATION, P.V(0, 3, far)).count()); tiles = []; hide = getattr(e, "HIDE", None); bare = without(hide[2]) if hide else home
    for name, scene in (("dusk", P.DUSK), ("daylight", P.DAY)):
        for t, size, c, close in [(t, e.SIZE, e.CENTER, "") for t in e.MOMENTS] + [(*e.CLOSE, ", closer")]:
            v = P.View(620, 480, e.YAW, getattr(e, "PITCH", 12), size, c, scene); ground(v, scene); off = e.body(t) if hasattr(e, "body") else P.V(getattr(e, "STAND", (0, 0, 0))); pose = {**f.pose, **e.pose(t)}
            moved = []
            for limb, pts, uv, tex, mode in (bare if hide and hide[0] <= t < hide[1] else home):                # turn the limb first, then move the whole man
                r = list(pose.get(limb, (0, 0, 0)))
                if any(r):
                    if limb.endswith("_l"): r[1], r[2] = -r[1], -r[2]
                    pv = P.V(P.PIVOT[limb]) * (1, 1, -1) / 16; pts = (pts - pv) @ P.turn(r).T + pv
                moved.append((limb, pts + off, uv, tex, mode))
            f.parts = moved; f.draw(v, {k: (0, 0, 0) for k in P.PIVOT}); P.build(e, t, v.eye).draw(v); tiles.append((f"tick {t} of {e.DURATION}, {name}{close}", v.image()))
    f.parts = home; P.sheet(tiles, 4, e.__doc__.strip().split("\n")[0], f"Peak {peak} quads of {e.LIMIT} (our limit), checked at every tick from 16 sides.").save(os.path.join(HERE, "..", f"effect_{n}.png")); assert peak <= e.LIMIT, (n, peak); assert P.build(e, e.DURATION, P.V(0, 3, far)).count() == 0, n + ' leaves something behind'
