"""Game files of dungeon monster group 1: rest-pose model, texture, glow sheet and the eight clips of each, from the approved looks in group1.py.
    python3 -B tools/dungeon_monsters/build_group1.py            writes the mod files
    python3 -B tools/dungeon_monsters/build_group1.py <out.jpg>  also draws a sheet of key frames
Moves are written the vanilla way (arm x < 0 = forward, body x > 0 = leans forward); GeoDraw turns x and z the other way round, so save() flips them. Made by script, not in Blockbench."""
import json, os, sys
import numpy as np
from PIL import Image, ImageDraw
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import group1  # noqa: E402
from group1 import ROOT  # noqa: E402
from skin_render import draw, faces, box_uv, rot  # noqa: E402
A = os.path.join(ROOT, "src/main/resources/assets/anime_multiverse"); D = os.path.join(ROOT, "src/main/resources/data/anime_multiverse/mega/foundry")
# draft -> id, name, road, faction, archetype, abilities, height in blocks, glow colour, glowing letters, inspired by
MOBS = {
    "goblin": ("goblin_raider", "Goblin Raider", "abyssal", "goblin", "brute", ["lunge", "shield_wall"], 1.5, "#ffd23a", "y", "GoblinSlayer"),
    "skeleton": ("grave_guard", "Grave Guard", "abyssal", "undead", "tank", ["shield_wall", "shield_bash"], 2.0, "#59e0d0", "c", "DarkSouls"),
    "slime": ("swallower_slime", "Swallower Slime", "holy", "slime", "tank", ["leap_slam", "acid_spit"], 1.2, "#ff9a3c", "c", "Tensura"),
    "wolf": ("bonemask_wolf", "Bonemask Wolf", "abyssal", "beast", "skirmisher", ["pounce", "vampiric_bite"], 1.4, "#ff7a2a", "y", "Tensura"),
    "bandit": ("stair_cutpurse", "Stair Cutpurse", "abyssal", "goblin", "assassin", ["shadow_step", "lunge"], 2.0, "#e8b23a", "e", "EldenRing"),
    "knight": ("hollow_knight", "Hollow Knight", "abyssal", "undead", "tank", ["shield_bash", "bulwark", "war_cry"], 2.15, "#8fe6ff", "c", "DarkSouls")}


def biped(attack, cast, big, death=None, walk=26, run=42, lean=8, arms=7, gait=1.0):
    """Clips of a two-legged one; attack / cast / big = its own tracks {bone: {channel: {time: xyz}}}."""
    def legs(t, a): return {"leg_r": {"r": {0: (a, 0, 0), t / 2: (-a, 0, 0), t: (a, 0, 0)}}, "leg_l": {"r": {0: (-a, 0, 0), t / 2: (a, 0, 0), t: (-a, 0, 0)}}}
    def bob(t, h): return {"p": {0: (0, 0, 0), t / 4: (0, h, 0), t / 2: (0, 0, 0), t * .75: (0, h, 0), t: (0, 0, 0)}}
    def sway(t, a, l, roll): return {"r": {0: (l, a, roll), t / 2: (l, -a, -roll), t: (l, a, roll)}}
    w, r = gait, gait * .6
    fall = death or {"root": {"r": {0: (0, 0, 0), .5: (6, 0, 2), 1.0: (-12, 0, -3), 1.7: (-84, 0, -4), 1.9: (-80, 0, -4), 2.1: (-86, 0, -4), 2.8: (-86, 0, -4)}, "p": {0: (0, 0, 0), 1.0: (0, 0, 1), 1.7: (0, 2, 4), 2.8: (0, 2, 4)}},
                     "head": {"r": {0: (0, 0, 0), .5: (22, 0, 6), 1.2: (-10, 0, 0), 1.75: (24, 10, 0), 2.1: (4, 18, 0), 2.8: (4, 18, 0)}},
                     "arm_r": {"r": {0: (0, 0, 0), .6: (18, 0, 12), 1.7: (30, 0, 60), 2.8: (34, 0, 66)}}, "arm_l": {"r": {0: (0, 0, 0), .6: (18, 0, -12), 1.7: (30, 0, -50), 2.8: (34, 0, -58)}},
                     "leg_r": {"r": {0: (0, 0, 0), .6: (20, 0, 0), 1.7: (-26, 0, 6), 2.1: (0, 0, 6), 2.8: (0, 0, 6)}}, "leg_l": {"r": {0: (0, 0, 0), .6: (-8, 0, 0), 1.8: (-14, 0, -8), 2.2: (0, 0, -8), 2.8: (0, 0, -8)}}}
    return {
        "idle": (3.2, True, {"body": {"r": {0: (0, 0, 0), 1.6: (1.8, 0, 0), 3.2: (0, 0, 0)}, "p": {0: (0, 0, 0), 1.6: (0, -.35, 0), 3.2: (0, 0, 0)}}, "head": {"r": {0: (0, 0, 0), .8: (0, 9, 0), 1.5: (2, 9, 2), 2.2: (0, -12, 0), 2.8: (0, -12, -2), 3.2: (0, 0, 0)}},
                             "arm_r": {"r": {0: (0, 0, 0), 1.7: (-4, 0, 2), 3.2: (0, 0, 0)}}, "arm_l": {"r": {0: (0, 0, 0), 1.5: (-3, 0, -2), 3.2: (0, 0, 0)}}}),
        "walk": (w, True, {**legs(w, walk), "root": bob(w, .7), "body": sway(w, 5, 2, 1.5), "head": {"r": {0: (-2, -5, 0), w / 2: (-2, 5, 0), w: (-2, -5, 0)}},
                           "arm_r": {"r": {0: (-arms, 0, 0), w / 2: (arms, 0, 0), w: (-arms, 0, 0)}}, "arm_l": {"r": {0: (arms, 0, 0), w / 2: (-arms, 0, 0), w: (arms, 0, 0)}}}),
        "run": (r, True, {**legs(r, run), "root": bob(r, 1.6), "body": sway(r, 8, lean, 2), "head": {"r": {0: (-lean, -8, 0), r / 2: (-lean, 8, 0), r: (-lean, -8, 0)}},
                          "arm_r": {"r": {0: (-2 * arms, 0, 0), r / 2: (2 * arms, 0, 0), r: (-2 * arms, 0, 0)}}, "arm_l": {"r": {0: (2 * arms, 0, 0), r / 2: (-2 * arms, 0, 0), r: (2 * arms, 0, 0)}}}),
        "attack": (.9, False, attack), "cast": (1.2, True, cast), "cast_big": (2.4, False, big),
        "hurt": (.5, False, {"body": {"r": {0: (0, 0, 0), .1: (-16, 8, 3), .5: (0, 0, 0)}, "p": {0: (0, 0, 0), .1: (0, 0, 1.5), .5: (0, 0, 0)}}, "head": {"r": {0: (0, 0, 0), .14: (-14, -10, 0), .5: (0, 0, 0)}}, "leg_l": {"r": {0: (0, 0, 0), .12: (16, 0, 0), .5: (0, 0, 0)}}, "arm_r": {"r": {0: (0, 0, 0), .12: (20, 0, 12), .5: (0, 0, 0)}}}),
        "death": (2.8, False, fall)}


STEP = {"leg_r": {"r": {0: (0, 0, 0), .2: (10, 0, 0), .37: (-26, 0, 0), .6: (-20, 0, 0), .9: (0, 0, 0)}}, "leg_l": {"r": {0: (0, 0, 0), .2: (-6, 0, 0), .37: (24, 0, 0), .6: (18, 0, 0), .9: (0, 0, 0)}}}
SLAM = {"leg_r": {"r": {0: (0, 0, 0), 1.6: (12, 0, 0), 1.9: (-30, 0, 0), 2.4: (0, 0, 0)}}, "leg_l": {"r": {0: (0, 0, 0), 1.6: (-12, 0, 0), 1.9: (26, 0, 0), 2.4: (0, 0, 0)}}}


def goblin():        # hops from foot to foot, chops from over its head, hides behind its shield
    c = biped({**STEP, "arm_r": {"r": {0: (0, 0, 0), .2: (-112, 0, -10), .37: (30, 0, 10), .5: (34, 0, 10), .9: (0, 0, 0)}}, "body": {"r": {0: (0, 0, 0), .2: (-18, -16, 0), .37: (20, 18, 0), .6: (16, 12, 0), .9: (0, 0, 0)}, "p": {0: (0, 0, 0), .2: (0, 1.5, 1), .37: (0, -1.5, -3), .9: (0, 0, 0)}}, "arm_l": {"r": {0: (0, 0, 0), .2: (18, 0, -10), .37: (-6, 0, 0), .9: (0, 0, 0)}}},
              {"arm_l": {"r": {0: (-26, 18, 8), .6: (-30, 20, 8), 1.2: (-26, 18, 8)}}, "body": {"r": {0: (12, 14, 0), .6: (15, 14, 0), 1.2: (12, 14, 0)}, "p": {0: (0, -2, 0), .6: (0, -2.5, 0), 1.2: (0, -2, 0)}}, "head": {"r": {0: (-6, -10, 4), .3: (-6, -10, -4), .6: (-6, -10, 4), .9: (-6, -10, -4), 1.2: (-6, -10, 4)}}, "leg_r": {"r": {0: (-24, 0, 0), 1.2: (-24, 0, 0)}}, "leg_l": {"r": {0: (20, 0, 0), 1.2: (20, 0, 0)}}},
              {**SLAM, "arm_r": {"r": {0: (0, 0, 0), .8: (-60, 0, 0), 1.6: (-120, 0, -12), 1.9: (32, 0, 8), 2.4: (0, 0, 0)}}, "body": {"r": {0: (0, 0, 0), 1.6: (-22, -20, 0), 1.9: (24, 16, 0), 2.4: (0, 0, 0)}}}, walk=34, run=52, lean=14, gait=.8)
    for k, h in (("walk", 2.0), ("run", 3.2)):
        t = c[k][0]; c[k][2]["root"] = {"p": {0: (0, 0, 0), t / 4: (0, h, 0), t / 2: (0, 0, 0), t * .75: (0, h, 0), t: (0, 0, 0)}, "r": {0: (0, 0, 4), t / 2: (0, 0, -4), t: (0, 0, 4)}}
    return c


def skeleton():      # stiff, short steps; thrusts the spear past the shield; falls to pieces
    apart = {"body": {"p": {0: (0, 0, 0), .4: (0, .5, 0), 1.0: (0, -10, 0), 1.1: (0, -9.4, 0), 1.25: (0, -10, 0), 2.8: (0, -10.2, 0)}, "r": {0: (0, 0, 0), .4: (-6, 0, 0), 1.0: (10, 0, 0), 1.9: (62, 0, 8), 2.05: (56, 0, 8), 2.2: (62, 0, 8), 2.8: (62, 0, 8)}},
             "head": {"p": {0: (0, 0, 0), .5: (0, 1, 0), 1.0: (2, -4, -5), 1.4: (6, -10, -4), 2.8: (7, -10, -3)}, "r": {0: (0, 0, 0), .5: (-14, 0, 0), 1.0: (30, 30, 40), 1.6: (20, 60, 100), 2.8: (20, 64, 112)}},
             "leg_r": {"r": {0: (0, 0, 0), .4: (0, 0, 0), 1.0: (-86, 24, 0), 2.8: (-88, 26, 0)}, "p": {0: (0, 0, 0), 1.0: (0, -9.5, 0), 2.8: (0, -9.5, 0)}}, "leg_l": {"r": {0: (0, 0, 0), .4: (0, 0, 0), 1.0: (-82, -30, 0), 2.8: (-88, -34, 0)}, "p": {0: (0, 0, 0), 1.0: (0, -9.5, 0), 2.8: (0, -9.5, 0)}},
             "arm_r": {"r": {0: (0, 0, 0), .8: (30, 0, 20), 1.2: (50, 0, 60), 2.8: (52, 0, 64)}}, "arm_l": {"r": {0: (0, 0, 0), .8: (36, 0, -20), 1.3: (46, 0, -54), 2.8: (48, 0, -58)}}}
    c = biped({**STEP, "arm_r": {"r": {0: (0, 0, 0), .2: (24, 0, 6), .37: (-34, 0, -4), .55: (-32, 0, -4), .9: (0, 0, 0)}, "p": {0: (0, 0, 0), .2: (0, 1, 5), .37: (0, 1, -6), .55: (0, 1, -5), .9: (0, 0, 0)}}, "spear": {"r": {0: (0, 0, 0), .2: (34, 0, 0), .37: (66, 0, 0), .55: (64, 0, 0), .9: (0, 0, 0)}}, "body": {"r": {0: (0, 0, 0), .2: (-4, -26, 0), .37: (14, 22, 0), .55: (12, 20, 0), .9: (0, 0, 0)}}, "arm_l": {"r": {0: (0, 0, 0), .37: (8, 0, -14), .9: (0, 0, 0)}}},
              {"arm_l": {"r": {0: (-22, 16, 0), .6: (-24, 16, 0), 1.2: (-22, 16, 0)}, "p": {0: (0, -2, -1), 1.2: (0, -2, -1)}}, "body": {"r": {0: (10, 20, 0), .6: (12, 20, 0), 1.2: (10, 20, 0)}, "p": {0: (0, -1.5, 0), 1.2: (0, -1.5, 0)}}, "leg_r": {"r": {0: (22, 0, 0), 1.2: (22, 0, 0)}}, "leg_l": {"r": {0: (-24, 0, 0), 1.2: (-24, 0, 0)}}, "head": {"r": {0: (4, -18, 0), 1.2: (4, -18, 0)}}},
              {**SLAM, "arm_l": {"r": {0: (0, 0, 0), 1.6: (30, 0, -20), 1.9: (-50, 20, 0), 2.4: (0, 0, 0)}}, "body": {"r": {0: (0, 0, 0), 1.6: (-10, -28, 0), 1.9: (18, 30, 0), 2.4: (0, 0, 0)}}}, apart, walk=20, run=32, lean=5, arms=4, gait=1.1)
    return c


def bandit():        # low and quick; two cuts, one from each side
    return biped({**STEP, "arm_r": {"r": {0: (0, 0, 0), .16: (-10, 60, 24), .37: (-20, -64, 0), .55: (-10, -50, 0), .9: (0, 0, 0)}}, "arm_l": {"r": {0: (0, 0, 0), .3: (-50, -56, -20), .5: (-46, 62, 0), .66: (-40, 50, 0), .9: (0, 0, 0)}}, "body": {"r": {0: (0, 0, 0), .16: (8, -34, 0), .37: (16, 30, 0), .52: (14, -22, 0), .9: (0, 0, 0)}, "p": {0: (0, 0, 0), .37: (0, -2, -3), .9: (0, 0, 0)}}, "head": {"r": {0: (0, 0, 0), .16: (0, 26, 0), .37: (-6, -22, 0), .52: (-6, 16, 0), .9: (0, 0, 0)}}},
                 {"body": {"r": {0: (26, 0, 0), .6: (28, 0, 0), 1.2: (26, 0, 0)}, "p": {0: (0, -4, 0), .6: (0, -4.5, 0), 1.2: (0, -4, 0)}}, "head": {"r": {0: (-24, 0, 0), 1.2: (-24, 0, 0)}}, "arm_r": {"r": {0: (70, 0, 24), .6: (74, 0, 26), 1.2: (70, 0, 24)}}, "arm_l": {"r": {0: (60, 0, -24), .6: (64, 0, -26), 1.2: (60, 0, -24)}}, "leg_r": {"r": {0: (-46, 0, 0), 1.2: (-46, 0, 0)}, "p": {0: (0, -2, 0), 1.2: (0, -2, 0)}}, "leg_l": {"r": {0: (44, 0, 0), 1.2: (44, 0, 0)}, "p": {0: (0, -2, 0), 1.2: (0, -2, 0)}}},
                 {**SLAM, "arm_r": {"r": {0: (0, 0, 0), 1.6: (-70, 60, 0), 1.9: (-20, -60, 0), 2.4: (0, 0, 0)}}, "arm_l": {"r": {0: (0, 0, 0), 1.6: (-80, -60, 0), 1.9: (-40, 60, 0), 2.4: (0, 0, 0)}}, "body": {"r": {0: (0, 0, 0), 1.6: (-12, 0, 0), 1.9: (22, 0, 0), 2.4: (0, 0, 0)}}}, walk=32, run=54, lean=20, arms=9, gait=.9)


def knight():        # heavy; a wide cut with the whole body, the shield first; sinks to its knees
    kneel = {"root": {"p": {0: (0, 0, 0), .8: (0, -5, 0), .95: (0, -4.6, 0), 1.4: (0, -5, 0), 2.1: (0, 4, 0), 2.8: (0, 4, 0)}, "r": {0: (0, 0, 0), 1.4: (0, 0, 0), 2.1: (74, 0, 6), 2.25: (70, 0, 6), 2.4: (74, 0, 6), 2.8: (74, 0, 6)}},
             "leg_r": {"r": {0: (0, 0, 0), .8: (52, 0, 0), 1.4: (52, 0, 0), 2.2: (8, 0, 0), 2.8: (8, 0, 0)}}, "leg_l": {"r": {0: (0, 0, 0), .8: (-46, 0, 0), 1.4: (-46, 0, 0), 2.2: (4, 0, 0), 2.8: (4, 0, 0)}},
             "body": {"r": {0: (0, 0, 0), .8: (18, 0, 0), 1.4: (24, 0, 0), 2.2: (4, 0, 0), 2.8: (4, 0, 0)}}, "head": {"r": {0: (0, 0, 0), .8: (24, 0, 0), 1.4: (34, 0, 0), 2.2: (-6, 20, 0), 2.8: (-6, 20, 0)}}, "arm_r": {"r": {0: (0, 0, 0), .8: (10, 0, 14), 2.2: (-60, 0, 30), 2.8: (-60, 0, 30)}}, "arm_l": {"r": {0: (0, 0, 0), .8: (20, 0, -10), 2.2: (-40, 0, -30), 2.8: (-40, 0, -30)}}}
    return biped({**STEP, "arm_r": {"r": {0: (0, 0, 0), .2: (-46, 60, 30), .37: (-50, -58, 0), .55: (-40, -50, 0), .9: (0, 0, 0)}}, "body": {"r": {0: (0, 0, 0), .2: (-6, -40, 0), .37: (10, 38, 0), .55: (10, 34, 0), .9: (0, 0, 0)}}, "head": {"r": {0: (0, 0, 0), .2: (0, 30, 0), .37: (-4, -28, 0), .9: (0, 0, 0)}}, "arm_l": {"r": {0: (0, 0, 0), .37: (10, -20, -16), .9: (0, 0, 0)}}},
                 {"arm_l": {"r": {0: (-30, 22, 6), .6: (-32, 22, 6), 1.2: (-30, 22, 6)}}, "body": {"r": {0: (8, 26, 0), .6: (10, 26, 0), 1.2: (8, 26, 0)}, "p": {0: (0, -1, 0), 1.2: (0, -1, 0)}}, "head": {"r": {0: (2, -24, 0), 1.2: (2, -24, 0)}}, "leg_l": {"r": {0: (-24, 0, 0), 1.2: (-24, 0, 0)}}, "leg_r": {"r": {0: (22, 0, 0), 1.2: (22, 0, 0)}}},
                 {**SLAM, "arm_r": {"r": {0: (0, 0, 0), .8: (-90, 0, 0), 1.6: (-138, 0, 0), 1.9: (20, 0, 0), 2.4: (0, 0, 0)}}, "body": {"r": {0: (0, 0, 0), 1.6: (-16, 0, 0), 1.9: (20, 0, 0), 2.4: (0, 0, 0)}}}, kneel, walk=22, run=34, lean=6, arms=5, gait=1.2)


def wolf():
    L = ("leg_r", "leg_l", "hind_r", "hind_l")
    def gait(t, a, ph): return {b: {"r": {round(t * k / 8, 3): (a * float(np.cos(2 * np.pi * (k / 8 + p))), 0, 0) for k in range(9)}} for b, p in zip(L, ph)}
    def pose(b, v, t=1.2): return {b: {"r": {0: v, t: v}}}
    return {
        "idle": (3.2, True, {"body": {"p": {0: (0, 0, 0), 1.6: (0, -.4, 0), 3.2: (0, 0, 0)}}, "neck": {"r": {0: (0, 0, 0), 1.6: (5, 0, 0), 3.2: (0, 0, 0)}}, "head": {"r": {0: (0, 0, 0), .9: (0, 16, 4), 1.6: (0, 16, 4), 2.3: (0, -14, -4), 2.8: (0, -14, -4), 3.2: (0, 0, 0)}}, "jaw": {"r": {0: (0, 0, 0), .8: (8, 0, 0), 1.6: (0, 0, 0), 2.4: (8, 0, 0), 3.2: (0, 0, 0)}}, "tail": {"r": {0: (0, -8, 0), 1.6: (4, 8, 0), 3.2: (0, -8, 0)}}}),
        "walk": (1.0, True, {**gait(1.0, 26, (0, .5, .5, 0)), "body": {"p": {0: (0, 0, 0), .25: (0, .7, 0), .5: (0, 0, 0), .75: (0, .7, 0), 1.0: (0, 0, 0)}, "r": {0: (0, 0, 2), .5: (0, 0, -2), 1.0: (0, 0, 2)}}, "neck": {"r": {0: (10, 0, 0), .25: (14, 0, 0), .5: (10, 0, 0), .75: (14, 0, 0), 1.0: (10, 0, 0)}}, "tail": {"r": {0: (6, -10, 0), .5: (6, 10, 0), 1.0: (6, -10, 0)}}}),
        "run": (.55, True, {**gait(.55, 50, (0, .08, .5, .58)), "body": {"p": {0: (0, 0, 0), .14: (0, 2.6, 0), .3: (0, .6, 0), .42: (0, 2, 0), .55: (0, 0, 0)}, "r": {0: (8, 0, 0), .27: (-9, 0, 0), .55: (8, 0, 0)}}, "neck": {"r": {0: (6, 0, 0), .27: (24, 0, 0), .55: (6, 0, 0)}}, "tail": {"r": {0: (-10, 0, 0), .27: (24, 0, 0), .55: (-10, 0, 0)}}}),
        "attack": (.9, False, {"body": {"p": {0: (0, 0, 0), .2: (0, -2, 3), .37: (0, 2, -6), .55: (0, .5, -4), .9: (0, 0, 0)}, "r": {0: (0, 0, 0), .2: (8, 0, 0), .37: (-12, 0, 0), .9: (0, 0, 0)}}, "neck": {"r": {0: (0, 0, 0), .2: (-24, 0, 0), .37: (22, 0, 0), .5: (16, 0, 12), .65: (16, 0, -12), .9: (0, 0, 0)}}, "jaw": {"r": {0: (0, 0, 0), .2: (34, 0, 0), .33: (38, 0, 0), .39: (-16, 0, 0), .65: (-16, 0, 0), .9: (0, 0, 0)}},
                               "leg_r": {"r": {0: (0, 0, 0), .2: (24, 0, 0), .37: (-50, 0, 0), .6: (-10, 0, 0), .9: (0, 0, 0)}}, "leg_l": {"r": {0: (0, 0, 0), .2: (24, 0, 0), .37: (-42, 0, 0), .6: (-6, 0, 0), .9: (0, 0, 0)}}, "hind_r": {"r": {0: (0, 0, 0), .2: (-26, 0, 0), .37: (34, 0, 0), .9: (0, 0, 0)}}, "hind_l": {"r": {0: (0, 0, 0), .2: (-26, 0, 0), .37: (28, 0, 0), .9: (0, 0, 0)}}}),
        "cast": (1.2, True, {"body": {"p": {0: (0, -3, 1), .3: (.3, -3, 1), .6: (0, -3.3, 1), .9: (-.3, -3, 1), 1.2: (0, -3, 1)}, "r": {0: (12, 0, 0), 1.2: (12, 0, 0)}}, "neck": {"r": {0: (16, 0, 0), .6: (18, 0, 0), 1.2: (16, 0, 0)}}, "head": {"r": {0: (-22, 0, 0), 1.2: (-22, 0, 0)}}, "jaw": {"r": {0: (20, 0, 0), .15: (26, 0, 0), .3: (20, 0, 0), .6: (26, 0, 0), .9: (20, 0, 0), 1.2: (20, 0, 0)}}, "tail": {"r": {0: (-30, 0, 0), 1.2: (-30, 0, 0)}}, **pose("leg_r", (-46, 0, 0)), **pose("leg_l", (-40, 0, 0)), **pose("hind_r", (-16, 0, 0)), **pose("hind_l", (-22, 0, 0))}),
        "cast_big": (2.4, False, {"neck": {"r": {0: (0, 0, 0), .7: (-46, 0, 0), 1.8: (-50, 0, 0), 2.4: (0, 0, 0)}}, "head": {"r": {0: (0, 0, 0), .7: (-26, -12, 0), 1.8: (-28, -12, 0), 2.4: (0, 0, 0)}}, "jaw": {"r": {0: (0, 0, 0), .7: (24, 0, 0), 1.8: (30, 0, 0), 2.4: (0, 0, 0)}}, "body": {"r": {0: (0, 0, 0), .7: (-8, 0, 0), 1.8: (-8, 0, 0), 2.4: (0, 0, 0)}}, "leg_r": {"r": {0: (0, 0, 0), .7: (8, 0, 0), 1.8: (8, 0, 0), 2.4: (0, 0, 0)}}, "leg_l": {"r": {0: (0, 0, 0), .7: (8, 0, 0), 1.8: (8, 0, 0), 2.4: (0, 0, 0)}}}),
        "hurt": (.5, False, {"body": {"r": {0: (0, 0, 0), .1: (-8, 10, 6), .5: (0, 0, 0)}, "p": {0: (0, 0, 0), .1: (0, 0, 2), .5: (0, 0, 0)}}, "head": {"r": {0: (0, 0, 0), .12: (-20, 14, 0), .5: (0, 0, 0)}}, "jaw": {"r": {0: (0, 0, 0), .12: (26, 0, 0), .5: (0, 0, 0)}}}),
        "death": (2.8, False, {"root": {"r": {0: (0, 0, 0), .4: (0, 0, -6), 1.2: (0, 0, 84), 1.35: (0, 0, 79), 1.5: (0, 0, 86), 2.8: (0, 0, 86)}, "p": {0: (0, 0, 0), 1.2: (10, 4, 0), 2.8: (10, 4, 0)}}, "head": {"r": {0: (0, 0, 0), .4: (-24, 0, 0), 1.2: (12, 0, 0), 2.8: (18, 0, 0)}}, "jaw": {"r": {0: (0, 0, 0), .4: (30, 0, 0), 2.8: (10, 0, 0)}}, **{b: {"r": {0: (0, 0, 0), .4: (14, 0, 0), 1.3: (-24 if i % 2 else 20, 0, 0), 2.8: (-14 if i % 2 else 12, 0, 0)}} for i, b in enumerate(L)}})}


def slime():
    def hop(t, h): return {"root": {"p": {0: (0, 0, 0), t * .25: (0, 0, 0), t * .55: (0, h, 0), t * .85: (0, 0, 0), t: (0, 0, 0)}, "s": {0: (1.06, .92, 1.06), t * .2: (1.2, .7, 1.2), t * .4: (.86, 1.2, .86), t * .6: (.96, 1.04, .96), t * .88: (1.2, .72, 1.2), t: (1.06, .92, 1.06)}}, "inside": {"p": {0: (0, 0, 0), t * .3: (0, -1, 0), t * .55: (0, -1, 1), t * .85: (0, 2.5, 0), t: (0, 0, 0)}, "r": {0: (0, 0, 0), t * .5: (8, 0, 6), t: (0, 0, 0)}}}
    return {
        "idle": (3.2, True, {"root": {"s": {0: (1, 1, 1), 1.6: (1.05, .93, 1.05), 3.2: (1, 1, 1)}}, "inside": {"r": {0: (0, -7, 0), 1.6: (4, 7, 4), 3.2: (0, -7, 0)}, "p": {0: (0, 0, 0), 1.6: (0, .8, 0), 3.2: (0, 0, 0)}}}),
        "walk": (1.0, True, hop(1.0, 5)), "run": (.7, True, hop(.7, 7)),
        "attack": (.9, False, {"root": {"s": {0: (1, 1, 1), .2: (.84, 1.32, .84), .37: (1.26, .7, 1.34), .6: (.96, 1.06, .96), .9: (1, 1, 1)}, "p": {0: (0, 0, 0), .2: (0, 1, 2), .37: (0, 0, -7), .6: (0, 0, -3), .9: (0, 0, 0)}, "r": {0: (0, 0, 0), .2: (-14, 0, 0), .37: (16, 0, 0), .9: (0, 0, 0)}}}),
        "cast": (1.2, True, {"root": {"s": {0: (1.16, .78, 1.16), .3: (1.2, .74, 1.12), .6: (1.16, .78, 1.16), .9: (1.12, .74, 1.2), 1.2: (1.16, .78, 1.16)}}, "inside": {"r": {0: (0, 0, 0), 1.2: (0, 360, 0)}}}),
        "cast_big": (2.4, False, {"root": {"s": {0: (1, 1, 1), 1.6: (1.3, .62, 1.3), 1.9: (.8, 1.4, .8), 2.4: (1, 1, 1)}}}),
        "hurt": (.5, False, {"root": {"s": {0: (1, 1, 1), .08: (1.16, .82, 1.16), .22: (.92, 1.1, .92), .36: (1.05, .95, 1.05), .5: (1, 1, 1)}}}),
        "death": (2.8, False, {"body": {"s": {0: (1, 1, 1), .4: (.86, 1.24, .86), 1.0: (1.4, .4, 1.4), 1.8: (1.6, .12, 1.6), 2.8: (1.7, .06, 1.7)}}, "inside": {"p": {0: (0, 0, 0), .4: (0, 1, 0), 1.1: (0, -1, 0), 2.8: (0, -1, 0)}, "r": {0: (0, 0, 0), 1.1: (0, 0, 14), 2.8: (0, 0, 14)}}})}


def model(n):
    m = getattr(group1, n)(); L = {"leg0": "leg_r", "leg1": "leg_l", "leg2": "hind_r", "leg3": "hind_l"}
    for b in m.bones.values():
        b["name"] = L.get(b["name"], b["name"])
        if b["name"].startswith(("leg_", "hind_")): b.pop("rotation", None)                 # the draft stood in a pose, the game model stands straight
    m.bones = {b["name"]: b for b in m.bones.values()}
    fill(m)
    return m


def fill(m):
    """A part one unit thick with a painted outline (shield, blade, cloth) is two sheets with a gap between them: put a solid core inside, along the outline."""
    for b in m.bones.values():
        for c in list(b["cubes"]):
            a = np.array(m.img); (w, h, d), o = c["size"], c["origin"]; on = {f: a[y:y + r, x:x + q, 3] > 0 for f, (x, y, q, r) in box_uv(*c["uv"], c["size"]).items()}
            if d == 1 and w > 1: ax, p, q, rim = 0, on["front"], on["back"][:, ::-1], ("left", "right")
            elif w == 1 and d > 1: ax, p, q, rim = 2, on["left"], on["right"][:, ::-1], ("front", "back")
            else: continue
            if c.get("mirror") or not (p & q).any() or all(on[f].all() for f in rim): continue
            spans = {}                                                       # (first, end) column -> [first, end) rows
            boxes = []
            for r in range(h + 1):
                row = [] if r == h else list(np.flatnonzero(np.diff(np.concatenate(([0], (p & q)[r].astype(int), [0])))).reshape(-1, 2))
                now = {(int(i), int(j)) for i, j in row}
                for k in [k for k in spans if k not in now]: boxes.append((*k, spans.pop(k), r))
                for k in now: spans.setdefault(k, r)
            x, y, fw, fh = box_uv(*c["uv"], c["size"])["front" if ax == 0 else "left"]; f = a[y:y + fh, x:x + fw]; e = [tuple(int(z) for z in v) for r in range(fh) for v in f[r][p[r]][[0, -1]] if p[r].any()]
            col = max(set(e), key=lambda v: (e.count(v), v)); L = max(j - i for i, j, _, _ in boxes); H = max(t - r for _, _, r, t in boxes); need = (H + (1 if ax == 0 else L), 2 * (L + 1))
            free = next((u, v) for v in range(m.tex - need[0]) for u in range(m.tex - need[1]) if not a[v:v + need[0], u:u + need[1], 3].any() and not any(u < z[0] + z[2] and z[0] < u + need[1] and v < z[1] + z[3] and z[1] < v + need[0] for g in m.bones.values() for k in g["cubes"] for z in [(*k["uv"], 2 * (k["size"][0] + k["size"][2]), k["size"][1] + k["size"][2])]))
            m.img.paste(col, (*free, free[0] + need[1], free[1] + need[0]))
            for i, j, r, t in boxes:
                n = {"origin": [o[0] + (i if ax == 0 else 0), o[1] + h - t, o[2] + (i if ax == 2 else 0)], "size": [j - i, t - r, 1] if ax == 0 else [1, t - r, j - i], "uv": list(free), "inflate": round(c.get("inflate", 0) - .04, 3)}
                b["cubes"].append({**n, **{k: c[k] for k in ("rotation", "pivot") if k in c}})


def flip(v): return [round(-v[0], 3) + 0.0, round(v[1], 3) + 0.0, round(-v[2], 3) + 0.0]


def save(n, m, clips):
    id, name, road, faction, arch, abil, h, glow, lit, src = MOBS[n]; bones = json.loads(json.dumps(list(m.bones.values())))
    for b in bones:
        for q in [b, *b["cubes"]]:
            if "rotation" in q: q["rotation"] = flip(q["rotation"])
    dump = lambda p, o, **k: open(p, "w").write(json.dumps(o, separators=(",", ":"), **k) + "\n")
    dump("%s/geo/entity/foundry_%s.geo.json" % (A, id), {"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry.foundry_" + id, "texture_width": m.tex, "texture_height": m.tex}, "bones": bones}]})
    m.img.save("%s/textures/entity/foundry_%s.png" % (A, id), optimize=True)
    g = np.array(m.img); keep = np.zeros(g.shape[:2], bool)
    for k in lit:
        for c in m.mats[k]: keep |= (g[..., :3] == np.array(c[:3])).all(-1) & (g[..., 3] > 0)
    g[~keep] = 0; Image.fromarray(g).save("%s/textures/entity/foundry_%s_glow.png" % (A, id), optimize=True); assert keep.any(), n
    ch = {"r": "rotation", "p": "position", "s": "scale"}
    dump("%s/animations/entity/foundry_anim_%s.animation.json" % (A, id), {"format_version": "1.8.0", "animations": {c: {"loop": loop, "animation_length": L, "bones": {b: {ch[k]: {"%.3f" % t: flip(v) if k == "r" else list(v) for t, v in sorted(tr.items())} for k, tr in tracks.items()} for b, tracks in bs.items()}} for c, (L, loop, bs) in clips.items()}})
    for c, (L, _, bs) in clips.items():
        for b, tr in bs.items(): assert b in m.bones and all(0 <= t <= L + 1e-6 for q in tr.values() for t in q), (n, c, b)
    dump("%s/%s.json" % (D, id), {"abilities": abil, "animation": id, "archetype": arch, "faction": faction, "glow": glow, "height": h, "id": id, "name": name, "road": road, "size": 1.0, "source": src, "tier": 1})
    p = A + "/foundry/index.json"; j = json.load(open(p)); j["mobs"][id] = {"anim": id, "glow": int(glow[1:], 16), "height": h, "size": 1.0, "tier": 1}
    old = open(p).read(); json.dump(j, open(p, "w"), indent=1 if "\n " in old else None, separators=None if "\n " in old else (",", ":"), sort_keys=True); open(p, "a").write("\n")


def at(tr, t):
    ks = sorted(tr); lo = max([k for k in ks if k <= t + 1e-9], default=ks[0]); hi = min([k for k in ks if k >= t - 1e-9], default=ks[-1])
    return np.array(tr[lo], float) if hi == lo else np.array(tr[lo], float) + (np.array(tr[hi], float) - np.array(tr[lo], float)) * (t - lo) / (hi - lo)


def quads(m, clip, t):
    tex, out, bs = np.asarray(m.img), [], clip[2]
    for b in m.bones.values():
        ch, n = [], b["name"]
        while n: ch.append(m.bones[n]); n = m.bones[n].get("parent")
        for c in b["cubes"]:
            f6 = faces(c["origin"], c["size"], c.get("inflate", 0))
            for f, r in box_uv(*c["uv"], c["size"]).items():
                p, U, V, N = f6[f]
                if c.get("mirror"):
                    if f in ("left", "right"): p, U, V, N = f6["left" if f == "right" else "right"]
                    p, U = p + U, -U
                if c.get("rotation"): R, pv = rot(c["rotation"]), np.array(c["pivot"], float); p = R @ (p - pv) + pv; U, V, N = R @ U, R @ V, R @ N
                for q in ch:
                    tr = bs.get(q["name"], {}); pv = np.array(q["pivot"], float); R = rot(np.array(q.get("rotation", (0, 0, 0)), float) + (at(tr["r"], t) if "r" in tr else 0)); S = at(tr["s"], t) if "s" in tr else np.ones(3)
                    p = R @ (S * (p - pv)) + pv + (at(tr["p"], t) if "p" in tr else 0); U, V, N = R @ (S * U), R @ (S * V), R @ N
                out.append((p, U, V, N, tex, r))
    return out


if __name__ == "__main__":
    rows = []
    for n in MOBS:
        m, clips = model(n), globals()[n](); save(n, m, clips)
        if len(sys.argv) > 1:
            w = clips["walk"][0]; r = clips["run"][0]; h = {"goblin": 34, "slime": 34, "wolf": 34}.get(n, 48); deep = 70 if n == "wolf" else 58; row = []
            for c, t in (("idle", 0), ("walk", 0), ("walk", w / 2), ("run", r * .3), ("attack", .2), ("attack", .37), ("cast", 0), ("hurt", .1), ("death", 1.0), ("death", 2.8)):
                i = draw(quads(m, clips[c], t), 60 if n != "goblin" else 50, 8, 190 / h, size=(deep, h), center=(0, h / 2 - 3, 0)); ImageDraw.Draw(i).text((3, 3), c + " %.2f" % t, fill=(255, 255, 255)); row.append(i)
            o = Image.new("RGB", (sum(i.width for i in row), 190)); x = 0
            for i in row: o.paste(i, (x, 0)); x += i.width
            rows.append(o)
    if rows:
        o = Image.new("RGB", (max(r.width for r in rows), 194 * len(rows))); [o.paste(r, (0, 194 * i)) for i, r in enumerate(rows)]; o.save(sys.argv[1], quality=90)
