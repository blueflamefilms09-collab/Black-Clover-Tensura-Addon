"""Blocky figures of the Time drawings, built and baked in Blender through spell_lib. Run: python -W ignore models.py out"""
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
from spell_lib import *
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['dial'] = ramp('7C8CC0 A8BAE6 CBD9F8 E4EDFF F6F9FF FFFFFF')
R['ink'] = ramp('0A0E34 151C58 212C7C 33429C 4A5CBC')
R['grit'] = ramp('3A3230 564C48 746A64 908680 A8A09C C0B8B4')
R['cobble'] = ramp('3C3C42 58585E 747478 909092 ACACAE C6C6C8')
R['wood'] = ramp('2E1C0C 4A2E14 6C4620 8E6230 AE8248')
R['flint'] = ramp('1C1C22 34343C 50505A 6E6E78 92929C')
R['heart'] = ramp('5A0410 8E0A18 C41424 EC2A34 FF5A58 FFA8A0')

def octa(b, z, d, r, mat, art='plate', rows=(0.45, 0.75, 0.92, 1.0, 1.0, 0.92, 0.75, 0.45)):
    """a round plate facing +z out of level rows"""
    h = 2.0 * r / len(rows)
    for i, k in enumerate(rows): box(b, 0, -r + i * h, z, 2 * r * k, h, d, mat, art=art)

# ---------------------------------------------------------------- the stopwatch: gold case, pale face, a crown button and a running hand
model('time_watch'); w = bone('case', -1, 0, 0, 0); btn = bone('button', w, 0, 17, 0); hd = bone('hand', w, 0, 0, 4)
octa(w, 0, 6, 16, 'gold')
octa(w, 3.4, 1, 13, 'dial', art=None)
for k in range(12):
    a = k * math.pi / 6; big = k % 3 == 0
    box(w, math.sin(a) * 10.6, math.cos(a) * 10.6 - (2 if big else 1.2) / 2, 4.2, 2 if big else 1.2, 2 if big else 1.2, .8, 'ink')
box(w, 0, 15.6, 0, 6, 3, 4.6, 'gold', art='plate')
box(btn, 0, 18.6, 0, 3, 2, 3, 'gold'); box(btn, 0, 20.4, 0, 6, 3.4, 5, 'gold', art='plate')
for s in (1, -1):
    box(w, s * 6.4, 17, 0, 2, 7, 2, 'gold'); box(w, s * 12.6, 12.4, 0, 3.4, 5, 4, 'gold', art='plate', rot=(0, 0, -s * 45))
box(w, 0, 23.6, 0, 14.8, 2, 2, 'gold')
box(hd, 0, -3, 4.9, 1.6, 13, .8, 'ink'); box(hd, 0, 9.6, 4.9, 3.2, 2, .8, 'ink'); box(hd, 0, 11.4, 4.9, 1.2, 1.6, .8, 'ink')
box(w, 3, -1, 4.5, 7, 1.8, .6, 'ink', rot=(0, 0, 30), at=(0, 0, 4.5))
box(w, 0, -1.6, 5.4, 3.2, 3.2, 1.2, 'gold', art='plate')

# ---------------------------------------------------------------- the hourglass frame (the glass and the sand are drawn as light)
model('time_glass'); g = bone('frame', -1, 0, 0, 0)
def plate(y, r, h, mat):
    for i, k in enumerate((0.45, 0.78, 0.96, 1.0, 1.0, 0.96, 0.78, 0.45)): box(g, 0, y, -r + (i + .5) * r / 4, 2 * r * k, h, r / 4, mat, art='plate')
for s in (1, -1):
    plate(17 if s > 0 else -20, 13, 3, 'gold'); plate(20 if s > 0 else -22, 9, 2, 'gold')
for a in range(4):
    q = a * math.pi / 2 + math.pi / 4; x, z = math.cos(q) * 11, math.sin(q) * 11
    box(g, x, -17, z, 2.4, 34, 2.4, 'gold', art='bands')
    for y in (-17, -1.5, 14): box(g, x, y, z, 3.8, 3, 3.8, 'gold', art='plate')
box(g, 0, 22, 0, 5, 3, 5, 'gold', art='plate'); box(g, 0, -25, 0, 5, 3, 5, 'gold', art='plate')

# ---------------------------------------------------------------- a Minecraft arrow, flying +z
model('time_arrow'); a = bone('arrow', -1, 0, 0, 0)
box(a, 0, -.6, 0, 1.2, 1.2, 20, 'wood')
box(a, 0, -1.5, 10.5, 3, 3, 1.4, 'flint', art='chip'); box(a, 0, -1, 11.9, 2, 2, 1.4, 'flint'); box(a, 0, -.6, 13.3, 1.2, 1.2, 1.4, 'flint')
for z, h in ((-10, 3.2), (-8.2, 2.6), (-6.4, 1.6)):
    box(a, 0, -h, z, .5, 2 * h, 1.8, 'cloth'); box(a, 0, -.25, z, 2 * h, .5, 1.8, 'cloth')

# ---------------------------------------------------------------- blocks: gravel, cobble
for name, mat, art in (('time_gravel', 'grit', 'dirt'), ('time_cobble', 'cobble', 'chip')):
    model(name); b = bone('block', -1, 0, 0, 0); box(b, 0, -8, 0, 16, 16, 16, mat, art=art)

# ---------------------------------------------------------------- a heart in big pixels
model('time_heart'); h = bone('heart', -1, 0, 0, 0)
for row, line in enumerate(('.##...##.', '#ww#.####', '#wrrrrrr#', '#rrrrrrr#', '.#rrrrr#.', '..#rrr#..', '...#r#...', '....#....')):
    col = 0
    while col < len(line):
        c = line[col]; n = 1
        while col + n < len(line) and line[col + n] == c: n += 1
        if c != '.': box(h, (col - 4) * 2 + (n - 1), (3 - row) * 2, 0, 2 * n, 2, 3 if c == '#' else 4, {'#': 'gold', 'r': 'heart', 'w': 'dial'}[c])
        col += n

# ---------------------------------------------------------------- the five slow hours: gold numerals on stone plinths
def numeral(name, parts):
    model(name); n = bone('num', -1, 0, 0, 0)
    total = sum({'I': 6, 'V': 16}[c] for c in parts) + 2 * (len(parts) - 1)
    box(n, 0, 0, 0, total + 8, 4, 10, 'cobble', art='chip'); box(n, 0, 4, 0, total + 4, 2, 8, 'cobble', art='plate')
    x = -total / 2
    for c in parts:
        if c == 'I':
            box(n, x + 3, 8, 0, 3.6, 20, 4, 'gold', art='plate')
            for y in (6, 28): box(n, x + 3, y, 0, 6, 2.4, 4.6, 'gold', art='plate')
            x += 8
        else:
            for s in (1, -1):
                for k in range(5): box(n, x + 8 + s * (1.4 + k * 1.25), 6 + k * 4.4, 0, 3.6, 4.6, 4, 'gold', art='plate')
                box(n, x + 8 + s * 6.4, 28, 0, 6, 2.4, 4.6, 'gold', art='plate')
            box(n, x + 8, 6, 0, 3.6, 3, 4, 'gold', art='plate')
            x += 18
for i, p in enumerate(('I', 'II', 'III', 'IV', 'V')): numeral('time_hour%d' % (i + 1), p)

finish(sys.argv[1], 'magic_kit_draft', 512)
