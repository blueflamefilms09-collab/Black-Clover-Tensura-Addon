"""Rainbow Out of Turn: they put one foot on nothing, and it holds. Then they glide sideways like a skater, one arm out, toga flying, and step off at the other end without looking. The height is that of the arch in ArchonMoves.rainbow."""
import math, os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ar
from ar import smooth, fast, blow
DURATION = 38
DASH = True
TOE = dict(arm_r=(60, 20, -50), rod=(6, 180), arm_l=(60, 50, 0), head=(12, 0, 0), body=(-4, 0, 0), leg_l=(34, 0, 0), leg_r=(-4, 0, 0))
GLIDE = dict(arm_r=(74, 62, -30), rod=(16, 180), arm_l=(100, 58, 0), head=(-8, 10, 0), body=(8, -22, 0), leg_l=(26, 0, -10), leg_r=(-24, 0, 10), hair=(-30, 0, 0), mantle=(54, 0, 0), train=(40, 0, 0), front=(-10, 0, 0))
STEP = dict(arm_r=(66, 14, -50), rod=(4, 0), arm_l=(50, 40, 0), head=(-10, 0, 0), body=(2, 0, 0), leg_l=(26, 0, -3), leg_r=(-16, 0, 3), hair=(-4, 0, 0), mantle=(14, 0, 0), train=(8, 0, 0))
L, TALL, STAND = 7.5, 2.05, -.75
def arch(t):
    """how high the arch is under them: the same as ArchonMoves.rainbow"""
    c = STAND - 6.4 * smooth((t - 15) / 11); f = max(-1, min(1, -c / L)); return TALL * math.sqrt(max(0, 1 - f * f)) * smooth((t - 1.5) / 4.5) * (1 - smooth((t - 24) / 3))
def ride(t, s):
    s = dict(s); s["root"] = (s["root"][0] + arch(t) - .07 * smooth((t - 4) / 3) * smooth((24 - t) / 3) + .03 * math.sin(t * 1.1) * smooth((t - 6) / 3) * smooth((26 - t) / 4),); q = smooth((t - 6) / 3) * smooth((24 - t) / 4) * math.sin(t * 1.5); s["mantle"] = (s["mantle"][0] + 6 * q, 5 * q, 0); s["hair"] = (s["hair"][0] + 6 * q, 4 * q, 0); return s
ar.make(globals(), (2, smooth, TOE), (6, fast, GLIDE), (21, smooth, GLIDE), (27, smooth, STEP), (38, smooth, {}), more=ride)
