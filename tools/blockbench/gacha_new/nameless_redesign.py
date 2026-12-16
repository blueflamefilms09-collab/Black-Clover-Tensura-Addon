"""PROPOSAL (not wired): Nameless, the Lich - redesign. Hooded tattered robe, bone face with violet eyes, broken gold crown, ribcage under an open robe, long bone hands, cube stand-in staff (final staff = Blender prop, see design.md).
Writes tools/blockbench/gacha/nameless_redesign.bbmodel. Rule 15 fallback: written by script, previews rendered in real (web) Blockbench."""
import base64, io, json, os, sys, uuid, zlib
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, '..'))
from gacha_characters import paint_cube, hsh, element
S = 256
BONE, BONE_D, BONE_L = (214, 206, 180), (150, 142, 120), (240, 234, 214)
ROBE, ROBE_D, ROBE_L = (58, 34, 100), (30, 16, 58), (96, 60, 150)
GOLD, GOLD_L, GOLD_D = (214, 170, 70), (250, 224, 130), (130, 96, 36)
VIO, VIO_L, VIO_D = (170, 90, 255), (232, 200, 255), (96, 40, 190)
solid = lambda c: (lambda f, i, j, fw, fh: c)
def skull(f, i, j, fw, fh):
    if f == 'front':
        k = min(i, fw - 1 - i)
        if j in (3, 4) and k in (1, 2): return (10, 4, 24) if not (j == 3 and k == 2) else VIO_L
        if j == 4 and k == 2: return VIO
        if j == 5 and k == 3 and False: return BONE_D
        if j == 5 and i in (fw // 2 - 1, fw // 2): return BONE_D       # nose hole
        if j >= 6 and i % 2 == 0: return BONE_D                          # teeth lines
        if j == 6: return BONE_L if i % 2 else BONE_D
    return BONE_L if hsh(i, j, 3) > .85 else (BONE_D if hsh(i, j, 4) > .9 else BONE)
def hood(f, i, j, fw, fh):
    if f == 'front' and j < 2: return ROBE_D
    return ROBE_L if (i + j * 2) % 7 == 0 else (ROBE if (i + j) % 4 else ROBE_D)
def robe(f, i, j, fw, fh):
    if j > fh - 5 and hsh(i, j, 9) < .3 * (j - fh + 6): return 'CUT'
    if i % 4 == 0: return ROBE_D
    if f == 'front' and (i == 0 or i == fw - 1): return GOLD
    if j == fh - 6 and f in ('front', 'back') : return GOLD_D
    return ROBE_L if (i * 3 + j) % 9 == 0 else (ROBE if i % 4 != 2 else ROBE_D)
def ribs(f, i, j, fw, fh):
    if f == 'front':
        if i == fw // 2: return BONE_L                   # sternum
        return BONE if j % 3 == 0 else (10, 4, 24)
    return ROBE_D
def trim(f, i, j, fw, fh): return GOLD_L if (i + j) % 3 == 0 else GOLD
def gem(f, i, j, fw, fh): return VIO_L if (i + j) % 2 == 0 else VIO
def bone(f, i, j, fw, fh): return BONE_D if j % 4 == 3 else (BONE_L if i == 0 else BONE)
def dark(f, i, j, fw, fh): return ROBE_D
E = lambda *a, **k: (a, k)
P = []
def add(n, f, t, c, pat=None, rot=None, org=None, hang=0, inf=0): P.append((n, f, t, c, pat, rot, org, hang, inf))
def mir(n, x0, x1, y0, y1, z0, z1, c, pat=None, rot=None, org=None):
    add(n + '_l', (x0, y0, z0), (x1, y1, z1), c, pat, rot, org)
    add(n + '_r', (-x1, y0, z0), (-x0, y1, z1), c, pat, None if rot is None else (rot[0], -rot[1], -rot[2]), None if org is None else (-org[0], org[1], org[2]))
# --- body: 10 tall legs hidden in robe, tall slim lich (total ~40 px incl. crown)
add('skull', (-4, 28, -4), (4, 36, 4), BONE, skull)
add('jaw', (-3, 27, -3.6), (3, 28.6, 3), BONE_D, bone)
add('hood_back', (-5.2, 26, 3.4), (5.2, 38, 5.4), ROBE, hood)               # hood is an open shell: back, two cheeks, brow, so the skull stays visible
add('hood_cheek_l', (4.2, 26, -5), (5.4, 38, 3.6), ROBE, hood)
add('hood_cheek_r', (-5.4, 26, -5), (-4.2, 38, 3.6), ROBE, hood)
add('hood_brow', (-5.4, 35.6, -5.6), (5.4, 38, 3.6), ROBE_D, hood)
add('hood_brow_trim', (-5.5, 35.2, -5.8), (5.5, 35.9, -4.6), GOLD, trim)
add('hood_peak', (-3, 37, -3), (3, 41, 3), ROBE_D, hood, rot=(-14, 0, 0), org=(0, 38, 0))
add('hood_trim', (-5.2, 27, -5.6), (5.2, 28.2, 5.4), GOLD, trim)
# floating crown: broken gold ring + five spikes above the hood
add('crown_ring', (-5.6, 40, -5.6), (5.6, 41.4, 5.6), GOLD, trim)
for k, (x, z, h, rz) in enumerate(((0, -5, 5, 0), (-4.6, -3, 4, 10), (4.6, -3, 5.5, -8), (-4.4, 3, 3.5, 14), (4.4, 4, 4.5, -12), (0, 5, 3, 0))):
    add('crown_spike%d' % k, (x - .8, 41.4, z - .8), (x + .8, 41.4 + h, z + .8), GOLD_L, trim, rot=(0, 0, rz), org=(x, 41.4, z))
add('crown_gem', (-1, 41.6, -5.9), (1, 43.6, -5.1), VIO, gem)
add('torso', (-4, 14, -2.4), (4, 28, 2.4), ROBE, robe)
add('ribcage', (-2.8, 17, -2.7), (2.8, 26, -2.2), (10, 4, 24), ribs)
add('spine_glow', (-.8, 13, -2.0), (.8, 27, -1.2), VIO, gem)
add('collar', (-5.4, 25.6, -3.2), (5.4, 28.2, 3.2), ROBE_D, robe)
add('sash', (-4.4, 14, -2.8), (4.4, 16, 2.8), GOLD, trim)
add('sash_tail', (-1.1, 6, -3.2), (1.1, 15, -2.6), GOLD_D, trim)
add('gown', (-6, 0, -4), (6, 14.5, 4), ROBE, robe, hang=0)
add('gown_back', (-6.4, 0, 3.4), (6.4, 13, 5.2), ROBE_D, robe)
add('gown_front_l', (0.2, 0, -4.8), (5.8, 11, -3.9), ROBE_L, robe)
add('gown_front_r', (-5.8, 0, -4.8), (-0.2, 9, -3.9), ROBE, robe)
# floating shoulders: gold-rimmed shoulder blades, bone only (no flesh)
mir('pauldron', 3.8, 8.6, 24.6, 28.6, -3.2, 3.2, ROBE_D, robe)
mir('pauldron_rim', 3.6, 8.8, 28.6, 29.6, -3.4, 3.4, GOLD, trim)
mir('pauldron_spike', 6.4, 7.8, 29.6, 34, -1, 1, GOLD_L, trim, (0, 0, -10), (7, 29.6, 0))
# arms: RIGHT (viewer left) holds staff forward-up, LEFT hand open, palm up, with a violet flame orb above it
mir('sleeve_up', 4.2, 8, 17, 25, -1.9, 1.9, ROBE, robe)
add('arm_r_fore', (-9, 16, -9), (-6.4, 23, -5.6), ROBE, robe, rot=(-38, 0, 0), org=(-7.7, 22, -6))
add('hand_r', (-8.9, 15, -11.6), (-6.7, 17.4, -8.6), BONE, bone, rot=(-38, 0, 0), org=(-7.8, 16, -10))
add('arm_l_fore', (6.4, 15, -8), (9, 21, -5), ROBE, robe, rot=(-80, 0, 0), org=(7.7, 20, -6))
add('hand_l', (6.6, 18.5, -12), (8.8, 19.7, -8), BONE, bone, rot=(0, 0, 0))
for k, dx in enumerate((-.9, -.3, .3, .9)):
    add('finger_l%d' % k, (7.7 + dx - .3, 18.7, -15 + abs(dx) * 1.5), (7.7 + dx + .3, 19.6, -12), BONE_L, bone)
for k, dx in enumerate((-.9, -.3, .3, .9)):
    add('finger_r%d' % k, (-7.8 + dx - .3, 15.2, -13.4 - abs(dx)), (-7.8 + dx + .3, 17, -11.4), BONE_L, bone)
add('flame_orb', (6.4, 21, -15), (9, 23.6, -12.4), VIO, gem, rot=(0, 45, 0), org=(7.7, 22.3, -13.7))
add('flame_core', (7.1, 21.8, -14.3), (8.3, 23, -13.1), VIO_L, gem, rot=(0, 45, 0), org=(7.7, 22.3, -13.7))
for k, (x, y, z) in enumerate(((7, 24.5, -14.6), (8.5, 25.8, -12.6), (6.5, 26.8, -13.5), (8.6, 28, -14.6))):
    add('ember%d' % k, (x - .5, y, z - .5), (x + .5, y + 1, z + .5), VIO_L, gem, rot=(30 * k, 30, 0), org=(x, y, z))
# staff stand-in held in the right hand (final = Blender prop): shaft + skull-crown head + hovering violet gem
add('staff_shaft', (-8.4, 0, -11), (-7.2, 36, -9.8), (44, 28, 64), robe, rot=(0, 0, 0))
add('staff_band0', (-8.7, 14, -11.3), (-6.9, 15.2, -9.5), GOLD, trim)
add('staff_band1', (-8.7, 26, -11.3), (-6.9, 27.2, -9.5), GOLD, trim)
add('staff_head', (-9.4, 36, -11.8), (-6.2, 40, -9), BONE, skull)
for k, (x, z) in enumerate(((-9.9, -11.8), (-5.7, -11.8), (-9.9, -9), (-5.7, -9))):
    add('staff_horn%d' % k, (x - .5, 39.5, z - .5), (x + .5, 44.5, z + .5), BONE_L, bone, rot=(0, 0, 14 if x < -8 else -14), org=(x, 39.5, z))
add('staff_gem', (-8.9, 41, -11.2), (-6.7, 43.4, -9), VIO, gem, rot=(0, 45, 0), org=(-7.8, 42, -10))
add('staff_gem_core', (-8.3, 41.7, -10.6), (-7.3, 42.7, -9.6), VIO_L, gem, rot=(0, 45, 0), org=(-7.8, 42, -10))
# soul wisps floating around the robe hem
for k, (x, y, z) in enumerate(((-9, 6, 6), (9, 8, 5), (-7, 11, -8), (10, 3, -5), (0, 2, 9), (-10, 14, 0))):
    add('wisp%d' % k, (x - .8, y, z - .8), (x + .8, y + 2.2, z + .8), VIO_L if k % 2 else VIO, gem, rot=(15 * k, 20 * k, 0), org=(x, y + 1, z))

def build(name='nameless_redesign'):
    im = Image.new('RGBA', (S, S), (0, 0, 0, 0)); x = y = row = 0; els = []
    for n, f, t, c, pat, rot, org, hang, inf in P:
        w, h, d = (max(1, int(round(t[i] - f[i]))) for i in (0, 1, 2))
        sw, sh = 2 * (w + d), d + h
        if x + sw > S: x, y, row = 0, y + row, 0
        assert y + sh <= S, 'sheet full at ' + n
        paint_cube(im, x, y, w, h, d, c, pat, None, hang, zlib.crc32(n.encode()) % 97)
        els.append(element(n, f, t, (x, y), inf, rot, org)); x += sw; row = max(row, sh)
    buf = io.BytesIO(); im.save(buf, 'PNG')
    return {'meta': {'format_version': '4.10', 'model_format': 'free', 'box_uv': True}, 'name': name, 'resolution': {'width': S, 'height': S}, 'elements': els, 'outliner': [e['uuid'] for e in els],
            'textures': [{'path': '', 'name': name + '.png', 'id': '0', 'width': S, 'height': S, 'uv_width': S, 'uv_height': S, 'render_mode': 'default', 'visible': True, 'internal': True, 'saved': False,
                          'uuid': str(uuid.uuid4()), 'source': 'data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode()}]}, im
if __name__ == '__main__':
    out = os.path.join(HERE, '..', 'gacha'); m, sheet = build()
    json.dump(m, open(os.path.join(out, 'nameless_redesign.bbmodel'), 'w')); sheet.save(os.path.join(out, 'nameless_redesign_sheet.png')); print(len(m['elements']), 'cubes')
