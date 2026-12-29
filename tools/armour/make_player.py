"""A plain player for the armour pictures: blue shirt, grey trousers, brown hair. Painted here, not a vanilla skin."""
import os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(D, "..", "..", "npc_skin_guide", "tools"))
from skin_kit import *; from heads import paint_head
HUMAN = ["#b9806f", "#d9a78c", "#f1cbab", "#fbe0c6", "#fff0dc"]
def player(plain=True, bare=False):
    s = Skin({"s": HUMAN, "h": ramp("#6a4630", .95), "c": ramp("#3f7f8f"), "n": ramp("#4a4f66"), "b": ramp("#55504c")}); paint_head(s, "folgen", "#1f4f8a", "#5b9ad9", "#33303c", "#b4b6c6")
    row = lambda c: f"{c*4}|{c*4}|{c*4}|{c*4}"; t = "s" if bare else "c"; n = "s" if bare else "n"
    s.strip("body", [f"{t*4}|{t*8}|{t*4}|{t*8}"] * 12, seed=1); s.cap("body", "top", [t * 8] * 4); s.cap("body", "bottom", [n * 8] * 4)
    s.strip("arm_r", [row(t)] * 4 + [row("s")] * 8, seed=2); s.cap("arm_r", "top", [t * 4] * 4); s.cap("arm_r", "bottom", ["ssss"] * 4)
    s.strip("leg_r", [row(n)] * 10 + [row("s" if bare else "b")] * 2, seed=3); s.cap("leg_r", "top", [n * 4] * 4); s.cap("leg_r", "bottom", [("s" if bare else "b") * 4] * 4)
    return s.img
