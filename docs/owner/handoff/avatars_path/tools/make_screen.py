"""The Mind Web screen of Creator of Avatars and God of Avatars, both skins. Drawn 3 times as fine as the game's pixels (384 x 232 -> 1152 x 696).
python tools/make_screen.py    (needs paint_icons.py next to it). A mock-up, not a screenshot: the game draws text with its own font.
The look is its own: no card list. Your real body in the middle, every avatar a crystal on a soul thread, the thread shows its state."""
import os, sys, math, random
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from paint_icons import frame
from PIL import Image, ImageDraw, ImageFont, ImageFilter

S = 3; W, H = 384 * S, 232 * S
def font(px, bold=False, serif=False):
    names = (["C:/Windows/Fonts/georgiab.ttf" if bold else "C:/Windows/Fonts/georgia.ttf"] if serif else []) + ["C:/Windows/Fonts/segoeuib.ttf" if bold else "C:/Windows/Fonts/segoeui.ttf", "DejaVuSans.ttf"]
    for f in names:
        try: return ImageFont.truetype(f, px)
        except OSError: pass
    return ImageFont.load_default()
SKIN = {False: dict(ink=(5, 10, 22), ink2=(14, 34, 56), rim=(206, 220, 236), rim2=(90, 120, 150), acc=(120, 222, 255), text=(228, 240, 252), dim=(132, 156, 184), glass=(20, 46, 72), title="CREATOR OF AVATARS", places=6),
        True: dict(ink=(10, 4, 18), ink2=(38, 14, 58), rim=(236, 190, 80), rim2=(130, 92, 40), acc=(200, 140, 255), text=(246, 236, 252), dim=(176, 150, 196), glass=(44, 18, 66), title="GOD OF AVATARS", places=12)}

def cham(x, y, x2, y2, c): return [(x + c, y), (x2 - c, y), (x2, y + c), (x2, y2 - c), (x2 - c, y2), (x + c, y2), (x, y2 - c), (x, y + c)]
def hexpts(x, y, r, a0=-math.pi / 2): return [(x + r * math.cos(a0 + i * math.pi / 3), y + r * math.sin(a0 + i * math.pi / 3)) for i in range(6)]
def thread(d, a, b, col, w, dash=None, broken=False):
    n = max(1, int(math.dist(a, b) / 6))
    for i in range(n):
        if dash and (i // dash) % 2: continue
        if broken and .42 < i / n < .58: continue
        t0, t1 = i / n, (i + 1) / n; d.line([(a[0] + (b[0] - a[0]) * t0, a[1] + (b[1] - a[1]) * t0), (a[0] + (b[0] - a[0]) * t1, a[1] + (b[1] - a[1]) * t1)], col, w)

def screen(ult, t=0):
    k = SKIN[ult]; R = random.Random(5); cxw = 340
    im = Image.new("RGBA", (W, H), k["ink"] + (255,))
    glow = Image.new("RGBA", (W, H)); ImageDraw.Draw(glow).ellipse([60, 120, 600, 660], fill=k["ink2"] + (255,)); im.alpha_composite(glow.filter(ImageFilter.GaussianBlur(90)))
    d = ImageDraw.Draw(im, "RGBA")
    for _ in range(170): x, y = R.uniform(20, W - 20), R.uniform(20, H - 20); r = R.choice((1, 1, 1, 2)); d.ellipse([x - r, y - r, x + r, y + r], fill=(255, 255, 255, R.randint(40, 140)))
    grid = Image.new("RGBA", (W, H)); gd = ImageDraw.Draw(grid)
    for gx in range(0, W, 54):
        for gy in range(0, H, 47): gd.polygon(hexpts(gx + (27 if (gy // 47) % 2 else 0), gy, 26), outline=k["acc"] + (255,))
    fade = Image.new("L", (W, H), 0); ImageDraw.Draw(fade).ellipse([cxw - 330, 380 - 300, cxw + 330, 380 + 300], fill=22); grid.putalpha(Image.composite(grid.getchannel("A"), Image.new("L", (W, H), 0), fade.filter(ImageFilter.GaussianBlur(60))).point(lambda v: min(v, 22)))
    im.alpha_composite(grid); d = ImageDraw.Draw(im, "RGBA")
    # frame: cut corners, double line, a gem on every cut
    d.polygon(cham(6, 6, W - 7, H - 7, 34), outline=k["rim"], width=5); d.polygon(cham(16, 16, W - 17, H - 17, 28), outline=k["rim2"], width=2)
    for x, y in ((23, 23), (W - 24, 23), (23, H - 24), (W - 24, H - 24)): d.polygon(hexpts(x, y, 11), fill=k["rim"]); d.polygon(hexpts(x, y, 5), fill=k["acc"])
    d.text((350, 50), k["title"], k["text"], font(36, True, True), anchor="mm")
    d.line([(170, 78), (530, 78)], k["rim2"], 1); d.polygon(hexpts(350, 78, 6), fill=k["acc"])
    d.text((48, 100), "Your Tensura name", k["text"], font(19, True)); d.text((48, 124), "real body: at home", k["dim"], font(15))
    # the web
    cx, cy, rx, ry = 340, 368, 240, 178
    places = k["places"]
    roster = [("Ashen", "race_wight", "focus"), ("Vesper", "race_vampire", "stored"), ("Brann", "race_dwarf", "out"), ("Kael", "race_human", "lost")]
    if ult: roster = [("Ashen", "race_wight", "focus"), ("Morr", "race_daemon", "out"), ("Ignis", "race_lizardman", "out"), ("Kael", "race_human", "out"), ("Vesper", "race_vampire", "stored"), ("Brann", "race_dwarf", "out"), ("Iri", "race_elf", "stored"), ("Wren", "race_harpy", "lost"), ("Grue", "race_beastfolk", "out")]
    pos = [(cx + rx * math.cos(-math.pi / 2 + i * 2 * math.pi / places), cy + ry * math.sin(-math.pi / 2 + i * 2 * math.pi / places)) for i in range(places)]
    for i, p in enumerate(pos):
        st = roster[i][2] if i < len(roster) else "free"
        if st == "focus":
            thread(d, (cx, cy), p, k["acc"] + (70,), 9); thread(d, (cx, cy), p, (255, 255, 255, 230), 3)
            for q in (.45, .7): x, y = cx + (p[0] - cx) * q, cy + (p[1] - cy) * q; d.ellipse([x - 5, y - 5, x + 5, y + 5], fill=(255, 255, 255))
        elif st == "out": thread(d, (cx, cy), p, k["acc"] + (170,), 3)
        elif st == "stored": thread(d, (cx, cy), p, k["acc"] + (110,), 2, dash=2)
        elif st == "lost": thread(d, (cx, cy), p, (200, 70, 80, 170), 2, broken=True)
        else: thread(d, (cx, cy), p, k["dim"] + (60,), 1, dash=1)
    big = 92 if not ult else 70
    for i, p in enumerate(pos):
        x, y = p
        if i >= len(roster):
            d.polygon(hexpts(x, y, big * .42), fill=k["ink"] + (220,), outline=k["dim"] + (140,), width=2); d.text((x, y - 2), "+", k["dim"], font(30, True), anchor="mm"); continue
        name, ic, st = roster[i]
        if st == "focus": d.polygon(hexpts(x, y, big * .64), fill=k["acc"] + (70,)); d.polygon(hexpts(x, y, big * .6), outline=(255, 255, 255), width=3)
        f = frame(ic, t, ult).resize((big, big), Image.LANCZOS)
        if st in ("lost", "stored"): f = Image.blend(f, f.convert("LA").convert("RGBA"), .9 if st == "lost" else .5)
        im.alpha_composite(f, (int(x - big / 2), int(y - big / 2))); d = ImageDraw.Draw(im, "RGBA")
        tag = {"focus": "FOCUS", "out": "out", "stored": "stored", "lost": "lost  6d 23h"}[st]
        tc = (255, 255, 255) if st == "focus" else (220, 120, 130) if st == "lost" else k["dim"]
        ty = y + big * .52
        nw = max(d.textlength(name, font(17 if ult else 19, True)), d.textlength(tag, font(13 if ult else 15))) + 16; d.rounded_rectangle([x - nw / 2, ty - 3, x + nw / 2, ty + 40], 8, fill=k["ink"] + (210,))
        d.text((x, ty), name, k["text"] if st != "lost" else k["dim"], font(17 if ult else 19, True), anchor="mt"); d.text((x, ty + 21), tag, tc, font(13 if ult else 15), anchor="mt")
    # you, in the middle
    d.polygon(hexpts(cx, cy, 66), fill=k["ink"] + (235,), outline=k["rim"], width=3)
    me = frame("sovereign" if ult else "avatar", t, ult).resize((104, 104), Image.LANCZOS); im.alpha_composite(me, (cx - 52, cy - 58)); d = ImageDraw.Draw(im, "RGBA")
    d.text((cx, cy + 48), "YOU", k["text"], font(15, True), anchor="mt")
    # the ladder: a thread of knots, lit up to where you are
    lx, ly = 90, H - 50; steps = 9; got = 9 if ult else 3
    for i in range(1, steps): x = lx + i * 56; d.line([(x - 56, ly), (x, ly)], k["acc"] if i < got else k["dim"] + (90,), 3 if i < got else 1)
    for i in range(steps): x = lx + i * 56; d.polygon(hexpts(x, ly, 9), fill=k["acc"] if i < got else k["ink"], outline=k["acc"] if i < got else k["dim"])
    d.text((lx - 10, ly + 14), "Ladder", k["dim"], font(14, True)); d.text((lx + 8 * 56 + 10, ly + 14), "Karma 2,140,000  ·  complete" if ult else "Karma 412,000  ·  next step 600,000", k["dim"], font(14), anchor="ra")
    # the glass panel of the chosen avatar
    px, py, px2, py2 = 680, 34, W - 34, H - 34
    glass = Image.new("RGBA", (W, H)); ImageDraw.Draw(glass).polygon(cham(px, py, px2, py2, 22), fill=k["glass"] + (215,)); im.alpha_composite(glass)
    d = ImageDraw.Draw(im, "RGBA"); d.polygon(cham(px, py, px2, py2, 22), outline=k["rim"], width=2); d.line([(px + 22, py + 3), (px2 - 22, py + 3)], (255, 255, 255, 90), 1)
    for i, tb in enumerate(("Avatar", "Orders", "Cloud")):
        tx = px + 24 + i * 128; on = i == 0
        d.polygon(cham(tx, py + 18, tx + 118, py + 52, 8), fill=(k["acc"] + (70,)) if on else (0, 0, 0, 60), outline=k["rim"] if on else k["rim2"], width=2)
        d.text((tx + 59, py + 35), tb, k["text"] if on else k["dim"], font(18, True), anchor="mm")
    d.text((px + 26, py + 66), "Ashen", k["text"], font(38, True, True)); d.text((px + 26, py + 114), "Spirit Skeleton" if ult else "Wight King", k["acc"], font(22))
    d.text((px2 - 24, py + 76), "#1", k["dim"], font(30, True, True), anchor="ra")
    rows = [("Race", "Wight line, stage " + ("3" if ult else "2")), ("Next", "Divine Skeleton" if ult else "Spirit Skeleton  (x1.5 harder)"), ("EP", "6,800,000" if ult else "412,000"), ("Persona", "proud, quiet"), ("Doing", "Hunting, Overworld 212 m")]
    for i, (a, b) in enumerate(rows): y = py + 154 + i * 27; d.text((px + 26, y), a, k["dim"], font(17)); d.text((px + 130, y), b, k["text"], font(17))
    for i, (lab, v, col) in enumerate((("health", .9, (210, 60, 70)), ("magicule", .55, k["acc"]))):
        y = py + 300 + i * 24; d.text((px + 26, y - 4), lab, k["dim"], font(14)); d.polygon(cham(px + 120, y, px2 - 26, y + 12, 5), fill=(0, 0, 0, 140)); d.polygon(cham(px + 120, y, px + 120 + (px2 - 146 - px) * v, y + 12, 5), fill=col)
    def chips(y, label, items, on):
        d.text((px + 26, y + 4), label, k["dim"], font(15, True)); x = px + 120
        for tr in items:
            w = d.textlength(tr, font(15)) + 22; d.rounded_rectangle([x, y, x + w, y + 26], 13, fill=(k["acc"] + (60,)) if on else None, outline=k["acc"] if on else k["dim"]); d.text((x + w / 2, y + 13), tr, k["text"] if on else k["dim"], font(15), anchor="mm"); x += w + 8
    chips(py + 354, "Own", ("Magic Affinity", "Rotten Heart"), True); chips(py + 390, "From you", ("Pain Resist", "Magic Sense"), False)
    for i, b in enumerate(("Focus", "Dismiss", "Project", "Return")):
        bx = px + 26 + (i % 2) * 196; by = py + 436 + (i // 2) * 60; on = i == 0
        d.polygon(cham(bx, by, bx + 184, by + 48, 14), fill=(k["acc"] + (110,)) if on else (0, 0, 0, 90), outline=k["rim"] if on else k["rim2"], width=2)
        d.polygon(hexpts(bx + 26, by + 24, 9), fill=k["acc"] if on else k["dim"]); d.text((bx + 104, by + 24), b, k["text"], font(20, True), anchor="mm")
    d.text((px + 26, py2 - 30), "Cloud  11 / 27 slots used" if ult else "Cloud  4 / 9 slots used", k["dim"], font(15))
    return im

if __name__ == "__main__":
    here = os.path.dirname(os.path.dirname(os.path.abspath(__file__))); os.makedirs(f"{here}/images", exist_ok=True)
    for ult, n in ((False, "creator"), (True, "god")): screen(ult).convert("RGB").save(f"{here}/images/screen_{n}.png", optimize=True)
