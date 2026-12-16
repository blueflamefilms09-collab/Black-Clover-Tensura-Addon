"""KIT-B icon pass 3 (owner: make the weak icons better). Redraws ~21 weak icons and gives every UR icon the glow + shading pass. Usage: python3 gen_weak_v3.py <out_dir> -> 256px masters for all 76 icons."""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from icon_lib import *
import gen_ur_icons_v2 as U2, gen_sur_icons as SU, gen_dawn_icons as D, gen_ur_icons as U

figure, wolf_body, wolf_head, bez, snowflake, shard, rays, flame, glow = U2.figure, U2.wolf_body, U2.wolf_head, U2.bez, U2.snowflake, U2.shard, U2.rays, U2.flame, U2.glow
DW, DG, DO, DC, GL = U2.DW, U2.DG, U2.DO, U2.DC, U2.GL
crescent_blade = U2.crescent_blade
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


# ================= pass 4: owner kept Gleipnir Breaks, Mirror-Lake Court, Sigil Wall, Sunlance Volley, Throne of Swords, Pack Call; the other 14 are redone =================
def tf(pts, ox, oy, s, flip=1, rot=0.0):
    c, sn = math.cos(rot), math.sin(rot); out = []
    for x, y in pts:
        x, y = (x - 256) * flip, (y - 256); out.append((ox + (x * c - y * sn) * s, oy + (x * sn + y * c) * s))
    return out
WOLF_LEAP = {  # facing right, in a 512 box
 'torso': [(120, 260), (150, 210), (230, 190), (320, 200), (372, 230), (362, 292), (300, 322), (200, 322), (140, 302)],
 'head': [(340, 222), (400, 188), (452, 198), (492, 232), (470, 258), (420, 264), (382, 300), (350, 290)],
 'jaw': [(420, 262), (486, 268), (466, 304), (408, 290)], 'mouth': [(424, 262), (484, 266), (470, 284), (420, 276)],
 'ear': [(392, 196), (410, 146), (432, 196)], 'ear2': [(372, 204), (382, 160), (404, 200)],
 'fore': [(330, 290), (392, 340), (446, 372), (436, 392), (372, 364), (318, 322)], 'hind': [(150, 292), (118, 352), (66, 404), (54, 420), (112, 390), (172, 332)],
 'tail': [(126, 240), (70, 196), (6, 146), (40, 204), (96, 264)], 'mane': [(300, 190), (330, 150), (340, 200), (360, 160), (368, 214)],
}
def wolf_leap(d, ox, oy, s, fur, shade, eye, rot=0.0, flip=1):
    t = lambda k: tf(WOLF_LEAP[k], ox, oy, s, flip, rot)
    d.polygon(t('tail'), fill=shade); d.polygon(t('hind'), fill=shade); d.polygon(t('torso'), fill=fur); d.polygon(t('mane'), fill=shade); d.polygon(t('head'), fill=fur)
    d.polygon(t('ear'), fill=shade); d.polygon(t('ear2'), fill=fur); d.polygon(t('fore'), fill=fur); d.polygon(t('jaw'), fill=shade); d.polygon(t('mouth'), fill=(150, 40, 60, 255))
    for k in range(4):
        tp = tf([(432 + k * 3, 270), (440 + k * 3, 270), (436 + k * 3, 285)], ox, oy, s, flip, rot); d.polygon(tp, fill=(255, 255, 255, 255))
    ex, ey = tf([(440, 225)], ox, oy, s, flip, rot)[0]; disc(d, ex, ey, 8 * s, eye)
    for (cx, cy) in ((436, 392), (426, 378), (410, 366)):
        d.polygon(tf([(cx - 6, cy - 4), (cx + 22, cy + 8), (cx - 2, cy + 6)], ox, oy, s, flip, rot), fill=(255, 255, 255, 255))
WOLF_HOWL = [(60, 512), (80, 400), (130, 330), (170, 270), (200, 210), (212, 150), (250, 100), (290, 70), (400, 25), (420, 38), (340, 88), (384, 100), (300, 135), (272, 172), (292, 232), (332, 292), (334, 400), (322, 512)]
def wolf_howl(d, fur, shade, eye, ox=0, oy=0, s=1.0):
    P = lambda pts: [(ox + x * s, oy + y * s) for x, y in pts]
    d.polygon(P(WOLF_HOWL), fill=fur); d.polygon(P([(200, 112), (188, 46), (238, 96)]), fill=fur); d.polygon(P([(208, 108), (200, 70), (226, 98)]), fill=shade)
    d.polygon(P([(212, 150), (182, 160), (196, 200), (170, 208), (186, 250), (160, 262), (176, 300), (200, 210)]), fill=shade)           # mane spikes down the neck
    d.polygon(P([(272, 172), (292, 232), (332, 292), (300, 270), (262, 214)]), fill=shade)                                               # chest shadow
    d.polygon(P([(340, 88), (384, 100), (300, 135), (332, 104)]), fill=(150, 40, 60, 255))                                              # open mouth
    ex, ey = P([(300, 78)])[0]; disc(d, ex, ey, 9 * s, eye)
def lunger(d, x, y, s, fill, cape, blade, eye=None):
    """A lunging swordsman facing right, drawn about (x, y)."""
    P = lambda pts: [(x + px * s, y + py * s) for px, py in pts]
    d.polygon(P([(-30, -40), (-190, -10), (-250, 40), (-160, 30), (-40, 40)]), fill=cape)                   # cape streaming back
    d.polygon(P([(-40, 60), (-110, 150), (-150, 160), (-130, 120), (-70, 40)]), fill=fill)                    # back leg
    d.polygon(P([(-10, 60), (70, 130), (110, 190), (80, 196), (20, 140), (-40, 90)]), fill=fill)              # front leg
    d.polygon(P([(-50, -70), (30, -80), (50, 70), (-40, 70)]), fill=fill)                                     # torso
    d.polygon(P([(20, -60), (130, -40), (190, -50), (190, -30), (120, -10), (20, -10)]), fill=fill)           # sword arm
    disc(d, x - 4 * s, y - 100 * s, 36 * s, fill)                                                              # head
    if eye: d.polygon(P([(-8, -104), (30, -108), (26, -96)]), fill=eye)
    d.polygon(P([(180, -50), (380, -40), (400, -30), (380, -20), (180, -24)]), fill=blade); d.polygon(P([(190, -40), (380, -34), (392, -30), (380, -28), (190, -34)]), fill=(255, 255, 255, 255))
    d.rectangle([x + 170 * s, y - 64 * s, x + 184 * s, y - 8 * s], fill=(226, 176, 76, 255))
def dancer(d, x, y, s, skirt, skin, hair, alpha=255):
    P = lambda pts: [(x + px * s, y + py * s) for px, py in pts]
    c = lambda col: (col[0], col[1], col[2], alpha)
    d.polygon(P([(-10, 40), (-120, 200), (-60, 230), (40, 210), (110, 190), (30, 60)]), fill=c(skirt))         # flowing skirt
    d.polygon(P([(-30, -10), (30, -10), (40, 60), (-30, 60)]), fill=c(skirt))
    d.polygon(P([(-30, -10), (-100, -90), (-84, -100), (-14, -30)]), fill=c(skin)); d.polygon(P([(30, -10), (96, -100), (112, -88), (44, -20)]), fill=c(skin))   # raised arms
    disc(d, x, y - 40 * s, 30 * s, c(skin)); d.polygon(P([(-34, -60), (-70, 40), (-40, 30), (-24, -30)]), fill=c(hair)); d.polygon(P([(-30, -66), (34, -66), (28, -40), (-24, -40)]), fill=c(hair))
    d.polygon(P([(40, 200), (80, 280), (60, 290), (20, 220)]), fill=c(skin))
def knight_wings(d, x, y, s, plate, trim, wing, tip):
    from icon_lib import feather_wing
    feather_wing(d, x - 20 * s, y, 7, 300 * s, wing, tip, -1, 1.6); feather_wing(d, x + 20 * s, y, 7, 300 * s, wing, tip, 1, 1.6)
    d.polygon([(x - 70 * s, y - 40 * s), (x + 70 * s, y - 40 * s), (x + 50 * s, y + 130 * s), (x - 50 * s, y + 130 * s)], fill=plate, outline=trim, width=8)
    disc(d, x, y - 90 * s, 46 * s, plate); d.rectangle([x - 34 * s, y - 100 * s, x + 34 * s, y - 84 * s], fill=(20, 16, 12, 255)); d.polygon([(x - 8 * s, y - 136 * s), (x + 8 * s, y - 136 * s), (x, y - 190 * s)], fill=trim)

def e_ward(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, C, 210, c), U.ORG[:3] + (150,), 30)
    for i in range(12):
        a = i * math.pi / 6; r = 190; x = C + math.cos(a) * r; y = C + math.sin(a) * r; flame_at(img, x, y, 90 + (i % 2) * 24, 52, math.degrees(a) + 90 + 180 + 28)
    d = ImageDraw.Draw(img); ring(d, C, C, 150, 10, U.GLD)
    for k in range(6): a = k * math.pi / 3; d.polygon([(C + math.cos(a) * 150, C + math.sin(a) * 150), (C + math.cos(a + .1) * 120, C + math.sin(a + .1) * 120), (C + math.cos(a - .1) * 120, C + math.sin(a - .1) * 120)], fill=U.GLD)
    for r, col in ((118, U.DCR), (100, U.RED), (80, U.ORG), (56, U.YEL), (30, hexc('FFF6DE'))): disc(d, C, C, r, col)
def e_lance(img):
    glow(img, lambda dd, c: dd.line([(40, 470), (440, 70)], fill=c, width=90), U.ORG[:3] + (190,), 24)
    sh = canvas(); sd = ImageDraw.Draw(sh)
    sd.rectangle([30, 246, 330, 266], fill=hexc('8A6A4A')); sd.rectangle([30, 250, 330, 256], fill=hexc('C8A070'))
    sd.polygon([(330, 200), (500, 256), (330, 312), (372, 256)], fill=hexc('FFFFFF')); sd.polygon([(346, 226), (470, 256), (346, 286)], fill=U.YEL); sd.polygon([(360, 244), (440, 256), (360, 268)], fill=U.ORG)
    sd.rectangle([318, 214, 342, 298], fill=U.GLD)
    pts = [(60 + i * 18, 256 + 46 * math.sin(i * .42)) for i in range(16)]
    for i, (x, y) in enumerate(pts): disc(sd, x, y, 22 + i * 1.6, U.ORG if i % 2 else U.RED); disc(sd, x, y, 12 + i, U.YEL)
    for i, (x, y) in enumerate(pts[::-1]): pass
    over(img, sh.rotate(40, center=(C, C)))
    d = ImageDraw.Draw(img)
    for (x, y) in ((120, 80), (420, 440), (90, 400), (440, 120)): rays(d, x, y, 0, 26, 4, 6, hexc('FFF6DE'), .7)
def e_chain(img):
    d = ImageDraw.Draw(img); pts = [(80, 410), (190, 150), (330, 340), (440, 100)]
    for a, b in zip(pts, pts[1:]):
        mx, my = (a[0] + b[0]) / 2, (a[1] + b[1]) / 2; z = [a, (mx + 36, my - 34), (mx - 30, my + 28), (mx + 20, my + 4), b]
        glow(img, lambda dd, c, z=z: dd.line(z, fill=c, width=46), U.ORG[:3] + (200,), 9); d.line(z, fill=U.RED, width=30, joint='curve'); d.line(z, fill=U.ORG, width=18, joint='curve'); d.line(z, fill=hexc('FFFFFF'), width=7, joint='curve')
    for i, p in enumerate(pts):
        glow(img, lambda dd, c, p=p: disc(dd, p[0], p[1], 70, c), U.ORG[:3] + (150,), 10)
        disc(d, p[0], p[1] + 10, 46, U.DCR); d.polygon([(p[0] - 40, p[1] - 20), (p[0] - 60, p[1] - 62), (p[0] - 18, p[1] - 34)], fill=U.DCR); d.polygon([(p[0] + 40, p[1] - 20), (p[0] + 60, p[1] - 62), (p[0] + 18, p[1] - 34)], fill=U.DCR)
        disc(d, p[0] - 16, p[1], 8, U.YEL); disc(d, p[0] + 16, p[1], 8, U.YEL); flame_at(img, p[0], p[1] - 80, 100, 56)
def w_barrage(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, 66, C, 110, c), U.ICE[:3] + (210,), 22)
    for r, col in ((62, hexc('9ADCFF')), (46, U.ICE), (30, hexc('FFFFFF'))): disc(d, 66, C, r, col)
    snowflake(d, 66, C, 56, 7, hexc('6EC8F0'))
    for ang in (-64, -40, -16, 16, 40, 64):
        L = 400 - abs(ang) * 1.6; sh = canvas(); sd = ImageDraw.Draw(sh); y = C
        for k in range(5): sd.line([(120, y), (110 + L - 70, y)], fill=U.ICE[:3] + (130 - k * 20,), width=30 - k * 5)
        sd.polygon([(110 + L, y), (110 + L - 100, y - 32), (110 + L - 74, y), (110 + L - 100, y + 32)], fill=hexc('9ADCFF')); sd.polygon([(110 + L, y), (110 + L - 100, y - 32), (110 + L - 74, y)], fill=hexc('FFFFFF')); sd.polygon([(110 + L, y), (110 + L - 74, y), (110 + L - 100, y + 32)], fill=U.DBL)
        over(img, sh.rotate(-ang, center=(66, C)))
def d_verdict(img):
    glow(img, lambda dd, c: disc(dd, C, 300, 200, c), DG[:3] + (150,), 28); d = ImageDraw.Draw(img)
    for r, c in ((210, DO), (150, DG)): d.ellipse([C - r, 300 - r, C + r, 300 + r], outline=c, width=14)
    for a in (0, 90, 180, 270): rr = math.radians(a); d.line([(C + math.cos(rr) * 150, 300 + math.sin(rr) * 150), (C + math.cos(rr) * 250, 300 + math.sin(rr) * 250)], fill=DO, width=16)
    d.polygon([(C - 50, 440), (C - 60, 330), (C - 30, 270), (C + 30, 270), (C + 60, 330), (C + 50, 440)], fill=hexc('3A2A22')); disc(d, C, 250, 44, hexc('3A2A22'))
    d.polygon([(C - 36, 220), (C - 64, 160), (C - 20, 196)], fill=hexc('3A2A22')); d.polygon([(C + 36, 220), (C + 64, 160), (C + 20, 196)], fill=hexc('3A2A22'))
    disc(d, C - 16, 250, 8, DG); disc(d, C + 16, 250, 8, DG)
    glow(img, lambda dd, c: dd.polygon([(C - 22, 0), (C + 22, 0), (C + 6, 280), (C - 6, 280)], fill=c), DG[:3] + (230,), 12)
    d.polygon([(C - 26, 0), (C + 26, 0), (C + 8, 280), (C - 8, 280)], fill=DW); d.polygon([(C - 8, 0), (C + 8, 0), (C + 3, 280), (C - 3, 280)], fill=DG)
    for x in (90, C, 422): D.sun(img, x, 60, 52, 10) if False else None
    d = ImageDraw.Draw(img)
    for i, x in enumerate((96, 150, 204)): disc(d, x, 470, 22, DG); disc(d, x, 470, 12, DW)
def d_wing(img):
    d = ImageDraw.Draw(img)
    for i in range(4): d.line([(10, 150 + i * 80), (110 - i * 10, 150 + i * 80)], fill=GL[:3] + (200 - i * 30,), width=14)
    glow(img, lambda dd, c: disc(dd, 270, 280, 200, c), DG[:3] + (120,), 30)
    knight_wings(d, 290, 290, 1.0, hexc('E8E2D6'), DG, DW, DG)
    d.polygon([(340, 240), (500, 280), (500, 300), (340, 290)], fill=hexc('E8E2D6')); d.polygon([(500, 270), (512, 290), (500, 310)], fill=DW)
def b_tide(img):
    d = ImageDraw.Draw(img)
    pts = [(0, 40), (512, 40), (512, 330)] + [(512 - i * 14, 330 - 90 * math.sin(i * .12) - i * 2.5) for i in range(36)] + [(0, 280)]
    d.polygon([(0, 0), (512, 0), (512, 260), (440, 200), (380, 140), (300, 110), (210, 130), (130, 200), (60, 290), (0, 350)], fill=hexc('2A1A3E'))
    d.polygon([(0, 350), (60, 290), (130, 200), (210, 130), (300, 110), (380, 140), (360, 170), (300, 150), (230, 180), (170, 250), (110, 330), (40, 400), (0, 420)], fill=hexc('4E3A7E'))
    d.polygon([(300, 110), (380, 140), (440, 200), (420, 200), (360, 160), (300, 140)], fill=hexc('C8B8F0'))
    for (x, y) in ((90, 170), (200, 90), (330, 60), (430, 140)): disc(d, x, y, 12, hexc('FF5050')); disc(d, x + 40, y + 6, 12, hexc('FF5050'))
    for k in range(5): x = 40 + k * 100; d.polygon([(x, 300), (x + 30, 210 + (k % 2) * 30), (x + 60, 300)], fill=hexc('1A0E26'))
    SU.shield(d, 270, 380, 150, 380); SU.sigil(d, 270, 372, 52)
    disc(d, 270, 214, 40, SU.STL); d.rectangle([236, 206, 304, 222], fill=hexc('14101A')); d.polygon([(270, 176), (250, 130), (292, 130)], fill=SU.CRM)
def s_crown(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, 300, 190, c), SU.CR[:3] + (140,), 28)
    d.rectangle([100, 360, 412, 430], fill=hexc('C89A2E'), outline=hexc('A8782A'), width=8)
    for i, x in enumerate((130, 200, C, 312, 382)):
        h = 250 if i == 2 else (200 if i % 2 else 170); w = 38 if i == 2 else 30
        d.polygon([(x - w, 366), (x + w, 366), (x + w // 2, 366 - h * .6), (x, 366 - h), (x - w // 2, 366 - h * .6)], fill=hexc('F0E4E8'), outline=SU.BK2, width=5); d.polygon([(x - 6, 366), (x + 6, 366), (x + 4, 366 - h * .85), (x, 366 - h)], fill=SU.CR)
        d.rectangle([x - w - 8, 350, x + w + 8, 366], fill=SU.GLD2)
    for x in (130, 200, C, 312, 382): disc(d, x, 395, 15, SU.CR)
    for (x, y, a) in ((54, 110, -50), (458, 110, 50), (40, 260, -25), (472, 260, 25)):
        l = SU.sword_s(d, x, y, 150, 9, ang=0); over(img, l.rotate(a, center=(x, y)))
def s_stride(img):
    d = ImageDraw.Draw(img)
    for i in range(3): lunger(d, 110 + i * 60, 300, .62, (230, 60, 80, 55 + i * 40), (200, 40, 60, 40 + i * 30), (240, 150, 160, 60 + i * 40))
    for i in range(5): d.line([(10, 120 + i * 74), (200 - i * 14, 120 + i * 74)], fill=hexc('F08090')[:3] + (220,), width=14)
    lunger(d, 250, 300, .9, hexc('2A2630'), SU.CR, hexc('E8D8DC'), eye=hexc('FF4050'))
    d.arc([180, 70, 560, 450], 235, 300, fill=hexc('FF6070'), width=18)
def v_mirror(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: dd.ellipse([90, 20, 422, 420], fill=c), SU.MOON[:3] + (160,), 26)
    d.rounded_rectangle([C - 24, 400, C + 24, 500], radius=12, fill=hexc('C8A0B0'), outline=SU.PRL, width=6); disc(d, C, 500, 26, SU.ROS); disc(d, C, 500, 12, SU.PRL)
    d.ellipse([86, 16, 426, 416], fill=hexc('D8A0B0'), outline=SU.PRL, width=10)
    for i in range(22): a = i * math.pi * 2 / 22; disc(d, C + math.cos(a) * 168, 216 + math.sin(a) * 196, 17, SU.PRL)
    for sx in (-1, 1): d.polygon([(C + sx * 30, 28), (C + sx * 80, -6), (C + sx * 70, 40)], fill=SU.GLD2 if False else hexc('E8C8D0'))
    d.ellipse([112, 42, 400, 390], fill=SU.SLV); d.ellipse([128, 58, 384, 374], fill=hexc('A8C4F0'))
    d.polygon([(150, 120), (210, 70), (250, 70), (170, 190)], fill=(255, 255, 255, 200)); SU.petal(d, C + 40, 250, 70, SU.ROS, .5); SU.petal(d, C - 54, 200, 42, SU.PRL, -.4)
    for (x, y) in ((50, 60), (470, 90), (460, 380)): rays(d, x, y, 0, 36, 4, 8, SU.PRL, .7)
def v_step(img):
    d = ImageDraw.Draw(img)
    dancer(d, 150, 230, 1.0, SU.SLV, hexc('F0D8C8'), hexc('2A2038'), alpha=95)
    for k in range(4): bz = bez((330, 200 + k * 16), (240, 60 + k * 50), (160, 220 + k * 30)); d.line(bz, fill=(SU.PRL[0], SU.PRL[1], SU.PRL[2], 240), width=18 - k * 2, joint='curve')
    dancer(d, 380, 220, 1.15, SU.ROS, hexc('F0D8C8'), hexc('1A1424'))
    for (x, y) in ((60, 110), (250, 60), (460, 60), (70, 440), (440, 470)): SU.petal(d, x, y, 28, SU.ROS, .6)
def f_lash(img):
    d = ImageDraw.Draw(img); pts = bez((120, 410), (30, 70), (430, 60), 9); glow(img, lambda dd, c: dd.line(pts, fill=c, width=70), SU.GL[:3] + (160,), 22); SU.chain(d, pts, 42, 20)
    d.rounded_rectangle([40, 380, 180, 500], radius=30, fill=SU.ICE, outline=SU.DBL, width=10)
    for i in range(4): d.rounded_rectangle([54 + i * 32, 360, 84 + i * 32, 400], radius=12, fill=SU.ICE, outline=SU.DBL, width=6); d.polygon([(58 + i * 32, 360), (80 + i * 32, 360), (70 + i * 32, 322)], fill=hexc('FFFFFF'))
    d.polygon([(400, 20), (500, 90), (410, 170)], fill=SU.CY); d.polygon([(424, 70), (472, 92), (428, 124)], fill=hexc('FFFFFF'))
    for (x, y) in ((250, 40), (440, 200), (360, 130)): rays(d, x, y, 0, 30, 4, 7, hexc('FFFFFF'), .7)
def f_pounce(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, 270, 260, 170, c), SU.CY[:3] + (70,), 30)
    wolf_leap(d, 230, 250, 1.0, SU.ICE, hexc('9AB8E8'), SU.CY, rot=0.1)
    for i in range(3): d.polygon([(420 + i * 28, 300), (444 + i * 28, 300), (490 + i * 14, 510), (468 + i * 14, 510)], fill=hexc('FFFFFF')); d.polygon([(426 + i * 28, 300), (438 + i * 28, 300), (482 + i * 14, 500), (474 + i * 14, 500)], fill=SU.CY)
    SU.ell(d, 190, 490, 170, 18, 10, SU.CY)
def f_ragnarok(img):
    d = ImageDraw.Draw(img); d.rectangle([0, 0, S, 300], fill=hexc('231C48'))
    for k in range(6): d.ellipse([-70 + k * 110, 90 + (k % 2) * 40, 110 + k * 110, 250], fill=hexc('34286A'))
    glow(img, lambda dd, c: disc(dd, 410, 120, 100, c), hexc('FFFFFF')[:3] + (170,), 22); disc(d, 410, 120, 70, hexc('F4F0FF'))
    for x in (60, 200, 470): glow(img, lambda dd, c, x=x: SU.bolt(dd, x, 250, 150, 54, c), SU.CY[:3] + (230,), 12); SU.bolt(d, x, 250, 150, 54, SU.CY); SU.bolt(d, x, 250, 100, 26, hexc('FFFFFF'))
    wolf_howl(d, hexc('E4ECFF'), hexc('8AA4D8'), SU.CY, 70, 20, .95)
    for i in range(4): d.arc([300 + i * 30, 20 + i * 20, 520 + i * 10, 200 + i * 20], 200, 270, fill=SU.CY[:3] + (200 - i * 40,), width=8)


# ================= pass 5 (owner list): the remaining UR redo icons =================
def d_flare(img):
    glow(img, lambda dd, c: disc(dd, C, C, 230, c), DG[:3] + (190,), 36); d = ImageDraw.Draw(img)
    for r, a in ((230, 120), (180, 200)): d.ellipse([C - r, C - r, C + r, C + r], outline=DG[:3] + (a,), width=10)
    rays(d, C, C, 90, 250, 16, 14, DW); rays(d, C, C, 80, 170, 16, 18, DG, .2)
    for r, col in ((100, DG), (84, DW), (56, DC)): disc(d, C, C, r, col)
    for (x, y, sx) in ((70, 400, 1), (440, 400, -1), (C, 470, 1)):
        figure(d, x, y, .5, hexc('4A3A30')); d.line([(x, y - 20), (x + sx * 30, y - 70)], fill=hexc('4A3A30'), width=14)
def d_volley(img):
    glow(img, lambda dd, c: disc(dd, C, 430, 200, c), DG[:3] + (150,), 30)
    for a in (-38, -19, 0, 19, 38):
        sh = canvas(); sd = ImageDraw.Draw(sh); L = 400 - abs(a) * 2
        glow(sh, lambda dd, c: dd.rectangle([C - 18, 470 - L, C + 18, 470], fill=c), DG[:3] + (190,), 12)
        sd.polygon([(C, 470 - L - 60), (C - 44, 470 - L + 40), (C, 470 - L + 20), (C + 44, 470 - L + 40)], fill=DW); sd.polygon([(C, 470 - L - 30), (C - 20, 470 - L + 30), (C + 20, 470 - L + 30)], fill=DG)
        sd.polygon([(C - 56, 470 - L + 38), (C - 20, 470 - L + 30), (C - 26, 470 - L + 62)], fill=DW); sd.polygon([(C + 56, 470 - L + 38), (C + 20, 470 - L + 30), (C + 26, 470 - L + 62)], fill=DW)
        sd.rectangle([C - 8, 470 - L + 40, C + 8, 470], fill=DW); sd.rectangle([C - 3, 470 - L + 40, C + 3, 470], fill=DG)
        over(img, sh.rotate(-a, center=(C, 470)))
    d = ImageDraw.Draw(img); disc(d, C, 470, 44, DG); disc(d, C, 470, 28, DW); rays(d, C, 470, 44, 90, 14, 8, DG)
def e_crown(img):
    d = ImageDraw.Draw(img)
    for r, a in ((240, 130), (190, 210)): d.ellipse([C - r, 330 - r * .38, C + r, 330 + r * .38], outline=U.ORG[:3] + (a,), width=14)
    rays(d, C, 300, 110, 250, 14, 12, U.YEL)
    d.rectangle([120, 340, 392, 400], fill=U.GLD, outline=hexc('A8782A'), width=8)
    for i, x in enumerate((140, 200, C, 312, 372)):
        h = 140 if i == 2 else 100; d.polygon([(x - 28, 344), (x + 28, 344), (x, 344 - h)], fill=U.GLD, outline=hexc('A8782A'), width=6); disc(d, x, 344 - h, 12, U.RED)
        flame_at(img, x, 344 - h - 70, 110 if i == 2 else 84, 54)
    for x in (170, C, 342): disc(d, x, 370, 14, U.RED)
    for (x, y, sx) in ((50, 170, 1), (462, 200, -1)): figure(d, x, y, .45, U.DCR, U.YEL); flame_at(img, x, y - 60, 70, 40)
def e_wall(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: dd.rectangle([30, 120, 482, 440], fill=c), U.ORG[:3] + (130,), 36)
    for r in range(3):
        for k in range(8): x = 20 + k * 58 + (r % 2) * 29; d.rectangle([x, 380 + r * 36, x + 56, 414 + r * 36], fill=hexc('4A2A28') if (k + r) % 2 else hexc('3A2020'), outline=hexc('1A0E0C'), width=5)
    for i, x in enumerate((50, 120, 190, 256, 322, 392, 462)): flame_at(img, x, 300 - (i % 3) * 26 - (60 if i == 3 else 0), 250 + (i % 2) * 60 + (70 if i == 3 else 0), 100)
    d.rectangle([20, 372, 492, 384], fill=U.ORG)
    for (x, y) in ((90, 90), (430, 70), (250, 40)): rays(d, x, y, 0, 24, 4, 6, hexc('FFF6DE'), .7)
def e_meteor(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: dd.ellipse([40, 380, 472, 500], fill=c), U.ORG[:3] + (190,), 26)
    for k in range(5): d.line([(430 - k * 10, 20), (230, 300)], fill=U.ORG[:3] + (190 - k * 35,), width=int(120 - k * 22))
    glow(img, lambda dd, c: disc(dd, 230, 300, 120, c), U.ORG[:3] + (220,), 16)
    d.polygon([(130, 300), (170, 220), (260, 190), (330, 250), (340, 330), (270, 390), (170, 380)], fill=U.STONE2 if hasattr(U, 'STONE2') else hexc('3A2E2E'), outline=hexc('1A0E0C'), width=8)
    d.polygon([(160, 300), (190, 240), (250, 220), (300, 260), (300, 320), (250, 360), (190, 350)], fill=hexc('5A4A48'))
    for pts in (((190, 250), (230, 300), (210, 350)), ((260, 230), (280, 290), (320, 320))): d.line(list(pts), fill=U.ORG, width=10); d.line(list(pts), fill=U.YEL, width=4)
    d.ellipse([60, 420, 452, 490], outline=U.ORG, width=14); d.ellipse([130, 436, 382, 478], outline=U.YEL, width=8)
    for (x, y, r) in ((90, 140, 30), (440, 280, 26)):
        d.line([(x + 60, y - 70), (x, y)], fill=U.ORG[:3] + (170,), width=r); disc(d, x, y, r, hexc('3A2E2E')); disc(d, x, y, r - 8, U.ORG)
    for x in (60, 120, 400, 450): d.polygon([(x - 20, 470), (x, 410), (x + 20, 470)], fill=hexc('3A2E2E'))
def e_ult(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, 300, 250, c), U.ORG[:3] + (150,), 44)
    d.pieslice([10, 280, 502, 660], 180, 360, fill=U.DCR); d.pieslice([60, 320, 452, 660], 180, 360, fill=U.RED); d.pieslice([120, 370, 392, 660], 180, 360, fill=U.ORG)
    rays(d, C, 300, 160, 260, 16, 16, U.YEL)
    from icon_lib import phoenix
    phoenix(d, C, 190, 1.75, U.RED, U.ORG, U.YEL, U.DCR)
    for (x, y) in ((70, 90), (440, 80), (60, 330), (450, 340)): flame_at(img, x, y, 90, 50)
def w_rend(img):
    d = ImageDraw.Draw(img)
    for sgn in (-1, 1):
        sh = canvas(); sd = ImageDraw.Draw(sh)
        blade = [(-10, 40), (30, -70), (95, -190), (190, -300), (170, -200), (125, -110), (95, -20), (70, 50)]
        sd.polygon([(C + x * 1.0, 300 + y * 1.0) for x, y in blade], fill=hexc('F4FAFF'), outline=hexc('7AB4E0'), width=6)
        sd.polygon([(C + x * .9 + 6, 300 + y * .9) for x, y in blade[:6]], fill=hexc('BCE4FF'))
        for k in range(5): xx, yy = blade[1 + k % 6] if False else (30 + k * 36, -70 - k * 46); sd.polygon([(C + xx - 20, 300 + yy + 10), (C + xx - 52, 300 + yy - 6), (C + xx - 20, 300 + yy - 24)], fill=hexc('FFFFFF'))
        sd.rectangle([C - 60, 340, C + 90, 362], fill=hexc('A8B8D0')); sd.rectangle([C - 8, 360, C + 24, 440], fill=hexc('3A4A7A')); disc(sd, C + 8, 450, 24, hexc('E8F0FF'))
        shl = sh.rotate(0, center=(C, C)) if sgn > 0 else sh.transpose(Image.FLIP_LEFT_RIGHT)
        over(img, shl.rotate(-14 * sgn, center=(C, 400)))
    glow(img, lambda dd, c: disc(dd, C, 260, 70, c), hexc('FFFFFF')[:3] + (220,), 14)
    for (x, y) in ((70, 90), (440, 90), (80, 430), (440, 430)): snowflake(d, x, y, 34, 7, hexc('BCE4FF'))
def w_glacier(img):
    d = ImageDraw.Draw(img)
    for i in range(5): d.line([(10, 150 + i * 62), (200 - i * 14, 150 + i * 62)], fill=U.ICE[:3] + (220 - i * 30,), width=14)
    glow(img, lambda dd, c: dd.arc([120, 20, 600, 500], 200, 330, fill=c, width=90), U.ICE[:3] + (200,), 18)
    crescent_blade(d, 300, 280, 250, 200, 335, 48, hexc('FFFFFF'), hexc('9ADCFF'))
    wolf_leap(d, 170, 330, .75, hexc('E8F0FF'), hexc('7A9AD0'), U.ICE, rot=-.1)
    for i in range(5): shard(d, 300 + i * 38, 450 - i * 10, 34, 15, hexc('9ADCFF'), hexc('FFFFFF'))
def w_leap(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, 400, 110, 90, c), hexc('FFFFFF')[:3] + (170,), 20); disc(d, 400, 110, 56, hexc('F4F8FF'))
    d.arc([20, 160, 492, 720], 205, 335, fill=U.ICE[:3] + (190,), width=16)
    wolf_leap(d, 250, 190, .95, hexc('E8F0FF'), hexc('7A9AD0'), U.ICE, rot=.12)
    d.ellipse([60, 420, 452, 500], outline=U.ICE, width=16); d.ellipse([130, 436, 382, 488], outline=hexc('FFFFFF'), width=8)
    for i in range(7): a = math.radians(190 + i * 26); x = C + math.cos(a) * 200; shard(d, x, 440 + math.sin(a) * 30, 60 - abs(i - 3) * 8, 22, hexc('BCE4FF'), hexc('FFFFFF'))
def w_howl(img):
    d = ImageDraw.Draw(img); big = Image.new('L', (S, S), 0); ImageDraw.Draw(big).ellipse([340, 20, 490, 170], fill=255); cut = Image.new('L', (S, S), 0); ImageDraw.Draw(cut).ellipse([372, 10, 522, 160], fill=255)
    paste_mask(img, Image.composite(Image.new('L', (S, S), 0), big, cut), hexc('F4F8FF')); d = ImageDraw.Draw(img)
    wolf_howl(d, hexc('F2F6FF'), hexc('8AA4D8'), U.ICE, 10, 40, .95)
    for k in range(4):
        r = 80 + k * 60; d.arc([300 - r, 70 - r, 300 + r, 70 + r], 330, 40, fill=U.ICE[:3] + (230 - k * 50,), width=12)
    for (x, y) in ((420, 300), (460, 420), (120, 120)): snowflake(d, x, y, 34, 7, hexc('BCE4FF'))
def w_pounce(img):
    d = ImageDraw.Draw(img)
    for x in (330, 400, 470):
        glow(img, lambda dd, c, x=x: dd.polygon([(x, 0), (x + 24, 0), (x + 70, 512), (x + 40, 512)], fill=c), U.ICE[:3] + (150,), 8)
        d.polygon([(x, 0), (x + 24, 0), (x + 70, 512), (x + 40, 512)], fill=hexc('9ADCFF')); d.polygon([(x + 6, 0), (x + 14, 0), (x + 54, 512), (x + 46, 512)], fill=hexc('FFFFFF'))
    d.polygon([(70, 400), (40, 330), (80, 250), (190, 228), (270, 250), (300, 340), (270, 440), (140, 460)], fill=hexc('F2F6FF'), outline=hexc('9AB8E0'), width=6)
    for (x, y, r) in ((78, 262, 34), (146, 196, 38), (222, 190, 38), (286, 244, 34)):
        disc(d, x, y, r, hexc('F2F6FF')); d.line([(x, y - r + 8), (x + 8, y - r - 80), (x + 40, y - r - 120)], fill=hexc('FFFFFF'), width=18); d.line([(x, y - r + 8), (x + 8, y - r - 80), (x + 40, y - r - 120)], fill=hexc('7AB4E0'), width=6)
    disc(d, 190, 360, 66, hexc('7A9AD0')); [disc(d, x, y, 24, hexc('7A9AD0')) for (x, y) in ((100, 296), (180, 280), (262, 296))]

NEW = {'ember_cinder_ward': e_ward, 'ember_pyre_lance': e_lance, 'ember_inferno_chain': e_chain, 'winter_frost_barrage': w_barrage, 'winter_pack_call': w_call,
       'dawn_lightbringers_verdict': d_verdict, 'dawn_wingbeat_charge': d_wing, 'dawn_sunlance_volley': d_volley,
       'bulwark_sigil_wall': b_wall, 'bulwark_holding_the_tide': b_tide, 'sovereign_blade_crown': s_crown, 'sovereign_sanguine_stride': s_stride, 'sovereign_throne_of_swords': s_throne,
       'veil_pearl_mirror': v_mirror, 'veil_veil_step': v_step, 'veil_mirror_lake_court': v_lake,
       'gleipnir_chain_lash': f_lash, 'gleipnir_rending_pounce': f_pounce, 'gleipnir_gleipnir_breaks': f_breaks, 'gleipnir_ragnarok_howl': f_ragnarok}
ACCENT = {'ember': U2.THEME['ember'][3], 'winter': U2.THEME['winter'][2], 'dawn': hexc('FC9A2E'), 'bulwark': SU.THEME['bulwark'][3], 'sovereign': SU.THEME['sovereign'][3], 'veil': SU.THEME['veil'][2], 'gleipnir': SU.THEME['gleipnir'][3]}
THEME = dict(U2.THEME); THEME.update(SU.THEME)

# ================= pass 6: better wolf, redo list from the SUR feedback =================
W2 = {
 'tail': [(135, 235), (90, 190), (60, 120), (40, 50), (86, 96), (116, 150), (152, 215)],
 'hind2': [(180, 296), (132, 350), (96, 410), (80, 422), (74, 404), (116, 338)],
 'hind': [(160, 290), (100, 320), (40, 352), (26, 372), (60, 376), (120, 354), (182, 322)],
 'torso': [(130, 250), (170, 200), (260, 190), (330, 205), (350, 250), (330, 290), (250, 302), (170, 302)],
 'mane': [(296, 192), (316, 136), (334, 190), (352, 146), (362, 206)],
 'fore2': [(300, 290), (360, 350), (422, 392), (412, 406), (350, 380), (290, 322)],
 'head': [(350, 210), (395, 184), (440, 184), (500, 226), (492, 246), (440, 252), (395, 262), (360, 272)],
 'ruff': [(300, 200), (352, 216), (372, 284), (340, 304), (310, 272)],
 'fore': [(320, 280), (400, 318), (474, 328), (484, 350), (452, 354), (380, 352), (310, 308)],
 'ear': [(385, 190), (392, 122), (426, 186)], 'ear2': [(360, 200), (350, 138), (392, 192)],
 'jaw': [(430, 248), (500, 246), (480, 294), (420, 280)], 'mouth': [(436, 250), (494, 248), (484, 276), (428, 270)],
}
def wolf_leap2(d, ox, oy, s, fur, shade, eye, rot=0.0, flip=1):
    t = lambda k: tf(W2[k], ox, oy, s, flip, rot)
    for k, col in (('tail', shade), ('hind2', shade), ('hind', fur), ('torso', fur), ('mane', shade), ('fore2', shade), ('head', fur), ('ruff', hexc('FFFFFF') if False else fur), ('ear', shade), ('ear2', fur), ('fore', fur), ('jaw', shade), ('mouth', (150, 40, 60, 255))): d.polygon(t(k), fill=col)
    for k in range(4): d.polygon(tf([(446 + k * 9, 252), (454 + k * 9, 252), (450 + k * 9, 270)], ox, oy, s, flip, rot), fill=(255, 255, 255, 255))
    ex, ey = tf([(446, 216)], ox, oy, s, flip, rot)[0]; disc(d, ex, ey, 8 * s, eye)
    for (cx, cy) in ((478, 342), (488, 352), (412, 400), (420, 408), (28, 372), (78, 418)):
        d.polygon(tf([(cx - 6, cy - 6), (cx + 22, cy + 8), (cx - 2, cy + 10)], ox, oy, s, flip, rot), fill=(255, 255, 255, 255))
wolf_leap = wolf_leap2
def wolf_head_profile(d, ox, oy, s, fur, shade, eye, tongue=True):
    t = lambda k: [(ox + (x - 440) * s, oy + (y - 240) * s) for x, y in W2[k]]
    d.polygon(t('ear'), fill=shade); d.polygon(t('ear2'), fill=fur); d.polygon(t('head'), fill=fur); d.polygon(t('jaw'), fill=shade); d.polygon(t('mouth'), fill=(150, 40, 60, 255))
    for k in range(5): d.polygon([(ox + (446 + k * 11 - 440) * s, oy + (252 - 240) * s), (ox + (456 + k * 11 - 440) * s, oy + (252 - 240) * s), (ox + (451 + k * 11 - 440) * s, oy + (274 - 240) * s)], fill=(255, 255, 255, 255))
    ex, ey = ox + (446 - 440) * s, oy + (216 - 240) * s; disc(d, ex, ey, 9 * s, eye)
WOLF_HOWL[:] = [(50, 512), (62, 430), (100, 362), (160, 302), (190, 250), (205, 190), (216, 140), (270, 100), (400, 30), (414, 46), (350, 88), (392, 94), (320, 120), (264, 162), (252, 215), (288, 290), (300, 340), (294, 512)]
def wolf_howl(d, fur, shade, eye, ox=0, oy=0, s=1.0):
    P = lambda pts: [(ox + x * s, oy + y * s) for x, y in pts]
    d.polygon(P(WOLF_HOWL), fill=fur); d.polygon(P([(216, 140), (200, 70), (252, 112)]), fill=fur); d.polygon(P([(222, 130), (212, 92), (240, 116)]), fill=shade)
    d.polygon(P([(205, 190), (170, 200), (196, 232), (160, 248), (190, 280), (150, 300), (190, 250)]), fill=shade)
    d.polygon(P([(252, 215), (288, 290), (330, 340), (290, 330), (268, 290), (240, 240)]), fill=shade)
    d.polygon(P([(350, 88), (392, 94), (320, 120), (338, 100)]), fill=(150, 40, 60, 255))
    for k in range(4): d.polygon(P([(360 + k * 8, 88 + k * 0), (368 + k * 8, 90), (364 + k * 8, 104)]), fill=(255, 255, 255, 255))
    ex, ey = P([(290, 84)])[0]; disc(d, ex, ey, 9 * s, eye)
    d.polygon(P([(50, 512), (60, 440), (100, 400), (140, 470), (200, 512)]), fill=shade)

def b_quake(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: dd.ellipse([30, 360, 482, 500], fill=c), SU.GLD[:3] + (200,), 26)
    for a in range(0, 360, 30): r = math.radians(a); d.line([(C, 430), (C + math.cos(r) * 235, 430 + math.sin(r) * 62)], fill=hexc('FFC060') if a % 60 == 0 else SU.DST, width=10)
    SU.ell(d, C, 430, 235, 62, 14, SU.GLD); SU.ell(d, C, 430, 150, 40, 10, SU.STL)
    for (x, y, r) in ((90, 280, 34), (160, 160, 28), (360, 150, 38), (430, 300, 30), (260, 80, 26), (60, 150, 22)): d.polygon([(x - r, y), (x - r * .3, y - r), (x + r, y - r * .2), (x + r * .8, y + r), (x - r * .5, y + r * .9)], fill=SU.STL, outline=SU.DST, width=6)
    d.rounded_rectangle([170, 70, 342, 150], radius=18, fill=SU.DST, outline=SU.LST, width=8)           # wrist guard
    d.rounded_rectangle([150, 150, 362, 330], radius=40, fill=SU.LST, outline=SU.DST, width=10)          # back of the hand
    for i in range(4): d.line([(178 + i * 52, 250), (178 + i * 52, 322)], fill=SU.DST, width=8)
    for i in range(4): d.rounded_rectangle([150 + i * 54, 318, 198 + i * 54, 380], radius=22, fill=SU.STL, outline=SU.DST, width=8); d.line([(156 + i * 54, 330), (192 + i * 54, 330)], fill=SU.GLD, width=6)
    d.rectangle([182, 170, 330, 186], fill=SU.GLD); disc(d, C, 220, 20, SU.CRM)
def b_tide(img):
    d = ImageDraw.Draw(img)
    d.polygon([(0, 0), (512, 0), (512, 200), (430, 150), (360, 90), (270, 70), (190, 110), (140, 190), (70, 260), (0, 300)], fill=hexc('221436'))
    d.polygon([(0, 300), (70, 260), (140, 190), (190, 110), (270, 70), (360, 90), (330, 120), (280, 110), (230, 150), (190, 230), (120, 300), (50, 350), (0, 380)], fill=hexc('4E3A7E'))
    d.polygon([(270, 70), (360, 90), (430, 150), (400, 150), (340, 112), (280, 100)], fill=hexc('D8C8FF'))
    for hx in (80, 190, 310, 430):
        for f in range(5): d.polygon([(hx + f * 14 - 30, 210), (hx + f * 14 - 20, 210), (hx + f * 14 - 24, 290 - (f % 3) * 16)], fill=hexc('1A0E26'))
    for (x, y) in ((100, 150), (220, 100), (340, 70), (440, 130)): disc(d, x, y, 11, hexc('FF5050')); disc(d, x + 38, y + 6, 11, hexc('FF5050'))
    SU.shield(d, 330, 380, 140, 340); SU.sigil(d, 330, 372, 48)
    d.polygon([(110, 500), (120, 400), (170, 380), (200, 500)], fill=SU.STL); disc(d, 150, 340, 40, SU.STL); d.rectangle([120, 330, 180, 346], fill=hexc('14101A')); d.polygon([(150, 300), (130, 250), (174, 250)], fill=SU.CRM)
    d.rectangle([186, 380, 206, 470], fill=SU.LST)
def s_edge(img):
    d = ImageDraw.Draw(img)
    for i, (r, col) in enumerate(((270, hexc('F8D0D4')), (240, SU.CR), (210, SU.DCR2))):
        glow(img, lambda dd, c, r=r: dd.arc([20 - i * 10, 330 - r, 20 - i * 10 + 2 * r, 330 + r], 255, 340, fill=c, width=42), SU.CR[:3] + (150,), 14)
        d.arc([20 - i * 10, 330 - r, 20 - i * 10 + 2 * r, 330 + r], 255, 340, fill=col, width=30)
    for (x, y) in ((440, 360), (470, 420), (400, 440), (330, 480), (480, 320)): disc(d, x, y, 14, SU.CR); d.polygon([(x - 8, y - 4), (x + 8, y - 4), (x, y - 36)], fill=SU.CR)
    over(img, SU.sword_s(d, 140, 380, 360, 22, blade=hexc('F0E4E8'), ang=42))
def s_crown(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, 280, 220, c), SU.CR[:3] + (150,), 34)
    d.ellipse([60, 330, 452, 470], fill=hexc('2A0C14'), outline=SU.GLD2, width=10)
    for i in range(13):
        a = math.radians(200 + i * 11.5 - 0); x = C + math.cos(a) * 196; y = 400 + math.sin(a) * 66; h = 150 + 70 * math.cos((i - 6) * .22)
        d.polygon([(x - 17, y), (x + 17, y), (x, y - h)], fill=hexc('E8D8DC'), outline=SU.BK2, width=4); d.polygon([(x - 4, y), (x + 4, y), (x, y - h + 10)], fill=SU.CR)
    d.polygon([(60, 400), (452, 400), (452, 436), (C, 480), (60, 436)], fill=SU.GLD2, outline=hexc('A8782A'), width=8)
    for i in range(7): x = 90 + i * 55; disc(d, x, 430 + (abs(i - 3) * 4), 12, SU.CR if i % 2 == 0 else hexc('FFE0A0'))
    for (x, y, a) in ((56, 120, -35), (456, 120, 35), (40, 270, -18), (472, 270, 18)):
        l = SU.sword_s(d, x, y, 170, 10); over(img, l.rotate(a, center=(x, y)))
def s_stride(img):
    d = ImageDraw.Draw(img)
    for i in range(3): lunger(d, 90 + i * 60, 310, .78, (230, 60, 80, 50 + i * 40), (200, 40, 60, 40 + i * 30), (240, 150, 160, 70 + i * 40))
    for i in range(5): d.line([(8, 110 + i * 80), (210 - i * 14, 110 + i * 80)], fill=hexc('F08090')[:3] + (220,), width=14)
    lunger(d, 270, 310, 1.05, hexc('3A3644'), SU.CR, hexc('F0E4E8'), eye=hexc('FF4050'))
    d.arc([140, 40, 600, 480], 238, 302, fill=hexc('FF6070'), width=20)
def v_shot(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: dd.arc([-60, 40, 200, 480], 280, 80, fill=c, width=34), SU.ROS[:3] + (190,), 14)
    d.arc([-60, 40, 200, 480], 280, 80, fill=hexc('F0B090'), width=20); d.arc([-52, 50, 192, 470], 280, 80, fill=SU.PRL, width=5)
    d.line([(120, 55), (70, 260), (120, 465)], fill=SU.PRL, width=5)
    d.line([(70, 260), (470, 260)], fill=SU.SLV, width=10); d.polygon([(500, 260), (450, 240), (450, 280)], fill=SU.PRL)
    for k in range(3): SU.petal(d, 120 + k * 36, 260, 28, SU.ROS, 1.57); 
    for k in range(16):
        t = k / 15.0; a = t * 5.0; x = 150 + t * 300; y = 260 + math.sin(a * 1.6) * (30 + t * 110); SU.petal(d, x, y, 16 + t * 26, SU.ROS if k % 2 else SU.PRL, a)
    for (x, y) in ((60, 90), (440, 80), (450, 450), (80, 440)): rays(d, x, y, 0, 26, 4, 6, SU.PRL, .7)
def v_ten(img):
    glow(img, lambda dd, c: disc(dd, C, 150, 190, c), SU.MOON[:3] + (170,), 36); d = ImageDraw.Draw(img)
    for r, a in ((170, 90), (140, 150)): d.ellipse([C - r, 150 - r, C + r, 150 + r], outline=SU.PRL[:3] + (a,), width=8)
    disc(d, C, 150, 110, SU.PRL); disc(d, C, 150, 90, hexc('E8F0FF'))
    for i in range(22):
        x = 20 + i * 22; y0 = 200 + (i * 37 % 90); L = 190 + (i * 53 % 80)
        d.line([(x, y0), (x + 24, y0 + L)], fill=SU.SLV, width=7); SU.petal(d, x + 24, y0 + L + 10, 22, SU.ROS if i % 2 else SU.PRL, 2.9); d.polygon([(x - 7, y0 + 2), (x + 7, y0 + 2), (x, y0 - 24)], fill=SU.PRL)
    d.arc([60, 280, 452, 560], 200, 340, fill=hexc('F0B090'), width=16); d.line([(70, 460), (440, 460)], fill=SU.PRL, width=4)
    for (x, y) in ((60, 220), (450, 260), (240, 470)): SU.petal(d, x, y, 28, SU.ROS, .8)
def f_lash(img):
    d = ImageDraw.Draw(img); pts = bez((130, 400), (40, 120), (260, 120), 6) + bez((260, 120), (440, 130), (430, 40), 6)[1:]
    glow(img, lambda dd, c: dd.line(pts, fill=c, width=64), SU.GL[:3] + (170,), 22)
    for i, (x, y) in enumerate(pts):
        if i % 2 == 0: d.rounded_rectangle([x - 36, y - 22, x + 36, y + 22], radius=18, fill=SU.GL, outline=hexc('A8782A'), width=6); d.rounded_rectangle([x - 20, y - 8, x + 20, y + 8], radius=8, fill=hexc('2A2018'))
        else: d.rounded_rectangle([x - 22, y - 36, x + 22, y + 36], radius=18, fill=hexc('D8A838'), outline=hexc('A8782A'), width=6); d.rounded_rectangle([x - 8, y - 20, x + 8, y + 20], radius=8, fill=hexc('2A2018'))
    d.polygon([(410, 10), (500, 60), (430, 130), (440, 70)], fill=SU.CY); d.polygon([(430, 38), (474, 62), (436, 96)], fill=hexc('FFFFFF'))
    d.polygon([(70, 420), (60, 330), (110, 300), (200, 330), (210, 420), (170, 480), (100, 480)], fill=SU.ICE, outline=SU.DBL, width=8)
    for i in range(3): d.polygon([(76 + i * 40, 320), (96 + i * 40, 320), (86 + i * 40, 270)], fill=hexc('FFFFFF'))
    for (x, y) in ((250, 40), (440, 200), (330, 190)): rays(d, x, y, 0, 30, 4, 7, hexc('FFFFFF'), .7)
def f_pounce(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, 270, 250, 180, c), SU.CY[:3] + (80,), 30)
    wolf_leap(d, 220, 250, 1.0, SU.ICE, hexc('9AB8E8'), SU.CY, rot=0.14)
    for i in range(3): d.polygon([(430 + i * 26, 330), (452 + i * 26, 330), (496 + i * 10, 512), (474 + i * 10, 512)], fill=hexc('FFFFFF')); d.polygon([(436 + i * 26, 330), (446 + i * 26, 330), (490 + i * 10, 506), (480 + i * 10, 506)], fill=SU.CY)
    SU.ell(d, 190, 492, 170, 16, 10, SU.CY)
def f_frost(img):
    d = ImageDraw.Draw(img)
    for k, r in enumerate((230, 180, 130)): d.ellipse([C - r, 280 - r, C + r, 280 + r], outline=(SU.CY[0], SU.CY[1], SU.CY[2], 230 - k * 50), width=14)
    glow(img, lambda dd, c: disc(dd, C, 280, 150, c), SU.CY[:3] + (140,), 26)
    wolf_head(d, C, 270, 1.35, SU.ICE, SU.DBL, SU.CY, open_jaw=True)
    for a in range(0, 360, 45): r = math.radians(a); snowflake(d, C + math.cos(r) * 215, 280 + math.sin(r) * 215, 26, 6, hexc('FFFFFF')) if a % 90 == 0 else shard(d, C + math.cos(r) * 215, 280 + math.sin(r) * 215, 36, 14, hexc('BCE4FF'), hexc('FFFFFF'))
def f_storm(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, 260, 190, c), SU.CY[:3] + (100,), 30)
    wolf_head_profile(d, 180, 240, 1.7, SU.ICE, hexc('9AB8E8'), SU.CY)
    glow(img, lambda dd, c: SU.bolt(dd, 410, 270, 190, 90, c), SU.CY[:3] + (240,), 14); SU.bolt(d, 410, 270, 190, 90, SU.CY); SU.bolt(d, 410, 270, 140, 46, hexc('FFFFFF'))
    for (x, y) in ((470, 90), (40, 420), (460, 450)): SU.bolt(d, x, y, 50, 22, SU.CY)
def f_ragnarok(img):
    d = ImageDraw.Draw(img); d.rectangle([0, 0, S, 300], fill=hexc('231C48'))
    for k in range(6): d.ellipse([-70 + k * 110, 90 + (k % 2) * 40, 110 + k * 110, 250], fill=hexc('34286A'))
    glow(img, lambda dd, c: disc(dd, 400, 110, 100, c), hexc('FFFFFF')[:3] + (170,), 22); disc(d, 400, 110, 70, hexc('F4F0FF'))
    for x in (60, 190, 480): glow(img, lambda dd, c, x=x: SU.bolt(dd, x, 250, 150, 54, c), SU.CY[:3] + (230,), 12); SU.bolt(d, x, 250, 150, 54, SU.CY); SU.bolt(d, x, 250, 100, 26, hexc('FFFFFF'))
    wolf_howl(d, hexc('E4ECFF'), hexc('8AA4D8'), SU.CY, 70, 20, .98)
    for i in range(4): d.arc([320 + i * 24, 30 + i * 20, 520 + i * 10, 200 + i * 20], 200, 270, fill=SU.CY[:3] + (200 - i * 40,), width=8)
def w_howl(img):
    d = ImageDraw.Draw(img); big = Image.new('L', (S, S), 0); ImageDraw.Draw(big).ellipse([330, 20, 490, 180], fill=255); cut = Image.new('L', (S, S), 0); ImageDraw.Draw(cut).ellipse([364, 8, 524, 168], fill=255)
    paste_mask(img, Image.composite(Image.new('L', (S, S), 0), big, cut), hexc('F4F8FF')); d = ImageDraw.Draw(img)
    wolf_howl(d, hexc('F2F6FF'), hexc('8AA4D8'), U.ICE, 20, 50, .95)
    for k in range(4):
        r = 80 + k * 60; d.arc([310 - r, 90 - r, 310 + r, 90 + r], 320, 40, fill=U.ICE[:3] + (230 - k * 50,), width=12)
    for (x, y) in ((430, 300), (470, 420), (100, 110)): snowflake(d, x, y, 34, 7, hexc('BCE4FF'))
def e_meteor(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: dd.ellipse([20, 390, 492, 510], fill=c), U.ORG[:3] + (210,), 28)
    for k in range(6): d.line([(470 - k * 8, 10), (250, 290)], fill=U.ORG[:3] + (200 - k * 30,), width=int(130 - k * 20))
    glow(img, lambda dd, c: disc(dd, 250, 300, 130, c), U.ORG[:3] + (230,), 18)
    rock = [(120, 300), (150, 220), (230, 180), (320, 210), (360, 290), (330, 370), (240, 400), (160, 370)]
    d.polygon(rock, fill=hexc('2E2220'), outline=hexc('120A08'), width=8); d.polygon([(150, 300), (175, 238), (240, 206), (310, 230), (334, 290), (310, 350), (240, 376), (176, 350)], fill=hexc('5A4640'))
    for pts in (((170, 250), (220, 300), (200, 360)), ((270, 220), (290, 290), (330, 330)), ((190, 320), (250, 340), (300, 380))): d.line(list(pts), fill=U.ORG, width=12); d.line(list(pts), fill=U.YEL, width=5)
    d.ellipse([40, 430, 472, 500], outline=U.ORG, width=14); d.ellipse([110, 446, 402, 488], outline=U.YEL, width=8)
    for (x, y, r) in ((84, 120, 30), (440, 240, 26)): d.line([(x + 70, y - 80), (x, y)], fill=U.ORG[:3] + (180,), width=r); disc(d, x, y, r, hexc('2E2220')); disc(d, x, y, r - 8, U.ORG)
    for x in (50, 110, 400, 462): d.polygon([(x - 22, 490), (x, 420), (x + 22, 490)], fill=hexc('2E2220'))
def w_rend(img):
    d = ImageDraw.Draw(img)
    def fang(mirror):
        sh = canvas(); sd = ImageDraw.Draw(sh)
        blade = [(70, 470), (110, 360), (170, 240), (270, 120), (400, 30), (380, 120), (330, 220), (270, 320), (190, 440), (130, 480)]
        sd.polygon(blade, fill=hexc('F4FAFF'), outline=hexc('7AB4E0'), width=8); sd.polygon([(100, 450), (130, 360), (190, 250), (280, 140), (380, 70), (330, 160), (270, 250), (200, 350), (130, 440)], fill=hexc('BCE4FF'))
        for k in range(6): xx, yy = 150 + k * 46, 340 - k * 50; sd.polygon([(xx + 10, yy), (xx + 56, yy - 24), (xx + 22, yy + 30)], fill=hexc('FFFFFF'))
        return sh.transpose(Image.FLIP_LEFT_RIGHT) if mirror else sh
    over(img, fang(False)); over(img, fang(True))
    glow(img, lambda dd, c: disc(dd, C, 270, 70, c), hexc('FFFFFF')[:3] + (230,), 14)
    d = ImageDraw.Draw(img)
    for (x, y) in ((70, 90), (440, 90), (60, 440), (450, 440)): snowflake(d, x, y, 36, 7, hexc('BCE4FF'))
def d_wing(img):
    d = ImageDraw.Draw(img)
    for i in range(4): d.line([(8, 140 + i * 86), (120 - i * 10, 140 + i * 86)], fill=GL[:3] + (200 - i * 30,), width=14)
    glow(img, lambda dd, c: disc(dd, 280, 270, 210, c), DG[:3] + (130,), 32)
    from icon_lib import feather_wing
    feather_wing(d, 270, 290, 8, 270, DW, DG, -1, 1.7); feather_wing(d, 270, 290, 8, 270, DW, DG, 1, 1.7); feather_wing(d, 270, 290, 6, 190, DC, DG, -1, 1.4); feather_wing(d, 270, 290, 6, 190, DC, DG, 1, 1.4)
    d.polygon([(220, 230), (320, 230), (306, 410), (234, 410)], fill=hexc('E8E2D6'), outline=DG, width=8); disc(d, 270, 190, 46, hexc('E8E2D6')); d.rectangle([236, 184, 304, 200], fill=hexc('20160C'))
    d.polygon([(262, 144), (278, 144), (270, 90)], fill=DG); d.polygon([(300, 250), (470, 260), (470, 280), (300, 290)], fill=hexc('E8E2D6')); d.polygon([(470, 252), (500, 270), (470, 288)], fill=DW)


def b_quake(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: dd.ellipse([20, 340, 492, 500], fill=c), SU.GLD[:3] + (210,), 28)
    SU.ell(d, C, 420, 240, 70, 16, SU.GLD); SU.ell(d, C, 420, 170, 48, 12, hexc('FFC060'))
    d.ellipse([110, 370, 402, 470], fill=hexc('2A1A14'))
    for a in range(0, 360, 30): r = math.radians(a); d.line([(C, 420), (C + math.cos(r) * 235, 420 + math.sin(r) * 66)], fill=hexc('FFC060') if a % 60 == 0 else hexc('6A4A30'), width=9)
    for (x, w, h) in ((70, 56, 190), (150, 64, 250), (C, 80, 320), (362, 64, 250), (442, 56, 190)):
        d.polygon([(x - w, 430), (x - w * .8, 430 - h * .7), (x - w * .3, 430 - h), (x + w * .5, 430 - h * .85), (x + w, 430 - h * .4), (x + w * .9, 430)], fill=SU.STL, outline=SU.DST, width=8)
        d.polygon([(x - w * .3, 430 - h), (x + w * .5, 430 - h * .85), (x + w * .1, 430 - h * .5), (x - w * .4, 430 - h * .6)], fill=SU.LST)
    for (x, y, r) in ((40, 220, 24), (470, 230, 26), (110, 120, 20), (400, 100, 22), (256, 60, 18)): d.polygon([(x - r, y), (x, y - r), (x + r, y), (x, y + r)], fill=SU.STL, outline=SU.DST, width=5)
    for (x, y) in ((90, 90), (430, 160), (250, 20)): rays(d, x, y, 0, 26, 4, 6, hexc('FFE0A0'), .7)
def e_meteor(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: dd.ellipse([20, 400, 492, 510], fill=c), U.ORG[:3] + (210,), 28)
    glow(img, lambda dd, c: disc(dd, 190, 280, 150, c), U.ORG[:3] + (220,), 24)
    for k in range(7):
        t = k / 6; x = 190 + t * 290; y = 280 - t * 270; r = 100 - t * 70
        flame_at(img, x, y, 220 - t * 130, 150 - t * 110, 40) if False else (disc(d, x, y, r, (U.RED[0], U.RED[1] if k < 3 else 140, 30, 230 - k * 20)), disc(d, x - 4, y + 4, r * .62, (U.ORG[0], U.ORG[1], U.ORG[2], 240 - k * 20)))
    disc(d, 190, 280, 110, hexc('2E2220')); disc(d, 190, 280, 100, hexc('4A3A36'))
    for pts in (((120, 250), (170, 290), (150, 350)), ((210, 200), (230, 260), (280, 290)), ((130, 310), (200, 330), (250, 370))): d.line(list(pts), fill=U.ORG, width=12); d.line(list(pts), fill=U.YEL, width=5)
    disc(d, 150, 240, 20, hexc('5E4C48')); disc(d, 230, 330, 16, hexc('5E4C48'))
    d.ellipse([30, 440, 482, 505], outline=U.ORG, width=14); d.ellipse([110, 454, 402, 494], outline=U.YEL, width=8)
    for x in (60, 120, 400, 452): d.polygon([(x - 22, 480), (x, 420), (x + 22, 480)], fill=hexc('2E2220'))


# ================= pass 7: the eight that still read weak =================
def d_wing(img):
    from icon_lib import feather_wing
    d = ImageDraw.Draw(img)
    for i in range(5): d.line([(6, 110 + i * 78), (150 - i * 14, 110 + i * 78)], fill=GL[:3] + (210 - i * 30,), width=14)
    glow(img, lambda dd, c: disc(dd, 300, 270, 210, c), DG[:3] + (130,), 34)
    feather_wing(d, 320, 300, 9, 300, DW, DG, -1, 1.8); feather_wing(d, 320, 300, 8, 230, DC, DG, -1, 1.5)
    lunger(d, 290, 300, .78, hexc('E8E2D6'), DO, hexc('FFFFFF'), eye=None)
    d.rectangle([212, 190, 290, 206], fill=hexc('20160C')); disc(d, 252, 198, 6, DG)
    for i in range(4): d.polygon([(30 + i * 40, 440 + i * 14), (80 + i * 40, 416 + i * 14), (54 + i * 40, 466 + i * 14)], fill=DW)
def e_crown(img):
    glow(img, lambda dd, c: disc(dd, C, C, 240, c), U.ORG[:3] + (170,), 36); d = ImageDraw.Draw(img)
    for r, a in ((236, 130), (190, 210)): d.ellipse([C - r, C - r, C + r, C + r], outline=U.YEL[:3] + (a,), width=12)
    for i in range(12):
        a = i * math.pi / 6; flame_at(img, C + math.cos(a) * 160, C + math.sin(a) * 160, 150 if i % 2 == 0 else 110, 80, math.degrees(a) + 90 + 180)
    d = ImageDraw.Draw(img); disc(d, C, C, 100, U.DCR)
    d.polygon([(C - 80, C + 40), (C - 84, C - 30), (C - 40, C), (C, C - 70), (C + 40, C), (C + 84, C - 30), (C + 80, C + 40)], fill=U.GLD, outline=hexc('A8782A'), width=8)
    d.rectangle([C - 80, C + 30, C + 80, C + 62], fill=hexc('C89A2E'), outline=hexc('A8782A'), width=6)
    for x in (C - 40, C, C + 40): disc(d, x, C + 46, 9, U.RED)
    disc(d, C, C - 70, 12, U.RED)
def e_lance(img):
    glow(img, lambda dd, c: dd.line([(30, 480), (400, 110)], fill=c, width=100), U.ORG[:3] + (180,), 26)
    sh = canvas(); sd = ImageDraw.Draw(sh)
    sd.rectangle([60, 244, 330, 268], fill=hexc('8A6A4A'), outline=hexc('3A2A1A'), width=5); sd.rectangle([60, 250, 330, 258], fill=hexc('C8A070'))
    for x in (110, 170, 230): sd.rectangle([x, 240, x + 14, 272], fill=hexc('3A2A1A'))
    sd.polygon([(330, 190), (500, 256), (330, 322), (368, 256)], fill=hexc('FFFFFF'), outline=hexc('FFD890'), width=6); sd.polygon([(346, 222), (470, 256), (346, 290)], fill=U.YEL); sd.polygon([(360, 242), (440, 256), (360, 270)], fill=hexc('FFFFFF'))
    sd.rectangle([316, 206, 342, 306], fill=U.GLD, outline=hexc('A8782A'), width=5)
    over(img, sh.rotate(40, center=(C, C)))
    for k in range(9):
        t = k / 8.0; x = 360 - t * 300; y = 140 + t * 300; flame_at(img, x - 40, y + 50, 150 - t * 90, 90 - t * 50, 135)
    d = ImageDraw.Draw(img)
    for (x, y) in ((120, 80), (440, 420), (80, 300), (450, 140)): rays(d, x, y, 0, 26, 4, 6, hexc('FFF6DE'), .7)
def b_tide(img):
    d = ImageDraw.Draw(img)
    d.polygon([(0, 0), (512, 0), (512, 90), (430, 60), (350, 80), (270, 140), (200, 230), (110, 300), (0, 330)], fill=hexc('221436'))
    d.polygon([(0, 330), (110, 300), (200, 230), (270, 140), (350, 80), (430, 60), (512, 90), (512, 130), (440, 110), (370, 140), (310, 210), (250, 290), (150, 360), (0, 400)], fill=hexc('4E3A7E'))
    d.polygon([(350, 80), (430, 60), (512, 90), (512, 120), (440, 96), (370, 112)], fill=hexc('D8C8FF'))
    for (x, y) in ((90, 150), (190, 90), (330, 40), (440, 160)): disc(d, x, y, 12, hexc('FF5050')); disc(d, x + 40, y + 6, 12, hexc('FF5050'))
    for hx, hy in ((60, 250), (160, 190), (260, 150)):
        for f in range(5): d.polygon([(hx + f * 16 - 32, hy), (hx + f * 16 - 20, hy), (hx + f * 16 - 28, hy + 90 - (f % 3) * 20)], fill=hexc('1A0E26'))
    SU.shield(d, 290, 400, 190, 420); SU.sigil(d, 290, 390, 60)
    disc(d, 290, 168, 52, SU.STL); d.rectangle([250, 158, 330, 176], fill=hexc('14101A')); d.polygon([(290, 118), (268, 52), (316, 52)], fill=SU.CRM); d.polygon([(250, 150), (230, 210), (260, 190)], fill=SU.CRM)
    d.rectangle([180, 360, 200, 470], fill=SU.LST); d.polygon([(190, 340), (170, 360), (210, 360)], fill=SU.LST)
def v_step(img):
    d = ImageDraw.Draw(img); dancer(d, 190, 250, 1.05, SU.SLV, hexc('F0D8C8'), hexc('2A2038'), alpha=80)
    for k in range(4):
        bz = bez((350, 150 + k * 30), (500 - k * 40, 280), (330, 470 - k * 10)); d.line(bz, fill=(SU.PRL[0], SU.PRL[1], SU.PRL[2], 235), width=20 - k * 3, joint='curve')
        bz2 = bez((330, 140 + k * 26), (110 + k * 20, 90), (150, 330 + k * 20)); d.line(bz2, fill=(SU.ROS[0], SU.ROS[1], SU.ROS[2], 215), width=16 - k * 2, joint='curve')
    dancer(d, 340, 220, 1.5, SU.ROS, hexc('F0D8C8'), hexc('1A1424'))
    for (x, y) in ((50, 100), (250, 40), (470, 90), (60, 450), (460, 460)): SU.petal(d, x, y, 30, SU.ROS, .6)
def v_ten(img):
    glow(img, lambda dd, c: disc(dd, C, 150, 190, c), SU.MOON[:3] + (170,), 36); d = ImageDraw.Draw(img)
    for r, a in ((170, 90), (140, 150)): d.ellipse([C - r, 150 - r, C + r, 150 + r], outline=SU.PRL[:3] + (a,), width=8)
    disc(d, C, 150, 110, SU.PRL); disc(d, C, 150, 90, hexc('E8F0FF'))
    for i in range(13):
        a = math.radians(120 + i * 8.5); x0 = C + math.cos(a) * 110; y0 = 150 + math.sin(a) * 110; L = 360
        x1 = x0 + math.cos(a) * L; y1 = y0 + math.sin(a) * L
        glow(img, lambda dd, c, x0=x0, y0=y0, x1=x1, y1=y1: dd.line([(x0, y0), (x1, y1)], fill=c, width=22), SU.ROS[:3] + (150,), 8)
        d.line([(x0, y0), (x1, y1)], fill=hexc('F0E0F0'), width=9); d.line([(x0, y0), (x1, y1)], fill=SU.ROS, width=3)
        pa = a + math.pi / 2; d.polygon([(x1 + math.cos(a) * 26, y1 + math.sin(a) * 26), (x1 + math.cos(pa) * 12, y1 + math.sin(pa) * 12), (x1 - math.cos(pa) * 12, y1 - math.sin(pa) * 12)], fill=SU.PRL)
        SU.petal(d, x0 + math.cos(a) * 90, y0 + math.sin(a) * 90, 18, SU.ROS if i % 2 else SU.PRL, a)
    for (x, y) in ((70, 420), (450, 440), (250, 480), (40, 250), (480, 260)): SU.petal(d, x, y, 30, SU.ROS, .8)
def f_ragnarok(img):
    d = ImageDraw.Draw(img); d.rectangle([0, 0, S, S], fill=hexc('1C1640'))
    for k in range(6): d.ellipse([-70 + k * 110, 300 + (k % 2) * 40, 110 + k * 110, 470], fill=hexc('2A2058'))
    glow(img, lambda dd, c: disc(dd, 300, 190, 190, c), hexc('FFFFFF')[:3] + (190,), 34); disc(d, 300, 190, 150, hexc('F4F0FF')); disc(d, 300, 190, 120, hexc('E0E8FF'))
    for x in (50, 130, 480): glow(img, lambda dd, c, x=x: SU.bolt(dd, x, 250, 190, 60, c), SU.CY[:3] + (230,), 12); SU.bolt(d, x, 250, 190, 60, SU.CY); SU.bolt(d, x, 250, 130, 28, hexc('FFFFFF'))
    wolf_howl(d, hexc('141C44'), hexc('0A1030'), SU.CY, 90, 30, .98)
    for i in range(3): d.arc([330 + i * 26, 20 + i * 18, 520 + i * 10, 200 + i * 20], 200, 270, fill=SU.CY[:3] + (220 - i * 50,), width=8)
def w_howl(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, 290, 140, 170, c), hexc('FFFFFF')[:3] + (180,), 30); disc(d, 290, 140, 140, hexc('F4F8FF')); disc(d, 290, 140, 112, hexc('DCE8FF'))
    wolf_howl(d, hexc('2A4A8A'), hexc('142A5A'), U.ICE, 30, 50, .95)
    for k in range(4): r = 70 + k * 56; d.arc([330 - r, 110 - r, 330 + r, 110 + r], 320, 40, fill=U.ICE[:3] + (240 - k * 50,), width=12)
    for (x, y) in ((440, 330), (470, 440), (90, 100)): snowflake(d, x, y, 34, 7, hexc('FFFFFF'))

REDO_ALL = ['dawn_solar_flare', 'dawn_sunlance_volley', 'dawn_wingbeat_charge', 'ember_cinder_ward', 'ember_crown_flare', 'ember_flame_wall', 'ember_meteor_rain', 'ember_pyre_lance', 'ember_rise_of_the_great_phoenix',
        'winter_fang_rend', 'winter_glacier_fang_slash', 'winter_hoarfrost_leap', 'winter_howl_of_the_white', 'winter_pounce_rend',
        'bulwark_holding_the_tide', 'bulwark_rubble_quake', 'sovereign_crimson_edge', 'sovereign_blade_crown', 'sovereign_sanguine_stride', 'veil_petal_shot', 'veil_pearl_mirror', 'veil_veil_step', 'veil_ten_thousand_petal_arrows',
        'gleipnir_chain_lash', 'gleipnir_rending_pounce', 'gleipnir_frost_howl', 'gleipnir_storm_fang', 'gleipnir_ragnarok_howl']

def d_wing(img):
    from icon_lib import feather_wing
    d = ImageDraw.Draw(img)
    for i in range(4): d.line([(6, 160 + i * 64), (110 - i * 10, 160 + i * 64)], fill=GL[:3] + (200 - i * 30,), width=12)
    glow(img, lambda dd, c: disc(dd, C, 260, 230, c), DG[:3] + (140,), 36)
    for sg in (-1, 1):
        feather_wing(d, C + sg * 40, 270, 9, 270, DW, DG, sg, 1.7); feather_wing(d, C + sg * 40, 270, 8, 205, DC, DG, sg, 1.45); feather_wing(d, C + sg * 40, 270, 7, 150, DW, DG, sg, 1.2)
    disc(d, C, 270, 100, hexc('B8B2A6')); d.pieslice([C - 100, 170, C + 100, 370], 180, 360, fill=hexc('E8E2D6'), outline=DG, width=8)
    d.rectangle([C - 100, 266, C + 100, 360], fill=hexc('E8E2D6'), outline=DG, width=8); d.rectangle([C - 70, 270, C + 70, 296], fill=hexc('20160C')); d.rectangle([C - 8, 300, C + 8, 360], fill=hexc('20160C'))
    d.polygon([(C - 100, 300), (C - 120, 380), (C - 60, 360)], fill=hexc('C8C2B6')); d.polygon([(C + 100, 300), (C + 120, 380), (C + 60, 360)], fill=hexc('C8C2B6'))
    d.polygon([(C - 12, 170), (C + 12, 170), (C, 100)], fill=DG); d.rectangle([C - 100, 250, C + 100, 262], fill=DG)
def v_step(img):
    d = ImageDraw.Draw(img)
    for k, (x, a) in enumerate(((100, 60), (200, 110), (300, 170))): dancer(d, x, 270 - k * 8, .85, SU.SLV, hexc('F0D8C8'), hexc('2A2038'), alpha=a)
    d.arc([40, 80, 480, 480], 200, 330, fill=(SU.PRL[0], SU.PRL[1], SU.PRL[2], 210), width=10)
    dancer(d, 420, 240, 1.35, SU.ROS, hexc('F0D8C8'), hexc('1A1424'))
    for i in range(8): a = math.radians(205 + i * 16); SU.petal(d, 260 + math.cos(a) * 215, 300 + math.sin(a) * 190, 22 + (i % 3) * 5, SU.ROS if i % 2 else SU.PRL, a)
    for (x, y) in ((60, 440), (250, 470), (470, 90)): SU.petal(d, x, y, 28, SU.ROS, .6)


# ================= pass 8: wolves that read as wolves + the other weak ones =================
def sc(pts, cx, cy, k): return [(cx + (x - cx) * k, cy + (y - cy) * k) for x, y in pts]
HK = 1.32
def wolf_leap3(d, ox, oy, s, fur, shade, eye, rot=0.0, flip=1):
    t = lambda pts: tf(pts, ox, oy, s, flip, rot)
    H = lambda k: sc(W2[k], 380, 236, HK)
    ruff = [(250, 215), (330, 168), (392, 220), (370, 300), (300, 318), (258, 280)]
    for pts, col in ((W2['tail'], shade), (W2['hind2'], shade), (W2['hind'], fur), (W2['torso'], fur), (W2['mane'], shade), (W2['fore2'], shade)): d.polygon(t(pts), fill=col)
    d.polygon(t(ruff), fill=hexc('FFFFFF')); d.polygon(t(H('ear')), fill=shade); d.polygon(t(H('ear2')), fill=fur); d.polygon(t(H('head')), fill=fur); d.polygon(t(H('jaw')), fill=shade); d.polygon(t(H('mouth')), fill=(160, 40, 60, 255))
    d.polygon(t(W2['fore']), fill=fur)
    for k in range(5): d.polygon(t(sc([(446 + k * 9, 252), (454 + k * 9, 252), (450 + k * 9, 270)], 380, 236, HK)), fill=(255, 255, 255, 255))
    ex, ey = t(sc([(446, 216)], 380, 236, HK))[0]; disc(d, ex, ey, 10 * s, eye); disc(d, ex, ey, 4 * s, (255, 255, 255, 255))
    for (cx, cy) in ((478, 342), (488, 352), (412, 400), (420, 408), (28, 372), (78, 418)): d.polygon(t([(cx - 6, cy - 6), (cx + 22, cy + 8), (cx - 2, cy + 10)]), fill=(255, 255, 255, 255))
wolf_leap = wolf_leap3
FUR, SHD = hexc('C4D4EE'), hexc('5C78B0')
def wolf_head_profile(d, ox, oy, s, fur, shade, eye, tongue=True):
    t = lambda pts: [(ox + (x - 420) * s, oy + (y - 236) * s) for x, y in sc(pts, 380, 236, HK)]
    ruff = [(250, 215), (330, 168), (392, 220), (370, 300), (300, 318), (258, 280)]
    d.polygon([(ox + (x - 420) * s, oy + (y - 236) * s) for x, y in ruff], fill=hexc('FFFFFF'))
    d.polygon(t(W2['ear']), fill=shade); d.polygon(t(W2['ear2']), fill=fur); d.polygon(t(W2['head']), fill=fur); d.polygon(t(W2['jaw']), fill=shade); d.polygon(t(W2['mouth']), fill=(160, 40, 60, 255))
    for k in range(5): d.polygon(t([(446 + k * 9, 252), (454 + k * 9, 252), (450 + k * 9, 272)]), fill=(255, 255, 255, 255))
    ex, ey = t([(446, 216)])[0]; disc(d, ex, ey, 11 * s, eye); disc(d, ex, ey, 4 * s, (255, 255, 255, 255))
def w_leap(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, 400, 100, 90, c), hexc('FFFFFF')[:3] + (170,), 20); disc(d, 400, 100, 56, hexc('F4F8FF'))
    d.arc([10, 150, 502, 700], 205, 335, fill=U.ICE[:3] + (190,), width=16)
    wolf_leap(d, 250, 210, 1.15, FUR, SHD, U.ICE, rot=.1)
    d.ellipse([60, 430, 452, 500], outline=U.ICE, width=16); d.ellipse([130, 444, 382, 490], outline=hexc('FFFFFF'), width=8)
    for i in range(7): a = math.radians(190 + i * 26); x = C + math.cos(a) * 200; shard(d, x, 450 + math.sin(a) * 30, 60 - abs(i - 3) * 8, 22, hexc('BCE4FF'), hexc('FFFFFF'))
def w_glacier(img):
    d = ImageDraw.Draw(img)
    for i in range(5): d.line([(8, 170 + i * 62), (180 - i * 14, 170 + i * 62)], fill=U.ICE[:3] + (220 - i * 30,), width=14)
    glow(img, lambda dd, c: dd.arc([100, 10, 620, 500], 200, 335, fill=c, width=96), U.ICE[:3] + (200,), 18)
    crescent_blade(d, 300, 270, 250, 200, 338, 50, hexc('FFFFFF'), hexc('9ADCFF'))
    wolf_leap(d, 210, 350, .98, FUR, SHD, U.ICE, rot=-.05)
    for i in range(5): shard(d, 330 + i * 36, 455 - i * 10, 34, 15, hexc('9ADCFF'), hexc('FFFFFF'))
def f_pounce(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, 270, 250, 190, c), SU.CY[:3] + (90,), 30)
    wolf_leap(d, 220, 245, 1.12, FUR, SHD, SU.CY, rot=.16)
    for i in range(3): d.polygon([(436 + i * 24, 340), (458 + i * 24, 340), (500 + i * 8, 512), (480 + i * 8, 512)], fill=hexc('FFFFFF')); d.polygon([(442 + i * 24, 340), (452 + i * 24, 340), (494 + i * 8, 506), (486 + i * 8, 506)], fill=SU.CY)
    SU.ell(d, 190, 494, 170, 16, 10, SU.CY)
def f_storm(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, 260, 200, c), SU.CY[:3] + (110,), 30)
    wolf_head_profile(d, 170, 250, 2.05, FUR, SHD, SU.CY)
    glow(img, lambda dd, c: SU.bolt(dd, 420, 270, 200, 92, c), SU.CY[:3] + (240,), 14); SU.bolt(d, 420, 270, 200, 92, SU.CY); SU.bolt(d, 420, 270, 150, 46, hexc('FFFFFF'))
    for (x, y) in ((470, 80), (40, 440), (470, 450)): SU.bolt(d, x, y, 50, 22, SU.CY)
def w_maw(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, 240, 240, c), U.ICE[:3] + (130,), 40)
    for k in range(7): x = 20 + k * 78; d.polygon([(x - 26, 40), (x + 26, 40), (x, 110 + (k % 2) * 40)], fill=hexc('CFEFFF'), outline=hexc('7AB4E0'), width=5)
    wolf_head(d, C, 290, 2.05, hexc('E8F0FF'), hexc('5C78B0'), U.ICE, open_jaw=True)
    for (x, y) in ((50, 400), (460, 400), (90, 120), (430, 130)): snowflake(d, x, y, 34, 7, hexc('FFFFFF'))
def w_blizzard(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, C, 230, c), U.ICE[:3] + (130,), 34)
    for arm in range(3):
        pts = []
        for t in range(0, 70): a = arm * 2.09 + t * .11; r = 20 + t * 3.4; pts.append((C + math.cos(a) * r, C + math.sin(a) * r))
        d.line(pts, fill=(hexc('FFFFFF'), U.ICE, hexc('7AB4E0'))[arm], width=44, joint='curve'); d.line(pts, fill=hexc('FFFFFF'), width=12, joint='curve')
    disc(d, C, C, 56, hexc('0A1430')); disc(d, C, C, 40, U.ICE)
    for (x, y, r) in ((70, 80, 40), (450, 90, 36), (440, 430, 40), (70, 440, 34), (250, 40, 28), (250, 480, 28)): snowflake(d, x, y, r, 7, hexc('FFFFFF'))
    for i in range(8): a = math.radians(i * 45 + 20); shard(d, C + math.cos(a) * 220, C + math.sin(a) * 220, 30, 12, hexc('BCE4FF'), hexc('FFFFFF'))
def s_crown(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, 280, 230, c), SU.CR[:3] + (160,), 36)
    d.rectangle([70, 360, 442, 440], fill=SU.GLD2, outline=hexc('A8782A'), width=10); d.rectangle([70, 380, 442, 396], fill=hexc('C89A2E'))
    for i, x in enumerate((110, 183, C, 329, 402)):
        h = 270 if i == 2 else (210 if i % 2 else 170); w = 34 if i == 2 else 28
        d.polygon([(x - w, 366), (x + w, 366), (x + w * .6, 366 - h * .62), (x, 366 - h), (x - w * .6, 366 - h * .62)], fill=hexc('F4ECEE'), outline=SU.BK2, width=5); d.polygon([(x - 6, 366), (x + 6, 366), (x + 4, 366 - h * .88), (x, 366 - h)], fill=SU.CR)
        d.rectangle([x - w - 16, 346, x + w + 16, 366], fill=SU.GLD2, outline=hexc('A8782A'), width=5); disc(d, x, 366 - h - 4 if False else 340, 6, SU.CR)
    for x in (140, 256, 372): disc(d, x, 410, 18, SU.CR); disc(d, x, 410, 8, hexc('FFB0B0'))
    for (x, y, a) in ((50, 150, -40), (462, 150, 40)): l = SU.sword_s(d, x, y, 170, 10); over(img, l.rotate(a, center=(x, y)))
def d_volley(img):
    glow(img, lambda dd, c: disc(dd, C, 300, 230, c), DG[:3] + (150,), 34); d = ImageDraw.Draw(img)
    rays(d, C, 300, 120, 260, 16, 16, DG[:3] + (255,)); disc(d, C, 300, 120, DG); disc(d, C, 300, 100, DW); disc(d, C, 300, 70, DC)
    for a in (-30, 0, 30):
        sh = canvas(); sd = ImageDraw.Draw(sh)
        sd.rectangle([C - 10, 120, C + 10, 500], fill=hexc('B8884A'), outline=hexc('5A3A1A'), width=5); sd.rectangle([C - 4, 120, C + 4, 500], fill=hexc('E8C888'))
        for y in (250, 330, 410): sd.rectangle([C - 14, y, C + 14, y + 12], fill=DG)
        sd.polygon([(C, 0), (C - 46, 120), (C, 100), (C + 46, 120)], fill=DW, outline=hexc('C8A040'), width=5); sd.polygon([(C, 20), (C - 20, 110), (C + 20, 110)], fill=DG); sd.rectangle([C - 34, 116, C + 34, 130], fill=DG)
        over(img, sh.rotate(-a, center=(C, 520)))


# ---- pass 8b: a real wolf head (stop, slim muzzle, tall ear, cheek ruff) ----
HEAD = [(-120, -20), (-62, -72), (0, -72), (40, -48), (140, -26), (176, -16), (184, 8), (140, 12), (120, 18), (60, 30), (0, 52), (-60, 62), (-112, 40)]
JAW = [(60, 30), (150, 50), (168, 84), (140, 96), (60, 84), (8, 62)]
MOUTH = [(64, 32), (148, 52), (152, 70), (68, 74)]
EAR = [(-74, -62), (-52, -158), (14, -66)]; EAR_IN = [(-60, -70), (-50, -130), (-6, -68)]
RUFF = [(-120, -20), (-176, -8), (-130, 22), (-186, 42), (-124, 54), (-156, 96), (-90, 74), (-64, 116), (-34, 62)]
def head_prof(d, M, fur, shade, eye):
    P = lambda pts: [M(x, y) for x, y in pts]
    d.polygon(P(RUFF), fill=hexc('FFFFFF')); d.polygon(P(EAR), fill=shade); d.polygon(P(EAR_IN), fill=hexc('E89AA8') if False else fur)
    d.polygon(P(HEAD), fill=fur); d.polygon(P(JAW), fill=shade); d.polygon(P(MOUTH), fill=(170, 40, 60, 255))
    for k in range(5): x = 70 + k * 18; d.polygon(P([(x, 30 + k * 4), (x + 12, 34 + k * 4), (x + 6, 56 + k * 4)]), fill=(255, 255, 255, 255))
    for k in range(4): x = 80 + k * 18; d.polygon(P([(x, 80 - k * 2), (x + 12, 78 - k * 2), (x + 6, 56 + k * 2)]), fill=(255, 255, 255, 255))
    ex, ey = M(30, -26); r = M(41, -26)[0] - ex
    d.polygon([M(10, -38), M(52, -30), M(34, -12)], fill=eye); d.polygon([M(24, -30), M(40, -28), M(32, -20)], fill=(255, 255, 255, 255))
    d.polygon(P([(176, -16), (184, 8), (166, 6), (160, -14)]), fill=hexc('1A2038'))
def wolf_leap4(d, ox, oy, s, fur, shade, eye, rot=0.0, flip=1):
    t = lambda pts: tf(pts, ox, oy, s, flip, rot)
    ruff = [(250, 215), (330, 168), (392, 220), (370, 300), (300, 318), (258, 280)]
    for pts, col in ((W2['tail'], shade), (W2['hind2'], shade), (W2['hind'], fur), (W2['torso'], fur), (W2['mane'], shade), (W2['fore2'], shade)): d.polygon(t(pts), fill=col)
    d.polygon(t(ruff), fill=hexc('FFFFFF')); d.polygon(t(W2['fore']), fill=fur)
    M = lambda x, y: t([(425 + x * .9, 232 + y * .9)])[0]
    head_prof(d, M, fur, shade, eye)
    for (cx, cy) in ((478, 342), (488, 352), (412, 400), (420, 408), (28, 372), (78, 418)): d.polygon(t([(cx - 6, cy - 6), (cx + 22, cy + 8), (cx - 2, cy + 10)]), fill=(255, 255, 255, 255))
wolf_leap = wolf_leap4
def f_storm(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, 260, 200, c), SU.CY[:3] + (110,), 30)
    head_prof(d, lambda x, y: (200 + x * 1.7, 260 + y * 1.7), FUR, SHD, SU.CY)
    glow(img, lambda dd, c: SU.bolt(dd, 400, 300, 190, 90, c), SU.CY[:3] + (240,), 14); SU.bolt(d, 400, 300, 190, 90, SU.CY); SU.bolt(d, 400, 300, 140, 44, hexc('FFFFFF'))
    for (x, y) in ((470, 80), (40, 440), (470, 450)): SU.bolt(d, x, y, 50, 22, SU.CY)


# ---- pass 8c: no profile wolves (they read as sharks); front-facing heads and paws like the approved ones ----
def paw(d, x, y, s, fur, pad, claw):
    d.polygon([(x - 90 * s, y + 70 * s), (x - 100 * s, y - 20 * s), (x - 40 * s, y - 70 * s), (x + 40 * s, y - 70 * s), (x + 100 * s, y - 20 * s), (x + 90 * s, y + 70 * s), (x, y + 110 * s)], fill=fur)
    for (dx, dy, a) in ((-80, -60, -.35), (-28, -100, -.1), (28, -100, .1), (80, -60, .35)):
        bx, by = x + dx * s, y + dy * s; ca, sa = math.cos(a), math.sin(a)
        d.polygon([(bx - 14 * s, by), (bx + 14 * s, by), (bx + 4 * s + sa * 100 * s, by - ca * 100 * s)], fill=claw)
        disc(d, bx, by + 10 * s, 20 * s, fur)
    disc(d, x, y + 40 * s, 46 * s, pad)
    for (dx, dy) in ((-52, -6), (-18, -30), (18, -30), (52, -6)): disc(d, x + dx * s, y + dy * s, 16 * s, pad)
def w_leap(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, 400, 100, 90, c), hexc('FFFFFF')[:3] + (170,), 20); disc(d, 400, 100, 56, hexc('F4F8FF'))
    d.arc([0, 120, 512, 720], 205, 335, fill=U.ICE[:3] + (190,), width=16)
    glow(img, lambda dd, c: dd.ellipse([40, 400, 472, 500], fill=c), U.ICE[:3] + (200,), 24)
    d.ellipse([40, 410, 472, 500], outline=U.ICE, width=16); d.ellipse([120, 428, 392, 484], outline=hexc('FFFFFF'), width=8)
    paw(d, C, 260, 1.15, FUR, hexc('7A9AD0'), hexc('FFFFFF'))
    for i in range(9): a = math.radians(185 + i * 21); x = C + math.cos(a) * 215; shard(d, x, 450 + math.sin(a) * 28, 70 - abs(i - 4) * 9, 24, hexc('BCE4FF'), hexc('FFFFFF'))
def w_glacier(img):
    d = ImageDraw.Draw(img)
    for i in range(5): d.line([(6, 150 + i * 70), (190 - i * 14, 150 + i * 70)], fill=U.ICE[:3] + (220 - i * 30,), width=14)
    glow(img, lambda dd, c: dd.arc([60, -20, 640, 540], 190, 340, fill=c, width=110), U.ICE[:3] + (200,), 20)
    crescent_blade(d, 280, 270, 270, 192, 340, 62, hexc('FFFFFF'), hexc('9ADCFF'))
    wolf_head(d, 130, 330, .7, hexc('E8F0FF'), hexc('5C78B0'), U.ICE)
    for i in range(6): shard(d, 280 + i * 36, 470 - i * 8, 36, 15, hexc('9ADCFF'), hexc('FFFFFF'))
def f_pounce(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, C, 220, c), SU.CY[:3] + (110,), 34)
    paw(d, 130, 290, .85, FUR, hexc('7A9AD0'), hexc('FFFFFF')); paw(d, 382, 290, .85, FUR, hexc('7A9AD0'), hexc('FFFFFF'))
    wolf_head(d, C, 250, 1.15, hexc('F2F6FF'), hexc('5C78B0'), SU.CY, open_jaw=True)
    for i in range(3): d.polygon([(130 + i * 120, 400), (150 + i * 120, 400), (190 + i * 100, 512), (170 + i * 100, 512)], fill=SU.CY)
def f_storm(img):
    d = ImageDraw.Draw(img); glow(img, lambda dd, c: disc(dd, C, 260, 220, c), SU.CY[:3] + (120,), 34)
    wolf_head(d, C, 250, 1.75, hexc('F2F6FF'), hexc('5C78B0'), SU.CY, open_jaw=True)
    for sx in (-1, 1): glow(img, lambda dd, c, sx=sx: SU.bolt(dd, C + sx * 215, 250, 190, 70, c), SU.CY[:3] + (240,), 14); SU.bolt(d, C + sx * 215, 250, 190, 70, SU.CY); SU.bolt(d, C + sx * 215, 250, 140, 32, hexc('FFFFFF'))
    glow(img, lambda dd, c: SU.bolt(dd, C, 430, 70, 46, c), SU.CY[:3] + (240,), 12); SU.bolt(d, C, 430, 70, 46, SU.CY)

REDO = ['winter_hoarfrost_leap', 'winter_glacier_fang_slash', 'gleipnir_rending_pounce', 'gleipnir_storm_fang', 'winter_fimbulwinter_maw', 'winter_blizzard_circle', 'sovereign_blade_crown', 'dawn_sunlance_volley']
FN_OLD = {'dawn_solar_flare': d_flare, 'dawn_sunlance_volley': d_volley, 'dawn_wingbeat_charge': d_wing, 'ember_cinder_ward': e_ward, 'ember_crown_flare': e_crown, 'ember_flame_wall': e_wall, 'ember_meteor_rain': e_meteor,
      'ember_pyre_lance': e_lance, 'ember_rise_of_the_great_phoenix': e_ult, 'winter_fang_rend': w_rend, 'winter_glacier_fang_slash': w_glacier, 'winter_hoarfrost_leap': w_leap, 'winter_howl_of_the_white': w_howl,
      'winter_pounce_rend': w_pounce, 'bulwark_holding_the_tide': b_tide, 'sovereign_blade_crown': s_crown, 'sovereign_sanguine_stride': s_stride, 'veil_pearl_mirror': v_mirror, 'veil_veil_step': v_step,
      'gleipnir_chain_lash': f_lash, 'gleipnir_rending_pounce': f_pounce, 'gleipnir_ragnarok_howl': f_ragnarok,
      'bulwark_rubble_quake': b_quake, 'sovereign_crimson_edge': s_edge, 'veil_petal_shot': v_shot, 'veil_ten_thousand_petal_arrows': v_ten, 'gleipnir_frost_howl': f_frost, 'gleipnir_storm_fang': f_storm}
FN = dict(FN_OLD); FN.update({'winter_fimbulwinter_maw': w_maw, 'winter_blizzard_circle': w_blizzard, 'winter_hoarfrost_leap': w_leap, 'winter_glacier_fang_slash': w_glacier, 'gleipnir_rending_pounce': f_pounce, 'gleipnir_storm_fang': f_storm, 'sovereign_blade_crown': s_crown, 'dawn_sunlance_volley': d_volley})
if __name__ == '__main__' and len(sys.argv) > 2 and sys.argv[2] == 'redo':
    out = sys.argv[1]; os.makedirs(out, exist_ok=True)
    for k in REDO:
        im = canvas(); FN[k](im); pre = k.split('_')[0]; i_, o_, b1, b2 = THEME[pre]
        im = polish(im, ACCENT[pre]); tile(im, i_, o_, b1, b2, scale=.86).convert('RGB').resize((256, 256), Image.LANCZOS).convert('RGBA').save(os.path.join(out, k + '.png'))
    print(len(REDO), 'redo masters'); sys.exit(0)
if __name__ == '__main__':
    out = sys.argv[1]; os.makedirs(out, exist_ok=True)
    allfn = {}
    allfn.update(U2.KEEP); allfn.update(U2.NEW); allfn.update({k: v for k, v in SU.ICONS.items() if not k.startswith('hollow')}); allfn.update(NEW)
    for k, fn in allfn.items():
        im = canvas(); fn(im); pre = k.split('_')[0]; i, o, b1, b2 = THEME[pre]
        im = polish(im, ACCENT[pre]); tile(im, i, o, b1, b2, scale=.86).convert('RGB').resize((256, 256), Image.LANCZOS).convert('RGBA').save(os.path.join(out, k + '.png'))
    print(len(allfn), 'masters')
