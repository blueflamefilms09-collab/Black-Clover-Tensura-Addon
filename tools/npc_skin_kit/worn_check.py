"""Does a worn relic or armour piece FIT the body? Fails clipping, flat gloves, crooked hats. Needs pillow + numpy.
  python worn_check.py piece.geo.json piece.png --kind glove|hat|crown|floating|armour [--slim]      exit code 1 = FAIL
How: the body is painted pink and the piece grey, then both are looked at from all sides. Pink specks inside grey = the body pokes through."""
import argparse, json, os, sys
import numpy as np
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from skin_render import skin_quads, geo_quads, draw
PINK, S, SIZE = (255, 0, 255), 8, (30, 44)

def body(slim):
    i = Image.new("RGBA", (64, 64), (*PINK, 255))                         # overlay filled too: hair and sleeves must fit under the piece
    if slim:
        for x, y in ((54, 20), (54, 36), (46, 52), (62, 52)): i.paste((0, 0, 0, 0), (x, y, x + 2, y + 12))
    return skin_quads(i, slim)
def look(q, yaw, pitch, c=(0, 22, 0)):
    a = np.asarray(draw(q, yaw, pitch, S, SIZE, c, bg=(0, 0, 0))).astype(int); pink = (a[..., 0] > 60) & (a[..., 1] < 12) & (a[..., 2] > 60); return pink, (a.sum(-1) > 0) & ~pink
def specks(pink, grey, rows=None):
    """areas of pink that are completely surrounded by the piece (no way to the outside, no way to the open body)"""
    H, W = pink.shape; seen = np.zeros_like(pink); out = []
    for y, x in zip(*np.nonzero(pink)):
        if seen[y, x] or rows and y < rows: continue
        st, n, edge = [(y, x)], 0, False; seen[y, x] = True
        while st:
            j, i = st.pop(); n += 1
            for b, a in ((j + 1, i), (j - 1, i), (j, i + 1), (j, i - 1)):
                if not (0 <= b < H and 0 <= a < W): edge = True; continue
                if pink[b, a]: 
                    if not seen[b, a]: seen[b, a] = True; st.append((b, a))
                elif not grey[b, a]: edge = True
        if not edge and n / S / S < 6: out.append(round(n / S / S, 2))     # size in skin pixels
    return out
def check(geo, png, kind, slim=False):
    F, g = [], json.load(open(geo, encoding="utf8"))["minecraft:geometry"][0]; tex = Image.open(png).convert("RGBA"); k = tex.width / g["description"]["texture_width"]
    if k != 1: F.append(f"{k} texels per unit, the skin has 1")
    a = np.asarray(tex).copy(); a[..., :3] = 150; q = geo_quads(geo, Image.fromarray(a)); b = body(slim)
    # 1. body poking through
    worst = {}
    for yaw in range(0, 360, 45):
        for pitch in (5,) if kind == "crown" else (-35, 5, 40):
            s = [x for x in specks(*look(b + q, yaw, pitch), rows=int(SIZE[1] * S / 2 - 9.7 * S) if kind == "crown" and pitch == 5 else None) if x > .12]      # hair may show through the open top of a crown
            if s: worst[(yaw, pitch)] = s
    if worst and kind != "armour": v = max(worst, key=lambda t: sum(worst[t])); F.append(f"the body pokes through from {len(worst)} views, worst at yaw {v[0]} pitch {v[1]}: {worst[v][:5]} skin pixels")
    # 2. flickering: a face on the same plane as skin or overlay
    for p, U, V, N, t, uv in q:
        ax = int(np.argmax(abs(N)))
        if abs(N[ax]) < .999: continue
        for bp, bU, bV, bN, *_ in b:
            if abs(bN[ax]) > .999 and N[ax] * bN[ax] > 0 and abs(bp[ax] - p[ax]) < .04:
                o = [x for x in range(3) if x != ax]; lo = lambda P, A, B: np.minimum.reduce([P, P + A, P + B, P + A + B]); hi = lambda P, A, B: np.maximum.reduce([P, P + A, P + B, P + A + B])
                if all(min(hi(p, U, V)[x], hi(bp, bU, bV)[x]) - max(lo(p, U, V)[x], lo(bp, bU, bV)[x]) > .3 for x in o): F.append(f"a face lies exactly on the body at {'xyz'[ax]}={p[ax]:.2f}: it will flicker"); break
    F = list(dict.fromkeys(F)); P = [np.array([p + i * U + j * V for i in (0, 1) for j in (0, 1)]) for p, U, V, *_ in q]; pts = np.concatenate(P); lo, hi = pts.min(0), pts.max(0)
    # 3. shape of its kind
    if kind == "glove":
        mid = (lo[0] + hi[0]) / 2; left = mid > 2                                         # worn on the left hand: same test, mirrored
        for side, yaw in (("front", 0), ("outer side", -90 if left else 90), ("back", 180)):
            m = look(b + q, yaw, 0)[1]; Y = lambda y: int(SIZE[1] * S / 2 - (y - 22) * S); n = 3 if slim else 4; cols = (-2, 2) if abs(yaw) == 90 else (4, 4 + n) if (yaw == 0) == left and abs(mid) > 2 else (-4 - n, -4)      # a pair: either arm will do
            xs = [int(SIZE[0] * S / 2 + v * S) for v in cols]; c = m[Y(15):Y(12.1), xs[0]:xs[1]].mean()
            if c < .85: F.append(f"{side} of the hand only {c:.0%} covered: a glove goes round the hand on all sides")
        if lo[1] > 11.9: F.append("no finger or bottom part below the hand (y < 11.9)")
    if kind in ("hat", "crown", "floating") and abs(lo[0] + hi[0]) > 2: F.append(f"not centred on the head: x from {lo[0]:.1f} to {hi[0]:.1f}")
    if kind in ("hat", "crown") and (hi[0] - lo[0] < 9.1 or hi[2] - lo[2] < 9.1): F.append("narrower than 9.1: hair (the hat layer, 9 wide) sticks out of it")
    if kind == "floating" and lo[1] < 33.5: F.append(f"lowest point y {lo[1]:.1f}: a floating crown starts at 33.5 or higher, 1 px above the hair")
    if kind == "crown" and not 28 <= lo[1] <= 32.4: F.append(f"a sitting crown starts between y 28 and 32.4, this one at {lo[1]:.1f}")
    return F
if __name__ == "__main__":
    ap = argparse.ArgumentParser(); ap.add_argument("geo"); ap.add_argument("png"); ap.add_argument("--kind", required=True, choices=["glove", "hat", "crown", "floating", "armour"]); ap.add_argument("--slim", action="store_true"); a = ap.parse_args()
    F = check(a.geo, a.png, a.kind, a.slim); print("FAIL" if F else "ok  ", a.geo, *(f"\n   FAIL {f}" for f in F)); sys.exit(bool(F))
