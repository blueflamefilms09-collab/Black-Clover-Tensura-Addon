"""Fail a bad NPC skin before it ships. Limits were measured on Tensura's 10 Otherworlders (see 01_SKINS.md section 3).
  python skin_check.py skin.png [more.png ...] [--geo part.geo.json part.png] [--no-hair] [--no-face]     exit code 1 = at least one FAIL"""
import sys, json, argparse
import numpy as np
from PIL import Image
from skin_kit import BASE, OVER, SIZE, face_rects
SIDES = ("right", "front", "left", "back")

def check(path, hair=True, face=True):
    i = Image.open(path).convert("RGBA"); F, W = [], []
    if i.size != (64, 64): return [f"size is {i.size}, must be 64x64: paint at 64, never upscale"], []
    a = np.asarray(i).astype(int); slim = bool((a[20:32, 54:56, 3] < 26).all()); sz = lambda p: (3, 12, 4) if slim and p[:3] == "arm" else SIZE[p]
    def cells(t, p, fs=SIDES): return [a[y:y + h, x:x + w] for f in fs for x, y, w, h in [face_rects(*t[p], sz(p))[f]]]
    hole = sum(int((c[..., 3] < 255).sum()) for p in BASE for c in cells(BASE, p, SIDES + ("top", "bottom")))
    if hole: F.append(f"{hole} see-through pixels on the base layer (the game draws them black or opaque)")
    n = len({tuple(q) for q in a.reshape(-1, 4) if q[3] > 25})
    if n > 128: F.append(f"{n} colours: that is a gradient or noise. Tensura uses 24-45 (116 at most)")
    elif n > 70: W.append(f"{n} colours, aim for 25-60")
    ds = [np.abs(c[:, 1:, :3] - c[:, :-1, :3]).sum(-1) for p in BASE for c in cells(BASE, p)]; d = np.concatenate([x.ravel() for x in ds]); t = float(((d > 0) & (d < 12)).mean())
    if t > .15: F.append(f"{t:.0%} of neighbouring pixels differ by an invisible step: smooth gradient/noise. Use flat steps of a 5-colour ramp")
    cov = lambda p: float(np.concatenate([(c[..., 3] > 25).ravel() for c in cells(OVER, p)]).mean()); h = cov("head"); body = {p: cov(p) for p in OVER if p != "head"}
    if hair and h < .10: F.append(f"hat layer {h:.0%} filled: the fringe and side locks must be on the hat layer")
    if face:
        f = a[8:16, 8:16].copy(); o = a[8:16, 40:48]; m = o[..., 3] > 25; f[m] = o[m]; lum = f[..., :3].mean(-1)
        side = lambda xs: max(lum[r, x] - lum[r - 2:r + 1, list(xs)].min() for r in (4, 5, 6) for x in xs)
        if min(side((0, 1, 2)), side((5, 6, 7))) < 60: F.append("no readable eyes: each eye is 2 wide, dark lash on top, white + iris under it, on face rows 3-6 (templates: heads.py)")
    fr = float((a[8:16, 40:48, 3] > 25).mean())
    if hair and fr > .85: F.append(f"hat layer covers {fr:.0%} of the face: cut the fringe into strands")
    if h > .85: F.append(f"hat layer {h:.0%} filled: that is a helmet box, cut strands out of it")
    full = [p for p, v in body.items() if v > .95]; 
    if len(full) >= 3: F.append(f"overlay 100% filled on {', '.join(full)}: nothing stands out when everything does. Only coats, trims, cuffs and boot tops go there")
    if max(body.values()) < .04: F.append("clothes overlay is empty: the outfit is printed flat on the body")
    same = [(np.abs(o[..., :3] - b[..., :3]).sum(-1) == 0) & (o[..., 3] > 25) for p in BASE for o, b in zip(cells(OVER, p), cells(BASE, p))]; tot = sum(int((o[..., 3] > 25).sum()) for p in BASE for o in cells(OVER, p))
    if tot and sum(int(s.sum()) for s in same) / tot > .5: W.append("over half of the overlay repeats the colour under it: shift it one ramp step so the layers separate")
    return F, W

def check_geo(geo, png):
    g = json.load(open(geo, encoding="utf8"))["minecraft:geometry"][0]; k = Image.open(png).width / g["description"]["texture_width"]; bad = set()
    for b in g["bones"]:
        for c in b.get("cubes", []):
            if isinstance(c["uv"], dict):
                for f, q in c["uv"].items():
                    w, h, d = c["size"]
                    for s, u in zip({"north": (w, h), "south": (w, h), "east": (d, h), "west": (d, h), "up": (w, d), "down": (w, d)}[f], q["uv_size"]):
                        if s >= 1 and not .6 <= abs(u) * k / s <= 1.5: bad.add(round(abs(u) * k / s, 1))
            elif k != 1: bad.add(k)
    return [f"pixel size does not match the skin: {sorted(bad)} texels per unit, must be 1"] if bad else []

if __name__ == "__main__":
    ap = argparse.ArgumentParser(); ap.add_argument("skins", nargs="*"); ap.add_argument("--geo", nargs=2, action="append", default=[]); ap.add_argument("--no-hair", action="store_true"); ap.add_argument("--no-face", action="store_true", help="masked or helmeted NPC"); a = ap.parse_args(); bad = 0
    for s in a.skins:
        F, W = check(s, not a.no_hair, not a.no_face); bad += bool(F); print("FAIL" if F else "ok  ", s, *(f"\n   FAIL {x}" for x in F), *(f"\n   warn {x}" for x in W))
    for g, t in a.geo: F = check_geo(g, t); bad += bool(F); print("FAIL" if F else "ok  ", g, *(f"\n   FAIL {x}" for x in F))
    sys.exit(bool(bad))
