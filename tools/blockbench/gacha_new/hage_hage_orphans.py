"""Hage church orphans (three nameless children). Looks are [ORIGINAL]: canon orphan names/looks were not fetchable (docs/owner/art/npc_designs/hage/hage_orphans/research.md).
Player-layout cubes + extra cubes on one 128x128 sheet, then scaled down (child) with per-face UVs. Written as .bbmodel by this script (rule-15 fallback), not hand-modelled in the app.
Run: python3 tools/blockbench/gacha_new/hage_hage_orphans.py   -> hage_orphan_boy / hage_orphan_girl / hage_orphan_kid"""
import json, os, sys
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); BB = os.path.join(HERE, '..')
sys.path.insert(0, BB)
import gacha_characters as G
mixc = G.mixc
SKIN, SKIND = (240, 204, 176), (214, 172, 146)
WHITE, WOOD, GOLD, GREEN = (240, 236, 224), (118, 82, 48), (232, 190, 84), (58, 130, 78)
BOX = {'head': (0, 0, 8, 8, 8), 'body': (16, 16, 8, 12, 4), 'rarm': (40, 16, 4, 12, 4), 'larm': (32, 48, 4, 12, 4), 'rleg': (0, 16, 4, 12, 4), 'lleg': (16, 48, 4, 12, 4)}
def rect(n, f):
    u, v, w, h, d = BOX[n]
    return {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h), 'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}[f]
def P(im, n, f, x, y, w, h, c):
    rx, ry, rw, rh = rect(n, f)
    for j in range(h):
        for i in range(w):
            if 0 <= x + i < rw and 0 <= y + j < rh: im.putpixel((rx + x + i, ry + y + j), tuple(c[:3]) + (255,))
def skin(s):
    """s: hair, hairD, hairL, eye, top, topD, bottom, shoe, long_hair, bare_feet, blush"""
    im = Image.new('RGBA', (64, 64), (0, 0, 0, 0)); H, HD, HL = s['hair'], s['hairD'], s['hairL']
    for f in ('top', 'bottom', 'right', 'left', 'front', 'back'): P(im, 'head', f, 0, 0, 8, 8, SKIN)
    P(im, 'head', 'top', 0, 0, 8, 8, H); P(im, 'head', 'back', 0, 0, 8, 8 if s['long_hair'] else 6, H)
    for f in ('right', 'left'): P(im, 'head', f, 0, 0, 8, 2, H); P(im, 'head', f, 0, 2, 4 if s['long_hair'] else 3, 6 if s['long_hair'] else 3, H)
    for x in (1, 3, 6): P(im, 'head', 'top', x, 0, 1, 8, HL)
    P(im, 'head', 'front', 0, 0, 8, 2, H); P(im, 'head', 'front', 0, 2, 1, 2, H); P(im, 'head', 'front', 7, 2, 1, 2, H)
    for x in s['fringe']: P(im, 'head', 'front', x, 2, 1, 1, H)                       # bangs
    P(im, 'head', 'front', 2, 1, 3, 1, HL)
    for x in (1, 5): P(im, 'head', 'front', x, 3, 1, 1, mixc(HD, SKIN, 0.4))                            # brows
    for x in (1, 5): P(im, 'head', 'front', x, 4, 2, 2, WHITE); P(im, 'head', 'front', x + 1 if x == 1 else x, 4, 1, 2, s['eye']); P(im, 'head', 'front', x + 1 if x == 1 else x, 4, 1, 1, (30, 24, 24))
    P(im, 'head', 'front', 1, 6, 1, 1, s['blush']); P(im, 'head', 'front', 6, 6, 1, 1, s['blush'])
    P(im, 'head', 'front', 3, 7, 2, 1, (214, 140, 128))   # nose, small mouth
    T, TD = s['top'], s['topD']
    P(im, 'body', 'front', 0, 0, 8, 12, T); P(im, 'body', 'back', 0, 0, 8, 12, TD); P(im, 'body', 'top', 0, 0, 8, 4, T); P(im, 'body', 'bottom', 0, 0, 8, 4, TD)
    for f in ('right', 'left'): P(im, 'body', f, 0, 0, 4, 12, TD)
    P(im, 'body', 'front', 3, 0, 2, 1, SKIN)
    for n in ('rarm', 'larm'):
        for f in ('front', 'back', 'left', 'right'): P(im, n, f, 0, 0, 4, 12, SKIN); P(im, n, f, 0, 0, 4, s['sleeve'], T)
        P(im, n, 'top', 0, 0, 4, 4, T); P(im, n, 'bottom', 0, 0, 4, 4, SKIN)
    for n in ('rleg', 'lleg'):
        for f in ('front', 'back', 'left', 'right'): P(im, n, f, 0, 0, 4, 12, SKIN); P(im, n, f, 0, 0, 4, s['legcover'], s['bottom'])
        P(im, n, 'top', 0, 0, 4, 4, s['bottom']); P(im, n, 'bottom', 0, 0, 4, 4, s['shoe'] if not s['bare_feet'] else SKIND)
        if not s['bare_feet']:
            for f in ('front', 'back', 'left', 'right'): P(im, n, f, 0, 10, 4, 2, s['shoe'])
    return im
CUT = 'CUT'
def E(n, f, t, c, pat=None, inf=0, rot=None, org=None): return ('or_' + n, f, t, c, pat, None, 0, inf, rot, org)
def cloth(base, dark):
    return lambda f, i, j, fw, fh: (dark if (f in ('left', 'right') or j >= fh - 1) else (mixc(base, dark, 0.35) if (i + j) % 7 == 0 else base))
def patch(base, pc):
    return lambda f, i, j, fw, fh: pc if (f in ('front',) and 1 <= i <= 2 and 3 <= j <= 4) else base(f, i, j, fw, fh)
def solid(c): return lambda f, i, j, fw, fh: c if f in ('top', 'front') else mixc(c, (20, 16, 20), 0.25)
def checker(a, b): return lambda f, i, j, fw, fh: a if (i + j) % 2 else b
def strip(c, c2): return lambda f, i, j, fw, fh: c if (i + j * 2) % 3 else c2
def fringe_dark(c): return lambda f, i, j, fw, fh: c

VARIANTS = {}
def variant(fn): VARIANTS[fn.__name__] = fn; return fn

@variant
def hage_orphan_boy():
    """boy about 10: messy brown hair with a cowlick, patched cream tunic, brown shorts with suspenders, scuffed boots, satchel and a wooden practice sword."""
    TUNIC, TUNICD, SHORTS, SHORTSD, LEATH = (226, 212, 176), (176, 160, 126), (96, 120, 152), (62, 82, 112), (140, 94, 54)
    s = dict(hair=(112, 70, 40), hairD=(78, 46, 28), hairL=(150, 100, 60), eye=(86, 130, 60), top=TUNIC, topD=TUNICD, bottom=SHORTS, shoe=(40, 28, 22), long_hair=False, bare_feet=False, blush=(236, 160, 140),
             fringe=(1, 3, 4, 6), sleeve=5, legcover=5)
    ex = [E('tunic', (-4, 6, -2), (4, 24, 2), TUNIC, patch(cloth(TUNIC, TUNICD), (120, 140, 190)), 0.5),
          E('belt', (-4, 11, -2), (4, 13, 2), LEATH, strip(LEATH, (96, 62, 36)), 0.75),
          E('buckle', (-1, 11.4, -3), (1, 12.8, -2.4), GOLD, checker(GOLD, (190, 150, 60))),
          E('susp_r', (-3, 13, -2.6), (-1.6, 24, -2.1), SHORTSD, None), E('susp_l', (1.6, 13, -2.6), (3, 24, -2.1), SHORTSD, None),
          E('shorts_r', (-4, 6, -2), (0, 12, 2), SHORTS, cloth(SHORTS, SHORTSD), 0.5), E('shorts_l', (0, 6, -2), (4, 12, 2), SHORTS, cloth(SHORTS, SHORTSD), 0.5),
          E('cowlick', (-1.5, 31, -3), (1.5, 35, 0), (112, 70, 40), solid((112, 70, 40)), 0),
          E('scarf', (-4.6, 22.5, -2.6), (4.6, 24.5, 2.6), (176, 56, 52), strip((176, 56, 52), (140, 40, 40)), 0), E('scarf_tail', (1, 15, -3), (3.5, 23, -2.4), (176, 56, 52), strip((176, 56, 52), (140, 40, 40)), 0),
          E('sock_r', (-4, 3, -2), (0, 6, 2), (236, 232, 218), cloth((236, 232, 218), (190, 184, 170)), 0.3), E('sock_l', (0, 3, -2), (4, 6, 2), (236, 232, 218), cloth((236, 232, 218), (190, 184, 170)), 0.3),
          E('boot_r', (-4, 0, -2), (0, 3, 2), (40, 28, 22), cloth((40, 28, 22), (24, 16, 14)), 0.5), E('boot_l', (0, 0, -2), (4, 3, 2), (40, 28, 22), cloth((40, 28, 22), (24, 16, 14)), 0.5),
          E('satchel', (-9, 9, -2), (-5, 14, 3), LEATH, cloth(LEATH, (96, 62, 36)), 0), E('strap', (-4.4, 12, -2.6), (4.4, 13, 2.6), (96, 62, 36), None, 0.3, (0, 0, -35), (0, 18, 0)),
          E('sword_blade', (8.4, 9, -1.5), (10.4, 29, 0.5), (222, 184, 112), cloth((222, 184, 112), (170, 126, 70)), 0), E('sword_guard', (7.4, 8, -2.5), (11.4, 9.5, 1.5), (96, 62, 36), None, 0)]
    return s, ex

@variant
def hage_orphan_girl():
    """girl about 9: long dark-auburn hair tied back with a green ribbon, soft yellow dress, white apron, small clover pin, basket of flowers, simple shoes."""
    DRESS, DRESSD, APRON = (236, 204, 110), (190, 158, 76), (246, 242, 232)
    s = dict(hair=(186, 104, 52), hairD=(140, 72, 36), hairL=(224, 146, 84), eye=(70, 110, 170), top=DRESS, topD=DRESSD, bottom=(246, 242, 232), shoe=(110, 66, 56), long_hair=True, bare_feet=False, blush=(240, 150, 150),
             fringe=(1, 2), sleeve=3, legcover=0)
    ex = [E('dress', (-4, 4, -2), (4, 24, 2), DRESS, cloth(DRESS, DRESSD), 0.5),
          E('skirt', (-5, 3.5, -3), (5, 10, 3), DRESS, lambda f, i, j, fw, fh: (APRON if j >= fh - 1 else (DRESSD if f in ('left', 'right') else DRESS)) if f not in ('top', 'bottom') else DRESSD, 0),
          E('apron', (-3, 3, -2.7), (3, 14, -2.2), APRON, lambda f, i, j, fw, fh: (210, 204, 190) if (i in (0, fw - 1) or j == fh - 1) else APRON, 0.1),
          E('apron_skirt', (-3.5, 4, -3.4), (3.5, 8, -2.9), APRON, lambda f, i, j, fw, fh: (210, 204, 190) if j == fh - 1 else APRON, 0),
          E('hem', (-5.3, 3.5, -3.3), (5.3, 5, 3.3), (120, 84, 40), strip((120, 84, 40), (92, 62, 30)), 0),
          E('hat_brim', (-6, 31.6, -6), (6, 32.8, 6), (232, 200, 120), checker((232, 200, 120), (210, 176, 96)), 0), E('hat_top', (-3.6, 32.8, -3.6), (3.6, 36, 3.6), (232, 200, 120), cloth((232, 200, 120), (190, 156, 80)), 0), E('hat_band', (-3.8, 32.8, -3.8), (3.8, 33.8, 3.8), GREEN, None, 0),
          E('clover_a', (-2, 17, -3), (-0.8, 18.2, -2.4), GREEN, solid(GREEN)), E('clover_b', (-0.2, 17, -3), (1, 18.2, -2.4), GREEN, solid(GREEN)),
          E('clover_c', (-1.2, 18.0, -3), (0, 19.2, -2.4), GREEN, solid(GREEN)), E('clover_d', (-1.2, 16, -3), (0, 17.2, -2.4), GREEN, solid(GREEN)),
          E('ponytail', (-1.5, 18, 4), (1.5, 31, 6), (186, 104, 52), cloth((186, 104, 52), (140, 72, 36)), 0.1, (6, 0, 0), (0, 31, 4)),
          E('ribbon_a', (-2.5, 30.5, 3.6), (0, 32.5, 5.4), GREEN, solid(GREEN), 0, (0, 0, 20), (0, 31, 4.5)), E('ribbon_b', (0, 30.5, 3.6), (2.5, 32.5, 5.4), GREEN, solid(GREEN), 0, (0, 0, -20), (0, 31, 4.5)),
          E('basket', (5, 7, -9), (11, 13, -3), (176, 134, 76), checker((176, 134, 76), (130, 92, 48)), 0), E('handle', (5.5, 13, -6.5), (10.5, 16, -5.5), (130, 92, 48), None, 0),
          E('flower_a', (5.5, 13, -8.5), (7.5, 15, -6.5), (240, 100, 140), solid((240, 100, 140))), E('flower_b', (8, 13, -6.5), (10, 15.5, -4.5), (250, 250, 250), solid((250, 250, 250))),
          E('shoe_r', (-4, 0, -3), (0, 2.5, 2), (70, 40, 34), None, 0.5), E('shoe_l', (0, 0, -3), (4, 2.5, 2), (70, 40, 34), None, 0.5)]
    return s, ex

@variant
def hage_orphan_kid():
    """small kid about 5: messy blond hair, oversized grey-blue shirt hanging to the knees with rolled sleeves, bare feet, holds a patched stuffed rabbit."""
    SH, SHD = (150, 168, 196), (110, 126, 156)
    s = dict(hair=(230, 192, 96), hairD=(186, 146, 64), hairL=(250, 224, 140), eye=(120, 86, 56), top=SH, topD=SHD, bottom=SH, shoe=SKIND, long_hair=False, bare_feet=True, blush=(244, 150, 140),
             fringe=(0, 2, 3, 5, 7), sleeve=7, legcover=0)
    RAB, RABD = (236, 232, 222), (190, 184, 172)
    ex = [E('shirt', (-4.5, 5, -2.5), (4.5, 24, 2.5), SH, cloth(SH, SHD), 0.2),
          E('hem', (-5, 5, -3), (5, 6.5, 3), SHD, strip(SHD, (92, 106, 136)), 0),
          E('cuff_r', (-8, 17, -2), (-4, 19, 2), SHD, strip(SHD, (92, 106, 136)), 0.55), E('cuff_l', (4, 17, -2), (8, 19, 2), SHD, strip(SHD, (92, 106, 136)), 0.55),
          E('tuft_a', (-1.5, 31, -4), (1.5, 35, -1), (230, 192, 96), solid((230, 192, 96)), 0), E('tuft_b', (1.5, 31, -1), (4.5, 34.5, 2), (230, 192, 96), solid((230, 192, 96)), 0),
          E('tuft_c', (-4.5, 31, -1), (-1.5, 34.5, 2), (230, 192, 96), solid((230, 192, 96)), 0),
          E('legsplit', (-0.3, 0, -2.1), (0.3, 5, 2.1), SKIND, None, 0), E('sock_r', (-4, 0, -2), (0, 2.5, 2), (200, 90, 80), strip((200, 90, 80), (160, 64, 58)), 0.3), E('sock_l', (0, 0, -2), (4, 2.5, 2), (200, 90, 80), strip((200, 90, 80), (160, 64, 58)), 0.3),
          E('rabbit_body', (-3, 6, -9), (3, 14, -4), RAB, cloth(RAB, RABD), 0), E('rabbit_head', (-2.5, 14, -8.5), (2.5, 19, -4.5), RAB, cloth(RAB, RABD), 0),
          E('rabbit_ear_r', (-2.5, 19, -7), (-0.7, 25, -5), RAB, solid(RAB)), E('rabbit_ear_l', (0.7, 19, -7), (2.5, 25, -5), RAB, solid(RAB)),
          E('rabbit_eye_r', (-1.7, 16.5, -9), (-0.9, 17.3, -8.5), (40, 30, 30), solid((40, 30, 30))), E('rabbit_eye_l', (0.9, 16.5, -9), (1.7, 17.3, -8.5), (40, 30, 30), solid((40, 30, 30))),
          E('rabbit_patch', (-0.5, 8, -9.3), (2, 11, -8.9), (200, 120, 110), solid((200, 120, 110)))]
    return s, ex

SCALE = {'hage_orphan_boy': 0.78, 'hage_orphan_girl': 0.74, 'hage_orphan_kid': 0.6}
HEADKS = {'hage_orphan_boy': 1.2, 'hage_orphan_girl': 1.4, 'hage_orphan_kid': 1.25}; ARMK = {'hage_orphan_girl': 0.75, 'hage_orphan_kid': 0.85}
HEADK = 1.2     # children have bigger heads: head cubes scaled up about the neck
def isHead(n): return n == 'head' or n in ('or_cowlick', 'or_scarf_unused', 'or_hat_brim', 'or_hat_top', 'or_hat_band', 'or_ponytail', 'or_ribbon_a', 'or_ribbon_b', 'or_tuft_a', 'or_tuft_b', 'or_tuft_c')
def uvfaces(u, v, w, h, d):
    return {'north': [u + d, v + d, u + d + w, v + d + h], 'east': [u, v + d, u + d, v + d + h], 'south': [u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h], 'west': [u + d + w, v + d, u + 2 * d + w, v + d + h],
            'up': [u + d + w, v + d, u + d, v], 'down': [u + d + 2 * w, v, u + d + w, v + d]}
def child(model, k, name):
    HEADK = HEADKS[name]
    """scale every cube about the feet (head extra about the neck) and switch to per-face UVs so the painted sheet is unchanged"""
    neck = 24 * k
    for e in model['elements']:
        f, t = e['from'], e['to']; w, h, d = (int(round(t[i] - f[i])) for i in (0, 1, 2)); u, v = e['uv_offset']
        for ax in ('north', 'south', 'east', 'west', 'up', 'down'): pass
        fu = uvfaces(u, v, w, h, d)
        e['faces'] = {a: {'uv': [float(x) for x in fu[a]], 'texture': 0} for a in fu}
        if e.get('inflate'):
            g = e['inflate']; f = [f[0] - g, f[1] - g, f[2] - g]; t = [t[0] + g, t[1] + g, t[2] + g]; e['inflate'] = 0
        if e['name'] in ('right_arm', 'left_arm', 'right_sleeve', 'left_sleeve') and name in ARMK: f = [f[0], t[1] - (t[1] - f[1]) * ARMK[name], f[2]]
        hd = isHead(e['name']); o = e['origin']
        def tr(p):
            q = [c * k for c in p]
            if hd: q = [q[0] * HEADK, neck + (q[1] - neck) * HEADK, q[2] * HEADK]
            return q
        e['from'], e['to'], e['origin'] = tr(f), tr(t), tr(o); e['box_uv'] = False
    return model
def run():
    out = os.path.join(BB, 'gacha'); os.makedirs(out, exist_ok=True)
    for name, fn in VARIANTS.items():
        s, ex = fn()
        model, sheet = G.build(name, skin(s), ex)
        model = child(model, SCALE[name], name)
        json.dump(model, open(os.path.join(out, name.replace('hage_orphan', 'hage_orphan') + '.bbmodel'), 'w'))
        sheet.save(os.path.join(out, name + '_sheet.png')); print('wrote', name, len(model['elements']), 'cubes')
if __name__ == '__main__': run()
