"""ART-2: how the follower weapons and armour sets are obtained. Run from the repo root: python3 tools/gen_gacha_gear_recipes_drops.py   (idempotent)
RECIPES: 35 shapeless crafting recipes (data/anime_multiverse/recipe/<id>.json), at most 9 ingredients each, made of boss trophies (tag anime_multiverse:boss_trophies), netherite and one item of the set's theme.
DROPS: rows appended to existing boss tables (data/anime_multiverse/boss_drops/<boss>.json, the drop framework docs/bosses/boss_drops.md): each of seven bosses pays one weapon (6%) and the four pieces of one set
(4% each) on top of its trophy and coins; the framework keeps its caps (max 6 stacks a kill, first-kill ledger per player, config chanceScale). The boss-to-gear pairing is a judgement call: move a line below to change it."""
import json, os
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..'))
DATA = os.path.join(ROOT, 'src', 'main', 'resources', 'data', 'anime_multiverse')
# set id, weapon id, theme ingredient, boss that drops them
GEAR = [
    ('cinder_regalia', 'emberwake_staff', 'minecraft:blaze_rod', 'escanor'),
    ('frost_hunter', 'rimefang_dagger', 'minecraft:blue_ice', 'rhya'),
    ('starweaver_vestments', 'starless_orrery', 'minecraft:amethyst_shard', 'merlin'),
    ('bastion_plate', 'bastion_aegis', 'minecraft:iron_block', 'diane'),
    ('crimson_king', 'sanguine_regalia', 'minecraft:redstone_block', 'meliodas'),
    ('imperial_veil', 'veilbow', 'minecraft:pink_petals', 'vanica'),
    ('fenrir_bindings', 'brokenbond', 'minecraft:chain', 'ban'),
]
TROPHY = {'tag': 'anime_multiverse:boss_trophies'}
NETHERITE = {'item': 'minecraft:netherite_ingot'}
# piece suffix -> (trophies, netherite ingots) ; the weapon: 4 trophies, 2 netherite, a nether star
PIECES = {'_hood': (3, 1), '': (6, 2), '_leggings': (5, 2), '_boots': (3, 1)}

def write(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, 'w', newline='\n').write(json.dumps(obj, indent=2) + '\n')

def recipe(result, ingredients):
    assert len(ingredients) <= 9
    write(os.path.join(DATA, 'recipe', result + '.json'), {'type': 'minecraft:crafting_shapeless', 'category': 'equipment', 'ingredients': ingredients, 'result': {'id': 'anime_multiverse:' + result, 'count': 1}})

def row(item, chance):
    return {'item': 'anime_multiverse:' + item, 'chance': chance, 'min': 1, 'max': 1, 'first_kill_only': False, 'killer_only': True}

for sid, wid, theme, boss in GEAR:
    th = {'item': theme}
    for suf, (t, n) in PIECES.items():
        recipe(sid + suf, [TROPHY] * t + [NETHERITE] * n + [th])
    recipe(wid, [TROPHY] * 4 + [NETHERITE] * 2 + [th, {'item': 'minecraft:nether_star'}])
    p = os.path.join(DATA, 'boss_drops', boss + '.json')
    t = json.load(open(p))
    have = {r['item'] for r in t['drops']}
    add = [row(wid, 0.06)] + [row(sid + suf, 0.04) for suf in PIECES]
    t['drops'] += [r for r in add if r['item'] not in have]
    assert len(t['drops']) <= 12 and 1 <= t.get('max_stacks', 6) <= 16
    write(p, t)
print('recipes', len(GEAR) * 5, 'drop tables', len(GEAR))
