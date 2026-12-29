"""A player's own cloak (owner, 2026-12-28: "a way for players to make their own custom cloaks"). A design is a dict of choices; the parts are those of the squad robes (squads.py), so it fits the same way.
python3 -B tools/armour/older/cloak.py <out.jpg>: a few designs, front and back."""
import sys, tempfile, os
from kit import *
import squads
from squads import CLOTH, clothes, hood_down, mantle, pin
SHAPES = ("Short", "Long", "Two Points", "One Shoulder", "Fur Mantle", "Torn"); PATTERNS = ("Plain", "Woven", "Stripes", "Diamonds"); COLLARS = ("None", "Hood", "Fur Hood", "Fur Collar", "Scarf"); CLASPS = ("None", "Button", "Brooch", "Cords", "Rose")
DYES = {"white": "#e9ecec", "light_gray": "#9d9d97", "gray": "#474f52", "black": "#23222b", "brown": "#7a4b2c", "red": "#ad262e", "orange": "#e07a22", "yellow": "#e8bd3a", "lime": "#7fc31f", "green": "#5b8b46", "cyan": "#1b9a9c",
        "light_blue": "#4fb4dc", "blue": "#2f55ad", "purple": "#6b4496", "magenta": "#c04fb8", "pink": "#ec8fae"}
BADGES = {"Bull": ["g......g", "gg....gg", ".gggggg.", "..g..g..", "..gggg..", "...gg...", "..g..g..", "...gg..."], "Clover": ["..gg.gg.", ".gggggg.", ".gggggg.", "..gggg..", ".gg..gg.", "...gg...", "....gg..", "........"],
          "Star": ["...gg...", "...gg...", "gggggggg", ".gggggg.", "..gggg..", ".gggggg.", ".gg..gg.", "gg....gg"], "Moon": ["..gggg..", ".ggg....", "ggg.....", "ggg.....", "ggg.....", "ggg....g", ".gggggg.", "..gggg.."],
          "Flame": ["...g....", "...gg...", "..ggg...", ".gggg.g.", ".gg.ggg.", "ggg..ggg", "gg....gg", ".gg..gg."], "Wave": ["........", "..ggg...", ".g...g..", "g..gg.g.", "g..g.g..", "g...gg.g", ".g....gg", "..gggggg"],
          "Rose": ["..gggg..", ".g....g.", "g..gg..g", "g.g.g..g", "g..gg.g.", ".g...g..", "..ggg...", "g..gg..g"], "Sword": ["......gg", ".....ggg", "....ggg.", "g..ggg..", ".gggg...", "..gg....", ".gggg...", "gg..g..."]}


def cloak(d, mats=None):          # mats: other colours and no clothes under it (export.py)
    pat = d.get("pattern", "Plain")
    def p(row, k):
        hit = {"Plain": lambda i: False, "Woven": lambda i: k % 2 and (i + 2 * k) % 4 == 0, "Stripes": lambda i: i % 4 == 1, "Diamonds": lambda i: (i + k) % 6 == 0 or (i - k) % 6 == 0}[pat]
        return "".join("M" if c == "m" and hit(i) else c for i, c in enumerate(row))
    P = lambda rows: [p(r, k) for k, r in enumerate(rows)]; side = lambda n, full: ["|".join([p("tttt" if i == n - 1 else "mmmm", i)] * 2 + [p("tttt" if i == n - 1 else "mmmm", i) if i < full else "....", p("tttt" if i == n - 1 else "mmmm", i)]) for i in range(n)]
    c, t, l = (DYES.get(d.get(k, "white"), d.get(k)) for k in ("cloth", "trim", "lining")); a = Armour(mats or CLOTH | {"m": ramp(c, 1.05), "M": [ramp(c, 1.05)[min(4, i + 1)] for i in range(5)], "t": ramp(t, 1), "q": ramp("#4a4652", 1), "l": ramp(l, .95), "f": ramp("#f1eff2", .55)})
    if not mats: clothes(a, "w", "q", "b")
    shape = d["shape"]; flat = "mmmmmmmm"; m = lambda *v, **k: mantle(a, "m", "t", *v, **k)
    if shape is None: pass
    elif shape == "One Shoulder":
        a.box("armorLeftArm", [4, 17, -2], [4, 7, 4], st(*P(["mmmm|mmmm|mmmm|mmmm"] * 3 + ["....|mmmm|mmmm|mmmm"] * 3), "....|tttt|tttt|tttt", top=["mmmm"] * 4), .62, seed=3, mirror=False)
        a.box("armorLeftArm", [8, 16, -2.5], [1, 3, 5], full("m", 1, 3, 5, left=["mmmmm", "mmmmm", "ttttt"], front=["m", "m", "t"], back=["m", "m", "t"]), 0, [0, 0, 9], [8.5, 19, 0], seed=4, mirror=False)
        body(a, "....|.....mmm|mmmm|mmmmm...", "....|.....tmm|mmmm|mmmmt...", *["....|.....tmm|mmmm|mmmmt..."] * 4, "....|......tt|tttt|tttt....", inf=.62, y=17, top=["...mmmmm", "....mmmm", ".....mmm", "......mm"])
        plank(a, "armorBody", [-.6, 11.6, 2.7], ["m" * 6] * 10 + ["tttttt"], (-5, 0, 0), (0, 23.4, 2.7), back=P(["tmmmmm"] * 10) + ["tttttt"])
        a.box("armorBody", [-4.4, 21.2, -3.3], [9, 1, 1], full("l", 9, 1, 1), -.1, [0, 0, -14], [0, 21.7, -3], seed=2); a.box("armorBody", [-4, 22.6, 2], [6, 1, 1], full("l", 6, 1, 1), .1, seed=2)
    elif shape == "Two Points": m(P([flat] * 3 + ["mmllllmm"] + ["mml..lmm"] * 4 + ["ml....lm"] * 2 + ["t......t"]), arm=5, arms=side(5, 3), art=P(["m" * 10] * 9) + ["t" * 10])
    elif shape == "Fur Mantle": m(["ffffffff"] * 2 + P([flat] * 3) + ["t.tttt.t"], arm=5, arms=["ffff|ffff|ffff|ffff"] * 2 + side(5, 5)[2:], art=["f" * 10] * 3 + P(["m" * 10] * 5), hem="t.tt.tt.tt", flare=False)
    elif shape == "Torn": m(P([flat] * 2 + ["mmml.lmm"] * 5) + ["m.mt.tm.", "t..t..t."], arms=side(6, 3)[:5] + ["m.mm|m.mm|....|mm.m"], art=P(["m" * 10] * 10) + ["mm.mmmm.mm"], hem="t...tm...t")
    else:
        m(P([flat] * 2 + ["mmml.lmm"] * 5) + ["tttt.ttt"], arms=side(6, 3), art=P(["m" * 10] * 10) + ["t" * 10])
        if shape == "Long": plank(a, "armorBody", [-5, 2.4, 2.4], ["l" * 10] * 19, (-3, 0, 0), (0, 21, 2.6), back=P(["m" * 10] * 18) + ["t" * 10])
    collar = d.get("collar", "None"); ring = lambda k: a.box("armorBody", [-4.5, 21.9, -3], [9, 2, 6], full(k, 9, 2, 6, front=[k * 9, "." + k * 7 + "."], top=[k * 9] * 2 + [k + "." * 7 + k] * 3 + [k * 9], bottom=["." * 9] * 6), .33, seed=8)
    if "Hood" in collar:
        hood_down(a, "m", "f" if "Fur" in collar else "t", "l")
        if d.get("up"): a.cubes["armorHoodDown"].clear(); hood(a, "m", "f" if "Fur" in collar else "t", "l")
    elif collar == "Fur Collar": ring("f")
    elif collar == "Scarf": ring("l"); plank(a, "armorBody", [1.4, 16.4, -4], ["lll", "lll", "lll", "l.l"], (3, 0, 0))
    k = d.get("clasp", "None")
    if k == "Button": pin(a, -1, 20.2, ["gg", "gg"], -3.6)
    elif k == "Brooch": pin(a, -1.5, 19.6, [".x.", "xlx", ".x."], -3.7, .05)
    elif k == "Rose": pin(a, -1.5, 19.6, ["lgl", "glg", "lgl"], -3.7, .05)
    elif k == "Cords":
        for y, r in ((21.4, 9), (20.3, 9)): a.box("armorBody", [-2.6, y - .6, -3.6], [7, 1, 1], full("l", 7, 1, 1), -.1, [0, 0, r], [0, y, -3], seed=2)
        pin(a, -3.4, 19.4, ["gg", "gg"], -3.7)
    b = d.get("badge")
    if b:          # drawn by the player, 8 x 8: a flat picture on the back of the cloak, never a box that sticks out
        img, cube = a.img, [q for q in a.cubes["armorBody"] if q["size"][0] in (10, 6) and q["size"][2] == 1 and q["size"][1] > 6][-1]; u, v = cube["uv"]; w, h = cube["size"][:2]; x0, y0 = u + 1 + w + 1 + (w - min(8, w)) // 2, v + 1 + (6 if h > 14 else 3 if h > 9 else 1)
        gold = ramp(DYES.get(d.get("thread", "yellow"), d.get("thread", "yellow")), .9)
        for j, r in enumerate(b[:h - 3]):
            for i, q in enumerate(r[:w]):
                if q != ".": img.putpixel((x0 + i, y0 + j), (*gold[3 if (i + j) % 3 else 4], 255))
    return a


SAMPLES = [dict(shape="Short", cloth="black", trim="red", lining="red", collar="Hood", clasp="Button", badge=BADGES["Flame"], thread="orange"), dict(shape="Long", cloth="blue", trim="white", lining="light_blue", pattern="Diamonds", collar="Fur Collar", clasp="Brooch", badge=BADGES["Moon"], thread="white"),
           dict(shape="Two Points", cloth="green", trim="yellow", lining="lime", collar="Fur Hood", clasp="Brooch", pattern="Woven", badge=BADGES["Clover"]), dict(shape="One Shoulder", cloth="purple", trim="pink", lining="magenta", badge=None),
           dict(shape="Fur Mantle", cloth="red", trim="yellow", lining="orange", clasp="Cords", pattern="Stripes", badge=BADGES["Bull"]), dict(shape="Torn", cloth="gray", trim="light_gray", lining="cyan", collar="Scarf", badge=BADGES["Wave"], thread="cyan")]


def picture(d, yaw, w, h, z, bg=(18, 18, 24), pitch=8, centre=(0, 16.5, 0)):
    from make_player import player; from skin_render import draw, geo_quads, skin_quads
    a = cloak(d); t = tempfile.mkdtemp(); a.save(os.path.join(t, "c")); return draw(skin_quads(player()) + geo_quads(os.path.join(t, "c.geo.json"), a.img), yaw, pitch, z, (w, h), centre, bg=bg)


if __name__ == "__main__":
    from concurrent.futures import ProcessPoolExecutor; from PIL import Image
    with ProcessPoolExecutor(4) as x: f = [x.submit(picture, d, y, 23, 40, 10) for d in SAMPLES for y in (28, 205)]; ims = [q.result() for q in f]
    w, h = ims[0].size; o = Image.new("RGB", (6 * w, 2 * h))
    for i, m in enumerate(ims): o.paste(m, (i % 6 * w, i // 6 * h))
    o.save(sys.argv[1], quality=90)
