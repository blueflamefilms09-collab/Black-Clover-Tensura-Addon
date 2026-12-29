"""Exports an approved follower .bbmodel + its 128x128 sheet into the game files (gacha_models/<name>.json + textures/entity/gacha/<name>.png).
Usage: python3 tools/blockbench/export_game_model.py <bbmodel name without ext> <game name>   e.g.  tidecaller10 wavecaller
The JSON keeps Blockbench coordinates (y up, feet at 0); the client loader (client/gacha/CubeModelLoader) converts them to a vanilla humanoid model."""
import json, os, shutil, sys
HERE = os.path.dirname(os.path.abspath(__file__)); RES = os.path.join(HERE, '..', '..', 'src', 'main', 'resources', 'assets', 'anime_multiverse')
BONE = {'head': 'head', 'body': 'body', 'jacket': 'body', 'right_arm': 'right_arm', 'right_sleeve': 'right_arm', 'left_arm': 'left_arm', 'left_sleeve': 'left_arm',
        'right_leg': 'right_leg', 'right_pants': 'right_leg', 'left_leg': 'left_leg', 'left_pants': 'left_leg'}
def bone(n):
    if n in BONE: return BONE[n]
    if n.endswith('_r') or '_r1' in n or '_r2' in n:
        side = 'right'
    elif n.endswith('_l') or '_l1' in n or '_l2' in n:
        side = 'left'
    else: side = ''
    if any(k in n for k in ('brim', 'crown', 'cone')): return 'head'
    if any(k in n for k in ('inner', 'chest', 'tabard')): return 'body'
    if any(k in n for k in ('sleeve', 'wing')): return side + '_arm'
    if any(k in n for k in ('skirt', 'leg', 'boot')): return side + '_leg'
    raise SystemExit('no bone for ' + n)
src, name = sys.argv[1], sys.argv[2]
m = json.load(open(os.path.join(HERE, 'gacha', src + '.bbmodel')))
cubes = [{'name': e['name'], 'bone': bone(e['name']), 'uv': e['uv_offset'], 'from': e['from'], 'to': e['to'], 'inflate': e['inflate'], 'rotation': e.get('rotation'), 'origin': e['origin']} for e in m['elements']]
os.makedirs(os.path.join(RES, 'gacha_models'), exist_ok=True)
json.dump({'texture_size': [128, 128], 'cubes': cubes}, open(os.path.join(RES, 'gacha_models', name + '.json'), 'w'), indent=1)
shutil.copy(os.path.join(HERE, 'gacha', src + '_sheet.png'), os.path.join(RES, 'textures', 'entity', 'gacha', name + '.png'))
print('exported', len(cubes), 'cubes ->', name)
