"""The bow shot of an archer follower, side-on to the target as a real archer stands.
  python3 -B shoot.py <card> <out.mp4|out.png> [size=640x640 yaw=-50 pitch=6 across=4.2 c=0,1.4,.6 t=0,12,20 ...]
KEYS says where the body turns, where the bow hand is, how the bow points and how far the string is drawn; solve(t) makes the limb angles
[forward, outward, twist] of pose() out of it, so that the fist is always on the string. shoot_keys.json gets the angles of every tick."""
import json, math, os, subprocess, sys, tempfile
import numpy as np
WORK = os.environ.get("ARCHERS", os.path.dirname(os.path.dirname(os.path.abspath(__file__)))); ROOT = "/home/user/Black-Clover-Tensura-Addon"; ART = WORK + "/docs/owner/art/follower_rework"; V = lambda *a: np.array(a, float)
sys.path[:0] = [ROOT + "/docs/owner/art/follower_rework/_tool", ROOT + "/tools/followers", WORK + "/mk/film"]; import preview as P
unit = lambda v: v / np.linalg.norm(v); smooth = lambda x: (lambda x: x * x * (3 - 2 * x))(max(0., min(1., x)))
CARDS = {"void_fletcher": ("after.json", 76.6, True, (0xFFD696FF, 0xFF9650FF, 0xFFFAF0FF)), "heavenpiercer": ("source/after.json", 82.6, False, (0xFFFFD66E, 0xFFFFAA32, 0xFFFFFCE6)), "veil_empress": ("source/after.json", 83.7, False, (0xFFFF96C4, 0xFFFF69A5, 0xFFFFF0F6))}
N = 70; NOCKED, DRAW, HOLD, LOOSE, LOWER, END = 18, 22, 36, 46, 54, 68      # ticks: hand on the string, starts to draw, fully drawn, lets go, lowers, at rest
STAGES = [(0, "", NOCKED), (NOCKED, "_nock", 26), (26, "_pull1", 30), (30, "_pull2", 34), (34, "_pull3", LOOSE), (LOOSE, "", N)]
STRING, FULL, ARROW = -8., -28., 6.6                                         # of the mesh: string at rest, at full draw, height of the arrow over the grip
def frame(away, up): x = unit(V(*away)); y = V(*up); y = unit(y - x * (x @ y)); return np.stack([x, y, np.cross(x, y)], 1)
def slide(A, B, k):
    R = A.T @ B; a = math.acos(max(-1, min(1, (np.trace(R) - 1) / 2)))
    if a < 1e-6 or k == 0: return A
    w = V(R[2, 1] - R[1, 2], R[0, 2] - R[2, 0], R[1, 0] - R[0, 1]) / (2 * math.sin(a)); K = V([0, -w[2], w[1]], [w[2], 0, -w[0]], [-w[1], w[0], 0]) if False else np.array([[0, -w[2], w[1]], [w[2], 0, -w[0]], [-w[1], w[0], 0]]); a *= k
    return A @ (np.eye(3) + math.sin(a) * K + (1 - math.cos(a)) * K @ K)
def lead(d, sx):
    """the arm's [forward, outward, 0] that points it along d; sx = -1 for the right arm, 1 for the left"""
    d = unit(d); return [math.degrees(math.atan2(d[2], -d[1])), math.degrees(math.asin(max(-1, min(1, sx * d[0])))), 0.]
def turned(a, left): return P.turn([a[0], -a[1], -a[2]] if left else a)
class Shot:
    def __init__(self, card):
        js, high, slim, self.colours = CARDS[card]; s = json.load(open(f"{ART}/{card}/{js}")); self.rest = {k: list(map(float, v)) for k, v in s["pose"].items() if k in ("arm_r", "arm_l", "leg_r", "leg_l", "head", "body")}; b = s["bow"]
        self.card, self.k = card, b["length"] * 16 / high; self.idle = frame(b["away"], b["up"]); y = 21.5 if slim else 22.; self.R, self.L = V(-5, y, 0), V(5, y, 0); self.fist = V(-.5 if slim else -1, 13 - y, 0); self.M = P.turn(self.rest["arm_r"]).T @ self.idle
        self.nock_dir, self.aim_dir = V(1.5, .4, 8.5), V(-5.5, .9, 7.0); self.nock_bow, self.aim_bow = frame((-.80, .0, .60), (-.08, 1, .02)), frame((-1, .02, -.05), (.0, 1, .04)); self.at = []
        for t in range(N + 1): self.at.append(self.solve(t))
    def grip(self, a): return self.R + P.turn(a) @ self.fist
    def solve(self, t):
        up = smooth((t - 3) / 12); f = smooth((t - DRAW) / (HOLD - DRAW)) if t < LOOSE else 0; down = smooth((t - LOWER) / (END - LOWER)); kick = smooth((t - LOOSE + .6) / 2) * (1 - smooth((t - LOOSE - 2) / 8)); shake = (math.sin(t * 2.1) + .6 * math.sin(t * 3.7 + 1)) * (1 if HOLD <= t < LOOSE else 0); aim = smooth((t - DRAW) / (HOLD - DRAW))
        turn = (47 * smooth((t - 3) / 13) + 44 * aim) * (1 - smooth((t - LOWER) / 13)); k = up * (1 - down)
        a = lead(self.nock_dir * (1 - aim) + self.aim_dir * aim + V(0, 1.1 * kick + .05 * shake, 0), -1); W = slide(self.nock_bow, self.aim_bow, aim); q = [r + (x - r) * k for r, x in zip(self.rest["arm_r"], a)]
        W = slide(self.idle, W, k) @ rot(2, -14 * kick + .35 * shake); g = self.grip(q); string = STRING + (FULL - STRING) * f; at = g + W @ (V(string, ARROW, 0) * self.k)
        hand = at - self.L; reach = np.linalg.norm(hand); away = smooth((t - LOOSE + 1) / 4) if t >= LOOSE else 0; b = lead(hand, 1) if t < LOOSE else lead(self.at[LOOSE - 1][6] * (1 - away) + V(6, 1.6, 7) * away, 1); fetch = smooth((t - 6) / 11) * (1 - down)      # the empty hand falls away to the back
        b = [r + (x - r) * fetch for r, x in zip(self.rest["arm_l"], b)]; T = P.turn(q).T @ W @ self.M.T
        H = self.rest.get("head", [0, 0, 0]); legs = {n: [r + (x - r) * k for r, x in zip(self.rest.get(n, [0, 0, 0]), (0, o, 0))] for n, o in (("leg_r", 5 if self.card == "veil_empress" else 11), ("leg_l", 4 if self.card == "veil_empress" else 9))}; body = [r * (1 - k) for r in self.rest.get("body", [0, 0, 0])]
        head = [H[0] * (1 - k) + (-1 + .8 * kick) * k, H[1] * (1 - k), H[2] * (1 - k) - .84 * turn]; return {"arm_r": q, "arm_l": b, **legs, "head": head, "body": body}, T, turn, f, at, reach, hand, W[:, 0] * 16
    def reach(self): return [(t, round(self.at[t][5], 1)) for t in range(NOCKED, LOOSE, 4)]
def rot(ax, d):
    c, s = math.cos(math.radians(d)), math.sin(math.radians(d)); i, j = [(1, 2), (2, 0), (0, 1)][ax]; R = np.eye(3); R[i, i] = R[j, j] = c; R[i, j], R[j, i] = -s, s; return R
def world(shot, t, p): a = math.radians(shot.at[t][2]); c, s = math.cos(a), math.sin(a); return V(p[0] * c + p[2] * s, p[1], -p[0] * s + p[2] * c) / 16

if __name__ == "__main__":
    card, out = sys.argv[1], os.path.abspath(sys.argv[2]); k = dict(a.split("=", 1) for a in sys.argv[3:]); s = Shot(card); print("shoulder to string, pixels (the arm is about 10):", s.reach())
    tmp = f"{WORK}/shot/{card}"; os.makedirs(tmp, exist_ok=True); import bake_fx as b; move = "shoot_" + card
    turns = []
    S = np.diag((1., -1., -1.))
    for q in s.at: R = S @ q[1] @ S; turns.append((math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), math.atan2(R[1, 0], R[0, 0])))
    turns = np.degrees(np.unwrap(np.array(turns), axis=0)); 
    json.dump({"ticks": N, "stages": STAGES, "body_turn": [round(q[2], 1) for q in s.at], "pose": [{a: [round(float(x), 1) for x in v] for a, v in q[0].items()} for q in s.at], "weapon": [[round(float(x), 1) for x in r] for r in turns]}, open(f"{tmp}/shoot_keys.json", "w"))
    import types; e = types.ModuleType("shot"); e.DURATION = N; e.pose = lambda t: s.at[int(t)][0]; import shoot_fx; e.effect = lambda m, t: shoot_fx.effect(m, t, s, world); b.load = lambda p: e; b.E[move] = ("", 0, 0, 0); b.FOLLOWER[move] = lambda e, t: (None, {"weapon": tuple(turns[int(t)])}); b.OUT = tmp; b.bake(move)
    if "nobake" not in k:
        for st in ("", "_nock", "_pull1", "_pull2", "_pull3"): subprocess.run([sys.executable, "-B", WORK + "/mk/bake_looks.py", card], env={**os.environ, "FOLLOWER_ART": ART, "FOLLOWER_OUT": f"{tmp}/look{st}", "BOW_STAGE": st}, check=True, stdout=subprocess.DEVNULL)
    import film; w, h = map(int, k.get("size", "480x480").split("x")); png = out.endswith(".png"); T = [float(x) for x in k["t"].split(",")] if png else [i / 2 for i in range(2 * N)]; frames = []; film.J = ROOT + "/src/main/java/com/newuniverse/nusmp/vfx/client/follower"; cl = film.classes()
    film.LOOKS = f"{tmp}/look/"; slim = CARDS[card][2]; sk = film.skin(card, slim); raw = tempfile.mktemp(".rgb"); data = b""
    for a, st, z in STAGES:
        mine = [t for t in T if a <= t < z]; runs = [(t, t) for t in mine] if png else [(mine[0], mine[-1])] if mine else []
        for x, y in runs:
            r = subprocess.run(["java", "-Djava.awt.headless=true", "-Dbodyturn=" + ",".join(f"{q[2]:.2f}" for q in s.at), "-Dskin=" + sk, f"-Dlooks={tmp}/look{st}/", "-cp", cl, "Film", card, f"{tmp}/{move}.fx.gz", move, raw, str(w), str(h), k.get("yaw", "-52"), k.get("pitch", "6"), k.get("across", "3.6"), *k.get("c", "0,1.3,.5").split(","), "0", str(x), str(y), ".5", ""], capture_output=True, text=True, cwd=ROOT); assert not r.returncode, r.stderr[-2000:]; data += open(raw, "rb").read()
    F = np.frombuffer(data, np.uint8).reshape(-1, h, w, 3); os.remove(raw); os.remove(sk)
    if png:
        from PIL import Image
        n = int(k.get("cols", 4)); o = Image.new("RGB", (w * min(n, len(F)), h * -(-len(F) // n))); [o.paste(Image.fromarray(f), (i % n * w, i // n * h)) for i, f in enumerate(F)]; o.save(out)
    else: subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-f", "rawvideo", "-pix_fmt", "rgb24", "-s", f"{w}x{h}", "-r", "40", "-i", "-", "-c:v", "libx264", "-pix_fmt", "yuv420p", "-crf", "17", "-movflags", "+faststart", out], input=data, check=True); print(len(F), "frames")
