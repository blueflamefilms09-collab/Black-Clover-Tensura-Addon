"""Bakes the approved hairstyles, outfits and daemon wings into the mod's assets. Colours a player can choose are written as key pixels (material * 8 + step, 0, 255);
AvatarLooks.paint turns them into the avatar's own skin, hair, eyes and cloth colours when the game puts a look together."""
import json, os, sys
import numpy as np
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
import make_styles as S, make_classes as C, make_classes2 as C2, make_sorcerers as C3, make_classes3 as C4, make_classes4 as C5, make_hair2 as H2, make_hair3 as H3, make_wings as W
from make_styles import *
sys.path.insert(0, os.path.join(D, "..", "..", "..", "..", "tools", "npc_redo")); from to_game import convert      # preview signs <-> the game's: the game tilts the other way about x and z
A = os.path.join(D, "..", "..", "..", "..", "src", "main", "resources", "assets", "anime_multiverse")
SKIN, GEO, TEX = (os.path.join(A, *p) for p in (("textures", "entity", "avatar"), ("geo", "entity"), ("textures", "entity")))
SKINM, HAIR, MAIN, TRIM, SHAVED, EYES, BLUSH = range(7)
key = lambda m: [(m * 8 + l, 0, 255) for l in range(5)]
hx = lambda m, l: "#%02x00ff" % (m * 8 + l)
fname = lambda n: n.lower().replace(" ", "_").replace("-", "_")

LINE, BAND = 29.4, (28.4, 31.3)                            # where every closed hat ends, and the ring a circlet needs free

def span(c):
    """The lowest and highest corner of a cube as it is drawn: (x, y, z) each."""
    from skin_render import faces, rot
    P = np.array([p + i * U + j * V for p, U, V, _ in faces(c["origin"], c["size"], c.get("inflate", 0)).values() for i in (0, 1) for j in (0, 1)])
    if c.get("rotation"): pv = np.array(c["pivot"], float); P = (rot(c["rotation"]) @ (P - pv).T).T + pv
    return P.min(0), P.max(0)

def shorten(c, ok, top):
    """The cube with whole rows taken off its top (or bottom) until it is ok, or None when hardly anything is left. Box UV: the rows that stay keep their pixels."""
    for n in range(int(c["size"][1])):
        h = c["size"][1] - n; q = dict(c, size=[c["size"][0], h, c["size"][2]]) | ({"uv": [c["uv"][0], c["uv"][1] + n]} if top else {"origin": [c["origin"][0], c["origin"][1] + n, c["origin"][2]]})
        if ok(q): return q if n == 0 or h >= 2 else None
def snug(cubes):
    """A tail that lost its tie to the hat moves up against the head."""
    back = [c for c in cubes if span(c)[0][2] > 4.55]; gap = min((span(c)[0][2] for c in back), default=0) - 4.45
    if gap <= .2: return cubes
    move = lambda c: dict(c, origin=[c["origin"][0], c["origin"][1], c["origin"][2] - gap]) | ({"pivot": [c["pivot"][0], c["pivot"][1], c["pivot"][2] - gap]} if "pivot" in c else {})
    return [move(c) if c in back else c for c in cubes]
def under_hat(cubes): return snug([q for c in cubes if (q := shorten(c, lambda c: span(c)[1][1] <= LINE + .15, True))])
def under_band(cubes):
    def free(c): lo, hi = span(c); return lo[1] >= BAND[1] - .3 or hi[1] <= BAND[0] + .15 or lo[2] > 5.1
    out = []
    for c in cubes:
        both = [q for q in (shorten(c, free, True), shorten(c, free, False)) if q]
        if both: out.append(max(both, key=lambda q: q["size"][1]))
    return snug(out)

def parts(a, stem):
    """Parts file; tall flat cloth on the back goes to its own bone, so the game can lift it as the avatar walks. Headgear becomes a file of its own (any hat goes with any outfit);
    a hairstyle also gets the bones head_hat and head_band: the same hair, cut to fit under a hat or round a circlet."""
    os.chdir(GEO); a.save(stem, kit=True); os.replace(stem + ".png", os.path.join(TEX, stem + ".png"))
    d = json.load(open(stem + ".geo.json")); g = d["minecraft:geometry"][0]; bones = g["bones"]; head = next((b for b in bones if b["name"] == "x_head"), None)
    if "_cut_" in stem and head: bones += [{"name": n, "pivot": head["pivot"], "cubes": f(head["cubes"])} for n, f in (("head_hat", under_hat), ("head_band", under_band))]; bones[:] = [b for b in bones if b["cubes"]]
    elif head:
        bones.remove(head); hat = stem.replace("_wear_", "_hat_"); img = Image.open(os.path.join(TEX, stem + ".png")); own = Image.new("RGBA", img.size)
        for c in head["cubes"]: u, v = c["uv"]; w, h, z = c["size"]; at = (u, v, u + 2 * (w + z), v + h + z); own.paste(img.crop(at), at[:2]); img.paste((0, 0, 0, 0), at)
        img.save(os.path.join(TEX, stem + ".png")); own.save(os.path.join(TEX, hat + ".png")); low = min(span(c)[0][1] for c in head["cubes"]); print("  hat, lowest", round(low, 1))
        json.dump(dict(d, **{"minecraft:geometry": [dict(g, description=dict(g["description"], identifier="geometry." + hat), bones=[head])]}), open(hat + ".geo.json", "w"), separators=(",", ":")); convert(hat + ".geo.json", hat + ".geo.json")
    for b in bones:
        if b["name"] != "x_body": continue
        away = lambda c: (lambda m: abs(m[0]) >= 6.5 or m[1] >= 27)([c["origin"][i] + c["size"][i] / 2 for i in (0, 1)])
        loose = [c for c in b["cubes"] if away(c)] if "sorcerer_" in stem + "_" and not stem.endswith("wear_sorcerer") else []      # what floats round a sorcerer turns on a bone of its own
        if loose: b["cubes"] = [c for c in b["cubes"] if c not in loose]; bones.append({"name": "float_body", "pivot": [0, 24, 0], "cubes": loose}); print("  floating", len(loose))
        cape = [c for c in b["cubes"] if c["origin"][2] >= 2.5 and c["size"][1] >= 8 and c["size"][2] == 1 and c["size"][0] > 2 and c["size"][0] != c["size"][1]]     # a round shield stays put
        if cape: b["cubes"] = [c for c in b["cubes"] if c not in cape]; bones.append({"name": "sway_body", "pivot": [0, 23, 2.5], "cubes": cape})
    json.dump(d, open(stem + ".geo.json", "w"), separators=(",", ":")); convert(stem + ".geo.json", stem + ".geo.json")

def slim(img):
    """The same skin for 3 pixel arms: one middle column of each arm face is left out."""
    from skin_kit import face_rects, BASE, OVER, SIZE
    out = img.copy()
    for at in (BASE, OVER):
        for p in ("arm_r", "arm_l"):
            u, v = at[p]; out.paste((0, 0, 0, 0), (u, v, u + 16, v + 16)); a, b = face_rects(u, v, (4, 12, 4)), face_rects(u, v, (3, 12, 4))
            for f in a:
                x, y, w, h = a[f]; X, Y, nw, _ = b[f]; keep = [c for c in range(w) if nw == w or c != (1 if p == "arm_r" else 2)]
                for n, c in enumerate(keep): out.paste(img.crop((x + c, y, x + c + 1, y + h)), (X + n, Y))
    return out

for n, f, cols in [o for o in S.OUTFITS if o[1]] + [("Wizard" if g[0] == "Mage" else g[0], g[1], g[2]) for g in C.GROUP1 + C2.GROUP2 + C3.TYPES + C4.GROUP3 + C5.GROUP4]:
    s = base(cols, HUMAN, "#6a4630", "folgen", ("#1f4f8a", "#5b9ad9")); s.mats.update(s=key(SKINM), m=key(MAIN), a=key(TRIM), w=ramp("#e2ddcf", .8))
    a = f(s); s.img.paste((0, 0, 0, 0), (0, 0, 64, 16)); stem = fname(n)
    s.img.save(os.path.join(SKIN, f"wear_{stem}.png")); slim(s.img).save(os.path.join(SKIN, f"wear_{stem}_slim.png"))
    if a: parts(a, f"pmx_avatar_wear_{stem}")
    print(n, cols[0], cols[2], "boxes", sum(map(len, a.cubes.values())) if a else 0)

for n, head, extra in list(S.HAIRS) + [(g[0], g[1], g[2]) for g in H2.GROUP1 + H3.GROUP2]:
    s = Skin({"s": key(SKINM), "h": key(HAIR), "u": key(SHAVED), "k": ramp("#2b2a35", 1.1)}); paint_head(s, head, hx(EYES, 0), hx(EYES, 1), "#33303c", "#b4b6c6")
    odd = (8, 0, 229)                                     # paint_head mixes the blush from the skin colour, here from a key
    for x in range(64):
        for y in range(16):
            if s.img.getpixel((x, y))[:3] == odd: s.img.putpixel((x, y), (BLUSH * 8, 0, 255, 255))
    stem = fname(n); s.img.save(os.path.join(SKIN, f"cut_{stem}.png")); a = extra(s) if extra else None
    if a: parts(a, f"pmx_avatar_cut_{stem}")
    print(n, "boxes", sum(map(len, a.cubes.values())) if a else 0)
W.IMG.save(os.path.join(SKIN, "daemon_wings.png")); print({k: v for k, v in W.AT.items()})

# the races' own horns, ears and crests: what would stand through a hat is left out under one
import glob
for f in glob.glob(os.path.join(GEO, "pmx_avatar_*.geo.json")):
    if any(k in f for k in ("_cut_", "_wear_", "_hat_")): continue
    convert(f, f); d = json.load(open(f)); bones = d["minecraft:geometry"][0]["bones"]; head = next((b for b in bones if b["name"] == "x_head"), None); bones[:] = [b for b in bones if b["name"] != "head_hat"]
    keep = [c for c in head["cubes"] if span(c)[1][1] <= LINE + .3] if head else []
    if keep: bones.append({"name": "head_hat", "pivot": head["pivot"], "cubes": keep})
    json.dump(d, open(f, "w"), separators=(",", ":")); convert(f, f)

import bake_sway as J, make_hair_sway as H
for n, (_, strands) in H.STYLES.items(): J.joints(fname(n), strands, H.RIDES.get(n, {}))
