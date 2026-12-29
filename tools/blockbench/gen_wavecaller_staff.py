"""The Wavecaller Staff: a trident-headed caster's staff, a real 3D item model (vanilla block-model cubes, built for Blockbench's java_block codec) plus its 32x32 painted texture.
Materials follow the Wavecaller Adept's armour: navy shaft, gold fittings, coral grip wrap, teal gem; each material is ONE tone ramp, faces take a tone by direction (top lightest, bottom darkest).
Written by this script (rule 15 fallback: the cubes are listed here, then opened in Blockbench with item_batch.js to judge them). Run: python3 tools/blockbench/gen_wavecaller_staff.py"""
import json, os
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); RES = os.path.join(HERE, '..', '..', 'src', 'main', 'resources', 'assets', 'anime_multiverse')
RAMPS = {'navy': [(14, 24, 60), (22, 40, 86), (32, 56, 112), (46, 76, 140)], 'gold': [(110, 70, 24), (190, 130, 40), (244, 200, 90), (255, 240, 170)],
         'coral': [(150, 62, 50), (191, 44, 11), (244, 99, 53), (255, 134, 96)], 'teal': [(20, 84, 110), (30, 120, 150), (60, 176, 200), (150, 228, 240)]}
ROW = {m: i for i, m in enumerate(RAMPS)}
TONE = {'up': 3, 'north': 2, 'east': 1, 'south': 1, 'west': 0, 'down': 0}
# (name, from, to, material)   upright staff around x=8; every cube is then turned 45 degrees about z so it hangs diagonally in the hand like a sword
CUBES = [
    ('shaft', (7.2, -5, 7.2), (8.8, 17, 8.8), 'navy'),
    ('pommel', (6.7, -6.5, 6.7), (9.3, -4.5, 9.3), 'gold'),
    ('pommel_gem', (7.3, -8, 7.3), (8.7, -6.5, 8.7), 'teal'),
    ('grip_wrap', (6.9, 0.5, 6.9), (9.1, 6.5, 9.1), 'coral'),
    ('grip_band_low', (6.6, 0, 6.6), (9.4, 0.8, 9.4), 'gold'),
    ('grip_band_high', (6.6, 6.2, 6.6), (9.4, 7.0, 9.4), 'gold'),
    ('collar', (6.4, 15.0, 6.4), (9.6, 16.6, 9.6), 'gold'),
    ('crossbar', (4.9, 16.6, 7.1), (11.1, 17.8, 8.9), 'gold'),
    ('tine_mid', (7.35, 17.8, 7.35), (8.65, 25.0, 8.65), 'gold'),
    ('tip_mid', (7.7, 25.0, 7.7), (8.3, 26.6, 8.3), 'gold'),
    ('tine_l', (4.9, 17.8, 7.3), (6.1, 24.0, 8.7), 'gold'),
    ('tine_r', (9.9, 17.8, 7.3), (11.1, 24.0, 8.7), 'gold'),
    ('tip_l', (5.25, 24.0, 7.7), (5.85, 25.6, 8.3), 'gold'),
    ('tip_r', (10.15, 24.0, 7.7), (10.75, 25.6, 8.3), 'gold'),
    ('barb_l', (6.1, 22.0, 7.5), (7.0, 23.0, 8.5), 'gold'),
    ('barb_r', (9.0, 22.0, 7.5), (9.9, 23.0, 8.5), 'gold'),
    ('wave_gem', (7.5, 18.4, 6.7), (8.5, 20.2, 7.4), 'teal'),
    ('wave_gem_back', (7.5, 18.4, 8.6), (8.5, 20.2, 9.3), 'teal'),
]
tex = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
for m, r in ROW.items():
    for t, c in enumerate(RAMPS[m]):
        for x in range(4):
            for y in range(4): tex.putpixel((t * 4 + x, r * 4 + y), c + (255,))
els = []
for n, f, t, m in CUBES:
    faces = {}
    for d, tone in TONE.items():
        x0, y0 = tone * 4 + 1, ROW[m] * 4 + 1
        faces[d] = {'uv': [x0 / 2, y0 / 2, (x0 + 2) / 2, (y0 + 2) / 2], 'texture': '#0'}
    els.append({'name': n, 'from': list(f), 'to': list(t), 'rotation': {'angle': -45, 'axis': 'z', 'origin': [8, 8, 8]}, 'faces': faces})
model = {'texture_size': [32, 32], 'textures': {'0': 'anime_multiverse:item/wavecaller_staff', 'particle': 'anime_multiverse:item/wavecaller_staff'}, 'elements': els, 'gui_light': 'front',
         'display': {'thirdperson_righthand': {'rotation': [0, -90, 55], 'translation': [0, 4, 0.5], 'scale': [0.85, 0.85, 0.85]}, 'thirdperson_lefthand': {'rotation': [0, 90, -55], 'translation': [0, 4, 0.5], 'scale': [0.85, 0.85, 0.85]},
                     'firstperson_righthand': {'rotation': [0, -90, 25], 'translation': [1.13, 3.2, 1.13], 'scale': [0.68, 0.68, 0.68]}, 'firstperson_lefthand': {'rotation': [0, 90, -25], 'translation': [1.13, 3.2, 1.13], 'scale': [0.68, 0.68, 0.68]},
                     'gui': {'rotation': [0, 0, 0], 'translation': [0, 0, 0], 'scale': [0.62, 0.62, 0.62]}, 'ground': {'translation': [0, 2, 0], 'scale': [0.5, 0.5, 0.5]}, 'fixed': {'rotation': [0, 180, 0], 'scale': [0.62, 0.62, 0.62]}}}
os.makedirs(os.path.join(RES, 'models', 'item'), exist_ok=True); os.makedirs(os.path.join(RES, 'textures', 'item'), exist_ok=True)
json.dump(model, open(os.path.join(RES, 'models', 'item', 'wavecaller_staff.json'), 'w'), indent=1)
tex.save(os.path.join(RES, 'textures', 'item', 'wavecaller_staff.png')); print('wrote', len(els), 'cubes')
