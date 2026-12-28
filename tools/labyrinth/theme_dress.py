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
CREST = {                                                                       # '#' body, 'o' glowing
    "bat": ["#...........#", "##..#...#..##", "###.#####.###", "####o###o####", "#############", "#.#########.#", "...#.###.#...", "......#......"],
    "spider": ["#...#...#...#", ".#..#...#..#.", "..#.#####.#..", "...#o###o#...", "####.###.####", "...#######...", "..#.#####.#..", ".#..#####..#.", "#....###....#"],
    "eye": ["....#####....", "..##.....##..", ".#...ooo...#.", "#...oo#oo...#", ".#...ooo...#.", "..##.....##..", "....#####...."],
    "flake": ["......#......", "...#..#..#...", "....#.#.#....", ".#...###...#.", "..#.#.o.#.#..", "######o######", "..#.#.o.#.#..", ".#...###...#.", "....#.#.#....", "...#..#..#...", "......#......"],
    "wing": ["##.........##", "####..o..####", "#####ooo#####", ".####ooo####.", "..###.o.###..", "....#...#....", "......#......"],
    "fire": ["......#......", ".....##......", ".....###..#..", "..#.####.##..", "..##########.", ".####oo#####.", ".###oooo####.", ".###oooo###..", "..###oo###..."],
}
# swap: block-name pattern -> block; vein: growth in the wall faces; ground: patches of the floor; heap: piles at the foot of a wall; hang: what comes off the roof
DRESS = {
    "vampire_castle": dict(swap={r"red_carpet|.*_carpet": "red_carpet", r"soul_lantern": "lantern", r"shroomlight|sea_lantern": "redstone_block", r".*candle": "red_candle",
                                 r".*banner": "red_wall_banner", r".*stained_glass": "red_stained_glass"}, rock=dict(brick="polished_blackstone_bricks", polished="polished_blackstone", tile="blackstone", wood="mangrove_planks"),
                           vein=("red_nether_bricks", .20), ground=("red_concrete", .10), heap=("bone_block", "black_wool", .20), hang=("chain", "red_wool", 6, .05), crest=("bat", "red_concrete", "redstone_block"), fog=(70, 6, 14)),
    "spider_warrens": dict(swap={r".*carpet": "white_carpet", r"soul_lantern": "lantern", r"shroomlight|sea_lantern": "verdant_froglight", r".*candle": "lime_candle", r".*banner": "white_wall_banner",
                                 r".*stained_glass": "lime_stained_glass"}, rock=dict(brick="tuff", polished="smooth_basalt", tile="cobbled_deepslate", wood="dark_oak_planks"),
                           vein=("white_wool", .34), ground=("white_wool", .16), heap=("white_wool", "cobweb", .42), hang=("white_wool", "cobweb", 9, .11), crest=("spider", "black_concrete", "verdant_froglight"), fog=(58, 74, 48)),
    "cursed_archive": dict(swap={r".*carpet": "purple_carpet", r"lantern": "soul_lantern", r"shroomlight|sea_lantern": "crying_obsidian", r".*candle": "purple_candle", r".*banner": "purple_wall_banner",
                                 r".*stained_glass": "purple_stained_glass"}, rock=dict(brick="bricks", polished="dark_oak_planks", tile="polished_blackstone_bricks", wood="dark_oak_planks"),
                           vein=("bookshelf", .42), ground=("purple_wool", .07), heap=("bookshelf", "bookshelf", .30), hang=("chain", "soul_lantern", 7, .035), crest=("eye", "purple_concrete", "sea_lantern"), fog=(44, 16, 66)),
    "frost": dict(swap={r".*carpet": "light_blue_carpet", r"lantern": "soul_lantern", r"shroomlight|sea_lantern": "sea_lantern", r".*candle": "light_blue_candle", r".*banner": "light_blue_wall_banner",
                        r".*stained_glass": "light_blue_stained_glass"}, rock=dict(brick="packed_ice", polished="snow_block", tile="blue_ice", wood="spruce_planks"),
                  vein=("blue_ice", .30), ground=("packed_ice", .30), heap=("snow_block", "snow_block", .40), hang=("packed_ice", "blue_ice", 8, .10), crest=("flake", "blue_ice", "sea_lantern"), fog=(120, 170, 205)),
    "sky_citadel": dict(swap={r".*carpet": "yellow_carpet", r"soul_lantern": "lantern", r"shroomlight|sea_lantern": "ochre_froglight", r".*candle": "yellow_candle", r".*banner": "light_blue_wall_banner",
                              r".*stained_glass": "light_blue_stained_glass"}, rock=dict(brick="white_concrete", polished="light_blue_concrete", tile="smooth_quartz", wood="birch_planks"),
                        vein=("light_blue_stained_glass", .12), ground=("light_blue_concrete", .16), heap=("white_wool", "white_wool", .30), hang=("white_wool", "white_wool", 3, .16), crest=("wing", "gold_block", "ochre_froglight"), fog=(140, 190, 240)),
    "flame": dict(swap={r".*carpet": "orange_carpet", r"soul_lantern": "lantern", r"shroomlight|sea_lantern": "shroomlight", r".*candle": "orange_candle", r".*banner": "orange_wall_banner",
                        r".*stained_glass": "orange_stained_glass"}, rock=dict(brick="basalt", polished="polished_blackstone", tile="blackstone", wood="crimson_planks"),
                  vein=("magma_block", .24), ground=("magma_block", .14), heap=("magma_block", "netherrack", .26), hang=("basalt", "magma_block", 7, .07), crest=("fire", "orange_concrete", "shroomlight"), fog=(120, 42, 8)),
}
AIR = ("minecraft:air", "minecraft:cave_air", "minecraft:light")
SIDES = ((1, 0, 0), (-1, 0, 0), (0, 0, 1), (0, 0, -1))
STONE = re.compile(r".*(brick|tile|deepslate|stone|concrete|planks|ice|snow_block|basalt|tuff|quartz|andesite|diorite|calcite|prismarine)s?$")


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


def dress(t, d, seed=7):
    air, doors = inside(t)
    near = lambda x, z: any(abs(x - a) <= 5 and abs(z - c) <= 5 for a, _, c in doors)
    put = lambda p, b: t.cells.__setitem__(p, Cell("minecraft:" + b, {}, None))
    for p, c in list(t.cells.items()):
        n = c.block[10:] if c.block.startswith("minecraft:") else ""
        for rx, to in d["swap"].items():
            if n and re.fullmatch(rx, n):
                c.block = "minecraft:" + to
                if to in ("redstone_block", "crying_obsidian"):                 # weaker than the lamp it replaces: an unseen light beside it makes up for it
                    for a, b, e in ((0, -1, 0),) + SIDES:
                        q = (p[0] + a, p[1] + b, p[2] + e)
                        if q in air: t.cells[q] = Cell("minecraft:light", {"level": "14"}, None); break
                break
    solid = {p for p, c in t.cells.items() if STONE.match(c.block)}
    faces = [p for p in solid if any((p[0] + a, p[1], p[2] + c) in air for a, _, c in SIDES)]
    vein, share = d["vein"]
    for p in faces:
        if p[1] > FLOOR and noise(*p, seed) > 1 - share ** .62 * .62 - .02: put(p, vein)
    ground, share = d["ground"]
    for p in solid:
        if p[1] == FLOOR and (p[0], FLOOR + 1, p[2]) in air and noise(*p, seed + 1, 3) > 1 - share ** .62 * .62: put(p, ground)
    low, top, share = d["heap"]
    for x, y, z in sorted(air):
        if y != FLOOR + 1 or near(x, z) or (x, FLOOR, z) not in solid: continue
        walls = sum((x + a, y, z + c) in solid and (x + a, y + 2, z + c) in solid for a, _, c in SIDES)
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
    rows, body, glow = CREST[c[0]], c[1], c[2]
    sx, sy, sz = t.size
    for a, _, b in SIDES:
        best = None
        for depth in range(1, 7):
            for top in range(LANE + len(rows) - 2, 29):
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
                if p in air: t.cells[p] = Cell("minecraft:" + (glow if ch == "o" else body), {}, None)


EXTRA = [(r"redstone_block", (235, 40, 30), True), (r"redstone_torch", (255, 70, 50), True), (r"verdant_froglight", (190, 240, 170), True), (r"ochre_froglight", (250, 236, 170), True),
         (r"crying_obsidian", (120, 40, 210), True), (r"sea_lantern", (190, 235, 235), True), (r"magma_block", (200, 82, 22), True), (r"light_blue_stained_glass", (110, 180, 230), True), (r"lime_stained_glass", (130, 210, 60), True),
         (r"orange_stained_glass", (230, 130, 40), True), (r"red_wool|red_concrete|red_carpet|red_wall_banner", (150, 24, 26), False), (r"white_.*", (232, 234, 236), False), (r"light_gray_.*", (125, 125, 115), False), (r"polished_andesite.*|andesite.*", (136, 136, 137), False), (r".*red_nether_brick.*", (70, 8, 10), False), (r"black_.*", (24, 22, 28), False),
         (r"purple_.*", (112, 40, 160), False), (r"light_blue_.*", (74, 158, 206), False), (r"yellow_.*", (236, 190, 50), False), (r"orange_.*", (226, 108, 20), False), (r"blue_ice", (116, 168, 252), False),
         (r"packed_ice", (150, 190, 250), False), (r"snow_block", (246, 250, 252), False), (r"bookshelf", (130, 88, 48), False), (r"bricks", (150, 88, 74), False), (r"red_nether_bricks", (84, 10, 14), False)]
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
    if after:
        old = P.theme; d = DRESS[theme]
        P.theme = lambda i: (lambda j: (j["families"].update({k: "minecraft:" + v for k, v in d["rock"].items()}), j)[1])(old(i))
    P.retheme(t, theme, ex, st); declutter(t)
    fog = (14, 14, 20)
    if after: dress(t, d, zlib.crc32(theme.encode()) & 255); fog = d["fog"]
    src = inspect.getsource(V.render).replace("np.array([14.0, 14.0, 20.0])", "np.array(%r, float)" % (fog,)); ns = dict(vars(V)); exec(src, ns)
    im = ns["render"](V.Scene(t), *cam, *size, fog=.022 if after else .012, exposure=1.15)
    return theme, after, im


def main(out, themes, room="mega_r/hall/great_hall_v1", cam=((13.5, 15.5, 36.5), 180, 2, 82), size=(760, 460)):
    from PIL import Image, ImageDraw
    with Pool(4, maxtasksperchild=1) as pool: r = pool.map(picture, [(t, k, room, cam, size) for t in themes for k in (False, True)], 1)
    w, hh = size
    s = Image.new("RGB", (2 * w + 12, len(themes) * (hh + 26)), (18, 18, 24)); d = ImageDraw.Draw(s)
    for i, (t, k, im) in enumerate(r):
        s.paste(im, (int(k) * (w + 12), i // 2 * (hh + 26) + 22)); d.text((int(k) * (w + 12) + 6, i // 2 * (hh + 26) + 5), t.replace("_", " ").upper() + ("  NEW" if k else "  TODAY"), fill=(240, 220, 150))
    s.save(os.path.join(out, "themes.png"))


if __name__ == "__main__": main(sys.argv[1], sys.argv[2:] or list(DRESS))
