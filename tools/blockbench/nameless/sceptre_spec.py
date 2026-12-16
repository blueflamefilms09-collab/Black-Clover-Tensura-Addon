"""Hollow Sovereign's Sceptre: ONE box list (cm-like units, y up, FRONT = -z) used by the Blender build (tools/blender/nameless_sceptre.py)
and by the Blockbench body preview (stage1_blockout_v4.py), so both show the same sceptre. Pure python, no bpy."""
# (name, part, material, (x0, y0, z0), (x1, y1, z1))
def boxes():
    B = []
    add = lambda n, p, m, a, b: B.append((n, p, m, a, b))
    add('shaft', 'shaft', 'iron', (-4, 0, -4), (4, 176, 4)); add('grip', 'grip', 'bone_d', (-5, 56, -5), (5, 104, 5))
    for i, y in enumerate((18, 52, 108, 150)): add('ring%d' % i, 'rings', 'gold', (-6, y, -6), (6, y + 5, 6))
    add('foot', 'foot', 'gold', (-5.5, -10, -5.5), (5.5, 0, 5.5)); add('collar', 'collar', 'gold', (-9, 172, -9), (9, 184, 9))
    add('jaw', 'skull', 'bone_d', (-14, 184, -13), (14, 196, 12)); add('teeth', 'teeth', 'tooth', (-12, 188, -14.2), (12, 194.5, -13))
    add('cranium', 'skull', 'bone', (-20, 196, -17), (20, 236, 16)); add('brow', 'skull', 'bone_d', (-20.6, 222, -19), (20.6, 228, -15))
    add('socket_l', 'face', 'void', (5, 206, -17.8), (16, 221, -16)); add('socket_r', 'face', 'void', (-16, 206, -17.8), (-5, 221, -16))
    add('eye_l', 'eyes', 'red', (8, 209, -18.4), (14, 216, -17.6)); add('eye_r', 'eyes', 'red', (-14, 209, -18.4), (-8, 216, -17.6))
    add('nose', 'face', 'void', (-2.5, 200, -17.8), (2.5, 207, -16))
    for s, n in ((1, 'l'), (-1, 'r')):
        for i, (x, y) in enumerate(((20, 222), (25, 226), (29.5, 233), (32.5, 242), (34, 252))):
            a, b = (x - 4.5, x + 4.5) if s > 0 else (-x - 4.5, -x + 4.5)
            add('horn_%s%d' % (n, i), 'horns', 'bone', (a, y, -5 + i * .4), (b, y + 10, 4 - i * .3))
    add('crown_band', 'crown', 'gold', (-21, 232, -18), (21, 238, 17))
    for i, (x, z, h) in enumerate(((0, -17, 14), (-10, -17, 9), (10, -17, 9), (-21, 0, 9), (21, 0, 9), (0, 16, 10), (-10, 16, 8), (10, 16, 8))):
        add('crown_sp%d' % i, 'crown', 'gold', (x - 2.5, 238, z - 2.5), (x + 2.5, 238 + h, z + 2.5))
    for i, (x, z) in enumerate(((11, 11), (-11, 11), (11, -11), (-11, -11))): add('prong%d' % i, 'prongs', 'bone_d', (x - 1.4, 238, z - 1.4), (x + 1.4, 264, z + 1.4))
    return B
GEM = dict(center=(0, 280, 0), r=10)
COLORS = {'iron': (58, 54, 68), 'bone': (214, 206, 178), 'bone_d': (150, 142, 120), 'tooth': (236, 230, 210), 'gold': (176, 148, 80), 'void': (14, 10, 22), 'red': (240, 58, 74), 'violet': (170, 90, 255)}
