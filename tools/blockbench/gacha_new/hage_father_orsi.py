"""Father Orsi (Orsi Orfai), priest of the Hage church. Look is [ORIGINAL] (wiki appearance not fetchable, see docs/owner/art/npc_designs/hage/father_orsi/research.md).
Player cubes + extra cubes on one 128x128 sheet. Written as .bbmodel by this script (rule-15 fallback), not hand-modelled in the app.
Run: python3 tools/blockbench/gacha_new/hage_father_orsi.py"""
import json, os, sys
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); BB = os.path.join(HERE, '..')
sys.path.insert(0, BB)
import gacha_characters as G
mixc = G.mixc
SKIN, SKIND = (232, 196, 170), (206, 168, 144)
HAIR, HAIRD, HAIRL = (122, 108, 98), (86, 74, 66), (154, 140, 128)
BLACK, BLACKL, WHITE, GREEN, GOLD, WOOD, BOOK = (46, 44, 60), (70, 68, 88), (238, 236, 228), (44, 112, 72), (228, 186, 80), (112, 76, 44), (110, 40, 36)
BOX = {'head': (0, 0, 8, 8, 8), 'body': (16, 16, 8, 12, 4), 'rarm': (40, 16, 4, 12, 4), 'larm': (32, 48, 4, 12, 4), 'rleg': (0, 16, 4, 12, 4), 'lleg': (16, 48, 4, 12, 4)}
def rect(n, f):
    u, v, w, h, d = BOX[n]
    return {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h), 'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}[f]
def P(im, n, f, x, y, w, h, c):
    rx, ry, rw, rh = rect(n, f)
    for j in range(h):
        for i in range(w):
            if 0 <= x + i < rw and 0 <= y + j < rh: im.putpixel((rx + x + i, ry + y + j), tuple(c[:3]) + (255,))
def skin():
    im = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    for f in ('top', 'bottom', 'right', 'left', 'front', 'back'): P(im, 'head', f, 0, 0, 8, 8, SKIN)
    P(im, 'head', 'top', 0, 0, 8, 8, HAIR)
    for x in (1, 3, 5, 6): P(im, 'head', 'top', x, 0, 1, 8, HAIRL)
    P(im, 'head', 'back', 0, 0, 8, 7, HAIR)                                                      # back of head: mottled grey-brown, no hard nape band
    for x in range(8):
        for y in range(7):
            if (x * 3 + y * 5) % 7 == 0: P(im, 'head', 'back', x, y, 1, 1, HAIRL)
            elif (x + y * 2) % 9 == 0: P(im, 'head', 'back', x, y, 1, 1, HAIRD)
    P(im, 'head', 'back', 0, 6, 8, 1, mixc(HAIR, SKIN, 0.35)); P(im, 'head', 'back', 1, 6, 1, 1, HAIR); P(im, 'head', 'back', 4, 6, 2, 1, HAIR)   # feathered nape
    for f in ('right', 'left'):
        P(im, 'head', f, 0, 0, 8, 2, HAIR); P(im, 'head', f, 0, 2, 3, 4, HAIR); P(im, 'head', f, 4, 1, 1, 1, HAIRL); P(im, 'head', f, 1, 5, 1, 1, HAIRD)  # sideburns
    P(im, 'head', 'front', 0, 0, 8, 2, HAIR); P(im, 'head', 'front', 0, 2, 1, 3, HAIR); P(im, 'head', 'front', 7, 2, 1, 3, HAIR)   # fringe + sideburns
    for x in (1, 3, 4, 6): P(im, 'head', 'front', x, 2, 1, 1, HAIR)                               # ragged fringe
    for x in (2, 5): P(im, 'head', 'front', x, 1, 1, 1, HAIRL)
    BR = mixc(HAIR, SKIN, 0.35)                                                                    # soft brows, lighter than the hair
    P(im, 'head', 'front', 1, 3, 2, 1, BR); P(im, 'head', 'front', 5, 3, 2, 1, BR)
    for x in (1, 5):                                                                               # eyes: white, brown iris + dark pupil, thin lower lid
        P(im, 'head', 'front', x, 4, 2, 1, WHITE); P(im, 'head', 'front', x + (1 if x == 1 else 0), 4, 1, 1, (70, 48, 32)); P(im, 'head', 'front', x, 5, 2, 1, mixc(SKIN, SKIND, 0.5))
    P(im, 'head', 'front', 3, 5, 2, 1, SKIND)                                                      # nose
    P(im, 'head', 'front', 2, 6, 1, 1, mixc(SKIN, (190, 120, 112), 0.4)); P(im, 'head', 'front', 5, 6, 1, 1, mixc(SKIN, (190, 120, 112), 0.4)); P(im, 'head', 'front', 3, 7, 2, 1, (204, 140, 124))   # kind smile
    P(im, 'head', 'front', 2, 7, 1, 1, mixc(SKIN, HAIR, 0.15)); P(im, 'head', 'front', 5, 7, 1, 1, mixc(SKIN, HAIR, 0.15))
    for f, w in (('body', 8), ('body', 8)): pass
    P(im, 'body', 'front', 0, 0, 8, 12, BLACK); P(im, 'body', 'front', 3, 0, 2, 1, SKIN)
    for f, w in (('back', 8), ('right', 4), ('left', 4)): P(im, 'body', f, 0, 0, w, 12, BLACK)
    P(im, 'body', 'top', 0, 0, 8, 4, BLACK); P(im, 'body', 'bottom', 0, 0, 8, 4, BLACK)
    for n in ('rarm', 'larm'):
        for f in ('front', 'back', 'left', 'right'): P(im, n, f, 0, 0, 4, 10, BLACK); P(im, n, f, 0, 10, 4, 2, SKIN)
        P(im, n, 'top', 0, 0, 4, 4, BLACK); P(im, n, 'bottom', 0, 0, 4, 4, SKIN)
    for n in ('rleg', 'lleg'):
        for f in ('front', 'back', 'left', 'right', 'top'): P(im, n, f, 0, 0, 4, 12, BLACK)
        P(im, n, 'bottom', 0, 0, 4, 4, (20, 18, 24))
    return im
CUT = 'CUT'
TRIM, GD = (112, 110, 132), (30, 84, 54)
def cassock(f, i, j, fw, fh):
    if f == 'front' and i in (fw // 2 - 1, fw // 2) and j >= 2:
        return (176, 174, 190) if j % 3 == 1 else TRIM                                         # button line on a lighter placket
    if f == 'back' and j >= fh - 3: return GREEN if j == fh - 2 else (GOLD if (i + j) % 2 else BLACK)   # green+gold hem band on the back
    if j >= fh - 1: return TRIM
    if f in ('left', 'right') and i in (0, fw - 1): return TRIM
    if f == 'front' and i in (0, fw - 1): return TRIM
    if f == 'back' and i == fw // 2: return BLACKL                                             # centre back seam
    return BLACKL if (f in ('front', 'back') and i % 3 == 0 and j > 2) else BLACK            # fold lines
def collar(f, i, j, fw, fh): return (CUT if (f == 'front' and i in (fw // 2 - 1, fw // 2) and j >= 1) else WHITE) if f != 'top' else BLACK
def stole(f, i, j, fw, fh):
    if f in ('top', 'bottom'): return GD
    if j >= fh - 2: return GOLD if i % 2 == 0 else GREEN                                       # gold fringe, not a slab
    if fw > 2 and i in (0, fw - 1): return GD
    if j % 7 == 3: return GOLD if f != 'front' or i == fw // 2 else GREEN                      # small gold stitch marks
    return GREEN if (i + j) % 5 else mixc(GREEN, WHITE, 0.2)
def sleeve(f, i, j, fw, fh):
    if j >= fh - 2: return WHITE if j == fh - 2 else (206, 204, 196)                           # white linen cuffs on both arms, matches the collar
    return BLACKL if i == 0 else BLACK
def gold(f, i, j, fw, fh): return GOLD if (i + j) % 3 else mixc(GOLD, WHITE, 0.4)
def chain(f, i, j, fw, fh): return (176, 168, 150) if (i + j) % 2 else (116, 108, 92)
def bead(f, i, j, fw, fh): return (48, 30, 22) if j % 2 == 0 else (92, 62, 44)                  # dark wooden beads on a strand
def beadx(f, i, j, fw, fh): return (150, 120, 70)
def book(f, i, j, fw, fh):
    if f in ('top', 'bottom', 'right'): return WHITE if j % 2 or f != 'right' else (214, 210, 194)   # page edge
    if f == 'left': return (60, 26, 24)                                                         # spine
    if f == 'front':
        if i == 0 or j == 0 or i == fw - 1 or j == fh - 1: return (60, 26, 24)                  # dark leather border
        if (i == fw // 2 and 1 <= j <= fh - 2 and j != fh // 2 + 1) or (j == 1 and False) or (j == fh // 2 and 1 <= i <= fw - 2): return (176, 150, 84)   # small blind-stamped cross
    return BOOK
def hood(f, i, j, fw, fh):
    if j == 0 and f != 'top': return TRIM
    if j >= fh - 1: return TRIM
    return BLACKL if i % 3 == 0 else BLACK
def emblem(f, i, j, fw, fh): return GOLD if (i + j) % 3 else mixc(GOLD, WHITE, 0.4)
def boot(f, i, j, fw, fh): return (20, 18, 26) if j >= fh - 1 else (44, 40, 52)
def build():
    E = lambda n, f, t, c, pat=None, inf=0: ('hg_' + n, f, t, c, pat, None, 0, inf, None, None)
    extras = [
        E('cassock', (-4, 2, -2), (4, 24, 2), BLACK, cassock, 0.8),
        E('collar', (-3, 22.5, -3), (3, 24.5, 3), WHITE, collar, 0),
        E('hood', (-4, 17, 2.2), (4, 24, 3.4), BLACK, hood, 0),
        E('sash', (-4, 12, -2), (4, 14, 2), (70, 64, 60), lambda f, i, j, fw, fh: GOLD if j == 0 and f != 'top' else (34, 32, 44), 0.9),
        E('sleeve_r', (-8, 12, -2), (-4, 24, 2), BLACK, sleeve, 0.5),
        E('sleeve_l', (4, 12, -2), (8, 24, 2), BLACK, sleeve, 0.5),
        E('stole_r', (-3.6, 6, -3.6), (-1.6, 23, -2.6), GREEN, stole, 0),
        E('stole_l', (1.6, 6, -3.6), (3.6, 23, -2.6), GREEN, stole, 0),
        E('stole_br', (-3.6, 6, 3.5), (-1.6, 23, 4.5), GREEN, stole, 0),
        E('stole_bl', (1.6, 6, 3.5), (3.6, 23, 4.5), GREEN, stole, 0),
        E('emblem_v', (-0.5, 7, 3), (0.5, 15, 4), GOLD, emblem, 0),
        E('emblem_h', (-1.5, 12, 3), (1.5, 13, 4), GOLD, emblem, 0),
        E('chain', (-0.5, 21, -3.4), (0.5, 23, -2.4), (150, 140, 120), chain, 0),
        E('cross_v', (-0.5, 16, -3.4), (0.5, 21, -2.4), GOLD, gold, 0),
        E('cross_h', (-1.5, 18, -3.4), (1.5, 19, -2.4), GOLD, gold, 0),
        E('rosary', (2.4, 9, -4), (3.4, 13, -3), WOOD, bead, 0),
        E('rosary_cv', (2.4, 6, -4), (3.4, 9, -3), (150, 120, 70), beadx, 0),
        E('rosary_ch', (1.4, 8, -4), (4.4, 9, -3), (150, 120, 70), beadx, 0),
        E('book', (3.6, 12, -4.4), (7.6, 17, -2.4), BOOK, book, 0),
        E('boot_r', (-4, 0, -2), (0, 3, 2), (44, 40, 52), boot, 0.4),
        E('boot_l', (0, 0, -2), (4, 3, 2), (44, 40, 52), boot, 0.4)]
    return G.build('hage_father_orsi', skin(), E and extras)
if __name__ == '__main__':
    out = os.path.join(BB, 'gacha'); os.makedirs(out, exist_ok=True)
    model, sheet = build()
    json.dump(model, open(os.path.join(out, 'hage_father_orsi.bbmodel'), 'w')); sheet.save(os.path.join(out, 'hage_father_orsi_sheet.png')); print('wrote', len(model['elements']), 'cubes')
