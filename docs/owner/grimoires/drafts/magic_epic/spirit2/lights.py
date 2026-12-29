"""The thin glowing things of the spirit forms, after the pictures (episodes 115, 119, 120; the picture of Boreas): crowns of upright bars with spear points and drops on a floating ring, and the long cross that hangs at the wing.
Blender, through spell_lib: python -W ignore lights.py lights   -> lights/*.txt and lights/lights_sheet.png"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
import spell_lib; from spell_lib import *
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R.update(bar=ramp('7FD86A A6EE86 C9FBA6 E4FFC8 F6FFE6 FFFFFF'), tip=ramp('A6EE86 C9FBA6 E4FFC8 F6FFE6 FFFFFF FFFFFF'))
def crown(name, a0, a1, n, r, y, tall):
    model(name); h = bone('head', -1, 0, 0, 0); m = max(6, round((a1 - a0) / 22))
    for i in range(m):                                                    # the ring, a chain of short straight pieces
        a = a0 + (a1 - a0) * (i + .5) / m; t = math.radians(a); w = 2 * r * math.tan(math.radians((a1 - a0) / m / 2)) + .25
        box(h, math.sin(t) * r, y, math.cos(t) * r, w, .5, .45, 'bar', rot=(0, a, 0), at=(math.sin(t) * r, y + .25, math.cos(t) * r))
    for i in range(n):
        a = a0 + (a1 - a0) * (i + (.5 if a1 - a0 > 300 else 0)) / (n if a1 - a0 > 300 else n - 1); t = math.radians(a); x, z = math.sin(t) * (r + .1), math.cos(t) * (r + .1); l = tall * (1.12 if i % 2 == 0 else .86); c = (x, y, z)
        box(h, x, y - 1.3, z, .42, l + 1.3, .42, 'bar', rot=(0, a, 0), at=c)
        box(h, x, y + l - .1, z, 1.0, 1.0, .5, 'tip', rot=(0, a, 45), at=(x, y + l + .4, z)); box(h, x, y + l + .7, z, .5, 1.0, .4, 'tip', rot=(0, a, 0), at=c)
        box(h, x, y - 1.9, z, .8, .8, .46, 'tip', rot=(0, a, 45), at=(x, y - 1.5, z))
crown('spirit_crown_half', -14, 184, 8, 6.3, 30.2, 5.2); crown('spirit_crown_ring', 0, 360, 14, 6.5, 30.2, 6.6)
model('spirit_cross'); g = bone('cross', -1, 0, 0, 0)
for k in range(4):                                                        # four long blades that do not quite meet, one of them longer
    l = (9, 5, 6, 5)[k]; q = (0, 0, 45 + 90 * k); at = (0, 0, 0)
    box(g, 0, .3, 0, .45, l, .45, 'bar', rot=q, at=at); box(g, 0, l * .52, 0, 1.5, l * .30, .6, 'tip', rot=q, at=at); box(g, 0, l * .40, 0, .95, l * .56, .52, 'bar', rot=q, at=at)
finish(sys.argv[1], 'lights_sheet', 128)
