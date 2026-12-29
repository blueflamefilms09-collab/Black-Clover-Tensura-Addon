"""The little Djinn of the Lesser Summon on the preview stage: the mod's own geo, skins and clips (tinydjinn_*). Read by film.py after act_kit.py, in its own names."""
import json
TINY_K = .45 * 16 / 33                                                           # TinyDjinnMath: 33 pixels of model stand 0.45 blocks high
_geo = json.load(open(os.path.join(s.ASSETS, "geo", "entity", f"tinydjinn_{did}.geo.json")))["minecraft:geometry"][0]
_clip = json.load(open(os.path.join(s.ASSETS, "animations", "entity", "tinydjinn_anim.animation.json")))["animations"]
_tex = os.path.join(s.ASSETS, "textures", "entity", f"tinydjinn_{did}")
_mats = (s.material("tb", bpy.data.images.load(_tex + ".png")), s.material("tg", bpy.data.images.load(_tex + "_glow.png"), additive=True, strength=.9))
euler = lambda r: s.R("Z", r[2]) @ s.R("Y", r[1]) @ s.R("X", r[0])


def _cube(c):
    """A Bedrock cube in model space (y turned down), with its box or per-face texture."""
    (x, y, z), (w, h, d), g = c["origin"], c["size"], c.get("inflate", 0)
    X, Y, Z = (x - g, x + w + g), (-(y + h) - g, -y + g), (z - g, z + d + g); uv = c["uv"]
    if isinstance(uv, dict): box = {k: (*v["uv"], *v["uv_size"]) for k, v in uv.items()}
    else: u, v = uv; box = {"north": (u + d, v + d, w, h), "south": (u + 2 * d + w, v + d, w, h), "east": (u, v + d, d, h), "west": (u + d + w, v + d, d, h), "up": (u + d, v, w, d), "down": (u + d + w, v, w, d)}
    corners = {"north": ((0,0,0), (1,0,0), (1,1,0), (0,1,0)), "south": ((1,0,1), (0,0,1), (0,1,1), (1,1,1)), "east": ((0,0,1), (0,0,0), (0,1,0), (0,1,1)), "west": ((1,0,0), (1,0,1), (1,1,1), (1,1,0)), "up": ((0,0,1), (1,0,1), (1,0,0), (0,0,0)), "down": ((0,1,0), (1,1,0), (1,1,1), (0,1,1))}
    m = s.T(0, 0, 0)
    if "rotation" in c: px, py, pz = c["pivot"]; m = s.T(px, -py, pz) @ euler(c["rotation"]) @ s.T(-px, py, -pz)
    out = []
    for k, (u, v, du, dv) in box.items():
        if c.get("mirror"): u, du = u + du, -du
        out.append([(*(m @ Vector((X[a], Y[b], Z[e]))), (u + du * i) / 64, (v + dv * j) / 64) for (a, b, e), (i, j) in zip(corners[k], ((0, 0), (1, 0), (1, 1), (0, 1)))])
    return out


BONES = _geo["bones"]
TINY = {b["name"]: [s.quad_object("tiny_" + b["name"], [q for c in b["cubes"] for q in _cube(c)], m) for m in _mats] for b in BONES if b.get("cubes") and b["name"] not in ("dark", "lids")}


def sample(clip, bone, kind, at, rest):
    ks = _clip[clip]["bones"].get(bone, {}).get(kind)
    if not ks: return rest
    if not isinstance(ks, dict): return ks
    ks = sorted((float(k), v["post"] if isinstance(v, dict) else v) for k, v in ks.items())
    for (a, p), (b, q) in zip(ks, ks[1:]):
        if a <= at <= b: return [i + (j - i) * (at - a) / (b - a) for i, j in zip(p, q)]
    return ks[0][1] if at < ks[0][0] else ks[-1][1]


def tiny(t, f):
    """Bursts out beside his right shoulder, looks about, points once, then spins down into his hand, where the weapon grows."""
    clip, at = ("poof", (t - TINY_IN) / 20) if t < TINY_IN + 10 else ("cast", (t - TINY_CAST) / 20) if TINY_CAST <= t < TINY_CAST + 12 else ("exit", (t - HALF + 9) / 20) if t >= HALF - 9 else ("idle", (t / 20) % 6)
    on, go = TINY_IN <= t < HALF + 3, smooth((t - HALF + 9) / 9)
    home = Vector((-11.5, -7 + .7 * math.sin(t * .14), 1)).lerp(hand(t), go)
    world = {None: s.Matrix.Translation(home) @ s.S(TINY_K)}
    for b in BONES:                                                              # a parent always stands before its children
        n, (px, py, pz) = b["name"], b.get("pivot", (0, 0, 0)); r, p, k = sample(clip, n, "rotation", at, (0, 0, 0)), sample(clip, n, "position", at, (0, 0, 0)), sample(clip, n, "scale", at, (1, 1, 1))
        world[n] = world[b.get("parent")] @ s.T(px + p[0], -py - p[1], pz + p[2]) @ euler(r) @ s.Matrix.Diagonal((*(max(q, 1e-3) for q in k), 1)) @ s.T(-px, py, -pz)
        for i, o in enumerate(TINY.get(n, ())): s.put(o, world[n], f, 1 if on else 0, 1 if on else 0, additive=i == 1)


def summon(a, b):
    """The call of the little Djinn, and the weapon growing out of it in the hand; a and b are the act's own glowing colours."""
    at = Vector((-11.5, -8, 1))
    sparks(18, (a, b), TINY_IN, TINY_IN + 2, lambda _: at, lambda: (rnd.uniform(-.7, .7), rnd.uniform(-.7, .7), rnd.uniform(-.7, .7)), 11, .01, (.12, .3))
    sparks(12, (a, b), TINY_CAST + 4, TINY_CAST + 8, lambda _: at + Vector((-1, 0, -3)), lambda: (rnd.uniform(-.2, .2), rnd.uniform(-.2, .2), rnd.uniform(-2.2, -1.2)), 10, 0, (.12, .32))
    for i in range(34):                                                          # a double spiral runs along the shaft from the fist to both ends
        def fn(t, i=i):
            q = (t - HALF - i * .22) / 11
            if not 0 < q < 1: return NONE
            th = q * 9 + i * math.pi; r = 3.2 * (1 - q) + .7
            return weapon(t) @ s.T(math.cos(th) * r, (30 if i % 3 else -9) * q, math.sin(th) * r) @ s.R("Y", t * 20), 1 - q * .6, 1
        z = rnd.uniform(.25, .55); FX.append((boxes("forge", [(-z, -z * 2, -z, z, z * 2, z)], (a, b)[i % 2]), fn))
    for i in range(3):                                                           # rings slide up the arm: the Half Equip follows them
        FX.append((solid(ring(14, 3.6, .22, .3, .1), (a, b)[i % 2]), lambda t, i=i: (pose("armR", t) @ s.T(-1, 11 - 13 * smooth((t - HALF - 20 - i * 3) / 12), 0) @ s.R("Y", t * 14), 1, window(t, HALF + 20 + i * 3, HALF + 30 + i * 3, 2, 3))))
