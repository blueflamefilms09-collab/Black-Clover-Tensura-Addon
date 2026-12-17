"""Party skill icons: one hand-built emblem per hero (drawn large and shaded, then reduced to 32 px), a background in the hero's colour and a frame that shows the tier
(Extra: steel, Unique: gold with corner studs, Ultimate: gold double frame, rays and a crown). Used by gen_party.py."""
import math, os
from PIL import Image, ImageDraw, ImageFilter

S = 256   # drawing size; reduced to 32

def shade(c, f): return tuple(max(0, min(255, int(v * f))) for v in c)

def emblem(d, key, c):
    L, M, D = shade(c, 1.45), c, shade(c, 0.55); W = (255, 255, 255, 255); K = (25, 20, 35, 255); G = (255, 214, 90, 255); GD = (178, 128, 30, 255)
    L, M, D = L + (255,), M + (255,), D + (255,)
    def line(p, w, col): d.line(p, fill=col, width=w)
    if key == "krena":      # a long sword raised, blue light on the edge
        d.polygon([(70, 190), (186, 60), (200, 50), (196, 66), (84, 202)], fill=D)
        d.polygon([(76, 184), (184, 62), (196, 52), (190, 70), (86, 194)], fill=M)
        d.polygon([(82, 178), (182, 66), (194, 54), (186, 70)], fill=L); line([(90, 176), (188, 62)], 4, W)
        d.polygon([(54, 178), (92, 150), (108, 166), (70, 196)], fill=GD); d.polygon([(58, 176), (92, 154), (102, 164), (68, 190)], fill=G)
        d.polygon([(48, 196), (62, 182), (82, 202), (68, 216), (54, 220)], fill=K); d.ellipse([34, 206, 56, 228], fill=G, outline=GD, width=3)
    elif key == "dogora":   # a great double-bit axe on a thick haft
        line([(70, 214), (166, 48)], 18, (92, 58, 34, 255)); line([(74, 210), (166, 52)], 7, (140, 94, 56, 255))
        d.polygon([(136, 40), (236, 22), (224, 112), (150, 128), (178, 84)], fill=D); d.polygon([(142, 46), (228, 30), (216, 106), (158, 120), (184, 84)], fill=M)
        d.polygon([(150, 52), (220, 38), (212, 74), (172, 84)], fill=L); line([(160, 56), (214, 44)], 4, W)
        d.polygon([(110, 70), (40, 92), (60, 128), (120, 112)], fill=D); d.polygon([(112, 78), (52, 96), (66, 120), (120, 106)], fill=M)
        d.rectangle([130, 98, 166, 118], fill=K)
        for i in range(3): d.polygon([(206 + i * 6, 130 + i * 10), (222 + i * 6, 136 + i * 10), (210 + i * 6, 144 + i * 10)], fill=(255, 140, 40, 255))
    elif key == "cecile":   # a meteor with a long burning tail
        for i, (a, b) in enumerate([(30, 60), (50, 40), (70, 30)]): line([(a, b + 90), (150, 130)], 30 - i * 8, shade(c, 0.5 + i * 0.25) + (255,))
        d.ellipse([112, 92, 214, 194], fill=D); d.ellipse([120, 98, 206, 184], fill=M); d.ellipse([132, 108, 188, 164], fill=L); d.ellipse([146, 118, 172, 142], fill=W)
        for p in [(60, 40), (90, 20), (28, 100), (210, 40), (226, 90)]: d.polygon([(p[0], p[1] - 9), (p[0] + 3, p[1] - 3), (p[0] + 9, p[1]), (p[0] + 3, p[1] + 3), (p[0], p[1] + 9), (p[0] - 3, p[1] + 3), (p[0] - 9, p[1]), (p[0] - 3, p[1] - 3)], fill=W)
    elif key == "keel":     # a golden drop with a cross
        d.polygon([(128, 24), (190, 120), (196, 150), (128, 226), (60, 150), (66, 120)], fill=GD)
        d.ellipse([62, 100, 194, 232], fill=GD); d.polygon([(128, 34), (182, 120), (74, 120)], fill=GD)
        d.ellipse([70, 108, 186, 224], fill=G); d.polygon([(128, 44), (176, 122), (80, 122)], fill=G)
        d.ellipse([84, 120, 134, 200], fill=(255, 240, 170, 255))
        d.rectangle([116, 104, 140, 200], fill=W); d.rectangle([88, 134, 168, 160], fill=W)
    elif key == "sophie":   # a spirit orb ringed by leaves
        d.ellipse([60, 60, 196, 196], fill=D); d.ellipse([70, 70, 186, 186], fill=M); d.ellipse([86, 84, 160, 158], fill=L); d.ellipse([104, 98, 134, 128], fill=W)
        for ang in range(0, 360, 60):
            a = math.radians(ang); cx, cy = 128 + 98 * math.cos(a), 128 + 98 * math.sin(a)
            d.ellipse([cx - 22, cy - 12, cx + 22, cy + 12], fill=(46, 150, 80, 255)) if False else d.polygon([(cx + 24 * math.cos(a), cy + 24 * math.sin(a)), (cx + 9 * math.cos(a + 1.6), cy + 9 * math.sin(a + 1.6)), (cx - 24 * math.cos(a), cy - 24 * math.sin(a)), (cx + 9 * math.cos(a - 1.6), cy + 9 * math.sin(a - 1.6))], fill=(70, 190, 100, 255), outline=(30, 110, 60, 255))
    elif key == "formar":   # a bow with a glowing arrow
        d.arc([34, 30, 214, 226], 270, 90, fill=(110, 70, 36, 255), width=20); d.arc([44, 40, 204, 216], 275, 85, fill=(172, 118, 60, 255), width=8)
        line([(124, 36), (124, 220)], 4, (230, 230, 240, 255)); line([(40, 128), (230, 128)], 10, shade(c, 0.7) + (255,)); line([(40, 128), (230, 128)], 4, W)
        d.polygon([(226, 112), (252, 128), (226, 144)], fill=G); d.polygon([(40, 114), (22, 128), (40, 142), (62, 128)], fill=L)
        d.ellipse([196, 100, 252, 156], fill=(255, 240, 180, 90))
    elif key == "merle":    # a rock fist
        d.polygon([(54, 220), (50, 130), (80, 86), (140, 70), (200, 90), (214, 150), (196, 220)], fill=D)
        d.polygon([(62, 214), (60, 134), (86, 96), (140, 80), (194, 98), (204, 148), (188, 214)], fill=(150, 128, 98, 255))
        for i, x in enumerate((78, 114, 150, 186)): d.rounded_rectangle([x - 18, 84 + (i % 2) * 6, x + 18, 140], 12, fill=(176, 152, 118, 255), outline=(84, 66, 46, 255), width=4)
        d.rounded_rectangle([64, 138, 196, 214], 14, fill=(164, 140, 106, 255), outline=(84, 66, 46, 255), width=4)
        line([(88, 164), (120, 186)], 4, (84, 66, 46, 255)); line([(150, 150), (176, 178)], 4, (84, 66, 46, 255)); d.rectangle([82, 218, 190, 232], fill=(110, 90, 66, 255))
        d.ellipse([112, 196, 148, 226], fill=(120, 230, 255, 255))
    elif key == "luke":     # a cursed skull with a hungry swirl
        d.ellipse([54, 36, 202, 170], fill=D); d.ellipse([62, 42, 194, 162], fill=(228, 220, 232, 255)); d.rectangle([92, 140, 164, 208], fill=(228, 220, 232, 255)); d.rectangle([92, 140, 164, 208], outline=D, width=4)
        d.ellipse([78, 84, 120, 132], fill=K); d.ellipse([136, 84, 178, 132], fill=K); d.ellipse([92, 98, 106, 114], fill=(190, 60, 255, 255)); d.ellipse([150, 98, 164, 114], fill=(190, 60, 255, 255))
        d.polygon([(122, 140), (134, 140), (144, 160), (112, 160)], fill=K)
        for x in range(104, 156, 16): line([(x, 176), (x, 206)], 4, D)
        for a in range(0, 300, 20): r = 100 + a * 0.18; d.ellipse([128 + r * math.cos(math.radians(a)) * 1.0 - 6, 128 + r * math.sin(math.radians(a)) * 0.7 - 6 + 50, 128 + r * math.cos(math.radians(a)) * 1.0 + 6, 128 + r * math.sin(math.radians(a)) * 0.7 + 6 + 50], fill=(150, 60, 220, 120)) if False else None
    elif key == "rosalina": # a song: note over waves
        d.ellipse([64, 150, 124, 206], fill=D); d.ellipse([70, 154, 120, 200], fill=M); d.rectangle([108, 52, 124, 180], fill=L); d.polygon([(124, 52), (190, 76), (190, 112), (124, 90)], fill=L); d.polygon([(124, 62), (178, 82), (178, 100), (124, 82)], fill=W)
        for i in range(3): d.arc([20 + i * 12, 188 + i * 12, 236 - i * 12, 252 - i * 12], 200, 340, fill=(190, 240, 255, 255), width=8)
    elif key == "igunomas": # a trident over waves
        line([(128, 56), (128, 226)], 14, (150, 164, 176, 255)); line([(128, 56), (128, 226)], 5, W)
        for x in (74, 182): line([(x, 64), (x, 120)], 12, (150, 164, 176, 255))
        line([(74, 120), (182, 120)], 12, (150, 164, 176, 255)); line([(74, 120), (128, 148), (182, 120)], 10, (150, 164, 176, 255))
        for x in (74, 128, 182): d.polygon([(x - 18, 70), (x, 22), (x + 18, 70)], fill=L); d.polygon([(x - 8, 66), (x, 36), (x + 8, 66)], fill=W)
        for i in range(2): d.arc([10, 176 + i * 22, 246, 252 + i * 14], 190, 350, fill=(130, 220, 255, 255), width=8)
    elif key == "shia":     # a beast paw with claw marks
        d.ellipse([70, 112, 186, 218], fill=D); d.ellipse([78, 118, 178, 210], fill=M); d.ellipse([92, 130, 150, 190], fill=L)
        for x, y, r in [(52, 96, 24), (98, 58, 26), (158, 58, 26), (204, 96, 24)]: d.ellipse([x - r, y - r - 4, x + r, y + r + 4], fill=D); d.ellipse([x - r + 6, y - r + 2, x + r - 6, y + r], fill=M)
        for dx in (-46, 0, 46): d.polygon([(128 + dx - 8, 30), (128 + dx + 8, 30), (128 + dx + 22, 112), (128 + dx - 2, 112)], fill=(255, 250, 240, 235)) if False else None
        for i in range(3): d.polygon([(30 + i * 22, 20), (44 + i * 22, 20), (74 + i * 22, 236), (66 + i * 22, 236)], fill=(255, 245, 230, 200))

def _mix(a, b, t): t = max(0.0, min(1.0, t)); return tuple(round(x + (y - x) * t) for x, y in zip(a, b))

def _sprite(key, col, scale, tier=0):
    """The emblem as crisp pixel art: drawn large, reduced to 32 px, colours posterised, alpha made hard, one dark outline pixel around it."""
    from PIL import ImageOps
    em = Image.new("RGBA", (S, S), (0, 0, 0, 0)); emblem(ImageDraw.Draw(em), key, col)
    if tier >= 1:       # the Unique: a second, mirrored copy crossed behind it; the Ultimate: great feathered wings and a golden halo as well
        back = Image.new("RGBA", (S, S), (0, 0, 0, 0)); bd = ImageDraw.Draw(back)
        if tier == 2:
            for sg in (-1, 1):
                for k in range(5):
                    a = math.radians(-58 + k * 24); L = 86 + k * 8
                    bd.polygon([(128 + sg * 10, 150), (128 + sg * (10 + L * math.cos(a) * 1.0), 150 + L * math.sin(a) * 1.0 - 6), (128 + sg * (10 + (L - 10) * math.cos(a + 0.3)), 150 + (L - 10) * math.sin(a + 0.3))], fill=(255, 226, 140, 255) if k % 2 == 0 else (205, 150, 50, 255), outline=(110, 70, 10, 255))
        from PIL import ImageOps
        mir = ImageOps.mirror(em); dark = Image.new("RGBA", (S, S), (0, 0, 0, 0)); dark.paste(tuple(int(v * 0.62) for v in col) + (255,), mask=mir.getchannel("A"))
        back.alpha_composite(dark, (-14, 6)) if tier == 1 else back.alpha_composite(dark, (-6, 4))
        back.alpha_composite(em); em = back
    n = max(8, round(32 * scale)); small = em.resize((n, n), Image.BOX)
    rgb = ImageOps.posterize(small.convert("RGB"), 4); a = small.getchannel("A").point(lambda v: 255 if v > 110 else 0)
    spr = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); off = (32 - n) // 2
    layer = Image.new("RGBA", (n, n)); layer.paste(rgb, (0, 0)); layer.putalpha(a); spr.alpha_composite(layer, (off, off + (1 if scale < 1 else 0)))
    px = spr.load(); out = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); op = out.load(); k = shade(col, 0.18)
    for y in range(32):
        for x in range(32):
            if px[x, y][3]: op[x, y] = px[x, y]
            elif any(0 <= x + dx < 32 and 0 <= y + dy < 32 and px[x + dx, y + dy][3] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))): op[x, y] = k + (255,)
    return out

def make(H, tex):
    for key, name, col, glyph, sk in H:
        for sid, disp, tier, cls, desc, moves in sk:
            px = Image.new("RGB", (32, 32)); P = px.load(); cy = 13 if tier == 2 else 14
            lo_c, hi_c = shade(col, 1.9), shade(col, 0.4)
            for y in range(32):
                for x in range(32):
                    dx, dy = x - 15.5, y - cy; r = math.hypot(dx, dy)
                    if tier == 0: c = _mix(shade(col, 0.55), shade(col, 0.12), r / 20)
                    elif tier == 1: c = _mix(shade(col, 0.95), shade(col, 0.10), r / 16)
                    else:
                        c = _mix((58, 20, 88), (18, 8, 42), r / 19); ray = math.cos(8 * math.atan2(dy, dx))
                        if r < 12.5: c = _mix(shade(col, 0.9), shade(col, 0.25), r / 12.5)
                        elif r < 13.5: c = (168, 92, 16)
                        elif r < 17 and ray > .75 + (r - 12) * .06: c = _mix((255, 210, 90), (138, 63, 168), (r - 12) / 5)
                    P[x, y] = tuple(int(v) for v in c)
            im = px.convert("RGBA"); sp = _sprite(key, col, 0.72 if tier == 0 else 0.9 if tier == 1 else 0.98, tier)
            if tier == 2:   # a gold glow around the emblem
                g = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); gp = g.load(); sl = sp.load()
                for y in range(32):
                    for x in range(32):
                        if not sl[x, y][3] and any(0 <= x + dx < 32 and 0 <= y + dy < 32 and sl[x + dx, y + dy][3] for dx in (-2, -1, 0, 1, 2) for dy in (-2, -1, 0, 1, 2)): gp[x, y] = (255, 226, 130, 120)
                im.alpha_composite(g)
            im.alpha_composite(sp); P = im.load()
            if tier >= 1:    # sparks that rise (like the Summoner's pages)
                for x, y in ((4, 7), (27, 11), (6, 20), (25, 5)): P[x, y] = (255, 246, 200, 255)
            if tier == 2:    # a crown over the emblem
                for x in range(12, 20): P[x, 3] = (255, 214, 90, 255)
                for x, y in ((12, 2), (15, 1), (16, 1), (19, 2)): P[x, y] = (255, 232, 140, 255)
                P[15, 2] = P[16, 2] = (255, 90, 90, 255)
            lo, hi, dk = [(("d8dde6", "7c8696", "232830")), (shade(col, 1.9), shade(col, 0.9), shade(col, 0.25)), (("ffe9a0", "d98b1e", "4a2408"))][tier]
            lo = tuple(min(255, int(v)) for v in lo) if not isinstance(lo, str) else lo
            def hx(v): return v if not isinstance(v, str) else tuple(int(v[i:i + 2], 16) for i in (0, 2, 4))
            lo, hi, dk = hx(lo), hx(hi), hx(dk)
            for i in range(32):
                for q in ((i, 0), (0, i), (i, 31), (31, i)): P[q] = dk + (255,)
            for i in range(1, 31):
                P[i, 1] = P[1, i] = lo + (255,); P[i, 30] = P[30, i] = hi + (255,)
            if tier == 1:
                for q in ((2, 2), (29, 2), (2, 29), (29, 29)): P[q] = (255, 244, 190, 255)
            for xy in [(0, 0), (31, 0), (0, 31), (31, 31)]: im.putpixel(xy, (0, 0, 0, 0))
            im.save(os.path.join(tex, sid + ".png"))
