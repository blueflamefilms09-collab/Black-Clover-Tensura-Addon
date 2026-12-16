"""6.51.3 (rule 16, size cap): lossless PNG recompression with oxipng (pip install pyoxipng). Pixels, colour type, bit depth and the RGB under transparent pixels never change (the asset tests read them); a file is rewritten only if it gets smaller. Skips the Time Magic textures (rule 3: textures/particle/time_*.png). Run: python3 tools/png_recompress.py [root]"""
import glob, os, sys
from multiprocessing import Pool
import oxipng
ROOT = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(__file__), '..', 'src', 'main', 'resources')
def one(f):
    try:
        d = open(f, 'rb').read()
        o = oxipng.optimize_from_memory(d, level=2, optimize_alpha=False, bit_depth_reduction=False, color_type_reduction=False, palette_reduction=False, grayscale_reduction=False)
        if len(o) < len(d): open(f, 'wb').write(o); return len(d) - len(o)
    except Exception: pass
    return 0
if __name__ == '__main__':
    fs = [f for f in glob.glob(ROOT + '/**/*.png', recursive=True) if not os.path.basename(f).startswith('time_')]
    with Pool(os.cpu_count() or 2) as p: saved = sum(p.imap_unordered(one, fs, chunksize=16))
    print(len(fs), 'files, saved', saved // 1024 // 1024, 'MB')
