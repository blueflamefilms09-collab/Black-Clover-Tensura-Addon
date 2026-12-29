"""The painted part every sheet of these magics has under the figures (y 256 and below). from sheet import *; s = Sheet(path); s.env(0, metal, 'ramp') ...; s.tiles(); s.smear(...); s.save()"""
import numpy as np, math
from PIL import Image
c = lambda h: np.array([int(h[i:i+2], 16) for i in (0, 2, 4)], float)
def ramp(s): return [c(h) for h in s.split()]
def noise(g, h, w, k):
    a = g.random((h//k+2, w//k+2)); y, x = np.mgrid[0:h, 0:w]/k; i, j = y.astype(int), x.astype(int); fy, fx = y-i, x-j
    return (a[i, j]*(1-fy)+a[i+1, j]*fy)*(1-fx)+(a[i, j+1]*(1-fy)+a[i+1, j+1]*fy)*fx
def metal(u, e, R):
    """forged metal: ink rim, a hard bright sky band, a dark horizon, warm light from below. R = 6 tones dark to light"""
    w = .06*np.sin(u*7+.8); o = np.zeros(e.shape+(3,)); o[:] = R[1]; o[e+w > .12] = R[2]; o[e+w > .30] = R[3]; o[(e+w > .46) & (np.abs(u+.05) < .78)] = R[4]; o[(e+w > .58) & (e+w < .84) & (np.abs(u+.12+.2*e) < .55)] = R[5]
    o[np.abs(e+w) < .10] = R[0]; o[e+w < -.30] = R[2]; o[(e+w < -.52) & (e+w > -.80)] = R[3]; o[np.abs(u) > .80] = R[1]; o[np.abs(u) > .91] = R[0]*.6; return o
class Sheet:
    def __init__(s, path): s.path = path; s.im = Image.open(path).convert('RGBA') if path else Image.new('RGBA', (512, 512)); b = s.im.crop((0, 256, 512, 512)).getbbox(); print('figures end', s.im.getbbox()); assert b is None, b
    def put(s, a, x, y): s.im.paste(Image.fromarray(np.clip(a, 0, 255).astype(np.uint8)), (x, y))
    def env(s, slot, fn, tones, cell=4):
        n = 128; y, x = np.mgrid[0:n, 0:n]//cell*cell+(cell-1)/2; u, e = (x+.5)/n*2-1, 1-(y+.5)/n*2; a = np.full((n, n, 4), 255.); a[..., :3] = fn(u, e, ramp(tones)); s.put(a, 128*slot, 384)
    def tiles(s, own=None):
        g = np.random.default_rng(3); n = 32
        def t(R, k, f): v = .5+(noise(g, 16, 16, 4)-.5)*.7+(g.random((16, 16))-.5)*.5; q = np.clip(v*len(R), 0, len(R)-1).astype(int); a = np.full((16, 16, 4), 255.); a[..., :3] = np.array(R)[q]; f(a) if f else 0; return np.kron(a, np.ones((2, 2, 1)))
        def rim(a): a[0, :, :3] *= 1.18; a[:, 0, :3] *= 1.1; a[-1, :, :3] *= .72; a[:, -1, :3] *= .8
        s.put(t(ramp('4C4A4E 625F62 77747A 8C8A90 A3A1A6'), 0, rim), 64, 256); s.put(t(ramp('3C6A24 4C7E2C 5C9236 6CA440'), 1, None), 96, 256); s.put(t(ramp('4A3020 5E3E2A 724C32 86603F'), 2, rim), 64, 288)
        if own is not None: s.put(own, 96, 288)
    def smear(s, tones):
        """row 0 = the sharp edge, below it torn hairs; column 0 = the tail"""
        R = ramp(tones); g = np.random.default_rng(8); y, x = np.mgrid[0:64, 0:64]; a = np.zeros((64, 64, 4)); hair = .30+.70*np.kron(g.random((64, 9)), np.ones((1, 8)))[:, :64]; r = g.random(64); reach = 6+x*.75*(.55+.45*np.sin(x*.35))
        lane = r[y]; on = (y < 2) | ((lane > .35) & (y < reach+10*(lane-.5)) & (x/64 > .15+.55*(hair*(y/64)))); a[on] = (*R[1], 255); a[on & (lane > .6), :3] = R[2]; a[on & (y < 14) & (lane > .45), :3] = R[3]; a[y < 3] = (*R[4], 255); a[(y < 3) & (x < 4)] = 0; a[y == 3] = (*R[0], 255); s.put(a, 0, 256)
    def save(s): s.im.paste((255,)*4, (504, 376, 512, 384)); s.im.save(s.path, optimize=True); bg = Image.new('RGBA', s.im.size, (120, 140, 180, 255)); bg.alpha_composite(s.im); bg.resize((1024, 1024), 0).save(s.path.replace('magic_kit', 'look'))
