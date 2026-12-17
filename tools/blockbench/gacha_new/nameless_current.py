"""Showcase of the CURRENT Nameless/Lich boss look: vanilla skeleton model layout + src/main/resources/.../dungeon_lich.png (game scales it 1.5x). Writes tools/blockbench/gacha/nameless_current.bbmodel."""
import base64, io, json, os, sys, uuid
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, '..'))
from gacha_characters import element
tex = Image.open(os.path.join(HERE, '../../../src/main/resources/assets/anime_multiverse/textures/entity/dungeon_lich.png')).convert('RGBA')
def mir(e): e['mirror_uv'] = True; return e
els = [element('head', (-4, 24, -4), (4, 32, 4), (0, 0)), element('body', (-4, 12, -2), (4, 24, 2), (16, 16)),
       element('arm_r', (-6, 12, -1), (-4, 24, 1), (40, 16)), mir(element('arm_l', (4, 12, -1), (6, 24, 1), (40, 16))),
       element('leg_r', (-4, 0, -1), (-2, 12, 1), (0, 16)), mir(element('leg_l', (2, 0, -1), (4, 12, 1), (0, 16)))]
buf = io.BytesIO(); tex.save(buf, 'PNG')
m = {'meta': {'format_version': '4.10', 'model_format': 'free', 'box_uv': True}, 'name': 'nameless_current', 'resolution': {'width': 64, 'height': 32}, 'elements': els, 'outliner': [e['uuid'] for e in els],
     'textures': [{'path': '', 'name': 'l.png', 'id': '0', 'width': 64, 'height': 32, 'uv_width': 64, 'uv_height': 32, 'render_mode': 'default', 'visible': True, 'internal': True, 'saved': False, 'uuid': str(uuid.uuid4()), 'source': 'data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode()}]}
json.dump(m, open(os.path.join(HERE, '..', 'gacha', 'nameless_current.bbmodel'), 'w'))
