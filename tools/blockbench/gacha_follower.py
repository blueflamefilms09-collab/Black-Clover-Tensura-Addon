"""6.11.1: writes a follower skin as a Blockbench project (tools/blockbench/gacha/<skin>.bbmodel): the standard Minecraft player cubes (box UV, 64x64, classic 4-wide arms) with the skin embedded, so the model is opened, judged and edited in Blockbench.
The file is written by this script (rule 15: a script that writes a .bbmodel is a fallback, reported as such); the look is checked by opening it in Blockbench (web.blockbench.net) with tools/blockbench/gacha_shot.py. Run: python3 tools/blockbench/gacha_follower.py sr_0"""
import base64, json, os, sys, uuid
HERE = os.path.dirname(os.path.abspath(__file__))
SK = os.path.join(HERE, '..', '..', 'src', 'main', 'resources', 'assets', 'anime_multiverse', 'textures', 'entity', 'gacha')
CUBES = [  # name, from, to, uv, inflate
    ('head', (-4, 24, -4), (4, 32, 4), (0, 0), 0), ('hat', (-4, 24, -4), (4, 32, 4), (32, 0), 0.5),
    ('body', (-4, 12, -2), (4, 24, 2), (16, 16), 0), ('jacket', (-4, 12, -2), (4, 24, 2), (16, 32), 0.25),
    ('right_arm', (-8, 12, -2), (-4, 24, 2), (40, 16), 0), ('right_sleeve', (-8, 12, -2), (-4, 24, 2), (40, 32), 0.25),
    ('left_arm', (4, 12, -2), (8, 24, 2), (32, 48), 0), ('left_sleeve', (4, 12, -2), (8, 24, 2), (48, 48), 0.25),
    ('right_leg', (-4, 0, -2), (0, 12, 2), (0, 16), 0), ('right_pants', (-4, 0, -2), (0, 12, 2), (0, 32), 0.25),
    ('left_leg', (0, 0, -2), (4, 12, 2), (16, 48), 0), ('left_pants', (0, 0, -2), (4, 12, 2), (0, 48), 0.25)]

def build(skin):
    png = open(os.path.join(SK, skin + '.png'), 'rb').read()
    tex_id = str(uuid.uuid4())
    els = []
    for n, f, t, uv, inf in CUBES:
        els.append({'name': n, 'box_uv': True, 'rescale': False, 'locked': False, 'from': list(f), 'to': list(t), 'autouv': 0, 'color': 0, 'origin': [0, 0, 0], 'uv_offset': list(uv),
                    'inflate': inf, 'type': 'cube', 'uuid': str(uuid.uuid4()),
                    'faces': {k: {'uv': [0, 0, 0, 0], 'texture': 0} for k in ('north', 'east', 'south', 'west', 'up', 'down')}})
    return {'meta': {'format_version': '4.10', 'model_format': 'free', 'box_uv': True}, 'name': skin, 'model_identifier': '', 'visible_box': [1, 1, 0], 'variable_placeholders': '',
            'resolution': {'width': 64, 'height': 64}, 'elements': els, 'outliner': [e['uuid'] for e in els],
            'textures': [{'path': '', 'name': skin + '.png', 'folder': '', 'namespace': '', 'id': '0', 'width': 64, 'height': 64, 'uv_width': 64, 'uv_height': 64, 'particle': False, 'render_mode': 'default',
                          'render_sides': 'auto', 'frame_time': 1, 'frame_order_type': 'loop', 'frame_order': '', 'frame_interpolate': False, 'visible': True, 'internal': True, 'saved': False,
                          'uuid': tex_id, 'source': 'data:image/png;base64,' + base64.b64encode(png).decode()}]}

if __name__ == '__main__':
    out = os.path.join(HERE, 'gacha'); os.makedirs(out, exist_ok=True)
    for s in sys.argv[1:]:
        json.dump(build(s), open(os.path.join(out, s + '.bbmodel'), 'w')); print('wrote', s)
