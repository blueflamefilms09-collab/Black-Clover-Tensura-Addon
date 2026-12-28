"""Blocky models of the Mirror drawings, built and baked in Blender through spell_lib. Run: python -W ignore models.py out
The dragon's head and neck piece are the cubes of tools/veldanava_ui/hall/dragon.py (the owner's dragon), skinned as mirror glass."""
import sys; R_ = '/home/user/Black-Clover-Tensura-Addon/tools'; sys.path.insert(0, R_ + '/blender'); sys.path.insert(0, R_ + '/veldanava_ui/hall')
from spell_lib import *
import dragon
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['glass'] = ramp('30406A 56709E 82A0C8 ACC8E6 D4E8FA F6FCFF')
R['violet'] = ramp('1E1248 3A2680 5E46B8 8A70E4 B6A0FF E6DCFF')
R['gilt'] = ramp('4A2A08 8A5510 C98A1C F0BC34 FFE070 FFF9C8')
R['dusk'] = ramp('0E0E24 1C1C40 2E2E60 46468A 6262B0')

# ---- the dragon of mirror light: dragon.py's head and one neck piece; -y there is the front, z is up
SC = 8
MAP = {'scale': 'glass', 'blue': 'violet', 'gold': 'gilt', 'belly': 'glass', 'dark': 'dusk', 'fin': 'violet', 'claw': 'dusk', 'eye': 'light', 'gem': 'violet'}
def cubes(cs, name, joints, at=(0, 0, 0)):
    model(name); ids = {'root': bone('root', -1, 0, 0, 0)}
    for j, p in joints.items(): ids[j] = bone(j, ids['root'], *p)
    for c in cs:
        for q, w, h, side in c.faces():
            p = [(v.x * SC, v.z * SC, -v.y * SC) for v in q]
            n = [max(1, round(s * SC * 2)) for s in (w, h)]
            quad(ids.get(c.part, ids['root']), [p[3], p[2], p[1], p[0]], MAP[c.mat], tuple(n))
            F[-1]['side'] = {'under': 'bottom'}.get(side, side)
head = [c for c in dragon.head() if not (c.part == 'lid' or c.mat == 'dark' and c.part == 'head' and c.s[1] < .4)]
cubes(head, 'mirror_dragon_head', {'jaw': (0, -.5 * dragon.K * SC, .4 * dragon.K * SC)})
cubes([c for c in dragon.neck() if c.part == 'neck3'], 'mirror_dragon_neck', {})

# ---- a Real Double: a player-shaped figure of mirror glass, violet hair and cloak edge, gilt clasps (16 px tall as two blocks of 8)
model('mirror_double'); r = bone('root', -1, 0, 0, 0)
head_ = bone('head', r, 0, 24, 0); aR = bone('armR', r, -5, 22, 0); aL = bone('armL', r, 5, 22, 0); lR = bone('legR', r, -2, 12, 0); lL = bone('legL', r, 2, 12, 0)
box(head_, 0, 24, 0, 8, 8, 8, 'glass', art='plate'); box(head_, 0, 29.6, -.3, 8.8, 2.8, 8.8, 'violet'); box(head_, 0, 26, -3.9, 8.8, 4, 1.2, 'violet')
for s in (1, -1): box(head_, s * 1.9, 26.6, 4.05, 1.8, 1.2, .3, 'violet')
box(r, 0, 12, 0, 8, 12, 4, 'glass', art='plate'); box(r, 0, 12, 0, 8.5, 1.6, 4.5, 'gilt'); box(r, 0, 20.4, 2.2, 2.4, 2.4, .6, 'gilt', art='gem')
for s, a, l in ((-1, aR, lR), (1, aL, lL)):
    box(a, s * 6, 12, 0, 4, 12, 4, 'glass', art='plate'); box(a, s * 6, 14, 0, 4.4, 1.4, 4.4, 'gilt')
    box(l, s * 2, 0, 0, 4, 12, 4, 'dusk'); box(l, s * 2, 0, 0, 4.4, 5, 4.4, 'violet', art='plate')

# ---- the blade-edged mirror: a diamond pane in a gilt frame with four glass blades
model('mirror_blade'); r = bone('root', -1, 0, 0, 0)
def turned(a, x, y, w, h, d, mat, art=None):
    """a box whose middle is at x, y after turning a degrees round the origin"""
    box(r, x, y - h / 2, 0, w, h, d, mat, rot=(0, 0, a), at=(0, 0, 0), art=art)
turned(45, 0, 0, 9, 9, 1.0, 'glass', 'plate')
for s in (1, -1):
    turned(45, 0, s * 5.2, 12, 1.6, 2.0, 'gilt', 'plate'); turned(45, s * 5.2, 0, 1.6, 9, 2.0, 'gilt', 'plate')
for k in range(4):
    a = k * 90; y = 7
    for w, h in ((5.0, 3), (3.6, 2.8), (2.2, 2.4), (1.0, 2.2)):
        turned(a, 0, y + h / 2, w, h, .9, 'glass', 'plate'); y += h
    turned(a, 0, 8.0, 2.0, 2.0, 2.2, 'gilt')
turned(0, 0, 0, 2.6, 2.6, 2.4, 'violet', 'gem')
finish(sys.argv[1], 'magic_kit_draft', 512)
