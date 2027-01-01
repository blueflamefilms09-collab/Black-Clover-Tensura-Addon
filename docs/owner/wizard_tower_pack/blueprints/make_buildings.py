#!/usr/bin/env python3
"""Block plans of the Wizard Tower and the exam coliseum (Wizard Tower pack). Every block of the pictures comes from the two functions tower() and coliseum(); nothing is painted.

    python make_buildings.py stats                         # size, blocks, chunks, how many pieces
    python make_buildings.py draw <1.21.1 client jar> out  # the pictures (needs numpy, scipy, Pillow; a few minutes per picture on 6 cores)
    python make_buildings.py nbt out                       # structure pieces, 48 blocks at most (run next to tools/labyrinth/nbt.py and template.py)
    python make_buildings.py game out.bin                  # 7.26.0: the tower as the mod reads it (src/main/resources/data/anime_multiverse/wizard_tower/tower.bin, class wizard.tower.TowerPlan)
    python make_buildings.py game out.bin coliseum        # the exam coliseum in the same form (coliseum.bin, class exam.ExamPlace)

The tower is what the game builds (7.26.0); the coliseum is still a first plan: full blocks and slabs only.
Axes: x east, z south, y up; y = 0 is the ground outside. The jar is only read for its textures and never copied into the pack."""
import io, math, sys, zipfile
from multiprocessing import Pool
import numpy as np

# name -> (block id, texture top, texture side, box or None, light 0..1)
SLAB, POST, LAMP = (0, 0, 0, 1, .5, 1), (.375, 0, .375, .625, 1, .625), (.28, .1, .28, .72, .75, .72)
T = {}
def b(name, top=None, side=None, box=None, light=0, block=None, tint=None): T[name] = (len(T) + 1, top or name, side or top or name, box, light, block or "minecraft:" + name, tint)
for n in "mud_bricks packed_mud bricks tuff_bricks polished_tuff tuff stone_bricks mossy_stone_bricks cracked_stone_bricks andesite polished_andesite deepslate_tiles deepslate_bricks polished_deepslate mangrove_planks dark_oak_planks spruce_planks calcite gold_block lapis_block smooth_stone moss_block coarse_dirt sand end_stone_bricks quartz_bricks oxidized_copper blue_concrete green_concrete black_concrete yellow_concrete light_gray_concrete red_concrete purple_concrete cyan_concrete light_blue_concrete lime_concrete white_concrete gray_concrete red_nether_bricks cut_sandstone polished_diorite".split(): b(n)
b("chiseled_tuff_bricks", "chiseled_tuff_bricks_top", "chiseled_tuff_bricks"); b("bookshelf", "spruce_planks", "bookshelf"); b("dark_oak_log", "dark_oak_log_top", "dark_oak_log"); b("mangrove_log", "mangrove_log_top", "mangrove_log")
b("smooth_sandstone", "sandstone_top"); b("sandstone", "sandstone_top", "sandstone"); b("chiseled_sandstone", "sandstone_top", "chiseled_sandstone"); b("dirt_path", "dirt_path_top", "dirt_path_side")
b("sea_lantern", light=1); b("ochre_froglight", "ochre_froglight_top", "ochre_froglight_side", light=1); b("yellow_glass", "yellow_stained_glass", light=.55, block="minecraft:yellow_stained_glass")
b("polished_tuff_slab", "polished_tuff", box=SLAB); b("spruce_slab", "spruce_planks", box=SLAB); b("smooth_sandstone_slab", "sandstone_top", box=SLAB); b("mangrove_slab", "mangrove_planks", box=SLAB); b("tuff_brick_slab", "tuff_bricks", box=SLAB)
b("dark_oak_fence", "dark_oak_planks", box=POST); b("lantern", "gold_block", box=LAMP, light=1)
b("glass", "glowstone+glass"); b("glowstone", light=1); b("crimson_planks"); b("crimson_slab", "crimson_planks", box=SLAB); b("dark_oak_slab", "dark_oak_planks", box=(0, .5, 0, 1, 1, 1), block="minecraft:dark_oak_slab[type=top]")
b("candle", "calcite", box=(.38, 0, .38, .62, .4, .62), light=1, block="minecraft:candle[candles=3,lit=true]"); b("lectern", "lectern_top", "lectern_front", box=(.1, 0, .1, .9, 1, .9), block="minecraft:lectern[facing=south]")
b("air_light", "calcite", box=(.44, .1, .44, .56, .5, .56), light=1, block="minecraft:light[level=13]")                   # a floating candle: the game draws it, the block only gives the light
b("secret_chest", "dark_oak_planks", box=(.06, 0, .06, .94, .88, .94), block="minecraft:chest[facing=south]")
LAST = len(T)                                                                    # everything after this only stands in the picture, it is not part of the build
b("grass_block", "grass_block_top", "grass_block_side", tint=(.50, .72, .30)); b("dark_oak_leaves", tint=(.34, .58, .20)); b("oak_leaves", tint=(.42, .66, .24)); b("oak_log", "oak_log_top", "oak_log"); b("dirt", "coarse_dirt")
for i, c in enumerate(("red_wool", "blue_wool", "green_wool", "purple_wool", "gray_wool", "white_wool", "black_wool", "yellow_wool")): b("man_" + c, c, box=(.22, 0, .3, .78, 1, .7)); b("fly_" + c, c, box=(.1, .3, .2, .9, .55, .8), light=.25)
b("head", "packed_mud", box=(.26, 0, .26, .74, .55, .74))
ID = {n: v[0] for n, v in T.items()}; AIR = 255                                  # AIR: the build clears this place (hall, seats), 0: whatever the world has there


class Plan:
    def __init__(s, x0, x1, y0, y1, z0, z1):
        s.o = (x0, y0, z0); s.a = np.zeros((x1 - x0 + 1, y1 - y0 + 1, z1 - z0 + 1), np.uint8)
        s.X, s.Z = np.meshgrid(np.arange(x0, x1 + 1), np.arange(z0, z1 + 1), indexing="ij"); s.R = np.hypot(s.X, s.Z); s.A = np.degrees(np.arctan2(s.X, -s.Z)) % 360        # angle: 0 north, 90 east
        s.rng = np.random.default_rng(7)
    def lay(s, y, mask, what):
        """what: a name, or {name: share} for a mix."""
        if not s.o[1] <= y < s.o[1] + s.a.shape[1]: return
        m = np.broadcast_to(mask, s.X.shape); L = s.a[:, y - s.o[1], :]
        if isinstance(what, dict):
            v = s.rng.choice([ID.get(k, AIR) for k in what], size=int(m.sum()), p=np.array(list(what.values())) / sum(what.values())); L[m] = v
        else: L[m] = ID.get(what, AIR)
    def col(s, x, z, y0, y1, what):
        for y in range(y0, y1): s.a[x - s.o[0], y - s.o[1], z - s.o[2]] = ID.get(what, AIR)
    def cone(s, cx, cz, y, r, h, what, eave=1):
        q = np.hypot(s.X - cx, s.Z - cz)
        for i in range(h + 1): s.lay(y + i, q <= (r + eave) * (1 - i / h) + .3, what)
        s.col(cx, cz, y + h, y + h + 3, "gold_block")


def near(a, b_): return np.abs((a - b_ + 180) % 360 - 180)


WALL = {"mud_bricks": 74, "packed_mud": 17, "bricks": 9}
FOOT = {"mossy_stone_bricks": 34, "stone_bricks": 40, "moss_block": 10, "cracked_stone_bricks": 16}
ROOF = {"mangrove_planks": 88, "red_nether_bricks": 12}
F0, TOPH = 6, 126                                                                # floor of the hall, top of the crown
GALLERIES = list(range(16, 87, 10)); STAR = 94; TURN = 205                          # TURN: where the long stairs start, left of the gate, so the way to the wizard is free


def window(s, y, k, tall, mid, half, ro, axis=None):
    """One row of a real window: a stone frame, leaded glass one block deep, glowstone behind it. mid: distance from its middle in blocks, ro: how deep in the wall (0 = the face)."""
    top = tall - 3; w = half if k < top else half - (k - top + 1) * half / 3.4
    s.lay(y, (mid <= w + 1.1) & (ro > -.4) & (ro <= 1.2), "polished_tuff" if 0 <= k < tall else "chiseled_tuff_bricks")
    if not 0 <= k < tall: return
    s.lay(y, (mid <= w) & (ro > -.4) & (ro <= 1.2), "air"); s.lay(y, (mid <= w) & (ro > 1.2) & (ro <= 2.3), "dark_oak_planks" if k == top - 1 else "glass"); s.lay(y, (mid <= .5) & (mid <= w) & (ro > 1.2) & (ro <= 2.3), "dark_oak_planks"); s.lay(y, (mid <= w + .4) & (ro > 2.3) & (ro <= 3.5), "glowstone")


def tower():
    s = Plan(-56, 56, -8, 142, -56, 96); X, Z, R, A = s.X, s.Z, s.R, s.A
    # yard and mound
    for y in range(-8, 0): s.lay(y, R <= 54.5, "stone_bricks" if y < -1 else {"polished_tuff": 5, "tuff_bricks": 5, "andesite": 2})
    for y in range(0, F0): s.lay(y, R <= 40.5 - y, {"stone_bricks": 6, "mossy_stone_bricks": 3, "cracked_stone_bricks": 1}); s.lay(y, (R <= 40.5 - y) & (R > 39.5 - y), "polished_tuff_slab")
    for y in range(0, 24): s.lay(y, (R < 53) & (R > 41), "air")
    for y in range(0, 1): s.lay(y, (R > 43) & (R < 50) & (near(A, 180) > 14) & (near((A * 8) % 360, 180) < 130), "moss_block")
    # the great drum, light brown brick like in the anime
    for y in range(F0 - 1, TOPH - 14):
        ro = 31 - max(0, y - 10) * .02
        s.lay(y, (R <= ro) & (R > ro - 4.2), WALL if y > 13 else FOOT)
        s.lay(y, R <= ro - 4.2, "air")
        rib = (near((A * 16) % 360, 180) < 34) & (R > ro - .5) & (R <= ro + 1.3)
        if y < 104: s.lay(y, rib, {"tuff_bricks": 6, "polished_tuff": 3} if y > 13 else FOOT)
        if y in (13, 40, 66, 92): s.lay(y, (R > ro - 1) & (R <= ro + 1.6), "chiseled_tuff_bricks")
        if y in (14, 41, 67, 93): s.lay(y, (R > ro - 1) & (R <= ro + 1.6), "polished_tuff_slab")
        for g in GALLERIES[::2] + [STAR + 3]:                                    # tall windows with a pointed top, between the ribs
            if -1 <= y - g - 2 <= 9: window(s, y, y - g - 2, 9, near((A * 16) % 360, 0) / 16 * math.pi / 180 * ro, 2.6, ro - R)
    # the crown: three grey rings, wider than the drum
    for y, r in [(112, 30), (113, 31), (114, 32), (115, 33), (116, 33.4), (117, 33.4), (118, 33.4), (119, 32.6), (120, 32.6), (121, 34.2), (122, 34.2), (123, 34.2), (124, 33.4)]:
        s.lay(y, (R <= r) & (R > 24.5), "chiseled_tuff_bricks" if y in (117, 122) else {"tuff_bricks": 5, "polished_tuff": 3, "tuff": 1})
    s.lay(125, (R <= 33.4) & (R > 30.5) & (near((A * 24) % 360, 0) < 100), "polished_tuff")
    for y in range(112, 134):                                                    # the dome over the star room, blue inside, green copper outside
        q = 31.5 * math.sqrt(max(0, 1 - ((y - 112) / 21.5) ** 2)); s.lay(y, R <= q, "air"); s.lay(y, (R <= q) & (R > q - (3.2 if y < 128 else 9)), "oxidized_copper"); s.lay(y, (R <= q - 2) & (R > q - (3.2 if y < 128 else 9)), {"blue_concrete": 90, "sea_lantern": 5, "lapis_block": 5})
    for y in range(133, 140): s.lay(y, R <= (3.5 if y < 135 else 2.4 if y < 138 else 1), "gold_block" if y in (133, 134, 138, 139) else "sea_lantern")
    # inside: one great shaft of books, eight galleries
    for y in range(F0, STAR):
        s.lay(y, (R > 24.6) & (R <= 26.6), "bookshelf"); s.lay(y, (near((A * 16) % 360, 180) < 26) & (R > 23.4) & (R <= 26.6), "dark_oak_log")
    s.lay(F0 - 1, R <= 26.6, {"polished_deepslate": 9, "deepslate_tiles": 3}); s.lay(F0 - 1, (np.abs(R - 20) < .6) | (np.abs(R - 12) < .6), "gold_block")
    leaf = np.minimum.reduce([np.hypot(X - 5 * math.sin(t), Z + 5 * math.cos(t)) for t in (0, math.tau / 3, -math.tau / 3)]); s.lay(F0 - 1, leaf < 4.2, "green_concrete"); s.lay(F0 - 1, (leaf >= 4.2) & (leaf < 5), "gold_block")
    for g in GALLERIES:
        s.lay(g, (R > 20.6) & (R <= 24.6), "spruce_planks"); s.lay(g - 1, (R > 20.6) & (R <= 21.7), "dark_oak_planks"); s.lay(g + 1, (R > 20.6) & (R <= 21.6), "dark_oak_fence"); s.lay(g - 1, (near((A * 16) % 360, 180) < 20) & (R > 22) & (R <= 23.6), "ochre_froglight")
    lo = F0
    for i, g in enumerate(GALLERIES + [STAR]):                                   # half-step stairs from one gallery to the next, always further round
        n = (g - lo) * 2 + (0 if lo > F0 else 2)
        for k in range(n):
            a = TURN + i * 97 + k * 2.75; h = lo + 1 + k * .5 if lo > F0 else lo + k * .5; y = int(h); m = (near(A, a % 360) <= 1.9) & (R > 17.4) & (R <= 20.8)
            for c in range(1, 5): s.lay(y + c, m & (s.a[:, y + c - s.o[1], :] != ID["bookshelf"]), "air")
            s.lay(y, m, "spruce_slab" if h == y else "spruce_planks"); s.lay(y - 1, m & (s.a[:, y - 1 - s.o[1], :] == AIR), "dark_oak_planks")
            s.lay(y + 1, (near(A, a % 360) <= 1.9) & (R > 17.4) & (R <= 18.2), "dark_oak_fence")
        for at, y in ((n * 2.75, g + 1), (0, lo + 1))[:1 if lo == F0 else 2]: s.lay(y, (near(A, (TURN + i * 97 + at) % 360) < 6) & (R > 20.5) & (R <= 21.8) & (s.a[:, y - s.o[1], :] == ID["dark_oak_fence"]), "air")        # the rail opens at the top and at the foot of the stairs
        lo = g
    # the star room of the Mystic
    s.lay(STAR, R <= 26.6, {"deepslate_tiles": 5, "polished_deepslate": 3}); s.lay(STAR, np.abs(R - 15) < .6, "gold_block"); s.lay(STAR, np.abs(R - 9) < .6, "lapis_block")
    for at, wide, what in ((24.5, 12.5, "air"), (38.5, 1.9, "spruce_slab")): s.lay(STAR, (R > 17.4) & (R <= 20.8) & (near(A, (TURN + 8 * 97 + at) % 360) <= wide), what)        # the hole over the last steps, and the last step in it
    for y in range(STAR + 1, 112): s.lay(y, (R > 24.6) & (R <= 26.6), {"blue_concrete": 92, "sea_lantern": 3, "lapis_block": 5}); s.lay(y, (near((A * 8) % 360, 180) < 14) & (R > 23.4) & (R <= 26.6), "gold_block" if y in (STAR + 1, 111) else "polished_diorite")
    for t, r, c in ((0, 15, "gold_block"), (1, 12, "sea_lantern")):               # two rings of the star globe
        for k in range(200):
            a = k * math.tau / 200; p = (r * math.cos(a), r * math.sin(a) * (.9 if t else .35), r * math.sin(a) * (.35 if t else .9)); s.col(round(p[0]), round(p[2]), 114 + round(p[1]), 115 + round(p[1]), c)
    furnish(s)
    # the gate: a pointed arch 13 wide, 18 high, three steps deep
    for y in range(F0, F0 + 22):
        w = 6.6 if y < F0 + 10 else 6.6 * math.sqrt(max(0, 1 - ((y - F0 - 10) / 8.6) ** 2)); w2 = 9.4 if y < F0 + 11 else 9.4 * math.sqrt(max(0, 1 - ((y - F0 - 11) / 10.6) ** 2)); f = (Z > 0) & (R > 23)
        s.lay(y, (np.abs(X) <= w2) & (Z > 26) & (Z <= 34), {"polished_tuff": 4, "tuff_bricks": 3}); s.lay(y, (np.abs(X) <= w2) & (np.abs(X) > w2 - 1.3) & (Z == 35), "chiseled_tuff_bricks")
        s.lay(y, (np.abs(X) <= w) & f & (Z <= 36), "air")
    for dy in range(-7, 8):                                                      # the three-leaf clover over the gate
        q = np.minimum.reduce([np.hypot(X - 3.6 * math.sin(t), dy - 3.6 * math.cos(t)) for t in (0, math.tau / 3, -math.tau / 3)])
        s.lay(36 + dy, (q < 3.9) & (Z >= 30) & (Z <= 32), "gold_block"); s.lay(36 + dy, (q < 2.9) & (Z >= 32) & (Z <= 33), "green_concrete")
    for y in range(24, 28): s.lay(y + 2, (np.abs(X) <= .6) & (Z >= 30) & (Z <= 32), "gold_block")
    for side in (-1, 1):                                                         # two gate turrets with red hats and the walls that lean on the drum
        cx, cz = side * 17, 38; q = np.hypot(X - cx, Z - cz)
        for y in range(-1, 30): s.lay(y, q <= (6.4 if y < 3 else 5.4 if y < 26 else 6.3), FOOT if y < 5 else {"polished_tuff": 4, "tuff_bricks": 5} if y > 25 else WALL)
        for y in range(18, 23): s.lay(y, (q > 4) & (q < 6) & ((np.abs(X - cx) < 1) | (np.abs(Z - cz) < 1)), "air")
        for y in range(16, 25):                                                  # the same windows, small, on the two turrets
            window(s, y, y - 17, 7, np.minimum(np.abs(X - cx), np.where(np.abs(Z - cz) < 3, np.abs(Z - cz), 9)), 1.2, 5.4 - q)
        s.cone(cx, cz, 30, 6, 15, ROOF)
        for y in range(0, 24): s.lay(y, (np.abs(X - side * 13.5) < 1.6) & (Z > 28) & (Z < 36) & (y < 28 - (Z - 28) * .6), WALL)
        for y in range(9, 21): s.lay(y, (np.abs(X - side * 17) <= 2) & (Z == 44), "red_concrete" if y > 9 else "gold_block")       # banners of the kingdom
        s.lay(16, (np.abs(X - side * 17) <= 1) & (Z == 44), "gold_block"); s.lay(15, (X == side * 17) & (Z == 44), "gold_block"); s.lay(17, (X == side * 17) & (Z == 44), "gold_block")
    # steps and the long road
    for k in range(14):
        h = F0 - .5 - k * .5; y = math.floor(h)
        for yy in range(-1, y): s.lay(yy, (np.abs(X) <= 9) & (Z == 36 + k), "stone_bricks")
        if y >= 0: s.lay(y, (np.abs(X) <= 9) & (Z == 36 + k), "polished_tuff_slab" if h == y else "polished_tuff"); [s.lay(yy, (np.abs(X) <= 9) & (Z == 36 + k), "air") for yy in range(y + 1, y + 12)]
        for side in (-1, 1): s.lay(max(0, y + 1), (np.abs(X - side * 9.5) < 1) & (Z == 36 + k), "tuff_bricks")
    road = (np.abs(X) <= 7) & (Z > 49)
    for y in range(-3, 0): s.lay(y, road | ((np.abs(X) <= 9) & (Z > 49)), {"polished_andesite": 4, "andesite": 3, "stone_bricks": 3} if y == -1 else "stone_bricks")
    s.lay(0, (np.abs(np.abs(X) - 8.5) < 1) & (Z > 49), "tuff_brick_slab")
    for z in range(58, 95, 9):
        for side in (-1, 1): s.col(side * 9, z, 0, 4, "tuff_bricks"); s.col(side * 9, z, 4, 5, "ochre_froglight"); s.col(side * 9, z, 5, 6, "polished_tuff_slab")
    # the ring wall with eight turrets and the outer gate
    for y in range(-6, 13): s.lay(y, (R > 50.6) & (R <= 54.2) & ~((np.abs(X) <= 6.5) & (Z > 0) & (y >= 0) & (y < 11)), FOOT if y < 3 else {"stone_bricks": 12, "cracked_stone_bricks": 1, "mossy_stone_bricks": 1})
    s.lay(13, (R > 49.6) & (R <= 55.2), ROOF); s.lay(14, (R > 50.8) & (R <= 54), ROOF); s.lay(15, (R > 52) & (R <= 53), ROOF)
    for a in (22, 67, 113, 247, 293, 338):
        cx, cz = round(52 * math.sin(math.radians(a))), round(-52 * math.cos(math.radians(a))); q = np.hypot(X - cx, Z - cz)
        for y in range(-6, 22): s.lay(y, q <= (4.6 if y > 18 else 4), FOOT if y < 3 else WALL if y < 19 else "tuff_bricks")
        s.cone(cx, cz, 22, 4, 10, ROOF)
    for side in (-1, 1):
        cx, cz = side * 12, 52; q = np.hypot(X - cx, Z - cz)
        for y in range(-6, 24): s.lay(y, q <= (5.2 if y > 20 or y < 2 else 4.4), FOOT if y < 3 else WALL if y < 21 else "tuff_bricks")
        s.cone(cx, cz, 24, 5, 12, ROOF)
    return s


WIZARD, SECRET = (0, F0 + 4, -19), (0, STAR + 1, -27)                             # where the Tower Wizard stands and the hidden chest: TowerPlan.java has the same numbers (TowerPlanTest compares)


def furnish(s):
    """The hall: a wide stairway up to the wizard, reading tables, lights that float in the shaft; and, all the way up, a nook behind one pillar too many."""
    X, Z, R, A = s.X, s.Z, s.R, s.A
    for y in range(F0, F0 + 4): s.lay(y, (R <= 23.3) & (Z <= -16) & (np.abs(X) <= 9), "polished_deepslate" if y < F0 + 3 else {"dark_oak_planks": 1})
    s.lay(F0 + 3, (R <= 23.3) & (Z <= -16) & ((Z == -16) | (np.abs(X) == 9)) & (np.abs(X) <= 9) & (np.abs(X) > 5), "gold_block"); s.lay(F0 + 4, (R <= 23.3) & (Z <= -16) & ((Z == -16) | (np.abs(X) == 9)) & (np.abs(X) <= 9) & (np.abs(X) > 5), "dark_oak_fence")
    for k in range(8):                                                           # eight half steps up, a red runner in the middle
        z = -8 - k; y = F0 + k // 2; full = k % 2; m = (Z == z) & (np.abs(X) <= 5)
        for yy in range(F0, y): s.lay(yy, m, "polished_deepslate")
        s.lay(y, m, "polished_tuff" if full else "polished_tuff_slab"); s.lay(y, (Z == z) & (np.abs(X) <= 2), "crimson_planks" if full else "crimson_slab")
        for side in (-1, 1): s.lay(y, (Z == z) & (X == side * 6), "polished_tuff"); s.lay(y + 1, (Z == z) & (X == side * 6), "candle" if k % 3 == 1 else "air")
    s.lay(F0 + 3, (R <= 23.3) & (Z <= -16) & (np.abs(X) <= 2), "crimson_planks")
    s.col(3, -19, F0 + 4, F0 + 5, "lectern")
    for x, z in ((-7, -18), (7, -18), (-6, -20), (6, -20)): s.col(x, z, F0 + 4, F0 + 5, "bookshelf"); s.col(x, z, F0 + 5, F0 + 6, "candle")
    for x, z in TABLES:
        for dx in range(-1, 2):
            s.col(x + dx, z, F0, F0 + 1, "dark_oak_slab")
            for dz in (-2, 2): s.col(x + dx, z + dz, F0, F0 + 1, "spruce_slab")
        s.col(x, z, F0 + 1, F0 + 2, "candle")
    for i in range(80):                                                          # the floating candles, most of them low, where people are
        t = i / 80; y = round(F0 + 8 + (STAR - F0 - 16) * t ** 2); a = math.radians(i * 137.508); q = 4 + 11.5 * ((i * .618) % 1) ** .5; x, z = round(q * math.sin(a)), round(-q * math.cos(a))
        if s.a[x - s.o[0], y - s.o[1], z - s.o[2]] == AIR: s.col(x, z, y, y + 1, "air_light")
    for y in range(STAR + 1, 112): s.lay(y, (np.abs(X) <= 2) & (Z == -22), "gold_block" if y in (STAR + 1, 111) else "polished_diorite")                  # the ninth pillar; there are eight in the rhythm
    for y in range(STAR + 1, STAR + 4): s.lay(y, (X == 0) & (Z <= -25) & (Z >= -27), "air")
    s.lay(STAR, (X == 0) & (Z <= -25) & (Z >= -27), "polished_deepslate"); s.lay(STAR + 4, (X == 0) & (Z <= -25) & (Z >= -27), "dark_oak_planks"); s.col(SECRET[0], SECRET[2], SECRET[1], SECRET[1] + 1, "secret_chest"); s.col(0, -26, STAR + 3, STAR + 4, "air_light")


TABLES = ((-12, 2), (12, 2), (-10, 11), (10, 11))
SQUADS = [("Golden Dawn", "yellow_concrete"), ("Silver Eagle", "light_gray_concrete"), ("Crimson Lion Kings", "red_concrete"), ("Blue Rose", "blue_concrete"), ("Black Bull", "black_concrete"), ("Aqua Deer", "light_blue_concrete"), ("Green Mantis", "lime_concrete"), ("Purple Orca", "purple_concrete"), ("Coral Peacock", "cyan_concrete")]
SAND = {"smooth_sandstone": 6, "cut_sandstone": 3, "sandstone": 1}
RF, RO, HT = 41, 66, 38                                                          # floor radius, outer radius, height of the outer wall


def arch(A, n, y, y0, h, w): return near((A * n) % 360, 180) < 180 * (w if y < y0 + h * .6 else w * math.sqrt(max(0, 1 - ((y - y0 - h * .6) / (h * .4)) ** 2)))


def coliseum():
    s = Plan(-74, 74, -8, 60, -74, 74); X, Z, R, A = s.X, s.Z, s.R, s.A
    for y in range(-8, 0): s.lay(y, R <= 73.5, "sandstone")
    for k, r in enumerate((73, 72, 71, 70)): s.lay(k // 2, R <= r, "smooth_sandstone_slab" if k % 2 == 0 else "smooth_sandstone")
    for y in range(1, HT + 1): s.lay(y, R <= RO, SAND)
    for y in range(2, HT + 1): s.lay(y, R <= RF, "air")
    s.lay(1, R <= RF, {"sand": 5, "smooth_sandstone": 3, "sandstone": 1}); s.lay(1, np.abs(R - RF + 1) < .7, "chiseled_sandstone")
    rings = [(0, 0)] + [(28 * math.sin(k * math.tau / 7), 28 * math.cos(k * math.tau / 7)) for k in range(7)]                       # the eight duel rings, radius 12
    for cx, cz in rings: s.lay(1, np.abs(np.hypot(X - cx, Z - cz) - 11.4) < .5, "polished_andesite")
    # sixteen rows of seats: every row one block higher, half a block of step in the aisles
    for y in range(7, HT + 1): s.lay(y, (R > RF) & (R <= RF + 2.01), "air")
    for i in range(16):
        r0 = RF + 2 + i; top = 7 + i
        for y in range(top, HT + 1): s.lay(y, (R > r0) & (R <= r0 + 1.01), "air")
        s.lay(top - 1, (R > r0) & (R <= r0 + 1.01), "smooth_sandstone" if i % 2 else "cut_sandstone"); s.lay(top, (R > r0 + .4) & (R <= r0 + 1.01) & (near((A * 12) % 360, 0) < 24), "smooth_sandstone_slab")
        s.lay(top, (R > r0) & (R <= r0 + 1.01) & (i % 3 == 2) & (near((A * 12) % 360, 0) > 26), "spruce_slab")
    for y in range(7, 9): s.lay(y, (R > RF) & (R <= RF + 1.4), "polished_diorite" if y == 8 else "smooth_sandstone")
    for y in range(2, 7): s.lay(y, (R > RF) & (R <= RF + 1.2) & (near((A * 36) % 360, 180) < 40), "chiseled_sandstone")
    # the covered walk behind the seats: two rows of arches, open to the arena
    for y in range(23, HT + 1): s.lay(y, (R > RF + 18) & (R <= RO - 3), "air"); s.lay(y, (R > RF + 18) & (R <= RF + 20) & ~arch(A, 48, y, 23, 7 if y < 31 else 7, .6) if y < 30 else (R > RF + 18) & (R <= RF + 20), SAND if y < 30 else "cut_sandstone")
    for y in range(31, HT - 1): s.lay(y, (R > RF + 18) & (R <= RF + 20) & arch(A, 48, y, 31, 6, .6), "air")
    s.lay(30, (R > RF + 17) & (R <= RO - 3), "smooth_sandstone"); s.lay(HT, (R > RF + 17) & (R <= RO), "smooth_sandstone")
    for y in (28, 36): s.lay(y, (np.abs(R - RF - 21) < .7) & (near((A * 24) % 360, 0) < 20), "ochre_froglight")
    # the outer wall: two high rows of arches, pillars, ledges, like the picture in the anime
    for y in range(2, HT + 1):
        lo = y < 19; base = 3 if lo else 21
        s.lay(y, (R > RO - 3) & (R <= RO) & arch(A, 28, y, base, 14 if lo else 13, .66), "air" if lo else "mud_bricks")
        if not lo: s.lay(y, (R > RO - 1.4) & (R <= RO) & arch(A, 28, y, base, 13, .66), "air")
        if lo: s.lay(y, (R > RO - 4) & (R <= RO - 3) & arch(A, 28, y, base, 14, .66), "mud_bricks")
        s.lay(y, (R > RO - .6) & (R <= RO + 1.3) & (near((A * 28) % 360, 0) < 26), "smooth_sandstone" if y not in (2, 3, 17, 18, 21, 35) else "chiseled_sandstone")
    for y, r in ((18, 1.6), (19, 2.6), (20, 1.4), (HT - 2, 1.4), (HT - 1, 2.6), (HT, 2)): s.lay(y, (R > RO - 1) & (R <= RO + r), "smooth_sandstone" if y != 19 else "cut_sandstone")
    s.lay(HT + 1, (R > RO - .2) & (R <= RO + 1.6), "cut_sandstone")
    for k in range(56): a = math.radians((k + .5) * 360 / 56); s.col(round((RO + .6) * math.sin(a)), round(-(RO + .6) * math.cos(a)), HT + 2, HT + 4, "gold_block" if k % 7 == 0 else "smooth_sandstone")
    # four gates through everything, the south one is the great gate
    for g, w, h in ((180, 5.6, 15), (90, 3.6, 10), (270, 3.6, 10)):
        a = math.radians(g); u, v = X * math.cos(a) + Z * math.sin(a), X * math.sin(a) - Z * math.cos(a)
        for y in range(2, 2 + h + 4):
            q = w if y < 2 + h * .6 else w * math.sqrt(max(0, 1 - ((y - 2 - h * .6) / (h * .4)) ** 2)); far = v > RF - 1; roofed = far & (v < RO + 4)
            s.lay(y, (np.abs(u) <= w + 2.4) & (v > RO - 3) & (v < RO + 3.5) & (y < 2 + h + 3), "smooth_sandstone"); s.lay(y, (np.abs(u) <= q) & roofed & ((s.a[:, y - s.o[1], :] != 0) | (v < RO)), "air")
        s.lay(1, (np.abs(u) <= w) & far & (v < RO + 4), "polished_diorite")
        for d in range(44, 64, 6): s.lay(5, (np.abs(np.abs(u) - w - .5) < .6) & (np.abs(v - d) < .6), "ochre_froglight")
    # the captains' balcony on the north side, 14 blocks over the sand: nine seats, nine banners
    balc = (near(A, 0) <= 52)
    for y in range(2, 40): s.lay(y, balc & (R > RF + 1) & (R <= RF + 15), SAND if y < 15 else "air")
    s.lay(15, balc & (R > RF - .5) & (R <= RF + 15), "polished_diorite"); s.lay(14, balc & (R > RF - .5) & (R <= RF + 2), "chiseled_sandstone"); s.lay(16, balc & (R > RF - .5) & (R <= RF + .6), "gold_block"); s.lay(13, balc & (R > RF + .4) & (R <= RF + 2), "smooth_sandstone")
    for y in range(16, 40): s.lay(y, balc & (R > RF + 14) & (R <= RF + 17), SAND); s.lay(y, (near(A, 0) > 50.5) & balc & (R > RF + 1) & (R <= RF + 15) & (y < 24), "smooth_sandstone")
    s.lay(40, balc & (R > RF + 7) & (R <= RF + 18), "smooth_sandstone"); s.lay(41, balc & (R > RF + 9) & (R <= RF + 18), "mangrove_planks"); s.lay(39, balc & (R > RF + 7) & (R <= RF + 8.4), "gold_block"); s.lay(39, balc & (np.abs(R - RF - 11) < .7) & (near((A * 32) % 360, 0) < 60), "ochre_froglight"); s.lay(15, balc & (np.abs(R - RF - 4) < .7) & (near((A * 32) % 360, 0) < 40), "ochre_froglight")
    for i, (nm, c) in enumerate(SQUADS):
        t = (i - 4) * 11.2
        for y in range(24, 38): s.lay(y, (near(A, t % 360) < 3.1) & (np.abs(R - RF - 13.7) < .75), "gold_block" if y in (37, 24) else c)
        for y in (30, 31, 32): s.lay(y, (near(A, t % 360) < (1.6 if y == 31 else .7)) & (np.abs(R - RF - 13.7) < .75), "white_concrete" if c != "light_gray_concrete" else "blue_concrete")
        a = math.radians(t); cx, cz = (RF + 8) * math.sin(a), -(RF + 8) * math.cos(a)
        for y, r in ((16, 2.3), (17, 1.7)): s.lay(y, np.hypot(X - cx, Z - cz) <= r, "polished_diorite" if y == 16 else c)
        bx, bz = (RF + 10) * math.sin(a), -(RF + 10) * math.cos(a)
        for y in range(17, 22): s.lay(y, np.hypot(X - bx, Z - bz) <= 1.2, c if y < 21 else "gold_block")
        if i < 8: a2 = math.radians(t + 5.6); s.col(round((RF + 7.6) * math.sin(a2)), -round((RF + 7.6) * math.cos(a2)), 16, 40, "polished_diorite")
    # the statue with the light over the captains
    cz = -61; q = np.hypot(X, Z - cz)
    for y in range(HT, 46): s.lay(y, (np.abs(X) <= 5 - (y - HT) * .3) & (np.abs(Z - cz) <= 5 - (y - HT) * .3), "smooth_sandstone")
    for y in range(46, 58): s.lay(y, (np.abs(X) <= (2.6 if y < 50 else 1.6 if y < 53 else 2.3 if y < 55 else 1)) & (np.abs(Z - cz) <= 1.3), "calcite")
    s.col(3, cz, 52, 57, "calcite"); s.col(4, cz, 48, 59, "gold_block"); s.col(4, cz, 59, 60, "sea_lantern"); s.col(4, cz, 60, 61, "sea_lantern")
    return s


# ------------------------------------------------------------------------------------------------ the world round it, only for the pictures
def world(s, margin, seed, people, fly=0, road=None, clear=60, view=()):
    x0, y0, z0 = s.o; nx, ny, nz = s.a.shape; W = Plan(x0 - margin, x0 + nx - 1 + margin, y0, y0 + ny - 1, z0 - margin, z0 + nz - 1 + margin); r = np.random.default_rng(seed); X, Z = W.X, W.Z
    hill = sum(np.sin(X * f + p) * np.cos(Z * g + q) for f, g, p, q in ((.031, .027, 1, 2), (.012, .021, 4, 1), (.06, .05, 0, 3))); far = np.clip((W.R - clear - 16) / 60, 0, 1)
    if road is not None: far = far * np.clip((np.abs(X) - 12) / 26, 0, 1)
    H = np.round(-1 + far * (6 + 5 * hill)).astype(int).clip(-6, 24)
    for y in range(-8, 25): W.lay(y, H == y, "grass_block"); W.lay(y, H > y, "dirt")
    if road is not None: W.lay(-1, (np.abs(X + 3 * np.sin(Z * .05)) < 6) & (Z > road), {"dirt_path": 4, "coarse_dirt": 1})
    for _ in range(int(nx * nz / 60)):
        x, z = r.integers(x0 - margin + 5, x0 + nx + margin - 5), r.integers(z0 - margin + 5, z0 + nz + margin - 5)
        if math.hypot(x, z) < clear + 5 or any(math.hypot(x - a, z - c) < q for a, c, q in view) or (road is not None and abs(x) < 15 and z > 0): continue
        g = H[x - W.o[0], z - W.o[2]]; h = int(r.integers(6, 12)); W.col(x, z, g + 1, g + h, "oak_log"); lf = "dark_oak_leaves" if r.random() < .6 else "oak_leaves"
        for y in range(g + h - 4, g + h + 3): q = np.hypot(X - x, Z - z); W.lay(y, (q < 4.4 - abs(y - g - h + 1.5) * .7 + r.random()) & (W.a[:, y - y0, :] == 0) & (r.random(X.shape) < .93), lf)
    v = W.a; c = v[margin:margin + nx, :, margin:margin + nz]; c[s.a > 0] = s.a[s.a > 0]; v[v == AIR] = 0
    for x, y, z in people: k = ("red", "blue", "green", "purple", "gray", "white", "black", "yellow")[int(r.integers(8))]; W.col(x, z, y, y + 1, "man_%s_wool" % k); W.col(x, z, y + 1, y + 2, "head")
    for _ in range(fly):
        a, q, y = r.uniform(0, math.tau), r.uniform(2, 16), int(r.integers(14, 90)); x, z = int(q * math.sin(a)), int(q * math.cos(a))
        if v[x - W.o[0], y - y0, z - W.o[2]] == 0: W.col(x, z, y, y + 1, "fly_%s_wool" % ("red", "blue", "green", "purple", "yellow")[int(r.integers(5))])
    return W


BOX = np.array([[0, 0, 0, 0, 0, 0]] + [v[3] or (0, 0, 0, 1, 1, 1) for v in T.values()], np.float32); FULL = np.array([True] + [v[3] is None for v in T.values()])


def trace(vol, o, d, tmax):
    """First block each ray hits: distance, block id, axis of the face (Amanatides and Woo, all rays at once)."""
    n = len(o); T_, V, F = np.full(n, np.inf, np.float32), np.zeros(n, np.uint8), np.zeros(n, np.int8); d = np.where(np.abs(d) < 1e-6, 1e-6, d).astype(np.float32); sh = np.array(vol.shape)
    lo, hi = (0 - o) / d, (sh - o) / d; near_, far_ = np.minimum(lo, hi).max(1), np.maximum(lo, hi).min(1); t0 = np.maximum(near_ + 1e-3, 0); i = np.nonzero((far_ > t0) & (t0 < tmax))[0]
    o, d, t = o[i], d[i], t0[i].astype(np.float32); ax = np.argmin(np.where(np.minimum(lo, hi)[i] == near_[i][:, None], 0, 1), 1).astype(np.int8); p = np.clip(np.floor(o + d * t[:, None]).astype(np.int32), 0, sh - 1); st = np.sign(d).astype(np.int32); td = np.abs(1 / d); tn = (p + (d > 0) - o) / d
    while len(i):
        v = vol[p[:, 0], p[:, 1], p[:, 2]]; hit = v > 0; part = hit & ~FULL[v]
        if part.any():                                                           # slabs, posts, people: test the small box inside the block
            j = np.nonzero(part)[0]; bx = BOX[v[j]]; a, c = (p[j] + bx[:, :3] - o[j]) / d[j], (p[j] + bx[:, 3:] - o[j]) / d[j]; m1, m2 = np.minimum(a, c), np.maximum(a, c); e = m1.max(1); ok = (e <= m2.min(1)) & (m2.min(1) > 0); hit[j] = ok; t[j] = np.where(ok, np.maximum(e, 0), t[j]); ax[j] = np.where(ok, m1.argmax(1), ax[j])
        h = np.nonzero(hit)[0]; T_[i[h]] = t[h]; V[i[h]] = v[h]; F[i[h]] = ax[h]
        ax = tn.argmin(1).astype(np.int8); k = np.arange(len(i)); t = tn[k, ax]; p[k, ax] += st[k, ax]; tn[k, ax] += td[k, ax]
        keep = ~hit & (t < tmax) & ((p >= 0) & (p < sh)).all(1); i, o, d, t, ax, p, st, td, tn = i[keep], o[keep], d[keep], t[keep], ax[keep], p[keep], st[keep], td[keep], tn[keep]
    return T_, V, F


G = {}
def init(folder):                                                                # memory-mapped, so all workers share one copy
    import glob, os
    for f in glob.glob(folder + "/*.npy"): G[os.path.basename(f)[:-4]] = np.load(f, mmap_mode="r")


def shade(job):
    o, d = job; vol, tex, mean, sky, glow, occ, sun, cut = (G[k] for k in "vol tex mean sky glow occ sun cut".split()); n = len(o)
    up = d[:, 1]; horizon = G["horizon"]; bg = horizon + (G["zenith"] - horizon) * np.clip(up * 2.0, 0, 1)[:, None] ** .7
    cp = o + d * ((190 - o[:, 1]) / np.where(up > .02, up, 1))[:, None]; cx, cz = np.floor(cp[:, 0] / 12), np.floor(cp[:, 2] / 12); cl = (np.sin(cx * .31 + 2) + np.sin(cz * .27 + 1) + np.sin(cx * .17 - cz * .23) + .5 * np.sin(cx * 1.3 + cz * .7)) > 1.35
    bg = np.where((cl & (up > .02))[:, None], bg * .35 + np.array([.65, .64, .62]) * np.clip(up * 3 - .12, 0, 1)[:, None] + bg * .65 * (1 - np.clip(up * 3 - .12, 0, 1))[:, None], bg)
    t, v, f = trace(vol, o, d, 900); h = np.nonzero(v)[0]; out = bg.astype(np.float32)
    if len(h):
        q = o[h] + d[h] * t[h][:, None]; ax = f[h].astype(int); k = np.arange(len(h)); nrm = np.zeros((len(h), 3), np.float32); nrm[k, ax] = -np.sign(d[h][k, ax]); fr = q - np.floor(q - nrm * .001); u = np.where(ax == 0, fr[:, 2], fr[:, 0]); w = np.where(ax == 1, fr[:, 2], 1 - fr[:, 1])
        c = tex[v[h], (ax != 1).astype(int), np.clip(w * 16, 0, 15).astype(int), np.clip(u * 16, 0, 15).astype(int)]; blur = np.clip(t[h] * G["pix"] * 16 / 2.2 - .25, 0, .85)[:, None]; c = c * (1 - blur) + mean[v[h], (ax != 1).astype(int)] * blur
        s = np.clip(np.floor(q + nrm * .8).astype(int), 0, np.array(vol.shape) - 1); S, L, O = (g[s[:, 0], s[:, 1], s[:, 2]].astype(np.float32) for g in (sky, glow, occ))
        lam = np.clip(nrm @ sun, 0, 1); lit = lam > 0; sh = np.zeros(len(h), np.float32); j = np.nonzero(lit & (S > .06))[0]
        if len(j): sh[j] = np.isinf(trace(vol, (q + nrm * .02)[j], np.broadcast_to(sun, (len(j), 3)).copy(), 260)[0])
        amb = (.30 + .10 * nrm[:, 1]) * (S * .9 + .1 + G["fill"]) * (1.12 - .95 * O); e = np.array([0] + [x[4] for x in T.values()], np.float32)[v[h]]
        col = c * ((G["suncol"] * (lam * sh * np.clip(S * 3, 0, 1))[:, None]) + G["skycol"] * amb[:, None] + np.array([1.25, .86, .48]) * np.clip(L, 0, 1.2)[:, None]) + c * e[:, None] * .9
        fog = (1 - np.exp(-np.maximum(t[h] - G["fog0"], 0) / G["fog"]))[:, None]; out[h] = col * (1 - fog) + horizon * fog
    return np.clip(out, 0, 1.6)


def render(W, jar, out, eye, look, fov=55, size=(1280, 720), sun=(.55, .62, .56), cut=None, warm=False, fill=0., ss=2, fog0=120, fog=420):
    from PIL import Image
    from scipy.ndimage import gaussian_filter, uniform_filter
    import os, shutil, tempfile
    z = zipfile.ZipFile(jar); tex = np.zeros((len(T) + 1, 2, 16, 16, 3), np.float32)
    for n, (i, top, side, *_r, tint) in T.items():
        for k, nm in enumerate((top, side)):
            im = Image.new("RGBA", (16, 16)); [im.alpha_composite(Image.open(io.BytesIO(z.read("assets/minecraft/textures/block/%s.png" % q))).convert("RGBA").crop((0, 0, 16, 16))) for q in nm.split("+")]; im = np.asarray(im, np.float32) / 255; a = im[..., 3:]; m = im[..., :3] * a + (im[..., :3] * a).sum((0, 1)) / max(a.sum(), 1) * .7 * (1 - a)
            tex[i, k] = m ** 2.0 * (np.array(tint) * 1.5 if tint and not (n == "grass_block" and k) else 1)
    v = W.a.copy(); solid = (v > 0) & FULL[v]; open_ = np.cumprod(~solid[:, ::-1, :], 1)[:, ::-1, :].astype(np.float32); sky = gaussian_filter(open_, 3.0); em = np.array([0] + [x[4] for x in T.values()], np.float32)[v]; glow = (gaussian_filter(em, 1.6) * 10 + gaussian_filter(em, 5) * 55).astype(np.float32); occ = uniform_filter(solid.astype(np.float32), 3)
    if cut: v[cut(W)] = 0
    o = np.array(eye, np.float32) - W.o; f = np.array(look, float) - eye; f /= np.linalg.norm(f); r = np.cross(f, (0, 1, 0)); r /= np.linalg.norm(r); u = np.cross(r, f); w, h = size[0] * ss, size[1] * ss; k = math.tan(math.radians(fov / 2)) / (h / 2)
    ys, xs = np.mgrid[0:h, 0:w]; d = (f + ((xs + .5 - w / 2) * k)[..., None] * r + ((h / 2 - ys - .5) * k)[..., None] * u).reshape(-1, 3); d /= np.linalg.norm(d, axis=1)[:, None]; sun = np.array(sun) / np.linalg.norm(sun)
    sc = dict(horizon=np.array([.93, .80, .62]) if warm else np.array([.74, .84, .95]), zenith=np.array([.36, .50, .74]) if warm else np.array([.24, .47, .84]), suncol=np.array([1.35, 1.12, .82]) if warm else np.array([1.28, 1.2, 1.02]), skycol=np.array([.86, .90, 1.08]) * 1.05)
    tmp = tempfile.mkdtemp(prefix="nusmp_vox"); data = dict(vol=v, tex=tex.astype(np.float32), mean=tex.mean((2, 3)), sky=sky, glow=glow, occ=occ, sun=sun.astype(np.float32), cut=np.array(cut is not None), pix=np.array(k), fill=np.array(fill), fog0=np.array(fog0), fog=np.array(fog), **sc)
    for name, arr in data.items(): np.save(os.path.join(tmp, name + ".npy"), arr.astype(np.float16) if name in ("sky", "glow", "occ") else arr)
    jobs = [(np.broadcast_to(o, (len(p), 3)).copy(), p.astype(np.float32)) for p in np.array_split(d, 160)]
    with Pool(6, init, (tmp,)) as pool: img = np.concatenate(pool.map(shade, jobs, 1)).reshape(h, w, 3)
    shutil.rmtree(tmp, ignore_errors=True); img = img.reshape(size[1], ss, size[0], ss, 3).mean((1, 3)); img = img * (1 + img / 2.2) / (1 + img); Image.fromarray((np.clip(img, 0, 1) ** (1 / 2.0) * 255).astype(np.uint8)).save(out, optimize=True); print(out)


def pieces(s, n=48):
    for x in range(0, s.a.shape[0], n):
        for y in range(0, s.a.shape[1], n):
            for z in range(0, s.a.shape[2], n):
                c = s.a[x:x + n, y:y + n, z:z + n]
                if c.any(): yield (x // n, y // n, z // n), (x, y, z), c


def game(s, out):
    """The tower for the mod: sizes, the names, then for every column (x, z) runs of (count, name number); 0 = leave the world alone. Fences get their arms here, the game does not look at the neighbours."""
    import gzip, struct
    a = s.a.astype(np.uint16); names = [""] + [v[5] for v in T.values()][:LAST] + ["minecraft:air"]; a[a == AIR] = LAST + 1; joins = np.isin(s.a, [ID["dark_oak_fence"]]) | ((s.a > 0) & (s.a != AIR) & np.append(FULL, np.zeros(256 - len(FULL), bool))[s.a]); f = np.argwhere(s.a == ID["dark_oak_fence"])
    for x, y, z in f:
        arms = [n for n, dx, dz in (("east", 1, 0), ("north", 0, -1), ("south", 0, 1), ("west", -1, 0)) if joins[x + dx, y, z + dz]]
        name = "minecraft:dark_oak_fence" + ("[" + ",".join(n + "=true" for n in arms) + "]" if arms else "")
        if name not in names: names.append(name)
        a[x, y, z] = names.index(name)
    used = sorted(set(np.unique(a)) | {0}); num = {int(u): i for i, u in enumerate(used)}; assert len(used) < 256
    b_ = io.BytesIO(); b_.write(struct.pack(">6h", *s.o, *a.shape)); b_.write(struct.pack(">B", len(used)))
    for u in used: n = names[u].encode(); b_.write(struct.pack(">H", len(n)) + n)
    for x in range(a.shape[0]):
        for z in range(a.shape[2]):
            col = a[x, :, z]; cut = np.concatenate(([0], np.nonzero(np.diff(col))[0] + 1, [len(col)]))
            for i, j in zip(cut[:-1], cut[1:]): b_.write(struct.pack(">BB", j - i, num[int(col[i])]))
    with open(out, "wb") as h:
        with gzip.GzipFile("", "wb", 9, h, 0) as g: g.write(b_.getvalue())
    print(out, len(b_.getvalue()), "bytes, packed", h.name and __import__("os").path.getsize(out), "names", len(used))


def stats():
    for nm, s in (("tower", tower()), ("coliseum", coliseum())):
        real = (s.a > 0) & (s.a != AIR); xs, ys, zs = np.nonzero(real); ch = {(int(x + s.o[0]) >> 4, int(z + s.o[2]) >> 4) for x, z in zip(xs, zs)}
        print(nm, "%d x %d on the ground, top at y %d, %d blocks, %d chunks, %d pieces" % (np.ptp(xs) + 1, np.ptp(zs) + 1, ys.max() + s.o[1], real.sum(), len(ch), len(list(pieces(s)))), "farthest from the middle:", int(max(abs(xs + s.o[0]).max(), abs(zs + s.o[2]).max())))
        assert real[(s.a >= LAST + 1) & (s.a != AIR)].sum() == 0


if __name__ == "__main__":
    cmd = sys.argv[1]
    if cmd == "stats": stats()
    elif cmd == "game": game(coliseum() if sys.argv[3:] == ["coliseum"] else tower(), sys.argv[2])
    elif cmd == "nbt":
        from template import Template
        back = {v[0]: v[5] for v in T.values()}
        for nm, s in (("tower", tower()), ("coliseum", coliseum())):
            for (i, j, k), _o, c in pieces(s):
                t = Template("wizard_tower/%s_%d_%d_%d" % (nm, i, j, k), *c.shape)
                for x, y, z in zip(*np.nonzero(c)): t.set(int(x), int(y), int(z), "minecraft:air" if c[x, y, z] == AIR else back[int(c[x, y, z])])
                t.save(sys.argv[2])
    else:
        import draw_buildings; draw_buildings.main(sys.argv[2], sys.argv[3], sys.argv[4:])
