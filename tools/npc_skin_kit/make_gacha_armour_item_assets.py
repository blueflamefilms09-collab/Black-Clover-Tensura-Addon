"""Icons (16x16), item models and lang lines for the 28 follower armour items (gachaarmour/GachaArmourItems). Run from the repo root: python3 tools/npc_skin_kit/make_gacha_armour_item_assets.py
Icons are pixel silhouettes (helmet / chestplate / leggings / boots) painted in each set's own colours; lang names and descriptions are merged into en_us.json (append only)."""
import json, os
from PIL import Image
RES = 'src/main/resources/assets/anime_multiverse/'
# set -> (display name, description, base, dark, light, accent)
SETS = {
 'cinder_regalia': ('Cinder Regalia', 'The ash-red regalia of an archmage of embers, banded in gold.', (168, 28, 28), (92, 14, 18), (232, 96, 60), (240, 192, 96)),
 'frost_hunter': ('Frost Hunter Gear', 'White furs and pale steel for a hunter of the frozen north.', (214, 222, 236), (120, 140, 170), (250, 252, 255), (96, 156, 214)),
 'starweaver_vestments': ('Starweaver Vestments', 'Deep violet vestments and a pointed hat, embroidered with hollow stars.', (62, 38, 132), (28, 16, 76), (130, 100, 210), (232, 200, 100)),
 'bastion_plate': ('Bastion Plate', 'Gold-trimmed stone plate with tower pauldrons, for the last bulwark.', (140, 140, 140), (82, 82, 86), (200, 200, 204), (226, 176, 56)),
 'crimson_king': ('Crimson King Regalia', 'A dark crimson king set with a gold crown and mantle.', (120, 14, 40), (56, 0, 24), (190, 60, 80), (232, 184, 80)),
 'imperial_veil': ('Imperial Veil Robes', 'Cream and rose imperial robes with fitted sleeves and rounded shoulder plates.', (226, 214, 160), (176, 150, 96), (252, 240, 200), (220, 124, 150)),
 'fenrir_bindings': ('Fenrir Bindings', 'Light cuffs and braces, the broken bonds of a chained wolf.', (40, 44, 78), (20, 22, 44), (96, 106, 150), (226, 176, 70)),
}
T = {
 'hood': ["................", "....########....", "...##########...", "..############..", "..############..", "..###......###..", "..##........##..", "..##........##..", "................", "................", "................", "................", "................", "................", "................", "................"],
 'chest': ["................", "..####....####..", ".######..######.", ".##############.", ".##############.", ".###.######.###.", ".###.######.###.", ".###.######.###.", "..##.######.##..", "..##.######.##..", ".....######.....", ".....######.....", ".....######.....", "................", "................", "................"],
 'leggings': ["................", "..############..", "..############..", "..############..", "..###......###..", "..###......###..", "..###......###..", "..###......###..", "..###......###..", "..###......###..", "..###......###..", "..###......###..", "..###......###..", "................", "................", "................"],
 'boots': ["................", "................", "................", "................", "................", "................", "...###....###...", "...###....###...", "...###....###...", "...###....###...", "..####....####..", ".#####....#####.", ".#####....#####.", "................", "................", "................"],
}
def icon(kind, base, dark, light, acc):
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); px = img.load(); g = T[kind]
    for y in range(16):
        for x in range(16):
            if g[y][x] != '#': continue
            edge = any(not (0 <= x + dx < 16 and 0 <= y + dy < 16) or g[y + dy][x + dx] != '#' for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            c = dark if edge else (light if (x + y) % 5 == 0 else base)
            if y in (6, 7) and kind == 'chest' and 5 <= x <= 10: c = acc
            if kind == 'hood' and y == 2 and 4 <= x <= 11: c = acc
            if kind == 'leggings' and y == 3: c = acc
            if kind == 'boots' and y == 10: c = acc
            px[x, y] = (*c, 255)
    return img
lang_add = []
for sid, (name, desc, base, dark, light, acc) in SETS.items():
    for kind, suffix, title in (('hood', '_hood', 'Helm'), ('chest', '', 'Chestplate'), ('leggings', '_leggings', 'Leggings'), ('boots', '_boots', 'Boots')):
        pid = sid + suffix
        icon(kind, base, dark, light, acc).save(RES + 'textures/item/%s.png' % pid)
        json.dump({'parent': 'minecraft:item/generated', 'textures': {'layer0': 'anime_multiverse:item/' + pid}}, open(RES + 'models/item/%s.json' % pid, 'w'), indent=2)
        lang_add.append(('item.anime_multiverse.' + pid, '%s %s' % (name, title)))
    lang_add.append(('item.anime_multiverse.%s.desc' % sid, desc))
p = RES + 'lang/en_us.json'; s = open(p).read(); d = json.loads(s)
add = [(k, v) for k, v in lang_add if k not in d]
k = s.rstrip().rindex('}')
body = s[:k].rstrip()
s2 = body + ',\n' + ',\n'.join('  %s: %s' % (json.dumps(a), json.dumps(b)) for a, b in add) + '\n}\n'
json.loads(s2); open(p, 'w').write(s2); print('lang +%d' % len(add))
