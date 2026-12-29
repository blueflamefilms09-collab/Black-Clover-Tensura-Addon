"""Game files of dungeon monster group 2 (floors 21 to 50), from the approved looks in group2.py, with the writer and the two-legged clips of build_group1.py.
    python3 -B tools/dungeon_monsters/build_group2.py            writes the mod files
    python3 -B tools/dungeon_monsters/build_group2.py <out.jpg>  also draws a sheet of key frames
Made by script, not in Blockbench."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import build_group1 as b1  # noqa: E402
import group2  # noqa: E402
from PIL import Image, ImageDraw  # noqa: E402

# draft -> id, name, road, faction, archetype, abilities, height in blocks, glow colour, glowing letters, inspired by
b1.MOBS = {
    "orc": ("warcamp_orc", "Warcamp Orc", "holy", "beast", "brute", ["enrage", "cleave"], 2.45, "#ff9d2e", "y", "Tensura"),
    "lizard": ("marsh_lizardman", "Marsh Lizardman", "abyssal", "beast", "assassin", ["lunge", "shield_bash"], 2.3, "#ffa21e", "e", "Tensura"),
    "deadknight": ("oathless_knight", "Oathless Knight", "abyssal", "undead", "tank", ["cleave", "bulwark", "war_cry"], 2.55, "#9a6bff", "vV", "DarkSouls"),
    "cultist": ("censer_cultist", "Censer Cultist", "abyssal", "undead", "caster", ["fire_bolt", "dread_gaze"], 2.4, "#ff6a1e", "eF", "Berserk"),
    "golem": ("runestone_golem", "Runestone Golem", "holy", "construct", "tank", ["stoneskin", "ground_slam"], 2.85, "#45c8ff", "cC", "DnD"),
    "bat": ("lantern_bat", "Lantern Bat", "abyssal", "beast", "flier", ["swarm_call", "vampiric_bite"], 1.8, "#ffb03a", "eyY", "Hollow"),
}


def both(a): return {"r": a}


def hold(v, t=1.2): return {"r": {0: v, t: v}}


def orc():          # a wide shouldered walk; the axe goes up over the head and comes down
    return b1.biped({**b1.STEP, "arm_r": both({0: (0, 0, 0), .2: (-104, 0, -14), .37: (38, 0, 12), .55: (38, 0, 12), .9: (0, 0, 0)}), "body": both({0: (0, 0, 0), .2: (-16, -20, 0), .37: (24, 22, 0), .6: (20, 18, 0), .9: (0, 0, 0)})},
                    {"arm_r": hold((-44, 30, 18)), "body": hold((10, -16, 0)), "head": {"r": {0: (-6, 14, 0), .6: (-12, 16, 0), 1.2: (-6, 14, 0)}}},
                    {**b1.SLAM, "arm_r": both({0: (0, 0, 0), .8: (-80, 0, -10), 1.6: (-130, 0, -16), 1.9: (40, 0, 10), 2.4: (0, 0, 0)}), "arm_l": both({0: (0, 0, 0), 1.6: (-100, 0, 24), 1.9: (20, 0, -10), 2.4: (0, 0, 0)}),
                     "body": both({0: (0, 0, 0), 1.6: (-24, -18, 0), 1.9: (30, 14, 0), 2.4: (0, 0, 0)})}, walk=24, run=38, lean=10, arms=9, gait=1.1)


def lizard():       # low and fluid; the spear darts past the shell, the tail swings
    c = b1.biped({**b1.STEP, "arm_r": {"r": {0: (0, 0, 0), .2: (30, 0, 6), .37: (-30, 0, -4), .55: (-28, 0, -4), .9: (0, 0, 0)}, "p": {0: (0, 0, 0), .2: (0, 1, 5), .37: (0, 1, -7), .55: (0, 1, -5), .9: (0, 0, 0)}},
                  "body": both({0: (0, 0, 0), .2: (-4, -22, 0), .37: (16, 20, 0), .9: (0, 0, 0)}), "jaw": both({0: (0, 0, 0), .2: (8, 0, 0), .37: (24, 0, 0), .9: (0, 0, 0)})},
                 {"arm_l": hold((-26, 20, 6)), "body": hold((10, 18, 0)), "jaw": {"r": {0: (6, 0, 0), .6: (20, 0, 0), 1.2: (6, 0, 0)}}},
                 {**b1.SLAM, "arm_r": both({0: (0, 0, 0), 1.6: (40, 0, 14), 1.9: (-44, 0, -6), 2.4: (0, 0, 0)}), "body": both({0: (0, 0, 0), 1.6: (-12, -30, 0), 1.9: (20, 28, 0), 2.4: (0, 0, 0)}),
                  "tail": both({0: (0, 0, 0), 1.6: (0, 40, 0), 1.9: (0, -50, 0), 2.4: (0, 0, 0)})}, walk=28, run=46, lean=14, arms=8, gait=.9)
    for k, a in (("idle", 8), ("walk", 14), ("run", 22)):
        t = c[k][0]; c[k][2]["tail"] = both({0: (0, a, 0), t / 2: (0, -a, 0), t: (0, a, 0)})
    return c


def deadknight():   # upright and slow; one long cut across, the blade raised for the big one
    return b1.biped({**b1.STEP, "arm_r": both({0: (0, 0, 0), .2: (-50, 58, 26), .37: (-48, -60, 0), .55: (-40, -52, 0), .9: (0, 0, 0)}), "body": both({0: (0, 0, 0), .2: (-6, -36, 0), .37: (10, 36, 0), .55: (8, 30, 0), .9: (0, 0, 0)})},
                    {"arm_r": hold((-78, 0, 6)), "arm_l": hold((-46, -18, 0)), "head": {"r": {0: (8, 0, 0), .6: (14, 0, 0), 1.2: (8, 0, 0)}}},
                    {**b1.SLAM, "arm_r": both({0: (0, 0, 0), .8: (-100, 0, 0), 1.6: (-136, 0, 0), 1.9: (24, 0, 0), 2.4: (0, 0, 0)}), "body": both({0: (0, 0, 0), 1.6: (-14, 0, 0), 1.9: (22, 0, 0), 2.4: (0, 0, 0)})},
                    walk=20, run=34, lean=6, arms=6, gait=1.25)


def cultist():      # a shuffling walk; swings the staff, lifts it high to call; the censer swings
    c = b1.biped({**b1.STEP, "arm_r": both({0: (0, 0, 0), .2: (-50, 20, -10), .37: (26, -20, 8), .9: (0, 0, 0)}), "censer": both({0: (0, 0, 0), .2: (0, 0, -30), .37: (0, 0, 50), .6: (0, 0, -20), .9: (0, 0, 0)})},
                 {"arm_r": hold((-50, 0, 8)), "arm_l": {"r": {0: (-24, 0, -10), .6: (-36, 0, -16), 1.2: (-24, 0, -10)}}, "censer": {"r": {0: (0, 0, 0), .3: (0, 0, 34), .9: (0, 0, -34), 1.2: (0, 0, 0)}}},
                 {"arm_r": both({0: (0, 0, 0), .8: (-80, 0, 10), 1.8: (-86, 0, 14), 2.4: (0, 0, 0)}), "arm_l": both({0: (0, 0, 0), .8: (-90, 0, -30), 1.8: (-96, 0, -36), 2.4: (0, 0, 0)}),
                  "head": both({0: (0, 0, 0), .8: (-26, 0, 0), 1.8: (-28, 0, 0), 2.4: (0, 0, 0)})}, walk=16, run=28, lean=10, arms=4, gait=1.2)
    for k, a in (("idle", 10), ("walk", 20), ("run", 32)):
        t = c[k][0]; c[k][2]["censer"] = both({0: (0, 0, a), t / 2: (0, 0, -a), t: (0, 0, a)})
    return c


def golem():        # heavy steps; one fist forward, both fists down for the slam
    return b1.biped({**b1.STEP, "arm_r": both({0: (0, 0, 0), .2: (34, 0, 14), .37: (-70, 0, -6), .55: (-66, 0, -6), .9: (0, 0, 0)}), "body": both({0: (0, 0, 0), .2: (-4, -20, 0), .37: (14, 22, 0), .9: (0, 0, 0)})},
                    {"arm_r": hold((-30, 0, 16)), "arm_l": hold((-48, 0, -16)), "body": {"r": {0: (6, 0, 0), .6: (9, 0, 0), 1.2: (6, 0, 0)}}},
                    {**b1.SLAM, "arm_r": both({0: (0, 0, 0), 1.6: (-132, 0, -10), 1.9: (4, 0, 0), 2.4: (0, 0, 0)}), "arm_l": both({0: (0, 0, 0), 1.6: (-150, 0, 10), 1.9: (-16, 0, 0), 2.4: (0, 0, 0)}),
                     "body": both({0: (0, 0, 0), 1.6: (-20, 0, 0), 1.9: (30, 0, 0), 2.4: (0, 0, 0)})}, walk=18, run=28, lean=8, arms=10, gait=1.5)


def bat():          # it never lands: the wings beat in every clip; it dives to bite and drops when it dies
    def flap(t, a, t2=None):
        n = max(1, round(t / (t2 or t)))
        s = t / n
        keys = {round(i * s + k * s, 3): v for i in range(n) for k, v in ((0, a), (.5, -a), (1, a))}
        return {"wing_r": both({k: (0, 0, -v) for k, v in keys.items()}), "wing_l": both({k: (0, 0, v) for k, v in keys.items()}),
                "tip_r": both({k: (0, 0, -v * .7) for k, v in keys.items()}), "tip_l": both({k: (0, 0, v * .7) for k, v in keys.items()})}
    def bob(t, h): return {"p": {0: (0, 0, 0), t / 2: (0, h, 0), t: (0, 0, 0)}}
    return {
        "idle": (1.2, True, {**flap(1.2, 26, .6), "root": bob(1.2, 1.5), "lamp": both({0: (0, 0, 7), .6: (0, 0, -7), 1.2: (0, 0, 7)})}),
        "walk": (.8, True, {**flap(.8, 34, .4), "root": bob(.8, 1.8), "body": hold((8, 0, 0), .8)}),
        "run": (.6, True, {**flap(.6, 44, .3), "root": bob(.6, 2.2), "body": hold((22, 0, 0), .6)}),
        "attack": (.9, False, {**flap(.9, 40, .45), "root": {"p": {0: (0, 0, 0), .2: (0, 4, 3), .37: (0, -8, -8), .55: (0, -7, -7), .9: (0, 0, 0)}}, "head": both({0: (0, 0, 0), .2: (-24, 0, 0), .37: (30, 0, 0), .9: (0, 0, 0)})}),
        "cast": (1.2, True, {**flap(1.2, 30, .4), "head": {"r": {0: (-18, 0, 0), .6: (-24, 8, 0), 1.2: (-18, 0, 0)}}, "lamp": both({0: (0, 0, 24), .6: (0, 0, -24), 1.2: (0, 0, 24)})}),
        "cast_big": (2.4, False, {**flap(2.4, 54, .6), "root": {"p": {0: (0, 0, 0), 1.6: (0, 8, 0), 2.4: (0, 0, 0)}}, "body": both({0: (0, 0, 0), 1.6: (-24, 0, 0), 2.4: (0, 0, 0)})}),
        "hurt": (.5, False, {"body": {"r": {0: (0, 0, 0), .1: (-18, 10, 14), .5: (0, 0, 0)}, "p": {0: (0, 0, 0), .1: (0, 1, 3), .5: (0, 0, 0)}}}),
        "death": (2.8, False, {"root": {"p": {0: (0, 0, 0), .3: (0, 2, 0), 1.0: (0, -16, 0), 1.15: (0, -14, 0), 1.3: (0, -16, 0), 2.8: (0, -16, 0)}}, "body": both({0: (0, 0, 0), 1.0: (20, 0, 40), 2.8: (24, 0, 46)}),
                               "wing_r": both({0: (0, 0, 0), .5: (0, 0, -30), 1.2: (0, 30, 34), 2.8: (0, 34, 38)}), "wing_l": both({0: (0, 0, 0), .5: (0, 0, 30), 1.2: (0, -30, -34), 2.8: (0, -34, -38)})})}


def model(n):
    m = group2.ALL[n]()
    for b in m.bones.values():
        if b["name"].startswith("leg_"): b.pop("rotation", None)                  # the draft stood in a pose, the game model stands straight
    b1.fill(m)
    return m


if __name__ == "__main__":
    rows = []
    for n in b1.MOBS:
        m = model(n)
        clips = {c: (L, loop, {k: v for k, v in bs.items() if k in m.bones}) for c, (L, loop, bs) in globals()[n]().items()}     # a robed one has no legs
        b1.save(n, m, clips)
        if len(sys.argv) > 1:
            w = clips["walk"][0]; row = []
            for c, t in (("idle", 0), ("walk", 0), ("walk", w / 2), ("attack", .2), ("attack", .37), ("cast_big", 1.6), ("death", 2.8)):
                i = b1.draw(b1.quads(m, clips[c], t), 40, 8, 3.6, size=(72, 62), center=(0, 24, 0)); ImageDraw.Draw(i).text((3, 3), c + " %.2f" % t, fill=(255, 255, 255)); row.append(i)
            o = Image.new("RGB", (sum(i.width for i in row), row[0].height)); x = 0
            for i in row: o.paste(i, (x, 0)); x += i.width
            rows.append(o)
    if rows:
        o = Image.new("RGB", (rows[0].width, rows[0].height * len(rows))); [o.paste(r, (0, r.height * i)) for i, r in enumerate(rows)]; o.save(sys.argv[1], quality=90)
