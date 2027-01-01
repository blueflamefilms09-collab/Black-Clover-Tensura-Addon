"""Abyss Harpooner: feet wide like on a rolling deck, slow heavy breath. They level the harpoon as for a throw and look down as if the ground were deep water, and point and eyes follow something large that swims by under them; it is gone, and the point comes up. Then the free hand takes the chain on the coat and hauls it twice, and the lure on the hood nods after it."""
import math
import numpy as np
TICKS = 480
REST = (-31.4, 31.6, 9.5)      # the harpoon arm as it rests in the look
def ease(t, a, b): x = min(1., max(0., (t - a) / (b - a))); return x * x * x * (x * (6 * x - 15) + 10)
def hold(t, a, b, c, d): return ease(t, a, b) - ease(t, c, d)
def turn(x, y, z):      # a ModelPart's turn: z after y after x
    (a, x), (b, y), (c, z) = ((math.cos(math.radians(v)), math.sin(math.radians(v))) for v in (x, y, z)); return np.array([[c * b, c * y * x - z * a, c * y * a + z * x], [z * b, z * y * x + c * a, z * y * a - c * x], [-y, b * x, b * a]])
def angles(r): return tuple(math.degrees(v) for v in (math.atan2(r[2, 1], r[2, 2]), -math.asin(max(-1., min(1., r[2, 0]))), math.atan2(r[1, 0], r[0, 0])))
def held(arm, down, yaw): return angles(turn(*(r + a for r, a in zip(REST, arm))).T @ turn(down, yaw, 0) @ turn(*REST))       # the turn of the harpoon in the fist that points it so far lower and further in, whatever the arm does
def idle(t):
    breath, late = (math.sin(math.tau * 6 * (t - l) / TICKS) for l in (0, 12)); roll = math.sin(math.tau * 2 * t / TICKS)      # the deck rolls
    aim, swim = hold(t, 30, 82, 196, 250), hold(t, 92, 172, 206, 256); eye = hold(t, 22, 66, 190, 236)
    grab = hold(t, 286, 326, 404, 446); haul = hold(t, 334, 348, 354, 368) + hold(t, 372, 386, 392, 406); nod = hold(t, 338, 354, 360, 384) + hold(t, 376, 392, 398, 424)
    arm = (1.2 * late - 34 * aim, -6 * aim, 1.2 * breath + 4 * aim)
    return {"arm_r": arm, "arm_l": (-2 + 1.2 * late + 5 * aim - 26 * grab + 9 * haul, 34 * grab, -7 - 1.6 * breath - 8 * aim + 8 * grab), "leg_r": (4, 4, 9), "leg_l": (-3, -4, -9),
            "head": (1.2 * breath + 12 * eye + 4 * grab - 3 * nod, 17 * eye - 25 * swim + 5 * grab, .8 * roll - 3 * swim), "body": (1.2 + .8 * breath + 1.6 * aim - 1.6 * haul, 0, .8 * roll),
            "turns": {"weapon": held(arm, 22 * aim, 10 * aim - 34 * swim), "chain": (-6 * grab - 7 * haul, 0, 0), "lure": (5 * nod, 0, 0), "braid": (-18 * grab - 14 * swim, 0, 0), "beard": (-7 * grab, 0, 0)}}
