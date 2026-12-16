"""Gacha followers, group 1 of the skin repaint (owner rule 25): the six SR and SSR cards painted with npc_skin_guide/tools/skin_kit.py.
Run: python tools/gacha_followers/make_group1.py  -> out/<id>.png (64x64 skins) + out/group1_after.png (front / 3-4 / side / back).
Skins only: nothing here is wired into the mod until the owner says yes. Heads are the guide's fixed templates (heads.py)."""
import os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(D, "..", "..", "npc_skin_guide", "tools"))
from skin_kit import *; from heads import paint_head; from skin_render import skin_quads, turnaround
from PIL import Image
OUT = os.path.join(D, "out")

def rows(front, back=None):
    """12 front rows (8 chars) [+ 12 back rows] -> strip rows 'side|front|side|back'. The side letter is the row's outermost front letter; no back = the front without its details."""
    back = back or [r.replace(".", r[0] if r[0] != "." else "n") for r in front]
    return ["%s|%s|%s|%s" % ((f[0] if f[0] != "." else b[0],) * 2 and (f[0] if f[0] != "." else b[0]) * 4, f, (f[-1] if f[-1] != "." else b[-1]) * 4, b) for f, b in zip(front, back)]
def limb(letters, w): return ["%s|%s|%s|%s" % (c * 4, c * w, c * 4, c * w) for c in letters]
def over_limb(letters, w): return ["%s|%s|%s|%s" % (c * 4, c * w, c * 4, c * w) for c in letters]

def make(cid, mats, slim, head, eyes, body_f, body_b, over_f, over_b, arm, arm_o, leg, leg_o, top, bottom="k"):
    s = Skin(mats, slim=slim); paint_head(s, head, *eyes); w = 3 if slim else 4
    s.strip("body", rows(body_f, body_b), seed=3); s.cap("body", "top", [top * 8] * 4); s.cap("body", "bottom", [bottom * 8] * 4)
    s.strip("body", rows(over_f, over_b), over=True, seed=4)
    s.strip("arm_r", limb(arm, w), seed=5, folds=.14); s.cap("arm_r", "top", [arm[0] * w] * 4); s.cap("arm_r", "bottom", [arm[-1] * w] * 4)
    s.strip("arm_r", over_limb(arm_o, w), over=True, seed=7)
    s.strip("leg_r", limb(leg, 4), seed=6); s.cap("leg_r", "top", [leg[0] * 4] * 4); s.cap("leg_r", "bottom", [leg[-1] * 4] * 4)
    s.strip("leg_r", over_limb(leg_o, 4), over=True, seed=2)
    s.save(os.path.join(OUT, cid + ".png")); return s

SK = ["#b9806f", "#d9a78c", "#f1cbab", "#fbe0c6", "#fff0dc"]
DK = ["#6f4333", "#95583f", "#b87a58", "#d09b73", "#e6b98f"]
TAN = ["#a8704f", "#c8906a", "#e0ad86", "#f0c8a2", "#fbe0c0"]
ALL = []
def add(s, slim): ALL.append((s, slim)); return s

def stonehide():       # SR tank: bare-armed brute, one stone pauldron + stone chest plate, leather harness, iron-grey greaves. Head folgen.
    m = {"s": DK, "h": ramp("#47301f", 1.1), "t": ramp("#8d9096", .9), "T": ramp("#5f636b", 1.0), "l": ramp("#6b4426", 1.1), "g": ramp("#c9a447"), "k": ramp("#2b2724", 1.2), "n": ramp("#4a4d54", 1.0)}
    bf = ["ttssssss", "tsslssss", "tsslssss", "ssslslss", "sssllsss", "sssssss.".replace(".", "s"), "lllllllll"[:8], "lgllllgl", "nnnnnnnn", "nnnnnnnn", "nnnnnnnn", "nnnnnnnn"]
    bb = ["tttttttt", "tttttttt", "ttttTttt", "ttttTttt", "tttttttt", "tttttttt", "llllllll", "llllllll", "nnnnnnnn", "nnnnnnnn", "nnnnnnnn", "nnnnnnnn"]
    of = ["tttt....", "tTtt....", "T.TT....", "........", "........", "........", "........", "kkkkkkkk", "kkgggkkk", "........", "T..TT..T", "T......T"]
    ob = ["........", "........", "........", "........", "........", "........", "........", "kkkkkkkk", "kkkkkkkk", "........", "T..TT..T", "T......T"]
    arm = "tttssssssklk"; arm_o = "TTT.........."[:12]
    leg = "nnnnnnnnkkkk"; leg_o = "........TTkk"[:12]
    return add(make("stonehide", m, False, "folgen", ("#3a2a1a", "#8a6a3a", "#2a1c12", "#9a8e84"), bf, bb, of, ob, arm, arm_o, leg, leg_o, "t"), False)

def moonblade():       # SR fighter: silver-haired dancer, indigo bodice and trousers, bare midriff, white sash with a gold crescent, one arm wrap. Head shizu, slim.
    m = {"s": SK, "h": ramp("#d5d9e8", .95), "n": ramp("#2c3563", 1.1), "w": ramp("#e4e6ef", .8), "g": ramp("#d9a93c"), "k": ramp("#262a46", 1.2), "v": ramp("#6d78c8", 1.1)}
    bf = ["nnnnnnnn", "nnnnnnnn", "nnnggnnn", "nnnnnnnn", "ssssssss", "ssssssss", "ssssssss", "wwwwwwww", "nnnnnnnn", "nnnnnnnn", "nnnnnnnn", "nnnnnnnn"]
    bb = ["nnnnnnnn", "nnnnnnnn", "nnnnnnnn", "nnnnnnnn", "ssssssss", "ssssssss", "ssssssss", "wwwwwwww", "nnnnnnnn", "nnnnnnnn", "nnnnnnnn", "nnnnnnnn"]
    of = ["........", "........", "..vggv..", "........", "........", "........", "........", "wwwgwwww", "wwwww...", "wwww....", "wwww....", "w......."]
    ob = ["........", "........", "........", "........", "........", "........", "........", "wwwwwwww", "wwwwwwww", "wwwwwwww", "wwww....", "w......."]
    arm = "nnnnsssssssv"; arm_o = "...........g"
    leg = "nnnnnnnnnnkk"; leg_o = "....w...w..."
    s = make("moonblade", m, True, "shizu", ("#27306b", "#7882d8", "#3a3f5e", "#aeb2cc"), bf, bb, of, ob, arm, arm_o, leg, leg_o, "n"); return add(s, True)

def tidecaller():      # SR caster: sea-teal hair, long sea-blue coat open over a white tunic, shell-gold clasp. Head hinata.
    m = {"s": SK, "h": ramp("#3b9fa8", 1.0), "n": ramp("#2b5f9a", 1.1), "w": ramp("#e8eef0", .8), "g": ramp("#e0b25a"), "k": ramp("#1f3555", 1.2), "c": ramp("#58c7c0", 1.0)}
    bf = ["wwwwwwww", "wwwwwwww", "wwwwwwww", "wwwwwwww", "wwwwwwww", "wwwwwwww", "kkkkkkkk", "kkkgkkkk", "nnnnnnnn", "nnnnnnnn", "nnnnnnnn", "nnnnnnnn"]
    bb = ["nnnnnnnn"] * 12
    of = ["nngwwgnn", "nn.ww.nn", "nn.ww.nn", "nn.cc.nn", "nn....nn", "nn....nn", "nnkkkknn", "nnnnnnnn", "nn....nn", "nnn..nnn", "nnn..nnn", "cnn..nnc"]
    ob = ["nnnnnnnn"] * 7 + ["nnnnnnnn", "nnnnnnnn", "nnnnnnnn", "nnnnnnnn", "cnnnnnnc"]
    arm = "nnnnnnnnnnww"; arm_o = "nnnnnnnnnncw"
    leg = "kkkkkkkkkkkk"; leg_o = "...........c"
    return add(make("tidecaller", m, False, "hinata", ("#1d5a74", "#5ed0d8", "#1c4350", "#9fb4bd"), bf, bb, of, ob, arm, arm_o, leg, leg_o, "n"), False)

def cinder_sage():     # SSR caster: ember-red hair, charred black robe with glowing ember cracks, tall collar. Head folgen.
    m = {"s": SK, "h": ramp("#d2492a", 1.1), "b": ramp("#2a2428", 1.1), "B": ramp("#3e343a", 1.0), "e": ramp("#ff8a2a", 1.0), "r": ramp("#a8321e", 1.1), "g": ramp("#c9a447"), "k": ramp("#18141a", 1.2)}
    bf = ["bbbbbbbb", "bbbebbbb", "bbbbbbbb", "bbbbbbeb", "bbbbbbbb", "rrrrrrrr", "rrregrrr", "bbbbbbbb", "bbebbbbb", "bbbbbbbb", "bbbbbebb", "bbbbbbbb"]
    bb = ["bbbbbbbb", "bbbbbbbb", "bbbbebbb", "bbbbbbbb", "bbbebbbb", "rrrrrrrr", "rrrrrrrr", "bbbbbbbb", "bbbbbbbb", "bbbbbbbb", "bbbbbbbb", "bbbbbbbb"]
    of = ["BBBBBBBB", "BB....BB", "BB....BB", "BBg..gBB", "BB....BB", "........", "........", "BB....BB", "BBB..BBB", "BBB..BBB", "BBB..BBB", "eBBBBBBe"]
    ob = ["BBBBBBBB", "BBBBBBBB", "BBBBBBBB", "........", "........", "........", "........", "BBBBBBBB", "BBBBBBBB", "BBBBBBBB", "BBBBBBBB", "eBBBBBBe"]
    arm = "bbbbbbbbbbrr"; arm_o = "BBBBBBBBBBge"
    leg = "kkkkkkkkkkkk"; leg_o = "...........r"
    return add(make("cinder_sage", m, False, "folgen", ("#7a1f10", "#ff9a3a", "#5a1608", "#c6b0a8"), bf, bb, of, ob, arm, arm_o, leg, leg_o, "b"), False)

def gale_lancer():     # SSR fighter: wind-teal hair, light green-and-white tunic, one feathered pauldron, leather belt, tall boots. Head asta.
    m = {"s": TAN, "h": ramp("#3fb59a", 1.0), "n": ramp("#3d8a64", 1.1), "w": ramp("#e8f0e6", .8), "l": ramp("#7a5230", 1.1), "g": ramp("#d9c04a"), "k": ramp("#2a3a34", 1.2), "t": ramp("#c9d7cf", .9)}
    bf = ["wwwwwwww", "wwwwwwww", "wnwwwwnw", "nnwwwwnn", "nnwwwwnn", "nnnnnnnn", "llllllll", "llllgllll"[:8], "nnnnnnnn", "nnnnnnnn", "nnnnnnnn", "nnnnnnnn"]
    bb = ["wwwwwwww", "wwwwwwww", "wwwwwwww", "nnnnnnnn", "nnnnnnnn", "nnnnnnnn", "llllllll", "llllllll", "nnnnnnnn", "nnnnnnnn", "nnnnnnnn", "nnnnnnnn"]
    of = ["tttt....", "tgtt....", "t.tt....", "........", "........", "........", "........", "ll....ll", "wwww....", "ww......", "ww......", "w......."]
    ob = ["........"] * 7 + ["llllllll", "wwwwwwww", "wwwwwwww", "ww......", "w......."]
    arm = "wwwwnnnnnnkk"; arm_o = "ttt.........".replace(".", ".")[:12]
    leg = "nnnnnnnnllkk"; leg_o = "........ggll"[:12]
    return add(make("gale_lancer", m, False, "asta", ("#1f6a56", "#6fe0b8", "#2a3c34", "#a9b9b0"), bf, bb, of, ob, arm, arm_o, leg, leg_o, "w"), False)

def aurora_maid():     # SSR support: aurora-violet hair, black dress, white apron + collar + headband, gold bow, slim. Head charlotte.
    m = {"s": SK, "h": ramp("#8a6ad8", 1.0), "b": ramp("#2a2438", 1.1), "w": ramp("#f0eef6", .8), "g": ramp("#e0b25a"), "k": ramp("#17131f", 1.2), "v": ramp("#58d0c0", 1.0)}
    bf = ["wwbbbbww", "bwwbbwwb", "bbwwwwbb", "bbwwwwbb", "bbwwwwbb", "bbwwwwbb", "gggggggg", "bbbbbbbb", "bbbbbbbb", "bbbbbbbb", "bbbbbbbb", "bbbbbbbb"]
    bb = ["bbbbbbbb", "bbbbbbbb", "bbbbbbbb", "bbbbbbbb", "bbbbbbbb", "bbbbbbbb", "gggggggg", "bbbbbbbb", "bbbbbbbb", "bbbbbbbb", "bbbbbbbb", "bbbbbbbb"]
    of = ["wwwwwwww", "w.w..w.w", "........", "........", "........", "........", "gggggggg", "wwwwwwww", "wwwwwwww", "wwvwwvww", "wwwwwwww", "wwwwwwww"]
    ob = ["........", "........", "........", "........", "........", "........", "gggggggg", "bbbbbbbb", "bbbbbbbb", "bbbbbbbb", "bbbbbbbb", "wwwwwwww"]
    arm = "bbbbbbbbbbww"; arm_o = "...........w"
    leg = "bbbbbbbbbbkk"; leg_o = "wwww........"
    return add(make("aurora_maid", m, True, "charlotte", ("#4a2f9a", "#a98cf0", "#3a2a63", "#b4b0cc"), bf, bb, of, ob, arm, arm_o, leg, leg_o, "w"), True)

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    cells = []
    for f in (stonehide, moonblade, tidecaller, cinder_sage, gale_lancer, aurora_maid):
        s = f(); q = skin_quads(s.img, s.slim); cells.append(turnaround(q, 9, yaws=(0, 35, 90, 180)))
    W = max(c.width for c in cells); H = cells[0].height
    sheet = Image.new("RGB", (W * 2, H * 3), (44, 48, 60))
    for i, c in enumerate(cells): sheet.paste(c, ((i % 2) * W, (i // 2) * H))
    sheet.save(os.path.join(OUT, "group1_after.png")); print("ok", sheet.size)
