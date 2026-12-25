"""Draws the floor plans of 03_LAYOUT.md (study pictures, top-down, 1 px = 1/4 block at scale 4).

Run: python -I _tools/draw_plans.py  (writes plans/*.png next to this pack). Seeded, so the pictures are the same every run.
Rooms sit on a grid of SLOT x SLOT blocks; a room never touches the next one (WALL_GAP blocks of solid rock between them),
corridors are 3 blocks wide and always meet a room at a door. This is the layout rule of 03_LAYOUT.md, drawn.
"""
import os
import random
from PIL import Image, ImageDraw

SLOT, WALL_GAP, CORR, S = 28, 4, 3, 4  # blocks per slot, rock between rooms, corridor width, pixels per block
COL = {
    "rock": (24, 22, 28), "corr": (92, 88, 80), "wall": (190, 180, 160), "door": (150, 95, 45),
    "combat": (150, 60, 55), "squad": (185, 70, 60), "lore": (70, 95, 150), "puzzle": (125, 75, 160),
    "escape": (170, 110, 200), "safe": (70, 140, 85), "treasure": (200, 165, 60), "trap": (205, 120, 40),
    "boss": (120, 20, 30), "vault": (215, 190, 90), "start": (210, 210, 210), "stairs": (90, 200, 220),
    "hidden": (40, 40, 40), "goal": (240, 220, 120), "shaft": (30, 60, 90), "throne": (90, 25, 60),
}
LETTER = {"combat": "C", "squad": "Q", "lore": "L", "puzzle": "P", "escape": "E", "safe": "S", "treasure": "T",
          "trap": "X", "boss": "B", "vault": "V", "start": "IN", "stairs": "OUT", "hidden": "?", "goal": "G",
          "shaft": "|", "throne": "K"}


DEAD_END = {"escape", "hidden", "vault"}  # rooms with ONE door: lock-in closes one block, a hidden door has one way in


def plan(name, cols, rows, kinds, seed, loops=2, merge=(), title=""):
    rnd = random.Random(seed)
    cells = [(c, r) for r in range(rows) for c in range(cols)]
    group = {cell: cell for cell in cells}  # merged slots (a boss arena) are one node
    for cells_of in merge:
        for cell in cells_of:
            group[cell] = cells_of[0]
    nodes = sorted(set(group.values()), key=lambda n: (n[1], n[0]))
    kind = {n: kinds.get(n, "combat") for n in nodes}
    adj = {n: set() for n in nodes}
    for (c, r) in cells:
        for dc, dr in ((1, 0), (0, 1)):
            o = (c + dc, r + dr)
            if o in group and group[o] != group[(c, r)]:
                adj[group[(c, r)]].add(group[o]); adj[group[o]].add(group[(c, r)])
    core = [n for n in nodes if kind[n] not in DEAD_END]
    seen, edges, stack = {core[0]}, set(), [core[0]]
    while stack:  # random DFS spanning tree over the core rooms
        nb = [n for n in adj[stack[-1]] if n in core and n not in seen]
        if not nb:
            stack.pop(); continue
        n = rnd.choice(sorted(nb)); seen.add(n); edges.add(tuple(sorted((stack[-1], n)))); stack.append(n)
    extra = sorted({tuple(sorted((a, b))) for a in core for b in adj[a] if b in core} - edges)
    for e in rnd.sample(extra, min(loops, len(extra))):
        edges.add(e)
    for n in nodes:  # dead ends hang off exactly one core neighbour
        if kind[n] in DEAD_END:
            edges.add(tuple(sorted((n, rnd.choice(sorted(m for m in adj[n] if m in core))))))

    W, H = max(cols * SLOT * S + 40, 900), rows * SLOT * S + 100
    img = Image.new("RGB", (W, H), COL["rock"])
    d = ImageDraw.Draw(img)
    ox, oy = 20, 70
    rects = {}
    for n in nodes:
        slots = [c for c in cells if group[c] == n]
        c0, r0 = min(c for c, _ in slots), min(r for _, r in slots)
        c1, r1 = max(c for c, _ in slots), max(r for _, r in slots)
        shrink = 0 if len(slots) > 1 else rnd.choice((0, 2, 4))
        rects[n] = (c0 * SLOT + WALL_GAP + shrink // 2, r0 * SLOT + WALL_GAP + shrink // 2,
                    (c1 + 1) * SLOT - WALL_GAP - shrink // 2, (r1 + 1) * SLOT - WALL_GAP - shrink // 2, kind[n])

    def touch(a, b):
        """Door points on a and b facing each other, with a 90-degree turn between them."""
        ax0, ay0, ax1, ay1, _ = rects[a]; bx0, by0, bx1, by1, _ = rects[b]
        if ax1 <= bx0 or bx1 <= ax0:  # side by side
            if ax1 > bx0: a, b = b, a; ax0, ay0, ax1, ay1, _ = rects[a]; bx0, by0, bx1, by1, _ = rects[b]
            lo, hi = max(ay0, by0) + 3, min(ay1, by1) - 3
            ya = rnd.randint(ay0 + 3, ay1 - 3) if hi < lo else rnd.randint(lo, hi)
            yb = rnd.randint(lo, hi) if hi >= lo else rnd.randint(by0 + 3, by1 - 3)
            mx = (ax1 + bx0) // 2
            return [(ax1, ya), (mx, ya), (mx, yb), (bx0, yb)], ((ax1, ya, "v"), (bx0, yb, "v"))
        if ay1 > by0: a, b = b, a; ax0, ay0, ax1, ay1, _ = rects[a]; bx0, by0, bx1, by1, _ = rects[b]
        lo, hi = max(ax0, bx0) + 3, min(ax1, bx1) - 3
        xa = rnd.randint(lo, hi) if hi >= lo else rnd.randint(ax0 + 3, ax1 - 3)
        xb = rnd.randint(lo, hi) if hi >= lo else rnd.randint(bx0 + 3, bx1 - 3)
        my = (ay1 + by0) // 2
        return [(xa, ay1), (xa, my), (xb, my), (xb, by0)], ((xa, ay1, "h"), (xb, by0, "h"))

    doors = []
    for a, b in sorted(edges):
        pts, dd = touch(a, b)
        d.line([(ox + x * S, oy + y * S) for x, y in pts], fill=COL["corr"], width=CORR * S, joint="curve")
        doors += dd
    for (x0, y0, x1, y1, k) in rects.values():
        d.rectangle([ox + x0 * S, oy + y0 * S, ox + x1 * S, oy + y1 * S], fill=COL[k], outline=COL["wall"], width=S)
    for x, y, o in doors:
        if o == "v":
            d.rectangle([ox + x * S - S, oy + (y - 1) * S, ox + x * S + S, oy + (y + 2) * S], fill=COL["door"])
        else:
            d.rectangle([ox + (x - 1) * S, oy + y * S - S, ox + (x + 2) * S, oy + y * S + S], fill=COL["door"])
    for (x0, y0, x1, y1, k) in rects.values():
        t = LETTER[k]
        d.text((ox + (x0 + x1) * S // 2 - 4 * len(t), oy + (y0 + y1) * S // 2 - 6), t, fill=(255, 255, 255))
    d.text((20, 8), title, fill=(240, 240, 240))
    d.text((20, 26), "C combat  Q guaranteed squad  L lore  P puzzle  E escape room (one door)  S safe  T treasure  X trap  G goal", fill=(200, 200, 200))
    d.text((20, 42), "B boss arena  V vault  ? hidden door (one door)  K throne  | shaft  IN/OUT stairs.  Slot = 28 blocks, rock between rooms, brown = door", fill=(200, 200, 200))
    out = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "plans")
    os.makedirs(out, exist_ok=True)
    img.save(os.path.join(out, name + ".png"))
    return name, len(nodes), len(edges)


def K(**kw):
    """K(c0r0='start', ...) -> {(0,0): 'start'}"""
    out = {}
    for key, v in kw.items():
        c, r = key[1:].split("r")
        out[(int(c), int(r))] = v
    return out


PLANS = [
    ("01_training_floor", 4, 3, K(c0r0="start", c1r0="squad", c2r0="lore", c3r0="combat", c0r1="trap", c1r1="safe", c2r1="squad",
                                   c3r1="puzzle", c0r2="treasure", c1r2="goal", c2r2="squad", c3r2="stairs"), 11, 2,
     "Plan 1. Training floor (1-10): 12 rooms, 3 guaranteed squads, the goal room before the stairs"),
    ("02_low_floor", 5, 4, K(c0r0="start", c2r0="lore", c4r0="squad", c1r1="squad", c2r1="safe", c3r1="trap", c0r2="puzzle",
                              c2r2="squad", c4r2="escape", c1r3="treasure", c2r3="goal", c3r3="squad", c4r3="stairs"), 12, 3,
     "Plan 2. Low floor (11-50): 20 rooms, 4 squads, an escape-room door (E)"),
    ("03_deep_floor", 6, 5, K(c0r0="start", c5r4="stairs", c1r0="squad", c3r0="lore", c5r0="squad", c2r1="trap", c4r1="safe",
                               c0r2="squad", c2r2="goal", c3r2="squad", c5r2="escape", c1r3="trap", c4r3="squad", c0r4="treasure",
                               c2r4="puzzle", c3r4="trap"), 13, 5,
     "Plan 3. Deep floor (101-200): 30 rooms, 5 squads, 2 goals' rooms, more loops"),
    ("04_boss_floor", 5, 4, K(c0r0="start", c1r0="squad", c2r0="safe", c3r0="squad", c4r0="lore", c0r1="trap", c4r1="squad",
                               c0r2="goal", c1r2="boss", c4r2="safe", c1r3="vault", c3r3="stairs",
                               c0r3="treasure", c4r3="combat"), 14, 2,
     "Plan 4. Boss floor (every 10th): the arena takes 3 slots (84 blocks), vault with the Crucible, then the stairs",),
    ("05_escape_wing", 4, 3, K(c0r0="start", c1r0="squad", c2r0="puzzle", c3r0="escape", c0r1="safe", c1r1="combat",
                                c2r1="escape", c3r1="escape", c0r2="lore", c1r2="goal", c2r2="treasure", c3r2="stairs"), 15, 1,
     "Plan 5. Escape-room wing: three E rooms off one hall; each has ONE door, so lock-in is one block"),
    ("06_hidden_door_floor", 5, 3, K(c0r0="start", c2r0="squad", c4r0="lore", c1r1="trap", c3r1="hidden", c0r2="squad", c2r2="goal",
                                      c4r2="stairs", c4r1="safe"), 16, 2,
     "Plan 6. Floor with a hidden-world door (?): found by a lore clue, leads to a far pocket cell"),
    ("07_overstay_loop", 5, 4, K(c0r0="start", c4r3="stairs", c2r1="safe", c2r2="goal", c1r1="squad", c3r2="squad", c0r3="squad",
                                  c4r0="trap"), 17, 8,
     "Plan 7. Overstay-friendly floor: many loops (8) so a party can run from the hunter in circles to the stairs"),
    ("08_abyss_shafts", 3, 5, K(c1r0="start", c0r1="shaft", c1r1="squad", c2r1="lore", c1r2="shaft", c0r2="trap", c2r2="safe",
                                 c1r3="shaft", c0r3="squad", c2r3="goal", c1r4="stairs", c0r4="treasure", c2r4="squad"), 18, 1,
     "Plan 8. Mid band, Holy (51-100): vertical shafts (|) down the middle, rooms on ledges; falls are cushioned"),
    ("09_great_tomb", 5, 5, K(c2r0="start", c0r0="lore", c4r0="lore", c1r1="squad", c3r1="squad", c2r2="throne", c0r2="trap",
                               c4r2="trap", c1r3="squad", c3r3="escape", c2r4="stairs", c0r4="treasure", c4r4="goal", c2r1="safe"), 19, 4,
     "Plan 9. Mid band, Abyssal (51-100): a symmetric tomb around a throne room (K) that holds the floor's Monster Rex"),
    ("10_labyrinth_floor", 6, 6, K(c0r0="start", c5r5="stairs", c2r2="safe", c3r3="goal", c1r4="squad", c4r1="squad", c5r2="squad",
                                    c0r3="squad", c2r5="trap", c5r0="trap", c3r0="puzzle", c0r5="treasure"), 20, 0,
     "Plan 10. Tensura-labyrinth floor (low band, Abyssal): 36 rooms, a pure maze (no loops), long way from IN to OUT"),
    ("11_hidden_temple", 3, 3, K(c1r0="start", c0r1="puzzle", c1r1="boss", c2r1="puzzle", c0r0="lore", c2r0="lore",
                                  c0r2="trap", c2r2="trap"), 21, 0,
     "Plan 11. Hidden world: the Temple of Commandments (pocket cell, 192x192)"),
    ("12_knights_hall", 3, 2, K(c0r0="start", c1r0="combat", c2r0="combat", c0r1="safe", c1r1="throne"), 22, 1,
     "Plan 12. Hidden world: the Knight's Hall (waves in the two C halls, Igris on the throne)"),
]

MERGE = {"04_boss_floor": (((1, 2), (2, 2), (3, 2)), ((1, 3), (2, 3))),
         "11_hidden_temple": (((1, 1), (1, 2)),),
         "12_knights_hall": (((1, 1), (2, 1)),)}

if __name__ == "__main__":
    for p in PLANS:
        print(plan(p[0], p[1], p[2], p[3], p[4], p[5], merge=MERGE.get(p[0], ()), title=p[6]))
