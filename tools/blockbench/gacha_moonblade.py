"""6.11.1: the Moonblade (Moonblade Fencer's weapon) as a Blockbench cube model: 12 cubes (72 quads), a 8x8 colour palette texture, a glowing fuller. Written as a .bbmodel by this script (rule 15 fallback, reported so);
checked by opening it in Blockbench with gacha_shot.js. Run: python3 tools/blockbench/gacha_moonblade.py"""
import base64, io, json, os, uuid
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__))
PAL = [(214, 222, 238), (150, 170, 214), (236, 196, 90), (92, 62, 40), (120, 220, 255), (70, 76, 98), (250, 250, 255), (40, 30, 60)]
# name, from, to, palette index
CUBES = [('pommel', (-1.5, -3, -1.5), (1.5, -1, 1.5), 2), ('grip', (-1, -1, -1), (1, 5, 1), 3), ('grip_wrap', (-1.15, 0, -1.15), (1.15, 1, 1.15), 5), ('grip_wrap2', (-1.15, 2, -1.15), (1.15, 3, 1.15), 5),
         ('guard', (-4, 5, -1), (4, 6.5, 1), 0), ('horn_l', (-5.5, 6.5, -1), (-3.5, 8.5, 1), 6), ('horn_r', (3.5, 6.5, -1), (5.5, 8.5, 1), 6), ('gem', (-0.8, 5.2, -1.3), (0.8, 6.3, 1.3), 4),
         ('blade_base', (-1.7, 6.5, -0.6), (1.7, 18, 0.6), 0), ('blade_mid', (-1.45, 18, -0.5), (1.45, 26, 0.5), 1), ('blade_tip', (-1.0, 26, -0.4), (1.0, 29, 0.4), 1), ('blade_point', (-0.5, 29, -0.3), (0.5, 31, 0.3), 6),
         ('fuller', (-0.4, 7, -0.7), (0.4, 25.5, 0.7), 4)]
im = Image.new('RGBA', (8, 8), (0, 0, 0, 0))
for i, c in enumerate(PAL):
    for y in range(8): im.putpixel((i, y), c + (255,))
buf = io.BytesIO(); im.save(buf, 'PNG')
els = []
for n, f, t, ci in CUBES:
    uv = [ci, 0, ci + 1, 1]
    els.append({'name': n, 'box_uv': False, 'rescale': False, 'locked': False, 'from': list(f), 'to': list(t), 'autouv': 0, 'color': 0, 'origin': [0, 0, 0], 'type': 'cube', 'uuid': str(uuid.uuid4()),
                'faces': {k: {'uv': uv, 'texture': 0} for k in ('north', 'east', 'south', 'west', 'up', 'down')}})
model = {'meta': {'format_version': '4.10', 'model_format': 'free', 'box_uv': False}, 'name': 'moonblade', 'resolution': {'width': 8, 'height': 8}, 'elements': els, 'outliner': [e['uuid'] for e in els],
         'textures': [{'path': '', 'name': 'moonblade.png', 'id': '0', 'width': 8, 'height': 8, 'uv_width': 8, 'uv_height': 8, 'render_mode': 'default', 'visible': True, 'internal': True, 'saved': False,
                       'uuid': str(uuid.uuid4()), 'source': 'data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode()}]}
os.makedirs(os.path.join(HERE, 'gacha'), exist_ok=True)
json.dump(model, open(os.path.join(HERE, 'gacha', 'moonblade.bbmodel'), 'w'))
print('wrote moonblade:', len(els), 'cubes,', len(els) * 6, 'quads')
