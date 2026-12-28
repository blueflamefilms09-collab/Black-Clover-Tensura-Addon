"""Blocky swords and the grimoire of the Sword drawings, built and baked in Blender through spell_lib. Run: python -W ignore models.py out
Every sword: blade along +y, guard at y 0, flat face to +z (the front)."""
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
from spell_lib import *
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['white'] = ramp('8A94B4 B6C0DC D8E0F4 F0F4FF FFFFFF FFFFFF')
R['silver'] = ramp('4A5474 707C9C 98A4C0 BAC4DA D8E0F0')
R['steel'] = ramp('1E2740 34425E 516284 7A8CAE AABAD6 DCE8FA')
R['edge'] = ramp('90A8D0 C0D4F0 E4F0FF FFFFFF FFFFFF')
R['dark'] = ramp('10101C 1C1C2C 2C2C42 40405C 585878')
R['jade'] = ramp('042416 09482A 10743E 22A85A 56DE84 B4FFCC')
R['jadedge'] = ramp('7CF0A0 B4FFC8 E4FFEC FFFFFF')
R['bone'] = ramp('6E6248 9E9070 C8BC9A E8DEC0 FFF8E0')
R['page'] = ramp('A89870 C8B890 E2D6B0 F6EED0 FFFCE8')
R['hide'] = ramp('1C0E08 34180C 522812 723C1C 94582C')
R['gem'] = ramp('0A3A8C 1660C8 2E94F0 72C8FF D8F4FF')

def stepped(b, y, w, t, mat, steps=((1, 3), (.68, 2.6), (.40, 2.4), (.16, 2.2))):
    """a pointed tip built in steps"""
    for k, h in steps:
        box(b, 0, y, 0, w * k, h, t, mat, art='plate'); y += h

# ---- Licht's plain sword of light: white blade with a gold spine, winged gold guard
model('sword_licht'); r = bone('root', -1, 0, 0, 0)
box(r, 0, 1, 0, 7, 32, 1.4, 'white', art='plate')
box(r, 0, 1, 0, 1.6, 27, 2.0, 'gold')
stepped(r, 33, 7, 1.4, 'white')
box(r, 0, -2, 0, 14, 3, 3, 'gold', art='plate')
for s in (1, -1):
    box(r, s * 7.6, -1.4, 0, 4, 3, 2.6, 'gold', rot=(0, 0, s * 28))
    box(r, s * 9.4, 1.4, 0, 2.2, 4, 2.2, 'gold', rot=(0, 0, -s * 12))
    box(r, s * 3.2, 1, 0, 1.4, 4, 2.2, 'gold')
box(r, 0, -1.6, 0, 2.6, 2.6, 3.8, 'gem', art='gem')
box(r, 0, -12, 0, 2.4, 10, 2.4, 'bone', art='bands')
box(r, 0, -15, 0, 4, 3, 3.4, 'gold', art='plate')

# ---- the white Demon-Dweller as the mod's item has it: deep fuller, five gold cross notches, straight bar guard
model('sword_dweller'); r = bone('root', -1, 0, 0, 0)
box(r, 0, .4, 0, 8.4, 42, 1.4, 'white', art='plate')
box(r, 0, 2, 0, 2.2, 38, 1.7, 'silver')
for n in (8, 16, 24, 32):
    box(r, 0, n - .7, 0, 4.0, 1.4, 2.2, 'gold'); box(r, 0, n - 2, 0, 1.4, 4, 2.2, 'gold')
stepped(r, 42.4, 8.4, 1.4, 'white', ((.86, 3), (.60, 2.4), (.34, 2), (.14, 1.6)))
box(r, 0, -2, 0, 16, 2.4, 3.2, 'white', art='plate')
for s in (1, -1): box(r, s * 8.4, -2.6, 0, 1.8, 3.6, 3.8, 'gold', art='plate')
box(r, 0, -2.2, 0, 3.4, 2.8, 4, 'gold', art='gem')
box(r, 0, -16, 0, 2.6, 14, 2.6, 'bone', art='bands')
for y in (-13.5, -9.5, -5.5): box(r, 0, y, 0, 3, 1, 3, 'gold')
box(r, 0, -19, 0, 4.2, 3, 4.2, 'gold', art='plate')

# ---- the white Demon-Destroyer: heavy blade, broken notched patch near the tip, four-leaf clover guard
model('sword_destroyer'); r = bone('root', -1, 0, 0, 0)
box(r, 0, 0, 0, 10, 29, 1.6, 'white', art='plate')
box(r, .9, 29, 0, 8.2, 4, 1.6, 'white', art='plate')        # the bite out of one edge
box(r, -.4, 33, 0, 9.0, 5, 1.6, 'white', art='plate')
stepped(r, 38, 9, 1.6, 'white', ((.82, 2.2), (.56, 2), (.30, 1.6), (.12, 1.2)))
box(r, 0, 2, 0, 1.6, 33, 2.0, 'silver')
for x0, y0, w, h in ((-1.9, 28, 2.8, 4), (1.8, 19, 2.6, 3.2), (-1, 10.6, 2.4, 2.8)):
    box(r, x0, y0, 0, w, h, 2.3, 'dark')
for s in (1, -1):
    for u in (1, -1):                                        # four heart-shaped leaves
        box(r, s * 4.6, -1.2 + u * 3.0 - 2.4, 0, 5.2, 4.8, 3.0, 'gold', art='plate')
        box(r, s * 6.8, -1.2 + u * 1.6 - 1.4, 0, 2.6, 2.8, 2.7, 'gold')
        box(r, s * 3.0, -1.2 + u * 6.2 - 1.2, 0, 2.8, 2.4, 2.7, 'gold')
box(r, 0, -3, 0, 4, 4, 4, 'white', art='gem')
box(r, 0, -16, 0, 2.8, 10, 2.8, 'bone', art='bands')
box(r, 0, -19, 0, 4.4, 3.4, 4.4, 'gold', art='plate')

# ---- a short steel sword for the fan of blades
model('sword_short'); r = bone('root', -1, 0, 0, 0)
box(r, 0, 1, 0, 6, 18, 1.4, 'steel', art='plate')
for s in (1, -1): box(r, s * 3.1, 1, 0, .9, 18, 1.2, 'edge')
box(r, 0, 1, 0, 1.4, 14, 2.0, 'dark')
stepped(r, 19, 6.8, 1.4, 'edge', ((.86, 2), (.56, 1.8), (.28, 1.6), (.12, 1.2)))
box(r, 0, -1.6, 0, 12, 2.6, 3, 'gold', art='plate')
for s in (1, -1): box(r, s * 6.2, -1.6, 0, 2, 4.4, 3.2, 'gold')
box(r, 0, -8, 0, 2.4, 6.6, 2.4, 'hide', art='bands')
box(r, 0, -10.6, 0, 3.6, 2.8, 3.4, 'gold')

# ---- a steel greatsword for the cleave and the storm
model('sword_great'); r = bone('root', -1, 0, 0, 0)
box(r, 0, 1, 0, 10, 34, 1.8, 'steel', art='plate')
for s in (1, -1):
    box(r, s * 5.2, 1, 0, 1.2, 34, 1.4, 'edge')
    box(r, s * 6.2, 1, 0, 2.6, 5, 2.0, 'steel', art='plate', rot=(0, 0, -s * 8))
box(r, 0, 2, 0, 2.4, 28, 2.4, 'dark')
for y in (8, 15, 22): box(r, 0, y, 0, 1.2, 3, 2.8, 'gem')
stepped(r, 35, 11.4, 1.8, 'edge', ((.88, 3), (.62, 2.6), (.36, 2.2), (.14, 1.8)))
box(r, 0, -2.4, 0, 20, 3.4, 4, 'gold', art='plate')
for s in (1, -1): box(r, s * 10.4, -5.4, 0, 2.8, 6, 3.4, 'gold', art='plate', rot=(0, 0, s * 18))
box(r, 0, -2.6, 0, 4, 4, 5, 'gold', art='gem')
box(r, 0, -14, 0, 3, 11.6, 3, 'hide', art='bands')
box(r, 0, -18, 0, 5, 4, 4.6, 'gold', art='plate')

# ---- the Sovereign Blade: a king's sword with a crown for a guard
model('sword_sovereign'); r = bone('root', -1, 0, 0, 0)
box(r, 0, 2, 0, 13, 70, 2.0, 'white', art='plate')
for s in (1, -1):
    box(r, s * 6.9, 2, 0, 1.6, 70, 1.6, 'light')
    box(r, s * 3.4, 4, 0, .9, 60, 2.6, 'gold')
box(r, 0, 3, 0, 2.6, 66, 2.8, 'light')
for y in (14, 30, 46, 62):
    box(r, 0, y, 0, 4.6, 4.6, 3.4, 'gold', art='gem', rot=(0, 0, 45))
stepped(r, 72, 15, 2.0, 'white', ((.90, 4), (.68, 3.6), (.46, 3.2), (.26, 3), (.10, 2.6)))
box(r, 0, -3, 0, 18, 5, 5, 'gold', art='plate')                  # the crown band
for x, h, w in ((0, 13, 3.4), (-5.4, 8, 2.8), (5.4, 8, 2.8)):
    box(r, x, 2, 0, w, h, 2.8, 'gold', art='plate'); box(r, x, 2 + h, 0, w * .55, 2.6, 2.4, 'light')
for s in (1, -1):
    box(r, s * 9.4, -2, 0, 3.0, 10, 3.6, 'gold', art='plate', rot=(0, 0, -s * 22))
    box(r, s * 11.4, 7, 0, 2.0, 3, 2.6, 'light')
    box(r, s * 11.4, -5, 0, 5, 3.0, 3.4, 'gold', rot=(0, 0, -s * 20))
box(r, 0, -3, 0, 6, 6, 6.4, 'gem', art='gem')
box(r, 0, -13, 0, 4, 10, 4, 'bone', art='bands')
box(r, 0, -17, 0, 6.4, 4.4, 5.6, 'gold', art='plate')

# ---- Slash Magic: a mantis blade, hooked and toothed; rooted at y 0, bends to +x
model('sword_mantis'); r = bone('root', -1, 0, 0, 0)
p = V((0, 0, 0))
for k, (w, l) in enumerate(((5.6, 6), (7.0, 6), (7.4, 6), (6.8, 6), (5.6, 5.6), (4.2, 5.4), (2.8, 5), (1.4, 4.4))):
    a = -k * 11.5; m = Euler((0, 0, math.radians(a))).to_matrix()
    at = (p.x, p.y, 0)
    box(r, p.x, p.y - .3, 0, w, l + .8, 1.4, 'jade', art='plate', rot=(0, 0, a), at=at)
    box(r, p.x + w / 2 + .5, p.y - .3, 0, 1.2, l + .8, 1.0, 'jadedge', rot=(0, 0, a), at=at)        # the cutting edge
    if 0 < k < 6: box(r, p.x - w / 2 - .6, p.y + 1.6, 0, 2.2, 2, 1.0, 'jade', rot=(0, 0, a + 40), at=at)   # teeth on the back
    p = p + m @ V((0, l, 0))
box(r, 0, -3, 0, 8, 4, 3.4, 'dark', art='plate')

# ---- the grimoire the swords are drawn from: two boards that open, a clover on each
model('sword_grimoire'); sp = bone('spine', -1, 0, 0, 0); left = bone('left', sp, -1, 0, 0); right = bone('right', sp, 1, 0, 0)
box(sp, 0, -11, -1.4, 3, 22, 2.6, 'hide', art='bands')
for s, b in ((-1, left), (1, right)):
    box(b, s * 9, -11, -1.6, 16, 22, 2, 'hide', art='plate')
    box(b, s * 8.4, -10, .2, 14.4, 20, 2, 'page', art='bands')
    for x, y in ((15.6, 9.2), (15.6, -11), (3, 9.2), (3, -11)): box(b, s * x, y, -1.8, 2.6, 2, 2.6, 'gold')
    for y in (5, 1, -3, -7): box(b, s * 8.4, y, 1.3, 10, .9, .5, 'gold' if y == 5 else 'hide')
    for u in (1, -1):
        for v in (1, -1): box(b, s * 9 + u * 2.2, v * 2.2 - 1.9, -3.0, 3.8, 3.8, .8, 'light')

finish(sys.argv[1], 'magic_kit_draft', 512)
