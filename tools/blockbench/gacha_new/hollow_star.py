"""Sovereign of Hollow Stars (SUR mage): starry-void black robe, galaxy chest, white iridescent flowing cloak, long silver hair, half-veiled face, crown of orbiting dead stars,
constellation rings, small black hole in the raised hand. Player cubes + extra cubes on one 256x256 sheet (skin top-left 64x64).
.bbmodel is WRITTEN BY THIS SCRIPT (rule-15 fallback), not hand-modelled in the Blockbench app. The Blender master of the prop is tools/blender/gacha_hollow_star_prop.py.
Run: python3 tools/blockbench/gacha_new/hollow_star.py"""
import json, math, os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from cinder_sage import build256, A, combo
from gacha_characters import hsh, mixc

INK, INK_D, VIO, VIO_D, NEB = (20, 14, 46), (10, 7, 28), (104, 60, 200), (56, 34, 120), (70, 46, 150)
SILV, WHITE, LAV, GOLD, CYAN = (226, 228, 244), (236, 232, 248), (186, 170, 240), (222, 192, 112), (170, 220, 245)
E = lambda n, f, t, c, inf=0, rot=None, org=None, pat=None, trim=None, hang=0: (n, f, t, c, pat, trim, hang, inf, rot, org)

def cosmos(seed, dens=0.02, top=INK, bot=NEB):
    """starry-void cloth: smooth deep-indigo to violet gradient, soft nebula sheen, only a few bright star pixels"""
    def p(f, i, j, fw, fh):
        if f in ('top', 'bottom'): return None
        g = j / max(1, fh - 1)
        n = 0.5 + 0.5 * math.sin((i * 0.5 + j * 0.3) * 0.6 + seed)
        c = mixc(top, bot, min(1.0, 0.15 + 0.55 * g + 0.25 * n * g))
        if hsh(i, j, seed) < dens: return (250, 245, 255)
        if hsh(i, j, seed + 7) < dens * 0.3: return GOLD
        return c
    return p

def holo(seed, dens=0.02):
    """translucent white-violet iridescent cloth: smooth white to lavender gradient, soft diagonal sheen, rare pale sparkle"""
    def p(f, i, j, fw, fh):
        if f in ('top', 'bottom'): return None
        g = j / max(1, fh - 1)
        c = mixc(WHITE, LAV, 0.1 + 0.55 * g)
        if (i + j + seed) % 6 == 0: c = mixc(c, (255, 255, 255), 0.45)
        if hsh(i, j, seed + 3) < dens: c = CYAN
        return c
    return p

def strand(seed, dark=0.0):
    """silver hair: vertical strand streaks with a soft top-to-bottom shade, lavender glints"""
    def p(f, i, j, fw, fh):
        if f == 'bottom': return None
        h = hsh(i, 0, seed)
        c = (206, 208, 232) if h < 0.35 else ((140, 144, 184) if h < 0.7 else (250, 250, 255))
        c = mixc(c, LAV, 0.18 * j / max(1, fh))
        if hsh(i, j, seed + 9) < 0.04: c = (255, 255, 255)
        return c
    return p

def galaxy(f, i, j, fw, fh):
    """hollow chest: swirl of violet/blue with a bright core and stars"""
    if f not in ('front',): return INK_D
    cx, cy = (fw - 1) / 2, (fh - 1) / 2; dx, dy = i - cx, j - cy; r = math.hypot(dx, dy) + 0.01
    a = math.atan2(dy, dx) + r * 0.7
    n = 0.5 + 0.5 * math.sin(3 * a)
    c = mixc((14, 8, 56), (140, 80, 235), (n ** 1.5) * max(0, 1 - r / (fw / 2 + 1.5)) + 0.15)
    if r < 0.9: c = (255, 236, 255)
    elif r < 1.8: c = mixc(c, (220, 190, 255), 0.5)
    if hsh(i, j, 77) < 0.07 and r > 1.8: c = (255, 255, 255)
    return c

def vortex(f, i, j, fw, fh):
    """black-hole swirl: purple-black spiral arms around a dark eye"""
    cx, cy = (fw - 1) / 2, (fh - 1) / 2; dx, dy = i - cx, j - cy; r = math.hypot(dx, dy) + 0.01
    a = math.atan2(dy, dx) + r * 1.1
    n = 0.5 + 0.5 * math.sin(3 * a)
    return mixc((6, 2, 18), (150, 70, 235), n * min(1, r / 2.6))

def stars(col, p=0.08, seed=3):
    return lambda f, i, j, fw, fh: col if f in ('front', 'back', 'left', 'right') and hsh(i, j, seed) < p else None

def ring(name, cx, cy, cz, r, n, plane, th, col, w=1.1, trim=None, beads=None):
    """closed ring of n cubes in one plane ('h' = xz, rotate about Y; 'z' = xy, rotate about Z); every segment is a single-axis rotation"""
    out = []
    L = 2 * r * math.sin(math.pi / n) + 0.5
    for k in range(n):
        a = math.tau * k / n; px, pq = r * math.cos(a), r * math.sin(a); tx, tq = -math.sin(a), math.cos(a)
        if plane == 'h':
            x, y, z = cx + px, cy, cz + pq; rot = (0, math.degrees(math.atan2(-tq, tx)), 0)
        else:
            x, y, z = cx + px, cy + pq, cz; rot = (0, 0, math.degrees(math.atan2(tq, tx)))
        out.append(E('%s%d' % (name, k), (x - L / 2, y - w / 2, z - th / 2), (x + L / 2, y + w / 2, z + th / 2), col, 0, rot, (x, y, z), None, trim))
        if beads and k % beads == 0:
            out.append(E('%s_bead%d' % (name, k), (x - 0.9, y - 0.9, z - 0.9), (x + 0.9, y + 0.9, z + 0.9), (255, 250, 255), 0, None, None, None, CYAN))
    return out

def tress(name, xc, hw, y0, rz, z, seed, col=SILV):
    """one hanging lock of hair pivoting at the nape (y 30); rz fans it outward"""
    return E(name, (xc - hw, y0, z), (xc + hw, 30, z + 1.2), col, 0, (0, 0, rz), (xc, 30, z), strand(seed), (170, 172, 210), 5)

def streamer(name, x, y_top, y_bot, z, rz, seed):
    """thin ribbon of cloth hanging from a wrist/elbow point, angled outward"""
    return E(name, (x - 1.5, y_bot, z - 0.6), (x + 1.5, y_top, z + 0.6), WHITE, 0, (0, 0, rz), (x, y_top, z), holo(seed), LAV, 6)

GLOW = ('bh_', 'crown_core', 'chest_void', 'deadstar', 'halo_bead', 'orbit_bead', 'charm')

def hollow_star():
    pal = (INK, INK_D, SILV, SILV, (196, 150, 255))
    skin = A.skin('sur', 1, out='hollow_star_tmp', pal=pal, hood=False, acc=GOLD)
    try: os.remove(os.path.join(A.BASE, 'entity', 'gacha', 'hollow_star_tmp.png'))   # A.skin saves into the assets; remove the scratch copy
    except OSError: pass
    # face (8x8 at 8,8): dark lash line, two glowing violet eyes, pale skin, dark veil rows below (the veil cube hides rows 5-7)
    SK = (232, 214, 224)
    for j in range(3, 8):
        for i in range(8): skin.putpixel((8 + i, 8 + j), SK + (255,))
    for i in (1, 2, 5, 6): skin.putpixel((8 + i, 8 + 3), (40, 26, 90, 255))
    for i in (1, 2, 5, 6): skin.putpixel((8 + i, 8 + 4), (190, 120, 255, 255))
    for i in (2, 5): skin.putpixel((8 + i, 8 + 4), (255, 240, 255, 255))
    for j in (5, 6, 7):
        for i in range(8): skin.putpixel((8 + i, 8 + j), (30, 20, 70, 255))
    H = (-15.5, 33.8, -0.5)     # black hole centre, above the raised right palm
    HC, HR = (0, 29, 6.4), 10.5  # halo: large circle behind the head
    x = [
        # --- hair: long silver fall fanned into separate locks, side locks, drifting wisps
        tress('hair_c', 0, 2.8, 2, 0, 4.4, 1), tress('hair_l1', 4.3, 2.2, 5, 7, 4.9, 22), tress('hair_r1', -4.3, 2.2, 5, -7, 4.9, 23),
        tress('hair_l2', 7.2, 1.8, 9, 15, 5.4, 24), tress('hair_r2', -7.2, 1.8, 10, -15, 5.4, 25),
        tress('hair_l3', 9.6, 1.5, 15, 26, 5.9, 26, (210, 206, 238)), tress('hair_r3', -9.6, 1.5, 14, -26, 5.9, 27, (210, 206, 238)),
        E('hair_cap', (-4.5, 28, -4.5), (4.5, 32.6, 4.5), SILV, 0, None, None, strand(2), None),
        E('lock_l', (4.3, 12, -3.4), (5.6, 28, -1.6), SILV, 0, None, None, strand(3), (190, 192, 218), 4),
        E('lock_r', (-5.6, 10, -3.4), (-4.3, 28, -1.6), SILV, 0, None, None, strand(4), (190, 192, 218), 4),
        E('hair_wisp_l', (4.5, 4, 1.5), (7.5, 26, 3.5), SILV, 0, (0, 0, -14), (5, 26, 2), strand(16), (190, 192, 218), 6),
        E('hair_wisp_r', (-7.5, 3, 1.5), (-4.5, 27, 3.5), SILV, 0, (0, 0, 16), (-5, 27, 2), strand(16), (190, 192, 218), 6),
        E('veil', (-4.5, 24, -4.5), (4.5, 27, -4.2), INK_D, 0, None, None, stars((230, 226, 255), 0.1, 21), SILV),
        E('earring_l', (4.3, 24.2, -0.7), (5.1, 26.6, 0.1), GOLD),
        # --- crown: silver circlet with spikes, big halo behind the head, dead stars of mixed size on the halo
        E('circlet', (-4.7, 32.4, -4.7), (4.7, 33.4, 4.7), SILV, 0, None, None, None, (150, 150, 190)),
        *[E('spike%d' % k, (sx - 0.5, 33.4, -4.6), (sx + 0.5, 33.4 + h, -3.6), SILV) for k, (sx, h) in enumerate(((-3.6, 2), (-1.8, 3), (0, 4.5), (1.8, 3), (3.6, 2)))],
        E('crown_core', (-0.9, 36.4, -4.6), (0.9, 38.2, -3.4), (220, 200, 255), 0, (0, 0, 45), (0, 37.3, -4)),
        *ring('halo', HC[0], HC[1], HC[2], HR, 16, 'z', 0.8, SILV, 1.0, None, 8),
        *ring('halo_in', HC[0], HC[1], HC[2] - 0.2, HR - 1.8, 14, 'z', 0.5, (170, 160, 235), 0.5),
        *[E('deadstar%d' % k, (HR * math.cos(math.radians(a)) - s, HC[1] + HR * math.sin(math.radians(a)) - s, HC[2] - s), (HR * math.cos(math.radians(a)) + s, HC[1] + HR * math.sin(math.radians(a)) + s, HC[2] + s),
            col, 0, (0, 0, 45 * (k % 2)), (HR * math.cos(math.radians(a)), HC[1] + HR * math.sin(math.radians(a)), HC[2]), stars((255, 255, 255), 0.2, 30 + k), (110, 108, 150))
            for k, (a, s, col) in enumerate(((22, 0.7, (150, 150, 176)), (45, 1.2, (190, 190, 212)), (68, 0.8, (120, 118, 150)), (90, 1.6, (214, 214, 232)), (112, 0.9, (150, 150, 176)), (135, 1.3, (176, 176, 204)), (158, 0.7, (120, 118, 150))))],
        # --- robe: dark starry inner robe, big galaxy chest, collar, long skirt
        E('robe_body', (-4.4, 12, -2.4), (4.4, 24.2, 2.4), INK, 0, None, None, cosmos(1, 0.02), SILV),
        E('chest_void', (-3.6, 13.6, -2.75), (3.6, 23.0, -2.35), INK_D, 0, None, None, galaxy, SILV),
        E('chest_frame_t', (-4.0, 22.8, -2.85), (4.0, 23.8, -2.4), SILV), E('chest_frame_b', (-4.0, 12.8, -2.85), (4.0, 13.8, -2.4), SILV),
        E('chest_frame_l', (3.4, 13, -2.85), (4.2, 23.5, -2.4), SILV), E('chest_frame_r', (-4.2, 13, -2.85), (-3.4, 23.5, -2.4), SILV),
        E('collar', (-4.6, 23.6, -2.7), (4.6, 25.4, 2.7), INK_D, 0, None, None, stars(SILV, 0.08, 40), SILV),
        E('skirt_f', (-4.8, 5, -3.4), (4.8, 13, -2.6), INK, 0, None, None, cosmos(2, 0.03), SILV, 3),
        E('skirt_l', (3.4, 4, -3), (8.8, 13, 3), INK, 0, (0, 0, -8), (3.4, 13, 0), cosmos(3, 0.03), SILV, 4),
        E('skirt_r', (-8.8, 4, -3), (-3.4, 13, 3), INK, 0, (0, 0, 8), (-3.4, 13, 0), cosmos(4, 0.03), SILV, 4),
        E('skirt_b', (-5, 4, 2.4), (5, 13, 3.6), INK_D, 0, None, None, cosmos(5, 0.03), SILV, 4),
        E('sash', (-4.8, 11.4, -2.7), (4.8, 13, 2.7), SILV, 0, None, None, None, GOLD),
        E('sash_star', (-1.3, 10.4, -3.1), (1.3, 13.4, -2.8), GOLD),
        # --- cloak: dark indigo underside behind, white-violet iridescent outer cloth; wings and sleeves splayed outward
        E('mantle_l', (4.2, 22.6, -3.4), (8.2, 25.6, 3.6), WHITE, 0, (0, 0, -6), (4.2, 24, 0), holo(1), SILV, 1),
        E('mantle_r', (-8.2, 22.6, -3.4), (-4.2, 25.6, 3.6), WHITE, 0, (0, 0, 6), (-4.2, 24, 0), holo(2), SILV, 1),
        E('cloak_back', (-6.5, 2, 3.0), (6.5, 25, 4.0), INK, 0, (2, 0, 0), (0, 25, 3.6), cosmos(8, 0.025, INK, VIO_D), LAV, 6),
        E('cloak_tail_l', (1, 0, 3.6), (9.5, 18, 4.6), VIO_D, 0, (0, 0, -9), (1, 18, 4.0), cosmos(9, 0.02, INK, NEB), LAV, 7),
        E('cloak_tail_r', (-9.5, 0, 3.6), (-1, 19, 4.6), VIO_D, 0, (0, 0, 11), (-1, 19, 4.0), cosmos(10, 0.02, INK, NEB), LAV, 7),
        E('cloak_front_l', (6.4, 8, -3.2), (8.4, 24, -2.6), WHITE, 0, (0, 0, -4), (6.4, 24, -3), holo(5), SILV, 5),
        E('cloak_front_r', (-8.4, 8, -3.2), (-6.4, 24, -2.6), WHITE, 0, (0, 0, 5), (-6.4, 24, -3), holo(6), SILV, 5),
        # left (open) arm: draped sleeve wings under the arm, then trailing ribbons from the wrist
        E('sleeve_l1', (4.5, 14, -1.2), (21, 25, 1.2), WHITE, 0, (0, 0, 10), (4.5, 24, 0), holo(7), LAV, 5),
        E('sleeve_l2', (4.5, 8, -1.0), (17, 19, 1.0), LAV, 0, (0, 0, -18), (4.5, 22, 0), holo(8), SILV, 6),
        streamer('rib_l1', 17.5, 24, 8, -1.2, 22, 31), streamer('rib_l2', 16, 24, 4, 1.0, 8, 32), streamer('rib_l3', 19, 23, 10, 0, 40, 33),
        # right (raised) arm: sleeve wing under the lifted arm, ribbons trailing from the elbow and wrist
        E('sleeve_r1', (-21, 15, -1.2), (-4.5, 25, 1.2), WHITE, 0, (0, 0, -35), (-4.5, 23, 0), holo(9), LAV, 5),
        E('sleeve_r2', (-17, 9, -1.0), (-4.5, 20, 1.0), LAV, 0, (0, 0, 10), (-4.5, 22, 0), holo(10), SILV, 6),
        streamer('rib_r1', -14.5, 29, 12, -1.2, -20, 34), streamer('rib_r2', -12.5, 26, 8, 1.2, -8, 35), streamer('rib_r3', -16.5, 28, 15, 0, -36, 36),
        E('shoulder_l', (3.6, 23.4, -3), (8.6, 25.4, 3), INK, 0, (0, 0, 10), (4, 24, 0), stars(SILV, 0.1, 50), SILV),
        E('shoulder_r', (-8.6, 23.4, -3), (-3.6, 25.4, 3), INK, 0, (0, 0, -10), (-4, 24, 0), stars(SILV, 0.1, 51), SILV),
        # --- chains and hanging star charms
        E('chain_a', (-5, 17, -3.0), (5, 17.4, -2.8), SILV, 0, (0, 0, 32), (0, 17, -2.9)),
        E('chain_hang', (-0.3, 3, -3.7), (0.3, 12, -3.4), SILV), E('chain_hang_l', (2.7, 5, -3.7), (3.1, 12, -3.4), SILV), E('chain_hang_r', (-3.1, 6, -3.7), (-2.7, 12, -3.4), SILV),
        E('charm_a', (-1.1, 1.8, -4.0), (1.1, 3.6, -3.4), GOLD, 0, (0, 0, 45), (0, 2.7, -3.7)), E('charm_b', (2.1, 4.0, -4.0), (3.7, 5.6, -3.4), SILV, 0, (0, 0, 45), (2.9, 4.8, -3.7)),
        E('charm_c', (-3.7, 5.0, -4.0), (-2.1, 6.6, -3.4), SILV, 0, (0, 0, 45), (-2.9, 5.8, -3.7)),
        # --- legs: tall dark boots with silver trim
        E('leg_r', (-4.2, 0, -2.2), (0, 12, 2.2), INK_D, 0.15, None, None, cosmos(6, 0.02), SILV),
        E('leg_l', (0, 0, -2.2), (4.2, 12, 2.2), INK_D, 0.15, None, None, cosmos(7, 0.02), SILV),
        E('boot_r', (-4.5, 0, -2.5), (-0.1, 6, 2.6), INK_D, 0.4, None, None, lambda f, i, j, fw, fh: SILV if (f == 'front' and i == fw // 2) or j == 0 else None, SILV),
        E('boot_l', (0.1, 0, -2.5), (4.5, 6, 2.6), INK_D, 0.4, None, None, lambda f, i, j, fw, fh: SILV if (f == 'front' and i == fw // 2) or j == 0 else None, SILV),
        E('toe_r', (-4.4, 0, -4.2), (-0.2, 1.8, -2.4), INK_D, 0, None, None, None, SILV), E('toe_l', (0.2, 0, -4.2), (4.4, 1.8, -2.4), INK_D, 0, None, None, None, SILV),
        # --- one tight orbit ring around the hips (hugs the robe)
        *ring('orbit', 0, 15, 0, 10.5, 14, 'h', 0.9, SILV, 0.8, None, 7),
        # --- black hole above the raised right palm: swirling purple-black core, violet and white accretion disc, lens ring
        E('bh_core', (H[0] - 2.2, H[1] - 2.2, H[2] - 2.2), (H[0] + 2.2, H[1] + 2.2, H[2] + 2.2), (20, 8, 50), 0, None, None, vortex, (150, 90, 240)),
        *ring('bh_disc', H[0], H[1], H[2], 4.6, 10, 'h', 1.4, (150, 90, 235), 1.0, (240, 230, 255)),
        *ring('bh_lens', H[0], H[1], H[2], 3.4, 8, 'z', 0.7, (210, 200, 250), 0.7),
        E('bh_spark_a', (H[0] - 0.4, H[1] + 4.8, H[2] - 0.4), (H[0] + 0.4, H[1] + 6.4, H[2] + 0.4), (255, 255, 255)),
        E('sleeve_cuff_r', (-8.4, 12, -2.4), (-3.6, 15, 2.4), WHITE, 0, None, None, holo(11), SILV),
    ]
    model, im = build256('hollow_star', skin, x)
    for e in model['elements']:   # arms: right (character) raised up and out to hold the black hole, left opened wide; z rotations only
        if e['name'] in ('right_arm', 'right_sleeve', 'sleeve_cuff_r'): e['rotation'] = [0, 0, -125]; e['origin'] = [-6, 22, 0]
        if e['name'] in ('left_arm', 'left_sleeve'): e['rotation'] = [0, 0, 100]; e['origin'] = [6, 22, 0]
    # emissive layer: copy the glowing cubes' texture regions to a second sheet and add a slightly inflated emissive twin of each
    import copy, uuid
    from PIL import Image
    glow = Image.new('RGBA', im.size, (0, 0, 0, 0)); twins = []
    for e in model['elements']:
        if not e['name'].startswith(GLOW): continue
        w, h, d = (int(round(e['to'][k] - e['from'][k])) for k in range(3)); u, v = e['uv_offset']
        box = (u, v, u + 2 * (w + d), v + d + h); glow.paste(im.crop(box), box)
        t = copy.deepcopy(e); t['name'] += '_glow'; t['uuid'] = str(uuid.uuid4()); t['inflate'] = e.get('inflate', 0) + 0.06
        for f in t['faces'].values(): f['texture'] = 1
        twins.append(t)
    model['elements'] += twins; model['outliner'] += [t['uuid'] for t in twins]
    import base64, io
    buf = io.BytesIO(); glow.save(buf, 'PNG')
    model['textures'].append({'path': '', 'name': 'hollow_star_glow.png', 'id': '1', 'width': im.size[0], 'height': im.size[1], 'uv_width': im.size[0], 'uv_height': im.size[1], 'render_mode': 'emissive', 'visible': True,
                              'internal': True, 'saved': False, 'uuid': str(uuid.uuid4()), 'source': 'data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode()})
    return model, im

if __name__ == '__main__':
    out = os.path.join(HERE, '..', 'gacha'); os.makedirs(out, exist_ok=True)
    model, sheet = hollow_star()
    json.dump(model, open(os.path.join(out, 'hollow_star.bbmodel'), 'w')); sheet.save(os.path.join(out, 'hollow_star_sheet.png'))
    print('wrote hollow_star', len(model['elements']), 'cubes')
    pass
