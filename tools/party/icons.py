"""Party skill icons: one hand-built emblem per hero (drawn large and shaded, then reduced to 32 px), a background in the hero's colour and a frame that shows the tier
(Extra: steel, Unique: gold with corner studs, Ultimate: gold double frame, rays and a crown). Used by gen_party.py."""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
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

GOLD, GOLD_D = (255, 214, 90, 255), (178, 128, 30, 255)

def comp(name, col):
    """One drawable part on its own 256 canvas. Hero emblems reuse emblem(); the rest are drawn here."""
    im = Image.new("RGBA", (S, S), (0, 0, 0, 0)); d = ImageDraw.Draw(im); W = (255, 255, 255, 255); K = (25, 20, 35, 255)
    if name in ("krena", "dogora", "cecile", "keel", "sophie", "formar", "merle", "luke", "rosalina", "igunomas", "shia"):
        import pixel_emblems; return pixel_emblems.draw(name).resize((S, S), Image.NEAREST)     # drawn pixel by pixel at 32 px, then blown up crisp so the reduction gives the same pixels back
    if name in ("ghost", "slash"):
        import pixel_emblems; return pixel_emblems.draw(name).resize((S, S), Image.NEAREST)
    if name == "burst":
        for a in range(0, 360, 20):
            r = math.radians(a); R = 124 if a % 40 == 0 else 86
            d.polygon([(128, 128), (128 + R * math.cos(r - 0.09), 128 + R * math.sin(r - 0.09)), (128 + R * math.cos(r + 0.09), 128 + R * math.sin(r + 0.09))], fill=shade(col, 1.5) + (255,))
    elif name == "flame":
        d.polygon([(128, 10), (196, 110), (206, 170), (170, 236), (86, 236), (50, 170), (60, 110), (96, 70)], fill=(214, 60, 20, 255))
        d.polygon([(128, 60), (180, 140), (184, 190), (150, 232), (106, 232), (72, 190), (80, 140)], fill=(255, 150, 30, 255))
        d.polygon([(128, 120), (162, 170), (150, 226), (106, 226), (94, 170)], fill=(255, 232, 120, 255))
    elif name == "halo": d.ellipse([20, 20, 236, 236], outline=GOLD, width=18); d.ellipse([34, 34, 222, 222], outline=GOLD_D, width=6)
    elif name == "wings":
        for sg in (-1, 1):
            for k in range(5):
                a = math.radians(-62 + k * 26); L = 118 + k * 4
                d.polygon([(128 + sg * 12, 150), (128 + sg * (12 + L * math.cos(a)), 150 + L * math.sin(a)), (128 + sg * (12 + (L - 14) * math.cos(a + 0.34)), 150 + (L - 14) * math.sin(a + 0.34))], fill=(255, 244, 200, 255) if k % 2 == 0 else (230, 200, 120, 255), outline=(120, 90, 40, 255))
    elif name == "crown":
        d.polygon([(40, 180), (40, 90), (88, 130), (128, 60), (168, 130), (216, 90), (216, 180)], fill=GOLD, outline=GOLD_D); d.rectangle([40, 180, 216, 210], fill=GOLD_D)
        for x, c in ((88, (230, 60, 60, 255)), (128, (80, 160, 255, 255)), (168, (230, 60, 60, 255))): d.ellipse([x - 12, 186, x + 12, 206], fill=c)
    elif name == "dragon":      # a dragon's face from the front: horns, slanted eyes, a wide snout
        d.polygon([(60, 90), (28, 14), (96, 64)], fill=(244, 236, 206, 255), outline=(120, 100, 70, 255)); d.polygon([(196, 90), (228, 14), (160, 64)], fill=(244, 236, 206, 255), outline=(120, 100, 70, 255))
        d.polygon([(128, 40), (200, 80), (216, 150), (176, 222), (80, 222), (40, 150), (56, 80)], fill=(60, 110, 200, 255), outline=(20, 40, 90, 255)); d.polygon([(128, 50), (176, 90), (128, 120), (80, 90)], fill=(90, 150, 230, 255))
        d.polygon([(66, 112), (112, 124), (100, 146), (58, 132)], fill=(255, 220, 60, 255), outline=K); d.polygon([(190, 112), (144, 124), (156, 146), (198, 132)], fill=(255, 220, 60, 255), outline=K)
        d.ellipse([78, 150, 178, 226], fill=(120, 170, 235, 255), outline=(20, 40, 90, 255), width=4); d.ellipse([100, 176, 116, 192], fill=K); d.ellipse([140, 176, 156, 192], fill=K)
        for x in (96, 124, 150): d.polygon([(x, 214), (x + 10, 214), (x + 5, 232)], fill=W)
    elif name == "ghost":
        d.pieslice([46, 30, 210, 190], 180, 360, fill=(190, 255, 220, 255)); d.rectangle([46, 110, 210, 200], fill=(190, 255, 220, 255))
        for i in range(4): d.polygon([(46 + i * 41, 200), (66 + i * 41, 236), (87 + i * 41, 200)], fill=(190, 255, 220, 255))
        d.ellipse([84, 92, 118, 138], fill=K); d.ellipse([138, 92, 172, 138], fill=K); d.ellipse([100, 150, 156, 178], fill=K)
    elif name == "seal":
        d.rectangle([76, 20, 180, 236], fill=(240, 226, 170, 255), outline=(120, 80, 30, 255), width=6); d.rectangle([92, 40, 164, 64], fill=(200, 40, 40, 255))
        d.line([(100, 90), (156, 90), (100, 140), (156, 140), (100, 190), (156, 190)], fill=(200, 40, 40, 255), width=10)
    elif name == "yinyang":
        d.ellipse([10, 10, 246, 246], fill=W, outline=K, width=10); d.pieslice([10, 10, 246, 246], 270, 90, fill=K)
        d.ellipse([69, 10, 187, 128], fill=W); d.ellipse([69, 128, 187, 246], fill=K); d.ellipse([112, 52, 144, 84], fill=K); d.ellipse([112, 172, 144, 204], fill=W)
    elif name == "chain":
        for i in range(4): d.rounded_rectangle([20 + i * 56, 98 + (i % 2) * 20, 92 + i * 56, 148 + (i % 2) * 20], 22, outline=(190, 196, 206, 255), width=12)
    elif name == "slash":       # a crescent of light cut through the air
        d.arc([-20, 30, 276, 330], 208, 332, fill=(240, 250, 255, 255), width=46); d.arc([0, 50, 256, 330], 214, 326, fill=(150, 215, 255, 255), width=16)
        d.polygon([(18, 120), (40, 84), (56, 106)], fill=(240, 250, 255, 255)); d.polygon([(238, 120), (216, 84), (200, 106)], fill=(240, 250, 255, 255))
    elif name == "fish":
        d.ellipse([40, 80, 190, 176], fill=(60, 150, 210, 255), outline=(20, 70, 120, 255), width=5); d.polygon([(180, 128), (240, 76), (240, 180)], fill=(40, 110, 180, 255))
        d.ellipse([70, 108, 90, 128], fill=W); d.ellipse([76, 112, 86, 124], fill=K); d.polygon([(100, 80), (140, 40), (150, 84)], fill=(40, 110, 180, 255))
    elif name == "eagle":
        d.polygon([(128, 90), (20, 60), (60, 120), (30, 170), (128, 140)], fill=(150, 100, 50, 255), outline=(70, 40, 20, 255)); d.polygon([(128, 90), (236, 60), (196, 120), (226, 170), (128, 140)], fill=(150, 100, 50, 255), outline=(70, 40, 20, 255))
        d.ellipse([100, 70, 156, 140], fill=(240, 240, 240, 255)); d.polygon([(128, 98), (150, 112), (128, 124)], fill=GOLD)
    elif name == "beam":
        d.rectangle([0, 104, 256, 152], fill=(120, 230, 255, 255)); d.rectangle([0, 118, 256, 138], fill=W)
    elif name == "mountain":
        d.polygon([(0, 230), (70, 90), (130, 190), (176, 120), (256, 230)], fill=(110, 94, 80, 255), outline=(50, 40, 34, 255)); d.polygon([(70, 90), (50, 130), (92, 130)], fill=W)
    elif name == "shield":
        d.polygon([(128, 20), (214, 50), (204, 150), (128, 236), (52, 150), (42, 50)], fill=shade(col, 0.8) + (255,), outline=(40, 40, 50, 255)); d.polygon([(128, 40), (192, 62), (184, 144), (128, 210)], fill=shade(col, 1.3) + (255,))
    elif name == "elements":
        for (x, y), c in zip(((70, 70), (186, 70), (70, 186), (186, 186)), ((240, 90, 30, 255), (130, 220, 255, 255), (250, 230, 60, 255), (255, 255, 255, 255))):
            d.ellipse([x - 44, y - 44, x + 44, y + 44], fill=c, outline=K, width=5); d.ellipse([x - 20, y - 24, x + 4, y - 6], fill=(255, 255, 255, 150))
    elif name == "swirl":
        for k in range(3):
            d.arc([30 + k * 20, 30 + k * 20, 226 - k * 20, 226 - k * 20], 20 + k * 60, 290 + k * 60, fill=(180, 80, 255, 255), width=14)
    elif name == "wave":
        for k in range(3): d.arc([-20, 150 + k * 28, 276, 290 + k * 6], 195, 345, fill=(150, 225, 255, 255), width=12)
    elif name == "note2":
        emblem(d, "rosalina", col)
    return im

# skill -> parts (back to front): (component, cx, cy, size) on the 256 canvas, size = the part's width as a share of the canvas
PLAN = {
 "limit_break": [("burst", 128, 128, 1.0), ("krena", 128, 134, 0.9)], "sword_saint": [("halo", 128, 120, 0.92), ("krena", 128, 130, 0.92)],
 "heavenly_rider_emperor": [("wings", 128, 120, 1.0), ("halo", 128, 128, 0.8), ("krena", 128, 132, 0.98), ("crown", 128, 30, 0.26)],
 "full_might": [("burst", 128, 128, 1.0), ("dogora", 128, 132, 0.9)], "berserk_axe": [("flame", 120, 136, 0.9), ("dogora", 132, 126, 0.92)],
 "annihilation_emperor": [("burst", 128, 128, 1.0), ("flame", 128, 150, 0.9), ("dogora", 128, 120, 0.88), ("crown", 128, 46, 0.34)],
 "small_meteor": [("cecile", 128, 128, 1.0)], "great_mage": [("elements", 128, 128, 0.78), ("cecile", 128, 128, 0.58)],
 "magic_emperor": [("halo", 128, 128, 1.0), ("cecile", 128, 128, 0.98), ("crown", 128, 38, 0.30)],
 "drops_of_god": [("keel", 128, 128, 1.0)], "saint": [("shield", 128, 132, 0.92), ("keel", 128, 126, 0.66)],
 "holy_emperor": [("wings", 128, 120, 1.0), ("keel", 128, 132, 0.78), ("halo", 128, 68, 0.36)],
 "great_spirit_manifestation": [("ghost", 128, 128, 0.9)], "spirit_caller": [("ghost", 170, 140, 0.56), ("sophie", 100, 134, 0.7)],
 "spirit_master": [("halo", 128, 128, 0.98), ("elements", 128, 128, 0.9), ("ghost", 128, 132, 0.62)],
 "arrow_of_light": [("beam", 128, 128, 1.0), ("formar", 128, 128, 0.96)], "eagle_bow": [("eagle", 128, 90, 0.7), ("formar", 128, 150, 0.8)],
 "bow_emperor": [("halo", 128, 128, 0.96), ("formar", 128, 130, 0.96)],
 "combine": [("chain", 128, 190, 1.0), ("merle", 128, 120, 0.82)], "golem_pilot": [("shield", 128, 130, 0.9), ("merle", 128, 126, 0.66)],
 "magic_rock_emperor": [("mountain", 128, 190, 1.0), ("beam", 128, 140, 1.0), ("merle", 128, 112, 0.7)],
 "hell_of_hunger": [("swirl", 128, 128, 1.0), ("luke", 128, 128, 0.7)], "curse_spirit_user": [("seal", 100, 128, 0.68), ("luke", 150, 132, 0.62)],
 "onmyoji": [("yinyang", 128, 128, 0.98), ("luke", 128, 128, 0.62), ("crown", 128, 32, 0.28)],
 "mermaid_songstress": [("wave", 128, 150, 1.0), ("rosalina", 128, 110, 0.78)], "song_princess": [("wave", 128, 160, 0.9), ("rosalina", 128, 116, 0.74), ("crown", 128, 36, 0.3)],
 "song_emperor": [("wings", 128, 120, 1.0), ("rosalina", 128, 130, 0.78), ("halo", 128, 124, 0.7)],
 "overlords_fierce_slash": [("wave", 128, 170, 0.9), ("slash", 128, 120, 1.0)], "fish_world_king": [("igunomas", 128, 126, 1.0)],
 "beast_god_fist": [("burst", 128, 128, 1.0), ("shia", 128, 132, 1.0)],
}

def _sprite(plan, col, scale=1.0):
    """The parts, drawn large, put together on a 256 canvas, reduced to 32 px with hard alpha, a few colours and a dark outline."""
    from PIL import ImageOps
    big = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    for name, cx, cy, size in plan:
        part = comp(name, col); box = part.getbbox()
        if not box: continue
        part = part.crop(box); k = size * S / max(part.size)
        part = part.resize((max(1, round(part.width * k)), max(1, round(part.height * k))), Image.LANCZOS)
        big.alpha_composite(part, (round(cx - part.width / 2), round(cy - part.height / 2)))
    n = max(8, round(32 * scale)); small = big.resize((n, n), Image.BOX)
    rgb = small.convert("RGB"); a = small.getchannel("A").point(lambda v: 255 if v > 100 else 0)
    spr = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); off = (32 - n) // 2
    layer = Image.new("RGBA", (n, n)); layer.paste(rgb, (0, 0)); layer.putalpha(a); spr.alpha_composite(layer, (off, off))
    px = spr.load(); out = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); op = out.load(); k = shade(col, 0.18)
    for y in range(32):
        for x in range(32):
            if px[x, y][3]: op[x, y] = px[x, y]
            elif any(0 <= x + dx < 32 and 0 <= y + dy < 32 and px[x + dx, y + dy][3] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))): op[x, y] = k + (255,)
    return out

BAYER = ((0, 8, 2, 10), (12, 4, 14, 6), (3, 11, 1, 9), (15, 7, 13, 5))

def _dither(a, b, t, x, y):
    """Mix colour a to b by t (0..1) the pixel-art way: a 4 x 4 ordered dither between the two, not a smooth blend."""
    return b if t * 16 > BAYER[y % 4][x % 4] + 0.5 else a

def _lit(sp, col):
    """Light from the upper left on the emblem: the lower right is darker, an edge facing the light gets a rim of light, a 2 px dither halo of the hero's colour sits outside."""
    px = sp.load(); out = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); op = out.load(); halo = []
    for y in range(32):
        for x in range(32):
            c = px[x, y]
            if c[3]:
                f = 1.16 - 0.30 * ((x + y) / 62.0)
                r, g, b = (min(255, int(v * f)) for v in c[:3])
                dark = sum(c[:3]) < 90                                    # the outline stays an outline
                if not dark and (x == 0 or y == 0 or px[x - 1, y][3] == 0 or px[x, y - 1][3] == 0): r, g, b = (min(255, v + 38) for v in (r, g, b))
                op[x, y] = (r, g, b, 255)
            elif any(0 <= x + dx < 32 and 0 <= y + dy < 32 and px[x + dx, y + dy][3] for dx in (-2, -1, 0, 1, 2) for dy in (-2, -1, 0, 1, 2)) and (x + y) % 2 == 0 and (x // 2 + y // 2) % 2 == 0:
                halo.append((x, y))
    return out

def make(H, tex):
    classic = os.path.join(tex, "classic", "party_v1"); os.makedirs(classic, exist_ok=True)
    for key, name, col, glyph, sk in H:
        for sid, disp, tier, cls, desc, moves in sk:
            old = os.path.join(tex, sid + ".png"); keep = os.path.join(classic, sid + ".png")
            if os.path.exists(old) and not os.path.exists(keep): Image.open(old).save(keep)      # the old picture stays as a backup (rule 2)
            px = Image.new("RGB", (32, 32)); P = px.load(); cy = 14
            tones = [shade(col, f) for f in ((0.13, 0.20, 0.28, 0.36) if tier == 1 else (0.09, 0.14, 0.20, 0.27) if tier == 0 else (0.12, 0.18, 0.25, 0.32))]
            if tier == 2: tones = [(18, 9, 38), (30, 14, 56), (44, 20, 76), (60, 30, 96)]
            for y in range(32):
                for x in range(32):
                    t = max(0.0, min(1.0, 1.0 - math.hypot(x - 15.5, y - cy) / 22.0))          # 1 in the middle, 0 at the corners
                    k = t * (len(tones) - 1); i = min(len(tones) - 2, int(k))
                    P[x, y] = tones[min(len(tones) - 1, int(k + 0.5))]                           # four clean bands, no noise
            im = px.convert("RGBA")
            sp = _lit(_sprite(PLAN[sid], col, 1.0), col)
            im.alpha_composite(sp); P = im.load()
            if tier >= 1:
                for x, y in ((4, 6), (27, 10), (5, 24), (26, 5)):           # four-point sparkles
                    for dx, dy in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)): P[x + dx, y + dy] = (255, 246, 210, 255) if (dx, dy) == (0, 0) else (200, 190, 150, 255)
            if tier == 2:
                for x in range(12, 20): P[x, 3] = (255, 214, 90, 255)
                for x, y in ((12, 2), (15, 1), (16, 1), (19, 2)): P[x, y] = (255, 232, 140, 255)
                P[15, 2] = P[16, 2] = (255, 90, 90, 255)
            lo, hi, dk = [((216, 221, 230), (124, 134, 150), (35, 40, 48)), (shade(col, 1.9), shade(col, 0.9), shade(col, 0.25)), ((255, 233, 160), (217, 139, 30), (74, 36, 8))][tier]
            lo, hi, dk = tuple(min(255, int(v)) for v in lo), tuple(int(v) for v in hi), tuple(int(v) for v in dk)
            for i in range(32):
                for q in ((i, 0), (0, i), (i, 31), (31, i)): P[q] = dk + (255,)
            for i in range(1, 31):
                P[i, 1] = P[1, i] = lo + (255,); P[i, 30] = P[30, i] = hi + (255,)
                P[i, 2] = P[2, i] = shade(lo, 0.75) + (255,); P[i, 29] = P[29, i] = shade(hi, 0.8) + (255,)
            for x in ((14, 17) if tier == 0 else (12, 15, 18) if tier == 1 else (10, 13, 16, 19, 21)):      # the ticks on the top edge, like the bar's frame
                if tier == 2 and x == 21: x = 22
                P[x, 1] = P[x + 1, 1] = (255, 255, 255, 255) if tier else lo + (255,)
            for xy in [(0, 0), (31, 0), (0, 31), (31, 31)]: im.putpixel(xy, (0, 0, 0, 0))
            im.save(old)
