"""The white Demon-Dweller Sword, the swords that come out of the slits, and broken ground. Built and baked in Blender through spell_lib: python -W ignore models.py out
Swords lie along +z (blade forward), their width along y, the hand at z 0."""
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
from spell_lib import *
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['white'] = ramp('8C8A92 B4B2B8 D6D4D6 EEECE8 FBFAF4 FFFFFF')
R['silver'] = ramp('5A5A66 7E7E8A A2A2AC C2C2CA DCDCE0')
R['bone'] = ramp('6E6248 9E9070 C8BC9A E8DEC0 FFF8E0')
R['steel'] = ramp('161B26 2A3342 445064 66748A 94A2B6 C8D2DE')
R['iron'] = ramp('0E1016 1C2028 2E343E 454D5A 626C7A')
R['edge'] = ramp('8C9AAE B8C4D2 DEE6EE FFFFFF')
R['hide'] = ramp('140C0A 28180F 3E2616 583820 74502E')
R['wine'] = ramp('1E060A 3A0C12 5A141C 7C2028 A03A3C')
R['brass'] = ramp('1C1406 40300E 6E5418 9C7A26 C8A440')
R['turf'] = ramp('24380F 38541A 4E7224 669032 84AE48')
R['soil'] = ramp('20130A 38220F 523418 6C4722 866034 A07C4C')

def tip(b, z, w, t, mat, steps=((.80, 3), (.52, 2.6), (.24, 2.2))):
    for k, l in steps: box(b, 0, -w * k / 2, z + l / 2, t, w * k, l, mat, art='plate'); z += l

# Licht's white Demon-Dweller: deep fuller, five gold cross notches, straight bar guard with gold ends
model('sword_dweller_white'); b = bone('root', -1, 0, 0, 0)
box(b, 0, -4.1, 20.5, 1.4, 8.2, 41, 'white', art='plate')
box(b, 0, -1.1, 20, 1.8, 2.2, 37, 'silver')
for z in (7, 14.5, 22, 29.5, 37): box(b, 0, -2.0, z, 2.2, 4.0, 1.3, 'gold'); box(b, 0, -.65, z, 2.3, 1.3, 4.0, 'gold')
tip(b, 41, 8.2, 1.4, 'white', ((.84, 2.6), (.58, 2.2), (.30, 2), (.12, 1.4)))
box(b, 0, -8, -.9, 3.0, 16, 2.4, 'white', art='plate')
for s in (1, -1): box(b, 0, s * 8.6 - .9, -.8, 3.6, 1.8, 3.8, 'gold', art='plate')
box(b, 0, -1.7, -.8, 3.8, 3.4, 3.0, 'gold', art='gem')
box(b, 0, -1.3, -8.4, 2.6, 2.6, 13, 'bone', art='bands')
box(b, 0, -2.1, -16.3, 4.0, 4.2, 3, 'gold', art='plate')

# the plain swordsman's sword: bare steel, a nicked edge, leather grip
R['plain'] = ramp('4C5866 6E7C8B 93A1AF B4C0CA CFD8DF')
model('sword_steel'); b = bone('root', -1, 0, 0, 0)
box(b, 0, -2.9, 17.5, 1.2, 5.8, 35, 'plain', art='chip'); box(b, 0, -.7, 14, 1.5, 1.4, 27, 'iron')
box(b, 0, 2.7, 17.5, .8, .9, 35, 'edge'); box(b, 0, -3.6, 17.5, .8, .9, 35, 'edge'); tip(b, 35, 6.4, 1.1, 'edge', ((.78, 2.4), (.50, 2.2), (.22, 2)))
box(b, 0, -7, -.6, 2.6, 14, 2.2, 'iron', art='plate')
for s in (1, -1): box(b, 0, s * 7.4 - .9, -.2, 3.0, 1.8, 3.4, 'steel', art='plate')
box(b, 0, -1.2, -7, 2.4, 2.4, 11, 'hide', art='bands'); box(b, 0, -2, -14, 3.8, 4, 3, 'steel', art='plate')

# five blades of five hands, for Sword Summoning
model('sword_call_long'); b = bone('root', -1, 0, 0, 0)               # knight's sword
box(b, 0, -2.6, 16, 1.2, 5.2, 30, 'steel', art='plate'); box(b, 0, -.7, 13, 1.7, 1.4, 23, 'iron'); tip(b, 31, 5.2, 1.2, 'edge')
box(b, 0, -7, 0, 2.4, 14, 2, 'brass', art='plate'); box(b, 0, -1.1, -5, 2.0, 2.2, 8, 'hide', art='bands'); box(b, 0, -1.8, -10, 3, 3.6, 2.6, 'brass')
model('sword_call_great'); b = bone('root', -1, 0, 0, 0)              # broad, chipped, nearly black
box(b, 0, -5, 17, 1.8, 10, 32, 'iron', art='chip'); box(b, 0, 4.4, 17, 1.2, 1.2, 32, 'edge'); box(b, 0, -5.6, 17, 1.2, 1.2, 32, 'edge')
for z, h in ((34.5, 8.4), (37, 5.4), (39, 2.4)): box(b, 0, 5 - h, z, 1.8, h, 2.6, 'iron', art='chip')
box(b, 0, -8, 0, 3, 16, 3, 'iron', art='plate'); box(b, 0, -1.3, -7, 2.4, 2.6, 12, 'wine', art='bands'); box(b, 0, -2, -14, 3.6, 4, 3, 'iron')
model('sword_call_thorn'); b = bone('root', -1, 0, 0, 0)              # a needle with a cup
box(b, 0, -1.1, 19, 1.4, 2.2, 36, 'edge', art='plate'); tip(b, 37, 2.2, 1.2, 'edge', ((.6, 3), (.3, 2.4)))
box(b, 0, -3.2, 0, 6.4, 6.4, 2, 'brass', art='plate'); box(b, 0, -5.4, -1.6, 1.4, 10.8, 1.3, 'brass'); box(b, 0, -1, -6, 1.8, 2, 8, 'iron', art='bands'); box(b, 0, -1.5, -11, 2.6, 3, 2.4, 'brass')
model('sword_call_saber'); b = bone('root', -1, 0, 0, 0)              # curved, a single edge
for k, (z, u) in enumerate(((1, 0), (8, .3), (15, 1.0), (22, 2.2), (29, 4.0))): box(b, 0, -2.4 + u, z + 3.6, 1.2, 4.6 - .3 * k, 7.6, 'steel', art='plate'); box(b, 0, -3.1 + u, z + 3.6, .9, 1, 7.4, 'edge')
box(b, 0, 2.8, 37.6, 1, 2.6, 3, 'edge'); box(b, 0, -4, 0, 3.4, 8, 1.6, 'brass', art='plate'); box(b, 0, -1.2, -5.4, 2.2, 2.4, 9, 'wine', art='bands'); box(b, 0, -1.6, -11, 2.8, 3.2, 2.2, 'brass')
model('sword_call_leaf'); b = bone('root', -1, 0, 0, 0)               # short, leaf shaped, old bronze guard
for z, w, l in ((3, 4.4, 5), (8, 5.6, 6), (14, 7.2, 7), (20.5, 6.0, 6)): box(b, 0, -w / 2, z + l / 2 - 1, 1.4, w, l, 'steel', art='plate')
tip(b, 25.5, 6, 1.3, 'edge'); box(b, 0, -.6, 13, 2.0, 1.2, 24, 'brass'); box(b, 0, -4.6, 0, 3, 9.2, 2.4, 'brass', art='plate'); box(b, 0, -1.2, -4.6, 2.2, 2.4, 7, 'hide', art='bands'); box(b, 0, -2.4, -9, 3.4, 4.8, 2, 'brass')

# three more, the worst of the lot: snapped off and rusty, bitten and hooked, an old white one with worn gold
R['rust'] = ramp('26110A 48200F 703619 95572C B07C4C')
model('sword_call_snapped'); b = bone('root', -1, 0, 0, 0)
for z, l, y, w in ((4, 6, -4.4, 8.8), (10, 6, -4.4, 8.2), (15.5, 5, -4.4, 6.6), (19.5, 3, -4.0, 4.2), (22, 2, -3.4, 2.2)): box(b, 0, y, z, 1.6, w, l, 'rust' if z in (10, 19.5) else 'iron', art='chip')
box(b, 0, -.7, 9, 2.0, 1.4, 15, 'rust'); box(b, 0, -7, 0, 2.8, 10.5, 2.4, 'rust', art='plate'); box(b, 0, -1.2, -6, 2.4, 2.4, 10, 'hide', art='bands'); box(b, 0, -1.9, -12.2, 3.6, 3.8, 2.6, 'rust')
model('sword_call_hooked'); b = bone('root', -1, 0, 0, 0)
box(b, 0, -2, 6, 1.4, 4, 11, 'iron', art='chip'); box(b, 0, -2, 15.5, 1.4, 5, 8, 'plain', art='chip'); box(b, 0, -1.6, 23, 1.4, 7.4, 7, 'plain', art='chip'); box(b, 0, .6, 29, 1.4, 6.8, 5, 'iron', art='chip'); box(b, 0, 3.6, 32.6, 1.2, 4.4, 2.4, 'edge'); box(b, 0, -2.6, 21, .9, .9, 10, 'edge')
box(b, 0, -3.4, 0, 3, 6.8, 2, 'rust', art='plate'); box(b, 0, -1.2, -6, 2.2, 2.4, 10, 'wine', art='bands'); box(b, 0, -3, -12, 2.8, 4.2, 2.4, 'iron')
model('sword_call_gilt'); b = bone('root', -1, 0, 0, 0)
box(b, 0, -3.2, 7, 1.3, 6.4, 13, 'white', art='chip'); box(b, 0, -3.2, 17, 1.3, 5.2, 7, 'white', art='chip'); box(b, 0, -3.2, 26, 1.3, 6.4, 11, 'white', art='chip'); tip(b, 31.5, 6.0, 1.2, 'white', ((.8, 3), (.5, 2.6), (.2, 2)))
box(b, 0, -.6, 8, 1.7, 1.2, 14, 'gold'); box(b, 0, -.6, 23, 1.7, 1.2, 6, 'gold')
box(b, 0, -5.6, 0, 2.8, 11.2, 2.4, 'gold', art='plate')
for s in (1, -1): box(b, 0, s * 6.2 - .9, 1.6, 2.4, 1.8, 4, 'gold', art='plate')
box(b, 0, -1.2, -6, 2.2, 2.4, 10, 'bone', art='bands'); box(b, 0, -2, -12.4, 3.4, 4, 2.8, 'gold')

# Licht's white Demon-Destroyer: slim, one side straight, the other bitten out, three dark windows, four gold leaves for a guard
model('sword_destroyer_white'); b = bone('root', -1, 0, 0, 0)
box(b, 0, -3.4, 14, 1.4, 6.8, 28, 'white', art='plate'); box(b, 0, -3.4, 31, 1.4, 4.6, 6, 'white', art='plate'); box(b, 0, -3.4, 37.5, 1.4, 6.0, 7, 'white', art='plate')
tip(b, 41, 6.0, 1.4, 'white', ((.80, 2.6), (.54, 2.2), (.28, 2)))
box(b, 0, -.5, 19, 1.8, 1.0, 36, 'silver')
for z, y, l in ((8, -2.2, 5), (17, .4, 4.4), (25, -2.2, 3.6)): box(b, 0, y, z, 2.1, 1.8, l, 'iron')
for s in (1, -1):
    for u in (1, -1): box(b, 0, s * 4.0 - 1.9, u * 2.4 - .6, 2.6, 3.8, 4.2, 'gold', art='plate')
    box(b, 0, s * 6.4 - 1.0, -.6, 2.2, 2.0, 4.6, 'gold')
box(b, 0, -1.8, -.6, 3.6, 3.6, 3.6, 'white', art='gem'); box(b, 0, -1.2, -8, 2.4, 2.4, 12, 'bone', art='bands'); box(b, 0, -1.9, -15, 3.8, 3.8, 3, 'gold', art='plate')
# his grimoire, open, pages up, the spine along z
R['page'] = ramp('8E8058 B8AA7E DCD0A6 F2EACA FFFBEA')
model('sword_book'); b = bone('spine', -1, 0, 0, 0); half = {1: bone('right', b, 0, 0, 0), -1: bone('left', b, 0, 0, 0)}
box(b, 0, -1.6, 0, 3, 1.6, 23, 'hide', art='bands')
for s, c in half.items():
    box(c, s * 8.6, -1.4, 0, 16, 1.4, 23, 'hide', art='plate'); box(c, s * 8.0, 0, 0, 14.4, 1.8, 21, 'page', art='bands')
    for z in (10.4, -10.4): box(c, s * 15.2, -1.8, z, 2.8, 2.4, 2.8, 'gold')
    for k in range(5): box(c, s * 8.0, 1.75, 7 - 3.4 * k, 9.5 if k % 2 else 11, .4, 1.0, 'hide')

# broken ground: one block, a half one, a crumb; every joint a piece of its own round 0,0,0
model('sword_ground')
for k, (w, h, d) in enumerate(((8, 8, 8), (8, 5, 6), (5, 5, 4), (3, 3, 3))):
    b = bone('p%d' % k, -1, 0, 0, 0)
    if k < 2: box(b, 0, h / 2 - 1.6, 0, w, 1.6, d, 'turf', art='chip'); box(b, 0, -h / 2, 0, w, h - 1.6, d, 'soil', art='dirt')
    else: box(b, 0, -h / 2, 0, w, h, d, 'soil', art='dirt')
finish(sys.argv[1], 'magic_kit_draft', 512)
