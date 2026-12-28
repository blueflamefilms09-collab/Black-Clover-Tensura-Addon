"""Draft of the theme dressing (dungeon idea 4): what makes a sector's theme known at first sight, laid over the rooms that exist. No new room files.
    python3 -B tools/labyrinth/theme_dress.py <out folder> [theme ...]      before / after pictures of one hall per theme
Rules (they port to a StructureProcessor.finalizeProcessing): works inside ONE room's block list, only on cells the room's own air reaches, never on a container, a
mechanism or a marker, nothing in the way within 5 of a door, nothing hangs below row 16 (the 7-high lanes stay free), the light never goes down."""
import inspect, json, os, re, sys, zlib
from multiprocessing import Pool
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import mega_lib as L, mega_theme_preview as P, mega_vault_view as V
from template import load, Cell

FLOOR, LANE = 8, 16
COLOURS = "white|orange|magenta|light_blue|yellow|lime|pink|gray|light_gray|cyan|purple|blue|brown|green|red|black"


def data(theme):
    """The "dress" object of a theme file: the one source, read by the game (theme.ThemeDef.Dress) and by this preview."""
    return json.load(open(os.path.join(L.RES, "data/anime_multiverse/mega/themes", theme + ".json")))["dress"]


AIR = ("minecraft:air", "minecraft:cave_air", "minecraft:light")
SIDES = ((1, 0, 0), (-1, 0, 0), (0, 0, 1), (0, 0, -1))


def h(x, y, z, s):
    v = (x * 73856093 ^ y * 19349663 ^ z * 83492791 ^ s * 2654435761) & 0xFFFFFFFF
    v = (v ^ v >> 15) * 0x2C1B3C6D & 0xFFFFFFFF
    v = (v ^ v >> 12) * 0x297A2D39 & 0xFFFFFFFF
    return ((v ^ v >> 15) & 0xFFFF) / 65535


def noise(x, y, z, s, c=4):
    """Smooth 0..1 noise in cells of c blocks: growth comes in patches, not as single spots."""
    a = [(q // c, (q % c) / c) for q in (x, y, z)]
    a = [(i, f * f * (3 - 2 * f)) for i, f in a]
    r = 0
    for d in range(8):
        w = 1
        for k in range(3):
            w *= a[k][1] if d >> k & 1 else 1 - a[k][1]
        r += w * h(*(a[k][0] + (d >> k & 1) for k in range(3)), s)
    return r


def inside(t):
    """The cells the room's own air reaches, from just inside every door."""
    sx, sy, sz = t.size
    free = lambda p: 0 <= p[0] < sx and 0 <= p[1] < sy and 0 <= p[2] < sz and ((c := t.get(*p)) is None or c.block in AIR)
    doors = [p for p, c in t.cells.items() if c.block == "minecraft:jigsaw"]
    q = [(x + a, y, z + b) for x, y, z in doors for a in range(-2, 3) for b in range(-2, 3) if 2 <= x + a < sx - 2 and 2 <= z + b < sz - 2]
    seen = set(p for p in q if free(p)); q = list(seen)
    while q:
        x, y, z = q.pop()
        for a, b, c in SIDES + ((0, 1, 0), (0, -1, 0)):
            p = (x + a, y + b, z + c)
            if p not in seen and 1 <= p[0] < sx - 1 and 1 <= p[2] < sz - 1 and FLOOR < p[1] < sy - 1 and free(p): seen.add(p); q.append(p)
    return seen, doors


def dress(t, d, walls, seed=7):
    """walls: the full blocks the theme builds with; only those are ever replaced."""
    air, doors = inside(t)
    near = lambda x, z: any(abs(x - a) <= 5 and abs(z - c) <= 5 for a, _, c in doors)
    put = lambda p, b: t.cells.__setitem__(p, Cell(b, {}, None))
    for p, c in t.cells.items():
        for kind, to in (("carpet", d["cloth"]), ("candle", d["cloth"]), ("wall_banner", d["cloth"]), ("banner", d["cloth"]), ("stained_glass", d["glass"]), ("stained_glass_pane", d["glass"])):
            if re.fullmatch("minecraft:(%s)_%s" % (COLOURS, kind), c.block): c.block = "minecraft:%s_%s" % (to, kind); break
        if c.block in ("minecraft:shroomlight", "minecraft:sea_lantern"): c.block = d["lamp"]
    solid = {p for p, c in t.cells.items() if c.block in walls}
    vein, share = d["vein"]
    for p in solid:
        if p[1] > FLOOR and any((p[0] + a, p[1], p[2] + c) in air for a, _, c in SIDES) and noise(*p, seed) > 1 - share ** .62 * .62 - .02: put(p, vein)
    ground, share = d["ground"]
    for p in solid:
        if p[1] == FLOOR and (p[0], FLOOR + 1, p[2]) in air and noise(*p, seed + 1, 3) > 1 - share ** .62 * .62: put(p, ground)
    low, top, share = d["heap"]
    for x, y, z in sorted(air):
        if y != FLOOR + 1 or near(x, z) or (x, FLOOR, z) not in solid: continue
        at = [(a, c) for a, _, c in SIDES if (x + a, y, z + c) in solid and (x + a, y + 2, z + c) in solid]; walls = len(at)
        if any((x - a * k, y + j, z - c * k) not in air for a, c in at for k in (1, 2, 3) for j in (0, 1)): continue
        n = noise(x, 0, z, seed + 2, 3)
        if walls and n > 1 - share ** .62 * .7:
            tall = 1 + (n > .72) + (walls > 1) * 2
            for k in range(tall):
                if (x, y + k, z) in air: put((x, y + k, z), top if k == tall - 1 else low)
    rope, tip, longest, share = d["hang"]
    for x, y, z in sorted(air):
        if y < LANE + 3 or (x, y + 1, z) not in solid or h(x, y, z, seed + 3) > share: continue
        n = min(y - LANE, 2 + int(h(z, y, x, seed + 4) * (longest - 1)))
        for k in range(n):
            if (x, y - k, z) in air: put((x, y - k, z), tip if k == n - 1 else rope)
    crest(t, d["crest"], air, solid)


def crest(t, c, air, solid):
    """The theme's sign, one block proud of the wall, over head height, on the fullest stretch of each of the four sides."""
    rows, body, glow = c["rows"], c["body"], c["glow"]
    sx, sy, sz = t.size
    for a, _, b in SIDES:
        best = None
        for depth in range(1, 7):
            for top in range(LANE + len(rows) - 1, 29):
                for left in range(2, (sz if a else sx) - 1 - len(rows[0])):
                    cells = []
                    for r, row in enumerate(rows):
                        for k, ch in enumerate(row):
                            if ch != ".":
                                u = left + k
                                p = ((depth if a > 0 else sx - 1 - depth), top - r, u) if a else (u, top - r, (depth if b > 0 else sz - 1 - depth))
                                cells.append((p, ch))
                    ok = sum(p in air and (p[0] - a, p[1], p[2] - b) not in air for p, _ in cells) / len(cells)
                    score = ok - abs(left + 6.5 - (sz if a else sx) / 2) * .004 - abs(top - 23) * .003
                    if ok >= .8 and (best is None or score > best[0]): best = (score, cells)
        if best:
            for p, ch in best[1]:
                if p in air: t.cells[p] = Cell(glow if ch == "o" else body, {}, None)


EXTRA = [(r"redstone_torch", (255, 70, 50), True), (r"verdant_froglight", (190, 240, 170), True), (r"ochre_froglight", (250, 236, 170), True),
         (r"crying_obsidian", (120, 40, 210), True), (r"sea_lantern", (190, 235, 235), True), (r"magma_block", (200, 82, 22), True), (r"light_blue_stained_glass", (110, 180, 230), True), (r"lime_stained_glass", (130, 210, 60), True),
         (r"orange_stained_glass", (230, 130, 40), True), (r"red_wool|red_concrete|red_carpet|red_wall_banner", (150, 24, 26), False), (r"white_.*", (232, 234, 236), False), (r"light_gray_.*", (125, 125, 115), False), (r"polished_andesite.*|andesite.*", (136, 136, 137), False), (r".*red_nether_brick.*", (70, 8, 10), False), (r"black_.*", (24, 22, 28), False),
         (r"purple_.*", (112, 40, 160), False), (r"light_blue_.*", (74, 158, 206), False), (r"yellow_.*", (236, 190, 50), False), (r"orange_.*", (226, 108, 20), False), (r"blue_ice", (116, 168, 252), False),
         (r"packed_ice", (150, 190, 250), False), (r"snow_block", (246, 250, 252), False), (r"bookshelf", (130, 88, 48), False), (r"pearlescent_froglight", (245, 225, 240), True), (r"nether_wart_block", (115, 4, 4), False), (r"warped_wart_block", (22, 120, 122), False),
         (r"obsidian", (16, 11, 26), False), (r"oak_leaves", (60, 110, 34), False), (r"flowering_azalea_leaves", (112, 120, 66), False), (r"cherry_leaves", (229, 173, 194), False), (r"cherry_log", (56, 34, 44), False), (r"oak_log", (110, 86, 52), False),
         (r"waxed_(cut_)?copper(_block)?", (192, 108, 80), False), (r"bone_block", (229, 226, 207), False), (r"soul_soil", (76, 58, 47), False), (r"mycelium", (112, 99, 101), False), (r"brown_mushroom_block", (149, 111, 81), False),
         (r"red_mushroom_block", (200, 47, 45), False), (r"mushroom_stem", (203, 196, 185), False), (r"dried_kelp_block", (52, 60, 40), False), (r"white_terracotta", (210, 178, 161), False), (r"red_terracotta", (143, 61, 47), False),
         (r"green_terracotta", (76, 83, 42), False), (r"cyan_terracotta", (87, 91, 91), False), (r"stripped_dark_oak_wood", (73, 57, 36), False), (r"magenta_.*", (170, 48, 160), False), (r"cyan_.*", (21, 119, 136), False),
         (r"lime_.*", (94, 169, 24), False), (r"pink_.*", (214, 101, 143), False), (r"brown_.*", (96, 60, 32), False), (r"gray_.*", (55, 58, 62), False), (r"green_.*", (73, 91, 36), False), (r"blue_concrete|blue_carpet|blue_wall_banner|blue_candle", (45, 47, 143), False),
         (r"packed_mud", (142, 107, 80), False), (r"end_stone", (219, 222, 158), False), (r"stripped_bamboo_block|bamboo_.*", (194, 173, 80), False), (r"cherry_.*", (226, 178, 172), False), (r"bricks", (150, 88, 74), False), (r"red_nether_bricks", (84, 10, 14), False)]
LAMP = re.compile(r"redstone_block|redstone_torch|.*froglight|crying_obsidian|sea_lantern|magma_block|shroomlight")


def declutter(t):
    """What the game's declutter leaves of chains, lamps and grates (its shares, not its exact picks)."""
    for p, c in list(t.cells.items()):
        n = c.block[10:]
        if n == "chain" and h(p[0], 0, p[2], 91) > .5 or n in ("lantern", "soul_lantern", "torch", "wall_torch") and h(*p, 92) > .4 or n.endswith("trapdoor") and h(*p, 93) > .25: del t.cells[p]


def picture(a):
    theme, after, room, cam, size = a
    ex, st = P.vanilla_ids().__contains__, json.load(open(P.STATES))
    V._COMPILED[0:0] = [(re.compile(p), c, e) for p, c, e in EXTRA + P.EXTRA_COLOURS]
    t = load(os.path.join(L.RES, "data/anime_multiverse/structure", room + ".nbt"), room)
    d = data(theme); ids = set(json.load(open(os.path.join(L.RES, "data/anime_multiverse/mega/themes", theme + ".json")))["families"].values())
    if after:
        old = P.theme
        P.theme = lambda i: (lambda j: (j["families"].update(d["families"]), j)[1])(old(i))
        ids = set(P.theme(theme)["families"].values())
    P.retheme(t, theme, ex, st); declutter(t)
    fog = (14, 14, 20)
    if after: dress(t, d, ids, zlib.crc32(theme.encode()) & 255); fog = tuple(int(d["mist"][i:i + 2], 16) for i in (1, 3, 5))
    src = inspect.getsource(V.render).replace("np.array([14.0, 14.0, 20.0])", "np.array(%r, float)" % (fog,)); ns = dict(vars(V)); exec(src, ns)
    im = ns["render"](V.Scene(t), *cam, *size, fog=.022 if after else .012, exposure=1.15)
    return theme, after, im


def main(out, themes, room="mega_r/junction/plaza_3x3_a_v1", cam=((13.5, 13.5, 23.5), 180, -14, 92), size=(500, 300), cols=3, both=False):
    from PIL import Image, ImageDraw
    shots = (False, True) if both else (True,)
    with Pool(4, maxtasksperchild=1) as pool: r = pool.map(picture, [(t, k, room, cam, size) for t in themes for k in shots], 1)
    w, hh = size
    s = Image.new("RGB", (cols * (w + 6), -(-len(r) // cols) * (hh + 20)), (18, 18, 24)); d = ImageDraw.Draw(s)
    for i, (t, k, im) in enumerate(r):
        s.paste(im, (i % cols * (w + 6), i // cols * (hh + 20) + 17)); d.text((i % cols * (w + 6) + 6, i // cols * (hh + 20) + 3), t.replace("_", " ").upper() + ("" if not both else "  NEW" if k else "  TODAY"), fill=(240, 220, 150))
    s.save(os.path.join(out, "themes.png"))


if __name__ == "__main__": main(sys.argv[1], sys.argv[2:] or P.theme_ids())
