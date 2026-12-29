"""Demon Water Magic: no figures (the serpents are made of the water itself, in the drawing code), only the pictures of the black water.
Run: python models.py out"""
import sys, math; sys.path[:0] = ['/tmp/claude-0/s/965077976365/scratchpad/magic/work/lib', '.']
import numpy as np, pic; from PIL import Image; from pic import c, fbm, rgba, pick, tile2, equal
def put(a, x, y): im.paste(Image.fromarray(np.clip(a, 0, 255).astype(np.uint8)), (x, y))
def flow(n, fx, fy, salt, octs=4):
    """noise that repeats, drawn out along y"""
    g = np.random.default_rng(salt); y, x = np.mgrid[0:n, 0:n]/n; o = np.zeros((n, n)); a = 1.
    for k in range(octs):
        A, B = fx*2**k, fy*2**k; r = g.random((B, A)); X, Y = x*A, y*B; i, j = X.astype(int), Y.astype(int); u, v = X-i, Y-j; u = u*u*(3-2*u); v = v*v*(3-2*v)
        o += a*((r[j % B, i % A]*(1-u)+r[j % B, (i+1) % A]*u)*(1-v)+(r[(j+1) % B, i % A]*(1-u)+r[(j+1) % B, (i+1) % A]*u)*v); a *= .5
    return equal(o)
def cells(n, many, salt, sx=1., sy=1.):
    """a net that repeats: 0 on its threads"""
    g = np.random.default_rng(salt); y, x = np.mgrid[0:n, 0:n].astype(float); w = 3*np.sin(y*2*np.pi/n*2)+2*np.sin(x*2*np.pi/n*3); D = []
    for a, b in g.random((many, 2))*n: dx = np.abs(x+w-a) % n; dx = np.minimum(dx, n-dx); dy = np.abs(y+w*.7-b) % n; dy = np.minimum(dy, n-dy); D.append(np.hypot(dx*sx, dy*sy))
    D = np.sort(np.stack(D), 0); return D[1]-D[0]
if __name__ == '__main__':
    im = Image.new('RGBA', (512, 512))
    # what the water mirrors, 128 x 128. across = how far the surface is turned sideways, down = from the sky to the deep
    n = 128; y, x = np.mgrid[0:n, 0:n]; s = np.abs(x/63.5-1); N = fbm(n, 3, 4); N2 = fbm(n, 9, 8); v = y/127+.10*(N-.5)+.05*np.sin(x*.12+3*N)
    col = pick('8CDAD8 3C9DAA 1C7084 13546A 0E4056 0A2F43 072330 051A25 04131C 030F16 04151E 0A2E3A', v); band = np.abs(v-.30-.05*np.sin(x*.1)) < .022; col[band] = c('4FB9C0'); col[(np.abs(v-.52-.04*np.sin(x*.07+1)) < .014)] = c('155A6C')
    rim = s > .86; col[rim] = col[rim]*.35+c('3FC0BE')*.65; rim = s > .95; col[rim] = c('A8F4EC'); col[(v < .07) & (N2 > .55)] = c('F2FFFD'); put(np.dstack([col, np.full((n, n), 255.)]), 0, 384)
    # running foam 64 x 64, two times; dark thin places go first
    A = cells(64, 15, 4, 1.25, .62); B = cells(64, 34, 7, 1.2, .7); F = flow(64, 6, 3, 5); H = np.maximum(np.clip(1-A/4.6, 0, 1), .75*np.clip(1-B/2.6, 0, 1))*(.45+.75*F)+.30*F
    H = equal(H); put(tile2(rgba(pick('0A3444 0E4658 145E70 1F7F8E 3FAEB4 84DCD8 D2F8F2 FFFFFF', H), H)), 128, 384)
    # wet ground 128: dark, a foam rim that is torn
    y, x = np.mgrid[0:n, 0:n]; a = np.arctan2(y-63.5, x-63.5); r = np.hypot(x-63.5, y-63.5)/63.5; e = .86+.07*np.sin(a*3+1)+.05*np.sin(a*7)+.10*(fbm(n, 21, 8)-.5); N = fbm(n, 22, 6); C = cells(n, 44, 23); ins = r < e; col = pick('071A24 0A2632 0E3644 15505E', N); al = np.where(ins, np.clip(1.15-.9*r+.2*(N-.5), 0, .9), 0)
    lip = ins & (r > e-.055-.05*N); col[lip] = c('8FE4DE'); al[lip] = .55; lip = ins & (r > e-.022); col[lip] = c('E6FFFB'); al[lip] = .62; q = ins & (C < 1.1) & (N > .45); col[q] = c('3FB4BC'); al[q] = np.minimum(al[q], .7); put(rgba(col, al), 0, 256)
    # rings 128: three, broken
    al = np.zeros((n, n)); col = np.zeros((n, n, 3))+c('8FE4DE'); w = .02*np.sin(a*5+2)+.03*(N-.5)
    for i, (R, T) in enumerate(((.92, .030), (.70, .024), (.46, .020))): q = (np.abs(r+w-R) < T) & (fbm(n, 30+i, 7) > .28); al[q] = .95-.2*i; col[q & (np.abs(r+w-R) < T*.45)] = c('F2FFFD')
    put(rgba(col, al), 128, 256)
    # bead 16, falling drop 8 x 24, tooth 8 x 24, bubble 16, white 8
    y, x = np.mgrid[0:16, 0:16]; r = np.hypot(x-7.5, y-7.5)/7.6; o = np.zeros((16, 16, 4)); q = r < 1; o[q] = (*c('0E3A4C'), 255); o[q & (r > .74)] = (*c('5FD0D0'), 255); o[q & (y > 9) & (r < .74)] = (*c('1C7084'), 255); o[(np.hypot(x-5, y-4.6) < 2.1)] = (*c('F4FFFD'), 255); put(o, 256, 336)
    y, x = np.mgrid[0:24, 0:8]; half = np.where(y < 17, .4+3.3*(y/17)**1.5, 3.7*np.sqrt(np.clip(1-((y-17)/7)**2, 0, 1))); o = np.zeros((24, 8, 4)); q = np.abs(x-3.5) < half; o[q] = (*c('124A5E'), 255); o[q & (np.abs(x-3.5) > half-1)] = (*c('6FD8DA'), 255); o[q & (x == 2) & (y > 13) & (y < 19)] = (*c('F4FFFD'), 255); put(o, 274, 336)
    o = np.zeros((24, 8, 4)); o[..., :3] = pick('F4FFFD D2F4EE 9ADCD8 4FA0A8 1E5C6C', y/24+.12*(x/8-.5)); o[(x == 1) & (y > 5), :3] = c('FFFFFF'); o[..., 3] = 255; put(o, 288, 336)
    y, x = np.mgrid[0:16, 0:16]; r = np.hypot(x-7.5, y-7.5)/7.6; o = np.zeros((16, 16, 4)); q = (r < 1) & (r > .80); o[q] = (*c('A8F0EA'), 255); o[np.hypot(x-5, y-5) < 1.5] = (*c('FFFFFF'), 255); o[(np.hypot(x-10.5, y-10.8) < 1.1)] = (*c('6FD8DA'), 255); put(o, 300, 336)
    im.paste((255,)*4, (384, 336, 392, 344)); im.save(sys.argv[1]+'/magic_kit_draft.png'); bg = Image.new('RGBA', im.size, (100, 140, 90, 255)); bg.alpha_composite(im); bg.crop((0, 250, 400, 512)).resize((1600, 1048), 0).save('tmp/sheet_look.png')
