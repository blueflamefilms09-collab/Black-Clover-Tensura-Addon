"""The art of the rule card and the drop question (client/neworder/OrderCard): one 256 x 256 sheet, stars and stripes. Everything is drawn here pixel by pixel."""
from pathlib import Path
import math
import numpy as np
from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parents[2] / 'src/main/resources/assets/anime_multiverse/textures/gui/neworder/card.png'
S = Image.new('RGBA', (256, 256)); D = ImageDraw.Draw(S)
GOLD = ['#3B2508', '#8A6420', '#C8922E', '#FFC74A', '#FFE9AE']
rng = np.random.default_rng(3)
STAR5 = ['..#..', '..#..', '#####', '.###.', '#...#']
STAR9 = ['....#....', '....#....', '...###...', '#########', '.#######.', '..#####..', '..##.##..', '.##...##.', '.#.....#.']


def star(d, x, y, rows, col, shade=None):
    for j, r in enumerate(rows):
        for i, c in enumerate(r):
            if c == '#':
                if shade: d.point((x + i + 1, y + j + 1), shade)
    for j, r in enumerate(rows):
        for i, c in enumerate(r):
            if c == '#': d.point((x + i, y + j), col)


def mix(a, b, t):
    a, b = [tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) for c in (a, b)]
    return tuple(round(p + (q - p) * t) for p, q in zip(a, b)) + (255,)


def frame(x, y, n):      # 9-slice, corner 16: a carved gold frame round navy cloth
    for i in range(n):
        for j in range(n): S.putpixel((x + i, y + j), mix('#18225A', '#0A0F2E', ((i * 7 + j * 3) % 5) / 14 + .25))
    for k, c in enumerate([GOLD[0], GOLD[3], GOLD[2], GOLD[1], GOLD[0]]): D.rectangle((x + k, y + k, x + n - 1 - k, y + n - 1 - k), outline=c)
    D.line((x + 1, y + 1, x + n - 2, y + 1), fill=GOLD[4]); D.line((x + 1, y + 1, x + 1, y + n - 2), fill=GOLD[4]); D.line((x + 3, y + n - 2, x + n - 2, y + n - 2), fill=GOLD[1]); D.line((x + n - 2, y + 3, x + n - 2, y + n - 2), fill=GOLD[1])
    D.rectangle((x + 6, y + 6, x + n - 7, y + n - 7), outline='#33428F')
    for cx in (x, x + n - 13):
        for cy in (y, y + n - 13):       # a stud with a star in every corner
            D.ellipse((cx, cy, cx + 12, cy + 12), fill=GOLD[1], outline=GOLD[0]); D.ellipse((cx + 1, cy + 1, cx + 11, cy + 11), outline=GOLD[3]); D.ellipse((cx + 2, cy + 2, cx + 10, cy + 10), fill='#B3202E')
            star(D, cx + 4, cy + 4, STAR5, '#FFFFFF', '#5E0D16')


frame(0, 0, 48)
# (48,0) 64 x 32: the starry cloth of the head, repeats sideways
for i in range(64):
    for j in range(32):
        fold = .5 + .5 * math.sin(i / 64 * math.tau * 2 + j * .10)
        S.putpixel((48 + i, j), mix('#101A4E', '#2C3FA0', fold * (1 - j / 48)))
T = Image.new('RGBA', (128, 32)); TD = ImageDraw.Draw(T)
for k in range(9):
    star(TD, k % 5 * 16 + (4 if k < 5 else 12), 4 if k < 5 else 19, STAR9, '#EEF2FF', '#0A1034')
    if k == 8: star(TD, 60, 19, STAR9, '#EEF2FF', '#0A1034')
C = T.crop((0, 0, 64, 32)); C.alpha_composite(T.crop((64, 19, 72, 32)), (0, 19)); S.alpha_composite(C, (48, 0))
# (112,0) 32 x 7: the striped hem, repeats sideways
for i in range(32):
    for j in range(7):
        red = ((i + j) // 8) % 2 == 0; lit = .15 + .18 * math.sin(i / 32 * math.tau * 2) - (.35 if j in (0, 6) else 0)
        base = '#C22436' if red else '#F2EEE6'
        S.putpixel((112 + i, j), mix(base, '#FFFFFF', lit) if lit > 0 else mix(base, '#200A18', -lit))


def plate(x, y, n, edge, light, fill, low):          # 9-slice, corner 5
    D.rectangle((x + 1, y, x + n - 2, y + n - 1), fill=edge); D.rectangle((x, y + 1, x + n - 1, y + n - 2), fill=edge)
    for j in range(n - 2): D.line((x + 1, y + 1 + j, x + n - 2, y + 1 + j), fill=mix(fill, low, j / (n - 3)))
    D.line((x + 1, y + 1, x + n - 2, y + 1), fill=light); D.line((x + 1, y + 1, x + 1, y + n - 2), fill=light)


plate(112, 8, 16, '#060920', '#3A4A9C', '#1D2966', '#141C4A')          # a row
plate(128, 8, 16, '#FFC74A', '#FFE9AE', '#6A4A18', '#3A2A14')          # the chosen row
plate(144, 8, 16, '#060920', '#24306E', '#0C1238', '#0A0F2E')          # a value
plate(160, 8, 16, '#23262F', '#FFFFFF', '#E9ECF4', '#B7BDCC')          # a key cap
D.rectangle((161, 21, 174, 22), fill='#7E8598')
plate(176, 8, 16, '#4A0912', '#FF8E86', '#D92C3C', '#8E1322')          # the drop button
plate(192, 8, 16, '#2A2D3A', '#7C8296', '#4B5063', '#343848')          # the drop button at rest


def icon(n, draw):       # 16 x 16, drawn on a clear field, then a dark outline
    im = Image.new('RGBA', (18, 18)); draw(ImageDraw.Draw(im), im); a = np.asarray(im)[..., 3] > 0; o = np.zeros_like(a)
    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)): o |= np.roll(a, (dy, dx), (0, 1))
    e = np.asarray(im).copy(); e[o & ~a] = (6, 9, 30, 255); S.paste(Image.fromarray(e).crop((1, 1, 17, 17)), (n % 16 * 16, 64 + n // 16 * 16))


def arm(d, _): d.polygon([(3, 13), (3, 6), (6, 3), (9, 3), (9, 7), (7, 8), (9, 9), (13, 7), (15, 10), (13, 14), (6, 15)], fill='#E8A56A'); d.line((4, 6, 7, 4), fill='#FFD2A0'); d.arc((8, 8, 15, 15), 190, 330, fill='#FFD2A0'); d.rectangle((3, 12, 5, 14), fill='#C22436')
def shield(d, _): d.polygon([(3, 3), (14, 3), (14, 9), (9, 15), (8, 15), (3, 9)], fill='#8C95A8'); d.polygon([(4, 4), (8, 4), (8, 13), (4, 9)], fill='#DDE4F0'); d.line((6, 6, 6, 9), fill='#FFFFFF'); d.line((11, 5, 11, 10), fill='#6A7388')
def wing(d, _): [d.line((5, 12, x, y), fill=c, width=2) for x, y, c in ((15, 11, '#8FCBF5'), (15, 7, '#CFEBFF'), (12, 3, '#FFFFFF'))]; d.rectangle((3, 11, 6, 14), fill='#FFC74A'); d.point((4, 12), '#FFF6CC')
def plus(d, _): d.rectangle((7, 3, 10, 14), fill='#46C65A'); d.rectangle((3, 7, 14, 10), fill='#46C65A'); d.line((7, 3, 7, 6), fill='#B8FFB0'); d.line((3, 7, 7, 7), fill='#B8FFB0'); d.line((10, 11, 10, 14), fill='#1F8A3A')
def lungs(d, _): d.line((9, 2, 9, 7), fill='#CFE6FF', width=2); d.ellipse((2, 5, 8, 15), fill='#6FA8F0'); d.ellipse((10, 5, 16, 15), fill='#6FA8F0'); d.arc((3, 6, 8, 14), 150, 280, fill='#CFE6FF'); d.line((3, 15, 15, 3), fill='#E23A48', width=2)
def skull(d, _): d.ellipse((3, 2, 14, 12), fill='#7EDB5A'); d.rectangle((6, 11, 11, 15), fill='#7EDB5A'); d.rectangle((5, 6, 7, 8), fill='#0E2A12'); d.rectangle((10, 6, 12, 8), fill='#0E2A12'); d.point((8, 10), '#0E2A12'); d.point((9, 10), '#0E2A12'); d.line((8, 13, 8, 15), fill='#0E2A12'); d.line((5, 3, 8, 3), fill='#D8FFC0')
def heart(d, col='#E23A48', light='#FFA0A0'): d.polygon([(2, 6), (4, 3), (7, 3), (8, 5), (9, 5), (10, 3), (13, 3), (15, 6), (15, 8), (9, 15), (8, 15), (2, 8)], fill=col); d.line((4, 5, 6, 4), fill=light)
def noheal(d, _): heart(d, '#7A7F92', '#C4C8D6'); d.line((9, 5, 7, 8), fill='#1A1D2C'); d.line((7, 8, 10, 10), fill='#1A1D2C'); d.line((10, 10, 8, 14), fill='#1A1D2C')
def steal(d, _): heart(d, '#E8A81E', '#FFF0B0'); d.polygon([(8, 6), (12, 10), (9, 10), (9, 13), (7, 13), (7, 10), (4, 10)], fill='#FFFFFF')
def flame(d, _): d.polygon([(8, 1), (13, 7), (14, 11), (11, 15), (6, 15), (3, 11), (4, 7), (6, 8)], fill='#F0641E'); d.polygon([(8, 6), (11, 11), (10, 15), (7, 15), (6, 11)], fill='#FFD24A'); d.line((8, 11, 8, 14), fill='#FFF6CC')
def flake(d, _):
    for a in range(3): c, s = math.cos(a * math.pi / 3) * 6.5, math.sin(a * math.pi / 3) * 6.5; d.line((8.5 - c, 8.5 - s, 8.5 + c, 8.5 + s), fill='#BFE8FF', width=1 if a else 2)
    d.rectangle((7, 7, 10, 10), fill='#FFFFFF'); [d.point(p, '#FFFFFF') for p in ((3, 5), (14, 5), (3, 12), (14, 12), (8, 3), (8, 14))]
def drop(d, _): d.polygon([(8, 2), (13, 9), (13, 12), (10, 15), (7, 15), (4, 12), (4, 9)], fill='#3C8BE8'); d.arc((5, 7, 12, 14), 100, 200, fill='#BFE3FF'); d.point((7, 7), '#FFFFFF')
def bar(d): d.line((3, 3, 14, 14), fill='#E23A48', width=2)
def gate(d, _): d.ellipse((6, 2, 15, 15), fill='#4A1E9A', outline='#C08CFF'); d.ellipse((9, 5, 12, 12), fill='#1A0B40'); d.rectangle((2, 5, 4, 7), fill='#FFFFFF'); d.rectangle((2, 8, 4, 12), fill='#FFFFFF'); d.line((5, 9, 7, 9), fill='#FFFFFF'); bar(d)
def magi(d, _): d.ellipse((4, 4, 13, 13), fill='#4FA8F5', outline='#BFE8FF'); d.rectangle((7, 7, 10, 10), fill='#FFFFFF'); [d.point(p, '#C9A0FF') for p in ((2, 8), (15, 9), (9, 2), (8, 15))]
def nocast(d, im): magi(d, im); bar(d)
def blade(d, _): d.line((7, 10, 14, 3), fill='#DDE6F5', width=2); d.line((4, 8, 9, 13), fill='#FFC74A', width=2); d.line((3, 14, 5, 12), fill='#9A5A32', width=2); bar(d)
def clock(d, _): d.ellipse((2, 2, 15, 15), fill='#F2EEE6', outline='#FFC74A'); d.line((8, 5, 8, 9), fill='#23262F', width=1); d.line((8, 9, 11, 10), fill='#C22436')
def moon(d, _): d.ellipse((3, 2, 14, 14), fill='#CDB0FF'); d.ellipse((7, 0, 17, 10), fill=(0, 0, 0, 0)); d.point((12, 5), '#FFFFFF'); d.point((14, 3), '#FFFFFF')
def forever(d, _): d.ellipse((2, 5, 8, 12), outline='#FFC74A', width=2); d.ellipse((9, 5, 15, 12), outline='#FFC74A', width=2)
def big(d, _): star(d, 4, 4, STAR9, '#FFD873')


# rows of the sheet in the order of OrderCard: Body, Vacuum, Hazard, World, then the values
for n, f in enumerate([arm, shield, wing, plus, lungs, skull, noheal, steal, flame, flake, drop, gate, nocast, blade, magi, clock, moon, forever, big]): icon(n, f)
OUT.parent.mkdir(parents=True, exist_ok=True); S.save(OUT)
