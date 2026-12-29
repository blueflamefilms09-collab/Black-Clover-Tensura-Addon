"""python3 -B tools/armour/older/robes.py squads|heroes|kingdoms <out.jpg>: every robe on the plain player: front, back, and with the hood up where the robe has one."""
import sys, tempfile
from concurrent.futures import ProcessPoolExecutor
from kit import *
import kingdoms, squads
from skin_render import draw, geo_quads, skin_quads
from PIL import Image, ImageDraw
W, H = 230, 440 if "kingdoms" in sys.argv else 400


def one(job):
    kind, i = job; name, title, make, up = getattr(kingdoms if kind == "kingdoms" else squads, kind.upper())[i]; from make_player import player
    skin, d = skin_quads(player()), tempfile.mkdtemp(); o = Image.new("RGB", (3 * W, H + 20), (18, 18, 24)); ImageDraw.Draw(o).text((6, 5), title, fill=(240, 220, 150))
    def view(a, k, yaw): a.save(os.path.join(d, name)); o.paste(draw(skin + geo_quads(os.path.join(d, name + ".geo.json"), a.img), yaw, 10, 10, (W / 10, H / 10), (0, 18.5 if kind == "kingdoms" else 16.5, 0)), (k * W, 20))
    a = make(); view(a, 0, 28); view(a, 1, 205)
    if up: a.cubes["armorHoodDown"].clear(); hood(a, *up); view(a, 2, 28)
    else: view(a, 2, 90)
    return o


if __name__ == "__main__":
    n = len(getattr(kingdoms if sys.argv[1] == "kingdoms" else squads, sys.argv[1].upper()))
    with ProcessPoolExecutor(4) as x: ims = list(x.map(one, [(sys.argv[1], i) for i in range(n)]))
    c = 3; w, h = ims[0].size; o = Image.new("RGB", (c * (w + 10), (n + c - 1) // c * (h + 8)), (18, 18, 24))
    for i, m in enumerate(ims): o.paste(m, (i % c * (w + 10), i // c * (h + 8)))
    o.save(sys.argv[2], quality=90)
