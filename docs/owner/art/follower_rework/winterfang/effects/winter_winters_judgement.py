"""Winter's Judgement: both blades are turned round in the fists, lifted high and driven into the ground on bent knees; she stays down and pushes while the glacier comes, looks up at it, pulls the blades out and stands. The magic is WinterMoves.judgement."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from wk import *
DURATION = 90
HIGH = dict(arm_r=(-158, -10, 180), arm_l=(-158, -10, 180), body=(12, 0, 0), head=(16, 0, 0), leg_r=(-16, 6, 0), leg_l=(16, 6, 0), root=(.02,), tail=(14, 0, 0))
DOWN = dict(arm_r=(-66, -4, 180), arm_l=(-66, -4, 180), body=(-26, 0, 0), head=(-4, 0, 0), leg_r=(-50, 8, 0), leg_l=(46, 8, 0), root=(-.34,), tail=(26, 0, 0), mane=(-10, 0, 0))
pose, turns = move(90, (5.5, smooth, HIGH), (6.6, smooth, {**HIGH, "arm_r": (-166, -10, 180), "arm_l": (-166, -10, 180)}), (8.4, snap, DOWN), (13, smooth, {**DOWN, "root": (-.36,), "head": (4, 0, 0)}), *[(t, smooth, {**DOWN, "body": (-26 - 3 * (t % 4 // 2), 0, 0), "head": (14, 0, 0), "tail": (22, 6 * (-1) ** (t // 2), 0)}) for t in range(16, 34, 2)], (40, smooth, {**DOWN, "head": (22, 0, 0)}), (60, smooth, {**DOWN, "head": (20, 8, 0)}), (66, smooth, HIGH | dict(arm_r=(-80, -14, 180), arm_l=(-80, -14, 180), body=(0, 0, 0), head=(6, 0, 0))), (76, smooth, dict(arm_r=(-10, 30, 90), arm_l=(-10, 30, 90), head=(8, 0, 0))))
