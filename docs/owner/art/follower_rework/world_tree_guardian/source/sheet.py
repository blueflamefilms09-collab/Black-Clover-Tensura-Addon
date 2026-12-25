"""The Guardian's sheets, on the shared tool (../../_tool/preview.py) and Stonehide's sheet.py (it puts a chosen point of a weapon into the fist and measures what a held thing cuts).
  sheet.py pair | details | weapon | motion | check       writes ../<name>.png from after.json / before.json
  sheet.py fx <effect> | gif <effect> | budget <effect>                 ../fx_<effect>.png / .gif"""
import importlib.util, json, math, os, sys, tempfile, types
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); TOP = os.path.join(HERE, ".."); sys.path[:0] = [HERE, os.path.join(HERE, "..", "..", "_tool")]
# the shared tool as it is, with one change in memory: a thinner ground haze, because this effect is 24 blocks wide and the camera stands far away (hollow_star/effects/render.py does the same)
F0 = os.path.abspath(os.path.join(HERE, "..", "..", "_tool", "preview.py")); src = open(F0, encoding="utf8").read(); assert src.count("s / 60") == 1
sys.modules["preview"] = M0 = types.ModuleType("preview"); M0.__file__ = F0; exec(compile(src.replace("s / 60", "s / 260"), F0, "exec"), M0.__dict__)
spec = importlib.util.spec_from_file_location("stonehide_sheet", os.path.join(HERE, "..", "..", "stonehide", "source", "sheet.py")); S = importlib.util.module_from_spec(spec); spec.loader.exec_module(S); sys.path.insert(0, HERE)      # Stonehide's folder has a build_look of its own
P, F, shot = S.P, S.F, S.shot; Image, ImageDraw = P.Image, P.ImageDraw
A, B = (os.path.join(HERE, n + ".json") for n in ("after", "before")); WIDE, TURN, np = 3.15, 65, P.np
VIEWS = (("front", 0, 5), ("three-quarter, right", 35, 12), ("three-quarter, left", -42, 12), ("side", 90, 5), ("back", 180, 5))
def look(f, foot): return P.sheet([(n, shot(f, 380, 500, y, p, WIDE, (0, 1.38, 0))) for n, y, p in VIEWS], 5, f.name, foot)
def pair(): f = F(A); return S.stack(look(F(B), "Drawn at the same scale as the proposal."), look(f, f"{f.cubes} cubes on top of the skin, shield {f.quads} quads. Skin, parts and clothes script-made (skin_kit.py), shield modelled by script in Blender (bpy)."))
def alone(f, keep): g = F.__new__(F); g.__dict__.update(f.__dict__); g.parts = [q for i, q in enumerate(f.parts) if keep(i, q)]; return g
def details():
    f = F(A); bare = alone(f, lambda i, q: i < f.body); w = lambda n, y, p, a, c, g=f, pose=None: (n, shot(g, 450, 430, y, p, a, c, pose))
    return P.sheet([w("face", 0, 4, 1.15, (0, 1.72, 0), bare), w("face, three-quarter", -34, 6, 1.15, (0, 1.72, 0), bare), w("the forest on the right shoulder", 42, 16, 1.25, (-.5, 1.75, .1)), w("the crown from the front", 0, 6, 2.5, (0, 2.3, 0), bare),
                    w("back", 180, 6, 2.5, (0, 1.1, 0), bare), w("open root hand", -6, 16, 1.35, (-.85, .95, .4)), w("clasp, sprigs and root feet", 8, 8, 1.35, (0, .5, .1), bare), w("shield hand from the inside (arm and shield alone)", 165, 6, 1.75, (.6, 1.0, .3), alone(f, lambda i, q: q[0] == "arm_l")),
                    w("45 degrees: right arm, left leg forward", 40, 8, 3.1, (0, 1.3, 0), f, S.step(1)), w("the same from behind", 200, 8, 3.1, (0, 1.3, 0), f, S.step(1)), w("45 degrees, the other way", -40, 8, 3.1, (0, 1.3, 0), f, S.step(-1)), w("the same from the side", 90, 8, 3.1, (0, 1.3, 0), f, S.step(-1))],
                   4, "World-Tree Guardian: details, and arms and legs at 45 degrees", "Proposal.")
def weapon():
    f = F(A); g = alone(f, lambda i, q: i >= f.body); q = dict(f.pose); g.pose = {"arm_l": [0, 0, TURN]}; c = np.concatenate([g.posed("arm_l", q[1], {}) for q in g.parts]); c = (c.min(0) + c.max(0)) / 2       # turned so that the slab faces the camera and the light
    t = [("front", shot(g, 470, 620, 0, 2, 1.62, c)), ("side", shot(g, 470, 620, 66, 6, 1.62, c)), ("back: root grip and forearm band", shot(g, 470, 620, 158, 10, 1.62, c)), ("in the hand", shot(f, 470, 620, -14, 8, 2.9, (.05, 1.3, 0)))]
    return P.sheet(t, 4, "Year-Ring Shield: one slice of the World-Tree, with the river still running through it", f"{f.quads} quads of 2000. Modelled by script in Blender (bpy), pixels painted by script. One texel = one body pixel.")
def moved(phase):
    """the idle motion: every moving group turned about its own root by its own sine; the same table is in DESIGN.md"""
    import build_look as BL
    d = tempfile.mkdtemp(); s = json.load(open(A)); at = lambda p: os.path.join(HERE, p); s["skin"] = at(s["skin"]); s["held"][0]["mesh"] = at(s["held"][0]["mesh"]); old = BL.OUT; BL.OUT = d; made = [BL.parts(), BL.armour()]; BL.OUT = old
    for a, n in zip(made, ("parts", "armour")):
        for (bone, cs) in a.cubes.items():
            names = [q for b, q in a.names if b == bone]
            for c, name in zip(cs, names):
                if name in BL.SWAY: deg, speed, late, axis = BL.SWAY[name]; r = c.get("rotation", [0, 0, 0]); r = list(r); r[axis] = round(r[axis] + deg * math.sin(phase * speed + late), 1); c["rotation"] = r; c.setdefault("pivot", [o + z / 2 for o, z in zip(c["origin"], c["size"])])
                if name == "water": c["origin"][1] -= .5 * (1 + math.sin(phase * 2))
        a.save(os.path.join(d, "world_tree_guardian_" + n), kit=n == "parts")
    s["pieces"] = [{"geo": f"{d}/world_tree_guardian_{n}.geo.json", "tex": f"{d}/world_tree_guardian_{n}.png", "glow": f"{d}/world_tree_guardian_{n}_glow.png"} for n in ("parts", "armour")]; json.dump(s, open(d + "/a.json", "w")); return F(d + "/a.json")
def motion():
    G = [moved(i * math.tau / 3) for i in range(3)]; return P.sheet([(f"idle, {i * 2} s of 6 s, {n}", shot(f, 390, 480, y, 8, 3.1, (0, 1.38, 0))) for n, y in (("front", 0), ("back", 200)) for i, f in enumerate(G)], 3, "Idle motion: leaves, trees, beard, water and skirt, each at its own speed", "Not a clip yet: the sheet only turns the cubes as the table in DESIGN.md says.")
def fx(name):
    P.Follower = F; e = P.load(os.path.join(TOP, "effects", name + ".py")); P.load = lambda _: e; a = P.effect(name, A); f = F(A); t = []
    for label, tick, yaw, pitch, across, c in e.EXTRA: v = P.View(1560 // len(e.EXTRA), 440, yaw, pitch, across, c, P.DAY); f.draw(v, e.pose(tick)); P.build(e, tick, v.eye).draw(v); t.append((label, v.image()))
    return S.stack(a, P.sheet(t, len(t), "Other cameras on the same effect, daylight", "The Guardian is drawn at the real size."))
def budget(name):
    e = P.load(os.path.join(TOP, "effects", name + ".py")); peak = max((P.build(e, t / 2, np.array((r * math.sin(a), h, r * math.cos(a)))).count(), t / 2) for t in range(2 * e.DURATION + 1) for a in (0, .8, 1.6, 2.4, 3.1, 3.9, 4.7, 5.5) for r, h in ((9, 1.7), (22, 9), (14, 20)))
    print(name, "peak", peak[0], "quads at tick", peak[1], "over 24 cameras"); assert peak[0] <= 300 and P.build(e, e.DURATION, np.array((0, 2, 9))).count() == 0, "over budget, or something is left at the end"
def gif(name):
    from PIL import ImageColor; P.ImageColor = ImageColor
    e = P.load(os.path.join(TOP, "effects", name + ".py")); f = F(A); out = []; c0 = getattr(e, "CENTER", (0, 1.4, 0))
    for t in range(0, e.DURATION + 1, 2):                                           # every second tick = 10 frames a second = true speed
        w = min(1, max(0, (t - 5) / 15)) * min(1, max(0, (80 - t) / 9)); w = w * w * (3 - 2 * w); v = P.View(480, 420, e.YAW, 12, 7 + (e.SIZE - 7) * w, np.array((.1, 1.4, 0)) * (1 - w) + np.array(c0) * w, P.DUSK); f.draw(v, e.pose(t)); P.build(e, t, v.eye).draw(v); im = v.image(); ImageDraw.Draw(im).text((8, 402), "offline render, not the game", (200, 204, 220), P.font(12)); out.append(im)
    keys = [out[len(out) * k // 6] for k in (0, 1, 2, 3, 4, 5)]; pal = Image.new("RGB", (480, 420 * 6)); [pal.paste(k, (0, 420 * i)) for i, k in enumerate(keys)]; [pal.paste(P.ImageColor.getrgb(c), (i * 40, 380, i * 40 + 40, 420)) for i, c in enumerate(("#33b0b8", "#7fe9e4", "#e6fffb", "#f0c75c"))]; pal = pal.quantize(255); q = [o.quantize(palette=pal, dither=0) for o in out]
    q[0].save(os.path.join(TOP, f"fx_{name}.gif"), save_all=True, append_images=q[1:], duration=100, loop=0); print("wrote gif", len(q), "frames")
if __name__ == "__main__":
    m, *r = sys.argv[1:]
    if m == "check": S.check(F(A))
    elif m == "budget": budget(r[0])
    elif m == "gif": gif(r[0])
    else: im = fx(r[0]) if m == "fx" else {"pair": pair, "details": details, "weapon": weapon, "motion": motion}[m](); n = {"pair": "look_before_after", "details": "look_details", "fx": "fx_" + (r or [""])[0]}.get(m, m); im.save(os.path.join(TOP, n + ".png")); print("wrote", n, im.size)
