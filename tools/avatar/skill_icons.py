"""The icons of Creator of Avatars and God of Avatars, drawn with the shared icon kit of the follower icons (scripted pixel art, our own drawings).
usage: python tools/avatar/skill_icons.py <out folder> [--mod]     --mod also writes them into the mod's textures"""
import os, sys; sys.dont_write_bytecode = True
ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..")); sys.path.insert(0, os.path.join(ROOT, "docs/owner/art/follower_rework/icons/_kit"))
from icon_kit import *

TEAL, ORANGE, VIOLET, GREEN, PINK = (64, 232, 210), (255, 158, 66), (178, 108, 255), (128, 232, 86), (255, 104, 168)
SOULS = (TEAL, ORANGE, VIOLET, GREEN, PINK)
SKIN, HAIR, COAT = (240, 196, 160), (58, 52, 92), (44, 66, 122)
BODY = {"H": HAIR, "L": (112, 108, 168), "D": (34, 28, 60), "S": SKIN, "s": (200, 140, 118), "E": TEAL, "W": W, "C": COAT, "c": (28, 40, 82), "T": (228, 70, 84), "t": (164, 38, 62), "g": GOLD, "k": (40, 34, 52)}
AVATAR = ["...LLHHHHH..",
          "..LLHHHHHHD.",
          ".LLHHHHHHHHD",
          ".LHHDHHDHHHD",
          ".HHDSHDSHDHD",
          ".HDWESSWESDD",
          ".DSEESSEESsD",
          "..SSSSSSSSs.",
          "..tTTTTTTTt.",
          ".CCgTTTTgCc.",
          ".CCCgCCgCcc.",
          ".SCCCggCCcs.",
          "...CCggCcc..",
          "...kk...kk.."]
GHOST = [".llx.", "lxxxx", "xoxox", "xxxxx", ".lxx.", "lxxxx", ".xxx.", ".x.x."]


HANDS = ["WW....................WW",
         "Www..WW........WW..wwW",
         "WwwK.Www......wwW.KwwW",
         ".WwwKWwwK....KwwWKwwW.",
         ".WwwwKwwwK..KwwwKwwwW.",
         "..WwwwwwwwKKwwwwwwwW..",
         "..gGGwwwwwKKwwwwwGGy..",
         "...gGGGwwwKKwwwGGGy...",
         "....BgGGGGKKGGGGyB....",
         "....BBBgGGKKGGyBBB...."]
HANDS = [r.replace(".", " ").center(24).replace(" ", ".")[:24] for r in HANDS]


def hands(s, y): px(s.im, HANDS, 4, y, {"W": (244, 255, 255), "w": (132, 226, 236), "K": (22, 62, 104), "g": (255, 236, 160), "G": GOLD, "y": (204, 130, 40), "B": (44, 66, 140)})   # the maker's gauntlets: fingers of light, gold cuffs


def ghost(s, x, y, c, k):                                 # another avatar still asleep: a small shape of its colour, only the eyes are awake
    px(s.im, GHOST, x, y, {"x": mix(dim(c, .55), c, .25 + .35 * k), "o": mix(c, W, .5 + .5 * k), "l": mix(c, W, .15)})


def creator(f):
    """0-5 the avatar floats finished over the maker's hands, its eyes shine; 6-8 it comes undone into a net of light; 9-14 light rises out of the hands and it becomes real from feet to head; 15 it wakes"""
    s = Scene("Unique", TEAL, f, "rays", sky=(30, 110, 190)); have = 1 if f <= 5 else 1 - ease(span(f, 5, 8)) if f <= 8 else ease(span(f, 8, 15)); work = sin(pi * span(f, 6, 15)); bob = (0, 0, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1)[f]
    x, y = 10, 6 - bob; edge = round(len(AVATAR) * (1 - have)); eyes = f in (15, 0, 1, 2)
    s.e.polygon([(9, 24), (22, 24), (25, 4), (6, 4)], fill=tuple(int(v * (.35 + .65 * work)) for v in (8, 58, 66))); s.bake()
    k = .5 + .5 * sin(tau * s.t); ghost(s, 4, 8 + round(k), ORANGE, k); ghost(s, 23, 9 - round(k), VIOLET, 1 - k)              # the next two wait their turn
    col = dict(BODY)
    if eyes: col["E"] = W if f == 15 else mix(TEAL, W, .35)
    full = Image.new("RGBA", (32, 32)); px(full, AVATAR, x, y, col); body = {(x + i, y + j) for j, r in enumerate(AVATAR) for i, ch in enumerate(r) if ch != "."}
    for j in range(32):
        for i in range(32):
            c = full.getpixel((i, j))
            if not c[3]: continue
            if edge == 0 or j - y >= edge: s.im.putpixel((i, j), c)
            elif (i, j) not in body: s.im.putpixel((i, j), mix(TEAL, W, .25) + (255,))                                         # the net: bright outline, threads inside
            else: s.im.putpixel((i, j), (mix(TEAL, W, .6) if (i + j) % 4 == 0 or (i - j) % 4 == 0 else (12, 78, 100)) + (255,))
    if 0 < edge < 14: [s.im.putpixel((i, y + edge), W + (255,)) for i in range(x - 1, x + 13)]; s.e.rectangle((x - 2, y + edge - 1, x + 13, y + edge + 1), fill=(10, 70, 70))
    if eyes: [s.e.rectangle((ex, y + 5, ex + 1, y + 6), fill=(20, 110, 100) if f == 15 else (6, 50, 46)) for ex in (x + 3, x + 7)]
    s.bake(); hands(s, 18 - (work > .6))
    if work > .15:                                        # threads of light climb from the fingertips
        for q, x0, x1, c in ((0, 6, 12, TEAL), (.33, 10, 11, W), (.6, 21, 20, W), (.8, 25, 19, TEAL)): u = (s.t * 3 + q) % 1; a, b = (x0 + (x1 - x0) * u, 21 - 9 * u), (x0 + (x1 - x0) * min(1, u + .3), 21 - 9 * min(1, u + .3)); s.e.line(a + b, fill=mix(c, W, .3))
    if f == 15: s.e.ellipse((7, 2, 24, 21), outline=(70, 200, 180))
    return s.done()


HAIRW, FACE = (240, 236, 255), (244, 206, 178)
GODFACE = ["....LLHHHH....",
           "..LLHHHHHHHD..",
           ".LLHHHHHHHHHD.",
           ".LHHLHHHHDHHD.",
           "LHHLHHDHHHDHHD",
           "LHHLHDSHDSHDHD",
           "LHLHDSSDSSSDHD",
           "LHKKDSSSSDKKHD",
           "LHSSKKSSKKSsHD",
           "LHSEEeSSeEEsHD",
           "LHHSEESSEESHHD",
           "LHHSSSSSSSsHHD",
           "LHHDSSSssSDHHD",
           "LH..DSMMsD..HD",
           "LH....SS....HD"]
CROWN = [".....gY.....",
         "g....gY....y",
         "gY..gYYy..yy",
         "gYYgYYYYyyyy",
         "gYYYYPPYYyyy",
         "gTYYOYYNYYVy"]
SOUL = [".lx.", "lxxx", "oxox", ".xx."]


def god(f):
    """the five souls circle the maker on a gold halo; 0-7 the eyes burn, 8-9 shut, 10-11 they open white and a ring of light bursts outward to 15"""
    s = Scene("Ultimate", VIOLET, f, "rays", sky=(110, 40, 210)); cx, cy = 15.5, 14.5; shut = f in (8, 9); u = span(f, 10, 15) if f >= 10 else None; glow = f in (10, 11)
    p = Pen(); p.oval(cx, cy, 11.8, (96, 34, 190)); s.put(p, False); p = Pen()                        # the halo: a violet sun with turning rays inside a gold ring
    for i in range(12): a = tau * (i + s.t) / 12; q = lambda b, r: (cx + sin(b) * r, cy - cos(b) * r); p.poly([q(a - .13, 11.4), (cx, cy), q(a + .13, 11.4)], (178, 84, 255))
    s.put(p, False); p = Pen(); ring(p, cx, cy, 11.2, 11.2, GOLD, 1.6); s.put(p, False)
    if u is not None: r = 7 + 9 * u; s.e.ellipse((cx - r, cy - r, cx + r, cy + r), outline=tuple(int(v * (1 - u) * .7) for v in (255, 200, 255)), width=2)
    s.bake()
    for i, c in enumerate(SOULS):                         # the five souls, on the halo, behind the head
        a = tau * (i / 5 + s.t); X, Y = round(cx + 10.8 * sin(a)), round(cy + .5 - 10.4 * cos(a))
        px(s.im, SOUL, X - 2, Y - 2, {"l": lit(c, .5), "x": c, "o": W})
    w = .8 * sin(tau * s.t); p = Pen()                    # long white hair over a violet robe with gold hems
    p.poly([(9, 22), (22, 22), (28.5, 26), (29, 30), (2, 30), (2.5, 26)], (92, 46, 184)); p.poly([(16, 22), (22, 22), (28.5, 26), (29, 30), (16, 30)], (60, 28, 128)); p.line([(10, 22.4), (15.6, 28.4), (21, 22.4)], GOLD, 1.7); s.put(p); p = Pen()
    for q in (-1, 1): p.poly([(15.5 + q * 3, 11), (15.5 + q * 7.2, 11), (15.5 + q * 8 + w, 20), (15.5 + q * 9.4 + w, 28.6), (15.5 + q * 5.6 + w * .5, 27), (15.5 + q * 4, 22)], (226, 222, 255) if q < 0 else (184, 172, 232))
    s.put(p)
    col = {"H": (226, 222, 255), "L": W, "D": (158, 142, 216), "S": FACE, "s": (214, 158, 150), "K": (70, 40, 104), "E": (255, 206, 60), "e": W, "M": (150, 62, 84)}; rows = GODFACE
    if shut: rows = rows[:9] + ["LHSKKKSSKKKsHD", "LHHSSSSSSSSHHD"] + rows[11:]
    if glow: col.update(E=W)
    px(s.im, rows, 9, 9, col, False); px(s.im, CROWN, 10, 5, {"Y": GOLD, "y": (206, 130, 40), "g": (255, 242, 180), "T": TEAL, "O": ORANGE, "V": VIOLET, "N": GREEN, "P": PINK})
    if not shut: [s.e.rectangle(b, fill=(150, 100, 30) if glow else (40, 22, 0)) for b in ((12, 18, 14, 19), (17, 18, 19, 19))]; glow and [s.e.line(b, fill=(130, 90, 40)) for b in ((8, 17, 11, 18), (20, 18, 23, 17))]
    s.bake()
    return s.done()


if __name__ == "__main__":
    out = sys.argv[1]; fr = {i: save(out, i, k, d) for i, k, d in (("creator_of_avatars", "Unique", creator), ("god_of_avatars", "Ultimate", god))}
    sh = Image.new("RGB", (8 * 200, 4 * 200 + 90), (38, 38, 46))
    for r, a in enumerate(fr.values()):
        for i, x in enumerate(a): sh.paste(x.resize((192, 192), 0), (i % 8 * 200 + 4, (r * 2 + i // 8) * 200 + 4))
        for i, z in enumerate((64, 32, 24, 16)): sh.paste(a[0].resize((z, z), 0 if z >= 32 else Image.LANCZOS), (20 + r * 500 + i * 90, 810))
    sh.save(os.path.join(out, "frames.png"))
    if "--mod" in sys.argv:
        import shutil
        for i, a in fr.items():
            a[0].save(os.path.join(MOD_ICONS, i + ".png"), optimize=True)
            for e in (".png", ".png.mcmeta"): shutil.copy(os.path.join(out, i + e), os.path.join(MOD_ICONS, "extra", i + "_anim" + e))
