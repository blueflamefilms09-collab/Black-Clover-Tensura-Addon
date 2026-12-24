"""What too much ice or fire does to the player's own skin. usage: python body_damage.py <out dir> <check png>
Drawn on a real 16x32 player skin front, one skin pixel at a time, so it can become a real skin layer in the mod."""
import sys, os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from kit import *
from icons import FACE, SKIN, SKD, SCAR, HRD, HRK, SUIT, SUD, VEST, BOOT, ICE, ICL, ICD, ORG, YEL, RED, shard, tongue, Pen
NF, P = 64, 9
NOISE = [[random.Random(x * 71 + y * 13 + 5).random() for y in range(40)] for x in range(20)]
C = {"W": (226, 232, 244), "w": (164, 178, 208), "R": HRD, "r": HRK, "S": SKIN, "s": SKD, "x": SCAR, "o": (252, 252, 252), "e": (96, 102, 122), "t": (40, 190, 196), "m": (150, 92, 78)}
def ramp(cs, v): v = max(0, min(.999, v)) * (len(cs) - 1); i = int(v); return mix(cs[i], cs[i + 1], v - i)
def skin(px, py):                                      # the plain skin, None = nothing there. his right side is on the left of the picture
    if py < 8: return C[FACE[py][px - 4]] if 4 <= px < 12 else None
    if py < 20:
        if px < 4 or px >= 12:                          # short sleeves, bare forearms, a metal band on the wrist
            r = py - 8; return SUIT if r < 5 and (px + py) % 5 else SUD if r < 6 else (150, 156, 172) if r == 8 else SKIN if (px * 3 + r) % 7 else mix(SKIN, SKD, .5)
        r, c = py - 8, px - 4; return SKIN if r == 0 and 2 < c < 5 else (206, 172, 120) if r == 10 else VEST if 1 <= r < 8 and c in (1, 2, 5, 6) else mix(VEST, K, .35) if r in (3, 6) and 1 <= c < 7 else SUIT if (c + r) % 6 else SUD
    if 4 <= px < 12: return BOOT if py >= 28 else (188, 194, 206) if py == 27 else SUD if px in (7, 8) or (px + py) % 7 == 0 else SUIT
def hurt(px, py, cold, hot, t):                        # the damage layer: starts in the fingertips, climbs the arm, then touches neck and cheek
    c = skin(px, py)
    if c is None: return None
    n = NOISE[px][py]
    for lv, mine, ice in ((cold, px < 8, True), (hot, px >= 8, False)):
        if lv <= 0 or not mine: continue
        arm = px < 4 or px >= 12
        if arm: v = lv * 1.5 - (19 - py) / 12 * 1.0 + (n - .5) * .3
        elif py < 8: v = (lv - .72) * 1.7 - (7 - py) * .06 + (n - .5) * .35 if (px < 6 if ice else px > 9) else 0
        elif py < 20: v = (lv - .7) * 1.5 - (abs(px - (4 if ice else 11))) * .12 + (n - .5) * .3
        else: v = 0
        if v <= .05: continue
        cloth = arm and py < 14 or not arm and py >= 8
        if ice:
            if cloth: c = mix(c, (206, 230, 250), min(.85, v * 1.1)) if n > .3 else mix(c, ICE, min(.5, v))
            else: c = ramp([c, (244, 206, 200), (190, 214, 236), (120, 150, 206), (92, 74, 140), (44, 34, 74), (30, 26, 48)], v); c = mix(c, (236, 248, 255), .7) if n > .74 else c      # pale, blue, purple, black, with rime on top
        else:
            if cloth: c = mix(c, (24, 20, 24), min(.9, v * 1.1)); c = mix(c, (255, 120, 30), .7) if .4 < v < .65 and n > .6 else c
            else: c = ramp([c, (250, 160, 130), (222, 76, 56), (150, 38, 32), (74, 28, 28), (34, 24, 28), (24, 20, 24)], v)
            if v > .5 and (n > .9 if cloth else (px * 5 + py * 3) % 7 == 0 or n > .8): c = mix(c, (255, 140, 30), .55 + .4 * sin(tau * (t * 4 + n)))      # glowing cracks in the burnt skin
    return c
def figure(cold, hot, f, use=None, puff=0):            # one player; use = the side that works now, puff = steam while healing
    t = f / NF; CW, CH = 26, 42; ox, oy = 5, 8; im = Image.new("RGBA", (CW * P, CH * P)); d = ImageDraw.Draw(im)
    shake = (f % 2) * (1 if cold > .7 else 0); boxes = [((0, 8, 4, 20), 0), ((4, 20, 12, 32), 0), ((4, 8, 12, 20), 0), ((12, 8, 16, 20), 0), ((4, 0, 12, 8), 0)]
    for (x0, y0, x1, y1), _ in boxes:                  # real box shape: front, right side and top
        X, Y, w, h = (ox + x0) * P + shake * 2 + (-3 if x1 == 4 else 3 if x0 == 12 else 0), (oy + y0) * P, (x1 - x0) * P, (y1 - y0) * P; D = 2 * P
        d.polygon([(X - 2, Y - 2), (X + D - 2, Y - D - 2), (X + w + D + 2, Y - D - 2), (X + w + D + 2, Y + h - D + 2), (X + w + 2, Y + h + 2), (X - 2, Y + h + 2)], fill=K)
        for py in range(y0, y1):
            c = mix(hurt(x1 - 1, py, cold, hot, t), K, .32); yy = Y + (py - y0) * P; d.polygon([(X + w, yy), (X + w + D, yy - D), (X + w + D, yy - D + P), (X + w, yy + P)], fill=c)
        for px in range(x0, x1):
            c = mix(hurt(px, y0, cold, hot, t), W, .16); xx = X + (px - x0) * P; d.polygon([(xx, Y), (xx + D, Y - D), (xx + D + P, Y - D), (xx + P, Y)], fill=c)
            for py in range(y0, y1): d.rectangle((xx, Y + (py - y0) * P, xx + P - 1, Y + (py - y0) * P + P - 1), fill=hurt(px, py, cold, hot, t))
    fx = Pen(); fx.im = Image.new("RGBA", (CW * 8, CH * 8)); fx.d = ImageDraw.Draw(fx.im)      # effects in the same block size as the skin
    if cold > .25:
        k = (cold - .25) / .75
        for x, y, tx, ty, w in ((6, 16, 3.4, 10.4, 3), (8, 15.6, 7.4, 9.6, 3.2), (5, 20, 1.6, 16.6, 2.6), (5, 25, 1.8, 23, 2.2), (6.4, 28, 4.8, 32.4, 2), (8.4, 28, 8.8, 31.4, 1.6)): shard(fx, x, y, x + (tx - x) * k, y + (ty - y) * k, w * (.5 + .5 * k))
    if cold > .6: u = (t * 4) % 1; [fx.o(12 - 4 * u - i, 14.6 - u * 2 + i * .4, .6 + u * 1.2 - i * .2, mix((226, 236, 248), (90, 104, 140), u)) for i in range(3)]      # white breath
    if hot > .3:
        for i in range(5): u = (t * 5 + i * .2) % 1; g1 = int(90 - 40 * u); fx.o(20 + sin(i * 2 + u * 3) * 1.4 + u, 17 - u * 13, .5 + 1.3 * u * hot, (g1, g1 - 6, g1 + 4)) if u < .85 else None      # smoke
        for i in range(6): u = (t * 6 + i / 6) % 1; x, y = 19 + (i * 1.7) % 4 + sin(u * 5 + i), 27 - 18 * u; fx.r(x, y, x + .7, y + .7, mix(YEL, RED, u))
    if use == "ice": [shard(fx, 6 + i, 28, 5 + i * 1.4 + .3 * sin(t * 40 + i), 33 + (i == 1), 2) for i in range(3)]
    if use == "fire": [tongue(fx, 22.6 + i * 1.1 - (i == 2) * .4, 29.6 - i * 2.4, 7 + 1.6 * sin(tau * (t * 8 + i * .3)), 3, t * 8 + i * .3) for i in range(3)]
    if puff:
        for i in range(8): u = (t * 5 + i / 8) % 1; x = (18.5 if puff > 0 else 7) + sin(i * 2.4) * 2.4; fx.o(x, 27 - i % 4 * 3 - u * 7, 1.5 * (1 - u) + .3, mix((240, 246, 252), (120, 136, 168), u))
    a = fx.im.resize((CW * 2, CH * 2), Image.BOX); a.putalpha(a.split()[3].point(lambda v: 255 if v > 118 else 0)); im.alpha_composite(a.resize(im.size, 0)); return im
def bar(d, x, y, w, heat):                            # the heat bar under the figure
    d.rectangle((x - 4, y - 4, x + w + 4, y + 22), fill=K, outline=(96, 104, 136))
    for i in range(w): u = i / w * 2 - 1; d.line((x + i, y, x + i, y + 18), fill=mix((236, 240, 248), (60, 150, 240) if u < 0 else (244, 96, 30), abs(u) ** .7))
    [d.line((x + w * (1 + s) / 2, y, x + w * (1 + s) / 2, y + 18), fill=K) for s in (-.85, -.6, -.25, .25, .6, .85)]; q = x + w * (heat + 1) / 2; d.polygon([(q, y + 6), (q - 8, y - 10), (q + 8, y - 10)], fill=W, outline=K); d.line((q, y, q, y + 18), fill=W, width=3)
def curve(f):                                         # 0 to 1 while one side is overused, hold, then the other side brings it back
    u = f / NF; return min(1, u / .48) if u < .48 else 1 if u < .6 else max(0, 1 - (u - .6) / .3)
def scene(f):
    s = Image.new("RGB", (900, 640), (22, 27, 46)); d = ImageDraw.Draw(s); d.rectangle((0, 470, 900, 640), fill=(16, 19, 34)); v = curve(f); u = f / NF
    for k, (x, ti, a, b) in enumerate(((90, "Too much ICE", "fingers freeze, then go black", "his fire warms the hand again"), (550, "Too much FIRE", "the hand burns to a crisp", "his ice cools the hand again"))):
        heal = .6 <= u < .92; fig = figure(v if k == 0 else 0, v if k else 0, f, None if u >= .92 or .48 <= u < .6 else ("fire" if heal else "ice") if k == 0 else ("ice" if heal else "fire"), (-1 if k == 0 else 1) if heal else 0); s.paste(fig, (x - 60, 84), fig)
        cx = 4 * P if k == 0 else 17 * P - 4; box = (cx, 20 * P - 4, cx + 6 * P + 6, 31 * P); X = x + 196; hand = Image.new("RGB", (60, 103), (34, 40, 66)); cut = fig.crop(box); hand.paste(cut, (0, 0), cut); s.paste(hand.resize((120, 206), 0), (X, 190)); d.rectangle((X - 3, 187, X + 122, 398), outline=(ICE if k == 0 else ORG), width=3); d.text((X + 60, 172), "the hand, close", font=font(12), fill=(170, 180, 206), anchor="mm")
        d.text((x + 107, 40), ti, font=font(26), fill=ICL if k == 0 else (255, 190, 110), anchor="mm"); d.text((x + 107, 486), b if heal else a if u < .6 else "safe again", font=font(16), fill=W, anchor="mm"); bar(d, x - 40, 540, 294, (-v if k == 0 else v)); d.text((x + 107, 590), "body heat", font=font(14), fill=(150, 160, 190), anchor="mm")
    return s
if __name__ == "__main__":
    os.makedirs(sys.argv[1], exist_ok=True); fr = [scene(f) for f in range(NF)]; assert skin(0, 8) and len({x.tobytes() for x in fr}) > NF * .8; gif(fr, sys.argv[1] + "/2_body_damage.gif", 90)
    c = Image.new("RGB", (1350, 960)); [c.paste(fr[f].resize((675, 480)), (i % 2 * 675, i // 2 * 480)) for i, f in enumerate((14, 25, 36, 46))]; c.save(sys.argv[2])
