"""Archmage of Embers + Winterfang kit icons (24). Usage: python3 gen_ur_icons.py <out_dir>"""
import sys, os, math
from icon_lib import *

# --- Embers ---
CRI, DCR, GLD, YEL, ORG, RED, BLK = hexc('B01C24'), hexc('6E101C'), hexc('E8B84C'), hexc('FFD84A'), hexc('FF8A2A'), hexc('E0301E'), hexc('1A1014')
def fl(img, x, y, h, w): d = ImageDraw.Draw(img); glow(img, lambda dd, c: flame(dd, x, y, h, w, c, c), ORG[:3] + (150,), 20); flame(d, x, y, h, w, RED, ORG, YEL)
def e_unique(img): d = ImageDraw.Draw(img); ring(d, C, C, 215, 20, GLD); phoenix(d, C, C - 10, 1.0, RED, ORG, YEL, DCR)
def e_dart(img): d = ImageDraw.Draw(img); glow(img, lambda dd, c: dd.line([(40, 470), (380, 150)], fill=c, width=40), ORG[:3] + (170,), 18); phoenix(d, 320, 200, .55, RED, ORG, YEL, DCR); [flame(d, 120 + i * 60, 400 - i * 55, 70 - i * 8, 36, RED, ORG, YEL) for i in range(3)]
def e_ward(img):
    d = ImageDraw.Draw(img); ring(d, C, C, 160, 10, DCR)
    for i in range(6): a = i * math.pi / 3; fl(img, C + math.cos(a) * 160, C + math.sin(a) * 160 - 20, 110, 70)
    disc(d, C, C, 40, GLD); disc(d, C, C, 22, BLK)
def e_crown(img):
    d = ImageDraw.Draw(img); ring(d, C, C + 30, 190, 14, ORG); ring(d, C, C + 30, 130, 10, YEL)
    d.rectangle([C - 110, C + 40, C + 110, C + 80], fill=GLD)
    for i, dx in enumerate((-90, -45, 0, 45, 90)): fl(img, C + dx, C - 20 - (30 if i == 2 else 0), 150 if i == 2 else 110, 56)
def e_lance(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: dd.polygon([(30, 480), (60, 450), (470, 60), (440, 30)], fill=c), ORG[:3] + (190,), 20)
    d.polygon([(30, 480), (70, 470), (480, 40), (450, 30), (50, 440)], fill=ORG); d.polygon([(40, 470), (60, 465), (470, 45), (455, 38)], fill=hexc('FFF6DE')); flame(d, 460, 50, 70, 50, RED, ORG, YEL)
def e_meteor(img):
    d = ImageDraw.Draw(img)
    for i, (x, y) in enumerate(((150, 120), (310, 200), (220, 320))):
        line(d, (x - 90, y - 110), (x, y), 34, ORG[:3] + (150,)); glow(img, lambda dd, c, x=x, y=y: disc(dd, x, y, 50, c), ORG[:3] + (180,), 14); disc(d, x, y, 44, DCR); disc(d, x, y, 30, ORG); disc(d, x - 6, y - 6, 14, YEL)
    d.ellipse([60, 420, 452, 500], outline=ORG, width=14); d.ellipse([150, 440, 362, 485], outline=YEL, width=8)
def e_dive(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: dd.line([(420, 40), (230, 280)], fill=c, width=50), ORG[:3] + (150,), 20)
    phoenix(d, 250, 200, .8, RED, ORG, YEL, DCR); d.ellipse([70, 440, 442, 500], outline=ORG, width=14)
def e_wall(img):
    for i, x in enumerate((90, 190, 290, 390)): fl(img, x + 20, 330 - (i % 2) * 40, 250 + (i % 2) * 60, 110)
    d = ImageDraw.Draw(img); d.rectangle([40, 440, 470, 470], fill=DCR)
def e_tears(img):
    fl(img, C, 160, 200, 130); d = ImageDraw.Draw(img)
    d.polygon([(C, 270), (C + 70, 380), (C + 40, 450), (C - 40, 450), (C - 70, 380)], fill=GLD); d.polygon([(C, 300), (C + 36, 380), (C + 20, 425), (C - 20, 425), (C - 40, 380)], fill=hexc('FFF6DE'))
def e_chain(img):
    d = ImageDraw.Draw(img); pts = [(90, 400), (190, 290), (150, 200), (270, 140), (330, 60)]
    glow(img, lambda dd, c: dd.line(pts, fill=c, width=34), ORG[:3] + (190,), 14); d.line(pts, fill=ORG, width=22, joint='curve'); d.line(pts, fill=YEL, width=8, joint='curve')
    for p in pts: disc(d, p[0], p[1], 34, RED); disc(d, p[0], p[1], 18, YEL)
def e_throne(img):
    d = ImageDraw.Draw(img); d.polygon([(20, 420), (120, 250), (392, 250), (492, 420)], fill=DCR)
    d.pieslice([100, 330, 412, 470], 0, 180, fill=hexc('FF5A1A')); d.pieslice([170, 350, 342, 450], 0, 180, fill=YEL)
    for x in (110, 200, 312, 400): fl(img, x, 220, 160, 70)
def e_ult(img):
    glow(img, lambda dd, c: disc(dd, C, C, 220, c), ORG[:3] + (110,), 40); d = ImageDraw.Draw(img)
    rays(d, C, C, 150, 250, 10, 18, RED); phoenix(d, C, C - 30, 1.3, RED, ORG, YEL, DCR)

# --- Winterfang ---
ICE, WHT, SNW, DBL, NVY, STL = hexc('6EE0FF'), hexc('E8EEFA'), hexc('FFFFFF'), hexc('2478E6'), hexc('162454'), hexc('C8D8EC')
def w_unique(img): d = ImageDraw.Draw(img); snowflake(d, C, C, 235, 16, ICE); disc(d, C, C, 118, NVY); wolf_head(d, C, C - 4, .75, WHT, STL, ICE)
def w_rend(img):
    d = ImageDraw.Draw(img)
    for sgn in (-1, 1):
        pts = [(C - sgn * 190, 60), (C - sgn * 40, 200), (C + sgn * 130, 450)]
        glow(img, lambda dd, c, p=pts: dd.line(p, fill=c, width=40), ICE[:3] + (170,), 14); d.line(pts, fill=SNW, width=30, joint='curve'); d.line(pts, fill=ICE, width=10, joint='curve')
        for p in pts[1:]: shard(d, p[0] + sgn * 20, p[1] - 30, 40, 22, WHT, ICE)
def w_leap(img):
    d = ImageDraw.Draw(img); d.arc([40, 100, 472, 700], 200, 340, fill=ICE, width=22)
    for (x, y, r) in ((C, 360, 56), (C - 90, 400, 36), (C + 90, 410, 36)): disc(d, x, y, r, WHT)
    for (x, y) in ((C - 50, 290), (C + 50, 290), (C - 120, 345), (C + 120, 355)): disc(d, x, y, 22, WHT)
    d.ellipse([70, 450, 442, 500], outline=ICE, width=14)
def w_howl(img):
    wolf_head(ImageDraw.Draw(img), 160, 280, 1.0, WHT, STL, ICE, open_jaw=True); d = ImageDraw.Draw(img)
    for i, r in enumerate((120, 200, 280)): d.arc([200 - r + 60, 330 - r, 200 + r + 60, 330 + r], -60, 25, fill=ICE[:3] + (255 - i * 60,), width=16)
def w_slash(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: dd.line([(40, 460), (470, 50)], fill=c, width=60), ICE[:3] + (150,), 18)
    d.polygon([(40, 470), (80, 440), (470, 50), (440, 120), (200, 330)], fill=SNW); d.polygon([(60, 462), (90, 446), (460, 56), (445, 96)], fill=ICE)
    for i in range(5): shard(d, 190 + i * 55, 330 - i * 58, 36, 18, DBL, ICE)
def w_barrage(img):
    d = ImageDraw.Draw(img)
    for i, (x, y, a) in enumerate(((120, 380, -30), (230, 340, -10), (340, 320, 10), (150, 220, -20), (260, 170, 0), (370, 130, 20))):
        glow(img, lambda dd, c, x=x, y=y: disc(dd, x, y, 34, c), ICE[:3] + (130,), 12); shard(d, x, y, 70, 30, SNW, ICE)
def w_blizzard(img):
    d = ImageDraw.Draw(img); ring(d, C, C, 215, 12, ICE)
    for k in range(3): d.arc([C - 170 + k * 40, C - 170 + k * 40, C + 170 - k * 40, C + 170 - k * 40], 30 + k * 80, 260 + k * 80, fill=(WHT, ICE, SNW)[k], width=20)
    snowflake(d, C, C, 70, 10, WHT)
def w_pounce(img):
    d = ImageDraw.Draw(img)
    for i in range(3):
        x0 = 120 + i * 90; pts = [(x0, 50), (x0 + 40, 200), (x0 + 10, 460)]
        glow(img, lambda dd, c, p=pts: dd.line(p, fill=c, width=36), ICE[:3] + (150,), 12); d.polygon([(x0 - 12, 50), (x0 + 28, 200), (x0 - 8, 470), (x0 + 38, 200)], fill=SNW); d.polygon([(x0 - 2, 60), (x0 + 34, 200), (x0 + 4, 440)], fill=ICE)
    d.polygon([(40, 470), (110, 400), (80, 480)], fill=STL)
def w_prison(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: dd.polygon([(C, 20), (440, 160), (440, 400), (C, 490), (72, 400), (72, 160)], fill=c), ICE[:3] + (170,), 16)
    d.polygon([(C, 20), (440, 160), (440, 400), (C, 490), (72, 400), (72, 160)], fill=hexc('A8E8FF'), outline=SNW, width=10)
    d.polygon([(C, 60), (400, 170), (C, 280), (112, 170)], fill=hexc('D8F6FF')); wolf_head(d, C, 270, .5, NVY, DBL, ICE)
def w_call(img):
    wolf_head(ImageDraw.Draw(img), 160, 300, .72, WHT, STL, ICE); wolf_head(ImageDraw.Draw(img), 350, 250, .72, hexc('BFEFFF'), STL, SNW)
    d = ImageDraw.Draw(img); d.ellipse([30, 440, 482, 500], outline=ICE, width=12)
def w_hunt(img):
    d = ImageDraw.Draw(img)
    for k in range(4): d.arc([40 + k * 25, 40 + k * 25, 472 - k * 25, 472 - k * 25], 20 + k * 90, 230 + k * 90, fill=(ICE, WHT, DBL, SNW)[k], width=22)
    ring(d, C, C, 76, 12, hexc('E04050')); ring(d, C, C, 34, 10, hexc('E04050')); d.line([(C - 110, C), (C + 110, C)], fill=hexc('E04050'), width=8); d.line([(C, C - 110), (C, C + 110)], fill=hexc('E04050'), width=8)
def w_maw(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, 250, 220, c), ICE[:3] + (110,), 40)
    d.polygon([(30, 500), (30, 300), (100, 200), (130, 300), (180, 120), (240, 270), (C, 80), (272, 270), (332, 120), (382, 300), (412, 200), (482, 300), (482, 500)], fill=hexc('DDF4FF'))
    for i in range(7): x = 60 + i * 64; d.polygon([(x, 500), (x + 30, 500), (x + 15, 400 - (i % 2) * 30)], fill=SNW)
    wolf_head(d, C, 260, .8, WHT, STL, ICE, open_jaw=True)

ICONS = {
 'ember_phoenix_covenant': e_unique, 'ember_phoenix_dart': e_dart, 'ember_cinder_ward': e_ward, 'ember_crown_flare': e_crown, 'ember_pyre_lance': e_lance,
 'ember_meteor_rain': e_meteor, 'ember_phoenix_dive': e_dive, 'ember_flame_wall': e_wall, 'ember_phoenix_tears': e_tears, 'ember_inferno_chain': e_chain,
 'ember_caldera_throne': e_throne, 'ember_rise_of_the_great_phoenix': e_ult,
 'winter_pack_alpha': w_unique, 'winter_fang_rend': w_rend, 'winter_hoarfrost_leap': w_leap, 'winter_howl_of_the_white': w_howl, 'winter_glacier_fang_slash': w_slash,
 'winter_frost_barrage': w_barrage, 'winter_blizzard_circle': w_blizzard, 'winter_pounce_rend': w_pounce, 'winter_ice_prison': w_prison, 'winter_pack_call': w_call,
 'winter_white_hunt': w_hunt, 'winter_fimbulwinter_maw': w_maw,
}
if __name__ == '__main__':
    out = sys.argv[1]; os.makedirs(out, exist_ok=True)
    EMB = (hexc('7A1A12'), hexc('1E0A0C'), hexc('E8B84C'), hexc('B03A1E')); WIN = (hexc('2A5A9A'), hexc('0A1430'), hexc('8EE8FF'), hexc('2A6ACE'))
    for k, fn in ICONS.items():
        im = canvas(); fn(im); i, o, b1, b2 = EMB if k.startswith('ember') else WIN; finish_tile(im, os.path.join(out, k + '.png'), i, o, b1, b2)
    print(len(ICONS), 'masters')
