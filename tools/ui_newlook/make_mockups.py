#!/usr/bin/env python3
"""Stage 1 mock-ups of the new UI look (docs/owner/handoff/ui/DESIGN_LANGUAGE.md). Pillow only; nothing here is game code and nothing is written into assets/.
Draws 1280x720 pictures (GUI scale 2) into docs/owner/handoff/ui/mockups/ from the mod's own skill icons and the Forge GUI HUD sprites. Run from the repo root."""
import math, random
from PIL import Image, ImageDraw, ImageFont, ImageFilter

A = "src/main/resources/assets/anime_multiverse/textures/"
OUT = "docs/owner/handoff/ui/mockups/"
W, H, SS = 1280, 720, 3

# ---- the two skins: same geometry, different materials
CORE = dict(bg=(10, 14, 30), plate=(20, 28, 52), plate2=(29, 41, 74), line=(217, 179, 106), hi=(255, 241, 201), text=(236, 240, 250),
            dim=(158, 170, 198), accent=(72, 212, 255), accent2=(154, 124, 255), ribbon=(33, 47, 86), glyph="star")
CLOVER = dict(bg=(30, 18, 12), plate=(232, 218, 180), plate2=(214, 196, 152), line=(176, 134, 58), hi=(255, 232, 160), text=(52, 32, 18),
              dim=(92, 72, 48), accent=(36, 122, 72), accent2=(150, 40, 40), ribbon=(120, 34, 30), glyph="clover", leather=(74, 42, 24))


def font_text(s):
    f = ImageFont.load_default_imagefont()
    w = int(f.getlength(s)) if s else 1
    m = Image.new("L", (max(1, w), 11))
    ImageDraw.Draw(m).text((0, 0), s, fill=255, font=f)
    return m


def text(img, x, y, s, color, k=2, center=False, right=False, shadow=True):
    m = font_text(s)
    m = m.resize((m.width * k, m.height * k), Image.NEAREST)
    if center: x -= m.width // 2
    if right: x -= m.width
    if shadow and sum(color) > 380:
        img.paste((0, 0, 0, 200), (x + k, y + k), m)
    img.paste(tuple(color) + (255,), (x, y), m)


def layer():
    return Image.new("RGBA", (W * SS, H * SS), (0, 0, 0, 0))


def put(img, lay):
    img.alpha_composite(lay.resize((W, H), Image.LANCZOS))


def s(pts):
    return [(x * SS, y * SS) for x, y in pts]


JEWEL = Image.open(A + "gui/system/hud/slot.png").convert("RGBA").crop((57, 0, 88, 30))   # the Forge GUI slot's top jewel
_m = Image.new("L", (31, 30), 0)
ImageDraw.Draw(_m).polygon([(15, 0), (30, 15), (15, 29), (0, 15)], fill=255)
JEWEL.putalpha(Image.composite(JEWEL.getchannel("A"), Image.new("L", _m.size, 0), _m))   # the diamond only, not the slot behind it


def jewel(img, cx, cy, h, K):
    j = JEWEL.resize((h, h), Image.LANCZOS)
    if K["glyph"] == "clover":
        r, g, b, a = j.split(); j = Image.merge("RGBA", (r, b, g, a))         # the same jewel, turned green
    img.alpha_composite(j, (cx - h // 2, cy - h // 2))


def plate_pts(x, y, w, h, c):
    """The kit's one silhouette: top-left and bottom-right cut deep, the other two corners nearly square."""
    d = max(3, c // 4)
    return [(x + c, y), (x + w - d, y), (x + w, y + d), (x + w, y + h - c), (x + w - c, y + h), (x + d, y + h), (x, y + h - d), (x, y + c)]


def plate(img, x, y, w, h, fill, line, c=14, lw=2, alpha=255, inner=True):
    l = layer(); d = ImageDraw.Draw(l)
    d.polygon(s(plate_pts(x, y, w, h, c)), fill=fill + (alpha,))
    d.line(s(plate_pts(x, y, w, h, c) + [plate_pts(x, y, w, h, c)[0]]), fill=line + (255,), width=lw * SS, joint="curve")
    if inner and w > 40 and h > 30:
        p = plate_pts(x + 5, y + 5, w - 10, h - 10, max(4, c - 4))
        d.line(s(p + [p[0]]), fill=line + (70,), width=SS)
    put(img, l)


def gem(img, cx, cy, r, color, line):
    l = layer(); d = ImageDraw.Draw(l)
    d.polygon(s([(cx, cy - r - 3), (cx + r + 3, cy), (cx, cy + r + 3), (cx - r - 3, cy)]), fill=line + (255,))
    d.polygon(s([(cx, cy - r), (cx + r, cy), (cx, cy + r), (cx - r, cy)]), fill=color + (255,))
    d.polygon(s([(cx, cy - r), (cx, cy), (cx - r, cy)]), fill=(255, 255, 255, 150))
    put(img, l)


def glow(img, cx, cy, r, color, a=110):
    g = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    ImageDraw.Draw(g).ellipse((cx - r, cy - r, cx + r, cy + r), fill=color + (a,))
    img.alpha_composite(g.filter(ImageFilter.GaussianBlur(r / 2)))


def seal(img, cx, cy, r, K):
    """The World Seal: the one mark every screen carries. Outer ring of ticks, inner ring, a series glyph."""
    glow(img, cx, cy, r, K["accent"], 90)
    l = layer(); d = ImageDraw.Draw(l)
    d.ellipse(s([(cx - r, cy - r), (cx + r, cy + r)]), fill=K["bg"] + (255,), outline=K["line"] + (255,), width=3 * SS)
    for i in range(24):
        a = i * math.tau / 24; r0 = r - (9 if i % 6 == 0 else 6)
        d.line(s([(cx + math.cos(a) * r0, cy + math.sin(a) * r0), (cx + math.cos(a) * (r - 3), cy + math.sin(a) * (r - 3))]), fill=K["line"] + (210,), width=SS * (2 if i % 6 == 0 else 1))
    q = r * 0.62
    d.ellipse(s([(cx - q, cy - q), (cx + q, cy + q)]), outline=K["accent"] + (255,), width=2 * SS)
    g = r * 0.42
    if K["glyph"] == "star":
        pts = [(cx + math.cos(i * math.pi / 4) * (g if i % 2 == 0 else g * .28), cy + math.sin(i * math.pi / 4) * (g if i % 2 == 0 else g * .28)) for i in range(8)]
        d.polygon(s(pts), fill=K["hi"] + (255,))
    else:
        for i in range(4):
            a = i * math.pi / 2 + math.pi / 4
            px, py = cx + math.cos(a) * g * .55, cy + math.sin(a) * g * .55
            d.ellipse(s([(px - g * .42, py - g * .42), (px + g * .42, py + g * .42)]), fill=K["accent"] + (255,))
        d.ellipse(s([(cx - 4, cy - 4), (cx + 4, cy + 4)]), fill=K["hi"] + (255,))
    put(img, l)


def ribbon(img, x, y, w, h, label, K, active):
    """A tab is a ribbon bookmark hanging out of the spine."""
    l = layer(); d = ImageDraw.Draw(l)
    pts = [(x, y), (x + w, y), (x + w - 10, y + h / 2), (x + w, y + h), (x, y + h)]
    d.polygon(s(pts), fill=(K["accent2"] if active else K["ribbon"]) + (255,))
    d.line(s(pts + [pts[0]]), fill=(K["hi"] if active else K["line"]) + (255,), width=2 * SS)
    put(img, l)
    text(img, x + 14, y + h // 2 - 9, label, (255, 250, 235) if active or K["glyph"] == "clover" else K["dim"])


def startrack(img, x, y, w, frac, color, K, label=None, value=None):
    """A bar: slanted segments filled from the left, a bright comet head on the leading segment."""
    l = layer(); d = ImageDraw.Draw(l)
    n = max(8, w // 16); sw = w / n; done = frac * n
    for i in range(n):
        x0 = x + i * sw
        q = [(x0 + 4, y), (x0 + sw + 2, y), (x0 + sw - 2, y + 10), (x0, y + 10)]
        d.polygon(s(q), fill=(color + (255,)) if i < int(done) else (K["line"] + (55,)))
    put(img, l)
    hx = x + int(done) * sw
    if 0 < frac < 1:
        glow(img, int(hx), y + 5, 9, color, 200)
        gem(img, int(hx), y + 5, 4, (255, 255, 255), color)
    if label: text(img, x, y - 24, label, K["text"])
    if value: text(img, x + w, y - 24, value, K["dim"], right=True)


def slot(img, x, y, sz, K, icon=None, sel=False, pips=0, cool=0.0, lock=False, key=None):
    plate(img, x, y, sz, sz, K["plate2"], K["hi"] if sel else K["line"], c=12, lw=3 if sel else 2, inner=False)
    if sel: glow(img, x + sz // 2, y + sz // 2, sz // 2, K["accent"], 70)
    if icon:
        ic = Image.open(A + "skill/grimoire/" + icon + ".png").convert("RGBA").resize((sz - 14, sz - 14), Image.NEAREST)
        if lock: ic.putalpha(ic.getchannel("A").point(lambda v: v // 4))
        img.alpha_composite(ic, (x + 7, y + 7))
    if cool > 0:
        sh = Image.new("RGBA", (sz - 14, int((sz - 14) * cool)), (5, 8, 18, 190))
        img.alpha_composite(sh, (x + 7, y + 7 + (sz - 14) - sh.height))
        text(img, x + sz // 2, y + sz // 2 - 9, "%ds" % int(cool * 20), (255, 255, 255), center=True)
    for i in range(pips):
        gem(img, x + sz // 2 - (pips - 1) * 6 + i * 12, y + sz, 3, K["accent"], K["line"])
    if key:
        plate(img, x - 6, y - 8, 22, 22, K["bg"], K["line"], c=6, lw=1, inner=False)
        text(img, x + 5, y - 6, key, K["hi"], center=True)


def button(img, x, y, w, label, K, primary=False):
    plate(img, x, y, w, 34, K["accent"] if primary else K["plate2"], K["hi"] if primary else K["line"], c=12, inner=False)
    text(img, x + w // 2, y + 8, label, (8, 16, 30) if primary and K["glyph"] == "star" else (255, 248, 230) if primary else K["text"], center=True, shadow=False)


def world(seed=3):
    """A stand-in game world behind the window (flat blocks), so contrast is judged over a busy picture, not over black."""
    r = random.Random(seed)
    img = Image.new("RGBA", (W, H)); d = ImageDraw.Draw(img)
    for y in range(0, 500, 4): d.rectangle((0, y, W, y + 4), fill=(110 + y // 9, 160 + y // 12, 220, 255))
    for bx in range(0, W, 40):
        top = 420 + int(40 * math.sin(bx / 170)) // 8 * 8
        for by in range(top, H, 40):
            g = r.randint(-12, 12)
            d.rectangle((bx, by, bx + 39, by + 39), fill=((74 + g, 128 + g, 52 + g) if by == top else (112 + g, 80 + g, 52 + g)) + (255,))
    for tx in (60, 1150, 1010):
        d.rectangle((tx + 30, 300, tx + 60, 450), fill=(80, 56, 36, 255)); d.rectangle((tx - 20, 200, tx + 110, 310), fill=(46, 96, 44, 255))
    return img


def window(img, K, title, sub, active):
    img.alpha_composite(Image.new("RGBA", (W, H), (4, 6, 14, 165)))
    x, y, w, h = 96, 52, 1100, 620
    if "leather" in K:
        plate(img, x - 14, y - 14, w + 28, h + 28, K["leather"], K["line"], c=44, lw=4)
    plate(img, x, y, w, h, K["bg"] if "leather" not in K else K["plate"], K["line"], c=34, lw=3)
    if "leather" in K:                                                        # parchment grain and the stitched spine
        r = random.Random(9); d = ImageDraw.Draw(img)
        for _ in range(2600):
            px, py = r.randint(x + 40, x + w - 40), r.randint(y + 90, y + h - 20)
            d.point((px, py), fill=(186, 164, 118, 255))
        for py in range(y + 60, y + h - 30, 26): d.line((x + 196, py, x + 196, py + 12), fill=K["line"] + (255,), width=3)
    else:
        r = random.Random(4); d = ImageDraw.Draw(img)
        for _ in range(140):
            px, py = r.randint(x + 210, x + w - 20), r.randint(y + 90, y + h - 20)
            d.point((px, py), fill=(150, 170, 230, 255))
    d = ImageDraw.Draw(img)
    d.line((x + 190, y + 76, x + w - 30, y + 76), fill=K["line"] + (255,), width=2)
    seal(img, x + 30, y + 30, 54, K)
    text(img, x + 208, y + 22, title, K["hi"] if "leather" not in K else K["accent2"], k=3)
    text(img, x + w - 40, y + 46, sub, K["dim"], right=True)
    jewel(img, x + w - 4, y + 4, 40, K); jewel(img, x + 4, y + h - 4, 40, K)
    for i, name in enumerate(["Status", "Skills", "Weapons", "Quests", "Attunement", "Multiverse", "Codex", "Settings"]):
        on = name == active
        ribbon(img, x + 16, y + 108 + i * 56, 176 if on else 158, 44, name, K, on)
    text(img, x + 208, y + h - 30, "Esc close   Arrows move   Enter use   / search", K["dim"])
    return x, y, w, h


SKILLS = [("flame", "Flame Magic", 4), ("time", "Time Magic", 5), ("wind", "Wind Magic", 3), ("water", "Water Magic", 2), ("light", "Light Magic", 4), ("dark", "Dark Magic", 3),
          ("sword", "Sword Magic", 1), ("spatial", "Spatial Magic", 2), ("lightning", "Bolt", 3), ("ice", "Ice Magic", 0), ("gravity", "Gravity", 0), ("mirror", "Mirror Magic", 1),
          ("steel", "Steel Magic", 0), ("sand", "Sand Magic", 0), ("snow", "Snow Magic", 0)]


def skills_tab(K, name, title, sub, chips):
    img = world()
    x, y, w, h = window(img, K, title, sub, "Skills")
    cx = x + 214
    for i, c in enumerate(chips):
        cw = len(c) * 12 + 28
        plate(img, cx, y + 92, cw, 32, K["accent"] if i == 0 else K["plate2"], K["line"], c=10, lw=1, inner=False)
        text(img, cx + cw // 2, y + 99, c, (8, 16, 30) if i == 0 and "leather" not in K else (255, 248, 230) if i == 0 else K["text"], center=True, shadow=False)
        cx += cw + 8
    for i, (ic, nm, pips) in enumerate(SKILLS):
        gx, gy = x + 218 + (i % 5) * 100, y + 146 + (i // 5) * 116
        slot(img, gx, gy, 76, K, ic, sel=i == 1, pips=pips, lock=pips == 0)
        text(img, gx + 38, gy + 84, nm.split()[0], K["text"] if pips else K["dim"], center=True)
    px = x + 728
    plate(img, px, y + 140, 342, 430, K["plate"] if "leather" not in K else K["plate2"], K["line"], c=28)
    slot(img, px + 22, y + 164, 92, K, "time", sel=True)
    text(img, px + 130, y + 172, "Time Magic", K["hi"] if "leather" not in K else K["accent2"], k=2)
    text(img, px + 130, y + 200, "Black Clover", K["accent"])
    text(img, px + 130, y + 224, "Ultimate", K["dim"])
    startrack(img, px + 22, y + 300, 298, .62, K["accent"], K, "Mastery", "620 / 1000")
    for i, (a, b) in enumerate([("Cost", "12% magicule"), ("Cooldown", "18 s"), ("Bound key", "slot 2")]):
        text(img, px + 22, y + 328 + i * 26, a, K["dim"]); text(img, px + 320, y + 328 + i * 26, b, K["text"], right=True)
    for i, ln in enumerate(["Stops time in a small sphere.", "Allies inside keep moving;", "all else waits for you."]):
        text(img, px + 22, y + 424 + i * 22, ln, K["text"])
    button(img, px + 22, y + 516, 144, "Equip", K, True); button(img, px + 178, y + 516, 142, "Details", K)
    img.convert("RGB").save(OUT + name)


def status_tab(K):
    img = world()
    x, y, w, h = window(img, K, "Status", "Asta  -  Lv 42  -  Human", "Status")
    plate(img, x + 214, y + 94, 290, 476, K["plate"], K["line"], c=28)
    l = layer(); d = ImageDraw.Draw(l)
    for r, a in ((110, 200), (86, 110)):
        d.ellipse(s([(x + 359 - r, y + 500 - r * .26), (x + 359 + r, y + 500 + r * .26)]), outline=K["accent"] + (a,), width=2 * SS)
    put(img, l)
    d = ImageDraw.Draw(img)
    fx, fy = x + 359, y + 200                                                  # a blocky stand-in for the live player model
    for box, c in [((-36, 0, 36, 68), (198, 150, 110)), ((-36, 0, 36, 18), (206, 214, 224)), ((-36, 70, 36, 176), (46, 52, 70)), ((-72, 70, -38, 176), (198, 150, 110)),
                   ((38, 70, 72, 176), (198, 150, 110)), ((-36, 178, -2, 290), (84, 72, 62)), ((2, 178, 36, 290), (84, 72, 62))]:
        d.rectangle((fx + box[0], fy + box[1], fx + box[2], fy + box[3]), fill=c + (255,))
    text(img, fx, y + 540, "your model turns", K["dim"], center=True)
    bx = x + 530
    for i, (lab, val, fr, col) in enumerate([("Magicule", "88,200 / 120,000", .73, K["accent"]), ("Aura", "40,100 / 90,000", .45, K["accent2"]),
                                             ("Grimoire mastery", "25%", .25, (112, 224, 150))]):
        startrack(img, bx, y + 128 + i * 52, 540, fr, col, K, lab, val)
    cards = [("Magic Knight rank", ["5th Class Junior", "Squad: Black Bulls", "Stars earned: 3"]), ("Grimoire", ["Four-leaf Clover", "Pages 3 / 12", "Slots 6"]),
             ("Existence", ["EP 1,245,300", "Race: Human", "Spirit: none"]), ("Active effects", ["Strength II   4:12", "Regen      endless", "+ 1 more"])]
    for i, (head, lines) in enumerate(cards):
        cx, cy = bx + (i % 2) * 274, y + 260 + (i // 2) * 158
        plate(img, cx, cy, 266, 148, K["plate"], K["line"], c=20)
        jewel(img, cx + 22, cy + 22, 26, K)
        text(img, cx + 40, cy + 13, head, K["hi"])
        for j, ln in enumerate(lines): text(img, cx + 18, cy + 46 + j * 28, ln, K["text"])
    img.convert("RGB").save(OUT + "f7_status.png")


def hud():
    K = CORE
    img = world(11)
    d = ImageDraw.Draw(img)
    d.line((630, 360, 650, 360), fill=(255, 255, 255, 255), width=2); d.line((640, 350, 640, 370), fill=(255, 255, 255, 255), width=2)
    # bottom left: seal + two star-tracks
    plate(img, 60, 612, 330, 84, K["bg"], K["line"], c=22, alpha=205)
    seal(img, 62, 652, 46, K)
    startrack(img, 120, 640, 250, .73, K["accent"], K, "Magicule", "73%")
    startrack(img, 120, 676, 250, .45, K["accent2"], K)
    text(img, 376, 652, "Aura 45%", K["dim"], right=True)
    # skill slots, bottom right of the hotbar
    for i, (ic, cool, sel) in enumerate([("flame", 0, False), ("time", 0, True), ("wind", .6, False), ("light", 0, False)]):
        slot(img, 900 + i * 88, 624, 70, K, ic, sel=sel, cool=cool, key="ZXCV"[i])
    text(img, 1070, 590, "Time Magic", K["hi"], center=True)
    for i in range(9):
        d = ImageDraw.Draw(img); d.rectangle((420 + i * 49, 660, 464 + i * 49, 704), fill=(30, 30, 30, 200), outline=(160, 160, 160, 255), width=3)
    text(img, 640, 630, "(vanilla hotbar, unchanged)", (255, 255, 255), center=True)
    # top right: quest ribbon
    plate(img, 950, 24, 306, 96, K["bg"], K["line"], c=22, alpha=205)
    jewel(img, 974, 46, 26, K); text(img, 992, 37, "Quest: Cave of Seals", K["hi"])
    text(img, 970, 66, "Seal fragments  2 / 5", K["text"]); startrack(img, 970, 96, 260, .4, (112, 224, 150), K)
    # top centre: notice toast
    plate(img, 440, 24, 400, 64, K["bg"], K["line"], c=22, alpha=225)
    seal(img, 446, 56, 26, K); text(img, 486, 34, "Page unlocked", K["hi"]); text(img, 486, 60, "Time Magic: Chrono Stasis", K["text"])
    img.convert("RGB").save(OUT + "hud.png")


def boot():
    """Storyboard of the boot-up: five frames at 2x3 with a caption each."""
    K = CORE
    sheet = Image.new("RGBA", (W, H), K["bg"] + (255,))
    frames = [("0.00s  dim + one star", 0), ("0.25s  seal ignites", 1), ("0.55s  seal turns, rails draw", 2), ("0.85s  plate unfolds", 3), ("1.20s  ribbons drop in: ready", 4)]
    for i, (cap, step) in enumerate(frames):
        f = Image.new("RGBA", (W, H), (5, 7, 16, 255))
        cx, cy = W // 2, H // 2 - 20
        if step == 0:
            glow(f, cx, cy, 60, K["accent"], 220); gem(f, cx, cy, 14, K["hi"], K["line"])
        elif step == 1:
            seal(f, cx, cy, 130, K)
        elif step == 2:
            d = ImageDraw.Draw(f)
            for dy in (-150, 150): d.line((cx - 460, cy + dy, cx + 460, cy + dy), fill=K["line"] + (255,), width=6)
            seal(f, cx, cy, 130, K)
        else:
            plate(f, 190, 110, 900, 460, K["plate"], K["line"], c=60, lw=6)
            seal(f, 220, 140, 100, K)
            if step == 4:
                for j, n in enumerate(["Status", "Skills", "Codex"]): ribbon(f, 220, 280 + j * 90, 300, 66, n, K, j == 0)
                text(f, 620, 300, "STATUS", K["hi"], k=6)
        text(f, cx, H - 80, "press any key to skip", K["dim"], k=3, center=True)
        px, py = (i % 3) * 426 + 6, (i // 3) * 300 + 60
        sheet.alpha_composite(f.resize((414, 233), Image.LANCZOS), (px, py))
        text(sheet, px + 4, py + 244, cap, K["text"])
    text(sheet, 20, 16, "Boot-up: first F7 per game session only, 1.2 s, any key or click skips", K["hi"])
    sheet.convert("RGB").save(OUT + "boot_storyboard.png")


if __name__ == "__main__":
    import os
    os.makedirs(OUT, exist_ok=True)
    skills_tab(CORE, "f7_skills.png", "Skills", "15 of 107 shown", ["All", "Black Clover", "Tensura", "DanMachi", "Dragon Ball"])
    status_tab(CORE)
    hud()
    skills_tab(CLOVER, "skin_black_clover.png", "Grimoire", "Four-leaf  -  pages 3 / 12", ["All pages", "Spells", "Arts", "Sealed"])
    boot()

    def lum(c):
        v = [(x / 255 / 12.92) if x / 255 <= .04045 else ((x / 255 + .055) / 1.055) ** 2.4 for x in c]
        return .2126 * v[0] + .7152 * v[1] + .0722 * v[2]
    for nm, K in (("core", CORE), ("clover", CLOVER)):
        for t in ("text", "dim"):
            for bg in ("plate", "plate2"):
                a, b = sorted((lum(K[t]), lum(K[bg])), reverse=True)
                print(nm, t, "on", bg, round((a + .05) / (b + .05), 2))
