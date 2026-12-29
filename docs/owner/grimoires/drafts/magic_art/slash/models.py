"""Slash Magic figure, blocky: the reaping scythe of green mana (a dark wrapped haft, a long toothed blade). Own design.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
import numpy as np
L.K = 2
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['mana'] = ramp('021A0C 05361A 0A5A2A 118A3E 1DBE55 48FF7A')
R['edge'] = ramp('2BE062 48FF7A 86FFA8 C8FFD6 FFFFFF')
R['grip'] = ramp('020A06 071810 0D2A1B 164229 22603A')
plain = L.paint
def paint(f, light):
    """the blade glows from inside: dark at its back, facets of mana, a hot edge that no shadow dims"""
    m = f['mat']
    if m not in ('mana', 'edge', 'grip'): return plain(f, light)
    h, w = light.shape; g = seed(f['id'], 's'); y, x = np.mgrid[0:h, 0:w]; up = h - 1 - y
    if m == 'edge':
        v = .62 + (noise(g, h, w, 4) - .5) * .5 + .30 * (np.minimum(y, up) < max(1, h // 3)); light = light * 0 + .55
    elif m == 'mana':
        streak = grain(g, w, h, 14, 2).T if w >= h else grain(g, h, w, 14, 2)
        v = .42 + (streak - .5) * .55 + (noise(g, h, w, 5) - .5) * .2 + .34 * (up < 2) - .24 * (y < 2) - .14 * (np.abs(noise(g, h, w, 7) - .5) < .03)
    else:
        v = .48 + (grain(g, h, w, 6, 6) - .5) * .3 + .42 * (((x + y) % 7) < 2) - .3 * (((x + y) % 7) == 2)
    r = R[m]; k = np.clip(v + (light - .55) * .7, 0, .999) * len(r)
    return r[k.astype(int)].copy()
L.paint = paint

def span(b, p, q, wide, deep, mat, side=0.0, extra=.5):
    """a slab from p to q in the x-y plane, `wide` across, its middle `side` pixels to the left of the line"""
    dx, dy = q[0] - p[0], q[1] - p[1]; l = math.hypot(dx, dy); a = math.degrees(math.atan2(dy, dx)); nx, ny = -dy / l, dx / l
    cx, cy = (p[0] + q[0]) / 2 + nx * side, (p[1] + q[1]) / 2 + ny * side
    box(b, cx, cy - wide / 2, 0, l + extra, wide, deep, mat, rot=(0, 0, a))

# ---------------------------------------------------------------- the reaper's scythe (haft 40 up, blade 36 out to +x, its edge and teeth underneath)
model('slash_scythe')
haft = bone('haft', -1, 0, 0, 0)
box(haft, 0, 0, 0, 2.3, 41, 2.3, 'grip')
for y in (6, 9, 12, 24, 27): box(haft, 0, y, 0, 3.6, 1.6, 3.6, 'mana')
box(haft, 0, -3, 0, 4, 4, 4, 'mana', rot=(0, 0, 45)); box(haft, 0, -7, 0, 1.6, 5, 1.6, 'edge')
head = bone('head', haft, 0, 40, 0)
box(head, 0, 37, 0, 7, 8, 4.6, 'grip'); box(head, 0, 39, 0, 3.6, 3.6, 6, 'edge', rot=(0, 0, 45)); box(head, 0, 45, 0, 2.6, 4, 2.6, 'mana'); box(head, 0, 48.5, 0, 1.4, 3, 1.4, 'edge')
pts = []
for k in range(9):
    s = k / 8; pts.append((2 + 36 * s, 42 + 7 * math.sin(math.pi * s * .85) - 19 * s * s))
for k in range(8):
    p, q = pts[k], pts[k + 1]; wd = 11.0 - 1.18 * k
    span(head, p, q, wd, 1.8 - k * .1, 'mana', side=-wd / 2 + 1.5)
    span(head, p, q, 2.0 - k * .12, 2.6 - k * .2, 'grip', side=1.6, extra=.8)          # the dark spine
    span(head, p, q, 1.7 - k * .1, 1.0, 'edge', side=-wd + 1.6, extra=1.0)             # the hot edge
    if k < 7:                                                                           # a saw tooth leaning back toward the haft
        dx, dy = q[0] - p[0], q[1] - p[1]; l = math.hypot(dx, dy); nx, ny = -dy / l, dx / l; a = math.degrees(math.atan2(dy, dx))
        c = (p[0] + dx * .45 - nx * (wd - 1.2), p[1] + dy * .45 - ny * (wd - 1.2))
        s = 4.4 - k * .35
        box(head, c[0], c[1] - s / 2, 0, s, s, .9, 'edge', rot=(0, 0, a + 45))
span(head, pts[8], (pts[8][0] + 3.4, pts[8][1] - 4.6), 1.3, .8, 'edge')                  # the point
span(head, (-2, 41), (-11, 45), 3.6, 1.6, 'mana'); span(head, (-10, 44.6), (-16, 50), 1.6, 1.2, 'edge')      # a back spur
finish(sys.argv[1], 'magic_kit_draft', 512)
