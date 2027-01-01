import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['ice'] = ramp('2C4A74 4A74A8 74A4D4 A8D0F0 D8F0FF FFFFFF')
R['frost'] = ramp('6E96C4 9CC0E4 C8E2F8 EEF8FF FFFFFF')
R['dirt'] = ramp('2A1A0E 4A2E18 6E4626 8E6034 B08048')
R['grass'] = ramp('1E4210 30621A 488A28 68AE3A 90CC58')
R['stone'] = ramp('34343A 52525A 72727A 94949A B8B8BC')

# a hailstone as the game would build one: a block of ice with smaller blocks frozen on to it
model('storm_hail')
b = bone('body', -1, 0, 0, 0)
box(b, 0, -4, 0, 8, 8, 8, 'ice', art='chip')
box(b, 0, -2.5, 0, 11, 5, 5, 'ice', art='chip')
box(b, 0, -2.5, 0, 5, 5, 11, 'ice', art='chip')
box(b, 0, -5.5, 0, 5, 11, 5, 'ice', art='chip')
box(b, 2.5, 1.5, 2.5, 4, 4, 4, 'frost', art='chip', rot=(30, 25, 20))
box(b, -3, -4.5, -2, 4, 4, 4, 'frost', art='chip', rot=(-20, 40, 15))

# a clod of the ground the maelstrom has torn up: dirt with its grass on top, a stone beside it
model('storm_clod')
b = bone('body', -1, 0, 0, 0)
box(b, 0, -5, 0, 10, 8, 10, 'dirt', art='dirt')
box(b, 0, 3, 0, 10.4, 2.6, 10.4, 'grass', art='dirt')
box(b, -3, -9, 1, 4, 4.4, 4, 'dirt', art='dirt', rot=(0, 20, 8))
box(b, 6, -6, -3, 5, 5, 5, 'stone', art='chip', rot=(15, 30, 10))
finish(sys.argv[1], 'magic_kit_draft', 512)
