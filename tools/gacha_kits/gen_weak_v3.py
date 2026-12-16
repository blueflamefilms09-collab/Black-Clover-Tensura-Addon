"""KIT-B icon pass 3 (owner: make the weak icons better). Redraws ~21 weak icons and gives every UR icon the glow + shading pass. Usage: python3 gen_weak_v3.py <out_dir> -> 256px masters for all 76 icons."""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from icon_lib import *
import gen_ur_icons_v2 as U2, gen_sur_icons as SU, gen_dawn_icons as D, gen_ur_icons as U

figure, wolf_body, wolf_head, bez, snowflake, shard, rays, flame, glow = U2.figure, U2.wolf_body, U2.wolf_head, U2.bez, U2.snowflake, U2.shard, U2.rays, U2.flame, U2.glow
DW, DG, DO, DC, GL = U2.DW, U2.DG, U2.DO, U2.DC, U2.GL
def rotl(fn, deg, c=(C, C)):
    l = canvas(); fn(l); return l.rotate(deg, center=c)
def flame_at(img, x, y, h, w, ang=0):
    l = canvas(); flame(ImageDraw.Draw(l), x, y, h, w, U.RED, U.ORG, U.YEL); over(img, l.rotate(ang, center=(x, y)))

# ---- Embers ----
def e_ward(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, C, 170, c), U.ORG[:3] + (150,), 26)
    d.polygon([(C, 80), (C + 135, 140), (C + 115, 340), (C, 440), (C - 115, 340), (C - 135, 140)], fill=U.DCR, outline=U.GLD, width=12)
    d.polygon([(C, 120), (C + 96, 164), (C + 80, 322), (C, 396), (C - 80, 322), (C - 96, 164)], fill=U.RED)
    flame(d, C, C + 10, 190, 120, U.ORG, U.YEL, hexc('FFF6DE'))
    for i in range(8):
        a = i * math.pi / 4; x = C + math.cos(a) * 215; y = C + math.sin(a) * 215; flame_at(img, x, y, 70, 40, math.degrees(a) + 90 + 180)
def e_lance(img):
    glow(img, lambda dd, c: dd.line([(30, 480), (430, 80)], fill=c, width=80), U.ORG[:3] + (180,), 22)
    sh = canvas(); sd = ImageDraw.Draw(sh)
    sd.rectangle([40, 240, 360, 272], fill=hexc('FFF1D0')); sd.rectangle([60, 250, 340, 262], fill=U.YEL)
    sd.polygon([(360, 210), (480, 256), (360, 302), (400, 256)], fill=hexc('FFFFFF')); sd.polygon([(372, 232), (452, 256), (372, 280)], fill=U.ORG)
    sd.rectangle([340, 226, 362, 286], fill=U.GLD)
    for i in range(7):
        x = 70 + i * 40; y = 256 + 36 * math.sin(i * 1.1); flame(sd, x, y, 80, 46, U.RED, U.ORG, U.YEL)
    over(img, sh.rotate(40, center=(C, C)))
def e_chain(img):
    d = ImageDraw.Draw(img); pts = [(90, 400), (200, 170), (330, 330), (430, 110)]
    zz = lambda a, b: [a, ((a[0] + b[0]) / 2 + 28, (a[1] + b[1]) / 2 - 26), ((a[0] + b[0]) / 2 - 28, (a[1] + b[1]) / 2 + 26), b]
    for a, b in zip(pts, pts[1:]):
        z = zz(a, b); glow(img, lambda dd, c, z=z: dd.line(z, fill=c, width=40), U.ORG[:3] + (190,), 8); d.line(z, fill=U.ORG, width=24, joint='curve'); d.line(z, fill=U.YEL, width=9, joint='curve')
    for i, p in enumerate(pts): figure(d, p[0], p[1] + 10, .5, U.DCR if i else U.RED, U.YEL); flame_at(img, p[0], p[1] - 60, 90, 54)
# ---- Winterfang ----
def w_barrage(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, 70, C, 90, c), U.ICE[:3] + (200,), 18); disc(d, 70, C, 54, hexc('FFFFFF')); snowflake(d, 70, C, 54, 8, U.ICE)
    for k, ang in enumerate((-62, -38, -14, 14, 38, 62)):
        L = 330 - abs(ang) * 1.2; sh = canvas(); sd = ImageDraw.Draw(sh); y = C
        sd.line([(110, y), (110 + L - 60, y)], fill=U.ICE[:3] + (110,), width=22)
        sd.polygon([(110 + L, y), (110 + L - 90, y - 24), (110 + L - 70, y), (110 + L - 90, y + 24)], fill=hexc('FFFFFF')); sd.polygon([(110 + L - 6, y), (110 + L - 80, y - 14), (110 + L - 66, y)], fill=U.ICE)
        over(img, sh.rotate(-ang, center=(70, C)))
def w_call(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, 150, 190, c), hexc('BCD4FF')[:3] + (150,), 30); disc(d, C, 150, 150, hexc('F4F8FF')); disc(d, C, 150, 120, hexc('DCE8FF'))
    for (x, y, s) in ((C, 270, 1.15), (110, 360, .85), (402, 360, .85)):
        glow(img, lambda dd, c, x=x, y=y: disc(dd, x, y, 80, c), U.ICE[:3] + (110,), 12); wolf_head(ImageDraw.Draw(img), x, y, s * .8, hexc('3A4A7A'), hexc('141C3A'), hexc('58E0FF'))
    for (x, y) in ((70, 470), (140, 440), (372, 440), (442, 470)):
        disc(d, x, y, 16, U.ICE); [disc(d, x + dx, y - 20, 7, U.ICE) for dx in (-14, 0, 14)]
# ---- Dawnbreaker ----
def d_verdict(img):
    glow(img, lambda dd, c: disc(dd, C, 300, 190, c), DG[:3] + (150,), 28); d = ImageDraw.Draw(img)
    for r, c in ((200, DO), (140, DG), (80, DW)): d.ellipse([C - r, 300 - r, C + r, 300 + r], outline=c, width=16)
    for a in (0, 90, 180, 270): rr = math.radians(a); d.line([(C + math.cos(rr) * 80, 300 + math.sin(rr) * 80), (C + math.cos(rr) * 250, 300 + math.sin(rr) * 250)], fill=DO, width=16)
    d.polygon([(C - 24, 0), (C + 24, 0), (C + 8, 300), (C - 8, 300)], fill=DW); d.polygon([(C - 8, 0), (C + 8, 0), (C + 3, 300), (C - 3, 300)], fill=DG)
    disc(d, C, 300, 34, DW)
    for x in (110, C, 402): U2.minisun(img, x, 70, 34, 8) if False else None
    for x in (100, C, 412): D.sun(img, x, 70, 54, 10) if False else None
    for x in (100, 156, 212): pass
    for i, x in enumerate((90, 200, 312, 422)): disc(d, x, 465, 22, DG if i < 3 else (90, 70, 50, 255)); 
def d_wing(img):
    d = ImageDraw.Draw(img)
    for i in range(4): d.line([(20, 130 + i * 90), (150 - i * 14, 130 + i * 90)], fill=GL[:3] + (190 - i * 30,), width=14)
    for sx in (1,):
        feather_wing_big(d)
    disc(d, 270, 330, 30, DG); disc(d, 270, 330, 16, DW)
def feather_wing_big(d):
    from icon_lib import feather_wing
    feather_wing(d, 270, 330, 8, 260, DW, DG, 1, 1.7); feather_wing(d, 270, 330, 7, 210, DC, DG, 1, 1.45); feather_wing(d, 270, 330, 6, 160, DW, DG, 1, 1.2)
    feather_wing(d, 270, 330, 6, 120, DC, DG, -1, 1.2)
def d_volley(img):
    for i, a in enumerate((-32, 0, 32)):
        sh = canvas(); sd = ImageDraw.Draw(sh)
        glow(sh, lambda dd, c: dd.rectangle([236, 90, 276, 440], fill=c), DG[:3] + (200,), 14)
        sd.polygon([(C, 20), (C - 40, 130), (C + 40, 130)], fill=DW); sd.polygon([(C, 50), (C - 18, 120), (C + 18, 120)], fill=DG)
        sd.rectangle([C - 14, 130, C + 14, 440], fill=DW); sd.rectangle([C - 5, 130, C + 5, 440], fill=DG); sd.rectangle([C - 40, 120, C + 40, 140], fill=DG)
        over(img, sh.rotate(-a, center=(C, 470)))
    D.sun(img, C, 480, 60, 12) if False else None
    d = ImageDraw.Draw(img); disc(d, C, 480, 40, DG); disc(d, C, 480, 24, DW); rays(d, C, 480, 40, 80, 12, 8, DG)
# ---- Last Bulwark ----
def b_wall(img):
    d = ImageDraw.Draw(img); SU_ = SU
    glow(img, lambda dd, c: dd.ellipse([20, 400, 492, 500], fill=c), SU.GLD[:3] + (160,), 20)
    for i, x in enumerate((100, 256, 412)):
        y = 270 - (i == 1) * 20; h = 200 + (i == 1) * 20
        glow(img, lambda dd, c, x=x, y=y, h=h: dd.rectangle([x - 74, y - h, x + 74, y + h], fill=c), SU.GLD[:3] + (110,), 16)
        d.rectangle([x - 74, y - h, x + 74, y + h], fill=SU.STL, outline=SU.DST, width=10); d.rectangle([x - 54, y - h + 20, x + 54, y + h - 20], fill=SU.DST)
        for yy in range(int(y - h + 50), int(y + h - 30), 70): d.line([(x - 54, yy), (x + 54, yy)], fill=hexc('2E2B34'), width=6)
        for (rx, ry) in ((x - 62, y - h + 12), (x + 62, y - h + 12), (x - 62, y + h - 12), (x + 62, y + h - 12)): disc(d, rx, ry, 7, SU.GLD)
        SU.sigil(d, x, y, 32)
def b_tide(img):
    d = ImageDraw.Draw(img)
    for k, (c0, y) in enumerate(((hexc('1A0E26'), 120), (hexc('2A1A3E'), 190), (hexc('3E2A5E'), 270))):
        pts = [(0, y)] + [(x, y + 44 * math.sin(x / 38 + k * 1.3) - 40) for x in range(0, 520, 12)] + [(512, 512), (0, 512)]; d.polygon(pts, fill=c0)
    for (x, y, r) in ((70, 130, 50), (200, 175, 44), (330, 120, 56), (450, 190, 46)): d.polygon([(x - r, y + r), (x - r // 2, y - r), (x + r // 3, y - r // 3), (x + r, y + r)], fill=hexc('6A5AA0'))
    for x in (110, 280, 420): disc(d, x, 205, 9, hexc('FF6060'))
    SU.shield(d, 340, 330, 125, 360); SU.sigil(d, 340, 320, 46)
    figure(d, 150, 400, .9, SU.STL); d.rectangle([128, 330, 176, 372], fill=SU.CRM); d.polygon([(150, 300), (140, 360), (160, 360)], fill=SU.CRM)
# ---- Crimson Sovereign ----
def s_crown(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, 300, 160, c), SU.CR[:3] + (130,), 26)
    d.polygon([(110, 400), (110, 250), (170, 320), (C - 60, 190), (C, 330), (C + 60, 190), (342, 320), (402, 250), (402, 400)], fill=SU.GLD2, outline=hexc('A8782A'), width=8)
    d.rectangle([110, 380, 402, 430], fill=hexc('C89A2E'), outline=hexc('A8782A'), width=8)
    for x in (C - 60, C + 60, 110, 402): d.polygon([(x - 10, 250 if x in (110, 402) else 190), (x + 10, 250 if x in (110, 402) else 190), (x, 130 if x not in (110, 402) else 190)], fill=hexc('C8B8BC'))
    d.polygon([(C - 16, 330), (C + 16, 330), (C + 12, 90), (C, 40), (C - 12, 90)], fill=hexc('E8D8DC'), outline=SU.BK2, width=4); d.polygon([(C - 5, 330), (C + 5, 330), (C + 3, 90), (C, 60), (C - 3, 90)], fill=SU.CR)
    disc(d, C, 405, 26, SU.CR); disc(d, C, 405, 12, hexc('F0A0A0'))
    for (x, y, a) in ((60, 120, -40), (450, 120, 40), (50, 300, -15), (462, 300, 15)): over(img, SU.sword_s(d, x, y, 170, 10, ang=a))
def s_stride(img):
    d = ImageDraw.Draw(img)
    for i in range(4): figure(d, 70 + i * 62, 310, 1.15, (SU.CR[0], 30, 44, 55 + i * 45)); d.rectangle([70 + i * 62 - 40, 300, 70 + i * 62 + 40, 320], fill=(SU.CR[0], 30, 44, 30 + i * 30))
    for i in range(5): d.line([(10, 110 + i * 72), (200 - i * 12, 110 + i * 72)], fill=SU.CR[:3] + (220,), width=16)
    figure(d, 400, 290, 1.4, SU.BLK, SU.CR); d.polygon([(340, 230), (250, 360), (300, 372), (360, 290)], fill=SU.DCR2); d.polygon([(340, 230), (270, 330), (310, 340), (350, 270)], fill=SU.CR)
    over(img, SU.sword_s(d, 320, 240, 320, 18, ang=-58))
def s_throne(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, 280, 220, c), SU.CR[:3] + (120,), 36)
    for i in range(13): a = -78 + i * 13; over(img, SU.sword_s(d, C, 370, 470, 14, ang=a))
    d.polygon([(C - 130, 480), (C - 110, 300), (C - 70, 290), (C - 70, 360), (C + 70, 360), (C + 70, 290), (C + 110, 300), (C + 130, 480)], fill=SU.BLK, outline=SU.GLD2, width=8)
    d.rectangle([C - 90, 360, C + 90, 420], fill=SU.DCR2, outline=SU.GLD2, width=6); d.rectangle([C - 120, 420, C + 120, 450], fill=SU.BK2, outline=SU.GLD2, width=6)
    d.rectangle([C - 80, 290, C + 80, 300], fill=SU.GLD2); disc(d, C, 330, 20, SU.CR)
# ---- Veil Empress ----
def v_mirror(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, 220, 200, c), SU.MOON[:3] + (150,), 26)
    d.rounded_rectangle([C - 22, 380, C + 22, 500], radius=14, fill=hexc('C8A0B0'), outline=SU.PRL, width=6)
    for i in range(18): a = i * math.pi / 9; disc(d, C + math.cos(a) * 190, 220 + math.sin(a) * 190, 24, SU.PRL)
    disc(d, C, 220, 170, hexc('E8A0B8')); disc(d, C, 220, 150, SU.SLV); disc(d, C, 220, 132, hexc('A8C4F0'))
    d.arc([C - 110, 110, C + 110, 330], 205, 275, fill=SU.PRL, width=20); SU.petal(d, C + 40, 240, 56, SU.ROS, .5); SU.petal(d, C - 50, 190, 36, SU.PRL, -.4)
    for (x, y) in ((70, 80), (450, 100)): rays(d, x, y, 0, 34, 4, 7, SU.PRL, .7)
def v_step(img):
    d = ImageDraw.Draw(img); figure(d, 120, 300, 1.15, (SU.SLV[0], SU.SLV[1], SU.SLV[2], 100))
    for k in range(5):
        bz = bez((170, 170 + k * 36), (260, 40 + k * 80), (340, 210 + k * 26)); d.line(bz, fill=(SU.PRL[0], SU.PRL[1], SU.PRL[2], 230), width=20, joint='curve')
    d.polygon([(330, 290), (470, 290), (500, 500), (300, 500)], fill=(SU.ROS[0], SU.ROS[1], SU.ROS[2], 190)); figure(d, 395, 250, 1.3, hexc('4A3A7A'), SU.MOON)
    d.line([(395, 300), (320, 230)], fill=hexc('F0D8C8'), width=16)
    for (x, y) in ((60, 110), (250, 70), (450, 80), (80, 450)): SU.petal(d, x, y, 30, SU.ROS, .6)
def v_lake(img):
    glow(img, lambda dd, c: disc(dd, C, 140, 120, c), SU.MOON[:3] + (170,), 22); d = ImageDraw.Draw(img); disc(d, C, 140, 96, SU.PRL)
    d.rectangle([0, 290, S, 512], fill=hexc('202C5A'))
    d.polygon([(130, 290), (160, 230), (200, 230), (C, 170), (312, 230), (352, 230), (382, 290)], fill=hexc('2A2250'), outline=SU.SLV, width=4)
    for x in (170, 230, 282, 342): d.rectangle([x - 8, 240, x + 8, 290], fill=hexc('F0D890'))
    for i, y in enumerate((320, 370, 420, 470)): SU.ell(d, C, y, 230 - i * 36, 24 - i * 3, 8, SU.MOON)
    d.polygon([(C - 12, 300), (C + 12, 300), (C + 64, 500), (C - 64, 500)], fill=(SU.PRL[0], SU.PRL[1], SU.PRL[2], 110))
    for (x, y) in ((90, 400), (430, 360), (360, 440)): SU.petal(d, x, y, 30, SU.ROS, 1); disc(d, x, y, 6, SU.PRL)
# ---- Fenrir ----
def f_lash(img):
    d = ImageDraw.Draw(img); pts = bez((70, 470), (30, 90), (420, 70), 9); glow(img, lambda dd, c: dd.line(pts, fill=c, width=60), SU.GL[:3] + (150,), 20); SU.chain(d, pts, 40, 18)
    d.rounded_rectangle([20, 430, 130, 500], radius=18, fill=SU.DBL, outline=SU.GL, width=12); disc(d, 75, 465, 14, SU.GL)
    d.polygon([(400, 30), (490, 90), (410, 160)], fill=SU.CY); d.polygon([(420, 70), (466, 92), (424, 122)], fill=hexc('FFFFFF'))
    for (x, y) in ((70, 300), (120, 190), (190, 120), (330, 90)): rays(d, x, y, 0, 28, 4, 6, hexc('FFFFFF'), .7)
def f_pounce(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, 300, 260, 190, c), SU.CY[:3] + (110,), 30)
    wolf_body(d, 230, 230, 1.0, SU.ICE, SU.DBL, SU.CY, rot=.3)
    for i in range(3): d.polygon([(380 + i * 34, 250), (410 + i * 34, 250), (460 + i * 24, 500), (430 + i * 24, 500)], fill=hexc('FFFFFF')); d.polygon([(386 + i * 34, 250), (402 + i * 34, 250), (450 + i * 24, 490), (438 + i * 24, 490)], fill=SU.CY)
    SU.ell(d, 160, 470, 150, 22, 10, SU.CY)
def f_breaks(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, 240, 230, c), SU.CY[:3] + (120,), 36); wolf_head(d, C, 230, 1.45, SU.ICE, SU.DBL, SU.CY, open_jaw=True)
    for (x, y, a) in ((60, 140, 30), (440, 120, -30), (40, 330, -20), (470, 330, 20), (110, 460, 10), (400, 470, -10)): l = canvas(); SU.chain(ImageDraw.Draw(l), [(x, y), (x + 40, y + 10)], 26, 11); over(img, l.rotate(a, center=(x, y)))
    for sx in (-1, 1): SU.bolt(d, C + sx * 215, 250, 120, 50, SU.CY)
def f_ragnarok(img):
    d = ImageDraw.Draw(img); d.rectangle([0, 0, S, 250], fill=hexc('2A2250'))
    for k in range(5): d.ellipse([-60 + k * 120, 120 - (k % 2) * 30, 120 + k * 120, 250], fill=hexc('3A3270'))
    glow(img, lambda dd, c: disc(dd, 380, 130, 100, c), hexc('FFFFFF')[:3] + (160,), 20); disc(d, 380, 130, 70, hexc('F4F0FF'))
    for x in (90, 230, 470): glow(img, lambda dd, c, x=x: SU.bolt(dd, x, 260, 130, 50, c), SU.CY[:3] + (230,), 12); SU.bolt(d, x, 260, 130, 50, SU.CY); SU.bolt(d, x, 260, 90, 24, hexc('FFFFFF'))
    d.polygon([(90, 512), (100, 400), (160, 320), (170, 230), (215, 205), (240, 290), (330, 330), (400, 290), (390, 380), (330, 420), (310, 512)], fill=SU.ICE)
    d.polygon([(170, 230), (180, 180), (206, 214)], fill=SU.VLT); disc(d, 232, 275, 9, SU.CY)
    d.arc([260, 140, 420, 300], 200, 300, fill=SU.CY, width=10)


def d_wing(img):
    from icon_lib import feather_wing
    d = ImageDraw.Draw(img)
    for i in range(4): d.line([(10, 120 + i * 90), (120 - i * 12, 120 + i * 90)], fill=GL[:3] + (200 - i * 30,), width=14)
    glow(img, lambda dd, c: disc(dd, 200, 300, 150, c), DG[:3] + (120,), 26)
    feather_wing(d, 190, 330, 9, 330, DW, DG, 1, 1.75); feather_wing(d, 190, 330, 8, 270, DC, DG, 1, 1.5); feather_wing(d, 190, 330, 7, 210, DW, DG, 1, 1.25)
    disc(d, 190, 330, 34, DG); disc(d, 190, 330, 18, DW)
    for i in range(4): d.polygon([(30 + i * 34, 420 + i * 18), (80 + i * 34, 396 + i * 18), (52 + i * 34, 446 + i * 18)], fill=DW)
def s_stride(img):
    d = ImageDraw.Draw(img)
    for i in range(4): figure(d, 60 + i * 62, 310, 1.2, (210, 40, 60, 70 + i * 50))
    for i in range(5): d.line([(10, 100 + i * 76), (210 - i * 10, 100 + i * 76)], fill=hexc('F08090')[:3] + (230,), width=16)
    figure(d, 400, 290, 1.5, hexc('3A3644'), hexc('FF4050')); d.polygon([(345, 220), (240, 370), (292, 384), (360, 290)], fill=SU.CR)
    over(img, SU.sword_s(d, 320, 240, 340, 20, blade=hexc('F0E0E4'), ang=-58))
def f_pounce(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, 280, 250, 150, c), SU.CY[:3] + (70,), 30)
    wolf_body(d, 250, 250, 1.4, SU.ICE, SU.DBL, SU.CY, rot=.28)
    for i in range(3): d.polygon([(400 + i * 30, 280), (426 + i * 30, 280), (470 + i * 22, 500), (446 + i * 22, 500)], fill=hexc('FFFFFF')); d.polygon([(406 + i * 30, 280), (420 + i * 30, 280), (462 + i * 22, 490), (452 + i * 22, 490)], fill=SU.CY)
    SU.ell(d, 190, 480, 170, 20, 10, SU.CY)
def v_step(img):
    d = ImageDraw.Draw(img); figure(d, 120, 320, 1.1, (SU.SLV[0], SU.SLV[1], SU.SLV[2], 90)); SU.ell(d, 120, 470, 80, 14, 6, SU.SLV)
    for k in range(4):
        bz = bez((350, 230 + k * 18), (230, 90 + k * 60), (130, 250 + k * 34)); d.line(bz, fill=(SU.PRL[0], SU.PRL[1], SU.PRL[2], 235), width=20 - k * 2, joint='curve')
    d.polygon([(335, 300), (455, 300), (480, 490), (310, 490)], fill=(SU.ROS[0], SU.ROS[1], SU.ROS[2], 220)); figure(d, 395, 250, 1.35, hexc('4A3A7A'), SU.MOON)
    d.line([(395, 300), (330, 235)], fill=hexc('F0D8C8'), width=16)
    for (x, y) in ((60, 110), (250, 60), (450, 80), (70, 440)): SU.petal(d, x, y, 30, SU.ROS, .6)

NEW = {'ember_cinder_ward': e_ward, 'ember_pyre_lance': e_lance, 'ember_inferno_chain': e_chain, 'winter_frost_barrage': w_barrage, 'winter_pack_call': w_call,
       'dawn_lightbringers_verdict': d_verdict, 'dawn_wingbeat_charge': d_wing, 'dawn_sunlance_volley': d_volley,
       'bulwark_sigil_wall': b_wall, 'bulwark_holding_the_tide': b_tide, 'sovereign_blade_crown': s_crown, 'sovereign_sanguine_stride': s_stride, 'sovereign_throne_of_swords': s_throne,
       'veil_pearl_mirror': v_mirror, 'veil_veil_step': v_step, 'veil_mirror_lake_court': v_lake,
       'gleipnir_chain_lash': f_lash, 'gleipnir_rending_pounce': f_pounce, 'gleipnir_gleipnir_breaks': f_breaks, 'gleipnir_ragnarok_howl': f_ragnarok}
ACCENT = {'ember': U2.THEME['ember'][3], 'winter': U2.THEME['winter'][2], 'dawn': hexc('FC9A2E'), 'bulwark': SU.THEME['bulwark'][3], 'sovereign': SU.THEME['sovereign'][3], 'veil': SU.THEME['veil'][2], 'gleipnir': SU.THEME['gleipnir'][3]}
THEME = dict(U2.THEME); THEME.update(SU.THEME)
if __name__ == '__main__':
    out = sys.argv[1]; os.makedirs(out, exist_ok=True)
    allfn = {}
    allfn.update(U2.KEEP); allfn.update(U2.NEW); allfn.update({k: v for k, v in SU.ICONS.items() if not k.startswith('hollow')}); allfn.update(NEW)
    for k, fn in allfn.items():
        im = canvas(); fn(im); pre = k.split('_')[0]; i, o, b1, b2 = THEME[pre]
        im = polish(im, ACCENT[pre]); tile(im, i, o, b1, b2, scale=.86).convert('RGB').resize((256, 256), Image.LANCZOS).convert('RGBA').save(os.path.join(out, k + '.png'))
    print(len(allfn), 'masters')
