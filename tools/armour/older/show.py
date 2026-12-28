"""python3 -B tools/armour/older/show.py <group> <out.jpg> [set ...]: left what players wear today, right the new look on the same plain player, front and back."""
import importlib, sys, tempfile
from concurrent.futures import ProcessPoolExecutor
from kit import *
sys.path[:0] = [os.path.join(R, "tools/relics"), os.path.join(R, "tools/npc_redo")]
from skin_render import draw, geo_quads, skin_quads
from PIL import Image, ImageDraw
W, H = 300, 440


def before(name):
    """The worn models of today (relic_worn/catalog.txt), or the flat armour picture for a set that has none."""
    import re, preview_worn as P
    cat = open(os.path.join(R, "src/main/resources/assets/anime_multiverse/relic_worn/catalog.txt")).read(); ps = []
    for e in ("", "_hood", "_leggings", "_boots"): m = re.search(rf"^item {name}{e} (.*)$", cat, re.M); ps += m[1].split() if m else []
    P.ZOOMS["armour"] = (-15, 15, -18, 26); P.VIEWS["f"] = (30, 10); P.VIEWS["b"] = (205, 10); pal = tuple(int(x, 16) for x in re.search(rf"^ipal {name} (.*)$", cat, re.M)[1].split())
    return P.sheet_for(P.parse_pieces(ps), pal, ["f", "b"], "armour", panel=(W, H))


def one(job):
    group, name = job; title, make = next((t, f) for n, t, f in importlib.import_module(group).SETS if n == name); from make_player import player
    a = make(); d = tempfile.mkdtemp(); a.save(os.path.join(d, name)); q = skin_quads(player()) + geo_quads(os.path.join(d, name + ".geo.json"), a.img)
    o = Image.new("RGB", (4 * W + 10, H + 24), (18, 18, 24)); o.paste(before(name), (0, 24))
    for k, yaw in enumerate((30, 205)): o.paste(draw(q, yaw, 10, 10, (W / 10, H / 10), (0, 19, 0)), ((k + 2) * W + 10, 24))
    ImageDraw.Draw(o).text((6, 7), f"{title}    TODAY  |  NEW    ({sum(len(c) for c in a.cubes.values())} boxes, sheet row {a.row[1] + a.row[2]})", fill=(240, 220, 150)); return o


if __name__ == "__main__":
    names = sys.argv[3:] or [n for n, _, _ in importlib.import_module(sys.argv[1]).SETS]
    with ProcessPoolExecutor(4) as x: ims = list(x.map(one, [(sys.argv[1], n) for n in names]))
    c = 2 if len(ims) > 1 else 1; w, h = ims[0].size; o = Image.new("RGB", (c * (w + 10), (len(ims) + c - 1) // c * (h + 8)), (18, 18, 24))
    for i, m in enumerate(ims): o.paste(m, (i % c * (w + 10), i // c * (h + 8)))
    o.save(sys.argv[2], quality=90)
