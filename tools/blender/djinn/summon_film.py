"""The custom Djinns called up, each with a move of its own (summon_moves.txt): python summon_film.py -- <weapon dir> <out dir> <keys|film> <id> ...   Offline preview, not the game.

keys: one picture at every key of the move; film: every second tick; atlas: the 30 little pictures of the elements for the game (textures/entity/djinn/summon.png). PART / PARTS share the pictures between processes."""
import colorsys, math, os, random, re, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bpy
from mathutils import Matrix, Vector
import stage as s
from weapon_eyes import cube, read

HERE = os.path.dirname(os.path.abspath(__file__)); clamp = lambda x: max(0., min(1., x)); ease = lambda x: 1 - (1 - clamp(x)) ** 3; smooth = lambda x: clamp(x) ** 2 * (3 - 2 * clamp(x))
FADE_OUT, GAP = 9, 8                                                             # ticks: back to the player's own pose; between the two stages
HALF = ("crest", "pauldron_r", "vambrace_r", "gauntlet_r")


def moves(path=os.path.join(HERE, *[".."] * 3, "src/main/resources/assets/anime_multiverse/djinn/summon_moves.txt")):
    out, cur = {}, None
    for ln in open(path):
        ln = ln.split("#")[0].strip()
        if not ln: continue
        if ":" not in ln: n, spr, frm, a, ha, b, fa = ln.split(); cur = out[n] = dict(sprite=spr, frm=frm, fx={"half": (int(a), ha), "full": (int(b), fa)}, half=[], full=[])
        else: h, *g = ln.split(":"); st, tick = h.split(); v = [float(c) for part in g for c in part.split()]; assert len(v) == 14, ln; cur[st].append((float(tick), v))
    return out


def at(keys, t):
    """(the move's 14 numbers, how strongly they replace the player's own pose) at tick t of its stage."""
    last = keys[-1][0]; w = smooth(t / keys[0][0]) * (1 - smooth((t - last) / FADE_OUT))
    if t <= keys[0][0]: return keys[0][1], w
    for (a, va), (b, vb) in zip(keys, keys[1:]):
        if t <= b: k = smooth((t - a) / (b - a)); return [x + (y - x) * k for x, y in zip(va, vb)], w
    return keys[-1][1], w


def body(v, w):
    """Limb matrices (model pixels) for a right-handed player. The whole body turns round the hips, the legs turn back; it sinks until the lower foot stands."""
    lean, turn, roll, rise, ru, ri, ro, lu, li, lo, lr, ll, spread, look = v; turn = (turn + 180) % 360 - 180 if w < 1 else turn
    lean, turn, roll, rise, spread, lr, ll = (c * w for c in (lean, turn, roll, rise, spread, lr, ll)); mix = lambda a, idle=0.: idle + (a - idle) * w; r = math.radians
    foot = max(12 * math.cos(r(a)) * math.cos(r(spread)) + 2 * abs(math.sin(r(a))) for a in (lr, ll)); root = s.T(0, 12 - foot + 12 - rise, 0) @ s.R("Y", -turn) @ s.R("Z", roll) @ s.R("X", lean) @ s.T(0, -12, 0)
    part = lambda limb, x, y, z: root @ s.T(*s.PIVOT[limb]) @ s.R("Z", z) @ s.R("Y", y) @ s.R("X", x)
    return {"body": root, "head": part("head", -mix(look) - lean, 0, -roll), "armR": part("armR", -mix(ru) - lean, -mix(ri), mix(ro, 3)), "armL": part("armL", -mix(lu) - lean, mix(li), -mix(lo, 3)),
            "legR": part("legR", -lr - lean, 0, spread - roll), "legL": part("legL", -ll - lean, 0, -spread - roll)}


# ---------------------------------------------------------------- the element, one pixel picture each: a dark, b the Djinn's colour, c its light, w white
ART = {"ember": "...c.|..cb.|.cwb.|.bcb.|..a..", "light": "..c..|..c..|ccwcc|..c..|..c..", "ghost": "..c...|.cb..c|.cwb.b|cbwwb.|bwawab|.bwwb.|..bb..", "crown": "c..c..c|cb.b.bc|cbbbbbc|bwbwbwb|aaaaaaa",
       "feather": "....cw|...cwb|..cwb.|.cwbb.|.wbb..|.ab...|a.....", "leaf": "...cc|.cbbc|cbabb|bab..|a....", "eye": "..cc..|.cbbc.|cbwwbc|cbaabc|.cbbc.|..cc..|..b...|..b...", "hoof": ".cbbb.|cb..bb|b....b|b....b|bb..bb|.w..w.",
       "note": "..ccc|..c.c|..b.b|.bb.b|bbbbb|bb.bb", "star": "...c...|...c...|ccbwbcc|.cbwbc.|..bbb..|.cb.bc.|c.....c", "sand": ".c.|cwb|.b.", "scale": ".ccc.|cwbbc|cbbbb|.bab.|..a..", "ingot": "..cccc|.cwwcb|cccccb|bbbbab|bbbba.",
       "snow": "c..w..c|.c.c.c.|..cwc..|wcwwwcw|..cwc..|.c.c.c.|c..w..c", "flame": "...c..|..cc..|.cwc.c|.cwwcb|cbwwcb|bbccbb|.bbbb.", "plume": "....ab|...abb|..aabc|.aabc.|.abb..|.ab...|c.....", "soul": ".cccc.|cwwwwc|caawac|cwwwwc|.cawc.|..cc..|.b..b.",
       "tooth": "cwwc|cwbc|.wb.|.wb.|..b.", "arc": "..ccc|.c...|c..bb|c.b..|c..bb|.c...|..ccc", "gust": ".ccc..|c...c.|....c.|bbbbb.|......|bbb...", "drop": "..c..|..c..|.cwb.|cwbbb|cbbba|.baa.",
       "bolt": "..cw|.cw.|cwwc|..wb|.wb.|wb..|b...", "arrow": "....wcc|.....cc|....b.c|...b...|b.b....|bb.....|.bb....", "mirror": "..c..|.cwc.|cwwbc|cwbbc|cbbwc|.cbc.|..c..", "bubble": ".ccc.|c.w.c|cw..b|c...b|.bbb.",
       "crescent": "..ccc|.cwb.|cwb..|cwb..|cwb..|.cwb.|..ccc", "gate": "cccccc|cbbbbc|cb..wc|cb..wc|cbbbbc|cccccc", "shard": "c.c.c|.cwc.|ccwcc|.bwb.|b.b.b", "icicle": "cwwwc|.cwb.|.cwb.|.cb..|..b..|..b..",
       "claw": "..c..c|.cw.cw|.cb.cb|cb.cb.|b..b.."}


def sprite(art, dark, mid, light):
    rows = ART[art].split("|"); h, w = len(rows), max(map(len, rows)); im = bpy.data.images.new(art, w, h, alpha=True); px = []
    for r in reversed(rows): px += [c for ch in r.ljust(w, ".") for c in ((0, 0, 0, 0) if ch == "." else (*{"a": dark, "b": mid, "c": light, "w": (1, 1, 1)}[ch], 1))]
    im.pixels = px; im.pack(); return im, w, h


def way(kind, i, n, a, rnd, fist):
    """Where mote i of n is at age a (ticks, its own birth already taken off), and its size; None when it is gone. Model pixels."""
    g = i * 2.39996; r = 7 + 9 * ((i * .618) % 1); life = {"gather": 11, "wave": 15, "burst": 15, "spiral": 24, "fan": 24}.get(kind, 18); x = a / life
    if not 0 <= x < 1: return None
    fade = min(1, 5 * x, 3.2 * (1 - x))
    if kind in ("rise", "fall"): y = 24 - 36 * x if kind == "rise" else -20 + 44 * x; return (r * math.cos(g + a * .05) + math.sin(a * .4 + i), y, r * math.sin(g + a * .05)), fade
    if kind == "gather": q = 1 - x * x; p = Vector((math.cos(g) * 24, 4 + 20 * math.sin(i * 1.7), math.sin(g) * 24)); return tuple(fist.lerp(fist + p, q)), min(1, 4 * x) * (.4 + .6 * q)
    if kind == "wave": q = ease(x); return (math.cos(i / n * math.tau) * (5 + 26 * q), 23 - 9 * math.sin(math.pi * x) * (1 if i % 2 else .5), math.sin(i / n * math.tau) * (5 + 26 * q)), min(1, 3 * (1 - x))
    if kind == "burst": q = ease(x); e = math.asin(2 * ((i + .5) / n) - 1); return (math.cos(g) * math.cos(e) * (4 + 26 * q), 6 + math.sin(e) * (4 + 24 * q) + 9 * x * x, math.sin(g) * math.cos(e) * (4 + 26 * q)), min(1, 3 * (1 - x))
    if kind == "spiral": b = i % 2 * math.pi + a * .42 + i * .1; return (math.cos(b) * (13 - 5 * x), 24 - 38 * x, math.sin(b) * (13 - 5 * x)), fade
    if kind == "fan": q = ease(x * 2.4); b = math.radians(-100 + 200 * i / (n - 1)); k = (17, 24)[i % 2] * q; return (math.sin(b) * k, 6 - math.cos(b) * k, 7), min(1, 3 * (1 - x))


SPREAD = {"wave": 0, "burst": 0, "fan": 0, "gather": 9}; COUNT = {"half": 18, "full": 34}
def born(kind, i, n): return i / n * SPREAD.get(kind, 14)


if __name__ == "__main__":
    src, out, mode, *ids = sys.argv[sys.argv.index("--") + 1:]; M = moves(); os.makedirs(out, exist_ok=True)
    java = open(os.path.join(s.ROOT, "src/main/java/com/newuniverse/nusmp/relics/djinn/Djinn.java"), encoding="utf8").read()
    if mode == "atlas":                                                          # one 8x8 cell a Djinn, eight a row, in the order of the table (client DjinnMove)
        from PIL import Image
        im = Image.new("RGBA", (64, 32))
        for n, did in enumerate(M):
            a, b = (int(c, 16) for c in re.search(r"\b%s\(.*?0x(\w{6}), 0x(\w{6})" % did.upper(), java).groups()); rgb = lambda v, k=1.: tuple(min(255, int((v >> s_ & 255) * k)) for s_ in (16, 8, 0))
            lift = 1.7 if did in ("camio", "kimaris", "andromalius") else 1.; rows = ART[M[did]["sprite"]].split("|"); w = max(map(len, rows))
            for y, r in enumerate(rows):
                for x, ch in enumerate(r):
                    if ch != ".": im.putpixel((n % 8 * 8 + (8 - w) // 2 + x, n // 8 * 8 + (8 - len(rows)) // 2 + y), {"a": rgb(a, .4 * lift), "b": rgb(a, lift), "c": rgb(b), "w": (255, 255, 255)}[ch] + (255,))
        im.save(os.path.join(s.ASSETS, "textures", "entity", "djinn", "summon.png"), optimize=True); sys.exit()
    todo = [i for i in ids][int(os.environ.get("PART", 0))::int(os.environ.get("PARTS", 1))]
    for did in todo:
        mv = M[did]; sc = s.reset(400, 440); sc.eevee.taa_render_samples, sc.eevee.use_shadows = 6, False; rnd = random.Random(did)
        a, b = (int(c, 16) for c in re.search(r"\b%s\(.*?0x(\w{6}), 0x(\w{6})" % did.upper(), java).groups()); rgb = lambda n: tuple(((n >> k & 255) / 255) for k in (16, 8, 0))
        mid, light = rgb(a), rgb(b)
        if did in ("camio", "kimaris", "andromalius"): mid = tuple(min(1, c * 1.7) for c in mid)                  # nearly black: they would be lost in the dark
        im, iw, ih = sprite(mv["sprite"], tuple(c * .4 for c in mid), mid, light); mote = s.material("mote", im, strength=1); glow = s.material("glow", im, additive=True, strength=.5)
        tx = os.path.join(s.ASSETS, "textures", "entity", "djinn", did + "_b_armor"); plate, shine = s.material("b", bpy.data.images.load(tx + ".png")), s.material("g", bpy.data.images.load(tx + "_glow.png"), additive=True, strength=.95)
        def boxes(name, bs, mat):
            qs = []
            for x0, y0, z0, x1, y1, z1 in bs:
                P = lambda *i: [((x0, x1)[i[k]], (y0, y1)[i[k + 1]], (z0, z1)[i[k + 2]], 0, 0) for k in range(0, 12, 3)]
                qs += [P(0,0,0, 1,0,0, 1,1,0, 0,1,0), P(1,0,1, 0,0,1, 0,1,1, 1,1,1), P(0,0,1, 0,0,0, 0,1,0, 0,1,1), P(1,0,0, 1,0,1, 1,1,1, 1,1,0), P(0,0,1, 1,0,1, 1,0,0, 0,0,0), P(0,1,0, 1,1,0, 1,1,1, 0,1,1)]
            return s.quad_object(name, qs, mat)
        skin, hair, eye, shirt, legs, floor, line = (s.material(n, rgb=c) for n, c in (("skin", (.38, .2, .12)), ("hair", (.045, .03, .05)), ("eye", (.5, .7, .9)), ("shirt", (.10, .13, .2)), ("legs", (.07, .07, .1)), ("floor", (.05, .055, .07)), ("line", (.075, .08, .1))))
        who = [(l, boxes(l, [q], {"head": skin, "body": shirt, "armR": shirt, "armL": shirt}.get(l, legs))) for l, q in s.LIMBS.items()]
        who += [("head", boxes("hair", [(-4.2, -8.3, -4.2, 4.2, -6, 4.2), (-4.2, -6, .5, 4.2, -.6, 4.2)], hair)), ("head", boxes("eyes", [(-3, -4.4, -4.15, -1, -3.2, -4), (1, -4.4, -4.15, 3, -3.2, -4)], eye)),
                ("armR", boxes("hr", [(-3.02, 7, -2.02, 1.02, 10.05, 2.02)], skin)), ("armL", boxes("hl", [(-1.02, 7, -2.02, 3.02, 10.05, 2.02)], skin))]
        s.put(boxes("floor", [(-400, 24.1, -400, 400, 25, 400)], floor), s.T(0, 0, 0), 0); s.put(boxes("grid", [(16 * k - .2, 24.04, -160, 16 * k + .2, 24.09, 160) for k in range(-8, 9)] + [(-160, 24.04, 16 * k - .2, 160, 24.09, 16 * k + .2) for k in range(-8, 9)], line), s.T(0, 0, 0), 0)
        P = {p: s.load_piece("b_" + did, p, plate, shine) for p in (*s.PLACE, "tail_seg", "tail_tip")}
        tail = [[o.copy() for o in P["tail_seg"]] for _ in range(4)] + [P["tail_tip"]]; [bpy.context.scene.collection.objects.link(o) for t_ in tail[:4] for o in t_]; [bpy.data.objects.remove(o) for o in P.pop("tail_seg")]
        head, _ = read(os.path.join(src, f"djinn_weapon_{did}.txt")); wo = s.load_weapon(did, 1, src); ox, oy, ang, k0, y0 = head["place"]; A = math.radians(ang)
        c0 = Matrix(((math.sin(A) * k0, math.cos(A) * k0, 0, ox - y0 * k0 * math.cos(A)), (-math.cos(A) * k0, math.sin(A) * k0, 0, oy - y0 * k0 * math.sin(A)), (0, 0, k0, .5), (0, 0, 0, 1)))       # weapon_eyes.cube as a matrix
        grip = c0 @ Vector(head["gripxyz"]); item = s.S(16) @ s.R("X", -90) @ s.R("Y", 180) @ s.T(1 / 16, .125, -.625) @ s.T(0, 4 / 16, .5 / 16) @ s.R("Y", -90) @ s.R("Z", 135 if did == "marchosias" else 55) @ s.S(.85)
        hold = item @ (s.T(0, 0, 0) if did == "marchosias" else s.T(-.25, -.25, 0)); inv = s.T(*-grip) @ c0                       # the grip on a sword's hilt spot, as GripMath puts it
        if did == "marchosias": inv = s.T(-.5, -.5, -.5) @ c0
        motes = []
        for st in ("half", "full"):
            t0, kind = mv["fx"][st]; n = COUNT[st]
            for i in range(n):
                z = (.34 if iw > 4 else .5) * (1 + .5 * ((i * .37) % 1)); q = [[(-iw / 2 * z, -ih / 2 * z, 0, 0, 0), (iw / 2 * z, -ih / 2 * z, 0, 1, 0), (iw / 2 * z, ih / 2 * z, 0, 1, 1), (-iw / 2 * z, ih / 2 * z, 0, 0, 1)]]
                motes.append((st, t0 + born(kind, i, n), kind, i, n, s.quad_object("mote", q, mote), s.quad_object("moteglow", q, glow)))
        end = {st: mv[st][-1][0] + FADE_OUT for st in ("half", "full")}; start = {"half": 2, "full": 2 + end["half"] + GAP}; total = int(start["full"] + end["full"] + 4)
        times = [start[st] + k for st in ("half", "full") for k, _ in mv[st]] if mode == "keys" else [0]*0 + list(range(0, total))
        YAW = 34; cam = s.camera(yaw=YAW, dist=138, height=16, target_z=1, lens=62); face = s.R("Y", YAW)
        # the ticks at which the plates close: by height, or by the way from the hand
        high = {"helm": 0, "horn_l": 1, "horn_r": 1, "ears": 1, "crest": 0, "pauldron_l": 3, "pauldron_r": 3, "chest": 4, "vambrace_l": 6, "vambrace_r": 6, "belt": 7, "gauntlet_l": 8, "gauntlet_r": 8, "greave_l": 11, "greave_r": 11}
        when = lambda p: (5 + {"gauntlet_r": 0, "vambrace_r": 2, "pauldron_r": 4, "crest": 7}[p]) if p in HALF else 7 + ({"ground": 11 - high[p], "sky": high[p]}.get(mv["frm"], abs(high[p] - 4)))
        for f, t in enumerate(times):
            st = "full" if t >= start["full"] - 1e-6 else "half"; tt = t - start[st]; v, w = at(mv[st], max(tt, 0)); B = body(v, w if tt > 0 else 0)
            for limb, o in who: s.put(o, B[limb], f)
            fist = (B["armR"] @ s.T(-1, 9.5, 0)).translation
            def piece(objs, m, x):
                if x <= 0: [s.put(o, m, f, 0, 0, additive=o.name.split(".")[0].endswith("_2")) for o in objs]; return
                q = (1 - clamp(x)) ** 2; frm = mv["frm"]; c = m.translation.copy()
                m = {"ground": s.T(0, 20 * q, 0), "sky": s.T(0, -26 * q, 0), "back": s.T(*((B["body"].to_3x3() @ Vector((0, -4, 20))) * q)), "hand": s.T(*((fist - c) * q)), "spin": s.R("Y", 260 * q) @ s.T(0, -6 * q, 0)}[frm] @ m
                heat = clamp(1.3 - x * .8) ** 2
                for o in objs: add = o.name.split(".")[0].endswith("_2"); s.put(o, m @ s.S(.35 + .65 * ease(x) if x < 1 else 1), f, 1, min(1, x * 2), tuple(heat * .8 * c for c in light), add)
            for p, (limb, *_r) in s.PLACE.items(): on = start["half" if p in HALF else "full"] + when(p); piece(P[p], B[limb], (t - on) / 6)
            m = B["body"] @ s.T(0, 10.5, 2.2) @ s.R("X", -18)
            for i, objs in enumerate(tail):
                k = 1 - i * .1; m = m @ (s.R("Y", math.sin(t * .14 - i * .8) * 9) @ s.R("X", 4 + 3 * math.cos(t * .1 - i * .6)) if i < 4 else s.S(.55)); piece(objs, m @ s.S(k if i < 4 else 1), (t - start["full"] - 16 - i) / 6)
                if i < 4: m = m @ s.T(0, 0, 6 * k)
            g = ease((t - start["half"] - mv["half"][min(1, len(mv["half"]) - 1)][0]) / 7)
            for o in wo: s.put(o, B["armR"] @ s.T(*s.Vector((0, 0, 0))) @ s.T(0, 0, 0) @ s.T(0, 0, 0) @ hold @ s.S(max(g, 1e-3)) @ inv, f, g > .01, 1, tuple((1 - g) * c for c in light), o.name.startswith("weapon_2"))
            for st_, b0, kind, i, n, o, o2 in motes:
                e = way(kind, i, n, t - start[st_] - b0, rnd, fist)
                for q, add in ((o, False), (o2, True)): s.put(q, s.T(*(e[0] if e else (0, 0, 0))) @ face @ s.R("Z", 20 * math.sin(i + t * .15)) @ s.S(1.0 if not add else 1.5), f, e[1] if e else 0, 1 if e else 0, additive=add)
        for f, t in enumerate(times):
            sc.frame_set(f); sc.render.filepath = os.path.join(out, f"{did}_{f:03d}.png"); bpy.ops.render.render(write_still=True)
