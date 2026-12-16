"""Composite each NPC's base skin (+3D hair) with its Blender weapon render at the SAME scale (12 px per unit) so the owner can check the weapon is not too big. Run after tools/blender/gacha_art1_mc.py. Out: docs/owner/art/npc_designs/<id>/weapon_inhand.png"""
import os, sys, json
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
from PIL import Image
from skin_render import skin_quads, geo_quads, draw
ROOT = os.path.abspath(os.path.join(HERE, '..', '..')); OUT = os.path.join(ROOT, 'tools', 'blender', 'out')
SLIM = {'gale_lancer', 'aurora_maid', 'void_fletcher', 'war_doll'}
for cid in ('stonehide', 'cinder_sage', 'gale_lancer', 'aurora_maid', 'void_fletcher', 'war_doll', 'clockwork', 'dawnbreaker'):
    mp = os.path.join(OUT, 'hold_%s.json' % cid)
    if not os.path.exists(mp): continue
    d = os.path.join(ROOT, 'docs', 'owner', 'art', 'npc_designs', cid)
    q = skin_quads(Image.open(os.path.join(d, 'base_skin.png')), cid in SLIM)
    g = os.path.join(d, 'base_hair.geo.json')
    if os.path.exists(g): q += geo_quads(g, Image.open(os.path.join(d, 'base_hair.png')))
    W, H, S = 720, 900, 12; npc = draw(q, 0, 4, S, size=(W / S, H / S), center=(0, 22, 0)).convert('RGBA')
    for it in json.load(open(mp)):
        w = Image.open(it['path']).convert('RGBA'); hx = W // 2 + (-1 if it['side'] == 'l' else 1) * 6 * S; hy = int(H / 2 - (13 - 22) * S)
        npc.alpha_composite(w, (hx - W // 2, hy - H // 2)) if False else npc.paste(w, (hx - W // 2, hy - H // 2), w)
    npc.convert('RGB').save(os.path.join(d, 'weapon_inhand.png')); print('wrote', cid)
