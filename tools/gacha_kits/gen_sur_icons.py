"""KIT-B SUR kit icons (40): Hollow Star, Last Bulwark, Crimson Sovereign, Veil Empress, Fenrir. Usage: python3 gen_sur_icons.py <out_dir> -> 256px masters (framed tiles)."""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from icon_lib import *
import gen_ur_icons_v2 as V

figure, wolf_body, fang_blade, bez, crescent_blade = V.figure, V.wolf_body, V.fang_blade, V.bez, V.crescent_blade
def star5(d, x, y, r, fill, inner=.45):
    pts = []
    for i in range(10):
        a = -math.pi / 2 + i * math.pi / 5; rr = r if i % 2 == 0 else r * inner; pts.append((x + math.cos(a) * rr, y + math.sin(a) * rr))
    d.polygon(pts, fill=fill)
def ell(d, x, y, rx, ry, w, fill): d.ellipse([x - rx, y - ry, x + rx, y + ry], outline=fill, width=w)
def rot(img, deg, c=(C, C)): return img.rotate(deg, center=c)
def link(d, x, y, r, w, fill, ang=0):
    sh = canvas(); sd = ImageDraw.Draw(sh); sd.rounded_rectangle([x - r, y - r * .6, x + r, y + r * .6], radius=int(r * .6), outline=fill, width=w); over(d._image if hasattr(d, '_image') else sh, sh)
    return sh

# ============ Hollow Star ============
IND, VIO, SIL, VOID, WHT, CYN, PNK, GRY = hexc('2A1A5E'), hexc('7A4CE0'), hexc('DDE2F0'), hexc('0A0614'), hexc('FFFFFF'), hexc('8EE8FF'), hexc('E070C0'), hexc('B8B8C8')
def blackhole(img, x, y, r):
    glow(img, lambda dd, c: disc(dd, x, y, r + 40, c), VIO[:3] + (170,), 24); d = ImageDraw.Draw(img)
    ell(d, x, y, r * 1.7, r * .5, int(r * .28), VIO); ell(d, x, y, r * 1.45, r * .4, int(r * .12), SIL); disc(d, x, y, r, VOID); ring(d, x, y, r, 8, SIL)
    ell(d, x, y, r * 1.7, r * .5, int(r * .1), PNK)
def h_bolt(img):
    d = ImageDraw.Draw(img); d.polygon([(40, 470), (60, 440), (360, 160), (400, 200)], fill=VIO[:3] + (150,)); glow(img, lambda dd, c: disc(dd, 380, 170, 90, c), VIO[:3] + (170,), 20)
    star5(d, 380, 170, 120, GRY); star5(d, 380, 170, 70, SIL); disc(d, 380, 170, 36, VIO); disc(d, 380, 170, 16, WHT)
def h_snare(img):
    d = ImageDraw.Draw(img); pts = [(C + 190 * math.cos(math.radians(-90 + i * 72)), 250 + 170 * math.sin(math.radians(-90 + i * 72))) for i in range(5)]
    order = [0, 2, 4, 1, 3, 0]
    for a, b in zip(order, order[1:]): d.line([pts[a], pts[b]], fill=SIL, width=8)
    for p in pts: glow(img, lambda dd, c, p=p: disc(dd, p[0], p[1], 40, c), VIO[:3] + (170,), 10); star5(d, p[0], p[1], 46, WHT)
    ell(d, C, 440, 200, 40, 10, VIO)
def h_ward(img):
    d = ImageDraw.Draw(img); ell(d, C, C, 200, 200, 10, VIO); glow(img, lambda dd, c: disc(dd, C, C, 90, c), VIO[:3] + (150,), 20)
    disc(d, C, C, 52, VOID); ring(d, C, C, 52, 8, SIL)
    for i in range(4): a = i * math.pi / 2 + .5; star5(d, C + math.cos(a) * 200, C + math.sin(a) * 200, 52, GRY); disc(d, C + math.cos(a) * 200, C + math.sin(a) * 200, 14, VIO)
def h_step(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: dd.ellipse([150, 30, 362, 490], fill=c), VIO[:3] + (170,), 24)
    d.ellipse([160, 40, 352, 480], fill=VOID); ell(d, C, 260, 96, 220, 16, VIO); ell(d, C, 260, 76, 200, 6, SIL)
    for (x, y) in ((230, 120), (290, 200), (240, 330), (280, 400), (260, 260)): star5(d, x, y, 14, WHT)
    figure(d, 130, 330, .8, hexc('2A2250')); figure(d, 400, 300, .7, hexc('4A3A8A'))
def h_cosmos(img):
    d = ImageDraw.Draw(img); ell(d, C, C, 220, 220, 14, SIL)
    for i in range(7): a = math.radians(-90 + i * 360 / 7 + 10); star5(d, C + math.cos(a) * 220, C + math.sin(a) * 220, 34 + (i % 3) * 8, GRY)
    blackhole(img, C, C, 78)
def h_sov(img):
    d = ImageDraw.Draw(img); ring(d, C, 330, 150, 12, VIO)
    for i in range(5): a = math.radians(-160 + i * 35); star5(d, C + math.cos(a) * 190, 300 + math.sin(a) * 190, 46 + (i == 2) * 22, SIL if i != 2 else WHT)
    d.arc([C - 190, 110, C + 190, 490], 200, 340, fill=SIL, width=8)
    d.polygon([(C - 90, 460), (C - 60, 380), (C + 60, 380), (C + 90, 460)], fill=IND); star5(d, C, 420, 30, WHT)
def h_collapse(img):
    glow(img, lambda dd, c: disc(dd, C, C, 220, c), VIO[:3] + (150,), 40); d = ImageDraw.Draw(img)
    rays(d, C, C, 120, 250, 16, 12, SIL); rays(d, C, C, 120, 190, 16, 16, VIO, .2); disc(d, C, C, 118, VOID); ring(d, C, C, 118, 10, PNK); ring(d, C, C, 90, 5, SIL)
    for a in range(0, 360, 45): r = math.radians(a); d.polygon([(C + math.cos(r) * 250, C + math.sin(r) * 250), (C + math.cos(r + .12) * 200, C + math.sin(r + .12) * 200), (C + math.cos(r - .12) * 200, C + math.sin(r - .12) * 200)], fill=WHT)
def h_galaxy(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, C, 200, c), VIO[:3] + (120,), 36)
    for arm in range(3):
        pts = []
        for t in range(0, 60):
            a = arm * 2.09 + t * .13; r = 12 + t * 3.6; pts.append((C + math.cos(a) * r, C + math.sin(a) * r * .8))
        d.line(pts, fill=(VIO, SIL, PNK)[arm], width=18, joint='curve')
    disc(d, C, C, 34, WHT); d.line([(C - 40, 40), (C + 30, 150), (C - 20, 250), (C + 40, 360), (C, 480)], fill=hexc('FFE0A0'), width=14, joint='curve')
    for (x, y) in ((90, 90), (420, 80), (90, 420), (430, 400)): star5(d, x, y, 22, WHT)

# ============ Last Bulwark ============
STL, DST, LST, CRM, DCR, GLD = hexc('8E8A92'), hexc('58545F'), hexc('C8C2C4'), hexc('801622'), hexc('500E18'), hexc('E2B03E')
def shield(d, x, y, w, h, body=None, rim=None):
    pts = [(x - w, y - h * .35), (x - w, y + h * .35), (x - w * .6, y + h * .5), (x, y + h * .5), (x + w * .6, y + h * .5), (x + w, y + h * .35), (x + w, y - h * .35), (x + w * .8, y - h * .5), (x, y - h * .62), (x - w * .8, y - h * .5)]
    d.polygon(pts, fill=rim or DST); s2 = [(x + (px - x) * .84, y + (py - y) * .86) for px, py in pts]; d.polygon(s2, fill=body or CRM)
def sigil(d, x, y, r, c=GLD): ring(d, x, y, r, 10, c); d.line([(x, y - r - 20), (x, y + r + 20)], fill=c, width=10); d.line([(x - r - 20, y), (x + r + 20, y)], fill=c, width=8); rays(d, x, y, r * .45, r * .8, 8, 5, c, .39)
def b_slam(img):
    d = ImageDraw.Draw(img); shield(d, 190, 260, 120, 380); sigil(d, 190, 250, 50)
    for i, (dx, dy) in enumerate(((330, 140), (360, 250), (330, 360), (400, 190), (400, 310))): d.line([(dx, dy), (dx + 80, dy + (i - 2) * 6)], fill=WHT, width=12)
    glow(img, lambda dd, c: disc(dd, 330, 255, 40, c), GLD[:3] + (200,), 10)
def b_banner(img):
    d = ImageDraw.Draw(img); d.rectangle([C - 8, 40, C + 8, 470], fill=DST); disc(d, C, 36, 20, GLD)
    d.polygon([(C + 8, 60), (C + 200, 70), (C + 150, 150), (C + 200, 230), (C + 140, 300), (C + 8, 320)], fill=CRM); d.polygon([(C + 8, 60), (C + 200, 70), (C + 150, 150), (C + 8, 150)], fill=DCR)
    star5(d, C + 90, 190, 34, GLD, .5); d.polygon([(C + 8, 320), (C + 8, 420), (C - 100, 330), (C - 30, 300)], fill=DCR)
    ell(d, C, 470, 180, 30, 10, GLD)
def b_wall(img):
    d = ImageDraw.Draw(img)
    for i, x in enumerate((110, 256, 402)):
        y = 290 + (i == 1) * -30; glow(img, lambda dd, c, x=x, y=y: dd.rectangle([x - 70, y - 190, x + 70, y + 190], fill=c), GLD[:3] + (90,), 14)
        d.rectangle([x - 70, y - 190, x + 70, y + 190], fill=STL, outline=DST, width=10); d.rectangle([x - 50, y - 160, x + 50, y + 160], fill=DST); sigil(d, x, y, 30)
def b_quake(img):
    d = ImageDraw.Draw(img); ell(d, C, 400, 230, 70, 14, GLD); ell(d, C, 400, 150, 44, 10, STL)
    d.line([(C, 400), (80, 480), (40, 440)], fill=DST, width=10); d.line([(C, 400), (440, 490)], fill=DST, width=10)
    for (x, y, r) in ((130, 240, 38), (230, 150, 30), (330, 200, 42), (400, 310, 28), (180, 330, 22)): d.polygon([(x - r, y), (x, y - r), (x + r, y + 6), (x + r * .6, y + r), (x - r * .6, y + r * .8)], fill=STL, outline=DST)
    d.polygon([(C - 70, 330), (C + 70, 330), (C + 90, 400), (C - 90, 400)], fill=DST)
def b_gate(img):
    d = ImageDraw.Draw(img); shield(d, C, C, 190, 470); glow(img, lambda dd, c: sigil(dd, C, 240, 90, c), GLD[:3] + (200,), 10); sigil(d, C, 240, 90); d.polygon([(C - 40, 380), (C + 40, 380), (C + 30, 450), (C - 30, 450)], fill=GLD)
def b_warden(img):
    d = ImageDraw.Draw(img); d.rectangle([90, 240, 422, 470], fill=STL); d.rectangle([90, 240, 422, 470], outline=DST, width=10)
    for x in (90, 180, 270, 360): d.rectangle([x, 190, x + 62, 250], fill=STL, outline=DST, width=8)
    d.rectangle([C - 60, 330, C + 60, 470], fill=DST); d.pieslice([C - 60, 280, C + 60, 380], 180, 360, fill=DST)
    d.rectangle([C - 6, 60, C + 6, 200], fill=DST); d.polygon([(C + 6, 60), (C + 100, 90), (C + 6, 130)], fill=CRM)
    for i in range(10): disc(d, 70 + i * 42, 500 - 22 if False else 484, 8, GLD)
def b_wall_ult(img):
    glow(img, lambda dd, c: dd.rectangle([60, 60, 452, 460], fill=c), GLD[:3] + (120,), 36); d = ImageDraw.Draw(img)
    d.rectangle([60, 120, 452, 470], fill=DST); d.pieslice([60, 20, 452, 330], 180, 360, fill=DST); d.rectangle([110, 160, 402, 470], fill=STL); d.pieslice([110, 60, 402, 330], 180, 360, fill=STL)
    d.line([(C, 60), (C, 470)], fill=DST, width=10); sigil(d, C, 250, 56)
    for x in (130, 200, 312, 382): figure(d, x, 410, .38, hexc('E8E0D0'))
def b_tide(img):
    d = ImageDraw.Draw(img)
    for k, (c0, y) in enumerate(((hexc('2A1A3E'), 150), (hexc('3A2A5A'), 230), (hexc('1A0E26'), 300))):
        pts = [(0, y)] + [(x, y + 30 * math.sin(x / 50 + k) - 30) for x in range(0, 520, 20)] + [(512, 512), (0, 512)]; d.polygon(pts, fill=c0)
    for (x, y) in ((60, 160), (180, 210), (300, 150), (420, 200)): d.polygon([(x, y), (x + 34, y - 70), (x + 70, y)], fill=hexc('5A4A8A'))
    shield(d, 330, 330, 110, 330); sigil(d, 330, 320, 40)
    figure(d, 180, 400, .8, STL); d.rectangle([160, 340, 200, 380], fill=CRM)

# ============ Crimson Sovereign ============
CR, DCR2, BLK, BK2, GLD2, FUR = hexc('B01A28'), hexc('6E0C1A'), hexc('1E1C24'), hexc('34303C'), hexc('E2B04C'), hexc('E2DEE0')
def sword_s(d, x, y, L, w=22, blade=hexc('C8B8BC'), edge=CR, ang=0):
    sh = canvas(); sd = ImageDraw.Draw(sh)
    sd.polygon([(x - w, y + L // 2 - 80), (x - w, y - L // 2 + 50), (x, y - L // 2), (x + w, y - L // 2 + 50), (x + w, y + L // 2 - 80)], fill=blade)
    sd.polygon([(x - 5, y + L // 2 - 80), (x - 5, y - L // 2 + 60), (x, y - L // 2 + 10), (x + 5, y - L // 2 + 60), (x + 5, y + L // 2 - 80)], fill=edge)
    sd.rectangle([x - 60, y + L // 2 - 86, x + 60, y + L // 2 - 66], fill=GLD2); sd.rectangle([x - 9, y + L // 2 - 66, x + 9, y + L // 2], fill=BK2); disc(sd, x, y + L // 2 + 4, 14, GLD2)
    return sh.rotate(ang, center=(x, y)) if ang else sh
def s_edge(img):
    d = ImageDraw.Draw(img)
    for i in range(3):
        r = 250 - i * 50; glow(img, lambda dd, c, r=r: dd.arc([60, 340 - r, 60 + 2 * r, 340 + r], 255, 335, fill=c, width=40), CR[:3] + (150,), 12)
        d.arc([60, 340 - r, 60 + 2 * r, 340 + r], 255, 335, fill=(hexc('F0D0D0'), CR, DCR2)[i], width=26)
    for (x, y) in ((400, 380), (430, 430), (360, 450)): disc(d, x, y, 14, CR)
    over(img, sword_s(d, 120, 380, 260, 16, ang=40))
def s_crown(img):
    d = ImageDraw.Draw(img); ell(d, C, 330, 190, 70, 16, GLD2)
    for i in range(9): a = math.radians(i * 40); x = C + math.cos(a) * 190; y = 330 + math.sin(a) * 70; d.polygon([(x - 12, y), (x + 12, y), (x, y - 90 - (i % 2) * 30)], fill=hexc('C8B8BC'), outline=BLK)
    for (x, y, a) in ((100, 110, -30), (400, 120, 30), (90, 230, -10), (410, 240, 10)): over(img, sword_s(d, x, y, 150, 10, ang=a))
def s_decree(img):
    d = ImageDraw.Draw(img); d.rounded_rectangle([90, 70, 380, 390], radius=30, fill=hexc('E8D8B8'), outline=hexc('9A7A4A'), width=10)
    for y in (130, 180, 230): d.line([(130, y), (340, y)], fill=hexc('8A6A3A'), width=8)
    disc(d, 340, 400, 66, CR); disc(d, 340, 400, 46, DCR2); star5(d, 340, 400, 32, GLD2)
    ring(d, 130, 330, 80, 10, CR); d.line([(130, 230), (130, 430)], fill=CR, width=8); d.line([(30, 330), (230, 330)], fill=CR, width=8)
def s_stride(img):
    d = ImageDraw.Draw(img)
    for i in range(4): figure(d, 90 + i * 80, 300, .75, (CR[0], 26, 40, 70 + i * 55)); 
    figure(d, 420, 300, .85, BLK, CR); over(img, sword_s(d, 340, 300, 230, 12, ang=-60))
    for i in range(4): d.line([(20, 150 + i * 60), (170 - i * 20, 150 + i * 60)], fill=CR[:3] + (200,), width=12)
def s_throne(img):
    d = ImageDraw.Draw(img)
    for i in range(11): a = -80 + i * 16; over(img, sword_s(d, C, 340, 460, 14, ang=a))
    d.polygon([(C - 110, 470), (C - 90, 330), (C + 90, 330), (C + 110, 470)], fill=BLK, outline=GLD2); d.rectangle([C - 100, 320, C + 100, 350], fill=DCR2)
def s_oath(img):
    d = ImageDraw.Draw(img); over(img, sword_s(d, C, 250, 420, 26)); glow(img, lambda dd, c: dd.polygon([(C, 400), (C + 70, 480), (C - 70, 480)], fill=c), CR[:3] + (170,), 12)
    d.polygon([(C, 330), (C + 60, 420), (C, 490), (C - 60, 420)], fill=CR, outline=DCR2); disc(d, C - 14, 410, 14, hexc('F0A0A0')); ring(d, C, 200, 100, 10, GLD2)
def s_ten(img):
    d = ImageDraw.Draw(img); ell(d, C, 90, 190, 54, 14, GLD2)
    for i in range(7): a = math.radians(i * 51.4); d.polygon([(C + math.cos(a) * 190 - 12, 90 + math.sin(a) * 54), (C + math.cos(a) * 190 + 12, 90 + math.sin(a) * 54), (C + math.cos(a) * 190, 20)], fill=hexc('C8B8BC'))
    for i in range(9):
        x = 50 + i * 52; y = 260 + (i % 3) * 40; over(img, sword_s(d, x, y, 280, 12, ang=180 + (i - 4) * 4))
    ell(d, C, 470, 220, 24, 8, CR)
def s_final(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: dd.polygon([(C - 90, 0), (C + 90, 0), (C + 30, 360), (C - 30, 360)], fill=c), CR[:3] + (200,), 26)
    d.polygon([(C - 100, 0), (C + 100, 0), (C + 34, 370), (C, 420), (C - 34, 370)], fill=hexc('E8D0D0')); d.polygon([(C - 30, 0), (C + 30, 0), (C + 10, 380), (C, 410), (C - 10, 380)], fill=CR)
    d.polygon([(C - 130, 420), (C - 110, 370), (C - 70, 400), (C, 340), (C + 70, 400), (C + 110, 370), (C + 130, 420), (C + 150, 480), (C - 150, 480)], fill=BLK, outline=GLD2)
    ell(d, C, 490, 220, 26, 10, CR)

# ============ Veil Empress ============
SLV, ROS, PRL, MOON, NIG, DRS = hexc('D4DAE8'), hexc('E8708E'), hexc('FFF4F0'), hexc('BCD4FF'), hexc('101018'), hexc('8A3A5A')
def petal(d, x, y, s, fill, a=0):
    pts = [(0, -1), (.55, -.35), (.4, .5), (0, 1), (-.4, .5), (-.55, -.35)]
    c, sn = math.cos(a), math.sin(a); d.polygon([(x + (px * c - py * sn) * s, y + (px * sn + py * c) * s) for px, py in pts], fill=fill)
def bowv(d, x, y, h, fill, glowc=None):
    d.arc([x - h * .45, y - h, x + h * .45, y + h], 270, 90, fill=fill, width=18); d.line([(x, y - h), (x, y + h)], fill=PRL, width=5)
def v_shot(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: dd.arc([20, 120, 220, 440], 270, 90, fill=c, width=28), ROS[:3] + (180,), 12); bowv(d, 110, 280, 170, hexc('F0B090'))
    for i, a in enumerate((-.6, -.3, 0, .3, .6)):
        x1 = 170 + math.cos(a) * 270; y1 = 280 + math.sin(a) * 270; d.line([(170, 280), (x1, y1)], fill=SLV, width=8); petal(d, x1, y1, 38, ROS if i % 2 else PRL, a + 1.57)
def v_mirror(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, C, 190, c), MOON[:3] + (150,), 24)
    for i in range(16): a = i * math.pi / 8; disc(d, C + math.cos(a) * 190, C + math.sin(a) * 190, 22, PRL)
    disc(d, C, C, 170, SLV); disc(d, C, C, 148, hexc('9AB4E8')); d.arc([C - 120, C - 120, C + 120, C + 120], 200, 260, fill=WHT if False else PRL, width=18); petal(d, C + 40, C + 20, 60, ROS, .5)
def v_step(img):
    d = ImageDraw.Draw(img); figure(d, 150, 280, .95, (SLV[0], SLV[1], SLV[2], 90)); figure(d, 330, 280, .95, hexc('3A2A5A'), MOON)
    for i in range(4): bz = bez((190, 200 + i * 40), (260, 160 + i * 50), (340, 300 + i * 20)); d.line(bz, fill=(PRL[0], PRL[1], PRL[2], 190), width=16, joint='curve')
    for (x, y) in ((60, 120), (440, 130), (110, 440)): petal(d, x, y, 26, ROS, .6)
def v_heal(img):
    d = ImageDraw.Draw(img); d.line([(C, 280), (C, 480)], fill=hexc('3A8A5A'), width=16); d.polygon([(C, 400), (C + 90, 360), (C + 20, 440)], fill=hexc('3A8A5A'))
    for i in range(8): a = i * math.pi / 4; petal(d, C + math.cos(a) * 80, 210 + math.sin(a) * 80, 70, ROS if i % 2 else hexc('F0A0B8'), a + 1.57)
    disc(d, C, 210, 44, hexc('B03060')); 
    for (x, y) in ((90, 140), (430, 200), (100, 380), (420, 400)): petal(d, x, y, 26, ROS, .4)
    d.rectangle([C + 150, 70, C + 166, 140], fill=hexc('8AE0A0')); d.rectangle([C + 124, 96, C + 192, 112], fill=hexc('8AE0A0'))
def v_lake(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, 150, 110, c), MOON[:3] + (170,), 20); disc(d, C, 150, 90, PRL); disc(d, C - 28, 138, 90, hexc('1A2040')) if False else None
    d.rectangle([0, 300, S, 512], fill=hexc('24305A'))
    for i, y in enumerate((330, 380, 430, 480)): ell(d, C, y, 220 - i * 40, 24 - i * 3, 8, MOON)
    d.polygon([(C - 10, 330), (C + 10, 330), (C + 50, 480), (C - 50, 480)], fill=(PRL[0], PRL[1], PRL[2], 120)); petal(d, 100, 400, 30, ROS, 1); petal(d, 420, 370, 26, ROS, -.8)
def v_empress(img):
    d = ImageDraw.Draw(img); d.polygon([(110, 340), (130, 240), (200, 290), (C, 190), (312, 290), (382, 240), (402, 340)], fill=SLV, outline=PRL)
    for x in (130, 200, C, 312, 382): disc(d, x, 240 if x not in (C,) else 190, 16, PRL)
    d.rectangle([110, 330, 402, 370], fill=hexc('C8A0B0')); petal(d, C, 270, 46, ROS, 0); disc(d, C, 270, 14, hexc('B03060'))
    for sx in (-1, 1): d.polygon([(C + sx * 120, 360), (C + sx * 200, 500), (C + sx * 90, 490)], fill=(PRL[0], PRL[1], PRL[2], 200))
def v_ten(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, 150, 120, c), MOON[:3] + (170,), 24); disc(d, C, 150, 100, PRL); disc(d, C, 150, 80, hexc('E8F0FF'))
    for i in range(10):
        x = 40 + i * 48; y0 = 260 + (i % 3) * 30; d.line([(x, y0), (x + 10, y0 + 170)], fill=SLV, width=7); petal(d, x + 10, y0 + 185, 24, ROS if i % 2 else PRL, 3.14); d.polygon([(x - 6, y0), (x + 6, y0), (x, y0 - 22)], fill=PRL) 
    bowv(d, 60, 160, 90, hexc('F0B090'))
def v_moon(img):
    glow(img, lambda dd, c: disc(dd, C, 270, 220, c), MOON[:3] + (150,), 40); d = ImageDraw.Draw(img)
    big = Image.new('L', (S, S), 0); ImageDraw.Draw(big).ellipse([100, 20, 412, 332], fill=255); cut = Image.new('L', (S, S), 0); ImageDraw.Draw(cut).ellipse([150, 10, 462, 322], fill=255)
    paste_mask(img, Image.composite(Image.new('L', (S, S), 0), big, cut), PRL); d = ImageDraw.Draw(img)
    for sx in (-1, 1): d.polygon([(C + sx * 40, 240), (C + sx * 210, 340), (C + sx * 190, 500), (C + sx * 30, 460)], fill=(SLV[0], SLV[1], SLV[2], 190), outline=PRL)
    figure(d, C, 290, .95, hexc('3A2A5A'), MOON); ring(d, C, 250, 56, 6, ROS)

# ============ Fenrir ============
ICE, CY, DBL, VLT, GL = hexc('E8F0FF'), hexc('58E0FF'), hexc('2060C0'), hexc('5A4AA0'), hexc('E8B84C')
def chain(d, pts, r=26, w=12, fill=GL):
    for i, (x, y) in enumerate(pts):
        if i % 2 == 0: d.rounded_rectangle([x - r, y - r * .62, x + r, y + r * .62], radius=int(r * .6), outline=fill, width=w)
        else: d.rounded_rectangle([x - r * .62, y - r, x + r * .62, y + r], radius=int(r * .6), outline=hexc('B88A28'), width=w)
def bolt(d, x, y, h, w, fill):
    d.polygon([(x, y - h), (x + w * .6, y - h * .1), (x + w * .15, y - h * .1), (x + w, y + h), (x - w * .5, y + h * .1), (x, y + h * .1)], fill=fill)
def f_lash(img):
    d = ImageDraw.Draw(img); pts = bez((60, 460), (60, 120), (440, 90), 12); glow(img, lambda dd, c: dd.line(pts, fill=c, width=40), GL[:3] + (110,), 16); chain(d, pts)
    for p in pts[-2:]: disc(d, p[0] + 30, p[1] - 20, 8, CY)
    d.polygon([(400, 60), (470, 100), (410, 150)], fill=CY)
def f_pounce(img):
    d = ImageDraw.Draw(img); wolf_body(d, 220, 230, .9, ICE, DBL, CY, rot=.35)
    for i in range(3): d.line([(380 + i * 30, 330), (440 + i * 22, 470)], fill=CY, width=14)
    ell(d, 150, 460, 130, 22, 8, CY)
def f_frost(img):
    wolf_head(ImageDraw.Draw(img), 190, 300, 1.05, ICE, DBL, CY, open_jaw=True); d = ImageDraw.Draw(img)
    for i, r in enumerate((120, 200, 280)): d.arc([380 - r, 240 - r, 380 + r, 240 + r], 150, 215, fill=CY[:3] + (255 - i * 60,), width=14)
    for (x, y) in ((420, 90), (460, 400)): snowflake(d, x, y, 34, 7, ICE)
def f_storm(img):
    d = ImageDraw.Draw(img); d.polygon([(40, 150), (470, 100), (420, 230), (40, 250)], fill=ICE); d.polygon([(40, 280), (470, 340), (420, 460), (40, 380)], fill=hexc('B8D0F0'))
    for i in range(6): d.polygon([(70 + i * 68, 240), (110 + i * 68, 240), (90 + i * 68, 300)], fill=WHT if False else hexc('FFFFFF')); d.polygon([(90 + i * 68, 330), (130 + i * 68, 330), (110 + i * 68, 280)], fill=hexc('FFFFFF'))
    glow(img, lambda dd, c: bolt(dd, C + 20, 270, 190, 90, c), CY[:3] + (200,), 14); bolt(d, C + 20, 270, 190, 90, CY); bolt(d, C + 20, 270, 150, 50, hexc('FFFFFF'))
def f_rage(img):
    d = ImageDraw.Draw(img); wolf_head(d, C, 230, 1.35, ICE, DBL, CY); ell(d, C, 400, 160, 56, 14, GL)
    for i, a in enumerate((190, 215, 245, 295, 325, 350)): r = math.radians(a); d.rounded_rectangle([C + math.cos(r) * 160 - 22, 400 + math.sin(r) * 56 - 14, C + math.cos(r) * 160 + 22, 400 + math.sin(r) * 56 + 14], radius=10, outline=GL, width=8)
    chain(d, [(60, 470), (130, 440), (190, 430)], 24, 10); chain(d, [(330, 430), (400, 450), (460, 480)], 24, 10)
def f_final(img):
    d = ImageDraw.Draw(img); snowflake(d, C, C, 235, 14, CY); disc(d, C, C, 116, hexc('141030')); wolf_head(d, C, C - 4, .72, ICE, VLT, CY)
    big = Image.new('L', (S, S), 0); ImageDraw.Draw(big).ellipse([330, 30, 480, 180], fill=255); cut = Image.new('L', (S, S), 0); ImageDraw.Draw(cut).ellipse([362, 20, 512, 170], fill=255); paste_mask(img, Image.composite(Image.new('L', (S, S), 0), big, cut), ICE)
def f_breaks(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, 300, 240, 200, c), CY[:3] + (100,), 36)
    wolf_body(d, 300, 240, 1.15, hexc('CFEFFF'), DBL, CY, rot=.15)
    chain(d, [(60, 120), (110, 160), (150, 130)], 28, 12); chain(d, [(80, 420), (140, 380), (210, 400)], 28, 12)
    for (x, y) in ((50, 220), (60, 320)): bolt(d, x, y, 40, 16, CY)
def f_ragnarok(img):
    d = ImageDraw.Draw(img); d.polygon([(0, 0), (512, 0), (512, 190), (400, 150), (300, 200), (200, 140), (100, 200), (0, 160)], fill=hexc('2A2250'))
    for x in (110, 260, 410): glow(img, lambda dd, c, x=x: bolt(dd, x, 250, 130, 50, c), CY[:3] + (200,), 12); bolt(d, x, 250, 130, 50, CY)
    d.polygon([(100, 512), (110, 380), (170, 300), (180, 220), (220, 200), (240, 290), (330, 330), (400, 280), (380, 360), (320, 400), (300, 512)], fill=ICE)
    d.polygon([(180, 220), (190, 170), (212, 205)], fill=VLT); disc(d, 232, 270, 8, CY)
    for (x, y) in ((430, 360), (80, 330)): snowflake(d, x, y, 32, 7, ICE)


# ---- pass 2 redraws (owner: the non-purple icons needed more) ----
def b_banner(img):
    d = ImageDraw.Draw(img); d.rectangle([150, 40, 170, 470], fill=DST); d.polygon([(142, 40), (178, 40), (160, 0)], fill=GLD)
    pts = [(170, 70)] + [(170 + i * 22, 70 + 22 * math.sin(i * .9)) for i in range(1, 16)]
    low = [(170 + i * 22, 270 + 26 * math.sin(i * .9 + 1)) for i in range(15, 0, -1)] + [(170, 280)]
    d.polygon(pts + low, fill=CRM); d.polygon(pts[:8] + [(p[0], p[1] + 70) for p in pts[:8][::-1]], fill=DCR)
    for k in range(3): d.polygon([(170 + 300 - k * 60, 70 + 22 * math.sin((14 - k * 3) * .9) + 100), (170 + 345 - k * 60, 270 + 20 * math.sin(k)), (170 + 270 - k * 60, 270)], fill=CRM)
    star5(d, 300, 170, 52, GLD, .45); disc(d, 300, 170, 14, DCR)
    d.polygon([(100, 470), (150, 430), (190, 430), (240, 470), (260, 490), (80, 490)], fill=DST); ell(d, 160, 480, 200, 26, 10, GLD)
def b_quake(img):
    d = ImageDraw.Draw(img); ell(d, C, 430, 235, 62, 14, GLD); ell(d, C, 430, 160, 40, 10, STL)
    for a in range(0, 360, 40): r = math.radians(a); d.line([(C, 430), (C + math.cos(r) * 230, 430 + math.sin(r) * 60)], fill=DST, width=9)
    for (x, y, r) in ((110, 260, 36), (170, 150, 28), (350, 170, 40), (420, 290, 30), (260, 90, 26)): d.polygon([(x - r, y), (x - r * .3, y - r), (x + r, y - r * .2), (x + r * .8, y + r), (x - r * .5, y + r * .9)], fill=STL, outline=DST)
    d.rounded_rectangle([196, 100, 316, 330], radius=34, fill=LST, outline=DST, width=10)
    for i in range(4): d.line([(212 + i * 28, 240), (212 + i * 28, 320)], fill=DST, width=8)
    d.rounded_rectangle([206, 330, 306, 372], radius=14, fill=STL, outline=DST, width=8); d.rectangle([220, 40, 292, 110], fill=STL, outline=DST, width=8)
    glow(img, lambda dd, c: dd.ellipse([180, 380, 332, 440], fill=c), GLD[:3] + (230,), 16)
def b_warden(img):
    d = ImageDraw.Draw(img); d.rectangle([110, 200, 402, 470], fill=STL, outline=DST, width=10)
    for x in (110, 190, 270, 350): d.rectangle([x, 150, x + 52, 205], fill=STL, outline=DST, width=8)
    d.rectangle([60, 300, 120, 470], fill=DST); d.rectangle([392, 300, 452, 470], fill=DST)
    for x in (60, 120, 392, 450): d.rectangle([x - 4, 270, x + 22, 305], fill=STL, outline=DST, width=6)
    glow(img, lambda dd, c: dd.pieslice([C - 70, 300, C + 70, 440], 180, 360, fill=c), GLD[:3] + (200,), 14); d.rectangle([C - 66, 370, C + 66, 470], fill=hexc('2A2024')); d.pieslice([C - 66, 304, C + 66, 440], 180, 360, fill=hexc('2A2024'))
    sigil(d, C, 380, 24); d.rectangle([C - 6, 20, C + 6, 160], fill=DST); d.polygon([(C + 6, 20), (C + 110, 60), (C + 6, 100)], fill=CRM)
    for i in range(10): disc(d, 66 + i * 42, 496, 9, GLD)
def b_slam(img):
    d = ImageDraw.Draw(img); shield(d, 190, 260, 135, 420); sigil(d, 190, 250, 56)
    d.polygon([(330, 255), (370, 200), (360, 250), (420, 210), (385, 265), (450, 290), (380, 290), (410, 350), (350, 300), (330, 330), (335, 290)], fill=GLD)
    for (x, y) in ((340, 150), (400, 120), (440, 380), (380, 400)): rays(d, x, y, 0, 30, 4, 6, WHT, .7)
def f_storm(img):
    d = ImageDraw.Draw(img); d.polygon([(40, 60), (470, 250), (40, 250)], fill=ICE, outline=hexc('9AB8E0')); d.polygon([(40, 262), (470, 262), (40, 460)], fill=hexc('B8D0F0'), outline=hexc('9AB8E0'))
    for i in range(6): x = 120 + i * 58; d.polygon([(x, 185 - i * 17), (x + 36, 232 - i * 3), (x + 4, 230)], fill=WHT)
    for i in range(6): x = 120 + i * 58; d.polygon([(x, 330 + i * 20), (x + 36, 282), (x + 2, 282)], fill=WHT)
    d.polygon([(40, 250), (470, 250), (470, 262), (40, 262)], fill=hexc('A04050'))
    glow(img, lambda dd, c: bolt(dd, 300, 256, 210, 100, c), CY[:3] + (230,), 16); bolt(d, 300, 256, 210, 100, CY); bolt(d, 300, 256, 160, 56, WHT)
def f_frost(img):
    V.w_howl(img); d = ImageDraw.Draw(img); chain(d, [(70, 470), (130, 440)], 22, 9)


# ---- pass 3 ----
def f_storm(img):
    d = ImageDraw.Draw(img); wolf_head(d, C, 230, 1.5, ICE, DBL, CY, open_jaw=True)
    for sx in (-1, 1):
        glow(img, lambda dd, c, sx=sx: bolt(dd, C + sx * 200, 250, 170, 70, c), CY[:3] + (230,), 14); bolt(d, C + sx * 200, 250, 170, 70, CY); bolt(d, C + sx * 200, 250, 120, 36, WHT)
    glow(img, lambda dd, c: bolt(dd, C, 440, 60, 40, c), CY[:3] + (230,), 10); bolt(d, C, 440, 60, 40, CY)
def f_lash(img):
    d = ImageDraw.Draw(img); pts = bez((70, 470), (40, 100), (420, 80), 10); glow(img, lambda dd, c: dd.line(pts, fill=c, width=50), GL[:3] + (130,), 18); chain(d, pts, 36, 16)
    d.polygon([(405, 40), (480, 90), (410, 150)], fill=CY); d.polygon([(420, 70), (460, 92), (422, 120)], fill=WHT)
    for (x, y) in ((60, 300), (110, 200), (160, 130)): rays(d, x, y, 0, 24, 4, 5, WHT, .7)
def v_step(img):
    d = ImageDraw.Draw(img); figure(d, 150, 270, 1.1, (SLV[0], SLV[1], SLV[2], 110)); figure(d, 350, 250, 1.2, hexc('3A2A5A'), MOON)
    for k in range(4):
        bz = bez((190, 140 + k * 40), (260, 60 + k * 70), (310, 200 + k * 30)); d.line(bz, fill=(PRL[0], PRL[1], PRL[2], 220), width=22, joint='curve')
    d.polygon([(310, 300), (440, 300), (480, 490), (270, 490)], fill=(ROS[0], ROS[1], ROS[2], 160))
    for (x, y) in ((60, 120), (440, 100), (90, 440), (240, 80)): petal(d, x, y, 30, ROS, .6)
def v_empress(img):
    d = ImageDraw.Draw(img)
    for sx in (-1, 1): d.polygon([(C + sx * 110, 330), (C + sx * 235, 500), (C + sx * 60, 495), (C + sx * 40, 360)], fill=(PRL[0], PRL[1], PRL[2], 200), outline=SLV)
    for x in range(-200, 220, 40): disc(d, C + x, 480, 8, PRL)
    d.polygon([(70, 340), (90, 210), (170, 280), (C, 140), (342, 280), (422, 210), (442, 340)], fill=SLV, outline=PRL)
    d.rectangle([70, 330, 442, 380], fill=hexc('C8A0B0'), outline=PRL, width=6)
    for x in (90, 170, C, 342, 422): disc(d, x, 215 if x not in (C,) else 135, 22, PRL)
    for x in range(100, 420, 52): disc(d, x, 355, 11, PRL)
    petal(d, C, 250, 64, ROS, 0); disc(d, C, 250, 18, hexc('B03060'))
def v_moon(img):
    glow(img, lambda dd, c: disc(dd, C, 250, 220, c), MOON[:3] + (150,), 40); d = ImageDraw.Draw(img)
    big = Image.new('L', (S, S), 0); ImageDraw.Draw(big).ellipse([60, 10, 450, 400], fill=255); cut = Image.new('L', (S, S), 0); ImageDraw.Draw(cut).ellipse([120, 0, 510, 390], fill=255)
    paste_mask(img, Image.composite(Image.new('L', (S, S), 0), big, cut), PRL); d = ImageDraw.Draw(img)
    for sx in (-1, 1): d.polygon([(C + sx * 30, 200), (C + sx * 235, 160), (C + sx * 215, 300), (C + sx * 245, 480), (C + sx * 40, 470)], fill=(SLV[0], SLV[1], SLV[2], 200), outline=PRL)
    d.polygon([(C - 60, 480), (C - 40, 270), (C + 40, 270), (C + 60, 480)], fill=hexc('3A2A5A')); disc(d, C, 230, 44, hexc('F0D8C8')); ring(d, C, 200, 62, 7, ROS)
    d.line([(C - 40, 290), (C - 130, 190)], fill=hexc('F0D8C8'), width=18); d.line([(C + 40, 290), (C + 130, 190)], fill=hexc('F0D8C8'), width=18)
def s_stride(img):
    d = ImageDraw.Draw(img)
    for i in range(4): figure(d, 60 + i * 70, 300, 1.05, (CR[0], 26, 40, 60 + i * 50))
    figure(d, 390, 290, 1.25, BLK, CR); d.polygon([(330, 230), (260, 340), (300, 340), (350, 280)], fill=DCR2); over(img, sword_s(d, 300, 250, 300, 16, ang=-55))
    for i in range(5): d.line([(20, 120 + i * 70), (190 - i * 12, 120 + i * 70)], fill=CR[:3] + (210,), width=14)
def s_decree(img):
    d = ImageDraw.Draw(img); d.rounded_rectangle([60, 40, 380, 360], radius=28, fill=hexc('E8D8B8'), outline=hexc('9A7A4A'), width=10)
    for y in (100, 150, 200, 250): d.line([(110, y), (330, y)], fill=hexc('8A6A3A'), width=9)
    glow(img, lambda dd, c: disc(dd, 330, 380, 130, c), CR[:3] + (200,), 18); disc(d, 330, 380, 118, CR); disc(d, 330, 380, 92, DCR2); ring(d, 330, 380, 100, 8, GLD2)
    d.polygon([(250, 400), (270, 350), (300, 385), (330, 330), (360, 385), (390, 350), (410, 400)], fill=GLD2); d.rectangle([250, 400, 410, 424], fill=GLD2)
    d.line([(90, 400), (200, 300)], fill=CR, width=14); d.polygon([(214, 288), (170, 300), (202, 338)], fill=CR)

THEME = {'hollow': (hexc('3A2A7A'), hexc('0A0618'), hexc('C8D0F0'), hexc('7A4CE0')), 'bulwark': (hexc('5A2A34'), hexc('14101A'), hexc('C8C2C4'), hexc('801622')),
         'sovereign': (hexc('7A1020'), hexc('120A10'), hexc('E2B04C'), hexc('B01A28')), 'veil': (hexc('8A3A5A'), hexc('1A1022'), hexc('D4DAE8'), hexc('E8708E')), 'gleipnir': (hexc('2A5A9A'), hexc('0A1226'), hexc('E8B84C'), hexc('58E0FF'))}
ICONS = {
 'hollow_dead_star_bolt': h_bolt, 'hollow_constellation_snare': h_snare, 'hollow_orbit_ring_ward': h_ward, 'hollow_void_step': h_step, 'hollow_cosmos': h_cosmos, 'hollow_sovereign_of_stars': h_sov,
 'hollow_collapse_of_the_hollow_sun': h_collapse, 'hollow_the_cracked_galaxy': h_galaxy,
 'bulwark_gate_slam': b_slam, 'bulwark_bannerfall': b_banner, 'bulwark_sigil_wall': b_wall, 'bulwark_rubble_quake': b_quake, 'bulwark_unbroken_gate': b_gate, 'bulwark_siege_warden': b_warden,
 'bulwark_wall_that_does_not_fall': b_wall_ult, 'bulwark_holding_the_tide': b_tide,
 'sovereign_crimson_edge': s_edge, 'sovereign_blade_crown': s_crown, 'sovereign_bloody_decree': s_decree, 'sovereign_sanguine_stride': s_stride, 'sovereign_throne_of_swords': s_throne,
 'sovereign_crimson_blood_oath': s_oath, 'sovereign_ten_thousand_swords_crown': s_ten, 'sovereign_final_decree': s_final,
 'veil_petal_shot': v_shot, 'veil_pearl_mirror': v_mirror, 'veil_veil_step': v_step, 'veil_rosebloom_heal': v_heal, 'veil_mirror_lake_court': v_lake, 'veil_empress_of_petals': v_empress,
 'veil_ten_thousand_petal_arrows': v_ten, 'veil_moonlit_empress': v_moon,
 'gleipnir_chain_lash': f_lash, 'gleipnir_rending_pounce': f_pounce, 'gleipnir_frost_howl': f_frost, 'gleipnir_storm_fang': f_storm, 'gleipnir_chain_breakers_rage': f_rage,
 'gleipnir_wolf_of_final_winter': f_final, 'gleipnir_gleipnir_breaks': f_breaks, 'gleipnir_ragnarok_howl': f_ragnarok,
}
if __name__ == '__main__':
    out = sys.argv[1]; os.makedirs(out, exist_ok=True)
    for k, fn in ICONS.items():
        im = canvas(); fn(im); i, o, b1, b2 = THEME[k.split('_')[0]]
        if not k.startswith('hollow'): im = polish(im, b2 if k.startswith(('bulwark', 'sovereign')) else b1 if k.startswith('veil') else b2)
        tile(im, i, o, b1, b2, scale=.86).convert('RGB').resize((256, 256), Image.LANCZOS).convert('RGBA').save(os.path.join(out, k + '.png'))
    print(len(ICONS), 'masters')
