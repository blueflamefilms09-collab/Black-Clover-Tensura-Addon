"""Shared pieces for the older armours' new looks (owner, 2026-12-28: "Start the older armours"). Built with npc_skin_guide/tools/skin_kit.Armour: one pixel is one unit, preview signs.
A look is a function that returns a filled Armour; `python3 -B tools/armour/older/show.py <group> <out.jpg>` draws before and after."""
import math, os, sys
R = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "..")); sys.path[:0] = [os.path.join(R, "npc_skin_guide/tools"), os.path.join(R, "tools/armour")]
from skin_kit import Armour, ramp
Armour.PIV = Armour.PIV | {"armorHoodDown": ("bipedBody", [0, 24, 0]),          # hides when the hood is up
                           "armorRightTail": Armour.PIV["armorRightLeg"], "armorLeftTail": Armour.PIV["armorLeftLeg"]}          # the lower back of a long robe: belongs to the chest piece, walks with the legs
FACES = ("right", "front", "left", "back")


def st(*rows, top=None, bottom=None):
    """rows 'right|front|left|back' -> the art of a box."""
    cut = [r.split("|") for r in rows]; d = {f: [c[i] for c in cut] for i, f in enumerate(FACES)}
    if top: d["top"] = top
    if bottom: d["bottom"] = bottom
    return d


def full(m, w, h, d, **over):
    """A box all in one material, single faces replaced."""
    return {"right": [m * d] * h, "left": [m * d] * h, "front": [m * w] * h, "back": [m * w] * h, "top": [m * w] * d, "bottom": [m * w] * d} | over


def body(a, *rows, inf=.3, y=12, top=None, seed=2):
    a.box("armorBody", [-4, y, -2], [8, len(rows), 4], st(*rows, top=top), inf, seed=seed)


def limb(a, bone, *rows, inf=.3, drop=0, top=None, bottom=None, seed=3, mirror=True):
    """rows of an arm or a leg, `drop` rows below its top; armorRight* is copied to the left."""
    x, y = (-8, 24) if "Arm" in bone else (-4, 12); a.box(bone, [x, y - drop - len(rows), -2], [4, len(rows), 4], st(*rows, top=top, bottom=bottom), inf, seed=seed, mirror=mirror)


def leg(a, *rows, boot=5, inf=.3):
    """12 rows: trousers, then `boot` rows of boot (a separate piece)."""
    limb(a, "armorRightLeg", *rows[:12 - boot], inf=inf); limb(a, "armorRightBoot", *rows[12 - boot:], inf=inf + .15, drop=12 - boot, bottom=[rows[-1][:4]] * 4, seed=5)


def plank(a, bone, origin, rows, rot=(0, 0, 0), pivot=None, back=None, seed=4, side=None, mirror=False, inf=0):
    """Hanging cloth, one unit thick: rows are what is seen from outside (z- for the front, z+ for the back: pass back=)."""
    w, h = len(rows[0]), len(rows); f = side or rows[0][0]; edge = lambda i: ["." if (back or rows)[j][i] == "." else (back or rows)[j][i] for j in range(h)]
    a.box(bone, origin, [w, h, 1], {"front": rows, "back": back or [r[::-1] for r in rows], "right": edge(0), "left": edge(-1), "top": [rows[0]]}, inf, list(rot), list(pivot or [origin[0] + w / 2, origin[1] + h, origin[2]]), seed=seed, mirror=mirror)


def long_back(a, x, start, z, back, tilt, front=None, hip=11, seed=4):
    """A back that reaches below the hip, from `start` down: in one piece to the hip, below it two halves that walk with the legs (in one piece the leg behind would show through)."""
    w, n = len(back[0]), len(back); k = round(start - hip); front = front or [r[::-1] for r in back]; r = (w + 1) // 2; lean = (start - hip) * math.tan(math.radians(abs(tilt)))
    def part(bone, x, top, z, b, f): e = lambda i: ["." if q[i] == "." else q[i] for q in f]; a.box(bone, [x, top - len(b), z], [len(f[0]), len(b), 1], {"back": b, "front": f, "right": e(0), "left": e(-1), "top": [f[0]]}, 0, [tilt, 0, 0], [0, top, z], seed=seed, mirror=False)
    part("armorBody", x, start, z, back[:k], front[:k]); part("armorRightTail", x, start - k, z + lean, [q[w - r:] for q in back[k:]], [q[:r] for q in front[k:]]); part("armorLeftTail", x + r, start - k, z + lean, [q[:w - r] for q in back[k:]], [q[r:] for q in front[k:]])


def flank(a, bone, origin, rows, rot=(0, 0, 0), pivot=None, seed=4, mirror=True, inf=0):
    """The same at the side: one unit wide, rows run front to back."""
    d, h = len(rows[0]), len(rows)
    a.box(bone, origin, [1, h, d], {"right": [r[::-1] for r in rows], "left": rows, "front": [r[0] for r in rows], "back": [r[-1] for r in rows], "top": [c for c in rows[0]]}, inf, list(rot), list(pivot or [origin[0] + .5, origin[1] + h, origin[2] + d / 2]), seed=seed, mirror=mirror)


def hood(a, m, edge, inner="K", point=True, seed=6):
    """A hood that is up: the face and some hair stay free."""
    side = [m * 7 + edge] * 7 + [m * 5 + edge * 2 + "."]; e = edge
    a.box("armorHead", [-4, 24, -4], [8, 8, 8], {"right": side, "left": [r[::-1] for r in side], "back": [m * 8] * 8, "top": [m * 8] * 7 + [e * 8], "front": [e * 8] + [e + inner * 6 + e] + [e + "......" + e] * 5 + [e + "......" + e]}, .8, seed=seed)
    if point:
        a.box("armorHead", [-4, 23.4, 4], [8, 6, 1], full(m, 8, 6, 1), .3, [-6, 0, 0], [0, 31, 4], seed=seed + 1)


def cowl(a, m, edge=None, fur=False):
    """The ring of cloth (or fur) round the neck."""
    e = edge or m
    a.box("armorBody", [-4.5, 22.6, -3], [9, 2, 6], {"front": [e * 9, m + "." * 0 + m * 8], "back": [m * 9] * 2, "right": [m * 6] * 2, "left": [m * 6] * 2, "top": [m * 9, m * 9, m + "." * 7 + m, m + "." * 7 + m, m + "." * 7 + m, m * 9]}, .15 if not fur else .45, seed=9)
