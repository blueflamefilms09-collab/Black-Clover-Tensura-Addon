#!/usr/bin/env python3
"""Six follower models redone in vanilla-mob style: few big boxes, 1 texel per model unit, pixel faces. Writes geo, texture, glow mask and animations NEXT TO THIS FILE (nothing goes into the mod);
then `node tools/blockbench/followers_v2/build.js` rebuilds each in Blockbench, saves the .bbmodel and exports the geo from the editor."""
import json, os, random, sys, zlib
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, "../../.."))
sys.path[:0] = [os.path.join(ROOT, "tools/creature_voxel")]
from build_parts import anims
from build_models import HEIGHT_PX, info

def rgb(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))
def box(bone, x, y, z, w, h, d, col, **art):
    """x = left edge, y = bottom, z = front edge (front is -z). art: front/top/side/back = list of pixel rows, top row first."""
    return dict(bone=bone, o=(x, y, z), s=(w, h, d), col=col, art=art)
def pair(bone, x, y, z, w, h, d, col, **art):
    m = {k: [r[::-1] for r in v] for k, v in art.items()}
    return [box(bone + "_r", x, y, z, w, h, d, col, **art), box(bone + "_l", -x - w, y, z, w, h, d, col, **m)]

M = {}   # id -> (palette, glowing letters, parts)
def mouse():
    B, D, C, P = "a3582f", "7c3d22", "f3d5a4", "f18c8a"
    pal = dict(b=B, d=D, c=C, p=P, k="23100a", y="ffcd19", w="fff3d8", o="bd6c3d")
    face = ["dddooooddd", "bddboobddb", "bbbbbbbbbb", "bkkbbbbkkb", "bkybbbbykb", "cyycccccyc", "cccckkcccc", "bcccccccb b".replace(" ", "")]
    face = [r[:10] for r in face]
    ear = ["dddd d".replace(" ", ""), "dpppd", "dpppd", "dpppd", "ddddd"]
    return pal, "y", [
        box("head", -5, 7, -4, 10, 8, 7, B, front=face, top=["bbbbddbbbb"] * 3 + ["bbbbbbbbbb"] * 4),
        box("head", -3, 7, -6, 6, 3, 2, C, front=["cckkcc", "ccppcc", "cwccwc"]),
        *[dict(p, bone="ear_" + p["bone"][-1]) for p in pair("e", -8, 12, -2, 5, 5, 1, D, front=ear)],
        box("body", -3, 1, -2, 6, 6, 4, B, front=["bbccbb", "bccccb", "bccccb", "bccccb", "bccccb", "bbccbb"]),
        *pair("arm", -4, 3, -3, 1, 3, 2, B, front=["b", "b", "c"]),
        *pair("leg", -3, 0, -3, 2, 1, 4, P),
        box("tail1", -1, 1, 2, 2, 1, 4, P), box("tail2", 1, 1, 5, 4, 1, 1, P), box("tail3", 4, 1, 3, 1, 1, 2, P)]
def denka():
    G, D, L = "8cbd3f", "3c6b2e", "eeff1e"
    pal = dict(g=G, d=D, y=L, c="f3ecc5", k="14220f", l="b5dc62", t="1d423b")
    head = ["llllllll", "gggggggg", "dyygggyyd"[:8], "dyygggyd", "dyyggyyd", "ggggggg g".replace(" ", ""), "gccccccg", "gcckkccg"]
    head = ["llllllll", "gggggggg", "gddggddg", "dyydddyy"[:8], "dyydgdyy"[:8], "gddggddg", "gccccccg", "ccckkccc"]
    wing = ["gglg"] * 0
    return pal, "y", [
        box("head", -4, 5, -8, 8, 8, 6, G, front=head, side=["llllll", "gggggg", "dddggg", "yydggg", "yydggg", "dddggg", "gggccc", "gggccc"]),
        *pair("crest", -3, 13, -7, 1, 4, 1, "1d423b"), *pair("crest", -4, 16, -7, 1, 3, 1, "639324"), *pair("crest", -5, 18, -8, 2, 2, 2, L),
        box("body", -3, 4, -2, 6, 4, 5, D, side=["ddddd", "ggggg", "ccccc", "ccccc"]),
        box("body", -3, 4, 3, 6, 4, 7, G, side=["llllyyl", "llyyggg", "yyggggg", "ggdgdgd"], top=["lylly" + "l"] * 7),
        box("body", -2, 8, -1, 4, 1, 10, "b5dc62", top=["llly"] * 2 + ["llyl"] * 3 + ["lyll"] * 3 + ["ylll"] * 2),
        *pair("leg1", -5, 0, -4, 2, 5, 2, G, front=["gg", "gg", "gg", "dd", "cc"]),
        *pair("leg2", -5, 3, 3, 2, 8, 3, G, side=["lll", "lgg", "lgg", "ggg", "ggg", "ggd", "gdd", "ddd"]),
        *pair("leg3", -6, 0, 6, 1, 7, 1, D), *pair("leg3", -7, 0, 4, 2, 1, 3, "f3ecc5")]
def hopper():
    T, D, L = "268b72", "1d5850", "bcea4a"
    pal = dict(t=T, d=D, l=L, g="55a43e", c="e6ddbc", k="0c1a18", y="eeff1e", w="ffffff")
    face = ["tttttttttt", "tttttttttt", "tkttttttkt", "yyttttttyy", "yyccccccyy", "cccccccccc", "ccddddddcc"]
    eye = ["kkkk", "kyyk", "kywk", "kkkk"]
    return pal, "y", [
        box("head", -5, 4, -7, 10, 7, 5, T, front=face),
        *pair("eye", -6, 9, -6, 4, 4, 4, "0c1a18", front=eye, side=eye, top=["kkkk", "kggk", "kggk", "kkkk"]),
        *pair("crest", -2, 11, -6, 1, 4, 1, T), *pair("crest", -3, 15, -6, 2, 2, 2, L),
        box("body", -4, 3, -2, 8, 4, 9, D, side=["ttttttttt", "ddddddddd", "ccccccccc", "ccccccccc"]),
        box("body", -5, 7, -2, 10, 2, 11, "55a43e", top=["gglggggl" + "gg"] * 11, side=["lllllllllll", "ggggggggggg"]),
        box("body", -3, 9, -1, 6, 2, 9, L, top=["llggll"] * 9, side=["lllllllll", "lgggggggl"]),
        box("body", -1, 11, 0, 2, 1, 7, L),
        *pair("leg1", -5, 0, -5, 2, 5, 2, D, front=["tt", "dd", "dd", "dd", "ll"]),
        *pair("leg2", -8, 3, 2, 3, 6, 4, "55a43e", side=["llll", "llgg", "lggg", "gggg", "gggg", "gggg"]),
        *pair("leg2", -8, 0, 3, 2, 3, 2, D), *pair("leg2", -9, 0, 1, 3, 1, 4, L)]
def amaebi():
    R, D, P = "f96b65", "aa2d49", "f9b5b9"
    pal = dict(r=R, d=D, p=P, k="1a1024", c="27f8ff", w="ffffff", n="2b334b")
    eye = ["nnn", "nwc", "ncc"]
    band = ["rrrrr", "rrrrr"]
    return pal, "c", [
        box("head", -4, 4, -8, 8, 7, 6, R, front=["prrrrrrr", "pprrrrrr", "rrrrrrrr", "rkrrrrkr", "rkrrrrkr", "ddrkkrdd", "pppppppp"], top=["rrrrrrrr"] * 3 + ["prrrrrrp"] * 3),
        *pair("eye", -3, 11, -8, 1, 2, 1, R), *pair("eye", -4, 13, -9, 3, 3, 3, "2b334b", front=eye, side=eye),
        *pair("crest", -5, 9, -10, 1, 1, 3, P), *pair("crest", -7, 10, -11, 2, 1, 1, P), *pair("crest", -7, 11, -13, 1, 1, 3, P), *pair("crest", -9, 12, -13, 2, 1, 1, P),
        box("body", -3, 4, -2, 6, 6, 3, D, top=["dddddd", "dddddd", "pppppp"]), box("body", -3, 4, 1, 6, 5, 3, R, top=["rrrrrr", "rrrrrr", "pppppp"]),
        box("tail1", -2, 4, 4, 4, 4, 3, D), box("tail2", -2, 4, 7, 4, 2, 2, R), box("tail2", -4, 4, 9, 8, 1, 3, P, top=["prrrrrrp", "pprrrrpp", "pp.pp.pp"]),
        box("body", -2, 3, -6, 4, 1, 9, P),
        *pair("leg1", -5, 0, -6, 1, 5, 1, R), *pair("leg1", -6, 0, -7, 2, 1, 2, R), *pair("leg2", -5, 0, -2, 1, 5, 1, R), *pair("leg2", -6, 0, -3, 2, 1, 2, R), *pair("leg3", -5, 0, 2, 1, 5, 1, R), *pair("leg3", -6, 0, 1, 2, 1, 2, R)]
def chappy():
    R, B, C = "c12728", "224382", "46dcc8"
    pal = dict(r=R, l="ee3d3e", d="8f1a1e", b=B, c=C, w="f4e4c6", y="ffde39", k="33333b", s="55555f", n="14101a")
    face = ["llrrrll", "rrrrrrr", "wwrrrww", "wyrrryw", "wnrrrnw", "wwrrrww", "dwrrrwd"]
    side = ["llrrrr", "rrrrrr", "wwwrrr", "wywrrr", "wnwrrr", "wwwrrr", "dddddd"]
    return pal, "y", [
        box("head", -4, 10, -4, 7 + 1, 7, 6, R, front=[r[:4] + r[3] + r[4:] for r in face], side=side),
        box("head", -2, 11, -7, 4, 4, 3, "33333b", front=["kssk", "kkkk", "kkkk", "nkkn"], side=["skk", "kkk", "kkk", "nnk"]), box("head", -1, 9, -7, 2, 2, 2, "33333b"),
        box("crest", -2, 17, -2, 1, 3, 2, "ffde39"), box("crest", 1, 17, 0, 1, 4, 2, "ffde39"), box("crest", -1, 17, -1, 2, 1, 4, R),
        box("body", -3, 2, -3, 6, 8, 5, R, front=["rrrrrr", "rllllr", "rllllr", "rllllr", "rllllr", "rrrrrr", "drrrrd", "ddrrdd"]),
        *pair("wing_arm", -5, 3, -2, 2, 7, 5, B, side=["bbbbb", "bbbbb", "bbbbb", "cbbbb", "ccbbb", "cccbb", ".cccc"], front=["bb"] * 4 + ["cc"] * 3),
        box("tail1", -2, 2, 2, 4, 3, 3, B), box("tail2", -1, 1, 5, 2, 2, 4, "2f6fd8"), box("tail2", -1, 0, 8, 2, 2, 4, "3497e0"),
        *pair("leg", -3, 0, -2, 2, 2, 2, "33333b"), *pair("leg", -3, 0, -4, 2, 1, 2, "55555f")]
def jack():
    O, D, V = "f1661b", "ae420d", "3a1e42"
    pal = dict(o=O, d=D, l="f9924a", g="62a03a", v=V, p="5a3265", u="74447f", e="78ffcf", k="1e0f08", t="7c4a2c")
    face = ["olodooodolo", "odedddddedo", "oeeeodoeeeo", "eeeeeoeeeee", "odoooooooodo"[:11], "oeoeoeoeoeo", "oeeeeeeeeeo", "odeoeoeoedo", "oodoooooodo"[:11]]
    face = ["ooollllooooo"[:12], "olodooooodlo", "oddeodddoedo", "oeeeooooeeeo", "eeeeeooeeeee", "oodooooooodo", "oeooeooeooeo", "oeeeeeeeeeeo", "ooeoeeeeoeoo", "dddddddddddd"]
    rib = ["oodoooodooooo"[:11]] * 10
    ribs = ["looddooddool"] + ["oooddooddooo"] * 8 + ["dddddddddddd"]
    top = ["ooddlllldd oo".replace(" ", "")[:12]] * 11
    return pal, "e", [
        box("head", -6, 9, -6, 12, 10, 11, O, front=face, side=[r[:11] for r in ribs], back=ribs, top=[r[:12] for r in top]),
        box("crest", -1, 19, -1, 2, 3, 2, "62a03a"), box("crest", 1, 21, -1, 3, 1, 2, "62a03a"), box("crest", 3, 20, -1, 1, 1, 2, "62a03a"),
        box("body", -4, 3, -3, 8, 6, 5, V, front=["ppvvvvpp", "vvveevvv", "vpveevpv", "vpvvvvpv", "puvvvvup", "puvpvvup"]),
        box("body", -5, 8, -4, 10, 1, 7, "5a3265"),
        *pair("arm", -8, 6, -1, 4, 1, 1, "7c4a2c"), *pair("arm", -9, 7, -1, 1, 2, 1, "7c4a2c"), *pair("arm", -9, 4, -1, 1, 2, 1, "7c4a2c"),
        *pair("leg", -3, 0, -3, 2, 3, 4, "5a3265", front=["vv", "pp", "uu"])]
M.update(mousey=mouse, denka=denka, hopper=hopper, amaebi=amaebi, chappy=chappy, jack=jack)

def build(cid):
    pal, glows, parts = M[cid](); rnd = random.Random(zlib.crc32(cid.encode())); AW = 128
    tex = Image.new("RGBA", (AW, 256)); gm = Image.new("RGBA", (AW, 256)); x = y = row = 0; bones = {}
    for p in parts:
        w, h, d = p["s"]; a = p["art"]; uv = {}
        for face, (fw, fh, key) in dict(north=(w, h, "front"), south=(w, h, "back"), east=(d, h, "side"), west=(d, h, "side"), up=(w, d, "top"), down=(w, d, "bottom")).items():
            if x + fw > AW: x, y, row = 0, y + row, 0
            art = a.get(key)
            for j in range(fh):
                for i in range(fw):
                    ii = fw - 1 - i if face == "west" else i                # side art is drawn head-to-the-right on both flanks
                    ch = art[j][ii] if art and j < len(art) and ii < len(art[j]) else "."
                    c = rgb(pal[ch]) if ch != "." else rgb(p["col"])
                    k = 1.0 if ch in glows else (0.93, 0.97, 1.0, 1.0, 1.05)[rnd.randrange(5)]
                    if ch == "." and face != "up" and fh > 2 and j == fh - 1: k *= 0.88   # vanilla-like shade line at the foot of a face
                    px = tuple(min(255, int(v * k)) for v in c) + (255,); tex.putpixel((x + i, y + j), px)
                    if ch in glows or (p["col"] == pal.get(glows) and ch == "."): gm.putpixel((x + i, y + j), px)
            uv[face] = {"uv": [x, y], "uv_size": [fw, fh]}; x += fw; row = max(row, fh)
        bones.setdefault(p["bone"], []).append({"origin": list(p["o"]), "size": list(p["s"]), "uv": uv})
    H = 64
    while H < y + row: H *= 2
    tex = tex.crop((0, 0, AW, H)); gm = gm.crop((0, 0, AW, H))
    if gm.getbbox() is None: gm.putpixel((AW - 1, H - 1), (0, 0, 0, 4))
    out = [{"name": "root", "pivot": [0, 0, 0]}]
    for n, cubes in sorted(bones.items(), key=lambda kv: kv[0] != "body"):
        lo = [min(c["origin"][i] for c in cubes) for i in range(3)]; hi = [max(c["origin"][i] + c["size"][i] for c in cubes) for i in range(3)]; mid = [(l + h) / 2 for l, h in zip(lo, hi)]
        pv = [mid[0], hi[1], mid[2]] if n.startswith(("leg", "arm", "wing")) else [mid[0], lo[1], lo[2]] if n.startswith("tail") else [mid[0], lo[1], mid[2]]
        parent = "head" if n.startswith(("ear", "eye", "crest")) and "head" in bones else {"tail2": "tail1", "tail3": "tail2"}.get(n, "root" if n == "body" or n.startswith("leg") else "body" if "body" in bones else "root")
        out.append({"name": n, "pivot": pv, "parent": parent, "cubes": cubes})
    done = ["root"]
    while len(done) < len(out): done += [b["name"] for b in out if b.get("parent") in done and b["name"] not in done]
    out.sort(key=lambda b: done.index(b["name"]))
    k = HEIGHT_PX[info(cid)[0]] / max(c["origin"][1] + c["size"][1] for b in out for c in b.get("cubes", []))      # as tall as its rank, like the other followers
    for b in out:
        b["pivot"] = [round(v * k, 3) for v in b["pivot"]]
        for c in b.get("cubes", []): c["origin"] = [round(v * k, 3) for v in c["origin"]]; c["size"] = [round(v * k, 3) for v in c["size"]]
    geo = {"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry.summon_" + cid, "texture_width": AW, "texture_height": H, "visible_bounds_width": 4, "visible_bounds_height": 4, "visible_bounds_offset": [0, 1, 0]}, "bones": out}]}
    f = lambda s: os.path.join(HERE, "summon_" + cid + s)
    json.dump(geo, open(f(".geo.json"), "w"), separators=(",", ":")); json.dump(anims(cid, [b["name"] for b in out[1:]]), open(f(".animation.json"), "w"), separators=(",", ":"))
    tex.save(f(".png")); gm.save(f("_glowmask.png")); print(cid, sum(len(v) for v in bones.values()), "boxes")

if __name__ == "__main__":
    for c in sys.argv[1:] or M: build(c)
