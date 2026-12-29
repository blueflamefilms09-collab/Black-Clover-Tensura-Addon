"""Thin Crust: the weight goes onto the left leg, the right knee is lifted high, both fists raised beside the head, one breath of stillness; the stamp goes through the whole body. He stays low while the floes tilt. The magic is JuggernautMoves.crust."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from jg import *
DURATION = 50
UP = dict(leg_r=(88, 10, 0), leg_l=(-4, 6, 0), arm_r=(120, 40, 0), arm_l=(116, 44, 0), body=(6, 0, 0), head=(4, 0, 0), root=(.03,), spines=(-6, 0, 0)); DOWN = dict(leg_r=(24, 13, 0), leg_l=(-26, 13, 0), arm_r=(36, 34, 0), arm_l=(34, 38, 0), body=(-11, 0, 0), head=(-4, 0, 0), root=(-.16,), spines=(9, 0, 0))
pose, turns = move(50, (8, smooth, UP), (11.5, smooth, {**UP, "leg_r": (96, 10, 0), "arm_r": (128, 38, 0), "arm_l": (124, 42, 0), "root": (.05,)}), (14, snap, DOWN), (16, ease, {**DOWN, "root": (-.10,)}), (26, smooth, {**DOWN, "arm_r": (52, 40, 0), "arm_l": (50, 44, 0), "head": (4, 0, 0), "body": (-4, 0, 0), "root": (-.10,)}), (38, smooth, dict(arm_r=(40, 34, 0), arm_l=(40, 36, 0), leg_r=(6, 11, 0), leg_l=(-8, 11, 0), root=(-.03,))))
