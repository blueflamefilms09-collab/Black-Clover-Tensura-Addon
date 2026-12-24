"""Bakes the approved hairstyles, outfits and daemon wings into the mod's assets. Colours a player can choose are written as key pixels (material * 8 + step, 0, 255);
AvatarLooks.paint turns them into the avatar's own skin, hair, eyes and cloth colours when the game puts a look together."""
import json, os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
import make_styles as S, make_classes as C, make_hair2 as H2, make_wings as W
from make_styles import *
A = os.path.join(D, "..", "..", "..", "..", "src", "main", "resources", "assets", "anime_multiverse")
SKIN, GEO, TEX = (os.path.join(A, *p) for p in (("textures", "entity", "avatar"), ("geo", "entity"), ("textures", "entity")))
SKINM, HAIR, MAIN, TRIM, SHAVED, EYES, BLUSH = range(7)
key = lambda m: [(m * 8 + l, 0, 255) for l in range(5)]
hx = lambda m, l: "#%02x00ff" % (m * 8 + l)
fname = lambda n: n.lower().replace(" ", "_").replace("-", "_")

def parts(a, stem):
    """Parts file; tall flat cloth on the back goes to its own bone, so the game can lift it as the avatar walks."""
    os.chdir(GEO); a.save(stem, kit=True); os.replace(stem + ".png", os.path.join(TEX, stem + ".png"))
    d = json.load(open(stem + ".geo.json")); bones = d["minecraft:geometry"][0]["bones"]
    for b in bones:
        if b["name"] != "x_body": continue
        cape = [c for c in b["cubes"] if c["origin"][2] >= 2.5 and c["size"][1] >= 8 and c["size"][2] == 1]
        if cape: b["cubes"] = [c for c in b["cubes"] if c not in cape]; bones.append({"name": "sway_body", "pivot": [0, 23, 2.5], "cubes": cape})
    json.dump(d, open(stem + ".geo.json", "w"), separators=(",", ":"))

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

for n, f, cols in [o for o in S.OUTFITS if o[1]] + [("Wizard" if g[0] == "Mage" else g[0], g[1], g[2]) for g in C.GROUP1]:
    s = base(cols, HUMAN, "#6a4630", "folgen", ("#1f4f8a", "#5b9ad9")); s.mats.update(s=key(SKINM), m=key(MAIN), a=key(TRIM), w=ramp("#e2ddcf", .8))
    a = f(s); s.img.paste((0, 0, 0, 0), (0, 0, 64, 16)); stem = fname(n)
    s.img.save(os.path.join(SKIN, f"wear_{stem}.png")); slim(s.img).save(os.path.join(SKIN, f"wear_{stem}_slim.png"))
    if a: parts(a, f"pmx_avatar_wear_{stem}")
    print(n, cols[0], cols[2], "boxes", sum(map(len, a.cubes.values())) if a else 0)

for n, head, extra in list(S.HAIRS) + [(g[0], g[1], g[2]) for g in H2.GROUP1]:
    s = Skin({"s": key(SKINM), "h": key(HAIR), "u": key(SHAVED), "k": ramp("#2b2a35", 1.1)}); paint_head(s, head, hx(EYES, 0), hx(EYES, 1), "#33303c", "#b4b6c6")
    odd = (8, 0, 229)                                     # paint_head mixes the blush from the skin colour, here from a key
    for x in range(64):
        for y in range(16):
            if s.img.getpixel((x, y))[:3] == odd: s.img.putpixel((x, y), (BLUSH * 8, 0, 255, 255))
    stem = fname(n); s.img.save(os.path.join(SKIN, f"cut_{stem}.png")); a = extra(s) if extra else None
    if a: parts(a, f"pmx_avatar_cut_{stem}")
    print(n, "boxes", sum(map(len, a.cubes.values())) if a else 0)
W.IMG.save(os.path.join(SKIN, "daemon_wings.png")); print({k: v for k, v in W.AT.items()})
