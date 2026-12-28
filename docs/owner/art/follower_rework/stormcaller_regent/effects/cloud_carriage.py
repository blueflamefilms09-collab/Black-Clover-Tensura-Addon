"""Cloud Carriage: they step up on the footboard, reins in the left hand, the sceptre held forward like a whip, knees soft, the mantle blows; at the end they step off and the carriage runs on. The height is that of the floor in StormcallerMoves.carriage."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import sc, math
DURATION = 36
from sc import smooth
DASH = True
CALL = dict(arm_r=(150, 10, 0), rod=(20, 0), arm_l=(60, 0, -36), head=(4, 0, 0), body=(-4, 0, 0))
DRIVE = dict(arm_r=(104, 8, -6), rod=(52, 0), arm_l=(72, -8, -16), head=(-8, 0, 0), body=(9, 0, 0), leg_l=(20, 0, -6), leg_r=(-16, 0, 6), hair=(-16, 0, 0), mantle=(42, 0, 0), train=(30, 0, 0))
STEP = dict(arm_r=(70, 14, -20), rod=(16, 0), arm_l=(40, 26, -36), body=(4, 0, 0), leg_l=(34, 0, -3), leg_r=(-22, 0, 3), hair=(4, 0, 0), mantle=(16, 0, 0), root=(-.04,))
rows = ((4, smooth, CALL), (8, smooth, DRIVE), (22, smooth, DRIVE), (27, smooth, STEP), (36, smooth, {}))
sc.make(globals(), *rows)
def state(t): s = sc.at(t, *rows); s["root"] = (s["root"][0] + (.93 + .05 * math.sin(t * 1.7) * smooth((t - 7) / 2)) * smooth((t - 2.5) / 4) * (1 - smooth((t - 22) / 4.5)),); return s
def HIDE(t): return ["weapon_l", "weapon_turn"] if 2.5 <= t < 29 else []
