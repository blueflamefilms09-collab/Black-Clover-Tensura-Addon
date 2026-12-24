"""Hairstyles, group 2 of 2: curly, locs, mohawk, side braid, high ponytail, messy bun. For the owner's yes, not in the mod yet."""
import os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
from make_hair2 import *
S = "ssssssss"; U = "uuuuuuuu"
HEADS["curly"] = dict(seed=(4, 9, 7, 2), base=[row(H), row(H), row("hhhhhhhh"), row("hssssssh"), row("hssssssh", 7), row("ssssssss", 6), row("ssssssss", 6), row("ssssssss", 4)],
  over=[R(H, H, H, H), R("h.hhh.hh", "hh.hhh.h", "hh.hhh.h", "h.hhh.hh"), R("hhh.hhh.", "hhh.h.hh", ".hhh.hhh", "hhh.hhhh"), R("hh.hhh.h", "h.h..h.h", "h.hhh.hh", "h.hhh.hh"), R("hhh.hh..", "h......h", "..hh.hhh", "hhh.hhh."), R("h.hhh...", E, "...hhh.h", "h.hhh.hh"), R("hhh.h...", E, "...h.hhh", "hhh.hhh."), R(".h.h....", E, "....h.h.", ".h.hh.h.")], top=["hh.hhh.h", "hhhh.hhh"] * 4)
HEADS["locs"] = dict(seed=(6, 3, 8, 5), base=[row(H), row("hhhhhhhh"), row("hhsssshh"), row("hssssssh", 7), row("hssssssh", 7), row("ssssssss", 6), row("ssssssss", 6), row("ssssssss", 6)],
  over=[R(H, H, H, H), R("h.h.h.h.", "h.h..h.h", ".h.h.h.h", "h.h.h.h."), R("h.h.h.h.", "h.h..h.h", ".h.h.h.h", "h.h.h.h."), R("h.h.h.h.", "h......h", ".h.h.h.h", "h.h.h.h."), R("h.h.h...", "h......h", "...h.h.h", "h.h.h.h."), R("h.h.h...", E, "...h.h.h", "h.h.h.h."), R("h.h.....", E, ".....h.h", "h.h.h.h."), R(E, E, E, "h.h.h.h.")], top=["h.h.h.h.", "h.h.h.h."] * 4)
HEADS["mohawk"] = dict(seed=(3, 5, 9, 7), base=[R(U, "uuhhhhuu", U, "uuhhhhuu"), R(U, "uushhsuu", U, "uuhhhhuu"), R(U, "ussssssu", U, "uuhhhhuu"), R("uuuuuuus", S, "suuuuuuu", "uuhhhhuu"), R("uuuuusss", S, "sssuuuuu", "uuhhhhuu"), R("uuuussss", S, "ssssuuuu", "uuuhhuuu"), R(S, S, S, "suuuuuus"), R(S, S, S, S)],
  over=[R(E, "..hhhh..", E, "..hhhh.."), R(E, "..hhhh..", E, "..hhhh.."), R(E, "...h....", E, "..hhhh.."), R(E, E, E, "..hhhh.."), R(E, E, E, "...hh..."), R(E, E, E, "...hh..."), R(E, E, E, E), R(E, E, E, E)], top=["..hhhh.."] * 8)
HEADS["sidebraid"] = dict(seed=(8, 2, 5, 10), base=[row(H), row("hhhhhhhh"), row("hhhhhssh"), row("hhhssssh"), row("hssssssh", 7), row("hsssssss", 6), row("hsssssss", 6), row("ssssssss", 5)],
  over=[R(H, H, H, H), R(H, "hhhhhh.h", H, H), R(H, "hhhhh..h", H, H), R("hhhhhhhh", "hhh....h", "hhhhhhhh", H), R("hhh.hhhh", "hh.....h", "hhhh.hhh", H), R("hh.h.hhh", "h......h", "hh..hhhh", "hhhh.hhh"), R("h.h...hh", "h.......", "h...hhhh", ".hhhhhhh"), R(".......h", E, "....hhh.", "...hhhhh")], top=["hhhhh.hh"] * 8, blush=True)
HEADS["highpony"] = dict(seed=(2, 6, 4, 8), base=[row(H), row("hhhhshhh"), row("hhhssshh"), row("hhssssh" "h"), row("hssssssh", 7), row(S, 6), row(S, 5), R("ssssssss", S, "ssssssss", "sshhhhss")],
  over=[R(H, H, H, H), R(H, "hhhh.hhh", H, H), R("hhhhhhhh", "hhh...hh", H, H), R("hhhhhhhh", "hh.....h", H, H), R("hhhhh..h", "h......h", "h..hhhhh", H), R("h.hh...h", "h......h", "h...hh.h", "h.hhhh.h"), R(".......h", "h......h", "h.......", "..h..h.."), R(".......h", E, "h.......", E)], top=[H] * 8, blush=True)
HEADS["messybun"] = dict(seed=(9, 4, 2, 6), base=[row(H), row("hhhhhhhh"), row("hhhsshhh"), row("hhsssssh"), row("hssssssh", 7), row("ssssssss", 6), row("ssssssss", 5), R(S, S, S, "sshhhhss")],
  over=[R(H, H, H, H), R("hh.hhhhh", "hhhhhhhh", "hhhhh.hh", "hhh.hhhh"), R("hhhh.hhh", "hhh..hhh", "hhh.hhhh", H), R("h.hhhhhh", "hh....hh", "hhhhhh.h", "hh.hhhhh"), R("hhh.h.hh", "h......h", "hh.h.hhh", "hhhh.hhh"), R("h..h...h", "h......h", "h...h..h", "h.hh.h.h"), R(".......h", "h.......", "h.......", ".h....h."), R(E, E, "h.......", "h.......")], top=["hhh.hhhh", H] * 4, blush=True)

def curly(s):
    a = locks(s); import random; r = random.Random(4)                       # round curls piled on each other, wider than the head
    spots = [(x, 32.2, z) for x in (-4.6, -1.5, 1.6) for z in (-4.8, -1.6, 1.6)] + [(x, y, z) for x in (-6, 3.4) for y, zs in ((29.2, (-4.2, -1.2, 2)), (26.4, (-1.4, 1.8))) for z in zs] + [(x, y, 3.4) for y in (28.8, 25.8) for x in (-4.4, -1.4, 1.6)] + [(-4.4, 29.6, -6), (-1.4, 30.2, -6.2), (1.6, 29.6, -6)]
    for n, (x, y, z) in enumerate(spots): d = 3 if z > -5.5 else 2; j = lambda: round(r.uniform(-.35, .35), 2); a.box("armorHead", [x + j(), y + j(), z + j()], [3, 3, d], "h", .05 * (n % 3), [r.randint(-16, 16), r.randint(-22, 22), r.randint(-16, 16)], [x + 1.5, y + 1.5, z + d / 2], seed=n + 3, mirror=False, lift=(n % 3) - 1)
    return a
def locs(s):
    a = locks(s)
    def loc(x, y, z, h, rx, rz, n):
        a.box("armorHead", [x, y - h, z], [1, h, 1], "h", .12, [rx, 0, rz], [x + .5, y, z + .5], seed=n, mirror=False, lift=n % 2)
        if n % 4 == 0 and h > 3: a.box("armorHead", [x, y - h + 1.4, z], [1, 1, 1], "a", .28, [rx, 0, rz], [x + .5, y, z + .5], mirror=False)
    n = 0
    for x in range(5): loc(-4.4 + x * 1.95, 30, 4.2, 11 - abs(x - 2) % 2 * 2, 5, (2 - x) * 1.5, n); n += 1
    for x in range(4): loc(-3.5 + x * 1.95, 31, 5.3, 9 - x % 2 * 2, 8, 0, n); n += 1
    for sx in (1, -1):
        for k, (z, h) in enumerate(((-3.6, 7), (-1.7, 9), (.2, 10), (2.2, 10))): loc(4.2 if sx > 0 else -5.2, 30.6, z, h, 0, sx * (7 - k), n); n += 1
    for x, h, rz in ((-3.9, 3, 14), (-2.4, 2, 20), (1.6, 2, -20), (3, 3, -14)): loc(x, 32, -5.3, h, -6, rz, n + 1); n += 2
    lock(a, [-4, 31.8, -4], [8, 1, 8], [0, 0, 0], [0, 32, 0], 5, 0); return a
def mohawk(s):
    a = locks(s)
    for n, (z, h, lean, y) in enumerate(((-4, 3, -30, 31.2), (-2.6, 4, -16, 31.4), (-.8, 5, -4, 31.5), (1, 5, 10, 31.4), (2.8, 5, 28, 31), (3.6, 4, 52, 29.6), (3.8, 4, 74, 27.6), (3.8, 3, 92, 25.6))):
        a.box("armorHead", [-1.5, y, z - 1], [3, h - 1, 2], "h", 0, [-lean, 0, 0], [0, y, z], seed=n + 2, mirror=False, lift=n % 2); a.box("armorHead", [-.5, y + h - 1.2, z - .5], [1, 2, 1], "h", .1, [-lean, 0, 0], [0, y, z], seed=n + 7, mirror=False, lift=1)
    return a
def sidebraid(s):
    a = locks(s); P = [4.2, 25.6, -3]; rot = [-2, 0, 5]                       # one thick braid over the left shoulder
    lock(a, [-4.6, 29.4, -5.4], [6, 3, 1], [0, 0, 10], [0, 31, -5], 4, 1); a.box("armorHead", [2.6, 23.6, 2.8], [3, 4, 2], "h", .1, [0, 20, 0], [4, 25, 3], seed=6, mirror=False)
    for k in range(7): w = 3 if k < 5 else 2; a.box("armorHead", [3.3 + (.4 if k % 2 else 0) + (3 - w) / 2, 23 - k * 2, -3.4 + (.2 if k % 2 else 0)], [w, 2, w], "h", .15 if k % 2 else 0, rot, P, seed=k * 3 + 1, mirror=False, lift=k % 2)
    a.box("armorHead", [3.8, 10.2, -2.9], [2, 1, 2], "a", .15, rot, P, mirror=False); lock(a, [3.8, 7.4, -2.9], [2, 3, 2], rot, P, 5, 1)
    for x, y, z in ((4.5, 28, -2), (4.6, 26.6, 0), (4.5, 29, 1.4)): a.box("armorHead", [x, y, z], [1, 1, 1], "a", 0, mirror=False)      # small flowers
    return a
def highpony(s):
    a = locks(s)                                                            # tied high, swings out and falls to the shoulder blades
    a.box("armorHead", [-1.5, 31.4, 2.4], [3, 2, 3], "a", .1, [-30, 0, 0], [0, 31, 3], mirror=False); a.box("armorHead", [-2, 32.4, 3.6], [4, 3, 4], "h", 0, [-34, 0, 0], [0, 32, 3], seed=3, mirror=False)
    lock(a, [-2.5, 24.4, 5.2], [5, 10, 3], [5, 0, 0], [0, 34, 6], 5, 0); lock(a, [-2, 17.4, 6.1], [4, 9, 2], [0, 0, 3], [0, 26, 7], 8, 3); lock(a, [-.6, 14.6, 6.6], [2, 8, 1], [0, 0, -5], [0, 22, 7], 4, 2)
    for x in (1, -1): X = 3.9 if x > 0 else -4.9; lock(a, [X, 23, -5], [1, 8, 1], [0, 0, 3 * x], [X + .5, 31, -5], 7 + x, 2)
    return a
def messybun(s):
    a = locks(s); P = [0, 33, 2]
    for n, (o, z, r) in enumerate((([-2.5, 31.6, -.6], [5, 4, 5], (-12, 0, 0)), ([-3.2, 32.2, .4], [6, 2, 3], (-12, 24, 12)), ([-1.6, 32.4, -1.4], [3, 3, 7], (-12, -20, -8)), ([-1, 35, .4], [3, 1, 3], (-12, 30, 0)))): a.box("armorHead", o, z, "h", .1, list(r), P, seed=n + 3, mirror=False, lift=n % 2)
    a.box("armorHead", [-2.6, 31.2, -.7], [5, 1, 5], "a", .25, [-12, 0, 0], P, mirror=False)
    for o, z, r in (([1.6, 34, 1], [1, 3, 1], (0, 0, -48)), ([-2.8, 34, 2], [1, 3, 1], (20, 0, 40)), ([.4, 34.6, 3], [1, 3, 1], (50, 0, 0))): lock(a, o, z, list(r), [o[0] + .5, o[1], o[2] + .5], 6, 1)      # ends that got away
    for x, h, r in ((4, 8, 5), (-5, 6, -5)): lock(a, [x, 31 - h, -4.8], [1, h, 1], [0, 0, r], [x + .5, 31, -4.5], 9, 2)
    lock(a, [-3, 22.6, 4], [1, 3, 1], [8, 0, 6], [-2.5, 25.6, 4], 4, 1); lock(a, [1.6, 22, 4], [1, 4, 1], [8, 0, -8], [2, 26, 4], 5, 1); return a

GROUP2 = [("Curly", "curly", curly, "#5a3422"), ("Locs", "locs", locs, "#2b2a35"), ("Mohawk", "mohawk", mohawk, "#c8443c"), ("Side braid", "sidebraid", sidebraid, "#d9bb6a"), ("High ponytail", "highpony", highpony, "#3a4fa8"), ("Messy bun", "messybun", messybun, "#8a5a38")]
if __name__ == "__main__": hair_sheet(GROUP2, os.path.join(D, "sheet_hair3.png"), "hair3_")
