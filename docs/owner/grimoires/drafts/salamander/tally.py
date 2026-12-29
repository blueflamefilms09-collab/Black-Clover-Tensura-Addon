import json,collections,re,sys
for f in ('firecast_dragon','firecast_dragon_lod1','firecast_dragon_lod2','firecast_salamander_lod1'):
    c=collections.Counter()
    for b in json.load(open(f'out/{f}.geo.json'))['minecraft:geometry'][0]['bones']:
        c[re.sub(r'\d+|_[LR]$','',b['name'])]+=sum(len(q['uv']) for q in b.get('cubes',[]))
    print(f,dict(c))
