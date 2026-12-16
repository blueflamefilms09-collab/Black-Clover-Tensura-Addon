"""Dawnbreaker Knight kit icons (12). Usage: python3 gen_dawn_icons.py <out_dir> -> masters <out_dir>/<id>.png (256px)."""
import sys, os, math
from icon_lib import *

WH, GO, OR, CR, DK = hexc('FFFCF6'), hexc('F0BE46'), hexc('FC7A2E'), hexc('FFF6DE'), hexc('5A2A12')
GL = hexc('FFD878')

def sun(img, x=C, y=C, r=120, n=16, rot=0.0):
    glow(img, lambda d, c: disc(d, x, y, r + 40, c), GL[:3] + (160,), 36)
    d = ImageDraw.Draw(img)
    rays(d, x, y, r, r + 90, n, 16, GO, rot)
    disc(d, x, y, r, GO); disc(d, x, y, r - 18, WH); disc(d, x, y, r - 52, CR)

def blade_v(img, x, y, L, bw=26):
    d = ImageDraw.Draw(img); sword(d, x, y, L, WH, GO, GO, DK, bw=bw)

def unique(img):
    sun(img, C, 190, 95, 12); blade_v(img, C, 330, 300)
def daybreak_cleave(img):
    glow(img, lambda d, c: d.pieslice([40, 90, 470, 520], 200, 340, fill=c), GO, 30)
    m = crescent(None, C, 300, 210, 0, 0) if False else None
    big = Image.new('L', (S, S), 0); bd = ImageDraw.Draw(big)
    bd.ellipse([40, 140, 472, 572], fill=255); cut = Image.new('L', (S, S), 0); ImageDraw.Draw(cut).ellipse([40, 215, 472, 647], fill=255)
    arc = Image.composite(Image.new('L', (S, S), 0), big, cut)
    paste_mask(img, arc, WH); inner = arc.filter(ImageFilter.MinFilter(9)); paste_mask(img, inner, CR)
    d = ImageDraw.Draw(img); rays(d, C, 150, 20, 90, 3, 10, GO, -1.57)
def aegis(img):
    d = ImageDraw.Draw(img); glow(img, lambda d, c: disc(d, C, C, 150, c), GO[:3] + (150,), 30)
    for i in range(4):
        a = i * math.pi / 2 + .6; x = C + math.cos(a) * 150; y = C + math.sin(a) * 150
        d2 = ImageDraw.Draw(img); feather_wing(d2, x, y, 1, 0, WH, GO)
        poly(d2, [(x + math.cos(a) * 80, y + math.sin(a) * 80), (x - math.sin(a) * 40, y + math.cos(a) * 40), (x - math.cos(a) * 80, y - math.sin(a) * 80), (x + math.sin(a) * 40, y - math.cos(a) * 40)], WH, GO)
    disc(d, C, C, 46, GO); disc(d, C, C, 28, CR)
def wingbeat(img):
    d = ImageDraw.Draw(img)
    for i in range(3): line(d, (60, 150 + i * 70), (240 - i * 40, 150 + i * 70), 12, GL[:3] + (200 - i * 50,))
    feather_wing(d, 250, 300, 6, 230, WH, GO, 1, 1.4); feather_wing(d, 250, 300, 5, 190, CR, GO, 1, 1.2)
    disc(d, 250, 300, 22, GO)
def volley(img):
    d = ImageDraw.Draw(img)
    for i, a in enumerate([-0.5, 0, 0.5]):
        x0, y0 = 120, 430; L = 380; x1 = x0 + math.sin(a) * L + 70 * (i == 1); y1 = y0 - math.cos(a) * L
        glow(img, lambda dd, c: dd.line([(x0 + 20, y0), (x1, y1)], fill=c, width=26), GO[:3] + (180,), 14)
        d.line([(x0 + 20 * i, y0), (x1, y1)], fill=WH, width=18); d.line([(x0 + 20 * i, y0), (x1, y1)], fill=GO, width=6)
        d.polygon([(x1, y1 - 40), (x1 - 24, y1 + 22), (x1 + 24, y1 + 22)], fill=WH)
def smite(img):
    d = ImageDraw.Draw(img)
    glow(img, lambda dd, c: dd.rectangle([C - 40, 20, C + 40, 400], fill=c), GO[:3] + (200,), 26)
    d.polygon([(C - 30, 20), (C + 30, 20), (C + 70, 400), (C - 70, 400)], fill=WH)
    d.polygon([(C - 12, 20), (C + 12, 20), (C + 26, 400), (C - 26, 400)], fill=CR)
    for r, a in ((190, 255), (130, 200)): d.ellipse([C - r, 400 - r * .3, C + r, 400 + r * .3], outline=GO[:3] + (a,), width=14)
def flare(img):
    sun(img, C, C, 90, 8); d = ImageDraw.Draw(img); rays(d, C, C, 90, 240, 8, 10, WH, .39)
def rally(img):
    d = ImageDraw.Draw(img); d.rectangle([C - 8, 70, C + 8, 460], fill=DK)
    d.polygon([(C + 8, 90), (C + 210, 130), (C + 160, 200), (C + 210, 270), (C + 8, 300)], fill=OR)
    d.polygon([(C + 8, 90), (C + 210, 130), (C + 160, 200), (C + 8, 200)], fill=GO)
    disc(d, C + 90, 195, 38, WH); rays(d, C + 90, 195, 38, 62, 8, 7, WH)
    disc(d, C, 66, 22, GO)
def verdict(img):
    d = ImageDraw.Draw(img); ring(d, C, 300, 150, 18, OR); ring(d, C, 300, 90, 14, GO); disc(d, C, 300, 28, WH)
    for a in (0, 90, 180, 270):
        r = math.radians(a); line(d, (C + math.cos(r) * 150, 300 + math.sin(r) * 150), (C + math.cos(r) * 210, 300 + math.sin(r) * 210), 16, OR)
    blade_v(img, C, 140, 260, 22)
def dive(img):
    d = ImageDraw.Draw(img)
    for i in range(4): line(d, (C - 60 + i * 40, 20), (C - 20 + i * 40, 200), 12, GL[:3] + (150,))
    glow(img, lambda dd, c: disc(dd, C, 250, 70, c), GO, 24)
    d = ImageDraw.Draw(img)
    pts = []
    for i in range(10):
        a = -math.pi / 2 + i * math.pi / 5; r = 100 if i % 2 == 0 else 45; pts.append((C + math.cos(a) * r, 250 + math.sin(a) * r))
    poly(d, pts, WH, GO)
    for r, a in ((200, 230), (140, 160)): d.ellipse([C - r, 430 - r * .22, C + r, 430 + r * .22], outline=GO[:3] + (a,), width=14)
def domain(img):
    d = ImageDraw.Draw(img)
    d.pieslice([30, 160, 482, 700], 180, 360, fill=OR); d.pieslice([90, 220, 422, 640], 180, 360, fill=GO); d.pieslice([150, 280, 362, 560], 180, 360, fill=CR)
    rays(d, C, 330, 190, 330, 9, 12, GL, math.pi)
    d.rectangle([0, 330, S, 360], fill=(0, 0, 0, 0))
    d.rectangle([40, 330, S - 40, 350], fill=WH)
def judgement(img):
    glow(img, lambda d, c: d.rectangle([C - 60, 0, C + 60, 300], fill=c), GO[:3] + (210,), 30)
    d = ImageDraw.Draw(img)
    d.polygon([(C - 90, 0), (C + 90, 0), (C + 40, 300), (C - 40, 300)], fill=WH); d.polygon([(C - 36, 0), (C + 36, 0), (C + 16, 300), (C - 16, 300)], fill=GO)
    blade_v(img, C, 400, 220, 18); sun(img, C, 120, 52, 12)

ICONS = {
    'dawn_oath_of_first_light': unique, 'dawn_daybreak_cleave': daybreak_cleave, 'dawn_aegis_of_morning': aegis, 'dawn_wingbeat_charge': wingbeat,
    'dawn_sunlance_volley': volley, 'dawn_radiant_smite': smite, 'dawn_solar_flare': flare, 'dawn_rally_of_dawn': rally,
    'dawn_lightbringers_verdict': verdict, 'dawn_morning_star_dive': dive, 'dawn_eternal_daybreak': domain, 'dawn_dawnlight_judgement': judgement,
}
if __name__ == '__main__':
    out = sys.argv[1]; os.makedirs(out, exist_ok=True)
    for k, fn in ICONS.items():
        im = canvas(); fn(im); finish_tile(im, os.path.join(out, k + '.png'), hexc('B8641E'), hexc('2A1608'), hexc('F0BE46'), hexc('FC7A2E'))
    print(len(ICONS), 'masters')
