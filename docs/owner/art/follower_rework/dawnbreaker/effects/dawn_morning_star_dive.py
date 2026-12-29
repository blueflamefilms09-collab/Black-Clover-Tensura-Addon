"""Morning Star Dive (dash, 54 ticks, lands at 22): he crouches, the wings throw him up; high up he turns over the point of the sword and rides the morning star down, sword driven into its top; it stands in the ground, he steps down as it goes out.
The magic is DawnKnightMoves.dive (rise is the same line there)."""
from dk import *
DURATION = 54
def rise(t):
    if t < 4: return -.18 * smooth(t / 4)
    if t < 13: return -.18 + 10.2 * snap((t - 4) / 9)
    if t < 15: return 10.02
    if t < 22: return 10.02 - 7.2 * ((t - 15) / 7) ** 2.2
    if t < 31: return 2.82 + .18 * math.sin((t - 22) * 1.9) * math.exp(-(t - 22) * .5)
    return 2.82 * (1 - smooth((t - 31) / 6))
DRIVE = dict(arm_r=(78, -14, 0), aim=(0, -1, .10), both=True, arm_l=(76, -18, 0))
pose, turns = move(DURATION, (4, smooth, dict(arm_r=(20, 20, 0), aim=(-.2, -.3, .9), arm_l=(-10, 24, 0), body=(24, 0, 0), head=(-20, 0, 0), leg_r=(-34, 4, 0), leg_l=(30, 4, 0))), (7, snap, dict(arm_r=(164, 8, 0), aim=(0, 1, .1), arm_l=(6, 14, 0), head=(-26, 0, 0), body=(-4, 0, 0), leg_r=(10, 0, 0), leg_l=(16, 0, 0))), (13, line, dict(arm_r=(166, 4, 0), aim=(0, 1, .02), arm_l=(150, 10, 0), head=(-14, 0, 0), leg_r=(-18, 0, 0), leg_l=(20, 0, 0))),
                   (16, smooth, dict(DRIVE, arm_r=(110, -14, 0), body=(10, 0, 0), head=(16, 0, 0), leg_r=(-40, 6, 0), leg_l=(14, 6, 0))), (22, line, dict(DRIVE, body=(18, 0, 0), head=(14, 0, 0), leg_r=(-46, 6, 0), leg_l=(18, 6, 0))), (31, line, dict(DRIVE, body=(14, 0, 0), head=(4, 0, 0), leg_r=(-40, 6, 0), leg_l=(16, 6, 0))), (38, smooth, dict(arm_r=(50, 20, 0), aim=(-.1, -.4, .9), body=(10, 0, 0), leg_r=(-16, 2, 0), leg_l=(14, 2, 0))), (50, smooth, {}),
                   lift=rise, extra=lambda t: {"wing": (wings(t, (0, 0), (4, -34), (6, 34), (9, -22), (12, 26), (15, 10), (17, -36), (24, -30), (32, 20), (38, -8), (48, 0)), 0, 0), "cape": sway(t, 15, 24, 46, 6, 1.2, 3), "sash": sway(t, 15, 24, 30, 5, 1., 3)})
def effect(m, t): pass
if __name__ == "__main__": pose.say(16, 22, 28)
