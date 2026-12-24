"""Class outfits, the last two of group 3: warlock and artificer. Own designs; each has its own outline. For the owner's yes, not in the mod yet."""
import os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
from make_classes3 import *

def warlock(s):
    """a long coat with a flared collar, the patron's eye on brow and chest, one arm given away in the pact, shadow tendrils from the back, a chained book"""
    s.mats["g"] = glow("#4a5a0a", "#8aa81a", "#c8e03a", "#ecf78a", "#ffffe0"); s.mats["x"] = ramp("#17121c", 1.5); s.mats["w"] = ramp("#d8d0b8", 1.1)
    torso(s, [BODY("c")] * 9 + [BODY("n")] * 3, ["mmmm|mma..amm|mmmm|mmmmmmmm", "mmmm|mma..amm|mmmm|mmmmmmmm", "mmmm|mmaggamm|mmmm|mmmggmmm", "mmmm|magxxgam|mmmm|mmgxxgmm", "mmmm|magxxgam|mmmm|mmgxxgmm", "mmmm|mmaggamm|mmmm|mmmggmmm", "mmmm|mma..amm|mmmm|mmmmmmmm", "bbbb|bbbaabbb|bbbb|bbbbbbbb", BODY("a"), "mmmm|mma..amm|mmmm|mmmmmmmm", "mmmm|mma..amm|mmmm|mmmmmmmm", "mmmm|mma..amm|mmmm|mmmmmmmm"], ["mmmmmmmm"] * 3 + ["mm....mm"])
    arm(s, "arm_r", SLEEVE, [FULL("m")] * 8 + [FULL("a"), FULL("m"), FULL("a"), NL])
    arm(s, "arm_l", [SK(), R4("ssss", "sssx", "ssss", "xsss"), R4("sxss", "xsxs", "ssxs", "ssxx"), R4("xxsx", "xgxx", "sxxs", "xsxx")] + [R4("xxgx", "xxxx", "xgxx", "xxxx"), FULL("x"), R4("xgxx", "xxgx", "xxxx", "xxxg"), FULL("x"), R4("xxxx", "gxxx", "xxgx", "xxxx"), FULL("x"), R4("xgxg", "gxgx", "xgxg", "gxgx"), FULL("x")], [FULL("m"), R4("m.mm", "mm.m", "m.mm", "mm.m")] + [NL] * 10)
    legs(s, [FULL("n")] * 6 + [FULL("b")] * 6, [NL] * 5 + [FULL("a"), NL, R4("....", ".aa.", "....", "....")] + [NL] * 4); a = Armour(s.mats, 128)
    # brow band with one open eye and two short curled horns
    a.box(H, [-4, 29.2, -4], [8, 1, 8], {f: ["a" * 8] for f in ("front", "back", "left", "right")}, .65, **J)
    a.box(H, [-2, 28.8, -5.4], [4, 3, 1], {"front": [".gg.", "gxxg", ".gg."], "back": [".gg.", "gggg", ".gg."], "top": ["gggg"], "left": ["g"] * 3, "right": ["g"] * 3}, 0, **J)
    for sx in (1, -1):                                                                     # ram horns: back, down and round to the front
        for x, y, z, w, h, d in ((4.6, 30, -2, 1, 2, 2), (5, 31, -1, 1, 2, 3), (5.4, 29, 1, 1, 3, 2), (5.8, 28, -.6, 1, 1, 3), (6, 28.6, -1.6, 1, 1, 1)): a.box(H, [x if sx > 0 else -x - w, y, z], [w, h, d], "w", 0, **J)
    # high collar, open in front, gold inside
    a.box(B, [-5, 22.6, 3], [10, 5, 1], {"back": ["m" * 10] * 5, "front": ["a" * 10] * 5, "top": ["a" * 10], "left": ["m"] * 5, "right": ["m"] * 5}, 0, [-16, 0, 0], [0, 23, 3], **J)
    for x in (1, -1): X = 4.4 if x > 0 else -5.4; r = ["...am", "..amm", ".ammm", "ammmm", "mmmmm"]; q = [k[::-1] for k in r]; a.box(B, [X, 22.6, -1.4], [1, 5, 5], {"left": r, "right": q}, 0, [0, 0, -16 * x], [X + .5, 23, 0], **J)
    # tendrils: out low from the back, up beside the arms, a lit tip that bends in
    a.mats["v"] = ramp("#4a2f6e", 1.3)
    for sx in (1, -1):
        up = 0 if sx > 0 else 3
        for k, (x, y, z, w, h, d) in enumerate(((.6, 14, 2.4, 2, 2, 3), (2, 13, 4.6, 4, 2, 2), (5.6, 12.4, 4.8, 4, 2, 2), (9, 13, 4.8, 2, 4, 2), (9.8, 16.6, 5, 1, 4, 1), (9, 20.2, 5, 1, 2, 1), (8.2, 21.8, 5, 1, 1, 1))):
            f = lambda w, h: ["".join("g" if k in (2, 3) and i == j == 1 else "v" for i in range(w)) for j in range(h)]
            a.box(B, [x if sx > 0 else -x - w, y + up, z], [w, h, d], "g" if k == 6 else {"front": f(w, h), "back": f(w, h), "left": f(d, h), "right": f(d, h), "top": ["v" * w] * d, "bottom": ["v" * w] * d}, 0, **J)
    # the book on its chain
    a.box(RL, [-6.4, 5.6, -2], [2, 5, 4], {"right": ["bbbb", "bggb", "gxxg", "bggb", "bbbb"], "left": ["bbbb"] * 5, "front": ["bw"] * 5, "back": ["bb"] * 5, "top": ["bw"] * 4, "bottom": ["bw"] * 4}, 0, [0, 0, -7], [-4, 12, 0], **J)
    for x, y in ((-5.2, 11.6), (-3.8, 11), (-2.4, 11.4)): a.box(RL, [x, y - .4, -3], [1, 1, 1], "a", -.1, **J)
    a.box(RA, [-8.8, 12.9, -2.8], [5, 4, 6], {f: hem(w, 4, "m", "a") for f, w in (("front", 5), ("back", 5), ("left", 6), ("right", 6))}, .05, **J)
    skirt(a, "m", "a", 10, 12.2, 9); return a

def artificer(s):
    """goggles, a leather apron full of tools, one brass glove, a small boiler on the back with a lamp on a bent arm"""
    s.mats["l"] = ramp("#7a4a2a", 1.2); s.mats["i"] = ramp("#9aa0b0", 1.2); s.mats["o"] = ramp("#c88a3a", 1.2); s.mats["g"] = glow("#0f5a6a", "#1f9ab0", "#5ae0ea", "#b4faff", "#ffffff")
    torso(s, [BODY("c")] * 9 + [BODY("n")] * 3, ["mmmm|mm.cc.mm|mmmm|mlmmmmlm", "mmmm|mlm..mlm|mmmm|mlmmmmlm", "mmmm|mllllllm|mmmm|mmlmmlmm", "mmmm|mlllll" + "lm|mmmm|mmmllmmm", "mmmm|mlolloim|mmmm|mmlmmlmm", "mmmm|mlllll" + "im|mmmm|mlmmmmlm", "mmmm|mllllllm|mmmm|mmmmmmmm", "bbbb|bbooobbb|bbbb|bbbbbbbb", "bbbb|bbbbbbbb|bbbb|bbbbbbbb", "mmmm|llllllll|mmmm|mmmmmmmm", "aaaa|llllllll|aaaa|aaaaaaaa", NB], ["mlmmmmlm"] * 4)
    arm(s, "arm_r", [FULL("c")] * 5 + [SK()] + [FULL("o"), R4("ooio", "oiio", "ooio", "oiio"), FULL("o"), R4("oioo", "oggo", "oioo", "oooo"), FULL("o"), FULL("l")], [FULL("m")] * 4 + [FULL("a")] + [NL] * 7)
    arm(s, "arm_l", [FULL("c")] * 5 + [SK()] * 3 + [FULL("l")] * 4, [FULL("m")] * 4 + [FULL("a")] + [NL] * 2 + [FULL("l")] + [NL] * 4)
    legs(s, [FULL("n")] * 7 + [FULL("b")] * 5, [NL] * 3 + [R4("....", ".ll.", "....", "...."), R4("....", ".ll.", "....", "....")] + [NL] * 2 + [FULL("l"), R4("bbbb", "boob", "bbbb", "bbbb")] + [NL] * 3); a = Armour(s.mats, 128)
    # goggles pushed up on the brow
    a.box(H, [-4, 29.2, -4], [8, 1, 8], {f: ["l" * 8] for f in ("front", "back", "left", "right")}, .65, **J)
    for x in (-3.6, .6): a.box(H, [x, 28.7, -5.8], [3, 3, 2], {"front": ["ooo", "ogo", "ooo"], "back": ["ooo"] * 3, "left": ["oo"] * 3, "right": ["oo"] * 3, "top": ["ooo"] * 2, "bottom": ["ooo"] * 2}, 0, **J); a.box(H, [x + .5, 29.2, -6], [2, 2, 1], "g", 0, **J)
    a.box(H, [-.6, 29.6, -5.2], [1, 1, 1], "o", 0, **J)
    # apron: the bib is painted, one half of the skirt on each leg
    for A, x in ((RL, -4.4), (LL, .1)): a.box(A, [x, 3.6, -3.2], [4 if x < 0 else 4, 9, 1], {"front": ["llll"] * 3 + (["llll", "laal", "laal", "laal"] if x < 0 else ["llll"] * 4) + ["llll", "bbbb"], "back": ["llll"] * 9, "left": ["l"] * 9, "right": ["l"] * 9}, 0, [-6, 0, 0], [x + 2, 12.2, -2.4], **J)
    for x, m, h in ((-3.6, "i", 3), (-2.2, "o", 2)): a.box(RL, [x, 8.2, -4], [1, h, 1], m, -.15, [-6, 0, 0], [-2, 12.2, -2.4], **J)
    # belt pouches, a hammer in its loop
    for x in (-4.6, 2.6): a.box(B, [x, 11.4, -3.2], [2, 3, 1], {"front": ["ll", "oo", "ll"], "top": ["ll"], "bottom": ["ll"], "left": ["l"] * 3, "right": ["l"] * 3}, 0, **J)
    a.box(LL, [4.8, 6, -.5], [1, 6, 1], "l", 0, [8, 0, 0], [5, 12, 0], **J); a.box(LL, [4.3, 10.6, -2], [2, 2, 4], "i", 0, [8, 0, 0], [5, 12, 0], **J)
    # brass cuff, no wider than a sleeve
    a.box(RA, [-8, 16.4, -2], [4, 2, 4], ring((4, 4, 4, 4), 2, "o", "i"), .45, **J); a.box(RA, [-8.9, 14, -1], [1, 2, 2], "g", -.1, **J)
    # boiler, bands, gauge, a gear, two pipes
    a.box(B, [-3, 12.6, 2.4], [6, 9, 3], {f: [("o" * w) if j in (0, 4, 8) else ("m" * w) for j in range(9)] for f, w in (("front", 6), ("back", 6), ("left", 3), ("right", 3))} | {"top": ["oooooo"] * 3, "bottom": ["oooooo"] * 3}, 0, **J)
    a.box(B, [-2.4, 17.4, 5], [3, 3, 1], {"back": ["iii", "igi", "iii"], "left": ["i"] * 3, "right": ["i"] * 3, "top": ["iii"], "bottom": ["iii"]}, 0, **J)
    a.box(B, [-.4, 12.8, 5.2], [3, 3, 1], "a", 0, **J)
    for x, y in ((.6, 15.8), (.6, 11.8), (2.6, 13.8), (-1.4, 13.8)): a.box(B, [x, y, 5.2], [1, 1, 1], "a", 0, **J)                      # its teeth
    a.box(B, [.6, 13.8, 5.6], [1, 1, 1], "i", 0, **J)
    for x, h in ((-2.6, 4), (-1.2, 3)): a.box(B, [x, 21.4, 3.6], [1, h, 1], "o", 0, **J); a.box(B, [x, 21.4 + h, 3.6], [1, 1, 1], "i", .15, **J)
    # lamp on a bent arm over the left shoulder
    a.box(B, [2, 21.4, 3.4], [1, 5, 1], "i", 0, **J); a.box(B, [2, 26, 3.4], [5, 1, 1], "i", 0, **J); a.box(B, [6.4, 26, -.6], [1, 1, 5], "i", 0, **J)
    a.box(B, [5.9, 24.8, -2.4], [2, 2, 2], {"front": ["gg", "gg"], "back": ["oo"] * 2, "left": ["og"] * 2, "right": ["go"] * 2, "top": ["oo"] * 2, "bottom": ["gg"] * 2}, 0, **J); a.box(B, [5.9, 26.8, -2.4], [2, 1, 2], "o", .2, **J)
    skirt(a, "m", "a", 5, 12.2, 8); return a

GROUP4 = [("Warlock", warlock, ("#4a1a2a", "#2a2028", "#b8863a", "#221c24", "#1f1a20"), "hinata", "#2b2a35", "#8aa81a"), ("Artificer", artificer, ("#3f5470", "#e2d8c0", "#c86a2c", "#4a4038", "#4a3020"), "asta", "#8a5a34", "#1f9ab0")]
if __name__ == "__main__": sheet(GROUP4, os.path.join(D, "sheet_classes4.png"))
