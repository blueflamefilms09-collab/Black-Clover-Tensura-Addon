"""Hage church NPC (Black Clover): Sister Lily (the father and the orphans are separate builders).
Same format as tools/blockbench/gacha_characters.py tidecaller10 (player cubes + extra cubes painted on one sheet). Written as .bbmodel by this script (rule-15 fallback, NOT hand-modelled in the Blockbench app).
Run: python3 tools/blockbench/gacha_new/hage_sister_lily.py  -> tools/blockbench/gacha/hage_<variant>.bbmodel + hage_<variant>_sheet.png"""
import base64, io, json, os, sys
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
import gacha_characters as G
from gacha_characters import hsh, paint_cube, element

SKIN = (240, 200, 168)
def sh(c, k): return tuple(max(0, min(255, int(v * k))) for v in c)

def head(hair, eye, sk=SKIN, bang=2, back=1.0, lock=0, mole=False, stub=None, blush=True, big=False, mouth=(190, 100, 100)):
    """pattern for a head cube: hair on top/back/sides, a face on the front. back = share of rows (from top) with hair on the back."""
    def p(f, i, j, fw, fh):
        if f == 'top': return hair
        if f == 'bottom': return sk
        if f == 'back': return hair if j < max(1, int(round(fh * back))) else sk
        if f in ('left', 'right'):
            fc = fw - 1 if f == 'right' else 0
            dist = abs(i - fc)
            if j < bang or dist >= fw // 2: return hair if j < max(1, int(round(fh * back))) else sk
            if dist == 0 and lock and j < bang + lock: return hair
            return sk
        # front
        if j < bang: return hair
        if lock and j < bang + lock and (i == 0 or i == fw - 1): return hair
        ey = bang + max(1, (fh - bang) // 2 - 1) if not big else bang + max(1, (fh - bang) // 2 - 1)
        ex = (1, fw - 2) if fw >= 7 else (1, fw - 2)
        if j == ey - 1 and i in (ex[0], ex[0] + 1, ex[1] - 1, ex[1]) and fw >= 7: return sh(hair, 0.8)
        if j == ey and i in ex: return (250, 250, 255) if False else eye
        if big and j == ey + 1 and i in ex: return eye
        if j == ey and i in (ex[0] + 1, ex[1] - 1) and fw >= 7: return (250, 250, 255)
        if mole and j == ey + 1 and i == ex[1]: return (70, 50, 50)
        if blush and j == ey + 1 and i in (0, fw - 1): return (236, 150, 150)
        if j == fh - 2 and i in (fw // 2 - 1, fw // 2): return mouth
        if stub and j >= fh - 3 and 1 <= i <= fw - 2 and (i + j) % 2 == 0 and not (j == fh - 2 and i in (fw // 2 - 1, fw // 2)): return stub
        return sk
    return p

def player_skin(headpat, cloth, hands=SKIN):
    im = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    for n, f, t, uv, inf in G.PLAYER:
        if inf: continue
        w, h, d = (int(round(t[i] - f[i])) for i in (0, 1, 2))
        if n == 'head': pat = headpat
        elif n.endswith('arm'): pat = lambda f_, i, j, fw, fh: hands if (f_ not in ('top', 'bottom') and j >= fh - 3) else None
        else: pat = None
        paint_cube(im, uv[0], uv[1], w, h, d, cloth if n != 'head' else SKIN, pat)
    return im

def sheet_build(name, base_im, parts, S=256, scratch=None):
    """parts: (name, from, to, colour, pattern, trim, hang, inflate, rot, origin); base_im = player skin (adults) or None (children: all cubes are parts)."""
    im = Image.new('RGBA', (S, S), (0, 0, 0, 0)); x, y, row = 0, 0, 0
    els = []
    if base_im is not None:
        im.paste(base_im, (0, 0)); els = [element(*p) for p in G.PLAYER]; x = 64
    for n, f, t, col, pat, trim, hang, inf, rot, org in parts:
        w, h, d = (int(round(t[i] - f[i])) for i in (0, 1, 2)); sw, sh_ = 2 * (w + d), d + h
        if x + sw > S: x, y, row = 0, y + row, 0
        if base_im is not None and y < 64 and x < 64: x = 64
        u, v = x, y; x += sw; row = max(row, sh_)
        paint_cube(im, u, v, w, h, d, col, pat, trim, hang); els.append(element(n, f, t, (u, v), inf, rot, org))
    buf = io.BytesIO(); im.save(buf, 'PNG')
    return {'meta': {'format_version': '4.10', 'model_format': 'free', 'box_uv': True}, 'name': name, 'resolution': {'width': S, 'height': S}, 'elements': els, 'outliner': [e['uuid'] for e in els],
            'textures': [{'path': '', 'name': name + '.png', 'id': '0', 'width': S, 'height': S, 'uv_width': S, 'uv_height': S, 'render_mode': 'default', 'visible': True, 'internal': True, 'saved': False,
                          'uuid': name, 'source': 'data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode()}]}, im

E = lambda n, f, t, c, pat=None, inf=0, rot=None, org=None, trim=None, hang=0: (n, f, t, c, pat, trim, hang, inf, rot, org)
CUT = 'CUT'

# ---- pattern helpers
def hem(col, n=1):
    return lambda f, i, j, fw, fh: col if f not in ('top', 'bottom') and j >= fh - n else None
def cuff(col, n=2):
    return lambda f, i, j, fw, fh: col if j >= fh - n else None
def pleats(col, step=3):
    return lambda f, i, j, fw, fh: col if f in ('front', 'back') and i % step == 0 and j > 0 else None
def combo(*ps):
    def p(f, i, j, fw, fh):
        for q in ps:
            r = q(f, i, j, fw, fh)
            if r: return r
        return None
    return p
def patch(col, i0, j0, w, h):
    return lambda f, i, j, fw, fh: col if f == 'front' and i0 <= i < i0 + w and j0 <= j < j0 + h else None
def stripe_v(col, i0, w=1):
    return lambda f, i, j, fw, fh: col if f in ('front', 'back') and i0 <= i < i0 + w else None

# ====================================================== Sister Lily
BLACK, BLACKD, WHITE, CREAM, BLUE, BLUED, GOLD = (66, 68, 104), (44, 46, 76), (250, 250, 253), (240, 232, 212), (70, 150, 210), (40, 96, 160), (240, 198, 80)
HAIR, HAIRL, EYE = (62, 80, 150), (92, 112, 184), (70, 190, 210)
LASH, MOLE = (58, 48, 78), (36, 26, 36)
def lily_head(f, i, j, fw, fh):
    """8x8 head. Veil window shows rows 3..7 (cols 1..6). Eyes 2x2 big+soft with a white glint, small mouth, mole under HER left eye = viewer's right (col 6)."""
    if f in ('top', 'back'): return HAIR if f == 'top' or j < 6 else SKIN
    if f in ('left', 'right'): return HAIR if j < 4 else SKIN
    if f == 'bottom': return SKIN
    if j < 3: return HAIR
    if j == 3 and i in (1, 2, 5, 6): return LASH
    if j in (4, 5) and i in (1, 2, 5, 6):
        if j == 4 and i in (1, 5): return WHITE
        return EYE if j == 4 else sh(EYE, 0.75)
    if j == 6 and i == 6: return MOLE
    if j == 6 and i in (0, 7): return (240, 160, 160)
    if j == 6 and i in (3, 4): return (214, 128, 130)
    return SKIN
def sister_lily():
    skin = player_skin(lily_head, BLACKD)
    def coif(f, i, j, fw, fh):
        if f == 'front':
            if j < 2: return BLACK
            if j == 2: return WHITE                                   # white forehead band
            if j >= 3 and 1 <= i <= fw - 2: return CUT               # face window
            return CREAM if j >= 3 else BLACK                         # light hood lining framing the face
        if f in ('left', 'right') and j >= 3 and abs(i - (fw - 1 if f == 'right' else 0)) < 2: return CUT
        if f in ('left', 'right') and j == 2: return WHITE
        return None
    def veil_fall(f, i, j, fw, fh):
        if f == 'back':
            if j >= fh - 2: return WHITE                              # white hem
            cx = fw // 2
            if i in (cx - 1, cx) and 5 <= j <= 12: return GOLD       # cross emblem on the veil, back view
            if j == 8 and cx - 3 <= i <= cx + 2: return GOLD
            if i in (0, fw - 1): return CREAM
        if f in ('left', 'right') and j >= fh - 2: return WHITE
        return None
    def cape(f, i, j, fw, fh):
        if j >= fh - 2 and f not in ('top', 'bottom'): return WHITE
        return None
    def scapular(f, i, j, fw, fh):
        if j >= fh - 2: return BLUE
        if i in (0, fw - 1): return BLUE
        return None
    def book(f, i, j, fw, fh):
        if f in ('front', 'back'): return GOLD if (i in (0, fw - 1) or j in (0, fh - 1)) else BLUE
        return WHITE if f in ('left', 'right') else BLUED
    def drop(f, i, j, fw, fh):
        return WHITE if (i == 0 and j == 0) else None
    R = (40, 0, 0); RO = (-6, 22, 0); L = (12, 0, 0); LO = (6, 22, 0)
    x = [
        E('veil', (-4, 24, -4), (4, 32, 4), BLACK, coif, 0.55),
        E('fringe', (-3, 28.3, -4.75), (3, 29.3, -4.45), HAIRL),
        E('lock_l', (4.6, 22.5, -3.8), (4.9, 29, -2.4), HAIRL),
        E('lock_r', (-4.9, 22.5, -3.8), (-4.6, 29, -2.4), HAIRL),
        E('veil_fall', (-5, 14, 3), (5, 31, 4.4), BLACK, veil_fall),
        E('collar', (-4, 23.4, -2), (4, 25, 2), WHITE, None, 0.35),
        E('habit', (-4, 12, -2), (4, 24, 2), BLACK, pleats(BLACKD, 4), 0.3),
        E('cape', (-5, 18.5, -2.7), (5, 23.5, 3.0), BLACK, cape),
        E('scapular', (-3, 4, -3.0), (3, 22.5, -2.55), CREAM, scapular),
        E('sash', (-4, 11.5, -2), (4, 14, 2), BLUE, None, 0.45),
        E('sash_knot', (-1.5, 11, -3.0), (1.5, 14, -2.5), BLUED),
        E('sash_tail_f', (0.5, 7, -3.1), (2.2, 11.5, -2.7), BLUE, hem(BLUED, 1), 0, (0, 0, -4), (1.4, 11.5, -2.9)),
        E('sash_tail_b', (-2.6, 4, 2.4), (-0.8, 11.5, 2.9), BLUE, hem(BLUED, 1), 0, (0, 0, 6), (-1.7, 11.5, 2.6)),
        E('skirt', (-4, 0.5, -2), (4, 12, 2), BLACK, combo(hem(WHITE, 1), pleats(BLACKD, 3)), 0.7),
        E('sleeve_r', (-8, 14.5, -2), (-4, 24, 2), BLACK, cuff(WHITE, 2), 0.35, R, RO),
        E('sleeve_l', (4, 14.5, -2), (8, 24, 2), BLACK, cuff(WHITE, 2), 0.35, L, LO),
        E('boot_r', (-4, 0, -2), (0, 3, 2), (70, 52, 46), None, 0.6),
        E('boot_l', (0, 0, -2), (4, 3, 2), (70, 52, 46), None, 0.6),
        E('cross_v', (-0.5, 15.5, -3.25), (0.5, 21.5, -2.95), GOLD),
        E('cross_h', (-1.75, 18.5, -3.25), (1.75, 19.7, -2.95), GOLD),
        E('book', (-7.6, 10.6, -3.8), (-4.4, 15, -2.3), BLUE, book, 0, R, RO),
    ]
    for dx, dy, dz in ((10.5, 24, 0), (11, 18, 1), (-10.5, 24, 0), (-11, 18, 1)):
        x.append(E('droplet_%d' % len(x), (dx - 1, dy - 1, dz - 1), (dx + 1, dy + 1, dz + 1), (175, 238, 255), drop, 0, (0, 0, 30 if dx > 0 else -30), (dx, dy, dz)))
    model, im = sheet_build('hage_sister_lily', skin, x)
    for e in model['elements']:
        if e['name'] in ('right_arm', 'right_sleeve'): e['rotation'] = list(R); e['origin'] = list(RO)
        if e['name'] in ('left_arm', 'left_sleeve'): e['rotation'] = list(L); e['origin'] = list(LO)
    return model, im

CHARS = {'hage_sister_lily': sister_lily}
if __name__ == '__main__':
    out = os.path.join(HERE, '..', 'gacha'); os.makedirs(out, exist_ok=True)
    for n in (sys.argv[1:] or CHARS):
        model, sheet = CHARS[n]()
        json.dump(model, open(os.path.join(out, n + '.bbmodel'), 'w')); sheet.save(os.path.join(out, n + '_sheet.png')); print('wrote', n, len(model['elements']), 'cubes')
