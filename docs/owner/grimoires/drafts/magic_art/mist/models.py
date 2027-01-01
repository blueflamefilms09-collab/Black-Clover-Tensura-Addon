"""Blocky figures of the Mist drawings, built and baked in Blender through spell_lib. Run: python -W ignore models.py out"""
import sys; sys.path.insert(0, '/home/user/Black-Clover-Tensura-Addon/tools/blender')
from spell_lib import *
def ramp(s): return np.array([[int(h[i:i + 2], 16) for i in (0, 2, 4)] for h in s.split()], float)
R['fog'] = ramp('5A6E96 7E92B6 A6B7D2 CCD8EA EAF1FB FFFFFF')
R['shade'] = ramp('34466C 46597F 5C7096 7A8EB2 9AADCC BECBE2')
R['slate'] = ramp('22304E 33456A 485C84 61769E 8094B8 A6B8D4')
R['deep'] = ramp('101C3A 18294E 223862 30497A 455F90')
R['eye'] = ramp('BFF4FF DCFAFF FFFFFF FFFFFF')

# ---------------------------------------------------------------- a double: a person of player size made of fog (front +z, 32 units tall)
model('mist_double'); root = bone('root', -1, 0, 0, 0)
hd = bone('head', root, 0, 24, 0); ra = bone('armR', root, -5, 22, 0); la = bone('armL', root, 5, 22, 0); rl = bone('legR', root, -2, 12, 0); ll = bone('legL', root, 2, 12, 0)
box(hd, 0, 24, 0, 8, 8, 8, 'fog', art='clay')
box(hd, -1.9, 27.2, 4.1, 2, 1.4, .4, 'deep'); box(hd, 1.9, 27.2, 4.1, 2, 1.4, .4, 'deep')       # hollow eyes
box(hd, 0, 30.4, -.4, 8.8, 2.4, 9.2, 'shade', art='flow')                                          # a cap of thicker mist
box(hd, 0, 26, -3.6, 8.8, 4.4, 1.6, 'shade', art='flow')
box(root, 0, 12, 0, 8, 12, 4, 'fog', art='flow')
box(root, 0, 12, 0, 8.5, 2.2, 4.5, 'shade')                                                        # a band where a belt would be
for b, s in ((ra, -1), (la, 1)):
    box(b, s * 6, 12, 0, 3.8, 12, 3.8, 'fog', art='flow'); box(b, s * 6, 11.4, 0, 4.2, 3, 4.2, 'shade')
for b, s in ((rl, -1), (ll, 1)):
    box(b, s * 2, 4, 0, 3.8, 8, 3.8, 'shade', art='flow'); box(b, s * 2, 1.4, 0, 3.0, 2.6, 3.0, 'slate', art='flow')   # the legs fray into fog

# ---------------------------------------------------------------- the whale half seen in the sea of fog (front +z): a huge blunt head, a thinning body, a wide forked tail
R['slate'] = ramp('16223F 223458 314770 425B88 5A74A0 7E96BC')
R['belly2'] = ramp('6A7FA6 8EA2C4 B2C2DC D4DFEE EEF4FB FFFFFF')
model('mist_whale'); b = bone('body', -1, 0, 0, 0); tl = bone('tail', b, 0, 0, -10); fk = bone('fluke', tl, 0, 1, -30); jw = bone('jaw', b, 0, -4, 6)
box(b, 0, -6, -2, 19, 16, 18, 'slate')
box(b, 0, -7, -1, 17, 2, 18, 'belly2')                          # the back, high in the middle
box(b, 0, -4, 16, 20, 17, 20, 'slate')                          # the great blunt head
box(b, 0, -2, 28, 17, 13, 6, 'slate')
box(b, 0, 13, 14, 12, 2.4, 16, 'slate')                         # brow and back rounded off
box(b, 0, 9.6, -2, 13, 2.2, 14, 'slate')
box(b, 0, 15.2, 18, 4, 1.2, 4, 'deep')                                      # blowhole
box(jw, 0, -9, 18, 18, 6, 25, 'belly2')                          # pale grooved throat
for x in (-6, -2, 2, 6): box(jw, x, -9.5, 18, 1, .6, 23, 'shade')
for s in (1, -1):
    box(b, s * 10.2, -.5, 20, .8, 3.6, 4, 'belly2'); box(b, s * 10.7, 0, 20.6, .6, 2.2, 2.2, 'deep'); box(b, s * 11, 1, 21, .4, .9, .9, 'eye')
    box(b, s * 9.2, -3.6, 25, .8, 1.2, 12, 'deep')                           # mouth line
    box(b, s * 15, -6, 8, 13, 2, 8, 'slate', rot=(0, s * 28, -s * 30), at=(s * 9, -3, 9))
    box(b, s * 22, -6.3, 7, 7, 1.6, 5, 'belly2', rot=(0, s * 28, -s * 30), at=(s * 9, -3, 9))
box(tl, 0, -5, -15, 15, 13, 11, 'slate')
box(tl, 0, -3, -23.5, 11, 10, 8, 'slate')
box(tl, 0, -1, -30, 7, 7, 8, 'slate')
box(tl, 0, -5.6, -15, 13, 1.4, 11, 'belly2')
box(tl, 0, 6.4, -15, 2, 5, 5, 'deep', rot=(-35, 0, 0), at=(0, 7, -13))      # small back fin
box(fk, 0, .5, -35, 7, 2.6, 5, 'slate')
for s in (1, -1):
    box(fk, s * 9, .7, -37, 15, 2.4, 10, 'slate', rot=(0, s * 24, 0), at=(0, 1, -36))
    box(fk, s * 19, .9, -40.5, 9, 2, 6, 'slate', rot=(0, s * 32, 0), at=(0, 1, -36))
    box(fk, s * 9, .5, -40.5, 12, 1.4, 2, 'belly2', rot=(0, s * 24, 0), at=(0, 1, -36))

finish(sys.argv[1], 'magic_kit_draft', 512)
