"""Draws both skill icons, 32 x 32, still and animated (12 frames): python make_icons.py <out folder>. Needs pillow. Nothing but the PNG files goes into the jar."""
import math, os, sys
from PIL import Image
WOLF = """
..............
..............
....w.........
....ww........
....wgw.......
....wgdw......
....wgdww..www
....wgwwwwwwww
....wwwwwwwwwg
...wwwwwwwwwwg
...wwgggwwwwwg
..wwwgeeegwwwg
..wwwwgeegwwww
...wwwwwwgwwww
....gwwwwgwwww
.....ggwwwgwkk
......ggwwwwkk
........gwwwwk
..........gwww
............gg
......pppp....
..pppppppppp..
.bpPPPPPPpppp.
.bpppppppppppP
.bpPPPPPPPpppP
.bppppppppppPP
.bbbbpppppppPP
....bbbbbbbbtt"""
DRAGON = """
..............
.h............
.hh...........
..hhh.........
...hhh......d.
....hhh...dddv
.....hhhdddvvv
.d....dddvvvvv
.ddd.dddvvvvvV
..dddddvvvvvvV
...dd.deeevvvV
......dveeevvV
......ddvvevvV
.......ddvvvvV
........dvvvvV
........dvvvvv
........dvnnvv
........dvvvvv
.........ddtdt
...........ddd
......pppp....
..pppppppppp..
.bpPPPPPPpppp.
.bpppppppppppP
.bpPPPPPPPpppP
.bppppppppppPP
.bbbbpppppppPP
....bbbbbbbbtt"""
H = lambda h: tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))
mix = lambda a, b, t: tuple(round(x + (y - x) * max(0, min(1, t))) for x, y in zip(a, b))
U = dict(w="f2f6fb", g="a9b8cc", d="5d6a80", e="46e0ff", k="1c2230", p="f4e6c2", P="c9a978", b="6b3f22", t="d9a441")
G = dict(h="fff3cf", d="140f26", v="2e2450", V="51418a", e="ff4d3a", n="0a0714", p="fff2d0", P="d6b27a", b="2f4aa8", t="ffd25a")

def icon(god, f, n=12):
    a = 2 * math.pi * f / n; im = Image.new("RGB", (32, 32)); px = im.load(); C = {k: H(v) for k, v in (G if god else U).items()}; pulse = .5 + .5 * math.sin(a)
    for y in range(32):
        for x in range(32):
            dx, dy = x - 15.5, y - 13; r = math.hypot(dx, dy)
            if god:
                c = mix(H("3a1458"), H("12082a"), r / 19); ray = math.cos(8 * math.atan2(dy, dx) + a)
                if r < 10: c = mix(H("fff0a8"), H("f0a020"), r / 10)
                elif r < 11: c = H("a85c10")
                elif r < 16 and ray > .45 + (r - 11) * .1: c = mix(H("ffd25a"), H("8a3fa8"), (r - 11) / 5)
            else: c = mix(H("2a5f9e"), H("0a1226"), r / 15 - .12 * pulse)
            px[x, y] = c
    rows = (DRAGON if god else WOLF).strip("\n").split("\n")
    for y, l in enumerate(rows):
        for i, ch in enumerate(l):
            if ch == ".": continue
            c = C[ch]; c = mix(c, (255, 255, 255), .45 * pulse) if ch == "e" else c
            for x in (i + 2, 29 - i): px[x, y + 2] = mix(c, (0, 0, 0), .12) if x > 15 and ch not in "eP" else c
    glow = H("ffe9a0" if god else "8ff0ff")                        # light and sparks that rise from the pages
    for i, (x, s) in enumerate(((4, 0), (27, 5), (7, 8), (24, 3), (3, 10), (28, 9))):
        y = 21 - (f + s) % n * 1.6; q = (x, round(y))
        if 3 < q[1] < 22 and (f + s) % n < 10: px[q] = mix(glow, (255, 255, 255), .4)
    lo, hi, dk = (("ffe9a0", "d98b1e", "4a2408") if god else ("a8fff6", "1fa7b5", "0b2f3c"))   # same frame colours as the mod has now: teal = unique, gold = ultimate
    for i in range(32):
        for q in ((i, 0), (0, i)): px[q] = H(dk)
        for q in ((i, 31), (31, i)): px[q] = H(dk)
    for i in range(1, 31):
        px[i, 1] = px[1, i] = H(lo); px[i, 30] = px[30, i] = H(hi)
    return im

if __name__ == "__main__":
    o = sys.argv[1]; os.makedirs(o + "/anim", exist_ok=True)
    for n, g in (("summoner", False), ("lord_of_summons", True)):
        icon(g, 3).save(f"{o}/{n}.png"); s = Image.new("RGB", (32, 384)); [s.paste(icon(g, f), (0, 32 * f)) for f in range(12)]; s.save(f"{o}/anim/{n}_anim.png")
        open(f"{o}/anim/{n}_anim.png.mcmeta", "w").write('{\n  "animation": {\n    "frametime": 4,\n    "interpolate": false\n  }\n}\n')
