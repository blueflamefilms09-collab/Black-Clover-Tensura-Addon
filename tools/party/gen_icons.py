"""Party, Summoner and Summoner of Beginnings skill icons: a bust of the hero (as the My Hero Academia icons do) in front of a motif that belongs to that one skill.
Painted with the follower-kit painter (tools/kit_icons/forge.py). The looks are our own designs: the wikis give none.
  python tools/party/gen_icons.py                 preview only: docs/previews/party_icons.png (old left, new right)
  python tools/party/gen_icons.py --apply         also writes textures/skill/<id>.png (after the owner's yes)
"""
import math, os, sys
from PIL import Image, ImageDraw

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
sys.path.insert(0, os.path.join(ROOT, "tools", "kit_icons"))
import forge as F                                   # noqa: E402
from motifs import crescent, star, ring             # noqa: E402

TEX = os.path.join(ROOT, "src/main/resources/assets/anime_multiverse/textures/skill")
W, GOLD, STEEL, DARK, WOOD = 0xF4F6FF, 0xFFCB45, 0xB9C6DA, 0x2A2430, 0x8A5A30
FIRE, EMB, ICE, BOLT, WIND, VIO, WATER, LEAF, BLOOD = 0xFF6A20, 0xFFC040, 0x9FE4FF, 0xFFF060, 0x8EF0B0, 0xA060F0, 0x40B8F0, 0x5CD870, 0xD82838


def c(v):
    return F.hexrgb(v)


def P(pts, col): return ("poly", pts, c(col))
def C(x, y, r, col): return ("circle", x, y, r, c(col))
def R(a, b, d, e, col): return ("rect", a, b, d, e, c(col))
def L(a, b, d, e, w, col): return ("line", a, b, d, e, w, c(col))
def A(x, y, r, a0, a1, w, col): return ("arc", x, y, r, a0, a1, w, c(col))
def S(x, y, r, col, n=4): return P(star(x, y, r, r * .35, n), col)


# ------------------------------------------------------------------------------------------------ the people: skin, hair, style, eyes, cloth
HEROES = {
    "allen":     (0xF2C8A0, 0x2C2A3A, "short",  0x60D0FF, 0x34406A),
    "krena":     (0xF6D0B0, 0xF08A8A, "tails",  0xE04860, 0xD8DCE8),
    "dogora":    (0xD89C70, 0x8A3A1C, "crop",   0xFFB030, 0x5A3A2A),
    "cecile":    (0xF8D6BA, 0xB070E8, "long",   0x40E0D0, 0x6A2850),
    "keel":      (0xF4CCA4, 0xE8D070, "short",  0x4890F0, 0xE8E4D0),
    "sophie":    (0xFADCC4, 0xC8F0B8, "elf",    0x30C060, 0x2E7A4A),
    "formar":    (0xF0C8A4, 0xE0E4F0, "elf",    0x6080F0, 0x3A5A3A),
    "merle":     (0xE8B088, 0xD05028, "buns",   0x40C8F0, 0x7C6650),
    "luke":      (0xE4B490, 0x586878, "crop",   0xC060F0, 0x3A2A4A),
    "rosalina":  (0xF8D0C0, 0x30B8C8, "long",   0xF070B0, 0x2A6A90),
    "igunomas":  (0x8AC0B0, 0x1E5A78, "fin",    0xFFD040, 0x24445A),
    "shia":      (0xE0A878, 0xF0A030, "beast",  0x70E040, 0x8A2A2A),
}


def bust(name, cx=16, cy=19):
    skin, hair, style, eye, cloth = HEROES[name]
    hd = F.shade(c(hair), .7)
    hd = (hd[0] << 16) | (hd[1] << 8) | hd[2]
    o = []
    if style == "long":   o.append(P([(cx - 8, cy - 4), (cx + 8, cy - 4), (cx + 10, cy + 10), (cx - 10, cy + 10)], hd))
    if style == "tails":  o += [P([(cx - 7, cy - 4), (cx - 12, cy + 1), (cx - 11, cy + 9), (cx - 6, cy + 2)], hair), P([(cx + 7, cy - 4), (cx + 12, cy + 1), (cx + 11, cy + 9), (cx + 6, cy + 2)], hair)]
    if style == "buns":   o += [C(cx - 7, cy - 6, 3.4, hair), C(cx + 7, cy - 6, 3.4, hair)]
    if style == "beast":  o += [P([(cx - 8, cy - 3), (cx - 10, cy - 12), (cx - 3, cy - 6)], hair), P([(cx + 8, cy - 3), (cx + 10, cy - 12), (cx + 3, cy - 6)], hair),
                                P([(cx - 9, cy - 5), (cx + 9, cy - 5), (cx + 11, cy + 8), (cx - 11, cy + 8)], hd)]
    if style == "elf":    o += [P([(cx - 7, cy - 4), (cx + 7, cy - 4), (cx + 8, cy + 10), (cx - 8, cy + 10)], hd),
                                P([(cx - 5, cy - 1), (cx - 12, cy - 4), (cx - 5, cy + 3)], skin), P([(cx + 5, cy - 1), (cx + 12, cy - 4), (cx + 5, cy + 3)], skin)]
    if style == "fin":    o += [P([(cx - 4, cy - 5), (cx, cy - 14), (cx + 4, cy - 5)], hair), P([(cx - 6, cy), (cx - 11, cy - 3), (cx - 9, cy + 5)], hair), P([(cx + 6, cy), (cx + 11, cy - 3), (cx + 9, cy + 5)], hair)]
    o += [P([(cx - 11, 31), (cx - 8, cy + 8), (cx - 3, cy + 6), (cx + 3, cy + 6), (cx + 8, cy + 8), (cx + 11, 31)], cloth),
          P([(cx - 3, cy + 6), (cx + 3, cy + 6), (cx, cy + 10)], skin),
          P([(cx - 6, cy - 4), (cx + 6, cy - 4), (cx + 6, cy + 3), (cx + 2, cy + 7), (cx - 2, cy + 7), (cx - 6, cy + 3)], skin)]
    if style == "crop":   o.append(P([(cx - 7, cy - 2), (cx - 6, cy - 7), (cx - 2, cy - 8), (cx + 1, cy - 10), (cx + 3, cy - 7), (cx + 7, cy - 6), (cx + 7, cy - 2), (cx + 4, cy - 3), (cx - 4, cy - 3)], hair))
    else:                 o.append(P([(cx - 7, cy + 1), (cx - 7, cy - 5), (cx - 3, cy - 8), (cx + 4, cy - 8), (cx + 7, cy - 5), (cx + 7, cy + 1), (cx + 5, cy - 3), (cx + 2, cy - 1), (cx, cy - 4), (cx - 3, cy - 1), (cx - 5, cy - 3)], hair))
    for x in (cx - 4, cx + 2):
        o += [R(x, cy, x + 1.9, cy + .9, DARK), R(x, cy + 1, x + 1.9, cy + 1.9, eye)]
    o.append(R(cx - 1, cy + 4.4, cx + 1, cy + 5, F_dark(skin)))
    return o


def F_dark(v):
    r, g, b = F.shade(c(v), .55)
    return (r << 16) | (g << 8) | b


# ------------------------------------------------------------------------------------------------ one motif per skill, drawn behind the bust
def sword(x0, y0, x1, y1, col=STEEL, hilt=GOLD):
    dx, dy = (x1 - x0), (y1 - y0); n = math.hypot(dx, dy); ux, uy = dx / n, dy / n
    gx, gy = x0 + ux * 5, y0 + uy * 5
    return [L(gx, gy, x1, y1, 2.6, col), L(x0, y0, gx, gy, 1.6, WOOD), L(gx - uy * 3, gy + ux * 3, gx + uy * 3, gy - ux * 3, 1.6, hilt)]


def axe(x, y, s, head=STEEL):
    return [L(x, y + 2 * s, x + 2, y + 26 * s, 2.2, WOOD), P([(x - 1, y), (x - 8 * s, y - 2), (x - 9 * s, y + 9 * s), (x - 1, y + 8 * s)], head), P([(x + 1, y), (x + 8 * s, y - 2), (x + 9 * s, y + 9 * s), (x + 1, y + 8 * s)], head)]


def rays(col, n=8, r=16, w=2.0, cx=16, cy=14):
    return [L(cx, cy, cx + r * math.cos(i * 2 * math.pi / n + .3), cy + r * math.sin(i * 2 * math.pi / n + .3), w, col) for i in range(n)]


def crown(y=5, col=GOLD): return [P([(10, y + 4), (9, y - 2), (13, y + 1), (16, y - 4), (19, y + 1), (23, y - 2), (22, y + 4)], col), C(16, y + 2, 1.2, BLOOD)]
def wing(s, col):  return [P([(16 + s * 4, 18), (16 + s * 15, 3), (16 + s * 14, 11), (16 + s * 16, 13), (16 + s * 13, 17), (16 + s * 15, 20), (16 + s * 7, 23)], col)]
def flame(x, y, h, w, col): return P([(x, y - h), (x + w * .7, y - h * .3), (x + w, y + h * .2), (x + w * .4, y + h * .6), (x - w * .4, y + h * .6), (x - w, y + h * .2), (x - w * .6, y - h * .4), (x - w * .2, y - h * .1)], col)
def note(x, y, col): return [C(x, y, 2.2, col), L(x + 1.6, y, x + 1.6, y - 8, 1.1, col), L(x + 1.6, y - 8, x + 4.5, y - 5.5, 1.4, col)]
def bow(col, x=25): return [A(x - 8, 14, 12, -75, 75, 2.0, col), L(x - 5, 2.5, x - 5, 25.5, .9, W)]
def card(x, y, ang, col, face):
    ca, sa = math.cos(ang), math.sin(ang)
    q = lambda a, b: (x + a * ca - b * sa, y + a * sa + b * ca)
    return [P([q(-3.6, -5.4), q(3.6, -5.4), q(3.6, 5.4), q(-3.6, 5.4)], col), P([q(-2.2, -3.8), q(2.2, -3.8), q(2.2, 3.8), q(-2.2, 3.8)], face), C(*q(0, 0), 1.3, W)]


# id: (hero, tier 0 extra / 1 unique / 2 ultimate, background colour, motif)
SKILLS = {
    "summoner": ("allen", 1, 0x16284A, card(6, 10, -.45, 0xE8EAF6, 0x3A7ACC) + card(26, 10, .45, 0xE8EAF6, 0x3AA860) + [ring(16, 13, 11, 1.2, c(0x60D0FF))]),
    "lord_of_summons": ("allen", 2, 0x241646, rays(0x6A48B0, 12) + card(5, 14, -.8, GOLD, VIO) + card(8, 7, -.4, GOLD, FIRE) + card(16, 5, 0, GOLD, WATER) + card(24, 7, .4, GOLD, LEAF) + card(27, 14, .8, GOLD, BLOOD)),
    "limit_break": ("krena", 0, 0x102A3A, rays(0x80F0FF, 10, 17, 1.6) + [A(7, 24, 5, 200, 20, 1.6, STEEL), A(25, 24, 5, 160, 340, 1.6, STEEL)]),
    "sword_saint": ("krena", 1, 0x16284A, sword(4, 28, 27, 2) + sword(28, 28, 5, 2) + [S(16, 4, 3, W)]),
    "heavenly_rider_emperor": ("krena", 2, 0x3A2408, wing(-1, W) + wing(1, W) + sword(16, 20, 16, 1) + [ring(16, 9, 7, 1.2, c(GOLD))]),
    "full_might": ("dogora", 0, 0x3A1C08, [flame(7, 17, 11, 5, FIRE), flame(25, 17, 11, 5, FIRE), flame(16, 9, 8, 5, EMB)]),
    "berserk_axe": ("dogora", 1, 0x3A0C0C, [A(16, 17, 14, 190, 350, 3, BLOOD)] + axe(8, 5, .9) + axe(24, 5, .9)),
    "annihilation_emperor": ("dogora", 2, 0x2A0A04, [flame(16, 14, 15, 13, BLOOD), flame(16, 16, 11, 9, FIRE), flame(16, 18, 7, 5, EMB)] + axe(7, 6, 1.0, GOLD) + axe(25, 6, 1.0, GOLD)),
    "small_meteor": ("cecile", 0, 0x1C1030, [L(3, 3, 22, 10, 3.4, FIRE), L(7, 8, 20, 11, 2, EMB), C(24, 9, 4.6, 0x8A4A30), C(23, 8, 1.6, EMB)]),
    "great_mage": ("cecile", 1, 0x241038, [ring(16, 14, 12.5, 1.0, c(0xC8A0FF)), C(6, 10, 3, FIRE), C(11, 4, 3, ICE), C(21, 4, 3, BOLT), C(26, 10, 3, W), C(27, 19, 3, WIND)]),
    "magic_emperor": ("cecile", 2, 0x12061E, [C(16, 9, 10.5, VIO), C(16, 9, 8, 0x05010A), A(16, 9, 12.5, 150, 30, 1.4, 0xE0B0FF)] + crown(5) + [S(4, 6, 3, W), S(28, 6, 3, W)]),
    "drops_of_god": ("keel", 0, 0x302808, [P([(16, 1), (22, 10), (16, 14), (10, 10)], GOLD), S(16, 8, 4, W), C(6, 16, 2, BOLT), C(26, 16, 2, BOLT)]),
    "saint": ("keel", 1, 0x20301C, [ring(16, 9, 9, 1.8, c(GOLD)), R(14.6, 0, 17.4, 14, W), R(8, 5, 24, 7.6, W)]),
    "holy_emperor": ("keel", 2, 0x3A2A06, rays(0xFFE890, 14) + wing(-1, GOLD) + wing(1, GOLD) + [ring(16, 8, 7, 1.6, c(W))]),
    "great_spirit_manifestation": ("sophie", 0, 0x0E2A24, [P([(16, 0), (25, 8), (23, 18), (19, 13), (13, 13), (9, 18), (7, 8)], 0x80F0D0), C(12.5, 7, 1.5, DARK), C(19.5, 7, 1.5, DARK)]),
    "spirit_caller": ("sophie", 1, 0x0C2410, [A(16, 15, 12, 140, 400, 1.6, LEAF), C(5, 9, 3, 0xA0FFB0), C(27, 9, 3, ICE), C(16, 3, 3, EMB)]),
    "spirit_master": ("sophie", 2, 0x102838, rays(0x3A8070, 8, 16, 2.6) + [C(5, 8, 4, FIRE), C(27, 8, 4, WATER), C(10, 3, 3, WIND), C(22, 3, 3, 0xC89060), S(16, 5, 4, W)]),
    "arrow_of_light": ("formar", 0, 0x202838, [L(2, 26, 25, 5, 2.0, BOLT), P([(30, 1), (28, 10), (21, 3)], W), L(2, 26, 7, 27, 1.4, ICE), L(2, 26, 1, 21, 1.4, ICE)]),
    "eagle_bow": ("formar", 1, 0x182A14, [P([(16, 2), (30, 4), (24, 7), (29, 10), (20, 11)], 0xB07838), P([(16, 2), (2, 4), (8, 7), (3, 10), (12, 11)], 0xB07838), C(16, 5, 3, W), P([(15, 6), (18, 6), (16, 10)], GOLD)] + bow(WOOD, 29)),
    "bow_emperor": ("formar", 2, 0x2A1A48, [L(3 + i * 6.5, 1, 6 + i * 4.5, 15, 1.2, GOLD) for i in range(5)] + [S(3 + i * 6.5, 2, 2.5, W) for i in range(5)] + bow(GOLD, 30)),
    "combine": ("merle", 0, 0x102A36, [R(1, 4, 9, 12, STEEL), R(23, 4, 31, 12, STEEL), L(9, 8, 14, 8, 1.6, ICE), L(23, 8, 18, 8, 1.6, ICE), S(16, 8, 4, W)]),
    "golem_pilot": ("merle", 1, 0x2A2014, [P([(8, 1), (24, 1), (27, 12), (22, 17), (10, 17), (5, 12)], 0x9A7E58), R(10, 6, 14, 9, ICE), R(18, 6, 22, 9, ICE), R(1, 12, 6, 24, 0x7C6650), R(26, 12, 31, 24, 0x7C6650)]),
    "magic_rock_emperor": ("merle", 2, 0x10182E, [P([(4, 14), (7, 2), (11, 12)], 0x60C8FF), P([(11, 10), (16, 0), (21, 10)], 0xB0E8FF), P([(21, 12), (25, 2), (28, 14)], 0x60C8FF), P([(2, 22), (3, 13), (8, 20)], VIO), P([(30, 22), (29, 13), (24, 20)], VIO)] + [ring(16, 12, 13, 1.0, c(GOLD))]),
    "hell_of_hunger": ("luke", 0, 0x1C0A26, [P([(2, 4), (30, 4), (27, 16), (5, 16)], 0x30083A)] + [P([(3 + i * 4.6, 4), (5 + i * 4.6, 10), (7 + i * 4.6, 4)], W) for i in range(6)] + [P([(5 + i * 4.6, 16), (7 + i * 4.6, 10), (9 + i * 4.6, 16)], W) for i in range(5)]),
    "curse_spirit_user": ("luke", 1, 0x200830, [flame(6, 12, 9, 4.5, VIO), flame(26, 12, 9, 4.5, VIO), C(5, 13, 1, W), C(8, 13, 1, W), C(24, 13, 1, W), C(27, 13, 1, W), A(16, 12, 10, 200, 340, 1.2, 0xE080FF)]),
    "onmyoji": ("luke", 2, 0x0E0E18, [C(16, 10, 11, W), P([(16, -1)] + [(16 + 11 * math.cos(a / 8 * math.pi - math.pi / 2), 10 + 11 * math.sin(a / 8 * math.pi - math.pi / 2)) for a in range(9)], 0x15101E), C(16, 4.5, 5.5, 0x15101E), C(16, 4.5, 1.6, W), R(1, 8, 5, 20, 0xF0E0B0), R(27, 8, 31, 20, 0xF0E0B0), R(2.4, 10, 3.6, 18, BLOOD), R(28.4, 10, 29.6, 18, BLOOD)]),
    "mermaid_songstress": ("rosalina", 0, 0x082A3A, note(5, 13, W) + note(24, 10, ICE) + [A(16, 20, 14, 200, 340, 1.2, WATER)]),
    "song_princess": ("rosalina", 1, 0x1A1848, note(3, 14, 0xFFB0E0) + note(12, 8, W) + note(24, 14, 0xFFB0E0) + [ring(16, 13, 13, 1.0, c(ICE)), S(25, 4, 3, W)]),
    "song_emperor": ("rosalina", 2, 0x30164A, rays(0x6050A8, 12, 17, 1.4) + [ring(16, 10, 11, 1.6, c(GOLD))] + note(3, 17, GOLD) + note(25, 17, GOLD) + crown(5)),
    "overlords_fierce_slash": ("igunomas", 1, 0x06202E, [P(crescent(16, 12, 14, 5), ICE), L(3, 27, 29, 2, 1.8, GOLD), P([(31, 0), (30, 7), (24, 2)], W)]),
    "fish_world_king": ("igunomas", 2, 0x041830, [P([(0, 12), (6, 6), (11, 11), (16, 5), (21, 11), (26, 6), (32, 12), (32, 20), (0, 20)], WATER), L(5, 24, 5, 3, 1.4, GOLD), L(2, 4, 2, 9, 1.2, GOLD), L(8, 4, 8, 9, 1.2, GOLD), L(2, 9, 8, 9, 1.2, GOLD)] + crown(5)),
    "beast_god_fist": ("shia", 2, 0x3A1404, rays(0xD85010, 10, 17, 2.4) + [C(6, 11, 5, GOLD), C(2.5, 5.5, 1.8, GOLD), C(6, 4, 1.8, GOLD), C(10, 5.5, 1.8, GOLD), C(26, 11, 5, GOLD), C(22, 5.5, 1.8, GOLD), C(26, 4, 1.8, GOLD), C(29.5, 5.5, 1.8, GOLD)]),
}


def render(iid):
    hero, tier, bg, motif = SKILLS[iid]
    spec = {"kind": "ultimate" if tier == 2 else "unique", "pal": (W, STEEL, GOLD, bg), "motif": motif + bust(hero)}
    a = F.paint(spec)
    if tier == 0:                                        # Extra: silver frame
        for y in range(32):
            for x in range(32):
                if a[y, x, 3] and (x in (1, 30) or y in (1, 30)) and 1 <= x <= 30 and 1 <= y <= 30:
                    a[y, x, :3] = (185, 196, 214)
    return Image.fromarray(a, "RGBA")


def main():
    apply = "--apply" in sys.argv
    ids = list(SKILLS)
    cell, cols = 290, 4
    sh = Image.new("RGB", (cols * cell, ((len(ids) + cols - 1) // cols) * 156), (22, 22, 28))
    d = ImageDraw.Draw(sh)
    for i, iid in enumerate(ids):
        im = render(iid)
        x, y = (i % cols) * cell, (i // cols) * 156
        old = os.path.join(TEX, iid + ".png")
        if os.path.exists(old):
            o = Image.open(old).convert("RGBA"); o = o.crop((0, 0, o.width, o.width)).resize((128, 128), Image.NEAREST)
            sh.paste(o, (x + 6, y + 4), o)
        n = im.resize((128, 128), Image.NEAREST)
        sh.paste(n, (x + 150, y + 4), n)
        d.text((x + 6, y + 138), iid, fill=(235, 235, 235))
        if apply:
            im.save(old)
            strip = os.path.join(TEX, "anim", iid + "_anim.png")
            if os.path.exists(strip):                     # the moving version: a glint crosses the new icon, 12 frames as before
                out = Image.new("RGBA", (32, 384))
                for f in range(12):
                    fr = im.copy(); px = fr.load()
                    for yy in range(2, 30):
                        for xx in range(2, 30):
                            if 0 <= xx + yy - f * 8 < 4:
                                r, g, b, al = px[xx, yy]
                                px[xx, yy] = (min(255, r + 70), min(255, g + 70), min(255, b + 70), al)
                    out.paste(fr, (0, f * 32))
                out.save(strip)
    os.makedirs(os.path.join(ROOT, "docs/previews"), exist_ok=True)
    sh.save(os.path.join(ROOT, "docs/previews/party_icons.png"))
    print(len(ids), "icons")


if __name__ == "__main__":
    main()
