"""Switching Magic figures (own designs, cube-built): the two-sided switch card and floor tile, the half-and-half swap crate, player ghosts, a grass block and a sky block, the anger card.
Run: bv/bin/python -W ignore models.py out"""
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
import numpy as np
L.K = 1.5

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['sun'] = ramp('5A3400 9A6204 D89A0A FFC820 FFE462 FFF8C0')
R['azure'] = ramp('040C3A 0A1E78 123CBE 2A66F0 5A9CFF B4DCFF')
R['anger'] = ramp('30040A 600A12 A0141A DC2A24 FF6448 FFB09A')
R['turf'] = ramp('0E3A0C 1E6014 34881E 52AE2C 82D446 B8F47A')
R['soil'] = ramp('24140A 40260F 603A18 7E5024 9C6C36 BC8E54')
R['sky'] = ramp('1A4AA8 2E74D8 56A4F4 90CCFF CCEAFF FFFFFF')
R['dark'] = ramp('060410 0E0A1E 181230 241C44 34285C 4A3A7A')

# ---- own pixel patterns, painted over the plain ones
FACE = ["................",
        "................",
        ".##..........##.",
        ".####......####.",
        "...####..####...",
        ".....##..##.....",
        "...@@......@@...",
        "...@@......@@...",
        "................",
        "................",
        "....########....",
        "...##########...",
        "...##.#..#.##...",
        "...#........#...",
        "................",
        "................"]
plain = L.paint
# an engraved slab: deep stone of its colour, a chiselled gold frame with corner gems, a ring of runes and two chasing arcs of light
def slab_art(mat, w, h, light, g):
    deep, mid, glow, core = {'sun': ((86, 40, 4), (150, 84, 8), (255, 196, 40), (255, 250, 210)), 'azure': ((8, 10, 54), (20, 36, 124), (60, 150, 255), (214, 244, 255))}[mat]
    y, x = np.mgrid[0:h, 0:w]; edge = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y))
    cx, cy = (w - 1) / 2, (h - 1) / 2; s = min(w, h) / 2; u, v = (x - cx) / s, (y - cy) / s; r = np.hypot(u, v); a = np.arctan2(v, u)
    noise = g.random((h, w)); out = np.zeros((h, w, 3)) + deep
    out[noise > .72] = mid; out = out * (1 + .5 * np.clip(1 - r, 0, 1)[..., None])
    gold, goldlit, golddark = (222, 160, 30), (255, 236, 140), (110, 66, 6)
    if min(w, h) < 8:
        out[:] = gold; out[edge < 1] = golddark; out[(x + y) % 5 == 0] = goldlit; return np.clip(out, 0, 255)
    t = max(2, min(w, h) // 10)
    frame = edge < t
    out[frame] = gold; out[frame & ((x < w / 2) & (y < h / 2) | (edge == 0) & (x < w / 2))] = goldlit; out[edge == 0] = golddark; out[frame & (x > w / 2) & (y > h / 2) & (edge > 0)] = (170, 112, 14)
    out[frame & (edge == t - 1) & ((x + y) % 4 < 1)] = golddark                        # chisel marks
    out[edge == t] = (16, 6, 24); out[edge == t + 1] = glow
    for px, py in ((t, t), (w - 1 - t, t), (t, h - 1 - t), (w - 1 - t, h - 1 - t)):   # gems in the corners
        d = np.abs(x - px) + np.abs(y - py); out[d <= t] = golddark; out[d <= t - 1] = glow; out[d == 0] = core
    px1 = 1.0 / s
    ring = (np.abs(r - .74) < px1 * .9); out[ring] = goldlit
    sector = ((a + np.pi) * 12 / (2 * np.pi)).astype(int) % 12; f = ((a + np.pi) * 12 / (2 * np.pi)) % 1
    bits = g.integers(0, 2, (12, 3, 3)); band = (r > .52) & (r < .70) & (f > .18) & (f < .86)
    fi = np.clip(((f - .18) / .68 * 3).astype(int), 0, 2); ri = np.clip(((r - .52) / .18 * 3).astype(int), 0, 2)
    out[band & (bits[sector, ri, fi] > 0)] = glow                                       # the runes
    for half in (0, np.pi):                                                             # two arcs of light chasing round
        b = (a - half - .2) % (2 * np.pi); arc = (b < 2.2) & (np.abs(r - .32) < .055 + .045 * np.clip(b / 2.2, 0, 1))
        hx, hy = .32 * np.cos(half + .2 + 2.2), .32 * np.sin(half + .2 + 2.2); tx, ty = -np.sin(half + .2 + 2.2), np.cos(half + .2 + 2.2)
        along = (u - hx) * tx + (v - hy) * ty; across = -(u - hx) * ty + (v - hy) * tx
        head = (along > -.04) & (along < .24) & (np.abs(across) < (.24 - along) * .75)
        shape = arc | head
        near = np.zeros_like(shape)
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)): near |= np.roll(np.roll(shape, dx, 1), dy, 0)
        out[near & ~shape] = glow; out[shape] = core
    out[np.abs(u) + np.abs(v) < .14] = core
    k = np.where(light > .5, 1 + (light - .5) * .3, 1 - (.5 - light) * .5)
    return np.clip(out * k[..., None], 0, 255)
def paint(f, light):
    art, side = f['art'], f['side']
    if art not in ('swap', 'angry', 'ghost'): return plain(f, light)
    h, w = light.shape; ramp = R[f['mat']]; y, x = np.mgrid[0:h, 0:w]; edge = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y))
    g = seed(f['id'])
    if art == 'swap': return slab_art(f['mat'], w, h, light, g)
    v = .55 + (g.random((h, w)) - .5) * .08 + .10 * (1 - y / max(1, h - 1))
    if art == 'ghost': v = .50 + .42 * (edge < 1.5) + .12 * (y % 4 == 0) + (g.random((h, w)) - .5) * .06
    else: v = np.where(edge < max(1, min(w, h) // 9), .90 - .5 * ((x > w / 2) | (y > h / 2)), np.where(edge < max(2, min(w, h) // 5), .24, v))
    k = np.clip(v + (light - .5) * .7, 0, .999) * len(ramp); out = ramp[k.astype(int)].copy()
    if art == 'angry' and min(w, h) >= 10 and side in ('front', 'back'):
        s = min(w, h) * 1.0; ox, oy = (w - s) / 2, (h - s) / 2
        def at(dx, dy):
            i = ((y - oy - dy) * 16 / s).astype(int); j = ((x - ox - dx) * 16 / s).astype(int); ok = (i >= 0) & (i < 16) & (j >= 0) & (j < 16)
            a = np.array([list(r) for r in FACE]); res = np.full((h, w), '.'); res[ok] = a[i[ok], j[ok]]; return res
        shade = at(1, 1); top = at(0, 0)
        out[(shade != '.') & (edge > 0)] = (20, 8, 30)
        out[top == '#'] = (26, 4, 6); out[top == '@'] = (255, 228, 70)
    return np.clip(out, 0, 255)
L.paint = paint

def cube(b, x, y, z, w, h, d, mat, art='chip', rot=(0, 0, 0), at=None): box(b, x, y - h / 2, z, w, h, d, mat, rot=rot, at=at, art=art)      # y = middle

# the card: gold face to +z, blue back; 16 wide, 22 high
model('switching_card'); b = bone('card', -1, 0, 0, 0)
cube(b, 0, 0, .8, 16, 22, 1.6, 'sun', art='swap'); cube(b, 0, 0, -.8, 16, 22, 1.6, 'azure', art='swap')
# the floor tile: gold on top, blue below; 16 by 16
model('switching_tile'); b = bone('tile', -1, 0, 0, 0)
cube(b, 0, 1.1, 0, 16, 2.2, 16, 'sun', art='swap'); cube(b, 0, -1.1, 0, 16, 2.2, 16, 'azure', art='swap')
# the swap crate: left half gold, right half blue; 16 each way
model('switching_cube'); b = bone('crate', -1, 0, 0, 0)
cube(b, -4, 0, 0, 8, 16, 16, 'sun', art='swap'); cube(b, 4, 0, 0, 8, 16, 16, 'azure', art='swap')
# player ghosts, 32 high, middle at 0
for name, m in (('switching_ghost_gold', 'sun'), ('switching_ghost_blue', 'azure')):
    model(name); b = bone('g', -1, 0, 0, 0)
    cube(b, 0, 12, 0, 8, 8, 8, m, art='ghost'); cube(b, 0, 2, 0, 8, 12, 4, m, art='ghost')
    for a in (-1, 1): cube(b, a * 6.1, 2, 0, 4, 12, 4, m, art='ghost'); cube(b, a * 2.05, -10, 0, 4, 12, 4, m, art='ghost')
# two solid cubes, one gold and one blue: the two things that trade
model('switching_duo')
b = bone('gold', -1, 0, 0, 0); cube(b, 0, 0, 0, 16, 16, 16, 'sun', art='swap')
b = bone('blue', -1, 0, 0, 0); cube(b, 0, 0, 0, 16, 16, 16, 'azure', art='swap')
# a grass block and a block of sky; a joint each
model('switching_block')
b = bone('grass', -1, 0, 0, 0)
cube(b, 0, -1.5, 0, 16, 13, 16, 'soil', art='dirt'); cube(b, 0, 6.5, 0, 16.6, 3, 16.6, 'turf', art='chip')
for i, (x, z, hh) in enumerate(((-6, 8.2, 3), (-1, 8.2, 2), (4, 8.2, 4), (8.2, -3, 3), (-8.2, 2, 2), (3, -8.2, 3))): cube(b, x, 5 - hh / 2, z, 2.6, hh, .5, 'turf', art=None) if abs(z) > 8 else cube(b, x, 5 - hh / 2, z, .5, hh, 2.6, 'turf', art=None)
b = bone('sky', -1, 0, 0, 0)
cube(b, 0, 0, 0, 16, 16, 16, 'sky', art='plate'); cube(b, -3, 9, 2, 8, 3, 7, 'cloud', art=None); cube(b, 4, 9.4, -3, 6, 4, 6, 'cloud', art=None)
# the anger card: a red angry face to +z, the switch arrows on the back
model('switching_anger'); b = bone('card', -1, 0, 0, 0)
cube(b, 0, 0, .8, 18, 18, 1.6, 'anger', art='angry'); cube(b, 0, 0, -.8, 18, 18, 1.6, 'sun', art='swap')

finish(sys.argv[1], 'magic_kit_draft', 512)
import numpy as np
sys.path.insert(0, __import__('os').path.dirname(__import__('os').path.abspath(__file__))); from sheet import Sheet, metal
def silk(u, e, R):
    q = e + .10 * np.sin(u * 5 + 1) + .04 * np.sin(u * 11); o = np.zeros(e.shape + (3,)); o[:] = R[2]
    for lo, k in ((-.6, 3), (.05, 4), (.62, 5)): o[q > lo] = R[k]
    o[np.abs(q + .2) < .07] = R[1]; o[np.abs(q - .42) < .05] = R[5]; o[np.abs(u) > .88] = R[1]; return o
s = Sheet(sys.argv[1] + '/magic_kit_draft.png')
s.env(0, silk, '2A1800 8A5600 D89A0A FFC820 FFE462 FFF8C0'); s.env(1, metal, '2A1800 5A3400 9A6204 D89A0A FFE462 FFFFFF'); s.env(2, silk, '040C3A 0A1E78 123CBE 2A66F0 5A9CFF D4ECFF'); s.env(3, metal, '020824 040C3A 0A1E78 123CBE 5A9CFF FFFFFF')
own = np.full((32, 32, 4), 255.); own[..., :3] = (255, 255, 255); own[2:30, 2:30, :3] = (170, 170, 170); own[4:28, 4:28, :3] = (232, 232, 232); own[9:23, 9:23, :3] = (196, 196, 196); own[11:21, 11:21, :3] = (255, 255, 255)
s.tiles(own); s.smear('0A1E78 2A66F0 FFC820 FFE462 FFFFFF'); s.save()
