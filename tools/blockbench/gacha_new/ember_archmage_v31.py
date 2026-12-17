"""Archmage of Embers v3.1 = v3 + owner style rules (art_style_notes.md): hair is attached to the HEAD and layered outside the cape/collar (3 hanging segments for cheap sway), flames are attached to the ARMOUR (circlet, bracers) and vanish when it is off, underclothes for a woman = t-shirt + leggings (never shirtless), no fingers. Outputs ember_v31_*. v3 files are kept.
Original v3 doc: (redo after the owner's v2 verdict: floating fire looked bad, armour 'garbage').
Own original design (Minecraft player-model human; style level only taken from the Tensura human NPCs, nothing copied).
- FIRE is real fire now: pixel flame sprites (teardrop shapes, white-yellow core, orange body, red ragged tips, transparent edges) on crossed planes, like Minecraft's own fire. No floating cubes or spikes.
- ARMOUR 'Cinder Regalia': black undersuit, crimson cuirass with a gold ruby emblem, layered pauldrons with one gold horn, gold-black bracers, tabard + long split skirt + back cape with gold hems, black belt with gold chains, boots with crimson cuffs, gold circlet.
- THREE STANCES: card (arms up), idle (relaxed, staff held low), combat (lunge, casting hand forward).  Two states: bare / armour.
Does not replace v2 (kept). Rule 15 fallback: script-written .bbmodel, rendered in real web Blockbench. Run: python3 tools/blockbench/gacha_new/ember_archmage_v3.py"""
import base64, io, json, os, sys, uuid, zlib
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, '..'))
from gacha_characters import paint_cube, hsh, element
S = 256
SKIN, SKIN_D, SKIN_L = (176, 116, 74), (140, 88, 54), (200, 140, 92)
HAIR, HAIR_D, HAIR_L = (206, 54, 22), (140, 24, 18), (255, 140, 40)
CRIM, CRIM_D, CRIM_L = (156, 22, 34), (98, 12, 26), (204, 46, 46)
BLK, BLK_L = (26, 16, 22), (54, 36, 46)
GOLD, GOLD_L, GOLD_D = (232, 184, 76), (255, 232, 150), (150, 108, 36)
RUBY, RUBY_L = (214, 30, 50), (255, 120, 120)
EYE = (255, 206, 70)
def solid(c): return lambda f, i, j, fw, fh: c
def skin(f, i, j, fw, fh): return SKIN_L if hsh(i, j, 5) > .92 else (SKIN_D if j == fh - 1 else SKIN)
def face(f, i, j, fw, fh):
    if f == 'front':
        k = min(i, fw - 1 - i)
        if j == 2 and k <= 2: return BLK
        if j == 3 and k in (1, 2): return (255, 255, 255) if k == 2 else EYE
        if j == 4 and k in (1, 2): return (80, 40, 20) if k == 1 else EYE
        if j == 6 and 2 <= i <= fw - 3: return (150, 52, 52)
        if j == 1: return HAIR_D if k < 3 else HAIR
        if j == 0: return HAIR
    if f == 'top': return HAIR
    if f == 'back': return HAIR if j < 7 else HAIR_D
    if f in ('left', 'right') and j < 2: return HAIR
    return skin(f, i, j, fw, fh)
def hair(seed):
    def p(f, i, j, fw, fh):
        c = (HAIR_L, HAIR, HAIR_D, HAIR)[(i + seed) % 4]
        if f not in ('top', 'bottom') and j > fh - 5 and hsh(i, j, seed) < .35 * (j - fh + 6): return 'CUT'
        return c
    return p
def border(c_in, c_edge, pat=None):
    def p(f, i, j, fw, fh):
        if f in ('top', 'bottom'): return c_edge
        if i == 0 or j == 0 or i == fw - 1 or j == fh - 1: return c_edge
        return pat(f, i, j, fw, fh) if pat else c_in
    return p
def cloth(base, dark, light, hem=None, ragged=0):
    def p(f, i, j, fw, fh):
        if ragged and f not in ('top', 'bottom') and j > fh - ragged - 1 and hsh(i, j, 3) < .3 * (j - fh + ragged + 2): return 'CUT'
        if hem and j == fh - 1 - (ragged and 1 or 0) and f not in ('top', 'bottom'): return hem
        if i % 4 == 0: return dark
        return light if (i * 2 + j) % 9 == 0 else base
    return p
def cuirass_front(f, i, j, fw, fh):
    if f != 'front': return CRIM_D if f in ('back', 'left', 'right') else GOLD
    if i == 0 or i == fw - 1 or j == 0 or j == fh - 1: return GOLD
    cx = (fw - 1) / 2
    if abs(i - cx) + abs(j - 3) <= 1.6: return RUBY_L if (i, j) == (int(cx), 3) else RUBY          # ruby emblem (diamond)
    if abs(i - cx) + abs(j - 3) <= 2.6: return GOLD_L
    if j == fh - 3: return GOLD_D
    return CRIM_L if (i + j) % 7 == 0 else CRIM
def pauldron(f, i, j, fw, fh):
    if f in ('top', 'bottom'): return GOLD if (i + j) % 2 else CRIM_L
    if j == 0 or j == fh - 1: return GOLD
    return CRIM_D if i % 4 == 0 else CRIM
def bracer(f, i, j, fw, fh):
    if j == 0 or j == fh - 1: return GOLD
    return GOLD_D if (i + j) % 4 == 0 else BLK
def blk(f, i, j, fw, fh): return BLK_L if (i == 0 or j == 0) else BLK
def boot(f, i, j, fw, fh):
    if j == 0: return CRIM_L
    if f == 'front' and j >= fh - 1: return GOLD
    return BLK_L if i == 0 else BLK
def gold(f, i, j, fw, fh): return GOLD_L if (i + j) % 3 == 0 else (GOLD_D if j == fh - 1 else GOLD)
def ruby(f, i, j, fw, fh): return RUBY_L if (i + j) % 4 == 0 else RUBY
def tabard(f, i, j, fw, fh):
    if f in ('top', 'bottom'): return CRIM
    if j > fh - 3 and hsh(i, j, 7) < .25 * (j - fh + 4): return 'CUT'
    if j == fh - 3: return GOLD
    cx = (fw - 1) / 2
    if f == 'front' and abs(i - cx) < .9 and j % 4 == 1: return GOLD_L        # flame-motif spine
    if f == 'front' and (i == 0 or i == fw - 1): return GOLD
    return CRIM_L if (i * 3 + j) % 11 == 0 else (CRIM_D if i % 4 == 0 else CRIM)

# ------------------------------------------------------------- flame sprites (pixel fire, drawn into the sheet)
FW, FH = 14, 22
def flame_sprite(kind):
    im = Image.new('RGBA', (FW, FH), (0, 0, 0, 0))
    for y in range(FH):                      # y=0 top
        t = y / (FH - 1)                     # 0 at the tip (top row) .. 1 at the base (bottom row)
        lean = (3 * (1 - t) * (1 if kind == 1 else (-1 if kind == 2 else 0)) + 1.4 * (1 - t) ** 2 * (hsh(kind, y, 3) - .5))
        w = (FW / 2 - 1) * (t ** .55) * (1.0 if kind != 3 else .7) * (1 - .25 * (1 - t))
        c = FW / 2 - .5 + lean
        for x in range(FW):
            d = abs(x - c)
            if d > w: continue
            r = d / max(w, .01)
            tip = (1 - t)
            if r < .28 and t > .25: col = (255, 250, 200)
            elif r < .55 and t > .15: col = (255, 214, 70)
            elif r < .8 or t > .7: col = (255, 130, 24)
            else: col = (214, 46, 16)
            if tip > .8: col = (230, 70, 20)
            if hsh(x, y, kind) > .93 and r > .6: continue          # flicker holes at the edge
            im.putpixel((x, y), col + (255,))
    return im
SPRITES = [flame_sprite(k) for k in range(4)]

P = []; FL = []
def add(n, f, t, c, pat=None, rot=None, org=None, hang=0, inf=0): P.append((n, f, t, c, pat, rot, org, hang, inf))
def mir(n, x0, x1, y0, y1, z0, z1, c, pat=None, rot=None, org=None, inf=0):
    add(n + '_l', (x0, y0, z0), (x1, y1, z1), c, pat, rot, org, 0, inf)
    add(n + '_r', (-x1, y0, z0), (-x0, y1, z1), c, pat, None if rot is None else (rot[0], -rot[1], -rot[2]), None if org is None else (-org[0], org[1], org[2]), 0, inf)
def fire(n, x, y, z, w, h, kind, yaw=0):
    """crossed flame planes (two sprites 90 degrees apart) centred at x,z standing on y"""
    FL.append((n, x, y, z, w, h, kind, yaw))

POSES = {   # arm = (axis, angle) per side; leg angles about x; staff = (x, z) of the held-staff stand-in or None; fires = [(x, y, z, scale)] for hand flames
    'card': dict(L=('z', 135), R=('z', -135), legs=(0, 0), staff=None, flame=[(-1, 1.0), (1, 1.0)], name='card'),
    'idle': dict(L=('z', 9), R=('x', -32), legs=(0, 0), staff=True, flame=[], name='idle'),
    'combat': dict(L=('z', 75), R=('x', -88), legs=(-24, 24), staff=None, flame=[(-1, 1.5)], name='combat'),
}
def arm_rot(side, pose):
    ax, ang = pose[side]
    return ((ang, 0, 0) if ax == 'x' else (0, 0, ang)), ((6 if side == 'L' else -6), 22, 0)
def hand_tip(side, pose, reach=15):
    import math
    ax, ang = pose[side]; a = math.radians(ang); sx = 6 if side == 'L' else -6
    if ax == 'z': return (sx - reach * math.sin(a), 22 - reach * math.cos(a), 0)
    return (sx, 22 - reach * math.cos(a), reach * math.sin(a))           # rx<0 => z<0 (forward)

def build_model(armour, pose):
    P.clear(); FL.clear()
    Lr, Lo = arm_rot('L', pose); Rr, Ro = arm_rot('R', pose); l1, l2 = pose['legs']
    legrot = {'l': ((-l1, 0, 0), (2, 12, 0)) if l1 else (None, None), 'r': ((-l2, 0, 0), (-2, 12, 0)) if l2 else (None, None)}
    # --- human player-model body
    add('head', (-4, 24, -4), (4, 32, 4), SKIN, face)
    add('body', (-4, 12, -2), (4, 24, 2), SKIN, skin)
    add('arm_l', (4, 12, -2), (8, 24, 2), SKIN, skin, Lr, Lo); add('arm_r', (-8, 12, -2), (-4, 24, 2), SKIN, skin, Rr, Ro)
    add('leg_l', (0, 0, -2), (4, 12, 2), SKIN, skin, *legrot['l']); add('leg_r', (-4, 0, -2), (0, 12, 2), SKIN, skin, *legrot['r'])
    # --- hair: long flame-red mass (cut ragged tips), fringe, side locks
    add('hair_top', (-4.5, 31, -4.5), (4.5, 33, 4.5), HAIR, hair(1))
    add('fringe', (-4.5, 29.5, -4.7), (4.5, 31.4, -3.9), HAIR, hair(2))
    add('hair_side_l', (4, 21, -3.6), (5, 32, 3.6), HAIR, hair(3)); add('hair_side_r', (-5, 21, -3.6), (-4, 32, 3.6), HAIR, hair(4))
    # back hair belongs to the head: a cap on the head, then three hanging segments LAYERED OUTSIDE the cape/collar (z > 4.6) so nothing clips; each segment is its own bone for cheap sway
    add('hair_back_head', (-4.8, 24.6, 3.8), (4.8, 32, 5.4), HAIR, hair(5))
    add('hair_seg1', (-4.4, 16, 4.8), (4.4, 24.8, 6.4), HAIR, hair(6)); add('hair_seg2', (-4.0, 8.4, 5.2), (4.0, 16.2, 6.8), HAIR_D, hair(7)); add('hair_seg3', (-3.4, 2.4, 5.5), (3.4, 8.6, 7.0), HAIR_D, hair(8))
    if not armour:
        # UNDERCLOTHES (woman, never shirtless): cream t-shirt with a small flame print, short sleeves, crimson leggings, bare feet
        TEE, TEE_D = (238, 226, 208), (200, 186, 166)
        def tee(f, i, j, fw, fh):
            if f == 'front' and abs(i - (fw - 1) / 2) < 1.2 and 2 <= j <= 5: return (230, 80, 40) if (i + j) % 2 else (255, 170, 60)     # flame print
            if j == fh - 1: return TEE_D
            return TEE_D if i % 4 == 0 else TEE
        add('tee', (-4.3, 12.6, -2.3), (4.3, 24.2, 2.3), TEE, tee)
        add('tee_sleeve_l', (3.8, 19.6, -2.4), (8.3, 24.2, 2.4), TEE, tee, Lr, Lo); add('tee_sleeve_r', (-8.3, 19.6, -2.4), (-3.8, 24.2, 2.4), TEE, tee, Rr, Ro)
        add('legging_l', (-.1, 0.6, -2.2), (4.2, 12.2, 2.2), CRIM_D, cloth(CRIM_D, BLK, CRIM), *legrot['l']); add('legging_r', (-4.2, 0.6, -2.2), (.1, 12.2, 2.2), CRIM_D, cloth(CRIM_D, BLK, CRIM), *legrot['r'])
    else:
        # undersuit
        add('suit_body', (-4.15, 12, -2.15), (4.15, 24.2, 2.15), BLK, blk)
        add('suit_leg_l', (-.1, 0, -2.15), (4.15, 12, 2.15), CRIM_D, cloth(CRIM_D, BLK, CRIM), *legrot['l']); add('suit_leg_r', (-4.15, 0, -2.15), (.1, 12, 2.15), CRIM_D, cloth(CRIM_D, BLK, CRIM), *legrot['r'])
        add('suit_arm_l', (3.9, 11.8, -2.2), (8.2, 24.2, 2.2), BLK, blk, Lr, Lo); add('suit_arm_r', (-8.2, 11.8, -2.2), (-3.9, 24.2, 2.2), BLK, blk, Rr, Ro)
        # cuirass, back plate, high collar
        add('cuirass', (-4.6, 15.5, -3.1), (4.6, 24.4, -2.0), CRIM, cuirass_front)
        add('cuirass_back', (-4.6, 15.5, 2.0), (4.6, 24.4, 3.0), CRIM_D, cloth(CRIM_D, BLK, CRIM, GOLD))
        add('waist', (-4.5, 12.6, -2.8), (4.5, 15.5, 2.8), BLK, border(BLK, GOLD))
        mir('collar', 3.4, 4.4, 24, 29.5, -1.5, 3.2, BLK, border(BLK, GOLD), rot=(0, 0, -14), org=(3.9, 24, 0))
        add('collar_back', (-4.6, 24, 2.6), (4.6, 29, 3.4), BLK, border(BLK, GOLD))
        # belt, buckle, chains
        add('belt', (-4.7, 11.6, -3.0), (4.7, 13.2, 3.0), BLK, border(BLK, GOLD_D))
        add('buckle', (-1.4, 11.3, -3.5), (1.4, 13.6, -2.9), GOLD, gold)
        add('buckle_gem', (-.6, 11.9, -3.8), (.6, 13, -3.4), RUBY, ruby)
        for k in range(4): add('chain%d' % k, (2.4 + .4 * k, 8.2 - k * 1.4 + 2, -3.2), (3.6 + .4 * k, 9 - k * 1.4 + 2, -2.8), GOLD, gold)
        # skirt: tabard + split skirt + cape
        add('tabard', (-2.7, 1.5, -3.6), (2.7, 12.4, -3.1), CRIM, tabard)
        add('skirt_l', (2.2, 0, -3.8), (6.6, 12.3, 3.4), CRIM_D, cloth(CRIM_D, BLK, CRIM, GOLD, 3), (0, 0, 6), (3, 12.3, 0))
        add('skirt_r', (-6.6, 0, -3.8), (-2.2, 12.3, 3.4), CRIM_D, cloth(CRIM_D, BLK, CRIM, GOLD, 3), (0, 0, -6), (-3, 12.3, 0))
        add('skirt_back', (-5.8, 0, 2.4), (5.8, 12.3, 4.6), CRIM, cloth(CRIM, CRIM_D, CRIM_L, GOLD, 3))
        add('cape', (-5.4, 2.5, 3.5), (5.4, 24.6, 4.5), CRIM, cloth(CRIM, CRIM_D, CRIM_L, GOLD, 3))
        add('cape_inner', (-4.6, 3, 3.0), (4.6, 24.4, 3.5), BLK, cloth(BLK, BLK, BLK_L))
        # pauldrons: 3 stacked plates + one gold horn each
        for sgn, nm in ((1, 'l'), (-1, 'r')):
            for k, (w, y, h) in enumerate(((5.4, 23.2, 1.6), (4.6, 24.8, 1.5), (3.6, 26.2, 1.4))):
                x0 = sgn * (3.6 + (5.4 - w) / 2) if sgn > 0 else -(3.6 + (5.4 - w) / 2) - w
                add('pauld_%s%d' % (nm, k), (x0, y, -3.4 + k * .3), (x0 + w, y + h, 3.4 - k * .3), CRIM, pauldron, rot=(0, 0, sgn * -8), org=(sgn * 6, y, 0))
            add('horn_%s' % nm, (sgn * 7.6 - 1.1, 27.4, -1.1), (sgn * 7.6 + 1.1, 30.4, 1.1), GOLD_L, gold, rot=(0, 0, sgn * -38), org=(sgn * 7.6, 27.4, 0))
        # bracers follow the arms; wide sleeve cuff
        add('bracer_l', (3.7, 12, -2.5), (8.3, 17, 2.5), BLK, bracer, Lr, Lo); add('bracer_r', (-8.3, 12, -2.5), (-3.7, 17, 2.5), BLK, bracer, Rr, Ro)
        # boots
        add('boot_l', (-.2, 0, -2.5), (4.2, 6, 2.5), BLK, boot, *legrot['l']); add('boot_r', (-4.2, 0, -2.5), (.2, 6, 2.5), BLK, boot, *legrot['r'])
        add('toe_l', (0, 0, -3.3), (4, 2, -2.4), GOLD, gold, *legrot['l']); add('toe_r', (-4, 0, -3.3), (0, 2, -2.4), GOLD, gold, *legrot['r'])
        # circlet: gold band with three points and a ruby
        add('circlet', (-4.6, 31.4, -4.6), (4.6, 32.6, 4.6), GOLD, gold)
        for k, (x, h) in enumerate(((-2.6, 2.4), (0, 3.6), (2.6, 2.4))): add('tiara%d' % k, (x - .8, 32.6, -4.9), (x + .8, 32.6 + h, -4.3), GOLD_L, gold)
        add('tiara_gem', (-.7, 31.7, -5.0), (.7, 32.9, -4.6), RUBY, ruby)
    # --- fire: hand flames (real fire sprites). card: a flame above each open palm; combat: big flame in the casting hand
    for side, sc in pose['flame']:
        if pose['name'] != 'combat' and not armour: continue          # aura flames belong to the armour (bracers); only the combat spell fireball shows without it
        s = 'L' if side > 0 else 'R'
        tip = hand_tip(s, pose, 15.2)
        fire('hand_flame_%s' % s, tip[0], tip[1] - (1 if pose['name'] == 'combat' else -.5), tip[2] - (1.5 if pose['name'] == 'combat' else 0), 5 * sc, 8.5 * sc, 0 if s == 'L' else 1)
    if pose['name'] == 'card' and armour:
        for s in ('L', 'R'):
            tip = hand_tip(s, pose, 15.2); fire('hand_flame2_' + s, tip[0], tip[1] - .5, tip[2], 4, 6.4, 2)
    # hair-crown flames: three small flame tongues rising from the hair top (the hair is on fire at its crown)
    if armour:                              # circlet flames: attached to the armour, gone when it is off
      for k, (x, z, h, kd) in enumerate(((-2.4, 0, 6, 1), (0, 0, 8.4, 0), (2.4, 0, 6, 2))): fire('crown_flame%d' % k, x, 33, z, 4, h, kd)
    # --- held-staff stand-in (idle only): the real staff is the Blender item; cubes here only show the stance
    if pose['staff']:
        tip = hand_tip('R', pose, 15.5); x, z = tip[0], tip[2]
        add('held_staff', (x - .7, -3, z - .7), (x + .7, 34, z + .7), (44, 24, 30), blk)
        add('held_grip', (x - .95, 14, z - .95), (x + .95, 20, z + .95), CRIM, cloth(CRIM, CRIM_D, CRIM_L))
        add('held_head', (x - 1.6, 34, z - 1.6), (x + 1.6, 36, z + 1.6), GOLD, gold)
        add('held_orb', (x - 2.2, 36, z - 2.2), (x + 2.2, 40.4, z + 2.2), (255, 150, 30), lambda f, i, j, fw, fh: (255, 240, 170) if (i + j) % 3 == 0 else (255, 150, 30))
        fire('held_flame', x, 40.4, z, 4.4, 6.4, 0)
    return P

def build(name, armour, pose):
    parts = build_model(armour, pose)
    im = Image.new('RGBA', (S, S), (0, 0, 0, 0)); x = y = row = 0; els = []
    for n, f, t, c, pat, rot, org, hang, inf in parts:
        w, h, d = (max(1, int(round(t[i] - f[i]))) for i in (0, 1, 2))
        sw, sh = 2 * (w + d), d + h
        if x + sw > S: x, y, row = 0, y + row, 0
        assert y + sh <= S, 'sheet full at ' + n
        paint_cube(im, x, y, w, h, d, c, pat, None, hang, zlib.crc32(n.encode()) % 97)
        els.append(element(n, f, t, (x, y), inf, rot, org)); x += sw; row = max(row, sh)
    # flame sprites at the bottom-right of the sheet (4 sprites side by side), planes use explicit UVs
    sx0, sy0 = 0, S - FH - 1
    for k, sp in enumerate(SPRITES): im.paste(sp, (sx0 + k * (FW + 1), sy0), sp)
    for n, cx, cy, cz, w, h, kind, yaw in FL:
        u0 = sx0 + kind * (FW + 1)
        for q, (fa, fb) in enumerate((((cx - w / 2, cy, cz), (cx + w / 2, cy + h, cz)), ((cx, cy, cz - w / 2), (cx, cy + h, cz + w / 2)))):
            e = element('%s_%d' % (n, q), fa, fb, (0, 0), 0)
            e['box_uv'] = False
            uv = [u0, sy0, u0 + FW, sy0 + FH]
            faces = ('north', 'south') if q == 0 else ('east', 'west')
            for k2 in ('north', 'east', 'south', 'west', 'up', 'down'):
                e['faces'][k2] = {'uv': uv, 'texture': 0} if k2 in faces else {'uv': [0, 0, 0, 0], 'texture': None}
            els.append(e)
    buf = io.BytesIO(); im.save(buf, 'PNG')
    return {'meta': {'format_version': '4.10', 'model_format': 'free', 'box_uv': True}, 'name': name, 'resolution': {'width': S, 'height': S}, 'elements': els, 'outliner': [e['uuid'] for e in els],
            'textures': [{'path': '', 'name': name + '.png', 'id': '0', 'width': S, 'height': S, 'uv_width': S, 'uv_height': S, 'render_mode': 'default', 'visible': True, 'internal': True, 'saved': False,
                          'uuid': str(uuid.uuid4()), 'source': 'data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode()}]}, im
if __name__ == '__main__':
    out = os.path.join(HERE, '..', 'gacha')
    for st in ('card', 'idle', 'combat'):
        for nm, arm in (('bare', False), ('armour', True)):
            n = 'ember_v31_%s_%s' % (nm, st); m, sheet = build(n, arm, POSES[st])
            json.dump(m, open(os.path.join(out, n + '.bbmodel'), 'w')); sheet.save(os.path.join(out, n + '_sheet.png')); print(n, len(m['elements']), 'elements')
