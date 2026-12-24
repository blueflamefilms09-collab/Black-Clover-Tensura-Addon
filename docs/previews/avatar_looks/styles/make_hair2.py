"""Hairstyles, group 1 of 2: fluffy, middle part, undercut, wolf cut, twin braids, hime cut. New drawings; the eyes and face stay the guide's. For the owner's yes, not in the mod yet."""
import os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
from make_styles import *
H, E, R = "hhhhhhhh", "........", lambda *a: "|".join(a)
SIDE = lambda n: "h" * n + "s" * (8 - n)                                   # right side of the head: hair behind, face in front
row = lambda front, n=8, back=H: R(SIDE(n), front, SIDE(n)[::-1], back)
HEADS["fluffy"] = dict(seed=(3, 8, 5, 2), base=[row(H), row(H), row("hhhhhhhh"), row("hssssssh", 7), row("ssssssss", 6), row("ssssssss", 5), row("ssssssss", 4), row("ssssssss", 0, "hhhhhhhh")],
  over=[R(H, H, H, H), R(H, H, H, H), R(H, "hhhhhhhh", H, H), R("hhhhhhh.", "hh.hh.hh", ".hhhhhhh", H), R("hhhh.h..", "h......h", "..h.hhhh", H), R("hh.h....", E, "....h.hh", "hhhhhhhh"), R("h.......", E, ".......h", "hh.hh.hh"), R(E, E, E, "h..h..h.")], top=[H] * 8)
HEADS["parted"] = dict(seed=(6, 4, 9, 3), base=[row(H), row("hhhsshhh"), row("hhsssshh"), row("hssssssh", 7), row("hssssssh", 6), row("ssssssss", 6), row("ssssssss", 5), row("ssssssss", 0, "hhhhhhhh")],
  over=[R(H, "hhh..hhh", H, H), R(H, "hhh..hhh", H, H), R(H, "hhh..hhh", H, H), R("hhhhh.hh", "hh....hh", "hh.hhhhh", H), R("hhh...hh", "h......h", "hh...hhh", H), R("h.h....h", "h......h", "h....h.h", "hhh.hhhh"), R(".......h", E, "h.......", "h.hh.h.h"), R(E, E, E, E)], top=[H] * 5 + ["hhh.hhhh"] * 2 + ["hhh..hhh"])
HEADS["undercut"] = dict(seed=(2, 7, 4, 9), base=[R(H, H, H, H), R("uuuuuuuu", "hhssssss", "uuuuuuuu", "uuuuuuuu"), R("uuuuuuuu", "ssssssss", "uuuuuuuu", "uuuuuuuu"), R("uuuuuuus", "ssssssss", "suuuuuuu", "uuuuuuuu"), R("uuuuusss", "ssssssss", "sssuuuuu", "uuuuuuuu"), R("uuuussss", "ssssssss", "ssssuuuu", "uuuuuuuu"), R("ssssssss", "ssssssss", "ssssssss", "ssssssss"), R(*["ssssssss"] * 4)],
  over=[R(H, H, H, H), R("hhhhhhhh", "hhhhh..h", "hhhhhhhh", H), R("h.hh.hhh", "hhh.....", "hh.hh...", "hh.hhh.h"), R("......hh", "hh......", E, E), R(E, "h.......", E, E), R(E, E, E, E), R(E, E, E, E), R(E, E, E, E)], top=[H] * 8)
HEADS["wolf"] = dict(seed=(9, 12, 3, 7), base=[row(H), row(H), row("hhhhshhh"), row("hhsssshh"), row("hssssssh", 7), row("hssssssh", 7), row("hssssssh", 7), row("hssssssh", 7)],
  over=[R(H, H, H, H), R("hhhhh.hh", H, "hh.hhhhh", H), R("hh.hhhhh", "hhh.h.hh", "hhhhh.hh", "hhhh.hhh"), R("hhhh.hhh", "hh.h..hh", "hhh.hhhh", H), R("h.hhh.hh", "h......h", "hh.hhh.h", "h.hhhh.h"), R("hhh.h.hh", "h......h", "hh.h.hhh", H), R("hh.hh.h.", "h......h", ".h.hh.hh", "hh.hh.hh"), R("h.hh.h..", E, "..h.hh.h", H)], top=[H] * 8, blush=True)
HEADS["braided"] = dict(seed=(5, 3, 8, 6), base=[row(H), row("hhhhhshh"), row("hhhsssss" "") , row("hhsssssh"), row("hssssssh", 7), row("ssssssss", 6), row("ssssssss", 6), row("ssssssss", 6)],
  over=[R(H, H, H, H), R(H, "hhhhh.hh", H, H), R(H, "hhhh..hh", H, H), R("hhhhhhhh", "hh.....h", "hhhhhhhh", H), R("hhhhh.hh", "h......h", "hh.hhhhh", "hhh..hhh"), R("hhhh...h", "h......h", "h...hhhh", "hh....hh"), R(".hhh....", E, "....hhh.", "h......h"), R("..hh....", E, "....hh..", E)], top=["hhh..hhh"] * 6 + [H] * 2, blush=True)
HEADS["hime"] = dict(seed=(7, 2, 6, 11), base=[row(H), row(H), row(H), row("hssssssh"), row("hssssssh"), row("hssssssh"), row("hssssssh"), row("hssssssh")],
  over=[R(H, H, H, H), R(H, H, H, H), R(H, H, H, H), R("hhhhhhhh", "h.h..h.h", H, H), R("hh.hhhhh", "h......h", "hhhhh.hh", H), R("hh.hh.hh", "h......h", "hh.hh.hh", "hhh.h.hh"), R("h..hh.hh", "h......h", "hh.hh..h", "h.h..h.h"), R("h..h..hh", "h......h", "hh..h..h", E)], top=[H] * 8, blush=True)

def fluffy(s):
    a = locks(s)                                                            # loose tufts all round the crown, no two at one height
    for n, (x, y, z, w, h, d, r) in enumerate(((-4.4, 31.6, -4.6, 5, 2, 4, (-8, 0, 6)), (-.4, 31.8, -4.8, 5, 2, 4, (-10, 0, -7)), (-4.6, 32, -.8, 4, 2, 5, (0, 12, 8)), (.4, 32.2, -1, 4, 2, 5, (4, -10, -8)), (-2.4, 33, -2.6, 5, 1, 5, (0, 20, 0)),
        (-5.8, 28.8, -2.6, 2, 4, 5, (0, 0, -9)), (3.8, 28.8, -2.6, 2, 4, 5, (0, 0, 9)), (-4.4, 27, 3.6, 4, 5, 2, (10, 0, 0)), (.2, 26.4, 3.6, 4, 6, 2, (10, 0, 0)), (-3.6, 29.4, -5.6, 3, 3, 1, (0, 0, 10)), (.8, 29.2, -5.6, 3, 3, 1, (0, 0, -8)))):
        lock(a, [x, y, z], [w, h, d], list(r), [x + w / 2, y + h / 2, z + d / 2], n + 2, 1)
    return a
def parted(s):
    a = locks(s)
    for x in (1, -1):                                                       # two curtains falling from the parting, tips turned out
        X = lambda o, w: o if x > 0 else -o - w
        lock(a, [X(.6, 4), 30, -5.6], [4, 3, 1], [0, 0, 11 * x], [2.6 * x, 31, -5], 3 + x, 1); lock(a, [X(3.4, 2), 25.6, -5.4], [2, 5, 2], [0, 0, -7 * x], [4.4 * x, 30, -5], 6 + x, 2); lock(a, [X(4.2, 1), 26.6, -3.4], [1, 5, 5], [0, 0, 5 * x], [4.7 * x, 31, 0], 8 + x, 2)
    return a
def undercut(s):
    a = locks(s)                                                            # a high top combed back and over
    for n, (x, y, z, w, h, d, r) in enumerate(((-4.3, 32, -5, 8, 2, 4, (-14, 0, 3)), (-4.2, 32.8, -2.6, 8, 2, 4, (-6, 0, 3)), (-4, 32.4, .8, 8, 2, 4, (12, 0, 2)), (-5, 30, -4.8, 2, 3, 6, (0, 0, 14)), (-4.8, 28.4, -5.4, 2, 4, 1, (0, 0, 8)))): lock(a, [x, y, z], [w, h, d], list(r), [x + w / 2, y, z + d / 2], n + 4, 1)
    return a
def wolf(s):
    a = locks(s)
    for n, (x, w, h, y, z, r) in enumerate(((-4.6, 3, 8, 27, 3.8, 5), (-1.5, 3, 9, 27, 4.2, 7), (1.6, 3, 8, 27, 3.8, 5), (-3.4, 3, 6, 31, 4.6, 9), (.4, 3, 6, 31, 4.6, 9))): lock(a, [x, y - h, z], [w, h, 1], [r, 0, (n % 3 - 1) * -5 if n < 3 else 0], [x + w / 2, y, z], n + 3, 3)
    for x in (1, -1):
        for n, (y, h, z, r) in enumerate(((30.5, 5, -4, 16), (27.5, 5, -1.6, 20), (26.5, 6, 1, 12))): X = 4.3 if x > 0 else -5.3; lock(a, [X, y - h, z], [1, h, 3], [0, 0, r * x * -1 * -1], [X + .5, y, z], n + 5 + x, 2)
    lock(a, [-3, 32, -4], [6, 1, 7], [0, 14, 0], [0, 32, 0], 9, 0); return a
def braids(s):
    a = locks(s)
    for x in (1, -1):
        X = lambda o, w: o if x > 0 else -o - w; P = [4.4 * x, 25, -3]; rot = [-6, 0, 3 * x]
        for k in range(6): w = 3 if k < 4 else 2; a.box("armorHead", [X(3 + (.35 if k % 2 else 0) + (3 - w) / 2, w), 23.4 - k * 2, -4.4 + (.2 if k % 2 else 0)], [w, 2, w], "h", .15 if k % 2 else 0, rot, P, seed=k * 3 + 1, mirror=False, lift=k % 2)
        a.box("armorHead", [X(3.4, 2), 12.6, -4], [2, 1, 2], "a", .15, rot, P, mirror=False); lock(a, [X(3.4, 2), 10, -4], [2, 3, 2], rot, P, 5, 1)
    a.box("armorHead", [-4.7, 30.4, -4.9], [9, 1, 9], {f: ["ha" * 4 + "h"] for f in ("front", "back", "left", "right")}, 0, mirror=False); return a       # a crown plait with ribbon
def hime(s):
    a = locks(s)
    lock(a, [-4.5, 29.2, -5.3], [9, 3, 1], [0, 0, 0], [0, 30, -5], 4, 0)                                                                                 # one straight fringe
    for x in (-5.3, 4.3): lock(a, [x, 22.6, -5], [1, 8, 3], [0, 0, 0], [0, 0, 0], 6, 0)                                                                  # cheek locks cut level
    for n, x in enumerate((-4.8, -1.6, 1.6)): lock(a, [x, 9, 3.6], [3 if n < 2 else 3, 19, 2], [4, 0, 0], [0, 28, 4], n + 7, 0)
    a.box("armorHead", [-3.4, 25.4, 5.4], [7, 1, 1], "a", .1, mirror=False); a.box("armorHead", [-1, 24.4, 5.7], [2, 3, 1], "a", .1, mirror=False); return a
GROUP1 = [("Fluffy", "fluffy", fluffy, "#8a5a38"), ("Middle part", "parted", parted, "#2b2a35"), ("Undercut", "undercut", undercut, "#c9ccd8"), ("Wolf cut", "wolf", wolf, "#a83a4a"), ("Twin braids", "braided", braids, "#c96a2c"), ("Hime cut", "hime", hime, "#3a2f58")]
def hair_sheet(group, path, prefix):
    PLAIN = ("#3f6a8a", "#d8d6c0", "#d9a93c", "#46382c", "#5a4632"); own = Image.open(os.path.join(D, "..", "bodies", "human.png")); cells = []
    for n, head, extra, hc in group:
        s = base(PLAIN, HUMAN, hc, "folgen", ("#1f4f8a", "#5b9ad9")); s.mats["u"] = [tuple(int(c * .78) for c in q) for q in s.mats["h"]]
        paint_head(s, head, "#1f4f8a", "#5b9ad9", "#33303c", "#b4b6c6"); s.img.paste(own.crop((0, 16, 64, 64)), (0, 16)); note("hair " + n, s.img); a = extra(s); print("  boxes", sum(map(len, a.cubes.values())))
        stem = os.path.join(D, prefix + head); s.save(stem + "_skin.png"); cells.append((n, turnaround(quads(s, a, stem), 11, size=(24, 32), center=(0, 22, 0), yaws=(0, 35, 90, 180)).convert("RGB")))
    grid(cells, 2, path)
if __name__ == "__main__": hair_sheet(GROUP1, os.path.join(D, "sheet_hair2.png"), "hair2_")
