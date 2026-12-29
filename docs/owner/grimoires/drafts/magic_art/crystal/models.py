"""Crystal Magic figures (own designs, blocky): the seeing helm with its two telescopes and speaking tube, and a geode in two halves.
Run: bv/bin/python -W ignore models.py out"""
import sys, math; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender'); from spell_lib import *
import spell_lib as L
L.K = 2

def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['crys'] = ramp('1C3C74 3670B0 62ACD8 9CDCF0 D4F8FF FFFFFF')      # clear crystal
R['crysd'] = ramp('0C1838 182C5C 28488A 3C6AAE 5A92C8 8CC0E0')     # its shaded side
R['rred'] = ramp('8A1430 D02848 FF5470 FF96A6 FFD0D8')
R['ryel'] = ramp('8A6408 D0A018 FFD83C FFEE8C FFFCD8')
R['rgrn'] = ramp('0E6A3C 1EA860 46E08C 92F8BC D8FFE8')
R['rvio'] = ramp('3A148A 6030C8 8E5CFF BC9CFF E8DCFF')
R['shell'] = ramp('201C28 35303E 4C4656 68616E 8A828E AAA2AC')
R['seam'] = ramp('90E4FF C4F6FF E8FFFF FFFFFF')
R['agate'] = ramp('4A5A78 7C90B0 AEC2DA D6E4F2 F4FAFF')
SPEC = ('rred', 'ryel', 'rgrn', 'rvio')

def cube(b, x, y, z, w, h, d, mat, art='plate', rot=(0, 0, 0), at=None): box(b, x, y - h / 2, z, w, h, d, mat, rot=rot, at=at, art=art)      # y = middle

# ---------------------------------------------------------------- the seeing helm: the head is 8 wide round 0, the face (+z) stays open
model('crystal_helm')
h = bone('helm', -1, 0, 0, 0)
cube(h, 0, 5.0, -.4, 10.4, 2.2, 10.4, 'crys'); cube(h, 0, 6.6, -.8, 7.6, 1.6, 7.6, 'crys'); cube(h, 0, 7.8, -1.2, 4.6, 1.2, 4.6, 'crys')
cube(h, 0, .2, -5.2, 10.4, 8.4, 1.4, 'crys')
cube(h, 0, 1.0, -6.1, 4.2, 4.2, .6, 'rvio', art='gem'); cube(h, 0, 4.0, -5.8, 10.8, .8, .8, 'rred', art=None); cube(h, 0, -3.4, -5.8, 10.8, .8, .8, 'ryel', art=None)
for a in (-1, 1):
    cube(h, a * 5.0, .6, -1.2, 1.4, 7.6, 7.2, 'crys'); cube(h, a * 4.7, -2.8, 3.2, 1.4, 3.6, 2.6, 'crysd'); cube(h, a * 5.0, 4.2, 3.6, 1.6, 1.6, 2.4, 'crys')
    cube(h, a * 5.85, .8, -1.2, .5, 4.6, 4.6, 'rvio', art='gem'); cube(h, a * 5.5, 3.9, -.4, .6, .7, 10, 'ryel', art=None)
cube(h, 0, 4.0, 4.9, 10.8, .8, .8, 'rred', art=None); cube(h, 0, 4.9, 5.1, 2.6, 2.6, .8, 'rgrn', art='gem')
for z, hi, tip, mat in ((1.6, 7.0, -14, 'crys'), (-1.6, 8.6, -24, 'crys'), (-4.4, 6.2, -36, 'crys')):   # the crest
    cube(h, 0, 8 + hi / 2 - 1, z - 1, 1.8, hi, 2.6, mat, art='chip', rot=(tip, 0, 0), at=(0, 8, z)); cube(h, 0, 8 + hi - .6, z - 1, 1.0, 1.6, 1.4, 'rvio', art=None, rot=(tip, 0, 0), at=(0, 8, z))
for a in (-1, 1):                                                                                   # the twin telescopes, over the temples
    cube(h, a * 5.4, 6.2, -1.5, 3.4, 2.0, 3, 'crysd'); cube(h, a * 7.0, 7.4, -.6, 2.2, 3.0, 4.4, 'crysd')
    cube(h, a * 7.0, 7.4, 3.0, 3.4, 3.4, 6, 'crys'); cube(h, a * 7.0, 7.4, -2.4, 2.4, 2.4, 1.2, 'rvio', art=None); cube(h, a * 7.0, 7.4, 6.4, 4.3, 4.3, 1.2, 'rred', art=None)
    cube(h, a * 7.0, 7.4, 10.0, 4.0, 4.0, 6, 'crys'); cube(h, a * 7.0, 7.4, 13.3, 4.9, 4.9, 1.0, 'rgrn', art=None)
    cube(h, a * 7.0, 7.4, 16.0, 5.2, 5.2, 4.4, 'crys'); cube(h, a * 7.0, 7.4, 18.4, 6.6, 6.6, 1.2, 'ryel', art=None)
    cube(h, a * 7.0, 7.4, 19.1, 4.8, 4.8, .6, 'light', art=None)
# the speaking tube: a strap down the left side to a mouth piece
cube(h, 5.4, -3.2, -.6, 1.2, 4.4, 1.2, 'agate', rot=(0, 0, 0)); cube(h, 5.2, -5.6, 1.6, 1.1, 1.1, 5, 'agate', rot=(16, 0, 0)); cube(h, 3.8, -5.9, 4.6, 3.6, 1.1, 1.1, 'agate', rot=(0, 30, 0))
cube(h, 1.4, -5.8, 5.6, 2.8, 2.2, 1.6, 'crys'); cube(h, 1.4, -5.8, 6.55, 2.0, 1.4, .4, 'rvio', art=None)

# ---------------------------------------------------------------- a geode: a rough stone shell in two halves, lined with crystal
model('crystal_geode')
halves = [bone('left', -1, 0, -7, 0), bone('right', -1, 0, -7, 0)]
for a, b in zip((-1, 1), halves):
    for y, w, d in ((-7, 4.5, 8), (-4, 7.5, 13), (0, 8.5, 15), (4, 7.5, 13), (7, 4.5, 8)):           # the shell, ring by ring
        hh = 3.2 if abs(y) == 7 else 4.2; t = 2.4
        if abs(y) == 7: cube(b, a * w / 2, y, 0, w, 2.4, d, 'shell', art='chip'); continue
        cube(b, a * (w - t / 2), y, 0, t, hh, d, 'shell', art='chip')
        for s in (-1, 1): cube(b, a * (w - t) / 2, y, s * (d / 2 - t / 2), w - t, hh, t, 'shell', art='chip')
        cube(b, a * (w - t - .35), y, 0, .8, hh - .2, d - 2 * t, 'agate', art='bands')              # the banded skin inside
    for k in range(13):                                                                             # crystals that point to the middle
        y = -4.6 + (k % 5) * 2.3; z = ((k * 7) % 11 - 5) * .85; l = 2.6 + (k * 5 % 4) * .7
        cube(b, a * (5.2 - l / 2), y, z, l, 1.9, 1.9, 'crys', art='chip', rot=(k * 17 % 40 - 20, 0, k * 23 % 30 - 15))
        cube(b, a * (5.2 - l - .3), y, z, .9, 1.0, 1.0, SPEC[k % 4], art=None, rot=(k * 17 % 40 - 20, 45, k * 23 % 30 - 15))
    for k, y in enumerate((-5.4, -3.6, -1.8, 0, 1.8, 3.6, 5.4)):                                          # the glowing crack down the seam
        cube(b, a * (.35 + .7 * ((k + (a > 0)) % 2)), y, 7.55 if abs(y) < 3 else 6.6, .7, 2.3, .5, 'seam', art=None, rot=(0, 0, 28 if k % 2 else -28))
    cube(b, a * 5.5, 7.4, a * 1.5, 1.6, 3, 1.6, 'crys', art='chip', rot=(0, 20, -a * 30)); cube(b, a * 8.6, -2, -3, 2.6, 1.6, 1.6, 'crys', art='chip', rot=(0, 30, a * 20))

finish(sys.argv[1], 'magic_kit_draft', 512)
