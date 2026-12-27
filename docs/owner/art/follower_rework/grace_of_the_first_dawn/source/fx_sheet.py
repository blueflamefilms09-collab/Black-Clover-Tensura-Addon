"""Sheet and moving picture of the signature move, with three stand-in allies (skins the mod already has) so that the healing can be read. Also the quad check from 24 places at half-tick steps. Called by render.py fx / gif."""
import json, math, os, tempfile
import numpy as np
from PIL import Image
NAME = "lotus_of_first_light"; CAP = 300
def run(P, Grace, grace, OUT, want):
    e = P.load(os.path.join(OUT, "effects", NAME + ".py")); tmp = tempfile.mkdtemp(dir=os.environ.get("TMPDIR")); allies = []
    for i, skin in enumerate(("stonehide", "tidecaller", "moonblade_dancer")): j = os.path.join(tmp, f"{i}.json"); json.dump({"name": skin, "skin": f"assets:textures/entity/gacha/{skin}.png", "pose": {"arm_r": [10, 6, 0], "arm_l": [-6, 6, 0]}}, open(j, "w")); allies.append(P.Follower(j))
    eyes = [P.V(math.sin(a) * d, h, math.cos(a) * d) for a in [k * math.pi / 3 + .2 for k in range(6)] for h in (1.6, 8) for d in (8, 22)]
    peak = max((P.build(e, t / 2, q).count(), t / 2) for t in range(e.DURATION * 2 + 1) for q in eyes); last = P.build(e, e.DURATION, eyes[0]).count(); print("peak quads", peak, "left at the end", last); print("OVER") if peak[0] > CAP else None
    def frame(t, scene, w, h):
        v = P.View(w, h, e.YAW, e.PITCH, e.SIZE, e.CENTER, scene); own = e.pose(t); hold = grace.lotus
        if t > 6: grace.lotus = [x for x in hold if x[0] != "sun" or t > 60]                      # the little sun has left the flower in the hands
        grace.draw(v, own); grace.lotus = hold
        for f, at in zip(allies, e.ALLIES):
            off = np.array(at, float)
            class Moved: eye, light = view_eye(v, off), v.light; quad = staticmethod(lambda pts, *r, off=off, **k: v.quad(pts + off, *r, **k))
            f.draw(Moved, {"head": [-8, 0, 0]})
        P.build(e, t, v.eye).draw(v); return v.image()
    view_eye = lambda v, off: v.eye - off
    if "fx" in want:
        tiles = [(f"{l}, tick {t} of {e.DURATION}, {n}", frame(t, s, 640, 500)) for n, s in (("dusk", P.DUSK), ("daylight", P.DAY)) for t, l in zip(e.MOMENTS, ("gather", "act", "break apart"))]
        P.sheet(tiles, 3, e.__doc__.strip(), f"Peak {peak[0]} quads of {CAP}. The three others are stand-in allies.").save(os.path.join(OUT, f"fx_{NAME}.png")); print("wrote sheet", flush=True)
    if "gif" in want:
        F = [frame(t, P.DUSK, 560, 440) for t in range(0, e.DURATION + 1, 2)]; m = Image.new("RGB", (560 * 3, 440 * 2)); [m.paste(F[k], (i % 3 * 560, i // 3 * 440)) for i, k in enumerate((3, 8, 14, 19, 26, 30))]
        pal = m.quantize(255, method=1, dither=0); F = [f.quantize(palette=pal, dither=0) for f in F]     # one palette for the whole move: no colour jumps between frames
        F[0].save(os.path.join(OUT, f"fx_{NAME}.gif"), save_all=True, append_images=F[1:], duration=100, loop=0, optimize=True); print("wrote gif", len(F), flush=True)
