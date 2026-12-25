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

def curl(a, x, y, z, n, w=2, h=2, d=2):
    """One curl: a small block turned a little, its light and dark side by side with its neighbours'."""
    r = [(-14, 18, 10), (12, -20, -12), (-8, -14, 14), (16, 12, -8)][n % 4]
    a.box("armorHead", [x, y, z], [w, h, d], "h", .25, list(r), [x + w / 2, y + h / 2, z + d / 2], seed=n + 3, mirror=False, lift=(0, 1, -1)[n % 3])
def curly(s):
    a = locks(s); n = 0                                                    # small round curls in staggered rows, a round outline, ringlets beside the face
    for z in range(4):
        for x in range(4):
            if (x in (0, 3)) and (z in (0, 3)): continue
            curl(a, -4.3 + x * 2.2 + (z % 2) * .4, 32 + (.5 if x in (1, 2) and z in (1, 2) else -.1), -4.6 + z * 2.3, n); n += 1
    for sx in (1, -1):
        for row, (y, zs) in enumerate(((30, (-3.6, -1.2, 1.2, 3.2)), (27.8, (-2.4, 0, 2.4)), (25.7, (-1.2, 1.2, 3)))):
            for z in zs: curl(a, 4.1 if sx > 0 else -6.1, y, z, n); n += 1
        curl(a, 3.6 if sx > 0 else -4.6, 27.4, -5.2, n, 1, 3, 1); curl(a, 3.9 if sx > 0 else -4.9, 24.6, -5, n + 1, 1, 3, 1); n += 2
    for y, xs in ((30.2, (-3.4, -1, 1.4)), (28, (-4.2, -2, .2, 2.4)), (25.8, (-3.2, -1, 1.2))):
        for x in xs: curl(a, x, y, 4, n); n += 1
    for x, y in ((-4.2, 30.4), (-2.2, 30.8), (-.2, 30.5), (2, 30.8)): curl(a, x, y, -5.7, n); n += 1
    return a
def locs(s):
    a = locks(s); n = 0
    def loc(x, z, top, h, rx, rz, bead=False):
        """A loc in two parts, the lower one a little thinner and turned, so it hangs instead of standing like a stick."""
        nonlocal n; up = min(5, h - 2); P = [x + .5, top, z + .5]; a.box("armorHead", [x, top - up, z], [1, up, 1], "h", .22, [rx, 0, rz], P, seed=n, mirror=False, lift=n % 2)
        a.box("armorHead", [x, top - h, z], [1, h - up, 1], "h", .08, [rx, 0, rz], P, seed=n + 5, mirror=False, lift=(n + 1) % 2)
        if bead: a.box("armorHead", [x, top - h + 1, z], [1, 1, 1], "b", .3, [rx, 0, rz], P, mirror=False)
        n += 1
    a.mats["b"] = ramp("#d9a93c")
    for k in range(5): loc(-4.4 + k * 1.95, 4.1, 30.6, (9, 11, 10, 11, 9)[k], 2, (1.5, .6, 0, -.6, -1.5)[k], k in (0, 3))      # down the back
    for sx in (1, -1):
        for k, (z, h) in enumerate(((-4.4, 6), (-2.6, 8), (-.8, 9), (1, 9), (2.7, 9))): loc(4 if sx > 0 else -5, z, 30.8, h, 0, 2.5 * sx, k == 0 or k == 3)
    for x, h, rz in ((-3.2, 3, -8), (-1.6, 2, -14), (1.9, 3, 12)): a.box("armorHead", [x, 31.4 - h, -5], [1, h, 1], "h", .15, [0, 0, rz], [x + .5, 31.4, -4.5], seed=n, mirror=False, lift=n % 2); n += 1
    for x in (-3.5, -1.2, 1.1): a.box("armorHead", [x, 32, -4], [2, 1, 8], "h", .05, seed=n, mirror=False, lift=n % 2); n += 1      # the partings on top
    a.box("armorHead", [-1.5, 32.2, 1.4], [3, 3, 3], "h", .1, [-24, 0, 0], [0, 32, 3], seed=9, mirror=False); a.box("armorHead", [-1.5, 32.2, 1.4], [3, 1, 3], "a", .35, [-24, 0, 0], [0, 32, 3], mirror=False)      # some tied up in a knot
    return a
def mohawk(s):
    a = locks(s)                                                            # one closed crest, from the brow over the top and down to the nape, its tips swept back
    for n, (z, y, h) in enumerate(((-4.6, 31.6, 2), (-2.6, 32, 3), (-.6, 32, 4), (1.4, 32, 3), (3.2, 31, 3))):
        a.box("armorHead", [-1, y, z], [2, h, 2], "h", .1, seed=n + 2, mirror=False, lift=n % 2)
        a.box("armorHead", [-.5, y + h - .6, z + .4], [1, 2, 2], "h", .2, [-22, 0, 0], [0, y + h, z + 1], seed=n + 7, mirror=False, lift=1)
    for n, (y, d) in enumerate(((29.2, 2), (27.4, 2), (25.6, 1))):
        a.box("armorHead", [-1, y, 3.6], [2, 2, d], "h", .1, seed=n + 12, mirror=False, lift=(n + 1) % 2)
        if d > 1: a.box("armorHead", [-.5, y + .4, 3.4 + d], [1, 1, 1], "h", .15, [0, 0, 0], [0, y + .5, 3.4 + d], seed=n + 17, mirror=False, lift=0)
    a.box("armorHead", [-1, 30.4, -5.3], [2, 2, 1], "h", .1, [-12, 0, 0], [0, 32, -5], seed=4, mirror=False, lift=1)
    return a
def sidebraid(s):
    a = locks(s)                                                            # swept over to the left, gathered under the ear, a slim braid down to the chest
    lock(a, [-4.4, 29.6, -5.3], [5, 2, 1], [0, 0, 12], [0, 31, -5], 4, 1); lock(a, [.8, 29.4, -5.2], [3, 2, 1], [0, 0, -14], [2, 31, -5], 6, 1); lock(a, [-5, 25, -4.8], [1, 6, 1], [0, 0, -3], [-4.5, 31, -4], 8, 2)
    a.box("armorHead", [-3.6, 24.4, 3.9], [7, 3, 1], "h", .15, [0, 0, 10], [0, 26, 4], seed=7, mirror=False); a.box("armorHead", [3.8, 24.6, .6], [1, 4, 4], "h", .2, seed=3, mirror=False)
    a.box("armorHead", [3.7, 23.9, -2.4], [2, 2, 4], "h", .1, [14, 0, 0], [4.5, 25, 0], seed=5, mirror=False, lift=1)
    for k in range(5): x = 3.1 + (.35 if k % 2 else -.05); a.box("armorHead", [x, 22.2 - k * 1.8, -3.9], [2, 2, 1], "h", .28 - k * .05, [0, 0, 9 if k % 2 else -9], [x + 1, 23.2 - k * 1.8, -3.4], seed=k * 3 + 1, mirror=False, lift=k % 2)
    a.box("armorHead", [3.2, 13.8, -3.9], [2, 1, 1], "a", .25, mirror=False); lock(a, [3.2, 11.8, -3.9], [2, 2, 1], [0, 0, 0], [4, 14, -3.4], 5, 1)
    a.box("armorHead", [4.4, 27.6, -3], [1, 2, 2], "a", 0, [0, 0, 0], [5, 28, -2], mirror=False); a.box("armorHead", [4.7, 28.1, -2.5], [1, 1, 1], "a", -.15, mirror=False)                                    # one flower over the ear
    return a
def highpony(s):
    a = locks(s)                                                            # tied high, swings out and falls to the shoulder blades
    a.box("armorHead", [-1.5, 31.4, 2.4], [3, 2, 3], "a", .1, [-30, 0, 0], [0, 31, 3], mirror=False); a.box("armorHead", [-2, 32.4, 3.6], [4, 3, 4], "h", 0, [-34, 0, 0], [0, 32, 3], seed=3, mirror=False)
    lock(a, [-2.5, 24.4, 5.2], [5, 10, 3], [5, 0, 0], [0, 34, 6], 5, 0); lock(a, [-2, 17.4, 6.1], [4, 9, 2], [0, 0, 3], [0, 26, 7], 8, 3); lock(a, [-.6, 14.6, 6.6], [2, 8, 1], [0, 0, -5], [0, 22, 7], 4, 2)
    for x in (1, -1): X = 3.9 if x > 0 else -4.9; lock(a, [X, 23, -5], [1, 8, 1], [0, 0, 3 * x], [X + .5, 31, -5], 7 + x, 2)
    return a
def messybun(s):
    a = locks(s); P = [0, 32, 2.5]; tilt = -20                               # a round bun high on the back: a core, a coil round it, two strands crossing it, soft loose ends
    a.box("armorHead", [-1.5, 31.6, 1], [3, 1, 3], "a", .3, [tilt, 0, 0], P, mirror=False); a.box("armorHead", [-2, 32.4, .5], [4, 4, 4], "h", 0, [tilt, 0, 0], P, seed=3, mirror=False)
    a.box("armorHead", [-3, 33.4, 1], [6, 2, 3], "h", 0, [tilt, 0, 0], P, seed=5, mirror=False, lift=1); a.box("armorHead", [-1.5, 33.4, -.4], [3, 2, 6], "h", 0, [tilt, 0, 0], P, seed=6, mirror=False)
    a.box("armorHead", [-2.4, 34.3, .2], [5, 1, 1], "h", .15, [tilt, 0, 24], [0, 34.8, .7], seed=8, mirror=False, lift=1); a.box("armorHead", [-1, 36.2, 1.4], [2, 1, 2], "h", .1, [tilt, 20, 0], P, seed=9, mirror=False)
    for x, y, z, rx, rz in ((2.4, 35, 1.6, 0, -40), (-3, 35.2, 2.6, 10, 46), (.6, 36, 4, 40, -14)): a.box("armorHead", [x, y, z], [1, 2, 1], "h", -.1, [rx, 0, rz], [x + .5, y, z + .5], seed=4, mirror=False, lift=1)
    for x, h, r in ((3.9, 7, 4), (-4.9, 6, -4)): lock(a, [x, 31 - h, -4.9], [1, h, 1], [0, 0, r], [x + .5, 31, -4.5], 9, 2)
    lock(a, [-3.6, 29.6, -5.1], [3, 2, 1], [0, 0, 14], [-2, 31.4, -5], 4, 1); lock(a, [1, 29.8, -5.1], [3, 2, 1], [0, 0, -14], [2, 31.4, -5], 6, 1)
    lock(a, [-2.6, 22.4, 3.9], [1, 3, 1], [6, 0, 5], [-2.1, 25.4, 4], 4, 1); lock(a, [1.6, 22.8, 3.9], [1, 3, 1], [6, 0, -6], [2.1, 25.8, 4], 5, 1); return a

GROUP2 = [("Curly", "curly", curly, "#5a3422"), ("Locs", "locs", locs, "#2b2a35"), ("Mohawk", "mohawk", mohawk, "#c8443c"), ("Side braid", "sidebraid", sidebraid, "#d9bb6a"), ("High ponytail", "highpony", highpony, "#3a4fa8"), ("Messy bun", "messybun", messybun, "#8a5a38")]
if __name__ == "__main__": hair_sheet(GROUP2, os.path.join(D, "sheet_hair3.png"), "hair3_")
