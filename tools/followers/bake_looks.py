"""Bakes the approved follower looks (docs/owner/art/follower_rework/**) into assets/anime_multiverse/follower_look/<card>.look.gz + textures/entity/gacha/look/<card>.png (skin) and <card>_look.png (everything worn and held),
read by vfx/client/follower/FollowerLookData.java.   python3 -B tools/followers/bake_looks.py [card ...]   (numpy + pillow)
Each follower's own preview script puts the pieces and the weapon where the approved pictures show them; this file only writes the quads down, limb by limb, and says which groups move (GROUPS, from each DESIGN.md).
Units in the file: blocks in the space of the vanilla limb (y down, front -z)."""
import gzip, importlib.util, io, json, math, os, struct, subprocess, sys
import numpy as np
from PIL import Image
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, "..", "..")); ART = os.environ.get("FOLLOWER_ART") or os.path.join(ROOT, "docs", "owner", "art", "follower_rework"); ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "anime_multiverse")
OUT = os.environ.get("FOLLOWER_OUT") or ASSETS      # a try-out writes elsewhere
sys.path[:0] = [HERE, os.path.join(ART, "_tool")]
LIMBS = ("arm_r", "arm_l", "leg_r", "leg_l", "head", "body"); V = lambda *a: np.array(a, float)
unit = lambda v: v / max(1e-12, np.linalg.norm(v)); FLIP = V(1, -1, -1); GRID = np.stack(np.meshgrid(*[np.linspace(.02, .98, 24)] * 2), -1).reshape(-1, 2)

def g(name, sel, sway=(0, 0, 0), T=60, late=0, out=0, pivot=None, bob=(0, 0, 0), bobT=60, bobLate=0, up=0, spin=None, walk=None, hang=0, parent=None):
    """one moving group. sel: a bone name, or (file, bone, first cube, last cube[, "r" / "l" = only that side]). sway in degrees about the world's x (hanging cloth goes back), y, z (hanging cloth goes to its left);
    out = only outward, never through the start. bob in pixels ("shaft" = along the piece). spin = (axis or "flat" = square to the piece, degrees a tick, ticks a click). walk = (source, degrees x y z per degree, limit): 1 / 2 =
    right / left leg going forward, 3 = the stride either way, 4 = the speed 0..1, 5 = the right leg with its sign. hang 1 = hangs straight down when its limb is lifted, 2 = always upright. pivot in model pixels."""
    return dict(name=name, sel=sel, sway=sway, T=T, late=late, out=out, pivot=pivot, bob=bob, bobT=bobT, bobLate=bobLate, up=up, spin=spin, walk=walk, hang=hang, parent=parent)
H, B, AB, AH = ("parts", "x_head"), ("parts", "x_body"), ("armour", "armorBody"), ("armour", "armorHead"); RA, LA, RL, LL = (("armour", "armor" + n) for n in ("RightArm", "LeftArm", "RightLeg", "LeftLeg"))
def two(name, bone, a, b, x=0, z=0, **k): return [g(name, (*bone, a, b, s), (x, 0, -z if s == "r" else z), **k) for s in "rl"]
GROUPS = {
    "aurora_maid": [g("hair", (*H, 1, 2), (4, 0, 2), 52), g("hair", (*H, 3, 5), (4, 0, 6), 42), g("hair", (*H, 6, 8), (4, 0, 5), 46, 23), g("ribbon", (*B, 1, 8), (0, 4, 0), 68, bob=(0, .5, 0), bobT=68)],
    "cinder_sage": [g("beard", (*H, 7, 8), (-3, 0, 0), 60, out=1), g("tail", (*H, 10, 12), (5, 0, 3), 64), g("train", (*AB, 5, 5), (5, 0, -2), 70, out=1),
                    g("train", (*AB, 6, 6), (4, 0, 2), 90, 20, out=1), g("cloak", (*LA, 4, 5), (2, 0, 5), 76, out=1), g("censer", (*RL, 2, 2), (6, 0, 3), 44)],
    "clockwork": [g("wheel", "turn_wheel", spin=("flat", 1.125, 10)), g("cog", "turn_cog", spin=("flat", -1.125, 10)), g("key", "turn_key", spin=("flat", -2, 0)), g("sash", "sway_sash_front_r", (-3, 0, 0), out=1, walk=(1, (-1.25, 0, 0), 70)),
                  g("sash", "sway_sash_front_l", (-3, 0, 0), late=8, out=1, walk=(2, (-1.25, 0, 0), 70)), g("sash", "sway_sash_side", (0, 0, 4), late=16, out=1), g("sash", "sway_sash_back", (4, 0, 0), late=24, out=1, walk=(3, (.94, 0, 0), 70))],
    "crimson_sovereign": [g("hair", (*H, 7, 12), (4, 0, 1.5), 70, 6), g("locks", (*H, 13, 14), (0, 0, 3), 60), g("ribbon", (*AB, 21, 21), (3, 0, 2), 60, out=1), g("cape", (*AB, 15, 17), (5, 0, -2), 70, out=1), g("cape", (*AB, 18, 20), (3, 0, 2), 84, 10, out=1),
                          g("throne_sword_2", (*AB, 9, 11), bob=(0, .7, 0), bobT=80), g("throne_sword_1", (*AB, 6, 8), bob=(0, .7, 0), bobT=80, bobLate=10), g("throne_sword_3", (*AB, 12, 14), bob=(0, .7, 0), bobT=80, bobLate=20)],
    "dawnbreaker": [g("halo", (*B, 0, 15), pivot=(0, 37.5, 7), spin=((0, 0, 1), .28125, 0)), g("wing", (*B, 16, 25), (0, 9, 3), 60, pivot=(-3.2, 22.4, 4.4)), g("wing", (*B, 26, 35), (0, -9, -3), 60, pivot=(3.2, 22.4, 4.4)),
                    g("cape", (*B, 36, 41), (4, 0, 1.5), 72, pivot=(0, 23.8, 4), walk=(4, (8, 0, 0), 1)), g("sash", (*B, 42, 42), (6, 0, 5), 48, 9, pivot=(4.6, 12.6, .2), walk=(4, (14, 0, 0), 1))],
    "ember_archmage": [g("locks", (*H, 4, 5), (2, 0, 0), 60, 12, pivot=(0, 29.8, -2.7)), g("hair", (*H, 6, 8), (3, 0, 6), 34, pivot=(.2, 35.6, 2.6)), g("hair", (*H, 9, 14), (6, 0, 4), 26, pivot=(0, 34, 3)), g("hair", (*H, 15, 20), (6, 0, 2), 60, 8, out=1, pivot=(0, 31, 4.6)),
                       g("fledgling", (*B, 0, 3), pivot=(0, 30, 0), spin=((0, -1, 0), 1.5, 0), bob=(0, 6, 0), bobT=240, bobLate=17.7, up=1), g("fledgling", (*B, 4, 5), (0, 0, 20), 14, pivot=(17.8, 31.3, 2), parent=4), g("fledgling", (*B, 6, 7), (0, 0, -20), 14, pivot=(16.2, 31.3, 2), parent=4),
                       g("fledgling", (*B, 8, 9), parent=4), g("crown_flames", (*AH, 5, 12), bob=(0, .5, 0), bobT=40), g("chains", (*AB, 6, 7), (0, 0, 4), 50, pivot=(4, 12.9, -3)),
                       *(g("plume", (*AB, a, b), (5, 0, -5 * s), T, 6 * i, out=1, pivot=(3 * s, 13.5, 3.5)) for i, (a, b, s, T) in enumerate(((8, 9, -1, 70), (10, 11, 1, 76), (12, 12, -1, 84), (13, 13, 1, 90)))),
                       g("sleeve", (*RA, 7, 7), hang=1, pivot=(-5.7, 12.6, -2.5)), g("sleeve", (*LA, 7, 7), hang=1, pivot=(5.7, 12.6, -2.5))],
    "fenrir": [g("tail", (*B, 0, 99), (0, 7, 0), 45, pivot=(0, 12, 3.5), walk=(5, (0, .4, 0), 45)), g("jaw", (*H, 5, 6)), *(g("mane", (*H, a, b), (s, 0, z), 56, 7 * i, out=1, pivot=(0, y, 3)) for i, (a, b, s, z, y) in enumerate(((33, 68, 1.5, 1.5, 29), (69, 83, 2, 0, 31), (84, 103, 2.5, 1, 29), (104, 116, 4, 0, 28), (117, 122, 4, 0, 26)))),
               g("chain", (*LA, 1, 5), (5, 0, 3), 44, hang=1, pivot=(9.7, 20.4, 4.4)), g("links", (*LA, 9, 10), (8, 0, 0), 28, pivot=(9.4, 12, .1)), g("links", (*RA, 3, 4), (8, 0, 0), 28, 9, pivot=(-9.4, 12, .1))],
    "gale_lancer": [g("hair", ("parts", "armorHead", 9, 12), (4, 0, 5), 48, pivot=(.4, 33, 4.2)), g("hair", ("parts", "armorHead", 13, 15), (4, 0, 7), 38, 19, pivot=(.1, 32.6, 3.8)), g("hair", ("parts", "armorHead", 16, 17), (4, 0, 4), 32, pivot=(0, 31.8, 4.6)),
                    g("scarf", ("parts", "armorBody", 1, 3), (8, 0, 4), 32, out=1, pivot=(2.6, 22.6, 3), walk=(4, (10, 0, 0), 1)), g("scarf", ("parts", "armorBody", 4, 5), (11, 0, -4), 42, 8, out=1, pivot=(-.6, 22, 3.2), walk=(4, (10, 0, 0), 1))],
    "hollow_star": [g("hair", (*H, 8, 13), (4, 0, 3), 70, out=1), g("hat", (*AH, 3, 6), (3, 0, 0), 66), g("star", (*AH, 7, 8), (6, 0, 10), 44, parent=1), g("ring", (*AH, 9, 18), pivot="middle", spin=("flat", .5, 0)),
                    *(g("ring", (*AH, i, i), pivot="middle", spin=((.3, 1, .2), 1 + .25 * (i - 19), 0), parent=3) for i in range(19, 24)), g("flap", (*AB, 6, 6), (3, 0, 0), 62), g("flap", (*AB, 7, 7), (-3, 0, 0), 62), g("sash", (*AB, 9, 9), (4, 0, 6), 50),
                    g("moon", (*AB, 10, 12), (3, 0, 9), 46), *(g("cloak", (*AB, 13 + i, 13 + i), (3 + i, 0, 0), T, 9 * i, out=1) for i, T in enumerate((80, 74, 90))), g("veil", (*AB, 16, 18), (6, 0, -2), 100, out=1), g("veil", (*AB, 19, 21), (6, 0, 2), 103, 30, out=1)],
    "last_bulwark": [g("crest", (*H, 9, 12), (5, 0, 0), 70, pivot=(0, 34, 0)), g("cape", (*B, 3, 3), (4, 0, -2), 90, out=1, pivot=(-3.95, 22, 4), walk=(3, (.5, 0, 0), 60)), g("cape", (*B, 6, 6), (4, 0, 2), 90, 14, out=1, pivot=(3.95, 22, 4), walk=(3, (.5, 0, 0), 60)),
                     g("key", (*LL, 6, 10), (6, 0, 0), 50, pivot=(7.4, 11.5, -4.6))],
    "moonblade": [g("hair", "sway_hair", (5, 0, 4), 70, walk=(4, (14, 0, 0), 1)), g("ribbon", "sway_ribbon", (9, 0, 8), 44, -8, walk=(4, (20, 0, 0), 1)), g("coat", "sway_coat", (4, 0, 2.5), 60, -19, walk=(4, (22, 0, 0), 1)), g("charm", "sway_charm", (3, 0, 9), 36, -3, walk=(4, (4, 0, 0), 1))],
    "stonehide": [g("stones", (*B, 6, 8), (0, 14, 0), 160, pivot=(0, 24, 0)), g("band", (*H, 8, 8), (6, 0, 4), 50, out=1, pivot=(0, 29, 5.2)), g("band", (*H, 9, 9), (8, 0, -4), 42, 9, out=1, pivot=(0, 29, 5.2))],
    "veil_empress": [g("locks", (*H, 3, 6), (0, 0, 3), 64), g("hair", (*H, 7, 14), (4, 0, 2), 72, out=1), g("pearls", (*AH, 7, 8), (4, 0, 7), 40), *two("fan", AH, 9, 16, z=-2, T=90, out=1), g("veil", (*AH, 17, 19), (6, 0, -2), 84, out=1), g("veil", (*AH, 20, 22), (6, 0, 2), 84, 20, out=1),
                     g("bow", (*AB, 3, 4), (2, 0, 0), 58), g("jewel", (*AB, 5, 5), (4, 0, 0), 88, out=1, walk=(3, (.3, 0, 0), 60)), g("skirt", (*RL, 0, 4), (0, 0, -3), 66, out=1), g("skirt", (*LL, 0, 4), (0, 0, 3), 66, 33, out=1), g("train", (*RL, 5, 5), (2, 0, 0), 88, out=1),
                     g("train", (*LL, 5, 5), (2, 0, 0), 88, out=1), g("belt", (*LL, 7, 7), (3, 0, 4), 48), g("sleeve", (*RA, 3, 3), hang=1), g("sleeve", (*LA, 3, 3), hang=1)],
    "void_fletcher": [*(g("quiver", f"float_arrow_{i}", bob="shaft", bobT=50, bobLate=12 * i) for i in range(4)), g("hair", "sway_hair_r", (5, 0, -3), 64, out=1), g("locks", "sway_lock_l", (0, 0, 3), 60, 6), g("locks", "sway_lock_r", (0, 0, 3), 60, 6),
                      *(g("cloak", f"sway_cloak_{i}", (3 + i, 0, 0), T, 11 * i, out=1) for i, T in enumerate((70, 80, 90, 76))), g("peak", "sway_peak", (3, 0, 2), 72), g("drape", "sway_drape", (3, 0, 4), 64), g("skirt", "sway_skirt", (2, 0, 0), 80), g("chain", "sway_chain", (4, 0, 6), 60)],
    "war_doll": [*two("wings", B, 0, 9, z=3), *two("wings", B, 10, 19, z=4, late=30, walk="fit"), *two("wings", B, 20, 27, z=4, late=30, walk="fit"), g("halo", (*H, 13, 20), pivot=(0, 34.8, 6.9), spin=("flat", .45, 0)), g("tabard", (*AB, 2, 2), pivot=(0, 11.6, -3.5), walk=(3, (-1.3, 0, 0), 70)),
                 g("tail", (*AB, 3, 4), (4, 0, 0), 48, out=1, pivot=(0, 14.5, 3.2), walk=(3, (1.1, 0, 0), 70)), g("tail", (*AB, 5, 6), (4, 0, 0), 48, 8, out=1, parent=8)],
    "winterfang": [g("tail", (*B, 0, 99), (0, 7, 0), 45, pivot=(0, 12, 3.5), walk=(5, (0, .4, 0), 45)), *(g("mane", (*H, a, b), (s, 0, z), 62, 7 * i, out=1, pivot=(0, y, 3)) for i, (a, b, s, z, y) in enumerate(((27, 44, 1.5, 1.5, 29), (45, 53, 2, 0, 31), (54, 62, 4, 0, 30), (63, 66, 4, 0, 27)))),
                   g("braid", (*H, 67, 70), (3, 0, 4), 38, pivot=(-2.7, 24.4, -4)), g("streamer", (*AB, 8, 8), (7, 0, 0), 32, out=1, pivot=(-3, 22, 3), walk=(4, (18, 0, 0), 1))],
    # group 1 of the 30 newer cards (their DESIGN.md gives the turns in the model's own space: y and z change sign here)
    "world_tree_guardian": [g("leaves", (*H, 12, 13), (0, 0, -3), 120, pivot="middle"), g("leaves", (*H, 14, 15), (0, 0, -3), 120, 60, pivot="middle"), g("tree", (*B, 3, 5), (0, 0, -2), 60, -10, pivot=(-11.9, 27.8, .9)), g("tree", (*B, 6, 7), (0, 0, -3), 60, -19, pivot=(-6.9, 27.4, -2.9)),
                            g("beard", (*H, 28, 32), (2, 0, 0), 120, -11, pivot=(0, 25.6, -4.6)), g("moustache", (*H, 25, 26), (0, 0, -1.5), 120, -23, pivot=(0, 25.9, -5)), g("hair", (*H, 20, 24), (1.5, 0, 0), 120, -6, out=1), g("water", (*B, 8, 9), bob=(0, -.5, 0), bobT=60),
                            g("chain", (*AB, 9, 9), (0, 0, -5), 60, -4, walk=(3, (-.5, 0, 0), 60)), *(g("skirt", (*b, i, i), sw, 120, -34, out=1) for b, s in ((RL, -1), (LL, 1)) for i, sw in enumerate(((-3, 0, 0), (0, 0, 3 * s), (3, 0, 0))))],
    "eclipse_queen": [g("crystals", (*H, 29, 30), (0, 0, 6), 34, pivot=(0, 26.4, -4.9)), g("locks", (*H, 35, 38), (0, 0, 3), 66, pivot=(0, 30.4, -3)), g("mane", (*H, 39, 57), (4, 0, 2.5), 70, pivot=(0, 31.2, 4.4), walk=(4, (8, 0, 0), 1)), g("rim", (*B, 1, 8), pivot=(0, 33, 7.9), spin=((0, 0, 1), .225, 0)),
                      g("shards", (*AB, 5, 6), (-5, 0, 0), 40, out=1, pivot=(5.4, 12.8, -2.4)), g("shards", (*AB, 7, 7), (-5, 0, 0), 40, 14, out=1, pivot=(-5.4, 12.8, -2.4)), g("train", (*AB, 8, 11), (4, 0, 0), 64, out=1, pivot=(0, 12.6, 3), walk=(4, (18, 0, 0), 1)), g("moon", (*LA, 4, 6), pivot=(5.6, 11.8, -4.9), spin=((0, 1, 0), 2.25, 0), bob=(0, .5, 0), bobT=80)],
    "heavenpiercer": [g("hair", "sway_tail_root", (0, 0, 4), 64, walk=(4, (10, 0, 0), 1)), g("hair", "sway_tail_mid", (0, 0, 7), 64, 8, parent=0), g("hair", "sway_curls", (0, 0, 6), 46), g("braid", "sway_braid", (0, 0, 5), 52), g("earrings", "sway_earrings", (0, 0, 8), 30),
                      g("mantle", "sway_mantle_low", (5, 0, 0), 90, out=1, walk=(4, (6, 0, 0), 1)), g("mantle", "sway_mantle_top", (3, 0, 0), 90, -10, out=1), g("wing", "sway_wing_r", (0, 0, -6), 90, out=1), g("wing", "sway_wing_l", (0, 0, 6), 90, 12, out=1),
                      *(g("shard", f"float_shard_{i}", pivot="middle", spin=((0, 1, 0), 2, 0), bob=(0, 1, 0), bobT=T, bobLate=20 * i) for i, T in enumerate((60, 69, 78))), g("lapel", "sway_lapel", (-3, 0, 0), 70, out=1),
                      # the front cloths lie on the thighs: each side goes with its own leg, the middle one with whichever is in front
                      *(g("front", ("armour", "sway_front", i, i), (-4, 0, 0), T, out=1, pivot=(x, 12, -3), walk=(w, (-1.15, 0, 0), 75)) for i, T, x, w in ((0, 58, 0, 3), (1, 62, -2.6, 1), (2, 66, 2.6, 2))),
                      g("coat", "sway_coat", (4, 0, 0), 76, out=1, walk=(3, (.7, 0, 0), 70)), g("coat", "sway_coat_end", (8, 0, 0), 76, 8, out=1, parent=16), g("chain", "sway_chain", (0, 0, 9), 40, walk=(1, (-1.15, 0, 0), 75))],
    "primordial_dragon": [g("jaw", "jaw", (4, 0, 0), 40), g("wing_r", "wing_r", (0, -7, -4), 80), g("wing_l", "wing_l", (0, 7, 4), 80), g("hand_r", "hand_r", (0, -9, -3), 80, 10, parent=1), g("hand_l", "hand_l", (0, 9, 3), 80, 10, parent=2),
                          *(g(f"tail_{k + 1}", f"tail_{k + 1}", (1.5, -3 - k, 0), 80, 8 * k, parent=4 + k if k else None, walk=(5, (0, .12, 0), 45)) for k in range(6))],
    "grace_of_the_first_dawn": [g("wing", (*B, 0, 11), (2, -7, -3), 80, pivot=(-2.2, 18.5, 3.8)), g("wing", (*B, 12, 23), (2, 7, 3), 80, pivot=(2.2, 18.5, 3.8)), g("hair", (*H, 27, 36), (4, 0, -1.5), 70, -11, pivot=(0, 32, 4), walk=(4, (8, 0, 0), 1)), g("locks", (*H, 15, 26), (3, 0, -2), 64, -20, pivot=(0, 31, 2)),
                                g("ribbon", (*AB, 3, 4), (9, -5, -9), 56, -4, pivot=(-4.6, 12.4, 1), walk=(4, (14, 0, 0), 1)), g("ribbon", (*AB, 5, 6), (9, 5, 9), 62, -14, pivot=(4.6, 12.4, 1), walk=(4, (14, 0, 0), 1)), g("crown", (*H, 37, 48), (0, 0, -2.5), 120, pivot=(0, 29.5, 5))],
    # the 25 locked cards (2026-12-27), each line from its own source/groups.txt
    "hearthguard": [g("cape", (*AB, 10, 12), (4, 0, 2), 78, out=1, walk=(4, (9, 0, 0), 1)), g("cape_end", (*AB, 13, 15), (6, 0, 3), 78, 9, out=1, walk=(4, (8, 0, 0), 1), parent=0), g("scarf", (*AB, 8, 9), (3, 0, 4), 56), g("bun", (*H, 12, 17), (3, 0, 2), 52), g("curls", (*H, 18, 19), (3, 0, 4), 40), g("tabard", (*AB, 4, 4), (3, 0, 0), 62), g("strap", (*AB, 3, 3), (3, 0, 5), 44)],
    "thornbow": [g("hair", "sway_tail", (4, 0, 3), 66, walk=(4, (12, 0, 0), 1)), g("hair", "sway_tail_end", (6, 0, 5), 66, 9, parent=0), g("locks", "sway_locks", (0, 0, 2), 52), g("cloak", "sway_cloak_r", (4, 0, -2), 80, 12, out=1, walk=(4, (10, 0, 0), 1)), g("cloak", "sway_cloak_m", (3, 0, 0), 80, out=1, walk=(4, (8, 0, 0), 1)),
                 g("cloak", "sway_cloak_l", (3, 0, 2), 80, out=1, walk=(4, (8, 0, 0), 1)), g("quiver", "sway_quiver", (3, 0, 0), 80, out=1, walk=(4, (8, 0, 0), 1)), g("scarf", "sway_scarf", (6, 0, -4), 44, out=1, walk=(4, (12, 0, 0), 1)), g("scarf", "sway_scarf_end", (9, 0, -6), 44, 8, out=1, parent=7), g("drape", "sway_drape", (-3, 0, 0), 58, out=1), g("skirt", "sway_skirt", (2, 0, 0), 74)],
    "dusk_acolyte": [g("drops", (*H, 11, 11), (5, 0, 4), 46, pivot=(5.9, 30.6, -4.0)), g("drops", (*H, 12, 12), (5, 0, -4), 42, pivot=(-5.9, 30.6, -4.0)), g("veil", (*H, 17, 17), (3, 0, -4), 78, out=1), g("veil", (*H, 19, 19), (3, 0, 4), 84, out=1), g("veil", (*B, 0, 1), (4, 0, 0), 84, 0, out=1, walk=(4, (10, 0, 0), 1)), g("veil", (*B, 2, 3), (4, 0, -2), 76, 8, out=1, walk=(4, (10, 0, 0), 1)), g("veil", (*B, 4, 5), (4, 0, 2), 92, 17, out=1, walk=(4, (10, 0, 0), 1)), g("sleeve", (*RA, 2, 2), (2, 0, 0), 66, out=1, pivot=(-6, 19, 2)), g("sleeve", (*LA, 2, 2), (2, 0, 0), 72, out=1, pivot=(6, 19, 2)), g("tassel", (*AB, 5, 5), (5, 0, 5), 46, pivot=(3.4, 11, -4.6)), g("pendant", (*AB, 6, 6), (4, 0, 6), 40, pivot=(-1.1, 18.6, -4.2)), g("pouch", (*LL, 0, 0), (4, 0, 3), 52, out=1), g("front", (*AB, 9, 9), (-4, 0, 0), 60, out=1, pivot=(-.7, 10.8, -3.2), walk=(3, (-1.1, 0, 0), 70)), g("robe", (*RL, 0, 0), (-3, 0, 0), 70, 0, out=1), g("robe", (*RL, 1, 1), (0, 0, -3), 75, 9, out=1), g("robe", (*RL, 2, 2), (3, 0, 0), 80, 18, out=1), g("robe", (*LL, 1, 1), (-3, 0, 0), 70, 4, out=1), g("robe", (*LL, 2, 2), (0, 0, 3), 75, 13, out=1), g("robe", (*LL, 3, 3), (3, 0, 0), 80, 22, out=1), g("moth", (*LA, 3, 5), (0, 6, 0), 50, pivot="middle", bob=(0, .7, 0), bobT=54)],
    "ironvine": [g("braid", "sway_braid_1", (3, 0, 4), 62, out=1, walk=(4, (8, 0, 0), 1)), g("braid", "sway_braid_2", (3, 0, 5), 62, 7, parent=0), g("braid", "sway_braid_3", (4, 0, 7), 62, 14, parent=1), g("earring", "sway_earring", (4, 0, 8), 34),
                 g("strap", "sway_strap", (-3, 0, 4), 48, out=1), g("coat", "sway_coat_r", (1.5, 0, -2), 74, out=1), g("coat", "sway_coat_r_end", (2, 0, -4), 74, 8, out=1, parent=5), g("coat", "sway_coat_l", (1.5, 0, 2), 82, 20, out=1), g("coat", "sway_coat_l_end", (2, 0, 4), 82, 28, out=1, parent=7)],
    "sparkwright": [g("hair", "sway_crown", (2.5, 0, 2), 58, out=1), g("hair", "sway_mane_r", (2, 0, -3), 58, 7, out=1), g("hair", "sway_mane_l", (2, 0, 3), 58, 12, out=1), g("hair", "sway_nape", (4, 0, 0), 64, 9, out=1, walk=(4, (8, 0, 0), 1)), g("tail", "sway_tail", (4, 0, 7), 46, 15, walk=(4, (12, 0, 0), 1)),
                    g("apron", "sway_apron", (-3, 0, 0), 66, out=1, walk=(3, (-1.15, 0, 0), 70)), g("coat", "sway_coat_r", (4, 0, -1), 72, out=1, walk=(3, (.9, 0, 0), 70)), g("coat", "sway_coat_l", (4, 0, 1), 72, 10, out=1, walk=(3, (.9, 0, 0), 70)), g("coat", "sway_side_r", (0, 0, -3), 80, 5, out=1), g("coat", "sway_side_l", (0, 0, 3), 80, 15, out=1)],
    "mistwalker": [g("hat_cord", "sway_cord", (3, 0, 2), 58), g("locks", "sway_locks", (0, 0, 3), 56), g("cloak", "sway_cloak_top", (3, 0, 1), 88, -10, out=1), g("cloak", "sway_cloak_low", (6, 0, 2), 88, out=1, walk=(4, (12, 0, 0), 1)),
                   g("cape", "sway_cape_l", (0, 0, 3), 76, 12, out=1), g("tassel", "sway_tassel", (-4, 0, 7), 42, out=1), *(g("coat", ("armour", "sway_coat", i, i), sw, T, out=1, pivot=(x, 12, z), walk=(w, (-1.15, 0, 0), 75)) for i, sw, T, x, z, w in ((0, (-4, 0, 0), 58, -2.6, -2.9, 1), (1, (-4, 0, 0), 64, 3, -2.9, 2), (2, (0, 0, -4), 70, -4.6, .4, 1), (3, (0, 0, 4), 66, 4.6, .4, 2)))],
    "abyss_harpooner": [g("lure", "sway_lure", (3, 0, 5), 84, walk=(4, (6, 0, 0), 1)), g("lure", "sway_lure_tip", (7, 0, 9), 84, 12, parent=0), g("beard", "sway_beard", (-2.5, 0, 1.5), 66, out=1), g("braid", "sway_braid_r", (-4, 0, -4), 54, out=1), g("braid", "sway_braid_l", (-4, 0, 4), 58, 9, out=1),
                        g("cape", "sway_cape_top", (2.5, 0, 0), 88, out=1, walk=(4, (6, 0, 0), 1)), g("cape", "sway_cape_mid", (3, 0, 1.5), 88, 8, out=1, walk=(4, (10, 0, 0), 1)), g("cape", "sway_cape_low", (6, 0, 2), 88, 18, out=1, parent=6), g("front", "sway_front", (-3, 0, 0), 70, out=1, walk=(3, (-.9, 0, 0), 70)),
                        g("net", "sway_net", (-3, 0, -5), 48, out=1, walk=(1, (-.9, 0, 0), 70)), g("chain", "sway_chain", (-4, 0, 0), 44, out=1, walk=(3, (-1, 0, 0), 75))],
    "stormcaller_regent": [g("hair", "sway_crown_r", (2, 0, -3), 74), g("hair", "sway_crown_mid", (3, 0, 1.5), 82, 10), g("hair", "sway_crown_l", (2, 0, 3), 78, 20), g("locks", "sway_locks", (3, 0, 0), 60, 6, out=1), g("earrings", "sway_earrings", (0, 0, 8), 34), g("pendants", "sway_pendants", (4, 0, 6), 40), g("cords", "sway_cords", (-4, 0, 3), 46, out=1), *(g("front", ("armour", "sway_front", i, i), (-3, 0, 0), T, out=1, pivot=(x, 12, -3), walk=(w, (-1.15, 0, 0), 75)) for i, T, x, w in ((0, 60, 0, 3), (1, 66, -3.9, 1), (3, 70, 3.9, 2))), *(g("side", ("armour", "sway_front", i, i), (0, 0, 3 * s), 72, out=1, pivot=(4.7 * s, 12.4, .4)) for i, s in ((2, -1), (4, 1))), g("mantle", "sway_mantle", (4, 0, 0), 84, out=1, walk=(3, (.6, 0, 0), 70)), g("train", "sway_train", (6, 0, 0), 84, 10, out=1, parent=12), g("sleeve", "sway_sleeve_r", (5, 0, 0), 68, out=1), g("sleeve", "sway_sleeve_l", (5, 0, 0), 68, 14, out=1)],
    "phoenix_vestal": [g("hair", "sway_hair", (3, 0, 1.5), 82, out=1, walk=(4, (7, 0, 0), 1)), g("hair", "sway_hair_end", (5, 0, 2), 82, 10, out=1, parent=0), g("locks", "sway_locks_r", (0, 0, 2), 64), g("locks", "sway_locks_l", (0, 0, 2), 64, 14), g("cord", "sway_cord", (-2, 0, 3), 56, 6),
                       g("tassels", "sway_tassels_r", (0, 0, 6), 38), g("tassels", "sway_tassel_l", (0, 0, 6), 38, 9), g("sleeve", "sway_sleeve_r", (0, 0, -3), 78, out=1), g("sleeve", "sway_sleeve_l", (0, 0, 3), 78, 16, out=1), g("heart", "sway_heart_tassel", (-4, 0, 4), 44, out=1),
                       *(g("front", ("armour", "sway_front", i, i), (-3, 0, 0), T, out=1, pivot=(x, 12, -3), walk=(w, (-1.1, 0, 0), 75)) for i, T, x, w in ((0, 60, 0, 3), (1, 64, -3, 1), (2, 68, 3, 2))), g("side", "sway_side_r", (0, 0, -3), 74, out=1), g("side", "sway_side_l", (0, 0, 3), 74, 12, out=1),
                       g("train", "sway_train", (4, 0, 0), 86, out=1, walk=(4, (10, 0, 0), 1)), g("ribbon", "sway_ribbon_r", (6, 0, -5), 58, out=1, walk=(4, (14, 0, 0), 1)), g("ribbon", "sway_ribbon_l", (6, 0, 5), 58, 11, out=1, walk=(4, (14, 0, 0), 1))],
    "obsidian_juggernaut": [g("spines", "spine_right", (2, 0, -4), 96, out=1), g("spines", "spine_left", (2, 0, 4), 96, 8, out=1), g("spines", "spine_mid", bob=(0, 1, 0), bobT=96, bobLate=4), g("shards", "tail_shards", (5, 0, 0), 72, out=1, walk=(3, (.6, 0, 0), 60)), g("chain", "chain_body", (-4, 0, 3), 46, out=1, walk=(2, (-1.1, 0, 0), 70)), g("chain", "chain_arm_l", (5, 0, 6), 38, 14, hang=1)],
    "shadow_ronin": [g("hair", "sway_topknot", (3, 0, 2.5), 58, walk=(4, (8, 0, 0), 1)), g("hair", "sway_topknot_end", (6, 0, 5), 58, 9, parent=0), g("locks", "sway_locks", (0, 0, 3), 50), g("tassel", "sway_tassel", (5, 0, 0), 42, out=1),
                     g("tassel", "sway_chest_tassel", (-3, 0, 5), 46, out=1), g("sash", "sway_obi", (-4, 0, 0), 66, out=1, walk=(3, (-1.1, 0, 0), 70)), g("coat", "sway_coat", (4, 0, 0), 78, out=1, walk=(3, (.7, 0, 0), 70)), g("coat", "sway_coat_end", (7, 0, 0), 78, 9, out=1, parent=6),
                     g("shadow", "sway_shadow", (0, 7, 5), 90, walk=(4, (0, 6, 0), 1)), g("shadow", "sway_shadow_end", (0, 12, 9), 90, 14, parent=8), g("cord", "sway_sageo", (4, 0, 2), 40, out=1), g("sleeve", "sway_sleeve_r", (1.5, 0, -2), 70, out=1)],
    "starforge_artificer": [g("hair", (*H, 0, 7), (4, 0, -3), 70, pivot=(0, 31.4, 0), walk=(4, (8, 0, 0), 1)), g("hair", (*H, 8, 13), (4, 0, 3), 66, 9, pivot=(0, 31.4, 0), walk=(4, (8, 0, 0), 1)), g("mane", (*H, 14, 19), (3, 0, -5), 58, 6, pivot=(-2, 29.8, 1), walk=(4, (10, 0, 0), 1)), g("mane", (*H, 20, 25), (3, 0, 5), 62, 14, pivot=(2, 29.8, 1), walk=(4, (10, 0, 0), 1)), g("nape", (*H, 26, 29), (4, 0, 0), 54, 20, out=1, pivot=(0, 27.8, 3)), g("fringe", (*H, 30, 33), (0, 0, 2), 64, pivot=(0, 31.5, -4.5)), g("earrings", (*H, 34, 35), (8, 0, 0), 34, pivot=(0, 27, -.9)), g("star", (*B, 4, 4), pivot=(0, 21.7, 6.4), spin=((0, 1, 0), 1.5, 0), bob=(0, .5, 0), bobT=60), g("star_ring", (*B, 5, 5), pivot=(0, 21.7, 6.4), spin=("flat", -.75, 0)), g("front", (*AB, 8, 8), (-3, 0, 0), 58, out=1, pivot=(0, 12.6, -2.8), walk=(3, (-1.15, 0, 0), 75)), g("front", (*AB, 9, 9), (-4, 0, 0), 62, out=1, pivot=(-3, 12.4, -3.5), walk=(1, (-1.15, 0, 0), 75)), g("front", (*AB, 10, 10), (-4, 0, 0), 66, out=1, pivot=(3, 11.6, -3.6), walk=(2, (-1.15, 0, 0), 75)), g("coat", (*AB, 11, 11), (4, 0, -1), 72, out=1, pivot=(-3, 12.8, 2.9), walk=(3, (.8, 0, 0), 70)), g("coat", (*AB, 12, 12), (4, 0, 1), 78, 9, out=1, pivot=(3, 12.8, 2.9), walk=(3, (.8, 0, 0), 70)), g("coat", (*AB, 13, 13), (4, 0, 0), 84, 18, out=1, pivot=(0, 13.2, 3.2), walk=(3, (.8, 0, 0), 70)), g("pendant", (*AB, 18, 20), (-4, 0, 8), 46, pivot=(-3.5, 11.2, -4.7), walk=(1, (-1.15, 0, 0), 75))],
    "dragonbane_templar": [g("cloak", "sway_cloak", (4, 0, 0), 84, out=1, walk=(3, (.6, 0, 0), 70)), g("cloak", "sway_cloak_end", (6, 0, 1.5), 84, 9, out=1, parent=0), g("sail", "sway_sail_r", (0, -5, -3), 96, out=1), g("sail", "sway_sail_l", (0, 5, 3), 96, 6, out=1), g("hair", "sway_hair", (4, 0, -2), 66, out=1, walk=(4, (9, 0, 0), 1)), g("beard", "sway_beard", (-2, 0, 0), 60, out=1), *(g("tabard", ("armour", "sway_tabard", i, i), (-3, 0, 0), T, out=1, pivot=(x, 11, -3), walk=(w, (-1.15, 0, 0), 75)) for i, T, x, w in ((0, 70, 0, 3), (1, 76, -3.9, 1), (2, 80, 3.9, 2))), g("strap", "sway_strap", (-3, 0, 4), 48, out=1, walk=(2, (-1.15, 0, 0), 75))],
    "tempest_archon": [g("crown", "float_crown", spin=((0, 1, 0), .4, 0), bob=(0, .6, 0), bobT=90), g("hair", "sway_hair_root", (2, 3, 4), 70, walk=(4, (6, 0, 0), 1)), g("hair", "sway_hair_mid", (2, 4, 6), 70, 8, parent=1), g("hair", "sway_hair_low", (4, 0, 2), 84, 10, out=1, walk=(4, (12, 0, 0), 1)),
                       g("braids", "sway_braids", (0, 0, 3), 58), g("earrings", "sway_earrings", (0, 0, 6), 34), g("mantle", "sway_mantle", (4, 0, 2), 88, out=1, walk=(4, (10, 0, 0), 1)), g("mantle", "sway_mantle_low", (6, 0, 4), 88, 10, out=1, parent=6),
                       *(g("front", ("armour", "sway_front", i, j), (-3, 0, 0), T, out=1, pivot=(x, 11.8, -2.6), walk=(w, (-1.1, 0, 0), 75)) for i, j, T, x, w in ((0, 0, 64, 0, 3), (1, 2, 70, -3.8, 1), (3, 4, 76, 3.8, 2))),
                       g("tassels", "sway_tassels", (-3, 0, 6), 44, out=1, walk=(1, (-1.1, 0, 0), 75)), g("train", "sway_train", (4, 0, 0), 80, 6, out=1, walk=(3, (.7, 0, 0), 70)),
                       g("drums", "float_drums", (0, 0, 2), 120, pivot=(0, 42, 11), bob=(0, .8, 0), bobT=120)],
    "verdant_oracle": [g("hair", "sway_fall", (3, 0, 1.5), 84, walk=(4, (8, 0, 0), 1)), g("hair", "sway_fall_end", (5, 0, 2.5), 84, 10, parent=0), g("side", "sway_side_r", (2, 0, -3), 76, out=1, walk=(4, (6, 0, 0), 1)), g("side", "sway_side_r_end", (3, 0, -5), 76, 10, parent=2), g("side", "sway_side_l", (2, 0, 3), 76, 14, out=1, walk=(4, (6, 0, 0), 1)), g("side", "sway_side_l_end", (3, 0, 5), 76, 24, parent=4), g("twigs", "sway_vines_r", (-2, 0, -4), 58, out=1), g("twigs", "sway_vines_l", (-2, 0, 4), 58, 20, out=1), g("locks", "sway_locks", (-2, 0, 2), 66, out=1), g("earrings", "sway_earrings", (6, 0, 6), 40), g("pendant", "sway_pendant", (-4, 0, 4), 52, out=1), g("sleeve", "sway_sleeve_r", (3, 0, -3), 70), g("sleeve", "sway_sleeve_l", (3, 0, 3), 70, 16)],
    "nightfall_huntress": [g("eclipse", "float_eclipse", pivot="middle", spin=((0, 0, 1), .15, 0), bob=(0, .5, 0), bobT=110), g("hair", "sway_hair_r", (4, 0, -3), 68, out=1, walk=(4, (9, 0, 0), 1)), g("hair", "sway_hair_l", (4, 0, 3), 76, 14, out=1, walk=(4, (9, 0, 0), 1)), g("locks", "sway_locks_r", (0, 0, -2.5), 62, out=1), g("locks", "sway_locks_l", (0, 0, 2.5), 62, 9, out=1), g("ear", "sway_ear_r", (0, 0, 3), 92), g("ear", "sway_ear_l", (0, 0, -3), 92, 31), g("cape", "sway_cape", (4, 0, 1.5), 84, out=1, walk=(4, (12, 0, 0), 1)), g("mantle", "sway_shoulder", (0, 0, 4), 80, 6, out=1), g("sleeve", "sway_sleeve", (3, 0, 0), 54, hang=1), *(g("skirt", ("armour", "sway_skirt_front", i, i), (-3, 0, 0), T, out=1, walk=(w, (-1.1, 0, 0), 70)) for i, T, w in ((0, 60, 3), (1, 66, 1), (2, 72, 2))), g("skirt", ("armour", "sway_skirt_back", 0, 0), (0, 0, -3), 70, out=1), g("skirt", ("armour", "sway_skirt_back", 1, 1), (0, 0, 3), 70, 12, out=1), g("charm", "sway_charm", (0, 0, 8), 42, walk=(1, (-1.1, 0, 0), 70))],
    "titan_of_ash": [g("hair", (*H, 34, 36), sway=(1.5, 0, 1), T=120, out=1), g("sash", (*AB, 8, 10), sway=(-4, 0, -3), T=74, out=1, pivot=(-5.7, 19.6, -4.7), walk=(1, (-.5, 0, 0), 60)), g("tongue", (*AB, 13, 13), sway=(-3, 0, 0), T=66, out=1, pivot=(0, 11, -3.4), walk=(3, (-1.1, 0, 0), 70)), g("robe", (*AB, 14, 14), sway=(3, 0, 0), T=92, out=1, walk=(4, (8, 0, 0), 1)), g("robe", (*AB, 15, 15), sway=(3, 0, -2), T=92, late=10, out=1, parent=3), g("robe", (*AB, 16, 16), sway=(3, 0, 0), T=104, out=1, walk=(4, (8, 0, 0), 1)), g("robe", (*AB, 17, 17), sway=(3, 0, 2), T=104, late=10, out=1, parent=5), g("robe", (*AB, 18, 18), sway=(3, 0, 0), T=84, out=1, walk=(4, (8, 0, 0), 1)), g("robe", (*AB, 19, 19), sway=(3, 0, -2), T=84, late=10, out=1, parent=7)],
    "celestial_lancer": [g("wing", "sway_wing_r", (2, 0, -5), 46, out=1), g("wing", "sway_wing_l", (2, 0, 5), 46, 4, out=1), g("hair", "sway_back", (4, 0, 1.5), 58, 6, out=1, walk=(4, (8, 0, 0), 1)), g("locks", "sway_wind", (0, 5, 7), 38), g("curl", "sway_ahoge", (0, 0, 9), 30),
                         g("ribbon", "sway_ribbon_l", (4, 0, 5), 92, walk=(4, (8, 0, 0), 1)), g("ribbon", "sway_ribbon_l_end", (4, 0, 9), 92, 14, parent=5), g("ribbon", "sway_ribbon_r", (4, 0, -5), 104, 30, walk=(4, (8, 0, 0), 1)), g("ribbon", "sway_ribbon_r_end", (4, 0, -9), 104, 44, parent=7),
                         g("skirt", "sway_skirt", (2, 0, 1.5), 72), g("charm", "sway_charm", (-3, 0, 6), 44, out=1)],
    "emberwing_knight": [g("wing", (*B, 0, 9), (2, -6, 3), 84, pivot=(-3.2, 21, 3.4)), g("wing", (*B, 10, 19), (2, 6, -3), 84, pivot=(3.2, 21, 3.4)), g("scarf", (*AB, 7, 7), (4, 0, 2), 58, out=1, pivot=(1.4, 23, 3.8), walk=(4, (14, 0, 0), 1)), g("scarf", (*AB, 8, 9), (8, 0, 5), 58, 8, out=1, pivot=(2.6, 15.6, 5.6), parent=2), g("scarf", (*AB, 10, 10), (5, 0, -3), 50, 14, out=1, pivot=(-2.4, 23, 3.6), walk=(4, (14, 0, 0), 1)), g("sash", (*AB, 12, 12), (-3, 0, 2), 46, out=1, pivot=(.9, 11.8, -2.9), walk=(2, (-1.15, 0, 0), 75)), g("hip", (*AB, 13, 15), (0, 0, 3), 66, out=1, pivot=(4.4, 12.8, 0)), g("hip", (*AB, 16, 16), (0, 0, -3), 66, 20, out=1, pivot=(-4.4, 12.8, 0)), g("drape", (*LA, 0, 0), (0, 0, 3), 62, out=1, pivot=(4.5, 24, 0))],
    "frostweaver": [g("hair", "sway_hair_back", (2, 0, 1), 84, out=1, walk=(4, (6, 0, 0), 1)), g("hair", "sway_hair_low", (4, 0, 1.5), 84, 10, out=1, parent=0, walk=(4, (6, 0, 0), 1)), g("hair", "sway_flyer_r", (2, 0, -2), 76, 6, out=1), g("hair", "sway_flyer_l", (2, 0, 2), 76, 18, out=1),
                    g("braid", "sway_braid", (-2, 0, 2), 58, out=1), g("earring", "sway_earring", (0, 0, 8), 34), g("cape", "sway_cape", (4, 0, 0), 92, 14, out=1, walk=(4, (12, 0, 0), 1)),
                    *(g("front", ("armour", "sway_front", i, i), (-3, 0, 0), T, out=1, pivot=(x, 12, -3), walk=(w, (-1.1, 0, 0), 75)) for i, T, x, w in ((0, 62, 0, 3), (1, 66, -4, 1), (2, 70, 4, 2))), g("coat", ("armour", "sway_coat", 2, 2), (3, 0, 0), 80, out=1, pivot=(0, 12.4, 2.7), walk=(3, (.7, 0, 0), 70))],
    "sunpetal_cleric": [g("locks", (*H, 7, 8), (0, 0, -3), 58, out=1), g("locks", (*H, 9, 10), (0, 0, 3), 64, 7, out=1), g("hair", (*H, 11, 28), (4, 0, 2), 72, 8, out=1, walk=(4, (8, 0, 0), 1)), g("wreath", (*H, 29, 35), (2, 0, 0), 90, out=1, pivot=(0, 31, -1)),
                        g("tassel", (*AB, 5, 5), (-4, 0, 5), 46, out=0, walk=(3, (-.9, 0, 0), 70)), g("skirt", (*AB, 7, 7), (-3, 0, 0), 66, out=1, walk=(3, (-1.1, 0, 0), 70)), g("skirt", (*AB, 8, 8), (4, 0, 0), 74, 10, out=1, walk=(3, (.8, 0, 0), 70)),
                        g("skirt", (*RL, 0, 2), (0, 0, -3), 70, out=1), g("skirt", (*LL, 0, 2), (0, 0, 3), 70, 14, out=1), g("sleeve", (*RA, 1, 1), (0, 0, -2), 62, 6, out=1), g("sleeve", (*LA, 1, 1), (0, 0, 2), 62, 12, out=1)],
    "ravenshot": [g("hair", "sway_hair", (4, 0, 2), 58, out=1), g("locks", "sway_locks", (0, 0, 3), 52, 6), g("wisps", "sway_wisps", (5, 0, 5), 38, 9), g("earring", "sway_earring", (6, 0, 6), 34), g("cloak", "sway_cloak_low", (5, 0, 1.5), 84, 16, out=1, walk=(4, (10, 0, 0), 1)), g("cloak", "sway_cloak_mid", (3.5, 0, 1), 84, 8, out=1, walk=(4, (6, 0, 0), 1)), g("cloak", "sway_cloak_top", (2, 0, 0), 84, out=1), g("ruff", "sway_ruff", (-3, 0, 0), 84, 4, out=1), g("pinions", "sway_pinion_top", (0, 0, 4), 90, out=1), g("pinions", "sway_pinion_low", (0, 0, 5), 90, 9, out=1), g("pinions", "sway_pinion_r", (0, 0, -4), 90, 14, out=1), g("raven", "raven", bob=(0, .25, 0), bobT=46), g("raven_skull", "raven_skull", (4, 16, 0), 74, parent=11), g("raven_wing", "raven_wing_r", (4, 0, 4), 40, parent=11), g("raven_wing", "raven_wing_l", (4, 0, -7), 40, parent=11), g("raven_tail", "raven_tail", (6, 0, 0), 37, parent=11), g("chain", "sway_chain", (0, 0, 7), 42), g("gem", "sway_gem", (4, 0, 5), 46), *(g("skirt", ("armour", "sway_skirt_front", i, i), (-4, 0, 0), T, out=1, pivot=(x, 11.8, -2.9), walk=(w, (-1.15, 0, 0), 75)) for i, T, x, w in ((0, 62, 2.1, 2), (1, 58, -2.5, 1))), g("skirt", ("armour", "sway_skirt_side", 0, 0), (0, 0, 4), 70, out=1, pivot=(4.4, 11.8, 0)), g("skirt", ("armour", "sway_skirt_side", 1, 1), (0, 0, -4), 70, 12, out=1, pivot=(-4.4, 11.8, .4))],
    "granite_warden": [g("beard", "sway_beard", (-2, 0, 1.5), 90, out=1), g("braid", "sway_braid_r", (-3, 0, 4), 74, 6, parent=0), g("braid", "sway_braid_l", (-3, 0, 4), 74, 20, parent=0), g("tabard", "sway_tabard", (-3, 0, 0), 84, out=1, walk=(3, (-1.15, 0, 0), 60)),
                       g("sash", "sway_sash", (-3, 0, 0), 92, 12, out=1, walk=(3, (-1, 0, 0), 60)), g("cape", ("armour", "sway_cape", 0, 0), (4, 0, -1.5), 96, out=1, walk=(3, (.9, 0, 0), 60)), g("cape", ("armour", "sway_cape", 1, 1), (4, 0, 1.5), 96, 18, out=1, walk=(3, (.9, 0, 0), 60))],
    "tempest_dancer": [g("tail", "sway_tail", (4, 0, 3), 72, walk=(4, (10, 0, 0), 1)), g("tail", "sway_tail_low", (6, 0, 6), 72, 9, parent=0), g("ring", "float_ring_0", bob=(1, 0, 0), bobT=60, parent=0), g("ring", "float_ring_1", bob=(0, 1.2, 0), bobT=60, bobLate=20, parent=1),
                       g("locks", "sway_locks", (0, 0, 3), 58), g("tassel", "sway_tassel", (5, 0, 7), 44), g("earrings", "sway_earrings", (6, 0, 0), 34), g("sash", "sway_sash", (0, 6, 4), 64, walk=(4, (0, 8, 0), 1)), g("sash", "sway_sash_end", (0, 9, 8), 64, 10, parent=7),
                       # the front cloths lie on the thighs: each goes with its own leg
                       *(g("skirt", ("armour", "sway_skirt_front", i, i), (-4, 0, 0), T, out=1, pivot=(x, 12, -3), walk=(w, (-1.15, 0, 0), 75)) for i, T, x, w in ((0, 60, -2.9, 1), (1, 66, .7, 3))),
                       g("skirt", ("armour", "sway_skirt", 0, 0), (0, 0, -4), 62, out=1), g("skirt", ("armour", "sway_skirt", 1, 1), (0, 0, 4), 62, 12, out=1), g("skirt", ("armour", "sway_skirt", 2, 3), (4, 0, 0), 74, out=1, walk=(3, (.7, 0, 0), 70)), g("chain", "sway_chain", (0, 0, -7), 42, out=1)],
    "runebound_scholar": [g("locks", "sway_locks", (0, 0, 2.5), 62), g("hair", "sway_back", (3, 0, 1.5), 74, out=1, walk=(4, (7, 0, 0), 1)), g("hair", "sway_bun", (3, 0, 3), 58, 9), g("chain", "sway_monocle", (0, 0, 5), 34), g("runes", "float_rune_high", (0, 4, 0), 96, bob=(0, .6, 0), bobT=80), g("runes", "float_rune_mid", (0, 4, 0), 96, 6, bob=(0, .6, 0), bobT=80, bobLate=6), g("runes", "float_rune_low", (0, 4, 0), 96, 12, bob=(0, .6, 0), bobT=80, bobLate=12), g("cape", "sway_cape", (3, 0, 0), 72, out=1, walk=(4, (8, 0, 0), 1)), g("tails", "sway_tails", (3, 0, 0), 78, 10, out=1, walk=(3, (.7, 0, 0), 60)), *(g("front", ("armour", "sway_front", i, i), (-3, 0, 0), T, out=1, pivot=(x, 12.4, -2.7), walk=(w, (-1.1, 0, 0), 75)) for i, T, x, w in ((0, 66, -3.1, 1), (1, 70, 3.1, 2))), g("sash", "sway_sash", (-4, 0, 2), 54, out=1, walk=(3, (-1.1, 0, 0), 75)), g("globe", "sway_sphere", (-3, 0, 5), 44, walk=(1, (-1.1, 0, 0), 75))],
}
# where: spec file, and the module with the follower's own drawing class; swing = share of the vanilla walk swing of the right / left arm; out = degrees the arm goes out per degree it swings back
L = {
    "aurora_maid": ("after.json", "sheet.py", (.5, 0), (0, 0)), "cinder_sage": ("source/after.json", None, (.5, 1), (0, 0)), "clockwork": ("source/follower.json", "source/sheet.py", (1, .5), (.33, 0)), "crimson_sovereign": ("source/after.json", None, (.5, 1), (0, 0)),
    "dawnbreaker": ("after.json", "render.py", (.5, .8), (0, 0)), "ember_archmage": ("source/after.json", None, (.25, 1), (0, 0)), "fenrir": ("source/after.json", "source/sheet.py", (.3, 1), (0, 0)), "gale_lancer": ("source/after.json", "source/sheets.py", (.5, 1), (0, 0)),
    "hollow_star": ("source/after.json", None, (.4, 1), (0, 0)), "last_bulwark": ("source/after.json", "source/sheet.py", (.5, 1), (0, 0)), "moonblade": ("after.json", "render.py", (.5, .5), (0, 0)), "stonehide": ("source/after.json", "source/sheet.py", (.5, .5), (0, 0)),
    "veil_empress": ("source/after.json", "source/sheet.py", (.5, 1), (0, 0)), "void_fletcher": ("after.json", "figure.py", (.5, 1), (0, 0)), "war_doll": ("source/look_after.json", "source/doll.py", (.25, 1), (0, 0)), "winterfang": ("source/after.json", "source/sheet.py", (.5, .5), (0, 0)),
    "world_tree_guardian": ("source/after.json", "source/sheet.py", (.5, .3), (0, 0)), "eclipse_queen": ("source/after.json", None, (.4, .2), (0, 0)), "heavenpiercer": ("source/after.json", "source/figure.py", (.5, 1), (0, 0)), "primordial_dragon": ("source/a.json", "source/sheet.py", (.5, 1), (0, 0)),
    "grace_of_the_first_dawn": ("source/after.json", "source/render.py", (0, 0), (0, 0)),                  # both hands hold the lotus: the arms do not swing
    "hearthguard": ("source/after.json", None, (.25, .3), (0, 0)),
    "thornbow": ("source/after.json", None, (.5, 1), (0, 0)),
    "dusk_acolyte": ("source/after.json", None, (.4, .3), (0, 0)),
    "ironvine": ("source/after.json", None, (.5, 1), (0, 0)),
    "sparkwright": ("source/after.json", None, (0, 0), (0, 0)),
    "mistwalker": ("source/after.json", None, (0, 0), (0, 0)),
    "abyss_harpooner": ("source/after.json", None, (.25, 1), (0, 0)),
    "stormcaller_regent": ("source/after.json", None, (0, .3), (0, 0)),
    "phoenix_vestal": ("source/after.json", None, (0, 0), (0, 0)),
    "obsidian_juggernaut": ("source/after.json", None, (.35, .8), (.2, 0)),
    "shadow_ronin": ("source/after.json", None, (.3, 0), (0, 0)),
    "starforge_artificer": ("source/after.json", None, (.3, .8), (0, 0)),
    "dragonbane_templar": ("source/after.json", None, (.4, 1), (0, 0)),
    "tempest_archon": ("source/after.json", None, (.3, .6), (0, 0)),
    "verdant_oracle": ("source/after.json", None, (0, 0), (0, 0)),
    "nightfall_huntress": ("source/after.json", None, (0, 1), (0, 0)),
    "titan_of_ash": ("source/after.json", None, (.15, .2), (0, 0)),
    "celestial_lancer": ("source/after.json", None, (.3, 1), (0, 0)),
    "emberwing_knight": ("source/after.json", None, (.3, 1), (0, 0)),
    "frostweaver": ("source/after.json", None, (0, 0), (0, 0)),
    "sunpetal_cleric": ("source/after.json", None, (.2, .15), (0, 0)),
    "ravenshot": ("source/after.json", None, (0, 1), (0, 0)),
    "granite_warden": ("source/after.json", None, (.3, .4), (0, 0)),
    "tempest_dancer": ("source/after.json", None, (.3, .2), (0, 0)),
    "runebound_scholar": ("source/after.json", None, (.25, 0), (0, 0)),
}

STAFFS = ("eclipse_queen", "ember_archmage", "war_doll", "gale_lancer", "cinder_sage", "hollow_star", "fenrir",
          "hearthguard", "dusk_acolyte", "ironvine", "sparkwright", "mistwalker", "abyss_harpooner", "stormcaller_regent", "phoenix_vestal", "obsidian_juggernaut", "shadow_ronin", "starforge_artificer", "dragonbane_templar", "tempest_archon", "titan_of_ash", "celestial_lancer", "crimson_sovereign", "emberwing_knight", "sunpetal_cleric", "granite_warden", "tempest_dancer", "runebound_scholar")
TWO = ("hearthguard", "sparkwright", "stormcaller_regent", "sunpetal_cleric", "granite_warden", "tempest_dancer", "runebound_scholar")      # something else in each hand: the left one is the group "weapon_l" and turns about its own fist                       # their weapon can be turned in the fist by a move (turns "weapon"), and what circles it goes along

def module(card, path):
    """the preview script as a module, with its command line switched off: only its classes and patches are wanted"""
    full = os.path.join(ART, card, path); sys.path[:0] = [os.path.dirname(full)]; spec = importlib.util.spec_from_file_location("look_" + card, full); m = importlib.util.module_from_spec(spec); src = open(full, encoding="utf8").read()
    if card == "moonblade": src = src[:src.index("want = sys.argv")]
    argv, sys.argv = sys.argv, [full]
    try: exec(compile(src, full, "exec"), m.__dict__)
    finally: sys.argv = argv
    return m

def mesh_file(path):
    quads, orbit, glow = [], {}, ("FFFFFF", .1, .6, 1.)
    for v in (l.split() for l in open(path)):
        if v and v[0] in ("q", "qn"): k = 5 if v[0] == "q" else 8; quads.append((int(v[1]), np.array([float(x) for x in v[2:2 + 4 * k]]).reshape(4, k)[:, :5]))
        elif v and v[0] == "orbit": orbit[int(v[1])] = [float(x) for x in v[2:10]]
        elif v and v[0] == "glow": glow = (v[1], *map(float, v[2:5]))
    return quads, orbit, glow

class Look:
    def __init__(self, card):
        self.card, self.groups, self.quads, self.images, self.pulses = card, [], [], [], [("FFFFFF", 0., 1., 1.)]
        self.dir = os.path.join(ART, card); path, mod, self.swing, self.out = L[card]; self.spec_path = os.path.join(self.dir, path); self.spec = json.load(open(self.spec_path)); self.base = os.path.dirname(self.spec_path); self.m = module(card, mod) if mod else None
        import preview; self.P = getattr(self.m, "P", None) or getattr(self.m, "pv", None) or getattr(self.m, "p", None) or preview; self.sr = self.P.sr; self.slim = bool(self.spec.get("slim")) or card == "void_fletcher"
        self.pivot = {"head": V(0, 24, 0), "body": V(0, 24, 0), "arm_r": V(-5, 21.5 if self.slim else 22, 0), "arm_l": V(5, 21.5 if self.slim else 22, 0), "leg_r": V(-1.9, 12, 0), "leg_l": V(1.9, 12, 0)}
        for i, l in enumerate(LIMBS): self.group("", l)                    # groups 0..5: what sits still on each limb
        self.pieces(); self.floats(); self.weapon(); self.part(); self.check()
    def part(self):
        """the two sides of a piece without thickness lie in one plane and would flicker through each other: each moves out by a thirtieth of a pixel, and the light painted on it goes along"""
        Q = self.quads; mid = np.array([q[3].mean(0) for q in Q]); nor = np.array([q[6] for q in Q]); area = np.array([q[7] for q in Q]); grp = np.array([q[2] for q in Q]); solid = np.array([q[0] == 0 for q in Q]); out = set()
        for i in np.flatnonzero(solid):
            if not (solid & (grp == grp[i]) & (nor @ nor[i] < (-.9 if self.card == "emberwing_knight" else -.999)) & (np.abs(area - area[i]) < (5e-6 if self.card in ("shadow_ronin", "emberwing_knight", *TWO[3:]) else 1e-6)) & (np.abs(mid - mid[i]).max(1) < 1e-5)).any(): continue
            d = mid - mid[i]; h = d @ nor[i]; out |= set(np.flatnonzero((grp == grp[i]) & (nor @ nor[i] > .999) & (h > -1e-4) & (h < .003) & (np.linalg.norm(d - np.outer(h, nor[i]), axis=1) < 1e-3)))
        for i in out: self.quads[i] = (*Q[i][:3], Q[i][3] + Q[i][6] * .002, *Q[i][4:])
        # sides of two boxes in one plane, looking the same way: the later box is the detail and lies a sixtieth of a pixel higher
        Q = self.quads; pts = np.array([q[3] for q in Q]); at = np.einsum("ij,ij->i", pts[:, 0], nor); size = np.sqrt(((pts - pts.mean(1)[:, None]) ** 2).sum(2).max(1)); mid = pts.mean(1); solid = np.array([q[0] < 2 for q in Q]); level = np.zeros(len(Q))
        for j in np.flatnonzero(solid):
            near = np.flatnonzero(solid[:j] & (grp[:j] == grp[j]) & (nor[:j] @ nor[j] > .9999) & (np.abs(pts[:j, 0] @ nor[j] - at[j]) < 4e-4) & (np.linalg.norm(mid[:j] - mid[j], axis=1) < size[:j] + size[j]))
            level[j] = max([level[i] + 1 for i in near if self.overlap(Q[i], Q[j])], default=0)
        for j in np.flatnonzero(level):
            d = mid - mid[j]; h = d @ nor[j]
            for i in np.flatnonzero((grp == grp[j]) & (nor @ nor[j] > .999) & (h > -1e-4) & (h < .003) & (np.linalg.norm(d - np.outer(h, nor[j]), axis=1) < 1e-3) & (~solid | (np.arange(len(Q)) == j))): self.quads[i] = (*self.quads[i][:3], self.quads[i][3] + nor[j] * .001 * level[j], *self.quads[i][4:])
        if self.card == "grace_of_the_first_dawn":                                    # white feathers turned from the sun went dark grey in the game: they take a part of the light from above
            self.quads = [(*q[:6], unit(2 * q[6] + V(0, -1, 0)), *q[7:]) if self.groups[q[2]]["name"] == "wing" else q for q in self.quads]
    def overlap(self, a, b):
        """do two faces in one plane show different colours in the same place (more than a third of a square pixel)?"""
        P = b[3][0] + GRID[:, :1] * (b[3][1] - b[3][0]) + GRID[:, 1:] * (b[3][3] - b[3][0]); see = []
        for q in (a, b):
            e = np.stack([q[3][1] - q[3][0], q[3][3] - q[3][0]], 1); k = np.linalg.lstsq(e, (P - q[3][0]).T, rcond=None)[0].T; im = self.images[q[5]][1]
            c = im[tuple(np.clip((q[4][0] + k[:, :1] * (q[4][1] - q[4][0]) + k[:, 1:] * (q[4][3] - q[4][0])).astype(int), 0, (im.shape[1] - 1, im.shape[0] - 1)).T[::-1])].astype(int); see.append((((k > .001) & (k < .999)).all(1) & (c[:, 3] > 25), c[:, :3]))
        return (see[0][0] & see[1][0] & (np.abs(see[0][1] - see[1][1]).sum(1) > 30)).mean() * b[7] * 256 > .3
    def at(self, p): return os.path.join(ASSETS, p[7:]) if p.startswith("assets:") else os.path.join(self.base, p)
    def image(self, key, im):
        for i, (k, _) in enumerate(self.images):
            if k == key: return i
        self.images.append((key, np.asarray(im.convert("RGBA")) if isinstance(im, Image.Image) else np.asarray(im).astype("uint8"))); return len(self.images) - 1
    def group(self, name, limb, parent=-1, pivot=V(0, 0, 0), sway=(0, 0, 0), T=60, late=0, out=0, bob=(0, 0, 0), bobT=60, bobLate=0, up=0, axis=(0, 1, 0), speed=0, step=0, walk=(0, (0, 0, 0), 0), hang=0, held=0):
        self.groups.append(dict(name=name, limb=LIMBS.index(limb), parent=parent, pivot=pivot, sway=sway, T=T, late=late, out=out, bob=bob, bobT=bobT, bobLate=bobLate, up=up, axis=axis, speed=speed, step=step, walk=walk, hang=hang, held=held)); return len(self.groups) - 1
    def quad(self, grp, pts, uv, img, n, mode, pulse=0, way=None):
        """pts and n in the pictures' space: blocks, y up, +z forward; way = how far each corner goes when the bow is drawn"""
        if np.linalg.norm(np.cross(pts[1] - pts[0], pts[3] - pts[0])) + np.linalg.norm(np.cross(pts[1] - pts[2], pts[3] - pts[2])) < 1e-9: return
        limb = LIMBS[self.groups[grp]["limb"]]; n = unit(n); p = (pts - self.pivot[limb] * (1, 1, -1) / 16 + (n * .002 if mode == 1 else 0)) * FLIP; w = np.cross(p[2] - p[0], p[3] - p[1]); way = None if way is None else way * FLIP
        if w @ (n * FLIP) < 0: p, uv, way = p[::-1], uv[::-1], None if way is None else way[::-1]
        self.quads.append((mode, pulse, grp, p, uv, img, n * FLIP, np.linalg.norm(w) / 2, way))
    def pieces(self):
        cubes, seen, table = [], {}, GROUPS[self.card]
        for d in self.spec["pieces"]:
            path = self.at(d["geo"]); geo = json.load(open(path, encoding="utf8"))["minecraft:geometry"][0]; bones = {b["name"]: b for b in geo["bones"]}; file = "parts" if "_parts" in path else "armour" if "_armour" in path else "other"
            for b in bones:
                other = set(bones) - {b}; tex = Image.open(self.at(d["tex"])); qs = self.sr.geo_quads(path, tex, other); gl = d.get("glow"); gs = self.sr.geo_quads(path, Image.open(self.at(gl)), other) if gl else [None] * len(qs); limb = self.P.limb(bones, b)
                if limb not in LIMBS: limb = self.P.limb(bones, bones[b]["parent"])
                for i in range(0, len(qs), 6): cubes.append((file, b, i // 6, limb, bones[b].get("pivot"), qs[i:i + 6], gs[i:i + 6], (self.image(d["tex"], tex), self.image(gl, Image.open(self.at(gl))) if gl else 0)))
        F = V(1, 1, -1) / 16; pts = lambda q: np.stack([q[0], q[0] + q[1], q[0] + q[1] + q[2], q[0] + q[2]]) * F; owner = {}; first = len(self.groups); made = []
        for k, t in enumerate(table):
            sel = t["sel"]; mine = [c for c in cubes if id(c) not in owner and (c[1] == sel if isinstance(sel, str) else c[0] == sel[0] and c[1] == sel[1] and sel[2] <= c[2] <= sel[3] and (len(sel) < 5 or (np.mean([pts(q)[:, 0].mean() for q in c[5]]) < 0) == (sel[4] == "r")))]
            assert mine, (self.card, t["name"], sel); all_ = np.concatenate([pts(q) for c in mine for q in c[5]]); mid = (all_.min(0) + all_.max(0)) / 2; pv = t["pivot"]
            if pv is None: pv = V(*mine[0][4]) * F if isinstance(sel, str) else all_[all_[:, 1] >= np.quantile(all_[:, 1], .85)].mean(0)
            elif isinstance(pv, str): pv = mid
            else: pv = V(*pv) * F
            w = np.linalg.svd(np.stack([pts(q).mean(0) for c in mine for q in c[5]]) - mid)[2] if len(mine) > 1 or t["bob"] == "shaft" else np.eye(3); spin = t["spin"] or ((0, 1, 0), 0, 0); axis = w[2] * np.sign(w[2][np.abs(w[2]).argmax()]) if isinstance(spin[0], str) else unit(V(*spin[0])); bob = w[0] * .6 if t["bob"] == "shaft" else V(*t["bob"]); walk = t["walk"] or (0, (0, 0, 0), 0)
            if walk == "fit": walk = self.fit(mine, pv, pts)
            grp = self.group(t["name"], mine[0][3], -1 if t["parent"] is None else made[t["parent"]], pv, t["sway"], t["T"], t["late"], t["out"], bob / 16, t["bobT"], t["bobLate"], t["up"], axis, spin[1], spin[2], walk, t["hang"]); made.append(grp)
            assert all(c[3] == mine[0][3] for c in mine), (self.card, t["name"], "sits on two limbs")
            for c in mine: owner[id(c)] = grp
        self.cubes = len(cubes)
        for c in cubes:
            for q, e in zip(c[5], c[6]):
                for one, mode, img in ((q, 0, c[7][0]), (e, 1, c[7][1])):
                    if one is None: continue
                    u, v, w, h = one[5]; r = one[4][int(v):max(int(v) + 1, int(math.ceil(v + h))), int(u):max(int(u) + 1, int(math.ceil(u + w)))]
                    if r.size and (r[..., 3] > 25).any(): self.quad(owner.get(id(c), LIMBS.index(c[3])), pts(one), V((u, v), (u + w, v), (u + w, v + h), (u, v + h)), img, one[3] * V(1, 1, -1), mode)
        if self.spec.get("skin_glow"):
            im = Image.open(self.at(self.spec["skin_glow"])); k = self.image("skin_glow", im)
            for i, one in enumerate(self.sr.skin_quads(im)):
                u, v, w, h = one[5]; r = one[4][int(v):int(math.ceil(v + h)), int(u):int(math.ceil(u + w))]
                if (r[..., 3] > 25).any(): self.quad(LIMBS.index(list(self.sr.PARTS)[i // 12]), pts(one), V((u, v), (u + w, v), (u + w, v + h), (u, v + h)), k, one[3] * V(1, 1, -1), 1)
    def floats(self):
        """what hovers round the follower by itself, on the body limb: the spec's "floats", each {"name", "mesh" (.txt, .png or "sheet", _glow.png), "scale" (model pixels a unit), "at" (model pixels, front -z), "turn" (degrees: leans
        back, faces its left, rolls), "move" (what g() takes)}. "parent" = number of an earlier float. One without a mesh only carries others round its "at"; "ring" = [degrees from the front to its left, radius, height] places one on
        the round its parent's spin takes it, facing outward. "leaf" = degrees it turns to either side about its own upright edge, like the leaf of a book (keep the book's lean small)."""
        made = []
        def rot(axis, deg): a = math.radians(deg); x, y, z = unit(V(*axis)); K = V((0, -z, y), (z, 0, -x), (-y, x, 0)); return np.eye(3) + math.sin(a) * K + (1 - math.cos(a)) * K @ K
        for f in self.spec.get("floats", []):
            t = g(f["name"], None, **f.get("move", {})); spin = t["spin"] or ((0, 1, 0), 0, 0); up = f.get("parent"); pitch, yaw, roll = f.get("turn", (0, 0, 0)); M = np.eye(3); sway = t["sway"]
            if "ring" in f:
                a, r, h = f["ring"]; axis, c = made[up][1:]; side = np.cross((0, 1, 0), axis); M = rot(side, math.degrees(math.acos(axis[1]))) if np.linalg.norm(side) > 1e-6 else M; yaw += a; at = c + M @ V(r * math.sin(math.radians(a)), h, r * math.cos(math.radians(a))) / 16
            else: at = V(*f["at"]) * (1, 1, -1) / 16
            M = M @ rot((0, 1, 0), yaw) @ rot((1, 0, 0), -pitch) @ rot((0, 0, 1), roll)
            if "leaf" in f: sway = M[:, 1] * f["leaf"]                         # shortcut: the pose turns about x, y, z one after the other, so a book that leans more than 10 degrees would see its leaf drift off the spine
            move = {k: t[k] for k in ("T", "late", "out", "bobT", "bobLate", "up")}; grp = self.group(f["name"], "body", -1 if up is None else made[up][0], at, sway, bob=V(*t["bob"]) / 16, axis=unit(V(*spin[0])), speed=spin[1], step=spin[2], **move); made.append((grp, unit(V(*spin[0])), at))
            if "mesh" not in f: continue
            path = self.at(f["mesh"]); sheet = self.at(f.get("sheet", f["mesh"])); Q, _, light = mesh_file(path + ".txt"); im, gl = (Image.open(sheet + e) for e in (".png", "_glow.png")); T, G = self.image(sheet, im), self.image(sheet + "_glow", gl)
            if light not in self.pulses: self.pulses.append(light)
            for l, q in Q: p = q[:, :3] * f.get("scale", 1) / 16 @ M.T + at; self.solid(grp, p, q[:, 3:5] * im.width / 128, G if l == 2 else T, np.cross(p[1] - p[3], p[0] - p[2]), l, self.pulses.index(light))
    def fit(self, cubes, pv, pts):
        """how her wings give way to the limbs: the one turn about the root that points the resting wing where the drawn one points at a 30 degree stride"""
        _, tmp = self.m.follower(30.); path = os.path.join(tmp, "war_doll_parts.geo.json"); g = json.load(open(path))["minecraft:geometry"][0]; other = {b["name"] for b in g["bones"]} - {cubes[0][1]}; qs = self.sr.geo_quads(path, Image.open(self.at(self.spec["pieces"][0]["tex"])), other)
        a, b = (np.concatenate([pts(q) for c in cubes for q in f(c)]) - pv for f in (lambda c: c[5], lambda c: qs[6 * c[2]:6 * c[2] + 6])); u, v = unit(a.mean(0)), unit(b.mean(0)); x = np.cross(u, v); K = V((0, -x[2], x[1]), (x[2], 0, -x[0]), (-x[1], x[0], 0)); R = np.eye(3) + K + K @ K / (1 + u @ v)      # the shortest turn: no roll
        y = math.asin(-R[2, 0]); r = np.degrees(V(math.atan2(R[2, 1], R[2, 2]), y, math.atan2(R[1, 0], R[0, 0]))); print("   wing in a stride: turn", r.round(1), "off by at most", round(float(np.linalg.norm(a @ R.T - b, axis=1).max() * 16), 1), "px"); return 3, r / 30, 30
    # ------------------------------------------------ what is in the hands
    def bow(self):
        """an archer's bow: "away" = where the back of the limbs points (away from the archer), "up" = its upper limb, both in the space of the body while the arm rests; its middle (mesh 0 0 0: grip and line of the arrow) sits in the middle of
        the fist. <mesh>.txt = without arrow, _nock.txt = with it (quad for quad the same as _full.txt), _full.txt = fully drawn: the way of every corner between those two is written down too. The arrow is a group of its own"""
        b = self.spec["bow"]; (Q, orbit, light), full = mesh_file(self.at(b["mesh"] + "_nock.txt")), mesh_file(self.at(b["mesh"] + "_full.txt"))[0]; ys = np.concatenate([q[:, 1] for l, q in mesh_file(self.at(b["mesh"] + ".txt"))[0] if l < 2]); k = b["length"] / (ys.max() - ys.min())
        x = unit(V(*b["away"])); y = V(*b["up"]); y = unit(y - x * (x @ y)); M = self.P.turn(self.spec["pose"]["arm_r"]).T @ np.stack([x, y, np.cross(x, y)], 1); at = V(-5.5 if self.slim else -6, 13, 0) / 16; put = lambda p: p * k @ M.T + at
        loose = np.zeros(len(Q), bool)
        for v in (l.split() for l in open(self.at(b["mesh"] + "_nock.txt")) if l.startswith("# part ")): loose[int(v[3]):int(v[3]) + int(v[4])] |= v[2].startswith("arrow") or v[2] in ("fletching", "head_halo")
        im = Image.open(self.at(b["mesh"] + ".png")); gl = Image.open(self.at(b["mesh"] + "_glow.png")); T, G = self.image("bow", im), self.image("bow_glow", gl); scale = im.width / 128; self.pulses.append(light); pulse = len(self.pulses) - 1
        base = self.group("weapon", "arm_r", pivot=at, held=1); arrow = self.group("arrow", "arm_r", parent=base, pivot=at, held=1); turning = {}; assert len(Q) == len(full) and loose.any()
        for (l, q), (_, f), a in zip(Q, full, loose):
            p = put(q[:, :3]); n = np.cross(p[2] - p[0], p[3] - p[1]); grp = arrow if a else base; way = (f[:, :3] - q[:, :3]) * k @ M.T; way = way if np.abs(way).max() > 1e-5 else None
            if l > 2:
                if l not in turning: o = orbit[l]; turning[l] = self.group("weapon_turn", "arm_r", parent=base, pivot=put(V(*o[:3])), axis=unit(M @ V(*o[3:6])), speed=o[6], held=1)
                grp = turning[l]; way = None                                            # sparks go on circling where the tip was
            if l != 2: self.solid(grp, p, q[:, 3:5] * scale, T, n, 0, pulse, way)
            if l >= 2: self.solid(grp, p, q[:, 3:5] * scale, G, n, 2, pulse, way)
    def weapon(self):
        if "bow" in self.spec: return self.bow()
        c, s = self.card, self.spec; W = lambda *p: os.path.join(ART, "weapons", *p)
        f = self.m.Fletcher(self.spec_path) if c == "void_fletcher" else self.m.Maid(self.spec_path) if c == "aurora_maid" else self.m.F(self.spec_path) if c in ("stonehide", "world_tree_guardian") else self.m.rest() if c == "heavenpiercer" else self.m.Grace(self.spec_path) if c == "grace_of_the_first_dawn" else self.m.Lancer(self.spec_path) if c == "gale_lancer" else self.P.Follower(self.spec_path)
        if c == "aurora_maid":
            for (hand, point, spin, quads), what in zip(f.items, s["held"]):
                grp = self.group(what, hand, pivot=point, sway=(6, 0, 3) if what == "lantern" else (0, 0, 0), T=44, hang=2, held=1 if hand == "arm_r" else 2); self.pulses.append(("FFFFFF", .12, .5, 1.)); P0 = np.concatenate([q[1] for q in quads]).mean(0)
                for _, p, uv, tex, mode in quads:
                    p = p @ spin.T + point; n = np.cross(p[2] - p[0], p[3] - p[1]); self.solid(grp, p, np.asarray(uv, float), self.image((what, tex.shape, int(tex.sum())), tex), n, 2 if mode == "add" else 0, len(self.pulses) - 1)
            return
        if c == "grace_of_the_first_dawn":                                          # level between both palms: it goes with the right arm, which the left one mirrors
            w = s["weapons"][0]; at = V(*w["at"]) / 16; pv = self.pivot["arm_r"] * (1, 1, -1) / 16; mid = (at - pv) @ self.P.turn(s["pose"]["arm_r"]) + pv; o, light = mesh_file(self.at(w["mesh"]))[1:]; self.pulses.append(light)
            base = self.group("weapon", "arm_r", pivot=mid, hang=2, held=1); sun = self.group("weapon", "arm_r", parent=base, pivot=mid + V(*o[3][:3]) / 40, axis=(0, 1, 0), speed=o[3][6], held=1); T, G = (self.image(k, Image.open(self.at(w[k]))) for k in ("tex", "glow"))
            for n, p, uv, _, mode in f.lotus: p = p - at + mid; self.solid(sun if n == "sun" else base, p, uv, G if mode == "add" else T, np.cross(p[2] - p[0], p[3] - p[1]), 2 if mode == "add" else 0, len(self.pulses) - 1)
            return
        items = [(w.get("hand", "r"), self.at(w["mesh"]), self.at(w["tex"]), self.at(w["glow"])) for w in s.get("weapons", [])] + [(w["hand"], *(self.at(w["mesh"] + e) for e in (".txt", ".png", "_glow.png"))) for w in s.get("held", [])]
        if c == "veil_empress": items = [("r", *(W("veilbow_brokenbond", "mesh", "veilbow" + e) for e in (".txt", ".png", "_glow.png")))]
        placed = f.bow if c == "heavenpiercer" else f.parts
        if c == "heavenpiercer": b = self.at("../weapon/heavenpiercer_bow"); items = [("r", b + ".txt", b + ".png", b + "_glow.png")]
        if c == "gale_lancer": a = math.radians(self.m.HOLD); tip, edge = V(0, math.cos(a), math.sin(a)), V(0, -math.sin(a), math.cos(a)); M = np.stack([-edge, tip, np.cross(-edge, tip)], 1); placed = [("arm_r", p @ M.T + self.m.FIST, *r) for p, *r in f.weapon]
        for hand, mesh, tex, glow in items:
            limb = "arm_" + hand; Q, orbit, light = mesh_file(mesh); k = next((i for i, q in enumerate(Q) if q[0] != 0), len(Q)); want = [q[:, 3:5] for _, q in Q[:k]]; im = Image.open(tex); scale = im.width / 128
            # the weapon's quads stand in file order somewhere in the follower's list: found by their picture coordinates
            mine = [q for q in placed if q[0] == limb and q[3].shape[1] == im.width]; i0 = next(i for i in range(len(mine)) if len(mine) - i >= k and all(np.abs(mine[i + j][2] - want[j] * scale).max() < .02 for j in range(min(k, 12)))); same = lambda j: i0 + j < len(mine) and np.abs(mine[i0 + j][2] - Q[j][1][:, 3:5] * scale).max() < .02; thin = lambda n: (lambda v: v[2] < .01 * v[0])(np.linalg.svd((lambda a: a - a.mean(0))(np.concatenate([q[:, :3] for _, q in Q[:n]])))[1])
            if thin(k): k = next((j for j in range(len(Q)) if not same(j)), len(Q))      # a shield whose first quads lie in one plane does not say which way is out
            a = np.concatenate([q[:, :3] for _, q in Q[:k]]); assert not thin(k), (c, 'flat'); b = np.concatenate([mine[i0 + j][1] for j in range(k)]); A = np.linalg.lstsq(np.c_[a, np.ones(len(a))], b, rcond=None)[0]; err = np.abs(np.c_[a, np.ones(len(a))] @ A - b).max(); assert err < 2e-3, (c, mesh, err)
            put = lambda p: np.c_[p, np.ones(len(p))] @ A; T, G = self.image(tex, im), self.image(glow, Image.open(glow)); cap = .3 if c == "winterfang" else 1.; self.pulses.append((light[0], light[1], light[2] * cap, light[3] * cap)); pulse = len(self.pulses) - 1; held = 1 if hand == "r" else 2; fist = self.m.FIST if c == "gale_lancer" else V(*(next(w for w in s["weapons"] if w["hand"] == hand) if c in TWO else s["weapons"][0]).get("at", (-5 if hand == "r" else 5, 13.2, .32))) / 16 if c in STAFFS else None; base = self.group("weapon_l" if c in TWO and hand == "l" else "weapon", limb, pivot=self.m.GRIP if c == "heavenpiercer" else V(0, 0, 0) if fist is None else fist, held=held); turning = {}
            handed = np.sign(np.linalg.det(A[:3]))
            flap = {}
            if c == "phoenix_vestal":                                                  # the bird in the bowl beats its wings: from the root, about the way it looks
                for first, side in ((532, 1), (852, -1)): flap.update(dict.fromkeys(range(first, first + 320), self.group("bird_wing", limb, base, put(V(2.2 * side, 13, .6)[None])[0], unit(V(0, 0, 1) @ A[:3]) * handed * 13 * side, 34, held=held)))
            for i, (l, q) in enumerate(Q):
                if c == "last_bulwark" and l > 2: continue                         # the rune ring stays off, as in the approved picture
                p = put(q[:, :3]); n = np.cross(p[2] - p[0], p[3] - p[1]) * handed; grp = flap.get(i, base)
                if l > 2:
                    if l not in turning: o = orbit[l]; ax = unit(V(*o[3:6]) @ A[:3]); turning[l] = self.group("weapon" if fist is None else "weapon_turn", limb, -1 if fist is None else base, pivot=put(V(o[:3]))[0], axis=ax * handed, speed=o[6], held=held)
                    grp = turning[l]
                uv = q[:, 3:5] * scale
                if l != 2 and not (c == "gale_lancer" and l > 2): self.solid(grp, p, uv, T, n, 0, pulse)
                if l >= 2: self.solid(grp, p, uv, G, n, 2, pulse)
    def solid(self, grp, p, uv, img, n, mode, pulse, way=None):
        im = self.images[img][1]; a, b = np.floor(uv.min(0) + 1e-3).astype(int), np.ceil(uv.max(0) - 1e-3).astype(int); r = im[max(0, a[1]):max(b[1], a[1] + 1), max(0, a[0]):max(b[0], a[0] + 1)]
        if r.size and (r[..., 3] > 25).any() and (mode != 2 or r[..., :3].any()): self.quad(grp, p, uv, img, n, mode, pulse if mode == 2 else 0, way)
    def check(self): assert len(self.quads) < 6000 and len(self.groups) < 64, (self.card, len(self.quads), len(self.groups))
    # ------------------------------------------------ one picture, one file
    def atlas(self):
        box = {}
        for q in self.quads:
            a, b = np.floor(q[4].min(0) + 1e-3).astype(int), np.ceil(q[4].max(0) - 1e-3).astype(int); o = box.get(q[5]); box[q[5]] = (a, b) if o is None else (np.minimum(a, o[0]), np.maximum(b, o[1]))
        for i, (a, b) in box.items(): h, w = self.images[i][1].shape[:2]; box[i] = (np.maximum(a, 0), np.minimum(np.maximum(b, a + 1), (w, h)))
        order = sorted(box, key=lambda i: -(box[i][1] - box[i][0])[1]); best = None
        for W in (256, 512, 1024):
            x = y = row = 0; at = {}
            for i in order:
                w, h = box[i][1] - box[i][0]
                if w > W: break
                if x + w > W: x, y, row = 0, y + row, 0
                at[i] = (x, y); x += w; row = max(row, h)
            else:
                size = W, int(y + row)
                if best is None or W * size[1] < best[0][0] * best[0][1]: best = size, at
        (W, Hh), at = best; im = np.zeros((Hh, W, 4), "uint8")
        for i, (x, y) in at.items(): a, b = box[i]; part = self.images[i][1][a[1]:b[1], a[0]:b[0]]; im[y:y + part.shape[0], x:x + part.shape[1]] = part
        self.offset = {i: (np.array(at[i]) - box[i][0]) for i in at}; self.size = W, Hh; return Image.fromarray(im)
    def write(self):
        im = self.atlas(); d = os.path.join(OUT, "textures", "entity", "gacha", "look"); os.makedirs(d, exist_ok=True); im.save(os.path.join(d, self.card + "_look.png"), optimize=True); Image.open(self.at(self.spec["skin"])).convert("RGBA").save(os.path.join(d, self.card + ".png"), optimize=True)
        o = io.BytesIO(); w = lambda f, *a: o.write(struct.pack(">" + f, *a)); w("bb", 2 if "bow" in self.spec else 1, self.slim)
        from bake_fx import euler
        for l in LIMBS:
            r = [float(x) for x in self.spec.get("pose", {}).get(l, (0, 0, 0))]
            if l.endswith("_l"): r[1], r[2] = -r[1], -r[2]
            w("3f", *euler(r))
        w("4f", *self.swing, *self.out); w("b", len(self.pulses)); [w("i3f", int(p[0], 16), *p[1:]) for p in self.pulses]; w("b", len(self.groups)); D = math.pi / 180
        for q in self.groups:
            n = q["name"].encode(); w("b", len(n)); o.write(n); limb = LIMBS[q["limb"]]; pv = (q["pivot"] - self.pivot[limb] * (1, 1, -1) / 16) * FLIP if len(self.groups) else 0
            w("bbbb", q["limb"], q["parent"], q["hang"], q["held"]); w("3f", *pv); w("3f", *(V(*q["sway"]) * FLIP * D)); w("ffb", q["T"], q["late"], bool(q["out"])); w("3f", *(q["bob"] * FLIP if len(q["bob"]) else (0, 0, 0))); w("ffb", q["bobT"], q["bobLate"], bool(q["up"])); w("3f", *(V(*q["axis"]) * FLIP)); w("fb", q["speed"] * D, int(q["step"]))
            w("b", q["walk"][0]); w("3f", *(V(*q["walk"][1]) * FLIP * (D if q["walk"][0] == 4 else 1))); w("f", q["walk"][2] * (1 if q["walk"][0] == 4 else D))
        runs = {}
        for q in self.quads: runs.setdefault((2 if q[0] == 2 else 0, q[1]), []).append(q)
        w("b", len(runs)); size = V(*self.size)
        for (mode, pulse), qs in sorted(runs.items()):
            qs.sort(key=lambda q: -q[7]); area = np.cumsum([q[7] for q in qs]); cut = lambda s: int(np.searchsorted(area, area[-1] * s) + 1); w("bbHHH", mode, pulse, len(qs), min(len(qs), cut(.97)), min(len(qs), cut(.85), 420))
            for q in qs: w("bb", q[2], q[0] == 1); w("3b", *(np.round(q[6] * 127).astype(int))); [w("3f2f", *p, *((uv + self.offset[q[5]]) / size)) for p, uv in zip(q[3], q[4])]; "bow" in self.spec and (w("b", q[8] is not None), q[8] is not None and w("12f", *q[8].ravel()))
        d = os.path.join(OUT, "follower_look"); os.makedirs(d, exist_ok=True); data = gzip.compress(o.getvalue(), 9, mtime=0); open(os.path.join(d, self.card + ".look.gz"), "wb").write(data)
        n = lambda m: sum(q[0] == m for q in self.quads); print(f"{self.card}: {self.cubes} cubes, {n(0)} solid, {n(1)} lit, {n(2)} glow quads, {len(self.groups)} groups, picture {self.size}, {len(data) // 1024} KB")

if __name__ == "__main__":
    if len(sys.argv) == 2: Look(sys.argv[1]).write()
    else:
        todo = sys.argv[1:] or list(L); run = []; bad = []
        while todo or run:
            while todo and len(run) < 6: c = todo.pop(0); run.append((c, subprocess.Popen([sys.executable, "-B", __file__, c], stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)))
            c, p = run.pop(0); out = p.communicate()[0]; print(out.strip()[-1500:]); bad += [c] if p.returncode else []
        sys.exit("failed: " + ", ".join(bad) if bad else 0)
