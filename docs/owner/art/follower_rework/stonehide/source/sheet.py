"""Stonehide's sheets, on the shared tool (../../_tool/preview.py). It adds what the tool lacks: a "held" list that puts a chosen point of a weapon into the middle of the fist, one fixed scale for before and after, and a collision check.
  sheet.py look a.json out.png | pair before.json after.json out.png | swing a.json out.png | effect e.py out.png a.json
  sheet.py proof a.json out.png (face, both hands, hem) | orbit a.json out.png | field a.json before.json bulwark.json out.png (game distance, black outlines) | choice a.json maul.json out.png | check a.json
held: {"hand", "mesh" (path without ending), "unit": body pixels per mesh unit, "at": mesh point that sits in the fist, then for a shield "face": degrees from straight outward towards the front, for a haft "tilt": 0 up, 90 forward, "out": tip turned away from the body, "spin"}"""
import json, math, os, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path[:0] = [HERE, os.path.join(HERE, "..", "..", "_tool")]
import preview as P
from preview import np, V, Image, ImageDraw
ACROSS = 2.75                                                                      # blocks across every look tile, before and after alike
rad = math.radians

class F(P.Follower):
    def draw(self, view, pose=None):
        """pose["sink"] = body pixels the hips drop when the legs are spread"""
        s = (pose or {}).get("sink", 0) / 16; view.eye = view.eye + V(0, s, 0); super().draw(view, pose); view.eye = view.eye - V(0, s, 0)
    def __init__(self, path):
        super().__init__(path); s = json.load(open(path)); base = os.path.dirname(os.path.abspath(path)); self.held = {}; self.quads = 0; self.body = len(self.parts)
        for w in s.get("held", []):
            hand = "arm_" + w["hand"]; side = 1 if w["hand"] == "l" else -1; stem = os.path.join(base, w["mesh"]); H = V(side * 6, 13.3, 0) / 16; k = w["unit"] / 16
            if "face" in w: a = rad(w["face"]); z = V(side * math.cos(a), 0, math.sin(a)); y = V(0, 1, 0)
            else: a, b = rad(w["tilt"]), rad(w.get("spin", 0)); y = V(0, math.cos(a), math.sin(a)); u, v = V(0, -math.sin(a), math.cos(a)), V(1, 0, 0); z = u * math.cos(b) + v * math.sin(b)
            m = np.stack([np.cross(y, z), y, z], 1); o = rad(w.get("out", 0)); m = V([[math.cos(o), 0, side * math.sin(o)], [0, 1, 0], [-side * math.sin(o), 0, math.cos(o)]]) @ m; tex, glow = (np.asarray(Image.open(stem + e).convert("RGBA"), float) for e in (".png", "_glow.png")); pts = []
            for r in (l.split() for l in open(stem + ".txt")):
                if not r or r[0] not in ("q", "qn"): continue
                q = V([float(x) for x in r[2:22]]).reshape(4, 5) if r[0] == "q" else V([float(x) for x in r[2:34]]).reshape(4, 8); lay = int(r[1]); im = glow if lay == 2 else tex; p = (q[:, :3] - V(w["at"])) * k @ m.T + H
                self.parts.append((hand, p, q[:, 3:5] * im.shape[1] / 128, im, "add" if lay == 2 else "solid")); self.quads += 1
                if lay != 2: pts.append(p)
            self.held[w["hand"]] = np.array(pts)
    def posed(self, name, pts, pose):
        r = list({**self.pose, **pose}.get(name, (0, 0, 0)))
        if name.endswith("_l"): r[1], r[2] = -r[1], -r[2]
        pv = V(P.PIVOT[name]) * (1, 1, -1) / 16; return (pts - pv) @ P.turn(r).T + pv
    def boxes(self, pose):
        """every cube of body and clothes as (limb, centre, 3 unit axes, 3 half sizes); six quads in a row are one cube"""
        solid = [p for p in self.parts[:self.body] if p[4] == "solid"]; seen = {}
        for name, p, *_ in solid[:0] or solid: seen.setdefault(name, []).append(p)
        for name, ps in seen.items():
            for i in range(0, len(ps) - 5, 6):
                c = self.posed(name, np.concatenate(ps[i:i + 6]), pose); mid = (c[:4].mean(0) + c.reshape(6, 4, 3).mean(1).mean(0)) / 2; mid = c.mean(0); A = [P.unit(c[1] - c[0]), P.unit(c[3] - c[0])]; A.append(np.cross(*A)); A = V(A); yield name, i // 6, mid, A, np.abs((c - mid) @ A.T).max(0)
    def hits(self, pose):
        """how deep (in body pixels) a held thing stands in anything but its own arm: {(hand, limb): depth}"""
        out = {}; B = list(self.boxes(pose)); g = [(a, b) for a in (0, .33, .67, 1) for b in (0, .33, .67, 1)]; W = V([((1 - a) * (1 - b), a * (1 - b), a * b, (1 - a) * b) for a, b in g])
        for hand, qs in self.held.items():
            p = self.posed("arm_" + hand, np.einsum("gk,qkc->qgc", W, qs).reshape(-1, 3), pose)
            for name, i, mid, A, half in B:
                if name == "arm_" + hand and i not in (2, 3, 4): continue            # its own bracer and fist hold it; the shoulder stones above them still count
                d = (half - np.abs((p - mid) @ A.T)).min(1).max() * 16
                if d > .1: out[hand, name] = max(out.get((hand, name), 0), round(float(d), 2))
        return out

def shot(f, w, h, yaw, pitch, across, center, pose=None, scene=None): v = P.View(w, h, yaw, pitch, across, center, scene); f.draw(v, pose); return v.image()
def look(f): return P.sheet([(n, shot(f, 380, 500, y, p, ACROSS, (0, 1.22, 0))) for n, y, p in (("front", 0, 5), ("three-quarter, his right", 35, 14), ("three-quarter, his left", -40, 14), ("right side", 90, 5), ("back", 180, 5))], 5, f.name, f"{f.cubes} cubes on top of the skin" + (f", club and shield {f.quads} quads" if f.quads else "") + ".  Every tile is the same size: 138 pixels to a block.")
def stack(*ims): o = Image.new("RGB", (max(i.width for i in ims), sum(i.height for i in ims)), (18, 20, 28)); y = 0; [o.paste(i, (0, sum(q.height for q in ims[:k]))) for k, i in enumerate(ims)]; return o
SWINGS = [("right arm, left leg forward", 1), ("the other way", -1)]
def step(k, deg=45): return {"arm_r": [deg * k, 10, 0], "arm_l": [-deg * k, 10, 0], "leg_r": [-deg * k, 0, 0], "leg_l": [deg * k, 0, 0]}
def swing(f): return P.sheet([(f"{n}, 45 degrees", shot(f, 390, 500, y, 10, 3.0, (0, 1.1, 0), step(k))) for n, k in SWINGS for y in (30, 90, 150, 270)], 4, "Clipping test at 45 degree swings, both ends, club and shield in hand", "Far ends of the walking pose of the game's player model (arms 10 degrees out).  Two of the four views show the shield side.")
def check(f):
    worst = {}
    for deg in (0, 15, 30, 45):
        for k in (1, -1):
            for key, d in f.hits(step(k, deg)).items(): worst[key] = max(worst.get(key, (0, 0)), (d, deg * k))
    print("rest pose:", f.hits({}) or "nothing touched"); print("swings 0 to 45, both ways (deepest cut in body pixels, at which swing):", worst or "nothing touched"); return worst
def proof(f):
    T = [("face, front", 0, 3, 1.0, (0, 1.72, 0)), ("face, his open eye and the scar", -35, 3, 1.0, (0, 1.72, 0)), ("patch, strap and band", 55, 6, 1.0, (0, 1.72, 0)), ("band from behind, knot and tails", 160, 8, 1.1, (0, 1.62, 0)),
         ("right hand on the club, from outside", 80, 5, .95, (-.45, .85, .1)), ("right hand, from the front", 15, 5, .95, (-.45, .85, .1)), ("shield hand from the inside", 128, 20, 1.15, (.42, .95, .15)), ("shield hand from behind", 180, 14, 1.15, (.55, .95, .1)),
         ("shield hand from above", 200, 60, 1.25, (.5, .95, .1)), ("hem, front", 12, 4, 1.15, (0, .45, 0)), ("hem, side", 90, 4, 1.15, (0, .45, 0)), ("hem, back", 190, 4, 1.15, (0, .45, 0))]
    out = []
    for n, y, p, a, c in T:
        g = f
        if "shield hand" in n: g = F.__new__(F); g.__dict__.update(f.__dict__); g.parts = [q for q in f.parts if q[0] == "arm_l"]; n += " (arm and shield alone)"
        out.append((n, shot(g, 390, 330, y, p, a, c)))
    return P.sheet(out, 4, "Close-ups: face, both hands, hem", "Script-made skin and clothes; club and shield from Blender's Python module.")
def orbit(f, path):
    import build_look as B, tempfile; tiles, base = [], [q for q in f.parts]; D = tempfile.mkdtemp(); keep = [i for i, q in enumerate(base[:f.body]) if q[0] == "body" and q[4] == "solid"]
    small = [("walking", {}), *((f"club raised {a}", {"arm_r": [a, 8, 0]}) for a in (90, 120, 150, 170)), ("swing 45", step(1)), ("swing -45", step(-1)), ("shield up", {"arm_l": [70, 10, 0]})]; worst = {}
    def with_stones(sw):
        stem = os.path.join(D, f"s{sw}"); B.parts(sw, stem); s = json.load(open(path)); at = os.path.dirname(os.path.abspath(path)); s["skin"] = os.path.join(at, s["skin"]); s["pieces"] = [{"geo": stem + ".geo.json", "tex": stem + ".png", "glow": stem + "_glow.png"}] + [{k: os.path.join(at, v) for k, v in s["pieces"][1].items()}]
        for w in s["held"]: w["mesh"] = os.path.join(at, w["mesh"])
        json.dump(s, open(stem + ".json", "w")); return F(stem + ".json")
    for sw in range(-14, 15, 7):                                                    # the whole path of the stones against head, shoulders, club and shield
        g = with_stones(sw); n = 0; stones = []
        for name, pose in small:
            bx = list(g.boxes(pose)); S = [b for b in bx if b[0] == "body" and b[1] in (8, 9, 10)]; assert all(b[2][1] > 1.8 for b in S)                                    # the cubes after skin and collar
            for q in S:
                r = np.linalg.norm(q[4]); gap = min([float(np.linalg.norm(np.maximum(np.abs((q[2] - m) @ A.T) - h, 0)) - r) for nm, i, m, A, h in bx if m is not q[2] and not any(m is z[2] for z in S)] + [float(np.linalg.norm(g.posed("arm_" + hd, w.reshape(-1, 3), pose) - q[2], axis=1).min() - r) for hd, w in g.held.items()]); worst[name] = min(worst.get(name, 9), round(gap * 16, 1))
    for sw in (-14, -5, 5, 14):
        g = with_stones(sw)
        for n, y, p in (("front", 0, 5), ("three-quarter behind", 150, 14)): tiles.append((f"stones at {sw:+d} degrees, {n}", y, shot(g, 390, 460, y, p, ACROSS, (0, 1.35, 0))))
    print("smallest gap round the stones over the whole path, body pixels:", worst)
    return P.sheet([(a, c) for a, b, c in sorted(tiles, key=lambda t: t[1])], 4, "The three stones on their arc: they rock 14 degrees to each side behind him and never come round to the front", f"Gap to body, club and shield is never under {min(worst.values())} pixels, club raised and 45 degree swings included.")
def field(f, old, bul):
    def black(g, yaw):
        q = F.__new__(F); q.__dict__.update(g.__dict__); q.parts = [(n, p, uv, np.dstack([t[..., :3] * 0, t[..., 3]]), m) for n, p, uv, t, m in g.parts if m == "solid"]; v = P.View(300, 420, yaw, 4, ACROSS, (0, 1.2, 0)); v.rgb[:] = (196, 200, 208); q.draw(v); return v.image()
    bare = lambda g: (lambda q: (q.__dict__.update(g.__dict__), setattr(q, "parts", [p for i, p in enumerate(g.parts) if i < g.body]), q)[2])(F.__new__(F)); tiles = [("Stonehide today", black(bare(old), 0)), ("Stonehide new, empty hands", black(bare(f), 0)), ("the same, from behind", black(bare(f), 180)), ("The Last Bulwark, no shield", black(bare(bul), 0)), ("Stonehide new, armed", black(f, 25))]
    top = P.sheet(tiles, 5, "Black outlines at one scale", "Second row: 12 blocks away as in the game (field of view 70, 1080 lines), then the same picture twice as large.")
    far = Image.new("RGB", (1500, 390), (18, 20, 28)); d = ImageDraw.Draw(far)
    for i, (g, n) in enumerate(((old, "today"), (f, "new"), (bul, "The Last Bulwark"))):
        im = shot(g, 165, 170, 25, 8, 165 / 64.3, (.08, 1.1, 0), None, P.DAY); far.paste(im, (3 + 500 * i, 100)); far.paste(im.resize((330, 340), Image.NEAREST), (169 + 500 * i, 40)); d.text((169 + 500 * i, 14), f"{n}: true size left, twice right", (255, 255, 255), P.font(14))
    return stack(top, far)
def extra(path, spec):
    """more cameras on the same effect, in daylight; from below the ground is left out, or it would hide the ledge"""
    e, f, tiles = P.load(path), F(spec), []; w = 520 * len(e.MOMENTS) // len(e.EXTRA)
    for label, t, yaw, pitch, across, center in e.EXTRA: v = P.View(w, 440, yaw, pitch, across, center, P.DAY if pitch > 0 else None); f.draw(v, e.pose(t)); P.build(e, t, v.eye).draw(v); tiles.append((label, v.image()))
    return P.sheet(tiles, len(tiles), "Other cameras on the same effect", "")
def choice(f, g): return P.sheet([(f"{n}, {v}", shot(q, 390, 500, y, p, ACROSS, (0, 1.12, 0))) for n, q in (("A  stone-knob club", f), ("B  Cairnbreaker Maul", g)) for v, y, p in (("front", 0, 5), ("three-quarter", 40, 12))], 4, "Your choice: club or maul in his hand. The maul stays in the mod either way", "A: new, scripted in Blender's Python module.  B: the weapon lane's remake of the maul that is already in the mod.")

if __name__ == "__main__":
    a = sys.argv[1:]; m = a[0]
    if m == "check": check(F(a[1])); sys.exit()
    if m == "effect": P.Follower = F; stack(P.effect(a[1], a[3]), extra(a[1], a[3])).save(a[2]); print("wrote", a[2]); sys.exit()
    im = look(F(a[1])) if m == "look" else stack(look(F(a[1])), look(F(a[2]))) if m == "pair" else swing(F(a[1])) if m == "swing" else proof(F(a[1])) if m == "proof" else orbit(F(a[1]), a[1]) if m == "orbit" else field(*map(F, a[1:4])) if m == "field" else choice(F(a[1]), F(a[2])) if m == "choice" else sys.exit(__doc__)
    im.save(a[-1]); print("wrote", a[-1])
