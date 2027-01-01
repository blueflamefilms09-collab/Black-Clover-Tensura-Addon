"""Before / after of the spirit for the owner. python -B sylph_hair.py <small|as_is|fall>: writes her figure and her part of the sheet for one of three looks."""
import sys, bpy, numpy as np
from PIL import Image
H = __file__.rsplit('/', 1)[0]; F = H + '/tex/magic_kit_draft.png'; sheet = np.array(Image.open(F).convert('RGBA')); sheet[332:840, 512:] = 0
exec(open(H + '/sylph.py').read(), {'sheet': sheet, 'OUT': H + '/assets/anime_multiverse/paint_figures', 'SIZE': 1024, 'FORM': sys.argv[1]}); Image.fromarray(sheet).save(F, optimize=True)
