"""6.20.0 (preview only, not wired into the game): the Moonblade Dancer (was "Moonblade Fencer") and his two swords, Waning Moonblade and Waxing Moonblade, as Blockbench projects.
Hair is real 3D cubes that hug the skull (no floating hat layer); the swords are curved blades built from rotated cube segments with a glowing edge. Written as .bbmodel by this script (rule 15 fallback, reported so);
judged by opening it in Blockbench with gacha_shot.js.   Run: python3 tools/blockbench/gacha_moonblade_dancer.py   then   node tools/blockbench/gacha_shot.js moonblade_dancer out.png"""
import base64, io, json, math, os, sys, tempfile, uuid
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE); sys.path.insert(0, os.path.join(HERE, '..'))
import gacha_characters as G
import gacha_art as A

NAVY, NAVY_D, SILVER, VIOLET, GOLD, HAIR, HAIR_L = (30, 36, 70), (18, 22, 44), (205, 212, 232), (120, 90, 190), (236, 196, 90), (226, 230, 244), (250, 252, 255)
LEATHER, BLACK = (92, 62, 40), (24, 24, 32)

def dancer():
    tmp = tempfile.mkdtemp(); os.makedirs(tmp + '/entity/gacha'); A.BASE = tmp          # the base skin is only a scratch file here
    pal = (NAVY, NAVY_D, SILVER, HAIR, (150, 215, 255))
    skin = A.skin('sr', 0, out='dancer', pal=pal, hood=False, acc=VIOLET)
    # the old role-0 head overlay (spiky hair + headband) floated like a hat: clear the whole head overlay and the head-base hair; the hair is rebuilt as 3D cubes below
    for y in range(0, 16):
        for x in range(32, 64): skin.putpixel((x, y), (0, 0, 0, 0))
    E = lambda n, f, t, c, inf=0, rot=None, org=None, pat=None, trim=None, hang=0: (n, f, t, c, pat, trim, hang, inf, rot, org)
    def streak(f, i, j, fw, fh): return HAIR_L if (i * 3 + j) % 5 == 0 else None
    def crescent(f, i, j, fw, fh): return SILVER if f in ('front', 'back') and (i + j) % 4 == 0 else None
    extras = [
        # hair: a shell hugging the skull (inflate .5 = half a pixel, flush with the skin), fringe, side locks and a long ponytail
        E('md_hair_top', (-4, 32, -4), (4, 32.5, 4), HAIR, 0.35, pat=streak),
        E('md_hair_back', (-3.8, 25, 3.9), (3.8, 31.8, 4.3), HAIR, 0.1, pat=streak),
        E('md_hair_side_r', (-4.3, 27, -2.5), (-4, 31.8, 3.8), HAIR, 0.05),
        E('md_hair_side_l', (4, 27, -2.5), (4.3, 31.8, 3.8), HAIR, 0.05),
        E('md_fringe_a', (-4.2, 29.2, -4.7), (-0.4, 32, -4), HAIR, 0.1, pat=streak),
        E('md_fringe_b', (0.4, 29.2, -4.7), (4.2, 32, -4), HAIR, 0.1, pat=streak),
        E('md_lock_r', (-4.4, 25, -4.6), (-3.2, 31, -4), HAIR, 0.05),
        E('md_lock_l', (3.2, 25, -4.6), (4.4, 31, -4), HAIR, 0.05),
        E('md_tail_a', (-1.5, 27, 4.6), (1.5, 33, 6.4), HAIR, 0, (18, 0, 0), (0, 33, 4.6), streak),
        E('md_tail_b', (-1.3, 18, 7.4), (1.3, 27, 9), HAIR, 0, (10, 0, 0), (0, 27, 7.4), streak),
        E('md_tail_c', (-1.0, 10, 7.8), (1.0, 18, 9), HAIR, 0, (4, 0, 0), (0, 18, 7.8), streak),
        E('md_tie', (-1.7, 31.2, 4.4), (1.7, 32.4, 6.6), VIOLET, 0),
        # armour and clothes: a dark-blue open coat with silver crescent trim, a bare-shouldered half cape, light bracers, a sash belt and crossed sword frogs
        E('md_coat_back', (-4.6, 4, 2.2), (4.6, 24, 2.8), NAVY, 0, pat=crescent, trim=SILVER, hang=3),
        E('md_coat_tail_r', (-4.7, 5, -2.6), (-0.4, 13, 2.8), NAVY, 0.1, (0, 0, -6), (-0.5, 13, 0)),
        E('md_coat_tail_l', (0.4, 5, -2.6), (4.7, 13, 2.8), NAVY, 0.1, (0, 0, 6), (0.5, 13, 0)),
        E('md_pauldron_r', (-8.6, 23.2, -2.6), (-4, 25, 2.6), SILVER, 0),
        E('md_pauldron_l', (4, 23.2, -2.6), (8.6, 25, 2.6), SILVER, 0),
        E('md_cape_r', (-9, 10, 2.6), (-3.8, 23, 3.4), NAVY_D, 0, (6, 0, 0), (-6.4, 23, 3), crescent, SILVER, 3),
        E('md_bracer_r', (-8.3, 12, -2.3), (-3.7, 16.4, 2.3), SILVER, 0.1),
        E('md_bracer_l', (3.7, 12, -2.3), (8.3, 16.4, 2.3), SILVER, 0.1),
        E('md_sash', (-4.3, 11.4, -2.4), (4.3, 14, 2.4), VIOLET, 0.2),
        E('md_sash_tail', (2, 5, -2.9), (4, 12, -2.5), VIOLET, 0, (0, 0, 8), (3, 12, -2.7)),
        E('md_frog_r', (-6, 8.2, -1.2), (-4.2, 12, 1.2), LEATHER, 0.1),
        E('md_frog_l', (4.2, 8.2, -1.2), (6, 12, 1.2), LEATHER, 0.1),
        E('md_boot_r', (-4, 0, -2), (0, 8, 2), BLACK, 0.45),
        E('md_boot_l', (0, 0, -2), (4, 8, 2), BLACK, 0.45),
        E('md_boot_trim_r', (-4, 7.6, -2), (0, 8.8, 2), SILVER, 0.55),
        E('md_boot_trim_l', (0, 7.6, -2), (4, 8.8, 2), SILVER, 0.55)]
    return G.build('moonblade_dancer', skin, extras)

# ------------------------------------------------------------------ swords: curved blade from rotated cube segments, one 8x8 palette texture
def _palette(cols):
    im = Image.new('RGBA', (8, 8), (0, 0, 0, 0))
    for i, c in enumerate(cols):
        for y in range(8): im.putpixel((i, y), tuple(c) + (255,))
    return im

def sword(name, pal, bend, width, length, guard_style):
    """bend: degrees of curve per segment (+ curves right); width: blade half-width; guard_style 'waning' (thin horned crescent guard) or 'waxing' (round sun-disc guard)."""
    els = []
    def cube(n, c, size, rot_z, col, depth=1.0):
        cx, cy = c; hw, hh = size[0] / 2, size[1] / 2
        uv = [col, 0, col + 1, 1]
        els.append({'name': n, 'box_uv': False, 'rescale': False, 'locked': False, 'from': [cx - hw, cy - hh, -depth / 2], 'to': [cx + hw, cy + hh, depth / 2], 'autouv': 0, 'color': 0, 'origin': [cx, cy, 0],
                    'rotation': [0, 0, rot_z], 'type': 'cube', 'uuid': str(uuid.uuid4()), 'faces': {k: {'uv': uv, 'texture': 0} for k in ('north', 'east', 'south', 'west', 'up', 'down')}})
    # grip + pommel (palette: 0 blade 1 edge 2 gold 3 grip 4 glow 5 dark 6 white 7 violet/shadow)
    cube('pommel', (0, -2.2), (2.6, 2.2), 0, 2, 1.8); cube('grip', (0, 2.2), (1.6, 6.4), 0, 3, 1.4)
    for k in (0, 1, 2): cube('wrap%d' % k, (0, 0.5 + k * 2), (1.9, 0.7), 0, 5, 1.7)
    if guard_style == 'waning':
        cube('guard', (0, 5.6), (8, 1.3), 0, 0, 1.4); cube('horn_l', (-4.4, 6.9), (1.6, 2.4), 22, 6, 1.2); cube('horn_r', (4.4, 6.9), (1.6, 2.4), -22, 6, 1.2)
    else:
        cube('guard', (0, 5.6), (6.4, 1.3), 0, 2, 1.4); cube('disc', (0, 6.4), (4.4, 4.4), 45, 2, 1.1); cube('disc_core', (0, 6.4), (2.4, 2.4), 45, 4, 1.4)
    cube('gem', (0, 5.7), (1.4, 1.4), 45, 4, 1.8)
    # the blade: n segments along an arc, each a rotated slab; edge strip on the cutting side glows
    x, y, ang, seg = 0.0, 7.0, 0.0, 2.0
    n = int(length / seg)
    for k in range(n):
        t = k / max(1, n - 1)
        w = width * (1.0 - 0.55 * t ** 2.2)              # tapers toward the tip
        a = ang + bend / 2
        cx, cy = x + math.sin(math.radians(-a)) * seg / 2, y + math.cos(math.radians(a)) * seg / 2
        cube('blade%02d' % k, (cx, cy), (w * 2, seg + 0.25), a, 0 if k % 2 == 0 else 1, 0.9 - 0.4 * t)
        side = -1 if bend < 0 else 1                         # the outer (convex) edge is the cutting edge
        ex = cx + side * math.cos(math.radians(a)) * w * 0.82; ey = cy + side * math.sin(math.radians(a)) * w * 0.82 * (-1)
        cube('edge%02d' % k, (ex, ey), (w * 0.3, seg + 0.2), a, 4, 1.0 - 0.45 * t)
        if k in (2, 5, 8) and k < n - 1: cube('rune%02d' % k, (cx, cy), (w * 0.8, 0.5), a, 7, 1.05)
        x += math.sin(math.radians(-a)) * seg; y += math.cos(math.radians(a)) * seg; ang += bend
    cube('point', (x, y + 0.6), (0.9, 1.6), ang, 6, 0.4)
    buf = io.BytesIO(); _palette(pal).save(buf, 'PNG')
    return {'meta': {'format_version': '4.10', 'model_format': 'free', 'box_uv': False}, 'name': name, 'resolution': {'width': 8, 'height': 8}, 'elements': els, 'outliner': [e['uuid'] for e in els],
            'textures': [{'path': '', 'name': name + '.png', 'id': '0', 'width': 8, 'height': 8, 'uv_width': 8, 'uv_height': 8, 'render_mode': 'default', 'visible': True, 'internal': True, 'saved': False,
                          'uuid': str(uuid.uuid4()), 'source': 'data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode()}]}, pal

# Waning Moonblade: thin, dark steel that fades to violet, curves inward like a last-quarter crescent, cold blue-violet glow
WANING_PAL = [(58, 64, 92), (96, 104, 150), (176, 170, 210), (42, 34, 60), (150, 120, 255), (24, 20, 36), (232, 228, 255), (74, 54, 130)]
# Waxing Moonblade: broad, bright silver-gold, curves outward like a first-quarter crescent, warm gold glow
WAXING_PAL = [(232, 236, 246), (206, 210, 226), (240, 200, 96), (96, 66, 40), (255, 226, 130), (70, 56, 44), (255, 255, 250), (214, 176, 92)]

if __name__ == '__main__':
    out = os.path.join(HERE, 'gacha'); os.makedirs(out, exist_ok=True)
    m, sheet = dancer(); json.dump(m, open(os.path.join(out, 'moonblade_dancer.bbmodel'), 'w')); sheet.save(os.path.join(out, 'moonblade_dancer_sheet.png')); print('wrote dancer', len(m['elements']), 'cubes')
    for nm, pal, bend, w, ln, gs in (('waning_moonblade', WANING_PAL, -2.6, 1.25, 24, 'waning'), ('waxing_moonblade', WAXING_PAL, 2.2, 1.9, 22, 'waxing')):
        mm, _ = sword(nm, pal, bend, w, ln, gs); json.dump(mm, open(os.path.join(out, nm + '.bbmodel'), 'w')); print('wrote', nm, len(mm['elements']), 'cubes')
