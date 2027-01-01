"""Bakes how a follower stands when nothing happens: docs/owner/art/follower_rework/_idle/<card>.py -> follower_fx/<card>_idle.fx.gz (movement only, a loop of TICKS ticks).
  python3 -B tools/followers/bake_idle.py [card ...]      FOLLOWER_OUT = another assets folder for a try-out
A card's file has TICKS and idle(t) -> {"arm_r"|"arm_l"|"leg_r"|"leg_l"|"head"|"body": (x, y, z), "lift": blocks, "turns": {group of the look: (x, y, z)}}. All angles are degrees of a ModelPart (xRot minus = forward/up for an
arm or leg, plus = down for the head; zRot plus = the RIGHT arm goes out) and are ADDED to the way it rests (after.json), so the head still follows what it looks at. "root": (0, yaw, 0) in turns turns the whole body."""
import glob, gzip, importlib.util, io, os, struct, sys
import numpy as np
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, "..", "..")); SRC = os.path.join(ROOT, "docs", "owner", "art", "follower_rework", "_idle"); OUT = os.path.join(os.environ.get("FOLLOWER_OUT") or os.path.join(ROOT, "src", "main", "resources", "assets", "anime_multiverse"), "follower_fx")
LIMBS = ("arm_r", "arm_l", "leg_r", "leg_l", "head", "body"); MOST = {"arm_r": 60, "arm_l": 60, "leg_r": 30, "leg_l": 30, "head": 30, "body": 6, ("mistwalker", "head"): 55}
def bake(card):
    s = importlib.util.spec_from_file_location(card, os.path.join(SRC, card + ".py")); e = importlib.util.module_from_spec(s); s.loader.exec_module(e); n = e.TICKS; all_ = [e.idle(float(t)) for t in range(n + 1)]
    assert 80 <= n <= 600, "80 to 600 ticks"; w = io.BytesIO(); W = lambda f, *v: w.write(struct.pack(">" + f, *v)); near = 0
    def rows(get, what, most):
        r = np.array([get(p) for p in all_], float); assert np.abs(r[0] - r[-1]).max() < .05, (card, what, "the end is not the beginning", r[0], r[-1]); assert np.abs(r).max() <= most, (card, what, "turns too far", np.abs(r).max()); step = np.abs(np.diff(r, axis=0)).max(); assert step < 6, (card, what, "jumps", step); return np.radians(r)
    turns = sorted({g for p in all_ for g in p.get("turns", {})}); limbs = [(i, l) for i, l in enumerate(LIMBS) if any(l in p for p in all_)]; lift = [p.get("lift", 0.) for p in all_]
    W("Bhffb", 1, n, 0, 0, 16 if turns else 0); W("b", 0); W("b", len(limbs))
    for i, l in limbs: W("b", i); [W("hhh", *(int(round(x * 1000)) for x in r)) for r in rows(lambda p: p.get(l, (0, 0, 0)), l, MOST.get((card, l), MOST[l]))]
    W("b", int(any(lift))); any(lift) and [W("h", int(round(x * 1000))) for x in lift]; W("b", 0)
    if turns: W("b", len(turns)); [(W("b", len(g)), w.write(g.encode()), [W("hhh", *(int(round(x * 1000)) for x in r)) for r in rows(lambda p: p.get("turns", {}).get(g, (0, 0, 0)), g, 60)]) for g in turns]
    W("H", 0); data = gzip.compress(w.getvalue(), 9, mtime=0); os.makedirs(OUT, exist_ok=True); open(os.path.join(OUT, card + "_idle.fx.gz"), "wb").write(data); print(f"{card:26s} {n} ticks {[l for _, l in limbs]} {turns} {len(data)} bytes")
for c in sys.argv[1:] or sorted(os.path.basename(f)[:-3] for f in glob.glob(SRC + "/*.py") if not f.endswith("_before.py")): bake(c)
