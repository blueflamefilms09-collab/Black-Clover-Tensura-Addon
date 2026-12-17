"""KIT-B UR icons, pass 2 (owner feedback): keeps the 8 approved designs, redraws the rest so each reads as its skill. Usage: python3 gen_ur_icons_v2.py <out_dir> -> 256px masters."""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from icon_lib import *
import gen_ur_icons as U, gen_dawn_icons as D

CRI, DCR, GLD, YEL, ORG, RED, BLK = U.CRI, U.DCR, U.GLD, U.YEL, U.ORG, U.RED, U.BLK
ICE, WHT, SNW, DBL, NVY, STL = U.ICE, U.WHT, U.SNW, U.DBL, U.NVY, U.STL
DW, DG, DO, DC, DK, GL = D.WH, D.GO, D.OR, D.CR, D.DK, D.GL
PALE = hexc('FFF6DE'); STONE = hexc('5A4A48'); STONE2 = hexc('3A2E2E'); RED2 = hexc('E04050')

def fl(img, x, y, h, w, g=True):
    d = ImageDraw.Draw(img)
    if g: glow(img, lambda dd, c: flame(dd, x, y, h, w, c, c), ORG[:3] + (150,), 18)
    flame(ImageDraw.Draw(img), x, y, h, w, RED, ORG, YEL)

def minisun(img, x, y, r, n=8):
    glow(img, lambda dd, c: disc(dd, x, y, r + 14, c), DG[:3] + (170,), 10)
    d = ImageDraw.Draw(img); rays(d, x, y, r, r * 1.9, n, max(5, r // 4), DG); disc(d, x, y, r, DG); disc(d, x, y, int(r * .68), DW)

def figure(d, x, y, s, fill, eye=None):
    d.polygon([(x - 34 * s, y + 130 * s), (x - 44 * s, y + 20 * s), (x + 44 * s, y + 20 * s), (x + 34 * s, y + 130 * s)], fill=fill)
    disc(d, x, y - 10 * s, 36 * s, fill)
    if eye:
        disc(d, x - 13 * s, y - 14 * s, 6 * s, eye); disc(d, x + 13 * s, y - 14 * s, 6 * s, eye)

def wolf_body(d, x, y, s, fur, shade, eye, rot=0.0):
    """Leaping wolf, side view facing right (drawn about (x, y))."""
    def P(pts): return [(x + (px * math.cos(rot) - py * math.sin(rot)) * s, y + (px * math.sin(rot) + py * math.cos(rot)) * s) for px, py in pts]
    d.polygon(P([(-150, 10), (-60, -40), (60, -40), (120, -10), (140, 20), (60, 40), (-60, 40)]), fill=fur)            # torso
    d.polygon(P([(110, -30), (190, -10), (215, 25), (170, 40), (125, 20)]), fill=fur)                                  # head + muzzle
    d.polygon(P([(120, -28), (135, -80), (160, -22)]), fill=shade)                                                     # ear
    d.polygon(P([(-140, 0), (-250, -60), (-215, 10), (-150, 30)]), fill=shade)                                         # tail
    d.polygon(P([(70, 30), (190, 80), (210, 70), (95, 15)]), fill=fur); d.polygon(P([(-80, 30), (-170, 80), (-150, 90), (-55, 20)]), fill=fur)  # legs
    d.polygon(P([(-60, -40), (0, -70), (60, -40)]), fill=shade)
    pt = P([(165, 0)])[0]; disc(d, pt[0], pt[1], 7 * s, eye)

def scorch(d, y, col):
    d.ellipse([40, y, 472, y + 62], outline=col, width=12)

# ---------------- Embers ----------------
def e_caldera(img):
    d = ImageDraw.Draw(img)
    d.polygon([(10, 470), (130, 200), (210, 150), (302, 150), (382, 200), (502, 470)], fill=STONE)
    d.polygon([(130, 200), (210, 150), (302, 150), (382, 200), (330, 240), (180, 240)], fill=STONE2)
    d.ellipse([140, 190, 372, 270], fill=ORG); d.ellipse([170, 205, 342, 255], fill=YEL)
    d.polygon([(256, 215), (240, 160), (222, 215)], fill=STONE2); d.polygon([(224, 160), (288, 160), (280, 120), (232, 120)], fill=STONE2)  # tiny seat
    for x in (90, 150, 360, 420): d.line([(x, 470), (x + (30 if x < 256 else -30), 330)], fill=ORG, width=12)
    d.rectangle([10, 450, 502, 490], fill=DCR)
    U.phoenix(d, 256, 60, .35, RED, ORG, YEL, DCR) if False else phoenix(d, 256, 55, .38, RED, ORG, YEL, DCR)
def e_ward(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, C, 170, c), ORG[:3] + (120,), 26)
    d.polygon([(C, 90), (C + 130, 150), (C + 110, 330), (C, 430), (C - 110, 330), (C - 130, 150)], fill=DCR, outline=GLD, width=10)
    d.polygon([(C, 130), (C + 90, 170), (C + 76, 310), (C, 380), (C - 76, 310), (C - 90, 170)], fill=RED)
    flame(d, C, C + 10, 170, 100, ORG, YEL, hexc('FFF6DE'))
    for i in range(8): a = i * math.pi / 4 + .2; disc(d, C + math.cos(a) * 205, C + math.sin(a) * 205, 22, ORG); disc(d, C + math.cos(a) * 205, C + math.sin(a) * 205, 11, YEL)
def e_crown(img):
    d = ImageDraw.Draw(img)
    for r, a in ((235, 120), (195, 200)): d.ellipse([C - r, 320 - r * .42, C + r, 320 + r * .42], outline=ORG[:3] + (a,), width=14)
    rays(d, C, 230, 140, 240, 12, 12, YEL)
    d.polygon([(110, 360), (110, 240), (180, 300), (C, 190), (332, 300), (402, 240), (402, 360)], fill=GLD); d.rectangle([110, 340, 402, 390], fill=hexc('C89A2E'))
    for x in (110, C, 402): disc(d, x, 232 if x != C else 182, 16, RED)
    for x, h in ((140, 90), (C, 120), (372, 90)): fl(img, x, 170 - (40 if x == C else 0) - h // 3, h, 60)
def e_wall(img):
    d = ImageDraw.Draw(img); d.polygon([(20, 480), (80, 380), (432, 380), (492, 480)], fill=STONE2); d.line([(80, 380), (432, 380)], fill=ORG, width=10)
    for i, x in enumerate((70, 130, 190, 256, 322, 382, 442)): fl(img, x, 345 - (i % 3) * 30 - (50 if i == 3 else 0), 220 + (i % 2) * 50 + (60 if i == 3 else 0), 90)
    d.rectangle([20, 455, 492, 488], fill=DCR); d.line([(20, 455), (492, 455)], fill=ORG, width=8)
def e_chain(img):
    d = ImageDraw.Draw(img); pts = [(90, 140), (240, 300), (140, 410), (370, 400), (430, 120)]
    for i, p in enumerate(pts):
        glow(img, lambda dd, c, p=p: disc(dd, p[0], p[1], 60, c), ORG[:3] + (110,), 14)
    zz = lambda a, b: [a, ((a[0] + b[0]) / 2 + 24, (a[1] + b[1]) / 2 - 22), ((a[0] + b[0]) / 2 - 24, (a[1] + b[1]) / 2 + 22), b]
    for a, b in zip(pts, pts[1:]):
        z = zz(a, b); glow(img, lambda dd, c, z=z: dd.line(z, fill=c, width=34), ORG[:3] + (190,), 8); d.line(z, fill=ORG, width=20, joint='curve'); d.line(z, fill=YEL, width=7, joint='curve')
    for i, p in enumerate(pts): figure(d, p[0], p[1] - 10, .38, DCR if i else RED, YEL)
def e_meteor(img):
    d = ImageDraw.Draw(img)
    for (x, y, r) in ((170, 130, 52), (360, 215, 44), (240, 345, 62)):
        for k in range(4): d.line([(x - 90 - k * 18, y - 120 + k * 8), (x, y)], fill=ORG[:3] + (180 - k * 40,), width=int(r * (1.1 - k * .18)))
        glow(img, lambda dd, c, x=x, y=y, r=r: disc(dd, x, y, r + 18, c), ORG[:3] + (190,), 12)
        disc(d, x, y, r, STONE2); disc(d, x, y, r - 10, DCR); d.polygon([(x - r // 2, y - r // 3), (x, y - r // 2), (x + r // 3, y)], fill=ORG); disc(d, x + r // 3, y + r // 4, r // 4, YEL)
    scorch(d, 430, ORG); d.line([(120, 462), (200, 440), (260, 475), (330, 450), (400, 468)], fill=RED, width=8)
def e_tears(img):
    d = ImageDraw.Draw(img)
    disc(d, 200, 120, 54, RED); d.polygon([(246, 112), (330, 132), (250, 140)], fill=YEL); disc(d, 214, 110, 8, PALE)
    for i in (-1, 0, 1): d.polygon([(190 + i * 22, 74), (204 + i * 22, 74), (180 + i * 36, 6)], fill=ORG)
    d.polygon([(150, 160), (250, 160), (210, 240)], fill=RED)
    glow(img, lambda dd, c: dd.polygon([(256, 250), (360, 400), (256, 490), (152, 400)], fill=c), GLD[:3] + (190,), 20)
    d.polygon([(256, 250), (350, 395), (256, 480), (162, 395)], fill=GLD); d.polygon([(256, 285), (320, 395), (256, 455), (198, 395)], fill=PALE)
    d.rectangle([240, 340, 272, 440], fill=RED); d.rectangle([205, 375, 307, 405], fill=RED)
    for (x, y) in ((400, 180), (120, 330), (410, 400)): rays(d, x, y, 0, 34, 4, 7, YEL, .78)
def e_lance(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: dd.line([(30, 470), (440, 70)], fill=c, width=70), ORG[:3] + (170,), 20)
    ang = -math.pi / 4
    d.polygon([(40, 480), (60, 440), (400, 100), (440, 140), (80, 500)], fill=hexc('FFF1D0'))
    d.polygon([(60, 470), (70, 450), (410, 110), (425, 125), (85, 480)], fill=YEL)
    d.polygon([(450, 30), (500, 80), (430, 160), (370, 100)], fill=hexc('FFFFFF')); d.polygon([(450, 55), (480, 82), (436, 130), (400, 98)], fill=ORG)
    for t in range(6):
        x = 70 + t * 58; y = 450 - t * 58; flame(d, x + 24, y - 24, 70, 40, RED, ORG, YEL)
def e_ult(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, 330, 230, c), ORG[:3] + (130,), 40)
    d.pieslice([20, 300, 492, 640], 180, 360, fill=DCR); d.pieslice([70, 340, 442, 640], 180, 360, fill=RED); d.pieslice([130, 380, 382, 640], 180, 360, fill=ORG)
    rays(d, C, 330, 130, 250, 12, 14, YEL)
    phoenix(d, C, 150, 1.35, RED, ORG, YEL, DCR)

# ---------------- Winterfang ----------------
def blade_curve(d, pts, w, fill, edge):
    d.line(pts, fill=fill, width=w, joint='curve'); d.line(pts, fill=edge, width=max(4, w // 4), joint='curve')
def crescent_blade(d, cx, cy, r, a0, a1, w, fill, edge):
    d.arc([cx - r, cy - r, cx + r, cy + r], a0, a1, fill=fill, width=w)
    n = 6
    for i in range(n):
        a = math.radians(a0 + (a1 - a0) * (i + .5) / n); x, y = cx + math.cos(a) * (r - w / 2), cy + math.sin(a) * (r - w / 2)
        d.polygon([(x + math.cos(a) * 4, y + math.sin(a) * 4), (x - math.sin(a) * 16, y + math.cos(a) * 16), (x - math.cos(a) * 30, y - math.sin(a) * 30)], fill=edge)
def w_blizzard(img):
    d = ImageDraw.Draw(img); d.ellipse([30, 300, 482, 480], outline=ICE, width=12)
    for k in range(5):
        r = 200 - k * 34; d.arc([C - r, 250 - r * .75, C + r, 250 + r * .75], 20 + k * 70, 250 + k * 70, fill=(WHT, ICE, SNW, DBL, WHT)[k], width=22)
    for (x, y, r) in ((110, 120, 44), (410, 150, 38), (400, 380, 40), (120, 380, 36)): snowflake(d, x, y, r, 9, SNW)
    snowflake(d, C, 250, 52, 10, SNW)
def bez(p0, p1, p2, n=40):
    return [((1 - t) ** 2 * p0[0] + 2 * (1 - t) * t * p1[0] + t * t * p2[0], (1 - t) ** 2 * p0[1] + 2 * (1 - t) * t * p1[1] + t * t * p2[1]) for t in [i / n for i in range(n + 1)]]
def fang_blade(img, p0, p1, p2, w):
    pts = bez(p0, p1, p2); d = ImageDraw.Draw(img)
    glow(img, lambda dd, c: dd.line(pts, fill=c, width=int(w * 1.6)), ICE[:3] + (170,), 14)
    for i, (x, y) in enumerate(pts):
        r = w * (0.25 + 0.75 * math.sin(math.pi * (i + 1) / (len(pts) + 1))); disc(d, x, y, r, SNW)
    for i in range(4, len(pts) - 4, 5):
        (x, y), (x2, y2) = pts[i], pts[i + 1]; nx, ny = -(y2 - y), (x2 - x); l = math.hypot(nx, ny) or 1; nx, ny = nx / l, ny / l
        r = w * (0.25 + 0.75 * math.sin(math.pi * (i + 1) / (len(pts) + 1)))
        d.polygon([(x - (x2 - x) * 1.6, y - (y2 - y) * 1.6), (x + (x2 - x) * 1.6, y + (y2 - y) * 1.6), (x + nx * (r + 30), y + ny * (r + 30))], fill=ICE)
def w_rend(img):
    fang_blade(img, (50, 60), (330, 150), (450, 470), 34); fang_blade(img, (462, 60), (182, 150), (62, 470), 34)
    d = ImageDraw.Draw(img); disc(d, C, 250, 26, hexc('FFFFFF'))
    for (x, y) in ((90, 440), (420, 440)): snowflake(d, x, y, 30, 7, SNW)
def w_maw(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, 260, 200, c), ICE[:3] + (110,), 40)
    d.polygon([(20, 20), (492, 20), (492, 190), (20, 190)], fill=hexc('CFEFFF'))
    d.polygon([(20, 492), (492, 492), (492, 330), (20, 330)], fill=hexc('B8E6FF'))
    for i in range(7): x = 50 + i * 68; d.polygon([(x - 28, 190), (x + 28, 190), (x, 290)], fill=SNW); d.polygon([(x - 28, 330), (x + 28, 330), (x, 232)], fill=SNW)
    disc(d, C, 260, 38, DBL); figure(d, C, 262, .26, NVY, ICE)
    for sx in (-1, 1): d.polygon([(C + sx * 150, 50), (C + sx * 215, 20), (C + sx * 200, 100)], fill=ICE)
def w_barrage(img):
    d = ImageDraw.Draw(img); disc(d, 70, C, 50, hexc('E8F6FF')); [d.polygon([(70 + i * 12 - 18, C - 40 + i * 26), (50, C - 20 + i * 18), (30, C)], fill=SNW) for i in range(0)]
    for k, (ex, ey) in enumerate(((440, 60), (470, 150), (480, 250), (470, 350), (440, 450), (400, 255))):
        d.line([(80, C), (ex - 60, ey)], fill=ICE[:3] + (110,), width=14)
        glow(img, lambda dd, c, ex=ex, ey=ey: disc(dd, ex - 30, ey, 36, c), ICE[:3] + (150,), 10)
        ang = math.atan2(ey - C, ex - 80); sh = Image.new('RGBA', (S, S), (0, 0, 0, 0)); sd = ImageDraw.Draw(sh); shard(sd, ex - 40, ey, 66, 26, SNW, ICE)
        over(img, sh.rotate(-math.degrees(ang) - 90 + 90, center=(ex - 40, ey)))
    for i in range(3): d.polygon([(40 + i * 8, C - 50 + i * 40), (100, C - 30 + i * 30), (60, C - 20 + i * 36)], fill=STL)
def w_slash(img):
    d = ImageDraw.Draw(img)
    for i in range(4): d.line([(20, 330 + i * 44), (200 - i * 20, 330 + i * 44)], fill=ICE[:3] + (200 - i * 40,), width=14)
    glow(img, lambda dd, c: dd.arc([60, 20, 520, 480], 200, 330, fill=c, width=60), ICE[:3] + (190,), 16)
    crescent_blade(d, 290, 260, 240, 205, 335, 40, SNW, ICE)
    wolf_body(d, 140, 330, .52, WHT, STL, ICE, rot=-.25)
    for i in range(4): shard(d, 330 + i * 34, 440 - i * 4, 34, 14, hexc('9ADCFF'), SNW)
def w_leap(img):
    d = ImageDraw.Draw(img); d.arc([30, 180, 482, 760], 205, 335, fill=ICE[:3] + (200,), width=20)
    wolf_body(d, 256, 200, .75, WHT, STL, ICE, rot=-.2)
    d.ellipse([70, 410, 442, 490], outline=ICE, width=16); d.ellipse([140, 425, 372, 475], outline=SNW, width=8)
    for i in range(5): a = math.radians(210 + i * 30); shard(d, C + math.cos(a) * 190, 450 + math.sin(a) * 50 - 10, 36, 14, SNW, ICE)
def w_howl(img):
    d = ImageDraw.Draw(img)
    mask = crescent(None, 400, 110, 74, 40, 0) if False else None
    big = Image.new('L', (S, S), 0); ImageDraw.Draw(big).ellipse([326, 36, 474, 184], fill=255); cut = Image.new('L', (S, S), 0); ImageDraw.Draw(cut).ellipse([362, 26, 510, 174], fill=255)
    paste_mask(img, Image.composite(Image.new('L', (S, S), 0), big, cut), SNW)
    d.polygon([(60, 500), (60, 340), (120, 260), (110, 160), (150, 140), (170, 220), (250, 190), (330, 120), (310, 200), (250, 260), (230, 330), (250, 500)], fill=WHT)
    d.polygon([(110, 160), (130, 100), (150, 140)], fill=STL); d.line([(150, 250), (240, 200)], fill=NVY, width=8); d.polygon([(140, 210), (175, 205), (160, 230)], fill=ICE)
    for i, r in enumerate((90, 150, 210)): d.arc([320 - r, 120 - r, 320 + r, 120 + r], 280, 360, fill=ICE[:3] + (255 - i * 60,), width=14)
    for (x, y) in ((420, 300), (80, 100), (440, 440)): snowflake(d, x, y, 34, 7, SNW)
def w_prison(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: dd.polygon([(256, 10), (460, 130), (470, 400), (256, 500), (50, 400), (60, 130)], fill=c), ICE[:3] + (150,), 20)
    d.polygon([(256, 10), (460, 130), (470, 400), (256, 500), (50, 400), (60, 130)], fill=hexc('9ADCFF'), outline=SNW, width=10)
    d.polygon([(256, 60), (410, 150), (256, 260), (110, 150)], fill=hexc('D8F6FF')); d.polygon([(110, 150), (256, 260), (256, 470), (80, 390)], fill=hexc('7ACCF6'))
    figure(d, 256, 190, .85, hexc('2A4A8A'), SNW)
    d.line([(256, 260), (256, 470)], fill=SNW, width=6); d.line([(256, 260), (440, 160)], fill=SNW, width=5); d.line([(180, 100), (256, 190)], fill=SNW, width=4)
def w_call(img):
    d = ImageDraw.Draw(img); d.ellipse([20, 420, 492, 490], outline=ICE, width=14)
    for (x, y, s, col) in ((256, 190, 1.0, WHT), (110, 300, .72, hexc('BFEFFF')), (402, 300, .72, hexc('BFEFFF'))):
        glow(img, lambda dd, c, x=x, y=y: disc(dd, x, y, 90, c), ICE[:3] + (90,), 16); wolf_head(ImageDraw.Draw(img), x, y, s * .8, col, STL, SNW)
    for x in (70, 256, 442): d.polygon([(x - 18, 470), (x + 18, 470), (x, 400)], fill=ICE)
def w_pounce(img):
    d = ImageDraw.Draw(img)
    for x in (340, 410, 480): glow(img, lambda dd, c, x=x: dd.polygon([(x, 10), (x + 22, 10), (x + 70, 500), (x + 40, 500)], fill=c), ICE[:3] + (140,), 8); d.polygon([(x, 10), (x + 22, 10), (x + 70, 500), (x + 40, 500)], fill=ICE); d.polygon([(x + 6, 10), (x + 12, 10), (x + 50, 500), (x + 44, 500)], fill=SNW)
    d.polygon([(90, 400), (60, 330), (110, 250), (260, 235), (330, 300), (320, 420), (240, 480), (140, 470)], fill=WHT)
    for (x, y, r) in ((90, 245, 34), (160, 190, 38), (240, 188, 38), (312, 235, 34)):
        disc(d, x, y, r, WHT); d.polygon([(x - r // 2, y - r + 6), (x + r // 2, y - r + 6), (x + 6, y - r - 66), (x - 6, y - r - 56)], fill=STL)
        d.polygon([(x - 8, y - r - 8), (x + 8, y - r - 8), (x + 2, y - r - 64)], fill=SNW)
    disc(d, 200, 360, 62, hexc('8AAAD8')); [disc(d, x, y, 22, hexc('8AAAD8')) for (x, y) in ((120, 290), (200, 275), (280, 295))]
# ---------------- Dawnbreaker ----------------
def d_judgement(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: dd.polygon([(C - 80, 120), (C + 80, 120), (C + 40, 440), (C - 40, 440)], fill=c), DG[:3] + (210,), 28)
    D.sun(img, C, 100, 60, 14)
    d = ImageDraw.Draw(img)
    d.polygon([(C - 66, 150), (C + 66, 150), (C + 30, 420), (C, 480), (C - 30, 420)], fill=DW); d.polygon([(C - 22, 150), (C + 22, 150), (C + 10, 430), (C, 462), (C - 10, 430)], fill=DG)
    d.rectangle([C - 110, 138, C + 110, 160], fill=DG)
    d.ellipse([30, 440, 482, 500], outline=DG, width=12); d.ellipse([110, 455, 402, 490], outline=DW, width=6)
    for x in (70, 440): d.line([(x, 470), (x + (30 if x < 256 else -30), 400)], fill=DG, width=8)
def d_cleave(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: dd.arc([-80, 60, 480, 560], 225, 345, fill=c, width=90), DG[:3] + (200,), 22)
    big = Image.new('L', (S, S), 0); ImageDraw.Draw(big).ellipse([-40, 60, 520, 620], fill=255); cut = Image.new('L', (S, S), 0); ImageDraw.Draw(cut).ellipse([-10, 150, 520, 700], fill=255)
    arc = Image.composite(Image.new('L', (S, S), 0), big, cut); paste_mask(img, arc, DW); paste_mask(img, arc.filter(ImageFilter.MinFilter(13)), DC)
    d = ImageDraw.Draw(img)
    sw = canvas(); sd = ImageDraw.Draw(sw); sword(sd, 100, 400, 280, DW, DG, DG, DK, bw=20)
    over(img, sw.rotate(-40, center=(100, 400)))
    for i in range(5): d.polygon([(250 + i * 50, 120 - i * 6), (262 + i * 50, 150 - i * 6), (238 + i * 50, 150 - i * 6)], fill=DG)
def d_verdict(img):
    d = ImageDraw.Draw(img); figure(d, C, 290, 1.3, hexc('4A3A32'))
    for r, c in ((170, DO), (110, DG)): ring(d, C, 300, r, 14, c)
    for a in (0, 90, 180, 270): rr = math.radians(a); line(d, (C + math.cos(rr) * 110, 300 + math.sin(rr) * 110), (C + math.cos(rr) * 230, 300 + math.sin(rr) * 230), 16, DO)
    for x in (140, C, 372): minisun(img, x, 70, 34, 8)
    d = ImageDraw.Draw(img); blade_v(img, C, 300, 150, 12) if False else None
def d_dive(img):
    d = ImageDraw.Draw(img)
    for i in range(5): d.line([(C - 120 + i * 60, 10), (C - 40 + i * 20, 200)], fill=GL[:3] + (150,), width=16)
    feather_wing(d, 230, 190, 6, 190, DW, DG, -1, 1.5); feather_wing(d, 282, 190, 6, 190, DW, DG, 1, 1.5)
    figure(d, C, 215, .95, hexc('E8E0D0'), None); d.polygon([(C - 14, 260), (C + 14, 260), (C + 8, 470), (C - 8, 470)], fill=DW); d.rectangle([C - 60, 330, C + 60, 346], fill=DG)
    glow(img, lambda dd, c: disc(dd, C, 150, 40, c), DG, 16)
    for r, a in ((220, 230), (150, 160)): d.ellipse([C - r, 460 - r * .17, C + r, 460 + r * .17], outline=DG[:3] + (a,), width=12)
def d_oath(img):
    D.sun(img, C, 190, 130, 16); d = ImageDraw.Draw(img)
    feather_wing(d, 190, 250, 6, 200, DW, DG, -1, 1.4); feather_wing(d, 322, 250, 6, 200, DW, DG, 1, 1.4)
    d.polygon([(C - 18, 60), (C + 18, 60), (C + 14, 420), (C, 470), (C - 14, 420)], fill=DW); d.polygon([(C - 6, 70), (C + 6, 70), (C + 5, 410), (C, 440), (C - 5, 410)], fill=DG)
    d.rectangle([C - 78, 400, C + 78, 424], fill=DG); d.rectangle([C - 10, 424, C + 10, 490], fill=DK); disc(d, C, 496, 16, DG)
def d_smite(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: dd.polygon([(C - 60, 0), (C + 60, 0), (C + 110, 420), (C - 110, 420)], fill=c), DG[:3] + (210,), 26)
    d.polygon([(C - 70, 0), (C + 70, 0), (C + 120, 420), (C - 120, 420)], fill=DW); d.polygon([(C - 30, 0), (C + 30, 0), (C + 50, 420), (C - 50, 420)], fill=DC)
    disc(d, C, 330, 56, hexc('D8D0C0')); d.rectangle([C - 34, 360, C + 34, 400], fill=hexc('D8D0C0')); disc(d, C - 20, 325, 14, DK); disc(d, C + 20, 325, 14, DK)
    for r, a in ((210, 255), (140, 200)): d.ellipse([C - r, 440 - r * .22, C + r, 440 + r * .22], outline=DG[:3] + (a,), width=14)
def d_rally(img):
    d = ImageDraw.Draw(img); d.rectangle([C - 8, 40, C + 8, 380], fill=DK); disc(d, C, 36, 20, DG)
    d.polygon([(C + 8, 60), (C + 190, 100), (C + 140, 165), (C + 190, 230), (C + 8, 260)], fill=DO); d.polygon([(C + 8, 60), (C + 190, 100), (C + 140, 165), (C + 8, 165)], fill=DG)
    disc(d, C + 90, 160, 34, DW); rays(d, C + 90, 160, 34, 56, 8, 7, DW)
    for x, s in ((90, .58), (190, .5), (400, .55)): figure(d, x, 330, s, hexc('E8E0D0')); d.line([(x, 285), (x + 30, 220)], fill=DG, width=10)
    for r, a in ((200, 200), (150, 140)): d.arc([C - r, 300 - r * .5, C + r, 300 + r * .5], 190, 350, fill=DG[:3] + (a,), width=10)
def d_volley(img):
    d = ImageDraw.Draw(img)
    for i, (x0, ang) in enumerate(((110, -.55), (200, -.2), (300, .15))):
        x1 = x0 + 220 + i * 40; y0 = 460; L = 380
        sh = canvas(); sd = ImageDraw.Draw(sh)
        glow(sh, lambda dd, c: dd.line([(256, 440), (256, 100)], fill=c, width=30), DG[:3] + (180,), 12)
        sd.polygon([(256, 40), (232, 110), (280, 110)], fill=DW); sd.rectangle([248, 110, 264, 440], fill=DW); sd.rectangle([252, 110, 260, 440], fill=DG); disc(sd, 256, 450, 22, DG); disc(sd, 256, 450, 10, DW)
        over(img, sh.resize((int(S * .8), int(S * .8))).rotate(-math.degrees(ang) * 1.1 - 12 + (i - 1) * 8, center=(S * .4, S * .4)).crop((0, 0, S, S)) if False else sh.rotate(-30 + i * 30, center=(256, 450)))
    minisun(img, C, 470, 40, 10)
def d_wing(img):
    d = ImageDraw.Draw(img)
    for i in range(4): d.line([(20, 150 + i * 70), (190 - i * 25, 150 + i * 70)], fill=GL[:3] + (190 - i * 30,), width=14)
    feather_wing(d, 270, 330, 7, 240, DW, DG, 1, 1.6); feather_wing(d, 270, 330, 6, 190, DC, DG, 1, 1.3); feather_wing(d, 270, 330, 5, 140, DW, DG, 1, 1.1)
    for i in range(4): d.polygon([(20 + i * 30, 400 + i * 20), (60 + i * 30, 380 + i * 20), (40 + i * 30, 420 + i * 20)], fill=DW)
    disc(d, 270, 330, 28, DG)

NEW = {
 'ember_caldera_throne': e_caldera, 'ember_cinder_ward': e_ward, 'ember_crown_flare': e_crown, 'ember_flame_wall': e_wall, 'ember_inferno_chain': e_chain,
 'ember_meteor_rain': e_meteor, 'ember_phoenix_tears': e_tears, 'ember_pyre_lance': e_lance, 'ember_rise_of_the_great_phoenix': e_ult,
 'winter_blizzard_circle': w_blizzard, 'winter_fang_rend': w_rend, 'winter_fimbulwinter_maw': w_maw, 'winter_frost_barrage': w_barrage, 'winter_glacier_fang_slash': w_slash,
 'winter_hoarfrost_leap': w_leap, 'winter_howl_of_the_white': w_howl, 'winter_ice_prison': w_prison, 'winter_pack_call': w_call, 'winter_pounce_rend': w_pounce,
 'dawn_dawnlight_judgement': d_judgement, 'dawn_daybreak_cleave': d_cleave, 'dawn_lightbringers_verdict': d_verdict, 'dawn_morning_star_dive': d_dive,
 'dawn_oath_of_first_light': d_oath, 'dawn_radiant_smite': d_smite, 'dawn_rally_of_dawn': d_rally, 'dawn_sunlance_volley': d_volley, 'dawn_wingbeat_charge': d_wing,
}
KEEP = {  # approved by the owner (designs unchanged, exported at 64px)
 'ember_phoenix_covenant': U.e_unique, 'ember_phoenix_dart': U.e_dart, 'ember_phoenix_dive': U.e_dive, 'winter_white_hunt': U.w_hunt, 'winter_pack_alpha': U.w_unique,
 'dawn_aegis_of_morning': D.aegis, 'dawn_eternal_daybreak': D.domain, 'dawn_solar_flare': D.flare,
}
THEME = {'ember': (hexc('7A1A12'), hexc('1E0A0C'), hexc('E8B84C'), hexc('B03A1E')), 'winter': (hexc('2A5A9A'), hexc('0A1430'), hexc('8EE8FF'), hexc('2A6ACE')), 'dawn': (hexc('B8641E'), hexc('2A1608'), hexc('F0BE46'), hexc('FC7A2E'))}
if __name__ == '__main__':
    out = sys.argv[1]; os.makedirs(out, exist_ok=True)
    for table, scale in ((KEEP, .80), (NEW, .86)):
        for k, fn in table.items():
            im = canvas(); fn(im); i, o, b1, b2 = THEME[k.split('_')[0]]
            tile(im, i, o, b1, b2, scale=scale).convert('RGB').resize((256, 256), Image.LANCZOS).convert('RGBA').save(os.path.join(out, k + '.png'))
    print(len(KEEP) + len(NEW), 'masters')
