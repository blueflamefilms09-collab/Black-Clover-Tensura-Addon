"""Pictures shared by my magics: tileable licks of flame as an equalised height map, noise, helpers."""
import numpy as np, math
c = lambda s: np.array([int(s[i:i+2],16) for i in (0,2,4)], float)
def equal(h):
    o = np.argsort(np.argsort(h.ravel(), kind='stable'), kind='stable').reshape(h.shape)/(h.size-1); return o
def licks(n=64, many=70, salt=1, size=(5,15), sway=.35):
    """many tongues, round below, drawn out to a point above, that repeat at every edge: height 0..1, every height covers the same share"""
    g = np.random.default_rng(salt); y, x = np.mgrid[0:n, 0:n].astype(float); H = np.zeros((n, n))
    for i in range(many):
        X, Y, s = g.random()*n, g.random()*n, size[0]+(size[1]-size[0])*g.random()**1.6; w = s*(.26+.12*g.random()); a, b, k = g.normal(0, sway), g.random()*6.3, .45+.55*g.random()
        for oy in (-n, 0, n):
            q = (Y+oy-y)/s                                   # 0 foot .. 1 tip, below 0 the round belly
            bend = s*a*(np.clip(q, 0, 1.3)**1.7)+.12*s*np.sin(q*4+b); d = (np.abs(x-X-bend-n/2) % n) - n/2; d = np.abs(np.where(np.abs(d) > n/2, d, d)); d = np.minimum(np.abs((x-X-bend) % n), n-np.abs((x-X-bend) % n))
            half = np.where(q < 0, w*np.sqrt(np.clip(1-(q/.32)**2, 0, 1)), w*np.clip(1-q, 0, 1)**.8*(1+.5*q)); H = np.maximum(H, np.where(half > .05, k*np.clip(1-d/np.maximum(half, .05), 0, 1)**.7*(1-.35*np.clip(q, 0, 1)), 0))
    return equal(H+g.random((n, n))*1e-3)
def fbm(n, salt, base=4, octs=4):
    g = np.random.default_rng(salt); y, x = np.mgrid[0:n, 0:n]/n; o = np.zeros((n, n)); a = 1.
    for k in range(octs):
        f = base*2**k; r = g.random((f, f)); X, Y = x*f, y*f; i, j = X.astype(int), Y.astype(int); u, v = X-i, Y-j; u = u*u*(3-2*u); v = v*v*(3-2*v)
        o += a*((r[j % f, i % f]*(1-u)+r[j % f, (i+1) % f]*u)*(1-v)+(r[(j+1) % f, i % f]*(1-u)+r[(j+1) % f, (i+1) % f]*u)*v); a *= .5
    return equal(o)
def rgba(rgb, a): return np.dstack([rgb if rgb.ndim == 3 else np.broadcast_to(rgb, a.shape+(3,)), a*255.])
def pick(ramp, v): v = np.clip(v, 0, .9999); r = np.stack([c(h) for h in ramp.split()]); return r[(v*len(r)).astype(int)]
def tile2(a): return np.tile(a, (2, 2, 1))
