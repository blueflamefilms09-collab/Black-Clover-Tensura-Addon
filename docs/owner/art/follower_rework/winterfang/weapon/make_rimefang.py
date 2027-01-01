"""Rimefang, second version: a big single-edged hunting knife shaped like a wolf's fang. PREVIEW ONLY. Made with the relics' weapon maker (tools/weaponkit) in Blender's Python module; saved as rimefang.blend.
WEAPONKIT=<tools/weaponkit> <python with bpy, numpy, pillow> -B make_rimefang.py        -> rimefang.{txt,png,_glow.png,blend}
Pale steel with a ground ice edge, a fuller and one rune; bone guard cut from two canines, a tuft of his own fur, leather grip, a wolf's tooth as pommel. Only the edge line, the rune and three sparks give light."""
import os, sys
sys.dont_write_bytecode = True; HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "eclipse_queen", "source"))
from kit_out import *; HERE = os.path.dirname(os.path.abspath(__file__))                     # kit_out has a HERE of its own
STEEL, BONE, FUR, SPINE = pal("5A6E8A", "A9BCD0", "D6E4F0", "F6FCFF"), pal("8A7656", "D6C4A0", "F0E4CA", "FFFAEC"), pal("8FA3C4", "D6E2F2", "F4F9FF", "FFFFFF"), pal("33415A", "5B6E8A", "8FA5BF", "C4D6E6")
ICE = "7CDCFF"; RUNE = ("..W..", ".WW..", "WW.W.", "W..WW", "...W.", "..WW.", "..W..")
wa, wb = pts((0, 9), (.12, 13), (.45, 14.5), (.72, 12), (.9, 6.5), (1, 0)), pts((0, 9.5), (.5, 9.5), (.7, 7.6), (.88, 3.4), (1, 0))

def steel(a, g, R):
    """edge line, ground ice bevel, flat, fuller, dark back; drawn in blocks of two pixels so the picture is as coarse as the follower's own"""
    h, n = a.shape[:2]; g[:] = 0
    for c in range(n):
        for r in range(h):
            C, Q = c // 2 * 2, r // 2 * 2; u, v = (C + 1) / n, (Q + 1) / h; k = (C * 7 + Q * 5) // 2 % 9
            wave = int(h * .36) // 2 * 2 - 2 * ((C // 4) % 4 == 1)                                               # the row where the ground bevel ends
            if Q < wave: col = "F2FDFF" if Q < wave // 2 else "C4EEFC" if k else "FFFFFF"
            elif Q == wave: col = "7C9CC0"
            elif .56 < v < .66 and .04 < u < .74: col = "5C7698"
            elif .66 <= v < .73 and .04 < u < .74: col = "F0F8FF"
            elif v > .90: col = "6E84A6"
            else: col = "B6C9DE" if v > .73 else "DCE8F4" if k > 1 else "C8D8E8"
            if u > .86 and Q >= wave: col = "EAF5FD" if k > 3 else "CCE2F2"                                      # rime creeps back from the point
            a[r, c, :3] = rgb(col)
            if r < 2: a[r, c, :3] = rgb("FFFFFF"); g[r, c] = [*rgb(ICE), 210]
            elif Q < wave: g[r, c] = [*rgb(ICE), 34]                                                             # the ice holds a breath of light, the steel half of that, uncoloured
            else: g[r, c] = [*a[r, c, :3], 26]
    r0, c0 = int(h * .40), int(n * .16)                                                                        # the one rune, on the flat between bevel and fuller, two pixels a stroke
    for i, row in enumerate(RUNE):
        for j, ch in enumerate(row):
            if ch == "W": y, x = r0 + j, c0 + i * 2; a[y, x:x + 2, :3] = rgb("4CC4F8"); g[y, x:x + 2] = [*rgb(ICE), 230]

def rimefang():
    w = Weapon(923); w.mote_scale = .85; path = [(0, 42), (-1.4, 66), (-1.2, 92), (2.2, 116), (9.5, 142)]
    w.blade(path, wa, wb, th=3.0, pal=STEEL, edge="a", hamon=0, seg=14, glow=ICE, lore=steel, motes=3, mote=sprite([".W.", "WcW", ".W."], {"c": "60B8E8", "W": "E8FAFF"}))
    curve(w, [(7.2, 40), (6.4, 66), (7.0, 92)], 2.6, SPINE, "horn", None, 4.4, 8, part="spine")                # a dark rib that stiffens the back
    for y, x, s in ((60, 7.6, 9), (73, 7.4, 7.5)): curve(w, [(x - 1, y - 3), (x + s * .55, y), (x + s * .8, y + s)], s * .34, BONE, "horn", None, 1.9, 4, part="tooth")       # two small teeth set in the back
    curve(w, [(3, 38), (-9, 37), (-16, 42), (-18, 51)], 4.2, BONE, "horn", None, 3.8, 7, part="guard"); curve(w, [(-3, 38), (8, 37), (14, 33), (17, 26)], 3.8, BONE, "horn", None, 3.6, 7, part="guard")     # the guard: two canines
    w.band(34, 6, 13, M("7C8CA6"), d=9)
    for x, z, l in ((-7, 4.6, 15), (0, 5.6, 21), (7, 4.6, 14), (-7, -4.6, 14), (0, -5.6, 21), (7, -4.6, 15)): curve(w, [(x, 37), (x * 1.3, 37 + l * .6), (x * 1.15, 37 + l)], 4.8, FUR, "horn", None, 2, 3, z=z, part="fur")        # a tuft of white fur over the root of the blade
    w.grip(6, 34, 10, ("8A5C3C", "5E3C28"), ("2C1A14", "5A3826", "8E6446")); w.band(3, 4, 11.5, M("CDBB98"), d=9)
    curve(w, [(1, 4), (0, -3), (-6, -11)], 4.2, BONE, "horn", None, 3.6, 5, part="pommel")                     # the pommel: one more tooth
    return w

if __name__ == "__main__": save(rimefang(), "rimefang", HERE, 20, pulse="FFFFFF 0.10 1.2 2.2", most=480)      # the bake takes his weapon light down to three tenths
