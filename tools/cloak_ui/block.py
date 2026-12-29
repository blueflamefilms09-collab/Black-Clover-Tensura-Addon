"""The Cloak Table block (model + 64 x 64 texture), the cloak's icon (three grey layers the game colours, one clasp) and the small data files: python3 -B tools/cloak_ui/block.py. Script-made, not in Blockbench."""
import json, os, random
from PIL import Image
R = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "src/main/resources"); A = R + "/assets/anime_multiverse/"; D = R + "/data/"; r = random.Random(3)
def put(p, o): os.makedirs(os.path.dirname(p), exist_ok=True); open(p, "w").write(json.dumps(o, indent=2) + "\n")
def shade(c, k): return tuple(max(0, min(255, int(v * k))) for v in c) + (255,)
t = Image.new("RGBA", (64, 64)); px = t.load()
def fill(x, y, w, h, f): [px.__setitem__((x + i, y + j), f(i, j)) for i in range(w) for j in range(h)]
WOOD, DARK, LINEN, RED = (150, 100, 58), (92, 58, 34), (226, 208, 172), (168, 42, 46); grain = [[r.uniform(.9, 1.08) for _ in range(16)] for _ in range(64)]
def plank(c): return lambda i, j: shade(c, grain[j // 1 % 64][i // 5] * (.72 if j % 4 == 3 else 1))
def top(i, j):                                              # planks with a cutting cloth, chalk lines and a dashed seam
    if 2 <= i <= 11 and 3 <= j <= 13:
        e = i in (2, 11) or j in (3, 13); return shade(RED, .8 if e and (i + j) % 2 else 1.0) if e else shade(LINEN, .82 if i == j - 1 else 1 - .04 * ((i + j) % 2))
    return plank(WOOD)(i, j)
fill(0, 0, 16, 16, top); fill(16, 0, 16, 16, plank(DARK)); fill(32, 0, 16, 16, lambda i, j: shade(DARK, 1.1 if i % 4 else .75))
fill(0, 16, 16, 4, lambda i, j: shade(WOOD, .6 if j == 3 else 1.12 if j == 0 else grain[j][i // 5])); fill(0, 20, 16, 8, lambda i, j: shade(DARK, .7 if i in (0, 15) or j in (0, 7) else 1) if not (6 <= i <= 9 and j == 3) else (214, 168, 92, 255))      # edge, drawer
fill(16, 16, 16, 8, lambda i, j: shade((58, 70, 150), [1.3, 1.1, 1, .8][j % 4] * (1 if i not in (0, 15) else .7))); fill(32, 16, 8, 8, lambda i, j: shade((58, 70, 150), .7 if (i - 1.5) ** 2 + (j - 1.5) ** 2 < 1 else 1.15 if (i + j) % 2 else .9))   # bolt of cloth, its end
fill(16, 24, 4, 4, lambda i, j: shade((224, 122, 34), 1.2 if j % 2 else .85)); fill(20, 24, 4, 4, lambda i, j: shade((196, 146, 88), 1)); fill(24, 24, 8, 4, lambda i, j: shade((196, 202, 214), 1.15 if j == 0 else .8)); fill(32, 24, 4, 4, lambda i, j: shade(RED, 1.1 if (i + j) % 3 else .8)); fill(36, 24, 4, 4, lambda i, j: shade(LINEN, 1.05 if (i + j) % 2 else .92))
t.save(A + "textures/block/cloak_table.png")
u = lambda x, y, w, h: {"uv": [x / 4, y / 4, (x + w) / 4, (y + h) / 4], "texture": "#t"}
def box(f, to, up, side, front=None, down=None): s = {n: dict(side) for n in ("north", "south", "east", "west")}; s["north"] = dict(front or side); return {"from": f, "to": to, "faces": s | {"up": dict(up), "down": dict(down or up)}}
leg = u(32, 0, 2, 11); E = [box([0, 13, 0], [16, 15, 16], u(0, 0, 16, 16), u(0, 17, 16, 2), None, u(16, 0, 16, 16)), box([2, 9, 2], [14, 13, 14], u(16, 0, 12, 12), u(16, 0, 12, 4), u(2, 22, 12, 4))]
E += [box([x, 0, z], [x + 2, 13, z + 2], u(16, 0, 2, 2), leg) for x in (1, 13) for z in (1, 13)] + [box([2, 3, 7], [14, 4, 9], u(16, 0, 12, 2), u(16, 0, 12, 1))]
E += [box([1, 15, 11.5], [12, 18, 14.5], u(16, 16, 11, 3), u(16, 16, 11, 3)) | {}, box([12.8, 15, 1.5], [14.8, 15.5, 3.5], u(20, 24, 2, 2), u(20, 24, 2, 1)), box([13.1, 15.5, 1.8], [14.5, 17.5, 3.2], u(16, 24, 2, 2), u(16, 24, 2, 2)), box([12.8, 17.5, 1.5], [14.8, 18, 3.5], u(20, 24, 2, 2), u(20, 24, 2, 1))]
E += [box([13, 15, 5.5], [14.6, 16.6, 7.1], u(32, 24, 2, 2), u(32, 24, 2, 2)), box([7.5, 15.05, 2], [11.5, 15.4, 2.6], u(24, 24, 6, 1), u(24, 24, 6, 1)), box([7.5, 15.05, 3.2], [11.5, 15.4, 3.8], u(24, 24, 6, 1), u(24, 24, 6, 1)), box([11.5, 15.05, 1.6], [12.6, 15.4, 4.2], u(32, 24, 2, 3), u(32, 24, 2, 1))]
for n in ("east", "west"): E[7]["faces"][n] = u(32, 16, 3, 3)
put(A + "models/block/cloak_table.json", {"parent": "minecraft:block/block", "textures": {"t": "anime_multiverse:block/cloak_table", "particle": "anime_multiverse:block/cloak_table"}, "elements": E}); put(A + "models/item/cloak_table.json", {"parent": "anime_multiverse:block/cloak_table"})
put(A + "blockstates/cloak_table.json", {"variants": {f"facing={f}": {"model": "anime_multiverse:block/cloak_table"} | ({"y": y} if y else {}) for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
# the icon: a c cloth, t trim, l lining (light to dark 1-3), g the clasp
I = ["......cccc......", ".....c1111c.....", "....c1llll1c....", "....c1l33l1c....", "...cc2l33l2cc...", "..c112tggt211c..", ".c1122tggt2211c.", ".c1122tllt2211c.", ".c1223tllt3221c.", ".c1223tllt3221c.", ".c1223tllt3221c.", ".c1223tllt3221c.", ".c2233tllt3322c.", ".c2333tllt3332c.", ".cttttt..tttttc.", "..cccc....cccc.."]
G = {"1": 255, "2": 214, "3": 172, "c": 96, "l": 200, "t": 235}; L = [Image.new("RGBA", (16, 16)) for _ in range(4)]
for y, row in enumerate(I):
    for x, c in enumerate(row):
        if c == ".": continue
        k = 3 if c == "g" else 1 if c == "t" else 2 if c == "l" or (c == "3" and y in (3, 4) and x in (7, 8)) else 0
        L[k].putpixel((x, y), ((236, 190, 84, 255) if (x + y) % 2 else (190, 134, 46, 255)) if c == "g" else (G[c] - (18 if (x + y) % 3 == 0 and c in "lt" else 0),) * 3 + (255,))
for n, i in zip(("cloth", "trim", "lining", "clasp"), L): i.save(A + f"textures/item/cloak_{n}.png")
put(A + "models/item/cloak.json", {"parent": "minecraft:item/generated", "textures": {f"layer{k}": "anime_multiverse:item/cloak_" + n for k, n in enumerate(("cloth", "trim", "lining", "clasp"))}})
m = D + "anime_multiverse/"; put(m + "recipe/cloak_table.json", {"type": "minecraft:crafting_shaped", "category": "misc", "key": {"S": {"item": "minecraft:string"}, "W": {"tag": "minecraft:wool"}, "P": {"tag": "minecraft:planks"}}, "pattern": ["SWS", "PPP", "P P"], "result": {"id": "anime_multiverse:cloak_table", "count": 1}})
put(m + "loot_table/blocks/cloak_table.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": "anime_multiverse:cloak_table"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
put(m + "curios/slots/cloak.json", {"size": 1, "order": 56, "icon": "curios:slot/empty_back_slot", "validators": ["curios:tag"]}); put(D + "curios/tags/item/cloak.json", {"replace": False, "values": ["anime_multiverse:cloak"]})
for n, up, icon, xp in (("cloak_sewn", "robe_first", "cloak", 20), ("cloak_core", "cloak_sewn", "spirit_core_light", 40)):
    put(m + f"advancement/squads/{n}.json", {"parent": "anime_multiverse:squads/" + up, "display": {"icon": {"id": "anime_multiverse:" + icon}, "title": {"translate": f"advancement.anime_multiverse.squads.{n}.title"}, "description": {"translate": f"advancement.anime_multiverse.squads.{n}.desc"}, "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False},
        "criteria": {"done": {"trigger": "minecraft:impossible"}}, "requirements": [["done"]], "rewards": {"experience": xp}})
